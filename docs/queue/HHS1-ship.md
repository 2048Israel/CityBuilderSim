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
## from the picture
Jerus's rule (12-13): the picture is the starting point; where the game says otherwise, the game's figures stand.
- "They owe" (cards plus student loan) is "Owed on cards", debt(), on the tile and in the column alike: no getter
  holds the sum; the loan has its line, and the worth takes both off.
- The flow is the game's HouseholdFlow (the fees by part), not a five-node flow. Where the month cost more than came
  in, its band says "Cost more than came in" and its centre "What the month cost": no getter says what paid it.
- "Spent at the shops" is "At the shops, by head": the city's shop spending shared by head, not the household's.
- "What they owe" is "What they have and owe": savings, shares, money abroad and bonds stand there too.
- "Savings, net" is not drawn: put in less drawn out is no model figure. The worth is "Worth, all debts off",
  HouseholdBooks.worth(): financialAssets() (savings, shares, money abroad, paper and bonds at their marks) less
  debt() and the student loan.
- "Card balance / behind" is two lines, "Hold a card balance" (the share of households holding one) and "Behind
  on payments": each share under its own name.
- "Interest rate" and "Interest this month" are one line, "Interest at R%", with its figure.
- A "Full basket" line is added (subsistence()); want() is "Wanted to spend", no longer "a full basket".
- A "Planned to spend" line is added (planned(), what of the want they could pay for). Where it held the plan below
  the want with no bill unpaid, the line's name says so, "Planned, capped": a label, not a sentence (WRD1). For the
  retired and those outside the families, the share of it is "Planned": their ledger keeps a plan, not a shopping bill.
- "Surprise bills" (emergencyBill()) moves from this month's column to the middle column, beside the savings and
  the cards: savings pay a surprise bill first, and the cards what the savings do not cover.
- The student loan, and money abroad, the city's paper and business bonds ("BONDS AND MONEY ABROAD"), each stand
  under their own head, under whichever column is shortest when the books open, and they stay there while the
  books are open: a month's rows coming and going never moves them. That keeps an ordinary family's books, and a
  well-off family's, in one frame.
- Money abroad is valued at the rate the worth marks it at, the month's closing rate, so the holdings add up to
  the worth's assets in a month the rate moves.
- The switch of the flow and the statement stands on the title's line, not on a row of its own.
- "Baskets got" is added (groceriesGot() of groceriesNeed()), and the shares' basis is named once, "Of take-home".
- Lines at nothing are named in one line across the card. A note stands in its column where it fits two of the
  column's lines, else across under the three.
- A card taller than its room scrolls, and the scroller stops above the console: at 1536 x 864 (598 px of room) an
  ordinary family's does, as the brief allows; at 958 only a ledger with every line at once does.
