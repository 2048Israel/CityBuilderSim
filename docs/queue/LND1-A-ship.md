<!-- readiness: provisional -->
## changelog
### {next} — LND1-A, land receipts that count water, and the best N that stops at dry ground — 2026-12-16, ready, see docs/queue/LND1-A-notes.md
Land purchase receipts and their log notes now report dry ground and water
separately, plus any ice on polar plots, instead of measuring dry ground alone:
a water plot no longer reads "Bought 0 m²", multi-plot totals include both dry
ground and water, and zero-priced bare-ice plots buy and log cleanly. "Buy the
best N" (Game.nextLandParcels) now stops at offers with dry ground; the stepper,
button label, exact single-offer price, ground bar, room line and BEST VALUE
badge reflect only dry offers, while a shelf without dry ground tells the player
to pick directly. Land funding drops bought plots and never issues debt for
missing ones. Monthly decisions, transactions and saves are unchanged
(LongPlaytest's 2,400-month trace is byte-identical across all eight CSVs).
## cost
model: untouched. Game.landAreaWords() formats receipts only when a plot is bought (LongPlaytest's 2,400-month trace is byte-identical across all eight CSVs). Game.nextLandParcels() is read only by LandScreen and test benches. LandCheck section 32 and FundingPageCheck section 5 add the red-before/green-after checks (LandCheck ~20–34 s on gatebox). No new harness.
## pending
## queued
## known-reds
