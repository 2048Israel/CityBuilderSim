# SPD1-L — the land purchase, fast and exact

Jerus on 12 December at about 09:10 asked for the cost of buying land in big cities to come first.
This part of [SPD1](SPD1.md) covers [AP3](AP3.md) and [MWT3](MWT3.md).

## Buying in a city of 19,247,671

★ The November slot 9 is format 66. Main refuses it at the floor of 68. We kept the floor and used a scratch
copy of slot 6, a larger played city in format 68, for today's purchase. We also grew a LongPlaytest city for
comparison and used AP2's archived slot 9 with its own reader for the highway measurement below.

We ran main aeb8ee2a7 and the purchase model at 02a642888 back to back on the loaded laptop. On each copy we
loaded month 2494, played one month and bought plot 561, then the next ten together. These are single trials of
Game.buyLandParcels, before map reconciliation. No extra landChanged call primed the first purchase. The
second purchase already had the first one's tile counts. These times do not predict how long ten cold plots take.

| Purchase | Main | With the change | Separate preparation of the rows | Earth file reads on the caller during Buy |
|---|---:|---:|---:|---:|
| First plot | 47,830 ms | 7,026 ms | 1,366 ms | 2 → 0 |
| Next ten together | 529,877 ms | 5,936 ms | 2.9 ms | 15 → 0 |

Even charging all the preparation to Buy gives 8,392 and 5,939 ms. It made no file reads on the caller.
The workers made 18,222 reads preparing the first rows and none preparing the next set. During the purchases
the workers made 2 and 20 reads respectively, up from 0 and 6. The ten ids in both runs were 564, 560, 562,
563, 565, 566, 552, 572, 567 and 570. The USD price bits, local payments and receipts agreed exactly.
The scratch save hashes and metadata stayed the same. See target/spd/finalbench/run.log and the two integrity files.

### Where the time went

The earlier SpdProbe timing compared cdad24609 with fc3c7cf35 plus 292d9b1de. That probe measured
landChanged separately and primed the recount before buying. It also measured reconciliation.

| on slot 6 | main | branch |
|---|---|---|
| one plot bought (Game.buyLandParcels) | 44,645-45,374 ms | 668-945 ms |
| the map's reconcile after it (the month's reconcileMap) | 728-934 ms | 690-838 ms |
| one purchase in all | 45,373-46,133 ms | 1,382-1,709 ms |
| ten plots bought at once | 596,526 ms | 10,442 ms |
| the reconcile after the ten | 5,651 ms | 4,374 ms |
| LandManager.landChanged() with nothing bought | 44,045-52,416 ms | about 110 ms warm |

The cause is in `Landmasses.recount`, which takes 42-44 s of the 45. It reads every owned tile's counts through CityLand's
tileCounts LRU, which holds `TILE_COUNTS_KEPT` = 65,536 tiles, and slot 6 owns about 130,000. Every scan missed the LRU and drew
the terrain again. The separate breakdown put `restateOffers` and `offerSplit` at 5.1-5.7 s.

Slot 6 runs no link search, because its highways are not stuck, so AP3 does not show on it. There, the reconcile after a purchase
is the map measuring its districts.

## Exact

- **SpdExact on slot 6:** the kept recount equals the bare one (after `forgetKept`) to the bit, both after one plot and after
  ten. It compares the rows, homeShore, the unlinked figures, and every offer's split and price bits.
- **SpdVerify, `LongPlaytest.earthCity("medellin", 1500)` on scratch:** main and the branch end on the same figures to the bit:
  population 8,997, cash bits 41272cb132b89b91, 10,944 plots, 92 holdings, rows hash 7c1dfb3e, offers hash d2ed80d8. The branch
  run with `-Dcbs.verifyKept=true` redid 93 recounts bare and found 0 astray. That city held no split and ran no link search, so
  it exercises neither.

LongPlaytest and KeptCheck ran on main dceca0dc5 and the branch at 9010f4343, before the review below.
In scratch trees the trace path defaulted to target/checks/spd so the box could return the files. Both Windows
LongPlaytest runs passed with 2,404 monthly records through month 2405. They reached 6,289,853 people,
$5.8T cash and $485.1B monthly GDP. These are the raw md5s in both Windows runs.

