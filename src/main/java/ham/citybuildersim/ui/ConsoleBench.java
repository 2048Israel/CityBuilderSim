package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.GamePrefs.ConsoleFigure;
import ham.citybuildersim.GamePrefs.ConsoleWing;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * The bottom console in the real window, read and pressed for UiSteadyCheck (UX14).
 * WHY. The wings must keep the map and the page's place, which a console on a scene of its own cannot prove.
 */
public final class ConsoleBench {
    private ConsoleBench() { }

    /** The console's sections; the focused run uses the same fixture and assertions as the whole walk. */
    public static int run(Game walk, PrintStream out) throws Exception {
        Checks checks = new Checks(out);
        int walkMonth = walk.getMonth();
        Game game = FollowBench.fx(() -> {
            Game city = LongPlaytest.probeTodayCity(GameFiles.scratch("console"), null);
            LongPlaytest.probePlay(city, walkMonth);
            return city;
        });
        checks.that("the console owns a separate scratch city at the page walk's starting month (" + walkMonth + ")",
                game != walk && game.getMonth() == walkMonth);
        GamePrefs prefs = GamePrefs.load(game.getGameFiles());
        prefs.setFullScreen(false); prefs.save(game.getGameFiles());
        FrameBench bench = new FrameBench(game);
        boolean present;
        try {
            out.println("--- 6. the crowned console: present on the young town's map ---");
            try { Frame.class.getDeclaredField("console"); present = true; }
            catch (NoSuchFieldException absent) { present = false; }
            out.println("month " + game.getMonth() + ", debt/GDP " + game.getDebtToGdp()
                    + ", owed " + game.getCityDebt() + ", annual GDP " + game.getEconomyManager().getNationalAccounts().getAnnualisedGdp());
            checks.that("the map has its own bottom console", present);
            if (System.getProperty("cbs.consolePicture") != null) bench.mapIdle(4000);
            picture(bench, "");
            // The baseline still reports the finding, rather than throwing on a missing field.
            if (!present) return checks.fails;
            if (Boolean.getBoolean("cbs.consolePlacesOnly")) {
                issueForScroll(game, bench, checks);
                section(checks, "console and construction places", () -> places(game, bench, checks));
                return checks.fails;
            }
            beforePicture(bench);
            section(checks, "console layout", () -> layout(bench, checks));
            section(checks, "console doors", () -> doors(bench, checks));
            section(checks, "console inset", () -> inset(bench, checks));
            section(checks, "console figures", () -> figures(game, bench, checks));
            section(checks, "console and construction places", () -> places(game, bench, checks));
            section(checks, "console actions", () -> actions(game, bench, checks));
        } finally {
            Node oldRoot = bench.read(() -> bench.ui().frame.ground);
            checks.that("the console fixture owns a drawing scene before closing", bench.read(() -> oldRoot.getScene() != null));
            bench.shut();
            checks.that("closing the console window detaches its old drawing scene", bench.read(() -> oldRoot.getScene() == null));
        }
        section(checks, "quick build and the card ordering one building", () -> quickBuild(checks));
        section(checks, "console and Finances booking the same money", () -> money(checks));
        section(checks, "a zero-coupon bill's terms on the debt card", () -> discountBill(checks));
        return checks.fails;
    }

    private static final class Checks {
        final PrintStream out;
        int fails;
        Checks(PrintStream out) { this.out = out; }
        void that(String label, boolean ok) {
            out.println("  " + label + " " + (ok ? "OK" : "FAIL"));
            if (!ok) fails++;
        }
    }

    private interface Work { void run() throws Exception; }

    private static void section(Checks checks, String name, Work work) {
        try { work.run(); }
        catch (Throwable failure) {
            checks.that(name + " completes: " + failure, false);
            failure.printStackTrace(checks.out);
        }
    }

    /** Let the same pulses that lay the real window finish; no private drawing shortcut. */
    private static void settle(FrameBench bench) throws Exception {
        for (int i = 0; i < 3; i++) {
            Thread.sleep(35);
            bench.read(() -> {
                Parent root = bench.ui().frame.ground.getScene().getRoot();
                root.applyCss(); root.layout();
                return null;
            });
        }
    }

    /** Observe a real Scene post-layout pulse, including repacking draws the frame makes during layout. */
    private static void postLayout(FrameBench bench) throws Exception {
        var laid = new java.util.concurrent.CompletableFuture<Void>();
        bench.read(() -> {
            javafx.scene.Scene scene = console(bench).box.getScene();
            scene.addPostLayoutPulseListener(new Runnable() {
                @Override public void run() {
                    Runnable pulse = this;
                    javafx.application.Platform.runLater(() -> scene.removePostLayoutPulseListener(pulse));
                    laid.complete(null);
                }
            });
            javafx.application.Platform.requestNextPulse();
            return null;
        });
        laid.get(5, java.util.concurrent.TimeUnit.SECONDS);
        settle(bench);
    }

    private static BottomConsole console(FrameBench bench) { return bench.ui().frame.console; }

    private static void click(FrameBench bench, Supplier<Node> node) throws Exception {
        bench.read(() -> {
            Node control = Objects.requireNonNull(node.get(), "the control is on show");
            if (control instanceof Button button && button.getOnAction() != null) {
                if (button.isDisabled()) throw new IllegalStateException("the button is disabled: " + button.getText());
                button.fire();
            } else if (control instanceof Pieces.ActionButton) {
                Event.fireEvent(control, FrameBench.mouse(control, MouseEvent.MOUSE_PRESSED, true));
                Event.fireEvent(control, FrameBench.mouse(control, MouseEvent.MOUSE_RELEASED, false));
                Event.fireEvent(control, FrameBench.mouse(control, MouseEvent.MOUSE_CLICKED, false));
            } else FrameBench.click(control);
            return null;
        });
        settle(bench);
    }

    /** Labels are found as the player reads them; a setting's words can stand inside its clickable cell. */
    private static Node control(Node root, String text) {
        Node[] found = {null};
        FrameBench.walk(root, node -> {
            if (found[0] != null || !(node instanceof Labeled label) || !text.equals(label.getText()) || !PagePictures.shown(node)) return;
            Node hand = node;
            while (hand != null && hand != root && !actionable(hand)) hand = hand.getParent();
            if (hand != null && actionable(hand)) found[0] = hand;
        });
        return found[0];
    }

    private static boolean actionable(Node node) {
        return node.getOnMouseClicked() != null || node instanceof Pieces.ActionButton
                || node instanceof Button button && button.getOnAction() != null;
    }

    private static void press(FrameBench bench, Supplier<Node> root, String text) throws Exception {
        click(bench, () -> control(root.get(), text));
    }

    /** An icon button is found as a reader of the screen finds it, by the words it is named with (UX27: the chooser, a card's close). */
    private static Node named(Node root, String words) {
        return nodes(root).stream().filter(n -> words.equals(n.getAccessibleText()) && actionable(n) && PagePictures.shown(n)).findFirst().orElse(null);
    }

    private static void pressNamed(FrameBench bench, Supplier<Node> root, String words) throws Exception {
        click(bench, () -> named(root.get(), words));
    }

    private static void enter(FrameBench bench, Supplier<TextField> field, String text) throws Exception {
        bench.read(() -> {
            TextField box = Objects.requireNonNull(field.get(), "the entry is on show");
            box.requestFocus(); box.setText(text);
            box.getOnAction().handle(new ActionEvent(box, box));
            return null;
        });
        settle(bench);
    }

    private static TextField entry(Node root, String prompt) {
        return nodes(root).stream().filter(n -> n instanceof TextField field && prompt.equals(field.getPromptText()) && PagePictures.shown(n))
                .map(TextField.class::cast).findFirst().orElse(null);
    }

    private static boolean clear(double[] a, double[] b) {
        return a != null && (b == null || a[0] + a[2] <= b[0] + .5 || b[0] + b[2] <= a[0] + .5
                || a[1] + a[3] <= b[1] + .5 || b[1] + b[3] <= a[1] + .5);
    }

    private static List<Node> nodes(Node root) {
        List<Node> result = new ArrayList<>();
        FrameBench.walk(root, result::add);
        return result;
    }

    private static boolean same(double[] before, double[] after) {
        if (before == null || after == null || before.length != after.length) return false;
        for (int i = 0; i < before.length; i++) if (Math.abs(before[i] - after[i]) > 1e-9 * Math.max(1, Math.abs(before[i]))) return false;
        return true;
    }

    private static void layout(FrameBench bench, Checks checks) throws Exception {
        for (int width : List.of(1920, 1536, 1280)) { // 1280 x 720 the least window (WIN1; 1024 x 768 before)
            bench.size(width, width == 1920 ? 1080 : width == 1536 ? 864 : 720);
            bench.open("ground", null, null);
            for (boolean panel : List.of(false, true)) {
                if (panel) bench.read(() -> { bench.ui().buildScreen.openCategory("Overview"); return null; });
                settle(bench);
                double[] shell = bench.read(() -> FrameBench.box(console(bench).shell));
                checks.that(width + (panel ? " beside Build" : " on the map") + ": shell stays clear of the page's foot and zoom",
                        clear(shell, bench.sheetBox()) && clear(shell, bench.zoomBox()));
                checks.that(width + (panel ? " beside Build" : " on the map") + ": the crown is 110 px and the shoulder 82 px",
                        bench.read(() -> {
                            BottomConsole c = console(bench);
                            SVGPath edge = (SVGPath) c.shell.getChildren().getFirst();
                            return Math.abs(c.shell.getHeight() - BottomConsole.CROWN) < .5 && BottomConsole.CROWN == 110
                                    && BottomConsole.END == 82 && edge.getContent().contains("," + (BottomConsole.CROWN - BottomConsole.END))
                                    && edge.getBoundsInLocal().getMinY() < (BottomConsole.CROWN - BottomConsole.END) / 2;
                        }));
                if (width == 1536 && !panel) {
                    checks.that("1536 on the map: all five default debt figures, including " + FinanceFigures.YOUR_RATE
                                    + ", are visible, fit inside the right wing and do not overlap",
                            bench.read(() -> laptopFigures(console(bench))));
                    picture(bench, "-laptop");
                }
                if (width == 1536 && panel) picture(bench, "-panel");
            }
        }
        bench.open("ground", null, null);
        bench.size(1920, 1080);
        double[] view = bench.view();
        click(bench, () -> console(bench).knob);
        checks.that("folding keeps the map's place and zoom and leaves only the handle and small shell",
                same(view, bench.view()) && bench.read(() -> console(bench).folded && !console(bench).wings.isVisible()
                        && console(bench).shell.getWidth() <= 168.5));
        picture(bench, "-folded");
        click(bench, () -> console(bench).knob);
        checks.that("unfolding keeps the map's place and zoom", same(view, bench.view()) && bench.read(() -> !console(bench).folded));
        List<Node> old = bench.read(() -> nodes(console(bench).box));
        List<String> shape = bench.read(() -> snapshot(console(bench).box));
        bench.redraw();
        checks.that("an unchanged clock redraw makes, drops and grows no console node",
                old.equals(bench.read(() -> nodes(console(bench).box))) && shape.equals(bench.read(() -> snapshot(console(bench).box)))
                        && bench.read(() -> console(bench).pool.lastMade() == 0));
    }

    /* ----- UX27: the doors drawn to UX14's mock-01 ----- */

