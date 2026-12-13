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
        viewportDuplicate(results);
        bottomEdge(results);
        partialTop(results);
        movingContentMinimum(results);
        tallWord(results, 200, "none");
        tallWord(results, -2000, "none");
        tallWord(results, 200, "nearby");
        tallWord(results, 200, "distant");
        tallWord(results, -2000, "visible");
        for (String kind : List.of("labels", "clipped", "caption", "direct", "nested")) graphicWords(results, kind);
        for (String edge : List.of("top", "bottom", "left", "right")) {
            viewportEdge(results, edge, false);
            viewportEdge(results, edge, true);
        }
        clearanceDuringMonth(results);
        firstOverflow(results, true);
        firstOverflow(results, false);
        descendantReorder(results);
        pulseOwnership(results);
        overflowingWord(results);
        clippedWord(results, true);
        clippedWord(results, false);
        disjointClips(results, false);
        disjointClips(results, true);
        lateLayout(results);
        Kept.Places.letGo();
        return results;
    }

    /** A row already entering through the top stays the anchor when an insertion moves it down. */
    private static void partialTop(List<Result> results) throws Exception {
        Label word = row("Partial row beginning at 399"), next = row("Unseen row beginning at 656");
        word.setManaged(false); word.resizeRelocate(16, 399, 320, ROW);
        next.setManaged(false); next.resizeRelocate(16, 656, 320, ROW);
        var content = new javafx.scene.layout.Pane(word, next);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true); pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = content.sceneToLocal(viewport.localToScene(viewport.getLayoutBounds()));
            var bounds = content.sceneToLocal(word.localToScene(word.getLayoutBounds()));
            var nextBounds = content.sceneToLocal(next.localToScene(next.getLayoutBounds()));
            boolean premise = content.getHeight() == 1200 && window.getHeight() == 256
                    && Math.abs(window.getMinY() - 400) < 1e-6 && Math.abs(window.getMaxY() - 656) < 1e-6
                    && bounds.getMinY() == 399 && bounds.getMaxY() == 431 && nextBounds.getMinY() == 656;
            results.add(new Result("the partial-top fixture shows 31 pixels of row 399..431 and none of the row at 656", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            Label inserted = row("Inserted above both original rows");
            inserted.setManaged(false); inserted.resizeRelocate(16, 0, 320, ROW);
            content.getChildren().add(0, inserted);
            word.setLayoutY(431); next.setLayoutY(688);
            content.setMinHeight(1232); content.setPrefHeight(1232); content.setMaxHeight(1232);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = content.sceneToLocal(viewport.localToScene(viewport.getLayoutBounds()));
            var afterWord = content.sceneToLocal(word.localToScene(word.getLayoutBounds()));
            boolean changed = content.getHeight() == 1232 && word.getLayoutY() == 431 && next.getLayoutY() == 688;
            results.add(new Result("row 399..431 partly enters [400,656); inserting 32 above it keeps its original top at -1 px",
                    premise && changed && accepted && Math.abs(px(pane) - 432) < .5
                    && Math.abs(afterWord.getMinY() - afterWindow.getMinY() + 1) < .5));
            results.add(new Result("both independent oracles use the partial row's original 399 top: expected 432, growth below zero",
                    premise && changed && reading.witness(pane) != null && reading.witness(pane).contains("'Partial row beginning at 399'")
                    && Math.abs(reading.expected(pane) - 432) < .5 && reading.lost(pane, .5) == null
                    && band != null && Math.abs(FrameBench.under(pane, band)) < .5));
            Kept.Places.letGo();
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result("the partial-row reading rejects forcing the old 400 px offset after the insertion",
                    premise && changed && Math.abs(px(pane) - 400) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** Moving a Group's whole coordinate range changes neither a word's logical top nor the reader's offset. */
    private static void movingContentMinimum(List<Result> results) throws Exception {
        var background = new javafx.scene.shape.Rectangle(0, 100, 380, 1200);
        background.setFill(javafx.scene.paint.Color.TRANSPARENT);
        Label word = row("Group partial row at logical 399"), next = row("Group unseen row at logical 656");
        word.setManaged(false); word.resizeRelocate(16, 499, 320, ROW);
        next.setManaged(false); next.resizeRelocate(16, 756, 320, ROW);
        var content = new javafx.scene.Group(background, word, next);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true); pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var bounds = word.localToScene(word.getLayoutBounds());
            var wordInContent = content.sceneToLocal(bounds);
            var nextInContent = content.sceneToLocal(next.localToScene(next.getLayoutBounds()));
            var windowInContent = content.sceneToLocal(window);
            double before = bounds.getMinY() - window.getMinY();
            boolean premise = content.getLayoutBounds().getMinY() == 100 && content.getLayoutBounds().getHeight() == 1200
                    && wordInContent.getMinY() == 499 && wordInContent.getMaxY() == 531 && nextInContent.getMinY() == 756
                    && windowInContent.getHeight() == 256 && Math.abs(windowInContent.getMinY() - 500) < 1e-6
                    && Math.abs(windowInContent.getMaxY() - 756) < 1e-6 && Math.abs(px(pane) - 400) < .5;
            results.add(new Result("Group content begins at 100, with partial row 499..531 entering viewport 500..756 and next row at its excluded foot", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            for (javafx.scene.Node child : content.getChildren()) child.setTranslateY(ROW);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            var afterWord = word.localToScene(word.getLayoutBounds());
            var afterInContent = content.sceneToLocal(afterWord);
            var afterNext = content.sceneToLocal(next.localToScene(next.getLayoutBounds()));
            boolean changed = content.getLayoutBounds().getMinY() == 132 && content.getLayoutBounds().getHeight() == 1200
                    && background.getBoundsInParent().getMinY() == 132 && background.getBoundsInParent().getMaxY() == 1332
                    && afterInContent.getMinY() == 531 && afterInContent.getMaxY() == 563 && afterNext.getMinY() == 788
                    && afterInContent.getMinY() - content.getLayoutBounds().getMinY() == 399;
            results.add(new Result("translating every Group child by 32 moves its minimum 100 -> 132 without changing height or logical word positions", premise && changed));
            results.add(new Result("moving the Group coordinate range preserves the 400 px offset and the partial row's -1 px screen top",
                    premise && changed && accepted && Math.abs(px(pane) - 400) < .5
                    && Math.abs(afterWord.getMinY() - afterWindow.getMinY() - before) < .5));
            results.add(new Result("both independent oracles ignore the Group minimum's movement: expected offset 400 and growth below zero",
                    premise && changed && reading.witness(pane) != null && reading.witness(pane).contains("'Group partial row at logical 399'")
                    && Math.abs(reading.expected(pane) - 400) < .5 && reading.lost(pane, .5) == null
                    && band != null && Math.abs(FrameBench.under(pane, band)) < .5));
            Kept.Places.letGo();
            pane.setVvalue(432 / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result("the Group reading rejects a forced 32 px slide caused only by its coordinate minimum",
                    premise && changed && Math.abs(px(pane) - 432) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** A selected wrapped word's original top stays in its own matching band, however far above the viewport. */
    private static void tallWord(List<Result> results, double top, String duplicate) throws Exception {
        double height = 432 - top;
        String text = "Tall wrapped " + top + " " + duplicate + " survivor. "
                + "These words wrap through the row being read. ".repeat((int) (height / 12));
        Label word = new Label(text), fallback = row("Stable tall-word fallback");
        word.setWrapText(true); word.setAlignment(javafx.geometry.Pos.TOP_LEFT); word.setManaged(false);
        word.setMinHeight(height); word.setPrefHeight(height); word.setMaxHeight(height);
        word.resizeRelocate(16, top, 320, height);
        fallback.setManaged(false); fallback.resizeRelocate(16, 448, 320, ROW);
        var content = new javafx.scene.layout.Pane(word, fallback);
        Label copy = null;
        if (!duplicate.equals("none")) {
            double copyTop = duplicate.equals("nearby") ? 100 : duplicate.equals("distant") ? -500 : -4000;
            double copyHeight = duplicate.equals("visible") ? 432 - copyTop : ROW;
            copy = new Label(text); copy.setManaged(false); copy.resizeRelocate(16, copyTop, 320, copyHeight);
            content.getChildren().add(copy);
        }
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200); content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true); pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 80);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = content.sceneToLocal(viewport.localToScene(viewport.getLayoutBounds()));
            var bounds = content.sceneToLocal(word.localToScene(word.getLayoutBounds()));
            double reach = ROW + 2 * window.getHeight();
            double low = Math.min(400 - reach, top - reach);
            boolean ambiguous = duplicate.equals("nearby") || duplicate.equals("visible");
            boolean premise = word.isWrapText() && content.getClip() == null && content.getHeight() == 1200
                    && window.getHeight() == 80 && Math.abs(window.getMinY() - 400) < 1e-6 && Math.abs(window.getMaxY() - 480) < 1e-6
                    && bounds.getMinY() == top && bounds.getMaxY() == 432 && top < 400 - reach && height > reach
                    && Math.abs(px(pane) - 400) < .5;
            if (copy != null) {
                var copyBounds = content.sceneToLocal(copy.localToScene(copy.getLayoutBounds()));
                premise &= duplicate.equals("visible") ? copyBounds.getMinY() == -4000 && copyBounds.getMaxY() == 432
                        : copyBounds.getMaxY() < window.getMinY() && (duplicate.equals("nearby")
                            ? copyBounds.getMinY() >= low && copyBounds.getMinY() < 400 - reach : copyBounds.getMinY() < low);
            }
            String label = "wrapped row " + top + "..432, " + duplicate + " duplicate";
            results.add(new Result(label + " has 32 visible pixels in [400,480), with its original top below the ordinary matching band", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            javafx.scene.Node target = ambiguous ? fallback : word;
            var targetBefore = target.localToScene(target.getLayoutBounds());
            var windowBefore = viewport.localToScene(viewport.getLayoutBounds());
            double screenBefore = targetBefore.getMinY() - windowBefore.getMinY();
            Kept.Places hold = Kept.Places.of(pane, null);
            Label inserted = row("Inserted above the wrapped reading");
            inserted.setManaged(false); inserted.resizeRelocate(16, Math.min(0, top - ROW), 320, ROW);
            content.getChildren().add(0, inserted);
            word.setLayoutY(top + ROW);
            if (duplicate.equals("visible")) copy.setLayoutY(-4000 + ROW);
            if (!ambiguous) { fallback.setLayoutY(480); fallback.setText("Changed tall-word fallback"); }
            content.setMinHeight(1232); content.setPrefHeight(1232); content.setMaxHeight(1232);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            boolean changed = content.getHeight() == 1232 && word.getLayoutY() == top + ROW
                    && fallback.getLayoutY() == (ambiguous ? 448 : 480)
                    && (copy == null || copy.getLayoutY() == (duplicate.equals("visible") ? -3968 : duplicate.equals("nearby") ? 100 : -500));
            results.add(new Result(label + " gains 32 pixels while the selected identity's top and fallback take their stated positions", premise && changed));
            double expected = ambiguous ? 400 : 432;
            var afterWord = target.localToScene(target.getLayoutBounds());
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            results.add(new Result(label + (ambiguous ? " rejects the ambiguous wrapped identity and keeps its fallback" : " holds the surviving wrapped word"),
                    premise && changed && accepted && Math.abs(px(pane) - expected) < .5
                    && Math.abs(afterWord.getMinY() - afterWindow.getMinY() - screenBefore) < .5));
            String witness = reading.witness(pane);
            String expectedText = ambiguous ? "'Stable tall-word fallback'" : "'Tall wrapped ";
            results.add(new Result(label + " agrees in both independent oracles",
                    premise && changed && witness != null && witness.contains(expectedText) && Math.abs(reading.expected(pane) - expected) < .5
                    && reading.lost(pane, .5) == null && band != null && Math.abs(FrameBench.under(pane, band) - (ambiguous ? ROW : 0)) < .5));
            Kept.Places.letGo();
            double wrong = ambiguous ? 432 : 400;
            pane.setVvalue(wrong / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result(label + " rejects the forced wrong offset " + wrong,
                    premise && changed && Math.abs(px(pane) - wrong) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** Real Button skins: captions count once, while visible words anywhere in a graphic remain readable. */
    private static void graphicWords(List<Result> results, String kind) throws Exception {
        var button = new javafx.scene.control.Button();
        Label actual = row(kind + " graphic survivor");
        javafx.scene.Node target = actual;
        String expectedText = actual.getText();
        javafx.scene.layout.Pane clipped = null;
        Label ghost = null;
        if (kind.equals("caption")) {
            button.setText("Caption skin survivor"); target = button; expectedText = button.getText();
        } else if (kind.equals("direct") || kind.equals("nested")) {
            var text = new javafx.scene.text.Text(kind + " Text graphic survivor");
            target = text; expectedText = text.getText();
            button.setGraphic(kind.equals("direct") ? text : new VBox(text));
        } else if (kind.equals("clipped")) {
            ghost = row("Clipped graphic ghost"); ghost.setManaged(false); ghost.resizeRelocate(0, 0, 300, ROW);
            clipped = new javafx.scene.layout.Pane(ghost);
            clipped.setMinSize(300, ROW); clipped.setPrefSize(300, ROW); clipped.setMaxSize(300, ROW);
            clipped.setClip(new javafx.scene.shape.Rectangle(0, ROW, 300, 16));
            button.setGraphic(new VBox(clipped, actual));
        } else button.setGraphic(new VBox(actual, row("Second visible graphic line")));
        button.setAlignment(javafx.geometry.Pos.TOP_LEFT); button.setManaged(false); button.resizeRelocate(16, 420, 340, 128);
        var content = new javafx.scene.layout.Pane(button);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200); content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true); pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var bounds = target.localToScene(target.getLayoutBounds());
            double oldTop = content.sceneToLocal(bounds).getMinY();
            double screenBefore = bounds.getMinY() - window.getMinY();
            boolean premise = content.getHeight() == 1200 && pane.getViewportBounds().getHeight() == 256
                    && window.contains(bounds) && bounds.getWidth() > 0 && bounds.getHeight() > 0 && Math.abs(px(pane) - 400) < .5;
            if (kind.equals("caption")) premise &= button.getGraphic() == null && button.lookupAll(".text").stream()
                    .filter(n -> n instanceof javafx.scene.text.Text t && button.getText().equals(t.getText())).count() == 1;
            else premise &= button.getText().isBlank() && button.getGraphic() != null && (kind.equals("direct")
                    ? button.getGraphic() == target : button.getGraphic() instanceof VBox);
            if (clipped != null) {
                var ghostBounds = ghost.localToScene(ghost.getLayoutBounds());
                var clip = clipped.localToScene(clipped.getClip().getBoundsInParent());
                premise &= window.contains(ghostBounds) && ghostBounds.getMaxY() == clip.getMinY()
                        && Math.min(ghostBounds.getMaxX(), clip.getMaxX()) > Math.max(ghostBounds.getMinX(), clip.getMinX());
            }
            results.add(new Result(kind + " Button fixture lays out its visible words, graphic ownership and caption skin independently", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            boolean clipping = clipped != null;
            if (clipping) clipped.setTranslateY(ROW);
            else {
                Label inserted = row("Inserted above the graphic button");
                inserted.setManaged(false); inserted.resizeRelocate(16, 0, 320, ROW); content.getChildren().add(0, inserted);
                button.setLayoutY(420 + ROW);
                content.setMinHeight(1232); content.setPrefHeight(1232); content.setMaxHeight(1232);
            }
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterTarget = target.localToScene(target.getLayoutBounds());
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            boolean changed = content.getHeight() == (clipping ? 1200 : 1232) && button.getLayoutY() == (clipping ? 420 : 452)
                    && Math.abs(content.sceneToLocal(afterTarget).getMinY() - oldTop - (clipping ? 0 : ROW)) < 1e-6;
            if (clipping) {
                var ghostAfter = ghost.localToScene(ghost.getLayoutBounds());
                var clipAfter = clipped.localToScene(clipped.getClip().getBoundsInParent());
                changed &= clipped.getTranslateY() == ROW && ghostAfter.getMaxY() == clipAfter.getMinY();
            }
            results.add(new Result(kind + " Button fixture causes only its stated 32 px insertion or clipped-ghost movement", premise && changed));
            double expected = clipping ? 400 : 432;
            results.add(new Result(kind + " Button words retain their physical reading position",
                    premise && changed && accepted && Math.abs(px(pane) - expected) < .5
                    && Math.abs(afterTarget.getMinY() - afterWindow.getMinY() - screenBefore) < .5));
            String witness = reading.witness(pane);
            results.add(new Result(kind + " Button words have one surviving identity in both independent oracles",
                    premise && changed && witness != null && witness.contains("'" + expectedText + "'")
                    && Math.abs(reading.expected(pane) - expected) < .5 && reading.lost(pane, .5) == null
                    && band != null && Math.abs(FrameBench.under(pane, band)) < .5));
            Kept.Places.letGo();
            double wrong = clipping ? 432 : 400;
            pane.setVvalue(wrong / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result(kind + " Button oracle rejects the forced wrong offset " + wrong,
                    premise && changed && Math.abs(px(pane) - wrong) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** Exact viewport tangencies and a one-pixel overlap on each side, with no parent bounds acting as a clip. */
    private static void viewportEdge(List<Result> results, String edge, boolean partial) throws Exception {
        Label word = row(edge + (partial ? " one-pixel survivor" : " tangent survivor")), other = row("Old visible fallback");
        word.setManaged(false); word.resizeRelocate(16, 420, 320, ROW);
        other.setManaged(false); other.resizeRelocate(16, 500, 320, ROW);
        var content = new javafx.scene.layout.Pane(word, other);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true); pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = content.sceneToLocal(viewport.localToScene(viewport.getLayoutBounds()));
            double inset = partial ? 1 : 0;
            switch (edge) {
                case "top" -> word.setLayoutY(window.getMinY() - ROW + inset);
                case "bottom" -> word.setLayoutY(window.getMaxY() - inset);
                case "left" -> word.setLayoutX(window.getMinX() - 320 + inset);
                case "right" -> word.setLayoutX(window.getMaxX() - inset);
                default -> throw new IllegalArgumentException(edge);
            }
            benchmarkPasses(root);
            var bounds = content.sceneToLocal(word.localToScene(word.getLayoutBounds()));
            double overlapX = Math.min(bounds.getMaxX(), window.getMaxX()) - Math.max(bounds.getMinX(), window.getMinX());
            double overlapY = Math.min(bounds.getMaxY(), window.getMaxY()) - Math.max(bounds.getMinY(), window.getMinY());
            boolean vertical = edge.equals("top") || edge.equals("bottom");
            boolean premise = content.getClip() == null && content.getHeight() == 1200 && window.getHeight() == 256
                    && Math.abs(px(pane) - 400) < .5 && bounds.getWidth() == 320 && bounds.getHeight() == ROW
                    && Math.abs((vertical ? overlapY : overlapX) - inset) < 1e-6
                    && (vertical ? overlapX : overlapY) > 0;
            results.add(new Result(edge + " viewport fixture has exactly " + inset + " pixels of common area on its tested axis", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            double originalTop = word.getLayoutY();
            word.setLayoutY(originalTop + ROW);
            other.setText("Changed visible fallback");
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            double expected = partial ? 432 : 400;
            double below = FrameBench.under(pane, band);
            boolean changed = content.getHeight() == 1200 && word.getLayoutY() == originalTop + ROW
                    && other.getLayoutY() == 500 && other.getText().equals("Changed visible fallback");
            results.add(new Result(edge + " viewport " + (partial ? "one-pixel overlap follows its surviving word" : "tangency has no surviving visible word"),
                    premise && changed && accepted && Math.abs(px(pane) - expected) < .5));
            String witness = reading.witness(pane);
            results.add(new Result(edge + " viewport control agrees in both independent word oracles",
                    premise && changed && Math.abs(reading.expected(pane) - expected) < .5 && reading.lost(pane, .5) == null
                    && (partial ? witness != null && witness.contains("'" + word.getText() + "'") && Math.abs(below + ROW) < .5
                                : witness == null && Double.isNaN(below))));
            Kept.Places.letGo();
            double wrong = partial ? 400 : 432;
            pane.setVvalue(wrong / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result(edge + " viewport control rejects a forced " + wrong + " px offset",
                    premise && changed && Math.abs(px(pane) - wrong) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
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

    /** A narrower final window can make a formerly ambiguous visible word the unique anchor. */
    private static void viewportDuplicate(List<Result> results) throws Exception {
        Label duplicate = row("Reading beside a changing viewport"), word = row(duplicate.getText());
        duplicate.setManaged(false); duplicate.resizeRelocate(16, 100, 320, ROW);
        word.setManaged(false); word.resizeRelocate(16, 420, 320, ROW);
        var content = new javafx.scene.layout.Pane(duplicate, word);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 160);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            double before = viewport.sceneToLocal(word.localToScene(word.getLayoutBounds())).getMinY();
            boolean premise = pane.getViewportBounds().getHeight() == 160 && content.getHeight() == 1200
                    && duplicate.getLayoutY() == 100 && word.getLayoutY() == 420
                    && Math.abs(px(pane) - 400) < .5 && Math.abs(before - 20) < .5;
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            word.setLayoutY(420 + ROW); // Space grows between the duplicate and the word on show.
            content.setMinHeight(1200 + ROW); content.setPrefHeight(1200 + ROW); content.setMaxHeight(1200 + ROW);
            pane.setMinHeight(80); pane.setPrefHeight(80); pane.setMaxHeight(80);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            double after = viewport.sceneToLocal(word.localToScene(word.getLayoutBounds())).getMinY();
            boolean changed = pane.getViewportBounds().getHeight() == 80 && content.getHeight() == 1200 + ROW
                    && duplicate.getLayoutY() == 100 && word.getLayoutY() == 420 + ROW;
            results.add(new Result("160 -> 80 px viewport: the duplicate at 100 leaves the final band at 128; words at 420 -> 452 stay 20 px down",
                    premise && changed && accepted && Math.abs(px(pane) - 400 - ROW) < .5 && Math.abs(after - before) < .5));
            results.add(new Result("the independent reading uses the final viewport's unique word for its 32 px compensation",
                    premise && changed && Math.abs(reading.expected(pane) - 400 - ROW) < .5
                    && reading.witness(pane) != null && reading.lost(pane, .5) == null));
            Kept.Places.letGo();
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result("the independent reading rejects leaving that word 32 px lower after the viewport change",
                    premise && changed && Math.abs(px(pane) - 400) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** The viewport is half open: a surviving word exactly at its foot was never on show. */
    private static void bottomEdge(List<Result> results) throws Exception {
        var content = new javafx.scene.layout.Pane();
        List<Label> words = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            Label word = row(i == 8 ? "Offscreen bottom edge word" : "Old visible word " + i);
            word.setManaged(false); word.resizeRelocate(16, 400 + i * ROW, 320, ROW);
            words.add(word); content.getChildren().add(word);
        }
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var ninth = words.get(8).localToScene(words.get(8).getLayoutBounds());
            boolean premise = content.getHeight() == 1200 && pane.getViewportBounds().getHeight() == 256
                    && Math.abs(px(pane) - 400) < .5 && words.get(0).getLayoutY() == 400
                    && words.get(7).getLayoutY() == 624 && words.get(8).getLayoutY() == 656
                    && Math.abs(ninth.getMinY() - window.getMaxY()) < .5;
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            for (int i = 0; i < 8; i++) words.get(i).setText("Changed visible word " + i);
            Label inserted = row("Inserted at the offscreen bottom edge");
            inserted.setManaged(false); inserted.resizeRelocate(16, 656, 320, ROW);
            content.getChildren().add(8, inserted);
            words.get(8).setLayoutY(688);
            content.setMinHeight(1200 + ROW); content.setPrefHeight(1200 + ROW); content.setMaxHeight(1200 + ROW);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            boolean changed = content.getHeight() == 1200 + ROW && pane.getViewportBounds().getHeight() == 256
                    && inserted.getLayoutY() == 656 && words.get(8).getLayoutY() == 688;
            for (int i = 0; i < 8; i++) changed &= words.get(i).getLayoutY() == 400 + i * ROW
                    && words.get(i).getText().equals("Changed visible word " + i);
            results.add(new Result("the half-open viewport has eight changed visible rows and its unseen ninth moves from 656 to 688",
                    premise && changed && accepted));
            results.add(new Result("the frame's visible word band excludes the surviving offscreen ninth word",
                    premise && changed && band != null && Double.isNaN(FrameBench.under(pane, band))));
            results.add(new Result("[400,656) keeps its 400 px offset when all eight visible words change and the ninth moves 656 -> 688",
                    premise && changed && accepted && Math.abs(px(pane) - 400) < .5));
            results.add(new Result("the independent reading uses pixel fallback when the only surviving word began exactly at 656",
                    premise && changed && reading.witness(pane) == null && Math.abs(reading.expected(pane) - 400) < .5
                    && reading.lost(pane, .5) == null));
            Kept.Places.letGo();
            pane.setVvalue((400 + ROW) / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result("the independent reading rejects a forced 32 px slide toward that offscreen ninth word",
                    premise && changed && Math.abs(px(pane) - 400 - ROW) < .5 && reading.lost(pane, .5) != null));
        } finally {
            Kept.Places.letGo();
        }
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

    /** A Pane outside an ancestor's clip may have a child overflowing back into the visible clip. */
    private static void overflowingWord(List<Result> results) throws Exception {
        Label word = row("Unique overflowing clipped word");
        word.setManaged(false); word.resizeRelocate(16, -140, 320, ROW);
        var middle = new javafx.scene.layout.Pane(word);
        middle.setManaged(false); middle.resizeRelocate(0, 160, 360, 40);
        var clipped = new javafx.scene.layout.Pane(middle);
        clipped.setManaged(false); clipped.resizeRelocate(0, 400, 380, 120);
        clipped.setClip(new javafx.scene.shape.Rectangle(380, 120));
        var content = new javafx.scene.layout.Pane(clipped);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 160);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var clip = clipped.localToScene(clipped.getClip().getBoundsInParent());
            var bounds = word.localToScene(word.getLayoutBounds());
            double before = bounds.getMinY() - window.getMinY();
            boolean premise = middle.getClip() == null && !clip.intersects(middle.localToScene(middle.getLayoutBounds()))
                    && clip.contains(bounds) && window.contains(bounds) && Math.abs(px(pane) - 400) < .5
                    && Math.abs(before - 20) < .5;
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            word.setLayoutY(-140 + ROW);
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            var afterWord = word.localToScene(word.getLayoutBounds());
            var afterClip = clipped.localToScene(clipped.getClip().getBoundsInParent());
            double after = afterWord.getMinY() - afterWindow.getMinY();
            results.add(new Result("a visible word overflowing through a Pane outside its ancestor's clip stays 20 px down",
                    premise && accepted && afterClip.contains(afterWord) && afterWindow.contains(afterWord)
                    && Math.abs(after - before) < .5 && Math.abs(px(pane) - 400 - ROW) < .5));
            results.add(new Result("the independent reading clips the overflowing word itself, preserving its 32 px movement",
                    premise && reading.witness(pane) != null && Math.abs(reading.expected(pane) - 400 - ROW) < .5
                    && reading.lost(pane, .5) == null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** An invisible clipped descendant must not anchor, with its parent's bounds overlapping or wholly above the window. */
    private static void clippedWord(List<Result> results, boolean overlapping) throws Exception {
        Label ghost = row("clipped offscreen ghost"), word = row("unique actual visible word");
        ghost.setManaged(false);
        double ghostTop = overlapping ? 100 : 200;
        ghost.resizeRelocate(16, ghostTop, 320, ROW);
        word.setManaged(false);
        word.resizeRelocate(16, 780, 320, ROW);
        var clipped = new javafx.scene.layout.Pane(ghost);
        clipped.setManaged(false);
        clipped.resizeRelocate(0, overlapping ? 600 : 500, 380, 50);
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
                    && clipped.localToScene(clipped.getLayoutBounds()).intersects(window) == overlapping
                    && window.contains(ghostBefore) && !clipBefore.intersects(ghostBefore)
                    && window.contains(wordBefore) && Math.abs(px(pane) - 625) < .5;
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            ghost.setLayoutY(ghostTop + 30); // Only the clipped child's geometric bounds move inside the window.
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            var wordAfter = word.localToScene(word.getLayoutBounds());
            var ghostAfter = ghost.localToScene(ghost.getLayoutBounds());
            var clipAfter = clipped.localToScene(clipped.getClip().getBoundsInParent());
            double after = wordAfter.getMinY() - afterWindow.getMinY();
            results.add(new Result("moving only a clipped ghost 30 px in a " + (overlapping ? "window-overlapping" : "wholly offscreen")
                    + " parent keeps the actual unique visible word (premise=" + premise
                    + ", screen=" + before + "->" + after + ", scroll=" + px(pane) + ")",
                    premise && accepted && content.getHeight() == height && clipped.getHeight() == 50
                    && pane.getViewportBounds().getHeight() == windowHeight && ghost.getLayoutY() == ghostTop + 30
                    && word.getLayoutY() == 780 && word.isVisible() && afterWindow.contains(wordAfter)
                    && !clipAfter.intersects(ghostAfter) && Math.abs(after - before) < .5));
            String witness = reading.witness(pane);
            results.add(new Result("the independent reading skips the ghost in the " + (overlapping ? "overlapping" : "offscreen")
                    + " clipped parent: " + witness,
                    premise && witness != null && witness.contains("'unique actual visible word'") && reading.lost(pane, .5) == null));
        } finally {
            Kept.Places.letGo();
        }
    }

    /** Separate word/clip overlaps cannot make a word visible through two disjoint ancestor clips. */
    private static void disjointClips(List<Result> results, boolean touching) throws Exception {
        Label ghost = row("disjoint clips ghost"), word = row("unique visible fallback below disjoint clips");
        ghost.setManaged(false); ghost.resizeRelocate(16, touching ? 430 : 420, 320, ROW);
        word.setManaged(false); word.resizeRelocate(16, 500, 320, ROW);
        var inner = new javafx.scene.layout.Pane(ghost);
        inner.setManaged(false); inner.resizeRelocate(0, 0, 380, 1200);
        inner.setClip(new javafx.scene.shape.Rectangle(0, touching ? 430 : 440, 380, 32));
        var outer = new javafx.scene.layout.Pane(inner);
        outer.setManaged(false); outer.resizeRelocate(0, 0, 380, 1200);
        outer.setClip(new javafx.scene.shape.Rectangle(0, 400, 380, 30));
        var content = new javafx.scene.layout.Pane(outer, word);
        content.setMinHeight(1200); content.setPrefHeight(1200); content.setMaxHeight(1200);
        content.setPrefWidth(380);
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setStyle("-fx-padding: 0;");
        StackPane root = new StackPane(pane);
        Scene scene = new Scene(root, 400, 256);
        try {
            benchmarkPasses(root);
            pane.setVvalue(400 / Kept.Places.run(pane));
            benchmarkPasses(root);
            var viewport = pane.lookup(".viewport");
            var window = viewport.localToScene(viewport.getLayoutBounds());
            var ghostBefore = ghost.localToScene(ghost.getLayoutBounds());
            var wordBefore = word.localToScene(word.getLayoutBounds());
            var innerBefore = inner.localToScene(inner.getClip().getBoundsInParent());
            var outerBefore = outer.localToScene(outer.getClip().getBoundsInParent());
            double before = wordBefore.getMinY() - window.getMinY();
            boolean premise = content.getHeight() == 1200 && pane.getViewportBounds().getHeight() == 256
                    && Math.abs(px(pane) - 400) < .5 && ghost.getLayoutY() == (touching ? 430 : 420)
                    && window.contains(ghostBefore) && window.contains(wordBefore)
                    && (touching ? outerBefore.getMaxY() == innerBefore.getMinY() && ghostBefore.getMinY() == innerBefore.getMinY()
                                    && ghostBefore.getMaxY() == innerBefore.getMaxY() && outerBefore.getMinY() < ghostBefore.getMinY()
                                    && Math.min(innerBefore.getMaxX(), outerBefore.getMaxX()) > Math.max(innerBefore.getMinX(), outerBefore.getMinX())
                                 : innerBefore.intersects(ghostBefore) && outerBefore.intersects(ghostBefore)
                                    && outerBefore.getMaxY() < innerBefore.getMinY());
            results.add(new Result("the " + (touching ? "touching" : "disjoint") + " ancestor clips leave no positive common area", premise));
            var reading = ham.citybuildersim.KeptScrollReading.take(pane);
            var band = FrameBench.wordsAtTop(pane);
            Kept.Places hold = Kept.Places.of(pane, null);
            outer.setLayoutY(ROW); // Ghost and both mutually exclusive clips move; the visible fallback does not.
            boolean accepted = hold.hold(scene);
            benchmarkPasses(root);
            var afterWindow = viewport.localToScene(viewport.getLayoutBounds());
            var ghostAfter = ghost.localToScene(ghost.getLayoutBounds());
            var wordAfter = word.localToScene(word.getLayoutBounds());
            var innerAfter = inner.localToScene(inner.getClip().getBoundsInParent());
            var outerAfter = outer.localToScene(outer.getClip().getBoundsInParent());
            boolean changed = content.getHeight() == 1200 && outer.getLayoutY() == ROW && word.getLayoutY() == 500
                    && (touching ? outerAfter.getMaxY() == innerAfter.getMinY() && ghostAfter.getMinY() == innerAfter.getMinY()
                                    && ghostAfter.getMaxY() == innerAfter.getMaxY()
                                 : innerAfter.intersects(ghostAfter) && outerAfter.intersects(ghostAfter)
                                    && outerAfter.getMaxY() < innerAfter.getMinY())
                    && afterWindow.contains(wordAfter);
            results.add(new Result((touching ? "word 430..462 meets clips 400..430 and 430..462 only on an edge"
                                            : "word 420..452 separately meets clips 400..430 and 440..472")
                    + ": their empty common area cannot move the visible fallback",
                    premise && changed && accepted && Math.abs(px(pane) - 400) < .5
                    && Math.abs(wordAfter.getMinY() - afterWindow.getMinY() - before) < .5));
            String witness = reading.witness(pane);
            results.add(new Result("the independent reading rejects the disjoint-clips ghost and names the visible fallback: " + witness,
                    premise && changed && witness != null && witness.contains("'unique visible fallback below disjoint clips'")
                    && Math.abs(reading.expected(pane) - 400) < .5 && reading.lost(pane, .5) == null));
            results.add(new Result("the frame word band rejects the " + (touching ? "touching" : "disjoint") + " clips ghost and measures zero growth below its fallback",
                    premise && changed && band != null && Math.abs(FrameBench.under(pane, band)) < .5));
            Kept.Places.letGo();
            pane.setVvalue((400 + ROW) / Kept.Places.run(pane));
            benchmarkPasses(root);
            results.add(new Result("the independent reading rejects a forced 32 px slide toward the disjoint-clips ghost",
                    premise && changed && Math.abs(px(pane) - 400 - ROW) < .5 && reading.lost(pane, .5) != null));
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
