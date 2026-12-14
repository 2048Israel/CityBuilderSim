# HA1-CLOCK — the month that autosaves

## The clock we have to meet

SPD1 keeps SaveWriter.CLOCK_MS at 25 ms. The earlier proposal for a
margin in HA1 is withdrawn. SaveSlotCheck.clockCost starts from a played
city and extends its history through HistorySave.appendMonth to the full
6,000 months. It advances the test clock past the floor and times the
whole step that owes an autosave. It waits for the writer outside that
interval and checks that it wrote exactly one autosave for the right
month, including both warm-ups. The five measured steps set the median.
The other months provide context. They run at different calendar dates.

[GB2](GB2-notes.md) recorded 17.2 ms on the quiet box. The later
[UX23 controls](UX23/timing-controls.txt) measured 34.408 ms on main and
34.1655 ms on the branch, with plain months at 20.1 and 20.5 ms. Those
measurements held the save code fixed between the two trees. They do
not establish which part of a due month grew. We started from 657ebdf45
on 2026-12-13. The unchanged fast build passed with zero firm Stale
findings and 262 soft ones.

## Where the time went

★ We compared the same clock workload on the last green revision cited
by HA1 (3bf83d20e, 0.9.212) and on 657ebdf45 (0.9.331). The fixture
itself still grows the city for 180 months. On each revision a separate
driver used that revision's SaveSlotCheck helpers, extended 184 history
points to 6,000, made the synchronous comparison save, took 73 plain
steps and verified seven due writes in scratch. An instrumented copy
measured caller CPU and allocations. Both cities started the timed part
at month 185. They reached different populations, 6,205 and 3,037.
This locates the work that grew across those revisions. It cannot
attribute every difference to one merge.

| Median phase | 0.9.212 MiB | 0.9.331 MiB |
|---|---:|---:|
| Complete due step | 20.73 | 45.06 |
| Plain step | 12.54 | 34.84 |
| Plain demographics | 0.12 | 9.97 |
| Plain private investment | 3.49 | 8.76 |
| Plain home market | absent | 4.73 |
| January national solve | 0.48 | 0.48 |
| January city prices, fills and curves | 5.75 | 6.35 |
| Autosave preparation and handoff | 1.89 | 4.26 |

The shared laptop's median caller CPU grew from 94 to 156 ms for the
due step, from 47 to 94 for a plain one. Windows measured in 15.625 ms
ticks. Allocation helped distinguish smaller costs. Home positions
accounted for 1.46 MiB in the newer save, household bonds for 1.07 MiB
up from 0.25. The history file grew from 63.10 to 65.66 MB. The writer
copies that history after submission. Neither creating its token nor
taking the DataSave snapshot explained the growth. The six history
folds all fell on plain months.

All five measured saves fell in January, months 217, 229, 241, 253
and 265. Striking the world market took about 62.5 ms of caller CPU
in a January on the newer revision. About half was the national solve.
Rebuilding the city's prices and offers had acquired MA2's adjustment
of six manufactured goods to their input prices at the city's site.
It also built both sorted sides of a second market for each held good
just to read the nations' buyer prices. The ordinary months continued
to use the same year's answers.

The original logs and the scripts are in %TEMP%/cbs-HA1-CLOCK-evidence,
including historical-212, profile-3.log and base-2.log. The instrumented
and original 0.9.331 runs matched on all 21 SHA-256 comparisons. For
each of the seven writes the driver compared the raw map and history
and the save JSON with only the wall time savedAt normalized. We took
a fresh baseline on 534be608f after MSC1 shipped 0.9.332 (main332.log).
The version is itself a field in the save. The map and history digests
also matched across the two releases.

## Work we can omit every January

★ For the floor a buyer offers its cheapest delivered price less the
freight from the city. Every individual maker bounds that offer from
above. WorldMarket.Base.bandAt tries the maker that sets the city's
ceiling first. As soon as any maker rules out a better floor, the rest
of this buyer's quotes cannot change it. Buyers still compete in their
original order, strict ties included. Where the anchor takes only the
import ceiling, it needs no buyer scan at all.

★ After the city adjusts the six goods, world sales still need the
nations' buyer prices. We take the same minima in maker order. Only
the city's actual market needs the sorted sides and levels. The
national view no longer constructs and throws away a second set.

