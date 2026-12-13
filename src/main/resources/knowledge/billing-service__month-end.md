# SOP: Month-end billing batch (illustrative)
Severity: P2 with a workaround, P1 if regulatory deadlines are at risk. Domain: Billing.
## L1
Job status, last successful partition, upstream file arrival.
## L2
Read failed-item logs. Confirm idempotency keys before any rerun. Compare record counts and totals.
## Mitigation (approval needed)
Restart from the last checkpoint. Never rerun a whole non-idempotent batch.
## Verify recovery
Control totals match, no duplicate charges, finance informed.
