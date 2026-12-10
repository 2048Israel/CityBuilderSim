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

    public static List<Result> run() {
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
        clearanceDuringMonth(results);
        firstOverflow(results, true);
        firstOverflow(results, false);
        Kept.Places.letGo();
        return results;
    }

    private static void firstOverflow(List<Result> results, boolean log) {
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

    private static void clearanceDuringMonth(List<Result> results) {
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

    private static void duplicateArrives(List<Result> results) {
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

    private static Label row(String text) {
        Label label = new Label(text);
        label.setMinHeight(ROW);
        label.setPrefHeight(ROW);
        label.setMaxHeight(ROW);
        return label;
    }

    private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) {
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

    private static double px(ScrollPane pane) { return pane.getVvalue() * Kept.Places.run(pane); }
    private static void settle(StackPane root) {
        for (int i = 0; i < 4; i++) { root.applyCss(); root.layout(); }
    }
}
