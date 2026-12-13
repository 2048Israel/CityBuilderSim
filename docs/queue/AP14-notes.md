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
