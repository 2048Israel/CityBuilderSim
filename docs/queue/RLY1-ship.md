<!-- readiness: provisional -->
## changelog
### {next} — RLY1, the railway sidings' slowdown — 2026-12-17, ready, see docs/queue/RLY1-notes.md
Large cities with a railway run their months faster again. Each time the railway was laid, the map looked for a siding to every works the main line could not reach, plot by plot along hundreds of ways, and almost always found none; in a city of 3.4 million people that search took more than a fifth of the month (22%), and the map as a whole 29%.
The search now looks first where each way was blocked the last time, and walks a way again only where that plot has opened. The sidings laid are exactly the ones laid before, and the played city is the same to the byte.
In the long test city of three and a half million people the month costs 11% less (14.27 to 12.66 yardsticks), and the map's cost no longer grows faster than the city.

## pending

## queued

## known-reds

## cost
The month falls; nothing is added. On the box, LongPlaytest's default run on both trees back to back (main c98b6f1b9, then RLY1 e7f906399; the same city, 3,583,081 people at month 2405): months 2000 to 2400 from 14.27 to 12.66 yardsticks a month (-1.61, -11.3%), 85.5 to 70.4 ms of CPU a month (yardstick 5.99 and 5.56 ms). On the laptop (main 419189551 and cf7d1c637, its own city to 4,992,216 people, both runs traced alike): JFR on the model thread, Game.reconcileMap from 3,045 of 12,036 samples (25.3%) to 839 of 8,703 (9.6%), CityRuns.laySidings from 2,281 to 139; the map's CPU in months 2200 to 2300 from 187.0 to 24.4 ms a month, level with months 1900 to 2000 (32.2 ms) though the city grew x1.7 in people and x2.3 in buildings; the laptop's yardsticks 28.40 to 25.27, under different loads (the yardstick 19.14 and 11.33 ms), so the box's pair is the measure. Main's untraced laptop run, the changelog's figure: in months 2200 to 2300 the sidings 111.9 of a 510.9 ms month (21.9%), the map 146.3 ms (28.6%). The siding searches' answers are main's to the bit (a hash of all 3,075), and the default trace is byte-identical, so no ensemble.