    /** The doors are one size on one line, clear of the window's foot, and answer the pointer and the press, then rest again. */
    private static void doors(FrameBench bench, Checks checks) throws Exception {
        checks.out.println("--- 6b. the console's doors: one size on one line, clear of the window's foot, answering the pointer ---");
        for (int width : List.of(1920, 1536)) {
            bench.size(width, width == 1920 ? 1080 : 864);
            bench.open("ground", null, null);
            settle(bench);
            checks.that(width + ": Borrow, Buy back and Rollover stand " + (int) BottomConsole.BUTTON_TALL + " px tall on one line",
                    bench.read(() -> {
                        List<double[]> boxes = new ArrayList<>();
                        for (String text : List.of("Borrow", "Buy back", "Rollover")) {
                            Node door = control(console(bench).wings, text);
                            if (door == null) return false;
                            boxes.add(FrameBench.box(door));
                        }
                        return boxes.stream().allMatch(b -> Math.abs(b[3] - BottomConsole.BUTTON_TALL) < .5
                                && Math.abs(b[1] - boxes.getFirst()[1]) < .5);
                    }));
            checks.that(width + ": the quick-build tiles are " + (int) BottomConsole.TILE + " px squares on one line",
                    bench.read(() -> {
                        List<double[]> boxes = squares(console(bench)).stream().map(FrameBench::box).toList();
                        return boxes.size() >= 2 && boxes.stream().allMatch(b -> Math.abs(b[2] - BottomConsole.TILE) < .5
                                && Math.abs(b[3] - BottomConsole.TILE) < .5 && Math.abs(b[1] - boxes.getFirst()[1]) < .5);
                    }));
            checks.that(width + ": nothing in either wing stands within " + (int) BottomConsole.PAD + " px of the window's foot or outside the shell",
                    bench.read(() -> {
                        BottomConsole c = console(bench);
                        double foot = c.box.getScene().getHeight() - BottomConsole.PAD;
                        double[] shell = FrameBench.box(c.shell);
                        return nodes(c.wings).stream().filter(PagePictures::shown).map(FrameBench::box)
                                .allMatch(b -> b[1] + b[3] <= foot + .5 && within(b, shell));
                    }));
        }
        bench.size(1920, 1080);
        bench.open("ground", null, null);
        settle(bench);
        checks.that("Borrow, Buy back, a tile, the chooser and the knob each look different under the pointer and pressed, and rest again",
                bench.read(() -> {
                    BottomConsole c = console(bench);
                    Node borrow = control(c.wings, "Borrow"), buyBack = control(c.wings, "Buy back"), chooser = named(c.wings, BottomConsole.CHOOSE);
                    StackPane square = squares(c).getFirst();
                    return answers(borrow, borrow) && answers(buyBack, buyBack) && answers(square.getParent(), square)
                            && answers(chooser, chooser) && answers(c.knob, c.knob);
                }));
        double[] view = bench.view();
        for (int icon : List.of(0, 1)) {
            click(bench, () -> console(bench).knob);
            click(bench, () -> console(bench).foldIcons.getChildren().get(icon));
            checks.that("folded, the " + (icon == 0 ? "build" : "money") + " icon unfolds the console with the map in place",
                    same(view, bench.view()) && bench.read(() -> !console(bench).folded && console(bench).wings.isVisible()));
        }
    }

    /**
     * No word or door within PAD of an edge (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is
     * unprofessional"): at 1920 and the laptop's 1536, the wings as they open, folded, each card, and the other wings on both sides;
     * the check is shown red by a label pushed past the inset, and every building's name fits a tile whole or shortened on purpose.
     */
    private static void inset(FrameBench bench, Checks checks) throws Exception {
        checks.out.println("--- 6c. nothing in the console within " + (int) BottomConsole.PAD + " px of an edge ---");
        for (int width : List.of(1920, 1536)) {
            bench.size(width, width == 1920 ? 1080 : 864);
            bench.open("ground", null, null);
            settle(bench);
            clean(bench, checks, width + ", the wings as they open");
            if (width == 1920) {
                checks.that("a door's words pushed " + (int) BottomConsole.PAD + " px down onto the foot are found past the inset, and found clean again",
                        bench.read(() -> pushed(console(bench), "Borrow", BottomConsole.PAD)));
                checks.that("a caption pushed " + (int) BottomConsole.PAD + " px up into the crown's edge is found past the inset, and found clean again",
                        bench.read(() -> pushed(console(bench), "ADVICE", -BottomConsole.PAD)));
            }
            click(bench, () -> console(bench).knob);
            clean(bench, checks, width + ", folded");
            click(bench, () -> console(bench).knob);
            for (String card : List.of("debt", "rollover", "buyback", "settings-left", "settings-right", "lenses")) {
                bench.read(() -> { console(bench).open(card); return null; });
                settle(bench);
                clean(bench, checks, width + ", the " + card + " card");
                bench.read(() -> { console(bench).open(null); return null; });
            }
            for (ConsoleWing[] pair : List.of(new ConsoleWing[] {ConsoleWing.GAUGES, ConsoleWing.LENSES},
                    new ConsoleWing[] {ConsoleWing.DEBT, ConsoleWing.QUICK_BUILD}, new ConsoleWing[] {ConsoleWing.LENSES, ConsoleWing.GAUGES})) {
                bench.read(() -> { bench.ui().prefs.setConsoleWing(true, pair[0]); bench.ui().prefs.setConsoleWing(false, pair[1]); return null; });
                bench.redraw();
                settle(bench);
                clean(bench, checks, width + ", " + BottomConsole.title(pair[0]).toLowerCase(Locale.ROOT) + " left and "
                        + BottomConsole.title(pair[1]).toLowerCase(Locale.ROOT) + " right");
            }
            bench.read(() -> { bench.ui().prefs.setConsoleWing(true, ConsoleWing.QUICK_BUILD); bench.ui().prefs.setConsoleWing(false, ConsoleWing.DEBT); return null; });
            bench.redraw();
            settle(bench);
        }
        bench.size(1920, 1080);
        bench.open("ground", null, null);
        settle(bench);
        List<String> cut = bench.read(() -> bench.ui().game.getBuildingManager().getTemplates().stream().map(BuildingsTemplate::getName)
                .filter(n -> !BottomConsole.nameWhole(n, BottomConsole.TILE_WIDTH - 6)).toList());
        checks.that("every building's name fits a tile's two lines whole or shortened on purpose, none cut with an ellipsis" + (cut.isEmpty() ? "" : ": " + cut), cut.isEmpty());
    }

    private static void clean(FrameBench bench, Checks checks, String what) throws Exception {
        List<String> past = bench.read(() -> console(bench).pastInset());
        checks.that(what + ": no word or door within " + (int) BottomConsole.PAD + " px of an edge"
                + (past.isEmpty() ? "" : " (" + past.size() + ": " + String.join("; ", past.subList(0, Math.min(4, past.size()))) + ")"), past.isEmpty());
    }

    /** The check finds the label with these words once it is moved by dy, and nothing once it is back. */
    private static boolean pushed(BottomConsole c, String words, double dy) {
        Labeled label = nodes(c.wings).stream().filter(n -> n instanceof Labeled l && words.equals(l.getText()) && PagePictures.shown(n))
                .map(Labeled.class::cast).findFirst().orElse(null);
        if (label == null || !c.pastInset().isEmpty()) return false;
        label.setTranslateY(dy);
        boolean found = c.pastInset().stream().anyMatch(p -> p.startsWith("\"" + words));
        label.setTranslateY(0);
        return found && c.pastInset().isEmpty();
    }

    /** The quick-build tiles' squares, as the left wing shows them: each carries its building's look. */
    private static List<StackPane> squares(BottomConsole c) {
        return nodes(c.wings.getChildren().getFirst()).stream().filter(n -> n instanceof StackPane && PagePictures.shown(n)
                && n.getProperties().get(BottomConsole.LOOK) instanceof String).map(StackPane.class::cast).toList();
    }

    /** A control's look at rest, under the pointer and pressed, read off the node its dress paints; then at rest again. */
    private static boolean answers(Node hand, Node painted) throws ReflectiveOperationException {
        if (hand == null || painted == null) return false;
        String rest = painted.getStyle();
        KeptBench.hover(hand, true);
        String over = painted.getStyle();
        pressed(hand, true);
        String down = painted.getStyle();
        pressed(hand, false);
        KeptBench.hover(hand, false);
        return !rest.equals(over) && !down.equals(over) && !down.equals(rest) && rest.equals(painted.getStyle());
    }

    private static void pressed(Node n, boolean on) throws ReflectiveOperationException {
        Method m = Node.class.getDeclaredMethod("setPressed", boolean.class);
        m.setAccessible(true);
        m.invoke(n, on);
    }

    private static boolean laptopFigures(BottomConsole console) {
        Node wing = console.wings.getChildren().get(1);
        double[] bounds = FrameBench.box(wing);
        List<Node> cells = new ArrayList<>();
        for (String text : List.of("DEBT / GDP", "OWED", "RATED", "NEXT DUE", FinanceFigures.YOUR_RATE)) {
            Labeled label = nodes(wing).stream().filter(Labeled.class::isInstance).map(Labeled.class::cast)
                    .filter(n -> text.equals(n.getText()) && PagePictures.shown(n)).findFirst().orElse(null);
            if (label == null) return false;
            Node cell = label.getParent();
            double[] box = FrameBench.box(cell);
            if (!within(box, bounds) || cells.stream().anyMatch(old -> !clear(box, FrameBench.box(old)))) return false;
            for (Node content : nodes(cell)) if (content instanceof Labeled words && PagePictures.shown(content)) {
                if (!within(FrameBench.box(content), bounds) || words.getWidth() + .5 < words.prefWidth(-1)) return false;
            }
            cells.add(cell);
        }
        return true;
    }

    private static boolean within(double[] inner, double[] outer) {
        return inner != null && outer != null && inner[0] >= outer[0] - .5 && inner[1] >= outer[1] - .5
                && inner[0] + inner[2] <= outer[0] + outer[2] + .5 && inner[1] + inner[3] <= outer[1] + outer[3] + .5;
    }

    // The shorter rollover card fits in 720 px with an empty book. Use two maturities for travel at both font scales.
    private static void issueForScroll(Game city, FrameBench bench, Checks checks) throws Exception {
        if (!bench.read(() -> city.getDebtManager().getDebt().isEmpty())) return;
        for (int term : new int[] {6, 12}) {
            Borrowing.Booked issued = bench.read(() -> issueBill(city, term));
            checks.that("the debt card has a " + term + "-month bill before scrolling", issued.issued()
                    && bench.read(() -> city.getDebtManager().getDebt().stream().anyMatch(d -> d.getMaturityMonth() == city.getMonth() + term)));
        }
        bench.redraw();
    }

    private static Borrowing.Booked issueBill(Game city, int term) {
        Borrowing.Ask empty = new Borrowing.Ask("Note", null, ShortTermTBill.nearestTerm(term), 0, Auction.Cap.DEFAULT, false, false);
        Borrowing.Ask ask = empty.with(4 * Borrowing.minimum(city, empty));
        return Borrowing.issue(city, ask, Borrowing.quote(city, ask));
    }

