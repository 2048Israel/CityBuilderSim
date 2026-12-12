package ham.citybuildersim;

import java.util.List;

/**
 * The demo's cap: in the demo build the clock stops at January 1950, fifty years after every city's
 * founding, and the closing screen says so; the paid build has no cap. No JavaFX: ui.DemoEndScreen draws
 * the closing screen and writes none of its words, and Game.ourMonth and the window's clock ask stops().
 *
 * WHY THIS EXISTS. Jerus, 2026-12-11, from the desk chat: Early Access launches in late January 2027,
 * "yes i think late january and then cap the demo", the cap year 1950 his own suggestion. Until then the
 * free demo was the whole game, and the launch note (LN2) already told players it would stop at 1950.
 *
 * THE SWITCH IS IN THE BUILD. The game checks no Steam licence, so the cap cannot ask Steam whether the
 * player bought it. The demo build carries a marker inside its jar (MARKER_PATH), which only
 * "Build EXE.bat demo" puts there (docs/steam/demo.md); the paid build, every Maven build and every
 * harness's classpath have none. ★ Inside the jar and not a -D line in the exe's .cfg beside it: a line
 * of text a player can open is one deletion from the full game. CityBuilderSim.main reads it, and
 * nothing else does: no harness, bench, LongPlaytest or the 80 runs as the demo unless it sets the
 * switch itself (demoBuild(boolean), package-private, DemoCapCheck's alone).
 *
 * NOTHING SAVED. The cap is the build's, never the city's: a city saved at the cap in the demo loads in
 * the paid build and plays on, and the two share the exe's name and %APPDATA%\CityBuilderSim.
 */
public final class DemoCap {

    private DemoCap() { }

    /** The year the demo's clock stops in (Jerus, 2026-12-11): every city starts in January 1900, so fifty years. */
    public static final int CAP_YEAR = 1950;

    /** The month the demo's clock stops at: the game's month index of January CAP_YEAR (601), the first month it never plays. */
    public static final int CAP_MONTH = (CAP_YEAR - CityCalendar.EPOCH_YEAR) * 12 + 1;

    /** The full game's Steam app (Jerus, 2026-11-05). */
    public static final int STEAM_APP = 5571850;

    /** The full game's store page, which the closing screen opens; no harness opens it (DemoEndScreen.open). */
    public static final String STORE_ADDRESS = "https://store.steampowered.com/app/" + STEAM_APP;

    /** The marker the demo build's jar carries, a resource path; "Build EXE.bat demo" adds it, and nothing else in the tree names a file there. */
    public static final String MARKER_PATH = "ham/citybuildersim/demo-build";

    /** Whether this JVM runs as the demo build: set by CityBuilderSim.main from its jar, or by DemoCapCheck. */
    private static volatile boolean demoBuild;

    /** Whether this is a player's game: CityBuilderSim.main's alone, so only a player's window opens the store. */
    private static volatile boolean playersGame;

    /** A player's game: marked so, and the demo build if its jar carries the marker. CityBuilderSim.main's alone. */
    static void playersGame() {
        playersGame = true;
        demoBuild = marked(DemoCap.class.getClassLoader());
    }

    /** The player's-game flag alone, set and cleared by a harness; package-private, DemoCapCheck's alone (its browser counted, never a real one). */
    static void asPlayersGame(boolean on) {
        playersGame = on;
    }

    /** Whether this JVM is a player's game. */
    public static boolean isPlayersGame() {
        return playersGame;
    }

    /** Whether the jar (or folder) this loader reads carries the demo's marker. */
    static boolean marked(ClassLoader loader) {
        return loader != null && loader.getResource(MARKER_PATH) != null;
    }

    /** The switch set by a harness; package-private, DemoCapCheck's alone. */
    static void demoBuild(boolean on) {
        demoBuild = on;
    }

    /** Whether this JVM runs as the demo build. */
    public static boolean isDemoBuild() {
        return demoBuild;
    }

    /** Whether the clock stops at this month: the demo build, and the month at the cap or past it (a city an older demo played on). */
    public static boolean stops(int month) {
        return demoBuild && month >= CAP_MONTH;
    }

    /* ----- the words, the closing screen's and the clock's ----- */

    /** The line under the clock while it is held at the cap, and the play button's tip there. */
    public static String clockWords() {
        return "The demo stops at " + CityCalendar.format(CAP_MONTH);
    }

    /** The closing screen's heading. */
    public static String title() {
        return "The demo ends at " + CityCalendar.format(CAP_MONTH);
    }

    /**
     * The closing screen's paragraphs, in order: the city's fifty years and the demo stopping, the save
     * carrying over to the full game (LaunchNote's words), and what stays open. A city past the cap (one an
     * older demo played on) is told its own date.
     */
    public static List<String> paragraphs(String city, int month) {
        String who = city == null || city.isBlank() ? "Your city" : city;
        String years = month <= CAP_MONTH
                ? who + " has had its fifty years, " + CityCalendar.format(1) + " to " + CityCalendar.format(CAP_MONTH) + ", and the free demo stops here."
                : who + " is in " + CityCalendar.format(month) + ", past " + CityCalendar.format(CAP_MONTH) + ", where the free demo stops.";
        return List.of(
                years,
                "Continue this city in the full game: your save carries over. Save it, buy " + GameVersion.NAME + ", and load it there.",
                "Every screen and the history stay open to read; only the months have stopped. A new city plays its own fifty years.");
    }

    /** The store's line under the paragraphs: where the button goes, in words. */
    public static String storeLine() {
        return GameVersion.NAME + " on Steam: " + STORE_ADDRESS.replaceFirst("^https://", "");
    }

    /* ----- the city's fifty years, the closing screen's table ----- */

    /** One row of the table: what it is, at the founding and now, and whether it is money (thousands, the model's unit) or people. */
    public record Row(String what, double then, double now, boolean money) { }

    /** The table's rows, from the city's history: its first entry and its last. Rows the history does not hold are left out. */
    public static List<Row> fiftyYears(HistorySave h) {
        if (h == null) return List.of();
        List<Row> out = new java.util.ArrayList<>();
        add(out, h, "population", "People", false);
        add(out, h, "jobs", "Jobs", false);
        add(out, h, "gdp", "Output a month", true);
        add(out, h, "cash", "Treasury", true);
        return List.copyOf(out);
    }

    /** The table's columns' heads: the founding's date and the city's own (the cap's, unless an older demo played past it). */
    public static List<String> columns(int month) {
        return List.of(CityCalendar.format(1), CityCalendar.format(month));
    }

    private static void add(List<Row> out, HistorySave h, String series, String what, boolean money) {
        double[] s = h.aligned(series);
        double then = Double.NaN, now = Double.NaN;
        for (double v : s) if (!Double.isNaN(v)) { then = v; break; }
        for (int i = s.length - 1; i >= 0; i--) if (!Double.isNaN(s[i])) { now = s[i]; break; }
        if (!Double.isNaN(then) && !Double.isNaN(now)) out.add(new Row(what, then, now, money));
    }

    /** For "Build EXE.bat": prints "demo" when the jar it runs from carries the marker, else "full". */
    public static void main(String[] args) {
        System.out.println(marked(DemoCap.class.getClassLoader()) ? "demo" : "full");
    }
}
