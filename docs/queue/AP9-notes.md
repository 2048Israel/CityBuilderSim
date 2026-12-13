# AP9 — the month at 50× in a large city

## What the two cities showed

★ The slot 9 copy of dojha now has 50,240,437 people in month 6680. AP8 measured
21,918,046 in month 4866. Its evidence folder was gone. The surviving save is format 66
and main starts at 68. We reproduced the refusal, kept the floor and used two pairs.

- For slot 9 we built the AP8 reader at 8d1ceae19 on scratch. The original AP8 profile put
  5.26% of FX samples under equipment pricing, 4.39% under boxing bond ids and 1.78% under
  the clearing's cell lookup. In that reader on the larger save, 659 of 768 samples
  (85.81%) reached BridgeSurvey, mostly through the month's island report. Main already
  has AP13. Investment took eight samples, equipment pricing one, the bond month two
  and moving households none. This pair can check the actual save, but cannot isolate a
  small speedup from changes in laptop load.
- For current play we used Pirgos, a scratch copy of slot 6 in format 68, 19,249,322 people
  in month 2494, starting on f60888074. This time 98.39% of 8,520 FX samples went through
  WorksValue.relief. The automatic builder repeatedly tried to assemble parcels on a copy
  of the land. Landmasses.offerSplit took 84.41%, including 75.40% under restoreOffers.
  Investment, posting the households' orders and following the people each took under 0.2%.
  At 21 to 33 seconds per month in the window the rehearsal was the first thing to fix.

We rebuilt the probes from AP8's notes. The evidence is in
`%TEMP%/cbs-AP9-evidence/runs`, with source and launchers in `target/ap9/measure` and
`target/ap9/hist`. Each process loaded a fresh scratch copy through GameFiles with APPDATA
and user.home on scratch, both data paths set, JDK 21 and a 4 GiB heap. The launchers check
the source copies' SHA-256 sums before and after. We timed 12 headless months after two
warm months. The 1536 × 960 offscreen window also warmed for two months and ran Build
then Land on rung 8 for five seconds each or until the month returned. We kept those two
screens for comparison because a single month could exceed one second. The FX sample
counts are inclusive and overlap. A percentile over two or three frames describes the stall
in that run and has little power to predict another frame.

## The automatic builder's land rehearsal

★ Keep the private books that SPD1-L's review required. CityLand.copy() replays the centre
rectangles and holdings in order. At that instant it has exactly the original grid's owners.
For each listed offer the same test as offerSplit looks up the clipped rectangle and relief
rule, checks the original land, grid, world, home and links, and rejects a fill inside the
rectangle since measurement. A valid count transfers with the copy's grid and fill mark.
The live office cannot retain a simulated grid or lose a split to a simulated offer.
Draft workers still do their own measurements. This takes one lookup per listed offer.

LandmassCheck warmed a real island offer. The rehearsal hit it, restored the same price and
split, and left the original grid, books and next live hit alone. An overlapping purchase on
the copy, a grid replacement on the same land with the same fill count, and a new island
link each gave the bare answer down to the raw bits. On review we checked that LandParcel.same
includes the existing offer-row check and also compares relief and sellers. The named check
passed. The focused fixture passed both normally and with verifyKept. Omitting the transfer
or rebinding lost the hit. Removing the grid, rectangle-fill and link tests one at a time
failed their respective checks. Corrupting a transferred dry count produced one mismatch
under verifyKept. These changes ran on separate copies (`target/ap9/ground/mutations.log`).

On e789a6afd alone, the two window months took 9.670 and 5.152 seconds and the entire
month-2498 money readout matched main. In this recording 1,829 of 1,948 samples were under
LandMarket.measure on the new offers that a simulated purchase lists.

## The investor's equipment

