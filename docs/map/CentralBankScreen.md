# CentralBankScreen.java - 1,016 lines · 65 methods · 7 constants · interface

`ham/citybuildersim/ui/CentralBankScreen.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation
> and trust - and under them the Overview; the dials ({@link CentralDials}); Inflation &amp; trust (prices against the target, how
> far people trust it, the real rate and what the rule would set); its books (its income, its balance sheet, and its money: what it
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
> StatementView as the sectors' and the commercial bank's are (BankScreen.profitStatementView()), beside ratios whose parts
> are the bank's own getters; the screen sums and works out nothing a statement already holds. The other pages
> read the same getters as cards (the holdings' ladder is CentralBankStatements.ladder()), and work out no more than a
> share of one getter over another.
> 
> <p>UX12 made the nine pages six. UX1's audit 4: nine tabs held about two pages (Holdings 28 rows of $0, an income statement of
> "-"), the dials were on three pages drawn three ways, and an equity of minus 214% of its assets was a grey ratio. A page with
> nothing on it is one line now and a chip only once it has something, the dials are one page, and what is in danger is coloured by
> the model's own lines ({@link Danger}).

**Uses:** [Palette](Palette.md) (119), [Kept](Kept.md) (60), [CentralBankStatements](CentralBankStatements.md) (47), [CentralBank](CentralBank.md) (37), [PanelPieces](PanelPieces.md) (31), [Icons](Icons.md) (25), [DebtManager](DebtManager.md) (18), [Danger](Danger.md) (17), [CentralDials](CentralDials.md) (16), [FinancesScreen](FinancesScreen.md) (12), [SectorStatements](SectorStatements.md) (10), [StatementView](StatementView.md) (9), [SectorScreen](SectorScreen.md) (7), [Expectations](Expectations.md) (6), [Formats](Formats.md) (6), [BankScreen](BankScreen.md) (5), [PolicyScreen](PolicyScreen.md) (5), [TimeChart](TimeChart.md) (5), [PriceIndex](PriceIndex.md) (3), [CityCalendar](CityCalendar.md) (3), [HistorySave](HistorySave.md) (3), [UserInterface](UserInterface.md) (2), [HistoryScreen](HistoryScreen.md) (2), [Game](Game.md) (1), [ChartModel](ChartModel.md) (1)

**Used by (10):** [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [CentralDials](CentralDials.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 70 | THE FRAME (CBK1, 2026-11-26; its six pages and its figures UX12) |
| 249 | · the pieces of its pages |
| 272 | THE OVERVIEW (CBK1, 2026-11-26; UX12) |
| 366 | ITS STATEMENTS (CBK1, 2026-11-26) |
| 583 | HOLDINGS (CBK1, 2026-11-26) |
| 728 | INFLATION & TRUST (CBK1, 2026-11-26; its colours UX12) |
| 808 | MONEY (CBK1, 2026-11-26; with the statement of it since UX12) |
| 889 | · what the public holds (UX22, from Finances' Money) |
| 962 | HISTORY (CBK1, 2026-11-26) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `CentralBankScreen.OVERVIEW` | `"Overview", DIALS = "The dials", INFLATION = "Inflation & trust", INCOME = "I...` | The pages, one by one: the three of its books are INCOME, SHEET and MONEY. |
| 83 | `CentralBankScreen.PAGES` | `{ OVERVIEW, DIALS, INFLATION, INCOME, SHEET, MONEY, HOLDINGS, HISTORY }` | Every page, in the strip's order: the Overview first. |
| 86 | `CentralBankScreen.BOOKS` | `"Its books"` | The books' chip, and the three pages behind it, which are its tabs. |
| 87 | `CentralBankScreen.BOOK_PAGES` | `{ INCOME, SHEET, MONEY }` |  |
| 90 | `CentralBankScreen.PAGE_INFO` | `{ "The central bank at a glance: what it holds and owes, its month and what i...` | Each page's (i), in PAGES' order. |
| 598 | `CentralBankScreen.CURVE_TERMS` | `{ 12, 60, 120, 360 }` | The terms whose premium and compression the Holdings page lists, in months: a year, five, ten and thirty. |
| 974 | `CentralBankScreen.CHART_WIDE` | `560, CHART_TALL = 140` | How wide and how tall a chart of its History is on the wide page; down the panel it is the card's width. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `private final UserInterface ui` | The window this screen draws into: its game, its redraw. |
| 59 | `private final BankScreen bank` | The Bank tab this screen is a side of: the way back to the choice, the frame, and the formatters. |
| 62 | `final CentralDials dials` | Its dials, every one of them. |
| 111 | `String page` | Which page is open, one of PAGES; the rail's bank icon resets it to the Overview. |
| 114 | `final Set<String> openLines` | What the player has opened on a statement - a line's note - by key, so a redraw on the clock leaves it open (BankScreen.openLines'). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 964 | **type** `final class CentralBankScreen` | The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation and trust - and under them the Overview; the dials ({@link CentralDials}); Inflation &am... |
| 64 | 5 | `CentralBankScreen(UserInterface ui, BankScreen bank)` |  |

