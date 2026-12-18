package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.CareType;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.EducationType;
import ham.citybuildersim.FirstGoal;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;

/**
 * The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the
 * sidebar's rows as they are drawn, and the other screens' rings of the same needs.
 *
 * <p>WHY. NeedsBar, BuildScreen and ServicesScreen are the interface's own; the harness is the model's package.
 */
public final class NeedsBench {

    private final FrameBench f;

    public NeedsBench(FrameBench window) { this.f = window; }

    public static double barWidth() { return NeedsBar.WIDTH; }
    public static double off() { return NeedsBar.OFF; }
    public static double ringSide() { return NeedsBar.RING; }

    /** A verdict's colour as a ring is stroked with it. */
    public static String colour(int level) { return Color.web(BuildScreen.verdict(level)).toString(); }

    /* ----- the bar ----- */

    /** One circle as it is drawn: its row's node, the row's and the ring's boxes in the scene, how much of the ring is drawn, its colour, its word, its figure and its hover, and whether either of them is cut. */
    public record Drawn(CityNeeds.Circle circle, int node, double[] row, double[] ring, double arc, String colour,
                        String word, String figure, String tip, boolean cut) { }

    /** The sidebar's box in the scene, or null while it is not shown. */
    public double[] bar() throws Exception { return f.read(() -> FrameBench.box(f.ui.frame.needs.box)); }

    /** The circles it was last drawn from. */
    public List<CityNeeds.Ring> rings() throws Exception { return f.read(() -> List.copyOf(f.ui.frame.needs.rings())); }

    /** The circle lit, or null. */
    public CityNeeds.Circle lit() throws Exception { return f.read(() -> f.ui.frame.needs.lit()); }

    /** The circles drawn lit: their row's ground and the bar at its edge. */
    public List<CityNeeds.Circle> drawnLit() throws Exception {
        return f.read(() -> {
            List<CityNeeds.Circle> out = new ArrayList<>();
            f.ui.frame.needs.rows.forEach((c, row) -> {
                if (row.getStyle().contains(Palette.CONTROL) && row.getStyle().contains(Palette.ACCENT)) out.add(c);
            });
            return out;
        });
    }

    /** The rows as drawn, in the bar's order. */
    public List<Drawn> drawn() throws Exception {
        return f.read(() -> {
            List<Drawn> out = new ArrayList<>();
            NeedsBar bar = f.ui.frame.needs;
            for (CityNeeds.Circle c : CityNeeds.Circle.values()) {
                Region row = bar.rows.get(c);
                if (row == null || !bar.box.getChildren().contains(row)) continue;
                Arc[] arc = new Arc[1];
                List<String> words = new ArrayList<>();
                boolean[] cut = {false};
                FrameBench.walk(row, n -> {
                    if (n instanceof Arc a) arc[0] = a;
                    if (n instanceof Label l && !l.getText().isEmpty()) {
                        words.add(l.getText());
                        cut[0] |= l.prefWidth(-1) > l.getWidth() + 1;
                    }
                });
                Node ring = row.getChildrenUnmodifiable().get(0);
                javafx.scene.control.Tooltip tip = Kept.tipOf(row);
                out.add(new Drawn(c, System.identityHashCode(row), FrameBench.box(row), FrameBench.box(ring),
                        arc[0] == null ? 0 : arc[0].getLength() / -360, arc[0] == null ? "" : arc[0].getStroke().toString(),
                        words.isEmpty() ? null : words.get(0), words.size() < 2 ? null : words.get(1),
                        tip == null ? null : tip.getText(), cut[0]));
            }
            return out;
        });
    }

    /** The longest figure in the bar's own face: {how wide CityNeeds.FIGURE characters are, how wide a row's words may be, the face's size}. */
    public double[] longest() throws Exception {
        return f.read(() -> {
            Label[] last = new Label[1];
            FrameBench.walk(f.ui.frame.needs.rows.get(CityNeeds.Circle.STREETS), n -> { if (n instanceof Label l && !l.getText().isEmpty()) last[0] = l; });
            javafx.scene.text.Text t = new javafx.scene.text.Text("0".repeat(CityNeeds.FIGURE));
            t.setFont(last[0].getFont());
            return new double[] {t.getLayoutBounds().getWidth(), ((Region) last[0].getParent()).getWidth(), last[0].getFont().getSize()};
        });
    }

    /** What the land office's head takes of the ground while it is out: {down, in from the side}. */
    public double[] headRoom() throws Exception { return f.read(() -> new double[] {map().headRoom(), map().sideRoom()}); }

    private MapView map() { return f.ui.landScreen.mapView(); }

    /** The map's picture: the canvas, with its key and its three cards over it - the key (0), the buying card (1), a nation's (2) and the hover's (3) - in the scene; null where not shown. */
    public double[] over(int which) throws Exception {
        return f.read(() -> {
            return FrameBench.box(map().overCanvas().get(which));
        });
    }

