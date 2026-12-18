# Recording.java - 746 lines · 48 methods · 12 constants · model

`ham/citybuildersim/Recording.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> One recorded city on disk (TR1, 2026-10-31): the folder {@code recordings/<id>/} that "Record this city" keeps, and the one
> place that knows its files. A month is one file ({@code month-0000123.bin}: a head, the map's sidecar as the game made it,
> then the save as compact JSON, gzipped), the history one more ({@code history.json.gz}), the meta
> ({@code recording.json}) says whose it is, and each sitting's input is a log ({@code input-<epochMs>.bin.gz}, InputLog).
> Reading is by month: the map comes first, and replay verifies its checkpoint's branch proof before showing its graphs. Writing is two
> {@link SaveWriter.Task}s built on the FX thread from snapshots and run on the save writer's thread, so a month pays only
> its fill. No JavaFX.
> 
> WHY IT EXISTS (TR1)
> 
> Jerus is filming the game's trailer, and a live take cannot be repeated: a peg breaks by chance
> ({@code ForeignAccounts.BREAK_BASE}, {@code BREAK_SLOPE}), a collapse comes when it comes, and a big city's month takes
> time. So the city is played once, reloading earlier saves until the story happens, and every month of the timeline last
> played is kept; the replay (ReplayCity) shows any month of it on a throwaway copy, as often as he likes. The history is not
> written every month (his is 6 to 27 MB): it goes at the autosave's pace and when recording stops, and the replay cuts it at
> the month on screen (HistorySave.cutAt).

**Uses:** [OptionalReads](OptionalReads.md) (30), [SavedTimeline](SavedTimeline.md) (29), [GameFiles](GameFiles.md) (26), [SavedHistory](SavedHistory.md) (22), [HistorySave](HistorySave.md) (13), [SavedGenerations](SavedGenerations.md) (10), [SaveWriter](SaveWriter.md) (6), [SavePaths](SavePaths.md) (5), [DataSave](DataSave.md) (5)

**Used by (19):** [FollowBench](FollowBench.md), [Game](Game.md), [GameFiles](GameFiles.md), [InputLog](InputLog.md), [InputTimeline](InputTimeline.md), [MapHooksCheck](MapHooksCheck.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md), [UiProbe](UiProbe.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 91 | · ids and listing |
| 173 | · reading |
| 516 | · writing |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 49 | `Recording.MAGIC` | `0x43524543` | The first four bytes of a month's file: "CREC". |
| 52 | `Recording.FORMAT` | `1` | The month file's layout: 1 is the head (magic, format, month, map length), the map's sidecar, then the save's gzipped JSON. |
| 55 | `Recording.MONTH_PREFIX` | `"month-"` | What a month's file name starts with; the month follows in seven digits, so the folder sorts the way the months run. |
| 58 | `Recording.MONTH_SUFFIX` | `".bin"` | What a month's file name ends with. |
| 61 | `Recording.HISTORY_FILE` | `"history.json.gz"` | The history's file in the folder: its compact JSON, gzipped. |
| 64 | `Recording.META_FILE` | `"recording.json"` | The meta's file in the folder: who the recording is of, as JSON. |
| 67 | `Recording.INPUT_PREFIX` | `"input-"` | What a sitting's input log starts with in the folder; the sitting's start in epoch milliseconds follows. |
| 70 | `Recording.INPUT_SUFFIX` | `".bin.gz"` | What a sitting's input log ends with. |
| 73 | `Recording.DEFLATE_LEVEL` | `java.util.zip.Deflater.DEFAULT_COMPRESSION` | How hard the save's JSON is deflated (java.util.zip): the default, 6 - ReplayCheck prints the size and time of 6 and of 1 on a grown city. |
| 76 | `Recording.ID_NAME_LENGTH` | `40` | The longest the name part of an id is, so a long city name does not make a long folder name. |
| 81 | `Recording.GSON` | `new Gson()` |  |
| 119 | `Recording.ID_SHAPE` | `java.util.regex.Pattern.compile("([a-z0-9]+(?:-[a-z0-9]+)*)-\\d{8}-\\d{6}")` | The shape {@link #newId} writes: words of letters and digits joined by hyphens, the day, the time. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `private final Path folder` |  |
| 84 | `private final Meta meta` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 46 | 701 | **type** `public final class Recording` | One recorded city on disk (TR1, 2026-10-31): the folder {@code recordings/<id>/} that "Record this city" keeps, and the one place that knows its files. |
| 79 | 1 | **type** `public record Meta(String id, String cityName, String version, int saveFormat, long startedAt, boolean earth)` | Who a recording is of: kept in recording.json when the first month is written. |
| 86 | 4 | `private Recording(Path folder, Meta meta)` |  |

### ids and listing (lines 91-172)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 20 | `public static String newId(String cityName, long epochMs)` | A file-safe id for a new recording: the city's name in lower case without accents, its words joined by hyphens, then the moment as {@code yyyyMMdd-HHmmss} - "medellin-20261031-142355". |
| 125 | 5 | `public static boolean isId(String id)` | Whether {@code id} is exactly the shape {@link #newId} writes (TR2): a recording's id comes back from a save a player can edit, and it names a folder under {@code recordings/}, so nothing else - no separator, no dot, ... |
| 133 | 4 | `public static Recording at(Path folder)` | The recording in a folder; its meta() is null when the folder holds none that can be read. |
| 138 | 11 | `private static Recording atRead(Path folder)` |  |
| 152 | 4 | `public static List<Recording> all(Path recordingsDirectory)` | Every folder in {@code recordingsDirectory} that holds a meta, newest started first; empty when the folder is missing. |
| 157 | 15 | `private static List<Recording> allRead(Path recordingsDirectory) throws IOException` |  |

### reading (lines 173-515)

| line | len | member | says |
|---:|---:|---|---|
| 175 | 1 | `public Path folder()` |  |
| 178 | 1 | `public String id()` | The recording's id: its folder's name. |
| 181 | 1 | `public Meta meta()` | Who it is of, or null in a folder with no readable meta. |
| 184 | 3 | `public Path monthFile(int month)` | The file a month is in; it may not exist. |
| 190 | 4 | `public int[] months()` | The months on disk, ascending, from the folder's listing (a .bak or .tmp beside a month is not one). |
| 195 | 14 | `private int[] monthsRead() throws IOException` |  |
| 211 | 7 | `static int monthOf(String name)` | The month a file name stands for, or -1 when it is not exactly a month file's name. |
| 220 | 4 | `public int firstMonth()` | The first month on disk, or -1 with none. |
| 226 | 4 | `public int lastMonth()` | The last month on disk, or -1 with none. |
| 233 | 4 | `public long bytes()` | Every file in the folder, in bytes (the logs and the .bak beside a rewritten month too). |
| 238 | 13 | `private long bytesRead() throws IOException` |  |
| 257 | 3 | `public byte[] mapOf(int month)` | The map sidecar of a month, as the game made it (deflated), or null: no file for the month, the city had no map then, or the file will not read. |
| 261 | 12 | `private byte[] mapRead(int month) throws IOException` |  |
| 276 | 3 | `public String saveJsonOf(int month)` | The month's save as compact JSON, or null when there is no file for it or it will not read. |
| 280 | 14 | `private String saveJsonRead(int month) throws IOException` |  |
| 296 | 7 | `private static int readHead(DataInputStream in, int month) throws IOException` | Reads a month file's head: the map's length (-1: none), or -2 when it is not this recording's format or this month's. |
| 305 | 3 | `public HistorySave history()` | The history, parsed, or null when there is none yet or it will not read. |
| 310 | 3 | `public HistorySave history(String cityId, String cityToken)` | The full recording axis, selected only from generations proven to belong to the expected city. |
| 314 | 1 | **type** `record ProvenHistory(HistorySave history, String sourceHash)` |  |
| 317 | 23 | `static SavedGenerations.Witness generation(Path file, int month) throws IOException` | The exact decompressed city JSON is what a replay scratch load actually accepts. |
| 343 | 4 | `static boolean hasPrefix(Path folder, HistorySave accepted, SavedTimeline.Context through)` | An existing recording master can already protect the accepted native prefix without another full origin. |
| 348 | 9 | `private static boolean hasPrefixRead(Path folder, HistorySave accepted, SavedTimeline.Context through)` |  |
| 359 | 1 | **type** `record Checkpoint(byte[] map, SavedTimeline.Context context)` | A quick step's map and immutable branch proof come from the same verified checkpoint bytes. |
| 361 | 1 | `Checkpoint quickCheckpoint(int month)` |  |
| 364 | 4 | `SavedTimeline.Context checkpoint(int month)` | Stream a recorded checkpoint's immutable owner and branch proof, verifying its exact recorded bytes. |
| 370 | 3 | `private Checkpoint readCheckpoint(int month, boolean keepMap)` |  |
| 374 | 33 | `private Checkpoint readCheckpointInput(int month, boolean keepMap)` |  |
| 410 | 3 | `ProvenHistory history(SavedTimeline.Context checkpoint, int shownMonth)` | Candidate coverage follows the latest recorded branch; the loaded checkpoint separately proves admission. |
| 414 | 66 | `private ProvenHistory historyRead(SavedTimeline.Context checkpoint, int shownMonth)` |  |
| 482 | 3 | `private HistorySave history(String cityId, String cityToken, boolean requireOwner)` |  |
| 486 | 29 | `private HistorySave historyRead(String cityId, String cityToken, boolean requireOwner)` |  |

### writing (lines 516-746)

| line | len | member | says |
|---:|---:|---|---|
| 527 | 4 | `public static SaveWriter.Task monthTask(GameFiles files, Path folder, Meta meta, int month, DataSave snapshot, byte[] map, bool...` | A month to write: built on the FX thread from a snapshot, run on the save writer's thread. |
| 533 | 73 | `static SaveWriter.Task monthTask(GameFiles files, Path folder, Meta meta, int month, DataSave snapshot, byte[] map, boolean dro...` | A live recording shares its load's private branch with every native save. |
| 608 | 3 | `static byte[] monthBytes(DataSave snapshot, byte[] map, int month, int level) throws IOException` | A month file's bytes: the head, the map, then the save's compact JSON gzipped at {@code level}. |
| 612 | 1 | **type** `private record MonthBytes(byte[] bytes, String cityHash)` |  |
| 614 | 19 | `private static MonthBytes encodedMonth(DataSave snapshot, byte[] map, int month, int level) throws IOException` |  |
| 635 | 3 | `public static SaveWriter.Task historyTask(GameFiles files, Path folder, HistorySave snapshot)` | The history to write: built on the FX thread from a snapshot; written whole (the .tmp and the swap), a newer one replacing one still waiting. |
| 640 | 49 | `static SaveWriter.Task historyTask(GameFiles files, Path folder, HistorySave snapshot, SavedTimeline.Ticket ticket)` | The context is captured with the snapshot, never read back from a later live game. |
| 691 | 3 | `private static Path requiredMonthTarget(Path folder, int month)` | Recording tasks resolve these required output identities before joining the writer queue. |
| 695 | 3 | `private static Path requiredHistoryTarget(Path folder)` |  |
| 699 | 6 | `private static boolean monthAtOrAfter(Path entry, int month)` |  |
| 707 | 7 | `static boolean hasMonthsFrom(Path folder, int month) throws IOException` | A first append after Load has no checkpoint, backup or temporary month to prune. |
| 720 | 18 | `private static boolean dropMonthsFrom(Path folder, int month)` | Deletes the month files numbered {@code month} or above (and a .bak or .tmp of one): the timeline last played is the one kept, and the month about to be written is the new timeline's, so the old one's goes too. |
| 740 | 6 | **type** `private static final class Gz extends GZIPOutputStream` | A gzip stream at a chosen deflate level (GZIPOutputStream has no constructor for one). |
| 741 | 4 | `Gz(OutputStream out, int level) throws IOException` _(in Recording.Gz)_ |  |

