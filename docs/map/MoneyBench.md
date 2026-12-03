# MoneyBench.java - 740 lines · 86 methods · 7 constants · interface

`ham/citybuildersim/ui/MoneyBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
> the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
> 
> <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
> dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.

**Uses:** [FollowBench](FollowBench.md) (25), [TradeScreen](TradeScreen.md) (21), [CentralDials](CentralDials.md) (15), [TradeRiver](TradeRiver.md) (9), [BankScreen](BankScreen.md) (8), [Sankey](Sankey.md) (8), [PartnersView](PartnersView.md) (7), [CentralBankScreen](CentralBankScreen.md) (6), [Alerts](Alerts.md) (6), [Money](Money.md) (5), [PolicyScreen](PolicyScreen.md) (5), [Palette](Palette.md) (4), [FrameBench](FrameBench.md) (4), [PagePictures](PagePictures.md) (3), [SankeyPane](SankeyPane.md) (3), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [PanelPieces](PanelPieces.md) (2), [Danger](Danger.md) (1), [HeadlineTile](HeadlineTile.md) (1), [Pieces](Pieces.md) (1), [Ladder](Ladder.md) (1), [ForeignAccounts](ForeignAccounts.md) (1), [NationsMap](NationsMap.md) (1), [PartnersPage](PartnersPage.md) (1)

**Used by (1):** [MoneyPagesCheck](MoneyPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 205 | · what is on the page |
| 361 | · a dial |
| 666 | · the nodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `MoneyBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 37 | `MoneyBench.EDGE` | `1` | A node may stand this far past the page's side (px): a layout's rounding. |
| 40 | `MoneyBench.RATE` | `CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT...` | The dials' cards, by the key a door names. |
| 44 | `MoneyBench.BAD` | `Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE` | The colours of danger, and of none. |
| 47 | `MoneyBench.DIALS` | `"central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen....` | The pages of the dials, of nothing held and of nothing earned. |
| 575 | `MoneyBench.RIVER_IN` | `List.of("Sold abroad", "Income from abroad, net", "Capital in", "The month's ...` | The bands the river can have, and what is wrong with it drawn in the panel with every one of them, all but the first two px tall. |
| 660 | `MoneyBench.EXCHANGE` | `TradeScreen.EXCHANGE_CARD, COVER = TradeScreen.COVER, LEAVE = TradeScreen.LEA...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `public final FrameBench frame` |  |
| 51 | `private final Game g` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 710 | **type** `public final class MoneyBench` | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide, what does not fit on it, and each dial's slider, steps and chips wor... |
| 53 | 4 | `public MoneyBench(Game g) throws Exception` |  |
| 59 | 10 | `public List<String> pages()` | Every page of the two tabs: the choice, the commercial bank's (its two with a Statement, both ways), the central bank's, Trade's, and the first partner's. |
| 71 | 12 | `public List<String> states()` | ...and what a page of Trade is with a choice made on it: the river, by business, every line of a table, the year, an ask, a sale, a nation nothing was traded with. |
| 85 | 31 | `public void open(String page) throws Exception` | A page opened by its screen's own door, in the form the window opens it in. |
| 118 | 4 | `public int partner()` | The nation the month's table ranks first (its number), or the first there is. |
| 124 | 8 | `public int stranger()` | The first nation nothing was ever sold to or bought from (its number), 0 with none. |
| 134 | 1 | `public void openNation(int nation) throws Exception` | A nation's page opened, as a row's link opens it. |
| 137 | 1 | `public void wide() throws Exception` | The page on show laid wide, and back in the panel. |
| 138 | 1 | `public void panel() throws Exception` |  |
| 139 | 1 | `public boolean inPanel() throws Exception` |  |
| 142 | 1 | `public void openDial(String key) throws Exception` | A door to a dial, as another page's is. |
| 145 | 1 | `public void openCentral(String page) throws Exception` | A door to one of the central bank's pages by a name, old or new. |
| 148 | 13 | `public void door(String which) throws Exception` | Any other door, pressed. |
| 163 | 7 | `public String bankAt() throws Exception` | Where the Bank tab stands: its side and page, "central/The dials". |
| 172 | 7 | `public String tradeAt() throws Exception` | Where the Trade tab stands: its page, "trade/The month", or the nation's, "trade/nation:12". |
| 181 | 3 | `public boolean tradeInView(String target) throws Exception` | Whether the top of a card of Trade a door names stands in the window of its page's scroller. |
| 186 | 3 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. |
| 190 | 5 | `private static boolean inView(Node card, ScrollPane sp)` |  |
| 197 | 7 | `public List<Node> nodesOf(String words) throws Exception` | The nodes that write these words on the page, in order. |

### what is on the page (lines 205-360)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 7 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 217 | 7 | `public List<String> tonesOf(String words) throws Exception` | The colours a page writes these words in, each time it says them. |
| 226 | 6 | `public String figureTone(String label) throws Exception` | The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. |
| 234 | 6 | `public String figure(String label) throws Exception` | ...and its words; "" with none. |
| 241 | 11 | `private Labeled figureOf(String label)` |  |
| 254 | 12 | `public String headTone(String label) throws Exception` | The colour of a tile of the header, by its label. |
| 268 | 5 | `private static String tone(Labeled l)` | What a label's style says its colour is: the palette's hex, or "" for the theme's. |
| 275 | 31 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words. |
| 308 | 13 | `private static void over(List<Text> texts, List<String> out)` | Which words lie over others. |
| 323 | 21 | `public List<String> faultsNarrowed() throws Exception` | The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). |
| 346 | 14 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |

### a dial (lines 361-665)

| line | len | member | says |
|---:|---:|---|---|
| 364 | 1 | **type** `public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean sh...` | One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. |
| 367 | 13 | `public Dial dial(String card, String under) throws Exception` | The dial on a card (and, of a card of many, the one under these words), or null with no slider there. |
| 382 | 7 | `public int sliders(String card) throws Exception` | How many sliders a card has. |
| 391 | 10 | `public void step(String card, String under, boolean up) throws Exception` | One step pressed, up or down. |
| 403 | 10 | `public String drag(String card, String under, double to) throws Exception` | The thumb dragged to a value and let go: what the reading says as it passes. |
| 415 | 7 | `public List<String> chips(String card, String under) throws Exception` | The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. |
| 424 | 11 | `public void chip(String card, String under, String words) throws Exception` | A chip pressed. |
| 437 | 1 | `public boolean press(String card, String starts) throws Exception` | A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. |
| 440 | 1 | `public boolean press(String starts) throws Exception` | The first of the page's own words that start so, pressed. |
| 442 | 15 | `private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception` |  |
| 459 | 9 | `public boolean pageChip(String words) throws Exception` | A chip of a strip (Pieces.chipStrip()) pressed, by its words; false with none. |
| 470 | 7 | `public List<String> wideLines() throws Exception` | The lines of the page that have an "Open wide" beside them. |
| 479 | 11 | `public boolean openWide(String line) throws Exception` | The "Open wide" beside a line pressed; false with no such line. |
| 491 | 5 | `private List<Label> wideButtons()` |  |
| 498 | 5 | `private static String lineOf(Label button)` | The first words of the row an "Open wide" is in. |
| 505 | 6 | `public void shutFolds() throws Exception` | Every fold of the Bank and of Trade shut. |
| 516 | 5 | `public boolean mapDoor(int nation) throws Exception` | The doors of the map's card of a nation, the row the card puts under its grid (MapView.nationDoors()), and its door to the nation's trade pressed there; false with no such door. |
| 523 | 15 | `public boolean pressLine(String label) throws Exception` | A statement's line pressed by its label: the row that opens (Statement.bookLine()), not a key or a legend that says the same words; false with none. |
| 540 | 7 | `public double ruleMark(String card) throws Exception` | Where a card's slider marks what the rule wants (its "rule" mark), as a value of the dial; NaN with no such mark. |
| 549 | 1 | `public boolean buying() throws Exception` | Whether the exchange is on buying. |
| 552 | 3 | `public void exchangeOn(boolean buy) throws Exception` | The exchange's own toggle pressed, to buy or to sell. |
| 557 | 9 | `public List<String[]> tradeFigures() throws Exception` | What Trade's five figures say in the panel, as the model has them. |
| 568 | 5 | `public static List<String[]> nationFigures(List<ham.citybuildersim.NationsMap.Row> rows)` | A nation's figures as the strip has them, {label, figure}, of the map card's rows; and a row to give it. |
| 579 | 6 | `public List<List<String>> riverBands() throws Exception` | The bands of the river as it stands: {the in side's, the out side's}, read off TradeRiver's Sankey (UX24). |
| 587 | 25 | `public List<String> riverFaults() throws Exception` | What is wrong with the river drawn in the panel with all eight of its bands, all but the first two a hair tall (UX24: on the drawer). |
| 614 | 7 | `public List<String> cardWords(String card) throws Exception` | Every word of a card. |
| 623 | 3 | `public Double staged(String key) throws Exception` | What is staged on Policy under a key, or null with nothing. |
| 628 | 6 | `public void stage(String key, double v) throws Exception` | A value staged on Policy under a key, as its page would. |
| 636 | 6 | `public void dropStaged() throws Exception` | Everything staged dropped. |
| 644 | 1 | `public static String pct2(double v)` | The formatters and the steps the screens write with. |
| 645 | 1 | `public static String share(double v)` |  |
| 646 | 1 | `public static String months(double v)` |  |
| 647 | 1 | `public static double rateStep()` |  |
| 648 | 1 | `public static double targetStep()` |  |
| 649 | 1 | `public static double holdingsStep()` |  |
| 650 | 1 | `public static double advancesStep()` |  |
| 651 | 1 | `public static String regimeKey()` |  |
| 652 | 1 | `public static String anchorKey()` |  |
| 653 | 1 | `public static String rate(double v)` |  |
| 654 | 1 | `public static String money(double thousands)` |  |
| 655 | 1 | `public static String full(double thousands)` |  |
| 656 | 1 | `public static double quiet()` |  |
| 657 | 1 | `public static double over()` |  |
| 658 | 1 | `public static double falling()` |  |
| 659 | 1 | `public static String hand(boolean rules)` |  |
| 663 | 1 | `public static String you()` |  |
| 664 | 1 | `public static String rule()` |  |

### the nodes (lines 666-740)

| line | len | member | says |
|---:|---:|---|---|
| 668 | 5 | `private Slider slider(String card, String under)` |  |
| 675 | 12 | `private Node part(String card, String under)` | A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. |
| 688 | 5 | `private List<Label> chipsOf(String card, String under)` |  |
| 695 | 3 | `private static boolean isChip(Label l)` | A step chip: a pressable label inside a flow of them. |
| 700 | 1 | `private static boolean lit(Label l)` | The chip in force: the one underlined in the accent (Pieces.stepChip()). |
| 702 | 17 | `private void act(Runnable r) throws Exception` |  |
| 721 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 729 | 7 | `private static boolean clipped(Node n)` | Whether something under the page's scroller clips a node (a chart's window). |
| 737 | 1 | `private static String flat(String s)` |  |
| 739 | 1 | `private static String name(Node n)` |  |

