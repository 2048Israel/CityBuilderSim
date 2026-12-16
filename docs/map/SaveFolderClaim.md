# SaveFolderClaim.java - 101 lines · 4 methods · 2 constants · model

`ham/citybuildersim/SaveFolderClaim.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The one game that may write a save folder: an operating-system lock on a small file in the game's folder, taken when the
> window starts and held until the program ends, so a second copy of the game started on the same folder says so and opens
> nothing for writing. No JavaFX.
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
> The lock file sits beside saves/, not in it. The operating system lets go of the lock when the process ends, however it
> ends, so a crash leaves nothing to clear and the next start claims the folder again. A folder that cannot be locked at all
> (a filesystem without locks, a folder the game cannot write) is not refused: the game runs as it always has, and its saves
> fail there as they would have, with their own messages.

**Uses:** [SavePaths](SavePaths.md) (2)

**Used by (2):** [SaveSafetyCheck](SaveSafetyCheck.md), [UserInterface](UserInterface.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 40 | `SaveFolderClaim.Outcome.CLAIMED` | This program holds the folder: now, or since an earlier claim. |
| 42 | `SaveFolderClaim.Outcome.IN_USE` | Another program holds it: a copy of the game is already running on this folder. |
| 44 | `SaveFolderClaim.Outcome.UNAVAILABLE` | The folder could not be locked at all; the game runs without the claim (see the class's last paragraph). |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `SaveFolderClaim.LOCK_FILE` | `"in-use.lock"` | The lock's file, in the game's folder beside saves/: empty, and never read. |
| 50 | `SaveFolderClaim.HELD` | `new HashMap<>()` | The folders this program holds, by their physical path; kept until it ends, so nothing lets go of a lock early. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 70 | **type** `public final class SaveFolderClaim` | The one game that may write a save folder: an operating-system lock on a small file in the game's folder, taken when the window starts and held until the program ends, so a second copy of the game started on the same ... |
| 38 | 8 | **type** `public enum Outcome` | What a claim found. |
| 47 | 1 | **type** `private record Held(FileChannel channel, FileLock lock)` |  |
| 52 | 1 | `private SaveFolderClaim()` |  |
| 58 | 30 | `public static synchronized Outcome claim(Path directory)` | Claims {@code directory} (the game's folder, GameFiles.getDirectory()) for this program, for as long as it runs. |
| 90 | 6 | `static synchronized void releaseForChecks(Path directory)` | For checks: lets go of a folder this program claimed, so a check's scratch folder can be claimed again or deleted. |
| 97 | 4 | `private static void closeQuietly(FileChannel channel)` |  |

