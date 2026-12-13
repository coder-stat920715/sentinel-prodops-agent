package com.prodops.sentinel.controller;

import com.prodops.sentinel.agent.AgentOrchestrator;
import com.prodops.sentinel.agent.EscalationGatekeeperAgent;
import com.prodops.sentinel.agent.P1WarRoomCommander;
import com.prodops.sentinel.agent.PostDeploymentTriageAgent;
import com.prodops.sentinel.domain.enums.SupportTier;
import com.prodops.sentinel.repository.IncidentRepository;
import com.prodops.sentinel.service.AuditService;

import com.prodops.sentinel.domain.Domain.Incident;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class WorkflowController {
    private final EscalationGatekeeperAgent gate;
    private final PostDeploymentTriageAgent postDeploy;
    private final P1WarRoomCommander warRoom;

    private final IncidentRepository repo;
    private final AuditService audit;
    private final AgentOrchestrator agents;

    public WorkflowController(EscalationGatekeeperAgent g, PostDeploymentTriageAgent p, P1WarRoomCommander w,
            IncidentRepository r, AuditService a, AgentOrchestrator o) {
        agents = o;
        repo = r; audit = a;
        gate = g; postDeploy = p; warRoom = w;
    }

    @PostMapping("/escalations")
    EscalationGatekeeperAgent.Decision escalate(@RequestBody EscalationGatekeeperAgent.Evidence e) {
        var d = gate.evaluate(e);
        var tier = SupportTier.valueOf(d.tier());
        repo.findById(e.incidentId()).ifPresent(i -> {
            if (tier.compareTo(i.tier) > 0) { i.tier = tier; repo.save(i); }
        });
        audit.record(e.incidentId(), "gate " + tier + " missing " + d.missing());
        if (tier == SupportTier.L3) agents.run(AgentOrchestrator.Agent.L3_DOSSIER, e.incidentId(), d.dossier().toString());
        return d;
    }

    @PostMapping("/post-deployment")
    PostDeploymentTriageAgent.Result complaint(@RequestBody PostDeploymentTriageAgent.Complaint c) { return postDeploy.triage(c); }

    @PostMapping("/war-room")
    P1WarRoomCommander.WarRoom p1(@RequestBody P1WarRoomCommander.P1 p) { return warRoom.plan(p); }

    /** Groups tickets with the same service and title (digits ignored) as one problem. */
    @PostMapping("/incidents/group")
    Map<String, List<String>> group(@RequestBody List<Incident> batch) {
        return batch.stream().collect(Collectors.groupingBy(
                i -> i.serviceName() + ": " + i.title().toLowerCase().replaceAll("\\d+", "#"),
                Collectors.mapping(Incident::id, Collectors.toList())));
    }
}
