# MoneyBench.java - 1,223 lines · 153 methods · 21 constants · interface

`ham/citybuildersim/ui/MoneyBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
> the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
> 
> <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
> dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.

**Uses:** [FollowBench](FollowBench.md) (57), [BankScreen](BankScreen.md) (40), [CentralDials](CentralDials.md) (21), [TradeScreen](TradeScreen.md) (21), [CentralBankScreen](CentralBankScreen.md) (19), [SectorStatements](SectorStatements.md) (11), [StatementView](StatementView.md) (10), [Sankey](Sankey.md) (10), [Money](Money.md) (10), [TradeRiver](TradeRiver.md) (9), [PartnersView](PartnersView.md) (7), [Alerts](Alerts.md) (6), [SankeyPane](SankeyPane.md) (6), [PolicyScreen](PolicyScreen.md) (5), [Palette](Palette.md) (4), [FrameBench](FrameBench.md) (4), [PagePictures](PagePictures.md) (4), [Pieces](Pieces.md) (3), [Bank](Bank.md) (3), [CentralBankStatements](CentralBankStatements.md) (3), [CorporateBond](CorporateBond.md) (3), [FinancesBench](FinancesBench.md) (3), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [KeptBench](KeptBench.md) (2), [Formats](Formats.md) (2), [FinancesScreen](FinancesScreen.md) (2), [FinanceSheets](FinanceSheets.md) (2), [MapBuildings](MapBuildings.md) (2), [PanelPieces](PanelPieces.md) (2)... and 9 more

**Used by (1):** [MoneyPagesCheck](MoneyPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 210 | · what is on the page |
| 366 | · a dial |
| 474 | · the commercial bank's Its books, Picture \| Statement (UX22) |
| 643 | · the central bank's Its books, Picture \| Statement (UX22) |
| 703 | · the Bank's switch and the bond market (UX22) |
| 769 | · the commercial bank's Overview and Lending (UX22) |
| 1117 | · the central bank's Overview and its dials (UX22) |
| 1149 | · the nodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `MoneyBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 38 | `MoneyBench.EDGE` | `1` | A node may stand this far past the page's side (px): a layout's rounding. |
| 41 | `MoneyBench.RATE` | `CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT...` | The dials' cards, by the key a door names. |
| 45 | `MoneyBench.BAD` | `Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE` | The colours of danger, and of none. |
| 48 | `MoneyBench.DIALS` | `"central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen....` | The pages of the dials, of nothing held, its books (the Picture; STATEMENT is the same page in the Statement view) and its history. |
| 481 | `MoneyBench.BOOKS` | `BankScreen.BOOKS, PROFIT_PART = BankScreen.PROFIT_PART, SHEET_PART = BankScre...` | Its books' three parts as the jump chips land on them, and the page's own name. |
| 484 | `MoneyBench.BOOKS_DOCK` | `BankScreen.BOOKS_DOCK` | The dock Its books' Picture docks its cards under. |
| 487 | `MoneyBench.PICTURE_JUMPS` | `List.of(BankScreen.PICTURE_JUMPS), STATEMENT_JUMPS = List.of(BankScreen.STATE...` | The words of the jump chips over the Picture and over the Statement, and the heads of the two statements' comparison column. |
| 488 | `MoneyBench.LAST_MONTH` | `BankScreen.LAST_MONTH, A_YEAR_AGO = BankScreen.A_YEAR_AGO` |  |
| 491 | `MoneyBench.NIL_INCOME` | `BankScreen.NIL_INCOME, NIL_SHEET = BankScreen.NIL_SHEET` | The keys of the two statements' "lines at nothing". |
| 494 | `MoneyBench.AT_NOTHING` | `StatementView.AT_NOTHING` | How faint a line at nothing is drawn when it is shown: the model's own constant for it, StatementView's. |
| 646 | `MoneyBench.CB_PROFIT_PART` | `CentralBankScreen.PROFIT_PART, CB_SHEET_PART = CentralBankScreen.SHEET_PART, ...` | Its books' three parts as the jump chips land on them, the words of the chips over the Picture and over the Statement, and the keys of the three "lines at nothing". |
| 647 | `MoneyBench.CB_PICTURE_JUMPS` | `List.of(CentralBankScreen.PICTURE_JUMPS), CB_STATEMENT_JUMPS = List.of(Centra...` |  |
| 648 | `MoneyBench.CB_NILS` | `List.of(CentralBankScreen.NIL_INCOME, CentralBankScreen.NIL_SHEET, CentralBan...` |  |
| 706 | `MoneyBench.PLACES` | `List.of(BankScreen.PLACES)` | The switch's three places, in its order, and the dock the bond market shows a bond's book under. |
| 707 | `MoneyBench.COMMERCIAL` | `BankScreen.COMMERCIAL, CENTRAL = BankScreen.CENTRAL, BONDS = BankScreen.BONDS...` |  |
| 779 | `MoneyBench.BORROWERS_LISTED` | `BankScreen.BORROWERS_LISTED` | The most borrowers the panel lists one by one, and how a leverage reads in a row. |
| 780 | `MoneyBench.OVERVIEW_DOCK` | `BankScreen.OVERVIEW_DOCK, LENDING_DOCK = BankScreen.LENDING_DOCK, CREDIT_TITL...` |  |
| 1026 | `MoneyBench.RIVER_IN` | `List.of("Sold abroad", "Income from abroad, net", "Capital in", "The month's ...` | The bands the river can have, and what is wrong with it drawn in the panel with every one of them, all but the first two px tall. |
| 1111 | `MoneyBench.EXCHANGE` | `TradeScreen.EXCHANGE_CARD, COVER = TradeScreen.COVER, LEAVE = TradeScreen.LEA...` |  |
| 1120 | `MoneyBench.INFLATION_CARD` | `CentralBankScreen.INFLATION_CARD, CENTRAL_DOCK = CentralBankScreen.OVERVIEW_D...` | The Overview's card of inflation and trust (a door lands on it), the dock the Overview and the dials dock under, and the dials' verdict, market's path and reform row. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `public final FrameBench frame` |  |
| 52 | `private final Game g` |  |
| 911 | `private FinancesBench desk` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 1192 | **type** `public final class MoneyBench` | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide, what does not fit on it, and each dial's slider, steps and chips wor... |
| 54 | 4 | `public MoneyBench(Game g) throws Exception` |  |
| 60 | 10 | `public List<String> pages()` | Every page of the two tabs: the Bank's bond market, the commercial bank's (Its books both ways, Picture and Statement), the central bank's, Trade's, and the first partner's. |
| 72 | 12 | `public List<String> states()` | ...and what a page of Trade is with a choice made on it: the river, by business, every line of a table, the year, an ask, a sale, a nation nothing was traded with. |
| 86 | 35 | `public void open(String page) throws Exception` | A page opened by its screen's own door, in the form the window opens it in. |
| 123 | 4 | `public int partner()` | The nation the month's table ranks first (its number), or the first there is. |
| 129 | 8 | `public int stranger()` | The first nation nothing was ever sold to or bought from (its number), 0 with none. |
| 139 | 1 | `public void openNation(int nation) throws Exception` | A nation's page opened, as a row's link opens it. |
| 142 | 1 | `public void wide() throws Exception` | The page on show laid wide, and back in the panel. |
| 143 | 1 | `public void panel() throws Exception` |  |
| 144 | 1 | `public boolean inPanel() throws Exception` |  |
| 147 | 1 | `public void openDial(String key) throws Exception` | A door to a dial, as another page's is. |
| 150 | 1 | `public void openCentral(String page) throws Exception` | A door to one of the central bank's pages by a name, old or new. |
| 153 | 13 | `public void door(String which) throws Exception` | Any other door, pressed. |
| 168 | 7 | `public String bankAt() throws Exception` | Where the Bank tab stands: its side and page, "central/The dials". |
| 177 | 7 | `public String tradeAt() throws Exception` | Where the Trade tab stands: its page, "trade/The month", or the nation's, "trade/nation:12". |
| 186 | 3 | `public boolean tradeInView(String target) throws Exception` | Whether the top of a card of Trade a door names stands in the window of its page's scroller. |
| 191 | 3 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. |
| 195 | 5 | `private static boolean inView(Node card, ScrollPane sp)` |  |
| 202 | 7 | `public List<Node> nodesOf(String words) throws Exception` | The nodes that write these words on the page, in order. |

