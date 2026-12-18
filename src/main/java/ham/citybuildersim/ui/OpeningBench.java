package ham.citybuildersim.ui;

import ham.citybuildersim.Founding;
import ham.citybuildersim.Game;
import ham.citybuildersim.TaxPolicy;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * The real window from its main menu, for OpeningPoliciesCheck (FO2, restated for GLB1-B): a city founded the way a player founds one - New
 * city on the main screen, the spot, Next, the starting policies, Start - and the founding page's two steps read and pressed as a player meets them.
 *
 * <p>WHY. The page stands between two screens no harness opened: SteadyBench and FrameBench land on a city already open. This is their window
 * (UserInterface.start on a transparent stage off the screen) left at the main menu, with the founding page's handles; every reading and press
 * runs on the FX thread, the layout's pulses after it. Until GLB1-B the policies were a popup after the city was founded, and this bench read the
 * popup; now they are step 2 of the founding page, beside the main screen's globe, and the city is founded when Start's dive lands.
 */
public final class OpeningBench {

    /** How long a press is left before the window is read (ms). */
    static final int ARRIVE_MS = 150;

    /** How long a wait is polled between its readings (ms). */
    static final int POLL_MS = 50;

    /** The longest the founding screen is left to look for the Earth's data (ms). */
    static final int EARTH_MS = 120_000;

    /** The longest Start is given to dive into the spot and found the city (ms): a bound, the wait ending once the city's map is up. */
    static final int DIVE_MS = 120_000;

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

    /* ----- the page's own names and dials, for the harness to assert against ----- */

    /** The dials' keys in the order of Fine-tune's rows (OpeningPolicies.DIALS). */
    public static List<String> dialKeys() { return OpeningPolicies.DIALS.stream().map(OpeningPolicies.Dial::key).toList(); }
    /** A dial's name on the page, and how much one step of it is (its Lever's grid). */
    public static String dialName(String key) { return OpeningPolicies.dial(key).name(); }
    public static double dialStep(String key) { return OpeningPolicies.dial(key).grid().step(); }
    /** A dial's value as the page reads it ("4.00%", "60%"). */
    public static String reads(String key, double value) { return OpeningPolicies.dial(key).read().apply(value); }
    /** The questions' names in the order of their rows, and the words on a question's buttons in their order (OpeningPolicies.QUESTIONS, Choice). */
    public static List<String> questionNames() { return OpeningPolicies.QUESTIONS.stream().map(OpeningPolicies.Question::name).toList(); }
    public static List<String> choiceLabels() { return java.util.Arrays.stream(OpeningPolicies.Choice.values()).map(c -> c.label).toList(); }
    /** What comes off every wage under the founding policy, nothing chosen: the figure step 2 opens on, as the page writes it. */
    public static String foundingShare() { return Money.pct2(OpeningPolicies.openingPolicy().payslipShare(null)); }
    public static String accent() { return Palette.ACCENT; }
    public static String mainMenu() { return "showMainMenu"; }
    public static String foundingScreen() { return FoundingScreen.SCREEN; }
    public static String mapScreen() { return Frame.GROUND; }
    /** The width of a panel's content (OpeningPolicies.PANEL_INNER) and of a panel with its padding (FoundingScreen.PANEL_W). */
    public static double panelWidth() { return OpeningPolicies.PANEL_INNER; }
    public static double panelOuterWidth() { return FoundingScreen.PANEL_W; }
    public static String pct0(double share) { return PolicyScreen.pct0(share); }
    public static String pct2(double share) { return Money.pct2(share); }

    /**
     * What comes off every wage with the founding policy and these dials put on it through PolicyScreen.onCopy(), the setters' own door: a
     * reading of the model, for a harness to hold the page's figure against (a dial alone, or several together).
     */
    public static double shareWith(Map<String, Double> dials) {
        TaxPolicy p = OpeningPolicies.openingPolicy();
        for (Map.Entry<String, Double> e : dials.entrySet()) PolicyScreen.onCopy(p, e.getKey(), e.getValue());
        return p.payslipShare(null);
    }

    /* ----- the founding ----- */

    /** A city founded with these choices and no promises, as UserInterface.foundCity() does it for a harness or a picture: the city opens on its map. */
    public void found(Founding choices) throws Exception { act(() -> ui.foundCity(choices)); }

