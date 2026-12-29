package com.marketing.service;

import com.marketing.model.Contact;
import com.marketing.model.EmailTemplate;
import com.marketing.model.Workflow;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.TemplateRepository;
import com.marketing.repository.WorkflowRepository;
import com.marketing.util.EmailUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Automated workflows: "WHEN trigger happens, DO action".
 * Triggers: CONTACT_CREATED, EMAIL_OPENED, EMAIL_CLICKED, PAGE_VISIT, FORM_SUBMIT, BECAME_HOT
 * Actions : ADD_SCORE (points), ADD_TO_SEGMENT (segment id), SEND_EMAIL (template id), SET_STATUS (status)
 */
@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final ScoringService scoringService;
    private final SegmentService segmentService;
    private final TemplateRepository templateRepository;
    private final MailService mailService;
    private final ContactRepository contactRepository;

    public WorkflowService(WorkflowRepository workflowRepository,
                           ScoringService scoringService,
                           SegmentService segmentService,
                           TemplateRepository templateRepository,
                           MailService mailService,
                           ContactRepository contactRepository) {
        this.workflowRepository = workflowRepository;
        this.scoringService = scoringService;
        this.segmentService = segmentService;
        this.templateRepository = templateRepository;
        this.mailService = mailService;
        this.contactRepository = contactRepository;
    }

    public List<Workflow> findAll() {
        return workflowRepository.findAllByOrderByCreatedAtDesc();
    }

    public Workflow save(Workflow w) {
        if (w.getCreatedAt() == null) {
            w.setCreatedAt(LocalDateTime.now());
        }
        return workflowRepository.save(w);
    }

    public void toggle(Long id) {
        workflowRepository.findById(id).ifPresent(w -> {
            w.setActive(!w.isActive());
            workflowRepository.save(w);
        });
    }

    public void delete(Long id) {
        workflowRepository.deleteById(id);
    }

    /** Runs every active workflow that listens to this trigger. */
    public void run(String trigger, Contact contact) {
        for (Workflow w : workflowRepository.findByTriggerEventAndActiveTrue(trigger)) {
            try {
                execute(w, contact);
            } catch (Exception e) {
                System.err.println("Workflow '" + w.getName() + "' failed: " + e.getMessage());
            }
        }
    }

    private void execute(Workflow w, Contact c) {
        String value = w.getActionValue() == null ? "" : w.getActionValue().trim();
        switch (w.getAction()) {
            case "ADD_SCORE":
                scoringService.addPoints(c, Integer.parseInt(value));
                break;
            case "ADD_TO_SEGMENT":
                segmentService.addMember(Long.parseLong(value), c.getId());
                break;
            case "SEND_EMAIL":
                EmailTemplate t = templateRepository.findById(Long.parseLong(value)).orElse(null);
                if (t != null) {
                    mailService.sendHtml(c.getEmail(),
                            EmailUtils.personalize(t.getSubject(), c),
                            EmailUtils.personalize(t.getBody(), c));
                }
                break;
            case "SET_STATUS":
                c.setStatus(value);
                contactRepository.save(c);
                break;
            default:
                break;
        }
    }
}
