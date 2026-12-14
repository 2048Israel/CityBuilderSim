# Kept.java - 1,702 lines · 136 methods · 18 constants · interface

`ham/citybuildersim/ui/Kept.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Used by (80):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CapChips](CapChips.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChartBench](ChartBench.md), [ConsoleBench](ConsoleBench.md), [ConstructionScreen](ConstructionScreen.md), [CreditRulesPane](CreditRulesPane.md), [DemoEndScreen](DemoEndScreen.md), [EarthMemory](EarthMemory.md), [EconomyPage](EconomyPage.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [GoalCard](GoalCard.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HeadlineTile](HeadlineTile.md), [HistoryScreen](HistoryScreen.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptBench](KeptBench.md), [KeptSizesBench](KeptSizesBench.md), [KeptTextBench](KeptTextBench.md), [Ladder](Ladder.md), [LandScreen](LandScreen.md), [Levers](Levers.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [ReplayMode](ReplayMode.md), [ResearchScreen](ResearchScreen.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [Settings](Settings.md), [SheetTable](SheetTable.md), [Statement](Statement.md), [StatementView](StatementView.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [ToastRoom](ToastRoom.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WalkRows](WalkRows.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 123 | THE POOL, THE DRAW AND THE SCOPES |
| 468 | · a node's sizes are its draw's (KMW1) |
| 604 | THE BOXES: their children are the draw's own list while a draw is on |
| 869 | THE NODES, AS THE CODE ASKS FOR THEM |
| 1007 | WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE |
| 1056 | THE PLAYER'S HAND (KP2): a control on a kept page is not set under it |
| 1125 | · THE UNITS MOVED: a focused box let go (REV-CUR1 delta 3, A, 2026-12-14) |
| 1141 | · THE PLACE: a kept page holds the words in view across its draw (UX2, F3, 2026-11-29) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 204 | `Kept.PARKED_MAX` | `48` | The most scopes a scope parks (parkedScope()): rows are keyed by what they say, and a few dozen is every row a page has had in a year. |
| 474 | `Kept.SIZES` | `6` | The sizes a node's draw owns, by bit: min, preferred and max width, then the same three high. |
| 476 | `Kept.OWNED` | `"kept.owned"` | The key a node keeps, in its properties, the sizes its last draw's code set (a bit each, SIZES' order); absent for none. |
| 490 | `Kept.STOCK` | `new ClassValue<>() { @ Override protected Boolean computeValue(Class<?> c) { ...` | stock()'s answer for each class, worked out once. |
| 1012 | `Kept.TOOLTIP` | `"javafx.scene.control.Tooltip"` | The key Tooltip.install() keeps a node's tooltip under in its properties: what tipOf() reads. |
| 1014 | `Kept.ANIMATION` | `"kept.animation"` | The key play() keeps a node's last animation under in its properties, to stop it before the next. |
| 1061 | `Kept.HELD` | `"kept.held"` | The key grip() keeps a node's "held" flag under, and the marker that it has been gripped. |
| 1062 | `Kept.GRIP` | `"kept.grip"` |  |
| 1133 | `Kept.UNITS` | `"kept.units"` | The property a field keeps the count it was last drawn at. |
| 1144 | `Kept.AT_END` | `1e-9` | A scroller's vvalue within this fraction of its span of an end is at that end: the end it was set to, to the float. |
| 1147 | `Kept.QUIET_PULSES` | `2` | Frames in a row that move no held scroller's content or window before a kept draw's hold lets go: its layout has settled. |
| 1150 | `Kept.MAX_PULSES` | `60` | The most frames a kept draw's hold lasts, settled or not (a second at sixty frames), so a page that never stops moving is let go. |
| 1209 | `Kept.Places.PENDING` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The holds waiting for their layout to settle, on the FX thread: a kept draw's, and a toast's beside it where the draw's does not hold the page (across()). |
| 1215 | `Kept.Places.KEPT` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | Every scroller a kept page has made (Kept.of() files each, kept or new), held weakly: the ones a draw looks among for those under its page, so it never walks the page's nodes (12,725 on Build > Industry, 1.8 ms a month). |
| 1218 | `Kept.Places.GRIPPED` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The scrollers whose bar a mouse button holds, or whose content where they pan: any button, from its press until no button is down (heed()). |
| 1221 | `Kept.Places.GRIP` | `e -> { if(!(e.getSource() instanceof ScrollPane sp) \| \| ! grips(sp, e.getTarg...` | Hears a press that takes hold of a watched scroller. |
| 1229 | `Kept.Places.LOOSE` | `e -> { if(! e.isPrimaryButtonDown() & & ! e.isSecondaryButtonDown() & & ! e.i...` | Hears a mouse event anywhere in the scene with no button down: nothing is held after all. |
| 1235 | `Kept.Places.GONE` | `(o, was, now) -> { if(! Boolean.TRUE.equals(now)) GRIPPED.clear(); }` | Hears the window lose its focus, or a held scroller leave its scene: a release after either may never come. |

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
| 636 | `private ObservableList<Node> stage` |  |
| 667 | `private ObservableList<Node> stage` |  |
| 698 | `private ObservableList<Node> stage` |  |
| 729 | `private ObservableList<Node> stage` |  |
| 760 | `private ObservableList<Node> stage` |  |
| 794 | `private ObservableList<Node> stage` |  |
| 795 | `private ObservableList<ColumnConstraints> columns` |  |
| 796 | `private ObservableList<RowConstraints> rows` |  |
| 1130 | `private static int unitsMoved` | How many times the units have moved under the window's boxes. |
| 1423 | `private final List<Place> places` |  |
| 1424 | `private final Runnable pulse` |  |
| 1425 | `private Scene scene` |  |
| 1426 | `private boolean closed` |  |
| 1428 | `private boolean stirred` | Whether a held scroller's content or window moved since the last frame; the frames in a row that moved none, and all of them. |
| 1429 | `private int quiet, pulses` |  |
| 1433 | `final ScrollPane at` |  |
| 1434 | `final Node content` |  |
| 1435 | `final double value, px` |  |
| 1437 | `final int end` | -2: initially fitting top, -1: top, 0: middle, 1: foot. |
| 1438 | `double tall, window` |  |
| 1440 | `Object[] marks` | Visible word/row candidates nearest the window's top, checked for uniqueness in the final matching band. |
| 1441 | `List<Object> beforeWords` |  |
| 1442 | `List<Double> beforeTops` |  |
| 1443 | `double[] under` |  |
| 1444 | `double foot` |  |
| 1445 | `double markWindow` |  |
| 1446 | `final boolean followsEnd` |  |
| 1448 | `double clearance` | Space a toast temporarily gives an already-at-foot reader, independent of content growth. |
| 1449 | `boolean theirs, putting` |  |
| 1450 | `javafx.beans.value.ChangeListener<Number> moved` |  |
| 1452 | `javafx.beans.value.ChangeListener<Boolean> laid` | Hears the content laid out: words stand where layout put them only then, after the size it was given. |
| 1453 | `javafx.beans.value.ChangeListener<javafx.geometry.Bounds> sized` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 119 | 1584 | **type** `public final class Kept` | A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a screen's code made at its last draw, handed back to the same code, in the order it asks for them, at the next - so a month th... |
| 121 | 1 | `private Kept()` |  |

### THE POOL, THE DRAW AND THE SCOPES (lines 123-467)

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
| 429 | 4 | `static<T> void give(Property<T> property, T value)` | An explicit optional value, including an unchanged one, belongs to this draw. |
| 434 | 3 | `private static<T> void omitted(Draw d, Property<T> p, T initial)` |  |
| 438 | 17 | `private static void resetOmitted(Draw d, Node n)` |  |
| 462 | 5 | `private static<T> void resetIfCodeSet(Property<? extends T> p, T initial)` | Back to a new node's value where it is not that already - but only a value code set: one an inline style set belongs to the style, outranks code, and would not come back until the style changed. |

### a node's sizes are its draw's (KMW1) (lines 468-603)

| line | len | member | says |
|---:|---:|---|---|
| 485 | 3 | `static boolean stock(Node n)` | Whether Kept owns this node's sizes by its draw: a stock region, of a JavaFX class or of Kept's own (label(), region() and the boxes hand them out), which any call of its scope may be handed. |
| 496 | 10 | `private static double size(Region r, int i)` |  |
| 507 | 10 | `private static javafx.beans.property.DoubleProperty sizeProperty(Region r, int i)` |  |
| 525 | 6 | `private static boolean userSet(Region r, int i)` | Whether code set this size, as a value a new node lacks: not USE_COMPUTED_SIZE, not a style's (a style marks it with its origin, and outranks code), and not bound (a binding is the node's for life). |
| 533 | 5 | `static int userSizes(Region r)` | The sizes code has set on a node, a bit each. |
| 540 | 3 | `static int ownedSizes(Node n)` | The sizes this node's last draw set, a bit each (KMW1). |
| 544 | 5 | `private static void own(Region r, int mask)` |  |
| 564 | 13 | `private static void loosen(Draw d, Region r)` | A node handed back: the sizes its last draw's code set are this draw's to set again (KMW1). |
| 583 | 20 | `private static void settleSizes(Draw d, Region r)` | At the draw's end, a handed-back node's sizes (KMW1): one loosened at its hand-back that the code did not set again goes back to a new node's USE_COMPUTED_SIZE, with no mark, as a new node's is; and what the code set ... |

### THE BOXES: their children are the draw's own list while a draw is on (lines 604-868)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 7 | **type** `interface Staging` | A box that stages its children while a kept draw is on and sets them when it ends. |
| 611 | 1 | `void stage()` _(in Kept.Staging)_ | A draw has handed this box out: its children are a list of the draw's own from now. |
| 614 | 1 | `void commit()` _(in Kept.Staging)_ | The draw has ended: the real children set from the staged list, in one call, where they differ. |
| 618 | 3 | `private static void settle(ObservableList<Node> real, List<? extends Node> want)` | The real list made equal to the staged one: untouched when it already is, else in one call. |
| 623 | 5 | `static boolean same(List<? extends Node> real, List<? extends Node> want)` | Whether a children list is already these nodes, in this order. |
| 630 | 3 | `static void set(ObservableList<Node> real, List<? extends Node> want)` | A pane's children made these nodes, in one call and only where they differ (the chrome's boxes are not Kept's own). |
| 635 | 29 | **type** `static final class Column extends VBox implements Staging` | A VBox, kept. |
| 638 | 1 | `Column()` _(in Kept.Column)_ |  |
| 640 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Column)_ |  |
| 645 | 4 | `public void requestLayout()` _(in Kept.Column)_ |  |
| 650 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Column)_ |  |
| 654 | 3 | `public void stage()` _(in Kept.Column)_ |  |
| 658 | 5 | `public void commit()` _(in Kept.Column)_ |  |
| 666 | 29 | **type** `static final class Row extends HBox implements Staging` | An HBox, kept. |
| 669 | 1 | `Row()` _(in Kept.Row)_ |  |
| 671 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Row)_ |  |
| 676 | 4 | `public void requestLayout()` _(in Kept.Row)_ |  |
| 681 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Row)_ |  |
| 685 | 3 | `public void stage()` _(in Kept.Row)_ |  |
| 689 | 5 | `public void commit()` _(in Kept.Row)_ |  |
| 697 | 29 | **type** `static final class Stack extends StackPane implements Staging` | A StackPane, kept. |
| 700 | 1 | `Stack()` _(in Kept.Stack)_ |  |
| 702 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Stack)_ |  |
| 707 | 4 | `public void requestLayout()` _(in Kept.Stack)_ |  |
| 712 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Stack)_ |  |
| 716 | 3 | `public void stage()` _(in Kept.Stack)_ |  |
| 720 | 5 | `public void commit()` _(in Kept.Stack)_ |  |
| 728 | 29 | **type** `static final class Flow extends FlowPane implements Staging` | A FlowPane, kept. |
| 731 | 1 | `Flow()` _(in Kept.Flow)_ |  |
| 733 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Flow)_ |  |
| 738 | 4 | `public void requestLayout()` _(in Kept.Flow)_ |  |
| 743 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Flow)_ |  |
| 747 | 3 | `public void stage()` _(in Kept.Flow)_ |  |
| 751 | 5 | `public void commit()` _(in Kept.Flow)_ |  |
| 759 | 29 | **type** `static final class Plain extends Pane implements Staging` | A plain Pane, kept: its children placed by the code (layoutX and layoutY), not by the pane. |
| 762 | 1 | `Plain()` _(in Kept.Plain)_ |  |
| 764 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Plain)_ |  |
| 769 | 4 | `public void requestLayout()` _(in Kept.Plain)_ |  |
| 774 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Plain)_ |  |
| 778 | 3 | `public void stage()` _(in Kept.Plain)_ |  |
| 782 | 5 | `public void commit()` _(in Kept.Plain)_ |  |
| 793 | 37 | **type** `static final class Grid extends GridPane implements Staging` | A GridPane, kept: constraints stage with children. |
| 798 | 1 | `Grid()` _(in Kept.Grid)_ |  |
| 800 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Grid)_ |  |
| 805 | 4 | `public void requestLayout()` _(in Kept.Grid)_ |  |
| 810 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Grid)_ |  |
| 814 | 5 | `public void stage()` _(in Kept.Grid)_ |  |
| 820 | 9 | `public void commit()` _(in Kept.Grid)_ |  |
| 831 | 3 | `static ObservableList<ColumnConstraints> columns(GridPane grid)` |  |
| 835 | 3 | `static ObservableList<RowConstraints> rows(GridPane grid)` |  |
| 839 | 10 | `private static<T> void settleConstraints(ObservableList<T> actual, List<T> want, java.util.function.BiPredicate<T, T> same)` |  |
| 850 | 6 | `private static boolean sameColumn(ColumnConstraints a, ColumnConstraints b)` |  |
| 857 | 6 | `private static boolean sameRow(RowConstraints a, RowConstraints b)` |  |
| 865 | 3 | `static Group group()` | A Group, kept: Group's getChildren() is final, so a kept group's children are set through {@link #children}. |

### THE NODES, AS THE CODE ASKS FOR THEM (lines 869-1006)

| line | len | member | says |
|---:|---:|---|---|
| 874 | 5 | `static VBox column(double spacing)` | A VBox with this spacing. |
| 881 | 5 | `static VBox column(double spacing, Node...kids)` | A VBox with this spacing and these children. |
| 888 | 5 | `static HBox row(double spacing)` | An HBox with this spacing. |
| 895 | 5 | `static HBox row(double spacing, Node...kids)` | An HBox with this spacing and these children. |
| 902 | 5 | `static StackPane stack(Node...kids)` | A StackPane with these children. |
| 909 | 6 | `static FlowPane flow(double hgap, double vgap)` | A FlowPane with these gaps. |
| 917 | 3 | `static GridPane grid()` | A GridPane. |
| 922 | 5 | `static Pane plain(Node...kids)` | A plain Pane with these children. |
| 929 | 3 | `static Region region()` | A Region: a spacer, a bar, a swatch. |
| 934 | 6 | **type** `static final class SizedRegion extends Region` | A plain Region with the same passive setter observation as the kept boxes. |
| 935 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.SizedRegion)_ |  |
| 952 | 12 | `static Label newLabel()` | A native Label whose skin text disappears with empty words, including raw CountUp updates: what label() makes, and what a picture or a screen that keeps a Label of its own across its draws makes it with, in place of n... |
| 966 | 6 | `static Label label(String text)` | A Label with this text and no graphic. |
| 974 | 6 | `static Label label(String text, Node graphic)` | A Label with this text and this graphic. |
| 996 | 5 | `static javafx.scene.text.Text text()` | A Text on its own (not a run of a TextFlow), kept like any node, whose bounds are its line's centred bounds (LOGICAL_VERTICAL_CENTER, as a label's text has under modena): the same height whatever the JVM laid out befo... |
| 1003 | 3 | `static void children(Group g, Node...kids)` | A Group's children set where they differ, kept or not (Group's own list cannot be staged). |

### WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE (lines 1007-1055)

| line | len | member | says |
|---:|---:|---|---|
| 1017 | 3 | `static Tooltip tipOf(Node n)` | The tooltip installed on a node, or null. |
| 1026 | 14 | `static Tooltip tip(Node n, String text, double delayMillis)` | A tooltip on a node with this text and delay: the node's own, its text set, when it has one and a draw is on; else a new one installed, as Tooltip.install did. |
| 1042 | 3 | `static Animation animationOf(Node n)` | The animation a node was last given through {@link #play}, or null. |
| 1050 | 5 | `static void play(Node owner, Animation a)` | An animation on a node, played: the one this node was last given stopped first, so a month that lands while the last month's count-up still runs does not leave two counting one label. |

### THE PLAYER'S HAND (KP2): a control on a kept page is not set under it (lines 1056-1124)

| line | len | member | says |
|---:|---:|---|---|
| 1073 | 22 | `static void grip(Node n)` | Makes {@link #held} true for this node between a primary-button press on it and the release that ends the press. |
| 1096 | 4 | `private static void letGo(Node n)` |  |
| 1106 | 4 | `static boolean held(Node n)` | Whether the player holds this node now (see {@link #grip}); a slider also counts as held while its value is changing. |
| 1117 | 7 | `static void text(TextInputControl f, String text)` | A field's text set only where it differs and never while the field has the focus: a set marks the field edited and moves its caret, and the player typing owns it. |

### THE UNITS MOVED: a focused box let go (REV-CUR1 delta 3, A, 2026-12-14) (lines 1125-1140)

| line | len | member | says |
|---:|---:|---|---|
| 1136 | 1 | `static void unitsMoved()` | A reform has moved the units (UserInterface.dropDraftsIfUnitsMoved()): the next draw sets every box, focused ones too. |
| 1139 | 1 | `public static int units()` | The count a live control (a step, a dial) takes when it is drawn: a press drawn at another count was drawn in the old money. |

### THE PLACE: a kept page holds the words in view across its draw (UX2, F3, 2026-11-29) (lines 1141-1702)

| line | len | member | says |
|---:|---:|---|---|
| 1153 | 1 | `static void followEnd(ScrollPane log)` | Explicit end-following intent for a log: ordinary pages always hold the words being read (KAN1). |
| 1156 | 4 | `static<T extends Node> T anchor(T word, Object row)` | A changing caption's stable row key: its words may move to another row as the clock ages the log. |
| 1161 | 1 | **type** `private record Anchor(Object row)` |  |
| 1205 | 497 | **type** `static final class Places` | The words in view before a kept draw, held as the draw's new content is laid out. |
| 1240 | 3 | `static void watch(ScrollPane sp)` _(in Kept.Places)_ | A scroller's presses tracked from now on (once: the same filter given again is not added again). |
| 1248 | 41 | `private static void words(Node n, double lo, double hi, List<Object> words, List<Double> tops, List<javafx.geometry.Bounds> areas)` _(in Kept.Places)_ | Intrinsically clipped words whose original tops reach [lo, hi], independent of the viewport. |
| 1291 | 16 | `private static void wordsBranch(Node n, int parent, List<Node> nodes, List<Integer> parents)` _(in Kept.Places)_ | Snapshot ordered word branches for this walk; leave text-free artwork's geometry untouched. |
| 1309 | 7 | `private static boolean textWords(javafx.scene.text.Text text)` _(in Kept.Places)_ | A Labeled owns its caption's skin text; text inside its graphic remains independent words. |
| 1322 | 28 | `private static void mark(Place p)` _(in Kept.Places)_ | A page's marks: unique words in its window nearest the window's top, each with how far the content's foot lay under it. |
| 1352 | 14 | `private static javafx.geometry.Bounds window(Place p)` _(in Kept.Places)_ | The real viewport and clips above the content apply only when taking initial candidates. |
| 1372 | 38 | `private static double grownUnder(Place p)` _(in Kept.Places)_ | What grew under the first unambiguous surviving mark, or NaN when none survives. |
| 1412 | 10 | `private static void heed(ScrollPane sp)` _(in Kept.Places)_ | What ends a press heard from its scene, its window and the scroller itself, so a release lost mid-press leaves nothing held. |
| 1432 | 34 | **type** `private static final class Place` _(in Kept.Places)_ | One scroller's place: in pixels from its top, or at its top (-1) or foot (1); and the sizes it was last put against. |
| 1455 | 10 | `Place(ScrollPane at, double value, double px, int end)` _(in Kept.Places.Place)_ |  |
| 1468 | 3 | `static void letGo()` _(in Kept.Places)_ | The holds still waiting for their frame let go: another draw is starting, and it takes the places afresh. |
| 1473 | 3 | `static void release(ScrollPane page)` _(in Kept.Places)_ | An explicit arrival owns this scroller's zero; sibling pages retain their pending places. |
| 1483 | 3 | `static boolean across(ScrollPane page, Runnable change)` _(in Kept.Places)_ | A page whose own box changes height with no draw to hold its place across (a toast's corner given up or given back, ToastRoom): the change made under the same hold, for the page's scroller alone. |
| 1488 | 3 | `static boolean clearance(ScrollPane page, double delta, Runnable change)` _(in Kept.Places)_ | A toast's temporary safe area: only its padding delta follows an already-at-foot place. |
| 1492 | 21 | `private static boolean across(ScrollPane page, Runnable change, double clearance)` _(in Kept.Places)_ |  |
| 1515 | 4 | `private Place place(ScrollPane sp)` _(in Kept.Places)_ | The place this hold took of a scroller, or none. |
| 1521 | 4 | `private void taken(ScrollPane sp)` _(in Kept.Places)_ | The player has taken hold of a scroller: its place is theirs. |
| 1527 | 6 | `static Places of(ScrollPane page, Node column)` _(in Kept.Places)_ | The places of a page's scroller and of every kept scroller under its column, as the last layout left them. |
| 1535 | 5 | `static Places capture(ScrollPane page)` _(in Kept.Places)_ | One pane's actual input position, captured without retiring any sibling's pending hold. |
| 1542 | 7 | `static Places within(Node column)` _(in Kept.Places)_ | A sibling panel redraw owns only its descendants; other pages' pending holds stay alive. |
| 1551 | 4 | `private static boolean under(Node n, Node column)` _(in Kept.Places)_ | Whether a node is inside another: the other is one of its parents. |
| 1557 | 4 | `static double run(ScrollPane sp)` _(in Kept.Places)_ | How far a scroller can travel: its content's height over its window's (px). |
| 1562 | 14 | `private void take(ScrollPane sp)` _(in Kept.Places)_ |  |
| 1578 | 32 | `boolean hold(Scene on)` _(in Kept.Places)_ | The draw is done: each place still ours is put back as the layout measures what the draw made. |
| 1612 | 3 | `private static boolean resized(Place p)` _(in Kept.Places)_ | Whether the scroller's content or window is another height than the place was last put against: a layout's move. |
| 1617 | 31 | `private static void put(Place p)` _(in Kept.Places)_ | One place put back against the scroller's sizes now: in pixels, clamped to the run, or at its end. |
| 1653 | 12 | `private void pulsed()` _(in Kept.Places)_ | A frame after the draw laid out: every place still ours put back once more; the hold let go once QUIET_PULSES frames in a row have moved none of its scrollers' content or window, once no place is ours, or at MAX_PULSES. |
| 1666 | 15 | `private void close()` _(in Kept.Places)_ |  |
| 1683 | 8 | `private static boolean grips(ScrollPane sp, javafx.event.EventTarget target)` _(in Kept.Places)_ | Whether a press on this starts a drag of the scroller: its own vertical bar, with any button, or anything in it where it pans. |
| 1693 | 8 | `private static boolean dragged(ScrollPane sp)` _(in Kept.Places)_ | Whether the player is dragging a scroller now: its own vertical bar held, with any button, or its content where it pans. |