### what is on the page (lines 210-365)

| line | len | member | says |
|---:|---:|---|---|
| 213 | 7 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 222 | 7 | `public List<String> tonesOf(String words) throws Exception` | The colours a page writes these words in, each time it says them. |
| 231 | 6 | `public String figureTone(String label) throws Exception` | The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. |
| 239 | 6 | `public String figure(String label) throws Exception` | ...and its words; "" with none. |
| 246 | 11 | `private Labeled figureOf(String label)` |  |
| 259 | 12 | `public String headTone(String label) throws Exception` | The colour of a tile of the header, by its label. |
| 273 | 5 | `private static String tone(Labeled l)` | What a label's style says its colour is: the palette's hex, or "" for the theme's. |
| 280 | 31 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words. |
| 313 | 13 | `private static void over(List<Text> texts, List<String> out)` | Which words lie over others. |
| 328 | 21 | `public List<String> faultsNarrowed() throws Exception` | The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). |
| 351 | 14 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |

### a dial (lines 366-473)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 1 | **type** `public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean sh...` | One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. |
| 372 | 13 | `public Dial dial(String card, String under) throws Exception` | The dial on a card (and, of a card of many, the one under these words), or null with no slider there. |
| 387 | 7 | `public int sliders(String card) throws Exception` | How many sliders a card has. |
| 396 | 10 | `public void step(String card, String under, boolean up) throws Exception` | One step pressed, up or down. |
| 408 | 10 | `public String drag(String card, String under, double to) throws Exception` | The thumb dragged to a value and let go: what the reading says as it passes. |
| 420 | 7 | `public List<String> chips(String card, String under) throws Exception` | The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. |
| 429 | 11 | `public void chip(String card, String under, String words) throws Exception` | A chip pressed. |
| 442 | 1 | `public boolean press(String card, String starts) throws Exception` | A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. |
| 445 | 1 | `public boolean press(String starts) throws Exception` | The first of the page's own words that start so, pressed. |
| 447 | 15 | `private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception` |  |
| 464 | 9 | `public boolean pageChip(String words) throws Exception` | A chip of a strip (Pieces.chipStrip()) pressed, by its words; false with none. |

