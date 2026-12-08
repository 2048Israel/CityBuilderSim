package ham.citybuildersim.ui;

import java.util.List;

import com.sun.javafx.font.PrismFontFactory;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;

import ham.citybuildersim.RefineryView;

/**
 * KLB1's pages: a kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new
 * is (KeptTextCheck). Each page is drawn kept over its last draw's nodes and beside the same page built new, laid out alike on a scene of
 * its own, and the two are compared by KeptBench's signature. The pages go through the game's own code, Pieces.segmentBar() and
 * SectorScreen.text(), never through Kept.newLabel() or Kept.text(), so that a build without them shows the fault.
 *
 * <p>WHY. (A) JavaFX 21's label skin keeps the wrap size of its last words (LabeledSkinBase's wrapWidth and wrapHeight), set only while
 * there are words, and clips its text to that size only where the line is taller: a Label emptied after it had words keeps its empty text
 * line unclipped, 15 px high at 10 px under modena's centred bounds, so a hidden segment label of a SegmentBar was 0 x 15 kept against
 * 0 x 0 built new (KeptCheck 31 on RES5's path). (B) JavaFX 21's PrismTextLayout keeps one JVM-wide cache of laid-out strings, keyed by the
 * words and the font; only layouts in centred bounds write it (a label's), and a plain Text in the default LOGICAL bounds that finds an
 * entry takes the centred line's metrics: "132k t" in Plex Mono 10 is 15 px high where one that finds none is 13 (SectorPictureCheck 8 on
 * RES5's path: Manufacturing's "132k t" 36 x 15 kept against 36 x 13 built new). The cache empties when the strings laid out since pass
 * PrismFontFactory.cacheLayoutSize characters, which these pages do by laying out strings of their own.
 */
public final class KeptTextBench {
    private KeptTextBench() { }

    /** The words a segment label says before it is emptied. */
    public static final String SAID = "12 ha";
    /** The size of the numbers on the bar's segments, as the land office's bar sets them (UX9: no type under 10 px). */
    public static final int CAPTION = 10;
    /** The bar's units: its segments' amounts add up to this. */
    static final double BAR_SCALE = 100;
    /** The bar's width and its band, px. */
    static final double BAR_WIDTH = 300, BAR_BAND = 18;
    /** A segment's amount wide enough to show its words, and one too narrow to (9 px of the bar, under the 4 px and the words' width the label needs). */
    public static final double WIDE = 60, NARROW = 3;

    /** The run a picture's cell says in Plex Mono 10, as Manufacturing's "132k t" is. */
    public static final String STOCK = "132k t";
    /** The size of that run's font, px. */
    public static final double STOCK_SIZE = 10;
    /** The words a picture says before it says the stock, and their face and size. */
    public static final String BEFORE = "Iron ore";
    static final double BEFORE_SIZE = 12;
    /** Where a run's baseline starts, and its colour, a dark one on the white of the plate. */
    static final double X = 20, Y = 40;
    static final String INK = "#1c2430";
    /** The plate a run is drawn alone on for the pixels: fixed in size and opaque. */
    static final double PLATE_WIDTH = 140, PLATE_HEIGHT = 60;
    /** The white of the plate: a pixel of another colour is ink. */
    static final int PLATE_ARGB = 0xFFFFFFFF;
    /** The longest string the layout cache takes (PrismTextLayout.MAX_STRING_SIZE), so the longest a filler is. */
    static final int FILLER = 256;

    /** A scene of its own a page is shown, styled and laid out on, then signed. */
    private static final class Shelf {
        final StackPane root = new StackPane();

        Shelf() {
            new Scene(root, 480, 320);
        }

        List<String> show(Node page) {
            lay(page);
            return KeptBench.signatureOf(page);
        }

        void lay(Node page) {
            if (root.getChildren().size() != 1 || root.getChildren().get(0) != page) root.getChildren().setAll(page);
            root.applyCss();
            root.layout();
        }
    }

    /** The characters the cache holds before it empties itself: Prism's own dial, read where JavaFX keeps it. */
    public static int cacheLimit() {
        return PrismFontFactory.cacheLayoutSize;
    }

