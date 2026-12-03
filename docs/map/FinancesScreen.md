# FinancesScreen.java - 6,696 lines · 309 methods · 114 constants · interface

`ham/citybuildersim/ui/FinancesScreen.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (638), [Kept](Kept.md) (399), [DebtManager](DebtManager.md) (71), [Money](Money.md) (54), [CityCalendar](CityCalendar.md) (45), [Debt](Debt.md) (42), [Game](Game.md) (31), [CityNeeds](CityNeeds.md) (30), [Buyback](Buyback.md) (27), [Auction](Auction.md) (24), [PanelPieces](PanelPieces.md) (20), [BookDesk](BookDesk.md) (20), [Rollover](Rollover.md) (19), [Icons](Icons.md) (18), [FinanceFigures](FinanceFigures.md) (18), [ForeignAccounts](ForeignAccounts.md) (18), [CorporateBond](CorporateBond.md) (15), [OrderBook](OrderBook.md) (15), [Formats](Formats.md) (14), [BondMarket](BondMarket.md) (11), [FundScreen](FundScreen.md) (10), [Pieces](Pieces.md) (10), [HistoryScreen](HistoryScreen.md) (10), [TimeChart](TimeChart.md) (10), [SheetTable](SheetTable.md) (10), [LongTermBond](LongTermBond.md) (9), [CallTree](CallTree.md) (9), [Bank](Bank.md) (8), [FloatingRateNote](FloatingRateNote.md) (7), [Ladder](Ladder.md) (7)... and 29 more

**Used by (22):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildScreen](BuildScreen.md), [CapChips](CapChips.md), [CentralBankScreen](CentralBankScreen.md), [ConsoleBench](ConsoleBench.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [Settings](Settings.md), [SummaryScreen](SummaryScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 111 | FINANCES |
| 277 | · the floating-rate note and the inflation-linked bond on the screens (CD5, spec-city-debt.md 2.4, 2.5, 5.4 and 7) |
| 788 | · THE FIVE FIGURES (0.7.32; four until then) |
| 987 | · THE ALERT BANDS (0.7.32): the hub's standing warnings, as one red line |
| 1062 | · the screen's own pieces |
| 1107 | · the city's paper in any of the eight moneys (CD8): the mark, the words and the figure of the money a piece is written in |
| 1350 | THE HUB (0.7.32) |
| 1378 | · when it falls due |
| 1558 | · next due |
| 1655 | · the two settings |
| 1657 | · ROLLING WHAT FALLS DUE (0.7.13) |
| 1841 | · WHEN THE BANK FAILS (0.7.14) |
| 1931 | · the six areas |
| 2070 | THE POSITION (0.7.32) |
| 2279 | DEBT SERVICE (0.7.32) |
| 2433 | HOME AND ABROAD (0.7.32) |
| 2554 | YOUR RATE, TAKEN APART (0.7.32; the curve first since CD6, 2026-10-23) |
| 3133 | THE BOOK (0.7.32; a desk since CD6, 2026-10-23) |
| 3205 | · the books (CD3) |
| 3661 | · a line's page (CD6, board 2) |
| 4046 | · the desk's pictures (CD6) |
| 4460 | CLOSE IT NOW (CD4, 2026-10-23) |
| 5226 | BORROW'S WORDS AND ITS AUCTION (0.7.32; the page BorrowScreen's since |
| 5354 | · the highest yield (CD2) |
| 5365 | · the ask, typed (0.7.40) |
| 5486 | · the auction, shown (CD2) |
| 5963 | MONEY (0.7.0; redrawn 0.7.32) |
| 6198 | THE BOND MARKET (0.7.12; redrawn 0.7.32) |
| 6587 | THE CITY'S FUND (0.7.14; redrawn 0.7.32; its own class since 0.7.39) |
| 6601 | THE DEBT RESULT |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 143 | `FinancesScreen.FINANCE_HOME` | `"Overview"` | The page an area opens on when none is named: the first of any area's pages that is called this. |
| 147 | `FinancesScreen.AREAS` | `{ "The position", "The book", "Borrow", "Money", "The bond market", "The city...` | The six areas, in the hub's order. |
| 150 | `FinancesScreen.POSITION_PAGES` | `{ "Overview", "Debt service", "Home & abroad", "Your rate" }` | The position's four pages (0.7.32: "The ladder" became the hub's hero). |
| 152 | `FinancesScreen.POSITION_ICONS` | `{ Icons.OVERVIEW, Icons.COIN, Icons.TRADE, Icons.POLICY }` | ...and their icons on the chips. |
| 159 | `FinancesScreen.BOOK_PAGES` | `{ "Every piece" }` | The book is one page since 0.7.32, a desk of lines since CD6. |
| 161 | `FinancesScreen.CLOSE_PAGE` | `"Close it now"` | The page Close it now opens on, under The book (CD4): one piece's reverse auction, its ticket, its ladder and its call. |
| 163 | `FinancesScreen.BORROW_PAGES` | `{ "At home", "Abroad" }` | Borrow's two pages, one screen's switch since UX15: the city's own paper at home, and the world's money abroad. |
| 165 | `FinancesScreen.BORROW_ICONS` | `{ Icons.HOMES, Icons.TRADE }` | ...and their icons. |
| 167 | `FinancesScreen.MONEY_PAGES` | `{ "Money" }` | The central bank's books and the money supply, on one page (0.7.0). |
| 169 | `FinancesScreen.BOND_PAGES` | `{ "Every issue", "A bond's book" }` | The businesses' bonds: every issue, and one bond's order book (0.7.12). |
| 171 | `FinancesScreen.BOND_ICONS` | `{ Icons.REPORTS, Icons.PAPER }` | ...and their icons on the chips. |
| 173 | `FinancesScreen.FUND_PAGES` | `FundScreen.PAGES` | The city's fund as a brokerage (0.7.39; "Holdings" and "By hand" from 0.7.14): FundScreen's four pages. |
| 175 | `FinancesScreen.FUND_ICONS` | `FundScreen.ICONS` | ...and their icons on the chips. |
| 239 | `FinancesScreen.INSTRUMENTS` | `{ new Instrument("Note", "Bills", "BILL", ShortTermTBill.TERMS, "months", "So...` | The five kinds of paper the city sells, in the board's tile order: bills, bonds, the amortizing bond (CD2), then the floating-rate note and the inflation-linked bond (CD5, spec-city-debt.md 2.4 and 2.5). |
| 310 | `FinancesScreen.KIND_NAMES` | `{ "Bills", "Amortizing bonds", "Bonds" }` | The ladder's three kinds, in DebtManager.LADDER_KINDS' order, as the key and a tooltip say them. |
| 398 | `FinancesScreen.LADDER` | `"#ladder", RESCUE = "#rescue"` | The hub's scroll targets: the ladder card and the rescue card. |
| 401 | `FinancesScreen.FRAME_CHROME` | `232` | How much of the stage the fixed frame takes above the page's scroller - the head, the five figures with THE RATE's change, the pages, and their gaps - until the frame is laid out and its own height is read (0.7.32; Go... |
| 404 | `FinancesScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - GovernmentScreen's, for the same... |
| 701 | `FinancesScreen.BOUND_TO_FRAME` | `"finances.frame", BOUND_TO_SCROLLER = "finances.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 723 | `FinancesScreen.HEAD_INFO` | `"What the city owes, when it falls due, and what it does when it does." + "Fi...` | The tab's (i): what the hub is, in a breath. |
| 729 | `FinancesScreen.AREA_INFO` | `{ "What the city holds, what it owes, and why the rate is the rate: the balan...` | Each area's (i), in AREAS' order: the landing's blurbs until 0.7.32 (the spec's T2), with what the card shows. |
| 753 | `FinancesScreen.DOORS` | `List.of(new Door("The position", "The position", null, Icons.FINANCES, Palett...` | The hub's seven doors, in the brief's order (UX11): the six areas, Borrow's two pages a door each. |
| 1039 | `FinancesScreen.RESOLVE_INFO` | `"Resolving it costs the hole and the capital to reopen it.Its owners lose " +...` | What resolving a failed bank does (the spec's T41). |
| 1381 | `FinancesScreen.LADDER_INFO` | `"Every payment the city's paper still asks, coupons and principal together, "...` | The ladder's (i): the spec's T12, and why a column is a calendar year. |
| 1391 | `FinancesScreen.NOTHING_DUE` | `"The city owes nothing, so nothing falls due.The Borrow page is where that " ...` | The ladder with nothing on it (the spec's T11). |
| 1395 | `FinancesScreen.WALL_WORDS` | `"more than half a year of revenue - a city meets a wall like that by " + "ref...` | A wall on the ladder (the spec's T13), in the heaviest year's tooltip. |
| 1400 | `FinancesScreen.LATER_BREAK` | `2` | How many times the tallest year "later" may be before it is drawn broken (0.7.34): past it, on one scale, the twelve would be slivers. |
| 1403 | `FinancesScreen.LATER_CAP` | `1.2` | ...and how tall a broken "later" stands, in tallest years: a little above the tallest, so it still reads as the most. |
| 1426 | `FinancesScreen.LADDER_NARROW` | `150` | How high the ladder stands in the panel (UX11). |
| 1675 | `FinancesScreen.ROLLOVER_CHIPS` | `{ "By hand", "Same structure", Rollover.BILL_MONTHS + "-month bills" }` | The rollover's three settings as chips, in Rollover.Mode's order. |
| 1678 | `FinancesScreen.ROLLOVER_LINES` | `{ "Nothing automatic: what falls due is paid from the cash, and what it can't...` | Each setting's one line (the spec's T35). |
| 1686 | `FinancesScreen.ROLLOVER_TIPS` | `{ "Nothing automatic: what falls due is paid out of the treasury's cash, and ...` | ...and each in full, on its chip (the old block's sentences). |
| 1697 | `FinancesScreen.ROLLOVER_INFO` | `"By hand, nothing is automatic: what falls due is paid out of the treasury's ...` | The rollover's (i): the three settings, the central bank's own roll (T36) and the new paper's size (T39). |
| 1717 | `FinancesScreen.ROLLOVER_CAP_TITLE` | `"THE HIGHEST YIELD IT WILL TAKE"` | The rollover's cap block: its caption, and its (i), which says what the cap is and what a short sale does (D28, D29). |
| 1718 | `FinancesScreen.ROLLOVER_CAP_INFO` | `"The most the rollover will pay to sell what it refinances: fair plus a " + "...` |  |
| 1850 | `FinancesScreen.RESCUE_CHIPS` | `{ "Automatic", "Wait for my button" }` | The rescue's two settings as chips, in TreasuryFund.RescueMode's order. |
| 1853 | `FinancesScreen.RESCUE_LINES` | `{ "The month it fails, the city resolves it and it reopens.", "It stays froze...` | Each setting's one line (the spec's T40). |
| 1859 | `FinancesScreen.RESCUE_INFO` | `"Automatic: the month the bank fails, the city resolves it - its owners lose ...` | The rescue's (i): both settings in full (the old block's T40). |
| 2068 | `FinancesScreen.DOOR` | `"finances.door"` | The key in a hub door's properties for its name, for a bench to find it by. |
| 2095 | `FinancesScreen.BALANCE_INFO` | `"A negative net position is not by itself a problem - a city that borrows to ...` | THE BALANCE's (i): the spec's T7. |
| 2104 | `FinancesScreen.PAPER_VALUES_INFO` | `"The same paper three ways.Its face is what falls due.What the books " + "car...` | The line under THE BALANCE's bars: three readings of the same paper. |
| 2197 | `FinancesScreen.ECONOMY_NAME_NARROW` | `112` | How wide a name of AGAINST THE ECONOMY's rows is in the panel: "A year of revenue" in one line, a longer one in two. |
| 2302 | `FinancesScreen.SERVICE_WORDS` | `{ "comfortable", "felt", "constrained" }` | The band words, by CityNeeds.serviceLevel(). |
| 2305 | `FinancesScreen.SERVICE_INFO` | `"What the city pays its lenders against what it collects, because a lender is...` | The gauge's (i): the spec's T15 and T17, on two marks. |
| 2356 | `FinancesScreen.LAST_MONTH_INFO` | `"Only the interest is an expense; the principal is a balance-sheet movement."...` | LAST MONTH's (i): the spec's T14. |
| 2364 | `FinancesScreen.UPLIFT_INFO` | `"A linked bond's principal follows the price index, and the books catch up wi...` | The inflation uplift line's (i) on LAST MONTH (CD5, spec-city-debt.md 5.4). |
| 2412 | `FinancesScreen.FOREIGN_INFO` | `"Foreign paper is repaid in somebody else's money, and the only way the city ...` | FOREIGN's (i): the spec's T16. |
| 2443 | `FinancesScreen.HOLDERS_INFO` | `"Domestic paper is bought at home, so its coupon is income at home and none o...` | WHO HOLDS IT's (i): the spec's T19 and T29. |
| 2498 | `FinancesScreen.DOLLAR_INFO` | `"Owed in dollars, which do not move; worth in the city's money whatever the "...` | THE DOLLAR DEBT's (i): the spec's T20, both ways. |
| 2530 | `FinancesScreen.BEHIND_INFO` | `"Reserves are the city's dollars.Import cover is how many months of imports "...` | WHAT IS BEHIND IT's (i): the spec's T21 and T22, as the model reads cover (ForeignAccounts.COMFORTABLE_COVER). |
| 2714 | `FinancesScreen.CURVE_INFO` | `"Each point is what the city pays to borrow for that term: the zero rate.The ...` | THE CITY'S CURVE's (i): the spec's T24, and what each line on the chart is (CD6, board 5). |
| 2834 | `FinancesScreen.CurveChart.LEFT` | `46, RIGHT = 14, TOP = 18, FOOT = 26` |  |
| 2922 | `FinancesScreen.EXPECT_INFO` | `"The dial the market expects, month by month, is the path the whole curve is ...` | WHAT THE MARKET EXPECTS THE DIAL TO DO's (i): the path the curve is built on (CD6, board 5, note A). |
| 2932 | `FinancesScreen.LEAN` | `.0005` | The gap under which two rates are the same to the eye in the page's sentences: a twentieth of a point. |
| 3003 | `FinancesScreen.PARTS_INFO` | `"The ten-year zero rate is the sum of its parts, to rounding: the dial the ma...` | THE 10-YEAR RATE's (i): what the bar is made of. |
| 3045 | `FinancesScreen.REAL_INFO` | `"A linked bond pays a real coupon on a principal that grows with the price in...` | REAL RATES's (i): what the two lines are and what the dots are. |
| 3201 | `FinancesScreen.NOTE_INFO` | `"No coupon.The lender's return was the discount, taken out of the proceeds at...` | A bill's (i): the spec's T28. |
| 3208 | `FinancesScreen.CARRIED_INFO` | `"What the books hold the piece at, and the rate they charge it at.It starts "...` | The "carried · effective" line on a line's page: its (i). |
| 3215 | `FinancesScreen.LINKED_BOOKS_INFO` | `"What the books hold the piece at, and the rate they charge it at.The books "...` | The same line on an inflation-linked bond's card (CD6): its rate is a real rate. |
| 3222 | `FinancesScreen.PREMIUM_INFO` | `"Buying a piece back pays its holders what it is worth today.Under its face, ...` | A price against face, in words (the spec's T33, D16). |
| 3229 | `FinancesScreen.CALLABLE_INFO` | `"The city sold this line with the right to call it: from its first call date ...` | A callable line's (i) on its card (CD4, spec-city-debt.md 2.6 and 6.4). |
| 3234 | `FinancesScreen.FLOATING_INFO` | `"The coupon is the policy rate plus the margin the sale fixed, a twelfth of i...` | A floating-rate note's coupon line's (i) on its card (CD5, spec-city-debt.md 2.4). |
| 3241 | `FinancesScreen.INDEXED_INFO` | `"The real coupon is paid every month on the principal as the price index has ...` | An inflation-linked bond's coupon line's (i) on its card (CD5, spec-city-debt.md 2.5). |
| 3248 | `FinancesScreen.WORTH_CALLING_INFO` | `"The present value the call would save: what this line's remaining payments "...` | "Worth calling"'s (i) (D24). |
| 3254 | `FinancesScreen.DESK_CURVE_INFO` | `"Today's zero curve is the line: what the city pays to borrow for each term.E...` | THE CURVE card's (i) (CD6, board 1): what the dots are and what is left off. |
| 3366 | `FinancesScreen.BOOK_KIND_NAMES` | `{ "bills", "amortizing bonds", "bonds", "floating-rate notes", "inflation-lin...` | The kinds of paper as the desk names them, in DebtManager.BOOK_KINDS' order. |
| 3472 | `FinancesScreen.NEAREST` | `6` | How many of the book's lines the panel names. |
| 3577 | `FinancesScreen.ACROSS_TABLE` | `"finances.table", TABLE_ACROSS = "finances.across"` | The keys a scroller keeps the table it holds under, and a table the scroller that holds it (acrossWhenNarrow()). |
| 3688 | `FinancesScreen.LINE_PRICE_INFO` | `"The price is the market's: what the line's remaining payments are worth on "...` | THE PRICE card's (i): board 2, note A. |
| 3704 | `FinancesScreen.LINE_BOOKS_INFO` | `"The books in full: what the line is carried at when the month opens, the " +...` | THE NEXT SIX MONTHS' (i): board 2, note C. |
| 3711 | `FinancesScreen.LINE_SALES_INFO` | `"Each sale into the line: when, how much face, what it raised, the price it "...` | ITS SALES, AND ITS RISK's (i). |
| 3717 | `FinancesScreen.LINE_PAGE` | `"A line"` | The name of a line's page, under The book: no chip's, open while its line is on the books (lineOpenNow()). |
| 3944 | `FinancesScreen.THREE_NARROW` | `1000` | The width under which a line's page stacks its three cards (CD6): the books' table, then the other two side by side. |
| 3947 | `FinancesScreen.THREE_CARDS` | `"finances.three"` | The key a line's page keeps its three cards under on their grid, for the width listener to arrange (linePage()). |
| 4182 | `FinancesScreen.DeskCurve.H` | `232, LEFT = 46, RIGHT = 14, TOP = 12, FOOT = 26` |  |
| 4284 | `FinancesScreen.DeskBars.H` | `158, LEFT = 84, RIGHT = 76, TOP = 26, ROW = 42, BAR = 26` |  |
| 4285 | `FinancesScreen.DeskBars.ROWS` | `{ "at face", "carried", "worth today" }` |  |
| 4343 | `FinancesScreen.PathChart.H` | `212, LEFT = 40, RIGHT = 16, TOP = 14, FOOT = 26` |  |
| 4520 | `FinancesScreen.CLOSE_BOOKS_INFO` | `"The auction pays each holder its own ask, so what the books would show is th...` | WHAT THIS BUYBACK WOULD BOOK's (i): BB1, CD6-C ★1. |
| 4526 | `FinancesScreen.CLOSE_INFO` | `"Closing a piece early is a reverse auction, not one price.Name the face you ...` | THE TICKET's (i): the spec's 6.2. |
| 4535 | `FinancesScreen.OFFERS_INFO` | `"Each bar is one slice a holder offers: its length is the slice's face, the n...` | THE OFFERS' (i). |
| 4541 | `FinancesScreen.COMPARE_INFO` | `"One buyback, read three ways.Against carrying value is the figure the books ...` | THE THREE COMPARISONS' (i): the spec's 6.3. |
| 4549 | `FinancesScreen.CALL_INFO` | `"From its first call date the city can pay every holder 100 for each 100 of f...` | THE CALL's (i): the spec's 6.4 and D22 to D24. |
| 4681 | `FinancesScreen.CLOSE_SHOWN` | `"finances.closeShown"` | The key a Close it now box keeps the text the page was last drawn on under, for its focus listener (closeBox()). |
| 5051 | `FinancesScreen.BuybackLadder.LEFT` | `74, FACE_ROOM = 76, MARKS = 134, TOP = 26, FOOT = 10, FIRST_W = 720, LEAST_W ...` | The margins, in pixels: the prices at the left; at the right the room for a slice's face (FACE_ROOM) and for the marks' names (MARKS). |
| 5065 | `FinancesScreen.BuybackLadder.PIXEL_QUANTUM` | `.25` | The finest a length is drawn at, in pixels: a bar a fraction of a quarter pixel different is the same bar. |
| 5244 | `FinancesScreen.TERMS_INFO` | `"Each column is today's fair yield for this paper at that term: what the curv...` | The terms' (i): the spec's T55, on the auction's fair yield (CD2). |
| 5254 | `FinancesScreen.CAP_INFO` | `"The most the city will pay to sell this: fair plus a point, a yield you name...` | THE HIGHEST YIELD's (i): the spec's 4.1 and 4.3 in two sentences. |
| 5262 | `FinancesScreen.LOTS_INFO` | `"Each kind's lot follows this month's price level, rounded down to 1, 2 or 5 ...` | The ask's (i): the spec's T56. |
| 5268 | `FinancesScreen.NO_ASK` | `"Ask for something and the quote appears here - at home the auction itself, r...` | The quote's empty state: the spec's T57. |
| 5273 | `FinancesScreen.PROCEEDS_INFO` | `"A bill's ask is the cash it should raise.Its face rounds up to lots large " ...` | What the ask is: the spec's T58 (a bill's ask is the cash; a bond's is the face). |
| 5278 | `FinancesScreen.BUYERS_INFO` | `"Each bidder bids by the rule it follows elsewhere in the game.The households...` | Who bids: the spec's T61 and 4.2 (CD2). |
| 5288 | `FinancesScreen.DOLLARS_INFO` | `"Spending it leaves a dollar debt with nothing behind it, and the next " + "d...` | Where the dollars go: the spec's T62. |
| 5345 | `FinancesScreen.CALLABLE_SALE_INFO` | `"A bond of ten years or more can be sold callable: from its first call date "...` | The CALLABLE switch's (i) (CD4, spec-city-debt.md 2.6 and D22 to D24). |
| 5489 | `FinancesScreen.STOP_INFO` | `"The one yield at which the bids first cover the issue - never under fair, ne...` | STOPS AT's (i): the stop and the tail (the spec's 4.3). |
| 5494 | `FinancesScreen.COVER_INFO` | `"What was bid up to your highest yield, each bidder counted at most the issue...` | BIDS' (i): the cover. |
| 5669 | `FinancesScreen.AuctionChart.WHO_COLOURS` | `{ Palette.PEOPLE, Palette.BUSINESS, Palette.ORE, Palette.MONEY }` | The bidders' colours in Auction.Fill's order, as the holders' bar has them. |
| 5671 | `FinancesScreen.AuctionChart.WHO` | `{ "households", "the firms", "the world", "the bank" }` | ...and their names, in the same order. |
| 5673 | `FinancesScreen.AuctionChart.H` | `240, LEFT = 62, RIGHT = 16, TOP = 16, FOOT = 26, FIRST_W = 720, LEAST_W = 420` | Its height and its margins, in pixels; the width it is first drawn at, and the least it is drawn at. |
| 5675 | `FinancesScreen.AuctionChart.SAMPLES` | `60` | How many yields the bids are read at across the axis. |
| 5677 | `FinancesScreen.AuctionChart.PATH_GRID` | `256` | How many positions a pixel is divided into for a shape's path: 256, the horizontal subpixel positions Marlin, JavaFX's shape rasterizer, places an edge at (prism.marlin.subPixel_log2_X, 8). |
| 5679 | `FinancesScreen.AuctionChart.FACE_AT_TOP` | `1.4` | The share of the face the chart's top stands at: the plot runs from nothing to this many faces. |
| 5911 | `FinancesScreen.DEFAULT_INFO` | `"Walking away from every dollar the city owes abroad.The gain is immediate an...` | The default page's (i). |
| 6106 | `FinancesScreen.M2_INFO` | `"M2 is the bank's deposits - the households', the businesses' and the world's...` | M2's (i): the spec's T69. |
| 6218 | `FinancesScreen.NO_BONDS` | `"None outstanding.A business sells a bond when the book would take it for no ...` | No bond outstanding: the spec's T70. |
| 6223 | `FinancesScreen.PRICES_INFO` | `"The price is per 100 of face, at the last trade on its book; * where it has ...` | The prices' (i): the spec's T71. |
| 6228 | `FinancesScreen.BOOKS_INFO` | `"Everybody posts buy and sell orders at prices, and an order fills only when ...` | The order books' (i): the spec's T74. |
| 6236 | `FinancesScreen.BOND_HOLDERS` | `{ "households", "the bank", "companies", "the world", "the city's fund" }` | The bonds' holders, in a bar's order: the households, the bank, the companies, the world, the city's fund. |
| 6238 | `FinancesScreen.BOND_HOLDER_COLOURS` | `{ Palette.PEOPLE, Palette.MONEY, Palette.BUSINESS, Palette.ORE, Palette.MONEY...` | ...and their colours on it. |
| 6288 | `FinancesScreen.EVERY_BOND` | `"bonds:each"` | The key under which every bond is a row of its own, by when it falls due. |
| 6291 | `FinancesScreen.ISSUES_BY` | `{ "By business", "By due date" }` | How the issues are laid, as the switch has them. |
| 6335 | `FinancesScreen.ISSUERS_NAMED` | `6` | How many of the market's businesses the panel names. |
| 6424 | `FinancesScreen.DEPTH_INFO` | `"What rests on the book after the month's step: a bid under every ask, since ...` | A bond's book's (i): the spec's T75, T77 and T78. |
| 6473 | `FinancesScreen.PICKS` | `10, PICKS_NARROW = 6` | How many bonds the picker lists before a word is typed, and how many the panel lists of those a word finds. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 61 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 74 | `final FundScreen fundScreen` | The city's fund's pages and a security's (0.7.39): the area is drawn by its own class. |
| 77 | `final FinancesPanel panel` | The frame round these pages in the panel (UX11): their figures and tabs, the column they are drawn in, the hub's doors. |
| 83 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). |
| 141 | `String financeArea` | Which area is open; null is the hub. |
| 144 | `String financePage` |  |
| 324 | `String borrowType` | what the borrow screen is currently asking for: the page and the ticket over the map read and set the same fields (BorrowScreen.ask()) |
| 325 | `int borrowTerm` |  |
| 326 | `double borrowAsk` |  |
| 327 | `boolean borrowHold` |  |
| 329 | `boolean borrowAbroad` | Whether it is asked abroad (UX15): the page's, "Abroad" or "At home", and the ticket's own switch. |
| 331 | `boolean borrowMore` | Whether the page's rarer settings (More) stand open. |
| 337 | `String borrowMoney` | The money the paper abroad is asked in (CD8, Jerus 2026-10-23): the code of one of WorldMoneys.EIGHT, the US$ by default; kept through the clock's redraw like borrowAsk, and read as the US$ again on the page when the ... |
| 344 | `boolean borrowCallable` | Whether the bond is asked callable (CD4, spec-city-debt.md 2.6): off by default, kept through the clock's redraw like borrowAsk, and in force only where it can be - a home bond of ten years or more (Borrowing.callable... |
| 350 | `Auction.Cap borrowCap` | The highest yield the sale will take (CD2, spec-city-debt.md 4.1): fair plus a point by default, a yield the player names, or Fill it. |
| 352 | `private final CapChips borrowChips` | The Borrow page's cap chips and their yield box (CapChips), and the rollover card's own: each keeps its typing through a month's redraw. |
| 353 | `private final CapChips rolloverChips` |  |
| 355 | `final BorrowScreen borrowScreen` | The borrow screen (UX15): the page Borrow opens on and the pieces the ticket over the map is drawn from. |
| 357 | `String askTyped` | What is typed in the ask's box and not yet set (0.7.40), kept through a month's redraw; null while the box is empty. |
| 359 | `double askTypedOver` | ...the ask it was typed over: a step, a preset or an issue that moves the ask drops it. |
| 361 | `String askRefused` | What the last entry that could not be read says, under the box until the ask is next set; null for none. |
| 363 | `javafx.scene.control.TextField askField` | The ask's box, and whether it had the focus when the page was last redrawn - a month landing rebuilds it under the typing (FundScreen's search box). |
| 364 | `private boolean askTyping` |  |
| 367 | `Debt closing` | The piece the Close it now page is on (CD4), by identity: the page is open while it is on the books. |
| 369 | `String closeFaceText` | What is typed in the Close it now page's two boxes and not yet drawn on (CD4), kept through a month's redraw: the face to buy back, and the most to pay per 100. |
| 371 | `javafx.scene.control.TextField closeFaceField, closeMaxField` | The two boxes, and which had the focus when the page was last redrawn (0 neither, 1 the face, 2 the most to pay) - a month landing rebuilds them under the typing. |
| 372 | `private int closeTyping` |  |
| 379 | `final java.util.Set<String> open` | What is standing open - a "details" fold, by key. |
| 382 | `private Object scrollTarget` | Where the page is to be scrolled to once it is drawn: LADDER or RESCUE on the hub, a piece of paper or a calendar year on The book; null for the top. |
| 385 | `int bookYear` | The calendar year whose lines the panel's book lists (0: the nearest to fall due), and whether it lists every line from it on. |
| 386 | `boolean bookOn` |  |
| 389 | `private boolean wasNarrow` | Whether the page's last draw was the panel's: one laid wide after it scrolls its table to the year the panel listed. |
| 392 | `private final java.util.Map<Object, Node> targets` | The nodes a door on this tab can scroll to, by the same keys, as the page draws them. |
| 395 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 995 | `static Runnable bandsRead` | Bench observation of the moment a draw reads its alert bands, null during ordinary play (KBQ1's receipt). |
| 2836 | `private int[] axis` |  |
| 2837 | `private List<Series> series` |  |
| 2838 | `private List<Dot> dots` |  |
| 2839 | `private final double height` |  |
| 3720 | `Debt lineOpen` | The line a line's page is open on (CD6), by identity; null while none has been. |
| 3723 | `boolean closeFromLine` | Whether Close it now was opened from the line's page, so its back door returns there. |
| 4053 | `private final double first` |  |
| 4054 | `private double drawnAt` |  |
| 4056 | `private Object[] told` | The figures it was last told (Kept, KP5): a picture on a kept page is told each month's by set(), and draws again only where they moved. |
| 4184 | `private int[] tenors` |  |
| 4185 | `private double[] zero` |  |
| 4186 | `private List<Dot> dots` |  |
| 4287 | `private double[][] byKind` |  |
| 4288 | `private double worth` |  |
| 4289 | `private java.util.function.DoubleFunction<String> money` |  |
| 4345 | `private double[] price` |  |
| 4346 | `private int firstMonth` |  |
| 5053 | `private Buyback.Result q` |  |
| 5054 | `private double maxPer100` |  |
| 5055 | `private java.util.function.DoubleFunction<String> money` |  |
| 5057 | `private double row` | A row's pitch, and the width it is drawn at now (0 before the first). |
| 5058 | `private double drawnAt` |  |
| 5060 | `private boolean told` | Whether it has been told a quote (Kept, KP5). |
| 5062 | `private Reading drawn` | What the picture on show was drawn from: only a quote that reads differently draws it again (FB2, KL1). |
| 5681 | `private Auction.Result r` |  |
| 5682 | `private Auction.Bidders bidders` |  |
| 5683 | `private java.util.function.DoubleFunction<String> money` |  |
| 5684 | `private Reading picture` |  |
| 5685 | `private double pictureWidth` |  |
| 5686 | `private final Tooltip stopTip` |  |
| 6285 | `String bondAsked` | The words the bond market's boxes were asked for: a bond by its issuer, its number, its year (UX11). |
| 6421 | `int bookBondId` | The bond whose book is open, by its number; the largest one when it has gone. |
| 6599 | `double fundAsk` | What the player's hand is asking to pay into the fund or draw out of it, on Rules & cash (FundScreen.moveCard()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 6639 | **type** `final class FinancesScreen` | The Finances tab: what the city owes and when it falls due, what its paper costs and who holds it, why its money costs what it does, every piece and what it would cost to retire, borrowing at home and abroad, the mone... |
| 63 | 9 | `FinancesScreen(UserInterface ui)` |  |
| 80 | 1 | `boolean narrow()` | Whether the page is drawn in the panel rather than on the wide sheet (UX11): the frame's to say, asked at each draw. |
| 86 | 3 | `void forget()` | Every node is made new at the next draw - the pictures on the pages with them: another city opened (UserInterface.anotherCity()). |
| 91 | 19 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing is asked, typed or being closed, no line or book of the last city's is open, and the fund's page is its own. |

### FINANCES (lines 111-276)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 11 | `static String[] pagesOf(String area)` | An area's pages, by its name; the position's for a name it does not know. |
| 191 | 10 | `static String[] iconsOf(String area)` | ...and their icons on the chips. |
| 223 | 3 | **type** `record Instrument(String key, String name, String short_, int[] terms, String unit, String blurb, String co...` | One kind of paper the city can sell. |

### the floating-rate note and the inflation-linked bond on the screens (CD5, spec-city-debt.md 2.4, 2.5, 5.4 and 7) (lines 277-787)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 4 | `static String marginWords(double margin)` | A floater's margin over the policy rate in words (CD5): "policy + 18 bp", "policy − 15 bp", "policy flat" under half a basis point either way. |
| 294 | 3 | `static String dialPlusMargin(double dial, double margin)` | A floater's coupon laid out as it is made (CD5): "3.00% + 0.18%", the dial it follows and the margin over it; "3.00% − 0.15%" for a margin below nothing. |
| 299 | 4 | `static Instrument instrument(String key)` | An instrument by its key; the bond for a key it does not know. |
| 305 | 3 | `static String instrumentColour(String type)` | A kind's colour on the ladder, by Debt.getType(): DebtManager.LADDER_KINDS in Palette.LADDER's three. |
| 313 | 9 | `static String kindTag(String type)` | A piece's kind as its tag says it, by Debt.getType(): the keys are the model's, the words are the board's. |
| 415 | 1 | `void open(String area, String page, Object anchor)` | The tab opened on an area and a page (0.7.32, the spec's D17): the hub when `area` is null, an area's first page when `page` is not one of its own, and with `anchor` - LADDER or RESCUE on the hub, a piece of paper (a ... |
| 418 | 1 | `void openYear(int year, boolean on)` | ...the book opened on a year of the ladder (UX11): that calendar year's lines, or with `on` every line from it on. |
| 420 | 15 | `private void open(String area, String page, Object anchor, boolean on)` |  |
| 441 | 3 | `private void toTop()` | The page on show scrolled to its top (KP5): a chip or a door picked draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page the pick names may be... |
| 445 | 43 | `void showFinanceMenu()` |  |
| 494 | 1 | **type** `private record PageKey(String area, String page, Object open, boolean narrow)` | What a page is, for the kept scope it is drawn in (KP5): the area, the page, and what is open on it - the piece a line's page or Close it now is on, a security of the fund. |
| 502 | 61 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the hub, or the area's page `financePage` names, on wha... |
| 565 | 27 | `private void pageInto(VBox p, List<CityNeeds.Need> all)` | The page on show, drawn into a column: the panel's or the wide sheet's (UX11). |
| 594 | 21 | `List<FinanceFigures.Fig> figures(List<CityNeeds.Need> all)` | The figures at the head of the page on show (UX11): one list, the panel's row and the wide sheet's strip. |
| 617 | 7 | `Runnable doorOf(FinanceFigures.Fig f)` | Where a figure's click goes, or null: the page it names, the treasury's walk, the ladder. |
| 626 | 15 | `HBox figureBar(List<FinanceFigures.Fig> figs)` | A page's figures as the wide sheet's strip (UX11; the five common to every page until then). |
| 643 | 9 | `String[] openCrumb()` | What is open under the area on show, for the path line, outermost first (UX11): the page a security was opened from and the security; a line of the book, and Close it now under it. |
| 654 | 12 | `Runnable crumbDoor(int i)` | ...and where the one at `i` of them goes. |
| 668 | 1 | `String pageInfo()` | What the page on show is, for its (i). |
| 671 | 1 | `void overTheYears()` | The debt and the rate over the years, in City History. |
| 674 | 25 | `void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (GovernmentScreen's, 0.7.31). |
| 704 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 717 | 4 | `void showOnHub(String target)` | On the hub, scroll to `target` where it is; anywhere else, the hub opened on it. |
| 744 | 4 | `static String areaInfo(String area)` | An area's (i) by its name. |
| 750 | 1 | **type** `record Door(String name, String area, String page, String icon, String tint, String info)` | One of the hub's doors (UX11): its name, the area and the page it opens, its icon, the icon's colour, and what is behind it. |
| 767 | 4 | `HBox head()` | The wide sheet's head: the page's own name with the money blue's swatch and its (i), and at its right the debt and the rate over the years, in City History. |
| 773 | 14 | `static Label backDoor(String text, Runnable go)` | A door back: "‹ Finances", in the accent, underlined under the pointer (Pieces.door()'s, pointing the other way). |

### THE FIVE FIGURES (0.7.32; four until then) (lines 788-986)

| line | len | member | says |
|---:|---:|---|---|
| 805 | 1 | **type** `record Kpi(String label, String value, String note, String tone, String where, String alarm)` | One of the five figures, worked out without drawing it: its label, its figure, its note, its colour, where its click goes, and the red line under it (null: none). |
| 811 | 8 | `String couponNote()` | What is said of the coupon, here and on Borrow's strip. |
| 821 | 62 | `List<Kpi> kpis(List<CityNeeds.Need> all)` | The five figures (pure: the probe reads them as the strip shows them). |
| 885 | 4 | `static String treasuryTone(List<CityNeeds.Need> all)` | TREASURY's colour: NEEDS YOU's, wherever the figure stands. |
| 891 | 3 | `static String owedTone(List<CityNeeds.Need> all)` | OWED's colour: red when the market has priced the city out. |
| 895 | 28 | `HBox vitals(List<CityNeeds.Need> all)` |  |
| 925 | 25 | `void withSpark(VBox cell, String series, String change)` | A limit cell with a year of a History series as a sparkline at the right of its figure, and a line under the note when `change` is not null (GovernmentScreen.withSpark()'s shape). |
| 952 | 13 | `String rateChange()` | YOUR RATE's move on last month, from History's last two points: "▲ 0.01 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). |
| 967 | 7 | `Debt soonest()` | The piece that falls due soonest, or null with nothing owed. |
| 976 | 4 | `static String urgency(int monthsOff)` | A maturity's colour, by how many months off it is: red inside FALLS DUE's line (NEEDS YOU's), amber inside FALLS_DUE_SOON_MONTHS, the headings' ink after. |
| 982 | 4 | `static int needLevel(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | NEEDS YOU's level for a kind: 0 green, 1 amber, 2 red, -1 not measured. |

### THE ALERT BANDS (0.7.32): the hub's standing warnings, as one red line (lines 987-1061)

| line | len | member | says |
|---:|---:|---|---|
| 997 | 40 | `List<Node> alertBands()` |  |
| 1044 | 17 | `static HBox alertBand(String line, String whole, Node door)` | One alert band: a red ground, the alert icon, one line, its (i), and a door at the right (null: none). |

### the screen's own pieces (lines 1062-1106)

| line | len | member | says |
|---:|---:|---|---|
| 1065 | 1 | `String sym()` | The city's sign, for the tab's prose. |
| 1068 | 1 | `String d(double thousands)` | Local money: "$2.4M", "−$725k". |
| 1071 | 1 | `String dFull(double thousands)` | ...the same since UX8, as Money.moneyFull() is. |
| 1074 | 1 | `String signedD(double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 1082 | 4 | **type** `record Gain(String money, String percent, String tone)` | What closing a line (or the book) would book, as the screen writes it (CD6, Jerus 2026-10-23: "show green or red, and a % value and dollar value"): the money with its sign, the share of the carrying value with its sig... |
| 1084 | 1 | `String both()` _(in FinancesScreen.Gain)_ | "+$5.1M · +33.8%", "−$725k · −4.2%", or just "$0". |
| 1088 | 8 | `Gain gainOf(double gain, double share)` | `gain` (carried less worth, thousands) and its `share` of the carrying value (the model's ifClosedNowShare()) written and coloured: see Gain. |
| 1098 | 5 | `HBox gainLine(String label, Gain gain, String info)` | A line of a card whose figure is a gain or a loss: the words at the left, the figure bold and in its colour at the right, an (i) after the words when `info` is not null. |
| 1105 | 1 | `String perUsd(double rate)` | An exchange rate with its unit, as the land office writes it: "$0.7035 per US$" (the spec's B10). |

### the city's paper in any of the eight moneys (CD8): the mark, the words and the figure of the money a piece is written in (lines 1107-1349)

| line | len | member | says |
|---:|---:|---|---|
| 1110 | 4 | `static String markOf(String code)` | The mark a figure in one of the eight's moneys is written with, by code: "US$", "€", "¥", "CHF " (ForeignAccounts.markOf()). |
| 1116 | 1 | `static String pieceMark(Debt debt)` | The mark of the money a piece is written in. |
| 1119 | 1 | `static String inMoney(String code, double thousands)` | A figure in the model's thousands in one of the eight's moneys: "US$2.4M" (Money.usd() to the letter), "€2.4M", "¥310M". |
| 1122 | 1 | `static String inPiece(Debt debt, double thousands)` | ...in the money a piece is written in. |
| 1125 | 1 | `static java.util.function.DoubleFunction<String> figuresIn(String code)` | inMoney() as a function, for the formatter a card hands its figures to. |
| 1128 | 3 | `static String pieceTag(Debt debt)` | What a tag says of a piece's money and kind: "US$ BOND" abroad in dollars, "€ BOND" in euros, "BOND" at home. |
| 1133 | 4 | `static String moneyWords(String code)` | A money in the words that follow "in": "dollars" for the US$, as the screen has always said it, then "euros", "yen", "Canadian dollars" (ForeignAccounts.MONEY_PLURAL). |
| 1139 | 4 | `static String paperWord(String code)` | A money's paper, lower case: "dollar paper" for the US$, as the screen has always said it, then "euro paper", "yen paper", "Canadian dollar paper". |
| 1145 | 1 | `static String upFirst(String words)` | ...a sentence's first letter in capitals. |
| 1148 | 1 | `String perMoney(String code, double rate)` | An exchange rate with its unit for any of the eight: "$1.0731 per €", "$0.7035 per US$" (perUsd() to the letter). |
| 1151 | 1 | `static String pc(double share)` | A share as a whole per cent: "58%". |
| 1154 | 1 | `static String pc1(double share)` | ...to one place: "1.5%". |
| 1157 | 1 | `static String pts(double rate)` | Points of a rate, signed: "+0.02 pts". |
| 1160 | 1 | `static String pct3(double rate)` | A yield to three places, as an auction stops: "3.602%". |
| 1163 | 1 | `static String bp(double rate)` | A tail in basis points: "28 bp". |
| 1166 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 1171 | 7 | `static Label wordsStyled(String text, String style)` | Words that wrap, in a style of their own (KP2b: a piece's name, strong): made so, not made as words and set again. |
| 1180 | 8 | `static Label words(String text, double size, String tone, boolean hand)` | ...with the hand when it is a door (KP2b: made so, not made without it and given it after). |
| 1190 | 6 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 1198 | 9 | `static HBox caption(String text, String info)` | A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. |
| 1209 | 9 | `static HBox caption(String text, String info, Node right)` | ...with words at its right. |
| 1220 | 3 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 14. |
| 1225 | 7 | `static VBox cardOn(String style, Node...rows)` | ...in a style of its own (KP2b: the alarm's, the raised one): made so, not made in the plain style and set again. |
| 1234 | 3 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour - red when the card is in alarm. |
| 1239 | 4 | `static String cardStyle(String ground, String edge)` | ...on a ground of its own: the PINNED card of a page's raised one (Your rate's, CD6). |
| 1245 | 3 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1250 | 9 | `static HBox cardLine(String label, String value, String tone, double size)` | ...its figure at a size of its own (KP2b: a gain's, bolder than the words), made so and not set again. |
| 1261 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1268 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1273 | 1 | `static Label line(String text)` | A plain line of words in a card, wrapping. |
| 1276 | 1 | `static Label muted(String text)` | ...muted. |
| 1279 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width (the spec's D10). |
| 1287 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1293 | 8 | `static GridPane pair(Node left, Node right)` | Two nodes side by side in equal columns, each as tall as the taller. |
| 1303 | 3 | `Region two(Node left, Node right)` | Two cards side by side on the wide sheet, and one under the other in the panel (UX11). |
| 1308 | 3 | `static HBox swatch(String colour, String name, boolean ghost)` | A key's entry: a swatch and a name, the swatch outlined when `ghost`. |
| 1313 | 3 | `static Segment seg(double amount, String colour, String tip)` | A stretch of a segment bar with its tooltip. |
| 1318 | 3 | `static Segment ghost(double amount, String colour, String label, String tip)` | ...hollow: what would be there, or what is not. |
| 1323 | 5 | `static javafx.scene.layout.FlowPane keyRow(Node...entries)` | A row of a key: entries with a gap, wrapping. |
| 1330 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its areas and pages, at its top (GovernmentScreen.openPolicy()'s). |
| 1343 | 6 | `void openTrade(String area, String page)` | Trade, on the page an area names: "The currency" and "The reserves" were Trade's areas until 0.7.35 and are its pages now - TradeScreen reads tradeArea as the page, so `page` is overwritten. |

### THE HUB (0.7.32) (lines 1350-1377)

| line | len | member | says |
|---:|---:|---|---|
| 1366 | 11 | `void hubPage(VBox page, List<CityNeeds.Need> all)` |  |

### when it falls due (lines 1378-1557)

| line | len | member | says |
|---:|---:|---|---|
| 1405 | 19 | `VBox ladderCard()` |  |
| 1447 | 28 | `Pieces.Columns ladderChart(DebtManager.Ladder ladder, String extraColour, String extraName, double height)` | The ladder as columns (Pieces.columns()): a column a calendar year, each kind's payments stacked from the foot - notes, serial bonds, term loans, Palette.LADDER's three - the part owed in dollars striped down its edge... |
| 1477 | 5 | `static double tallestYear(DebtManager.Ladder ladder)` | The tallest of the twelve years' columns, a proposed issue's ghost included. |
| 1484 | 4 | `static boolean laterBroken(DebtManager.Ladder ladder)` | Whether "later" is drawn broken (0.7.34): more than LATER_BREAK times the tallest year. |
| 1490 | 5 | `static double ladderScale(DebtManager.Ladder ladder)` | The ladder's scale: the tallest column - or, "later" broken, LATER_CAP tallest years, so the years fill the height. |
| 1497 | 11 | `List<Segment> rungParts(DebtManager.Rung r, String extraColour)` | A rung's segments, foot first: each kind at home, then its dollar part striped; then a proposed issue's, as a ghost. |
| 1510 | 16 | `String rungTip(DebtManager.Rung r, double revenueYear, String extraName)` | A column's tooltip: "2210 · D$579.0M: bonds D$579.0M, D$563.3M of it in dollars · 30% of a year's take" (the spec's section 3). |
| 1528 | 29 | `HBox ladderKey(DebtManager.Ladder ladder, String extraColour, String extraName)` | The ladder's key: only the kinds drawn, "in dollars" when any is, the proposed issue's ghost; at the right, everything still to pay. |

### next due (lines 1558-1654)

| line | len | member | says |
|---:|---:|---|---|
| 1575 | 36 | `VBox nextDueCard()` | NEXT DUE: the next five pieces to fall due, beside the ladder (0.7.32; a card at the top of the hub from 0.7.24, the window's foot until then). |
| 1613 | 28 | `HBox nextDueRow(Debt debt, int month)` | One piece on NEXT DUE: its amount in its urgency, its kind's tag and its date; a click opens the line's page (CD6). |
| 1643 | 11 | `String fellDueWords()` | What fell due at the last press, for the month after it (the spec's section 5): "D$272.0M fell due · rolled", off the rollover's record or, by hand, the principal the treasury repaid; null when nothing did. |

### the two settings (lines 1655-1656)

### ROLLING WHAT FALLS DUE (0.7.13) (lines 1657-1840)

| line | len | member | says |
|---:|---:|---|---|
| 1728 | 7 | `static String rolloverCapWords(Rollover.Mode mode)` | The line under the rollover's chips: what the cap is for, and what a short sale does (D29); by hand, that nothing is sold for you. |
| 1737 | 3 | `double rolloverFair()` | What the rollover's "at …" chip starts from: the 10-year bond's fair yield today, since the rollover sells many papers and has no one fair. |
| 1741 | 3 | `VBox rolloverCard()` |  |
| 1746 | 37 | `VBox rolloverCard(CapChips chips, Runnable redraw, boolean narrow)` | The same rollover choice over the map (UX14), with its surface's own cap controls and redraw. |
| 1785 | 25 | `String planWords(Rollover.Plan plan)` | NEXT MONTH in one line (the spec's T37): what falls due and where each part of it goes - the bar's parts in words, so the bar needs no key. |
| 1812 | 14 | `String surplusWords(Rollover.Plan plan)` | NEXT MONTH's (i): the year's surplus and what is used of it, and the central bank's part (the old block's lines). |
| 1832 | 8 | `String lastRollWords()` | The last rollover, in a muted line (the spec's T38), or null when none has run: dated by the month what it rolled fell due in - the month after the press it ran at, Rollover.getLastMonth(). |

### WHEN THE BANK FAILS (0.7.14) (lines 1841-1930)

| line | len | member | says |
|---:|---:|---|---|
| 1866 | 43 | `VBox rescueCard()` |  |
| 1911 | 11 | `String settingsWords()` | The rollover and the rescue, as Borrow and the fund's Rules & cash (its Holdings until 0.7.39) point at them (the spec's D3): "What falls due rolls as the same structure; a failed bank is resolved automatically." |
| 1924 | 6 | `HBox settingsPointer()` | ...as a line with its door to the hub's two cards. |

### the six areas (lines 1931-2069)

| line | len | member | says |
|---:|---:|---|---|
| 1934 | 1 | **type** `record AreaCard(String area, String figure, String line, String lineTone, String chip)` | One area's card, worked out without drawing it: its figure, its line and the line's colour, and an amber chip (null: none). |
| 1937 | 41 | `List<AreaCard> areaWords()` | The seven doors' figures, in DOORS' order (pure: the check reads them as the cards show them). |
| 1979 | 12 | `GridPane areaCards()` |  |
| 1993 | 34 | `Node areaBar(int i)` | Each door's thin bar: the credit band, the principal by kind, the bank's room, what is owed abroad of it all, M2's parts, the bonds' holders, the fund's shares against its aim. |
| 2029 | 25 | `VBox areaCard(Door door, AreaCard w, Node bar)` | One door as a card (the spec's section 3 A.3): its icon and (i), its name, its figure, its line, its chip, its bar; hover lights its edge, a click opens it. |
| 2056 | 10 | `void doorLook(VBox c, Door door)` | A door's card or tile: its ground, the edge the pointer lights, and the page a click opens. |

### THE POSITION (0.7.32) (lines 2070-2278)

| line | len | member | says |
|---:|---:|---|---|
| 2086 | 7 | `void positionPage(VBox page, List<CityNeeds.Need> all)` |  |
| 2110 | 44 | `VBox balanceCard()` | THE BALANCE: the cash against what is owed, two bars on one scale, and the net position (the spec's section 3 B). |
| 2156 | 28 | `VBox creditBandCard()` | THE CREDIT BAND: the rate on the band from what a spotless city pays to what a hopeless one does, its parts the floor and the two measures (the spec's T8 cut: the band labels its ends). |
| 2186 | 9 | `String economyInfo(double ratio)` | AGAINST THE ECONOMY's (i): the spec's T9, rewritten from the market's own measure (B4). |
| 2200 | 42 | `VBox economyCard()` | AGAINST THE ECONOMY: the debt, a year of its coupon and a year of revenue, each a share of a year's output, on one scale. |
| 2244 | 34 | `VBox owedChartCard()` | OWED AND YOUR RATE: City History's public debt and borrowing rate on two axes, the borrowing decisions as flags (the spec's section 5). |

### DEBT SERVICE (0.7.32) (lines 2279-2432)

| line | len | member | says |
|---:|---:|---|---|
| 2294 | 6 | `void debtServicePage(VBox page)` |  |
| 2318 | 36 | `Node serviceCard()` | WHAT THE PAPER ASKS, AGAINST THE TAKE: the gauge on the three bands with its two marks, and the key to them. |
| 2371 | 39 | `VBox lastMonthCard()` | LAST MONTH: the interest on the city's paper (the coupon paid and the discount wearing off), and the principal that fell due at the last press split as the rollover booked it. |
| 2417 | 15 | `VBox foreignCard()` | FOREIGN: a year of the dollar paper's service on a bar of a year of exports, red only when the world has shut its window. |

### HOME AND ABROAD (0.7.32) (lines 2433-2553)

| line | len | member | says |
|---:|---:|---|---|
| 2457 | 20 | `void homeAndAbroadPage(VBox page)` |  |
| 2479 | 17 | `VBox holdersCard(double all)` | WHO HOLDS IT: the households, the bank, the central bank, the businesses (CD2, slice 4) and the world, one bar, each with its amount and share. |
| 2504 | 4 | `static String abroadInfo()` | ...and once the city owes in another of the eight (CD8): the same card, every money counted in US$. |
| 2510 | 18 | `VBox dollarDebtCard()` | THE DOLLAR DEBT: dollars times the rate is the local figure; what the currency did to it last month as a chip. |
| 2537 | 16 | `VBox behindCard()` | WHAT IS BEHIND IT: the reserves, and the import cover on a year's bar with the model's comfortable line. |

### YOUR RATE, TAKEN APART (0.7.32; the curve first since CD6, 2026-10-23) (lines 2554-3132)

| line | len | member | says |
|---:|---:|---|---|
| 2604 | 20 | `void yourRatePage(VBox page)` |  |
| 2626 | 17 | `static GridPane wideAndNarrow(Node left, Node right)` | Two cards in the page's wide and narrow columns, two thirds and one third, each as tall as the taller. |
| 2645 | 15 | `String floorInfo()` | The floor's (i): the spec's T23, rewritten (B13), and the central bank's share (0.7.15). |
| 2662 | 39 | `VBox builtUpCard()` | YOUR RATE, BUILT UP: the floor and the two measures on the band from nothing to the ceiling, the dial and the city's rate marked, then each part with what moves it. |
| 2703 | 9 | `static VBox rateCell(String name, String value, String moves, Node door, String colour)` | One part of the rate: its swatch and name, its figure, what moves it, and its door. |
| 2727 | 45 | `VBox curveCard()` | THE CITY'S CURVE: today's zero rates by maturity, a year ago and two years ago, the world's for dollar paper and the dial the market expects, with each line named under it. |
| 2774 | 5 | `static Label captionWords(String text)` | A caption-sized muted line of words that does not wrap: an entry of a key. |
| 2781 | 18 | `static HBox lineKey(String colour, double width, double[] dash, String name)` | A key's entry for a line: a short stroke in the line's colour, width and dash, and its name. |
| 2801 | 16 | `static HBox dotKey(String colour, String name)` | A key's entry for a dot off the lines: a dot in the colour, as the chart draws it, and its name. |
| 2824 | 96 | **type** `static final class CurveChart extends Drawn` | Lines on the curve's chart (CD6, board 5), months across to the square root as the desk's curve draws them, so the two curve pictures are one family: any number of series, each at its own months with its own colour, w... |
| 2829 | 1 | **type** `record Series(String name, int[] months, double[] values, String colour, double width, double[] dash, Strin...` _(in FinancesScreen.CurveChart)_ | One line: its name (a tooltip's), the months each value is at, the values, its colour, its width, its dash (empty: solid), its name at its end (null: none), and whether each of its points is marked with a dot. |
| 2832 | 1 | **type** `record Dot(double months, double value, String colour, String tip)` _(in FinancesScreen.CurveChart)_ | A mark off the lines: months, value, colour and what its tooltip says. |
| 2842 | 4 | `CurveChart(double height)` _(in FinancesScreen.CurveChart)_ | A chart `height` px tall, with its lines to come from set() (Kept, KP5: a kept chart is told each month's lines and draws again only where they moved). |
| 2848 | 13 | `void set(int[] axis, List<Series> series, List<Dot> dots)` _(in FinancesScreen.CurveChart)_ | The chart of these lines on an axis that ends at the last of `axis`' tenors: drawn again only when a figure of them moved. |
| 2862 | 57 | `void draw(double w)` _(in FinancesScreen.CurveChart)_ |  |
| 2935 | 19 | `VBox expectCard()` | WHAT THE MARKET EXPECTS THE DIAL TO DO: the dial, the rule, and where the market expects the dial in a year, in five and at last, and what that says. |
| 2959 | 25 | `static String expectWords(DebtManager l, double credibility)` | The board's flag in the game's words: which way the rule and the path lean, and that the inflation the city expects settles off the target by as much as credibility falls short. |
| 2986 | 7 | `static String beliefWords(DebtManager l, double credibility)` | The belief sentence: where the city expects inflation to settle, and why it is off the target when it is (pure of drawing; the model's figures). |
| 2995 | 6 | `static VBox flag(String text, String ground)` | A note on a card: words on a ground a step off the card's, with an edge. |
| 3009 | 27 | `VBox partsCard()` | THE 10-YEAR RATE, TAKEN APART: a bar of its parts, a line each and the total, with the thirty-year point's sentence under it. |
| 3038 | 5 | `static HBox partLine(String colour, boolean ghost, String label, String value)` | One part of the rate: its swatch (outlined when it is what is taken off), its words and its figure. |
| 3052 | 43 | `VBox realCard()` | REAL RATES, AND THE INFLATION THE MARKET PRICES: by maturity from a year out, the real rate a linked bond would sell at and the inflation priced, the target across, a dot a linked line on the book. |
| 3097 | 6 | `static String measuresInfo()` | WHAT EACH MEASURE HAS USED's (i): the spec's T25. |
| 3105 | 15 | `VBox measuresCard()` | WHAT EACH MEASURE HAS USED: how much of its worst case each of the two measures has used, and a default's scar abroad. |
| 3122 | 10 | `static VBox stressRow(String label, double stress)` | One measure: its name, a bar of how much of its worst case it has used, and the share. |

### THE BOOK (0.7.32; a desk since CD6, 2026-10-23) (lines 3133-3204)

| line | len | member | says |
|---:|---:|---|---|
| 3187 | 12 | `String bookInfo()` | The book's (i): the spec's T32 and T34. |

### the books (CD3) (lines 3205-3660)

| line | len | member | says |
|---:|---:|---|---|
| 3261 | 7 | `static String deskBarsInfo()` | THE THREE BARS' (i): the board's paragraph. |
| 3270 | 6 | `static String gainInfo()` | The (i) beside a gain or a loss on a line's page (CD6, Jerus 2026-10-23): what the colours mean. |
| 3278 | 6 | `static String exchangeInfo()` | The (i) beside the D$'s move since a dollar piece was sold, on the desk's card and a line's page (CD7): what the figure and its colours mean. |
| 3286 | 8 | `static String deskInfo()` | THE DESK's (i): the two readings under the table. |
| 3303 | 29 | `void bookPage(VBox page)` | THE BOOK, AS A DESK (CD6, spec-city-debt.md section 7, board 1): the book's six figures, where each line sits on today's curve, the book at face, carried and worth in bars, and every line a row by when it falls due - ... |
| 3338 | 17 | `static GridPane figureStrip(String[][] cells)` | Figures in the strip's look (CD6): a label, a figure and a note in each of equal columns on the strip's ground, a hairline between. |
| 3357 | 7 | `static String bookKindColour(String type)` | A kind's colour on the desk (CD6): the ladder's three for the bills, the amortizing bonds and the bonds, and a floater's and a linker's of their own, which the ladder folds into the bonds. |
| 3369 | 4 | `static int bookKindOf(String type)` | A type's place in DebtManager.BOOK_KINDS; a type that is none of them is a term loan's (the manager's own reading). |
| 3375 | 9 | `static List<Node> kindKey(boolean[] present)` | The kinds a key names: a swatch for each kind that is in `present`, in the kinds' colours. |
| 3386 | 34 | `VBox deskCurveCard(BookDesk desk, DebtManager ledger)` | WHERE EACH LINE SITS ON THE CURVE: today's zero curve at DebtManager.CURVE_TENORS, a dot a line at (months left, yield). |
| 3422 | 27 | `VBox deskBarsCard(BookDesk desk)` | AT FACE, CARRIED, AND WORTH TODAY: three bars on one scale, each stacked by kind, and what the book is worth across all three. |
| 3451 | 4 | `static boolean holdsDollars(BookDesk desk)` | CD7: whether the book holds any dollar paper (a foreign line): the desk's exchange column and the card's exchange lines show only then. |
| 3457 | 13 | `VBox deskCard(BookDesk desk)` | EVERY LINE: the book's table (FinanceSheets.book(), UX11), a row a line by when it falls due; a click on a row opens the line's page, and the ladder's columns and NEXT DUE scroll to its row. |
| 3478 | 35 | `VBox nearestCard(BookDesk desk)` | THE NEAREST: the book's first lines to fall due, in the panel - their names, what is left of them, their face, and what closing each would book -, and the way to the whole table (UX11). |
| 3514 | 31 | `private HBox nearestRow(BookDesk.Line l)` |  |
| 3551 | 24 | `static Node acrossWhenNarrow(javafx.scene.layout.Region table)` | A table that scrolls across when the window is narrower than it, and fills the card when it is wider. |
| 3580 | 9 | `private static void fitAcross(Object scroller)` | The scroller told the height its table laid out at, and room for its bar when the table is wider than it (the pair as the last draw left it). |
| 3591 | 8 | `static List<Segment> holderParts(BookDesk.Line l)` | A line's holders as shares of its face, in the holders bar's colours: the households, the bank, the central bank, the businesses and the world. |
| 3605 | 9 | `static String couponWords(double coupon)` | A coupon in eighths of a point, the way a bond is quoted: 0.035 is "3½%", 0.04125 "4⅛%", 0.00125 "⅛%". |
| 3625 | 22 | `static String pieceName(Debt debt)` | A piece's name in words (CD2): a bond at home is its line, "3½% Jan 2211" - its coupon in eighths and the month and year it falls due, as a treasury names a line -; a bill "6-month bill"; an amortizing bond "20-year a... |
| 3649 | 11 | `Node holdersBar(Debt debt)` | Who holds a piece, one bar (the card's, and the Close it now page's): the households, the bank, the central bank, the businesses and the world; "held abroad" for a dollar piece. |

### a line's page (CD6, board 2) (lines 3661-4045)

| line | len | member | says |
|---:|---:|---|---|
| 3695 | 7 | `static String lineCloseInfo()` | IF YOU CLOSED IT TODAY's (i): board 2, note B. |
| 3726 | 4 | `boolean lineOpenNow()` | True while a line's page is open on a line that is still on the books; else the book is drawn in its place. |
| 3732 | 5 | `void openLine(Debt debt)` | A desk row's, or NEXT DUE's, door: the page of this line. |
| 3739 | 10 | `static String kindNoun(Debt debt)` | A line named by its term and kind: "10-year bond", "6-month bill", "2-year floating-rate note", "5-year bond in dollars", "5-year bond in euros". |
| 3755 | 14 | `String honestSentence(Debt debt, Buyback.Result q)` | THE HONEST LINE's sentence (CD6, spec-city-debt.md 6.3), for a buyback of this quote: what it stops a month of coupon and what the price paid, borrowed again at today's rate for the months the line has left, would cos... |
| 3771 | 171 | `void linePage(VBox page)` | A line's page (CD6, board 2): see the banner above. |
| 3950 | 5 | `static void arrangeThree(VBox books, VBox holders, VBox sales, boolean narrow)` | The three cards of a line's page on a grid of twelve columns: 6, 3 and 3 across, or, narrow, the first over the other two. |
| 3957 | 15 | `VBox booksCard(Debt debt, int month, BookDesk.Line l)` | THE NEXT SIX MONTHS ON THE BOOKS: Debt.booksAhead(6) - opening, interest, coupon, amortised, repaid (only when any is) and closing. |
| 3974 | 4 | `static Formats.Unit booksUnit(List<Debt.BooksMonth> ahead)` | The one unit the books' table takes (UX8): what its largest figure needs. |
| 3980 | 24 | `VBox holdersCard(Debt debt, BookDesk.Line l)` | WHO HOLDS IT: the holders bar and a line a holder with its face and its share. |
| 4006 | 8 | `static HBox holderLine(String who, String colour, String text)` | One holder's line: its swatch and name at the left, its face and its share at the right. |
| 4016 | 29 | `VBox salesCard(Debt debt, BookDesk.Line l)` | ITS SALES, AND ITS RISK: each sale as it was made, then its duration and the value of a point. |

### the desk's pictures (CD6) (lines 4046-4459)

| line | len | member | says |
|---:|---:|---|---|
| 4052 | 119 | **type** `abstract static class Drawn extends javafx.scene.layout.Pane` | A picture that draws itself again at whatever width it is given and a fixed height (BuybackLadder's way): the desk's curve and bars and a line's price path sit in half a page, at 900 px or at 1,480. |
| 4058 | 6 | `Drawn(double least, double first, double height)` _(in FinancesScreen.Drawn)_ |  |
| 4066 | 1 | `abstract void draw(double w)` _(in FinancesScreen.Drawn)_ | Everything in the picture, drawn at this width: the children have been cleared. |
| 4072 | 5 | `final boolean moved(Object...figures)` _(in FinancesScreen.Drawn)_ | Whether these figures are other than the ones the picture was last drawn on - compared by content, arrays and nested arrays included - and remembered: the first telling is always a move. |
| 4079 | 5 | `final void drawAgain()` _(in FinancesScreen.Drawn)_ | Everything drawn again, at the width it stands at (the first width before it has stood anywhere): its figures have moved. |
| 4085 | 9 | `protected void layoutChildren()` _(in FinancesScreen.Drawn)_ |  |
| 4096 | 13 | `final Label put(String text, double x, double y, double width, Pos align, String style)` _(in FinancesScreen.Drawn)_ | Words at a place, their top left at (x, y); in a box `width` wide, aligned, when width is above nothing. |
| 4111 | 1 | `static String wordsIn(String tone)` _(in FinancesScreen.Drawn)_ | The caption's words in a tone. |
| 4114 | 1 | `static String figureIn(String tone)` _(in FinancesScreen.Drawn)_ | A figure's, in a tone. |
| 4117 | 8 | `final javafx.scene.shape.Line stroke(double x1, double y1, double x2, double y2, String colour, double width, double...dash)` _(in FinancesScreen.Drawn)_ | A straight stroke. |
| 4127 | 5 | `static Tooltip tip(String text)` _(in FinancesScreen.Drawn)_ | A tooltip that shows at once. |
| 4134 | 3 | `static String tenorName(int months)` _(in FinancesScreen.Drawn)_ | A tenor as the axis writes it: "3m", "1y". |
| 4142 | 16 | `final void tenorAxis(int[] tenors, java.util.function.DoubleUnaryOperator x, double plotB)` _(in FinancesScreen.Drawn)_ | The tenors' axis along `plotB` (CD6): every tenor has its tick, and the labels claim room round ones first (a year, five, ten, thirty...), none within 26 px of another. |
| 4160 | 10 | `static double niceStep(double span, int ticks, double...steps)` _(in FinancesScreen.Drawn)_ | A round number to put the axis's steps on: the smallest of these that fits the span into `ticks` steps or fewer. |
| 4178 | 100 | **type** `static final class DeskCurve extends Drawn` | WHERE EACH LINE SITS ON THE CURVE (CD6, board 1): today's zero curve at the tenors, months across (to the square root, as the board draws it, so the short end has room) and the yield up; each line a dot at (months lef... |
| 4180 | 1 | **type** `record Dot(double months, double yield, String colour, boolean hollow, String tip, String name)` _(in FinancesScreen.DeskCurve)_ | One line on the curve: its months left, its yield, its colour, whether it is dollar paper (hollow), what its tooltip says, and its name beside the dot (null: none). |
| 4189 | 3 | `DeskCurve()` _(in FinancesScreen.DeskCurve)_ | The picture, its curve and dots to come from set() (Kept, KP5). |
| 4194 | 7 | `void set(int[] tenors, double[] zero, List<Dot> dots)` _(in FinancesScreen.DeskCurve)_ | Today's curve at its tenors and a dot a line: drawn again only when a figure moved. |
| 4202 | 6 | `private static boolean overlaps(double[] box, List<double[]> taken)` _(in FinancesScreen.DeskCurve)_ |  |
| 4209 | 68 | `void draw(double w)` _(in FinancesScreen.DeskCurve)_ |  |
| 4283 | 53 | **type** `static final class DeskBars extends Drawn` | AT FACE, CARRIED, AND WORTH TODAY (CD6, board 1): three bars on one scale, each stacked by kind in the kinds' colours with its total at its end, and what the book is worth marked across all three as a dashed line. |
| 4292 | 3 | `DeskBars()` _(in FinancesScreen.DeskBars)_ | The picture, its bars to come from set() (Kept, KP5). |
| 4297 | 7 | `void set(double[][] byKind, double worth, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.DeskBars)_ | The three bars by kind and what the book is worth: drawn again only when a figure moved. |
| 4305 | 30 | `void draw(double w)` _(in FinancesScreen.DeskBars)_ |  |
| 4342 | 117 | **type** `static final class PathChart extends Drawn` | ITS PRICE SINCE IT WAS SOLD (CD6, board 2): the price per 100 of face a month, in the money blue, and what the line is carried at per 100, muted and dashed, against a horizontal at 100, the axis in years. |
| 4349 | 3 | `PathChart()` _(in FinancesScreen.PathChart)_ | The picture, its two paths to come from set() (Kept, KP5). |
| 4354 | 7 | `void set(double[] price, double[] carried, int firstMonth)` _(in FinancesScreen.PathChart)_ | The price and what is carried, month by month from `firstMonth`: drawn again only when a figure moved. |
| 4363 | 4 | `private static boolean ticked(int month, int step)` _(in FinancesScreen.PathChart)_ | Whether a month carries a tick of this step: January's of the years it counts in, or the months it counts in. |
| 4368 | 79 | `void draw(double w)` _(in FinancesScreen.PathChart)_ |  |
| 4448 | 10 | `private void polyline(double[] values, java.util.function.IntToDoubleFunction x, java.util.function.DoubleUnaryOperator y, Stri...` _(in FinancesScreen.PathChart)_ |  |

### CLOSE IT NOW (CD4, 2026-10-23) (lines 4460-5225)

| line | len | member | says |
|---:|---:|---|---|
| 4555 | 9 | `static String holderColour(Buyback.Holder holder)` | The colour a holder has on the Close it now page: the same as on the card's holders bar. |
| 4566 | 9 | `static String holderName(Buyback.Holder holder)` | ...and its name. |
| 4577 | 9 | `static double perHundredFromWords(String typed)` | A most-to-pay typed: dollars for each 100 of face, "98.5" (a comma may stand for the point); NaN when it is not a number above nothing and under a thousand. |
| 4588 | 4 | `static String termWords(int months)` | A term of this many months in words, as the honest line names the rate: "6-month", "10-year", "7.5-year". |
| 4594 | 4 | `boolean closeOpen()` | True while the Close it now page is open on a piece that is still on the books. |
| 4600 | 6 | `void openClose(Debt debt)` | The card's Close it now: the page opened on this piece, its boxes empty (everything on offer, no limit). |
| 4608 | 5 | `void prepareClose(Debt debt)` | Selects the same buyback ticket without opening a page: the console's other door (UX14). |
| 4615 | 3 | `private void setCloseBox(int which, String text)` | One of the two boxes set to this, or emptied, and the page drawn on it. |
| 4619 | 14 | `private void setCloseBox(int which, String text, Runnable redraw)` |  |
| 4641 | 3 | `private javafx.scene.control.TextField closeBox(int which, String prompt)` | One of the Close it now page's boxes (1 the face, 2 the most to pay): the house's search box, its text kept on the screen as it is typed so a month's redraw puts it back, and the focus with it. |
| 4645 | 34 | `private javafx.scene.control.TextField closeBox(int which, String prompt, Runnable redraw)` |  |
| 4684 | 3 | `static String boxAmount(double thousands)` | A face as a box takes it back: whole dollars with commas ("1,250,000,000"), so a chip that fills the box says it exactly. |
| 4692 | 7 | `String bankBuybackWords(Game g, Debt debt, Buyback.Result q)` | What this buyback costs the commercial bank, in a line (ASH3, Ashbourne finding 13): the loss (or the gain) on the slices it gives up, struck against what its book carries them at, and its capital ratio before and aft... |
| 4705 | 9 | `String whyTheyDiffer(Buyback.Result q)` | Why the gain at the holders' asks is not the gain at fair, in a sentence (BB1, CD6-C ★1), from the quote's own figures: the offers taken are at fair, so the two agree (the over-fair figure rounds to no money, as gainO... |
| 4720 | 21 | `String closeWhyNot(Buyback.Result q, Debt debt, double offerable, double asked, double typedMax)` | Why a ticket takes nothing, in a sentence (null when it takes something): nothing on offer, nothing asked, a sale not yet settled that can only go whole, or a limit under the cheapest offer. |
| 4743 | 3 | `void closePage(VBox page)` | The Close it now page (CD4): one piece's ticket, its offers, the three comparisons and the journal, the honest line and, on a callable line, the call. |
| 4748 | 3 | `void closePage(VBox page, Runnable redraw, Runnable booked, boolean narrow)` | The existing buyback form drawn over the map (UX14): choices and bookings redraw that surface. |
| 4752 | 217 | `private void closePage(VBox page, Runnable redraw, java.util.function.Consumer<Debt> booked, boolean narrow, double callWidth)` |  |
| 4971 | 8 | `HBox takenLine(String who, String colour, double face, double paid)` | One holder's line on the ticket: its swatch and name, what was taken from it, and what it is paid. |
| 4986 | 3 | `VBox callCard(LongTermBond bond)` | THE CALL (spec-city-debt.md 6.4, D22 to D24), on a callable line's page: from when it can be called, what it costs, the gain or loss against carrying value (carrying less the face), what it saves in present value and ... |
| 4990 | 47 | `private VBox callCard(LongTermBond bond, Runnable booked, double infoWidth)` |  |
| 5049 | 176 | **type** `static final class BuybackLadder extends javafx.scene.layout.Pane` | The reverse auction's offers, drawn (board 3): a row a slice, the cheapest first, the price for each 100 at the left and the slice's face after its bar; a colour a holder, the slice outlined and faintly filled as a gh... |
| 5071 | 1 | **type** `record Slice(Buyback.Holder holder, String price, String face, double length, double solid, String tip)` _(in FinancesScreen.BuybackLadder)_ | One slice as the picture reads it: who offers it, the price and the face as they are written, the bar's length and the solid part's (-1: none of it is taken) at PIXEL_QUANTUM, and the tooltip's words. |
| 5077 | 1 | **type** `record Reading(List<Slice> slices, String fair, int lastTaken, String stop, int lastWithin, String most)` _(in FinancesScreen.BuybackLadder)_ | Everything draw() reads of a quote at a width, at the resolution it is drawn at: the slices, the fair price as written, the last slice taken and the stop's name, the last slice at or under the most to pay and the line... |
| 5080 | 1 | `BuybackLadder()` _(in FinancesScreen.BuybackLadder)_ | The picture, its offers to come from set() (Kept, KP5: a kept ladder is told each month's quote and draws again only where it moved). |
| 5083 | 17 | `void set(Buyback.Result q, double maxPer100, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.BuybackLadder)_ | The quote to draw and the most to pay: drawn again, and its height set to its slices, only when what they read of it moved. |
| 5107 | 3 | `private static double snap(double pixels)` _(in FinancesScreen.BuybackLadder)_ | A length at the picture's resolution. |
| 5112 | 25 | `private Reading reading(Buyback.Result q, double maxPer100, double w)` _(in FinancesScreen.BuybackLadder)_ | What a quote reads as at a width: the figures draw() puts on the picture, as written and at pixel resolution. |
| 5138 | 5 | `protected void layoutChildren()` _(in FinancesScreen.BuybackLadder)_ |  |
| 5145 | 56 | `private void draw(double w)` _(in FinancesScreen.BuybackLadder)_ | The ladder at a width: everything in it, drawn again from the quote. |
| 5203 | 7 | `private void horizontal(double y, double right, String colour)` _(in FinancesScreen.BuybackLadder)_ | A dashed horizontal line across the plot at a height, in a colour. |
| 5212 | 12 | `private void label(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour)` _(in FinancesScreen.BuybackLadder)_ | A label: `x` is where the text starts, ends or centres by `align`, in a box `wide` pixels across (AuctionChart's). |

### BORROW'S WORDS AND ITS AUCTION (0.7.32; the page BorrowScreen's since (lines 5226-5353)

| line | len | member | says |
|---:|---:|---|---|
| 5293 | 9 | `static String dollarsInfo(String money)` | ...where the money borrowed is another of the eight (CD8): the same trade, said in that money. |
| 5304 | 5 | `static String whichMoneyInfo()` | IN WHICH MONEY's (i): what the figure under a money is, and what owing in it risks. |
| 5316 | 27 | `String lineNote(Borrowing.Ask ask)` | What the term's line is, in a sentence, under the columns (the board's bw-line): a bond sold into the line it reopens, or opening a new one; a bill, an amortizing bond, a floater or a linker is always its own. |

### the highest yield (CD2) (lines 5354-5364)

| line | len | member | says |
|---:|---:|---|---|
| 5361 | 3 | `List<Node> capControls(double fair)` | THE HIGHEST YIELD: fair + a point (the default), a yield the player types in per cent, or Fill it - the cap chips (CapChips), bound to the Borrow page's own cap. |

### the ask, typed (0.7.40) (lines 5365-5485)

| line | len | member | says |
|---:|---:|---|---|
| 5368 | 10 | `static String askTypedInfo()` | HOW MUCH's (i): what the box takes - the case rules - and what the buttons do. |
| 5380 | 5 | `static String askTypedInfo(String money)` | ...abroad in one of the eight's moneys (CD8): the same rules, the amount in that money, its mark ignored in front. |
| 5391 | 13 | `private static java.util.regex.Pattern askWords()` | A typed amount: an optional mark (D$, US$, $, or one of the eight's - €, ¥, £, CN¥, C$, A$, CHF - or what the page writes it with where that is the city's own sign, "EUR" or "euro"), digits (grouped by commas or not),... |
| 5406 | 14 | `static double askFromWords(String typed)` | The ask a typed amount sets, in the model's thousands (Money.toDollars()'s unit), by askTypedInfo()'s rules; NaN when it is not an amount. |
| 5422 | 12 | `void askBoxDrawn(javafx.scene.control.TextField box)` | The ask's box as the draw made it: the one a month landing puts the focus back in where the page was built anew under the typing. |
| 5436 | 4 | `static String askRefusal(String typed)` | What the box says under itself when an entry cannot be read. |
| 5442 | 8 | `static String abroadBlurb(Instrument kit, String money)` | ...and its (i): what paper abroad is, in the money it is asked in (CD8; the US$'s words are the ones it has always had). |
| 5452 | 7 | `static String totalWords(Instrument kit)` | The cost of the credit's label (CD5): a floater's is at today's dial, a linker's before any indexation; the rest, all in. |
| 5465 | 14 | `String settlesAt(Auction.Result r)` | What a sale settles at, in a line: a bill's yield and its price for 100; a bond's coupon, line and yield; the amortizing bond's one coupon; a floater's margin over the policy rate, reset monthly, and the coupon it mak... |
| 5481 | 4 | `static String tailTone(Auction.Result r)` | The tail's colour: none is good, some is amber, the highest yield reached is red. |

### the auction, shown (CD2) (lines 5486-5962)

| line | len | member | says |
|---:|---:|---|---|
| 5505 | 70 | `VBox auctionCard(Auction.Result r, String callWords, boolean narrow)` | THE AUCTION: the four bids against yield with the issue, fair and the highest yield drawn (AuctionChart), then the result line by line, and the bank's room. |
| 5577 | 3 | `HBox fillLine(String who, double face, double sold)` | One bidder's fill: its face, and its share of what was sold. |
| 5587 | 24 | `Node shortCard(Auction.Result r)` | THE RED CARD (the spec's section 7, board 4): a sale the bids would not cover. |
| 5618 | 35 | `List<Node> bankRoomRows(Auction.Result r)` | THE BANK'S ROOM, under the auction (what WHO BUYS IT's bar was, before CD2): its book, risk-weighted, against its room, with what the bank takes of this sale as a ghost; or why it bids nothing - failed, or no room. |
| 5667 | 228 | **type** `static final class AuctionChart extends Drawn` | The four bids against yield, drawn (board 4): the households, the firms, the world and the bank stacked from the foot, so the top edge is the four summed, over a yield axis from fair less a fifth of a point to the hig... |
| 5689 | 1 | **type** `private record Reading(List<Ink> ink)` _(in FinancesScreen.AuctionChart)_ | AU1: equality and painting consume these same values, never a Result's bookkeeping or a bidder's identity. |
| 5690 | 1 | **type** `private interface Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 5690 | 1 | `void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Ink)_ |  |
| 5691 | 9 | **type** `private record Stroke(double x1, double y1, double x2, double y2, String colour, double width, List<Double>...` _(in FinancesScreen.AuctionChart)_ |  |
| 5692 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Stroke)_ |  |
| 5700 | 9 | **type** `private record Band(List<Double> points, String colour) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 5701 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Band)_ |  |
| 5709 | 9 | **type** `private record Total(List<Double> points) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 5710 | 7 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Total)_ |  |
| 5718 | 3 | **type** `private record Words(String text, double left, double top, javafx.geometry.Pos align, double wide, String c...` _(in FinancesScreen.AuctionChart)_ |  |
| 5719 | 1 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.Words)_ |  |
| 5721 | 8 | **type** `private record StopDot(double x, double y) implements Ink` _(in FinancesScreen.AuctionChart)_ |  |
| 5722 | 6 | `public void paint(AuctionChart chart)` _(in FinancesScreen.AuctionChart.StopDot)_ |  |
| 5738 | 1 | `private static double path(double v)` _(in FinancesScreen.AuctionChart)_ | A shape's coordinate on the grid of 1/PATH_GRID pixel, the finest the rasterizer places an edge at: JavaFX's shape peers keep floats, finer than Marlin reads, so a float's own rounding is no picture's change and must ... |
| 5740 | 3 | `private static Stroke line(double x1, double y1, double x2, double y2, String colour, double width, Double...dash)` _(in FinancesScreen.AuctionChart)_ |  |
| 5744 | 4 | `private static Words words(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour)` _(in FinancesScreen.AuctionChart)_ |  |
| 5750 | 6 | `AuctionChart()` _(in FinancesScreen.AuctionChart)_ | The picture, its sale to come from set() (Kept, KP5). |
| 5758 | 11 | `void set(Auction.Result r, Auction.Bidders bidders, java.util.function.DoubleFunction<String> money)` _(in FinancesScreen.AuctionChart)_ | Keep the latest inputs for resize; repaint only changed draw commands, and refresh tooltip-only words independently. |
| 5771 | 7 | `void draw(double w)` _(in FinancesScreen.AuctionChart)_ | A resize prepares again from the latest inputs; set() and draw() consume the identical representation at any one width. |
| 5780 | 6 | `static double[] yieldRange(Auction.Result r)` _(in FinancesScreen.AuctionChart)_ | The yields a sale's axis runs over, {from, to}: fair less a fifth of a point to the stop (Fill it) or the highest yield plus half a point, at least a hundredth wide. |
| 5788 | 3 | `static double heightOf(double amount, double face)` _(in FinancesScreen.AuctionChart)_ | The y, in pixels from the chart's top, an amount stands at against the face: divided by the face before the fixed scale, so 0, half and one have invariant positions, avoiding scale-induced dust in label layout's doubles. |
| 5792 | 89 | `private Reading prepare(double w)` _(in FinancesScreen.AuctionChart)_ |  |
| 5883 | 11 | `private void label(Words words)` _(in FinancesScreen.AuctionChart)_ | The label's exact words and double-precision layout, already prepared for comparison, in its alignment's room. |
| 5897 | 12 | `HBox foreignDoor()` | The door marked do not open, outlined in red. |
| 5921 | 5 | `void showForeignDefaultMenu()` | Asking twice, with the bill written out: "Finances › Default abroad" (0.7.32, the spec's D14), two equal cards in the same type, "Keep paying" first. |
| 5928 | 34 | `void drawForeignDefault()` | The default page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. |

### MONEY (0.7.0; redrawn 0.7.32) (lines 5963-6197)

| line | len | member | says |
|---:|---:|---|---|
| 5978 | 16 | `String moneyInfo()` | The page's (i): the old page's two sentences, the spec's T64 to T66. |
| 5995 | 39 | `void moneyPage(VBox page)` |  |
| 6036 | 15 | `String centralBookInfo(CentralBank cb)` | The book's (i): the spec's T67 and T68. |
| 6053 | 51 | `VBox centralBookCard(CentralBank cb)` | THE CENTRAL BANK'S BOOK: what it holds against what it owes, one scale; its equity on the owing side, or a shortfall red on the holding side. |
| 6111 | 26 | `VBox publicCard(CentralBank cb)` | WHAT THE PUBLIC HOLDS: M2 as a bar of its parts, and M0 beside it. |
| 6139 | 28 | `VBox thisMonthCard(CentralBank cb)` | THIS MONTH: the money made and the money destroyed, each a bar of its parts on one scale, and what M0 moved by. |
| 6169 | 3 | `VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours)` | History's money series as a small chart without the controls, on the last ten years (ChartModel.DEFAULT_RANGE) or the whole history while it is younger - TimeChart, as Government's Output draws it. |
| 6174 | 3 | `VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours, String unit)` | ...in another of History's units ("percent" for a rate or a trust; CBK1's central bank History page): its figures and its axis in that unit's own words. |
| 6179 | 18 | `VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours, String unit, double width, double...` | ...at a size of its own: the panel's Money page draws it a card's width across (UX11). |

### THE BOND MARKET (0.7.12; redrawn 0.7.32) (lines 6198-6586)

| line | len | member | says |
|---:|---:|---|---|
| 6213 | 3 | `static String per100(double price)` | A bond's price, per 100 of face. |
| 6241 | 16 | `Node holdersBar(double[] held, double band, boolean key)` | A holders bar over five amounts, each keyed when `key` is set. |
| 6258 | 25 | `void bondMarketPage(VBox page)` |  |
| 6294 | 8 | `private javafx.scene.control.TextField bondBox(double wide, java.util.function.Supplier<SheetTable.Sheet> found)` | The box a bond is found with; Enter opens the first of those it has found (`found`: the table it is over). |
| 6304 | 16 | `private VBox issuesCard(Game g)` | EVERY ISSUE as a table (UX11, mockup 3): a business a row that opens to its bonds, or every bond by its date, found by a word, the market's totals under them. |
| 6322 | 4 | `private void foldRow(String key)` | A row that opens pressed: open, or shut again. |
| 6328 | 5 | `void openBondBook(int id)` | A bond's book opened from a table. |
| 6338 | 13 | `private VBox issuersCard(Game g, BondMarket market)` | THE LARGEST ISSUERS in the panel, and the way to the whole table. |
| 6352 | 22 | `private HBox issuerRow(BondMarket.Issuer is)` |  |
| 6376 | 27 | `VBox bondMonthCard(BondMarket market)` | THIS MONTH on the bond market: sold, coupons, repaid, written off, and the last issue. |
| 6405 | 14 | `VBox orderBooksCard(BondMarket market)` | THE ORDER BOOKS, last month: offered for sale, how much of it sold, and how many sellers waited. |
| 6429 | 32 | `void bondBookPage(VBox page)` |  |
| 6463 | 8 | `CorporateBond openBond()` | The bond whose book is open: the one picked, or the largest when it has gone; null with none out. |
| 6476 | 18 | `private VBox pickCard(Game g, CorporateBond b)` | THE BOND: the one on show, and a box and a table to pick another from (UX11; twelve chips of 173 until then). |
| 6496 | 27 | `Node depthChart(OrderBook book, CorporateBond b, int month)` | The book's depth: a row a price level, the asks over the bids, best nearest the middle; bids drawn leftward, asks rightward, face as length. |
| 6525 | 27 | `Node depthRow(OrderBook.Level l, boolean bid, double most, CorporateBond b, int month)` | One price level of the depth chart. |
| 6554 | 32 | `Node levelGrids(OrderBook book, CorporateBond b, int month)` | The old page's bid and ask tables, in the fold. |

### THE CITY'S FUND (0.7.14; redrawn 0.7.32; its own class since 0.7.39) (lines 6587-6600)

### THE DEBT RESULT (lines 6601-6696)

| line | len | member | says |
|---:|---:|---|---|
| 6620 | 6 | `void showDebtResultMenu(DebtQuote quote, boolean foreign, String money, String summary, String moved)` | Shows the terms the player just agreed to: the quote booked as a receipt, and the ladder with it on the books; or what the booking said when nothing was booked. |
| 6628 | 68 | `void drawDebtResult(DebtQuote quote, boolean foreign, String money, String summary, String moved)` | The receipt itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. |

