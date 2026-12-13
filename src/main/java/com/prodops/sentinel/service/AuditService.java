package com.prodops.sentinel.service;

import com.prodops.sentinel.entity.AuditEvent;
import com.prodops.sentinel.repository.AuditRepository;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditRepository repo;
    public AuditService(AuditRepository repo) { this.repo = repo; }

    public List<AuditEvent> history(String incidentId) { return repo.findByIncidentIdOrderByAt(incidentId); }

    public void record(String incidentId, String detail) {
        var e = new AuditEvent();
        e.incidentId = incidentId;
        e.detail = detail.length() > 2000 ? detail.substring(0, 2000) : detail;
        repo.save(e);
    }
}
