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
