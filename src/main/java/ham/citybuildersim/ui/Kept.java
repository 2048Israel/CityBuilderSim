package ham.citybuildersim.ui;

import javafx.animation.Animation;
import javafx.beans.property.Property;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.StyleOrigin;
import javafx.css.StyleableProperty;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.event.EventHandler;
import javafx.event.WeakEventHandler;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.Consumer;

/**
 * A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a
 * screen's code made at its last draw, handed back to the same code, in the order it asks for
 * them, at the next - so a month that lands sets its figures on the page on show instead of
 * throwing the page away and building another.
 *
 * <p>WHY. Before 0.8.26 every screen was drawn by emptying the page and building it afresh
 * (UserInterface.clearMenu()), on every month the clock redraws; since KP7 every rail screen is
 * kept, and only the menu's own screens are still built that way. A node new to the scene is
 * styled from nothing - its skin made, every CSS property looked up - then laid out with its
 * text measured, then given a peer for the renderer; a node kept in place pays none of that,
 * and a label whose text is unchanged is not even laid out again. At month 4,000 of the
 * playtest's city a redraw of People cost 57 ms on the FX thread, of which 36 ms were the new
 * nodes' CSS, layout and sync and most of the rest making them (the study's probe). The way
 * out the brief named - each screen written twice, once to build and once to update - would
 * have been two code paths for every figure, free to drift apart. Here there is one: the
 * screen's own drawing code runs every time, and only where its nodes come from changes.
 *
 * <p>HOW. A screen draws inside {@link #draw(Pool, Runnable)}. Every node its code makes comes
 * through here - {@code Kept.label("12,576")}, {@code Kept.column(8)}, {@code Kept.of(Mirror.class,
 * Mirror::new)} - and inside a draw each call hands back the next node of that class the same
 * scope made last time, or a new one if it made fewer. Outside a draw every call is a new node,
 * exactly as {@code new} was, so a helper shared with screens not yet kept is unchanged for them.
 * <ul>
 * <li>The boxes are this class's own (Column, Row, Stack, Grid, Flow, Plain). While a draw is
 * on, a box's getChildren() is a list of the draw's own; when the draw ends each box's real
 * children are set from it in ONE call, and only where it differs. A node left in place is never
 * taken off the scene, and that is what keeps its style: cleared and added back in two steps
 * the same nodes cost People 20 ms (the study's ReaddProbe).</li>
 * <li>Rows that come and go are a scope each, keyed by what they show
 * ({@code Kept.scope(sector, () -> row(sector))}): a row that goes takes its own nodes with it,
 * and the rows after it keep theirs. A card is a scope too, so a chip that appears in one card
 * does not shift every label below it onto a neighbour's. A row the model writes in some months and
 * not in others (a tax's slice of a ring, a step of a bridge) is a {@link #parkedScope}: its nodes
 * wait, off the page, for the month it comes back, and are handed back as any kept node is.</li>
 * <li>A node handed back loses, at the draw's end, what the code did not give it this time - its click and hover
 * handlers, its action, its cursor, visibility, opacity, disabling and tooltip - where the code
 * set them (a value an inline style set is the style's, and left alone); so a row clickable last
 * month and not this one does not keep last month's click.</li>
 * <li>A stock node's sizes (min, preferred and max, wide and high, of a JavaFX class's node, as
 * label() and region() hand out) are the draw's that set them, not the node's (KMW1): a node handed
 * back to other code than set them - a page whose rows before it came or went, so the third label
 * of a scope is another call's label - loses at the draw's end the sizes its last draw's code set
 * and this draw's did not. A size the node was born with, or one a listener set between draws, is
 * the node's own and stays; and a node of the game's own class keeps all its sizes, which its class
 * sets by its own rule (HousingPane its height only when its picture changes); see {@link #loosen}.</li>
 * <li>Two of JavaFX's own states no draw sets (KLB1): a Label emptied after it had words keeps its skin's wrap size, so it comes
 * from {@link #newLabel}, here and in a picture that keeps labels of its own, whose text goes with its words; and a Text's height
 * depends on what labels the JVM laid out with its words before, so a Text on its own comes from {@link #text}, a centred line's
 * height always.</li>
 * <li>A picture of the game's own (Mirror, SegmentBar...) is kept with its children and told its
 * new figures through a method of its own; its constructor makes its children with new, never
 * through here, since it runs once in the picture's life.</li>
 * </ul>
 *
 * <p>THE RULES for code drawn kept, which KeptCheck holds by comparing the kept page with a page
 * built new, month after month: a node is made through here, never with new; a value set on a
 * node under a condition is set on both sides of it; a list on a node (points, path elements,
 * column constraints, style classes) is set, never added to; a listener or event handler added
 * to a node is added once ({@link #isNew}) or through {@link #play}/{@link #tip}; and the page
 * reaches the window through UserInterface.setPage(), not rootMenu.getChildren().add().
 * Two more since KP2: a style a hover changes is chosen from {@code isHover()} where the draw sets
 * it, since a pointer that has not moved stays over a kept node but sends no mouse-entered, and a
 * style set back to rest at the draw would lose the hover look; and a control keeps the player's
 * hand ({@link #held}, {@link #text}): a slider's value is set only where it differs and never
 * while the player holds it, a field's text only where it differs and never while it has the focus.
 * A draw gives optional state through {@link #give}, and a grid's constraints through {@link #columns}
 * and {@link #rows}: reset at the draw's end only what that draw did not set. An unchanged assignment
 * still counts as given, so a greyed control and an unchanged grid never reset and set back.
 * A scroll anchor candidate is a word whose transformed bounds, viewport and every ancestor clip have common positive
 * width and height: their rectangles are half open, partial words count, and its original unclipped
 * top relative to the content bounds' minimum determines order and displacement. Matching and duplicate
 * counts retain words outside the viewport.
 */
public final class Kept {

    private Kept() { }

    /* =====================================================================
       THE POOL, THE DRAW AND THE SCOPES
       ===================================================================== */

    /** One screen's kept nodes: what each of its scopes made at its last draw. A kept screen holds one. */
    static final class Pool {
        private Scope root = new Scope();
        /** Draws served since the pool last started afresh: 0 means the next draw makes every node new. */
        private int draws;
        /** At the last draw: the nodes it made new, and the nodes it handed back (what KeptCheck counts). */
        private int lastMade, lastKept;
        /** Lifetime totals, so several draws in one redraw cannot hide the earlier draws' allocations. */
        private long madeTotal, totalDraws;

        long madeTotal() { return madeTotal; }
        long totalDraws() { return totalDraws; }

        /** The nodes the last draw made new. */
        int lastMade() {
            return lastMade;
        }

        /** The nodes the last draw handed back from the one before. */
        int lastKept() {
            return lastKept;
        }

        /** Every node is made new at the next draw: another screen was shown, or another city opened. */
        void forget() {
            root = new Scope();
            draws = 0;
        }

        /** Whether the next draw has kept nodes to hand back. */
        boolean holds() {
            return draws > 0;
        }
    }

    /** One scope's nodes: by class, in the order the code asked for them; and its keyed inner scopes. */
    private static final class Scope {
        private Map<Class<?>, List<Node>> made = new HashMap<>();
        private Map<Class<?>, List<Node>> making = new HashMap<>();
        private final Map<Class<?>, Integer> taken = new HashMap<>();
        private Map<Object, Scope> inner = new HashMap<>();
        private Map<Object, Scope> innerMaking = new HashMap<>();
        /**
         * The inner scopes parkedScope() was asked for, the least recently asked first (an access-ordered map: asking again moves a key to the
         * end), so a scope that has more than PARKED_MAX lets go the eldest and never an arbitrary one.
         */
        private final java.util.LinkedHashMap<Object, Scope> parkedKeys = new java.util.LinkedHashMap<>(16, .75f, true);

        void begin() {
            making = new HashMap<>();
            innerMaking = new HashMap<>();
            taken.clear();
        }

        /**
         * What was not asked for this draw is let go: the next draw hands back only this one's - except the parked scopes (FB2, KS1-Gov),
         * which stay as their last draw left them, up to PARKED_MAX of them in a scope, for the draw that asks for them again. When there
         * are more, the ones asked for longest ago go: a row keyed by a figure ("Bought land with D$12.4M of reserves") is asked once and
         * is the first to go, and the lines that recur stay.
         */
        void end() {
            made = making;
            java.util.Iterator<Map.Entry<Object, Scope>> eldest = parkedKeys.entrySet().iterator();
            for (int over = parkedKeys.size() - PARKED_MAX; eldest.hasNext(); ) {
                Map.Entry<Object, Scope> e = eldest.next();
                if (over > 0) {
                    eldest.remove();
                    over--;
                } else if (!innerMaking.containsKey(e.getKey())) {
                    innerMaking.put(e.getKey(), e.getValue());
                }
            }
            inner = innerMaking;
        }
    }

    /** The most scopes a scope parks (parkedScope()): rows are keyed by what they say, and a few dozen is every row a page has had in a year. */
    static final int PARKED_MAX = 48;

    /** A draw in progress. */
    private static final class Draw {
        /** The draw this one was begun inside, or null (UP2: a draw of another pool within a draw). */
        final Draw outer;
        final ArrayDeque<Scope> scopes = new ArrayDeque<>();
        final List<Scope> begun = new ArrayList<>();
        final List<Staging> staged = new ArrayList<>();
        final List<Node> handedBack = new ArrayList<>();
        final Set<Node> made = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Node> tipped = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Property<?>> given = Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<Node, Scene> detached = new IdentityHashMap<>();
        /** A handed-back node's sizes at its hand-back (KMW1): the ones code had set, and of those the ones loosened (see loosen()). */
        final Map<Region, Integer> sizes = new IdentityHashMap<>();
        /** The sizes a node made new was born with: its constructor's, its own for life. */
        final Map<Region, Integer> born = new IdentityHashMap<>();

        Draw(Draw outer) {
            this.outer = outer;
        }

        /** Whether this draw, or any it was begun inside, is drawing this pool. */
        boolean drawing(Pool pool) {
            for (Draw d = this; d != null; d = d.outer) if (d.begun.contains(pool.root)) return true;
            return false;
        }
    }

    /** The draw on now, or null: then every call here makes a new node. Only ever touched on the FX thread. */
    private static Draw drawing;
    /** The draw whose staged lists are committing, when constructors must behave outside a draw. */
    private static Draw settling;

    /** Bench observation of JavaFX layout requests, null during ordinary play (FX thread only). */
    static Consumer<Node> layoutObserver;
    /** The preferred-size convenience setter bypasses Parent.requestLayout; observe its calls directly. */
    static Consumer<Node> sizeObserver;

    /** Whether a kept draw is on. */
    static boolean drawing() {
        return drawing != null;
    }

    /**
     * Runs a page's code as a kept draw from the pool: every node it asks for here is handed back
     * from the pool's last draw where it can be, and when the code returns each box's children are
     * set from what the code put in them.
     *
     * <p>A draw may be called while another is on (UP2: the header's draw reaches the envelope's,
     * which is also drawn on its own when a notice is read; a page's code may reach a refresh of the
     * chrome). A draw of ANOTHER pool inside it saves the outer draw, runs and commits as a draw of
     * its own, and restores the outer, so neither takes the other's nodes: the inner code asks its
     * own pool, and the outer's scopes are as they were. A draw of the SAME pool inside its own is
     * part of the outer draw, as it was (a pool is begun once).
     */
    static void draw(Pool pool, Runnable code) {
        Draw outer = drawing;
        if (outer != null && outer.drawing(pool)) {
            code.run();
            return;
        }
        Draw d = new Draw(outer);
        drawing = d;
        pool.root.begin();
        d.begun.add(pool.root);
        d.scopes.push(pool.root);
        try {
            code.run();
        } finally {
            // Nothing is being drawn while the boxes are settled: what a children change calls is not this draw's.
            drawing = null;
            Draw previousSettling = settling;
            settling = d;
            try {
                for (Scope s : d.begun) s.end();
                for (Node n : d.handedBack) resetOmitted(d, n);
                for (Node n : d.handedBack) if (stock(n)) settleSizes(d, (Region) n);
                for (Node n : d.made) if (stock(n)) own((Region) n, userSizes((Region) n) & ~d.born.getOrDefault(n, 0));
                for (Staging s : d.staged) s.commit();
                for (Map.Entry<Node, Scene> e : d.detached.entrySet()) {
                    if (e.getKey().getScene() != e.getValue()) letGo(e.getKey());
                }
                // A tooltip the code gave a node last time and not this time goes.
                for (Node n : d.handedBack) {
                    Tooltip t = tipOf(n);
                    if (t != null && !d.tipped.contains(n)) Tooltip.uninstall(n, t);
                }
                pool.draws++;
                pool.lastMade = d.made.size();
                pool.lastKept = d.handedBack.size();
                pool.madeTotal += d.made.size();
                pool.totalDraws++;
            } finally {
                settling = previousSettling;
                drawing = outer;
            }
        }
    }

