# UXE3 — The console's laid-out debt cells

Found while mending REV-UXE2's real-window guard, outside UXE2's single-screen painters.

## The finding

At UXE2 `34eb3482a`, the price-path fixture leaves two added 1,000-face term
lines in the young city while later checks advance months and read the
console's wings. DrawnEdgeCheck reports **14 identical 2 px overruns** in
map mode with quick build on the right, at 1536×864 and 1536×960. One read:
the left wing is `[402, 784, 352×72]`, while its clickable figure Column is
`[688, 798, 68×34]`: it ends at x=756, beyond the wing's x=754.

The [retained suite](../studies/uxe2/checks/review-precleanup-suite.txt)
contains every failing case. The run used the [original Finances date
placement](../studies/uxe2/checks/review-finances-reverted.txt) only to prove
the separate date guard red; that change does not paint the console.
Full log: `target/uxe2/review-precleanup-evidence/DrawnEdgeCheck.log` in
the UXE2 worktree. The box run is `check-UXE2.lvhXgv`.

## Build to the cause

Reproduce the debt-bearing wing case on then-current main and retain a
caused regression. Read the exact debt figure and its laid-out cell,
including padding and JavaFX's snapped minima. `BottomConsole.figures`
packs measured widths; a raw-width versus snapped-cell difference is a
hypothesis, not yet a diagnosis. No stale ticket or dock causes this:
the existing ground-open step clears the panel and the failed node is
a console figure cell.

Keep the type scale and the wing's existing fit/overflow rules. Do not
weaken DrawnEdgeCheck or widen a tolerance to pass the two pixels. Capture
before/after real-window pictures in both cities and affected sizes.
This is interface only: no model/save change or timing-budget increase.

UXE2 closes and retires its test-owned price line **after its endpoint
count and bounds assertions**, before the unrelated existing month/wing
fixtures. That cleanup preserves their original city; it does not claim
this newly caused console case is clear. UXE3 owns that separate case.
