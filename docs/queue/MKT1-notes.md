# MKT1 — price the debt market before drawing a page

## What the page was doing

[SPD1](SPD1.md) ends with this change to the simulation. The starting
point is c66a9cade. The unchanged fast build passed with zero firm
Stale findings and 262 soft ones.

[UX20](UX20-notes.md) observed the Finances hub at month 6,097. Borrow
at home showed 9.66% before making the rollover card and 9.71% after.
The press had changed the treasury balance after the last market price.
Asking for the plan called a bill quote which handed the new inputs to
the market. The hub worked around this by making the last card first.

A domestic auction preview, a call spread or saving, the book, a
buyback preview, the effect of borrowing and a building's lifetime
rate also reached a write. Some updated the cached short rate too.
Even reading the minimum issue size used the tax calculation that
posts wage taxes and contributions. The tax calculation already has a
read-only form, EconomyManager.getTaxIncomeNow.

## The two month methods

Game.nextMonth runs the calendar, the rollover and settlement around
SimulationEngine.simulateMonth. CalendarCheck also calls the latter
directly without advancing the calendar. The full press prices inputs
after the economy update for settlement, strikes the cost of funds and
rate later for capital flows, then revalues foreign debt, closes the
treasury, reports the month, records history and may autosave. A price
before revaluation or before the last treasury changes can still
leave those readers with different figures.

★ Keep the opening inflation and expected inflation on which the
month's curve was struck. A closing price needs the final treasury,
output, tax and book. Reconstructing the opening expectations from
the price index at close would lose information. The existing save
already carries all seven figures.

## The finding in the harnesses

The first run used the original model at c66a9cade. BorrowCheck sold a
short domestic bill, let it mature with the treasury overdrawn, and
saw the city roll it. Before any preview the ledger still priced zero
overdraft. The city was short 1,294.1548607892655. Its posted short rate
was 3.076289778469086% and pricing the closing debt gave
3.1050798258104043%. GDP, tax, advances and the opening expectations
agreed. Another sale left a real bill in the next plan.

★ Reading in both orders catches a disappearing or changing figure.
It can miss a write when two prices happen to be equal. BorrowCheck
also installs a distinct price before each read, compares the whole
saved market bit for bit afterwards, and restores the actual price in
a finally block. The rollover plan, bill quote, borrowing effect, book
desk, book line and building lifetime rate each overwrote the probe.
Together with the two closing figures these gave eight failures.
CalendarCheck separately caught the stale price on return from a
standalone simulation. The two checks kept all their earlier laws.
The fixtures are in eb9f63986, before merging GM1.