### THE FRAME (CBK1, 2026-11-26; its six pages and its figures UX12) (lines 70-248)

| line | len | member | says |
|---:|---:|---|---|
| 117 | 4 | `static String pageInfo(String page)` | A page's (i) by its name. |
| 123 | 4 | `static boolean isBook(String page)` | Whether a page is one of its books. |
| 129 | 5 | `static String pageNamed(String name)` | The page a chip or a door's name opens: itself, the first of the books for their chip, the Overview for a name there is none of. |
| 136 | 5 | `boolean hasHoldings()` | Whether it holds, or has ever traded, the city's paper: Holdings is a chip only then. |
| 143 | 1 | `boolean hasHistory()` | Whether its history is long enough for a chart: History is a chip only then. |
| 146 | 6 | `List<String> chips()` | The chips this month: those of the pages with something on them, and the open page's, so a door to one with nothing lands on a page that is lit. |
| 154 | 10 | `static String iconOf(String chip)` | A chip's icon. |
| 166 | 4 | `HBox head()` | The head: "Bank › The central bank", at its right the door to its dials. |
| 172 | 5 | `Label dialsDoor()` | The door to its dials, at the policy rate; on the dials themselves, the one to Policy's pages of the rate. |
| 179 | 7 | `Node strip()` | The chips, the one of the page open lit; without their icons in the panel, where they are one row. |
| 188 | 1 | `Node bookTabs()` | The books' three pages as tabs; null on any other page. |
| 191 | 24 | `List<PanelPieces.Figure> figures()` | Its six figures, each a door to the page that takes it apart, at the top of every page: the ones in danger in the danger's colour. |
| 217 | 5 | `static List<PanelPieces.Figure> capitals(List<PanelPieces.Figure> figures)` | Figures with their labels in capitals, as every strip of the panel's has them. |
| 224 | 9 | `HBox figuresWide()` | ...as the wide page's strip of cells, in one row. |
| 235 | 13 | `void page(VBox p)` | The page open, drawn into the scroller's page. |

### the pieces of its pages (lines 249-271)

| line | len | member | says |
|---:|---:|---|---|
| 252 | 5 | `private static VBox folded(String says, String doorWords, Runnable go)` | A page or a card with nothing on it: one line, and the door to what would put something there (null: none). |
| 259 | 3 | `private static void money(List<Node> rows, String label, double thousands, String tone)` | A line of money on a card, only while there is something on it, in a scope of its own so it shifts none after it. |
| 264 | 7 | `private static Node[] rows(Node head, List<Node> rows, String none)` | A card of the lines there are, or of one saying there are none. |

### THE OVERVIEW (CBK1, 2026-11-26; UX12) (lines 272-365)

