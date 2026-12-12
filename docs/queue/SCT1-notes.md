# SCT1 notes: the suite cut to its budget

Builder: Claude (Opus 5.5), worktree cl-SCT1, branch batch/SCT1, cut from b0d4f85de.

## The requirement as it stands

`docs/queue/SCT1.md` and its QUEUE row, with the correction the desk chat and the
orchestrator mailed at 00:01-00:02 12-12 (Jerus asked whether the cut works
"without having reprocussions"): it replaces "delete those that caught nothing
of their own". Measure first where each of the 28 spends its seconds; take the
time from how a check runs (one city founded and played once and shared, pages
drawn once, waits that are not needed), not from what it checks; an assertion
goes only when the fault it guards, put in on purpose, turns another harness
red that stays; KeptCheck and UiSteadyCheck lose no assertion; a shorter city
keeps every moment a check needs; one harness or family per commit; 60 minutes
is the aim, not a reason to lose a check. Nothing was cut before the correction.

## Step 0

### Seconds (the box, MemWatch's harness-times.tsv)

Medians over the 14 full suites of 12-10 and 12-11 on the box: 313 harnesses,
11,583 s summed (the nightly five, KeptCheck, CopperRefiningCheck,
ShortSellingCheck, OrderSearchCheck, LandmassCheck, counted where they ran).
cost.tsv's last summed_s: 9,239 (SND1, 306 harnesses).

### What each caught (since 11-10; box runs' NEW reds, the batches' notes, git log)

