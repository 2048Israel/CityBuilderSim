package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.InvalidationListener;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * KMW1's pages: a node's sizes are its draw's, kept or not (KeptSizesCheck). Each page is drawn kept over its last draw's nodes and beside
 * the same page built new, laid out alike on a scene of its own, and the two are compared by KeptBench's signature.
 *
 * <p>WHY. A kept scope hands its nodes back by class and by order (Kept.of()), so a page whose rows before a node come or go hands the
 * node to another call: KeptCheck 33's land office on MED3's path drew 316 nodes against main's 300, and its "THE LAND IS NOT BOUGHT"
 * heading came back with the -fx-min-width USE_PREF_SIZE of the label that had stood there, which a page built new lacks (MED3-notes
 * 5a). That city's path has moved on, and main's land office no longer shows it, so this page causes it: the land office's shape, a
 * short buy's line with a size set on it said one month and not the next.
 */
public final class KeptSizesBench {
    private KeptSizesBench() { }

    /** The six sizes, in Kept's order (Kept.SIZES): min, preferred and max, wide then high. */
    public static final String[] SIZE_NAMES = { "min width", "preferred width", "max width", "min height", "preferred height", "max height" };
    /** What the short buy's line sets each size to: USE_PREF_SIZE for the min width, as the land office's lines are, a figure for the others. */
    public static final double[] SET = { Region.USE_PREF_SIZE, 180, 120, 30, 24, 18 };
    /** The preferred width a node of the game's own is born with (Born). */
    public static final double BORN_WIDTH = 64;
    /** The preferred height a listener gives a node after its draw, as a scroller fitted to its table is (FinancesScreen.acrossWhenNarrow()). */
    public static final double LISTENED_HEIGHT = 77;
    /** The max height a node of the game's own sets itself when its picture changes, and only then (SectorScreen.HousingPane's rule). */
    public static final double PICTURE_HEIGHT = 40;

    /** What a draw of the land office made: the short buy's line (null when not said) and the heading. */
    private static Label said, head;

    /** The land office's shape: the short buy's line when it is said, with a size set on it, then the heading and the offer's line, in one scope. */
    static VBox landOffice(boolean shortSaid, int size) {
        VBox page = Kept.column(6);
        List<Node> kids = new ArrayList<>();
        said = null;
        if (shortSaid) {
            said = Kept.label("SHORT BY D$1.2M: THE VAULT'S DOLLARS");
            set(said, size, SET[size]);
            kids.add(said);
        }
        head = Kept.label("THE LAND IS NOT BOUGHT");
        kids.add(head);
        kids.add(Kept.label("2 plots on offer at D$4.1M"));
        page.getChildren().setAll(kids);
        return page;
    }

    static void set(Region r, int size, double v) {
        switch (size) {
            case 0 -> r.setMinWidth(v);
            case 1 -> r.setPrefWidth(v);
            case 2 -> r.setMaxWidth(v);
            case 3 -> r.setMinHeight(v);
            case 4 -> r.setPrefHeight(v);
            default -> r.setMaxHeight(v);
        }
    }

    static double get(Region r, int size) {
        return switch (size) {
            case 0 -> r.getMinWidth();
            case 1 -> r.getPrefWidth();
            case 2 -> r.getMaxWidth();
            case 3 -> r.getMinHeight();
            case 4 -> r.getPrefHeight();
            default -> r.getMaxHeight();
        };
    }

    /** A scene of its own a page is shown, styled and laid out on, then signed. */
    private static final class Shelf {
        final StackPane root = new StackPane();

        Shelf() {
            new Scene(root, 480, 320);
        }

        List<String> show(Node page) {
            if (root.getChildren().size() != 1 || root.getChildren().get(0) != page) root.getChildren().setAll(page);
            root.applyCss();
            root.layout();
            return KeptBench.signatureOf(page);
        }
    }

    /** The first line where the kept page's signature parts from the new one's, both told; null where they are one. */
    static String difference(List<String> kept, List<String> fresh) {
        for (int i = 0; i < Math.min(kept.size(), fresh.size()); i++) {
            if (!kept.get(i).equals(fresh.get(i))) return "line " + (i + 1) + ": kept " + kept.get(i).trim() + " / new " + fresh.get(i).trim();
        }
        return kept.size() == fresh.size() ? null : kept.size() + " lines kept, " + fresh.size() + " new";
    }

