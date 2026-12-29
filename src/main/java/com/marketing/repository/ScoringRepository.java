package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScoringRepository extends JpaRepository<LeadScoringRule, Long> {
    List<LeadScoringRule> findByRuleCondition(String ruleCondition);
    List<LeadScoringRule> findAllByOrderByRuleConditionAsc();
}
