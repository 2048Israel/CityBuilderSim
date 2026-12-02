# DM5: a standing box moves in the 4,000-month city

Started 2026-12-01 on origin/main f8cbfa658 (0.9.244). Map only; the trace cannot move. No ensemble.

## What was found

The nightly's red was reproduced exactly, night by night, by running LongPlaytest's 4,000 months at each night's commit with
the plan inputs of every district written out in the months the watch flagged (a capture patch in scratch worktrees, never
committed), and the district plans were then replayed from those inputs, month before and month of the move:

| night | commit | flagged | what moved | cause of every move |
|---|---|---|---|---|
| 12-01 | f29334077 (0.9.240) | 3, m3989 to 3991 | 21 boxes; worst m3989, (-7,-2), 13 of 19,919: 13 Home Care Services (drawn 97 to 97) | a mine's ring born that month: 15, 16 and 29 boxes gone, every one on a newly mined plot (147, 108 and 120 plots); 13, 6 and 2 came back **on the field, all of them**; the rest sent on |
| 11-29 | 7b41beaba | 6, m3002 to 3998 | 22 boxes, (-11,-8) and (-11,-7) | the same: 2, 12, 19, 26, 3 and 9 gone, every one on a newly mined plot (36 to 1,534 plots), 22 built again in the district, 20 of them **on the field** |
| 11-26 | 3bf83d20e | 3, m3005, 3006 and 3011 | 5 boxes, (-7,-3), Construction Materials Plants | the same: 1, 2 and 3 gone on 49, 85 and 120 mined plots; 1, 2 and 2 built again, **off** the field |
| 11-21 | 4f1056f11 | 1, m3992 | 1 of 1,327, (-6,4), a Fabrication Works | the same: 3 gone, every one on 838 newly mined plots; 1 (the Fabrication Works) built again **on the field**, 2 sent on |

Put back alone, the site journal (the 147 records of m3989) takes the move away; every other input (walls, carry, runs, counts)
changes nothing. So the brief's class is the one named (the plan moves a standing box) but not its mechanism: DM1's was the
departure and the carry, DM2's the wall ways and the site journal's dating; here the plan obeys DM2's law, that a mine's ground
born in a month moves exactly the boxes it crosses (MapCheck 2h-c), and the two faults are beside it.

1. **The plan's own.** A building on a resource's field stands there because nothing else held it (spec 2.6: a field is built on
   last). When a mine's ring takes the ground, `moveOff()` placed it again as any arrival, the field still the last resort, so it
   stood in the way of the mine's next ring and moved again. Over the whole city's history at m3989 (127 districts, 398,094 boxes,
   737 on a field): 1,395 moves by a mine, of 1,179 buildings; 260 were built again in the district and **198 buildings moved more
   than once (216 moves again), one four times**. The thirteen Home Care Services of m3989 are these.
2. **The watch's.** It knows a box that moved off a run (MF1) or a wall way (DM2); a mine's ground, the third thing that moves a
   box by DM2's law, it did not know. The 11-26 night is only this: its five boxes were built again once, off the field.

**Check reality** (contract, section 1): an open pit takes what stands in its way and the people are housed again off the
coalfield, once. Garzweiler and Hambach (Immerath to Immerath-neu, Morschenich to Morschenich-neu), Kiruna and Malmberget, Hibbing
(1919 to 1921) are all built again outside the mine's limits. Nobody rebuilds a village on the next cut.

## What changed

