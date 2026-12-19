# HistoryScreen.java - 3,372 lines · 138 methods · 31 constants · interface

`ham/citybuildersim/ui/HistoryScreen.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> City History: the city as a shape over time.
> 
> Since 0.7.37 the page is laid out at its own width, in Build's style
> (THE PAGE AT ITS WIDTH): a head with "Write the year book" in it, a strip
> about the city's life - its age, its hard times, what is running now and
> the decisions it has made - then, since UX23 (THE TOPICS), the topics
> grouped down the side with the big chart beside them, a card per line it
> draws, the hard times and decisions in view (each a click that moves the
> chart there), and the month's prices against the world's, folded. The two
> pinned charts, the row of presets and the folded picker went: a topic is a
> preset that fills the chart's own picker, and the chart's controls
> (window, strip, "+ a series", index, full screen) are TimeChart's.
> 
> The chart: one big chart with lines overlaid - one unit on a real
> axis, two on two real axes, a third or a line that would be drawn flat in a
> pane of its own (UX23-C) - with recessions shaded and named, the episodes
> on a lane under it and the player's decisions as flags; a legend that
> carries the real values, presets for the questions a player usually has,
> and the year book written out on request (the page as of 0.7.5 is under THE
> PAGE, REDRAWN; real GDP drawn in layers on a toggle since 0.7.6, under
> GDP IN LAYERS). Since 0.7.23 the charts are TimeCharts - dragged, wheeled
> and ranged like a market chart, with an overview and a full screen - over
> one window of months (THE CHART, REBUILT; FULL SCREEN). The first screen
> split out of UserInterface (2026-09-18), chosen because it is the most
> self-contained: it reads the window's game and root, calls clearMenu()
> and scrolled(), and nothing else in the shell reads it but the rail.
> 
> The text came over exactly as it was inside UserInterface - the two banners,
> THE HISTORY SCREEN and THE RECORD, and everything under them - with the
> shell's members reached through ui. Nothing was rewritten on the way. The
> goods table followed later the same day (it had sat under the shell's THE
> STATEMENT banner); since 0.7.37 it is PRICES THIS MONTH.

**Uses:** [Palette](Palette.md) (155), [Kept](Kept.md) (125), [YearBook](YearBook.md) (56), [HistorySave](HistorySave.md) (47), [TimeChart](TimeChart.md) (32), [Icons](Icons.md) (30), [ChartModel](ChartModel.md) (22), [PriceIndex](PriceIndex.md) (16), [CityCalendar](CityCalendar.md) (14), [DecisionLog](DecisionLog.md) (12), [Formats](Formats.md) (11), [Pieces](Pieces.md) (10), [Good](Good.md) (10), [Currency](Currency.md) (7), [Crime](Crime.md) (6), [FamilyStructure](FamilyStructure.md) (6), [GoodsMarket](GoodsMarket.md) (6), [Equity](Equity.md) (5), [Sector](Sector.md) (5), [Money](Money.md) (4), [UserInterface](UserInterface.md) (3), [Sectors](Sectors.md) (3), [ResearchView](ResearchView.md) (2), [GameFiles](GameFiles.md) (2), [SectorScreen](SectorScreen.md) (2), [MoneyText](MoneyText.md) (1), [LandManager](LandManager.md) (1)

**Used by (17):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [ChartBench](ChartBench.md), [ChartFitBench](ChartFitBench.md), [EconomyPage](EconomyPage.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MapView](MapView.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [TimeChart](TimeChart.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md)

## Sections

| line | section |
|---:|---|
| 100 | THE HISTORY SCREEN |
| 628 | THE RECORD |
| 722 | THE PAGE, REDRAWN (0.7.5) |
| 761 | THE PAGE AT ITS WIDTH (0.7.37) |
| 813 | · SEEDED ONCE, AND THEN LEFT ALONE. |
| 1118 | · the head |
| 1279 | · the strip |
| 1456 | · a chip on this page, and the thing pressed held still (0.7.5) |
| 1565 | THE PINS (0.7.5; gone with UX23's page: mockup 8 draws the lines on the big chart alone) |
| 1628 | GDP IN LAYERS (0.7.6) |
| 1729 | THE BIG CHART (0.7.5) |
| 1736 | THE TOPICS (UX23, mockup 8) |
| 1977 | THE CHART, REBUILT (0.7.23) |
| 2092 | EVERY CHART'S PICKER (UX23-C) |
| 2170 | FULL SCREEN (0.7.23) |
| 2375 | WHAT EACH LINE DID (0.7.37) |
| 2813 | HARD TIMES AND YOUR DECISIONS (0.7.37) |
| 3174 | PRICES THIS MONTH (0.7.37; EVERY GOOD, ON ONE PAGE before) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 66 | `HistoryScreen.EARLIER_GRAPHS` | `"Earlier graphs, not proven this city's"` |  |
| 237 | `HistoryScreen.TO_CHART` | `"chart", TO_HARD_TIMES = "hard times"` | The two places a draw can be asked to scroll to: the row above the big chart, and the hard times' heading. |
| 261 | `HistoryScreen.TRACES` | `withTheCpi(withTheCrime(withTheHouseholds(withTheSectors(withTheMarket(new Tr...` |  |
| 666 | `HistoryScreen.PRESETS` | `{ new Preset("What money costs", "the borrowing rate, the price level, and ho...` |  |
| 975 | `HistoryScreen.FRAME_CHROME` | `160` | The frame's height before it is laid out, for the scroller's first guess at what is left of the stage. |
| 978 | `HistoryScreen.STAGE_REST` | `36` | What the stage keeps under the scroller once the frame is laid out - BankScreen's and Trade's. |
| 981 | `HistoryScreen.SLACK` | `2` | What a canvas leaves unused of the width it is given (0.7.40), so a pixel's rounding never makes it wider than what holds it. |
| 1057 | `HistoryScreen.BOUND_TO_FRAME` | `"history.frame", BOUND_TO_SCROLLER = "history.scroller", FOLLOWS_VIEWPORT = "...` | Keys in a kept scroller's, body's and frame's properties for what is bound to them: the frame the scroller's height reads, the scroller the body's width reads, the viewport listener, the frame's height listener (KH1). |
| 1101 | `HistoryScreen.AT_MONTH_EITHER_SIDE` | `60` | How many months either side of a month the chart is opened on, as a decision's row on this page moves it (five years). |
| 1121 | `HistoryScreen.LEAD_INFO` | `"Every month the city has lived, and what it did.The big chart draws the line...` | The title's (i): the old lead, and how the big chart is read. |
| 1128 | `HistoryScreen.YEAR_BOOK_INFO` | `"Writes the whole run out as plain text - every series the history " + "keeps...` | What "Write the year book" writes (the old SEND THIS RUN TO SOMEBODY paragraph). |
| 1621 | `HistoryScreen.MIN_CHART` | `240` | The narrowest the big chart's canvas is laid, beside the topics. |
| 1661 | `HistoryScreen.LAYERED` | `"realGdp"` | The one line this page can draw in layers. |
| 1664 | `HistoryScreen.LAYERED_LINE` | `Palette.TEXT_HEAD` | What the GDP line is drawn in over the layers: the headings' ink, which no step of the blue ramp is near. |
| 1667 | `HistoryScreen.LAYER_NAMES` | `{ "consumption", "investment", "government", "net exports" }` | What each part is called on the key and in the crosshair, in YearBook.GDP_PARTS' order. |
| 1734 | `HistoryScreen.BIG_CHART` | `380` | How tall the big chart's plot is on the page; the lanes and the overview are under it. |
| 1755 | `HistoryScreen.TOPIC_GROUPS` | `List.of(new TopicGroup("THE ECONOMY", Icons.FINANCES, Palette.MONEY, List.of(...` | The topics in their groups (mockup 8): every one of PRESETS in exactly one, each by its name. |
| 1765 | `HistoryScreen.TOPICS_WIDE` | `200` | The topics' column's width, and so how much of the page the chart gives up. |
| 2104 | `HistoryScreen.BIG_CHART_KEY` | `"history"` | The big chart's key: its setup is kept for the session (ChartModel.setup()). |
| 2107 | `HistoryScreen.CATALOGUE` |  | Every series the picker can put on a chart, in TRACES' order. |
| 2109 | `HistoryScreen.TOPICS` |  | City History's topics, each a preset's lines. |
| 2252 | `HistoryScreen.FULL_PAD_TOP` | `14, FULL_PAD_SIDE = 22, FULL_PAD_BOTTOM = 12` | The full-screen pane's padding: above the chart, beside it on each side, and below it, in pixels; the chart gets the window less these. |
| 2567 | `HistoryScreen.MOVE_MILLIS` | `600` | How long a figure takes to slide to a month's new reading, in milliseconds - the range bar's dot; the figure counts on over SectorScreen's own time. |
| 2596 | `HistoryScreen.AXES_INFO` | `"Lines measured in the same thing are drawn against each other on a real axis...` | PICK WHAT TO DRAW's (i): how the lines share axes. |
| 2831 | `HistoryScreen.HARD_TIMES_SHOWN` | `5` | At most this many hard times are listed in view; the rest are counted, and in the details. |
| 2834 | `HistoryScreen.DECISIONS_SHOWN` | `8` | At most this many decisions are listed in view. |
| 2837 | `HistoryScreen.KINDS` | `{ "recession", "depression", "slump", "epidemic", "financial", "currency", "i...` | The kinds of episode, in the order the details list them. |
| 2840 | `HistoryScreen.KIND_NAMES` | `{ "Recessions", "Depressions", "Slumps", "Epidemics", "Financial crises", "Cu...` | ...and what the details call each, in that order. |
| 3197 | `HistoryScreen.AT_END` | `1e-6` | How near an end of its band a price must be to be AT it - a rounding hair of the band (the market strikes an end exactly). |
| 3200 | `HistoryScreen.BAND_ROOM` | `1.25` | The scale a good's row is drawn on: the band from 0 to 1, and room past its ceiling for the month's trade. |
| 3203 | `HistoryScreen.GOODS_INFO` | `"What a unit costs here this month, against what the world pays for one and "...` | The section's (i). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 67 | `private HistorySave earlierGraphs` |  |
| 68 | `private boolean showingEarlier` |  |
| 69 | `private boolean earlierReadFailed` |  |
| 70 | `private int earlierIndex` |  |
| 133 | `final java.util.LinkedHashSet<String> historyPicked` | What the player has ticked, and how far back they are looking. |
| 140 | `final java.util.LinkedHashSet<String> historyAdded` | The lines the player added from the chart's picker, or put on with a tick, in the order added (UX23): a topic fills the chart with its preset's lines and keeps these; a cross, an untick or "clear all" takes one off. |
| 143 | `boolean historySeeded` | Whether the first-visit preset has been handed over; see showHistoryMenu. |
| 153 | `final ChartModel chartWindow` | The window of months the charts show (0.7.23): the big chart's, which the two small ones follow - dragged, wheeled and ranged by the player, and following the newest month while its right edge is on it (ChartModel). |
| 156 | `final java.util.Set<String> hiddenLines` | The lines the big chart's legend has switched off, by key: still picked and read below, not drawn (0.7.23). |
| 163 | `boolean historyLog` | The big chart on a log scale, when what is picked allows it; see logRefusal(). |
| 172 | `boolean gdpLayers` | Real GDP drawn in layers - consumption, investment and government stacked from zero, the line over them (0.7.6) - on its small chart, and on the big one when it is picked alone. |
| 179 | `final java.util.Set<String> folds` | The folds this page keeps open - the hard times by kind, and every good's price - by name (0.7.37). |
| 186 | `private final java.util.Map<String, Double> shownBefore` | What each pin and each reading card last showed, by "pin:side:key" or "card:key" (0.7.37), so a month landing on the open page counts the figure on from it and slides the range bar's dot (SectorScreen.countUp()). |
| 189 | `private int shownBeforeUnits` | The units the figures in shownBefore were shown in (Kept.units()): a reform since, and they are the old money's, counted up from never (REV-CUR1 delta 7, 12). |
| 192 | `private int drawnMonth` | The game month this page was last drawn at; -1 before its first draw. |
| 195 | `Kept.Pool pool` | The page's kept nodes (Kept; study UP4, KP1): the page is drawn over them on each redraw. |
| 231 | `private final java.util.Map<String, Integer> episodeSeen` | The month each named episode was first listed, by kind and first month (0.7.37): an episode the list did not have at the previous draw is NEW for the month it appears. |
| 232 | `private int episodesSeenAt` |  |
| 235 | `private String scrollTarget` | Where the next draw scrolls the page to - the chart's top, or the hard times - once it is laid out; null: the scroll memory's. |
| 240 | `private javafx.scene.Node chartTop, hardTimesTop` | This draw's nodes a scroll can land on: the row above the big chart and the hard times' heading. |
| 249 | `private double pageWidth` | The page's inside width, as the scroller gives it (0.7.37; GRAPH's 760 until then; read off the viewport, not the page, since 0.7.40): the big chart, the pins and the rows that wrap are drawn at it, and the canvases f... |
| 1172 | `String bookExportSaid` | What the last export did, kept so it survives the redraw - the whole of it in a few lines (bookExportSaid), and its parts for the card. |
| 1173 | `private String bookFolder` |  |
| 1174 | `private final List<String> bookFiles` |  |
| 1459 | `private javafx.scene.control.ScrollPane page` | The page's scroller, kept so a click can be put back where it was after the rebuild. |
| 1462 | `private String pressed` | The chip last pressed, by name, and how far down the window it was; the next rebuild spends it. |
| 1463 | `private double pressedAt` |  |
| 1466 | `private final java.util.Map<String, javafx.scene.Node> named` | This build's chips by name, so the rebuild can find the one that was pressed. |
| 2009 | `private TimeChart bigChart` | The big chart, made once; see the banner. |
| 2012 | `private boolean chartFull` | Whether the big chart has the whole window (0.7.23); see FULL SCREEN. |
| 2187 | `private VBox fullPane` | The pane the chart is laid in over the whole window, and its clock line. |
| 2188 | `private Label fullClock` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 3311 | **type** `final class HistoryScreen implements TimeChart.Source` | City History: the city as a shape over time. |
| 72 | 3 | `private HistorySave displayedHistory()` |  |
| 76 | 11 | `private void changeGraphSource()` |  |
| 89 | 8 | `private Pieces.ActionButton graphSourceButton()` | One cycle visits every retained source and then returns to this city's accepted graphs. |
| 98 | 1 | `HistoryScreen(UserInterface ui)` |  |

### THE HISTORY SCREEN (lines 100-627)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 4 | `void forget()` | A new city or a load: no month has just landed, and nothing of the last city's page is kept. |
| 204 | 20 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no export of its books, no hard times seen, no figure counted from, and the charts back on their range. |
| 259 | 1 | **type** `record Trace(String key, String label, String group, String unit)` | One plottable line: where it comes from and how to read it. |
| 477 | 14 | `static Trace[] withTheCpi(Trace[] fixed)` | Keep every existing trace/key/order; append recorded CPI parts missing from the old catalogue. |
| 493 | 6 | `static String[] basketSeries()` | The existing basket preset keeps its price-level key, then each component in authoritative order. |
| 501 | 9 | `static Trace[] withTheCrime(Trace[] fixed)` | One series per reason for crime, added to CRIME. |
| 512 | 9 | `static Trace[] withTheHouseholds(Trace[] fixed)` | One series per household shape, appended after the sectors. |
| 530 | 11 | `static Trace[] withTheMarket(Trace[] fixed)` | ...and a share price per company, one trace each, generated off the register's own list so a company added there is graphed here without anybody remembering to - and since 0.7.37 its fair value beside it, what the reg... |
| 549 | 11 | `static Trace[] withTheSectors(Trace[] fixed)` | ...and each business's month (0.7.37): its net income after tax and its posts filled, which the history has kept for every sector since 0.7.4 for the Sectors cards' sparklines and the picker never offered (City Histor... |
| 569 | 10 | `static String areaOf(Trace t)` | Which of the four areas a line belongs to, for its colour (0.7.23): money and policy blue, people and services teal, business and trade violet, building and land pink - the picker's groups mapped onto the rail's areas... |
| 581 | 8 | `static String groupArea(String group)` | A picker group's area: what its heading is coloured in. |
| 591 | 18 | `static String groupIcon(String group)` | A picker group's icon, beside its heading (0.7.37): the rail's or Build's for what the group is about. |
| 611 | 5 | `String[] pickedColours()` | Each picked line's colour, in the order picked: its area's, then the others (Palette.lineColours()). |
| 618 | 9 | `String colourOf(String key)` | One picked line's colour, or null if it is not picked. |

### THE RECORD (lines 628-721)

| line | len | member | says |
|---:|---:|---|---|
| 664 | 1 | **type** `record Preset(String name, String blurb, String[] keys)` | A curated set of lines that belong on one chart. |
| 716 | 5 | `static String[] marketKeys()` | Every company's share price, for the market preset. |

### THE PAGE, REDRAWN (0.7.5) (lines 722-760)

### THE PAGE AT ITS WIDTH (0.7.37) (lines 761-1117)

| line | len | member | says |
|---:|---:|---|---|
| 797 | 69 | `void showHistoryMenu()` |  |
| 872 | 101 | `void drawPage(boolean fresh)` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 1015 | 40 | `private void frameOver(VBox frame, VBox body)` | The fixed frame over a scrolling page, at the page's width; the page as tall as what is left under the frame as laid out (BankScreen's), its position kept from the bottom (THE PAGE, REDRAWN), and its width the scrolle... |
| 1061 | 3 | `static double given(double viewport)` | The page's width for a viewport this wide: all of it, from 320 up to PAGE_WIDE. |
| 1069 | 5 | `private void follow(double width)` | The page laid out at a new width (0.7.37, D1): the big chart follows it, without a redraw. |
| 1076 | 11 | `private void scrollTo(javafx.scene.Node target)` | Scrolls the page so `target` is at its top, once laid out (InfrastructureScreen's and Trade's way). |
| 1089 | 5 | `void moveChartTo(double from, double to)` | The chart moved to a stretch of months - an episode's, a decision's - and the page scrolled to it; nothing else changes (D6). |
| 1096 | 3 | `void moveChartTo(YearBook.Episode e)` | ...an episode, with a year either side. |
| 1108 | 9 | `void openAtMonth(int month)` | History opened with the big chart's window centred on a month (Policy's hub: a recent decision opens History at its month): five years either side of it, held inside the data, by ChartModel.setExact(); the lines picke... |

### the head (lines 1118-1278)

| line | len | member | says |
|---:|---:|---|---|
| 1143 | 21 | `HBox head()` | The head: "City History" in the money blue with its (i), and at its right the page's one action, 0.7.34's button (D10) - it sat at the foot of the page under every good. |
| 1181 | 30 | `void writeTheBooks()` | Six files since 0.7.16 - each book's text and its two tables as CSV - all in one folder, so the folder is named once and each book is a line of file names; anything that failed says so on a line of its own. |
| 1217 | 61 | `HBox bookCard()` | The book's result as a card under the head (0.7.37): where it went, a line of file names a book in figures, what could not be written in the red, and a × that puts it away. |

### the strip (lines 1279-1455)

| line | len | member | says |
|---:|---:|---|---|
| 1282 | 1 | **type** `record Cell(String label, String value, String note, String tone, String where, boolean isNew)` | One cell of the strip, as words, so a probe reads them without drawing: its label, figure, note and tone, where its door goes (null: none), and whether it is NEW this month. |
| 1292 | 46 | `List<Cell> stripCells(HistorySave h, List<YearBook.Episode> episodes, List<ChartModel.Flag> flags)` | The strip's four (0.7.37, D3): THE CITY, its age and its record; HARD TIMES, every named episode since founding and how many touch the chart's window; RUNNING NOW, the trouble the history has not closed, the worst fir... |
| 1340 | 27 | `HBox strip(HistorySave h, List<YearBook.Episode> episodes, List<ChartModel.Flag> flags)` | The strip drawn: four limit cells, three of them doors - to the hard times, to what is running on the chart, to the decisions. |
| 1374 | 3 | `static String episodeTone(String kind)` | An episode's verdict colour, red for a crisis and amber for a watch: TimeChart.episodeColour()'s rule (YearBook.isSevere()), here so the strip's words are composed without the chart's class, which a probe without a to... |
| 1379 | 5 | `static String cityAge(int months)` | A city's age in the words a person uses: months under a year, years after. |
| 1386 | 3 | `static String months(int n)` | "1 month", "6 months", "2,213 months". |
| 1391 | 3 | `static boolean touches(YearBook.Episode e, int from, int to)` | Whether an episode touches the months from..to. |
| 1396 | 3 | `static String episodeKey(YearBook.Episode e)` | An episode's name for "new": its kind and its first month, which do not change as it runs. |
| 1406 | 6 | `void noteEpisodes(List<YearBook.Episode> episodes, int month)` | Notes the episodes this draw lists (0.7.37): one not listed before is NEW from the month it is first seen in. |
| 1414 | 4 | `boolean isNew(YearBook.Episode e)` | Whether an episode was first listed this month. |
| 1424 | 9 | `int[] shownIndices(HistorySave h)` | The window's first and last months as indices into the history's axis, {from, to} - what the pins, the readings and the log scale's check fold over (0.7.23; they read historyWindow's last N months before). |
| 1435 | 3 | `Label pickChip(String text, boolean on, Runnable act)` | A chip that is on or off, which is most of the controls on this screen. |
| 1443 | 12 | `Label pickChip(String text, javafx.scene.Node graphic, boolean on, Runnable act)` | ...with a graphic: set where the label is made, so a kept chip handed its own icon again is not stripped of it and given it back (that takes the icon off the scene and puts it on). |

### a chip on this page, and the thing pressed held still (0.7.5) (lines 1456-1564)

| line | len | member | says |
|---:|---:|---|---|
| 1473 | 3 | `Label chip(String name, String text, boolean on, Runnable act)` | A chip on this page: pickChip, remembered by name, and held where it was on the screen when pressed. |
| 1478 | 10 | `Label chip(String name, String text, javafx.scene.Node graphic, boolean on, Runnable act)` | ...with a graphic (the picker's group heads' icons). |
| 1490 | 3 | `Label stillChip(String text, boolean on, String why)` | A chip that only says something: lit or not, no act, and why on hover. |
| 1495 | 6 | `Label stillChip(String text, javafx.scene.Node graphic, boolean on, String why)` | ...with a graphic. |
| 1503 | 3 | `static void tip(javafx.scene.Node node, String text)` | A tooltip on a node: on a kept node (inside a draw) the one it has, its words set; else a new one (Kept.tip). |
| 1508 | 4 | `private static void stopCounting(javafx.scene.Node figure)` | A figure on a kept label that is not counting on this draw has no count-up left running from the last. |
| 1527 | 18 | `private void holdInPlace(javafx.scene.Node node, double wasAt)` | Puts `node` back `wasAt` scene pixels down the window, once the page has been laid out. |
| 1556 | 8 | `List<String> pickedUnits()` | The units of the picked lines, each once, in the order they were picked. |

### THE PINS (0.7.5; gone with UX23's page: mockup 8 draws the lines on the big chart alone) (lines 1565-1627)

| line | len | member | says |
|---:|---:|---|---|
| 1580 | 4 | `static boolean known(String key)` | Whether this page draws a line by that name. |
| 1597 | 14 | `void openOn(String...keys)` | City History opened on these lines - THE ONE DOOR IN (0.7.37, D11): a header tile's click (UserInterface.openHistory(), which marks it an arrival first), the Infrastructure tab's "The road over the years ›", the Gover... |
| 1616 | 3 | `double bigChartWidth()` | The big chart's canvas: the page, less the topics' column and the gap beside it (UX23), its padding and edge (TimeChart's 30) and SLACK, in whole pixels (0.7.40); never under MIN_CHART, so a narrow stage is cut at its... |
| 1624 | 3 | `TimeChart[] charts()` | The charts the page holds, for KeptBench: the big chart alone (the two small pinned ones went with UX23's page; the array is the bench's way to it). |

### GDP IN LAYERS (0.7.6) (lines 1628-1728)

| line | len | member | says |
|---:|---:|---|---|
| 1670 | 3 | `boolean bigInLayers()` | Whether the big chart draws its one line in layers: real GDP picked alone, with the toggle on. |
| 1675 | 11 | `Label layersChip(String where)` | The chip that toggles the layers, on the small chart's head and on the big chart's reading. |
| 1693 | 6 | `TimeChart.Stack gdpStack(HistorySave h, String unit)` | GDP's four parts, a rolling year in founding money each - C, I, G, then NX - as a chart stacks them (0.7.23): C, I and G drawn from zero in the three steps of the ramp, net exports read on the crosshair, in the muted ... |
| 1705 | 23 | `VBox layersKey(double[][] layers, double wide)` | The key under a layered chart - a swatch per layer and one for the line - and the sentence that says how to read the gap. |

### THE BIG CHART (0.7.5) (lines 1729-1735)

### THE TOPICS (UX23, mockup 8) (lines 1736-1976)

| line | len | member | says |
|---:|---:|---|---|
| 1752 | 1 | **type** `record TopicGroup(String name, String icon, String area, List<String> topics)` | One group of the topics down the side: its heading's words, icon and area colour, and the presets in it by name, in the order shown. |
| 1768 | 4 | `static Preset presetNamed(String name)` | The preset with this name, or null. |
| 1774 | 4 | `static Preset presetOf(List<String> keys)` | The preset whose lines are exactly these, in this order (what the chart's own picker's topic chips hand back), or null. |
| 1783 | 10 | `int litTopic()` | The topic the chart is on, as an index into PRESETS, or -1: the one whose lines are all drawn and which draws nothing besides but what the player added. |
| 1798 | 7 | `void showTopic(Preset p)` | A topic pressed (or one of the chart picker's topic chips): its preset's lines, then the lines the player added, in place of what was on the chart. |
| 1807 | 9 | `void toggleLine(String key)` | A line ticked in the chart's picker or taken off by its chip's cross: a line put on is the player's own (kept across topics), a line taken off is gone. |
| 1818 | 12 | `void fillWith(List<String> keys)` | What the chart's own picker's topic chips hand back: a topic pressed, as any preset's lines are, else exactly those lines and the player's own. |
| 1832 | 6 | `void clearAll()` | Every line off the chart, the player's own too. |
| 1840 | 5 | `String chartTitle()` | The chart's heading in words, pure: the topic it is on, or what is on it when it is on none. |
| 1847 | 10 | `String chartBlurb()` | ...and what it says under it: the topic's line, and how many lines of the player's are on it; or how to fill an empty chart. |
| 1862 | 26 | `VBox chartControls(HistorySave h)` | The chart's heading: the topic it is on and its line, the (i) on how lines share axes, and at the right "clear all" and "log". |
| 1893 | 24 | `VBox topics(int hardTimes, int decisions)` | The topics down the side: each group's heading and its presets as rows, the lit one marked, then WHAT HAPPENED's two doors to the lists under the chart (the strip's cells go there too), with how many each holds. |
| 1919 | 6 | `Label topicHead(String name, String svg, String area)` | A group's heading among the topics: its icon in its area's colour, and its name. |
| 1927 | 22 | `HBox topicRow(String name, String why, String count, boolean lit, Runnable act)` | One topic among the side's rows: its name and, at its right, a count when it has one; lit when it is the chart's topic. |
| 1960 | 16 | `String logRefusal(HistorySave h)` | Why the log scale cannot draw what is picked, or null when it can. |

### THE CHART, REBUILT (0.7.23) (lines 1977-2091)

| line | len | member | says |
|---:|---:|---|---|
| 2015 | 56 | `TimeChart bigChart(HistorySave h, List<YearBook.Band> bands, List<YearBook.Episode> episodes, List<ChartModel.Flag> flags)` | The big chart with this redraw's lines, bands, episodes and flags - the flags as its lane draws them (ChartModel.onAxis(), 0.7.37) - at the page's width. |
| 2079 | 7 | `boolean drawsAnIndex(List<String> keys)` | Whether the picked lines include a price index - the level, what people expect it to be, or a part of the basket - whose line answers to the basket's links: the big chart marks them only then (0.7.45; the UI spec's D12). |
| 2088 | 3 | `static TimeChart.Axis axisFor(String unit)` | One value axis: its gridlines in the unit's own words (axisTick()), and from zero when a per cent. |

### EVERY CHART'S PICKER (UX23-C) (lines 2092-2169)

| line | len | member | says |
|---:|---:|---|---|
| 2110 | 8 | `static { ... }` |  |
| 2120 | 1 | `public List<TimeChart.Pick> catalogue()` |  |
| 2123 | 1 | `public List<TimeChart.Topic> topics()` |  |
| 2131 | 6 | `public TimeChart.Line line(String key, String colour, List<Integer> months)` | A series as a line on another screen's chart, aligned to that chart's months by month number (a month the history does not hold is not recorded there), in its own unit's axis: a ruled line, laid by the chart's own-pan... |
| 2139 | 13 | `static TimeChart.Line lineFrom(HistorySave h, Trace t, double[] all, String colour, List<Integer> months, Currency money)` | ...the line itself, from the history's values and its months (static, for ChartCheck). |
| 2154 | 4 | `public String area(String key)` |  |
| 2160 | 3 | `public void openFull(Region pane, Label clock, java.util.function.Consumer<Boolean> leave)` |  |
| 2165 | 4 | `public void closeFull(boolean redraw)` |  |

### FULL SCREEN (0.7.23) (lines 2170-2374)

| line | len | member | says |
|---:|---:|---|---|
| 2195 | 31 | `void setChartFull(boolean on, boolean redraw)` | Gives the big chart the whole window, or takes it back - and redraws the page, unless another screen is about to be drawn instead (the main menu, a rail button: UserInterface.leaveChartFullScreen()). |
| 2231 | 3 | `void leaving()` | The page is going: another screen is being drawn (UserInterface.clearMenu()). |
| 2244 | 6 | `private void fitFull()` | The chart sized to the pane: the whole width, and the plot whatever height the rest leaves - read off the window (0.7.40), which the pane is laid over and nothing in it can move, not off the pane, which a chart a pixe... |
| 2255 | 6 | `static VBox newFullPane()` | The pane the chart is laid in over the whole window: the stage's colour, padded by FULL_PAD_*. |
| 2263 | 5 | `static Label newFullTitle()` | The page's title in the full-screen toolbar. |
| 2270 | 5 | `static Label newFullClock()` | The clock's line in the full-screen toolbar, empty until the screen says the date. |
| 2277 | 6 | `static void fitToWindow(TimeChart chart, double windowW, double windowH)` | The chart sized to a window of this size: the window less the pane's padding, the canvas SLACK short of that (nothing when the window has no room). |
| 2285 | 4 | `private void refreshFullScreen()` | A redraw in full screen: the clock's line, and the chart's size if the window moved. |
| 2304 | 22 | `static String axisTick(String unit, double v, double step, double top)` | One gridline's label: short enough to fit, honest about its unit. |
| 2328 | 4 | `static String groundPriceTick(double a, double step, double top)` | Bare US-dollar ground price on an axis, with cents when the gridlines are finer than a dollar. |
| 2334 | 4 | `static String trim(double a)` | One decimal at most, and none at all when it would read ".0". |
| 2340 | 16 | `static String unitName(String unit, Currency money)` | What the y-axis is measured in, when every line agrees - the rate in this city's own money (0.7.10). |
| 2366 | 8 | `static double plotScale(String unit, double v)` | The stored value, in the units the axis is labelled in. |

### WHAT EACH LINE DID (0.7.37) (lines 2375-2812)

| line | len | member | says |
|---:|---:|---|---|
| 2389 | 4 | **type** `record Span(double first, double last, double lo, double hi, int loAt, int hiAt)` | A line over the window: its first and last recorded values, its low and high and the indices of each; NaN where nothing is recorded. |
| 2391 | 1 | `boolean flat()` _(in HistoryScreen.Span)_ | Whether it never moved over the window. |
| 2395 | 12 | `static Span span(double[] all, int[] shown)` | One series over the window's indices {from, to} (shownIndices()). |
| 2409 | 2 | **type** `record Reading(String key, String label, String latest, String move, String caption, String rangeTip, doubl...` | One reading card, as words and figures (0.7.37): what the probe reads. |
| 2412 | 24 | `Reading reading(HistorySave h, String key, String axis)` |  |
| 2438 | 3 | `String shown(String unit, double v)` | A figure as this page's cards and pins write it: fmtUnit()'s, with a true minus (0.7.37) - the chart's own card keeps fmtUnit()'s. |
| 2448 | 7 | `String moveWords(String unit, double first, double last)` | How far a line moved, as this page writes it (0.7.37, D5): an up or a down arrow and changeText()'s figure without its sign - points for a rate, per cent for a quantity - in neutral ink; a move too small to show in th... |
| 2457 | 29 | `VBox readings(HistorySave h, boolean fresh)` | The section: its head, the cards three across, and the line that says when two lines share a colour. |
| 2494 | 71 | `VBox readingCard(HistorySave h, String key, String colour, String axis, boolean fresh)` | One line's card: its swatch, name and axis (and "layers" for real GDP alone); its figure and its move; its range bar; the caption. |
| 2577 | 17 | `String changeText(String unit, double first, double last)` | How far it moved, in terms the unit deserves. |
| 2601 | 4 | `Trace traceFor(String key)` |  |
| 2624 | 133 | `double[] historyValues(HistorySave h, String key)` | A series, aligned to the month axis, derived ones included. |
| 2759 | 6 | `private static double[] scaled(double[] series, double factor)` | A history series of founding units, in today's: every point times `factor` (the series itself is kept as it was; NaN stays NaN). |
| 2766 | 5 | `double[] minus(double[] a, double[] b)` |  |
| 2773 | 39 | `static String fmtUnit(String unit, double v)` | A value in the units it is actually kept in. |

### HARD TIMES AND YOUR DECISIONS (0.7.37) (lines 2813-3173)

| line | len | member | says |
|---:|---:|---|---|
| 2844 | 8 | `static String hardTimesInfo()` | The section's (i): the rules that name an episode, the year book's own. |
| 2859 | 15 | `List<YearBook.Episode> hardTimesInView(List<YearBook.Episode> episodes, int lastMonth)` | The hard times touching the window, as this page lists them (pure): those still running first, in RUNNING NOW's order, but a chronic one last of all; then those the history closed, the most recently ended first. |
| 2879 | 3 | `static boolean isDecision(DecisionLog.Entry e)` | Whether a flag's entry is a decision of the player's: the flags carry the city's discoveries beside its decisions (R5; ResearchView.FLAG_KIND), and a discovery is not a decision, so every list and count of "your decis... |
| 2884 | 5 | `static int decisionsIn(ChartModel.Flag f)` | How many decisions a flag holds (its discoveries left out: isDecision()). |
| 2895 | 9 | `static List<DecisionLog.Entry> decisionsInView(List<ChartModel.Flag> flags, int from, int to)` | The decisions inside the window, newest first (pure): a founding-month one counts at the history's first month, where its flag stands. |
| 2906 | 4 | `static String spanWords(YearBook.Episode e, int lastMonth)` | "Jun 2192 – May 2197 · 60 months", or "Aug 2199 – now · 6 months" while it runs. |
| 2912 | 3 | `static String worstLine(YearBook.Episode e)` | "real output 13.78% below the year before at Feb 2193": the episode's worst, the year book's words. |
| 2917 | 5 | `String viewWords()` | What the window spans, for an empty list: "these 10 years", "these 18 months", or "the whole history". |
| 2923 | 73 | `VBox hardTimes(HistorySave h, List<YearBook.Episode> episodes, List<ChartModel.Flag> flags)` |  |
| 2998 | 3 | `static String decisionKey(DecisionLog.Entry d)` | A decision's name for its scope: its month, kind and words, which do not change as the log grows (an Entry has no equality of its own). |
| 3003 | 10 | `HBox columnHead(String words, int count)` | A column's head: its words, and how many. |
| 3015 | 6 | `static Label quiet(String text)` | A quiet line: an empty list's words. |
| 3023 | 6 | `Label showAll()` | "show All ›": the whole history in view. |
| 3031 | 10 | `void rowGoes(javafx.scene.layout.Pane row, String tipText, Runnable go)` | A row that moves the chart: the pointer's hand, a ground under it, and the click. |
| 3047 | 26 | `HBox episodeRow(YearBook.Episode e, int lastMonth)` | One hard time: its kind's icon and tag in its colour (the chart's verdict colours, 0.7.23), its name, its span; under it its worst, in the year book's words. |
| 3075 | 17 | `HBox decisionRow(DecisionLog.Entry d)` | One decision: its icon in its flag's area colour, its month, its words - wrapping, never cut; "this month" when it is. |
| 3098 | 13 | `VBox fold(String key, String caption, java.util.function.Supplier<javafx.scene.Node> body)` | A fold on this page (Pieces.details()), its toggle held under the pointer as it opens or closes, a chip's way (D7, D8): the page under it changes length and the scroll memory keeps the bottom. |
| 3113 | 1 | **type** `record KindRow(String kind, String name, int count, int months, List<YearBook.Episode> episodes)` | One kind of episode in the details, as words (pure): its kind, how many, how long all told, and its episodes. |
| 3115 | 10 | `static List<KindRow> kindRows(List<YearBook.Episode> episodes)` |  |
| 3127 | 3 | `static String howLong(int months)` | "42 years" all told, or "9 months" under two years. |
| 3139 | 34 | `javafx.scene.Node byKind(HistorySave h, List<YearBook.Episode> episodes, List<ChartModel.Flag> flags)` | Every named episode since founding, by kind (0.7.37): a row a kind that has happened, its episodes on one scale of the history's months in their colour - each at least two pixels, its name, span and worst on its toolt... |

### PRICES THIS MONTH (0.7.37; EVERY GOOD, ON ONE PAGE before) (lines 3174-3372)

| line | len | member | says |
|---:|---:|---|---|
| 3209 | 3 | `GoodsMarket market(Good g)` | A good's market, or null. |
| 3214 | 4 | `Sector seller(Good g)` | The business that sells a seller-priced good: the sector that makes it, or null. |
| 3220 | 1 | `static String goodPrice(double thousands)` | A good's price, as every page writes one (unitPrice()): "$297.45", "$41.20", "$11,454", "$0.0238". |
| 3223 | 8 | `static String flowWords(GoodsMarket m)` | "imported 54,201", "exported 87,294", both, or null when nothing crossed; a fraction of a unit is "under 1" (a wagon set's worth read "imported 0"). |
| 3233 | 3 | `static String units(double v)` | A count of units that crossed: whole ones grouped, or "under 1". |
| 3238 | 3 | `static String some(int n)` | "1 at", "none at": a count in the summary's words. |
| 3248 | 17 | `String priceSummary()` | The line over the fold (pure): how many goods trade with the world and where in their bands the both-ways ones stand - at what the world charges, between, at what it pays - how many are open at one end, and how many t... |
| 3267 | 11 | `VBox prices()` | The section: its head with the (i), the line of counts, and every good behind "details". |
| 3280 | 1 | **type** `record GoodLine(Good good, String figure, String says, double at, String flow)` | One good as a row of the fold, as words (pure): what the probe reads. |
| 3283 | 30 | `List<GoodLine> goodLines()` | Every good, as the fold draws it: the both-ways goods with their place in the band, the rest with their words. |
| 3323 | 49 | `javafx.scene.Node goodsRows()` | The fold: the goods traded both ways on their bands, the world's floor and ceiling a rule through every row; then those open at one end and those their seller prices, in words. |

