# KBQ1 — an unchanged book-panel draw creates a node

Finding: HCT1's full `KeptCheck`, on core model `4442d2273` and main 0.9.249,
section 58, month 5510. The 23rd of 25 unchanged draws allocates a node. The
failure is at KeptCheck's unchanged-draw assertion, not a monthly reuse bound.
The initial draw makes 60 nodes; all 1,434 nodes are handed back over the month
draws, the top holds 25/25, repeated blocks are zero, and section 59's kept/fresh
signature and all three pixel comparisons pass. The failing draw's made-node
receipt is not printed, so its node and cause are not yet established.

Cause it before mending it. Print the made/dropped names and count on the first
unchanged draw that allocates. Record `getRate()-ceilingRate()` and `atCeiling()`
before the page's book strike, between page and head strikes, and after. The
two monthly blocks that allocate make “Your rate is pinned at the top of the
curve” and “Your rate ›”; that band is a candidate, not a proved cause.
`bookPage` and the panel head both call `g.bookDesk()`, which re-prices the debt
market and updates interest. Trace actual inputs and outputs; do not assume
feedback from this fact alone.

Keep the unchanged-draw law hard. A controlled fixture must cause the observed
condition and go red before its repair. Preserve kept/fresh signatures, pixels,
hand/hover, money and save checks. No class-wide Kept exemption: FS5H covers
other named sections, not this finding. The HCT1 log is
`cl-HCT1/target/checks/KeptCheck.log` (2026-12-02), lines around 6909.

For the manual: none; this is a render/quote-purity investigation.
