<!-- readiness: provisional -->
## changelog
### {next} — PL1, a building's power draw follows what it does — 2026-11-30, ready, see docs/queue/PL1-notes.md
A building drew its template's power whatever it did: an idle works loaded the grid, and was billed, as a full one. Its
draw is now a standing share, which no output moves, and the rest in proportion to its activity: what a works made of its
nameplate, or the share of its posts filled where it makes nothing sold, struck once a month as the month's goods are made
(`Sector.settleActivity()`, saved) and read by the load, the water works, the bill, the utility's invoice and the
electrolysers' saving alike. The shares are measured, by sector (`PowerDraw`): the EIA's MECS 2022 and CBECS 2018, the
DOE's mining study, ACEEE's farms; a refinery 5 %, a steelworks 11 %, a coal mine 27 %, a shop 88 %. Homes, the city's own
buildings, the bank, rail, oil and forestry draw whole. A works' own plant follows its run. The forecasts plan at the
activity no month's order cut, and weigh new units whole, so a plant built ahead is not undersized. `PowerDrawCheck`
(200 assertions): a works staffed then idle, its load and bill to 1e-9; the held figures, each red by mutation; the save.
## queued
| PWF1 | The order floors (`flowCostPerUnit`, the refinery's run rule) count the power a run saves, which follows the run since PL1 | [PWF1](docs/queue/PWF1.md) |
