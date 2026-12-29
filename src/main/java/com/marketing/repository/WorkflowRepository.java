package com.marketing.repository;

import com.marketing.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
    List<Workflow> findByTriggerEventAndActiveTrue(String triggerEvent);
    List<Workflow> findAllByOrderByCreatedAtDesc();
}
