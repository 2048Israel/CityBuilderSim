package ham.citybuildersim;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

/** Physical input operations with a declared role and an observable, compiled caller.
 * WHY (SAVE1 R20): an optional parser boundary did not inventory the individual paths opened below it.
 */
public final class SaveInputs {
    private SaveInputs() { }
    public enum Role { OPTIONAL, REQUIRED_CITY, REQUIRED_MAP, REQUIRED_CURRENT_OUTPUT, RESOURCE, EXPORT }
    public enum External { RESOURCE, EXPORT }
    @FunctionalInterface public interface Read<T> { T read() throws IOException; }
    @FunctionalInterface public interface Observer { void input(Input input) throws IOException; }
    @Retention(RetentionPolicy.CLASS) @Target(ElementType.METHOD) @interface Primitive { }
    public record Site(String owner, String method, String descriptor, int bci) {
        public String toString() { return owner + "." + method + descriptor + "@" + bci; }
    }
    public record Input(Site site, String operation, Path path, Role role, String purpose,
                        List<Site> callers, Parser parser) { }
    /** The whole optional parser, rather than a raw stream whose validation has not run yet. */
    public record Parser(String purpose, Path path, Read<?> read) {
        OptionalReads.Outcome<?> replay() { return OptionalReads.read(purpose, path, read::read); }
    }
    record Context(Role role, String purpose, Observer observer, int optionalDepth, Boundary boundary, Capability capability) { }
    private record Capability(List<Path> targets, boolean addressOnly) {
        boolean allows(String operation, Path path) {
            boolean address = operation.equals("realPath") || operation.equals("readAttributes");
            if (addressOnly && !address) return false;
            for (Path target : targets) {
                if (SavePaths.sameAddress(target, path)) return true;
                // Resolution may inspect an existing ancestor, never its contents.
                if (address && SavePaths.lexicallyContains(path, target)) return true;
            }
            return false;
        }
    }
    private static final class Boundary {
        final java.util.ArrayDeque<Runnable> cleanup = new java.util.ArrayDeque<>();
        final Parser parser;
        boolean closed;
        Boundary(Parser parser) { this.parser = parser; }
    }
    private static final ThreadLocal<Context> ACTIVE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> CHECKING_AUTHORITY = new ThreadLocal<>();
    private static final ThreadLocal<ExternalValidation> EXTERNAL_VALIDATION = new ThreadLocal<>();
    private static final Map<Object, List<Path>> AUTHORITIES = Collections.synchronizedMap(new WeakHashMap<>());
    private static long authorityRevision;
    private static final class ExternalValidation {
        long revision = -1;
        List<Path> roots = List.of();
        final Map<Path, OptionalReads.Outcome<SavePaths.Resolved>> physicalRoots = new java.util.HashMap<>();
        void refresh() {
            synchronized (AUTHORITIES) {
                if (revision == authorityRevision) return;
                var distinct = new java.util.LinkedHashSet<Path>();
                for (List<Path> group : AUTHORITIES.values()) distinct.addAll(group);
                roots = List.copyOf(distinct);
                revision = authorityRevision;
            }
        }
    }
    private static final StackWalker WALKER = StackWalker.getInstance();

