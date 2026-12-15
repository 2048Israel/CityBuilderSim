# SaveInputs.java - 323 lines · 65 methods · 5 constants · model

`ham/citybuildersim/SaveInputs.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Physical input operations with a declared role and an observable, compiled caller.
> WHY (SAVE1 R20): an optional parser boundary did not inventory the individual paths opened below it.

**Uses:** [SavePaths](SavePaths.md) (15), [OptionalReads](OptionalReads.md) (6)

**Used by (28):** [BuildingCatalog](BuildingCatalog.md), [Consumption](Consumption.md), [CpiCoverageFinding](CpiCoverageFinding.md), [Credits](Credits.md), [EarthData](EarthData.md), [EarthSite](EarthSite.md), [EarthTerrain](EarthTerrain.md), [Game](Game.md), [GameFiles](GameFiles.md), [GameLog](GameLog.md), [GamePrefs](GamePrefs.md), [HistoryInstallFailureFixture](HistoryInstallFailureFixture.md), [InputLog](InputLog.md), [OptionalReadGuard](OptionalReadGuard.md), [OptionalReads](OptionalReads.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [SaveConversions](SaveConversions.md), [SaveInputsCheck](SaveInputsCheck.md), [SavePaths](SavePaths.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedCities](SavedCities.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [UserInterface](UserInterface.md), [WorldData](WorldData.md), [WorldMarket](WorldMarket.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 38 | `SaveInputs.Role.OPTIONAL` |  |
| 38 | `SaveInputs.Role.REQUIRED_CITY` |  |
| 38 | `SaveInputs.Role.REQUIRED_MAP` |  |
| 38 | `SaveInputs.Role.REQUIRED_CURRENT_OUTPUT` |  |
| 38 | `SaveInputs.Role.RESOURCE` |  |
| 38 | `SaveInputs.Role.EXPORT` |  |
| 39 | `SaveInputs.External.RESOURCE` |  |
| 39 | `SaveInputs.External.EXPORT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 71 | `SaveInputs.ACTIVE` | `new ThreadLocal<>()` |  |
| 72 | `SaveInputs.CHECKING_AUTHORITY` | `new ThreadLocal<>()` |  |
| 73 | `SaveInputs.EXTERNAL_VALIDATION` | `new ThreadLocal<>()` |  |
| 74 | `SaveInputs.AUTHORITIES` | `Collections.synchronizedMap(new WeakHashMap<>())` |  |
| 90 | `SaveInputs.WALKER` | `StackWalker.getInstance()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `final java.util.ArrayDeque<Runnable> cleanup` |  |
| 67 | `final Parser parser` |  |
| 68 | `boolean closed` |  |
| 75 | `private static long authorityRevision` |  |
| 77 | `long revision` |  |
| 78 | `List<Path> roots` |  |
| 79 | `final Map<Path, OptionalReads.Outcome<SavePaths.Resolved>> physicalRoots` |  |
| 93 | `private final Context previous` |  |
| 94 | `private final Boundary ownedBoundary` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 36 | 288 | **type** `public final class SaveInputs` | Physical input operations with a declared role and an observable, compiled caller. |
| 37 | 1 | `private SaveInputs()` |  |
| 38 | 1 | **type** `public enum Role` |  |
| 39 | 1 | **type** `public enum External` |  |
| 40 | 1 | **type** `public interface Read<T>` |  |
| 40 | 1 | `T read() throws IOException` _(in SaveInputs.Read)_ |  |
| 41 | 1 | **type** `public interface Observer` |  |
| 41 | 1 | `void input(Input input) throws IOException` _(in SaveInputs.Observer)_ |  |
| 42 | 1 | `{ ... }` |  |
| 43 | 3 | **type** `public record Site(String owner, String method, String descriptor, int bci)` |  |
| 44 | 1 | `public String toString()` _(in SaveInputs.Site)_ |  |
| 46 | 2 | **type** `public record Input(Site site, String operation, Path path, Role role, String purpose, List<Site> callers, ...` |  |
| 49 | 3 | **type** `public record Parser(String purpose, Path path, Read<?> read)` | The whole optional parser, rather than a raw stream whose validation has not run yet. |
| 50 | 1 | `OptionalReads.Outcome<?> replay()` _(in SaveInputs.Parser)_ |  |
| 52 | 1 | **type** `record Context(Role role, String purpose, Observer observer, int optionalDepth, Boundary boundary, Capabili...` |  |
| 53 | 12 | **type** `private record Capability(List<Path> targets, boolean addressOnly)` |  |
| 54 | 10 | `boolean allows(String operation, Path path)` _(in SaveInputs.Capability)_ |  |
| 65 | 6 | **type** `private static final class Boundary` |  |
| 69 | 1 | `Boundary(Parser parser)` _(in SaveInputs.Boundary)_ |  |
| 76 | 14 | **type** `private static final class ExternalValidation` |  |
| 80 | 9 | `void refresh()` _(in SaveInputs.ExternalValidation)_ |  |
| 92 | 23 | **type** `public static final class Scope implements AutoCloseable` |  |
| 95 | 1 | `private Scope(Context current)` _(in SaveInputs.Scope)_ |  |
| 96 | 4 | `private Scope(Context current, Boundary ownedBoundary)` _(in SaveInputs.Scope)_ |  |
| 100 | 14 | `public void close()` _(in SaveInputs.Scope)_ |  |
| 115 | 1 | `static Context capture()` |  |
| 116 | 7 | `static Scope inherit(Context captured)` |  |
| 123 | 5 | `public static Scope observe(Observer observer)` |  |
| 128 | 6 | `static Scope optionalBoundary(String purpose, Path path, Read<?> read)` |  |
| 135 | 6 | `public static void onOptionalExit(Runnable cleanup)` | Restore a test obstruction after the nearest complete optional parser has returned. |
| 141 | 1 | `static Object optionalBoundaryIdentity()` |  |
| 142 | 1 | `static int optionalDepth()` |  |
| 143 | 3 | `public static<T> T optional(String purpose, Path path, Read<T> operation)` |  |
| 146 | 9 | `public static<T> T required(Role role, String purpose, Path path, Read<T> operation) throws IOException` |  |
| 156 | 8 | `static<T> T resolution(Path path, Read<T> operation) throws IOException` | Address resolution cannot confer permission to read any file's bytes. |
| 164 | 9 | `public static<T> T nonSave(External external, String purpose, Read<T> operation) throws IOException` |  |
| 175 | 9 | `public static void registerAuthority(Object owner, Path app, Path legacy)` | Registration is lexical and weakly owned by the actual GameFiles; no optional root is resolved here. |
| 184 | 1 | **type** `record Authority(Object owner, List<Path> roots)` |  |
| 185 | 5 | `static List<Authority> authorities()` |  |
| 190 | 19 | `private static void externalPath(Path path) throws IOException` |  |
| 209 | 18 | `private static void before(String operation, Path path) throws IOException` |  |
| 228 | 3 | `public static InputStream newInputStream(Path path, OpenOption...options) throws IOException` |  |
| 231 | 3 | `public static BufferedReader newBufferedReader(Path path) throws IOException` |  |
| 234 | 3 | `public static BufferedReader newBufferedReader(Path path, Charset charset) throws IOException` |  |
| 237 | 3 | `public static String readString(Path path) throws IOException` |  |
| 240 | 3 | `public static String readString(Path path, Charset charset) throws IOException` |  |
| 243 | 1 | `public static byte[] readAllBytes(Path path) throws IOException` |  |
| 244 | 3 | `public static List<String> readAllLines(Path path) throws IOException` |  |
| 247 | 3 | `public static List<String> readAllLines(Path path, Charset charset) throws IOException` |  |
| 250 | 3 | `public static Stream<String> lines(Path path) throws IOException` |  |
| 253 | 3 | `public static Stream<String> lines(Path path, Charset charset) throws IOException` |  |
| 256 | 3 | `public static SeekableByteChannel newByteChannel(Path path, OpenOption...options) throws IOException` |  |
| 259 | 1 | `public static FileChannel readChannel(Path path) throws IOException` |  |
| 260 | 3 | `public static RandomAccessFile randomAccessFile(Path path) throws IOException` |  |
| 264 | 6 | `public static FileChannel outputChannel(Path path, OpenOption...options) throws IOException` | Write-only staging and lock handles are outputs; a caller cannot smuggle a READ option through here. |
| 270 | 1 | `public static boolean exists(Path path, LinkOption...options) throws IOException` |  |
| 271 | 1 | `public static boolean notExists(Path path, LinkOption...options) throws IOException` |  |
| 272 | 1 | `public static boolean isRegularFile(Path path, LinkOption...options) throws IOException` |  |
| 273 | 1 | `public static boolean isDirectory(Path path, LinkOption...options) throws IOException` |  |
| 274 | 1 | `public static boolean isReadable(Path path) throws IOException` |  |
| 275 | 1 | `public static boolean isWritable(Path path) throws IOException` |  |
| 276 | 1 | `public static long size(Path path) throws IOException` |  |
| 277 | 3 | `public static FileTime getLastModifiedTime(Path path, LinkOption...options) throws IOException` |  |
| 280 | 3 | `public static<A extends BasicFileAttributes> A readAttributes(Path path, Class<A> type, LinkOption...options) throws IOException` |  |
| 283 | 3 | `public static Map<String, Object> readAttributes(Path path, String attributes, LinkOption...options) throws IOException` |  |
| 286 | 3 | `public static Object getAttribute(Path path, String attribute, LinkOption...options) throws IOException` |  |
| 289 | 1 | `public static Path readSymbolicLink(Path path) throws IOException` |  |
| 290 | 1 | `public static Path realPath(Path path, LinkOption...options) throws IOException` |  |
| 291 | 1 | `public static Path canonical(Path path) throws IOException` |  |
| 292 | 3 | `public static Path within(Path root, Path path) throws IOException` |  |
| 295 | 3 | `public static boolean same(Path first, Path second) throws IOException` |  |
| 298 | 3 | `public static boolean contains(Path root, Path path) throws IOException` |  |
| 301 | 3 | `public static DirectoryStream<Path> newDirectoryStream(Path path) throws IOException` |  |
| 304 | 3 | `public static DirectoryStream<Path> newDirectoryStream(Path path, String glob) throws IOException` |  |
| 307 | 3 | `public static DirectoryStream<Path> newDirectoryStream(Path path, DirectoryStream.Filter<? super Path> filter) throws IOException` |  |
| 310 | 1 | `public static Stream<Path> list(Path path) throws IOException` |  |
| 311 | 3 | `public static Stream<Path> walk(Path path, FileVisitOption...options) throws IOException` |  |
| 314 | 3 | `public static Stream<Path> walk(Path path, int depth, FileVisitOption...options) throws IOException` |  |
| 317 | 3 | `public static Stream<Path> find(Path path, int depth, BiPredicate<Path, BasicFileAttributes> matches, FileVisitOption...options...` |  |
| 320 | 3 | `public static Path copy(Path source, Path target, CopyOption...options) throws IOException` |  |

