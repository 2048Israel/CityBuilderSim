# PLN1 build notes

Measured on the laptop on main `6ed91a2b4` (0.9.359). This is a study,
with no changes to the game or checks. The report is [PLN1](../studies/PLN1.md).

## Calls and observations

- ★ Use a continental border region on real Earth. `LongPlaytest.probeTodayCity`
  on `GameFiles.scratch("PLN1")`, seed 4127 at 49.61° N, 6.13° E, then
  `probePlay(g,120)` reached month 125, population 1,850. Only scratch
  autosaves and scratch slot 10. Data from the main checkout, earth-2.bin
  and world-1.bin. The game and the map both ran.
- ★ Measure one draft per step. The independent variable is total ground
  owned, including water. A centred square contains what the city already
  owns. The land office measures only the unowned remainder. Round the half
  width to a multiple of the current block. Check the offer against the
  unowned plot count, the sellers against the offer and the change in
  ownership against the purchase. No writes to the grid or balances.
- ★ Separate affordability from scale as allowed in the brief. The first
  draft at month 128 already had a 58,533.80 local cash gap for US$55,490.78.
  Use the same public `LandManager.buyParcel` for every step with
  `Double.MAX_VALUE` as available cash and actual population. This books the
  holding and its cost. It omits the caller's payment, seller tally and
  receipt. Do not interpret financial flows or infer that a player could
  pay. No money or save check was changed.
- On main, months 126–143 completed at six sizes. At 829.44 km² the
  purchase included 16.4538 km² from France. The 15,099.4944 km² square
  reached 61.44 km from the centre on each axis. The furthest Luxembourg
  owner cell corner projects to 62.8335 km on one axis. Do not count that
  rounded square as the whole country. Its first month (141) already cost
  6,779 ms, 6,607 ms in the map interval. Month 133 includes 3,782 ms at
  close, where the autosave falls, only 31 ms of model-thread CPU there.
- ★ Keep the played months in order. After each three, GC before saving,
  then reload separately and check month, population, plots and area.
  Record first map access separately. Time KeptTimingCheck's draw, CSS
  and layout calls on the reload, keeping the month fixed to avoid playing
  extra months for each page.

## Local record

All paths below are under ignored `target/pln/` in the worktree. The
scratch driver is `PLN.java`. `Meter.java` is a local Java agent that reads
the clocks at month-order line boundaries. It changes no model decisions.
`setup.ps1`, `guard.ps1` and `pids.txt` cover launch, committed memory and
PIDs. JDK 21, `-Xmx6g`, one JVM at a time. Each step has its own 1,800 s
deadline in the probe, halting only its own process. `fixture.out` and
`fixture.err` are the run through month 143. `out/<step>.jfr` and
`out/<step>/slot-10*` hold profiles and checkpoints. No probe, raw data,
new harness, dial, gate or queue row goes in the repository.

## First break on main

- ★ Continue from the month-143 checkpoint in a fresh scratch directory
  and JVM. Same population, plots, cash and bounds on reload. The reset
  matters for the smaller heap and slower opening at the last complete
  step. The wider square included the remaining Luxembourg ground
  (another 2.2266 km² attributed to that seller). Months 144–146 passed at
  159,488.4096 km². The first took 62,442.7 ms. The other two together
  took 1,017.0 ms. Save, reload and all four pages completed.
- At month 146 the next draft priced another 1,350,461.0304 km² in
  873.905 seconds, reaching for 1,509,949.44 km² in all. The purchase
  was still in `LandMarket.listMissing` after 925.954 seconds. The
  1,800-second deadline halted the probe's JVM (PID 44984). No return
  from `buyParcel`, no month 147, no save of that partial state. This is
  the stop required by the brief. No continent or planet run.
- `scale.out` and `scale.err` are that continuation. Use
  `out/c1e2-partial.jfr` from minute 29 for the failed step. The final
  destination was empty after the halt. JDK 21 `jfr.exe summary` counted
  127,262 execution samples across threads. `Stats.java` used JFR's
  consumer to separate the main thread by phase (`summary.out`,
  `counts.out`). `tab.py` reduces the raw month, file and redraw lines.
  The last stack was relisting but 49,131 of 55,213 purchase samples
  through minute 29 were in `Landmasses.readOwned`. Heap at cutoff
  (0.608 GB) was a live reading before any requested GC. There was no
  observed out-of-memory error or evidence of a cent saturation.
- ★ Project only the map work on the first month and the draft at observed
  rates. For memory, a structural lower bound is more defensible than
  fitting heap across the JVM restart. The report separates a dry-area
  equivalent from the entire square and lists the work each assumes.

## Reproduction and checks

- The source lookups were `tools.Where` on `Game.buyLandParcels`,
  `Game.buyLandParcel`, `LandMarket.draft`, `LandManager.buyParcel`,
  the play and redraw calls, `Landmasses.readOwned`, `keepFor`,
  `LandSellers.withFields` and `EarthProj.areaOnPlanetM2`. Main had no
  PLN1 harness or reported exception to reproduce. The red measurement
  is the probe's deadline at month 146 on the unchanged model.
- RLY1 and LST1 used scratch instrumentation. This driver pairs
  `System.nanoTime` with model-thread CPU at 17 intervals in
  `simulateMonths(1)`. `Meter` uses the line numbers on the measured
  commit only. The intervals summed to each monthly total within rounding.
  The driver checked completion, skipped-month errors and recent history
  on both the played city and the reload. No test of financial conservation
  is implied by the lower purchase path.
- Local launch with the normal classpath plus `target/pln/classes`,
  `-javaagent:target/pln/meter.jar`,
  `--add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED`,
  `-Dcbs.display=monocle -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw`
  and the two data paths. First run `ham.citybuildersim.PLN` with
  `-Duntil=country`. Continue with `ham.citybuildersim.PLN country 0.7776`
  and `-Duntil=grid`. The first local build needed a qualified
  `jdk.jfr.Recording` and the agent manifest needed a forward slash in
  its archive path. Both were fixed under target before measurements.
  JavaFX warned about the unnamed module and rendered all four pages.
- Read-only helpers checked the land path, timers, headless page calls,
  first run, stop stack, profiles and main comparison. I separated the
  autosave outlier and restart, checked the rounded country bounds and
  used sample counts to distinguish the recount from the last stack.
- Merged `15c8d0293` (queue files only). On `4b74d22c5`,
  `./batch-check.sh --fast` and `./batch-check.sh --pick` exited 0,
  compile OK, maps unchanged, Stale 0 firm and 295 soft, clean tree
  (`final.fast`, `final.pick`). Pick NONE of 330, no review.
  Markdown only, default trace unchanged, no ensemble, dry run or kept
  log. Ship untagged. No outstanding decision.

## For the manual

No change to player controls or rules. The study's cash allowance exists
only in the scratch driver. The measured areas are not purchase limits
or performance guarantees for players.
