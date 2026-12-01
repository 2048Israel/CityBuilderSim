<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-PL1-74ZvZqWI -->
<!-- readiness: provisional -->
## changelog
### {next} — PL1, a building's power draw follows what it does — 2026-11-30, ready, see docs/queue/PL1-notes.md
A building drew its template's power whatever it did: an idle works loaded the grid, and was billed, as a full one. Its
draw is now a standing share, which no output moves, and the rest in proportion to its activity: what a works would make of
its nameplate with its power whole, or the share of its posts filled where it makes nothing sold, struck once a month as the
month's goods are made (`Sector.settleActivity()`, saved) and read by the load, the water works, the bill and the utility's
invoice alike; a brownout neither lowers it nor raises it. What a works' own plant generates follows what was made, the
brownout in it (a blast furnace not blown makes no gas), and the electrolysers' saving the hydrogen made. The shares are of
electricity, by sector (`PowerDraw`): the EIA's MECS 2022 and CBECS 2018, the DOE's mining study, New York's farm audits (an
estimate): a refinery 5 %, a steelworks 11 %, a coal mine 27 %, a farm 45 %, a shop 88 %. Homes, the city's own buildings,
the bank, rail, oil and forestry draw whole. Forecasts plan at the activity no month's order cut, and weigh new units whole,
so a plant built ahead is not undersized. `PowerDrawCheck` (426 assertions): a works staffed then idle, its load and bill to
1e-9; brownouts; the held figures, each red by mutation; saves in the founding month and mid-month.
## queued
| PWF1 | The order floors (`flowCostPerUnit`, the refinery's run rule) count the power a run saves, which follows the run since PL1 | [PWF1](docs/queue/PWF1.md) |
## known-reds
FoodProcessingCheck | ...and the sector still owns nothing in it, which is what these two rules are about | FS11 | 2026-11-30 | The played town's moved path at 40 houses: it misses the 80 % staffing of its first Bottling Plant by six points at m163 (main's law plants it at m166) and never wants one in 600 months; at 38, 39, 41 and 42 houses both laws want it at m63 to m149, within ten months of each other (PL1-notes 6d)