    public static final class Scope implements AutoCloseable {
        private final Context previous;
        private final Boundary ownedBoundary;
        private Scope(Context current) { this(current, null); }
        private Scope(Context current, Boundary ownedBoundary) {
            previous = ACTIVE.get(); this.ownedBoundary = ownedBoundary;
            if (current == null) ACTIVE.remove(); else ACTIVE.set(current);
        }
        public void close() {
            Throwable failure = null;
            try {
                if (ownedBoundary != null && !ownedBoundary.closed) {
                    ownedBoundary.closed = true;
                    while (!ownedBoundary.cleanup.isEmpty()) try { ownedBoundary.cleanup.removeLast().run(); }
                    catch (RuntimeException | Error cleanupFailure) {
                        if (failure == null) failure = cleanupFailure; else failure.addSuppressed(cleanupFailure);
                    }
                }
            } finally { if (previous == null) ACTIVE.remove(); else ACTIVE.set(previous); }
            if (failure instanceof RuntimeException runtime) throw runtime;
            if (failure instanceof Error error) throw error;
        }
    }
    static Context capture() { return ACTIVE.get(); }
    static Scope inherit(Context captured) {
        Context current = ACTIVE.get();
        // A directly written Job can predate the observation installed by its caller.
        if (captured == null) return new Scope(current);
        Observer observer = current != null && current.observer() != null ? current.observer() : captured.observer();
        return new Scope(new Context(captured.role(), captured.purpose(), observer, captured.optionalDepth(), captured.boundary(), captured.capability()));
    }
    public static Scope observe(Observer observer) {
        Context current = ACTIVE.get();
        return new Scope(new Context(current == null ? null : current.role(), current == null ? "" : current.purpose(),
                observer, current == null ? 0 : current.optionalDepth(), current == null ? null : current.boundary(), current == null ? null : current.capability()));
    }
    static Scope optionalBoundary(String purpose, Path path, Read<?> read) {
        Context current = ACTIVE.get();
        Boundary boundary = new Boundary(new Parser(purpose, path, read));
        return new Scope(new Context(Role.OPTIONAL, purpose, current == null ? null : current.observer(),
                current == null ? 1 : current.optionalDepth() + 1, boundary, null), boundary);
    }
    /** Restore a test obstruction after the nearest complete optional parser has returned. */
    public static void onOptionalExit(Runnable cleanup) {
        Context current = ACTIVE.get();
        if (current == null || current.boundary() == null || current.boundary().closed)
            throw new IllegalStateException("No active optional parser owns this cleanup");
        current.boundary().cleanup.addLast(java.util.Objects.requireNonNull(cleanup));
    }
    static Object optionalBoundaryIdentity() { Context current = ACTIVE.get(); return current == null ? null : current.boundary(); }
    static int optionalDepth() { Context current = ACTIVE.get(); return current == null ? 0 : current.optionalDepth(); }
    public static <T> T optional(String purpose, Path path, Read<T> operation) {
        return OptionalReads.read(purpose, path, operation::read).value();
    }
    public static <T> T required(Role role, String purpose, Path path, Read<T> operation) throws IOException {
        if (role != Role.REQUIRED_CITY && role != Role.REQUIRED_MAP && role != Role.REQUIRED_CURRENT_OUTPUT)
            throw new IllegalArgumentException("A required input needs its city, map or current-output role");
        Context current = ACTIVE.get();
        Path physical = resolution(path, () -> SavePaths.canonical(path));
        Capability capability = new Capability(List.of(SavePaths.absolute(path), physical), false);
        try (Scope scope = new Scope(new Context(role, purpose, current == null ? null : current.observer(),
                current == null ? 0 : current.optionalDepth(), current == null ? null : current.boundary(), capability))) { return operation.read(); }
    }
    /** Address resolution cannot confer permission to read any file's bytes. */
    static <T> T resolution(Path path, Read<T> operation) throws IOException {
        Context current = ACTIVE.get();
        if (current != null && (current.role() == Role.OPTIONAL || current.role() == Role.RESOURCE || current.role() == Role.EXPORT))
            return operation.read();
        Capability capability = new Capability(List.of(SavePaths.absolute(path)), true);
        try (Scope scope = new Scope(new Context(Role.REQUIRED_CURRENT_OUTPUT, "save address", current == null ? null : current.observer(),
                current == null ? 0 : current.optionalDepth(), current == null ? null : current.boundary(), capability))) { return operation.read(); }
    }
    public static <T> T nonSave(External external, String purpose, Read<T> operation) throws IOException {
        Context current = ACTIVE.get();
        ExternalValidation previous = EXTERNAL_VALIDATION.get();
        if (previous == null) EXTERNAL_VALIDATION.set(new ExternalValidation());
        try (Scope scope = new Scope(new Context(external == External.RESOURCE ? Role.RESOURCE : Role.EXPORT,
                purpose, current == null ? null : current.observer(), current == null ? 0 : current.optionalDepth(), current == null ? null : current.boundary(), null))) {
            return operation.read();
        } finally { if (previous == null) EXTERNAL_VALIDATION.remove(); }
    }

