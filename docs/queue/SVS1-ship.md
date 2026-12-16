<!-- readiness: provisional -->
## changelog
### {next} — SVS1, save safety before the launch — 2026-12-16, ready, see docs/queue/SVS1-notes.md
Only one copy of the game can use the saved cities at a time; a second copy says so and opens nothing for writing.
Every save waits its turn whole: a later save to the same slot no longer replaces an earlier one, its notice or its callback.
Quit and closing the window stay open when the city could not be saved: Cancel, Try again or Quit without saving.
After a failed autosave the status says so instead of "This city is autosaved."
New city and Load autosave the city in play first, then ask before another city's autosaves replace a city whose only copy is the autosave, offering an empty slot.
A month that fails stops the clock and pauses the autosaves, so it never replaces the last good one.
Checked first on 0.9.345: SAVE1 had already closed a refused load replacing the city in play, a crash between a city and its history, and a retry consuming the backup.

## pending

## queued

## known-reds

## cost
The month runs one null check (a test seam) and a try block more; nothing it computes changes, and the default trace is unchanged (no ensemble). SaveSafetyCheck is new: 48 assertions, 4.2 s by its own clock on the box (2a 0.1, 2b 0.0, 6 2.5, 7 1.3, 8 0.3; 53.5 s on the loaded laptop). Nothing was replaced: every other save harness proves SAVE1's machinery this batch builds on; the reproduction's green parts (step 0, findings 3 and 5) were kept out of it, about 70 laptop seconds. The restated fixtures (SaveSlotCheck's queued Save As, ReplayCheck's queued recording, SaveCompatibilityCheck's held writer, FirstHourCheck's New city card) add one write or one press each. Pick is ALL (Game.java, simulation scope); review covers saves, threading and UserInterface.
