# SaveSlotCheck.java - 2,445 lines · 65 methods · 4 constants · harnesses

`ham/citybuildersim/SaveSlotCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Verifies the slot system: ten saves plus an autosave, the version stamp, and
> the labels the menu is drawn from.
> 
> The thing this is really guarding is INDEPENDENCE. A save menu that shows ten
> slots and quietly writes them all to the same file, or draws slot 3's label
> from slot 7's city, is worse than a single save - it invites a player to
> spread a hundred hours across ten slots that were never really there.
> 
> AND THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52). Until 0.7.51 the twelfth
> month's autosave was written near the top of Game.nextMonth(), after the
> calendar had turned and before the month ran: the file said month N, its
> history ended at N - 1, and a city loaded from it never ran N. Each of the
> four autosaves - the twelfth month's, the one before a skip, the skip's end (UP6)
> and the one on quit - is loaded here and played on: its month is its history's last, and
> the history has no gap and no month twice.
> 
> AND THE AUTOSAVE IS WRITTEN OFF THE CLOCK (UP1, 2026-10-22). The autosave
> is filled on the FX thread and written on SaveWriter's, from a snapshot, and
> section 7c holds each half of that on one grown city: 7c.1 that the two
> snapshots taken of it share no object a month could change (and 7c.1b the
> same of the states the city cannot reach by itself); 7c.2 that the month
> which autosaves, on a history of MONTHLY_KEPT months, holds the clock at
> most SaveWriter.CLOCK_MS - the one timing assertion in this file, through
> Timing; 7c.3 that the files a snapshot writes behind three months are the
> files the old way writes on this thread, field for field, and load at the
> month asked; 7c.4 that two autosaves asked for back to back are each
> written, one after the other, never at once, and the file is whole after
> each; R16-Q1 that two autosaves and a Save As queued behind one another are
> each written whole in the order asked and each told once, reopen with their
> own exact figures, and, none being overtaken, share the one timeline;
> 7c.5 that a load, a
> numbered save, a skip and Quit each wait for an autosave still held in the
> writer; 7c.6 that a write which fails is reported on the calling thread,
> leaves the earlier autosave whole, and is followed by one that writes; and
> 7c.7 that the floor of real time (SaveWriter.FLOOR_SECONDS) holds the
> autosaves to one in thirty seconds however fast the months come, on a clock
> the check moves and on the real one. Section 7d (LB3) holds a file open while
> a write swaps over it, as the Rankings board's read and an antivirus scan do on
> Windows: the write waits for the handle (GameFiles.SWAP_RETRIES) and lands, one
> held past every retry fails whole and says so, and the next lands.
> 
> AND THE SKIP'S END, THE CLOSE AND THE PLAYER'S SAVE (UP6, 2026-11-06). Section 7e holds
> what UP6 added, on a young city whose save clock stands still: 7e.1 that a skip inside
> the floor ends with its own last month on disk, named for the skip, and the running
> clock keeps its floor after it; 7e.2 that the window's close autosaves like Quit and
> waits for the writer; 7e.3 that the player's Save returns with the writer held and its
> files are whole when its result comes; 7e.3b that a second Save while the first is in
> the writer waits for it, so both are written; 7e.3c that the writer touches no slot but
> the one the player saved to, and refuses the autosave's slot and one past the last; and
> 7e.4 that a history which could not be written is told beside the save's result - to the
> player (the sync way too) and, for an autosave, in the inbox - with the .bak kept.
> Section 7f (UP6b) causes a skip to throw inside a month before closing, delays an
> autosave's report across a month, and writes newer history beside a failed save;
> it also holds a numbered background result until the calling thread reports it.

**Uses:** [GameFiles](GameFiles.md) (168), [Game](Game.md) (73), [SaveWriter](SaveWriter.md) (49), [LongPlaytest](LongPlaytest.md) (30), [Notice](Notice.md) (14), [SaveHeader](SaveHeader.md) (9), [ReplayCheck](ReplayCheck.md) (9), [GameVersion](GameVersion.md) (8), [DataSave](DataSave.md) (8), [HistorySave](HistorySave.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [Bridges](Bridges.md) (6), [TempDirs](TempDirs.md) (5), [SavedTimeline](SavedTimeline.md) (4), [HistoryInstallFailure](HistoryInstallFailure.md) (4), [TreasuryFund](TreasuryFund.md) (4), [AutoBuilder](AutoBuilder.md) (4), [Landmasses](Landmasses.md) (4), [Bank](Bank.md) (3), [Alerts](Alerts.md) (3), [Inbox](Inbox.md) (3), [BuildLog](BuildLog.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2), [ConstructionControl](ConstructionControl.md) (2), [BondMarket](BondMarket.md) (2), [Exchange](Exchange.md) (2), [Timing](Timing.md) (2), [SavePaths](SavePaths.md) (1), [SaveCopy](SaveCopy.md) (1), [BridgeWorks](BridgeWorks.md) (1)... and 4 more

**Used by (2):** [ReplayCheck](ReplayCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 115 | · 1. eleven distinct files |
| 139 | · 2. empty means empty |
| 151 | · 3. three cities that do not touch |
| 192 | · 4. names |
| 212 | · 5. the version stamp |
| 239 | · 6. each slot round-trips into its own city |
| 257 | · 7. the autosave |
| 313 | · 7b. the autosave holds a whole month (0.7.52) |
| 351 | · 7c. the autosave off the clock (UP1, 2026-10-22) |
| 354 | · 7d. a file held open while a write swaps over it (LB3) |
| 357 | · 7e. the skip's end, the close and the player's Save (UP6, 2026-11-06) |
| 362 | · 8. histories are per slot |
| 380 | 7c. THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) |
| 505 | 7e. THE SKIP'S END, THE CLOSE AND THE PLAYER'S SAVE (UP6, 2026-11-06) |
| 1547 | · 7c.2 to 7c.7: the writer, on a city whose history is as long as a kept one |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 402 | `SaveSlotCheck.GROWN_MONTHS` | `180` | How many months 7c grows its city: long enough that the lists and books a city reaches by itself hold something - the inbox is empty at month 124 of this fixture and has a notice by 183, the bonds' books have orders f... |
| 405 | `SaveSlotCheck.RELEASE_ON_REFUSAL` | `2` | The refused try of the swap at which 7d lets go of the file it holds: the second of GameFiles.SWAP_RETRIES, well inside them; the swap's own count, no clock (SS2). |
| 519 | `SaveSlotCheck.LANDS_WITHIN_SECONDS` | `10` | How long a Save's result is waited for before the check calls it lost. |
| 1577 | `SaveSlotCheck.SILENT` | `new PrintStream(OutputStream.nullOutputStream())` | The stream the model's per-month printing goes to while 7c steps months: each month prints some forty lines, and nobody reads them here. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 85 | `static int fails` |  |
| 1442 | `final List<String> unfilled` |  |
| 1443 | `private int next` |  |
| 1444 | `private int depth` |  |
| 2240 | `final IdentityHashMap<Object, String> mutable` | Every mutable object reached, by identity, with the path it was first reached by. |
| 2243 | `final List<String> opaque` | Each object of a class the walk cannot see into: its path and its class. |
| 2246 | `private final IdentityHashMap<Object, Boolean> walked` | The containers already walked (mutable or not): a cycle, or a shared one, is walked once. |
| 2249 | `private final IdentityHashMap<Object, Boolean> settled` | What isImmutable() has settled for a model object: true while it is being settled, which is how a cycle ends. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 83 | 2363 | **type** `public class SaveSlotCheck` | Verifies the slot system: ten saves plus an autosave, the version stamp, and the labels the menu is drawn from. |
| 87 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 92 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 103 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 110 | 269 | `public static void main(String[] args) throws Exception` |  |

### 7c. THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) (lines 380-504)

| line | len | member | says |
|---:|---:|---|---|
| 419 | 85 | `static void heldOpen() throws Exception` | 7d (LB3's gate review, 2026-10-31): a write's swap over a file another handle has open. |

### 7e. THE SKIP'S END, THE CLOSE AND THE PLAYER'S SAVE (UP6, 2026-11-06) (lines 505-1546)

| line | len | member | says |
|---:|---:|---|---|
| 522 | 11 | `static GameFiles.Result landed(String label, java.util.concurrent.CompletableFuture<GameFiles.Result> future)` | A Save's result, or null after a FAIL line when none came within LANDS_WITHIN_SECONDS. |
| 535 | 7 | `static boolean returnsAtOnce(Runnable call) throws InterruptedException` | Runs {@code call} on a thread of its own and says whether it came back within five seconds: a Save that waits for a held writer never does. |
| 544 | 4 | `static void makeObstacle(Path tmp) throws IOException` | A folder with a file in it where the write streams its .tmp: no write can open it (a read-only folder would not stop one on Windows), as 7c.6. |
| 550 | 11 | `static Map<String, String> hashed(Path folder) throws Exception` | Every regular file in a folder by name, with its bytes' SHA-256. |
| 563 | 8 | `static boolean refuses(Runnable call)` | True when {@code call} throws an IllegalArgumentException. |
| 573 | 6 | `static int lastMonthOf(Path historyFile)` | The last month a history file's axis runs to, or -1 when it is not whole JSON. |
| 581 | 5 | `static GameFiles.Result quietlyResult(java.util.function.Supplier<GameFiles.Result> call)` | The result of {@code call} with the model's printing swallowed. |
| 588 | 50 | `static void targetFailureControls(Path target) throws Exception` | A refused target must report without entering the queue; an unexpected worker failure uses its retained target. |
| 639 | 5 | `static int pendingPlayerSaves(Game game) throws ReflectiveOperationException` |  |
| 646 | 149 | `static void targetResolutionFailures(Game source) throws Exception` | A real unresolved native alias exercises submit, the player's callback, draining/reporting and the next autosave-target Save. |
| 797 | 12 | `private static void expectedAvailabilityUpsert(JsonArray notices, Notice incoming)` | Exact expected refresh/append; every unrelated JSON member and notice remains in its original order. |
| 810 | 7 | `private static void noticeJsonDifferences(JsonArray expected, JsonArray actual)` |  |
| 818 | 14 | `static boolean nativeTargetAlias(Path alias, Path real) throws Exception` |  |
| 833 | 211 | `static void skipEndCloseAndSave() throws Exception` |  |
| 1046 | 173 | `static void autosaveReviewFollowUps() throws Exception` | UP6b: cause a broken skip, a late report and a failed save beside newer history, on scratch files. |
| 1221 | 4 | `static int lastMonthOfHistory(Game city)` | The last completed month in the live history, before any attempted save can obscure it. |
| 1234 | 97 | `static void offTheClock() throws Exception` | 7c: grows the city and runs the subsections on it. |
| 1340 | 80 | `static void copiesOnFilledStates()` | 7c.1b: the setters that copy, on states the grown city cannot reach (a bank rescue's preferred, the fund's resolutions and orders, a site on overtime): each is given an object with every field filled, and what the sav... |
| 1422 | 9 | `static void copiesOf(String label, Object source, Object held)` | `held` writes the JSON `source` does and shares no mutable object with it; `source` has something in it to share. |
| 1440 | 88 | **type** `static final class Filler` | An instance of a model class with every Gson-visible field set to a value that is not its default: a number, a string, the last constant of an enum, two elements in each array, list and map, a nested model object fill... |
| 1446 | 23 | `<T> T make(Class<T> type)` _(in SaveSlotCheck.Filler)_ |  |
| 1470 | 36 | `private Object value(java.lang.reflect.Type type)` _(in SaveSlotCheck.Filler)_ |  |
| 1508 | 19 | `private Object recordValue(Class<?> type)` _(in SaveSlotCheck.Filler)_ | A saved record has no mutable setters; construct all its persistent components rather than skipping its fields. |
| 1529 | 6 | `static void assertNoneShared(String label, Walk first, Walk second)` |  |
| 1536 | 10 | `static void assertNoneUnseen(String label, Walk first, Walk second)` |  |

### 7c.2 to 7c.7: the writer, on a city whose history is as long as a kept one (lines 1547-2445)

| line | len | member | says |
|---:|---:|---|---|
| 1550 | 3 | `static long floorNanos()` | The floor in nanoseconds, as Game.nextMonth() reads it. |
| 1555 | 4 | `static void assertTimed(String label, boolean ok)` | A timing assertion's line: Timing.verdict says OK, FAIL, or SOFT with the figure and its budget. |
| 1561 | 4 | `static String autosaveName(GameFiles files)` | The slot name the autosave file carries, or null when there is no readable autosave. |
| 1567 | 8 | `static JsonObject parsed(Path file)` | A file parsed as one JSON object, or null when it is missing or is not whole JSON. |
| 1580 | 9 | `static void quietly(Runnable work)` | Runs {@code work} with System.out swallowed, and restores it. |
| 1591 | 3 | `static void step(Game city)` | One month on the clock, as the window's clock steps it (toggleNextMonth(), no wait), the model's printing swallowed. |
| 1596 | 5 | `static double median(double[] figures)` | The median of a set of figures. |
| 1611 | 18 | `static void padHistory(HistorySave history)` | Grows a history to MONTHLY_KEPT months through its own recording path (HistorySave.appendMonth(), which ends in the fold recordMonth() ends in), each series given its own last recorded value, or 0 for an empty one. |
| 1635 | 10 | `static void wholeOnDisk(String which, Game city, GameFiles files)` | The autosave on disk, read back: its save and its history both whole JSON, the save at the city's month, the history as long as the city's (no month has run since it was asked for). |
| 1647 | 14 | `static Thread releaseLater(long ms, AtomicLong releasedAt)` | Lets the held writer go after {@code ms}, on a thread of its own; {@code releasedAt} reads 0 until it has (nanoTime, set just before the release). |
| 1672 | 61 | `static void clockCost(Game city, GameFiles files, long[] now) throws Exception` | 7c.2: the clock. |
| 1744 | 65 | `static void writtenBehind(Game city, GameFiles files) throws Exception` | 7c.3: what the writer writes is what the old way writes. |
| 1811 | 15 | `static boolean[] historyWithoutJobToken(String one, String two)` | The existing two trees identify only root job metadata; all other native characters and tree values stay exact. |
| 1836 | 26 | `static void oneAtATimeAlwaysWhole(Game city, GameFiles files)` | 7c.4: two autosaves asked for back to back. |
| 1870 | 56 | `static void queuedSaveAs(Game city, GameFiles files) throws Exception` | Two autosaves and a Save As between them queue whole (SVS1: inside one JVM, writes to one slot queue whole, callbacks kept, never replaced by path): the autosave asked for first, the Save As at another target, and a s... |
| 1928 | 9 | `static JsonObject queueState(Game city)` | Model readers capture the stock figures, debts and changed policy independently of writer metadata. |
| 1938 | 5 | `static JsonObject queueHistory(HistorySave history)` |  |
| 1944 | 9 | `static boolean queueReopens(GameFiles files, int slot, SaveWriter.Job snapshot, JsonObject state) throws Exception` |  |
| 1964 | 72 | `static void theWaits(Game city, GameFiles files) throws Exception` | 7c.5: a load, a numbered save, a skip and Quit each wait for an autosave still in the writer. |
| 2044 | 42 | `static void aWriteThatFails(Game city, GameFiles files) throws Exception` | 7c.6: a write that fails. |
| 2096 | 65 | `static void theFloor(Game city, GameFiles files, long[] now) throws Exception` | 7c.7: the floor of real time. |
| 2169 | 45 | `static Game grownCity(GameFiles files, int months)` | The playtest's city, founded and played to `months`, on `files` (a scratch folder): the founding, the first builds, the schools and the advice, as LongPlaytest plays them, with its map made so the save carries one. |
| 2237 | 171 | **type** `static final class Walk` | What Gson would write of an object, as sets of identities: every object in it that someone could still change (a list, a map, an array that is not empty, a model object with a non-final field), each with the path it w... |
| 2251 | 5 | `static Walk of(Object root, String name)` _(in SaveSlotCheck.Walk)_ |  |
| 2258 | 12 | `static List<String> shared(Walk first, Walk second)` _(in SaveSlotCheck.Walk)_ | The paths, in the first walk, of every mutable object in both: "path (and where the second reached it): class". |
| 2271 | 7 | `private static boolean isLeaf(Object o)` _(in SaveSlotCheck.Walk)_ |  |
| 2279 | 3 | `private static boolean isModel(Class<?> c)` _(in SaveSlotCheck.Walk)_ |  |
| 2284 | 7 | `private static boolean isMutableJdk(Class<?> c)` _(in SaveSlotCheck.Walk)_ | The JDK's collections that Gson writes and anyone can still change. |
| 2293 | 7 | `private static boolean isImmutableJdk(Class<?> c)` _(in SaveSlotCheck.Walk)_ | List.of and its kin, and Collections' empty and singleton collections: nobody can change them. |
| 2302 | 12 | `private static List<Field> fieldsOf(Class<?> c)` _(in SaveSlotCheck.Walk)_ | Gson's fields of a model object: declared, up the chain, not static, transient or synthetic. |
| 2315 | 7 | `private static Object get(Field f, Object o)` _(in SaveSlotCheck.Walk)_ |  |
| 2324 | 23 | `private boolean isImmutable(Object o)` _(in SaveSlotCheck.Walk)_ | True when nobody can change this value: the same test as the walk's, without recording anything. |
| 2349 | 5 | `private boolean record(Object o, String path)` _(in SaveSlotCheck.Walk)_ | Records `o` under `path`; false when it was reached before (its first path stands, and it is not walked again). |
| 2355 | 52 | `private void visit(Object o, String path)` _(in SaveSlotCheck.Walk)_ |  |
| 2410 | 3 | `static void wholeMonth(String which, Game city, GameFiles files)` | The autosave as `city` stands now: wholeMonth(which, city, files, city.getMonth()). |
| 2419 | 18 | `static void wholeMonth(String which, Game city, GameFiles files, int month)` | Loads the autosave and plays two single months on (single, so neither writes it again): it carries `month`, its history ends at that month, and after the two its history runs one month at a time to the city's. |
| 2438 | 7 | `static void cleanUp(Path root)` |  |

