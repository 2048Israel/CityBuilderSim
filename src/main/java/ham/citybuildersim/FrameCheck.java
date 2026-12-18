package ham.citybuildersim;

import ham.citybuildersim.ui.FinancesBench;
import ham.citybuildersim.ui.FrameBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

/**
 * The frame holds: the city's map is the window's ground, a rail button lays its page over it, and the path line, Esc,
 * the number keys and the zoom do what UX2 says (ui/Frame).
 *
 * WHY (UX2, 2026-11-29). Jerus, 2026-11-27: "having the map as the main focus and then just clicking stuff to go deeper
 * while the map still visible in the background". The frame is the window's own layout, and every page now opens
 * through it: a frame that loses the map under a page, moves a page off today's width, or leaves Esc to the menu while a
 * page is up breaks every page at once, and no harness that holds one page still (UiSteadyCheck, KeptCheck) presses
 * Back, Esc or a number key.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window at 1920x1080 (ui.FrameBench):
 *
 *   1. THE CITY OPENS ON ITS MAP. No page over it, the map's canvas on the ground and filling it, the zoom in the
 *      gutter, the map's key folded, and Esc the menu's.
 *
 *   2. THE STRIP. One band of Palette.HEADER px: six figures - treasury, population, GDP, inflation, out of work, the
 *      rate - each with its click and its tooltip and inside the band, then building, the rating, the inbox and Menu.
 *      The rail is its buttons alone (no minimap, no Menu), nothing stands at the window's right edge, Menu opens the
 *      game menu, and the building chip opens and folds the construction panel.
 *
 *   3. A RAIL BUTTON OPENS ITS PAGE WIDE, at today's width: from the rail's edge to the gutter, under the strip, over
 *      the dimmed map, its path line on top; a month keeps it there; the same button again puts it away.
 *
 *   4. THE MAP KEEPS ITS PLACE AND ZOOM across a page opened and closed, and across a month.
 *
 *   5. THE PATH LINE. Finances > The city's fund > a security's page is three crumbs (UX22: the position and the fund are one page each, so the path's third crumb is what is opened under one); the middle crumb lands on its level with
 *      the scroll the page had there; Back steps up a level, and at the top closes onto the map. Sectors > The economy
 *      (UX20) is two crumbs, reached by Government's door; its last crumb is no link, and Back and the Sectors crumb land on the list.
 *
 *   6. ESC. A wide page with no narrow form folds onto the map; on the map Esc is the menu's; the land office's map
 *      head (Expand) goes back to the office, whose hero takes the canvas, and the next page puts it back on the ground.
 *
 *   7. THE KEYS. 1 to 9 and 0 press the first ten rail buttons, the same number again closes; Space runs and pauses.
 *
 *   8. THE PANEL, on a fixture page given a narrow form (no page has one in UX2): it opens in the panel, PANEL_WIDTH
 *      wide beside the rail with the map undimmed; Wide lays it wide, Esc folds it back; Esc steps a deeper level up,
 *      and at the top closes onto the map.
 *
 *   9. THE ZOOM AND THE KEY, at the gutter's foot: in and out move the view and come back, the key's door opens and
 *      folds the key; the zoom goes on the game menu and in cinematic mode, and comes back after.
 *
 *  10. THE STRIP AT THE LAPTOP'S WINDOW, 1536 x 864 (1920 x 1080 at Windows' 125%, Jerus's own): its parts fit the
 *      window, the right block ending at its edge; and a month leaves Menu where it was,
 *      so a click measured on it still lands on it (the replay's Follow measures the strip once and replays clicks).
 *
 *  11. AN UNCHANGED REDRAW HOLDS THE FRAME STILL on pages that hold a fixed head over their scroller (Government,
 *      Finances, a sector's list, Services): the ground and the sheet stay to half a pixel (UiSteadyCheck holds every
 *      node of every page; this names the frame's own layers when they move).
 *
 *  12. THE FRAME KEEPS UP (REV-UX2's three, 2026-11-29): a month on the map draws the map though its pump had stopped;
 *      W held on the map and let go under a page a number key opened leaves the map still; a crumb's scroll is put on
 *      its own page alone, not on a page opened in the same turn before it ran; and another city forgets the last
 *      one's scrolls.
 *
 *  13. A MONTH KEEPS THE WORDS IN VIEW (KAN1, restating F3/UX2): People a part down, a month that makes its page taller
 *      or shorter, and one that changes its window, hold the visible anchor to half a pixel, clamped to available travel.
 *      A page at its foot uses the same law; growth below its anchor does not pull the words away. The top stays the top.
 *      A scroll the player makes between months stays theirs.
 *      The same holds when the month's change lands a frame after its draw, the window and the foot (the second dry
 *      run: a toast has the page give its corner up after that frame, the vehicles build page on the gate box).
 *      A thumb pressed while the layout is still to land is not moved under the hand: the press lets the hold go, before
 *      the pointer moves (REV-UX2 on 779bc1f6a), whichever button, and a bar found held stops a putting-back too.
 *      A toast that comes, and one whose timer ends, with no month and no redraw, leave the place where it was too: the
 *      page's foot gives its corner up and takes it back under the same hold (ToastRoom), at eight places, to a tenth.
 *      That hold is never armed over a place that is the player's: a thumb held with any button before the timer ends or
 *      taken hold of after, or a place a redraw's hold already left to them (REV-UX2 on 0df7c2f56). A press whose release
 *      is lost, the window's focus taken mid-press, is let go of: a month by the keyboard keeps the place (on 7e3b14d81).
 *      All of it on the wide sheet, whose one scroller the toasts stand over; the panel's page stands beside them, gives
 *      its foot up for none and does not move (UX9).
 *
 *  14. THE ALERT ROW (UX3). Its marks stand under the strip, the red before the amber; an unchanged redraw, and a month
 *      that changes no alert, leaves every mark the node it was, as it looked and where it stood. The pointer brings a
 *      mark's card out; the right click puts it away with a toast that takes it back; the left click opens it in the panel
 *      at Alerts > its title, the row beside the panel; Esc steps to the list and then onto the map. Past eight the rest
 *      fold into one mark that opens the list; a wide page has the row in its path line; the game menu has none.
 *
 *  15. THE CONSOLE'S CHOICES (UX14). A is the default; wings and their figures survive a restart independently,
 *      malformed choices fall back, a replay owns its copy, and every choice leaves a scratch city's save alike.
 */
