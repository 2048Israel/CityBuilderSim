package ham.citybuildersim;

import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The one failure boundary for optional saved observations and backup discovery. */
final class OptionalReads {
    private OptionalReads() { }
    @Retention(RetentionPolicy.CLASS) @interface Entry { }
    @FunctionalInterface interface Read<T> { T read() throws IOException; }
    record Issue(Path path, String purpose, String detail) { }
    record Outcome<T>(T value, Issue issue, IOException problem) {
        boolean available() { return issue == null; }
        T orThrow() throws IOException { if (problem != null) throw problem; return value; }
    }
    private static final int LIMIT = 16;
    private static final ThreadLocal<State> ACTIVE = new ThreadLocal<>();
    private static final class State {
        final Set<Issue> issues = new LinkedHashSet<>();
        final Set<Path> frozen = new LinkedHashSet<>(), checked = new LinkedHashSet<>();
        boolean freezeAll;
    }
    static final class Scope implements AutoCloseable {
        private final State previous = ACTIVE.get();
        private final State state = previous == null ? new State() : previous;
        Scope() { ACTIVE.set(state); }
        List<Issue> issues() { return List.copyOf(state.issues); }
        public void close() { if (previous == null) ACTIVE.remove(); else ACTIVE.set(previous); }
    }
    static Scope scope() { return new Scope(); }
    static <T> Outcome<T> read(String purpose, Path path, Read<T> operation) {
        // Keep the entire parser, including lazy reads and validation, inside the optional role.
        try (SaveInputs.Scope inputs = SaveInputs.optionalBoundary(purpose, path, operation::read)) {
            return new Outcome<>(operation.read(), null, null);
        }
        catch (IOException | RuntimeException failure) {
            SaveConversions.rethrowResourceFailure(failure);
            String detail = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
            if (detail.length() > 512) detail = detail.substring(0, 512);
            Issue issue = new Issue(path, purpose, detail);
            State state = ACTIVE.get();
            if (state == null || admit(state.issues, issue))
                System.out.println("The " + purpose + " could not be read and was left unchanged: " + path + " - " + issue.detail());
            return new Outcome<>(null, issue, failure instanceof IOException io ? io : new IOException(issue.detail(), failure));
        }
    }
    static <T> Outcome<T> backup(Path target, Read<T> operation) {
        Outcome<T> result = read("backup", target, operation);
        if (!result.available()) freeze(target);
        return result;
    }

    static void unavailable(String purpose, Path path, Exception failure) {
        read(purpose, path, () -> {
            if (failure instanceof IOException io) throw io;
            if (failure instanceof RuntimeException runtime) throw runtime;
            throw new IOException(failure);
        });
    }
    private static Path key(Path target) throws IOException {
        Path physical = SaveInputs.canonical(target);
        String name = physical.getFileName().toString();
        if (name.endsWith(".bak")) name = name.substring(0, name.length() - 4);
        if (name.endsWith(".backup-pending.json")) name = name.substring(0, name.length() - 20);
        for (String suffix : List.of("-history.json", "-map.bin", ".json"))
            if (name.endsWith(suffix)) { name = name.substring(0, name.length() - suffix.length()); break; }
        return physical.resolveSibling(name);
    }
    private static Path identity(State state, Path target) {
        var resolved = read("backup identity", target, () -> key(target));
        if (!resolved.available()) state.freezeAll = true;
        return resolved.value();
    }
    static void freeze(Path target) {
        State state = ACTIVE.get();
        if (state == null) return;
        Path identity = identity(state, target);
        if (identity == null || state.frozen.size() >= LIMIT) state.freezeAll = true;
        else state.frozen.add(identity);
    }
    static boolean frozen(Path target) {
        State state = ACTIVE.get();
        if (state == null) return false;
        Path identity = identity(state, target);
        return state.freezeAll || state.frozen.contains(identity);
    }
    static boolean firstBackupProbe(Path target) {
        State state = ACTIVE.get();
        if (state == null) return true;
        Path identity = identity(state, target);
        if (state.freezeAll) return false;
        if (state.checked.size() >= LIMIT && !state.checked.contains(identity)) { state.freezeAll = true; return false; }
        return state.checked.add(identity);
    }
    static void freezeAllBackups() { State state = ACTIVE.get(); if (state != null) state.freezeAll = true; }

    static boolean absent(Path file) throws IOException {
        if (SaveInputs.notExists(file, LinkOption.NOFOLLOW_LINKS)) return true;
        if (!SaveInputs.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) throw new IOException("The optional file is unavailable: " + file);
        return false;
    }
    static boolean missingDirectory(Path folder) throws IOException {
        if (SaveInputs.notExists(folder, LinkOption.NOFOLLOW_LINKS)) return true;
        if (!SaveInputs.isDirectory(folder, LinkOption.NOFOLLOW_LINKS)) throw new IOException("The optional folder is unavailable: " + folder);
        return false;
    }
    static List<Issue> merge(List<Issue> first, List<Issue> second) {
        var merged = new LinkedHashSet<Issue>();
        for (Issue issue : first) admit(merged, issue);
        for (Issue issue : second) admit(merged, issue);
        return List.copyOf(merged);
    }
    private static boolean admit(Set<Issue> issues, Issue issue) {
        if (issues.contains(issue)) return false;
        if (issues.size() < LIMIT) return issues.add(issue);
        // Keep actual backup unavailability visible even when earlier archive failures filled the bounded report.
        if (issue.purpose().contains("backup") && issues.stream().noneMatch(prior -> prior.purpose().contains("backup"))) {
            var oldest = issues.iterator(); oldest.next(); oldest.remove();
            return issues.add(issue);
        }
        return false;
    }
    static GameFiles.Result reporting(java.util.function.Supplier<GameFiles.Result> action) {
        try (Scope scope = scope()) { return action.get().withOptionalIssues(scope.issues()); }
    }
    /** A failed stat is unavailable; only an actual missing file is ordinary absence. */
    @Entry static Outcome<String> backupBytes(Path path) {
        return backup(path, () -> SaveInputs.notExists(path, LinkOption.NOFOLLOW_LINKS) ? null : GameFiles.fileHash(path));
    }
}
