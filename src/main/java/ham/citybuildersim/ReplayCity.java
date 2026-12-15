package ham.citybuildersim;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;

/**
 * The throwaway copy of a recorded city that replay shows (TR1, 2026-10-31): a Game of its own, in a scratch folder, that loads
 * any recorded month and is marked a replay copy (Game.markReplayCopy) so that it never records, and the recording and the
 * player's folder are never written. The month on screen is loaded in full ({@link #loadWhole}), so every screen shows exactly
 * that month; while the time bar plays, only the map's sidecar is swapped ({@link #stepQuick}), and the caller loads in full when
 * it comes to rest. No JavaFX, and everything runs on the calling thread - the FX thread in the game, never a worker: the
 * copy's Game is read by the screens as it loads.
 *
 * WHY IT EXISTS (TR1): Jerus films the game's trailer from a recording, as often as he likes, and clicks around the city in
 * navigation mode; "nothing sticks" - whatever a click changes in the copy is gone the next time a month is loaded, and moving
 * in time reloads from the recording. A full load is 330 to 800 ms on a 360-month Earth city, too slow for play at 1 to 16
 * months a second; the map is the part that moves, and it is tens of KB.
 *
 * The copy's save slot is {@link #SLOT}, in its own folder (GameFiles.scratch), never the player's: loadWhole writes the month's
 * JSON and map there and loads them as a Load does, so the same code that reads a player's save reads the recording's.
 */
public final class ReplayCity {

    /** The slot the copy loads the month from, in its own throwaway folder (GameFiles.scratch): never the player's folder. */
    public static final int SLOT = 10;

    private final Recording recording;
    private final GameFiles files;
    private Game game;
    private HistorySave master;
    private boolean masterRead;
    private HistorySave graphMaster;
    private SavedTimeline.Context shownCheckpoint, graphCheckpoint;
    private String graphSourceHash;
    private String graphNotice;
    private int shown = -1;
    private boolean whole;
    private double lastLoadMs;
    private double lastStepMs;

    /** A loaded move's maps, and the whole copy each land epoch needs. All access stays on the calling (FX) thread. */
    private record Prepared(Game game, Game.ReplayMap map, SavedTimeline.Context checkpoint) { }
    private HashMap<Integer, Prepared> prepared;

    /** Begins retaining months for a camera move; ordinary replay steps keep their existing load path (CM2). */
    public void beginMove() {
        prepared = new HashMap<>();
        if (game != null && shown >= 0) keepMonth(shown);
    }

    /** Releases the move's maps and other land epochs on finish, refusal, replacement or cancellation. */
    public void endMove() { prepared = null; }

    /** The distinct months held by the loaded move, for ReplayCheck's fixture. */
    public int preparedMonths() { return prepared == null ? 0 : prepared.size(); }

    /** The distinct land contexts actually retained, for the real land-change glide fixture (CM2). */
    public int preparedContexts() {
        return prepared == null ? 0 : (int) prepared.values().stream().map(Prepared::game).distinct().count();
    }

    private void keepMonth(int month) {
        if (prepared != null) prepared.put(month, new Prepared(game, game.keepReplayMap(), shownCheckpoint));
    }

    /** A replay of {@code recording}: the copy's folder is made now, the copy itself on the first load. */
    public ReplayCity(Recording recording) {
        this.recording = recording;
        this.files = GameFiles.scratch("replay");
    }

    public Recording recording() { return recording; }

    /** The copy, or null before the first load. */
    public Game game() { return game; }

    /** The copy's own folder: where loadWhole writes (for a check that nothing else is). */
    GameFiles files() { return files; }

    /** The months the recording holds, ascending. */
    public int[] months() { return recording.months(); }

    /** The month on screen, or -1 before the first. */
    public int shown() { return shown; }

    /** Whether the month on screen was loaded in full (false after a quick step, which swapped only the map). */
    public boolean wholeMonth() { return whole; }

    /** How long the last loadWhole took, in milliseconds. */
    public double lastLoadMs() { return lastLoadMs; }

    /** How long the last stepQuick took, in milliseconds. */
    public double lastStepMs() { return lastStepMs; }

    /**
     * Loads a recorded month in full: its save and map written to the copy's folder as slot {@link #SLOT} (the history file
     * deleted), loaded as the Load menu loads a save, then the recording's history cut at the month. The copy is the same Game
     * object load after load, built on the first (and marked a replay copy before it loads anything). Returns the copy's load
     * failure, or null when the month is on screen. While a camera move is retained (CM2), a whole load makes another copy
     * so the earlier land epoch and its prepared maps remain valid; only that move can switch among these contexts.
     */
    public String loadWhole(int month) {
        long began = System.nanoTime();
        String json = recording.saveJsonOf(month);
        if (json == null) return "Month " + month + " is not in this recording.";
        byte[] map = recording.mapOf(month);
        try {
            Files.createDirectories(files.savesDirectory());
            Files.write(files.saveFile(SLOT), json.getBytes(StandardCharsets.UTF_8));
            if (map != null) Files.write(files.mapFile(SLOT), map);
            else Files.deleteIfExists(files.mapFile(SLOT));
            Files.deleteIfExists(files.historyFile(SLOT));
        } catch (IOException e) {
            return "The month could not be put in the replay's folder: " + e.getMessage();
        }
        // A land change must not mutate a context whose maps the move already holds. Only whole loads make another Game.
        if (game == null || prepared != null) {
            game = new Game(files);
            game.markReplayCopy();
        }
        game.loadGameSave(SLOT);
        String failure = game.getLoadFailure();
        if (failure != null) return failure;
        game.replayWriteAuthority(recording.folder());
        shownCheckpoint = game.savedTimeline();
        HistorySave accepted = historyAt(month);
        game.replayHistory(accepted, month, graphSourceHash);
        shown = month;
        whole = true;
        lastLoadMs = (System.nanoTime() - began) / 1e6;
        keepMonth(month);
        if (Boolean.getBoolean("cbs.replay.stepProfile")) System.err.printf(java.util.Locale.ROOT,
                "replay month %d whole %.2f ms%n", month, lastLoadMs);
        return null;
    }

