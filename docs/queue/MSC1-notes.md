# MSC1 — writing and reading the compressed map

## What failed on main

On 2026-12-13 we ran MapCheck alone with hard timings on the reserved
gate box. This was 4e5031e36, the AP14 release. Both native map copies
failed the 500 ms check. The 500,000 byte cap and both round trips passed.

| Population | Districts | Log records | Write ms | Read ms |
|---|---:|---:|---:|---:|
| 5 billion | 14,901 | 740,145 | 385 | 547 |
| 10 billion | 29,601 | 1,470,616 | 589 | 921 |

These are elapsed times for the compressed bytes in memory. The read
includes looking up the stamp in the compressed sidecar. In both cases
the map read back the same and wrote the same bytes again. Both failures
had the same label. The 10-billion write failure short-circuited the call
to record the 921 ms read, so the TSV held only three observations. The
console recorded all four. See target/msc1/hard-main.

## Independent readings

★ MapCheck now asks Timing.within and prints a verdict for each direction
at each size. No work moved across a stopwatch. With just the labels and
checks changed at 3c761ecd7, a second quiet hard run recorded all four
figures in timing.tsv. The 5-billion copy took 378.211 ms to write and
529.074 ms to read. At 10 billion both checks failed, with the write at
574.305 ms and the read at 929.621 ms. See target/msc1/hard-labels.

## Where the time went

We used MapCheck.Squares and its original copy factors in a separate driver.
We kept the original classes, then measured phases on a scratch copy. The
measurements include the second inflation in the read. The table gives
thread CPU on the shared laptop and bytes allocated by that thread at
10 billion. These are for attribution. The box judges elapsed time.
See %TEMP%/cbs-MSC1-evidence/phases.tsv, round 1, and detail.tsv for the
breakdown inside site history.

| Phase | CPU ms | Allocated MB |
|---|---:|---:|
| Write, total | 2,578 | 866 |
| District headers, slots and counts | 359 | 67 |
| Journals including site history | 1,656 | 770 |
| Stamp | 78 | under 1 |
| Deflate | 313 | 1 |
| Read including stampIn, total | 3,750 | 3,408 |
| Both inflations | 141 | 111 |
| District headers, slots and counts | 281 | 39 |
| Wall journals | 297 | 1,957 |
| Final reconstruction and validation | 2,625 | 1,245 |

The wall journals contained no records. Reading them still allocated
29,601 arrays of 66,049 booleans each. The site journals were all compact
records of sites first mined in a single month, 2,144 at 5 billion and
3,736 at 10 billion. To compare or reconstruct those records the old
code made a full site mask for each district, also looking in all eight
neighbours. On the larger map this took 28,506 walks on write and 33,204
on read for the same 10,969 distinct source districts. Placing the works
themselves accounted for just 141 ms of CPU in the detailed read. The
check against the current sites took 2,906 ms.

## What changed and why

★ For a compact history, the only plots the codec asks about are those
that are mined now. CityMap.SidecarMasks remembers each source district's
worked boxes for one write or one read. A new pass has no previous entries.
We still place claims before drawing, include all eight neighbours, clip
each box to the district and let a mine win an overlap. We reviewed the
merge across a border. A box listed with this district has its centre
here. A winning centre in the next district suppresses the local listing.
So a source without any runs cannot supply a worked box. When a source
has runs, we use the original site merger before filtering. A field may
still affect which box wins. The full mask continues to serve explicit
transitions and overrides. Each compact comparison consumes the cleared
scratch mask immediately and still checks every mined plot in order.

★ The wall journal needs a transition check only when an event exists.
The first such district allocates the array. Each later one clears it
before checking from an empty history. Dates, plots and state changes
are checked as before. This and the site change alone left the 10-billion
read at 505.868 ms, still red.

★ The profile also showed the cost of writing and reading each building
count separately. We transfer the counts in a reusable big-endian block
per district, read exactly the saved prefix and add it to the map totals.
On review we kept the old loop's treatment of a negative length as zero
counts, the upper bound against the actual types and the check of used
space. The reader allocates each compact history at the count it already
bounded to a district. It still checks the number and hash against the
reconstructed plots. There was no need to change deflation, either
inflation, the stamp, the save format or the oldest readable version.
Map format 16 and game format 68 stand. No conversion is needed.

## Quiet MapCheck

For each run we checked the box was free, reserved it for MSC1, checked
again, ran MapCheck alone with hard timing and released the reservation.
The figures below are elapsed milliseconds from timing.tsv. The unchanged
limits are 500 ms in each direction and 500,000 bytes compressed.

