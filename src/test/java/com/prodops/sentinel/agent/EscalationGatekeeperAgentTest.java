package com.prodops.sentinel.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.prodops.sentinel.agent.EscalationGatekeeperAgent.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class EscalationGatekeeperAgentTest {
    private final EscalationGatekeeperAgent gate = new EscalationGatekeeperAgent();

    private Evidence evidence(boolean l1, Defect defect) {
        return new Evidence("i", l1, true, true, true, true, true, true, true, defect,
                "at A.b for jo@x.com", "1.0", "abc", "claim 1234567", List.of(), "fix");
    }

    @Test void missingL1CheckStaysAtL1() {
        assertEquals("L1", gate.evaluate(evidence(false, Defect.RACE_CONDITION)).tier());
    }
    @Test void noDefectStaysAtL2() {
        assertEquals("L2", gate.evaluate(evidence(true, Defect.NONE)).tier());
    }
    @Test void provenDefectReachesL3AndIsMasked() {
        var d = gate.evaluate(evidence(true, Defect.RACE_CONDITION));
        assertEquals("L3", d.tier());
        assertEquals("claim <id>", d.dossier().reproductionPayload());
    }
}
