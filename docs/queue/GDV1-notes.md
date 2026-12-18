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
- **The crews' price, measured** (third probe, AUTO2 seeds 0-7, `target/gdv1/main3/`, columns
  `cx_points`, `cx_receipts`, `c_handed`): seed 0 sells a steady ~250-274 points a month, priced
  1.19-1.37 a point with nothing on site and 0.10-0.14 with a small site open; the statement books the
  sale a month after the points. Verified in the source: `BuildingManager.pricePerPointOf` (283) takes
  the founding cost per point of the points owed on site, else the standing city's mix;
  `worldPricePerPoint` (311) is the exchange rate times it; `exportPriceOf` (7476) is 0 past
  `BuildersShort.KNEE_MONTHS` (47, = `BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING`, 9).
- **Counterfactuals** (`target/gdv1/cf.py`, `cf-main.txt`; sd of monthly log change, median of 8 seeds,
  years 1-3 / 4-10 / 11-50): as booked 142.1 / 41.2 / 18.6%; the crews' points at their trailing
  12-month median price 141.7 / 25.6 / 15.1%; no crew exports at all 142.2 / 31.8 / 15.0%;
  construction's net term at its 12-month mean 11.6 / 6.5 / 5.3%; the economy without the builders
  24.7 / 7.3 / 7.7%. Quarterly sums barely help (51.7 / 37.1 / 16.0%): the bursts last ~10 months.
- **Founding years** (`target/gdv1/trend.py`): population grows 9.8% a month on average and never
  falls; about its own 7-month trend it swings 1.8%. Demand grows 9.0% a month, falls in 3% of months,
  4.9% about its trend. GDP falls in 32% of months. Population 24 at month 2, ~200 at 12, ~500-680 at 36.
- **fx** (`target/gdv1/fx.py`, `fx2.py`): main 3.78% in years 11-50; 2.85% without the money reforms'
  resets (|change| > 20%, 1.8 a run, CUR1); GDP does not jump at those months.
- **Real figures** (helpers, `target/gdv1/real/real.md`): monthly GDP sd of log change, SA: Canada
  0.34% (36-10-0434-01, 1997-2019), UK 0.52% (ONS ECY2); quarterly SA: US 0.63% (NIPA 1.1.5),
  Canada 1.09% (36-10-0104-01; NSA 4.35%), Estonia 2.66%, Malta 2.12% (Eurostat namq_10_gdp,
  1995-2019). Retail sales SA m/m 0.63-1.05% (FRED RSAFS, StatCan 20-10-0008-01). Tumbler Ridge BC:
  3 people in 1981, 3,833 in 1984 (secondary, Halseth 2002).

## Calls

- ★ The two policies are AUTO2 and ZERO_HOT: the ensemble's other three run AUTO2's path until month
  600 or 1800, so within years 1-50 only ZERO_HOT (0% from month 42) differs. ZERO_HOT's run ends at
  402; its years 11-50 are months 121-402.
- ★ The swing's measure is the desk's (sample sd of monthly log changes, months with GDP <= 0
  dropped); the split uses contributions (part's change over last month's GDP), which sum to GDP's
  growth exactly, and their covariance shares.
- ★ Probes on the gate box, scratch clone `/home/jerus/cbs/scratch-GDV1` at `c0f7cd42b`, while
  `check-box.sh --status` showed it free; 8 JVMs at a time, my own PIDs (336248, 483283, 765315).
- ★ Inventories are not the cause, against the brief's guess: their contribution moves 5% of GDP a
  month but not with GDP (share 0.00), because GDP1's rule cancels an unsold import with the stock.
  Built to the cause found: the builders' crews, priced by the home site and switched at the knee.
- ★ Proposed, not built: (1) the crews' work abroad priced at the standing city's mix, (2) contracts
  with a term and a taper toward the knee, (3) the one-month GDP places on screen shown as twelve or
  three months, Jerus's design call. Not proposed: smoothing the books, flooring GDP, changing
  inventories or the auto-builder. The proposed row is in the study, not queued (contract 1).
- ★ The conceptual sources in section 4 of the study (2008 SNA chapter 10, BPM6 chapters 4 and 10,
  ONS's three-month guidance, Statistics Norway's Mainland GDP, Ireland's CSO GNI* and modified
  domestic demand, BEA's annual county GDP) are cited by name from the agencies' standing practice,
  not fetched for this note; every figure in the tables is from a downloaded file in
  `target/gdv1/real/raw/`.

## The report

`docs/studies/GDV1.md`, one line in `docs/studies/README.md`. Nothing in `src/`, the screens, the
saves, the dials or the checks changed.

## Checks

- `./batch-check.sh --fast`: green (compile, maps, stale 0 firm, tree clean but the ship file).
- `sh tools/pick.sh origin/main HEAD`: scope "leaves the simulation alone"; pick NONE of 330; review
  not needed (no money, saves or threading in the diff). So no dry run is owed.
- `sh tools/known-reds.sh GDV1 docs/queue/GDV1-ship.md`: exit 0.
- The box's scratch clone `/home/jerus/cbs/scratch-GDV1` is kept until the ship, for a rerun if the
  review asks; it holds only the probe's runs.

## For the manual

Nothing for the manual from this batch: no screen, figure or rule a player meets changed. If the
proposed row is built, the manual's GDP page would say which figure is the month's and which the
twelve months', and that the builders sell spare crews abroad on contracts.

## Gate stop, 2026-12-18 ~14:25

The first gate (`/home/jerus/cbs/runs/cbs-gate-GDV1-unxzvAEp`) stopped at the records: the changelog
heading had no `{next}` (it was written untagged, as XC1-S's study was) and the gate ran tagged.
The orchestrator then chose an untagged ship (--no-tag: a study changes nothing a player gets), so
the heading is untagged again and the marker dropped; its first stop was the gate run without --no-tag.
