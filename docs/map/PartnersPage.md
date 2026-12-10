# PartnersPage.java - 1,549 lines · 80 methods · 15 constants · interface

`ham/citybuildersim/ui/PartnersPage.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> Trade &gt; Partners (WN6; docs/studies/spec-nations.md 8, board 2) and a nation's page behind it: who the city trades with, nation by nation; for a
> chosen good, where the next unit goes and what it nets there; the good's band this month and what moves it; and, for one nation, its figures, our trade
> with it, its money, its land and the city beside it. Every figure is PartnersView's (the snapshot, the curve and the page are immutable and safe from the
> screen's thread); this only draws them, in TradeScreen's cards.
> <p>
> WHY. Jerus: "if canda only needs 10 tons of wood, more wood would have to be sold esle where say portugal, thus transportation costs are higher". The
> model answered that in WN3 (a curve a good); nothing showed it. The page answers it for each good the city trades: the line of what the next unit nets as
> the city sells more, the places on it where a farther buyer joins, and the buyers the city sells to now, at their current netbacks.
> <p>
> WHAT SURVIVES THE REDRAW. TradeScreen redraws every month; the nation shown, the span, the good and the goods' fold are fields here (and the folds
> TradeScreen's openLines), so a month landing leaves the page where the player left it.

**Uses:** [Palette](Palette.md) (160), [Kept](Kept.md) (143), [PartnersView](PartnersView.md) (77), [Good](Good.md) (19), [Icons](Icons.md) (19), [WorldMarket](WorldMarket.md) (19), [PanelPieces](PanelPieces.md) (14), [Pieces](Pieces.md) (12), [Money](Money.md) (11), [TradeScreen](TradeScreen.md) (9), [NationsMap](NationsMap.md) (8), [Nations](Nations.md) (8), [PartnerTrade](PartnerTrade.md) (8), [UserInterface](UserInterface.md) (2), [WorldData](WorldData.md) (2), [Game](Game.md) (1), [TimeChart](TimeChart.md) (1)

**Used by (3):** [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 102 | THE PAGE |
| 135 | WHO WE TRADE WITH |
| 369 | WHERE THE NEXT UNIT GOES |
| 553 | · AT WHAT WE SELL NOW |
| 696 | · THE BAND THIS MONTH |
| 738 | · WHAT MOVES IT |
| 779 | OUR PARTNERS, DOCKED (UX22, mockup 14; the Overview's strip of five door cards until then) |
| 905 | A NATION'S PAGE |
| 1269 | THE CHART - drawn as shapes in a Pane |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 90 | `PartnersPage.FIRST_ROWS` | `12` | How many rows the table shows before "+ N more nations". |
| 93 | `PartnersPage.GOOD_CHIPS` | `5, LIST_ROWS = 6, GOODS_SHOWN = 10` | How many goods get a chip of their own before "every good", and how many buyers or sellers a list names. |
| 127 | `PartnersPage.NONE_INFO` | `"This city's world has no nations in it: it was founded without the world fil...` |  |
| 373 | `PartnersPage.NEXT_INFO` | `"Sell more of a good and the best buyers abroad each net a little less for th...` |  |
| 378 | `PartnersPage.SELL_INFO` | `"The buyers that took what the city sold last month, with each buyer's curren...` |  |
| 381 | `PartnersPage.BUY_INFO` | `"The nations that sold what the city bought last month, cheapest landed cost ...` |  |
| 384 | `PartnersPage.BAND_INFO` | `"The floor is what the world would net the city for the next unit at the volu...` |  |
| 388 | `PartnersPage.MOVES_INFO` | `"Three things take from what the next unit nets.The city's own selling pushes...` |  |
| 789 | `PartnersPage.STRIP_INFO` | `"The five nations the city traded most with in the month last counted, sold a...` |  |
| 909 | `PartnersPage.FIGURES_INFO` | `"The nation's own measures for this year, from the world file the game was bu...` |  |
| 917 | `PartnersPage.OURS_NOT_THE_ACCOUNTS` | `"This month's are the goods just traded; Trade's sold and bought abroad are t...` | The line that says the partners' month is not Trade's sold and bought abroad (TPF1): those are the balance of payments' month, the month before this one, with the services no nation is named for (ForeignAccounts.getEx... |
| 933 | `PartnersPage.LAND_INFO` | `"Land is bought from the nation it lies in, at that nation's land price, in i...` |  |
| 936 | `PartnersPage.BESIDE_INFO` | `"For comparison only: the city's GDP converted to real 2015 US$, the unit the...` |  |
| 984 | `PartnersPage.NO_FIGURE` | `"-", NO_DOLLARS = "US$-", NO_GROWTH = "- real", NO_PRICES = "- prices"` | What NationsMap writes for a figure the world file does not have: alone, in US$, and as each half of the year's growth and prices. |
| 1289 | `PartnersPage.CurveChart.HEIGHT` | `250, LEFT = 74, RIGHT = 18, TOP = 22, BOTTOM = 44` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 74 | `private final UserInterface ui` |  |
| 75 | `private final TradeScreen trade` |  |
| 78 | `int nation` | The nation shown: its number from 1, or 0 for the table. |
| 86 | `PartnersView.Span span` | The span the table is of, and the good the board is of (null: the largest sold). |
| 87 | `Good good` |  |
| 1291 | `private double xLo, xHi, yHi` |  |
| 1292 | `private double[] xs` |  |
| 1293 | `private Dot dot` |  |
| 1294 | `private List<Join> joins` |  |
| 1295 | `private final List<Line> yGrid` |  |
| 1296 | `private final List<Label> yLabels` |  |
| 1297 | `private final List<Line> joinLines` |  |
| 1298 | `private final List<Polygon> joinMarks` |  |
| 1299 | `private final List<Double> yTicks` |  |
| 1300 | `private final Polyline netLine` |  |
| 1301 | `private final Line axis` |  |
| 1302 | `private final Circle mark` |  |
| 1303 | `private final Line drop` |  |
| 1304 | `private final Label dotLabel` |  |
| 1306 | `private String shape, laidOut` | What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. |
| 1308 | `private boolean plain` | Whether the dot and the joins go unnamed over the plot (UX12: in the panel their words run into the line, and the key under the chart says them). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 72 | 1478 | **type** `final class PartnersPage` | Trade &gt; Partners (WN6; docs/studies/spec-nations.md 8, board 2) and a nation's page behind it: who the city trades with, nation by nation; for a chosen good, where the next unit goes and what it nets there; the goo... |
| 81 | 3 | `void leaveCity()` | Another city opened (TradeScreen.leaveCity()): the table. |
| 95 | 4 | `PartnersPage(UserInterface ui, TradeScreen trade)` |  |
| 100 | 1 | `private Game game()` |  |

