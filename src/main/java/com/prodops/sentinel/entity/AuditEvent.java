package com.prodops.sentinel.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "audit_event")
public class AuditEvent {
    @Id @GeneratedValue public Long id;
    public String incidentId;
    @Column(length = 2000) public String detail;
    public Instant at = Instant.now();
}
