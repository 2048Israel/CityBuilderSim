# BottomConsole.java - 1,121 lines · 62 methods · 32 constants · interface

`ham/citybuildersim/ui/BottomConsole.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The map's crowned bottom console (UX14): two independent wings and one fold handle.
> WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
> orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.
> UX27 drew it to UX14's mock-01 (Jerus, 2026-12-03: "needs a polish, and clean buttons"): as shipped its doors were
> flat words cut off by the window's foot, its figures 8 px and packed into half a wing, its knob a bare glyph.

**Uses:** [Kept](Kept.md) (112), [Palette](Palette.md) (88), [Icons](Icons.md) (24), [BuildAdvice](BuildAdvice.md) (16), [Money](Money.md) (14), [Frame](Frame.md) (7), [TimeChart](TimeChart.md) (7), [Pieces](Pieces.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (6), [UserInterface](UserInterface.md) (5), [BuildTiles](BuildTiles.md) (5), [Game](Game.md) (5), [BuildPanel](BuildPanel.md) (5), [Debt](Debt.md) (4), [MapBuildings](MapBuildings.md) (4), [CityNeeds](CityNeeds.md) (3), [FinancesScreen](FinancesScreen.md) (3), [CityCalendar](CityCalendar.md) (3), [BookDesk](BookDesk.md) (3), [CapChips](CapChips.md) (2), [BuildScreen](BuildScreen.md) (2), [BuildingLook](BuildingLook.md) (2), [FinanceFigures](FinanceFigures.md) (2), [SummaryScreen](SummaryScreen.md) (1), [BuildCard](BuildCard.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingType](BuildingType.md) (1), [FinanceSheets](FinanceSheets.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1)

**Used by (4):** [ConsoleBench](ConsoleBench.md), [EdgeBench](EdgeBench.md), [Frame](Frame.md), [PagePictures](PagePictures.md)

## Sections

| line | section |
|---:|---|
| 334 | · the wings |
| 763 | · the cards over the map |
| 871 | · the console's one button: one height, one radius, one icon size, lit under the pointer and deeper pressed |
| 1004 | · UX27: nothing on or past an edge |

## Enum constants

| line | constant | says |
|---:|---|---|
| 91 | `BottomConsole.Look.PLAIN` |  |
| 91 | `BottomConsole.Look.MONEY` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `BottomConsole.CROWN` | `110, END = 82, SHARE =.60, KNOB = 36` | The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). |
| 36 | `BottomConsole.FOLD_WIDTH` | `168, FOLD_TALL = 44` | Folded, the shell is a small half-disc this wide and tall, holding the knob and the two wings' icons (UX14's mock-02). |
| 38 | `BottomConsole.FOLD_DROP` | `10, FOLD_ICON = 16` | ...its two icons' row this far under the cap's top, and the icons this size, PAD under its shoulders (UX27). |
| 40 | `BottomConsole.INSET` | `56` | The wings stand this far in from the shell's ends, clear of its round shoulders (UX14's mock-01). |
| 42 | `BottomConsole.SEAM` | `30` | ...and this far either side of the seam under the knob. |
| 47 | `BottomConsole.PAD` | `8` | No word or door stands nearer than this to the shell's outline, its foot or a card's edge (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is unprofessional"); pastInset() finds any ... |
| 49 | `BottomConsole.WING_TOP` | `30` | The wings' top in the shell: the shoulders' edge is at about 21 px where a head starts, HEAD_EASE in, and PAD under it. |
| 54 | `BottomConsole.WING_TALL` | `CROWN - WING_TOP - PAD` | ...so the wings' height above PAD of foot: a 12 px head, then the tiles and their names, or the figures and the doors, in 70-71 px with 1-2 to spare, for at 125% and 150% a screen rounds each line up to its pixels (a ... |
| 56 | `BottomConsole.HEAD_EASE` | `30` | A wing's head stands this far in from the wing's outer end, where the shoulder curves down to PAD over its words. |
| 58 | `BottomConsole.SIDE` | `16, ABOVE = 12` | Space beside the panel and zoom, and between the shell and a card. |
| 60 | `BottomConsole.CARD_HEIGHT` | `474` | Cards take their content's height, up to this much, leaving the map around a short list. |
| 62 | `BottomConsole.TILE` | `32, TILE_WIDTH = 70` | A quick-build tile's square, and the width the tile takes with its name: one size for every tile (UX27). |
| 64 | `BottomConsole.NAME_TALL` | `23` | A tile's name: two lines of 9.5 px, whole (twoLines drops a generic last word before it would cut one). |
| 66 | `BottomConsole.BUTTON_TALL` | `20, BUTTON_ICON = 13` | Every console button is this tall, and its icon this size: one size, one shape, one icon style (UX27). |
| 68 | `BottomConsole.CAPTION_TALL` | `12, CHOOSER = 16` | A wing's caption line, where the wing's chooser stands at CHOOSER square. |
| 73 | `BottomConsole.FIGURE_TALL` | `34` | A figure's block, and its lines' baselines in it: the caption, the figure, its note (UX27). |
| 74 | `BottomConsole.FIGURE_LINES` | `{ 7, 21, 31.5 }` |  |
| 76 | `BottomConsole.GAUGE_TALL` | `56` | ...and a gauge's: the caption, the gauge's foot, the figure, its note. |
| 77 | `BottomConsole.GAUGE_LINES` | `{ 7, 31, 43.5, 54 }` |  |
| 79 | `BottomConsole.CELL_PAD` | `18, FIRST_PAD = 8` | A figure's cell: its words' width and this much padding and hairline beside them, the first only its right padding. |
| 81 | `BottomConsole.BUYBACK_MIN_WIDTH` | `240` | The buyback door appears when the money wing has this much width. |
| 83 | `BottomConsole.ROLLOVER_MIN_WIDTH` | `340` | The rollover door appears when the money wing has this much width. |
| 85 | `BottomConsole.INFLATION_SPAN` | `.10` | The inflation gauge spans this many rate points on either side of the player's target. |
| 87 | `BottomConsole.UNEMPLOYMENT_MAX` | `.30` | The unemployment gauge reaches its full arc at this share of the labour force. |
| 89 | `BottomConsole.RATE_MAX` | `.15` | The borrowing and policy-rate gauges reach their full arcs at this yearly rate. |
| 92 | `BottomConsole.LOOK` | `"console.look"` |  |
| 94 | `BottomConsole.BARE` | `"console.bare"` | A button bare at rest (a fold icon): its icon, not its pointer's ground, is what must keep PAD clear. |
| 96 | `BottomConsole.LINE` | `.42` | The border's opacity: the accent's line along the shell and around a card, a quiet one. |
| 648 | `BottomConsole.JOINS` | `Set.of("&", "and", "of", "for", "with", "-", "+", "/")` | The words a shortened name does not end on. |
| 665 | `BottomConsole.GENERIC` | `Set.of("Centre", "Center", "Station", "Plant", "Service", "Services", "Office...` | The words a building's name can lose and still be read as the same kind: what it is, not what sort of building it is. |
| 979 | `BottomConsole.CHOOSE` | `"Choose this wing and its figures"` | The chooser's words, which its tip and its accessible text say. |
| 982 | `BottomConsole.CLOSE` | `"Close onto the map"` | A card's close, which its tip and its accessible text say. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 104 | `private final UserInterface ui` |  |
| 105 | `private final Frame frame` |  |
| 106 | `final Pane box` |  |
| 107 | `final Pane shell` |  |
| 108 | `private final SVGPath outline` |  |
| 110 | `private final SVGPath edge` | The border along the crowned edge, a faint band inside it, and the shell's own shape that keeps the band inside (UX27). |
| 111 | `private final Region seam` |  |
| 112 | `final HBox wings` |  |
| 114 | `final HBox foldIcons` | Folded, the two wings' icons either side of the knob; a click on either unfolds the console, as the knob's does. |
| 115 | `final StackPane knob` |  |
| 116 | `final VBox card` |  |
| 117 | `final ScrollPane scroll` |  |
| 118 | `final Kept.Pool pool` |  |
| 119 | `final CapChips rollover` |  |
| 120 | `boolean folded` |  |
| 121 | `private boolean on, panel` |  |
| 122 | `private double available, lastWidth` |  |
| 123 | `private String surface` |  |
| 124 | `private List<CityNeeds.Need> needs` |  |
| 125 | `private List<BuildAdvice.Suggestion> advice` |  |
| 126 | `private double adviceInvoice` |  |
| 127 | `private boolean buildsRead` |  |
| 128 | `private final Map<String, BuildTiles.Page> tiles` |  |
| 1084 | `private double[] baselines` |  |
| 1113 | `private final Arc track` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 1090 | **type** `final class BottomConsole` | The map's crowned bottom console (UX14): two independent wings and one fold handle. |
| 91 | 1 | **type** `enum Look` | A button's look: plain, or the money's filled one that the wing's first door (Borrow) wears. |
| 99 | 5 | `static String css(String colour, double opacity)` | A colour at an opacity, as CSS reads it. |
| 130 | 61 | `BottomConsole(UserInterface ui, Frame frame)` |  |
| 193 | 10 | `void place(boolean shown, boolean inPanel)` | With the frame, on the plain ground or beside the panel; never over a wide page or a film. |
| 204 | 42 | `private void lay()` |  |
| 248 | 6 | `static String crownPath(double w)` | The band's outline (UX14's mock-01): straight sides, round shoulders END tall, and a shallow arc up to the crown. |
| 256 | 6 | `static String foldedPath(double w)` | Folded (UX14's mock-02): the same shoulders and arc on a half-disc FOLD_TALL high. |
| 263 | 7 | `void fold()` |  |
| 270 | 1 | `boolean escape()` |  |
| 271 | 1 | `boolean showingCard()` |  |
| 274 | 6 | `private void dressKnob()` | The knob's look: a framed round button with a chevron, lit under the pointer and deeper pressed, as every console button. |
| 282 | 3 | `private void knobIcon()` | The knob's chevron: down to fold, up to unfold. |
| 287 | 6 | `void forget(boolean keep)` | A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. |
| 294 | 15 | `void open(String next)` |  |
| 310 | 4 | `void buyback(Debt debt)` |  |
| 315 | 18 | `void draw()` |  |

### the wings (lines 334-762)

| line | len | member | says |
|---:|---:|---|---|
| 336 | 48 | `private VBox wing(boolean left)` |  |
| 385 | 1 | `static String title(ConsoleWing wing)` |  |
| 388 | 1 | `static String wingIcon(ConsoleWing wing)` | A wing's icon, as the folded console shows it beside the knob. |
| 391 | 1 | `static String wingColour(ConsoleWing wing)` | ...and its colour: the area each wing's doors lead to. |
| 394 | 4 | `static String bookWords(Game g)` | "the book: 2 pieces ›", from the city's own list of its paper; "no city paper ›" while it owes none. |
| 400 | 3 | `static String rollsWords(Game g)` | How what falls due rolls now, in the rollover chips' own words: "same structure". |
| 405 | 18 | `private StackPane foldIcon(boolean left)` | Folded, one wing's icon: a click unfolds the console. |
| 424 | 11 | `private void readBuilds()` |  |
| 437 | 1 | **type** `private record Pick(BuildingsTemplate template, long count, String why, boolean last)` | One pick of quick build: its template, its count (the advice's, or what is on site) and what the count means. |
| 444 | 79 | `private HBox quick(boolean inWing, boolean left)` | Quick build (UX14's mock-01): THE ADVICE's picks, a divider and YOUR LAST, then More: the player's last orders this session, else the city's own orders on site and then, where the wing still has room (the young town h... |
| 528 | 13 | `private static VBox group(Node lead, double from, String name, String sub, String tone, List<Node> members)` | A group of tiles under its caption: "THE ADVICE · all three ≈ $3.4T", the caption from in from the group's start (over its first square's edge, or HEAD_EASE under the left wing's shoulder), and on the right wing the c... |
| 542 | 9 | `private static Region divider()` |  |
| 557 | 42 | `private VBox tile(BuildTiles.Tile t, Pick p, Runnable order)` | One pick as a tile (UX7's, at the console's one size): the kind's icon in a square of its colour, the count in the corner - the advice's in the building colour, what is on site in a plain one - and its name, whole on ... |
| 601 | 23 | `private VBox moreTile(Runnable go)` | More ›: the same tile, plain, opening Build's Overview in the panel. |
| 632 | 14 | `static String twoLines(String name, double room)` | A tile's name on two lines at most, broken between words, measured at the pointer's semibold so it keeps its lines under the pointer. |
| 651 | 12 | `private static String[] lines(List<String> words, double room, javafx.scene.text.Font f)` | The words in at most two lines within room, or null when they need more or a word is wider than room. |
| 669 | 3 | `static boolean nameWhole(String name, double room)` | Whether twoLines keeps the whole name, or shortens it by whole words: never cut with an ellipsis. |
| 674 | 11 | `static void dressTile(VBox tile, StackPane square, Label name)` | A tile's look at rest, under the pointer (ringed, its name lit) and pressed (its tint deeper). |
| 686 | 38 | `private HBox figures(boolean left, boolean gauges, double room)` |  |
| 729 | 5 | `static double cellWidth(Reading r, boolean rating, boolean gauges)` | A figure cell's width before its padding, as its words measure: the widest of its caption (9 px semibold), its figure (15 px mono semibold, or the rating's 12 px chip) and its note (9.5 px), and a gauge's 64. |
| 736 | 9 | `private static Label ratingChip(String rating)` | The rating as the strip's chip says it, in its colour. |
| 746 | 1 | **type** `record Reading(String label, double raw, String value, String note, double low, double high)` |  |
| 749 | 13 | `static Reading reading(Game g, ConsoleFigure key, Debt due)` | Only public model readings: the ratio is Game's getter, with the same annual output as the strip. |

### the cards over the map (lines 763-870)

| line | len | member | says |
|---:|---:|---|---|
| 765 | 22 | `private void drawCard()` |  |
| 788 | 24 | `private void debt(VBox content)` |  |
| 814 | 9 | `private static VBox cell(String label, String value, String note, boolean first)` | One figure of a piece: its caption, the figure and its line, behind a hairline after the first. |
| 824 | 21 | `private void settings(VBox content, boolean left)` |  |
| 846 | 24 | `private FlowPane lensButtons(boolean all)` |  |

### the console's one button: one height, one radius, one icon size, lit under the pointer and deeper pressed (lines 871-1003)

| line | len | member | says |
|---:|---:|---|---|
| 874 | 6 | `static Label caption(String text, String tone)` | A caption in the strip's style: small capitals in semibold. |
| 885 | 34 | `static HBox button(String svg, String text, String tail, Look look, String tip, Runnable run)` | The console's button (UX27): BUTTON_TALL high and radius 6, its icon BUTTON_ICON and its words 11 px, with an optional quieter tail ("Rollover" + ": same structure ›"). |
| 921 | 16 | `static void dressButton(HBox b, Label main, Label tail)` | A button's look at rest, under the pointer and pressed: plain ground lit to the hover's then sunk, or the money's fill lightened then darkened. |
| 939 | 20 | `StackPane iconButton(String svg, String tip, Runnable run)` | The same button with its icon alone, square (the wing's chooser, a card's close). |
| 961 | 7 | `static void dressIcon(StackPane b, boolean framed)` | An icon button's look: framed (a chooser, a close) or bare until the pointer comes (the folded console's wing icons). |
| 970 | 7 | `private StackPane chooser(boolean left)` | The wing's chooser: its figures and which wing it is. |
| 985 | 11 | `static Label link(String text, String tip, Runnable run)` | A door in words, the accent's ("the book: 1 piece ›"), underlined under the pointer. |
| 998 | 5 | `private static HBox choice(String svg, String text, boolean chosen, String tip, Runnable run)` | A choice among several (a wing, a figure): the button, ringed in the accent with a tick while it is the one chosen. |

### UX27: nothing on or past an edge (lines 1004-1121)

| line | len | member | says |
|---:|---:|---|---|
| 1014 | 20 | `List<String> pastInset()` | Every word and door on show that stands nearer than PAD to the shell's outline or its foot, or to the open card's edge, each as its words and its box in the scene: empty when the console is clean (Jerus, 2026-12-03: "... |
| 1036 | 5 | `private static List<Node> marks(Node root)` | The words and doors on show under root, the knob's own glyph aside: what pastInset() holds clear. |
| 1042 | 10 | `private static void walk(Node n, List<Node> out)` |  |
| 1053 | 9 | `private boolean clearOfShell(Bounds b, double d)` |  |
| 1063 | 4 | `private boolean inShell(double x, double y)` |  |
| 1068 | 4 | `private static boolean within(Node n, Node ancestor)` |  |
| 1073 | 5 | `private static String described(Node n, Bounds b)` |  |
| 1083 | 27 | **type** `static final class Lines extends Region` | Lines set on their baselines, each at its own height, the block held to its height (UX27): a figure's caption, figure and note, and a gauge between them. |
| 1086 | 6 | `void set(double tall, double[] at, List<Node> lines)` _(in BottomConsole.Lines)_ |  |
| 1093 | 5 | `protected double computePrefWidth(double height)` _(in BottomConsole.Lines)_ |  |
| 1099 | 1 | `protected double computeMinWidth(double height)` _(in BottomConsole.Lines)_ |  |
| 1101 | 8 | `protected void layoutChildren()` _(in BottomConsole.Lines)_ |  |
| 1112 | 9 | **type** `static final class Gauge extends Region` | A semicircle picture: its two arcs are made once, its readings set by the kept draw. |
| 1114 | 5 | `Gauge()` _(in BottomConsole.Gauge)_ |  |
| 1119 | 1 | `void set(double raw, double low, double high)` _(in BottomConsole.Gauge)_ |  |

