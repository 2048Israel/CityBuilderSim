# BottomConsole.java - 1,621 lines · 98 methods · 41 constants · interface

`ham/citybuildersim/ui/BottomConsole.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The map's crowned bottom console (UX14): two independent wings and one fold handle.
> WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
> orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.
> UX27 drew it to UX14's mock-01 (Jerus, 2026-12-03: "needs a polish, and clean buttons"): as shipped its doors were
> flat words cut off by the window's foot, its figures 8 px and packed into half a wing, its knob a bare glyph.

**Uses:** [Kept](Kept.md) (125), [Palette](Palette.md) (93), [Icons](Icons.md) (24), [BuildAdvice](BuildAdvice.md) (16), [BuildingsTemplate](BuildingsTemplate.md) (16), [Money](Money.md) (15), [TimeChart](TimeChart.md) (12), [Frame](Frame.md) (9), [BuildTiles](BuildTiles.md) (7), [Game](Game.md) (7), [Pieces](Pieces.md) (7), [UserInterface](UserInterface.md) (5), [FirstHour](FirstHour.md) (5), [BuildPanel](BuildPanel.md) (5), [Debt](Debt.md) (4), [MapBuildings](MapBuildings.md) (4), [CityNeeds](CityNeeds.md) (3), [MapView](MapView.md) (3), [FinancesScreen](FinancesScreen.md) (3), [CityCalendar](CityCalendar.md) (3), [BookDesk](BookDesk.md) (3), [CapChips](CapChips.md) (2), [BuildScreen](BuildScreen.md) (2), [BuildingLook](BuildingLook.md) (2), [FinanceFigures](FinanceFigures.md) (2), [SummaryScreen](SummaryScreen.md) (1), [BuildCard](BuildCard.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingType](BuildingType.md) (1), [FinanceSheets](FinanceSheets.md) (1)... and 1 more

**Used by (8):** [ConsoleBench](ConsoleBench.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FirstHourBench](FirstHourBench.md), [Frame](Frame.md), [PageDock](PageDock.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md)

## Sections

| line | section |
|---:|---|
| 542 | · the wings |
| 1220 | · the cards over the map |
| 1365 | · the console's one button: one height, one radius, one icon size, lit under the pointer and deeper pressed |
| 1504 | · UX27: nothing on or past an edge |

## Enum constants

| line | constant | says |
|---:|---|---|
| 105 | `BottomConsole.Look.PLAIN` |  |
| 105 | `BottomConsole.Look.MONEY` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `BottomConsole.CROWN` | `110, END = 82, SHARE =.60, KNOB = 36` | The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). |
| 46 | `BottomConsole.FOLD_WIDTH` | `168, FOLD_TALL = 44` | Folded, the shell is a small half-disc this wide and tall, holding the knob and the two wings' icons (UX14's mock-02). |
| 48 | `BottomConsole.FOLD_DROP` | `10, FOLD_ICON = 16` | ...its two icons' row this far under the cap's top, and the icons this size, PAD under its shoulders (UX27). |
| 50 | `BottomConsole.INSET` | `56` | The wings stand this far in from the shell's ends, clear of its round shoulders (UX14's mock-01). |
| 52 | `BottomConsole.SEAM` | `30` | ...and this far either side of the seam under the knob. |
| 57 | `BottomConsole.PAD` | `8` | No word or door stands nearer than this to the shell's outline, its foot or a card's edge (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is unprofessional"); pastInset() finds any ... |
| 59 | `BottomConsole.WING_TOP` | `30` | The wings' top in the shell: the shoulders' edge is at about 21 px where a head starts, HEAD_EASE in, and PAD under it. |
| 64 | `BottomConsole.WING_TALL` | `CROWN - WING_TOP - PAD` | ...so the wings' height above PAD of foot: a 12 px head, then the tiles and their names, or the figures and the doors, in 70-71 px with 1-2 to spare, for at 125% and 150% a screen rounds each line up to its pixels (a ... |
| 66 | `BottomConsole.HEAD_EASE` | `30` | A wing's head stands this far in from the wing's outer end, where the shoulder curves down to PAD over its words. |
| 68 | `BottomConsole.SIDE` | `16, ABOVE = 12` | Space beside the panel and zoom, and between the shell and a card. |
| 70 | `BottomConsole.CARD_HEIGHT` | `474` | Cards take their content's height, up to this much, leaving the map around a short list. |
| 72 | `BottomConsole.TILE` | `32, TILE_WIDTH = 70` | A quick-build tile's square, and the width the tile takes with its name: one size for every tile (UX27). |
| 74 | `BottomConsole.MORE_WIDTH` | `TILE_WIDTH - 16` | More ›'s tile, narrower than a pick's: its name is one short word. |
| 76 | `BottomConsole.DIVIDER_SIDE` | `8` | The divider between the advice and YOUR LAST: a hairline with this much room either side, so the row gives it 1 + 2 x this. |
| 78 | `BottomConsole.NAME_TALL` | `23` | A tile's name: two lines of 9.5 px, whole (twoLines drops a generic last word before it would cut one). |
| 80 | `BottomConsole.BUTTON_TALL` | `20, BUTTON_ICON = 13` | Every console button is this tall, and its icon this size: one size, one shape, one icon style (UX27). |
| 82 | `BottomConsole.CAPTION_TALL` | `12, CHOOSER = 16` | A wing's caption line, where the wing's chooser stands at CHOOSER square. |
| 87 | `BottomConsole.FIGURE_TALL` | `34` | A figure's block, and its lines' baselines in it: the caption, the figure, its note (UX27). |
| 88 | `BottomConsole.FIGURE_LINES` | `{ 7, 21, 31.5 }` |  |
| 90 | `BottomConsole.GAUGE_TALL` | `56` | ...and a gauge's: the caption, the gauge's foot, the figure, its note. |
| 91 | `BottomConsole.GAUGE_LINES` | `{ 7, 31, 43.5, 54 }` |  |
| 93 | `BottomConsole.CELL_PAD` | `18, FIRST_PAD = 8` | A figure's cell: its words' width and this much padding and hairline beside them, the first only its right padding. |
| 95 | `BottomConsole.BUYBACK_MIN_WIDTH` | `240` | The buyback door appears when the money wing has this much width. |
| 97 | `BottomConsole.ROLLOVER_MIN_WIDTH` | `340` | The rollover door appears when the money wing has this much width. |
| 99 | `BottomConsole.INFLATION_SPAN` | `.10` | The inflation gauge spans this many rate points on either side of the player's target. |
| 101 | `BottomConsole.UNEMPLOYMENT_MAX` | `.30` | The unemployment gauge reaches its full arc at this share of the labour force. |
| 103 | `BottomConsole.RATE_MAX` | `.15` | The borrowing and policy-rate gauges reach their full arcs at this yearly rate. |
| 106 | `BottomConsole.LOOK` | `"console.look"` |  |
| 108 | `BottomConsole.BARE` | `"console.bare"` | A button bare at rest (a fold icon): its icon, not its pointer's ground, is what must keep PAD clear. |
| 110 | `BottomConsole.LINE` | `.42` | The border's opacity: the accent's line along the shell and around a card, a quiet one. |
| 616 | `BottomConsole.DEBTS` | `"debts: "` | What the console's debt link says ahead of how many the city owes (TOUR1: it said "the book: 2 pieces"): "debts: 2". |
| 619 | `BottomConsole.NO_DEBTS` | `"no debts"` | ...and what it says while the city owes none (TOUR1: it said "no city paper"). |
| 622 | `BottomConsole.OWED_NOTE` | `"to repay"` | What the OWED figure's note says under the sum (TOUR1: "at face"; the full pages keep theirs): the sum is what is to be repaid. |
| 819 | `BottomConsole.ADVICE_HEAD` | `"THE ADVICE", LAST_HEAD = "YOUR LAST"` | The two groups' captions. |
| 822 | `BottomConsole.NEXT_WIDTH` | `3 * TILE_WIDTH` | The advice's next step (FirstHour.next) is broken into lines this wide under its caption, about three tiles, less where the row's room is short (nextFloor() is the least). |
| 825 | `BottomConsole.NEXT_LINES` | `4` | The most lines the next step takes under the caption: what the wing holds at 9.5 px (WING_TALL less the caption's line and its gap), so the words stand whole in the console. |
| 828 | `BottomConsole.NEXT_ARROW` | `"\u00A0›"` | What ends the next step's words, the link's arrow, held to the word before it so a line never begins with it. |
| 1093 | `BottomConsole.JOINS` | `Set.of("&", "and", "of", "for", "with", "-", "+", "/")` | The words a shortened name does not end on. |
| 1110 | `BottomConsole.GENERIC` | `Set.of("Centre", "Center", "Station", "Plant", "Service", "Services", "Office...` | The words a building's name can lose and still be read as the same kind: what it is, not what sort of building it is. |
| 1473 | `BottomConsole.CHOOSE` | `"Choose this wing and its figures"` | The chooser's words, which its tip and its accessible text say. |
| 1476 | `BottomConsole.CLOSE` | `"Close onto the map"` | A card's close, which its tip and its accessible text say. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 118 | `private final UserInterface ui` |  |
| 119 | `private final Frame frame` |  |
| 120 | `final Pane box` |  |
| 121 | `final Pane shell` |  |
| 122 | `private final SVGPath outline` |  |
| 124 | `private final SVGPath edge` | The border along the crowned edge, a faint band inside it, and the shell's own shape that keeps the band inside (UX27). |
| 125 | `private final Region seam` |  |
| 126 | `final HBox wings` |  |
| 128 | `final HBox foldIcons` | Folded, the two wings' icons either side of the knob; a click on either unfolds the console, as the knob's does. |
| 129 | `final StackPane knob` |  |
| 130 | `final VBox card` |  |
| 131 | `final ScrollPane scroll` |  |
| 132 | `final Kept.Pool pool` |  |
| 133 | `final CapChips rollover` |  |
| 134 | `boolean folded` |  |
| 135 | `private boolean on, panel` |  |
| 136 | `private double available, lastWidth` |  |
| 137 | `private String surface` |  |
| 139 | `private String cardSurface` | The card laid out last: rebuilding its pool is not a new card's arrival. |
| 140 | `private javafx.scene.Scene arrivalScene` |  |
| 141 | `private Runnable arrivalPulse` |  |
| 142 | `private long arrivalGeneration` |  |
| 143 | `private boolean arrivalTaken, arrivalWriting` |  |
| 144 | `private Kept.Places arrivalPlace` |  |
| 145 | `private double arrivalBarValue` |  |
| 146 | `private List<CityNeeds.Need> needs` |  |
| 147 | `private List<BuildAdvice.Suggestion> advice` |  |
| 148 | `private double adviceInvoice` |  |
| 149 | `private boolean buildsRead` |  |
| 150 | `private final Map<String, BuildTiles.Page> tiles` |  |
| 152 | `private List<BuildingsTemplate> adviceAs` | DrawnEdgeCheck's fixture (UXE1, quickAs()): these kinds as the advice's picks and as YOUR LAST, in place of the city's (null: its own). |
| 153 | `private List<BuildingsTemplate> lastAs` |  |
| 155 | `private int shownAdvice, shownLast` | What quick build's wing showed at its last draw: the advice's tiles and YOUR LAST's (quickShown(), for DrawnEdgeCheck). |
| 1584 | `private double[] baselines` |  |
| 1613 | `private final Arc track` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 1580 | **type** `final class BottomConsole` | The map's crowned bottom console (UX14): two independent wings and one fold handle. |
| 105 | 1 | **type** `enum Look` | A button's look: plain, or the money's filled one that the wing's first door (Borrow) wears. |
| 113 | 5 | `static String css(String colour, double opacity)` | A colour at an opacity, as CSS reads it. |
| 157 | 65 | `BottomConsole(UserInterface ui, Frame frame)` |  |
| 224 | 15 | `void place(boolean shown, boolean inPanel)` | With the frame, on the plain ground or beside the panel; never over a wide page or a film. |
| 248 | 8 | `private HBox inShell(double spacing)` | A box the shell holds unmanaged, placed by lay(), whose request for layout asks the console's box as well (UXE1). |
| 257 | 47 | `private void lay()` |  |
| 306 | 6 | `static String crownPath(double w)` | The band's outline (UX14's mock-01): straight sides, round shoulders END tall, and a shallow arc up to the crown. |
| 314 | 6 | `static String foldedPath(double w)` | Folded (UX14's mock-02): the same shoulders and arc on a half-disc FOLD_TALL high. |
| 321 | 8 | `void fold()` |  |
| 329 | 1 | `boolean escape()` |  |
| 330 | 1 | `boolean showingCard()` |  |
| 333 | 6 | `private void dressKnob()` | The knob's look: a framed round button with a chevron, lit under the pointer and deeper pressed, as every console button. |
| 341 | 3 | `private void knobIcon()` | The knob's chevron: down to fold, up to unfold. |
| 346 | 6 | `void forget(boolean keep)` | A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. |
| 353 | 19 | `void open(String next)` |  |
| 373 | 4 | `void buyback(Debt debt)` |  |
| 378 | 35 | `void draw()` |  |
| 419 | 46 | `private Event arrivalInput(EventDispatcher dispatcher, Event event, EventDispatchChain tail)` | Player intent moves or asks to move this pane while it has scroll travel: a vertical wheel, scrolling key (including Home or End), scrollbar movement or panning drag. |
| 467 | 3 | `private boolean arrivalTravel()` | A fitting card supplies no scroll intent, including the old card's still-fitting geometry. |
| 472 | 10 | `private boolean paneNavigation(Event event)` | Controls with their own navigation keep an unmoving key or wheel; plain content can ask this pane to move. |
| 483 | 6 | `private boolean verticalBar(EventTarget target)` |  |
| 490 | 3 | `private void armArrivalPlace()` |  |
| 495 | 6 | `private void resetArrival()` | Only a new card or a closed console retires the player's arrival and its pane-scoped hold. |
| 503 | 6 | `private void arrivalHeading()` | Own heading writes cannot take an arrival, and yield once the player has taken it. |
| 511 | 21 | `private void awaitCardLayout()` | Repacking can draw twice before layout: old card geometry never supplies the new card's intent. |
| 534 | 7 | `private void cancelArrival()` | Retire a listener outside the Scene's current walk; stale callbacks are inert immediately. |

### the wings (lines 542-1219)

| line | len | member | says |
|---:|---:|---|---|
| 544 | 47 | `private VBox wing(boolean left)` |  |
| 593 | 8 | `private double wingWidth(boolean left)` | The two equal columns' actual HBox allocation: snapped preferences, left-first shrink, then bounded resize/snap. |
| 602 | 4 | `private double renderScale()` |  |
| 607 | 1 | `static String title(ConsoleWing wing)` |  |
| 610 | 1 | `static String wingIcon(ConsoleWing wing)` | A wing's icon, as the folded console shows it beside the knob. |
| 613 | 1 | `static String wingColour(ConsoleWing wing)` | ...and its colour: the area each wing's doors lead to. |
| 625 | 4 | `static String bookWords(Game g)` | "debts: 2 ›", from the city's own list of its paper; "no debts ›" while it owes none. |
| 631 | 3 | `static String rollsWords(Game g)` | How what falls due rolls now, in the rollover chips' own words: "like for like". |
| 636 | 18 | `private StackPane foldIcon(boolean left)` | Folded, one wing's icon: a click unfolds the console. |
| 655 | 11 | `private void readBuilds()` |  |
| 671 | 3 | **type** `private record Pick(BuildingsTemplate template, long count, String why, String from)` | One pick of quick build: its template, its count (the advice's, or what is on site), what the count means, and where one of YOUR LAST comes from ("ordered", "on site", "built most"; null for the advice's). |
| 672 | 1 | `boolean last()` _(in BottomConsole.Pick)_ |  |
| 676 | 5 | `void quickAs(List<BuildingsTemplate> advice, List<BuildingsTemplate> last)` | DrawnEdgeCheck's fixture (UXE1): `advice` as the advice's picks, one each, and `last` as YOUR LAST (null: the city's own), drawn again. |
| 683 | 1 | `int[] quickShown()` | What quick build's wing showed at its last draw: {the advice's tiles, YOUR LAST's tiles}. |
| 686 | 6 | `private double invoiceOf(List<BuildingsTemplate> kinds)` | What placing one of each of these kinds charges as one run (Game.buildRunInvoice()): the fixture's advice priced as the city's is. |
| 698 | 107 | `private HBox quick(boolean inWing, boolean left)` | Quick build (UX14's mock-01): THE ADVICE's picks, a divider and YOUR LAST, then More: the player's last orders this session, else the city's own orders on site and then, where the wing still has room (the young town h... |
| 807 | 10 | `private static String nextTip(FirstHour.Next next)` | What the pointer says of the next step's link: where its click goes, in the game's own words for it. |
| 831 | 5 | `private Node quickTile(Pick p, BuildTiles.Tile tile)` | A pick's tile, kept by its name: a click orders one, the map choosing its site. |
| 842 | 10 | `private String adviceWords(List<Pick> advised, int a, double[] invoices)` | The advice's words for its first `a` picks: "· all three ≈ $3.4M", priced as placing those shown (the first three's invoice is readBuilds()'s; fewer are priced here, once each in `invoices`, NaN until then); null wher... |
| 854 | 5 | `private static String lastWords(List<Pick> last, int l)` | YOUR LAST's words for its first `l` picks: where they come from, in order ("· ordered", "· on site, built most"). |
| 861 | 3 | `private double quickWidth(boolean leads, double from, String adviceSub, int advised, String lastSub, int last)` | The quick row's width as quick() lays it: the advice's group, the divider and YOUR LAST's group where it has tiles, and More. |
| 866 | 3 | `private double quickWidth(boolean leads, double from, String adviceSub, int advised, String lastSub, int last, double under)` | ...with the advice's words, where it has no tiles, in lines no wider than `under` (the caption's, or the next step's). |
| 871 | 5 | `private double lastWidth(String lastSub, int last)` | What the row takes past the advice's group: the divider and YOUR LAST's group where it has tiles, and More. |
| 881 | 11 | `static double nextFloor(String words)` | The least width the next step's words (with their arrow) are broken at: each word whole, and in no more than NEXT_LINES lines so they stand whole in the wing's height. |
| 898 | 3 | `double groupWidth(boolean leads, double from, String name, String sub, int tiles)` | A group's width as group() lays it: the widest of its tiles, its caption line, which stands `from` in, after the chooser and its 4 px margin where it leads, with 4 px between its pieces: the caption (9 px semibold) an... |
| 903 | 9 | `double groupWidth(boolean leads, double from, String name, String sub, int tiles, double under)` | ...with the words of a group that has no tiles broken at `under` (the caption's width, or the advice's next step's). |
| 914 | 1 | `static double captionWidth(String name)` | A caption's width as caption() draws it (9 px semibold). |
| 917 | 1 | `static double wordsWidth(String words)` | Words' width as a group's words draw them (9.5 px). |
| 920 | 5 | `static double linesWidth(String lines)` | The widest of these lines (9.5 px). |
| 927 | 15 | `static String underCaption(String sub, double width)` | A group's words where it has no tiles, without their "· ", broken into lines no wider than this (a word wider stands alone). |
| 949 | 3 | `private VBox group(Node lead, double from, String name, String sub, String tone, List<Node> members)` | A group of tiles under its caption: "THE ADVICE · all three ≈ $3.4T", the caption from in from the group's start (over its first square's edge, or HEAD_EASE under the left wing's shoulder), and on the right wing the c... |
| 957 | 24 | `private VBox group(Node lead, double from, String name, String sub, String tone, List<Node> members, double width, FirstHour.Ne...` | ...where a group with no tiles breaks its words at `width` instead, and as a link where it names the city's next step (`step`, or null): hand under the pointer, lit and underlined as a door is, a click doing the step'... |
| 982 | 9 | `private static Region divider()` |  |
| 997 | 47 | `private VBox tile(BuildTiles.Tile t, Pick p, Game.BuildRun offer)` | One pick as a tile (UX7's, at the console's one size): the kind's icon in a square of its colour, the count in the corner - the advice's in the building colour, what is on site in a plain one - and its name, whole on ... |
| 1046 | 23 | `private VBox moreTile(Runnable go)` | More ›: the same tile, plain, opening Build's Overview in the panel. |
| 1077 | 14 | `static String twoLines(String name, double room)` | A tile's name on two lines at most, broken between words, measured at the pointer's semibold so it keeps its lines under the pointer. |
| 1096 | 12 | `private static String[] lines(List<String> words, double room, javafx.scene.text.Font f)` | The words in at most two lines within room, or null when they need more or a word is wider than room. |
| 1114 | 3 | `static boolean nameWhole(String name, double room)` | Whether twoLines keeps the whole name, or shortens it by whole words: never cut with an ellipsis. |
| 1119 | 11 | `static void dressTile(VBox tile, StackPane square, Label name)` | A tile's look at rest, under the pointer (ringed, its name lit) and pressed (its tint deeper). |
| 1131 | 42 | `private HBox figures(boolean left, boolean gauges, double room)` |  |
| 1175 | 5 | `private static long devicePixels(double width, double scale)` | JavaFX 21 ScaledMath.ceil's numerator, in whole device pixels. |
| 1185 | 6 | `private double cellWidth(Reading r, boolean rating, boolean gauges)` | A figure cell's snapped minimum before its outer padding: the widest of its caption (9 px semibold), its figure (15 px mono semibold, or the rating's 12 px chip with separately snapped insets) and its note (9.5 px), a... |
| 1193 | 9 | `private static Label ratingChip(String rating)` | The rating as the strip's chip says it, in its colour. |
| 1203 | 1 | **type** `record Reading(String label, double raw, String value, String note, double low, double high)` |  |
| 1206 | 13 | `static Reading reading(Game g, ConsoleFigure key, Debt due)` | Only public model readings: the ratio is Game's getter, with the same annual output as the strip. |

### the cards over the map (lines 1220-1364)

| line | len | member | says |
|---:|---:|---|---|
| 1222 | 22 | `private void drawCard()` |  |
| 1245 | 23 | `private void debt(VBox content)` |  |
| 1273 | 5 | `private HBox borrowButton(String tip)` | The console's Borrow button, in a wing or on the debt card (the one on show carries the id): the control the tour's debt stop points at (FirstHour.DEBT_CONTROL, TOUR1). |
| 1280 | 12 | `private static VBox cell(String label, String value, String note, boolean first, Object noteKey)` | One figure of a piece: its caption, the figure and its line, behind a hairline after the first. |
| 1293 | 21 | `private void settings(VBox content, boolean left)` |  |
| 1316 | 4 | `boolean trafficOn()` | Whether the map's traffic lens is on (MapLenses). |
| 1322 | 6 | `void traffic(boolean on)` | The map's traffic lens put on or out: the console's Traffic and None, and Roads' "Traffic on the map"; the page redrawn where it moved, so Roads' switch says so. |
| 1329 | 35 | `private FlowPane lensButtons(boolean all)` |  |

### the console's one button: one height, one radius, one icon size, lit under the pointer and deeper pressed (lines 1365-1503)

| line | len | member | says |
|---:|---:|---|---|
| 1368 | 6 | `static Label caption(String text, String tone)` | A caption in the strip's style: small capitals in semibold. |
| 1379 | 34 | `static HBox button(String svg, String text, String tail, Look look, String tip, Runnable run)` | The console's button (UX27): BUTTON_TALL high and radius 6, its icon BUTTON_ICON and its words 11 px, with an optional quieter tail ("Rollover" + ": like for like ›"). |
| 1415 | 16 | `static void dressButton(HBox b, Label main, Label tail)` | A button's look at rest, under the pointer and pressed: plain ground lit to the hover's then sunk, or the money's fill lightened then darkened. |
| 1433 | 20 | `StackPane iconButton(String svg, String tip, Runnable run)` | The same button with its icon alone, square (the wing's chooser, a card's close). |
| 1455 | 7 | `static void dressIcon(StackPane b, boolean framed)` | An icon button's look: framed (a chooser, a close) or bare until the pointer comes (the folded console's wing icons). |
| 1464 | 7 | `private StackPane chooser(boolean left)` | The wing's chooser: its figures and which wing it is. |
| 1479 | 3 | `static Label link(String text, String tip, Runnable run)` | A door in words, the accent's ("debts: 1 ›"), underlined under the pointer. |
| 1484 | 12 | `static Label link(String text, double size, String tip, Runnable run)` | ...at a size: the advice's next step is a door at the words' own 9.5 px. |
| 1498 | 5 | `private static HBox choice(String svg, String text, boolean chosen, String tip, Runnable run)` | A choice among several (a wing, a figure): the button, ringed in the accent with a tick while it is the one chosen. |

### UX27: nothing on or past an edge (lines 1504-1621)

| line | len | member | says |
|---:|---:|---|---|
| 1514 | 20 | `List<String> pastInset()` | Every word and door on show that stands nearer than PAD to the shell's outline or its foot, or to the open card's edge, each as its words and its box in the scene: empty when the console is clean (Jerus, 2026-12-03: "... |
| 1536 | 5 | `private static List<Node> marks(Node root)` | The words and doors on show under root, the knob's own glyph aside: what pastInset() holds clear. |
| 1542 | 10 | `private static void walk(Node n, List<Node> out)` |  |
| 1553 | 9 | `private boolean clearOfShell(Bounds b, double d)` |  |
| 1563 | 4 | `private boolean inShell(double x, double y)` |  |
| 1568 | 4 | `private static boolean within(Node n, Node ancestor)` |  |
| 1573 | 5 | `private static String described(Node n, Bounds b)` |  |
| 1583 | 27 | **type** `static final class Lines extends Region` | Lines set on their baselines, each at its own height, the block held to its height (UX27): a figure's caption, figure and note, and a gauge between them. |
| 1586 | 6 | `void set(double tall, double[] at, List<Node> lines)` _(in BottomConsole.Lines)_ |  |
| 1593 | 5 | `protected double computePrefWidth(double height)` _(in BottomConsole.Lines)_ |  |
| 1599 | 1 | `protected double computeMinWidth(double height)` _(in BottomConsole.Lines)_ |  |
| 1601 | 8 | `protected void layoutChildren()` _(in BottomConsole.Lines)_ |  |
| 1612 | 9 | **type** `static final class Gauge extends Region` | A semicircle picture: its two arcs are made once, its readings set by the kept draw. |
| 1614 | 5 | `Gauge()` _(in BottomConsole.Gauge)_ |  |
| 1619 | 1 | `void set(double raw, double low, double high)` _(in BottomConsole.Gauge)_ |  |

