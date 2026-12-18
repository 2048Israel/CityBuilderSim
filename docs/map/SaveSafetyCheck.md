# SaveSafetyCheck.java - 1,625 lines · 71 methods · 11 constants · harnesses

`ham/citybuildersim/SaveSafetyCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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
>       running game's log as it was (SVS1 REV #15, #20). REV5 holds the same with in-use.lock read-only (SVS1 REV #5),
>       REV5b with both lock files beside saves/ read-only, by the third, in saves/, and REV5c with all three read-only,
>       the one in saves/ made writable again (SVS1 REV round 2 #5).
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
> Child: 2a (twice), REV5, REV5b and REV5c (once each) start a JVM (this class with --child launch <root>) whose APPDATA, XDG_DATA_HOME and user.home
> name a scratch root; it runs the game's start-up gate, CityBuilderSim.gate (main's first act), and says what it decided, and it
> refuses to run it at all unless the game's folder it finds is the scratch root's. It builds no Game, and never runs main itself.

**Uses:** [GameFiles](GameFiles.md) (148), [Game](Game.md) (64), [SaveFolderClaim](SaveFolderClaim.md) (38), [SavePaths](SavePaths.md) (12), [Currency](Currency.md) (11), [SaveHeader](SaveHeader.md) (11), [SaveWriter](SaveWriter.md) (11), [GameLog](GameLog.md) (7), [TempDirs](TempDirs.md) (6), [GameVersion](GameVersion.md) (4), [Notice](Notice.md) (2), [TaxPolicy](TaxPolicy.md) (2), [Founding](Founding.md) (1), [CityBuilderSim](CityBuilderSim.md) (1)

**Used by (1):** [FirstHourCheck](FirstHourCheck.md)

## Sections

| line | section |
|---:|---|
| 103 | fixtures |
| 355 | the child |
| 384 | the sections |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `SaveSafetyCheck.CHILD_SECONDS` | `60` | The longest a child JVM may take, in seconds: it runs the game's start-up to its gate and ends, about 16 s on a busy laptop. |
| 75 | `SaveSafetyCheck.SLOT` | `10` | The slot the sections keep a city in; slots 1 to 9 are the player's. |
| 78 | `SaveSafetyCheck.AUTOSAVED` | `"This city is autosaved."` | What Game.autosaveStatus() says while every autosave path is working (UP6b). |
| 81 | `SaveSafetyCheck.AUTOSAVE_FAILED` | `"The last autosave could not be written"` | What Game.autosaveStatus() starts with after an autosave that did not land whole (SVS1). |
| 84 | `SaveSafetyCheck.AUTOSAVES_OFF` | `"Autosaves are off"` | What Game.autosaveStatus() starts with after a month threw and the autosaves were switched off (UP6b, SVS1). |
| 87 | `SaveSafetyCheck.PAUSED_KEY` | `"autosave-paused"` | The inbox's key for the notice that autosaves are off (Inbox.autosavesPaused). |
| 233 | `SaveSafetyCheck.OTHER_MONEY` | `new Currency("Crown", "Crowns", "CRN", "Kr", "CRN Kr")` | The money the other city is founded with: not the default city's, so a window left writing it is seen (REV 19). |
| 278 | `SaveSafetyCheck.WINDOWS` | `System.getProperty("os.name", "").startsWith("Windows")` | Whether this runs on Windows, where another program's lock refuses this game's reads of a file (REV 2, REV 3). |
| 358 | `SaveSafetyCheck.STARTUP_LINE` | `"START-UP "` | How the child's line saying what the start-up's gate decided begins, followed by the claim's outcome (SVS1 REV #15). |
| 402 | `SaveSafetyCheck.RUNNING_GAME_LOG` | `"2a: the running game's own log, which a second copy leaves as it was\n"` | The line 2a writes in the running game's log before a second copy starts: still there, alone, after it (SVS1 REV #20). |
| 1398 | `SaveSafetyCheck.HISTORY_NOT_AUTOSAVED` | `"The last autosave saved the city, but not its history"` | What autosaveStatus() says after an autosave that saved the city but not its history (SVS1 REV #18). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `static int fails` |  |
| 68 | `static PrintStream out` |  |
| 69 | `static PrintStream quiet` |  |
| 90 | `static GameFiles cityFiles` | The folder and the game sections 6, 7 and 8 share; made by the first of them to run. |
| 91 | `static Game city` |  |
| 236 | `static GameFiles otherFiles` | The folder of another city, founded with OTHER_MONEY and autosaved once: what a sync program or another build puts in the player's folder. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 1561 | **type** `public class SaveSafetyCheck` | A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study). |
| 93 | 4 | `static void check(String label, boolean ok)` |  |
| 99 | 3 | `static void figure(String line)` | A figure the section measured, printed under its checks. |

### fixtures (lines 103-354)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 3 | `static GameFiles scratch()` | A folder of its own, in this JVM's scratch area; never the player's. |
| 111 | 5 | `static Game found(GameFiles files)` | A founded default city in the given folder. |
| 118 | 7 | `static Game sharedCity()` | The city sections 6, 7 and 8 share, founded on the first call. |
| 126 | 3 | `static void playTo(Game g, int month)` |  |
| 130 | 3 | `static String cityOf(Game g)` |  |
| 134 | 4 | `static long size(Path file)` |  |
| 140 | 8 | `static JsonObject parsed(Path file)` | A file parsed as one JSON object, or null when it is missing or not whole JSON. |
| 150 | 4 | `static int monthOf(Path save)` | The month a save file holds, or -1 when it is missing or not whole JSON. |
| 156 | 4 | `static String cityIdOf(Path save)` | The city a save file is of, or null. |
| 162 | 4 | `static String tokenOf(Path save)` | The write a save file is of (its savePairToken), or null. |
| 168 | 6 | `static int lastMonthOf(Path history)` | The last month a history file's axis runs to, or -1 when it is missing or not whole JSON. |
| 176 | 9 | `static String listing(GameFiles files, int slot) throws IOException` | Each file of a slot with its size in bytes (a folder is shown with a slash), as "autosave.json=1234 autosave.json.bak=987". |
| 187 | 5 | `static List<String> namesIn(Path folder) throws IOException` | The names of what a folder holds, sorted. |
| 194 | 5 | `static List<String> treeIn(Path folder) throws IOException` | Every file under a folder, its subfolders' too, by its path from the folder with '/' between names, sorted (SVS1 REV round 2 #5: saves/'s lock). |
| 201 | 8 | `static String firstDifference(Path a, Path b)` | The first top-level key, past what every write stamps (GameFiles.WRITE_STAMPS), whose value differs between two saves; "none" when none does. |
| 210 | 3 | `static String describe(Path save)` |  |
| 214 | 3 | `static String result(GameFiles.Result r)` |  |
| 219 | 5 | `static Game loaded(GameFiles files, int slot)` | A new game on the folder that loaded one numbered save, as the player's load does. |
| 226 | 5 | `static Game cityAutosaving()` | The shared city with its autosaves running: a new city in the same game when an earlier section latched them off (8b, REV 3). |
| 239 | 11 | `static GameFiles otherCity()` | Another city's folder (REV 3, 4, 19), founded on the first call. |
| 252 | 6 | `static void syncSlot(GameFiles from, int fromSlot, GameFiles to, int toSlot) throws IOException` | A slot's three files put over another slot's, as a sync program puts them: the city, its history and its map (one it lacks is removed). |
| 259 | 4 | `static void copyOver(Path from, Path to) throws IOException` |  |
| 265 | 5 | `static String hashOf(Path file)` | A file's content hash, or "missing" / "unreadable". |
| 272 | 4 | `static boolean readable(Path file)` | Whether this game can read a file's bytes now. |
| 285 | 10 | `static AutoCloseable holdLikeSync(Path file) throws IOException` | A file this game cannot read just now, as a sync program uploading it makes it: on Windows another handle's lock over all of it; elsewhere, where locks only advise (the gate box), its permissions taken away. |
| 297 | 5 | `static boolean skipped(boolean premise, String section)` | Off Windows, a held file this account can still read: the section is skipped, said once, rather than failed. |
| 304 | 3 | `static SaveHeader onlyCopy(GameFiles files)` | The autosave's only copy as autosaveOnlyCopy() names it, or null. |
| 309 | 3 | `static boolean nothingToKeep(GameFiles files)` | Whether autosaveOnlyCopy() tells the window there is nothing in the autosave to keep. |
| 314 | 3 | **type** `record Child(int exit, boolean timedOut, double seconds, List<String> lines)` | What the second program a player starts on the same folder did: its lines, how it ended and how long it took. |
| 315 | 1 | `boolean said(String text)` _(in SaveSafetyCheck.Child)_ |  |
| 322 | 4 | `static Path gameFolderUnder(Path root)` | The game's folder under a scratch root, found the way the game finds its own (GameFiles.defaultDirectory) when APPDATA, XDG_DATA_HOME and user.home all name that root (SVS1 REV #15). |
| 331 | 23 | `static Child runChild(String mode, Path root) throws Exception` | Starts this class in a JVM of its own on a scratch root, waits for it, and ends only that process if it overruns. |

### the child (lines 355-383)

| line | len | member | says |
|---:|---:|---|---|
| 365 | 18 | `static void child(String mode, Path root)` | What the child JVM does (SVS1 REV #15): the game's own start-up gate, CityBuilderSim.gate (main's first act, the claim and the log), then a line saying what it decided; never the rest of main, which marks a player's g... |

### the sections (lines 384-1625)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 1 | **type** `interface Section` |  |
| 386 | 1 | `void run() throws Exception` _(in SaveSafetyCheck.Section)_ |  |
| 388 | 12 | `static void section(String name, Section body)` |  |
| 405 | 4 | `static void childFigures(String who, Child child)` | A child's figures: its lines, then how it ended and how long it took. |
| 418 | 51 | `static void secondCopy() throws Exception` | 2a (DS-SAVE finding 2; SVS1 REV #15, #20). |
| 471 | 7 | `static boolean opensForWriting(Path file)` | Whether this program can open a file for writing: the premise REV5 needs false. |
| 486 | 27 | `static void rev5() throws Exception` | REV5 (REV-SVS1 round 1 #5). |
| 520 | 35 | `static void rev5b() throws Exception` | REV5b (REV-SVS1 round 2 #5). |
| 561 | 34 | `static void rev5c() throws Exception` | REV5c (REV-SVS1 round 2 #5, the third's own premise). |
| 600 | 29 | `static void twoWriters() throws Exception` | 2b (REV-SAVE1-r3 P1; DS-SAVE finding 2). |
| 636 | 55 | `static void quitWithFailingSave() throws Exception` | 6 (DS-SAVE finding 6). |
| 694 | 5 | `static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` | The in-JVM write mutexes by lock file, as SaveCompatibilityCheck reaches them (GameFiles.WRITE_LOCKS is private). |
| 701 | 24 | `static<T> T whileSlot0Held(GameFiles files, java.util.concurrent.Callable<T> body) throws Exception` | What {@code body} returns while another thread holds slot 0's write mutex, as section 6 holds it: an exit's save cannot land (REV 4c). |
| 732 | 58 | `static void oneAutosavePerCity() throws Exception` | 7 (DS-SAVE finding 7). |
| 796 | 52 | `static void monthThatThrows() throws Exception` | 8 (DS-SAVE finding 8). |
| 855 | 48 | `static void rev2() throws Exception` | REV 2 (REV-SVS1 #2). |
| 909 | 27 | `static void rev3() throws Exception` | REV 3 (REV-SVS1 #3). |
| 938 | 15 | `static void rev3Held(Game g, GameFiles files, Path auto, String listed) throws Exception` | REV 3a and 3c, while the autosave is held. |
| 955 | 29 | `static void rev3b(Game g, GameFiles files, Path auto, Path bak) throws Exception` | REV 3b: another city put in slot 0 by a sync, and two autosaves of the city in play over it, then its close. |
| 990 | 25 | `static void rev3d() throws Exception` | REV 3d (REV-SVS1 round 2 #1). |
| 1021 | 31 | `static void rev3f() throws Exception` | REV 3f and 3g (REV-SVS1 round 2, the game's own slot 0: guards that a tokenless autosave of the city in play and a save of slot 0 by hand stay replaceable). |
| 1058 | 32 | `static void rev3h() throws Exception` | REV 3h (REV-SVS1 round 2, the unreadable card). |
| 1096 | 38 | `static void rev4() throws Exception` | REV 4 (REV-SVS1 #4). |
| 1140 | 32 | `static void rev4c() throws Exception` | REV 4c (REV-SVS1 round 2 #3). |
| 1178 | 41 | `static void rev16() throws Exception` | REV 16 (REV-SVS1 #16). |
| 1221 | 13 | `private static SaveWriter.Task recordingWrite(Path target, CountDownLatch writing, CountDownLatch mayLand)` | A recording write that lands at once, or ({@code writing} and {@code mayLand} given) says it is writing and waits to land. |
| 1239 | 17 | `static void rev19() throws Exception` | REV 19 (REV-SVS1 #19). |
| 1264 | 40 | `static void rev6() throws Exception` | REV 6 (REV-SVS1 #6). |
| 1306 | 6 | `static List<String> backupTrio(GameFiles files, int slot)` | The slot's three backup files' hashes: its city's, its map's and its history's. |
| 1314 | 12 | `static List<String> newerOverOurs(Game g, String label)` | REV 6's slot made again: this build saves the shared city, then a build one save format up saves over it. |
| 1333 | 19 | `static void rev6b() throws Exception` | REV 6b (REV-SVS1 round 2 #6). |
| 1359 | 37 | `static void rev6c() throws Exception` | REV 6c (REV-SVS1 round 2 #7). |
| 1401 | 8 | `static Game autosavedNewCity(String section)` | A new city in the shared game, played to month 2 and autosaved there: REV 8, 10 and 18 begin from it. |
| 1416 | 22 | `static void rev8() throws Exception` | REV 8 (REV-SVS1 #8). |
| 1444 | 29 | `static void rev10() throws Exception` | REV 10 (REV-SVS1 #10). |
| 1479 | 25 | `static void rev18() throws Exception` | REV 18 (REV-SVS1 #18). |
| 1511 | 75 | `static void rev11() throws Exception` | REV 11 (REV-SVS1 #11, #19). |
| 1587 | 38 | `public static void main(String[] args) throws Exception` |  |

