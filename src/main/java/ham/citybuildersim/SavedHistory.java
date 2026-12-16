package ham.citybuildersim;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Ownership and time bounds of a saved history, independently of a successful pair write.
 * WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
 * unsafe destination history without loading its hundreds of series into the live model.
 */
final class SavedHistory {
    private SavedHistory() { }

    /** One writer DTO proves covered ancestors by their actual observations, never merely their month numbers. */
    static final class Coverage {
        private final SavedTimeline.Context city;
        private final HistorySave incoming;
        private final SavedTimeline.Loaded loaded;
        private final Metadata incomingMetadata;
        private final java.util.Map<String, Boolean> checked = new java.util.HashMap<>();

        Coverage(DataSave city, HistorySave incoming, SavedTimeline.Loaded loaded) {
            this(SavedTimeline.context(city), incoming, loaded);
        }

        Coverage(SavedTimeline.Context city, HistorySave incoming, SavedTimeline.Loaded loaded) {
            this.city = city; this.incoming = incoming; this.loaded = loaded;
            incomingMetadata = of(incoming);
        }

        boolean covers(Path path, boolean gzip) throws IOException {
            return Boolean.TRUE.equals(OptionalReads.backup(path,
                    () -> coversRead(Reference.capture(SavePaths.canonical(path), gzip))).value());
        }

        boolean covers(Reference prior) throws IOException {
            return Boolean.TRUE.equals(OptionalReads.backup(prior.path, () -> coversRead(prior)).value());
        }

        private boolean coversRead(Reference prior) throws IOException {
            Metadata metadata = prior.metadata;
            int cutoff = SavedTimeline.through(city, metadata, city.month());
            if (cutoff == Integer.MIN_VALUE || metadata.aheadOf(cutoff) || !metadata.axis || !metadata.ordered
                    || !incomingMetadata.contains(metadata) || prior.interpreted()) return false;
            boolean own = SavedTimeline.same(city.cityId(), city.timelineId(), city.pairToken(),
                    metadata.cityId, metadata.timelineId, metadata.pairToken);
            if (!own && (loaded == null || loaded.cityHash() == null)) return false;
            Boolean known = checked.get(prior.hash);
            if (known != null) { prior.verify(); return known; }
            boolean contained = incoming.containsRecordedPrefix(prior.load(), cutoff);
            if (checked.size() < 16) checked.put(prior.hash, contained);
            return contained;
        }
    }

    static boolean owned(String cityId, String cityToken, String historyId, String historyToken) {
        if (cityId != null && historyId != null) return cityId.equals(historyId);
        return cityToken != null && cityToken.equals(historyToken);
    }

    static boolean owned(DataSave city, HistorySave history) {
        return history != null && SavedTimeline.same(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                history.getCityId(), history.getTimelineId(), history.getSavePairToken());
    }

    static boolean owned(Metadata city, Metadata history) {
        return SavedTimeline.same(city.cityId, city.timelineId, city.pairToken,
                history.cityId, history.timelineId, history.pairToken);
    }

    /** A native bundle may retain an exact earlier prefix without reconstructing its missing months. */
    static boolean nativePrefix(SavedTimeline.Context city, Metadata history) {
        return history != null && history.axis && history.ordered
                && (history.lastMonth != null || city.month() == Game.FOUNDING_MONTH)
                && !history.aheadOf(city.month()) && city.cityId() != null && city.cityId().equals(history.cityId)
                && java.util.Objects.equals(city.timelineId(), history.timelineId)
                && city.ancestors().equals(history.timelineAncestors)
                && city.pairToken() != null && !city.pairToken().isBlank() && city.pairToken().equals(history.pairToken);
    }

    static boolean needsPreservation(DataSave city, HistorySave history) {
        return history != null && (!owned(city, history) || !history.orderedAxis()
                || aheadOf(city.getMonth(), history));
    }

    static boolean aheadOf(int cityMonth, HistorySave history) {
        if (history == null) return true;
        var months = history.getMonth();
        if (months == null || (!months.isEmpty() && months.get(months.size() - 1) == null)) return true;
        return (!months.isEmpty() && months.get(months.size() - 1) > cityMonth)
                || history.hasTradeAtOrAfter(CityCalendar.yearOf(cityMonth));
    }

    /** Only scalar metadata and the axis are retained; all observations and table cells are skipped. */
    static final class Metadata {
        String cityId, timelineId, pairToken, sourceHash, legacyCityId;
        String originSourceHash, originSnapshotHash;
        java.util.Set<String> originHashes = java.util.Set.of();
        java.util.Set<SavedTimeline.HistoryWitness> historyWitnesses = java.util.Set.of();
        java.util.Map<String, Integer> timelineAncestors = java.util.Map.of();
        Integer cityMonth, lastMonth, latestYear;
        Long mapStamp;
        boolean ordered = true, axis;
        final List<Integer> months = new ArrayList<>(), widths = new ArrayList<>();

        boolean endsAt(int month) {
            return axis && ordered && (lastMonth == null ? month == Game.FOUNDING_MONTH : lastMonth == month);
        }

        boolean aheadOf(int month) {
            return lastMonth != null && lastMonth > month
                    || latestYear != null && latestYear >= CityCalendar.yearOf(month);
        }

        Metadata through(int month) {
            Metadata cut = new Metadata();
            cut.cityId = cityId; cut.pairToken = pairToken; cut.axis = axis; cut.ordered = ordered;
            cut.timelineId = timelineId; cut.timelineAncestors = timelineAncestors;
            for (int i = 0; i < months.size() && months.get(i) <= month; i++) {
                cut.months.add(months.get(i));
                cut.widths.add(width(i));
                cut.lastMonth = months.get(i);
            }
            return cut;
        }

        private int width(int i) { return i < widths.size() ? widths.get(i) : 1; }

        long represented() {
            long count = 0;
            for (int i = 0; i < months.size(); i++) count += width(i);
            return count;
        }

        /** Every interval must be covered, including its gaps; folds need not have equal point counts. */
        boolean contains(Metadata other) {
            if (!axis || !ordered || !other.axis || !other.ordered) return false;
            int at = 0;
            for (int i = 0; i < other.months.size(); i++) {
                long next = (long) other.months.get(i) - other.width(i) + 1, end = other.months.get(i);
                while (at < months.size() && months.get(at) < next) at++;
                while (next <= end) {
                    if (at >= months.size() || (long) months.get(at) - width(at) + 1 > next) return false;
                    next = (long) months.get(at++) + 1;
                }
                // The next requested interval may still be inside this same folded point.
                if (at > 0) at--;
            }
            return true;
        }

