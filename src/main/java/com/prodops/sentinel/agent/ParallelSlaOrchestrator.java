package com.prodops.sentinel.agent;

import com.prodops.sentinel.domain.Domain;
import com.prodops.sentinel.domain.enums.IncidentStatus;
import com.prodops.sentinel.domain.enums.SlaState;
import com.prodops.sentinel.repository.IncidentRepository;
import com.prodops.sentinel.service.ApprovalService;
import com.prodops.sentinel.service.SeverityAndSlaEngine;

import java.time.Duration;
import java.util.*;
import java.util.stream.IntStream;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ParallelSlaOrchestrator {
    public record Contender(String id, long elapsedMinutes, int financialOrRegulatory, int usersImpactedPercent) {}
    public record Assignment(String id, double score, String primary, String reviewer) {}
    private static final List<String> ENGINEERS = List.of("Asha", "Ben", "Chen", "Dia");
    private final IncidentRepository repo;
    private final SeverityAndSlaEngine engine;
    private final ClientCommsAgent comms;
    private final ApprovalService approvals;
    public ParallelSlaOrchestrator(IncidentRepository repo, SeverityAndSlaEngine engine, ClientCommsAgent comms, ApprovalService approvals) {
        this.repo = repo; this.engine = engine; this.comms = comms; this.approvals = approvals;
    }

    /** Score = burn + criticality (0-5, scaled) + blast radius. */
    public List<Assignment> split(List<Contender> p2s) {
        record Scored(String id, double score) {}
        var ranked = p2s.stream().map(c -> new Scored(c.id(),
                        engine.burnRate(Domain.Severity.P2, Duration.ofMinutes(c.elapsedMinutes()))
                                + c.financialOrRegulatory() / 5.0 + c.usersImpactedPercent() / 100.0))
                .sorted(Comparator.comparingDouble(Scored::score).reversed()).toList();
        int n = ENGINEERS.size();
        return IntStream.range(0, ranked.size()).mapToObj(i -> new Assignment(ranked.get(i).id(), ranked.get(i).score(),
                ENGINEERS.get(i % n), ENGINEERS.get((i + n / 2) % n))).toList();
    }

    /** Queues work for approval; nothing is sent from here. */
    private void followUp(String id, SlaState state) {
        try {
            if (state == SlaState.UPDATE_50 || state == SlaState.UPDATE_75) {
                comms.draft(id, "Incident " + id + " is still open. SLA checkpoint: " + state + ". Impact and ETA: unknown.");
            } else if (state == SlaState.AT_RISK) {
                approvals.request(id, "ESCALATE_SLA_BREACH_RISK");
            }
        } catch (RuntimeException e) {
            LoggerFactory.getLogger(getClass()).error("SLA follow-up failed for {}; handle manually", id, e);
        }
    }

    @Scheduled(fixedDelay = 60_000)
    void watch() {
        for (var i : repo.findByStatus(IncidentStatus.OPEN)) {
            double b = engine.burnRate(i.severity, Duration.between(i.openedAt, java.time.Instant.now()));
            var state = b >= 1 ? SlaState.BREACHED : b >= .75 ? SlaState.UPDATE_75 : b > .7 ? SlaState.AT_RISK
                    : b >= .5 ? SlaState.UPDATE_50 : SlaState.ON_TRACK;
            if (state != i.slaState) {
                i.slaState = state;
                repo.save(i);
                LoggerFactory.getLogger(getClass()).warn("SLA alert {} {} {}", i.id, i.severity, state);
                if (i.severity == Domain.Severity.P2 && !i.id.startsWith("SIM-")) followUp(i.id, state);
            }
        }
    }
}
