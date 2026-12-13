package com.prodops.sentinel;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "incident")
public class IncidentEntity {
    @Id String id;
    String serviceName, owner;
    @Enumerated(EnumType.STRING) Domain.Severity severity;
    @Enumerated(EnumType.STRING) SupportTier tier = SupportTier.L1;
    @Enumerated(EnumType.STRING) IncidentStatus status = IncidentStatus.OPEN;
    @Enumerated(EnumType.STRING) SlaState slaState = SlaState.ON_TRACK;
    Instant openedAt = Instant.now();
}