WorldMarketCheck passed on 1418e81aa. Its independent exhaustive scan
in 2025 on both files, with and without a berth, agreed bit for bit
on 240 floors and ceilings and 24,960 buyer prices. Another maker had
to rule out a buyer the first bound missed 679 times on the fixture
and 16,160 on the full file. Later buyers improved the floor 299 and
707 times. The full file moved a held price. A scratch comparison
also matched on 150,000 cases including empty sides, zeros, nonfinite
values and overflow. All 21 save comparisons matched main332 on this
change (band332.log).

The laptop measured 177.7 ms due and 106.2 plain on main, then 180.9
and 118.4. It gave no evidence of a wall time win on its own. A second
driver replayed the five years 1918–22 on the full file, Random seed
48213, the US stand-in without a berth. Over 480 solves the median
caller CPU was 48.7 ms. The national chain accounted for 30.1 ms,
deriving quantities and prices 3.4, and the city's offers 15.1.
Sparse pair traversals and the solver's exp and log dominated the
national work. See january under the same evidence directory.

★ We left the solver arithmetic alone. Reusing entries of its Gram
matrix and changing the order of access to the parents' prices showed
no speed gain. A different merge of level events saved 0.71 MiB a
January but showed no clear CPU gain either. Keeping both sorts and
the existing event sums avoids another proof of rounding and ties.

## The quiet box, first trials

On the reserved box between gates on December 13, SaveSlotCheck ran
alone with hard timing on 534be608f and three scratch trees based on
it. Each row includes 73 other steps, two warm-up saves and five timed
saves. All seven wrote the right month exactly once in each run. All
four rows failed the unchanged 25 ms clock, the only red.

| Trial | Due steps in ms | Median | Other months, median |
|---|---|---:|---:|
| Main | 34.7, 35.5, 34.5, 33.5, 37.2 | 34.7 | 19.4 |
| Buyer searches and national preparation | 24.7, 25.9, 27.2, 25.0, 27.1 | 25.9 | 20.5 |
| Plus housing match queue reuse | 25.3, 26.1, 25.0, 23.8, 26.0 | 25.3 | 20.1 |
| Plus copying bond positions directly in the housing quote | 24.5, 25.5, 25.4, 24.0, 26.3 | 25.4 | 19.8 |

The logs, exact diffs and timing records are under quiet-332 in the
evidence directory. The national trial had spread the chain over the
preceding eleven months, leaving every local price and curve to January.
Its seven saves also matched the laptop control on all 21 hashes.

★ Leave the housing and household code alone. JFR on the 80 steps
pointed to both of those recurring costs, but the two changes together
saved only another half millisecond on this sample. The larger spike
that remained was still in January. The city's part of the market
still needed its prices, levels and curves all at once.

## The year's prices

★ We keep the January strike in Game.strikeTheWorldMarket. No new
thread or save field. February through September each solve up to
one eighth of the goods for next year in WorldChain order, using
private prices, scales, pass counts, parent prices and solver scratch.
October derives demand and supply and applies the hold at the city.
November and December each build part of its offers and curves. A
different site or a new berth can still change what January publishes.
The screen retains the current year's immutable curves until publication
of the whole new array. The reported solve time includes preparation used.

The same solver serves the original call, a partial result and a complete
one. These are its boundaries.

- A market has one Base and Nations for life. The national work needs
  the path, seed, target year, current year and exact warm prices and
  scales. The two writers of that start are solveYear and a successful
  restore. Both discard pending work before changing the start. A
  refused restore or a solve of this same year changes nothing.
- Nations appends years. Its synchronized hasYear lets preparation read
  only years already worked out. If a year is missing, preparation
  waits. The fixture's path already extends through 2100. The private
  solver leaves the shared cache and its eviction order alone. If it
  encounters a diagnostic it gives up so the original call can report
  it and count the guard at the original time.
- At the strike, the existing cache still has first call. Otherwise
  the solve key and growth must match. We finish any remaining goods
  there. The city's view is usable only if complete, on the very same
  freight legs and with the same chain setting. setSite, setStandIn
  and a change of berth replace the legs. A local change leaves the
  national answer usable. The city then prices the goods afresh.
- Loading a city without the preparation takes the ordinary synchronous
  path for any missing work. A save still contains only the live year
  and its figures. No save format, interval, writer, timing test,
  accounting rule or clock limit changed.

## What the check caused

