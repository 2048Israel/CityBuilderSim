# AP4 — measure the districts affected by an island link

## Result on the archived slot 9

The three changes of the linked set took 34 district measurements in all, down from 463.
The table times the whole CityMap.landmassPicture call and, within it, the time spent in
measure. In AP2's log 624, 1630 and 2801 are landmass ids. The first two joined together.
AP2 estimated about 1.7 seconds for the pass by profiling. These are fresh stopwatch readings.

| Month | Newly linked ids | Districts before → after | Picture, ms before → after | Inside measure, ms before → after |
|---|---|---:|---:|---:|
| 1135 | 624, 1630 | 153 → 20 | 4,515 → 500 | 4,511 → 455 |
| 1139 | 2801 | 155 → 3 | 5,462 → 73 | 5,458 → 60 |
| 1143 | 657, 1155 | 155 → 11 | 3,636 → 258 | 3,633 → 231 |

★ For the format-61 save we used AP2's copy of 22 November with its own reader, tag
0.9.189 plus AP2, on scratch. The second run adds only the AP4 CityMap hunks from
8d1f2be01. They applied without fuzz. Neither the save floor nor the archived files
changed. The three save file hashes matched. The map began with 151 districts and
17,279,459 residents in month 1130. After two warm months we timed 12 through month
1144 and 18,673,830 residents. The laptop ran other months about 12% faster at the
median in the second run. The district counts isolate the work saved despite that
change in load.

## Which ground the picture changes

★ Use the same test as the island mask on both pictures. With no picture every plot is
eligible. With a picture that is true of id zero, home and the linked ids. For each tile
with owned ground, World.idsNear gives the possible landmass ids. Only a tile with a
possible change needs its exact plot ids. On a partly owned tile we also check ownership.
The first owned plot whose eligibility differs is enough to remeasure its district. A
district can straddle islands. Its centre alone cannot tell us which plots changed.

This comparison keeps no extra index. It shares two work arrays across the pass and calls
the original measure for a district it selects. Site squares come from the land's fields.
Whether a field's centre is linked is checked separately when the site index is built.
The old pass also renewed the district versions used by the pieces and neighbouring site
lists. We kept that step for every district, in the same order. The site index is dropped
at the change and rebuilt after land catches up. Sorting, run invalidation and the pyramid
keep their old order.

★ Match the original even between the picture and syncLand. A purchase the map has yet
to see can reach an existing district off the changed islands. Check those rectangles
with the same exclusive upper bounds as syncLand. A newly owned district previously
present only for a site can also need its first measurement. A restated centre or a
shorter list of purchases retains the full pass. The original equal-stamp fast path
still accepts a change of terminal counts alone.

## The first difference and its check

The first comparison included the presence of the per-tile arrays. Its hashes differed
from 1135 on. A sidecar loads district totals and leaves the tile arrays for first use.
The full pass filled every array. AP4 kept 132 districts cold at 1135 and 1139, and
126 at 1143 and 1144. These are precisely the values that a cold read needs to prove.

On a second pair the probe asked tileFreeOf for every cold measurement outside the
timed calls and compared the resulting free and inner counts, site keys and both
site counts. It restored the prior array references so checking one transition could
not warm the next. At each of those four checkpoints the tile data matched. At all
15 snapshots, including load, the district totals, site index and tallies, runs and
journals, population and raw money matched. So did the 880 normalized log lines and
the final 76,411-byte sidecar.

The evidence is under `target/ap4/slot9` in cl-AP4. The first comparison is in
`before` and `after`, the fresh pair in `logical-before` and `logical-after`,
the reader patch in `overlay/backport.patch` and the follow-up probe in `logical-probe`.
The paired SHA-256 sums were identical.

```
3a374f04643265c4149ece111508d9011c881d082b260eb7a757827fbee616b6  model.tsv
e35579755bac1932170833dac7ceeda99df002289ba0b6d306c2830699bcd8ca  game.trace
e454b4229ec2878f93e9dbb8e008ba37e5271a193b9322517624cd79bde2df7f  map sidecar at 1144
```

