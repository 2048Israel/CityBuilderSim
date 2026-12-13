package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
 * WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved. */
public final class KeptAnchorBench {
    public record Result(String label, boolean ok) { }
    private static final double ROW = 32;

    public static List<Result> run() throws Exception {
        List<Result> results = new ArrayList<>();
        for (double at : new double[]{0, .5, 1}) {
            fixture(results, at, false, false, false);
            fixture(results, at, true, false, false);
        }
        fixture(results, .5, false, true, false);
        fixture(results, 1, true, false, true);
        fixture(results, .5, true, false, true);
        fixture(results, 0, false, false, true);
        duplicateArrives(results);
        duplicateChanges(results);
        clearanceDuringMonth(results);
        firstOverflow(results, true);
        firstOverflow(results, false);
        descendantReorder(results);
        pulseOwnership(results);
        clippedWord(results);
        lateLayout(results);
        Kept.Places.letGo();
        return results;
    }

    private static void firstOverflow(List<Result> results, boolean log) throws Exception {
        VBox content = new VBox(row("A fresh log"));
        ScrollPane pane = new ScrollPane(content);
        if (log) Kept.followEnd(pane);
        StackPane root = new StackPane(pane);
        new Scene(root, 400, 160);
        settle(root);
        boolean fits = Kept.Places.run(pane) == 0 && pane.getVvalue() == 0;
        Kept.Places hold = Kept.Places.of(pane, null);
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Fresh entry " + i));
        hold.hold(pane.getScene());
        settle(root);
        double expected = log ? Kept.Places.run(pane) : 0;
        results.add(new Result("a fresh fitting " + (log ? "log follows its first overflow" : "page stays at its top"),
                fits && Kept.Places.run(pane) > ROW && Math.abs(px(pane) - expected) < .5));
        Kept.Places.letGo();
    }

    private static void clearanceDuringMonth(List<Result> results) throws Exception {
        VBox content = new VBox();
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Clearance row " + i));
        ScrollPane pane = new ScrollPane(content);
        StackPane root = new StackPane(pane);
        new Scene(root, 400, 160);
        settle(root);
        pane.setVvalue(1);
        settle(root);
        double before = px(pane);
        Kept.Places hold = Kept.Places.of(pane, null);
        content.getChildren().add(row("Month adds below the anchor"));
        hold.hold(pane.getScene());
        Kept.Places.clearance(pane, ROW, () -> content.setPadding(new javafx.geometry.Insets(0, 0, ROW, 0)));
        settle(root);
        results.add(new Result("pending month anchors content and follows only toast clearance", Math.abs(px(pane) - before - ROW) < .5
                && Math.abs(Kept.Places.run(pane) - before - 2 * ROW) < .5));
        Kept.Places.letGo();
    }

    private static void duplicateArrives(List<Result> results) throws Exception {
        VBox content = new VBox();
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Stable row " + i));
        ScrollPane pane = new ScrollPane(content);
        StackPane root = new StackPane(pane);
        new Scene(root, 400, 160);
        settle(root);
        pane.setVvalue(.5);
        settle(root);
        int first = (int) Math.ceil(px(pane) / ROW);
        String repeated = ((Label) content.getChildren().get(first)).getText();
        double before = px(pane);
        Kept.Places hold = Kept.Places.of(pane, null);
        // Growth below the window leaves its words still. A later duplicate now lies one row
        // closer to the foot: nearest zero growth would mistake it for the unmoved first mark.
        content.getChildren().add(row("New row below"));
        ((Label) content.getChildren().get(first + 1)).setText(repeated);
        hold.hold(pane.getScene());
        settle(root);
        results.add(new Result("newly repeated first mark is skipped after layout", Math.abs(px(pane) - before) < .5));
        Kept.Places.letGo();
    }

    /** A changing first alert must not be confused with its old words just above the window. */
    private static void duplicateChanges(List<Result> results) throws Exception {
        VBox content = new VBox();
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Stable alert " + i));
        ScrollPane pane = new ScrollPane(content);
        StackPane root = new StackPane(pane);
        new Scene(root, 400, 160);
        benchmarkPasses(root);
        pane.setVvalue(.5);
        benchmarkPasses(root);
        int first = (int) Math.ceil(px(pane) / ROW);
        ((Label) content.getChildren().get(first - 1)).setText("40%");
        ((Label) content.getChildren().get(first)).setText("40%");
        benchmarkPasses(root);
        double before = px(pane);
        var reading = ham.citybuildersim.KeptScrollReading.take(pane);
        Kept.Places hold = Kept.Places.of(pane, null);
        ((Label) content.getChildren().get(first)).setText("41%");
        hold.hold(pane.getScene());
        benchmarkPasses(root);
        results.add(new Result("a changed 40% alert skips its old duplicate above the window", Math.abs(px(pane) - before) < .5));
        results.add(new Result("the independent reading skips that same old duplicate", Math.abs(reading.expected(pane) - before) < .5));
        Kept.Places.letGo();
    }

