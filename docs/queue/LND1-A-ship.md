<!-- readiness: provisional -->
## changelog
### {next} — LND1-A, land receipts that count water, and the best N that stops at dry ground — 2026-12-16, ready, see docs/queue/LND1-A-notes.md
Land purchase receipts and their log notes now report dry ground and water
separately, plus any ice on polar plots, instead of measuring dry ground alone:
a water plot no longer reads "Bought 0 m²" and multi-plot totals include both
dry ground and water. "Buy the best N" (Game.nextLandParcels) now stops at
offers with dry ground, skipping water-only offers; the stepper, button label,
ground bar, room line and price show only what it will buy, and an all-water
shelf explains that water plots must be picked directly. Monthly decisions,
transactions and the save format are unchanged (LongPlaytest's 2,400-month trace
is byte-identical across all eight CSVs).
## cost
model: untouched. Game.landAreaWords() formats the receipt and GameLog note only when a plot is bought (monthly decisions, transactions and LongPlaytest's 2,400-month trace are byte-identical across all eight CSVs). Game.nextLandParcels() is read only by LandScreen and test benches, never by the month. LandCheck's new section 32 runs on the default generated world (LandCheck 19.6 s total on the gate box). No new harness.
## pending
## queued
## known-reds
