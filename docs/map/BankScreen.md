# BankScreen.java - 6,085 lines · 267 methods · 63 constants · interface

`ham/citybuildersim/ui/BankScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The bank tab: whether the city's bank is healthy and what it charges, on
> an Overview - its state in a sentence, its capital in its band, eight
> figures and the ladder of its rates drawn in their parts - with its profit,
> its balance sheet, its lending, its funding, its capital and owners, and
> its history behind it, a picture a page.
> 
> WHY THIS SHAPE (0.7.9). Jerus: "a redesign of the bank UI info, cause when
> you click on bank you dont even see all the relevant stuff, lets make
> banks realistic." The tab it replaced was split out of UserInterface on
> 2026-09-18 and still opened on the strain premium's questions - a gauge,
> the two limits, another branch - after 0.7.7 took the premium away. A
> player could not find the bank's rates side by side, its return on its
> capital, its capital against a target, its losses as a rate, what it did
> with its profit, its account at the central bank, or its owners in one
> place; and a dozen of the figures it did print were worked out on the
> screen, several of them wrong (the project's the-bank-tab.md has the
> list). Every figure is a model getter now - Bank's WHAT THE BANK TAB
> READS has the ones this tab asked for.
> 
> ...AND WHY IT LOOKS LIKE THIS (0.7.33). It was still a 560 px statement
> column in a 1,270 px centre: a landing of a sentence, two rows of four
> figures and the ladder as bars with a paragraph under every rung, then six
> pages of statement lines and some fifty notes. Jerus, on the screens not
> yet redone: "the others are still full of text and the design could be
> more intuitive and fun". Redrawn in Build's style (the project's
> spec-bank-0733.md): the Overview leads with the capital gauge beside the
> scorecard and the ladder in its parts - prime as its four, each borrower as
> prime and its own risk, record and concentration (BusinessDebtManager
> .quoteParts()) - and every page with the one picture that answers its
> question: a waterfall from interest to what it kept, the balance sheet as
> two bars on one scale, the book by borrower and a card a borrower, the
> deposits and what funds the book, both capital ratios on their bands, and
> the rates over the city's life with the decisions as flags. Every
> paragraph is behind an (i); every statement and table the pages printed is
> behind "details", verbatim. One verdict each: the stance (Bank
> .payoutStance()) in the banner, the strip and the capital gauge; losses
> past Bank.LOSS_WATCH; HOW FULL as NEEDS YOU's THE BANK row; defaults,
> shut-outs and the window when it is used; the residuals. The colours of the
> series are the areas' (businesses violet, families teal, landlords pink,
> the bank's own blue), never a verdict's.
> 
> ONE WAY TO WRITE EACH KIND OF NUMBER: a rate as "x.xx% a year"
> (Money.ratePerYear(), three places under a tenth of a per cent), a spread
> between two rates in points to two decimals (Money.points(), "pts" on a
> chip), a share or a ratio as "x.x%" (Money.share1()), money through Money
> - a flow says "this month", a stock does not - and a true minus wherever
> the tab writes a figure itself. The statements under "details" and
> History's money charts (City History's formatter) still write a negative
> as Money.tightMoney() does, with a hyphen (the spec's B16, left for a
> batch of its own).
> 
> The shell reads which page is open (bankArea, bankPage) for the rail and
> the scroll memory; the panel is rebuilt on the clock, so the page, the
> scroll position (UserInterface.scrolled()) and what the player has opened -
> a borrower's line, a fold, the waterfall's year (openLines, profitYear) -
> all survive a redraw.
> 
> SINCE CBK1 (2026-11-26) the tab has two banks, and everything above is the
> commercial bank's, behind "Bank › The commercial bank"; the central bank's
> pages are CentralBankScreen's, behind "Bank › The central bank". SINCE UX22
> ... (4 more lines in the source)

**Uses:** [Palette](Palette.md) (754), [Bank](Bank.md) (458), [Kept](Kept.md) (376), [Icons](Icons.md) (100), [PanelPieces](PanelPieces.md) (71), [Formats](Formats.md) (48), [BusinessDebtManager](BusinessDebtManager.md) (36), [SectorStatements](SectorStatements.md) (27), [Equity](Equity.md) (26), [Exchange](Exchange.md) (25), [TimeChart](TimeChart.md) (20), [SectorScreen](SectorScreen.md) (16), [Money](Money.md) (16), [Danger](Danger.md) (14), [Ladder](Ladder.md) (14), [CityCalendar](CityCalendar.md) (13), [HistorySave](HistorySave.md) (13), [Pieces](Pieces.md) (12), [StatementView](StatementView.md) (11), [HousingView](HousingView.md) (11), [LoanPackage](LoanPackage.md) (11), [CityNeeds](CityNeeds.md) (10), [Sectors](Sectors.md) (9), [CentralBankScreen](CentralBankScreen.md) (7), [SankeyPane](SankeyPane.md) (7), [Sankey](Sankey.md) (7), [BuildScreen](BuildScreen.md) (7), [Mortgage](Mortgage.md) (7), [BankView](BankView.md) (7), [Game](Game.md) (7)... and 32 more

**Used by (13):** [BankPanel](BankPanel.md), [BorrowBench](BorrowBench.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [KeptBench](KeptBench.md), [MapCards](MapCards.md), [MoneyBench](MoneyBench.md), [SectorScreen](SectorScreen.md), [SheetTable](SheetTable.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 131 | THE BANK (0.7.33): THE FRAME |
| 262 | · one way to write each number |
| 290 | · the frame |
| 418 | ITS BOOKS (UX22; mockups 11, 16 and 18 of study UX19C) |
| 607 | · its statements, formal (0.7.74) |
| 917 | THE BANK'S SWITCH (UX22; mockups 5, 7 and 12 of study UX19C) |
| 976 | THE BOND MARKET (UX22; moved from Finances) |
| 1000 | · the stance |
| 1133 | · the action cards |
| 1227 | · the screen's own pieces |
| 1468 | THE OVERVIEW (0.7.33; the landing, "THE BANK AT A GLANCE", until then) |
| 1511 | · the capital gauge |
| 1604 | · the scorecard |
| 1749 | · the rate ladder |
| 2055 | · the pages behind it |
| 2142 | PROFIT |
| 2177 | · the waterfall |
| 2331 | · the four cards |
| 2382 | · the trading desk |
| 2514 | · the statement, under details |
| 2606 | · · and what it did with it |
| 2614 | · · the last twelve months |
| 2635 | · · as ratios |
| 2809 | BALANCE SHEET (0.7.13) |
| 3180 | · beside the sheet |
| 3217 | · its equity in parts |
| 3285 | · the statement, under details |
| 3297 | · · what it owns |
| 3323 | · · what it owes |
| 3340 | · · what is left |
| 3370 | · · beside the sheet |
| 3397 | LENDING |
| 3476 | · the book |
| 3540 | · the borrowers |
| 3584 | · who owes it, as rows (UX22; mockup 8 of study UX19C) |
| 4041 | THE CARD AND THE MORTGAGE BOOKS (HO5; docs/studies/spec-credit-housing.md 7, HO3's row) |
| 4138 | THE LOANS THE BANK SOLD (LP1; docs/studies/spec-credit-housing.md 2.5) |
| 4201 | · set aside, written off |
| 4234 | · how the next loan is priced |
| 4302 | · the tables, under details |
| 4313 | · · the businesses |
| 4366 | · · who has stopped paying |
| 4408 | · · what it lent this month |
| 4425 | · · how the next loan is priced |
| 4489 | · · what the book weighs |
| 4513 | · · what concentration costs (0.7.12) |
| 4590 | FUNDING |
| 4751 | · the three cards |
| 4881 | · the branches |
| 5012 | · the lines, under details |
| 5018 | · · what is banked |
| 5027 | · · what it can lend against (0.7.19) |
| 5035 | · · what it pays savers |
| 5053 | · · its account at the central bank |
| 5068 | · · how it is funded |
| 5079 | · · what it can carry |
| 5101 | · · its branches |
| 5137 | CAPITAL & OWNERS |
| 5376 | · payout, and how its equity moved |
| 5467 | · rescues, and the city's preferred |
| 5577 | · the lines, under details |
| 5584 | · · its capital |
| 5598 | · · ...and against everything it has lent (0.7.11, round 2) |
| 5609 | · · what it does with its profit |
| 5636 | · · how its equity moved |
| 5673 | · · its owners |
| 5679 | · · its rescues |
| 5700 | · · the city's preferred |
| 5723 | THE RESCUE, WHEREVER THE PLAYER IS LOOKING. |
| 5784 | THE BANK ASKS FOR PREFERRED (0.7.14) |
| 5894 | HISTORY |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 169 | `BankScreen.COMMERCIAL` | `"The commercial bank", CENTRAL = "The central bank", BONDS = "The bond market"` | The commercial bank's place on the tab's switch, the central bank's and the bond market's: what `side` is set to when one of them is open (CBK1, UX22). |
| 172 | `BankScreen.PLACES` | `{ COMMERCIAL, CENTRAL, BONDS }` | The switch's three places, in its order (mockups 5, 7 and 12 of study UX19C), and the icon each wears. |
| 173 | `BankScreen.PLACE_ICONS` | `{ Icons.BANK, Icons.COLUMNS, Icons.CANDLES }` |  |
| 179 | `BankScreen.BANK_PAGES` | `"The bank's pages"` | null is the Overview; BANK_PAGES, the pages behind it |
| 181 | `BankScreen.BANK_HOME` | `"Its books"` | The page behind the Overview that is lit until the player picks another; the rail's bank icon resets to it. |
| 185 | `BankScreen.BOOKS` | `"Its books"` | Its books (UX22): Profit, Balance sheet and Capital & owners as one page, Picture \| Statement, each a part a jump chip lands on. |
| 188 | `BankScreen.CAPITAL` | `"Capital & owners"` | The old page of its capital and its owners, where the gauge of its minimum is: a part of Its books now, and still a name a door opens. |
| 191 | `BankScreen.BANK_PAGE_NAMES` | `{ BOOKS, "Lending", "Funding", "History" }` | The four pages behind the Overview, in the chip strip's order: Profit, Balance sheet and Capital & owners are the parts of the first since UX22. |
| 195 | `BankScreen.OVERVIEW` | `"Overview"` | The strip (0.7.33): the Overview first - it was the landing, with a button back to it at the foot of every page - then the pages. |
| 197 | `BankScreen.CHIPS` | `{ OVERVIEW, BOOKS, "Lending", "Funding", "History" }` | ...the strip's five chips: the Overview, then BANK_PAGE_NAMES in their order. |
| 200 | `BankScreen.CHIP_ICONS` | `{ Icons.OVERVIEW, Icons.COIN, Icons.SECTOR, Icons.BANK, Icons.REPORTS }` | ...and each chip's icon. |
| 204 | `BankScreen.PROFIT_PART` | `"#profit", SHEET_PART = "#sheet", CAPITAL_PART = "#capital"` | The scroll targets of Its books' three parts (the old pages' names land on them): its profit, its sheet, its capital and owners. |
| 206 | `BankScreen.PARTS` | `{ PROFIT_PART, SHEET_PART, CAPITAL_PART }` | The jump chips' parts, in the page's order, and the words each says in the Picture and in the Statement (mockups 11 and 16). |
| 207 | `BankScreen.PICTURE_JUMPS` | `{ "Profit", "The sheet", CAPITAL }` |  |
| 208 | `BankScreen.STATEMENT_JUMPS` | `{ "Profit or loss", "Financial position", CAPITAL }` |  |
| 209 | `BankScreen.JUMP_ICONS` | `{ Icons.COIN, Icons.FINANCES, Icons.PIE }` |  |
| 252 | `BankScreen.FRAME_CHROME` | `190` | How much of the stage the fixed frame takes above the page's scroller - the head, the chips and, on a page, the status strip - until the frame is laid out and its own height is read (0.7.33). |
| 255 | `BankScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - GovernmentScreen's, for the same... |
| 258 | `BankScreen.SET_ASIDE` | `"#setAside", PRICING = "#pricing", LANDLORDS = "#landlords", FAMILIES = "#fam...` | The scroll targets a door can land on: Lending's cards and its pricing, Funding's carry card, the details folds. |
| 437 | `BankScreen.BOOKS_DOCK` | `"bank-books"` | The key of the cards Its books' Picture docks beside the panel: the sheet a year ago, its owners and its record. |
| 440 | `BankScreen.SHEET_TALL` | `360, YEAR_AGO_TALL = 220` | The least the sheet's Sankey and the year ago's stand tall (px); each grows where its labels need it (Sankey.tallFor). |
| 443 | `BankScreen.SHEET_INFO` | `"Funding appears on the left and assets on the right.The hatched band shows t...` | The sheet's (i): what the flow draws and what each kind of band does. |
| 545 | `BankScreen.SHEET_SHORT` | `java.util.Map.of(SectorStatements.sheetId(Bank.Sheet.DEPOSIT_FUNDING), "Net f...` | The shorter names the flow gives the lines whose names run past the one line a node's label holds over its figure (SankeyPane's label box is 28 px tall, and a second line is cut short): "Net funding outside settled wh... |
| 665 | `BankScreen.LAST_MONTH` | `"last month", A_YEAR_AGO = "a year ago"` | The heads of the comparison column of the two statements: the model keeps last month's income and a year of sheets. |
| 668 | `BankScreen.NIL_INCOME` | `"books:nil:income", NIL_SHEET = "books:nil:sheet"` | The keys of the two statements' "lines at nothing", in the screen's open set: closed until the player opens them, kept through a redraw. |
| 851 | `BankScreen.BOUND_TO_FRAME` | `"bank.frame", BOUND_TO_SCROLLER = "bank.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 859 | `BankScreen.LEAD_INFO` | `"Select a figure for its calculation or a report for details."` | The tab's (i): the Overview's lead (the spec's L2), with what the Overview shows. |
| 862 | `BankScreen.PAGE_INFO` | `{ "Profit, balance sheet and ownership.Select Picture or Statement.", "Borrow...` | Each page's (i), in BANK_PAGE_NAMES' order: what it holds (the landing's row blurbs until 0.7.33). |
| 876 | `BankScreen.BONDS_INFO` | `"The businesses' bonds: every issue, who holds it, and its order book.Not the...` | The bond market's (i) (UX22): what the market is, and whose paper it is. |
| 1181 | `BankScreen.NOT_OPEN` | `"Bank opens next month", NO_BANK = "No commercial bank", FAILED = "The bank h...` | The action cards' titles: the card's own, and what its one line says on the pages it is not drawn on. |
| 1671 | `BankScreen.FOUR` | `{ 0, 1, 6, 7 }` | The four of the scorecard's eight the Overview shows as figures (UX22, mockup 7): PROFIT, RETURN ON EQUITY, LENT OUT and DEPOSITS; the other four are WHAT TO WATCH's when they are flagged. |
| 1752 | `BankScreen.LADDER_INFO` | `"Bars show annual rates and components.Outlines mark reference rates, gaps or...` | THE LADDER's (i): the landing's note (the spec's L10), with what the parts are. |
| 1786 | `BankScreen.LADDER_NAME` | `140, LADDER_RATE = 48` | What a rung's name and its rate have in the panel's ladder (px): the bar is the card's inside less these and the icon, the (i) and the gaps. |
| 1789 | `BankScreen.LADDER_TAG` | `12` | The longest tag a rung's name has beside it in the panel (chars): a longer one, as Prime's move on last month, would crush the name. |
| 2183 | `BankScreen.NOTHING` | `.0005` | Foundation for the half-dollar fold in the walk and bank details. |
| 2294 | `BankScreen.PROVISIONS_INFO` | `"Provisions cover one year's expected losses on performing loans and lifetime...` | The provisions' note (the spec's T, Profit 790), behind the step's tooltip and the statement's line. |
| 2334 | `BankScreen.RATIOS_INFO` | `"Net interest margin measures annualised net interest income relative to earn...` | The ratios' note (Profit 874), behind MARGIN's and COSTS' (i). |
| 2670 | `BankScreen.OFF_THE_STATEMENT` | `java.util.EnumSet.of(Bank.Line.BOOK, Bank.Line.EQUITY, Bank.Line.REVENUE, Ban...` | The lines the bank's books keep that the income statement has no row for: its book and its equity are what it has and not what a month brought, and would choose a unit its income is nothing in. |
| 2857 | `BankScreen.OWNS` | `List.of(new SheetPart(Bank.Sheet.BUSINESS_LOANS, "Business loans", Palette.BU...` | What it owns, in the bars' order (the spec's section 3): the businesses' loans first, its reserves last; the allowance is the net tick. |
| 2869 | `BankScreen.OWES` | `List.of(new SheetPart(Bank.Sheet.DEPOSIT_FUNDING, "Net funding outside settle...` | ...and what it owes, then its owners' (equity last). |
| 3002 | `BankScreen.PANEL_BAR_WORDS` | `150` | What the words at the left of each bar have in the panel (px), so the bars have the rest of the card. |
| 3183 | `BankScreen.BESIDE_INFO` | `"Domestic deposits fund loans.Only the amount used appears under liabilities,...` | BESIDE THE SHEET's (i) (Balance sheet 1161). |
| 3501 | `BankScreen.BOOK_INFO` | `"Loans appear at face value and corporate bonds at cost.Interim financing tak...` | Who-owes-it note (Lending 1225), behind THE BOOK's (i). |
| 3587 | `BankScreen.LENDING_BY` | `{ "Stage", "Owes", "Rate" }` | The orders Lending's rows can be in (UX22): the worst first by stage, the most owed first, the dearest first. |
| 3599 | `BankScreen.CREDIT_STAGE` | `"credit-stage", CREDIT_TITLE = "THE MAP, BY CREDIT STAGE"` | The key and the title of the map by credit stage (MapBuildings.inTone(), the legend's head). |
| 3602 | `BankScreen.OVERVIEW_DOCK` | `"bank-overview", LENDING_DOCK = "bank-lending"` | The keys of the cards each page docks beside the panel (PageDock.show()): the Overview's trading desk, Lending's borrower. |
| 3715 | `BankScreen.BORROWERS_LISTED` | `8` | The most borrowers the panel lists one by one; the rest are folded under them, in the order asked. |
| 3718 | `BankScreen.CARD_BESIDE` | `384` | The width of the card docked for a borrower, laid beside the rows on the wide page (px). |
| 3911 | `BankScreen.LEVERAGE_BAR` | `84` | The width of a row's leverage bar (px). |
| 4047 | `BankScreen.CARD_BOOK_INFO` | `"Cards cover unpaid bills and require minimum payments.Bankruptcy writes off ...` | The (i) of the card's book: what the card is, and what its rate is made of. |
| 4051 | `BankScreen.MORTGAGE_BOOK_INFO` | `"Includes homes awaiting sale.The city covers insured losses.The bank bears u...` | The (i) of the mortgage book: whose it is, and who bears a loss. |
| 4054 | `BankScreen.SOME_HOMES` | `.05` | The least count of homes a line of homes says: under it PeopleScreen.homeCount() would print 0.0, its least step a tenth. |
| 4146 | `BankScreen.SOLD_LOANS_INFO` | `"The city fund and foreign investors buy portions of new loans.The bank colle...` | The (i) of the card of the loans the bank sold: what selling is, what is passed on, and what it does to how it lends. |
| 4221 | `BankScreen.SPARK_PAIR` | `196` | The width of the written-off card's sparkline in the panel, where two cards stand side by side (px). |
| 4237 | `BankScreen.QUOTE_INFO` | `"Quotes use quarterly leverage.Contracts use leverage after borrowing.Diversi...` | The card also carries the pricing assumptions that the statement lists in full. |
| 4631 | `BankScreen.LEND_AGAINST_INFO` | `"All deposits support lending.Foreign deposits can leave without notice."` | What it can lend against (Funding 1681), behind the banked bar's (i). |
| 5308 | `BankScreen.RESCUE_SALES` | `"Listed rescue shares · Manual sales only"` | The city's stake's note (Capital 2002). |
| 5309 | `BankScreen.STAKE_INFO` | `"At resolution the city fund receives all common shares.New issues dilute its...` |  |
| 5408 | `BankScreen.MOVED_INFO` | `"Changes in equity should reconcile to the closing balance.Report any unexpla...` | The equity's note (Capital 1990): Jerus's rule on a plug. |
| 5443 | `BankScreen.COLUMNS_FIT` | `5` | The most steps of how its equity moved the panel draws as columns (the card's 494 px): more are a row each. |
| 5470 | `BankScreen.RESCUES_INFO` | `"Resolution wipes out shareholders, city preferred shares and warrants.The tr...` | The rescues' note (Capital 2027). |
| 5742 | `BankScreen.RESCUE_INFO` | `"Resolution reopens the bank and transfers all shares to the city fund withou...` | The rescue's note (Rescue 2119). |
| 5925 | `BankScreen.RATES_TALL` | `200` | How tall the rates chart is drawn in the panel (px). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 100 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 108 | `final CentralBankScreen central` | The central bank's pages, drawn inside this screen's frame and pool when `side` is CENTRAL (CBK1). |
| 111 | `final BankPanel panel` | The tab in the panel (UX12). |
| 114 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). |
| 176 | `String side` | Which place the tab is on: COMMERCIAL, which the tab opens on, CENTRAL or BONDS (a place of the switch, kept through a redraw). |
| 178 | `String bankArea` | null is the Overview; BANK_PAGES, the pages behind it |
| 182 | `String bankPage` |  |
| 222 | `String booksPart` | The part of Its books last landed on (UX22): the jump chip that is lit, kept through a redraw. |
| 225 | `final SankeyPane.Camera sheetCamera` | Where the sheet's Sankey is looked at from (UX22): the camera the clock's redraw never moves. |
| 228 | `final Set<String> openLines` | What the player has opened - a statement's line, a borrower's sectors, a "details" fold - by key, so a redraw on the clock leaves it open (Statement.opens()). |
| 231 | `boolean profitYear` | The Profit page's waterfall: the last twelve months rather than this month (0.7.33), kept while the tab is. |
| 234 | `private String scrollTarget` | Where the page is to be scrolled to once it is drawn - a card's key - or null for its top. |
| 237 | `final java.util.Map<String, Node> targets` | The nodes a door on this tab can scroll to, by key, as the page draws them. |
| 243 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 246 | `private final ChartModel historyWindow` | History's window, shared by its charts and kept across the month's redraw, for a chart dragged back to stay where it was put - though no chart here takes a drag (a small TimeChart does not pan; 0.7.38 took "Drag to lo... |
| 249 | `private int drawnMonth` | The month the tab last drew: a new month landing is when its figures pop and its gauge grows. |
| 3590 | `String lendingBy` | The order the rows are in, kept through a redraw. |
| 3593 | `String borrowerPicked` | The business whose card is docked on Lending, by its key, kept through a redraw; null or one that is not a row: the worst. |
| 3596 | `boolean creditLit` | Whether the map is lit by credit stage (UX22): the switch on Lending's rows and its docked card, kept through a redraw. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 97 | 5989 | **type** `final class BankScreen` | The bank tab: whether the city's bank is healthy and what it charges, on an Overview - its state in a sentence, its capital in its band, eight figures and the ladder of its rates drawn in their parts - with its profit... |
| 102 | 4 | `BankScreen(UserInterface ui)` |  |
| 117 | 3 | `void forget()` | Every node is made new at the next draw - the History charts with them: another city opened (UserInterface.anotherCity()). |
| 122 | 8 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no month of it has been drawn, the charts are back on their range and the sheet's Sankey at fit. |

### THE BANK (0.7.33): THE FRAME (lines 131-261)

| line | len | member | says |
|---:|---:|---|---|
| 212 | 3 | `static String pageOf(String name)` | The page an old name is on: Profit, Balance sheet and Capital & owners are Its books; any other name is itself. |
| 217 | 3 | `static String partOf(String name)` | The part of Its books an old page name lands on, or null for a name that is not one of the three. |
| 240 | 1 | `void target(String key, Node node)` | A node a door can land on, by its key (the central bank's dials name theirs). |

### one way to write each number (lines 262-289)

| line | len | member | says |
|---:|---:|---|---|
| 265 | 6 | `static String defaultShare(double pd)` | A default rate, which runs from the curve's far tail to all of it: "under 0.1%" rather than a "0.0%" that reads as none, "x.x%" to 99.9%, then "all". |
| 273 | 4 | `static String yearWords(Bank bank)` | "the last 12 months", or as many as the bank has lived. |
| 279 | 1 | `static String pts(double spread)` | A spread for a chip: "+2.06 pts", "−0.22 pts" - Money.points() shortened. |
| 282 | 1 | `static String mv(double thousands)` | Money signed for a movement, with a true minus: "+$851,963", "−$81,238", "$0" (Money.signed(), never negated). |
| 285 | 1 | `static String m(double thousands)` | Money with a true minus when below nothing, abbreviated: "−$2.1M". |
| 288 | 1 | `static String mFull(double thousands)` | ...with every digit. |

### the frame (lines 290-417)

| line | len | member | says |
|---:|---:|---|---|
| 297 | 24 | `void showBankMenu()` | The tab's entry point: the place the switch is on (`side`), which is the commercial bank's Overview or the page behind it the player was on until another is picked, the central bank's pages or the bond market (UX22; t... |
| 330 | 51 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the bond market when `side` is BONDS (UX22), the page o... |
| 383 | 1 | `boolean switched()` | Whether the page open has the Summary \| Statement switch the sector pages share (0.7.74, D9): Profit and Balance sheet. |
| 386 | 23 | `void sections(VBox p, boolean fresh)` | The page open, in the panel's column or the wide page's: what must be acted on first, then its own. |
| 411 | 6 | `void pickView(boolean statement)` | The switch picked (0.7.74; Picture \| Statement on Its books since UX22): this page in the other view, at its top - one choice with the sector pages' (D1). |

### ITS BOOKS (UX22; mockups 11, 16 and 18 of study UX19C) (lines 418-606)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 6 | `void booksPage(VBox page)` | Its books, in the view the switch names: the jump chips over the Picture or the Statement. |
| 458 | 8 | `VBox jumpRow()` | The chips that jump to each part - Profit, The sheet, Capital & owners (Profit or loss and Financial position over the Statement) - the one last landed on lit. |
| 468 | 9 | `void jump(String part)` | A jump chip picked: the page scrolled to that part of itself, the chip lit. |
| 479 | 16 | `void booksPicture(VBox page, Bank bank)` | The Picture: the three parts, each a column of its own cards; in the panel the sheet's year ago, its owners and its record are docked. |
| 497 | 10 | `void booksStatement(VBox page, Bank bank)` | The Statement: the income statement, the statement of financial position and the capital's lines, each a part the jump chips land on. |
| 509 | 10 | `private VBox capitalLinesPart(Bank bank)` | Capital & owners over the Statement: its lines as the page printed them, behind "details" on the wide page, and the wide page's door in the panel. |
| 521 | 16 | `VBox sheetCard(Bank bank)` | THE SHEET AS ONE FLOW (mockup 18): where its money comes from and where it is, one band a line of bankSheet; a kind of loan opens Lending. |
| 557 | 9 | `static Sankey shortened(Sankey flow)` | A flow with its long names shortened (SHEET_SHORT), the full name moved to the tip. |
| 568 | 3 | `private void sheetDoor(String door)` | A node of the sheet's flow tapped: a kind of loan opens Lending. |
| 576 | 16 | `VBox yearAgoCard(Bank bank, boolean docked)` | THE SHEET A YEAR AGO (mockup 18), on its own scale, off the statement's other column - docked beside the panel, a card of the wide page's own row; where the year ago is not on file yet it says so. |
| 594 | 12 | `private VBox yearAgoRows(SectorStatements.Table t)` | The year ago's four lines, each with what it is now under it. |

### its statements, formal (0.7.74) (lines 607-916)

| line | len | member | says |
|---:|---:|---|---|
| 626 | 37 | `private VBox statementBlock(Bank bank, boolean income)` | One of the bank's two statements as the Statement view draws it (UX22, mockup 16): its title block, the toolbar (the change and the share, Wide), the table and, under it, "lines at nothing" and, in the panel's width, ... |
| 671 | 11 | `private Button nilButton(String key, int count, boolean open)` | A statement's "lines at nothing" (mockup 16's chip): how many it leaves off, and the way to show them dimmed in their places. |
| 684 | 4 | `static Bank.Sheet sheetLineOf(String id)` | The sheet line a statement row is, by its id ("bs.RESERVES"), or null for a subtotal. |
| 696 | 48 | `VBox bankRatios(Bank bank, boolean sheet)` | Its ratios (spec 4.5), on the income statement: net interest margin, cost to income, the fees' share, provisions over what it has lent, return on equity and its payout; on the sheet: its capital over its weighted book... |
| 746 | 4 | `void pick(String name)` | A chip picked: the Overview, or a page at its top. |
| 752 | 3 | `void openPage(String page)` | Opens one page behind the Overview, at its top - the Overview's cards, and the inbox's "defaults" notice (0.7.8). |
| 757 | 14 | `void open(String page, String target)` | ...scrolled to a card on it (0.7.33: the doors land where the line is decided). |
| 773 | 7 | `void openOverview()` | The commercial bank's Overview, at its top. |
| 785 | 9 | `void openBonds()` | The bond market, the switch's third place (UX22): at its top coming from another place, and where it stands (a bond picked from its list, a box typed in) when the market is on show, so the page keeps its scroll. |
| 796 | 1 | `void openCentral(String page)` | One page of the central bank, at its top (CBK1): a chip, the switch, a door on its Overview. |
| 799 | 14 | `void openCentral(String page, String target)` | ...scrolled to a card on it: a dial's, for a door that names one (UX12). |
| 819 | 3 | `private void toTop()` | The page on show scrolled to its top (KP5): a chip, the switch or a door picked draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page the pick ... |
| 824 | 25 | `private void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (FinancesScreen's, 0.7.32). |
| 854 | 3 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 870 | 4 | `static String pageInfo(String page)` | A page's (i) by its name. |
| 886 | 6 | `HBox head()` | The head: "Bank" with the money blue's swatch, a way back to the commercial bank's Overview, and the place the switch is on - "Bank › The commercial bank", whose second word is a way back to the Overview on a page beh... |
| 894 | 1 | `Label failsDoor()` | The door to the treasury's setting for a failed bank. |
| 897 | 4 | `String pageSaid()` | The open page's (i): the bond market's, the central bank's page's, the Overview's lead or the commercial bank's page's. |
| 903 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its areas and pages, at its top (FinancesScreen.openPolicy()'s). |
| 912 | 4 | `void openSector(String key, String page)` | One sector's books, on one of its pages (Sectors › it › Cash & debt). |

### THE BANK'S SWITCH (UX22; mockups 5, 7 and 12 of study UX19C) (lines 917-975)

| line | len | member | says |
|---:|---:|---|---|
| 932 | 14 | `HBox placeSwitch()` | The switch: the three places in equal cells on one ground, the one the tab is on raised, each with its icon. |
| 948 | 20 | `private Button placeCell(String name, String svg, boolean on)` | One place of the switch: its icon and its name, lit while the tab is on it. |
| 970 | 5 | `void pickPlace(String name)` | A place of the switch picked: its first page, at its top. |

### THE BOND MARKET (UX22; moved from Finances) (lines 976-999)

| line | len | member | says |
|---:|---:|---|---|
| 988 | 1 | `void bondsPage(VBox p)` | The bond market's page, in the panel's column or the wide page's. |
| 991 | 8 | `List<PanelPieces.Figure> bondFigures()` | The bond market's four figures as the panel's cells (FinanceFigures.bonds, the head of the page where it stood in Finances). |

### the stance (lines 1000-1132)

| line | len | member | says |
|---:|---:|---|---|
| 1003 | 9 | `static String stanceTone(Bank bank)` | Good at or over its target, a warning while it rebuilds or its capital plan holds it over the minimum (BKH1), bad under the minimum or failed. |
| 1014 | 3 | `boolean bankNotOpenYet(Bank bank)` | A Commercial Bank stands that the first month has not opened yet (PT1): Bank itself still counts no branch. |
| 1019 | 3 | `String stanceNow(Bank bank)` | The stance's chip, "NOT OPEN YET" while a standing bank waits for the first month, else stanceWord(). |
| 1024 | 9 | `static String stanceWord(Bank bank)` | The stance in a word or three, on its chip (the spec's D18). |
| 1040 | 27 | `HBox statusStrip(boolean fresh)` | THE STATUS STRIP, on every page behind the Overview: the stance as a chip and the four figures across the top of every page until 0.7.33 - profit, the binding capital ratio, prime with its move on last month, and what... |
| 1072 | 6 | `static void restPip(Region pip)` | A figure that does not pop at this draw (KP5): the pop the last draw gave it stopped, and the figure at rest - a pop stopped half way leaves it half grown. |
| 1080 | 7 | `Runnable[] stripDoors()` | Where each of the status strip's four goes. |
| 1089 | 3 | **type** `record Cell(String label, String value, String note, String tone, String where, String brief)` | One figure of a strip or the scorecard, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes; `brief` is the note in the panel's width (UX12). |
| 1090 | 1 | `Cell(String label, String value, String note, String tone, String where)` _(in BankScreen.Cell)_ |  |
| 1094 | 16 | `List<Cell> stripCells()` | The status strip's four (pure: the probe reads them as the strip shows them). |
| 1112 | 5 | `static String capitalFigure(Bank bank)` | The binding ratio as the gauge and the strip write it: "failed", "—" with nothing lent, else "14.1%". |
| 1119 | 13 | `String primeChange()` | PRIME's move on last month, from History's last two points: "▲ 0.25 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). |

### the action cards (lines 1133-1226)

| line | len | member | says |
|---:|---:|---|---|
| 1143 | 36 | `List<Node> actionCards()` | What the player must act on or know of first, at the top of the pages a notice or an alert opens on (the choice, the Overview, Capital & owners); on the bank's other pages one line each and the door to its card (UX12:... |
| 1185 | 1 | `boolean actsWhole()` | Whether the page open draws the action cards whole: the Overview, where a notice and an alert land, and Capital & owners, which measures them. |
| 1188 | 3 | `private void act(List<Node> out, String key, String svg, String tone, String title, Runnable go, Supplier<VBox> card)` | One of the action cards: whole where the page open draws them, a line with its door everywhere else (UX12). |
| 1193 | 10 | `static HBox actionLine(String svg, String tone, String title, Runnable go)` | An action card's line: its icon square, its title in its verdict's colour and the chevron; the whole of it the door to the card. |
| 1205 | 14 | `static VBox actionCard(String svg, String tone, String title, String line, String whole, Node act)` | One action card: its icon square, its title, one line with the whole behind an (i), and what to press (null: nothing), on the raised ground with a 3 px top edge in `tone`. |
| 1221 | 5 | `static String actionStyle(String tone)` | An action card's ground: the raised ground, its top edge 3 px in the verdict's colour. |

### the screen's own pieces (lines 1227-1467)

| line | len | member | says |
|---:|---:|---|---|
| 1230 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 1235 | 7 | `static Label words(String text, double size, String tone, boolean hand)` | ...with the hand when it is a door (KP2b: made so, not made without it and set again). |
| 1244 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 1253 | 17 | `static HBox cardHead(String svg, String colour, String title, String info, Node right)` | A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - LandScreen.worthCard()'s head, the spec's info card. |
| 1272 | 7 | `private static VBox headed(boolean narrow, String svg, String colour, String title, String info, Node right, Node...rows)` | A card whose head has `right` at its right on the wide page; in the panel the title has its line to itself and `right` is under it (UX12). |
| 1281 | 7 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. |
| 1290 | 4 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour. |
| 1300 | 12 | `static VBox doorCard(Runnable go, Node...rows)` | A card that opens somewhere: the accent edge under the pointer, and a click goes. |
| 1314 | 9 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1325 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1332 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1337 | 3 | `static Label statementNote(String text)` | A statement's note in a scope of its own (KP5): a note drawn only sometimes, or a table's rows in a number that changes, shifts no label after it. |
| 1342 | 3 | `static Label sentence(String text, String tone)` | A paragraph in the statement column, in a scope of its own for the same reason. |
| 1347 | 1 | `static Label line(String text)` | A plain line of words in a card, wrapping. |
| 1350 | 1 | `static Label muted(String text)` | ...muted. |
| 1353 | 5 | `static Label quiet(String text)` | A heading's quiet words at its right, never cut (Pieces.hint() at its own width). |
| 1360 | 1 | `static Label big(String text, String tone)` | A big figure on a card, in a colour. |
| 1363 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width (the spec's D15). |
| 1371 | 3 | `HBox openWide(String line, String...keys)` | "Open wide" over what the wide page has under its folds (UX12): the press opens them too, so what it named is on show. |
| 1376 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1382 | 12 | `static GridPane row(Node...cards)` | Cards side by side in equal columns, each as tall as the tallest. |
| 1396 | 11 | `static GridPane pairs(Node...cards)` | Cards two abreast in the panel (UX12): 257 px each in its 524, each as tall as the tallest. |
| 1409 | 3 | `static HBox swatch(String colour, String name, boolean ghost)` | A key's entry: a swatch and a name, the swatch outlined when `ghost`. |
| 1414 | 5 | `static javafx.scene.layout.FlowPane keyRow(Node...entries)` | A row of a key: entries with a gap, wrapping. |
| 1421 | 3 | `static Segment seg(double amount, String colour, String tip)` | A stretch of a segment bar with its tooltip. |
| 1426 | 3 | `static Segment seg(double amount, String colour, String label, String tip)` | ...with a label in it, drawn where it fits. |
| 1431 | 3 | `static Segment ghost(double amount, String colour, String tip)` | ...hollow: what a rate is built on, or a quote nobody pays. |
| 1436 | 3 | `static Tick tick(double at, String colour, String name, String tip)` | A named mark across a bar. |
| 1441 | 10 | `static Label chipTip(String text, String colour, String tip)` | A chip with a tooltip. |
| 1453 | 9 | `Region spark(String series, int n, String colour, double width, double height)` | The last `n` months of a History series, for a sparkline. |
| 1464 | 3 | `static String partTip(String name, double amount, double whole)` | A segment bar's tooltip line: "name  $X  (12.3%)". |

### THE OVERVIEW (0.7.33; the landing, "THE BANK AT A GLANCE", until then) (lines 1468-1510)

| line | len | member | says |
|---:|---:|---|---|
| 1492 | 18 | `void overviewPage(VBox page, boolean fresh)` | The Overview as mockup 7 of study UX19C draws it (UX22): the verdict on its capital gauge, four figures, what to watch, the six pages as doors and the ladder of its rates as bars; the trading desk is docked beside the... |

### the capital gauge (lines 1511-1603)

| line | len | member | says |
|---:|---:|---|---|
| 1514 | 17 | `static String capitalTip(Bank bank)` | The capital gauge's tooltip: both measures, the one that binds named (the old capital band's, since 0.7.11 round 2). |
| 1533 | 2 | **type** `record Gauge(String caption, String figure, String tone, String line, String key, String other, double valu...` | The gauge's words, worked out without drawing it (pure: the probe reads them). |
| 1537 | 22 | `Gauge gauge()` | The Overview's gauge: the measure that binds, as status() reads it (the spec's D4). |
| 1571 | 32 | `VBox capitalCard(Bank bank, boolean fresh)` | THE CAPITAL CARD: the ratio that binds at 28 px in its stance's colour, what it is of and its target, the bar in its band with the minimum, the target and the top marked (Pieces.bandBar()), the other measure in one mu... |

### the scorecard (lines 1604-1748)

| line | len | member | says |
|---:|---:|---|---|
| 1614 | 41 | `List<Cell> scorecardCells(List<CityNeeds.Need> all)` | The eight figures (pure: the probe reads them as the scorecard shows them): what it earned, what that returns its owners, its losses and HOW FULL it is (0.7.33: Bank.strain(), worded and coloured as NEEDS YOU's THE BA... |
| 1657 | 3 | `static String roeTone(Bank bank, double roe)` | A return on equity's colour (UX12): red below nothing, amber under what its owners want, and green only where Danger.profit() lets a profit be. |
| 1662 | 7 | `private Runnable[] scorecardDoors()` | Where each of the scorecard's eight goes. |
| 1674 | 31 | `Node figuresFour(List<CityNeeds.Need> all, boolean fresh)` | The four figures: in the panel the panel's cells, wide the scorecard's own, each a door. |
| 1710 | 15 | `VBox watchCard(List<CityNeeds.Need> all)` | WHAT TO WATCH (UX22, mockup 7): the lines of the scorecard that are flagged - a figure the model colours amber or red, the worst first - each a door to where it is decided, with its note under it and its figure at the... |
| 1727 | 21 | `private HBox watchLine(Cell c, Runnable go)` | One line to watch: a dot in the figure's colour, its words and the note under them, the figure at the right; the whole of it the door. |

### the rate ladder (lines 1749-2054)

| line | len | member | says |
|---:|---:|---|---|
| 1756 | 28 | `VBox ladderCard()` | The ladder's card: its head, its key, the rungs. |
| 1792 | 11 | `private static Rung stepInInfo(Rung r)` | A rung without its step pill or a long tag (UX12): their words lead its (i), unless the (i) already says them. |
| 1805 | 11 | `static String saversWhy(Bank.Ladder l)` | Why savers get what they get: the share its funding asks for, and whether its margin held them under it. |
| 1818 | 8 | `List<String> owing()` | The sectors that owe the bank or are shut out of it, in the registry's order. |
| 1828 | 1 | `String sectorIcon(String key)` | A sector's icon, by its key (Icons.ofSector()). |
| 1845 | 60 | `List<Rung> rungs()` | THE LADDER'S RUNGS (pure: the probe reads them), each drawn in its parts - the spec's D2 and D3. |
| 1913 | 78 | `List<Rung> borrowerRungs(Bank.Ladder l, boolean all)` | What each borrower pays (pure): the businesses that owe it or are shut out, each with its bonds under it when `all`; the families; the carry trade; an insured mortgage; and, when `all`, the city's paper. |
| 1993 | 38 | `Rung sectorRung(String name, Bank.Ladder l, BusinessDebtManager credit)` | A sector's rung: prime outlined, then its own risk, its record and the book's concentration (the spec's D2; B4 named the concentration). |
| 2033 | 21 | `Rung bondRung(String name, double y, Bank bank, BusinessDebtManager credit, BondMarket market)` | A sector's bond: what the bank would hold one at, over its loan's rate, a tick at what its bonds pay (BondMarket.bankYield(), 0.7.12). |

### the pages behind it (lines 2055-2141)

| line | len | member | says |
|---:|---:|---|---|
| 2058 | 1 | **type** `record PageCard(String name, String icon, String blurb, String figure, String sub, String tone, String series)` | One page as a card on the Overview, worked out without drawing it (pure: the probe reads them). |
| 2061 | 31 | `List<PageCard> pageCards()` | The six (the landing's rows until 0.7.33, the spec's L16): what each holds and its headline. |
| 2094 | 11 | `private String payoutPolicy(Bank bank)` | The dividend rule is not a promise of a payment this month. |
| 2106 | 14 | `VBox pagesBehind()` | THE PAGES BEHIND IT: the six as doors (UX22, mockup 7), three to a row, each with its icon, its headline, its name and its line; wide, with a year of its line. |
| 2125 | 16 | `private VBox pageCard(PageCard p, boolean spark)` | One of the six, as a door: its icon and its headline, its name, the line under it, and wide a year of its line; what the page holds is its tip; a click opens it. |

### PROFIT (lines 2142-2176)

| line | len | member | says |
|---:|---:|---|---|
| 2161 | 15 | `VBox profitPart(Bank bank)` | Its profit, the first part of Its books' Picture (UX22, mockup 11): the waterfall read down, the four cards under it and the line to the trading desk. |

### the waterfall (lines 2177-2330)

| line | len | member | says |
|---:|---:|---|---|
| 2180 | 1 | **type** `record Walk(List<Step> steps, List<String> nothing)` | The waterfall worked out without drawing it (pure: the probe reads it): its steps, and the lines at nothing named in a line under it. |
| 2194 | 65 | `Walk walk(boolean year)` | FROM WHAT IT EARNED TO WHAT IT KEPT (pure): the income statement's lines as steps, this month or over the year (Bank.thisMonth(), overYear()); the four totals are the model's own (NET_INTEREST, PRE_TAX, NET, RETAINED)... |
| 2261 | 4 | `void step(List<Step> steps, List<String> nothing, String name, double amount, String icon, List<Slice> parts, String tip)` | A plain step of the walk: up in the money blue, down in its dark step; at nothing, named instead. |
| 2267 | 11 | `void step(List<Step> steps, List<String> nothing, String name, double amount, String icon, List<Slice> parts, String tip, Runna...` | ...with a door of its own (null: the statement under "details"). |
| 2280 | 3 | `void total(List<Step> steps, String name, double amount)` | A total of the walk, the model's own figure, drawn from zero: neutral, red under nothing. |
| 2285 | 7 | `void openStatement()` | The income statement, in the Statement view of Its books (UX22), scrolled to. |
| 2297 | 33 | `VBox waterfallCard(Bank bank)` | The waterfall's card: its head with the toggle, the walk, and what was nothing. |

### the four cards (lines 2331-2381)

| line | len | member | says |
|---:|---:|---|---|
| 2337 | 7 | `VBox marginCard(Bank bank)` |  |
| 2345 | 12 | `VBox costsCard(Bank bank)` |  |
| 2358 | 12 | `VBox roeCard(Bank bank)` |  |
| 2371 | 10 | `VBox yearCard(Bank bank)` |  |

### the trading desk (lines 2382-2513)

| line | len | member | says |
|---:|---:|---|---|
| 2385 | 7 | `boolean deskShows(Bank bank)` | Whether the desk card shows: it holds something, or traded or was paid this month. |
| 2400 | 58 | `VBox deskCard(Bank bank, boolean docked)` | THE TRADING DESK as a card of the dock's shape (UX22, mockup 7; a card of Profit until then): what it holds, what it made this month and what of that was the re-mark as three figures; its book and its largest holding ... |
| 2460 | 13 | `private VBox deskLines(Bank bank)` | The desk's lines: only those that are something, each a scope keyed by its words, as a line that comes shifts none after it. |
| 2475 | 6 | `VBox deskDoor(Bank bank)` | Profit's door to the desk (UX22): the desk's month in a line and the way to the Overview, where the desk is docked. |
| 2482 | 4 | `private static void deskLine(VBox lines, String label, double amount, String figure, String tone)` |  |
| 2488 | 25 | `String deskInfo(Bank bank)` | The desk card's (i): its orders on the book and, when it lost on the re-mark, why (Profit 968-997). |

### the statement, under details (lines 2514-2808)

| line | len | member | says |
|---:|---:|---|---|
| 2523 | 133 | `VBox profitStatement(Bank bank)` | The income statement as the page printed it until 0.7.33, verbatim (the spec's R1-R12, D15): this month against last, every line opening into what it is made of, then what it did with it, the last twelve months, and t... |
| 2658 | 4 | `HBox line(Bank bank, String label, Bank.Line which, boolean known, boolean out, Formats.Unit unit)` | One statement line, this month and last - negated for money going out. |
| 2664 | 4 | `VBox total(Bank bank, String label, Bank.Line which, boolean known, Formats.Unit unit)` | One total, this month and last. |
| 2674 | 9 | `static Formats.Unit profitUnit(Bank bank)` | The one unit the income statement's two columns take (UX8): what the largest of its rows in either month needs. |
| 2685 | 9 | `static Formats.Unit sheetUnit(Bank bank)` | The one unit the balance sheet's columns take (UX8), its key's and the statement's: what the largest of its rows needs, now or a year ago. |
| 2696 | 5 | `private static Formats.Unit sheetUnit(double[] now, double[] then, double...beside)` | ...of these rows, in Bank.Sheet's order, and the totals and the line beside them, in thousands. |
| 2703 | 4 | `void year(VBox column, Bank bank, String label, Bank.Line which, boolean out)` | One line of the year, negated for money going out. |
| 2717 | 91 | `VBox deskDetail(Bank bank)` | THE TRADING DESK, opened (2026-09-18, and so it foots). |

### BALANCE SHEET (0.7.13) (lines 2809-3179)

| line | len | member | says |
|---:|---:|---|---|
| 2839 | 13 | `VBox sheetPart(Bank bank)` | Its sheet, the second part of Its books' Picture (UX22, mockups 11 and 18): the sheet as one flow, the deposits it holds beside it and its equity in parts; the year ago is docked beside the panel, and a card of the wi... |
| 2854 | 1 | **type** `record SheetPart(Bank.Sheet line, String name, String colour, boolean ghost)` | One line of the sheet as the bars and the key draw it: the line, its name, its colour, whether it is outlined. |
| 2879 | 2 | **type** `record SheetBars(List<Segment> owns, List<Tick> ownsTicks, List<Segment> owes, List<Tick> owesTicks, double...` | The two bars worked out without drawing them (pure: the probe reads them): their segments and ticks, their words, and the one scale. |
| 2883 | 71 | `SheetBars sheetSegments()` | WHAT IT OWNS · WHAT IT OWES, AND WHAT IS ITS OWNERS' (pure; the spec's D6). |
| 2956 | 5 | `String sheetInfo(Bank bank)` | The hero's (i): what the two bars are, and the year ago's note when it is not on file (the spec's B7). |
| 2963 | 37 | `VBox sheetHero(Bank bank)` | The hero card: the two bars and, under them, every line in two columns. |
| 3005 | 14 | `private VBox panelKey(Bank bank, Formats.Unit unit)` | The key in the panel (UX12): what it has, then what it owes and its own, each line its name and its figure, those at nothing left out. |
| 3021 | 13 | `private void keyLine(VBox into, Bank bank, SheetPart p, Formats.Unit unit)` | One line of the panel's key, in a scope keyed by its sheet line; nothing at all for a line that shows as nothing. |
| 3035 | 3 | `private static HBox keyTotal(String label, double now, Formats.Unit unit)` |  |
| 3040 | 9 | `private static Region sheetSwatch(SheetPart p)` | A key line's swatch: the colour of its part of the bar, outlined where the part is. |
| 3055 | 8 | `static Label moveFigure(String words)` | A line's move as the key writes it, at the right of its figure. |
| 3065 | 7 | `static String moved(double now, double then, boolean known, Formats.Unit unit)` | A line's move on a year ago: "▲ 1.2", "▼ 3.4" in the key's unit, nothing when none is on file or it did not move. |
| 3074 | 34 | `Node legendRow(Bank bank, SheetPart p, boolean known, Formats.Unit unit)` | One line of the key: its swatch, its name with its sentence behind an (i), its figure now and its move on a year ago; the loans and the interim financing open by sector in place. |
| 3110 | 11 | `Node legendTotal(String label, double now, double then, boolean known, Formats.Unit unit)` | A total under a column of the key. |
| 3123 | 16 | `VBox bySector(Bank bank, Bank.Sheet line, boolean known, Formats.Unit unit)` | The loans or the interim financing by sector, this month and a year ago - null for a line that does not open. |
| 3141 | 38 | `String sheetSaid(Bank bank, Bank.Sheet line)` | Each line's sentence (the statement's said()s, Balance sheet 1029-1130): the key's (i)s and the statement's openings. |

### beside the sheet (lines 3180-3216)

| line | len | member | says |
|---:|---:|---|---|
| 3187 | 29 | `VBox besideTheSheet(Bank bank)` | BESIDE THE SHEET: the city's own deposits as one bar, what it has lent on them, and how big they are against the sheet. |

### its equity in parts (lines 3217-3284)

| line | len | member | says |
|---:|---:|---|---|
| 3220 | 57 | `VBox equityParts(Bank bank)` | ITS EQUITY IN PARTS: the city's preferred, paid in and retained, now and a year ago, on one scale; a part below nothing drawn leftward in the spent grey. |
| 3279 | 5 | `private static Pieces.RankBar rank(double amount, double pos, double neg, String colour)` | A bar of the equity's parts on the card's one scale, kept: told its figures. |

### the statement, under details (lines 3285-3396)

| line | len | member | says |
|---:|---:|---|---|
| 3288 | 94 | `VBox sheetStatement(Bank bank)` | The balance sheet as the page printed it until 0.7.33, verbatim (the spec's B1-B7, D15). |
| 3384 | 3 | `VBox sheetLine(Bank bank, String label, Bank.Sheet line, boolean known, VBox detail, Formats.Unit unit)` | One line of the balance sheet, this month and a year ago, opening into its detail. |
| 3388 | 3 | `VBox sheetLine(Bank bank, String label, Bank.Sheet line, boolean known, VBox detail, String word, Formats.Unit unit)` |  |
| 3393 | 3 | `static VBox said(String text)` | A line's detail that is a sentence. |

### LENDING (lines 3397-3475)

| line | len | member | says |
|---:|---:|---|---|
| 3415 | 42 | `void lendingPage(VBox page)` |  |
| 3459 | 5 | `String stanceInfo(Bank bank)` | The capital-lets-it-lend note (Lending 1449), behind the tip of the figure that says it (UX22). |
| 3466 | 9 | `private String[] stanceParts(Bank bank)` | The stance's word and its words: what the book's "IT LENDS" figure says and its tip (UX22; the stance row and its panel form are gone). |

### the book (lines 3476-3539)

| line | len | member | says |
|---:|---:|---|---|
| 3479 | 1 | **type** `record BookPart(String name, double amount, String colour)` | One borrower's part of the book (pure). |
| 3482 | 17 | `List<BookPart> bookParts()` | THE BOOK by borrower (pure): the sheet's loan lines, the bonds among them, so they foot to Bank.getBook() (B3). |
| 3504 | 35 | `VBox bookCard(Bank bank)` |  |

### the borrowers (lines 3540-3583)

| line | len | member | says |
|---:|---:|---|---|
| 3543 | 3 | **type** `record Borrower(String key, boolean shut, int blockedMonths, double rate, double spread, double owesBank, d...` | One business as its card shows it (pure: the probe reads them). |
| 3548 | 21 | `List<Borrower> borrowers()` | The businesses the old table listed (Lending 1243): owing, shut out, set aside against, or written off this month. |
| 3571 | 12 | `static String borrowersInfo()` | The businesses' note (Lending 1280): its short line on the section's head, and the whole behind its (i). |

### who owes it, as rows (UX22; mockup 8 of study UX19C) (lines 3584-4040)

| line | len | member | says |
|---:|---:|---|---|
| 3605 | 12 | `List<Borrower> ordered(List<Borrower> owing)` | The borrowers in the order the player asked, the worst first by default: a business in stage 2, then one shut out, then the more it is leveraged. |
| 3619 | 4 | `Borrower pickedBorrower(List<Borrower> rows)` | The borrower whose card is docked: the one picked while it is a row, else the first row. |
| 3625 | 6 | `java.util.Set<String> stageTwo()` | The sectors whose borrowing is in stage 2, in the registry's order: what the map by credit stage lights. |
| 3636 | 5 | `MapBuildings.Lit litSet()` | What Lending lights on the map while its switch is on and the page is in the panel (MapCards.pageSet()): the buildings of every borrower in stage 2, in amber, the sound ones not lit. |
| 3643 | 4 | `List<String> creditLegend()` | The map's legend lines under its kinds (MapCards.toneLines()): which sectors are lit, and that the sound ones are not. |
| 3649 | 1 | `boolean lendingOpen()` | Whether the commercial bank's Lending is the page open. |
| 3652 | 3 | `static String leverageWords(double leverage)` | A business's leverage in its row: a figure too small for two decimals is "under 0.01×", as its bar draws it. |
| 3657 | 3 | `static String leverageTone(double leverage)` | A business's leverage against the model's two lines: red at the default point, amber past the watch line, else no verdict. |
| 3662 | 3 | `static String stageTone(Borrower b)` | A business's colour by its stage: red shut out, amber in stage 2, else the businesses'. |
| 3667 | 14 | `List<Cell> lendingCells()` | The four figures at the head of Lending, worked out without drawing them (pure: the probe reads them): the book, what is set aside, the losses as a rate, and whether it lends. |
| 3683 | 3 | `private Runnable[] lendingDoors()` | Where each of Lending's four goes. |
| 3688 | 11 | `List<PanelPieces.Figure> lendingFigures()` | Lending's four in the panel: the cells as the panel's figures, each a door, the stance's whole sentence and its (i) behind "IT LENDS". |
| 3701 | 12 | `HBox lendingStrip()` | Lending's four wide, as the status strip stands under the head of the bank's other pages. |
| 3725 | 87 | `VBox borrowersSection(Bank bank)` | WHO OWES IT (UX22, mockup 8): a row a business, in the order the switch has - the worst first, by stage - each with its sector's icon, what it pays over prime, its leverage on a small bar with the model's two lines, w... |
| 3814 | 9 | `private HBox tintRow()` | The switch that lights the map by credit stage, in the panel under the rows' head: on, it says which borrowers are lit. |
| 3825 | 12 | `private Label tintSwitch()` | "Its buildings lit" (Icons.MAPTINT): the switch of the map by credit stage, amber while it is on; pressed it is on or off, the page drawn again. |
| 3839 | 9 | `private static String borrowerSays(Borrower b)` | A borrower's sentence under its name: what its firms do, its bonds, how often it went under, how long it has been shut out. |
| 3850 | 5 | `private static Label stageChip(Borrower b)` | A borrower's stage as its row says it: "shut" past the whole write-down, else "stage 2 · 99%" with the share of its firms past the line, or "stage 1". |
| 3860 | 49 | `private HBox lendingRow(Borrower b, boolean first, boolean picked)` | One borrower as a row: its sector's icon, its name over what it says, what it pays and over prime, its leverage on a bar with the model's two lines (the watch line and the default point), what it owes over its stage. |
| 3914 | 12 | `private static Label stageStep(String words, boolean on, String tone)` | One step of a stage's scale: its words in a box, lit in the stage's tone while the borrower is in it. |
| 3933 | 39 | `VBox borrowerDock(Borrower b, boolean docked)` | A borrower's card as the dock shape has it (UX22, mockup 8): its owing, its price over prime, its leverage and its defaults as four figures; its stage on a scale of three steps - sound, past the line, shut out (the mo... |
| 3974 | 41 | `VBox landlordsCard(Bank bank)` | THE LANDLORDS: their insured mortgages (Lending 1309-1344), part of what the businesses owe. |
| 4017 | 4 | `private static void moneyLine(boolean narrow, VBox c, String label, double amount, String tone)` | A card's line of money: on the wide page always, in the panel only when it is something (UX12). |
| 4027 | 13 | `VBox familiesCard(Bank bank)` | THE FAMILIES: what they owe in all (Lending 1347-1369) and, since HO1, what of it is on their homes and insured, shown while they owe or something is set aside. |

### THE CARD AND THE MORTGAGE BOOKS (HO5; docs/studies/spec-credit-housing.md 7, HO3's row) (lines 4041-4137)

| line | len | member | says |
|---:|---:|---|---|
| 4057 | 5 | `static boolean cardBookShows(HousingView.Credit k)` | The families' cards draw while the book, what is late or set aside, or the month's drawing, repaying or discharge is something (REV-HO5). |
| 4067 | 6 | `static boolean mortgageBookShows(HousingView.Credit k, HousingView.Owning o)` | ...and the families' mortgages while the book, what the owners or the cohorts owe, the arrears, or the month's lending, repaying, interest, loss, claim or default sales are something; owners who owe nothing on their h... |
| 4075 | 7 | `private static void wordsLine(boolean narrow, VBox c, String label, boolean shown, String value, String tone)` | A card's line of words: on the wide page always, in the panel only when `shown` (UX12). |
| 4084 | 17 | `VBox cardBookCard(HousingView.Homes h)` | THE FAMILIES' CARDS: what they owe on the card, its rate under the cap, what is late, set aside, drawn and repaid, and what was discharged. |
| 4106 | 31 | `VBox mortgageBookCard(HousingView.Homes h)` | THE FAMILIES' MORTGAGES: what they owe on their homes, insured and not, who owes it, its rate and a new loan's, the loan to value, the homes behind, the month's lending and what the defaults cost. |

### THE LOANS THE BANK SOLD (LP1; docs/studies/spec-credit-housing.md 2.5) (lines 4138-4200)

| line | len | member | says |
|---:|---:|---|---|
| 4150 | 6 | `static boolean soldLoansShow(Bank bank)` | The card of the loans sold draws while the buyers are owed something, or the month has a sale, servicing, interest passed on or a loss the buyers bore (LP1). |
| 4158 | 6 | `static String buyersSay(LoanPackage.Book sold, LoanPackage.Kind kind, String loans)` | What the card says of a kind whose buyers stay away (appetite 0), or take less of what the bank offers (under 1); null where they take all. |
| 4166 | 21 | `VBox soldLoansCard(Bank bank)` | THE LOANS THE BANK SOLD: what the buyers are still owed, by kind and by buyer, and the month's sales, gain, servicing, interest passed on and losses borne. |
| 4189 | 11 | `VBox carryCard(Bank bank)` | THE CARRY TRADE: what foreigners have borrowed here to hold abroad (the Overview's rung, Balance sheet's line). |

### set aside, written off (lines 4201-4233)

| line | len | member | says |
|---:|---:|---|---|
| 4203 | 16 | `VBox setAsideCard(Bank bank)` |  |
| 4223 | 10 | `VBox writtenOffCard(Bank bank)` |  |

### how the next loan is priced (lines 4234-4301)

| line | len | member | says |
|---:|---:|---|---|
| 4240 | 9 | `String pricingInfo(Bank bank)` |  |
| 4251 | 9 | `private static HBox swatchLine(String colour, String name, String figure)` | A line of a panel card's key: the swatch of a part, its name at the left and its figure at the right (UX12). |
| 4262 | 39 | `VBox pricingCard(Bank bank)` | HOW THE NEXT LOAN IS PRICED: prime as its four parts, each named, then a row a borrower. |

### the tables, under details (lines 4302-4589)

| line | len | member | says |
|---:|---:|---|---|
| 4309 | 233 | `VBox lendingTables(Bank bank)` | The old page's tables and lines, verbatim (the spec's N2, N6, N7, N9, N11; D15), with B9's fix - the businesses' first column is what each owes THE BANK - and B2's: no green or amber on what is not a verdict. |
| 4544 | 12 | `static String bookName(Bank.Book book)` | What the weight table calls each book. |
| 4558 | 31 | `VBox bondsHeld(Bank bank)` | THE BUSINESSES' BONDS IT HOLDS (0.7.12), verbatim, under their own fold - the Overview's bond rungs open it. |

### FUNDING (lines 4590-4750)

| line | len | member | says |
|---:|---:|---|---|
| 4608 | 21 | `void fundingPage(VBox page)` |  |
| 4634 | 2 | **type** `record FundingBars(List<Segment> banked, List<Tick> bankedTicks, List<Segment> funds, String bankedWords, S...` | The two bars worked out without drawing them (pure: the probe reads them). |
| 4638 | 38 | `FundingBars fundingBars()` | WHAT THE CITY HAS BANKED and WHAT FUNDS ITS BOOK (pure), each on its own scale. |
| 4678 | 37 | `VBox fundingHero(Bank bank, Bank.Ladder l)` | The hero: the two bars, each with its words at the left and its key under it. |
| 4717 | 3 | `private HBox ownUnder(Bank bank)` | The legend's line of a capital under nothing, in red. |
| 4722 | 11 | `private HBox foreignLine(Bank bank)` | The money from abroad in its funding, in the model's own tone (Danger.foreignFunding) with a door to Trade's reserves: the line that replaces the amber card (UX12). |
| 4735 | 3 | `static HBox fundingRow(String words, Node bar)` | One of the hero's rows: its words in a column at the left, the bar taking the rest. |
| 4740 | 10 | `static HBox fundingRow(String words, Node bar, double wide)` | ...with the column `wide` px (the panel's is narrower). |

### the three cards (lines 4751-4880)

| line | len | member | says |
|---:|---:|---|---|
| 4754 | 4 | `static String saversShareInfo()` | What savers are paid's note (Funding 1712). |
| 4760 | 33 | `VBox saversCard(Bank bank, Bank.Ladder l)` | SAVERS: the policy rate, the share its funding asks it to pass on, the rate it chose and what it paid - a ladder of four - and what that paid this month. |
| 4795 | 5 | `static VBox saversStep(String what, String figure, String under)` | One step of the savers' ladder: its words over its figure. |
| 4802 | 15 | `VBox centralBankCard(Bank bank, Bank.Ladder l)` | THE CENTRAL BANK: its reserves there and what they earned, and what it borrowed overnight and what that cost - red while it borrows. |
| 4819 | 22 | `private VBox centralBankPanel(Bank bank, Bank.Ladder l)` | THE CENTRAL BANK in the panel (UX12): the two rates always, the lines of what it holds or borrowed there when they are something, and one line when there is nothing at all. |
| 4843 | 28 | `VBox canCarryCard(Bank bank)` | WHAT IT CAN CARRY: what its capital carries and what its deposits carry on one scale, the tighter marked BINDS, its weighed book against them, and how full that is. |
| 4873 | 7 | `static VBox carryLine(String words, double amount, double scale, boolean binds, List<Tick> ticks)` | One of what it can carry's two bars: its words, the bar on the card's scale with the book's weight ticked, and BINDS on the tighter. |

### the branches (lines 4881-5011)

| line | len | member | says |
|---:|---:|---|---|
| 4884 | 1 | **type** `record Verdict(String words, String tone, boolean build)` | The branch verdict worked out without drawing it (pure: the probe reads it, BankCheck asserts the planner it reads). |
| 4893 | 8 | `Verdict branchVerdict()` | WOULD ANOTHER ONE PAY? |
| 4903 | 7 | `String branchesInfo()` | The branches' notes (Funding 1801, 1848): a branch's cost, and the test run the other way. |
| 4918 | 83 | `VBox branchesCard(Bank bank)` | ITS BRANCHES, BY THEIR CUSTOMERS (0.7.19) as a card: the customers a branch against what one serves as a ring; a branch's fees against what one past the first costs; the two questions, the investors' verdict, whether ... |
| 5003 | 8 | `static HBox question(String words, boolean yes)` | One of the branch questions: a tick or a cross, and the words. |

### the lines, under details (lines 5012-5136)

| line | len | member | says |
|---:|---:|---|---|
| 5015 | 121 | `VBox fundingLines(Bank bank, Bank.Ladder l)` | The Funding page's lines as it printed them until 0.7.33, verbatim (the spec's F1-F7), with B2's colours and B6's verdict. |

### CAPITAL & OWNERS (lines 5137-5375)

| line | len | member | says |
|---:|---:|---|---|
| 5158 | 33 | `VBox capitalPart(Bank bank)` | Its capital and its owners, the third part of Its books' Picture (UX22, mockup 11): both ratios on their bands, what it does with its profit and how its equity moved, then - on the wide page, in its own column - its o... |
| 5193 | 6 | `private VBox stakeRow()` | The city's stake in the bank as a line: a chip, what it is and its (i) (Capital 2002). |
| 5204 | 74 | `VBox ownersDock(Bank bank)` | ITS OWNERS docked beside the panel (UX22, mockup 11; a card of Capital & owners in the panel until then): who holds the shares, the market as figures in two rows, the price chart at the card's width, and the city's st... |
| 5283 | 23 | `VBox sharePriceCard()` | WHAT A SHARE HAS BEEN WORTH, on the panel's page under the capital (UX22): the quote against what the register reckons, and the way to the order book. |
| 5313 | 3 | `static String bandInfo()` | The band's note (Capital 1896). |
| 5318 | 6 | `static String leverageInfo(Bank bank)` | The leverage measure's note (Capital 1910). |
| 5326 | 28 | `Gauge measureGauge(boolean leverage)` | One of the two gauges, worked out without drawing it (pure: the probe reads them): the risk-weighted ratio, or the leverage ratio when `leverage`. |
| 5356 | 19 | `VBox gaugeCard(Bank bank, boolean leverage)` | A gauge's card: its caption with BINDS on the larger requirement, the ratio, the bar in its band, the key, what it is of, and why the target is where it is. |

### payout, and how its equity moved (lines 5376-5466)

| line | len | member | says |
|---:|---:|---|---|
| 5379 | 7 | `static String payoutInfo()` | The payout rule (Capital 1948). |
| 5388 | 18 | `VBox payoutCard(Bank bank)` | PAYOUT: its decision; last month's profit after tax with what it paid and bought back on it; what it held over its target and the top; the year's. |
| 5411 | 30 | `List<Step> equitySteps()` | HOW ITS EQUITY MOVED, worked out without drawing it (pure): each cause as a step, at nothing left off, "Not accounted for" always. |
| 5445 | 21 | `VBox equityMovedCard(Bank bank)` |  |

### rescues, and the city's preferred (lines 5467-5576)

| line | len | member | says |
|---:|---:|---|---|
| 5473 | 5 | `VBox rescuesCard(Bank bank)` |  |
| 5483 | 8 | `VBox recordDock(Bank bank)` | ITS RECORD docked beside the panel (UX22, mockup 11; the rescues' card of Capital & owners in the panel until then): what it has been rescued for, with the month's decision, and the resolutions, as the wide page's res... |
| 5493 | 29 | `private List<Node> rescueLines(Bank bank, boolean narrow)` | The rescues' lines, for the card and the dock: times it has failed, what the city paid, what its creditors absorbed and the last five resolutions. |
| 5524 | 6 | `Label bankDecisionChip()` | The bank's first decision this month, in the order they were made - a rescue, the preferred offer - as a chip (the spec's section 5), or null. |
| 5532 | 5 | `static boolean preferredHasHistory(Bank bank)` | Whether the city's preferred has any history to show. |
| 5539 | 6 | `static String preferredInfo()` | The preferred's note (Capital 2046). |
| 5546 | 30 | `VBox preferredCard(Bank bank)` |  |

### the lines, under details (lines 5577-5722)

| line | len | member | says |
|---:|---:|---|---|
| 5580 | 136 | `VBox capitalLines(Bank bank)` | The Capital & owners page's lines as it printed them until 0.7.33, verbatim (the spec's C1-C8), with B2's colours. |
| 5718 | 4 | `void moved(VBox column, String label, double amount)` | One cause of the equity's movement, printed only when it moved it - plain since 0.7.33 (B2: it was green in and amber out). |

### THE RESCUE, WHEREVER THE PLAYER IS LOOKING. (lines 5723-5783)

| line | len | member | says |
|---:|---:|---|---|
| 5746 | 32 | `VBox bankRescue()` |  |
| 5780 | 3 | `static VBox rescueFigure(String caption, String value, String tone)` | One of the rescue's four figures: its caption over it. |

### THE BANK ASKS FOR PREFERRED (0.7.14) (lines 5784-5893)

| line | len | member | says |
|---:|---:|---|---|
| 5800 | 93 | `VBox preferredOffer()` |  |

### HISTORY (lines 5894-6085)

| line | len | member | says |
|---:|---:|---|---|
| 5927 | 102 | `void historyPage(VBox page)` |  |
| 6031 | 4 | `TimeChart.Line percentLine(HistorySave h, String key, String name, String colour)` | A line of a History series in per cent, read out as a rate. |
| 6037 | 4 | `TimeChart.Line moneyLine(HistorySave h, String key, String name, String colour)` | ...in money. |
| 6043 | 6 | `static TimeChart.Line flatLine(HistorySave h, String key, String name, double level, String colour, String unit)` | A reference line at one level for every month: what its owners want, the 100% line. |
| 6055 | 9 | `TimeChart chart(HistorySave h, List<TimeChart.Line> lines, String unit, List<YearBook.Band> bands, List<ChartModel.Flag> flags,...` | One of the charts, on the tab's window (it follows `leader` when there is one), without controls. |
| 6066 | 18 | `VBox smallCard(String originalTitle, String title, String info, String unit, TimeChart leader, HistorySave h, List<YearBook.Ban...` | A small chart's card: its title and (i), the chart following the rates' window, its key, and its statistics as chips - made in the card's own scope, which is keyed by its original title. |

