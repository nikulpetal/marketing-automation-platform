package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CampaignStatsRepository extends JpaRepository<CampaignStats, Long> {
    Optional<CampaignStats> findByCampaignId(Long campaignId);
    void deleteByCampaignId(Long campaignId);
}
