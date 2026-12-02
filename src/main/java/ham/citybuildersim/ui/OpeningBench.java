package ham.citybuildersim.ui;

import ham.citybuildersim.Founding;
import ham.citybuildersim.Game;
import ham.citybuildersim.Sector;
import ham.citybuildersim.TaxPolicy;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * The real window from its main menu, for OpeningPoliciesCheck (FO2): a city founded through the founding screen or
 * through its last step, and the opening policies' popup read and pressed as a player meets it.
 *
 * <p>WHY. The popup stands between two screens no harness opened: SteadyBench and FrameBench land on a city already
 * open. This is their window (UserInterface.start on a transparent stage off the screen) left at the main menu, with
 * the founding's and the popup's handles; every reading and press runs on the FX thread, the layout's pulses after it.
 */
public final class OpeningBench {

    /** How long a press is left before the window is read (ms). */
    static final int ARRIVE_MS = 150;

    /** The longest the founding screen is left to look for the Earth's data (ms). */
    static final int EARTH_MS = 120_000;

    private final Game g;
    private UserInterface ui;
    private Stage stage;

    /** The game's window at its main menu, at this size. */
    public OpeningBench(Game g, double width, double height) throws Exception {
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
            stage.setWidth(width);
            stage.setHeight(height);
            return null;
        });
        settle();
    }

    /** Why JavaFX cannot start here, or null when it is up. */
    public static String startJavaFx() {
        return FollowBench.startJavaFx();
    }

    /**
     * The window put away; its city plays on by hand. Its timers are stopped and its screens let go: a closed stage alone is kept by
     * them, with its tiles and pictures, and a run of a dozen windows came to the heap a harness is given (EIF1).
     */
    public void close() throws Exception {
        FollowBench.fx(() -> {
            stage.close();
            Field recorder = UserInterface.class.getDeclaredField("inputRecorder");
            recorder.setAccessible(true);
            for (Object on : new Object[] {ui, recorder.get(ui), ui.landScreen.mapView()}) for (Field f : on == null ? new Field[0] : on.getClass().getDeclaredFields()) {
                if (f.getType() != javafx.animation.AnimationTimer.class) continue;
                f.setAccessible(true);
                if (f.get(on) instanceof javafx.animation.AnimationTimer t) t.stop();
            }
            stage.getScene().setRoot(new javafx.scene.Group());
            return null;
        });
    }

    /* ----- the popup's own names and dials, for the harness to assert against ----- */

    public static String popup() { return OpeningPolicies.SCREEN; }
    public static List<String> popupPages() { return List.of(OpeningPolicies.PAGES); }
    public static String foundingScreen() { return FoundingScreen.SCREEN; }
    public static String mapScreen() { return Frame.GROUND; }
    public static double panelWidth() { return OpeningPolicies.PANEL; }

    /* ----- the founding ----- */

    /** The founding screen's last step, with these choices: what Found's button and Enter both call. */
    public void found(Founding choices) throws Exception { act(() -> ui.foundCity(choices)); }

    /** The founding screen opened as New city opens it, on a generated world, the city named, its other defaults standing. */
    public void openFoundingScreen(String name) throws Exception {
        act(() -> ui.foundingScreen.show());
        long until = System.currentTimeMillis() + EARTH_MS;
        while (System.currentTimeMillis() < until && read(() -> field("earthData")) == null) Thread.sleep(50);
        act(() -> { if (Boolean.TRUE.equals(field("earth"))) button("Generated").fire(); });
        act(() -> ((javafx.scene.control.TextField) field("nameField")).setText(name));
    }

    private Object field(String name) throws ReflectiveOperationException {
        Field f = FoundingScreen.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(ui.foundingScreen);
    }

    /* ----- readings ----- */

    private <T> T read(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** The screen on show (UserInterface.currentScreen). */
    public String screen() throws Exception { return read(() -> ui.currentScreen); }

    /** Whether the screen on show is one of the game's menus, the city's chrome away. */
    public boolean onMenu() throws Exception { return read(() -> ui.replayGameMenuUp()); }

    /** Every word the popup shows, in the order it is drawn. */
    public List<String> words() throws Exception { return read(() -> words(ui.titleContent())); }

    private static List<String> words(Node n) {
        List<String> out = new ArrayList<>();
        walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(k)) out.add(l.getText()); });
        return out;
    }

    /** What is staged: the popup's list. */
    public List<String> staged() throws Exception { return read(() -> ui.openingPolicies.changes().stream().map(OpeningPolicies.Change::words).toList()); }

    /** How many keys the policy screen's staged set holds. */
    public int stagedKeys() throws Exception { return read(() -> ui.policyScreen.policyStaged.size()); }

    /** A value staged on the policy screen and never applied, as a player leaves one behind. */
    public void stage(String key, double value) throws Exception { act(() -> ui.policyScreen.stage(key, value)); }

    /** The popup's panel in the scene, {x, y, width, height}. */
    public double[] panelBox() throws Exception { return read(() -> box(((Parent) ui.titleContent().getChildren().get(0)).getChildrenUnmodifiable().get(0))); }

    /** A button of the popup's by its words, in the scene. */
    public double[] buttonBox(String words) throws Exception { return read(() -> box(button(words))); }

    /** How far the popup's cards can scroll: 0 when they stand whole. */
    public double scrollRoom() throws Exception { return read(() -> SteadyBench.run(scroller())); }

    /** The popup's cards scrolled to the fraction given of their run; where they stand, in pixels. */
    public double scrollTo(double fraction) throws Exception {
        act(() -> scroller().setVvalue(fraction));
        return place();
    }

    public double place() throws Exception { return read(() -> SteadyBench.place(scroller())); }

    private ScrollPane scroller() {
        ScrollPane[] at = {null};
        walk(ui.titleContent(), n -> { if (n instanceof ScrollPane sp) at[0] = sp; });
        return at[0];
    }

    private static double[] box(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()};
    }

    /** The whole scene measured, for SteadyBench.compare(). */
    public SteadyBench.Shape shape() throws Exception { return read(() -> SteadyBench.measure(stage.getScene())); }

    /** The popup as drawn: every node under it by its class, words, style, box and state, a line each. */
    public List<String> drawn() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.titleContent(), n -> {
                double[] b = box(n);
                out.add(n.getClass().getSimpleName() + " " + (n instanceof Labeled l ? "\"" + l.getText() + "\"" : "") + " " + n.getStyle()
                        + String.format(" %.1f,%.1f %.1fx%.1f", b[0], b[1], b[2], b[3]) + (n.isDisabled() ? " off" : "") + (n.isVisible() ? "" : " hidden"));
            });
            return out;
        });
    }

    /* ----- presses ----- */

    /** The window drawn again in place. */
    public void redraw() throws Exception { act(() -> ui.redraw()); }

    /** ...and with every kept node of the popup let go, so each is made new. */
    public void redrawNew() throws Exception { act(() -> { ui.openingPolicies.pool.forget(); ui.redraw(); }); }

    /** A month played and the window redrawn, as the clock does it. */
    public void month() throws Exception { act(() -> { g.toggleNextMonth(); ui.redraw(); }); }

    /** The clock set running by its own switch, or paused. */
    public void clock(boolean run) throws Exception {
        act(() -> {
            var m = UserInterface.class.getDeclaredMethod("setClockRunning", boolean.class);
            m.setAccessible(true);
            m.invoke(ui, run);
        });
    }

    /** A button pressed, by its words: the popup's, or the founding screen's. */
    public void press(String words) throws Exception { act(() -> button(words).fire()); }

    /** Where the presses look: the popup or the founding screen while one is up, else the page in the city's sheet. */
    private Node root() { return ui.replayGameMenuUp() ? ui.titleContent() : ui.frame.sheet; }

    private Button button(String words) {
        Button[] at = {null};
        walk(root(), n -> { if (n instanceof Button b && words.equals(b.getText())) at[0] = b; });
        if (at[0] == null) throw new IllegalStateException("no button " + words);
        return at[0];
    }

    /** A dial's + or − pressed so many times, the dial found by its card's title. */
    public void step(String card, String glyph, int times) throws Exception {
        for (int i = 0; i < times; i++) act(() -> {
            Button b = (Button) under(cardOf(card), n -> n instanceof Button k && glyph.equals(k.getText()));
            if (b == null || b.isDisabled()) throw new IllegalStateException(card + "'s " + glyph + " is " + (b == null ? "absent" : "off"));
            b.fire();
        });
    }

    /** How often the popup's layer was emptied or filled while the window was drawn again: none, for a redraw that set its figures on the nodes on show. */
    public int layerChanges() throws Exception {
        int[] n = {0};
        act(() -> {
            ListChangeListener<Node> heard = c -> n[0]++;
            ui.titleContent().getChildren().addListener(heard);
            ui.redraw();
            ui.titleContent().getChildren().removeListener(heard);
        });
        return n[0];
    }

    /** What a card says whose figures come off the wages while none is paid (EIF1), and whether any word on show reads exactly this. */
    public static String noPayroll() { return PolicyScreen.NO_PAYROLL; }
    public boolean says(String word) throws Exception { return read(() -> words(root()).contains(word)); }

    /** The contribution card's "Covered" bars, before and after, at the thumb where it stands: the figures its bars are drawn to. */
    public double[] covered() throws Exception {
        return read(() -> {
            TaxPolicy p = ui.game.getEconomyManager().getTaxPolicy();
            for (Pieces.Effect e : ui.policyScreen.contributionEffects(p).apply(p.getContributionRate()))
                if (e.label().equals("Covered")) return new double[] {e.before(), e.after()};
            return null;
        });
    }

    /** A card's words, found by its title. */
    public List<String> card(String title) throws Exception { return read(() -> words(cardOf(title))); }

    /** A sector's toggle pressed, the card found by the sector's name. */
    public void toggle(Sector sector) throws Exception {
        act(() -> click(under(cardOf(sector.label()), n -> n instanceof Pieces.ActionButton)));
    }

    /** A card's own action pressed (its "Set ..." on the policy screen), by the first of its words. */
    public void action(String starts) throws Exception {
        act(() -> click(under(root(), n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts)))));
    }

    /** Whether a card's own action stands anywhere on the page, by the first of its words. */
    public boolean hasAction(String starts) throws Exception {
        return read(() -> under(root(), n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts))) != null);
    }

    /** A staged chip's × clicked, by the chip's words. */
    public void takeOut(String words) throws Exception {
        act(() -> {
            Node chip = under(ui.titleContent(), n -> n instanceof Label l && words.equals(l.getText())).getParent();
            click(under(chip, n -> n instanceof Label l && "×".equals(l.getText())));
        });
    }

    /** The card a title stands in: the nearest box with a ground of its own that holds a dial or an action. */
    private Node cardOf(String title) {
        Node at = under(root(), n -> n instanceof Label l && title.equals(l.getText()));
        if (at == null) throw new IllegalStateException("no card " + title);
        while (at != null && !(at instanceof javafx.scene.layout.VBox && at.getStyle().contains("-fx-background-color")
                && under(at, n -> n instanceof javafx.scene.control.Slider || n instanceof Pieces.ActionButton) != null)) at = at.getParent();
        return at;
    }

    private static Node under(Node root, java.util.function.Predicate<Node> is) {
        Node[] at = {null};
        walk(root, n -> { if (at[0] == null && is.test(n)) at[0] = n; });
        return at[0];
    }

    /** A key pressed on the window through the scene's filters, and let go. */
    public void key(KeyCode code) throws Exception {
        keyDown(code);
        keyUp(code);
    }

    public void keyDown(KeyCode code) throws Exception { act(() -> keyEvent(KeyEvent.KEY_PRESSED, code)); }

    public void keyUp(KeyCode code) throws Exception { act(() -> keyEvent(KeyEvent.KEY_RELEASED, code)); }

    private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code) {
        Scene sc = stage.getScene();
        Node target = sc.getFocusOwner() != null ? sc.getFocusOwner() : sc.getRoot();
        Event.fireEvent(target, new KeyEvent(type, "", "", code, false, false, false, false));
    }

    /** A page of the policy screen's PROMISES opened, as the rail and its chips open it. */
    public void promises(String page) throws Exception {
        act(() -> {
            if (!"policy".equals(ui.currentScreen)) ui.pressRail("policy");
            ui.policyScreen.open(PolicyScreen.PROMISES, page);
        });
    }

    /* ----- the machinery ----- */

    private interface Act { void run() throws Exception; }

    private void act(Act a) throws Exception {
        FollowBench.fx(() -> { a.run(); return null; });
        Thread.sleep(ARRIVE_MS);
        settle();
    }

    private static void click(Node n) {
        Bounds b = n.getLayoutBounds();
        for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
            Event.fireEvent(n, new MouseEvent(type, b.getCenterX(), b.getCenterY(), 0, 0, MouseButton.PRIMARY, 1, false, false, false, false,
                    type == MouseEvent.MOUSE_PRESSED, false, false, true, false, true, null));
        }
    }

    private static void walk(Node n, java.util.function.Consumer<Node> each) {
        each.accept(n);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) walk(k, each);
    }

    /** Pulses and their layout, as the other benches settle. */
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
}
