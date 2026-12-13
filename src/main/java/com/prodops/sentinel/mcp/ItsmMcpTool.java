package com.prodops.sentinel.mcp;

import com.prodops.sentinel.domain.enums.IncidentStatus;
import com.prodops.sentinel.repository.IncidentRepository;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class ItsmMcpTool {
    private final IncidentRepository repo;
    public ItsmMcpTool(IncidentRepository repo) { this.repo = repo; }

    @McpTool(name = "open_incidents", description = "Up to 20 open incidents from the local ticket store")
    public String open() {
        return repo.findByStatus(IncidentStatus.OPEN).stream().limit(20)
                .map(i -> i.id + " " + i.severity + " " + i.serviceName + " " + i.tier)
                .reduce("", (a, b) -> a + b + "\n");
    }
}
