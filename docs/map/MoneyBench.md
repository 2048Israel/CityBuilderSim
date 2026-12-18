# MoneyBench.java - 1,531 lines · 179 methods · 26 constants · interface

`ham/citybuildersim/ui/MoneyBench.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
> the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
> 
> <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
> dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.

**Uses:** [FollowBench](FollowBench.md) (69), [BankScreen](BankScreen.md) (41), [TradeScreen](TradeScreen.md) (36), [CentralDials](CentralDials.md) (22), [CentralBankScreen](CentralBankScreen.md) (19), [Money](Money.md) (12), [SectorStatements](SectorStatements.md) (11), [StatementView](StatementView.md) (10), [Sankey](Sankey.md) (10), [TradeRiver](TradeRiver.md) (9), [PartnersView](PartnersView.md) (7), [SankeyPane](SankeyPane.md) (7), [Alerts](Alerts.md) (6), [FrameBench](FrameBench.md) (5), [PagePictures](PagePictures.md) (5), [PolicyScreen](PolicyScreen.md) (5), [Palette](Palette.md) (4), [Pieces](Pieces.md) (3), [FinancesScreen](FinancesScreen.md) (3), [Bank](Bank.md) (3), [CentralBankStatements](CentralBankStatements.md) (3), [CorporateBond](CorporateBond.md) (3), [FinancesBench](FinancesBench.md) (3), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [Kept](Kept.md) (2), [KeptBench](KeptBench.md) (2), [Formats](Formats.md) (2), [FinanceSheets](FinanceSheets.md) (2), [DebtManager](DebtManager.md) (2)... and 15 more

**Used by (8):** [AlertsBench](AlertsBench.md), [ConstructionBench](ConstructionBench.md), [FinancesBench](FinancesBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsBench](RankingsBench.md)

## Sections

| line | section |
|---:|---|
| 230 | · what is on the page |
| 398 | · a dial |
| 520 | · the commercial bank's Its books, Picture \| Statement (UX22) |
| 731 | · the central bank's Its books, Picture \| Statement (UX22) |
| 791 | · the Bank's switch and the bond market (UX22) |
| 857 | · the commercial bank's Overview and Lending (UX22) |
| 1240 | · What we trade, by partner (UX22, mockup 19) |
| 1419 | · the central bank's Overview and its dials (UX22) |
| 1451 | · the nodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `MoneyBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 39 | `MoneyBench.EDGE` | `0` | Ink (a stroke, a fill, a canvas) may stand this far past the page's or the dock's side (px): none (REV-UX22 4; it was 1, a layout's rounding). |
| 46 | `MoneyBench.INSET` | `3` | Words stand at least this far inside the page's or the dock's side (px). |
| 49 | `MoneyBench.COLUMN_GAP` | `6` | Neighbouring columns' words stand at least this far apart (px), their ink measured (REV-UX22 4): touching, or half a pixel over, passed before. |
| 52 | `MoneyBench.LANDING` | `1` | A door's card may land this far above the view's top and still be in view (px): a layout's rounding of a scroll, not ink. |
| 55 | `MoneyBench.RATE` | `CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT...` | The dials' cards, by the key a door names. |
| 59 | `MoneyBench.BAD` | `Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE` | The colours of danger, and of none. |
| 62 | `MoneyBench.DIALS` | `"central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen....` | The pages of the dials, of nothing held, its books (the Picture; STATEMENT is the same page in the Statement view) and its history. |
| 532 | `MoneyBench.BOOKS` | `BankScreen.BOOKS, PROFIT_PART = BankScreen.PROFIT_PART, SHEET_PART = BankScre...` | Its books' three parts as the jump chips land on them, and the page's own name. |
| 535 | `MoneyBench.BOOKS_DOCK` | `BankScreen.BOOKS_DOCK` | The dock Its books' Picture docks its cards under. |
| 538 | `MoneyBench.PICTURE_JUMPS` | `List.of(BankScreen.PICTURE_JUMPS), STATEMENT_JUMPS = List.of(BankScreen.STATE...` | The words of the jump chips over the Picture and over the Statement, and the heads of the two statements' comparison column. |
| 539 | `MoneyBench.LAST_MONTH` | `BankScreen.LAST_MONTH, A_YEAR_AGO = BankScreen.A_YEAR_AGO` |  |
| 542 | `MoneyBench.NIL_INCOME` | `BankScreen.NIL_INCOME, NIL_SHEET = BankScreen.NIL_SHEET` | The keys of the two statements' "lines at nothing". |
| 545 | `MoneyBench.AT_NOTHING` | `StatementView.AT_NOTHING` | How faint a line at nothing is drawn when it is shown: the model's own constant for it, StatementView's. |
| 734 | `MoneyBench.CB_PROFIT_PART` | `CentralBankScreen.PROFIT_PART, CB_SHEET_PART = CentralBankScreen.SHEET_PART, ...` | Its books' three parts as the jump chips land on them, the words of the chips over the Picture and over the Statement, and the keys of the three "lines at nothing". |
| 735 | `MoneyBench.CB_PICTURE_JUMPS` | `List.of(CentralBankScreen.PICTURE_JUMPS), CB_STATEMENT_JUMPS = List.of(Centra...` |  |
| 736 | `MoneyBench.CB_NILS` | `List.of(CentralBankScreen.NIL_INCOME, CentralBankScreen.NIL_SHEET, CentralBan...` |  |
| 794 | `MoneyBench.PLACES` | `List.of(BankScreen.PLACES)` | The switch's three places, in its order, and the dock the bond market shows a bond's book under. |
| 795 | `MoneyBench.COMMERCIAL` | `BankScreen.COMMERCIAL, CENTRAL = BankScreen.CENTRAL, BONDS = BankScreen.BONDS...` |  |
| 873 | `MoneyBench.BORROWERS_LISTED` | `BankScreen.BORROWERS_LISTED` | The most borrowers the panel lists one by one, and how a leverage reads in a row. |
| 874 | `MoneyBench.OVERVIEW_DOCK` | `BankScreen.OVERVIEW_DOCK, LENDING_DOCK = BankScreen.LENDING_DOCK, CREDIT_TITL...` |  |
| 1190 | `MoneyBench.RATE_CARD` | `TradeScreen.RATE_CARD, FLOOR_DOCK = TradeScreen.FLOOR_DOCK, TRADE_DOCK = Trad...` | Trade's cards and docks, as the vault page and the Overview key them. |
| 1201 | `MoneyBench.RIVER_IN` | `List.of("Sold abroad", "Income from abroad, net", "Capital in", "The month's ...` | The bands the river can have, and what is wrong with it drawn in the panel with every one of them, all but the first two px tall. |
| 1406 | `MoneyBench.SOME_HOMES` | `BankScreen.SOME_HOMES` | Lending's least count of homes a line says (BankScreen.SOME_HOMES). |
| 1413 | `MoneyBench.EXCHANGE` | `TradeScreen.EXCHANGE_CARD, COVER = TradeScreen.COVER, LEAVE = TradeScreen.LEA...` |  |
| 1422 | `MoneyBench.INFLATION_CARD` | `CentralBankScreen.INFLATION_CARD, CENTRAL_DOCK = CentralBankScreen.OVERVIEW_D...` | The Overview's card of inflation and trust (a door lands on it), the dock the Overview and the dials dock under, and the dials' verdict, market's path and reform row. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `public final FrameBench frame` |  |
| 66 | `private final Game g` |  |
| 1005 | `private FinancesBench desk` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 1499 | **type** `public final class MoneyBench` | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide, what does not fit on it, and each dial's slider, steps and chips wor... |
| 68 | 4 | `public MoneyBench(Game g) throws Exception` |  |
| 74 | 10 | `public List<String> pages()` | Every page of the two tabs: the Bank's bond market, the commercial bank's (Its books both ways, Picture and Statement), the central bank's, Trade's, and the first partner's. |
| 86 | 14 | `public List<String> states()` | ...and what a page of Trade is with a choice made on it: the river, by business, every line of a table, the year, an ask, a sale, a nation nothing was traded with. |
| 102 | 39 | `public void open(String page) throws Exception` | A page opened by its screen's own door, in the form the window opens it in. |
| 143 | 4 | `public int partner()` | The nation the month's table ranks first (its number), or the first there is. |
| 149 | 8 | `public int stranger()` | The first nation nothing was ever sold to or bought from (its number), 0 with none. |
| 159 | 1 | `public void openNation(int nation) throws Exception` | A nation's page opened, as a row's link opens it. |
| 162 | 1 | `public void wide() throws Exception` | The page on show laid wide, and back in the panel. |
| 163 | 1 | `public void panel() throws Exception` |  |
| 164 | 1 | `public boolean inPanel() throws Exception` |  |
| 167 | 1 | `public void openDial(String key) throws Exception` | A door to a dial, as another page's is. |
| 170 | 1 | `public void openCentral(String page) throws Exception` | A door to one of the central bank's pages by a name, old or new. |
| 173 | 13 | `public void door(String which) throws Exception` | Any other door, pressed. |
| 188 | 7 | `public String bankAt() throws Exception` | Where the Bank tab stands: its side and page, "central/The dials". |
| 197 | 7 | `public String tradeAt() throws Exception` | Where the Trade tab stands: its page, "trade/The month", or the nation's, "trade/nation:12". |
| 206 | 3 | `public boolean tradeInView(String target) throws Exception` | Whether the top of a card of Trade a door names stands in the window of its page's scroller. |
| 211 | 3 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. |
| 215 | 5 | `private static boolean inView(Node card, ScrollPane sp)` |  |
| 222 | 7 | `public List<Node> nodesOf(String words) throws Exception` | The nodes that write these words on the page, in order. |

### what is on the page (lines 230-397)

| line | len | member | says |
|---:|---:|---|---|
| 233 | 7 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 242 | 7 | `public List<String> tonesOf(String words) throws Exception` | The colours a page writes these words in, each time it says them. |
| 251 | 6 | `public String figureTone(String label) throws Exception` | The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. |
| 259 | 6 | `public String figure(String label) throws Exception` | ...and its words; "" with none. |
| 266 | 11 | `private Labeled figureOf(String label)` |  |
| 279 | 12 | `public String headTone(String label) throws Exception` | The colour of a tile of the header, by its label. |
| 293 | 5 | `private static String tone(Labeled l)` | What a label's style says its colour is: the palette's hex, or "" for the theme's. |
| 300 | 34 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words; in the panel, the same of the cards docked beside it. |
| 336 | 7 | `private static String at(Node n, Bounds side)` | Where a node stands in the dock, for a fault's line: its sides and the dock's, and the classes and widths of the nodes it is in, nearest first. |
| 345 | 13 | `private static void over(List<Text> texts, List<String> out)` | Which words lie over others. |
| 360 | 21 | `public List<String> faultsNarrowed() throws Exception` | The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). |
| 383 | 14 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |

