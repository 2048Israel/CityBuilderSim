# SaveSafetyCheck.java - 1,392 lines · 63 methods · 11 constants · harnesses

`ham/citybuildersim/SaveSafetyCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study).
> 
> WHAT THIS HAS TO PROVE, AND WHY. Five findings of the study were red on 0.9.345, each reached the way a player could reach it, and
> SVS1 mended them; each section builds that way and states the SAFE law as its labels, so a return of the loss prints FAIL. None of it
> is "a save is written": SaveSlotCheck and SaveFileCheck hold that.
> 
>   2a. A SECOND COPY OF THE GAME ON A FOLDER IN USE OPENS NOTHING FOR WRITING (DS-SAVE finding 2): two copies on one folder each had
>       a writer of their own, and the one that had loaded a slot before the other saved it wrote its older city over the newer, twice
>       (on 0.9.345 the other copy's month 6 was lost to month 5 in the slot and in its backup). SaveFolderClaim gives the folder one
>       owner; the second program is told IN_USE and writes nothing, and a claim ends with the program that held it. The second
>       program is the game's own start-up gate (CityBuilderSim.gate, main's first act, in a JVM of its own), and it leaves the
>       running game's log as it was (SVS1 REV #15, #20). REV5 holds the same with in-use.lock read-only (SVS1 REV #5).
>   2b. ONE WRITER, TWO REQUESTS FOR ONE SLOT: each is written in turn and each caller is told once (REV-SAVE1-r3 P1): the writer
>       replaced a waiting job for the same file and the replaced job's caller was never told.
>   6.  QUIT WITH A FAILING SAVE (finding 6): the exit save that could not land is returned to the caller, which does not exit on it,
>       the player is not told "This city is autosaved.", a refused attempt changes no file, and the retry the quit dialog offers lands.
>   7.  ONE AUTOSAVE FOR EVERY CITY (finding 7): the autosave that is a city's only copy is found, kept in a numbered slot that loads as
>       that city, and then the next city's autosaves may take slot 0 - from inside a game, and from a cold start with no city in play.
>   8.  A MONTH THAT THROWS (finding 8; 8b is the same fault inside a skip, which already kept the earlier autosave): the part-played
>       month never becomes the autosave, the close writes nothing, and the player is told autosaves are off.
> 
> Findings 3 (a crash between the files of one save), 4 (DS-LONG2 1, a refused load leaves the city in play alone) and 5 (a failed retry
> keeps the last good backup) were green on 0.9.345, closed by SAVE1; they are recorded in docs/queue/SVS1-notes.md and are not run here.
> 
> Every fixture CAUSES its condition: a real folder is claimed by a real second process, a real city is autosaved and its slot's writing
> is held by another thread, a real month throws. The model's own printing is swallowed (-Dsavesafety.verbose=true shows it;
> -Dsavesafety.only=6,7 runs the named sections alone); the figures each section measured are printed beside its checks, indented.
> 
> ONE CITY FOR THREE SECTIONS. Founding a city is most of this harness's time, so 6, 7 and 8 share one, in a folder of its own: 6 plays
> it to month 3 and 5, 7 keeps its month-5 autosave and founds a second city in the same game, 8 plays that city on until a month
> throws. Each section brings the city to the month it needs (and reads the month it is at when it asserts), so any of them runs alone;
> whichever runs first pays for the founding in its time.
> 
> Child: 2a (twice) and REV5 (once) start a JVM (this class with --child launch <root>) whose APPDATA, XDG_DATA_HOME and user.home
> name a scratch root; it runs the game's start-up gate, CityBuilderSim.gate (main's first act), and says what it decided, and it
> refuses to run it at all unless the game's folder it finds is the scratch root's. It builds no Game, and never runs main itself.

**Uses:** [GameFiles](GameFiles.md) (127), [Game](Game.md) (59), [SaveFolderClaim](SaveFolderClaim.md) (20), [Currency](Currency.md) (11), [SaveHeader](SaveHeader.md) (11), [SavePaths](SavePaths.md) (10), [SaveWriter](SaveWriter.md) (10), [GameLog](GameLog.md) (5), [TempDirs](TempDirs.md) (4), [Notice](Notice.md) (2), [TaxPolicy](TaxPolicy.md) (2), [GameVersion](GameVersion.md) (2), [Founding](Founding.md) (1), [CityBuilderSim](CityBuilderSim.md) (1)

**Used by (1):** [FirstHourCheck](FirstHourCheck.md)

## Sections

| line | section |
|---:|---|
| 101 | fixtures |
| 346 | the child |
| 375 | the sections |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `SaveSafetyCheck.CHILD_SECONDS` | `60` | The longest a child JVM may take, in seconds: it runs the game's start-up to its gate and ends, about 16 s on a busy laptop. |
| 73 | `SaveSafetyCheck.SLOT` | `10` | The slot the sections keep a city in; slots 1 to 9 are the player's. |
| 76 | `SaveSafetyCheck.AUTOSAVED` | `"This city is autosaved."` | What Game.autosaveStatus() says while every autosave path is working (UP6b). |
| 79 | `SaveSafetyCheck.AUTOSAVE_FAILED` | `"The last autosave could not be written"` | What Game.autosaveStatus() starts with after an autosave that did not land whole (SVS1). |
| 82 | `SaveSafetyCheck.AUTOSAVES_OFF` | `"Autosaves are off"` | What Game.autosaveStatus() starts with after a month threw and the autosaves were switched off (UP6b, SVS1). |
| 85 | `SaveSafetyCheck.PAUSED_KEY` | `"autosave-paused"` | The inbox's key for the notice that autosaves are off (Inbox.autosavesPaused). |
| 224 | `SaveSafetyCheck.OTHER_MONEY` | `new Currency("Crown", "Crowns", "CRN", "Kr", "CRN Kr")` | The money the other city is founded with: not the default city's, so a window left writing it is seen (REV 19). |
| 269 | `SaveSafetyCheck.WINDOWS` | `System.getProperty("os.name", "").startsWith("Windows")` | Whether this runs on Windows, where another program's lock refuses this game's reads of a file (REV 2, REV 3). |
| 349 | `SaveSafetyCheck.STARTUP_LINE` | `"START-UP "` | How the child's line saying what the start-up's gate decided begins, followed by the claim's outcome (SVS1 REV #15). |
| 393 | `SaveSafetyCheck.RUNNING_GAME_LOG` | `"2a: the running game's own log, which a second copy leaves as it was\n"` | The line 2a writes in the running game's log before a second copy starts: still there, alone, after it (SVS1 REV #20). |
| 1168 | `SaveSafetyCheck.HISTORY_NOT_AUTOSAVED` | `"The last autosave saved the city, but not its history"` | What autosaveStatus() says after an autosave that saved the city but not its history (SVS1 REV #18). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `static int fails` |  |
| 66 | `static PrintStream out` |  |
| 67 | `static PrintStream quiet` |  |
| 88 | `static GameFiles cityFiles` | The folder and the game sections 6, 7 and 8 share; made by the first of them to run. |
| 89 | `static Game city` |  |
| 227 | `static GameFiles otherFiles` | The folder of another city, founded with OTHER_MONEY and autosaved once: what a sync program or another build puts in the player's folder. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 1330 | **type** `public class SaveSafetyCheck` | A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study). |
| 91 | 4 | `static void check(String label, boolean ok)` |  |
| 97 | 3 | `static void figure(String line)` | A figure the section measured, printed under its checks. |

### fixtures (lines 101-345)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 3 | `static GameFiles scratch()` | A folder of its own, in this JVM's scratch area; never the player's. |
| 109 | 5 | `static Game found(GameFiles files)` | A founded default city in the given folder. |
| 116 | 7 | `static Game sharedCity()` | The city sections 6, 7 and 8 share, founded on the first call. |
| 124 | 3 | `static void playTo(Game g, int month)` |  |
| 128 | 3 | `static String cityOf(Game g)` |  |
| 132 | 4 | `static long size(Path file)` |  |
| 138 | 8 | `static JsonObject parsed(Path file)` | A file parsed as one JSON object, or null when it is missing or not whole JSON. |
| 148 | 4 | `static int monthOf(Path save)` | The month a save file holds, or -1 when it is missing or not whole JSON. |
| 154 | 4 | `static String cityIdOf(Path save)` | The city a save file is of, or null. |
| 160 | 4 | `static String tokenOf(Path save)` | The write a save file is of (its savePairToken), or null. |
| 166 | 6 | `static int lastMonthOf(Path history)` | The last month a history file's axis runs to, or -1 when it is missing or not whole JSON. |
| 174 | 9 | `static String listing(GameFiles files, int slot) throws IOException` | Each file of a slot with its size in bytes (a folder is shown with a slash), as "autosave.json=1234 autosave.json.bak=987". |
| 185 | 5 | `static List<String> namesIn(Path folder) throws IOException` | The names of what a folder holds, sorted. |
| 192 | 8 | `static String firstDifference(Path a, Path b)` | The first top-level key, past what every write stamps (GameFiles.WRITE_STAMPS), whose value differs between two saves; "none" when none does. |
| 201 | 3 | `static String describe(Path save)` |  |
| 205 | 3 | `static String result(GameFiles.Result r)` |  |
| 210 | 5 | `static Game loaded(GameFiles files, int slot)` | A new game on the folder that loaded one numbered save, as the player's load does. |
| 217 | 5 | `static Game cityAutosaving()` | The shared city with its autosaves running: a new city in the same game when an earlier section latched them off (8b, REV 3). |
| 230 | 11 | `static GameFiles otherCity()` | Another city's folder (REV 3, 4, 19), founded on the first call. |
| 243 | 6 | `static void syncSlot(GameFiles from, int fromSlot, GameFiles to, int toSlot) throws IOException` | A slot's three files put over another slot's, as a sync program puts them: the city, its history and its map (one it lacks is removed). |
| 250 | 4 | `static void copyOver(Path from, Path to) throws IOException` |  |
| 256 | 5 | `static String hashOf(Path file)` | A file's content hash, or "missing" / "unreadable". |
| 263 | 4 | `static boolean readable(Path file)` | Whether this game can read a file's bytes now. |
| 276 | 10 | `static AutoCloseable holdLikeSync(Path file) throws IOException` | A file this game cannot read just now, as a sync program uploading it makes it: on Windows another handle's lock over all of it; elsewhere, where locks only advise (the gate box), its permissions taken away. |
| 288 | 5 | `static boolean skipped(boolean premise, String section)` | Off Windows, a held file this account can still read: the section is skipped, said once, rather than failed. |
| 295 | 3 | `static SaveHeader onlyCopy(GameFiles files)` | The autosave's only copy as autosaveOnlyCopy() names it, or null. |
| 300 | 3 | `static boolean nothingToKeep(GameFiles files)` | Whether autosaveOnlyCopy() tells the window there is nothing in the autosave to keep. |
| 305 | 3 | **type** `record Child(int exit, boolean timedOut, double seconds, List<String> lines)` | What the second program a player starts on the same folder did: its lines, how it ended and how long it took. |
| 306 | 1 | `boolean said(String text)` _(in SaveSafetyCheck.Child)_ |  |
| 313 | 4 | `static Path gameFolderUnder(Path root)` | The game's folder under a scratch root, found the way the game finds its own (GameFiles.defaultDirectory) when APPDATA, XDG_DATA_HOME and user.home all name that root (SVS1 REV #15). |
| 322 | 23 | `static Child runChild(String mode, Path root) throws Exception` | Starts this class in a JVM of its own on a scratch root, waits for it, and ends only that process if it overruns. |

### the child (lines 346-374)

| line | len | member | says |
|---:|---:|---|---|
| 356 | 18 | `static void child(String mode, Path root)` | What the child JVM does (SVS1 REV #15): the game's own start-up gate, CityBuilderSim.gate (main's first act, the claim and the log), then a line saying what it decided; never the rest of main, which marks a player's g... |

### the sections (lines 375-1392)

| line | len | member | says |
|---:|---:|---|---|
| 377 | 1 | **type** `interface Section` |  |
| 377 | 1 | `void run() throws Exception` _(in SaveSafetyCheck.Section)_ |  |
| 379 | 12 | `static void section(String name, Section body)` |  |
| 396 | 4 | `static void childFigures(String who, Child child)` | A child's figures: its lines, then how it ended and how long it took. |
| 409 | 48 | `static void secondCopy() throws Exception` | 2a (DS-SAVE finding 2; SVS1 REV #15, #20). |
| 459 | 7 | `static boolean opensForWriting(Path file)` | Whether this program can open a file for writing: the premise REV5 needs false. |
| 474 | 27 | `static void rev5() throws Exception` | REV5 (REV-SVS1 round 1 #5). |
| 506 | 29 | `static void twoWriters() throws Exception` | 2b (REV-SAVE1-r3 P1; DS-SAVE finding 2). |
| 542 | 55 | `static void quitWithFailingSave() throws Exception` | 6 (DS-SAVE finding 6). |
| 600 | 5 | `static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` | The in-JVM write mutexes by lock file, as SaveCompatibilityCheck reaches them (GameFiles.WRITE_LOCKS is private). |
| 607 | 24 | `static<T> T whileSlot0Held(GameFiles files, java.util.concurrent.Callable<T> body) throws Exception` | What {@code body} returns while another thread holds slot 0's write mutex, as section 6 holds it: an exit's save cannot land (REV 4c). |
| 638 | 58 | `static void oneAutosavePerCity() throws Exception` | 7 (DS-SAVE finding 7). |
| 702 | 52 | `static void monthThatThrows() throws Exception` | 8 (DS-SAVE finding 8). |
| 761 | 48 | `static void rev2() throws Exception` | REV 2 (REV-SVS1 #2). |
| 815 | 27 | `static void rev3() throws Exception` | REV 3 (REV-SVS1 #3). |
| 844 | 15 | `static void rev3Held(Game g, GameFiles files, Path auto, String listed) throws Exception` | REV 3a and 3c, while the autosave is held. |
| 861 | 29 | `static void rev3b(Game g, GameFiles files, Path auto, Path bak) throws Exception` | REV 3b: another city put in slot 0 by a sync, and two autosaves of the city in play over it, then its close. |
| 896 | 25 | `static void rev3d() throws Exception` | REV 3d (REV-SVS1 round 2 #1). |
| 926 | 28 | `static void rev3e() throws Exception` | REV 3e (REV-SVS1 round 2 #2). |
| 960 | 38 | `static void rev4() throws Exception` | REV 4 (REV-SVS1 #4). |
| 1004 | 32 | `static void rev4c() throws Exception` | REV 4c (REV-SVS1 round 2 #3). |
| 1042 | 41 | `static void rev16() throws Exception` | REV 16 (REV-SVS1 #16). |
| 1085 | 13 | `private static SaveWriter.Task recordingWrite(Path target, CountDownLatch writing, CountDownLatch mayLand)` | A recording write that lands at once, or ({@code writing} and {@code mayLand} given) says it is writing and waits to land. |
| 1103 | 17 | `static void rev19() throws Exception` | REV 19 (REV-SVS1 #19). |
| 1128 | 38 | `static void rev6() throws Exception` | REV 6 (REV-SVS1 #6). |
| 1171 | 8 | `static Game autosavedNewCity(String section)` | A new city in the shared game, played to month 2 and autosaved there: REV 8, 10 and 18 begin from it. |
| 1186 | 22 | `static void rev8() throws Exception` | REV 8 (REV-SVS1 #8). |
| 1214 | 29 | `static void rev10() throws Exception` | REV 10 (REV-SVS1 #10). |
| 1249 | 25 | `static void rev18() throws Exception` | REV 18 (REV-SVS1 #18). |
| 1281 | 75 | `static void rev11() throws Exception` | REV 11 (REV-SVS1 #11, #19). |
| 1357 | 35 | `public static void main(String[] args) throws Exception` |  |