```
a68577e9080c48e065e12da352895067  spd-bank.csv
e83ae005dd8b9724606c7784dfbe5de9  spd-bonds.csv
5a821ae3bb229831b4f01a1f5e580fd0  spd-borrow.csv
f5ce51598506e9f78767dab6f8ae2910  spd-build.csv
b0948d30b2f392e9d9b9541ef55b9879  spd-house.csv
43cbdeb973b3be5d71276ececc9c0546  spd-labour.csv
0c03b81b134ad3481382893e3b22d216  spd-month.csv
bac3207ed583f9543f76d51173ea66c2  spd-pop.csv
```

★ Compare on one platform. With main on the box and the branch on Windows, the first difference was a
signed zero at 1203 and the first change of magnitude at 1275. Running main again on Windows gave the eight
byte-for-byte matches above. See target/spd/trace/windows-comparison.txt.

KeptCheck reached the same 9,266 people at 605 and the same 29,959 owners in 65,163 households at 7378,
including matching debt books and home sales. Both runs failed the two Lending scroll checks (KAN1) and
the Services movement check. All 16 Services labels and dots agreed but none moved on either build.
PTW1 named that red and SCT1 subsequently changed that fixture. Windows also had two of UIW1's
SHADE_LEVELS failures. No land assertion failed.

## What the search keeps

Codex took over at e306747da on 12 December. The first three commits were already in place.

- fc3c7cf35. LandGrid.fill logs the clipped half-open rectangle of each fill that claimed ground. Replay rebuilds the log.
  Landmasses keeps each owned tile's flags, counts by landmass and shore. A new grid invalidates the contributions.
  On the same grid each logged rectangle invalidates the tiles it touches plus a one-plot margin, because owned salt across
  a tile edge makes a dry plot shore. Splits of offers on the same world, land, grid, home and linked set last until a
  fill meets the rectangle. A draft worker has separate books and no kept split.
- 292d9b1de. CityRuns.openLink remembers only a failed search. Its ground is the bounding box of the plots popped plus
  one plot for neighbours, including a diagonal's side plot. CityMap.RunGround marks the grid, fill count, centre, shore
  and linked landmasses. The search also checks its sources, hub, reach, corridor lines and both nets' stretches in
  the districts it read. This is transient map state. The save format, money, order of the month and link rules stay put.
  With -Dcbs.verifyKept=true the model also computes bare answers and counts differences.
- 87c462b80. GatewayCheck 24 puts a purchase outside that box, then one just inside that opens a way. It changes the rail,
  the highways, hub, lines, stamp, sources and reach separately and compares with linkWay, including the legs it laid.
  All 54 assertions passed. Mutants ignoring fills in the fixture and in RunGround, dropping cover, hub or lines,
  or ignoring reach each failed and were removed.

★ Keep the reach guard. On real ground the search visits plots inside box(), so reach never exceeds most.
A distant purchase growing box() can keep that answer. The harness can override the box to test the boundary.

The first mutation removing the sources comparison survived because laying a longer run also changed cover.
In 02a642888, GatewayCheck 24 changes x and y separately under unchanged cover. It also changes real shore
work, the linked picture and the centre. Redrawing the centre replaces the grid too, so a test mark pairs only
the previous centre stamp with the new grid. Removing either source coordinate or any of the three ground
stamps from either the version or the guard failed the intended check in eight scratch mutations.
Review kept the smaller square around a single hub, one cell instead of 100 plots, and three cells around the
pair to include the moved second hub. The focused run fell from 2.774 to 2.483 s. See target/spd/stamps.

### AP2's former slot 9

The current slot 9 is below the save floor. For AP3 specifically, the archived month 1130 copy in AP2-evidence is
format 61. We used the old reader on scratch as AP3 directs, tag 0.9.189 with AP2 in both runs, with the AP3 changes
overlaid in the second run. No old save was converted. The SHA-256 sums of the three scratch save files stayed put.
All 14 populations (1131 through 1144) and 909 normalized log lines matched. Both logs' normalized md5 is
69465ea02828111b7d06dab883c8cd96. In the scratch folder below, ap3/months.tsv has every month.

