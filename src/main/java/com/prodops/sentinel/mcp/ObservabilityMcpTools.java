package com.prodops.sentinel.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

/** Read-only. Splunk, Prometheus, Elasticsearch and Datadog monitors are real when a URL is configured; everything else is SIMULATED. */
@Component
public class ObservabilityMcpTools {
    @Value("${ELASTIC_URL:}") String elasticUrl;
    @Value("${ELASTIC_API_KEY:}") String elasticKey;
    @Value("${DATADOG_URL:}") String datadogUrl;
    @Value("${DATADOG_API_KEY:}") String datadogKey;
    @Value("${DATADOG_APP_KEY:}") String datadogAppKey;
    @Value("${DEPLOY_REGISTRY_URL:}") String registryUrl;
    @Value("${ITSM_URL:}") String itsmUrl;
    @Value("${SPLUNK_URL:}") String splunkUrl;
    @Value("${SPLUNK_TOKEN:}") String splunkToken;
    @Value("${PROMETHEUS_URL:}") String prometheusUrl;

    @McpTool(name = "splunk_search", description = "Search recent logs by service, correlationId, policyNumber or claimId")
    public String splunk(@McpToolParam(description = "service name or identifier") String term) {
        safe(term);
        if (splunkUrl.isBlank()) return "SIMULATED " + term + ": 42x SQLTransientConnectionException, pool exhausted";
        var form = new LinkedMultiValueMap<String, String>();
        form.add("search", "search \"" + term + "\" (ERROR OR WARN) | head 20");
        form.add("earliest_time", "-1h");
        form.add("output_mode", "json");
        return cap(RestClient.builder().baseUrl(splunkUrl).build().post().uri("/services/search/jobs/export")
                .header("Authorization", "Bearer " + splunkToken)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(String.class));
    }

    @McpTool(name = "service_metrics", description = "p99 latency and 5xx rate for a service")
    public String metrics(@McpToolParam(description = "service name") String service) {
        safe(service);
        if (prometheusUrl.isBlank()) return "SIMULATED " + service + ": p99=8.4s (baseline 0.9s), 5xx=7% (baseline 0.2%), restarts=3";
        return "p99: " + query("histogram_quantile(0.99, sum by (le) (rate(http_server_requests_seconds_bucket{application=\"" + service + "\"}[5m])))")
                + "\n5xx/s: " + query("sum(rate(http_server_requests_seconds_count{application=\"" + service + "\",status=~\"5..\"}[5m]))");
    }

    @McpTool(name = "stack_traces", description = "Kibana/Elasticsearch exception signatures")
    public String traces(@McpToolParam(description = "service name") String service) {
        safe(service);
        if (!elasticUrl.isBlank()) return cap(RestClient.builder().baseUrl(elasticUrl).build().get()
                .uri(b -> b.path("/logs-*/_search").queryParam("q", "{q}").queryParam("size", 10)
                        .build("service.name:\"" + service + "\" AND log.level:error"))
                .header("Authorization", "ApiKey " + elasticKey).retrieve().body(String.class));
        return "SIMULATED " + service + ": HikariPool timeout at PayoutRepository.lockClaim";
    }

    @McpTool(name = "apm_bottlenecks", description = "Datadog monitor status; simulated APM data when unconfigured")
    public String apm(@McpToolParam(description = "service name") String service) {
        safe(service);
        if (!datadogUrl.isBlank()) return cap(RestClient.builder().baseUrl(datadogUrl).build().get()
                .uri(b -> b.path("/api/v1/monitor/search").queryParam("query", "{q}").build("service:" + service))
                .header("DD-API-KEY", datadogKey).header("DD-APPLICATION-KEY", datadogAppKey)
                .retrieve().body(String.class));
        return "SIMULATED " + service + ": SELECT FOR UPDATE 6.2s; synthetic payout check FAILING";
    }

    @McpTool(name = "recent_deployments", description = "Releases and feature flags (simulated)")
    public String deployments(@McpToolParam(description = "service name") String service) {
        safe(service);
        if (!registryUrl.isBlank()) return fetch(registryUrl, service);
        return "SIMULATED " + service + ": v2.14.0 (commit a1b2c3d) deployed 35 min ago; flag async-payout=ON";
    }

    @McpTool(name = "itsm_history", description = "External ITSM tickets for a service")
    public String itsm(@McpToolParam(description = "service name") String service) {
        safe(service);
        return itsmUrl.isBlank() ? "ITSM not configured" : fetch(itsmUrl, service);
    }

    /** Generic contract: GET {baseUrl}?service=name */
    private String fetch(String url, String service) {
        return cap(RestClient.create(url).get().uri(b -> b.queryParam("service", "{s}").build(service))
                .retrieve().body(String.class));
    }

    private String query(String q) {
        return cap(RestClient.builder().baseUrl(prometheusUrl).build().get()
                .uri(b -> b.path("/api/v1/query").queryParam("query", "{q}").build(q))
                .retrieve().body(String.class));
    }

    private static void safe(String s) {
        if (s == null || !s.matches("[A-Za-z0-9_-]{1,64}")) throw new IllegalArgumentException("Invalid search term");
    }

    private static String cap(String s) { return s == null ? "no data" : s.substring(0, Math.min(s.length(), 4000)); }
}
