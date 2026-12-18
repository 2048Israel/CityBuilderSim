package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.Game;
import ham.citybuildersim.Notice;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
 * button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
 *
 * <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
 * (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
 * (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
 * every press runs on the FX thread and is followed by the layout's pulses.
 */
public final class FrameBench {

    /** The longest a page is left after a press before it is read (ms): its layout, and the map's first tiles; it is read sooner once still (Arrival, SSP1). */
    public static final int ARRIVE_MS = 600;

    private final Game g;
    UserInterface ui;
    private Stage stage;

    /** The game's window on this city, as it lands after a load. */
    public FrameBench(Game g) throws Exception {
        this.g = g;
        FollowBench.fx(() -> {
            ui = new UserInterface(g);
            stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setOpacity(0);
            ui.start(stage);
            stage.setFullScreen(false);
            stage.setMaximized(false);
            stage.setX(-5000);
            stage.setY(0);
            stage.setWidth(PagePictures.WIDTH);
            stage.setHeight(PagePictures.HEIGHT);
            PagePictures.call(ui, "anotherCity");
            PagePictures.call(ui, "openCity");
            return null;
        });
        settle();
    }

    /** Why JavaFX cannot start here, or null when it is up. */
    public static String startJavaFx() {
        return FollowBench.startJavaFx();
    }

    /* ----- the frame's dials, for the harness to assert against ----- */

    public static String ground() { return Frame.GROUND; }
    public static double panelWidth() { return Frame.PANEL_WIDTH; }
    public static double gutter() { return Frame.GUTTER; }
    public static double strip() { return Palette.HEADER; }
    public static double rail() { return Palette.RAIL; }
    public static String servicesHome() { return ServicesScreen.SERVICE_HOME; }
    public static List<String> governmentPages() { return List.of(GovernmentScreen.GOV_PAGES); }

    /* ----- readings ----- */

    /** The window, for a bench built on this one (MapBench). */
    UserInterface ui() { return ui; }

    <T> T read(Callable<T> c) throws Exception {
        return FollowBench.fx(c);
    }

    /** The screen on show (UserInterface.currentScreen). */
    public String screen() throws Exception { return read(() -> ui.currentScreen); }

    /** How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). */
    public String mode() throws Exception { return read(() -> ui.frame.modeName()); }

    /** How a page with this one's form opens: "panel" where it has a narrow form, else "wide": the frame's own rule (Frame.narrowPage), which since UX23 also takes Policy's areas into the panel (Frame.policyPanel). */
    public String opensAs() throws Exception { return read(() -> ui.frame.narrowPage() ? "panel" : "wide"); }

    /** The window's size, as the stage has it. */
    public double[] window() throws Exception { return read(() -> new double[] {stage.getScene().getWidth(), stage.getScene().getHeight()}); }

    /** A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. */
    static double[] box(Node n) {
        if (n == null || n.getScene() == null || !PagePictures.shown(n)) return null;
        Bounds b = n.localToScene(n.getLayoutBounds());
        return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()};
    }

    /** The stage's middle, the map's ground: its box. */
    public double[] groundBox() throws Exception { return read(() -> box(ui.frame.ground)); }

    /** The page's sheet: its box, or null while it is put away. */
    public double[] sheetBox() throws Exception { return read(() -> box(ui.frame.sheet)); }

    /** The path line: its box, or null while it is not shown. */
    public double[] pathBox() throws Exception { return read(() -> box(ui.frame.pathLine)); }

    /** The strip across the top: its box. */
    public double[] stripBox() throws Exception { return read(() -> box(ui.header)); }

    /** The rail: its box. */
    public double[] railBox() throws Exception { return read(() -> box(ui.tabRail)); }

    /** Whether the map under the wide sheet is dimmed. */
    public boolean dimmed() throws Exception { return read(() -> PagePictures.shown(ui.frame.dim)); }

    /** Whether the zoom stands in the gutter. */
    public boolean zoomShown() throws Exception { return read(() -> PagePictures.shown(ui.frame.zoom)); }

    /** The zoom's box: its column at the stage's bottom right. */
    public double[] zoomBox() throws Exception { return read(() -> box(ui.frame.zoom)); }

    private MapView map() { return ui.landScreen.mapView(); }

    /** Whether the land office's map is on the ground (and not in the office's hero). */
    public boolean grounded() throws Exception { return read(() -> map().grounded()); }

    /** Whether the land office's map has its own head on the ground (the old expanded map). */
    public boolean landTools() throws Exception { return read(() -> map().landTools()); }

    /** Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. */
    public double[] canvasOnGround() throws Exception {
        return read(() -> {
            Node c = canvas();
            for (Node at = c; at != null; at = at.getParent()) if (at == ui.frame.ground) return box(c);
            return null;
        });
    }

    /** Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. */
    public boolean canvasInHero() throws Exception {
        return read(() -> {
            Node c = canvas();
            Node small = map().smallNode();
            return c.getParent() == small && small.getScene() != null && PagePictures.shown(small);
        });
    }

    Node canvas() {
        // The one Canvas the MapView moves between its two boxes: the small box's, or the first canvas on the ground.
        Node small = map().smallNode();
        if (small instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) if (k instanceof javafx.scene.canvas.Canvas) return k;
        Node[] found = new Node[1];
        walk(ui.frame.ground, n -> { if (found[0] == null && n instanceof javafx.scene.canvas.Canvas) found[0] = n; });
        return found[0];
    }

    /** The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. */
    public double[] view() throws Exception { return read(() -> map().replayView()); }

    /** Whether the map's key is out. */
    public boolean legendShown() throws Exception { return read(() -> map().legendShown()); }

    /** Whether the bottom-right layers popover is out (LND1-B). */
    public boolean layersShown() throws Exception { return read(() -> ui.frame.layersOpen() && PagePictures.shown(ui.frame.layersBox)); }

    /** Opens or closes the bottom-right layers popover (LND1-B). */
    public void layers(boolean out) throws Exception { act(() -> ui.frame.layersShown(out)); }

    /** Frames the map has drawn (MapView.framesDrawn()). */
    public long mapFrames() throws Exception { return read(() -> map().framesDrawn()); }

    /** Whether W, A, S or D is held on the map (MapView.panHeld()). */
    public boolean mapPanHeld() throws Exception { return read(() -> map().panHeld()); }

    /** Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. */
    public boolean mapIdle(long ms) throws Exception {
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (!read(() -> map().pumping())) return true;
            Thread.sleep(50);
        }
        return !read(() -> map().pumping());
    }

    /** The words on the path line's crumbs, first to last. */
    public List<String> crumbs() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            for (Frame.Crumb c : ui.frame.path()) out.add(c.words());
            return out;
        });
    }

    /** The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). */
    public List<String> pathWords() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            for (Node n : ui.frame.pathLine.getChildren()) {
                if (!n.isVisible()) continue;
                if (n instanceof Label l) out.add(l.getText().isEmpty() ? "·" : l.getText());
                else if (n instanceof Parent p) {
                    for (Node k : p.getChildrenUnmodifiable()) if (k instanceof Label l && k.isVisible() && !"›".equals(l.getText())) out.add(l.getText());
                }
            }
            return out;
        });
    }

    /** Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. */
    public boolean escapeTakes() throws Exception { return read(() -> ui.frame.escapeTakes()); }

    /** Whether the clock runs. */
    public boolean clockRunning() throws Exception { return read(() -> ui.clockRunning); }

    /** The page's scroller (the one the frame files, Frame.scroller()): {px, run, window height, content height}; null with none. */
    public double[] scroll() throws Exception {
        return read(() -> scroll(ui.frame.scroller()));
    }

    private static double[] scroll(ScrollPane sp) {
        return sp == null || sp.getContent() == null ? null : new double[] {Frame.scrollPx(sp), Frame.run(sp),
                sp.getViewportBounds().getHeight(), sp.getContent().getLayoutBounds().getHeight()};
    }

    /** Independent word-position oracle for a real month, whose alerts may also change (KAN1). */
    public ham.citybuildersim.KeptScrollReading scrollReading() throws Exception {
        return read(() -> ham.citybuildersim.KeptScrollReading.take(ui.frame.scroller()));
    }

    public boolean holdsWords(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception {
        return read(() -> before.lost(ui.frame.scroller(), tolerance) == null);
    }

    /** The same independent law, with a surviving word required by a caused monthly fixture. */
    public record WordHold(String lost, String witness) { }

    public WordHold wordsHeld(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception {
        return read(() -> new WordHold(before.lost(ui.frame.scroller(), tolerance), before.witness(ui.frame.scroller())));
    }

    /** Native section 13 control: same-height descendant reorder on the actual Frame scroller, no model month. */
    public record ReorderHold(boolean fixed, boolean visible, boolean held, boolean ordered, boolean restored, String words) { }

    public ReorderHold descendantReorder() throws Exception {
        Scene on = FollowBench.fx(stage::getScene);
        ScrollPane pane = FollowBench.fx(() -> ui.frame.scroller());
        if (pane == null) throw new IllegalStateException("the native reorder control needs the open page's scroller");
        Node original = FollowBench.fx(pane::getContent);
        double value = FollowBench.fx(pane::getVvalue);
        int month = FollowBench.fx(g::getMonth);
        var f = FollowBench.fx(KeptAnchorBench.ReorderFixture::new);
        Runnable pre = () -> f.order.add("pre"), post = () -> f.order.add("post");
        boolean fixed = false, visible = false, held = false, ordered = false;
        String words = null;
        Throwable failure = null;
        try {
            nativePulses(on, () -> {
                if (ui.clockRunning || pane.getScene() != on) throw new IllegalStateException("the native reorder requires its paused, shown Frame");
                on.addPreLayoutPulseListener(pre); on.addPostLayoutPulseListener(post);
                pane.setContent(f.content);
            });
            nativePulses(on, () -> {
                double run = Frame.run(pane);
                double from = Math.min(360, (run - 96) / 2);
                if (!(from > 0 && from + 96 < run)) throw new IllegalStateException("the native reorder needs 96 px of unclamped travel: " + run);
                pane.setVvalue(from / run);
            });
            Object[] before = FollowBench.fx(() -> new Object[] {f.content.getHeight(), f.group.getHeight(), pane.getViewportBounds().getHeight(),
                    Frame.scrollPx(pane), f.y(pane), f.visible(), ham.citybuildersim.KeptScrollReading.take(pane)});
            nativePulses(on, () -> {
                Kept.Places hold = Kept.Places.of(pane, null);
                f.order.clear(); f.reorder();
                if (!hold.hold(on)) throw new IllegalStateException("the native reorder did not obtain its ordinary page hold");
            });
            ReorderHold measured = FollowBench.fx(() -> {
                var reading = (ham.citybuildersim.KeptScrollReading) before[6];
                double screen = (double) before[4] - (double) before[3];
                String witness = reading.witness(pane);
                return new ReorderHold((double) before[0] == 1112 && (double) before[1] == 128 && f.content.getHeight() == (double) before[0]
                        && f.group.getHeight() == 128 && pane.getViewportBounds().getHeight() == (double) before[2] && f.y(pane) - (double) before[4] == 96
                        && g.getMonth() == month, (boolean) before[5] && f.visible(), witness != null && witness.contains("'unique visible anchor'")
                        && reading.lost(pane, .5) == null && Math.abs(f.viewportY(pane) - screen) < .5, f.ordered(), false,
                        witness + "; scroll " + before[3] + " -> " + Frame.scrollPx(pane) + "; window " + before[2] + "; phases " + f.order);
            });
            fixed = measured.fixed(); visible = measured.visible(); held = measured.held(); ordered = measured.ordered(); words = measured.words();
        } catch (Exception | Error e) {
            failure = e;
            throw e;
        } finally {
            try {
                nativePulses(on, () -> {
                    Kept.Places.letGo();
                    on.removePreLayoutPulseListener(pre); on.removePostLayoutPulseListener(post);
                    pane.setContent(original); pane.setVvalue(value);
                });
            } catch (Exception | Error cleanup) {
                if (failure != null) failure.addSuppressed(cleanup);
                else throw cleanup;
            }
        }
        boolean restored = FollowBench.fx(() -> pane.getContent() == original && pane.getVvalue() == value && g.getMonth() == month);
        return new ReorderHold(fixed, visible, held, ordered, restored, words);
    }

    /** Two actual shown-Scene post-layout pulses, not the stageless benchmark or manual layout. */
    private void nativePulses(Scene on, Runnable change) throws Exception {
        var done = new java.util.concurrent.CompletableFuture<Void>();
        int[] seen = {0}; Runnable[] barrier = {null};
        barrier[0] = () -> {
            if (++seen[0] < 2) javafx.application.Platform.requestNextPulse();
            else if (seen[0] == 2) javafx.application.Platform.runLater(() -> done.complete(null));
        };
        try {
            FollowBench.fx(() -> {
                change.run(); // hold is registered first, so the completion barrier follows its actual post-layout work
                on.addPostLayoutPulseListener(barrier[0]); javafx.application.Platform.requestNextPulse(); return null;
            });
            done.get(30, java.util.concurrent.TimeUnit.SECONDS);
        } finally { FollowBench.fx(() -> { on.removePostLayoutPulseListener(barrier[0]); return null; }); }
    }

    private record Word(String text, double y, boolean shown) { }

    /** Visible candidates and the original text band: uniqueness is checked in the same band before and after. */
    public static final class WordBand {
        private final List<Word> visible, all;
        private final double top, window, height;

        private WordBand(List<Word> visible, List<Word> all, double top, double window, double height) {
            this.visible = visible; this.all = all; this.top = top; this.window = window; this.height = height;
        }
    }

    /** Visible word candidates for the foot proof, in top-to-bottom order; null with no words in view. */
    public WordBand wordsAtTop() throws Exception {
        return read(() -> wordsAtTop(ui.frame.scroller()));
    }

    static WordBand wordsAtTop(ScrollPane sp) {
        if (sp == null || sp.getContent() == null) return null;
        Node content = sp.getContent();
        double top = Frame.scrollPx(sp), window = sp.getViewportBounds().getHeight();
        List<Word> all = wordTops(content, sp);
        List<Word> visible = all.stream().filter(Word::shown)
                .sorted(java.util.Comparator.comparingDouble(Word::y)).toList();
        return visible.isEmpty() ? null : new WordBand(visible, all, top, window, content.getLayoutBounds().getHeight());
    }

    /** Growth below the saved visible words, using the same oracle as the foot assertion. */
    public double under(WordBand before) throws Exception {
        return read(() -> under(ui.frame.scroller(), before));
    }

    static double under(ScrollPane sp, WordBand before) {
        if (before == null || sp == null || sp.getContent() == null) return Double.NaN;
        Node content = sp.getContent();
        double height = content.getLayoutBounds().getHeight();
        double reach = Math.abs(height - before.height) + before.window + sp.getViewportBounds().getHeight();
        List<Word> after = wordTops(content);
        Map<String, Integer> candidates = new java.util.HashMap<>();
        Map<String, List<Word>> oldWords = new java.util.HashMap<>(), newWords = new java.util.HashMap<>();
        for (Word mark : before.visible) candidates.merge(mark.text, 1, Integer::sum);
        for (Word word : before.all) oldWords.computeIfAbsent(word.text, k -> new ArrayList<>()).add(word);
        for (Word word : after) newWords.computeIfAbsent(word.text, k -> new ArrayList<>()).add(word);
        for (Word mark : before.visible) {
            if (candidates.get(mark.text) != 1) continue;
            double low = Math.min(before.top - reach, mark.y - reach);
            double high = Math.max(before.top + before.window + reach, mark.y + reach);
            if (oldWords.get(mark.text).stream().filter(w -> w.y >= low && w.y <= high).count() != 1) continue;
            List<Word> matches = newWords.getOrDefault(mark.text, List.of()).stream().filter(w -> w.y >= low && w.y <= high).toList();
            if (matches.size() != 1) continue;
            return (height - matches.get(0).y) - (before.height - mark.y);
        }
        return Double.NaN;
    }

    /** Model-free controls for the foot oracle: real laid-out words and viewport, with their offset deliberately fixed. */
    public record FootOracle(String change, double[] before, double[] after, double below, double pixelBefore,
                             double pixelAfter, boolean caused) { }

    public static List<FootOracle> footOracleFixtures(double growth, double shorter) throws Exception {
        return FollowBench.fx(() -> {
            List<FootOracle> readings = new ArrayList<>();
            for (int change = 0; change < 3; change++) {
                var first = new Label("Foot oracle first visible word");
                var next = new Label("Foot oracle next unique visible word");
                var repeat = new Label(first.getText());
                var body = new javafx.scene.layout.Pane(first, next);
                body.setMinHeight(6000); body.setPrefHeight(6000); body.setMaxHeight(6000);
                var pane = new ScrollPane(body);
                pane.setFitToWidth(true);
                pane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
                pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                var root = new javafx.scene.layout.StackPane(pane);
                new Scene(root, 480, 400);
                root.resize(480, 400); root.applyCss(); root.layout();
                pane.setVvalue(pane.getVmax()); root.layout();
                double top = Frame.scrollPx(pane);
                first.setManaged(false); next.setManaged(false); repeat.setManaged(false);
                first.resizeRelocate(20, top + 20, 320, 24);
                next.resizeRelocate(20, top + 70, 320, 24);
                repeat.resizeRelocate(20, change == 0 ? 100 : top + 45, 320, 24);
                if (change == 0) body.getChildren().add(repeat);
                root.applyCss(); root.layout();
                WordBand words = wordsAtTop(pane);
                double[] before = scroll(pane);
                Node viewport = pane.lookup(".viewport");
                double pixelBefore = viewport.sceneToLocal(next.localToScene(0, 0)).getY();
                long copiesBefore = wordTops(body).stream().filter(w -> first.getText().equals(w.text)).count();
                if (change == 1) body.getChildren().add(repeat);
                body.setMinHeight(6000 + growth); body.setPrefHeight(6000 + growth); body.setMaxHeight(6000 + growth);
                root.resize(480, change == 2 ? 400 - shorter : 400);
                root.applyCss(); root.layout();
                // This is a control of the oracle: deliberately keep the original offset while only its inputs change.
                pane.setVvalue(before[0] / Frame.run(pane)); root.layout();
                double[] after = scroll(pane);
                double pixelAfter = viewport.sceneToLocal(next.localToScene(0, 0)).getY();
                long copiesAfter = wordTops(body).stream().filter(w -> first.getText().equals(w.text)).count();
                boolean caused = before[0] == before[1] && before[1] > 0 && Math.abs(after[3] - before[3] - growth) < .5
                        && Math.abs(after[2] - before[2] + (change == 2 ? shorter : 0)) < .5
                        && copiesBefore == (change == 0 ? 2 : 1) && copiesAfter == (change == 2 ? 1 : 2)
                        && (change != 0 || top - repeat.getLayoutY() > 2 * before[2] + growth);
                readings.add(new FootOracle(change == 0 ? "a duplicate far outside the saved window" : change == 1
                        ? "the first word gains a local duplicate while the next stays unique" : "only growth below and a shorter viewport",
                        before, after, under(pane, words), pixelBefore, pixelAfter, caused));
            }
            return readings;
        });
    }

    /** Matching words retain their original tops, including words outside the owner's viewport. */
    private static List<Word> wordTops(Node content) {
        return wordTops(content, null);
    }

    private static List<Word> wordTops(Node content, ScrollPane initial) {
        List<Word> out = new ArrayList<>();
        Node viewport = initial == null ? null : initial.lookup(".viewport");
        javafx.geometry.Bounds view = viewport == null ? null : viewport.localToScene(viewport.getLayoutBounds());
        java.util.ArrayDeque<Node> todo = new java.util.ArrayDeque<>(List.of(content));
        while (!todo.isEmpty()) {
            Node n = todo.pop();
            if (!n.isVisible() || n instanceof ScrollPane && n != content) continue;
            String said = n instanceof javafx.scene.control.Labeled l ? l.getText()
                    : n instanceof javafx.scene.text.Text t && graphicText(t) ? t.getText() : null;
            if (said != null && !said.isBlank()) {
                var bounds = n.localToScene(n.getLayoutBounds());
                double left = bounds.getMinX(), right = bounds.getMaxX(), top = bounds.getMinY(), bottom = bounds.getMaxY();
                for (Node ancestor = n; ancestor != null; ancestor = ancestor.getParent()) {
                    if (ancestor.getClip() != null) {
                        var clip = ancestor.localToScene(ancestor.getClip().getBoundsInParent());
                        left = Math.max(left, clip.getMinX()); right = Math.min(right, clip.getMaxX());
                        top = Math.max(top, clip.getMinY()); bottom = Math.min(bottom, clip.getMaxY());
                    }
                    if (ancestor == content) break;
                }
                if (right > left && bottom > top) {
                    double y = content.sceneToLocal(bounds).getMinY() - content.getLayoutBounds().getMinY();
                    boolean shown = false;
                    if (view != null) {
                        left = Math.max(left, view.getMinX()); right = Math.min(right, view.getMaxX());
                        top = Math.max(top, view.getMinY()); bottom = Math.min(bottom, view.getMaxY());
                        for (Node ancestor = content.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
                            if (!ancestor.isVisible()) { right = left; break; }
                            if (ancestor.getClip() != null) {
                                var clip = ancestor.localToScene(ancestor.getClip().getBoundsInParent());
                                left = Math.max(left, clip.getMinX()); right = Math.min(right, clip.getMaxX());
                                top = Math.max(top, clip.getMinY()); bottom = Math.min(bottom, clip.getMaxY());
                            }
                        }
                        shown = right > left && bottom > top;
                    }
                    out.add(new Word(said, y, shown));
                }
            }
            if (n instanceof javafx.scene.Parent p) todo.addAll(p.getChildrenUnmodifiable());
        }
        return out;
    }

    private static boolean graphicText(javafx.scene.text.Text text) {
        Node below = text;
        Node owner = text.getParent();
        while (owner != null && !(owner instanceof javafx.scene.control.Labeled)) {
            below = owner;
            owner = owner.getParent();
        }
        return owner == null || ((javafx.scene.control.Labeled) owner).getGraphic() == below;
    }

    /** The page's scroller put at this many pixels from its top. */
    public void scrollTo(double px) throws Exception {
        FollowBench.fx(() -> {
            ScrollPane sp = ui.frame.scroller();
            double run = sp == null ? 0 : Frame.run(sp);
            if (run > 0) sp.setVvalue(sp.getVmin() + Math.min(1, px / run) * (sp.getVmax() - sp.getVmin()));
            return null;
        });
        settle();
    }

    /** The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. */
    public List<String[]> figures() throws Exception {
        return read(() -> {
            List<String[]> out = new ArrayList<>();
            walk(ui.header, n -> {
                if (n instanceof HeadlineTile || isMoneyBlock(n)) {
                    javafx.scene.control.Tooltip t = Kept.tipOf(n);
                    List<String> words = new ArrayList<>();
                    walk(n, k -> { if (k instanceof Label l && k.isVisible() && !l.getText().isEmpty()) words.add(l.getText()); });
                    out.add(new String[] {String.join(" | ", words), String.valueOf(n.getOnMouseClicked() != null), t == null ? null : t.getText(),
                            String.valueOf(box(n) == null ? -1 : box(n)[3])});
                }
            });
            return out;
        });
    }

    /** The strip's six feet, in the order figures() lists them: the colour of the 2 px foot an open alert gives the figure, "" for none (UX23). */
    public List<String> feet() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.header, n -> {
                if (n instanceof HeadlineTile || isMoneyBlock(n)) out.add(String.valueOf(n.getProperties().getOrDefault(HeadlineTile.FOOT, "")));
            });
            return out;
        });
    }

    /** The money block: a box in the strip with TREASURY on it and a click of its own. */
    private static boolean isMoneyBlock(Node n) {
        if (!(n instanceof javafx.scene.layout.HBox) || n.getOnMouseClicked() == null) return false;
        boolean[] has = {false};
        walk(n, k -> { if (k instanceof Label l && "TREASURY".equals(l.getText())) has[0] = true; });
        return has[0];
    }

    /** The visible Treasury figure in the strip, read as drawn without refreshing the header. */
    public String treasury() throws Exception {
        return read(() -> {
            String[] cash = {null};
            walk(ui.header, n -> {
                if (n instanceof Label l && "TREASURY".equals(l.getText()) && box(l) != null) {
                    // moneyBlock(): the label row and then the cash row, whose first child is the figure.
                    Parent words = l.getParent().getParent();
                    if (words.getChildrenUnmodifiable().size() > 1 && words.getChildrenUnmodifiable().get(1) instanceof Parent row
                            && !row.getChildrenUnmodifiable().isEmpty() && row.getChildrenUnmodifiable().getFirst() instanceof Label figure
                            && box(figure) != null) cash[0] = figure.getText();
                }
            });
            return cash[0];
        });
    }

    /** The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. */
    public List<double[]> stripParts() throws Exception {
        return read(() -> {
            List<double[]> out = new ArrayList<>();
            for (Node n : ui.header.getChildren()) {
                double[] b = box(n);
                if (b == null) continue;
                out.add(new double[] {b[0], b[1], b[2], b[3], n.minWidth(-1), n.prefWidth(-1)});
            }
            return out;
        });
    }

    /**
     * The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the
     * window, the root, the strip, the stage's column, the stage (the frame's parent) and each of the stage's layers. What a
     * harness prints when the stage moves.
     */
    public String layers() throws Exception {
        return read(() -> {
            StringBuilder s = new StringBuilder(String.format("scene %.1f", stage.getScene().getHeight()));
            javafx.scene.layout.BorderPane root = ui.replayRoot();
            layer(s, "window", ui.windowStack);
            layer(s, "root", root);
            layer(s, "strip", ui.header);
            layer(s, "column", root == null ? null : root.getCenter());
            Node stagePane = ui.frame.ground.getParent();
            layer(s, "stage", stagePane);
            if (stagePane instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) if (k.isManaged()) layer(s, k.getClass().getSimpleName(), k);
            return s.toString();
        });
    }

    private static void layer(StringBuilder s, String name, Node n) {
        if (n instanceof javafx.scene.layout.Region r) {
            s.append(String.format("; %s %.1f (%.1f/%.1f/%s)", name, r.getHeight(), r.minHeight(-1), r.prefHeight(-1),
                    r.maxHeight(-1) > 1e6 ? "max" : String.format("%.1f", r.maxHeight(-1))));
        } else if (n != null) {
            s.append(String.format("; %s %.1f", name, n.getLayoutBounds().getHeight()));
        }
    }

    /** The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. */
    public String stripInsides() throws Exception {
        return read(() -> {
            StringBuilder s = new StringBuilder();
            for (Node n : ui.header.getChildren()) {
                s.append(String.format("%n    %s %.0f/%.0f:", name(n), n.minWidth(-1), n.prefWidth(-1)));
                if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
                    if (!k.isManaged() || !k.isVisible()) continue;
                    s.append(String.format(" [%s %.0f/%.0f", name(k), k.minWidth(-1), k.prefWidth(-1)));
                    if (k instanceof Parent q) for (Node g : q.getChildrenUnmodifiable()) {
                        if (g.isManaged() && g.isVisible()) s.append(String.format(" %s %.0f/%.0f", name(g), g.minWidth(-1), g.prefWidth(-1)));
                    }
                    s.append("]");
                }
            }
            return s.toString();
        });
    }

    private static String name(Node n) {
        if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) return "'" + l.getText().replace("\n", " ") + "'";
        return n.getClass().getSimpleName();
    }

    /** The strip's Menu: its box in the window, or null. */
    public double[] menuBox() throws Exception {
        return read(() -> {
            double[][] found = {null};
            walk(ui.header, n -> { if (found[0] == null && n instanceof Label l && "Menu".equals(l.getText())) found[0] = box(n); });
            return found[0];
        });
    }

    /** The window made this size, as the player's resizing does. */
    public void size(double width, double height) throws Exception {
        act(() -> {
            stage.setWidth(width);
            stage.setHeight(height);
        });
    }

    /** A fitting native page: real routed End, then only the window becomes shorter, under the existing hold. */
    public Object[] fittingBoundary(double shorten) throws Exception {
        ScrollPane pane = read(() -> ui.frame.scroller());
        if (pane == null) throw new IllegalStateException("fitting boundary: no native frame scroller");
        Node original = read(pane::getContent), oldFocus = read(() -> stage.getScene().getFocusOwner());
        double oldValue = read(pane::getVvalue), height = read(() -> pane.getViewportBounds().getHeight() - shorten / 2);
        double[] win = window();
        if (!read(() -> height > 2 * shorten && win[1] - shorten >= stage.getMinHeight()))
            throw new IllegalStateException("fitting boundary: insufficient native window room");
        Node[] fixture = read(() -> {
            var target = new javafx.scene.control.Button("Fitting boundary key target");
            var word = new Label("Fitting boundary unique visible witness");
            var body = new javafx.scene.layout.VBox(target, word);
            body.setSpacing(shorten);
            body.setMinHeight(height); body.setPrefHeight(height); body.setMaxHeight(height);
            return new Node[] {body, target, word};
        });
        var body = (javafx.scene.layout.VBox) fixture[0];
        var target = (javafx.scene.control.Button) fixture[1];
        Label word = (Label) fixture[2];
        int[] routed = new int[2];
        javafx.event.EventHandler<KeyEvent> heard = e -> {
            if (e.getTarget() == target && e.getCode() == KeyCode.END) routed[0]++;
            if (e.getTarget() == target && e.getCode() == KeyCode.HOME) routed[1]++;
        };
        boolean[] held = new boolean[1];
        int beforeMonth = read(g::getMonth);
        try {
            act(() -> {
                pane.setContent(body);
                pane.addEventFilter(KeyEvent.KEY_PRESSED, heard);
                stage.requestFocus();
                target.requestFocus();
            });
            key(KeyCode.HOME);
            double[] homeFit = read(() -> fittingShot(pane, body, word, target));
            key(KeyCode.END);
            double[] endFit = read(() -> fittingShot(pane, body, word, target));
            act(() -> held[0] = Kept.Places.across(pane, () -> stage.setHeight(win[1] - shorten)));
            double[] crossed = read(() -> fittingShot(pane, body, word, target));
            key(KeyCode.HOME);
            double[] homeLong = read(() -> fittingShot(pane, body, word, target));
            return new Object[] {new double[][] {homeFit, endFit, crossed, homeLong}, routed.clone(), held[0],
                    read(() -> stage.getWidth() == win[0]), beforeMonth == read(g::getMonth)};
        } finally {
            act(() -> {
                pane.removeEventFilter(KeyEvent.KEY_PRESSED, heard);
                Kept.Places.letGo();
                pane.setContent(original);
                stage.setWidth(win[0]); stage.setHeight(win[1]);
            });
            // Restoration only: the fixture above obtains its values exclusively through Home/End.
            act(() -> { pane.setVvalue(oldValue); if (oldFocus != null) oldFocus.requestFocus(); });
        }
    }

    /** Read the real viewport/content/word transforms, independently of vvalue-to-pixel and Places helpers. */
    private static double[] fittingShot(ScrollPane pane, Node content, Label word, Node target) {
        Node viewport = pane.lookup(".viewport");
        if (viewport == null) throw new IllegalStateException("fitting boundary: no skin viewport");
        Bounds page = viewport.sceneToLocal(content.localToScene(content.getLayoutBounds()));
        Bounds mark = viewport.sceneToLocal(word.localToScene(word.getLayoutBounds()));
        int[] unique = new int[1];
        walk(content, n -> { if (n instanceof Labeled l && word.getText().equals(l.getText())) unique[0]++; });
        return new double[] {content.getLayoutBounds().getHeight(), viewport.getLayoutBounds().getHeight(),
                pane.getVvalue(), -page.getMinY(), mark.getMinY(), mark.getMaxY(), unique[0],
                pane.getVmin(), pane.getVmax(), pane.getScene().getFocusOwner() == target ? 1 : 0,
                pane.getContent() == content ? 1 : 0, target.isFocused() ? 1 : 0};
    }

    /** What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). */
    public List<String> stripRight() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            List<Node> kids = ui.header.getChildren();
            Node right = kids.get(kids.size() - 1);
            if (right instanceof Parent p) {
                for (Node k : p.getChildrenUnmodifiable()) {
                    if (k == ui.constructionTab) out.add("building");
                    else if (k instanceof Label l && "Menu".equals(l.getText())) out.add("menu");
                    else if (k instanceof Label l) out.add("rating " + l.getText());
                    else out.add(k.getClass().getSimpleName());
                }
            }
            return out;
        });
    }

    /** The rail's parts: each button's word, and any other node by its class. */
    public List<String> railParts() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            for (Node n : ui.tabRail.getChildren()) {
                String word = null;
                if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) if (k instanceof Label l && !l.getText().isEmpty()) word = l.getText();
                out.add(word != null ? word : n.getClass().getSimpleName());
            }
            return out;
        });
    }

    /** Whether the window has anything at its right edge beside the stage (the construction tab until UX2). */
    public boolean rightEdge() throws Exception {
        return read(() -> ui.replayRoot() != null && ui.replayRoot().getRight() != null);
    }

    /** The rail's keys, top to foot. */
    public List<String> railKeys() throws Exception { return read(() -> ui.railKeys()); }

    /** The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). */
    public String tabOf(String screen) throws Exception { return read(() -> ui.replayTabOf(screen)); }

    /* ----- presses ----- */

    void act(Runnable r) throws Exception {
        FollowBench.fx(() -> { r.run(); return null; });
        arrive();
        settle();
    }

    /** The wait for a page after a press: until it is still, at most ARRIVE_MS (Arrival, SSP1; it was a fixed ARRIVE_MS). */
    public void arrive() throws Exception { Arrival.await(ui, stage, ARRIVE_MS); }

    /**
     * One of Arrival's waits in its check: the ms it took (said, not judged: a clock's figure is Timing's), the word the page showed as
     * it ended, and two ticks of one counter, the work's last reply's as it put that word (0 if it had not) and the wait's as it ended.
     * The order, not the clock, says whether the wait outlasted the work (REV-SSP1's re-checks: the early arrival came before the reply).
     */
    public record Wait(long ms, String word, long replied, long arrived) { }

    /** Arrival's check (REV-SSP1 2 and its re-checks): a held job's wait, a chained job's, a planet's picture's, and the failure of a wait whose work never came back (null if none). */
    public record WorkHeld(Wait held, Wait chained, Wait pictured, String failed) { }

    /** A planet's picture made for workHeld() without the Earth: `make` run as its making, `told` as those who asked are told after it, and `done` on its maker once it is done (FrameCheck's, through GlobePicture's making). */
    public interface Picture {
        void make(Runnable make, Runnable told, Runnable done);
    }

    /**
     * A job handed to a worker of the interface waits for holdMs, its thread WAITING as EarthData's read waits, then puts its word on a
     * label of the page; Arrival's wait, mostMs at most once the work is back, is read (Wait). Then a job held for holdMs whose reply,
     * queued behind the FX thread busy for BUSY_FX_MS with the wait's look between them, hands in a second job, held holdMs / 2, whose
     * own reply puts the word: the wait must end after that reply. Then the same of a planet's picture (`picture`), its maker paused
     * 2 x BUSY_FX_MS once done, past the busy FX thread, so a look runs before the maker goes on. Then a job held past a limit of
     * limitMs, which must fail the wait, not hang it. The label goes after.
     */
    public WorkHeld workHeld(long holdMs, int mostMs, int limitMs, Picture picture) throws Exception {
        MapView.Worker w = MapView.Worker.named("arrival-check", Thread.NORM_PRIORITY, false);
        Label word = new Label("before");
        javafx.scene.layout.Pane root = FollowBench.fx(() -> stage.getScene().getRoot() instanceof javafx.scene.layout.Pane p ? p : null);
        if (root != null) FollowBench.fx(() -> root.getChildren().add(word));
        java.util.concurrent.CountDownLatch go = new java.util.concurrent.CountDownLatch(1), never = new java.util.concurrent.CountDownLatch(1),
                goChained = new java.util.concurrent.CountDownLatch(1);
        AtomicLong tick = new AtomicLong();
        AtomicLong[] replied = { new AtomicLong(), new AtomicLong(), new AtomicLong() };
        try {
            w.execute(() -> {
                try {
                    go.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                javafx.application.Platform.runLater(put(word, tick, replied[0]));
            });
            Thread opener = new Thread(() -> {
                try {
                    Thread.sleep(holdMs);
                } catch (InterruptedException ignored) { }
                go.countDown();
            }, "arrival-check-opener");
            opener.setDaemon(true);
            opener.start();
            Wait held = waitFor(word, tick, replied[0], mostMs, limitMs);
            opener.join();
            FollowBench.fx(() -> { word.setText("before"); return null; });
            w.execute(() -> {
                try {
                    goChained.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                busyFx();
                javafx.application.Platform.runLater(() -> chainedReply(w, holdMs, put(word, tick, replied[1])));
            });
            Thread chainOpener = new Thread(() -> {
                pause(holdMs);
                goChained.countDown();
            }, "arrival-check-opener");
            chainOpener.setDaemon(true);
            chainOpener.start();
            Wait chained = waitFor(word, tick, replied[1], mostMs, limitMs);
            chainOpener.join();
            FollowBench.fx(() -> { word.setText("before"); return null; });
            java.util.concurrent.CountDownLatch pictureDone = new java.util.concurrent.CountDownLatch(1);
            picture.make(() -> {
                pause(holdMs);
                busyFx();
            }, () -> javafx.application.Platform.runLater(() -> chainedReply(w, holdMs, put(word, tick, replied[2]))), () -> {
                pause(2L * BUSY_FX_MS);   // the maker paused once done: the look queued behind the busy FX thread runs meanwhile
                pictureDone.countDown();
            });
            Wait pictured = waitFor(word, tick, replied[2], mostMs, limitMs);
            pictureDone.await(limitMs, java.util.concurrent.TimeUnit.MILLISECONDS);
            w.execute(() -> {
                try {
                    never.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            String failed = null;
            try {
                Arrival.await(ui, stage, mostMs, limitMs);
            } catch (IllegalStateException e) {
                failed = e.getMessage();
            }
            return new WorkHeld(held, chained, pictured, failed);
        } finally {
            go.countDown();
            goChained.countDown();
            never.countDown();
            w.shutdown();
            w.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS);
            if (root != null) FollowBench.fx(() -> root.getChildren().remove(word));
        }
    }

    /** How long workHeld() keeps the FX thread busy before the first job's reply (ms): longer than a look, so one queues behind it. */
    static final int BUSY_FX_MS = 300;

    /** workHeld()'s work ending: the FX thread made busy for BUSY_FX_MS, and half that waited, so the wait's next look queues behind it and ahead of the reply. */
    private static void busyFx() {
        javafx.application.Platform.runLater(() -> pause(BUSY_FX_MS));
        pause(BUSY_FX_MS / 2);
    }

    /** workHeld()'s reply, on the FX thread: it hands the worker a second job, held holdMs / 2, whose own reply is `put`. */
    private static void chainedReply(MapView.Worker w, long holdMs, Runnable put) {
        w.execute(() -> {
            pause(holdMs / 2);
            javafx.application.Platform.runLater(put);
        });
    }

    /** workHeld()'s last reply, on the FX thread: the word put on the page, and the tick it was put at. */
    private static Runnable put(Label word, AtomicLong tick, AtomicLong replied) {
        return () -> {
            word.setText("after");
            replied.set(tick.incrementAndGet());
        };
    }

    /** Arrival's wait as workHeld() reads it: its ms, the tick of its end taken as it returns, then the page's word. */
    private Wait waitFor(Label word, AtomicLong tick, AtomicLong replied, int mostMs, int limitMs) throws Exception {
        long ms = Arrival.await(ui, stage, mostMs, limitMs);
        long arrived = tick.incrementAndGet();
        return new Wait(ms, FollowBench.fx(word::getText), replied.get(), arrived);
    }

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** A rail button pressed, as the player's click does (its page again closes it). */
    public void rail(String key) throws Exception { act(() -> ui.railPress(key)); }

    /** A key pressed on the window, through the scene's filter as the keyboard's are; released after. */
    public void key(KeyCode code) throws Exception {
        act(() -> {
            keyEvent(KeyEvent.KEY_PRESSED, code);
            keyEvent(KeyEvent.KEY_RELEASED, code);
        });
    }

    /** A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. */
    public void keyDown(KeyCode code) throws Exception { act(() -> keyEvent(KeyEvent.KEY_PRESSED, code)); }

    /** A held key let go, through the scene's filter. */
    public void keyUp(KeyCode code) throws Exception { act(() -> keyEvent(KeyEvent.KEY_RELEASED, code)); }

    private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code) {
        Scene sc = stage.getScene();
        Node target = sc.getFocusOwner() != null ? sc.getFocusOwner() : sc.getRoot();
        Event.fireEvent(target, new KeyEvent(type, "", "", code, false, false, false, false));
    }

    /** A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). */
    public void crumb(String words) throws Exception { act(() -> crumbClick(words)); }

    /** A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation
     *  before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. */
    public void crumbThenOpen(String words, String what, String area, String page) throws Exception {
        act(() -> {
            crumbClick(words);
            go(what, area, page);
        });
    }

    private void crumbClick(String words) {
        for (Node n : ui.frame.pathLine.getChildren()) {
            if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
                if (k instanceof Label l && words.equals(l.getText())) { click(l); return; }
            }
        }
        throw new IllegalArgumentException("no crumb " + words);
    }

    /** Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). */
    public void anotherCity() throws Exception { act(() -> ui.replayAnotherCity()); }

    /** The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. */
    public void pathButton(String words) throws Exception {
        act(() -> {
            for (Node n : ui.frame.pathLine.getChildren()) {
                if (n instanceof Label l && n.isVisible() && (words == null ? l.getText().isEmpty() : words.equals(l.getText()))) {
                    click(l);
                    return;
                }
            }
            throw new IllegalArgumentException("no path button " + words);
        });
    }

    /** The path line's close (its last button) clicked. */
    public void close() throws Exception {
        act(() -> {
            List<Node> kids = ui.frame.pathLine.getChildren();
            click(kids.get(kids.size() - 1));
        });
    }

    /** One of the zoom's three: 0 in, 1 out, 2 the legend's door. */
    public void zoomButton(int which) throws Exception { act(() -> click(ui.frame.zoom.getChildren().get(which))); }

    /** The strip's Menu clicked. */
    public void menu() throws Exception {
        act(() -> walk(ui.header, n -> {
            if (n instanceof Label l && "Menu".equals(l.getText()) && n.getOnMouseClicked() != null) click(n);
        }));
    }

    /** The strip's building chip clicked: the construction panel opens or folds. */
    public void building() throws Exception { act(() -> click(ui.constructionTab)); }

    /** Whether the construction panel is open. */
    public boolean constructionOpen() throws Exception { return read(() -> PagePictures.shown(ui.constructionPanel)); }

    /** A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. */
    public void open(String what, String area, String page) throws Exception {
        act(() -> go(what, area, page));
    }

    /** A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. */
    private void go(String what, String area, String page) {
        ui.frame.file();     // the press on the chip, before its hand runs (the scene's filter)
        switch (what) {
            case "finances" -> ui.financesScreen.open(area, page, null);
            case "services" -> ui.servicesScreen.open(area, page);
            case "government" -> ui.governmentScreen.open(page, null);
            case "people" -> { if ("Household money".equals(page)) ui.peopleScreen.showHouseholdMenu(); else ui.peopleScreen.showPopulationInfoMenu(); }
            case "land-map" -> ui.openMapOn(null);
            case "main-menu" -> ui.showMainMenu();
            case "ground" -> ui.frame.showGround();
            default -> throw new IllegalArgumentException(what);
        }
    }

    /** The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. */
    public void narrow(String screen, boolean on) throws Exception {
        FollowBench.fx(() -> {
            if (on) ui.frame.narrow.add(screen); else ui.frame.narrow.remove(screen);
            return null;
        });
    }

    /** The page on show drawn again, as the clock does after a month. */
    public void redraw() throws Exception { act(() -> ui.redraw()); }

    /** A month played and the page drawn again, as the clock does. */
    public void month() throws Exception { act(() -> { g.toggleNextMonth(); ui.redraw(); }); }

    /** The page column's padding before the first monthGrowing(), or null before it. */
    private javafx.geometry.Insets padded;

    /**
     * A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn
     * (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameCheck 13, F3). The
     * growth is the page column's foot padding, set before the redraw as the month's own changes are, so the draw's layout
     * is the first to see it.
     */
    public void monthGrowing(double px) throws Exception {
        act(() -> {
            if (padded == null) padded = ui.rootMenu.getPadding();
            ui.rootMenu.setPadding(new javafx.geometry.Insets(padded.getTop(), padded.getRight(), padded.getBottom() + Math.max(0, px), padded.getLeft()));
            g.toggleNextMonth();
            ui.redraw();
        });
    }

    /**
     * A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it
     * back): a page whose window a month makes shorter, as a head above a scroller that gains a line does (FrameCheck 13, F3).
     */
    public void monthWithHead(double px) throws Exception {
        act(() -> {
            head(px);
            g.toggleNextMonth();
            ui.redraw();
        });
    }

    /**
     * A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back)
     * only once the first frame after the draw has been laid out: a page whose sizes change after that frame, as one that
     * gives its corner up to a toast does (ToastRoom, 49 px on the vehicles build page on the gate box; FrameCheck 13, F3).
     */
    public void monthWithLateHead(double px) throws Exception {
        late(true, () -> {
            head(px);
        });
    }

    /** A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. */
    public void monthGrowingLate(double px) throws Exception {
        late(true, () -> {
            if (padded == null) padded = ui.rootMenu.getPadding();
            ui.rootMenu.setPadding(new javafx.geometry.Insets(padded.getTop(), padded.getRight(), padded.getBottom() + Math.max(0, px), padded.getLeft()));
        });
    }

    /**
     * How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the
     * first's alone), the flag with no press heard, or a press let go at once.
     */
    public enum Press { PRIMARY, SECONDARY, FLAG, CLICK }

    /**
     * The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's
     * thumb pressed where it stands, then the path line made this many pixels taller, the pointer never moved: the layout
     * lands late under a held thumb (FrameCheck 13, REV-UX2 on 779bc1f6a). The scroller's value at the press and once the
     * layout is in, its window's height then, 1 if the press reached the thumb, and its content's height at the press and
     * after; the thumb let go after. The toasts are cleared for it, and no month brings another: one coming or going
     * changes the page's foot (ToastRoom), and the skin's own step, which follows the content's height, is not the hold's.
     */
    public double[] redrawPressedLate(double px, Press how) throws Exception {
        double[] at = {Double.NaN, Double.NaN, Double.NaN, 0, Double.NaN, Double.NaN};
        FollowBench.fx(() -> { ui.toastStack.getChildren().clear(); return null; });
        settle();
        late(false, () -> {
            ScrollPane sp = ui.frame.scroller();
            at[3] = take(sp, how) ? 1 : 0;
            at[0] = sp.getVvalue();
            at[4] = sp.getContent().getLayoutBounds().getHeight();
            head(px);
        });
        FollowBench.fx(() -> {
            ScrollPane sp = ui.frame.scroller();
            at[1] = sp.getVvalue();
            at[5] = sp.getContent().getLayoutBounds().getHeight();
            at[2] = sp.getViewportBounds().getHeight();
            press(thumb(sp), how, false);
            return null;
        });
        settle();
        return at;
    }

    /**
     * A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's
     * residue). No month and no redraw, so nothing but the page's foot changes (ToastRoom). The place, the run and the
     * window's height (scroll()) before, with the toast up, and with it gone; null where the city has no notice to raise.
     */
    public double[][] toastComesAndGoes(double down) throws Exception {
        if (g.getInbox().all().isEmpty()) return null;
        FollowBench.fx(() -> { ui.toastStack.getChildren().clear(); return null; });
        settle();
        scrollTo(down);
        double[][] at = new double[3][];
        at[0] = scroll();
        Label toast = raise();
        at[1] = scroll();
        FollowBench.fx(() -> {
            javafx.animation.Animation life = (javafx.animation.Animation) toast.getProperties().get(UserInterface.TOAST_LIFE);
            life.jumpTo(life.getTotalDuration());
            return null;
        });
        for (int i = 0; i < 50 && FollowBench.fx(() -> ui.toastStack.getChildren().contains(toast)); i++) Thread.sleep(40);
        settle();
        at[2] = scroll();
        return at;
    }

    /**
     * A toast's timer as Arrival reads it (SCT1): the animations playing with one toast raised, in its hold; those Arrival counts as
     * moving the page then; once the toast is off the stack (pushed off by a newer one, or cleared); and once its timer is put within
     * mostMs of its fade. Null where the city has no notice to raise. The timer is run to its end after.
     */
    public long[] toastMoving(int mostMs) throws Exception {
        if (g.getInbox().all().isEmpty()) return null;
        Label toast = raise();
        return FollowBench.fx(() -> {
            javafx.animation.Animation life = (javafx.animation.Animation) toast.getProperties().get(UserInterface.TOAST_LIFE);
            long playing = Arrival.playing(), held = Arrival.moving(mostMs);
            ui.toastStack.getChildren().remove(toast);
            long off = Arrival.moving(mostMs);
            life.jumpTo(javafx.util.Duration.millis(UserInterface.TOAST_SECONDS * 1000 - mostMs / 2.0));
            long near = Arrival.moving(mostMs);
            life.jumpTo(life.getTotalDuration());
            return new long[] { playing, held, off, near };
        });
    }

    /** The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). */
    private static boolean take(ScrollPane sp, Press how) {
        Node thumb = thumb(sp);
        boolean[] reached = {false};
        javafx.event.EventHandler<MouseEvent> heard = e -> reached[0] = true;
        thumb.addEventFilter(MouseEvent.MOUSE_PRESSED, heard);
        press(thumb, how, true);
        thumb.removeEventFilter(MouseEvent.MOUSE_PRESSED, heard);
        if (how == Press.CLICK) press(thumb, how, false);
        return how == Press.FLAG ? thumb.getParent().isPressed() : reached[0];
    }

    /**
     * When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the
     * toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending there too.
     */
    public enum Taken { BEFORE, AFTER, REDRAW }

    /**
     * A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and
     * never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave back is laid out
     * the path line is made this many pixels taller, so that a hold still in force would put the place back (FrameCheck 13,
     * REV-UX2 on 0df7c2f56). No month is played. The scroller's value as the foot's first frame was laid out and once the
     * window's is in, its window's height then, 1 if the player's hand reached it, and its content's height before, as the
     * first value was read and after; the thumb let go after.
     */
    public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception {
        double[] at = {Double.NaN, Double.NaN, Double.NaN, 0, Double.NaN, Double.NaN, Double.NaN};
        if (g.getInbox().all().isEmpty()) return at;
        FollowBench.fx(() -> { ui.toastStack.getChildren().clear(); return null; });
        settle();
        Label toast = raise();
        scrollTo(down);
        Runnable hand = () -> {
            ScrollPane sp = ui.frame.scroller();
            if (how != null) {
                at[3] = take(sp, how) ? 1 : 0;
                return;
            }
            double was = sp.getVvalue();
            sp.setVvalue(was + 40 / Frame.run(sp) * (sp.getVmax() - sp.getVmin()));
            at[3] = sp.getVvalue() > was ? 1 : 0;
        };
        Runnable ends = () -> {
            javafx.animation.Animation life = (javafx.animation.Animation) toast.getProperties().get(UserInterface.TOAST_LIFE);
            life.stop();
            life.getOnFinished().handle(null);
        };
        act(() -> {
            ScrollPane sp = ui.frame.scroller();
            at[4] = sp.getContent().getLayoutBounds().getHeight();
            boolean[] redrawn = {false};
            // Before the step is asked for, so the redraw's hold is walked first in each pulse and still waits when the step runs.
            if (when == Taken.REDRAW) ui.redraw();
            pulses(() -> {
                if (when == Taken.REDRAW && !redrawn[0]) {
                    redrawn[0] = true;
                    hand.run();
                    ends.run();
                    return false;
                }
                // The foot's first frame: the content shorter than it stood with the toast up.
                if (sp.getContent().getLayoutBounds().getHeight() > at[4] - 1) return false;
                if (when == Taken.AFTER) hand.run();
                at[0] = sp.getVvalue();
                at[5] = sp.getContent().getLayoutBounds().getHeight();
                head(px);
                return true;
            });
            if (when == Taken.BEFORE) hand.run();
            if (when != Taken.REDRAW) ends.run();
        });
        FollowBench.fx(() -> {
            ScrollPane sp = ui.frame.scroller();
            at[1] = sp.getVvalue();
            at[2] = sp.getViewportBounds().getHeight();
            at[6] = sp.getContent().getLayoutBounds().getHeight();
            if (how != null) press(thumb(sp), how, false);
            head(0);
            return null;
        });
        settle();
        return at;
    }

    /**
     * The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the
     * keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, and Space pauses it
     * once a month has landed. No mouse event comes between (FrameCheck 13, REV-UX2 on 7e3b14d81). The place, the run and
     * the window's height (scroll()) before and after, and whether the press reached the thumb (1) and the months played.
     */
    public double[][] monthAfterLostPress(double px) throws Exception {
        double[][] at = {scroll(), null, {0, 0}};
        boolean focused = FollowBench.fx(() -> stage.isFocused());
        int from = FollowBench.fx(() -> g.getMonth());
        act(() -> {
            focus(true);
            at[2][0] = take(ui.frame.scroller(), Press.SECONDARY) ? 1 : 0;
            focus(false);
        });
        act(() -> {
            head(px);
            keyEvent(KeyEvent.KEY_PRESSED, KeyCode.SPACE);
            keyEvent(KeyEvent.KEY_RELEASED, KeyCode.SPACE);
        });
        for (int i = 0; i < 500 && FollowBench.fx(() -> g.getMonth()) == from; i++) Thread.sleep(40);
        key(KeyCode.SPACE);
        at[1] = scroll();
        at[2][1] = FollowBench.fx(() -> g.getMonth()) - from;
        FollowBench.fx(() -> {
            focus(focused);
            press(thumb(ui.frame.scroller()), Press.SECONDARY, false);
            head(0);
            return null;
        });
        settle();
        return at;
    }

    /** The window given the focus, or its focus taken, as its peer tells it. */
    void focus(boolean on) {
        try {
            Class.forName("com.sun.javafx.stage.WindowHelper").getMethod("setFocused", javafx.stage.Window.class, boolean.class).invoke(null, stage, on);
        } catch (ReflectiveOperationException x) {
            throw new IllegalStateException(x);
        }
    }

    /** A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. */
    private Label raise() throws Exception {
        Label toast = FollowBench.fx(() -> {
            Label made = ui.toast(g.getInbox().all().get(0));
            made.setUserData(null);
            ui.toastStack.getChildren().add(made);
            return made;
        });
        settle();
        return toast;
    }

    /** A step in each of the scene's post-layout pulses until it says it is done. */
    private void pulses(java.util.function.BooleanSupplier step) {
        Scene sc = stage.getScene();
        boolean[] done = {false};
        Runnable[] each = new Runnable[1];
        each[0] = () -> {
            if (done[0] || !step.getAsBoolean()) return;
            done[0] = true;
            // Not from inside the pulse's own walk of its listeners.
            javafx.application.Platform.runLater(() -> sc.removePostLayoutPulseListener(each[0]));
        };
        sc.addPostLayoutPulseListener(each[0]);
    }

    /** A scroller's vertical thumb. */
    private static Node thumb(ScrollPane sp) {
        for (Node c : sp.getChildrenUnmodifiable()) {
            if (c instanceof javafx.scene.control.ScrollBar bar && bar.getOrientation() == javafx.geometry.Orientation.VERTICAL) return bar.lookup(".thumb");
        }
        throw new IllegalStateException("the page's scroller has no vertical bar");
    }

    /** The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. */
    private static void press(Node thumb, Press how, boolean down) {
        try {
            if (how == Press.FLAG) {
                java.lang.reflect.Method set = Node.class.getDeclaredMethod("setPressed", boolean.class);
                set.setAccessible(true);
                set.invoke(thumb.getParent(), down);
                return;
            }
            Bounds b = thumb.localToScene(thumb.getBoundsInLocal());
            boolean first = how != Press.SECONDARY;
            MouseEvent e = new MouseEvent(down ? MouseEvent.MOUSE_PRESSED : MouseEvent.MOUSE_RELEASED, b.getCenterX(), b.getCenterY(), b.getCenterX(), b.getCenterY(),
                    first ? javafx.scene.input.MouseButton.PRIMARY : javafx.scene.input.MouseButton.SECONDARY, 1,
                    false, false, false, false, down && first, false, down && !first, false, false, true, null);
            Class.forName("com.sun.javafx.scene.SceneHelper").getMethod("processMouseEvent", Scene.class, MouseEvent.class).invoke(null, thumb.getScene(), e);
        } catch (ReflectiveOperationException x) {
            throw new IllegalStateException(x);
        }
    }

    /** The path line over the page made this many pixels taller than its own height. */
    private void head(double px) {
        double h = Frame.PATH_HEIGHT + Math.max(0, px);
        ui.frame.pathLine.setMinHeight(h);
        ui.frame.pathLine.setPrefHeight(h);
        ui.frame.pathLine.setMaxHeight(h);
    }

    /** The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. */
    private void late(boolean month, Runnable change) throws Exception {
        act(() -> {
            if (month) g.toggleNextMonth();
            ui.redraw();
            pulses(() -> {
                change.run();
                return true;
            });
        });
    }

    /** Replay's cinematic mode on or off (the chrome taken away). */
    public void cinematic(boolean on) throws Exception { act(() -> ui.replayCinematic(on)); }

    /* ----- the alert row (UX3) ----- */

    /** The row's dials, for the harness to assert against: a mark's height (the row's band), its least width, its height in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. */
    public static double markSide() { return AlertRow.MARK; }
    public static double markWidth() { return AlertRow.MARK_WIDTH; }
    public static double wideMarkSide() { return AlertRow.WIDE_MARK; }
    public static double compactMarkSide() { return AlertRow.COMPACT_MARK; }
    public static double rowTop() { return AlertRow.TOP; }
    public static double rowLeft() { return AlertRow.LEFT; }
    public static double groupGap() { return AlertRow.GROUP_GAP; }
    public static double rowGap() { return AlertRow.GAP; }

    /** The row's marks, first to last, the chip of ambers last where there is one: the same objects from one draw to the next. */
    public List<Node> marks() throws Exception { return read(() -> new ArrayList<>(ui.frame.alerts.row.getChildren())); }

    /** Each mark's box in the window, or null for one that is not shown. */
    public List<double[]> markBoxes() throws Exception {
        return read(() -> {
            List<double[]> out = new ArrayList<>();
            for (Node n : ui.frame.alerts.row.getChildren()) out.add(box(n));
            return out;
        });
    }

    /** What the marks stand for, first to last: the kind, whether it is red, how many it counts (the chip of ambers is not in it). */
    public List<String> marksSay() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            for (Alerts.Alert a : ui.frame.alerts.reds()) out.add(a.kind() + " bad " + a.count());
            return out;
        });
    }

    /** The alerts the chip stands for, by kind and tone, in the row's order. */
    public List<String> chipSays() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            for (Alerts.Alert a : ui.frame.alerts.ambers()) out.add(a.kind() + (a.isBad() ? " bad " : " warns ") + a.count());
            return out;
        });
    }

    /** The names the chip lists, as it lists them. */
    public List<String> chipNames() throws Exception { return read(() -> ui.frame.alerts.names()); }

    /** How many alerts are open and not put away. */
    public int openAlerts() throws Exception { return read(() -> ui.frame.alerts.view() == null ? 0 : ui.frame.alerts.view().row().size()); }

    /** The marks' look, a line a node: what a draw that changes nothing leaves as it was. */
    public List<String> markLook() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            // A figure's words are the month's (the alert's figure moves with its measure), so they are not in the look: its nodes, styles and places are.
            walk(ui.frame.alerts.row, n -> out.add(System.identityHashCode(n) + " " + n.getStyle() + " " + n.getLayoutX() + "," + n.getLayoutY()));
            return out;
        });
    }

    /** The mark of a kind, by its place in the row. */
    private Node markOf(Alerts.Kind kind) {
        List<Alerts.Alert> marks = ui.frame.alerts.reds();
        for (int i = 0; i < marks.size(); i++) if (marks.get(i).kind() == kind) return ui.frame.alerts.row.getChildren().get(i);
        throw new IllegalArgumentException("no mark for " + kind);
    }

    /** A kind's mark clicked: its card opens (left) or it is put away (right). */
    public void mark(Alerts.Kind kind, boolean left) throws Exception { act(() -> click(markOf(kind), left)); }

    /** The kind whose card is open, or null. */
    public Alerts.Kind cardKind() throws Exception { return read(() -> ui.frame.alerts.opened()); }

    /** The chip of ambers clicked. */
    public void chipMark() throws Exception {
        act(() -> click(ui.frame.alerts.row.getChildren().get(ui.frame.alerts.row.getChildren().size() - 1), true));
    }

    /** A press on the map, where no mark and no card is: the card goes. */
    public void pressMap() throws Exception {
        act(() -> {
            Node ground = ui.frame.ground;
            Event.fireEvent(ground, mouse(ground, MouseEvent.MOUSE_PRESSED, true));
        });
    }

    /** The card a mark opened: its words in order, or null while none is out. */
    public List<String> tipWords() throws Exception { return read(() -> PagePictures.shown(ui.frame.alerts.tip) ? words(ui.frame.alerts.tip) : null); }

    /** The card's box, or null while none is out. */
    public double[] tipBox() throws Exception { return read(() -> box(ui.frame.alerts.tip)); }

    /** A label of the card, pressed itself (its title, a button): false with none that starts so. */
    public boolean pressCard(String starts) throws Exception {
        boolean[] done = {false};
        act(() -> walk(ui.frame.alerts.tip, n -> {
            if (!done[0] && n instanceof Labeled l && l.getText() != null && l.getText().startsWith(starts) && n.getOnMouseClicked() != null) {
                done[0] = true;
                click(n);
            }
        }));
        return done[0];
    }


    /** The page's words, in order. */
    public List<String> pageWords() throws Exception { return read(() -> words(ui.frame.sheet)); }

    /** A real toast posted without navigating or advancing this fresh window's city. */
    public void raiseToast(Notice notice) throws Exception {
        FollowBench.fx(() -> {
            ui.toastStack.getChildren().add(ui.toast(notice));
            return null;
        });
    }

    /** The toasts up, each its words in order. */
    public List<List<String>> toasts() throws Exception {
        return read(() -> {
            List<List<String>> out = new ArrayList<>();
            for (Node n : ui.toastStack.getChildren()) out.add(words(n));
            return out;
        });
    }

    /** The last toast's Undo clicked. */
    public void undoToast() throws Exception {
        act(() -> {
            Node last = ui.toastStack.getChildren().get(ui.toastStack.getChildren().size() - 1);
            Node[] undo = {null};
            walk(last, n -> { if (n instanceof Label l && "Undo".equals(l.getText())) undo[0] = l; });
            click(undo[0]);
        });
    }

    /** The page's button that says this, clicked: the nearest node at or above the words with a click of its own. */
    public void pageButton(String says) throws Exception {
        act(() -> {
            Node[] at = {null};
            walk(ui.frame.sheet, n -> { if (at[0] == null && n instanceof Labeled l && says.equals(l.getText()) && PagePictures.shown(n)) at[0] = l; });
            Node n = at[0];
            while (n != null && n.getOnMouseClicked() == null) n = n.getParent();
            if (n == null) throw new IllegalArgumentException("no button " + says);
            click(n);
        });
    }

    /** The city changed by the model's own hand on the FX thread, and the window drawn. */
    public void change(Runnable r) throws Exception { act(() -> { r.run(); ui.redraw(); }); }

    private static List<String> words(Node n) {
        List<String> out = new ArrayList<>();
        walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty() && PagePictures.shown(k)) out.add(l.getText()); });
        return out;
    }

    private static void click(Node n, boolean left) {
        javafx.scene.input.MouseButton button = left ? javafx.scene.input.MouseButton.PRIMARY : javafx.scene.input.MouseButton.SECONDARY;
        Bounds b = n.getLayoutBounds();
        for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
            boolean down = type == MouseEvent.MOUSE_PRESSED;
            Event.fireEvent(n, new MouseEvent(type, b.getCenterX(), b.getCenterY(), 0, 0, button, 1, false, false, false, false,
                    down && left, false, down && !left, true, false, true, null));
        }
    }

    /** A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. */
    static void click(Node n) {
        if (n.getOnMouseClicked() == null) throw new IllegalStateException("nothing to click on " + n);
        Event.fireEvent(n, mouse(n, MouseEvent.MOUSE_PRESSED, true));
        Event.fireEvent(n, mouse(n, MouseEvent.MOUSE_RELEASED, false));
        n.getOnMouseClicked().handle(mouse(n, MouseEvent.MOUSE_CLICKED, false));
    }

    static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down) {
        Bounds b = n.getLayoutBounds();
        return new MouseEvent(type, b.getCenterX(), b.getCenterY(), 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                false, false, false, false, down, false, false, true, false, true, null);
    }

    static void walk(Node n, java.util.function.Consumer<Node> each) {
        each.accept(n);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) walk(k, each);
    }

    /** Three pulses and their layout. */
    private void settle() throws Exception {
        for (int i = 0; i < 3; i++) {
            Thread.sleep(40);
            FollowBench.fx(() -> {
                Scene sc = stage.getScene();
                if (sc != null) {
                    sc.getRoot().applyCss();
                    sc.getRoot().layout();
                }
                return null;
            });
        }
    }

    /** Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. */
    public void shut() throws Exception {
        FollowBench.fx(() -> {
            Scene old = stage.getScene();
            RendererBench.closed(this, ui, old);
            // Hiding a Stage keeps its Scene and every node on it. Detach the root as well so the map's idle guard sees it go.
            if (old != null) old.setRoot(new javafx.scene.Group());
            stage.setScene(null);
            stage.close();
            return null;
        });
    }
}
