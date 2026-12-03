package ham.citybuildersim.ui;

import java.util.List;
import java.util.function.DoubleFunction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A waterfall of many steps in the panel's width (UX12): one row a step - its name, its bar standing where the running total was before
 * it and reaching where it is after, its figure - on one scale down the page, the totals from the zero line.
 *
 * <p>WHY. Pieces.waterfall() stands its steps side by side: fourteen of them in 494 px are 35 px each, their names broken mid-word and
 * their figures over each other. Beside it, from the same {@link Pieces.Step}s; the columns stay where a page has the width or the
 * steps are few.
 */
final class WalkRows {

    /** What a step's name has, what its bar has, and the least a bar is drawn (px); the figure has what is left of the card. */
    static final double NAME = 168, BAR = 210, LEAST = 2;

    private static final double GAP = 8, HEIGHT = 12;

    private WalkRows() { }

    /** The steps, one under the other; each a scope keyed by its name, so one that comes or goes shifts no other. */
    static VBox rows(List<Pieces.Step> steps, DoubleFunction<String> figure) {
        double run = 0, low = 0, high = 0;
        double[] from = new double[steps.size()], to = new double[steps.size()];
        for (int i = 0; i < from.length; i++) {
            Pieces.Step s = steps.get(i);
            double a = Double.isFinite(s.amount()) ? s.amount() : 0;
            from[i] = s.total() ? 0 : run;
            to[i] = s.total() ? a : run + a;
            run = to[i];
            low = Math.min(low, Math.min(from[i], to[i]));
            high = Math.max(high, Math.max(from[i], to[i]));
        }
        // KPZ1: a walk that never goes below zero has its zero line at the bar's edge, +0.0: -low * scale is -0.0 when low is +0.0, and an
        // axis kept from a walk below zero takes the -0.0 where one built new keeps its +0.0 (0.0 == -0.0), so the two pages part.
        double scale = high - low > 0 ? BAR / (high - low) : 0, zero = low < 0 ? -low * scale : 0;
        VBox rows = Kept.column(4);
        for (int i = 0; i < from.length; i++) {
            Pieces.Step s = steps.get(i);
            double left = (Math.min(from[i], to[i]) - low) * scale, wide = Math.abs(to[i] - from[i]) * scale;
            rows.getChildren().add(Kept.scope(s.name(), () -> row(s, left, wide, zero, figure)));
        }
        return rows;
    }

    private static HBox row(Pieces.Step s, double left, double wide, double zero, DoubleFunction<String> figure) {
        Label name = Kept.label(s.name());
        name.setStyle(Palette.words(Palette.SIZE_LABEL, s.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        fixed(name, NAME);
        HBox bar = Kept.row(0);
        boolean parted = s.parts() != null && !s.parts().isEmpty();
        double sum = 0;
        if (parted) for (Pieces.Slice p : s.parts()) sum += Math.abs(p.amount());
        double drawn = Math.max(LEAST, wide);
        if (!parted || !(sum > 0)) {
            bar.getChildren().add(Kept.scope("bar", () -> piece(drawn, s.colour())));
        } else {
            double all = sum;
            for (Pieces.Slice p : s.parts()) {
                if (Math.abs(p.amount()) > 0) bar.getChildren().add(Kept.scope(p.name(), () -> piece(drawn * Math.abs(p.amount()) / all, p.colour())));
            }
        }
        Pieces.pad(bar, new Insets(0, 0, 0, Math.min(left, BAR - drawn)));
        bar.setAlignment(Pos.CENTER_LEFT);
        Region axis = Kept.region();
        fixed(axis, 1);
        axis.setMinHeight(HEIGHT + 4);
        axis.setStyle("-fx-background-color: " + Palette.EDGE + ";");
        axis.setTranslateX(Math.min(zero, BAR - 1));
        StackPane track = Kept.stack(axis, bar);
        track.setAlignment(Pos.CENTER_LEFT);
        fixed(track, BAR);
        Label said = Kept.label(figure.apply(s.amount()));
        said.setStyle(Palette.figure(Palette.SIZE_LABEL, s.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        said.setMinWidth(Region.USE_PREF_SIZE);
        said.setMaxWidth(Double.MAX_VALUE);
        said.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(said, javafx.scene.layout.Priority.ALWAYS);
        HBox row = Kept.row(GAP, name, track, said);
        row.setAlignment(Pos.CENTER_LEFT);
        Kept.tip(row, tip(s, parted, figure), 200);
        if (s.go() != null) {
            Node anchor = track;
            Kept.give(row.cursorProperty(), Cursor.HAND);
            Kept.give(row.onMouseClickedProperty(), e -> s.go().accept(anchor));
        } else {
            Kept.give(row.cursorProperty(), null);
            Kept.give(row.onMouseClickedProperty(), null);
        }
        return row;
    }

    /** What the column's bars say on hover, said once for the row: the step's own words, or its name and figure, and the parts it is made of. */
    private static String tip(Pieces.Step s, boolean parted, DoubleFunction<String> figure) {
        StringBuilder t = new StringBuilder(s.name()).append(' ').append(figure.apply(s.amount()));
        if (parted) for (Pieces.Slice p : s.parts()) t.append('\n').append(p.name()).append(' ').append(figure.apply(p.amount()));
        if (s.tip() != null) t.append("\n\n").append(s.tip());
        return t.toString();
    }

    private static Region piece(double wide, String colour) {
        Region r = Kept.region();
        fixed(r, wide);
        r.setMinHeight(HEIGHT);
        r.setPrefHeight(HEIGHT);
        r.setMaxHeight(HEIGHT);
        r.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
        return r;
    }

    private static void fixed(Region r, double wide) {
        r.setMinWidth(wide);
        r.setPrefWidth(wide);
        r.setMaxWidth(wide);
    }
}