    /**
     * The land office drawn kept with the short buy said, then without it, beside the second built new. handedOn: the heading of the second
     * draw is the node the first drew the short buy's line on; carried: that node had the size the line set before the second draw;
     * difference: where the kept page parts from the new one, or null.
     */
    public record Moved(boolean handedOn, boolean carried, String difference) { }

    public static Moved moved(int size) throws Exception {
        return FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            Shelf kept = new Shelf();
            VBox[] page = new VBox[1];
            Kept.draw(pool, () -> page[0] = landOffice(true, size));
            kept.show(page[0]);
            Label line = said;
            boolean carried = line != null && get(line, size) == SET[size];
            Kept.draw(pool, () -> page[0] = landOffice(false, size));
            List<String> a = kept.show(page[0]);
            boolean handedOn = head == line;
            Kept.draw(new Kept.Pool(), () -> page[0] = landOffice(false, size));
            return new Moved(handedOn, carried, difference(a, new Shelf().show(page[0])));
        });
    }

    /** The land office drawn kept through these months (the short buy said or not in each), against its last month built new: where they part, or null. */
    public static String months(int size, boolean... shortSaid) throws Exception {
        return FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            Shelf kept = new Shelf();
            VBox[] page = new VBox[1];
            List<String> a = List.of();
            for (boolean s : shortSaid) {
                Kept.draw(pool, () -> page[0] = landOffice(s, size));
                a = kept.show(page[0]);
            }
            boolean last = shortSaid[shortSaid.length - 1];
            Kept.draw(new Kept.Pool(), () -> page[0] = landOffice(last, size));
            return difference(a, new Shelf().show(page[0]));
        });
    }

    /**
     * The land office redrawn with nothing changed, the short buy said both times. same: the line is the same node; value: its size after;
     * changes: how many of the page's sizes changed in the redraw (a size reset and set back is two); difference: where the redraw parts from a page built new, or null.
     */
    public record Unchanged(boolean same, double value, int changes, String difference) { }

    public static Unchanged unchanged(int size) throws Exception {
        return FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            Shelf kept = new Shelf();
            VBox[] page = new VBox[1];
            Kept.draw(pool, () -> page[0] = landOffice(true, size));
            kept.show(page[0]);
            Label line = said;
            int[] changes = new int[1];
            InvalidationListener count = o -> changes[0]++;
            for (Node n : page[0].getChildren()) if (n instanceof Region r) watch(r, count);
            Kept.draw(pool, () -> page[0] = landOffice(true, size));
            List<String> a = kept.show(page[0]);
            boolean same = said == line;
            Kept.draw(new Kept.Pool(), () -> page[0] = landOffice(true, size));
            return new Unchanged(same, get(line, size), changes[0], difference(a, new Shelf().show(page[0])));
        });
    }

    private static void watch(Region r, InvalidationListener l) {
        r.minWidthProperty().addListener(l);
        r.prefWidthProperty().addListener(l);
        r.maxWidthProperty().addListener(l);
        r.minHeightProperty().addListener(l);
        r.prefHeightProperty().addListener(l);
        r.maxHeightProperty().addListener(l);
    }

    /** A region sized through Pieces.prefSize() at every draw, the size unchanged, redrawn: its size after, and how many of its sizes changed. */
    public record PrefSize(double width, double height, int changes) { }

    public static PrefSize prefSizeUnchanged() throws Exception {
        return FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            Region[] r = new Region[1];
            Runnable draw = () -> {
                r[0] = Kept.region();
                Pieces.prefSize(r[0], 60, 20);
            };
            Kept.draw(pool, draw);
            int[] changes = new int[1];
            watch(r[0], o -> changes[0]++);
            Kept.draw(pool, draw);
            return new PrefSize(r[0].getPrefWidth(), r[0].getPrefHeight(), changes[0]);
        });
    }

    /** A pane of the game's own that holds a Gauge. */
    static final class Holder extends Pane { }

    /**
     * A region of the game's own, sized through Pieces.prefSize() at each draw, that holds a child of its own Kept never hands out and
     * sizes it at its set() through Pieces.prefSize() too, as TimeChart sizes its `over` (TimeChart.geometry()).
     */
    static final class Gauge extends Region {
        final Region over = new Region();

        Gauge() {
            getChildren().add(over);
        }

        void set(double width, double height) {
            Pieces.prefSize(over, width, height);
        }
    }

    /**
     * The layouts an unchanged redraw asks (REV-KMW1's P1), counted as the times a parent comes to need one (Parent.needsLayoutProperty():
     * a child's requestParentLayout() marks it so, through a package-private requestLayout that no override sees): holder, of the pane
     * that holds a Gauge sized the same through Pieces.prefSize() both draws; gauge, of the Gauge by its own child, sized the same both
     * draws too. No size property of either is made before (a Region keeps its sizes in plain fields until one is, and its setter then
     * asks its parent's layout, equal value or not), so the page is laid out on a bare scene and not signed: KeptBench's signature reads
     * every styleable property, which makes them.
     */
    public record Unasked(int holder, int gauge) { }

    public static Unasked unaskedLayouts() throws Exception {
        return FollowBench.fx(() -> {
            Kept.Pool pool = new Kept.Pool();
            Holder[] h = new Holder[1];
            Gauge[] g = new Gauge[1];
            Runnable draw = () -> {
                h[0] = Kept.of(Holder.class, Holder::new);
                g[0] = Kept.of(Gauge.class, Gauge::new);
                Pieces.prefSize(g[0], 60, 20);
                g[0].set(30, 10);
                Kept.set(h[0].getChildren(), List.of(g[0]));
            };
            Kept.draw(pool, draw);
            StackPane root = new StackPane(h[0]);
            new Scene(root, 320, 200);
            root.applyCss();
            root.layout();
            int[] asked = new int[2];
            h[0].needsLayoutProperty().addListener((o, was, now) -> { if (now) asked[0]++; });
            g[0].needsLayoutProperty().addListener((o, was, now) -> { if (now) asked[1]++; });
            Kept.draw(pool, draw);
            return new Unasked(asked[0], asked[1]);
        });
    }

    /**
     * A node of the game's own that is born with a size, its constructor's, and sets its max height itself when its picture changes and
     * only then, as SectorScreen.HousingPane does: both its own for life.
     */
    static final class Born extends Region {
        private double shown = -1;

        Born() {
            setPrefWidth(BORN_WIDTH);
        }

        void picture(double height) {
            if (height == shown) return;
            shown = height;
            setMaxHeight(height);
        }
    }

    /**
     * What a node owns itself, against what its draw set, after a second draw that sets none of it: born, the preferred width a node of
     * the game's own was born with; picture, the max height it set itself in its first draw, its picture unchanged in the second;
     * listened, the preferred height a listener gave a stock region after its first draw; bound, a stock region's max width still bound
     * and at its binding's value; styled, a min width its inline style sets; drawn, the min height a stock region's first draw set under
     * a condition the second does not meet (the rule's own case: a new node's USE_COMPUTED_SIZE again).
     */
    public record Owns(double born, double picture, double listened, boolean bound, double styled, double drawn) { }

    public static Owns owns() throws Exception {
        return FollowBench.fx(() -> {
            Region holder = new Region();
            holder.setMaxWidth(222);
            Kept.Pool pool = new Kept.Pool();
            Shelf shelf = new Shelf();
            VBox[] page = new VBox[1];
            Born[] born = new Born[1];
            Region[] other = new Region[1], fitted = new Region[1];
            for (boolean first : new boolean[] { true, false }) {
                Kept.draw(pool, () -> {
                    page[0] = Kept.column(4);
                    born[0] = Kept.of(Born.class, Born::new);
                    born[0].picture(PICTURE_HEIGHT);
                    other[0] = Kept.region();
                    other[0].setStyle("-fx-min-width: 50;");
                    if (Kept.isNew(other[0])) other[0].maxWidthProperty().bind(holder.maxWidthProperty());
                    if (first) other[0].setMinHeight(30);
                    fitted[0] = Kept.region();
                    page[0].getChildren().setAll(born[0], other[0], fitted[0]);
                });
                shelf.show(page[0]);
                // ...a listener's size, set after the draw, as a scroller is fitted to its table
                if (first) fitted[0].setPrefHeight(LISTENED_HEIGHT);
            }
            return new Owns(born[0].getPrefWidth(), born[0].getMaxHeight(), fitted[0].getPrefHeight(),
                    other[0].maxWidthProperty().isBound() && other[0].getMaxWidth() == 222, other[0].getMinWidth(), other[0].getMinHeight());
        });
    }
}
