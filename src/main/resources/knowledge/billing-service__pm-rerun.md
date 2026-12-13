# Post-mortem (illustrative) P2 month-end
Impact: batch overran
Root cause: non-idempotent retry
Fix: idempotency keys
