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

### The first mend (08789acd2): the share

- `Markets.share(asked, fill, bid)`, private: the whole bid, exactly, when
  `fill >= bid`; `asked * fill / bid` otherwise; 0 for no bid. Used for both
  takes (the sectors' and the city's). No epsilon, no clamp.
- ★ **The takes too, not only the two import lines.** The take and the import
  line's `got` were one expression; mending only the import lines would have
  left a step low neither taken nor imported, and a step high still taken
  past the bid.
- The class javadoc's PRO RATA BOTH WAYS says so in one sentence.

### The review's mend (REV-MKR1 1, d9a870301): the receipts are the bookings

The stranger's review (Codex) found the share exact but the units delivered
not: each seller still gave `take * offer / offered`, so a lone seller offering
twice the bid gave `x * 2x / 2x`, the same quotient a step low, and the import
line, counting the share as got, booked nothing for the step. Mended:

- `Markets.handOver(asked, take, onOffer, offered, left)`, private: one
  buyer's take handed over by the sellers, in their order (the makers, then the
  city's release). Every seller but the one with most on offer gives its pro
  rata share; that one gives the rest; a seller gives no more than is left of
  its offer (`left`, lowered as it gives), and what the one with most cannot
  give, another with room gives. Every figure is rounded down to the bid's last
  digit (`Math.ulp(bid)`, `onDigit()`): then each share, each partial sum and
  the shortfall are whole numbers of that digit no greater than the bid, which
  a double holds exactly, so the units given sum to the take, and with the
  import to the bid, to the bit and in any order.
- ★ The seller with most on offer gives the rest because it has the most room.
  The grid, not Sterbenz's lemma, is what makes the rest exact, so any seller
  could; the largest is the one least likely to run out.
- The import line books `bid - given`, where `given` is the sum of the trades
  actually made: the reconciliation the review asked for. A covered buyer is
  given its bid and imports nothing; a short buyer's local and imported units
  are its bid exactly, the local share offered / bid of it within a digit.
- No seller gives past its offer: each piece is at most what is left, so
  `left` never goes below 0, and a maker offering its stock takes the same
  float steps in its shed (`takeFromStock`, once a trade), so the shed's floor
  of 0 never binds and no unit is made from nothing. The top-up's room,
  `left - units`, rounds to the nearest; a room rounded up past the real one is
  a digit too many, and one digit is taken off.
- What is still not exact, and why: where two sellers or more offer, to the
  last bit, just what is bid (fill == bid == offered), the bid's grid may leave
  no seller a digit to spare past its piece; then under a digit a seller is
  short and the world sells it. No fixture or played path is known to land
  there (RefineryCheck's town has one seller); the javadoc says so.
- The short fill's pieces moved by under a digit of the bid (the take is
  floored to the grid); its shares are offered / bid as before, within 1e-12.

### Not mended here: the draw's split (queued, MKR2)

★ `Markets.draw()` splits a draw among the makers by `local * stock / held`,
the same family: a lone maker gives `local * s / s`, a step either way, while
the `Draw` it returns says `local = min(units, held)`, and nothing books the
step (the slice that rebuilt the harness found it). Not mended in this batch:
`quote()` predicts the draw (`local = min(units, held)`: the builder's
estimate, `Game`'s `materialsFromPlant`), and putting the draw on the grid
means making the quote predict the grid, which is a review of its own.
`handOver()` is the shape. Queued as MKR2 in the ship file.

### RefineryCheck's dodge, taken out

★ BA1 (`RefineryCheck.java:992-994`) held 1900's causes of death off in
section 14 only so the town's m18 crude bid would not land on such a value;
its comment said so. Without it RefineryCheck is green whole on both mends
(section 14's order within two years, at m17, a Small Cracking Unit, the
refinery on its wells' crude, `runShare() == 1`, crude `imported == 0`, and
every other assertion of the section). The check proves the same thing on the
played city's path (1900's deaths on), so the hold went, and a two-line
comment says why. The reviewer agreed. The RefineryCheck row of
`docs/notes/known-reds.txt` that names MKR1 is not refiled by the ship file,
so `tools/known-reds.sh` vetoes it and the merge drops it; every other row is
left alone.

## 3. The money

