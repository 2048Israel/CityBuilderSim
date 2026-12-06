<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-AP13-ChPxwUjH -->
## changelog
### {next} — AP13, a played city's islands: each island's bridge survey kept, and its seeds found once — 2026-12-06, ready, see docs/queue/AP13-notes.md
Jerus's slot 6 (19.1 million people, 42 islands no bridge or port links) took 14-19 s a month, 86% of it the islands
notice's bridge surveys: the game kept one survey, so the twelve islands a crossing reaches evicted each other every month,
each survey read `World.idsNear` afresh for each of the city's 119,808 owned tiles, and the Build screens' quotes found
their island evicted (1.1-1.2 s a redraw after a month). Now `Game` keeps a survey per island under the one key (the
landmasses' version, the land's stamp, the `CityLand`, the harness's ground), all dropped when it moves, and `BridgeGround`
finds every landmass's seed tiles in one pass per ground. On the slot 6 copy beside other builders: a month 27 s -> 1.4 s,
the first 102 s -> 23 s, the 42 islands cold 83 s -> 4.2 s, the Build pages after a month 1,959 and 1,910 ms -> 158 and
28 ms. Not one figure moves: the copy stepped six months saves the same but for its time, the 4,000-month trace's md5s are
the same. `BridgeCheck` 8; each raise red by mutation.
## queued
| AP14 | The first month after loading a played city (AP13's measurement, slot 6): with the surveys kept it is 23 s on the laptop, about 70% `Game.reconcileMap` laying the map's runs again (`CityMap.reconcile` -> `layRuns` -> `CityRuns.layHighways` -> `CityMap$MapPieces`), once after a load. Find why a loaded map lays every run again, under AP13's bounds (not one figure, nor the map's bytes, moves) | docs/queue/AP13-notes.md, section 8 |
