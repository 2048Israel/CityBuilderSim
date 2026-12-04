# BankScreen.java - 5,576 lines · 225 methods · 38 constants · interface

`ham/citybuildersim/ui/BankScreen.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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
> SINCE CBK1 (2026-11-26) the tab opens on a choice of the two banks (`side`,
> choicePage()), and everything above is the commercial bank's, behind "Bank
> › Commercial bank"; the central bank's pages are CentralBankScreen's, behind
> ... (1 more lines in the source)

**Uses:** [Palette](Palette.md) (692), [Bank](Bank.md) (429), [Kept](Kept.md) (303), [Icons](Icons.md) (90), [PanelPieces](PanelPieces.md) (51), [Formats](Formats.md) (39), [BusinessDebtManager](BusinessDebtManager.md) (27), [Exchange](Exchange.md) (24), [Equity](Equity.md) (24), [TimeChart](TimeChart.md) (20), [StatementView](StatementView.md) (17), [SectorScreen](SectorScreen.md) (17), [Ladder](Ladder.md) (14), [Danger](Danger.md) (13), [HistorySave](HistorySave.md) (13), [SectorStatements](SectorStatements.md) (10), [CityCalendar](CityCalendar.md) (10), [CityNeeds](CityNeeds.md) (10), [Sectors](Sectors.md) (10), [Game](Game.md) (9), [CentralBankScreen](CentralBankScreen.md) (7), [Pieces](Pieces.md) (7), [Mortgage](Mortgage.md) (7), [ChartModel](ChartModel.md) (6), [BuildScreen](BuildScreen.md) (6), [TreasuryFund](TreasuryFund.md) (6), [OrderBook](OrderBook.md) (5), [UserInterface](UserInterface.md) (4), [HouseholdBalance](HouseholdBalance.md) (4), [BondMarket](BondMarket.md) (4)... and 21 more

**Used by (12):** [BankPanel](BankPanel.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [SheetTable](SheetTable.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 124 | THE BANK (0.7.33): THE FRAME |
| 221 | · one way to write each number |
| 249 | · the frame |
| 359 | · its statements, formal (0.7.74) |
| 656 | THE CHOICE (CBK1, 2026-11-26) |
| 703 | · the stance |
| 844 | · the action cards |
| 942 | · the screen's own pieces |
| 1183 | THE OVERVIEW (0.7.33; the landing, "THE BANK AT A GLANCE", until then) |
| 1223 | · the capital gauge |
| 1307 | · the scorecard |
| 1405 | · the rate ladder |
| 1726 | · the pages behind it |
| 1797 | PROFIT |
| 1837 | · the waterfall |
| 2002 | · the four cards |
| 2054 | · the trading desk |
| 2201 | · the statement, under details |
| 2295 | · · and what it did with it |
| 2303 | · · the last twelve months |
| 2324 | · · as ratios |
| 2502 | BALANCE SHEET (0.7.13) |
| 2910 | · beside the sheet |
| 2949 | · its equity in parts |
| 3020 | · the statement, under details |
| 3032 | · · what it owns |
| 3058 | · · what it owes |
| 3075 | · · what is left |
| 3107 | · · beside the sheet |
| 3139 | LENDING |
| 3230 | · the book |
| 3297 | · the borrowers |
| 3667 | · set aside, written off |
| 3704 | · how the next loan is priced |
| 3780 | · the tables, under details |
| 3791 | · · the businesses |
| 3844 | · · who has stopped paying |
| 3888 | · · what it lent this month |
| 3905 | · · how the next loan is priced |
| 3958 | · · what the book weighs |
| 3988 | · · what concentration costs (0.7.12) |
| 4075 | FUNDING |
| 4241 | · the three cards |
| 4379 | · the branches |
| 4516 | · the lines, under details |
| 4522 | · · what is banked |
| 4531 | · · what it can lend against (0.7.19) |
| 4539 | · · what it pays savers |
| 4557 | · · its account at the central bank |
| 4573 | · · how it is funded |
| 4584 | · · what it can carry |
| 4606 | · · its branches |
| 4643 | CAPITAL & OWNERS |
| 4862 | · payout, and how its equity moved |
| 4957 | · rescues, and the city's preferred |
| 5050 | · the lines, under details |
| 5057 | · · its capital |
| 5071 | · · ...and against everything it has lent (0.7.11, round 2) |
| 5082 | · · what it does with its profit |
| 5103 | · · how its equity moved |
| 5142 | · · its owners |
| 5148 | · · its rescues |
| 5169 | · · the city's preferred |
| 5192 | THE RESCUE, WHEREVER THE PLAYER IS LOOKING. |
| 5256 | THE BANK ASKS FOR PREFERRED (0.7.14) |
| 5370 | HISTORY |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 159 | `BankScreen.COMMERCIAL` | `"Commercial bank", CENTRAL = "Central bank"` | The commercial bank's side of the tab, and the central bank's: what `side` is set to when one of them is open (CBK1). |
| 165 | `BankScreen.BANK_PAGES` | `"The bank's pages"` | null is the Overview; BANK_PAGES, the pages behind it |
| 167 | `BankScreen.BANK_HOME` | `"Profit"` | The page behind the Overview that is lit until the player picks another; the rail's bank icon resets to it. |
| 171 | `BankScreen.CAPITAL` | `"Capital & owners"` | The page of its capital and its owners, where the gauge of its minimum is. |
| 174 | `BankScreen.BANK_PAGE_NAMES` | `{ "Profit", "Balance sheet", "Lending", "Funding", CAPITAL, "History" }` | The six pages behind the Overview, in the chip strip's order: the balance sheet beside the income statement since 0.7.13. |
| 178 | `BankScreen.OVERVIEW` | `"Overview"` | The strip (0.7.33): the Overview first - it was the landing, with a button back to it at the foot of every page - then the six. |
| 180 | `BankScreen.CHIPS` | `{ OVERVIEW, "Profit", "Balance sheet", "Lending", "Funding", CAPITAL, "Histor...` | ...the strip's seven chips: the Overview, then BANK_PAGE_NAMES in their order. |
| 183 | `BankScreen.CHIP_ICONS` | `{ Icons.OVERVIEW, Icons.COIN, Icons.FINANCES, Icons.SECTOR, Icons.BANK, Icons...` | ...and each chip's icon. |
| 211 | `BankScreen.FRAME_CHROME` | `190` | How much of the stage the fixed frame takes above the page's scroller - the head, the chips and, on a page, the status strip - until the frame is laid out and its own height is read (0.7.33). |
| 214 | `BankScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - GovernmentScreen's, for the same... |
| 217 | `BankScreen.SET_ASIDE` | `"#setAside", PRICING = "#pricing", LANDLORDS = "#landlords", FAMILIES = "#fam...` | The scroll targets a door can land on: Lending's cards and its pricing, Funding's carry card, the details folds. |
| 568 | `BankScreen.BOUND_TO_FRAME` | `"bank.frame", BOUND_TO_SCROLLER = "bank.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 584 | `BankScreen.LEAD_INFO` | `"Every loan in the city is its money, priced from what it costs the bank to m...` | The tab's (i): the Overview's lead (the spec's L2), with what the Overview shows. |
| 591 | `BankScreen.PAGE_INFO` | `{ "Its income statement, and what it did with the profit: a walk from the int...` | Each page's (i), in BANK_PAGE_NAMES' order: what it holds (the landing's row blurbs until 0.7.33). |
| 612 | `BankScreen.CHOICE_INFO` | `"The city has two banks.The commercial bank takes the city's deposits and len...` | The choice's (i) (CBK1): what the two banks are, and that a card opens one. |
| 897 | `BankScreen.NOT_OPEN` | `"The bank opens with the first month", NO_BANK = "There is no bank in this ci...` | The action cards' titles: the card's own, and what its one line says on the pages it is not drawn on. |
| 1408 | `BankScreen.LADDER_INFO` | `"From the price of money to what each borrower pays.Every step up is a cost "...` | THE LADDER's (i): the landing's note (the spec's L10), with what the parts are. |
| 1446 | `BankScreen.LADDER_NAME` | `140, LADDER_RATE = 48` | What a rung's name and its rate have in the panel's ladder (px): the bar is the card's inside less these and the icon, the (i) and the gaps. |
| 1449 | `BankScreen.LADDER_TAG` | `12` | The longest tag a rung's name has beside it in the panel (chars): a longer one, as Prime's move on last month, would crush the name. |
| 1843 | `BankScreen.NOTHING` | `.0005` | A step under half a dollar is nothing: it is left off the walk and named under it. |
| 1957 | `BankScreen.PROVISIONS_INFO` | `"A provision is money set aside for loans expected to go bad: a year's " + "e...` | The provisions' note (the spec's T, Profit 790), behind the step's tooltip and the statement's line. |
| 2005 | `BankScreen.RATIOS_INFO` | `"The margin is what it charges less what it pays for its money, on everything...` | The ratios' note (Profit 874), behind MARGIN's and COSTS' (i). |
| 2359 | `BankScreen.OFF_THE_STATEMENT` | `java.util.EnumSet.of(Bank.Line.BOOK, Bank.Line.EQUITY, Bank.Line.REVENUE, Ban...` | The lines the bank's books keep that the income statement has no row for: its book and its equity are what it has and not what a month brought, and would choose a unit its income is nothing in. |
| 2554 | `BankScreen.OWNS` | `List.of(new SheetPart(Bank.Sheet.BUSINESS_LOANS, "Loans to the businesses", P...` | What it owns, in the bars' order (the spec's section 3): the businesses' loans first, its reserves last; the allowance is the net tick. |
| 2566 | `BankScreen.OWES` | `List.of(new SheetPart(Bank.Sheet.DEPOSIT_FUNDING, "Net funding outside settle...` | ...and what it owes, then its owners' (equity last). |
| 2703 | `BankScreen.PANEL_BAR_WORDS` | `150` | What the words at the left of each bar have in the panel (px), so the bars have the rest of the card. |
| 2913 | `BankScreen.BESIDE_INFO` | `"Counted for what it can lend and not held on its sheet in full: the families...` | BESIDE THE SHEET's (i) (Balance sheet 1161). |
| 3255 | `BankScreen.BOOK_INFO` | `"Everything it has lent, by who owes it: the businesses' loans and the bonds ...` | Who-owes-it note (Lending 1225), behind THE BOOK's (i). |
| 3386 | `BankScreen.BORROWERS_LISTED` | `8` | The most borrowers the panel lists one by one; the rest are folded under them, by what they owe. |
| 3504 | `BankScreen.LEVERAGE_BAR` | `110, LEAN_WIDE = 136, DEFAULT_WIDE = 150` | The least a borrower's leverage bar is drawn at in the panel, and the widths of its words at either side of it (px). |
| 3690 | `BankScreen.SPARK_PAIR` | `196` | The width of the written-off card's sparkline in the panel, where two cards stand side by side (px). |
| 4118 | `BankScreen.LEND_AGAINST_INFO` | `"Savings reach the bank wherever its branches are - online - so it lends " + ...` | What it can lend against (Funding 1681), behind the banked bar's (i). |
| 4790 | `BankScreen.STAKE_INFO` | `"A resolution makes every share the city's, in its fund's rescue book, which ...` | The city's stake's note (Capital 2002). |
| 4896 | `BankScreen.MOVED_INFO` | `"Equity moves by what it earned, what it was given and what it paid out, and ...` | The equity's note (Capital 1990): Jerus's rule on a plug. |
| 4932 | `BankScreen.COLUMNS_FIT` | `5` | The most steps of how its equity moved the panel draws as columns (the card's 494 px): more are a row each. |
| 4960 | `BankScreen.RESCUES_INFO` | `"When a bank loses more than it owns, the city resolves it: the old owners lo...` | The rescues' note (Capital 2027). |
| 5211 | `BankScreen.RESCUE_INFO` | `"Its owners lose everything: the households' shares and the world's pass to t...` | The rescue's note (Rescue 2119). |
| 5401 | `BankScreen.RATES_TALL` | `200` | How tall the rates chart is drawn in the panel (px). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 97 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 105 | `final CentralBankScreen central` | The central bank's pages, drawn inside this screen's frame and pool when `side` is CENTRAL (CBK1). |
| 108 | `final BankPanel panel` | The tab in the panel (UX12). |
| 111 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). |
| 162 | `String side` | Which bank the tab is on: COMMERCIAL, CENTRAL, or null for the choice of the two that the tab opens on (CBK1). |
| 164 | `String bankArea` | null is the Overview; BANK_PAGES, the pages behind it |
| 168 | `String bankPage` |  |
| 187 | `final Set<String> openLines` | What the player has opened - a statement's line, a borrower's sectors, a "details" fold - by key, so a redraw on the clock leaves it open (Statement.opens()). |
| 190 | `boolean profitYear` | The Profit page's waterfall: the last twelve months rather than this month (0.7.33), kept while the tab is. |
| 193 | `private String scrollTarget` | Where the page is to be scrolled to once it is drawn - a card's key - or null for its top. |
| 196 | `final java.util.Map<String, Node> targets` | The nodes a door on this tab can scroll to, by key, as the page draws them. |
| 202 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 205 | `private final ChartModel historyWindow` | History's window, shared by its charts and kept across the month's redraw, for a chart dragged back to stay where it was put - though no chart here takes a drag (a small TimeChart does not pan; 0.7.38 took "Drag to lo... |
| 208 | `private int drawnMonth` | The month the tab last drew: a new month landing is when its figures pop and its gauge grows. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 94 | 5483 | **type** `final class BankScreen` | The bank tab: whether the city's bank is healthy and what it charges, on an Overview - its state in a sentence, its capital in its band, eight figures and the ladder of its rates drawn in their parts - with its profit... |
| 99 | 4 | `BankScreen(UserInterface ui)` |  |
| 114 | 3 | `void forget()` | Every node is made new at the next draw - the History charts with them: another city opened (UserInterface.anotherCity()). |
| 119 | 4 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no month of it has been drawn, and the charts are back on their range. |

### THE BANK (0.7.33): THE FRAME (lines 124-220)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 1 | `void target(String key, Node node)` | A node a door can land on, by its key (the central bank's dials name theirs). |

### one way to write each number (lines 221-248)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 6 | `static String defaultShare(double pd)` | A default rate, which runs from the curve's far tail to all of it: "under 0.1%" rather than a "0.0%" that reads as none, "x.x%" to 99.9%, then "all". |
| 232 | 4 | `static String yearWords(Bank bank)` | "the last 12 months", or as many as the bank has lived. |
| 238 | 1 | `static String pts(double spread)` | A spread for a chip: "+2.06 pts", "−0.22 pts" - Money.points() shortened. |
| 241 | 1 | `static String mv(double thousands)` | Money signed for a movement, with a true minus: "+$851,963", "−$81,238", "$0" (Money.signed(), never negated). |
| 244 | 1 | `static String m(double thousands)` | Money with a true minus when below nothing, abbreviated: "−$2.1M". |
| 247 | 1 | `static String mFull(double thousands)` | ...with every digit. |

### the frame (lines 249-358)

| line | len | member | says |
|---:|---:|---|---|
| 257 | 16 | `void showBankMenu()` | The tab's entry point: the choice of the two banks (CBK1), or the commercial bank's Overview or the page behind it the player was on, or a page of the central bank. |
| 282 | 41 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the choice of the two banks when `side` is null, the pa... |
| 325 | 1 | `boolean switched()` | Whether the page open has the Summary \| Statement switch the sector pages share (0.7.74, D9): Profit and Balance sheet. |
| 328 | 22 | `void sections(VBox p, boolean fresh)` | The page open, in the panel's column or the wide page's: what must be acted on first, then its own. |
| 352 | 6 | `void pickView(boolean statement)` | The switch picked (0.7.74): this page in the other view, at its top - one choice with the sector pages' (D1). |

### its statements, formal (0.7.74) (lines 359-655)

| line | len | member | says |
|---:|---:|---|---|
| 373 | 20 | `void profitStatementView(VBox page)` | The bank's income statement, formal, its ratios beside it. |
| 395 | 21 | `void sheetStatementView(VBox page)` | The bank's balance sheet, formal, against a year ago, its ratios beside it. |
| 418 | 4 | `static Bank.Sheet sheetLineOf(String id)` | The sheet line a statement row is, by its id ("bs.RESERVES"), or null for a subtotal. |
| 430 | 48 | `VBox bankRatios(Bank bank, boolean sheet)` | Its ratios (spec 4.5), on the income statement: net interest margin, cost to income, the fees' share, provisions over what it has lent, return on equity and its payout; on the sheet: its capital over its weighted book... |
| 480 | 4 | `void pick(String name)` | A chip picked: the Overview, or a page at its top. |
| 486 | 3 | `void openPage(String page)` | Opens one page behind the Overview, at its top - the Overview's cards, and the inbox's "defaults" notice (0.7.8). |
| 491 | 9 | `void open(String page, String target)` | ...scrolled to a card on it (0.7.33: the doors land where the line is decided). |
| 502 | 7 | `void openOverview()` | The commercial bank's Overview, at its top. |
| 511 | 6 | `void openChoice()` | The choice of the two banks, at its top (CBK1): the rail's bank icon, and "Bank" in either bank's head. |
| 519 | 1 | `void openCentral(String page)` | One page of the central bank, at its top (CBK1): a chip, a door on the choice or on its Overview. |
| 522 | 8 | `void openCentral(String page, String target)` | ...scrolled to a card on it: a dial's, for a door that names one (UX12). |
| 536 | 3 | `private void toTop()` | The page on show scrolled to its top (KP5): a chip, the switch or a door picked draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page the pick ... |
| 541 | 25 | `private void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (FinancesScreen's, 0.7.32). |
| 571 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 606 | 4 | `static String pageInfo(String page)` | A page's (i) by its name. |
| 625 | 6 | `HBox head()` | The head: "Bank" with the money blue's swatch on the choice of the two banks; on the commercial bank (CBK1) "Bank › Commercial bank", the first word a way back to the choice and, on a page behind its Overview, the sec... |
| 633 | 1 | `Label failsDoor()` | The door to the treasury's setting for a failed bank. |
| 636 | 4 | `String pageSaid()` | The open page's (i): the choice's, the central bank's page's, the Overview's lead or the commercial bank's page's. |
| 642 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its areas and pages, at its top (FinancesScreen.openPolicy()'s). |
| 651 | 4 | `void openSector(String key, String page)` | One sector's books, on one of its pages (Sectors › it › Cash & debt). |

### THE CHOICE (CBK1, 2026-11-26) (lines 656-702)

| line | len | member | says |
|---:|---:|---|---|
| 668 | 4 | `void choicePage(VBox page)` | The choice: the two banks in equal columns, as tall as each other, the pill of each at its card's foot; one under the other in the panel (UX12). |
| 674 | 13 | `VBox commercialChoice()` | The commercial bank's card: its state as the Overview's banner says it, and four figures of the scorecard's; a click opens its Overview. |
| 689 | 13 | `VBox centralChoice()` | The central bank's card: its six figures as lines, the ones in danger in the danger's colour; a click opens its Overview. |

### the stance (lines 703-843)

| line | len | member | says |
|---:|---:|---|---|
| 706 | 9 | `static String stanceTone(Bank bank)` | Good at or over its target, a warning while it rebuilds or its capital plan holds it over the minimum (BKH1), bad under the minimum or failed. |
| 717 | 3 | `boolean bankNotOpenYet(Bank bank)` | A Commercial Bank stands that the first month has not opened yet (PT1): Bank itself still counts no branch. |
| 722 | 3 | `String stanceNow(Bank bank)` | The stance's chip, "NOT OPEN YET" while a standing bank waits for the first month, else stanceWord(). |
| 727 | 6 | `String statusNow(Bank bank)` | The overview's sentence under the stance, the same swap. |
| 735 | 9 | `static String stanceWord(Bank bank)` | The stance in a word or three, on its chip (the spec's D18). |
| 751 | 27 | `HBox statusStrip(boolean fresh)` | THE STATUS STRIP, on every page behind the Overview: the stance as a chip and the four figures across the top of every page until 0.7.33 - profit, the binding capital ratio, prime with its move on last month, and what... |
| 783 | 6 | `static void restPip(Region pip)` | A figure that does not pop at this draw (KP5): the pop the last draw gave it stopped, and the figure at rest - a pop stopped half way leaves it half grown. |
| 791 | 7 | `Runnable[] stripDoors()` | Where each of the status strip's four goes. |
| 800 | 3 | **type** `record Cell(String label, String value, String note, String tone, String where, String brief)` | One figure of a strip or the scorecard, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes; `brief` is the note in the panel's width (UX12). |
| 801 | 1 | `Cell(String label, String value, String note, String tone, String where)` _(in BankScreen.Cell)_ |  |
| 805 | 16 | `List<Cell> stripCells()` | The status strip's four (pure: the probe reads them as the strip shows them). |
| 823 | 5 | `static String capitalFigure(Bank bank)` | The binding ratio as the gauge and the strip write it: "failed", "—" with nothing lent, else "14.1%". |
| 830 | 13 | `String primeChange()` | PRIME's move on last month, from History's last two points: "▲ 0.25 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). |

### the action cards (lines 844-941)

| line | len | member | says |
|---:|---:|---|---|
| 854 | 41 | `List<Node> actionCards()` | What the player must act on or know of first, at the top of the pages a notice or an alert opens on (the choice, the Overview, Capital & owners); on the bank's other pages one line each and the door to its card (UX12:... |
| 901 | 1 | `boolean actsWhole()` | Whether the page open draws the action cards whole: the choice and the Overview, where a notice and an alert land, and Capital & owners, which measures them. |
| 904 | 3 | `private void act(List<Node> out, String key, String svg, String tone, String title, Runnable go, Supplier<VBox> card)` | One of the action cards: whole where the page open draws them, a line with its door everywhere else (UX12). |
| 909 | 10 | `static HBox actionLine(String svg, String tone, String title, Runnable go)` | An action card's line: its icon square, its title in its verdict's colour and the chevron; the whole of it the door to the card. |
| 921 | 13 | `static VBox actionCard(String svg, String tone, String title, String line, String whole, Node act)` | One action card: its icon square, its title, one line with the whole behind an (i), and what to press (null: nothing), on the raised ground with a 3 px top edge in `tone`. |
| 936 | 5 | `static String actionStyle(String tone)` | An action card's ground: the raised ground, its top edge 3 px in the verdict's colour. |

### the screen's own pieces (lines 942-1182)

| line | len | member | says |
|---:|---:|---|---|
| 945 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 950 | 7 | `static Label words(String text, double size, String tone, boolean hand)` | ...with the hand when it is a door (KP2b: made so, not made without it and set again). |
| 959 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 968 | 17 | `static HBox cardHead(String svg, String colour, String title, String info, Node right)` | A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - LandScreen.worthCard()'s head, the spec's info card. |
| 987 | 7 | `private static VBox headed(boolean narrow, String svg, String colour, String title, String info, Node right, Node...rows)` | A card whose head has `right` at its right on the wide page; in the panel the title has its line to itself and `right` is under it (UX12). |
| 996 | 7 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. |
| 1005 | 4 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour. |
| 1015 | 12 | `static VBox doorCard(Runnable go, Node...rows)` | A card that opens somewhere: the accent edge under the pointer, and a click goes. |
| 1029 | 9 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1040 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1047 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1052 | 3 | `static Label statementNote(String text)` | A statement's note in a scope of its own (KP5): a note drawn only sometimes, or a table's rows in a number that changes, shifts no label after it. |
| 1057 | 3 | `static Label sentence(String text, String tone)` | A paragraph in the statement column, in a scope of its own for the same reason. |
| 1062 | 1 | `static Label line(String text)` | A plain line of words in a card, wrapping. |
| 1065 | 1 | `static Label muted(String text)` | ...muted. |
| 1068 | 5 | `static Label quiet(String text)` | A heading's quiet words at its right, never cut (Pieces.hint() at its own width). |
| 1075 | 1 | `static Label big(String text, String tone)` | A big figure on a card, in a colour. |
| 1078 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width (the spec's D15). |
| 1086 | 3 | `HBox openWide(String line, String...keys)` | "Open wide" over what the wide page has under its folds (UX12): the press opens them too, so what it named is on show. |
| 1091 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1097 | 12 | `static GridPane row(Node...cards)` | Cards side by side in equal columns, each as tall as the tallest. |
| 1111 | 11 | `static GridPane pairs(Node...cards)` | Cards two abreast in the panel (UX12): 257 px each in its 524, each as tall as the tallest. |
| 1124 | 3 | `static HBox swatch(String colour, String name, boolean ghost)` | A key's entry: a swatch and a name, the swatch outlined when `ghost`. |
| 1129 | 5 | `static javafx.scene.layout.FlowPane keyRow(Node...entries)` | A row of a key: entries with a gap, wrapping. |
| 1136 | 3 | `static Segment seg(double amount, String colour, String tip)` | A stretch of a segment bar with its tooltip. |
| 1141 | 3 | `static Segment seg(double amount, String colour, String label, String tip)` | ...with a label in it, drawn where it fits. |
| 1146 | 3 | `static Segment ghost(double amount, String colour, String tip)` | ...hollow: what a rate is built on, or a quote nobody pays. |
| 1151 | 3 | `static Tick tick(double at, String colour, String name, String tip)` | A named mark across a bar. |
| 1156 | 10 | `static Label chipTip(String text, String colour, String tip)` | A chip with a tooltip. |
| 1168 | 9 | `Region spark(String series, int n, String colour, double width, double height)` | The last `n` months of a History series, for a sparkline. |
| 1179 | 3 | `static String partTip(String name, double amount, double whole)` | A segment bar's tooltip line: "name  $X  (12.3%)". |

### THE OVERVIEW (0.7.33; the landing, "THE BANK AT A GLANCE", until then) (lines 1183-1222)

| line | len | member | says |
|---:|---:|---|---|
| 1197 | 25 | `void overviewPage(VBox page, boolean fresh)` |  |

### the capital gauge (lines 1223-1306)

| line | len | member | says |
|---:|---:|---|---|
| 1226 | 17 | `static String capitalTip(Bank bank)` | The capital gauge's tooltip: both measures, the one that binds named (the old capital band's, since 0.7.11 round 2). |
| 1245 | 2 | **type** `record Gauge(String caption, String figure, String tone, String line, String key, String other, double valu...` | The gauge's words, worked out without drawing it (pure: the probe reads them). |
| 1249 | 23 | `Gauge gauge()` | The Overview's gauge: the measure that binds, as status() reads it (the spec's D4). |
| 1281 | 25 | `VBox capitalCard(Bank bank, boolean fresh)` | THE CAPITAL CARD: the ratio that binds at 28 px in its stance's colour, what it is of and its target, the bar in its band with the minimum, the target and the top marked (Pieces.bandBar()), the other measure in one mu... |

### the scorecard (lines 1307-1404)

| line | len | member | says |
|---:|---:|---|---|
| 1317 | 40 | `List<Cell> scorecardCells(List<CityNeeds.Need> all)` | The eight figures (pure: the probe reads them as the scorecard shows them): what it earned, what that returns its owners, its losses and HOW FULL it is (0.7.33: Bank.strain(), worded and coloured as NEEDS YOU's THE BA... |
| 1359 | 3 | `static String roeTone(Bank bank, double roe)` | A return on equity's colour (UX12): red below nothing, amber under what its owners want, and green only where Danger.profit() lets a profit be. |
| 1364 | 7 | `private Runnable[] scorecardDoors()` | Where each of the scorecard's eight goes. |
| 1373 | 10 | `List<PanelPieces.Figure> scorecardFigures(List<CityNeeds.Need> all)` | The scorecard's cells in the panel (UX12): the six its strip does not already say, each a door, its brief under it and its whole note in its tip. |
| 1385 | 19 | `VBox scorecard(List<CityNeeds.Need> all, boolean fresh)` | The scorecard: the eight as two rows of four, each a door. |

### the rate ladder (lines 1405-1725)

| line | len | member | says |
|---:|---:|---|---|
| 1416 | 28 | `VBox ladderCard()` | The ladder's card: its head, its key, the rungs. |
| 1452 | 11 | `private static Rung stepInInfo(Rung r)` | A rung without its step pill or a long tag (UX12): their words lead its (i), unless the (i) already says them. |
| 1465 | 12 | `static String saversWhy(Bank.Ladder l)` | Why savers get what they get: the share its funding asks for, and whether its margin held them under it. |
| 1479 | 8 | `List<String> owing()` | The sectors that owe the bank or are shut out of it, in the registry's order. |
| 1489 | 1 | `String sectorIcon(String key)` | A sector's icon, by its key (Icons.ofSector()). |
| 1506 | 63 | `List<Rung> rungs()` | THE LADDER'S RUNGS (pure: the probe reads them), each drawn in its parts - the spec's D2 and D3. |
| 1577 | 83 | `List<Rung> borrowerRungs(Bank.Ladder l, boolean all)` | What each borrower pays (pure): the businesses that owe it or are shut out, each with its bonds under it when `all`; the families; the carry trade; an insured mortgage; and, when `all`, the city's paper. |
| 1662 | 38 | `Rung sectorRung(String name, Bank.Ladder l, BusinessDebtManager credit)` | A sector's rung: prime outlined, then its own risk, its record and the book's concentration (the spec's D2; B4 named the concentration). |
| 1702 | 23 | `Rung bondRung(String name, double y, Bank bank, BusinessDebtManager credit, BondMarket market)` | A sector's bond: what the bank would hold one at, over its loan's rate, a tick at what its bonds pay (BondMarket.bankYield(), 0.7.12). |

### the pages behind it (lines 1726-1796)

| line | len | member | says |
|---:|---:|---|---|
| 1729 | 1 | **type** `record PageCard(String name, String icon, String blurb, String figure, String sub, String tone, String series)` | One page as a card on the Overview, worked out without drawing it (pure: the probe reads them). |
| 1732 | 32 | `List<PageCard> pageCards()` | The six (the landing's rows until 0.7.33, the spec's L16): what each holds and its headline. |
| 1766 | 13 | `VBox pagesBehind()` | THE PAGES BEHIND IT: the six as cards, three to a row, each with a year of its line. |
| 1781 | 15 | `private VBox pageCard(PageCard p)` | One of the six, as a card on the Overview: its name, what it holds, its headline and a year of its line; a click opens it. |

### PROFIT (lines 1797-1836)

| line | len | member | says |
|---:|---:|---|---|
| 1812 | 24 | `void profitPage(VBox page)` |  |

### the waterfall (lines 1837-2001)

| line | len | member | says |
|---:|---:|---|---|
| 1840 | 1 | **type** `record Walk(List<Step> steps, List<String> nothing)` | The waterfall worked out without drawing it (pure: the probe reads it): its steps, and the lines at nothing named in a line under it. |
| 1854 | 66 | `Walk walk(boolean year)` | FROM WHAT IT EARNED TO WHAT IT KEPT (pure): the income statement's lines as steps, this month or over the year (Bank.thisMonth(), overYear()); the four totals are the model's own (NET_INTEREST, PRE_TAX, NET, RETAINED)... |
| 1922 | 4 | `void step(List<Step> steps, List<String> nothing, String name, double amount, String icon, List<Slice> parts, String tip)` | A plain step of the walk: up in the money blue, down in its dark step; at nothing, named instead. |
| 1928 | 11 | `void step(List<Step> steps, List<String> nothing, String name, double amount, String icon, List<Slice> parts, String tip, Runna...` | ...with a door of its own (null: the statement under "details"). |
| 1941 | 3 | `void total(List<Step> steps, String name, double amount)` | A total of the walk, the model's own figure, drawn from zero: neutral, red under nothing. |
| 1946 | 9 | `void openStatement()` | The statement under "details", opened and scrolled to. |
| 1961 | 40 | `VBox waterfallCard(Bank bank)` | The waterfall's card: its head with the toggle, the walk, and what was nothing. |

### the four cards (lines 2002-2053)

| line | len | member | says |
|---:|---:|---|---|
| 2008 | 7 | `VBox marginCard(Bank bank)` |  |
| 2016 | 12 | `VBox costsCard(Bank bank)` |  |
| 2029 | 13 | `VBox roeCard(Bank bank)` |  |
| 2043 | 10 | `VBox yearCard(Bank bank)` |  |

### the trading desk (lines 2054-2200)

| line | len | member | says |
|---:|---:|---|---|
| 2057 | 6 | `boolean deskShows(Bank bank)` | Whether the desk card shows: it holds something, or traded or was paid this month. |
| 2072 | 76 | `VBox deskCard(Bank bank)` | THE TRADING DESK as a card (0.7.33): what it sold and bought and from whom, what it was paid, its re-mark and what it holds; its book and its largest holding against their caps (Exchange.BOOK_LIMIT and POSITION_LIMIT ... |
| 2150 | 16 | `private VBox deskLinesNarrow(Bank bank)` | The desk's lines in the panel (UX12): only those that are something, each a scope keyed by its words, as a line that comes shifts none after it. |
| 2167 | 4 | `private static void deskLine(VBox lines, String label, double amount, String figure, String tone)` |  |
| 2173 | 27 | `String deskInfo(Bank bank)` | The desk card's (i): its orders on the book and, when it lost on the re-mark, why (Profit 968-997). |

### the statement, under details (lines 2201-2501)

| line | len | member | says |
|---:|---:|---|---|
| 2210 | 135 | `VBox profitStatement(Bank bank)` | The income statement as the page printed it until 0.7.33, verbatim (the spec's R1-R12, D15): this month against last, every line opening into what it is made of, then what it did with it, the last twelve months, and t... |
| 2347 | 4 | `HBox line(Bank bank, String label, Bank.Line which, boolean known, boolean out, Formats.Unit unit)` | One statement line, this month and last - negated for money going out. |
| 2353 | 4 | `VBox total(Bank bank, String label, Bank.Line which, boolean known, Formats.Unit unit)` | One total, this month and last. |
| 2363 | 9 | `static Formats.Unit profitUnit(Bank bank)` | The one unit the income statement's two columns take (UX8): what the largest of its rows in either month needs. |
| 2374 | 9 | `static Formats.Unit sheetUnit(Bank bank)` | The one unit the balance sheet's columns take (UX8), its key's and the statement's: what the largest of its rows needs, now or a year ago. |
| 2385 | 5 | `private static Formats.Unit sheetUnit(double[] now, double[] then, double...beside)` | ...of these rows, in Bank.Sheet's order, and the totals and the line beside them, in thousands. |
| 2392 | 4 | `void year(VBox column, Bank bank, String label, Bank.Line which, boolean out)` | One line of the year, negated for money going out. |
| 2406 | 95 | `VBox deskDetail(Bank bank)` | THE TRADING DESK, opened (2026-09-18, and so it foots). |

### BALANCE SHEET (0.7.13) (lines 2502-2909)

| line | len | member | says |
|---:|---:|---|---|
| 2528 | 21 | `void sheetPage(VBox page)` |  |
| 2551 | 1 | **type** `record SheetPart(Bank.Sheet line, String name, String colour, boolean ghost)` | One line of the sheet as the bars and the key draw it: the line, its name, its colour, whether it is outlined. |
| 2576 | 2 | **type** `record SheetBars(List<Segment> owns, List<Tick> ownsTicks, List<Segment> owes, List<Tick> owesTicks, double...` | The two bars worked out without drawing them (pure: the probe reads them): their segments and ticks, their words, and the one scale. |
| 2580 | 71 | `SheetBars sheetSegments()` | WHAT IT OWNS · WHAT IT OWES, AND WHAT IS ITS OWNERS' (pure; the spec's D6). |
| 2653 | 9 | `String sheetInfo(Bank bank)` | The hero's (i): what the two bars are, and the year ago's note when it is not on file (the spec's B7). |
| 2664 | 37 | `VBox sheetHero(Bank bank)` | The hero card: the two bars and, under them, every line in two columns. |
| 2706 | 14 | `private VBox panelKey(Bank bank, Formats.Unit unit)` | The key in the panel (UX12): what it has, then what it owes and its own, each line its name and its figure, those at nothing left out. |
| 2722 | 13 | `private void keyLine(VBox into, Bank bank, SheetPart p, Formats.Unit unit)` | One line of the panel's key, in a scope keyed by its sheet line; nothing at all for a line that shows as nothing. |
| 2736 | 3 | `private static HBox keyTotal(String label, double now, Formats.Unit unit)` |  |
| 2741 | 9 | `private static Region sheetSwatch(SheetPart p)` | A key line's swatch: the colour of its part of the bar, outlined where the part is. |
| 2756 | 8 | `static Label moveFigure(String words)` | A line's move as the key writes it, at the right of its figure. |
| 2766 | 7 | `static String moved(double now, double then, boolean known, Formats.Unit unit)` | A line's move on a year ago: "▲ 1.2", "▼ 3.4" in the key's unit, nothing when none is on file or it did not move. |
| 2775 | 34 | `Node legendRow(Bank bank, SheetPart p, boolean known, Formats.Unit unit)` | One line of the key: its swatch, its name with its sentence behind an (i), its figure now and its move on a year ago; the loans and the interim financing open by sector in place. |
| 2811 | 11 | `Node legendTotal(String label, double now, double then, boolean known, Formats.Unit unit)` | A total under a column of the key. |
| 2824 | 21 | `VBox bySector(Bank bank, Bank.Sheet line, boolean known, Formats.Unit unit)` | The loans or the interim financing by sector, this month and a year ago - null for a line that does not open. |
| 2847 | 62 | `String sheetSaid(Bank bank, Bank.Sheet line)` | Each line's sentence (the statement's said()s, Balance sheet 1029-1130): the key's (i)s and the statement's openings. |

### beside the sheet (lines 2910-2948)

| line | len | member | says |
|---:|---:|---|---|
| 2919 | 29 | `VBox besideTheSheet(Bank bank)` | BESIDE THE SHEET: the city's own deposits as one bar, what it has lent on them, and how big they are against the sheet. |

### its equity in parts (lines 2949-3019)

| line | len | member | says |
|---:|---:|---|---|
| 2952 | 60 | `VBox equityParts(Bank bank)` | ITS EQUITY IN PARTS: the city's preferred, paid in and retained, now and a year ago, on one scale; a part below nothing drawn leftward in the spent grey. |
| 3014 | 5 | `private static Pieces.RankBar rank(double amount, double pos, double neg, String colour)` | A bar of the equity's parts on the card's one scale, kept: told its figures. |

### the statement, under details (lines 3020-3138)

| line | len | member | says |
|---:|---:|---|---|
| 3023 | 101 | `VBox sheetStatement(Bank bank)` | The balance sheet as the page printed it until 0.7.33, verbatim (the spec's B1-B7, D15). |
| 3126 | 3 | `VBox sheetLine(Bank bank, String label, Bank.Sheet line, boolean known, VBox detail, Formats.Unit unit)` | One line of the balance sheet, this month and a year ago, opening into its detail. |
| 3130 | 3 | `VBox sheetLine(Bank bank, String label, Bank.Sheet line, boolean known, VBox detail, String word, Formats.Unit unit)` |  |
| 3135 | 3 | `static VBox said(String text)` | A line's detail that is a sentence. |

### LENDING (lines 3139-3229)

| line | len | member | says |
|---:|---:|---|---|
| 3157 | 29 | `void lendingPage(VBox page)` |  |
| 3188 | 7 | `String stanceInfo(Bank bank)` | The capital-lets-it-lend note (Lending 1449), behind the stance chip's (i). |
| 3197 | 11 | `HBox stanceRow(Bank bank)` | What its capital lets it lend: Bank.lendingStance() as a chip and its line, and the growth it allows when it is finite. |
| 3210 | 9 | `private String[] stanceParts(Bank bank)` | The stance's chip word and its words, as stanceRow() writes them. |
| 3221 | 8 | `private VBox stancePanel(Bank bank)` | The stance in the panel (UX12): the chip and its (i) on one line, its words under them, wrapped to the column. |

### the book (lines 3230-3296)

| line | len | member | says |
|---:|---:|---|---|
| 3233 | 1 | **type** `record BookPart(String name, double amount, String colour)` | One borrower's part of the book (pure). |
| 3236 | 17 | `List<BookPart> bookParts()` | THE BOOK by borrower (pure): the sheet's loan lines, the bonds among them, so they foot to Bank.getBook() (B3). |
| 3261 | 35 | `VBox bookCard(Bank bank)` |  |

### the borrowers (lines 3297-3666)

| line | len | member | says |
|---:|---:|---|---|
| 3300 | 3 | **type** `record Borrower(String key, boolean shut, int blockedMonths, double rate, double spread, double owesBank, d...` | One business as its card shows it (pure: the probe reads them). |
| 3305 | 21 | `List<Borrower> borrowers()` | The businesses the old table listed (Lending 1243): owing, shut out, set aside against, or written off this month. |
| 3328 | 20 | `static String borrowersInfo()` | The businesses' note (Lending 1280): its short line on the section's head, and the whole behind its (i). |
| 3350 | 34 | `VBox borrowersSection(Bank bank)` | THE BORROWERS: a card a business, then the landlords, the families and the carry trade, three to a row. |
| 3389 | 3 | `private static boolean idle(Borrower b)` | A business that owes the bank nothing, has no bonds and is in no trouble: the wide page lists it, the panel counts it. |
| 3394 | 27 | `private VBox borrowersPanel(List<Borrower> owing, List<VBox> others)` | WHO OWES IT in the panel (UX12): a row-card a business that owes or is in trouble, the others counted with the wide door, then `others` (the landlords, the families, the carry trade) one under another. |
| 3423 | 3 | `static String leverageWords(double leverage)` | A business's leverage in its row-card: a figure too small for two decimals is "under 0.01×", as its bar draws it. |
| 3428 | 74 | `VBox borrowerRow(Borrower b)` | One business as a row-card in the panel: its name and its rate over prime, the figures in a line, its leverage on its scale with its default rate, its chips; a click opens its Cash & debt page. |
| 3507 | 63 | `VBox borrowerCard(Borrower b)` | One business as a card: its rate over prime, what it owes the bank and of its bonds, its leverage on its scale, its default rate, its chips; a click opens its Cash & debt page. |
| 3572 | 44 | `VBox landlordsCard(Bank bank)` | THE LANDLORDS: their insured mortgages (Lending 1309-1344), part of what the businesses owe. |
| 3618 | 4 | `private static void moneyLine(boolean narrow, VBox c, String label, double amount, String tone)` | A card's line of money: on the wide page always, in the panel only when it is something (UX12). |
| 3624 | 27 | `VBox familiesCard(Bank bank)` | THE FAMILIES: their credit lines (Lending 1347-1369) and, since HO1, their homes' mortgages, shown while they owe or something is set aside. |
| 3653 | 13 | `VBox carryCard(Bank bank)` | THE CARRY TRADE: what foreigners have borrowed here to hold abroad (the Overview's rung, Balance sheet's line). |

### set aside, written off (lines 3667-3703)

| line | len | member | says |
|---:|---:|---|---|
| 3669 | 19 | `VBox setAsideCard(Bank bank)` |  |
| 3692 | 11 | `VBox writtenOffCard(Bank bank)` |  |

### how the next loan is priced (lines 3704-3779)

| line | len | member | says |
|---:|---:|---|---|
| 3707 | 20 | `String pricingInfo(Bank bank)` | Prime's note and the quotes' note (Lending 1470, 1515), behind HOW THE NEXT LOAN IS PRICED's (i). |
| 3729 | 9 | `private static HBox swatchLine(String colour, String name, String figure)` | A line of a panel card's key: the swatch of a part, its name at the left and its figure at the right (UX12). |
| 3740 | 39 | `VBox pricingCard(Bank bank)` | HOW THE NEXT LOAN IS PRICED: prime as its four parts, each named, then a row a borrower. |

### the tables, under details (lines 3780-4074)

| line | len | member | says |
|---:|---:|---|---|
| 3787 | 236 | `VBox lendingTables(Bank bank)` | The old page's tables and lines, verbatim (the spec's N2, N6, N7, N9, N11; D15), with B9's fix - the businesses' first column is what each owes THE BANK - and B2's: no green or amber on what is not a verdict. |
| 4025 | 12 | `static String bookName(Bank.Book book)` | What the weight table calls each book. |
| 4039 | 35 | `VBox bondsHeld(Bank bank)` | THE BUSINESSES' BONDS IT HOLDS (0.7.12), verbatim, under their own fold - the Overview's bond rungs open it. |

### FUNDING (lines 4075-4240)

| line | len | member | says |
|---:|---:|---|---|
| 4093 | 23 | `void fundingPage(VBox page)` |  |
| 4123 | 2 | **type** `record FundingBars(List<Segment> banked, List<Tick> bankedTicks, List<Segment> funds, String bankedWords, S...` | The two bars worked out without drawing them (pure: the probe reads them). |
| 4127 | 38 | `FundingBars fundingBars()` | WHAT THE CITY HAS BANKED and WHAT FUNDS ITS BOOK (pure), each on its own scale. |
| 4167 | 38 | `VBox fundingHero(Bank bank, Bank.Ladder l)` | The hero: the two bars, each with its words at the left and its key under it. |
| 4207 | 3 | `private HBox ownUnder(Bank bank)` | The legend's line of a capital under nothing, in red. |
| 4212 | 11 | `private HBox foreignLine(Bank bank)` | The money from abroad in its funding, in the model's own tone (Danger.foreignFunding) with a door to Trade's reserves: the line that replaces the amber card (UX12). |
| 4225 | 3 | `static HBox fundingRow(String words, Node bar)` | One of the hero's rows: its words in a column at the left, the bar taking the rest. |
| 4230 | 10 | `static HBox fundingRow(String words, Node bar, double wide)` | ...with the column `wide` px (the panel's is narrower). |

### the three cards (lines 4241-4378)

| line | len | member | says |
|---:|---:|---|---|
| 4244 | 6 | `static String saversShareInfo()` | What savers are paid's note (Funding 1712). |
| 4252 | 33 | `VBox saversCard(Bank bank, Bank.Ladder l)` | SAVERS: the policy rate, the share its funding asks it to pass on, the rate it chose and what it paid - a ladder of four - and what that paid this month. |
| 4287 | 5 | `static VBox saversStep(String what, String figure, String under)` | One step of the savers' ladder: its words over its figure. |
| 4294 | 16 | `VBox centralBankCard(Bank bank, Bank.Ladder l)` | THE CENTRAL BANK: its reserves there and what they earned, and what it borrowed overnight and what that cost - red while it borrows. |
| 4312 | 23 | `private VBox centralBankPanel(Bank bank, Bank.Ladder l)` | THE CENTRAL BANK in the panel (UX12): the two rates always, the lines of what it holds or borrowed there when they are something, and one line when there is nothing at all. |
| 4337 | 32 | `VBox canCarryCard(Bank bank)` | WHAT IT CAN CARRY: what its capital carries and what its deposits carry on one scale, the tighter marked BINDS, its weighed book against them, and how full that is. |
| 4371 | 7 | `static VBox carryLine(String words, double amount, double scale, boolean binds, List<Tick> ticks)` | One of what it can carry's two bars: its words, the bar on the card's scale with the book's weight ticked, and BINDS on the tighter. |

### the branches (lines 4379-4515)

| line | len | member | says |
|---:|---:|---|---|
| 4382 | 1 | **type** `record Verdict(String words, String tone, boolean build)` | The branch verdict worked out without drawing it (pure: the probe reads it, BankCheck asserts the planner it reads). |
| 4391 | 8 | `Verdict branchVerdict()` | WOULD ANOTHER ONE PAY? |
| 4401 | 14 | `String branchesInfo()` | The branches' notes (Funding 1801, 1848): a branch's cost, and the test run the other way. |
| 4423 | 82 | `VBox branchesCard(Bank bank)` | ITS BRANCHES, BY THEIR CUSTOMERS (0.7.19) as a card: the customers a branch against what one serves as a ring; a branch's fees against what one past the first costs; the two questions, the investors' verdict, whether ... |
| 4507 | 8 | `static HBox question(String words, boolean yes)` | One of the branch questions: a tick or a cross, and the words. |

### the lines, under details (lines 4516-4642)

| line | len | member | says |
|---:|---:|---|---|
| 4519 | 123 | `VBox fundingLines(Bank bank, Bank.Ladder l)` | The Funding page's lines as it printed them until 0.7.33, verbatim (the spec's F1-F7), with B2's colours and B6's verdict. |

### CAPITAL & OWNERS (lines 4643-4861)

| line | len | member | says |
|---:|---:|---|---|
| 4659 | 44 | `void capitalPage(VBox page)` |  |
| 4705 | 83 | `private VBox ownersPanel(Bank bank)` | ITS OWNERS in the panel (UX12): who holds the shares, the market as figures in two rows, the price chart at the card's width; the order book is the wide page's. |
| 4796 | 4 | `static String bandInfo()` | The band's note (Capital 1896). |
| 4802 | 8 | `static String leverageInfo(Bank bank)` | The leverage measure's note (Capital 1910). |
| 4812 | 28 | `Gauge measureGauge(boolean leverage)` | One of the two gauges, worked out without drawing it (pure: the probe reads them): the risk-weighted ratio, or the leverage ratio when `leverage`. |
| 4842 | 19 | `VBox gaugeCard(Bank bank, boolean leverage)` | A gauge's card: its caption with BINDS on the larger requirement, the ratio, the bar in its band, the key, what it is of, and why the target is where it is. |

### payout, and how its equity moved (lines 4862-4956)

| line | len | member | says |
|---:|---:|---|---|
| 4865 | 9 | `static String payoutInfo()` | The payout rule (Capital 1948). |
| 4876 | 18 | `VBox payoutCard(Bank bank)` | PAYOUT: its decision; last month's profit after tax with what it paid and bought back on it; what it held over its target and the top; the year's. |
| 4900 | 30 | `List<Step> equitySteps()` | HOW ITS EQUITY MOVED, worked out without drawing it (pure): each cause as a step, at nothing left off, "Not accounted for" always. |
| 4934 | 22 | `VBox equityMovedCard(Bank bank)` |  |

### rescues, and the city's preferred (lines 4957-5049)

| line | len | member | says |
|---:|---:|---|---|
| 4965 | 28 | `VBox rescuesCard(Bank bank)` |  |
| 4995 | 6 | `Label bankDecisionChip()` | The bank's first decision this month, in the order they were made - a rescue, the preferred offer - as a chip (the spec's section 5), or null. |
| 5003 | 5 | `static boolean preferredHasHistory(Bank bank)` | Whether the city's preferred has any history to show. |
| 5010 | 8 | `static String preferredInfo()` | The preferred's note (Capital 2046). |
| 5019 | 30 | `VBox preferredCard(Bank bank)` |  |

### the lines, under details (lines 5050-5191)

| line | len | member | says |
|---:|---:|---|---|
| 5053 | 132 | `VBox capitalLines(Bank bank)` | The Capital & owners page's lines as it printed them until 0.7.33, verbatim (the spec's C1-C8), with B2's colours. |
| 5187 | 4 | `void moved(VBox column, String label, double amount)` | One cause of the equity's movement, printed only when it moved it - plain since 0.7.33 (B2: it was green in and amber out). |

### THE RESCUE, WHEREVER THE PLAYER IS LOOKING. (lines 5192-5255)

| line | len | member | says |
|---:|---:|---|---|
| 5217 | 33 | `VBox bankRescue()` |  |
| 5252 | 3 | `static VBox rescueFigure(String caption, String value, String tone)` | One of the rescue's four figures: its caption over it. |

### THE BANK ASKS FOR PREFERRED (0.7.14) (lines 5256-5369)

| line | len | member | says |
|---:|---:|---|---|
| 5272 | 97 | `VBox preferredOffer()` |  |

### HISTORY (lines 5370-5576)

| line | len | member | says |
|---:|---:|---|---|
| 5403 | 117 | `void historyPage(VBox page)` |  |
| 5522 | 4 | `TimeChart.Line percentLine(HistorySave h, String key, String name, String colour)` | A line of a History series in per cent, read out as a rate. |
| 5528 | 4 | `TimeChart.Line moneyLine(HistorySave h, String key, String name, String colour)` | ...in money. |
| 5534 | 6 | `static TimeChart.Line flatLine(HistorySave h, String key, String name, double level, String colour, String unit)` | A reference line at one level for every month: what its owners want, the 100% line. |
| 5546 | 9 | `TimeChart chart(HistorySave h, List<TimeChart.Line> lines, String unit, List<YearBook.Band> bands, List<ChartModel.Flag> flags,...` | One of the charts, on the tab's window (it follows `leader` when there is one), without controls. |
| 5557 | 18 | `VBox smallCard(String title, String info, String unit, TimeChart leader, HistorySave h, List<YearBook.Band> bands, List<TimeCha...` | A small chart's card: its title and (i), the chart following the rates' window, its key, and its statistics as chips - made in the card's own scope, which is keyed by its title. |

