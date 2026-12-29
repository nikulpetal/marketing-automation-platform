package com.marketing.service;

import com.marketing.model.Contact;
import com.marketing.model.LeadScoringRule;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.ScoringRepository;
import com.marketing.util.LeadScore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * LEAD SCORING LOGIC
 * 1. Every event type (EMAIL_OPENED, EMAIL_CLICKED, PAGE_VISIT, FORM_SUBMIT ...) has a rule in the
 *    lead_scoring_rules table: points = score_value x weight.
 * 2. When a contact does something, the points are added to lead_score (kept between 0 and 100).
 * 3. When a new contact is created, profile rules (PROFILE_COMPANY, PROFILE_PHONE) give a starting score.
 * 4. Contacts who were not active for decay-days lose 5 points every night (score decay).
 * 5. Score >= hot threshold is HOT, >= warm threshold is WARM, otherwise COLD.
 */
@Service
public class ScoringService {

    private final ScoringRepository scoringRepository;
    private final ContactRepository contactRepository;
    private final int hot;
    private final int warm;
    private final int decayDays;

    public ScoringService(ScoringRepository scoringRepository,
                          ContactRepository contactRepository,
                          @Value("${app.scoring.hot-threshold:80}") int hot,
                          @Value("${app.scoring.warm-threshold:50}") int warm,
                          @Value("${app.scoring.decay-days:30}") int decayDays) {
        this.scoringRepository = scoringRepository;
        this.contactRepository = contactRepository;
        this.hot = hot;
        this.warm = warm;
        this.decayDays = decayDays;
        LeadScore.configure(hot, warm);
    }

    public int getHot() {
        return hot;
    }

    public int getWarm() {
        return warm;
    }

    public int getDecayDays() {
        return decayDays;
    }

    /** Total points for one rule condition (score_value x weight). */
    public int pointsFor(String ruleCondition) {
        int total = 0;
        for (LeadScoringRule r : scoringRepository.findByRuleCondition(ruleCondition)) {
            total += (int) Math.round(r.getScoreValue() * r.getWeight());
        }
        return total;
    }

    /** Starting score for a new contact, based on how complete the profile is. */
    public int initialScore(Contact c) {
        int s = 0;
        if (c.getCompany() != null && !c.getCompany().isBlank()) {
            s += pointsFor("PROFILE_COMPANY");
        }
        if (c.getPhone() != null && !c.getPhone().isBlank()) {
            s += pointsFor("PROFILE_PHONE");
        }
        return LeadScore.clamp(s);
    }

    /** Adds the points of an event to the contact. Returns the points applied. */
    public int applyEvent(Contact c, String eventType) {
        int points = pointsFor(eventType);
        addPoints(c, points);
        return points;
    }

    public void addPoints(Contact c, int points) {
        c.setLeadScore(LeadScore.clamp(c.getLeadScore() + points));
        contactRepository.save(c);
    }

    /** Score decay: inactive contacts lose 5 points. Called every night. */
    public int decay() {
        LocalDateTime limit = LocalDateTime.now().minusDays(decayDays);
        int changed = 0;
        for (Contact c : contactRepository.findAll()) {
            LocalDateTime last = c.getLastEngagedAt() != null ? c.getLastEngagedAt() : c.getCreatedAt();
            if (last != null && last.isBefore(limit) && c.getLeadScore() > 0) {
                c.setLeadScore(LeadScore.clamp(c.getLeadScore() - 5));
                contactRepository.save(c);
                changed++;
            }
        }
        return changed;
    }

    public List<LeadScoringRule> findRules() {
        return scoringRepository.findAllByOrderByRuleConditionAsc();
    }

    public void addRule(String condition, int scoreValue, double weight) {
        LeadScoringRule r = new LeadScoringRule();
        r.setRuleCondition(condition.trim().toUpperCase());
        r.setScoreValue(scoreValue);
        r.setWeight(weight);
        r.setCreatedAt(LocalDateTime.now());
        scoringRepository.save(r);
    }

    public void deleteRule(Long id) {
        scoringRepository.deleteById(id);
    }
}
