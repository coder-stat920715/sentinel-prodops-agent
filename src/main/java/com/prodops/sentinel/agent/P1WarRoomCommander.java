package com.prodops.sentinel.agent;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class P1WarRoomCommander {
    public record P1(String incidentId, String impact, String actionsTaken, String eta) {}
    public record WarRoom(List<String> mitigationFirst, List<String> tracks, String executiveUpdate, String rcaTemplate) {}

    public WarRoom plan(P1 p) {
        return new WarRoom(
                List.of("Roll back or disable flag (approval required)", "Trip circuit breaker", "Reroute traffic", "Scale out pods"),
                List.of("Infra/DB", "Recent release", "Downstream vendor"),
                "%s | Impact: %s | Actions: %s | Next checkpoint: 15 min | ETA: %s"
                        .formatted(p.incidentId(), p.impact(), p.actionsTaken(), p.eta()),
                "# Blameless RCA " + p.incidentId() + "\nImpact:\nTimeline:\nWhy 1:\nWhy 2:\nWhy 3:\nWhy 4:\nWhy 5:\nActions and owners:");
    }
}
