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

## Where the market is published

★ Game.publishDebtMarket hands GDP, the tax take, the overdraft and
central bank advances to the ledger and prices the short rate on what
the city owes. The full press does that after exchange revaluation
and the last settlement, before the report, history and any autosave.
The earlier calculation that pays taxes in finalUpdateEconomy and the
market inputs for debt service remain in place. So does the rate for
capital flows. Looking up the tax take for pricing or sizing a loan
no longer posts wage tax or contributions.

★ The engine returns from its standalone month after services. Inside
a press this point would be too early. A transient flag covers settlement
after the opening builds, fund transfer and rollover. It delays the
engine's publication and the updates for individual cash movements
until the full close. The caller clears it even on an exception.

A treasury transfer that changes the overdraft between presses updates
the market, including when a receipt takes it back to zero. Sales and
repurchases publish their new book. Borrowing still checks the offered
terms against a fresh quote at booking, and the rollover starts from
the treasury after the fund's transfer. The second issue can see the
first. The manual policy dial refreshes the rate when the dial moves.
In review we split that comparison from the decision log's tolerance.
A log can omit a very small move which the market can price.

★ Keep the last published market on reload, including the opening
inflation figures if present. Older saves without a market retain the
load's bootstrap price. There is no new saved field or version change.

BorrowCheck and CalendarCheck passed on the laptop with the production
change, before the dial comparison was split. Stale reported zero firm
findings. The first compile attempt needed JAVA_HOME set for Maven.

## Finances

The hub now reads its doors and ladder before the standing orders.
The panel can read its alert bands before the heading. The cards and
controls still appear in the same places.

★ FPA1 and KBQ1 used to need an empty book whose rate only changed
when the heading asked for it. Keep the same treasury movements and
the bisection that finds the pin. Require the correct overdraft and
exact rate before drawing, require every band reading to agree, then
compare the raw bits of every saved market field afterwards. This
covers the new and kept pages, in the panel and wide, in both
directions. The unchanged draws must still make no nodes.

On 8f7f8f9e6 the laptop passed FinancesPanelCheck, HeldQuotesCheck,
ReadPathCheck, BorrowCheck and CalendarCheck. Stale had zero firm
findings. Review also found the panel's separate ordering workaround
and included it with the hub change.

## A quote through to the sale

Review of d05991ae8 found two ways a fresh preview and its booking
could disagree. Changing a payroll dial immediately changes what the
staffed payroll would yield. And a supported save from before MKT1
can have a price based on an earlier overdraft.

★ Publish at founding and on the live wage tax, wage offset, combined
income tax, contributions, EI and health premium writers. A policy
copy has no callback, and restoring the saved dials leaves publication
to the loader. BorrowCheck exercises each writer, including a change
of 5e-13, without changing the month's four collections. A copied
policy leaves even a deliberately different market intact.

★ A press on Issue takes a fresh quote at the published market.
Rebuilding its inputs from scratch just before booking could change
terms for a player who did nothing between reading and accepting.
Keep the comparison and refusal on a moved quote. Publish again with
the resulting cash and book. BorrowCheck makes the offered bill
differ from a recalculated one, books it and follows the proceeds and
face to the cent. SaveFileCheck proves the cash setter now changes
the overdraft, then recreates the older save by reinstating its
pre-move market. It still requires a different price without that
block, the exact standing and ten-year rates and overdraft with it,
and now the full saved array as well.

The laptop passed BorrowCheck, SaveFileCheck, ReadPathCheck and
CalendarCheck on 011ecdf4f. Merge 5f524d8df took HA1-CLOCK from
133b0425a. Its two lines in Game advance the world market's next
January between annual solves.
