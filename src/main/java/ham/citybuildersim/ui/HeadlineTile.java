package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.ui.Palette.Fonts;
import ham.citybuildersim.ui.UserInterface.Headline;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import static ham.citybuildersim.ui.UserInterface.TILE_CHANGE;
import static ham.citybuildersim.ui.UserInterface.TILE_FIGURE;
import static ham.citybuildersim.ui.UserInterface.TILE_GAP;
import static ham.citybuildersim.ui.UserInterface.TILE_LABEL;

/**
 * One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its
 * area's colour on the top row with its (i), and under it the figure with its change line beside it, the longest of its
 * wordings that fits, or none. Its least width is the wider of its label and its figure, which are never cut; lined() is its
 * width with the shortest wording beside the figure, which HeadlineRow gives every tile while the row has the room for all.
 * A figure with a shorter wording (Headline.shorter, TOUR1: the first rate's "first rate in ~37 months" and "in ~37 months")
 * is measured by its shorter, and the longer is drawn only where it stands with the shortest line beside it: the longer
 * takes no tile's line, and no window's strip is wider for it.
 *
 * WHY its own file (UX2): a class inside UserInterface from UP2 until then; the strip's two rows and the line that yields
 * grew it, and the window's class was not to grow with the frame.
 */
final class HeadlineTile extends Region {

    /** The strip's six figures, the treasury's block among them: what an alert can be about (UX23). */
    enum Tile { TREASURY, POPULATION, GDP, INFLATION, OUT_OF_WORK, POLICY_RATE }

    /**
     * Which tile each kind of alert is about, the one place it is said: the figure the tile prints is the figure the alert's line is about
     * (the treasury's month for its cash, the budget and the government's wealth; the year's output; the year's prices and what is
     * believed of the bank; the people out of work; the rate the city borrows at and the currency's price). A kind not here is
     * about no figure of the strip.
     */
    static final Map<Alerts.Kind, Tile> ABOUT = Collections.unmodifiableMap(new EnumMap<>(Map.ofEntries(
            Map.entry(Alerts.Kind.TREASURY, Tile.TREASURY), Map.entry(Alerts.Kind.BUDGET, Tile.TREASURY), Map.entry(Alerts.Kind.WEALTH, Tile.TREASURY),
            Map.entry(Alerts.Kind.POPULATION, Tile.POPULATION),
            Map.entry(Alerts.Kind.OUTPUT, Tile.GDP),
            Map.entry(Alerts.Kind.PRICES, Tile.INFLATION), Map.entry(Alerts.Kind.DEFLATION, Tile.INFLATION),
            Map.entry(Alerts.Kind.OUT_OF_WORK, Tile.OUT_OF_WORK),
            Map.entry(Alerts.Kind.BORROWING, Tile.POLICY_RATE), Map.entry(Alerts.Kind.MONEY_LEAVING, Tile.POLICY_RATE))));

    /** The key a tile's (or the treasury block's) foot colour is kept under in its properties, "" for none: what a check reads. */
    static final String FOOT = "alert.foot";

    /** The foot under a tile: red where an alert on the row is about it and any of them is red, amber where only ambers are, "" where none is open (a put-away alert is not on the row). */
    static String footOf(Alerts.View view, Tile tile) {
        String foot = "";
        if (view != null) {
            for (Alerts.Alert a : view.row()) {
                if (ABOUT.get(a.kind()) != tile) continue;
                if (a.isBad()) return Palette.BAD;
                foot = Palette.WARN;
            }
        }
        return foot;
    }

    /** The word an open alert gives the treasury's line ("idle cash", "broke"): the first alert about it on the row (red before amber), its title's state where it has one, else the kind's own; "" for a tile that has none or no alert. */
    static String stateOf(Alerts.View view, Tile tile) {
        if (view == null || tile != Tile.TREASURY) return "";
        for (Alerts.Alert a : view.row()) {
            if (ABOUT.get(a.kind()) != tile) continue;
            int colon = a.title().indexOf(": ");
            return switch (a.kind()) {
                case WEALTH -> colon > 0 ? a.title().substring(colon + 2).toLowerCase() : "wealth";
                case TREASURY -> "low";
                default -> "in deficit";
            };
        }
        return "";
    }

    /** A border's four sides for a tile's colour with a foot under it: top, right, bottom, left. */
    static String edge(String side, String foot) {
        return foot.isEmpty() ? side : side + " " + side + " " + foot + " " + side;
    }

    private final Label label = new Label();
    private final HBox labelRow = new HBox(4, label);
    private final Label figure = new Label();
    /** The figure's shorter wording, drawn in its place where the tile has not the room for the longer (Headline.shorter). */
    private final Label shorter = new Label();
    private final List<Label> changes = new ArrayList<>();
    /** The (i) in the label's row, or null for a tile with none. */
    private javafx.scene.Node info;

    /**
     * A tile's parts, made once (UP2): the picture is told its figures by set() at every draw, as the
     * People page's Mirror is, and its parts are its own (made with new, never through Kept).
     */
    HeadlineTile() {
        label.setMinWidth(Region.USE_PREF_SIZE);
        labelRow.setAlignment(Pos.CENTER_LEFT);
        labelRow.setMinWidth(Region.USE_PREF_SIZE);
        // The figure is the one thing a tile never cuts.
        figure.setMinWidth(Region.USE_PREF_SIZE);
        shorter.setMinWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(labelRow, figure, shorter);
    }

