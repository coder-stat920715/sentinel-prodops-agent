package com.prodops.sentinel.domain;

import jakarta.validation.constraints.*;
import java.time.Duration;
import java.util.List;

public final class Domain {
    private Domain() {}

    public enum Severity {
        P1(15, 240), P2(30, 240), P3(240, 1440), P4(1440, 7200);
        public final Duration ack, resolve;
        Severity(int a, int r) { ack = Duration.ofMinutes(a); resolve = Duration.ofMinutes(r); }
    }

    public record Incident(@NotBlank String id, @NotBlank String title, @NotBlank String description,
            @NotBlank String domain, @NotBlank @Pattern(regexp = "[a-z0-9-]+") String serviceName,
            @Min(0) @Max(100) int usersImpactedPercent, boolean regulatoryBreach, boolean workaround) {}

    public record Analysis(String incidentId, Severity severity, String owner, String findings,
            List<String> citations, String approvalId) {}
}
