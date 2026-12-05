# InfrastructureScreen.java - 2,903 lines · 116 methods · 54 constants · interface

`ham/citybuildersim/ui/InfrastructureScreen.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The infrastructure tab: the roads, the trams, the freight and the ports -
> four pages under the five figures the whole tab is about, each page led by
> the one picture that answers its question.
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
> a division strip (All, Haulage, Rail, Ports), and the Ports are a page of
> their own (FREIGHT AND PORTS, below). open("The railway") is still a door in.

**Uses:** [Palette](Palette.md) (445), [Kept](Kept.md) (249), [PanelPieces](PanelPieces.md) (106), [InfrastructureManager](InfrastructureManager.md) (64), [Traffic](Traffic.md) (39), [CityNeeds](CityNeeds.md) (38), [ServicesScreen](ServicesScreen.md) (35), [BuildAdvice](BuildAdvice.md) (32), [Icons](Icons.md) (24), [Freight](Freight.md) (24), [FreightView](FreightView.md) (24), [Pieces](Pieces.md) (18), [TaxPolicy](TaxPolicy.md) (13), [BuildScreen](BuildScreen.md) (9), [EconomyManager](EconomyManager.md) (9), [Sector](Sector.md) (9), [Ports](Ports.md) (7), [Haulage](Haulage.md) (6), [Money](Money.md) (5), [Good](Good.md) (5), [MiniMapFrame](MiniMapFrame.md) (4), [CareType](CareType.md) (3), [PolicyScreen](PolicyScreen.md) (3), [UserInterface](UserInterface.md) (2), [GoodsMarket](GoodsMarket.md) (2), [SummaryScreen](SummaryScreen.md) (1), [Ladder](Ladder.md) (1), [Levers](Levers.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [PayTier](PayTier.md) (1)... and 3 more

**Used by (6):** [Frame](Frame.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 76 | INFRASTRUCTURE - the roads, the trams, the freight and the ports |
| 225 | · THE PANEL'S FRAME (UX9, 2026-12-01) |
| 355 | · THE FIVE FIGURES (0.7.29; four until then) |
| 476 | · the screen's own pieces |
| 563 | ROADS (0.7.29) |
| 591 | · THE ROADS IN THE PANEL (UX9, 2026-12-01) |
| 1158 | TRANSIT - and the one control on this tab (0.7.29) |
| 1243 | · TRANSIT IN THE PANEL (UX9, 2026-12-01) |
| 1618 | THE RAILWAY - the twelfth sector, and the only mode the city does not |
| 1910 | FREIGHT - the band, the bill, and the lorries (0.7.29) |
| 2317 | FREIGHT AND PORTS (FR4, 2026-10-19) |
| 2389 | · Haulage |
| 2537 | · Ports |
| 2790 | THE BOOKS (UX9, 2026-12-01) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 125 | `InfrastructureScreen.BOOKS` | `"Books"` | The Books page's name (UX9): Infrastructure's own books, as Services' systems have theirs. |
| 128 | `InfrastructureScreen.INFRA_PAGES` | `{ "Roads", "Transit", "Freight", "Ports", BOOKS }` | The tab's five pages, in the strip's order (UX9: the Books last); the first is the one it starts on, and falls back to for a page it does not know (FR4: "The railway" and "Freight" are one page, and the Ports a new on... |
| 132 | `InfrastructureScreen.INFRA_ICONS` | `{ Icons.ROADS, Icons.BUS, Icons.LORRY, Icons.TANKER, Icons.BOOKS }` | Each page's icon on its chip (0.7.29; FR4; UX9): the road, the bus, the lorry, the ship and the books. |
| 135 | `InfrastructureScreen.DIVISIONS` | `{ "All", "Haulage", "Rail" }` | The freight business's divisions, in the strip's order (FR4; spec-freight-and-infrastructure 6; UX9: the Ports are the Ports tab and no longer a chip here): All is today's Freight page, Haulage the trucks, Rail the ra... |
| 149 | `InfrastructureScreen.FRAME_CHROME` | `232` | How much of the stage the fixed frame takes above the page's scroller: the head, the five figures with FLOW's change, the pages, and their gaps (0.7.29). |
| 152 | `InfrastructureScreen.DIVISION_CHROME` | `38` | ...and what the division strip adds on the Freight and Ports pages (FR4): its chips and the gap above them. |
| 155 | `InfrastructureScreen.CURVE_MAX` | `2.0` | The flow curve's x scale: what the road serves, from nothing to this (0.7.41; its use, to 260%, until then), fixed so the dot's motion reads month to month; the floor ends at MIN_THROUGHPUT / FREE_FLOW, 39%, and a roa... |
| 311 | `InfrastructureScreen.BOUND_TO_SCROLLER` | `"infrastructure.scroller"` | The key in a kept page's properties for the scroller its width is bound to (drawPage()). |
| 474 | `InfrastructureScreen.UNKNOWN_YET` | `"known after a month: the save predates 0.7.29"` | What a dash means, where one is shown. |
| 720 | `InfrastructureScreen.FLOW_INFO` | `String.format("Every business in the city multiplies its output by its " + "f...` | The flow's (i): the old page's paragraph under its big figure, said in served since 0.7.41. |
| 820 | `InfrastructureScreen.WALK_INFO` | `"Every building makes trips - its staff to and from work, its goods and its "...` | The walk's (i). |
| 827 | `InfrastructureScreen.CARS_INFO` | `String.format("A fully motorised city asks %.1f times the commuter road a cit...` | The car row's (i): the old page's car paragraph (P4). |
| 835 | `InfrastructureScreen.NO_CARS_INFO` | `"Nobody in this city owns one yet, so a commuter costs the road exactly " + "...` | ...and with nobody driving (P3). |
| 840 | `InfrastructureScreen.COSTS_INFO` | `"\"Costs\" is what one trip of this kind asks of the street once it is on " +...` | The stream cards' "costs" (P2, rewritten: a commuter is not always one). |
| 942 | `InfrastructureScreen.FlowCurve.W` | `270` | The plot's width on the wide page (UX9: the panel's is its card's less the axes' room), its height, and the room for the axes' figures at its left and under it. |
| 943 | `InfrastructureScreen.FlowCurve.H` | `104, LEFT = 38, TOP = 10, BOTTOM = 18, RIGHT = 16, DOT = 5` |  |
| 1234 | `InfrastructureScreen.NO_TRANSIT` | `"No transit line stands; nothing is spent and nobody rides."` | What Transit says with no line standing and none on site (UX9): one line, in both forms. |
| 1329 | `InfrastructureScreen.NO_TRANSIT_INFO` | `"This city has built no transit at all.A Bus Network is the cheap rung " + "a...` | The no-transit card's (i) (P6). |
| 1335 | `InfrastructureScreen.CEILINGS_INFO` | `"A city that builds a metro and no streets gets a metro nobody can reach, " +...` | The ceilings' (i) (P7). |
| 1426 | `InfrastructureScreen.RIDERS_INFO` | `"A household holds one car at most, so a couple's second earner and four of f...` | The riders' caption's (i) (0.7.49). |
| 1432 | `InfrastructureScreen.NET_TO_THE_CITY` | `"Net to the city"` | The label of a net in the city's books, whichever way it falls (UX9): the sign is in the figure. |
| 1530 | `InfrastructureScreen.FARE_LADDER` | `520` | The fare's ladder, and its effects under it: the card is one of two across the page. |
| 1567 | `InfrastructureScreen.FARE_INFO` | `"A FARE IS A PRICE TO CAR OWNERS AND A CHARGE TO EVERYONE ELSE.Commuters with...` | The fare's (i) (P9). |
| 1573 | `InfrastructureScreen.PREVIEW_INFO` | `"The riders line is this month's ceilings at the new fare, which is the " + "...` | The preview's (i) (P10). |
| 1630 | `InfrastructureScreen.NO_TRACK` | `"Nobody has laid a line: every tonne leaves by lorry, and the freight is paid...` | What the Rail division says with no track laid (UX9: one line and the one build button, in both forms; the bill follows only while something crossed). |
| 1702 | `InfrastructureScreen.QUOTE_INFO` | `"Of what a lorry would charge for the same tonne.The railway is a " + "privat...` | The quote's (i) (P12). |
| 1709 | `InfrastructureScreen.NO_TRACK_INFO` | `"Nobody has laid a line in this city, so every tonne that leaves " + "it leav...` | No track (P11). |
| 1714 | `InfrastructureScreen.LINE_RULE_INFO` | `String.format("It will not lay a line it cannot fill to %.0f%%, which is why ...` | The line rule (P17). |
| 1720 | `InfrastructureScreen.BILL_INFO` | `"The month's lorry bill is what the tonnes that crossed the city's boundary "...` | The bill three ways (P21, rewritten: what neither is paid is kept, not paid abroad). |
| 1825 | `InfrastructureScreen.RELIEF_INFO` | `String.format("A tonne that leaves by train does not drive across the city to...` | The relief's (i) (P15). |
| 1862 | `InfrastructureScreen.BIGGER_INFO` | `"It bills under three quarters of what the rule allows.It is allowed to " + "...` | The too-big railway (P16). |
| 1976 | `InfrastructureScreen.BAND_HEAD` | `"WHAT MOVING IT ADDS TO EACH GOOD'S PRICE", BILL_HEAD = "THE MONTH'S FREIGHT ...` | The band's heading, the bill's and the lorries' (UX9: each its own line above what it heads). |
| 1980 | `InfrastructureScreen.BAND_HINT` | `"a share of the good's import price"` | What the band's figures are shares of, and what "same" means in the by-lorry column (UX9). |
| 1988 | `InfrastructureScreen.SAME` | `"same"` | The by-lorry cell of a good the railway has taken nothing off: the delivered figure is not written twice (UX9). |
| 1991 | `InfrastructureScreen.NO_BAND` | `"Nothing this city trades has both a world buyer and a world seller yet, so t...` | What the band says with no good to draw (as before UX9: the one line, in both forms). |
| 1994 | `InfrastructureScreen.PANEL_ROWS` | `4` | The most goods of a group the panel's small table lists before "Open wide" (UX9). |
| 2000 | `InfrastructureScreen.UNKNOWN_BRIEF` | `"known after a month"` | What a figure the save predates says in the narrow cell: UNKNOWN_YET in few words. |
| 2014 | `InfrastructureScreen.BAND_INFO` | `"Every traded good's price has a cost of MOVING it inside the gap between " +...` | The bars' (i) (P18 and P20, for bars rather than a grid). |
| 2156 | `InfrastructureScreen.BAND_BAR` | `250` | The width of a good's bar in the wide table. |
| 2238 | `InfrastructureScreen.LORRY_INFO` | `String.format("A vehicle moves about %,.0f tonnes a month and lasts %.0f year...` | The lorries' (i) (P23). |
| 2340 | `InfrastructureScreen.HAULAGE_QUOTE_INFO` | `String.format("What it charges for a tonne's city leg, from the depot or the ...` | Haulage's quote (i) (FR4). |
| 2349 | `InfrastructureScreen.TRUCKS_INFO` | `String.format("A truck carries about %,.0f tonnes a month on its driver's shi...` | The trucks' (i) (FR4). |
| 2360 | `InfrastructureScreen.DEPOTS_INFO` | `String.format("A Truck Depot keeps trucks, and its posts are the drivers and ...` | The depots' (i) (FR4). |
| 2367 | `InfrastructureScreen.PORTS_INFO` | `"The sea terminals are the city's: only the player builds them.Freight works ...` | The ports' (i) (FR4). |
| 2374 | `InfrastructureScreen.BERTHS_INFO` | `"A berth handles one kind of cargo: liquid bulk, dry bulk, containers or " + ...` | The berths' (i) (FR4). |
| 2392 | `InfrastructureScreen.NO_DEPOT` | `"No truck depot stands and no truck is owned: the shippers' own vans carry ev...` | What the Haulage division says with no depot and no truck (UX9: one line and the one build button, in both forms). |
| 2395 | `InfrastructureScreen.NO_DEPOT_CARD` | `"No truck depot stands."` | What the depots card says with no depot standing (UX9). |
| 2540 | `InfrastructureScreen.NO_TERMINAL` | `"No sea terminal stands: every tonne goes by lorry or by train."` | What the Ports page says with no sea terminal standing (UX9): this one line, in both forms, and the one build button. |
| 2543 | `InfrastructureScreen.FULL` | `"full"` | The word a kind of berth says when its tonnes are at or over its room (UX9). |
| 2806 | `InfrastructureScreen.BOOKS_NOTHING` | `"No road is kept, no transit line runs and no port stands; nothing is spent."` | The Books with no road kept, no line and no port: one line and no chart. |
| 2809 | `InfrastructureScreen.ROADS_BOOKS_NOTHING` | `"No road or line is built, so nothing is kept up."` | ...and a part with nothing in it. |
| 2812 | `InfrastructureScreen.ROADS_UPKEEP` | `"Upkeep of the roads and the transit lines"` | The first part's line: the roads' repairs and the transit lines', which are one bill (EconomyManager.getRoadUpkeep(), the INFRASTRUCTURE category's). |
| 2815 | `InfrastructureScreen.LINES_REPAIRS` | `"The lines' repairs are in the upkeep above, one bill with the roads'."` | ...and why Transit's own net has no repair in it. |
| 2816 | `InfrastructureScreen.PORTS_BOOKS_NOTHING` | `"No port stands; nothing is spent."` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 66 | `final Kept.Pool pool` | The Infrastructure tab's kept nodes (Kept; study UP4, KP2): the page is drawn over them on each redraw. |
| 69 | `private boolean toTop` | A page was opened (open()): the page's scroller goes to its top once drawn. |
| 137 | `String infraPage` |  |
| 140 | `String freightDivision` | Which of the Freight page's divisions is open - All, Haulage or Rail; the Ports are a page of their own - kept while the game runs, not saved (FR4, as detailsOpen). |
| 143 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open, by page - kept while the game runs, not saved (0.7.29). |
| 146 | `private javafx.scene.control.ScrollPane body` | The page's scroller, for a part of a picture that scrolls the page to where it is decided (Transit's fare). |
| 945 | `private final double plot` | The plot's width in this curve. |
| 946 | `private final Label useLabel, flowLabel, xLow, xHigh, yHigh, yLow, over` |  |
| 947 | `private final javafx.scene.shape.Line xAxis, yAxis, down, across` |  |
| 948 | `private final Region[] bands` |  |
| 949 | `private final Tooltip[] bandTips` |  |
| 950 | `private final javafx.scene.shape.Polyline curve` |  |
| 951 | `private final javafx.scene.shape.Circle hollow, dot` |  |
| 952 | `private final Tooltip hollowTip, dotTip` |  |
| 954 | `private double dotX, dotY` | Where the dot's drops meet the axes. |
| 956 | `private double served` | What the curve was last told: the road's served share, the lines it was drawn against, the dot's colour. |
| 957 | `private double[] lines` |  |
| 958 | `private String tone` |  |
| 960 | `private boolean hollowShown, told` | Whether the hollow dot is among the children, and whether the curve has been told anything yet. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 44 | 2860 | **type** `final class InfrastructureScreen` | The infrastructure tab: the roads, the trams, the freight and the ports - four pages under the five figures the whole tab is about, each page led by the one picture that answers its question. |
| 49 | 1 | `InfrastructureScreen(UserInterface ui)` |  |
| 52 | 12 | `void open(String page)` | The tab opened on one of its pages, at the top of it (0.7.28): Services' road card, Build's road and transit doors, a figure or a part of a picture on this tab. |
| 72 | 3 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |

