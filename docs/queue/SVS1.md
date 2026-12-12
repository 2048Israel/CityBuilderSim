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
