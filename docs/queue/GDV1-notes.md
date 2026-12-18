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
