# SOP: Policy issuance failure (illustrative)
Severity: P1. Domain: PolicyCore.
## L1
Health, synthetic issue-policy probe, scope by product and region.
## L2
Trace one failed quote through rating, underwriting and document generation. Validate payload against the current schema.
## Mitigation (approval needed)
Roll back the last release or disable the new product flag. Queue requests for replay.
## Verify recovery
Issue a test policy. Reconcile queued requests: no duplicate policy numbers, no premium charged without a policy.
