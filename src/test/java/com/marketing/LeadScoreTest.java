package com.marketing;

import com.marketing.util.LeadScore;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeadScoreTest {

    @Test
    void classifiesHotWarmCold() {
        LeadScore.configure(80, 50);
        assertEquals("HOT", LeadScore.level(92));
        assertEquals("HOT", LeadScore.level(80));
        assertEquals("WARM", LeadScore.level(79));
        assertEquals("WARM", LeadScore.level(50));
        assertEquals("COLD", LeadScore.level(49));
    }

    @Test
    void scoreStaysBetweenZeroAndHundred() {
        assertEquals(100, LeadScore.clamp(130));
        assertEquals(0, LeadScore.clamp(-5));
        assertEquals(55, LeadScore.clamp(55));
    }
}