| line | len | member | says |
|---:|---:|---|---|
| 281 | 10 | `private void overviewPage(VBox p, boolean narrow)` | The Overview: four cards of figures. |
| 293 | 13 | `private VBox holdsCard(CentralBank cb)` | WHAT IT HOLDS: its advances against the treasury's ceiling, its paper and its vault; a click opens the balance sheet. |
| 308 | 12 | `private VBox owesCard(CentralBank cb)` | WHAT IT OWES: M0 in its two parts as a bar, and its equity, red below nothing; a click opens its money. |
| 322 | 5 | `private static Node m0Bar(CentralBank cb)` | M0 in its two parts. |
| 329 | 14 | `private VBox monthCard(CentralBank cb)` | ITS MONTH: what it earned and paid, its profit and what the strike did with it, and the loss it carries; a click opens the income statement. |
| 345 | 10 | `private VBox setsCard(CentralBank cb)` | WHAT IT SETS: each of its dials as it stands, a door to the dial itself. |
| 357 | 8 | `private HBox setLine(String name, String now, String dial)` | A dial and where it stands, its name the door to it. |

### ITS STATEMENTS (CBK1, 2026-11-26) (lines 366-582)

| line | len | member | says |
|---:|---:|---|---|
| 379 | 4 | `private static boolean either(SectorStatements.Table t, String row)` | Whether a statement's row has something on it, in either column. |
| 385 | 3 | `static boolean earnsOrPays(SectorStatements.Table t)` | Whether its income statement has a line of income or expense this month or last: with none it is a line of words. |
| 390 | 25 | `private void incomePage(VBox p)` | The income statement, formal, this month against last, its ratios beside it; one line with nothing earned or paid. |
| 417 | 17 | `private void sheetPage(VBox p)` | The balance sheet, formal, this month against a year ago, its ratios beside it; one line while it holds and owes nothing. |
| 436 | 14 | `private Node statement(SectorStatements.Table t, String key, String nowWord, String thenWord, String shareWord, double base, do...` | A statement as BankScreen draws its own: the title block, the toolbar and the table in a card, the ratios beside it. |
| 452 | 3 | `private static String of(double part, double whole)` | A part over its whole as a share, "—" with no whole. |
| 460 | 25 | `private VBox incomeRatios(CentralBank cb, SectorStatements.Table t)` | The income statement's ratios: its return on what it holds, each source's share of what it earned, what its reserves cost, how much of the profit goes to the treasury, and the loss it still carries. |
| 487 | 20 | `private VBox sheetRatios(CentralBank cb, DebtManager ledger)` | The balance sheet's ratios: its equity and its paper over its assets, its draw on the treasury's ceiling, the parts of M0, its vault, and the market's mark on its paper. |
| 509 | 10 | `private VBox moneyRatios(CentralBank cb)` | The money statement's ratios: what was made and what was destroyed against the M0 the month opened with, and what M0 moved by. |
| 521 | 4 | `private void ratio(List<Node> rows, double amount, String name, String value, String tone, String info)` | One of a book's ratios; in the panel one of nothing is left out (UX12), as its statement's lines of nothing are. |
| 527 | 4 | `private VBox ratios(List<Node> rows)` | A book's ratios in their column: the panel's whole width, or beside the statement. |
| 533 | 19 | `private static String incomeSaid(String id)` | An (i) for a row of the income statement, by its id; null for a row that needs none. |
| 554 | 12 | `private static String sheetSaid(String id)` | An (i) for a row of the balance sheet, by its id; null for a row that needs none. |
| 568 | 8 | `private static String moneySaid(String id)` | An (i) for a row of the money statement, by its id; null for a row that needs none. |
| 578 | 4 | `private static String monthsLeft(double months)` | Months left in words: "7.5 months", "4.2 years"; "—" with none. |

### HOLDINGS (CBK1, 2026-11-26) (lines 583-727)

