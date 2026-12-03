# AlertRow.java - 317 lines · 17 methods · 7 constants · interface

`ham/citybuildersim/ui/AlertRow.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The alert row (UX3): a mark for every open condition the game warns of, under the strip beside the panel, bad before
> warnings and the newest first, with the card the pointer brings up and the two hands a mark takes.
> 
> <p>WHY. The same warning stood in up to four places: a row behind the header's "Needs you" chip, a toast, a line of the
> inbox and a card repeated on every page of the Bank or of Trade. UX1's study drew one mark for it (docs/queue/UX1-notes.md,
> section 5 and mockup 7), Jerus's P2: "click on it and then deals with the concern, or dismiss the concern". What is on
> the row is {@link Alerts}' to say; nothing here measures anything.
> 
> <p>HOW. {@link Frame} lays it with the rest of the frame at every draw: on the map and beside the panel it stands under
> the strip, {@link #MARK} px marks; over the wide sheet, which has no room beside it, it stands at the right of the path
> line with {@link #WIDE_MARK} px ones, so it is on every page of the city and covers none. The marks are drawn kept, a
> scope a kind: a month that changes no alert changes no node of it.

**Uses:** [Icons](Icons.md) (35), [Palette](Palette.md) (33), [Kept](Kept.md) (30), [Alerts](Alerts.md) (18), [Pieces](Pieces.md) (3), [UserInterface](UserInterface.md) (2), [Frame](Frame.md) (2), [CityCalendar](CityCalendar.md) (2)

**Used by (6):** [AlertsScreen](AlertsScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [MapCards](MapCards.md), [PageDock](PageDock.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 96 | · laid, and drawn |
| 199 | · the card under the pointer |
| 275 | · each kind's icon |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `AlertRow.MARK` | `38` | A mark's side, on the map and beside the panel. |
| 39 | `AlertRow.WIDE_MARK` | `28` | ...and in the path line over the wide sheet, which is 40 px tall. |
| 42 | `AlertRow.GAP` | `8` | The room between two marks. |
| 45 | `AlertRow.TOP` | `10, LEFT = 12` | The room between the strip and the row, and between the rail or the panel and its first mark. |
| 48 | `AlertRow.TIP_WIDTH` | `290` | The card under a mark the pointer is on. |
| 51 | `AlertRow.CLOSE_ROOM` | `52, FOLD_ROOM = 152` | The room the path line's own buttons take at the wide sheet's right: close, and "Back to the panel" where the page has one. |
| 54 | `AlertRow.WARN_GROUND` | `"#2c2614", WARN_EDGE = "#8a6d1f"` | A warning's ground, edge and icon; a bad one's are the alert grounds and BAD_SOFT (Palette). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `private final UserInterface ui` |  |
| 59 | `final HBox row` | The marks, over the map and the sheet; not picked between them. |
| 62 | `final VBox tip` | The card the pointer brings up, over everything on the stage; never picked. |
| 64 | `final Kept.Pool pool` |  |
| 65 | `private final Kept.Pool tipPool` |  |
| 68 | `private Alerts.View view` | The row as it was last drawn, or null on the menu and in cinematic mode. |
| 71 | `private Object pointed` | The mark the pointer is on: a kind, "+" for the fold, or null. |
| 72 | `private Node pointedMark` |  |
| 75 | `private boolean small` | How it is laid: the margin and the marks' side, set only when they change. |
| 76 | `private Insets margin` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 285 | **type** `final class AlertRow` | The alert row (UX3): a mark for every open condition the game warns of, under the strip beside the panel, bad before warnings and the newest first, with the card the pointer brings up and the two hands a mark takes. |
| 78 | 17 | `AlertRow(UserInterface ui)` |  |

### laid, and drawn (lines 96-198)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 16 | `void place(boolean shown, boolean wide, double left, double down, double right)` | Laid for the frame's mode and drawn for the month. |
| 125 | 1 | `Alerts.View view()` | The alerts on show, for a check: what the row was last drawn from. |
| 127 | 8 | `private void drawMarks()` |  |
| 137 | 16 | `private Node mark(Alerts.Alert a)` | One alert's mark: its icon on red or amber, its count where the kind has several, a white ring while it is the one open. |
| 155 | 15 | `private Node fold()` | The "+N" mark: the rest of the row, folded; it opens the whole list. |
| 171 | 12 | `private StackPane box(String ground, String edge, boolean open, Node inside)` |  |
| 185 | 13 | `private Label badge(String n, boolean bad)` | How many a mark stands for, on its corner. |

### the card under the pointer (lines 199-274)

| line | len | member | says |
|---:|---:|---|---|
| 201 | 5 | `private void point(Object what, Node mark)` |  |
| 208 | 5 | `void unpoint()` | The card put away: the pointer has left, the mark has gone, or its click was taken. |
| 214 | 16 | `private void showTip()` |  |
| 231 | 10 | `private List<Node> card(Alerts.Alert a)` |  |
| 242 | 10 | `private List<Node> foldCard()` |  |
| 253 | 8 | `private static Label line(String text, String style)` |  |
| 263 | 4 | `static String figureWords(Alerts.Reading r)` | "72%, past 75%; worse at 50%": the figure, the step it crossed and the next. |
| 269 | 5 | `static String since(Alerts.Alert a)` | "Open since Mar 1907", and "back since" where it came back later than it opened. |

### each kind's icon (lines 275-317)

| line | len | member | says |
|---:|---:|---|---|
| 278 | 39 | `static String icon(Alerts.Kind kind)` | The outline a kind is drawn by: its page's, where it has one. |