### THE PAGE (lines 102-134)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 19 | `void page(VBox page)` | The page: a nation's, or the table with the good's board under it. |
| 131 | 3 | `void open(int nationNumber)` | A door to a nation's page from anywhere on the tab. |

### WHO WE TRADE WITH (lines 135-368)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 9 | `private void tablePage(VBox page)` |  |
| 150 | 5 | `static String whoInfo()` | The who-card's help, written when it is drawn so it names the city's money with the sign the city chose (FM1). |
| 157 | 41 | `private VBox whoCard(PartnersView.Table table)` | WHO WE TRADE WITH: the table, the month or the year so far, twelve rows and then the rest. |
| 200 | 42 | `private GridPane table(List<PartnersView.Row> rows, boolean land)` | The table: a row a nation, a column each for what the rows carry. |
| 248 | 11 | `private static void fitColumns(GridPane table, int figures, double longestWord)` | The panel's tables' columns (UX22, Jerus 12-03: no column narrower than its widest figure): the first takes what the figures leave and is never narrower than the longest word of its names, so a name wraps and is not c... |
| 261 | 8 | `private static double longestWord(List<String> names)` | The widest single word among these names, in the face a nation's name is written in, so the name's column can be held to it. |
| 271 | 25 | `private GridPane panelTable(List<PartnersView.Row> rows)` | The table in the panel (UX12): the nation (a door), what we sold it, what we bought, and the balance of the two. |
| 297 | 7 | `private static Label figureCell(String words, boolean there)` |  |
| 306 | 13 | `private String totals(PartnersView.Table table, boolean month)` | The line under the table: how many nations, the sums, and the trade that no partner took. |
| 321 | 18 | `private Label nationLink(String name, int number)` | A nation's name as a door to its page. |
| 341 | 6 | `static String tonnes(double t)` | Tonnes as the haul column writes them: "840 t", "12.4 kt", "3.20 Mt". |
| 349 | 3 | `static String markWords(int mark)` | The mark a figure carries: a published figure none, a projection a half-moon, the game's estimate a ring (NationsMap's). |
| 354 | 4 | `static String tickWords(double share)` | A power of ten of the share of the world's use, as the chart's axis writes it: "10%", "1%", "0.1%", "0.001%". |
| 360 | 8 | `static String shareWords(double share)` | A share of the world's use, to the places it needs: "12%", "2.1%", "0.04%", "0.0013%". |

