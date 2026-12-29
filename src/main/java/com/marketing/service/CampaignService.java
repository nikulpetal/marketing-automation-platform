package com.marketing.service;

import com.marketing.dto.CampaignDto;
import com.marketing.model.Campaign;
import com.marketing.model.CampaignStats;
import com.marketing.model.Contact;
import com.marketing.model.TrackingEvent;
import com.marketing.repository.CampaignRepository;
import com.marketing.repository.CampaignStatsRepository;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.TrackingEventRepository;
import com.marketing.util.CampaignStatus;
import com.marketing.util.EmailUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignStatsRepository statsRepository;
    private final ContactRepository contactRepository;
    private final TrackingEventRepository eventRepository;
    private final SegmentService segmentService;
    private final MailService mailService;
    private final TrackingService trackingService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public CampaignService(CampaignRepository campaignRepository,
                           CampaignStatsRepository statsRepository,
                           ContactRepository contactRepository,
                           TrackingEventRepository eventRepository,
                           SegmentService segmentService,
                           MailService mailService,
                           TrackingService trackingService) {
        this.campaignRepository = campaignRepository;
        this.statsRepository = statsRepository;
        this.contactRepository = contactRepository;
        this.eventRepository = eventRepository;
        this.segmentService = segmentService;
        this.mailService = mailService;
        this.trackingService = trackingService;
    }

    public List<Campaign> findAll() {
        return campaignRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Campaign> find(Long id) {
        return campaignRepository.findById(id);
    }

    public CampaignStats statsOf(Long campaignId) {
        return statsRepository.findByCampaignId(campaignId).orElseGet(CampaignStats::new);
    }

    /** Saves the campaign and makes sure it has a statistics row. */
    public Campaign save(Campaign c) {
        if (c.getCreatedAt() == null) {
            c.setCreatedAt(LocalDateTime.now());
        }
        Campaign saved = campaignRepository.save(c);
        if (statsRepository.findByCampaignId(saved.getId()).isEmpty()) {
            CampaignStats st = new CampaignStats();
            st.setCampaign(saved);
            statsRepository.save(st);
        }
        return saved;
    }

    public CampaignDto toDto(Campaign c) {
        CampaignStats st = statsOf(c.getId());
        CampaignDto d = new CampaignDto();
        d.setId(c.getId());
        d.setName(c.getName());
        d.setSubject(c.getSubject());
        d.setStatus(c.getStatus());
        d.setScheduledAt(c.getScheduledAt());
        d.setSentAt(c.getSentAt());
        d.setSegmentName(c.getSegment() == null ? "All contacts" : c.getSegment().getName());
        d.setAbTest(c.isAbTest());
        d.setSent(st.getSentCount());
        d.setOpened(st.getOpenedCount());
        d.setClicked(st.getClickedCount());
        d.setBounced(st.getBounceCount());
        d.setOpenRate(st.getOpenRate());
        d.setClickRate(st.getClickRate());
        d.setBounceRate(st.getBounceRate());
        d.setConversionRate(st.getConversionRate());
        return d;
    }

    public List<CampaignDto> findAllDtos() {
        return findAll().stream().map(this::toDto).toList();
    }

    /**
     * Sends the campaign to every contact of its segment (or all contacts).
     * With A/B testing, every second contact gets subject B.
     */
    public void send(Campaign c) {
        List<Contact> recipients;
        if (c.getSegment() != null) {
            recipients = segmentService.members(c.getSegment().getId());
        } else {
            recipients = contactRepository.findByStatusNot("UNSUBSCRIBED");
        }
        recipients = recipients.stream().filter(r -> !"UNSUBSCRIBED".equals(r.getStatus())).toList();

        CampaignStats st = statsOf(c.getId());
        if (st.getCampaign() == null) {
            st.setCampaign(c);
        }
        int index = 0;
        for (Contact contact : recipients) {
            boolean useB = c.isAbTest() && index % 2 == 1;
            index++;
            String variant = useB ? "B" : "A";
            String subject = useB && c.getSubjectB() != null && !c.getSubjectB().isBlank()
                    ? c.getSubjectB() : c.getSubject();
            String html = EmailUtils.buildHtml(c.getContent(), contact, baseUrl, c.getId(), variant);
            boolean ok = mailService.sendHtml(contact.getEmail(), EmailUtils.personalize(subject, contact), html);
            if (ok) {
                st.setSentCount(st.getSentCount() + 1);
                if (useB) {
                    st.setSentB(st.getSentB() + 1);
                } else {
                    st.setSentA(st.getSentA() + 1);
                }
                trackingService.record(contact, "EMAIL_SENT", c.getId(), variant, null);
            } else {
                st.setBounceCount(st.getBounceCount() + 1);
            }
        }
        st.recalc();
        statsRepository.save(st);
        c.setStatus(CampaignStatus.COMPLETED);
        c.setSentAt(LocalDateTime.now());
        campaignRepository.save(c);
    }

    public void pause(Long id) {
        campaignRepository.findById(id).ifPresent(c -> {
            c.setStatus(CampaignStatus.PAUSED);
            campaignRepository.save(c);
        });
    }

    public void resume(Long id) {
        campaignRepository.findById(id).ifPresent(c -> {
            c.setStatus(c.getScheduledAt() != null ? CampaignStatus.SCHEDULED : CampaignStatus.DRAFT);
            campaignRepository.save(c);
        });
    }

    @Transactional
    public void delete(Long id) {
        statsRepository.deleteByCampaignId(id);
        eventRepository.deleteByCampaignId(id);
        campaignRepository.deleteById(id);
    }

    /** DEMO helper: pretends the recipients opened/clicked/converted, so analytics and scoring can be shown. */
    public int simulateEngagement(Long campaignId) {
        Random rnd = new Random();
        int actions = 0;
        for (TrackingEvent sent : eventRepository.findByCampaignIdAndEventType(campaignId, "EMAIL_SENT")) {
            Contact contact = sent.getContact();
            String variant = sent.getMetadata() != null && sent.getMetadata().contains("variant:B") ? "B" : "A";
            double boost = "B".equals(variant) ? 1.15 : 1.0;
            if (rnd.nextDouble() < 0.55 * boost) {
                trackingService.record(contact, "EMAIL_OPENED", campaignId, variant, "simulated");
                actions++;
                if (rnd.nextDouble() < 0.40) {
                    trackingService.record(contact, "EMAIL_CLICKED", campaignId, variant, "simulated");
                    actions++;
                    if (rnd.nextDouble() < 0.25) {
                        trackingService.record(contact, "FORM_SUBMIT", campaignId, variant, "simulated");
                        actions++;
                    }
                }
            }
        }
        return actions;
    }

    /** A/B result: {openRateA, openRateB, clickRateA, clickRateB}. */
    public double[] abRates(CampaignStats st) {
        double oa = st.getSentA() == 0 ? 0 : st.getOpenedA() * 100.0 / st.getSentA();
        double ob = st.getSentB() == 0 ? 0 : st.getOpenedB() * 100.0 / st.getSentB();
        double ca = st.getSentA() == 0 ? 0 : st.getClickedA() * 100.0 / st.getSentA();
        double cb = st.getSentB() == 0 ? 0 : st.getClickedB() * 100.0 / st.getSentB();
        return new double[]{oa, ob, ca, cb};
    }

    public String abWinner(double[] rates) {
        if (rates[0] > rates[1]) {
            return "A";
        }
        if (rates[1] > rates[0]) {
            return "B";
        }
        return "Tie";
    }
}
