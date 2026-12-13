package com.prodops.sentinel.agent;

import com.prodops.sentinel.config.RosterProperties;
import com.prodops.sentinel.service.SeverityAndSlaEngine;

import static org.junit.jupiter.api.Assertions.*;
import com.prodops.sentinel.domain.Domain.*;
import com.prodops.sentinel.config.RosterProperties.Engineer;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoutingAndSlaPlanTest {
    @Test void urgentTicketsGetPrimaryAndSecondary() {
        var router = new TeamRoutingAgent(new RosterProperties(List.of(
                new Engineer("A", "Claims", 1, "UTC"), new Engineer("B", "Billing", 2, "UTC"))));
        var incident = new Incident("i", "t", "d", "Billing", "billing-service", 1, false, true);
        assertEquals("A (secondary: B)", router.assign(incident, Severity.P1));
    }

    @Test void moreCriticalP2IsRankedFirst() {
        var orchestrator = new ParallelSlaOrchestrator(null, new SeverityAndSlaEngine(), null, null);
        var plan = orchestrator.split(List.of(
                new ParallelSlaOrchestrator.Contender("report", 60, 1, 1),
                new ParallelSlaOrchestrator.Contender("billing", 60, 5, 20)));
        assertEquals("billing", plan.get(0).id());
        assertNotEquals(plan.get(0).primary(), plan.get(0).reviewer());
    }
}
