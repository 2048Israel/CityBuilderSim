<!-- readiness: provisional -->

## changelog

### {next} — MWT1, The map never waits for the Earth's picture — 2026-11-30, ready, see docs/queue/MWT1-notes.md

The screen and the month waited on the Earth's one lock, held over the file's read and the inflate by 19 least-priority
threads making the globe's picture (110 s of 616 in the measured city). Now a tile in hand is never waited for and one
tile's read never holds another's; nothing of the Earth's is held at the least priority, and a thread reading a tile another
waits for is lifted; the map's deposits and tile ground are read by the map's worker and drawn when there; the picture
is made when the view nears the globe, on a quarter of the cores once a city's map is open. Found with it: an
interrupted read (a hover's quote cancelled) shut the planet's file for the run. No model figure moves: 1,200 months'
traces are byte-identical on the Earth and a generated world, so no ensemble. `MapWaitCheck` (118 assertions) holds
it, 48 mutations red; a replay's loaded move now loads its deposits too (ReplayCheck 5d), and LandNationsCheck's low-priority
quote is judged over forty looks (restated; notes 3). The laptop's D3D probe is left to a quiet hour.
