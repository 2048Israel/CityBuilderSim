<!-- readiness: provisional -->
## changelog
### {next} — FRZ1, the old monthly report leaves the console — 2026-12-11, ready, see docs/queue/FRZ1-notes.md
Jerus froze 0.9.317 twice from NetBeans on a console nobody read, and asked
of the monthly CITY FINANCIAL REPORT "why is that even therer?". The old text
report from before JavaFX now prints only with Settings' "Monthly reports" on
(off by default; it printed every month regardless): Game.printStartOfMonth
and printEndOfTurn return unless it is, and the materials and
finished-construction lines (BuildingManager, BuildingsStacks) are gone. No
model figure changes, no saved field. PlaytestFixCheck reads the report with
the switch on and proves a month prints none of it with it off. Narrowed and
shipped on Jerus's word (12-11 23:01) without the whole suite; the console
half of the log on its own thread and the menu click moved to FRZ2.
