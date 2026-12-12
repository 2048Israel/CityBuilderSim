package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The ordered, one-format steps that bring a saved city and its history to this build.
 * WHY: deserializing an old record into today's classes first discards the old keys a
 * converter needs, and discovering a broken history after rebuilding loses the city in play.
 */
public final class SaveConversions {
    private SaveConversions() { }

    /** One explicit n to n+1 step; a missing history is null, and must stay optional. */
    @FunctionalInterface
    interface Step {
        void convert(JsonObject save, JsonObject history);
    }

    // Prelaunch floor changes owe no converters. Public formats from the launch floor
    // onward add their actual schema changes here; SAVE1 invents no format change.
    private static final Map<Integer, Step> STEPS = Map.of();

    private record Registry(int floor, int current, Map<Integer, Step> steps) { }
    private static volatile Registry testing;
    private static volatile Runnable testingHistoryRead;

    /** Cause the same direct/wrapped resource failures as a history parser without exhausting the check JVM. */
    static AutoCloseable testingHistoryRead(Runnable read) {
        Runnable previous = testingHistoryRead;
        testingHistoryRead = read;
        return () -> testingHistoryRead = previous;
    }

    private static Registry registry() {
        Registry override = testing;
        return override != null ? override
                : new Registry(GameVersion.OLDEST_LOADABLE_FORMAT, GameVersion.SAVE_FORMAT, STEPS);
    }

    static boolean isFromNewerBuild(int format) { return format > registry().current(); }
    static boolean isNoLongerReadable(int format) { return format < registry().floor(); }

    /** The menu and the loader agree: every intervening step must exist. */
    public static boolean canRead(int format) {
        Registry r = registry();
        if (format < r.floor() || format > r.current()) return false;
        for (int n = format; n < r.current(); n++) if (!r.steps().containsKey(n)) return false;
        return true;
    }

    /** A bump without its converter, or moving the pinned launch floor, is a red check. */
    static void checkRegistry() {
        Registry r = registry();
        if (r.floor() > r.current() || !canRead(r.floor()))
            throw new IllegalStateException("The save conversion chain is incomplete.");
        if (testing == null && GameVersion.LAUNCH_SAVE_FORMAT > 0
                && r.floor() != GameVersion.LAUNCH_SAVE_FORMAT)
            throw new IllegalStateException("The launch save floor must stay at " + GameVersion.LAUNCH_SAVE_FORMAT + ".");
    }

