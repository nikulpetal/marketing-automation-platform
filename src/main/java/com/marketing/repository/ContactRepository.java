package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    Optional<Contact> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Contact> findAllByOrderByLeadScoreDesc();
    List<Contact> findByStatusNot(String status);
    long countByLeadScoreGreaterThanEqual(int score);
    long countByLeadScoreBetween(int from, int to);
    long countByLeadScoreLessThan(int score);
}