    /**
     * Runs part of a page in a scope of its own, keyed by what it shows - a card's name, a row's
     * sector or building - so its nodes are handed back to it and to nothing else. A key used twice
     * in one draw under the same scope carries on where the first left off.
     */
    static <T> T scope(Object key, Supplier<T> code) {
        Draw d = drawing;
        if (d == null) return code.get();
        Scope parent = d.scopes.peek();
        Scope s = parent.innerMaking.get(key);
        if (s == null) {
            s = parent.inner.get(key);
            if (s == null) s = new Scope();
            s.begin();
            d.begun.add(s);
            parent.innerMaking.put(key, s);
        }
        d.scopes.push(s);
        try {
            return code.get();
        } finally {
            d.scopes.pop();
        }
    }

    /**
     * A scope for a row that comes and goes (FB2, KS1-Gov): as scope(), but the row's nodes are kept for the draw that asks for it again, not
     * let go at the first draw that does not. WHY: a line the model writes in some months and not in others (a tax's slice of the ring, a
     * step of the bridge, the arrears' lines) was made new at every return, and the Government Overview's busiest month made 45 nodes of 400
     * (47 of 378, 40 of 384, 46 of 400 on other cities' paths) against the tenth KeptCheck allows. A parked row is handed back as any kept node
     * is, set again where the draw sets it and cleared where it does not, so it equals a row built new; it is off the page while it is absent
     * (the box's children are the draw's own). A row's first appearance still makes its nodes, once; at most PARKED_MAX rows are parked in a
     * scope, the rest let go as before.
     */
    static <T> T parkedScope(Object key, Supplier<T> code) {
        Draw d = drawing;
        if (d == null) return code.get();
        Scope parent = d.scopes.peek();
        Scope s = parent.innerMaking.get(key);
        if (s == null) {
            s = parent.inner.get(key);
            if (s == null) s = new Scope();
            s.begin();
            d.begun.add(s);
            parent.innerMaking.put(key, s);
        }
        parent.parkedKeys.put(key, s);
        d.scopes.push(s);
        try {
            return code.get();
        } finally {
            d.scopes.pop();
        }
    }

    /** parkedScope() for code that makes nothing to return. */
    static void parkedScope(Object key, Runnable code) {
        parkedScope(key, () -> {
            code.run();
            return null;
        });
    }

    /** The same, for code that makes nothing to return. */
    static void scope(Object key, Runnable code) {
        scope(key, () -> {
            code.run();
            return null;
        });
    }

    /**
     * The next node of this class the current scope made last time, or a new one: the one way a
     * kept page's code makes a node. Outside a draw, always {@code fresh.get()}.
     */
    @SuppressWarnings("unchecked")
    static <T extends Node> T of(Class<T> type, Supplier<? extends T> fresh) {
        Draw d = drawing;
        if (d == null) return fresh.get();
        Scope s = d.scopes.peek();
        int i = s.taken.merge(type, 1, Integer::sum) - 1;
        List<Node> was = s.made.get(type);
        T n;
        if (was != null && i < was.size()) {
            n = (T) was.get(i);
            handBack(d, n);
        } else {
            n = fresh.get();
            d.made.add(n);
            if (stock(n)) {
                int born = userSizes((Region) n);
                if (born != 0) d.born.put((Region) n, born);
            }
        }
        s.making.computeIfAbsent(type, k -> new ArrayList<>()).add(n);
        if (n instanceof Staging st) {
            st.stage();
            d.staged.add(st);
        }
        // A kept scroller is filed for the place its next kept draw holds (Places, UX2's F3).
        if (n instanceof ScrollPane sp) {
            Places.KEPT.add(sp);
            Places.watch(sp);
        }
        return n;
    }

    /**
     * Whether this node was made new by the draw on now (or no draw is on): a listener or an event
     * filter added only when this is true is added once in the node's life.
     */
    static boolean isNew(Node n) {
        Draw d = drawing;
        return d == null || d.made.contains(n);
    }

    /** A node handed back: optional state is settled after the drawing code has had its turn. */
    private static void handBack(Draw d, Node n) {
        d.handedBack.add(n);
        if (n.hasProperties()) n.getProperties().remove("kept.anchor");
        if (stock(n)) loosen(d, (Region) n);
    }

    /** An explicit optional value, including an unchanged one, belongs to this draw. */
    static <T> void give(Property<T> property, T value) {
        if (drawing != null) drawing.given.add(property);
        // What a control runs, given while the hand is on it, goes in as its press ends (THE PRESS): the release runs what was pressed.
        if (actionOf(property) instanceof Node n) {
            abortable(n);   // ...and a reform aborts a press on it (THE REFORM)
            whenLetGo(n, property, () -> property.setValue(value));
        } else property.setValue(value);
    }

    /** The node whose action `p` is (its onAction or onMouseClicked: what a release runs), else null. */
    private static Node actionOf(Property<?> p) {
        return p.getBean() instanceof Node n && ("onAction".equals(p.getName()) || "onMouseClicked".equals(p.getName())) ? n : null;
    }

    private static <T> void omitted(Draw d, Property<T> p, T initial) {
        if (d.given.contains(p)) return;
        if (actionOf(p) instanceof Node n) whenLetGo(n, p, () -> resetIfCodeSet(p, initial));
        else resetIfCodeSet(p, initial);
    }

    private static void resetOmitted(Draw d, Node n) {
        omitted(d, n.onMouseClickedProperty(), null);
        omitted(d, n.onMousePressedProperty(), null);
        omitted(d, n.onMouseReleasedProperty(), null);
        omitted(d, n.onMouseEnteredProperty(), null);
        omitted(d, n.onMouseExitedProperty(), null);
        omitted(d, n.onMouseMovedProperty(), null);
        omitted(d, n.onMouseDraggedProperty(), null);
        omitted(d, n.onScrollProperty(), null);
        if (n instanceof ButtonBase b) omitted(d, b.onActionProperty(), null);
        omitted(d, n.managedProperty(), true);
        omitted(d, n.disableProperty(), false);
        omitted(d, n.mouseTransparentProperty(), false);
        omitted(d, n.cursorProperty(), null);
        omitted(d, n.visibleProperty(), true);
        omitted(d, n.opacityProperty(), 1.0);
    }

    /**
     * Back to a new node's value where it is not that already - but only a value code set: one an
     * inline style set belongs to the style, outranks code, and would not come back until the style
     * changed.
     */
    @SuppressWarnings("unchecked")
    private static <T> void resetIfCodeSet(Property<? extends T> p, T initial) {
        if (Objects.equals(p.getValue(), initial)) return;
        if (p instanceof StyleableProperty<?> sp && sp.getStyleOrigin() != StyleOrigin.USER) return;
        ((Property<T>) p).setValue(initial);
    }

    /* ----- a node's sizes are its draw's (KMW1) ----- */

    /**
     * The sizes a node's draw owns, by bit: min, preferred and max width, then the same three high. A region made new has all six at
     * USE_COMPUTED_SIZE; a value code set is its draw's.
     */
    static final int SIZES = 6;
    /** The key a node keeps, in its properties, the sizes its last draw's code set (a bit each, SIZES' order); absent for none. */
    private static final String OWNED = "kept.owned";

    /**
     * Whether Kept owns this node's sizes by its draw: a stock region, of a JavaFX class or of Kept's own (label(), region() and the
     * boxes hand them out), which any call of its scope may be handed. A node of the game's own class (a picture, a bar) keeps its sizes
     * as before: its class sets them by its own rule, and HousingPane sets its height only when its picture changes, so a redraw with
     * the picture unchanged sets none of it and a draw's ownership took its max height away (KeptCheck 50, the homes picture, on KMW1's
     * first build). Such a node is handed back only to calls of its own class, which is what the class's rule is written for.
     */
    static boolean stock(Node n) {
        return STOCK.get(n.getClass());
    }