    /** Registration is lexical and weakly owned by the actual GameFiles; no optional root is resolved here. */
    public static void registerAuthority(Object owner, Path app, Path legacy) {
        var roots = new ArrayList<Path>();
        if (app != null) { roots.add(app); roots.add(app.resolve("saves")); roots.add(app.resolve("recordings")); }
        if (legacy != null) roots.add(legacy);
        synchronized (AUTHORITIES) {
            AUTHORITIES.put(java.util.Objects.requireNonNull(owner), List.copyOf(roots));
            authorityRevision++;
        }
    }
    record Authority(Object owner, List<Path> roots) { }
    static List<Authority> authorities() {
        synchronized (AUTHORITIES) {
            return AUTHORITIES.entrySet().stream().map(entry -> new Authority(entry.getKey(), entry.getValue())).toList();
        }
    }
    private static void externalPath(Path path) throws IOException {
        ExternalValidation validation = EXTERNAL_VALIDATION.get();
        if (validation == null) throw new IOException("No external input boundary owns " + path);
        validation.refresh();
        for (Path root : validation.roots) if (SavePaths.lexicallyContains(root, path))
            throw new IOException("A managed save input cannot be declared an external resource: " + path);
        CHECKING_AUTHORITY.set(true);
        try {
            SavePaths.Resolved physical = SavePaths.resolved(path);
            for (Path root : validation.roots) {
                // A broken unrelated legacy or recording root is unavailable evidence, never a resource refusal.
                // Cache only for this complete external parser, never across a load or a later resource open.
                var resolved = validation.physicalRoots.computeIfAbsent(root,
                        key -> OptionalReads.read("external input boundary", key, () -> SavePaths.resolved(key)));
                if (resolved.available() && SavePaths.containsResolved(resolved.value(), physical))
                    throw new IOException("An external input resolves into managed save storage: " + path);
            }
        } finally { CHECKING_AUTHORITY.remove(); }
    }
    private static void before(String operation, Path path) throws IOException {
        Context current = ACTIVE.get();
        if (current == null || current.role() == null) throw new IOException("The input has no declared role: " + operation + " " + path);
        if ((current.role() == Role.REQUIRED_CITY || current.role() == Role.REQUIRED_MAP || current.role() == Role.REQUIRED_CURRENT_OUTPUT)
                && (current.capability() == null || !current.capability().allows(operation, path)))
            throw new IOException("The required input capability does not permit " + operation + " of " + path);
        // Record the exact requested path before resolution, including the request that will fail.
        if (current.observer() != null) {
            List<Site> callers = WALKER.walk(frames -> frames
                    .filter(frame -> !frame.getClassName().equals(SaveInputs.class.getName()))
                    .filter(frame -> frame.getClassName().startsWith("ham.citybuildersim."))
                    .map(frame -> new Site(frame.getClassName().replace('.', '/'), frame.getMethodName(),
                            frame.getDescriptor(), frame.getByteCodeIndex())).toList());
            current.observer().input(new Input(callers.get(0), operation, path, current.role(), current.purpose(),
                    callers, current.boundary() == null ? null : current.boundary().parser));
        }
        if ((current.role() == Role.RESOURCE || current.role() == Role.EXPORT) && !Boolean.TRUE.equals(CHECKING_AUTHORITY.get())) externalPath(path);
    }

