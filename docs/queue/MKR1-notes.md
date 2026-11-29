# MKR1 — Markets' clearing takes the whole bid when covered: notes

Built by Claude (MKR1, headless, started by the orchestrator) on batch/MKR1, cut
from origin/main d25256ea6 (0.9.226, ASH2). The brief is MKR1's row in
`QUEUE.md`; the finding is R1g's second dry run
(`docs/queue/R1g-notes.md`, "The second dry run", cbs-gate-R1g-PcIeOrFf).

## 1. What was found

`Markets.clear()` gave each buyer its share of the month's local fill as
`x * fill / bid`, at four lines: the sector's take from the makers (364), the
city's take (384), the sector's import line (401: `got`, the shortfall
`bids[j] - got` booked as a WORLD trade, the row's `imported`) and the city's
(410). When the offers cover the bids, `fill == bid` and the share should be
`x`; in doubles `x * bid / bid` rounds a step either way in about one bid in
twelve (measured on 100,000 random bids in each of four ranges from 1e-3 to
1e9: 3.9-4.5% low, 4.0-4.6% high). A step low was bought from the world; a step
high was taken from the makers past the bid. RefineryCheck's 600-house town met
the low case at m18 on R1g's path: 9.09e-13 barrels (2^-40, the ulp of a bid
between 4,096 and 8,192 barrels) imported against "imported == 0".

## 2. What changed

- `Markets.share(asked, fill, bid)`, private: the whole bid, exactly, when
  `fill >= bid`; `asked * fill / bid` otherwise; 0 for no bid. Used at all
  four lines (364, 384, 401, 410), so a covered buyer's take is its bid and its
  import line books nothing. No epsilon and no clamp: the share is exact by
  construction. A short fill (`offered < bid`) computes what it did before, to
  the bit. The class javadoc's PRO RATA BOTH WAYS says so in one sentence.
- ★ **The takes too (364, 384), not only the two booking lines.** The same
  rounding bites at the takes: it is a take, not a booking, so it never bought
  from the world, but the take and the import line's `got` were one figure, the
  same expression. Mending only 401 and 410 would split them: a step low would
  be neither taken nor imported, the buyer a step short of its bid with nobody
  booking it (the step left in the maker's stock, shipped as unsold); a step
  high would still be taken past the bid. With both on `share()`, what is not
  filled at home is exactly what the world sells, and a covered buyer gets its
  bid. Conservation never depended on it either way: each trade is booked both
  sides.
- What still rounds, and is not this batch's: the split of one take among
  several makers, `units = take * offers[i] / offered`, rounds in the last
  digit, so a buyer may receive its bid give or take an ulp. Each unit is booked
  both sides (`trade()`), so the goods and the money are conserved, and nothing
  is booked to the world; mending it would need a remainder rule. Not queued:
  nothing is booked wrongly. MarketClearCheck bounds it at 4 ulps.
- The draws (`Markets.draw()`, `quote()`) were already exact: `local =
  min(units, held)`, the shortfall `units - local`, zero when the yard covers.
- ★ **RefineryCheck's dodge is taken out.** BA1 (`RefineryCheck.java:992-994`)
  held 1900's causes of death off in section 14 only so the town's m18 crude
  bid would not land on such a value; its comment said so. Without it, on the
  mend, RefineryCheck is green whole (12.4 min, 0 FAIL): section 14's fixture
  is met (the order within two years, at m17 here, a Small Cracking Unit, the
  refinery on its wells' crude, `runShare() == 1`, crude `imported == 0`), and
  every other assertion of the section holds. The check proves the same thing
  on the played city's path (1900's deaths on), so the hold went; a two-line
  comment says why. The RefineryCheck row of `docs/notes/known-reds.txt` that
  names MKR1 is not refiled by the ship file, so `tools/known-reds.sh` vetoes it
  and the merge drops it; every other row is left alone.

## 3. MarketClearCheck (new, in AllChecks after GroundInputCheck)

Built by a `slice` (Sonnet) to my design; reviewed as a stranger's diff (no
change needed). The fixture's city is a `Markets.CityTrader` of the harness's
own, which bids for THERMAL_COAL and records every trade it is handed; the
town's coal mine (no works, so its shed holds exactly what the harness sets)
is the maker, its stock set inside `cityBid()` once the whole bid is known (the
strike's `held` is read before; the offer after). Sections, from its header:

1. **The city's whole bid, alone** (410/384): x in [4096, 8192), an ulp of
   2^-40, found by stepping 0.37 from 4096.5 until `(x * x) / x < x`. The first
   is 5794.43 after 4,589 steps: below 4096 x sqrt(2) = 5792.6 no x rounds low
   (x * x stays under 2^25, its rounding error under half an ulp of x after the
   division). The market's bid is x to the bit, the maker offers 2x, and the
   city buys nothing from the world, the market imports nothing, to the bit.
   A family of 8 such x (5794.43 to 5817.74), each its own month: all filled
   at home, nothing imported.
2. **A sector's whole bid beside the city** (401/364): the Cement Plant's coal
   bid b = 3,350 (a Coal Power Plant takes no coal in the clearing; a cement
   demand struck before each clearing makes the kilns order), the city's bid
   c = 3 ulps of b so that `(b * B) / B < b` with B = b + c; the old line would
   have booked 4.547e-13 from the world. The sector imports nothing, the market
   nothing, the city nothing, to the bit.
3. **The partial fill stays pro rata**: the maker holding half of B; both
   buyers get offered / bid of their bids at home (1e-12), the rest from the
   world, the market's imports theirs, every unit bid received.
4. **The goods are conserved** in all 11 clearings: the maker's stock fell by
   what it sold and shipped; no buyer was given more than its bid (4 ulps).

On the mend: 34 OK, 0 FAIL, about 1.4 min. On the four old expressions
(restored by the slice, then `git checkout`): 5 FAIL, sections 1 and 2's import
lines (each old import 9.094947e-13 = 2^-40, RefineryCheck's residue) and the
family; sections 3 and 4 OK. So the harness is the finding.

PH1 (the rounding residue in `Unemployment.reconcile`): the fixture's
clearings do not run the month, so it did not meet it.

## 4. Checks

- `./batch-check.sh --fast`: green (compile, maps, Stale 0 firm, tree).
- `MarketClearCheck`: green, 34 OK. `RefineryCheck`: green, 0 FAIL, without
  BA1's hold.
- `sh tools/pick.sh origin/main HEAD`: ALL (272 harnesses; AllChecks changed,
  and Markets is read by the suite). Review line: "not needed - no money,
  saves or threading in the diff"; the orchestrator's stranger's review comes
  at the mends mail.
- Memory: committed % read before every JVM of mine (84.1; 85.7 when the slice
  started, briefed to wait at or below 85 before each of its JVMs;
  78.7, 82.8).

## 5. Still to come

The stranger's review; the 80-run ensemble on the gate box against
`docs/ensemble/0.9.226.md` (every clearing's last digits move); the dry run
(the pick is ALL) on the orchestrator's go.

## For the manual

Nothing a player reads changes: a market still shares a short local supply
pro rata, and the import line still buys the rest. If the page says how a
market fills orders, it may add that an order the city's makers can cover is
filled whole at home. Not this batch's: `docs/manual.*` is untouched.
