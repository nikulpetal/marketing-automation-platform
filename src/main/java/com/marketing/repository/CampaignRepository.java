package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    List<Campaign> findAllByOrderByCreatedAtDesc();
    List<Campaign> findByStatusAndScheduledAtBefore(String status, LocalDateTime time);
    long countByStatus(String status);
    List<Campaign> findBySegmentId(Long segmentId);
}
