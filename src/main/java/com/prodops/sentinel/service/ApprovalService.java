package com.prodops.sentinel.service;

import com.prodops.sentinel.entity.ApprovalEntity;
import com.prodops.sentinel.repository.ApprovalRepository;

import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalService {
    public record PendingApprovalAction(String id, String incidentId, String action, boolean approved) {}
    private final ApprovalRepository repo;
    private final AuditService audit;
    private final ActionExecutor executor;
    public ApprovalService(ApprovalRepository repo, AuditService audit, ActionExecutor executor) {
        this.executor = executor; this.repo = repo; this.audit = audit; }

    public PendingApprovalAction request(String incidentId, String action) {
        var e = new ApprovalEntity();
        e.id = UUID.randomUUID().toString();
        e.incidentId = incidentId;
        e.action = action;
        audit.record(incidentId, "approval requested: " + action);
        return view(repo.save(e));
    }

    public List<PendingApprovalAction> all() { return repo.findAll().stream().map(ApprovalService::view).toList(); }

    @Transactional
    public Optional<PendingApprovalAction> approve(String id) {
        return repo.findById(id).map(e -> {
            if (!e.approved) { e.approved = true; e.approvedAt = Instant.now(); audit.record(e.incidentId, "approved: " + e.action + " | " + executor.execute(e.id, e.incidentId, e.action)); }
            return view(e);
        });
    }

    private static PendingApprovalAction view(ApprovalEntity e) {
        return new PendingApprovalAction(e.id, e.incidentId, e.action, e.approved);
    }
}
