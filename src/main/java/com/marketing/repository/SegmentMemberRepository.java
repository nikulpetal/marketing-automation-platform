package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SegmentMemberRepository extends JpaRepository<SegmentMember, Long> {
    List<SegmentMember> findBySegmentId(Long segmentId);
    List<SegmentMember> findByContactId(Long contactId);
    long countBySegmentId(Long segmentId);
    boolean existsBySegmentIdAndContactId(Long segmentId, Long contactId);
    void deleteBySegmentId(Long segmentId);
    void deleteByContactId(Long contactId);
}