    private static void figures(Game game, FrameBench bench, Checks checks) throws Exception {
        checks.out.println("--- 7. console figures are the public getters, and a kept month equals a new draw ---");
        checkFigures(game, bench, checks);
        List<Node> before = bench.read(() -> nodes(console(bench).wings.getChildren().get(1)));
        bench.month();
        checks.that("month " + game.getMonth() + ": the money wing updates on the nodes already on show",
                before.equals(bench.read(() -> nodes(console(bench).wings.getChildren().get(1)))));
        checkFigures(game, bench, checks);
        fresh(bench, checks, "the two wings at month " + game.getMonth());
        issueForScroll(game, bench, checks);
        click(bench, () -> console(bench).wings.getChildren().get(1));
        // As small as the window is let be, here and below (480 tall until TOUR2 gave the window a least; 1024 wide until WIN1 grew it to 1280 x 720).
        bench.size(LeastWindow.WIDE, LeastWindow.HIGH);
        settle(bench);
        double run = bench.read(() -> Frame.run(console(bench).scroll));
        checks.that("the debt card fixture has a real scroll run (" + run + " px)", run > 10);
        bench.read(() -> { console(bench).scroll.setVvalue(.43); return null; });
        settle(bench);
        double[] scroll = bench.read(() -> scrollReading(console(bench)));
        bench.month();
        double[] after = bench.read(() -> scrollReading(console(bench)));
        checks.out.printf(Locale.ROOT, "    debt card {px, run, fraction, viewport, body}: before %s; after %s%n",
                java.util.Arrays.toString(scroll), java.util.Arrays.toString(after));
        checks.that("month " + game.getMonth() + ": the debt card keeps its scroll in pixels",
                Math.abs(scroll[0] - after[0]) <= .5);
        fresh(bench, checks, "the open debt card at month " + game.getMonth());
        bench.size(1920, 1080);
        bench.read(() -> { console(bench).open(null); return null; });
        settle(bench);
        List<ConsoleFigure> originalFigures = bench.read(() -> bench.ui().prefs.getConsoleFigures(false));
        pressNamed(bench, () -> console(bench).wings.getChildren().get(1), BottomConsole.CHOOSE);
        press(bench, () -> console(bench).card, BottomConsole.reading(game, ConsoleFigure.RATING, null).label());
        checks.that("the actual figure picker removes RATING and a settings reload agrees", bench.read(() -> {
            List<ConsoleFigure> picked = bench.ui().prefs.getConsoleFigures(false);
            return !picked.contains(ConsoleFigure.RATING) && GamePrefs.load(game.getGameFiles()).getConsoleFigures(false).equals(picked);
        }));
        press(bench, () -> console(bench).card, BottomConsole.reading(game, ConsoleFigure.RATING, null).label());
        checks.that("the actual figure picker adds RATING and a settings reload agrees", bench.read(() -> {
            List<ConsoleFigure> picked = bench.ui().prefs.getConsoleFigures(false);
            return picked.contains(ConsoleFigure.RATING) && GamePrefs.load(game.getGameFiles()).getConsoleFigures(false).equals(picked);
        }));
        // Put the original order back too: adding a figure appends it to the player's list.
        bench.read(() -> {
            bench.ui().prefs.setConsoleFigures(false, originalFigures);
            bench.ui().prefs.save(game.getGameFiles());
            console(bench).draw();
            return null;
        });
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        pressNamed(bench, () -> console(bench).wings.getChildren().getFirst(), BottomConsole.CHOOSE);
        press(bench, () -> console(bench).card, BottomConsole.title(ConsoleWing.GAUGES));
        checks.that("the wing's chooser selects C's gauges", bench.read(() -> bench.ui().prefs.getConsoleWing(true) == ConsoleWing.GAUGES
                && nodes(console(bench).wings.getChildren().getFirst()).stream().anyMatch(BottomConsole.Gauge.class::isInstance)));
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        fresh(bench, checks, "C's gauges");
        picture(bench, "-gauges");
        pressNamed(bench, () -> console(bench).wings.getChildren().getFirst(), BottomConsole.CHOOSE);
        press(bench, () -> console(bench).card, BottomConsole.title(ConsoleWing.LENSES));
        checks.that("choosing B immediately puts quick build beside zoom, without waiting for a month",
                bench.read(() -> PagePictures.shown(bench.ui().frame.zoom.getChildren().get(4))));
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        press(bench, () -> console(bench).wings.getChildren().getFirst(), "Water");
        checks.that("B's lenses use the map's public lit set on the ground", bench.read(() -> bench.ui().prefs.getConsoleWing(true) == ConsoleWing.LENSES
                && bench.ui().frame.cards.lit() != null && "Water".equals(bench.ui().frame.cards.lit().title())) && "ground".equals(bench.mode()));
        picture(bench, "-lenses");
        click(bench, () -> nodes(bench.ui().frame.zoom).stream().filter(n -> n.getOnMouseClicked() != null
                && Kept.tipOf(n) != null && "Quick build".equals(Kept.tipOf(n).getText())).findFirst().orElse(null));
        checks.that("B's quick-build door opens its own titled palette beside zoom", bench.read(() -> console(bench).showingCard()
                && words(console(bench).card).containsAll(List.of("Quick build", "More ›"))));
        picture(bench, "-quick-popup");
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        pressNamed(bench, () -> console(bench).wings.getChildren().getFirst(), BottomConsole.CHOOSE);
        press(bench, () -> console(bench).card, BottomConsole.title(ConsoleWing.QUICK_BUILD));
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        bench.read(() -> { bench.ui().frame.cards.putOut(); return null; });
        settle(bench);
    }

    private static void checkFigures(Game game, FrameBench bench, Checks checks) throws Exception {
        bench.read(() -> {
            Debt due = bench.ui().financesScreen.soonest();
            for (ConsoleFigure key : ConsoleFigure.values()) {
                BottomConsole.Reading read = BottomConsole.reading(game, key, due);
                double expected = switch (key) {
                    case DEBT_TO_GDP -> game.getDebtToGdp();
                    case OWED -> game.getCityDebt();
                    case RATING -> Double.NaN;
                    case NEXT_DUE -> due == null ? 0 : due.getOustandingPrincipal();
                    case YOUR_RATE -> game.getInterestRate();
                    case INFLATION -> game.getPriceIndex().hasRate() ? game.getPriceIndex().inflation() : Double.NaN;
                    case UNEMPLOYMENT -> game.getPopulationManager().getUnemploymentRate();
                    case BUDGET -> game.getEconomyManager().getNationalAccounts().getBalance();
                    case POLICY_RATE -> game.getDebtManager().getPolicyRate();
                };
                checks.that("month " + game.getMonth() + ": " + key + " is its public getter (" + read.raw() + ")",
                        Double.compare(read.raw(), expected) == 0 && (key != ConsoleFigure.RATING || read.value().equals("" + game.getCreditRating())));
                if (key == ConsoleFigure.INFLATION) checks.that("the inflation gauge follows the player's target and its span dial",
                        read.low() == game.getDebtManager().getInflationTarget() - BottomConsole.INFLATION_SPAN
                                && read.high() == game.getDebtManager().getInflationTarget() + BottomConsole.INFLATION_SPAN);
                if (key == ConsoleFigure.UNEMPLOYMENT) checks.that("the unemployment gauge follows its maximum dial",
                        read.low() == 0 && read.high() == BottomConsole.UNEMPLOYMENT_MAX);
                if (key == ConsoleFigure.YOUR_RATE || key == ConsoleFigure.POLICY_RATE)
                    checks.that(key + " gauge follows the rate maximum dial", read.low() == 0 && read.high() == BottomConsole.RATE_MAX);
            }
            List<String> words = words(console(bench).wings);
            checks.that("the default right wing has debt/GDP and no Cash or Treasury", words.contains("DEBT / GDP")
                    && words.stream().noneMatch(word -> word.equalsIgnoreCase("Cash") || word.equalsIgnoreCase("Treasury")));
            return null;
        });
        double annual = game.getEconomyManager().getNationalAccounts().getAnnualisedGdp();
        checks.that("the strip's annual GDP is the NationalAccounts getter (" + annual + ")",
                bench.figures().stream().anyMatch(row -> row[0].startsWith("GDP | ") && row[0].contains(Money.money(annual))));
        List<ConsoleFigure> selected = bench.read(() -> bench.ui().prefs.getConsoleFigures(false));
        try {
            for (ConsoleFigure key : ConsoleFigure.values()) {
                bench.read(() -> { bench.ui().prefs.setConsoleFigures(false, List.of(key)); bench.ui().redraw(); return null; });
                settle(bench);
                checks.that("month " + game.getMonth() + ": " + key + " is drawn with the getter's figure and note", bench.read(() -> {
                    Debt due = bench.ui().financesScreen.soonest();
                    String value = switch (key) {
                        case DEBT_TO_GDP -> FinancesScreen.pc1(game.getDebtToGdp());
                        case OWED -> Money.money(game.getCityDebt());
                        case RATING -> "" + game.getCreditRating();
                        case NEXT_DUE -> due == null ? "nothing" : Money.money(due.getOustandingPrincipal());
                        case YOUR_RATE -> Money.pct2(game.getInterestRate());
                        case INFLATION -> game.getPriceIndex().hasRate() ? Money.pct2(game.getPriceIndex().inflation()) : "—";
                        case UNEMPLOYMENT -> Money.pct2(game.getPopulationManager().getUnemploymentRate());
                        case BUDGET -> Money.signed(game.getEconomyManager().getNationalAccounts().getBalance(), false);
                        case POLICY_RATE -> Money.pct2(game.getDebtManager().getPolicyRate());
                    };
                    List<String> shown = words(console(bench).wings.getChildren().get(1));
                    return shown.contains(value) && (key != ConsoleFigure.NEXT_DUE || shown.contains(due == null ? "No maturities" : CityCalendar.formatShort(due.getMaturityMonth())));
                }));
            }
        } finally {
            bench.read(() -> { bench.ui().prefs.setConsoleFigures(false, selected); bench.ui().redraw(); return null; });
            settle(bench);
        }
    }

    /** A new pool's draw is compared as the player sees it, including its controls' geometry and state. */
    private static void fresh(FrameBench bench, Checks checks, String what) throws Exception {
        settle(bench);
        List<String> kept = bench.read(() -> snapshot(console(bench).box));
        bench.read(() -> { console(bench).pool.forget(); console(bench).cardPool.forget(); console(bench).draw(); return null; });
        settle(bench);
        List<String> fresh = bench.read(() -> snapshot(console(bench).box));
        boolean equal = kept.equals(fresh);
        checks.that(what + ": kept text, style, visibility, disabling and bounds equal a fresh draw", equal);
        if (!equal) for (int i = 0; i < Math.max(kept.size(), fresh.size()); i++) {
            String a = i < kept.size() ? kept.get(i) : "missing", b = i < fresh.size() ? fresh.get(i) : "missing";
            if (!a.equals(b)) { checks.out.println("    kept " + a + "\n    new  " + b); break; }
        }
    }

    /** Whether a piece of the debt card headed {@code head} reads {@code lines} in this order after its head, as its cells
     *  read them (each a caption, its figure and its note), within the piece's own dozen and a half texts. */
    private static boolean pieceReads(List<String> shown, String head, List<String> lines) {
        for (int i = 0; i < shown.size(); i++)
            if (shown.get(i).equals(head) && Collections.indexOfSubList(shown.subList(i, Math.min(shown.size(), i + 18)), lines) >= 0) return true;
        return false;
    }

    private static List<String> words(Node root) {
        List<String> words = new ArrayList<>();
        FrameBench.walk(root, n -> { if (n instanceof Labeled l && PagePictures.shown(n) && l.getText() != null) words.add(l.getText()); });
        return words;
    }

    private static double[] scrollReading(BottomConsole console) {
        return new double[] {Frame.scrollPx(console.scroll), Frame.run(console.scroll), console.scroll.getVvalue(),
                console.scroll.getViewportBounds().getHeight(), console.body.getLayoutBounds().getHeight()};
    }