    /** The verdict is taken after the Scene's post-layout correction, including a later layout. */
    private static void lateLayout(List<Result> results) throws Exception {
        VBox content = new VBox();
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Late row " + i));
        ScrollPane pane = new ScrollPane(content);
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 160);
        settle(root);
        pane.setVvalue(.5);
        settle(root);
        double before = px(pane);
        int[] pulses = {0};
        Runnable late = () -> {
            if (++pulses[0] == 1) content.getChildren().add(0, row("Arrives after the first layout"));
        };
        Kept.Places hold = Kept.Places.of(pane, null);
        hold.hold(scene);
        scene.addPostLayoutPulseListener(late);
        try {
            settle(root);
            results.add(new Result("basic fixtures observe post-layout correction and later content", pulses[0] >= 2
                    && Math.abs(px(pane) - before - ROW) < .5));
        } finally {
            scene.removePostLayoutPulseListener(late);
            Kept.Places.letGo();
        }
    }

    private static Label row(String text) {
        Label label = new Label(text);
        label.setMinHeight(ROW);
        label.setPrefHeight(ROW);
        label.setMaxHeight(ROW);
        return label;
    }

    private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception {
        VBox content = new VBox();
        for (int i = 0; i < 24; i++) content.getChildren().add(row("Unique row " + i));
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        if (log) Kept.followEnd(pane);
        StackPane root = new StackPane(pane);
        new Scene(root, 400, 160);
        settle(root);
        pane.setVvalue(at);
        settle(root);
        if (repeated) {
            int first = (int) Math.ceil(px(pane) / ROW);
            ((Label) content.getChildren().get(first)).setText("$0");
            ((Label) content.getChildren().get(first + 1)).setText("$0");
        }
        double before = px(pane), run = Kept.Places.run(pane);
        Kept.Places hold = Kept.Places.of(pane, null);
        content.getChildren().add(below ? content.getChildren().size() : 0, row("Arrived this month"));
        hold.hold(pane.getScene());
        settle(root);
        double expected = log && at == 1 ? Kept.Places.run(pane) : at == 0 || below ? before : before + ROW;
        String label = (log ? "log" : "page") + " at " + at + (repeated ? ", repeated $0 skipped" : "")
                + (below ? ", grows below" : ", grows above") + ": " + before + " -> " + px(pane) + ", expected " + expected;
        results.add(new Result(label, run > ROW && Math.abs(px(pane) - expected) < .5));
        // The other direction is caused too, under the same anchor law.
        Kept.Places.letGo();
        hold = Kept.Places.of(pane, null);
        content.getChildren().remove(below ? content.getChildren().size() - 1 : 0);
        hold.hold(pane.getScene());
        settle(root);
        results.add(new Result(label + ", removed again", Math.abs(px(pane) - before) < .5));
        Kept.Places.letGo();
    }

    /** A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. */
    private static void descendantReorder(List<Result> results) throws Exception {
        ReorderFixture f = new ReorderFixture();
        ScrollPane pane = new ScrollPane(f.content);
        pane.setFitToWidth(true);
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        Runnable pre = () -> f.order.add("pre"), post = () -> f.order.add("post");
        scene.addPreLayoutPulseListener(pre);
        scene.addPostLayoutPulseListener(post);
        try {
            benchmarkPasses(root);
            pane.setVvalue(360 / Kept.Places.run(pane));
            benchmarkPasses(root);
            double height = f.content.getHeight(), window = pane.getViewportBounds().getHeight(), before = f.y(pane) - px(pane);
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            boolean visible = f.visible() && f.y(pane) == 384 && Math.abs(before - 24) < .5;
            Kept.Places hold = Kept.Places.of(pane, null);
            f.order.clear();
            f.reorder();
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            String witness = reading.witness(pane);
            results.add(new Result("a 1112 px page's 128 px ancestor reorders 96 px without changing content or window height",
                    accepted && height == 1112 && f.content.getHeight() == height && f.group.getHeight() == 128
                    && pane.getViewportBounds().getHeight() == window && f.y(pane) == 480));
            results.add(new Result("the same unique clip-visible word stays 24 px down after descendant reorder (" + witness + ")",
                    visible && f.visible() && witness != null && witness.contains("'unique visible anchor'")
                    && reading.lost(pane, .5) == null && Math.abs(f.y(pane) - px(pane) - before) < .5
                    && Math.abs(f.viewportY(pane) - before) < .5 && Math.abs(px(pane) - 456) < .5));
            results.add(new Result("the benchmark runs the actual Scene pre/layout/post phases in order: " + f.order, f.ordered()));
        } finally {
            Kept.Places.letGo();
            scene.removePreLayoutPulseListener(pre);
            scene.removePostLayoutPulseListener(post);
        }
    }

    /** A clipped descendant must not become the reading anchor while its Region is above the window. */
    private static void clippedWord(List<Result> results) throws Exception {
        Label ghost = row("clipped offscreen ghost"), word = row("unique actual visible word");
        ghost.setManaged(false);
        ghost.resizeRelocate(16, 100, 320, ROW);
        word.setManaged(false);
        word.resizeRelocate(16, 780, 320, ROW);
        var clipped = new javafx.scene.layout.Pane(ghost);
        clipped.setManaged(false);
        clipped.resizeRelocate(0, 600, 380, 50);
        clipped.setClip(new javafx.scene.shape.Rectangle(380, 50));
        var content = new javafx.scene.layout.Pane(clipped, word);
        content.setMinHeight(1800); content.setPrefHeight(1800); content.setMaxHeight(1800);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 517);
        try {
            benchmarkPasses(root);
            pane.setVvalue(625 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var ghostBefore = ghost.localToScene(ghost.getLayoutBounds());
            var wordBefore = word.localToScene(word.getLayoutBounds());
            var clipBefore = clipped.localToScene(clipped.getClip().getBoundsInParent());
            double height = content.getHeight(), windowHeight = pane.getViewportBounds().getHeight();
            double before = wordBefore.getMinY() - window.getMinY();
            boolean premise = ghost.isVisible() && word.isVisible() && clipped.getHeight() == 50
                    && clipped.localToScene(clipped.getLayoutBounds()).intersects(window)
                    && window.contains(ghostBefore) && !clipBefore.intersects(ghostBefore)
                    && window.contains(wordBefore) && Math.abs(px(pane) - 625) < .5;
            Kept.Places hold = Kept.Places.of(pane, null);
            ghost.setLayoutY(130); // Only an invisible child moves; its clipped parent overlaps the window.
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            var wordAfter = word.localToScene(word.getLayoutBounds());
            var ghostAfter = ghost.localToScene(ghost.getLayoutBounds());
            var clipAfter = clipped.localToScene(clipped.getClip().getBoundsInParent());
            double after = wordAfter.getMinY() - afterWindow.getMinY();
            results.add(new Result("moving only a clipped ghost 30 px keeps the actual unique visible word (premise=" + premise
                    + ", screen=" + before + "->" + after + ", scroll=" + px(pane) + ")",
                    premise && accepted && content.getHeight() == height && clipped.getHeight() == 50
                    && pane.getViewportBounds().getHeight() == windowHeight && ghost.getLayoutY() == 130
                    && word.getLayoutY() == 780 && word.isVisible() && afterWindow.contains(wordAfter)
                    && !clipAfter.intersects(ghostAfter) && Math.abs(after - before) < .5));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** Use the benchmark's full Scene lifecycle, including its post-layout listeners. */
    private static void benchmarkPasses(StackPane root) throws Exception {
        for (int i = 0; i < 4; i++) KeptBench.passes(root.getScene(), root);
    }

    /** Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. */
    static final class ReorderFixture {
        final List<String> order = new ArrayList<>();
        final Label word = new Label("unique visible anchor");
        final VBox anchor = fixed(32, word);
        final javafx.scene.layout.Region spacer = blank(96);
        final VBox group = new VBox(anchor, spacer) {
            @Override protected void layoutChildren() { order.add("layout"); super.layoutChildren(); }
        };
        final VBox content = new VBox(blank(384), group, blank(600));
        void reorder() { group.getChildren().setAll(spacer, anchor); }
        double y(ScrollPane pane) {
            return content.sceneToLocal(word.localToScene(word.getLayoutBounds())).getMinY() - content.getLayoutBounds().getMinY();
        }
        double viewportY(ScrollPane pane) {
            return pane.lookup(".viewport").sceneToLocal(word.localToScene(word.getLayoutBounds())).getMinY();
        }
        boolean visible() {
            javafx.geometry.Bounds b = word.localToScene(word.getLayoutBounds());
            for (javafx.scene.Node n = word; n != null; n = n.getParent()) {
                if (!n.isVisible() || n.getClip() != null && !n.localToScene(n.getClip().getBoundsInParent()).contains(b)) return false;
            }
            return true;
        }
        boolean ordered() { return order.indexOf("pre") >= 0 && order.indexOf("pre") < order.indexOf("layout") && order.indexOf("layout") < order.indexOf("post"); }
        private static VBox fixed(double height, javafx.scene.Node child) {
            VBox box = new VBox(child);
            box.setMinHeight(height); box.setPrefHeight(height); box.setMaxHeight(height);
            return box;
        }
        private static javafx.scene.layout.Region blank(double height) {
            var region = new javafx.scene.layout.Region();
            region.setMinHeight(height); region.setPrefHeight(height); region.setMaxHeight(height);
            return region;
        }
    }

    /** Temporary registration, an existing registration, and the primary error when a post listener throws. */
    private static void pulseOwnership(List<Result> results) throws Exception {
        Scene scene = new Scene(new StackPane(), 100, 100);
        var tk = com.sun.javafx.tk.Toolkit.getToolkit();
        var own = Scene.class.getDeclaredField("scenePulseListener"); own.setAccessible(true);
        var registry = com.sun.javafx.tk.Toolkit.class.getDeclaredField("scenePulseListeners"); registry.setAccessible(true);
        var listener = (com.sun.javafx.tk.TKPulseListener) own.get(scene);
        @SuppressWarnings("unchecked") var registered = (java.util.Map<Object, ?>) registry.get(tk);
        List<String> order = new ArrayList<>();
        Runnable later = () -> order.add("later"), second = () -> order.add("second");
        Runnable first = () -> { order.add("first"); scene.addPostLayoutPulseListener(later); };
        RuntimeException primary = new IllegalStateException("caused post-layout failure");
        Runnable fail = () -> { throw primary; };
        try {
            boolean absent; synchronized (tk) { absent = !registered.containsKey(listener); }
            scene.addPostLayoutPulseListener(first); scene.addPostLayoutPulseListener(second);
            KeptBench.passes(scene, scene.getRoot());
            boolean clean; synchronized (tk) { clean = !registered.containsKey(listener); }
            results.add(new Result("a stageless pulse removes its registration; every post listener runs in order before a newly added one",
                    absent && clean && order.equals(List.of("first", "second"))));
            scene.removePostLayoutPulseListener(first); scene.removePostLayoutPulseListener(second); scene.removePostLayoutPulseListener(later);
            tk.addSceneTkPulseListener(listener);
            try {
                KeptBench.passes(scene, scene.getRoot());
                boolean kept; synchronized (tk) { kept = registered.containsKey(listener); }
                results.add(new Result("a normal pulse retains a preexisting Scene registration", kept));
            } finally { tk.removeSceneTkPulseListener(listener); }
            scene.addPostLayoutPulseListener(fail);
            for (boolean existing : new boolean[] {false, true}) {
                if (existing) tk.addSceneTkPulseListener(listener);
                try {
                    RuntimeException caught = null;
                    try { KeptBench.passes(scene, scene.getRoot()); } catch (RuntimeException e) { caught = e; }
                    boolean kept; synchronized (tk) { kept = registered.containsKey(listener); }
                    results.add(new Result("a thrown post listener preserves its primary error and " + (existing ? "preexisting" : "temporary") + " registration ownership",
                            caught == primary && kept == existing));
                } finally { if (existing) tk.removeSceneTkPulseListener(listener); }
            }
        } finally {
            scene.removePostLayoutPulseListener(first); scene.removePostLayoutPulseListener(second); scene.removePostLayoutPulseListener(later); scene.removePostLayoutPulseListener(fail);
            tk.removeSceneTkPulseListener(listener); // this fixture began unregistered and owns any registration left on failure
        }
    }

    private static double px(ScrollPane pane) { return pane.getVvalue() * Kept.Places.run(pane); }
    private static void settle(StackPane root) throws Exception {
        benchmarkPasses(root);
    }
}
