package ham.citybuildersim.ui;

import ham.citybuildersim.FirstHour;
import ham.citybuildersim.Founding;
import ham.citybuildersim.Game;
import ham.citybuildersim.GameVersion;
import ham.citybuildersim.Notice;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as
 * every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box
 * read and pressed, and pictured for the notes.
 */
public final class LaunchNoteBench {

    /** How long a press is left before the window is read (ms). */
    static final int ARRIVE_MS = 150;

    private UserInterface ui;
    private Stage stage;

    /** The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. */
    public LaunchNoteBench(Game g, boolean launched, double width, double height) throws Exception {
        FollowBench.fx(() -> {
            ui = new UserInterface(g, launched);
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

    /** The gap between the main menu column's rows, as it is placed now (the column is Quit's parent), or NaN with no Quit (SCW1, MFT1). */
    public double menuGap() throws Exception {
        return read(() -> find("Quit") != null && find("Quit").getParent() instanceof javafx.scene.layout.VBox v ? v.getSpacing() : Double.NaN);
    }

    /** The mockups' gap, from which a short window closes it (UserInterface.MENU_GAP). */
    public static double menuGapWide() { return UserInterface.MENU_GAP; }

    /** The least a short window closes it to (UserInterface.MENU_GAP_LEAST). */
    public static double menuGapLeast() { return UserInterface.MENU_GAP_LEAST; }

    /** Whether the entire version label fits at the foot, below the menu column. */
    public boolean versionBelowMenu() throws Exception {
        return read(() -> {
            Button quit = find("Quit");
            if (quit == null) return false;
            Node column = quit.getParent();
            double foot = column.localToScene(column.getLayoutBounds()).getMaxY();
            boolean[] below = {false};
            walk(page(), n -> {
                if (visible(n) && n instanceof Label label && GameVersion.VERSION.equals(label.getText())) {
                    Bounds bounds = n.localToScene(n.getLayoutBounds());
                    below[0] = bounds.getMinX() >= 0 && bounds.getMaxX() <= stage.getScene().getWidth()
                            && bounds.getMinY() > foot && bounds.getMaxY() <= stage.getScene().getHeight();
                }
            });
            return below[0];
        });
    }

    /** Why JavaFX cannot start here, or null when it is up. */
    public static String startJavaFx() {
        return FollowBench.startJavaFx();
    }

    /** The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). */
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

    /* ----- the names the harness asserts against ----- */

    public static String noteScreen() { return LaunchNoteScreen.SCREEN; }
    public static String feedbackScreen() { return FeedbackScreen.SCREEN; }
    public static List<String> gameMenus() { return UserInterface.GAME_MENUS; }

    /* ----- the demo's end (CAP1, DemoCapCheck): a played city, the real clock and its play button ----- */

    public static String demoEndScreen() { return DemoEndScreen.SCREEN; }

    /** Every address the closing screen's store button was asked to open this run. */
    public static List<String> storeOpened() { return List.copyOf(DemoEndScreen.opened); }

    /**
     * The closing screen's browser swapped for a list, for the rest of this JVM: what the list holds is
     * every address that reached the browser's door. No real browser opens after this call.
     */
    public static List<String> countBrowser() {
        List<String> handed = new java.util.concurrent.CopyOnWriteArrayList<>();
        DemoEndScreen.browser = (ui, address) -> handed.add(address);
        return handed;
    }

    /**
     * The tutorial begun as the menu's Tutorial begins it, walked by Next to its last card and its button pressed (Run the city, past the
     * founding): the screen on show after (DemoCapCheck 6, REV-TOUR2 9).
     */
    public String tourToItsEnd() throws Exception {
        act(() -> ui.tour.start());
        while (read(() -> ui.tour.up() && ui.tour.index() + 1 < ui.tour.count())) act(() -> ui.tour.next());
        act(() -> ui.tour.press());
        return screen();
    }

    /** The game's own city opened in the window as it stands, as a load opens it (FrameBench's way in). */
    public void openPlayed() throws Exception {
        act(() -> {
            PagePictures.call(ui, "anotherCity");
            PagePictures.call(ui, "openCity");
        });
    }

    /** The clock's speed set to its top rung, as the ladder's last click sets it. */
    public void fastest() throws Exception { act(() -> ui.speedIndex = UserInterface.SPEEDS.length - 1); }

    /** The header's play button pressed, the control a player presses (FollowBench.clockButton's way to it). */
    public void play() throws Exception {
        act(() -> {
            Button play = null;
            for (Node n : ui.header.getChildren()) {
                if (play == null && Boolean.TRUE.equals(n.getProperties().get(FollowRules.DROP)) && n instanceof Parent p) {
                    for (Node k : p.getChildrenUnmodifiable()) if (play == null && k instanceof Button b) play = b;
                }
            }
            if (play == null) throw new IllegalStateException("no play button in the header");
            play.fire();
        });
    }

    /** Whether the clock runs. */
    public boolean clockRunning() throws Exception { return read(() -> ui.clockRunning); }

    /** Waits until the clock stops itself or the time is up; whether it stopped. */
    public boolean waitClockStops(long ms) throws Exception {
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (!clockRunning()) { settle(); return true; }
            Thread.sleep(50);
        }
        return false;
    }

    /** The header's words on show, the line under the clock among them. */
    public List<String> headerWords() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.header, n -> {
                if (visible(n) && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText());
            });
            return out;
        });
    }

    /** The header's labels whose words are cut short on show (faults()' rule, for the strip). */
    public List<String> headerCut() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.header, n -> {
                if (!visible(n) || !(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank()) return;
                for (Node c : l.getChildrenUnmodifiable()) {
                    if (c instanceof javafx.scene.text.Text t && !t.getText().replace("\n", " ").equals(l.getText().replace("\n", " "))) out.add(l.getText());
                }
            });
            return out;
        });
    }

    /** The window made this size, and laid out. */
    public void size(double width, double height) throws Exception {
        act(() -> {
            stage.setWidth(width);
            stage.setHeight(height);
        });
    }

    /** The History tab's screen opened, as its rail button opens it. */
    public void history() throws Exception { act(() -> ui.historyScreen.showHistoryMenu()); }

    /* ----- the window's first screen, and a city ----- */

    /** The first screen drawn again as start() draws it, with the switch given (UserInterface.opening). */
    public void opening(boolean noteOn) throws Exception { act(() -> ui.opening(noteOn)); }

    /**
     * A city founded with these choices and opened as it stands, nothing promised (ui.foundCity() opens the city itself since GLB1-B, as
     * OpeningBench.found's way in), and the tutorial's offer, which a player's window raises on the founded city (TOUR1), skipped as a
     * player skips it, with one press of Skip. Whether the
     * offer was up on the city, and one press of Skip put it away and left no stop up: a bench's window raises none, so false there.
     */
    public boolean openCity(Founding choices) throws Exception {
        act(() -> ui.foundCity(choices));
        boolean offered = read(() -> ui.tour.offering());
        if (offered) act(() -> {
            Button[] hit = {null};
            walk(ui.tour.card(), n -> { if (hit[0] == null && n instanceof Button b && FirstHour.SKIP.equals(b.getText())) hit[0] = b; });
            if (hit[0] == null) throw new IllegalStateException("no button \"" + FirstHour.SKIP + "\" on the offer");
            hit[0].fire();
        });
        return offered && !read(() -> ui.tour.up());
    }

    /** The main menu, as Esc opens it. */
    public void menu() throws Exception { act(() -> ui.showMainMenu()); }

    /* ----- readings ----- */

    private <T> T read(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** The screen on show (UserInterface.currentScreen). */
    public String screen() throws Exception { return read(() -> ui.currentScreen); }

    /** Whether a city is open in the window. */
    public boolean cityOpen() throws Exception { return read(() -> ui.replayCityOpen()); }

    /** Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. */
    public List<String> words() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(page(), n -> {
                if (!visible(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText());
            });
            return out;
        });
    }

    /** Whether a button with these words is on show. */
    public boolean hasButton(String words) throws Exception { return read(() -> find(words) != null); }

    /** Whether the button with these words is the one Enter presses. */
    public boolean isDefault(String words) throws Exception { return read(() -> find(words) != null && find(words).isDefaultButton()); }

    /** Whether the button with these words can be pressed. */
    public boolean enabled(String words) throws Exception { return read(() -> find(words) != null && !find(words).isDisabled()); }

    /** Whether the page on show is drawn over the title's backdrop (no city open) rather than in the middle column. */
    public boolean overBackdrop() throws Exception { return read(() -> page() == ui.titleContent()); }

    /** What the box's text and contact hold, and what its status says (null when it says nothing). */
    public String typed() throws Exception { return read(() -> ui.feedbackScreen.area().getText()); }
    public String contactTyped() throws Exception { return read(() -> ui.feedbackScreen.contactField().getText()); }
    public String status() throws Exception {
        return read(() -> ui.feedbackScreen.status().isVisible() ? ui.feedbackScreen.status().getText() : null);
    }
    public boolean sending() throws Exception { return read(() -> ui.feedbackScreen.sending()); }

    /**
     * What is wrong with the page in the window it has: words past the window's side or foot, words cut
     * short, words over words (OpeningBench.faults' rules, for the whole page on show).
     */
    public List<String> faults() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Scene sc = stage.getScene();
            List<javafx.scene.text.Text> texts = new ArrayList<>();
            walk(page(), n -> {
                if (!visible(n)) return;
                if (n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank() && !inTextBox(t)) {
                    texts.add(t);
                    Bounds b = t.localToScene(t.getLayoutBounds());
                    if (b.getMaxX() > sc.getWidth() + 1 || b.getMinX() < -1 || b.getMaxY() > sc.getHeight() + 1 || b.getMinY() < -1) {
                        out.add("past the window: \"" + t.getText() + "\"");
                    }
                }
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) {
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
                    double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                    double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                    if (w > 2 && h > 4) out.add("over each other: \"" + texts.get(i).getText() + "\" and \"" + texts.get(j).getText() + "\"");
                }
            }
            return out;
        });
    }

    /** Whether the screen's thread is free: a task put on it now runs within so many milliseconds. */
    public boolean fxFree(long ms) throws Exception {
        CountDownLatch ran = new CountDownLatch(1);
        Platform.runLater(ran::countDown);
        return ran.await(ms, TimeUnit.MILLISECONDS);
    }

    /** The name of the screen's thread. */
    public static String fxThread() throws Exception { return FollowBench.fx(() -> Thread.currentThread().getName()); }

    /* ----- presses ----- */

    /** The button with these words pressed. */
    public void press(String words) throws Exception {
        act(() -> {
            Button b = find(words);
            if (b == null) throw new IllegalStateException("no button \"" + words + "\" on show");
            b.fire();
        });
    }

    /** The shared confirmation above an already focused main-menu button. */
    public void confirmFrom(String words) throws Exception {
        act(() -> {
            find(words).requestFocus();
            ui.confirm("Test confirmation", "Confirm to continue", List.of(), "Confirm", () -> { });
        });
    }

    public void dialogKey(KeyCode key, boolean shift) throws Exception {
        act(() -> {
            Node focus = stage.getScene().getFocusOwner();
            if (focus != null) javafx.event.Event.fireEvent(focus, new KeyEvent(KeyEvent.KEY_PRESSED,
                    KeyEvent.CHAR_UNDEFINED, "", key, shift, false, false, false));
        });
    }

    public String focusedButton() throws Exception {
        return read(() -> stage.getScene().getFocusOwner() instanceof Button b ? buttonWords(b) : "");
    }

    /** Open a letter through its heading, on the live Letters page. */
    public void openLetter(Notice notice) throws Exception {
        act(() -> {
            ui.game.getInbox().restoreFrom(List.of(notice));
            ui.alertsScreen.openLetters();
            Node[] heading = new Node[1];
            walk(page(), n -> {
                if (n instanceof Label label && label.getText().endsWith(notice.getTitle())) {
                    for (Node p = n.getParent(); p != null; p = p.getParent()) {
                        if (p.getOnMouseClicked() == null) continue;
                        heading[0] = p;
                        break;
                    }
                }
            });
            if (heading[0] == null) throw new IllegalStateException("no letter heading: " + notice.getTitle());
            FrameBench.click(heading[0]);
        });
    }

    /** The button with these words pressed on the screen's thread, not waited for: the press goes on while the caller reads. */
    public void pressLater(String words) {
        Platform.runLater(() -> {
            Button b = find(words);
            if (b != null) b.fire();
        });
    }

    /**
     * What the button with these words stands over: every other button whose face it overlaps, and every
     * word outside it that it covers, and whether it is inside the window. The overlap rule in faults()
     * reads words only, and a button's face is no word.
     */
    public List<String> over(String words) throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Button me = find(words);
            if (me == null) return List.of("no button \"" + words + "\"");
            Bounds a = me.localToScene(me.getLayoutBounds());
            Scene sc = stage.getScene();
            if (a.getMinX() < 0 || a.getMinY() < 0 || a.getMaxX() > sc.getWidth() || a.getMaxY() > sc.getHeight()) out.add("past the window");
            walk(page(), n -> {
                if (!visible(n) || n == me || isIn(n, me) || isIn(me, n)) return;
                boolean button = n instanceof Button, word = n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank() && !inTextBox(n);
                if (!button && !word) return;
                Bounds b = n.localToScene(n.getLayoutBounds());
                double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                if (w > 0 && h > 0) out.add(button ? "over the button \"" + buttonWords((Button) n) + "\"" : "over \"" + ((javafx.scene.text.Text) n).getText() + "\"");
            });
            return out;
        });
    }

    private static boolean isIn(Node n, Node in) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p == in) return true;
        return false;
    }

    /** Words typed into the box, as a paste puts them: through its limit. */
    public void type(String words) throws Exception { act(() -> { ui.feedbackScreen.area().clear(); ui.feedbackScreen.area().replaceSelection(words); }); }
    public void typeContact(String words) throws Exception { act(() -> { ui.feedbackScreen.contactField().clear(); ui.feedbackScreen.contactField().replaceSelection(words); }); }

    /** Whether the box's words and contact can be changed now. */
    public boolean editable() throws Exception {
        return read(() -> ui.feedbackScreen.area().isEditable() && ui.feedbackScreen.contactField().isEditable());
    }

    /**
     * Letters as the keyboard sends them, pressed, typed and released, to what has the keys (the box's words
     * when it is on show, else the page): what the scene's filters, the input log's among them, see.
     */
    public void keys(String letters) throws Exception {
        act(() -> {
            Node to = ui.feedbackScreen.area() != null && ui.feedbackScreen.area().getScene() != null ? ui.feedbackScreen.area() : stage.getScene().getRoot();
            for (char ch : letters.toCharArray()) {
                String s = String.valueOf(ch);
                javafx.scene.input.KeyCode code = javafx.scene.input.KeyCode.getKeyCode(s.toUpperCase());
                javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED,
                        javafx.scene.input.KeyEvent.CHAR_UNDEFINED, s, code, false, false, false, false));
                javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_TYPED,
                        s, "", javafx.scene.input.KeyCode.UNDEFINED, false, false, false, false));
                javafx.event.Event.fireEvent(to, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED,
                        javafx.scene.input.KeyEvent.CHAR_UNDEFINED, s, code, false, false, false, false));
            }
        });
    }

    /** The city on show recorded (its folder the scratch city's), up to so many ms for the input log to open; whether it did. */
    public boolean record(long ms) throws Exception {
        read(() -> { ui.game.setRecording(true); return null; });
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (read(() -> recorder().isOpen())) return true;
            Thread.sleep(20);
        }
        return false;
    }

    /** The recording stopped and its input log closed: the words of every key it kept, pressed or released, in order ("" for a key with none). */
    public List<String> loggedKeys() throws Exception {
        java.nio.file.Path folder = read(() -> {
            java.nio.file.Path f = ui.game.recordingFolder();
            ui.game.setRecording(false);
            recorder().close();
            return f;
        });
        List<String> keys = new ArrayList<>();
        for (java.nio.file.Path sitting : ham.citybuildersim.InputLog.sittings(folder))
            for (ham.citybuildersim.InputLog.Event e : ham.citybuildersim.InputLog.read(sitting))
                if (e.kind() == ham.citybuildersim.InputLog.Kind.KEY_DOWN || e.kind() == ham.citybuildersim.InputLog.Kind.KEY_UP)
                    keys.add(e.words() == null ? "" : e.words());
        return keys;
    }

    private InputRecorder recorder() throws Exception {
        Field f = UserInterface.class.getDeclaredField("inputRecorder");
        f.setAccessible(true);
        return (InputRecorder) f.get(ui);
    }

    /** Send pressed, and the answer waited for, up to so many milliseconds; whether it came. */
    public boolean sendAndWait(long ms) throws Exception {
        press("Send");
        return waitAnswer(ms);
    }

    /** The answer to a send already pressed waited for, up to so many milliseconds; whether it came. */
    public boolean waitAnswer(long ms) throws Exception {
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (!sending()) { settle(); return true; }
            Thread.sleep(20);
        }
        return false;
    }

    /** The window as it stands, as a PNG (the notes' pictures). */
    public void picture(File file) throws Exception {
        javafx.scene.image.WritableImage img = read(() -> stage.getScene().snapshot(null));
        PagePictures.png(img, file);
    }

    /* ----- the machinery ----- */

    /** The page on show: the title layer's content while it is over the window, else the middle column (showTitleLayer takes the layer off). */
    private Node page() {
        return ui.titleContent() != null && ui.titleContent().getScene() != null ? ui.titleContent() : ui.rootMenu;
    }

    private Button find(String words) {
        Button[] hit = new Button[1];
        walk(page(), n -> {
            if (hit[0] == null && visible(n) && n instanceof Button b && words.equals(buttonWords(b))) hit[0] = b;
        });
        return hit[0];
    }

    /** A button's words: its own, or the first label of its graphic (the main menu's buttons). */
    private static String buttonWords(Button b) {
        if (b.getText() != null && !b.getText().isEmpty()) return b.getText();
        List<String> in = new ArrayList<>();
        if (b.getGraphic() != null) walk(b.getGraphic(), n -> { if (n instanceof Labeled l && l.getText() != null) in.add(l.getText()); });
        return in.isEmpty() ? null : in.get(0);
    }

    private static boolean visible(Node n) {
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return true;
    }

    private static boolean inTextBox(Node n) {
        for (Node p = n; p != null; p = p.getParent()) if (p instanceof TextInputControl) return true;
        return false;
    }

    private interface Act { void run() throws Exception; }

    private void act(Act a) throws Exception {
        FollowBench.fx(() -> { a.run(); return null; });
        Thread.sleep(ARRIVE_MS);
        settle();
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
