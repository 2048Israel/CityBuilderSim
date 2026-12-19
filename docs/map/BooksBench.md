# BooksBench.java - 868 lines · 100 methods · 8 constants · interface

`ham/citybuildersim/ui/BooksBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The real window with a page in its panel, measured for BooksPanelCheck (UX10): what of the page lies past the panel, what
> words are cut short, and what words lie over others.
> 
> <p>WHY. UX1's audit of the Sectors and Government tabs found the same faults on page after page: a figure past its
> card's edge, the leverage gauge's two labels printed one over the other, a pill over the column beside it, a name cut to
> "Petrochemi…". A picture shows one page in one city, and these pages have many: each industry's Operations page is
> drawn by a hand of its own. This measures every one of them, so the panel's width is held by a harness, not by whoever
> looks at the pictures.
> 
> <p>The window is SteadyBench's: the game's own, at 1920x1080, transparent and off the screen.

**Uses:** [SectorScreen](SectorScreen.md) (49), [FollowBench](FollowBench.md) (36), [GovernmentScreen](GovernmentScreen.md) (30), [PagePictures](PagePictures.md) (7), [Palette](Palette.md) (7), [Pieces](Pieces.md) (5), [StatementView](StatementView.md) (5), [FrameBench](FrameBench.md) (4), [SectorBooks](SectorBooks.md) (4), [SectorView](SectorView.md) (3), [Money](Money.md) (3), [Sector](Sector.md) (3), [SectorStatements](SectorStatements.md) (3), [Sankey](Sankey.md) (3), [Currency](Currency.md) (2), [Game](Game.md) (2), [UserInterface](UserInterface.md) (2), [FreightView](FreightView.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [BuildCard](BuildCard.md) (2), [PolicyScreen](PolicyScreen.md) (2), [CityNeeds](CityNeeds.md) (2), [SectorPanel](SectorPanel.md) (2), [NationalAccounts](NationalAccounts.md) (1), [Construction](Construction.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [Retail](Retail.md) (1), [SectorState](SectorState.md) (1), [SectorsView](SectorsView.md) (1), [EconomyPage](EconomyPage.md) (1)... and 4 more

**Used by (4):** [BooksPanelCheck](BooksPanelCheck.md), [KeptCheck](KeptCheck.md), [ReformDials](ReformDials.md), [SankeyCheck](SankeyCheck.md)

## Sections

| line | section |
|---:|---|
| 258 | · what is on the page |
| 390 | · what the screens draw from, for a check to add up |
| 653 | · The books (UX21, S5b): the Statement view's rows, the Picture's Sankey and its doors |
| 792 | · the walk |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 136 | `BooksBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 139 | `BooksBench.EDGE` | `1` | A node past an edge by less than this is on it (px): a layout's rounding. |
| 393 | `BooksBench.BAD` | `Palette.BAD, GOOD = Palette.GOOD` | A colour the pages write a verdict in, as it stands in a style. |
| 396 | `BooksBench.READING` | `Palette.SIZE_BODY` | The smallest size words a player reads are drawn in. |
| 399 | `BooksBench.NOTHING` | `Money.NOTHING` | The least an amount with a line of its own is. |
| 408 | `BooksBench.CONSTRUCTION_HEAVY` | `EconomyPage.CONSTRUCTION_HEAVY` | The share of a month's output that is construction put up, from which The economy says the town is mostly building. |
| 608 | `BooksBench.SPENT` | `Palette.TEXT_SPENT` | The tone of a figure that is nothing (a side of the chain that is $0), as the screens write it. |
| 689 | `BooksBench.PICTURE` | `StatementView.PICTURE, SUMMARY = StatementView.SUMMARY` | The switch's first word on The books (UX22's) and on Investors. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 141 | `private final Game g` |  |
| 142 | `private UserInterface ui` |  |
| 143 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 836 | **type** `public final class BooksBench` | The real window with a page in its panel, measured for BooksPanelCheck (UX10): what of the page lies past the panel, what words are cut short, and what words lie over others. |
| 36 | 32 | `public static void governmentReadings(java.util.function.BiConsumer<String, Boolean> check)` | A zero securities book need not mean zero debt. |
| 70 | 64 | `public static void sectorReadings(java.util.function.BiConsumer<String, Boolean> check)` | Cases the stocked town need not reach, including a closed lender and a grocery sale with every shopper priced out. |
| 146 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 151 | 20 | `public BooksBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 173 | 3 | `public void sectors() throws Exception` | The Sectors list, opened as its rail button opens it. |
| 178 | 3 | `public void economy() throws Exception` | Sectors' first chip, The economy, as the chip opens it (UX20: it was Government's Output page). |
| 183 | 3 | `public void finances(String area, String page) throws Exception` | A Finances page, as its chip opens it (UX20: it has the debt-against-output door to The economy). |
| 188 | 7 | `public void sector(String key, String page, boolean statement) throws Exception` | One business's page, as a click on its row and a chip would open it, in a view. |
| 197 | 3 | `public void sectorsOrder(ham.citybuildersim.SectorsView.Order order) throws Exception` | The Sectors list sorted so: what a click on one of its three sort chips does. |
| 202 | 8 | `public void division(String label) throws Exception` | Freight's Operations page on one of its divisions, by the words on its chip. |
| 212 | 3 | `public void government(String page) throws Exception` | A Government page, as its chip opens it. |
| 217 | 1 | `public void wide() throws Exception` | The page on show opened wide: the path line's Wide. |
| 220 | 1 | `public void panel() throws Exception` | ...and back beside the map, as Esc folds it. |
| 223 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 226 | 1 | `public void redraw() throws Exception` | The page on show drawn again, after a check changed the city under it. |
| 229 | 1 | `public boolean inPanel() throws Exception` | Whether the page on show is drawn in the panel. |
| 232 | 5 | `public String showing() throws Exception` | The screen on show, and the page of it: "showGovernmentMenu\|Revenue", "showSectorMenu\|The economy" (a business's: its page's name). |
| 238 | 4 | `private void act(Runnable r) throws Exception` |  |
| 244 | 13 | `private void settle() throws Exception` | Two pulses and their layout. |

### what is on the page (lines 258-389)

| line | len | member | says |
|---:|---:|---|---|
| 261 | 7 | `public List<String> words() throws Exception` | Every line of words on the page, in the order drawn. |
| 270 | 6 | `public String at(String id) throws Exception` | The words of the node with an id on the page ("label \| figure \| note"), or null when the page has none. |
| 278 | 7 | `public List<String> all(String prefix) throws Exception` | The words of every node whose id starts so, each after its id, in the order drawn. |
| 287 | 10 | `public String styleOf(String id, String words) throws Exception` | The style of the first words reading so under the node with an id, or null: what colour they are in. |
| 299 | 7 | `public void click(String id) throws Exception` | A click on the node with an id, or (its hand being on a node in it) the first node in it that takes one. |
| 308 | 19 | `public int openFolds(int most) throws Exception` | Every fold on the page opened (a line that starts with or holds a right-pointing mark, and takes a click), at most `most` of them, deepest last: how many were. |
| 329 | 10 | `public void tile(String label) throws Exception` | The top strip's tile under a label ("GDP") clicked: the node over its words that takes the click. |
| 341 | 48 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: every node past the page's edge or its card's, every text cut short, every two texts one over the other. |

### what the screens draw from, for a check to add up (lines 390-652)

| line | len | member | says |
|---:|---:|---|---|
| 402 | 1 | `public static boolean nothing(double v)` | An amount too small for a line of its own. |
| 405 | 1 | `public static List<String> govPages()` | Government's tab's pages, in the strip's order (UX20: Output left for Sectors' The economy). |
| 411 | 1 | `public static String money(double v)` | Money as the Government page writes it, and with its sign. |
| 412 | 1 | `public static String signed(double v)` |  |
| 415 | 1 | `public static String sectorMoney(double v)` | ...and as the Sectors page writes it. |
| 418 | 3 | `public String addsWords(ham.citybuildersim.BuildingsTemplate t, ham.citybuildersim.BuildCard.Investors inv) throws Exception` | A building's second line on Investors: what it adds and what its investors reckon, as the page says it. |
| 423 | 3 | `public String gateWords(ham.citybuildersim.BuildCard.Gate gate) throws Exception` | The words of a building's first failed gate, as Build says them and Investors' row repeats them. |
| 428 | 1 | `public static String shareWords(double v, String kind)` | A share's figure in words by its kind ("$", "x", "%", "n", "M"), as the investor report and the page's four figures say it. |
| 431 | 1 | `public static String unitPrice(double thousands)` | A share's price as the ladder and the report write it. |
| 434 | 1 | `public static String pct0(double share)` | A dial's share as Policy writes it, a whole percent (SCW1, TXR1: Revenue's capital gains inclusion). |
| 437 | 1 | `public static String times(double scale)` | A multiple as Policy writes it, "x1.00" (SCW1, TXR1: Revenue's port dues). |
| 440 | 17 | `public boolean wideRevenueRateFits(String line, String words) throws Exception` | Whether the words are drawn in a Wide Revenue row with enough laid-out room. |
| 459 | 1 | `public static String returnsWords(double expectedReturn, double yield, double boughtBack)` | The words under the ladder: what the share returns, yields and had bought back. |
| 462 | 8 | `public List<String> ladderMarks() throws Exception` | The ladder's marks as the screen drew them (name and price, NaN where the book has none), in the order it draws them; empty with none on the page. |
| 476 | 27 | `public static List<String> ladderRedrawnAgainstNew(String...off) throws Exception` | A share's ladder drawn with all five marks on the book and then redrawn with the marks named gone off it (NaN), against a ladder drawn new with those marks (HF1): each part that differs, by its place, its shown or hid... |
| 504 | 5 | `private static void laidOut(Region ladder)` |  |
| 510 | 4 | `private static String partOf(Node n)` |  |
| 516 | 9 | `public java.util.Map<String, Double> lines(String page)` | Revenue's lines or Spending's as the page lists them, whole: a name and what it came to. |
| 527 | 6 | `public double[] steps()` | What the walk's steps come to: from EARNED to the balance, and from the balance to BANKED. |
| 535 | 5 | `public double[] year()` | A year's output as the pages compare with it, and the last twelve months' revenue over it (0 to 1), or the month's at a year's rate before there are twelve. |
| 542 | 6 | `public static boolean balanceGreen(double month, double year, int level)` | Whether the balance is written in green: a month's, the last twelve months' (not a number where there are not twelve), and NEEDS YOU's level for the budget. |
| 550 | 5 | `public double owned(ham.citybuildersim.Sector s)` | What a business owns as its balance sheet lists it, summed. |
| 557 | 6 | `public double[] twelve()` | The last twelve months' revenue and balance, as History has them: what Spending's year is made of, before the gains the balance carries. |
| 565 | 15 | `public boolean press(String part) throws Exception` | The first words on the page that have these in them pressed, at the node under them that takes a press; false with none. |
| 582 | 5 | `public List<String> marketOrder()` | The order Build lays its market out in, which the list keeps its businesses in. |
| 589 | 8 | `public List<String> idsIn(String id, String prefix) throws Exception` | The ids (starting so) of the nodes shown under the one with an id, in the order drawn: the icons in a fold, say. |
| 600 | 1 | `public String sectorsTab() throws Exception` | The tab of Sectors on show, as the chips leave it: "The economy" (UX20), "The list" or "The chain". |
| 603 | 1 | `public static List<String> sectorTabs()` | Sectors' three tabs and the list's three sorts, as their chips say them. |
| 605 | 1 | `public static List<String> sectorSorts()` |  |
| 611 | 8 | `public int barsIn(String id) throws Exception` | How many bars of segments (Pieces.segmentBar) stand under the node with an id: a side of the chain with something has one, and one with nothing has none. |
| 621 | 1 | `public static List<String> chainViews()` | The chain's views as their chips say them: the switch is drawn only with two or more of them. |
| 624 | 10 | `public List<String> chainViewsPicked() throws Exception` | The chain's picked view chips, read from their visible underline rather than setting the view. |
| 636 | 7 | `public boolean chainPictureOnShow() throws Exception` | Whether a ChainPane is visible on the live page. |
| 645 | 1 | `public static List<String> sectorPageNames()` | A business's three pages as the strip says them: The month, The books, Investors (UX21). |
| 648 | 1 | `public static List<String> sectorStatements()` | The books' three statements in the order The books draws them, which today's page names "Income", "Balance sheet" and "Cash & debt" are doors to. |
| 651 | 1 | `public String booksAt() throws Exception` | The statement a door landed The books at (null when none did). |

### The books (UX21, S5b): the Statement view's rows, the Picture's Sankey and its doors (lines 653-791)

| line | len | member | says |
|---:|---:|---|---|
| 656 | 1 | `public static String figureOf(double thousands, ham.citybuildersim.Formats.Unit unit)` | A figure as a statement prints it, in its unit. |
| 659 | 3 | `public static boolean leftOff(ham.citybuildersim.SectorStatements.Row r, ham.citybuildersim.SectorStatements.Table t)` | Whether a statement leaves a row off, for printing as nothing in every column it has. |
| 664 | 1 | `public static String pctWords(double share)` | A share as a ratio chip writes it (the Picture's return on equity). |
| 667 | 14 | `public List<List<String>> rowsSaying(String label) throws Exception` | The words of every table row on the page that has this label, each as the parts drawn in it in order: its note number, its label, its figures. |
| 683 | 1 | `public String booksLanded() throws Exception` | What the scroll of The books last landed on (a door's, a link's or a chip's), or null. |
| 686 | 1 | `public boolean statementOn() throws Exception` | Whether the pages draw the Statement view. |
| 692 | 7 | `public String switchFirst() throws Exception` | The view switch's first segment as drawn, Picture or Summary (each one found, a comma between), "" when the page draws no switch. |
| 701 | 7 | `public ham.citybuildersim.Sankey sankey() throws Exception` | The Sankey the Picture draws, or null when it draws none. |
| 710 | 1 | `public void door(String door) throws Exception` | A band's door opened, as the Sankey's pane hands it to the screen. |
| 713 | 1 | `public static List<String> statementChips()` | The Statement view's chips, as their words say them. |
| 716 | 12 | `public boolean chip(String words) throws Exception` | A chip of the Statement view fired, by its words: the scroll goes to its statement. |
| 730 | 1 | `public static List<String> chipTargets()` | What each chip lands on, in the chips' order. |
| 733 | 1 | `public static String keptNote(ham.citybuildersim.SectorBooks.SectorMonth now, ham.citybuildersim.SectorBooks.SectorMonth then)` | The words of a business's frame figures as the screen says them: KEPT's note, MARGIN's figure and note, CASH's note, OWES' figure and note. |
| 734 | 1 | `public static String marginWords(double share)` |  |
| 735 | 1 | `public static String marginNote()` |  |
| 736 | 1 | `public static String cashNote(ham.citybuildersim.SectorBooks.SectorMonth now)` |  |
| 737 | 1 | `public static String owesFigure(ham.citybuildersim.SectorBooks.SectorMonth now)` |  |
| 738 | 1 | `public static String owesNote(boolean blocked, int blockedMonths, double rate)` |  |
| 741 | 1 | `public static String holdsWords(ham.citybuildersim.Sector s)` | The line under WHAT HOLDS THE PLANT's tiles for a business: which gate binds and what it costs the plant, or that none does. |
| 744 | 1 | `public static String buildingCount(long standing, long onSite)` | What ITS BUILDINGS' row says of how many stand and are on site. |
| 747 | 4 | `public String valueAddedWords(ham.citybuildersim.BuildingsTemplate t) throws Exception` | A building's value added a month as its row says it, or null where the row says none. |
| 753 | 3 | `public String sectorOpen() throws Exception` | The business whose books are open (its key), or null on the list. |
| 758 | 1 | `public String infrastructurePage() throws Exception` | The page Infrastructure is on: where the Freight row's door goes. |
| 761 | 9 | `public int emptyPills() throws Exception` | How many pills on the page hold a dash and nothing else. |
| 772 | 10 | `public List<String> doorsSaying(String word) throws Exception` | Every node on the page that takes a click and whose words say so, outside the row of pages at its top. |
| 784 | 7 | `public double sizeOf(String words) throws Exception` | The largest type the words reading so on the page are in, or 0 when none read so (a line may be one run of several). |

### the walk (lines 792-868)

| line | len | member | says |
|---:|---:|---|---|
| 795 | 5 | `private Node sheet()` | The page with its frame over it: the column the page's scroller stands in, under the sheet, so the head, the figures and the chips over it are read with it. |
| 801 | 5 | `private static Node find(Node n, String id)` |  |
| 808 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 815 | 5 | `private static List<Text> texts(Node n)` |  |
| 821 | 5 | `private static String said(Node n)` |  |
| 827 | 1 | `private static String flat(String s)` |  |
| 830 | 6 | `private static boolean drawn(Node n)` | Whether a node puts ink on the screen: words, a shape with a paint, a canvas, or a region with a ground or an edge. |
| 837 | 7 | `private static boolean ground(Region r)` |  |
| 846 | 7 | `private static Region cardOf(Node n, Node root)` | The nearest card a node stands in: a region with a ground or an edge of its own, big enough to be one. |
| 855 | 7 | `private static boolean clipped(Node n)` | Whether something over a node clips it (a chart's window). |
| 863 | 5 | `private static String name(Node n)` |  |

