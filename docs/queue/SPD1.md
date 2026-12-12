# SPD1: one speed row

Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the
late-January 2027 launch (23:07: "... with more and more endless work heading
no where, with the game just getting slower and the suite exploding in size";
23:11: "Yes, cut it"): row 9, "one speed row: AP9, LRS1, MWT3, MKT1". Four
rows of `QUEUE.md`'s Queued table, one batch now. Each part's row follows as
`QUEUE.md` had it, its brief link with it (links relative to the repository
root); the part's brief holds the detail. What a part finds is mended in it if
a player would notice it, otherwise dropped (`docs/contract.md`, section 1).

## The parts

| batch | what | brief |
|---|---|---|
| AP9 | Slot 9 at 50x after AP8 (Build 9.3, Land 9.6 months a second in the quieter run): private investment (`Game.runPrivateInvestment` 13.8% of the FX thread, `EquipmentFit.priced` 5.3% under `NewUnit.standingWhile`), `HouseholdBalance.followThePeople` (10.6%; `Household.bondFace` boxes its id, `Integer.valueOf` 4.4%), the bond clearing's `settle` and `capacity` (about 6%); measured before and after, exact (the trace's eight md5s equal) | [AP9](docs/queue/AP9.md) |
| LRS1 | The map's links and runs, faster and exact: AP3 (a stuck highway link searched again only when its inputs change), AP4 (an island link re-measures only the districts that moved) and AP14 (a loaded city's first month lays every run again) (a combined row, QM1 2026-12-09) | [LRS1](docs/queue/LRS1.md) |
| MWT3 | (after MWT2) A purchase's own ground recount, Game.buyLandParcels() > LandManager.landChanged() (landmasses, water sites), reads the Earth's file on the screen's thread: 51 reads in MapWaitCheck 11's cold purchase. Measure a played city first; warm or move it without splitting a purchase across threads. | [MWT3](docs/queue/MWT3.md) |
| MKT1 | Drawing a page prices the debt market (`Game.rolloverPlan()` -> `quoteTBill()` -> `priceTheDebtMarket()`), so a draw changes the model and a page's figures depend on the order it reads them in (UX20's Finances hub, 9.66% then 9.71% in one month). Price the market at the month's end, in `Game.nextMonth()` and its `SimulationEngine` twin, so a page only reads | docs/queue/UX20-notes.md, "★ Findings and calls" |
