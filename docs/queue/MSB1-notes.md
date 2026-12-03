# MSB1: one mine's site stands once on its box

Builder: Claude (Opus 5.5, headless), on `batch/MSB1` cut from main at 858c63512 (0.9.255). Started by the orchestrator, 2026-12-02.
The row: QUEUE.md's MSB1, found by UX17's `MapHooksCheck` 15 (docs/queue/UX17-notes.md, "Found on the way").

## 1. What was found, on main

Caused on main with the check's own fixture: `MapHooksCheck.worked()`, `MapCheck.coastal`'s world (seed `Founding.DEFAULT_WORLD_SEED`)
with every site of its ground worked, side 14 (136 districts, 1,685 sites). The fixture is a map drawn at once, with no months to give.
District (4, -5)'s `siteList()` holds one 6 x 6 iron box twice, at list places 71 and 100. Both copies are state 1 and mine 14.

- The two numbers in the row are the box's first plot, x0 366135 and y0 372664, not two plots. The box is x0 366135 to x1 366140 and
  y0 372664 to y1 372669.
- **It is not one site listed twice.** It is two land sites of two different fields:
  - Deposit cell 66786, index 65554 (centre 366125, 372654; 23 sites; hematite), its site 22, centred at (366137.85, 372666.85);
  - Deposit cell 66786, index 65555 (centre 366119, 372667; 29 sites; hematite), its site 28, centred at (366138.28, 372667.00).
- The two centres are 0.43 and 0.15 plots apart. An iron site is 6.43 plots wide, so `CityMap.siteListWithRuns`'s rounding to plots
  (`Math.round(cx - w / 2)` ...) makes the two one box.
- Ruled out by the probe:
  - no legacy field (`legacySites()` 0);
  - no cell twice in `CityLand.cellsUnder`;
  - no deposit twice in `fieldsIn`;
  - no field gives two of its own sites one place;
  - no district's journal read twice.
- **The cause differs from the brief's three guesses**, so this batch builds to the cause. `World.drawPool` draws each field's centre in
  its cluster's disc with no spacing from the other fields. Fields lie on each other's ground, and now and then two of their sites
  round to one box of plots. The map then listed that box once per site, so it counted, tinted and outlined one box twice.
- In the model nothing is doubled. Each site is one of its own field's sites, counted once in its field. Every works covers the sites
  it takes. The economy reads no site list (CityMap: "NOTHING IN THE MODEL READS IT").

The same on an Earth world (Tom Price, -22.70, 117.80, EarthDepositsCheck's spot; side 14; 224 districts; 145,345 iron sites in 1,975
fields), by the probe (target/probe/MsbProbe2.java, not committed):

- 386 pairs of sites on one box, in 384 groups (one of three);
- 2 of those groups have sites centred in two districts (box 378187, 377853 in districts (5, 3) and (5, 4));
- in 109 the sites carry different works, or one a works and one none (20);
- in 20 the holdings differ (one owned, one not);
- never two resources on one box, on either world.

The rare end of a general overlap: 61% of the Earth's sites (88,704) overlap another field's site in part (213,382 pairs), and 1,003
pairs share a first plot at another size. On the coast, 266 of 1,685 sites do, in 301 pairs. A field's own sites never touch each
other. That general overlap is queued (section 6, FAP1); this batch mends the box.

## 2. What changed

