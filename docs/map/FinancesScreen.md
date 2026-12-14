# FinancesScreen.java - 7,443 lines · 348 methods · 137 constants · interface

`ham/citybuildersim/ui/FinancesScreen.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The Finances tab: what the city owes and when it falls due, what its paper
> costs and who holds it, why its money costs what it does, every piece and
> what it would cost to retire, borrowing at home and abroad, the money
> itself, the businesses' bond market and the city's fund - a hub and six
> areas under five figures.
> 
> WHY, and why it looks like this (0.7.32). Split out of UserInterface on
> 2026-09-18 with its banners verbatim, it was a 560 px statement column:
> six rows on a landing, thirteen pages of lines and some seventy
> paragraphs, two settings repeated on three pages, and a ladder that
> called its "later" bin "year 13" and labelled its bars a year early.
> Jerus, on the screens not yet redone: "the others are still full of text
> and the design could be more intuitive and fun". Redrawn in Build's style
> (the project's spec-finances-0732.md): the hub is the debt's dashboard -
> the ladder by calendar year with NEXT DUE beside it (the 0.7.24 card,
> folded in), the rollover and the bank's rescue said once each, and the six
> areas as cards; every page leads with the one picture that answers its
> question; the paragraphs are behind an (i) and the old tables behind
> "details". The figures are the model's: the ladder, the next twelve
> months, the coupon and each kind's principal are DebtManager's (0.7.32),
> the rollover's cash Rollover.Plan's, the bond market's sums BondMarket's.
> One verdict each: TREASURY in NEEDS YOU's colour, OWED red only when the
> market has priced the city out, NEXT DUE by FALLS DUE's line, the service
> bands CityNeeds' constants. Local money is written in the city's one sign
> (UX8), and dollars "US$".
> 
> The shell sets the area and page back to the hub (financeArea,
> financePage; its resetSection()) before the rail and the header's money
> block open showFinanceMenu(), and Government's doors set them and call it
> too (GovernmentScreen.openFinances()); open() is every other door in.
> THE DEBT RESULT - what an issue booked, shown after it - came here from
> the build cards on 2026-09-18, because it is this tab's.

**Uses:** [Palette](Palette.md) (673), [Kept](Kept.md) (487), [DebtManager](DebtManager.md) (66), [Icons](Icons.md) (55), [Debt](Debt.md) (53), [Money](Money.md) (53), [CityCalendar](CityCalendar.md) (42), [CityNeeds](CityNeeds.md) (38), [Buyback](Buyback.md) (38), [Game](Game.md) (35), [Auction](Auction.md) (25), [PanelPieces](PanelPieces.md) (25), [Rollover](Rollover.md) (24), [BookDesk](BookDesk.md) (24), [FinanceFigures](FinanceFigures.md) (22), [ForeignAccounts](ForeignAccounts.md) (18), [Formats](Formats.md) (15), [OrderBook](OrderBook.md) (15), [FundScreen](FundScreen.md) (12), [CorporateBond](CorporateBond.md) (11), [LongTermBond](LongTermBond.md) (10), [Pieces](Pieces.md) (10), [CallTree](CallTree.md) (10), [SheetTable](SheetTable.md) (10), [MoneyDraft](MoneyDraft.md) (9), [InflationLinkedBond](InflationLinkedBond.md) (8), [HistoryScreen](HistoryScreen.md) (8), [CityBalance](CityBalance.md) (8), [FinanceSheets](FinanceSheets.md) (8), [BondMarket](BondMarket.md) (8)... and 33 more

**Used by (26):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildScreen](BuildScreen.md), [CapChips](CapChips.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ConsoleBench](ConsoleBench.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FirstHourBench](FirstHourBench.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [PagePictures](PagePictures.md), [Settings](Settings.md), [SingleEdgesBench](SingleEdgesBench.md), [SummaryScreen](SummaryScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 113 | FINANCES |
| 303 | · the floating-rate note and the inflation-linked bond on the screens (CD5, spec-city-debt.md 2.4, 2.5, 5.4 and 7) |
| 807 | · THE FIVE FIGURES (0.7.32; four until then) |
| 1006 | · THE ALERT BANDS (0.7.32): the hub's standing warnings, as one red line |
| 1081 | · the screen's own pieces |
| 1129 | · the city's paper in any of the eight moneys (CD8): the mark, the words and the figure of the money a piece is written in |
| 1372 | THE HUB (0.7.32; the city's balance sheet since UX22) |
| 1428 | · the city's balance sheet (UX22) |
| 1733 | · the debt service on its band (UX22) |
| 1870 | · when it falls due |
| 1919 | · the standing orders, as chips (UX22) |
| 2139 | · next due |
| 2236 | · the two settings |
| 2238 | · ROLLING WHAT FALLS DUE (0.7.13) |
| 2443 | · WHEN THE BANK FAILS (0.7.14) |
| 2542 | · the four doors (UX22; the six areas until then) |
| 2586 | THE POSITION (0.7.32; one page of cards since UX22) |
| 2824 | DEBT SERVICE (0.7.32) |
| 2989 | HOME AND ABROAD (0.7.32) |
| 3115 | YOUR RATE, TAKEN APART (0.7.32; the curve first since CD6, 2026-10-23) |
| 3708 | THE BOOK (0.7.32; a desk since CD6, 2026-10-23) |
| 3780 | · the books (CD3) |
| 4069 | · every line a card (UX22, mockup 4) |
| 4317 | · a line's page (CD6, board 2) |
| 4446 | A LINE'S TICKET, DOCKED (UX22, mockup 4 of study UX19C) |
| 4977 | · the desk's pictures (CD6) |
| 5394 | CLOSE IT NOW (CD4, 2026-10-23) |
| 6159 | BORROW'S WORDS AND ITS AUCTION (0.7.32; the page BorrowScreen's since |
| 6287 | · the highest yield (CD2) |
| 6298 | · the ask, typed (0.7.40) |
| 6419 | · the auction, shown (CD2) |
| 6901 | THE BOND MARKET (0.7.12; redrawn 0.7.32; the Bank's third place since UX22) |
| 7334 | THE CITY'S FUND (0.7.14; redrawn 0.7.32; its own class since 0.7.39) |
| 7348 | THE DEBT RESULT |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 145 | `FinancesScreen.FINANCE_HOME` | `"Overview"` | The page an area opens on when none is named: the first of any area's pages that is called this. |
| 155 | `FinancesScreen.AREAS` | `{ "The position", "The book", "Borrow", "The city's fund" }` | The four areas, in the hub's order (UX22: Money and The bond market left for the Bank, six until then). |
| 158 | `FinancesScreen.POSITION_PAGES` | `{ FINANCE_HOME }` | The position is one page of cards since UX22 (mockup 3 of study UX19C; four tabs until then, "The ladder" the hub's hero since 0.7.32): its jump chips take the place of the tabs. |
| 160 | `FinancesScreen.POSITION_ICONS` | `{ Icons.OVERVIEW }` | ...and its icon (a page of one has no tab to wear it). |
| 162 | `FinancesScreen.SERVICE_CARD` | `"#service", HOLDERS_CARD = "#holders", RATE_CARD = "#rate"` | The position's cards, by the key a door scrolls to (the hub's LADDER and RESCUE are the same kind): the debt service, who holds the paper, and the rate. |
| 164 | `FinancesScreen.JUMP_CHIPS` | `{ "Debt service", "Who holds it", "Your rate" }` | The jump chips under the position's head (UX22), each with its icon and the card it scrolls to. |
| 165 | `FinancesScreen.JUMP_ICONS` | `{ Icons.CALENDAR, Icons.PIE, Icons.PERCENT }` |  |
| 166 | `FinancesScreen.JUMP_CARDS` | `{ SERVICE_CARD, HOLDERS_CARD, RATE_CARD }` |  |
| 168 | `FinancesScreen.OVER_THE_YEARS` | `"Over the years"` | The chip at the chips' right, which opens the debt and the rate over the years in City History. |
| 170 | `FinancesScreen.POSITION_DOCK` | `"finances-position"` | The key of the cards the position docks beside the panel (PageDock.show). |
| 172 | `FinancesScreen.CARD` | `"finances.card"` | The key in a position card's properties that says which card it is (SERVICE_CARD, HOLDERS_CARD, RATE_CARD), for the bench to find it. |
| 194 | `FinancesScreen.BOOK_PAGES` | `{ "Every piece" }` | The book is one page since 0.7.32, a desk of lines since CD6, and a card a line since UX22. |
| 196 | `FinancesScreen.CLOSE_PAGE` | `"Close it now"` | The name Close it now had as a page under The book (CD4): since UX22 it is the book with that line's ticket open, and a door that names it lands there (drawPage()). |
| 198 | `FinancesScreen.BORROW_PAGES` | `{ "At home", "Abroad" }` | Borrow's two pages, one screen's switch since UX15: the city's own paper at home, and the world's money abroad. |
| 200 | `FinancesScreen.BORROW_ICONS` | `{ Icons.HOMES, Icons.TRADE }` | ...and their icons. |
| 202 | `FinancesScreen.FUND_PAGES` | `FundScreen.PAGES` | The city's fund as a brokerage (0.7.39), one page since UX22: FundScreen's (its four old names land on it, scrolled to the part: FundScreen.asked()). |
| 204 | `FinancesScreen.FUND_ICONS` | `FundScreen.ICONS` | ...and their icons on the chips. |
| 265 | `FinancesScreen.INSTRUMENTS` | `{ new Instrument("Note", "Bills", "BILL", ShortTermTBill.TERMS, "months", "So...` | The five kinds of paper the city sells, in the board's tile order: bills, bonds, the amortizing bond (CD2), then the floating-rate note and the inflation-linked bond (CD5, spec-city-debt.md 2.4 and 2.5). |
| 336 | `FinancesScreen.KIND_NAMES` | `{ "Bills", "Amortizing bonds", "Bonds" }` | The ladder's three kinds, in DebtManager.LADDER_KINDS' order, as the key and a tooltip say them. |
| 400 | `FinancesScreen.FaceDraft.NONE` | `new FaceDraft("", 0)` |  |
| 430 | `FinancesScreen.LADDER` | `"#ladder", RESCUE = "#rescue"` | The hub's scroll targets: the ladder card and the rescue card. |
| 433 | `FinancesScreen.FRAME_CHROME` | `232` | How much of the stage the fixed frame takes above the page's scroller - the head, the five figures with THE RATE's change, the pages, and their gaps - until the frame is laid out and its own height is read (0.7.32; Go... |
| 436 | `FinancesScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - GovernmentScreen's, for the same... |
| 716 | `FinancesScreen.BOUND_TO_FRAME` | `"finances.frame", BOUND_TO_SCROLLER = "finances.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 738 | `FinancesScreen.HEAD_INFO` | `"What the city owes, when it falls due, and what it does when it does." + "Fi...` | The tab's (i): what the hub is, in a breath. |
| 744 | `FinancesScreen.AREA_INFO` | `{ "What the city holds, what it owes, and why the rate is the rate: the balan...` | Each area's (i), in AREAS' order: the landing's blurbs until 0.7.32 (the spec's T2), with what the card shows. |
| 767 | `FinancesScreen.BUY_BACK_INFO` | `"Closing a line buys it back from its holders at what they ask for it, paid f...` | Buy back's (i), on its door: what the cash pays and where the close is asked. |
| 775 | `FinancesScreen.DOORS` | `List.of(new Door("Borrow at home", "Borrow", "At home", Icons.HOMES, Palette....` | The hub's four doors, what you can do (UX22, mockups 9 and 10): UX15's two Borrow doors as they stand, Buy back (it opens The book, where a line is closed) and the fund. |
| 1058 | `FinancesScreen.RESOLVE_INFO` | `"Resolving it costs the hole and the capital to reopen it.Its owners lose " +...` | What resolving a failed bank does (the spec's T41). |
| 1431 | `FinancesScreen.OWES_BY` | `{ "By line", "By holder" }` | The two ways the owes column is cut, as the switch has them. |
| 1434 | `FinancesScreen.BALANCE_HEIGHT` | `236` | How tall the two stacks of the hub's balance sheet stand, in px: what the city owns and what it owes are cut on this one height (mockup 9). |
| 1437 | `FinancesScreen.SLIVER` | `14` | A block of the balance sheet under this many px is a sliver: a thin bar, its words above it or in its tooltip. |
| 1440 | `FinancesScreen.SLIVER_BAR` | `4` | How thick the thinnest bar is drawn, in px: a block of almost nothing is still a bar. |
| 1443 | `FinancesScreen.SLIVER_WORDS` | `3` | How many slivers of one stack carry their words above them (the rest keep them in a tooltip): a book of forty thin lines would stand taller than the card is drawn. |
| 1446 | `FinancesScreen.SERVICE_TOP` | `.5` | How far the hub's service band runs, as a share of the take: its constrained line is its half, as the Debt service page's gauge draws it. |
| 1449 | `FinancesScreen.BLOCK` | `"finances.block", SHOWN = "finances.shown"` | The keys in a balance-sheet block's properties for what it is ("treasury", "fund", "net", "line:3", "holder:BANK") and for the figure it says, for a bench to find them by. |
| 1452 | `FinancesScreen.BAND` | `"finances.band", BAND_LINE = "finances.band.line", BAND_MARK = "finances.band...` | The keys in a service band's properties that mark it, each of its two lines (the share of the take it stands at) and each of its marks (the share it marks). |
| 1455 | `FinancesScreen.STANDING` | `"finances.standing"` | The key in a standing order's chip properties for which one it is, for a bench to find it by. |
| 1458 | `FinancesScreen.STANDING_ROLLOVER` | `"rollover", STANDING_CAP = "cap", STANDING_RESCUE = "rescue"` | The three standing orders: the rollover, the highest yield it may pay, and what is done when the bank fails. |
| 1461 | `FinancesScreen.HUB_DOCK` | `"finances-hub"` | The page's key in the dock, which the check reads. |
| 1464 | `FinancesScreen.HUB_BALANCE_INFO` | `"What the city owns against what it owes, on one scale: its treasury and its ...` | The balance sheet's (i): what owns and owes are, and what the blocks open. |
| 1790 | `FinancesScreen.ServiceBand.TRACK` | `10, UP = 16, DOWN = 16, STICK = 3, MARK = 4` |  |
| 1873 | `FinancesScreen.LADDER_INFO` | `"Every payment the city's paper still asks, coupons and principal together, "...` | The ladder's (i): the spec's T12, and why a column is a calendar year. |
| 1883 | `FinancesScreen.NOTHING_DUE` | `"The city owes nothing, so nothing falls due.The Borrow page is where that " ...` | The ladder with nothing on it (the spec's T11). |
| 1887 | `FinancesScreen.WALL_WORDS` | `"more than half a year of revenue - a city meets a wall like that by " + "ref...` | A wall on the ladder (the spec's T13), in the heaviest year's tooltip. |
| 1892 | `FinancesScreen.LATER_BREAK` | `2` | How many times the tallest year "later" may be before it is drawn broken (0.7.34): past it, on one scale, the twelve would be slivers. |
| 1895 | `FinancesScreen.LATER_CAP` | `1.2` | ...and how tall a broken "later" stands, in tallest years: a little above the tallest, so it still reads as the most. |
| 2007 | `FinancesScreen.LADDER_NARROW` | `150` | How high the ladder stands in the panel (UX11). |
| 2256 | `FinancesScreen.ROLLOVER_CHIPS` | `{ "By hand", Rollover.LIKE_FOR_LIKE.substring(0, 1).toUpperCase(java.util.Loc...` | The rollover's three settings as chips, in Rollover.Mode's order. |
| 2260 | `FinancesScreen.ROLLOVER_LINES` | `{ "Nothing automatic: what falls due is paid from the cash, and what it can't...` | Each setting's one line (the spec's T35). |
| 2268 | `FinancesScreen.ROLLOVER_TIPS` | `{ "Nothing automatic: what falls due is paid out of the treasury's cash, and ...` | ...and each in full, on its chip (the old block's sentences). |
| 2279 | `FinancesScreen.ROLLOVER_INFO` | `"By hand, nothing is automatic: what falls due is paid out of the treasury's ...` | The rollover's (i): the three settings, the central bank's own roll (T36) and the new paper's size (T39). |
| 2299 | `FinancesScreen.ROLLOVER_CAP_TITLE` | `"THE HIGHEST YIELD IT WILL TAKE"` | The rollover's cap block: its caption, and its (i), which says what the cap is and what a short sale does (D28, D29). |
| 2300 | `FinancesScreen.ROLLOVER_CAP_INFO` | `"The most the rollover will pay to sell what it refinances: fair plus a " + "...` |  |
| 2452 | `FinancesScreen.RESCUE_CHIPS` | `{ "Automatic", "Wait for my button" }` | The rescue's two settings as chips, in TreasuryFund.RescueMode's order. |
| 2455 | `FinancesScreen.RESCUE_LINES` | `{ "The month it fails, the city resolves it and it reopens.", "It stays froze...` | Each setting's one line (the spec's T40). |
| 2461 | `FinancesScreen.RESCUE_INFO` | `"Automatic: the month the bank fails, the city resolves it - its owners lose ...` | The rescue's (i): both settings in full (the old block's T40). |
| 2584 | `FinancesScreen.DOOR` | `"finances.door"` | The key in a hub door's properties for its name, for a bench to find it by. |
| 2670 | `FinancesScreen.BALANCE_INFO` | `"A negative net position is not by itself a problem - a city that borrows to ...` | THE BALANCE's (i): the spec's T7. |
| 2679 | `FinancesScreen.PAPER_VALUES_INFO` | `"The same paper three ways.Its face is what falls due.What the books " + "car...` | The line under THE BALANCE's bars: three readings of the same paper. |
| 2742 | `FinancesScreen.ECONOMY_NAME_NARROW` | `112` | How wide a name of AGAINST THE ECONOMY's rows is in the panel: "A year of revenue" in one line, a longer one in two. |
| 2848 | `FinancesScreen.SERVICE_WORDS` | `{ "comfortable", "felt", "constrained" }` | The band words, by CityNeeds.serviceLevel(). |
| 2851 | `FinancesScreen.DEBT_SERVICE_TITLE` | `"DEBT SERVICE", DEBT_SERVICE_ABOUT = "what the paper asks, against the take"` | The debt service card's title and what it is about (mockup 3), the same with a take and with none. |
| 2854 | `FinancesScreen.SERVICE_INFO` | `"What the city pays its lenders against what it collects, because a lender is...` | The gauge's (i): the spec's T15 and T17, on two marks. |
| 2912 | `FinancesScreen.LAST_MONTH_INFO` | `"Only the interest is an expense; the principal is a balance-sheet movement."...` | LAST MONTH's (i): the spec's T14. |
| 2920 | `FinancesScreen.UPLIFT_INFO` | `"A linked bond's principal follows the price index, and the books catch up wi...` | The inflation uplift line's (i) on LAST MONTH (CD5, spec-city-debt.md 5.4). |
| 2968 | `FinancesScreen.FOREIGN_INFO` | `"Foreign paper is repaid in somebody else's money, and the only way the city ...` | FOREIGN's (i): the spec's T16. |
| 2999 | `FinancesScreen.HOLDERS_INFO` | `"Domestic paper is bought at home, so its coupon is income at home and none o...` | WHO HOLDS IT's (i): the spec's T19 and T29. |
| 3059 | `FinancesScreen.DOLLAR_INFO` | `"Owed in dollars, which do not move; worth in the city's money whatever the "...` | THE DOLLAR DEBT's (i): the spec's T20, both ways. |
| 3091 | `FinancesScreen.BEHIND_INFO` | `"Reserves are the city's dollars.Import cover is how many months of imports "...` | WHAT IS BEHIND IT's (i): the spec's T21 and T22, as the model reads cover (ForeignAccounts.COMFORTABLE_COVER). |
| 3307 | `FinancesScreen.CURVE_INFO` | `"Each point is what the city pays to borrow for that term: the zero rate.The ...` | THE CITY'S CURVE's (i): the spec's T24, and what each line on the chart is (CD6, board 5). |
| 3427 | `FinancesScreen.CurveChart.LEFT` | `46, RIGHT = 14, TOP = 18, FOOT = 26` |  |
| 3515 | `FinancesScreen.EXPECT_INFO` | `"The dial the market expects, month by month, is the path the whole curve is ...` | WHAT THE MARKET EXPECTS THE DIAL TO DO's (i): the path the curve is built on (CD6, board 5, note A). |
| 3525 | `FinancesScreen.LEAN` | `.0005` | The gap under which two rates are the same to the eye in the page's sentences: a twentieth of a point. |
| 3575 | `FinancesScreen.PARTS_INFO` | `"The ten-year zero rate is the sum of its parts, to rounding: the dial the ma...` | THE 10-YEAR RATE's (i): what the bar is made of. |
| 3620 | `FinancesScreen.REAL_INFO` | `"A linked bond pays a real coupon on a principal that grows with the price in...` | REAL RATES's (i): what the two lines are and what the dots are. |
| 3776 | `FinancesScreen.NOTE_INFO` | `"No coupon.The lender's return was the discount, taken out of the proceeds at...` | A bill's (i): the spec's T28. |
| 3783 | `FinancesScreen.CARRIED_INFO` | `"What the books hold the piece at, and the rate they charge it at.It starts "...` | The "carried · effective" line on a line's page: its (i). |
| 3790 | `FinancesScreen.LINKED_BOOKS_INFO` | `"What the books hold the piece at, and the rate they charge it at.The books "...` | The same line on an inflation-linked bond's card (CD6): its rate is a real rate. |
| 3797 | `FinancesScreen.PREMIUM_INFO` | `"Buying a piece back pays its holders what it is worth today.Under its face, ...` | A price against face, in words (the spec's T33, D16). |
| 3804 | `FinancesScreen.CALLABLE_INFO` | `"The city sold this line with the right to call it: from its first call date ...` | A callable line's (i) on its card (CD4, spec-city-debt.md 2.6 and 6.4). |
| 3809 | `FinancesScreen.FLOATING_INFO` | `"The coupon is the policy rate plus the margin the sale fixed, a twelfth of i...` | A floating-rate note's coupon line's (i) on its card (CD5, spec-city-debt.md 2.4). |
| 3816 | `FinancesScreen.INDEXED_INFO` | `"The real coupon is paid every month on the principal as the price index has ...` | An inflation-linked bond's coupon line's (i) on its card (CD5, spec-city-debt.md 2.5). |
| 3823 | `FinancesScreen.WORTH_CALLING_INFO` | `"The present value the call would save: what this line's remaining payments "...` | "Worth calling"'s (i) (D24). |
| 3829 | `FinancesScreen.DESK_CURVE_INFO` | `"Today's zero curve is the line: what the city pays to borrow for each term.E...` | THE CURVE card's (i) (CD6, board 1): what the dots are and what is left off. |
| 3964 | `FinancesScreen.BOOK_KIND_NAMES` | `{ "bills", "amortizing bonds", "bonds", "floating-rate notes", "inflation-lin...` | The kinds of paper as the desk names them, in DebtManager.BOOK_KINDS' order. |
| 4072 | `FinancesScreen.LINE_CARD` | `"finances.line", LINE_SHOWN = "finances.lineShown"` | The keys in a line card's properties for the line it is (a Debt) and the close figure it says, for a bench to find them by. |
| 4075 | `FinancesScreen.BOOK_DOCK` | `"finances-book"` | The page's key in the dock, which the check reads: the book's one ticket. |
| 4233 | `FinancesScreen.ACROSS_TABLE` | `"finances.table", TABLE_ACROSS = "finances.across"` | The keys a scroller keeps the table it holds under, and a table the scroller that holds it (acrossWhenNarrow()). |
| 4347 | `FinancesScreen.LINE_PRICE_INFO` | `"The price is the market's: what the line's remaining payments are worth on "...` | THE PRICE card's (i): board 2, note A. |
| 4363 | `FinancesScreen.LINE_BOOKS_INFO` | `"The books in full: what the line is carried at when the month opens, the " +...` | THE NEXT SIX MONTHS' (i): board 2, note C. |
| 4370 | `FinancesScreen.LINE_SALES_INFO` | `"Each sale into the line: when, how much face, what it raised, the price it "...` | ITS SALES, AND ITS RISK's (i). |
| 4376 | `FinancesScreen.LINE_PAGE` | `"A line"` | The name a line's page had under The book (CD6): since UX22 it is no page, and a door that names it opens the book with that line's ticket open (drawPage()). |
| 4463 | `FinancesScreen.TICKET` | `"finances.ticket"` | The keys in a ticket part's properties for what it is ("card", "fair", "asks", "cash", "pays", "buy", "close", "fig:face"...), for a bench to find it by. |
| 4466 | `FinancesScreen.CASH_PAYS` | `"what the cash pays"` | What the ticket's new chip is called (mockup 4): the face its cash pays, with the share of the whole close it covers (Game.bookCashCovers()) after it. |
| 5113 | `FinancesScreen.DeskCurve.H` | `232, LEFT = 46, RIGHT = 14, TOP = 12, FOOT = 26` |  |
| 5215 | `FinancesScreen.DeskBars.H` | `158, LEFT = 84, RIGHT = 76, TOP = 26, ROW = 42, BAR = 26` |  |
| 5216 | `FinancesScreen.DeskBars.ROWS` | `{ "at face", "carried", "worth today" }` |  |
| 5274 | `FinancesScreen.PathChart.H` | `212, LEFT = 40, RIGHT = 16, TOP = 14, FOOT = 26` |  |
| 5454 | `FinancesScreen.CLOSE_BOOKS_INFO` | `"The auction pays each holder its own ask, so what the books would show is th...` | WHAT THIS BUYBACK WOULD BOOK's (i): BB1, CD6-C ★1. |
| 5460 | `FinancesScreen.CLOSE_INFO` | `"Closing a piece early is a reverse auction, not one price.Name the face you ...` | THE TICKET's (i): the spec's 6.2. |
| 5469 | `FinancesScreen.OFFERS_INFO` | `"Each bar is one slice a holder offers: its length is the slice's face, the n...` | THE OFFERS' (i). |
| 5475 | `FinancesScreen.COMPARE_INFO` | `"One buyback, read three ways.Against carrying value is the figure the books ...` | THE THREE COMPARISONS' (i): the spec's 6.3. |
| 5483 | `FinancesScreen.CALL_INFO` | `"From its first call date the city can pay every holder 100 for each 100 of f...` | THE CALL's (i): the spec's 6.4 and D22 to D24. |
| 5607 | `FinancesScreen.CLOSE_SHOWN` | `"finances.closeShown"` | The key a Close it now box keeps the text the page was last drawn on under, for its focus listener (closeBox()). |
| 5984 | `FinancesScreen.BuybackLadder.LEFT` | `74, FACE_ROOM = 76, MARKS = 134, TOP = 26, FOOT = 10, FIRST_W = 720, LEAST_W ...` | The margins, in pixels: the prices at the left; at the right the room for a slice's face (FACE_ROOM) and for the marks' names (MARKS). |
| 5998 | `FinancesScreen.BuybackLadder.PIXEL_QUANTUM` | `.25` | The finest a length is drawn at, in pixels: a bar a fraction of a quarter pixel different is the same bar. |
| 6177 | `FinancesScreen.TERMS_INFO` | `"Each column is today's fair yield for this paper at that term: what the curv...` | The terms' (i): the spec's T55, on the auction's fair yield (CD2). |
| 6187 | `FinancesScreen.CAP_INFO` | `"The most the city will pay to sell this: fair plus a point, a yield you name...` | THE HIGHEST YIELD's (i): the spec's 4.1 and 4.3 in two sentences. |
| 6195 | `FinancesScreen.LOTS_INFO` | `"Each kind's lot follows this month's price level, rounded down to 1, 2 or 5 ...` | The ask's (i): the spec's T56. |
| 6201 | `FinancesScreen.NO_ASK` | `"Ask for something and the quote appears here - at home the auction itself, r...` | The quote's empty state: the spec's T57. |
| 6206 | `FinancesScreen.PROCEEDS_INFO` | `"A bill's ask is the cash it should raise.Its face rounds up to lots large " ...` | What the ask is: the spec's T58 (a bill's ask is the cash; a bond's is the face). |
| 6211 | `FinancesScreen.BUYERS_INFO` | `"Each bidder bids by the rule it follows elsewhere in the game.The households...` | Who bids: the spec's T61 and 4.2 (CD2). |
| 6221 | `FinancesScreen.DOLLARS_INFO` | `"Spending it leaves a dollar debt with nothing behind it, and the next " + "d...` | Where the dollars go: the spec's T62. |
| 6278 | `FinancesScreen.CALLABLE_SALE_INFO` | `"A bond of ten years or more can be sold callable: from its first call date "...` | The CALLABLE switch's (i) (CD4, spec-city-debt.md 2.6 and D22 to D24). |
| 6422 | `FinancesScreen.STOP_INFO` | `"The one yield at which the bids first cover the issue - never under fair, ne...` | STOPS AT's (i): the stop and the tail (the spec's 4.3). |
| 6427 | `FinancesScreen.COVER_INFO` | `"What was bid up to your highest yield, each bidder counted at most the issue...` | BIDS' (i): the cover. |
| 6602 | `FinancesScreen.AuctionChart.WHO_COLOURS` | `{ Palette.PEOPLE, Palette.BUSINESS, Palette.ORE, Palette.MONEY }` | The bidders' colours in Auction.Fill's order, as the holders' bar has them. |
| 6604 | `FinancesScreen.AuctionChart.WHO` | `{ "households", "the firms", "the world", "the bank" }` | ...and their names, in the same order. |
| 6606 | `FinancesScreen.AuctionChart.H` | `240, LEFT = 62, RIGHT = 16, TOP = 16, FOOT = 26, FIRST_W = 720, LEAST_W = 420` | Its height and its margins, in pixels; the width it is first drawn at, and the least it is drawn at. |
| 6608 | `FinancesScreen.AuctionChart.SAMPLES` | `60` | How many yields the bids are read at across the axis. |
| 6610 | `FinancesScreen.AuctionChart.PATH_GRID` | `256` | How many positions a pixel is divided into for a shape's path: 256, the horizontal subpixel positions Marlin, JavaFX's shape rasterizer, places an edge at (prism.marlin.subPixel_log2_X, 8). |
| 6612 | `FinancesScreen.AuctionChart.FACE_AT_TOP` | `1.4` | The share of the face the chart's top stands at: the plot runs from nothing to this many faces. |
| 6844 | `FinancesScreen.DEFAULT_INFO` | `"Walking away from every dollar the city owes abroad.The gain is immediate an...` | The default page's (i). |
| 6897 | `FinancesScreen.M2_INFO` | `"M2 is the bank's deposits - the households', the businesses' and the world's...` | M2's (i): the spec's T69. |
| 6927 | `FinancesScreen.NO_BONDS` | `"None outstanding.A business sells a bond when the book would take it for no ...` | No bond outstanding: the spec's T70. |
| 6932 | `FinancesScreen.PRICES_INFO` | `"The price is per 100 of face, at the last trade on its book; * where it has ...` | The prices' (i): the spec's T71. |
| 6937 | `FinancesScreen.BOOKS_INFO` | `"Everybody posts buy and sell orders at prices, and an order fills only when ...` | The order books' (i): the spec's T74. |
| 6945 | `FinancesScreen.BOND_HOLDERS` | `{ "households", "the bank", "companies", "the world", "the city's fund" }` | The bonds' holders, in a bar's order: the households, the bank, the companies, the world, the city's fund. |
| 6947 | `FinancesScreen.BOND_HOLDER_COLOURS` | `{ Palette.PEOPLE, Palette.MONEY, Palette.BUSINESS, Palette.ORE, Palette.MONEY...` | ...and their colours on it. |
| 6968 | `FinancesScreen.BOND_DOCK` | `"bank-bonds"` | The key the docked book of a bond is shown under (UX22): the Bank's third place, whose page is this one. |
| 7075 | `FinancesScreen.EVERY_BOND` | `"bonds:each"` | The key under which every bond is a row of its own, by when it falls due. |
| 7078 | `FinancesScreen.ISSUES_BY` | `{ "By business", "By due date" }` | How the issues are laid, as the switch has them. |
| 7122 | `FinancesScreen.ISSUERS_NAMED` | `6` | How many of the market's businesses the panel names. |
| 7211 | `FinancesScreen.DEPTH_INFO` | `"What rests on the book after the month's step: a bid under every ask, since ...` | A bond's book's (i): the spec's T75, T77 and T78. |
| 7217 | `FinancesScreen.PICKS` | `10, PICKS_NARROW = 6` | How many bonds the picker lists before a word is typed, and how many the panel lists of those a word finds. |
| 7240 | `FinancesScreen.DEPTH_DOCKED` | `Math.floor((PageDock.WIDTH - 2 * 14 - 70 - 2 * 6) / 2)` | The room for a depth row's bars on each side of its price (px) in the dock: the card's width less its two paddings (14), the price (70) and the two gaps (6). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 61 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 74 | `final FundScreen fundScreen` | The city's fund's pages and a security's (0.7.39): the area is drawn by its own class. |
| 77 | `final FinancesPanel panel` | The frame round these pages in the panel (UX11): their figures and tabs, the column they are drawn in, the hub's doors. |
| 83 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). |
| 143 | `String financeArea` | Which area is open; null is the hub. |
| 146 | `String financePage` |  |
| 149 | `boolean owesByHolder` | Which way the hub's OWES column is cut (UX22): false by line, true by holder. |
| 152 | `String standing` | The standing order whose choices stand open on the hub (UX22): STANDING_ROLLOVER, STANDING_CAP or STANDING_RESCUE, or null for none; pressing its chip again closes it. |
| 350 | `String borrowType` | what the borrow screen is currently asking for: the page and the ticket over the map read and set the same fields (BorrowScreen.ask()) |
| 351 | `int borrowTerm` |  |
| 352 | `ham.citybuildersim.MoneyDraft borrowAsk` |  |
| 353 | `boolean borrowHold` |  |
| 355 | `boolean borrowAbroad` | Whether it is asked abroad (UX15): the page's, "Abroad" or "At home", and the ticket's own switch. |
| 357 | `boolean borrowMore` | Whether the page's rarer settings (More) stand open. |
| 363 | `String borrowMoney` | The money the paper abroad is asked in (CD8, Jerus 2026-10-23): the code of one of WorldMoneys.EIGHT, the US$ by default; kept through the clock's redraw like borrowAsk, and read as the US$ again on the page when the ... |
| 370 | `boolean borrowCallable` | Whether the bond is asked callable (CD4, spec-city-debt.md 2.6): off by default, kept through the clock's redraw like borrowAsk, and in force only where it can be - a home bond of ten years or more (Borrowing.callable... |
| 376 | `Auction.Cap borrowCap` | The highest yield the sale will take (CD2, spec-city-debt.md 4.1): fair plus a point by default, a yield the player names, or Fill it. |
| 378 | `private final CapChips borrowChips` | The Borrow page's cap chips and their yield box (CapChips), and the rollover card's own: each keeps its typing through a month's redraw. |
| 379 | `private final CapChips rolloverChips` |  |
| 381 | `final BorrowScreen borrowScreen` | The borrow screen (UX15): the page Borrow opens on and the pieces the ticket over the map is drawn from. |
| 383 | `String askTyped` | What is typed in the ask's box and not yet set (0.7.40), kept through a month's redraw; null while the box is empty. |
| 385 | `double askTypedOver` | ...the ask it was typed over: a step, a preset or an issue that moves the ask drops it. |
| 387 | `String askRefused` | What the last entry that could not be read says, under the box until the ask is next set; null for none. |
| 389 | `javafx.scene.control.TextField askField` | The ask's box, and whether it had the focus when the page was last redrawn - a month landing rebuilds it under the typing (FundScreen's search box). |
| 390 | `private boolean askTyping` |  |
| 393 | `Debt closing` | The piece the Close it now page is on (CD4), by identity: the page is open while it is on the books. |
| 395 | `FaceDraft closeFace` | What is typed in the Close it now page's two boxes and not yet drawn on (CD4), kept through a month's redraw: the face to buy back, and the most to pay per 100. |
| 396 | `String closeMaxText` |  |
| 403 | `javafx.scene.control.TextField closeFaceField, closeMaxField` | The two boxes, and which had the focus when the page was last redrawn (0 neither, 1 the face, 2 the most to pay) - a month landing rebuilds them under the typing. |
| 404 | `private int closeTyping` |  |
| 411 | `final java.util.Set<String> open` | What is standing open - a "details" fold, by key. |
| 414 | `private Object scrollTarget` | Where the page is to be scrolled to once it is drawn: LADDER or RESCUE on the hub, a piece of paper or a calendar year on The book; null for the top. |
| 417 | `int bookYear` | The calendar year whose lines the panel's book lists (0: the nearest to fall due), and whether it lists every line from it on. |
| 418 | `boolean bookOn` |  |
| 421 | `private boolean wasNarrow` | Whether the page's last draw was the panel's: one laid wide after it scrolls its table to the year the panel listed. |
| 424 | `private final java.util.Map<Object, Node> targets` | The nodes a door on this tab can scroll to, by the same keys, as the page draws them. |
| 427 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 1014 | `static Runnable bandsRead` | Bench observation of the moment a draw reads its alert bands, null during ordinary play (KBQ1's receipt). |
| 1791 | `private final Region[] zones` |  |
| 1792 | `private final Region[] lines` |  |
| 1793 | `private final Region month` |  |
| 1794 | `private final Label[] up` |  |
| 1795 | `private final Label[] down` |  |
| 1796 | `private double monthShare, yearShare` |  |
| 3429 | `private int[] axis` |  |
| 3430 | `private List<Series> series` |  |
| 3431 | `private List<Dot> dots` |  |
| 3432 | `private final double height` |  |
| 4379 | `Debt lineOpen` | The line whose ticket is open on the book (UX22: a line's page and Close it now are one ticket), by identity; null while none is. |
| 4382 | `boolean closeFromLine` | Whether Close it now was opened from a line's page, so its back door returned there (CD6). |
| 4984 | `private final double first` |  |
| 4985 | `private double drawnAt` |  |
| 4987 | `private Object[] told` | The figures it was last told (Kept, KP5): a picture on a kept page is told each month's by set(), and draws again only where they moved. |
| 5115 | `private int[] tenors` |  |
| 5116 | `private double[] zero` |  |
| 5117 | `private List<Dot> dots` |  |
| 5218 | `private double[][] byKind` |  |
| 5219 | `private double worth` |  |
| 5220 | `private java.util.function.DoubleFunction<String> money` |  |
| 5276 | `private double[] price` |  |
| 5277 | `private int firstMonth` |  |
| 5986 | `private Buyback.Result q` |  |
| 5987 | `private double maxPer100` |  |
| 5988 | `private java.util.function.DoubleFunction<String> money` |  |
| 5990 | `private double row` | A row's pitch, and the width it is drawn at now (0 before the first). |
| 5991 | `private double drawnAt` |  |
| 5993 | `private boolean told` | Whether it has been told a quote (Kept, KP5). |
| 5995 | `private Reading drawn` | What the picture on show was drawn from: only a quote that reads differently draws it again (FB2, KL1). |
| 6614 | `private Auction.Result r` |  |
| 6615 | `private Auction.Bidders bidders` |  |
| 6616 | `private java.util.function.DoubleFunction<String> money` |  |
| 6617 | `private Reading picture` |  |
| 6618 | `private double pictureWidth` |  |
| 6619 | `private final Tooltip stopTip` |  |
| 7072 | `String bondAsked` | The words the bond market's boxes were asked for: a bond by its issuer, its number, its year (UX11). |
| 7208 | `int bookBondId` | The bond picked, whose book is docked, by its number; -1 with none (UX22: the page no longer opens on the largest). |
| 7346 | `ham.citybuildersim.MoneyDraft fundAsk` | What the player's hand is asking to pay into the fund or draw out of it, on Rules & cash (FundScreen.moveCard()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 7386 | **type** `final class FinancesScreen` | The Finances tab: what the city owes and when it falls due, what its paper costs and who holds it, why its money costs what it does, every piece and what it would cost to retire, borrowing at home and abroad, the mone... |
| 63 | 9 | `FinancesScreen(UserInterface ui)` |  |
| 80 | 1 | `boolean narrow()` | Whether the page is drawn in the panel rather than on the wide sheet (UX11): the frame's to say, asked at each draw. |
| 86 | 3 | `void forget()` | Every node is made new at the next draw - the pictures on the pages with them: another city opened (UserInterface.anotherCity()). |
| 91 | 21 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing is asked, typed or being closed, no line or book of the last city's is open, and the fund's page is its own. |

### FINANCES (lines 113-302)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 9 | `static String positionCard(String page)` | The card an old page of the position named (UX22): "Debt service", "Home & abroad" and "Your rate" were pages and are cards of the one page, so a door that names one lands on the page scrolled to that card; null for a... |
| 207 | 9 | `static String[] pagesOf(String area)` | An area's pages, by its name; the position's for a name it does not know. |
| 218 | 9 | `static String[] iconsOf(String area)` | ...and their icons on the chips. |
| 249 | 3 | **type** `record Instrument(String key, String name, String short_, int[] terms, String unit, String blurb, String co...` | One kind of paper the city can sell. |

### the floating-rate note and the inflation-linked bond on the screens (CD5, spec-city-debt.md 2.4, 2.5, 5.4 and 7) (lines 303-806)

| line | len | member | says |
|---:|---:|---|---|
| 314 | 4 | `static String marginWords(double margin)` | A floater's margin over the policy rate in words (CD5): "policy + 18 bp", "policy − 15 bp", "policy flat" under half a basis point either way. |
| 320 | 3 | `static String dialPlusMargin(double dial, double margin)` | A floater's coupon laid out as it is made (CD5): "3.00% + 0.18%", the dial it follows and the margin over it; "3.00% − 0.15%" for a margin below nothing. |
| 325 | 4 | `static Instrument instrument(String key)` | An instrument by its key; the bond for a key it does not know. |
| 331 | 3 | `static String instrumentColour(String type)` | A kind's colour on the ladder, by Debt.getType(): DebtManager.LADDER_KINDS in Palette.LADDER's three. |
| 339 | 9 | `static String kindTag(String type)` | A piece's kind as its tag says it, by Debt.getType(): the keys are the model's, the words are the board's. |
| 399 | 3 | **type** `record FaceDraft(String text, int epoch)` | The buyback's face box as a draft (REV-CUR1 delta 4): what it says, and the money's epoch of the figures it was set from; blank is all on offer. |
| 447 | 1 | `void open(String area, String page, Object anchor)` | The tab opened on an area and a page (0.7.32, the spec's D17): the hub when `area` is null, an area's first page when `page` is not one of its own, and with `anchor` - LADDER or RESCUE on the hub, a piece of paper (a ... |
| 450 | 1 | `void openYear(int year, boolean on)` | ...the book opened on a year of the ladder (UX11): that calendar year's lines, or with `on` every line from it on. |
| 452 | 22 | `private void open(String area, String page, Object anchor, boolean on)` |  |
| 480 | 3 | `private void toTop()` | The page on show scrolled to its top (KP5): a chip or a door picked draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page the pick names may be... |
| 484 | 43 | `void showFinanceMenu()` |  |
| 533 | 1 | **type** `private record PageKey(String area, String page, Object open, boolean narrow)` | What a page is, for the kept scope it is drawn in (KP5): the area, the page, and what is open on it - a security of the fund (a line's ticket on the book is none: UX22). |
| 541 | 72 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the hub, or the area's page `financePage` names, on wha... |
| 615 | 13 | `private void pageInto(VBox p, List<CityNeeds.Need> all)` | The page on show, drawn into a column: the panel's or the wide sheet's (UX11). |
| 630 | 10 | `List<FinanceFigures.Fig> figures(List<CityNeeds.Need> all)` | The figures at the head of the page on show (UX11): one list, the panel's row and the wide sheet's strip. |
| 642 | 7 | `Runnable doorOf(FinanceFigures.Fig f)` | Where a figure's click goes, or null: the page it names, the treasury's walk, the ladder. |
| 651 | 15 | `HBox figureBar(List<FinanceFigures.Fig> figs)` | A page's figures as the wide sheet's strip (UX11; the five common to every page until then). |
| 668 | 7 | `String[] openCrumb()` | What is open under the area on show, for the path line, outermost first (UX11): the page a security was opened from and the security. |
| 677 | 4 | `Runnable crumbDoor(int i)` | ...and where the one at `i` of them goes. |
| 683 | 1 | `String pageInfo()` | What the page on show is, for its (i). |
| 686 | 1 | `void overTheYears()` | The debt and the rate over the years, in City History. |
| 689 | 25 | `void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (GovernmentScreen's, 0.7.31). |
| 719 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 732 | 4 | `void showOnHub(String target)` | On the hub, scroll to `target` where it is; anywhere else, the hub opened on it. |
| 757 | 4 | `static String areaInfo(String area)` | An area's (i) by its name. |
| 763 | 1 | **type** `record Door(String name, String area, String page, String icon, String tint, String info)` | One of the hub's doors (UX11): its name, the area and the page it opens, its icon, the icon's colour, and what is behind it. |
| 786 | 4 | `HBox head()` | The wide sheet's head: the page's own name with the money blue's swatch and its (i), and at its right the debt and the rate over the years, in City History. |
| 792 | 14 | `static Label backDoor(String text, Runnable go)` | A door back: "‹ Finances", in the accent, underlined under the pointer (Pieces.door()'s, pointing the other way). |

### THE FIVE FIGURES (0.7.32; four until then) (lines 807-1005)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 1 | **type** `record Kpi(String label, String value, String note, String tone, String where, String alarm)` | One of the five figures, worked out without drawing it: its label, its figure, its note, its colour, where its click goes, and the red line under it (null: none). |
| 830 | 8 | `String couponNote()` | What is said of the coupon, here and on Borrow's strip. |
| 840 | 62 | `List<Kpi> kpis(List<CityNeeds.Need> all)` | The five figures (pure: the probe reads them as the strip shows them). |
| 904 | 4 | `static String treasuryTone(List<CityNeeds.Need> all)` | TREASURY's colour: NEEDS YOU's, wherever the figure stands. |
| 910 | 3 | `static String owedTone(List<CityNeeds.Need> all)` | OWED's colour: red when the market has priced the city out. |
| 914 | 28 | `HBox vitals(List<CityNeeds.Need> all)` |  |
| 944 | 25 | `void withSpark(VBox cell, String series, String change)` | A limit cell with a year of a History series as a sparkline at the right of its figure, and a line under the note when `change` is not null (GovernmentScreen.withSpark()'s shape). |
| 971 | 13 | `String rateChange()` | YOUR RATE's move on last month, from History's last two points: "▲ 0.01 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). |
| 986 | 7 | `Debt soonest()` | The piece that falls due soonest, or null with nothing owed. |
| 995 | 4 | `static String urgency(int monthsOff)` | A maturity's colour, by how many months off it is: red inside FALLS DUE's line (NEEDS YOU's), amber inside FALLS_DUE_SOON_MONTHS, the headings' ink after. |
| 1001 | 4 | `static int needLevel(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | NEEDS YOU's level for a kind: 0 green, 1 amber, 2 red, -1 not measured. |

### THE ALERT BANDS (0.7.32): the hub's standing warnings, as one red line (lines 1006-1080)

| line | len | member | says |
|---:|---:|---|---|
| 1016 | 40 | `List<Node> alertBands()` |  |
| 1063 | 17 | `static HBox alertBand(String line, String whole, Node door)` | One alert band: a red ground, the alert icon, one line, its (i), and a door at the right (null: none). |

### the screen's own pieces (lines 1081-1128)

| line | len | member | says |
|---:|---:|---|---|
| 1084 | 1 | `String sym()` | The city's sign, for the tab's prose. |
| 1087 | 1 | `String d(double thousands)` | Local money: "$2.4M", "−$725k". |
| 1090 | 1 | `String dFull(double thousands)` | ...the same since UX8, as Money.moneyFull() is. |
| 1093 | 1 | `String signedD(double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 1101 | 4 | **type** `record Gain(String money, String percent, String tone)` | What closing a line (or the book) would book, as the screen writes it (CD6, Jerus 2026-10-23: "show green or red, and a % value and dollar value"): the money with its sign, the share of the carrying value with its sig... |
| 1103 | 1 | `String both()` _(in FinancesScreen.Gain)_ | "+$5.1M · +33.8%", "−$725k · −4.2%", or just "$0". |
| 1107 | 8 | `Gain gainOf(double gain, double share)` | `gain` (carried less worth, thousands) and its `share` of the carrying value (the model's ifClosedNowShare()) written and coloured: see Gain. |
| 1117 | 5 | `HBox gainLine(String label, Gain gain, String info)` | A line of a card whose figure is a gain or a loss: the words at the left, the figure bold and in its colour at the right, an (i) after the words when `info` is not null. |
| 1124 | 1 | `String perUsd(double rate)` | An exchange rate with its unit, as the land office writes it: "$0.7035 per US$" (the spec's B10). |
| 1127 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and a screen shows and reads them through this. |

### the city's paper in any of the eight moneys (CD8): the mark, the words and the figure of the money a piece is written in (lines 1129-1371)

| line | len | member | says |
|---:|---:|---|---|
| 1132 | 4 | `static String markOf(String code)` | The mark a figure in one of the eight's moneys is written with, by code: "US$", "€", "¥", "CHF " (ForeignAccounts.markOf()). |
| 1138 | 1 | `static String pieceMark(Debt debt)` | The mark of the money a piece is written in. |
| 1141 | 1 | `static String inMoney(String code, double thousands)` | A figure in the model's thousands in one of the eight's moneys: "US$2.4M" (Money.usd() to the letter), "€2.4M", "¥310M". |
| 1144 | 1 | `static String inPiece(Debt debt, double thousands)` | ...in the money a piece is written in. |
| 1147 | 1 | `static java.util.function.DoubleFunction<String> figuresIn(String code)` | inMoney() as a function, for the formatter a card hands its figures to. |
| 1150 | 3 | `static String pieceTag(Debt debt)` | What a tag says of a piece's money and kind: "US$ BOND" abroad in dollars, "€ BOND" in euros, "BOND" at home. |
| 1155 | 4 | `static String moneyWords(String code)` | A money in the words that follow "in": "dollars" for the US$, as the screen has always said it, then "euros", "yen", "Canadian dollars" (ForeignAccounts.MONEY_PLURAL). |
| 1161 | 4 | `static String paperWord(String code)` | A money's paper, lower case: "dollar paper" for the US$, as the screen has always said it, then "euro paper", "yen paper", "Canadian dollar paper". |
| 1167 | 1 | `static String upFirst(String words)` | ...a sentence's first letter in capitals. |
| 1170 | 1 | `String perMoney(String code, double rate)` | An exchange rate with its unit for any of the eight: "$1.0731 per €", "$0.7035 per US$" (perUsd() to the letter). |
| 1173 | 1 | `static String pc(double share)` | A share as a whole per cent: "58%". |
| 1176 | 1 | `static String pc1(double share)` | ...to one place: "1.5%". |
| 1179 | 1 | `static String pts(double rate)` | Points of a rate, signed: "+0.02 pts". |
| 1182 | 1 | `static String pct3(double rate)` | A yield to three places, as an auction stops: "3.602%". |
| 1185 | 1 | `static String bp(double rate)` | A tail in basis points: "28 bp". |
| 1188 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 1193 | 7 | `static Label wordsStyled(String text, String style)` | Words that wrap, in a style of their own (KP2b: a piece's name, strong): made so, not made as words and set again. |
| 1202 | 8 | `static Label words(String text, double size, String tone, boolean hand)` | ...with the hand when it is a door (KP2b: made so, not made without it and given it after). |
| 1212 | 6 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 1220 | 9 | `static HBox caption(String text, String info)` | A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. |
| 1231 | 9 | `static HBox caption(String text, String info, Node right)` | ...with words at its right. |
| 1242 | 3 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 14. |
| 1247 | 7 | `static VBox cardOn(String style, Node...rows)` | ...in a style of its own (KP2b: the alarm's, the raised one): made so, not made in the plain style and set again. |
| 1256 | 3 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour - red when the card is in alarm. |
| 1261 | 4 | `static String cardStyle(String ground, String edge)` | ...on a ground of its own: the PINNED card of a page's raised one (Your rate's, CD6). |
| 1267 | 3 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1272 | 9 | `static HBox cardLine(String label, String value, String tone, double size)` | ...its figure at a size of its own (KP2b: a gain's, bolder than the words), made so and not set again. |
| 1283 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1290 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1295 | 1 | `static Label line(String text)` | A plain line of words in a card, wrapping. |
| 1298 | 1 | `static Label muted(String text)` | ...muted. |
| 1301 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width (the spec's D10). |
| 1309 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1315 | 8 | `static GridPane pair(Node left, Node right)` | Two nodes side by side in equal columns, each as tall as the taller. |
| 1325 | 3 | `Region two(Node left, Node right)` | Two cards side by side on the wide sheet, and one under the other in the panel (UX11). |
| 1330 | 3 | `static HBox swatch(String colour, String name, boolean ghost)` | A key's entry: a swatch and a name, the swatch outlined when `ghost`. |
| 1335 | 3 | `static Segment seg(double amount, String colour, String tip)` | A stretch of a segment bar with its tooltip. |
| 1340 | 3 | `static Segment ghost(double amount, String colour, String label, String tip)` | ...hollow: what would be there, or what is not. |
| 1345 | 5 | `static javafx.scene.layout.FlowPane keyRow(Node...entries)` | A row of a key: entries with a gap, wrapping. |
| 1352 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its areas and pages, at its top (GovernmentScreen.openPolicy()'s). |
| 1365 | 6 | `void openTrade(String area, String page)` | Trade, on the page an area names: "The currency" and "The reserves" were Trade's areas until 0.7.35 and are its pages now - TradeScreen reads tradeArea as the page, so `page` is overwritten. |

### THE HUB (0.7.32; the city's balance sheet since UX22) (lines 1372-1427)

| line | len | member | says |
|---:|---:|---|---|
| 1390 | 21 | `void hubPage(VBox page, List<CityNeeds.Need> all)` |  |
| 1416 | 11 | `private javafx.scene.layout.FlowPane movedLine()` | The hub's line under its doors (UX22): Money and the bond market are the Bank's now, and a door to each. |

### the city's balance sheet (UX22) (lines 1428-1732)

| line | len | member | says |
|---:|---:|---|---|
| 1471 | 1 | **type** `private record Block(String key, String icon, String name, String shown, String ground, double height, Runn...` | One block of the balance sheet, worked out without drawing it: what it is, its icon, its words and the figure they say, its ground, its height and what a click opens. |
| 1474 | 3 | `private static double blockHeight(double sum, double scale)` | A height in px for a sum of money on the balance sheet's one scale; a block gives up its 2 px of the stack's gap. |
| 1483 | 22 | `VBox citySheetCard()` | WHAT THE CITY OWNS, AND WHAT IT OWES: the two stacks on one scale, owns on the left (the treasury, the fund, and where it owes past both a red block of the gap) and owes on the right, by line or by holder, with a gree... |
| 1507 | 15 | `private VBox ownsColumn(CityBalance cb, double scale)` | The owns column: its head, the treasury, the fund (a dashed door to pay in while it is empty), and the red hole where it owes past both. |
| 1524 | 29 | `private VBox owesColumn(CityBalance cb, double scale)` | The owes column: its head, the paper by line or by holder, and the green gap where it owns past what it owes. |
| 1555 | 7 | `private VBox stack()` | A stack of blocks: one on another with a 2 px gap, as tall as the column it stands in, which its flexible block fills. |
| 1564 | 15 | `private HBox columnHead(String name, String key, String total, Runnable go)` | A column's head: its name at the left, its total large at the right, a click opening the page it is the total of. |
| 1584 | 45 | `private Node blockNode(Block p, boolean words)` | One block: a row of its icon, its name and its figure on its ground at its height; under SLIVER px a thin bar with its words above it (the first few of a stack) or in its tooltip. |
| 1630 | 6 | `private Label figureLabel(String text, int size)` |  |
| 1637 | 5 | `private Region spring()` |  |
| 1644 | 24 | `private Node emptyBlock(String key, String svg, String name, String door, Runnable go)` | An empty place on a stack: a dashed outline with its words, and the door at its right when it has one (the fund's "pay in"). |
| 1673 | 24 | `private VBox gapBlock(CityBalance cb)` | The gap between what it owns and what it owes, the stack's flexible block: red on the owns side where it owes past both (net below nothing), green on the owes side where it owns past what it owes. |
| 1699 | 10 | `private static String lineIcon(Debt debt)` | A line's icon: its kind's, and the globe for paper owed abroad. |
| 1710 | 10 | `private static String holderIcon(CityBalance.Holder h)` |  |
| 1722 | 10 | `private static String holderGround(CityBalance.Holder h)` | A holder's block colour: WHO HOLDS IT's, on the position's Home & abroad page. |

### the debt service on its band (UX22) (lines 1733-1869)

| line | len | member | says |
|---:|---:|---|---|
| 1741 | 41 | `Node serviceBand()` | THE COUPON AGAINST THE TAKE: the one alarm the hub raises. |
| 1789 | 79 | **type** `static final class ServiceBand extends javafx.scene.layout.Pane` | The service band: three zones from nothing to SERVICE_TOP of the take, comfortable to the model's SERVICE_FELT, felt to its SERVICE_CONSTRAINED, constrained past it, a line at each (a region carrying BAND_LINE: the sh... |
| 1798 | 26 | `ServiceBand()` _(in FinancesScreen.ServiceBand)_ |  |
| 1826 | 6 | `void set(double monthShare, double yearShare)` _(in FinancesScreen.ServiceBand)_ | The month's coupon and the next twelve months' payments, as shares of the take. |
| 1834 | 1 | `protected double computePrefHeight(double width)` _(in FinancesScreen.ServiceBand)_ |  |
| 1837 | 18 | `protected void layoutChildren()` _(in FinancesScreen.ServiceBand)_ |  |
| 1857 | 4 | `private void mark(Region m, double share, double thick, double high, double w)` _(in FinancesScreen.ServiceBand)_ | A mark at a share of the take, kept on the band though the share runs past its end. |
| 1863 | 4 | `private static void centre(Label l, double at, double y, double w)` _(in FinancesScreen.ServiceBand)_ | A label centred on a place, kept inside the band's width. |

### when it falls due (lines 1870-1918)

| line | len | member | says |
|---:|---:|---|---|
| 1897 | 21 | `VBox ladderCard()` |  |

### the standing orders, as chips (UX22) (lines 1919-2138)

| line | len | member | says |
|---:|---:|---|---|
| 1922 | 7 | `String rolloverWords()` | The rollover as the chip says it: what is done with what falls due. |
| 1931 | 9 | `String capWords()` | The highest yield the rollover will pay, as the chip says it: the chips' own words for the cap in force. |
| 1942 | 5 | `String rescueWords()` | What is done when the bank fails, as the chip says it. |
| 1953 | 13 | `private Node standingRow()` | "rules in force": the three standing orders as chips, each with its icon and its setting in words. |
| 1967 | 12 | `private Label standingChip(String key, String svg, String words, String tone)` |  |
| 1985 | 20 | `private VBox standingCard(String key, boolean docked)` | One standing order's choices, today's card's content inside the dock's card shape (PanelPieces.dockCard): docked beside the panel, or `docked` false laid under the chips on the wide sheet. |
| 2028 | 28 | `Pieces.Columns ladderChart(DebtManager.Ladder ladder, String extraColour, String extraName, double height)` | The ladder as columns (Pieces.columns()): a column a calendar year, each kind's payments stacked from the foot - notes, serial bonds, term loans, Palette.LADDER's three - the part owed in dollars striped down its edge... |
| 2058 | 5 | `static double tallestYear(DebtManager.Ladder ladder)` | The tallest of the twelve years' columns, a proposed issue's ghost included. |
| 2065 | 4 | `static boolean laterBroken(DebtManager.Ladder ladder)` | Whether "later" is drawn broken (0.7.34): more than LATER_BREAK times the tallest year. |
| 2071 | 5 | `static double ladderScale(DebtManager.Ladder ladder)` | The ladder's scale: the tallest column - or, "later" broken, LATER_CAP tallest years, so the years fill the height. |
| 2078 | 11 | `List<Segment> rungParts(DebtManager.Rung r, String extraColour)` | A rung's segments, foot first: each kind at home, then its dollar part striped; then a proposed issue's, as a ghost. |
| 2091 | 16 | `String rungTip(DebtManager.Rung r, double revenueYear, String extraName)` | A column's tooltip: "2210 · D$579.0M: bonds D$579.0M, D$563.3M of it in dollars · 30% of a year's take" (the spec's section 3). |
| 2109 | 29 | `HBox ladderKey(DebtManager.Ladder ladder, String extraColour, String extraName)` | The ladder's key: only the kinds drawn, "in dollars" when any is, the proposed issue's ghost; at the right, everything still to pay. |

### next due (lines 2139-2235)

| line | len | member | says |
|---:|---:|---|---|
| 2156 | 36 | `VBox nextDueCard()` | NEXT DUE: the next five pieces to fall due, beside the ladder (0.7.32; a card at the top of the hub from 0.7.24, the window's foot until then). |
| 2194 | 28 | `HBox nextDueRow(Debt debt, int month)` | One piece on NEXT DUE: its amount in its urgency, its kind's tag and its date; a click opens the line's page (CD6). |
| 2224 | 11 | `String fellDueWords()` | What fell due at the last press, for the month after it (the spec's section 5): "D$272.0M fell due · rolled", off the rollover's record or, by hand, the principal the treasury repaid; null when nothing did. |

### the two settings (lines 2236-2237)

### ROLLING WHAT FALLS DUE (0.7.13) (lines 2238-2442)

| line | len | member | says |
|---:|---:|---|---|
| 2310 | 7 | `static String rolloverCapWords(Rollover.Mode mode)` | The line under the rollover's chips: what the cap is for, and what a short sale does (D29); by hand, that nothing is sold for you. |
| 2319 | 3 | `double rolloverFair()` | What the rollover's "at …" chip starts from: the 10-year bond's fair yield today, since the rollover sells many papers and has no one fair. |
| 2323 | 3 | `VBox rolloverCard()` |  |
| 2328 | 7 | `VBox rolloverCard(CapChips chips, Runnable redraw, boolean narrow)` | The same rollover choice over the map (UX14), with its surface's own cap controls and redraw. |
| 2337 | 11 | `private VBox rolloverModes(String title, Runnable redraw)` | The rollover's three settings under `title` (none for null): the card's first row (UX22: the dock draws it without a title of its own). |
| 2350 | 6 | `private List<Node> rolloverCap(CapChips chips, boolean titled)` | THE CAP (CD2, D28): the same three chips as Borrow, on the rollover's own cap, and what a short sale does (D29); with its caption when `titled`, the dock's card being the caption's own. |
| 2358 | 27 | `private List<Node> rolloverPlan(double wide)` | NEXT MONTH as the rollover's card draws it: what falls due as one bar, how it is paid, and the last rollover, the note wrapped at `wide`. |
| 2387 | 25 | `String planWords(Rollover.Plan plan)` | NEXT MONTH in one line (the spec's T37): what falls due and where each part of it goes - the bar's parts in words, so the bar needs no key. |
| 2414 | 14 | `String surplusWords(Rollover.Plan plan)` | NEXT MONTH's (i): the year's surplus and what is used of it, and the central bank's part (the old block's lines). |
| 2434 | 8 | `String lastRollWords()` | The last rollover, in a muted line (the spec's T38), or null when none has run: dated by the month what it rolled fell due in - the month after the press it ran at, Rollover.getLastMonth(). |

### WHEN THE BANK FAILS (0.7.14) (lines 2443-2541)

| line | len | member | says |
|---:|---:|---|---|
| 2468 | 3 | `VBox rescueCard()` |  |
| 2476 | 44 | `List<Node> rescueRows(String title)` | The rescue's choices, a row each (UX22: the card's content, which the dock and the full card both draw): its two settings under `title` (none for null), and where the bank has failed what resolving it costs with its b... |
| 2522 | 11 | `String settingsWords()` | The rollover and the rescue, as Borrow and the fund's Rules & cash (its Holdings until 0.7.39) point at them (the spec's D3): "What falls due rolls like for like; a failed bank is resolved automatically." |
| 2535 | 6 | `HBox settingsPointer()` | ...as a line with its door to the hub's two cards. |

### the four doors (UX22; the six areas until then) (lines 2542-2585)

| line | len | member | says |
|---:|---:|---|---|
| 2545 | 1 | **type** `record AreaCard(String area, String figure, String figureTone, String line, String lineTone, String chip)` | One door's tile, worked out without drawing it: its figure and the colour it is drawn in, its line and the line's colour, and an amber chip (null: none). |
| 2551 | 19 | `List<AreaCard> areaWords(List<CityNeeds.Need> all)` | The four doors' figures, in DOORS' order (pure: the check reads them as the tiles show them): the two Borrow doors' rates as UX15 left them, the cash a buyback pays from in the treasury's own colour (`all` is NEEDS YO... |
| 2572 | 10 | `void doorLook(VBox c, Door door)` | A door's card or tile: its ground, the edge the pointer lights, and the page a click opens. |

### THE POSITION (0.7.32; one page of cards since UX22) (lines 2586-2823)

| line | len | member | says |
|---:|---:|---|---|
| 2609 | 18 | `void positionPage(VBox page, List<CityNeeds.Need> all)` |  |
| 2629 | 6 | `private VBox positionSection(String card, String scope, java.util.function.Supplier<VBox> draw)` | One of the position's sections: a scope of its own that is the card a chip and an old page's name scroll to (targets), marked CARD for the bench. |
| 2637 | 10 | `HBox jumpChips()` | The jump chips under the head (mockup 3): one to each card, each with its icon, and at the right the debt and the rate over the years in City History. |
| 2649 | 3 | `void jumpTo(String chip)` | A jump chip pressed: the page scrolled to the card it names. |
| 2657 | 11 | `static HBox positionCaption(String svg, String title, String about, String info, Node right)` | A position card's head (UX22, mockup 3): its icon, its title in capitals with an (i), what it is about in muted words, and at its right a tag, a door or a figure (null for none). |
| 2685 | 44 | `VBox balanceCard()` | THE BALANCE: the cash against what is owed, two bars on one scale, and the net position (the spec's section 3 B). |
| 2731 | 9 | `String economyInfo(double ratio)` | AGAINST THE ECONOMY's (i): the spec's T9, rewritten from the market's own measure (B4). |
| 2745 | 42 | `VBox economyCard()` | AGAINST THE ECONOMY: the debt, a year of its coupon and a year of revenue, each a share of a year's output, on one scale. |
| 2789 | 34 | `VBox owedChartCard()` | OWED AND YOUR RATE: City History's public debt and borrowing rate on two axes, the borrowing decisions as flags (the spec's section 5). |

### DEBT SERVICE (0.7.32) (lines 2824-2988)

| line | len | member | says |
|---:|---:|---|---|
| 2840 | 6 | `VBox debtServiceCards()` | The position's first card (UX22): the gauge, then last month's interest and principal and, with dollar paper, a year of its service. |
| 2867 | 43 | `Node serviceCard()` | WHAT THE PAPER ASKS, AGAINST THE TAKE: the gauge on the three bands with its two marks, and the key to them. |
| 2927 | 39 | `VBox lastMonthCard()` | LAST MONTH: the interest on the city's paper (the coupon paid and the discount wearing off), and the principal that fell due at the last press split as the rollover booked it. |
| 2973 | 15 | `VBox foreignCard()` | FOREIGN: a year of the dollar paper's service on a bar of a year of exports, red only when the world has shut its window. |

### HOME AND ABROAD (0.7.32) (lines 2989-3114)

| line | len | member | says |
|---:|---:|---|---|
| 3014 | 22 | `VBox holdersCards()` | The position's second card (UX22): the one bar of who holds the paper and, with dollar paper, the dollar debt and what is behind it. |
| 3038 | 19 | `VBox holdersCard(double all)` | WHO HOLDS IT: the households, the bank, the central bank, the businesses (CD2, slice 4) and the world, one bar, each with its amount and share. |
| 3065 | 4 | `static String abroadInfo()` | ...and once the city owes in another of the eight (CD8): the same card, every money counted in US$. |
| 3071 | 18 | `VBox dollarDebtCard()` | THE DOLLAR DEBT: dollars times the rate is the local figure; what the currency did to it last month as a chip. |
| 3098 | 16 | `VBox behindCard()` | WHAT IS BEHIND IT: the reserves, and the import cover on a year's bar with the model's comfortable line. |

### YOUR RATE, TAKEN APART (0.7.32; the curve first since CD6, 2026-10-23) (lines 3115-3707)

| line | len | member | says |
|---:|---:|---|---|
| 3170 | 14 | `VBox yourRateCards()` | The position's third card (UX22): your rate as the sum it is, then the rate built up on its band. |
| 3190 | 20 | `VBox yourRateCard()` | YOUR RATE: what the city borrows at as a sum, the floor (the dial, when the floor is the dial) and what its debt adds, with the month and its credibility under it, and the ten-year zero rate, the real ten-year and the... |
| 3212 | 5 | `static VBox rateFigure(String name, String value, String what)` | One of the rate card's three figures: its name in capitals, the figure, and what it is. |
| 3219 | 17 | `static GridPane wideAndNarrow(Node left, Node right)` | Two cards in the page's wide and narrow columns, two thirds and one third, each as tall as the taller. |
| 3238 | 15 | `String floorInfo()` | The floor's (i): the spec's T23, rewritten (B13), and the central bank's share (0.7.15). |
| 3255 | 39 | `VBox builtUpCard()` | YOUR RATE, BUILT UP: the floor and the two measures on the band from nothing to the ceiling, the dial and the city's rate marked, then each part with what moves it. |
| 3296 | 9 | `static VBox rateCell(String name, String value, String moves, Node door, String colour)` | One part of the rate: its swatch and name, its figure, what moves it, and its door. |
| 3320 | 45 | `VBox curveCard()` | THE CITY'S CURVE: today's zero rates by maturity, a year ago and two years ago, the world's for dollar paper and the dial the market expects, with each line named under it. |
| 3367 | 5 | `static Label captionWords(String text)` | A caption-sized muted line of words that does not wrap: an entry of a key. |
| 3374 | 18 | `static HBox lineKey(String colour, double width, double[] dash, String name)` | A key's entry for a line: a short stroke in the line's colour, width and dash, and its name. |
| 3394 | 16 | `static HBox dotKey(String colour, String name)` | A key's entry for a dot off the lines: a dot in the colour, as the chart draws it, and its name. |
| 3417 | 96 | **type** `static final class CurveChart extends Drawn` | Lines on the curve's chart (CD6, board 5), months across to the square root as the desk's curve draws them, so the two curve pictures are one family: any number of series, each at its own months with its own colour, w... |
| 3422 | 1 | **type** `record Series(String name, int[] months, double[] values, String colour, double width, double[] dash, Strin...` _(in FinancesScreen.CurveChart)_ | One line: its name (a tooltip's), the months each value is at, the values, its colour, its width, its dash (empty: solid), its name at its end (null: none), and whether each of its points is marked with a dot. |
| 3425 | 1 | **type** `record Dot(double months, double value, String colour, String tip)` _(in FinancesScreen.CurveChart)_ | A mark off the lines: months, value, colour and what its tooltip says. |
| 3435 | 4 | `CurveChart(double height)` _(in FinancesScreen.CurveChart)_ | A chart `height` px tall, with its lines to come from set() (Kept, KP5: a kept chart is told each month's lines and draws again only where they moved). |
| 3441 | 13 | `void set(int[] axis, List<Series> series, List<Dot> dots)` _(in FinancesScreen.CurveChart)_ | The chart of these lines on an axis that ends at the last of `axis`' tenors: drawn again only when a figure of them moved. |
| 3455 | 57 | `void draw(double w)` _(in FinancesScreen.CurveChart)_ |  |
| 3531 | 25 | `static String expectWords(DebtManager l, double credibility)` | The board's flag in the game's words: which way the rule and the path lean, and that the inflation the city expects settles off the target by as much as credibility falls short. |
| 3558 | 7 | `static String beliefWords(DebtManager l, double credibility)` | The belief sentence: where the city expects inflation to settle, and why it is off the target when it is (pure of drawing; the model's figures). |
| 3567 | 6 | `static VBox flag(String text, String ground)` | A note on a card: words on a ground a step off the card's, with an edge. |
| 3584 | 27 | `VBox partsCard(boolean docked)` | THE 10-YEAR RATE, TAKEN APART: a bar of its parts and a line each, with the thirty-year point's sentence under it and the ten-year zero rate, the total, at the card's head (UX22, mockup 3). |
| 3613 | 5 | `static HBox partLine(String colour, boolean ghost, String label, String value)` | One part of the rate: its swatch (outlined when it is what is taken off), its words and its figure. |
| 3627 | 43 | `VBox realCard()` | REAL RATES, AND THE INFLATION THE MARKET PRICES: by maturity from a year out, the real rate a linked bond would sell at and the inflation priced, the target across, a dot a linked line on the book. |
| 3672 | 6 | `static String measuresInfo()` | WHAT EACH MEASURE HAS USED's (i): the spec's T25. |
| 3680 | 15 | `VBox measuresCard()` | WHAT EACH MEASURE HAS USED: how much of its worst case each of the two measures has used, and a default's scar abroad. |
| 3697 | 10 | `static VBox stressRow(String label, double stress)` | One measure: its name, a bar of how much of its worst case it has used, and the share. |

### THE BOOK (0.7.32; a desk since CD6, 2026-10-23) (lines 3708-3779)

| line | len | member | says |
|---:|---:|---|---|
| 3762 | 12 | `String bookInfo()` | The book's (i): the spec's T32 and T34. |

### the books (CD3) (lines 3780-4068)

| line | len | member | says |
|---:|---:|---|---|
| 3836 | 7 | `static String deskBarsInfo()` | THE THREE BARS' (i): the board's paragraph. |
| 3845 | 6 | `static String gainInfo()` | The (i) beside a gain or a loss on a line's page (CD6, Jerus 2026-10-23): what the colours mean. |
| 3853 | 6 | `static String exchangeInfo()` | The (i) beside the D$'s move since a dollar piece was sold, on the desk's card and a line's page (CD7): what the figure and its colours mean. |
| 3861 | 8 | `static String deskInfo()` | THE DESK's (i): the two readings under the table. |
| 3877 | 53 | `void bookPage(VBox page)` | THE BOOK, AS ONE PAGE (CD6, spec-city-debt.md section 7, board 1; UX22, mockup 4): the book's figures at its head, every line a card by when it falls due - what closing it would book at fair, green or red, on each -, ... |
| 3936 | 17 | `static GridPane figureStrip(String[][] cells)` | Figures in the strip's look (CD6): a label, a figure and a note in each of equal columns on the strip's ground, a hairline between. |
| 3955 | 7 | `static String bookKindColour(String type)` | A kind's colour on the desk (CD6): the ladder's three for the bills, the amortizing bonds and the bonds, and a floater's and a linker's of their own, which the ladder folds into the bonds. |
| 3967 | 4 | `static int bookKindOf(String type)` | A type's place in DebtManager.BOOK_KINDS; a type that is none of them is a term loan's (the manager's own reading). |
| 3973 | 9 | `static List<Node> kindKey(boolean[] present)` | The kinds a key names: a swatch for each kind that is in `present`, in the kinds' colours. |
| 3984 | 34 | `VBox deskCurveCard(BookDesk desk, DebtManager ledger)` | WHERE EACH LINE SITS ON THE CURVE: today's zero curve at DebtManager.CURVE_TENORS, a dot a line at (months left, yield). |
| 4020 | 27 | `VBox deskBarsCard(BookDesk desk)` | AT FACE, CARRIED, AND WORTH TODAY: three bars on one scale, each stacked by kind, and what the book is worth across all three. |
| 4049 | 4 | `static boolean holdsDollars(BookDesk desk)` | CD7: whether the book holds any dollar paper (a foreign line): the desk's exchange column and the card's exchange lines show only then. |
| 4055 | 13 | `VBox deskCard(BookDesk desk)` | EVERY LINE, IN COLUMNS: the book's table (FinanceSheets.book(), UX11), a row a line by when it falls due; a click on a row opens the line's ticket (UX22), and the ladder's columns and NEXT DUE scroll to its card, or i... |

### every line a card (UX22, mockup 4) (lines 4069-4316)

| line | len | member | says |
|---:|---:|---|---|
| 4084 | 47 | `VBox linesColumn(BookDesk desk, Debt ticket)` | EVERY LINE as cards (UX22, mockup 4): a card a line by when it falls due - its kind's icon, its name, what it is, its face, its life as a bar (sold, today, due), its coupon, price, yield and worth, and what closing it... |
| 4133 | 68 | `private VBox lineCard(BookDesk.Line l, boolean on)` | One line's card (UX22, mockup 4): see linesColumn(). |
| 4207 | 24 | `static Node acrossWhenNarrow(javafx.scene.layout.Region table)` | A table that scrolls across when the window is narrower than it, and fills the card when it is wider. |
| 4236 | 9 | `private static void fitAcross(Object scroller)` | The scroller told the height its table laid out at, and room for its bar when the table is wider than it (the pair as the last draw left it). |
| 4247 | 8 | `static List<Segment> holderParts(BookDesk.Line l)` | A line's holders as shares of its face, in the holders bar's colours: the households, the bank, the central bank, the businesses and the world. |
| 4261 | 9 | `static String couponWords(double coupon)` | A coupon in eighths of a point, the way a bond is quoted: 0.035 is "3½%", 0.04125 "4⅛%", 0.00125 "⅛%". |
| 4281 | 22 | `static String pieceName(Debt debt)` | A piece's name in words (CD2): a bond at home is its line, "3½% Jan 2211" - its coupon in eighths and the month and year it falls due, as a treasury names a line -; a bill "6-month bill"; an amortizing bond "20-year a... |
| 4305 | 11 | `Node holdersBar(Debt debt)` | Who holds a piece, one bar (the card's, and the Close it now page's): the households, the bank, the central bank, the businesses and the world; "held abroad" for a dollar piece. |

### a line's page (CD6, board 2) (lines 4317-4445)

| line | len | member | says |
|---:|---:|---|---|
| 4354 | 7 | `static String lineCloseInfo()` | IF YOU CLOSED IT TODAY's (i): board 2, note B. |
| 4385 | 3 | `boolean lineOpenNow()` | True while a ticket is open on a line that is still on the books. |
| 4390 | 4 | `void openLine(Debt debt)` | A door's, a table row's or NEXT DUE's: the book with this line's ticket open and the page scrolled to its card (UX22; a line's page until then). |
| 4396 | 5 | `private void setTicket(Debt debt)` | This line's ticket is the open one; its two boxes (the face, the most to pay) start empty unless they are its own already. |
| 4403 | 4 | `void pressLine(Debt debt)` | A card pressed (UX22): its ticket open where the page stands, the scroll kept. |
| 4409 | 4 | `void askHalf(Debt debt)` | The ticket's face asked at half of what is on offer, as its "a half" chip asks it: for the pictures (PagePictures), which show a ticket with a part of its line asked. |
| 4415 | 10 | `static String kindNoun(Debt debt)` | A line named by its term and kind: "10-year bond", "6-month bill", "2-year floating-rate note", "5-year bond in dollars", "5-year bond in euros". |
| 4431 | 14 | `String honestSentence(Debt debt, Buyback.Result q)` | THE HONEST LINE's sentence (CD6, spec-city-debt.md 6.3), for a buyback of this quote: what it stops a month of coupon and what the price paid, borrowed again at today's rate for the months the line has left, would cos... |

### A LINE'S TICKET, DOCKED (UX22, mockup 4 of study UX19C) (lines 4446-4976)

| line | len | member | says |
|---:|---:|---|---|
| 4469 | 35 | `VBox lineTerms(Debt debt, BookDesk.Line l, double termsWide)` | A line's terms (CD6; the ticket's since UX22): the coupon's own lines where the kind has any, the carrying value and the effective rate, and the call's date. |
| 4506 | 22 | `VBox linePrice(Debt debt)` | ITS PRICE SINCE IT WAS SOLD (CD6, board 2): the price per 100 of face against what it is carried at, once the line has two months on the books. |
| 4530 | 27 | `VBox lineAtFair(Debt debt, BookDesk.Line l, Buyback.Result whole)` | IF YOU CLOSED IT TODAY (CD6, board 2): the whole line at fair - worth, carried, the gain, against face - and, where the reverse auction takes something, what it books and the honest line. |
| 4559 | 9 | `private static String buybackHolderIcon(Buyback.Holder h)` | A holder's icon on the ticket (UX22): the bank's scales, the households' homes, the businesses' offices, the world's globe. |
| 4570 | 8 | `private HBox holderTaken(Buyback.Holder h, double face, double paid)` | One holder's line on the ticket (UX22): its icon in its colour and name, what was taken from it for what it is paid. |
| 4580 | 15 | `private Node ticketFigures(BookDesk.Line l)` | The ticket's figures (UX22, mockup 4): the line's four, then its yield, the yield it was sold at and its price; each cell marked for a bench. |
| 4597 | 13 | `private GridPane figureCells(List<String[]> cells)` | A row of equal cells, each a label over a figure over its note. |
| 4612 | 4 | `void closeTicket()` | The ticket's box open on the line is shut: the book with no ticket, where the page stands. |
| 4622 | 264 | `VBox ticketCard(Debt debt, boolean docked)` | A line's ticket (UX22, mockup 4): the line's page and Close it now as one card, in the dock's shape (PanelPieces.dockCard). |
| 4888 | 15 | `VBox booksCard(Debt debt, int month, BookDesk.Line l)` | THE NEXT SIX MONTHS ON THE BOOKS: Debt.booksAhead(6) - opening, interest, coupon, amortised, repaid (only when any is) and closing. |
| 4905 | 4 | `static Formats.Unit booksUnit(List<Debt.BooksMonth> ahead)` | The one unit the books' table takes (UX8): what its largest figure needs. |
| 4911 | 24 | `VBox holdersCard(Debt debt, BookDesk.Line l)` | WHO HOLDS IT: the holders bar and a line a holder with its face and its share. |
| 4937 | 8 | `static HBox holderLine(String who, String colour, String text)` | One holder's line: its swatch and name at the left, its face and its share at the right. |
| 4947 | 29 | `VBox salesCard(Debt debt, BookDesk.Line l)` | ITS SALES, AND ITS RISK: each sale as it was made, then its duration and the value of a point. |

### the desk's pictures (CD6) (lines 4977-5393)

| line | len | member | says |
|---:|---:|---|---|
| 4983 | 119 | **type** `abstract static class Drawn extends javafx.scene.layout.Pane` | A picture that draws itself again at whatever width it is given and a fixed height (BuybackLadder's way): the desk's curve and bars and a line's price path sit in half a page, at 900 px or at 1,480. |
| 4989 | 6 | `Drawn(double least, double first, double height)` _(in FinancesScreen.Drawn)_ |  |
| 4997 | 1 | `abstract void draw(double w)` _(in FinancesScreen.Drawn)_ | Everything in the picture, drawn at this width: the children have been cleared. |
| 5003 | 5 | `final boolean moved(Object...figures)` _(in FinancesScreen.Drawn)_ | Whether these figures are other than the ones the picture was last drawn on - compared by content, arrays and nested arrays included - and remembered: the first telling is always a move. |
| 5010 | 5 | `final void drawAgain()` _(in FinancesScreen.Drawn)_ | Everything drawn again, at the width it stands at (the first width before it has stood anywhere): its figures have moved. |
| 5016 | 9 | `protected void layoutChildren()` _(in FinancesScreen.Drawn)_ |  |
| 5027 | 13 | `final Label put(String text, double x, double y, double width, Pos align, String style)` _(in FinancesScreen.Drawn)_ | Words at a place, their top left at (x, y); in a box `width` wide, aligned, when width is above nothing. |
| 5042 | 1 | `static String wordsIn(String tone)` _(in FinancesScreen.Drawn)_ | The caption's words in a tone. |
| 5045 | 1 | `static String figureIn(String tone)` _(in FinancesScreen.Drawn)_ | A figure's, in a tone. |
| 5048 | 8 | `final javafx.scene.shape.Line stroke(double x1, double y1, double x2, double y2, String colour, double width, double...dash)` _(in FinancesScreen.Drawn)_ | A straight stroke. |
| 5058 | 5 | `static Tooltip tip(String text)` _(in FinancesScreen.Drawn)_ | A tooltip that shows at once. |
| 5065 | 3 | `static String tenorName(int months)` _(in FinancesScreen.Drawn)_ | A tenor as the axis writes it: "3m", "1y". |
| 5073 | 16 | `final void tenorAxis(int[] tenors, java.util.function.DoubleUnaryOperator x, double plotB)` _(in FinancesScreen.Drawn)_ | The tenors' axis along `plotB` (CD6): every tenor has its tick, and the labels claim room round ones first (a year, five, ten, thirty...), none within 26 px of another. |
| 5091 | 10 | `static double niceStep(double span, int ticks, double...steps)` _(in FinancesScreen.Drawn)_ | A round number to put the axis's steps on: the smallest of these that fits the span into `ticks` steps or fewer. |
| 5109 | 100 | **type** `static final class DeskCurve extends Drawn` | WHERE EACH LINE SITS ON THE CURVE (CD6, board 1): today's zero curve at the tenors, months across (to the square root, as the board draws it, so the short end has room) and the yield up; each line a dot at (months lef... |
| 5111 | 1 | **type** `record Dot(double months, double yield, String colour, boolean hollow, String tip, String name)` _(in FinancesScreen.DeskCurve)_ | One line on the curve: its months left, its yield, its colour, whether it is dollar paper (hollow), what its tooltip says, and its name beside the dot (null: none). |
| 5120 | 3 | `DeskCurve()` _(in FinancesScreen.DeskCurve)_ | The picture, its curve and dots to come from set() (Kept, KP5). |
| 5125 | 7 | `void set(int[] tenors, double[] zero, List<Dot> dots)` _(in FinancesScreen.DeskCurve)_ | Today's curve at its tenors and a dot a line: drawn again only when a figure moved. |
| 5133 | 6 | `private static boolean overlaps(double[] box, List<double[]> taken)` _(in FinancesScreen.DeskCurve)_ |  |
| 5140 | 68 | `void draw(double w)` _(in FinancesScreen.DeskCurve)_ |  |
| 5214 | 53 | **type** `static final class DeskBars extends Drawn` | AT FACE, CARRIED, AND WORTH TODAY (CD6, board 1): three bars on one scale, each stacked by kind in the kinds' colours with its total at its end, and what the book is worth marked across all three as a dashed line. |
| 5223 | 3 | `DeskBars()` _(in FinancesScreen.DeskBars)_ | The picture, its bars to come from set() (Kept, KP5). |
| 5228 | 7 | `void set(double[][] byKind, double worth, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.DeskBars)_ | The three bars by kind and what the book is worth: drawn again only when a figure moved. |
| 5236 | 30 | `void draw(double w)` _(in FinancesScreen.DeskBars)_ |  |
| 5273 | 120 | **type** `static final class PathChart extends Drawn` | ITS PRICE SINCE IT WAS SOLD (CD6, board 2): the price per 100 of face a month, in the money blue, and what the line is carried at per 100, muted and dashed, against a horizontal at 100, the axis in years. |
| 5280 | 3 | `PathChart()` _(in FinancesScreen.PathChart)_ | The picture, its two paths to come from set() (Kept, KP5). |
| 5285 | 7 | `void set(double[] price, double[] carried, int firstMonth)` _(in FinancesScreen.PathChart)_ | The price and what is carried, month by month from `firstMonth`: drawn again only when a figure moved. |
| 5294 | 4 | `private static boolean ticked(int month, int step)` _(in FinancesScreen.PathChart)_ | Whether a month carries a tick of this step: January's of the years it counts in, or the months it counts in. |
| 5299 | 82 | `void draw(double w)` _(in FinancesScreen.PathChart)_ |  |
| 5382 | 10 | `private void polyline(double[] values, java.util.function.IntToDoubleFunction x, java.util.function.DoubleUnaryOperator y, Stri...` _(in FinancesScreen.PathChart)_ |  |

### CLOSE IT NOW (CD4, 2026-10-23) (lines 5394-6158)

| line | len | member | says |
|---:|---:|---|---|
| 5489 | 9 | `static String holderColour(Buyback.Holder holder)` | The colour a holder has on the Close it now page: the same as on the card's holders bar. |
| 5500 | 9 | `static String holderName(Buyback.Holder holder)` | ...and its name. |
| 5511 | 9 | `static double perHundredFromWords(String typed)` | A most-to-pay typed: dollars for each 100 of face, "98.5" (a comma may stand for the point); NaN when it is not a number above nothing and under a thousand. |
| 5522 | 4 | `static String termWords(int months)` | A term of this many months in words, as the honest line names the rate: "6-month", "10-year", "7.5-year". |
| 5528 | 1 | `void openClose(Debt debt)` | Close it now on a piece (UX22): the book with this line's ticket open, which is where a line is closed now; the ticket's two boxes empty (everything on offer, no limit). |
| 5531 | 5 | `void prepareClose(Debt debt)` | Selects the same buyback ticket without opening a page: the console's other door (UX14). |
| 5538 | 3 | `private void setCloseBox(int which, String text)` | One of the two boxes set to this, or emptied, and the page drawn on it. |
| 5542 | 1 | `private void setCloseBox(int which, String text, Runnable redraw)` |  |
| 5545 | 14 | `private void setCloseBox(int which, String text, int epoch, Runnable redraw)` | ...the face set from figures of the money's `epoch`. |
| 5567 | 3 | `private javafx.scene.control.TextField closeBox(int which, String prompt)` | One of the Close it now page's boxes (1 the face, 2 the most to pay): the house's search box, its text kept on the screen as it is typed so a month's redraw puts it back, and the focus with it. |
| 5571 | 34 | `private javafx.scene.control.TextField closeBox(int which, String prompt, Runnable redraw)` |  |
| 5610 | 3 | `static String boxAmount(double thousands)` | A face as a box takes it back: whole dollars with commas ("1,250,000,000"), so a chip that fills the box says it exactly. |
| 5615 | 3 | `static String boxAmountDown(double thousands)` | A face as a box takes it back, rounded down to the whole dollar: what the cash pays must not be asked a dollar over (the cash chip's, UX22). |
| 5623 | 7 | `String bankBuybackWords(Game g, Debt debt, Buyback.Result q)` | What this buyback costs the commercial bank, in a line (ASH3, Ashbourne finding 13): the loss (or the gain) on the slices it gives up, struck against what its book carries them at, and its capital ratio before and aft... |
| 5636 | 9 | `String whyTheyDiffer(Buyback.Result q)` | Why the gain at the holders' asks is not the gain at fair, in a sentence (BB1, CD6-C ★1), from the quote's own figures: the offers taken are at fair, so the two agree (the over-fair figure rounds to no money, as gainO... |
| 5651 | 21 | `String closeWhyNot(Buyback.Result q, Debt debt, double offerable, double asked, double typedMax)` | Why a ticket takes nothing, in a sentence (null when it takes something): nothing on offer, nothing asked, a sale not yet settled that can only go whole, or a limit under the cheapest offer. |
| 5678 | 3 | `void closePage(VBox page, Runnable redraw, Runnable booked, boolean narrow)` | The buyback form on its own surface (the Close it now page of CD4 until UX22; the console's since UX14): one piece's ticket, its offers, the three comparisons and the journal, the honest line and, on a callable line, ... |
| 5682 | 220 | `private void closePage(VBox page, Runnable redraw, java.util.function.Consumer<Debt> booked, boolean narrow, double callWidth)` |  |
| 5904 | 8 | `HBox takenLine(String who, String colour, double face, double paid)` | One holder's line on the ticket: its swatch and name, what was taken from it, and what it is paid. |
| 5919 | 3 | `VBox callCard(LongTermBond bond)` | THE CALL (spec-city-debt.md 6.4, D22 to D24), on a callable line's page: from when it can be called, what it costs, the gain or loss against carrying value (carrying less the face), what it saves in present value and ... |
| 5923 | 47 | `private VBox callCard(LongTermBond bond, Runnable booked, double infoWidth)` |  |
| 5982 | 176 | **type** `static final class BuybackLadder extends javafx.scene.layout.Pane` | The reverse auction's offers, drawn (board 3): a row a slice, the cheapest first, the price for each 100 at the left and the slice's face after its bar; a colour a holder, the slice outlined and faintly filled as a gh... |
| 6004 | 1 | **type** `record Slice(Buyback.Holder holder, String price, String face, double length, double solid, String tip)` _(in FinancesScreen.BuybackLadder)_ | One slice as the picture reads it: who offers it, the price and the face as they are written, the bar's length and the solid part's (-1: none of it is taken) at PIXEL_QUANTUM, and the tooltip's words. |
| 6010 | 1 | **type** `record Reading(List<Slice> slices, String fair, int lastTaken, String stop, int lastWithin, String most)` _(in FinancesScreen.BuybackLadder)_ | Everything draw() reads of a quote at a width, at the resolution it is drawn at: the slices, the fair price as written, the last slice taken and the stop's name, the last slice at or under the most to pay and the line... |
| 6013 | 1 | `BuybackLadder()` _(in FinancesScreen.BuybackLadder)_ | The picture, its offers to come from set() (Kept, KP5: a kept ladder is told each month's quote and draws again only where it moved). |
| 6016 | 17 | `void set(Buyback.Result q, double maxPer100, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.BuybackLadder)_ | The quote to draw and the most to pay: drawn again, and its height set to its slices, only when what they read of it moved. |
| 6040 | 3 | `private static double snap(double pixels)` _(in FinancesScreen.BuybackLadder)_ | A length at the picture's resolution. |
| 6045 | 25 | `private Reading reading(Buyback.Result q, double maxPer100, double w)` _(in FinancesScreen.BuybackLadder)_ | What a quote reads as at a width: the figures draw() puts on the picture, as written and at pixel resolution. |
| 6071 | 5 | `protected void layoutChildren()` _(in FinancesScreen.BuybackLadder)_ |  |
| 6078 | 56 | `private void draw(double w)` _(in FinancesScreen.BuybackLadder)_ | The ladder at a width: everything in it, drawn again from the quote. |
| 6136 | 7 | `private void horizontal(double y, double right, String colour)` _(in FinancesScreen.BuybackLadder)_ | A dashed horizontal line across the plot at a height, in a colour. |
| 6145 | 12 | `private void label(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour)` _(in FinancesScreen.BuybackLadder)_ | A label: `x` is where the text starts, ends or centres by `align`, in a box `wide` pixels across (AuctionChart's). |

### BORROW'S WORDS AND ITS AUCTION (0.7.32; the page BorrowScreen's since (lines 6159-6286)

| line | len | member | says |
|---:|---:|---|---|
| 6226 | 9 | `static String dollarsInfo(String money)` | ...where the money borrowed is another of the eight (CD8): the same trade, said in that money. |
| 6237 | 5 | `static String whichMoneyInfo()` | IN WHICH MONEY's (i): what the figure under a money is, and what owing in it risks. |
| 6249 | 27 | `String lineNote(Borrowing.Ask ask)` | What the term's line is, in a sentence, under the columns (the board's bw-line): a bond sold into the line it reopens, or opening a new one; a bill, an amortizing bond, a floater or a linker is always its own. |

### the highest yield (CD2) (lines 6287-6297)

| line | len | member | says |
|---:|---:|---|---|
| 6294 | 3 | `List<Node> capControls(double fair)` | THE HIGHEST YIELD: fair + a point (the default), a yield the player types in per cent, or Fill it - the cap chips (CapChips), bound to the Borrow page's own cap. |

### the ask, typed (0.7.40) (lines 6298-6418)

| line | len | member | says |
|---:|---:|---|---|
| 6301 | 10 | `static String askTypedInfo()` | HOW MUCH's (i): what the box takes - the case rules - and what the buttons do. |
| 6313 | 5 | `static String askTypedInfo(String money)` | ...abroad in one of the eight's moneys (CD8): the same rules, the amount in that money, its mark ignored in front. |
| 6324 | 13 | `private static java.util.regex.Pattern askWords()` | A typed amount: an optional mark (D$, US$, $, or one of the eight's - €, ¥, £, CN¥, C$, A$, CHF - or what the page writes it with where that is the city's own sign, "EUR" or "euro"), digits (grouped by commas or not),... |
| 6339 | 14 | `static double askFromWords(String typed)` | The ask a typed amount sets, in the model's thousands (Money.toDollars()'s unit), by askTypedInfo()'s rules; NaN when it is not an amount. |
| 6355 | 12 | `void askBoxDrawn(javafx.scene.control.TextField box)` | The ask's box as the draw made it: the one a month landing puts the focus back in where the page was built anew under the typing. |
| 6369 | 4 | `static String askRefusal(String typed)` | What the box says under itself when an entry cannot be read. |
| 6375 | 8 | `static String abroadBlurb(Instrument kit, String money)` | ...and its (i): what paper abroad is, in the money it is asked in (CD8; the US$'s words are the ones it has always had). |
| 6385 | 7 | `static String totalWords(Instrument kit)` | The cost of the credit's label (CD5): a floater's is at today's dial, a linker's before any indexation; the rest, all in. |
| 6398 | 14 | `String settlesAt(Auction.Result r)` | What a sale settles at, in a line: a bill's yield and its price for 100; a bond's coupon, line and yield; the amortizing bond's one coupon; a floater's margin over the policy rate, reset monthly, and the coupon it mak... |
| 6414 | 4 | `static String tailTone(Auction.Result r)` | The tail's colour: none is good, some is amber, the highest yield reached is red. |

### the auction, shown (CD2) (lines 6419-6900)

| line | len | member | says |
|---:|---:|---|---|
| 6438 | 70 | `VBox auctionCard(Auction.Result r, String callWords, boolean narrow)` | THE AUCTION: the four bids against yield with the issue, fair and the highest yield drawn (AuctionChart), then the result line by line, and the bank's room. |
| 6510 | 3 | `HBox fillLine(String who, double face, double sold)` | One bidder's fill: its face, and its share of what was sold. |
| 6520 | 24 | `Node shortCard(Auction.Result r)` | THE RED CARD (the spec's section 7, board 4): a sale the bids would not cover. |
| 6551 | 35 | `List<Node> bankRoomRows(Auction.Result r)` | THE BANK'S ROOM, under the auction (what WHO BUYS IT's bar was, before CD2): its book, risk-weighted, against its room, with what the bank takes of this sale as a ghost; or why it bids nothing - failed, or no room. |
| 6600 | 228 | **type** `static final class AuctionChart extends Drawn` | The four bids against yield, drawn (board 4): the households, the firms, the world and the bank stacked from the foot, so the top edge is the four summed, over a yield axis from fair less a fifth of a point to the hig... |
| 6622 | 1 | **type** `private record Reading(List<Ink> ink)` _(in FinancesScreen.AuctionChart)_ | AU1: equality and painting consume these same values, never a Result's bookkeeping or a bidder's identity. |
| 6623 | 1 | **type** `private interface Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 6623 | 1 | `void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Ink)_ |  |
| 6624 | 9 | **type** `private record Stroke(double x1, double y1, double x2, double y2, String colour, double width, List<Double>...` _(in FinancesScreen.AuctionChart)_ |  |
| 6625 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Stroke)_ |  |
| 6633 | 9 | **type** `private record Band(List<Double> points, String colour) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 6634 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Band)_ |  |
| 6642 | 9 | **type** `private record Total(List<Double> points) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 6643 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Total)_ |  |
| 6651 | 3 | **type** `private record Words(String text, double left, double top, javafx.geometry.Pos align, double wide, String c...` _(in FinancesScreen.AuctionChart)_ |  |
| 6652 | 1 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Words)_ |  |
| 6654 | 8 | **type** `private record StopDot(double x, double y) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 6655 | 6 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.StopDot)_ |  |
| 6671 | 1 | `private static double path(double v)` _(in FinancesScreen.AuctionChart)_ | A shape's coordinate on the grid of 1/PATH_GRID pixel, the finest the rasterizer places an edge at: JavaFX's shape peers keep floats, finer than Marlin reads, so a float's own rounding is no picture's change and must ... |
| 6673 | 3 | `private static Stroke line(double x1, double y1, double x2, double y2, String colour, double width, Double...dash)` _(in FinancesScreen.AuctionChart)_ |  |
| 6677 | 4 | `private static Words words(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour)` _(in FinancesScreen.AuctionChart)_ |  |
| 6683 | 6 | `AuctionChart()` _(in FinancesScreen.AuctionChart)_ | The picture, its sale to come from set() (Kept, KP5). |
| 6691 | 11 | `void set(Auction.Result r, Auction.Bidders bidders, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.AuctionChart)_ | Keep the latest inputs for resize; repaint only changed draw commands, and refresh tooltip-only words independently. |
| 6704 | 7 | `void draw(double w)` _(in FinancesScreen.AuctionChart)_ | A resize prepares again from the latest inputs; set() and draw() consume the identical representation at any one width. |
| 6713 | 6 | `static double[] yieldRange(Auction.Result r)` _(in FinancesScreen.AuctionChart)_ | The yields a sale's axis runs over, {from, to}: fair less a fifth of a point to the stop (Fill it) or the highest yield plus half a point, at least a hundredth wide. |
| 6721 | 3 | `static double heightOf(double amount, double face)` _(in FinancesScreen.AuctionChart)_ | The y, in pixels from the chart's top, an amount stands at against the face: divided by the face before the fixed scale, so 0, half and one have invariant positions, avoiding scale-induced dust in label layout's doubles. |
| 6725 | 89 | `private Reading prepare(double w)` _(in FinancesScreen.AuctionChart)_ |  |
| 6816 | 11 | `private void label(Words words)` _(in FinancesScreen.AuctionChart)_ | The label's exact words and double-precision layout, already prepared for comparison, in its alignment's room. |
| 6830 | 12 | `HBox foreignDoor()` | The door marked do not open, outlined in red. |
| 6854 | 5 | `void showForeignDefaultMenu()` | Asking twice, with the bill written out: "Finances › Default abroad" (0.7.32, the spec's D14), two equal cards in the same type, "Keep paying" first. |
| 6861 | 34 | `void drawForeignDefault()` | The default page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. |

### THE BOND MARKET (0.7.12; redrawn 0.7.32; the Bank's third place since UX22) (lines 6901-7333)

| line | len | member | says |
|---:|---:|---|---|
| 6922 | 3 | `static String per100(double price)` | A bond's price, per 100 of face. |
| 6950 | 16 | `Node holdersBar(double[] held, double band, boolean key)` | A holders bar over five amounts, each keyed when `key` is set. |
| 6974 | 39 | `void bondMarketPage(VBox page)` | The page of the Bank's third place (UX22): who holds the bonds, who issues them, a box to find one and the month; a bond picked has its book docked beside the panel, or drawn in a column of the page laid wide, under t... |
| 7015 | 1 | `private void bondsAgain()` | The page redrawn where it stands: the Bank's third place is the only page that draws the bond market (UX22), so a box typed in or a fold opened redraws the Bank. |
| 7018 | 3 | `private VBox bondFold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold of the bond market's page, kept on this screen's set of open ones and redrawing the Bank. |
| 7023 | 1 | `CorporateBond pickedBond()` | The bond picked, whose book is docked: null with none picked, or when the one picked is gone (a bond repaid or written off closes its book). |
| 7026 | 5 | `void closeBondBook()` | The bond's book closed: nothing picked, nothing asked for. |
| 7037 | 33 | `VBox bondBookCard(CorporateBond b, boolean docked)` | A bond's book as a card (UX22): its figures at the head, its coupon and dates, the depth and who holds it. |
| 7081 | 8 | `private javafx.scene.control.TextField bondBox(double wide, java.util.function.Supplier<SheetTable.Sheet> found)` | The box a bond is found with; Enter opens the first of those it has found (`found`: the table it is over). |
| 7091 | 16 | `private VBox issuesCard(Game g)` | EVERY ISSUE as a table (UX11, mockup 3): a business a row that opens to its bonds, or every bond by its date, found by a word, the market's totals under them. |
| 7109 | 4 | `private void foldRow(String key)` | A row that opens pressed: open, or shut again. |
| 7115 | 5 | `void openBondBook(int id)` | A bond's book opened from a table. |
| 7125 | 13 | `private VBox issuersCard(Game g, BondMarket market)` | THE LARGEST ISSUERS in the panel, and the way to the whole table. |
| 7139 | 22 | `private HBox issuerRow(BondMarket.Issuer is)` |  |
| 7163 | 27 | `VBox bondMonthCard(BondMarket market)` | THIS MONTH on the bond market: sold, coupons, repaid, written off, and the last issue. |
| 7192 | 14 | `VBox orderBooksCard(BondMarket market)` | THE ORDER BOOKS, last month: offered for sale, how much of it sold, and how many sellers waited. |
| 7220 | 18 | `private VBox pickCard(Game g, CorporateBond b)` | FIND A BOND: a box and a table to pick one from (UX11; twelve chips of 173 until then), the one picked on show in the panel when it is the panel (b is null with none). |
| 7243 | 27 | `Node depthChart(OrderBook book, CorporateBond b, int month, boolean docked)` | The book's depth: a row a price level, the asks over the bids, best nearest the middle; bids drawn leftward, asks rightward, face as length. |
| 7272 | 27 | `Node depthRow(OrderBook.Level l, boolean bid, double most, CorporateBond b, int month, boolean docked)` | One price level of the depth chart. |
| 7301 | 32 | `Node levelGrids(OrderBook book, CorporateBond b, int month)` | The old page's bid and ask tables, in the fold. |

### THE CITY'S FUND (0.7.14; redrawn 0.7.32; its own class since 0.7.39) (lines 7334-7347)

### THE DEBT RESULT (lines 7348-7443)

| line | len | member | says |
|---:|---:|---|---|
| 7367 | 6 | `void showDebtResultMenu(DebtQuote quote, boolean foreign, String money, String summary, String moved)` | Shows the terms the player just agreed to: the quote booked as a receipt, and the ladder with it on the books; or what the booking said when nothing was booked. |
| 7375 | 68 | `void drawDebtResult(DebtQuote quote, boolean foreign, String money, String summary, String moved)` | The receipt itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. |