    /**
     * Empties JavaFX's cache of laid-out strings: lays out, in centred bounds (the only layouts that write it), strings of FILLER
     * characters none of which another has, until they come to more than the cache holds, whatever it held before; the cache empties itself
     * when an entry would pass its size. Returns the characters laid out.
     */
    static int emptyCache() {
        Font font = Palette.Fonts.monoFont(STOCK_SIZE);
        int laid = 0;
        for (int n = 0; laid <= cacheLimit() + FILLER; n++) {
            StringBuilder s = new StringBuilder("filler " + n + " ");
            while (s.length() < FILLER) s.append("abcdefghij");
            s.setLength(FILLER);
            Text t = new Text(s.toString());
            t.setFont(font);
            t.setBoundsType(TextBoundsType.LOGICAL_VERTICAL_CENTER);
            t.getLayoutBounds();
            laid += FILLER;
        }
        return laid;
    }

    /** The first difference between two signatures, or null: as KeptSizesBench writes it. */
    static String difference(List<String> kept, List<String> fresh) {
        return KeptSizesBench.difference(kept, fresh);
    }

    /* ----- A: a segment label emptied after it had words ----- */

    /** The page a land office's bar sits on: a bar of two segments, the first saying `label` (null: nothing) at `amount` of the bar's units. */
    private static Pane barPage(String label, double amount) {
        Pane page = Kept.column(4);
        Pieces.SegmentBar bar = Pieces.segmentBar(List.of(
                new Pieces.Segment(amount, "#336699", false, null, label, null, null),
                new Pieces.Segment(BAR_SCALE - amount, "#996633", false, null, null, null, null)),
                BAR_SCALE, List.of(), BAR_WIDTH, BAR_BAND, CAPTION);
        page.getChildren().setAll(bar);
        return page;
    }

    private static Pieces.SegmentBar barOf(Pane page) {
        return (Pieces.SegmentBar) page.getChildren().get(0);
    }

    /** The first segment's label: the first Label on a bar that has no ticks. */
    private static Label labelOf(Pieces.SegmentBar bar) {
        for (Node n : bar.getChildren()) if (n instanceof Label l) return l;
        throw new IllegalStateException("the bar has no label");
    }

    /**
     * A bar drawn kept with its first segment saying `saidFirst` at `firstAmount`, shown, then with `saidNow` at `nowAmount`, beside the
     * second built new. sameBar, sameLabel: the second draw handed the bar and the segment's label back; first, shownFirst: the label's words
     * and whether it was shown after the first draw; now, shownNow: its words and whether it is shown after the second; difference: where the
     * kept bar parts from the new one, or null.
     */
    public record Emptied(boolean sameBar, boolean sameLabel, String first, boolean shownFirst, String now, boolean shownNow, String difference) {
        /** The first draw told the label words and the second left it empty and hidden: what the fixture is for. */
        public boolean emptiedAndHidden() {
            return !first.isEmpty() && now.isEmpty() && !shownNow;
        }
    }

    public static Emptied emptied(String saidFirst, double firstAmount, String saidNow, double nowAmount) throws Exception {
        return FollowBench.fx(() -> {
            Palette.Fonts.load();
            Kept.Pool pool = new Kept.Pool();
            Shelf kept = new Shelf();
            Pane[] page = new Pane[1];
            Kept.draw(pool, () -> page[0] = barPage(saidFirst, firstAmount));
            kept.show(page[0]);
            Pieces.SegmentBar bar = barOf(page[0]);
            Label label = labelOf(bar);
            String first = label.getText();
            boolean shownFirst = label.isVisible();
            Kept.draw(pool, () -> page[0] = barPage(saidNow, nowAmount));
            List<String> a = kept.show(page[0]);
            Pieces.SegmentBar again = barOf(page[0]);
            boolean sameBar = again == bar, sameLabel = labelOf(again) == label;
            String now = labelOf(again).getText();
            boolean shownNow = labelOf(again).isVisible();
            Kept.draw(new Kept.Pool(), () -> page[0] = barPage(saidNow, nowAmount));
            return new Emptied(sameBar, sameLabel, first, shownFirst, now, shownNow, difference(a, new Shelf().show(page[0])));
        });
    }