    /**
     * Swaps only the map to a recorded month's: false, and nothing changed, when the month has no map, there is no copy yet,
     * or the land is not the one the map was drawn on (a purchase between) - the caller then loads the month whole.
     */
    public boolean stepQuick(int month) {
        if (game == null) return false;
        long began = System.nanoTime();
        Prepared held = prepared == null ? null : prepared.get(month);
        if (held != null) {
            if (!held.game().replayMap(held.map())) return false;
            game = held.game();
            shownCheckpoint = held.checkpoint();
            shown = month;
            whole = false;
            lastStepMs = (System.nanoTime() - began) / 1e6;
            if (Boolean.getBoolean("cbs.replay.stepProfile")) System.err.printf(java.util.Locale.ROOT,
                    "replay month %d prepared %.3f ms%n", month, lastStepMs);
            return true;
        }
        Recording.Checkpoint checkpoint = recording.quickCheckpoint(month);
        long read = System.nanoTime();
        boolean stepped = checkpoint != null && game.replayMap(checkpoint.map(), month);
        if (Boolean.getBoolean("cbs.replay.stepProfile")) System.err.printf(java.util.Locale.ROOT,
                "replay month %d read %.2f ms map %.2f ms success %s%n", month,
                (read - began) / 1e6, (System.nanoTime() - read) / 1e6, stepped);
        if (!stepped) return false;
        shownCheckpoint = checkpoint.context();
        shown = month;
        whole = false;
        lastStepMs = (System.nanoTime() - began) / 1e6;
        keepMonth(month);
        return true;
    }

    /** The recording's history, parsed once; null when the recording has none. */
    public HistorySave master() {
        if (!masterRead) {
            master = recording.history();
            masterRead = true;
        }
        return master;
    }

    /** Full-range scaling follows the verified checkpoint on show, including map-only and prepared steps. */
    public HistorySave graphHistory() {
        if (game == null || shownCheckpoint == null) return null;
        if (!java.util.Objects.equals(shownCheckpoint, graphCheckpoint)) {
            graphNotice = null;
            Recording.ProvenHistory proven = recording.history(shownCheckpoint, shownCheckpoint.month());
            graphMaster = proven == null ? null : proven.history();
            graphSourceHash = proven == null ? null : proven.sourceHash();
            if (graphMaster != null && (graphMaster.isUntrusted() || !graphMaster.orderedAxis())) graphMaster = null;
            if (graphMaster == null) {
                graphNotice = "Earlier graphs, not proven this city's";
                graphSourceHash = null;
                HistorySave loaded = game.getHistorySave();
                int through = loaded.isUntrusted() || !loaded.orderedAxis() ? Integer.MIN_VALUE
                        : SavedTimeline.admittedThrough(shownCheckpoint, SavedHistory.of(loaded), null, shownCheckpoint.month());
                graphMaster = through == Integer.MIN_VALUE ? new HistorySave() : loaded.cutAt(through);
                SavedTimeline.stamp(graphMaster, shownCheckpoint);
            }
            graphCheckpoint = shownCheckpoint;
        }
        return graphMaster;
    }

    /** Shown beside the replay overlay when its earlier recording cannot be authenticated. */
    public String graphNotice() {
        graphHistory();
        return graphNotice;
    }

    /** The history as it stood at {@code month} (HistorySave.cutAt); an empty history when the recording has none. */
    public HistorySave historyAt(int month) {
        HistorySave all = graphHistory();
        HistorySave accepted = all == null ? new HistorySave() : all.cutAt(month);
        if (shownCheckpoint != null) SavedTimeline.stamp(accepted, shownCheckpoint);
        return accepted;
    }

    /** Puts the history at {@code month} in the copy's charts: what a quick step leaves to its caller, because the cut is a copy of the whole history. */
    public void showHistoryAt(int month) {
        if (game != null) game.replayHistory(historyAt(month), month);
    }

    /** The recorded month nearest {@code month} (the earlier of two equally near), or -1 for a recording with none: a month the recorder could not keep is a gap. */
    public int nearest(int month) {
        int best = -1;
        for (int m : recording.months()) {
            if (best < 0 || Math.abs(m - month) < Math.abs(best - month)) best = m;
        }
        return best;
    }
}
