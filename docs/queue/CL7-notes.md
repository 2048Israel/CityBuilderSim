# CL7 - the industry ring: the homes that find no cell

Builder CL7 (Opus), from main 3f84a1bb5 (0.9.290), 2026-12-07. QUEUE.md's row, FB5-notes §3, and the two
known-reds rows CL7 owns: CopperRefiningCheck's child (LongPlaytest -Dplaytest.seed=1 at m2400) and the
nightly's seed-0 m4000 ring (industry 74.72 km against homes 73.58 at 0.9.195).

## 1. What was found

**Seed 1 was green on main (0.9.290; red again on 0.9.293, §5).** FB5's figures (industry 0.95 km, 60 boxes, against the homes' 0.71, 710) were
0.9.135's city on 1cdfa4c5. On 3f84a1bb5 the laptop's seed 1 ends m2400 with the homes' band at 10.65 km
(40,993 boxes) and industry at 7.56 (858), and exits 0. CopperRefiningCheck's child line is OK on the box too.

**Seed 0's m4000 is red on main, and the watch never counted 30% of the drawn city.** The map plans each
district nearest-first, in bands of 128. What a band cannot hold goes to `PackJob`/`packAtEdge` at its edge
districts, farthest tile first, and is drawn. Those boxes live in the band's `Pack` (`CityMap.packedIn(d)`),
not in `drawnOf(d).boxes`, so `LongPlaytest.layoutRingOf()` read only the plans' boxes. Its `PACKED_BIT` skip
never fired. On the box at m4000, 103,991 boxes are packed at the rim, and 103,246 of them are homes at
80.15 km. These are the "163 home buildings at the edge" of FB5's row, grown with the city. The probe on the
laptop's kept m4005 city (main) gives:

| seed 0, main | homes' band km (boxes) | industry km (boxes) | verdict |
|---|---|---|---|
| plans' boxes alone (the watch until CL7), box m4000 | 46.62 (211,049) | 53.39 (14,164) | red |
| the same, laptop kept m4005 | 58.66 | 63.22 | red |
| every box drawn, laptop kept m4005 | 73.41 (with 104,580 packed at 107.55) | 65.79 | green |

## 2. The brief's two tries, measured

Seed 0 at m4000. The box figures are the watch's count of the plans' boxes. The probe ran on the laptop's
kept m4005 city (`docs/queue/CL7/CL7Probe.java`).

| try (commit) | box, plans' boxes: homes / industry | probe, plans' / every box: homes / industry | verdict |
|---|---|---|---|
| (a) homes on an estate's leftover, `DistrictPlan.homesOnEstates` (caf04a45d) | 44.33 / 65.84, red | 57.55 / 75.48; 63.49 / 80.46 | red both ways: it moves the ring the wrong way, industry farther out |
| (b) the left-out placed again on ground bought, `DistrictPlan.leftOutOnBought` (781f17172) | 56.25 / 56.85, red; also "a building on the map moved" twice, m2011-3002 | 69.76 / 66.61; 70.40 / 67.97 | red on the box, and it moves standing boxes, breaking CL3's promise |

Neither turns both green, so both were reverted (`DistrictPlan.java` is main's) and the cause was built to.

## 3. What changed

★ **The ring counts every box the map draws**: each plan's boxes, and its band's packing at the city's edge.
The watch's law, "industry no farther out than the homes", is about the map Jerus sees. The packing is drawn,
and at m4000 it is 30% of that map. The brief asked for exactly this: "if the 163 edge buildings belong in the
count, count them". The flag's condition and its bound are unchanged. Only the count is widened, never narrowed.

- `LongPlaytest.layoutRingOf(CityMap, double[] plans)` makes one pass over each district's plan boxes and its
  `packedIn(d)` boxes. It returns the ring of every drawn box and fills `plans` with the plans' ring alone.
  `layoutFinish` keeps both, plus `layoutPackedDrawn` (`packedCounts()` less the boxes with no ground).
- The report adds a line under the ring with the packed boxes by band and the plans' boxes alone (the watch's
  count until CL7). The THE RING paragraph of the banner says why.
- `CityMap.packedIn` is package-private now, and its doc names its reader.

This restates a check, the ring watch's count: a stranger's review is owed at "mends at".

## 4. Figures on the final code

