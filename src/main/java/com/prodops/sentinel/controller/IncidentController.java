package com.prodops.sentinel.controller;

import com.prodops.sentinel.agent.ProdOpsSupervisorAgent;
import com.prodops.sentinel.entity.IncidentEntity;
import com.prodops.sentinel.repository.IncidentRepository;
import com.prodops.sentinel.service.ApprovalService;
import com.prodops.sentinel.service.SeverityAndSlaEngine;

import com.prodops.sentinel.domain.Domain.*;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class IncidentController {
    public record Ticket(String id, Severity severity, long elapsedMinutes) {}
    public record SlaStatus(String id, double burnRate, boolean escalate, long nextUpdateAtMinute) {}

    private final ProdOpsSupervisorAgent supervisor;
    private final SeverityAndSlaEngine engine;
    private final ApprovalService approvals;

    private final IncidentRepository repo;

    public IncidentController(ProdOpsSupervisorAgent s, SeverityAndSlaEngine e, ApprovalService a, IncidentRepository r) {
        repo = r;
        supervisor = s; engine = e; approvals = a;
    }

    @PostMapping("/incidents")
    Analysis analyze(@Valid @RequestBody Incident incident) {
        var a = supervisor.analyze(incident);
        var e = repo.findById(incident.id()).orElseGet(IncidentEntity::new);
        e.id = incident.id(); e.serviceName = incident.serviceName(); e.severity = a.severity(); e.owner = a.owner();
        repo.save(e);
        return a;
    }

    /** Ranks concurrent tickets by SLA burn; flags those past 70%. */
    @PostMapping("/sla/contention")
    List<SlaStatus> contention(@RequestBody List<Ticket> tickets) {
        return tickets.stream().map(t -> {
            double burn = engine.burnRate(t.severity(), Duration.ofMinutes(t.elapsedMinutes()));
            long w = t.severity().resolve.toMinutes(), m = t.elapsedMinutes();
            long next = m < w / 2 ? w / 2 : m < w * 3 / 4 ? w * 3 / 4 : w;
            return new SlaStatus(t.id(), burn, burn > 0.7, next);
        }).sorted(Comparator.comparingDouble(SlaStatus::burnRate).reversed()).toList();
    }

    @GetMapping("/approvals")
    Collection<ApprovalService.PendingApprovalAction> pending() { return approvals.all(); }

    @PostMapping("/approvals/{id}/approve")
    ResponseEntity<ApprovalService.PendingApprovalAction> approve(@PathVariable String id) {
        return ResponseEntity.of(approvals.approve(id));
    }
}
