# SOP: Payment gateway outage (illustrative)
Severity: P1. Domain: Integrations.
## L1
Vendor status page, synthetic payment, affected methods and regions.
## L2
Group gateway response codes. Separate timeouts (outcome unknown) from declines.
## Mitigation (approval needed)
Open the circuit breaker, fail over provider, queue collections.
## Verify recovery
Reconcile unknown outcomes with the vendor before retrying, to avoid double charges.