    /** What a plain Label's box is, in a parent that sizes it as a bar sizes its labels: after words, emptied, and never told any. */
    public record Boxes(double emptied, double never) { }

    /** A pane that sizes a label to its words, and to nothing and hidden when it has none, as SegmentBar does its segment labels. */
    private static final class Sizer extends Pane {
        Sizer(Node... kids) {
            super(kids);
        }

        @Override protected void layoutChildren() {
            for (Node n : getChildren()) {
                Label l = (Label) n;
                boolean words = !l.getText().isEmpty();
                l.setVisible(words);
                l.resizeRelocate(0, 0, words ? l.prefWidth(-1) : 0, words ? l.prefHeight(-1) : 0);
            }
        }
    }

    /**
     * The state of JavaFX's own the fixtures rest on, with no code of the game's: a Label told words, laid out, then emptied, against one
     * that was never told any, on one shelf, styled alike and sized as a bar sizes its labels; their heights in their parent.
     */
    public static Boxes boxes() throws Exception {
        return FollowBench.fx(() -> {
            Palette.Fonts.load();
            Label emptied = new Label(), never = new Label();
            String style = Palette.figure(CAPTION, Palette.TEXT_HEAD);
            emptied.setStyle(style);
            never.setStyle(style);
            Pane pane = new Sizer(emptied, never);
            emptied.setText(SAID);
            Shelf shelf = new Shelf();
            shelf.lay(pane);
            emptied.setText("");
            shelf.lay(pane);
            return new Boxes(emptied.getBoundsInParent().getHeight(), never.getBoundsInParent().getHeight());
        });
    }

    /* ----- B: a Text laid out after a label of its words ----- */

    /** A label of the stock words in the stock font, shown and laid out on a shelf of its own: the layout that writes the cache. */
    private static void layOutLabel() {
        Label label = new Label(STOCK);
        label.setFont(Palette.Fonts.monoFont(STOCK_SIZE));
        new Shelf().lay(label);
    }

    /** A Text of the stock words in the stock font, in the default LOGICAL bounds, laid out: its height. */
    private static double plainHeight() {
        Text t = new Text(STOCK);
        t.setFont(Palette.Fonts.monoFont(STOCK_SIZE));
        return t.getLayoutBounds().getHeight();
    }

    /**
     * What puts a Text on its own at a height: afterLabel, a plain Text of the stock words laid out right after a Label of them; afterEmptied,
     * one laid out after the cache was emptied; laid, the characters of fillers laid out to empty it, and limit, the characters the cache holds.
     */
    public record Cache(double afterLabel, double afterEmptied, int laid, int limit) { }

    public static Cache cache() throws Exception {
        return FollowBench.fx(() -> {
            Palette.Fonts.load();
            emptyCache();
            layOutLabel();
            double afterLabel = plainHeight();
            int laid = emptyCache();
            return new Cache(afterLabel, plainHeight(), laid, cacheLimit());
        });
    }

    /** The picture's run of words at the stock place, as the model hands one to SectorScreen. */
    private static RefineryView.Words words(String text, RefineryView.Face face, double size, boolean halo) {
        return new RefineryView.Words(text, X, Y, face, size, INK, RefineryView.Align.START, 0, halo);
    }

    private static RefineryView.Words before(boolean halo) {
        return words(BEFORE, RefineryView.Face.SANS_STRONG, BEFORE_SIZE, halo);
    }

    private static RefineryView.Words stock(boolean halo) {
        return words(STOCK, RefineryView.Face.MONO, STOCK_SIZE, halo);
    }

    /** The page a picture's words sit on: what SectorScreen.text() draws for them. */
    private static Pane wordsPage(RefineryView.Words w) {
        Pane page = Kept.of(Pane.class, Pane::new);
        page.getChildren().setAll(SectorScreen.text(w));
        return page;
    }

    /** The run itself: the last Text on the page (a halo is drawn under it). */
    private static Text runOf(Pane page) {
        Text last = null;
        for (Node n : page.getChildren()) if (n instanceof Text t) last = t;
        return last;
    }

