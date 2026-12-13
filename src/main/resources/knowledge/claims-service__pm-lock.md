# Post-mortem (illustrative) P1 payouts
Impact: payouts stalled
Root cause: DB lock held across remote call
Fix: shorten transaction
