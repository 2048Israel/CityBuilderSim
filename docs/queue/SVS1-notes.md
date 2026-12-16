# SVS1 notes: save safety before the launch

Brief: `docs/queue/SVS1.md` (Jerus, 2026-12-12, desk chat: "And yes move them from parked to list"): DS-SAVE findings 2, 3, 5, 6, 7 and 8, DS-LONG2 #2, and REV-SAVE1-r3's three two-writer findings; and SaveSlotCheck 7d on Windows (the orchestrator, 2026-12-16). Cut from origin/main 44ba2cf90 (SAVE1, 0.9.345) on 2026-12-16, merged with 6457ced93 (0.9.347). Commits: aaf2ef6b7 the model, 5ab8ab3f9 the checks, d64b25835 the window, 45b1eff7d the first box run's mends, then 7d and the records.

## Step 0: what SAVE1 closed (green on main 44ba2cf90)

DS-SAVE finding 4 and DS-LONG2 #1 (a refused load replacing the city in play and its good autosave) are closed by SAVE1. Reproduced on main: a damaged slot's load says "This save file is damaged and could not be read."; the city in play stays at month 6, cash 2620.5427746598007, the same BuildingManager object; after the close slot 0 is month 6 and its history ends at 6. Main's own fixture: SaveCompatibilityCheck, "direct load / menu load rejects unrestorable buildings before changing any active city state" (the managers, history, world and economy objects unchanged).

## The findings on main 44ba2cf90, and what this batch did