- `DistrictPlan.moveOff()`: a box on ground a mine or a well has just taken (`onMined()`) is placed again with the fields shut to
  it (`moveOffField`; `placeOne()`'s FIELDS pass is passed over): the cell it stood in, its band's cells, a cell opened for it, all
  off the fields, else on to the next district at that month, as any building the district cannot hold. A box a run or a way moves
  is placed as before, and arrivals still build on a field last. `Input.mineMovesToField` is the old rule, PlanCheck's comparison.
- `LongPlaytest`'s layout watch: `layoutMineMarks()` reads the mined plots of a month from the site journal; a box gone from such a
  plot is counted "moved off a mine's ground", apart, on its own line; any other move is flagged as before. ★ And one law more,
  so the watch did not only go quieter: `layoutBackOnField()` flags "a building a mine moved is in its way again" where the kind
  has more new boxes on a field than the month's arrivals (the log's and the carry's) and the runs explain.
- A box a mine moved that the plan sent on is both gone and in its type's fall in count (`fell`); the watch took it away twice
  (REV-DM5's finding 1), so each such box hid a box of its type in the district that moved. Now only the part of the mine's boxes
  that the fall cannot hold is taken away again: the fall's share is at most the district's own pairs sent on that month of the
  type (`layoutSentOn()`, from `CityMap.carriedOnLog()`). That is tighter than "the mine's boxes beyond the fall", which would
  credit a demolition of the type to the mine. A run's (MF1's `offRun`) overlaps the same way and is main's, left as it was.
- The oldest works (`layoutFinish()`) read the mines born since beside the runs laid since.

★ The brief says the mend is in the plan, not in the watch. It is: with the plan alone, under the watch as it was, the captured
inputs of 12-01 have no flagged move in any of its three months, and 11-29's have one in six (m3993, 2 of its 12 boxes, each built
once off the field). 11-26's five are that too, untouched by the plan's mend. The watch is completed for the case the plan should
go on doing, a box a mine takes the ground of with room off the field in its own district (21 in the 12-01 city's history): sending
those on to the next district too would hide them from the watch and put a building farther off than it need be, against MF1's
"nearby". Over that city's history the mended plan has 1,205 buildings moved by a mine (21 built again in the district, the rest
sent on) and **0 more than once in its district**; 398,073 boxes drawn against 398,094, 717 on a field against 737.

