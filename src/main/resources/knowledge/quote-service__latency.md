# KEDB: Quote latency above 10s (illustrative)
Severity: P2 when agents can still quote. Domain: PolicyCore.
## L1
Probe and latency dashboard. Confirm the workaround (saved quotes, retry).
## L2
APM slow spans, database slow queries, cache hit rate, GC pauses.
## Mitigation (approval needed)
Restore previous cache configuration, then scale out.
## Escalate to L3 when
A query plan regression or memory growth traces to a release.
