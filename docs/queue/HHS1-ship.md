<!-- readiness: provisional -->
## changelog
### {next} — HHS1, a household's books in a side screen — 2026-12-13, ready, see docs/queue/HHS1-notes.md
People > Household money: a click on a household opens its books in a wide card docked beside the panel, from
the panel to the Needs column. The list stays where it was scrolled, with the open cell outlined. Another
household swaps the books; the same one again or the × closes them. Families, the retired, those outside the
families and a tier's head all open there.

A family's card is four figures, then the month as a flow or a statement, then three columns: this month, what
they have and owe, and where it goes. A student loan, and money abroad, the city's paper and business bonds,
each stand under their own head, under whichever column is shortest. The switch of the flow and the statement
stands on the title's line. The retired and those outside the families have the four figures and the columns:
their ledger keeps no statement of the month. A tier's head has the month alone: a tier keeps no ledger of its
own. Lines at nothing are named in one line, and a holding worth under a dollar here keeps its line and its face.
No line nets what was put by against what was drawn: the model keeps no such figure. "Worth, all debts off" is
the model's financialAssets() less the cards and the student loan, in Wide too. A month that leaves any kind
short says by how much, with the months of savings behind it: a family's and the retired's are their matrix
cell's, everyone else's against a full basket.

At 1536 x 958 an ordinary family's books are one frame on either half: savings, a card balance, a student
loan being repaid, shares, seven fee parts, a plan held to what they could pay for. So are a well-off family's,
with money abroad, paper and bonds besides. A ledger with every line at once (all eight fee parts too) scrolls
at 958. At 1536 x 864 the room is 598 px. That family's card scrolls there on either half (651 px on the
statement, the shorter), and the scroller stops above the console. A family with fewer lines in its flow draws
the flow shorter, from the room, and fits. The card follows the window's width and height while the clock stands.

The basket says its true sources, in Wide too:
- the full basket is the basket;
- "wanted" is the plan before money;
- "planned" is what they could pay for, named "Planned, capped" where that held it below the want;
- the baskets got at the sale are a line;
- the shops' figure is a head's share of the city's, and says so.

A month that cost more than came in says so in the flow, without naming what paid for it. Display only.
## cost
model: display getters alone, for the books (REV-HHS1 delta 2's 1): HouseholdAccounts' Statement.takeHome(),
wageTaxOf(), contributionsOf() and rowWageTaxRate(); HouseholdBalance's shareValue(), sharesValue(), stakeIn(),
abroadValue(), paperValue(), bondsValue() and studentMonthsToRun(); and HouseholdBooks, a new view model beside Household that
puts the getters together for the books' shares, months owed, gap, worth, shortfall and months of cover
(REV-HHS1 delta 3's 1, REV-HHS1-c 1). The month calls none
of them, and no line it runs changes: financialAssets() is byte-identical to main's. tools/cost.sh counts these
files as the model's all the same.
Suite: PanelPagesCheck 12b (new, 5.7 s laptop) replaces section 12's panel passes over the books, now the dock's
(6.65 s: four cells, the tier's click, the outside kinds; Wide still reads them all), about 0.9 s less. 12c (new,
REV-HHS1) draws the fullest ledger at two windows on both halves: 3.8 s on the box, 4.3 s on the laptop. 12d (new,
REV-HHS1 delta 2) draws an ordinary family at 958 and 864 on both halves, the window narrowed at 1400, a
well-off family at 958 on both halves, the retired's and the students' short months, and (REV-HHS1-c round 2) a
month the exchange rate moves and two months whose rows come and go: 8.7 s on the laptop,
added - the reviews asked for exactly these, and no other section draws them.
KeptCheck: section 114 adds the household's books (one PanelBench frame, one month). UX20's panel case moved there
with every comparison it made (cell and tier, 4 months each half, fresh draws, switch, camera): 18.1 s on the box.
That is about what it cost on KeptBench. UX20's panel case keeps one month of the list with the cell open and
outlined, against a page built new (REV-HHS1-c 5). ui/PageDock: a docked page may hand show() a redraw, run when
the window's width or height moves (REV-HHS1-c 4); the books are the only page that does.
## pending
## queued
## known-reds
