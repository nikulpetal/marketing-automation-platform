package com.marketing;

import com.marketing.model.Contact;
import com.marketing.service.SegmentService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SegmentCriteriaTest {

    private Contact contact(int score, String company) {
        Contact c = new Contact();
        c.setEmail("a@b.com");
        c.setLeadScore(score);
        c.setCompany(company);
        c.setCreatedAt(LocalDateTime.now().minusDays(5));
        return c;
    }

    @Test
    void scoreRules() {
        assertTrue(SegmentService.matches("SCORE_GE:80", contact(90, null)));
        assertFalse(SegmentService.matches("SCORE_GE:80", contact(60, null)));
        assertTrue(SegmentService.matches("SCORE_LT:50", contact(10, null)));
    }

    @Test
    void companyAndNewRules() {
        assertTrue(SegmentService.matches("HAS_COMPANY", contact(0, "Acme")));
        assertFalse(SegmentService.matches("HAS_COMPANY", contact(0, "")));
        assertTrue(SegmentService.matches("NEW_DAYS:30", contact(0, null)));
        assertFalse(SegmentService.matches("NEW_DAYS:2", contact(0, null)));
    }
}
