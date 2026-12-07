# PX2 - the + floor in district (0, 0) (2026-12-07)

Built by Claude (Opus) on batch/PX2, cut from origin/main 84bfdac62 (0.9.295), merged with e9b5a6d2f (0.9.296, REU1).
Map placement only: `DistrictPlan` (the mend) and `PlanCheck` (section 12c), with a pinned fixture. No model figure moves
(section 6), so no ensemble is owed.

## 1. The account against main: it no longer reproduces

On main (0.9.295) PlanCheck 6, PlanCheck 17 and MapCheck 1's JUNCTION_APART line are all green, on the gate box and on
the laptop (MapCheck 1's played city: 3 + junctions, 0 pairs nearer than 8; PlanCheck 17: every check kept in its 3
districts). Every kept gate run since 11-30 (40 of them, CL7's at 11:54 the last) has the three lines green, and no
gate's `used-reds.txt` names a PX2 row. Since 0.9.208, where FS6 found it, `DistrictPlan` changed only by DM5 (26
lines); `CityMap` by 587. So the played city moved and drew no such pair, while the plan's fault stayed: section 2.

## 2. The pair, reproduced on 0.9.208 and replayed on main

A slice played MapCheck 1's city on a scratch worktree at tag 0.9.208 (two runs, the same) and took district (0, 0)'s
plan input as the map makes it (`planJobs`, as `PlanCheck.planDrawn()` does) at month 121: closest + 3, one pair, + at
(72, 48) and (75, 48) in homes cell 10. That input, written by Gson, replays on main's `DistrictPlan` to the same plan
(the same street digest, the same pair): the fault is latent on main. Its only Input field added since, DM5's
`mineMovesToField`, is false in play and changes only where a box stands (480 buildings against 481).

## 3. The cause: the brief's two guesses are both half of it

A trace of the replay, every street change in the window with its month and caller:
- **m73.** Cell 10 opens on 200 of its 1,089 plots (a box x 68-75, y 40-55). The comb lays its line x = 72 and its spine
  y = 48, both clamped at the box: the + at (72, 48), within the floor. `shore()` then joins the cut's dead ends along
  the cut. Join 1 runs from (72, 40) round to the spine's end (75, 48), a corner. Join 3 runs from (72, 55) up x = 75 to
  the same end: a T, 3 plots from the +. `shore()`'s one test of the street it meets is two street neighbours or fewer.
  Nothing checks the + floor there.
- **m120.** The city buys a strip past the cut (x 76-79). `cellsOnGrown()` runs the spine on (76..79, 48), and the T
  becomes a + 3 plots from the other. `floorBought()` sees it (`plusBreaks()` true), but of its arms only (76, 48) was
  laid in that call, and it is all that joins (77..79, 48) to the streets: `keepsJoined()` refuses it (REV-FB5-1's
  guard), and the + is kept.

So the T was laid on ground the city held, at a cell's opening, and the + is one `floorBought()` keeps when nothing laid
in that call can go. The mend goes where the T is made.

## 4. The mend: the + floor at a join along the cut (`DistrictPlan.Builder.shore()`)

★ A join along the cut meets no street in a T fewer than `LATTICE` plots along a street from a + that stands
(`joinBreaks()`). The walk treats that plot as it treats one touching a stub, so it goes on to another street, or the
dead end is left a stub at the city's edge until the ground past it is bought. The T a join makes is a + to be. Its open
side faces the cut, where the cell's line runs on once the city buys the ground, so it keeps the floor `plusBreaks()`
gives a T for a + laid on ground bought. The switch is `floorOnJoins` (true in play; a harness sets it false). The count
is the plan's `joinsFloored`, kept in the rebuild snapshot beside `shoreJoins`.