### the commercial bank's Its books, Picture | Statement (UX22) (lines 474-642)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 1 | `public static String pageOf(String name)` | The page an old name of the commercial bank's is on (Profit, Balance sheet and Capital & owners are Its books), and the part of it a door by that name lands on. |
| 478 | 1 | `public static String partOf(String name)` |  |
| 497 | 7 | `public List<String> doors() throws Exception` | The names of the Overview's doors, in its order. |
| 506 | 1 | `public boolean partInView(String part) throws Exception` | Whether the top of one of Its books' parts stands in the window of the page's scroller: where a jump chip or a door lands. |
| 509 | 1 | `public boolean statementView() throws Exception` | The view the switch is on: whether it is the Statement. |
| 512 | 1 | `public String partLit() throws Exception` | Which part the jump chips have lit. |
| 515 | 1 | `public void pickView(boolean statement) throws Exception` | The switch's segment pressed, as a click on it would (BankScreen.pickView). |
| 518 | 1 | `public boolean nilOpen(String key) throws Exception` | Whether a statement's "lines at nothing" is open (its key in the screen's open set). |
| 521 | 7 | `public List<String> rowIds() throws Exception` | The id of every statement row on the page, in the order drawn. |
| 530 | 11 | `public List<String> rowWords(String id) throws Exception` | The words of the first row on the page that has this id, in the order they are laid: its note, its label, then its figures; its opacity first, as "0.45" or "1". |
| 543 | 13 | `public boolean pressButton(String starts, int nth) throws Exception` | The nth button of the page whose words start so (a "lines at nothing" fold), pressed; false with none. |
| 558 | 7 | `public List<ham.citybuildersim.Sankey> sankeys(boolean docked) throws Exception` | Every Sankey the page draws, or the dock draws, as it was handed to its pane. |
| 567 | 8 | `public int sankeyParts(boolean docked) throws Exception` | What the first Sankey on the page, or in the dock, has painted: its bands, boxes and labels (the pane's own parts). |
| 577 | 6 | `public double[] gaugeLines(boolean leverage) throws Exception` | A capital ratio's gauge as the page measures it: {the ratio, its minimum, its target, the top of its band}, and the colour of its figure; the leverage ratio's or the risk-weighted. |
| 583 | 1 | `public String gaugeTone(boolean leverage) throws Exception` |  |
| 584 | 1 | `public String gaugeFigure(boolean leverage) throws Exception` |  |
| 587 | 25 | `public List<String> dockFaults() throws Exception` | What is wrong with the cards docked beside the panel: words cut short, words over words, and ink past the dock's side. |
| 614 | 1 | `public String gaugeKey(boolean leverage) throws Exception` | A gauge's key line as the page says it: the minimum, the target and the top of its band. |
| 617 | 6 | `public void openFold(String key) throws Exception` | A fold of the Bank opened by its key, as a click on it would, the page drawn again. |
| 628 | 14 | `public List<String> statementRows(boolean income, boolean all) throws Exception` | The id of every row of the bank's income statement (`income`) or of its statement of financial position that the statement keeps: StatementView.nil() reads each against the comparison column the statement always has. |

### the central bank's Its books, Picture | Statement (UX22) (lines 643-702)

| line | len | member | says |
|---:|---:|---|---|
| 651 | 1 | `public static String cbPageOf(String name)` | The page an old name of the central bank's (Income, Balance sheet, Money) is on, and the part of Its books a door by that name lands on (null for a name that is none of the three). |
| 652 | 1 | `public static String cbPartOf(String name)` |  |
| 655 | 1 | `public String centralPartLit() throws Exception` | Which part of the central bank's Its books the jump chips have lit. |
| 658 | 1 | `public boolean centralNilOpen(String key) throws Exception` | Whether one of the central bank's statements' "lines at nothing" is open (its key in the screen's open set). |
| 661 | 8 | `public ham.citybuildersim.SectorStatements.Table centralTable(int which) throws Exception` | One of the central bank's three statements - 0 its income, 1 its sheet, 2 its money - as its page passes it to the view. |
| 674 | 12 | `public List<String> centralRows(int which, boolean all) throws Exception` | The id of every row of one of the central bank's statements (0 income, 1 sheet, 2 money) that the statement keeps - StatementView.nil() reads each against the comparison column the statement always has - or, with `all... |
| 688 | 3 | `public static String figure(ham.citybuildersim.SectorStatements.Table t, double thousands)` | A figure as the statement writes it, in the one unit the table's largest needs: what a drawn row says. |
| 693 | 9 | `public boolean tapSankey(String key) throws Exception` | A node of the first Sankey on the page tapped, as a click on it would; false with no Sankey there. |

### the Bank's switch and the bond market (UX22) (lines 703-768)

| line | len | member | says |
|---:|---:|---|---|
| 710 | 1 | `public String tabOpensOn() throws Exception` | What the tab is on when it is first opened, the rail's way: the screen's own start. |
| 713 | 9 | `public boolean pickPlace(String name) throws Exception` | A place of the Bank's switch pressed by its name; false with none. |
| 724 | 1 | `public void pickBond(int id) throws Exception` | A bond picked from the bond market, as a click on its row would (the page redraws). |
| 727 | 1 | `public void closeBook() throws Exception` | The bond picked put back, as the book's close mark does: none picked, nothing asked for. |
| 730 | 1 | `public String asked() throws Exception` | What the bond market's box was asked for, as the page holds it. |
| 733 | 1 | `public void hub() throws Exception` | The Finances hub opened. |
| 736 | 1 | `public String docked() throws Exception` | The page whose cards are docked beside the panel, or null with none on show. |
| 739 | 7 | `public List<String> dockedWords() throws Exception` | Every word of the docked cards. |
| 748 | 5 | `public List<String> issuers()` | The businesses with a bond out, largest first as the market lists them, and every bond by the name its row has. |
| 754 | 5 | `public List<String> bondNames()` |  |
| 761 | 5 | `public int largestBond()` | The bond that is owed most, by its number, and its name as its book's title says it. |
| 767 | 1 | `public String bondTitle(int id)` |  |

### the commercial bank's Overview and Lending (UX22) (lines 769-1116)

| line | len | member | says |
|---:|---:|---|---|
| 772 | 1 | `public static String stanceWord(ham.citybuildersim.Bank bank)` | The verdict's chip and the gauge's figure, as the page says them. |
| 773 | 1 | `public static String capital(ham.citybuildersim.Bank bank)` |  |
| 776 | 1 | `public static String pts(double spread)` | A spread over prime as a borrower's row says it: "+2.06 pts". |
| 783 | 7 | `public List<String> borrowerRows() throws Exception` | The sectors' names, in the order Lending's rows are drawn in: a row is a box with a click, its second child the name over what it says. |
| 792 | 5 | `private static String rowKey(Node n)` | The key of the borrower a node is the row of, or null for any other node. |
| 798 | 5 | `private Node rowOf(String key)` |  |
| 805 | 8 | `public List<String> borrowerRow(String key) throws Exception` | Every word of one borrower's row, in order; empty with none. |
| 815 | 1 | `public void unpick() throws Exception` | The borrower picked on Lending forgotten: the worst is the one docked again. |
| 818 | 12 | `public boolean pressBorrower(String key) throws Exception` | A borrower's row pressed; false with none. |
| 835 | 15 | `public double[] leverageBar(String key) throws Exception` | A borrower's leverage bar as it is laid: where its two lines stand and where its fill ends, each as a share of the bar's track ({the watch line, the default point, the fill}); null with no bar there. |
| 852 | 16 | `public boolean pressDoor(String page) throws Exception` | A door of the Overview's six pressed, by its page's name: the card whose second row says it, and has the click; false with none. |
| 870 | 1 | `public ham.citybuildersim.MapBuildings.Lit pageSet() throws Exception` | What the page on show asks the map to light (MapCards.pageSet()), or null with nothing. |
| 873 | 1 | `public ham.citybuildersim.MapBuildings.Lit lit() throws Exception` | What the map has lit now (MapCards.lit()), or null with nothing. |
| 876 | 9 | `public List<String> legendWords() throws Exception` | Every word of the map's legend, in order; empty while it is not shown. |
| 887 | 12 | `public List<String> pageWords() throws Exception` | Every word of the page under the Bank's switch, in order: its figures, its chips and its cards, without the head and the switch's own three names. |
| 901 | 9 | `public String dialWhere(String key) throws Exception` | Where a dial's card stands against its page's window, for a failing check to say: the card's top, the window's top and bottom (scene px) and how far it is scrolled. |
| 914 | 4 | `public FinancesBench desk() throws Exception` | The tables, boxes and figures of the page on show read as Finances' were: FinancesBench over this bench's own window (the bond market's, UX22). |
| 921 | 7 | `public List<String> wideLines() throws Exception` | The lines of the page that have an "Open wide" beside them. |
| 930 | 11 | `public boolean openWide(String line) throws Exception` | The "Open wide" beside a line pressed; false with no such line. |
| 942 | 5 | `private List<Label> wideButtons()` |  |
| 949 | 5 | `private static String lineOf(Label button)` | The first words of the row an "Open wide" is in. |
| 956 | 6 | `public void shutFolds() throws Exception` | Every fold of the Bank and of Trade shut. |
| 967 | 5 | `public boolean mapDoor(int nation) throws Exception` | The doors of the map's card of a nation, the row the card puts under its grid (MapView.nationDoors()), and its door to the nation's trade pressed there; false with no such door. |
| 974 | 15 | `public boolean pressLine(String label) throws Exception` | A statement's line pressed by its label: the row that opens (Statement.bookLine()), not a key or a legend that says the same words; false with none. |
| 991 | 7 | `public double ruleMark(String card) throws Exception` | Where a card's slider marks what the rule wants (its "rule" mark), as a value of the dial; NaN with no such mark. |
| 1000 | 1 | `public boolean buying() throws Exception` | Whether the exchange is on buying. |
| 1003 | 3 | `public void exchangeOn(boolean buy) throws Exception` | The exchange's own toggle pressed, to buy or to sell. |
| 1008 | 9 | `public List<String[]> tradeFigures() throws Exception` | What Trade's five figures say in the panel, as the model has them. |
| 1019 | 5 | `public static List<String[]> nationFigures(List<ham.citybuildersim.NationsMap.Row> rows)` | A nation's figures as the strip has them, {label, figure}, of the map card's rows; and a row to give it. |
| 1030 | 6 | `public List<List<String>> riverBands() throws Exception` | The bands of the river as it stands: {the in side's, the out side's}, read off TradeRiver's Sankey (UX24). |
| 1038 | 25 | `public List<String> riverFaults() throws Exception` | What is wrong with the river drawn in the panel with all eight of its bands, all but the first two a hair tall (UX24: on the drawer). |
| 1065 | 7 | `public List<String> cardWords(String card) throws Exception` | Every word of a card. |
| 1074 | 3 | `public Double staged(String key) throws Exception` | What is staged on Policy under a key, or null with nothing. |
| 1079 | 6 | `public void stage(String key, double v) throws Exception` | A value staged on Policy under a key, as its page would. |
| 1087 | 6 | `public void dropStaged() throws Exception` | Everything staged dropped. |
| 1095 | 1 | `public static String pct2(double v)` | The formatters and the steps the screens write with. |
| 1096 | 1 | `public static String share(double v)` |  |
| 1097 | 1 | `public static String months(double v)` |  |
| 1098 | 1 | `public static double rateStep()` |  |
| 1099 | 1 | `public static double targetStep()` |  |
| 1100 | 1 | `public static double holdingsStep()` |  |
| 1101 | 1 | `public static double advancesStep()` |  |
| 1102 | 1 | `public static String regimeKey()` |  |
| 1103 | 1 | `public static String anchorKey()` |  |
| 1104 | 1 | `public static String rate(double v)` |  |
| 1105 | 1 | `public static String money(double thousands)` |  |
| 1106 | 1 | `public static String full(double thousands)` |  |
| 1107 | 1 | `public static double quiet()` |  |
| 1108 | 1 | `public static double over()` |  |
| 1109 | 1 | `public static double falling()` |  |
| 1110 | 1 | `public static String hand(boolean rules)` |  |
| 1114 | 1 | `public static String you()` |  |
| 1115 | 1 | `public static String rule()` |  |

### the central bank's Overview and its dials (UX22) (lines 1117-1148)

| line | len | member | says |
|---:|---:|---|---|
| 1124 | 6 | `public String[] verdict() throws Exception` | The Overview's verdict as the screen words it: its headline, its tone, its tag and its sentence. |
| 1132 | 6 | `public String[] dialsVerdict() throws Exception` | The dials' verdict, the gap between the dial and its rule: headline, tone, tag and sentence. |
| 1140 | 1 | `public static String factor(double f)` | A reform factor's chip, and the formatters the cells and the previews are written with. |
| 1141 | 1 | `public static String trust(double credibility)` |  |
| 1142 | 1 | `public static String share1(double share)` |  |
| 1143 | 1 | `public static String points(double spread)` |  |
| 1144 | 1 | `public static String moved(double thousands)` |  |
| 1145 | 1 | `public static String unitPrice(double thousands)` |  |
| 1146 | 1 | `public static String fxRate(double rate)` |  |
| 1147 | 1 | `public static String expectWords(ham.citybuildersim.DebtManager l, double credibility)` |  |

### the nodes (lines 1149-1223)

| line | len | member | says |
|---:|---:|---|---|
| 1151 | 5 | `private Slider slider(String card, String under)` |  |
| 1158 | 12 | `private Node part(String card, String under)` | A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. |
| 1171 | 5 | `private List<Label> chipsOf(String card, String under)` |  |
| 1178 | 3 | `private static boolean isChip(Label l)` | A step chip: a pressable label inside a flow of them. |
| 1183 | 1 | `private static boolean lit(Label l)` | The chip in force: the one underlined in the accent (Pieces.stepChip()). |
| 1185 | 17 | `private void act(Runnable r) throws Exception` |  |
| 1204 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 1212 | 7 | `private static boolean clipped(Node n)` | Whether something under the page's scroller clips a node (a chart's window). |
| 1220 | 1 | `private static String flat(String s)` |  |
| 1222 | 1 | `private static String name(Node n)` |  |

