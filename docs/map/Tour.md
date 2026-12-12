# Tour.java - 581 lines · 41 methods · 8 constants · interface

`ham/citybuildersim/ui/Tour.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The tutorial over the real window (TOUR1, Jerus 2026-12-10/11): a layer above everything the window draws - the header, the
> rail, the console, the toasts - that shades the window, cuts a hole at one control, rings it and stands a small card beside it.
> FirstHour is the one source of its stops and its words; this class only shows them.
> 
> AT A STOP. The stop's page is opened as the rail opens it (UserInterface.openRail) unless the tour opened that page at the stop
> before; the page is laid out and scrolled so the control stands whole; the card goes beside it - below, right, above, left, the
> first that fits the window and covers none of the control - and is placed again whenever the window or the control moves (a
> resize, a page laid late). A control the stop names but the window cannot show (an id nobody sets, a folded console) leaves the
> card standing in the middle with its words, so a player is never stuck: FirstHourCheck is what goes red.
> 
> THE LAYER TAKES EVERYTHING. Every press, scroll and context click lands on it, so nothing beneath can be ordered or changed while
> it is up; a press on the highlighted control moves on as Next does and the control is not pressed. Keys: Enter or Right is Next,
> Esc is Skip tour, every other key is swallowed (UserInterface's key filter hands them here first: Space runs no clock), typed
> characters and releases with them. F11 stays the window's own.
> 
> THE CLOCK AND THE SCREEN. Paused while the offer or the tour is up and put back as it was (running at the speed it had, or
> paused); the first hour's seen steps are put back too, so a tour changes nothing of what the advice box has in hand; and when a
> stop has opened a page, the screen on show when it began is drawn again (the way Continue goes back). The offer's Skip, that has
> opened nothing, leaves the screen alone. Nothing here is saved.

**Uses:** [FirstHour](FirstHour.md) (15), [Palette](Palette.md) (13), [UserInterface](UserInterface.md) (3)

**Used by (2):** [FirstHourBench](FirstHourBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 119 | · what the window and the harness ask |
| 149 | · the ways in |
| 222 | · begin, a stop, end |
| 334 | · the cards |
| 404 | · placing |
| 511 | · finding the control, and bringing it into view |

## Enum constants

| line | constant | says |
|---:|---|---|
| 82 | `Tour.Mode.DOWN` |  |
| 82 | `Tour.Mode.OFFER` |  |
| 82 | `Tour.Mode.STOP` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 58 | `Tour.LAYER_ID` | `"tour-layer", CARD_ID = "tour-card", RING_ID = "tour-ring", WORDS_ID = "tour-...` | The ids of the tour's own nodes, for FirstHourCheck. |
| 62 | `Tour.CARD_WIDTH` | `320` | How wide a stop's card stands (px): three lines for a rail entry's line, and room beside them for its two buttons. |
| 65 | `Tour.OFFER_WIDTH` | `380` | How wide the offer's card stands (px): its sentence is a line longer than a stop's. |
| 68 | `Tour.CARD_NARROWEST` | `240` | The narrowest the card is let be, beside a control that leaves too little room at the full width (px). |
| 71 | `Tour.MARGIN` | `12` | The least distance from the card to the window's edge (px). |
| 74 | `Tour.GAP` | `14` | The distance from the ring to the card standing beside it (px). |
| 77 | `Tour.RING_PAD` | `5, RING_RADIUS = 9, RING_WIDTH = 2.5` | How far the ring stands outside its control, how round its corners are, and how thick its line is (px). |
| 80 | `Tour.SHADE` | `.66` | How dark the window is shaded round the hole (the founding screen's dimmer is .72 on its backdrop). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 84 | `private final UserInterface ui` |  |
| 85 | `private Mode mode` |  |
| 88 | `private Pane layer` | The layer over the window: the shade, the ring and the card, in that order; null while the tour is down. |
| 89 | `private Shape shade` |  |
| 90 | `private Rectangle ring` |  |
| 91 | `private VBox card` |  |
| 92 | `private Label words, count` |  |
| 93 | `private Button primary, quiet` |  |
| 95 | `private List<FirstHour.Stop> stops` |  |
| 96 | `private int index` |  |
| 99 | `private String opened` | The rail page the tour opened last: a stop for the same page leaves it as it stands (the scroll the last stop gave it). |
| 102 | `private Node control` | The control the stop points at, and the hole's and the ring's box in the scene (null: none found, the card stands in the middle). |
| 103 | `private Bounds ringBox` |  |
| 106 | `private boolean startedRunning` | What the window looked like when the tour began, to put back: the clock, the first hour's seen steps and how the screen is drawn again. |
| 107 | `private final EnumSet<FirstHour.Step> seenBefore` |  |
| 108 | `private Runnable again` |  |
| 111 | `private double[] placedFor` | Where the card was last placed for: the window's size and the control's box, so a pulse places it again only when one moved. |
| 113 | `private EventHandler<KeyEvent> keyGate` |  |
| 114 | `private Runnable pulse` |  |
| 115 | `private Scene scene` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 527 | **type** `final class Tour` | The tutorial over the real window (TOUR1, Jerus 2026-12-10/11): a layer above everything the window draws - the header, the rail, the console, the toasts - that shades the window, cuts a hole at one control, rings it ... |
| 82 | 1 | **type** `private enum Mode` |  |
| 117 | 1 | `Tour(UserInterface ui)` |  |

### what the window and the harness ask (lines 119-148)

| line | len | member | says |
|---:|---:|---|---|
| 122 | 1 | `boolean up()` | Whether the offer or a stop is up: the window's keys are the tour's. |
| 125 | 1 | `boolean offering()` | Whether the offer is what is up. |
| 128 | 1 | `Pane layer()` | The layer, null while the tour is down. |
| 131 | 1 | `VBox card()` | The card on show, null while the tour is down. |
| 134 | 1 | `Rectangle ring()` | The ring on show (not visible where no control is found), null while the tour is down. |
| 137 | 1 | `Node control()` | The control the stop points at, null where none is found. |
| 140 | 1 | `int index()` | The stop on show (0 for the first), and how many there are. |
| 141 | 1 | `int count()` |  |
| 144 | 1 | `FirstHour.Stop stop()` | The stop on show, null for the offer and while the tour is down. |
| 147 | 1 | `boolean topmost()` | Whether the layer is the last of the window's layers: nothing is drawn over it. |

### the ways in (lines 149-221)

| line | len | member | says |
|---:|---:|---|---|
| 152 | 7 | `void offer()` | The offer, when a city is founded in a player's window (UserInterface.offerTour): its words and its two buttons, over the shaded city. |
| 161 | 5 | `void start()` | The tour from its first stop: the menu's Tutorial, and the offer's. |
| 168 | 5 | `private void take()` | The offer's Tutorial: the first stop. |
| 175 | 7 | `void next()` | Next: the offer's Tutorial, a stop's Next, the last stop's Done. |
| 184 | 3 | `void skip()` | Skip, one press: the offer's, or a stop's Skip tour. |
| 189 | 8 | `void key(KeyCode code)` | A key pressed while the tour is up: Enter, or Right at a stop, is Next, Esc is Skip tour, every other is swallowed (the caller consumes it). |
| 203 | 18 | `void drop()` | The tour let go without putting anything back: another city is opening (UserInterface.leaveTheLastCity()), and the clock and the screen are its own. |

### begin, a stop, end (lines 222-333)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 55 | `private void begin()` |  |
| 281 | 15 | `private void show(int at)` | One stop: its page opened as the rail opens it (once per page), laid out, the control brought whole into view, the card beside it. |
| 298 | 11 | `private void end()` | The tour over: the layer gone, the first hour's steps, the screen and the clock as they were when it began. |
| 310 | 16 | `private void takeDown()` |  |
| 328 | 5 | `private void settle()` | The window's styles and layout brought up to date, so the page just drawn has its sizes. |

### the cards (lines 334-403)

| line | len | member | says |
|---:|---:|---|---|
| 336 | 11 | `private void buildStop(FirstHour.Stop s)` |  |
| 348 | 10 | `private void buildOffer()` |  |
| 360 | 8 | `private static Label label(String text, String style)` | The words as a label that wraps and is never cut short. |
| 369 | 12 | `private static Button button(String text, boolean main)` |  |
| 382 | 7 | `private static HBox buttons(Button left, Button right)` |  |
| 391 | 12 | `private VBox cardOf(double width, Node...parts)` | The card: its parts in a column at this width, on the panel's ground and the accent's edge. |

### placing (lines 404-510)

| line | len | member | says |
|---:|---:|---|---|
| 407 | 61 | `private void place()` | The shade with its hole, the ring and the card laid for the window and the control as they stand now. |
| 474 | 16 | `static double[] beside(double winW, double winH, Bounds ring, double cardW, double cardH)` | Where a card of this size goes beside a ring in a window: below it, to its right, above it, to its left, in that order, the first place where the whole card stands MARGIN inside the window and GAP clear of the ring; a... |
| 491 | 1 | `private static double clamp(double v, double lo, double hi)` |  |
| 494 | 4 | `private void follow()` | A pulse's look: the card is placed again when the window or the control moved since it was. |
| 500 | 10 | `private double[] keyNow()` | The window's size and the control's box as they stand (NaN for no control), what place() was made for. |

### finding the control, and bringing it into view (lines 511-581)

| line | len | member | says |
|---:|---:|---|---|
| 514 | 6 | `private Node current()` | The control the stop names, where the window shows it: the one held while it is still on show, else the first on show with the id, else with its fallback's. |
| 522 | 7 | `private Node find(String id)` | The first node under the window's own layers (not this one) with this id that is on show, or null. |
| 530 | 4 | `private static void walk(Node n, Consumer<Node> each)` |  |
| 536 | 5 | `static boolean shown(Node n)` | Whether a node is on show: in the scene, every ancestor visible, and some of it inside every scroller it stands in. |
| 543 | 13 | `static Bounds visibleBounds(Node n)` | A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. |
| 561 | 15 | `private static boolean scrollInto(Node n)` | Every scroller the control stands in scrolled so it stands whole in its viewport, centred where it can be; the ones it already stands whole in are left where they are. |
| 577 | 4 | `private boolean inCard(Object target)` |  |