    /** A scoped registry for real load-path checks; never changes the published format constants. */
    static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps) {
        Registry previous = testing;
        testing = new Registry(floor, current, Map.copyOf(steps));
        return () -> testing = previous;
    }

    /** A supported refusal retains the player's existing explanation rather than calling an old save corrupt. */
    static final class Refused extends IllegalArgumentException {
        final int format;
        Refused(int format, String message) { super(message); this.format = format; }
    }

    private record Converted(JsonObject save, JsonObject history, boolean historyPresent,
                             Exception historyProblem, int from, int to, List<String> steps,
                             byte[] source, byte[] historySource) { }

    /** Header figures are migrated before today's header schema sees yesterday's fields. No originals or log are written. */
    static SaveHeader readHeader(GameFiles files, int slot) throws IOException {
        try {
            Converted converted = convert(files, slot);
            return SaveHeader.converted(converted.save(), converted.from());
        } catch (Refused refused) {
            if (refused.format < 0) return null;
            // Unsupported formats still need their source stamp and safe labels for the refusal in the menu.
            JsonObject raw = object(Files.readAllBytes(files.saveFile(slot)), "save");
            JsonObject metadata = new JsonObject();
            metadata.addProperty("saveFormat", refused.format);
            for (String key : List.of("gameVersion", "slotName", "cityName")) {
                var value = raw.get(key);
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) metadata.add(key, value);
            }
            for (String key : List.of("month", "population", "cash", "savedAt")) {
                var value = raw.get(key);
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) metadata.add(key, value);
            }
            return SaveHeader.converted(metadata, refused.format);
        }
    }

    /** Both the menu and load path start from raw format metadata, then run the same complete route. */
    private static Converted convert(GameFiles files, int slot) throws IOException {
        Path path = files.saveFile(slot);
        if (!Files.isRegularFile(path)) throw new Refused(-1, "This save slot is empty.");
        byte[] source = Files.readAllBytes(path);
        String sourceText = new String(source, StandardCharsets.UTF_8);
        if (sourceText.isBlank() || sourceText.strip().equals("null"))
            throw new Refused(-1, "This save file is empty.");
        JsonObject save = object(source, "save");
        int from = save.has("saveFormat") ? save.get("saveFormat").getAsBigDecimal().intValueExact() : 0;
        String by = save.has("gameVersion") && save.get("gameVersion").isJsonPrimitive()
                ? save.get("gameVersion").getAsString() : null;
        Registry r = registry();
        if (from < r.floor()) throw new Refused(from, GameVersion.noLongerReadable(by));
        if (from > r.current()) throw new Refused(from, GameVersion.fromNewerBuild(by));
        List<String> ran = new ArrayList<>();
        // Establish the complete route before executing any user-written conversion code.
        for (int n = from; n < r.current(); n++) if (!r.steps().containsKey(n))
            throw new Refused(from, "This build has no save converter from format " + n + " to " + (n + 1) + ".");

        Path historyPath = files.historyFile(slot);
        boolean historyPresent = Files.exists(historyPath);
        byte[] historySource = null;
        JsonObject history = null;
        Exception historyProblem = null;
        try {
            if (historyPresent && testingHistoryRead != null) testingHistoryRead.run();
            if (historyPresent) historySource = Files.readAllBytes(historyPath);
            if (historySource != null) history = object(historySource, "history");
        } catch (IOException | RuntimeException e) {
            if (from != r.current()) throw e;
            // Current saves have always survived damaged graphs. Conversion must instead
            // validate both transformed records before the city in play is touched.
            historyProblem = e;
        }
        for (int n = from; n < r.current(); n++) {
            r.steps().get(n).convert(save, history);
            save.addProperty("saveFormat", n + 1);
            ran.add(n + "->" + (n + 1));
        }
        return new Converted(save, history, historyPresent, historyProblem, from, r.current(),
                List.copyOf(ran), source, historySource);
    }

    /** The whole parse is finished before Game replaces any managers. Source bytes never change here. */
    static Prepared prepare(GameFiles files, int slot) throws IOException {
        Converted converted = convert(files, slot);
        byte[] map = null;
        try {
            if (Files.isRegularFile(files.mapFile(slot))) map = Files.readAllBytes(files.mapFile(slot));
        } catch (IOException e) {
            // Current-format maps can be redrawn; conversion must first preserve every existing original.
            if (converted.from() != converted.to()) throw e;
        }
        return prepared(converted, map);
    }

    private static Prepared prepared(Converted converted, byte[] map) {
        Gson gson = new Gson();
        DataSave data = gson.fromJson(converted.save().deepCopy(), DataSave.class);
        HistorySave typedHistory = null;
        Exception historyProblem = converted.historyProblem();
        try {
            if (converted.history() != null) typedHistory = gson.fromJson(converted.history().deepCopy(), HistorySave.class);
        } catch (RuntimeException e) {
            if (converted.from() != converted.to()) throw e;
            historyProblem = e;
        }
        return new Prepared(data, typedHistory, converted.historyPresent(), historyProblem,
                converted.from(), converted.to(), converted.steps(), converted.source(), converted.historySource(), map, converted);
    }

    private static JsonObject object(byte[] bytes, String kind) {
        var parsed = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8));
        if (!parsed.isJsonObject()) throw new IllegalArgumentException("This " + kind + " file is empty or damaged.");
        return parsed.getAsJsonObject();
    }

    /** Immutable ownership of the prepared objects and the original bytes for this one load. */
    static final class Prepared {
        private final DataSave data;
        private final HistorySave history;
        private final boolean historyPresent;
        private final Exception historyProblem;
        private final int from, to;
        private final List<String> steps;
        private final byte[] source, historySource, map;
        private final Converted converted;

        private Prepared(DataSave data, HistorySave history, boolean historyPresent, Exception historyProblem,
                         int from, int to, List<String> steps, byte[] source, byte[] historySource, byte[] map, Converted converted) {
            this.data = data; this.history = history; this.historyPresent = historyPresent;
            this.historyProblem = historyProblem; this.from = from; this.to = to; this.steps = steps;
            this.source = source; this.historySource = historySource; this.map = map;
            this.converted = converted;
        }
        DataSave data() { return data; }
        HistorySave history() { return history; }
        boolean historyPresent() { return historyPresent; }
        Exception historyProblem() { return historyProblem; }

        /** Each restore owns its mutable typed data and history; no converter is rerun. */
        Prepared freshCopy() { return prepared(converted, map); }

        /** Validation reads the captured sidecar in scratch, so initialization can never migrate a real slot. */
        void copyMapTo(GameFiles files, int slot) throws IOException {
            if (map == null) return;
            Files.createDirectories(files.savesDirectory());
            Files.write(files.mapFile(slot), map);
        }

        /** Eager originals make later direct and queued writes equally safe, including history-first writes. */
        void preserveOriginals(GameFiles files, int slot) throws IOException {
            if (from == to) return;
            files.preserveConversionOriginal(files.saveFile(slot), from, source);
            if (historySource != null) files.preserveConversionOriginal(files.historyFile(slot), from, historySource);
            if (map != null) files.preserveConversionOriginal(files.mapFile(slot), from, map);
            System.out.println("Converted " + GameFiles.slotLabel(slot) + " from save format " + from
                    + " to " + to + "; steps: " + String.join(", ", steps) + ". Originals kept.");
        }
    }
}