## Proof against the full pass

LandmassCheck gives the same transition to the map and a twin read from its sidecar.
The twin takes the original full measurement loop. The check warms both maps first.
It checks the counts and tile arrays before reconcile can repair a miss, verifies the
affected districts got new measurements, and checks that an unaffected founding
district retained the same array. It compares all site locations in order, quantities
and tallies, the runs and the saved bytes. The island fixture lays both a highway
and a freight line so that a comparison of empty runs cannot pass for this case.

The checks cover a link, an unlink, clearing and restoring the picture, linking two
islands at once, and buying ground in the month of a link. In review we kept the
pending-purchase comparison on the city's own counts on all three maps, including
the canonical draw, and checked that it leaves the site index alone until reconcile.
The new home plot changed the count before reconcile. The later site comparison still
counts every site once. The two-island fixture changed both districts and retained
the founding district's measurement.

IslandLinkCheck, IslandNetCheck and LandmassCheck passed on the box. The focused
control passed in 8.457 s. Forcing the full pass failed the unaffected-district
assertion. Omitting changed districts or ignoring unlinks failed the comparison
before reconcile. Ignoring pending purchases missed the new home plot. All four
mutations were made on scratch copies and removed (`target/ap4/proof/mutations.log`).

## Default trace and checks

The AP4 production and test patches were unchanged when merged with MVF1. The default
LongPlaytest on c22a6f614 and aac7301ee both passed, in 1,177 and 1,198 seconds on
the laptop. Both reached month 2405 with 3,805,288 people. All eight raw CSVs were
byte-identical. The next main change, 2fa38540e, touched only the queue. No ensemble
is needed for an unchanged trace.

```
4ac380e2307d84ffb4bda2c80353822e *ap4-bank.csv
47ab72c755016fd5fe04a33582421263 *ap4-bonds.csv
f3248fb019b1ea6c1baf0d8b66380035 *ap4-borrow.csv
16450fa5738ce765c98d75ecbfddb19c *ap4-build.csv
3e7713cedd7e86f0064208610af1899b *ap4-house.csv
6d57c4911192c7d4f96df0d9eabc65e6 *ap4-labour.csv
4b5358808cdce58312b0c6ba5153f750 *ap4-month.csv
e0fc68b1800d516ef5940060572bf1a6 *ap4-pop.csv
```

We repeated the pair after AP9 shipped. The production and check changes relative
to main still had the same Git patch id. Main 24b995bce and AP4 b672a6801 returned
exit 0, both at 3,805,288 people in month 2405, with all eight files again identical
to each other and to the sums above. The laptop's yardstick took 10.00 and 18.87 ms
respectively, so the raw run times of 551 and 999 seconds reflect different loads.
A month took 16.13 and 15.96 yardsticks. The evidence is in `target/ap4/trace` and
`target/ap4/trace-after-ap9`. The merge of 06b7a4ac1 added queue records alone.

The fast build passed. We ran the other 26 picked names together on the box before
and again after merging AP9. The final run at 6e51e0264 included four companion
checks. Of the 30 checks, 27 passed and three had only registered failures, exit 3.
Stale found zero firm and 262 soft findings. The maps regenerated cleanly.

- PowerPlanCheck had the BTL1 delivery quote of 73 months against 40.
- KeptCheck had KAN1's two Lending scroll positions, panel and wide.
- CopperRefiningCheck saw no month with an order cut, the FS8 line.
- MapCheck recorded three soft timing misses. Its two large sidecar budgets and
  the 5B screen work budget still stand. Both map round trips were exact.
- LandmassCheck passed in 110.9 s. IslandLinkCheck and IslandNetCheck passed too.
  The run had no new red lines. See `target/ap4/post-ap9-named.log`.

## For the manual

Nothing changes in how a city links an island or builds on it. The map can keep
the ground counts for districts the link leaves alone. The save format is unchanged.
