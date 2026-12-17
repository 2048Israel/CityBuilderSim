# Kept.java - 2,319 lines · 180 methods · 32 constants · interface

`ham/citybuildersim/ui/Kept.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a
> screen's code made at its last draw, handed back to the same code, in the order it asks for
> them, at the next - so a month that lands sets its figures on the page on show instead of
> throwing the page away and building another.
> 
> <p>WHY. Before 0.8.26 every screen was drawn by emptying the page and building it afresh
> (UserInterface.clearMenu()), on every month the clock redraws; since KP7 every rail screen is
> kept, and only the menu's own screens are still built that way. A node new to the scene is
> styled from nothing - its skin made, every CSS property looked up - then laid out with its
> text measured, then given a peer for the renderer; a node kept in place pays none of that,
> and a label whose text is unchanged is not even laid out again. At month 4,000 of the
> playtest's city a redraw of People cost 57 ms on the FX thread, of which 36 ms were the new
> nodes' CSS, layout and sync and most of the rest making them (the study's probe). The way
> out the brief named - each screen written twice, once to build and once to update - would
> have been two code paths for every figure, free to drift apart. Here there is one: the
> screen's own drawing code runs every time, and only where its nodes come from changes.
> 
> <p>HOW. A screen draws inside {@link #draw(Pool, Runnable)}. Every node its code makes comes
> through here - {@code Kept.label("12,576")}, {@code Kept.column(8)}, {@code Kept.of(Mirror.class,
> Mirror::new)} - and inside a draw each call hands back the next node of that class the same
> scope made last time, or a new one if it made fewer. Outside a draw every call is a new node,
> exactly as {@code new} was, so a helper shared with screens not yet kept is unchanged for them.
> <ul>
> <li>The boxes are this class's own (Column, Row, Stack, Grid, Flow, Plain). While a draw is
> on, a box's getChildren() is a list of the draw's own; when the draw ends each box's real
> children are set from it in ONE call, and only where it differs. A node left in place is never
> taken off the scene, and that is what keeps its style: cleared and added back in two steps
> the same nodes cost People 20 ms (the study's ReaddProbe).</li>
> <li>Rows that come and go are a scope each, keyed by what they show
> ({@code Kept.scope(sector, () -> row(sector))}): a row that goes takes its own nodes with it,
> and the rows after it keep theirs. A card is a scope too, so a chip that appears in one card
> does not shift every label below it onto a neighbour's. A row the model writes in some months and
> not in others (a tax's slice of a ring, a step of a bridge) is a {@link #parkedScope}: its nodes
> wait, off the page, for the month it comes back, and are handed back as any kept node is.</li>
> <li>A node handed back loses, at the draw's end, what the code did not give it this time - its click and hover
> handlers, its action, its cursor, visibility, opacity, disabling and tooltip - where the code
> set them (a value an inline style set is the style's, and left alone); so a row clickable last
> month and not this one does not keep last month's click.</li>
> <li>A stock node's sizes (min, preferred and max, wide and high, of a JavaFX class's node, as
> label() and region() hand out) are the draw's that set them, not the node's (KMW1): a node handed
> back to other code than set them - a page whose rows before it came or went, so the third label
> of a scope is another call's label - loses at the draw's end the sizes its last draw's code set
> and this draw's did not. A size the node was born with, or one a listener set between draws, is
> the node's own and stays; and a node of the game's own class keeps all its sizes, which its class
> sets by its own rule (HousingPane its height only when its picture changes); see {@link #loosen}.</li>
> <li>Two of JavaFX's own states no draw sets (KLB1): a Label emptied after it had words keeps its skin's wrap size, so it comes
> from {@link #newLabel}, here and in a picture that keeps labels of its own, whose text goes with its words; and a Text's height
> depends on what labels the JVM laid out with its words before, so a Text on its own comes from {@link #text}, a centred line's
> height always.</li>
> <li>A picture of the game's own (Mirror, SegmentBar...) is kept with its children and told its
> new figures through a method of its own; its constructor makes its children with new, never
> through here, since it runs once in the picture's life.</li>
> </ul>
> 
> <p>THE RULES for code drawn kept, which KeptCheck holds by comparing the kept page with a page
> built new, month after month: a node is made through here, never with new; a value set on a
> node under a condition is set on both sides of it; a list on a node (points, path elements,
> column constraints, style classes) is set, never added to; a listener or event handler added
> to a node is added once ({@link #isNew}) or through {@link #play}/{@link #tip}; and the page
> reaches the window through UserInterface.setPage(), not rootMenu.getChildren().add().
> ... (12 more lines in the source)

**Uses:** [UserInterface](UserInterface.md) (7), [MoneyDraft](MoneyDraft.md) (4), [Game](Game.md) (1)

**Used by (85):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowScreenCheck](BorrowScreenCheck.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CapChips](CapChips.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChartBench](ChartBench.md), [ConsoleBench](ConsoleBench.md), [ConstructionScreen](ConstructionScreen.md), [CreditRulesPane](CreditRulesPane.md), [DemoEndScreen](DemoEndScreen.md), [EarthMemory](EarthMemory.md), [EconomyPage](EconomyPage.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [FundingPageCheck](FundingPageCheck.md), [GoalCard](GoalCard.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HeadlineTile](HeadlineTile.md), [HistoryScreen](HistoryScreen.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [InfrastructureScreen](InfrastructureScreen.md), [InputFence](InputFence.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptBench](KeptBench.md), [KeptSizesBench](KeptSizesBench.md), [KeptTextBench](KeptTextBench.md), [Ladder](Ladder.md), [LandScreen](LandScreen.md), [Levers](Levers.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [ReplayMode](ReplayMode.md), [ResearchScreen](ResearchScreen.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [Settings](Settings.md), [SheetTable](SheetTable.md), [Statement](Statement.md), [StatementView](StatementView.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [ToastRoom](ToastRoom.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WalkRows](WalkRows.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 123 | THE POOL, THE DRAW AND THE SCOPES |
| 479 | · a node's sizes are its draw's (KMW1) |
| 615 | THE BOXES: their children are the draw's own list while a draw is on |
| 880 | THE NODES, AS THE CODE ASKS FOR THEM |
| 1018 | WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE |
| 1067 | THE PLAYER'S HAND (KP2): a control on a kept page is not set under it |
| 1146 | · THE UNITS MOVED: a focused box let go (REV-CUR1 delta 3, A, 2026-12-14) |
| 1162 | · THE PRESS: the money's epoch belongs to a press, not to a control (REV-CUR1 delta 5, 2026-12-14) |
| 1201 | · THE REFORM: a reform aborts all input in flight (REV-CUR1 delta 6, A, 2026-12-14) |
| 1515 | · THE GESTURE: the money's epoch is taken as a gesture begins and carried to what it runs (REV-CUR1 delta 7, 2026-12-15) |
| 1758 | · THE PLACE: a kept page holds the words in view across its draw (UX2, F3, 2026-11-29) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 204 | `Kept.PARKED_MAX` | `48` | The most scopes a scope parks (parkedScope()): rows are keyed by what they say, and a few dozen is every row a page has had in a year. |
| 485 | `Kept.SIZES` | `6` | The sizes a node's draw owns, by bit: min, preferred and max width, then the same three high. |
| 487 | `Kept.OWNED` | `"kept.owned"` | The key a node keeps, in its properties, the sizes its last draw's code set (a bit each, SIZES' order); absent for none. |
| 501 | `Kept.STOCK` | `new ClassValue<>() { @ Override protected Boolean computeValue(Class<?> c) { ...` | stock()'s answer for each class, worked out once. |
| 1023 | `Kept.TOOLTIP` | `"javafx.scene.control.Tooltip"` | The key Tooltip.install() keeps a node's tooltip under in its properties: what tipOf() reads. |
| 1025 | `Kept.ANIMATION` | `"kept.animation"` | The key play() keeps a node's last animation under in its properties, to stop it before the next. |
| 1072 | `Kept.HELD` | `"kept.held"` | The key grip() keeps a node's "held" flag under, and the marker that it has been gripped. |
| 1073 | `Kept.GRIP` | `"kept.grip"` |  |
| 1154 | `Kept.UNITS` | `"kept.units"` | The property a field keeps the count it was last drawn at. |
| 1193 | `Kept.ARMED` | `"kept.armed", BY_MOUSE = "kept.byMouse", BY_KEY = "kept.byKey.", LET_GO = "ke...` | The properties an armed control keeps: that it is armed, the mouse's press, each key's press, and the press its last release let go of. |
| 1211 | `Kept.ABORTED` | `Integer.MIN_VALUE` | What a press ended by the window's focus leaving keeps in place of its epoch: what is left of it does nothing. |
| 1214 | `Kept.CLICK_OFF` | `"kept.clickOff", ACTION_OFF = "kept.actionOff", TYPED_OFF = "kept.typedOff"` | A release's click and a key release's action that do nothing (a press over without them), and what an aborted key's repeats type. |
| 1217 | `Kept.live` | `java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The controls a press is on or a draw's handler waits on, held weakly: what a reform aborts and the window's focus leaving ends. |
| 1341 | `Kept.FOCUS_WATCHED` | `"kept.focusWatched"` | A window's focus watched, once: leaving it ends every mouse press on record (focusLost()). |
| 1430 | `Kept.WHEN_LET_GO` | `"kept.whenLetGo"` | What a draw gave a control the hand was on, by the property it sets: put in as the press ends (whenLetGo()). |
| 1526 | `Kept.NONE` | `Integer.MAX_VALUE` | No gesture: an event from code. |
| 1529 | `Kept.mouseIn` | `new java.util.EnumMap<>(MouseButton.class)` | The epoch each mouse button's last press began in, and the buttons down. |
| 1530 | `Kept.mouseDown` | `java.util.EnumSet.noneOf(MouseButton.class)` |  |
| 1536 | `Kept.keyIn` | `new java.util.EnumMap<>(javafx.scene.input.KeyCode.class)` | The epoch each key down began in: its first press; its repeats are the same gesture. |
| 1539 | `Kept.shownIn` | `new java.util.WeakHashMap<>()` | The epoch a popup or a dialog on show was opened in. |
| 1542 | `Kept.focusIn` | `new java.util.WeakHashMap<>(), typedIn = new java.util.WeakHashMap<>()` | The epoch a box took the focus in, and the epoch its digits were begun in: the older of each typed change since a draw set it. |
| 1554 | `Kept.ungated` | `new ArrayList<>()` | What the watch saw: inputs that moved the city's money with no money-moving call passing the gate. |
| 1685 | `Kept.BOXES_WATCHED` | `"kept.boxesWatched", TYPING_WATCHED = "kept.typingWatched", WINDOW_WATCHED = ...` |  |
| 1761 | `Kept.AT_END` | `1e-9` | A scroller's vvalue within this fraction of its span of an end is at that end: the end it was set to, to the float. |
| 1764 | `Kept.QUIET_PULSES` | `2` | Frames in a row that move no held scroller's content or window before a kept draw's hold lets go: its layout has settled. |
| 1767 | `Kept.MAX_PULSES` | `60` | The most frames a kept draw's hold lasts, settled or not (a second at sixty frames), so a page that never stops moving is let go. |
| 1826 | `Kept.Places.PENDING` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The holds waiting for their layout to settle, on the FX thread: a kept draw's, and a toast's beside it where the draw's does not hold the page (across()). |
| 1832 | `Kept.Places.KEPT` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | Every scroller a kept page has made (Kept.of() files each, kept or new), held weakly: the ones a draw looks among for those under its page, so it never walks the page's nodes (12,725 on Build > Industry, 1.8 ms a month). |
| 1835 | `Kept.Places.GRIPPED` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The scrollers whose bar a mouse button holds, or whose content where they pan: any button, from its press until no button is down (heed()). |
| 1838 | `Kept.Places.GRIP` | `e -> { if(!(e.getSource() instanceof ScrollPane sp) \| \| ! grips(sp, e.getTarg...` | Hears a press that takes hold of a watched scroller. |
| 1846 | `Kept.Places.LOOSE` | `e -> { if(! e.isPrimaryButtonDown() & & ! e.isSecondaryButtonDown() & & ! e.i...` | Hears a mouse event anywhere in the scene with no button down: nothing is held after all. |
| 1852 | `Kept.Places.GONE` | `(o, was, now) -> { if(! Boolean.TRUE.equals(now)) GRIPPED.clear(); }` | Hears the window lose its focus, or a held scroller leave its scene: a release after either may never come. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 129 | `private Scope root` |  |
| 131 | `private int draws` | Draws served since the pool last started afresh: 0 means the next draw makes every node new. |
| 133 | `private int lastMade, lastKept` | At the last draw: the nodes it made new, and the nodes it handed back (what KeptCheck counts). |
| 135 | `private long madeTotal, totalDraws` | Lifetime totals, so several draws in one redraw cannot hide the earlier draws' allocations. |
| 164 | `private Map<Class<?>, List<Node>> made` |  |
| 165 | `private Map<Class<?>, List<Node>> making` |  |
| 166 | `private final Map<Class<?>, Integer> taken` |  |
| 167 | `private Map<Object, Scope> inner` |  |
| 168 | `private Map<Object, Scope> innerMaking` |  |
| 173 | `private final java.util.LinkedHashMap<Object, Scope> parkedKeys` | The inner scopes parkedScope() was asked for, the least recently asked first (an access-ordered map: asking again moves a key to the end), so a scope that has more than PARKED_MAX lets go the eldest and never an arbit... |
| 209 | `final Draw outer` | The draw this one was begun inside, or null (UP2: a draw of another pool within a draw). |
| 210 | `final ArrayDeque<Scope> scopes` |  |
| 211 | `final List<Scope> begun` |  |
| 212 | `final List<Staging> staged` |  |
| 213 | `final List<Node> handedBack` |  |
| 214 | `final Set<Node> made` |  |
| 215 | `final Set<Node> tipped` |  |
| 216 | `final Set<Property<?>> given` |  |
| 217 | `final Map<Node, Scene> detached` |  |
| 219 | `final Map<Region, Integer> sizes` | A handed-back node's sizes at its hand-back (KMW1): the ones code had set, and of those the ones loosened (see loosen()). |
| 221 | `final Map<Region, Integer> born` | The sizes a node made new was born with: its constructor's, its own for life. |
| 235 | `private static Draw drawing` | The draw on now, or null: then every call here makes a new node. |
| 237 | `private static Draw settling` | The draw whose staged lists are committing, when constructors must behave outside a draw. |
| 240 | `static Consumer<Node> layoutObserver` | Bench observation of JavaFX layout requests, null during ordinary play (FX thread only). |
| 242 | `static Consumer<Node> sizeObserver` | The preferred-size convenience setter bypasses Parent.requestLayout; observe its calls directly. |
| 647 | `private ObservableList<Node> stage` |  |
| 678 | `private ObservableList<Node> stage` |  |
| 709 | `private ObservableList<Node> stage` |  |
| 740 | `private ObservableList<Node> stage` |  |
| 771 | `private ObservableList<Node> stage` |  |
| 805 | `private ObservableList<Node> stage` |  |
| 806 | `private ObservableList<ColumnConstraints> columns` |  |
| 807 | `private ObservableList<RowConstraints> rows` |  |
| 1151 | `private static int unitsMoved` | How many times the units have moved under the window's boxes. |
| 1172 | `private static java.lang.ref.WeakReference<UserInterface> window` | The window whose money the presses read, held weakly: a window closed is let go, never kept by a static here. |
| 1367 | `private static java.lang.ref.WeakReference<Object> seenGame` | The game and the money's epoch the window's input was last seen in: a reform since aborts what is in flight. |
| 1368 | `private static int seenEpoch` |  |
| 1371 | `private static boolean foundInFlight` | Whether the last reform found input in flight: a mouse press or a key held on a control. |
| 1489 | `private static int lettingIn` | The press being let go while its action runs (letGo()): a draft set there is stamped with it. |
| 1545 | `private static int[] delivering` | The gestures of the events being delivered, innermost last, the outermost event; and the one a deferred step carries. |
| 1546 | `private static int depth` |  |
| 1547 | `private static javafx.event.Event outermost` |  |
| 1548 | `private static int carrying` |  |
| 1551 | `private static boolean drawingBox` | True while a draw sets a box (text()): its digits are the draw's, in today's money. |
| 1659 | `private static int lastKeyIn` | The epoch the last key down began in: what is typed is its. |
| 2040 | `private final List<Place> places` |  |
| 2041 | `private final Runnable pulse` |  |
| 2042 | `private Scene scene` |  |
| 2043 | `private boolean closed` |  |
| 2045 | `private boolean stirred` | Whether a held scroller's content or window moved since the last frame; the frames in a row that moved none, and all of them. |
| 2046 | `private int quiet, pulses` |  |
| 2050 | `final ScrollPane at` |  |
| 2051 | `final Node content` |  |
| 2052 | `final double value, px` |  |
| 2054 | `final int end` | -2: initially fitting top, -1: top, 0: middle, 1: foot. |
| 2055 | `double tall, window` |  |
| 2057 | `Object[] marks` | Visible word/row candidates nearest the window's top, checked for uniqueness in the final matching band. |
| 2058 | `List<Object> beforeWords` |  |
| 2059 | `List<Double> beforeTops` |  |
| 2060 | `double[] under` |  |
| 2061 | `double foot` |  |
| 2062 | `double markWindow` |  |
| 2063 | `final boolean followsEnd` |  |
| 2065 | `double clearance` | Space a toast temporarily gives an already-at-foot reader, independent of content growth. |
| 2066 | `boolean theirs, putting` |  |
| 2067 | `javafx.beans.value.ChangeListener<Number> moved` |  |
| 2069 | `javafx.beans.value.ChangeListener<Boolean> laid` | Hears the content laid out: words stand where layout put them only then, after the size it was given. |
| 2070 | `javafx.beans.value.ChangeListener<javafx.geometry.Bounds> sized` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 119 | 2201 | **type** `public final class Kept` | A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a screen's code made at its last draw, handed back to the same code, in the order it asks for them, at the next - so a month th... |
| 121 | 1 | `private Kept()` |  |

### THE POOL, THE DRAW AND THE SCOPES (lines 123-478)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 33 | **type** `static final class Pool` | One screen's kept nodes: what each of its scopes made at its last draw. |
| 137 | 1 | `long madeTotal()` _(in Kept.Pool)_ |  |
| 138 | 1 | `long totalDraws()` _(in Kept.Pool)_ |  |
| 141 | 3 | `int lastMade()` _(in Kept.Pool)_ | The nodes the last draw made new. |
| 146 | 3 | `int lastKept()` _(in Kept.Pool)_ | The nodes the last draw handed back from the one before. |
| 151 | 4 | `void forget()` _(in Kept.Pool)_ | Every node is made new at the next draw: another screen was shown, or another city opened. |
| 157 | 3 | `boolean holds()` _(in Kept.Pool)_ | Whether the next draw has kept nodes to hand back. |
| 163 | 39 | **type** `private static final class Scope` | One scope's nodes: by class, in the order the code asked for them; and its keyed inner scopes. |
| 175 | 5 | `void begin()` _(in Kept.Scope)_ |  |
| 187 | 14 | `void end()` _(in Kept.Scope)_ | What was not asked for this draw is let go: the next draw hands back only this one's - except the parked scopes (FB2, KS1-Gov), which stay as their last draw left them, up to PARKED_MAX of them in a scope, for the dra... |
| 207 | 26 | **type** `private static final class Draw` | A draw in progress. |
| 223 | 3 | `Draw(Draw outer)` _(in Kept.Draw)_ |  |
| 228 | 4 | `boolean drawing(Pool pool)` _(in Kept.Draw)_ | Whether this draw, or any it was begun inside, is drawing this pool. |
| 245 | 3 | `static boolean drawing()` | Whether a kept draw is on. |
| 261 | 43 | `static void draw(Pool pool, Runnable code)` | Runs a page's code as a kept draw from the pool: every node it asks for here is handed back from the pool's last draw where it can be, and when the code returns each box's children are set from what the code put in them. |
| 310 | 19 | `static<T> T scope(Object key, Supplier<T> code)` | Runs part of a page in a scope of its own, keyed by what it shows - a card's name, a row's sector or building - so its nodes are handed back to it and to nothing else. |
| 339 | 20 | `static<T> T parkedScope(Object key, Supplier<T> code)` | A scope for a row that comes and goes (FB2, KS1-Gov): as scope(), but the row's nodes are kept for the draw that asks for it again, not let go at the first draw that does not. |
| 361 | 6 | `static void parkedScope(Object key, Runnable code)` | parkedScope() for code that makes nothing to return. |
| 369 | 6 | `static void scope(Object key, Runnable code)` | The same, for code that makes nothing to return. |
| 381 | 30 | `static<T extends Node> T of(Class<T> type, Supplier<? extends T> fresh)` | The next node of this class the current scope made last time, or a new one: the one way a kept page's code makes a node. |
| 416 | 4 | `static boolean isNew(Node n)` | Whether this node was made new by the draw on now (or no draw is on): a listener or an event filter added only when this is true is added once in the node's life. |
| 422 | 5 | `private static void handBack(Draw d, Node n)` | A node handed back: optional state is settled after the drawing code has had its turn. |
| 429 | 8 | `static<T> void give(Property<T> property, T value)` | An explicit optional value, including an unchanged one, belongs to this draw. |
| 439 | 3 | `private static Node actionOf(Property<?> p)` | The node whose action `p` is (its onAction or onMouseClicked: what a release runs), else null. |
| 443 | 5 | `private static<T> void omitted(Draw d, Property<T> p, T initial)` |  |
| 449 | 17 | `private static void resetOmitted(Draw d, Node n)` |  |
| 473 | 5 | `private static<T> void resetIfCodeSet(Property<? extends T> p, T initial)` | Back to a new node's value where it is not that already - but only a value code set: one an inline style set belongs to the style, outranks code, and would not come back until the style changed. |

### a node's sizes are its draw's (KMW1) (lines 479-614)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 3 | `static boolean stock(Node n)` | Whether Kept owns this node's sizes by its draw: a stock region, of a JavaFX class or of Kept's own (label(), region() and the boxes hand them out), which any call of its scope may be handed. |
| 507 | 10 | `private static double size(Region r, int i)` |  |
| 518 | 10 | `private static javafx.beans.property.DoubleProperty sizeProperty(Region r, int i)` |  |
| 536 | 6 | `private static boolean userSet(Region r, int i)` | Whether code set this size, as a value a new node lacks: not USE_COMPUTED_SIZE, not a style's (a style marks it with its origin, and outranks code), and not bound (a binding is the node's for life). |
| 544 | 5 | `static int userSizes(Region r)` | The sizes code has set on a node, a bit each. |
| 551 | 3 | `static int ownedSizes(Node n)` | The sizes this node's last draw set, a bit each (KMW1). |
| 555 | 5 | `private static void own(Region r, int mask)` |  |
| 575 | 13 | `private static void loosen(Draw d, Region r)` | A node handed back: the sizes its last draw's code set are this draw's to set again (KMW1). |
| 594 | 20 | `private static void settleSizes(Draw d, Region r)` | At the draw's end, a handed-back node's sizes (KMW1): one loosened at its hand-back that the code did not set again goes back to a new node's USE_COMPUTED_SIZE, with no mark, as a new node's is; and what the code set ... |

### THE BOXES: their children are the draw's own list while a draw is on (lines 615-879)

| line | len | member | says |
|---:|---:|---|---|
| 620 | 7 | **type** `interface Staging` | A box that stages its children while a kept draw is on and sets them when it ends. |
| 622 | 1 | `void stage()` _(in Kept.Staging)_ | A draw has handed this box out: its children are a list of the draw's own from now. |
| 625 | 1 | `void commit()` _(in Kept.Staging)_ | The draw has ended: the real children set from the staged list, in one call, where they differ. |
| 629 | 3 | `private static void settle(ObservableList<Node> real, List<? extends Node> want)` | The real list made equal to the staged one: untouched when it already is, else in one call. |
| 634 | 5 | `static boolean same(List<? extends Node> real, List<? extends Node> want)` | Whether a children list is already these nodes, in this order. |
| 641 | 3 | `static void set(ObservableList<Node> real, List<? extends Node> want)` | A pane's children made these nodes, in one call and only where they differ (the chrome's boxes are not Kept's own). |
| 646 | 29 | **type** `static final class Column extends VBox implements Staging` | A VBox, kept. |
| 649 | 1 | `Column()` _(in Kept.Column)_ |  |
| 651 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Column)_ |  |
| 656 | 4 | `public void requestLayout()` _(in Kept.Column)_ |  |
| 661 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Column)_ |  |
| 665 | 3 | `public void stage()` _(in Kept.Column)_ |  |
| 669 | 5 | `public void commit()` _(in Kept.Column)_ |  |
| 677 | 29 | **type** `static final class Row extends HBox implements Staging` | An HBox, kept. |
| 680 | 1 | `Row()` _(in Kept.Row)_ |  |
| 682 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Row)_ |  |
| 687 | 4 | `public void requestLayout()` _(in Kept.Row)_ |  |
| 692 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Row)_ |  |
| 696 | 3 | `public void stage()` _(in Kept.Row)_ |  |
| 700 | 5 | `public void commit()` _(in Kept.Row)_ |  |
| 708 | 29 | **type** `static final class Stack extends StackPane implements Staging` | A StackPane, kept. |
| 711 | 1 | `Stack()` _(in Kept.Stack)_ |  |
| 713 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Stack)_ |  |
| 718 | 4 | `public void requestLayout()` _(in Kept.Stack)_ |  |
| 723 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Stack)_ |  |
| 727 | 3 | `public void stage()` _(in Kept.Stack)_ |  |
| 731 | 5 | `public void commit()` _(in Kept.Stack)_ |  |
| 739 | 29 | **type** `static final class Flow extends FlowPane implements Staging` | A FlowPane, kept. |
| 742 | 1 | `Flow()` _(in Kept.Flow)_ |  |
| 744 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Flow)_ |  |
| 749 | 4 | `public void requestLayout()` _(in Kept.Flow)_ |  |
| 754 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Flow)_ |  |
| 758 | 3 | `public void stage()` _(in Kept.Flow)_ |  |
| 762 | 5 | `public void commit()` _(in Kept.Flow)_ |  |
| 770 | 29 | **type** `static final class Plain extends Pane implements Staging` | A plain Pane, kept: its children placed by the code (layoutX and layoutY), not by the pane. |
| 773 | 1 | `Plain()` _(in Kept.Plain)_ |  |
| 775 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Plain)_ |  |
| 780 | 4 | `public void requestLayout()` _(in Kept.Plain)_ |  |
| 785 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Plain)_ |  |
| 789 | 3 | `public void stage()` _(in Kept.Plain)_ |  |
| 793 | 5 | `public void commit()` _(in Kept.Plain)_ |  |
| 804 | 37 | **type** `static final class Grid extends GridPane implements Staging` | A GridPane, kept: constraints stage with children. |
| 809 | 1 | `Grid()` _(in Kept.Grid)_ |  |
| 811 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Grid)_ |  |
| 816 | 4 | `public void requestLayout()` _(in Kept.Grid)_ |  |
| 821 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Grid)_ |  |
| 825 | 5 | `public void stage()` _(in Kept.Grid)_ |  |
| 831 | 9 | `public void commit()` _(in Kept.Grid)_ |  |
| 842 | 3 | `static ObservableList<ColumnConstraints> columns(GridPane grid)` |  |
| 846 | 3 | `static ObservableList<RowConstraints> rows(GridPane grid)` |  |
| 850 | 10 | `private static<T> void settleConstraints(ObservableList<T> actual, List<T> want, java.util.function.BiPredicate<T, T> same)` |  |
| 861 | 6 | `private static boolean sameColumn(ColumnConstraints a, ColumnConstraints b)` |  |
| 868 | 6 | `private static boolean sameRow(RowConstraints a, RowConstraints b)` |  |
| 876 | 3 | `static Group group()` | A Group, kept: Group's getChildren() is final, so a kept group's children are set through {@link #children}. |

### THE NODES, AS THE CODE ASKS FOR THEM (lines 880-1017)

| line | len | member | says |
|---:|---:|---|---|
| 885 | 5 | `static VBox column(double spacing)` | A VBox with this spacing. |
| 892 | 5 | `static VBox column(double spacing, Node...kids)` | A VBox with this spacing and these children. |
| 899 | 5 | `static HBox row(double spacing)` | An HBox with this spacing. |
| 906 | 5 | `static HBox row(double spacing, Node...kids)` | An HBox with this spacing and these children. |
| 913 | 5 | `static StackPane stack(Node...kids)` | A StackPane with these children. |
| 920 | 6 | `static FlowPane flow(double hgap, double vgap)` | A FlowPane with these gaps. |
| 928 | 3 | `static GridPane grid()` | A GridPane. |
| 933 | 5 | `static Pane plain(Node...kids)` | A plain Pane with these children. |
| 940 | 3 | `static Region region()` | A Region: a spacer, a bar, a swatch. |
| 945 | 6 | **type** `static final class SizedRegion extends Region` | A plain Region with the same passive setter observation as the kept boxes. |
| 946 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.SizedRegion)_ |  |
| 963 | 12 | `static Label newLabel()` | A native Label whose skin text disappears with empty words, including raw CountUp updates: what label() makes, and what a picture or a screen that keeps a Label of its own across its draws makes it with, in place of n... |
| 977 | 6 | `static Label label(String text)` | A Label with this text and no graphic. |
| 985 | 6 | `static Label label(String text, Node graphic)` | A Label with this text and this graphic. |
| 1007 | 5 | `static javafx.scene.text.Text text()` | A Text on its own (not a run of a TextFlow), kept like any node, whose bounds are its line's centred bounds (LOGICAL_VERTICAL_CENTER, as a label's text has under modena): the same height whatever the JVM laid out befo... |
| 1014 | 3 | `static void children(Group g, Node...kids)` | A Group's children set where they differ, kept or not (Group's own list cannot be staged). |

### WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE (lines 1018-1066)

| line | len | member | says |
|---:|---:|---|---|
| 1028 | 3 | `static Tooltip tipOf(Node n)` | The tooltip installed on a node, or null. |
| 1037 | 14 | `static Tooltip tip(Node n, String text, double delayMillis)` | A tooltip on a node with this text and delay: the node's own, its text set, when it has one and a draw is on; else a new one installed, as Tooltip.install did. |
| 1053 | 3 | `static Animation animationOf(Node n)` | The animation a node was last given through {@link #play}, or null. |
| 1061 | 5 | `static void play(Node owner, Animation a)` | An animation on a node, played: the one this node was last given stopped first, so a month that lands while the last month's count-up still runs does not leave two counting one label. |

### THE PLAYER'S HAND (KP2): a control on a kept page is not set under it (lines 1067-1145)

| line | len | member | says |
|---:|---:|---|---|
| 1084 | 23 | `static void grip(Node n)` | Makes {@link #held} true for this node between a primary-button press on it and the release that ends the press. |
| 1108 | 4 | `private static void letGo(Node n)` |  |
| 1118 | 4 | `static boolean held(Node n)` | Whether the player holds this node now (see {@link #grip}); a slider also counts as held while its value is changing. |
| 1129 | 16 | `static void text(TextInputControl f, String text)` | A field's text set only where it differs and never while the field has the focus: a set marks the field edited and moves its caret, and the player typing owns it. |

### THE UNITS MOVED: a focused box let go (REV-CUR1 delta 3, A, 2026-12-14) (lines 1146-1161)

| line | len | member | says |
|---:|---:|---|---|
| 1157 | 1 | `static void unitsMoved()` | A reform has moved the units (UserInterface.dropDraftsIfUnitsMoved()): the next draw sets every box, focused ones too. |
| 1160 | 1 | `public static int units()` | The count a live control (a step, a dial) takes when it is drawn: a press drawn at another count was drawn in the old money. |

### THE PRESS: the money's epoch belongs to a press, not to a control (REV-CUR1 delta 5, 2026-12-14) (lines 1162-1200)

| line | len | member | says |
|---:|---:|---|---|
| 1175 | 3 | `static void money(UserInterface ui)` | The window on show (UserInterface, as it is made and at each draw): its city's epoch, and its gate that refuses another's. |
| 1180 | 4 | `public static int epoch()` | The money's epoch now (Game.moneyEpoch()); none with no window. |
| 1186 | 5 | `public static boolean current(int epoch)` | Whether a press taken in `epoch` is of today's money; where it is not, the inbox says so (Game.inMoneyOf()): a refused press is never silent. |
| 1196 | 4 | `public static<T extends Node> T armed(T n)` | A control armed, once: the mouse's press and each key's press record the money's epoch they went down in, each ended by its own release. |

### THE REFORM: a reform aborts all input in flight (REV-CUR1 delta 6, A, 2026-12-14) (lines 1201-1514)

| line | len | member | says |
|---:|---:|---|---|
| 1220 | 6 | `private static boolean stale(Object in)` | Whether a press taken in `in` is over without its release counting: ended with the window's focus, or of a money a reform has gone from. |
| 1231 | 4 | `static<T extends Node> T abortable(T n)` | A control whose presses a reform aborts (THE REFORM), and no more: what a draw gives it goes in at once. |
| 1236 | 86 | `private static void listen(Node n)` |  |
| 1324 | 4 | `private static void off(Node n, String what)` | What a release or a key's release does nothing more: its click or its action, the one the scene sends with it. |
| 1330 | 3 | `private static void told(Object in)` | A press of a money gone, refused: the inbox's line (Game.inMoneyOf()). |
| 1334 | 5 | `private static void letGoOf(Node n, Object pressedIn)` |  |
| 1343 | 5 | `private static void watchFocus(Node n)` |  |
| 1353 | 12 | `static void focusLost()` | The window's focus gone (REV-CUR1 delta 6, 2): a mouse press on record has lost its release. |
| 1378 | 34 | `static boolean reformed()` | A reform since the window last looked (UserInterface.dropDraftsIfUnitsMoved(), as the month that brought it or the reform's button is drawn): every press in flight aborted - what is left of it is refused as it comes (... |
| 1414 | 1 | `static boolean foundInFlight()` | Whether the last reform (reformed()) found input in flight: the window's one line says it was reset. |
| 1417 | 5 | `private static void settled(Node n)` | `n` off the list of controls in flight once no press is on record on it and no handler waits on it. |
| 1424 | 4 | `private static void putIn(Node n)` | What waited on `n` put in now. |
| 1433 | 7 | `public static boolean pressOn(Node n)` | Whether a press is on armed `n` now: the mouse down on it, or a key down on it while it has the focus; one a reform aborted is over. |
| 1445 | 12 | `public static void whenLetGo(Node n, Object what, Runnable apply)` | `apply`, what a draw sets on `n` under `what`, done now; while a press is on `n`, done as it ends instead, the latest for each `what`: a page drawn under the hand never hands a held control a fresh handler, fresh amou... |
| 1459 | 11 | `private static void afterPress(Node n)` | With no press left on `n`, what waited on it put in once the release, and the click the scene makes of it, have been delivered. |
| 1472 | 3 | `static Integer released(Node n)` | The epoch of the press the last release on `n` let go of, taken (its press ends here); null where the release had no press of its own. |
| 1477 | 5 | `public static int pressedIn(Node n, int drawn)` | What a release runs on `n` is in the older of its press's epoch and `drawn`, the epoch its figures were drawn in; `drawn` alone where no press is on record (a press from code). |
| 1484 | 3 | `public static int pressedIn(javafx.event.Event e, int drawn)` | ...for an action's event: its source's press. |
| 1492 | 9 | `public static void letGo(Node n, Runnable action)` | `action` run as the release on `n` lets go of its press (a step chip's, an action button's): what it stamps is the older of its draw and that press. |
| 1506 | 5 | `public static int pressedIn(int drawn)` | The epoch a sum worked out in `drawn` takes when a press lets it go: the older of the two; outside a press, `drawn`. |
| 1513 | 1 | `public static int press()` | The epoch of the press being let go (letGo()), or of the gesture being delivered where older; outside both, today's. |

### THE GESTURE: the money's epoch is taken as a gesture begins and carried to what it runs (REV-CUR1 delta 7, 2026-12-15) (lines 1515-1757)

| line | len | member | says |
|---:|---:|---|---|
| 1533 | 1 | `static java.util.Set<MouseButton> buttonsDown()` | The buttons the window holds down, for the benches. |
| 1560 | 22 | `static javafx.event.Event during(javafx.event.Event e, javafx.stage.Window w, java.util.function.Supplier<javafx.event.Event> d...` | `deliver`, the window `w` handing `e` to its nodes, with the epoch of the gesture `e` belongs to on hand (gesture()). |
| 1584 | 5 | `private static boolean acts(javafx.event.Event e)` | An event that can act: a press, a release, a click, a key, an action. |
| 1591 | 40 | `private static int began(javafx.event.Event e, javafx.stage.Window w)` | The epoch the gesture `e` belongs to began in, its beginning taken here; NONE for an event no gesture made. |
| 1633 | 5 | `private static int keysDown()` | The oldest key down but the modifiers: a Shift held is no part of what is typed. |
| 1640 | 5 | `private static void ended(javafx.event.Event e)` | A gesture over as its event is delivered: a button's release, a key's; a move with no button down ends any press whose release was lost. |
| 1647 | 10 | `private static boolean down(MouseEvent m, MouseButton b)` | Whether event `m` says button `b` is down. |
| 1662 | 11 | `private static void watchWindow(javafx.stage.Window w)` | A window's focus watched, once: the game losing it to another program ends every key and button down, their releases going there. |
| 1675 | 3 | `private static boolean owned(javafx.stage.Window w)` | A popup or a dialog: a window with an owner. |
| 1680 | 4 | `private static void watchBoxes(Scene s)` | A scene's focus watched, once: a box taking it begins a gesture, and its digits are watched for what types them. |
| 1688 | 12 | `private static TextInputControl watchTyping(TextInputControl t)` | A box's digits watched, once: a draw's set them in today's money; what is typed keeps the oldest epoch of what is left of them. |
| 1702 | 4 | `public static int gesture()` | The epoch of the gesture whose event is being delivered, or that a deferred step carries; today's outside any. |
| 1708 | 12 | `public static Runnable carried(Runnable r)` | `r` as a step deferred from the gesture now (a runLater, a timer's): it runs in that gesture's epoch, whenever it runs. |
| 1722 | 3 | `public static ham.citybuildersim.MoneyDraft drafted(TextInputControl t, double amount)` | A sum read off box `t`: a draft in the epoch its digits were begun in, or the gesture's where that is older. |
| 1727 | 1 | `public static int typedIn(TextInputControl t)` | The epoch the digits in box `t` were begun in, or the gesture's where that is older. |
| 1730 | 1 | `public static ham.citybuildersim.MoneyDraft draft(double amount)` | A sum worked out in a gesture: a draft in its epoch. |
| 1733 | 5 | `public static List<String> ungated()` | What the watch has seen since it was last read (inputs that moved the money ungated), and cleared. |
| 1743 | 14 | `private static boolean gesturesInFlight()` | Whether input was in flight as a reform landed (the gesture being delivered aside: the reform's own press): a button or a key down, a menu open. |

### THE PLACE: a kept page holds the words in view across its draw (UX2, F3, 2026-11-29) (lines 1758-2319)

| line | len | member | says |
|---:|---:|---|---|
| 1770 | 1 | `static void followEnd(ScrollPane log)` | Explicit end-following intent for a log: ordinary pages always hold the words being read (KAN1). |
| 1773 | 4 | `static<T extends Node> T anchor(T word, Object row)` | A changing caption's stable row key: its words may move to another row as the clock ages the log. |
| 1778 | 1 | **type** `private record Anchor(Object row)` |  |
| 1822 | 497 | **type** `static final class Places` | The words in view before a kept draw, held as the draw's new content is laid out. |
| 1857 | 3 | `static void watch(ScrollPane sp)` _(in Kept.Places)_ | A scroller's presses tracked from now on (once: the same filter given again is not added again). |
| 1865 | 41 | `private static void words(Node n, double lo, double hi, List<Object> words, List<Double> tops, List<javafx.geometry.Bounds> areas)` _(in Kept.Places)_ | Intrinsically clipped words whose original tops reach [lo, hi], independent of the viewport. |
| 1908 | 16 | `private static void wordsBranch(Node n, int parent, List<Node> nodes, List<Integer> parents)` _(in Kept.Places)_ | Snapshot ordered word branches for this walk; leave text-free artwork's geometry untouched. |
| 1926 | 7 | `private static boolean textWords(javafx.scene.text.Text text)` _(in Kept.Places)_ | A Labeled owns its caption's skin text; text inside its graphic remains independent words. |
| 1939 | 28 | `private static void mark(Place p)` _(in Kept.Places)_ | A page's marks: unique words in its window nearest the window's top, each with how far the content's foot lay under it. |
| 1969 | 14 | `private static javafx.geometry.Bounds window(Place p)` _(in Kept.Places)_ | The real viewport and clips above the content apply only when taking initial candidates. |
| 1989 | 38 | `private static double grownUnder(Place p)` _(in Kept.Places)_ | What grew under the first unambiguous surviving mark, or NaN when none survives. |
| 2029 | 10 | `private static void heed(ScrollPane sp)` _(in Kept.Places)_ | What ends a press heard from its scene, its window and the scroller itself, so a release lost mid-press leaves nothing held. |
| 2049 | 34 | **type** `private static final class Place` _(in Kept.Places)_ | One scroller's place: in pixels from its top, or at its top (-1) or foot (1); and the sizes it was last put against. |
| 2072 | 10 | `Place(ScrollPane at, double value, double px, int end)` _(in Kept.Places.Place)_ |  |
| 2085 | 3 | `static void letGo()` _(in Kept.Places)_ | The holds still waiting for their frame let go: another draw is starting, and it takes the places afresh. |
| 2090 | 3 | `static void release(ScrollPane page)` _(in Kept.Places)_ | An explicit arrival owns this scroller's zero; sibling pages retain their pending places. |
| 2100 | 3 | `static boolean across(ScrollPane page, Runnable change)` _(in Kept.Places)_ | A page whose own box changes height with no draw to hold its place across (a toast's corner given up or given back, ToastRoom): the change made under the same hold, for the page's scroller alone. |
| 2105 | 3 | `static boolean clearance(ScrollPane page, double delta, Runnable change)` _(in Kept.Places)_ | A toast's temporary safe area: only its padding delta follows an already-at-foot place. |
| 2109 | 21 | `private static boolean across(ScrollPane page, Runnable change, double clearance)` _(in Kept.Places)_ |  |
| 2132 | 4 | `private Place place(ScrollPane sp)` _(in Kept.Places)_ | The place this hold took of a scroller, or none. |
| 2138 | 4 | `private void taken(ScrollPane sp)` _(in Kept.Places)_ | The player has taken hold of a scroller: its place is theirs. |
| 2144 | 6 | `static Places of(ScrollPane page, Node column)` _(in Kept.Places)_ | The places of a page's scroller and of every kept scroller under its column, as the last layout left them. |
| 2152 | 5 | `static Places capture(ScrollPane page)` _(in Kept.Places)_ | One pane's actual input position, captured without retiring any sibling's pending hold. |
| 2159 | 7 | `static Places within(Node column)` _(in Kept.Places)_ | A sibling panel redraw owns only its descendants; other pages' pending holds stay alive. |
| 2168 | 4 | `private static boolean under(Node n, Node column)` _(in Kept.Places)_ | Whether a node is inside another: the other is one of its parents. |
| 2174 | 4 | `static double run(ScrollPane sp)` _(in Kept.Places)_ | How far a scroller can travel: its content's height over its window's (px). |
| 2179 | 14 | `private void take(ScrollPane sp)` _(in Kept.Places)_ |  |
| 2195 | 32 | `boolean hold(Scene on)` _(in Kept.Places)_ | The draw is done: each place still ours is put back as the layout measures what the draw made. |
| 2229 | 3 | `private static boolean resized(Place p)` _(in Kept.Places)_ | Whether the scroller's content or window is another height than the place was last put against: a layout's move. |
| 2234 | 31 | `private static void put(Place p)` _(in Kept.Places)_ | One place put back against the scroller's sizes now: in pixels, clamped to the run, or at its end. |
| 2270 | 12 | `private void pulsed()` _(in Kept.Places)_ | A frame after the draw laid out: every place still ours put back once more; the hold let go once QUIET_PULSES frames in a row have moved none of its scrollers' content or window, once no place is ours, or at MAX_PULSES. |
| 2283 | 15 | `private void close()` _(in Kept.Places)_ |  |
| 2300 | 8 | `private static boolean grips(ScrollPane sp, javafx.event.EventTarget target)` _(in Kept.Places)_ | Whether a press on this starts a drag of the scroller: its own vertical bar, with any button, or anything in it where it pans. |
| 2310 | 8 | `private static boolean dragged(ScrollPane sp)` _(in Kept.Places)_ | Whether the player is dragging a scroller now: its own vertical bar held, with any button, or its content where it pans. |

