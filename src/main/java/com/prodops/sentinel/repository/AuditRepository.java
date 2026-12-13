package com.prodops.sentinel.repository;

import com.prodops.sentinel.entity.AuditEvent;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findByIncidentIdOrderByAt(String incidentId);
}