### a dial (lines 398-519)

| line | len | member | says |
|---:|---:|---|---|
| 401 | 1 | **type** `public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean sh...` | One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. |
| 404 | 13 | `public Dial dial(String card, String under) throws Exception` | The dial on a card (and, of a card of many, the one under these words), or null with no slider there. |
| 419 | 7 | `public int sliders(String card) throws Exception` | How many sliders a card has. |
| 428 | 10 | `public void step(String card, String under, boolean up) throws Exception` | One step pressed, up or down. |
| 440 | 10 | `public String drag(String card, String under, double to) throws Exception` | The thumb dragged to a value and let go: what the reading says as it passes. |
| 452 | 7 | `public List<String> chips(String card, String under) throws Exception` | The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. |
| 461 | 11 | `public void chip(String card, String under, String words) throws Exception` | A chip pressed. |
| 474 | 1 | `public boolean press(String card, String starts) throws Exception` | A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. |
| 477 | 1 | `public boolean press(String starts) throws Exception` | The first of the page's own words that start so, pressed. |
| 480 | 10 | `public boolean pressTradeDoor(String title) throws Exception` | Press the Trade overview card itself, even when the wide tab strip has the same label. |
| 491 | 17 | `private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception` |  |
| 510 | 9 | `public boolean pageChip(String words) throws Exception` | A chip of a strip (Pieces.chipStrip()) pressed, by its words; false with none. |

