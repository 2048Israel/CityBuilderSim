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
