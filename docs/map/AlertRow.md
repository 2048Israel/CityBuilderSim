# AlertRow.java - 759 lines · 44 methods · 16 constants · interface

`ham/citybuildersim/ui/AlertRow.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The alert row (UX3, UX23): a mark for every red alert the game warns of, each with its figure under its icon, the reds in the needs'
> order (people, services, ground, money, business, the game's: {@link Alerts#groupOf}) and the newest first inside a group, a gap
> between the groups, and the ambers as one chip, "N alerts" over their short names, that opens Alerts on its watch list. A mark
> opens its card in place.
> 
> <p>WHY. The same warning stood in up to four places: a row behind the header's "Needs you" chip, a toast, a line of the
> inbox and a card repeated on every page of the Bank or of Trade. UX1's study drew one mark for it (docs/queue/UX1-notes.md,
> section 5 and mockup 7), Jerus's P2: "click on it and then deals with the concern, or dismiss the concern". UX23 (mockup 11) took
> "+N" away: it hid nine alarms behind a number, and an icon stood without a word, so a mark says its figure and the ambers, which
> wait, are one chip that names them. What is on the row is {@link Alerts}' to say; nothing here measures anything.
> 
> <p>HOW. {@link Frame} lays it with the rest of the frame at every draw: on the map and beside the panel it stands under
> the strip, {@link #MARK} px tall; over the wide sheet, which has no room beside it, it stands at the right of the path
> line with {@link #WIDE_MARK} px ones (the figure beside the icon, the chip without its names), so it is on every page of the city and
> covers none. Where the row is wider than the room between its left and the needs bar, the chip's names give way, a whole name at a
> time with "and N more" for the rest (no word is cut: DrawnEdgeCheck), and no mark does. The marks are drawn kept, a scope a kind: a month that changes no alert changes no node of it.
> 
> <p>The card is the click's: a press on a mark opens it under the mark, a second press, Esc or a press anywhere else puts it away. A
> plain tooltip with the alert's title stands where the hover card did.

**Uses:** [Kept](Kept.md) (58), [Alerts](Alerts.md) (38), [Palette](Palette.md) (36), [Icons](Icons.md) (36), [Pieces](Pieces.md) (4), [NeedsBar](NeedsBar.md) (4), [Names](Names.md) (4), [UserInterface](UserInterface.md) (2), [Frame](Frame.md) (2), [CityCalendar](CityCalendar.md) (2), [FirstHour](FirstHour.md) (1), [AlertsScreen](AlertsScreen.md) (1)

**Used by (11):** [AlertsBench](AlertsBench.md), [AlertsScreen](AlertsScreen.md), [FirstHourBench](FirstHourBench.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [HeadlineTile](HeadlineTile.md), [MapCards](MapCards.md), [MapView](MapView.md), [PageDock](PageDock.md), [Tour](Tour.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 147 | · laid, and drawn |
| 502 | · the ambers' short names |
| 576 | · the card a mark opens |
| 717 | · each kind's icon |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 49 | `AlertRow.MARK` | `54` | The row's band in px: a mark's height on the map and beside the panel (the figure under its icon), and what the map's cards keep clear (MapCards.TOP). |
| 52 | `AlertRow.MARK_WIDTH` | `42` | A mark's least width there; a longer figure widens it. |
| 55 | `AlertRow.WIDE_MARK` | `28` | A mark's height in the path line over the wide sheet, which is 40 px tall. |
| 58 | `AlertRow.GAP` | `6` | The room between two marks of one group. |
| 61 | `AlertRow.GROUP_GAP` | `16` | The room between two groups of marks, and before the chip of ambers. |
| 64 | `AlertRow.TOP` | `10, LEFT = 12` | The room between the strip and the row, and between the rail or the panel and its first mark. |
| 67 | `AlertRow.COMPACT_MARK` | `30` | A compact mark's height: the figure alone on the alert's colour, where the row is short of room. |
| 70 | `AlertRow.CARD_WIDTH` | `360` | The card a mark opens. |
| 73 | `AlertRow.CLOSE_ROOM` | `52, FOLD_ROOM = 152` | The room the path line's own buttons take at the wide sheet's right: close, and "Back to the panel" where the page has one. |
| 76 | `AlertRow.WARN_GROUND` | `"#2c2614", WARN_EDGE = "#8a6d1f"` | A warning's ground, edge and icon; a bad one's are the alert grounds and BAD_SOFT (Palette). |
| 114 | `AlertRow.FULL_PADDING` | `5, FULL_ICON = 19, FULL_FIGURE = 11` |  |
| 115 | `AlertRow.WATCH_COUNT` | `16, WATCH_WORDS = 13, WATCH_GAP = 8, WATCH_HEAD_GAP = 5` |  |
| 505 | `AlertRow.BANK_TRUST` | `"central bank credibility"` | What the chip calls the prices amber, the bank's credit with the people (TOUR1: it said "trust"). |
| 508 | `AlertRow.BANK_CAPITAL` | `"bank capital"` | ...the bank's minimum capital (TOUR1: "capital"). |
| 511 | `AlertRow.FIRMS_BUST` | `"sectors with defaults or restructuring"` | Sectors with defaults or restructuring this month. |
| 514 | `AlertRow.DOLLAR_DEBT_NAME` | `"dollar debt"` | ...the city's debt in US dollars (TOUR1: "owed"). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 78 | `private final UserInterface ui` |  |
| 81 | `final HBox row` | The marks, over the map and the sheet; not picked between them. |
| 90 | `private final Scale shrink` | The row's shrink across from its left corner, 1 while its marks fit (GDV2). |
| 93 | `final VBox tip` | The card a mark opened, over everything on the stage. |
| 95 | `final Kept.Pool pool` |  |
| 96 | `private final Kept.Pool tipPool` |  |
| 99 | `private Alerts.View view` | The row as it was last drawn, or null on the menu and in cinematic mode. |
| 102 | `private final List<Alerts.Alert> reds` | The marks as last drawn, in the order they stand (the reds by group, newest first), and the ambers the chip names (the row's order). |
| 105 | `private Alerts.Kind opened` | The mark whose card is open: a kind, or null. |
| 106 | `private Node openedMark` |  |
| 109 | `private boolean small` | How it is laid: the margin and the marks' side, set only when they change. |
| 112 | `private boolean compact` | Whether the row is short of room for its marks whole (the chip's names already given way): each red is its figure alone, the groups' gaps the marks' own (UX23). |
| 118 | `private final EnumMap<Alerts.Kind, MarkWidth> fullWidths` |  |
| 119 | `private final Text ruler` |  |
| 120 | `private int measuredAmbers` |  |
| 121 | `private double watchMinimum` |  |
| 122 | `private Insets margin` |  |
| 125 | `private Region staged` | The stage and the scene the row's own watchers are on. |
| 126 | `private Scene hooked` |  |
| 459 | `private List<String> all` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 46 | 714 | **type** `final class AlertRow` | The alert row (UX3, UX23): a mark for every red alert the game warns of, each with its figure under its icon, the reds in the needs' order (people, services, ground, money, business, the game's: {@link Alerts#groupOf}... |
| 117 | 1 | **type** `private record MarkWidth(String figure, int count, double inside)` | Only the latest reading per kind is measured; an unchanged redraw measures no new text nodes. |
| 128 | 18 | `AlertRow(UserInterface ui)` |  |

### laid, and drawn (lines 147-501)

| line | len | member | says |
|---:|---:|---|---|
| 158 | 19 | `void place(boolean shown, boolean wide, double left, double down, double right)` | Laid for the frame's mode and drawn for the month. |
| 179 | 1 | `Alerts.View view()` | The alerts on show, for a check: what the row was last drawn from. |
| 182 | 1 | `List<Alerts.Alert> reds()` | The reds as the marks stand, first to last: the needs' order by group, the newest first inside one. |
| 185 | 1 | `List<Alerts.Alert> ambers()` | The ambers the chip names, in the row's order (the newest first). |
| 188 | 1 | `Alerts.Kind opened()` | The kind whose card is open, or null. |
| 191 | 5 | `List<String> names()` | The chip's words for the ambers: each one's short name, as the chip lists them. |
| 198 | 11 | `private void hook()` | The row's own watchers: the stage's width (the chip's names give way as it narrows) and the scene's presses (the card is put away); Esc is Frame.escape()'s. |
| 211 | 1 | `boolean cardOpen()` | Whether a mark's card is open: Esc is the frame's then, and puts it away first (Frame.escape()). |
| 214 | 6 | `boolean openFirstCardForCheck()` | A bench's press on the first red mark: its card opens where none is open (a second press would put it away); false where no red mark is drawn. |
| 222 | 1 | `boolean compact()` | Whether the marks are drawn compact now (the figure alone), for a check. |
| 225 | 29 | `private boolean shortOfRoom()` | Choose the form from whole-mark metrics before Kept commits any children or properties. |
| 256 | 12 | `private double wholeWidth(Alerts.Alert a)` | The full box's preferred width: content, padding and border; the corner badge has a -6px right margin. |
| 269 | 5 | `private double width(String text, javafx.scene.text.Font font)` |  |
| 276 | 5 | `private void fit()` | The room between the row's left and the needs bar: past it the chip's names give way, whole names at a time, and no mark does. |
| 287 | 7 | `private void shrinkToFit()` | Past the room even compact, the whole row shrinks across from its left until its last mark meets the room fit() gave it (the marks' own widths outweigh that maximum): no mark is cut or dropped at any count of reds (GD... |
| 295 | 27 | `private void drawMarks()` |  |
| 324 | 4 | `private static void spaced(Node n, double extra)` | The room before a node, over the row's gap; none where it stands first in a group. |
| 330 | 26 | `private Node mark(Alerts.Alert a)` | One red alert's mark: its icon with its figure under it (beside it over the wide sheet), its count where the kind has several, a white ring while its card is open. |
| 358 | 13 | `private Node compactMark(Alerts.Alert a, boolean open, String tone)` | A compact mark: the figure alone on the alert's colour (the icon where it has no figure), as narrow as it and its padding; the title is the tooltip and the card's. |
| 373 | 13 | `private StackPane hands(StackPane mark, Alerts.Alert a)` | A mark's count, tooltip and its two hands: a click opens its card (a second closes it), a right click puts it away. |
| 388 | 33 | `private Node watch()` | The ambers' chip: "N alerts" over their short names; it opens Alerts on its watch list. |
| 422 | 15 | `private StackPane box(String ground, String edge, boolean open, Node inside, double side)` |  |
| 439 | 13 | `private Label badge(String n)` | How many a mark stands for, on its corner. |
| 458 | 43 | **type** `static final class Names extends Label` | The ambers' names under the chip's count: as many whole names as its width takes, and "and N more" for the rest, or none where not even one fits (the count above says how many). |
| 462 | 6 | `void set(List<String> names)` _(in AlertRow.Names)_ | The names to show, in the row's order. |
| 470 | 1 | `List<String> all()` _(in AlertRow.Names)_ | The names it was given, every one, in the row's order (what it says when the width takes them all). |
| 473 | 9 | `String fitting(double width)` _(in AlertRow.Names)_ | The words for a width: the first names that fit whole, then "and N more" for the rest ("+N" is the fold UX23 took away). |
| 483 | 5 | `private double wide(String s)` _(in AlertRow.Names)_ |  |
| 490 | 3 | `protected double computePrefWidth(double height)` _(in AlertRow.Names)_ |  |
| 495 | 5 | `protected void layoutChildren()` _(in AlertRow.Names)_ |  |

### the ambers' short names (lines 502-575)

| line | len | member | says |
|---:|---:|---|---|
| 521 | 8 | `static String shortName(Alerts.Alert a)` | What the chip calls an amber: the mockup's short words ("the highway", "idle cash", "idle", "dollar debt"), which the model has no field for ({@link Alerts.Kind#label()} is a list's name, "Government wealth", "Out of ... |
| 531 | 44 | `static String shortName(Alerts.Kind kind, String title)` | What the chip calls an amber of this kind with this title (the title's state names a wealth band); the chip's own rule, and what a check reads a name by. |

### the card a mark opens (lines 576-716)

| line | len | member | says |
|---:|---:|---|---|
| 579 | 10 | `private void toggle(Alerts.Kind kind, Node mark)` | A press on a mark: its card opens, or, where it is the one open, goes. |
| 591 | 3 | `void unpoint()` | The card put away: a second press, Esc, a press elsewhere, the page it opened, the alert put away or gone. |
| 595 | 7 | `private void close(boolean redraw)` |  |
| 604 | 5 | `private void pressed(MouseEvent e)` | A press anywhere in the window but on the row and its card: the map's, a page's. |
| 610 | 16 | `private void showCard()` |  |
| 628 | 47 | `private List<Node> card(Alerts.Alert a)` | The card: the figure in the alert's colour and its title (which opens the alert's own view), its line, since when, the page that answers it and Dismiss. |
| 677 | 12 | `private static Label button(String words, Runnable go)` | A button of the card: a chip that does its one thing. |
| 690 | 8 | `private static Label line(String text, String style)` |  |
| 700 | 3 | `private String sinceWords(Alerts.Alert a)` | "Open since Mar 1907 · 117 years": since when, and how long it has run (the Alerts page's own words for both). |
| 705 | 4 | `static String figureWords(Alerts.Reading r)` | "72%, past 75%; worse at 50%": the figure, the step it crossed and the next. |
| 711 | 5 | `static String since(Alerts.Alert a)` | "Open since Mar 1907", and "back since" where it came back later than it opened. |

### each kind's icon (lines 717-759)

| line | len | member | says |
|---:|---:|---|---|
| 720 | 39 | `static String icon(Alerts.Kind kind)` | The outline a kind is drawn by: its page's, where it has one. |