★ Hold the equipment choice and new unit by template identity for one reading. The bank
branch, each sector's plan and fitting comparison together, and the petrol stations each
have their own scope. The scope closes before any staffing or ground note and before
consider can finance or place an order. Nothing has to predict which price, wage, discovery,
tax, cash balance or borrowing term the next sector will see. The lab decision and its
writes remain outside. A default founding opens no scope. The holder belongs to one game
on one thread, shares a nested reading and closes on an exception. Standing and licence
calculations still price the states they were given. In a Build suggestion the existing
read scope now also shares the pieces between the quote and the proposed unit.

On review we added a check on Game.runPrivateInvestment itself to catch the case where a
holder works but the investor never opens it. NewUnitCheck reused its vehicle works and
default town. A cost and profit quote gave the bare bits with five equipment pricings instead
of ten. Moving the machinery price let the robot in, then moving it back after an exceptional
exit kept the robot out. The actual investment pass had three repeat reads among 15 proposals
and made 62 pricings against 122 with the scopes disabled. An instrumented copy warmed 27
decisions and checked 28 fresh choices around writes, including the bank, stations and
sector decisions. Suppressing the bank or station close left a stale robot choice. Suppressing
the sector close held a proposal into the staffing and ground notes. Separate mutations
broke sharing, game or thread isolation, nesting, standing, licence pricing, exceptional
release and the real investment pass. All were detected and removed. Logs are under
`target/ap9/fit`. NewUnitCheck, EquipmentCheck, FitoutCheck, FittingCheck and BuildAdviceCheck
including the AP7 warrant probe passed on the box.

## Bonds that follow the household

★ OBK1 already replaced the TreeMap in Household.bondFace in 0.9.265. BondFaces reads an
unboxed id in sorted arrays and still walks in ascending id order. We left the migration
walk, bond storage and all its sums as they shipped.

★ Resolve the whole participant name directly on the attached HouseholdBalance. Its cells
are permanent. Shape, tier, adult stage and the retired cell's former tier are fixed when
built. A census or a load changes the contents of those cells. Attaching a different city
selects its index. We changed the first draft on review to build all names and the index
when the cells are constructed, so a reload and a game that has already traded have the
same fields. SaveFileCheck's whole-game comparison and the bare cellByKey are unchanged.
Capacity and settlement still read the current budget, savings and face on every ask.

BondCheck 9b and 9c compared the full names of all 141 cells with the old lookup, including
separate equal strings, a save and reload and each played census. The eager comparison market
used the former substring lookup. A resting order went through detachment, a change of city,
an empty then funded buyer and a seller whose face fell after posting. Only the new city's
cell paid and received the exact amounts. Restoring lazy construction, rebuilding names
on each ask, keying by identity, keeping the old city through detach or reattachment, or
holding the cash or face each failed a separate scratch mutation. BondCheck, BondFacesCheck,
OrderBookCheck, SaveFileCheck and NewGameCheck passed.

The isolated lookup probe in `target/ap9/cell` alternated five rounds each of 3,384,000
lookups after warm-up, half on separate equal strings. Median time went from 81.98 to
13.17 ns. Allocated bytes per lookup fell from 68.09 to zero. This measures the lookup alone.

## The paired measurements

### Slot 9, AP8 reader

We applied just the six production files' investment and participant-name hunks to the
old reader on scratch (`target/ap9/hist/after.diff`). Both sides retain AP8's TreeMap
and bridge search. This isolates the two AP9 changes that were possible on that reader.
We made a fresh back-to-back pair, `ap8-control-paired` then `ap8-ap9-after`.

| Slot 9 | AP8 | With the two changes |
|---|---:|---:|
| Headless wall mean / median / max, ms | 1,629 / 1,595 / 1,774 | 1,681 / 1,645 / 1,947 |
| Main thread mean CPU, ms | 1,557 | 1,579 |
| Build months/s and frame p50 / p95, ms | 0.932 and 7 / 1,054 | 1.086 and 6 / 1,039 |
| Land months/s and frame p50 / p95, ms | 1.442 and 682 / 725 | 1.594 and 607 / 688 |

