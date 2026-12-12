# RankingsScreen.java - 2,191 lines · 106 methods · 20 constants · interface

`ham/citybuildersim/ui/RankingsScreen.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The Rankings tab: the active city on a board of the real world's nations and city regions (or of the
> nations of its own world), measure by measure, in the money and at the prices the player picked, with the
> sentence that says exactly what is on screen. The screen draws what {@link Rankings} and {@link CityMeasures}
> hand it and computes none of it.
> 
> WHY. Players ask where their city stands, and the answer is only as honest as the money it is in; the
> model (Rankings, LB2's first slice) turns every figure into real 2015 dollars once and shows it in the money
> picked, so this screen's job is to keep the choice in front of the player: four controls, one sentence under
> them, three columns. It builds spec-leaderboards 9 (the screen), 7 (the (i) and the marks) and 3 (the
> sentence, the lock on Prices) and Jerus' calls of 2026-10-21: a rail tab after History with Lucide's trophy in
> money blue (D5), the (i) and a mark on every row (D6), it opens on GDP and the full list (D9), a measure no
> real place publishes ranks only your cities and its real rows are "-" (D10), and the boards are named Real
> world 2025 and Your world (D16).
> 
> LB3 puts the player's other saved cities on the board (Your cities, Your cities at Now / Your age, a row and a drawer of their
> own, Prices open beside them: D2, D3, D5), read off the screen's thread by SavedCities, and the city's rank over the
> years on its card (D12).
> 
> UX23 (mockup 9) draws it in the panel (Frame.NARROW), as one page: the rank card of the measure shown, the pinned measures as rank tiles, who the
> city is ranked among as one switch, and the whole list wide on request ("THE PANEL" below). The three columns are the wide form, drawn where the
> page is wide (the path line's Wide, See the whole list, the main menu's Compare) and in the benches that draw no frame.

**Uses:** [Palette](Palette.md) (243), [Kept](Kept.md) (181), [Rankings](Rankings.md) (150), [WorldMeasures](WorldMeasures.md) (87), [Pieces](Pieces.md) (17), [SavedCities](SavedCities.md) (15), [Nations](Nations.md) (12), [Money](Money.md) (11), [HistoryScreen](HistoryScreen.md) (11), [CityCalendar](CityCalendar.md) (9), [Icons](Icons.md) (7), [PanelPieces](PanelPieces.md) (6), [Settings](Settings.md) (3), [Currency](Currency.md) (3), [UserInterface](UserInterface.md) (2), [Game](Game.md) (2), [MapView](MapView.md) (1), [GameFiles](GameFiles.md) (1), [GameLog](GameLog.md) (1), [Formats](Formats.md) (1), [CityMeasures](CityMeasures.md) (1)

**Used by (4):** [KeptBench](KeptBench.md), [RankingsBench](RankingsBench.md), [SingleEdgesBench](SingleEdgesBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 62 | THE RANKINGS TAB (LB2): THE STATE |
| 156 | THE RANKINGS TAB (LB3): YOUR SAVED CITIES |
| 314 | THE RANKINGS TAB (LB2): THE DOOR AND THE FRAME |
| 504 | THE RANKINGS TAB (LB2): THE HEAD, THE CONTROLS AND THE SENTENCE |
| 645 | THE RANKINGS TAB (LB2): THE (i) |
| 680 | THE RANKINGS TAB (LB2): FIGURES AS WORDS |
| 793 | THE RANKINGS TAB (LB2): THE MEASURES COLUMN |
| 888 | THE RANKINGS TAB (LB2): THE TABLE |
| 1149 | THE RANKINGS TAB (LB2): THE ROWS, DRAWN |
| 1414 | THE RANKINGS TAB (LB2): THE CARD AND THE DRAWER |
| 1538 | · rank over the years (LB3, D12) |
| 1835 | THE PANEL (UX23, mockup 9) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 94 | `RankingsScreen.Filter.ALL` |  |
| 94 | `RankingsScreen.Filter.NATIONS` |  |
| 94 | `RankingsScreen.Filter.CITIES` |  |
| 94 | `RankingsScreen.Filter.YOUR_SIZE` |  |
| 94 | `RankingsScreen.Filter.YOUR_CITIES` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 77 | `RankingsScreen.OPENS_ON` | `"gdp"` | The measure the tab opens on (D9): GDP. |
| 80 | `RankingsScreen.PINNED_AT_FIRST` | `List.of("gdp", "gdp_pp", "growth_real", "people", "unemployment", "inflation")` | The measures pinned the first time the tab opens: the six a player most often asks of a city. |
| 83 | `RankingsScreen.GROUPS` | `Map.of("economy", "Economy", "work", "Work & pay", "prices", "Prices & money"...` | The ten groups of the file, by their key, as the spec's table names them (spec-leaderboards 6). |
| 183 | `RankingsScreen.WORKER` | `MapView.Worker.named("rankings-saved-cities", Thread.MIN_PRIORITY, false)` | The one thread the saved cities are read on, away from the screen; it dies with the window. |
| 326 | `RankingsScreen.FRAME_CHROME` | `210` | The frame's height before it is laid out, for the scroller's first guess at what is left of the stage. |
| 329 | `RankingsScreen.STAGE_REST` | `36` | What the stage keeps under the scroller once the frame is laid out: City History's. |
| 332 | `RankingsScreen.FIRST_WIDTH` | `1100, MEASURES_W = 250, CARD_W = 400, TABLE_MIN = 560, COLUMN_GAP = 16` | The page's width before the scroller says it, and the widths of the columns. |
| 416 | `RankingsScreen.BOUND_TO_FRAME` | `"rankings.frame", BOUND_TO_SCROLLER = "rankings.scroller", FOLLOWS = "ranking...` | The keys in a node's properties for what frameOver() has bound it to or added to it: the scroller's height to the frame, a box's width to the scroller, the scroller's width listener. |
| 843 | `RankingsScreen.PIN_ROOM` | `new javafx.geometry.Insets(0, 2, 0, 4), BROWSE_ROOM = new javafx.geometry.Ins...` | The room round a measure line's pin, and over Browse all: one object each (KP2b). |
| 911 | `RankingsScreen.RANK_W` | `40, KIND_W = 16, OF_W = 84, ASOF_W = 54, VALUE_W = 80, BAR_W = 52, MARK_W = 1...` |  |
| 1168 | `RankingsScreen.ROW_H` | `24, PAD = 8, SPACE = 6` |  |
| 1171 | `RankingsScreen.TILE_ROWS` | `40` | Rows to a canvas: 40 of 24 pixels is under a thousand, well inside any texture. |
| 1176 | `RankingsScreen.Entry.GAP` | `new Entry(null, "", "", false, "", "", "", "", Double.NaN, "")` |  |
| 1183 | `RankingsScreen.RowsPicture.TEXT` | `Color.web(Palette.TEXT), HEAD = Color.web(Palette.TEXT_HEAD), BODY = Color.we...` |  |
| 1189 | `RankingsScreen.RowsPicture.RULER` | `new javafx.scene.text.Text()` | Measures a string against a column; one node, on the FX thread, where the drawing is. |
| 1429 | `RankingsScreen.D_NAME` | `128, D_REAL = 66, D_MARK = 12, D_SOURCE = 66, D_YOURS = 60` | The drawer's columns: the measure, the real figure and its mark and source, Your world's figure and its mark. |
| 1582 | `RankingsScreen.RankLine.H` | `76, SIDE = 36, TOP = 12, BOTTOM = 18, YEAR_GAP = 40` |  |
| 1584 | `RankingsScreen.RankLine.LINE` | `Color.web(Palette.MONEY), FLOOR = Color.web(Palette.EDGE), RANK = Color.web(P...` |  |
| 1856 | `RankingsScreen.TILES_ACROSS` | `3` | How many tiles stand side by side in the panel. |
| 2108 | `RankingsScreen.Track.H` | `10, BAR = 4, MARK = 4` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `final String label` |  |
| 101 | `private final UserInterface ui` |  |
| 104 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP7; study UP4, docs/studies/spec-screens-in-place.md). |
| 122 | `Rankings.Settings settings` | (KP7: the choices are package-private, for KeptBench's hands: what a click on a chip, a line or a row would set.) |
| 123 | `String measure` |  |
| 124 | `boolean aroundYou` |  |
| 125 | `Filter filter` |  |
| 126 | `final Set<String> pinned` |  |
| 127 | `String drawer` |  |
| 128 | `boolean browseAll` |  |
| 130 | `boolean settingsOpen` | The panel's settings (the money, the prices and the rate) open under the line on top (UX23): Change opens them, Done folds them. |
| 132 | `private Rankings.City city` |  |
| 133 | `private Game cityOf` |  |
| 134 | `private String cityNamed` |  |
| 135 | `private int cityMonth` |  |
| 186 | `volatile SavedCities saved` | The saved cities as the last read found them; null until the first read has come back. |
| 188 | `boolean reading` | A read is on WORKER (the FX thread's flag: set when it is handed over, cleared when its answer arrives). |
| 190 | `private boolean readAgain` | A read was asked for while one was on WORKER (an entry, Compare): it starts when that one's answer arrives, so a slot saved meanwhile is not missed. |
| 192 | `boolean atAge` | Your cities at: the saved cities as they were when the active city was as old as it is now (D3), else as last saved. |
| 198 | `private SavedCities onBoardOf` | The saved cities on the board, by the snapshot, the active city's month and Now / Your age they were made for, and the city in play (LB4: a load from a slot leaves the snapshot and the month as they were, and changes ... |
| 199 | `private int onBoardMonth` |  |
| 200 | `private boolean onBoardAtAge` |  |
| 201 | `private SavedCities.Played onBoardPlayed` |  |
| 202 | `private List<Rankings.Saved> onBoard` |  |
| 203 | `private Map<String, Rankings.Saved> onBoardById` |  |
| 204 | `private boolean savedReadable` |  |
| 205 | `private String notAtAge, leftOut` |  |
| 208 | `private List<Rankings.RankPoint> overYears` | The rank over the years, kept for the measure and the conversion it was worked out for; worked out again on entering the tab. |
| 209 | `private String overKey` |  |
| 334 | `private double pageWidth` |  |
| 335 | `private VBox columns, measuresBox, tableBox, cardBox` |  |
| 337 | `private HBox across, pair` | The two rows the columns go across in (KP7): made at every draw and kept, empty when not in use, so a width that moves moves the boxes between them and makes no node. |
| 1192 | `private List<Entry> entries` | What it draws now, told by set() (KP7: a picture is kept and told its figures, not made again for them). |
| 1193 | `private boolean signed` |  |
| 1194 | `private String open` |  |
| 1195 | `private final List<Canvas> tiles` |  |
| 1196 | `private final Region hover` |  |
| 1203 | `private double pointerSceneY` | Where the pointer was last over the rows, in the scene (NaN when it is not over them), so that the row it is over is worked out from where it is and not from a place in the picture: the page scrolls under a still poin... |
| 1204 | `private final javafx.scene.text.Font words` |  |
| 1209 | `private double nameX, nameW, ofX, asOfX, valueX, barX, markX` | The columns' left edges and the name's room, laid from the right at the width drawn. |
| 1580 | `final List<Word> drawnWords` |  |
| 1588 | `private List<Rankings.RankPoint> points` | The points it draws now, told by set() (KP7: a picture is kept and told its figures). |
| 1589 | `private final Canvas canvas` |  |
| 1590 | `private final javafx.scene.text.Font ranks` |  |
| 2110 | `private final Region bar` |  |
| 2111 | `private int rank, of` |  |
| 2112 | `private boolean graded` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 2132 | **type** `final class RankingsScreen` | The Rankings tab: the active city on a board of the real world's nations and city regions (or of the nations of its own world), measure by measure, in the money and at the prices the player picked, with the sentence t... |

### THE RANKINGS TAB (LB2): THE STATE (lines 62-155)

| line | len | member | says |
|---:|---:|---|---|
| 93 | 7 | **type** `enum Filter` | The lists the filter chips keep; the city's own row stays in each, so the player is always on the board they are looking at. |
| 98 | 1 | `Filter(String label)` _(in RankingsScreen.Filter)_ |  |
| 107 | 13 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 137 | 1 | `RankingsScreen(UserInterface ui)` |  |
| 140 | 11 | `private Rankings.City cityNow()` | The active city at its month: made again only when the game, the city or the month is not the one it was made for. |
| 152 | 3 | `private void with(Rankings.Board board, Rankings.Money money, Rankings.Prices prices, Rankings.Convert convert)` |  |

### THE RANKINGS TAB (LB3): YOUR SAVED CITIES (lines 156-313)

| line | len | member | says |
|---:|---:|---|---|
| 212 | 20 | `void readSaved()` | Starts a read of the saved cities on WORKER, or, with one in flight, queues one more for when it is back; the answer redraws the tab if it is still on screen. |
| 234 | 10 | `private void arrived(SavedCities answer, boolean hadOne)` | A read's answer, on the FX thread: kept, and the tab drawn again if it is on screen and the answer is news. |
| 249 | 31 | `private void placeSaved(Rankings.City now)` | The saved cities on the board for the active city's month, and the lines under the table about the ones that are not: made again only when the snapshot, the month or Now / Your age is not what they were made for. |
| 282 | 19 | `private static String leftOutLine(SavedCities.LeftOut left)` | The quiet line about the saves the board left out: "2 saved cities from older builds are left out."; null when none was. |
| 306 | 7 | `void openSaved()` | The door in from the main menu's Compare (D5): the tab on the Your cities filter, the board and the money as the player had them. |

### THE RANKINGS TAB (LB2): THE DOOR AND THE FRAME (lines 314-503)

| line | len | member | says |
|---:|---:|---|---|
| 339 | 11 | `void showRankingsMenu()` |  |
| 357 | 41 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 403 | 5 | `void openOn(String placeId)` | The nation's card on the map is the door in (spec-leaderboards 9, "All its measures"): the tab opens on Real world 2025 with that place's drawer open, the measure kept. |
| 410 | 4 | `void openOn(String measureKey, String placeId)` | The goal card's door in (FG1, ui.GoalCard): openOn() at a measure of the file, the region to pass open; a key the file does not know keeps the measure. |
| 419 | 32 | `private void frameOver(VBox frame, VBox body)` | The fixed frame over a scrolling page, at the page's width; the page as tall as what is left under the frame (City History's frameOver). |
| 453 | 3 | `private static double given(double viewport)` | The page's width for a viewport this wide: all of it, from 320 up to PAGE_WIDE. |
| 458 | 5 | `private void follow(double width)` | The page laid out at a new width, without a redraw: the columns go side by side, or stack. |
| 469 | 28 | `private void arrange(double inner)` | The three columns for a page this wide: side by side from MEASURES_W + TABLE_MIN + CARD_W and the gaps; below that the card goes over the other two (it is the answer, and a player on a small window should not have to ... |
| 498 | 5 | `private static void width(Region box, double w)` |  |

### THE RANKINGS TAB (LB2): THE HEAD, THE CONTROLS AND THE SENTENCE (lines 504-644)

| line | len | member | says |
|---:|---:|---|---|
| 525 | 7 | `private Node head(WorldMeasures wm, Rankings.City now)` |  |
| 534 | 9 | `private HBox boardStrip(boolean haveNations)` | The board's two chips (Real world 2025 \| Your world): the wide page's first control, and the panel's one switch for who the city is ranked among. |
| 544 | 3 | `private Node controls(Rankings.City now, WorldMeasures.Measure m, boolean haveNations)` |  |
| 549 | 36 | `private Node controls(Rankings.City now, WorldMeasures.Measure m, boolean haveNations, boolean withBoard)` | ...without the board where `withBoard` is false: the panel's settings (UX23) keep it as the one switch under the tiles. |
| 591 | 3 | `private HBox strip(String[] names, String current, Consumer<Integer> pick)` | A strip of chips that hands the pick's index back and draws the page again. |
| 599 | 19 | `private HBox strip(String[] names, String current, java.util.function.Predicate<String> spent, Consumer<Integer> pick)` | ...with the chips `spent` names greyed where they are made (KP2b: Pieces.chipStripSaying's spent look, whole, in the one write; a style set on top of the chip's was two writes at each draw, and the first of them took ... |
| 623 | 3 | `private static void grey(HBox strip, int index, String why)` | A chip greyed (strip() made it so: the spent look, its mark kept if it is the one chosen, and a click that does nothing) says why in its tooltip. |
| 627 | 7 | `private static HBox control(String name, HBox strip)` |  |
| 636 | 8 | `private Node sentenceLine(Rankings.City now, WorldMeasures.Measure m, Nations nations)` | The sentence under the controls (spec-leaderboards 3: "the most important piece of the UI"), at body size in the head's ink. |

### THE RANKINGS TAB (LB2): THE (i) (lines 645-679)

| line | len | member | says |
|---:|---:|---|---|
| 654 | 11 | `private String info(WorldMeasures wm)` |  |
| 666 | 1 | `private static String count(int n)` |  |
| 669 | 4 | `private static String mark(WorldMeasures wm, int mark)` | A mark as the file writes it: its symbol and its name. |
| 675 | 4 | `private static String glyph(WorldMeasures wm, int mark)` | A row's mark: the symbol alone, nothing for the city (mark 0). |

### THE RANKINGS TAB (LB2): FIGURES AS WORDS (lines 680-792)

| line | len | member | says |
|---:|---:|---|---|
| 691 | 3 | `private String symbol()` |  |
| 696 | 9 | `private String figure(WorldMeasures.Measure m, double v)` | A measure's figure as the screen writes it; "—" where there is none. |
| 707 | 20 | `static String plain(String unit, double v)` | A figure that is not money, by its unit: a percent to a place, a ratio to two, anything else abbreviated from a million. |
| 729 | 3 | `private String unitText(WorldMeasures.Measure m)` | A measure's unit as the screen names it: the money picked in place of "US$". |
| 733 | 7 | `private static String arrowWords(WorldMeasures.Measure m)` |  |
| 742 | 5 | `private String withUnit(WorldMeasures.Measure m, double v)` | A figure with its unit after it, as a sentence wants it: "US$30.8T", "12.3% of GDP", "78.4 years". |
| 749 | 5 | `String gapText(WorldMeasures.Measure m, double gap)` | A gap between two figures of a measure: money as money, a percent in points, any other figure with its unit. |
| 755 | 3 | `private static String up(String s)` |  |
| 759 | 5 | `private static Label words(String text, int size, String colour)` |  |
| 765 | 3 | `private static Label wrapped(String text, int size, String colour)` |  |
| 770 | 8 | `private static Label wrapped(String text, String style)` | ...in a style of the caller's own (KP7: set once, whole, so that a label wanting more than the words' look builds it in one go). |
| 780 | 5 | `private static VBox panel(double spacing)` | A column's block: the panel ground, padded. |
| 787 | 5 | `private static Label caption(String text)` | A small heading inside a column. |

### THE RANKINGS TAB (LB2): THE MEASURES COLUMN (lines 793-887)

| line | len | member | says |
|---:|---:|---|---|
| 803 | 35 | `private VBox measuresColumn(WorldMeasures wm, WorldMeasures.Measure shown)` |  |
| 845 | 42 | `private Node measureLine(WorldMeasures.Measure p, WorldMeasures.Measure shown, boolean yourWorldBoard)` |  |

### THE RANKINGS TAB (LB2): THE TABLE (lines 888-1148)

| line | len | member | says |
|---:|---:|---|---|
| 913 | 46 | `private VBox tableColumn(WorldMeasures wm, Rankings.City now, Rankings.Table t, WorldMeasures.Measure m)` |  |
| 961 | 15 | `private List<Rankings.Row> filtered(Rankings.Table t)` | The rows a filter keeps: a kind's, the city's own among them (the saved cities are in Your cities and not in Nations or Cities: they are not the real world's places). |
| 978 | 11 | `private void savedNotes(VBox box)` | The quiet lines under the rows about the saved cities: the ones that stopped short of the active city's age, and the saves the board left out. |
| 991 | 5 | `private static Rankings.Table listOf(Rankings.Table t, List<Rankings.Row> rows)` | The board's table cut to a list of its rows, for Rankings.around(): the city's place in it found again. |
| 998 | 28 | `private Node filters(Rankings.Table t, Rankings.City now)` | The filter chips with the number of places each keeps, and Full list \| Around you beside them. |
| 1028 | 8 | `private Node ageControl(Rankings.City now)` | Your cities at: Now \| Your age (D3), beside the Your cities chip; shown only when a saved city is readable. |
| 1037 | 37 | `private void rows(VBox box, WorldMeasures wm, Rankings.City now, WorldMeasures.Measure m, List<Rankings.Row> list, List<Ranking...` |  |
| 1076 | 11 | `private Entry entry(WorldMeasures wm, Rankings.City now, WorldMeasures.Measure m, Rankings.Row r, double largest)` | One row of the table as the picture draws it: the figures already written. |
| 1088 | 8 | `private static String kindIcon(Rankings.Kind kind)` |  |
| 1097 | 19 | `private Node header()` |  |
| 1118 | 9 | `private static Label fixed(String text, double w, Pos at, String style)` | A label of one width, its text clipped to it. |
| 1129 | 3 | `private static Label fixedMaybe(String role, String text, double w, Pos at, String style)` | ...for a cell whose words may be none: one scope while there are words, another while there are not (KP7: an emptied label keeps the height of the words it had). |
| 1134 | 14 | `private Node legend(WorldMeasures wm, Rankings.Table t)` | The legend under the table: the marks, each a few words, and how many of the figures are the game's own estimates. |

### THE RANKINGS TAB (LB2): THE ROWS, DRAWN (lines 1149-1413)

| line | len | member | says |
|---:|---:|---|---|
| 1174 | 6 | **type** `private record Entry(String id, String rank, String kindIcon, boolean you, String name, String of, String a...` | A row of the table as the picture draws it, its figures already written; GAP stands for the rows a list skips. |
| 1178 | 1 | `boolean gap()` _(in RankingsScreen.Entry)_ |  |
| 1181 | 232 | **type** `private static final class RowsPicture extends Pane` |  |
| 1216 | 16 | `RowsPicture()` _(in RankingsScreen.RowsPicture)_ | The hover's region, the hand, and the width and scroll listeners, made once in the picture's life; the rows come with set(). |
| 1237 | 49 | `void set(List<Entry> entries, boolean signed, Consumer<String> pick, String open)` _(in RankingsScreen.RowsPicture)_ | The rows it draws now, and what a click on one does. |
| 1288 | 5 | `private void lightUnderPointer()` _(in RankingsScreen.RowsPicture)_ | The row the pointer is over now lit, from where it last was in the scene (the rows may have moved since), and none when it is not over them. |
| 1294 | 4 | `private Entry rowAt(double y)` _(in RankingsScreen.RowsPicture)_ |  |
| 1300 | 6 | `private void lightRowAt(double y)` _(in RankingsScreen.RowsPicture)_ | The row under the pointer lit, unless it is the city's or the open one, which are raised already. |
| 1307 | 19 | `private void draw(double w)` _(in RankingsScreen.RowsPicture)_ |  |
| 1327 | 67 | `private void paint(GraphicsContext gc, Entry e, double y, double w)` _(in RankingsScreen.RowsPicture)_ |  |
| 1396 | 10 | `private static String fit(String text, javafx.scene.text.Font font, double room)` _(in RankingsScreen.RowsPicture)_ | A string cut to a column's room with an ellipsis, measured in the font it is drawn in. |
| 1407 | 5 | `private static double widthOf(String text, javafx.scene.text.Font font)` _(in RankingsScreen.RowsPicture)_ |  |

### THE RANKINGS TAB (LB2): THE CARD AND THE DRAWER (lines 1414-1537)

| line | len | member | says |
|---:|---:|---|---|
| 1431 | 10 | `private VBox cardColumn(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table t, WorldMeasures.Measure m)` |  |
| 1442 | 5 | `private static VBox raised()` |  |
| 1448 | 37 | `private Node rankCard(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table t, WorldMeasures.Measure m)` |  |
| 1487 | 25 | `private Node neighbour(String which, Rankings.Row r, WorldMeasures.Measure m, String none)` | The place above or below the city: what it is, its name and its figure; a click opens its drawer. |
| 1514 | 23 | `private Node pinnedRank(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table shownTable, WorldMeasures.Measure p)` | The city's rank on a pinned measure, "5 of 259", on the board and the money shown; a click shows that measure. |

### rank over the years (LB3, D12) (lines 1538-1834)

| line | len | member | says |
|---:|---:|---|---|
| 1546 | 28 | `private Node rankOverYears(WorldMeasures wm, Rankings.City now, WorldMeasures.Measure m)` | The city's rank on the measure shown at each December of its history, against Real world 2025 (which holds still, so the line moves only because the city did): one point a December, rank 1 at the top, the years along ... |
| 1576 | 104 | **type** `static final class RankLine extends Pane` | The rank over the years drawn on one canvas: no nodes to the point, and it draws again when its width moves. |
| 1579 | 1 | **type** `record Word(String text, double dot, double x, double width)` _(in RankingsScreen.RankLine)_ | An endpoint rank as the canvas drew it, read by the edge harness. |
| 1593 | 9 | `RankLine()` _(in RankingsScreen.RankLine)_ | The canvas and the width listener, made once in the picture's life; the points come with set(). |
| 1604 | 5 | `void set(List<Rankings.RankPoint> points)` _(in RankingsScreen.RankLine)_ | The points it draws now: painted again only when they are not the ones it was told last. |
| 1610 | 62 | `private void draw(double w)` _(in RankingsScreen.RankLine)_ |  |
| 1673 | 6 | `private Word rankWord(int rank, double dot, double at, boolean right)` _(in RankingsScreen.RankLine)_ |  |
| 1681 | 67 | `private Node drawerCard(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table t)` |  |
| 1750 | 9 | `private String placeName(WorldMeasures wm, Rankings.City now, Rankings.Table t)` | A place's name: the city's, a saved city's, the file's, or the row's on the board (a nation of the game's world the file does not know). |
| 1761 | 52 | `private Node drawerLine(WorldMeasures wm, Rankings.City owner, Rankings.Line line)` | One measure in the drawer; owner is the city whose figure it is (the active city or a saved one: its own words for how it was worked out), null for a place of the file. |
| 1815 | 10 | `private static String sourceName(WorldMeasures wm, String id)` | A source's name in a few words: the game's world and the city by what they are, a published source by its name up to the first comma. |
| 1827 | 7 | `private static String sourceFull(WorldMeasures wm, String id)` | ...and in full, for the tooltip: its name and its licence. |

### THE PANEL (UX23, mockup 9) (lines 1835-2191)

| line | len | member | says |
|---:|---:|---|---|
| 1862 | 4 | **type** `record CardSays(String key, String name, String unit, int rank, int of, String figure, Rankings.Row above, ...` | What the card says of the city on one measure, from the board's table: its rank and the count of places ranked (rank 0, and the reason in `why`, where the board holds no place for the city), the places beside it (null... |
| 1864 | 1 | `boolean placed()` _(in RankingsScreen.CardSays)_ |  |
| 1868 | 1 | **type** `record TileSays(String key, String name, int rank, int of, boolean graded, String why)` | A pinned measure's tile: its place of the count, 0 and the reason in `why` where the board holds none; `graded` where first is better than last. |
| 1871 | 11 | `CardSays cardSays(WorldMeasures.Measure m, Rankings.City now, Rankings.Table t)` | What the card says of the city on `m`, from its table `t`. |
| 1884 | 8 | `TileSays tileSays(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table shown, WorldMeasures.Measure p)` | What the tile of a pinned measure says: the city's place on it, on the board and in the money shown (`shown` is the table of the measure on the card). |
| 1894 | 5 | `CardSays card()` | The card as the page on show says it (RankingsBench): the measure shown, on the board and in the money picked. |
| 1901 | 12 | `List<TileSays> tiles()` | The pinned measures' tiles as the page on show says them, in the order they are pinned (RankingsBench). |
| 1915 | 1 | `static String nameOf(String name)` | A measure's name as a tile and a list line write it (RankingsBench). |
| 1917 | 4 | `private void drawPanel(WorldMeasures wm, Nations nations, Rankings.City now, WorldMeasures.Measure m, Rankings.Table t)` |  |
| 1922 | 20 | `private void drawPanelIn(WorldMeasures wm, Nations nations, Rankings.City now, WorldMeasures.Measure m, Rankings.Table t)` |  |
| 1944 | 20 | `private Node settingsLine(Rankings.City now, WorldMeasures.Measure m, Nations nations)` | The line on top: the model's sentence of what is on screen (the money, the prices, the rate, the board), and Change beside it. |
| 1966 | 5 | `private Node settingsFold(Rankings.City now, WorldMeasures.Measure m, boolean haveNations)` | The settings Change opens: the money, the prices and the rate (the board is the switch under the tiles). |
| 1973 | 41 | `private Node panelCard(WorldMeasures wm, Rankings.City now, Rankings.Table t, WorldMeasures.Measure m)` | The card: what the city stands at on the measure shown, the places either side, and its rank over the years. |
| 2016 | 22 | `private Node placeLine(Rankings.Row r, WorldMeasures.Measure m, boolean you)` | One place on the card: its rank, the pictogram of its kind, its name and its figure; the city's own is lit, and a click on any opens its drawer. |
| 2040 | 31 | `private Node tiles(WorldMeasures wm, Nations nations, Rankings.City now, Rankings.Table t)` | The pinned measures as rank tiles, and the line under them that opens the rest. |
| 2073 | 31 | `private Node tile(TileSays says, boolean lit)` | A rank tile: the measure's name, the city's place of the count, and the track from first to last; pressed, it is the measure the card shows. |
| 2106 | 42 | **type** `private static final class Track extends Region` | A place from first to last on a short track: a bar, graded from good to bad where first is better than last, and a mark where the rank falls between 1 and the count. |
| 2114 | 9 | `Track()` _(in RankingsScreen.Track)_ |  |
| 2124 | 5 | `private static String look(boolean graded)` _(in RankingsScreen.Track)_ |  |
| 2131 | 8 | `void set(int rank, int of, boolean graded)` _(in RankingsScreen.Track)_ | The place told: laid out again only where it is not the one drawn. |
| 2140 | 7 | `protected void layoutChildren()` _(in RankingsScreen.Track)_ |  |
| 2150 | 11 | `private Node browseList(WorldMeasures wm, WorldMeasures.Measure shown)` | Browse: every measure of the file by its group, each a line that shows it on the card and pins or unpins it (today's list, whole). |
| 2163 | 7 | `private Node among(boolean haveNations)` | Who the city is ranked among: one switch, the board's two. |
| 2172 | 19 | `private Node wholeList(Rankings.Table t)` | The world's list, wide on request: the path line's Wide, from a line of its own. |

