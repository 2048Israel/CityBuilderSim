package ham.citybuildersim.ui;

import ham.citybuildersim.FirstGoal;
import ham.citybuildersim.WorldMeasures;
import ham.citybuildersim.ui.Palette.Fonts;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The city's first goal on the map (FG1, Jerus 2026-12-11): a card under the needs sidebar, its width, naming the next
 * city region of the Rankings to pass in people - "NEXT TO PASS · Hobart · 60,001 people" - with a bar of how far the
 * city is to it and the city's own people beside the bar; once the city passes it, the next one up. A click opens the
 * Rankings on people with that region open.
 *
 * <p>WHY. A new player at thirty minutes cannot tell whether the city is doing well. The words of the first hour are
 * TOUR1's (FirstHour: the advice box, the tour, the header's labels), so the goal stands beside them, in a card of its own
 * and in no text of theirs: under NEEDS, at the window's right edge, where it is in sight on the map and beside a page in
 * the panel. Under the wide sheet, on the menu and in cinematic mode it is away, as the bar's words are. Nothing is worked
 * out here: the goal, its words and its hover are FirstGoal's.
 */
final class GoalCard {

    /** The gap between the needs sidebar's foot and the card. */
    static final double GAP = 8;

    /** The bar's height: how far the city is to the region. */
    static final double BAR = 3;

    /** The card's padding either side: the room its words have is NeedsBar.WIDTH less both. */
    static final double SIDE_LEFT = 12, SIDE_RIGHT = 10;

    private final UserInterface ui;

    /** The card: its head, the region's name, its people, the bar and the city's own people; at the stage's top right, under the needs sidebar. */
    final VBox box = new VBox();

    private final Kept.Pool pool = new Kept.Pool();

    /** The goal as it was last read, for the click and the checks; null before the first draw. */
    private FirstGoal.Goal goal;

    /** A fixture's goal drawn in place of the city's (NeedsBarCheck 10: every region's words in the card), null for the city's own. */
    private FirstGoal.Goal goalAs;

    /** The labels as they were last drawn, for the checks: the head, the name, the figure and the city's own. */
    Label head, name, figure, yours;

    /** The bar's fill as it was last drawn, for the checks. */
    Region fill;

    GoalCard(UserInterface ui, NeedsBar needs, Region zoom) {
        this.ui = ui;
        box.setMinSize(0, 0);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPrefWidth(NeedsBar.WIDTH);
        StackPane.setAlignment(box, Pos.TOP_RIGHT);
        // Fit both right-aligned cards above the zoom on a short screen. Their layout bounds
        // stay at natural size, so a resize back up always restores the full labels.
        var fit = javafx.beans.binding.Bindings.createDoubleBinding(() -> {
            double room = zoom.getLayoutY() - needs.box.getLayoutY() - GAP;
            double height = needs.box.getHeight() + (box.isManaged() ? GAP + box.getHeight() : 0);
            return zoom.isManaged() && room > 0 && room < height ? room / height : 1.0;
        }, zoom.layoutYProperty(), zoom.managedProperty(), needs.box.layoutYProperty(), needs.box.heightProperty(),
                box.heightProperty(), box.managedProperty());
        for (VBox card : java.util.List.of(needs.box, box)) {
            var scale = new javafx.scene.transform.Scale();
            scale.pivotXProperty().bind(card.widthProperty());
            scale.xProperty().bind(fit);
            scale.yProperty().bind(fit);
            card.getTransforms().add(scale);
        }
        box.translateYProperty().bind(needs.box.heightProperty().multiply(fit).add(GAP));
        box.setVisible(false);
        box.setId(ham.citybuildersim.FirstHour.GOAL_CONTROL);      // the card the tour's last card points at (TOUR2)
        box.boundsInParentProperty().addListener(keyMoved);
    }

    /**
     * The map's key, watched (MapView.legendNode()): it stands at the ground's foot left of the zoom, and at 1536x864 its top
     * reaches up into the card's place. While it is out over that place the card stands aside - managed still, so it is laid
     * where it would be - and it is back once the key folds or no longer reaches it.
     */
    private javafx.scene.Node key;

    /** Whether the frame wants the card (place()'s `shown`), and whether the key now covers its place. */
    private boolean wanted, covered;

    private final javafx.beans.InvalidationListener keyMoved = o -> cover();

    /**
     * The card for the frame as it is laid now, with every redraw, straight after the needs sidebar's place(): shown where
     * the bar is shown with its words, read and drawn then, at the bar's own margin.
     *
     * @param map   the map the frame laid, or null: its key is watched
     * @param needs the needs sidebar, placed this redraw
     * @param shown whether the bar stands whole: a city in sight, not the menu, not cinematic, not under the wide sheet
     */
    void place(MapView map, NeedsBar needs, boolean shown) {
        watch(map == null ? null : map.legendNode());
        wanted = shown;
        Kept.give(box.managedProperty(), shown);
        if (shown) {
            Insets margin = StackPane.getMargin(needs.box);
            if (margin != null && !margin.equals(StackPane.getMargin(box))) StackPane.setMargin(box, margin);
            goal = goalAs != null ? goalAs : FirstGoal.of(ui.game);
            Kept.draw(pool, this::draw);
        }
        cover();
    }

