package com.prodops.sentinel.agent;

import com.prodops.sentinel.config.RosterProperties;

import com.prodops.sentinel.domain.Domain.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class TeamRoutingAgent {
    private final List<RosterProperties.Engineer> roster;

    public TeamRoutingAgent(RosterProperties props) {
        roster = props.roster();
        if (roster == null || roster.stream().filter(e -> e.onCallRank() > 0).count() < 2) {
            throw new IllegalStateException("sentinel.roster needs a primary and a secondary on-call engineer");
        }
    }

    private static boolean onShift(RosterProperties.Engineer e) {
        int h = LocalTime.now(ZoneId.of(e.zone())).getHour();
        return h >= 9 && h < 18;
    }

    private final Map<String, Integer> load = new HashMap<>();

    /** P1/P2 go to primary on-call with secondary named; others by skill, shift, then load. */
    public synchronized String assign(Incident i, Severity s) {
        if (s == Severity.P1 || s == Severity.P2) {
            var onCall = roster.stream().filter(e -> e.onCallRank() > 0)
                    .sorted(Comparator.comparingInt(RosterProperties.Engineer::onCallRank)).toList();
            load.merge(onCall.get(0).name(), 1, Integer::sum);
            return onCall.get(0).name() + " (secondary: " + onCall.get(1).name() + ")";
        }
        var pick = roster.stream().min(Comparator
                .<RosterProperties.Engineer, Boolean>comparing(e -> !e.skill().equalsIgnoreCase(i.domain()))
                .thenComparing(e -> !onShift(e))
                .thenComparing(e -> load.getOrDefault(e.name(), 0))).orElseThrow();
        load.merge(pick.name(), 1, Integer::sum);
        return pick.name();
    }
}