    /** stock()'s answer for each class, worked out once. */
    private static final ClassValue<Boolean> STOCK = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> c) {
            return Region.class.isAssignableFrom(c) && (c.getName().startsWith("javafx.") || c.getDeclaringClass() == Kept.class);
        }
    };

    private static double size(Region r, int i) {
        return switch (i) {
            case 0 -> r.getMinWidth();
            case 1 -> r.getPrefWidth();
            case 2 -> r.getMaxWidth();
            case 3 -> r.getMinHeight();
            case 4 -> r.getPrefHeight();
            default -> r.getMaxHeight();
        };
    }

    private static javafx.beans.property.DoubleProperty sizeProperty(Region r, int i) {
        return switch (i) {
            case 0 -> r.minWidthProperty();
            case 1 -> r.prefWidthProperty();
            case 2 -> r.maxWidthProperty();
            case 3 -> r.minHeightProperty();
            case 4 -> r.prefHeightProperty();
            default -> r.maxHeightProperty();
        };
    }

    /**
     * Whether code set this size, as a value a new node lacks: not USE_COMPUTED_SIZE, not a style's (a style marks it with its origin,
     * and outranks code), and not bound (a binding is the node's for life). Code's origin is USER, or none: JavaFX 21's Region keeps a
     * size in a plain field until its property is asked for, and the property made then starts at the field's value with no origin
     * (KMW1's probe). Asked here, the property is there from now on, so a setter marks the size USER, an unchanged one too. The getter is
     * asked first, so a size nobody set makes no property.
     */
    private static boolean userSet(Region r, int i) {
        if (size(r, i) == Region.USE_COMPUTED_SIZE) return false;
        javafx.beans.property.DoubleProperty p = sizeProperty(r, i);
        StyleOrigin o = ((StyleableProperty<?>) p).getStyleOrigin();
        return !p.isBound() && (o == null || o == StyleOrigin.USER);
    }

    /** The sizes code has set on a node, a bit each. */
    static int userSizes(Region r) {
        int m = 0;
        for (int i = 0; i < SIZES; i++) if (userSet(r, i)) m |= 1 << i;
        return m;
    }

    /** The sizes this node's last draw set, a bit each (KMW1). */
    static int ownedSizes(Node n) {
        return n.hasProperties() && n.getProperties().get(OWNED) instanceof Integer m ? m : 0;
    }

    private static void own(Region r, int mask) {
        if (mask == ownedSizes(r)) return;
        if (mask == 0) r.getProperties().remove(OWNED);
        else r.getProperties().put(OWNED, mask);
    }

    /**
     * A node handed back: the sizes its last draw's code set are this draw's to set again (KMW1). Each loses its mark of code, its value
     * left as it is: the same number set again makes no change, so nothing is laid out, and a setter marks it code's again even so, an
     * unchanged one too. What is still unmarked at the draw's end the code did not set this time (settleSizes()). A size code set that the
     * last draw did not - one the node was born with, or one a listener set after the draw, as a scroller fitted to its table is - keeps its
     * mark and is left alone.
     *
     * <p>WHY. A kept scope hands its nodes back by class and by order, so where the rows before a node come or go, the third label of a scope
     * is another call's label: KeptCheck 33's land office, on MED3's path, drew 316 nodes where main's drew 300, and its "THE LAND IS NOT
     * BOUGHT" heading came back with -fx-min-width USE_PREF_SIZE from the label that had stood there, which a page built new lacks. The rule
     * that a value set under a condition is set on both sides of it holds one call to itself; no call can set what every other call of its
     * scope ever set. Which call made a node Kept cannot know without the stack; what each draw's code set it can, from the size's origin.
     */
    @SuppressWarnings("unchecked")
    private static void loosen(Draw d, Region r) {
        int owned = ownedSizes(r);
        int held = 0, loose = 0;
        for (int i = 0; i < SIZES; i++) {
            if (!userSet(r, i)) continue;
            held |= 1 << i;
            if ((owned & 1 << i) == 0) continue;
            javafx.beans.property.DoubleProperty p = sizeProperty(r, i);
            ((StyleableProperty<Number>) p).applyStyle(null, p.get());
            loose |= 1 << i;
        }
        if (held != 0) d.sizes.put(r, held << SIZES | loose);
    }

    /**
     * At the draw's end, a handed-back node's sizes (KMW1): one loosened at its hand-back that the code did not set again goes back to a new
     * node's USE_COMPUTED_SIZE, with no mark, as a new node's is; and what the code set this draw is what the node's draw owns now.
     */
    @SuppressWarnings("unchecked")
    private static void settleSizes(Draw d, Region r) {
        int at = d.sizes.getOrDefault(r, 0);
        int held = at >>> SIZES, loose = at & (1 << SIZES) - 1;
        int owned = 0;
        for (int i = 0; i < SIZES; i++) {
            int bit = 1 << i;
            if ((loose & bit) != 0) {
                javafx.beans.property.DoubleProperty p = sizeProperty(r, i);
                StyleOrigin o = ((StyleableProperty<?>) p).getStyleOrigin();
                if (o == StyleOrigin.USER) {
                    if (p.get() != Region.USE_COMPUTED_SIZE) owned |= bit;
                } else if (o == null && !p.isBound()) {
                    ((StyleableProperty<Number>) p).applyStyle(null, Region.USE_COMPUTED_SIZE);
                }
            } else if ((held & bit) == 0 && userSet(r, i)) {
                owned |= bit;
            }
        }
        own(r, owned);
    }

    /* =====================================================================
       THE BOXES: their children are the draw's own list while a draw is on
       ===================================================================== */

    /** A box that stages its children while a kept draw is on and sets them when it ends. */
    interface Staging {
        /** A draw has handed this box out: its children are a list of the draw's own from now. */
        void stage();

        /** The draw has ended: the real children set from the staged list, in one call, where they differ. */
        void commit();
    }

    /** The real list made equal to the staged one: untouched when it already is, else in one call. */
    private static void settle(ObservableList<Node> real, List<? extends Node> want) {
        if (!same(real, want)) real.setAll(want);
    }

    /** Whether a children list is already these nodes, in this order. */
    static boolean same(List<? extends Node> real, List<? extends Node> want) {
        if (real.size() != want.size()) return false;
        for (int i = 0; i < want.size(); i++) if (real.get(i) != want.get(i)) return false;
        return true;
    }

    /** A pane's children made these nodes, in one call and only where they differ (the chrome's boxes are not Kept's own). */
    static void set(ObservableList<Node> real, List<? extends Node> want) {
        settle(real, want);
    }

    /** A VBox, kept. */
    static final class Column extends VBox implements Staging {
        private ObservableList<Node> stage;

        Column() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    /** An HBox, kept. */
    static final class Row extends HBox implements Staging {
        private ObservableList<Node> stage;

        Row() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    /** A StackPane, kept. */
    static final class Stack extends StackPane implements Staging {
        private ObservableList<Node> stage;

        Stack() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    /** A FlowPane, kept. */
    static final class Flow extends FlowPane implements Staging {
        private ObservableList<Node> stage;

        Flow() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    /** A plain Pane, kept: its children placed by the code (layoutX and layoutY), not by the pane. */
    static final class Plain extends Pane implements Staging {
        private ObservableList<Node> stage;

        Plain() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    /**
     * A GridPane, kept: constraints stage with children. Equal specifications retain the grid's own
     * constraints; omitted constraints are cleared only when this draw commits.
     */
    static final class Grid extends GridPane implements Staging {
        private ObservableList<Node> stage;
        private ObservableList<ColumnConstraints> columns;
        private ObservableList<RowConstraints> rows;

        Grid() { }

        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }

        @Override public void requestLayout() {
            if (layoutObserver != null) layoutObserver.accept(this);
            super.requestLayout();
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
            columns = FXCollections.observableArrayList();
            rows = FXCollections.observableArrayList();
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            settleConstraints(getColumnConstraints(), columns, Kept::sameColumn);
            settleConstraints(getRowConstraints(), rows, Kept::sameRow);
            columns = null;
            rows = null;
            if (want != null) settle(super.getChildren(), want);
        }
    }

    static ObservableList<ColumnConstraints> columns(GridPane grid) {
        return grid instanceof Grid g && g.columns != null ? g.columns : grid.getColumnConstraints();
    }

    static ObservableList<RowConstraints> rows(GridPane grid) {
        return grid instanceof Grid g && g.rows != null ? g.rows : grid.getRowConstraints();
    }

    private static <T> void settleConstraints(ObservableList<T> actual, List<T> want,
                                              java.util.function.BiPredicate<T, T> same) {
        if (want == null) return;
        if (actual.size() == want.size()) {
            boolean equal = true;
            for (int i = 0; i < actual.size(); i++) equal &= same.test(actual.get(i), want.get(i));
            if (equal) return;
        }
        actual.setAll(want);
    }

    private static boolean sameColumn(ColumnConstraints a, ColumnConstraints b) {
        return a.getMinWidth() == b.getMinWidth() && a.getPrefWidth() == b.getPrefWidth()
                && a.getMaxWidth() == b.getMaxWidth() && a.getPercentWidth() == b.getPercentWidth()
                && a.getHgrow() == b.getHgrow() && a.getHalignment() == b.getHalignment()
                && a.isFillWidth() == b.isFillWidth();
    }

    private static boolean sameRow(RowConstraints a, RowConstraints b) {
        return a.getMinHeight() == b.getMinHeight() && a.getPrefHeight() == b.getPrefHeight()
                && a.getMaxHeight() == b.getMaxHeight() && a.getPercentHeight() == b.getPercentHeight()
                && a.getVgrow() == b.getVgrow() && a.getValignment() == b.getValignment()
                && a.isFillHeight() == b.isFillHeight();
    }

    /** A Group, kept: Group's getChildren() is final, so a kept group's children are set through {@link #children}. */
    static Group group() {
        return of(Group.class, Group::new);
    }

    /* =====================================================================
       THE NODES, AS THE CODE ASKS FOR THEM
       ===================================================================== */

    /** A VBox with this spacing. */
    static VBox column(double spacing) {
        Column c = of(Column.class, Column::new);
        c.setSpacing(spacing);
        return c;
    }

    /** A VBox with this spacing and these children. */
    static VBox column(double spacing, Node... kids) {
        VBox c = column(spacing);
        c.getChildren().setAll(kids);
        return c;
    }

    /** An HBox with this spacing. */
    static HBox row(double spacing) {
        Row r = of(Row.class, Row::new);
        r.setSpacing(spacing);
        return r;
    }

    /** An HBox with this spacing and these children. */
    static HBox row(double spacing, Node... kids) {
        HBox r = row(spacing);
        r.getChildren().setAll(kids);
        return r;
    }

    /** A StackPane with these children. */
    static StackPane stack(Node... kids) {
        Stack s = of(Stack.class, Stack::new);
        s.getChildren().setAll(kids);
        return s;
    }

    /** A FlowPane with these gaps. */
    static FlowPane flow(double hgap, double vgap) {
        Flow f = of(Flow.class, Flow::new);
        f.setHgap(hgap);
        f.setVgap(vgap);
        return f;
    }

    /** A GridPane. */
    static GridPane grid() {
        return of(Grid.class, Grid::new);
    }

    /** A plain Pane with these children. */
    static Pane plain(Node... kids) {
        Plain p = of(Plain.class, Plain::new);
        p.getChildren().setAll(kids);
        return p;
    }

    /** A Region: a spacer, a bar, a swatch. */
    static Region region() {
        return of(SizedRegion.class, SizedRegion::new);
    }

    /** A plain Region with the same passive setter observation as the kept boxes. */
    static final class SizedRegion extends Region {
        @Override public void setPrefSize(double width, double height) {
            if (sizeObserver != null) sizeObserver.accept(this);
            super.setPrefSize(width, height);
        }
    }

    /**
     * A native Label whose skin text disappears with empty words, including raw CountUp updates: what label() makes, and what a picture
     * or a screen that keeps a Label of its own across its draws makes it with, in place of new Label() (KLB1).
     *
     * <p>WHY. JavaFX 21's label skin keeps the wrap size of its last words (LabeledSkinBase's wrapWidth and wrapHeight, set only while
     * there are words), and it clips its text to that size only where the text's line is taller. A Label emptied after it had words keeps
     * its empty text line unclipped, one line high (15 px at 10 px under modena's centred bounds), where a Label that never had words has
     * it clipped to nothing; a hidden child adds nothing to its parent's bounds, so the text hidden with the words makes the two one.
     * KeptCheck 31 on RES5's path found it in SegmentBar's own segment label, made with new: a hidden empty label 0 x 15 kept against
     * 0 x 0 built new. A label made here is the same whatever words it had.
     */
    static Label newLabel() {
        Label label = new Label();
        label.getChildrenUnmodifiable().addListener((javafx.collections.ListChangeListener<Node>) change -> {
            while (change.next()) for (Node child : change.getAddedSubList()) {
                // A player's graphic may itself be Text; only the skin's text follows the label's words.
                if (child instanceof javafx.scene.text.Text && child != label.getGraphic() && !child.visibleProperty().isBound()) {
                    child.visibleProperty().bind(label.textProperty().isNotEmpty());
                }
            }
        });
        return label;
    }

    /** A Label with this text and no graphic. */
    static Label label(String text) {
        Label l = of(Label.class, Kept::newLabel);
        l.setText(text);
        if (l.getGraphic() != null) l.setGraphic(null);
        return l;
    }

    /** A Label with this text and this graphic. */
    static Label label(String text, Node graphic) {
        Label l = of(Label.class, Kept::newLabel);
        l.setText(text);
        l.setGraphic(graphic);
        return l;
    }

    /**
     * A Text on its own (not a run of a TextFlow), kept like any node, whose bounds are its line's centred bounds (LOGICAL_VERTICAL_CENTER,
     * as a label's text has under modena): the same height whatever the JVM laid out before it (KLB1). Its words still stand on their
     * baseline at its x and y, and as wide; only its box is the centred line's, a pixel or two taller.
     *
     * <p>WHY. JavaFX 21 keeps one cache of laid-out strings for the whole JVM, keyed by the words and the font (PrismTextLayout's
     * stringCache), and only centred layouts write to it: a label's. A Text in the default LOGICAL bounds that finds an entry takes its
     * runs with the centred line's metrics, and is 15 px high in Plex Mono 10 where one that finds none is 13; which it finds depends on
     * what labels with those words were laid out since the cache was last emptied (it empties at prism.cacheLayoutSize characters).
     * SectorPictureCheck 8 on RES5's path found it: Manufacturing's "132k t" 36 x 15 kept against 36 x 13 built new, nothing on either
     * node different. No state on the node carries it, so nothing a draw resets can mend it; a Text whose bounds are the centred line's
     * reads and writes the cache alike, and is one height always. Turning the cache off (-Dprism.cacheLayoutSize=0) also mends it, but
     * costs every kept page its text measuring: Services' kept month 11 to 19 ms and the Policy hub's 7.5 to 15.5 on this laptop (KLB1's
     * notes). A TextFlow's runs are laid out by their flow, as spans, which the cache never holds.
     */
    static javafx.scene.text.Text text() {
        javafx.scene.text.Text t = of(javafx.scene.text.Text.class, javafx.scene.text.Text::new);
        t.setBoundsType(javafx.scene.text.TextBoundsType.LOGICAL_VERTICAL_CENTER);
        return t;
    }

    /** A Group's children set where they differ, kept or not (Group's own list cannot be staged). */
    static void children(Group g, Node... kids) {
        settle(g.getChildren(), List.of(kids));
    }

    /* =====================================================================
       WHAT A NODE IS GIVEN THAT WOULD PILE UP ON A KEPT ONE
       ===================================================================== */

    /** The key Tooltip.install() keeps a node's tooltip under in its properties: what tipOf() reads. */
    private static final String TOOLTIP = "javafx.scene.control.Tooltip";
    /** The key play() keeps a node's last animation under in its properties, to stop it before the next. */
    private static final String ANIMATION = "kept.animation";

    /** The tooltip installed on a node, or null. */
    static Tooltip tipOf(Node n) {
        return n.getProperties().get(TOOLTIP) instanceof Tooltip t ? t : null;
    }

    /**
     * A tooltip on a node with this text and delay: the node's own, its text set, when it has one
     * and a draw is on; else a new one installed, as Tooltip.install did. Returned for anything
     * more the code sets on it.
     */
    static Tooltip tip(Node n, String text, double delayMillis) {
        Draw d = drawing;
        Tooltip t = tipOf(n);
        if (d != null && t != null) {
            if (!Objects.equals(t.getText(), text)) t.setText(text);
            if (t.getShowDelay().toMillis() != delayMillis) t.setShowDelay(Duration.millis(delayMillis));
        } else {
            t = new Tooltip(text);
            t.setShowDelay(Duration.millis(delayMillis));
            Tooltip.install(n, t);
        }
        if (d != null) d.tipped.add(n);
        return t;
    }

    /** The animation a node was last given through {@link #play}, or null. */
    static Animation animationOf(Node n) {
        return n.getProperties().get(ANIMATION) instanceof Animation a ? a : null;
    }

    /**
     * An animation on a node, played: the one this node was last given stopped first, so a month
     * that lands while the last month's count-up still runs does not leave two counting one label.
     */
    static void play(Node owner, Animation a) {
        Object was = owner.getProperties().put(ANIMATION, a);
        if (was instanceof Animation old) old.stop();
        a.play();
    }

    /* =====================================================================
       THE PLAYER'S HAND (KP2): a control on a kept page is not set under it
       ===================================================================== */

    /** The key grip() keeps a node's "held" flag under, and the marker that it has been gripped. */
    private static final String HELD = "kept.held";
    private static final String GRIP = "kept.grip";

    /**
     * Makes {@link #held} true for this node between a primary-button press on it and the release
     * that ends the press. Two event filters, added once in the node's life (a marker in its
     * properties, not {@link #isNew}, so it works outside a draw too): filters run before the node's
     * own handlers, so the release clears the flag before the release handler commits the value
     * and redraws - and that redraw is free to set the value. The scene hears a release even when
     * this node is greyed: a disable/enable during one press keeps the thumb under the hand, and
     * releasing elsewhere while disabled lets it go. Leaving the scene also lets it go.
     */
    static void grip(Node n) {
        if (n.getProperties().putIfAbsent(GRIP, Boolean.TRUE) != null) return;
        abortable(n);   // a reform lets it go (THE REFORM)
        n.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) n.getProperties().put(HELD, Boolean.TRUE);
        });
        EventHandler<MouseEvent> release = e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            letGo(n);
        };
        n.addEventFilter(MouseEvent.MOUSE_RELEASED, release);
        WeakEventHandler<MouseEvent> sceneRelease = new WeakEventHandler<>(release);
        n.sceneProperty().addListener((o, was, now) -> {
            if (was != null) was.removeEventFilter(MouseEvent.MOUSE_RELEASED, sceneRelease);
            if (now != null) now.addEventFilter(MouseEvent.MOUSE_RELEASED, sceneRelease);
            else {
                Draw draw = drawing != null ? drawing : settling;
                if (draw != null && was != null) draw.detached.putIfAbsent(n, was);
                else letGo(n);
            }
        });
        if (n.getScene() != null) n.getScene().addEventFilter(MouseEvent.MOUSE_RELEASED, sceneRelease);
    }

    private static void letGo(Node n) {
        n.getProperties().remove(HELD);
        if (n instanceof Slider s && s.isValueChanging()) s.setValueChanging(false);
    }

    /**
     * Whether the player holds this node now (see {@link #grip}); a slider also counts as held while
     * its value is changing. A kept control's value is never set while this is true: a month that
     * lands mid-drag must not move the thumb under the player's hand.
     */
    static boolean held(Node n) {
        if (n.getProperties().get(HELD) == Boolean.TRUE) return true;
        return n instanceof Slider s && s.isValueChanging();
    }

    /**
     * A field's text set only where it differs and never while the field has the focus: a set marks
     * the field edited and moves its caret, and the player typing owns it. Unless the units have moved
     * since the field was last drawn (unitsMoved()): its digits are in the old money and the draft
     * behind them was cleared, so it is set once, focused or not.
     */
    static void text(TextInputControl f, String text) {
        abortable(f);   // a reform aborts a press or a held key in it (THE REFORM)
        watchTyping(f);   // its digits' epoch (THE GESTURE)
        Object drawnIn = f.getProperties().put(UNITS, unitsMoved);
        boolean oldMoney = drawnIn != null && (int) drawnIn != unitsMoved;
        if (f.isFocused() && !oldMoney) return;
        String want = text == null ? "" : text;
        drawingBox = true;
        try {
            if (!want.equals(f.getText())) f.setText(want);
        } finally {
            drawingBox = false;
        }
        typedIn.put(f, epoch());   // drawn: its digits, and a draft typed from them, begin in today's money
        if (f.isFocused()) focusIn.put(f, epoch());
    }

    /* ----- THE UNITS MOVED: a focused box let go (REV-CUR1 delta 3, A, 2026-12-14) -----
       A reform cleared the drafts behind the boxes, but a box with the focus kept the old digits on show while the quote beside
       it read the cleared draft: all on offer, no limit. */

    /** How many times the units have moved under the window's boxes. */
    private static int unitsMoved;

    /** The property a field keeps the count it was last drawn at. */
    private static final String UNITS = "kept.units";

    /** A reform has moved the units (UserInterface.dropDraftsIfUnitsMoved()): the next draw sets every box, focused ones too. */
    static void unitsMoved() { unitsMoved++; }

    /** The count a live control (a step, a dial) takes when it is drawn: a press drawn at another count was drawn in the old money. */
    public static int units() { return unitsMoved; }

    /* ----- THE PRESS: the money's epoch belongs to a press, not to a control (REV-CUR1 delta 5, 2026-12-14) -----
       A money control drawn again while the hand was on it (Space pressed mid-press runs the clock and draws the page) ran the
       latest draw's handler at the release: fresh amounts, no limit, all of a line; and a control built once compared every later
       click with the money it was built in. An armed control records the money's epoch when the mouse goes down on it, and apart
       from that when a key does, each ended by its own release; the release hands its own press's epoch to what it runs, and the
       money's call refuses an older one with the inbox's line. Navigation reads no epoch: it works whatever the money did. What a
       control runs (its onAction, its onMouseClicked; an action button's go) is the press's too: a page drawn under the hand hands the
       held control its new one as the press ends, so the release runs what was pressed. */

    /** The window whose money the presses read, held weakly: a window closed is let go, never kept by a static here. */
    private static java.lang.ref.WeakReference<UserInterface> window = new java.lang.ref.WeakReference<>(null);

    /** The window on show (UserInterface, as it is made and at each draw): its city's epoch, and its gate that refuses another's. */
    static void money(UserInterface ui) {
        if (window.get() != ui) window = new java.lang.ref.WeakReference<>(ui);
    }

    /** The money's epoch now (Game.moneyEpoch()); none with no window. */
    public static int epoch() {
        UserInterface ui = window.get();
        return ui == null || ui.game == null ? Integer.MAX_VALUE : ui.game.moneyEpoch();
    }

    /** Whether a press taken in `epoch` is of today's money; where it is not, the inbox says so (Game.inMoneyOf()): a refused press is never silent. */
    public static boolean current(int epoch) {
        if (epoch == Integer.MAX_VALUE) return true;
        UserInterface ui = window.get();
        return ui == null || ui.game == null || ui.game.inToday(epoch);
    }

    /** The properties an armed control keeps: that it is armed, the mouse's press, each key's press, and the press its last release let go of. */
    private static final String ARMED = "kept.armed", BY_MOUSE = "kept.byMouse", BY_KEY = "kept.byKey.", LET_GO = "kept.letGo";

    /** A control armed, once: the mouse's press and each key's press record the money's epoch they went down in, each ended by its own release. */
    public static <T extends Node> T armed(T n) {
        if (n.getProperties().put(ARMED, Boolean.TRUE) == null) listen(n);
        return n;
    }

    /* ----- THE REFORM: a reform aborts all input in flight (REV-CUR1 delta 6, A, 2026-12-14) -----
       Six rounds guarded press by press, and each left another gesture: a second button's press over the first's, a release lost with
       the window's focus, a digit typed into a box the reform had not yet drawn again. A reform is rare, so it ends all input in flight
       at once: every press on every control a page keeps (the mouse's primary button, every key), every handler a draw left waiting on
       one, every box being edited, drawn again at once in the new money, and one line in the inbox says so. What is left of a press
       taken before it - its drags, its release, its click, a held key's repeats and what they type, its key's release - does nothing.
       A control taken off the page under the hand never hears its release (JavaFX 21 sends it to the nearest node still on show): the
       line is the reform's, not the release's. The window's focus leaving ends a mouse press the same way: its release is lost. */

    /** What a press ended by the window's focus leaving keeps in place of its epoch: what is left of it does nothing. */
    private static final Integer ABORTED = Integer.MIN_VALUE;

    /** A release's click and a key release's action that do nothing (a press over without them), and what an aborted key's repeats type. */
    private static final String CLICK_OFF = "kept.clickOff", ACTION_OFF = "kept.actionOff", TYPED_OFF = "kept.typedOff";

    /** The controls a press is on or a draw's handler waits on, held weakly: what a reform aborts and the window's focus leaving ends. */
    private static final java.util.Set<Node> live = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Whether a press taken in `in` is over without its release counting: ended with the window's focus, or of a money a reform has gone from. */
    private static boolean stale(Object in) {
        if (!(in instanceof Integer e)) return false;
        if (ABORTED.equals(e)) return true;
        int now = epoch();
        return e != Integer.MAX_VALUE && now != Integer.MAX_VALUE && e != now;
    }

    /**
     * A control whose presses a reform aborts (THE REFORM), and no more: what a draw gives it goes in at once. Every control a page keeps
     * is: its action given through give(), its box through text(), its grip.
     */
    static <T extends Node> T abortable(T n) {
        if (n.getProperties().putIfAbsent(ARMED, Boolean.FALSE) == null) listen(n);
        return n;
    }

    private static void listen(Node n) {
        java.util.Map<Object, Object> p = n.getProperties();
        n.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            // The hand's press is the primary button's; another's, pressed during it, is no part of it and does nothing (delta 6, 1).
            if (e.getButton() != MouseButton.PRIMARY) {
                if (p.containsKey(BY_MOUSE)) e.consume();
                return;
            }
            // A press still on record lost its release (JavaFX sent it elsewhere): over, and what the latest draw gave waits no longer (delta 6, 2).
            Object lost = p.remove(BY_MOUSE);
            if (lost != null && !pressOn(n) && !stale(lost)) putIn(n);   // a reform since, or the focus gone, already dropped or put it in
            // A press begins afresh: a release that ran nothing (the hand let go off the control) leaves no press for the next action.
            p.remove(LET_GO);
            p.remove(CLICK_OFF);
            p.put(BY_MOUSE, epoch());
            live.add(n);
            watchFocus(n);
        });
        n.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> { if (stale(p.get(BY_MOUSE))) e.consume(); });
        n.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) {
                if (p.containsKey(BY_MOUSE)) e.consume();
                return;
            }
            Object in = p.remove(BY_MOUSE);
            if (stale(in)) {   // a press taken before a reform: its release, and the click the scene makes of it, do nothing
                e.consume();
                if (n instanceof ButtonBase b) b.disarm();
                off(n, CLICK_OFF);
                told(in);
                if (ABORTED.equals(in)) in = null;   // a reform's: what it would run still takes its press's epoch, refused there too
            }
            letGoOf(n, in);
        });
        n.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (e.getButton() == MouseButton.PRIMARY ? p.remove(CLICK_OFF) != null : p.containsKey(BY_MOUSE)) e.consume();
        });
        // A held key repeats its press: the first counts. A key whose press went elsewhere lets go of nothing here.
        n.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            Object in = p.get(BY_KEY + e.getCode());
            if (stale(in)) {   // a held key's repeat, its press taken before a reform: it does nothing, nor does what it types
                p.put(TYPED_OFF, Boolean.TRUE);
                e.consume();
                return;
            }
            p.remove(TYPED_OFF);
            if (in == null) {
                // A mouse press on record with no button down lost its release: a key's press begins afresh, with what the latest draw
                // gave, as a mouse press would (REV-CUR1 delta 7, 3).
                if (p.containsKey(BY_MOUSE) && !mouseDown.contains(MouseButton.PRIMARY)) p.remove(BY_MOUSE);
                if (!pressOn(n)) putIn(n);
                p.put(BY_KEY + e.getCode(), epoch());
                p.remove(LET_GO);
                live.add(n);
            }
        });
        n.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, e -> { if (p.containsKey(TYPED_OFF)) e.consume(); });
        n.addEventFilter(javafx.scene.input.KeyEvent.KEY_RELEASED, e -> {
            Object in = p.remove(BY_KEY + e.getCode());
            if (stale(in)) {
                p.remove(TYPED_OFF);
                // A button's key let go reaches it, else it stays down; what it fires does nothing.
                if (n instanceof ButtonBase) off(n, ACTION_OFF);
                else e.consume();
                told(in);
                if (ABORTED.equals(in)) in = null;
            }
            letGoOf(n, in);
        });
        n.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (p.remove(ACTION_OFF) != null) {
                e.consume();
                return;
            }
            // A press on record with its button up lost its release (the window took it): over, as a key's press finds it (REV-CUR1 delta 7, 3).
            if (p.containsKey(BY_MOUSE) && !mouseDown.contains(MouseButton.PRIMARY)) p.remove(BY_MOUSE);
            if (!pressOn(n) && !p.containsKey(LET_GO)) putIn(n);   // fired with no press of its own (a key, code): what is shown is what runs
        });
        // A key's press belongs to the focus: one let go after the focus moved on never comes back here, so the focus leaving ends it.
        n.focusedProperty().addListener((o, was, is) -> {
            if (!is && p.keySet().removeIf(k -> k instanceof String s && s.startsWith(BY_KEY))) {
                p.remove(TYPED_OFF);
                afterPress(n);
            }
        });
    }

    /** What a release or a key's release does nothing more: its click or its action, the one the scene sends with it. */
    private static void off(Node n, String what) {
        n.getProperties().put(what, Boolean.TRUE);
        javafx.application.Platform.runLater(() -> n.getProperties().remove(what));
    }

    /** A press of a money gone, refused: the inbox's line (Game.inMoneyOf()). One ended with the window's focus is no reform's, and says nothing. */
    private static void told(Object in) {
        if (!ABORTED.equals(in)) current((Integer) in);
    }

    private static void letGoOf(Node n, Object pressedIn) {
        if (pressedIn == null) n.getProperties().remove(LET_GO);
        else n.getProperties().put(LET_GO, pressedIn);
        afterPress(n);
    }

    /** A window's focus watched, once: leaving it ends every mouse press on record (focusLost()). */
    private static final String FOCUS_WATCHED = "kept.focusWatched";

    private static void watchFocus(Node n) {
        javafx.stage.Window w = n.getScene() == null ? null : n.getScene().getWindow();
        if (w == null || w.getProperties().putIfAbsent(FOCUS_WATCHED, Boolean.TRUE) != null) return;
        w.focusedProperty().addListener((o, was, is) -> { if (!is) focusLost(); });
    }

    /**
     * The window's focus gone (REV-CUR1 delta 6, 2): a mouse press on record has lost its release. What is left of it does nothing, the
     * control lets go, and what a draw left waiting on it goes in: no reform came, so the latest draw's is what the control is for now.
     */
    static void focusLost() {
        for (Node n : new ArrayList<>(live)) {
            java.util.Map<Object, Object> p = n.getProperties();
            Object in = p.get(BY_MOUSE);
            if (in == null || stale(in)) continue;
            p.put(BY_MOUSE, ABORTED);
            p.remove(LET_GO);
            if (n instanceof ButtonBase b) b.disarm();
            letGo(n);
            afterPress(n);
        }
    }

    /** The game and the money's epoch the window's input was last seen in: a reform since aborts what is in flight. */
    private static java.lang.ref.WeakReference<Object> seenGame = new java.lang.ref.WeakReference<>(null);
    private static int seenEpoch;

    /** Whether the last reform found input in flight: a mouse press or a key held on a control. */
    private static boolean foundInFlight;

    /**
     * A reform since the window last looked (UserInterface.dropDraftsIfUnitsMoved(), as the month that brought it or the reform's button
     * is drawn): every press in flight aborted - what is left of it is refused as it comes (stale()) - every handler a draw left waiting
     * on one dropped, every button and grip let go, and every box set at the next draw, focused ones too. True if the money moved.
     */
    static boolean reformed() {
        UserInterface ui = window.get();
        if (ui == null || ui.game == null) return false;
        int now = ui.game.moneyEpoch();
        if (seenGame.get() != ui.game) {   // another city: nothing of this one's was pressed
            seenGame = new java.lang.ref.WeakReference<>(ui.game);
            seenEpoch = now;
            return false;
        }
        if (now == seenEpoch) return false;
        seenEpoch = now;
        unitsMoved++;
        Node ground = ui.frame == null ? null : ui.frame.ground;
        // A mouse press on record with no button down in the window lost its release long since: no input in flight.
        boolean held = UserInterface.pressHeld(ground);
        boolean any = false;
        for (Node n : new ArrayList<>(live)) {
            java.util.Map<Object, Object> p = n.getProperties();
            p.remove(WHEN_LET_GO);   // it waited on a press counted here, the mouse down or a key; one lost long since left nothing to see
            p.remove(LET_GO);
            if (p.containsKey(BY_MOUSE)) {
                if (held) any = true;
                else p.remove(BY_MOUSE);
            }
            for (Object k : p.keySet()) if (k instanceof String s && s.startsWith(BY_KEY)) any = true;
            if (n instanceof ButtonBase b) b.disarm();
            letGo(n);
            settled(n);
        }
        // A box's digits are its screen's draft, which the window counts (UserInterface.dropDraftsIfUnitsMoved()); a box with the focus and
        // none, or a count or a search, has nothing reset.
        foundInFlight = gesturesInFlight() | any;
        return true;
    }

    /** Whether the last reform (reformed()) found input in flight: the window's one line says it was reset. */
    static boolean foundInFlight() { return foundInFlight; }

    /** `n` off the list of controls in flight once no press is on record on it and no handler waits on it. */
    private static void settled(Node n) {
        if (n.getProperties().containsKey(WHEN_LET_GO)) return;
        for (Object k : n.getProperties().keySet()) if (BY_MOUSE.equals(k) || k instanceof String s && s.startsWith(BY_KEY)) return;
        live.remove(n);
    }

    /** What waited on `n` put in now. */
    private static void putIn(Node n) {
        if (!(n.getProperties().remove(WHEN_LET_GO) instanceof java.util.Map<?, ?> w)) return;
        for (Object r : w.values()) ((Runnable) r).run();
    }

    /** What a draw gave a control the hand was on, by the property it sets: put in as the press ends (whenLetGo()). */
    private static final String WHEN_LET_GO = "kept.whenLetGo";

    /** Whether a press is on armed `n` now: the mouse down on it, or a key down on it while it has the focus; one a reform aborted is over. */
    public static boolean pressOn(Node n) {
        if (!n.hasProperties() || !Boolean.TRUE.equals(n.getProperties().get(ARMED))) return false;
        for (java.util.Map.Entry<Object, Object> k : n.getProperties().entrySet()) {
            if ((BY_MOUSE.equals(k.getKey()) || k.getKey() instanceof String s && s.startsWith(BY_KEY)) && !stale(k.getValue())) return true;
        }
        return false;
    }

    /**
     * `apply`, what a draw sets on `n` under `what`, done now; while a press is on `n`, done as it ends instead, the latest for each
     * `what`: a page drawn under the hand never hands a held control a fresh handler, fresh amounts or a fresh limit (REV-CUR1 delta 5, ii).
     */
    public static void whenLetGo(Node n, Object what, Runnable apply) {
        Object o = n.getProperties().get(WHEN_LET_GO);
        @SuppressWarnings("unchecked")
        java.util.Map<Object, Runnable> waiting = o instanceof java.util.Map<?, ?> ? (java.util.Map<Object, Runnable>) o : null;
        if (pressOn(n)) {
            if (waiting == null) n.getProperties().put(WHEN_LET_GO, waiting = new java.util.LinkedHashMap<>());
            waiting.put(what, apply);
            return;
        }
        if (waiting != null) waiting.remove(what);
        apply.run();
    }

    /** With no press left on `n`, what waited on it put in once the release, and the click the scene makes of it, have been delivered. */
    private static void afterPress(Node n) {
        if (pressOn(n) || !(n.getProperties().get(WHEN_LET_GO) instanceof java.util.Map<?, ?> m) || m.isEmpty()) {
            settled(n);
            return;
        }
        javafx.application.Platform.runLater(() -> {
            if (pressOn(n)) return;
            putIn(n);
            settled(n);
        });
    }

    /** The epoch of the press the last release on `n` let go of, taken (its press ends here); null where the release had no press of its own. */
    static Integer released(Node n) {
        return n.getProperties().remove(LET_GO) instanceof Integer e ? e : null;
    }

    /** What a release runs on `n` is in the older of its press's epoch and `drawn`, the epoch its figures were drawn in; `drawn` alone where no press is on record (a press from code). */
    public static int pressedIn(Node n, int drawn) {
        Integer in = released(n);
        int g = Math.min(gesture(), drawn);   // and the gesture it was let go in (THE GESTURE)
        return in == null ? g : Math.min(in, g);
    }

    /** ...for an action's event: its source's press. */
    public static int pressedIn(javafx.event.Event e, int drawn) {
        return e != null && e.getSource() instanceof Node n ? pressedIn(n, drawn) : drawn;
    }

    /** The press being let go while its action runs (letGo()): a draft set there is stamped with it. */
    private static int lettingIn = Integer.MAX_VALUE;

    /** `action` run as the release on `n` lets go of its press (a step chip's, an action button's): what it stamps is the older of its draw and that press. */
    public static void letGo(Node n, Runnable action) {
        int was = lettingIn;
        lettingIn = pressedIn(n, Integer.MAX_VALUE);
        try {
            action.run();
        } finally {
            lettingIn = was;
        }
    }

    /**
     * The epoch a sum worked out in `drawn` takes when a press lets it go: the older of the two; outside a press, `drawn`. A press of a
     * money gone since is told here, at once: the sum it stamps is dropped with the money, and the player hears why (REV-CUR1 delta 5, iv).
     */
    public static int pressedIn(int drawn) {
        int in = Math.min(lettingIn, gesture());
        if (in != epoch()) current(in);
        return Math.min(in, drawn);
    }

    /** The epoch of the press being let go (letGo()), or of the gesture being delivered where older; outside both, today's. */
    public static int press() { return Math.min(lettingIn, gesture()); }

    /* ----- THE GESTURE: the money's epoch is taken as a gesture begins and carried to what it runs (REV-CUR1 delta 7, 2026-12-15) -----
       Seven rounds guarded control by control, and each found a gesture the controls' own filters missed: a right-click held alone, a
       key the scene took before the control heard it, an action fired by the keyboard after a lost press, a menu's paste. The window's
       dispatcher hears every event before any node, a popup's too (InputFence's, round everything it holds back or lets by), so the
       epoch is taken there as each gesture begins: a mouse button down, a key down (its repeats are the same gesture), a popup or a
       dialog shown, a box focused. While an event is delivered, what it runs reads the epoch of the gesture it belongs to (gesture()),
       and every money-moving call takes it (Game.Gated): one begun before a reform is refused there, with the inbox's one line. A box's
       sum carries the epoch its digits were begun in (drafted()). The watch: an input that moved the city's money without passing the
       gate is set down (ungated()), and the harnesses read it. */

    /** No gesture: an event from code. */
    private static final int NONE = Integer.MAX_VALUE;

    /** The epoch each mouse button's last press began in, and the buttons down. */
    private static final Map<MouseButton, Integer> mouseIn = new java.util.EnumMap<>(MouseButton.class);
    private static final java.util.Set<MouseButton> mouseDown = java.util.EnumSet.noneOf(MouseButton.class);

    /** The buttons the window holds down, for the benches. */
    static java.util.Set<MouseButton> buttonsDown() { return java.util.EnumSet.copyOf(mouseDown); }

    /** The epoch each key down began in: its first press; its repeats are the same gesture. */
    private static final Map<javafx.scene.input.KeyCode, Integer> keyIn = new java.util.EnumMap<>(javafx.scene.input.KeyCode.class);

    /** The epoch a popup or a dialog on show was opened in. */
    private static final Map<javafx.stage.Window, Integer> shownIn = new java.util.WeakHashMap<>();

    /** The epoch a box took the focus in, and the epoch its digits were begun in: the older of each typed change since a draw set it. */
    private static final Map<TextInputControl, Integer> focusIn = new java.util.WeakHashMap<>(), typedIn = new java.util.WeakHashMap<>();

    /** The gestures of the events being delivered, innermost last, the outermost event; and the one a deferred step carries. */
    private static int[] delivering = new int[8];
    private static int depth;
    private static javafx.event.Event outermost;
    private static int carrying = NONE;

    /** True while a draw sets a box (text()): its digits are the draw's, in today's money. */
    private static boolean drawingBox;

    /** What the watch saw: inputs that moved the city's money with no money-moving call passing the gate. */
    private static final List<String> ungated = new ArrayList<>();

    /**
     * `deliver`, the window `w` handing `e` to its nodes, with the epoch of the gesture `e` belongs to on hand (gesture()). InputFence's
     * dispatcher calls it round everything, what it holds back too, so no press, release or key is missed.
     */
    static javafx.event.Event during(javafx.event.Event e, javafx.stage.Window w, java.util.function.Supplier<javafx.event.Event> deliver) {
        int g = began(e, w);
        if (!(e instanceof javafx.scene.input.InputEvent)) g = Math.min(g, depth > 0 ? delivering[depth - 1] : carrying);   // an action fired by an input is its
        if (depth == delivering.length) delivering = java.util.Arrays.copyOf(delivering, depth * 2);
        if (depth == 0) outermost = e;
        delivering[depth++] = g;
        UserInterface ui = window.get();
        ham.citybuildersim.Game game = ui == null ? null : ui.game;
        boolean watched = depth == 1 && game != null && acts(e);
        double[] before = watched ? game.moneyPrint() : null;
        long gates = watched ? game.gatesPassed() : 0;
        int month = watched ? game.getMonth() : 0, epoch = watched ? game.moneyEpoch() : 0;
        try {
            return deliver.get();
        } finally {
            if (--depth == 0) outermost = null;
            ended(e);
            if (watched && ui.game == game && game.getMonth() == month && game.moneyEpoch() == epoch && game.gatesPassed() == gates
                    && !java.util.Arrays.equals(before, game.moneyPrint()))
                ungated.add(e.getEventType() + " on " + e.getTarget());
        }
    }

    /** An event that can act: a press, a release, a click, a key, an action. */
    private static boolean acts(javafx.event.Event e) {
        javafx.event.EventType<?> t = e.getEventType();
        return e instanceof javafx.event.ActionEvent || e instanceof javafx.scene.input.KeyEvent
                || t == MouseEvent.MOUSE_PRESSED || t == MouseEvent.MOUSE_RELEASED || t == MouseEvent.MOUSE_CLICKED;
    }

    /** The epoch the gesture `e` belongs to began in, its beginning taken here; NONE for an event no gesture made. */
    private static int began(javafx.event.Event e, javafx.stage.Window w) {
        int now = epoch();
        if (e.getEventType() == javafx.stage.WindowEvent.WINDOW_SHOWN && owned(w))
            shownIn.put(w, Math.min(now, Math.min(depth > 0 ? delivering[depth - 1] : NONE, carrying)));
        if (e.getEventType() == javafx.stage.WindowEvent.WINDOW_HIDDEN) shownIn.remove(w);
        if (w.getScene() != null) watchBoxes(w.getScene());
        watchWindow(w);
        int g = shownIn.getOrDefault(w, NONE);
        if (e instanceof MouseEvent m) {
            MouseButton b = m.getButton();
            javafx.event.EventType<? extends MouseEvent> t = m.getEventType();
            if (t == MouseEvent.MOUSE_PRESSED && b != MouseButton.NONE) {
                // A press begins a gesture of its own. A button the event says is up lost its release (off the window, or to a node gone):
                // a stale epoch kept for it made every press after the next reform stale.
                if (down(m, b)) mouseDown.removeIf(d -> !down(m, d));
                mouseIn.put(b, now);
                mouseDown.add(b);
                g = Math.min(g, now);
            } else if ((t == MouseEvent.MOUSE_RELEASED || t == MouseEvent.MOUSE_CLICKED) && b != MouseButton.NONE) {
                g = Math.min(g, mouseIn.getOrDefault(b, NONE));   // its own press's
            } else {   // a drag, a move: the buttons it is made with
                boolean says = false;
                for (MouseButton d : MouseButton.values()) says |= down(m, d);
                for (MouseButton d : mouseDown) if (!says || down(m, d)) g = Math.min(g, mouseIn.get(d));
            }
        } else if (e instanceof javafx.scene.input.KeyEvent k) {
            if (k.getEventType() == javafx.scene.input.KeyEvent.KEY_PRESSED) {
                keyIn.putIfAbsent(k.getCode(), now);
                lastKeyIn = keyIn.get(k.getCode());
            }
            if (k.getEventType() == javafx.scene.input.KeyEvent.KEY_TYPED) g = Math.min(g, lastKeyIn);   // what the last key down types
            else g = Math.min(g, keyIn.getOrDefault(k.getCode(), NONE));
            if (k.getTarget() instanceof TextInputControl t) g = Math.min(g, focusIn.getOrDefault(t, NONE));
        } else if (e instanceof javafx.scene.input.InputEvent) {   // a menu asked for, a scroll, a drop, a typed composition: what is down
            for (MouseButton d : mouseDown) g = Math.min(g, mouseIn.get(d));
            g = Math.min(g, keysDown());
            if (e instanceof javafx.scene.input.InputMethodEvent && e.getTarget() instanceof TextInputControl t) g = Math.min(g, focusIn.getOrDefault(t, NONE));
        }
        return g;
    }

    /** The oldest key down but the modifiers: a Shift held is no part of what is typed. */
    private static int keysDown() {
        int g = NONE;
        for (Map.Entry<javafx.scene.input.KeyCode, Integer> k : keyIn.entrySet()) if (!k.getKey().isModifierKey()) g = Math.min(g, k.getValue());
        return g;
    }

    /** A gesture over as its event is delivered: a button's release, a key's; a move with no button down ends any press whose release was lost. */
    private static void ended(javafx.event.Event e) {
        if (e.getEventType() == MouseEvent.MOUSE_RELEASED) mouseDown.remove(((MouseEvent) e).getButton());
        else if (e.getEventType() == MouseEvent.MOUSE_MOVED) mouseDown.clear();
        else if (e.getEventType() == javafx.scene.input.KeyEvent.KEY_RELEASED) keyIn.remove(((javafx.scene.input.KeyEvent) e).getCode());
    }

    /** Whether event `m` says button `b` is down. */
    private static boolean down(MouseEvent m, MouseButton b) {
        return switch (b) {
            case PRIMARY -> m.isPrimaryButtonDown();
            case SECONDARY -> m.isSecondaryButtonDown();
            case MIDDLE -> m.isMiddleButtonDown();
            case BACK -> m.isBackButtonDown();
            case FORWARD -> m.isForwardButtonDown();
            default -> false;
        };
    }

    /** The epoch the last key down began in: what is typed is its. */
    private static int lastKeyIn = NONE;

    /** A window's focus watched, once: the game losing it to another program ends every key and button down, their releases going there. */
    private static void watchWindow(javafx.stage.Window w) {
        if (w.getProperties().putIfAbsent(WINDOW_WATCHED, Boolean.TRUE) != null) return;
        w.focusedProperty().addListener((o, was, is) -> {
            if (!is) javafx.application.Platform.runLater(() -> {
                for (javafx.stage.Window any : javafx.stage.Window.getWindows()) if (any.isFocused()) return;   // a dialog of its own took it
                keyIn.clear();
                mouseDown.clear();
                lastKeyIn = NONE;
            });
        });
    }

    /** A popup or a dialog: a window with an owner. The stage itself opens no gesture. */
    private static boolean owned(javafx.stage.Window w) {
        return w instanceof javafx.stage.PopupWindow || w instanceof javafx.stage.Stage s && s.getOwner() != null;
    }

    /** A scene's focus watched, once: a box taking it begins a gesture, and its digits are watched for what types them. */
    private static void watchBoxes(Scene s) {
        if (s.getProperties().putIfAbsent(BOXES_WATCHED, Boolean.TRUE) != null) return;
        s.focusOwnerProperty().addListener((o, was, is) -> { if (is instanceof TextInputControl t) focusIn.put(watchTyping(t), gesture()); });
    }

    private static final String BOXES_WATCHED = "kept.boxesWatched", TYPING_WATCHED = "kept.typingWatched", WINDOW_WATCHED = "kept.windowWatched";

    /** A box's digits watched, once: a draw's set them in today's money; what is typed keeps the oldest epoch of what is left of them. */
    private static TextInputControl watchTyping(TextInputControl t) {
        if (t.getProperties().putIfAbsent(TYPING_WATCHED, Boolean.TRUE) != null) return t;
        t.textProperty().addListener((o, was, is) -> {
            if (drawingBox || depth == 0 && carrying == NONE || !t.isFocused()) {
                typedIn.put(t, epoch());
                return;
            }
            int from = was == null || was.isEmpty() ? NONE : typedIn.getOrDefault(t, NONE);
            typedIn.put(t, Math.min(from, Math.min(gesture(), focusIn.getOrDefault(t, NONE))));
        });
        return t;
    }

    /** The epoch of the gesture whose event is being delivered, or that a deferred step carries; today's outside any. */
    public static int gesture() {
        int g = Math.min(depth > 0 ? delivering[depth - 1] : NONE, carrying);
        return g == NONE ? epoch() : g;
    }

    /** `r` as a step deferred from the gesture now (a runLater, a timer's): it runs in that gesture's epoch, whenever it runs. */
    public static Runnable carried(Runnable r) {
        int g = gesture();
        return () -> {
            int was = carrying;
            carrying = g;
            try {
                r.run();
            } finally {
                carrying = was;
            }
        };
    }

    /** A sum read off box `t`: a draft in the epoch its digits were begun in, or the gesture's where that is older. */
    public static ham.citybuildersim.MoneyDraft drafted(TextInputControl t, double amount) {
        return new ham.citybuildersim.MoneyDraft(amount, typedIn(t));
    }

    /** The epoch the digits in box `t` were begun in, or the gesture's where that is older. */
    public static int typedIn(TextInputControl t) { return Math.min(gesture(), typedIn.getOrDefault(t, NONE)); }

    /** A sum worked out in a gesture: a draft in its epoch. */
    public static ham.citybuildersim.MoneyDraft draft(double amount) { return new ham.citybuildersim.MoneyDraft(amount, gesture()); }

    /** What the watch has seen since it was last read (inputs that moved the money ungated), and cleared. */
    public static List<String> ungated() {
        List<String> seen = new ArrayList<>(ungated);
        ungated.clear();
        return seen;
    }

    /**
     * Whether input was in flight as a reform landed (the gesture being delivered aside: the reform's own press): a button or a key down,
     * a menu open. The menus are closed: what they offered was of the old money.
     */
    private static boolean gesturesInFlight() {
        MouseButton own = outermost instanceof MouseEvent m ? m.getButton() : null;
        javafx.scene.input.KeyCode ownKey = outermost instanceof javafx.scene.input.KeyEvent k ? k.getCode() : null;
        boolean any = false;
        for (MouseButton b : mouseDown) any |= b != own;
        for (javafx.scene.input.KeyCode k : keyIn.keySet()) any |= k != ownKey && !k.isModifierKey();
        for (javafx.stage.Window w : new ArrayList<>(shownIn.keySet())) {
            if (w instanceof javafx.stage.PopupWindow p && !(p instanceof Tooltip) && p.isShowing()) {
                p.hide();
                any = true;
            }
        }
        return any;
    }

    /* ----- THE PLACE: a kept page holds the words in view across its draw (UX2, F3, 2026-11-29) ----- */

    /** A scroller's vvalue within this fraction of its span of an end is at that end: the end it was set to, to the float. */
    static final double AT_END = 1e-9;

    /** Frames in a row that move no held scroller's content or window before a kept draw's hold lets go: its layout has settled. */
    static final int QUIET_PULSES = 2;

    /** The most frames a kept draw's hold lasts, settled or not (a second at sixty frames), so a page that never stops moving is let go. */
    static final int MAX_PULSES = 60;

    /** Explicit end-following intent for a log: ordinary pages always hold the words being read (KAN1). */
    static void followEnd(ScrollPane log) { log.getProperties().put("kept.followEnd", Boolean.TRUE); }

    /** A changing caption's stable row key: its words may move to another row as the clock ages the log. */
    static <T extends Node> T anchor(T word, Object row) {
        word.getProperties().put("kept.anchor", new Anchor(row));
        return word;
    }

    private record Anchor(Object row) {}

    /**
     * The words in view before a kept draw, held as the draw's new content is laid out.
     *
     * <p>WHY (UX2, 2026-11-29, F3). A kept draw left each scroller's vvalue alone, and a vvalue is a fraction of how far
     * the page can travel. The ScrollPane's skin turns it back into pixels only when its content's height changes, and
     * then only to the pixel grid's step; a month that made a page's window shorter (a head above it that gained a line),
     * or grew a page left at its foot, kept the fraction, so the place moved by the fraction times the change.
     * UiSteadyCheck's build rows saw it, 0.6 to 0.8 px a month on the gate box, and the frame's width spread it. Kept's
     * rule now holds the words being read (KAN1), compensating for movement above an anchor, clamped to the available
     * travel. The top stays the top, as CSS scroll anchoring suppresses itself at zero. A log explicitly marked through
     * followEnd() follows its foot while parked there; a page's foot uses the same anchor law as its middle.
     *
     * <p>THE LAYOUT IS THE PULSE'S. The place is put back from the layout the next frames do anyway (the scroller's own
     * size listeners, then the scene's post-layout pulse), not from a layout forced inside the draw: applyCss() on the
     * page restyles every node on it, every month.
     *
     * <p>THE LAYOUT SETTLES WHEN IT SETTLES (the second dry run, 2026-11-29). The first version let go after the first
     * frame. A page can change height after it: a toast a month shows has the page's foot give its corner up (ToastRoom,
     * TS1) from a runLater, and on the gate box's headless display that padding, 49 px on the vehicles build page, came
     * after the first frame and after the hold had gone, and the skin's step left the place 0.8 px off. So the hold lasts until
     * QUIET_PULSES frames in a row have moved no held scroller's content or window, or every place is the player's, and
     * never past MAX_PULSES frames; the next kept draw, or a page drawn new, lets it go at once. A toast leaves on its own
     * clock, long after a month's hold, so ToastRoom arms the same hold at the padding itself, coming and going (across()).
     *
     * <p>WHAT IS NOT OURS. A scroller the draw moved itself (a tab's body sent to its top) is the draw's. One moved
     * between the draw and that frame while its sizes stood still (the wheel, a key, a bar dragged, a jump a click
     * queued) is the player's or the code's, and is left where they put it; so is one whose bar the player holds as the
     * month lands, or takes hold of while the hold waits. The press lets go, not the first move: a thumb's press only
     * notes where the drag starts, so the value says nothing until the pointer moves, and a late layout between the two
     * would put the place back under the held thumb (REV-UX2 on 779bc1f6a). Presses are tracked for every button from
     * before any hold (watch()), since a thumb can be held when a toast's timer ends, and one whose release is lost is let
     * go by the next mouse event with no button down, the window's focus lost or the scroller leaving its scene (heed(),
     * REV-UX2 on 7e3b14d81); a waiting hold whose place is the
     * player's is left theirs, not armed again over them (REV-UX2 on 0df7c2f56). Each putting-back looks again for a held
     * bar too. The skin's own move as the content's height changes is the only move the hold overrides.
     *
     * <p>THE EYE'S LAW (KAN1, after GSS1). Pixel keeping slid the rows in view when a row came above them; GSS1's
     * foot followed growth below the anchor instead. Mark unique visible words nearest the window's top and measure
     * their movement after layout. Words identify a row even when the node handed back by Kept now draws another row.
     * Skip ambiguous text in either band; if every marked word disappears, retain the pixel as the fallback. Nested
     * scrollers supply their own anchors. A changed viewport alone does not move words away from its top.
     */
    static final class Places {
        /** The holds waiting for their layout to settle, on the FX thread: a kept draw's, and a toast's beside it where the
         *  draw's does not hold the page (across()). Held weakly, so a window dropped while its hold waits (no frame comes
         *  to end it) is never kept by it. */
        private static final Set<Places> PENDING = Collections.newSetFromMap(new java.util.WeakHashMap<>());

        /**
         * Every scroller a kept page has made (Kept.of() files each, kept or new), held weakly: the ones a draw looks among
         * for those under its page, so it never walks the page's nodes (12,725 on Build > Industry, 1.8 ms a month).
         */
        static final Set<ScrollPane> KEPT = Collections.newSetFromMap(new java.util.WeakHashMap<>());

        /** The scrollers whose bar a mouse button holds, or whose content where they pan: any button, from its press until no button is down (heed()). */
        private static final Set<ScrollPane> GRIPPED = Collections.newSetFromMap(new java.util.WeakHashMap<>());

        /** Hears a press that takes hold of a watched scroller. */
        private static final javafx.event.EventHandler<MouseEvent> GRIP = e -> {
            if (!(e.getSource() instanceof ScrollPane sp) || !grips(sp, e.getTarget())) return;
            GRIPPED.add(sp);
            heed(sp);
            for (Places p : PENDING) p.taken(sp);
        };

        /** Hears a mouse event anywhere in the scene with no button down: nothing is held after all. */
        private static final javafx.event.EventHandler<MouseEvent> LOOSE = e -> {
            if (!e.isPrimaryButtonDown() && !e.isSecondaryButtonDown() && !e.isMiddleButtonDown()
                    && !e.isBackButtonDown() && !e.isForwardButtonDown()) GRIPPED.clear();
        };

        /** Hears the window lose its focus, or a held scroller leave its scene: a release after either may never come. */
        private static final javafx.beans.value.ChangeListener<Object> GONE = (o, was, now) -> {
            if (!Boolean.TRUE.equals(now)) GRIPPED.clear();
        };

        /** A scroller's presses tracked from now on (once: the same filter given again is not added again). */
        static void watch(ScrollPane sp) {
            sp.addEventFilter(MouseEvent.MOUSE_PRESSED, GRIP);
        }

        /**
         * Intrinsically clipped words whose original tops reach [lo, hi], independent of the viewport.
         * When requested, areas records each word's surviving rectangle for initial candidacy.
         */
        private static void words(Node n, double lo, double hi, List<Object> words, List<Double> tops,
                                  List<javafx.geometry.Bounds> areas) {
            List<Node> nodes = new ArrayList<>();
            List<Integer> parents = new ArrayList<>();
            wordsBranch(n, -1, nodes, parents);
            double[] left = new double[nodes.size()], right = new double[nodes.size()];
            double[] low = new double[nodes.size()], high = new double[nodes.size()];
            boolean[] attached = new boolean[nodes.size()];
            for (int i = 0; i < nodes.size(); i++) {
                Node at = nodes.get(i);
                int parent = parents.get(i);
                if (!at.isVisible() || parent >= 0 && (!attached[parent] || at.getParent() != nodes.get(parent))) continue;
                low[i] = parent < 0 ? Double.NEGATIVE_INFINITY : low[parent];
                high[i] = parent < 0 ? Double.POSITIVE_INFINITY : high[parent];
                left[i] = parent < 0 ? Double.NEGATIVE_INFINITY : left[parent];
                right[i] = parent < 0 ? Double.POSITIVE_INFINITY : right[parent];
                // Region bounds do not clip children. Only an actual clip limits their visible band.
                if (at.getClip() != null) {
                    javafx.geometry.Bounds clip = n.sceneToLocal(at.localToScene(at.getClip().getBoundsInParent()));
                    low[i] = Math.max(low[i], clip.getMinY());
                    high[i] = Math.min(high[i], clip.getMaxY());
                    left[i] = Math.max(left[i], clip.getMinX());
                    right[i] = Math.min(right[i], clip.getMaxX());
                    if (low[i] >= high[i] || left[i] >= right[i]) continue;
                }
                attached[i] = true;
                String w = at instanceof javafx.scene.control.Labeled l ? l.getText()
                        : at instanceof javafx.scene.text.Text t && textWords(t) ? t.getText() : null;
                if (w != null && !w.isBlank()) {
                    javafx.geometry.Bounds seen = n.sceneToLocal(at.localToScene(at.getLayoutBounds()));
                    double top = seen.getMinY() - n.getLayoutBounds().getMinY();
                    double x = Math.max(left[i], seen.getMinX()), y = Math.max(low[i], seen.getMinY());
                    double farX = Math.min(right[i], seen.getMaxX()), farY = Math.min(high[i], seen.getMaxY());
                    if (top >= lo && top <= hi && farX > x && farY > y) {
                        words.add(at.hasProperties() ? at.getProperties().getOrDefault("kept.anchor", w) : w);
                        tops.add(top);
                        if (areas != null) areas.add(new javafx.geometry.BoundingBox(x, y, farX - x, farY - y));
                    }
                }
            }
        }

        /** Snapshot ordered word branches for this walk; leave text-free artwork's geometry untouched. */
        private static void wordsBranch(Node n, int parent, List<Node> nodes, List<Integer> parents) {
            if (!n.isVisible() || n instanceof ScrollPane) return;
            boolean word = n instanceof javafx.scene.control.Labeled
                    || n instanceof javafx.scene.text.Text text && textWords(text);
            if (!word && !(n instanceof javafx.scene.Parent)) return;
            int index = nodes.size();
            nodes.add(n);
            parents.add(parent);
            if (n instanceof javafx.scene.Parent p) {
                for (Node c : p.getChildrenUnmodifiable()) wordsBranch(c, index, nodes, parents);
            }
            if (!word && nodes.size() == index + 1) {
                nodes.remove(index);
                parents.remove(index);
            }
        }

        /** A Labeled owns its caption's skin text; text inside its graphic remains independent words. */
        private static boolean textWords(javafx.scene.text.Text text) {
            Node child = text;
            for (Node owner = text.getParent(); owner != null; child = owner, owner = owner.getParent()) {
                if (owner instanceof javafx.scene.control.Labeled labeled) return labeled.getGraphic() == child;
            }
            return true;
        }

        /**
         * A page's marks: unique words in its window nearest the window's top, each with how far the content's foot lay under
         * it. Words, not nodes: a kept draw hands a box's nodes back in order, so the label at the window's top can be another
         * row's after the draw, where its words are where that row went (the Revenue page's rows, GSS1).
         */
        private static void mark(Place p) {
            List<Object> w = new ArrayList<>();
            List<Double> t = new ArrayList<>();
            List<javafx.geometry.Bounds> areas = new ArrayList<>();
            javafx.geometry.Bounds b = p.content.getLayoutBounds();
            words(p.content, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, w, t, areas);
            p.beforeWords = w;
            p.beforeTops = t;
            Integer[] order = new Integer[w.size()];
            for (int i = 0; i < order.length; i++) order[i] = i;
            java.util.Arrays.sort(order, java.util.Comparator.comparingDouble(t::get));
            // The redraw's final viewport determines the matching band. A prefilter based on the old
            // viewport can discard its only unique mark; ambiguous candidates must not crowd it out either.
            javafx.geometry.Bounds window = window(p);
            order = java.util.Arrays.stream(order).filter(i -> window != null
                    && Math.min(areas.get(i).getMaxX(), window.getMaxX()) > Math.max(areas.get(i).getMinX(), window.getMinX())
                    && Math.min(areas.get(i).getMaxY(), window.getMaxY()) > Math.max(areas.get(i).getMinY(), window.getMinY()))
                    .toArray(Integer[]::new);
            int n = order.length;
            p.marks = new Object[n];
            p.under = new double[n];
            for (int i = 0; i < n; i++) {
                p.marks[i] = w.get(order[i]);
                p.under[i] = b.getHeight() - t.get(order[i]);
            }
            p.foot = b.getHeight();
            p.markWindow = p.window;
        }

        /** The real viewport and clips above the content apply only when taking initial candidates. */
        private static javafx.geometry.Bounds window(Place p) {
            Node viewport = p.at.lookup(".viewport");
            if (viewport == null) return null;
            javafx.geometry.Bounds box = p.content.sceneToLocal(viewport.localToScene(viewport.getLayoutBounds()));
            double left = box.getMinX(), right = box.getMaxX(), top = box.getMinY(), bottom = box.getMaxY();
            for (Node ancestor = p.content.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
                if (!ancestor.isVisible()) return null;
                if (ancestor.getClip() == null) continue;
                javafx.geometry.Bounds clip = p.content.sceneToLocal(ancestor.localToScene(ancestor.getClip().getBoundsInParent()));
                left = Math.max(left, clip.getMinX()); right = Math.min(right, clip.getMaxX());
                top = Math.max(top, clip.getMinY()); bottom = Math.min(bottom, clip.getMaxY());
            }
            return right > left && bottom > top ? new javafx.geometry.BoundingBox(left, top, right - left, bottom - top) : null;
        }

        /**
         * What grew under the first unambiguous surviving mark, or NaN when none survives. Combined with total growth this
         * gives movement above that mark. Search its old viewport band and original top, expanded by the size change and the two windows;
         * two matches are ambiguous, even if one lies closer to zero growth (REV-GSS1 3).
         */
        private static double grownUnder(Place p) {
            if (p.marks == null || p.marks.length == 0) return Double.NaN;
            double foot = p.content.getLayoutBounds().getHeight();
            double reach = Math.abs(foot - p.foot) + p.markWindow + p.at.getViewportBounds().getHeight();
            List<Object> w = new ArrayList<>();
            List<Double> t = new ArrayList<>();
            words(p.content, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, w, t, null);
            Map<Object, Integer> candidates = new HashMap<>();
            for (Object mark : p.marks) candidates.merge(mark, 1, Integer::sum);
            Map<Object, List<Double>> before = new HashMap<>(), after = new HashMap<>();
            for (int j = 0; j < p.beforeWords.size(); j++) {
                Object key = p.beforeWords.get(j);
                if (candidates.getOrDefault(key, 0) == 1)
                    before.computeIfAbsent(key, k -> new ArrayList<>()).add(p.beforeTops.get(j));
            }
            for (int j = 0; j < w.size(); j++) {
                Object key = w.get(j);
                if (candidates.getOrDefault(key, 0) == 1)
                    after.computeIfAbsent(key, k -> new ArrayList<>()).add(t.get(j));
            }
            for (int i = 0; i < p.marks.length; i++) {
                Object key = p.marks[i];
                if (candidates.get(key) != 1) continue;
                double oldTop = p.foot - p.under[i];
                double low = Math.min(p.px - reach, oldTop - reach);
                double high = Math.max(p.px + p.markWindow + reach, oldTop + reach);
                int copies = 0;
                for (double top : before.getOrDefault(key, List.of())) if (top >= low && top <= high) copies++;
                if (copies != 1) continue;
                copies = 0;
                double found = Double.NaN;
                for (double top : after.getOrDefault(key, List.of())) {
                    if (top >= low && top <= high) { copies++; found = top; }
                }
                if (copies == 1) return foot - found - p.under[i];
            }
            return Double.NaN;
        }

        /** What ends a press heard from its scene, its window and the scroller itself, so a release lost mid-press leaves nothing held. */
        private static void heed(ScrollPane sp) {
            Scene on = sp.getScene();
            if (on == null) return;
            on.addEventFilter(MouseEvent.ANY, LOOSE);
            sp.sceneProperty().removeListener(GONE);
            sp.sceneProperty().addListener(GONE);
            if (on.getWindow() == null) return;
            on.getWindow().focusedProperty().removeListener(GONE);
            on.getWindow().focusedProperty().addListener(GONE);
        }

        private final List<Place> places = new ArrayList<>();
        private final Runnable pulse = this::pulsed;
        private Scene scene;
        private boolean closed;
        /** Whether a held scroller's content or window moved since the last frame; the frames in a row that moved none, and all of them. */
        private boolean stirred;
        private int quiet, pulses;

        /** One scroller's place: in pixels from its top, or at its top (-1) or foot (1); and the sizes it was last put against. */
        private static final class Place {
            final ScrollPane at;
            final Node content;
            final double value, px;
            /** -2: initially fitting top, -1: top, 0: middle, 1: foot. */
            final int end;
            double tall, window;
            /** Visible word/row candidates nearest the window's top, checked for uniqueness in the final matching band. */
            Object[] marks;
            List<Object> beforeWords;
            List<Double> beforeTops;
            double[] under;
            double foot;
            double markWindow;
            final boolean followsEnd;
            /** Space a toast temporarily gives an already-at-foot reader, independent of content growth. */
            double clearance;
            boolean theirs, putting;
            javafx.beans.value.ChangeListener<Number> moved;
            /** Hears the content laid out: words stand where layout put them only then, after the size it was given. */
            javafx.beans.value.ChangeListener<Boolean> laid;
            javafx.beans.value.ChangeListener<javafx.geometry.Bounds> sized;

            Place(ScrollPane at, double value, double px, int end) {
                this.at = at;
                this.content = at.getContent();
                this.value = value;
                this.px = px;
                this.end = end;
                this.followsEnd = end > 0 && Boolean.TRUE.equals(at.getProperties().get("kept.followEnd"));
                this.tall = content.getLayoutBounds().getHeight();
                this.window = at.getViewportBounds().getHeight();
            }
        }

        /** The holds still waiting for their frame let go: another draw is starting, and it takes the places afresh. */
        static void letGo() {
            for (Places p : new ArrayList<>(PENDING)) p.close();
        }

        /** An explicit arrival owns this scroller's zero; sibling pages retain their pending places. */
        static void release(ScrollPane page) {
            for (Places p : new ArrayList<>(PENDING)) p.taken(page);
        }

        /**
         * A page whose own box changes height with no draw to hold its place across (a toast's corner given up or given
         * back, ToastRoom): the change made under the same hold, for the page's scroller alone. A hold still waiting keeps
         * the place it took, which is the true one, and waits for this layout too, unless the place has become the
         * player's, which it stays; with none waiting on the page the place is taken now. Says whether the place is held.
         */
        static boolean across(ScrollPane page, Runnable change) {
            return across(page, change, 0);
        }

        /** A toast's temporary safe area: only its padding delta follows an already-at-foot place. */
        static boolean clearance(ScrollPane page, double delta, Runnable change) {
            return across(page, change, delta);
        }

        private static boolean across(ScrollPane page, Runnable change, double clearance) {
            boolean foot = page.getVvalue() >= page.getVmax() - AT_END * (page.getVmax() - page.getVmin());
            for (Places p : PENDING) {
                Place at = p.place(page);
                if (at == null) continue;
                boolean ours = at.moved != null && !at.theirs;
                if (ours) {
                    if (foot) at.clearance += clearance;
                    p.stirred = true;
                    p.pulses = 0;
                }
                change.run();
                return ours;
            }
            Places p = new Places();
            p.take(page);
            Place at = p.place(page);
            if (foot && at != null) at.clearance += clearance;
            change.run();
            return p.hold(page.getScene());
        }

        /** The place this hold took of a scroller, or none. */
        private Place place(ScrollPane sp) {
            for (Place p : places) if (p.at == sp) return p;
            return null;
        }

        /** The player has taken hold of a scroller: its place is theirs. */
        private void taken(ScrollPane sp) {
            Place p = place(sp);
            if (p != null) p.theirs = true;
        }

        /** The places of a page's scroller and of every kept scroller under its column, as the last layout left them. */
        static Places of(ScrollPane page, Node column) {
            letGo();
            Places p = within(column);
            if (page != null) p.take(page);
            return p;
        }

        /** One pane's actual input position, captured without retiring any sibling's pending hold. */
        static Places capture(ScrollPane page) {
            Places p = new Places();
            if (page != null) p.take(page);
            return p;
        }

        /** A sibling panel redraw owns only its descendants; other pages' pending holds stay alive. */
        static Places within(Node column) {
            Places p = new Places();
            if (column != null) {
                for (ScrollPane sp : new ArrayList<>(KEPT)) if (under(sp, column)) p.take(sp);
            }
            return p;
        }

        /** Whether a node is inside another: the other is one of its parents. */
        private static boolean under(Node n, Node column) {
            for (Node at = n.getParent(); at != null; at = at.getParent()) if (at == column) return true;
            return false;
        }

        /** How far a scroller can travel: its content's height over its window's (px). */
        static double run(ScrollPane sp) {
            double content = sp.getContent() == null ? 0 : sp.getContent().getLayoutBounds().getHeight();
            return Math.max(0, content - sp.getViewportBounds().getHeight());
        }

        private void take(ScrollPane sp) {
            if (sp.getScene() == null || sp.getContent() == null) return;
            if (place(sp) != null) return;
            watch(sp);
            double run = run(sp), span = sp.getVmax() - sp.getVmin();
            // A fitting page is physically at the top, even when End leaves a positive fraction.
            boolean log = Boolean.TRUE.equals(sp.getProperties().get("kept.followEnd"));
            if (span <= 0) return;
            double v = sp.getVvalue();
            int end = run <= 0 ? (log ? 1 : -2) : v <= sp.getVmin() + AT_END * span ? -1 : v >= sp.getVmax() - AT_END * span ? 1 : 0;
            Place p = new Place(sp, v, (v - sp.getVmin()) / span * run, end);
            if (end >= 0 && !p.followsEnd) mark(p);
            places.add(p);
        }

        /** The draw is done: each place still ours is put back as the layout measures what the draw made. Says whether any is. */
        boolean hold(Scene on) {
            if (on == null || closed) return false;
            scene = on;
            boolean any = false;
            for (Place p : places) {
                ScrollPane sp = p.at;
                if (sp.getScene() != on || sp.getContent() != p.content || sp.getVvalue() != p.value || dragged(sp)) continue;
                p.moved = (o, was, now) -> {
                    if (!p.putting && !resized(p)) p.theirs = true;
                };
                p.sized = (o, was, now) -> {
                    stirred = true;
                    put(p);
                };
                sp.vvalueProperty().addListener(p.moved);
                sp.viewportBoundsProperty().addListener(p.sized);
                p.content.layoutBoundsProperty().addListener(p.sized);
                if (p.marks != null && p.content instanceof javafx.scene.Parent laidOut) {
                    p.laid = (o, was, now) -> {
                        if (now) return;
                        stirred = true;
                        put(p);
                    };
                    laidOut.needsLayoutProperty().addListener(p.laid);
                }
                any = true;
            }
            if (!any) return false;
            PENDING.add(this);
            on.addPostLayoutPulseListener(pulse);
            return true;
        }

        /** Whether the scroller's content or window is another height than the place was last put against: a layout's move. */
        private static boolean resized(Place p) {
            return p.content.getLayoutBounds().getHeight() != p.tall || p.at.getViewportBounds().getHeight() != p.window;
        }

        /** One place put back against the scroller's sizes now: in pixels, clamped to the run, or at its end. */
        private static void put(Place p) {
            ScrollPane sp = p.at;
            if (p.theirs) return;
            if (sp.getContent() != p.content || dragged(sp)) {
                p.theirs = true;
                return;
            }
            p.tall = p.content.getLayoutBounds().getHeight();
            p.window = sp.getViewportBounds().getHeight();
            double span = sp.getVmax() - sp.getVmin(), run = Math.max(0, p.tall - p.window);
            if (span <= 0) return;
            // Keep a fitting page's numeric value; its physical top matters when it first overflows.
            if (p.end == -2 && run <= 0) return;
            double to;
            if (run <= 0 || p.end < 0) to = sp.getVmin();
            else if (p.followsEnd) to = sp.getVmax();
            else {
                // KAN1: movement ABOVE a surviving word changes the pixel; movement below it does not.
                double under = grownUnder(p);
                double shift = Double.isNaN(under) ? 0 : p.content.getLayoutBounds().getHeight() - p.foot - under;
                double at = Math.max(0, Math.min(run, p.px + shift + p.clearance));
                to = sp.getVmin() + at / run * span;
            }
            if (Math.abs(to - sp.getVvalue()) <= AT_END * span) return;
            p.putting = true;
            try {
                sp.setVvalue(to);
            } finally {
                p.putting = false;
            }
        }

        /**
         * A frame after the draw laid out: every place still ours put back once more; the hold let go once QUIET_PULSES
         * frames in a row have moved none of its scrollers' content or window, once no place is ours, or at MAX_PULSES.
         */
        private void pulsed() {
            if (closed) return;
            boolean ours = false;
            for (Place p : places) {
                if (p.moved == null) continue;
                put(p);
                ours |= !p.theirs;
            }
            quiet = stirred ? 0 : quiet + 1;
            stirred = false;
            if (!ours || quiet >= QUIET_PULSES || ++pulses >= MAX_PULSES) close();
        }

        private void close() {
            if (closed) return;
            closed = true;
            PENDING.remove(this);
            for (Place p : places) {
                if (p.moved == null) continue;
                p.at.vvalueProperty().removeListener(p.moved);
                p.at.viewportBoundsProperty().removeListener(p.sized);
                p.content.layoutBoundsProperty().removeListener(p.sized);
                if (p.laid != null && p.content instanceof javafx.scene.Parent laidOut) laidOut.needsLayoutProperty().removeListener(p.laid);
            }
            // Not from inside the pulse's own walk of its listeners: the frame after.
            Scene s = scene;
            if (s != null) javafx.application.Platform.runLater(() -> s.removePostLayoutPulseListener(pulse));
        }

        /** Whether a press on this starts a drag of the scroller: its own vertical bar, with any button, or anything in it where it pans. */
        private static boolean grips(ScrollPane sp, javafx.event.EventTarget target) {
            if (sp.isPannable()) return true;
            for (Node n = target instanceof Node t ? t : null; n != null && n != sp; n = n.getParent()) {
                if (n.getParent() == sp && n instanceof javafx.scene.control.ScrollBar bar
                        && bar.getOrientation() == javafx.geometry.Orientation.VERTICAL) return true;
            }
            return false;
        }

        /** Whether the player is dragging a scroller now: its own vertical bar held, with any button, or its content where it pans. */
        private static boolean dragged(ScrollPane sp) {
            if (GRIPPED.contains(sp) || sp.isPannable() && sp.isPressed()) return true;
            for (Node c : sp.getChildrenUnmodifiable()) {
                if (c instanceof javafx.scene.control.ScrollBar bar
                        && bar.getOrientation() == javafx.geometry.Orientation.VERTICAL && bar.isPressed()) return true;
            }
            return false;
        }
    }
}
