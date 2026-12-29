package com.marketing.service;

import com.marketing.dto.SegmentDto;
import com.marketing.model.Campaign;
import com.marketing.model.Contact;
import com.marketing.model.Segment;
import com.marketing.model.SegmentMember;
import com.marketing.repository.CampaignRepository;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.SegmentMemberRepository;
import com.marketing.repository.SegmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Segments group contacts. The "criteria" text decides who belongs automatically:
 * MANUAL, ALL, SCORE_GE:80, SCORE_LT:50, NEW_DAYS:30, ENGAGED_DAYS:7, HAS_COMPANY, STATUS:ENGAGED
 */
@Service
public class SegmentService {

    private final SegmentRepository segmentRepository;
    private final SegmentMemberRepository memberRepository;
    private final ContactRepository contactRepository;
    private final CampaignRepository campaignRepository;

    public SegmentService(SegmentRepository segmentRepository,
                          SegmentMemberRepository memberRepository,
                          ContactRepository contactRepository,
                          CampaignRepository campaignRepository) {
        this.segmentRepository = segmentRepository;
        this.memberRepository = memberRepository;
        this.contactRepository = contactRepository;
        this.campaignRepository = campaignRepository;
    }

    public List<Segment> findAll() {
        return segmentRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Segment> find(Long id) {
        return segmentRepository.findById(id);
    }

    public List<SegmentDto> findAllDtos() {
        return findAll().stream().map(s -> {
            SegmentDto d = new SegmentDto();
            d.setId(s.getId());
            d.setName(s.getName());
            d.setDescription(s.getDescription());
            d.setCriteria(s.getCriteria());
            d.setCreatedAt(s.getCreatedAt());
            d.setMemberCount(memberRepository.countBySegmentId(s.getId()));
            return d;
        }).toList();
    }

    public Segment save(Segment s) {
        if (s.getCreatedAt() == null) {
            s.setCreatedAt(LocalDateTime.now());
        }
        return segmentRepository.save(s);
    }

    public List<Contact> members(Long segmentId) {
        return memberRepository.findBySegmentId(segmentId).stream().map(SegmentMember::getContact).toList();
    }

    public List<Segment> segmentsOf(Long contactId) {
        return memberRepository.findByContactId(contactId).stream().map(SegmentMember::getSegment).toList();
    }

    public void addMember(Long segmentId, Long contactId) {
        if (memberRepository.existsBySegmentIdAndContactId(segmentId, contactId)) {
            return;
        }
        Optional<Segment> s = segmentRepository.findById(segmentId);
        Optional<Contact> c = contactRepository.findById(contactId);
        if (s.isPresent() && c.isPresent()) {
            SegmentMember m = new SegmentMember();
            m.setSegment(s.get());
            m.setContact(c.get());
            m.setAddedAt(LocalDateTime.now());
            memberRepository.save(m);
        }
    }

    public void removeMember(Long segmentId, Long contactId) {
        memberRepository.findBySegmentId(segmentId).stream()
                .filter(m -> m.getContact().getId().equals(contactId))
                .forEach(memberRepository::delete);
    }

    /** Re-checks all contacts against the criteria and rebuilds the member list. */
    @Transactional
    public int refresh(Segment s) {
        String crit = s.getCriteria();
        if (crit == null || crit.isBlank() || crit.startsWith("MANUAL")) {
            return (int) memberRepository.countBySegmentId(s.getId());
        }
        memberRepository.deleteBySegmentId(s.getId());
        int count = 0;
        for (Contact c : contactRepository.findAll()) {
            if (!"UNSUBSCRIBED".equals(c.getStatus()) && matches(crit, c)) {
                SegmentMember m = new SegmentMember();
                m.setSegment(s);
                m.setContact(c);
                m.setAddedAt(LocalDateTime.now());
                memberRepository.save(m);
                count++;
            }
        }
        return count;
    }

    @Transactional
    public void delete(Long id) {
        for (Campaign c : campaignRepository.findBySegmentId(id)) {
            c.setSegment(null);
            campaignRepository.save(c);
        }
        memberRepository.deleteBySegmentId(id);
        segmentRepository.deleteById(id);
    }

    /** Checks one contact against one criteria text. */
    public static boolean matches(String criteria, Contact c) {
        String[] p = criteria.split(":", 2);
        String type = p[0].trim();
        String arg = p.length > 1 ? p[1].trim() : "";
        LocalDateTime now = LocalDateTime.now();
        switch (type) {
            case "ALL":
                return true;
            case "SCORE_GE":
                return c.getLeadScore() >= toInt(arg);
            case "SCORE_LT":
                return c.getLeadScore() < toInt(arg);
            case "NEW_DAYS":
                return c.getCreatedAt() != null && c.getCreatedAt().isAfter(now.minusDays(toInt(arg)));
            case "ENGAGED_DAYS":
                return c.getLastEngagedAt() != null && c.getLastEngagedAt().isAfter(now.minusDays(toInt(arg)));
            case "HAS_COMPANY":
                return c.getCompany() != null && !c.getCompany().isBlank();
            case "STATUS":
                return arg.equalsIgnoreCase(c.getStatus());
            default:
                return false;
        }
    }

    private static int toInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