| run | every box drawn: homes / industry / outer | packed (of those drawn) | plans' boxes alone | verdict |
|---|---|---|---|---|
| seed 0, m4000 (the nightly's), box, 37abf4451 on 0.9.290 | 57.63 (314,295) / 54.84 (14,657) / 57.97 (7,083) | 103,991 of 103,991 | 46.62 / 53.39 / 56.69, = main | green |
| seed 1, m2400 (the child's), box, 37abf4451 on 0.9.290 | 11.20 (53,142) / 8.66 (1,045) / 9.68 (850) | 6,474 of 6,474 | 11.05 / 7.04 / 9.22 | green |
| seed 0, m4000, laptop, 8aacf5e26 (merged with 0.9.292) | 67.94 (322,494) / 43.53 (11,942) / 49.85 (5,272) | 88,725 of 88,725 | 62.86 / 41.98 / 48.89 | green |
| seed 0, m2400 (the gate's), box, 8aacf5e26 | 1.68 (2,388) / 1.61 (157) / 1.83 (81) | 386 of 386 | 1.67 / 1.49 / 1.69 | green |
| seed 1, m2400 (the child's), box, f500b2ae6 (merged with 0.9.293) | 10.45 (48,997) / 10.84 (1,524) / 9.33 (853) | 4,603 of 4,603 | 10.38 / 9.92 / 8.97 | red: RIM1's (§5) |

**The m4000 figure:** industry 54.84 km against the homes' band 57.63 km (seed 0, the box, 37abf4451 on
0.9.290). After the merge with 0.9.292 (MED3's health, RES5's home market), seed 0's city is another one: 55,161
people at m2400 and a ring of 1.68 km, against more than 260,000 home boxes before. Its m4000 ring is industry
43.53 km against the homes' 67.94 (laptop). There the plans' boxes alone are green too (41.98 against 62.86),
so on today's main the known red no longer needs CL7's count. The count stands for the reason in §3: the watch
reads the map that is drawn.

**No model figure moves.** The diff touches only the playtest's watch and a visibility modifier on `CityMap`,
which nothing in the model reads. Seed 0's sixteen checkpoint lines on the box match main's byte for byte (one
md5). The plans' ring is main's to the box. No ensemble or 80 is owed.

## 5. Checks

- Named on the box (0.9.290): LongPlaytest -Dplaytest.months=4000 (seed 0) and -Dplaytest.seed=1, green as
  above. CopperRefiningCheck: known red only. Its child line is OK; the red is main's Rod Mills line
  (gate.txt). PlanCheck and PowerPlanCheck: known red only (gate.txt's (g) and 9). MapCheck and BridgeMapCheck:
  green.
- `./batch-check.sh --pick` (133 of 311, not ALL) on 0.9.290. The box held ensembles and RES5's dry run, so it
  ran on the laptop in two parts around the 05:00 restart (02:15-04:44, then the 69 owed by name, 05:06-08:44).
  Every red was main's (gate.txt or known-reds) except three kept-against-new pixel comparisons on the laptop:
  KeptCheck 83 (Household money) and 108 (the chain's picture), ChainPictureCheck 7, and SankeyCheck. The diff
  touches no screen.
- On the merge with 0.9.292 (8aacf5e26), on the box: KeptCheck, ChainPictureCheck, SankeyCheck,
  CopperRefiningCheck and LongPlaytest give exit 3, known red only. The three pixel reds are green there, so
  they were the laptop's. KeptCheck's one red is KMW1's land office ("a plot bought ..."), filed by MED3. The
  child is OK (exit 0, 3.8 min). LongPlaytest -Dplaytest.months=4000 is green (laptop, the box being held).
- `./batch-check.sh --fast` on the merge: compile OK, maps regenerated, Stale 0 firm findings.
- **The ALL dry run** on the merge with 0.9.293 (f500b2ae6), on the box: cbs-gate-CL7-V3gFAEV6. The suite ran
  3,643 s and stopped on one NEW cause, three lines: CopperRefiningCheck's child ("the child ran the
  playtest's seed 1 to its end ... FAIL exit 1, 2.6 minutes"), with its `exit 1` and `3 FAILED` tallies. The
  child's other two reds, Rod Mills and the Rotterdam rule, are gate.txt's. The child's playtest flags
  "industry stands farther out than the homes" at m2400. A box rerun of seed 1 on f500b2ae6 gives every drawn
  box industry 10.84 km (1,524) against the homes' band 10.45 (48,997), and the plans' boxes alone 9.92 against
  10.38, green. It was green on 0.9.292's merge (the child OK, 3.8 min); MED4's city moved it. The cause is the
  packing at the city's edge. `CityMap.packAtEdge()` deals in `BuildingVisual.rankedTypes()` order, the
  largest footprint first, from the farthest tile, so the packed industry takes the city's outermost tiles:
  155 packed industry boxes at 18.92 km against 4,385 packed homes at 11.13. The drawn map really stands
  industry at its rim on seed 1. The packing is main's, and CL7's count is what shows it.
- **The call (the orchestrator's, 11:50), rule 3.** The drawn count stays; going back to the plans' count would
  narrow it. A packing mend after the review would cost a second review and another dry run, for a placement
  RIM1 reworks anyway. So the child's row stays as a known red owned by RIM1: three rows in the ship file's
  `## known-reds`, the child line and its two tallies. RIM1's row gains the packing order, and its proof gains
  seed 1's child green at m2400 on every drawn box.

**Row 53 comes off, and row 6 stays under RIM1.** Both are CL7's own rows, and `ship.sh` takes a batch's own
rows out before it judges (GR2). Row 53, seed 0's m4000, is green on the drawn count: on 0.9.290 on the box,
and on 0.9.292's merge on the laptop. Row 6, seed 1's child, is green on 0.9.290 and 0.9.292 but red on 0.9.293
on the drawn count, so it comes back in the ship file under RIM1 with the cause above.

## 6. Calls taken

- ★ Count every drawn box (taken), rather than make the map put the rim's homes nearer. (a) and (b) are the two
  ways of placing them nearer, and both fail as measured. The rim's share of the drawn city is now printed in
  the report on every run: 31% at 0.9.290's m4000 on the box, about 26% on 0.9.292's, nearly all of it homes.
  Its cause is the map/model homes-density mismatch (DM3, FB5): the map's homes take about 3 plots a house with
  their streets, against the model's 0.83. That cause is queued as **RIM1** (the ship file's `## queued`), on
  REV-CL7's finding 2: once CL7 closes, the packed rim has no other owner.
- Seed 1's row: nothing to mend on 0.9.290, where the wider count kept it green (11.20 against 8.66). On
  0.9.293 the packed industry makes it red, and it stays a known red under RIM1 (§5, the dry run and the call).
- REV-CL7's nit goes in RIM1 too. A band's packing that is not current when the ring is read drops its boxes
  silently (`packedIn` gives null). The report's "N box(es) of the M the map's packing drew" shows the gap in
  print, but no flag fires on it. A flag there (the packed boxes counted against those drawn) would be code after
  the review, with the LongPlaytest reruns it needs, so it goes to RIM1.

**The packed rim and the ground the city owns** (`CityMap.packedCounts()`: packed, drawn smaller, with no
ground, beyond the ground the city owns). These come from the probe, `docs/queue/CL7/CL7Probe.java`, on kept
laptop cities.

| city | packed | drawn smaller | no ground | beyond | drawn in all | packed share |
|---|---|---|---|---|---|---|
| 0.9.290, seed 0, m4005 | 105,680 | 7,805 | 0 | 0 | 370,965 | 28.5% |
| 0.9.292, seed 0, m4005 | 88,725 | 7,191 | 0 | 0 | 341,459 | 26.0% |

At m4005 the founding district's plan alone leaves out 77,803 homes against the 453 it places (0.9.290), and
76,344 against 379 (0.9.292). No packed box stands beyond the ground the city owns on either.

## 7. Left for Jerus

Nothing for Jerus now. RIM1 is queued: the packed rim, its share of the drawn city, and the map/model
homes-density mismatch behind it. Its place on the queue is the orchestrator's. Until RIM1, Jerus's "industry on
the outer rim" shape still shows in seed 1's packed rim: on 0.9.293 the packing at the edge stands 155 industry
boxes at 18.92 km, beyond the packed homes at 11.13, and the drawn ring is red there (CopperRefiningCheck's
child, a known red under RIM1).

## For the manual

Nothing: the map is unchanged, and the ring watch is a harness's.
