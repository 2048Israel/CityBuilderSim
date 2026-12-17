<!-- readiness: provisional -->
## changelog
### {next} — SVS1, save safety before the launch — 2026-12-17, ready, see docs/queue/SVS1-notes.md
Only one copy of the game can use the saved cities at a time; a second copy says so and opens nothing for writing.
Every save waits its turn whole: a later save to the same slot no longer replaces an earlier one, its notice or its callback.
Quit and closing the window stay open when the city could not be saved: Cancel, Try again or Quit without saving. A refusal no retry mends (a month that failed) says what is not saved and has no Try again.
Quit, closing the window, New city, Load and keeping the autosave never freeze while a save is written: "Saving <city>..." comes up with Cancel, and Quit without saving for an exit.
A save to a numbered slot that fails while the game is quitting is shown before it closes, and still shown if the quit is cancelled. One whose city was written but not its history says the city was saved without it.
Loading the autosave over a city in play asks first, offering to save that city to an empty slot; a slot filled since is left untouched and nothing is loaded.
The autosave never writes over a different city put in its place by another program or an older version; the autosaves pause with a notice instead.
After a failed autosave the status says so instead of "This city is autosaved."
New city and Load autosave the city in play first, then ask before another city's autosaves replace a city whose only copy is the autosave, offering an empty slot.
A month that fails stops the clock and pauses the autosaves, so it never replaces the last good one.
Checked first on 0.9.345: SAVE1 had already closed a refused load replacing the city in play, a crash between a city and its history, and a retry consuming the backup.

## pending

## queued

## known-reds

## cost
The month runs one null check (a test seam) and a try block more; each autosave reads slot 0's header under its lock, and a save of a slot that has a backup copies its three backup files once more; nothing it computes changes, and the default trace is unchanged (no ensemble). SaveSafetyCheck is new: 154 assertions, 12.2 s on the box after review round 2 (180-192 s on the loaded laptop after round 1). FirstHourCheck's new section 11: 13.2 s on the box, and section 12 one window start more. The restated fixtures: SaveSlotCheck about 13 laptop seconds more, SaveCompatibilityCheck's deferred-map section 30.6 laptop seconds, ReplayCheck 0.3 s. The whole suite on the box: 2439 s wall (LND1-A's gate 2468 s). Nothing was replaced: every other save harness proves SAVE1's machinery this batch builds on. Pick is ALL (Game.java, simulation scope); review covers saves, threading and UserInterface.
