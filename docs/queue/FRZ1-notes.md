# FRZ1 notes: the old monthly text report leaves the console

Builder: Claude (Opus), headless, cl-FRZ1. Started 22:5x 12-11 on the full
brief (docs/queue/FRZ1.md); narrowed at 23:03-23:05 by mail from the desk chat
and the orchestrator, on Jerus's word (12-11 23:01): "no, check original 26
files, back in sept 1, those are the only ones that had that terminal stuff,
should take less than 10 minutes and require no suite". The console half of
the log on its own thread, and the sound in the menu, are FRZ2 (queued on main
by the orchestrator, 504f4b688); nothing of them is built here.

## What changed

1. `Game.printStartOfMonth()`: returns at once unless `reports` or `graphs`
   is on. The three rules, `printCityStats()` (EconomyManager's CITY
   FINANCIAL REPORT) and the "Interest Rate:" line moved inside `if (reports)`.
   `reports` is Settings' existing "Monthly reports" switch
   (`ui/UserInterface` -> `Game.toggleReports`), off by default; these lines
   ignored it and printed every month.
2. `Game.printEndOfTurn()`: returns unless `reports` ("--- Month N---",
   "Construction Capacity:").
3. `BuildingManager.finalUpdateBuildings()`: its two println ("Construction
   Materials Produced:", "Total Available:") gone; the `constructionMaterials`
   line kept exactly.
4. `BuildingsStacks`: the "N/M X(s) finished construction." print, its
   "Stalled" and "K month(s)" tails, and the block that only worked out
   monthsLeft for it, gone. Nothing above it moved.
5. `PlaytestFixCheck` section 4, the one harness that read these lines: it
   switches Monthly reports on (quietly) before month 1 and reads the two
   lines as before; then switches them off and proves month 2 prints none of
   the old report's lines (the rules, the report heading, "Interest Rate:",
   "--- Month", "Construction Capacity:", the two materials lines, "finished
   construction"). On main this line is red: printStartOfMonth printed the
   rules, the report and the rate whatever `reports` was (read from the code,
   not run on main: no extra run on his word).
6. README's line on the console window says the old report prints only with
   Monthly reports on.

## Who read the lines (a read-only sweep before removing them)

- PlaytestFixCheck 207-213 (the debt-to-GDP and Interest Rate lines of month
  1): moved behind the switch, above.
- AuctionCheck reads other log lines (the "Automatic building" notes, the
  rollover's): untouched, and green.
- No tool script, no bench, and not Send feedback (Feedback sends text,
  contact, version, os; FeedbackScreen attaches no log) reads any of them.

## The model is untouched

Only prints went, and the calls whose result only fed a print:
`EconomyManager.printCityStats` only reads (getBusinessTax and
getIndustrialTax read `statement.profitTax`; debtToGdpLine is static and
pure); `BuildingsStacks.pointsOnSite()` only sums; `printEndOfTurn`'s
`getTotalConstructionCapacity()` touches caches and counters only (the month's
posts cache, a scope's read counter, LABOUR_COMPARED under AutoBuildCheck's
flag), no figure. With Monthly reports on, the month calls exactly what it
called before. No saved field, no format change. The playtest's trace was not
run (no suite and no ensemble, on Jerus's word above).

## Checks

- `batch-check.sh --here PlaytestFixCheck AuctionCheck NewGameCheck` on
  a39e370e8 (before merging main): PlaytestFixCheck and AuctionCheck passed;
  NewGameCheck red on its known SND1 line ("every figure, flag and word of the
  last city's is put back, or is named as the window's"), the red SND1-F
  mends. Maps regenerated, Stale 0 firm findings.
- Main merged (504f4b688, with SND1-F); `batch-check.sh --here NewGameCheck`
  green (exit 0) once its classes were rebuilt: the first rerun's incremental
  compile kept the pre-merge NewGameCheck.class, without SND1-F's names, and
  stayed red on the same known line. Stale 0 firm findings.
- The regenerated maps: committed only the eight whose content moved
  (dials, harnesses, month-order, the map's README, and the pages of Game,
  BuildingManager, BuildingsStacks, PlaytestFixCheck); the other 829 differed
  from main's by their date line alone (2026-12-11 here, the box's 2026-12-12).

## Calls

- ★ Kept `printStartOfMonth`'s `graphs` branch and the reports-gated
  printers as they were: Settings still offers both switches, and a player who
  turns Monthly reports on gets the whole old report, as the orchestrator's
  narrowed brief has it.
- The full brief's harness sections for the console thread and the menu
  click are FRZ2's, with its brief on main.

For the manual: nothing (the manual is not this batch's). If the manual says
the console shows a monthly report, it now shows it only with Settings'
"Monthly reports" on.