    private void watch(javafx.scene.Node k) {
        if (k == key) return;
        if (key != null) {
            key.visibleProperty().removeListener(keyMoved);
            key.boundsInParentProperty().removeListener(keyMoved);
        }
        key = k;
        if (key != null) {
            key.visibleProperty().addListener(keyMoved);
            key.boundsInParentProperty().addListener(keyMoved);
        }
    }

    /**
     * The card shown where the frame wants it and the key does not cover its place. Both places are read through
     * boundsInParent, which makes the properties valid again: an invalidation listener hears only a valid property go
     * stale, so a reading that bypassed them (localToScene of the layout bounds) heard the first move and no other.
     */
    private void cover() {
        javafx.geometry.Bounds keyAt = key == null ? null : key.getBoundsInParent(), at = box.getBoundsInParent();
        covered = key != null && key.isVisible() && key.getParent() != null && box.getParent() != null
                && key.getScene() != null && key.getScene() == box.getScene()
                && key.getParent().localToScene(keyAt).intersects(box.getParent().localToScene(at));
        boolean show = wanted && !covered;
        if (box.isVisible() != show) box.setVisible(show);
    }

    /** Whether the map's key covers the card's place now, so it stands aside (for the checks). */
    boolean covered() { return covered; }

    private void draw() {
        double room = NeedsBar.WIDTH - SIDE_LEFT - SIDE_RIGHT;
        boolean top = goal.pastTheTop();
        VBox card = Kept.scope("card", () -> {
            head = Kept.label(top ? FirstGoal.HEAD_TOP : FirstGoal.HEAD);
            head.setStyle(Fonts.sansSemiBold() + " -fx-font-size: 9.5px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
            head.setMinHeight(16);
            name = Kept.label(FirstGoal.name(goal));
            name.setStyle(Palette.words(11, Palette.TEXT_HEAD));
            name.setWrapText(true);
            name.setMaxWidth(room);
            figure = Kept.label(FirstGoal.figure(goal));
            figure.setStyle("-fx-font-family: " + Fonts.mono() + "; -fx-font-size: " + NeedsBar.FIGURE + "px; -fx-text-fill: " + Palette.PEOPLE + ";");
            figure.setWrapText(true);
            figure.setMaxWidth(room);
            Region track = Kept.region();
            track.setMinSize(room, BAR);
            track.setPrefSize(room, BAR);
            track.setMaxSize(room, BAR);
            track.setStyle("-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 2;");
            fill = Kept.region();
            double w = Math.round(room * goal.share());
            fill.setMinSize(w, BAR);
            fill.setPrefSize(w, BAR);
            fill.setMaxSize(w, BAR);
            fill.setStyle("-fx-background-color: " + Palette.PEOPLE + "; -fx-background-radius: 2;");
            StackPane bar = Kept.stack(track, fill);
            bar.setAlignment(Pos.CENTER_LEFT);
            bar.setMaxWidth(room);
            Insets around = new Insets(5, 0, 3, 0);
            if (!around.equals(VBox.getMargin(bar))) VBox.setMargin(bar, around);
            yours = Kept.label(FirstGoal.yours(goal));
            yours.setStyle("-fx-font-family: " + Fonts.mono() + "; -fx-font-size: " + NeedsBar.FIGURE + "px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
            VBox v = Kept.column(0, head, name, figure, bar, yours);
            v.setAlignment(Pos.TOP_LEFT);
            v.setStyle("-fx-cursor: hand; -fx-padding: 8 " + SIDE_RIGHT + " 9 " + SIDE_LEFT + "; -fx-background-color: rgba(16,25,36,0.93);"
                    + " -fx-background-radius: 10; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 10;");
            v.setPrefWidth(NeedsBar.WIDTH);
            return v;
        });
        Kept.tip(card, FirstGoal.tip(WorldMeasures.load(), goal), 300);
        Kept.give(card.onMouseClickedProperty(), e -> open());
        Kept.set(box.getChildren(), List.of(card));
    }

    /** The click: the Rankings on people, with the region to pass open (past the top, the largest). */
    void open() {
        FirstGoal.Rung r = goal == null ? null : goal.pastTheTop() ? goal.top() : goal.next();
        ui.frame.leaveMapTools();
        ui.rankingsScreen.openOn(FirstGoal.MEASURE, r == null ? null : r.place().id());
    }

    /** The goal as it was last drawn, for the checks. */
    FirstGoal.Goal goal() { return goal; }

    /**
     * A fixture's goal in place of the city's (NeedsBench.goalAs()), drawn in the card at once where it stands, the rest of
     * the window untouched (NeedsBarCheck 10 walks all 63 goals); null for the city's own again from the next place().
     */
    void goalAs(FirstGoal.Goal g) {
        goalAs = g;
        if (g != null && wanted) {
            goal = g;
            Kept.draw(pool, this::draw);
        }
    }
}
