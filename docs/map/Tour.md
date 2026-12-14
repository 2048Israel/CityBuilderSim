# Tour.java - 1,250 lines · 87 methods · 14 constants · interface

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
> typed characters and releases with them. F11 stays the window's own. A key held down acts once, and a double-click once: each card,
> the offer and the tour's end raise the window's input fence (UserInterface.fence, InputFence), which holds back every press begun
> before them; the tour keeps no guard of its own.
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
| 168 | · what the window and the harness ask |
| 205 | · the ways in |
| 295 | · the switch |
| 317 | · begin, a card, end |
| 455 | · the cards |
| 946 | · placing |
| 1127 | · finding the control, and bringing it into view |

## Enum constants

| line | constant | says |
|---:|---|---|
| 125 | `Tour.Mode.DOWN` |  |
| 125 | `Tour.Mode.OFFER` |  |
| 125 | `Tour.Mode.STOP` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 85 | `Tour.LAYER_ID` | `"tour-layer", CARD_ID = "tour-card", RING_ID = "tour-ring", WORDS_ID = "tour-...` | The ids of the tour's own nodes, for FirstHourCheck. |
| 90 | `Tour.CARD_WIDTH` | `400` | How wide a card stands (px): its title on a line, its chips two rows at most. |
| 93 | `Tour.RAIL_WIDTH` | `500` | How wide the rail's card stands (px): its eleven entries in two columns, each name with its few words on one line. |
| 96 | `Tour.OFFER_WIDTH` | `640` | How wide the offer's card stands (px): its icon, its two lines and its two buttons on one row. |
| 99 | `Tour.CARD_NARROWEST` | `340` | The narrowest a card is let be, beside a control that leaves too little room at its full width (px): the switch's row whole. |
| 102 | `Tour.NARROWER` | `40` | How much narrower each try is than the last, beside a control (px). |
| 105 | `Tour.MARGIN` | `12` | The least distance from the card to the window's edge (px). |
| 108 | `Tour.GAP` | `14` | The distance from the ring to the card standing beside it (px). |
| 111 | `Tour.RING_PAD` | `5, RING_RADIUS = 9, RING_WIDTH = 2.5` | How far the ring stands outside its control, how round its corners are, and how thick its line is (px). |
| 114 | `Tour.PRESS_ROOM` | `24` | The middle of a ring's opening that a card laid over the ring never covers, a square this wide, or the opening where it is smaller (px). |
| 117 | `Tour.SHADE` | `.66` | How dark the window is shaded round the hole (the founding screen's dimmer is .72 on its backdrop). |
| 120 | `Tour.ICON_BOX` | `42, ICON = 22, CHIP_ICON = 16, RAIL_ICON = 16` | The card's icon square and its icon, a chip's icon, and a rail entry's (px). |
| 123 | `Tour.LETTER_HEIGHT` | `30` | A rating letter's chip height: the line between two letters stands at its middle (px). |
| 795 | `Tour.Foot.SPACE` | `10` | The space between the dots and the buttons, and between two buttons or two rows (px): the HBox's it replaced. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 127 | `private final UserInterface ui` |  |
| 128 | `private Mode mode` |  |
| 131 | `private Pane layer` | The layer over the window: the shade, the ring and the card, in that order; null while the tour is down. |
| 132 | `private Shape shade` |  |
| 133 | `private Rectangle ring` |  |
| 134 | `private VBox card` |  |
| 135 | `private Label words` |  |
| 136 | `private Button primary, quiet` |  |
| 138 | `private List<FirstHour.Card> cards` |  |
| 139 | `private int index` |  |
| 142 | `private String opened` | The rail page the tour opened last: a card for the same page leaves it as it stands (the scroll the last card gave it). |
| 145 | `private Node control` | The control the card points at, and the hole's and the ring's box in the scene (null: none found, the card stands in the middle). |
| 146 | `private Bounds ringBox` |  |
| 149 | `private boolean startedRunning` | What the window looked like when the tour began, to put back: the clock, the first hour's seen steps and how the screen is drawn again. |
| 150 | `private final EnumSet<FirstHour.Step> seenBefore` |  |
| 151 | `private Runnable again` |  |
| 154 | `private double[] placedFor` | Where the card was last placed for: the window's size and the control's box, so a pulse places it again only when one moved. |
| 157 | `private Runnable sectionsBack` | The selections the window's pages had when the tour began, to put back with its screen (REV-TOUR2 8). |
| 160 | `private boolean offerStacked` | Whether the offer is drawn stacked, its buttons under its words: a window too narrow for its one row (REV-TOUR2 6). |
| 162 | `private EventHandler<KeyEvent> keyGate` |  |
| 163 | `private Runnable pulse` |  |
| 164 | `private Scene scene` |  |
| 796 | `private final Node dots` |  |
| 797 | `private final List<Button> buttons` |  |
| 914 | `private ScrollPane cramped` | The card's middle (its words and body) in a scroller, where a window too short for the whole card has put it (REV-TOUR2 delta 10); null while it is not. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1169 | **type** `final class Tour` | The tutorial over the real window (TOUR1, Jerus 2026-12-10/11; eight cards since TOUR2, 2026-12-13): a layer above everything the window draws - the header, the rail, the console, the toasts - that shades the window, ... |
| 125 | 1 | **type** `private enum Mode` |  |
| 166 | 1 | `Tour(UserInterface ui)` |  |

### what the window and the harness ask (lines 168-204)

| line | len | member | says |
|---:|---:|---|---|
| 171 | 1 | `boolean up()` | Whether the offer or a card is up: the window's keys are the tour's. |
| 174 | 1 | `boolean offering()` | Whether the offer is what is up. |
| 177 | 1 | `Pane layer()` | The layer, null while the tour is down. |
| 180 | 1 | `VBox card()` | The card drawn, null while the tour is down. |
| 183 | 1 | `Rectangle ring()` | The ring on show (not visible where no control is found), null while the tour is down. |
| 186 | 1 | `Node control()` | The control the card points at, null where none is found. |
| 189 | 1 | `int index()` | The card on show (0 for the first), and how many there are. |
| 192 | 5 | `String inputMeaning()` | What a key or a click means on the tutorial (UserInterface.inputMeaning()): the offer or the card up, its words, its buttons and the control its ring is on. |
| 197 | 1 | `int count()` |  |
| 200 | 1 | `FirstHour.Card onShow()` | The card on show, null for the offer and while the tour is down. |
| 203 | 1 | `boolean topmost()` | Whether the layer is the last of the window's layers: nothing is drawn over it. |

### the ways in (lines 205-294)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 7 | `void offer()` | The offer, when a city is founded in a player's window (UserInterface.offerTour): its words and its two buttons, over the shaded city. |
| 217 | 5 | `void start()` | The tour from its first card: the menu's Tutorial, and the offer's. |
| 224 | 5 | `private void take()` | The offer's Show me: the first card. |
| 231 | 7 | `void next()` | Next: the offer's Show me, a card's Next (automatic building's "I'll build it myself" with it), and past the last card its button. |
| 240 | 11 | `void press()` | The main button of what is up: Show me, Next, Turn it on, or the last card's Start the city. |
| 253 | 3 | `void skip()` | Skip, one press: the offer's "I'll find my way", or a card's × (Skip tour). |
| 261 | 8 | `void key(KeyCode code)` | A key pressed while the tour is up: Enter is the main button, Right at a card is Next, Esc is Skip tour, every other is swallowed (the caller consumes it). |
| 275 | 19 | `void drop()` | The tour let go without putting anything back: another city is opening (UserInterface.leaveTheLastCity()), and the clock and the screen are its own. |

### the switch (lines 295-316)

| line | len | member | says |
|---:|---:|---|---|
| 298 | 4 | `private void turnOn()` | Automatic building on, as Build's switch turns it (AutoBuilder.setOn with the decision log). |
| 304 | 12 | `private void flip()` | The card's switch pressed: automatic building the other way, as Build's switch turns it, the page beneath and the card drawn again for it. |

### begin, a card, end (lines 317-454)

| line | len | member | says |
|---:|---:|---|---|
| 319 | 62 | `private void begin()` |  |
| 383 | 15 | `private void show(int at)` | One card: its page opened as the rail opens it (once per page), laid out, the control brought whole into view, the card beside it. |
| 400 | 7 | `static boolean inOpening(javafx.geometry.Bounds box, double x, double y)` | Whether a point is in a ring's opening: inside its line, the line's inner edge rounded as the line is (RING_RADIUS less half of RING_WIDTH). |
| 409 | 1 | `private void finish()` | The last card's button: the tour over, and the clock started at the speed it had. |
| 412 | 18 | `private void end(boolean run)` | The tour over: the layer gone, the first hour's steps and the screen as they were when it began, the clock as it was or started. |
| 431 | 16 | `private void takeDown()` |  |
| 449 | 5 | `private void settle()` | The window's styles and layout brought up to date, so the page just drawn has its sizes. |

### the cards (lines 455-945)

| line | len | member | says |
|---:|---:|---|---|
| 458 | 12 | `static String iconOf(String card)` | A card's icon and its tint, by its id (Jerus's picture: the building, the shop, the bolt, the coin, the scales, the warning, the list, the flag). |
| 471 | 11 | `static String tintOf(String card)` |  |
| 484 | 19 | `static String chipIcon(String key)` | A chip's icon and its colour, by its key (FirstHour's chips: the city's five, the market's four, Policy's four). |
| 504 | 11 | `static String chipColour(String key)` |  |
| 517 | 4 | `static String letterTone(String letter)` | A rating letter's tone: the A's green, the B's that are still near investment grade amber, the rest red (Game.getCreditOutlook()'s words). |
| 522 | 35 | `private void buildCard(FirstHour.Card c)` |  |
| 558 | 25 | `private void buildOffer()` |  |
| 585 | 1 | `private double widthOf(FirstHour.Card c)` | The width a card is first tried at. |
| 588 | 9 | `private static Region square(String svg, String tint)` | The card's icon in its tinted square. |
| 599 | 11 | `private Button closeButton()` | The card's × in its corner: the quiet way out, Skip tour by its name. |
| 612 | 14 | `private static FlowPane chips(List<FirstHour.Chip> list)` | A row of chips, each its icon and its name, wrapping at the card's width. |
| 628 | 29 | `private HBox switchRow(boolean on)` | Automatic building's row: the switch as it stands (it switches, for real), its name, where it is in the game, and RECOMMENDED. |
| 659 | 31 | `private static HBox letters(List<FirstHour.Chip> list)` | The rating's letters with a line between each, the city's own filled in its tone and "yours" under it. |
| 692 | 13 | `private FlowPane warnings()` | The warnings: the city's own, the row's first (its icon, its figure and its chip's name, red or amber), or the examples, said to be. |
| 707 | 4 | `static String warningWords(Alerts.Alert a)` | A warning of the city's in the card's words: its figure where it has one, and the chip's short name for it. |
| 712 | 8 | `private static HBox warning(Alerts.Kind kind, boolean red, String text)` |  |
| 722 | 18 | `private GridPane railList(List<FirstHour.Chip> list)` | The rail's other entries in two columns, the rail's order across: each its icon on the rail, its name and a few words. |
| 742 | 21 | `private static HBox keys(List<FirstHour.Chip> list)` | The clock's keys: each key as a key cap, and what it does. |
| 765 | 16 | `private static HBox dots(int at, int of)` | How far along: a dot a card, the one on show drawn long in the accent; its words for a reader, "3 of 8". |
| 783 | 3 | `private static Foot foot(Node dots, Button quietOne, Button main)` | The card's foot: the dots at its left, its buttons at its right (the quiet one first, where it has one), reflowed as the card's width needs (Foot). |
| 793 | 76 | **type** `private static final class Foot extends Pane` | The card's foot laid for its width: the dots at the left and the buttons at the right on one row where they fit; where they do not, the buttons on a row of their own under the dots, at the right; and where even the bu... |
| 799 | 6 | `Foot(Node dots, List<Button> buttons)` _(in Tour.Foot)_ |  |
| 806 | 1 | `public Orientation getContentBias()` _(in Tour.Foot)_ |  |
| 808 | 5 | `private double buttonsWide()` _(in Tour.Foot)_ |  |
| 814 | 5 | `private double tallest()` _(in Tour.Foot)_ |  |
| 821 | 4 | `private int rows(double w)` _(in Tour.Foot)_ | The rows at this inner width (-1: any): 1, the dots and the buttons; 2, the buttons under the dots; more, each button on its own. |
| 826 | 5 | `protected double computeMinWidth(double h)` _(in Tour.Foot)_ |  |
| 832 | 1 | `protected double computePrefWidth(double h)` _(in Tour.Foot)_ |  |
| 834 | 1 | `protected double computeMinHeight(double w)` _(in Tour.Foot)_ |  |
| 836 | 6 | `protected double computePrefHeight(double w)` _(in Tour.Foot)_ |  |
| 843 | 25 | `protected void layoutChildren()` _(in Tour.Foot)_ |  |
| 871 | 1 | `private static Label label(String text, String style)` | The words as a label that wraps and is never cut short. |
| 874 | 9 | `private static Label label(String text, String style, boolean wrap)` | ...or one on a line of its own, never cut short. |
| 884 | 12 | `private static Button button(String text, boolean main)` |  |
| 898 | 14 | `private VBox cardOf(double width, Node...parts)` | The card: its parts in a column at this width, on the panel's ground and a quiet edge. |
| 917 | 10 | `private void uncramp()` | The card's middle put back in the card as it was built, so place() measures the whole card. |
| 929 | 16 | `private void cramp()` | The card's middle, between its head and its foot, in a scroller that takes what height the card is given less theirs: the head and the buttons stay whole. |

### placing (lines 946-1126)

| line | len | member | says |
|---:|---:|---|---|
| 949 | 71 | `private void place()` | The shade with its hole, the ring and the card laid for the window and the control as they stand now. |
| 1022 | 9 | `private double[] beside(double w, double h, Bounds ring, double first)` | The card beside the ring at its first width, or narrower by NARROWER twice down to CARD_NARROWEST; null where none stands clear. |
| 1033 | 3 | `private static double[] widths(double first)` | The widths a card is tried at beside a control: its first, then narrower by NARROWER twice, down to CARD_NARROWEST. |
| 1038 | 10 | `private double[] docked(double w, double h, Bounds ring, double first)` | The card over a ring nothing beside it has room for, at whichever of beside's widths covers least of the ring; null where none leaves pressRoom free. |
| 1054 | 14 | `static double[] docked(double winW, double winH, Bounds ring, double cardW, double cardH)` | Where a card of this size goes in a window with no room beside the ring: at a corner of the window, or against a side across the ring's middle, MARGIN inside, wherever it covers least of the ring's box and none of pre... |
| 1070 | 4 | `static Bounds pressRoom(Bounds ring)` | The middle of a ring's opening a card never covers where a place leaves it free: PRESS_ROOM square round its centre, or the opening where that is smaller. |
| 1076 | 3 | `static boolean within(Bounds b, double w, double h)` | Whether a box lies wholly in a window of this size. |
| 1081 | 3 | `private static double covers(double x, double y, double w, double h, Bounds b)` | How much of a box a card at (x, y) of this size covers (px squared). |
| 1090 | 16 | `static double[] beside(double winW, double winH, Bounds ring, double cardW, double cardH)` | Where a card of this size goes beside a ring in a window: below it, to its right, above it, to its left, in that order, the first place where the whole card stands MARGIN inside the window and GAP clear of the ring; a... |
| 1107 | 1 | `private static double clamp(double v, double lo, double hi)` |  |
| 1110 | 4 | `private void follow()` | A pulse's look: the card is placed again when the window or the control moved since it was. |
| 1116 | 10 | `private double[] keyNow()` | The window's size and the control's box as they stand (NaN for no control), what place() was made for. |

### finding the control, and bringing it into view (lines 1127-1250)

| line | len | member | says |
|---:|---:|---|---|
| 1134 | 9 | `private Node current()` | The control the card names, where the window lays it: its own, the one held while it is still laid, else the first laid with the id; only where it has none, its fallback's (the goal card back on show takes the ring ba... |
| 1148 | 7 | `private Node find(String id)` | The first node under the window's own layers (not this one) with this id that is laid, or null: below the page's view too, so place() can scroll it in (a short window, or a long list above automatic building's card, R... |
| 1157 | 6 | `static boolean laid(Node n)` | Whether a node is laid in the window: in the scene, it and every ancestor visible, with a size. |
| 1164 | 4 | `private static void walk(Node n, Consumer<Node> each)` |  |
| 1170 | 5 | `static boolean shown(Node n)` | Whether a node is on show: in the scene, every ancestor visible, and some of it inside every scroller it stands in. |
| 1180 | 14 | `static Bounds ringed(Node n)` | What the ring goes round: the control as the window shows it, or, for a row that takes the pointer on its children alone (a Region whose pickOnBounds is off: the alert row, laid as wide as the strip it may fill), the ... |
| 1199 | 19 | `static Bounds visibleBounds(Node n)` | A node's box in the scene as far as the window and the scrollers it stands in show it; null where they show none of it. |
| 1223 | 15 | `private static boolean scrollInto(Node n)` | Every scroller the control stands in scrolled so it stands whole in its viewport, centred where it can be; the ones it already stands whole in are left where they are. |
| 1239 | 4 | `private boolean inCard(Object target)` |  |
| 1245 | 5 | `private boolean onControl(Object target)` | Whether a node of the card is, or stands in, one of its controls: a button, or automatic building's switch. |

