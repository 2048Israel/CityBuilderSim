# SaveFolderClaim.java - 173 lines · 8 methods · 5 constants · model

`ham/citybuildersim/SaveFolderClaim.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The one game that may write a save folder: an operating-system lock on small files in the game's folder, taken by the
> launcher before anything else opens a file there (CityBuilderSim.main, SVS1 REV #20) and held until the program ends, so a
> second copy of the game started on the same folder says so and opens nothing for writing, its log included. No JavaFX.
> 
> WHY (SVS1, 2026-12-16; DS-SAVE finding 2, REV-SAVE1-r3's three two-writer findings)
> 
> Two copies of the game on one folder each had a writer of their own. SAVE1's slot locks let one write in at a time, but
> not one game: each copy still played and saved from its own city, so a copy that had loaded a slot before the other saved
> it wrote its older city over the newer one, twice, and the slot and its backup both held it (SaveSafetyCheck 2a on 0.9.345:
> the other copy's month 6 lost to month 5 in both files). The recording's temporary files and rewinds, and the graphs one
> window offered from another's backups, had only a JVM mutex between them. One owner a folder closes the class where it
> starts.
> 
> Two lock files sit beside saves/, and the third in it, beside SAVE1's slot write locks (GameFiles' *.write.lock): empty
> files a sync client that carries the saves may carry, and no sync client writes the game's folder mid-session by default
> (SVS1-notes, REV round 2). The operating system lets go of the locks when the process ends, however it ends, so a crash
> leaves nothing to clear and the next start claims the folder again. A folder that cannot be locked at all (a filesystem without locks, a folder the game cannot write)
> is not refused: the game runs as it always has, and its saves fail there as they would have, with their own messages.
> 
> TWO FILES (SVS1 REV #5, 2026-12-17). One lock file the game could not open (restored read-only from a backup, copied from a
> read-only medium, owned by another account) made every copy's claim UNAVAILABLE, and two copies ran on writable saves. Each
> claim now locks every file of LOCK_FILES it can open, in the one order: IN_USE at the first another program holds, CLAIMED
> when it locked one or more, UNAVAILABLE only when it could open none. A copy that cannot open in-use.lock still meets the
> other copy's lock on in-use-2.lock, and with the same order two claims never each hold the file the other wants.
> 
> THE THIRD, IN SAVES/ (SVS1 REV round 2 #5, 2026-12-17). Whatever made one lock file read-only can make both, and then both
> copies ran UNAVAILABLE on writable saves. The last lock file is in-use.lock inside saves/ itself, the folder every save is
> written in (its .tmp first): UNAVAILABLE is left only when saves/ cannot take a lock file, and then no save is written
> there either; that lock file itself, found read-only, the claim makes writable again (it is the game's own file, in the
> folder the game must write). It is the last in the order, so a second copy that meets IN_USE at the first creates nothing, saves/ included.

**Uses:** [SavePaths](SavePaths.md) (2), [GameFiles](GameFiles.md) (1)

**Used by (4):** [CityBuilderSim](CityBuilderSim.md), [FirstHourCheck](FirstHourCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [UserInterface](UserInterface.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 64 | `SaveFolderClaim.Outcome.CLAIMED` | This program holds the folder: now, or since an earlier claim. |
| 66 | `SaveFolderClaim.Outcome.IN_USE` | Another program holds it: a copy of the game is already running on this folder. |
| 68 | `SaveFolderClaim.Outcome.UNAVAILABLE` | The folder could not be locked at all; the game runs without the claim (see the class's last paragraph). |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `SaveFolderClaim.LOCK_FILE` | `"in-use.lock"` | The lock's first file, in the game's folder beside saves/: empty, and never read. |
| 53 | `SaveFolderClaim.FALLBACK_LOCK_FILE` | `"in-use-2.lock"` | The lock's second file beside the first, locked as well, so a copy that cannot open one still meets the other's lock here (SVS1 REV #5). |
| 56 | `SaveFolderClaim.SAVES_LOCK_FILE` | `GameFiles.SAVES_FOLDER + "/" + LOCK_FILE` | The lock's third file, in-use.lock inside saves/, where the saves are written, so a lock is left wherever a save can be (SVS1 REV round 2 #5). |
| 59 | `SaveFolderClaim.LOCK_FILES` | `List.of(LOCK_FILE, FALLBACK_LOCK_FILE, SAVES_LOCK_FILE)` | Every lock file, relative to the game's folder, in the one order each copy takes them: saves/'s last, so IN_USE at the first creates nothing (SVS1 REV #5). |
| 74 | `SaveFolderClaim.HELD` | `new HashMap<>()` | The folders this program holds, by their physical path, with the locks it took; kept until it ends, so nothing lets go early. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 77 | `private static volatile Outcome atLaunch` | What the launcher's claim found, for the window to take (SVS1 REV #20); null when no launcher claimed (a bench, a check). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 47 | 127 | **type** `public final class SaveFolderClaim` | The one game that may write a save folder: an operating-system lock on small files in the game's folder, taken by the launcher before anything else opens a file there (CityBuilderSim.main, SVS1 REV #20) and held until... |
| 62 | 8 | **type** `public enum Outcome` | What a claim found. |
| 71 | 1 | **type** `private record Held(FileChannel channel, FileLock lock)` |  |
| 79 | 1 | `private SaveFolderClaim()` |  |
| 85 | 5 | `public static Outcome claimAtLaunch(Path directory)` | The launcher's claim (SVS1 REV #20): CityBuilderSim.main's first act, before the log or anything else opens a file of the folder. |
| 92 | 3 | `public static Outcome atLaunch()` | What the launcher's claim found, or null when this program was not started by the launcher (SVS1 REV #20). |
| 97 | 3 | `static void atLaunchForChecks(Outcome outcome)` | For checks (SVS1 REV round 2 #8): what a window started with no game takes as the launcher's claim; null again after. |
| 105 | 48 | `public static synchronized Outcome claim(Path directory)` | Claims {@code directory} (the game's folder, GameFiles.getDirectory()) for this program, for as long as it runs. |
| 155 | 4 | `static synchronized void releaseForChecks(Path directory)` | For checks: lets go of a folder this program claimed, so a check's scratch folder can be claimed again or deleted. |
| 161 | 7 | `private static void letGo(List<Held> locks)` | Lets go of locks this program took, the last first. |
| 169 | 4 | `private static void closeQuietly(FileChannel channel)` |  |

