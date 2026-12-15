package ham.citybuildersim;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * How the player likes the window, kept between runs.
 *
 * WHY THIS IS NOT IN THE SAVE FILE. Graphs and reports live in DataSave, which
 * is right for them - they are settings ABOUT a city and a different city can
 * reasonably want different ones. Whether the game runs full screen is a fact
 * about the monitor it is running on, and filing it per city would mean loading
 * slot 3 changed the shape of the window. So it lives beside the saves rather
 * than inside one, and every city on this machine shares it.
 *
 * WHY NOT java.util.prefs. That would work and takes about four lines, but on
 * Windows it writes into the registry, where a player cannot find it, cannot
 * back it up with the rest of the game folder, and cannot delete it when it
 * goes wrong. Everything else this game keeps is a JSON file in one folder, and
 * a settings file nobody can locate is a support problem waiting to happen.
 *
 * NOTHING HERE IS LOAD-BEARING. A missing, empty or corrupt file is not an
 * error - it is a player who has never changed a setting, and the defaults are
 * the answer. That is why every method swallows and logs rather than throwing:
 * a game that will not start because it could not read a preference is a worse
 * game than one that starts windowed.
 *
 * @author Jerus
 */
    public final class GamePrefs {

    public static final String FILE = "settings.json";

    /**
     * Full screen by default.
     *
     * Jerus: "when you play the game its full scren, like not top white bar
     * with game name and not bottom windows bar." A city builder is a screen
     * you sit in front of for an hour, and the title bar and taskbar are two
     * strips of somebody else's chrome around it. F11 gets you out.
     */
    private boolean fullScreen = true;

    public boolean isFullScreen()            { return fullScreen; }
    public void setFullScreen(boolean value) { this.fullScreen = value; }

    /**
     * Which of the two the city panel is showing.
     *
     * Jerus: "i think you can switch from summary and dashboard, like at a
     * switch, so uh both?" - so it is a preference rather than a mode the game
     * decides, and it belongs here rather than in a save: it is how the player
     * likes to read, not something true about a particular city.
     *
     * DASHBOARD BY DEFAULT, because that is what the panel already was and a
     * setting should not change what an existing player sees the first time
     * they launch after it lands.
     */
    private boolean panelDashboard = true;

    public boolean isPanelDashboard()            { return panelDashboard; }
    public void setPanelDashboard(boolean value) { this.panelDashboard = value; }

    /**
     * Whether the clock stops itself when something worth seeing happens.
     *
     * OFF BY DEFAULT. It shipped on, for one afternoon, on the argument that at
     * ten times speed an event is half a second of screen time and would go
     * unseen. Jerus, having played it: "have it so that the defualt is that the
     * game doesnt auto pause."
     *
     * He is right, and the argument was backwards. A clock that stops itself is
     * a clock the player did not ask to stop, and the first thing anyone does
     * with a new clock is run time forward to see what happens - being halted
     * nine times on the way reads as the game being broken, not as the game
     * being helpful. The notices are already there for anyone who wants to
     * know, and they wait rather than interrupt.
     *
     * Still a setting, because the argument for it is real once a player knows
     * what they are watching for and is crossing centuries at 10x.
     *
     * A field absent from an older settings.json takes this default, which is
     * what carries the change to anyone who has not touched the switch.
     */
    private boolean pauseOnEvents = false;

    public boolean isPauseOnEvents()            { return pauseOnEvents; }
    public void setPauseOnEvents(boolean value) { this.pauseOnEvents = value; }

    /*
     * THE WORLD THE NEXT CITY IS FOUNDED INTO was a preference here, shown on
     * Settings, until 0.7.10 - "worldInflation". It is chosen on the founding
     * screen now, with the city's name and its money, which is the only moment
     * it ever acted (see WorldEconomy.setMeanInflation()), so the field is
     * gone rather than kept: a choice made each time a city is founded is not
     * a preference about the window. An older settings.json still carries the
     * key; Gson ignores a key the class does not have, and the next save of
     * the file drops it.
     */

    /**
     * The two small charts pinned at the top of the Reports page, by series
     * name - the name HistorySave and the page's own list know a line by.
     *
     * Jerus, 2026-09-23: "there are two graphs always displayed on the graph
     * rail, the real gdp yearly figure, and the other is the population", and
     * then "pinnable defaults, but not fixed". So they default to those two
     * and the player can swap either for any line the page draws.
     *
     * A PREFERENCE, NOT A SAVED FIGURE, for fullScreen's reason: which two
     * lines a player likes to keep in view is how they read, not a fact about
     * slot 3, and it follows them from city to city. Never in the save.
     *
     * A name the page no longer knows - a series renamed or removed since the
     * file was written - is the page's to catch, and it falls back to these
     * defaults (HistoryScreen.pinned()); a missing or blank one is caught here.
     */
    public static final String DEFAULT_PINNED_LEFT = "realGdp";

    /** ...and the right-hand one, the population. */
    public static final String DEFAULT_PINNED_RIGHT = "population";

    private String pinnedLeft = DEFAULT_PINNED_LEFT;
    private String pinnedRight = DEFAULT_PINNED_RIGHT;

    public String getPinnedLeft() {
        return pinnedLeft == null || pinnedLeft.isBlank() ? DEFAULT_PINNED_LEFT : pinnedLeft;
    }
    public String getPinnedRight() {
        return pinnedRight == null || pinnedRight.isBlank() ? DEFAULT_PINNED_RIGHT : pinnedRight;
    }
    public void setPinnedLeft(String key)  { this.pinnedLeft = key; }
    public void setPinnedRight(String key) { this.pinnedRight = key; }

    /**
     * Whether the construction panel is open over the stage or folded to its
     * tab (0.7.24). FOLDED BY DEFAULT, as the brief set it: the stage gets
     * the width, and the tab still says how many sites are running. An
     * older settings.json has no key for it and opens folded.
     */
    private boolean constructionOpen = false;

    public boolean isConstructionOpen()            { return constructionOpen; }
    public void setConstructionOpen(boolean value) { this.constructionOpen = value; }

    /**
     * Whether Haulage's trucks are drawn on the map's roads at the near view
     * (0.8.8, batch FR5). Jerus, 2026-10-12: "for drawn trucks yes just only
     * when zoomed in, and a toggle in settings with defualt on". ON BY
     * DEFAULT, and an older settings.json, which has no key for it, reads
     * on: Gson keeps the field's initial value for a missing key. How the
     * player likes the map drawn, not something true about a city, so it is
     * kept here and never in a save.
     */
    private boolean trucksOnMap = true;

    public boolean isTrucksOnMap()            { return trucksOnMap; }
    public void setTrucksOnMap(boolean value) { this.trucksOnMap = value; }

    /**
     * Whether the expanded map on the real Earth writes the nations on it: a dot at each nation's largest place by its output, its name and figures
     * where they fit, and the card a click opens (WN2; Jerus: "a toggle on the map ui"). ON BY DEFAULT; an older settings.json has no key and reads
     * on. How the player likes the map drawn, so kept here and never in a save.
     */
    private boolean nationsOnMap = true;

    public boolean isNationsOnMap()            { return nationsOnMap; }
    public void setNationsOnMap(boolean value) { this.nationsOnMap = value; }

    /**
     * Whether the map draws the deposits: at its far views (a view holding more tiles than MapFrame.NEAR_TILES_MOST, the scale bar's 2 km under
     * 75 px or so) an icon a deposit in its resource's colour with its mark (DepositMarks; LM1, Jerus, 2026-11-02: "that makes it super hard to find
     * resources"), and at the middle views the dots in and about the city's land and offers. ON BY DEFAULT; an older settings.json has no key and
     * reads on ... never in a save. How the player likes the map drawn, so kept here. Unlike Nations and Borders it is on every world, a generated one too.
     */
    private boolean resourcesOnMap = true;

    public boolean isResourcesOnMap()            { return resourcesOnMap; }
    public void setResourcesOnMap(boolean value) { this.resourcesOnMap = value; }

    /** Whether the map draws the nations' borders, dashed white - at the far views, and up close where one crosses the city's ground (WN2; Jerus: "a map button to ... toggle borders"). ON BY DEFAULT, kept here for the same reason. */
    private boolean bordersOnMap = true;

    public boolean isBordersOnMap()            { return bordersOnMap; }
    public void setBordersOnMap(boolean value) { this.bordersOnMap = value; }

    /**
     * Whether the map draws the city's trade as routes: on the Earth's globe a lane from the city toward each partner over D$0.3M a month at today's prices (TradeLanes.minLane(): TP1), the lanes
     * that go the same way shared, violet what the city sells and sand what it buys, the width by money; on a generated world's map the biggest
     * partners as arrows at the edge (WN3; Jerus: "dot and routes"). ON BY DEFAULT, like Nations and Borders; an older settings.json has no key
     * and reads on. Kept here for the same reason.
     */
    private boolean tradeRoutesOnMap = true;

    public boolean isTradeRoutesOnMap()            { return tradeRoutesOnMap; }
    public void setTradeRoutesOnMap(boolean value) { this.tradeRoutesOnMap = value; }

    /* ===================================================================
       THE SOUND (SND1)

       Jerus, 2026-12-11: "i just realized the game has no sounds". A master volume, the music's and the effects', each 0 to 100, and a
       mute over all three; ui.Sound plays at them. How the player likes to hear the game, not something true about a city, so kept here
       with full screen and never in a save; an older settings.json has none of the keys and reads the defaults, sound on. A figure
       outside 0 to 100 in a hand-edited file is read as the nearest end.
       =================================================================== */

    /** The master volume a first launch plays at, 0 to 100: the music and the effects are each a share of it. */
    public static final int DEFAULT_SOUND_MASTER = 80;

    /** The music's volume a first launch plays at, 0 to 100: low, under the game, as the brief asks. */
    public static final int DEFAULT_SOUND_MUSIC = 40;

    /** The effects' volume a first launch plays at, 0 to 100. */
    public static final int DEFAULT_SOUND_EFFECTS = 70;

    private boolean soundMuted = false;
    private int soundMaster = DEFAULT_SOUND_MASTER;
    private int soundMusic = DEFAULT_SOUND_MUSIC;
    private int soundEffects = DEFAULT_SOUND_EFFECTS;

    public boolean isSoundMuted()            { return soundMuted; }
    public void setSoundMuted(boolean value) { this.soundMuted = value; }
    public int getSoundMaster()              { return volume(soundMaster); }
    public void setSoundMaster(int value)    { this.soundMaster = volume(value); }
    public int getSoundMusic()               { return volume(soundMusic); }
    public void setSoundMusic(int value)     { this.soundMusic = volume(value); }
    public int getSoundEffects()             { return volume(soundEffects); }
    public void setSoundEffects(int value)   { this.soundEffects = volume(value); }

    /** A volume held to 0 to 100. */
    static int volume(int v) { return Math.max(0, Math.min(100, v)); }

    /* ===================================================================
       THE BOTTOM CONSOLE (UX14)
       =================================================================== */

    /** The console's two wings, each chosen independently of the city on show. */
    public enum ConsoleWing { QUICK_BUILD, DEBT, GAUGES, LENSES }

    /** The figures a player can keep on either wing. Cash already stands in the strip. */
    public enum ConsoleFigure { DEBT_TO_GDP, OWED, RATING, NEXT_DUE, YOUR_RATE, INFLATION, UNEMPLOYMENT, BUDGET, POLICY_RATE }

    private String consoleLeft = ConsoleWing.QUICK_BUILD.name();
    private String consoleRight = ConsoleWing.DEBT.name();
    private List<String> consoleLeftFigures;
    private List<String> consoleRightFigures;

    /** A wing's initial figures: the debt's five, C's four gauges, and none for building or lenses. */
    public static List<ConsoleFigure> defaultConsoleFigures(ConsoleWing wing) {
        if (wing == ConsoleWing.DEBT) return List.of(ConsoleFigure.DEBT_TO_GDP, ConsoleFigure.OWED, ConsoleFigure.RATING,
                ConsoleFigure.NEXT_DUE, ConsoleFigure.YOUR_RATE);
        if (wing == ConsoleWing.GAUGES) return List.of(ConsoleFigure.INFLATION, ConsoleFigure.UNEMPLOYMENT,
                ConsoleFigure.BUDGET, ConsoleFigure.POLICY_RATE);
        return List.of();
    }

    /** Missing or unrecognised choices read as A: quick build left, money and debt right. */
    public ConsoleWing getConsoleWing(boolean left) {
        String raw = left ? consoleLeft : consoleRight;
        try { return ConsoleWing.valueOf(raw); }
        catch (IllegalArgumentException | NullPointerException e) { return left ? ConsoleWing.QUICK_BUILD : ConsoleWing.DEBT; }
    }

    /** A whole wing swapped starts with its own figures; the other wing is untouched. */
    public void setConsoleWing(boolean left, ConsoleWing wing) {
        ConsoleWing next = wing == null ? (left ? ConsoleWing.QUICK_BUILD : ConsoleWing.DEBT) : wing;
        boolean changed = getConsoleWing(left) != next;
        if (left) consoleLeft = next.name(); else consoleRight = next.name();
        if (changed) setConsoleFigures(left, defaultConsoleFigures(next));
    }

    /** A validated, immutable selection; unknown or repeated names in an older settings file are harmless. */
    public List<ConsoleFigure> getConsoleFigures(boolean left) {
        List<String> raw = left ? consoleLeftFigures : consoleRightFigures;
        List<ConsoleFigure> found = new ArrayList<>();
        if (raw != null) for (String name : raw) {
            try {
                ConsoleFigure figure = ConsoleFigure.valueOf(name);
                if (!found.contains(figure)) found.add(figure);
            } catch (IllegalArgumentException | NullPointerException e) { /* A removed choice falls back below. */ }
        }
        return found.isEmpty() ? defaultConsoleFigures(getConsoleWing(left)) : List.copyOf(found);
    }

    /** The selection is copied, so a caller cannot change a preference by keeping its list. */
    public void setConsoleFigures(boolean left, List<ConsoleFigure> figures) {
        List<ConsoleFigure> clean = new ArrayList<>();
        if (figures != null) for (ConsoleFigure figure : figures) if (figure != null && !clean.contains(figure)) clean.add(figure);
        if (clean.isEmpty()) clean.addAll(defaultConsoleFigures(getConsoleWing(left)));
        if (left) consoleLeftFigures = names(clean); else consoleRightFigures = names(clean);
    }

    private static List<String> names(List<ConsoleFigure> figures) {
        return new ArrayList<>(figures.stream().map(Enum::name).toList());
    }

    public ConsoleWing getConsoleLeft() { return getConsoleWing(true); }
    public ConsoleWing getConsoleRight() { return getConsoleWing(false); }
    public void setConsoleLeft(ConsoleWing wing) { setConsoleWing(true, wing); }
    public void setConsoleRight(ConsoleWing wing) { setConsoleWing(false, wing); }
    public List<ConsoleFigure> getConsoleLeftFigures() { return getConsoleFigures(true); }
    public List<ConsoleFigure> getConsoleRightFigures() { return getConsoleFigures(false); }
    public void setConsoleLeftFigures(List<ConsoleFigure> figures) { setConsoleFigures(true, figures); }
    public void setConsoleRightFigures(List<ConsoleFigure> figures) { setConsoleFigures(false, figures); }

    /* ===================================================================
       THE FILE
       =================================================================== */

    private static Path fileIn(GameFiles files) {
        return files.getDirectory().resolve(FILE);
    }

    /** Whatever is on disk, or the defaults. Never null, never throws. */
    public static GamePrefs load(GameFiles files) {
        var result = OptionalReads.read("game preferences", files.getDirectory(), () -> loadInputs(files)).value();
        return result == null ? new GamePrefs() : result;
    }

    public static GamePrefs loadInputs(GameFiles files) throws java.io.IOException {
        try {
            Path file = fileIn(files);
            if (!SaveInputs.isRegularFile(file)) return new GamePrefs();

            GamePrefs read = new com.google.gson.Gson()
                    .fromJson(SaveInputs.readString(file), GamePrefs.class);
            return read == null ? new GamePrefs() : read;

        } catch (Exception e) {
            // A note rather than a crash: see the class comment. The player
            // gets the defaults and a line in the log saying why.
            GameLog.note("Could not read " + FILE + ": " + e);
            return new GamePrefs();
        }
    }

    /**
     * A copy of these for a replay's throwaway city to hold as its own (TR2-G): the same values, and a copy that never writes
     * ({@link #save} on it does nothing and says no). The window's prefs are the player's; the copy of a recorded city that
     * replay shows is on the same window, so a click on the drawer's pin or the construction tab in it set the player's
     * in-memory values, which the next save after the replay took to the player's own folder (TR2's review, 6; TR1's viewer
     * clicks did the same since 0.9.77). A replay gets this on entering and the player's own back on leaving
     * (UserInterface.replayHoldPrefs), so what the copy does reaches neither the player's prefs in memory nor on disk.
     */
    public GamePrefs copyForReplay() {
        com.google.gson.Gson gson = new com.google.gson.Gson();
        GamePrefs copy = gson.fromJson(gson.toJson(this), GamePrefs.class);
        copy.detached = true;
        return copy;
    }

    /** Whether this is a replay's copy ({@link #copyForReplay}), which never writes. Not in the file: Gson leaves a transient alone. */
    public boolean isDetached() { return detached; }

    private transient boolean detached;

    /**
     * Writes them back, through the same atomic replace the saves use. A replay's copy ({@link #copyForReplay}) writes
     * nothing, to any folder, and says no.
     *
     * @return true if it landed - the caller may want to say so, and may
     *         equally not care, which is why this reports rather than throws
     */
    public boolean save(GameFiles files) {
        if (detached) return false;
        try {
            return files.write(fileIn(files),
                    new com.google.gson.Gson().toJson(this)).ok;
        } catch (Exception e) {
            GameLog.note("Could not write " + FILE + ": " + e);
            return false;
        }
    }
}