    /** A card arrives at its heading; the two sibling logs keep a reader across their real redraw. */
    private static void places(Game game, FrameBench bench, Checks checks) throws Exception {
        checks.out.println("--- console arrival and capped construction logs hold their words ---");
        bench.size(LeastWindow.WIDE, LeastWindow.HIGH);
        bench.read(() -> { console(bench).open("quick"); return null; });
        settle(bench);
        checks.that("Quick build fits before another card opens", bench.read(() -> Frame.run(console(bench).scroll) <= .5));
        bench.read(() -> { console(bench).scroll.setVvalue(0); console(bench).open("debt"); return null; });
        settle(bench);
        checks.that("the arriving debt card has real travel", bench.read(() -> Frame.run(console(bench).scroll) > 10));
        checks.that("a debt card opened after fitting Quick build starts at zero pixels",
                bench.read(() -> Math.abs(Frame.scrollPx(console(bench).scroll)) <= .5));
        checks.that("the arriving debt heading and close are inside its viewport", bench.read(() -> {
            BottomConsole c = console(bench);
            Node heading = nodes(c.body).stream().filter(n -> n instanceof Labeled l && "Debt issues".equals(l.getText())).findFirst().orElse(null);
            return inside(c.scroll, heading) && inside(c.scroll, named(c.card, BottomConsole.CLOSE));
        }));
        repeatedArrivals(bench, checks);
        debtFoot(game, bench, checks);
        quietDebtCountdown(game, bench, checks);
        bench.read(() -> { console(bench).open(null); return null; });
        bench.size(1920, 1080);
        bench.rail("population");
        boolean opened = bench.constructionOpen();
        if (!opened) bench.building();
        List<BuildLog.Entry> built = bench.read(() -> game.getBuildLog().all());
        List<DemolitionLog.Entry> lost = bench.read(() -> game.getDemolitionLog().all());
        try {
            bench.read(() -> { bench.ui().constructionScreen.showTab(ConstructionScreen.PULL_DOWN); return null; });
            settle(bench);
            PageDock dock = bench.read(() -> bench.ui().frame.dock);
            String dockKey = bench.read(dock::page);
            checks.that("the construction log redraw has a real attached Pull down dock", bench.read(() ->
                    ConstructionScreen.SCREEN.equals(bench.ui().currentScreen) && bench.ui().constructionScreen.docked()
                    && dock.showing() && dock.scroller.getScene() != null && PagePictures.shown(dock.scroller)
                    && (ConstructionScreen.PULL_DOCK.equals(dockKey) || ConstructionScreen.STAGED_DOCK.equals(dockKey))));
            bench.read(() -> {
                game.getBuildLog().clear(); game.getDemolitionLog().clear();
                for (int i = 0; i < 40; i++) logEntry(game, i);
                return null;
            });
            bench.redraw();
            settle(bench);
            ScrollPane[] logs = bench.read(() -> new ScrollPane[]{constructionLog(bench, "KAN1 Built"), constructionLog(bench, "KAN1 Lost")});
            checks.that("both construction logs are attached outside the page column", bench.read(() ->
                    logs[0] != null && logs[1] != null && logs[0].getScene() == bench.ui().constructionPanel.getScene()
                    && !nodes(bench.ui().rootMenu).contains(logs[0]) && !nodes(bench.ui().rootMenu).contains(logs[1])));
            if (logs[0] == null || logs[1] == null) return;
            bench.read(() -> { for (ScrollPane log : logs) log.setVvalue(.43); return null; });
            settle(bench);
            LogPlace[] before = bench.read(() -> new LogPlace[]{logPlace(logs[0], game.getBuildLog().size()), logPlace(logs[1], game.getDemolitionLog().size())});
            long dockDraws = bench.read(() -> dock.pool.totalDraws());
            bench.read(() -> { logEntry(game, 40); return null; });
            bench.redraw();
            settle(bench);
            checks.that("the capped prepend actually redraws the attached dock under the same page key", bench.read(() ->
                    dock.pool.totalDraws() > dockDraws && Objects.equals(dockKey, dock.page())
                    && dock.showing() && PagePictures.shown(dock.scroller)));
            for (int i = 0; i < logs.length; i++) {
                final int at = i;
                String name = i == 0 ? "built" : "demolished";
                checks.that("the capped " + name + " log keeps its row count, height and travel", bench.read(() -> {
                    ScrollPane now = constructionLog(bench, at == 0 ? "KAN1 Built" : "KAN1 Lost");
                    return now == before[at].pane && now.getContent() == before[at].content
                            && (at == 0 ? game.getBuildLog().size() : game.getDemolitionLog().size()) == before[at].count
                            && Math.abs(now.getContent().getLayoutBounds().getHeight() - before[at].height) <= .5
                            && Math.abs(Frame.run(now) - before[at].run) <= .5 && Frame.run(now) > 10;
                }));
                String witness = bench.read(() -> before[at].reading.witness(logs[at]));
                String fault = bench.read(() -> before[at].reading.lost(logs[at], .5));
                checks.that("the capped " + name + " log retains a unique reader after prepend and eviction (" + witness + ")",
                        witness != null && fault == null);
                if (fault != null) checks.out.println("    " + fault);
            }
            bench.read(() -> { for (ScrollPane log : logs) log.setVvalue(log.getVmax()); return null; });
            settle(bench);
            bench.read(() -> { logEntry(game, 41); return null; });
            bench.redraw();
            settle(bench);
            checks.that("both construction logs still follow their foot through the clock's real redraw path", bench.read(() -> {
                for (ScrollPane log : logs) if (Frame.run(log) <= 10 || Math.abs(Frame.scrollPx(log) - Frame.run(log)) > .5) return false;
                return true;
            }));
            firstOverflowLogs(game, bench, checks, logs);
            quietLogAge(game, bench, checks);
        } finally {
            bench.read(() -> { game.getBuildLog().restore(built); game.getDemolitionLog().restore(lost); return null; });
            bench.redraw();
            if (!opened) bench.building();
            settle(bench);
        }
    }

    /** An arrival remains an arrival when another draw or the panel's repacking precedes its first layout. */
    private static void repeatedArrivals(FrameBench bench, Checks checks) throws Exception {
        bench.read(() -> { console(bench).open("quick"); return null; });
        settle(bench);
        checks.that("the double-draw arrival starts with fitting Quick build", bench.read(() -> Frame.run(console(bench).scroll) <= .5));
        bench.read(() -> {
            BottomConsole c = console(bench);
            c.scroll.setVvalue(0);
            c.open("debt");
            c.draw(); // Deliberately in this FX turn, before either draw can be laid out.
            return null;
        });
        postLayout(bench);
        debtArrival(bench, checks, "two draws before the debt card's first layout");

        bench.size(1536, LeastWindow.HIGH);
        bench.rail("population");
        bench.read(() -> { console(bench).open("quick"); return null; });
        postLayout(bench);
        double panelRoom = bench.read(() -> console(bench).shell.getWidth());
        checks.that("the routed arrival starts with fitting Quick build beside the real narrow panel", bench.read(() ->
                bench.ui().frame.inPanel() && Math.abs(bench.ui().frame.sheet.getWidth() - Frame.PANEL_WIDTH) <= .5
                && PagePictures.shown(console(bench).card) && Frame.run(console(bench).scroll) <= .5));
        bench.read(() -> { console(bench).scroll.setVvalue(0); console(bench).open("debt"); return null; });
        postLayout(bench);
        checks.that("opening debt really routes the panel to the ground and changes the console's room", bench.read(() ->
                "ground".equals(bench.ui().frame.modeName()) && console(bench).shell.getWidth() > panelRoom + .5));
        debtArrival(bench, checks, "the panel-to-ground repacking arrival");
        bench.size(LeastWindow.WIDE, LeastWindow.HIGH);
        settle(bench);
        pendingArrivalInput(bench, checks, false);
        pendingArrivalInput(bench, checks, true);
        pendingFittingInput(bench, checks, "Home");
        pendingFittingInput(bench, checks, "plain label press");
        pendingFittingInput(bench, checks, "vertical wheel");
        pendingArrivalPosition(bench, checks);
        pendingArrivalModifiedEnd(bench, checks);
    }

