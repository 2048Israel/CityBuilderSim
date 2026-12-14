package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;

/** The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
 * WHY: a founding identity alone lets an abandoned future grow back into a rewound city. */
final class SavedTimeline {
    private SavedTimeline() { }

    /** Only identity and branch proof cross the replay graph boundary, never a city snapshot. */
    record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month) {
        Context { ancestors = ancestors == null ? Map.of() : Map.copyOf(ancestors); }
    }

    static String effective(String city, String timeline) { return timeline == null ? city : timeline; }

    static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken) {
        String own = effective(city, timeline), other = effective(otherCity, otherTimeline);
        if (own != null && other != null)
            return java.util.Objects.equals(city, otherCity) && own.equals(other);
        return timeline == null && otherTimeline == null && token != null && token.equals(otherToken);
    }

    static int through(DataSave city, SavedHistory.Metadata history, int requested) {
        return through(city.getCityId(), city.getTimelineId(), city.getSavePairToken(), city.getTimelineAncestors(), history, requested);
    }

    static int through(Context city, SavedHistory.Metadata history, int requested) {
        return through(city.cityId(), city.timelineId(), city.pairToken(), city.ancestors(), history, requested);
    }

    private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors,
                               SavedHistory.Metadata history, int requested) {
        if (same(cityId, timelineId, token,
                history.cityId, history.timelineId, history.pairToken)) return requested;
        if (!java.util.Objects.equals(cityId, history.cityId)) return Integer.MIN_VALUE;
        Integer cutoff = ancestors.get(effective(history.cityId, history.timelineId));
        return cutoff == null ? Integer.MIN_VALUE : Math.min(requested, cutoff);
    }

    static void stamp(HistorySave history, DataSave city) {
        history.setCityId(city.getCityId());
        history.setTimeline(city.getTimelineId(), city.getTimelineAncestors());
    }

    static void stamp(HistorySave history, Context city) {
        history.setCityId(city.cityId());
        history.setTimeline(city.timelineId(), city.ancestors());
    }

    static void fork(DataSave city) {
        Map<String, Integer> ancestry = new TreeMap<>();
        city.getTimelineAncestors().forEach((id, cutoff) -> ancestry.put(id, Math.min(cutoff, city.getMonth())));
        ancestry.merge(effective(city.getCityId(), city.getTimelineId()), city.getMonth(), Math::min);
        city.setTimeline(java.util.UUID.randomUUID().toString(), ancestry);
    }

    /** Immutable proof of one native accepted prefix; the source may disappear after a Save As. */
    static final class Origin {
        final String sourceHash, snapshotHash, cityId, timelineId;
        final int throughMonth;
        private final transient HistorySave snapshot;
        private final transient SavedHistory.Reference reference;

        private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference) {
            this.sourceHash = sourceHash; this.snapshotHash = hash;
            this.cityId = city.getCityId(); this.timelineId = city.getTimelineId(); this.throughMonth = city.getMonth();
            this.snapshot = snapshot; this.reference = reference;
        }

        static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException {
            HistorySave nativeHistory = history.cutAt(city.getMonth());
            stamp(nativeHistory, city);
            return new Origin(sourceHash, hash(nativeHistory), city, nativeHistory, null);
        }

        Origin resolved(SavedHistory.Reference nativeReference, DataSave city) {
            return new Origin(this, nativeReference);
        }

        private Origin(Origin origin, SavedHistory.Reference reference) {
            sourceHash = origin.sourceHash; snapshotHash = origin.snapshotHash; cityId = origin.cityId;
            timelineId = origin.timelineId; throughMonth = origin.throughMonth;
            snapshot = null; this.reference = reference;
        }

        HistorySave load() throws IOException {
            HistorySave loaded = snapshot != null ? snapshot : reference != null ? reference.load() : null;
            if (loaded == null || !snapshotHash.equals(hash(loaded)))
                throw new IOException("The accepted native history origin is missing or damaged.");
            return loaded;
        }

        void write(Path target) throws IOException {
            try (var out = java.nio.file.Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
                new Gson().toJson(load(), out);
            }
        }
    }

    private static String hash(HistorySave history) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (var out = new OutputStreamWriter(new DigestOutputStream(OutputStream.nullOutputStream(), digest), StandardCharsets.UTF_8)) {
                new Gson().toJson(history, out);
            }
            return java.util.HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
}
