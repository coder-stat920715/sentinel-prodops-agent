package com.prodops.sentinel.controller;

import com.prodops.sentinel.agent.ClientCommsAgent;
import com.prodops.sentinel.agent.ParallelSlaOrchestrator;
import com.prodops.sentinel.agent.TeamRoutingAgent;
import com.prodops.sentinel.domain.Domain;
import com.prodops.sentinel.domain.enums.IncidentStatus;
import com.prodops.sentinel.entity.IncidentEntity;
import com.prodops.sentinel.repository.IncidentRepository;
import com.prodops.sentinel.service.ApprovalService;
import com.prodops.sentinel.service.SeverityAndSlaEngine;

import java.util.*;
import java.util.stream.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class OperationsController {
    private final IncidentRepository repo;
    private final SeverityAndSlaEngine engine;
    private final TeamRoutingAgent router;
    private final ParallelSlaOrchestrator sla;
    private final ClientCommsAgent comms;
    public OperationsController(IncidentRepository r, SeverityAndSlaEngine e, TeamRoutingAgent t,
            ParallelSlaOrchestrator s, ClientCommsAgent c) {
        repo = r; engine = e; router = t; sla = s; comms = c;
    }

    /** Seeds synthetic tickets without calling the LLM. */
    @PostMapping("/simulate")
    Map<Domain.Severity, Long> simulate(@RequestParam(defaultValue = "500") int count) {
        var domains = List.of("Claims", "PolicyCore", "Billing", "Integrations");
        var titles = List.of("payment gateway outage", "quote latency", "report delayed", "cosmetic label");
        var batch = IntStream.range(0, Math.clamp(count, 1, 2000)).mapToObj(n -> {
            var i = new Domain.Incident("SIM-" + n, titles.get(n % 20 == 0 ? 0 : 1 + n % 3), "simulated",
                    domains.get(n % 4), "sim-service", 1, false, true);
            var e = new IncidentEntity();
            e.id = i.id(); e.serviceName = i.serviceName();
            e.severity = engine.classify(i); e.owner = router.assign(i, e.severity);
            return e;
        }).toList();
        repo.saveAll(batch);
        return batch.stream().collect(Collectors.groupingBy(e -> e.severity, Collectors.counting()));
    }

    @PostMapping("/incidents/{id}/resolve")
    ResponseEntity<String> resolve(@PathVariable String id) {
        return ResponseEntity.of(repo.findById(id).map(e -> {
            e.status = IncidentStatus.RESOLVED;
            repo.save(e);
            return "resolved";
        }));
    }

    @PostMapping("/sla/plan")
    List<ParallelSlaOrchestrator.Assignment> plan(@RequestBody List<ParallelSlaOrchestrator.Contender> p2s) { return sla.split(p2s); }

    @PostMapping("/comms/{incidentId}")
    ApprovalService.PendingApprovalAction draft(@PathVariable String incidentId, @RequestBody String facts) {
        return comms.draft(incidentId, facts);
    }
}
