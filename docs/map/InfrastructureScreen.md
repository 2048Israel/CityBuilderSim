# InfrastructureScreen.java - 2,179 lines · 103 methods · 43 constants · interface

`ham/citybuildersim/ui/InfrastructureScreen.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The infrastructure tab: the roads, the trams, the freight and the ports -
> four modes, each a chip with its one figure (UX21; the five figures and the
> Books page are gone: each mode says its own cost at its foot), each page led
> by the one picture that answers its question.
> 
> WHY its own class (0.7.28): it shared ServicesScreen with the Services tab
> from the 2026-09-18 split, two rail tabs in one file of 2,550 lines, and the
> two are redrawn one after the other - so the INFRASTRUCTURE banner and its
> four pages moved here verbatim first. Redrawn in 0.7.29 in Build's style
> (the project's spec-infra-0729.md): each page was a 560 px statement column
> of label-and-figure rows, two band meters, three grids and two dozen grey
> paragraphs. The pictures lead now - the flow curve with the city's dot on
> it beside the walk from the trips the city makes to what is on its road; a
> funnel through transit's three ceilings; the month's freight bill split
> three ways; a bar a good - the old statements and grids sit behind
> "details" and the paragraphs behind an (i). Infrastructure explains and
> Build acts: every page has a door to Build's Infrastructure (Roads & transit until FR4), and Build's
> rings have one back. The rail's Infrastructure tab opens
> showInfrastructureMenu(); open() is every other door in (infraPage).
> 
> FR4 (2026-10-19): the railway and freight pages became one Freight page with
> a division strip, and the Ports a page of their own. UX21: the strip is gone,
> Freight is one page (the city's carrier moved in, the trucks and the railway
> each a door to the sector's division) and Ports another (FREIGHT and PORTS,
> below). open("The railway") and openDivision() still land on Freight.

**Uses:** [Palette](Palette.md) (279), [Kept](Kept.md) (170), [InfrastructureManager](InfrastructureManager.md) (48), [FreightView](FreightView.md) (41), [BuildAdvice](BuildAdvice.md) (38), [CityNeeds](CityNeeds.md) (36), [PanelPieces](PanelPieces.md) (36), [Icons](Icons.md) (24), [ServicesScreen](ServicesScreen.md) (21), [Ports](Ports.md) (21), [Traffic](Traffic.md) (17), [Pieces](Pieces.md) (13), [Freight](Freight.md) (10), [Sector](Sector.md) (8), [BuildScreen](BuildScreen.md) (7), [TaxPolicy](TaxPolicy.md) (6), [EconomyManager](EconomyManager.md) (5), [Money](Money.md) (5), [PolicyScreen](PolicyScreen.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [MiniMapFrame](MiniMapFrame.md) (4), [CareType](CareType.md) (3), [SectorsView](SectorsView.md) (3), [UserInterface](UserInterface.md) (2), [BuildCard](BuildCard.md) (2), [Good](Good.md) (2), [SummaryScreen](SummaryScreen.md) (1), [Ladder](Ladder.md) (1), [Levers](Levers.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1)... and 6 more

**Used by (6):** [Frame](Frame.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 79 | INFRASTRUCTURE - the roads, the trams, the freight and the ports |
| 216 | · THE PANEL'S FRAME (UX9, 2026-12-01) |
| 317 | · THE FOUR MODES (UX21; the five figures until then) |
| 448 | · the screen's own pieces |
| 512 | ROADS (0.7.29; UX21) |
| 1149 | TRANSIT - and the one control on this tab (0.7.29; UX21) |
| 1460 | FREIGHT (0.7.29; FR4; UX21) |
| 1874 | PORTS (FR4, 2026-10-19; UX21) |
| 2164 | THE COST LINES' WORDS (UX21) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 128 | `InfrastructureScreen.INFRA_PAGES` | `{ "Roads", "Transit", "Freight", "Ports" }` | The tab's four modes, in the strip's order (UX21: the Books page is gone, each mode says its own cost at its foot); the first is the one it starts on, and falls back to for a page it does not know ("Books" among them;... |
| 132 | `InfrastructureScreen.INFRA_ICONS` | `{ Icons.ROADS, Icons.BUS, Icons.LORRY, Icons.ANCHOR }` | Each mode's icon on its chip (0.7.29; FR4; UX21): the road, the bus, the lorry and the ship. |
| 146 | `InfrastructureScreen.FRAME_CHROME` | `170` | How much of the stage the fixed frame takes above the page's scroller until the frame is laid out and its own height is read: the head, the four modes' chips and their gaps (UX21: the five figures are gone). |
| 149 | `InfrastructureScreen.STAGE_REST` | `36` | What the stage keeps around the frame and the page besides the frame (BankScreen's): the scroller's height is the stage less the laid-out frame less this. |
| 152 | `InfrastructureScreen.BOUND_TO_FRAME` | `"infrastructure.frame"` | The keys in a kept scroller's properties for the frame its height is bound to (drawWidePage()). |
| 155 | `InfrastructureScreen.CURVE_MAX` | `2.0` | The flow curve's x scale: what the road serves, from nothing to this (0.7.41; its use, to 260%, until then), fixed so the dot's motion reads month to month; the floor ends at MIN_THROUGHPUT / FREE_FLOW, 39%, and a roa... |
| 290 | `InfrastructureScreen.BOUND_TO_SCROLLER` | `"infrastructure.scroller"` | The key in a kept page's properties for the scroller its width is bound to (drawPage()). |
| 446 | `InfrastructureScreen.UNKNOWN_YET` | `"known after a month: the save predates 0.7.29"` | What a dash means, where one is shown. |
| 527 | `InfrastructureScreen.WIDE_PLOT` | `420` | The flow curve's plot on the wide page (UX21: the page is one column, so the curve takes the card): the panel's is its card's less the axes. |
| 642 | `InfrastructureScreen.TRAFFIC_ON_MAP` | `"Traffic on the map"` | (UXM1) The chip's words: what Roads' switch opens, the console's traffic lens (MapLenses). |
| 804 | `InfrastructureScreen.FLOW_INFO` | `String.format("Every business in the city multiplies its output by its " + "f...` | The flow's (i): the old page's paragraph under its big figure, said in served since 0.7.41. |
| 838 | `InfrastructureScreen.WALK_INFO` | `"Every building makes trips - its staff to and from work, its goods and its "...` | The walk's (i). |
| 845 | `InfrastructureScreen.CARS_INFO` | `String.format("A fully motorised city asks %.1f times the commuter road a cit...` | The car row's (i): the old page's car paragraph (P4). |
| 853 | `InfrastructureScreen.NO_CARS_INFO` | `"Nobody in this city owns one yet, so a commuter costs the road exactly " + "...` | ...and with nobody driving (P3). |
| 858 | `InfrastructureScreen.COSTS_INFO` | `"\"Costs\" is what one trip of this kind asks of the street once it is on " +...` | The stream cards' "costs" (P2, rewritten: a commuter is not always one). |
| 933 | `InfrastructureScreen.FlowCurve.W` | `270` | The plot's width on the wide page (UX9: the panel's is its card's less the axes' room), its height, and the room for the axes' figures at its left and under it. |
| 934 | `InfrastructureScreen.FlowCurve.H` | `104, LEFT = 38, TOP = 10, BOTTOM = 18, RIGHT = 16, DOT = 5` |  |
| 1293 | `InfrastructureScreen.NO_TRANSIT` | `"No transit line stands; nothing is spent and nobody rides."` | What Transit says with no line standing and none on site (UX9): one line, in both forms. |
| 1303 | `InfrastructureScreen.NO_TRANSIT_INFO` | `"This city has built no transit at all.A Bus Network is the cheap rung " + "a...` | The no-transit card's (i) (P6). |
| 1309 | `InfrastructureScreen.CEILINGS_INFO` | `"A city that builds a metro and no streets gets a metro nobody can reach, " +...` | The ceilings' (i) (P7). |
| 1331 | `InfrastructureScreen.RIDERS_INFO` | `"A household holds one car at most, so a couple's second earner and four of f...` | The riders' caption's (i) (0.7.49). |
| 1337 | `InfrastructureScreen.NET_TO_THE_CITY` | `"Net to the city"` | The label of a net in the city's books, whichever way it falls (UX9): the sign is in the figure. |
| 1412 | `InfrastructureScreen.FARE_LADDER` | `520` | The fare's ladder, and its effects under it: the card is one of two across the page. |
| 1449 | `InfrastructureScreen.FARE_INFO` | `"A FARE IS A PRICE TO CAR OWNERS AND A CHARGE TO EVERYONE ELSE.Commuters with...` | The fare's (i) (P9). |
| 1455 | `InfrastructureScreen.PREVIEW_INFO` | `"The riders line is this month's ceilings at the new fare, which is the " + "...` | The preview's (i) (P10). |
| 1478 | `InfrastructureScreen.NO_TRACK` | `"Nobody has laid a line: every tonne leaves by lorry, and the freight is paid...` | What the railway card says with no track laid and no station asked for (UX9: one line; the bill follows only while something crossed). |
| 1481 | `InfrastructureScreen.NO_DEPOT` | `"No truck depot stands and no truck is owned: the shippers' own vans carry ev...` | What the trucks' line says with no depot and no truck (UX9). |
| 1484 | `InfrastructureScreen.NO_DEPOT_CARD` | `"No truck depot stands."` | What the trucks' line says of a fleet with no depot to keep it (UX9). |
| 1487 | `InfrastructureScreen.BAND_HEAD` | `"THE DEAREST TO MOVE"` | The dearest goods' heading (UX21; PanelBench.bandHead() reads it) and what the bars are shares of. |
| 1488 | `InfrastructureScreen.BAND_HINT` | `"a share of its import price; hatched, what a lorry would add where it comes ...` |  |
| 1491 | `InfrastructureScreen.NO_BAND` | `"Nothing this city trades has both a world buyer and a world seller yet, so t...` | What the table says with no good to draw (as before UX9: the one line, in both forms). |
| 1494 | `InfrastructureScreen.PANEL_BULK` | `5, PANEL_GOODS = 3` | The goods of each group the panel lists before "Open wide" (UX21: the first five bulk goods and three goods; the wide page lists every one). |
| 1497 | `InfrastructureScreen.DIVISIONS` | `{ "All", "Haulage", "Rail" }` | The freight business's divisions a caller may still ask openDivision() for (FR4; UX21: they are one page now, and the strip is gone). |
| 1744 | `InfrastructureScreen.BILL_INFO` | `"The month's lorry bill is what the tonnes that crossed the city's boundary "...` | The bill three ways (P21, rewritten: what neither is paid is kept, not paid abroad). |
| 1753 | `InfrastructureScreen.BAND_INFO` | `"Every traded good's price has a cost of MOVING it inside the gap between " +...` | The bars' (i) (P18 and P20, for bars rather than a grid). |
| 1856 | `InfrastructureScreen.LORRY_INFO` | `String.format("A vehicle moves about %,.0f tonnes a month and lasts %.0f year...` | The lorries' (i) (P23). |
| 1889 | `InfrastructureScreen.NO_TERMINAL` | `"No sea terminal stands: every tonne goes by lorry or by train."` | What the Ports page says with no sea terminal standing (UX9): this one line, in both forms, and the one build button. |
| 1892 | `InfrastructureScreen.FULL` | `"full"` | The word a kind of berth says when its tonnes are at or over its room (UX9). |
| 1898 | `InfrastructureScreen.KIND_ORDER` | `{ Ports.Cargo.GENERAL, Ports.Cargo.DRY_BULK, Ports.Cargo.CONTAINER, Ports.Car...` | The four kinds of berth, in the page's order (UX21): general cargo, bulk, containers, tankers. |
| 2097 | `InfrastructureScreen.PORTS_INFO` | `"The sea terminals are the city's: only the player builds them.Freight works ...` | The ports' (i) (FR4). |
| 2104 | `InfrastructureScreen.BERTHS_INFO` | `"A berth handles one kind of cargo: liquid bulk, dry bulk, containers or " + ...` | The berths' (i) (FR4). |
| 2174 | `InfrastructureScreen.ROADS_UPKEEP` | `"Upkeep of the roads and the transit lines"` | The roads' cost line's words: the roads' repairs and the transit lines', which are one bill (EconomyManager.getRoadUpkeep(), the INFRASTRUCTURE category's). |
| 2177 | `InfrastructureScreen.ROADS_NO_UPKEEP` | `"No road or line is built, so nothing is kept up."` | ...and with no road or line built. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 69 | `final Kept.Pool pool` | The Infrastructure tab's kept nodes (Kept; study UP4, KP2): the page is drawn over them on each redraw. |
| 72 | `private boolean toTop` | A page was opened (open()): the page's scroller goes to its top once drawn. |
| 134 | `String infraPage` |  |
| 137 | `String freightDivision` | The division a caller last asked for (openDivision(); FR4). |
| 140 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open, by page - kept while the game runs, not saved (0.7.29). |
| 143 | `private javafx.scene.control.ScrollPane body` | The page's scroller, for a part of a picture that scrolls the page to where it is decided (Transit's fare). |
| 936 | `private final double plot` | The plot's width in this curve. |
| 937 | `private final Label useLabel, flowLabel, xLow, xHigh, yHigh, yLow, over` |  |
| 938 | `private final javafx.scene.shape.Line xAxis, yAxis, down, across` |  |
| 939 | `private final Region[] bands` |  |
| 940 | `private final Tooltip[] bandTips` |  |
| 941 | `private final javafx.scene.shape.Polyline curve` |  |
| 942 | `private final javafx.scene.shape.Circle hollow, dot` |  |
| 943 | `private final Tooltip hollowTip, dotTip` |  |
| 945 | `private double dotX, dotY` | Where the dot's drops meet the axes. |
| 947 | `private double served` | What the curve was last told: the road's served share, the lines it was drawn against, the dot's colour. |
| 948 | `private double[] lines` |  |
| 949 | `private String tone` |  |
| 951 | `private boolean hollowShown, told` | Whether the hollow dot is among the children, and whether the curve has been told anything yet. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 2133 | **type** `final class InfrastructureScreen` | The infrastructure tab: the roads, the trams, the freight and the ports - four modes, each a chip with its one figure (UX21; the five figures and the Books page are gone: each mode says its own cost at its foot), each... |
| 52 | 1 | `InfrastructureScreen(UserInterface ui)` |  |
| 55 | 12 | `void open(String page)` | The tab opened on one of its pages, at the top of it (0.7.28): Services' road card, Build's road and transit doors, a figure or a part of a picture on this tab. |
| 75 | 3 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |

