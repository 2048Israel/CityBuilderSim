# Kept.java - 1,242 lines · 111 methods · 14 constants · interface

`ham/citybuildersim/ui/Kept.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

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
> Two more since KP2: a style a hover changes is chosen from {@code isHover()} where the draw sets
> it, since a pointer that has not moved stays over a kept node but sends no mouse-entered, and a
> style set back to rest at the draw would lose the hover look; and a control keeps the player's
> hand ({@link #held}, {@link #text}): a slider's value is set only where it differs and never
> while the player holds it, a field's text only where it differs and never while it has the focus.
> A draw gives optional state through {@link #give}, and a grid's constraints through {@link #columns}
> and {@link #rows}: reset at the draw's end only what that draw did not set. An unchanged assignment
> still counts as given, so a greyed control and an unchanged grid never reset and set back.

**Used by (72):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CapChips](CapChips.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChartBench](ChartBench.md), [ConsoleBench](ConsoleBench.md), [ConstructionScreen](ConstructionScreen.md), [CreditRulesPane](CreditRulesPane.md), [EarthMemory](EarthMemory.md), [EconomyPage](EconomyPage.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundScreen](FundScreen.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HeadlineTile](HeadlineTile.md), [HistoryScreen](HistoryScreen.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [Ladder](Ladder.md), [LandScreen](LandScreen.md), [Levers](Levers.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [OpeningPolicies](OpeningPolicies.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [ResearchScreen](ResearchScreen.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [Settings](Settings.md), [SheetTable](SheetTable.md), [Statement](Statement.md), [StatementView](StatementView.md), [SummaryScreen](SummaryScreen.md), [TimeChart](TimeChart.md), [ToastRoom](ToastRoom.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WalkRows](WalkRows.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 108 | THE POOL, THE DRAW AND THE SCOPES |
| 441 | THE BOXES: their children are the draw's own list while a draw is on |
| 706 | THE NODES, AS THE CODE ASKS FOR THEM |
| 813 | WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE |
| 862 | THE PLAYER'S HAND (KP2): a control on a kept page is not set under it |
| 927 | · THE PLACE: every scroller on a kept page held in pixels across its draw (UX2, F3, 2026-11-29) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 189 | `Kept.PARKED_MAX` | `48` | The most scopes a scope parks (parkedScope()): rows are keyed by what they say, and a few dozen is every row a page has had in a year. |
| 818 | `Kept.TOOLTIP` | `"javafx.scene.control.Tooltip"` | The key Tooltip.install() keeps a node's tooltip under in its properties: what tipOf() reads. |
| 820 | `Kept.ANIMATION` | `"kept.animation"` | The key play() keeps a node's last animation under in its properties, to stop it before the next. |
| 867 | `Kept.HELD` | `"kept.held"` | The key grip() keeps a node's "held" flag under, and the marker that it has been gripped. |
| 868 | `Kept.GRIP` | `"kept.grip"` |  |
| 930 | `Kept.AT_END` | `1e-9` | A scroller's vvalue within this fraction of its span of an end is at that end: the end it was set to, to the float. |
| 933 | `Kept.QUIET_PULSES` | `2` | Frames in a row that move no held scroller's content or window before a kept draw's hold lets go: its layout has settled. |
| 936 | `Kept.MAX_PULSES` | `60` | The most frames a kept draw's hold lasts, settled or not (a second at sixty frames), so a page that never stops moving is let go. |
| 981 | `Kept.Places.PENDING` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The holds waiting for their layout to settle, on the FX thread: a kept draw's, and a toast's beside it where the draw's does not hold the page (across()). |
| 987 | `Kept.Places.KEPT` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | Every scroller a kept page has made (Kept.of() files each, kept or new), held weakly: the ones a draw looks among for those under its page, so it never walks the page's nodes (12,725 on Build > Industry, 1.8 ms a month). |
| 990 | `Kept.Places.GRIPPED` | `Collections.newSetFromMap(new java.util.WeakHashMap<>())` | The scrollers whose bar a mouse button holds, or whose content where they pan: any button, from its press until no button is down (heed()). |
| 993 | `Kept.Places.GRIP` | `e -> { if(!(e.getSource() instanceof ScrollPane sp) \| \| ! grips(sp, e.getTarg...` | Hears a press that takes hold of a watched scroller. |
| 1001 | `Kept.Places.LOOSE` | `e -> { if(! e.isPrimaryButtonDown() & & ! e.isSecondaryButtonDown() & & ! e.i...` | Hears a mouse event anywhere in the scene with no button down: nothing is held after all. |
| 1007 | `Kept.Places.GONE` | `(o, was, now) -> { if(! Boolean.TRUE.equals(now)) GRIPPED.clear(); }` | Hears the window lose its focus, or a held scroller leave its scene: a release after either may never come. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 114 | `private Scope root` |  |
| 116 | `private int draws` | Draws served since the pool last started afresh: 0 means the next draw makes every node new. |
| 118 | `private int lastMade, lastKept` | At the last draw: the nodes it made new, and the nodes it handed back (what KeptCheck counts). |
| 120 | `private long madeTotal, totalDraws` | Lifetime totals, so several draws in one redraw cannot hide the earlier draws' allocations. |
| 149 | `private Map<Class<?>, List<Node>> made` |  |
| 150 | `private Map<Class<?>, List<Node>> making` |  |
| 151 | `private final Map<Class<?>, Integer> taken` |  |
| 152 | `private Map<Object, Scope> inner` |  |
| 153 | `private Map<Object, Scope> innerMaking` |  |
| 158 | `private final java.util.LinkedHashMap<Object, Scope> parkedKeys` | The inner scopes parkedScope() was asked for, the least recently asked first (an access-ordered map: asking again moves a key to the end), so a scope that has more than PARKED_MAX lets go the eldest and never an arbit... |
| 194 | `final Draw outer` | The draw this one was begun inside, or null (UP2: a draw of another pool within a draw). |
| 195 | `final ArrayDeque<Scope> scopes` |  |
| 196 | `final List<Scope> begun` |  |
| 197 | `final List<Staging> staged` |  |
| 198 | `final List<Node> handedBack` |  |
| 199 | `final Set<Node> made` |  |
| 200 | `final Set<Node> tipped` |  |
| 201 | `final Set<Property<?>> given` |  |
| 202 | `final Map<Node, Scene> detached` |  |
| 216 | `private static Draw drawing` | The draw on now, or null: then every call here makes a new node. |
| 218 | `private static Draw settling` | The draw whose staged lists are committing, when constructors must behave outside a draw. |
| 221 | `static Consumer<Node> layoutObserver` | Bench observation of JavaFX layout requests, null during ordinary play (FX thread only). |
| 223 | `static Consumer<Node> sizeObserver` | The preferred-size convenience setter bypasses Parent.requestLayout; observe its calls directly. |
| 473 | `private ObservableList<Node> stage` |  |
| 504 | `private ObservableList<Node> stage` |  |
| 535 | `private ObservableList<Node> stage` |  |
| 566 | `private ObservableList<Node> stage` |  |
| 597 | `private ObservableList<Node> stage` |  |
| 631 | `private ObservableList<Node> stage` |  |
| 632 | `private ObservableList<ColumnConstraints> columns` |  |
| 633 | `private ObservableList<RowConstraints> rows` |  |
| 1028 | `private final List<Place> places` |  |
| 1029 | `private final Runnable pulse` |  |
| 1030 | `private Scene scene` |  |
| 1031 | `private boolean closed` |  |
| 1033 | `private boolean stirred` | Whether a held scroller's content or window moved since the last frame; the frames in a row that moved none, and all of them. |
| 1034 | `private int quiet, pulses` |  |
| 1038 | `final ScrollPane at` |  |
| 1039 | `final Node content` |  |
| 1040 | `final double value, px` |  |
| 1041 | `final int end` |  |
| 1042 | `double tall, window` |  |
| 1043 | `boolean theirs, putting` |  |
| 1044 | `javafx.beans.value.ChangeListener<Number> moved` |  |
| 1045 | `javafx.beans.value.ChangeListener<javafx.geometry.Bounds> sized` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 104 | 1139 | **type** `public final class Kept` | A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a screen's code made at its last draw, handed back to the same code, in the order it asks for them, at the next - so a month th... |
| 106 | 1 | `private Kept()` |  |

### THE POOL, THE DRAW AND THE SCOPES (lines 108-440)

| line | len | member | says |
|---:|---:|---|---|
| 113 | 33 | **type** `static final class Pool` | One screen's kept nodes: what each of its scopes made at its last draw. |
| 122 | 1 | `long madeTotal()` _(in Kept.Pool)_ |  |
| 123 | 1 | `long totalDraws()` _(in Kept.Pool)_ |  |
| 126 | 3 | `int lastMade()` _(in Kept.Pool)_ | The nodes the last draw made new. |
| 131 | 3 | `int lastKept()` _(in Kept.Pool)_ | The nodes the last draw handed back from the one before. |
| 136 | 4 | `void forget()` _(in Kept.Pool)_ | Every node is made new at the next draw: another screen was shown, or another city opened. |
| 142 | 3 | `boolean holds()` _(in Kept.Pool)_ | Whether the next draw has kept nodes to hand back. |
| 148 | 39 | **type** `private static final class Scope` | One scope's nodes: by class, in the order the code asked for them; and its keyed inner scopes. |
| 160 | 5 | `void begin()` _(in Kept.Scope)_ |  |
| 172 | 14 | `void end()` _(in Kept.Scope)_ | What was not asked for this draw is let go: the next draw hands back only this one's - except the parked scopes (FB2, KS1-Gov), which stay as their last draw left them, up to PARKED_MAX of them in a scope, for the dra... |
| 192 | 22 | **type** `private static final class Draw` | A draw in progress. |
| 204 | 3 | `Draw(Draw outer)` _(in Kept.Draw)_ |  |
| 209 | 4 | `boolean drawing(Pool pool)` _(in Kept.Draw)_ | Whether this draw, or any it was begun inside, is drawing this pool. |
| 226 | 3 | `static boolean drawing()` | Whether a kept draw is on. |
| 242 | 41 | `static void draw(Pool pool, Runnable code)` | Runs a page's code as a kept draw from the pool: every node it asks for here is handed back from the pool's last draw where it can be, and when the code returns each box's children are set from what the code put in them. |
| 289 | 19 | `static<T> T scope(Object key, Supplier<T> code)` | Runs part of a page in a scope of its own, keyed by what it shows - a card's name, a row's sector or building - so its nodes are handed back to it and to nothing else. |
| 318 | 20 | `static<T> T parkedScope(Object key, Supplier<T> code)` | A scope for a row that comes and goes (FB2, KS1-Gov): as scope(), but the row's nodes are kept for the draw that asks for it again, not let go at the first draw that does not. |
| 340 | 6 | `static void parkedScope(Object key, Runnable code)` | parkedScope() for code that makes nothing to return. |
| 348 | 6 | `static void scope(Object key, Runnable code)` | The same, for code that makes nothing to return. |
| 360 | 26 | `static<T extends Node> T of(Class<T> type, Supplier<? extends T> fresh)` | The next node of this class the current scope made last time, or a new one: the one way a kept page's code makes a node. |
| 391 | 4 | `static boolean isNew(Node n)` | Whether this node was made new by the draw on now (or no draw is on): a listener or an event filter added only when this is true is added once in the node's life. |
| 397 | 3 | `private static void handBack(Draw d, Node n)` | A node handed back: optional state is settled after the drawing code has had its turn. |
| 402 | 4 | `static<T> void give(Property<T> property, T value)` | An explicit optional value, including an unchanged one, belongs to this draw. |
| 407 | 3 | `private static<T> void omitted(Draw d, Property<T> p, T initial)` |  |
| 411 | 17 | `private static void resetOmitted(Draw d, Node n)` |  |
| 435 | 5 | `private static<T> void resetIfCodeSet(Property<? extends T> p, T initial)` | Back to a new node's value where it is not that already - but only a value code set: one an inline style set belongs to the style, outranks code, and would not come back until the style changed. |

### THE BOXES: their children are the draw's own list while a draw is on (lines 441-705)

| line | len | member | says |
|---:|---:|---|---|
| 446 | 7 | **type** `interface Staging` | A box that stages its children while a kept draw is on and sets them when it ends. |
| 448 | 1 | `void stage()` _(in Kept.Staging)_ | A draw has handed this box out: its children are a list of the draw's own from now. |
| 451 | 1 | `void commit()` _(in Kept.Staging)_ | The draw has ended: the real children set from the staged list, in one call, where they differ. |
| 455 | 3 | `private static void settle(ObservableList<Node> real, List<? extends Node> want)` | The real list made equal to the staged one: untouched when it already is, else in one call. |
| 460 | 5 | `static boolean same(List<? extends Node> real, List<? extends Node> want)` | Whether a children list is already these nodes, in this order. |
| 467 | 3 | `static void set(ObservableList<Node> real, List<? extends Node> want)` | A pane's children made these nodes, in one call and only where they differ (the chrome's boxes are not Kept's own). |
| 472 | 29 | **type** `static final class Column extends VBox implements Staging` | A VBox, kept. |
| 475 | 1 | `Column()` _(in Kept.Column)_ |  |
| 477 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Column)_ |  |
| 482 | 4 | `public void requestLayout()` _(in Kept.Column)_ |  |
| 487 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Column)_ |  |
| 491 | 3 | `public void stage()` _(in Kept.Column)_ |  |
| 495 | 5 | `public void commit()` _(in Kept.Column)_ |  |
| 503 | 29 | **type** `static final class Row extends HBox implements Staging` | An HBox, kept. |
| 506 | 1 | `Row()` _(in Kept.Row)_ |  |
| 508 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Row)_ |  |
| 513 | 4 | `public void requestLayout()` _(in Kept.Row)_ |  |
| 518 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Row)_ |  |
| 522 | 3 | `public void stage()` _(in Kept.Row)_ |  |
| 526 | 5 | `public void commit()` _(in Kept.Row)_ |  |
| 534 | 29 | **type** `static final class Stack extends StackPane implements Staging` | A StackPane, kept. |
| 537 | 1 | `Stack()` _(in Kept.Stack)_ |  |
| 539 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Stack)_ |  |
| 544 | 4 | `public void requestLayout()` _(in Kept.Stack)_ |  |
| 549 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Stack)_ |  |
| 553 | 3 | `public void stage()` _(in Kept.Stack)_ |  |
| 557 | 5 | `public void commit()` _(in Kept.Stack)_ |  |
| 565 | 29 | **type** `static final class Flow extends FlowPane implements Staging` | A FlowPane, kept. |
| 568 | 1 | `Flow()` _(in Kept.Flow)_ |  |
| 570 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Flow)_ |  |
| 575 | 4 | `public void requestLayout()` _(in Kept.Flow)_ |  |
| 580 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Flow)_ |  |
| 584 | 3 | `public void stage()` _(in Kept.Flow)_ |  |
| 588 | 5 | `public void commit()` _(in Kept.Flow)_ |  |
| 596 | 29 | **type** `static final class Plain extends Pane implements Staging` | A plain Pane, kept: its children placed by the code (layoutX and layoutY), not by the pane. |
| 599 | 1 | `Plain()` _(in Kept.Plain)_ |  |
| 601 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Plain)_ |  |
| 606 | 4 | `public void requestLayout()` _(in Kept.Plain)_ |  |
| 611 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Plain)_ |  |
| 615 | 3 | `public void stage()` _(in Kept.Plain)_ |  |
| 619 | 5 | `public void commit()` _(in Kept.Plain)_ |  |
| 630 | 37 | **type** `static final class Grid extends GridPane implements Staging` | A GridPane, kept: constraints stage with children. |
| 635 | 1 | `Grid()` _(in Kept.Grid)_ |  |
| 637 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.Grid)_ |  |
| 642 | 4 | `public void requestLayout()` _(in Kept.Grid)_ |  |
| 647 | 3 | `public ObservableList<Node> getChildren()` _(in Kept.Grid)_ |  |
| 651 | 5 | `public void stage()` _(in Kept.Grid)_ |  |
| 657 | 9 | `public void commit()` _(in Kept.Grid)_ |  |
| 668 | 3 | `static ObservableList<ColumnConstraints> columns(GridPane grid)` |  |
| 672 | 3 | `static ObservableList<RowConstraints> rows(GridPane grid)` |  |
| 676 | 10 | `private static<T> void settleConstraints(ObservableList<T> actual, List<T> want, java.util.function.BiPredicate<T, T> same)` |  |
| 687 | 6 | `private static boolean sameColumn(ColumnConstraints a, ColumnConstraints b)` |  |
| 694 | 6 | `private static boolean sameRow(RowConstraints a, RowConstraints b)` |  |
| 702 | 3 | `static Group group()` | A Group, kept: Group's getChildren() is final, so a kept group's children are set through {@link #children}. |

### THE NODES, AS THE CODE ASKS FOR THEM (lines 706-812)

| line | len | member | says |
|---:|---:|---|---|
| 711 | 5 | `static VBox column(double spacing)` | A VBox with this spacing. |
| 718 | 5 | `static VBox column(double spacing, Node...kids)` | A VBox with this spacing and these children. |
| 725 | 5 | `static HBox row(double spacing)` | An HBox with this spacing. |
| 732 | 5 | `static HBox row(double spacing, Node...kids)` | An HBox with this spacing and these children. |
| 739 | 5 | `static StackPane stack(Node...kids)` | A StackPane with these children. |
| 746 | 6 | `static FlowPane flow(double hgap, double vgap)` | A FlowPane with these gaps. |
| 754 | 3 | `static GridPane grid()` | A GridPane. |
| 759 | 5 | `static Pane plain(Node...kids)` | A plain Pane with these children. |
| 766 | 3 | `static Region region()` | A Region: a spacer, a bar, a swatch. |
| 771 | 6 | **type** `static final class SizedRegion extends Region` | A plain Region with the same passive setter observation as the kept boxes. |
| 772 | 4 | `public void setPrefSize(double width, double height)` _(in Kept.SizedRegion)_ |  |
| 779 | 12 | `private static Label newLabel()` | A native Label whose skin text disappears with empty words, including raw CountUp updates. |
| 793 | 6 | `static Label label(String text)` | A Label with this text and no graphic. |
| 801 | 6 | `static Label label(String text, Node graphic)` | A Label with this text and this graphic. |
| 809 | 3 | `static void children(Group g, Node...kids)` | A Group's children set where they differ, kept or not (Group's own list cannot be staged). |

### WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE (lines 813-861)

| line | len | member | says |
|---:|---:|---|---|
| 823 | 3 | `static Tooltip tipOf(Node n)` | The tooltip installed on a node, or null. |
| 832 | 14 | `static Tooltip tip(Node n, String text, double delayMillis)` | A tooltip on a node with this text and delay: the node's own, its text set, when it has one and a draw is on; else a new one installed, as Tooltip.install did. |
| 848 | 3 | `static Animation animationOf(Node n)` | The animation a node was last given through {@link #play}, or null. |
| 856 | 5 | `static void play(Node owner, Animation a)` | An animation on a node, played: the one this node was last given stopped first, so a month that lands while the last month's count-up still runs does not leave two counting one label. |

### THE PLAYER'S HAND (KP2): a control on a kept page is not set under it (lines 862-926)

| line | len | member | says |
|---:|---:|---|---|
| 879 | 22 | `static void grip(Node n)` | Makes {@link #held} true for this node between a primary-button press on it and the release that ends the press. |
| 902 | 4 | `private static void letGo(Node n)` |  |
| 912 | 4 | `static boolean held(Node n)` | Whether the player holds this node now (see {@link #grip}); a slider also counts as held while its value is changing. |
| 921 | 5 | `static void text(TextInputControl f, String text)` | A field's text set only where it differs and never while the field has the focus: a set marks the field edited and moves its caret, and the player typing owns it. |

### THE PLACE: every scroller on a kept page held in pixels across its draw (UX2, F3, 2026-11-29) (lines 927-1242)

| line | len | member | says |
|---:|---:|---|---|
| 977 | 265 | **type** `static final class Places` | The places of the scrollers on a page, taken in pixels before a kept draw and put back as the draw's new content is laid out. |
| 1012 | 3 | `static void watch(ScrollPane sp)` _(in Kept.Places)_ | A scroller's presses tracked from now on (once: the same filter given again is not added again). |
| 1017 | 10 | `private static void heed(ScrollPane sp)` _(in Kept.Places)_ | What ends a press heard from its scene, its window and the scroller itself, so a release lost mid-press leaves nothing held. |
| 1037 | 20 | **type** `private static final class Place` _(in Kept.Places)_ | One scroller's place: in pixels from its top, or at its top (-1) or foot (1); and the sizes it was last put against. |
| 1047 | 9 | `Place(ScrollPane at, double value, double px, int end)` _(in Kept.Places.Place)_ |  |
| 1059 | 3 | `static void letGo()` _(in Kept.Places)_ | The holds still waiting for their frame let go: another draw is starting, and it takes the places afresh. |
| 1069 | 17 | `static boolean across(ScrollPane page, Runnable change)` _(in Kept.Places)_ | A page whose own box changes height with no draw to hold its place across (a toast's corner given up or given back, ToastRoom): the change made under the same hold, for the page's scroller alone. |
| 1088 | 4 | `private Place place(ScrollPane sp)` _(in Kept.Places)_ | The place this hold took of a scroller, or none. |
| 1094 | 4 | `private void taken(ScrollPane sp)` _(in Kept.Places)_ | The player has taken hold of a scroller: its place is theirs. |
| 1100 | 9 | `static Places of(ScrollPane page, Node column)` _(in Kept.Places)_ | The places of a page's scroller and of every kept scroller under its column, as the last layout left them. |
| 1111 | 4 | `private static boolean under(Node n, Node column)` _(in Kept.Places)_ | Whether a node is inside another: the other is one of its parents. |
| 1117 | 4 | `static double run(ScrollPane sp)` _(in Kept.Places)_ | How far a scroller can travel: its content's height over its window's (px). |
| 1122 | 11 | `private void take(ScrollPane sp)` _(in Kept.Places)_ |  |
| 1135 | 24 | `boolean hold(Scene on)` _(in Kept.Places)_ | The draw is done: each place still ours is put back as the layout measures what the draw made. |
| 1161 | 3 | `private static boolean resized(Place p)` _(in Kept.Places)_ | Whether the scroller's content or window is another height than the place was last put against: a layout's move. |
| 1166 | 23 | `private static void put(Place p)` _(in Kept.Places)_ | One place put back against the scroller's sizes now: in pixels, clamped to the run, or at its end. |
| 1194 | 12 | `private void pulsed()` _(in Kept.Places)_ | A frame after the draw laid out: every place still ours put back once more; the hold let go once QUIET_PULSES frames in a row have moved none of its scrollers' content or window, once no place is ours, or at MAX_PULSES. |
| 1207 | 14 | `private void close()` _(in Kept.Places)_ |  |
| 1223 | 8 | `private static boolean grips(ScrollPane sp, javafx.event.EventTarget target)` _(in Kept.Places)_ | Whether a press on this starts a drag of the scroller: its own vertical bar, with any button, or anything in it where it pans. |
| 1233 | 8 | `private static boolean dragged(ScrollPane sp)` _(in Kept.Places)_ | Whether the player is dragging a scroller now: its own vertical bar held, with any button, or its content where it pans. |

