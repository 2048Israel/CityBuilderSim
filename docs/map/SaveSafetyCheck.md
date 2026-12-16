# SaveSafetyCheck.java - 523 lines · 29 methods · 6 constants · harnesses

`ham/citybuildersim/SaveSafetyCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study).
> 
> WHAT THIS HAS TO PROVE, AND WHY. Five findings of the study were red on 0.9.345, each reached the way a player could reach it, and
> SVS1 mended them; each section builds that way and states the SAFE law as its labels, so a return of the loss prints FAIL. None of it
> is "a save is written": SaveSlotCheck and SaveFileCheck hold that.
> 
>   2a. A SECOND COPY OF THE GAME ON A FOLDER IN USE OPENS NOTHING FOR WRITING (DS-SAVE finding 2): two copies on one folder each had
>       a writer of their own, and the one that had loaded a slot before the other saved it wrote its older city over the newer, twice
>       (on 0.9.345 the other copy's month 6 was lost to month 5 in the slot and in its backup). SaveFolderClaim gives the folder one
>       owner; the second program is told IN_USE and writes nothing, and a claim ends with the program that held it.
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
> Child: 2a starts a JVM (this class with --child claim <folder>) that claims the folder and says how it went; it builds no Game.

**Uses:** [GameFiles](GameFiles.md) (30), [Game](Game.md) (19), [SaveFolderClaim](SaveFolderClaim.md) (14), [SaveWriter](SaveWriter.md) (3), [SaveHeader](SaveHeader.md) (2), [TempDirs](TempDirs.md) (1), [SavePaths](SavePaths.md) (1), [Notice](Notice.md) (1)

## Sections

| line | section |
|---:|---|
| 94 | fixtures |
| 220 | the child |
| 230 | the sections |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 63 | `SaveSafetyCheck.CHILD_SECONDS` | `60` | The longest a child JVM may take, in seconds: it only claims a folder and ends, about a second on a busy machine. |
| 66 | `SaveSafetyCheck.SLOT` | `10` | The slot the sections keep a city in; slots 1 to 9 are the player's. |
| 69 | `SaveSafetyCheck.AUTOSAVED` | `"This city is autosaved."` | What Game.autosaveStatus() says while every autosave path is working (UP6b). |
| 72 | `SaveSafetyCheck.AUTOSAVE_FAILED` | `"The last autosave could not be written"` | What Game.autosaveStatus() starts with after an autosave that did not land whole (SVS1). |
| 75 | `SaveSafetyCheck.AUTOSAVES_OFF` | `"Autosaves are off"` | What Game.autosaveStatus() starts with after a month threw and the autosaves were switched off (UP6b, SVS1). |
| 78 | `SaveSafetyCheck.PAUSED_KEY` | `"autosave-paused"` | The inbox's key for the notice that autosaves are off (Inbox.autosavesPaused). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 59 | `static PrintStream out` |  |
| 60 | `static PrintStream quiet` |  |
| 81 | `static GameFiles cityFiles` | The folder and the game sections 6, 7 and 8 share; made by the first of them to run. |
| 82 | `static Game city` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 468 | **type** `public class SaveSafetyCheck` | A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study). |
| 84 | 4 | `static void check(String label, boolean ok)` |  |
| 90 | 3 | `static void figure(String line)` | A figure the section measured, printed under its checks. |

### fixtures (lines 94-219)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 3 | `static GameFiles scratch()` | A folder of its own, in this JVM's scratch area; never the player's. |
| 102 | 5 | `static Game found(GameFiles files)` | A founded default city in the given folder. |
| 109 | 7 | `static Game sharedCity()` | The city sections 6, 7 and 8 share, founded on the first call. |
| 117 | 3 | `static void playTo(Game g, int month)` |  |
| 121 | 3 | `static String cityOf(Game g)` |  |
| 125 | 4 | `static long size(Path file)` |  |
| 131 | 8 | `static JsonObject parsed(Path file)` | A file parsed as one JSON object, or null when it is missing or not whole JSON. |
| 141 | 4 | `static int monthOf(Path save)` | The month a save file holds, or -1 when it is missing or not whole JSON. |
| 147 | 4 | `static String cityIdOf(Path save)` | The city a save file is of, or null. |
| 153 | 6 | `static int lastMonthOf(Path history)` | The last month a history file's axis runs to, or -1 when it is missing or not whole JSON. |
| 161 | 9 | `static String listing(GameFiles files, int slot) throws IOException` | Each file of a slot with its size in bytes (a folder is shown with a slash), as "autosave.json=1234 autosave.json.bak=987". |
| 172 | 5 | `static List<String> namesIn(Path folder) throws IOException` | The names of what a folder holds, sorted. |
| 178 | 3 | `static String describe(Path save)` |  |
| 182 | 3 | `static String result(GameFiles.Result r)` |  |
| 187 | 5 | `static Game loaded(GameFiles files, int slot)` | A new game on the folder that loaded one numbered save, as the player's load does. |
| 194 | 3 | **type** `record Child(int exit, boolean timedOut, double seconds, List<String> lines)` | What the second program a player starts on the same folder did: its lines, how it ended and how long it took. |
| 195 | 1 | `boolean said(String text)` _(in SaveSafetyCheck.Child)_ |  |
| 199 | 20 | `static Child runChild(String mode, Path folder) throws Exception` | Starts this class in a JVM of its own on a folder, waits for it, and ends only that process if it overruns. |

### the child (lines 220-229)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 6 | `static void child(String mode, Path folder)` | What the child JVM does: claim the folder the parent holds (or let go of) and say how it went. |

### the sections (lines 230-523)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 1 | **type** `interface Section` |  |
| 232 | 1 | `void run() throws Exception` _(in SaveSafetyCheck.Section)_ |  |
| 234 | 12 | `static void section(String name, Section body)` |  |
| 252 | 29 | `static void secondCopy() throws Exception` | 2a (DS-SAVE finding 2). |
| 286 | 29 | `static void twoWriters() throws Exception` | 2b (REV-SAVE1-r3 P1; DS-SAVE finding 2). |
| 322 | 55 | `static void quitWithFailingSave() throws Exception` | 6 (DS-SAVE finding 6). |
| 380 | 5 | `static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` | The in-JVM write mutexes by lock file, as SaveCompatibilityCheck reaches them (GameFiles.WRITE_LOCKS is private). |
| 392 | 55 | `static void oneAutosavePerCity() throws Exception` | 7 (DS-SAVE finding 7). |
| 453 | 48 | `static void monthThatThrows() throws Exception` | 8 (DS-SAVE finding 8). |
| 502 | 21 | `public static void main(String[] args) throws Exception` |  |

