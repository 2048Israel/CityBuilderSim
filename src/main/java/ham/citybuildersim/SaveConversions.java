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
            HistorySave history = null;
            SavedHistory.Metadata convertedMetadata = null;
            if (converted.history() != null) {
                // Invalid converter output refuses the whole bundle before either city restore.
                try {
                    convertedMetadata = SavedHistory.of(converted.history());
                    history = gson.fromJson(converted.history(), HistorySave.class);
                    if (!convertedMetadata.axis || !convertedMetadata.ordered || history == null || !history.orderedAxis())
                        throw new IOException("The converted history is empty or damaged.");
                } catch (RuntimeException damaged) {
                    rethrowResourceFailure(damaged);
                    throw damaged;
                }
            }
            // The trees die with this call; Prepared retains neither trees nor raw bytes.
            Source map = Files.exists(files.mapFile(slot)) ? Source.capture(files.mapFile(slot)) : null;
            SavedHistory.Reference reference = null;
            if (convertedMetadata != null && converted.historySource() != null) {
                String hash = converted.historySource().hash();
                reference = SavedHistory.Reference.converted(files.historyFile(slot), hash, convertedMetadata,
                        actual -> convertedHistory(
                                source.preserved(from), new Source(actual, hash), r), pins -> {
                            Source kept = source.preserved(from).pin(pins);
                            return actual -> convertedHistory(kept, new Source(actual, hash), r);
                        });
                converted.historySource().verify();
            }
            return finishPrepared(files, slot, source, data, validation, history, converted.historySource(), reference,
                    converted.historySource() != null, null, from, r, converted.steps(), map);
        }
        DataSave data = source.read(reader -> gson.fromJson(reader, DataSave.class));
        DataSave validation = source.read(reader -> gson.fromJson(reader, DataSave.class));
        boolean historyPresent = Files.exists(files.historyFile(slot));
        HistorySave history = null;
        Source historySource = null;
        Exception historyProblem = null;
        SavedHistory.Reference sourceReference = null;
        try {
            if (historyPresent) {
                historyReadSeam();
                historySource = Source.capture(files.historyFile(slot));
                sourceReference = SavedHistory.Reference.capture(files.historyFile(slot), false);
                if (!historySource.hash().equals(sourceReference.hash))
                    throw new IOException("The source history changed between its verified scans.");
                historySource.verify();
            }
        } catch (IOException | RuntimeException e) {
            rethrowResourceFailure(e);
            historyProblem = e;
        }
        return finishPrepared(files, slot, source, data, validation, history, historySource, sourceReference,
                historyPresent, historyProblem, from, r, List.of(), null);
    }

    /** Reapply an old source's declared history conversion only when its separate retained graphs are opened. */
    private static HistorySave convertedHistory(Source source, Source graphs, Registry r) throws IOException {
        JsonObject save = source.read(reader -> object(reader, "save"));
        JsonObject history = graphs.read(reader -> object(reader, "history"));
        int from = route(save, r);
        for (int n = from; n < r.current(); n++) {
            r.steps().get(n).full().convert(save, history);
            save.addProperty("saveFormat", n + 1);
        }
        HistorySave loaded = new Gson().fromJson(history, HistorySave.class);
        if (loaded == null) throw new IOException("This retained history is empty or damaged.");
        return loaded;
    }

    /** Native and converted sources share ownership selection, adoption and alternate-generation recovery. */
    private static Prepared finishPrepared(GameFiles files, int slot, Source source, DataSave data, DataSave validation,
            HistorySave parsedSource, Source historySource, SavedHistory.Reference sourceReference,
            boolean historyPresent, Exception historyProblem, int from, Registry r, List<String> steps, Source strictMap) throws IOException {
        SavedHistory.Metadata sourceMetadata = sourceReference == null ? null : sourceReference.metadata;
        DataSave sourceCity = data.snapshot();
        HistorySave sourceHistory = parsedSource;
        SavedHistory.Reference recoverySource = sourceReference;
        boolean legacy = sourceMetadata != null && data.getCityId() == null && data.getSavePairToken() == null
                && sourceMetadata.cityId == null && sourceMetadata.pairToken == null
                && sourceMetadata.endsAt(data.getMonth()) && !sourceMetadata.aheadOf(data.getMonth())
                && !data.hasRecordedSaveFailure(files.saveFile(slot), slot);
        if (legacy) {
            // A complete clean pair is the only legacy adoption boundary. Standalone files never inherit this identity.
            try {
                if (parsedSource == null) parsedSource = sourceReference.load();
                if (!parsedSource.endsAt(data.getMonth()) || SavedHistory.aheadOf(data.getMonth(), parsedSource))
                    throw new IOException("The source history does not end at the saved city month.");
                sourceHistory = parsedSource;
                parsedSource = parsedSource.snapshot();
                String id = data.legacyCityId();
                data.setCityId(id); validation.setCityId(id); parsedSource.setCityId(id);
                SavedHistory.Metadata adopted = SavedHistory.of(parsedSource);
                adopted.sourceHash = sourceReference.hash;
                recoverySource = sourceReference.withMetadata(adopted);
            } catch (IOException | RuntimeException damaged) {
                rethrowResourceFailure(damaged); historyProblem = damaged; legacy = false;
            }
        }
        if (data.getCityId() == null) {
            String id = data.legacyCityId();
            data.setCityId(id); validation.setCityId(id);
        }
        boolean acceptedSource = parsedSource != null && (legacy || from != r.current());
        SavedTimeline.Origin existingOrigin = data.getHistoryOrigin();
        SavedHistory.Reference nativeOriginReference = null;
        if (existingOrigin != null) {
            for (Path candidate : SavedHistory.candidates(files, slot, data.getRecordingId())) {
                if (!candidate.getFileName().toString().endsWith(".history-origin." + existingOrigin.snapshotHash + ".original")) continue;
                try {
                    SavedHistory.Reference nativeOrigin = SavedHistory.Reference.capture(candidate, false);
                    if (existingOrigin.snapshotHash.equals(nativeOrigin.hash)) {
                        existingOrigin = existingOrigin.resolved(nativeOrigin, data);
                        nativeOriginReference = nativeOrigin;
                        data.setHistoryOrigin(existingOrigin); validation.setHistoryOrigin(existingOrigin);
                        break;
                    }
                } catch (IOException | RuntimeException damaged) { rethrowResourceFailure(damaged); }
            }
        }
        // A native city may have landed before its converted or adopted source history.
        // Only those exact raw bytes inherit the preserved native interpretation; other own generations still compete.
        if (from == r.current() && existingOrigin != null && sourceReference != null
                && java.util.Objects.equals(existingOrigin.sourceHash, sourceReference.hash)) {
            if (nativeOriginReference == null) {
                historyProblem = new IOException("The native origin required to interpret the previous history is missing or damaged.");
            } else {
                SavedHistory.Reference nativeOrigin = nativeOriginReference;
                try {
                    parsedSource = nativeOrigin.load();
                    recoverySource = SavedHistory.Reference.converted(sourceReference.path, sourceReference.hash,
                            SavedHistory.of(parsedSource), actual -> nativeOrigin.load(), pins -> {
                                SavedHistory.Reference kept = nativeOrigin.pin(pins);
                                return actual -> kept.load();
                            });
                    acceptedSource = true;
                } catch (IOException | RuntimeException unavailable) {
                    rethrowResourceFailure(unavailable); historyProblem = unavailable; parsedSource = null; acceptedSource = false;
                }
            }
        }
        SavedHistory.Recovery selected = SavedHistory.recover(files, slot, data, recoverySource, parsedSource, data.getMonth(), historyProblem, acceptedSource);
        SavedHistory.Reference winner = selected.winner();
        HistorySave history = selected.history();
        if (selected.sourceProblem() != null) historyProblem = selected.sourceProblem();
        boolean nativeSourceProtection = history != null && selected.futureOwn();
        SavedGenerations.AcceptedHistory pending = from == r.current() && !legacy && winner != null
                && winner.path.getParent().equals(PendingHistories.directory(files.getDirectory()))
                ? new SavedGenerations(files.getDirectory(), true).acceptedPendingHistory(files.saveFile(slot), SavedTimeline.context(data), source.hash()) : null;
        boolean verifiedPendingPair = pending != null && winner != null && pending.path().equals(winner.path)
                && pending.hash().equals(winner.hash) && winner.metadata.endsAt(data.getMonth())
                && !winner.metadata.aheadOf(data.getMonth()) && data.getSavePairToken() != null
                && data.getSavePairToken().equals(winner.metadata.pairToken);
        boolean verifiedNativePair = verifiedPendingPair || from == r.current() && !legacy && winner != null && !winner.interpreted()
                && winner.metadata.endsAt(data.getMonth()) && !winner.metadata.aheadOf(data.getMonth()) && data.getSavePairToken() != null
                && data.getSavePairToken().equals(winner.metadata.pairToken)
                && SavedTimeline.same(data.getCityId(), data.getTimelineId(), data.getSavePairToken(),
                        winner.metadata.cityId, winner.metadata.timelineId, winner.metadata.pairToken);
        // A native write may deliberately keep a complete earlier prefix without inventing a row at the city's month.
        boolean verifiedNativePrefix = verifiedNativePair || from == r.current() && !legacy && winner != null && !winner.interpreted()
                && !winner.metadata.aheadOf(data.getMonth()) && data.getSavePairToken() != null
                && data.getSavePairToken().equals(winner.metadata.pairToken)
                && SavedTimeline.same(data.getCityId(), data.getTimelineId(), data.getSavePairToken(),
                        winner.metadata.cityId, winner.metadata.timelineId, winner.metadata.pairToken);
        boolean historyRepairFork = !verifiedNativePrefix && (history == null || !history.endsAt(data.getMonth())
                || existingOrigin == null || !existingOrigin.materialized() || existingOrigin.throughMonth < data.getMonth());
        if (history != null && !verifiedNativePrefix) {
            SavedTimeline.Origin origin = SavedTimeline.Origin.capture(winner == null ? null : winner.hash, data, history);
            data.setHistoryOrigin(origin); validation.setHistoryOrigin(origin);
        } else if (history != null && verifiedNativePrefix) {
            SavedTimeline.Origin retained = nativeOriginReference != null && existingOrigin != null && existingOrigin.materialized()
                    ? existingOrigin : null;
            data.setHistoryOrigin(retained); validation.setHistoryOrigin(retained);
        }
        Source map = strictMap;
        boolean unavailableMap = false;
        if (from == r.current() && (legacy || nativeSourceProtection) && !Files.notExists(files.mapFile(slot), java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            try { map = Source.capture(files.mapFile(slot)); }
            catch (IOException | RuntimeException unavailable) { rethrowResourceFailure(unavailable); unavailableMap = true; }
        }
        Prepared prepared = new Prepared(data, validation, history, historyPresent, historyProblem,
                from, r.current(), steps, source, historySource, map);
        prepared.sourceMetadata = sourceMetadata;
        prepared.sourceCity = sourceCity;
        prepared.acceptedReference = winner;
        prepared.earlierReferences = selected.alternatives();
        if (sourceReference != null && sourceReference.interpreted()) {
            List<SavedHistory.Reference> interpreted = List.of(sourceReference);
            data.setInterpretedHistorySources(interpreted);
            validation.setInterpretedHistorySources(interpreted);
        }
        prepared.legacyAdopted = legacy;
        prepared.nativeSourceProtection = nativeSourceProtection;
        prepared.historyRepairFork = historyRepairFork;
        prepared.historyUnavailable = selected.unavailable() || history == null || historyProblem != null
                || !history.endsAt(data.getMonth());
        prepared.unavailableMap = unavailableMap;
        prepared.sourceHistory = sourceHistory;
        return prepared;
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
        Source pin(SavedHistory.Pins pins) throws IOException { return new Source(pins.keep(path, hash), hash); }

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

        Source preserved(int format) throws IOException {
            if (Files.isRegularFile(path, java.nio.file.LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(path))) return this;
            Path original = GameFiles.conversionOriginal(path, format, hash);
            if (Files.isRegularFile(original, java.nio.file.LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(original)))
                return new Source(original, hash);
            throw new IOException("The source original is unavailable: " + path);
        }
    }

    /** Prepared typed records own the active and validation DTOs; the source history is read only. */
    static final class Prepared {
        private final DataSave data;
        private DataSave sourceCity;
        private DataSave validation;
        private final HistorySave history;
        private final boolean historyPresent;
        private Exception historyProblem;
        private final int from, to;
        private final List<String> steps;
        private final Source source, historySource, map;
        private SavedHistory.Metadata sourceMetadata;
        private SavedHistory.Reference acceptedReference;
        private List<SavedHistory.Reference> earlierReferences = List.of();
        private HistorySave sourceHistory;
        private boolean legacyAdopted;
        private boolean nativeSourceProtection;
        private boolean unavailableMap;
        private boolean historyRepairFork;
        private boolean historyUnavailable;

        private Prepared(DataSave data, DataSave validation, HistorySave history, boolean historyPresent, Exception historyProblem,
                         int from, int to, List<String> steps, Source source, Source historySource, Source map) {
            this.data = data; this.validation = validation; this.history = history; this.historyPresent = historyPresent;
            this.historyProblem = historyProblem; this.from = from; this.to = to; this.steps = steps;
            this.source = source; this.historySource = historySource; this.map = map;
            this.sourceHistory = history;
            this.sourceMetadata = history == null ? null : SavedHistory.of(history);
        }
        DataSave data() { return data; }
        String sourceHash() { return source.hash(); }
        DataSave sourceCity() { return sourceCity; }
        HistorySave history() { return history; }
        boolean historyPresent() { return historyPresent; }
        Exception historyProblem() { return historyProblem; }
        HistorySave sourceHistory() { return sourceHistory; }
        SavedHistory.Metadata sourceMetadata() { return sourceMetadata; }
        boolean sourceHistoryAvailable() { return sourceMetadata != null && historyProblem == null; }
        boolean legacyAdopted() { return legacyAdopted; }
        boolean historyRepairFork() {
            SavedTimeline.Origin origin = data.getHistoryOrigin();
            return historyRepairFork || nativeSourceProtection || origin != null && !origin.materialized();
        }
        boolean historyUnavailable() { return historyUnavailable; }
        List<SavedHistory.Reference> earlierReferences() { return earlierReferences; }

        /** Consume the independent DTO once; both restores copy the same immutable source history. */
        Prepared validationCopy() {
            if (validation == null) throw new IllegalStateException("The prepared validation data was already consumed.");
            Prepared copy = new Prepared(validation, null, history, historyPresent, historyProblem,
                    from, to, steps, source, historySource, map);
            copy.sourceHistory = sourceHistory; copy.sourceMetadata = sourceMetadata;
            copy.sourceCity = sourceCity; copy.nativeSourceProtection = nativeSourceProtection;
            copy.acceptedReference = acceptedReference; copy.earlierReferences = earlierReferences; copy.legacyAdopted = legacyAdopted;
            copy.unavailableMap = unavailableMap;
            copy.historyRepairFork = historyRepairFork; copy.historyUnavailable = historyUnavailable;
            validation = null;
            return copy;
        }

        /** Accept only verified inputs; saving back later must protect the whole original bundle first. */
        void acceptProtection(GameFiles files, int slot) throws IOException {
            source.verify();
            boolean verifiedHistorySource = historySource != null;
            if (historySource != null) {
                if (from != to) historySource.verify();
                else try { historySource.verify(); }
                catch (IOException | RuntimeException unavailable) {
                    rethrowResourceFailure(unavailable);
                    verifiedHistorySource = false; historyUnavailable = true; historyRepairFork = true;
                    historyProblem = unavailable;
                }
            }
            Source protectedMap = map;
            boolean optionalMapUnavailable = unavailableMap;
            if (map != null) {
                if (from != to) map.verify();
                else try { map.verify(); }
                catch (IOException | RuntimeException unavailable) {
                    rethrowResourceFailure(unavailable); protectedMap = null; optionalMapUnavailable = true;
                }
            }
            if (acceptedReference != null) try { acceptedReference.verify(); }
            catch (IOException | RuntimeException unavailable) {
                rethrowResourceFailure(unavailable);
                acceptedReference = null; historyUnavailable = true; historyRepairFork = true;
                // The validated observations are already owned; their vanished optional backing is not city input.
                if (history != null) data.setHistoryOrigin(SavedTimeline.Origin.capture(null, data, history));
            }
            SavedHistory.Pinned pinned = SavedHistory.pinAvailableAlternatives(earlierReferences);
            earlierReferences = pinned.references();
            historyUnavailable |= pinned.omitted();
            List<GameFiles.ConversionOriginal> originals = new ArrayList<>();
            if (from != to || legacyAdopted || nativeSourceProtection) {
                if (from != to && historySource == null && !Files.notExists(files.historyFile(slot), java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    throw new IOException("The save input changed while reading " + files.historyFile(slot));
                if (from != to && map == null && !Files.notExists(files.mapFile(slot), java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    throw new IOException("The save input changed while reading " + files.mapFile(slot));
                originals.add(new GameFiles.ConversionOriginal(source.path(), from, source.hash()));
                if (verifiedHistorySource)
                    originals.add(new GameFiles.ConversionOriginal(historySource.path(), from, historySource.hash()));
                if (protectedMap != null) originals.add(new GameFiles.ConversionOriginal(protectedMap.path(), from, protectedMap.hash()));
            }
            boolean unsafeSource = sourceMetadata == null && historyPresent || sourceMetadata != null
                    && (!sourceMetadata.ordered || sourceMetadata.aheadOf(data.getMonth())
                    || !SavedTimeline.same(sourceCity.getCityId(), sourceCity.getTimelineId(), sourceCity.getSavePairToken(),
                            sourceMetadata.cityId, sourceMetadata.timelineId, sourceMetadata.pairToken));
            files.acceptLoadProtection(slot, originals, historyProblem != null || unsafeSource,
                    !verifiedHistorySource ? null : historySource.hash(), optionalMapUnavailable
                            ? List.of(files.mapFile(slot).toAbsolutePath().normalize()) : List.of());
            if (from == to) return;
            System.out.println("Converted " + GameFiles.slotLabel(slot) + " from save format " + from
                    + " to " + to + "; steps: " + String.join(", ", steps) + ". Originals protected before overwrite.");
        }
    }
}
