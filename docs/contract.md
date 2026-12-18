# The contract: how a batch is built, checked and shipped

Every builder reads this page whole, Claude or Codex, headless or in an app,
and so do the orchestrator and a reviewer. It holds Jerus's standing rules and
the process; `CLAUDE.md` is the map and the tools. A `slice` subagent reads
only its brief and `.claude/agents/slice.md`. Each rule keeps a one-line WHY
naming its incident; the long stories are `docs/notes/batch-history.md`.
WHY (WC1, 2026-11-18): the rules sat in five files and thirty memory notes, and
Codex could read none of the notes. His decisions behind it: `docs/queue/WC1.md`.

## 1. The standing rules

Jerus's; they do not move. A comment that starts `Jerus:` is his brief in his
own words, and it is the requirement.

- **Save slots 1-9 are his cities. Never write them.** Slot 10 is the
  assistant's playtest slot. The screen-check session alone may also write
  slots 7-9, even over a city of his (2026-10-23: "it can do whatever it wants
  with slots 7-9"); slots 1-6 nobody writes. A harness city uses
  `GameFiles.scratch(label)` or a folder from `TempDirs.create(prefix)`, never
  `new Game()` (the real save folder) and never `Files.createTempDirectory`
  (TD1: nothing deleted its folders; 37 GB by 2026-10-21).
- **Ship fixes without asking** ("yes, always"), through GitHub, the one source
  of truth (`2048Israel/CityBuilderSim`): a batch is built in a worktree on a
  branch of its own; the orchestrator alone merges it into `main`, tags it and
  pushes; the PC pulls `main` every ten minutes. Nothing is written to the PC
  by hand. Ask as many questions as you like; do not wait on answers to ship
  what is already decided.
- **Each batch is told once** (2026-10-12): one changelog paragraph per
  version, at most 12 lines; the todo only what is still open; a write-up to
  the project as `claude/<title>.md`, in prose (what was found, what was
  decided), only for a batch that changes how the game plays or leaves calls
  for Jerus. The README's counts are not the record; the changelog is.
- **A batch Jerus decides is queued the same turn** (2026-10-11), by whoever
  takes his decision down; one only in a note, a todo line or a chat is not
  queued. Nothing else is queued (the rule below). A shipped batch's row is
  deleted in its merge; only Jerus's review moves a row out of Pending, save
  one the orchestrator settles (section 6). A batch's name is never reused
  (childcare is CC1, because C1 became the build card's).
- **No batch adds rows** (2026-12-11, Jerus: "if i were to let claude run for
  2 years, in 2 years the queue would be 500, with more and more endless work
  heading no where"; "Yes, cut it"). What a batch, a review, a nightly or a
  check finds is mended in that batch if a player would notice it, otherwise
  dropped: no row, no Pending, no note that asks for one. A ship file's
  `## queued` and `## pending` stay empty. A row comes in two ways alone:
  Jerus asks, or a player, he included, hits it. Until the late-January 2027
  launch `QUEUE.md` holds 12 rows; a new row takes a place among them, and if
  none is free he is asked which leaves. The rest is parked,
  `docs/queue/parked-2026-12-11.md`; its head says how a row comes out.
- **The suite has a budget** (2026-12-11, Jerus: "the game just getting slower
  and the suite exploding in size"): 60 summed minutes on the box for every
  harness together, `docs/notes/cost.tsv`'s `summed_s` at 3,600 (9,239 that
  day; SCT1 brings it there). A new harness or a longer fixture replaces at
  least its own seconds; the builder says in the ship file what it replaced,
  and no batch is sent back for it (Jerus, 23:31, on hard limits at the gate:
  "that would cause build times to go through the roof"). No harness moves to
  the nightly to meet it (23:37: "basically, every night red always").
- **One in, one out** (2026-10-27: "the beaurcracy has grown way too much"; the
  rules a session read went from 309 to 724 lines in four days): a batch that
  changes the process (the scripts, the checks' machinery, the rules a session
  reads) removes about as many lines as it adds, and its notes give the count,
  `git diff --numstat origin/main` over those files, its notes and ship file
  left out. A rule it adds keeps a one-line WHY naming its incident.
- **A slower game is not allowed** (2026-12-09): cost may grow with content,
  never faster. Every full gate records (`tools/cost.sh`, `docs/notes/cost.tsv`)
  the month's cost in yardsticks (LongPlaytest's months 2000-2400) and the
  suite's seconds a harness, the orchestrator's weekly trend; a gate without
  them does not publish. A month over main's on the same machine, main's
  matched to the run's load by the yardstick's ms, by more than 5% stops the
  gate unless the ship file's `## cost` measures it new simulation in
  proportion (`rise: N yardsticks`, `content: N yardsticks`, and how) or the
  batch's diff holds nothing a month runs (`model: untouched` may say so; the
  diff proves it). WHY (SSP1): the month grew fourfold with a city's age;
  (SCT1-C) the box's load alone stopped CAP1.
- **A harness is the finding** (`README.md`, *The checks*): a fixture must
  cause the condition; assert against the model's own constants; count how
  often a mechanic fires in a real run; never move a harness's premise to let a
  change through.
- **`Sectors.KEYS` order is load-bearing** (equity index, household share
  arrays, audit pools): a new sector goes at the end. The same for
  `BuildingType` and for ids in `buildings.json`, which saves are keyed by:
  take the next id, never renumber.
- **A flow cannot be reconstructed from the state a month ended in.** If a
  screen or a check needs it next month, save it (`DataSave`, `HistorySave`,
  the load path; `ReadPathCheck` and `SaveFileCheck` catch a field in one and
  not the other).
- **The month is a sequence, not a set.** `Game.nextMonth()` and
  `SimulationEngine.simulateMonth()` hold it; `docs/month-order.md` lists it.
  A line that lands in one phase and not the other is the classic bug here.
- **From the late-January 2027 launch build, saves carry forward** (SAVE1,
  Jerus, 2026-12-11: "at luanch saves must no longer break"). Until then a
  change that would read a save wrongly bumps `SAVE_FORMAT` and raises
  `GameVersion.OLDEST_LOADABLE_FORMAT` with it. At launch pin
  `GameVersion.LAUNCH_SAVE_FORMAT` to the last distributed free demo's recorded
  format (`docs/steam/distributed-demo.md`); that floor never rises. Every later public format, including
  opt-in beta formats, ships its tested n-to-n+1 converter with the bump.
  Conversion runs oldest first, logs the steps, and keeps the original save,
  history and map before any overwrite. Each default release keeps native
  young and grown fixtures for its format; the compatibility check loads old
  formats and continues the newest cities. Never replace historical fixtures.
- **Plain words** (2026-12-14, Jerus: "isnt clear professional terminology
  with a super tiny amount of personality rather than metaphors everywhere?
  ... and not just the tutorial, like the text everywhere"; why: "its like
  calling corporate bonds "promises of merchants" and interest rates "the
  price of tomorrow" normal people are confused, and people who really know
  are even more confused"). Every word a player reads uses the standard term
  an economist or a city planner would use (treasury, revenue, credit rating,
  minimum wage, utilities), never a metaphor in a label, an instruction or an
  explanation. One thing has one name everywhere: the name on the screen it
  points at. Write whole sentences, or a label and a figure. A screen or card
  has at most one light line of personality, never in a label, a figure or an
  instruction ("Your town is waiting, Mayor." is the size). A word change
  never moves or drops a figure, a warning or a cost. The test: if a player
  who knows the subject has to wonder whether a word means the thing they
  know, it is the wrong word. Plain terms also translate (Spanish comes first
  after the launch).
- **Few words** (2026-12-17, Jerus, on GLB1-B's founding pictures: "Remember
  super few text, like small text below buttons is basically banned"; why:
  "Cause like be honest, games dont have that"). A button, card, toggle or
  slider has its label and its figure, and nothing in small type under it. An
  explanation goes in an (i) tooltip or nowhere. Warnings and figures stay. A
  batch that builds or changes a screen follows it there; the other screens
  are WRD1's (`docs/queue/WRD1.md`), not swept by other batches.
- **Every `println` is the log.** There is no separate logging call.
- **Line endings: the repository stores LF** (`.gitattributes`), the `.bat`
  files CRLF. Never convert a file wholesale; `git ls-files --eol` shows no
  `w/crlf` but the `.bat` files.

## 2. Who does what

- **Builders** (Jerus, 2026-11-11: "Yes, that split"). Codex builds whole
  batches, in its app or headless, not slices under a Claude session; Claude
  builds the batches he gives it, reviews, and takes the decisions with him.
  Claude builds on Opus (2026-09-21: the implementer and the docs pass run on
  Opus, whatever the job's size), or on Sonnet as the whole session for a
  small fix batch (no money, saves or threading, a few hundred lines; BP1).
  DeepSeek is never suggested, nor a key asked for, unless he raises the
  budget (2026-10-20: "for a long while there will be no deepseek so its
  sonnet").
- **Effort xhigh or max** for every session, agent, slice, reviewer and
  workflow agent (2026-10-24: "anything on high effort or lower is banned").
  A session cannot raise its own; one started lower is replaced by a fresh one.
- **Sessions** are started and stopped by MemWatch's launcher, headless
  (`claude -p`, `codex exec`): "sessions decide, MemWatch dispatches". How
  many run at once is his setting. Mail is `cbs-bus`
  (`C:\Users\Jerus\Tools\MemWatch\cbs-bus.exe`: `send`, `inbox`, `read`,
  `done`); a session's bus name is in `CBS_ME`.
- **The orchestrator** queues, starts builders, answers what it safely can,
  orders the reviews and the dry runs, and gates (`docs/orchestrator.md`).
- **Other assistants** work on `chatgpt/<topic>` (the ChatGPT connector, which
  runs nothing: `openai-dontread.md`) or `gemini/<topic>` (`gemini-notes.md`),
  never `main`; the `assistant-review` agent reviews such a branch and the
  orchestrator ships it `--no-tag`. What they report as run is checked, not
  taken.
- **The gate box** (GB1, 2026-11-20): `tools/gate.sh` runs on `gatebox`
  (`~/.cbs-gate-box`), started headless as before; when no box answers it
  mails `jerus` and runs here ("notify me then run on laptop"). Its runs are in
  `~/cbs/runs` there, copied home at the end; `--reuse` and a ship file's
  gate-run name the box's run, as `gate: run` prints it. `tools/nightly.sh` too
  runs there, its verdict copied home (GB2), and builders' checks while it is
  free (GB7, section 4). What the box is and what it measured: `docs/gatebox.md`.
- **Still his to decide** (`docs/queue/WC1.md`), unanswered: what the
  orchestrator becomes once MemWatch dispatches; who keeps the gate day to day;
  which of the standing rules stay as they are (he said in the MemWatch session
  that save slots 1-9 "are NOT important"; the rule stands until he drops it).

## 3. Starting a batch

- **The branch.** `git fetch origin`, then `sh tools/batch-id.sh ID` (GG1, PD1:
  a reused merged branch was pushed again), then a worktree on `batch/ID` cut
  from `origin/main` (`.claude/worktrees/cl-ID` for Claude, `codex-ID` for
  Codex). A chain's next batch is cut from main once its predecessor is on main,
  never from its tip (2026-11-11: "After it ships (Recommended)").
- **The brief** names the source files it expects to change and says whether
  it moves the playtest; the prompt names the batches in flight, to keep off.
- **Where it is** goes to MemWatch by `sh tools/bus.sh` (BW1: MemWatch guessed
  it from logs): `state ID building builder=claude|codex model=M session=$CBS_ME
  branch=batch/ID` once cut; `blocked` or `held` with `--note WHY`; ready, 5.6.
- **Which batches run together** (2026-11-11: "by files only, but like in a
  smart way"). Whoever starts a batch lays its files beside those each batch in
  flight has changed (`git diff --name-only origin/main...origin/batch/<id>`)
  and holds it when a file in common is one where the two would get in each
  other's way: the month's flow (`Game`, `EconomyManager`, `Sector`,
  `MoneyAudit`), a harness or fixture builder both change, one screen's class.
  A list every batch appends to (`AllChecks.HARNESSES`, `docs/studies/README.md`)
  holds nothing, nor a large file two batches touch in sections that do not
  meet. Two that both move the playtest may run together on files of their
  own; the second to ship redoes its ensemble on the new main.
- **Held:** HL1, PW1 and LM1-D, with the leftover `batch/LM1`, stay on their
  branches, ungated, until he says ("Leave them for now").
- **Pending rows** that name the batch ("For ID") are settled in its notes.
- **A worktree has no `data/`**, so every JVM there names main's files, written
  `C:/...` (LF1: 25 false NEW reds unnamed; WN4c: 42 with `/c/...`):
  `JDK_JAVA_OPTIONS="-Dcbs.earth=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/earth-2.bin -Dcbs.world=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/world-1.bin"`.
  The Earth is `earth-2.bin` since 0.8.41 (ET1: a gate named earth-1.bin).

## 4. Building

- **Every line read is paid for again on each later call** (2026-10-13). The
  map first (`docs/map/README.md`, the touched files' pages), `Where Name
  -print` for one method; never open `Game.java` or a large screen whole; grep
  `docs/harnesses.md` and `docs/dials.md`, never read them; long output to a
  file under `target/`, then grep it; independent reads in one step; reports
  in 15 lines.
- **Order:** the model, the save, then the screen; a harness proves a mechanic
  before the screen is looked at. An eye check is not pending work: the notes
  say what to look at, and no eye-check row goes in Pending (2026-11-04: "its
  not really pending").
- **Data the game ships** comes from sources that allow commercial use, each
  licence named beside its source (2026-10-31: the game is sold).
- **Slices, a Claude builder's.** Coding a brief can pin down goes to an Agent
  of type `slice` (Sonnet at xhigh, six tools, no `CLAUDE.md`), never the
  default agent (CX1: it began at 62k tokens, 65% of them tool definitions).
  The brief carries each file, each method with its `Where X -print`, the
  harness and any rule beyond the agent's own; about 80 steps, and the rest to
  a fresh slice, not a resume (CX1: steps past 100 held 44% of re-sent
  tokens). The builder keeps what waits on Jerus or decides what the spec
  leaves open, where a line goes in the month, a `SAVE_FORMAT` bump, the
  records, the review, the checks and the commit. It reviews the diff as a
  stranger's without re-reading what the slice read (BP1), the model slices
  most carefully (FR1-FX4: map, drawing and harness slices were nearly always
  right, model slices needed real fixes), for: fixtures from the model's
  constants, a threshold caused from both sides; a premise moved to get green;
  the model's formula copied instead of called; a default or tie biased by
  loop order; a file the brief did not name. If a slice's Edit refuses the
  worktree, brief it to `EnterWorktree` that path (KP7). DeepSeek, when he has
  the budget, takes the same brief through `docs/deepseek.md`.
- **Delegate to keep the context clean, not only when it would not fit**
  (Jerus, 2026-11-23: "sometimes its not about if it fits in the context, its
  if it pollutes the context"). WHY: FC2 traced every red itself, about 3,400
  calls in one context over 27 hours, near 266k tokens in 8 of its 11 turns and
  compacted 14 times, every later call re-sending the traces. Tracing a red
  check, reading a log or a dry run's output, comparing with main and
  diagnosing a mechanism each go to a helper that reports in 15 lines: a
  foreground subagent (`slice` or `Explore`, one at a time, below), or a
  sub-session through MemWatch, `cbs-bus start <ID>-<what> --as <ID> --cwd
  <its own worktree> --file <brief>`, started by the batch and reporting to it
  by bus (DX-RES3 for RES3, 2026-11-23). A Codex builder uses its own native
  subagents, and a separate session only for work with its own branch
  (MemWatch SPEC 21, Jerus 2026-12-11). A Gemini (Neon) builder gets the
  same brief as Codex and Opus and delegates the same way through agy's native
  subagents (`invoke_subagent`, one at a time, in the foreground, a 15-line
  report). What must survive goes in its notes file when it is decided
  (Jerus, 2026-12-18, desk chat: "yes, same brief as codex and opus just
  gemini style"). WHY: LND1-B ran one subagent in the whole batch, with about
  500 reads, 330 commands and 150 edits in its own context. agy compacted only
  near 510k tokens, so every step carried 200k to 510k, about 212 million
  cached tokens over 1,050 calls. It matched Opus's quality but took most of
  the Pro week and 25 hours.
  Before starting one, read MemWatch's committed %; nesting stops three
  levels below a session. The builder keeps the decisions, the diff review,
  the records and the commit, and reads the helper's report, not what the
  helper read.
- **Headless, a builder runs its subagents in the foreground** (`Agent
  run_in_background: false`) and never ends its turn while a subagent or a job
  it started runs: the process exits at the turn's end and kills them (SQ1,
  CU2, 2026-11-16). One Sonnet subagent per session at a time (2026-10-21: the
  commit charge reached 43 of 54 GB and a suite died with CreateProcess error
  1450).
- **Checks while building:** `./batch-check.sh --fast`, and the harnesses you
  name (`./batch-check.sh Name ...`, long ones too) or `--pick`: on the gate box
  while it is free (GB7), else here, one harness at a time under 85% committed
  and none beside a gate or dry run (FB8's timed out under builders' long runs,
  2026-11-17); with `--here`, keep that yourself. `AllChecks -f` gives a red
  harness's assertions, never a full rerun to find one, nor a baseline suite of
  main, whose last gate gives its reds (BP1). Builders' runs time soft; speed is
  judged nightly on main (`tools/nightly.sh`; 2026-11-11: "Judge it nightly").
  To look at the gate box: `bash tools/check-box.sh --status` (what runs there,
  since when, what is reserved; opens nothing). `gate.sh` and `gate-box.sh` take a
  batch's id first and refuse any other word (GB8: `--help` and `status` each opened
  a run there, 2026-11-30).
- **The ensemble** (`tools/ensemble/ensemble.sh <label>`) runs once on the
  final model only when the default trace moves beyond runtime, against the
  newest `docs/ensemble/` baseline, never a rerun of main; its `baseline.md`,
  naming its data files (EN2), is committed as `docs/ensemble/<id>.md` before
  any dry run. Only M1 (the money audit) and F1 (findings) stop a ship; the
  other scores go in the notes beside the baseline (EI1, HW1's T2 stop). An
  unchanged trace is said in the notes. A lag in the people against the
  baseline is judged by `tools/ensemble/README.md`, "Reading a lag", before
  any mechanism is hunted. It runs on the gate box first
  (Jerus, 2026-11-20, "Gatebox first": gates and the nightly always come
  first on the box, and an ensemble never holds a ship up for long; it goes
  to the box unless two or more heavy jobs, gate, nightly or ensemble, are
  already running or waiting there; otherwise, and whenever the box is down,
  it runs on the laptop). The box plays the branch's pushed commit, so commit
  and push first; the runs come home to `target/ensemble/<label>/` and are
  scored here, and a run sent to the laptop says why (GB3,
  `tools/ensemble/README.md`).
- **Records are the publisher's:** a branch never edits `GameVersion`'s
  `VERSION`, `QUEUE.md`, `docs/notes/changelog.md` or `docs/notes/gate.txt`
  (BP1: concurrent builders wrote the same records and version; `ship.sh`
  stops such a branch); they go in its ship file. A builder never pushes
  `main` (a side session that must asks the orchestrator first and pushes on
  its "clear": 2026-10-27, a push during a ship cost a rerun), never runs
  `./ship.sh` for real, and ends only process trees it started, by their ids.
  The project's `claude/todo.md` stays under 100 KB, archived to
  `docs/notes/todo-archive.md` when it passes (2026-10-12, the project's
  `git-workflow.md`, "Keeping usage down": it had reached 735 KB).

## 5. Ready

1. **The notes**, `docs/queue/ID-notes.md`: what was found, what changed and
   why, the checks run and their results, the calls taken with their
   recommendations, what is left for Jerus; a process batch's line count; a
   batch with slices, what the review changed in each.
2. **The ship file**, `docs/queue/ID-ship.md`, the publication records apart
   from the notes, written UTF-8 through Git Bash:

       <!-- readiness: provisional -->
       ## changelog
       ### {next} — ID, title — date, ready, see docs/queue/ID-notes.md
       <one paragraph, at most 12 lines including its heading>
       ## pending
       | ID-X | what remains ({next}) | why | link |
       ## queued
       | <new id: tools/batch-id.sh> | what was decided | brief |
       ## known-reds
       <Harness> | <part of the red line> | <queued fix id> | <date> | <cause>

   Only the changelog is required; a section holds rows, never a header row;
   a known-reds row is one red. An untagged batch's heading has no `{next}`
   (`### ID — title — date, ready, see docs/queue/ID-notes.md`); every heading
   needs its two em-dash separators (GG1: lost bytes reached the record).
   Only the record files and ensemble names take `{next}` (GG1: labels shipped
   with it unfilled). A queued row's first cell is the new batch's own id,
   never the word NEW; until the launch a ship file queues none (section 1:
   no batch adds rows).
   `sh tools/known-reds.sh ID docs/queue/ID-ship.md` checks the rows.
3. **A red caused outside the batch** (main's latent fault, a known class)
   passes by name: a `## known-reds` row naming its queued fix (in `## queued`
   or already on the queue) and its cause, traced in the notes (2026-11-04:
   "if checks were not caused by its own code, then it should always pass").
   Never `--red-ok`, unless Jerus himself says so for that red (BA1: "Ship it,
   pass both"): his words and `--red-line` the lines they pass, recorded in
   `docs/notes/gate.txt`. A red the batch's own code causes is mended.
4. **Mends.** When the code is final and `--fast` and the harnesses the pick
   names are green (exit 0, or 3: only main's known reds), push the ship file
   with its marker and mail the orchestrator "ID mends at <commit>" with the
   review line, the scope line and the picked harnesses of `sh tools/pick.sh origin/main HEAD`;
   then end the turn. A stranger's review may run first; its findings and the
   go come by mail, which resumes the builder.
5. **A dry run only when the pick is ALL, or when the branch edits the
   publisher** (`ship.sh`, `tools/gate*.sh`), which adds `--branch-gate` to run
   the branch's own `ship.sh` (GF1, LM1: the gate runs main's, so a publisher
   edit otherwise first runs for real at the next batch's gate). Ask "ID dry
   run?" and wait for the go (the orchestrator keeps one heavy slot). It runs
   what the gate will (section 6). Merge origin/main first if it moved. Start
   `sh tools/gate.sh ID --dry-run > target/ID-dry.txt 2>&1`
   (`--no-tag` too for an untagged batch) as a background Bash call with
   timeout 7200000, never `nohup ... &` (SR1c: the gate cancels itself when the
   shell that started it returns), then repeat
   `sh tools/wait.sh --line target/ID-dry.txt 'gate +exit [0-9]|^exit [0-9]' --for 9`
   in the foreground (timeout 600000) until it ends, pushing nothing meanwhile;
   a Codex builder uses `--for 29` (SPEC 21, 2026-12-11: a Codex wait returns
   within 30 minutes, and mail sent to it mid-wait is heard when the wait ends).
   Exit 0 is green; otherwise read its `ship.log` and `unnamed.txt`. Put
   `<!-- gate-run: RUN_DIRECTORY -->` on the ship file's **first line** (lower,
   it falls inside `## known-reds` and the gate stops on a malformed row;
   without it the gate replays the whole suite, R1d). After a dry run change
   only the notes and the ship file. To judge a kept run again, copy its
   `checks/suite.txt` into your own `target/checks`; never run anything inside
   a `/tmp/cbs-gate-*` folder (R6b: a changed file breaks its hashes, and the
   gate reruns the suite).
6. **Ready.** On the go (after a green dry run, or at once when none is owed):
   drop the marker last, in its own commit, check it is gone on origin, and
   mail "ID ready at <commit>" (GR2, WG2: a change to shared code needs the
   whole merge's verdict first; 2026-11-11: "When it touches shared code"),
   then `sh tools/bus.sh state ID ready commit=C base=MAIN files=SRC,SRC
   moves_playtest=yes|no [run=DRY_RUN]`. A stopped gate mails the batch why:
   sent back, restore and push the marker first.
7. **Waiting** for the orchestrator: mail the question and end the turn; the
   reply resumes you. A session told to wait on `sh tools/wait.sh --row ID`
   runs, reads and plans nothing until the wait ends (2026-11-02: eight of ten
   night sessions worked ahead, 12 JVMs beside FC1's gate). A long job of your
   own starts in the background and is waited on in the foreground with
   `tools/wait.sh --line`; a session ends only done or blocked (BP1), its last
   message at most eight lines.

## 6. The gate and the orchestrator's answers

- **The gate** is `sh tools/gate.sh ID`: main's `ship.sh` in a fresh clone,
  never the branch's (a publisher edit tests its own first with `--branch-gate
  --dry-run`, 5.5), the data files named, the run's logs kept in its run
  directory; it publishes only on green (the merge, the records from the ship file, the version, the
  tag, one atomic push), posting its steps to MemWatch and mailing the batch a
  stop (BW1; a publication is its state line alone, GB8). What it checks follows the diff (2026-11-11; PKR1,
  2026-12-11): only `.md` outside `docs/ensemble/`, `--fast` alone; a diff
  that leaves the simulation alone (screens, sound, text, scripts,
  packaging), the pick, the maps, Stale and the changed scripts' self-tests;
  one that touches it (the month, money, saves, sectors, `buildings.json`) or
  picks ALL, the whole suite. `tools/pick.sh` alone says which, on its
  `scope` line; in doubt, it does. The merge's `Gate:` line says what ran and
  why. Before an upload to Steam or itch the whole suite has passed on that
  build (`gate.txt`'s first line names the merge that last ran it). A kept
  launcher run of the same commits is reused, not rerun ("Yes, reuse it"); only
  a run the launcher made in a fresh clone counts. Main's known reds are
  `docs/notes/known-reds.txt` and `docs/notes/gate.txt`, one judge for
  `AllChecks`, `batch-check.sh` and the gate (2026-11-11: "A file in the repo").
- **The pick** (`sh tools/pick.sh`) is ALL for a class with more than
  `CBS_PICK_FANOUT` (50) readers and for `Timing`, `KnownReds` or
  `batch-check.sh`; `AllChecks` adding only names picks the added, `pom.xml`
  adding only dependencies or `<file>` lines picks `PackagingCheck`,
  `CreditsCheck` and the dependency's users, any other edit of either ALL; a
  changed harness picks itself, the harnesses that borrow its fixtures, and
  `TimingCheck`. Its review line names money, saves and threading in the diff.
- **A stranger's review** only where money, saves or threading change (the
  bank, bonds, the treasury and funds; `DataSave`, `HistorySave`, the load
  path, `SAVE_FORMAT`; threads and the UI-wide; BP1: a review costs 190k-260k
  tokens). The review line is a floor.
- **Review rounds: one full review, then fixes only** (Jerus, 2026-12-15,
  desk chat, on capping rounds with follow-up batches: "but then follow up
  batches explode, into endless recurssion.. everywhere endless recursion even
  now partially. then follow up have review upons review, and follow ups of
  follow ups endlessly..."; on this rule: "Yes, send it"). Round 1 is the only
  full review; its findings are the batch's complete list. Round 2 and later
  check only that those findings were fixed properly and that the fixes did
  not break the lines they touched: never a fresh hunt over the delta. A new
  problem found after round 1 holds the batch only if a player would actually
  lose a save or money, or the game would crash; "would actually" means a
  player could plausibly reach it, not a setup no player has (SAVE1's
  symlinked `XDG_DATA_HOME`). Anything else is dropped under "No batch adds
  rows": no row, no Pending, no note asking for one, no follow-up batch. A
  reviewer's brief for round 2 or later says so. WHY: every round reviewed
  new code and every fix made new code, so a reviewer always found something:
  SAVE1 reached 19 rounds, CUR1 11. With the list fixed at round 1 it only
  shrinks, and the batch ends.
- **The orchestrator answers what it safely can** (BP1, 2026-10-23: "dont most
  end up being rec?"): a session's question on the process, the code or its
  brief; a batch's recommended calls, taken and said in the notes; a Pending
  row that waits only on recommended calls. Jerus gets only what is his: a call
  with no clear recommendation, one that moves a standing rule or a premise,
  one that spends money. A question to him carries its content inside it (what
  the thing does in the game, the options, any table): he answers from the
  question alone (2026-10-20: "if you dont post the stuff in the chat i wont
  have a clue").
- **A blocked batch goes under Pending at once**, in a queue commit pushed the
  same turn (2026-10-24: PT1-M4's reds held a lane six hours). The
  orchestrator returns such a row to Queued itself, once its block clears or
  once the work that clears it (a trace, a mend) is a batch's, and says so at
  ship (BP1, call 2; Jerus, 2026-11-24, desk chat: "Yes, its call"). WHY:
  R1g, WG3, FS5 and FS6 sat in Pending from 11-21 with their causes untraced,
  each waiting on a review nobody had asked him for.
