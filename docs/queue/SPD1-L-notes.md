# SPD1-L notes: the land purchase, fast and exact (SPD1's first part)

Jerus, 12-12 about 09:10: "in big cities buying land consumes a ton of compute, queue that fix". The brief is docs/queue/SPD1.md
(AP3, then MWT3, exact to the bit).

## Measured: one purchase on a big city

★ Slot 9 is format 66, below main's floor of 68, and is refused. I used slot 6 instead, a played big city at format 68:
19.2 million people at month 2494, copied to scratch. LongPlaytest's builder grows a smaller city than that.

The figures below come from the laptop under a dozen builders' load, with the probe SpdProbe (scratch, below). Main is cdad24609;
the branch is fc3c7cf35 with 292d9b1de.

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
the terrain again. After it, `restateOffers` and `offerSplit` take 5.1-5.7 s.

Slot 6 runs no link search, because its highways are not stuck, so AP3 does not show on it. There, the reconcile after a purchase
is the map measuring its districts.

## Exact

- **SpdExact on slot 6:** the kept recount equals the bare one (after `forgetKept`) to the bit, both after one plot and after
  ten. It compares the rows, homeShore, the unlinked figures, and every offer's split and price bits.
- **SpdVerify, `LongPlaytest.earthCity("medellin", 1500)` on scratch:** main and the branch end on the same figures to the bit:
  population 8,997, cash bits 41272cb132b89b91, 10,944 plots, 92 holdings, rows hash 7c1dfb3e, offers hash d2ed80d8. The branch
  run with `-Dcbs.verifyKept=true` redid 93 recounts bare and found 0 astray. That city held no split and ran no link search, so
  it exercises neither.
- **Not yet checked:** KeptCheck's and LongPlaytest's figures in the suite, and the 80. Those come at the gate and the ensemble.

## Calls

- ★ Slot 6 stands in for slot 9 (above).
- ★ MWT3's "recount once after the last plot" is not done. With the kept recount, a plot's recount takes milliseconds (about
  110 ms warm, mostly the ownedTiles TreeSet), so deferring it would gain little and would put the bit at risk. Each plot still
  recounts, in order.
- ★ AP3's `most` guard. On the real ground, a kept search's `reach` is never more than its `most`, because the plots it visits
  lie inside box(). So a purchase far away, which grows box() and with it `most`, keeps the held answer. The guard binds only on
  a ground whose box() is smaller than what it owns, which is the harness's override box.
- The sources test in `KeptSearch.holds` is redundant: the slice's extra mutation, which removed it, stayed green. A piece's
  sources are covered by its own net, so the own-cover test already catches a change to them. I kept it as a cheap safeguard.

## What the search keeps

Codex took over at e306747da on 12-12. The three commits below were already in place.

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

Scratch evidence is under C:/Users/Jerus/AppData/Local/Temp/spd1l-scratchpad and target/spd in this worktree.
The original drivers were SpdProbe, SpdBreak, SpdExact and SpdVerify. The file tap is in SpdReads.

## For the manual

Buying land in a large city can take much less time. Buy still takes the plots in order at the prices it shows.