Both runs searched 15 times, with **zero holds** on that sequence. Three pieces had no answer yet. Six checks first
failed on the linked stamp (1135, 1139 and 1143), five on the shore stamp (1136 and 1140), one on the sources (1143).
After two warm months the means were 29,850 and 20,570 ms with very different laptop loads. We claim no AP3 saving
from those times. The saving measured above on the large played city is the recount. The harness isolates the case
that benefits from AP3, a distant purchase with the other inputs still.

## The recount check

f17201bf3 adds a section to LandmassCheck using its Rotterdam fixture. I reviewed its inputs and equality against
a new Landmasses and an uncached offer reader. The section holds the books, names, linked and unlinked rows and sums,
all four split fields and the fill log's edges. An unchanged recount read zero plots. Buying salt across a tile edge
added one shore plot, reading 2,048 plots against 6,144 bare. A distant buy kept the split. Two overlapping buys changed
it, then linking the island changed it with no purchase. LandmassCheck passed. In scratch, omitting the one-plot margin,
skipping tile invalidation, ignoring fills for splits and ignoring the linked set each failed its intended assertion.
No mutant went into source. The review kept this slice as written.

### How much can wait until the last plot

★ Keep each plot's new landmass counts, links, offer restatement and repricing in order. The receipt uses the
purchased split and the new island name. The next offer uses the linked set, drafts and city size at that
purchase. A single final landmass recount would leave these readers with the wrong books. Instead each
recount reuses unchanged tile contributions. The water and unlinked resource summaries have no reader
between plots. Water alone still cost 58–336 ms in the breakdown. In f2c01a40a a list of more than one
id defers both summaries until the last successful purchase. A finally block checks the block count and
refreshes both even on a partial buy. A failure on the first id costs no recount. Singles keep the old path.

Review traced both buyParcel overloads through the payment, market and receipt. LandCheck compares five
at once with five singles paid from cash or the vault. It counts one rebuild of each summary against five,
checks cash, reserves and expenditure bits, the whole shelf with sellers and prices, the final receipt and
the next month's money audit. It also causes an unaffordable first offer. LandmassCheck buys a rectangular
island field, then stops at a missing second id. Its sites, types, water books and receipt match a single buy.
These cases reuse the existing cities. No save, accounting or conservation check changed.

## The cold Buy

A real EarthData.Tap saw 18,059 file reads during load of the slot 6 copy. After one warm month to 2495, before warming
the rows for a purchase, three single buys took 462, 490 and 593 ms with 0, 8 and 0 reads. The eight were six for the
water sites and two for fields on unlinked land. A ten-plot buy took 5,364 ms with 14 reads, including six in the
replacement offer's workers. The month alone therefore does not warm everything.

★ Keep the purchase together on the screen's thread. The map's worker already has a private world and a copy of the
land for the office rows and the picked card. It takes the listing and drafts as immutable rectangles, including the
rest of the shelf for Best N. It prepares immutable bytes, which can outlast eviction from the Earth's LRU. A purchase
reads them only during buyLandParcels, keyed by the file's SHA identity and the exact layer and index. A finally block
restores the previous scope. A different file, a missing byte array or an unwarmed purchase uses the normal reader.
No offer, price or receipt is computed on a different thread.

MapWaitCheck 11 now holds every read by the screen thread, including the real Buy button's own model work. In the cold
fixture, the purchase charged 39.11, took the block count from one to two and made zero screen reads through both
redraws. Bypassing the warm scope in scratch gave 51 reads and turned the check red. The first two full runs on the
loaded laptop also had reds in other sections, including the priority, globe and geology waits.

The first regional warm-up still missed one 169-byte sea read on the second plot in the played city.
World.drawPool samples beyond the rectangle. In a7b2928db the worker also draws the neighbouring field
pools for the centre, holdings, part fields and whole shelf in its private World. Review checked that the
shared neighbouringPools calculation retained the original integer divisions and bounds. The field probe
then saw zero caller reads on three single buys and a ten-plot buy. See target/spd/warmbench/field-probe.log.