### INFRASTRUCTURE - the roads, the trams, the freight and the ports (lines 76-224)

| line | len | member | says |
|---:|---:|---|---|
| 158 | 7 | `static String streamColour(Traffic s)` | The three streams' colours - categories, never verdicts: commuters the people teal, goods the business violet, bulk the ore sand. |
| 167 | 7 | `static String streamIcon(Traffic s)` | ...and their icons: a person, a shop, a plant. |
| 176 | 1 | `String reliefPage(Traffic s)` | The page that relieves a stream: transit for the commuters, freight (its railway) for the freight. |
| 179 | 8 | `void openDivision(String division)` | A division of the freight business opened (FR4): the Ports are their own page (UX9: no chip of the strip, but a caller may still ask for them), the others the Freight page on that division. |
| 188 | 19 | `void showInfrastructureMenu()` |  |
| 213 | 5 | `void drawPage(List<CityNeeds.Need> all)` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck, at the page `infraPage` (and, on Freight, the division `... |
| 220 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. |
| 223 | 1 | `private String pageKey()` | The page's scope key: its name, Freight's with its division. |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 225-354)

| line | len | member | says |
|---:|---:|---|---|
| 236 | 24 | `private void drawPanelPage(List<CityNeeds.Need> all)` | The page drawn in the panel (UX9): PanelPieces' head over its body, the figures row and the page in its column. |
| 262 | 47 | `private void drawWidePage(List<CityNeeds.Need> all)` | The wide page: today's, the frame over the page's own scroller. |
| 318 | 5 | `HBox head()` | The head, in Services' form (UX9): "Infrastructure › Roads" with the people teal's swatch - the title a way back to the first page - and at its right the one "Build for it", in the building pink, opening the category ... |
| 328 | 9 | `void buildForPage()` | Build opened on what this page builds in (UX9): the streets' ring on Roads and the Books, the transit ring on Transit, Freight's category on Freight. |
| 344 | 10 | `HBox divisionStrip()` | The division strip (FR4), under the page chips on the Freight page: All, Haulage and Rail, the open one lit (UX9: the Ports are the Ports tab and no longer a chip, and their page has no strip). |

### THE FIVE FIGURES (0.7.29; four until then) (lines 355-475)

| line | len | member | says |
|---:|---:|---|---|
| 368 | 1 | **type** `record Reading(String scope, String label, String value, String note, String tone, String where, Runnable go)` | One of the five figures, as both forms draw it (UX9: the wide strip's cells and the panel's row are made from the same five). |
| 371 | 31 | `List<Reading> readings()` | The five figures: both road figures, who rides, who drives and what the railway carries. |
| 403 | 21 | `HBox vitals(List<CityNeeds.Need> all)` |  |
| 426 | 9 | `javafx.scene.layout.GridPane panelFigures()` | The five figures as the panel's one row (UX9): each reading's label, figure, note and, on FLOW, its change on last month; each a door to its page. |
| 440 | 5 | `static String flowWords(InfrastructureManager roads)` | FLOW's note (UX9): what the flow does to the city, the page's consequence - every shop, plant and site works at the flow's share of its output - and, while the road is clear, that nothing is lost; "busy" while it is a... |
| 447 | 14 | `String flowChange()` | FLOW's change on last month, from History's road throughput (its last two months kept): "▼ 0.6 pts on last month"; null with fewer than two. |
| 463 | 3 | `static CityNeeds.Served roadServed(InfrastructureManager roads)` | What the road serves and the one verdict on it (0.7.41) - the road's one judge, as every road gauge reads it; its colour was NEEDS YOU's ROADS row's level, amber while road sites were on the way, until then. |
| 468 | 1 | `static String pct(double share)` | A share as a whole per cent, as Build's rings write it. |
| 471 | 1 | `static String moneyOr(double thousands)` | Money, or a dash for a figure the model does not know yet (the railway's allowed bill and its split, after loading a save from before 0.7.29, until a month runs). |

### the screen's own pieces (lines 476-562)

| line | len | member | says |
|---:|---:|---|---|
| 479 | 8 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 489 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 498 | 9 | `static HBox caption(String text, String info)` | A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. |
| 509 | 9 | `static javafx.scene.layout.FlowPane pairLine(String a, String aTone, String aWords, String b, String bTone, String bWords)` | "62% served → 56% flow" ("162% full" until 0.7.41): the two figures at 28 px, the words between them smaller. |
| 520 | 9 | `static HBox cardHead(String svg, String colour, String name, String info)` | A card's head: its icon in a square tinted in its colour, its name, and its (i). |
| 531 | 10 | `static javafx.scene.layout.FlowPane figureLine(Object...parts)` | A line of figures and words that wraps: "102k trips · 135k on the road". |
| 543 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 551 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (Transit's "the fare" step, which opens the fare card). |

### ROADS (0.7.29) (lines 563-590)

| line | len | member | says |
|---:|---:|---|---|
| 576 | 14 | `void roadsPage(VBox page, List<CityNeeds.Need> all)` |  |

### THE ROADS IN THE PANEL (UX9, 2026-12-01) (lines 591-1157)

| line | len | member | says |
|---:|---:|---|---|
| 601 | 14 | `void roadsPanel(VBox page, List<CityNeeds.Need> all)` | The Roads page in the panel (UX9). |
| 617 | 9 | `VBox streamRow(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk, Traffic s)` | One stream as a row (UX9): the ring of what gets through, what it makes and puts on the road, what a trip costs, what relieves it. |
| 628 | 12 | `static String reliefWords(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk, Traffic s)` | What relieves a stream, in a line (both forms): who rides and who drives, or what the railway and the highways carry. |
| 642 | 15 | `VBox tripsCard(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The walk from trips to the road as a short list (UX9): the rows with something in them, then one line for those with nothing. |
| 659 | 7 | `static String nothingOnTheWalk(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The walk's rows with nothing in them, named in one line (UX9): "no transit yet · nobody owns a car yet · no rail or highways yet"; empty when every row has something. |
| 671 | 40 | `VBox roadHeroLeft(InfrastructureManager roads, List<CityNeeds.Need> all, double plot)` | The hero's left: THE ROAD, both figures as a pair, the status chip, the curve `plot` px across, what is on site, and the network's capacity and room (UX9: what the second strip said; what the flow costs is in the firs... |
| 713 | 5 | `static FlowCurve flowCurve(double served, double then, String tone, double plot, boolean streets)` | The flow curve, made once and told its figures (Kept; a curve outside a draw is a new one): `plot` px across, the wide page's or the card's; the `streets`' own where a highway stands. |
| 733 | 6 | `static String congestedWords(double flow)` | The congested alert's words (P5), now the (i)'s second half. |
| 741 | 64 | `VBox roadWalk(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The hero's right: FROM TRIPS TO THE ROAD, five rows on one scale with the capacity and the free-flow line through them. |
| 807 | 11 | `List<Run> streams(double[] amounts)` | The three streams laid end to end from nothing, each a door to the page that relieves it. |
| 847 | 25 | `javafx.scene.layout.GridPane streamCards(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | A card a stream: what it makes and puts on the road, what gets through, what a trip costs, and what relieves it. |
| 874 | 50 | `VBox roadsStatement(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk)` | The old Roads page, line by line, in its fold: the network, the streams' grid and the cars (B3's room and B6's costs fixed). |
| 940 | 217 | **type** `static final class FlowCurve extends javafx.scene.layout.Pane` | The flow curve (0.7.29): the road's flow against what it serves (0.7.41; against how full it was until then), from nothing to CURVE_MAX - the model's own curve (InfrastructureManager.throughputAtServed()) as a line ov... |
| 963 | 52 | `FlowCurve(double plot)` _(in InfrastructureScreen.FlowCurve)_ | Its parts, made once in its life (Kept: a kept curve is told each month's figures by set()), its plot `plot` px across. |
| 1021 | 99 | `void set(double served, double then, String tone, boolean streets)` _(in InfrastructureScreen.FlowCurve)_ | What the curve draws now: the road's served share, the served share the road sites on site would leave it at (NaN with none), and the colour of the verdict on the dot. |
| 1121 | 7 | `private static Label label(String tone)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1129 | 1 | `private double x(double served)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1131 | 3 | `private static double y(double flow, double span)` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1135 | 16 | `protected void layoutChildren()` _(in InfrastructureScreen.FlowCurve)_ |  |
| 1152 | 4 | `private static void place(Label l, double x, double y)` _(in InfrastructureScreen.FlowCurve)_ |  |

### TRANSIT - and the one control on this tab (0.7.29) (lines 1158-1242)

| line | len | member | says |
|---:|---:|---|---|
| 1170 | 56 | `void transitPage(VBox page)` |  |
| 1228 | 4 | `boolean transitComing()` | Whether a transit line is on site (UX9): the fare is drawn once there is something to ride, or a line coming. |
| 1237 | 5 | `VBox noTransit()` | Transit with nothing built (UX9): the one line, its (i), and the one build button. |

### TRANSIT IN THE PANEL (UX9, 2026-12-01) (lines 1243-1617)

| line | len | member | says |
|---:|---:|---|---|
| 1252 | 27 | `void transitPanel(VBox page)` | The Transit page in the panel (UX9). |
| 1281 | 9 | `VBox ridersRow(InfrastructureManager roads, TaxPolicy policy, BuildAdvice.Measure transit)` | Who rides, as a row (UX9): the ring of the commuters who ride, how many, what they would add driving, and the fare. |
| 1292 | 19 | `VBox ceilingsCard(InfrastructureManager roads, BuildAdvice.Measure transit)` | The three ceilings as lines (UX9): the commuters, the stock, the road under it and the share a city's lines reach, the lowest tagged; and Build's ring. |
| 1313 | 14 | `VBox reasonCard(InfrastructureManager roads, TaxPolicy policy)` | The riders by reason as lines (UX9): the commuters with no car of their own, the owners, who drives and who rides. |
| 1345 | 10 | `static String carsRideInfo(InfrastructureManager roads, TaxPolicy policy)` | The owners' row's (i) (P8, rewritten for 0.7.49): what a ride costs against a journey's fuel and the share that choose the bus on it (InfrastructureManager.ownersChoosingAt()), and what the remembered commute adds (ow... |
| 1357 | 38 | `VBox transitFunnel(InfrastructureManager roads, TaxPolicy policy, BuildAdvice.Measure transit)` | The funnel: commuters, the three ceilings with the lowest tagged, and the riders by reason (0.7.49) - on one scale, the commuters full. |
| 1402 | 22 | `List<ScaleRow> ridersByReason(InfrastructureManager roads, TaxPolicy policy)` | THE RIDERS BY REASON (0.7.49), under the ceilings: the commuters with no car of their own - in reach, riding, and walking, out of reach or with no seat - then the owners - in reach, and who chose the bus - and those w... |
| 1435 | 21 | `VBox transitBooks(EconomyManager econ)` | WHAT IT COSTS THE CITY: the bill as a bar, the fares in it, and the net - neutral, with signs: a net cost is a policy, not a failure. |
| 1466 | 38 | `VBox fareCard(InfrastructureManager roads, EconomyManager econ, TaxPolicy policy)` | THE FARE on its dial card (0.7.38, the Policy spec's D18 step 6), as Policy draws every dial: the reading and what a month of riding costs, the ladder, and under it what the fare would do, before and after, following ... |
| 1511 | 10 | `String fareWeighs(InfrastructureManager roads, TaxPolicy policy)` | The fare card's third line (0.7.49): a drive's fuel a journey, as the month struck it at the exchange rate, and a month's pass as a share of an unskilled household's take-home - its row's take-home over its households... |
| 1523 | 5 | `static String fareInfo(TaxPolicy policy)` | The fare's (i) with the dial behind it (0.7.45): its founding figure and the level it is charged at. |
| 1542 | 17 | `java.util.function.DoubleFunction<List<Pieces.Effect>> fareEffects(InfrastructureManager roads, EconomyManager econ)` | What the fare would do at any value of its thumb (pure: the probe reads them), each the model's read at that fare against this month's: the riders (InfrastructureManager.ridersAt()) and the car owners among them (choi... |
| 1561 | 4 | `static String trips(double n)` | Trips put onto the road, signed with a true minus for trips taken off it: "+1,240 trips", "−310 trips", "none". |
| 1579 | 38 | `VBox transitStatement(InfrastructureManager roads, EconomyManager econ, TaxPolicy policy)` | The old Transit page, line by line, in its fold. |

### THE RAILWAY - the twelfth sector, and the only mode the city does not (lines 1618-1909)

| line | len | member | says |
|---:|---:|---|---|
| 1633 | 8 | `SegmentBar quoteGauge(double quote, double width)` | The quote against its floor and the lorry's rate, as a gauge. |
| 1643 | 4 | `HBox quoteLine()` | What the railway's quote is set from, in the (i) line under its gauge. |
| 1649 | 51 | `void railwayPage(VBox page)` | The Rail division, in both forms (UX9: with no track one line and the build button, and the bill only while something crossed; in the panel the figures first, the cards stacked). |
| 1729 | 38 | `VBox freightBill(ham.citybuildersim.sectors.Freight rail)` | The month's freight bill, three ways: one bar as long as the lorry bill, its key with the figures, and the fuel. |
| 1769 | 34 | `VBox trackCard(ham.citybuildersim.sectors.Freight rail)` | TRACK AND TRAINS: the track, the sets against what it needs, what it can carry, and the trains it is short or the ones it wears out. |
| 1805 | 18 | `VBox haulsCard(ham.citybuildersim.sectors.Freight rail)` | WHAT IT HAULS: what crossed and what it took, each stream's share, and what that takes off the road. |
| 1833 | 27 | `VBox businessCard(ham.citybuildersim.sectors.Freight rail)` | THE BUSINESS: billed against what the rule allows, the fuel, the net income, the capital - and the door to its books. |
| 1869 | 40 | `VBox railwayStatement(ham.citybuildersim.sectors.Freight rail, InfrastructureManager roads)` | The old railway page, line by line, in its fold. |

### FREIGHT - the band, the bill, and the lorries (0.7.29) (lines 1910-2316)

| line | len | member | says |
|---:|---:|---|---|
| 1926 | 48 | `void freightPage(VBox page)` | The Freight page's All division, in both forms (UX9): what moving each good adds to its price as a table with its heading clear above it, the month's freight bill, and the lorries. |
| 1983 | 3 | `static String bandHint(List<GoodBar> bars)` | The band's hint (UX9): what the figures are shares of, and what a by-lorry figure that is not drawn, or is "same", means. |
| 1997 | 1 | **type** `record BillCell(String label, String value, String note, String brief)` | One of the month's freight bill's five figures: its label, figure, the note under it and the note in few words, which the panel's narrow cell holds in two lines (a 10 px paragraph is no more than that). |
| 2003 | 9 | `List<BillCell> billCells(ham.citybuildersim.sectors.Freight rail)` | The month's freight bill as the five figures both forms draw. |
| 2028 | 17 | `VBox bandKey()` | The bars' key. |
| 2047 | 2 | **type** `record GoodBar(Good good, double margin, double abroad, double rail, double byLorry, double delivered, doub...` | One good's bar, worked out without drawing it: its shares of today's import price, and its words. |
| 2051 | 24 | `List<GoodBar> goodBars()` | Every good the city can both buy and sell and can move in its era (UX9: FreightView.inPlay()), as GoodBar - bulk first, then the rest, each by its delivered share, the widest first. |
| 2077 | 4 | `static boolean lorryDiffers(List<GoodBar> bars)` | Whether any listed good has a by-lorry share that reads differently from its delivered one (UX9: with no railway taking anything off, the column is left out and not written as a column of "same"). |
| 2083 | 4 | `static boolean railQuotes(List<GoodBar> bars)` | Whether the railway quotes on any listed good, so the table has a by-rail column (UX9: with no railway there is none, and no column of dashes). |
| 2095 | 59 | `Node goodsTable(List<GoodBar> bars, boolean small)` | What moving the goods adds to their price, as a table with its heading above it (UX9): a group line for the bulk goods and one for the rest, a row a good with the delivered share, the share by lorry ("same" where it i... |
| 2159 | 15 | `VBox bandCard(List<GoodBar> bars)` | The band in the panel (UX9): the first rows as a small table, and under it the line that stands for the rest and "Open wide". |
| 2176 | 60 | `VBox lorriesCard()` | The lorries: one line while nobody is short; a bar a short sector otherwise. |
| 2251 | 4 | `static boolean shownFleet(Sector s)` | Whether a sector's fleet is worth a row: it moves a tonne or owns or needs a lorry - and not a row of noughts (spec bug B11: a fraction of a tonne or of a van got past the old test and printed "0 · 0 · 0 · 100%"). |
| 2257 | 48 | `VBox freightStatement()` | The old Freight page's two grids, in its fold. |
| 2311 | 5 | `static String abroadWords(double bill, double imported, String whole)` | How much of a fuel bill was bought abroad (0.7.62), after the bill's own words: all of it, `whole` (", bought abroad"); part, ", $1.2M of it bought abroad"; none, ", off the city's refineries". |

### FREIGHT AND PORTS (FR4, 2026-10-19) (lines 2317-2388)

| line | len | member | says |
|---:|---:|---|---|
| 2380 | 8 | `static String cargoColour(Ports.Cargo kind)` | A kind of cargo's colour on this screen: categories, never verdicts. |

### Haulage (lines 2389-2536)

| line | len | member | says |
|---:|---:|---|---|
| 2398 | 70 | `void haulagePage(VBox page)` | The Haulage division, in both forms: the quote, the month's city leg, and the trucks, the depots and the business against them (UX9: with no depot one line; in the panel the figures first, the cards stacked). |
| 2470 | 21 | `VBox trucksCard(FreightView.HaulagePage h)` | THE TRUCKS: owned against what the plant asks, the ones it is short, the ones it wore out. |
| 2493 | 24 | `VBox depotsCard(FreightView.HaulagePage h)` | THE DEPOTS: how many stand, the trucks they keep, and the ones parked on the street. |
| 2519 | 4 | `private String haulageShort()` | What short haulage is coloured (UX17): the Freight circle's verdict (ham.citybuildersim.CityNeeds.freight()), amber at least; these two were amber beside a red circle. |
| 2525 | 11 | `VBox haulageBusinessCard(ham.citybuildersim.sectors.Freight freight, FreightView.HaulagePage h)` | THE BUSINESS: billed against what the rule allows, the diesel, the share of the need its trucks reach, and the door to the books. |

### Ports (lines 2537-2789)

| line | len | member | says |
|---:|---:|---|---|
| 2546 | 1 | `static String berthTone(FreightView.Berth b)` | The tone a kind of berth is drawn in (UX9): the warning's when its berths are full, its cargo's colour while they have room. |
| 2549 | 3 | `static String berthReading(FreightView.Berth b)` | A kind's reading, said the same in its bar's words, the table and the first line (UX9): the tonnes against the room and the share of it. |
| 2554 | 5 | `static String fullKinds(FreightView.PortsPage p)` | The kinds whose berths are full, in the kinds' order, as words: "Dry bulk and Liquid bulk"; empty when none is. |
| 2561 | 7 | `static String fullLine(FreightView.PortsPage p)` | The first line's words for berths that are full (UX9): what is full, and what is on site beside it. |
| 2570 | 3 | `static VBox statCell(String label, String value, String tone)` | A figure with its label over it (UX9): "handling billed" over $12.0B, so two figures side by side are not read as one sentence. |
| 2575 | 16 | `void portsPage(VBox page)` | The Ports page, in both forms: the month's handling and dues, the berths by kind, then each kind's bill and the ships that called (UX9: with no terminal, one line and the build button). |
| 2593 | 1 | `void buildPorts()` | Build opened on the category the berths are built in: Infrastructure's (BuildingType.PORTS is among its types). |
| 2596 | 5 | `static String roomLine(FreightView.PortsPage p)` | The month's line under the figures: the berths, the room they are and the dues' dial; with none, what is on site, or that the month billed was its last. |
| 2603 | 22 | `private void portsPanel(VBox page, ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p)` | The Ports page in the panel (UX9): the month in a row of figures, the berths with their bars, the table of handling, the ships under it. |
| 2627 | 24 | `private void portsWide(VBox page, ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p)` | The Ports page wide (UX9: today's page, with the two figures each under its own label, only the kinds in use, the full ones in the warning's tone). |
| 2653 | 7 | `private HBox portDoors(ham.citybuildersim.sectors.Freight freight)` | The two quiet doors under the Ports page: the ships on the map, the ports' books on Sectors. |
| 2665 | 34 | `VBox berthRow(FreightView.Berth b)` | One kind of berth: its name, how many stand and the room they are, and the month's tonnes against it (UX9: the same reading in the bar, the words and the table; a kind at or over its room is the warning's tone with th... |
| 2701 | 28 | `VBox portBillCard(FreightView.PortsPage p)` | HANDLING AND DUES, BY KIND: what a tonne is billed, what the kind billed, and the dues it paid the city; the kinds with a berth or a tonne, and the All line. |
| 2731 | 29 | `VBox shipsCard(FreightView.PortsPage p)` | THE SHIPS THAT CALLED: the month's calls by ship class, and what a call carries (UX9: under the table in the panel, beside it wide). |
| 2762 | 7 | `java.util.Map<Ports.Ship, Integer> callsByShip()` | The month's calls by ship class, in the classes' order, those with none left out. |
| 2777 | 12 | `void openMapAtPort()` | "The ships on the map": the land office's map over the window on the city's terminals (the same door the minimap opens, UserInterface .openMapOn()) - the box round every berthed work on the shore, its quay's end inclu... |

### THE BOOKS (UX9, 2026-12-01) (lines 2790-2903)

| line | len | member | says |
|---:|---:|---|---|
| 2819 | 5 | `boolean booksEmpty()` | Whether Infrastructure's books hold nothing: no upkeep, no bill, no fares, no dues. |
| 2826 | 1 | `static String netFigure(double thousands)` | A net as the books write it, the sign in the figure (UX9): "−$1.2M" while it costs the city, "+$40k" while it brings money in. |
| 2829 | 25 | `void booksPage(VBox page)` | The Books page, in both forms (UX9): the money as two bars and the net, and under them the statement, open. |
| 2856 | 47 | `VBox booksStatement(ServicesScreen s, EconomyManager econ)` | The books' lines (UX9): the roads' and lines' upkeep, transit's crews and fares, the ports' dues and upkeep, and the net of all three. |