### the commercial bank's Its books, Picture | Statement (UX22) (lines 520-730)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 1 | `public static String pageOf(String name)` | The page an old name of the commercial bank's is on (Profit, Balance sheet and Capital & owners are Its books), and the part of it a door by that name lands on. |
| 524 | 1 | `public static String partOf(String name)` |  |
| 527 | 3 | `public static String landParts(ham.citybuildersim.MoneyReform mr, double openingUsd, double usLevel, double premium, double cro...` | The land office's world price in its parts, from them (LandScreen.partsWords()): MoneyReformCheck's, after the dollar drops zeros (REV-CUR1 delta 2, 6). |
| 548 | 7 | `public List<String> doors() throws Exception` | The names of the Overview's doors, in its order. |
| 558 | 1 | **type** `public record Landing(double scale, double offset, double expected, double height)` | Measure the drawn card and viewport independently of the scroll calculation. |
| 560 | 19 | `public Landing landing(boolean bank, String key) throws Exception` |  |
| 581 | 1 | `public boolean partInView(String part) throws Exception` | Whether the top of one of Its books' parts stands in the window of the page's scroller: where a jump chip or a door lands. |
| 584 | 1 | `public boolean statementView() throws Exception` | The view the switch is on: whether it is the Statement. |
| 587 | 1 | `public String partLit() throws Exception` | Which part the jump chips have lit. |
| 590 | 1 | `public void pickView(boolean statement) throws Exception` | The switch's segment pressed, as a click on it would (BankScreen.pickView). |
| 593 | 1 | `public boolean nilOpen(String key) throws Exception` | Whether a statement's "lines at nothing" is open (its key in the screen's open set). |
| 596 | 7 | `public List<String> rowIds() throws Exception` | The id of every statement row on the page, in the order drawn. |
| 605 | 11 | `public List<String> rowWords(String id) throws Exception` | The words of the first row on the page that has this id, in the order they are laid: its note, its label, then its figures; its opacity first, as "0.45" or "1". |
| 618 | 13 | `public boolean pressButton(String starts, int nth) throws Exception` | The nth button of the page whose words start so (a "lines at nothing" fold), pressed; false with none. |
| 633 | 7 | `public List<ham.citybuildersim.Sankey> sankeys(boolean docked) throws Exception` | Every Sankey the page draws, or the dock draws, as it was handed to its pane. |
| 642 | 8 | `public int sankeyParts(boolean docked) throws Exception` | What the first Sankey on the page, or in the dock, has painted: its bands, boxes and labels (the pane's own parts). |
| 652 | 6 | `public double[] gaugeLines(boolean leverage) throws Exception` | A capital ratio's gauge as the page measures it: {the ratio, its minimum, its target, the top of its band}, and the colour of its figure; the leverage ratio's or the risk-weighted. |
| 658 | 1 | `public String gaugeTone(boolean leverage) throws Exception` |  |
| 659 | 1 | `public String gaugeFigure(boolean leverage) throws Exception` |  |
| 662 | 7 | `public List<String> dockFaults() throws Exception` | What is wrong with the cards docked beside the panel: words cut short, words over words, and ink past the dock's side. |
| 674 | 26 | `private void dockInto(List<String> out)` | The faults of the docked cards, added to `out`: the dock's side is its scroller's, and a word scrolled out of the scroller's own window (the dock scrolls where the cards are taller than the room above the console) is ... |
| 702 | 1 | `public String gaugeKey(boolean leverage) throws Exception` | A gauge's key line as the page says it: the minimum, the target and the top of its band. |
| 705 | 6 | `public void openFold(String key) throws Exception` | A fold of the Bank opened by its key, as a click on it would, the page drawn again. |
| 716 | 14 | `public List<String> statementRows(boolean income, boolean all) throws Exception` | The id of every row of the bank's income statement (`income`) or of its statement of financial position that the statement keeps: StatementView.nil() reads each against the comparison column the statement always has. |

### the central bank's Its books, Picture | Statement (UX22) (lines 731-790)

| line | len | member | says |
|---:|---:|---|---|
| 739 | 1 | `public static String cbPageOf(String name)` | The page an old name of the central bank's (Income, Balance sheet, Money) is on, and the part of Its books a door by that name lands on (null for a name that is none of the three). |
| 740 | 1 | `public static String cbPartOf(String name)` |  |
| 743 | 1 | `public String centralPartLit() throws Exception` | Which part of the central bank's Its books the jump chips have lit. |
| 746 | 1 | `public boolean centralNilOpen(String key) throws Exception` | Whether one of the central bank's statements' "lines at nothing" is open (its key in the screen's open set). |
| 749 | 8 | `public ham.citybuildersim.SectorStatements.Table centralTable(int which) throws Exception` | One of the central bank's three statements - 0 its income, 1 its sheet, 2 its money - as its page passes it to the view. |
| 762 | 12 | `public List<String> centralRows(int which, boolean all) throws Exception` | The id of every row of one of the central bank's statements (0 income, 1 sheet, 2 money) that the statement keeps - StatementView.nil() reads each against the comparison column the statement always has - or, with `all... |
| 776 | 3 | `public static String figure(ham.citybuildersim.SectorStatements.Table t, double thousands)` | A figure as the statement writes it, in the one unit the table's largest needs: what a drawn row says. |
| 781 | 9 | `public boolean tapSankey(String key) throws Exception` | A node of the first Sankey on the page tapped, as a click on it would; false with no Sankey there. |

### the Bank's switch and the bond market (UX22) (lines 791-856)

| line | len | member | says |
|---:|---:|---|---|
| 798 | 1 | `public String tabOpensOn() throws Exception` | What the tab is on when it is first opened, the rail's way: the screen's own start. |
| 801 | 9 | `public boolean pickPlace(String name) throws Exception` | A place of the Bank's switch pressed by its name; false with none. |
| 812 | 1 | `public void pickBond(int id) throws Exception` | A bond picked from the bond market, as a click on its row would (the page redraws). |
| 815 | 1 | `public void closeBook() throws Exception` | The bond picked put back, as the book's close mark does: none picked, nothing asked for. |
| 818 | 1 | `public String asked() throws Exception` | What the bond market's box was asked for, as the page holds it. |
| 821 | 1 | `public void hub() throws Exception` | The Finances hub opened. |
| 824 | 1 | `public String docked() throws Exception` | The page whose cards are docked beside the panel, or null with none on show. |
| 827 | 7 | `public List<String> dockedWords() throws Exception` | Every word of the docked cards. |
| 836 | 5 | `public List<String> issuers()` | The businesses with a bond out, largest first as the market lists them, and every bond by the name its row has. |
| 842 | 5 | `public List<String> bondNames()` |  |
| 849 | 5 | `public int largestBond()` | The bond that is owed most, by its number, and its name as its book's title says it. |
| 855 | 1 | `public String bondTitle(int id)` |  |

### the commercial bank's Overview and Lending (UX22) (lines 857-1239)

| line | len | member | says |
|---:|---:|---|---|
| 860 | 1 | `public static String stanceWord(ham.citybuildersim.Bank bank)` | The verdict's chip and the gauge's figure, as the page says them. |
| 863 | 3 | `public String mixWords() throws Exception` | The Mix option in Policy, under the regime and anchor now in force. |
| 867 | 1 | `public static String capital(ham.citybuildersim.Bank bank)` |  |
| 870 | 1 | `public static String pts(double spread)` | A spread over prime as a borrower's row says it: "+2.06 pts". |
| 877 | 7 | `public List<String> borrowerRows() throws Exception` | The sectors' names, in the order Lending's rows are drawn in: a row is a box with a click, its second child the name over what it says. |
| 886 | 5 | `private static String rowKey(Node n)` | The key of the borrower a node is the row of, or null for any other node. |
| 892 | 5 | `private Node rowOf(String key)` |  |
| 899 | 8 | `public List<String> borrowerRow(String key) throws Exception` | Every word of one borrower's row, in order; empty with none. |
| 909 | 1 | `public void unpick() throws Exception` | The borrower picked on Lending forgotten: the worst is the one docked again. |
| 912 | 12 | `public boolean pressBorrower(String key) throws Exception` | A borrower's row pressed; false with none. |
| 929 | 15 | `public double[] leverageBar(String key) throws Exception` | A borrower's leverage bar as it is laid: where its two lines stand and where its fill ends, each as a share of the bar's track ({the watch line, the default point, the fill}); null with no bar there. |
| 946 | 16 | `public boolean pressDoor(String page) throws Exception` | A door of the Overview's six pressed, by its page's name: the card whose second row says it, and has the click; false with none. |
| 964 | 1 | `public ham.citybuildersim.MapBuildings.Lit pageSet() throws Exception` | What the page on show asks the map to light (MapCards.pageSet()), or null with nothing. |
| 967 | 1 | `public ham.citybuildersim.MapBuildings.Lit lit() throws Exception` | What the map has lit now (MapCards.lit()), or null with nothing. |
| 970 | 9 | `public List<String> legendWords() throws Exception` | Every word of the map's legend, in order; empty while it is not shown. |
| 981 | 12 | `public List<String> pageWords() throws Exception` | Every word of the page under the Bank's switch, in order: its figures, its chips and its cards, without the head and the switch's own three names. |
| 995 | 9 | `public String dialWhere(String key) throws Exception` | Where a dial's card stands against its page's window, for a failing check to say: the card's top, the window's top and bottom (scene px) and how far it is scrolled. |
| 1008 | 4 | `public FinancesBench desk() throws Exception` | The tables, boxes and figures of the page on show read as Finances' were: FinancesBench over this bench's own window (the bond market's, UX22). |
| 1015 | 7 | `public List<String> wideLines() throws Exception` | The lines of the page that have an "Open wide" beside them. |
| 1024 | 11 | `public boolean openWide(String line) throws Exception` | The "Open wide" beside a line pressed; false with no such line. |
| 1036 | 5 | `private List<Label> wideButtons()` |  |
| 1043 | 5 | `private static String lineOf(Label button)` | The first words of the row an "Open wide" is in. |
| 1050 | 6 | `public void shutFolds() throws Exception` | Every fold of the Bank and of Trade shut. |
| 1061 | 5 | `public boolean mapDoor(int nation) throws Exception` | The doors of the map's card of a nation, the row the card puts under its grid (MapView.nationDoors()), and its door to the nation's trade pressed there; false with no such door. |
| 1068 | 15 | `public boolean pressLine(String label) throws Exception` | A statement's line pressed by its label: the row that opens (Statement.bookLine()), not a key or a legend that says the same words; false with none. |
| 1085 | 7 | `public double ruleMark(String card) throws Exception` | Where a card's slider marks what the rule wants (its "rule" mark), as a value of the dial; NaN with no such mark. |
| 1094 | 1 | `public boolean buying() throws Exception` | Whether the exchange is on buying. |
| 1097 | 10 | `public String tradeThresholds() throws Exception` | The text actually installed on the shock card's (i), in the page on screen. |
| 1109 | 3 | `public void exchangeOn(boolean buy) throws Exception` | The exchange's own toggle pressed, to buy or to sell. |
| 1114 | 8 | `public List<String[]> tradeFigures() throws Exception` | What the Overview's four figures say in the panel, as the model has them (UX22; five over every page until then). |
| 1124 | 8 | `public List<String[]> vaultFigures() throws Exception` | ...and the vault page's four (UX22): what it holds, what it must pay for, the $, what can leave. |
| 1134 | 1 | `public boolean pressDocked(String starts) throws Exception` | A button or chip of the cards docked beside the panel pressed, by the start of its words; false with none. |
| 1137 | 6 | `public String[] verdictWords() throws Exception` | The verdict as the screen words it: its headline, its tag and its colour ("" for none). |
| 1145 | 10 | `public List<String[]> gauges() throws Exception` | The three gauges of Trade's verdict as the screen reads them, cover first: {reading, verdict word, colour} each (UX22). |
| 1157 | 1 | `public String tradeD(double thousands) throws Exception` | Local money as Trade writes it, plain and signed ("$76.0B", "+$76.0B"). |
| 1158 | 1 | `public String tradeSigned(double thousands) throws Exception` |  |
| 1164 | 11 | `public boolean pressFloor(String starts) throws Exception` | A button or chip of the floor under the vault pressed, by the start of its words: on the card docked beside the panel, or on the card of the wide page's column (the one that holds "Keep the floor"); false with none. |
| 1177 | 11 | `private Node floorCard()` | The card of the floor under the vault: the one docked beside the panel, or the wide page's own (the card that holds "Keep the floor"). |
| 1194 | 5 | `public static List<String[]> nationFigures(List<ham.citybuildersim.NationsMap.Row> rows)` | A nation's figures as the strip has them, {label, figure}, of the map card's rows; and a row to give it. |
| 1205 | 6 | `public List<List<String>> riverBands() throws Exception` | The bands of the river as it stands: {the in side's, the out side's}, read off TradeRiver's Sankey (UX24). |
| 1213 | 25 | `public List<String> riverFaults() throws Exception` | What is wrong with the river drawn in the panel with all eight of its bands, all but the first two a hair tall (UX24: on the drawer). |

### What we trade, by partner (UX22, mockup 19) (lines 1240-1418)

| line | len | member | says |
|---:|---:|---|---|
| 1243 | 1 | `public boolean tradeMonth() throws Exception` | What we trade's Sankey draws the month (the chip's Month) rather than the year. |
| 1246 | 15 | `private GridPane partnersTable(String first)` | The panel's Partners table: the grid whose first heading is `first` ("nation" on the table, "good" on a nation's page) and whose second is "exports"; null with none. |
| 1263 | 10 | `public double partnersFigureWidth(String first) throws Exception` | The widest figure of the panel's Partners table, px: what its figure columns must be at the least (the cells' own widths, as laid out). |
| 1278 | 3 | `public List<String> partnersColumnFaults(String first) throws Exception` | What is wrong with the columns of the panel's Partners table (the grid under the head `first`): a cell standing over the one beside it in its row, or a figure whose right edge is not its column's (a column narrower th... |
| 1286 | 18 | `public List<String> partnersColumnFaultsWith(String first, String words, double wider) throws Exception` | ...with the first figure of the table's first row written in `words` for the length of the call, and the table laid out again: what the fit is worth (a fault too if the words are not wider than `wider` px). |
| 1305 | 5 | `private void relayout()` |  |
| 1311 | 29 | `private List<String> columnFaults(String first)` |  |
| 1342 | 4 | `private static Bounds inkOf(Label l)` | Where a label's words are drawn, in the scene: its skin's Text, or the label itself before it has one. |
| 1348 | 13 | `public List<String> sankeyWraps() throws Exception` | The names on the page's Sankeys that wrap to a second line (SankeyPane's label box is two lines, a name over a figure: a wrapped name cuts the figure under it). |
| 1363 | 7 | `public List<String> cardWords(String card) throws Exception` | Every word of a card. |
| 1372 | 3 | `public Double staged(String key) throws Exception` | What is staged on Policy under a key, or null with nothing. |
| 1377 | 6 | `public void stage(String key, double v) throws Exception` | A value staged on Policy under a key, as its page would. |
| 1385 | 6 | `public void dropStaged() throws Exception` | Everything staged dropped. |
| 1393 | 1 | `public static String pct2(double v)` | The formatters and the steps the screens write with. |
| 1394 | 1 | `public static String share(double v)` |  |
| 1395 | 1 | `public static String months(double v)` |  |
| 1396 | 1 | `public static double rateStep()` |  |
| 1397 | 1 | `public static double targetStep()` |  |
| 1398 | 1 | `public static double holdingsStep()` |  |
| 1399 | 1 | `public static double advancesStep()` |  |
| 1400 | 1 | `public static String regimeKey()` |  |
| 1401 | 1 | `public static String anchorKey()` |  |
| 1402 | 1 | `public static String rate(double v)` |  |
| 1403 | 1 | `public static String money(double thousands)` |  |
| 1404 | 1 | `public static String full(double thousands)` |  |
| 1408 | 1 | `public static String homeCount(double n)` | A count of homes as Household money and Lending write it (PeopleScreen.homeCount). |
| 1409 | 1 | `public static double quiet()` |  |
| 1410 | 1 | `public static double over()` |  |
| 1411 | 1 | `public static double falling()` |  |
| 1412 | 1 | `public static String hand(boolean rules)` |  |
| 1416 | 1 | `public static String you()` |  |
| 1417 | 1 | `public static String rule()` |  |

