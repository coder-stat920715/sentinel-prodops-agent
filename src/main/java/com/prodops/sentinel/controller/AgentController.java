package com.prodops.sentinel.controller;

import com.prodops.sentinel.agent.AgentOrchestrator;

import org.springframework.web.bind.annotation.*;

@RestController
public class AgentController {
    private final AgentOrchestrator agents;
    public AgentController(AgentOrchestrator agents) { this.agents = agents; }

    @PostMapping("/api/v1/agents/{agent}/{incidentId}")
    String run(@PathVariable AgentOrchestrator.Agent agent, @PathVariable String incidentId, @RequestBody String context) {
        return agents.run(agent, incidentId, context);
    }
}