What moves: each local trade's value, `units x price` (`Trade.value()`), is
booked by the seller (`bookSale`: its sales of the good at home, its local
sales) and by the buyer (`bookPurchase`: its purchases from that supplier and
of the good at home); an import's by the buyer (its imports, the good abroad)
or by the city (`cityBought`, the reserve's books). This batch moves each
piece's units by under a digit of the bid, so each trade's value by under a
digit times the price, and a covered buyer's import line, which could book a
step at the import price, books nothing. Over a month the city buys a few
steps less from the world and its makers sell a few steps more: the trace's
last digits.

What proves it is kept: one `Trade` object is booked by both sides, so a
seller's sale is the buyer's purchase by construction. MarketClearCheck
section 8 asserts, in every one of its 16 clearings, that each side's ledger
moved by the trades' values (to 1e-12: the ledgers are doubles summed across
goods) and the imports by the world's trades (plus the works' consumables, a
service bought abroad outside any market). The game's money audit
(LongPlaytest every month, and the ensemble's M1) proves the city's money
conserved through the strike that banks these ledgers.

The review line: the pick's rule reads money from the files a diff touches
(Bank, Bond, Fund, Debt, ...) and printed "not needed - no money, saves or
threading in the diff"; by the rule's intent this diff moves money, so the
line is **needed - money (Markets' clearing: the trades' quantities, their
values and the import bookings)**.

## 4. MarketClearCheck (new, in AllChecks after GroundInputCheck)

Built by two `slice`s (Sonnet) to my design, each reviewed as a stranger's
diff. The city is a `Markets.CityTrader` of the harness's own, which bids for
THERMAL_COAL (or releases it) and records every trade it is handed; the town's
coal mine (no works, so its shed holds what the harness sets) is the maker,
the Cement Plant the sector buyer (a Coal Power Plant takes no coal in the
clearing; a cement demand struck and its shed emptied before each clearing
make the kilns order). Every receipt is summed from the market's trades
(`GoodsMarket.getTrades()`) with `BigDecimal`, exactly, never to an ulp: the
first version's 4-ulp bounds and upper-bound-only conservation let the
review's step through (REV-MKR1 2).

1. The city's whole bid alone: x in [4096, 8192) (an ulp of 2^-40) with
   `(x * x) / x < x`, the first 5794.43 after 4,589 steps of 0.37 (below
   4096 x sqrt(2) none rounds low), and a family of 8; the city's trades sum to
   x exactly, nothing imported. 13 OK.
2. A sector's whole bid beside the city: b = 3,350, c = 3 ulps so that
   `(b * B) / B < b`; both given their bids exactly. 12 OK.
3. The partial fill pro rata: local / bid = offered / bid (1e-12), local plus
   imported = bid exactly. 9 OK.
4. The lone seller offering twice the bid (the review's case): x as in 1, with
   `x * 2x / 2x < x` asserted as the premise; the one trade is x. 14 OK.
5. Several sellers, the bid covered: the mine and the city's release, offers
   0.3719 and 1.9137 of the bid both ways round, chosen so the old pieces
   `bid * o / O` miss the bid; the two trades sum to it exactly. The scan finds
   one good with two maker sectors (COPPER: Copper Mining and Copper Refining)
   and no user apart from its makers, so the sellers are the mine and the
   release. 34 OK.
6. The city's release alone, R with `(b * R) / R < b`: the sector's receipts
   are b, all from the release, and citySold was handed exactly those. 18 OK.
7. A short fill with several sellers (0.6 of the bid): local plus imported is
   the bid exactly, each seller's share in proportion. 16 OK.
8. The books of every clearing: receipts exact, no seller past its offer, the
   market's local trades the buyers' receipts, the sellers' units the bids,
   the city handed what the market recorded, each side's money moved by the
   trades' values, the stock fell by what it sold and shipped. 14 OK.

On d9a870301's Markets: 130 OK, 0 FAIL, about 1.5 min. Red on the earlier
lines, each run by the slice with that version's `Markets.java` and then
restored: on 08789acd2 (the share alone) 20 FAIL, in sections 1, 2, 4, 5 (both
orders), 6, 7 and 8; on d25256ea6 (main's) 26 FAIL, the same and "imported
nothing" in 1, 2 and 4. Section 3 is green on all three: the short fill's
share was never the defect.

PH1 (the rounding residue in `Unemployment.reconcile`): the fixture's
clearings do not run the month, so it did not meet it.

## 5. Checks

- `./batch-check.sh --fast`: green (compile, maps, Stale 0 firm, tree).
- `MarketClearCheck`: green, 130 OK.
- `RefineryCheck`, without BA1's hold: green on 08789acd2 (12.4 min, 0 FAIL)
  and on d9a870301 (12.0 min, 0 FAIL).
- `sh tools/pick.sh origin/main HEAD`: ALL (272 harnesses).
- Memory: committed % read before every JVM of mine (84.1, 78.7, 82.8, 78.4,
  80.1); the slices were briefed to wait at or below 85 before each of theirs.

## 6. Still to come

The stranger's second look; the 80-run ensemble on the gate box against
`docs/ensemble/0.9.226.md` (every clearing's last digits move); the dry run
(the pick is ALL) on the orchestrator's go.

## For the manual

Nothing a player reads changes: a market still shares a short local supply
pro rata, and the import line still buys the rest. If the page says how a
market fills orders, it may add that an order the city's makers can cover is
filled whole at home. Not this batch's: `docs/manual.*` is untouched.
