# GDV1 - builder's notes (a study: why the city's monthly GDP swings so much)

Brief: `docs/queue/GDV1.md` and its QUEUE row. A study: nothing in `src/` changes.
The report is `docs/studies/GDV1.md`.

## Working record (kept as it is decided)

- Main at the start: `c0f7cd42b`. `./batch-check.sh --fast` green (compile, maps, stale 0 firm, tree 0).
- **The desk's figures reproduced** from WD1's 80 CSVs (0.9.323, `8de7f11a7`, copied read-only to
  `target/gdv1/wd1/`, script `target/gdv1/desk.py`): gdp_month sd of monthly log changes, median over
  16 seeds, AUTO2 149.71% / 46.38% / 27.67% (years 1-3 / 4-10 / 11-50; sample sd, months with a
  non-positive GDP dropped, 80 of 102,352 rows); wanted 9.94 / 2.37 / 2.68; pop 12.28 / 1.48 / 0.62;
  fx 0 / 0 / 3.98; index 0.57 / 0.91 / 0.76. The desk's 150 / 46 / 28 are these rounded.
- **Probe on main** (box, scratch clone `/home/jerus/cbs/scratch-GDV1` at `c0f7cd42b`, earth-2 and
  world-1 from the box's data): `tools/ensemble/Ensemble.java` copied to `target/gdv1/probe/` with
  NationalAccounts' parts as columns, then each sector's exports, imports and local sales. AUTO2 seeds
  0-15 to month 600 and ZERO_HOT seeds 0-7 (its run ends at 402): `target/gdv1/main/`; the
  per-sector run, AUTO2 seeds 0-7: `target/gdv1/main2/`. Script `target/gdv1/parts.py`, output
  `target/gdv1/parts-main.txt`.
- **Main's swing is smaller than WD1's tree's**: gdp_month 142.5% / 37.7% / 18.8% (AUTO2).
- **What drives it in a grown city (years 11-50, AUTO2):** the share of GDP growth's variance
  (cov of each part's contribution with growth over growth's variance): construction 0.36, exports
  0.77, imports -0.12, inventories 0.00, consumption 0.00, government 0.00. Construction's sd of
  monthly log change is ~100%; exports' 13.5%, at 168% of GDP. The desk's guess (inventories) is
  wrong: inventories' contribution sd is 5% of GDP but uncorrelated with GDP's swing.
- **Real figures** by a helper: `target/gdv1/real/real.md` (scripts and raw downloads beside it).
- **By sector** (`target/gdv1/sectors.py`, `sectors-main.txt`): the Construction sector's own exports
  ("Work sold abroad", FC2: the builders' spare points sold abroad, `Construction.sellPointsAbroad()`,
  settled by `Game.settleForeignCrews()`) are ~10% of GDP with an sd of log change of ~560% and 0.60
  of GDP growth's variance in years 11-50 (0.81 in years 4-10). Seed 0: ~330 a month when nothing is
  built at home, 0 in every month a home site runs, ~30 in months 326-330. Manufacturing's gross
  exports and imports swing together and net out (0.02).
- **The mechanism, traced by a helper (Explore, file:line in its report, kept here):**
  1. The price of a point sold abroad is the exchange rate times the founding cost per point of
     whatever has points owed on site, or of the whole standing city when nothing is on site
     (`BuildingManager.exportPriceOf` ~7476, the base ~283-313; `BuildersShort` ~188). A road or a
     water plant costs ~1 a point, a house 26.6: the same crews' month sells for ~12x less when a small
     site is open at home. Pricing, not activity.
  2. The knee: while the home queue holds more than 9 months of work at full staffing, the price is 0
     and nothing is sold (`BuildersShort` ~47-65). A burst order passes it at once, so the sale stops
     even in a month with 109 of home work.
  3. Home work is booked as work put in place (revenue recognised as points are applied,
     `Construction` ~510-521; `Game` ~17451), as agencies book it. The orders really come in bursts:
     in the played city the auto-builder (on in LongPlaytest only, `startAutomaticWorks`; off for a
     player by default, `AutoBuilder` ~222) orders a service when the stock falls under a 15% margin,
     sized to open within 12 months, and businesses order their own. Past ~20 months queued the work
     goes to foreign crews (imports), which offsets much of a big burst.
- **What a player sees monthly:** History's "GDP (month)" trace, the Economy page's "this month",
  Summary's "Monthly GDP", the time-skip report's "Monthly GDP" change. The strip, History's
  "GDP (yr)" and the Economy page's trend are twelve-month figures.
