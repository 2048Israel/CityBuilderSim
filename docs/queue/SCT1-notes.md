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

### 3. ChainPictureCheck into SectorPictureCheck (3c7d05b9e)

ChainPictureCheck founded the 1900 city and played it to month 2406 in a JVM of
its own; SectorPictureCheck plays the same founding to BIG_MONTHS and one more.
Its sections are SectorPictureCheck's section 9 now, on that big city, the young
town and the steel town its own as they were (`SectorPictureCheck.ChainPicture`;
`ui.ChainPaneCheck` reports through its `check()`). Box: 234 s against 219 + 199
for the two (after-measure, 12-12 06:13).

Assertions: section 9 counts 247 against ChainPictureCheck's 243. Every old
label is there but one: its section 5's "the played m2406 city's retired
Automotive has no works, stock or trade edges", a premise of the m2406 path
(known-reds 79, CKP2 parked: the long fixture's works came back). It is the
law now, on every city: each sector with nothing (no works standing or building,
capacity, stock, trade or named money, `SectorFlow`'s rows) draws no edge,
`idleSectorsDrawNothing()`, one line on each of the three cities and the young
town's fixture (it has such sectors): 243 - 1 + 4. The 247th is the big city's
own path: its Building work returns work, so "through Building work, returned
work lights exactly its edges" is one more per-sector line. First red of the
law, on the laptop: Business Services sells named services with no works, so the
named money joined "nothing"; then green on the laptop and the box.

The orchestrator's condition (3): the known-reds row does not follow into
SectorPictureCheck, since the line it names is gone and the law that replaced it
is green; the ship file retires row 79 (a row naming SCT1). gate.txt's lines
57-59 name ChainPictureCheck, no longer in `AllChecks`: they match nothing.
pick.sh keeps no list: `docs/harnesses.md` (regenerated with the batch) maps
ChainView's and ChainPane's readers to SectorPictureCheck.

### 4. PriceLevelCheck's children in pairs (9a399d1c4)

`Child.pair` starts both children of a pair (the factor city and today's prices,
or a twin and its nudge), then finishes them in order; each child's log, flag and
reading are as before. Assertions: 85,962 before and after (laptop). Laptop
(child-mem.ps1, every 0.5 s): one child at most 793 MB working set, a pair at
most 1,482 MB together. Box (12-12, ps every second over every
PriceLevelCheck child on the box): the batch's pairs, 12:55:52-12:58:18 UTC in
the KeptCheck and PriceLevelCheck run, at most 1,630 MB together, the larger
child 837 MB; main's single children in the gates' runs that morning at most
883 MB. The pairs' children ran 2.4 minutes; the single runs before them
4.3-4.5 minutes each (other load on the box, so a sign, not a measure).

### Known reds on the 28 (Jerus's point 4: one nobody will mend before launch is deleted or asserts what is true)

Red on the box today with a parked fix: MonetaryCheck 77 (CKT1) and 69 (RTS1),
CopperRefiningCheck 39 (FS8), ChainPictureCheck 79 (CKP2, above). The 28's other
rows: green on the box (MonetaryCheck 45, 55, 68, 76; PriceLevelCheck 75, 99;
MapCheck 73, 74; ReloadCheck 29, 30; MoneyPagesCheck 51) or the laptop's guard
(CopperRefiningCheck 40, 78): left as they are. CopperRefiningCheck 7 (FS8: the
Rotterdam run's rule cut an order in at least one month) stood in that list as
green on the box; it is red there (12-12, the restated run from cl-SCT1-b, "0
months; []"), word for word as main's since 11-19, found after the review and
left as it is. KeptCheck's
CKP1 and UIW1 rows: KAN1 is open on KeptCheck, which loses no assertion. MPL1's
(MapCheck 52, LongPlaytest 64, 98) and UIW1's are mended before launch (MVF1 and
SCW1 are among the 12).

- MonetaryCheck 77, restated (b0da9c372): the 1.602 points against the 0.75
  bound are real grocery shortages at the window's last month (the 20% rate's
  third window +4.149 observed, -1.048 with only verified premia out). A real
  CPI prices a real shortage; LQ2 restated the annual twin the same way. The
  window keeps one basket (heldRun's fixture), so its two ends' verified premia
  come out exactly; every other price and every unsupported premium stays in.
  Laptop: 0.106 points, green. Mutation A (the late arm never gets the hand,
  line 1682 `HELD_FROM + 1` to `MEASURED_MONTHS + 1`): 3.012, red.
- MonetaryCheck 69, its fixture (b0da9c372): the line read C01 by name; since
  HF1 the town's starts fall in Houses (H120: 27 accepted doors at 3% against 6
  at 10%), and C01's supply is the same at both rates, so its rent was lower,
  rightly. It reads the class whose starts fell most now; label unchanged.
  Laptop: 0.07714 at 3%, 0.08031 at 10%, green. Mutation B (rents deaf to
  scarcity, HousingMarket 1152 `Math.pow(pressure,0)`): 0.03917 against
  0.03899, red, with the paid-rent twin (45).
  The paid twin and its fixtures onto the same class (REV-SCT1, P2): the
  twin's paid rent per door, its physical-homes and trade fixtures read
  `started` now, not C01 by name, and a new fixture asserts the class on the
  market in all 12 measured months at both rates, since an absent month read 0.
  Laptop: paid 0.07675 at 3%, 0.08031 posted / 0.07965 paid at 10%, market,
  physical and traded months 12 of 12, all green. Mutation B: both rent lines
  red (paid 0.03911 against 0.03895), the three fixtures green. The law is
  asserted on path 48213 alone, as before; the 16 paths print their own class
  unasserted, and two of them (16, 30: D90, 0 and 4 doors at 10%) post a lower
  rent at 10%.
- CopperRefiningCheck 39, restated (c64fcddf4): the cap of one Rod Mill was
  CU2's premise of a seed 1 with no refinery; seed 1 has 23 Electrolytic and 4
  scrap refineries now and stands 9 mills, shed and built with the cycle, as a
  refiner's own rod mills are. The fault the line was written for, mills on
  imported cathode exporting rod (main's 363 beside two refineries), is the law
  now: the mills roll at most ROD_FEED_SHARE (1.0) of the cathode the city's own
  refineries make and its Wire & Cable Works take as rod (today 0.29 of it;
  main's 363, 16 times).
  Its red is arithmetic, not a run (REV-SCT1, P3): main's 363 mills beside 2
  refineries and 81 wire works read 16.0 times the bound, FC2's box path about
  1.7 times. The mutation run (WorldChain's rod row deleted, rod priced apart
  from its cathode) gave no verdict behind CAP1's gate (three tries); the
  probe CuProbe (not kept) read the line's figures from the real templates:
  0.290 on today's works line, 16.012 on main's.
  Box (12-12, cl-SCT1-b, back in 400 s, known reds only): today's seed 1 ends
  on no copper works and 5 Wire & Cable Works ("Copper Smelter 0, Electrolytic
  Refinery 0, Scrap Copper Refinery 0, Rod Mill 0"): 0.00 of the bound, green.

### 1. Arrival's toast timers, on the box and the laptop

Box (the after-measure, sets of three or four, 12-12 05:24-06:20, against the
14 suites' medians; every harness green): AlertsCheck 109 to 69 s, MoneyPagesCheck
371 to 329, FundingPageCheck 39 to 32, PanelPagesCheck 363 to 346, FrameCheck 110
to 109. The sets after were displaced by four dry runs and a gate; the dry run's
seconds stand for the rest. Laptop (12-12 08:00-08:30, 9f471156e): DrawnEdge,
MapHooks, NeedsBar, MapWait, Sound, Sankey, BooksPanel, PolicyPages, Rankings,
UiSteady, FinancesPanel, BorrowScreen, OpeningPolicies, ConstructionPage,
FirstHour (TOUR1's bench), NewGame, Toast, Plan and PowerPlan: all green but
SankeyCheck's "kept and fresh pixels are identical after each transition" and
DrawnEdgeCheck's four "a city of millions ... the advice empty" lines (the left
wing's "Choose this wing" icon 2 px above it); main (4ffaf4719) fails the same
five lines on the laptop, word for word: main's on the laptop, not this batch's.
`OWNERS`, the receivers' field cache, is a plain map (9f471156e): `moving()`
runs inside `FollowBench.fx`, on the FX thread, as `playing()` always did, so
the diff holds no threading and pick.sh's review line reads "not needed".
KeptCheck on the box (12-12, 9f471156e, with PriceLevelCheck, back in 981 s):
known reds only, the two KAN1 rows of the families' books' scroll.

### 5. Within-harness sharing: measured, nothing to take

Step 0's clock found each page harness founding one or two cities and spending
the rest drawing its pages, CPU near wall (ConstructionPageCheck 87 s of 109,
PolicyPagesCheck's eight sections, FinancesPanelCheck's seventeen): no city or
page built twice in one harness that a share would save without dropping a
drawn case. The waits that were not needed were the toasts' (item 1).

### Where the 60 minutes stand

Summed on the box: 9,452 s at TOUR1's gate (cost.tsv); the dry run's figure is
the after (the ship file). Taken: CentralBankCheck about 680 s, ChainPictureCheck
into SectorPictureCheck about 180, the benches' toast waits about 110 in the sets
measured, PriceLevelCheck's pairs (the dry run). Not reached without losing a
check. The rest: KeptCheck 1,326 s (KAN1 open on it; it loses no assertion); the
page harnesses' drawing, about 2,500 s in ten harnesses; the real runs kept as
they are (SlopeCheck, ShortSellingCheck, OrderSearchCheck, LandmassCheck,
LongPlaytest, MonetaryCheck's 16 seeds, BorrowScreenCheck's clock), about 1,300
s; and 205 harnesses under 20 s, 1,594 s together, most of it each JVM's start
and the world's load. The next lever, not this batch's: a played city shared
across harnesses (the 1900 city to month 2400 or so is founded and played in
SectorPictureCheck, ReloadCheck to 1202, and by probeCity in some thirty
harnesses), a save keyed by the tree, which changes what a harness reads (a
loaded city, not a played one) and so wants its own proof.

### One in, one out

`git diff --numstat origin/main` over the code (src/, docs/tree.md): +578,
-344. ChainPictureCheck's 254 lines went into SectorPictureCheck (+292 with its
wrapper and the restated law); the machinery is Arrival +70 -2 and FrameBench
+20 (FrameCheck 15's fixture), the rest the restated laws and PriceLevelCheck's
pairs. No rule a session reads changed.

## Services panel handoff (SCT1x, 12-12)

Merged main at `dceca0dc5` in `49e6c291b` and regenerated the maps.
`batch-check.sh --here --fast` passed with zero firm Stale findings. The
pick is ALL because AllChecks removes a harness. Its scope leaves the
simulation alone and its review line is "not needed" for money, saves and
threading.

The new red is the four-month movement premise in `KeptCheck.ux20Tabs`.
At m7162 the panel started with Health "1% · short", Education "0% · short",
Utilities "power 11% · short" and Safety "11 unheld". The rounded words
stayed the same at m7163–7166. All 16 figures and dots matched the model and
the kept page matched a fresh page all four times. Wide recorded one move.
The tab loop advances and draws synchronously in `KeptBench`. Its path
does not use the bench arrival wait.

- SCT1 box dry run `cbs-gate-SCT1-nUsPzAOG`, main `dceca0dc5` plus
  `f4eee55e0`: `checks/KeptCheck.log` records zero panel moves and
  `unnamed.txt` records the stop. The laptop copy is under
  `C:/Users/Jerus/AppData/Local/Temp/`.
- SAVE1 box dry run `cbs-gate-SAVE1-bzfgg4wN`, the same main plus
  `e7b573a7e`: `clone/target/checks/KeptCheck.log` independently records
  the same four starting figures, 16 of 16 matches, zero panel moves and
  one Wide move. Both box runs start the common city at m605 with 9,266
  people and visit the same logged month anchors.
- Pre-WRS1 TOUR1 box run `cbs-gate-TOUR1-BuaVxwB4` (main `ec77a54ad`,
  branch `4ebe06b89`): `checks/KeptCheck.log` records 8,689 people at
  m605 and five panel moves. Its panel starts with "5.9k bodies", "1% ·
  short", "power 12% · short" and "13 unheld".
- The laptop comparison brackets WRS1 at `63fc0ce2f` and `4ffaf4719`.
  In the detached control worktree, a scratch entry point ran
  `KeptCheck.playedCity` unchanged under `batch-check.sh --here KeptCheck`.
  It found 8,689 and 9,266 people respectively at m605. WRS1's controlled
  housing probe already found divergence in kept housing rows by m229
  and population by m429 (`WRS1-notes.md`, sections 5–6). Its whole-row
  sales and markdowns change which homes sell and who buys them. The
  later merges are outside this bracket.
- The full clean-main laptop run at `dceca0dc5` matched 9,266 at m605 and
  Industry's Operations at m1445. It reached Retail around m6110 before
  the 7,200 s harness limit and did not reach Services. It also reported
  a saved-cities board failure on Windows. The exact late assertion
  comparison is from the two box runs. Laptop logs are under
  `cl-SCT1x-control/target/SCT1x-main-KeptCheck.log` and
  `cl-SCT1x-control/target/SCT1x-founding-*.log`.

The failed box run recorded 9,714.4 summed harness seconds in
`checks/times.tsv`, over 313 entries. Main's FG1 record is 9,577 seconds.
The ship file's earlier estimate awaits a completed dry run.

The orchestrator reserved the call on the Services fixture. The harness
and the provisional ship file are as reviewed.

## For the manual

Internal suite maintenance.

## Services fixture mend (12-12)

★ The orchestrator approved causing the movement after the WRS1 trace.
Each form still advances the original city four real months. At the first
two redraws, `Crime.advanceMonth` gives the same population and police
coverage zero staffed cells, then enough cells for the prisoners and
the new admissions. Both kept and fresh draws read this native model
result. The fixture restores the original crime state before the next
real month. The last two comparisons read the played city's figures.

The movement line and all 16 figure, dot and node checks remain. A new
assertion requires the model's unheld verdict and the kept Safety words
to change together. WRS1's box path failed the original line with zero
moves as recorded above. With the fixture, the full laptop KeptCheck
reported three moves in both forms, 16 of 16 matching labels and dots,
and zero fresh-page differences. The Safety line read "2 unheld" to
"in hand", with unheld verdicts 1 to 0, in both forms. Exit 3 covered
only the existing Sankey picture and Lending scroll lines. The 4,508.3 s
laptop log is `target/SCT1x-kept-mend-laptop.log`.

The named check started on the box and yielded to WD1's ensemble, then
finished on the laptop. The merged tree passed `--fast` with zero firm
Stale findings. The box confirmation is pending a free slot.