| Code tested | 5B write | 5B read | 10B write | 10B read |
|---|---:|---:|---:|---:|
| Separate labels only | 378.211 | 529.074 | 574.305 | 929.621 |
| Mined boxes and wall scratch | 257.322 | 328.725 | 388.683 | 505.868 |
| Plus count blocks and sized journals | 231.856 | 348.892 | 326.091 | 419.648 |
| Same code with both additional fixtures | 216.198 | 317.772 | 344.877 | 402.135 |

The last two runs passed the whole harness. The original map copies,
record counts, stamps, round trips and rewrites are all still checked.
The console's 11.21 and 22.26 MB figures count the fixed district fields.
The complete uncompressed files including journals are 14,000,528 and
27,703,471 bytes. On the laptop the 10-billion writer allocated 269 MB
down from 867 MB and the reader including stampIn allocated 494 MB down
from 3,409 MB (baseline.tsv and candidate.tsv, round 1).

## Exactness

The scratch driver rebuilt both native cities on main and on 6332757a4.
We compared all eight files with cmp, the inflated and compressed bytes
at both sizes in format 16 and the format 8 comparison without the log.
All matched. Both stamps matched. The current compressed files have these
SHA-256 digests.

| Population | Bytes | SHA-256 |
|---|---:|---|
| 5 billion | 263,930 | 321b2c63dd405d0a0c41dff6606de1ee90ec352d4742e06e09179a4894ef550e |
| 10 billion | 472,924 | 21f17cbf635388317dfd861c68429dada4667f53498744e1947adfe5dd2caa85 |

★ We kept a direct comparison in MapCheck. The coast fixture finds a real
mine extending into another district where no local mine covers the
witness plot. We check the two full masks differ and compare every plot
with the compact pass on the source, its neighbour and the source again.
There were zero differences. The helper is package-visible for that test.
The wall fixture now also keeps the same local plot in a second district
and verifies each history after loading. Review caught a call to a
three-argument assertion that MapCheck does not have. We moved the count
into the label before running the fixtures.

We also instrumented a scratch copy of 692887f45 to compare with the
full mask on every compact call in both native cities. Each write, read
and rewrite took 2,144 masks at 5 billion and 3,736 at 10 billion.
All 1,156,055,040 plot comparisons agreed. In the same passes, a second
buffer that ignored neighbours differed on 593,202 plots. A third that
retained marks across districts differed on 1,098,699,121. Neither
negative control supplied the codec. Both maps still round-tripped and
all eight digests matched. See differential/native.tsv in the evidence.

## Final checks

- Merged f53e0174f, a parking-list edit, after AP14. The production code
  is 6332757a4 plus package visibility for the test at 92a7b3d5d.
  The fast build compiled, regenerated the six indexes and reported zero
  firm Stale findings and 262 soft ones. The pick then regenerated them
  with no further change.
- The pick listed 33 of 324. AllChecks also matches substrings, so the
  box ran 40 in 406 seconds. Exit 3 was
  main's PowerPlanCheck 9 alone, the BTL1 delivery obligation at 73 months
  against 40, already in gate.txt. SaveFileCheck, ReadPathCheck, MapCheck
  and LongPlaytest passed. PriceLevelCheck made four observations.
- With other checks running there were 20 starts held for CPU. The pick's
  soft readings for 5 billion were 404 and 675 ms, and for 10 billion 546
  and 1,043 ms. The last three exceeded 500 ms. The fourth soft line was
  MapCheck's 5-billion screen work at 25.678 ms against 19. The quiet hard
  runs above judge the clocks. Neither test uses a new limit.
- We ran the default LongPlaytest separately on Windows on 92a7b3d5d.
  It passed at month 2,405 with 3,805,288 people. Its eight raw CSVs
  (bank, bonds, borrow, build, house, labour, month and pop) each matched
  the AP14 trace at 318332e33 by MD5 and by cmp. Only GameVersion changed
  in source between that baseline and f53e0174f. The unchanged trace
  requires no 80-city ensemble.
- The pick gives simulation scope and a whole-suite gate. Its automatic
  review line is clear. We flagged the sidecar reader to the orchestrator
  for review under the load-path rule anyway. The two MSC1 entries are
  vetoed by the judge and retire at merge. There are no new exceptions
  or queue rows and no call for Jerus.

The evidence is in %TEMP%/cbs-MSC1-evidence. The box directory contains
the reserved runs and the pick, trace/comparison.tsv records the eight
pairs, and baseline and candidate contain the actual sidecars.

## For the manual

Saving and loading a large city's map takes less time. The files and the
steps a player follows are unchanged. No manual change is needed.
