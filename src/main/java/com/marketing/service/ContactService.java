package com.marketing.service;

import com.marketing.model.Contact;
import com.marketing.model.TrackingEvent;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.SegmentMemberRepository;
import com.marketing.repository.TrackingEventRepository;
import com.marketing.util.EmailUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final SegmentMemberRepository memberRepository;
    private final TrackingEventRepository eventRepository;
    private final ScoringService scoringService;
    private final WorkflowService workflowService;

    public ContactService(ContactRepository contactRepository,
                          SegmentMemberRepository memberRepository,
                          TrackingEventRepository eventRepository,
                          ScoringService scoringService,
                          WorkflowService workflowService) {
        this.contactRepository = contactRepository;
        this.memberRepository = memberRepository;
        this.eventRepository = eventRepository;
        this.scoringService = scoringService;
        this.workflowService = workflowService;
    }

    public List<Contact> findAllByScore() {
        return contactRepository.findAllByOrderByLeadScoreDesc();
    }

    public Optional<Contact> find(Long id) {
        return contactRepository.findById(id);
    }

    public List<TrackingEvent> eventsOf(Long contactId) {
        return eventRepository.findByContactIdOrderByEventTimeDesc(contactId);
    }

    /** Creates a contact, gives the starting lead score and runs CONTACT_CREATED workflows. */
    public Contact create(Contact c) {
        String email = c.getEmail() == null ? "" : c.getEmail().trim().toLowerCase();
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email");
        }
        if (contactRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Contact already exists: " + email);
        }
        c.setEmail(email);
        c.setCreatedAt(LocalDateTime.now());
        if (c.getStatus() == null || c.getStatus().isBlank()) {
            c.setStatus("NEW");
        }
        c.setLeadScore(scoringService.initialScore(c));
        Contact saved = contactRepository.save(c);
        workflowService.run("CONTACT_CREATED", saved);
        return saved;
    }

    public void updateStatus(Long id, String status) {
        contactRepository.findById(id).ifPresent(c -> {
            c.setStatus(status);
            contactRepository.save(c);
        });
    }

    /** Unsubscribe: status changes and the UNSUBSCRIBED rule (negative points) is applied. */
    public void unsubscribe(Contact c) {
        c.setStatus("UNSUBSCRIBED");
        scoringService.applyEvent(c, "UNSUBSCRIBED");
    }

    @Transactional
    public void delete(Long id) {
        memberRepository.deleteByContactId(id);
        eventRepository.deleteByContactId(id);
        contactRepository.deleteById(id);
    }

    /** CSV columns: email, first_name, last_name, company, phone. Returns {imported, skipped}. */
    public int[] importCsv(MultipartFile file) throws IOException {
        int imported = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                List<String> p = EmailUtils.parseCsvLine(line);
                if (first) {
                    first = false;
                    if (p.get(0).toLowerCase().contains("email") && !p.get(0).contains("@")) {
                        continue;
                    }
                }
                String email = p.get(0).toLowerCase();
                if (!email.contains("@") || contactRepository.existsByEmail(email)) {
                    skipped++;
                    continue;
                }
                Contact c = new Contact();
                c.setEmail(email);
                c.setFirstName(get(p, 1));
                c.setLastName(get(p, 2));
                c.setCompany(get(p, 3));
                c.setPhone(get(p, 4));
                create(c);
                imported++;
            }
        }
        return new int[]{imported, skipped};
    }

    private String get(List<String> p, int i) {
        return i < p.size() && !p.get(i).isBlank() ? p.get(i) : null;
    }
}
