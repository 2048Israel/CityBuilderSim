# SVS1: save safety before the launch

Jerus, 2026-12-12 18:2x, desk chat, asked "Do you want the save fixes and the bank fixes added before launch? The list is closed, so I need your yes.": "And yes move them from parked to list". Neither was a parked row: both come from the desk studies of 2026-12-12.
This one is DS-SAVE (gpt-6.2-astra, on 0.9.321 and on SAVE1 at e7b573a7e):
the report is `C:/Users/Jerus/cbs/studies/2026-12-12/DS-SAVE.md`, its probes in
`.claude/worktrees/desk-studies/.studies/DS-SAVE/`. Read the report and its
probes first; the findings below are its numbers.

## What

Each is in 0.9.321 already, not SAVE1's, and each is a way a player loses a
city or its backup:

- Finding 2: two writers on one slot can destroy both the live city and its
  backup.
- Finding 3: a crash or a sync can publish a city from two dates.
- Finding 5: retrying an unsuccessful save can consume the last good backup.
- Finding 6: quit and window close can silently discard the latest play.
- Finding 7: one global autosave lets another city or game version take both
  copies.
- Finding 8: a partly completed ordinary month can become the next autosave;
  DS-LONG2 #2 (`C:/Users/Jerus/cbs/studies/2026-12-12/DS-LONG2.md`) found the same on
  its own: a month that throws overwrites the return point.

Check first that SAVE1, which validates the whole restore before the active
city changes, closed DS-SAVE finding 4 and DS-LONG2 #1 (a refused load can
replace the city in play and its good autosave). If it did not, they are this
batch's too.

For each: a fixture that causes it, red on main, then the mend where it
starts, green. Not this batch's: DS-SAVE findings 1, 10 and 11 (SAVE1's), 9
and 12 to 14.

## Order

Right after SAVE1, on the same files (GameFiles, Game's save and load path,
SaveHeader): it starts once SAVE1 has shipped, cut from that main. A save
batch: the whole suite, SaveFileCheck, SaveCompatibilityCheck and ReloadCheck by
name, and a stranger's review on saves. The old-saves rule holds
(`docs/contract.md`): from the launch build a save never breaks. No ensemble
unless the month's own path changes (finding 8's mend may touch the month's
end: if the default trace moves, the 80).

## From SAVE1's review (REV-SAVE1-r3, delta 16, 2026-12-14)

Three findings on two games or two processes writing one save folder, ruled
SVS1's ("two writers on one slot") unless SAVE1's notes say its own change made
one worse than main. Line numbers are SAVE1's 61fd707d2; re-find them after it
ships.

- (P1) With the shared writer busy, two games ask for a manual Save to the same
  slot: B replaces A by path before either session or slot lock runs; A loses
  its save, its completion callback and its counter decrement. The same
  collision can silently discard another game's queued Quit (SaveWriter, the
  writer's per-path replacement; Game's save request).
- (P2) Window B loads numbered A19 while A's autosave is at 22 with backup 21:
  B offers 21 as a future graph, and A's next same-branch autosave rotates 21
  away without an original, breaking B's selection (SavedHistory's offers,
  GameFiles' rotation).
- (P2) Separate processes share the recording's .tmp names and rewind
  deletions with only a JVM mutex: two instances continuing one recording can
  truncate, delete or publish each other's checkpoint (GameFiles, Recording).

The class, one way to close all three: one game owns a save folder at a time
(an OS lock taken at start, held to exit); a second instance says so plainly
and opens nothing for writing. Inside one JVM, writes to one slot queue whole,
callbacks kept, never replaced by path.
