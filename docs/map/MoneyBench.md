# MoneyBench.java - 958 lines · 115 methods · 11 constants · interface

`ham/citybuildersim/ui/MoneyBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
> the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
> 
> <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
> dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.

**Uses:** [FollowBench](FollowBench.md) (37), [BankScreen](BankScreen.md) (23), [TradeScreen](TradeScreen.md) (21), [CentralDials](CentralDials.md) (15), [TradeRiver](TradeRiver.md) (9), [Sankey](Sankey.md) (8), [PartnersView](PartnersView.md) (7), [CentralBankScreen](CentralBankScreen.md) (6), [Alerts](Alerts.md) (6), [Money](Money.md) (5), [PolicyScreen](PolicyScreen.md) (5), [Palette](Palette.md) (4), [FrameBench](FrameBench.md) (4), [PagePictures](PagePictures.md) (4), [Pieces](Pieces.md) (3), [CorporateBond](CorporateBond.md) (3), [FinancesBench](FinancesBench.md) (3), [SankeyPane](SankeyPane.md) (3), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [FinanceSheets](FinanceSheets.md) (2), [Bank](Bank.md) (2), [MapBuildings](MapBuildings.md) (2), [PanelPieces](PanelPieces.md) (2), [Danger](Danger.md) (1), [HeadlineTile](HeadlineTile.md) (1), [FinancesScreen](FinancesScreen.md) (1), [BondMarket](BondMarket.md) (1), [Ladder](Ladder.md) (1), [ForeignAccounts](ForeignAccounts.md) (1)... and 2 more

**Used by (1):** [MoneyPagesCheck](MoneyPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 206 | · what is on the page |
| 362 | · a dial |
| 470 | · the Bank's switch and the bond market (UX22) |
| 536 | · the commercial bank's Overview and Lending (UX22) |
| 884 | · the nodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `MoneyBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 37 | `MoneyBench.EDGE` | `1` | A node may stand this far past the page's side (px): a layout's rounding. |
| 40 | `MoneyBench.RATE` | `CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT...` | The dials' cards, by the key a door names. |
| 44 | `MoneyBench.BAD` | `Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE` | The colours of danger, and of none. |
| 47 | `MoneyBench.DIALS` | `"central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen....` | The pages of the dials, of nothing held and of nothing earned. |
| 473 | `MoneyBench.PLACES` | `List.of(BankScreen.PLACES)` | The switch's three places, in its order, and the dock the bond market shows a bond's book under. |
| 474 | `MoneyBench.COMMERCIAL` | `BankScreen.COMMERCIAL, CENTRAL = BankScreen.CENTRAL, BONDS = BankScreen.BONDS...` |  |
| 546 | `MoneyBench.BORROWERS_LISTED` | `BankScreen.BORROWERS_LISTED` | The most borrowers the panel lists one by one, and how a leverage reads in a row. |
| 547 | `MoneyBench.OVERVIEW_DOCK` | `BankScreen.OVERVIEW_DOCK, LENDING_DOCK = BankScreen.LENDING_DOCK, CREDIT_TITL...` |  |
| 793 | `MoneyBench.RIVER_IN` | `List.of("Sold abroad", "Income from abroad, net", "Capital in", "The month's ...` | The bands the river can have, and what is wrong with it drawn in the panel with every one of them, all but the first two px tall. |
| 878 | `MoneyBench.EXCHANGE` | `TradeScreen.EXCHANGE_CARD, COVER = TradeScreen.COVER, LEAVE = TradeScreen.LEA...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `public final FrameBench frame` |  |
| 51 | `private final Game g` |  |
| 678 | `private FinancesBench desk` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 928 | **type** `public final class MoneyBench` | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide, what does not fit on it, and each dial's slider, steps and chips wor... |
| 53 | 4 | `public MoneyBench(Game g) throws Exception` |  |
| 59 | 10 | `public List<String> pages()` | Every page of the two tabs: the Bank's bond market, the commercial bank's (its two with a Statement, both ways), the central bank's, Trade's, and the first partner's. |
| 71 | 12 | `public List<String> states()` | ...and what a page of Trade is with a choice made on it: the river, by business, every line of a table, the year, an ask, a sale, a nation nothing was traded with. |
| 85 | 32 | `public void open(String page) throws Exception` | A page opened by its screen's own door, in the form the window opens it in. |
| 119 | 4 | `public int partner()` | The nation the month's table ranks first (its number), or the first there is. |
| 125 | 8 | `public int stranger()` | The first nation nothing was ever sold to or bought from (its number), 0 with none. |
| 135 | 1 | `public void openNation(int nation) throws Exception` | A nation's page opened, as a row's link opens it. |
| 138 | 1 | `public void wide() throws Exception` | The page on show laid wide, and back in the panel. |
| 139 | 1 | `public void panel() throws Exception` |  |
| 140 | 1 | `public boolean inPanel() throws Exception` |  |
| 143 | 1 | `public void openDial(String key) throws Exception` | A door to a dial, as another page's is. |
| 146 | 1 | `public void openCentral(String page) throws Exception` | A door to one of the central bank's pages by a name, old or new. |
| 149 | 13 | `public void door(String which) throws Exception` | Any other door, pressed. |
| 164 | 7 | `public String bankAt() throws Exception` | Where the Bank tab stands: its side and page, "central/The dials". |
| 173 | 7 | `public String tradeAt() throws Exception` | Where the Trade tab stands: its page, "trade/The month", or the nation's, "trade/nation:12". |
| 182 | 3 | `public boolean tradeInView(String target) throws Exception` | Whether the top of a card of Trade a door names stands in the window of its page's scroller. |
| 187 | 3 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. |
| 191 | 5 | `private static boolean inView(Node card, ScrollPane sp)` |  |
| 198 | 7 | `public List<Node> nodesOf(String words) throws Exception` | The nodes that write these words on the page, in order. |

### what is on the page (lines 206-361)

| line | len | member | says |
|---:|---:|---|---|
| 209 | 7 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 218 | 7 | `public List<String> tonesOf(String words) throws Exception` | The colours a page writes these words in, each time it says them. |
| 227 | 6 | `public String figureTone(String label) throws Exception` | The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. |
| 235 | 6 | `public String figure(String label) throws Exception` | ...and its words; "" with none. |
| 242 | 11 | `private Labeled figureOf(String label)` |  |
| 255 | 12 | `public String headTone(String label) throws Exception` | The colour of a tile of the header, by its label. |
| 269 | 5 | `private static String tone(Labeled l)` | What a label's style says its colour is: the palette's hex, or "" for the theme's. |
| 276 | 31 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words. |
| 309 | 13 | `private static void over(List<Text> texts, List<String> out)` | Which words lie over others. |
| 324 | 21 | `public List<String> faultsNarrowed() throws Exception` | The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). |
| 347 | 14 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |

### a dial (lines 362-469)

| line | len | member | says |
|---:|---:|---|---|
| 365 | 1 | **type** `public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean sh...` | One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. |
| 368 | 13 | `public Dial dial(String card, String under) throws Exception` | The dial on a card (and, of a card of many, the one under these words), or null with no slider there. |
| 383 | 7 | `public int sliders(String card) throws Exception` | How many sliders a card has. |
| 392 | 10 | `public void step(String card, String under, boolean up) throws Exception` | One step pressed, up or down. |
| 404 | 10 | `public String drag(String card, String under, double to) throws Exception` | The thumb dragged to a value and let go: what the reading says as it passes. |
| 416 | 7 | `public List<String> chips(String card, String under) throws Exception` | The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. |
| 425 | 11 | `public void chip(String card, String under, String words) throws Exception` | A chip pressed. |
| 438 | 1 | `public boolean press(String card, String starts) throws Exception` | A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. |
| 441 | 1 | `public boolean press(String starts) throws Exception` | The first of the page's own words that start so, pressed. |
| 443 | 15 | `private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception` |  |
| 460 | 9 | `public boolean pageChip(String words) throws Exception` | A chip of a strip (Pieces.chipStrip()) pressed, by its words; false with none. |

### the Bank's switch and the bond market (UX22) (lines 470-535)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 1 | `public String tabOpensOn() throws Exception` | What the tab is on when it is first opened, the rail's way: the screen's own start. |
| 480 | 9 | `public boolean pickPlace(String name) throws Exception` | A place of the Bank's switch pressed by its name; false with none. |
| 491 | 1 | `public void pickBond(int id) throws Exception` | A bond picked from the bond market, as a click on its row would (the page redraws). |
| 494 | 1 | `public void closeBook() throws Exception` | The bond picked put back, as the book's close mark does: none picked, nothing asked for. |
| 497 | 1 | `public String asked() throws Exception` | What the bond market's box was asked for, as the page holds it. |
| 500 | 1 | `public void hub() throws Exception` | The Finances hub opened. |
| 503 | 1 | `public String docked() throws Exception` | The page whose cards are docked beside the panel, or null with none on show. |
| 506 | 7 | `public List<String> dockedWords() throws Exception` | Every word of the docked cards. |
| 515 | 5 | `public List<String> issuers()` | The businesses with a bond out, largest first as the market lists them, and every bond by the name its row has. |
| 521 | 5 | `public List<String> bondNames()` |  |
| 528 | 5 | `public int largestBond()` | The bond that is owed most, by its number, and its name as its book's title says it. |
| 534 | 1 | `public String bondTitle(int id)` |  |

### the commercial bank's Overview and Lending (UX22) (lines 536-883)

| line | len | member | says |
|---:|---:|---|---|
| 539 | 1 | `public static String stanceWord(ham.citybuildersim.Bank bank)` | The verdict's chip and the gauge's figure, as the page says them. |
| 540 | 1 | `public static String capital(ham.citybuildersim.Bank bank)` |  |
| 543 | 1 | `public static String pts(double spread)` | A spread over prime as a borrower's row says it: "+2.06 pts". |
| 550 | 7 | `public List<String> borrowerRows() throws Exception` | The sectors' names, in the order Lending's rows are drawn in: a row is a box with a click, its second child the name over what it says. |
| 559 | 5 | `private static String rowKey(Node n)` | The key of the borrower a node is the row of, or null for any other node. |
| 565 | 5 | `private Node rowOf(String key)` |  |
| 572 | 8 | `public List<String> borrowerRow(String key) throws Exception` | Every word of one borrower's row, in order; empty with none. |
| 582 | 1 | `public void unpick() throws Exception` | The borrower picked on Lending forgotten: the worst is the one docked again. |
| 585 | 12 | `public boolean pressBorrower(String key) throws Exception` | A borrower's row pressed; false with none. |
| 602 | 15 | `public double[] leverageBar(String key) throws Exception` | A borrower's leverage bar as it is laid: where its two lines stand and where its fill ends, each as a share of the bar's track ({the watch line, the default point, the fill}); null with no bar there. |
| 619 | 16 | `public boolean pressDoor(String page) throws Exception` | A door of the Overview's six pressed, by its page's name: the card whose second row says it, and has the click; false with none. |
| 637 | 1 | `public ham.citybuildersim.MapBuildings.Lit pageSet() throws Exception` | What the page on show asks the map to light (MapCards.pageSet()), or null with nothing. |
| 640 | 1 | `public ham.citybuildersim.MapBuildings.Lit lit() throws Exception` | What the map has lit now (MapCards.lit()), or null with nothing. |
| 643 | 9 | `public List<String> legendWords() throws Exception` | Every word of the map's legend, in order; empty while it is not shown. |
| 654 | 12 | `public List<String> pageWords() throws Exception` | Every word of the page under the Bank's switch, in order: its figures, its chips and its cards, without the head and the switch's own three names. |
| 668 | 9 | `public String dialWhere(String key) throws Exception` | Where a dial's card stands against its page's window, for a failing check to say: the card's top, the window's top and bottom (scene px) and how far it is scrolled. |
| 681 | 4 | `public FinancesBench desk() throws Exception` | The tables, boxes and figures of the page on show read as Finances' were: FinancesBench over this bench's own window (the bond market's, UX22). |
| 688 | 7 | `public List<String> wideLines() throws Exception` | The lines of the page that have an "Open wide" beside them. |
| 697 | 11 | `public boolean openWide(String line) throws Exception` | The "Open wide" beside a line pressed; false with no such line. |
| 709 | 5 | `private List<Label> wideButtons()` |  |
| 716 | 5 | `private static String lineOf(Label button)` | The first words of the row an "Open wide" is in. |
| 723 | 6 | `public void shutFolds() throws Exception` | Every fold of the Bank and of Trade shut. |
| 734 | 5 | `public boolean mapDoor(int nation) throws Exception` | The doors of the map's card of a nation, the row the card puts under its grid (MapView.nationDoors()), and its door to the nation's trade pressed there; false with no such door. |
| 741 | 15 | `public boolean pressLine(String label) throws Exception` | A statement's line pressed by its label: the row that opens (Statement.bookLine()), not a key or a legend that says the same words; false with none. |
| 758 | 7 | `public double ruleMark(String card) throws Exception` | Where a card's slider marks what the rule wants (its "rule" mark), as a value of the dial; NaN with no such mark. |
| 767 | 1 | `public boolean buying() throws Exception` | Whether the exchange is on buying. |
| 770 | 3 | `public void exchangeOn(boolean buy) throws Exception` | The exchange's own toggle pressed, to buy or to sell. |
| 775 | 9 | `public List<String[]> tradeFigures() throws Exception` | What Trade's five figures say in the panel, as the model has them. |
| 786 | 5 | `public static List<String[]> nationFigures(List<ham.citybuildersim.NationsMap.Row> rows)` | A nation's figures as the strip has them, {label, figure}, of the map card's rows; and a row to give it. |
| 797 | 6 | `public List<List<String>> riverBands() throws Exception` | The bands of the river as it stands: {the in side's, the out side's}, read off TradeRiver's Sankey (UX24). |
| 805 | 25 | `public List<String> riverFaults() throws Exception` | What is wrong with the river drawn in the panel with all eight of its bands, all but the first two a hair tall (UX24: on the drawer). |
| 832 | 7 | `public List<String> cardWords(String card) throws Exception` | Every word of a card. |
| 841 | 3 | `public Double staged(String key) throws Exception` | What is staged on Policy under a key, or null with nothing. |
| 846 | 6 | `public void stage(String key, double v) throws Exception` | A value staged on Policy under a key, as its page would. |
| 854 | 6 | `public void dropStaged() throws Exception` | Everything staged dropped. |
| 862 | 1 | `public static String pct2(double v)` | The formatters and the steps the screens write with. |
| 863 | 1 | `public static String share(double v)` |  |
| 864 | 1 | `public static String months(double v)` |  |
| 865 | 1 | `public static double rateStep()` |  |
| 866 | 1 | `public static double targetStep()` |  |
| 867 | 1 | `public static double holdingsStep()` |  |
| 868 | 1 | `public static double advancesStep()` |  |
| 869 | 1 | `public static String regimeKey()` |  |
| 870 | 1 | `public static String anchorKey()` |  |
| 871 | 1 | `public static String rate(double v)` |  |
| 872 | 1 | `public static String money(double thousands)` |  |
| 873 | 1 | `public static String full(double thousands)` |  |
| 874 | 1 | `public static double quiet()` |  |
| 875 | 1 | `public static double over()` |  |
| 876 | 1 | `public static double falling()` |  |
| 877 | 1 | `public static String hand(boolean rules)` |  |
| 881 | 1 | `public static String you()` |  |
| 882 | 1 | `public static String rule()` |  |

### the nodes (lines 884-958)

| line | len | member | says |
|---:|---:|---|---|
| 886 | 5 | `private Slider slider(String card, String under)` |  |
| 893 | 12 | `private Node part(String card, String under)` | A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. |
| 906 | 5 | `private List<Label> chipsOf(String card, String under)` |  |
| 913 | 3 | `private static boolean isChip(Label l)` | A step chip: a pressable label inside a flow of them. |
| 918 | 1 | `private static boolean lit(Label l)` | The chip in force: the one underlined in the accent (Pieces.stepChip()). |
| 920 | 17 | `private void act(Runnable r) throws Exception` |  |
| 939 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 947 | 7 | `private static boolean clipped(Node n)` | Whether something under the page's scroller clips a node (a chart's window). |
| 955 | 1 | `private static String flat(String s)` |  |
| 957 | 1 | `private static String name(Node n)` |  |

