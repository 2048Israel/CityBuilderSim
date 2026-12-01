<!-- readiness: provisional -->

## changelog

### {next} — MWT1, The map never waits for the Earth's picture — 2026-11-30, ready, see docs/queue/MWT1-notes.md

The screen and the month waited on the Earth's one lock, held over the file's read and the inflate by 19 least-priority
threads making the globe's picture (110 s of 616 in the measured city). Now a tile in hand is never waited for and one
tile's read never holds another's; nothing the screen or the month can want is held at the least priority; the map's
deposits and tile ground are read by the map's worker and drawn when there; the globe's picture is made when the view
nears the globe, on a quarter of the cores once a city's map is open. Found with it: an interrupted read (a hover's
quote cancelled) shut the planet's file for the run. No model figure moves: 1,200 months' traces are byte-identical on
the Earth and a generated world, so no ensemble. `MapWaitCheck` (103 assertions) holds it, 40 mutations red. Review:
`docs/queue/MWT1-notes.md`.