★ Bound the memory. The map worker prepares up to 96 degree tiles using the water survey's projection,
with 16 MiB for terrain, 4 MiB for summaries and related reads and 4 MiB for pool sea samples. Prefetching
does not push terrain out of the ordinary cache. The worker publishes a complete set through one volatile
reference. Only the buying thread sees that set in EarthData. A different file cannot hit it. An unusually
wide city or a purchase beyond the prepared area can still fall back to a synchronous read. Generated
worlds use their usual route. No part of a payment or change of ownership runs on the worker.

### The first click

Review of the first warm-up found a gap before the very first answer could arrive. In 855adc5be the office
opens while its worker reads. The Buy pills, Best N and the funding actions that can commit a purchase wait
for the first warm shelf. A press checks the current city land, land stamp and next offer id in case the clock
advanced before the next draw. Funding can still open. Changing sides on a warm shelf keeps Buy available.
MapWaitCheck 11 held the first worker read, fired the disabled controls and found the purchase state unchanged.
The reply enabled them without further input. The actual paid Buy passed with no screen reads. It also checked
a generated city and both panel and wide rows. See target/spd/warm/early/office.log.

★ The preparation is for the Land office and map card, which already read the shelf. Build's separate cash
shortcut goes directly to the model. It benefits from tile reuse but can still read the file. We left that
screen alone to avoid starting a private Earth build for cities just opening Build.

## Checks before review

- At 855adc5be with SCT1 and PTW1 merged, batch-check --fast compiled, regenerated the maps and found
  zero firm Stale findings and 261 soft ones. The nine named harnesses all passed on the laptop. They were
  GatewayCheck, LandmassCheck, LandCheck, IslandLinkCheck, LandNationsCheck, MapWaitCheck, HydroCheck,
  EarthCheck and EarthTerrainCheck. The default soft timings in EarthTerrainCheck reported a cells pass
  of 1,453 ms against 1,000 and a relief draw of 94.8 ms against 80. No budget changed. The earlier run
  of all nine also passed on the gate box. Logs are in target/spd/latest-nine and target/spd/named-checks.
- At d10e08acd LongPlaytest passed again, reaching the [PTW1](PTW1-notes.md) result of 3,805,288 at
  month 2405. That merge changed the port decision since the paired traces. KeptCheck still matched at
  months 605 and 7378. Only the two registered Lending scroll reds and two registered SHADE_LEVELS reds
  remained, so the combined call exited 3. See target/spd/latest-played.log and target/spd/played-pre-review.
- The pick is ALL. The full suite runs at the gate. The simulation cost has no claim for added content.

Scratch evidence is under C:/Users/Jerus/AppData/Local/Temp/spd1l-scratchpad and target/spd in this worktree.
The original drivers were SpdProbe, SpdBreak, SpdExact and SpdVerify. The file tap is in SpdReads.

## Review of 6f3748f31

REV-SPD1-L found two faults and two gaps in the proof. We reproduced both faults with the new fixtures
on the reviewed code. For the proof gaps we removed each guard separately in scratch against that code.

1. **Office recovery, 10d5f9a74.** A failed first read left a ticket with no pending job and no answer.
   The next draw kept taking this for the same job. ★ Retry a failed read on the next office draw and redraw
   on success alone. That avoids a loop on repeated failure and leaves pending, pinned and completed reads
   alone. In MapWaitCheck 11 the first Earth worker read throws once. On 6f3748f31 reopening the paused
   office failed both the new-ticket and the enabled-controls checks. Now the failed request stays idle until
   reopening. The same key gets a fresh ticket, both Buy and Best N recover, and the screen reads no Earth
   data from the file. See target/spd/retry-office/{red,green}.log.
2. **Replacement grid, b5c540289.** The Rotterdam case redraws the same CityLand, widening the last fill
   by one dry plot in a tile it already owns. The new grid has the same fill count, home and linked set.
   Removing only the recount's grid guard left stale counts against 7,168 plots read bare. Removing only
   the split's grid guard left 3.6846 km² instead of 3.6837. Both fresh comparisons pass with the guards.