    /** The pointer moved over the map, so many px left of its right edge and down the picture at such a part of its height. */
    public void point(double fromRight, double part) throws Exception {
        f.act(() -> {
            javafx.scene.canvas.Canvas c = (javafx.scene.canvas.Canvas) f.canvas();
            double x = c.getWidth() - fromRight, y = c.getHeight() * part;
            javafx.event.Event.fireEvent(c, new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_MOVED, x, y, x, y,
                    javafx.scene.input.MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, true, null));
        });
    }

    /** Lays the first quick pick onto the map, as pressing a "Pick it for me" button does (LND1-B). */
    public void pickEvery() throws Exception {
        f.act(() -> {
            java.util.List<LandQuickPicks.Pick> qps = map().quickPicks();
            if (qps != null && !qps.isEmpty()) map().applyQuickPick(qps.get(0));
        });
    }

    /** Scene bounding box {x, y, w, h} of the drawn floating map pick price tag, or null when not drawn (REV-LND1-B #22). */
    public double[] pickTagBox() throws Exception {
        return f.read(() -> {
            double[] raw = map().pickTagBox();
            if (raw == null) return null;
            javafx.scene.Node c = f.canvas();
            javafx.geometry.Point2D tl = c.localToScene(raw[0], raw[1]);
            return new double[] { tl.getX(), tl.getY(), raw[2], raw[3] };
        });
    }

    /** Scene bounding box {x, y, w, h} of the open left panel sheet, or null when hidden (REV-LND1-B #22). */
    public double[] sheetBox() throws Exception {
        return f.read(() -> f.ui.frame.sheet.isVisible() ? FrameBench.box(f.ui.frame.sheet) : null);
    }

    /** A circle clicked as the mouse does. */
    public void click(CityNeeds.Circle c) throws Exception { f.act(() -> FrameBench.click(f.ui.frame.needs.rows.get(c))); }

    /** The page the click should open: the door's name. */
    public String door(CityNeeds.Circle c) throws Exception {
        return f.read(() -> {
            for (CityNeeds.Ring r : f.ui.frame.needs.rings()) if (r.circle() == c) return NeedsBar.pageWords(r);
            return null;
        });
    }

    /** The page on show, as a door's name: its path's crumbs, a ring of Build's and a screen's own first page left out. */
    public String page() throws Exception {
        return f.read(() -> {
            StringBuilder s = new StringBuilder();
            for (Frame.Crumb c : f.ui.frame.path()) s.append(s.length() == 0 ? "" : " › ").append(c.words());
            return s.toString();
        });
    }

    /** The ring the Build category last opened is on, or null for one with no rings. */
    public BuildAdvice.Measure measure() throws Exception {
        return f.read(() -> {
            BuildAdvice.Category c = BuildAdvice.category(f.ui.buildScreen.buildCategory);
            List<BuildAdvice.Measure> measures = c == null ? List.of() : BuildAdvice.measuresOf(c.name());
            return measures.isEmpty() ? null : f.ui.buildScreen.measureOn(c, measures, all());
        });
    }

    /* ----- the first goal under the bar (FG1, GoalCard) ----- */

    /** The gap between the bar's foot and the goal card. */
    public static double goalGap() { return GoalCard.GAP; }

    /** The room the card's words have: the bar's width less the card's padding either side. */
    public static double goalRoom() { return NeedsBar.WIDTH - GoalCard.SIDE_LEFT - GoalCard.SIDE_RIGHT; }

    /** The bottom console's shell in the scene (the card itself, not the overlay it stands in), or null while it is not shown. */
    public double[] console() throws Exception {
        return f.read(() -> f.ui.frame.console.box.isVisible() ? FrameBench.box(f.ui.frame.console.shell) : null);
    }

    /** Whether the goal card stands aside for the map's key now. */
    public boolean goalAside() throws Exception { return f.read(() -> f.ui.frame.goal.covered()); }

    /**
     * The goal card as drawn: its box in the scene (null while not shown), its words (head, name, figure, the city's own),
     * whether any of them is cut or stands past the card, its hover, the bar's fill over its room, and the goal it was drawn from; node is the card's identity.
     */
    public record Goal(double[] box, int node, List<String> words, boolean cut, String tip, double filled, FirstGoal.Goal goal) { }

    public Goal goal() throws Exception { return f.read(this::goalNow); }

    /** The goal card as drawn now, read on the FX thread. */
    private Goal goalNow() {
        GoalCard c = f.ui.frame.goal;
        double[] box = FrameBench.box(c.box);
        if (box == null || c.head == null) return new Goal(null, 0, List.of(), false, null, Double.NaN, c.goal());
        List<String> words = new ArrayList<>();
        boolean cut = false;
        for (Label l : new Label[] {c.head, c.name, c.figure, c.yours}) {
            words.add(l.getText());
            // A label is whole when the text its skin shows is all of its own (no ellipsis, no line dropped) and it lies inside the card.
            Node shown = l.lookup(".text");
            cut |= !(shown instanceof javafx.scene.text.Text t) || !l.getText().equals(t.getText());
            double[] at = FrameBench.box(l);
            cut |= at == null || at[0] < box[0] - .5 || at[0] + at[2] > box[0] + box[2] + .5 || at[1] + at[3] > box[1] + box[3] + .5;
        }
        Node card = c.box.getChildren().isEmpty() ? null : c.box.getChildren().get(0);
        javafx.scene.control.Tooltip tip = card == null ? null : Kept.tipOf(card);
        double room = goalRoom();
        return new Goal(box, System.identityHashCode(card), words, cut, tip == null ? null : tip.getText(), c.fill.getWidth() / room, c.goal());
    }

    /**
     * Each fixture goal drawn in the card in turn and read as drawn, in one visit to the FX thread: the card drawn, the
     * scene's CSS and layout run as a pulse runs them, then read (NeedsBarCheck 10's walk of all 63 goals; a page's settle
     * for each was a quarter of a second). The city's own goal is not put back: goalAs(null) does that.
     */
    public List<Goal> goalsAs(List<FirstGoal.Goal> goals) throws Exception {
        return f.read(() -> {
            List<Goal> out = new ArrayList<>();
            for (FirstGoal.Goal g : goals) {
                f.ui.frame.goal.goalAs(g);
                javafx.scene.Parent root = f.ui.frame.goal.box.getScene().getRoot();
                root.applyCss();
                root.layout();
                out.add(goalNow());
            }
            return out;
        });
    }

    /** A fixture's goal drawn in the card alone in place of the city's; null puts the city's back with a whole redraw. */
    public void goalAs(FirstGoal.Goal g) throws Exception {
        f.act(() -> {
            f.ui.frame.goal.goalAs(g);
            // A fixture's goal is drawn in the card alone; the city's own comes back with a whole redraw.
            if (g == null) f.ui.redraw();
        });
    }

    /** The card clicked as the mouse does. */
    public void goalClick() throws Exception { f.act(() -> FrameBench.click(f.ui.frame.goal.box.getChildren().get(0))); }

    /** Where the Rankings stand: {the screen on show, the measure, the place whose drawer is open, the board}. */
    public String[] rankings() throws Exception {
        return f.read(() -> new String[] {f.ui.currentScreen, f.ui.rankingsScreen.measure, f.ui.rankingsScreen.drawer,
                String.valueOf(f.ui.rankingsScreen.settings.board())});
    }

    /* ----- the same needs on the other screens ----- */

    /** A ring of another screen: its figure, how much of it is drawn, its colour and the words under it. */
    public record Seen(String figure, double arc, String colour, String words) { }

    private List<CityNeeds.Need> all() { return CityNeeds.measure(f.ui.game, SummaryScreen.WORDS); }

    /** Build's ring of a measure. */
    public Seen build(BuildAdvice.Measure m) throws Exception {
        return f.read(() -> {
            BuildScreen.RingWords w = f.ui.buildScreen.ringWords(m, all());
            return new Seen(w.figure(), w.arc(), Color.web(w.tone()).toString(), w.shortLine());
        });
    }

    /** The need a Build category's tile shows, or null while it shows its tick. */
    public CityNeeds.Need tile(String category) throws Exception { return f.read(() -> BuildScreen.tileNeed(category, all())); }

    /** Services' ring of a care; of NONE, death care's. */
    public Seen care(CareType care) throws Exception {
        return f.read(() -> {
            ServicesScreen.CareWords w = care == CareType.NONE ? f.ui.servicesScreen.deathWords(all())
                    : f.ui.servicesScreen.careWords(care, all());
            return new Seen(w.ring(), w.arc(), Color.web(w.tone()).toString(), w.caption());
        });
    }

    /** Services' ring of a school. */
    public Seen school(EducationType t) throws Exception {
        return f.read(() -> {
            ServicesScreen.SchoolNode w = f.ui.servicesScreen.schoolNode(t, all());
            return new Seen(w.ring(), w.arc(), Color.web(w.ringTone()).toString(), w.line1() + " " + w.line2());
        });
    }

    /** Services' figure of a utility, "power" or "water" (a bar, with no ring of its own: its arc is NaN). */
    public Seen utility(String key) throws Exception {
        return f.read(() -> {
            for (ServicesScreen.UtilityRow w : f.ui.servicesScreen.utilityRows(all())) {
                if (w.key().equals(key)) return new Seen(w.figure(), Double.NaN, Color.web(w.tone()).toString(), w.figureWords());
            }
            return null;
        });
    }

    /** The need a Services system's dot shows. */
    public CityNeeds.Need system(String area) throws Exception { return f.read(() -> ServicesScreen.areaWorst(area, all())); }
}