        private void finishHashes() {
            var hashes = new java.util.LinkedHashSet<>(originHashes);
            if (originSourceHash != null) hashes.add(originSourceHash);
            if (originSnapshotHash != null) hashes.add(originSnapshotHash);
            originHashes = java.util.Set.copyOf(hashes);
        }

        private void finish() {
            finishHashes();
            if (!axis || widths.size() > months.size()) { ordered = false; return; }
            long previous = Long.MIN_VALUE;
            for (int i = 0; i < months.size(); i++) {
                int width = width(i), month = months.get(i);
                if (width < 1 || width > 12 || (long) month - width + 1 <= previous) ordered = false;
                previous = month;
            }
        }
    }

    static Metadata read(Path path, boolean history) throws IOException { return read(path, history, false); }

    static Metadata read(Path path, boolean history, boolean gzip) throws IOException {
        String hash = GameFiles.fileHash(path);
        Metadata metadata = verifiedRead(path, gzip, hash, reader -> read(reader, history));
        metadata.sourceHash = hash;
        return metadata;
    }

    /** A completed write is repair evidence only while its exact pair still occupies both disk files. */
    @OptionalReads.Entry
    static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken) {
        if (pairToken == null) return false;
        var proof = OptionalReads.read("saved pair repair proof", files.getDirectory(), () -> {
            Path city = files.saveFile(slot), history = files.historyFile(slot);
            boolean[] verified = {false};
            GameFiles.Result result = files.withWriteLock(city, () -> {
                try {
                    verified[0] = OptionalReads.read("locked saved pair repair proof", city, () -> {
                        String cityHash = GameFiles.fileHash(city), historyHash = GameFiles.fileHash(history);
                        Metadata c = read(city, false), h = read(history, true);
                        String cityAfter = GameFiles.fileHash(city), historyAfter = GameFiles.fileHash(history);
                        boolean unchanged = cityHash.equals(c.sourceHash) && historyHash.equals(h.sourceHash)
                                && cityHash.equals(cityAfter) && historyHash.equals(historyAfter);
                        return unchanged && c.cityMonth != null && c.cityMonth == month
                                && java.util.Objects.equals(cityId, c.cityId) && java.util.Objects.equals(cityId, h.cityId)
                                && owned(c, h)
                                && pairToken.equals(c.pairToken) && pairToken.equals(h.pairToken)
                                && !(historyHash.equals(c.originSourceHash) && !historyHash.equals(c.originSnapshotHash))
                                && h.endsAt(month) && !h.aheadOf(month);
                    }).orThrow();
                    return GameFiles.Result.succeeded(city);
                } catch (IOException | RuntimeException failure) {
                    SaveConversions.rethrowResourceFailure(failure);
                    return GameFiles.Result.failed(city, failure);
                }
            });
            if (!result.ok) throw new IOException(result.error);
            return verified[0];
        });
        return Boolean.TRUE.equals(proof.value());
    }

    @FunctionalInterface private interface Document<T> { T read(java.io.Reader reader) throws IOException; }

    private static <T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException {
        java.security.MessageDigest digest;
        try { digest = java.security.MessageDigest.getInstance("SHA-256"); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        T result;
        try (var stream = new java.security.DigestInputStream(SaveInputs.newInputStream(path), digest);
             var input = gzip ? new GZIPInputStream(stream) : stream;
             var reader = new java.io.BufferedReader(new java.io.InputStreamReader(input, StandardCharsets.UTF_8))) {
            result = document.read(reader);
            char[] tail = new char[8192];
            while (reader.read(tail) != -1) { }
            stream.transferTo(java.io.OutputStream.nullOutputStream());
        }
        if (!hash.equals(java.util.HexFormat.of().formatHex(digest.digest())))
            throw new IOException("The saved input changed while reading " + path);
        return result;
    }

    static Metadata read(java.io.Reader input, boolean history) throws IOException {
        Metadata result = new Metadata();
        Object[] founding = history ? null : new Object[17];
        JsonReader json = new JsonReader(input);
        {
            json.beginObject();
            while (json.hasNext()) {
                String name = json.nextName();
                if (json.peek() == JsonToken.NULL) {
                    json.nextNull();
                    if (history && name.equals("month")) result.ordered = false;
                } else switch (name) {
                    case "cityId" -> result.cityId = json.nextString();
                    case "cityName" -> { if (!history) founding[0] = json.nextString(); else json.skipValue(); }
                    case "currencyName" -> { if (!history) founding[1] = json.nextString(); else json.skipValue(); }
                    case "currencyPlural" -> { if (!history) founding[2] = json.nextString(); else json.skipValue(); }
                    case "currencyCode" -> { if (!history) founding[3] = json.nextString(); else json.skipValue(); }
                    case "currencySymbol" -> { if (!history) founding[4] = json.nextString(); else json.skipValue(); }
                    case "currencyQualified" -> { if (!history) founding[5] = json.nextString(); else json.skipValue(); }
                    case "currencySignAfter" -> { if (!history) founding[6] = json.nextBoolean(); else json.skipValue(); }
                    case "foundingCash" -> { if (!history) founding[7] = json.nextDouble(); else json.skipValue(); }
                    case "foundingReserveUsd" -> { if (!history) founding[8] = json.nextDouble(); else json.skipValue(); }
                    case "worldSeed" -> { if (!history) founding[9] = json.nextLong(); else json.skipValue(); }
                    case "worldKind" -> { if (!history) founding[10] = json.nextString(); else json.skipValue(); }
                    case "earthLat" -> { if (!history) founding[11] = json.nextDouble(); else json.skipValue(); }
                    case "earthLon" -> { if (!history) founding[12] = json.nextDouble(); else json.skipValue(); }
                    case "earthData" -> { if (!history) founding[13] = json.nextString(); else json.skipValue(); }
                    case "worldPath" -> { if (!history) founding[14] = json.nextString(); else json.skipValue(); }
                    case "pathSeed" -> { if (!history) founding[15] = json.nextLong(); else json.skipValue(); }
                    case "foundedUnfitted" -> { if (!history) founding[16] = json.nextBoolean(); else json.skipValue(); }
                    case "timelineId" -> result.timelineId = json.nextString();
                    case "timelineAncestors" -> {
                        var ancestry = new java.util.TreeMap<String, Integer>();
                        json.beginObject();
                        while (json.hasNext()) ancestry.put(json.nextName(), json.nextInt());
                        json.endObject();
                        result.timelineAncestors = java.util.Collections.unmodifiableMap(ancestry);
                    }
                    case "savePairToken" -> result.pairToken = json.nextString();
                    case "historyOriginHashes" -> {
                        var hashes = new java.util.LinkedHashSet<>(result.originHashes);
                        json.beginArray();
                        while (json.hasNext()) hashes.add(json.nextString());
                        json.endArray();
                        result.originHashes = java.util.Set.copyOf(hashes);
                    }
                    case "historyWitnesses" -> {
                        var witnesses = new java.util.LinkedHashSet<SavedTimeline.HistoryWitness>();
                        json.beginArray();
                        while (json.hasNext()) {
                            if (json.peek() == JsonToken.NULL) { json.nextNull(); continue; }
                            String hash = null, owner = null, timeline = null, token = null;
                            Integer checkpointMonth = null;
                            json.beginObject();
                            while (json.hasNext()) {
                                String field = json.nextName();
                                if (json.peek() == JsonToken.NULL) { json.nextNull(); continue; }
                                switch (field) {
                                    case "hash" -> hash = json.nextString();
                                    case "cityId" -> owner = json.nextString();
                                    case "timelineId" -> timeline = json.nextString();
                                    case "pairToken" -> token = json.nextString();
                                    case "month" -> checkpointMonth = json.nextInt();
                                    default -> json.skipValue();
                                }
                            }
                            json.endObject();
                            if (hash != null && token != null && checkpointMonth != null)
                                witnesses.add(new SavedTimeline.HistoryWitness(hash, owner, timeline, token, checkpointMonth));
                        }
                        json.endArray();
                        result.historyWitnesses = java.util.Set.copyOf(witnesses);
                    }
                    case "historyOrigin" -> {
                        if (history) json.skipValue();
                        else {
                            json.beginObject();
                            while (json.hasNext()) {
                                String field = json.nextName();
                                if (json.peek() == JsonToken.NULL) json.nextNull();
                                else if (field.equals("sourceHash")) result.originSourceHash = json.nextString();
                                else if (field.equals("snapshotHash")) result.originSnapshotHash = json.nextString();
                                else json.skipValue();
                            }
                            json.endObject();
                        }
                    }
                    case "mapStamp" -> {
                        if (history || json.peek() == JsonToken.NULL) json.skipValue();
                        else result.mapStamp = json.nextLong();
                    }
                    case "month" -> {
                        if (!history) result.cityMonth = json.nextInt();
                        else {
                            result.axis = true;
                            json.beginArray();
                            while (json.hasNext()) {
                                if (json.peek() == JsonToken.NULL) {
                                    json.nextNull();
                                    result.ordered = false;
                                } else {
                                    int month = json.nextInt();
                                    if (result.lastMonth != null && month <= result.lastMonth) result.ordered = false;
                                    result.months.add(month);
                                    result.lastMonth = month;
                                }
                            }
                            json.endArray();
                        }
                    }
                    case "foldedMonths" -> {
                        if (!history) json.skipValue();
                        else {
                            json.beginArray();
                            while (json.hasNext()) {
                                if (json.peek() == JsonToken.NULL) { json.nextNull(); result.widths.add(0); }
                                else result.widths.add(json.nextInt());
                            }
                            json.endArray();
                        }
                    }
                    case "tradeByPartner" -> {
                        if (!history) json.skipValue();
                        else {
                            json.beginArray();
                            while (json.hasNext()) {
                                if (json.peek() == JsonToken.NULL) { json.nextNull(); continue; }
                                json.beginObject();
                                while (json.hasNext()) {
                                    if (json.nextName().equals("year")) {
                                        int year = json.nextInt();
                                        if (result.latestYear == null || year > result.latestYear) result.latestYear = year;
                                    } else json.skipValue();
                                }
                                json.endObject();
                            }
                            json.endArray();
                        }
                    }
                    default -> json.skipValue();
                }
            }
            json.endObject();
            if (json.peek() != JsonToken.END_DOCUMENT)
                throw new com.google.gson.stream.MalformedJsonException("Trailing content after saved metadata");
        }
        result.finishHashes();
        if (history) result.finish();
        else if (result.cityId == null && java.util.Arrays.stream(founding).anyMatch(java.util.Objects::nonNull))
            result.legacyCityId = DataSave.legacyCityId(founding);
        return result;
    }

    static Metadata of(HistorySave history) {
        Metadata result = new Metadata();
        result.cityId = history.getCityId(); result.pairToken = history.getSavePairToken();
        result.timelineId = history.getTimelineId(); result.timelineAncestors = history.getTimelineAncestors();
        result.axis = history.getMonth() != null;
        if (!history.orderedAxis()) { result.ordered = false; return result; }
        if (result.axis) for (int i = 0; i < history.months(); i++) {
            Integer month = history.getMonth().get(i);
            if (month == null) { result.ordered = false; continue; }
            result.months.add(month); result.widths.add(history.monthsIn(i)); result.lastMonth = month;
        }
        if (history.getTradeByPartner() != null) for (PartnerTrade.Table table : history.getTradeByPartner())
            if (table != null && (result.latestYear == null || table.year() > result.latestYear)) result.latestYear = table.year();
        result.finish();
        return result;
    }

    /** A converter already owns this tree; inspect its small logical axis without allocating another history DTO. */
    static Metadata of(com.google.gson.JsonObject history) {
        Metadata result = new Metadata();
        for (String field : List.of("cityId", "savePairToken", "timelineId")) {
            var value = history.get(field);
            if (value != null && !value.isJsonNull()) {
                if (field.equals("cityId")) result.cityId = value.getAsString();
                else if (field.equals("timelineId")) result.timelineId = value.getAsString();
                else result.pairToken = value.getAsString();
            }
        }
        var ancestry = history.get("timelineAncestors");
        if (ancestry != null && ancestry.isJsonObject()) {
            var bounded = new java.util.TreeMap<String, Integer>();
            ancestry.getAsJsonObject().entrySet().forEach((java.util.Map.Entry<String, com.google.gson.JsonElement> e) -> bounded.put(e.getKey(), e.getValue().getAsInt()));
            result.timelineAncestors = java.util.Collections.unmodifiableMap(bounded);
        }
        var axis = history.get("month");
        result.axis = axis != null && !axis.isJsonNull() && axis.isJsonArray();
        if (result.axis) for (com.google.gson.JsonElement month : axis.getAsJsonArray()) {
            if (month.isJsonNull()) { result.ordered = false; continue; }
            result.lastMonth = month.getAsBigDecimal().intValueExact(); result.months.add(result.lastMonth);
        }
        var folded = history.get("foldedMonths");
        if (folded != null && !folded.isJsonNull()) for (com.google.gson.JsonElement width : folded.getAsJsonArray())
            result.widths.add(width.isJsonNull() ? 0 : width.getAsBigDecimal().intValueExact());
        var tables = history.get("tradeByPartner");
        if (tables != null && !tables.isJsonNull()) for (com.google.gson.JsonElement table : tables.getAsJsonArray()) {
            if (table.isJsonNull()) continue;
            var year = table.getAsJsonObject().get("year");
            if (year != null && !year.isJsonNull()) {
                int recorded = year.getAsBigDecimal().intValueExact();
                if (result.latestYear == null || recorded > result.latestYear) result.latestYear = recorded;
            }
        }
        result.finish();
        return result;
    }

    /** A small, verified reference. The observations are parsed only for the chosen model or a clicked aside. */
    static final class Reference {
        final Path path;
        final String hash;
        final boolean gzip;
        final Metadata metadata;
        private final HistoryReader interpretation;
        private final ReaderPin readerPin;
        private final Pins pins;
        private final Path readPath;

        @FunctionalInterface interface HistoryReader { HistorySave read(Path source) throws IOException; }
        @FunctionalInterface interface ReaderPin { HistoryReader freeze(Pins pins) throws IOException; }

        private Reference(Path path, String hash, boolean gzip, Metadata metadata) {
            this(path, hash, gzip, metadata, null);
        }

        private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation) {
            this(path, hash, gzip, metadata, interpretation, null, null, null);
        }

        private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation,
                          ReaderPin readerPin, Pins pins, Path readPath) {
            this.path = path; this.hash = hash; this.gzip = gzip; this.metadata = metadata;
            this.interpretation = interpretation; this.readerPin = readerPin; this.pins = pins; this.readPath = readPath;
        }

        static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws IOException {
            return OptionalReads.read("retained converted graphs", path,
                    () -> convertedInputs(path, hash, metadata, interpretation, readerPin)).orThrow();
        }

        private static Reference convertedInputs(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws IOException {
            path = SavePaths.canonical(path);
            if (!SaveInputs.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                    || !SaveInputs.isDirectory(SavePaths.canonical(path).getParent(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Not a history file: " + path);
            verifiedRead(path, false, hash, reader -> {
                var json = new JsonReader(reader);
                json.skipValue();
                if (json.peek() != JsonToken.END_DOCUMENT) throw new IOException("Trailing content after retained history");
                return null;
            });
            return new Reference(SavePaths.canonical(path), hash, false, metadata, interpretation, readerPin, null, null);
        }

        static Reference capture(Path path, boolean gzip) throws IOException {
            return OptionalReads.read("retained graph reference", path, () -> {
                Path source = SavePaths.canonical(path);
                return captureInputs(source, gzip, GameFiles.fileHash(source));
            }).orThrow();
        }

        private static Reference capture(Path path, boolean gzip, String hash) throws IOException {
            return OptionalReads.read("retained graph reference", path, () -> captureInputs(path, gzip, hash)).orThrow();
        }

        private static Reference captureInputs(Path path, boolean gzip, String hash) throws IOException {
            path = SavePaths.canonical(path);
            if (!SaveInputs.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                    || !SaveInputs.isDirectory(SavePaths.canonical(path).getParent(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Not a history file: " + path);
            String name = path.getFileName().toString();
            if (name.endsWith(".original") && !name.endsWith("." + hash + ".original"))
                throw new IOException("The history original is damaged: " + path);
            Metadata metadata = verifiedRead(path, gzip, hash, reader -> read(reader, true));
            metadata.sourceHash = hash;
            return new Reference(SavePaths.canonical(path), hash, gzip, metadata);
        }

        private Path resolve() throws IOException {
            return OptionalReads.read("retained graph source", path, this::resolveInputs).orThrow();
        }

        private Path resolveInputs() throws IOException {
            if (SaveInputs.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(path))) return path;
            // The first authorized overwrite creates an immutable original; keep following the exact bytes.
            {
                String stem = path.getFileName().toString();
                List<Path> retained = new ArrayList<>(originals(path.getParent(), stem));
                if (stem.endsWith(".bak")) retained.addAll(originals(path.getParent(), stem.substring(0, stem.length() - 4)));
                for (Path original : retained) {
                    String name = original.getFileName().toString();
                    if (name.endsWith("." + hash + ".original")
                            && SaveInputs.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(original))) return original;
                }
            }
            throw new IOException("The history input changed while reading " + path);
        }

        void verify() throws IOException { resolve(); }

        boolean interpreted() { return interpretation != null; }

        Reference withMetadata(Metadata accepted) { return new Reference(path, hash, gzip, accepted, interpretation, readerPin, pins, readPath); }

        Reference pin(Pins owner) throws IOException {
            return OptionalReads.read("earlier graph pin", path, () -> pinInputs(owner, false)).orThrow();
        }

        Reference pinExact(Pins owner) throws IOException {
            return OptionalReads.read("accepted native graph pin", path, () -> pinInputs(owner, true)).orThrow();
        }

        private Reference pinInputs(Pins owner, boolean exact) throws IOException {
            if (pins != null || !exact && interpretation == null && path.getFileName().toString().endsWith(".original")) return this;
            Path kept = owner.keep(resolve(), hash);
            HistoryReader reader = readerPin == null ? interpretation : readerPin.freeze(owner);
            return new Reference(path, hash, gzip, metadata, reader, readerPin, owner, kept);
        }

        HistorySave load() throws IOException {
            return OptionalReads.read("retained graph observations", path, this::loadInputs).orThrow();
        }

        private HistorySave loadInputs() throws IOException {
            if (pins != null) return SaveInputs.nonSave(SaveInputs.External.EXPORT, "temporary retained graph observations",
                    () -> loadRead(pins.verified(readPath, hash)));
            return loadRead(resolve());
        }

        private HistorySave loadRead(Path current) throws IOException {
            HistorySave history = interpretation != null ? interpretation.read(current) : verifiedRead(current, gzip, hash, reader -> {
                var json = new JsonReader(reader);
                HistorySave loaded = new com.google.gson.Gson().fromJson(json, HistorySave.class);
                if (loaded == null || json.peek() != JsonToken.END_DOCUMENT)
                    throw new IOException("The history file is empty or damaged: " + current);
                return loaded;
            });
            if (!history.orderedAxis()) throw new IOException("The history axis is damaged: " + current);
            history.reportMissingObservations(current);
            return history;
        }
    }

    /** Offered graphs own their read backing without writing in a source folder or retaining observations. */
    static final class Pins {
        private static final java.lang.ref.Cleaner CLEANER = java.lang.ref.Cleaner.create();
        private final Path folder;
        private final java.util.Map<String, Path> files = new java.util.HashMap<>();
        private final java.lang.ref.Cleaner.Cleanable cleanable;

        Pins() throws IOException {
            folder = TempDirs.create("history-pins-");
            cleanable = CLEANER.register(this, new Cleanup(folder));
        }

        Path keep(Path source, String hash) throws IOException {
            Path known = files.get(hash);
            if (known != null) return verified(known, hash);
            Path kept = folder.resolve(hash);
            try {
                SaveInputs.copy(source, kept);
                verified(kept, hash);
            } catch (IOException | RuntimeException failure) {
                Files.deleteIfExists(kept);
                throw failure;
            }
            files.put(hash, kept);
            return kept;
        }

        Path verified(Path path, String hash) throws IOException {
            return SaveInputs.nonSave(SaveInputs.External.EXPORT, "temporary retained graph copy", () -> {
                if (!SaveInputs.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || !hash.equals(GameFiles.fileHash(path)))
                    throw new IOException("The retained graph input changed: " + path);
                return path;
            });
        }

        private record Cleanup(Path folder) implements Runnable {
            public void run() {
                try { SaveInputs.nonSave(SaveInputs.External.EXPORT, "temporary graph pin cleanup", () -> {
                    try (var entries = SaveInputs.newDirectoryStream(folder)) {
                        for (Path entry : entries) try { Files.deleteIfExists(entry); } catch (IOException ignored) { }
                    }
                    return true;
                }); } catch (IOException ignored) { }
                try { Files.deleteIfExists(folder); } catch (IOException ignored) { }
            }
        }
    }

    record Pinned(List<Reference> references, boolean omitted) { }

    static List<Reference> pinAlternatives(List<Reference> alternatives) throws IOException {
        return pinAvailableAlternatives(alternatives).references();
    }

    /** One unavailable graph must not prevent the city or another immutable graph from opening. */
    @OptionalReads.Entry
    static Pinned pinAvailableAlternatives(List<Reference> alternatives) {
        Pinned result = OptionalReads.read("earlier saved graphs", null, () -> pinAlternativesRead(alternatives)).value();
        return result == null ? new Pinned(List.of(), true) : result;
    }

    private static Pinned pinAlternativesRead(List<Reference> alternatives) {
        Pins owner = null;
        List<Reference> pinned = new ArrayList<>();
        boolean omitted = false, unavailable = false;
        for (Reference reference : alternatives) {
            try {
                reference.verify();
                boolean needsCopy = reference.pins == null && (reference.interpreted()
                        || !reference.path.getFileName().toString().endsWith(".original"));
                if (needsCopy && owner == null) {
                    if (unavailable) { omitted = true; continue; }
                    try { owner = new Pins(); }
                    catch (IOException | RuntimeException failure) {
                        SaveConversions.rethrowResourceFailure(failure);
                        OptionalReads.unavailable("earlier saved graphs", reference.path, failure);
                        unavailable = true; omitted = true; continue;
                    }
                }
                pinned.add(reference.pin(owner));
            } catch (IOException | RuntimeException failure) {
                OptionalReads.unavailable("earlier saved graphs", reference.path, failure); omitted = true;
            }
        }
        if (owner != null && pinned.stream().noneMatch(reference -> reference.pins != null)) owner.cleanable.clean();
        return new Pinned(List.copyOf(pinned), omitted);
    }

    private static boolean originalName(String stem, String name) {
        if (!name.startsWith(stem + ".")) return false;
        String tail = name.substring(stem.length());
        return tail.matches("\\.format-[0-9]+\\.[0-9a-f]{64}\\.original")
                || tail.matches("\\.history-origin\\.[0-9a-f]{64}\\.original")
                || tail.matches("\\.unreadable-history\\.[0-9a-f]{64}\\.original");
    }

    private static List<Path> originals(Path folder, String stem) throws IOException {
        List<Path> found = new ArrayList<>();
        try (var entries = SaveInputs.newDirectoryStream(folder, stem + ".*.original")) {
            for (Path entry : entries) if (originalName(stem, entry.getFileName().toString())) found.add(SavePaths.canonical(entry));
        }
        found.sort(java.util.Comparator.naturalOrder());
        return found;
    }

    /** Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. */
    static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException {
        return candidates(files, slot, recordingId, null);
    }

    private static List<Path> candidates(GameFiles files, int slot, String recordingId,
                                         java.util.Map<Path, Reference> pending) throws IOException {
        return candidates(files, slot, recordingId, pending, new boolean[1]);
    }

    @OptionalReads.Entry
    private static List<Path> candidates(GameFiles files, int slot, String recordingId,
                                         java.util.Map<Path, Reference> pending, boolean[] unavailable) {
        var result = OptionalReads.read("saved graph discovery", files.getDirectory(),
                () -> discoverCandidates(files, slot, recordingId, pending, unavailable));
        if (!result.available()) unavailable[0] = true;
        return result.value() == null ? List.of() : result.value();
    }

    private static List<Path> discoverCandidates(GameFiles files, int slot, String recordingId,
                                         java.util.Map<Path, Reference> pending, boolean[] unavailable) {
        var paths = new java.util.LinkedHashSet<Path>();
        paths.add(files.historyFile(slot));
        Path recordings = files.recordingsDirectory();
        if (Recording.isId(recordingId)) optionalGraphPaths(paths, recordings.resolve(recordingId), Recording.HISTORY_FILE, unavailable);
        for (int s = GameFiles.AUTOSAVE_SLOT; s <= GameFiles.SLOT_COUNT; s++) {
            final int slotNumber = s;
            var result = OptionalReads.read("saved slot graphs", files.requestedSaveFile(s), () -> {
                discoverSlot(files, slotNumber, paths, pending, unavailable);
                return true;
            });
            if (!result.available()) unavailable[0] = true;
        }
        var recordingsRead = OptionalReads.read("recording graph discovery", recordings, () -> {
            if (!OptionalReads.missingDirectory(recordings)) try (var folders = SaveInputs.list(recordings)) {
                for (Path folder : folders.sorted().toList())
                    if (Recording.isId(folder.getFileName().toString()))
                        optionalGraphPaths(paths, folder, Recording.HISTORY_FILE, unavailable);
            }
            return true;
        });
        if (!recordingsRead.available()) unavailable[0] = true;
        return List.copyOf(paths);
    }

    private static void discoverSlot(GameFiles files, int s, java.util.Set<Path> paths,
                                      java.util.Map<Path, Reference> pending, boolean[] unavailable) {
            Path history = files.historyFile(s);
            optionalGraphPaths(paths, SavePaths.canonical(history).getParent(), history.getFileName().toString(), unavailable);
            try {
                for (Reference reference : new PendingHistories(files.getDirectory(), files.saveFile(s)).optionalCandidates()) {
                    paths.add(reference.path);
                    if (pending != null) pending.put(reference.path, reference);
                }
            } catch (RuntimeException damaged) { OptionalReads.unavailable("pending saved graphs", files.getDirectory(), damaged); unavailable[0] = true; }
            Path physical = SavePaths.canonical(history.resolveSibling(history.getFileName() + ".bak"));
            Path logical;
            try { logical = SavedBackups.logical(files, s, history); }
            catch (IOException | RuntimeException damaged) {
                OptionalReads.unavailable("backup graph discovery", history, damaged);
                unavailable[0] = true;
                // A damaged journal leaves its physical backups potentially only partly installed.
                paths.remove(physical);
                paths.remove(SavePaths.canonical(history.resolveSibling(history.getFileName() + ".bak")));
                return;
            }
            if (logical == null || !SavePaths.same(logical, physical)) {
                paths.remove(physical);
                paths.remove(SavePaths.canonical(history.resolveSibling(history.getFileName() + ".bak")));
                if (logical != null) paths.add(SavePaths.canonical(logical));
            }
    }

    private static void optionalGraphPaths(java.util.Set<Path> paths, Path folder, String stem, boolean[] unavailable) {
        try {
            if (!SaveInputs.isDirectory(folder, LinkOption.NOFOLLOW_LINKS) && !SaveInputs.notExists(folder, LinkOption.NOFOLLOW_LINKS))
                unavailable[0] = true;
            addGraphPaths(paths, folder, stem);
        }
        catch (IOException | RuntimeException damaged) {
            OptionalReads.unavailable("saved graph discovery", folder, damaged); unavailable[0] = true;
        }
    }

    private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException {
        folder = SavePaths.canonical(folder);
        if (OptionalReads.missingDirectory(folder)) return;
        paths.add(SavePaths.canonical(folder.resolve(stem))); paths.add(SavePaths.canonical(folder.resolve(stem + ".bak")));
        paths.addAll(originals(folder, stem));
    }

    @OptionalReads.Entry
    static List<Path> graphCandidates(Path folder, String stem) throws IOException {
        return OptionalReads.read("saved graph discovery", folder, () -> graphCandidatesRead(folder, stem)).orThrow();
    }

    private static List<Path> graphCandidatesRead(Path folder, String stem) throws IOException {
        var paths = new java.util.LinkedHashSet<Path>();
        addGraphPaths(paths, folder, stem);
        return List.copyOf(paths);
    }

    record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn, boolean unavailable) {
        Reference earlier() { return alternatives.isEmpty() ? null : alternatives.get(0); }
    }
    record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProblem, boolean futureOwn, boolean unavailable) {
        Reference earlier() { return alternatives.isEmpty() ? null : alternatives.get(0); }
    }

    static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException {
        return select(files, slot, city, source, city.getMonth());
    }

    static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException {
        return select(files, slot, city, source, throughMonth, java.util.Set.of(), false);
    }

    @OptionalReads.Entry
    private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth,
                                    java.util.Set<Path> excluded, boolean acceptedSource) throws IOException {
        var result = OptionalReads.read("saved graph selection", files.getDirectory(),
                () -> selectRead(files, slot, city, source, throughMonth, excluded, acceptedSource));
        return result.value() == null ? new Selection(null, List.of(), false, true) : result.value();
    }

    private static Selection selectRead(GameFiles files, int slot, DataSave city, Reference source, int throughMonth,
                                    java.util.Set<Path> excluded, boolean acceptedSource) throws IOException {
        Reference winner = null;
        var alternatives = new java.util.LinkedHashMap<String, Reference>();
        boolean futureOwn = false;
        Metadata useful = null;
        int winnerRank = -1;
        SavedTimeline.Context nativeCity = SavedTimeline.context(city);
        Path sourcePath = SavePaths.canonical(files.historyFile(slot));
        var pendingReferences = new java.util.LinkedHashMap<Path, Reference>();
        boolean[] unavailable = new boolean[1];
        List<Path> candidates = new ArrayList<>(candidates(files, slot, city.getRecordingId(), pendingReferences, unavailable));
        Reference pendingSource = null;
        Path cityFile = files.saveFile(slot);
        if (SaveInputs.isRegularFile(cityFile, LinkOption.NOFOLLOW_LINKS)) {
            try {
                SavedGenerations.AcceptedHistory pending = new SavedGenerations(files.getDirectory(), true)
                        .acceptedPendingHistory(cityFile, SavedTimeline.context(city), GameFiles.fileHash(cityFile));
                if (pending != null) {
                    pendingSource = Reference.capture(pending.path(), false, pending.hash());
                    candidates.add(0, pending.path());
                }
            } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("pending saved graphs", cityFile, damaged); unavailable[0] = true; }
        }
        java.util.Set<String> oldSchemaHashes = oldSchemaHashes(candidates);
        for (Path candidate : candidates) {
            if (excluded.contains(SavePaths.canonical(candidate))) continue;
            if (!SaveInputs.isRegularFile(candidate, LinkOption.NOFOLLOW_LINKS)) {
                if (!SaveInputs.notExists(candidate, LinkOption.NOFOLLOW_LINKS)) {
                    OptionalReads.unavailable("saved graph", candidate, new IOException("The optional graph is unavailable."));
                    unavailable[0] = true;
                }
                continue;
            }
            try {
                Reference reference = source != null && SavePaths.same(candidate, source.path) ? source
                        : pendingSource != null && SavePaths.same(candidate, pendingSource.path) ? pendingSource
                        : pendingReferences.containsKey(SavePaths.canonical(candidate)) ? pendingReferences.get(SavePaths.canonical(candidate))
                        : nativeCandidate(candidate, oldSchemaHashes);
                if (reference == null) continue;
                Metadata axis = reference.metadata;
                if (!axis.axis || !axis.ordered) continue;
                int acceptedThrough = SavedTimeline.admittedThrough(city, axis, reference.hash, throughMonth);
                boolean own = acceptedThrough != Integer.MIN_VALUE;
                futureOwn |= SavedTimeline.same(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                        axis.cityId, axis.timelineId, axis.pairToken) && axis.aheadOf(throughMonth);
                boolean exact = city.getSavePairToken() != null && city.getSavePairToken().equals(axis.pairToken)
                        && acceptedThrough == throughMonth && axis.endsAt(throughMonth) && !axis.aheadOf(throughMonth);
                boolean matchingPrefix = !reference.interpreted() && nativePrefix(nativeCity, axis);
                SavedTimeline.Origin origin = city.getHistoryOrigin();
                boolean boundOrigin = origin != null && origin.materialized()
                        && (reference.hash.equals(origin.snapshotHash)
                        || reference.interpreted() && reference.hash.equals(origin.sourceHash));
                boolean boundAncestor = !SavedTimeline.same(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                        axis.cityId, axis.timelineId, axis.pairToken) && SavedTimeline.context(city).originHashes().contains(reference.hash);
                // Sharing an identity is not proof that another file's independently edited observations belong here.
                boolean admitted = own && (exact || matchingPrefix || boundOrigin
                        || boundAncestor || reference == source && acceptedSource);
                if (admitted) {
                    Metadata cut = axis.through(acceptedThrough);
                    // A complete pair wins; a matching native prefix precedes origin and ancestor recovery.
                    int rank = exact ? 2 : matchingPrefix ? 1 : 0;
                    if (rank > winnerRank || rank == winnerRank && better(cut, useful)) {
                        winner = reference; useful = cut; winnerRank = rank;
                    }
                }
                String name = reference.path.getFileName().toString();
                boolean requested = SavePaths.same(reference.path.getParent(), sourcePath.getParent())
                        && (name.equals(sourcePath.getFileName().toString())
                        || name.startsWith(sourcePath.getFileName() + "."));
                boolean retained = name.endsWith(".original") || name.endsWith(".bak")
                        || pendingReferences.containsKey(reference.path) && (pendingSource == null || !SavePaths.same(pendingSource.path, reference.path));
                boolean sameFounding = city.getCityId() != null && city.getCityId().equals(axis.cityId);
                boolean excludedTail = own && axis.aheadOf(acceptedThrough);
                boolean rollingOwn = name.endsWith(".bak") && own && !axis.aheadOf(throughMonth)
                        && city.getTimelineId() != null && axis.timelineId != null
                        && SavedTimeline.same(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                                axis.cityId, axis.timelineId, axis.pairToken);
                if (!rollingOwn && (requested || sameFounding) && (!admitted || excludedTail || retained))
                    alternatives.putIfAbsent(reference.hash, reference);
            } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("saved graph selection", candidate, damaged); unavailable[0] = true; }
        }
        return new Selection(winner, orderedAlternatives(alternatives.values()), futureOwn, unavailable[0]);
    }

    /** Keep every exact byte generation, with the most complete graph first for the singular compatibility door. */
    private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references) {
        var result = new ArrayList<>(references);
        result.sort((a, b) -> better(a.metadata, b.metadata) ? -1 : better(b.metadata, a.metadata) ? 1 : 0);
        return List.copyOf(result);
    }

    /** Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. */
    private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException {
        var hashes = new java.util.HashSet<String>();
        var pattern = java.util.regex.Pattern.compile("\\.format-([0-9]+)\\.([0-9a-f]{64})\\.original$");
        for (Path candidate : candidates) {
            var recorded = pattern.matcher(candidate.getFileName().toString());
            if (!recorded.find() || !SaveInputs.isRegularFile(candidate, LinkOption.NOFOLLOW_LINKS)) continue;
            try {
                if (Integer.parseInt(recorded.group(1)) != SaveConversions.currentFormat()
                        && recorded.group(2).equals(GameFiles.fileHash(candidate))) hashes.add(recorded.group(2));
            } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("saved graph digest", candidate, damaged); }
        }
        return hashes;
    }

    private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException {
        return OptionalReads.read("saved graph", candidate, () -> nativeCandidateRead(candidate, oldSchemaHashes)).orThrow();
    }

    private static Reference nativeCandidateRead(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException {
        String name = candidate.getFileName().toString();
        // A raw archive's schema comes from its recorded format, never from the suffix alone.
        var format = java.util.regex.Pattern.compile("\\.format-([0-9]+)\\.[0-9a-f]{64}\\.original$").matcher(name);
        if (format.find() && Integer.parseInt(format.group(1)) != SaveConversions.currentFormat()) return null;
        String hash = GameFiles.fileHash(candidate);
        if (!name.contains(".history-origin.") && oldSchemaHashes.contains(hash)) return null;
        return Reference.capture(candidate, name.startsWith(Recording.HISTORY_FILE) && !name.contains(".history-origin."), hash);
    }

    /** A readable axis can still hide a bad observation type; try the next proven generation. */
    static Recovery recover(GameFiles files, int slot, DataSave city, Reference source,
                            HistorySave parsedSource, int throughMonth) throws IOException {
        return recover(files, slot, city, source, parsedSource, throughMonth, null);
    }

    static Recovery recover(GameFiles files, int slot, DataSave city, Reference source,
                            HistorySave parsedSource, int throughMonth, Exception sourceProblem) throws IOException {
        return recover(files, slot, city, source, parsedSource, throughMonth, sourceProblem, false);
    }

    static Recovery recover(GameFiles files, int slot, DataSave city, Reference source,
                            HistorySave parsedSource, int throughMonth, Exception sourceProblem, boolean acceptedSource) throws IOException {
        java.util.Set<Path> excluded = new java.util.HashSet<>();
        if (source != null && sourceProblem != null) excluded.add(source.path);
        var alternatives = new java.util.LinkedHashMap<String, Reference>();
        boolean futureOwn = false, unavailable = false;
        while (true) {
            Selection selected = select(files, slot, city, source, throughMonth, excluded, acceptedSource);
            for (Reference reference : selected.alternatives()) alternatives.putIfAbsent(reference.hash, reference);
            futureOwn |= selected.futureOwn();
            unavailable |= selected.unavailable();
            Reference winner = selected.winner();
            if (winner == null) return new Recovery(null, orderedAlternatives(alternatives.values()), null, sourceProblem, futureOwn, unavailable);
            try {
                HistorySave history = winner == source && parsedSource != null ? parsedSource
                        : OptionalReads.read("saved graph observations", winner.path, winner::load).orThrow();
                int acceptedThrough = SavedTimeline.admittedThrough(city, winner.metadata, winner.hash, throughMonth);
                if (!history.orderedAxis() || acceptedThrough == Integer.MIN_VALUE)
                    throw new IOException("The history observations do not match their accepted metadata: " + winner.path);
                HistorySave accepted = history.cutAt(acceptedThrough);
                SavedTimeline.stamp(accepted, city);
                return new Recovery(winner, orderedAlternatives(alternatives.values()), accepted, sourceProblem, futureOwn, unavailable);
            } catch (IOException | RuntimeException damaged) {
                SaveConversions.rethrowResourceFailure(damaged);
                OptionalReads.unavailable("saved graph observations", winner.path, damaged);
                unavailable = true;
                if (winner == source) sourceProblem = damaged;
                alternatives.putIfAbsent(winner.hash, winner);
                excluded.add(winner.path);
            }
        }
    }

    static boolean better(Metadata candidate, Metadata current) {
        if (current == null) return true;
        boolean dominates = candidate.contains(current), reverse = current.contains(candidate);
        if (dominates != reverse) return dominates;
        if (candidate.represented() != current.represented()) return candidate.represented() > current.represented();
        int first = candidate.months.isEmpty() ? Integer.MAX_VALUE : candidate.months.get(0) - candidate.width(0) + 1;
        int oldFirst = current.months.isEmpty() ? Integer.MAX_VALUE : current.months.get(0) - current.width(0) + 1;
        if (first != oldFirst) return first < oldFirst;
        return candidate.lastMonth != null && (current.lastMonth == null || candidate.lastMonth > current.lastMonth);
    }

    /** A shorter branch gets its own identity before the native bundle's unchanged loss guard runs. */
    static boolean shorterAtDestination(Path history, Metadata next) throws IOException {
        for (Path generation : List.of(history, history.resolveSibling(history.getFileName() + ".bak"))) {
            Metadata prior = optional(generation, false);
            if (prior == null || !prior.axis || !prior.ordered || next.cityId == null || !next.cityId.equals(prior.cityId)) continue;
            if (owned(next, prior)) {
                // The unchanged replacement guard protects both genuinely owned generations.
                if (!next.contains(prior)) return true;
            } else if (SavePaths.same(generation, history)) {
                // A known fork excludes an ancestor's later future; a sibling backup never belongs to this prefix.
                Integer cutoff = next.timelineAncestors == null ? null
                        : next.timelineAncestors.get(SavedTimeline.effective(prior.cityId, prior.timelineId));
                if (cutoff != null && !next.contains(prior.through(cutoff))) return true;
            }
        }
        return false;
    }

    /** Refuse loss before rotating either generation; a short current must never erase a longer backup. */
    static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException {
        return checkReplacement(file, incoming, gzip, (prior, next, old) -> false);
    }

    @FunctionalInterface interface TrimPermission {
        boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException;
    }

    static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException {
        return checkReplacement(file, null, incoming, gzip, trim);
    }

    /** The native bundle checks the exact owned history metadata before replacing its city. */
    static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException {
        return checkReplacement(file, next, null, gzip, trim);
    }

    private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOException {
        Metadata current = optional(file, gzip), backup = optional(file.resolveSibling(file.getFileName() + ".bak"), gzip);
        Path[] generations = {file, file.resolveSibling(file.getFileName() + ".bak")};
        Metadata[] metadata = {current, backup};
        boolean proven = false;
        for (Metadata prior : metadata)
            proven |= prior != null && prior.axis && prior.ordered && (prior.cityId != null || prior.pairToken != null);
        // Generic storage may hold arbitrary bytes; ownership protection starts with a proven generation.
        if (!proven) return !OptionalReads.frozen(file);
        if (next == null) next = SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "staged history replacement", incoming,
                () -> read(incoming, true, gzip));
        if (!next.axis || !next.ordered) throw new IOException("The replacement history has no valid ordered month axis.");
        for (int i = 0; i < metadata.length; i++) {
            Metadata prior = metadata[i];
            if (prior != null && prior.axis && prior.ordered && owned(next, prior)
                    && !next.contains(prior) && !trim.allows(generations[i], next, prior))
                throw new IOException("The history write would discard this city's earlier recorded months; both generations were left unchanged.");
        }
        return !OptionalReads.frozen(file) && (backup == null || current != null && current.axis && current.ordered
                && owned(current, backup) && current.contains(backup));
    }

    @OptionalReads.Entry
    static Metadata optional(Path file, boolean gzip) throws IOException {
        boolean backup = file.getFileName().toString().endsWith(".bak");
        if (backup) return optionalBackup(file, gzip, file);
        OptionalReads.Read<Metadata> operation = () -> SaveInputs.notExists(file) ? null : read(file, true, gzip);
        return OptionalReads.read("saved graph", file, operation).value();
    }

    @OptionalReads.Entry
    static Metadata optionalBackup(Path file, boolean gzip, Path owner) {
        if (OptionalReads.frozen(owner)) return null;
        return OptionalReads.backup(owner, () -> OptionalReads.absent(file) ? null : read(file, true, gzip)).value();
    }

    /** The destination's old bytes, never a Save As job's incoming identity, decide preservation. */
    static boolean destinationNeedsPreservation(Path city, Path history) throws IOException {
        if (SaveInputs.notExists(history)) return false;
        if (SaveInputs.notExists(city)) return true;
        try {
            Metadata c = read(city, false), h = read(history, true);
            return c.cityMonth == null || !h.axis || !h.ordered
                    || !owned(c, h)
                    || (h.lastMonth != null && h.lastMonth > c.cityMonth)
                    || (h.latestYear != null && h.latestYear >= CityCalendar.yearOf(c.cityMonth));
        } catch (com.google.gson.stream.MalformedJsonException | java.io.EOFException
                | IllegalStateException | NumberFormatException malformed) {
            return true;
        }
    }
}
