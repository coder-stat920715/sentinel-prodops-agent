# KEDB: Claims payout connection pool exhaustion (illustrative)
Severity: P1 when payouts fail. Domain: Claims.
## Symptoms
Payouts stuck in PENDING, `SQLTransientConnectionException`, p99 above 5s, pod restarts.
## L1
Service health and synthetic payout probe. Confirm the user's payout permission. Check for a recent release.
## L2
Splunk by claimId and correlationId. Read-only check of blocked sessions in `pg_stat_activity`. Compare pool active vs max.
## Mitigation (approval needed)
Disable flag `async-payout`, or roll back. Scale pods only if the database has spare connections.
## Escalate to L3 when
A lock is held across a remote call, or connections leak after traffic drops.
## Verify recovery
Probe passes, pool waiters are zero, stuck payouts reconciled without duplicate payment.