    /**
     * The main screen, as a player gets to it: from a city, the pause box's Main menu; from the founding page, its menu; on it already, nothing.
     * (Esc and Back are what a player presses; the pause box's Main menu is how a city's player gets there, and it saves the city as it leaves.)
     */
    public void toMenu() throws Exception {
        if (screen().equals(mainMenu())) return;
        act(() -> ui.showMainMenu());
        if (hasButton("Main menu")) press("Main menu");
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

    /**
     * New city over a city whose autosave is its only copy asks first since SVS1 (DS-SAVE finding 7): the card's "Replace it"
     * pressed, as a player who lets the city go presses it, once the card is up; nothing once the founding page is. Whether it was.
     */
    public boolean replaceIfAsked(long ms) throws Exception {
        long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) {
            if (FoundingScreen.SCREEN.equals(screen())) return false;
            boolean pressed = read(() -> {
                Node card = ui.replayDialog();
                if (card == null) return false;
                Button[] hit = new Button[1];
                walk(card, n -> { if (hit[0] == null && n instanceof Button b && "Replace it".equals(b.getText())) hit[0] = b; });
                if (hit[0] == null) return false;
                hit[0].fire();
                return true;
            });
            if (pressed) return true;
            Thread.sleep(50);
        }
        return false;
    }

    /** Whether the screen on show is one of the game's menus, the city's chrome away. */
    public boolean onMenu() throws Exception { return read(() -> ui.replayGameMenuUp()); }