    /** A fitting old card supplies no scrolling intent to the new card before its first layout. */
    private static void pendingFittingInput(FrameBench bench, Checks checks, String input) throws Exception {
        String at = input + " before the arriving debt card's layout";
        Field pulse = BottomConsole.class.getDeclaredField("arrivalPulse");
        Field arrivalScene = BottomConsole.class.getDeclaredField("arrivalScene");
        Field settled = BottomConsole.class.getDeclaredField("cardSurface");
        for (Field field : List.of(pulse, arrivalScene, settled)) field.setAccessible(true);
        bench.read(() -> { console(bench).open("quick"); return null; });
        postLayout(bench);
        bench.read(() -> {
            BottomConsole c = console(bench);
            checks.that(at + ": Quick really fits at zero before debt opens", Frame.run(c.scroll) <= 0
                    && c.scroll.getVvalue() == c.scroll.getVmin() && Math.abs(Frame.scrollPx(c.scroll)) <= .5);
            c.open("debt");
            javafx.scene.Scene scene = c.scroll.getScene();
            Object pending = pulse.get(c);
            checks.that(at + ": debt still has fitting geometry and its first Scene listener is pending", pending != null
                    && arrivalScene.get(c) == scene && settled.get(c) == null && Frame.run(c.scroll) <= 0
                    && c.scroll.getVvalue() == c.scroll.getVmin());
            Node target = "plain label press".equals(input) ? logWord(c.scroll, "Debt issues") : c.scroll;
            int[] routed = {0};
            javafx.event.EventHandler<Event> heard = e -> {
                if (e.getTarget() == target && ("Home".equals(input) && e instanceof KeyEvent key
                        && key.getEventType() == KeyEvent.KEY_PRESSED && key.getCode() == KeyCode.HOME
                        || "plain label press".equals(input) && e.getEventType() == MouseEvent.MOUSE_PRESSED
                        || "vertical wheel".equals(input) && e.getEventType() == ScrollEvent.SCROLL)) routed[0]++;
            };
            c.scroll.addEventFilter(Event.ANY, heard);
            try {
                if ("Home".equals(input)) {
                    c.scroll.requestFocus();
                    checks.that(at + ": Home targets the actual Scene focus", scene.getFocusOwner() == target);
                    Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.HOME, false, false, false, false));
                    Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.HOME, false, false, false, false));
                } else if ("plain label press".equals(input)) {
                    checks.that(at + ": the press targets an attached plain heading", target instanceof javafx.scene.control.Label
                            && target.getScene() == scene && target.getOnMousePressed() == null && target.getOnMouseClicked() == null);
                    Event.fireEvent(target, FrameBench.mouse(target, MouseEvent.MOUSE_PRESSED, true));
                    Event.fireEvent(target, FrameBench.mouse(target, MouseEvent.MOUSE_RELEASED, false));
                } else {
                    Event.fireEvent(target, new ScrollEvent(ScrollEvent.SCROLL, 0, 0, 0, 0, false, false, false, false,
                            false, false, 0, -40, 0, -40, ScrollEvent.HorizontalTextScrollUnits.NONE, 0,
                            ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
                }
                checks.that(at + ": the real input routes once with zero travel before the callback", routed[0] == 1
                        && Frame.run(c.scroll) <= 0 && Math.abs(Frame.scrollPx(c.scroll)) <= .5
                        && pulse.get(c) == pending && settled.get(c) == null);
                c.draw();
                checks.that(at + ": the explicit draw still awaits that first Scene callback",
                        pulse.get(c) == pending && settled.get(c) == null && Math.abs(Frame.scrollPx(c.scroll)) <= .5);
            } finally {
                c.scroll.removeEventFilter(Event.ANY, heard);
            }
            return null;
        });
        postLayout(bench);
        checks.that(at + ": the Scene callback actually settled debt", bench.read(() ->
                "debt".equals(settled.get(console(bench))) && pulse.get(console(bench)) == null));
        debtArrival(bench, checks, at);
    }

    /** Native Down establishes a middle position before this real pane fits and regrows in the same FX turn. */
    private static void pendingArrivalPosition(FrameBench bench, Checks checks) throws Exception {
        String at = "a pending arrival's middle position through fitting geometry";
        Field pulse = BottomConsole.class.getDeclaredField("arrivalPulse");
        Field settled = BottomConsole.class.getDeclaredField("cardSurface");
        pulse.setAccessible(true); settled.setAccessible(true);
        bench.read(() -> { console(bench).open("quick"); return null; });
        postLayout(bench);
        double expected = bench.read(() -> {
            BottomConsole c = console(bench);
            c.open("debt");
            javafx.scene.Scene scene = c.scroll.getScene();
            Object pending = pulse.get(c);
            scene.getRoot().applyCss(); scene.getRoot().layout();
            double width = c.scroll.getWidth(), height = c.scroll.getHeight();
            int[] routed = {0};
            javafx.event.EventHandler<KeyEvent> heard = e -> {
                if (e.getTarget() == c.scroll && e.getCode() == KeyCode.DOWN) routed[0]++;
            };
            c.scroll.addEventFilter(KeyEvent.KEY_PRESSED, heard);
            try {
                // Only this real pane's viewport changes; its words, Scene and pending callback remain the same.
                c.scroll.resize(width, Math.min(height, 80)); c.scroll.layout();
                checks.that(at + ": the laid-out debt pane has travel while its first callback is pending", pending != null
                        && pulse.get(c) == pending && settled.get(c) == null && Frame.run(c.scroll) > 10);
                c.scroll.requestFocus();
                checks.that(at + ": Down targets the actual Scene focus", scene.getFocusOwner() == c.scroll);
                Event.fireEvent(c.scroll, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.DOWN, false, false, false, false));
                Event.fireEvent(c.scroll, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.DOWN, false, false, false, false));
                double px = Frame.scrollPx(c.scroll);
                checks.that(at + ": native Down routes once and establishes a genuine middle position", routed[0] == 1
                        && px > .5 && px < Frame.run(c.scroll) - .5 && pulse.get(c) == pending && settled.get(c) == null);
                c.scroll.resize(width, c.body.getLayoutBounds().getHeight() + 24); c.scroll.layout();
                checks.that(at + ": the same pane now fits before any Scene callback", Frame.run(c.scroll) <= .5
                        && pulse.get(c) == pending && settled.get(c) == null);
                c.draw();
                c.scroll.resize(width, height); c.scroll.layout();
                checks.that(at + ": a draw while fitting and regrowth preserve those input pixels", Frame.run(c.scroll) > 10
                        && Math.abs(Frame.scrollPx(c.scroll) - px) <= .5 && pulse.get(c) == pending && settled.get(c) == null);
                return px;
            } finally {
                c.scroll.removeEventFilter(KeyEvent.KEY_PRESSED, heard);
                c.scroll.resize(width, height); c.scroll.layout();
            }
        });
        postLayout(bench);
        checks.that(at + ": the actual Scene callback preserves the middle position", bench.read(() -> {
            BottomConsole c = console(bench);
            return "debt".equals(settled.get(c)) && pulse.get(c) == null && Frame.run(c.scroll) > 10
                    && expected > .5 && expected < Frame.run(c.scroll) - .5 && Math.abs(Frame.scrollPx(c.scroll) - expected) <= .5;
        }));
    }

    /** Shift+End has no native ScrollPane mapping, so an unchanged pane cannot claim its pending arrival. */
    private static void pendingArrivalModifiedEnd(FrameBench bench, Checks checks) throws Exception {
        String at = "Shift+End before the arrival callback";
        bench.read(() -> { console(bench).open("quick"); return null; });
        postLayout(bench);
        double[] before = bench.read(() -> {
            BottomConsole c = console(bench);
            c.open("debt");
            javafx.scene.Scene scene = c.scroll.getScene();
            int[] pulses = {0}, routed = {0};
            Runnable pulse = () -> pulses[0]++;
            javafx.event.EventHandler<KeyEvent> heard = e -> {
                if (e.getTarget() == c.scroll && e.getCode() == KeyCode.END && e.isShiftDown()) routed[0]++;
            };
            scene.addPostLayoutPulseListener(pulse);
            c.scroll.addEventFilter(KeyEvent.KEY_PRESSED, heard);
            try {
                scene.getRoot().applyCss(); scene.getRoot().layout();
                // Establish an unclaimed offset without a navigation event; only the key below can claim the arrival.
                c.scroll.setVvalue(c.scroll.getVmin() + .35 * (c.scroll.getVmax() - c.scroll.getVmin()));
                double px = Frame.scrollPx(c.scroll), value = c.scroll.getVvalue(), run = Frame.run(c.scroll);
                c.scroll.requestFocus();
                checks.that(at + ": positive travel and an unclaimed middle offset precede the first Scene callback",
                        pulses[0] == 0 && run > 10 && px > .5 && px < run - .5 && scene.getFocusOwner() == c.scroll);
                Event.fireEvent(scene.getFocusOwner(), new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.END, true, false, false, false));
                Event.fireEvent(scene.getFocusOwner(), new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.END, true, false, false, false));
                double after = Frame.scrollPx(c.scroll);
                checks.out.printf(Locale.ROOT, "Shift+End native pixels %.6f -> %.6f, run %.6f%n", px, after, run);
                checks.that(at + ": the native mapping leaves both pixels and value unchanged", routed[0] == 1
                        && pulses[0] == 0 && c.scroll.getVvalue() == value && Math.abs(after - px) <= .5);
                return new double[]{px, run};
            } finally {
                c.scroll.removeEventFilter(KeyEvent.KEY_PRESSED, heard);
                scene.removePostLayoutPulseListener(pulse);
            }
        });
        postLayout(bench);
        double after = bench.read(() -> Frame.scrollPx(console(bench).scroll));
        checks.out.printf(Locale.ROOT, "Shift+End arrival pixels %.6f -> %.6f, old run %.6f%n", before[0], after, before[1]);
        checks.that(at + ": an unmoving modified key leaves the heading arrival intact", Math.abs(after) <= .5);
    }

    /** End goes through the real Scene while the arrival is still pending, with and without another draw. */
    private static void pendingArrivalInput(FrameBench bench, Checks checks, boolean redraw) throws Exception {
        String at = redraw ? "End before a pending arrival redraw" : "End before the arrival callback";
        Field pulse = BottomConsole.class.getDeclaredField("arrivalPulse");
        Field arrivalScene = BottomConsole.class.getDeclaredField("arrivalScene");
        Field settled = BottomConsole.class.getDeclaredField("cardSurface");
        for (Field field : List.of(pulse, arrivalScene, settled)) field.setAccessible(true);
        bench.read(() -> { console(bench).open("quick"); return null; });
        postLayout(bench);
        bench.read(() -> {
            BottomConsole c = console(bench);
            c.open("debt");
            javafx.scene.Scene scene = c.scroll.getScene();
            Object pending = pulse.get(c);
            checks.that(at + ": a Scene listener is pending before manual layout", pending != null
                    && arrivalScene.get(c) == scene && settled.get(c) == null);
            scene.getRoot().applyCss(); scene.getRoot().layout();
            checks.that(at + ": manual layout gives travel before that Scene listener runs", Frame.run(c.scroll) > 10
                    && c.scroll.getViewportBounds().getHeight() > 0 && pulse.get(c) == pending && settled.get(c) == null);
            c.scroll.requestFocus();
            Node target = scene.getFocusOwner();
            int[] routed = {0};
            javafx.event.EventHandler<KeyEvent> heard = e -> {
                if (e.getTarget() == c.scroll && e.getCode() == KeyCode.END) routed[0]++;
            };
            c.scroll.addEventFilter(KeyEvent.KEY_PRESSED, heard);
            try {
                checks.that(at + ": the actual Scene focus is the console scroller", target == c.scroll);
                Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.END, false, false, false, false));
                Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.END, false, false, false, false));
                checks.that(at + ": routed End reaches the foot before the Scene callback", routed[0] == 1
                        && c.scroll.getVvalue() == c.scroll.getVmax() && Math.abs(Frame.scrollPx(c.scroll) - Frame.run(c.scroll)) <= .5
                        && pulse.get(c) == pending && settled.get(c) == null);
                if (redraw) {
                    c.draw();
                    checks.that(at + ": the explicit draw keeps the foot while the listener is pending",
                            c.scroll.getVvalue() == c.scroll.getVmax() && Math.abs(Frame.scrollPx(c.scroll) - Frame.run(c.scroll)) <= .5
                                    && pulse.get(c) == pending && settled.get(c) == null);
                }
            } finally {
                c.scroll.removeEventFilter(KeyEvent.KEY_PRESSED, heard);
            }
            return null;
        });
        postLayout(bench);
        checks.that(at + ": the actual Scene callback settles debt without undoing End", bench.read(() -> {
            BottomConsole c = console(bench);
            return "debt".equals(settled.get(c)) && pulse.get(c) == null && arrivalScene.get(c) == null
                    && Frame.run(c.scroll) > 10 && Math.abs(Frame.scrollPx(c.scroll) - Frame.run(c.scroll)) <= .5;
        }));
    }

    private static void debtArrival(FrameBench bench, Checks checks, String at) throws Exception {
        checks.that(at + ": the debt card has real travel and starts at zero pixels", bench.read(() ->
                Frame.run(console(bench).scroll) > 10 && Math.abs(Frame.scrollPx(console(bench).scroll)) <= .5));
        checks.that(at + ": the heading and close are inside the viewport", bench.read(() -> {
            BottomConsole c = console(bench);
            Node heading = logWord(c.scroll, "Debt issues");
            return inside(c.scroll, heading) && inside(c.scroll, named(c.card, BottomConsole.CLOSE));
        }));
    }

    /** Equal issue-yield notes leave the changing countdown as the first unique mark on its visible line. */
    private static void quietDebtCountdown(Game game, FrameBench bench, Checks checks) throws Exception {
        List<Debt> debts = bench.read(() -> game.getDebtManager().getDebt());
        Rollover.Mode mode = bench.read(game::getRolloverMode);
        Field month = Game.class.getDeclaredField("month");
        month.setAccessible(true);
        int beforeMonth = bench.read(game::getMonth);
        try {
            Debt[] paper = bench.read(() -> {
                double face = game.minimumIssueSize();
                Debt four = new ShortTermTBill(face, 4, beforeMonth), five = new ShortTermTBill(face, 5, beforeMonth);
                Debt later = new ShortTermTBill(face, 48, beforeMonth);
                game.getDebtManager().setDebt(new ArrayList<>(List.of(four, five, later)));
                game.setRolloverMode(Rollover.Mode.MANUAL);
                console(bench).open("debt");
                return new Debt[]{four, five, later};
            });
            bench.redraw();
            postLayout(bench);
            ScrollPane pane = bench.read(() -> console(bench).scroll);
            Node[] reading = bench.read(() -> {
                String title = FinancesScreen.kindNoun(paper[0]) + " · " + CityCalendar.formatShort(paper[0].getMaturityMonth());
                String next = FinancesScreen.kindNoun(paper[1]) + " · " + CityCalendar.formatShort(paper[1].getMaturityMonth());
                return new Node[]{logWord(pane, "in 4 months"), logWord(pane, title), logWord(pane, "in 5 months"), logWord(pane, next)};
            });
            bench.read(() -> {
                // The target is two scene pixels in from the edge. Scroll travel is in the pane's units.
                double edge = wordTop(pane.lookup(".viewport")) + 2;
                double px = Frame.scrollPx(pane) + pane.sceneToLocal(0, wordTop(reading[0])).getY()
                        - pane.sceneToLocal(0, edge).getY();
                pane.setVvalue(pane.getVmin() + px / Frame.run(pane) * (pane.getVmax() - pane.getVmin()));
                return null;
            });
            settle(bench);
            double[] before = bench.read(() -> new double[]{wordTop(reading[0]), wordTop(reading[1]), Frame.run(pane)});
            checks.that("the countdown fixture has equal issue yields, real travel and its four-month note first in view", bench.read(() -> {
                double edge = wordTop(pane.lookup(".viewport"));
                String yield = "issue yield " + Money.pct2(paper[0].getEffectiveRate());
                return paper[0].getEffectiveRate() == paper[1].getEffectiveRate() && Frame.run(pane) > 10
                        && nodes(pane.getContent()).stream().filter(n -> n instanceof Labeled l && yield.equals(l.getText())).count() == paper.length
                        && Math.abs(wordTop(reading[0]) - edge - 2) <= .5
                        && pane.getContent().sceneToLocal(reading[0].localToScene(reading[0].getLayoutBounds())).getMinY()
                                >= Frame.scrollPx(pane) + pane.getContent().getLayoutBounds().getMinY()
                        && wordTop(reading[1]) < edge && inside(pane, reading[3]);
            }));
            bench.read(() -> { month.setInt(game, beforeMonth + 1); return null; });
            bench.redraw();
            postLayout(bench);
            checks.that("the quiet month transfers the unique four-month words to the next bill without changing travel", bench.read(() ->
                    "in 3 months".equals(((Labeled) reading[0]).getText()) && "in 4 months".equals(((Labeled) reading[2]).getText())
                    && Math.abs(Frame.run(pane) - before[2]) <= .5));
            checks.that("the same debt's countdown and title keep their pixels when those words transfer", bench.read(() ->
                    Math.abs(wordTop(reading[0]) - before[0]) <= .5 && Math.abs(wordTop(reading[1]) - before[1]) <= .5));
        } finally {
            bench.read(() -> {
                month.setInt(game, beforeMonth);
                game.getDebtManager().setDebt(debts);
                game.setRolloverMode(mode);
                return null;
            });
            bench.redraw();
            settle(bench);
        }
    }

    /** The same debt card gains a longer real rollover plan beneath a reader already at its foot. */
    private static void debtFoot(Game game, FrameBench bench, Checks checks) throws Exception {
        List<Debt> debts = bench.read(() -> game.getDebtManager().getDebt());
        Rollover.Mode mode = bench.read(game::getRolloverMode);
        try {
            bench.read(() -> {
                double face = 4 * Math.max(game.minimumIssueSize(), Math.max(game.getCash(), game.operatingSurplusOverLastYear()));
                List<Debt> fixture = new ArrayList<>(debts);
                fixture.add(new ShortTermTBill(face, 1, game.getMonth()));
                game.getDebtManager().setDebt(fixture);
                game.setRolloverMode(Rollover.Mode.MANUAL);
                return null;
            });
            bench.redraw();
            settle(bench);
            checks.that("the debt-foot fixture has a real positive next-month maturity", bench.read(() -> game.rolloverPlan().due() > 0));
            double before = bench.read(() -> {
                ScrollPane pane = console(bench).scroll;
                pane.setVvalue(pane.getVmax());
                return Frame.run(pane);
            });
            settle(bench);
            bench.read(() -> { game.setRolloverMode(Rollover.Mode.SAME_STRUCTURE); return null; });
            bench.redraw();
            settle(bench);
            checks.that("changing rollover mode really adds a longer plan to the same overflowing debt card", bench.read(() ->
                    !game.rolloverPlan().issues().isEmpty() && before > 10 && Frame.run(console(bench).scroll) > before + .5));
            checks.that("the same debt card follows its foot after that rollover plan grows", bench.read(() ->
                    Math.abs(Frame.scrollPx(console(bench).scroll) - Frame.run(console(bench).scroll)) <= .5));
        } finally {
            bench.read(() -> { game.getDebtManager().setDebt(debts); game.setRolloverMode(mode); return null; });
            bench.redraw();
            settle(bench);
        }
    }

    /** Cross from fitting to overflowing content, where an unchanged capped run cannot conceal a lost hold. */
    private static void firstOverflowLogs(Game game, FrameBench bench, Checks checks, ScrollPane[] capped) throws Exception {
        double[] room = bench.read(() -> new double[]{capped[0].getViewportBounds().getHeight(), capped[1].getViewportBounds().getHeight()});
        bench.read(() -> {
            game.getBuildLog().clear(); game.getDemolitionLog().clear();
            logEntry(game, 0); logEntry(game, 1);
            return null;
        });
        bench.redraw();
        settle(bench);
        ScrollPane[] logs = bench.read(() -> new ScrollPane[]{constructionLog(bench, "KAN1 Built"), constructionLog(bench, "KAN1 Lost")});
        double[] before = bench.read(() -> {
            // A fitting log's top and foot coincide; zero prevents a stale End fraction proving nothing.
            for (ScrollPane pane : logs) pane.setVvalue(pane.getVmin());
            return new double[]{Frame.run(logs[0]), Frame.run(logs[1])};
        });
        int additions = bench.read(() -> {
            int enough = 0;
            for (int i = 0; i < logs.length; i++) {
                ScrollPane pane = logs[i];
                String prefix = i == 0 ? "KAN1 Built " : "KAN1 Lost ";
                Node a = logWord(pane, prefix + "00"), b = logWord(pane, prefix + "01");
                double step = Math.abs(wordTop(a) - wordTop(b));
                if (!(step > 0)) throw new IllegalStateException("the fitting log has two distinct rows");
                enough = Math.max(enough, 2 + (int) Math.ceil((room[i] + 10 - pane.getContent().getLayoutBounds().getHeight()) / step));
            }
            return enough;
        });
        settle(bench);
        bench.read(() -> { for (int i = 2; i < 2 + additions; i++) logEntry(game, i); return null; });
        bench.redraw();
        settle(bench);
        for (int i = 0; i < logs.length; i++) {
            final int at = i;
            String name = i == 0 ? "built" : "demolished";
            checks.that("the " + name + " log first crosses from fitting to real overflow", bench.read(() ->
                    before[at] <= .5 && Frame.run(logs[at]) > 10));
            checks.that("the newly overflowing " + name + " log follows its foot through the real redraw", bench.read(() ->
                    Math.abs(Frame.scrollPx(logs[at]) - Frame.run(logs[at])) <= .5));
        }
    }

    /** A unique relative age can become another entry's words without any row being inserted or removed. */
    private static void quietLogAge(Game game, FrameBench bench, Checks checks) throws Exception {
        // Isolate aging from the dock's independent hold-cancellation defect: this route must arm the log hold.
        bench.read(() -> { bench.ui().peopleScreen.showPopulationInfoMenu(); return null; });
        settle(bench);
        checks.that("quiet log aging redraws the real undocked People page", bench.read(() ->
                "showPopulationInfoMenu".equals(bench.ui().currentScreen) && !bench.ui().frame.dock.showing()));
        Field month = Game.class.getDeclaredField("month");
        month.setAccessible(true);
        int beforeMonth = bench.read(game::getMonth);
        try {
            bench.read(() -> {
                game.getBuildLog().clear(); game.getDemolitionLog().clear();
                for (int age = 14; age >= 1; age--)
                    game.getDemolitionLog().record(String.format(Locale.ROOT, "KAN1 Quiet %02d", age), 1, "City", beforeMonth - age, 0);
                return null;
            });
            bench.redraw();
            settle(bench);
            ScrollPane pane = bench.read(() -> constructionLog(bench, "KAN1 Quiet"));
            Node[] words = bench.read(() -> {
                Node age = nodes(pane.getContent()).stream().filter(n -> n instanceof Labeled l && l.getText() != null
                        && "City, 4 months ago".equals(l.getText().strip())).findFirst().orElseThrow();
                return new Node[]{age, logWord(pane, "KAN1 Quiet 04"), logWord(pane, "KAN1 Quiet 05")};
            });
            bench.read(() -> {
                double edge = wordTop(pane.lookup(".viewport"));
                double px = Frame.scrollPx(pane) + wordTop(words[0]) - edge - 2;
                pane.setVvalue(pane.getVmin() + px / Frame.run(pane) * (pane.getVmax() - pane.getVmin()));
                return null;
            });
            settle(bench);
            double[] before = bench.read(() -> new double[]{wordTop(words[0]), wordTop(words[1]), Frame.run(pane), pane.getContent().getLayoutBounds().getHeight()});
            checks.that("the unique four-month age is the first visible word with a stable later title available", bench.read(() -> {
                double edge = wordTop(pane.lookup(".viewport"));
                Node first = nodes(pane.getContent()).stream().filter(n -> n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()
                        && wordTop(n) >= edge && wordTop(n) <= edge + pane.getViewportBounds().getHeight())
                        .min(java.util.Comparator.comparingDouble(ConsoleBench::wordTop)).orElse(null);
                double logicalTop = pane.getContent().sceneToLocal(words[0].localToScene(words[0].getLayoutBounds())).getMinY();
                return Frame.run(pane) > 10 && first == words[0] && Math.abs(wordTop(words[0]) - edge - 2) <= .5
                        && logicalTop >= Frame.scrollPx(pane) + pane.getContent().getLayoutBounds().getMinY() && inside(pane, words[2]);
            }));
            bench.read(() -> { month.setInt(game, beforeMonth + 1); return null; });
            bench.redraw();
            settle(bench);
            checks.that("the quiet month changes ages without changing log rows, height or travel", bench.read(() ->
                    game.getDemolitionLog().size() == 14 && "City, 5 months ago".equals(((Labeled) words[0]).getText().strip())
                    && Math.abs(Frame.run(pane) - before[2]) <= .5
                    && Math.abs(pane.getContent().getLayoutBounds().getHeight() - before[3]) <= .5));
            checks.that("the same demolition entry stays at its pixel when its unique relative age changes", bench.read(() ->
                    logWord(pane, "KAN1 Quiet 04") == words[1] && Math.abs(wordTop(words[1]) - before[1]) <= .5
                    && Math.abs(wordTop(words[0]) - before[0]) <= .5));
        } finally {
            bench.read(() -> { month.setInt(game, beforeMonth); return null; });
        }
    }

    private static Node logWord(ScrollPane pane, String text) {
        return nodes(pane.getContent()).stream().filter(n -> n instanceof Labeled l && l.getText() != null && l.getText().contains(text)).findFirst().orElseThrow();
    }

    private static double wordTop(Node word) { return word.localToScene(word.getLayoutBounds()).getMinY(); }

    private record LogPlace(ScrollPane pane, Node content, KeptScrollReading reading, int count, double height, double run) { }

    private static LogPlace logPlace(ScrollPane pane, int count) {
        return new LogPlace(pane, pane.getContent(), KeptScrollReading.take(pane), count,
                pane.getContent().getLayoutBounds().getHeight(), Frame.run(pane));
    }

    private static void logEntry(Game game, int n) {
        game.getBuildLog().record(String.format(Locale.ROOT, "KAN1 Built %02d", n), 1, game.getMonth());
        game.getDemolitionLog().record(String.format(Locale.ROOT, "KAN1 Lost %02d", n), 1, "City", game.getMonth(), 0);
    }

    private static ScrollPane constructionLog(FrameBench bench, String prefix) {
        return nodes(bench.ui().constructionPanel).stream().filter(n -> n instanceof ScrollPane).map(n -> (ScrollPane) n)
                .filter(sp -> nodes(sp.getContent()).stream().anyMatch(n -> n instanceof Labeled l && l.getText().contains(prefix))).findFirst().orElse(null);
    }

    private static boolean inside(ScrollPane pane, Node word) {
        Node viewport = pane.lookup(".viewport");
        return word != null && viewport != null && PagePictures.shown(word)
                && viewport.localToScene(viewport.getBoundsInLocal()).contains(word.localToScene(word.getBoundsInLocal()));
    }

    private static List<String> snapshot(Node root) {
        List<String> result = new ArrayList<>();
        FrameBench.walk(root, n -> {
            Bounds b = n.getBoundsInParent();
            result.add(n.getClass().getName() + "|" + (n instanceof Labeled l ? l.getText() : n instanceof TextField t ? t.getText() : "")
                    + "|" + n.getStyle() + "|" + n.isVisible() + "|" + n.isDisabled()
                    + String.format(Locale.ROOT, "|%.2f,%.2f,%.2f,%.2f", b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()));
        });
        return result;
    }

    private static void actions(Game game, FrameBench bench, Checks checks) throws Exception {
        checks.out.println("--- 8. the console's controls are second doors to the existing forms and actions ---");
        press(bench, () -> console(bench).wings, "Borrow");
        Borrowing.Ask ask = bench.read(() -> bench.ui().financesScreen.borrowScreen.ask());
        checks.that("Borrow opens UX15's same ticket straight over the map", "ground".equals(bench.mode())
                && bench.read(() -> bench.ui().frame.ticket.showing() && bench.ui().financesScreen.borrowScreen.shown.ask().equals(ask)));
        press(bench, () -> bench.ui().frame.ticket.box, "the whole page ›");
        checks.that("the ticket's whole-page door carries the same ask into Finances", bench.read(() -> "Borrow".equals(bench.ui().financesScreen.financeArea)
                && bench.ui().financesScreen.borrowScreen.ask().equals(ask)) && !bench.read(() -> bench.ui().frame.ticket.showing()));
        bench.open("ground", null, null);
        press(bench, () -> console(bench).wings, "More ›");
        checks.that("More opens Build's Overview in the panel", BuildScreen.SCREEN.equals(bench.screen()) && "panel".equals(bench.mode())
                && bench.read(() -> "Overview".equals(bench.ui().buildScreen.buildCategory)));
        bench.read(() -> { bench.ui().frame.widen(true); return null; });
        settle(bench);
        checks.that("the shortcut fixture has a wide page and a hidden console", "wide".equals(bench.mode())
                && !bench.read(() -> PagePictures.shown(console(bench).box)));
        click(bench, () -> nodes(bench.ui().frame.zoom).stream().filter(n -> n.getOnMouseClicked() != null
                && Kept.tipOf(n) != null && Kept.tipOf(n).getText().startsWith("Map layers")).findFirst().orElse(null));
        checks.that("the layers door on a wide page opens the Show on the map popover",
                bench.read(() -> bench.ui().frame.layersOpen() && words(bench.ui().frame.layersBox).containsAll(List.of("SHOW ON THE MAP", "Resources", "Power, water and more"))));
        press(bench, () -> bench.ui().frame.layersBox, "Power, water and more");
        checks.that("Power, water and more brings the map and Map lenses forward", "ground".equals(bench.mode())
                && !bench.read(() -> bench.ui().frame.layersOpen())
                && bench.read(() -> console(bench).showingCard() && words(console(bench).card).contains("Map lenses")));
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        bench.open("ground", null, null);
        Rollover.Mode originalMode = game.getRolloverMode();
        press(bench, () -> console(bench).wings, "Rollover");
        for (int i = 0; i < Rollover.Mode.values().length; i++) {
            press(bench, () -> console(bench).card, FinancesScreen.ROLLOVER_CHIPS[i]);
            checks.that("the over-map rollover choice books " + Rollover.Mode.values()[i] + " through the existing control",
                    game.getRolloverMode() == Rollover.Mode.values()[i] && "ground".equals(bench.mode()) && bench.read(() -> console(bench).showingCard()));
        }
        press(bench, () -> console(bench).card, FinancesScreen.ROLLOVER_CHIPS[originalMode.ordinal()]);
        Auction.Cap originalCap = game.getRolloverCap();
        try {
            press(bench, () -> console(bench).card, "Fill it");
            checks.that("the over-map rollover's Fill it chip sets the existing cap", game.getRolloverCap().mode() == Auction.Mode.FILL && "ground".equals(bench.mode()));
            press(bench, () -> console(bench).card, console(bench).rollover.names()[0]);
            checks.that("the over-map rollover's default chip sets fair plus the model's tail",
                    game.getRolloverCap().mode() == Auction.Cap.DEFAULT.mode() && Double.compare(game.getRolloverCap().value(), Auction.Cap.DEFAULT.value()) == 0
                            && "ground".equals(bench.mode()));
            enter(bench, () -> entry(console(bench).card, "type a yield, 4.5"), "4.5");
            checks.that("Enter on the over-map rollover's yield box sets 4.5% and keeps the map",
                    game.getRolloverCap().mode() == Auction.Mode.YIELD && Double.compare(game.getRolloverCap().value(), .045) == 0
                            && "ground".equals(bench.mode()) && bench.read(() -> console(bench).showingCard()));
            // Clear the field through its own chip before restoring the fixture's cap, so a later blur cannot reapply it.
            press(bench, () -> console(bench).card, console(bench).rollover.names()[0]);
        } finally {
            bench.read(() -> { game.setRolloverCap(originalCap); bench.ui().redraw(); return null; });
            settle(bench);
        }
        picture(bench, "-rollover");
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
        checks.that("closing the rollover returns to the same map", "ground".equals(bench.mode()) && !bench.read(() -> console(bench).showingCard()));
        click(bench, () -> nodes(bench.ui().frame.zoom).stream().filter(n -> n.getOnMouseClicked() != null
                && Kept.tipOf(n) != null && Kept.tipOf(n).getText().startsWith("Map layers")).findFirst().orElse(null));
        press(bench, () -> bench.ui().frame.layersBox, "Power, water and more");
        checks.that("the layers button leads to the short lens list one click further", bench.read(() -> words(console(bench).card).containsAll(List.of("Power and wires", "Water", "Freight", "Land and zoning", "Districts"))));
        picture(bench, "-lens-list");
        pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
    }

    /** The two real controls order one on identical played towns; no funded quote or building law is copied here. */
    private static void quickBuild(Checks checks) throws Exception {
        Game quickCity = FollowBench.fx(() -> moneyFixture("console-build-one"));
        Game cardCity = FollowBench.fx(() -> moneyFixture("console-card-build-one"));
        for (Game city : List.of(quickCity, cardCity)) {
            GamePrefs prefs = GamePrefs.load(city.getGameFiles());
            prefs.setFullScreen(false);
            prefs.setConstructionOpen(false);
            prefs.setConsoleWing(true, ConsoleWing.QUICK_BUILD);
            prefs.save(city.getGameFiles());
        }
        FrameBench quick = new FrameBench(quickCity), card = new FrameBench(cardCity);
        try {
            Node tile = quick.read(() -> nodes(console(quick).wings.getChildren().getFirst()).stream()
                    .filter(n -> n.getAccessibleText() != null && n.getOnMouseClicked() != null)
                    .filter(n -> {
                        BuildingsTemplate t = quickCity.getBuildingManager().getTemplateByName(n.getAccessibleText());
                        if (t == null) return false;
                        java.util.Map<BuildingsTemplate, Long> run = java.util.Map.of(t, 1L);
                        BuildCard.Verdict v = BuildCard.verdict(quickCity, t, 1);
                        return v.kind() == BuildCard.VerdictKind.MONTHS && v.quote().total > 0 && v.quote().months > 0
                                && quickCity.buildRunAhead(run) == 1 && quickCity.buildFundingGap(run) == 0;
                    }).findFirst().orElse(null));
            checks.that("the quick-build fixture has an affordable, placeable real tile", tile != null);
            if (tile == null) return;
            String kind = tile.getAccessibleText();
            BuildingsTemplate qt = quickCity.getBuildingManager().getTemplateByName(kind);
            BuildingsTemplate ct = cardCity.getBuildingManager().getTemplateByName(kind);
            BuildOrder beforeQuick = quick.read(() -> buildOrder(quickCity, qt));
            BuildOrder beforeCard = card.read(() -> buildOrder(cardCity, ct));
            checks.that("Build 1 starts from identical legitimate cash and construction queues",
                    cent(beforeQuick.cash(), beforeCard.cash()) && beforeQuick.yours() == beforeCard.yours()
                            && java.util.Arrays.equals(beforeQuick.queue(), beforeCard.queue())
                            && BuildCard.verdict(cardCity, ct, 1).kind() == BuildCard.VerdictKind.MONTHS
                            && cardCity.buildRunAhead(java.util.Map.of(ct, 1L)) == 1
                            && cardCity.buildFundingGap(java.util.Map.of(ct, 1L)) == 0);
            click(quick, () -> tile);
            checks.that("the quick tile orders exactly one immediately",
                    quick.read(() -> BuildCard.onSite(quickCity, qt).citys() == beforeQuick.yours() + 1));
            checks.that("the quick tile keeps the map",
                    quick.read(() -> Frame.GROUND.equals(quick.ui().currentScreen)));
            card.read(() -> {
                card.ui().buildScreen.openOnBuilding(BuildAdvice.categoryOf(ct).name(), kind);
                return null;
            });
            settle(card);
            String buildOne = card.read(() -> card.ui().buildScreen.orderPress(BuildCard.verdict(cardCity, ct, 1), 1, ct).main());
            checks.that("the comparison is the selected building's actual card and Build 1 button", card.read(() ->
                    kind.equals(card.ui().buildScreen.pickedOnPage()) && control(card.ui().rootMenu, buildOne) instanceof Pieces.ActionButton));
            press(card, () -> card.ui().rootMenu, buildOne);
            BuildOrder afterQuick = quick.read(() -> buildOrder(quickCity, qt));
            BuildOrder afterCard = card.read(() -> buildOrder(cardCity, ct));
            checks.out.println("    Build 1 " + kind + ": console paid " + (beforeQuick.cash() - afterQuick.cash())
                    + ", card paid " + (beforeCard.cash() - afterCard.cash()) + ", on site "
                    + beforeQuick.yours() + " → " + afterQuick.yours() + " / " + beforeCard.yours() + " → " + afterCard.yours());
            checks.that("the console and actual card Build 1 spend the same cash to the cent",
                    beforeQuick.cash() > afterQuick.cash() && beforeCard.cash() > afterCard.cash()
                            && cent(beforeQuick.cash() - afterQuick.cash(), beforeCard.cash() - afterCard.cash()));
            checks.that("the console and actual card Build 1 add one identical construction order",
                    afterQuick.yours() == beforeQuick.yours() + 1 && afterCard.yours() == beforeCard.yours() + 1
                            && java.util.Arrays.stream(afterQuick.queue()).sum() == java.util.Arrays.stream(beforeQuick.queue()).sum() + 1
                            && java.util.Arrays.stream(afterCard.queue()).sum() == java.util.Arrays.stream(beforeCard.queue()).sum() + 1
                            && java.util.Arrays.equals(afterQuick.queue(), afterCard.queue()));
        } finally { quick.shut(); card.shut(); }
    }

    private record BuildOrder(double cash, long yours, long[] queue) { }

    private static BuildOrder buildOrder(Game city, BuildingsTemplate t) {
        return new BuildOrder(city.getCash(), BuildCard.onSite(city, t).citys(), city.getBuildingManager().getUnderConstructionById().clone());
    }

    /** Reuse BorrowCheck's bidders and town rather than copying how a bank is given room. */
    private static Game moneyFixture(String label) throws Exception {
        Method fixture = BorrowCheck.class.getDeclaredMethod("town", String.class);
        fixture.setAccessible(true);
        Field[] fields = {BorrowCheck.class.getDeclaredField("out"), BorrowCheck.class.getDeclaredField("quiet"),
                DebtMoneysCheck.class.getDeclaredField("quiet")};
        Object[] before = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            fields[i].setAccessible(true);
            before[i] = fields[i].get(null);
        }
        PrintStream shown = System.out;
        // The same setup as BorrowScreenCheck.run(): town() borrows these harnesses' quiet wrappers.
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            try {
                fields[0].set(null, shown);
                fields[1].set(null, quiet);
                fields[2].set(null, quiet);
                return (Game) fixture.invoke(null, label);
            } finally {
                try { for (int i = 0; i < fields.length; i++) fields[i].set(null, before[i]); }
                finally { System.setOut(shown); }
            }
        }
    }

    private record Books(double cash, double debt, double face, double receipt, double buyFace, double buyPaid, double audit) { }

    private static void money(Checks checks) throws Exception {
        Books console = book(true, checks), page = book(false, checks);
        checks.that("the console and Finances issue and buy back the same face and cash to the cent",
                cent(console.cash(), page.cash()) && cent(console.debt(), page.debt()) && cent(console.face(), page.face())
                        && cent(console.receipt(), page.receipt()) && cent(console.buyFace(), page.buyFace()) && cent(console.buyPaid(), page.buyPaid()));
        checks.that("both surfaces leave the money audit exact to the cent", Math.abs(console.audit()) <= MoneyAudit.CENT && Math.abs(page.audit()) <= MoneyAudit.CENT);
    }

    private static boolean cent(double a, double b) { return Math.abs(a - b) <= MoneyAudit.CENT; }

    private static Books book(boolean console, Checks checks) throws Exception {
        Game city = FollowBench.fx(() -> moneyFixture(console ? "console-issue" : "console-page-issue"));
        GamePrefs prefs = GamePrefs.load(city.getGameFiles());
        prefs.setFullScreen(false); prefs.save(city.getGameFiles());
        BorrowBench borrow = new BorrowBench(city);
        FrameBench bench = borrow.frame;
        String where = console ? "console" : "Finances";
        try {
            BorrowBench.On on = console ? BorrowBench.On.TICKET : BorrowBench.On.PANEL;
            if (console) press(bench, () -> console(bench).wings, "Borrow"); else borrow.open(on);
            Borrowing.Ask empty = new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false);
            borrow.set(empty.with(4 * Borrowing.minimum(city, empty)));
            DebtQuote quote = borrow.shown();
            checks.that(where + ": the fixture has a selling quote", Borrowing.raises(quote));
            double cash = city.getCash(), debt = city.getCityDebt();
            checks.that(where + ": the real Borrow button books", borrow.borrow(on));
            checks.that(where + ": the issue books its quoted cash and face exactly to the cent",
                    quote != null && cent(city.getCash() - cash, quote.cashReceived()) && cent(city.getCityDebt() - debt, quote.faceValue()));
            bench.open("ground", null, null);
            Debt paper = bench.read(() -> bench.ui().financesScreen.soonest());
            checks.that(where + ": the issue is on the debt book", paper != null);
            double firstQuarter = city.buybackOfferable(paper) / 4;
            Buyback.Result unpaid = city.quoteBuyback(paper, firstQuarter, Double.NaN);
            checks.out.println("    " + where + " before settlement: principal " + paper.getOustandingPrincipal()
                    + ", unsettled face " + paper.unsettledFace() + ", buyers owe " + paper.getSettleDue()
                    + ", asked " + unpaid.asked() + ", offered " + unpaid.offeredFace() + ", taken " + unpaid.takenFace() + ", paid " + unpaid.paid());
            checks.that(where + ": the newly issued piece is unsettled, so a quarter cannot yet be bought back",
                    paper.unsettledFace() > 0 && unpaid.takenFace() == 0);
            // Cause the partial-buyback fixture: the buyers actually pay at the next month, as BuybackCheck proves.
            bench.month();
            checks.that(where + ": an actual month settles the sale before the partial buyback",
                    paper.unsettledFace() == 0 && paper.getSettleDue() == 0 && city.getDebtManager().getDebt().contains(paper));
            MoneyAudit.Result settledAudit = city.getLastMoneyAudit();
            checks.that(where + ": settlement leaves the money audit exact to the cent (" + (settledAudit == null ? "none" : settledAudit.residual) + ")",
                    settledAudit != null && Math.abs(settledAudit.residual) <= MoneyAudit.CENT);
            if (console) nonzeroRatio(city, bench, checks, "after the issue settles");
            if (console) press(bench, () -> console(bench).wings, "Buy back");
            else bench.read(() -> { bench.ui().financesScreen.openClose(paper); return null; });
            settle(bench);
            // The panel docks the book's ticket beside it (UX22: PageDock), the sheet holds it where there is no dock: read it where it stands.
            Supplier<Node> root = () -> console ? console(bench).card : bench.ui().frame.dock.showing() ? bench.ui().frame.dock.box : bench.ui().frame.sheet;
            if (console) {
                enter(bench, () -> bench.ui().financesScreen.closeMaxField, "99");
                checks.that("Enter on the buyback's price limit retains 99 and stays over the map", "ground".equals(bench.mode())
                        && bench.read(() -> "99".equals(bench.ui().financesScreen.closeMaxText) && console(bench).showingCard()));
                press(bench, root, "no limit");
                checks.that("the buyback's no-limit chip clears that price before the half is quoted", "ground".equals(bench.mode())
                        && bench.read(() -> bench.ui().financesScreen.closeMaxText.isBlank()));
            }
            press(bench, root, "a half");
            Buyback.Result buyback = city.quoteBuyback(paper, city.buybackOfferable(paper) / 2, Double.NaN);
            checks.out.println("    " + where + " settled quote: asked " + buyback.asked() + ", offered " + buyback.offeredFace()
                    + ", taken " + buyback.takenFace() + ", paid " + buyback.paid() + ", treasury " + city.getCash()
                    + ", refusal " + bench.read(() -> bench.ui().financesScreen.closeWhyNot(buyback, paper, city.buybackOfferable(paper), city.buybackOfferable(paper) / 2, Double.NaN)));
            checks.that(where + ": the buyback fixture takes a positive partial face and can afford it",
                    buyback.takenFace() > 0 && buyback.takenFace() < paper.getOustandingPrincipal() && buyback.paid() <= city.getCash());
            double before = city.getCash(), faceBefore = paper.getOustandingPrincipal();
            int monthBefore = city.getMonth();
            String treasuryBefore = Money.money(before);
            if (console) {
                checks.that("the real console buyback starts with the clock paused", !bench.clockRunning());
                checks.that("before the real console buyback the visible strip Treasury is its public cash getter",
                        treasuryBefore.equals(bench.treasury()));
            }
            bench.read(() -> {
                Button[] button = {null};
                FrameBench.walk(root.get(), n -> { if (n instanceof Button b && b.getText() != null && b.getText().startsWith("Buy back ") && PagePictures.shown(n)) button[0] = b; });
                if (button[0] == null || button[0].isDisabled()) throw new IllegalStateException("the buyback button is not enabled");
                button[0].fire();
                return null;
            });
            if (console) {
                String treasuryAfter = Money.money(city.getCash());
                checks.that("the real buyback changes the Treasury's rendered cash (" + treasuryBefore + " to " + treasuryAfter + ")",
                        !treasuryBefore.equals(treasuryAfter));
                checks.that("the paused real console buyback immediately refreshes the visible strip Treasury from its public cash getter",
                        treasuryAfter.equals(bench.treasury()) && !bench.clockRunning() && city.getMonth() == monthBefore);
            }
            settle(bench);
            checks.that(where + ": the real buyback button books its quote exactly to the cent",
                    cent(before - city.getCash(), buyback.paid()) && cent(faceBefore - paper.getOustandingPrincipal(), buyback.takenFace()));
            if (console) {
                checks.that("buyback stays over the map", "ground".equals(bench.mode()) && bench.read(() -> console(bench).showingCard()));
                nonzeroRatio(city, bench, checks, "after the partial buyback");
                checks.that("the populated debt card shows this piece's coupon, issue yield, face and due date from the book", bench.read(() -> {
                    BookDesk.Line line = BookDesk.line(city.getDebtManager(), paper);
                    List<String> shown = words(console(bench).card);
                    return pieceReads(shown, FinancesScreen.kindNoun(line.debt()) + " · " + CityCalendar.formatShort(line.debt().getMaturityMonth()),
                            List.of("COUPON", FinanceSheets.coupon(line), "issue yield " + Money.pct2(line.bookedRate())
                                    + (line.debt() instanceof InflationLinkedBond ? " real" : ""), "LEFT", Money.money(line.face()),
                                    CityCalendar.until(city.getMonth(), line.debt().getMaturityMonth())));
                }));
                checks.that("the populated debt card shows the book's monthly coupon and gain if closed now", bench.read(() -> {
                    BookDesk.Line line = BookDesk.line(city.getDebtManager(), paper);
                    return pieceReads(words(console(bench).card), FinancesScreen.kindNoun(line.debt()) + " · " + CityCalendar.formatShort(line.debt().getMaturityMonth()),
                            List.of("A MONTH", Money.money(line.coupon()), "its coupon", "IF CLOSED NOW", Money.signed(line.ifClosedNow(), false), "booked against the cash"));
                }));
                fresh(bench, checks, "the populated debt card after a real partial buyback");
                picture(bench, "-debt-card");
                press(bench, () -> console(bench).card, "Buy back");
                checks.that("Buy back on the debt-card piece selects that exact paper over the map", "ground".equals(bench.mode())
                        && bench.read(() -> bench.ui().financesScreen.closing == paper && console(bench).showingCard()
                                && bench.ui().financesScreen.closeFace.text().isBlank() && bench.ui().financesScreen.closeMaxText.isBlank()));
                pressNamed(bench, () -> console(bench).card, BottomConsole.CLOSE);
                checks.that("closing the buyback leaves the map on show", "ground".equals(bench.mode()) && !bench.read(() -> console(bench).showingCard()));
            }
            bench.month();
            MoneyAudit.Result audit = city.getLastMoneyAudit();
            checks.that(where + ": the next month's audit exists and is exact to the cent (" + (audit == null ? "none" : audit.residual) + ")",
                    audit != null && Math.abs(audit.residual) <= MoneyAudit.CENT);
            return new Books(city.getCash(), city.getCityDebt(), quote.faceValue(), quote.cashReceived(), buyback.takenFace(), buyback.paid(), audit == null ? Double.NaN : audit.residual);
        } finally { bench.shut(); }
    }

    /** The real issue causes nonzero debt; the wing must follow its public ratio through the partial buyback too. */
    private static void nonzeroRatio(Game city, FrameBench bench, Checks checks, String at) throws Exception {
        bench.redraw();
        bench.read(() -> {
            double expected = city.getDebtToGdp();
            checks.that(at + ": fixture debt/GDP is positive (" + expected + ")", expected > 0);
            BottomConsole.Reading reading = BottomConsole.reading(city, ConsoleFigure.DEBT_TO_GDP, bench.ui().financesScreen.soonest());
            checks.that(at + ": the raw nonzero ratio is the city's public getter", Double.compare(reading.raw(), expected) == 0);
            Node wing = console(bench).wings.getChildren().get(1);
            List<String> shown = words(wing);
            checks.that(at + ": the visible ratio wing draws the public getter's percentage",
                    Frame.GROUND.equals(bench.ui().currentScreen) && PagePictures.shown(wing)
                            && shown.contains("DEBT / GDP") && shown.contains(FinancesScreen.pc1(expected)));
            return null;
        });
    }

    private static void picture(FrameBench bench, String suffix) throws Exception {
        String path = System.getProperty("cbs.consolePicture");
        if (path == null) return;
        File original = new File(path);
        String name = original.getName();
        File file = suffix.isEmpty() ? original : new File(original.getParentFile(), (name.endsWith(".png") ? name.substring(0, name.length() - 4) : name) + suffix + ".png");
        bench.read(() -> {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            PagePictures.png(bench.ui().frame.ground.getScene().snapshot(null), file);
            return null;
        });
    }

    /** A separate display fixture: a bill really sold at discount, with no coupon and a positive booked yield. */
    private static void discountBill(Checks checks) throws Exception {
        Game city = FollowBench.fx(() -> moneyFixture("console-discount-display"));
        GamePrefs prefs = GamePrefs.load(city.getGameFiles());
        prefs.setFullScreen(false); prefs.save(city.getGameFiles());
        Borrowing.Booked issued = FollowBench.fx(() -> issueBill(city, 6));
        checks.that("the display fixture actually issues its zero-coupon bill", issued.issued());
        FrameBench bench = new FrameBench(city);
        try {
            Debt bill = bench.read(() -> city.getDebtManager().getDebt().stream().filter(ShortTermTBill.class::isInstance).findFirst().orElse(null));
            checks.that("the display fixture has a bill with no coupon and a positive effective issue yield", bill != null
                    && bill.getMonthlyCoupon() == 0 && bill.getEffectiveRate() > 0);
            click(bench, () -> console(bench).wings.getChildren().get(1));
            checks.that("the bill's COUPON reads discount over its issue yield, never a generic Rate 0%", bench.read(() -> {
                BookDesk.Line line = BookDesk.line(city.getDebtManager(), bill);
                List<String> shown = words(console(bench).card);
                return line.couponRate() == 0 && line.bookedRate() == bill.getEffectiveRate() && "discount".equals(FinanceSheets.coupon(line))
                        && pieceReads(shown, FinancesScreen.kindNoun(bill) + " · " + CityCalendar.formatShort(bill.getMaturityMonth()),
                                List.of("COUPON", "discount", "issue yield " + Money.pct2(line.bookedRate())))
                        && shown.stream().noneMatch(text -> text.startsWith("Rate "));
            }));
            fresh(bench, checks, "the zero-coupon bill's debt card");
            picture(bench, "-bill-card");
        } finally { bench.shut(); }
    }

    /** The same city's visual before: only UX14's added layers are temporarily put away, no earlier build claimed. */
    private static void beforePicture(FrameBench bench) throws Exception {
        if (System.getProperty("cbs.consolePicture") == null) return;
        List<Node> added = bench.read(() -> List.of(console(bench).box, bench.ui().frame.zoom.getChildren().get(3), bench.ui().frame.zoom.getChildren().get(4)));
        boolean[][] flags = bench.read(() -> {
            boolean[][] saved = new boolean[added.size()][2];
            for (int i = 0; i < added.size(); i++) {
                Node node = added.get(i);
                saved[i][0] = node.isVisible(); saved[i][1] = node.isManaged();
                node.setVisible(false); node.setManaged(false);
            }
            return saved;
        });
        try {
            settle(bench);
            picture(bench, "-before");
        } finally {
            bench.read(() -> {
                for (int i = 0; i < added.size(); i++) {
                    added.get(i).setVisible(flags[i][0]); added.get(i).setManaged(flags[i][1]);
                }
                return null;
            });
            settle(bench);
        }
    }
}
