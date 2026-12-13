package com.prodops.sentinel.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "approval")
public class ApprovalEntity {
    @Id public String id;
    public String incidentId;
    @Column(length = 2000) public String action;
    public boolean approved;
    public Instant createdAt = Instant.now(), approvedAt;
}
