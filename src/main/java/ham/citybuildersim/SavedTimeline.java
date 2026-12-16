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
    record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month,
                   java.util.Set<String> originHashes, java.util.Set<HistoryWitness> historyWitnesses) {
        Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month) {
            this(cityId, timelineId, pairToken, ancestors, month, java.util.Set.of(), java.util.Set.of());
        }
        Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month, java.util.Set<String> hashes) {
            this(cityId, timelineId, pairToken, ancestors, month, hashes, java.util.Set.of());
        }
        Context {
            ancestors = ancestors == null ? Map.of() : Map.copyOf(ancestors);
            originHashes = originHashes == null ? java.util.Set.of() : java.util.Set.copyOf(originHashes);
            historyWitnesses = historyWitnesses == null ? java.util.Set.of() : java.util.Set.copyOf(historyWitnesses);
        }
    }

    /** A complete native load binds this checkpoint's random pair token to exact accepted history bytes. */
    record HistoryWitness(String hash, String cityId, String timelineId, String pairToken, int month) {
        boolean matches(Context checkpoint) {
            return pairToken != null && pairToken.equals(checkpoint.pairToken()) && month == checkpoint.month()
                    && java.util.Objects.equals(cityId, checkpoint.cityId())
                    && java.util.Objects.equals(timelineId, checkpoint.timelineId());
        }
    }

    /** The exact city accepted by a load, independently of its optional graphs. */
    record Loaded(Context city, String cityHash) { }
    record Ticket(Session session, long ordinal, Context city) { }
    private record Projection(Context city, Origin origin, long publishedOrdinal, Context shared,
                              SavedGenerations.Generation expected, boolean originRequired, Path namespace) { }

    static Context context(DataSave city) {
        return new Context(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                city.getTimelineAncestors(), city.getMonth(), city.getHistoryOriginHashes(), city.getHistoryWitnesses());
    }

    static Context context(SavedHistory.Metadata city, int month) {
        return new Context(city.cityId == null ? city.legacyCityId : city.cityId, city.timelineId, city.pairToken,
                city.timelineAncestors, month, city.originHashes, city.historyWitnesses);
    }

    /** One live game's private branch. Only owned snapshots enter its writer monitor. */
    static final class Session {
        private record Source(Origin origin, boolean frozen) { }
        final Loaded loaded;
        private final Context initial;
        private final java.util.concurrent.atomic.AtomicReference<Source> source;
        private final java.util.concurrent.atomic.AtomicLong ordinals = new java.util.concurrent.atomic.AtomicLong();
        private final Object writer = new Object();
        private final String writerId = java.util.UUID.randomUUID().toString();
        private final String recordingId;
        private final boolean historyRepairFork;
        private volatile Path authority;
        private volatile Path recordingSource;
        private volatile boolean archiveReady;
        private volatile Origin releasedSource;
        private volatile Projection projection;
        private SavedGenerations.Generation resolvedHead;

        Session(DataSave city, String cityHash, boolean fromLoad) {
            this(city, cityHash, fromLoad, false);
        }

        Session(DataSave city, String cityHash, boolean fromLoad, boolean historyRepairFork) {
            initial = context(city);
            loaded = fromLoad ? new Loaded(initial, cityHash) : null;
            recordingId = city.getRecordingId();
            this.historyRepairFork = historyRepairFork;
            Origin accepted = city.getHistoryOrigin();
            source = new java.util.concurrent.atomic.AtomicReference<>(new Source(
                    accepted != null && accepted.materialized() ? accepted : null, false));
        }

        Ticket reserve(DataSave city) {
            Origin accepted = city.getHistoryOrigin();
            if (!source.get().frozen() && accepted != null && accepted.materialized())
                source.updateAndGet(prior -> prior.frozen() ? prior : new Source(accepted, false));
            return new Ticket(this, ordinals.incrementAndGet(), context(city));
        }
        Object writer() { return writer; }
        void authority(Path root, Path recording) {
            if (projection != null) throw new IllegalStateException("The write session has already begun.");
            authority = requiredAuthority(root);
            recordingSource = recording == null ? null : OptionalReads.read("recording namespace", recording,
                    () -> SavePaths.canonical(recording)).value();
        }
        private Path requiredAuthority(Path root) { return SavePaths.currentOutput(root); }
        Origin sourceOrigin() {
            Origin origin = source.get().origin();
            return origin == releasedSource ? null : origin;
        }
        void originCovered(Origin covered) {
            Source accepted = source.get();
            if (accepted.origin() == covered) {
                Origin released = covered.withoutPin();
                releasedSource = released;
                source.set(new Source(released, accepted.frozen()));
            }
            Projection active = projection;
            if (active != null && active.origin() == covered)
                projection = new Projection(active.city(), null, active.publishedOrdinal(), active.shared(),
                        active.expected(), active.originRequired(), active.namespace());
        }
        private String sourceHash() {
            Origin accepted = source.get().origin();
            return accepted == null ? null : accepted.sourceHash;
        }
        boolean needsOrigin() { return !archiveReady; }
        boolean requiresOrigin() {
            Projection active = projection;
            return historyRepairFork || active != null && active.originRequired();
        }

        @OptionalReads.Entry
        private Path recording(Path root) {
            return OptionalReads.read("recording namespace", root, () -> Recording.isId(recordingId)
                    ? SavePaths.canonical(root.resolve(GameFiles.RECORDINGS_FOLDER).resolve(recordingId)) : null).value();
        }

        private Projection activate(Ticket ticket, SavedGenerations heads, boolean archival) throws IOException {
            Projection active = projection;
            Context branch = active == null ? initial : active.city();
            SavedGenerations.Generation current = heads.current(branch, active == null ? loaded : null, recording(heads.authority()));
            if (current == null && authority != null) {
                Context sourceBranch = branch;
                Loaded accepted = active == null ? loaded : null;
                current = OptionalReads.read("saved source generation", authority, () ->
                        new SavedGenerations(authority, true).current(sourceBranch, accepted,
                                recordingSource != null ? recordingSource : recording(authority))).value();
            }
            resolvedHead = current;
            if (active == null) {
                source.updateAndGet(prior -> prior.frozen() ? prior : new Source(prior.origin(), true));
                // Complete copied folders and restored backups are indistinguishable from moves.
                // Each loaded sitting therefore branches at its exact accepted month, wherever it writes.
                boolean continuation = loaded == null && !historyRepairFork && (current == null || !current.unresolved());
                branch = continuation ? initial : child(initial, initial.month());
                Origin accepted = continuation || loaded != null && !historyRepairFork ? sourceOrigin() : null;
                active = new Projection(branch, accepted, 0, initial, continuation ? current : null,
                        historyRepairFork || loaded == null && !continuation, heads.authority());
                projection = active;
            } else if ((ticket.ordinal() > active.publishedOrdinal() || !archival && ticket.ordinal() == active.publishedOrdinal()) && current != null
                    && !writerId.equals(current.writer()) && !current.same(active.expected())) {
                branch = child(active.city(), active.shared().month());
                active = new Projection(branch, null, active.publishedOrdinal(), active.shared(), null, true, heads.authority());
                archiveReady = false;
                projection = active;
            }
            return active;
        }

        private Projection repairUnavailableOrigin(Projection active, HistorySave history, int month) {
            Origin origin = active.origin();
            if (origin == null || history == null) return active;
            Origin secured = origin.secured();
            if (secured != null) {
                if (secured != origin) {
                    source.updateAndGet(prior -> prior.origin() == origin ? new Source(secured, prior.frozen()) : prior);
                    active = new Projection(active.city(), secured, active.publishedOrdinal(), active.shared(),
                            active.expected(), active.originRequired(), active.namespace());
                    projection = active;
                }
                return active;
            }
            // The live observations remain owned even when their optional earlier backing disappears.
            if (source.get().origin() == origin) releasedSource = origin;
            Context branch = child(active.city(), Math.min(month, active.shared().month()));
            Projection repaired = new Projection(branch, null, active.publishedOrdinal(), active.shared(),
                    null, true, active.namespace());
            projection = repaired;
            archiveReady = false;
            return repaired;
        }

        /** Called under writer(), before any city replacement. Old native outputs own a separate branch. */
        SavedGenerations.Publication nativeSnapshot(Ticket ticket, DataSave city, HistorySave history,
                                                   SavedGenerations heads, int slot) throws IOException {
            Projection active = repairUnavailableOrigin(activate(ticket, heads, false), history, city.getMonth());
            Context writtenBranch = active.city();
            if (ticket.ordinal() >= active.publishedOrdinal()
                    && (active.publishedOrdinal() > 0 || same(initial.cityId(), initial.timelineId(), initial.pairToken(),
                            active.city().cityId(), active.city().timelineId(), active.city().pairToken()))
                    && Boolean.TRUE.equals(OptionalReads.read("destination saved graphs", heads.authority(), () -> {
                        GameFiles destination = new GameFiles(heads.authority(), heads.authority().resolve("no-legacy"));
                        return SavedHistory.shorterAtDestination(destination.historyFile(slot), ofBranch(history, writtenBranch));
                    }).value())) {
                Context branch = child(active.city(), city.getMonth());
                active = new Projection(branch, null, active.publishedOrdinal(), active.shared(), null, true, heads.authority());
                projection = active;
                archiveReady = false;
            }
            boolean stale = ticket.ordinal() < active.publishedOrdinal();
            Context identity = stale ? child(active.city(), city.getMonth()) : active.city();
            city.setCityId(identity.cityId());
            city.setTimeline(identity.timelineId(), identity.ancestors());
            stamp(history, city);
            Origin origin = stale || active.origin() == null && active.originRequired()
                    ? Origin.capture(sourceHash(), city, history) : active.origin();
            city.setHistoryOrigin(origin);
            if (!stale && origin != active.origin())
                projection = new Projection(active.city(), origin, active.publishedOrdinal(), active.shared(), active.expected(), active.originRequired(), active.namespace());
            return publication(ticket, city, heads, false);
        }

        /** Publication precedes the semantic afterCity cut, even when its hook throws Error. */
        void cityPublished(Ticket ticket, DataSave city, SavedGenerations.Publication publication) {
            Projection active = projection;
            if (active != null && publication != null && publication.generation() != null
                    && java.util.Objects.equals(active.city().timelineId(), city.getTimelineId())) {
                authority = publication.authority();
                recordingSource = recording(authority);
                projection = new Projection(active.city(), active.origin(), Math.max(active.publishedOrdinal(), ticket.ordinal()),
                        context(city), publication.generation(), active.originRequired(), publication.authority());
            }
        }

        /** Recorded months are ordered model snapshots, even when a native job overtook one. */
        Origin archive(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, Path folder) throws IOException {
            Projection active = repairUnavailableOrigin(activate(ticket, heads, true), history, ticket.city().month());
            if (city != null) {
                city.setCityId(active.city().cityId());
                city.setTimeline(active.city().timelineId(), active.city().ancestors());
            }
            if (history != null) stamp(history, active.city());
            Origin origin = active.origin();
            boolean prefixKept = archiveReady || !active.originRequired() && Recording.hasPrefix(folder, history, active.shared());
            if (origin == null && !prefixKept) {
                if (history == null) throw new IOException("The recording's first native history is unavailable.");
                DataSave descriptor = city == null ? new DataSave() : city;
                if (city == null) {
                    descriptor.setCityId(active.city().cityId());
                    descriptor.setTimeline(active.city().timelineId(), active.city().ancestors());
                    descriptor.setMonth(ticket.city().month());
                }
                origin = Origin.capture(sourceHash(), descriptor, history);
                projection = new Projection(active.city(), origin, active.publishedOrdinal(), active.shared(), active.expected(), true, active.namespace());
            }
            if (city != null) city.setHistoryOrigin(origin);
            return origin;
        }

        void archivePublished() { archiveReady = true; }

        SavedGenerations.Publication publication(Ticket ticket, DataSave city, SavedGenerations heads, boolean archival) throws IOException {
            Projection active = projection;
            if (archival && active != null && ticket.ordinal() < active.publishedOrdinal()) return null;
            if (archival && active != null && ticket.ordinal() == active.publishedOrdinal() && resolvedHead != null
                    && (!writerId.equals(resolvedHead.writer()) || ticket.ordinal() != resolvedHead.ordinal())) return null;
            Context identity = context(city);
            SavedGenerations.Generation prior = active != null && active.expected() != null
                    && java.util.Objects.equals(active.expected().city().timelineId(), identity.timelineId()) ? active.expected() : null;
            return heads.publication(identity, writerId, ticket.ordinal(), prior);
        }

        /** Model-thread projection never reaches into a writer's owned DTOs. */
        void project(DataSave city, HistorySave history) {
            Projection active = projection;
            if (active == null) return;
            city.setTimeline(active.city().timelineId(), active.city().ancestors());
            city.setHistoryOrigin(active.origin());
            if (!java.util.Objects.equals(history.getCityId(), city.getCityId())
                    || !java.util.Objects.equals(history.getTimelineId(), city.getTimelineId())
                    || !history.getTimelineAncestors().equals(city.getTimelineAncestors())) stamp(history, city);
        }

        private static SavedHistory.Metadata ofBranch(HistorySave history, Context branch) {
            SavedHistory.Metadata metadata = SavedHistory.of(history);
            metadata.cityId = branch.cityId(); metadata.timelineId = branch.timelineId();
            metadata.timelineAncestors = branch.ancestors();
            return metadata;
        }
    }

    private static Context child(Context parent, int month) {
        Map<String, Integer> ancestors = new TreeMap<>();
        parent.ancestors().forEach((id, cutoff) -> ancestors.put(id, Math.min(cutoff, month)));
        String previous = effective(parent.cityId(), parent.timelineId());
        if (previous != null) ancestors.merge(previous, month, Math::min);
        return new Context(parent.cityId(), java.util.UUID.randomUUID().toString(), parent.pairToken(), ancestors, month,
                parent.originHashes(), parent.historyWitnesses());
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

    /** A lineage bound gives a date, while only the accepted content gives permission to import observations. */
    static int admittedThrough(Context city, SavedHistory.Metadata history, String hash, int requested) {
        int cutoff = through(city, history, requested);
        return cutoff == Integer.MIN_VALUE || same(city.cityId(), city.timelineId(), city.pairToken(),
                history.cityId, history.timelineId, history.pairToken) || hash != null && city.originHashes().contains(hash)
                ? cutoff : Integer.MIN_VALUE;
    }

    static int admittedThrough(DataSave city, SavedHistory.Metadata history, String hash, int requested) {
        return admittedThrough(context(city), history, hash, requested);
    }

    static boolean descendsFrom(Context descendant, Context checkpoint, int month) {
        if (descendant == null || checkpoint == null || !java.util.Objects.equals(descendant.cityId(), checkpoint.cityId())) return false;
        if (same(descendant.cityId(), descendant.timelineId(), descendant.pairToken(),
                checkpoint.cityId(), checkpoint.timelineId(), checkpoint.pairToken())) return true;
        Integer cutoff = descendant.ancestors().get(effective(checkpoint.cityId(), checkpoint.timelineId()));
        if (cutoff == null || month > cutoff) return false;
        return descendant.historyWitnesses().stream().anyMatch(witness -> witness.matches(checkpoint)
                && descendant.originHashes().contains(witness.hash()));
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
        private final transient SavedHistory.Reference pinned;

        private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference) {
            this.sourceHash = sourceHash; this.snapshotHash = hash;
            this.cityId = city.getCityId(); this.timelineId = city.getTimelineId(); this.throughMonth = city.getMonth();
            this.snapshot = snapshot; this.reference = reference; this.pinned = null;
        }

        static java.util.Set<String> hashes(Origin origin) {
            if (origin == null) return java.util.Set.of();
            var hashes = new java.util.LinkedHashSet<String>();
            if (origin.sourceHash != null) hashes.add(origin.sourceHash);
            if (origin.snapshotHash != null) hashes.add(origin.snapshotHash);
            return java.util.Set.copyOf(hashes);
        }

        static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException {
            HistorySave nativeHistory = history.cutAt(city.getMonth());
            stamp(nativeHistory, city);
            return new Origin(sourceHash, hash(nativeHistory), city, nativeHistory, null);
        }

        Origin resolved(SavedHistory.Reference nativeReference, DataSave city) throws IOException {
            if (!java.util.Objects.equals(cityId, city.getCityId()) || throughMonth > city.getMonth()
                    || SavedTimeline.through(city, nativeReference.metadata, throughMonth) < throughMonth
                    || !snapshotHash.equals(nativeReference.hash)
                    || !java.util.Objects.equals(cityId, nativeReference.metadata.cityId)
                    || !java.util.Objects.equals(effective(cityId, timelineId),
                            effective(nativeReference.metadata.cityId, nativeReference.metadata.timelineId)))
                throw new IOException("The native history origin does not belong to this saved city.");
            return new Origin(this, nativeReference);
        }

        private Origin(Origin origin, SavedHistory.Reference reference) {
            this(origin, reference, null);
        }

        private Origin(Origin origin, SavedHistory.Reference reference, SavedHistory.Reference pinned) {
            sourceHash = origin.sourceHash; snapshotHash = origin.snapshotHash; cityId = origin.cityId;
            timelineId = origin.timelineId; throughMonth = origin.throughMonth;
            snapshot = null; this.reference = reference; this.pinned = pinned;
        }

        boolean materialized() { return snapshot != null || reference != null; }
        boolean inMemory() { return snapshot != null; }
        /** Own exact bytes before publication; coverage still has to verify the original source. */
        Origin secured() {
            if (snapshot != null || pinned != null) return this;
            if (reference == null) return null;
            return OptionalReads.read("accepted history origin acquisition", reference.path,
                    () -> new Origin(this, reference, reference.pinExact(new SavedHistory.Pins()))).value();
        }
        private Origin withoutPin() { return pinned == null ? this : new Origin(this, reference); }
        boolean coveredBy(SavedHistory.Coverage coverage) throws IOException {
            return reference != null && coverage != null && coverage.covers(reference);
        }

        HistorySave load() throws IOException {
            HistorySave loaded = snapshot != null ? snapshot : pinned != null ? pinned.load() : reference != null ? reference.load() : null;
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