WorldMarketCheck compares separate fresh and prepared solves, clearing
the shared cache for a fresh result. It checks the live year, prices,
scales, sweeps, bands, each nation's mill and buyer prices, and both
sides of allocations. It observes actual array identity at adoption.
A no-op preparation could agree on all the figures and still fail this
proof. A skipped November, an absent future year, a partial solve,
a cache hit, a different year, a refused restore and replacement of
the same year's start are all covered.

★ Each site, stand-in, berth and hold change starts from Rotterdam
without a berth, holding the chain. Reusing the previous case's site
left two cases unable to prove the band moved. Each now changes one
input between the two halves of the fill and again separately after
completion. All eight matched the fresh solve on each file. In scratch,
discarding the national prices failed both partial and full adoption.
Discarding the city curves failed full adoption. Removing the legs guard
failed six of the eight cases. Removing the hold guard failed two.
The mutations were removed. See adoption in the evidence directory.

## Quiet box result

The second reservation ran hard SaveSlotCheck twice, again alone.
Both diffs match 534be608f to 4c11ea35b under src. The history was
65.7 MB, and each run again wrote all seven saves at their proper dates.

| Trial | Due steps in ms | Median | Other months, median |
|---|---|---:|---:|
| Complete preparation | 20.3, 20.9, 21.3, 20.5, 21.3 | 20.9 | 20.5 |
| Repeat | 20.3, 21.3, 20.7, 20.0, 21.7 | 20.7 | 20.5 |

The due median fell about 40% from 34.7 ms. The other months rose
from 19.4 to 20.5 ms on these runs. This measures the spike. The
gate measures the whole playthrough's monthly cost. Both timing.tsv
rows say OK against 25 ms, at 20.9132 and 20.7295. The ship file
retires FS3's exemption for this line. See quiet-332/city332 and
quiet-332/repeat332. All 21 hashes of the laptop run (city332.log)
matched main332, including the map, full state and history across
each of these January strikes with only savedAt normalized.

## Checks and review

- Both fast builds passed. After merging TXS1-T at 48d39877b the
  generated maps, month order, dials and harness labels are current.
  Stale found zero firm issues and 262 soft ones. The only whitespace
  findings are the generator's two-space Markdown breaks on lines
  renumbered in month-order.md. The later WRD1-A merge is records only.
- WorldMarketCheck, WorldMoneysCheck, NationsCheck and LandNationsCheck
  passed together on the box. SaveFileCheck and ReadPathCheck passed
  on the merged tree. SaveSlotCheck passed twice under hard timing.
- LongPlaytest on Windows passed at 4c11ea35b through month 2,405 with
  3,805,288 people. All eight raw traces matched by byte comparison and
  MD5. The control was the retained MSC1 run on 92a7b3d5d. Its only
  source difference from 534be608f was the published version string.
  The later TXS1-T merge touched the version, the interface and its
  checks. The complete Java diff against c66a9cade still matches the
  timed diff byte for byte. With no trace movement there was no ensemble.
  See trace/comparison.tsv under %TEMP%/cbs-HA1-CLOCK-evidence.

| Trace | MD5 on both sides |
|---|---|
| bank | 4ac380e2307d84ffb4bda2c80353822e |
| bonds | 47ab72c755016fd5fe04a33582421263 |
| borrow | f3248fb019b1ea6c1baf0d8b66380035 |
| build | 16450fa5738ce765c98d75ecbfddb19c |
| house | 3e7713cedd7e86f0064208610af1899b |
| labour | 6d57c4911192c7d4f96df0d9eabc65e6 |
| month | 4b5358808cdce58312b0c6ba5153f750 |
| pop | e0fc68b1800d516ef5940060572bf1a6 |

The pick is ALL 324 because Game has 275 readers. Review is needed
for synchronization in Nations.hasYear and the shared solve-cache
lookup. Neither monitor is held while acquiring the other.

During a helper's trace preflight a search lost its shell quoting and
ran java with batch-check.sh as a class and Maven without a goal.
Neither startup had a memory sample or PID record. Both exited
without a test. The next guarded reading was 78.6%. The actual trace
used guarded launches and recorded PIDs. The trace checkout was removed.
A local policy blocked removing the separate timing clone under
%TEMP%/spd1l-scratchpad/ha1-box-1797216100. Its evidence is also in
quiet-332.

## For the manual

No change to the autosave interval, the saved city, or when world
prices change. The game does some of January's calculations earlier
in the year. A city opened late in the year may still need to do more
of that work in January.