    /** The condition (read through this bench, on the caller's thread) waited for, up to so many milliseconds: whether it came true. */
    public boolean until(long ms, Callable<Boolean> condition) throws Exception {
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (condition.call()) { settle(); return true; }
            Thread.sleep(POLL_MS);
        }
        return false;
    }

    /** Whether the founding page has heard back about the Earth's data (it is looked for off the screen's thread). */
    public boolean earthKnown() throws Exception { return read(() -> field("earthData") != null); }

    /** Whether the founding page is on the real Earth, and not on a generated world. */
    public boolean onEarth() throws Exception { return read(() -> Boolean.TRUE.equals(field("earth"))); }

    /** Whether a spot is chosen on the globe, and where: latitude and longitude in degrees (NaN until one is). */
    public boolean spotChosen() throws Exception { return read(() -> !Double.isNaN((Double) field("spotLat"))); }
    public double[] spot() throws Exception { return read(() -> new double[] {(Double) field("spotLat"), (Double) field("spotLon")}); }

    /** The step on show: 1, where and the money; 2, the starting policies. */
    public int step() throws Exception { return read(() -> (Integer) field("step")); }

    /** The city's name as the field holds it, and a name typed into the field as a player types it. */
    public String nameShown() throws Exception { return read(() -> ((javafx.scene.control.TextField) field("nameField")).getText()); }
    public void typeName(String words) throws Exception { act(() -> ((javafx.scene.control.TextField) field("nameField")).setText(words)); }

    /** The starting money chosen, and a card of it pressed as a player presses one (the card's title is the click's target). */
    public Founding.Preset money() throws Exception { return read(() -> (Founding.Preset) field("preset")); }
    public void chooseMoney(Founding.Preset preset) throws Exception {
        act(() -> {
            Node title = under(page(), n -> n instanceof Label l && preset.label().equals(l.getText()));
            if (title == null) throw new IllegalStateException("no card " + preset.label());
            click(title);
        });
    }

    /** Every word the page shows, in the order it is drawn: the founding page's panels while it is up, else the screen's. */
    public List<String> words() throws Exception { return read(() -> words(page())); }

    private static List<String> words(Node n) {
        List<String> out = new ArrayList<>();
        walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(k)) out.add(l.getText()); });
        return out;
    }

    /** Every button and link on show with words, in the order drawn. */
    public List<String> buttons() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(page(), n -> { if (n instanceof ButtonBase b && visible(b) && wordsOf(b) != null) out.add(wordsOf(b)); });
            return out;
        });
    }

    /** Whether a button or link with these words is on show, and whether it can be pressed. */
    public boolean hasButton(String words) throws Exception { return read(() -> control(words, false) != null); }
    public boolean enabled(String words) throws Exception { return read(() -> control(words, false) != null && !control(words, false).isDisabled()); }

    /** What is staged on the page for the founded city: the dials not at their founding value, by key (OpeningPolicies.promises()). */
    public Map<String, Double> promises() throws Exception { return read(() -> ui.openingPolicies.promises()); }

    /** What the player's moves on step 2 come to, as words: the dials not at their founding value ("Pension 0.00% → 60%"). */
    public List<String> staged() throws Exception { return read(() -> ui.openingPolicies.changes()); }

    /** How many keys the policy screen's staged set holds (a city's own, apart from the page's). */
    public int stagedKeys() throws Exception { return read(() -> ui.policyScreen.policyStaged.size()); }

    /** A value staged on the policy screen and never applied, as a player leaves one behind (the dial's Ladder stages it so). */
    public void stage(String key, double value) throws Exception {
        act(() -> {
            ui.policyScreen.stage(key, value);
            ui.redraw();
        });
    }

    /* ----- step 2's questions ----- */

    /** The questions on the page, by their names, top to bottom. */
    public List<String> questions() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(page(), n -> { if (n.getProperties().get(OpeningPolicies.ROW) instanceof String name) out.add(name); });
            return out;
        });
    }

    /** The words on a question's buttons, in their order. */
    public List<String> options(String question) throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(row(question), n -> { if (n instanceof Button b) out.add(b.getText()); });
            return out;
        });
    }

    /** The button of a question that is lit (in the accent), or null when none is: the dials were fine-tuned off every answer. */
    public String chosen(String question) throws Exception {
        return read(() -> {
            String[] lit = {null};
            walk(row(question), n -> {
                if (n instanceof Button b && b.getStyle().contains("-fx-background-color: " + Palette.ACCENT + ";")) lit[0] = b.getText();
            });
            return lit[0];
        });
    }

    /** A question's button pressed, by the question's name and the words on the button. */
    public void choose(String question, String option) throws Exception {
        act(() -> {
            Button b = (Button) under(row(question), n -> n instanceof Button k && option.equals(k.getText()));
            if (b == null) throw new IllegalStateException("no " + option + " under " + question);
            b.fire();
        });
    }

    /** A question's button's tooltip, by the question's name and the words on the button: what the choice promises (null with none). */
    public String choiceTip(String question, String option) throws Exception {
        return read(() -> {
            Button b = (Button) under(row(question), n -> n instanceof Button k && option.equals(k.getText()));
            return b == null || b.getTooltip() == null ? null : b.getTooltip().getText();
        });
    }

    /** The tooltip over a Fine-tune dial's name and what it is of, by the dial's key (null with none). */
    public String dialTip(String key) throws Exception {
        return read(() -> {
            Node named = ((javafx.scene.layout.Pane) dialNode(key)).getChildren().get(0);
            Object tip = named.getProperties().get("javafx.scene.control.Tooltip");
            return tip instanceof javafx.scene.control.Tooltip t ? t.getText() : null;
        });
    }

    private Node row(String question) {
        Node at = under(page(), n -> question.equals(n.getProperties().get(OpeningPolicies.ROW)));
        if (at == null) throw new IllegalStateException("no question " + question);
        return at;
    }

    /** The figure under "Off every wage", as the page writes it ("9.45%"), or null when the caption is not on show. */
    public String offEveryWage() throws Exception {
        List<String> w = words();
        int i = w.indexOf("Off every wage");
        return i < 0 || i + 1 >= w.size() ? null : w.get(i + 1);
    }

    /** What the page's model says comes off every wage with everything staged: OpeningPolicies.previewPolicy()'s payslip share. */
    public double preview() throws Exception { return read(() -> ui.openingPolicies.previewPolicy().payslipShare(null)); }

    /* ----- Fine-tune's dials ----- */

    /** One dial as the Lever has it, with how the page reads its ends, its step and its value, where the Ladder stands on it, and the slider's own ends and step (no line under it says them, GLB1-B). */
    public record DialView(String key, String name, double min, double max, double step, double current, String readMin, String readMax,
                           String readStep, String readCurrent, String readShown, double thumb, String tone,
                           double sliderMin, double sliderMax, double sliderStep) { }

    /** The dial of this key as the Lever has it at the founding policy, and as Fine-tune draws it. */
    public DialView dialView(String key) throws Exception {
        return read(() -> {
            OpeningPolicies.Dial d = OpeningPolicies.dial(key);
            PolicyScreen.Lever l = d.lever(OpeningPolicies.openingPolicy());
            Node node = dialNode(key);
            javafx.scene.control.Slider slider = (javafx.scene.control.Slider) under(node, n -> n instanceof javafx.scene.control.Slider);
            Label reading = (Label) under(node, n -> n instanceof Label k && k.getPrefWidth() == Ladder.READING);
            String tone = reading.getStyle().contains(Palette.ACCENT) ? "accent" : "plain";
            return new DialView(l.key(), l.name(), l.min(), l.max(), l.step(), l.current(), l.read().apply(l.min()), l.read().apply(l.max()),
                    l.read().apply(l.step()), l.read().apply(l.current()), reading.getText(), slider.getValue(), tone,
                    slider.getMin(), slider.getMax(), slider.getBlockIncrement());
        });
    }

    /** What a dial says, by its key: its name, what it is of, its Ladder's buttons, reading and ends in the order drawn. */
    public List<String> dial(String key) throws Exception { return read(() -> words(dialNode(key))); }

    private Node dialNode(String key) {
        Node at = under(page(), n -> key.equals(n.getProperties().get(OpeningPolicies.DIAL_KEY)));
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

    /* ----- what is wrong with the page, and where it stands ----- */

    /**
     * What is wrong with the founding page in the window it has: words past the window's edge or their panel's side, words cut short, words over
     * words.
     */
    public List<String> faults() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Scene sc = stage.getScene();
            Node page = page();
            List<javafx.scene.text.Text> texts = new ArrayList<>();
            walk(page, n -> {
                if (!visible(n)) return;
                if (n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank() && !inTextBox(t)) {
                    texts.add(t);
                    Bounds b = t.localToScene(t.getLayoutBounds());
                    if (b.getMaxX() > sc.getWidth() + 1 || b.getMinX() < -1 || b.getMaxY() > sc.getHeight() + 1 || b.getMinY() < -1) {
                        out.add("past the window: \"" + t.getText() + "\"");
                    }
                    Node panel = panelOf(t, page);
                    if (panel != null) {
                        Bounds side = panel.localToScene(panel.getLayoutBounds());
                        if (b.getMaxX() > side.getMaxX() + 1 || b.getMinX() < side.getMinX() - 1 || b.getMaxY() > side.getMaxY() + 1 || b.getMinY() < side.getMinY() - 1) {
                            out.add("past its panel: \"" + t.getText() + "\"");
                        }
                    }
                }
                // A field's own words count too (REV-GLB1-B round 1, 14): what it holds, or its prompt while it holds nothing, against the width inside its padding.
                if (n instanceof javafx.scene.control.TextField f) {
                    String said = f.getText() == null || f.getText().isEmpty() ? f.getPromptText() : f.getText();
                    if (said != null && !said.isEmpty()) {
                        javafx.scene.text.Text probe = new javafx.scene.text.Text(said);
                        probe.setFont(f.getFont());
                        double room = f.getWidth() - f.getInsets().getLeft() - f.getInsets().getRight();
                        if (probe.getLayoutBounds().getWidth() > room + 1) {
                            out.add(String.format("wider than its field: \"%s\" is %.0f px in %.0f", said, probe.getLayoutBounds().getWidth(), room));
                        }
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

    /** The child of the page's host that a node stands in (the panel), or null when it stands in none. */
    private static Node panelOf(Node n, Node page) {
        for (Node p = n; p != null && p.getParent() != null; p = p.getParent()) if (p.getParent() == page) return p;
        return null;
    }

    /** The panels in the scene, left to right: {x, y, width, height} of each. */
    public List<double[]> panelBoxes() throws Exception {
        return read(() -> {
            List<double[]> out = new ArrayList<>();
            if (page() instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) if (visible(k)) out.add(box(k));
            return out;
        });
    }

    /** The buttons and links on show that stand even in part outside the window, by their words. */
    public List<String> buttonsOutside() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Scene sc = stage.getScene();
            walk(page(), n -> {
                if (!(n instanceof ButtonBase b) || !visible(b) || wordsOf(b) == null) return;
                Bounds a = b.localToScene(b.getLayoutBounds());
                if (a.getMinX() < -.5 || a.getMinY() < -.5 || a.getMaxX() > sc.getWidth() + .5 || a.getMaxY() > sc.getHeight() + .5) out.add(wordsOf(b));
            });
            return out;
        });
    }

    /** The window's size as its scene has it: {width, height}. */
    public double[] windowSize() throws Exception { return read(() -> new double[] {stage.getScene().getWidth(), stage.getScene().getHeight()}); }

    /** A button's box in the scene, {x, y, width, height}. */
    public double[] buttonBox(String words) throws Exception { return read(() -> box(control(words, true))); }

    /** How far anything on the page can scroll: 0 when it all stands whole. */
    public double scrollRoom() throws Exception {
        return read(() -> {
            double[] room = {0};
            walk(page(), n -> { if (n instanceof ScrollPane sp && visible(sp)) room[0] = Math.max(room[0], SteadyBench.run(sp)); });
            return room[0];
        });
    }

    private static double[] box(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()};
    }

    /** The page as drawn: every node under it by its class, words, style, box and state, a line each. */
    public List<String> drawn() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(page(), n -> {
                if (!visible(n)) return;   // what is hidden has no place worth holding still (a hidden label keeps the box it last had)
                if (n.getParent() != null && inTextBox(n.getParent())) return;   // a field's caret blinks: the field itself is read, not its insides
                double[] b = box(n);
                out.add(n.getClass().getSimpleName() + " " + (n instanceof Labeled l ? "\"" + l.getText() + "\"" : "") + " " + n.getStyle()
                        + String.format(" %.1f,%.1f %.1fx%.1f", b[0], b[1], b[2], b[3]) + (n.isDisabled() ? " off" : "") + (n.isVisible() ? "" : " hidden"));
            });
            return out;
        });
    }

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

    /** The page built again from nothing, as a first draw builds it: what an unchanged redraw is held equal to (REV-GLB1-B round 1, 16). */
    public void redrawNew() throws Exception { act(() -> ui.foundingScreen.rebuild()); }

    /** The whole scene measured, for SteadyBench.compare(): every node, so a node made, lost or moved by a redraw shows. */
    public SteadyBench.Shape shape() throws Exception { return read(() -> SteadyBench.measure(stage.getScene())); }

    /** The button or link with these words given the focus, as a click or Tab leaves it. */
    public void focus(String words) throws Exception { act(() -> control(words, true).requestFocus()); }

    /** The node that has the focus in the window: the node itself, for a harness to hold it the same across a redraw. */
    public Node focusOwner() throws Exception { return read(() -> stage.getScene().getFocusOwner()); }

    /** A dial's thumb dragged to a value and held there: its reading moves, and the hand is not let go (no release). */
    public void drag(String key, double value) throws Exception {
        act(() -> ((javafx.scene.control.Slider) under(dialNode(key), n -> n instanceof javafx.scene.control.Slider)).setValue(value));
    }

    /** The clock set running by its own switch, or paused. */
    public void clock(boolean run) throws Exception { act(() -> ui.setClockRunning(run)); }

    /** The window's input fence let down, as if it had heard no key: the window lost its focus with a key down, and that key's release went elsewhere. */
    public void letFenceDown() throws Exception { act(() -> ui.fence.forget()); }

    /** How often the title layer was emptied or filled while the window was drawn again: none, for a redraw that keeps the globe it stands on. */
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

    /* ----- presses ----- */

    /** A month played and the window redrawn, as the clock does it. */
    public void month() throws Exception { act(() -> { g.toggleNextMonth(); ui.redraw(); }); }

    /** A button or link pressed, by its words: the founding page's, the main screen's, or the city's. */
    public void press(String words) throws Exception { act(() -> control(words, true).fire()); }

    /** Start's dive waited out: whether the city's map came up within DIVE_MS. */
    public boolean waitForCity() throws Exception { return until(DIVE_MS, () -> screen().equals(mapScreen())); }

    /* ----- late answers, the globe's clicks and the exit's question (REV-GLB1-B round 1) ----- */

    private final List<Runnable> held = new ArrayList<>();

    /** The page's worker answers and the dive's landing held, to land when released (on), or run as they always do (off); what was held stays held. */
    public void holdAnswers(boolean on) throws Exception {
        read(() -> {
            ui.foundingScreen.holding(on ? r -> { synchronized (held) { held.add(r); } } : null);
            return null;
        });
    }

    /** How many answers are held. */
    public int held() {
        synchronized (held) { return held.size(); }
    }

    /** The held answers landed now, in the order they came, on the window's thread. */
    public void releaseHeld() throws Exception {
        act(() -> {
            List<Runnable> now;
            synchronized (held) {
                now = new ArrayList<>(held);
                held.clear();
            }
            for (Runnable r : now) r.run();
        });
    }

    /** Whether the globe is in a flight, and whether the page is in Start's dive. */
    public boolean flying() throws Exception { return read(() -> ((MenuGlobe) field("globe")).flying()); }
    public boolean diving() throws Exception { return read(() -> (Boolean) field("diving")); }

    /**
     * A click on the globe, dx and dy pixels from where the spot is drawn, as a player clicks it (pressed, released, clicked), once the globe is
     * still and has the spot in its picture. Whether the click was made.
     */
    public boolean clickGlobe(double dx, double dy) throws Exception {
        if (!until(20_000, () -> read(() -> {
            MenuGlobe globe = (MenuGlobe) field("globe");
            return !globe.flying() && globe.at((Double) field("spotLat"), (Double) field("spotLon")) != null;
        }))) return false;
        act(() -> {
            MenuGlobe globe = (MenuGlobe) field("globe");
            double[] at = globe.at((Double) field("spotLat"), (Double) field("spotLon"));
            for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
                Event.fireEvent(globe, new MouseEvent(type, at[0] + dx, at[1] + dy, 0, 0, MouseButton.PRIMARY, 1, false, false, false, false,
                        type == MouseEvent.MOUSE_PRESSED, false, false, true, false, true, null));
            }
        });
        return true;
    }

    /* ----- the globe's ground, its edge, its size and its zoom (REV-GLB1-B round 1, RC: findings 5, 10 and 12) ----- */

    /** What a notch of a mouse wheel scrolls, deltaY: what the platform gives (the globe's wheel zooms by the exponent of a share of it). */
    public static final double WHEEL_NOTCH = 40;

    private MenuGlobe globe() throws ReflectiveOperationException { return (MenuGlobe) field("globe"); }

    private static Object inGlobe(MenuGlobe globe, String name) throws ReflectiveOperationException {
        Field f = MenuGlobe.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(globe);
    }

    /** A click as a player makes it (pressed, released, clicked) on the globe at a point of its pane. */
    private static void clickAt(MenuGlobe globe, double x, double y) {
        for (javafx.event.EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
            Event.fireEvent(globe, new MouseEvent(type, x, y, 0, 0, MouseButton.PRIMARY, 1, false, false, false, false,
                    type == MouseEvent.MOUSE_PRESSED, false, false, true, false, true, null));
        }
    }

    /** The world the globe's picture on show was drawn on, as the page named it; null where it named none. */
    public ham.citybuildersim.World.Key globeKey() throws Exception { return read(() -> globe().shownKey()); }

    /** The globe's scale and its widest, km a pixel; and its closest, which every globe has. */
    public double globeKm() throws Exception { return read(() -> globe().kmPx()); }
    public double globeWidest() throws Exception { return read(() -> globe().widest()); }
    public static double globeClosest() { return MenuGlobe.LEAST_KM_PX; }

    /** How close a pick opens the globe, km a pixel. */
    public static double pickedKm() { return MenuGlobe.PICK_KM_PX; }

    /** Whether the globe is still, its picture on show is the camera's (drawn for its size and its view), and the spot is in it. */
    private boolean globeReady() throws ReflectiveOperationException {
        MenuGlobe globe = globe();
        ham.citybuildersim.GlobeFrame drawn = (ham.citybuildersim.GlobeFrame) inGlobe(globe, "drawn"), camera = (ham.citybuildersim.GlobeFrame) inGlobe(globe, "camera");
        return !globe.flying() && drawn != null && camera != null && drawn.width() == camera.width() && drawn.height() == camera.height()
                && drawn.centreLat() == camera.centreLat() && drawn.centreLon() == camera.centreLon() && drawn.kmPx() == camera.kmPx()
                && globe.at((Double) field("spotLat"), (Double) field("spotLon")) != null;
    }

    /** Waits for the globe to be still with its picture on show the camera's and the spot in it: whether it was. */
    public boolean globeStill() throws Exception { return until(20_000, () -> read(this::globeReady)); }
    /**
     * A click on the globe at a point of its picture - (ix, iy) pixels from the picture's top-left corner, so ix below 0 is left of it - once the
     * globe is still. Whether the click was made.
     */
    public boolean clickGlobeImage(double ix, double iy) throws Exception {
        if (!globeStill()) return false;
        act(() -> clickAt(globe(), (Double) inGlobe(globe(), "left") + ix, iy));
        return true;
    }

    /**
     * The globe made `scale` times larger, as a window made larger does it (its pane resized and laid out, so the picture drawn for the old size is
     * stretched over the new one and the new picture is yet to come), and, in that same turn, a click at the point that is the fraction (fx, fy) of
     * the picture across and down. The place the picture drawn for the old size has at that fraction, before the change: where the click is to land;
     * null when the globe was not still.
     */
    public double[] resizeGlobeAndClick(double scale, double fx, double fy) throws Exception {
        if (!globeStill()) return null;
        double[][] ground = {null};
        act(() -> {
            MenuGlobe globe = globe();
            ham.citybuildersim.GlobeFrame was = (ham.citybuildersim.GlobeFrame) inGlobe(globe, "camera");
            ground[0] = globe.latLonAt((Double) inGlobe(globe, "left") + fx * was.width(), fy * was.height());
            globe.resize(globe.getWidth() * scale, globe.getHeight() * scale);
            globe.requestLayout();
            globe.layout();
            ham.citybuildersim.GlobeFrame now = (ham.citybuildersim.GlobeFrame) inGlobe(globe, "camera");
            clickAt(globe, (Double) inGlobe(globe, "left") + fx * now.width(), fy * now.height());
        });
        return ground[0];
    }

    /** The globe's zoom button with these words ("+" or "-"); null with none. */
    private Button zoomButton(String glyph) throws ReflectiveOperationException {
        Button[] at = {null};
        walk(ui.titleContent(), n -> { if (at[0] == null && n instanceof Button b && glyph.equals(b.getText()) && inGlobeTree(n)) at[0] = b; });
        return at[0];
    }

    private boolean inGlobeTree(Node n) {
        for (Node p = n; p != null; p = p.getParent()) if (p instanceof MenuGlobe) return true;
        return false;
    }

    /** Whether the globe on the title layer has a zoom button with these words that is on show, and its tooltip's words (null with none). */
    public boolean hasZoomButton(String glyph) throws Exception { return read(() -> zoomButton(glyph) != null && visible(zoomButton(glyph))); }
    public String zoomTip(String glyph) throws Exception {
        return read(() -> zoomButton(glyph) == null || zoomButton(glyph).getTooltip() == null ? null : zoomButton(glyph).getTooltip().getText());
    }

    /** A zoom button's box in the scene, {x, y, width, height}. */
    public double[] zoomBox(String glyph) throws Exception { return read(() -> box(zoomButton(glyph))); }

    /** A zoom button pressed so many times, in one turn; whether there was one. */
    public boolean pressZoom(String glyph, int times) throws Exception {
        if (!read(() -> zoomButton(glyph) != null)) return false;
        act(() -> { for (int i = 0; i < times; i++) zoomButton(glyph).fire(); });
        return true;
    }

    /** The wheel turned on the globe's centre by this deltaY (a notch is WHEEL_NOTCH; positive is closer), as a player's hand does it. */
    public void wheel(double deltaY) throws Exception {
        act(() -> {
            MenuGlobe globe = globe();
            ham.citybuildersim.GlobeFrame camera = (ham.citybuildersim.GlobeFrame) inGlobe(globe, "camera");
            double x = (Double) inGlobe(globe, "left") + camera.width() / 2, y = camera.height() / 2;
            Event.fireEvent(globe, new javafx.scene.input.ScrollEvent(javafx.scene.input.ScrollEvent.SCROLL, x, y, 0, 0, false, false, false, false, false, false,
                    0, deltaY, 0, deltaY, javafx.scene.input.ScrollEvent.HorizontalTextScrollUnits.NONE, 0, javafx.scene.input.ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
        });
    }

    /** The focus put on the globe, or on one of the page's fields by its name in the page (nameField, searchField). */
    public void focusGlobe() throws Exception { act(() -> globe().requestFocus()); }
    public void focusField(String name) throws Exception { act(() -> ((Node) field(name)).requestFocus()); }
    public boolean globeFocused() throws Exception { return read(() -> stage.getScene().getFocusOwner() == globe()); }

    /** How many zoom buttons ("+" and "-") the title layer shows: the founding page's globe has two, the main screen's none. */
    public int zoomButtonsShown() throws Exception {
        return read(() -> {
            int[] n = {0};
            walk(ui.titleContent(), x -> { if (x instanceof Button b && ("+".equals(b.getText()) || "-".equals(b.getText())) && inGlobeTree(b) && visible(b)) n[0]++; });
            return n[0];
        });
    }
    /** What the search field holds, and a search typed into it. */
    public String searchShown() throws Exception { return read(() -> ((javafx.scene.control.TextField) field("searchField")).getText()); }
    public void typeSearch(String words) throws Exception { act(() -> ((javafx.scene.control.TextField) field("searchField")).setText(words)); }

    public void quickStart() throws Exception { act(() -> ui.foundingScreen.quickStart()); }
    public Founding choices() throws Exception { return read(() -> ui.foundingScreen.choices()); }

    public void picture() throws Exception {
        act(() -> ui.foundingScreen.showPicture(new MenuGlobe(List.of(), (v, c) -> { }),
                Founding.DEFAULT_WORLD_SEED, OpeningPolicies.Choice.NONE, false));
    }

    private TextInputControl moneyInput(String id) {
        return (TextInputControl) page().lookup("#" + id);
    }

    public void focusMoney(String id) throws Exception { act(() -> moneyInput(id).requestFocus()); }
    public String moneyText(String id) throws Exception { return read(() -> moneyInput(id).getText()); }
    public void typeMoney(String id, String text) throws Exception { act(() -> moneyInput(id).setText(text)); }

    public void typeTreasury(String millions) throws Exception {
        act(() -> ((javafx.scene.control.TextField) under(page(), n -> n instanceof javafx.scene.control.TextField f
                && "treasury, US$ millions".equals(f.getPromptText()))).setText(millions));
    }

    /** The window retains FoundingScreen across visits. No detached page should remain on it. */
    public boolean releasedFoundingPage() throws Exception {
        return read(() -> field("host") == null && field("rateField") == null && field("nameField") == null
                && field("searchField") == null && field("moneyField") == null && field("codeField") == null
                && field("signField") == null && field("currencyLine") == null && field("primary") == null
                && ((java.util.Map<?, ?>) field("cardFigures")).isEmpty());
    }

    /** The world's seed field (More options open) typed into, and the seed the page holds. */
    public void typeSeed(String seed) throws Exception { act(() -> ((javafx.scene.control.TextField) field("seedField")).setText(seed)); }
    public String worldSeed() throws Exception { return read(() -> (String) field("worldSeed")); }

    /** The path's seed typed into its field (More options open), as a player types one. */
    public void typePathSeed(String seed) throws Exception { act(() -> ((javafx.scene.control.TextField) field("pathSeedField")).setText(seed)); }

    /** Every control on the page a player can use now: its words, or its kind for a field and an (i). */
    public List<String> usable() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(page(), n -> {
                if (!(n instanceof ButtonBase || n instanceof TextInputControl) || !visible(n) || n.isDisabled()) return;
                out.add(n instanceof ButtonBase b && wordsOf(b) != null ? wordsOf(b) : n.getClass().getSimpleName());
            });
            return out;
        });
    }

    /** Start pressed and, in the same turn, a spot picked as a late answer or a search's hit would pick it. */
    public void startAndPick(String start, double lat, double lon) throws Exception {
        act(() -> {
            control(start, true).fire();
            ui.foundingScreen.pick(lat, lon, true);
        });
    }

    /** The quit question asked, answered with Cancel, and whether it is up. */
    public void askQuit() throws Exception { act(() -> ui.showQuitDialog()); }
    public void answerQuit() throws Exception { act(() -> ui.closeQuitDialog()); }
    public boolean quitAsked() throws Exception { return read(() -> ui.replayDialog() != null); }

    /** Where the presses look: the founding page's panels while it is up, the title layer on another menu, else the page in the city's sheet. */
    private Node page() {
        if (FoundingScreen.SCREEN.equals(ui.currentScreen)) {
            try {
                if (field("host") instanceof Node host) return host;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        return root();
    }

    private Node root() { return ui.replayGameMenuUp() ? ui.titleContent() : ui.frame.sheet; }

    /** The page beside the panel while one is docked there and no menu is up, else null (UX23: a promise's page docks beside Policy's list, its cards there). */
    private Node dock() { return !ui.replayGameMenuUp() && ui.frame.dock.showing() ? ui.frame.dock.box : null; }

    /** The first node that is, on the page in the sheet or the menu (page()), then in the page docked beside the panel. */
    private Node onShow(java.util.function.Predicate<Node> is) {
        Node at = under(page(), is);
        return at != null || dock() == null ? at : under(dock(), is);
    }

    /** The button or link with these words that is on show; null (or a thrown fault) with none. */
    private ButtonBase control(String words, boolean must) {
        ButtonBase[] at = {null};
        walk(page(), n -> { if (at[0] == null && n instanceof ButtonBase b && visible(b) && words.equals(wordsOf(b))) at[0] = b; });
        if (at[0] == null && dock() != null) walk(dock(), n -> { if (at[0] == null && n instanceof ButtonBase b && words.equals(wordsOf(b))) at[0] = b; });
        if (at[0] == null && must) throw new IllegalStateException("no button " + words);
        return at[0];
    }

    /** A button's words: its own, or the first label of its graphic (the main menu's buttons). */
    private static String wordsOf(ButtonBase b) {
        if (b.getText() != null && !b.getText().isEmpty()) return b.getText();
        List<String> in = new ArrayList<>();
        if (b.getGraphic() != null) walk(b.getGraphic(), n -> { if (n instanceof Labeled l && l.getText() != null) in.add(l.getText()); });
        return in.isEmpty() ? null : in.get(0);
    }

    /** A dial's + or − pressed so many times, the dial found by its card's title. */
    public void step(String card, String glyph, int times) throws Exception {
        for (int i = 0; i < times; i++) act(() -> {
            Button b = (Button) under(cardOf(card), n -> n instanceof Button k && glyph.equals(k.getText()));
            if (b == null || b.isDisabled()) throw new IllegalStateException(card + "'s " + glyph + " is " + (b == null ? "absent" : "off"));
            b.fire();
        });
    }

    /** Whether these exact words are visible in the panel or its dock. */
    public boolean says(String word) throws Exception { return read(() -> words(page()).contains(word) || dock() != null && words(dock()).contains(word)); }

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

    /** The Policy slider's visible reading carries its range and step. */
    public String cardRange(String title) throws Exception {
        return read(() -> {
            Node slider = under(cardOf(title), n -> n instanceof javafx.scene.control.Slider && PagePictures.shown(n));
            if (slider == null || !(slider.getProperties().get("kept.reading") instanceof Labeled reading)
                    || !PagePictures.shown(reading)) return null;
            javafx.scene.control.Tooltip tip = Kept.tipOf(reading);
            return tip == null ? null : tip.getText();
        });
    }

    /** A card's own action pressed (its "Set ..." on the policy screen), by the first of its words. */
    public void action(String starts) throws Exception {
        act(() -> click(onShow(n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts)))));
    }

    /** Whether a card's own action stands anywhere on the page, by the first of its words. */
    public boolean hasAction(String starts) throws Exception {
        return read(() -> onShow(n -> n instanceof Pieces.ActionButton && words(n).stream().anyMatch(w -> w.startsWith(starts))) != null);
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

    private static boolean visible(Node n) {
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return true;
    }

    private static boolean inTextBox(Node n) {
        for (Node p = n; p != null; p = p.getParent()) if (p instanceof TextInputControl) return true;
        return false;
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
