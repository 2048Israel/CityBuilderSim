<!-- readiness: provisional -->
## changelog
### {next} — RLY1, the railway sidings' slowdown — 2026-12-17, ready, see docs/queue/RLY1-notes.md
Large cities with a railway run their months faster again. Each time the railway was laid, the map looked for a siding to every works the main line could not reach, plot by plot along hundreds of ways, and almost always found none; in a city of three million people that search took over a quarter of the month.
The search now looks first where each way was blocked the last time, and walks a way again only where that plot has opened. The sidings laid are exactly the ones laid before, and the played city is the same to the byte.
In the long test city, the map's share of the month fell from 29% to 10% at three million people, and the map's cost no longer grows faster than the city.

## pending

## queued

## known-reds

## cost
The month falls; nothing is added. Measured on LongPlaytest's default city on the laptop (main 419189551 and cf7d1c637, the same city to 4,992,216 people at month 2405): JFR on the model thread over months 2000 to 2400, Game.reconcileMap from 2,403 of 10,313 samples (23.3%) to 839 of 8,703 (9.6%), CityRuns.laySidings from 1,743 to 139; its CPU in months 2200 to 2300 from 111.9 to 5.2 ms a month, and the map's from 146.3 to 24.4 ms, level with months 1900 to 2000 (32.2 ms) though the city grew x1.7 in people and x2.3 in buildings. The rest of the month is the same code on both trees. The siding searches' answers are main's to the bit (a hash of all 3,075), and the default trace is byte-identical, so no ensemble.
