package com.example.foodflow.repository;

import com.example.foodflow.entity.OutboxEvent;
import com.example.foodflow.entity.enums.OutboxEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findAllStatusIsPending();
    List<OutboxEvent> findByStatus(OutboxEventStatus status);
}
