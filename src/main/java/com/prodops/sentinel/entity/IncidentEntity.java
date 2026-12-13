package com.prodops.sentinel.entity;

import com.prodops.sentinel.domain.Domain;
import com.prodops.sentinel.domain.enums.IncidentStatus;
import com.prodops.sentinel.domain.enums.SlaState;
import com.prodops.sentinel.domain.enums.SupportTier;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "incident")
public class IncidentEntity {
    @Id public String id;
    public String serviceName, owner;
    @Enumerated(EnumType.STRING) public Domain.Severity severity;
    @Enumerated(EnumType.STRING) public SupportTier tier = SupportTier.L1;
    @Enumerated(EnumType.STRING) public IncidentStatus status = IncidentStatus.OPEN;
    @Enumerated(EnumType.STRING) public SlaState slaState = SlaState.ON_TRACK;
    public Instant openedAt = Instant.now();
}
