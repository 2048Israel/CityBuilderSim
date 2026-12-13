# AP14 — the first month after loading a large city

## What the first month does

On AP13's scratch copy of slot 6, all 106 highway arms kept their identity and
their bytes from load through six months. In each of months 2484 and 2485 the
railway replaced seven of 19 arms with the same geometry. One yard went away in
2484. From 2486 every arm stayed in place.

The long step inside layHighways is openPieces. A new piece of settled ground
can need a hub, so the city asks for the number of connected pieces. Island rail
also uses them. The map sidecar carries the runs. The labels joining the tiles
into pieces are derived on demand. MapPieces.ensure builds them from the owned
ground on the first call. Later calls can work from the labels already there.

On 06b7a4ac1, 1,120 of 1,573 JFR samples of the month thread in 2484 were in
Game.reconcileMap, 1,070 in the pieces scan. Of those, 837 included
World.terrainAt and 221 included LinkedMask.of. In the next five months, 18
of 267 samples were in reconciliation and none in that scan. In a separate
unprofiled run the scan took 15,915 ms of the 16,135 ms spent on runs.

## The decision at a tile

★ Keep the search for new pieces and the time at which it runs. A tile has
1,024 plots. The search needs at most four samples and can stop at the first
owned, unblocked dry sample on linked ground. Drawing whole cold tiles for
these questions accounted for most of the pause. We left the save format,
load order, cache limits and month order alone.

★ EarthTerrain.sampleTerrain reads a kept tile if available. On a miss it
asks draw for a one-plot rectangle with the same tile origin, blend, lattice,
noise and surrounding ring as the full tile. This is the rectangle rule
already used for lines. The far views' point rule can differ near a threshold.
One byte in the thread's existing scratch holds the result. On generated
worlds World.sampleTerrain calls the original terrainAt.

★ Keep only dryness in the existing four sample bits. A change of ownership,
shore works or linked islands must still affect the answer. For a dry sample,
landmassOfPlot gives the same id that the tile's landmass plane would use,
including its nearest-cell rule. Water and ice have already failed the dry
test. We check the current picture each time. Review of the first prototype
added the tile window test back for an apparently unlinked sample. This keeps
the exact short circuit of LinkedMask.of even at the edge of a projection.
The two paths share that test. A linked sample needs no window or full mask.

## Checks at the samples

EarthTerrainCheck uses its two Rotterdam worlds and the same 256 tiles as its
plot and line comparisons. Each of the 1,024 map samples matched the full tile
both cold and kept. The samples include dry ground, water and unequal bytes
at transposed coordinates. Off all four sides of the world the sample was sea.
Transposing the coordinates in the cold draw failed only the cold comparison.
Transposing the index into a kept tile failed only the warm comparison. Both
mutations were confined to a scratch checkout.

LandmassCheck already compares the landmass cell and tile readers on dry
ground and checks piece membership before and after an island links. We
ran two more mutations there. Ignoring the dry sample's mask put 2,497
unlinked plots into pieces with a terminal present and admitted nine
mainland tiles before the link. Keeping the mask verdict in the terrain bits
left just seven of 16 mainland tile verdicts correct after the picture changed.
The restored candidate passed. The four negative runs and clean builds are
under %TEMP%/spd1l-scratchpad/ap14-earth-proof-YphSPlLB/logs.

Review also asked whether comparing bytes alone would catch a return to
drawing whole tiles. The plot and line readers now share a lookup that
can tell the check whether the tile is present. After sampling, all 256
cold tiles were still absent and all 256 warm tiles present. Forcing
World.sampleTerrain through terrainAt passed both byte checks and failed
the new assertion alone. The restored EarthTerrainCheck passed with full
data. See %TEMP%/spd1l-scratchpad/ap14-earth-cache-proof-sQmGaQeO.

## Slot 6, before and after

The archived JSON has MD5 712490ca0b94e4ca936469a8d3d3680c. We used it with
its own map and history, through GameFiles with scratch data and home folders.
The input was copied for each JVM. Evidence and rerun scripts are in
%TEMP%/cbs-AP14-evidence, series paired-1213b. A ran 06b7a4ac1. B ran the
same source plus d116f0a36 and the reviewed CityMap2.diff in a detached
checkout while AP4 held CityMap. The two pairs ran back to back on the
shared laptop. Values are seconds. CPU is the driving thread. Runs includes
the pieces scan.

| Run | Load wall / CPU | Month 2484 wall / CPU | Runs / scan wall | Months 2485–89 wall range |
|---|---:|---:|---:|---:|
| A with JFR | 107.19 / 62.75 | 33.87 / 23.38 | 20.75 / 20.47 | 0.99–2.91 |
| B with JFR | 90.12 / 59.70 | 14.04 / 9.22 | 2.78 / 2.55 | 1.20–3.61 |
| A plain | 75.15 / 60.52 | 25.03 / 21.92 | 15.78 / 15.42 | 0.79–2.22 |
| B plain | 72.74 / 60.20 | 12.28 / 9.86 | 1.88 / 1.69 | 0.97–2.07 |

The scan fell from 1,537 of 2,222 first-month JFR samples to 195 of 823.
Later months did no further full scans. The plain pair saved 12.06 seconds
of month CPU. Load CPU changed by 0.32 seconds. We claim no load speedup.

A separate instrumented copy evaluated both tile verdicts with independent
terrain bits on the same ownership and shore state. There were no calls at
load. In 2484 every one of 119,808 tiles agreed. Both loops reached 316,745
sample positions. A used 315,281 terrain reads and asked for 119,808 masks,
drawing 3,907 landmass tiles. B made 316,735 scattered reads, looked up
56,251 dry plot ids and checked 1,454 tile windows. Neither path was called
again through 2489. This probe contributed no times to the table.

Figures, including cash and population, agreed byte for byte, as did the
seven run exports from 2483 through 2489 and the final map and history.
Only the top-level savedAt digits differed in the raw save JSON.

| Month | Population | Cash, raw double bits |
|---|---:|---|
| 2483 | 19,106,056 | 41f569a091256a11 |
| 2484 | 19,089,701 | 41f5d3145438c9b9 |
| 2485 | 19,097,407 | 41f610dabc56136b |
| 2486 | 19,110,889 | 41f672a2a0a063b6 |
| 2487 | 19,117,341 | 41f69e6317cb5463 |
| 2488 | 19,123,890 | 41f6ba435fc982bb |
| 2489 | 19,129,346 | 41f6f04bea154e4c |
