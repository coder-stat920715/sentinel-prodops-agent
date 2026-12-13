package com.prodops.sentinel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.prodops.sentinel.domain.Domain.*;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class SeverityAndSlaEngineTest {
    private final SeverityAndSlaEngine engine = new SeverityAndSlaEngine();

    @Test void wideImpactIsP1() {
        assertEquals(Severity.P1, engine.classify(new Incident("1", "Errors", "x", "Claims", "claims-service", 30, false, true)));
    }
    @Test void burnRateUsesResolutionWindow() {
        assertEquals(0.5, engine.burnRate(Severity.P2, Duration.ofMinutes(120)));
    }
}
