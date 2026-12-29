package com.marketing.util;

/**
 * Lead scoring helper.
 * Score is always between 0 and 100.
 * HOT  = score >= hot threshold  (default 80)
 * WARM = score >= warm threshold (default 50)
 * COLD = everything below
 */
public final class LeadScore {
    public static final String HOT = "HOT";
    public static final String WARM = "WARM";
    public static final String COLD = "COLD";

    private static volatile int hotThreshold = 80;
    private static volatile int warmThreshold = 50;

    private LeadScore() {
    }

    public static void configure(int hot, int warm) {
        hotThreshold = hot;
        warmThreshold = warm;
    }

    public static String level(int score) {
        return classify(score, hotThreshold, warmThreshold);
    }

    public static String classify(int score, int hot, int warm) {
        if (score >= hot) {
            return HOT;
        }
        if (score >= warm) {
            return WARM;
        }
        return COLD;
    }

    public static int clamp(int score) {
        return Math.max(0, Math.min(100, score));
    }

    public static int getHot() {
        return hotThreshold;
    }

    public static int getWarm() {
        return warmThreshold;
    }
}
