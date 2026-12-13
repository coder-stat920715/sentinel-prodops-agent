package com.prodops.sentinel;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuditController {
    private final AuditRepository repo;
    AuditController(AuditRepository repo) { this.repo = repo; }

    @GetMapping("/api/v1/incidents/{id}/audit")
    List<AuditEvent> history(@PathVariable String id) { return repo.findByIncidentIdOrderByAt(id); }

    void record(String incidentId, String detail) {
        var e = new AuditEvent();
        e.incidentId = incidentId;
        e.detail = detail.length() > 2000 ? detail.substring(0, 2000) : detail;
        repo.save(e);
    }
}
