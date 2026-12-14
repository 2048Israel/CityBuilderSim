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

    static boolean owned(String cityId, String cityToken, String historyId, String historyToken) {
        if (cityId != null && historyId != null) return cityId.equals(historyId);
        return cityToken != null && cityToken.equals(historyToken);
    }

    static boolean owned(DataSave city, HistorySave history) {
        return history != null && owned(city.getCityId(), city.getSavePairToken(),
                history.getCityId(), history.getSavePairToken());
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
        String cityId, pairToken, sourceHash;
        Integer cityMonth, lastMonth, latestYear;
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

        private void finish() {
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
    static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken) {
        if (pairToken == null) return false;
        Path city = files.saveFile(slot), history = files.historyFile(slot);
        boolean[] verified = {false};
        files.withWriteLock(city, () -> {
            try {
                String cityHash = GameFiles.fileHash(city), historyHash = GameFiles.fileHash(history);
                Metadata c = read(city, false), h = read(history, true);
                String cityAfter = GameFiles.fileHash(city), historyAfter = GameFiles.fileHash(history);
                boolean unchanged = cityHash.equals(c.sourceHash) && historyHash.equals(h.sourceHash)
                        && cityHash.equals(cityAfter) && historyHash.equals(historyAfter);
                verified[0] = unchanged && c.cityMonth != null && c.cityMonth == month
                        && java.util.Objects.equals(cityId, c.cityId) && java.util.Objects.equals(cityId, h.cityId)
                        && pairToken.equals(c.pairToken) && pairToken.equals(h.pairToken)
                        && h.endsAt(month) && !h.aheadOf(month);
                return GameFiles.Result.succeeded(city);
            } catch (IOException | RuntimeException failure) {
                SaveConversions.rethrowResourceFailure(failure);
                return GameFiles.Result.failed(city, failure);
            }
        });
        return verified[0];
    }

    @FunctionalInterface private interface Document<T> { T read(java.io.Reader reader) throws IOException; }

    private static <T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException {
        java.security.MessageDigest digest;
        try { digest = java.security.MessageDigest.getInstance("SHA-256"); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        T result;
        try (var stream = new java.security.DigestInputStream(Files.newInputStream(path), digest);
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

    private static Metadata read(java.io.Reader input, boolean history) throws IOException {
        Metadata result = new Metadata();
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
                    case "savePairToken" -> result.pairToken = json.nextString();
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
        if (history) result.finish();
        return result;
    }

    static Metadata of(HistorySave history) {
        Metadata result = new Metadata();
        result.cityId = history.getCityId(); result.pairToken = history.getSavePairToken();
        result.axis = history.getMonth() != null;
        if (!history.orderedAxis()) { result.ordered = false; return result; }
        if (result.axis) for (int i = 0; i < history.months(); i++) {
            Integer month = history.getMonth().get(i);
            if (month == null) { result.ordered = false; continue; }
            result.months.add(month); result.widths.add(history.monthsIn(i)); result.lastMonth = month;
        }
        if (history.getTradeByPartner() != null) for (var table : history.getTradeByPartner())
            if (table != null && (result.latestYear == null || table.year() > result.latestYear)) result.latestYear = table.year();
        result.finish();
        return result;
    }

    /** A converter already owns this tree; inspect its small logical axis without allocating another history DTO. */
    static Metadata of(com.google.gson.JsonObject history) {
        Metadata result = new Metadata();
        for (String field : List.of("cityId", "savePairToken")) {
            var value = history.get(field);
            if (value != null && !value.isJsonNull()) {
                if (field.equals("cityId")) result.cityId = value.getAsString();
                else result.pairToken = value.getAsString();
            }
        }
        var axis = history.get("month");
        result.axis = axis != null && !axis.isJsonNull() && axis.isJsonArray();
        if (result.axis) for (var month : axis.getAsJsonArray()) {
            if (month.isJsonNull()) { result.ordered = false; continue; }
            result.lastMonth = month.getAsBigDecimal().intValueExact(); result.months.add(result.lastMonth);
        }
        var folded = history.get("foldedMonths");
        if (folded != null && !folded.isJsonNull()) for (var width : folded.getAsJsonArray())
            result.widths.add(width.isJsonNull() ? 0 : width.getAsBigDecimal().intValueExact());
        var tables = history.get("tradeByPartner");
        if (tables != null && !tables.isJsonNull()) for (var table : tables.getAsJsonArray()) {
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

        @FunctionalInterface interface HistoryReader { HistorySave read(Path source) throws IOException; }

        private Reference(Path path, String hash, boolean gzip, Metadata metadata) {
            this(path, hash, gzip, metadata, null);
        }

        private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation) {
            this.path = path; this.hash = hash; this.gzip = gzip; this.metadata = metadata;
            this.interpretation = interpretation;
        }

        static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation) throws IOException {
            if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isDirectory(path.toAbsolutePath().getParent(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Not a history file: " + path);
            verifiedRead(path, false, hash, reader -> {
                var json = new JsonReader(reader);
                json.skipValue();
                if (json.peek() != JsonToken.END_DOCUMENT) throw new IOException("Trailing content after retained history");
                return null;
            });
            return new Reference(path.toAbsolutePath().normalize(), hash, false, metadata, interpretation);
        }

        static Reference capture(Path path, boolean gzip) throws IOException {
            if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isDirectory(path.toAbsolutePath().getParent(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Not a history file: " + path);
            String hash = GameFiles.fileHash(path);
            String name = path.getFileName().toString();
            if (name.endsWith(".original") && !name.endsWith("." + hash + ".original"))
                throw new IOException("The history original is damaged: " + path);
            Metadata metadata = verifiedRead(path, gzip, hash, reader -> read(reader, true));
            metadata.sourceHash = hash;
            return new Reference(path.toAbsolutePath().normalize(), hash, gzip, metadata);
        }

        private Path resolve() throws IOException {
            if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(path))) return path;
            // The first authorized overwrite creates an immutable original; keep following the exact bytes.
            {
                String stem = path.getFileName().toString();
                List<Path> retained = new ArrayList<>(originals(path.getParent(), stem));
                if (stem.endsWith(".bak")) retained.addAll(originals(path.getParent(), stem.substring(0, stem.length() - 4)));
                for (Path original : retained) {
                    String name = original.getFileName().toString();
                    if (name.endsWith("." + hash + ".original")
                            && Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) && hash.equals(GameFiles.fileHash(original))) return original;
                }
            }
            throw new IOException("The history input changed while reading " + path);
        }

        void verify() throws IOException { resolve(); }

        HistorySave load() throws IOException {
            Path current = resolve();
            HistorySave history = interpretation != null ? interpretation.read(current) : verifiedRead(current, gzip, hash, reader -> {
                var json = new JsonReader(reader);
                HistorySave loaded = new com.google.gson.Gson().fromJson(json, HistorySave.class);
                if (loaded == null || json.peek() != JsonToken.END_DOCUMENT)
                    throw new IOException("The history file is empty or damaged: " + current);
                return loaded;
            });
            if (!history.orderedAxis()) throw new IOException("The history axis is damaged: " + current);
            return history;
        }
    }

    private static boolean originalName(String stem, String name) {
        if (!name.startsWith(stem + ".")) return false;
        String tail = name.substring(stem.length());
        return tail.matches("\\.format-[0-9]+\\.[0-9a-f]{64}\\.original")
                || tail.matches("\\.unreadable-history\\.[0-9a-f]{64}\\.original");
    }

    private static List<Path> originals(Path folder, String stem) throws IOException {
        List<Path> found = new ArrayList<>();
        try (var entries = Files.newDirectoryStream(folder, stem + ".*.original")) {
            for (Path entry : entries) if (originalName(stem, entry.getFileName().toString())) found.add(entry);
        }
        found.sort(java.util.Comparator.naturalOrder());
        return found;
    }

    /** Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. */
    static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException {
        var paths = new java.util.LinkedHashSet<Path>();
        paths.add(files.historyFile(slot));
        Path recordings = files.recordingsDirectory().toAbsolutePath().normalize();
        if (Recording.isId(recordingId)) addGraphPaths(paths, recordings.resolve(recordingId), Recording.HISTORY_FILE);
        for (int s = GameFiles.AUTOSAVE_SLOT; s <= GameFiles.SLOT_COUNT; s++) {
            Path history = files.historyFile(s);
            addGraphPaths(paths, history.toAbsolutePath().getParent(), history.getFileName().toString());
        }
        if (Files.isDirectory(recordings, LinkOption.NOFOLLOW_LINKS)) try (var folders = Files.list(recordings)) {
            for (Path folder : folders.sorted().toList())
                if (Recording.isId(folder.getFileName().toString()) && Files.isDirectory(folder, LinkOption.NOFOLLOW_LINKS))
                    addGraphPaths(paths, folder, Recording.HISTORY_FILE);
        }
        return List.copyOf(paths);
    }

    private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException {
        if (!Files.isDirectory(folder, LinkOption.NOFOLLOW_LINKS)) return;
        paths.add(folder.resolve(stem)); paths.add(folder.resolve(stem + ".bak"));
        paths.addAll(originals(folder, stem));
    }

    record Selection(Reference winner, Reference earlier) { }
    record Recovery(Reference winner, Reference earlier, HistorySave history, Exception sourceProblem) { }

    static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException {
        return select(files, slot, city, source, city.getMonth());
    }

    static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException {
        return select(files, slot, city, source, throughMonth, java.util.Set.of());
    }

    private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth,
                                    java.util.Set<Path> excluded) throws IOException {
        Reference winner = null, earlier = null;
        Metadata useful = null;
        Path sourcePath = files.historyFile(slot).toAbsolutePath().normalize();
        for (Path candidate : candidates(files, slot, city.getRecordingId())) {
            if (excluded.contains(candidate.toAbsolutePath().normalize())) continue;
            if (!Files.isRegularFile(candidate, LinkOption.NOFOLLOW_LINKS)) continue;
            try {
                Reference reference = source != null && candidate.toAbsolutePath().normalize().equals(source.path) ? source
                        : Reference.capture(candidate, candidate.getFileName().toString().startsWith(Recording.HISTORY_FILE));
                Metadata axis = reference.metadata;
                if (!axis.axis || !axis.ordered) continue;
                boolean own = owned(city.getCityId(), city.getSavePairToken(), axis.cityId, axis.pairToken);
                if (own) {
                    Metadata cut = axis.through(throughMonth);
                    if (better(cut, useful)) { winner = reference; useful = cut; }
                }
                if ((!own || axis.aheadOf(throughMonth) || reference.path.getFileName().toString().contains(".unreadable-history."))
                        && reference.path.getParent().equals(sourcePath.getParent())
                        && reference.path.getFileName().toString().startsWith(sourcePath.getFileName().toString())
                        && (earlier == null || better(axis, earlier.metadata))) earlier = reference;
            } catch (IOException | RuntimeException damaged) { SaveConversions.rethrowResourceFailure(damaged); }
        }
        return new Selection(winner, earlier);
    }

    /** A readable axis can still hide a bad observation type; try the next proven generation. */
    static Recovery recover(GameFiles files, int slot, DataSave city, Reference source,
                            HistorySave parsedSource, int throughMonth) throws IOException {
        return recover(files, slot, city, source, parsedSource, throughMonth, null);
    }

    static Recovery recover(GameFiles files, int slot, DataSave city, Reference source,
                            HistorySave parsedSource, int throughMonth, Exception sourceProblem) throws IOException {
        java.util.Set<Path> excluded = new java.util.HashSet<>();
        if (source != null && sourceProblem != null) excluded.add(source.path);
        Reference earlier = null;
        while (true) {
            Selection selected = select(files, slot, city, source, throughMonth, excluded);
            if (selected.earlier() != null) earlier = selected.earlier();
            Reference winner = selected.winner();
            if (winner == null) return new Recovery(null, earlier, null, sourceProblem);
            try {
                HistorySave history = winner == source && parsedSource != null ? parsedSource : winner.load();
                if (!history.orderedAxis() || !owned(city, history))
                    throw new IOException("The history observations do not match their accepted metadata: " + winner.path);
                return new Recovery(winner, earlier, history, sourceProblem);
            } catch (IOException | RuntimeException damaged) {
                SaveConversions.rethrowResourceFailure(damaged);
                if (winner == source) sourceProblem = damaged;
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

    /** Refuse loss before rotating either generation; a short current must never erase a longer backup. */
    static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException {
        return checkReplacement(file, incoming, gzip, (prior, next, old) -> false);
    }

    @FunctionalInterface interface TrimPermission {
        boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException;
    }

    static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException {
        if (Files.notExists(file) && Files.notExists(file.resolveSibling(file.getFileName() + ".bak"))) return true;
        Metadata current = optional(file, gzip), backup = optional(file.resolveSibling(file.getFileName() + ".bak"), gzip);
        Path[] generations = {file, file.resolveSibling(file.getFileName() + ".bak")};
        Metadata[] metadata = {current, backup};
        boolean proven = false;
        for (Metadata prior : metadata)
            proven |= prior != null && prior.axis && prior.ordered && (prior.cityId != null || prior.pairToken != null);
        // Generic storage may hold arbitrary bytes; ownership protection starts with a proven generation.
        if (!proven) return true;
        Metadata next = read(incoming, true, gzip);
        if (!next.axis || !next.ordered) throw new IOException("The replacement history has no valid ordered month axis.");
        for (int i = 0; i < metadata.length; i++) {
            Metadata prior = metadata[i];
            if (prior != null && prior.axis && prior.ordered && owned(next.cityId, next.pairToken, prior.cityId, prior.pairToken)
                    && !next.contains(prior) && !trim.allows(generations[i], next, prior))
                throw new IOException("The history write would discard this city's earlier recorded months; both generations were left unchanged.");
        }
        return backup == null || current != null && current.axis && current.ordered
                && owned(current.cityId, current.pairToken, backup.cityId, backup.pairToken) && current.contains(backup);
    }

    private static Metadata optional(Path file, boolean gzip) throws IOException {
        if (Files.notExists(file)) return null;
        try { return read(file, true, gzip); }
        catch (com.google.gson.stream.MalformedJsonException | java.io.EOFException | java.util.zip.ZipException damaged) { return null; }
        catch (RuntimeException damaged) { SaveConversions.rethrowResourceFailure(damaged); return null; }
    }

    /** The destination's old bytes, never a Save As job's incoming identity, decide preservation. */
    static boolean destinationNeedsPreservation(Path city, Path history) throws IOException {
        if (Files.notExists(history)) return false;
        if (Files.notExists(city)) return true;
        try {
            Metadata c = read(city, false), h = read(history, true);
            return c.cityMonth == null || !h.axis || !h.ordered
                    || !owned(c.cityId, c.pairToken, h.cityId, h.pairToken)
                    || (h.lastMonth != null && h.lastMonth > c.cityMonth)
                    || (h.latestYear != null && h.latestYear >= CityCalendar.yearOf(c.cityMonth));
        } catch (com.google.gson.stream.MalformedJsonException | java.io.EOFException
                | IllegalStateException | NumberFormatException malformed) {
            return true;
        }
    }
}
