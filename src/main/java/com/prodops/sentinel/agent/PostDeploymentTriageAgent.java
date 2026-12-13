package com.prodops.sentinel.agent;

import com.prodops.sentinel.service.ApprovalService;

import org.springframework.stereotype.Component;

@Component
public class PostDeploymentTriageAgent {
    public record Complaint(String incidentId, long minutesSinceDeploy, double errorRateBefore,
            double errorRateAfter, boolean featureFlagged) {}
    public record Result(String recommendation, String clientDraft, String rollbackApprovalId, String emailApprovalId) {}

    private final ApprovalService approvals;
    public PostDeploymentTriageAgent(ApprovalService approvals) { this.approvals = approvals; }

    public Result triage(Complaint c) {
        boolean correlated = c.minutesSinceDeploy() >= 0 && c.minutesSinceDeploy() <= 1440
                && c.errorRateAfter() > 2 * Math.max(c.errorRateBefore(), 0.1);
        String action = !correlated ? "TARGETED_HOTFIX_INVESTIGATION"
                : c.featureFlagged() ? "FEATURE_FLAG_KILL_SWITCH" : "IMMEDIATE_ROLLBACK";
        String draft = "We're sorry for the disruption. We have received your report (" + c.incidentId()
                + ") and are investigating its impact. We will send you an update, including any workaround "
                + "and expected fix time, within 30 minutes.";
        return new Result(action, draft,
                correlated ? approvals.request(c.incidentId(), action).id() : null,
                approvals.request(c.incidentId(), "SEND_CLIENT_EMAIL: " + draft).id());
    }
}
