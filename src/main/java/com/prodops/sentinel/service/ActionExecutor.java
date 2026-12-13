package com.prodops.sentinel.service;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Sends approved actions to your automation webhook. Without one, nothing is executed. */
@Component
public class ActionExecutor {
    @Value("${ACTION_WEBHOOK_URL:}") String url;

    public String execute(String approvalId, String incidentId, String action) {
        if (url.isBlank()) return "SIMULATED, nothing executed";
        RestClient.create(url).post().header("Idempotency-Key", approvalId).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("incidentId", incidentId, "action", action)).retrieve().toBodilessEntity();
        return "accepted by webhook";
    }
}