The window rates rose but the window covered different months. Headless wall time rose
3.2% and thread CPU rose 1.4%. We claim no overall improvement on this historical pair.
BridgeSurvey took 88.0% and 86.1% of FX samples. Private investment took 0.93% and 0.70%.
Neither stack recording lost depth. Population, cash, GDP, exchange rate, household
holdings and every audit pool matched at load and after every month through 6694
(`trace.txt`, empty `trace.diff`). The original copies' hashes held.

### Slot 6, current game

We ran f60888074 and 10b2c541b back to back. The raw logs are in
`{main,final}-paired-{headless,ui}`. All the headless fields above agreed to the bit at
load and through 14 months to month 2508 and 19,162,723 people. See the two identical
files in `paired-headless-comparison`. All six source file hashes held.

| Slot 6 | Main | AP9 |
|---|---:|---:|
| Headless wall mean / median / max, ms | 23,683 / 23,737 / 25,540 | 5,910 / 5,901 / 6,340 |
| Main thread mean CPU, ms | 22,042 | 5,553 |
| Whole process mean CPU, ms | 24,965 | 7,919 |
| Build months/s and frame p50 / p95, ms | 0.0342 and 14,611 / 29,093 | 0.1312 and 17 / 7,586 |
| Land months/s and frame p50 / p95, ms | 0.0453 and 32 / 21,987 | 0.1774 and 8 / 6,526 |

The headless mean fell 75%. The Build window ran one month on each, Land one on main
and two on AP9. Even after the gain both are far below 10 months/s and well over the
frame budgets. In 7,722 and 2,119 complete FX stacks, WorksValue.relief took 98.36% and
93.72%. The first run spent 75.23% restoring offers. With that work mostly gone, 92.69%
was under listMissing, including 65.22% under readGround. New offers on the simulated
land still require measurements. Reusing live counts for changed ground would give a
wrong answer. No frame or month limit changed.

## Final checks on 10b2c541b

The fast build compiled, regenerated the maps with a clean tree and reported 0 firm and
262 soft Stale findings. All 14 named harnesses passed on the box, exit 0.

- NewUnitCheck passed all 94 assertions. EquipmentCheck, FitoutCheck, FittingCheck and
  HeldQuotesCheck passed. BuildAdviceCheck's AP7 probe compared 7,710 answers from three
  automatic builder passes with zero differences. Its school search asked ten times and
  the valuation 106 times, each reading the warrant once.
- BondCheck 9b retained its raw-bit twins. In 9c all 1,740 rests in known order and 430
  after loading matched their walks. BondFacesCheck and OrderBookCheck passed.
- LandmassCheck and LandCheck passed. AutoBuildCheck passed with one observation. The
  fixture ordered no sea terminal, so the conditional payback check did not run.
- SaveFileCheck and NewGameCheck passed with their comparisons intact. No save change.

The default LongPlaytest on f60888074 and 10b2c541b passed in 1,126 and 1,075 seconds on
the laptop. Both reached month 2405 with 3,805,288 people. All eight raw files were
byte-identical (`target/ap9/trace/summary.txt`). The trace rule therefore calls for no
80-city run.

```
4ac380e2307d84ffb4bda2c80353822e *ap9-bank.csv
47ab72c755016fd5fe04a33582421263 *ap9-bonds.csv
f3248fb019b1ea6c1baf0d8b66380035 *ap9-borrow.csv
16450fa5738ce765c98d75ecbfddb19c *ap9-build.csv
3e7713cedd7e86f0064208610af1899b *ap9-house.csv
6d57c4911192c7d4f96df0d9eabc65e6 *ap9-labour.csv
4b5358808cdce58312b0c6ba5153f750 *ap9-month.csv
e0fc68b1800d516ef5940060572bf1a6 *ap9-pop.csv
```

## For the manual

No change to the rules, controls or saves. The automatic builder can reuse unchanged
ground measurements when it tries an order. Investors still see each preceding order
and bond trades still settle against the cash and holdings available at the trade.
