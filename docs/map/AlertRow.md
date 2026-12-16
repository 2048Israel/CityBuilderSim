# AlertRow.java - 735 lines · 43 methods · 16 constants · interface

`ham/citybuildersim/ui/AlertRow.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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
| 136 | · laid, and drawn |
| 478 | · the ambers' short names |
| 552 | · the card a mark opens |
| 693 | · each kind's icon |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 48 | `AlertRow.MARK` | `54` | The row's band in px: a mark's height on the map and beside the panel (the figure under its icon), and what the map's cards keep clear (MapCards.TOP). |
| 51 | `AlertRow.MARK_WIDTH` | `42` | A mark's least width there; a longer figure widens it. |
| 54 | `AlertRow.WIDE_MARK` | `28` | A mark's height in the path line over the wide sheet, which is 40 px tall. |
| 57 | `AlertRow.GAP` | `6` | The room between two marks of one group. |
| 60 | `AlertRow.GROUP_GAP` | `16` | The room between two groups of marks, and before the chip of ambers. |
| 63 | `AlertRow.TOP` | `10, LEFT = 12` | The room between the strip and the row, and between the rail or the panel and its first mark. |
| 66 | `AlertRow.COMPACT_MARK` | `30` | A compact mark's height: the figure alone on the alert's colour, where the row is short of room. |
| 69 | `AlertRow.CARD_WIDTH` | `360` | The card a mark opens. |
| 72 | `AlertRow.CLOSE_ROOM` | `52, FOLD_ROOM = 152` | The room the path line's own buttons take at the wide sheet's right: close, and "Back to the panel" where the page has one. |
| 75 | `AlertRow.WARN_GROUND` | `"#2c2614", WARN_EDGE = "#8a6d1f"` | A warning's ground, edge and icon; a bad one's are the alert grounds and BAD_SOFT (Palette). |
| 104 | `AlertRow.FULL_PADDING` | `5, FULL_ICON = 19, FULL_FIGURE = 11` |  |
| 105 | `AlertRow.WATCH_COUNT` | `16, WATCH_WORDS = 13, WATCH_GAP = 8, WATCH_HEAD_GAP = 5` |  |
| 481 | `AlertRow.BANK_TRUST` | `"central bank credibility"` | What the chip calls the prices amber, the bank's credit with the people (TOUR1: it said "trust"). |
| 484 | `AlertRow.BANK_CAPITAL` | `"bank capital"` | ...the bank's minimum capital (TOUR1: "capital"). |
| 487 | `AlertRow.FIRMS_BUST` | `"sectors with defaults or restructuring"` | Sectors with defaults or restructuring this month. |
| 490 | `AlertRow.DOLLAR_DEBT_NAME` | `"dollar debt"` | ...the city's debt in US dollars (TOUR1: "owed"). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 77 | `private final UserInterface ui` |  |
| 80 | `final HBox row` | The marks, over the map and the sheet; not picked between them. |
| 83 | `final VBox tip` | The card a mark opened, over everything on the stage. |
| 85 | `final Kept.Pool pool` |  |
| 86 | `private final Kept.Pool tipPool` |  |
| 89 | `private Alerts.View view` | The row as it was last drawn, or null on the menu and in cinematic mode. |
| 92 | `private final List<Alerts.Alert> reds` | The marks as last drawn, in the order they stand (the reds by group, newest first), and the ambers the chip names (the row's order). |
| 95 | `private Alerts.Kind opened` | The mark whose card is open: a kind, or null. |
| 96 | `private Node openedMark` |  |
| 99 | `private boolean small` | How it is laid: the margin and the marks' side, set only when they change. |
| 102 | `private boolean compact` | Whether the row is short of room for its marks whole (the chip's names already given way): each red is its figure alone, the groups' gaps the marks' own (UX23). |
| 108 | `private final EnumMap<Alerts.Kind, MarkWidth> fullWidths` |  |
| 109 | `private final Text ruler` |  |
| 110 | `private int measuredAmbers` |  |
| 111 | `private double watchMinimum` |  |
| 112 | `private Insets margin` |  |
| 115 | `private Region staged` | The stage and the scene the row's own watchers are on. |
| 116 | `private Scene hooked` |  |
| 435 | `private List<String> all` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 691 | **type** `final class AlertRow` | The alert row (UX3, UX23): a mark for every red alert the game warns of, each with its figure under its icon, the reds in the needs' order (people, services, ground, money, business, the game's: {@link Alerts#groupOf}... |
| 107 | 1 | **type** `private record MarkWidth(String figure, int count, double inside)` | Only the latest reading per kind is measured; an unchanged redraw measures no new text nodes. |
| 118 | 17 | `AlertRow(UserInterface ui)` |  |

### laid, and drawn (lines 136-477)

| line | len | member | says |
|---:|---:|---|---|
| 147 | 19 | `void place(boolean shown, boolean wide, double left, double down, double right)` | Laid for the frame's mode and drawn for the month. |
| 168 | 1 | `Alerts.View view()` | The alerts on show, for a check: what the row was last drawn from. |
| 171 | 1 | `List<Alerts.Alert> reds()` | The reds as the marks stand, first to last: the needs' order by group, the newest first inside one. |
| 174 | 1 | `List<Alerts.Alert> ambers()` | The ambers the chip names, in the row's order (the newest first). |
| 177 | 1 | `Alerts.Kind opened()` | The kind whose card is open, or null. |
| 180 | 5 | `List<String> names()` | The chip's words for the ambers: each one's short name, as the chip lists them. |
| 187 | 11 | `private void hook()` | The row's own watchers: the stage's width (the chip's names give way as it narrows) and the scene's presses (the card is put away); Esc is Frame.escape()'s. |
| 200 | 1 | `boolean cardOpen()` | Whether a mark's card is open: Esc is the frame's then, and puts it away first (Frame.escape()). |
| 203 | 6 | `boolean openFirstCardForCheck()` | A bench's press on the first red mark: its card opens where none is open (a second press would put it away); false where no red mark is drawn. |
| 211 | 1 | `boolean compact()` | Whether the marks are drawn compact now (the figure alone), for a check. |
| 214 | 29 | `private boolean shortOfRoom()` | Choose the form from whole-mark metrics before Kept commits any children or properties. |
| 245 | 12 | `private double wholeWidth(Alerts.Alert a)` | The full box's preferred width: content, padding and border; the corner badge has a -6px right margin. |
| 258 | 5 | `private double width(String text, javafx.scene.text.Font font)` |  |
| 265 | 5 | `private void fit()` | The room between the row's left and the needs bar: past it the chip's names give way, whole names at a time, and no mark does. |
| 271 | 27 | `private void drawMarks()` |  |
| 300 | 4 | `private static void spaced(Node n, double extra)` | The room before a node, over the row's gap; none where it stands first in a group. |
| 306 | 26 | `private Node mark(Alerts.Alert a)` | One red alert's mark: its icon with its figure under it (beside it over the wide sheet), its count where the kind has several, a white ring while its card is open. |
| 334 | 13 | `private Node compactMark(Alerts.Alert a, boolean open, String tone)` | A compact mark: the figure alone on the alert's colour (the icon where it has no figure), as narrow as it and its padding; the title is the tooltip and the card's. |
| 349 | 13 | `private StackPane hands(StackPane mark, Alerts.Alert a)` | A mark's count, tooltip and its two hands: a click opens its card (a second closes it), a right click puts it away. |
| 364 | 33 | `private Node watch()` | The ambers' chip: "N alerts" over their short names; it opens Alerts on its watch list. |
| 398 | 15 | `private StackPane box(String ground, String edge, boolean open, Node inside, double side)` |  |
| 415 | 13 | `private Label badge(String n)` | How many a mark stands for, on its corner. |
| 434 | 43 | **type** `static final class Names extends Label` | The ambers' names under the chip's count: as many whole names as its width takes, and "and N more" for the rest, or none where not even one fits (the count above says how many). |
| 438 | 6 | `void set(List<String> names)` _(in AlertRow.Names)_ | The names to show, in the row's order. |
| 446 | 1 | `List<String> all()` _(in AlertRow.Names)_ | The names it was given, every one, in the row's order (what it says when the width takes them all). |
| 449 | 9 | `String fitting(double width)` _(in AlertRow.Names)_ | The words for a width: the first names that fit whole, then "and N more" for the rest ("+N" is the fold UX23 took away). |
| 459 | 5 | `private double wide(String s)` _(in AlertRow.Names)_ |  |
| 466 | 3 | `protected double computePrefWidth(double height)` _(in AlertRow.Names)_ |  |
| 471 | 5 | `protected void layoutChildren()` _(in AlertRow.Names)_ |  |

### the ambers' short names (lines 478-551)

| line | len | member | says |
|---:|---:|---|---|
| 497 | 8 | `static String shortName(Alerts.Alert a)` | What the chip calls an amber: the mockup's short words ("the highway", "idle cash", "idle", "dollar debt"), which the model has no field for ({@link Alerts.Kind#label()} is a list's name, "Government wealth", "Out of ... |
| 507 | 44 | `static String shortName(Alerts.Kind kind, String title)` | What the chip calls an amber of this kind with this title (the title's state names a wealth band); the chip's own rule, and what a check reads a name by. |

### the card a mark opens (lines 552-692)

| line | len | member | says |
|---:|---:|---|---|
| 555 | 10 | `private void toggle(Alerts.Kind kind, Node mark)` | A press on a mark: its card opens, or, where it is the one open, goes. |
| 567 | 3 | `void unpoint()` | The card put away: a second press, Esc, a press elsewhere, the page it opened, the alert put away or gone. |
| 571 | 7 | `private void close(boolean redraw)` |  |
| 580 | 5 | `private void pressed(MouseEvent e)` | A press anywhere in the window but on the row and its card: the map's, a page's. |
| 586 | 16 | `private void showCard()` |  |
| 604 | 47 | `private List<Node> card(Alerts.Alert a)` | The card: the figure in the alert's colour and its title (which opens the alert's own view), its line, since when, the page that answers it and Dismiss. |
| 653 | 12 | `private static Label button(String words, Runnable go)` | A button of the card: a chip that does its one thing. |
| 666 | 8 | `private static Label line(String text, String style)` |  |
| 676 | 3 | `private String sinceWords(Alerts.Alert a)` | "Open since Mar 1907 · 117 years": since when, and how long it has run (the Alerts page's own words for both). |
| 681 | 4 | `static String figureWords(Alerts.Reading r)` | "72%, past 75%; worse at 50%": the figure, the step it crossed and the next. |
| 687 | 5 | `static String since(Alerts.Alert a)` | "Open since Mar 1907", and "back since" where it came back later than it opened. |

### each kind's icon (lines 693-735)

| line | len | member | says |
|---:|---:|---|---|
| 696 | 39 | `static String icon(Alerts.Kind kind)` | The outline a kind is drawn by: its page's, where it has one. |

