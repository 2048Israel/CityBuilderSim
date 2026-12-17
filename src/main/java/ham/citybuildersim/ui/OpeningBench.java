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

    /** The popup's screen name: no screen has it since GLB1-B (founding's step 2 is part of the founding page), so no check finds it up. */
    public static String popup() { return "showOpeningPolicies"; }
    /** The property the popup's head carried: nothing carries it since GLB1-B, so head() reads nothing. */
    private static final String HEAD = "opening.head";
    public static List<String> popupDials() { return OpeningPolicies.DIALS.stream().map(OpeningPolicies.Dial::key).toList(); }
    public static String accent() { return Palette.ACCENT; }
    public static String foundingScreen() { return FoundingScreen.SCREEN; }
    public static String mapScreen() { return Frame.GROUND; }
    public static double panelWidth() { return OpeningPolicies.PANEL_INNER; }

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
    public List<String> staged() throws Exception { return read(() -> ui.openingPolicies.changes()); }

    /** How many keys the policy screen's staged set holds. */
    public int stagedKeys() throws Exception { return read(() -> ui.policyScreen.policyStaged.size()); }

    /** A value staged on the policy screen and never applied, as a player leaves one behind. */
    public void stage(String key, double value) throws Exception { act(() -> ui.policyScreen.stage(key, value)); }

    /**
     * The popup opened over a city that has months behind it: a founding has nobody in it and no wage paid, so every figure
     * its promises would change is nil there, and a sum of two dials is told from one of them only on a city with a
     * payroll and seniors (UX23, Checks to settle 1). The popup's first draw, nothing staged.
     */
    public void reopen() throws Exception { act(() -> ui.openingPolicies.reset()); }

    /** The city's policy with everything staged put through a copy: the one reading every figure on the popup is to be of (PolicyScreen.stagedPolicy()). */
    public TaxPolicy stagedPolicy() throws Exception { return read(() -> ui.policyScreen.stagedPolicy()); }

    /** The words the popup writes a sum of money in thousands, a share to none and to two places in (PolicyScreen.amount(), pct0(); Money.pct2()). */
    public static String amount(double thousands) { return PolicyScreen.amount(thousands); }
    public static String pct0(double share) { return PolicyScreen.pct0(share); }
    public static String pct2(double share) { return Money.pct2(share); }

    /** The rows of the page by whom, by their names, top to bottom. */
    public List<String> popupRows() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.titleContent(), n -> { if (n.getProperties().get(OpeningPolicies.ROW) instanceof String name) out.add(name); });
            return out;
        });
    }

    /** What a row says, by its name: its words in the order drawn. */
    public List<String> row(String name) throws Exception {
        return read(() -> words(under(ui.titleContent(), n -> name.equals(n.getProperties().get(OpeningPolicies.ROW)))));
    }

    /** A row's box in the scene, {x, y, width, height}, by its name; the head's with null. */
    public double[] rowBox(String name) throws Exception {
        return read(() -> box(under(ui.titleContent(), n -> name == null ? n.getProperties().containsKey(HEAD) : name.equals(n.getProperties().get(OpeningPolicies.ROW)))));
    }

    /** What the page's head says: its three figures, each as "caption, as it stands, then the staged figure if it moved". */
    public List<String> head() throws Exception {
        return read(() -> words(under(ui.titleContent(), n -> n.getProperties().containsKey(HEAD))));
    }

    /** One dial as the Lever has it, with how the page reads its ends, its step and its value, and where the Ladder stands on it. */
    public record DialView(String key, String name, double min, double max, double step, double current, String readMin, String readMax,
                           String readStep, String readCurrent, String readShown, double thumb, double tick, String tone) { }

    /** The dial of this key as the Lever has it and as the page draws it. */
    public DialView dialView(String key) throws Exception {
        return read(() -> {
            PolicyScreen policy = ui.policyScreen;
            OpeningPolicies.Dial d = OpeningPolicies.dial(key);
            PolicyScreen.Lever l = d.lever(policy.policy());
            Node node = dialNode(key);
            javafx.scene.control.Slider slider = (javafx.scene.control.Slider) under(node, n -> n instanceof javafx.scene.control.Slider);
            Ladder.Marks marks = (Ladder.Marks) under(node, n -> n instanceof Ladder.Marks);
            Label reading = (Label) under(node, n -> n instanceof Label k && k.getPrefWidth() == Ladder.READING);
            String tone = reading.getStyle().contains(Palette.ACCENT) ? "accent" : "plain";
            return new DialView(l.key(), l.name(), l.min(), l.max(), l.step(), l.current(), l.read().apply(l.min()), l.read().apply(l.max()),
                    l.read().apply(l.step()), l.read().apply(l.current()), reading.getText(), slider.getValue(), marks.markedAt("today"), tone);
        });
    }

    /** What a dial says, by its key: its name, its Ladder's buttons, reading, tick and ends in the order drawn. */
    public List<String> dial(String key) throws Exception { return read(() -> words(dialNode(key))); }

    private Node dialNode(String key) {
        Node at = under(ui.titleContent(), n -> key.equals(n.getProperties().get(OpeningPolicies.DIAL_KEY)));
        if (at == null) throw new IllegalStateException("no dial " + key);
        return at;
    }

    /** A dial's + or - pressed so many times, the dial found by its key. */
    public void dialStep(String key, String glyph, int times) throws Exception {
        for (int i = 0; i < times; i++) act(() -> {
            Button b = (Button) under(dialNode(key), n -> n instanceof Button k && glyph.equals(k.getText()));
            if (b == null || b.isDisabled()) throw new IllegalStateException(key + "'s " + glyph + " is " + (b == null ? "absent" : "off"));
            b.fire();
        });
    }

    /** A sector's chip pressed, the sectors unfolded first when it is past the first few. */
    public void protect(Sector sector) throws Exception {
        if (!chipShown(sector)) more();
        act(() -> button(sector.label()).fire());
    }

    private boolean chipShown(Sector sector) throws Exception {
        return read(() -> under(ui.titleContent(), n -> n instanceof Button b && sector.label().equals(b.getText())) != null);
    }

    /** "+ more" or "fewer" pressed: the sectors past the first few unfolded, or folded. */
    public void more() throws Exception {
        act(() -> ((Button) under(ui.titleContent(), n -> n instanceof Button b && b.getText() != null
                && (b.getText().startsWith("+ ") || b.getText().equals("fewer")))).fire());
    }

    /** A sector chip's tick as drawn: 1 ticked, 0 not, NaN with no tick on it at all. */
    public double tick(Sector sector) throws Exception {
        return read(() -> {
            Node chip = under(ui.titleContent(), n -> n instanceof Button b && sector.label().equals(b.getText()));
            return chip instanceof Button b && b.getGraphic() != null ? b.getGraphic().getOpacity() : Double.NaN;
        });
    }

    /** What is wrong with the popup in the window it has: what stands past its panel's side, words cut short, words over words. */
    public List<String> faults() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Node panel = ((Parent) ui.titleContent().getChildren().get(0)).getChildrenUnmodifiable().get(0);
            ScrollPane sp = scroller();
            Bounds side = panel.localToScene(panel.getLayoutBounds()), view = sp.localToScene(sp.getBoundsInLocal());
            List<javafx.scene.text.Text> texts = new ArrayList<>();
            walk(ui.titleContent(), n -> {
                if (!n.isVisible()) return;
                if (n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank()) {
                    texts.add(t);
                    Bounds b = t.localToScene(t.getLayoutBounds());
                    if (b.getMaxX() > side.getMaxX() + 1 || b.getMinX() < side.getMinX() - 1) out.add("past the panel: \"" + t.getText() + "\"");
                    boolean inRows = false;
                    for (Node p = t; p != null; p = p.getParent()) if (p == sp) inRows = true;
                    if (inRows && sp.getVmax() > 0 && (b.getMaxY() > view.getMaxY() + 1 || b.getMinY() < view.getMinY() - 1) && SteadyBench.run(sp) < 1) {
                        out.add("outside the rows' window: \"" + t.getText() + "\"");
                    }
                }
                if (n instanceof Label l && l.getText() != null && !l.getText().isBlank()) {
                    for (Node c : l.getChildrenUnmodifiable()) {
                        if (c instanceof javafx.scene.text.Text t && !t.getText().replace("\n", " ").equals(l.getText().replace("\n", " "))) {
                            out.add("cut short: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
                        }
                    }
                }
            });
            for (int i = 0; i < texts.size(); i++) {
                for (int j = i + 1; j < texts.size(); j++) {
                    Bounds a = texts.get(i).localToScene(texts.get(i).getLayoutBounds()), b = texts.get(j).localToScene(texts.get(j).getLayoutBounds());
                    if (texts.get(i).getParent() instanceof javafx.scene.text.TextFlow && texts.get(i).getParent() == texts.get(j).getParent()) continue;
                    double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                    double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                    if (w > 2 && h > 4) out.add("over each other: \"" + texts.get(i).getText() + "\" and \"" + texts.get(j).getText() + "\"");
                }
            }
            return out;
        });
    }

    /** The popup's panel in the scene, {x, y, width, height}. */
    public double[] panelBox() throws Exception { return read(() -> box(((Parent) ui.titleContent().getChildren().get(0)).getChildrenUnmodifiable().get(0))); }

    /** A button of the popup's by its words, in the scene. */
    public double[] buttonBox(String words) throws Exception { return read(() -> box(button(words))); }

    /** How far the popup's rows can scroll: 0 when they stand whole. */
    public double scrollRoom() throws Exception { return read(() -> SteadyBench.run(scroller())); }

    /** The popup's rows scrolled to the fraction given of their run; where they stand, in pixels. */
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

    /** The window as it shows now, as a PNG at this path, for the eye. */
    public void shoot(java.io.File file) throws Exception {
        act(() -> {
            Scene sc = stage.getScene();
            sc.getRoot().applyCss();
            sc.getRoot().layout();
            PagePictures.png(sc.snapshot(null), file);
        });
    }

    /** The window drawn again in place. */
    public void redraw() throws Exception { act(() -> ui.redraw()); }

    /** ...and with every kept node of the popup let go, so each is made new. */
    public void redrawNew() throws Exception { act(() -> ui.redraw()); }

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

    /** The page beside the panel while one is docked there and no popup is up, else null (UX23: a promise's page docks beside Policy's list, its cards there). */
    private Node dock() { return !ui.replayGameMenuUp() && ui.frame.dock.showing() ? ui.frame.dock.box : null; }

    /** The first node that is, on the page in the sheet or the popup (root()), then in the page docked beside the panel. */
    private Node onShow(java.util.function.Predicate<Node> is) {
        Node at = under(root(), is);
        return at != null || dock() == null ? at : under(dock(), is);
    }

    private Button button(String words) {
        Button[] at = {null};
        walk(root(), n -> { if (n instanceof Button b && words.equals(b.getText())) at[0] = b; });
        if (at[0] == null && dock() != null) walk(dock(), n -> { if (at[0] == null && n instanceof Button b && words.equals(b.getText())) at[0] = b; });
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
    public boolean says(String word) throws Exception { return read(() -> words(root()).contains(word) || dock() != null && words(dock()).contains(word)); }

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
        act(() -> click(onShow(n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts)))));
    }

    /** Whether a card's own action stands anywhere on the page, by the first of its words. */
    public boolean hasAction(String starts) throws Exception {
        return read(() -> onShow(n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts))) != null);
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
        Node at = onShow(n -> n instanceof Label l && title.equals(l.getText()));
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
