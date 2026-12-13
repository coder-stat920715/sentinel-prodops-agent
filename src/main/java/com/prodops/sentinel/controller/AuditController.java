package com.prodops.sentinel.controller;

import com.prodops.sentinel.entity.AuditEvent;
import com.prodops.sentinel.service.AuditService;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuditController {
    private final AuditService audit;
    public AuditController(AuditService audit) { this.audit = audit; }

    @GetMapping("/api/v1/incidents/{id}/audit")
    List<AuditEvent> history(@PathVariable String id) { return audit.history(id); }
}
