package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {
    List<TrackingEvent> findTop20ByOrderByEventTimeDesc();
    List<TrackingEvent> findByContactIdOrderByEventTimeDesc(Long contactId);
    List<TrackingEvent> findByCampaignIdAndEventType(Long campaignId, String eventType);
    void deleteByContactId(Long contactId);
    void deleteByCampaignId(Long campaignId);
}
