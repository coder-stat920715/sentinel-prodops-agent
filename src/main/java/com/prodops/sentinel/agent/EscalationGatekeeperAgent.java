package com.prodops.sentinel.agent;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class EscalationGatekeeperAgent {
    public enum Defect { NONE, CODE_DEFECT, RACE_CONDITION, MEMORY_LEAK, SCHEMA_BUG }
    public record Evidence(String incidentId, boolean healthChecked, boolean probesChecked, boolean knownErrorSearched,
            boolean permissionsVerified, boolean tracesCorrelated, boolean payloadValidated, boolean dbStateVerified,
            boolean mitigationTried, Defect defect, String stackTrace, String version, String commit,
            String reproductionPayload, List<String> similarIncidents, String suggestedFix) {}
    public record Decision(String tier, List<String> missing, Evidence dossier) {}

    public Decision evaluate(Evidence e) {
        var l1 = new ArrayList<String>();
        if (!e.healthChecked()) l1.add("service health");
        if (!e.probesChecked()) l1.add("synthetic probes");
        if (!e.knownErrorSearched()) l1.add("known-error match");
        if (!e.permissionsVerified()) l1.add("user permissions");
        if (!l1.isEmpty()) return new Decision("L1", l1, null);
        var l2 = new ArrayList<String>();
        if (!e.tracesCorrelated()) l2.add("trace correlation");
        if (!e.payloadValidated()) l2.add("payload validation");
        if (!e.dbStateVerified()) l2.add("read-only DB check");
        if (!e.mitigationTried()) l2.add("cache/config mitigation");
        if (e.defect() == null || e.defect() == Defect.NONE) l2.add("confirmed defect type");
        if (blank(e.stackTrace())) l2.add("stack trace");
        if (blank(e.version()) || blank(e.commit())) l2.add("version and commit");
        if (blank(e.reproductionPayload())) l2.add("reproduction payload");
        if (!l2.isEmpty()) return new Decision("L2", l2, null);
        return new Decision("L3", List.of(), new Evidence(e.incidentId(), true, true, true, true, true, true, true, true,
                e.defect(), sanitize(e.stackTrace()), e.version(), e.commit(), sanitize(e.reproductionPayload()),
                e.similarIncidents(), e.suggestedFix()));
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }

    /** Best-effort masking of emails and IDs; not a full PII scrubber. */
    static String sanitize(String s) {
        return s.replaceAll("[\\w.+-]+@[\\w.-]+", "<email>").replaceAll("\\b(?:[A-Z]{2,4}-)?\\d{6,}\\b", "<id>");
    }
}
