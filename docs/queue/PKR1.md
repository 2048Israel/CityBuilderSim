# PKR1: a batch that leaves the simulation alone runs its pick, not the whole suite

Jerus, 2026-12-11 22:10, desk chat: "first of all what is SND1 fucking doing
running the full suite"; then, to the rule below with SND1 as its first user,
"Yes, send it". The rule replaces his 2026-11-11 rule ("Yes, make it the rule":
game classes, resources, pom.xml or batch-check.sh, the whole suite) for
batches that leave the simulation alone. SND1 shipped on its kept run on his
word ("this once just ship snd1 it already passed its own no?"); this batch
makes the rule general.

## The rule, his words as relayed

1. A batch that does not touch the simulation (sound, screens, text,
   packaging) runs its picked harnesses, the maps, Stale and the changed
   scripts' self-tests: at its dry run if one is still owed, and at the gate.
   Not the whole suite.
2. A batch that does (the month, money, saves, the sectors, buildings.json,
   anything that moves the playtest) keeps the whole suite, as today.
3. The whole suite runs once a night on main, so what a short run missed is
   found by morning. tools/nightly.sh is there: make sure it covers every
   registered harness, and that a new red names the merges since the last
   green night.
4. Registering a harness stops picking ALL. A diff of AllChecks.java that only
   adds names to its lists picks the added harnesses; any other edit of it
   stays ALL. 24 of the 75 merges since 12-01 changed that file.
5. pom.xml stays ALL in general; a diff that only adds a dependency or
   resource lines picks PackagingCheck, CreditsCheck and the harnesses of the
   classes that use it.

When in doubt whether a batch touches the simulation, it does.

## Step 0, before the rule is general (not code)

Over the gate and dry runs since 2026-11-20, list every NEW red in a batch
that would be "screens, sound or text" under rule 1, and say whether its pick
would have held that harness. The runs are on the box (~/cbs/runs/), kept on
the laptop (%TEMP%\cbs-kept-*), and named in docs/notes/gate.txt's history and
the changelog. Mail the orchestrator "PKR1 step 0: ..." with the table (batch,
red harness, picked yes/no) before writing the rule into the scripts. If a
real failure would have been missed, widen the pick for that kind and list
those cases. Never drop the rule quietly, and never ship it blind.

## What changes

- `tools/pick.sh` and `ship.sh`. Today `ship.sh` sets FULL for any
  non-harness class under src/main/java, pom.xml, resources or
  batch-check.sh. Write down, in one place, what "touches the simulation"
  means as paths and classes: the model, finance, saves, sectors,
  buildings.json and consumption.json do; `ui/`, sound and text do not. The
  pure `*View` models and anything a harness of the month reads count as the
  simulation. Rules 4 and 5 go into the pick.
- `tools/nightly.sh`: every registered harness (AllChecks.HARNESSES and
  NIGHTLY), and a new red names the merges since the last green night.
- `docs/contract.md`, sections 5.4, 5.5 and 6, say the new rule. `docs/orchestrator.md`
  too, where it describes the selection.
- Self-tests: ship-selftest.sh, the pick's and the nightly's, each with a case
  for every rule above, including "in doubt, it does" (a ui/ class that a
  month harness reads stays ALL).

## What must hold

- Step 0's table, mailed first, and its answer in the notes.
- A sound or screen diff picks; a model diff stays ALL; an AllChecks diff
  that only adds names picks the added; a pom.xml diff that only adds a
  dependency picks PackagingCheck, CreditsCheck and the users; any other
  pom.xml or AllChecks edit stays ALL.
- The gate's record (gate.txt, the ship file's selection line) says which
  harnesses ran and why.
- The publisher changes, so it has its own `--branch-gate --dry-run`
  (contract 5.5). Untagged unless a game class changes. No review needed
  unless the reviewer rule asks one; the orchestrator decides at "mends at".
- Not this batch's: the manual.