**CityMap** (the map's model; the drawing, TilePainter, MapTiles and ui/, is untouched):

- `walkSites()` is the walk `siteListWithRuns()` was, unchanged for a district's own sites, their order and the runs they pop.
  - With an edge collector it also takes the sites centred in another district whose boxes overlap this one's plots, with no works.
  - It looks for fields one plot wider then, as a rounded box can lie half a plot past its field's `reach()`. A field found only by
    that pad has no site of its own here, so the own walk's order does not move.
- `siteListWithRuns()` now lists each box once on the whole map.
  - The sites on one box are the district's own plus the edge sites with that box. An edge site's works come from walking its own
    district with that district's runs, once a call (`worksOfEdge()`).
  - The one kept is the first by `SITE_KEPT`: a works first, then a holding, then kind, cell, index and site, an order of its own,
    never the walk's. If it is the district's own, it takes the place of the box's first own site. If it is another district's, that
    district lists the box.
  - With no repeat (the usual case) the list is the walk's, in its order. A repeat is found by the corner key in a HashSet, and the
    whole box is compared only on a hit.
- `siteList()` keeps a list that asked a neighbour against that neighbour's version too (`siteListConsulted`, `consultedStand()`). It is
  cleared where the lists are cleared (the holdings' states moving, `forgetPainted()`).
- `siteMask()` passes a runs lookup that takes the captured runs where it has them (the before-mask). A neighbour whose kept list asked
  an overridden district is worked out again from the overrides (`askedOverridden()`), so a box is never in both lists or in neither.
- `sitesWalked()` is package-private and is the harness's "before": the district's sites as `siteList()` listed them before MSB1.

**Why the plans and the reserves do not move.**
- The kept site carries a works if any site on the box has one, and the boxes merged are identical.
- So `siteMask()` (the plans' site classes, mined wins) reads the same plots in the same classes, and so do the reserves' guard
  (`reserveBlocked()`: mined boxes) and the field squares (`siteSquares()`, a union).
- `MapCheck.Drawn` and the painter already told a site by its first plot (`TilePainter.Input.siteKey`), so they counted the pair once
  before. Now the list agrees with them.

**Harnesses:**

- `MapCheck` 27, "every site stands once on its box: the coast's, and the Earth's at Tom Price" (`sitesOnceABox()`, `earthWorked()`). It
  asks every district of the map, the ring about it and the ring about that, before (`sitesWalked`) and after (`siteList`), and proves:
  - (a) the premise: on the coast, the MSB1 box twice in district (4, -5)'s walk (`MSB1_X0`, `MSB1_Y0`, `MSB1_DX`, `MSB1_DY`); on the
    Earth, boxes straddling two districts and boxes of differing works;
  - (b) no box twice in one list, and (c) none in two lists;
  - (d) the listed boxes are the walked set, and the count is the walked count less each box's repeats;
  - (e) nothing lost: the boxes with a works are the same before and after, and a box is owned when any of its sites is;
  - (f) the walked works by type are what the districts' runs lay, and asking the lists moves no total;
  - (g) a list asked again is the list.
  - Without the Earth file the Earth half is not run, as `MapCheck.fullFile` does; a `-Dcbs.earth` naming a missing file fails.
- `MapHooksCheck` 15: one new line, "the coast's sites stand once each on their boxes (MSB1)". With it, section 15's count, tint and
  outline are each drawn once. No other assertion there changed.

## 3. The calls (★ a design choice)

1. ★ **Mended in the map's list, not in the world's draw.**
   - Positions are continuous in the land; the box is the map's rounding to plots, made in `siteListWithRuns`. That is the brief's "a
     list that adds without asking", and not the drawing.
   - Keeping fields apart in `World.drawPool` would move every world's fields, each city's ground with them, the trace, and the save
     floor. Laying a site off another field's site in `Deposit.siteAt` needs every overlapping field's layout, which on the Earth
     chains through clusters.
   - Both are the general overlap's, queued as FAP1 (section 6), not this batch's.
2. ★ **Identical boxes only.**
   - The brief's law is one box. Same-corner pairs of another size (1,003 on the Earth) keep two entries, as they do today. Merging
     them would change the plots the plans' mask reads.
   - They are FAP1's, with the general overlap.
3. ★ **The kept site: a works first, then a holding, then the field site's ids.**
   - So nothing drawn loses its works, and the mask and guard read what they did.
   - It is a canonical order, never the walk's, so the two districts of a straddling box choose alike.
4. **Every site still pops its holding's runs.** Every works covers the sites it covered, and no other site's works moves. A save's
   runs (the sidecar's `siteRuns`) are read exactly as before.
5. **Straddling boxes handled, not left:** two of them on the Earth fixture, which (c) shows red unmerged. The neighbour's version
   keeps the cache honest; the slice showed the rebuild on a bump (probe `Msb27c`).
6. **The second world fixture is the Earth.** The brief's "both world fixtures" are a generated world (the coast) and an Earth world. No
   harness had a worked Earth map, so `MapCheck.earthWorked()` builds one on `coastalDrawn`'s layout (about 5 s).

## 4. Old saves, the trace

- **Saves:** no site list is saved; the lists are drawn at read. The sidecar keeps each district's runs ({holding, type, sites}), which
  are popped exactly as before. A save whose ground holds two sites on one box loads to one box with no conversion and no format bump.
  No save, map, plan or conservation check is weakened.
- **The trace:** nothing in the model reads the map, and the plans' inputs do not move (section 2). The playtest's trace does not move,
  so there is no ensemble; the pick's LongPlaytest run is the check (section 5).

## 5. The checks

- Red on main, by mutation. The mutation is `siteListWithRuns` returning the walk unmerged, which is main's list exactly.
  - The coast: (b) "1 repeats in 290 lists"; (d) 1,856 listed where 1,855 are due.
  - The Earth: (b) "581 repeats in 387 lists"; (c) "2 of 185710 boxes"; (d) 186,222 listed; (e) 20 and 20.
  - That is 7 FAIL. With the mend, 23 OK and 0 FAIL (the driver target/probe/Msb27.java).
- Green with the mend, section 27:
  - the coast: 1,855 boxes walked, 1 merged, 1,855 listed;
  - the Earth: 185,710 boxes, 511 merged, 2 straddling, 109 of differing works, 185,710 listed.
- `./batch-check.sh --fast` (at eb79f1ea7): exit 0; compile OK, maps regenerated, Stale 0 firm.
- `sh tools/pick.sh origin/main HEAD`: 34 of 293 harnesses; review: not needed (no money, saves or threading).
- `./batch-check.sh --pick` at 16dd82039 (0.9.256 merged; laptop, one harness at a time; the box reserved for MWT2): all 34 run, "known red only - RailDrawCheck, PlanCheck, LongPlaytest", each a line of `docs/notes/known-reds.txt` (PlanCheck's under PX2 and PW2-B, LongPlaytest's under CL7, RailDrawCheck's own row); 15 timing assertions soft (EarthTerrainCheck 1, MapCheck 13, PlanCheck 1), as builders' runs time. MapCheck whole: "All checks passed", section 27 as above; MapHooksCheck whole green, 15's new line among it; LandmassCheck green.

## 6. Queued

- **FAP1** (this batch's ship file): two fields' sites stand on each other's ground, with the figures above. Check reality first: two mines
  never share ground, and a land office does not sell one plot of ground twice. Whether fields are kept apart in the world's draw, or the
  map lays overlapping sites apart, is that batch's to settle.

## 7. Left for Jerus

Nothing.

## 8. For the manual

Nothing a player reads changes. Where two fields lie on each other, the map now draws one site, outline and count for a box both reach,
where it drew two on top of each other. The manual is not this batch's.

## Where it stands

- The first pick (on 0.9.255) was stopped at 14 of 34 when the laptop went offline (16:20 to 20:05). It had no FAIL. Its runs were ended by
  their process ids.
- The pick was run again whole after merging 0.9.256 (CRL2), at 16dd82039 (section 5).
- 0.9.257 and 0.9.258 (MWT2, KPZ1) were merged after it: 53498dd96, `--fast` green.
  - Neither touches `CityMap` or the harnesses this batch changed.
  - MWT2's off-thread reads (`LandReads`, `ui/MapRead`) ask no site list.