### the central bank's Overview and its dials (UX22) (lines 1419-1450)

| line | len | member | says |
|---:|---:|---|---|
| 1426 | 6 | `public String[] verdict() throws Exception` | The Overview's verdict as the screen words it: its headline, its tone, its tag and its sentence. |
| 1434 | 6 | `public String[] dialsVerdict() throws Exception` | The dials' verdict, the gap between the dial and its rule: headline, tone, tag and sentence. |
| 1442 | 1 | `public static String factor(double f)` | A reform factor's chip, and the formatters the cells and the previews are written with. |
| 1443 | 1 | `public static String trust(double credibility)` |  |
| 1444 | 1 | `public static String share1(double share)` |  |
| 1445 | 1 | `public static String points(double spread)` |  |
| 1446 | 1 | `public static String moved(double thousands)` |  |
| 1447 | 1 | `public static String unitPrice(double thousands)` |  |
| 1448 | 1 | `public static String fxRate(double rate)` |  |
| 1449 | 1 | `public static String expectWords(ham.citybuildersim.DebtManager l, double credibility)` |  |

### the nodes (lines 1451-1531)

| line | len | member | says |
|---:|---:|---|---|
| 1453 | 5 | `private Slider slider(String card, String under)` |  |
| 1460 | 12 | `private Node part(String card, String under)` | A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. |
| 1473 | 5 | `private List<Label> chipsOf(String card, String under)` |  |
| 1480 | 3 | `private static boolean isChip(Label l)` | A step chip: a pressable label inside a flow of them. |
| 1485 | 1 | `private static boolean lit(Label l)` | The chip in force: the one underlined in the accent (Pieces.stepChip()). |
| 1487 | 17 | `private void act(Runnable r) throws Exception` |  |
| 1506 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 1514 | 4 | `static boolean pastSide(Node n, Bounds b, double left, double right)` | A node's ink, at `b` in the scene, past a side (left, right): words nearer it than INSET, other ink past it by more than EDGE. |
| 1520 | 7 | `private static boolean clipped(Node n)` | Whether something under the page's scroller clips a node (a chart's window). |
| 1528 | 1 | `private static String flat(String s)` |  |
| 1530 | 1 | `private static String name(Node n)` |  |

