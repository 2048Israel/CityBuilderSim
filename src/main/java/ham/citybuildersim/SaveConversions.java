package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.function.Consumer;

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

    /** A menu conversion declares only the legacy metadata it needs from the one streaming scan. */
    record HeaderStep(Set<String> inputFields, Consumer<JsonObject> transform) {
        HeaderStep {
            inputFields = Set.copyOf(inputFields);
            Objects.requireNonNull(transform);
        }
    }

    /** Every published migration supplies both its full schema step and its small metadata step. */
    private record Conversion(Step full, HeaderStep header) {
        Conversion {
            Objects.requireNonNull(full);
            Objects.requireNonNull(header);
        }
    }

    // Prelaunch floor changes owe no converters. Public formats from the launch floor
    // onward add their actual schema changes here; SAVE1 invents no format change.
    private static final Map<Integer, Conversion> STEPS = Map.of();

    private record Registry(int floor, int current, Map<Integer, Conversion> steps) { }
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
    static int currentFormat() { return registry().current(); }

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
        var headers = new java.util.HashMap<Integer, HeaderStep>();
        steps.forEach((format, step) -> headers.put(format, new HeaderStep(Set.of(), metadata -> { })));
        return testing(floor, current, steps, headers);
    }

    /** Header-changing fixtures declare the same paired migration contract as a published format. */
    static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps, Map<Integer, HeaderStep> headers) {
        if (!steps.keySet().equals(headers.keySet()))
            throw new IllegalArgumentException("Full and header converters must cover the same save formats.");
        var conversions = new java.util.HashMap<Integer, Conversion>();
        steps.forEach((format, step) -> conversions.put(format, new Conversion(step, headers.get(format))));
        Registry previous = testing;
        testing = new Registry(floor, current, Map.copyOf(conversions));
        return () -> testing = previous;
    }

    /** A supported refusal retains the player's existing explanation rather than calling an old save corrupt. */
    static final class Refused extends IllegalArgumentException {
        final int format;
        Refused(int format, String message) { super(message); this.format = format; }
    }

    private record Converted(JsonObject save, JsonObject history, int from, int to, List<String> steps,
                             Source source, Source historySource) { }

    /** Every header streams metadata once, then runs only the declared metadata transformations. */
    static SaveHeader readHeader(GameFiles files, int slot) throws IOException {
        Path path = files.saveFile(slot);
        if (!Files.isRegularFile(path)) return null;
        Registry r = registry();
        var inputs = new java.util.HashSet<String>();
        // The source format may be the last key, so collect inputs before opening the reader.
        for (Conversion step : r.steps().values()) inputs.addAll(step.header().inputFields());
        JsonObject metadata;
        try (var reader = Files.newBufferedReader(path)) { metadata = SaveHeader.metadata(reader, inputs); }
        if (metadata == null) return null;
        int from = format(metadata);
        try {
            route(metadata, r);
        } catch (Refused refused) {
            return SaveHeader.converted(safeMetadata(metadata, from), from);
        }
        for (int n = from; n < r.current(); n++) {
            r.steps().get(n).header().transform().accept(metadata);
            metadata.addProperty("saveFormat", n + 1);
        }
        return SaveHeader.converted(metadata, from);
    }

    private static JsonObject safeMetadata(JsonObject raw, int from) {
        JsonObject metadata = new JsonObject();
        metadata.addProperty("saveFormat", from);
        for (String key : List.of("gameVersion", "slotName", "cityName")) {
            var value = raw.get(key);
            if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) metadata.add(key, value);
        }
        for (String key : List.of("month", "population", "cash", "savedAt")) {
            var value = raw.get(key);
            if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) metadata.add(key, value);
        }
        return metadata;
    }

    private static int format(JsonObject save) {
        return save.has("saveFormat") ? save.get("saveFormat").getAsBigDecimal().intValueExact() : 0;
    }

    /** Establish every step before running any conversion code. */
    private static int route(JsonObject save, Registry r) {
        if (save == null) throw new Refused(-1, "This save file is empty.");
        int from = format(save);
        String by = save.has("gameVersion") && save.get("gameVersion").isJsonPrimitive()
                ? save.get("gameVersion").getAsString() : null;
        if (from < r.floor()) throw new Refused(from, GameVersion.noLongerReadable(by));
        if (from > r.current()) throw new Refused(from, GameVersion.fromNewerBuild(by));
        for (int n = from; n < r.current(); n++) if (!r.steps().containsKey(n))
            throw new Refused(from, "This build has no save converter from format " + n + " to " + (n + 1) + ".");
        return from;
    }

    private static Converted convert(GameFiles files, int slot, Source source, Registry r) throws IOException {
        JsonObject save = source.read(reader -> object(reader, "save"));
        int from = route(save, r);
        Source historySource = null;
        JsonObject history = null;
        if (Files.exists(files.historyFile(slot))) {
            historyReadSeam();
            historySource = Source.capture(files.historyFile(slot));
            history = historySource.read(reader -> object(reader, "history"));
        }
        List<String> ran = new ArrayList<>();
        for (int n = from; n < r.current(); n++) {
            r.steps().get(n).full().convert(save, history);
            save.addProperty("saveFormat", n + 1);
            ran.add(n + "->" + (n + 1));
        }
        return new Converted(save, history, from, r.current(), List.copyOf(ran), source, historySource);
    }

    private static void historyReadSeam() {
        Runnable seam = testingHistoryRead;
        if (seam != null) seam.run();
    }

    /** Parse both saved DTOs and one shared history before validation or any change to the active city. */
    static Prepared prepare(GameFiles files, int slot) throws IOException {
        Path path = files.saveFile(slot);
        if (!Files.isRegularFile(path)) throw new Refused(-1, "This save slot is empty.");
        Source source = Source.capture(path);
        JsonObject metadata = source.read(SaveHeader::metadata);
        Registry r = registry();
        int from = route(metadata, r);
        Gson gson = new Gson();
        if (from != r.current()) {
            Converted converted = convert(files, slot, source, r);
            DataSave data = gson.fromJson(converted.save(), DataSave.class);
            DataSave validation = gson.fromJson(converted.save(), DataSave.class);
            HistorySave history = converted.history() == null ? null : gson.fromJson(converted.history(), HistorySave.class);
            // The trees die with this call; Prepared retains neither trees nor raw bytes.
            Source map = Files.exists(files.mapFile(slot)) ? Source.capture(files.mapFile(slot)) : null;
            return new Prepared(data, validation, history, converted.historySource() != null, null,
                    from, r.current(), converted.steps(), source, converted.historySource(), map);
        }
        DataSave data = source.read(reader -> gson.fromJson(reader, DataSave.class));
        DataSave validation = source.read(reader -> gson.fromJson(reader, DataSave.class));
        boolean historyPresent = Files.exists(files.historyFile(slot));
        HistorySave history = null;
        Source historySource = null;
        Exception historyProblem = null;
        try {
            if (historyPresent) {
                historyReadSeam();
                historySource = Source.capture(files.historyFile(slot));
                history = historySource.read(reader -> gson.fromJson(reader, HistorySave.class));
                if (history == null) throw new IllegalArgumentException("This history file is empty or damaged.");
            }
        } catch (IOException | RuntimeException e) {
            rethrowResourceFailure(e);
            historyProblem = e;
        }
        return new Prepared(data, validation, history, historyPresent, historyProblem,
                from, r.current(), List.of(), source, historySource, null);
    }

    /** Gson can wrap heap exhaustion in JsonParseException: it is never optional graph damage. */
    static OutOfMemoryError resourceFailure(Throwable failure) {
        for (int depth = 0; failure != null && depth < 64; depth++, failure = failure.getCause())
            if (failure instanceof OutOfMemoryError memory) return memory;
        return null;
    }

    static void rethrowResourceFailure(Throwable failure) {
        OutOfMemoryError memory = resourceFailure(failure);
        if (memory != null) throw memory;
    }

    private static JsonObject object(java.io.Reader reader, String kind) {
        var parsed = JsonParser.parseReader(reader);
        if (!parsed.isJsonObject()) throw new IllegalArgumentException("This " + kind + " file is empty or damaged.");
        return parsed.getAsJsonObject();
    }

    @FunctionalInterface private interface Read<T> { T read(java.io.Reader reader) throws IOException; }

    /** Hashes bind each read and each enduring original to the same input without retaining its bytes. */
    private record Source(Path path, String hash) {
        static Source capture(Path path) throws IOException { return new Source(path, GameFiles.fileHash(path)); }

        <T> T read(Read<T> action) throws IOException {
            MessageDigest digest;
            try { digest = MessageDigest.getInstance("SHA-256"); }
            catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
            T result;
            try (var in = new DigestInputStream(Files.newInputStream(path), digest);
                 var reader = new java.io.BufferedReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8))) {
                result = action.read(reader);
                char[] tail = new char[8192];
                while (reader.read(tail) != -1) { }
            }
            if (!hash.equals(HexFormat.of().formatHex(digest.digest())))
                throw new IOException("The save input changed while reading " + path);
            return result;
        }

        void verify() throws IOException {
            if (!hash.equals(GameFiles.fileHash(path))) throw new IOException("The save input changed while reading " + path);
        }
    }

    /** Prepared typed records own the active and validation DTOs; the source history is read only. */
    static final class Prepared {
        private final DataSave data;
        private DataSave validation;
        private final HistorySave history;
        private final boolean historyPresent;
        private final Exception historyProblem;
        private final int from, to;
        private final List<String> steps;
        private final Source source, historySource, map;

        private Prepared(DataSave data, DataSave validation, HistorySave history, boolean historyPresent, Exception historyProblem,
                         int from, int to, List<String> steps, Source source, Source historySource, Source map) {
            this.data = data; this.validation = validation; this.history = history; this.historyPresent = historyPresent;
            this.historyProblem = historyProblem; this.from = from; this.to = to; this.steps = steps;
            this.source = source; this.historySource = historySource; this.map = map;
        }
        DataSave data() { return data; }
        HistorySave history() { return history; }
        boolean historyPresent() { return historyPresent; }
        Exception historyProblem() { return historyProblem; }

        /** Consume the independent DTO once; both restores copy the same immutable source history. */
        Prepared validationCopy() {
            if (validation == null) throw new IllegalStateException("The prepared validation data was already consumed.");
            Prepared copy = new Prepared(validation, null, history, historyPresent, historyProblem,
                    from, to, steps, source, historySource, map);
            validation = null;
            return copy;
        }

        /** Accept only verified inputs; saving back later must protect the whole original bundle first. */
        void acceptProtection(GameFiles files, int slot) throws IOException {
            source.verify();
            if (historySource != null) historySource.verify();
            if (map != null) map.verify();
            List<GameFiles.ConversionOriginal> originals = new ArrayList<>();
            if (from != to) {
                if (historySource == null && !Files.notExists(files.historyFile(slot), java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    throw new IOException("The save input changed while reading " + files.historyFile(slot));
                if (map == null && !Files.notExists(files.mapFile(slot), java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    throw new IOException("The save input changed while reading " + files.mapFile(slot));
                originals.add(new GameFiles.ConversionOriginal(source.path(), from, source.hash()));
                if (historySource != null)
                    originals.add(new GameFiles.ConversionOriginal(historySource.path(), from, historySource.hash()));
                if (map != null) originals.add(new GameFiles.ConversionOriginal(map.path(), from, map.hash()));
            }
            files.acceptLoadProtection(slot, originals, historyProblem != null || SavedHistory.needsPreservation(data, history),
                    historySource == null ? null : historySource.hash());
            if (from == to) return;
            System.out.println("Converted " + GameFiles.slotLabel(slot) + " from save format " + from
                    + " to " + to + "; steps: " + String.join(", ", steps) + ". Originals protected before overwrite.");
        }
    }
}