    /**
     * The tile told what it shows: its label, figure and change wordings set (a label whose words
     * are the same is not laid out again), the (i) put in or taken out of the label's row. Layout is
     * asked for by the parts that moved and by nothing else.
     *
     * @param more the tile's (i), made by the caller through Kept, or null
     */
    void set(Headline t, javafx.scene.Node more) {
        label.setText(t.label());
        label.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + TILE_LABEL + "px;"
                + " -fx-text-fill: " + t.area() + ";");
        if (more != info) {
            if (info != null) labelRow.getChildren().remove(info);
            if (more != null) labelRow.getChildren().add(more);
            info = more;
        }
        figure.setText(t.value());
        figure.setStyle(Fonts.monoSemiBold() + " -fx-font-size: " + TILE_FIGURE + "px;"
                + " -fx-text-fill: " + t.valueTone() + ";");
        shorter.setText(t.shorter());
        shorter.setStyle(figure.getStyle());
        String[] wordings = t.change();
        while (changes.size() < wordings.length) {
            Label c = new Label();
            c.setMinWidth(Region.USE_PREF_SIZE);
            changes.add(c);
            getChildren().add(c);
        }
        while (changes.size() > wordings.length) getChildren().remove(changes.remove(changes.size() - 1));
        for (int i = 0; i < wordings.length; i++) {
            Label c = changes.get(i);
            c.setText(wordings[i]);
            c.setStyle("-fx-font-size: " + TILE_CHANGE + "px; -fx-text-fill: " + t.changeTone() + ";");
        }
    }

    private double shortest() {
        double least = 0;
        for (int i = 0; i < changes.size(); i++) {
            double wide = changes.get(i).prefWidth(-1);
            least = i == 0 ? wide : Math.min(least, wide);
        }
        return least;
    }

    /** The room the change line takes beside the figure: its gap and its width, none for a tile with no line. */
    private double beside(double wide) {
        return changes.isEmpty() ? 0 : TILE_GAP + wide;
    }

    private double changeHeight() {
        return changes.isEmpty() ? 0 : changes.get(0).prefHeight(-1);
    }

    /** The least width: the label and the figure, which are never cut (the line beside the figure is left out first). */
    @Override protected double computeMinWidth(double height) {
        return snappedLeftInset() + Math.max(labelRow.prefWidth(-1), least()) + snappedRightInset();
    }

    /** The figure's width as the tile is measured: its shorter wording's where it has one. */
    private double least() {
        return Math.min(figure.prefWidth(-1), shorter.prefWidth(-1));
    }

    /** The width with the figure's longer wording and its shortest line beside it: lined() for a tile whose figure has one wording. */
    double linedLonger() {
        return snappedLeftInset() + Math.max(labelRow.prefWidth(-1), figure.prefWidth(-1) + beside(shortest())) + snappedRightInset();
    }

    /** Whether the figure's longer wording is drawn in a width: where it stands with the shortest line beside it, or it is the only wording. */
    private boolean whole(double w) {
        return figure.getText().equals(shorter.getText()) || figure.prefWidth(-1) + beside(shortest()) <= w + .5;
    }

    /** The width with its shortest line beside the figure: what HeadlineRow gives every tile when the row has the room. */
    double lined() {
        return snappedLeftInset() + Math.max(labelRow.prefWidth(-1), least() + beside(shortest()))
                + snappedRightInset();
    }

    @Override protected double computePrefWidth(double height) {
        double longest = changes.isEmpty() ? 0 : changes.get(0).prefWidth(-1);
        return snappedLeftInset() + Math.max(labelRow.prefWidth(-1), figure.prefWidth(-1) + beside(longest))
                + snappedRightInset();
    }

    @Override protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override protected double computePrefHeight(double width) {
        return snappedTopInset() + labelRow.prefHeight(-1) + Math.max(figure.prefHeight(-1), changeHeight())
                + snappedBottomInset();
    }

    @Override protected void layoutChildren() {
        double x = snappedLeftInset(), y = snappedTopInset();
        double w = getWidth() - x - snappedRightInset();
        double top = labelRow.prefHeight(-1);
        labelRow.resizeRelocate(x, y, labelRow.prefWidth(-1), top);
        // The figure's longer wording where it stands with the shortest line beside it, else its shorter in its place (TOUR1).
        boolean longer = whole(w);
        Label drawn = longer ? figure : shorter, hidden = longer ? shorter : figure;
        Kept.give(drawn.visibleProperty(), true);
        Kept.give(hidden.visibleProperty(), false);
        double fw = drawn.prefWidth(-1), fh = drawn.prefHeight(-1);
        drawn.resizeRelocate(x, y + top, fw, fh);
        hidden.resizeRelocate(0, 0, 0, 0);
        // The longest wording that fits beside the figure; none if none does (UX2: the shortest, cut, until then), its words in the tooltip.
        double room = w - fw - TILE_GAP;
        Label shown = null;
        for (Label c : changes) {
            if (c.prefWidth(-1) <= room + .5) { shown = c; break; }
        }
        for (Label c : changes) {
            Kept.give(c.visibleProperty(), c == shown);
            // Its foot on the figure's: the two read as one line.
            if (c == shown) c.resizeRelocate(snapPositionX(x + fw + TILE_GAP), snapPositionY(y + top + fh - c.prefHeight(-1) - 1),
                    Math.max(room, c.prefWidth(-1)), c.prefHeight(-1));
            // FB2 (KS1-UI): a wording not shown stands where a tile built new leaves it - at the corner, no size - not where it was last
            // laid out: a wording shown last month and hidden this one kept its 145 x 14 at (11, 44), and the kept header was not the new one's
            // in 18 states of KeptCheck's section 98 (the RATE tile's "D$1,000,000,000.00 per US$" at the rate's ceiling).
            else c.resizeRelocate(0, 0, 0, 0);
        }
    }
}