    @Primitive public static InputStream newInputStream(Path path, OpenOption... options) throws IOException {
        before("newInputStream", path); return Files.newInputStream(path, options);
    }
    @Primitive public static BufferedReader newBufferedReader(Path path) throws IOException {
        before("newBufferedReader", path); return Files.newBufferedReader(path, StandardCharsets.UTF_8);
    }
    @Primitive public static BufferedReader newBufferedReader(Path path, Charset charset) throws IOException {
        before("newBufferedReader", path); return Files.newBufferedReader(path, charset);
    }
    @Primitive public static String readString(Path path) throws IOException {
        before("readString", path); return Files.readString(path, StandardCharsets.UTF_8);
    }
    @Primitive public static String readString(Path path, Charset charset) throws IOException {
        before("readString", path); return Files.readString(path, charset);
    }
    @Primitive public static byte[] readAllBytes(Path path) throws IOException { before("readAllBytes", path); return Files.readAllBytes(path); }
    @Primitive public static List<String> readAllLines(Path path) throws IOException {
        before("readAllLines", path); return Files.readAllLines(path, StandardCharsets.UTF_8);
    }
    @Primitive public static List<String> readAllLines(Path path, Charset charset) throws IOException {
        before("readAllLines", path); return Files.readAllLines(path, charset);
    }
    @Primitive public static Stream<String> lines(Path path) throws IOException {
        before("lines", path); return Files.lines(path, StandardCharsets.UTF_8);
    }
    @Primitive public static Stream<String> lines(Path path, Charset charset) throws IOException {
        before("lines", path); return Files.lines(path, charset);
    }
    @Primitive public static SeekableByteChannel newByteChannel(Path path, OpenOption... options) throws IOException {
        before("newByteChannel", path); return Files.newByteChannel(path, options);
    }
    @Primitive public static FileChannel readChannel(Path path) throws IOException { before("readChannel", path); return FileChannel.open(path, StandardOpenOption.READ); }
    @Primitive public static RandomAccessFile randomAccessFile(Path path) throws IOException {
        before("randomAccessFile", path); return new RandomAccessFile(path.toFile(), "r");
    }
    /** Write-only staging and lock handles are outputs; a caller cannot smuggle a READ option through here. */
    public static FileChannel outputChannel(Path path, OpenOption... options) throws IOException {
        if (options.length == 0 || java.util.Arrays.asList(options).contains(StandardOpenOption.READ)
                || java.util.Arrays.stream(options).noneMatch(option -> option == StandardOpenOption.WRITE || option == StandardOpenOption.APPEND))
            throw new IllegalArgumentException("An output channel requires explicit WRITE or APPEND without READ");
        return FileChannel.open(path, options);
    }
    @Primitive public static boolean exists(Path path, LinkOption... options) throws IOException { before("exists", path); return Files.exists(path, options); }
    @Primitive public static boolean notExists(Path path, LinkOption... options) throws IOException { before("notExists", path); return Files.notExists(path, options); }
    @Primitive public static boolean isRegularFile(Path path, LinkOption... options) throws IOException { before("isRegularFile", path); return Files.isRegularFile(path, options); }
    @Primitive public static boolean isDirectory(Path path, LinkOption... options) throws IOException { before("isDirectory", path); return Files.isDirectory(path, options); }
    @Primitive public static boolean isReadable(Path path) throws IOException { before("isReadable", path); return Files.isReadable(path); }
    @Primitive public static boolean isWritable(Path path) throws IOException { before("isWritable", path); return Files.isWritable(path); }
    @Primitive public static long size(Path path) throws IOException { before("size", path); return Files.size(path); }
    @Primitive public static FileTime getLastModifiedTime(Path path, LinkOption... options) throws IOException {
        before("getLastModifiedTime", path); return Files.getLastModifiedTime(path, options);
    }
    @Primitive public static <A extends BasicFileAttributes> A readAttributes(Path path, Class<A> type, LinkOption... options) throws IOException {
        before("readAttributes", path); return Files.readAttributes(path, type, options);
    }
    @Primitive public static Map<String, Object> readAttributes(Path path, String attributes, LinkOption... options) throws IOException {
        before("readAttributes", path); return Files.readAttributes(path, attributes, options);
    }
    @Primitive public static Object getAttribute(Path path, String attribute, LinkOption... options) throws IOException {
        before("getAttribute", path); return Files.getAttribute(path, attribute, options);
    }
    @Primitive public static Path readSymbolicLink(Path path) throws IOException { before("readSymbolicLink", path); return Files.readSymbolicLink(path); }
    @Primitive public static Path realPath(Path path, LinkOption... options) throws IOException { before("realPath", path); return path.toRealPath(options); }
    @Primitive public static Path canonical(Path path) throws IOException { before("canonical", path); return SavePaths.canonical(path); }
    @Primitive public static Path within(Path root, Path path) throws IOException {
        before("within root", root); before("within target", path); return SavePaths.within(root, path);
    }
    @Primitive public static boolean same(Path first, Path second) throws IOException {
        before("same first", first); before("same second", second); return SavePaths.same(first, second);
    }
    @Primitive public static boolean contains(Path root, Path path) throws IOException {
        before("contains root", root); before("contains target", path); return SavePaths.contains(root, path);
    }
    @Primitive public static DirectoryStream<Path> newDirectoryStream(Path path) throws IOException {
        before("newDirectoryStream", path); return Files.newDirectoryStream(path);
    }
    @Primitive public static DirectoryStream<Path> newDirectoryStream(Path path, String glob) throws IOException {
        before("newDirectoryStream", path); return Files.newDirectoryStream(path, glob);
    }
    @Primitive public static DirectoryStream<Path> newDirectoryStream(Path path, DirectoryStream.Filter<? super Path> filter) throws IOException {
        before("newDirectoryStream", path); return Files.newDirectoryStream(path, filter);
    }
    @Primitive public static Stream<Path> list(Path path) throws IOException { before("list", path); return Files.list(path); }
    @Primitive public static Stream<Path> walk(Path path, FileVisitOption... options) throws IOException {
        before("walk", path); return Files.walk(path, Integer.MAX_VALUE, options);
    }
    @Primitive public static Stream<Path> walk(Path path, int depth, FileVisitOption... options) throws IOException {
        before("walk", path); return Files.walk(path, depth, options);
    }
    @Primitive public static Stream<Path> find(Path path, int depth, BiPredicate<Path, BasicFileAttributes> matches, FileVisitOption... options) throws IOException {
        before("find", path); return Files.find(path, depth, matches, options);
    }
    @Primitive public static Path copy(Path source, Path target, CopyOption... options) throws IOException {
        before("copy source", source); return Files.copy(source, target, options);
    }
}
