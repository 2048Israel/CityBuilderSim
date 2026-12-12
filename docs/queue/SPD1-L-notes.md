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

## Hand-over to Codex (12-12)

Jerus, 11:17: Claude is over budget and the batch moves to Codex. The handover is at the commit that carries this note.

**Done, committed:**
- **fc3c7cf35:**
  - LandGrid's fill log: `fills()`, `fillRect()`, `filledWithin(since, x0, y0, x1, y1)`.
  - Landmasses keeps each tile's share: `keptShares`, `keptFlags`, `keptShore`. `keepFor` drops the tiles each fill's rect
    meets, grown by one plot.
  - Landmasses keeps each offer's split: `Split`/`SplitKey`, invalidated by `filledWithin` on the offer's rect or by a change
    of the linked set.
- **292d9b1de, AP3:**
  - `CityRuns.KeptSearch`: `openLink` keeps a search that found no way. `holds()` compares the hub, the most/reach guard, the
    sources, the lines, the ground's `unchangedWithin` over the popped box grown by one plot, and both nets' `coverWithin`.
  - `Ground.mark()` and `unchangedWithin()` are new defaults. `CityMap.RunGround`'s `Mark` holds the grid's identity, its fill
    count, centreStamp, the shore's version and linksStamp.
  - The `-Dcbs.verifyKept` switch is in Landmasses (each recount redone bare, each split recomputed, differences counted in
    `KEPT_ASTRAY`) and in CityRuns (a held failure searched anyway).
- **87c462b80:** GatewayCheck section 24, `keptLinkSearch()`. It has 54 assertions, all green. Mutations M1-M5 were each shown
  red and then removed: `unchangedWithin` ignoring fills (in the fake ground and in RunGround), no `coverWithin`, no hub, no
  `linesOf`, and the `most` guard set to true. The section runs in about 6 s alone. The 102 s to 226 s in times.tsv was a loaded
  laptop, with a 431 s compile.

**The next three steps:**
1. **A LandmassCheck section.** The kept recount and the kept splits equal the bare ones (`forgetKept`) after these purchases:
   one next to kept tiles, one across a tile edge with salt or shore, and one far away. Also a draft that overlaps a purchase, a
   change of the linked set, and the basics of LandGrid's fill log. Mutations to show red:
   - `keepFor` without the grow by one plot;
   - `keepFor` without dropping the tiles;
   - a split ignoring the fills;
   - a split ignoring the linked set.
2. **MWT3.** MapWaitCheck section 11 holds the purchase's own reads too: drop `buyingLand()`, and show it red by mutation with
   the cold read put back. Measure whether a purchase still reads the Earth on the FX thread, and warm or move that read if it
   does. Never split a purchase across threads.
3. **Checks and ship.**
   - Run `./batch-check.sh --fast` and the named harnesses: GatewayCheck, LandmassCheck, LandCheck, IslandLinkCheck,
     LandNationsCheck, MapWaitCheck, and the pick.
   - Regenerate the maps; check Stale.
   - Write this note's "For the manual".
   - Write the ship file docs/queue/SPD1-L-ship.md: the changelog block with `{next}`, the edit to SPD1's QUEUE.md row (the
     land part shipped, the rest stays), and `## cost`.
   - Then the brief's end order: provisional, "mends at", the review, the ensemble, "dry run?", ready.

**Optional:** make `ownedTiles` in `Landmasses.readOwned` incremental, for about 100 ms more a plot on slot 6.

**Scratch on the laptop:** C:/Users/Jerus/AppData/Local/Temp/spd1l-scratchpad.
- `slot6/saves`: the copy of slot 6.
- `classes-main`: main's classes. `classes-l3`: the branch's at 292d9b1de.
- `drv/src`: the drivers SpdProbe, SpdExact, SpdBreak and SpdVerify.
- `runb.sh` and `runv.sh`: the run scripts. They unset JDK_JAVA_OPTIONS and pass the world's paths.
- The logs: ab-main.log, ab-l2.log, exact-l1.log and v-*.log.

There is no kept dry-run log yet.

## For the manual

Buying land on a big city no longer stalls the game: a purchase recounts only what it can have changed. Nothing on the page
changes.