### WHERE THE NEXT UNIT GOES (lines 369-552)

| line | len | member | says |
|---:|---:|---|---|
| 393 | 17 | `private void nextSection(VBox page)` | The second card and the three under it, for the good chosen. |
| 412 | 49 | `private VBox nextCard(PartnersView.Goods goods, PartnersView.GoodBoard board)` | WHERE THE NEXT UNIT GOES: the good's chips, the chart, its key. |
| 463 | 8 | `private Node panelKey(String sold, String joins)` | The chart's key in the panel (UX12): one entry a line, the words of the dot and of the ticks in theirs, each wrapping at the card's width. |
| 472 | 10 | `private static HBox keyWords(String colour, String words)` |  |
| 484 | 19 | `private Node goodChips(PartnersView.Goods goods, Good chosen)` | The chips: the goods the city sold abroad (the first few), the good chosen, and "every good" to open the rest. |
| 504 | 10 | `private FlowPane goodStrip(List<Good> list, Good chosen, boolean leftAligned)` |  |
| 516 | 6 | `private Node chartKey()` | The chart's key: the month's line, the world's, the dot and the ticks. |
| 523 | 24 | `private static HBox lineKey(String colour, boolean dashed, String name)` |  |
| 549 | 3 | `private VBox headed(String svg, String colour, String title, String info, Node right)` | A card whose head has `right` at its right on the wide page; in the panel the title has its line and `right` is under it (UX12). |

### AT WHAT WE SELL NOW (lines 553-695)

| line | len | member | says |
|---:|---:|---|---|
| 556 | 7 | `private VBox sellNowCard(PartnersView.GoodBoard b)` | AT WHAT WE SELL NOW (or, for a good the city only buys, WHO SELLS IT TO US). |
| 565 | 45 | `private VBox buyersCard(PartnersView.GoodBoard b)` | AT WHAT WE SELL NOW, for a good the city can sell: the buyers that took what it sold, or the first it would find. |
| 612 | 10 | `private String joinedWords(WorldMarket.Curve curve, int from, int count)` | "the first three sinks after k": "Cuba at 2.1% of the world's use, ..." for the buyers that would take it first. |
| 624 | 4 | `static String volume(double units, Good g)` | A volume with its unit: "46 cubic metres", "1.5 tonnes", "0.40 vans". |
| 630 | 5 | `static String shareOfSale(double share)` | A share of what the city sold: "89%", "7%", "0.4%". |
| 637 | 15 | `private void addBought(VBox c, PartnersView.GoodBoard b)` | Under the buyers, what the city bought of the same good, when it did: who sold it and what it landed at. |
| 654 | 41 | `private VBox sellersCard(PartnersView.GoodBoard b)` | WHO SELLS IT TO US: for a good the city only buys, the sellers at what it buys now, and the next to sell. |

### THE BAND THIS MONTH (lines 696-737)

