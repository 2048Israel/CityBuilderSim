# Tour.java - 1,047 lines · 67 methods · 12 constants · interface

`ham/citybuildersim/ui/Tour.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The tutorial over the real window (TOUR1, Jerus 2026-12-10/11; eight cards since TOUR2, 2026-12-13): a layer above everything the
> window draws - the header, the rail, the console, the toasts - that shades the window, cuts a hole at one control, rings it and stands
> a card beside it. FirstHour is the one source of its cards and their words; this class only draws them, and holds the icons.
> 
> WHY THE CARDS LOOK AS THEY DO. TOUR1's card was a counter, a sentence and two buttons, eighteen times. Jerus, 2026-12-13: "the tutorial
> is worded in a way that makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more
> creative". Each card is now drawn as his approved picture draws it: an icon in a tinted square and a short title, a sentence or two, a
> row of chips with their icons (or the card's own piece: automatic building's switch, the rating's letters, the city's warnings, the
> rail's entries, the clock's keys), the dots for how far along, and its buttons. The × in the corner and Esc are the quiet way out.
> 
> AT A CARD. The card's page is opened at its home, as the rail opens it, Build on its Overview though the rail keeps Build's category
> (UserInterface.openHome), unless the tour opened that page at the card before; a control below the page's view is found and scrolled to;
> the page is laid out and scrolled so the control stands whole; the card goes beside it - below, right, above, left, the first that fits
> the window and covers none of the control - and is placed again whenever the window or the control moves (a resize, a page laid late).
> A card with no control (the investors'; the warnings' where the row has none) stands in the middle. A control the card names but the
> window cannot show (an id nobody sets) leaves the card standing in the middle with its words, so a player is never stuck:
> FirstHourCheck is what goes red.
> 
> AUTOMATIC BUILDING'S SWITCH is the real one: the card's switch and its "Turn it on" go through AutoBuilder.setOn with the decision log,
> as Build's own switch does (BuildScreen.autoStatusCard), and the page beneath is drawn again so its switch says so. Off by default
> still: the card recommends it, the player turns it on.
> 
> THE LAYER TAKES EVERYTHING. Every press, scroll and context click lands on it, so nothing beneath can be ordered or changed while it is
> up; a press of the pointer's main button on the highlighted control does what the card's main button does, and the control is not
> pressed (a right-click does nothing, as Build takes none). Keys: Enter is the card's main button, Right is Next (on the last card, its
> main button), Esc is Skip tour, every other key is swallowed (UserInterface's key filter hands them here first: Space runs no clock),
> typed characters and releases with them; a key held down acts once, until it is let go. F11 stays the window's own.
> 
> THE CLOCK AND THE SCREEN. Paused while the offer or the tour is up. Skipped, the clock is put back as it was (running at the speed it
> had, or paused); finished, the last card's button starts it at the speed it had. The first hour's seen steps are put back too, so a tour
> changes nothing of what the advice box has in hand; and when a card has opened a page, the screen on show when it began is drawn again
> (the way Continue goes back), with the selections its pages had (UserInterface.sectionsAgain). The screen comes back before the clock
> starts, so a demo at its cap stands its closing screen over it. The offer's "I'll find my way", that has opened nothing, leaves the
> screen alone. Nothing here is saved, but the switch the player turns.

**Uses:** [Palette](Palette.md) (73), [FirstHour](FirstHour.md) (60), [Icons](Icons.md) (24), [Pieces](Pieces.md) (5), [Alerts](Alerts.md) (4), [UserInterface](UserInterface.md) (3), [AutoBuilder](AutoBuilder.md) (2), [AlertRow](AlertRow.md) (2)

**Used by (2):** [FirstHourBench](FirstHourBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 165 | · what the window and the harness ask |
| 195 | · the ways in |
| 291 | · the switch |
| 313 | · begin, a card, end |
| 442 | · the cards |
| 822 | · placing |
| 940 | · finding the control, and bringing it into view |

## Enum constants

| line | constant | says |
|---:|---|---|
| 119 | `Tour.Mode.DOWN` |  |
| 119 | `Tour.Mode.OFFER` |  |
| 119 | `Tour.Mode.STOP` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 82 | `Tour.LAYER_ID` | `"tour-layer", CARD_ID = "tour-card", RING_ID = "tour-ring", WORDS_ID = "tour-...` | The ids of the tour's own nodes, for FirstHourCheck. |
| 87 | `Tour.CARD_WIDTH` | `400` | How wide a card stands (px): its title on a line, its chips two rows at most. |
| 90 | `Tour.RAIL_WIDTH` | `500` | How wide the rail's card stands (px): its eleven entries in two columns, each name with its few words on one line. |
| 93 | `Tour.OFFER_WIDTH` | `640` | How wide the offer's card stands (px): its icon, its two lines and its two buttons on one row. |
| 96 | `Tour.CARD_NARROWEST` | `340` | The narrowest a card is let be, beside a control that leaves too little room at its full width (px): the switch's row whole. |
| 99 | `Tour.NARROWER` | `40` | How much narrower each try is than the last, beside a control (px). |
| 102 | `Tour.MARGIN` | `12` | The least distance from the card to the window's edge (px). |
| 105 | `Tour.GAP` | `14` | The distance from the ring to the card standing beside it (px). |
| 108 | `Tour.RING_PAD` | `5, RING_RADIUS = 9, RING_WIDTH = 2.5` | How far the ring stands outside its control, how round its corners are, and how thick its line is (px). |
| 111 | `Tour.SHADE` | `.66` | How dark the window is shaded round the hole (the founding screen's dimmer is .72 on its backdrop). |
| 114 | `Tour.ICON_BOX` | `42, ICON = 22, CHIP_ICON = 16, RAIL_ICON = 16` | The card's icon square and its icon, a chip's icon, and a rail entry's (px). |
| 117 | `Tour.LETTER_HEIGHT` | `30` | A rating letter's chip height: the line between two letters stands at its middle (px). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 121 | `private final UserInterface ui` |  |
| 122 | `private Mode mode` |  |
| 125 | `private Pane layer` | The layer over the window: the shade, the ring and the card, in that order; null while the tour is down. |
| 126 | `private Shape shade` |  |
| 127 | `private Rectangle ring` |  |
| 128 | `private VBox card` |  |
| 129 | `private Label words` |  |
| 130 | `private Button primary, quiet` |  |
| 132 | `private List<FirstHour.Card> cards` |  |
| 133 | `private int index` |  |
| 136 | `private String opened` | The rail page the tour opened last: a card for the same page leaves it as it stands (the scroll the last card gave it). |
| 139 | `private Node control` | The control the card points at, and the hole's and the ring's box in the scene (null: none found, the card stands in the middle). |
| 140 | `private Bounds ringBox` |  |
| 143 | `private boolean startedRunning` | What the window looked like when the tour began, to put back: the clock, the first hour's seen steps and how the screen is drawn again. |
| 144 | `private final EnumSet<FirstHour.Step> seenBefore` |  |
| 145 | `private Runnable again` |  |
| 148 | `private double[] placedFor` | Where the card was last placed for: the window's size and the control's box, so a pulse places it again only when one moved. |
| 151 | `private final EnumSet<KeyCode> held` | The keys pressed and not yet let go while the tour is up: a key held down acts once, its repeats nothing (REV-TOUR2 4). |
| 154 | `private Runnable sectionsBack` | The selections the window's pages had when the tour began, to put back with its screen (REV-TOUR2 8). |
| 157 | `private boolean offerStacked` | Whether the offer is drawn stacked, its buttons under its words: a window too narrow for its one row (REV-TOUR2 6). |
| 159 | `private EventHandler<KeyEvent> keyGate` |  |
| 160 | `private Runnable pulse` |  |
| 161 | `private Scene scene` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 79 | 969 | **type** `final class Tour` | The tutorial over the real window (TOUR1, Jerus 2026-12-10/11; eight cards since TOUR2, 2026-12-13): a layer above everything the window draws - the header, the rail, the console, the toasts - that shades the window, ... |
| 119 | 1 | **type** `private enum Mode` |  |
| 163 | 1 | `Tour(UserInterface ui)` |  |

### what the window and the harness ask (lines 165-194)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 1 | `boolean up()` | Whether the offer or a card is up: the window's keys are the tour's. |
| 171 | 1 | `boolean offering()` | Whether the offer is what is up. |
| 174 | 1 | `Pane layer()` | The layer, null while the tour is down. |
| 177 | 1 | `VBox card()` | The card drawn, null while the tour is down. |
| 180 | 1 | `Rectangle ring()` | The ring on show (not visible where no control is found), null while the tour is down. |
| 183 | 1 | `Node control()` | The control the card points at, null where none is found. |
| 186 | 1 | `int index()` | The card on show (0 for the first), and how many there are. |
| 187 | 1 | `int count()` |  |
| 190 | 1 | `FirstHour.Card onShow()` | The card on show, null for the offer and while the tour is down. |
| 193 | 1 | `boolean topmost()` | Whether the layer is the last of the window's layers: nothing is drawn over it. |

### the ways in (lines 195-290)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 7 | `void offer()` | The offer, when a city is founded in a player's window (UserInterface.offerTour): its words and its two buttons, over the shaded city. |
| 207 | 5 | `void start()` | The tour from its first card: the menu's Tutorial, and the offer's. |
| 214 | 5 | `private void take()` | The offer's Show me: the first card. |
| 221 | 7 | `void next()` | Next: the offer's Show me, a card's Next (automatic building's "I'll build it myself" with it), and past the last card its button. |
| 230 | 11 | `void press()` | The main button of what is up: Show me, Next, Turn it on, or the last card's Start the city. |
| 243 | 3 | `void skip()` | Skip, one press: the offer's "I'll find my way", or a card's × (Skip tour). |
| 252 | 9 | `void key(KeyCode code)` | A key pressed while the tour is up: Enter is the main button, Right at a card is Next, Esc is Skip tour, every other is swallowed (the caller consumes it). |
| 263 | 1 | `void heldEnter()` | Enter founded the city the tour opened on, and is down: it acts on no card until it is let go (REV-TOUR2 delta 2, 1). |
| 270 | 20 | `void drop()` | The tour let go without putting anything back: another city is opening (UserInterface.leaveTheLastCity()), and the clock and the screen are its own. |

### the switch (lines 291-312)

| line | len | member | says |
|---:|---:|---|---|
| 294 | 4 | `private void turnOn()` | Automatic building on, as Build's switch turns it (AutoBuilder.setOn with the decision log). |
| 300 | 12 | `private void flip()` | The card's switch pressed: automatic building the other way, as Build's switch turns it, the page beneath and the card drawn again for it. |

### begin, a card, end (lines 313-441)

| line | len | member | says |
|---:|---:|---|---|
| 315 | 62 | `private void begin()` |  |
| 379 | 15 | `private void show(int at)` | One card: its page opened as the rail opens it (once per page), laid out, the control brought whole into view, the card beside it. |
| 396 | 1 | `private void finish()` | The last card's button: the tour over, and the clock started at the speed it had. |
| 399 | 18 | `private void end(boolean run)` | The tour over: the layer gone, the first hour's steps and the screen as they were when it began, the clock as it was or started. |
| 418 | 16 | `private void takeDown()` |  |
| 436 | 5 | `private void settle()` | The window's styles and layout brought up to date, so the page just drawn has its sizes. |

### the cards (lines 442-821)

| line | len | member | says |
|---:|---:|---|---|
| 445 | 12 | `static String iconOf(String card)` | A card's icon and its tint, by its id (Jerus's picture: the building, the shop, the bolt, the coin, the scales, the warning, the list, the flag). |
| 458 | 11 | `static String tintOf(String card)` |  |
| 471 | 19 | `static String chipIcon(String key)` | A chip's icon and its colour, by its key (FirstHour's chips: the city's five, the market's four, Policy's four). |
| 491 | 11 | `static String chipColour(String key)` |  |
| 504 | 4 | `static String letterTone(String letter)` | A rating letter's tone: the A's green, the B's that are still near investment grade amber, the rest red (Game.getCreditOutlook()'s words). |
| 509 | 35 | `private void buildCard(FirstHour.Card c)` |  |
| 545 | 25 | `private void buildOffer()` |  |
| 572 | 1 | `private double widthOf(FirstHour.Card c)` | The width a card is first tried at. |
| 575 | 9 | `private static Region square(String svg, String tint)` | The card's icon in its tinted square. |
| 586 | 11 | `private Button closeButton()` | The card's × in its corner: the quiet way out, Skip tour by its name. |
| 599 | 14 | `private static FlowPane chips(List<FirstHour.Chip> list)` | A row of chips, each its icon and its name, wrapping at the card's width. |
| 615 | 29 | `private HBox switchRow(boolean on)` | Automatic building's row: the switch as it stands (it switches, for real), its name, where it is in the game, and RECOMMENDED. |
| 646 | 31 | `private static HBox letters(List<FirstHour.Chip> list)` | The rating's letters with a line between each, the city's own filled in its tone and "yours" under it. |
| 679 | 13 | `private FlowPane warnings()` | The warnings: the city's own, the row's first (its icon, its figure and its chip's name, red or amber), or the examples, said to be. |
| 694 | 4 | `static String warningWords(Alerts.Alert a)` | A warning of the city's in the card's words: its figure where it has one, and the chip's short name for it. |
| 699 | 8 | `private static HBox warning(Alerts.Kind kind, boolean red, String text)` |  |
| 709 | 18 | `private GridPane railList(List<FirstHour.Chip> list)` | The rail's other entries in two columns, the rail's order across: each its icon on the rail, its name and a few words. |
| 729 | 21 | `private static HBox keys(List<FirstHour.Chip> list)` | The clock's keys: each key as a key cap, and what it does. |
| 752 | 16 | `private static HBox dots(int at, int of)` | How far along: a dot a card, the one on show drawn long in the accent; its words for a reader, "3 of 8". |
| 770 | 9 | `private static HBox foot(Node dots, Button quietOne, Button main)` | The card's foot: the dots at its left, its buttons at its right (the quiet one first, where it has one). |
| 781 | 1 | `private static Label label(String text, String style)` | The words as a label that wraps and is never cut short. |
| 784 | 9 | `private static Label label(String text, String style, boolean wrap)` | ...or one on a line of its own, never cut short. |
| 794 | 12 | `private static Button button(String text, boolean main)` |  |
| 808 | 13 | `private VBox cardOf(double width, Node...parts)` | The card: its parts in a column at this width, on the panel's ground and a quiet edge. |

### placing (lines 822-939)

| line | len | member | says |
|---:|---:|---|---|
| 825 | 61 | `private void place()` | The shade with its hole, the ring and the card laid for the window and the control as they stand now. |
| 888 | 9 | `private double[] beside(double w, double h, Bounds ring, double first)` | The card beside the ring at its first width, or narrower by NARROWER twice down to CARD_NARROWEST; null where none stands clear. |
| 903 | 16 | `static double[] beside(double winW, double winH, Bounds ring, double cardW, double cardH)` | Where a card of this size goes beside a ring in a window: below it, to its right, above it, to its left, in that order, the first place where the whole card stands MARGIN inside the window and GAP clear of the ring; a... |
| 920 | 1 | `private static double clamp(double v, double lo, double hi)` |  |
| 923 | 4 | `private void follow()` | A pulse's look: the card is placed again when the window or the control moved since it was. |
| 929 | 10 | `private double[] keyNow()` | The window's size and the control's box as they stand (NaN for no control), what place() was made for. |

### finding the control, and bringing it into view (lines 940-1047)

| line | len | member | says |
|---:|---:|---|---|
| 947 | 9 | `private Node current()` | The control the card names, where the window lays it: its own, the one held while it is still laid, else the first laid with the id; only where it has none, its fallback's (the goal card back on show takes the ring ba... |
| 961 | 7 | `private Node find(String id)` | The first node under the window's own layers (not this one) with this id that is laid, or null: below the page's view too, so place() can scroll it in (a short window, or a long list above automatic building's card, R... |
| 970 | 6 | `static boolean laid(Node n)` | Whether a node is laid in the window: in the scene, it and every ancestor visible, with a size. |
| 977 | 4 | `private static void walk(Node n, Consumer<Node> each)` |  |
| 983 | 5 | `static boolean shown(Node n)` | Whether a node is on show: in the scene, every ancestor visible, and some of it inside every scroller it stands in. |
| 993 | 14 | `static Bounds ringed(Node n)` | What the ring goes round: the control as the window shows it, or, for a row that takes the pointer on its children alone (a Region whose pickOnBounds is off: the alert row, laid as wide as the strip it may fill), the ... |
| 1009 | 13 | `static Bounds visibleBounds(Node n)` | A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. |
| 1027 | 15 | `private static boolean scrollInto(Node n)` | Every scroller the control stands in scrolled so it stands whole in its viewport, centred where it can be; the ones it already stands whole in are left where they are. |
| 1043 | 4 | `private boolean inCard(Object target)` |  |

