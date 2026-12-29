package com.marketing.config;

import com.marketing.model.*;
import com.marketing.repository.*;
import com.marketing.service.ScoringService;
import com.marketing.service.SegmentService;
import com.marketing.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Fills the empty database with demo data the first time the app starts:
 * users, scoring rules, templates, contacts, segments, workflows, campaigns and events.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ScoringRepository scoringRepository;
    private final TemplateRepository templateRepository;
    private final ContactRepository contactRepository;
    private final SegmentRepository segmentRepository;
    private final SegmentService segmentService;
    private final WorkflowRepository workflowRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignStatsRepository statsRepository;
    private final TrackingEventRepository eventRepository;

    public DataSeeder(UserRepository userRepository, UserService userService,
                      ScoringRepository scoringRepository, TemplateRepository templateRepository,
                      ContactRepository contactRepository, SegmentRepository segmentRepository,
                      SegmentService segmentService, WorkflowRepository workflowRepository,
                      CampaignRepository campaignRepository, CampaignStatsRepository statsRepository,
                      TrackingEventRepository eventRepository, ScoringService scoringService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.scoringRepository = scoringRepository;
        this.templateRepository = templateRepository;
        this.contactRepository = contactRepository;
        this.segmentRepository = segmentRepository;
        this.segmentService = segmentService;
        this.workflowRepository = workflowRepository;
        this.campaignRepository = campaignRepository;
        this.statsRepository = statsRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        userService.create("Admin", "admin@marketing.com", "Admin@123", "ADMIN");
        userService.create("Marketing Manager", "marketing@marketing.com", "Marketing@123", "MARKETING");
        userService.create("Viewer", "user@marketing.com", "User@123", "USER");

        rule("EMAIL_OPENED", 5);
        rule("EMAIL_CLICKED", 10);
        rule("PAGE_VISIT", 8);
        rule("FORM_SUBMIT", 25);
        rule("PROFILE_COMPANY", 10);
        rule("PROFILE_PHONE", 5);
        rule("UNSUBSCRIBED", -30);

        EmailTemplate welcome = template("Welcome Email", "Welcome to our community, {{firstName}}!", "Onboarding",
                "<h2>Hi {{firstName}},</h2><p>Thanks for joining us. We are happy to have {{company}} on board.</p>");
        template("Weekly Newsletter", "This Week's Top Stories", "Newsletter",
                "<h2>Hi {{firstName}},</h2><p>Welcome to this week's newsletter!</p>"
                        + "<p><b>Featured:</b> our new platform update with AI recommendations.</p>"
                        + "<p><b>Offer:</b> use code WEEKLY45 for 20% off all Pro plans.</p>");
        EmailTemplate launch = template("Product Launch", "Introducing Our New Pro Features", "Promotion",
                "<h2>Hi {{firstName}},</h2><p>The wait is over. Pro Plan is live with advanced analytics and automation.</p>");
        template("Holiday Offer", "Exclusive Holiday Discount", "Promotion",
                "<h2>Season's greetings, {{firstName}}!</h2><p>Get a special holiday discount, valid this week only.</p>");
        template("Webinar Invitation", "Join Our Free Webinar", "Event",
                "<h2>Hi {{firstName}},</h2><p>Join our free live webinar on marketing automation. Seats are limited.</p>");

        contact("aarav.shah@example.com", "Aarav", "Shah", "Infosys", "9876500001", 92, "ENGAGED", 40, 1);
        contact("priya.patel@example.com", "Priya", "Patel", "TCS", "9876500002", 85, "ENGAGED", 25, 2);
        contact("rohan.mehta@example.com", "Rohan", "Mehta", "Wipro", "9876500003", 81, "ENGAGED", 60, 3);
        contact("neha.joshi@example.com", "Neha", "Joshi", "Zoho", "9876500004", 67, "ENGAGED", 15, 5);
        contact("karan.desai@example.com", "Karan", "Desai", "Freshworks", "9876500005", 58, "NEW", 10, 9);
        contact("sneha.rao@example.com", "Sneha", "Rao", null, null, 52, "NEW", 5, null);
        contact("vikram.singh@example.com", "Vikram", "Singh", "L&T", "9876500007", 44, "NEW", 3, null);
        contact("anjali.nair@example.com", "Anjali", "Nair", null, null, 38, "NEW", 20, null);
        contact("manish.gupta@example.com", "Manish", "Gupta", "Reliance", "9876500009", 29, "NEW", 50, null);
        contact("pooja.verma@example.com", "Pooja", "Verma", null, null, 21, "NEW", 2, null);
        contact("deepak.kumar@example.com", "Deepak", "Kumar", "HCL", "9876500011", 12, "NEW", 70, null);
        contact("ritu.sharma@example.com", "Ritu", "Sharma", null, null, 5, "UNSUBSCRIBED", 90, null);

        Segment hotSeg = segment("Hot Leads", "Score 80 or more", "SCORE_GE:80");
        Segment enterprise = segment("Enterprise", "Contacts that have a company", "HAS_COMPANY");
        Segment newSub = segment("New Subscribers", "Joined in the last 30 days", "NEW_DAYS:30");
        segment("Engaged This Week", "Active in the last 7 days", "ENGAGED_DAYS:7");

        workflow("Welcome email for new contacts", "CONTACT_CREATED", "SEND_EMAIL", String.valueOf(welcome.getId()));
        workflow("Move to Hot Leads when score reaches 80", "BECAME_HOT", "ADD_TO_SEGMENT", String.valueOf(hotSeg.getId()));
        workflow("Click bonus", "EMAIL_CLICKED", "ADD_SCORE", "5");
        workflow("Mark engaged after open", "EMAIL_OPENED", "SET_STATUS", "ENGAGED");

        Campaign c1 = campaign("Weekly Newsletter #45", "This Week's Top Stories", null, false, null,
                "COMPLETED", null, LocalDateTime.now().minusDays(3),
                "<h2>Hi {{firstName}},</h2><p>Here are this week's top stories.</p>");
        stats(c1, 1225, 0, 349, 0, 112, 0, 40, 18);
        Campaign c2 = campaign("Product Launch - Pro Plan", "Introducing Our New Pro Features",
                "New: Pro Plan is here, {{firstName}}!", true, enterprise,
                "COMPLETED", null, LocalDateTime.now().minusDays(1),
                "<h2>Hi {{firstName}},</h2><p>Pro Plan is live with advanced analytics.</p>");
        stats(c2, 910, 920, 270, 310, 95, 118, 41, 25);
        campaign("Holiday Special Offer", "Exclusive Holiday Discount", null, false, newSub,
                "SCHEDULED", LocalDateTime.now().plusDays(2), null,
                "<h2>Hi {{firstName}},</h2><p>Enjoy a special holiday discount.</p>");
        Campaign c4 = campaign("Customer Feedback Survey", "Help Us Improve", null, false, null,
                "PAUSED", null, LocalDateTime.now().minusDays(7),
                "<h2>Hi {{firstName}},</h2><p>Please take our 2 minute survey.</p>");
        stats(c4, 1450, 0, 220, 0, 55, 0, 9, 30);

        event("aarav.shah@example.com", "EMAIL_OPENED", c2.getId(), "variant:B", 1);
        event("aarav.shah@example.com", "EMAIL_CLICKED", c2.getId(), "variant:B", 1);
        event("priya.patel@example.com", "PAGE_VISIT", null, "pricing page", 2);
        event("rohan.mehta@example.com", "FORM_SUBMIT", c2.getId(), "variant:A", 3);
        event("neha.joshi@example.com", "EMAIL_OPENED", c1.getId(), "variant:A", 5);
    }

    private void rule(String condition, int value) {
        LeadScoringRule r = new LeadScoringRule();
        r.setRuleCondition(condition);
        r.setScoreValue(value);
        r.setWeight(1.0);
        r.setCreatedAt(LocalDateTime.now());
        scoringRepository.save(r);
    }

    private EmailTemplate template(String name, String subject, String category, String body) {
        EmailTemplate t = new EmailTemplate();
        t.setName(name);
        t.setSubject(subject);
        t.setCategory(category);
        t.setBody(body);
        t.setCreatedAt(LocalDateTime.now());
        return templateRepository.save(t);
    }

    private void contact(String email, String first, String last, String company, String phone,
                         int score, String status, int createdDaysAgo, Integer engagedDaysAgo) {
        Contact c = new Contact();
        c.setEmail(email);
        c.setFirstName(first);
        c.setLastName(last);
        c.setCompany(company);
        c.setPhone(phone);
        c.setLeadScore(score);
        c.setStatus(status);
        c.setCreatedAt(LocalDateTime.now().minusDays(createdDaysAgo));
        if (engagedDaysAgo != null) {
            c.setLastEngagedAt(LocalDateTime.now().minusDays(engagedDaysAgo));
        }
        contactRepository.save(c);
    }

    private Segment segment(String name, String description, String criteria) {
        Segment s = new Segment();
        s.setName(name);
        s.setDescription(description);
        s.setCriteria(criteria);
        s.setCreatedAt(LocalDateTime.now());
        Segment saved = segmentRepository.save(s);
        segmentService.refresh(saved);
        return saved;
    }

    private void workflow(String name, String trigger, String action, String value) {
        Workflow w = new Workflow();
        w.setName(name);
        w.setTriggerEvent(trigger);
        w.setAction(action);
        w.setActionValue(value);
        w.setActive(true);
        w.setCreatedAt(LocalDateTime.now());
        workflowRepository.save(w);
    }

    private Campaign campaign(String name, String subject, String subjectB, boolean ab, Segment segment,
                              String status, LocalDateTime scheduledAt, LocalDateTime sentAt, String content) {
        Campaign c = new Campaign();
        c.setName(name);
        c.setSubject(subject);
        c.setSubjectB(subjectB);
        c.setAbTest(ab);
        c.setSegment(segment);
        c.setStatus(status);
        c.setScheduledAt(scheduledAt);
        c.setSentAt(sentAt);
        c.setContent(content);
        c.setCreatedBy("admin@marketing.com");
        c.setCreatedAt(LocalDateTime.now().minusDays(8));
        Campaign saved = campaignRepository.save(c);
        CampaignStats st = new CampaignStats();
        st.setCampaign(saved);
        statsRepository.save(st);
        return saved;
    }

    private void stats(Campaign c, int sentA, int sentB, int openA, int openB, int clickA, int clickB,
                       int converted, int bounced) {
        CampaignStats st = statsRepository.findByCampaignId(c.getId()).orElseThrow();
        st.setSentA(sentA);
        st.setSentB(sentB);
        st.setOpenedA(openA);
        st.setOpenedB(openB);
        st.setClickedA(clickA);
        st.setClickedB(clickB);
        st.setSentCount(sentA + sentB);
        st.setOpenedCount(openA + openB);
        st.setClickedCount(clickA + clickB);
        st.setConvertedCount(converted);
        st.setBounceCount(bounced);
        st.recalc();
        statsRepository.save(st);
    }

    private void event(String email, String type, Long campaignId, String meta, int daysAgo) {
        contactRepository.findByEmail(email).ifPresent(c -> {
            TrackingEvent e = new TrackingEvent();
            e.setContact(c);
            e.setEventType(type);
            e.setCampaignId(campaignId);
            e.setMetadata(meta);
            e.setEventTime(LocalDateTime.now().minusDays(daysAgo));
            eventRepository.save(e);
        });
    }
}
