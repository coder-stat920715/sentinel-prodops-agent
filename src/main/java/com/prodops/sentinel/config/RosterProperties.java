package com.prodops.sentinel.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("sentinel")
public record RosterProperties(List<Engineer> roster) {
    /** onCallRank: 1 primary, 2 secondary, 0 not on call. */
    public record Engineer(String name, String skill, int onCallRank, String zone) {}
}
