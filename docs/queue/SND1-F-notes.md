# SND1-F - NewGameCheck names ui/Sound's window-kept fields: notes

Brief: the orchestrator's mail of 2026-12-11 22:24, after SND1 shipped as
0.9.317 on its kept run with NewGameCheck's 3 red lines passed on Jerus's
word (desk chat 22:10: "this once just ship snd1 it already passed its own
no?"). Builder: Claude (Opus), SND1's session.

## What changed

- **`NewGameCheck.WINDOWS`** names `ui/Sound`'s five window-kept fields:
  `Sound.effectGain`, `Sound.musicGain`, `Sound.musicStarted`,
  `Sound.musicGone` and `Sound.lastSaid`. They belong to the window, not
  the city: the volumes are the game's (GamePrefs, Settings), the music
  plays on from city to city, and a line said once is not said again. A
  city's month news (its heard month, the reds seen, the milestone) is put
  back by `Sound.forget()`, which `anotherCity()` calls. The three lines
  were brought across from SND1's 23ef65aad (local tag `snd1-fix`) by
  cherry-pick, the source alone; the maps were regenerated.
- **`docs/notes/gate.txt` is unchanged.** Its three `NewGameCheck | ...`
  lines, and the three `# suite red passed on Jerus's word ...` comments
  above them (lines 7-12 on main 907af9689), stay for now.
  - The first push removed them. Its gate stopped at once on ship.sh:177:
    "batch/SND1-F changes docs/notes/gate.txt: only ship.sh writes the
    gate's record".
  - Only a full gate rewrites gate.txt (ship.sh step 10). The lines leave
    at the next one, FRZ1's, when NewGameCheck reads green.
  - The file is back exactly as on origin/main.

No class of the game changes, so the batch is untagged.

## Checks

- `./batch-check.sh --here NewGameCheck`: OK, section 19 included
  (laptop). The same three lines were green on SND1's tree at 23ef65aad.
- `./batch-check.sh --fast`: green. Compile OK, the maps regenerated,
  Stale 0 firm.
- The maps: only the four whose content moved are committed
  (`NewGameCheck.md`, `README.md`, `dials.md`, `harnesses.md`). The other
  833 generated files differed only in their date stamp. Main's were made
  on the box, stamped 2026-12-12 in UTC; the laptop stamps 2026-12-11. So
  they were left as main has them.
- No dry run: the diff is a `*Check` and records, so the gate runs the
  pick.

## For the manual

Nothing.
