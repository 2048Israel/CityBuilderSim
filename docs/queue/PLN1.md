# PLN1 - buy the land in growing steps and see what breaks first (a study)

Jerus's own row (2026-12-18, about 15:40, desk chat), told the laptop was
quiet: "Then expand the queue, or if needed do the land buy test i mentioned
to see what breaks first, also warning most probably buying the land
entireryy will crash or take a year of compute currently lol". This is the
land half of the planet-scale check he named on 2026-12-17 ("buy the whole
planet and run it while having 10 billion population"). The 10-billion-people
half waits for his word.

## Never a gate

This is a study. It is never a gate, a suite harness, a dial or a hold, and
no batch is ever judged by it (his 2026-12-17 worry: "wont make all gates
fail right?"). The probe is a driver under `target/`, not an `AllChecks`
entry.

## How

- **Never buy the whole planet in one step.** Take his warning literally.
  Start from a played city on scratch and buy land in steps of about ten
  times each: the city's land x10, x100, a country, a continent, the planet.
  Buy through the model's own land office path (`Game.buyLandParcels`,
  `LandMarket`; LND1-B, 0.9.355), or the lowest model call it uses, never
  the screen. Run a few months at each step.
- **Cap each step.** Each step gets about 30 minutes of wall time and a heap
  cap (`-Xmx`), so it cannot starve the lanes. An OOM at the cap is itself a
  finding: memory per unit of land.
- **Stop at the first break.**
- **At each step, record:**
  - the month's time, split by the month's own sections where the timing
    tools give them (SimulationEngine's order, the phase timers RLY1 and
    LST1 used);
  - the heap after GC;
  - the save's size, and its save and load times;
  - the screens' draw time, where it can be read headless
    (`KeptTimingCheck.pageCost`);
  - the first thing that breaks: an exception, an overflow (HistorySave's
    money columns already saturate at 9.22e16), an OOM, or a month past
    the cap.
- **Scratch only.** Never Jerus's saves (`%APPDATA%\CityBuilderSim`) or
  slots 1-9. Run on the laptop under its memory guard, or on the gate box
  only when `sh tools/check-box.sh --status` shows no gate, dry run or
  reservation. Reserve the box for each step (`--reserve PLN1 40`), release
  it at once after, and never run beside a gate or a dry.

## The report (`docs/studies/PLN1.md`)

- what broke first, and at what land size;
- the cost curve, in ms a month and GB of heap against land, extrapolated to
  the whole planet;
- the loops whose cost grows faster than the land, named by method;
- what it would take to reach the planet.

Nothing gets built until he decides.

## The batch

Docs only. The report goes in `docs/studies/PLN1.md`, with one line in
`docs/studies/README.md`. Probes and raw data stay in `target/`, and the
note names them. Commit no non-.md file. It ships untagged
(`gate.sh --no-tag`), with no `{next}` in its ship file. Not this batch's:
any fix, the 10-billion-people half, the manual, Steam. Queue no rows.