The calls taken (the orchestrator's to overrule):
- ★ **Where the T is made, not where it turns.** Taking up the old join's arm in `floorBought()` would touch a street
  laid before, beside buildings, which FB5 keeps from it, and could leave one out of reach. Taking up the new arm with the
  stranded strip would undo FX9's streets there, uncounted, and the cell's later purchases could then not join: the case
  REV-FB5-1 forbade. The mend at the join touches no street laid before and moves no box (12c).
- ★ **A + only, not a T.** The floor is + to +. A join's T near another T needs both open sides laid to break it, and
  `floorBought()` still mends that when an arm can go. Counting Ts too would turn many more joins and change more maps,
  for a case nothing has shown.
- **Real-world check.** A stub street at the edge of a built area, waiting for the next tract, is the ordinary way a
  subdivision grows (a "stub-out" in a subdivision code). A short loop along the boundary is not. It changes nothing in
  the model.

## 5. The harness: PlanCheck 12c (new) and what the mend did to the cities it reads

**12c, the caused fixture.** Houses open a homes cell on a box inside it: its line on the lattice cut at both ends, its
spine `gap` plots past the line, the strip past the box bought in month 5 and short of the next line. That is 16 cells x
4 edges x gaps 1-7, 448 plans. Without the join floor, 74 break the + floor (closest 3, 4 or 5), and FB5's floor takes
nothing up in any of them: PX2's case, caused. With it all 448 keep every check, joins turned in 148 (198 dead ends), no
box of month 5's plan moved in month 6's, no plan places fewer buildings (64 more: the join's plots hold houses), and a
turned plan made twice is the same.

**12c, the case where it was found.** `src/main/resources/fixtures/px2-0.9.208/district-0-0.json.gz` (12.6 KB, its
`PROVENANCE.txt` beside it; `SaveFileCheck`'s fixtures are the precedent): closest + 3 without the join floor; with it,
every check and 480 of 545 buildings placed, as without.

**What it fired on (counted, nothing restated).**
- Section 6's played city: the join floor turns 6 dead ends in 3 of its 9 samples' plans. FB5's floor took 3 plots in 3
  samples on main and takes none now: the Ts it existed to stop are no longer made.
- PlanCheck 17 / MapCheck 1's city: 2 dead ends in 1 of its 3 plans. 515 of 888 buildings placed, as on main. Street plots
  697 -> 708: a turned join walks on to a farther street.
- 12b (FB5's sweep): its fixture still causes its condition, with fewer breaks. Without FB5's floor 25 of 76 cuts break,
  against 36: 11 of them came from joins' Ts. With it all 76 hold, it takes up 101 plots against 121, and the streets on
  ground bought are 13,286 against 13,266. No 12b assertion changed; each still holds on both sides.

## 6. No model figure moves

`Game` reads nothing of `CityMap` in the month. As a measure: LongPlaytest, 300 months, `-Dplaytest.trace`, on main
(the scratch worktree at 84bfdac62) and on the branch at 2ee8fe234. The eight trace CSVs (month, borrow, house, pop,
bank, bonds, build, labour; 305 lines each) are byte-identical. The outputs differ only in timings: no "a building on the
map moved" in either. Both have one FAIL, the ring watch's "industry stands farther out than the homes" at m300, the same
on main (RIM1's). No ensemble owed.

## 7. The checks

- **PlanCheck, MapCheck** (laptop, the box held by REU1's dry run; exit 3). PlanCheck's one red is (g) crescents at the
  rim, main's PW2-B row. 12c and every PX2 line are green: section 6's "every 30th month" and its avenues line, 17's "as
  the map draws it", and MapCheck 1's JUNCTION_APART line for all three of its cities. MapCheck and BridgeMapCheck are
  green. PowerPlanCheck (a substring of PlanCheck) is red on its own known row (9, Diesel Station), as on main.
- **The pick** (`sh tools/pick.sh origin/main HEAD`): 15 of 312: BridgeMapCheck CrossingCheck EarthTerrainCheck
  JunctionCheck LandmassCheck LongPlaytest MainLineCheck MapCheck MiningCheck PlanCheck RailDrawCheck RunWorksCheck
  SlopeCheck TimingCheck TruckRouteCheck, plus KeptCheck named. Review line: "needed - threading: +volatile in
  DistrictPlan.java". That line is the harness switch `floorOnJoins`, declared exactly as its neighbour `floorOnBought`
  (plans are made on the map's workers); nothing else touches threads, saves or money. The orchestrator read it (2026-12-07): a harness switch, not threading, so no stranger's review is owed. On the laptop (before the 0.9.296
  merge) all were green or main's known reds but KeptCheck, which had three NEW lines: "the kept page and the new page
  are the same picture at 3 months" in sections 83 (Household money), 108 (Sectors, The chain's picture) and 109
  (Retail's month page). None of those pages reads the street plan. On the box, CL7's gate (main 0.9.294) has all three
  green, 3 of 3 months the same pixels, and KeptCheck's city runs to other months on the laptop (KPZ1). KeptCheck on the
  box: section 8.
- `sh tools/known-reds.sh PX2`: the gate takes out the four PX2 rows (GR2). `gate.txt` holds none of these lines.

## 8. KeptCheck on the box, and the pictures

- **KeptCheck on the gate box**, on 46a3b91b1 (0.9.296 merged): exit 3, "known red only". Sections 83, 108 and 109 are green
  there, 3 of 3 months the same pixels, as on main's gates: the laptop's three lines are its own months (section 7).
- **Pictures**, native, drawn by `CityMap.tileInput`, `TilePainter` and `TileRaster` (8 px a plot), one JVM a tree, under
  80% committed: `C:\Users\Jerus\Documents\Civic Ledger\trailer-pictures\PX2`. They are `district-0-0-before.png` and
  `-after.png`, MapCheck 1's city at m121 whole (2048 x 2048), and `district-0-0-crop-before.png` and `-after.png`, plots
  x 0-72, y 59-112 at 16 px. 14 street plots are only on main and 25 only on the branch, in x 16-55, y 75-95. Upper left:
  main's 7-plot stub east of the arterial at x 32 is gone, and a 16-plot street runs west from it to the street at x 16,
  houses along it. Lower right: a few plots of the diagonal's staircase. The houses of those blocks stand elsewhere than
  on main (another tree, not a move within a run: 12c and MapCheck's placed-boxes lines hold). Whole, the two pictures
  differ in 13,450 pixels, all inside that box: alike at a glance. The other two districts have no streets and are
  byte-identical.
- **Where things are:** probes and traces under `target/px2/` (not committed); scratch worktrees `px2-old` (0.9.208) and
  `px2-trace` (main), removed at the end.

## 9. For the manual

Nothing the player reads changes. Where a district's ground ends across a homes cell, a street cut there may now end as a
stub at the edge rather than loop back along it. Once the city buys the ground past it, the stub runs on into the cell's
own streets.