| line | len | member | says |
|---:|---:|---|---|
| 699 | 29 | `private VBox bandCard(PartnersView.GoodBoard b)` | THE BAND THIS MONTH: the floor, the price here, the ceiling, each with where it comes from. |
| 730 | 7 | `private Node bandRow(String name, String figure, String reason)` | A figure of the band with where it comes from: under it on the wide page, behind its (i) in the panel (UX12). |

### WHAT MOVES IT (lines 738-778)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 18 | `private VBox movesCard(PartnersView.GoodBoard b)` | WHAT MOVES IT: our own selling, the world's answer, the freight to the first buyer, each a small diverging line in D$ a unit. |
| 760 | 3 | `private String firstBuyer(PartnersView.GoodBoard b)` |  |
| 764 | 7 | `private double add(List<Pieces.Force> rows, double scale, String name, double value, String sentence)` |  |
| 773 | 5 | `private String signedUnit(double thousands)` | A difference in D$ a unit, signed, with a true minus. |

### OUR PARTNERS, DOCKED (UX22, mockup 14; the Overview's strip of five door cards until then) (lines 779-904)

| line | len | member | says |
|---:|---:|---|---|
| 793 | 4 | `boolean dockShows()` | Whether the month's table has a partner to show. |
| 803 | 21 | `VBox dockCard(boolean docked)` | OUR PARTNERS THIS MONTH as a docked card (`docked`) or a card of the wide page's column: the top five of the month's table, each a flag (the page's own), its name and how far it is and what its money is, and the two f... |
| 826 | 25 | `private Node dockRow(PartnersView.Row r)` | One partner of the card: its flag, its name (a door to its page) over how far and its money, and what was sold it over what was bought from it. |
| 853 | 7 | `private static Label figureLine(String words, String tone)` | A figure of a partner's row: never cut, never wrapped. |
| 865 | 25 | `private String nextKilo()` | Where the next kilo of the good the city sold most would go: who takes it now and who joins next as it sells more, from the good's board (PartnersView.good: its curve of buyers). |
| 892 | 4 | `private static String listed(List<String> names, String comma, String and)` | "A", "A and B", "A, B and C". |
| 898 | 6 | `String reachWords(boolean sold)` | "to 38 nations" / "from 24 nations" for the five figures' notes, or null where the month's table has none. |

### A NATION'S PAGE (lines 905-1268)

| line | len | member | says |
|---:|---:|---|---|
| 921 | 5 | `static String oursInfo()` | Written when drawn, so the city's money is named with the sign the city chose (FM1). |
| 928 | 4 | `static String moneyInfo()` | Written when drawn, so the city's money is named with the sign the city chose (FM1). |
| 939 | 21 | `private void nationPage(VBox page, PartnersView.Page p)` |  |
| 962 | 20 | `private void nationRows(VBox page, PartnersView.Page p)` | A nation's page in the panel (UX12): the way back, its figures, our trade with it, then its other cards one under another. |
| 987 | 8 | `private Node figureStrip(PartnersView.Page p)` | The nation's figures in one strip (UX12): the map card's rows that are one figure each, the year's growth and prices two; its money is the money card's. |
| 997 | 16 | `static List<PanelPieces.Figure> figuresOf(List<NationsMap.Row> rows)` | The strip's figures of the map card's rows: each that is a figure. |
| 1015 | 3 | `private static boolean traded(PartnersView.Page p)` | Whether anything has crossed between the city and the nation: this month, this year or in a finished one. |
| 1019 | 3 | `private static boolean yearsTraded(PartnersView.Page p)` |  |
| 1024 | 29 | `private Node oursRows(PartnersView.Page p)` | OUR TRADE WITH IT in the panel (UX12): the lines that are something, the goods as sold and bought, the finished years. |
| 1055 | 28 | `private GridPane goodsTable(List<PartnerTrade.Cell> cells)` | The goods as a table in the panel (UX12): the good, what we sold it, what we bought. |
| 1085 | 31 | `private Node nationHead(PartnersView.Page p)` | The head: a way back, the nation's name, and its money. |
| 1118 | 37 | `private VBox figuresCard(PartnersView.Page p)` | ITS FIGURES: label · value · rank, the map card's rows. |
| 1157 | 28 | `private VBox oursCard(PartnersView.Page p)` | OUR TRADE WITH IT: the month, the year so far, by good, and the finished years. |
| 1186 | 9 | `private Node goodBars(List<PartnerTrade.Cell> cells, double scale, boolean heads)` |  |
| 1196 | 11 | `private Node yearBars(List<PartnersView.YearRow> years)` |  |
| 1209 | 27 | `private VBox moneyCard(PartnersView.Page p)` | ITS MONEY: the rate, what one is worth in D$, the policy rate, the vault's holding and what the city owes in it. |
| 1238 | 9 | `private VBox landCard(PartnersView.Page p)` | ITS LAND: its factor and mark, the published price a hectare, and what the city bought from it. |
| 1249 | 9 | `private VBox besideCard(PartnersView.Page p)` | THE CITY BESIDE IT: the city's GDP in real 2015 US$ a year beside its output, and the share. |
| 1260 | 8 | `static String sharePercent(double share)` | A small share of an output: "0.04%", "12%", "<0.001%". |

### THE CHART - drawn as shapes in a Pane (lines 1269-1549)

| line | len | member | says |
|---:|---:|---|---|
| 1282 | 267 | **type** `static final class CurveChart extends Pane` | What the next unit nets (up, D$ a unit) against how much the city sells (across, the share of the world's use a year, on a log scale): the month's line solid in the export violet, the world's dashed, a dot where the c... |
| 1284 | 1 | **type** `record Dot(double share, double value, String words)` _(in PartnersPage.CurveChart)_ | The dot: where the city sold, its share of the world's use, what the next one nets there, its words. |
| 1287 | 1 | **type** `record Join(double share, String name)` _(in PartnersPage.CurveChart)_ | A tick: where a buyer joins (a share of the world's use) and its name. |
| 1311 | 25 | `CurveChart()` _(in PartnersPage.CurveChart)_ | The lines, the dot and the captions, made once in its life; the gridlines, ticks and joins come with set(). |
| 1338 | 1 | `void plain(boolean plain)` _(in PartnersPage.CurveChart)_ | The dot and the joins are named in the key under the chart, not over the plot; told before set(). |
| 1341 | 34 | `void set(double[] xs, double[] net, double[] world, Dot dot, List<Join> joins, DoubleFunction<String> money, DoubleFunction<Str...` _(in PartnersPage.CurveChart)_ | What the chart draws now: the line's points, the dot (null: none), the buyers that join, and how its two axes write their ticks. |
| 1377 | 3 | `private String shapeOf()` _(in PartnersPage.CurveChart)_ | What the parts depend on: how many gridlines, ticks and joins there are, and whether there is a dot. |
| 1382 | 9 | `private String layoutKey()` _(in PartnersPage.CurveChart)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 1393 | 45 | `private void build()` _(in PartnersPage.CurveChart)_ | The parts made afresh, in the order they are drawn. |
| 1440 | 6 | `private void fill(DoubleFunction<String> money, DoubleFunction<String> share)` _(in PartnersPage.CurveChart)_ | What the labels say now: the axes' ticks, the first three joins' names and the dot's words. |
| 1447 | 5 | `private static Label small()` _(in PartnersPage.CurveChart)_ |  |
| 1454 | 5 | `static double niceStep(double v)` _(in PartnersPage.CurveChart)_ | A step of 1, 2, 2.5 or 5 times a power of ten that is at least v (nothing: 1). |
| 1460 | 4 | `private double px(double share, double plotL, double plotW)` _(in PartnersPage.CurveChart)_ |  |
| 1465 | 3 | `private double py(double v, double plotT, double plotH)` _(in PartnersPage.CurveChart)_ |  |
| 1469 | 4 | `private static void place(Label l, double x, double y)` _(in PartnersPage.CurveChart)_ |  |
| 1474 | 74 | `protected void layoutChildren()` _(in PartnersPage.CurveChart)_ |  |

