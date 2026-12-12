package ham.citybuildersim.ui;

import java.util.List;
import javafx.scene.layout.Pane;

/**
 * The tiles, side by side: equal shares of the row, except that a tile
 * never gets less than its least width - its figure until 0.7.24, the
 * widest of its label, its figure and its shortest change line since
 * (HeadlineTile) - and the rest share what is left. An HBox gives its
 * spare room equally from each child's preferred width, which leaves
 * tiles of five different widths; this is the mockups' "flex: 1 1 0"
 * with a floor. Its own file since UX2 (a class inside UserInterface
 * from 0.7.24 until then), with HeadlineTile, so the window's class did not
 * grow with the strip.
 *
 * Since UX2 the floor is a tile's width with its shortest line beside
 * the figure (HeadlineTile.lined()) while every tile can have it; in a
 * row too narrow for that (the laptop's 1,536 window, the right block
 * holding Building and Menu) each tile starts from its label and figure
 * alone (its least width), the lines are given to the tiles whose line
 * costs least first, as far as the room goes, and what is left is
 * shared. A line that does not fit is left out, its words in the
 * tooltip; the strip never runs off the window.
 *
 * A figure with a shorter wording (Headline.shorter, TOUR1) is measured by
 * the shorter; its tile takes the room for its longer, with its shortest
 * line, only where the row holds it and no other tile then has less than
 * its longest line needs or than it had: the longer figure is spare room's.
 */
final class HeadlineRow extends Pane {
    private double gap;
    HeadlineRow() { }
    HeadlineRow(double gap) { this.gap = gap; }

    /** The gap between the tiles, set at every draw: the layout is asked for only when it moved. */
    void setGap(double gap) {
        if (this.gap == gap) return;
        this.gap = gap;
        requestLayout();
    }

    @Override protected double computeMinWidth(double height) {
        double sum = 0;
        for (javafx.scene.Node n : getManagedChildren()) sum += n.minWidth(-1);
        return snappedLeftInset() + sum + gap * Math.max(0, getManagedChildren().size() - 1) + snappedRightInset();
    }

    @Override protected double computePrefWidth(double height) {
        double sum = 0;
        for (javafx.scene.Node n : getManagedChildren()) sum += n.prefWidth(-1);
        return snappedLeftInset() + sum + gap * Math.max(0, getManagedChildren().size() - 1) + snappedRightInset();
    }

    @Override protected double computePrefHeight(double width) {
        double tall = 0;
        for (javafx.scene.Node n : getManagedChildren()) tall = Math.max(tall, n.prefHeight(-1));
        return snappedTopInset() + tall + snappedBottomInset();
    }

    @Override protected void layoutChildren() {
        List<javafx.scene.Node> tiles = getManagedChildren();
        int n = tiles.size();
        if (n == 0) return;
        double x = snappedLeftInset(), y = snappedTopInset();
        double room = getWidth() - x - snappedRightInset() - gap * (n - 1);
        double h = getHeight() - y - snappedBottomInset();
        double[] bare = new double[n], lined = new double[n];
        double allLined = 0;
        for (int i = 0; i < n; i++) {
            javafx.scene.Node t = tiles.get(i);
            bare[i] = t.minWidth(-1);
            lined[i] = t instanceof HeadlineTile ht ? Math.max(bare[i], ht.lined()) : bare[i];
            allLined += lined[i];
        }
        double[] width;
        if (room >= allLined) {
            width = floored(room, lined);
            // The longer figures' floors, where they cost no other tile its longest line or any of the width it had (TOUR1).
            double[] longer = new double[n];
            double allLonger = 0;
            boolean any = false;
            for (int i = 0; i < n; i++) {
                longer[i] = tiles.get(i) instanceof HeadlineTile ht ? Math.max(lined[i], ht.linedLonger()) : lined[i];
                any |= longer[i] > lined[i] + .5;
                allLonger += longer[i];
            }
            if (any && room >= allLonger) {
                double[] wide = floored(room, longer);
                boolean spare = true;
                for (int i = 0; i < n; i++) {
                    if (longer[i] <= lined[i] + .5 && wide[i] < Math.min(width[i], tiles.get(i).prefWidth(-1)) - .5) spare = false;
                }
                if (spare) width = wide;
            }
        } else {
            width = new double[n];
            // Too narrow for every line: each tile its label and figure, the lines to the cheapest first, the rest shared.
            double spare = room;
            for (int i = 0; i < n; i++) { width[i] = bare[i]; spare -= bare[i]; }
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) order[i] = i;
            java.util.Arrays.sort(order, (a, b) -> Double.compare(lined[a] - bare[a], lined[b] - bare[b]));
            for (int i : order) {
                double raise = lined[i] - bare[i];
                if (raise > spare) break;
                width[i] = lined[i];
                spare -= raise;
            }
            if (spare > 0) for (int i = 0; i < n; i++) width[i] += spare / n;
        }
        for (int i = 0; i < n; i++) {
            tiles.get(i).resizeRelocate(snapPositionX(x), y, snapSizeX(width[i]), h);
            x += width[i] + gap;
        }
    }

    /** Floors first: any tile whose floor is more than an equal share takes it, and the others share the rest. */
    private static double[] floored(double room, double[] floor) {
        int n = floor.length;
        double[] width = new double[n];
        boolean[] fixed = new boolean[n];
        boolean changed = true;
        while (changed) {
            changed = false;
            double left = room;
            int free = 0;
            for (int i = 0; i < n; i++) { if (fixed[i]) left -= width[i]; else free++; }
            double share = free == 0 ? 0 : left / free;
            for (int i = 0; i < n; i++) {
                if (fixed[i]) continue;
                if (floor[i] > share) { width[i] = floor[i]; fixed[i] = true; changed = true; }
                else width[i] = share;
            }
        }
        return width;
    }
}