### INFRASTRUCTURE - the roads, the trams, the freight and the ports (lines 79-215)

| line | len | member | says |
|---:|---:|---|---|
| 158 | 7 | `static String streamColour(Traffic s)` | The three streams' colours - categories, never verdicts: commuters the people teal, goods the business violet, bulk the ore sand. |
| 167 | 1 | `String reliefPage(Traffic s)` | The page that relieves a stream: transit for the commuters, freight (its railway) for the freight. |
| 170 | 8 | `void openDivision(String division)` | A division of the freight business opened (FR4): the Ports are their own page (UX9: no chip of the strip, but a caller may still ask for them), the others the Freight page on that division. |
| 179 | 19 | `void showInfrastructureMenu()` |  |
| 204 | 5 | `void drawPage(List<CityNeeds.Need> all)` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck, at the page `infraPage` (and, on Freight, the division `... |
| 211 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. |
| 214 | 1 | `private String pageKey()` | The page's scope key: its name (UX21: Freight is one page, whatever division was asked for). |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 216-316)

| line | len | member | says |
|---:|---:|---|---|
| 226 | 15 | `private void drawPanelPage(List<CityNeeds.Need> all)` | The page drawn in the panel (UX9): PanelPieces' head over its body, the figures row and the page in its column. |
| 243 | 45 | `private void drawWidePage(List<CityNeeds.Need> all)` | The wide page: today's, the frame over the page's own scroller. |
| 297 | 5 | `HBox head()` | The head, in Services' form (UX9): "Infrastructure › Roads" with the people teal's swatch - the title a way back to the first page - and at its right the one "Build for it", in the building pink, opening the category ... |
| 307 | 9 | `void buildForPage()` | Build opened on what this page builds in (UX9): the streets' ring on Roads and the Books, the transit ring on Transit, Freight's category on Freight. |

### THE FOUR MODES (UX21; the five figures until then) (lines 317-447)

| line | len | member | says |
|---:|---:|---|---|
| 329 | 1 | **type** `record ModeChip(String page, String icon, String figure, String note, String tone)` | One mode's chip: its page, its icon, its one figure, the words under it and the figure's tone. |
| 332 | 27 | `List<ModeChip> modeChips()` | The four chips, each from the model's own getters (the road's, Transit's, FreightView's). |
| 361 | 8 | `private static String modeTip(String page)` | What hovering a chip says: the question its page answers. |
| 374 | 9 | `javafx.scene.layout.GridPane modeStrip()` | The four modes as one strip of equal chips (UX21), at the width it is given: the panel's head and the wide frame draw this one. |
| 385 | 25 | `private VBox modeChip(ModeChip c)` | One chip: the icon and the mode's name, its figure in its tone, and the words under it. |
| 415 | 5 | `static String flowWords(InfrastructureManager roads)` | What the flow does to the city, in the page's words (UX9; UX21: the alarm's): every shop, plant and site works at the flow's share of its output - and, while the road is clear, that nothing is lost; "busy" while it is... |
| 422 | 14 | `String flowChange()` | FLOW's change on last month, from History's road throughput (its last two months kept): "▼ 0.6 pts on last month"; null with fewer than two. |
| 438 | 3 | `static CityNeeds.Served roadServed(InfrastructureManager roads)` | What the road serves and the one verdict on it (0.7.41) - the road's one judge, as every road gauge reads it; its colour was NEEDS YOU's ROADS row's level, amber while road sites were on the way, until then. |
| 443 | 1 | `static String pct(double share)` | A share as a whole per cent, as Build's rings write it. |

### the screen's own pieces (lines 448-511)

| line | len | member | says |
|---:|---:|---|---|
| 451 | 8 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 461 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 470 | 9 | `static HBox caption(String text, String info)` | A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. |
| 481 | 9 | `static HBox cardHead(String svg, String colour, String name, String info)` | A card's head: its icon in a square tinted in its colour, its name, and its (i). |
| 492 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 500 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (Transit's "the fare" step, which opens the fare card). |

### ROADS (0.7.29; UX21) (lines 512-1148)

| line | len | member | says |
|---:|---:|---|---|
| 530 | 4 | `private Node heading(String title, String info, String hint)` | A section's heading in either form (UX21): the panel's heading, or the wide page's section head with its hint at the right. |
| 539 | 19 | `private HBox alarmCard(String svg, String tone, String title, String detail, Node door, Node...under)` | An alarm or a lead, a card in the tone it is (UX21): the icon, the title and the words under it, the doors at its right and anything else under the words. |
| 560 | 13 | `private VBox choiceCard(String svg, String colour, String title, String says, Node door, Runnable go, String where, boolean quiet)` | One of the choices (UX21): the icon, what it is, what it does in words, and its door at the right; the quiet one is a way not open yet. |
| 578 | 21 | `private VBox costLine(String title, String words, String caption, String figure, String tone)` | The mode's cost, in ONE line at its foot (UX21): what it costs, the words under it, and a figure with its caption, a door to Government › Spending (the four modes' costs are in the budget together). |
| 601 | 5 | `static String roadHeadline(InfrastructureManager roads)` | The headline over the road (UX21): the flow's words in a sentence. |
| 608 | 32 | `void roadsPage(VBox page, List<CityNeeds.Need> all)` | The Roads page, in both forms (UX21). |
| 648 | 15 | `private Label trafficSwitch()` | "Traffic on the map" (UXM1, mockup 5): the switch of the console's traffic lens, the accent's while it is on; pressed it is on or off and the page drawn again. |
| 665 | 7 | `private HBox roadAlarm(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk, String tone)` | The alarm: what the flow does to the city, the trips against the room, and the flow on last month. |
| 677 | 31 | `private VBox roadCurve(InfrastructureManager roads, CityNeeds.Served served, String tone, List<CityNeeds.Need> all, double plot)` | THE ROAD: the flow curve with the month's dot, a line when a highway makes the curve the streets' own, what is on site and the hollow dot it leaves, and the network's capacity and room (the old hero's left, UX9). |
| 710 | 28 | `private VBox onTheRoad(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | WHAT IS ON IT: the three streams end to end as one bar on the road's own scale, each a door, and under it what each stream puts on and what is empty. |
| 740 | 9 | `private List<Double> oneAdds(BuildAdvice.Measure m)` | The templates a measure's ring lists that serve it, each as what one of it adds in the measure's own unit (BuildCard.served(): the road's own capacity; a line's riders). |
| 751 | 5 | `private static String addsWords(List<Double> adds, String unit)` | "one adds 1.2k", "each adds 600 to 9.4k": what a building of the ring adds, from the templates' own figures; empty with none. |
| 758 | 7 | `private VBox moreRoad(InfrastructureManager roads, List<CityNeeds.Need> all)` | Choice 1, more road: Build's streets ring with what it reads, and what one road adds. |
| 767 | 7 | `private VBox aTramLine(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | Choice 2, a tram line: the commuters it takes off the road, and what a line carries. |
| 776 | 10 | `private VBox theRailway(InfrastructureManager.RoadBreakdown walk)` | Choice 3, the railway for the bulk, which says why not yet while no station stands, and what it carries after. |
| 788 | 7 | `static String nothingOnTheWalk(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The walk's rows with nothing in them, named in one line (UX9): "no transit yet · nobody owns a car yet · no rail or highways yet"; empty when every row has something. |
| 797 | 5 | `static FlowCurve flowCurve(double served, double then, String tone, double plot, boolean streets)` | The flow curve, made once and told its figures (Kept; a curve outside a draw is a new one): `plot` px across, the wide page's or the card's; the `streets`' own where a highway stands. |
| 817 | 6 | `static String congestedWords(double flow)` | The congested alert's words (P5), now the (i)'s second half. |
| 825 | 11 | `List<Run> streams(double[] amounts)` | The three streams laid end to end from nothing, each a door to the page that relieves it. |
| 865 | 50 | `VBox roadsStatement(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The old Roads page, line by line, in its fold: the network, the streams' grid and the cars (B3's room and B6's costs fixed). |
| 931 | 217 | **type** `static final class FlowCurve extends javafx.scene.layout.Pane` | The flow curve (0.7.29): the road's flow against what it serves (0.7.41; against how full it was until then), from nothing to CURVE_MAX - the model's own curve (InfrastructureManager.throughputAtServed()) as a line ov... |
| 954 | 52 | `FlowCurve(double plot)` _(in InfrastructureScreen.FlowCurve)_ | Its parts, made once in its life (Kept: a kept curve is told each month's figures by set()), its plot `plot` px across. |
| 1012 | 99 | `void set(double served, double then, String tone, boolean streets)` _(in InfrastructureScreen.FlowCurve)_ | What the curve draws now: the road's served share, the served share the road sites on site would leave it at (NaN with none), and the colour of the verdict on the dot. |
| 1112 | 7 | `private static Label label(String tone)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1120 | 1 | `private double x(double served)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1122 | 3 | `private static double y(double flow, double span)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1126 | 16 | `protected void layoutChildren()` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1143 | 4 | `private static void place(Label l, double x, double y)` _(in InfrastructureScreen.FlowCurve)_ |  |

### TRANSIT - and the one control on this tab (0.7.29; UX21) (lines 1149-1459)

| line | len | member | says |
|---:|---:|---|---|
| 1162 | 34 | `void transitPage(VBox page)` | The Transit page, in both forms (UX21). |
| 1198 | 12 | `private HBox transitAlarm(InfrastructureManager roads, BuildAdvice.Measure transit)` | The ceiling that binds, on top: the riders it holds them at, the three ceilings in a line, and Build on the transit ring. |
| 1212 | 19 | `private HBox swatchLine(String colour, String name, String figure)` | A line with its swatch (UX21): the colour in the bar, the reason in words, and the figure at the right. |
| 1236 | 21 | `private VBox commuteCard(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | THE COMMUTE as one bar: who rides whatever the fare, who takes the bus with a car, who walks and who drives, and under it each with why - the model's own split (InfrastructureManager's captive, choice, walking and dri... |
| 1262 | 23 | `VBox ceilingsCard(InfrastructureManager roads, BuildAdvice.Measure transit)` | The three ceilings as lines (UX21): the commuters, each ceiling with its figure, the lowest lit, and under each what lifting it does - the first from what a line of the ring carries, the second from the road's own mul... |
| 1287 | 4 | `boolean transitComing()` | Whether a transit line is on site (UX9): the fare is drawn once there is something to ride, or a line coming. |
| 1296 | 5 | `VBox noTransit()` | Transit with nothing built (UX9): the one line, its (i), and the one build button. |
| 1319 | 10 | `static String carsRideInfo(InfrastructureManager roads, TaxPolicy policy)` | The owners' row's (i) (P8, rewritten for 0.7.49): what a ride costs against a journey's fuel and the share that choose the bus on it (InfrastructureManager.ownersChoosingAt()), and what the remembered commute adds (ow... |
| 1348 | 38 | `VBox fareCard(InfrastructureManager roads, EconomyManager econ, TaxPolicy policy)` | THE FARE on its dial card (0.7.38, the Policy spec's D18 step 6), as Policy draws every dial: the reading and what a month of riding costs, the ladder, and under it what the fare would do, before and after, following ... |
| 1393 | 10 | `String fareWeighs(InfrastructureManager roads, TaxPolicy policy)` | The fare card's third line (0.7.49): a drive's fuel a journey, as the month struck it at the exchange rate, and a month's pass as a share of an unskilled household's take-home - its row's take-home over its households... |
| 1405 | 5 | `static String fareInfo(TaxPolicy policy)` | The fare's (i) with the dial behind it (0.7.45): its founding figure and the level it is charged at. |
| 1424 | 17 | `java.util.function.DoubleFunction<List<Pieces.Effect>> fareEffects(InfrastructureManager roads, EconomyManager econ)` | What the fare would do at any value of its thumb (pure: the probe reads them), each the model's read at that fare against this month's: the riders (InfrastructureManager.ridersAt()) and the car owners among them (choi... |
| 1443 | 4 | `static String trips(double n)` | Trips put onto the road, signed with a true minus for trips taken off it: "+1,240 trips", "−310 trips", "none". |

### FREIGHT (0.7.29; FR4; UX21) (lines 1460-1873)

| line | len | member | says |
|---:|---:|---|---|
| 1503 | 7 | `static String carriedBy(FreightView.Legs legs)` | How the long haul's tonnes crossed, in the page's words (UX21): "all by lorry" while only the lorries carried, else "by" and the modes that did, in the legs' order ("by lorry, rail"). |
| 1512 | 18 | `void freightPage(VBox page)` | The Freight page, in both forms (UX21): the lead, the month's bill, the dearest goods, the carrier, the lorries, the trucks and the railway. |
| 1532 | 10 | `private HBox freightLead(ham.citybuildersim.sectors.Freight freight, FreightView.Legs legs, double dearest, boolean anyGood)` | The lead: what moving adds to the dearest good, and the tonnes that crossed with what is paid abroad. |
| 1544 | 32 | `private VBox billCard(ham.citybuildersim.sectors.Freight freight)` | THE MONTH'S BILL: the lorry bill as one bar - paid abroad, kept, billed at home - each part a door to the railway, its key with the figures under it. |
| 1578 | 36 | `private VBox dearestCard(List<GoodBar> bars)` | THE DEAREST TO MOVE: a bar a good, bulk first and then the rest, each by what moving adds to it; the lorry's figure hatched beyond where it would add more. |
| 1616 | 21 | `private HBox goodRow(GoodBar b, double scale)` | One good: its name, its bar on the page's one scale, and what moving adds to it. |
| 1643 | 43 | `private VBox carrierCard(ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage ports)` | THE CITY'S CARRIER (moves.md): the Freight sector as the city's business - its icon, what it kept this month (Sectors' list's own figure, SectorsView), what it took and the ports' handling in it, the port dues it pays... |
| 1688 | 8 | `private HBox moneyLine(String says, String figure)` | A line of a card: the words that wrap and a figure at the right of them. |
| 1702 | 21 | `private VBox trucksCard(FreightView.HaulagePage h)` | THE TRUCKS: the city leg's carriers, their room and what they carried (FreightView.HaulagePage), a door to Freight's Haulage division on Sectors; under the card, while the fleet is there, the share of the leg its truc... |
| 1725 | 4 | `private String haulageShort()` | What short haulage is coloured (UX17): the Freight circle's verdict (CityNeeds.freight()), amber at least. |
| 1731 | 11 | `private VBox railwayCard(ham.citybuildersim.sectors.Freight freight, FreightView.RailPage r)` | THE RAILWAY: what it carries; with no station, why not yet - the freight against what a first station wants (FreightView.firstStation()); a door to Freight's Rail division. |
| 1767 | 2 | **type** `record GoodBar(Good good, double margin, double abroad, double rail, double byLorry, double delivered, doub...` | One good's bar, worked out without drawing it: its shares of today's import price, and its words. |
| 1771 | 21 | `List<GoodBar> goodBars()` | Every good the city can both buy and sell and can move in its era (FreightView.movable()), as GoodBar - bulk first, then the rest, each by its delivered share (FreightView.movingShare()), the widest first. |
| 1794 | 60 | `VBox lorriesCard()` | The lorries: one line while nobody is short; a bar a short sector otherwise. |
| 1869 | 4 | `static boolean shownFleet(Sector s)` | Whether a sector's fleet is worth a row: it moves a tonne or owns or needs a lorry - and not a row of noughts (spec bug B11: a fraction of a tonne or of a van got past the old test and printed "0 · 0 · 0 · 100%"). |

### PORTS (FR4, 2026-10-19; UX21) (lines 1874-2163)

| line | len | member | says |
|---:|---:|---|---|
| 1895 | 1 | `static String berthTone(FreightView.Berth b)` | The tone a kind of berth is drawn in (UX9): the warning's when its berths are full, its cargo's colour while they have room. |
| 1901 | 8 | `static String cargoIcon(Ports.Cargo kind)` | Each kind's icon (UX21): the anchor, the ship loader, the box and the tanker. |
| 1911 | 8 | `static String berthName(Ports.Cargo kind)` | What a berth of a kind is called in a sentence (UX21). |
| 1921 | 33 | `void portsPage(VBox page)` | The Ports page, in both forms (UX21; with no terminal, one line and the build button). |
| 1956 | 1 | `void buildPorts()` | Build opened on the category the berths are built in: Infrastructure's (BuildingType.PORTS is among its types). |
| 1959 | 5 | `static String roomLine(FreightView.PortsPage p)` | The month's line under the figures: the berths, the room they are and the dues' dial; with none, what is on site, or that the month billed was its last. |
| 1966 | 3 | `static String berthReading(FreightView.Berth b)` | A kind's reading, said the same in its tile's tip and its choice (UX9): the tonnes against the room and the share of it. |
| 1971 | 12 | `String callsWords(FreightView.PortsPage p)` | The calls and what a call carries, in words (UX21): "22 ships called, each of 5,500 t"; with ships of several classes, each class's count and size. |
| 1985 | 26 | `private VBox berthCard(FreightView.PortsPage p)` | THE BERTHS AS A RING: the month's tonnes against the room, the berths in a title, the tonnes and the ships that called, the kinds that are full, and a door to the ships on the map. |
| 2013 | 14 | `private VBox flowCard(ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p, double dues, double upkeep, double net)` | THE MONEY AS IT FLOWS: the shippers' handling, Freight's dues to the city, what the city keeps after the upkeep; the doors to Policy's dial and Freight's books. |
| 2029 | 9 | `private VBox flowCell(String label, String value, String note)` | One of the three cells: what the money is, its figure, and what it is for. |
| 2040 | 6 | `private Label arrow()` | The arrow between two cells. |
| 2048 | 8 | `private javafx.scene.layout.GridPane kindsCard(FreightView.PortsPage p)` | ITS BERTHS, BY THE SHIPS THEY TAKE: the four kinds the game has as tiles, the city's lit with their berths and their use, the rest "none". |
| 2058 | 16 | `private VBox kindTile(FreightView.Berth b)` | One kind of berth as a tile: its icon, its name, and "1 · 75%" or "none"; at its room it is the warning's tone and says full. |
| 2076 | 6 | `private BuildingsTemplate berthTemplate(Ports.Cargo kind)` | The first berth of a kind the city knows how to build (the catalogue's order), or null with none: the template a choice opens Build on. |
| 2084 | 11 | `private VBox moreBerth(Ports.Cargo kind, FreightView.Berth b)` | One choice of ROOM FOR MORE: another berth of a kind the city has, or the first of one it has not, with what it would do, a door to Build on its template. |
| 2110 | 8 | `static String cargoColour(Ports.Cargo kind)` | A kind of cargo's colour on this screen: categories, never verdicts. |
| 2120 | 5 | `static String fullKinds(FreightView.PortsPage p)` | The kinds whose berths are full, in the kinds' order, as words: "Dry bulk and Liquid bulk"; empty when none is. |
| 2127 | 7 | `static String fullLine(FreightView.PortsPage p)` | The first line's words for berths that are full (UX9): what is full, and what is on site beside it. |
| 2136 | 7 | `java.util.Map<Ports.Ship, Integer> callsByShip()` | The month's calls by ship class, in the classes' order, those with none left out. |
| 2151 | 12 | `void openMapAtPort()` | "The ships on the map": the land office's map over the window on the city's terminals (the same door the minimap opens, UserInterface .openMapOn()) - the box round every berthed work on the shore, its quay's end inclu... |

