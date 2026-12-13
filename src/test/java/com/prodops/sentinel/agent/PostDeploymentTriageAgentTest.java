package com.prodops.sentinel.agent;

import com.prodops.sentinel.service.ApprovalService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;

class PostDeploymentTriageAgentTest {
    @Test void flaggedRegressionUsesKillSwitch() {
        var approvals = mock(ApprovalService.class);
        when(approvals.request(anyString(), anyString()))
                .thenReturn(new ApprovalService.PendingApprovalAction("a", "i", "x", false));
        var result = new PostDeploymentTriageAgent(approvals)
                .triage(new PostDeploymentTriageAgent.Complaint("i", 30, 0.2, 7, true));
        assertEquals("FEATURE_FLAG_KILL_SWITCH", result.recommendation());
    }
}
