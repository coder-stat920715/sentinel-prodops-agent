package com.prodops.sentinel.service;

import com.prodops.sentinel.domain.Domain.*;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SeverityAndSlaEngine {
    private static final List<String> CRITICAL = List.of("policy issuance down", "claims payout fail", "payment gateway outage");
    private static final List<String> HIGH = List.of("latency", "batch fail", "degraded", "timeout");

    public Severity classify(Incident i) {
        String text = (i.title() + " " + i.description()).toLowerCase();
        if (i.regulatoryBreach() || i.usersImpactedPercent() > 25 || CRITICAL.stream().anyMatch(text::contains)) return Severity.P1;
        if (HIGH.stream().anyMatch(text::contains)) return i.workaround() ? Severity.P2 : Severity.P1;
        return text.contains("cosmetic") || text.contains("documentation") ? Severity.P4 : Severity.P3;
    }

    public double burnRate(Severity s, Duration elapsed) {
        return (double) elapsed.toSeconds() / s.resolve.toSeconds();
    }
}
