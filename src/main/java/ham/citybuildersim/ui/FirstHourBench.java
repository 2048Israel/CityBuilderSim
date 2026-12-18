package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.FirstHour;
import ham.citybuildersim.Founding;
import ham.citybuildersim.Game;
import ham.citybuildersim.GamePrefs;
import ham.citybuildersim.TaxPolicy;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
 * The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a
 * scratch city; the main menu's New city, the founding page's spot, name and card, and its second step's (the starting policies)
 * buttons read, pressed and pictured; what is on show checked against the window. Section 3's readings of the advice box
 * (the console's quick-build wing) are here too: the next step's words and whether they are a link, the clock, the
 * seen steps, a click on the words, and what is wrong with the console.
 *
 * WHY. The first hour's pages are a player's first minutes, so they are held in the window a player has: the founding
 * page opened as New city opens it, and its second step as Next opens it. LaunchNoteBench's ways (a window at a
 * size, launched or as a bench; words, presses, faults, what a button stands over) are borrowed here with the founding
 * page's own state read through its fields, as OpeningBench reads it; later slices of the batch add the tour's and
 * the advice box's readings to this class. A text in a scroller is measured as far as the scroller shows it: a page
 * that scrolls by design (the founding page in a short window) is not faulted for the part it scrolls away.
 */
public final class FirstHourBench {

    /** How long a press is left before the window is read (ms). */
    static final int ARRIVE_MS = 50;

    /** How long the screen's thread is polled between readings of a wait (ms). */
    static final int POLL_MS = 50;

    private UserInterface ui;
    private Stage stage;

    /** The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. */
    public FirstHourBench(Game g, boolean launched, double width, double height) throws Exception {
        FollowBench.fx(() -> {
            ui = new UserInterface(g, launched);
            ui.exitSeam = code -> exits.incrementAndGet();   // (SVS1 REV #11) a bench's window never ends the JVM: its exits are counted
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
        if (read(() -> frame()[0] + frame()[1]) > 0) resize(width, height);
    }

    /** What a window started with no game showed (SVS1 REV round 2 #8): its title, every text on it, whether it made a Game, its exits. */
    public record Started(String title, List<String> words, boolean madeGame, int exits) { }

    /** What the second copy's window says (UserInterface.ALREADY_RUNNING). */
    public static String alreadyRunningWords() {
        return UserInterface.ALREADY_RUNNING;
    }

    /**
     * A window started as a player's launch starts it, with no game (UserInterface()), on a scratch folder (UserInterface.launchFiles),
     * read and put away: FirstHourCheck 12 starts it with the launcher's claim IN_USE (SVS1 REV round 2 #8). Nothing on it is pressed:
     * the second copy's Close ends JavaFX.
     */
    public static Started startedWithNoGame(ham.citybuildersim.GameFiles files) throws Exception {
        return FollowBench.fx(() -> {
            UserInterface ui = new UserInterface();
            ui.launchFiles = files;
            java.util.concurrent.atomic.AtomicInteger exits = new java.util.concurrent.atomic.AtomicInteger();
            ui.exitSeam = code -> exits.incrementAndGet();
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setOpacity(0);
            stage.setX(-5000);
            try {
                ui.start(stage);
                List<String> words = new ArrayList<>();
                if (stage.getScene() != null) textsIn(stage.getScene().getRoot(), words);
                return new Started(stage.getTitle(), List.copyOf(words), ui.game != null, exits.get());
            } finally {
                stage.close();
            }
        });
    }

    /** Every text on a labelled node under {@code node}, in the scene's order. */
    private static void textsIn(Node node, List<String> into) {
        if (node instanceof Labeled labeled && labeled.getText() != null && !labeled.getText().isEmpty()) into.add(labeled.getText());
        if (node instanceof Parent parent) for (Node child : parent.getChildrenUnmodifiable()) textsIn(child, into);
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

    /** The same card supplies both the narrow button and the wide one. */
    public record Order(String action, String shortfall, String words) {}

    public static Order recommendation(Game game, BuildAdvice.Suggestion suggestion) {
        var card = new UserInterface(game).buildScreen.cardWords(suggestion);
        return new Order(card.press().look().name(), card.shortfall(), card.does());
    }

    /* ----- the names the harness asserts against ----- */

    public static String noteScreen() { return LaunchNoteScreen.SCREEN; }
    public static String foundingScreen() { return FoundingScreen.SCREEN; }
    /** The founding page's step on show: 1, where and the money; 2, the starting policies (the tutorial's route has the first only). */
    public int foundingStep() throws Exception { return read(() -> (Integer) field("step")); }
    /** The tour's layer by the name describe() gives it. */
    public static String tourLayerId() { return Tour.LAYER_ID; }
    public static String mapScreen() { return Frame.GROUND; }

    /** The screens the advice's steps open, by the names clearMenu() is given: Build's, Policy's, the Finances tab's (whose Borrow area is financeArea()) and City History's. */
    public static String growthWords(double factor) { return BuildScreen.growthWords(factor); }

    public static String buildScreen() { return BuildScreen.SCREEN; }
    public static String policyScreen() { return "showPolicyMenu"; }
    public static String financesScreen() { return "showFinanceMenu"; }
    public static String historyScreen() { return "showHistoryMenu"; }

    /** The width the advice's next step is broken at where the row has the room (BottomConsole.NEXT_WIDTH). */
    public static double nextWidth() { return BottomConsole.NEXT_WIDTH; }

    /** The height a wing stands in the console (BottomConsole.WING_TALL): the caption's line and the words under it are all of it. */
    public static double wingTall() { return BottomConsole.WING_TALL; }

    /** The five dials the opening policies read, by their keys (OpeningPolicies.DIALS). */
    public static List<String> dialKeys() { return OpeningPolicies.DIALS.stream().map(OpeningPolicies.Dial::key).toList(); }

    /** A dial's value in a policy, as step 2 reads it (OpeningPolicies.Dial.now). */
    public static double dialNow(String key, TaxPolicy policy) { return OpeningPolicies.dial(key).now().applyAsDouble(policy); }

    /* ----- the window's moves ----- */

    /** The launch note's OK pressed if the note is up, so the window stands on the main menu. */
    public void toMenu() throws Exception {
        if (screen().equals(noteScreen())) press("OK");
    }

    /** A city founded with these choices (the founding screen's Found, and Enter on it, end here): the opening policies come up. */
    public void found(Founding choices) throws Exception { act(() -> ui.foundCity(choices)); }

    /** A key pressed on the window through the scene's filters, and let go. */
    public void key(KeyCode code) throws Exception {
        act(() -> keyEvent(KeyEvent.KEY_PRESSED, code));
        act(() -> keyEvent(KeyEvent.KEY_RELEASED, code));
    }

    /** A key held down: pressed this many times without a release between (the keyboard's repeat), then let go. */
    public void keyHeld(KeyCode code, int presses) throws Exception {
        for (int i = 0; i < presses; i++) act(() -> keyEvent(KeyEvent.KEY_PRESSED, code));
        act(() -> keyEvent(KeyEvent.KEY_RELEASED, code));
    }

    private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code) {
        Scene sc = stage.getScene();
        Node owner = sc.getFocusOwner();
        Event.fireEvent(owner != null && owner.getScene() == sc ? owner : sc, new KeyEvent(type, "", "", code, false, false, false, false));
    }

    /** The link with these words (More options, Fine-tune) pressed: a Hyperlink is no Button, so press() does not find it. */
    public void pressLink(String words) throws Exception {
        act(() -> {
            ButtonBase l = link(words);
            if (l == null) throw new IllegalStateException("no link \"" + words + "\" on show");
            l.fire();
        });
    }

    /** A Fine-tune dial's + or - (the Ladder's own button) pressed so many times, the dial found by its key (REV-GLB1-B round 1, 19). */
    public void dialStep(String key, String glyph, int times) throws Exception {
        for (int i = 0; i < times; i++) act(() -> {
            Node[] dial = new Node[1];
            walk(page(), n -> { if (dial[0] == null && key.equals(n.getProperties().get(OpeningPolicies.DIAL_KEY))) dial[0] = n; });
            if (dial[0] == null) throw new IllegalStateException("no dial " + key + " on show");
            Button[] hit = new Button[1];
            walk(dial[0], n -> { if (hit[0] == null && n instanceof Button k && glyph.equals(k.getText())) hit[0] = k; });
            if (hit[0] == null || hit[0].isDisabled()) throw new IllegalStateException(key + "'s " + glyph + " is " + (hit[0] == null ? "absent" : "off"));
            hit[0].fire();
        });
    }

    /** Whether a link with these words is on show. */
    public boolean hasLink(String words) throws Exception { return read(() -> link(words) != null); }

    /** The button with these words pressed. */
    public void press(String words) throws Exception {
        act(() -> {
            Button b = find(words);
            if (b == null) throw new IllegalStateException("no button \"" + words + "\" on show");
            b.fire();
        });
    }

    /** The number of cities, including those on the hidden side, or -1 until the slot read has finished. */
    public int pinCount() throws Exception {
        return read(() -> page() instanceof Parent root
                ? root.getChildrenUnmodifiable().stream().filter(MenuGlobe.class::isInstance)
                        .mapToInt(n -> ((MenuGlobe) n).pinCount()).findFirst().orElse(-1) : -1);
    }

    /** Take the same picture as the pause box's Main menu after a scratch save. */
    public void saveForGlobe() throws Exception {
        FollowBench.fx(() -> {
            ui.saveForGlobe();
            return null;
        });
    }

    /** The night layer is a sibling of the globe. Its own day image cannot count. */
    public boolean nightShown() throws Exception {
        return read(() -> page() instanceof Parent root && root.getChildrenUnmodifiable().stream()
                .anyMatch(n -> n instanceof javafx.scene.image.ImageView image && image.getImage() != null && image.isVisible()));
    }

    /** The film control has no word on its face. Its tooltip and accessible name both say what pressing it does. */
    public boolean film(String action, boolean press) throws Exception {
        return read(() -> {
            Button[] hit = new Button[1];
            walk(page(), n -> {
                if (visible(n) && n instanceof Button b && action.equals(b.getAccessibleText())
                        && b.getTooltip() != null && action.equals(b.getTooltip().getText())) hit[0] = b;
            });
            Button button = hit[0];
            if (button == null || button.getGraphic() == null || button.isDisabled()) return false;
            if (action.startsWith("Stop") && (button.getText() == null || !button.getText().endsWith(" MB"))) return false;
            if (press) button.fire();
            return true;
        });
    }

    /** The city's name typed into the founding page's field, as a player types it. */
    public void typeName(String words) throws Exception {
        act(() -> ((TextField) field("nameField")).setText(words));
    }

    /** The world's seed field's tooltip: what the line that stood under the seed said (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned"). */
    public String seedTip() throws Exception {
        return read(() -> ((TextField) field("seedField")).getTooltip().getText());
    }

    /* ----- readings: the window ----- */

    private <T> T read(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** The screen on show (UserInterface.currentScreen). */
    public String screen() throws Exception { return read(() -> ui.currentScreen); }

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

    /** The main menu's column, top to bottom: each of its buttons' words, the face's first label (TOUR2: the tutorial a row of it). */
    public List<String> menuColumn() throws Exception {
        return read(() -> {
            List<Button> in = new ArrayList<>();
            walk(page(), n -> { if (visible(n) && n instanceof Button b && b.getMinWidth() == UserInterface.MENU_BUTTON) in.add(b); });
            in.sort(java.util.Comparator.comparingDouble(b -> b.localToScene(b.getLayoutBounds()).getMinY()));
            List<String> out = new ArrayList<>();
            for (Button b : in) out.add(buttonWords(b));
            return out;
        });
    }

    /** How many buttons on show have these words. */
    public int buttonCount(String words) throws Exception {
        return read(() -> {
            int[] k = {0};
            walk(page(), n -> { if (visible(n) && n instanceof Button b && words.equals(buttonWords(b))) k[0]++; });
            return k[0];
        });
    }

    /** The words under the menu button with these words, its face's second label; null with none. */
    public String menuUnder(String words) throws Exception {
        return read(() -> {
            Button b = find(words);
            if (b == null || b.getGraphic() == null) return null;
            List<String> in = new ArrayList<>();
            walk(b.getGraphic(), n -> { if (n instanceof Labeled l && l.getText() != null) in.add(l.getText()); });
            return in.size() > 1 ? in.get(1) : null;
        });
    }

    /** Whether the menu button with these words is drawn filled, the accent's blue, as the menu's first choice is. */
    public boolean menuFilled(String words) throws Exception {
        return read(() -> { Button b = find(words); return b != null && b.getStyle().contains("-fx-background-color: " + Palette.MONEY + ";"); });
    }

    /** The height the button with these words is drawn at; NaN with none. */
    public double buttonHeight(String words) throws Exception { return read(() -> { Button b = find(words); return b == null ? Double.NaN : b.getHeight(); }); }

    /** The words of the button with the keyboard's focus; null where no button has it. */
    public String focusedButton() throws Exception { return read(() -> stage.getScene().getFocusOwner() instanceof Button b ? buttonWords(b) : null); }

    /** Whether the button with these words is the one Enter presses. */
    public boolean isDefault(String words) throws Exception { return read(() -> find(words) != null && find(words).isDefaultButton()); }

    /** Whether the button with these words can be pressed. */
    public boolean enabled(String words) throws Exception { return read(() -> find(words) != null && !find(words).isDisabled()); }

    /** The top of a button or a line of words on show, in the scene's pixels; NaN where there is none. */
    public double top(String words) throws Exception {
        return read(() -> {
            double[] at = {Double.NaN};
            walk(page(), n -> {
                if (!Double.isNaN(at[0]) || !visible(n)) return;
                boolean is = n instanceof Button b ? words.equals(buttonWords(b)) : n instanceof Labeled l && words.equals(l.getText());
                if (is) at[0] = n.localToScene(n.getLayoutBounds()).getMinY();
            });
            return at[0];
        });
    }

    /** How far the page on show can scroll, in pixels of its content (0 where it stands whole). */
    public double scrollRoom() throws Exception {
        return read(() -> {
            double[] room = {0};
            walk(page(), n -> {
                if (n instanceof ScrollPane sp && visible(sp) && sp.getContent() != null) {
                    room[0] = Math.max(room[0], sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight());
                }
            });
            return room[0];
        });
    }

    /* ----- readings: the founding page ----- */

    /** Whether the founding page has heard back about the Earth's data (it is looked for off the screen's thread). */
    public boolean earthKnown() throws Exception { return read(() -> field("earthData") != null); }

    /** Whether the founding page is on the real Earth (the chip), and not on a generated world. */
    public boolean onEarth() throws Exception { return read(() -> Boolean.TRUE.equals(field("earth"))); }

    /** Whether a spot is chosen on the globe. */
    public boolean spotChosen() throws Exception { return read(() -> !Double.isNaN((Double) field("spotLat"))); }

    /** The spot's latitude and longitude, degrees (NaN until one is chosen). */
    public double[] spot() throws Exception { return read(() -> new double[] {(Double) field("spotLat"), (Double) field("spotLon")}); }

    /** The place the spot was picked by (Random's or the search's), or null for a click or no spot. */
    public String spotPlace() throws Exception { return read(() -> (String) field("spotPlace")); }

    /** Whether the spot's card has been measured. */
    public boolean cardMeasured() throws Exception { return read(() -> field("card") != null); }

    /** Whether the spot's card makes a good first city, as the quick start asks (FoundingScreen.goodStart), and its warnings. */
    public boolean goodStart() throws Exception { return read(() -> FoundingScreen.goodStart((ham.citybuildersim.EarthSite.Card) field("card"))); }
    public List<String> cardWarnings() throws Exception {
        return read(() -> field("card") instanceof ham.citybuildersim.EarthSite.Card c ? c.warnings() : List.<String>of());
    }
    public static int quickTries() { return FoundingScreen.QUICK_TRIES; }

    /**
     * REV-TOUR1's race, replayed: the quick start begun and Generated pressed in one FX turn, so its draws are still on the
     * worker; then the worker drained and its answer let land. Whether the page still stands on the generated world with the
     * seed it had when Generated was pressed - the seed Next and Start found with and the seed field shows - is the result.
     */
    public boolean generatedDuringQuickStart() throws Exception {
        String[] seedAtPress = {null};
        act(() -> {
            java.lang.reflect.Method quick = FoundingScreen.class.getDeclaredMethod("quickStart");
            quick.setAccessible(true);
            quick.invoke(ui.foundingScreen);
            // The world's chips are in the More options panel since GLB1-B.
            ButtonBase more = link("More options");
            if (more == null) throw new IllegalStateException("no More options link on the founding page");
            more.fire();
            Button generated = find("Generated");
            if (generated == null) throw new IllegalStateException("no Generated chip on the founding page");
            generated.fire();
            seedAtPress[0] = (String) field("worldSeed");
        });
        Field cards = FoundingScreen.class.getDeclaredField("CARDS");
        cards.setAccessible(true);
        ((java.util.concurrent.ExecutorService) cards.get(null)).submit(() -> {}).get();
        act(() -> {});
        return read(() -> !Boolean.TRUE.equals(field("earth")) && seedAtPress[0].equals(field("worldSeed")));
    }

    /** What the name field holds. */
    public String nameShown() throws Exception { return read(() -> ((TextField) field("nameField")).getText()); }

    /** Whether the name field can be typed in. */
    public boolean nameEditable() throws Exception {
        return read(() -> field("nameField") instanceof TextField t && visible(t) && t.isEditable() && !t.isDisabled());
    }

    /** Whether the search field is on show and can be typed in. */
    public boolean searchOnShow() throws Exception {
        return read(() -> field("searchField") instanceof TextField t && t.getScene() != null && visible(t) && t.isEditable() && !t.isDisabled()
                && t.getPromptText() != null && t.getPromptText().startsWith("Search a place"));
    }

    /** The condition (read through this bench, on the caller's thread) waited for, up to so many milliseconds: whether it came true. */
    public boolean until(long ms, Callable<Boolean> condition) throws Exception {
        long until = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < until) {
            if (condition.call()) { settle(); return true; }
            Thread.sleep(POLL_MS);
        }
        return false;
    }

    private Object field(String name) throws ReflectiveOperationException {
        Field f = FoundingScreen.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(ui.foundingScreen);
    }

    /* ----- readings: the starting policies ----- */

    /** Every change staged on the founding page's second step, in its words. */
    public List<String> staged() throws Exception { return read(() -> ui.openingPolicies.changes()); }

    /* ----- the advice box: the console's quick-build wing (TOUR1) ----- */

    /** A city played before the window opened, put in it as a load puts one (FrameBench's way): its map, its rail, its console. */
    public void openCity() throws Exception {
        act(() -> {
            PagePictures.call(ui, "anotherCity");
            PagePictures.call(ui, "openCity");
        });
    }

    /** The console's quick-build wing on the left, the other wing the money's, the console unfolded and drawn: where the advice stands. */
    public void quickOnLeft() throws Exception {
        act(() -> {
            ui.prefs.setConsoleWing(true, GamePrefs.ConsoleWing.QUICK_BUILD);
            ui.prefs.setConsoleWing(false, GamePrefs.ConsoleWing.DEBT);
            if (ui.frame.console.folded) ui.frame.console.fold();
            ui.frame.console.draw();
        });
    }

    /** Whether the console is on show. */
    public boolean consoleShown() throws Exception { return read(() -> PagePictures.shown(ui.frame.console.wings)); }

    /** One month by hand, as the clock lands it (Game.toggleNextMonth()), and the window drawn again. */
    public void stepMonth() throws Exception {
        act(() -> {
            ui.game.toggleNextMonth();
            ui.redraw();
        });
    }

    /** The window's screen put back on the map, where the console is: Frame.showGround(). */
    public void toGround() throws Exception { act(() -> ui.frame.showGround()); }

    /** Every alert on the row put away, one at a time, as the Dismiss button does (UserInterface.dismissAlert()). */
    public void dismissAll() throws Exception {
        act(() -> {
            for (Alerts.Alert a : ui.game.getAlerts().view(ui.game).row()) ui.dismissAlert(a.kind());
            ui.redraw();
        });
    }

    /** The alert's page opened as the alert card's own button opens it (AlertsScreen.go()). */
    public void openAlertPage(Alerts.Page page, Alerts.Kind kind) throws Exception { act(() -> ui.alertsScreen.go(page, kind)); }

    /** The Finances tab's area on show or last shown (null: its hub). */
    public String financeArea() throws Exception { return read(() -> ui.financesScreen.financeArea); }

    /** Whether the clock runs. */
    public boolean running() throws Exception { return read(() -> ui.clockRunning); }

    /** The first hour's steps whose page the player opened in this window (UserInterface.seenSteps), a copy. */
    public java.util.Set<FirstHour.Step> seen() throws Exception {
        return read(() -> {
            java.util.EnumSet<FirstHour.Step> copy = java.util.EnumSet.noneOf(FirstHour.Step.class);
            copy.addAll(ui.seenSteps);
            return copy;
        });
    }

    /** The next step as the model gives it for what the window stands on: the city's own fresh row, the clock, the seen steps. */
    public FirstHour.Next expectedNext() throws Exception {
        return read(() -> FirstHour.next(ui.game, ui.game.getAlerts().view(ui.game), ui.clockRunning, ui.seenSteps));
    }

    /** How many tiles the advice shows in the quick-build wing at its last draw (BottomConsole.quickShown()). */
    public int adviceTiles() throws Exception { return read(() -> ui.frame.console.quickShown()[0]); }

    /** How many tiles YOUR LAST shows in the quick-build wing at its last draw (BottomConsole.quickShown()). */
    public int lastTiles() throws Exception { return read(() -> ui.frame.console.quickShown()[1]); }

    /** The advice group's words under its caption, as drawn, one line to a "\n": null where the advice has tiles in their place. */
    public String adviceLines() throws Exception {
        return read(() -> {
            Labeled body = adviceBody();
            return body == null ? null : body.getText();
        });
    }

    /** The advice's words in one line: the lines joined, the arrow's no-break space as the space it looks. */
    public String adviceWords() throws Exception {
        String lines = adviceLines();
        return lines == null ? null : lines.replace('\u00A0', ' ').replace('\n', ' ');
    }

    /** Whether the advice's words are a door: a click does something, and the hand shows under the pointer. */
    public boolean adviceIsLink() throws Exception {
        return read(() -> adviceBody() != null && adviceBody().getOnMouseClicked() != null && adviceBody().getStyle().contains("-fx-cursor: hand"));
    }

    /** The advice's words' style as it stands at rest (the link's own: the accent, the hand, no underline until the pointer is over it); null where the advice has tiles. */
    public String adviceStyle() throws Exception {
        return read(() -> adviceBody() == null ? null : adviceBody().getStyle());
    }

    /** The advice's words in the scene: {x, y, width, height}; null where the advice has tiles. */
    public double[] adviceBox() throws Exception {
        return read(() -> {
            Labeled body = adviceBody();
            if (body == null) return null;
            Bounds b = body.localToScene(body.getLayoutBounds());
            return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()};
        });
    }

    /** The quick-build wing's own box in the scene: {x, y, width, height}. */
    public double[] quickWingBox() throws Exception {
        return read(() -> {
            Node wing = ui.frame.console.wings.getChildren().get(0);
            Bounds b = wing.localToScene(wing.getLayoutBounds());
            return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()};
        });
    }

