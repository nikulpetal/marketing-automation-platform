package com.marketing.service;

import com.marketing.model.Contact;
import com.marketing.model.TrackingEvent;
import com.marketing.repository.CampaignStatsRepository;
import com.marketing.repository.TrackingEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Behavioral tracking. Every email send/open/click, page visit or form submit goes through record():
 * 1) saves the event  2) adds lead score  3) updates campaign statistics  4) runs automated workflows.
 */
@Service
public class TrackingService {

    private final TrackingEventRepository eventRepository;
    private final CampaignStatsRepository statsRepository;
    private final ScoringService scoringService;
    private final WorkflowService workflowService;

    public TrackingService(TrackingEventRepository eventRepository,
                           CampaignStatsRepository statsRepository,
                           ScoringService scoringService,
                           WorkflowService workflowService) {
        this.eventRepository = eventRepository;
        this.statsRepository = statsRepository;
        this.scoringService = scoringService;
        this.workflowService = workflowService;
    }

    public void record(Contact contact, String eventType, Long campaignId, String variant, String note) {
        TrackingEvent e = new TrackingEvent();
        e.setContact(contact);
        e.setEventType(eventType);
        e.setEventTime(LocalDateTime.now());
        e.setCampaignId(campaignId);
        String meta = variant == null ? "" : "variant:" + variant;
        if (note != null && !note.isBlank()) {
            meta = meta.isEmpty() ? note : meta + ";" + note;
        }
        e.setMetadata(meta);
        eventRepository.save(e);

        if ("EMAIL_SENT".equals(eventType)) {
            return;
        }

        int before = contact.getLeadScore();
        contact.setLastEngagedAt(LocalDateTime.now());
        scoringService.applyEvent(contact, eventType);
        boolean becameHot = before < scoringService.getHot() && contact.getLeadScore() >= scoringService.getHot();

        if (campaignId != null) {
            updateStats(campaignId, eventType, variant);
        }

        workflowService.run(eventType, contact);
        if (becameHot) {
            workflowService.run("BECAME_HOT", contact);
        }
    }

    private void updateStats(Long campaignId, String eventType, String variant) {
        statsRepository.findByCampaignId(campaignId).ifPresent(st -> {
            boolean b = "B".equals(variant);
            switch (eventType) {
                case "EMAIL_OPENED":
                    st.setOpenedCount(st.getOpenedCount() + 1);
                    if (b) {
                        st.setOpenedB(st.getOpenedB() + 1);
                    } else {
                        st.setOpenedA(st.getOpenedA() + 1);
                    }
                    break;
                case "EMAIL_CLICKED":
                    st.setClickedCount(st.getClickedCount() + 1);
                    if (b) {
                        st.setClickedB(st.getClickedB() + 1);
                    } else {
                        st.setClickedA(st.getClickedA() + 1);
                    }
                    break;
                case "FORM_SUBMIT":
                    st.setConvertedCount(st.getConvertedCount() + 1);
                    break;
                default:
                    break;
            }
            st.recalc();
            statsRepository.save(st);
        });
    }
}