public class FrameCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** Two layout positions or sizes are the same to this (px): a layout's rounding. */
    static final double PX = 1.5;

    /** The scroll a crumb brings back is the page's to this (px). */
    static final double SCROLL_PX = 3;

    /** How far down a level's page is scrolled before it is left (px). */
    static final double SCROLLED = 240;

    /** The page below the fund in section 5's levels: a security of it, since the fund is one page (UX22). */
    static final String UNDER_FUND = "#security";

    /** The laptop's window, in the toolkit's pixels: 1920 x 1080 at Windows' 125% scale. */
    static final double LAPTOP_W = 1536, LAPTOP_H = 864;

    /** The strip's padding at its ends (UserInterface's header: 12 px), with a pixel's rounding: how far from the window's edge its right block ends. */
    static final double STRIP_PAD = 14;

    /** How far a node may move on an unchanged redraw (px): UiSteadyCheck's half a pixel. */
    static final double STILL_PX = 0.5;

    /** How long the map on the ground is given to draw what it has and stop its pump (ms). */
    static final long IDLE_MS = 5000;

    /** How much taller a month makes the page in section 13's fixture (px): a card's worth. */
    static final double GROW_PX = 60;

    /** How much taller a month makes the page at its foot in section 13 (px): more than a month of HF1's city took from People (68 px, so the page at its foot shrank under GROW_PX's 60). */
    static final double FOOT_GROW_PX = 4 * GROW_PX;

    /** How much taller a month makes the path line over the page in section 13's fixture (px), so its window that much shorter: a line of a head. */
    static final double HEAD_PX = 30;

    /** How many places down the page section 13's toast comes and goes at: the skin's own step is off by how the place falls on the pixel grid. */
    static final int TOAST_PLACES = 8;

    /** How far apart those places are (px): an eighth over a whole pixel, so they fall all over the grid. */
    static final double TOAST_STEP = 2.125;

    /** How far a toast may leave the place from where it was (px): the hold puts the pixel back, and the skin's own step is off by up to 0.8. */
    static final double TOAST_PX = 0.1;

    /** How long the map is watched for a pan after W comes up (ms): a dozen of its frames. */
    static final long PAN_WAIT_MS = 300;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("FrameCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            if (Boolean.getBoolean("framecheck.oracleOnly")) footOracleFixtures();
            else run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "FrameCheck: all OK" : "FrameCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * KAN1: a page at its foot holds the words in view while a month adds FOOT_GROW_PX below them. Only movement above the
     * anchor changes its scroll offset. The city's own month can bring an alert near the top (People's "Outbreak", 68 px):
     * that shifts the scroll by 68, keeping the words still; the fixture's growth below does not move those words.
     */
    static void footFollows(FrameBench b, String what, double[] f0, FrameBench.WordBand words, double[] f1) throws Exception {
        double under = words == null || f1 == null ? Double.NaN : b.under(words);
        double above = footAbove(f0, under, f1);
        double want = f0 == null || f1 == null ? Double.NaN : Math.max(0, Math.min(f1[1], f0[0] + above));
        check(what + ", it holds the words at the window's top as content grows above and below (" + px(f0) + " of " + run(f0) + ", then " + px(f1) + " of " + run(f1)
                        + String.format("; %.1f px grew under them, %.1f px above", under, above) + ")",
                f0 != null && f1 != null && near(f0[0], f0[1], STILL_PX) && under > FOOT_GROW_PX - STILL_PX && near(f1[0], want, STILL_PX));
        check("...and where nothing grew above the window its words keep their pixel (" + String.format("%.1f px above", above) + ")",
                f1 != null && (Math.abs(above) > STILL_PX || near(f1[0], f0[0], STILL_PX)));
    }

    private static double footAbove(double[] f0, double under, double[] f1) {
        return f0 == null || f1 == null ? Double.NaN : f1[3] - f0[3] - under;
    }

    /** Oracle controls only: no city, month or production scroll hold. */
    static void footOracleFixtures() throws Exception {
        out.println("--- 13. foot oracle: local surviving words and content growth independently of viewport size ---");
        List<FrameBench.FootOracle> fixtures = FrameBench.footOracleFixtures(FOOT_GROW_PX, HEAD_PX);
        for (FrameBench.FootOracle f : fixtures) {
            check("fixture: " + f.change() + ", with the next word fixed at its viewport pixel ("
                            + f.pixelBefore() + " -> " + f.pixelAfter() + ")",
                    f.caused() && near(f.pixelBefore(), f.pixelAfter(), STILL_PX));
            check("the foot oracle measures only growth below despite " + f.change() + " (" + f.below() + " px)",
                    near(f.below(), FOOT_GROW_PX, STILL_PX));
        }
        FrameBench.FootOracle shortened = fixtures.get(2);
        double above = footAbove(shortened.before(), shortened.below(), shortened.after());
        check("a " + (int) HEAD_PX + " px shorter viewport adds no false growth above the fixed words (" + above + " px)",
                near(above, 0, STILL_PX));
    }

    /** A month played, its report to the console kept out of the check's. */
    static void month(FrameBench b) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            b.month();
        } finally {
            System.setOut(real);
        }
    }

    /** Two boxes the same to this much (px) in each of their four numbers. */
    static boolean within(double[] a, double[] b, double by) {
        if (a == null || b == null) return false;
        for (int i = 0; i < 4; i++) if (Math.abs(a[i] - b[i]) > by) return false;
        return true;
    }

    static boolean near(double a, double b, double by) { return Math.abs(a - b) <= by; }

    static String box(double[] b) {
        return b == null ? "none" : String.format("%.0f,%.0f %.0fx%.0f", b[0], b[1], b[2], b[3]);
    }

    static boolean same(double[] a, double[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - b[i]) > 1e-9 * Math.max(1, Math.abs(a[i]))) return false;
        return true;
    }

    /** The console is a way to read the city, never something the city saves (UX14). */
    static void consolePreferences(Game city) throws Exception {
        out.println("--- UX14. the console's choices are preferences, never a city's saved state ---");
        GameFiles files = GameFiles.scratch("consoleprefs");
        GamePrefs prefs = GamePrefs.load(files);
        check("A is the default: quick build left, money and debt right",
                prefs.getConsoleLeft() == GamePrefs.ConsoleWing.QUICK_BUILD && prefs.getConsoleRight() == GamePrefs.ConsoleWing.DEBT);
        check("the debt starts with its ratio to GDP, amount, rating, next maturity and today's rate",
                prefs.getConsoleRightFigures().equals(GamePrefs.defaultConsoleFigures(GamePrefs.ConsoleWing.DEBT))
                        && prefs.getConsoleRightFigures().getFirst() == GamePrefs.ConsoleFigure.DEBT_TO_GDP);
        List<GamePrefs.ConsoleFigure> left = List.of(GamePrefs.ConsoleFigure.POLICY_RATE, GamePrefs.ConsoleFigure.INFLATION);
        List<GamePrefs.ConsoleFigure> right = List.of(GamePrefs.ConsoleFigure.NEXT_DUE, GamePrefs.ConsoleFigure.YOUR_RATE);
        prefs.setConsoleLeft(GamePrefs.ConsoleWing.GAUGES);
        check("C's gauges start with inflation, out of work, the budget and the policy rate",
                prefs.getConsoleLeftFigures().equals(List.of(GamePrefs.ConsoleFigure.INFLATION, GamePrefs.ConsoleFigure.UNEMPLOYMENT,
                        GamePrefs.ConsoleFigure.BUDGET, GamePrefs.ConsoleFigure.POLICY_RATE)));
        prefs.setConsoleLeftFigures(left);
        prefs.setConsoleRightFigures(right);
        check("the chosen wings and their independent figure lists save on scratch", prefs.save(files));
        GamePrefs back = GamePrefs.load(files);
        check("a restart keeps each wing and each figure choice",
                back.getConsoleLeft() == GamePrefs.ConsoleWing.GAUGES && back.getConsoleRight() == GamePrefs.ConsoleWing.DEBT
                        && back.getConsoleLeftFigures().equals(left) && back.getConsoleRightFigures().equals(right));
        back.setConsoleRight(GamePrefs.ConsoleWing.LENSES);
        check("swapping the right wing leaves the left wing and its choices alone",
                back.getConsoleRight() == GamePrefs.ConsoleWing.LENSES && back.getConsoleLeft() == GamePrefs.ConsoleWing.GAUGES
                        && back.getConsoleLeftFigures().equals(left));
        GamePrefs replay = prefs.copyForReplay();
        replay.setConsoleLeft(GamePrefs.ConsoleWing.LENSES);
        replay.setConsoleRightFigures(left);
        check("a replay's choice changes neither the player's lists nor their settings file",
                replay.isDetached() && !replay.save(files) && prefs.getConsoleLeft() == GamePrefs.ConsoleWing.GAUGES
                        && prefs.getConsoleRightFigures().equals(right) && GamePrefs.load(files).getConsoleRightFigures().equals(right));

        java.nio.file.Path settings = files.getDirectory().resolve(GamePrefs.FILE);
        java.nio.file.Files.writeString(settings, "{\"fullScreen\":false,\"consoleLeft\":\"removed\",\"consoleRight\":null,"
                + "\"consoleLeftFigures\":null,\"consoleRightFigures\":[null,\"removed\"]}");
        GamePrefs invalid = GamePrefs.load(files);
        check("unknown or null wings and figures fall back to A without losing other settings",
                !invalid.isFullScreen() && invalid.getConsoleLeft() == GamePrefs.ConsoleWing.QUICK_BUILD
                        && invalid.getConsoleRight() == GamePrefs.ConsoleWing.DEBT
                        && invalid.getConsoleRightFigures().equals(GamePrefs.defaultConsoleFigures(GamePrefs.ConsoleWing.DEBT)));
        java.nio.file.Files.writeString(settings, "{\"consoleRightFigures\":[\"RATING\",\"removed\",null,\"RATING\",\"NEXT_DUE\"]}");
        check("a partly valid figure list retains its order, drops unknown choices and holds each once",
                GamePrefs.load(files).getConsoleRightFigures().equals(List.of(GamePrefs.ConsoleFigure.RATING, GamePrefs.ConsoleFigure.NEXT_DUE)));
        java.nio.file.Files.writeString(settings, "{\"fullScreen\":false}");
        check("a settings file without console choices reads A", GamePrefs.load(files).getConsoleRight() == GamePrefs.ConsoleWing.DEBT
                && GamePrefs.load(files).getConsoleLeft() == GamePrefs.ConsoleWing.QUICK_BUILD);

        GameFiles cityFiles = city.getGameFiles();
        java.nio.file.Path citySettings = cityFiles.getDirectory().resolve(GamePrefs.FILE);
        String original = java.nio.file.Files.readString(citySettings);
        com.google.gson.JsonObject first = null;
        try {
            for (GamePrefs.ConsoleWing wing : GamePrefs.ConsoleWing.values()) {
                GamePrefs choice = GamePrefs.load(cityFiles);
                choice.setConsoleLeft(wing);
                choice.setConsoleRight(wing);
                check("both wings can choose " + wing + " and restart", choice.save(cityFiles)
                        && GamePrefs.load(cityFiles).getConsoleLeft() == wing && GamePrefs.load(cityFiles).getConsoleRight() == wing);
                Game[] loaded = new Game[1];
                quietly(() -> {
                    check("the city saves with " + wing + " on scratch slot 10", city.saveGame(10, "console preferences").ok);
                    loaded[0] = new Game(cityFiles);
                    loaded[0].loadGameSave(10);
                });
                com.google.gson.JsonObject saved = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(cityFiles.saveFile(10))).getAsJsonObject();
                // These stamp this write, not the city: every model field is compared below.
                saved.remove("savedAt");
                saved.remove("mapStamp");
                saved.remove("savePairToken");
                if (first == null) first = saved.deepCopy();
                Game loadedCity = loaded[0];
                check("with " + wing + " every saved model field and the loaded city's figures are the same",
                        saved.equals(first) && loadedCity.getLoadFailure() == null && loadedCity.getMonth() == city.getMonth()
                                && Double.compare(loadedCity.getCash(), city.getCash()) == 0
                                && Double.compare(loadedCity.getCityDebt(), city.getCityDebt()) == 0
                                && Double.compare(loadedCity.getDebtToGdp(), city.getDebtToGdp()) == 0
                                && !saved.has("consoleLeft") && !saved.has("consoleRight") && !saved.has("consoleLeftFigures") && !saved.has("consoleRightFigures"));
            }
        } finally {
            java.nio.file.Files.writeString(citySettings, original);
        }
    }

    /**
     * UX20 (H-K2): Sectors' The economy on the path line. Frame.path() gives it "Sectors" (key "sector", the list's hand) and "The economy" (key "sector|economy",
     * no hand: the page's own last level), reached here by the door the Government Overview has, "The economy", as a player's click reaches it.
     */
    static void economyPath(FrameBench b) throws Exception {
        b.open("ground", null, null);
        b.rail("government");
        b.open("government", null, FrameBench.governmentPages().get(0));
        check("fixture: Government's Overview is on show, with its door \"The economy\" (" + b.screen() + ")",
                "showGovernmentMenu".equals(b.screen()) && b.pageWords().contains("The economy ›"));
        b.pageButton("The economy ›");
        check("Government's door \"The economy\" lands on Sectors > The economy: two crumbs " + b.crumbs() + " (" + b.screen() + ")",
                b.crumbs().equals(List.of("Sectors", "The economy")) && "showSectorMenu".equals(b.screen()));
        check("...each drawn on the path line, with Back and close " + b.pathWords(),
                b.pathWords().containsAll(List.of("Sectors", "The economy")) && b.pathWords().get(0).equals("·"));
        // FrameBench.click() refuses a node with nothing to click on: the last crumb has no door, so the click is refused and the page is as it was.
        boolean refused = false;
        try {
            b.crumb("The economy");
        } catch (Exception e) {
            refused = true;
        }
        check("the last crumb is no door: a click on \"The economy\" has nothing to click on and leaves the page as it was (refused " + refused + ", " + b.crumbs() + ", " + b.screen() + ")",
                refused && b.crumbs().equals(List.of("Sectors", "The economy")) && "showSectorMenu".equals(b.screen()));
        b.pathButton(null);
        check("Back from The economy steps up to the Sectors list, not off the tab " + b.crumbs() + " (" + b.screen() + ")",
                b.crumbs().equals(List.of("Sectors")) && "showSectorMenu".equals(b.screen()));
        b.open("government", null, FrameBench.governmentPages().get(0));
        b.pageButton("The economy ›");
        check("...and the door again lands on The economy, not on the list the tab was left on " + b.crumbs(), b.crumbs().equals(List.of("Sectors", "The economy")));
        b.crumb("Sectors");
        check("the Sectors crumb lands on the list, The economy left " + b.crumbs() + " (" + b.screen() + ")",
                b.crumbs().equals(List.of("Sectors")) && "showSectorMenu".equals(b.screen()));
        b.open("ground", null, null);
    }

    /** Appended native boundary law; no model month, content growth, or direct value placement. */
    static void fittingBoundary(FrameBench b) throws Exception {
        out.println("--- 16. a fitting page's real End does not become a scroll when its window first overflows ---");
        b.open("government", null, FrameBench.governmentPages().get(0));
        Object[] receipt = b.fittingBoundary(GROW_PX);
        double[][] shot = (double[][]) receipt[0];
        int[] keys = (int[]) receipt[1];
        double[] homeFit = shot[0], endFit = shot[1], crossed = shot[2], homeLong = shot[3];
        out.println("boundary H,V,value,physical px,word top/bottom,count,min,max,focus owner,same content,focused: "
                + java.util.Arrays.deepToString(shot) + "; End/Home routed " + java.util.Arrays.toString(keys)
                + "; across held " + receipt[2]);
        boolean fits = endFit[0] <= endFit[1] && endFit[10] == 1 && endFit[9] == 1 && endFit[11] == 1 && keys[0] == 1
                && endFit[2] == endFit[8] && near(endFit[3], 0, STILL_PX)
                && endFit[6] == 1 && endFit[4] >= 0 && endFit[5] <= endFit[1];
        boolean crosses = crossed[10] == 1 && crossed[0] == endFit[0] && crossed[1] < endFit[1]
                && crossed[0] - crossed[1] > STILL_PX && (boolean) receipt[3] && (boolean) receipt[4];
        check("fixture: actual descendant focus and routed End reach vmax while the unique word fits at physical TOP", fits);
        check("fixture: only native window height crosses the same content/height into positive overflow, without a month", crosses);
        check("Home controls route to the same descendant, restoring physical TOP before and after overflow", keys[1] == 2
                && homeFit[9] == 1 && homeLong[9] == 1 && homeFit[2] == homeFit[7] && homeLong[2] == homeLong[7]
                && near(homeFit[3], 0, STILL_PX) && near(homeLong[3], 0, STILL_PX)
                && near(homeLong[4], homeFit[4], STILL_PX));
        if (fits && crosses) {
            check("an ordinary fitting page stays at physical TOP on its first viewport overflow (" + crossed[3] + " px)",
                    near(crossed[3], 0, STILL_PX));
            check("...its surviving unique visible word stays at the same viewport pixel (" + endFit[4] + " -> " + crossed[4] + ")",
                    crossed[6] == 1 && crossed[4] >= 0 && crossed[5] <= crossed[1] && near(crossed[4], endFit[4], STILL_PX));
        }
    }

    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("framecheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        Game g;
        FrameBench b;
        try {
            g = ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            consolePreferences(g);
            b = new FrameBench(g);
        } finally {
            System.setOut(real);
        }
        double[] win = b.window();
        out.printf("the window at %.0fx%.0f, the playtest's young town at month %d%n", win[0], win[1], g.getMonth());
        double railRight = FrameBench.rail(), stripFoot = FrameBench.strip();
        double wideWidth = win[0] - railRight - FrameBench.gutter();
        if (Boolean.getBoolean("framecheck.fittingOnly")) {
            try { fittingBoundary(b); }
            finally { b.shut(); }
            return;
        }

        out.println("--- 1. the city opens on its map ---");
        double[] ground = b.groundBox(), canvas = b.canvasOnGround();
        check("the city opens on the ground: no page over its map (" + b.screen() + ", " + b.mode() + ")",
                FrameBench.ground().equals(b.screen()) && "ground".equals(b.mode()) && b.sheetBox() == null);
        check("the ground is the stage: from the rail's edge and the strip's foot to the window's corner (" + box(ground) + ")",
                ground != null && near(ground[0], railRight, PX) && near(ground[1], stripFoot, PX)
                        && near(ground[0] + ground[2], win[0], PX) && near(ground[1] + ground[3], win[1], PX));
        check("the map's canvas is on the ground and fills it (" + box(canvas) + ")",
                b.grounded() && !b.landTools() && canvas != null && ground != null
                        && near(canvas[0], ground[0], PX) && near(canvas[1], ground[1], PX) && near(canvas[2], ground[2], PX) && near(canvas[3], ground[3], PX));
        check("the zoom stands in the gutter and the map's key is folded", b.zoomShown() && !b.legendShown());
        check("on the map Esc is the menu's, not the frame's", !b.escapeTakes());

        out.println("--- 2. the strip ---");
        double[] strip = b.stripBox();
        check("the strip is one band of " + (int) FrameBench.strip() + " px across the window (" + box(strip) + ")",
                strip != null && near(strip[3], FrameBench.strip(), PX) && near(strip[2], win[0], PX) && near(strip[1], 0, PX));
        List<String[]> figures = b.figures();
        String[] want = {"TREASURY", "POPULATION", "GDP", "INFLATION", "OUT OF WORK", "POLICY RATE"};
        boolean named = figures.size() == want.length;
        for (int i = 0; named && i < want.length; i++) named = figures.get(i)[0].startsWith(want[i]);
        check("six figures in the strip, in order: " + String.join(", ", want), named,
                figures.stream().map(f -> f[0].split(" \\| ")[0]).toList().toString());
        for (String[] f : figures) {
            String name = f[0].split(" \\| ")[0];
            double tall = Double.parseDouble(f[3]);
            check("  " + name + ": a figure and its line (" + f[0].replace(" | ", " / ") + "), a click, a tooltip, inside the band (" + (int) tall + " px)",
                    f[0].split(" \\| ").length >= 3 && "true".equals(f[1]) && f[2] != null && !f[2].isBlank()
                            && tall > 0 && tall <= FrameBench.strip());
        }
        List<String> right = b.stripRight();
        int building = right.indexOf("building"), menu = right.indexOf("menu");
        int rating = -1;
        for (int i = 0; i < right.size(); i++) if (right.get(i).startsWith("rating ")) rating = i;
        check("then building, the rating, the inbox and Menu, Menu last " + right,
                building >= 0 && rating > building && menu == right.size() - 1 && menu > rating + 1);
        List<String> rail = b.railParts(), keys = b.railKeys();
        check("the rail is its " + keys.size() + " buttons alone: no minimap, no Menu " + rail,
                rail.size() == keys.size() && !rail.contains("Menu") && rail.stream().noneMatch(p -> p.contains("Canvas") || p.contains("MiniMap")));
        check("nothing stands at the window's right edge (the construction tab until UX2)", !b.rightEdge());
        b.building();
        boolean opened = b.constructionOpen();
        b.building();
        check("the building chip opens the construction panel, and folds it again", opened && !b.constructionOpen());
        b.menu();
        check("the strip's Menu opens the game menu (" + b.screen() + ")", "showMainMenu".equals(b.screen()));
        b.open("ground", null, null);

        out.println("--- 3. a rail button opens its page wide, at today's width ---");
        // People has a narrow form since UX9: taken from it here, and given back.
        String population = "showPopulationInfoMenu";
        b.narrow(population, false);
        b.rail("population");
        double[] sheet = b.sheetBox(), path = b.pathBox();
        check("People opens in the wide sheet (" + b.screen() + ", " + b.mode() + ")",
                "showPopulationInfoMenu".equals(b.screen()) && "wide".equals(b.mode()));
        check("the sheet runs from the rail's edge to the gutter, under the strip: " + (int) wideWidth + " px, today's page width (" + box(sheet) + ")",
                sheet != null && near(sheet[0], railRight, PX) && near(sheet[1], stripFoot, PX) && near(sheet[2], wideWidth, PX)
                        && near(sheet[1] + sheet[3], win[1], PX));
        check("the map under it is dimmed, the path line on top (" + box(path) + ") names the page " + b.pathWords(),
                b.dimmed() && path != null && near(path[1], stripFoot, PX) && b.pathWords().contains("People"));
        check("the map stays on the ground under the page", b.canvasOnGround() != null);
        month(b);
        double[] after = b.sheetBox();
        check("a month keeps the page in the sheet where it was (" + box(after) + ")",
                "wide".equals(b.mode()) && after != null && near(after[0], sheet[0], PX) && near(after[2], sheet[2], PX));
        b.rail("population");
        check("the same rail button again puts the page away (" + b.screen() + ")",
                FrameBench.ground().equals(b.screen()) && b.sheetBox() == null && !b.dimmed());
        b.narrow(population, true);

        out.println("--- 4. the map keeps its place and zoom ---");
        double[] v0 = b.view();
        b.zoomButton(0);
        double[] v1 = b.view();
        check("fixture: the zoom moved the view " + Arrays.toString(v0) + " -> " + Arrays.toString(v1), v0 != null && v1 != null && !same(v0, v1));
        b.rail("services");
        b.rail("services");
        check("a page opened and closed leaves the map's view as it was " + Arrays.toString(b.view()), same(b.view(), v1));
        b.rail("finances");
        b.close();
        check("...and so does the path line's close", same(b.view(), v1) && FrameBench.ground().equals(b.screen()));
        month(b);
        check("...and a month", same(b.view(), v1));
        b.zoomButton(1);

        out.println("--- 5. the path line ---");
        b.rail("finances");
        // UX22: the position, the book and the fund are one page each, so the three-level path is a security's page under the fund.
        String security = FinancesBench.openFundSecurity(b);
        check("fixture: the market lists a security to open under the fund", security != null);
        check("Finances > The city's fund > " + security + " is three crumbs " + b.crumbs(),
                b.crumbs().equals(List.of("Finances", "The city's fund", security)));
        check("...each drawn on the path line, with Back and close " + b.pathWords(),
                b.pathWords().containsAll(List.of("Finances", "The city's fund", security)) && b.pathWords().get(0).equals("·"));
        b.crumb("The city's fund");
        check("the middle crumb lands on its level " + b.crumbs(), b.crumbs().equals(List.of("Finances", "The city's fund")));
        b.pathButton(null);
        check("Back steps up a level " + b.crumbs(), b.crumbs().equals(List.of("Finances")) && "showFinanceMenu".equals(b.screen()));
        b.pathButton(null);
        check("...and at the top closes onto the map (" + b.screen() + ")", FrameBench.ground().equals(b.screen()));
        economyPath(b);

        // The scroll under a crumb, on the first level with a page below it that scrolls at this window: its rail key; the
        // bench's opener, area and page for the level (no opener: the rail's own landing); the same for the page below it; and
        // the level's crumb.
        String gov0 = FrameBench.governmentPages().get(0), gov1 = FrameBench.governmentPages().get(1);
        String[][] levels = {
                {"population", null, null, null, "people", null, "Household money", "People"},
                {"finances", "finances", null, null, "finances", "The position", null, "Finances"},
                {"services", "services", "Health", FrameBench.servicesHome(), "services", "Health", "Books", "Health"},
                {"government", "government", null, gov0, "government", null, gov1, "Government"},
                {"finances", "finances", "The city's fund", null, "finances", "The city's fund", UNDER_FUND, "The city's fund"},
        };
        String[] level = null;
        double placed = 0;
        StringBuilder runs = new StringBuilder();
        for (String[] l : levels) {
            b.rail(l[0]);
            if (l[1] != null) b.open(l[1], l[2], l[3]);
            double[] at = b.scroll();
            runs.append(l[7]).append(' ').append(at == null ? "none" : String.valueOf((int) at[1])).append(" px; ");
            if (at != null && at[1] > SCROLLED + 40) {
                b.scrollTo(SCROLLED);
                placed = b.scroll()[0];
                level = l;
                break;
            }
            b.open("ground", null, null);
        }
        check("fixture: a level's page scrolls at this window (" + runs.toString().trim() + ")", level != null);
        if (level != null) {
            // The fund's page below is a security under it (UX22: the fund has one page), opened as a press on it opens it.
            if (UNDER_FUND.equals(level[6])) FinancesBench.openFundSecurity(b);
            else b.open(level[4], level[5], level[6]);
            List<String> deeper = b.crumbs();
            b.crumb(level[7]);
            double[] back = b.scroll();
            check("from " + deeper + " the crumb " + level[7] + " brings its page back where it was left (" + (int) placed + " px; now "
                    + (back == null ? "none" : (int) back[0]) + ")", back != null && near(back[0], placed, SCROLL_PX));
            b.open("ground", null, null);
        }

        out.println("--- 6. esc ---");
        // Government has a narrow form since UX10: taken from it for this one, and given back.
        String government = "showGovernmentMenu";
        b.narrow(government, false);
        b.rail("government");
        check("fixture: Government, its narrow form taken away, is open wide", "wide".equals(b.mode()) && b.escapeTakes());
        b.key(KeyCode.ESCAPE);
        check("Esc on a wide page with no narrow form folds it onto the map (" + b.screen() + ")", FrameBench.ground().equals(b.screen()));
        b.narrow(government, true);
        // LND1-B: opening the Land office turns buying tools on over the main map beside the panel (no separate "Land office > Map" head or hero canvas).
        String land = "showLandMenu";
        b.open("land-map", null, null);
        check("fixture: opening the land office lays its buying tools on the grounded map beside the panel",
                "showLandMenu".equals(b.screen()) && "panel".equals(b.mode()) && b.landTools() && b.grounded()
                        && b.canvasOnGround() != null && !b.canvasInHero() && b.escapeTakes());
        b.layers(true);
        check("the bottom-right layers menu opens over the map beside the land office", b.layersShown() && b.escapeTakes());
        b.key(KeyCode.ESCAPE);
        check("first Esc closes the layers menu while keeping the land office and buying tools open",
                !b.layersShown() && "showLandMenu".equals(b.screen()) && b.landTools());
        b.key(KeyCode.ESCAPE);
        check("next Esc closes the land office panel onto plain ground and puts the buying tools away (" + b.screen() + ", " + b.mode() + ")",
                FrameBench.ground().equals(b.screen()) && "ground".equals(b.mode()) && b.grounded()
                        && b.canvasOnGround() != null && !b.canvasInHero() && !b.landTools());
        b.narrow(land, false);
        b.rail("land");
        check("with the office wide, the map stays grounded behind the wide sheet and buying tools stay off",
                "showLandMenu".equals(b.screen()) && "wide".equals(b.mode()) && b.grounded() && !b.canvasInHero() && !b.landTools());
        b.key(KeyCode.ESCAPE);
        check("Esc closes the wide land office back onto plain ground (" + b.screen() + ")",
                FrameBench.ground().equals(b.screen()) && "ground".equals(b.mode()) && b.grounded() && !b.landTools());
        b.narrow(land, true);
        b.rail("population");
        check("...and the next page keeps the canvas on the ground", b.grounded() && b.canvasOnGround() != null && ("wide".equals(b.mode()) || "panel".equals(b.mode())));
        b.rail("population");
        b.key(KeyCode.ESCAPE);
        check("on the map Esc opens the game menu (" + b.screen() + ")", "showMainMenu".equals(b.screen()));
        b.open("ground", null, null);

        out.println("--- 7. the keys ---");
        KeyCode[] digits = {KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4, KeyCode.DIGIT5,
                KeyCode.DIGIT6, KeyCode.DIGIT7, KeyCode.DIGIT8, KeyCode.DIGIT9, KeyCode.DIGIT0};
        boolean all = true;
        StringBuilder landed = new StringBuilder();
        for (int i = 0; i < Math.min(10, keys.size()); i++) {
            b.key(digits[i]);
            String tab = b.tabOf(b.screen());
            landed.append(i == 9 ? 0 : i + 1).append('=').append(tab).append(' ');
            all &= keys.get(i).equals(tab);
            b.open("ground", null, null);
        }
        check("1 to 9 and 0 press the first ten rail buttons: " + landed.toString().trim(), all);
        b.key(KeyCode.DIGIT3);
        String opened3 = b.screen();
        b.key(KeyCode.DIGIT3);
        check("the same number again closes its page (" + opened3 + ", then " + b.screen() + ")",
                keys.get(2).equals(b.tabOf(opened3)) && FrameBench.ground().equals(b.screen()));
        boolean ran = b.clockRunning();
        b.key(KeyCode.SPACE);
        boolean toggled = b.clockRunning() != ran;
        b.key(KeyCode.SPACE);
        check("Space runs and pauses the clock", toggled && b.clockRunning() == ran);

        out.println("--- 8. the panel, on a page with a narrow form ---");
        String services = "showServicesStatsMenu";
        b.rail("services");
        sheet = b.sheetBox();
        check("Services, which has a narrow form since UX9, opens in the panel (" + b.mode() + ")", "panel".equals(b.mode()));
        check("the panel is " + (int) FrameBench.panelWidth() + " px beside the rail, under the strip, to the window's foot (" + box(sheet) + ")",
                sheet != null && near(sheet[0], railRight, PX) && near(sheet[1], stripFoot, PX) && near(sheet[2], FrameBench.panelWidth(), PX)
                        && near(sheet[1] + sheet[3], win[1], PX));
        check("the map beside it is not dimmed, and the path line offers Wide " + b.pathWords(), !b.dimmed() && b.pathWords().contains("Wide"));
        b.pathButton("Wide");
        sheet = b.sheetBox();
        check("Wide lays it wide, with Back to the panel (" + box(sheet) + ") " + b.pathWords(),
                "wide".equals(b.mode()) && sheet != null && near(sheet[2], wideWidth, PX) && b.pathWords().contains("Back to the panel"));
        b.key(KeyCode.ESCAPE);
        check("Esc folds it back to the panel", "panel".equals(b.mode()) && services.equals(b.screen()));
        b.open("services", "Health", "Books");
        check("fixture: a level down, Health > Books " + b.crumbs(), b.crumbs().equals(List.of("Services", "Health", "Books")) && "panel".equals(b.mode()));
        b.key(KeyCode.ESCAPE);
        check("Esc in the panel steps up a level " + b.crumbs(), b.crumbs().equals(List.of("Services", "Health")) && "panel".equals(b.mode()));
        b.key(KeyCode.ESCAPE);
        check("...and at the top closes onto the map (" + b.screen() + ")", FrameBench.ground().equals(b.screen()));

        out.println("--- 9. the zoom and the map's key ---");
        double[] zoom = b.zoomBox();
        check("the zoom stands at the gutter's foot, inside the window (" + box(zoom) + ")",
                zoom != null && zoom[0] >= win[0] - FrameBench.gutter() - PX && near(zoom[0] + zoom[2], win[0] - (FrameBench.gutter() - zoom[2]) / 2, PX)
                        && zoom[1] + zoom[3] <= win[1] && zoom[1] + zoom[3] > win[1] - 60);
        double[] w0 = b.view();
        b.zoomButton(0);
        double[] wIn = b.view();
        b.zoomButton(1);
        double[] wOut = b.view();
        check("zoom in moves the view, zoom out brings it back", !same(w0, wIn) && w0 != null && wOut != null && near(wOut[3], w0[3], Math.abs(w0[3]) * 1e-6));
        b.zoomButton(2);
        boolean shown = b.legendShown();
        b.zoomButton(2);
        check("the key's door opens the map's key, and folds it", shown && !b.legendShown());
        b.open("main-menu", null, null);
        boolean onMenu = b.zoomShown();
        b.open("ground", null, null);
        check("the zoom goes on the game menu and comes back on the map", !onMenu && b.zoomShown());
        b.cinematic(true);
        boolean inCinematic = b.zoomShown();
        b.cinematic(false);
        check("...and goes in cinematic mode, and comes back after", !inCinematic && b.zoomShown());


        out.println("--- 10. the strip at the laptop's window, " + (int) LAPTOP_W + " x " + (int) LAPTOP_H + " ---");
        b.size(LAPTOP_W, LAPTOP_H);
        double[] small = b.window();
        List<double[]> parts = b.stripParts();
        double least = 0;
        StringBuilder shape = new StringBuilder();
        for (double[] p : parts) {
            least += p[4];
            shape.append(String.format(" %.0f+%.0f (least %.0f)", p[0], p[2], p[4]));
        }
        double[] end = parts.isEmpty() ? null : parts.get(parts.size() - 1);
        out.println("  the strip's parts at " + (int) small[0] + " x " + (int) small[1] + ":" + shape);
        out.println("  their insides:" + b.stripInsides());
        check("fixture: the window is the laptop's (" + (int) small[0] + " x " + (int) small[1] + ")", near(small[0], LAPTOP_W, PX) && near(small[1], LAPTOP_H, PX));
        check("the strip's parts fit the window: their least widths come to " + (int) least + " px, and the right block ends at its edge",
                end != null && end[0] + end[2] <= small[0] + PX && end[0] + end[2] >= small[0] - STRIP_PAD);
        List<String[]> narrow = b.figures();
        int lines = 0;
        boolean whole = narrow.size() == 6;
        for (String[] f : narrow) {
            int words = f[0].split(" \\| ").length;
            whole &= words >= 2;
            if (words >= 3) lines++;
        }
        check("every figure keeps its label and its figure (" + lines + " of " + narrow.size() + " with their line beside)", whole,
                narrow.stream().map(f -> f[0]).toList().toString());
        double[] menuAt = b.menuBox();
        month(b);
        double[] menuLater = b.menuBox();
        check("a month leaves Menu where it was (" + box(menuAt) + ", then " + box(menuLater) + ")",
                menuAt != null && menuLater != null && near(menuAt[0], menuLater[0], PX) && near(menuAt[1], menuLater[1], PX) && menuAt[0] + menuAt[2] <= small[0]);


        out.println("--- 11. an unchanged redraw holds the frame still ---");
        b.size(win[0], win[1]);
        for (String tab : List.of("government", "finances", "sector", "services")) {
            b.rail(tab);
            double[] g0 = b.groundBox(), s0 = b.sheetBox();
            String layersBefore = b.layers(), layersAfter = layersBefore;
            boolean still = g0 != null && s0 != null;
            for (int i = 0; i < 3 && still; i++) {
                b.redraw();
                double[] g1 = b.groundBox(), s1 = b.sheetBox();
                still = g1 != null && s1 != null && within(g0, g1, STILL_PX) && within(s0, s1, STILL_PX);
                layersAfter = b.layers();
            }
            check("  " + b.screen() + ": three unchanged redraws leave the ground and the sheet where they were (" + box(g0) + ", " + box(s0) + ")", still,
                    "\n      before: " + layersBefore + "\n      after:  " + layersAfter);
            b.rail(tab);
        }

        out.println("--- 12. the frame keeps up: a month on the map, the keys handed away, a scroll kept to its page, another city ---");
        b.open("ground", null, null);
        boolean idle = b.mapIdle(IDLE_MS);
        check("fixture: the map on the ground with nothing to draw stops its pump", idle);
        long f0 = b.mapFrames();
        month(b);
        long f1 = b.mapFrames();
        check("a month on the map draws the map again, its pump stopped before (" + f0 + " frames, then " + f1 + ")", idle && f1 > f0);

        b.keyDown(KeyCode.W);
        boolean held = b.mapPanHeld();
        check("fixture: W held on the map pans it", held);
        // Build has a narrow form since UX7: taken from it for this one, and given back.
        b.narrow("handleAllBuildingMenus", false);
        b.key(KeyCode.DIGIT1);
        String opened1 = b.screen();
        boolean over = "wide".equals(b.mode());
        b.keyUp(KeyCode.W);
        double[] still0 = b.view();
        Thread.sleep(PAN_WAIT_MS);
        double[] still1 = b.view();
        check("fixture: 1 with W held opens its page wide over the map (" + opened1 + ")", over);
        check("...and W let go under it leaves the map still: no key held, the view where it was",
                held && over && !b.mapPanHeld() && same(still0, still1), "\n      view " + Arrays.toString(still0) + ", then " + Arrays.toString(still1));
        b.open("ground", null, null);
        b.narrow("handleAllBuildingMenus", true);

        b.rail("population");
        b.scrollTo(SCROLLED);
        double[] left = b.scroll();
        b.open("people", null, "Household money");
        double[] fresh = b.scroll();
        check("fixture: People left " + (left == null ? "none" : (int) left[0] + " px") + " down, and Household money's page scrolls ("
                + (fresh == null ? "none" : (int) fresh[1] + " px") + ")",
                left != null && near(left[0], SCROLLED, SCROLL_PX) && fresh != null && fresh[1] > SCROLLED + 40);
        b.crumbThenOpen("People", "people", null, "Household money");
        double[] landed1 = b.scroll();
        check("People's crumb and Household money in one turn leave Household money where it opens ("
                        + (fresh == null ? "none" : (int) fresh[0]) + " px; now " + (landed1 == null ? "none" : (int) landed1[0]) + "), not at People's scroll",
                fresh != null && landed1 != null && "Household money".equals(b.crumbs().get(b.crumbs().size() - 1)) && near(landed1[0], fresh[0], SCROLL_PX));
        b.open("ground", null, null);

        b.rail("population");
        b.scrollTo(SCROLLED);
        b.open("people", null, "Household money");
        b.anotherCity();
        b.crumb("People");
        double[] people = b.scroll();
        check("another city forgets the last one's scrolls: People's crumb after it opens People at its top ("
                + (people == null ? "none" : (int) people[0] + " px") + ")", people != null && people[0] < SCROLL_PX);

        out.println("--- 13. a month holds the words in view: content and window changes, middle, foot and top, and a frame late (KAN1, restating F3) ---");
        footOracleFixtures();
        // The wide sheet's People, whose one scroller is the window's (its narrow form taken away, UX9); the panel's own follows at the end.
        b.open("ground", null, null);
        b.narrow(population, false);
        b.rail("population");
        b.scrollTo(SCROLLED);
        double[] at0 = b.scroll();
        KeptScrollReading words0 = b.scrollReading();
        quietly(() -> b.monthGrowing(GROW_PX));
        double[] at1 = b.scroll();
        boolean held1 = b.holdsWords(words0, STILL_PX);
        KeptScrollReading words1 = b.scrollReading();
        quietly(() -> b.monthGrowing(0));
        double[] at2 = b.scroll();
        boolean grew = at0 != null && at1 != null && at1[1] > at0[1] + GROW_PX / 2, shrank = at1 != null && at2 != null && at2[1] < at1[1] - GROW_PX / 2;
        check("fixture: People left " + px(at0) + " down; a month grows its page (" + run(at0) + " px to scroll, then " + run(at1)
                + "), the next shrinks it (" + run(at2) + ")", at0 != null && near(at0[0], SCROLLED, SCROLL_PX) && grew && shrank);
        check("a month that grows the page holds its visible words (" + px(at0) + ", then " + px(at1) + ")", grew && held1);
        check("...and a month that shrinks it holds its words too (" + px(at2) + ")", shrank && b.holdsWords(words1, STILL_PX));
        KeptScrollReading headWords0 = b.scrollReading();
        quietly(() -> b.monthWithHead(HEAD_PX));
        double[] head1 = b.scroll();
        boolean headHeld1 = b.holdsWords(headWords0, STILL_PX);
        KeptScrollReading headWords1 = b.scrollReading();
        quietly(() -> b.monthWithHead(0));
        double[] head2 = b.scroll();
        boolean narrowed = at2 != null && head1 != null && near(head1[2], at2[2] - HEAD_PX, 1), widened = head1 != null && head2 != null && near(head2[2], at2[2], 1);
        check("fixture: a month makes the page's window " + (int) HEAD_PX + " px shorter (" + view(at2) + " px high, then " + view(head1)
                + "), the next gives it back (" + view(head2) + ")", narrowed && widened);
        check("a month that makes the page's window shorter holds its visible words (" + px(at2) + ", then " + px(head1) + ")", narrowed && headHeld1);
        check("...and a month that gives it back holds its words too (" + px(head2) + ")", widened && b.holdsWords(headWords1, STILL_PX));
        KeptScrollReading lateWords0 = b.scrollReading();
        quietly(() -> b.monthWithLateHead(HEAD_PX));
        double[] late1 = b.scroll();
        boolean lateHeld1 = b.holdsWords(lateWords0, STILL_PX);
        KeptScrollReading lateWords1 = b.scrollReading();
        quietly(() -> b.monthWithLateHead(0));
        double[] late2 = b.scroll();
        boolean lateNarrowed = head2 != null && late1 != null && near(late1[2], head2[2] - HEAD_PX, 1), lateWidened = late1 != null && late2 != null && near(late2[2], head2[2], 1);
        check("fixture: a month makes the page's window " + (int) HEAD_PX + " px shorter only a frame after its draw (" + view(head2) + " px high, then "
                + view(late1) + "), the next gives it back as late (" + view(late2) + ")", lateNarrowed && lateWidened);
        check("a month whose layout lands a frame late holds the words in view (" + px(head2) + ", then " + px(late1) + ")", lateNarrowed && lateHeld1);
        check("...and so does the month that gives the window back as late (" + px(late2) + ")", lateWidened && b.holdsWords(lateWords1, STILL_PX));
        for (FrameBench.Press how : FrameBench.Press.values()) {
            String words = words(how);
            b.scrollTo(SCROLLED);
            double[][] grip = new double[1][];
            quietly(() -> grip[0] = b.redrawPressedLate(HEAD_PX, how));
            boolean took = grip[0][3] == 1 && grip[0][4] == grip[0][5] && head2 != null && near(grip[0][2], head2[2] - HEAD_PX, 1);
            check("fixture: the page's thumb is pressed (" + words + ") after a redraw's first frame, and its window is then " + (int) HEAD_PX
                    + " px shorter (" + String.format("%.1f px high, its content %.1f, then %.1f", grip[0][2], grip[0][4], grip[0][5]) + ")", took);
            check("a thumb pressed and not yet dragged is not moved under the hand as the layout lands late (" + words + ": value "
                    + String.format("%.4f, then %.4f", grip[0][0], grip[0][1]) + ")", took && grip[0][0] == grip[0][1]);
            quietly(() -> b.monthWithLateHead(0));
        }
        double worstCome = 0, worstGo = 0;
        double[] come = null, go = null, stood = null, stayed = null;
        boolean raised = true;
        for (int i = 0; i < TOAST_PLACES; i++) {
            double down = SCROLLED + i * TOAST_STEP;
            double[][][] toast = new double[1][][];
            quietly(() -> toast[0] = b.toastComesAndGoes(down));
            double[][] at = toast[0];
            raised &= at != null && at[0] != null && at[1] != null && at[2] != null && near(at[0][0], down, SCROLL_PX)
                    && at[1][1] > at[0][1] + HEAD_PX && near(at[2][1], at[0][1], 1);
            if (!raised) break;
            if (come == null || Math.abs(at[1][0] - at[0][0]) > worstCome) { worstCome = Math.abs(at[1][0] - at[0][0]); stood = at[0]; come = at[1]; }
            if (go == null || Math.abs(at[2][0] - at[1][0]) > worstGo) { worstGo = Math.abs(at[2][0] - at[1][0]); stayed = at[1]; go = at[2]; }
        }
        check("fixture: at " + TOAST_PLACES + " places down the page a toast comes and its timer is run to its end, with no month and no redraw, and the page's foot gives its corner up and takes it back ("
                + run(stood) + " px to scroll, then " + run(come) + ", then " + run(go) + ")", raised);
        check("a toast that comes keeps the page's place to the pixel (the furthest of them " + at(stood) + ", then " + at(come) + ")", raised && worstCome <= TOAST_PX);
        check("...and a toast that leaves keeps it too (the furthest of them " + at(stayed) + ", then " + at(go) + ")", raised && worstGo <= TOAST_PX);
        for (FrameBench.Taken when : FrameBench.Taken.values()) {
            for (FrameBench.Press how : when == FrameBench.Taken.AFTER ? FrameBench.Press.values() : when == FrameBench.Taken.BEFORE
                    ? new FrameBench.Press[] {FrameBench.Press.PRIMARY, FrameBench.Press.SECONDARY, FrameBench.Press.FLAG}
                    : new FrameBench.Press[] {FrameBench.Press.SECONDARY, null}) {
                String words = (how == null ? "the page scrolled on" : "the thumb pressed " + words(how))
                        + (when == FrameBench.Taken.BEFORE ? ", then the toast leaves" : when == FrameBench.Taken.AFTER ? " in the frame the toast's foot goes" : " and the toast leaves, in a redraw's first frame");
                double[][] hand = new double[1][];
                quietly(() -> hand[0] = b.toastLeavesTaken(SCROLLED, HEAD_PX, how, when));
                double[] at = hand[0];
                boolean took = at[3] == 1 && at[5] < at[4] - HEAD_PX && at[5] == at[6] && head2 != null && near(at[2], head2[2] - HEAD_PX, 1);
                check("fixture: " + words + "; the foot goes and then the window is " + (int) HEAD_PX + " px shorter ("
                        + String.format("content %.1f, %.1f, then %.1f, window %.1f px", at[4], at[5], at[6], at[2]) + ")", took);
                check("...and a toast's hold never puts back a place that is the player's (value " + String.format("%.4f, then %.4f", at[0], at[1]) + ")",
                        took && at[0] == at[1]);
            }
        }
        b.scrollTo(SCROLLED);
        double[][][] lost = new double[1][][];
        quietly(() -> lost[0] = b.monthAfterLostPress(HEAD_PX));
        double[] lost0 = lost[0][0], lost1 = lost[0][1];
        boolean dropped = lost[0][2][0] == 1 && lost[0][2][1] >= 1 && lost0 != null && lost1 != null && near(lost1[2], lost0[2] - HEAD_PX, 1);
        check("fixture: the thumb is pressed, the window loses its focus before the release, and Space plays " + (int) lost[0][2][1]
                + " of the clock's months, the window " + (int) HEAD_PX + " px shorter (" + view(lost0) + " px high, then " + view(lost1) + ")", dropped);
        check("a press whose release is lost does not stop the month keeping the place (" + px(lost0) + ", then " + px(lost1) + ")",
                dropped && near(lost1[0], lost0[0], STILL_PX));
        // UX20: People (mockup 1) is a page about 680 px shorter, its run 311 px at this window, so the player's own place is
        // half the kept one (120 px, not 360 px past its foot): a place of theirs, not the foot the foot rule carries along.
        b.scrollTo(SCROLLED / 2);
        double[] moved = b.scroll();
        quietly(() -> b.month());
        quietly(() -> b.month());
        double[] later = b.scroll();
        check("a scroll the player makes between months is theirs: " + px(moved) + ", " + px(later) + " two months on",
                moved != null && later != null && near(moved[0], SCROLLED / 2, SCROLL_PX) && near(later[0], moved[0], STILL_PX));
        b.scrollTo(Double.MAX_VALUE);
        double[] foot0 = b.scroll();
        FrameBench.WordBand footWords = b.wordsAtTop();
        quietly(() -> b.monthGrowing(FOOT_GROW_PX));
        double[] foot1 = b.scroll();
        check("fixture: the month made the page at its foot taller, by FOOT_GROW_PX against what the city's own month changed (its run " + run(foot0) + ", then " + run(foot1) + ")",
                foot0 != null && foot1 != null && foot1[1] > foot0[1] + STILL_PX);
        footFollows(b, "a page at its foot as a month grows it", foot0, footWords, foot1);
        quietly(() -> b.monthGrowing(0));
        b.scrollTo(Double.MAX_VALUE);
        double[] lateFoot0 = b.scroll();
        FrameBench.WordBand lateWords = b.wordsAtTop();
        quietly(() -> b.monthGrowingLate(FOOT_GROW_PX));
        double[] lateFoot1 = b.scroll();
        footFollows(b, "...and when the month grows it a frame after its draw", lateFoot0, lateWords, lateFoot1);
        quietly(() -> b.monthGrowingLate(0));
        b.scrollTo(0);
        quietly(() -> b.monthGrowing(GROW_PX));
        double[] top1 = b.scroll();
        check("...and a page at its top stays at its top (" + px(top1) + ")", top1 != null && top1[0] < STILL_PX);
        quietly(() -> b.monthGrowing(0));
        FrameBench.ReorderHold reordered = b.descendantReorder();
        check("a native Frame's 1112 px page reorders a 128 px descendant by 96 px with content/window/month fixed", reordered.fixed());
        check("the same unique clip-visible word holds after actual Scene pulses, within 0.5 px (" + reordered.words() + ")",
                reordered.visible() && reordered.held());
        check("the native reorder runs PRE/layout/POST in order and restores the original content and scroll",
                reordered.ordered() && reordered.restored());
        b.open("ground", null, null);
        b.narrow(population, true);

        // The panel's page stands beside the toasts, not under them (UX9): its foot gives nothing up, and its place does not move.
        b.rail("population");
        b.scrollTo(SCROLLED);
        double[][][] aside = new double[1][][];
        quietly(() -> aside[0] = b.toastComesAndGoes(SCROLLED));
        double[][] by = aside[0];
        check("fixture: People in the panel (" + b.mode() + "), " + (by == null ? "no toast" : px(by[0]) + " down of " + run(by[0])), "panel".equals(b.mode())
                && by != null && by[0] != null && near(by[0][0], SCROLLED, SCROLL_PX));
        check("a toast beside the panel leaves its page as it was: its place, its length and its window (" + (by == null ? "none" : px(by[1]) + " of " + run(by[1]) + " in " + view(by[1])) + ")",
                by != null && by[1] != null && by[2] != null && by[1][0] == by[0][0] && by[1][1] == by[0][1] && by[1][2] == by[0][2] && by[2][0] == by[0][0]);
        b.open("ground", null, null);

        alertRow(g, b, win, railRight, stripFoot);

        fittingBoundary(b);

        b.shut();
    }

    /** The months section 14 watches the row through. */
    static final int ROW_MONTHS = 6;

    /** The months section 14 may wait for one that changes no alert, past the first ROW_MONTHS. */
    static final int ROW_WAIT = 18;

    /** Kinds that hold for as long as the fixture's city is drawn, beside LAND: enough to fold the row. */
    static final List<Alerts.Kind> MORE = List.of(Alerts.Kind.TREASURY, Alerts.Kind.POWER, Alerts.Kind.WATER, Alerts.Kind.DEAD, Alerts.Kind.CRIME,
            Alerts.Kind.CELLS, Alerts.Kind.FOOD, Alerts.Kind.HOMES, Alerts.Kind.OVERTIME, Alerts.Kind.WEALTH);

    static List<String> kinds(List<String> marks) {
        return marks.stream().map(s -> s.substring(0, s.indexOf(' '))).toList();
    }

    static void alertRow(Game g, FrameBench b, double[] win, double railRight, double stripFoot) throws Exception {
        out.println("--- 14. the alert row: its marks under the strip, kept, hovered, opened, put away and folded ---");
        // Ground with none of it free holds through months of its own: the row has a mark to watch.
        quietly(() -> b.change(() -> AlertsCheck.cause(g, Alerts.Kind.LAND)));
        List<String> say = b.marksSay();
        check("fixture: a city with no ground free has a red mark for it (" + say + ")", say.stream().anyMatch(s -> s.startsWith("LAND bad ")));
        List<double[]> boxes = b.markBoxes();
        boolean inRow = !boxes.isEmpty();
        for (double[] m : boxes) {
            inRow &= m != null && m[2] >= FrameBench.markWidth() - PX && near(m[3], FrameBench.markSide(), PX) && near(m[1], stripFoot + FrameBench.rowTop(), PX);
        }
        check("the marks are " + (int) FrameBench.markSide() + " px tall and at least " + (int) FrameBench.markWidth() + " wide, in a row under the strip, the first beside the rail (" + (boxes.isEmpty() ? "none" : box(boxes.get(0))) + ")",
                inRow && near(boxes.get(0)[0], railRight + FrameBench.rowLeft(), PX));
        int firstWarns = say.size();
        for (int i = say.size() - 1; i >= 0; i--) if (say.get(i).contains(" warns ")) firstWarns = i;
        final int cut = firstWarns;
        check("the red marks are before the amber ones (" + say + ")", say.subList(0, cut).stream().allMatch(s -> s.contains(" bad ")) && say.subList(cut, say.size()).stream().allMatch(s -> s.contains(" warns ")));

        List<String> look = b.markLook();
        b.redraw();
        check("an unchanged redraw leaves every mark and all it holds as they were", look.equals(b.markLook()) && !look.isEmpty());
        int still = 0, moved = 0, lost = 0;
        for (int m = 0; m < ROW_MONTHS || (still == 0 && m < ROW_MONTHS + ROW_WAIT); m++) {
            List<String> said = b.marksSay(), chipSaid = b.chipSays();
            List<javafx.scene.Node> nodes = b.marks();
            List<String> before = b.markLook();
            month(b);
            List<String> nowSays = b.marksSay();
            List<javafx.scene.Node> after = b.marks();
            // Every red that stands before and after the month is the same node (a scope a kind, never a place in the row).
            for (String kind : kinds(said)) {
                int was = kinds(said).indexOf(kind), now = kinds(nowSays).indexOf(kind);
                if (now >= 0 && after.get(now) != nodes.get(was)) lost++;
            }
            if (!said.equals(nowSays) || !chipSaid.equals(b.chipSays())) continue;
            still++;
            if (!nodes.equals(after) || !before.equals(b.markLook())) moved++;
        }
        check("a month that changes no alert changes no node of the row (the marks and the chip): the same nodes, their look and their place; a figure's words are the month's (" + still + " such months, " + moved + " moved)", still > 0 && moved == 0);
        check("...and a mark that stays keeps its node through months that change others (" + lost + " lost it)", lost == 0);
        // The months may have taken the ground's alert back (it is a mark while it is red, in the chip while it is amber, gone when it clears): cause it again for the clicks.
        quietly(() -> b.change(() -> AlertsCheck.cause(g, Alerts.Kind.LAND)));
        check("fixture: the ground's alert is a red mark again for the clicks (" + b.marksSay() + ")", kinds(b.marksSay()).contains("LAND"));

        out.println("  click, the card in place, and right");
        b.mark(Alerts.Kind.LAND, true);
        List<String> tip = b.tipWords();
        check("a click on a mark opens its card in place, on the map: its title, its line, since when, the page and Dismiss (" + tip + ")",
                tip != null && tip.size() >= 5 && tip.stream().anyMatch(s -> s.startsWith("Open since")) && tip.contains("Dismiss") && "ground".equals(b.mode())
                        && b.cardKind() == Alerts.Kind.LAND);
        double[] card = b.tipBox();
        check("...inside the window under the row (" + box(card) + ")",
                card != null && card[0] >= railRight - PX && card[0] + card[2] <= win[0] + PX && card[1] >= stripFoot + FrameBench.rowTop() + FrameBench.markSide() - PX);
        b.redraw();
        check("...a redraw leaves it out with the same words", tip != null && tip.equals(b.tipWords()));
        b.mark(Alerts.Kind.LAND, true);
        check("...a second click puts it away", b.tipWords() == null && b.cardKind() == null);
        b.mark(Alerts.Kind.LAND, true);
        b.key(KeyCode.ESCAPE);
        check("...Esc puts it away and the map stays (" + b.mode() + ")", b.tipWords() == null && "ground".equals(b.mode()));
        b.mark(Alerts.Kind.LAND, true);
        b.pressMap();
        check("...a press on the map puts it away", b.tipWords() == null && b.cardKind() == null);
        int open = b.openAlerts();
        b.mark(Alerts.Kind.LAND, false);
        List<List<String>> toasts = b.toasts();
        check("the right click puts the mark away at once (" + open + " open, then " + b.openAlerts() + ") and stays on the map",
                !kinds(b.marksSay()).contains("LAND") && b.openAlerts() == open - 1 && "ground".equals(b.mode()));
        List<String> toast = toasts.isEmpty() ? List.of() : toasts.get(toasts.size() - 1);
        check("...with a short toast that says so and takes it back (" + toast + ")",
                toast.stream().anyMatch(s -> s.startsWith("Dismissed · ")) && toast.contains("Undo") && toast.stream().noneMatch(s -> s.contains("[!]")));
        b.undoToast();
        check("...Undo puts the mark back and takes the toast away", kinds(b.marksSay()).contains("LAND")
                && b.toasts().stream().noneMatch(t -> t.contains("Undo")));

        b.mark(Alerts.Kind.LAND, true);
        check("the card's title opens the alert's own view", b.pressCard(""));
        double[] sheet = b.sheetBox();
        List<String> crumbs = b.crumbs(), page = b.pageWords();
        check("...in the panel beside the rail, " + (int) FrameBench.panelWidth() + " px, the map in view (" + b.mode() + ", " + box(sheet) + ")",
                "panel".equals(b.mode()) && sheet != null && near(sheet[2], FrameBench.panelWidth(), PX) && !b.dimmed());
        check("...at Alerts > its title (" + crumbs + ")", crumbs.size() == 2 && "Alerts".equals(crumbs.get(0)) && !crumbs.get(1).isEmpty());
        check("...with what is happening, its two years, what to do and how to put it away", page.contains("WHAT IS HAPPENING") && page.contains("WHAT TO DO")
                && page.contains("THE LAST TWO YEARS") && page.contains("Dismiss until it worsens"));
        double[] first = b.markBoxes().get(0);
        check("...the row stands beside the panel (" + box(first) + ")", first != null && near(first[0], railRight + FrameBench.panelWidth() + FrameBench.rowLeft(), PX));
        b.pageButton("Dismiss until it worsens");
        check("...its own button puts it away too", !kinds(b.marksSay()).contains("LAND"));
        b.key(KeyCode.ESCAPE);
        check("Esc steps up to the list (" + b.crumbs() + ")", List.of("Alerts").equals(b.crumbs()) && "panel".equals(b.mode()));
        b.pageButton(b.pageWords().stream().filter(s -> s.startsWith("Dismissed")).findFirst().orElse("Dismissed"));
        check("...where the one put away is listed with when it is back (" + b.crumbs() + ")", b.pageWords().stream().anyMatch(s -> s.startsWith(crumbs.get(1))) && b.pageWords().stream().anyMatch(s -> s.contains("The alert returns ")
                && s.contains(CityCalendar.format(g.getMonth() + Alerts.RETURN_MONTHS))));
        b.key(KeyCode.ESCAPE);
        b.key(KeyCode.ESCAPE);
        check("...and Esc twice, the dismissed and then the list, puts the panel away (" + b.mode() + ")", "ground".equals(b.mode()));

        out.println("  eight, then the rest");
        quietly(() -> b.change(() -> {
            for (Alerts.Kind k : MORE) AlertsCheck.cause(g, k);
        }));
        int all = b.openAlerts();
        List<String> marks = b.marksSay();
        List<String> chip = b.chipSays();
        check("fixture: more alerts than the old row showed (" + all + " open)", all > Alerts.SHOWN);
        check("every red is a mark and the ambers are one chip, no +N (" + marks.size() + " marks, " + chip.size() + " ambers, " + b.marks().size() + " in the row)",
                marks.size() + chip.size() == all && b.marks().size() == marks.size() + (chip.isEmpty() ? 0 : 1));
        if (!chip.isEmpty()) {
            b.chipMark();
            long dismiss = b.pageWords().stream().filter("×"::equals).count();   // UX23: a row has a cross that dismisses, no chip of words
            check("the chip opens Alerts on its watch list in the panel (" + dismiss + " rows of " + chip.size() + " ambers)", "panel".equals(b.mode()) && dismiss == chip.size());
        }
        b.rail("finances");
        b.pathButton("Wide");   // UX11: Finances opens in the panel
        double[] path = b.pathBox();
        boolean inPath = path != null && !b.markBoxes().isEmpty();
        double lastRight = 0;
        for (double[] m : b.markBoxes()) {
            inPath &= m != null && near(m[3], FrameBench.wideMarkSide(), PX) && m[1] >= path[1] - PX && m[1] + m[3] <= path[1] + path[3] + PX && m[0] + m[2] <= path[0] + path[2] + PX;
            if (m != null) lastRight = Math.max(lastRight, m[0] + m[2]);
        }
        check("a wide page has the row in its path line, " + (int) FrameBench.wideMarkSide() + " px tall marks short of the line's buttons (to " + (int) lastRight + ")",
                "wide".equals(b.mode()) && inPath);
        b.open("main-menu", null, null);
        check("the game menu has no row", b.markBoxes().stream().allMatch(m -> m == null));
        b.open("ground", null, null);

        out.println("--- 15. a page has arrived only once its work is back (Arrival, REV-SSP1 2) ---");
        FrameBench.WorkHeld held = b.workHeld(HELD_MS, HELD_MOST_MS, HELD_LIMIT_MS, (make, told, done) ->
                GlobePicture.prepare("arrival-check", told, () -> false, tell -> { make.run(); tell.run(); }, done));   // a making without the Earth
        waited("a worker's job waiting " + HELD_MS + " ms (its thread WAITING, as EarthData's read) holds the wait past its old " + HELD_MOST_MS
                + " ms until its reply", held.held());
        waited("a job whose reply, queued behind a busy FX thread, hands in a second job holds the wait until the second's reply", held.chained());
        waited("a planet's picture whose maker pauses once done, its reply behind a look queued on a busy FX thread and handing in a job, holds"
                + " the wait until that job's reply", held.pictured());
        check("a job that never comes back fails the wait at its limit, saying so (" + held.failed() + ")",
                held.failed() != null && held.failed().contains("did not arrive in " + HELD_LIMIT_MS + " ms") && held.failed().contains(" of the interface's workers"));
        // SCT1: a toast's timer plays for its whole stay, and a page with one up read as moving until the wait's old length ran out.
        long[] timer = b.toastMoving(FrameBench.ARRIVE_MS);
        String counted = timer == null ? "no notice" : timer[0] + " playing; counted " + timer[1] + " on the stack, " + timer[2] + " off it, " + timer[3] + " near its fade";
        check("fixture: the city has a notice whose toast is raised, its timer playing (" + counted + ")", timer != null && timer[0] >= 1);
        check("a toast in its hold, its fade more than the wait's " + FrameBench.ARRIVE_MS + " ms off, is not counted as moving the page, on the stack or"
                + " pushed off it (" + counted + ")", timer != null && timer[1] == timer[0] - 1 && timer[2] == timer[0] - 1);
        check("...and one within the wait of its fade is, as every other animation is (" + counted + ")", timer != null && timer[3] == timer[0]);
    }

    /**
     * Section 15's two lines for one of Arrival's waits: the page's word as it ended, put there only by the work's last reply, and that
     * reply's tick before the wait's end. Order, not the clock: the early arrival came before the reply, and a clock's figure is
     * Timing's (TimingCheck 6), so the ms are said and not compared.
     */
    static void waited(String what, FrameBench.Wait w) {
        check(what + ": the page read as the wait ended, after " + w.ms() + " ms, has the work's word, not the one before (" + w.word() + ")",
                "after".equals(w.word()));
        check("...and the work's last reply ran before the wait ended (the reply at tick " + w.replied() + ", the end at " + w.arrived() + ")",
                w.replied() > 0 && w.replied() < w.arrived());
    }

    /** Section 15's job: how long it waits (ms), the wait's old length under it, and the limit its never-ending one is held to (over twice the chained jobs' 1,800 ms). */
    static final int HELD_MS = 1_000, HELD_MOST_MS = 300, HELD_LIMIT_MS = 5_000;

    /** A bench step whose own report is kept out of the check's. */
    interface Step { void run() throws Exception; }

    static void quietly(Step step) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            step.run();
        } finally {
            System.setOut(real);
        }
    }

    static String px(double[] at) { return at == null ? "none" : String.format("%.1f px", at[0]); }

    /** How the thumb is taken hold of, in the labels' words. */
    static String words(FrameBench.Press how) {
        return switch (how) {
            case PRIMARY -> "with the first button";
            case SECONDARY -> "with the second button";
            case FLAG -> "its press unheard";
            case CLICK -> "and let go at once";
        };
    }

    static String at(double[] at) { return at == null ? "none" : String.format("%.3f px", at[0]); }

    static String run(double[] at) { return at == null ? "none" : String.format("%.1f", at[1]); }

    static String view(double[] at) { return at == null ? "none" : String.format("%.1f", at[2]); }
}
