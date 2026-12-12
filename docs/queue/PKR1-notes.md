# PKR1: a batch that leaves the simulation alone runs its pick, not the whole suite (notes)

Brief: `docs/queue/PKR1.md` (Jerus, 2026-12-11 22:10, "Yes, send it"; rule 3
dropped on his word 23:31-23:37, relayed by the orchestrator 23:42).

## What was built

- **`tools/pick.sh` says whether a diff touches the simulation**, on a new
  stderr line, `scope`: `simulation - <files>: the whole suite at the gate`
  or `leaves the simulation alone: the pick at the gate` (`(but ALL: why)`
  when the pick is ALL anyway). What touches it is written there once, in the
  block headed "what touches the simulation". Every changed path does, except:
  `ui/` classes LongPlaytest does not read; `tools/` classes and the
  harnesses; the NOSIM classes (`CityBuilderSim`, `Credits`, `GamePrefs`,
  `LaunchNote`, `Feedback`) unless a model class names one in code (comments
  and literals stripped); a `GameVersion` diff of its VERSION line alone;
  resources under `audio/`, `fonts/`, `icons/`; a `pom.xml` diff of rule 5; an
  `AllChecks` diff of rule 4; paths outside `src/` and `pom.xml`, save
  `tools/earth` and `tools/world` (they bake the data the month reads).
- **Rule 4:** an `AllChecks.java` diff that only adds harness names picks the
  added harnesses; any other edit is ALL, as before.