| line | len | member | says |
|---:|---:|---|---|
| 601 | 18 | `private void holdingsPage(VBox p, boolean narrow)` | The Holdings page: its figures, the ladder, then the cards there is something on. |
| 621 | 8 | `private List<PanelPieces.Figure> holdingsFigures(CentralBank cb, DebtManager ledger)` | What it holds at face and of the city's paper, and where its dial aims: the Holdings page's four. |
| 631 | 10 | `private VBox ladderCard(DebtManager ledger)` | ITS PAPER, BY WHEN IT MATURES: the ladder as a table. |
| 643 | 17 | `private static GridPane ladderTable(List<CentralBankStatements.Rung> rungs, Formats.Unit unit)` | The ladder: a row to a rung, the last "Every piece", in the table pieces the commercial bank's lending tables use. |
| 662 | 11 | `private VBox bookCard(CentralBank cb, DebtManager ledger)` | ITS BOOK AT MARKET: its paper at face and at market, the mark between, the months left on average. |
| 675 | 20 | `private VBox boughtThisMonthCard(CentralBank cb)` | BOUGHT AND SOLD THIS MONTH: what it paid for paper and from whom, what it sold, what the paper paid it, and the gains: the lines there is something on. |
| 697 | 11 | `private VBox boughtSinceFoundingCard(CentralBank cb)` | SINCE FOUNDING: what it paid for paper and was paid for it, and of the buying from the families and the treasury at issue. |
| 710 | 17 | `private VBox curveCard(DebtManager ledger)` | WHAT IT TAKES OFF THE CURVE: for a year, five, ten and thirty, the term premium and what its holdings take off it. |

### INFLATION & TRUST (CBK1, 2026-11-26; its colours UX12) (lines 728-807)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 10 | `private void inflationPage(VBox p, boolean narrow)` | The Inflation & trust page: four cards. |
| 753 | 15 | `private VBox inflationCard(DebtManager ledger, PriceIndex px)` | INFLATION: this year's, the one the rule read, the target, the gap in points, and what people expect. |
| 770 | 19 | `private VBox credibilityCard()` | CREDIBILITY: how far people trust it, a gauge between the least and the most it can be, and PolicyScreen's words for its month. |
| 791 | 7 | `private VBox realRateCard(DebtManager ledger)` | THE REAL RATE: the dial less what people expect, and the real rate against the world's. |
| 800 | 7 | `private VBox ruleSaysCard()` | THE RULE: what it wants, where the dial stops, who holds what and the inflation it answers, as figures, with the door to the dials. |

### MONEY (CBK1, 2026-11-26; with the statement of it since UX12) (lines 808-888)

| line | len | member | says |
|---:|---:|---|---|
| 821 | 33 | `private void moneyPage(VBox p, boolean narrow)` | The Money page: the statement of what it made and destroyed (a line with nothing on it), then the cards, the vault's and the gold's only once they have something. |
| 856 | 3 | `private static String timesWords(double times)` | M2 over M0 as "3.4 times", to two places under one ("0.02 times"); "—" with no M0. |
| 861 | 11 | `private VBox partsCard(CentralBank cb)` | M0 IN ITS PARTS: reserves and currency as a bar and as lines, each of M0. |
| 874 | 4 | `private Node part(String name, double held, CentralBank cb)` | One of M0's parts and its share; nothing in the panel for a part of nothing. |
| 880 | 8 | `private VBox againstM2Card(CentralBank cb)` | M2 AGAINST M0: what the public holds, what the central bank made, and how many times as much. |

### what the public holds (UX22, from Finances' Money) (lines 889-961)

| line | len | member | says |
|---:|---:|---|---|
| 892 | 27 | `private VBox publicCard(CentralBank cb)` | WHAT THE PUBLIC HOLDS - M2: M2 as a bar of its four parts and a line each, the households', the businesses' and the world's deposits and the currency (the card Finances' Money page had). |
| 921 | 15 | `private VBox vaultCard(CentralBank cb, DebtManager ledger)` | THE VAULT: the foreign reserves at today's rate, how much of it is money this bank made, and what defending the currency has spent. |
| 938 | 11 | `private VBox goldCard(CentralBank cb)` | GOLD: what the mint paid out, what the gold it paid retired, and what is still to retire. |
| 951 | 10 | `private VBox madeSinceFoundingCard(CentralBank cb)` | SINCE FOUNDING: the money it made and destroyed, what it printed for the treasury, what it remitted, and M0 now. |

### HISTORY (CBK1, 2026-11-26) (lines 962-1016)

| line | len | member | says |
|---:|---:|---|---|
| 977 | 16 | `private void historyPage(VBox p, boolean narrow)` | The History page: the charts - or a line saying the history is too young. |
| 995 | 21 | `private void chart(List<VBox> out, String key, String title, HistorySave h, String[] keys, String[] names, String[] colours, St...` | One chart, the last ten years or the whole history while it is younger, in the width there is; none of a series of money that has never left nothing. |