3. **Rehearsals, b5c540289.** Restoring a simulated offer could displace the live split and retain the
   simulated grid. Both the live plot counter and a repeat split failed the new isolation checks. ★ Give
   each rehearsal a private forOffers snapshot before restoring its listing. Review found that pricing
   reads only the link version and the split from those books. The copy preserves both, holds no simulated
   splits and leaves the live hit intact. The fixture compares the restored offer row and all four split
   fields. The four runs for these two findings are in target/spd/review-land.
4. **Highway guards, b5d4c3a7c.** GatewayCheck 24 grows one stretch from six to seven steps inside
   the search box without changing either bucket entry. It also moves a piece's hub one cell north with
   x unchanged. Both searches rerun and agree with bare answers. Omitting segSteps or hubY failed only
   its respective rerun assertion. These use two existing pieces. The focused section took 2.524 s before
   and 2.506 s after on the same laptop. See target/spd/cover-review.

On main 97870b40e plus these changes, --fast found zero firm Stale findings and 261 soft. The gate box
passed GatewayCheck, LandmassCheck, LandCheck, MapWaitCheck and AutoBuildCheck. See
target/spd/review-fast.log and target/spd/review-named.log. The trace hashes above are from the first
review submission. The change since then that touches the month is the private rehearsal snapshot.

### Paired traces after review

LongPlaytest passed on 97870b40e and a78a3a646 on the same Windows laptop. Both reached month 2405
with 3,805,288 people. The eight raw CSV files have the following matching md5s. Both scratch worktrees
were clean. See target/spd/review-trace/retry/summary.txt.

```
4ac380e2307d84ffb4bda2c80353822e *spd-bank.csv
47ab72c755016fd5fe04a33582421263 *spd-bonds.csv
f3248fb019b1ea6c1baf0d8b66380035 *spd-borrow.csv
16450fa5738ce765c98d75ecbfddb19c *spd-build.csv
3e7713cedd7e86f0064208610af1899b *spd-house.csv
6d57c4911192c7d4f96df0d9eabc65e6 *spd-labour.csv
4b5358808cdce58312b0c6ba5153f750 *spd-month.csv
e0fc68b1800d516ef5940060572bf1a6 *spd-pop.csv
```

REV-SPD1-L confirmed all four fixes and returned SHIP on 9d8e9bd76. The orchestrator confirmed that
the unchanged playtest trace meant no 80-city run. There are no new ensemble medians for this batch.

## First dry run and the save comparison

The orchestrator ran 9d8e9bd76 on 97870b40e at /home/jerus/cbs/runs/cbs-gate-SPD1-L-R5QaPPMj.
The retained copy is C:/Users/Jerus/AppData/Local/Temp/cbs-kept-SPD1-L/cbs-gate-SPD1-L-R5QaPPMj.
The run exited 1 on SaveFileCheck's founding comparison. SectorStatementCheck's red was already on main.

★ The two purchase counters measure work performed in one process. Only LandCheck and LandmassCheck
read them. No player decision, price or simulation step reads either count. WholeState walks every
instance field, including transient fields, and uses its named exceptions for such diagnostics.
We named only the two exact paths, each with its own reason. All actual site figures, save bytes,
money pools, load rules and per-instance purchase count assertions remain checked.

- Loading installs the ground, then restores the links. Both refresh unlinked sites. The founding
  comparison saw landManager.unlinkedSiteRefreshes at two on reload and one in the live city.
- After naming that field, five comparisons still failed. Each had exactly one difference.
  A city that bought a plot counted water sites at founding and again on purchase. The load counted
  all restored ground in one pass, leaving landManager.hydro.recounts at one against two.
- The reviewer also identified a possible wait after a failed office test. Two early exits release
  the gate after the failing assertion and before querying the blocked screen for its ticket.
  MapWaitCheck, LandCheck and LandmassCheck passed in the first named run. With both diagnostics
  named, SaveFileCheck alone passed, including all 25 before-press field comparisons. The final
  --fast reported zero firm findings and 261 soft. See target/spd/save-first-checks,
  target/spd/save2-fast.log and target/spd/save2-named.log. No model source changed after SHIP.

## For the manual

Buying land in a large city can take much less time. Buy still takes the plots in order at the prices it shows.