| finding | on main | mend |
|---|---|---|
| 2, two copies of the game on one folder | RED: copy B saved month 6; copy A, loaded at month 5, saved twice, both whole; the slot and its backup both ended at 5; B's history survives only as an `.unreadable-history.<hash>.original` | SaveFolderClaim: one game owns the folder (SaveSafetyCheck 2a) |
| REV P1, a same-slot save replaced by path in the writer | RED: X's callback called 0 times, Y's once; the slot holds Y at month 5 | SaveWriter keeps every job, first in first out (2b) |
| REV P2 x2, another window's graphs and the recording's .tmp names | two processes on one folder | closed by the claim: a second process opens nothing for writing |
| 3, a crash or sync publishes a city from two dates | GREEN (SAVE1's staged history): a child JVM ended (exit 7) between the city and its history; on disk city month 8, history month 3; the load gives month 8 with history [6,7,8] and the notice "city and history differ... original is kept"; one month later [7,8,9] | none needed |
| 5, a retried save consumes the last good backup | GREEN (SAVE1's one backup generation): an empty primary is refused ("End of input at line 1 column 1"), no silent fallback to the .bak; the .bak stayed 1,055,539 bytes (month 3) after the failed save and after the next good one (primary month 5, 1,134,495 bytes) | none needed |
| 6, Quit and the close discard the latest play | RED: the writer reported ok=false, the status still said "This city is autosaved.", saveForQuit returned void and the game exited; slot 0 stayed at month 3 while its history reached month 5 | exit saves return their result; a failed one keeps the window and asks; the status says the last autosave failed (6) |
| 7, one global autosave lets another city take both copies | RED: after B's first autosave the .bak held A (month 5); after the second both files were B; A's history survives only as an original (12,195 bytes) | New city and Load ask first when the autosave is a city's only copy, and offer an empty slot (7) |
| 8 and DS-LONG2 #2, a month that throws becomes the autosave | RED: after the throw the close wrote slot 0 as month 4 with history ending at 3, the status still "autosaved" | a month that throws latches the autosaves off, as a broken skip does, with an inbox notice; the clock stops (8, 8b the skip's control) |

The reproduction ran 194 s on the laptop (child JVMs about 16-18 s each). The green-on-main parts (0, 3, 5) are not kept as fixtures: they would only re-prove SAVE1, whose own harnesses own them, at about 70 s of suite.

## What changed

- **SaveFolderClaim** (new): an OS lock on `in-use.lock` in the game's folder, beside `saves/`, taken in the window's start before any Game is made and held until the process ends. A second copy gets IN_USE and shows one small window, "Civic Ledger is already running", with a Close button; no Game is built, so nothing of it can write. A folder that cannot be locked at all runs as before (UNAVAILABLE, printed).
- **SaveWriter**: `waiting` is a queue, not a map by path: every job is written whole, in order, each told once. Coalescing is gone, recordings included. Seam `lastWaitingFor(Path)` replaces three reflective reads of the old map (HistoryInstallFailure, SaveCompatibilityCheck).
- **Game**: `ourMonth` catches a throw, latches `ranThrough` off and posts the "autosave-paused" notice (`monthBroke`), then rethrows so harnesses still see it. `saveForQuit`, `saveForClose` and the new `saveBeforeAnotherCity` return their `GameFiles.Result`; `exitAllowed(result)` is the exit's test; `toggleQuit(Runnable beforeExit)` exits only when it landed (the input log closes just before). `autosaveStatus` says "The last autosave could not be written. Quit tries it again first, and asks you if it fails." after a failed autosave. `keepAutosaveIn(slot, header)` copies the autosave's city into a numbered slot (the city in play when it is that city at that month, else a cold load of slot 0). Test seam `failNextMonthForTest`.
- **GameFiles / SaveHeader**: `autosaveOnlyCopy()` (slot 0's header when no numbered slot holds the same city at that month or later), `firstEmptySlot()`; SaveHeader reads `cityId` and `sameCityAs` (the identity, else name, seed and founding cash, all present).
- **The window** (UserInterface): the claim at start; the clock catches a broken month, logs it, stops and says "The simulation failed in this month. Autosaves are off until this city is loaded again; the details are in the log."; Quit and the window's close that could not save show "The city could not be saved." with Cancel / Try again / Quit without saving; New city, the tutorial's founding and Load (any slot but the autosave) save the city first and, when the autosave is then a city's only copy, ask "Keep <city>?" with "Save it to Slot N" / "Replace it" / "Cancel" (all ten full: the text says so and Save it is not offered).

## Calls taken

- ★ The lock file sits beside `saves/`, not in it: a cloud-sync client syncing the saves folder never carries it, and the OS drops the lock however the process ends, so a crash leaves nothing to clear. A folder that cannot be locked is not refused (a player on an odd filesystem keeps the game).
- ★ The writer queues every job, first in first out, with no coalescing at all, recordings included: replacing by path was REV P1's loss, and keeping one job per path still loses a callback. A burst of saves now writes each one (SaveSlotCheck's queued Save As: three writes where it used to be one).
- ★ An exit that could not save stays open and returns its result; Quit without saving is the player's word, never the game's.
- ★ Finding 7 is mended by asking before another city takes the window, not by moving files inside slot 0: SAVE1's per-slot generations, tickets and backups stay as they are. Recommendation: keep it; a per-city autosave would be a format change.
- ★ A newer-format autosave is not offered for keeping: SAVE1's conversion originals already preserve it before an overwrite.
- ★ No fsync before the swap: no fixture can cause a power cut, SAVE1's staged history closes the crash case (finding 3 green), and the cost would land on every write.
- ★ Finding 5's "Restore the previous save" button is not built: SAVE1 already keeps the backup through a failed save and the next good one; restoring through SavedBackups' journals would put that backup at risk.
- ★ The month's latch rethrows; only the window's clock catches it and pauses. The default trace is unchanged (the seam is null in play): no ensemble.
- ★ FirstHourCheck's `toFounding` presses New city after founding a city, so it now meets "Keep <city>?"; restated, not hidden: it asserts the card's three buttons and answers Replace it, as a player letting a tutorial city go would.

## Slices

1. The reproduction on main (step 0 and every finding's figures above).
2. The model mends and SaveSafetyCheck; it found the two reflective casts of `SaveWriter.waiting` (now `lastWaitingFor`) and that a held-open file does not refuse a swap on Linux (section 6 now holds the slot's JVM write mutex, both platforms).
3. The window: cut off by a network error after the four wirings; I finished it: the ONE COPY banner said finding 1 (it is 2), and the close marked the exit saved even when refused, so a cancelled close followed by another exit would not have saved: now marked only when the save landed. FirstHourCheck's `toFounding` restated (above).

## Checks

- **Final, on the box, after merging origin/main 6457ced93 (0.9.347):** SaveSafetyCheck, SaveSlotCheck, ReplayCheck, SaveCompatibilityCheck, SaveFileCheck, ReloadCheck, MoneyReformCheck and FirstHourCheck all green (back in 291 s); compile, maps, Stale 0 firm (265 soft, as main).
- **The first box run (d64b25835) found three of this batch's own reds**, all mended. SaveCompatibilityCheck's R19 boundary (SAVE1's OptionalReadGuard) flagged `SaveWriter.lastWaitingFor` resolving its path, a raw read: it now takes `saveFile`'s physical path as given. SAVE1's held-writer fixture asserted coalescing ("held writer coalesces newer A in front of the already captured Save As B"): restated, a second writer replaces B's source slot while B waits in the held one, the order SAVE1's files saw (newer A, then B), and B still writes its captured map, stamp and history. FirstHourCheck's new card check could not see the card (the bench read only the page): FirstHourBench's `cardHas` / `pressOnCard` read the card over the window; the four reds after it were the unanswered card's (Enter landed on "Save it to Slot 1"). Both green on the rerun (laptop, the box had SIGN1's dry run).
- **Stale's one firm finding** was mine: `saveForExit`'s javadoc stranded above the new methods; moved back.
- SaveSlotCheck: one timing assertion SOFT on the first box run, not counted.
- **SaveSlotCheck 7d on Windows (the orchestrator's addition, found by GLB1-A):** red on main 6457ced93 on the laptop ("a write over a file let go at its refused try 2 lands", "...having been refused exactly that many times first", "...after waiting for it" FAIL, then NoSuchFileException on `slot-04-history.json.bak` ending the harness): since SAVE1, `checkReplacement` refuses the fixture's plain-text "old" before the first try. Restated: each generation is a small JSON object; green on the laptop on 70a23fadb plus the restatement (every 7d assertion OK). The box skips 7d.
- **Past 7d, on Windows only:** SaveSlotCheck's `targetResolutionFailures` (SAVE1's native-alias fixture) throws in `ReplayCheck.hashes` walking the alias it left dangling (NoSuchFileException on `slot-10.json`), before any save call of the section; main never reaches it on Windows (7d ends the harness first), the box is green on it. Not this batch's (the brief keeps junction fixtures out); told to the orchestrator.

## Cost

SaveSafetyCheck is new: 48 assertions, 4.2 s by its own clock on the box (2a 0.1, 2b 0.0, 6 2.5, 7 1.3, 8 and 8b 0.3), 53.5 s on the loaded laptop; the reproduction's green parts were kept out of it (about 70 laptop seconds more). Nothing else replaced: every other save harness proves SAVE1's machinery, which this batch builds on. The month runs one null check and a try block more; no simulation changes.

## Left for Jerus

Nothing to decide. The wording of the three cards is in "What changed".

## For the manual

- Only one copy of Civic Ledger can use your saved cities at a time; a second copy says so and closes.
- If Quit or closing the window cannot save the city (a full disk, a locked folder), the game stays open and asks: Cancel, Try again, or Quit without saving.
- Starting a new city or loading another one first autosaves the city you are playing. If the autosave is then the only copy of a city, the game asks whether to save it to an empty slot before the next city's autosaves replace it.
- If the simulation fails in a month, the clock stops and autosaves pause until the city is loaded again, so a broken month never replaces your last good autosave.