★ Within its district (REV-DM5's finding 3). A box sent on keeps only its type: the next district in the chain places it as any
arrival, on a field last, and a ring there can move it again; the watch counts it there as a carry's arrival. The replay cannot
follow it (each district keeps main's carry in), so the claim is the district's, and the changelog says so. Where the 21 fewer
boxes and the 239 more sent on land (finding 4): in the next district of the chain, and what a band's last district cannot hold
goes to the band's packing at the city's edge (R7, `CityMap.packAfter()`): on the city's ground there, whole or smaller, else past
it beside a street (`beyond`, FB5), else counted and not drawn (`none`), as the legend's words count them. How many of the 21
reach the edge is not measured (the 4,000-month runs do not print the packing). On a city short of land the rule trades a field
plot for a place farther along the chain or at the edge.

★ Not done: keeping the arrivals off a field a mine will take. Which field plots a mine takes next is the model's to say later; a
city builds on the ground it has.

## Checks

- **PlanCheck 18f** (new, under a second): four cells, the southern two a field, 1,760 houses and shops of which 154 stand on
  it, 40 shops gone before the mine, four rings of five rows. Now: 60, 40, 54 and 0 crossed, exactly those moved, 40 built again
  off the field, 114 sent on, none moved twice, none on the field, the carry only appended to at the ring's month. The same
  district by main's rule (in the section): 60, 40, 56 and 40 crossed, 156 built again **on** the field, 42 moved again.
- **MapCheck 2h-c** (the real mine of DM2's section): the watch counts its 25 boxes moved off the mine's ground, none other; none
  back on the field; and one house put on a field plot by hand is found, one put on other ground is not. Since the review: in a
  district the mine sent 25 houses on from, one standing house moved by hand to a free plot is found (1); with dcc1be488's
  subtraction it is hidden (0, "...and that house moved is found, not hidden by a house the mine sent on" FAIL, run on the box).
- **Red by mutation** (each compiled alone, PlanCheck 18f; the last row MapCheck 2h-c):

| mutation | red |
|---|---|
| `mined[j] = false` (main's rule) | 3 of 6: fixture, "built again off the field or sent on", "none moved again by a later ring" |
| the FIELDS pass without `!moveOffField` | the same 3 |
| the rule for every moved box, a run's too | "houses that come afterwards are still built on the field last, and a run's moved boxes too" |
| `moveOffField` never cleared | 4 of 6 |
| a mined plot no longer marked (DM2's rule out) | 4 of 6 |
| the watch's `- offPit` whole, dcc1be488's (MapCheck) | 1: "...and that house moved is found, not hidden by a house the mine sent on" (0) |

- **On main, red: 4,000 months of f8cbfa658 (0.9.244) on the box.** "a building on the map moved" 7 times, m2010 to 3012, 76 of
  13,224,554 boxes compared; the worst m3012, (3,-4), 27 of 22,636. Replayed from its inputs: (-6,4) at m2010, 2012 and 2013 (4, 12
  and 4 boxes gone, all on newly mined plots; 1, 10 and 3 built again, all on the field) and (3,-4) at m3005, 3008 and 3011 (3, 25 and
  9 gone on mined plots, 3, 25 and 9 built again, 19 and 9 of the last two on the field; the other 24 of m3005 left a freight
  yard's ground, MF1, which the watch counts apart). m3012's district was not
  captured (the capture kept six months, and its rerun never had the box to itself); its 27 boxes are of the same district and class,
  and the branch's run shows 0.
- **The branch, the same 4,000 months on the box, beside other checks: 0 boxes moved** of 13,224,458 ("the layout, watched (CL3):
  ... 0 moved outside the spill's districts"); 88 boxes left a mine's ground, 0 of them built on a field again; 171 left a run's
  (157 on main: the layouts differ where the boxes a mine moved went on). The only finding is main's own, "industry stands farther
  out than the homes" at m4000, which main's run has too (CL7's known red). The nightly over the merged main must show that line
  with its 0, the new line "...moved off a mine's ground (DM5, counted apart): N box(es) ...; 0 of them were built ...", and no
  "FAIL a building on the map moved" nor "FAIL a building a mine moved is in its way again".
- **Main's plan under the new watch is red in the real cities** (REV-DM5's finding 2): each night's own commit with only DM5's
  LongPlaytest diff applied (the watch as mended above; the plan main's), 4,000 months on the box. 12-01's city (f29334077): 0
  moved, 168 boxes off a mine's ground, **21 of them built on a resource's field again**, "FAIL a building a mine moved is in its
  way again 5 time(s), months 3989-3991", worst "m3989: district (-7,-2), m3989: 13 x Home Care Service of the 13 a mine's ground
  moved stand on a resource's field again": the nightly's thirteen. 11-29's (7b41beaba): 79 off a mine's ground, 20 of them on a
  field again, 11 times in m3002-3998, worst m3994 (-11,-7), 4 Home Care Services of the 10 moved. The 21 and the 20 are the
  replays' counts of boxes built again on the field (13 + 6 + 2 and 20 of 22). So the arrivals of a common type do not cover the
  fault: the second move, now counted apart, is caught as the first box back on the field.
- **The merged tree, 4,000 months on the box (0.9.248, bf72b0855 with the watch of dcc1be488):** 9,358,746 boxes compared, 0
  moved, 60 off a run, 1 off a mine's ground, 0 of them on a field again; exit 3, the only red CL7's "industry stands farther out".
- **The map's month, before and after, on big cities:** every district's plan made under main's rule and the new in turn, in one JVM
  on the laptop, the order swapped each round, the thread's CPU time. The 147 districts of main's m3011 (315,496 boxes), four rounds:
  130.9 s old, 131.2 s new (+0.2%; by round -1.3, +0.5, +0.4, +1.3%). The 127 of 12-01's m3989 (398,094 boxes), two rounds: 95.3 and
  96.8 s (+4.6 and -1.5%, the sign with the order). No cost found: `onMined()` reads the plots of a displaced box only, and a moved
  box passes over one pass. In m3011's history 2,478 boxes are built again in the district against 2,848, and 8,028 sent on
  against 7,788.
- **The trace cannot move, and did not:** the two runs' eight trace CSVs (month, borrow, house, pop, bank, bonds, build, labour) are
  byte-identical over all 4,000 months (the two were cut from the same main; only the plan, the watch and the harnesses differ).
- **The pick, on the merged tree: green but for main's known reds.** `--fast` exit 0 over 0.9.245, 0.9.246 and 0.9.247 (HO1). The
  pick's 119 harnesses ran on the box in chunks, between its dry runs (the batches' dry runs kept stopping a 35-minute run): four
  chunks of 20 over 0.9.245 and 0.9.246, "known red only" each (2, 2, 4 and 2 harnesses), then the other 39 with MapCheck over 0.9.247,
  "known red only, 5 harnesses", exit 3. Over 0.9.247 the pick is 121 of 291: BooksPanelCheck and PanelPagesCheck (new with
  0.9.246) passed there too (exit 0). Before the merges, over 0.9.244, the pick's 118 of 286 ran whole: "known red only, 14 harnesses". The
  pick's review line: "not needed - no money, saves or threading in the diff".
- **Over 0.9.249 (UX7, faa63a8c8), the last merge:** `--fast` exit 0; LongPlaytest, MapCheck and PlanCheck on the box, exit 3, main's
  known reds only, the 2,400 months' watch as above (0 moved, 82 off a mine's ground, 0 back on a field). The pick is 122 of 292,
  the same names as over 0.9.248 (FinancesPanelCheck exit 0 there). Not ALL: no dry run.
- **The first gate (cbs-gate-DM5-bCjMPQPN, 2026-12-02):** its suite finished in 3,055 s, exit 3, "known red only"; it stopped at the
  commit, the box unable to resolve github.com ("ssh: Could not resolve hostname github.com: Temporary failure in name resolution",
  04:14:48 there, the same hour's network loss that stopped this session), "STOPPED - cannot read origin's batch/DM5 before commit",
  0 unnamed lines. Nothing in the batch to mend; the marker put back as the gate asks.

## The review (REV-DM5 on dcc1be488: SHIP, no P1)

1. The watch took a box a mine sent on away twice: mended above, with MapCheck 2h-c's moved house, red on dcc1be488.
2. Main's plan under the new watch: run in the 12-01 and 11-29 cities, red in both (Checks).
3. "None is moved twice" is the district's: said so here and in the changelog.
4. Where the boxes sent on land: said above (the chain, then the band's packing at the edge; not measured).
5. m3012 stays open, as said under Checks; the next nightly decides. The suite's 2,400 months on the mended tree (box, d9250e05f):
   "of 5,267,243 box(es) compared 0 moved outside the spill's districts ... and 0 inside them"; "...moved off a mine's ground (DM5,
   counted apart): 82 box(es) left a district in a month pair because a mine or a well born in that month took the ground they stood
   on; 0 of them were built on a resource's field again"; 17 off a run; the one red CL7's "industry stands farther out" at m2400.
   With LongPlaytest, MapCheck and PlanCheck: exit 3, main's known reds only (PlanCheck's (g) and (2)).

## For the gate (the orchestrator's)

`docs/notes/gate.txt:74`, the exact line "LongPlaytest | FAIL a building on the map moved 2 time(s), months 1802-1804", goes stale
with DM5: the orchestrator's to retire at this ship. ship.sh retires DM5's own known-reds rows 70-71 (m2396, two Assembly Plants
in (3,-5), the suite's 2,400 months), so any "a building on the map moved" in the gate's 2,400 months is NEW there.

## For the manual

A building a mine or a well takes the ground of is built again off the resource's field, in its own district where there is room
and otherwise in the next; it is not moved a second time in that district. Nothing else a player sees changes.

## Left for Jerus

Nothing.
