package com.prodops.sentinel;

import jakarta.persistence.*;
import java.time.Instant;

@Entity(name = "approval")
public class ApprovalEntity {
    @Id String id;
    String incidentId;
    @Column(length = 2000) String action;
    boolean approved;
    Instant createdAt = Instant.now(), approvedAt;
}