A helper read the runs and notes. Real faults that led to a fix, by harness:
KeptCheck many (UX21's three Kept faults, UX15 sizes reset, UX22 Term at the
floor, HF1 share ladder redraw, UX23 pull-down redraw); MoneyPagesCheck (HCT1's
Partners figures clipped, UX22 sheet label cut); CopperRefiningCheck (PW3 late
power site dropped); LongPlaytest (WG3 households with no home); DrawnEdgeCheck
(UX23 ambers' chip names cut); MapHooksCheck (UX17's mine site twice on a box,
MSB1); BooksPanelCheck (UX25 Automotive cell 3 px past its card); PriceLevelCheck
(RES5 ASK_TICK unscaled, GD4 gold nominal); UiSteadyCheck (UX26 chain footer
shrank on redraw, UX27 debt card 3 px short); SlopeCheck (HS1 car draw on the
households' identity); SectorPictureCheck (RES5 stale bounds, KLB1);
FinancesPanelCheck (R3b-R fair-value text three lines); ChainPictureCheck (MA3
piece cash, shared?); MonetaryCheck (RES3 completePaidExcess one ulp short);
MapCheck (LQ2 streets in three pieces?); ReloadCheck (OE1 ownedCapacity not
saved); LandmassCheck (HL2 empty row's fees on households). No real fault found
in the record for CentralBankCheck, PanelPagesCheck, PolicyPagesCheck,
BorrowScreenCheck, ShortSellingCheck, OpeningPoliciesCheck, FrameCheck (shared
with UiSteadyCheck?), AlertsCheck, OrderSearchCheck, ConstructionPageCheck,
NeedsBarCheck; five of those are new since 11-30, so "no" rests on little
history and is no ground to delete (the correction).

### Where the seconds go (step 0's measure, 12-12 01:30-04:00)

`tools.LineClock` (measure only, never committed; kept in the scratch worktrees
cl-SCT1-m and cl-SCT1-b) ran each harness with a clock line before every
section header and after every gap over 2 s: wall, process CPU and GC seconds.
The box ran them in sets of three (`batch-check.sh` names, kept off the laptop
by a fake gate in `CBS_PROC`); the box's dry runs, a gate and the night
displaced the sets several times, so KeptCheck ran on the laptop (6,636 s
there against 1,326 on the box: the split, not the sum, is read from it).
Logs: target/sct1/logs/ (not kept). Box seconds:

| harness | s | where they go |
|---|---|---|
| KeptCheck (laptop split) | 1,326 | 108 "what reshapes" sections 38%, 112 kept-against-new 25%, KPB1's paper city 6% (600 months, then 605 to 1550 for the RE write-off), AU1 2.5%; the city plays on from month 605 to past 4,257 in the walks |
| SlopeCheck | 281 | 276 s: section 9's real run, a Medellin city to month 2000 |
| SectorPictureCheck | 231 | 222 s: its cities before section 1 (the 1900 city to 2401, the young town); its pages 8 s |
| FinancesPanelCheck | 212 | spread over 17 sections; 13 (the hub) 43 s |
| BorrowScreenCheck | 179 | section 10, the press at speed, 105 s at 39 s of CPU (real clock months); 1, 32 s |
| ChainPictureCheck | 153 | 147 s: the 1900 city played to 2406; its pages 5 s |
| ReloadCheck | 138 | 118 s: the 1900 city to 1202 with a reload at 35, 125, 364, 1202 |
| MonetaryCheck | 132 | 124 s: 17 world paths of 84 months (the pooled transmission law over 16 seeds) |
| OpeningPoliciesCheck | 132 | 8 sections of 5-31 s; 7 holds 13 s at 1.5 s of CPU |
| AlertsCheck | 111 | sections 17-19 on two cities, 88 s; each click 2-4 s at under 1 s of CPU |
| FrameCheck | 110 | 13 (a month keeps the page's place) 43 s; 14 16 s at 4.6 s of CPU; 15 (Arrival's own) 10 s |
| ConstructionPageCheck | 109 | two cities 20 s, every section drawn on both, 87 s, CPU near wall |
| OrderSearchCheck | 105 | 1200 months 56 s; the 1000-fold copy, 24 months, 49 s |
| MapCheck | 102 | spread; 18 (a month redraws only what moved) 18 s |
| LandmassCheck | 101 | 13 (Rotterdam to 1200) 32 s, 12 (24 months grown) 26 s |
| ShortSellingCheck | 101 | 92 s: section 7's real run, 1000 months |
| CentralBankCheck (laptop split) | 740 | section 21 is nearly all of it: the probe city and its twins about 170 s of the laptop's 2,265 s, then the 23 more STRICT_SHAPES cities, 120-270 s each on the laptop, which feed only FS10's finding (printed, "read, not asserted") and their own fixture |
| PriceLevelCheck | 246 | 213 s at 6 s of CPU: ten child JVMs, one at a time (sections 6-9, 11: each the factor and today's prices) |
| UiSteadyCheck | 234 | 194 s in its "Month 6" walk: SteadyBench's steps |
| PolicyPagesCheck | 247 | eight page sections of 10-52 s, CPU near wall |

### Why every bench waited to its cap (12-12 03:00-05:00)

JFR on AlertsCheck: its main thread slept in `Arrival.await` 64 s of 111. A
probe (Sct1ArrivalProbe, not kept) read every look on a played city: no work
out, the window's print unchanged, and `playing()` at 1, the one receiver a
`SequentialTransition`: a toast's timer (`UserInterface.toastLives()`, a pause
of TOAST_SECONDS then its fade). A played city raises a letter's toast most
months, so SSP1's wait almost never read quiet and ran to ARRIVE_MS as the
fixed wait had. A tally (not kept) of AlertsCheck's waits with the first fix,
which read the stack's toasts only: 110 quiet, about 40 still at the cap, all
but four held by toasts already pushed off the stack, whose timers play on. So
`Arrival.moving()` reads each pulse receiver's animation and leaves out a
toast's timer more than mostMs from its fade, on the stack or not (fac07bc57).
Why mostMs: a toast that far from its fade is still up, unchanged, when the old
wait would have ended, so the page read is the page the old wait read; one
nearer counts as before.

Proof: FrameCheck 15's two new lines; mutation A (`toastsHolding` returns 0)
reds the first only, mutation B (the margin dropped) the second only.
AlertsCheck on the laptop: 143 s before (with the clock), 119 s with the
stack-only fix, 94 s with fac07bc57, green. The bench harnesses (Alerts,
BooksPanel, BorrowScreen, ConstructionPage, DrawnEdge, FinancesPanel, Frame,
FundingPage, KeptCheck, MapHooks, MapWait, MoneyPages, NeedsBar,
OpeningPolicies, PanelPages, PolicyPages, Rankings, Sankey, Sound, UiSteady)
sum about 4,400 s of medians; the box's figure comes from the gate.

## The plan (step 0's mail, 12-12)

1. Arrival's toast fix (done, fac07bc57): every bench harness, no assertion moved.
2. CentralBankCheck: the 23 finding cities played only when the finding is asked
   for; the probe city, every assertion on it and the line's fixtures stay. The
   cities' own fixture (each at its branch, on the rule, at Standard) runs with
   them; a fault in `shapedCity` reds the probe city's same fixture. About 570 s.
3. ChainPictureCheck into SectorPictureCheck: one JVM, the 1900 city founded and
   played to 2400 once (each plays its own today). About 150 s.
4. PriceLevelCheck: each pair of children at once. About 100 s.
5. Within-harness sharing (a city or page built once where sections rebuild it):
   measured per harness before any change.
6. KeptCheck: nothing while KAN1 is open; it loses no assertion.
Kept as they are: SlopeCheck, ShortSellingCheck, OrderSearchCheck and
LandmassCheck's real runs; MonetaryCheck's 16 seeds; BorrowScreenCheck's real
clock; LongPlaytest.

## What was done

### 2. CentralBankCheck's 23 finding cities (df065744d)

Played only with `-Dcbs.strictCities=true` (named in the harness's header and in
`STRICT_CITIES`'s sentence). Without it every shape reads the probe city's gap,
so the line's fixtures (one reversed holds, the share's edge) run on the same
twenty-four values; the finding line says it was not read and how to read it.
Laptop: 3,763 s before (the clock run, 12-12 03:35-04:38), 266 s after, green.
Condition (2), the orchestrator's: `shapedCity`'s `setAutopilot(true)` made
`false` on purpose, the 23 cities off: "fixture: the city is at its branch, on
the rule, at Standard and the default target" FAIL, and section 21's
ruled-dial line with it (2 FAILED); restored, green.
