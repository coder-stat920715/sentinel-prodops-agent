package com.prodops.sentinel;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "audit_event")
public class AuditEvent {
    @Id @GeneratedValue Long id;
    public String incidentId;
    @Column(length = 2000) public String detail;
    public Instant at = Instant.now();
}
