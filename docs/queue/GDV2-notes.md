# GDV2 notes - GDP priced right and read over twelve months

Builder: Claude (Opus 5.5), headless, worktree `cl-GDV2`, branch `batch/GDV2`, cut from main `7c48f9c4d`
(0.9.359). The requirement: `docs/queue/GDV2.md` and its QUEUE row (Jerus, 2026-12-18, desk chat).

## Step 0: GDV1 reproduced on main, before any change

- GDV1's probe (`%TEMP%\cbs-kept-GDV1\gdv1\probe\Ensemble.java`, copied to `target/gdv2/probe/`) played
  main `7c48f9c4d` on the gate box in a scratch clone, `/home/jerus/cbs/scratch-GDV2`
  (`run-box.sh <commit> <tag>`, AUTO2 seeds 0-15 to month 600, 8 JVMs at a time, my PID 2079104),
  CSVs in `target/gdv2/main/`. Measures by `target/gdv2/measure.py` (GDV1's: sample sd of monthly log
  changes, months with GDP <= 0 dropped, median over seeds) and GDV1's own `cf.py` on seeds 0-7.
- **gdp_month, 16 seeds: 142.5% / 37.7% / 18.8%** (years 1-3 / 4-10 / 11-50), GDV1's figures to the digit.
- **cf.py, seeds 0-7: as booked 142.1 / 41.2 / 18.6%**; the crews' points at their 12-month median price
  141.7 / 25.6 / 15.1%; no crews' exports 142.2 / 31.8 / 15.0%: GDV1's table to the digit. So the young
  city (years 4-10) reads 41% and the grown (11-50) 18.6%, as the brief says.
- **fx, 16 seeds: 0.00% in years 4-10, 3.78% in years 11-50; 2.85% without the money reforms' resets**
  (|monthly change| > 20%). The rate is held through year ten in AUTO2, so only years 11-50 carry a swing.
- The twelve-month sum moves 12.2% / 5.1% / 2.9% a month; the crews' price a point swings 76% a month in
  years 4-50 and a sale abroad happens in 48% of the grown city's months.
