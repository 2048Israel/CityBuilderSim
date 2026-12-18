# CentralBankScreen.java - 1,286 lines · 84 methods · 13 constants · interface

`ham/citybuildersim/ui/CentralBankScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation
> and trust - and under them the Overview (UX22, mockup 12: inflation against the target on one scale with the policy rate, which is
> what the page Inflation &amp; trust was - prices against the target, how far people trust it, the real rate - then four figures, its
> sheet and month, what it sets as six cells and four doors, Money docked beside it); the dials ({@link CentralDials}); its books (its income, its balance sheet, and its money: what it
> made and destroyed, M0 in its parts against M2, the vault, the gold); its Holdings (the city's paper by when each piece matures,
> at face and at market, what it bought and sold, and what the holdings take off the curve); and its History. BankScreen owns it: it
> is drawn inside BankScreen's frame and kept pool, in the panel (BankPanel) and wide, reached through the second place of the Bank's switch
> (BankScreen.placeSwitch(), UX22; the choice of the two banks until then).
> 
> <p>WHY. Jerus, 2026-11-26: "when you click bank you have two options, the commercial bank, and the central bank ... give
> both the banks proper statements, aka ability to not only view summary but also the statements same way the other
> sectors, but make sure to really include alot of stuff into the central bank area". The central bank was a card on
> Finances > Money and another on Government, each a figure or two read once; it had no page of its own, no last month, no
> year ago and no statement that added up. The statements here are CentralBankStatements' tables drawn through
> StatementView as the sectors' and the commercial bank's are (BankScreen.statementBlock(), its books' Statement since UX22), beside ratios whose parts
> are the bank's own getters; the screen sums and works out nothing a statement already holds. The other pages
> read the same getters as cards (the holdings' ladder is CentralBankStatements.ladder()), and work out no more than a
> share of one getter over another.
> 
> <p>UX12 made the nine pages six. UX1's audit 4: nine tabs held about two pages (Holdings 28 rows of $0, an income statement of
> "-"), the dials were on three pages drawn three ways, and an equity of minus 214% of its assets was a grey ratio. A page with
> nothing on it is one line now and a chip only once it has something, the dials are one page, and what is in danger is coloured by
> the model's own lines ({@link Danger}).

**Uses:** [Palette](Palette.md) (152), [Kept](Kept.md) (98), [CentralBank](CentralBank.md) (48), [PanelPieces](PanelPieces.md) (47), [CentralBankStatements](CentralBankStatements.md) (46), [Danger](Danger.md) (36), [Icons](Icons.md) (31), [CentralDials](CentralDials.md) (25), [DebtManager](DebtManager.md) (24), [SectorStatements](SectorStatements.md) (18), [StatementView](StatementView.md) (16), [FinancesScreen](FinancesScreen.md) (12), [BankScreen](BankScreen.md) (9), [Expectations](Expectations.md) (9), [PolicyScreen](PolicyScreen.md) (9), [Pieces](Pieces.md) (6), [Formats](Formats.md) (6), [PriceIndex](PriceIndex.md) (5), [SectorScreen](SectorScreen.md) (5), [CityCalendar](CityCalendar.md) (4), [TimeChart](TimeChart.md) (4), [HistorySave](HistorySave.md) (3), [UserInterface](UserInterface.md) (2), [Game](Game.md) (2), [HistoryScreen](HistoryScreen.md) (2), [BankLabels](BankLabels.md) (1)

**Used by (15):** [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BorrowBench](BorrowBench.md), [CentralDials](CentralDials.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [PagePictures](PagePictures.md), [PolicyScreen](PolicyScreen.md), [SectorScreen](SectorScreen.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 72 | THE FRAME (CBK1, 2026-11-26; its six pages and its figures UX12) |
| 276 | · the pieces of its pages |
| 299 | THE OVERVIEW (CBK1, 2026-11-26; UX12; mockup 12 of study UX19C since UX22) |
| 609 | ITS BOOKS (CBK1, 2026-11-26; one page, Picture \| Statement, UX22: |
| 704 | · the Picture: what each of the three pages drew over its statement |
| 754 | · the Statement: the three CentralBankStatements tables, each against the comparison its model carries |
| 969 | HOLDINGS (CBK1, 2026-11-26) |
| 1105 | MONEY'S CARDS (CBK1, 2026-11-26; the statement of it since UX12; Its books' Picture since UX22) |
| 1156 | · what the public holds (UX22, from Finances' Money) |
| 1231 | HISTORY (CBK1, 2026-11-26) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 81 | `CentralBankScreen.OVERVIEW` | `"Overview", DIALS = "The dials", BOOKS = "Its books", INCOME = "Income", SHEE...` | The pages, one by one; INCOME, SHEET and MONEY are the old pages of its books, which are parts of BOOKS now (UX22) and still names a door opens. |
| 88 | `CentralBankScreen.INFLATION` | `"Inflation & trust", INFLATION_CARD = "#inflation"` | Inflation & trust, which is no page since UX22 but the card of the Overview that says it (mockup 12): the name a door still gives, and the key of the card it lands on. |
| 91 | `CentralBankScreen.OVERVIEW_DOCK` | `"central-overview"` | The key the Overview docks its Money card under beside the panel. |
| 94 | `CentralBankScreen.PAGES` | `{ OVERVIEW, DIALS, BOOKS, HOLDINGS, HISTORY }` | Every page, in the strip's order: the Overview first. |
| 102 | `CentralBankScreen.PROFIT_PART` | `"#books-profit", SHEET_PART = "#books-sheet", MONEY_PART = "#books-money"` | The scroll targets of Its books' three parts, in the page's order. |
| 103 | `CentralBankScreen.PARTS` | `{ PROFIT_PART, SHEET_PART, MONEY_PART }` |  |
| 106 | `CentralBankScreen.PICTURE_JUMPS` | `{ "Profit", "The sheet", MONEY }` | The jump chips' words over the Picture and over the Statement (mockup 17: "Profit or loss", "Financial position", "Money"), and each one's icon. |
| 107 | `CentralBankScreen.STATEMENT_JUMPS` | `{ "Profit or loss", "Financial position", MONEY }` |  |
| 108 | `CentralBankScreen.JUMP_ICONS` | `{ Icons.COIN, Icons.FINANCES, Icons.BANKNOTE }` |  |
| 111 | `CentralBankScreen.NIL_INCOME` | `"cbooks:nil:income", NIL_SHEET = "cbooks:nil:sheet", NIL_MONEY = "cbooks:nil:...` | The keys of the three statements' "lines at nothing", in the screen's open set: closed until the player opens them, kept through a redraw. |
| 114 | `CentralBankScreen.PAGE_INFO` | `{ "Inflation, policy rate, credibility, assets and money supply.", "Apply cha...` | Each page's (i), in PAGES' order. |
| 984 | `CentralBankScreen.CURVE_TERMS` | `{ 12, 60, 120, 360 }` | The terms whose premium and compression the Holdings page lists, in months: a year, five, ten and thirty. |
| 1243 | `CentralBankScreen.CHART_WIDE` | `560, CHART_TALL = 140` | How wide and how tall a chart of its History is on the wide page; down the panel it is the card's width. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `private final UserInterface ui` | The window this screen draws into: its game, its redraw. |
| 61 | `private final BankScreen bank` | The Bank tab this screen is a side of: the way back to the choice, the frame, and the formatters. |
| 64 | `final CentralDials dials` | Its dials, every one of them. |
| 123 | `String page` | Which page is open, one of PAGES; the rail's bank icon resets it to the Overview. |
| 126 | `final Set<String> openLines` | What the player has opened on a statement - a line's note - by key, so a redraw on the clock leaves it open (BankScreen.openLines'). |
| 129 | `String booksPart` | The part of Its books last landed on (UX22): the jump chip that is lit, kept through a redraw. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 1232 | **type** `final class CentralBankScreen` | The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation and trust - and under them the Overview (UX22, mockup 12: inflation against the target o... |
| 66 | 5 | `CentralBankScreen(UserInterface ui, BankScreen bank)` |  |

### THE FRAME (CBK1, 2026-11-26; its six pages and its figures UX12) (lines 72-275)

| line | len | member | says |
|---:|---:|---|---|
| 132 | 4 | `static String pageInfo(String page)` | A page's (i) by its name. |
| 138 | 1 | `static boolean isBook(String page)` | Whether a page is its books: the one page that has the switch Picture \| Statement. |
| 141 | 5 | `static String pageNamed(String name)` | The page a chip or a door's name opens: itself, Its books for the three pages it was (Income, Balance sheet, Money), the Overview for a name there is none of. |
| 148 | 3 | `static String partOf(String name)` | The part of Its books an old page's name lands on, or null for a name that is not one of the three. |
| 153 | 4 | `void openBooks(String part)` | Its books at one of its parts, as a door or a jump chip lands there: the chip lit, the part scrolled to (the first at the page's top). |
| 159 | 5 | `boolean hasHoldings()` | Whether it holds, or has ever traded, the city's paper: Holdings is a chip only then. |
| 166 | 1 | `boolean hasHistory()` | Whether its history is long enough for a chart: History is a chip only then. |
| 169 | 6 | `List<String> chips()` | The chips this month: those of the pages with something on them, and the open page's, so a door to one with nothing lands on a page that is lit. |
| 177 | 9 | `static String iconOf(String chip)` | A chip's icon. |
| 188 | 4 | `HBox head()` | The head: "Bank › The central bank", at its right the door to its dials. |
| 194 | 3 | `Label dialsDoor()` | The door to its dials, at the policy rate: the rate is the dials' (UX22), so on the dials themselves it is the way back up to the rate's card. |
| 199 | 1 | `void openInflation()` | The door to the card that says inflation against the target and how far people trust the bank, on the Overview (Inflation & trust was a page of its own). |
| 202 | 9 | `Node strip()` | The chips, the one of the page open lit; without their icons in the panel, where they are one row. |
| 213 | 6 | `Node bookTabs()` | In the panel, the switch of Its books as tabs under the chips (as the commercial bank's are); null wide and on any other page. |
| 221 | 24 | `List<PanelPieces.Figure> figures()` | Its six figures, each a door to the page that takes it apart, at the top of every page: the ones in danger in the danger's colour. |
| 247 | 5 | `static List<PanelPieces.Figure> capitals(List<PanelPieces.Figure> figures)` | Figures with their labels in capitals, as every strip of the panel's has them. |
| 254 | 9 | `HBox figuresWide()` | ...as the wide page's strip of cells, in one row. |
| 265 | 10 | `void page(VBox p)` | The page open, drawn into the scroller's page. |

### the pieces of its pages (lines 276-298)

| line | len | member | says |
|---:|---:|---|---|
| 279 | 5 | `private static VBox folded(String says, String doorWords, Runnable go)` | A page or a card with nothing on it: one line, and the door to what would put something there (null: none). |
| 286 | 3 | `private static void money(List<Node> rows, String label, double thousands, String tone)` | A line of money on a card, only while there is something on it, in a scope of its own so it shifts none after it. |
| 291 | 7 | `private static Node[] rows(Node head, List<Node> rows, String none)` | A card of the lines there are, or of one saying there are none. |

### THE OVERVIEW (CBK1, 2026-11-26; UX12; mockup 12 of study UX19C since UX22) (lines 299-608)

| line | len | member | says |
|---:|---:|---|---|
| 315 | 16 | `private void overviewPage(VBox p, boolean narrow)` | The Overview as mockup 12 draws it (UX22): the verdict, four figures, its sheet and month, what it sets, four doors, and Money docked. |
| 333 | 1 | **type** `record Verdict(String head, String tone, String tag, String says)` | What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, its tone (Danger.inflation), its tag and its sentence. |
| 336 | 20 | `Verdict verdict()` | Inflation against the target and what the rule makes of it: "Prices rise 9.79% a year, against a 2% target", the gap in points, and the rule, the dial and what people expect. |
| 361 | 16 | `private VBox verdictCard()` | THE VERDICT (INFLATION & TRUST): prices against the target, over one scale with the policy rate; how far people trust the bank on its band; and every figure of the two as lines. |
| 382 | 30 | `private Node priceScale()` | Prices and the policy rate on one scale: the year's inflation and the dial as two bars, the target, what people expect, the year smoothed, what the rule wants and the rate it sets on target as rules across them (Scale... |
| 414 | 12 | `private Node trustGauge()` | TRUST: how far people trust the bank on a band between the least and the most it can be, and PolicyScreen's words for its month. |
| 428 | 22 | `private Node inflationLines()` | Every figure Inflation & trust had, as lines under the gauges: this year's inflation, the target, the gap, the one the rule read, what people expect, the year smoothed, the anchor's words and the real rate. |
| 452 | 18 | `private Node fourFigures()` | Four figures: prices, trust, the dial and the real rate it makes. |
| 472 | 16 | `private Node doorLine(String icon, String title, String sub, String value, String tone, Runnable go)` | One of a card's lines that is a door: its icon, its words over a line of what is in it, and its figure at the right. |
| 490 | 3 | `private static void part(List<String> out, String label, double thousands)` | A line's parts: "label amount" for each that has something on it. |
| 495 | 30 | `private VBox sheetCard(CentralBank cb)` | ITS SHEET, AND ITS MONTH: what it holds, what it owes (M0) and its month, each a door to the page that takes it apart; its equity at the head, in Danger.equity's tone. |
| 527 | 21 | `private Node setsBlock(CentralBank cb)` | WHAT IT SETS: six cells, each the dial's setting and a word, opening The dials at that dial; what it lends the city sits against its ceiling (Danger.advances). |
| 553 | 18 | `private Node doorsBehind(CentralBank cb)` | THE DOORS for its other pages: its dials, its books, its holdings and its history, each with its headline. |
| 573 | 13 | `private VBox doorTile(String icon, String name, String headline, String sub, Runnable go)` | One door: its icon and its headline, its name, and a line of what is behind it. |
| 592 | 16 | `private VBox moneyDock(CentralBank cb, boolean docked)` | MONEY, docked (mockup 12, moved from Finances): what the public holds and what the central bank has made, the month's, as figures; what the public holds as a bar of its parts; and the month's M0 made and destroyed, wi... |

### ITS BOOKS (CBK1, 2026-11-26; one page, Picture | Statement, UX22: (lines 609-703)

| line | len | member | says |
|---:|---:|---|---|
| 631 | 4 | `private static boolean either(SectorStatements.Table t, String row)` | Whether a statement's row has something on it, in either column. |
| 637 | 3 | `static boolean earnsOrPays(SectorStatements.Table t)` | Whether its income statement has a line of income or expense this month or last: with none it is a line of words. |
| 646 | 13 | `private void booksPage(VBox p, boolean narrow)` | Its books, in the view the switch names (UX22, mockup 17): the jump chips, then the three parts, each the Picture's or the Statement's. |
| 661 | 6 | `private VBox jumpRow()` | The chips that jump to each part - Profit, The sheet, Money (Profit or loss and Financial position over the Statement) - the one last landed on lit. |
| 669 | 3 | `private SectorStatements.Table incomeTable(CentralBank cb)` | The income statement as its page passes it: what it earned and paid, the vault's interest beside it. |
| 674 | 3 | `private SectorStatements.Table sheetTable(CentralBank cb, DebtManager ledger)` | The balance sheet as its page passes it: the paper at the market's price, and the mark between that and face. |
| 678 | 3 | `private SectorStatements.Table moneyTable(CentralBank cb)` |  |
| 683 | 3 | `private static boolean holdsOrOwes(SectorStatements.Table t)` | Whether it holds something or owes something, this month or a year ago: with neither its sheet is a line of words. |
| 688 | 3 | `private static boolean madeOrDestroyed(SectorStatements.Table t)` | Whether it made or destroyed any money, this month or last: with none its money is a line of words. |
| 693 | 10 | `private VBox nothingEarned(CentralBank cb, SectorStatements.Table t)` | What the income statement is when nothing was earned or paid: one line, and the few figures there still are (a loss carried, the vault's interest, what it remitted). |

### the Picture: what each of the three pages drew over its statement (lines 704-753)

| line | len | member | says |
|---:|---:|---|---|
| 707 | 8 | `private VBox profitPicture(CentralBank cb)` | Its profit, the Picture's first part: its ratios; one line with nothing earned or paid. |
| 717 | 7 | `private VBox sheetPicture(CentralBank cb, DebtManager ledger)` | Its sheet, the Picture's second part: its ratios; one line while it holds and owes nothing. |
| 726 | 27 | `private VBox moneyPicture(CentralBank cb, DebtManager ledger, boolean narrow)` | Its money, the Picture's third part: its ratios, then the cards - M0 in its parts, M2 against M0, what the public holds, M2 and M0 as a chart, the vault's and the gold's once they have something, and since founding. |

### the Statement: the three CentralBankStatements tables, each against the comparison its model carries (lines 754-968)

| line | len | member | says |
|---:|---:|---|---|
| 757 | 12 | `private VBox profitStatement(CentralBank cb)` | The income statement, against last month, its ratios beside it; one line with nothing earned or paid. |
| 771 | 12 | `private VBox sheetStatement(CentralBank cb, DebtManager ledger)` | The balance sheet, against a year ago, its ratios beside it; one line while it holds and owes nothing. |
| 785 | 12 | `private VBox moneyStatement(CentralBank cb)` | The money made and destroyed, against last month as money(cb) has it, its ratios beside it; one line with none made or destroyed. |
| 803 | 17 | `private VBox statementBlock(SectorStatements.Table t, String key, String nilKey, String thenWord, String shareWord, String base...` | A statement as the commercial bank's Statement draws its own (BankScreen.statementBlock()): the title block, the toolbar (the change and the share, Wide) and the table in a card, under it "lines at nothing" - how many... |
| 822 | 11 | `private Button nilButton(String key, int count, boolean open)` | A statement's "lines at nothing": how many it leaves off, and the press that shows them dimmed in their places (and puts them away again). |
| 835 | 3 | `private static String of(double part, double whole)` | A part over its whole as a share, "—" with no whole. |
| 843 | 28 | `private VBox incomeRatios(CentralBank cb, SectorStatements.Table t)` | The income statement's ratios: its return on what it holds, each source's share of what it earned, what its reserves cost, how much of the profit goes to the treasury, and the loss it still carries. |
| 873 | 20 | `private VBox sheetRatios(CentralBank cb, DebtManager ledger)` | The balance sheet's ratios: its equity and its paper over its assets, its draw on the treasury's ceiling, the parts of M0, its vault, and the market's mark on its paper. |
| 895 | 10 | `private VBox moneyRatios(CentralBank cb)` | The money statement's ratios: what was made and what was destroyed against the M0 the month opened with, and what M0 moved by. |
| 907 | 4 | `private void ratio(List<Node> rows, double amount, String name, String value, String tone, String info)` | One of a book's ratios; in the panel one of nothing is left out (UX12), as its statement's lines of nothing are. |
| 913 | 4 | `private VBox ratios(List<Node> rows)` | A book's ratios in their column: the panel's whole width, or beside the statement. |
| 919 | 19 | `private static String incomeSaid(String id)` | An (i) for a row of the income statement, by its id; null for a row that needs none. |
| 940 | 12 | `private static String sheetSaid(String id)` | An (i) for a row of the balance sheet, by its id; null for a row that needs none. |
| 954 | 8 | `private static String moneySaid(String id)` | An (i) for a row of the money statement, by its id; null for a row that needs none. |
| 964 | 4 | `private static String monthsLeft(double months)` | Months left in words: "7.5 months", "4.2 years"; "—" with none. |

### HOLDINGS (CBK1, 2026-11-26) (lines 969-1104)

| line | len | member | says |
|---:|---:|---|---|
| 987 | 18 | `private void holdingsPage(VBox p, boolean narrow)` | The Holdings page: its figures, the ladder, then the cards there is something on. |
| 1007 | 8 | `private List<PanelPieces.Figure> holdingsFigures(CentralBank cb, DebtManager ledger)` | What it holds at face and of the city's paper, and where its dial aims: the Holdings page's four. |
| 1017 | 7 | `private VBox ladderCard(DebtManager ledger)` | ITS PAPER, BY WHEN IT MATURES: the ladder as a table. |
| 1026 | 17 | `private static GridPane ladderTable(List<CentralBankStatements.Rung> rungs, Formats.Unit unit)` | The ladder: a row to a rung, the last "Every piece", in the table pieces the commercial bank's lending tables use. |
| 1045 | 10 | `private VBox bookCard(CentralBank cb, DebtManager ledger)` | ITS BOOK AT MARKET: its paper at face and at market, the mark between, the months left on average. |
| 1057 | 17 | `private VBox boughtThisMonthCard(CentralBank cb)` | BOUGHT AND SOLD THIS MONTH: what it paid for paper and from whom, what it sold, what the paper paid it, and the gains: the lines there is something on. |
| 1076 | 11 | `private VBox boughtSinceFoundingCard(CentralBank cb)` | SINCE FOUNDING: what it paid for paper and was paid for it, and of the buying from the families and the treasury at issue. |
| 1089 | 15 | `private VBox curveCard(DebtManager ledger)` | WHAT IT TAKES OFF THE CURVE: for a year, five, ten and thirty, the term premium and what its holdings take off it. |

### MONEY'S CARDS (CBK1, 2026-11-26; the statement of it since UX12; Its books' Picture since UX22) (lines 1105-1155)

| line | len | member | says |
|---:|---:|---|---|
| 1117 | 3 | `private static String timesWords(double times)` | M2 over M0 as "3.4 times", to two places under one ("0.02 times"); "—" with no M0. |
| 1122 | 5 | `private static Node m0Bar(CentralBank cb)` | M0 in its two parts. |
| 1129 | 10 | `private VBox partsCard(CentralBank cb)` | M0 IN ITS PARTS: reserves and currency as a bar and as lines, each of M0. |
| 1141 | 4 | `private Node part(String name, double held, CentralBank cb)` | One of M0's parts and its share; nothing in the panel for a part of nothing. |
| 1147 | 8 | `private VBox againstM2Card(CentralBank cb)` | M2 AGAINST M0: what the public holds, what the central bank made, and how many times as much. |

### what the public holds (UX22, from Finances' Money) (lines 1156-1230)

| line | len | member | says |
|---:|---:|---|---|
| 1159 | 6 | `private VBox publicCard(CentralBank cb)` | WHAT THE PUBLIC HOLDS - M2: M2 as a bar of its four parts and a line each, the households', the businesses' and the world's deposits and the currency (the card Finances' Money page had). |
| 1167 | 26 | `private List<Node> publicRows(CentralBank cb)` | The card's lines without its head - M2, its bar, its key and a line a part - which the Overview's docked Money card draws under a head of its own. |
| 1195 | 13 | `private VBox vaultCard(CentralBank cb, DebtManager ledger)` | THE VAULT: the foreign reserves at today's rate, how much of it is money this bank made, and what defending the currency has spent. |
| 1210 | 9 | `private VBox goldCard(CentralBank cb)` | GOLD: what the mint paid out, what the gold it paid retired, and what is still to retire. |
| 1221 | 9 | `private VBox madeSinceFoundingCard(CentralBank cb)` | SINCE FOUNDING: the money it made and destroyed, what it printed for the treasury, what it remitted, and M0 now. |

### HISTORY (CBK1, 2026-11-26) (lines 1231-1286)

| line | len | member | says |
|---:|---:|---|---|
| 1246 | 16 | `private void historyPage(VBox p, boolean narrow)` | The History page: the charts - or a line saying the history is too young. |
| 1264 | 22 | `private void chart(List<VBox> out, String key, String title, HistorySave h, String[] keys, String[] names, String[] colours, St...` | One chart, the last ten years or the whole history while it is younger, in the width there is; none of a series of money that has never left nothing. |