- **Rule 5:** a `pom.xml` diff that only adds `<dependency>` blocks, `<file>`
  lines (the exe's resource list) or comments picks `PackagingCheck`,
  `CreditsCheck` and the harnesses of the classes that import the new
  artifact; any other edit is ALL, as before.
- **`ship.sh`** runs the whole suite only when the scope line says simulation
  or the pick is ALL; otherwise the pick, the maps, Stale and the changed
  scripts' self-tests, at a dry run and at the gate. The record says which ran
  and why: the merge's `Gate:` line (`leaves the simulation alone, its pick: N
  harnesses` or `the whole suite - the simulation: <files>` / `ALL: <why>`),
  and a full gate's `docs/notes/gate.txt` gains `# selection:` with the same.
  The kept-run key (`SELECTION`) is unchanged, so kept runs stay reusable.
- **Self-tests**, a case for every rule: `tools/pick-selftest.sh` (14 new
  cases over a scope fixture), `tools/ship-selftest.sh` (a screen batch's
  gate runs its pick and its `Gate:` line says so; a full gate's `gate.txt`
  says why).
- **`docs/contract.md`** 5.4 (the scope line in the mends mail), 5.5 (a dry
  run checks what the gate will), 6 (the gate's selection, rules 4 and 5, the
  upload line); **`docs/orchestrator.md`**, the gate's step 1 and a step 6
  for the upload line.
- **Rule 3 dropped** (Jerus, 23:31-23:37): `tools/nightly.sh`,
  `tools/nightly-timing.sh` and `tools/nightly-selftest.sh` are main's again,
  byte for byte. In its place, one line in the contract and the orchestrator's
  page: before an upload to Steam or itch, the whole suite has passed on that
  build (`gate.txt`'s first line names the merge that last ran it).
- **The Codex lines** the orchestrator sent at 23:13 (MemWatch SPEC 21: a
  Codex builder's own native subagents, `--for 29`) were written here, then
  reached main first in its records commit ae35d7814; the merge took main's
  wording, so this branch carries none of them.

## Step 0 (mailed to the orchestrator 23:06, before any script changed)

Source: the box's `~/cbs/runs`, 455 gate and dry runs since 11-20, 103 with
NEW (unnamed) reds; the laptop's kept copies add none. Each run's diff
(`main.commit...branch.commit`) classified by the draft rule. 97 runs touched
the simulation; 6 runs (4 batches) left it alone:

| run | batch | NEW red | the draft pick holds it | that day's pick |
|---|---|---|---|---|
| UX2-87ZRO1sN 11-29 | UX2 | UiSteadyCheck | yes (21 picked) | ALL |
| UX2-fjGJH1Zv 11-29 | UX2 | UiSteadyCheck | yes (21) | ALL |
| UX2-Ykco5ox9 11-30 | UX2 | KeptCheck | yes (22) | ALL |
| UXE1-ahHjyAIo 12-04 | UXE1 | MapHooksCheck | yes (12) | ALL |
| KLB1-yRtSLhAk 12-08 | KLB1 | KeptCheck | yes (11) | ALL |
| SND1-O49fdp95 12-12 | SND1 | NewGameCheck | yes (32) | ALL (pom.xml) |

**Answer: 6 of 6 held; no real failure would have been missed; nothing
widened.** Of the 164 merges since 11-20, 34 leave the simulation alone by
path (many of them docs or scripts, picked already). The scratch tables are
in `target/pkr1-step0/` on the laptop (not committed).

**SND1 under the final `tools/pick.sh`** (`907af9689^1..^2`): leaves the
simulation alone, 32 of 321 picked, `NewGameCheck`, `SoundCheck`,
`CreditsCheck` and `PackagingCheck` among them.

## The calls

1. ★ **The month harness is LongPlaytest alone.** "Anything a harness of the
   month reads counts as the simulation": a `ui/` class LongPlaytest reads
   touches it, whatever else reads it. The model never imports `ui/` (only the
   launcher and two harness helpers do), so a `ui/` class moves the month only
   through a harness that drives it, and LongPlaytest is the playtest whose
   movement the brief names. Counting every class the money-audit harnesses
   read instead would have put SND1 under the whole suite, the case the brief
   exists for. A screen harness that reads the class is picked either way.
2. ★ **The pure `*View` models count as the simulation**, as the brief says:
   they live in the flat package, not `ui/`, so the rule needs no list.
3. ★ **NOSIM, five classes by name:** the launcher, `Credits`, `GamePrefs`,
   `LaunchNote`, `Feedback`, the flat-package classes that are not the model.
   One a model class names in code (not in a comment or a string) touches the
   simulation: the guard strips comments and literals with a character
   scanner, as a block comment without leading stars fooled a line filter.
4. ★ **`GameVersion`'s VERSION line alone leaves it alone** (every merge sets
   it); `SAVE_FORMAT` or any other line touches it.
5. ★ **"Resource lines" in rule 5 are `<file>` lines**, the exe's list of
   files beside the jar; a `<resource>` or plugin edit is ALL. A dependency's
   users are the classes whose import holds every part of its artifact id
   (`javafx-media`: `javafx.scene.media`).
6. ★ **Rule 4 is strict:** the old `AllChecks.java` must be the new one with
   some quoted harness names deleted; a name moved between lists or removed is
   ALL.
7. ★ **`tools/earth` and `tools/world` touch the simulation:** they bake
   `earth-2.bin` and `world-1.bin`, which the month reads.
8. ★ **The record:** the merge's `Gate:` line carries the scope and why for
   every gate; a full gate's `gate.txt` adds `# selection:`. A pick gate does
   not write `gate.txt` (only a full gate replaces main's whole-suite record,
   as before), so `gate.txt`'s first line keeps naming the last whole-suite
   merge, which the upload line relies on.

## Checks

- `./batch-check.sh --fast` after merging main at YS1's 0.9.318 (7d7177179): exit 0 (compile OK, maps
  regenerated with no change, Stale 0 firm findings, the tree clean but the notes and ship file).
- `tools/pick-selftest.sh`: 33 of 33. The 14 new cases on main's `pick.sh`: 12 red; the two that expect ALL
  (another pom.xml edit, a moved name) green on both, main's pick being ALL for any edit of either file; the
  moved-name case red on the earlier counting version of rule 4 (it picked NONE).
- `tools/ship-selftest.sh` on the laptop, first run (at 8c8ced9d1): stopped after four reds. Guard GB was the
  fixture's, not the rule's: a git fetch failed while the fixture was built ("origin.git does not appear to
  be a git repository", other sessions' self-tests running beside it), so batch/GB was never pushed and the
  case stopped on "no branch batch/GB". The other three were mine: a full gate's `Gate:` line now starts with
  its scope, as a pick gate's always has, and `${SIM:-...}` printed the simulation's file twice. Mended in
  4b6988a1a: the scope names the files once, and the three red cases assert the whole line.
- The rerun (at 4b6988a1a, before YS1 shipped): those four green, and PKR1's two cases green (a screen batch's
  gate runs its pick and says so; a full gate's `gate.txt` says why); exit 25, each red traced to the laptop. Four
  launcher cases timed out in the gate's fresh clone (its `ship.log` empty: `ship.sh` never began) under the
  laptop's load. The kept-run cases stopped on the cost guard: the stub's 20.00 yardsticks against main's box
  row of 18.75, red on main's own self-test since HL2 and mended by YS1's fixture `cost.tsv`, now merged;
  their abort left the fixture's tree dirty for the cases after. The rest failed on "No space left on device":
  a red run on the laptop keeps its area, and this one reached 17.8 GB and took C: to 0.01 GB free at about
  02:00 (removed; 15 GB free after). Not rerun on the laptop for that reason: the `--branch-gate` dry run
  runs it on the box, in `~/cbs/scratch` since YS1.
- Found in passing, not this batch's: `tools/cost.sh` (YS1) keeps its own list of what a month runs (its
  line 19) to call a cost rise noise. It counts every `ui/` class untouched, where `pick.sh` counts a `ui/`
  class LongPlaytest reads as the simulation; the gate's selection reads `pick.sh` alone.
- `tools/nightly-selftest.sh`: not run; the nightly scripts are main's byte for byte.
- PKR1's own pick (`sh tools/pick.sh origin/main HEAD`): NONE; leaves the simulation alone; review not needed.
  Its gate runs `pick-selftest.sh` and `ship-selftest.sh` beside the maps and Stale.

## Line count (one in, one out)

`git diff --numstat origin/main` over `ship.sh`, `tools/pick.sh`, `tools/pick-selftest.sh`,
`tools/ship-selftest.sh`, `docs/contract.md` and `docs/orchestrator.md`: **+182, -33**. The prose a session
reads, contract and orchestrator, +25, -14; `pick.sh` +96, -9, the code rules 4 and 5, the scope line and its
guards need; `ship.sh` +9, -6; the self-tests +52, -4. Not one in, one out: the nightly's changes left with rule
3, and nothing else in the process is made redundant by this batch. The orchestrator's call.

## The go

The orchestrator, 02:21: SHIP without a stranger's review (it read the scope block as conservative, as "when in
doubt, it does" asks); the +182, -33 accepted, the rule being Jerus's. The `--branch-gate --no-tag` dry run
is the orchestrator's to run on the box after WRS1's gate, then the gate; the branch stays still meanwhile.

## For the manual

Nothing: no player sees a change.