    /** A click on the advice's words, as the pointer makes one. */
    public void clickAdvice() throws Exception {
        act(() -> {
            Labeled body = adviceBody();
            if (body == null) throw new IllegalStateException("the advice has no words to click: it shows tiles");
            Event.fireEvent(body, FrameBench.mouse(body, MouseEvent.MOUSE_CLICKED, false));
        });
    }

    /** The words the console shows, every label on show in its wings, one to a label, in the order drawn. */
    public List<String> consoleWords() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.frame.console.wings, n -> {
                if (visible(n) && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText());
            });
            return out;
        });
    }

    /**
     * What is wrong with the console: words past the window, cut short or over other words (faults()' rules, on the quick-build wing,
     * the left one quickOnLeft() makes), and every word and door of the console nearer than its own padding to its outline or foot
     * (BottomConsole.pastInset()). The money wing's stacked figures are not read by the overlap rule: their boxes meet by design.
     */
    public List<String> consoleFaults() throws Exception {
        return read(() -> {
            List<String> out = faultsOn(ui.frame.console.wings.getChildren().get(0));
            out.addAll(ui.frame.console.pastInset());
            return out;
        });
    }

    /** The advice group's body, a label, or null where the advice shows tiles (or no console is drawn). */
    private Labeled adviceBody() {
        Labeled[] hit = {null};
        walk(ui.frame.console.wings, n -> {
            if (hit[0] != null || !visible(n) || !(n instanceof VBox group) || group.getChildren().size() != 2) return;
            if (!(group.getChildren().get(0) instanceof HBox head)) return;
            boolean advice = head.getChildren().stream().anyMatch(k -> k instanceof Labeled l && BottomConsole.ADVICE_HEAD.equalsIgnoreCase(l.getText()));
            if (advice && group.getChildren().get(1) instanceof Labeled body) hit[0] = body;
        });
        return hit[0];
    }

    /* ----- the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) ----- */

    /** The tour's own dials, for the harness to assert against: the ring's padding, the card's margin from the window and its gap from the ring, and its width. */
    public static double ringPad() { return Tour.RING_PAD; }
    public static double cardMargin() { return Tour.MARGIN; }
    /** The middle of a ring's opening a card laid over the ring never covers (px square), Tour's. */
    public static double pressRoom() { return Tour.PRESS_ROOM; }
    /** How thick the ring's line is (px), Tour's. */
    public static double ringWidth() { return Tour.RING_WIDTH; }
    public static double cardGap() { return Tour.GAP; }
    public static double cardWidth() { return Tour.CARD_WIDTH; }
    public static double railCardWidth() { return Tour.RAIL_WIDTH; }
    public static double cardNarrowest() { return Tour.CARD_NARROWEST; }

    /** The new player's first button's least height on the start screen (px). */
    public static double menuFaceBig() { return UserInterface.MENU_FACE_BIG; }

    /** The ids of the tour's own layer, card and ring. */
    public static String layerId() { return Tour.LAYER_ID; }

    /** The speed step the clock starts a city at (1x): a clock run at the slowest step, 0, lands no month while a check is made. */
    public static int normalSpeed() { return UserInterface.NORMAL_SPEED; }

    /** The offer or a card is up. */
    public boolean tourUp() throws Exception { return read(() -> ui.tour.up()); }

    /** The offer is what is up. */
    public boolean offerUp() throws Exception { return read(() -> ui.tour.offering()); }

    /** The card on show (0 for the first) and how many cards there are. */
    public int tourIndex() throws Exception { return read(() -> ui.tour.index()); }
    public int tourCount() throws Exception { return read(() -> ui.tour.count()); }

    /** The window's size, as the scene has it. */
    public double[] windowSize() throws Exception { return read(() -> new double[] {ui.windowStack.getWidth(), ui.windowStack.getHeight()}); }

    /** The rail page the screen on show belongs to ("" for none): what a card's page is held against. */
    public String railPage() throws Exception { return read(() -> ui.tabFor(ui.currentScreen)); }

    /** The rail's own keys, top to foot (UserInterface.railKeys(), from the tabs the rail is drawn from). */
    public List<String> railKeys() throws Exception { return read(() -> ui.railKeys()); }

    /** The rail's own names, top to foot, as its buttons say them (UserInterface.railLabel()). */
    public List<String> railLabels() throws Exception { return read(() -> ui.railKeys().stream().map(ui::railLabel).toList()); }

    /** The ids on the rail's buttons as the window drew them, top to foot (null for a button with none). */
    public List<String> railIds() throws Exception {
        return read(() -> {
            List<String> ids = new ArrayList<>();
            for (Node n : ui.tabRail.getChildren()) ids.add(n.getId());
            return ids;
        });
    }

    /** Every node of the window (under its own layers, not the tour's) that carries this id, shown or not. */
    public int carriers(String id) throws Exception {
        return read(() -> {
            int[] n = {0};
            walk(ui.windowStack.getChildren().get(0), k -> { if (id.equals(k.getId())) n[0]++; });
            return n[0];
        });
    }

    /** The clock set as a player leaves it: running or paused, at this step of the speed ladder. */
    public void clock(boolean running, int speed) throws Exception {
        act(() -> {
            ui.speedIndex = speed;
            ui.setClockRunning(running);
        });
    }

    /** The clock's step on the speed ladder. */
    public int speed() throws Exception { return read(() -> ui.speedIndex); }

    /** The main menu opened as Esc opens it, over the city. */
    public void menu() throws Exception {
        // Both menus install their controls synchronously. Wait for layout, and for pins separately when needed.
        actNow(() -> ui.showMainMenu());
    }

    /** A saved city loaded as the Load page's rows load it (UserInterface.loadSlot). */
    public void loadSlot(int slot) throws Exception {
        act(() -> {
            java.lang.reflect.Method m = UserInterface.class.getDeclaredMethod("loadSlot", int.class);
            m.setAccessible(true);
            m.invoke(ui, slot);
        });
    }

    /**
     * What a card stands on in the window now, in the scene's pixels ({x, y, width, height}; null for none): its title, words, the words of
     * its body (chips, letters, warnings, the rail's entries, the keys, the switch's row) one to a label, its counter ("3 of 8", the dots'
     * words) and its buttons by their words (the × by its name, Skip tour); holed: the shade leaves the ring's middle clear and covers the
     * window's corner farthest from it (REV-TOUR2 10: a ring with no hole under it is a ring over the shade).
     */
    public record Stand(String stop, String page, String control, int carriers, boolean shown, boolean same, boolean whole, double[] controlBox, double[] ring,
                        double[] card, String title, String words, List<String> body, String counter, List<String> buttons, boolean topmost, boolean covers,
                        List<String> faults, boolean holed) {}

    /**
     * The card on show as the window draws it, read independently of the tour's own idea of it: its control found by its id among the window's
     * own layers, whether it is on show and whole, the ring, the card, the card's words, its counter and buttons, and what is wrong with the card.
     * A card with no control (FirstHour's investors card) stands on nothing: no carriers, no ring. The control's box is what it shows:
     * for a row that takes the pointer on its children alone, its children's.
     */
    public Stand stand() throws Exception {
        return read(() -> {
            Tour t = ui.tour;
            FirstHour.Card s = t.onShow();
            double w = ui.windowStack.getWidth(), h = ui.windowStack.getHeight();
            List<Node> carriers = new ArrayList<>();
            if (s != null && s.control() != null) walk(ui.windowStack.getChildren().get(0), n -> { if (s.control().equals(n.getId())) carriers.add(n); });
            Node on = carriers.stream().filter(Tour::shown).findFirst().orElse(null);
            String id = s == null ? null : s.control();
            // Its own control not on show, the stop points at its fallback: read that one, by its id, as the tour finds it.
            if (on == null && s != null && s.fallback() != null) {
                carriers.clear();
                walk(ui.windowStack.getChildren().get(0), n -> { if (s.fallback().equals(n.getId())) carriers.add(n); });
                on = carriers.stream().filter(Tour::shown).findFirst().orElse(null);
                if (on != null) id = s.fallback();
            }
            double[] box = null;
            boolean whole = false;
            if (on != null) {
                Bounds full = on.localToScene(on.getLayoutBounds()), seen = Tour.visibleBounds(on);
                box = box(full);
                // A row that takes the pointer on its children alone (the alert row, laid as wide as the strip): what it shows is its children.
                if (on instanceof javafx.scene.layout.Region r && !r.isPickOnBounds()) {
                    double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
                    for (Node k : r.getChildrenUnmodifiable()) {
                        if (!k.isVisible()) continue;
                        Bounds kb = k.localToScene(k.getLayoutBounds());
                        x0 = Math.min(x0, kb.getMinX());
                        y0 = Math.min(y0, kb.getMinY());
                        x1 = Math.max(x1, kb.getMaxX());
                        y1 = Math.max(y1, kb.getMaxY());
                    }
                    if (x1 > x0) box = new double[] {x0, y0, x1 - x0, y1 - y0};
                }
                whole = seen != null && Math.abs(seen.getWidth() - full.getWidth()) < 1 && Math.abs(seen.getHeight() - full.getHeight()) < 1
                        && full.getMinX() >= -1 && full.getMinY() >= -1 && full.getMaxX() <= w + 1 && full.getMaxY() <= h + 1;
            }
            javafx.scene.shape.Rectangle r = t.ring();
            double[] ring = r != null && r.isVisible() ? new double[] {r.getX(), r.getY(), r.getWidth(), r.getHeight()} : null;
            VBox c = t.card();
            double[] card = c == null ? null : box(c.localToScene(c.getLayoutBounds()));
            String title = null, words = null, counter = null;
            List<String> buttons = new ArrayList<>(), body = new ArrayList<>();
            if (c != null) {
                if (c.lookup("#" + Tour.TITLE_ID) instanceof Labeled l) title = l.getText();
                if (c.lookup("#" + Tour.WORDS_ID) instanceof Labeled l) words = l.getText();
                Node dots = c.lookup("#" + Tour.COUNT_ID);
                if (dots != null) counter = dots.getAccessibleText();
                walk(c, n -> { if (n instanceof Button b) buttons.add(nameOf(b)); });
                Node chips = c.lookup("#" + Tour.CHIPS_ID);
                if (chips == null && c.lookup("#" + Tour.SWITCH_ID) instanceof Node sw) chips = sw.getParent();
                if (chips != null) walk(chips, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) body.add(l.getText()); });
            }
            javafx.scene.layout.Pane layer = t.layer();
            boolean covers = layer != null && layer.getWidth() >= w - .5 && layer.getHeight() >= h - .5 && layer.localToScene(layer.getLayoutBounds()).getMinX() < .5
                    && layer.localToScene(layer.getLayoutBounds()).getMinY() < .5;
            boolean holed = false;
            if (layer != null && ring != null && !layer.getChildren().isEmpty() && layer.getChildren().get(0) instanceof javafx.scene.shape.Shape shade) {
                double mx = ring[0] + ring[2] / 2, my = ring[1] + ring[3] / 2;
                double fx = mx < w / 2 ? w - 2 : 2, fy = my < h / 2 ? h - 2 : 2;
                holed = !shade.contains(shade.sceneToLocal(mx, my)) && shade.contains(shade.sceneToLocal(fx, fy));
            }
            return new Stand(s == null ? null : s.id(), ui.tabFor(ui.currentScreen), id, carriers.size(), on != null, on != null && t.control() == on, whole, box, ring,
                    card, title, words, body, counter, buttons, t.topmost(), covers, c == null ? List.of() : faultsOn(c), holed);
        });
    }

    private static double[] box(Bounds b) { return new double[] {b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()}; }

    /** A button by its words, or by its name where it shows none (the card's ×, Skip tour). */
    private static String nameOf(Button b) {
        return b.getText() != null && !b.getText().isEmpty() ? b.getText() : b.getAccessibleText();
    }

    /** A control of the tour's card: its name (a button's words, the × by its name, the switch as Tour.SWITCH_ID) and its box in the scene. */
    public record CardControl(String name, double[] box) {}

    /**
     * The card on show as a press would meet it, read in one turn: its id, the ring and the card's boxes (null where none), what is
     * wrong with the card (faultsOn), its controls, the control the scene picks under each one's middle (in the same order, null for
     * none), and what the scene picks at the ring's middle (describe).
     */
    public record Step(String stop, double[] ring, double[] card, List<String> faults, List<CardControl> controls, List<String> underMiddles, String ringLands) {}

    /** The card on show, as Step reads it. */
    public Step step() throws Exception {
        return read(() -> {
            Tour t = ui.tour;
            VBox c = t.card();
            javafx.scene.shape.Rectangle r = t.ring();
            double[] ring = r != null && r.isVisible() ? new double[] {r.getX(), r.getY(), r.getWidth(), r.getHeight()} : null;
            List<CardControl> controls = new ArrayList<>();
            List<String> under = new ArrayList<>();
            if (c != null) walk(c, n -> {
                String name = n instanceof Button b ? nameOf(b) : Tour.SWITCH_ID.equals(n.getId()) ? Tour.SWITCH_ID : null;
                if (name == null || !visible(n)) return;
                Bounds b = n.localToScene(n.getLayoutBounds());
                controls.add(new CardControl(name, box(b)));
                under.add(controlAt(c, b.getCenterX(), b.getCenterY()));
            });
            Node lands = ring == null ? null : deepAt(ring[0] + ring[2] / 2, ring[1] + ring[3] / 2);
            FirstHour.Card s = t.onShow();
            return new Step(s == null ? null : s.id(), ring, c == null ? null : box(c.localToScene(c.getLayoutBounds())), c == null ? List.of() : faultsOn(c),
                    controls, under, lands == null ? null : describe(lands));
        });
    }

    /** The card's control a press at this point of the scene lands in, by the scene's picking (deepAt): a button's name, Tour.SWITCH_ID, or null. */
    private String controlAt(Node card, double x, double y) {
        for (Node n = deepAt(x, y); n != null && n != card; n = n.getParent()) {
            if (n instanceof Button b) return nameOf(b);
            if (Tour.SWITCH_ID.equals(n.getId())) return Tour.SWITCH_ID;
        }
        return null;
    }

    /**
     * The tour from its first card in one turn, as the menu's Tutorial starts it, with the clock stopped at its slowest step and
     * automatic building on or off as a fixture sets it (no decision logged): the state the cards are drawn for.
     */
    public void tourFromStart(boolean auto) throws Exception {
        act(() -> {
            ui.speedIndex = 0;
            ui.setClockRunning(false);
            ui.game.getAutoBuilder().setOn(auto, null);
            if (ui.tour.up()) ui.tour.skip();
            ui.tour.start();
        });
    }

    /** A press, its release and its click at this point of the scene, as pressAt delivers them, with one pass of the window's layout after for its wait. */
    public void pressOnce(double x, double y) throws Exception {
        FollowBench.fx(() -> { gesture(x, y, javafx.scene.input.MouseButton.PRIMARY, 1); return null; });
        FollowBench.fx(() -> {
            Scene sc = stage.getScene();
            if (sc != null) {
                sc.getRoot().applyCss();
                sc.getRoot().layout();
            }
            return null;
        });
    }

    /** The first laid node with this id under the window's own layers, its whole box in the scene, out of the window or not; null where none is laid. */
    public double[] laidBoxOf(String id) throws Exception {
        return read(() -> {
            Node[] hit = {null};
            walk(ui.windowStack.getChildren().get(0), n -> { if (hit[0] == null && id.equals(n.getId()) && Tour.laid(n)) hit[0] = n; });
            return hit[0] == null ? null : box(hit[0].localToScene(hit[0].getLayoutBounds()));
        });
    }

    /** The tour card's button with these words pressed (Next, Turn it on, Start the city, Show me, Skip, the × by its name Skip tour). */
    public void tourPress(String words) throws Exception {
        act(() -> {
            Button[] hit = {null};
            walk(ui.tour.card(), n -> { if (hit[0] == null && n instanceof Button b && words.equals(nameOf(b))) hit[0] = b; });
            if (hit[0] == null) throw new IllegalStateException("no tour button \"" + words + "\"");
            hit[0].fire();
        });
    }

    /** Automatic building's switch on its card, clicked as a pointer clicks it; false where the card on show has none. */
    public boolean tourSwitch() throws Exception { return tourSwitch(javafx.scene.input.MouseButton.PRIMARY); }

    /** ...clicked with this button of the pointer (a right-click: SECONDARY). */
    public boolean tourSwitch(javafx.scene.input.MouseButton button) throws Exception { return tourSwitch(button, 1); }

    /** ...this many times in one go, as a double-click (2) delivers its clicks: counts 1, 2, ..., each to the switch then under the pointer. */
    public boolean tourSwitch(javafx.scene.input.MouseButton button, int clicks) throws Exception {
        boolean hit = false;
        for (int count = 1; count <= clicks; count++) {
            int n = count;
            boolean[] once = {false};
            act(() -> {
                Node sw = ui.tour.card() == null ? null : ui.tour.card().lookup("#" + Tour.SWITCH_ID);
                if (sw == null) return;
                javafx.geometry.Point2D at = sw.localToScene(sw.getLayoutBounds().getCenterX(), sw.getLayoutBounds().getCenterY());
                once[0] = gesture(at.getX(), at.getY(), button, n) != null;
            });
            hit |= once[0];
        }
        return hit;
    }

    /** The switch's words as the card has them for a reader ("Automatic building: on"), null where the card on show has none. */
    public String tourSwitchWords() throws Exception {
        return read(() -> {
            Node sw = ui.tour.card() == null ? null : ui.tour.card().lookup("#" + Tour.SWITCH_ID);
            return sw == null ? null : sw.getAccessibleText();
        });
    }

    /**
     * The warnings card's words as the alert row stands now, from the alerts' own readings and not the card's formatter (REV-TOUR2 11):
     * the row's first FirstHour.WARNINGS_SHOWN, each its reading's figure where it has one and the chip's short name (AlertRow.shortName);
     * else "For example" and FirstHour.EXAMPLES' words.
     */
    public List<String> warningsExpected() throws Exception {
        return read(() -> {
            List<ham.citybuildersim.Alerts.Alert> own = FirstHour.warningsShown(ui.frame.alerts.view());
            List<String> out = new ArrayList<>();
            if (own.isEmpty()) {
                out.add(FirstHour.FOR_EXAMPLE);
                for (FirstHour.Example x : FirstHour.EXAMPLES) out.add(x.words());
            } else {
                for (ham.citybuildersim.Alerts.Alert a : own) {
                    String figure = a.reading().figure();
                    out.add(figure == null || figure.isBlank() ? AlertRow.shortName(a)
                            : a.kind() == Alerts.Kind.BANK ? figure + " of bank lending capacity used" : figure + " " + AlertRow.shortName(a));
                }
            }
            return out;
        });
    }

    /** The tone each warning should be drawn in, by the alert row (an alert's isBad) or the example's own: "red" or "amber", in order. */
    public List<String> warningTonesExpected() throws Exception {
        return read(() -> {
            List<ham.citybuildersim.Alerts.Alert> own = FirstHour.warningsShown(ui.frame.alerts.view());
            List<String> out = new ArrayList<>();
            if (own.isEmpty()) for (FirstHour.Example x : FirstHour.EXAMPLES) out.add(x.red() ? "red" : "amber");
            else for (ham.citybuildersim.Alerts.Alert a : own) out.add(a.isBad() ? "red" : "amber");
            return out;
        });
    }

    /** The tone each warning on the card is drawn in, by its words' colour: "red" (Palette.BAD), "amber" (Palette.WARN) or another colour's name, in order. */
    public List<String> warningTones() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            Node flow = ui.tour.card() == null ? null : ui.tour.card().lookup("#" + Tour.CHIPS_ID);
            if (!(flow instanceof javafx.scene.Parent p)) return out;
            for (Node k : p.getChildrenUnmodifiable()) {
                if (!(k instanceof HBox chip)) continue;
                for (Node n : chip.getChildrenUnmodifiable()) {
                    if (!(n instanceof Labeled l)) continue;
                    javafx.scene.paint.Paint fill = l.getTextFill();
                    out.add(javafx.scene.paint.Color.web(Palette.BAD).equals(fill) ? "red" : javafx.scene.paint.Color.web(Palette.WARN).equals(fill) ? "amber" : String.valueOf(fill));
                }
            }
            return out;
        });
    }

    /** How many alerts the window's alert row carries now. */
    public int alertCount() throws Exception {
        return read(() -> ui.frame.alerts.view() == null ? 0 : ui.frame.alerts.view().row().size());
    }

    /** The topmost of the window's own layers that takes a pointer at this point of the scene, by its id or class: where a real press there would land. */
    public String pickedAt(double x, double y) throws Exception {
        return read(() -> {
            Node n = deepAt(x, y);
            while (n != null && n.getParent() != ui.windowStack) n = n.getParent();
            return n == null ? null : n.getId() != null ? n.getId() : n.getClass().getSimpleName();
        });
    }

    private Node topAt(double x, double y) {
        List<Node> layers = ui.windowStack.getChildren();
        for (int i = layers.size() - 1; i >= 0; i--) {
            Node n = layers.get(i);
            if (n.isVisible() && !n.isMouseTransparent() && n.contains(n.parentToLocal(x, y))) return n;
        }
        return null;
    }

    /** A press, its release and its click at this point of the scene, delivered to the layer a real pointer would land on. */
    public void pressAt(double x, double y) throws Exception { pressAt(x, y, javafx.scene.input.MouseButton.PRIMARY); }

    /** ...with this button of the pointer (a right-click: SECONDARY). */
    public void pressAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception {
        act(() -> gesture(x, y, button, 1));
    }

    /* ----- the input fence's table (REV-TOUR2 delta 3) ----- */

    /** How many presses the window's input fence has held back since the window was made. */
    public int heldBack() throws Exception { return read(() -> ui.fence.heldBack()); }

    /** The founding page's place search focused, and these words typed in it a key at a time, as a keyboard types them (type()). */
    public void searchFor(String words) throws Exception {
        act(() -> ((TextField) field("searchField")).requestFocus());
        for (char c : words.toCharArray()) type(c);
        act(() -> { });
    }

    /** A character typed at the focus as a keyboard sends it: its key's press, the character (KEY_TYPED, what a text field writes), the release. */
    public void type(char c) throws Exception {
        KeyCode code = KeyCode.getKeyCode(String.valueOf(Character.toUpperCase(c)));
        KeyCode k = code == null ? KeyCode.UNDEFINED : code;
        boolean shift = Character.isUpperCase(c);
        actNow(() -> {
            Scene sc = stage.getScene();
            Node owner = sc.getFocusOwner();
            javafx.event.EventTarget at = owner != null && owner.getScene() == sc ? owner : sc;
            Event.fireEvent(at, new KeyEvent(KeyEvent.KEY_PRESSED, KeyEvent.CHAR_UNDEFINED, "", k, shift, false, false, false));
            Event.fireEvent(at, new KeyEvent(KeyEvent.KEY_TYPED, String.valueOf(c), "", KeyCode.UNDEFINED, shift, false, false, false));
            Event.fireEvent(at, new KeyEvent(KeyEvent.KEY_RELEASED, KeyEvent.CHAR_UNDEFINED, "", k, shift, false, false, false));
        });
    }

    /** The founding page's place search emptied, as the player's delete leaves it. */
    public void clearSearch() throws Exception { act(() -> ((TextField) field("searchField")).clear()); }

    /** What the founding page's place search holds. */
    public String searchWords() throws Exception { return read(() -> ((TextField) field("searchField")).getText()); }

    /** How many places the founding search has picked, and whether Found would found a city now. */
    public int placesPicked() throws Exception { return read(() -> ui.foundingScreen.picked()); }
    public boolean readyToFound() throws Exception { return read(() -> ui.foundingScreen.readyToFound()); }

    /** The frame's popups and sheet: the borrow ticket opened, the console's card of this kind opened, the page on show opened wide, the plain ground. */
    public void openTicket() throws Exception { act(() -> ui.frame.ticket.open()); }
    public void openConsoleCard(String kind) throws Exception { act(() -> ui.frame.console.open(kind)); }
    public void openWide() throws Exception { act(() -> ui.frame.widen(true)); }

    public boolean ticketShowing() throws Exception { return read(() -> ui.frame.ticket.showing()); }
    public boolean consoleCardShowing() throws Exception { return read(() -> ui.frame.console.showingCard()); }
    public boolean inPanel() throws Exception { return read(() -> ui.frame.inPanel()); }

    /** The fence's memory of what is down and of the gesture let go, as if it had heard none of it: the mutation a harness plays a pair under to show it red without the fence. */
    public void letFenceDown() throws Exception {
        read(() -> { ui.fence.forget(); return null; });
    }

    /* ----- what the fence's two rules are shown on (REV-TOUR2 delta 5) ----- */

    /** The centre in the scene of the button on show whose words match this pattern, anywhere in the window; null where none does. */
    public double[] buttonMatching(String pattern) throws Exception {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        return read(() -> {
            Node[] hit = {null};
            walk(stage.getScene().getRoot(), n -> {
                if (hit[0] == null && visible(n) && n instanceof Button b && buttonWords(b) != null && p.matcher(buttonWords(b)).matches()) hit[0] = b;
            });
            return centre(hit[0]);
        });
    }

    /** The words of every button in the window matching this pattern, shown or not: what buttonMatching() chose among. */
    public List<String> buttonsMatching(String pattern) throws Exception {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        return read(() -> {
            List<String> all = new ArrayList<>();
            walk(stage.getScene().getRoot(), n -> {
                if (n instanceof Button b && buttonWords(b) != null && p.matcher(buttonWords(b)).matches()) all.add(buttonWords(b) + (visible(n) ? "" : " (hidden)"));
            });
            return all;
        });
    }

    private static double[] centre(Node n) {
        if (n == null) return null;
        Bounds s = n.localToScene(n.getLayoutBounds());
        return new double[] {s.getCenterX(), s.getCenterY()};
    }

    /** How many sectors the opening policies' chips have a subsidy staged for that is not today's: what taking the policies would change. */
    public int subsidiesStaged() throws Exception {
        return read(() -> {
            int n = 0;
            for (ham.citybuildersim.Sector sector : ui.game.getSectors().all()) {
                boolean now = ui.game.isAutoSubsidised(sector);
                if (ui.policyScreen.staged(PolicyScreen.subsidyKey(sector), now ? 1 : 0) > 0 != now) n++;
            }
            return n;
        });
    }

    /** Random pressed and, while it measures its spot (Found not ready yet), Enter pressed and kept down, in one FX turn so the measure cannot land between: whether it was measuring. */
    public boolean enterWhileMeasuring() throws Exception {
        boolean[] measuring = {false};
        actNow(() -> {
            find("Random").fire();
            measuring[0] = !ui.foundingScreen.readyToFound();
            keyEvent(KeyEvent.KEY_PRESSED, KeyCode.ENTER);
        });
        return measuring[0];
    }

    /**
     * The land office's map opened with its tools on the ground, the first block of an offer that has to be priced picked through
     * the map's own path (MapView.picks, showBuyCard), as a click on it picks it, and Enter pressed and kept down in the same pass,
     * so the price cannot land first: whether one was being priced as Enter went down.
     */
    public boolean pickLandEnterDown() throws Exception {
        act(() -> { ui.landScreen.showLandMenu(); ui.landScreen.mapView().expand(); });
        return read(() -> {
            MapView m = ui.landScreen.mapView();
            ham.citybuildersim.LandMap.Picks picks = picks(m);
            ham.citybuildersim.LandMarket market = ui.game.getLandManager().getMarket();
            int level = market.getLevel();
            for (ham.citybuildersim.LandParcel offer : market.getListing())
                for (long y = offer.getY0() >> level; y <= (offer.getY1() - 1) >> level; y++)
                    for (long x = offer.getX0() >> level; x <= (offer.getX1() - 1) >> level; x++)
                        if (picks.onlyBlock(ui.game, ham.citybuildersim.LandMap.blockKey(x, y)) && picks.pricing()) {
                            java.lang.reflect.Method show = MapView.class.getDeclaredMethod("showBuyCard");
                            show.setAccessible(true);
                            show.invoke(m);
                            keyEvent(KeyEvent.KEY_PRESSED, KeyCode.ENTER);
                            return true;
                        }
            return false;
        });
    }

    private static ham.citybuildersim.LandMap.Picks picks(MapView m) throws ReflectiveOperationException {
        Field f = MapView.class.getDeclaredField("picks");
        f.setAccessible(true);
        return (ham.citybuildersim.LandMap.Picks) f.get(m);
    }

    /** The land office's pick still being priced; and the ground the city owns (ft²), and its debt. */
    public boolean pricing() throws Exception { return read(() -> picks(ui.landScreen.mapView()).pricing()); }
    public double landOwned() throws Exception { return read(() -> ui.game.getLandManager().getOwnedSqFt()); }
    public double cityDebt() throws Exception { return read(() -> ui.game.getCityDebt()); }

    /** The buy box holding a quote Enter would act on, by MapView's own Enter path: priced, the offer read, a card made of it. */
    public boolean quoteReady() throws Exception {
        return read(() -> {
            MapView m = ui.landScreen.mapView();
            ham.citybuildersim.LandMap.Picks picks = picks(m);
            List<Integer> ids = picks.live(ui.game);
            if (picks.pricing() || ids.isEmpty()) return false;
            java.lang.reflect.Method offers = MapView.class.getDeclaredMethod("offerFields", List.class);
            offers.setAccessible(true);
            Object fields = offers.invoke(m, ids);
            return fields != null && ui.landScreen.mapCard(ids, ((ham.citybuildersim.LandReads.Offers) fields).types()) != null;
        });
    }

    /** A popover opened over the page, as a card's dot opens its receipt (Pieces.openPopover); and whether one is showing. */
    public void openPopover() throws Exception { act(() -> Pieces.openPopover(page(), "A receipt.", false)); }
    public boolean popoverShowing() throws Exception {
        return read(() -> javafx.stage.Window.getWindows().stream().anyMatch(w -> w instanceof javafx.stage.Popup && w.isShowing()));
    }

    /** This letter the inbox's only one, on the Letters tab, folded: the centre of its title, whose click folds it open and shut; and the letter open (UserInterface.inboxExpanded), "" for none. */
    public double[] letterAt(ham.citybuildersim.Notice notice) throws Exception {
        act(() -> {
            ui.game.getInbox().restoreFrom(List.of(notice));
            ui.inboxExpanded = "";
            ui.alertsScreen.openLetters();
        });
        return read(() -> {
            Node[] hit = {null};
            walk(stage.getScene().getRoot(), n -> {
                if (hit[0] == null && visible(n) && n instanceof javafx.scene.control.Label l && l.getText() != null && l.getText().endsWith(notice.getTitle())) hit[0] = l;
            });
            return centre(hit[0]);
        });
    }
    public String letterOpen() throws Exception { return read(() -> ui.inboxExpanded); }

    /** The centre of the console's knob, which folds it; and whether it is folded. */
    public double[] knobAt() throws Exception { return read(() -> visible(ui.frame.console.knob) ? centre(ui.frame.console.knob) : null); }
    public boolean consoleFolded() throws Exception { return read(() -> ui.frame.console.folded); }

    /** The map's key put out, and the centre of its head, which folds it; and whether it is out. */
    public double[] legendHeadAt() throws Exception {
        act(() -> ui.frame.keyShown(true));
        return read(() -> { Node h = ui.landScreen.mapView().legendHead(); return h != null && visible(h) ? centre(h) : null; });
    }
    public boolean legendShown() throws Exception { return read(() -> ui.landScreen.mapView().legendShown()); }

    /** A point on the tour's shade, off its card and ring, where a press lands on the shade itself; null where no edge of the window is. */
    public double[] shadeAt() throws Exception {
        return read(() -> {
            Node shade = shade();
            double w = stage.getScene().getWidth(), h = stage.getScene().getHeight();
            for (double[] p : new double[][] {{8, 8}, {w - 8, 8}, {8, h - 8}, {w - 8, h - 8}, {w / 2, 8}, {w / 2, h - 8}, {8, h / 2}, {w - 8, h / 2}})
                if (shade != null && deepAt(p[0], p[1]) == shade) return p;
            return null;
        });
    }

    private Node shade() throws ReflectiveOperationException {
        Field f = Tour.class.getDeclaredField("shade");
        f.setAccessible(true);
        return (Node) f.get(ui.tour);
    }

    /** How many filters for the pointer's release the tour's shade carries, as JavaFX keeps them (the node's EventHandlerManager): the window's own put none there. */
    public int shadeReleaseFilters() throws Exception {
        return read(() -> {
            Node shade = shade();
            return shade == null ? -1 : releaseFilters(shade);
        });
    }

    /** How many filters for the pointer's release a node carries, as JavaFX keeps them (the node's EventHandlerManager). */
    private static int releaseFilters(Node node) throws ReflectiveOperationException {
        Object dispatcher = node.getEventDispatcher();
        Object manager = dispatcher.getClass().getMethod("getEventHandlerManager").invoke(dispatcher);
        Field map = manager.getClass().getDeclaredField("eventHandlerMap");
        map.setAccessible(true);
        Object handlers = ((java.util.Map<?, ?>) map.get(manager)).get(MouseEvent.MOUSE_RELEASED);
        if (handlers == null) return 0;
        Field first = handlers.getClass().getDeclaredField("firstRecord");
        first.setAccessible(true);
        int n = 0;
        for (Object r = first.get(handlers); r != null; ) {
            if (r.getClass().getSimpleName().contains("Filter")) n++;
            Field next = r.getClass().getSuperclass().getDeclaredField("nextRecord");
            next.setAccessible(true);
            r = next.get(r);
        }
        return n;
    }

    /** From here, each press, click and typed character the window's own filters hear, by its type and what it went to (describe()); heard() ends it and says them. */
    private final List<String> heard = new ArrayList<>();
    private javafx.event.EventHandler<Event> ear;
    public void listen() throws Exception {
        read(() -> {
            heard.clear();
            if (ear == null) {
                ear = e -> {
                    javafx.event.EventType<?> t = e.getEventType();
                    if (t == MouseEvent.MOUSE_PRESSED || t == MouseEvent.MOUSE_CLICKED || t == KeyEvent.KEY_TYPED)
                        heard.add(t.getName() + " " + (e.getTarget() instanceof Node n ? describe(n) : "the scene"));
                };
                stage.addEventFilter(Event.ANY, ear);
            }
            return null;
        });
    }
    public List<String> heard() throws Exception {
        return read(() -> {
            if (ear != null) stage.removeEventFilter(Event.ANY, ear);
            ear = null;
            return List.copyOf(heard);
        });
    }

    /**
     * What a stray press could change, in one line: the screen, the tour (down, the offer, or its card), the clock and its speed,
     * automatic building, the decisions logged, the founding page's preset, the orders typed on Build, the city open and what it has
     * built, and a dialog over it. Not the month: a clock a change starts may land one.
     */
    public String mark() throws Exception {
        waitOutDive();
        return read(() -> String.join(" | ",
                ui.currentScreen,
                !ui.tour.up() ? "no tour" : ui.tour.offering() ? "the offer" : "card " + (ui.tour.index() + 1),
                (ui.clockRunning ? "running" : "standing") + " at " + ui.speedIndex,
                "automatic " + ui.game.getAutoBuilder().isOn(),
                ui.game.getDecisions().size() + " decisions",
                "preset " + field("preset"),
                "founding step " + field("step"),
                ui.buildScreen.orderQty.values().stream().mapToLong(Long::longValue).sum() + " ordered",
                ui.game.getCityName() == null ? "no city" : ui.game.getCityName(),
                "built " + buildings(ui.game),
                ui.replayDialog() == null ? "no dialog" : "a dialog"));
    }

    /** How long a dive of the founding page is waited out before the window is read (ms): the flight and its landing. */
    static final int DIVE_MS = 120_000;

    /**
     * A dive the founding page has under way waited out, up to DIVE_MS: a city it founds as it lands is part of what a press did, so the mark is
     * read once it has landed, never while the globe is still on its way (REV-GLB1-B round 1, 20).
     */
    private void waitOutDive() throws Exception {
        long end = System.currentTimeMillis() + DIVE_MS;
        while (System.currentTimeMillis() < end && read(() -> Boolean.TRUE.equals(field("diving")))) Thread.sleep(POLL_MS);
    }

    /** A key pressed and kept down: its press alone. */
    public void keyDown(KeyCode code) throws Exception { actNow(() -> keyEvent(KeyEvent.KEY_PRESSED, code)); }

    /** The key still down sending its repeats, as a keyboard does while it is held (each in its own pass), then let go. */
    public void keyRepeatsThenUp(KeyCode code, int repeats) throws Exception {
        for (int i = 0; i < repeats; i++) {
            FollowBench.fx(() -> { keyEvent(KeyEvent.KEY_PRESSED, code); return null; });
            Thread.sleep(POLL_MS);
        }
        actNow(() -> keyEvent(KeyEvent.KEY_RELEASED, code));
    }

    /**
     * A click at this point of the scene, as a pointer makes one: its press, release and click, all three with this click count (2: a
     * double-click's second), as the scene routes them (gesture()). What its press went to, by the button it is part of, else its id
     * or class; null where nothing of the window is there.
     */
    public String clickAt(double x, double y, int count) throws Exception {
        String[] hit = {null};
        actNow(() -> hit[0] = gesture(x, y, javafx.scene.input.MouseButton.PRIMARY, count));
        return hit[0];
    }

    /* ----- the pointer, as the scene routes it (REV-TOUR2 delta 5) ----- */

    /**
     * The node a gesture's first press went to, and what it hung from then, kept while any button is down, as the scene keeps its
     * press target (Scene.MouseHandler's pdrEventTarget, JavaFX 21): a second button's press and every release go to it, not to what is
     * under the pointer. A node of that chain taken out of the scene once the press is out hands them to the first of the chain
     * still in it, for good, put back or not (handleNodeRemoval trims the chain it captured at the press), the release's click
     * as well; one taken out in its own press keeps them, out of the window. Let go when the last button is, or the pointer moves
     * with none down. The press's node null: the scene.
     */
    private Node pressTarget;
    private List<Node> pressHung = List.of();
    /** The first press is out (Scene's pdrInProgress): a removal from the chain from here on trims it. */
    private boolean pdr;
    /** The chain as the press found it, each node's scene watched for its removal. */
    private final List<Node> watched = new ArrayList<>();
    private final javafx.beans.value.ChangeListener<Scene> trim = (o, was, now) -> { if (now == null && pdr) trimToScene(); };
    private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown = java.util.EnumSet.noneOf(javafx.scene.input.MouseButton.class);

    /** Where the scene sends a press or a release now: the gesture's node while a button is down, else the deepest node at this point; null: the scene. */
    private Node aim(double x, double y) {
        return buttonsDown.isEmpty() ? deepAt(x, y) : pressTarget;
    }

    /** The gesture handed to the first of its chain still in the scene, as handleNodeRemoval hands it to what the removed node hung from; none: the scene. */
    private void trimToScene() {
        List<Node> chain = new ArrayList<>();
        if (pressTarget != null) chain.add(pressTarget);
        chain.addAll(pressHung);
        for (int i = 0; i < chain.size(); i++)
            if (chain.get(i).getScene() == stage.getScene()) {
                pressTarget = chain.get(i);
                pressHung = new ArrayList<>(chain.subList(i + 1, chain.size()));
                return;
            }
        pressTarget = null;
        pressHung = List.of();
    }

    private void unwatch() {
        for (Node n : watched) n.sceneProperty().removeListener(trim);
        watched.clear();
    }

    /** A press of this button here, these others down with it, as the scene sends it; what it went to (null: the scene). */
    private Node press(double x, double y, javafx.scene.input.MouseButton button, int count, javafx.scene.input.MouseButton... alsoDown) {
        boolean first = buttonsDown.isEmpty();
        Node target = aim(x, y);
        if (first) {
            unwatch();
            pdr = false;
            pressTarget = target;
            pressHung = new ArrayList<>();
            for (Node at = target == null ? null : target.getParent(); at != null; at = at.getParent()) pressHung.add(at);
            if (target != null) watched.add(target);
            watched.addAll(pressHung);
            for (Node n : watched) n.sceneProperty().addListener(trim);
        }
        buttonsDown.addAll(List.of(alsoDown));
        buttonsDown.add(button);
        Event.fireEvent(target != null ? target : stage.getScene(), mouseEvent(MouseEvent.MOUSE_PRESSED, x, y, button, count, down()));
        if (first) pdr = true;       // the scene trims its chain only once the press is out
        return target;
    }

    /** This button let go here, as the scene sends it: picked before it goes, to the gesture's node; its click, where it was down, to the deepest node both the gesture's node (as the release left it) and the one picked hang from after it. */
    private void release(double x, double y, javafx.scene.input.MouseButton button, int count, boolean click) {
        Node target = aim(x, y), beneath = deepAt(x, y);
        boolean was = buttonsDown.remove(button);
        Event.fireEvent(target != null ? target : stage.getScene(), mouseEvent(MouseEvent.MOUSE_RELEASED, x, y, button, count, down()));
        if (click && was) {
            List<javafx.event.EventTarget> pressed = hangsFrom(pressTarget), released = hangsFrom(beneath);
            javafx.event.EventTarget clicked = null;
            for (int i = pressed.size() - 1, j = released.size() - 1; i >= 0 && j >= 0 && pressed.get(i) == released.get(j); i--, j--) clicked = pressed.get(i);
            if (clicked != null) Event.fireEvent(clicked, mouseEvent(MouseEvent.MOUSE_CLICKED, x, y, button, count, down()));
        }
        if (buttonsDown.isEmpty()) letGo();
    }

    private void letGo() {
        buttonsDown.clear();
        unwatch();
        pdr = false;
        pressTarget = null;
        pressHung = List.of();
    }

    private javafx.scene.input.MouseButton[] down() { return buttonsDown.toArray(new javafx.scene.input.MouseButton[0]); }

    /**
     * A gesture of the pointer at this point of the scene, delivered as the scene delivers one (Scene.MouseHandler and its
     * ClickGenerator, JavaFX 21): the press to the deepest node there that takes a pointer (to the gesture's node, where a button is
     * still down); the release to that same node, the node under the pointer picked before the release goes; and the click to the
     * deepest node shared by the press's node (what it hung from, where the release took it out) and the one picked, as they hang after the release, the scene itself where they share
     * none. What the press went to, by describe(); null where nothing of the window is there.
     */
    private String gesture(double x, double y, javafx.scene.input.MouseButton button, int count) {
        if (buttonsDown.isEmpty() && deepAt(x, y) == null) return null;
        Node target = aim(x, y);
        String hit = target == null ? "the scene" : describe(target);
        press(x, y, button, count);
        release(x, y, button, count, true);
        return hit;
    }

    /** A node and what it hangs from now, to the scene, as the scene lists a target's hierarchy (the scene last, kept from the press); the scene alone for none. */
    private List<javafx.event.EventTarget> hangsFrom(Node n) {
        List<javafx.event.EventTarget> list = new ArrayList<>();
        for (Node at = n; at != null; at = at.getParent()) list.add(at);
        list.add(stage.getScene());
        return list;
    }

    /** A pointer's event at this point with this button, and these buttons down as it happens. */
    private static MouseEvent mouseEvent(javafx.event.EventType<MouseEvent> type, double x, double y, javafx.scene.input.MouseButton button, int count,
            javafx.scene.input.MouseButton... down) {
        java.util.Set<javafx.scene.input.MouseButton> d = java.util.Set.of(down);
        return new MouseEvent(type, x, y, x, y, button, count, false, false, false, false, d.contains(javafx.scene.input.MouseButton.PRIMARY),
                d.contains(javafx.scene.input.MouseButton.MIDDLE), d.contains(javafx.scene.input.MouseButton.SECONDARY), true, false, true, null);
    }

    /** A press alone at this point, these buttons down with it, its release not sent: a button held, or a release the window missed. What it went to, by describe(). */
    public String pressOnly(double x, double y, javafx.scene.input.MouseButton button, javafx.scene.input.MouseButton... alsoDown) throws Exception {
        String[] hit = {null};
        actNow(() -> {
            if (buttonsDown.isEmpty() && alsoDown.length == 0 && deepAt(x, y) == null) return;
            Node target = press(x, y, button, 1, alsoDown);
            hit[0] = target == null ? "the scene" : describe(target);
        });
        return hit[0];
    }

    /**
     * A press on a scratch spot over the window, the spot taken out of its layer and put back while the button is down, then the
     * release: what the press and the release went to, by describe(). The release goes to the layer, as JavaFX trims the gesture's
     * chain at a removal for good (handleNodeRemoval); the spot back in the scene does not get it back.
     */
    public List<String> pressPutBackRelease() throws Exception {
        List<String> went = new ArrayList<>();
        FollowBench.fx(() -> {
            javafx.scene.layout.Region spot = scratchSpot();
            javafx.scene.layout.Pane layer = (javafx.scene.layout.Pane) spot.getParent();
            javafx.event.EventHandler<MouseEvent> ear = e -> went.add(e.getEventType().getName() + " " + describe((Node) e.getTarget()));
            layer.addEventFilter(MouseEvent.ANY, ear);
            press(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1);
            layer.getChildren().remove(spot);
            layer.getChildren().add(spot);
            release(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1, false);
            layer.removeEventFilter(MouseEvent.ANY, ear);
            ui.windowStack.getChildren().remove(layer);
            return null;
        });
        settle();
        return went;
    }

    /**
     * A press on a scratch spot, its release and a second press of the same button, all in one FX turn, the second left down:
     * whether the window still counts it down a turn later, when the release's runLater has run. Then let go.
     */
    public boolean heldThroughQuickRepress() throws Exception {
        javafx.scene.layout.Region[] spot = {null};
        FollowBench.fx(() -> {
            spot[0] = scratchSpot();
            press(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1);
            release(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1, true);
            press(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 2);
            return null;
        });
        boolean held = read(() -> ui.replayPressHeld());
        FollowBench.fx(() -> {
            release(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 2, true);
            ui.windowStack.getChildren().remove(spot[0].getParent());
            return null;
        });
        settle();
        return held;
    }

    /**
     * A press on a scratch spot whose layer consumes every pointer event and takes itself out of the window in the press, as the
     * tour's does: whether the window still counts the press down once the release, sent to the spot out of the window,
     * has gone and its runLater has run.
     */
    public boolean heldAfterPressTakesItsLayer() throws Exception {
        FollowBench.fx(() -> {
            javafx.scene.layout.Region spot = scratchSpot();
            javafx.scene.layout.Pane layer = (javafx.scene.layout.Pane) spot.getParent();
            layer.addEventFilter(MouseEvent.ANY, e -> {
                if (e.getEventType() == MouseEvent.MOUSE_PRESSED) ui.windowStack.getChildren().remove(layer);
                e.consume();
            });
            press(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1);
            release(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1, false);
            return null;
        });
        boolean held = read(() -> ui.replayPressHeld());
        settle();
        return held;
    }

    /**
     * A press on a scratch spot left down, then the window hidden, as Stage.close() hides it (its WINDOW_HIDDEN): the release
     * filters on the spot while it is down; whether the window still counts it down after; and the filters left on the spot.
     */
    public int[] pressThenHidden() throws Exception {
        int[] seen = new int[3];
        FollowBench.fx(() -> {
            javafx.scene.layout.Region spot = scratchSpot();
            press(SPOT, SPOT, javafx.scene.input.MouseButton.PRIMARY, 1);
            seen[0] = releaseFilters(spot);
            Event.fireEvent(stage, new javafx.stage.WindowEvent(stage, javafx.stage.WindowEvent.WINDOW_HIDDEN));
            seen[1] = ui.replayPressHeld() ? 1 : 0;
            seen[2] = releaseFilters(spot);
            letGo();
            ui.windowStack.getChildren().remove(spot.getParent());
            return null;
        });
        settle();
        return seen;
    }

    /** The middle of the scratch spot, in the scene. */
    private static final double SPOT = 55;

    /** A scratch spot, 30 px a side at 40, 40, on a layer of its own over the window that takes no pointer itself: what a fixture presses where no screen acts. */
    private javafx.scene.layout.Region scratchSpot() {
        javafx.scene.layout.Pane layer = new javafx.scene.layout.Pane();
        layer.setId("bench-scratch");
        layer.setPickOnBounds(false);
        javafx.scene.layout.Region spot = new javafx.scene.layout.Region();
        spot.setId("bench-spot");
        spot.setManaged(false);
        spot.resizeRelocate(40, 40, 30, 30);
        spot.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(javafx.scene.paint.Color.BLACK, null, null)));
        layer.getChildren().add(spot);
        ui.windowStack.getChildren().add(layer);
        return spot;
    }

    /** Whether the window counts a button as down: its clock's redraw held (UserInterface.holdPresses()), read a turn after the last event, so its release's runLater has run. */
    public boolean pressHeld() throws Exception { return read(() -> ui.replayPressHeld()); }

    /** A button let go at this point, and its click, as the scene sends them (release()). */
    public void releaseAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception {
        actNow(() -> release(x, y, button, 1, true));
    }

    /** The pointer moved to this point with no button down, as the scene sends a move: whatever the bench held down is let go unheard, as the scene lets its press target go. */
    public void moveTo(double x, double y) throws Exception {
        actNow(() -> {
            letGo();
            Node target = deepAt(x, y);
            Event.fireEvent(target != null ? target : stage.getScene(), mouseEvent(MouseEvent.MOUSE_MOVED, x, y, javafx.scene.input.MouseButton.NONE, 0));
        });
    }

    /** What a click at this point would land on, as clickAt() names it. */
    public String landsOn(double x, double y) throws Exception { return read(() -> { Node n = deepAt(x, y); return n == null ? null : describe(n); }); }

    /** The centre in the scene of the button with these words (or name) on show: on the tour's card or offer while one is up, else on the page; null where none is. */
    public double[] buttonAt(String words) throws Exception {
        return read(() -> {
            Button[] hit = {null};
            if (ui.tour.card() != null) walk(ui.tour.card(), n -> { if (hit[0] == null && n instanceof Button b && words.equals(nameOf(b))) hit[0] = b; });
            ButtonBase b = hit[0] != null ? hit[0] : find(words);
            if (b == null) b = link(words);
            if (b == null) return null;
            Bounds s = b.localToScene(b.getLayoutBounds());
            return new double[] {s.getCenterX(), s.getCenterY()};
        });
    }

    /** The centre in the scene of the card's automatic building switch, null where the card on show has none. */
    public double[] switchAt() throws Exception {
        return read(() -> {
            Node sw = ui.tour.card() == null ? null : ui.tour.card().lookup("#" + Tour.SWITCH_ID);
            if (sw == null) return null;
            Bounds s = sw.localToScene(sw.getLayoutBounds());
            return new double[] {s.getCenterX(), s.getCenterY()};
        });
    }

    /** The first kind on Build's category page on show (BuildScreen.pageCards), null where the page has none. */
    public String firstKind() throws Exception { return read(() -> ui.buildScreen.pageCards.isEmpty() ? null : ui.buildScreen.pageCards.get(0).template().getName()); }

    /** A count typed on a kind's card (BuildScreen.orderQty), as the player's stepper leaves it: an order pending, which Enter builds. */
    public void order(String kind, long n) throws Exception { act(() -> ui.buildScreen.orderQty.put(kind, n)); }

    /** The deepest node of the window's own layers on show at this point that takes a pointer, the last drawn first, as the scene picks. */
    private Node deepAt(double x, double y) {
        if (x < 0 || y < 0 || x >= ui.windowStack.getWidth() || y >= ui.windowStack.getHeight()) return null;     // out of the window: no pointer press lands there (REV-TOUR2 delta 10)
        List<Node> layers = ui.windowStack.getChildren();
        for (int i = layers.size() - 1; i >= 0; i--) {
            Node hit = pick(layers.get(i), x, y);
            if (hit != null) return hit;
        }
        return null;
    }

    /**
     * The node the scene picks at this point in n, as Node.pickNode does (JavaFX 21, REV-TOUR2 delta 5): shown, taking a pointer, in
     * its clip; a parent's children, the last drawn first, wherever the parent's bounds hold the point, whether or not the parent
     * itself takes it there (a bare pane does not); then the parent itself where it does. Null where nothing in n takes it.
     */
    private static Node pick(Node n, double x, double y) {
        if (!n.isVisible() || n.isMouseTransparent()) return null;
        javafx.geometry.Point2D at = n.sceneToLocal(x, y);
        if (at == null) return null;
        Node clip = n.getClip();
        if (clip != null && !clip.contains(clip.parentToLocal(at))) return null;
        if (n instanceof Parent p) {
            if (!n.getBoundsInLocal().contains(at)) return null;
            List<Node> kids = p.getChildrenUnmodifiable();
            for (int i = kids.size() - 1; i >= 0; i--) {
                Node hit = pick(kids.get(i), x, y);
                if (hit != null) return hit;
            }
        }
        return n.contains(at) ? n : null;
    }

    /** A node by the button it is part of (its words or name), else its own id, else its class. */
    private static String describe(Node n) {
        for (Node at = n; at != null; at = at.getParent()) if (at instanceof Button b) return "button " + (buttonWords(b) != null ? buttonWords(b) : nameOf(b) != null ? nameOf(b) : "#" + b.getId());
        for (Node at = n; at != null; at = at.getParent()) if (at.getId() != null) return at.getId() + (at == n ? "" : " (" + n.getClass().getSimpleName() + ")");
        return n.getClass().getSimpleName();
    }

    /** A scroll of the wheel at this point of the scene, delivered to the layer a real pointer would land on. */
    public void scrollAt(double x, double y) throws Exception {
        act(() -> {
            Node target = topAt(x, y);
            if (target == null) return;
            Event.fireEvent(target, new javafx.scene.input.ScrollEvent(javafx.scene.input.ScrollEvent.SCROLL, x, y, x, y, false, false, false, false, true, false,
                    0, -120, 0, -120, javafx.scene.input.ScrollEvent.HorizontalTextScrollUnits.NONE, 0, javafx.scene.input.ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
        });
    }

    /** The page's own scroller's position (0 to 1; -1 where the page has none): what a wheel over the layer must leave alone. */
    public double pageScroll() throws Exception {
        return read(() -> {
            ScrollPane sp = ui.frame.scroller();
            return sp == null ? -1 : sp.getVvalue();
        });
    }

    /** The centre in the scene of the first node of the window's own layers with this id that is on show; null where none is. */
    public double[] centreOf(String id) throws Exception {
        return read(() -> {
            Node[] hit = {null};
            walk(ui.windowStack.getChildren().get(0), n -> { if (hit[0] == null && id.equals(n.getId()) && Tour.shown(n)) hit[0] = n; });
            if (hit[0] == null) return null;
            Bounds b = hit[0].localToScene(hit[0].getLayoutBounds());
            return new double[] {b.getCenterX(), b.getCenterY()};
        });
    }

    /** The console folded, as its own button folds it. */
    public void foldConsole() throws Exception { act(() -> ui.frame.console.fold()); }

    /** The id taken off every node of the window's own layers that carries it, as a screen that no longer sets it would leave them: the fixture for a control the tour cannot find. */
    public void dropId(String id) throws Exception {
        act(() -> walk(ui.windowStack.getChildren().get(0), n -> { if (id.equals(n.getId())) n.setId(null); }));
    }

    /** Whether the first laid node with this id lies wholly below the view of the scroller it stands in: automatic building's card under a short window's fold (REV-TOUR2 2). */
    public boolean belowView(String id) throws Exception {
        double[] v = inView(id);
        return v != null && v[0] >= v[3] - .5;
    }

    /** The first laid node with this id, its top and foot in the scene, and the top and foot of the scroller's view it stands in; null where it has none. */
    public double[] inView(String id) throws Exception {
        return read(() -> {
            Node[] hit = {null};
            walk(ui.windowStack.getChildren().get(0), n -> { if (hit[0] == null && id.equals(n.getId()) && laid(n)) hit[0] = n; });
            if (hit[0] == null) return null;
            for (Node p = hit[0].getParent(); p != null; p = p.getParent())
                if (p instanceof ScrollPane sp) {
                    Bounds c = hit[0].localToScene(hit[0].getLayoutBounds()), v = sp.localToScene(sp.getLayoutBounds());
                    return new double[] {c.getMinY(), c.getMaxY(), v.getMinY(), v.getMaxY()};
                }
            return null;
        });
    }

    /** Whether a node is laid in the window, read here and not through the tour: in the scene, it and every ancestor visible, with a size. */
    private static boolean laid(Node n) {
        if (n.getScene() == null) return false;
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return n.getLayoutBounds().getWidth() >= .5 && n.getLayoutBounds().getHeight() >= .5;
    }

    /** The map's key put out or folded by its button beside the zoom, a click on it as the mouse makes one (FrameBench.zoomButton(2), NeedsBarCheck 10). */
    public void mapKey() throws Exception { act(() -> FrameBench.click(ui.frame.zoom.getChildren().get(2))); }

    /** Whether the goal card stands aside because the map's key, out, covers its place (GoalCard.covered(), REV-TOUR2 7). */
    public boolean goalAside() throws Exception { return read(() -> ui.frame.goal.covered()); }

    /** Build opened on this category, as its strip opens it; and the category Build keeps, which the rail opens it on. */
    public void openBuild(String category) throws Exception { act(() -> { ui.openRail("build"); ui.buildScreen.openCategory(category); }); }
    public String buildCategory() throws Exception { return read(() -> ui.buildScreen.buildCategory); }

    /** Finances opened on this area (Borrow), as its hub's door opens it (financeArea() reads it back). */
    public void openFinances(String area) throws Exception { act(() -> { ui.openRail("finances"); ui.financesScreen.open(area, null, null); }); }

    /** Policy opened on this area (Taxes), as its hub's door opens it; and the area open (null: the hub). */
    public void openPolicy(String area) throws Exception { act(() -> { ui.openRail("policy"); ui.policyScreen.openArea(area); }); }
    public String policyArea() throws Exception { return read(() -> ui.policyScreen.policyArea); }

    /** How many layers the window stacks (the window's own, the menu's, a dialog, the tour's). */
    public int layerCount() throws Exception { return read(() -> ui.windowStack.getChildren().size()); }

    /** A rail page opened as its button opens it. */
    public void rail(String key) throws Exception { act(() -> ui.openRail(key)); }

    /** The window made another size, and drawn at it: the scene, what the player sees, this size, the stage as much larger as its frame. */
    public void resize(double width, double height) throws Exception {
        act(() -> {
            double[] f = frame();
            stage.setWidth(width + f[0]);
            stage.setHeight(height + f[1]);
        });
    }

    /**
     * The window's least as LeastWindow keeps it on a screen of this visual size {wide, high} (logical px), smaller than the least:
     * LeastWindow.least of that room at the stage's own scale and frame (WIN1: the bench's own screen holds the least, so without this
     * no window here is shorter than 720). It holds until the window's room changes, which a resize does not.
     */
    public void onScreen(double wide, double high) throws Exception {
        act(() -> {
            LeastWindow.Room r = LeastWindow.roomOf(stage);
            double[] l = LeastWindow.least(new LeastWindow.Room(new javafx.geometry.Rectangle2D(0, 0, wide, high), r.scaleX(), r.scaleY(), r.frameW(), r.frameH()));
            stage.setMinWidth(l[0]);
            stage.setMinHeight(l[1]);
        });
    }

    /** The frame round the scene, as LeastWindow reads it (none on a bench's undecorated stage). */
    private double[] frame() {
        return LeastWindow.frameOf(stage);
    }

    /** The room LeastWindow reads for this window: the visual bounds of the screen it is on {wide, high}, then its frame {wide, high} (logical px). */
    public double[] leastRoom() throws Exception {
        return read(() -> {
            LeastWindow.Room r = LeastWindow.roomOf(stage);
            return new double[] {r.visual().getWidth(), r.visual().getHeight(), r.frameW(), r.frameH()};
        });
    }

    /**
     * LeastWindow on a stage of its own, over rooms given here with this frame round the scene, the stage moved and rescaled as
     * a window moved between screens is (REV-TOUR2 delta 11, 12). The steps, the scale first set to 1: shown in visuals[0];
     * moved onto visuals[1] and shrunk to its least there; moved back onto visuals[0]; shrunk on visuals[1] again; rescaled to
     * 2, onto visuals[2]; rescaled to 1 there; shrunk on visuals[1] again; moved back onto visuals[0] with the room read
     * mid-change (its frame the stage less its scene, as delta 12 found it); rescaled to 2 onto visuals[2]; moved onto
     * visuals[0], its scale left at 2, as Windows leaves it until most of the window is there (delta 13). A visual is {wide,
     * high, the screen's scale}. One row a step: the stage's least {wide, high} as the step leaves it, how many times its least width
     * has been set, its output scale, how many times the room was read in the step, then its scene {wide, high} once a pulse has
     * resized it. The scale is changed as a move between screens changes it, through JavaFX's own WindowHelper.notifyScaleChanged
     * (FrameBench's way to WindowHelper).
     */
    public static double[][] leastFollows(double[][] visuals, double[] frame) throws Exception {
        java.lang.reflect.Method rescale = Class.forName("com.sun.javafx.stage.WindowHelper").getMethod("notifyScaleChanged", javafx.stage.Window.class, double.class, double.class);
        double[][] room = {visuals[0]};
        int[] sets = {0}, reads = {0};
        boolean[] midway = {false};
        Stage s = FollowBench.fx(() -> {
            Stage st = new Stage();
            st.initStyle(StageStyle.UNDECORATED);
            st.setOpacity(0);
            st.setScene(new Scene(new VBox(), 1000, 700));
            st.setX(-5000);
            st.setY(0);
            st.minWidthProperty().addListener((o, was, now) -> sets[0]++);
            new LeastWindow(st, w -> {
                reads[0]++;
                double[] f = midway[0] ? new double[] {Math.max(0, w.getWidth() - w.getScene().getWidth()), Math.max(0, w.getHeight() - w.getScene().getHeight())} : LeastWindow.frameOf(w);
                return new LeastWindow.Room(new javafx.geometry.Rectangle2D(0, 0, room[0][0], room[0][1]), room[0][2], room[0][2], w.getOutputScaleX(), w.getOutputScaleY(), f[0] + frame[0], f[1] + frame[1]);
            });
            return st;
        });
        Callable<Void> shrink = () -> {
            room[0] = visuals[1];
            s.setX(s.getX() + 1);
            s.setWidth(s.getMinWidth());
            s.setHeight(s.getMinHeight());
            return null;
        }, grow = () -> {
            room[0] = visuals[0];
            s.setX(s.getX() + 1);
            return null;
        };
        List<double[]> rows = new ArrayList<>();
        try {
            leastStep(s, rows, sets, reads, () -> {
                s.show();
                rescale.invoke(null, s, 1.0, 1.0);
                return null;
            });
            leastStep(s, rows, sets, reads, shrink);
            leastStep(s, rows, sets, reads, grow);
            leastStep(s, rows, sets, reads, shrink);
            Callable<Void> toBig = () -> {
                room[0] = visuals[2];
                rescale.invoke(null, s, 2.0, 2.0);
                return null;
            };
            leastStep(s, rows, sets, reads, toBig);
            leastStep(s, rows, sets, reads, () -> {
                rescale.invoke(null, s, 1.0, 1.0);
                return null;
            });
            leastStep(s, rows, sets, reads, shrink);
            leastStep(s, rows, sets, reads, () -> {
                midway[0] = true;
                try {
                    return grow.call();
                } finally {
                    midway[0] = false;
                }
            });
            leastStep(s, rows, sets, reads, toBig);
            leastStep(s, rows, sets, reads, grow);
        } finally {
            FollowBench.fx(() -> {
                s.hide();
                return null;
            });
        }
        return rows.toArray(double[][]::new);
    }

    /** One of leastFollows' steps: the step, its row, then the scene once a pulse has resized it to the stage (three seconds at most). */
    private static void leastStep(Stage s, List<double[]> rows, int[] sets, int[] reads, Callable<Void> step) throws Exception {
        double[] row = FollowBench.fx(() -> {
            reads[0] = 0;
            step.call();
            return new double[] {s.getMinWidth(), s.getMinHeight(), sets[0], s.getOutputScaleX(), reads[0], 0, 0};
        });
        rows.add(row);
        for (int i = 0; i < 150; i++) {
            double[] now = FollowBench.fx(() -> new double[] {s.getScene().getWidth(), s.getScene().getHeight(), s.getWidth(), s.getHeight()});
            row[5] = now[0];
            row[6] = now[1];
            if (now[0] == now[2] && now[1] == now[3]) return;
            Thread.sleep(20);
        }
    }

    /** The window as it stands, as a PNG named for the card, into this folder (the notes' pictures). */
    public void tourPicture(File folder, String name) throws Exception {
        folder.mkdirs();
        picture(new File(folder, name + ".png"));
    }

    /** A buildings summary of the city for the harness's "untouched" comparison: every template's name and how many stand. */
    public static String buildings(Game g) {
        StringBuilder out = new StringBuilder();
        for (var t : g.getBuildingManager().getTemplates()) {
            long n = g.getBuildingManager().countByName(t.getName());
            if (n > 0) out.append(t.getName()).append('=').append(n).append(' ');
        }
        return out.toString().trim();
    }

    /* ----- the first hour's plain labels, found by their ids (TOUR1, section 7) ----- */

    /** Every word on show in the window's own layer (the tour's is another): the strip, the rail, the page, the console and the alert row, one to a label or run of text. */
    public List<String> windowWords() throws Exception {
        return read(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.windowStack.getChildren().get(0), n -> {
                if (!visible(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText());
                else if (n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank() && !(t.getParent() instanceof Labeled) && !inTextBox(t)) out.add(t.getText());
            });
            return out;
        });
    }

    /** What is wrong with the strip across the top of the window (faults()' rules on the header): words past the window, cut short, over other words. */
    public List<String> headerFaults() throws Exception { return read(() -> faultsOn(ui.header)); }

    /** The strip's tiles: the width they need whole, their figures never cut (HeadlineRow's least width), and the width the row has: {needed, room}. */
    public double[] stripRoom() throws Exception {
        return read(() -> {
            HeadlineRow[] row = {null};
            walk(ui.header, n -> { if (n instanceof HeadlineRow r) row[0] = r; });
            return row[0] == null ? new double[] {Double.NaN, Double.NaN} : new double[] {row[0].minWidth(-1), row[0].getWidth()};
        });
    }

    /** The alert chip's names as the row draws them (AlertRow.names()). */
    public List<String> chipNames() throws Exception { return read(() -> ui.frame.alerts.names()); }

    /** The INFLATION tile's figure before the first rate, as the screen builds it (UserInterface.firstRateFigure). */
    public static String firstRateFigure(boolean based, int months, boolean narrow) { return UserInterface.firstRateFigure(based, months, narrow); }
    public static String firstRate() { return UserInterface.FIRST_RATE; }
    public static String firstRateNarrow() { return UserInterface.FIRST_RATE_NARROW; }

    /** The line the strip's GDP tile draws beside its figure, "" where the row left it out (HeadlineRow: a line without the room). */
    public String gdpLine() throws Exception { return tileLine(UserInterface.GDP); }

    /** A strip tile's line: its visible labels are its label, its figure and its line, in that order; "" where it draws none. */
    String tileLine(String label) throws Exception {
        return read(() -> {
            String[] out = {null};
            walk(ui.header, n -> {
                if (out[0] != null || !(n instanceof HeadlineTile)) return;
                List<String> shown = new ArrayList<>();
                walk(n, k -> { if (k instanceof javafx.scene.control.Label l && k.isVisible() && l.getText() != null && !l.getText().isEmpty()) shown.add(l.getText()); });
                if (!shown.isEmpty() && shown.get(0).equals(label)) out[0] = shown.size() > 2 ? shown.get(2) : "";
            });
            return out[0] == null ? "" : out[0];
        });
    }

    /** The word the strip's treasury block shows beside the cash for this city's open alerts (HeadlineTile.stateOf): "" where none is about it. */
    public static String treasuryState(Game g) { return HeadlineTile.stateOf(g.getAlerts().view(g), HeadlineTile.Tile.TREASURY); }

    /** The OUT OF WORK tile's line, in its narrow form and its normal one (the wide form where no one is free is CityNeeds.NO_WORKERS_FREE). */
    public static String noneFree() { return UserInterface.NONE_FREE; }
    public static String joblessNormal() { return UserInterface.JOBLESS_NORMAL; }

    /** The GDP tile's line in the second year, wide and narrow. */
    public static String growthAt24() { return UserInterface.GROWTH_AT_24; }
    public static String growthAt24Narrow() { return UserInterface.GROWTH_AT_24_NARROW; }

    /** The console's debt link for this city, and the words it is made of; the console's rollover tail, and the OWED figure's note as the console's own reading builds it. */
    public static String bookWords(Game g) { return BottomConsole.bookWords(g); }
    public static String debts() { return BottomConsole.DEBTS; }
    public static String noDebts() { return BottomConsole.NO_DEBTS; }
    public static String rollsWords(Game g) { return BottomConsole.rollsWords(g); }
    public static String owedNote() { return BottomConsole.OWED_NOTE; }
    public static String owedNote(Game g) { return BottomConsole.reading(g, GamePrefs.ConsoleFigure.OWED, null).note(); }

    /** The People page's note for the OUT OF WORK figure, as the page builds it (PeopleScreen.outOfWorkNote). */
    public static String outOfWorkNote(double jobless, double unemployed, long unfilled) { return PeopleScreen.outOfWorkNote(jobless, unemployed, unfilled); }

    /** The rollover chips' words on the Finances page (FinancesScreen.ROLLOVER_CHIPS). */
    public static List<String> rolloverChips() { return List.of(FinancesScreen.ROLLOVER_CHIPS); }

    /** What the alert chip calls an amber of this kind (AlertRow.shortName), and the four short names TOUR1 gave. */
    public static String shortName(Alerts.Kind kind) { return AlertRow.shortName(kind, ""); }
    public static List<String> policyTabs() { return List.of(PolicyScreen.TAXES, PolicyScreen.WAGES, PolicyScreen.CREDIT, PolicyScreen.PROMISES); }
    public static String bankTrust() { return AlertRow.BANK_TRUST; }
    public static String bankCapital() { return AlertRow.BANK_CAPITAL; }
    public static String firmsBust() { return AlertRow.FIRMS_BUST; }
    public static String dollarDebt() { return AlertRow.DOLLAR_DEBT_NAME; }

    /* ----- what is wrong with the page ----- */

    /**
     * What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words
     * over words (OpeningBench.faults' rules for the whole page on show). A text in a scroller counts as far as the
     * scroller shows it.
     */
    public List<String> faults() throws Exception {
        return read(() -> faultsOn(page()));
    }

    /** faults()' rules for whatever is under this node, on the screen's thread. */
    private List<String> faultsOn(Node root) {
        List<String> out = new ArrayList<>();
        Scene sc = stage.getScene();
        List<javafx.scene.text.Text> texts = new ArrayList<>();
        List<Bounds> shown = new ArrayList<>();
        walk(root, n -> {
            if (!visible(n)) return;
            if (n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank() && !inTextBox(t)) {
                Bounds b = shown(t);
                if (b == null) return;
                texts.add(t);
                shown.add(b);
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
                if (texts.get(i).getParent() instanceof javafx.scene.text.TextFlow && texts.get(i).getParent() == texts.get(j).getParent()) continue;
                Bounds a = shown.get(i), b = shown.get(j);
                double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                if (w > 2 && h > 4) out.add("over each other: \"" + texts.get(i).getText() + "\" and \"" + texts.get(j).getText() + "\"");
            }
        }
        return out;
    }

    /**
     * What the button with these words stands over: every other button whose face it overlaps, and every word outside it
     * that it covers, and whether it is inside the window. The overlap rule in faults() reads words only, and a button's
     * face is no word.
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
                Bounds b = shown(n);
                if (b == null) return;
                double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                if (w > 0 && h > 0) out.add(button ? "over the button \"" + buttonWords((Button) n) + "\"" : "over \"" + ((javafx.scene.text.Text) n).getText() + "\"");
            });
            return out;
        });
    }

    /** The window as it stands, as a PNG (the notes' pictures). */
    public void picture(File file) throws Exception {
        javafx.scene.image.WritableImage img = read(() -> stage.getScene().snapshot(null));
        PagePictures.png(img, file);
    }

    /** Whether the screen's thread is free: a task put on it now runs within so many milliseconds. */
    public boolean fxFree(long ms) throws Exception {
        CountDownLatch ran = new CountDownLatch(1);
        Platform.runLater(ran::countDown);
        return ran.await(ms, TimeUnit.MILLISECONDS);
    }

    /* ----- the machinery ----- */

    /** The page on show: the title layer's content while it is over the window, else the middle column. */
    private Node page() {
        return ui.titleContent() != null && ui.titleContent().getScene() != null ? ui.titleContent() : ui.rootMenu;
    }

    private ButtonBase link(String words) {
        ButtonBase[] hit = new ButtonBase[1];
        walk(page(), n -> { if (hit[0] == null && visible(n) && n instanceof javafx.scene.control.Hyperlink h && words.equals(h.getText())) hit[0] = h; });
        return hit[0];
    }

    private Button find(String words) {
        Button[] hit = new Button[1];
        walk(page(), n -> {
            if (hit[0] == null && visible(n) && n instanceof Button b && words.equals(buttonWords(b))) hit[0] = b;
        });
        return hit[0];
    }

    /** The card over the window (SVS1: Quit's question, the exit that could not save, "Keep <city>?"), its button with these words, or null. */
    private Button onCard(String words) {
        Node card = ui.replayDialog();
        if (card == null) return null;
        Button[] hit = new Button[1];
        walk(card, n -> {
            if (hit[0] == null && visible(n) && n instanceof Button b && words.equals(buttonWords(b))) hit[0] = b;
        });
        return hit[0];
    }

    /** Whether the card up over the window has a button with these words. */
    public boolean cardHas(String words) throws Exception { return read(() -> onCard(words) != null); }

    /** (SVS1) Whether a line of the card up over the window says these words. */
    public boolean cardSays(String words) throws Exception {
        return read(() -> {
            Node card = ui.replayDialog();
            if (card == null) return false;
            boolean[] hit = new boolean[1];
            walk(card, n -> { if (n instanceof javafx.scene.control.Label l && l.getText() != null && l.getText().contains(words)) hit[0] = true; });
            return hit[0];
        });
    }

    /** (SVS1) Whether the window holds a numbered Save's failure back for the exit waiting in the writer. */
    public boolean saveFailureHeld() throws Exception { return read(() -> ui.failedSave != null); }

    /** The card's button with these words pressed. */
    public void pressOnCard(String words) throws Exception {
        act(() -> {
            Button b = onCard(words);
            if (b == null) throw new IllegalStateException("no card button \"" + words + "\" on show");
            b.fire();
        });
    }

    /** (SVS1 REV #11, #15) How many exits the window asked for: its exit seam counts them here, and the JVM goes on. */
    public int exits() { return exits.get(); }

    private final java.util.concurrent.atomic.AtomicInteger exits = new java.util.concurrent.atomic.AtomicInteger();

    /** The card's headline (its first label), or null with no card up. */
    public String cardHeadline() throws Exception {
        return read(() -> {
            Node card = ui.replayDialog();
            if (card == null) return null;
            String[] first = new String[1];
            walk(card, n -> { if (first[0] == null && n instanceof javafx.scene.control.Label l) first[0] = l.getText(); });
            return first[0];
        });
    }

    /**
     * (SVS1 REV #11, #15) Quit pressed as a player presses it - Quit's question up, then its Quit - and whether the window's thread
     * came back within {@code ms}: it never waits for the writer. A window that does wait keeps its thread until the writer goes on.
     */
    public boolean quitReturnsWithin(long ms) throws Exception {
        java.util.concurrent.FutureTask<Void> t = new java.util.concurrent.FutureTask<>(() -> {
            ui.replayQuit();
            Button quit = onCard("Quit");
            if (quit == null) throw new IllegalStateException("Quit's question has no Quit");
            quit.fire();
            return null;
        });
        Platform.runLater(t);
        try { t.get(ms, java.util.concurrent.TimeUnit.MILLISECONDS); }
        catch (java.util.concurrent.TimeoutException waited) { return false; }
        settle();
        return true;
    }

    /** (SVS1 REV #15) The window's close asked for as the title bar's close asks it: a close request through the stage's own handler. */
    public void requestClose() throws Exception {
        act(() -> stage.fireEvent(new javafx.stage.WindowEvent(stage, javafx.stage.WindowEvent.WINDOW_CLOSE_REQUEST)));
    }

    /** Whether the window is still up. */
    public boolean windowShowing() throws Exception { return read(() -> stage.isShowing()); }

    /** (SVS1 REV #17) A numbered Save handed to the writer as the Save page's button hands it (UserInterface.saveInBackground). */
    public void saveToSlot(int slot) throws Exception {
        act(() -> {
            java.lang.reflect.Method m = UserInterface.class.getDeclaredMethod("saveInBackground", int.class, String.class);
            m.setAccessible(true);
            m.invoke(ui, slot, null);
        });
    }

    /** A button's words: its own, or the first label of its graphic (the main menu's buttons). */
    private static String buttonWords(Button b) {
        if (b.getText() != null && !b.getText().isEmpty()) return b.getText();
        List<String> in = new ArrayList<>();
        if (b.getGraphic() != null) walk(b.getGraphic(), n -> { if (n instanceof Labeled l && l.getText() != null) in.add(l.getText()); });
        return in.isEmpty() ? null : in.get(0);
    }

    /** A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. */
    private static Bounds shown(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        double minX = b.getMinX(), minY = b.getMinY(), maxX = b.getMaxX(), maxY = b.getMaxY();
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (!(p instanceof ScrollPane sp)) continue;
            Bounds v = sp.localToScene(sp.getLayoutBounds());
            minX = Math.max(minX, v.getMinX());
            minY = Math.max(minY, v.getMinY());
            maxX = Math.min(maxX, v.getMaxX());
            maxY = Math.min(maxY, v.getMaxY());
        }
        return maxX <= minX || maxY <= minY ? null : new javafx.geometry.BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    private static boolean isIn(Node n, Node in) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p == in) return true;
        return false;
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

    /** As act(), with no wait for what comes later: the input fence's table, whose pairs wait on what a change brings (FirstHourCheck.pair). */
    private void actNow(Act a) throws Exception {
        FollowBench.fx(() -> { a.run(); return null; });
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