    /**
     * A picture's words drawn kept as BEFORE, then redrawn as the stock words, beside the stock words built new. sameText: the redraw handed
     * back the Text the first draw made; keptHeight, freshHeight: the stock run's height, kept and new; difference: where the kept page
     * parts from the new one, or null.
     */
    public record Redrawn(boolean sameText, double keptHeight, double freshHeight, String difference) { }

    /**
     * emptiedFirst false: a Label of the stock words is laid out before the kept redraw, and the cache emptied before the page is built new;
     * true: the cache is emptied before the kept redraw, and the Label laid out after it, before the page is built new.
     */
    public static Redrawn redrawn(boolean emptiedFirst, boolean halo) throws Exception {
        return FollowBench.fx(() -> {
            Palette.Fonts.load();
            emptyCache();
            Kept.Pool pool = new Kept.Pool();
            Shelf kept = new Shelf();
            Pane[] page = new Pane[1];
            Kept.draw(pool, () -> page[0] = wordsPage(before(halo)));
            kept.show(page[0]);
            Text first = runOf(page[0]);
            if (emptiedFirst) emptyCache();
            else layOutLabel();
            Kept.draw(pool, () -> page[0] = wordsPage(stock(halo)));
            List<String> a = kept.show(page[0]);
            boolean same = runOf(page[0]) == first;
            double keptHeight = runOf(page[0]).getLayoutBounds().getHeight();
            if (emptiedFirst) layOutLabel();
            else emptyCache();
            Kept.draw(new Kept.Pool(), () -> page[0] = wordsPage(stock(halo)));
            List<String> b = new Shelf().show(page[0]);
            return new Redrawn(same, keptHeight, runOf(page[0]).getLayoutBounds().getHeight(), difference(a, b));
        });
    }

    /**
     * A run of words alone on a plate, drawn as SectorScreen.text() draws it and as a plain Text of the same words, font, fill, x and y does,
     * each on a plate of PLATE_WIDTH x PLATE_HEIGHT: width, height, the pixels of the first that are not the plate's white (the words are
     * there), and how many pixels of the two differ.
     */
    public record Pixels(int width, int height, int inked, int differing) { }

    public static Pixels pixels(String text, RefineryView.Face face, double size) throws Exception {
        return FollowBench.fx(() -> {
            Palette.Fonts.load();
            emptyCache();
            RefineryView.Words w = words(text, face, size, false);
            Pane drawn = plate(), plain = plate();
            Kept.draw(new Kept.Pool(), () -> drawn.getChildren().setAll(SectorScreen.text(w)));
            Text t = new Text(text);
            t.setFont(SectorScreen.font(face, size));
            t.setFill(Color.web(INK));
            t.setX(X);
            t.setY(Y);
            plain.getChildren().setAll(t);
            WritableImage a = snapshotOf(drawn), b = snapshotOf(plain);
            int width = (int) a.getWidth(), height = (int) a.getHeight();
            if (width != (int) b.getWidth() || height != (int) b.getHeight()) return new Pixels(width, height, 0, -1);
            PixelReader ra = a.getPixelReader(), rb = b.getPixelReader();
            int inked = 0, differing = 0;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pa = ra.getArgb(x, y);
                    if (pa != PLATE_ARGB) inked++;
                    if (pa != rb.getArgb(x, y)) differing++;
                }
            }
            return new Pixels(width, height, inked, differing);
        });
    }

    /** A pane of one size, whatever holds it, and opaque. */
    private static Pane plate() {
        Pane p = new Pane();
        p.setMinSize(PLATE_WIDTH, PLATE_HEIGHT);
        p.setPrefSize(PLATE_WIDTH, PLATE_HEIGHT);
        p.setMaxSize(PLATE_WIDTH, PLATE_HEIGHT);
        p.setStyle("-fx-background-color: #ffffff;");
        return p;
    }

    private static WritableImage snapshotOf(Pane plate) {
        new Shelf().lay(plate);
        return plate.snapshot(null, null);
    }
}
