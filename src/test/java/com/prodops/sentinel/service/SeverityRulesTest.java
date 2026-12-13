package com.prodops.sentinel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.prodops.sentinel.domain.Domain.*;
import org.junit.jupiter.api.Test;

class SeverityRulesTest {
    private final SeverityAndSlaEngine engine = new SeverityAndSlaEngine();

    private Severity classify(String title, boolean workaround) {
        return engine.classify(new Incident("i", title, "x", "Claims", "claims-service", 1, false, workaround));
    }

    @Test void gatewayOutageIsP1() { assertEquals(Severity.P1, classify("Payment gateway outage", true)); }
    @Test void latencyWithWorkaroundIsP2() { assertEquals(Severity.P2, classify("Quote latency", true)); }
    @Test void latencyWithoutWorkaroundIsP1() { assertEquals(Severity.P1, classify("Quote latency", false)); }
    @Test void cosmeticIsP4() { assertEquals(Severity.P4, classify("Cosmetic label", true)); }
}
