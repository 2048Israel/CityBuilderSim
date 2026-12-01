# ARL1 - the test player's servicing test counts principal, and the 1900 city's unsettled fees (PB1)

Built by a headless Claude builder, 2026-11-30, branch `batch/ARL1`, PB1 first. Two parts: the test player borrows by
Ontario's Annual Repayment Limit (REV-FB11's row), and the households' own-line bounds are set again from the city the
gate plays (R1g's row). **No rule of the game's or the player's borrowing moved, and no save format.**

## 1. PB1: the cause, on both cities

**Main's account was right, and then stopped being so.** The row says the fees of cells too small to settle
(`HouseholdBalance.java:1274`) run at 524 and 239 ppm of what moved in the 1900 city's months 1-240 and 241-480, against
96 and 37 on today's, so the gate's playtest reads a mean month of 86 ppm against a bound of 30. That was the model
before RES3 (0.9.216, `0894946a7`, 2026-11-24), whose settlement skipped every cell under half a household
(`HouseholdBalance.EMPTY_CELL`). RES3 settles every cell that holds anybody. Kept gate logs of the 1900 city:

| the gate's 2,400 months, main | unsettled fees | income | rent |
|---|---|---|---|
| SD1's dry run (before RES3) | 16.7 ppm mean, 2,402 of 2,404 months | 2,980 ppm | 331 ppm |
| WM1's and ASH4-A's (0.9.235) | 0 of 2,404 months (4e-12 ppm) | 0 | 0 |

So PB1 was **already mended in the model, by RES3**. The cause it named is real, and a temporary probe (never committed)
measured on the final code what the old skip would leave unsettled:

| ppm of what moved, mean month: fees billed to cells under half a household | 1900 city | today's city | today's Rotterdam |
|---|---|---|---|
| m2-240 | **113.5** (3,136 billed heads on average) | **56.1** (7,515) | 139.2 (4,400) |
| m241-480 | 26.5 | 1.9 | 8.2 |
| m481-1200 | 18.2 | 0.02 | 0.5 |
| m1201-2400 | 0.15 | 1.2 (a single month, m1621, 1,443 ppm, the students' row) | 0.1 (to m1401) |

Two things make the 1900 city's:

- **The fees are a larger part of what moves.** 2.0% (m2-240) and 2.5% (m241-480) there against 0.6% and 1.1% on
  today's: fares 0.84% against 0.11% (no cars in 1900, so people ride), the home fuel (coal and lamp oil) 0.28% against
  nought, care 0.63% against 0.32%, tuition 0.28% against 0.12%.
- **The village stays a village.** In m241-480 the 1900 city has 4,469 billed heads and 60.5 cells under half a
  household holding 0.21% of the heads; today's has 78,205 heads and 27.0, holding 0.03%. By m481-1200 it is 0.14%
  against 0.0003%. A few thousand people in 130 cells cannot help it. The founding months are the peak on both (month 5,
  5,594 ppm; month 4, 2,277).

**Where MKR2 and OX2 come in:** MKR2 changes who is counted at the food sale and OX2 the arrivals' families, so each
changes how many households a cell holds. Neither changes the settlement, so the fee, income and rent lines stay nought
while a cell's part is charged to it; a small cell there shows only in `UnsettledShopping`, HL2's item 3 (shopping split
over cells that lost all their households), left to it.

**The mutation.** The old skip put back (one line, `c.households < EMPTY_CELL`) over 605 months of the 1900 city: income
2,280 ppm, rent 284, fees 57.1, shopping 91.9, all four `FAIL ... ran past its bound` under the new bounds.

## 2. The nine bounds

`LongPlaytest.OWN_BOUNDS`, the measurement beside each. ARL1's own runs of the 1900 city: the gate's 2,400 months on
0.9.235's code (the laptop) and on 0.9.239's, merged (the box, in the pick), and the nightly's 4,000 on 0.9.235's:

| line | gate's, 0.9.235 | gate's, 0.9.239 | nightly's, 0.9.235 | before | now |
|---|---|---|---|---|---|
| Unfunded | 4.49e-3 | 6.18e-3 (the laptop 5.24e-3) | 4.07e-3 | 9e-3 | 9e-3 (three times the larger is 2e-2: kept, **not widened**) |
| UnsettledIncome | 3.6e-17 | 3.3e-17 | 3.4e-17 | 5e-3 | 1e-7 |
| UnsettledRent | 0 | 0 | 0 | 5e-4 | 1e-7 |
| UnsettledFees | 4.9e-18 | 4.5e-18 | 5.2e-18 | 3e-5 | 1e-7 |
| UnsettledShopping | 1.75e-5 | 2.08e-5 (the laptop 2.18e-5) | 1.08e-5 | 7e-5 | 7e-5 |
| CensusStranded | 0 | 0 | 0 | 2e-7 | 1e-7 |
| CensusCreated | 0 | 0 | 0 | 7e-8 | 7e-8 (already the lower) |
| BondFaceOrphaned | 4.0e-17 | 5.2e-17 | 4.3e-17 | 1e-7 | 1e-7 |
| PublicWagesRestruck | 1.22e-4 | 8.01e-5 | 7.63e-5 | 4e-4 | 4e-4 |

Main's two other readings of the 1900 city fit too (WM1: shopping 20.9 ppm, wages 113, unfunded 3.82e3 ppm; ASH4-A: 18.4,
89.5, 4.47e3). Today's city at 2,400 months is inside every bound (unfunded 1.18e3 ppm, shopping 13.6, wages 120, the rest
under 1e-4). The rule is now "never past the bound that stood". ★ Unfunded has the least room (1.46 times its largest reading): if a
later path reads past 9e-3, take 2e-2, which is the rule without the hold. HL2, if it ships, deletes all nine.

## 3. ARL1: what was there

`canService(g, extra)` tested `(whole debt + extra) x the rate quoted for the next bond / 12` against 25% of the month's
tax: the interest only, and at the marginal quote, not what the book pays. FB11's Rotterdam (today's founding) paid 32-37%
of its tax in interest at m800-1200 and the test still lent.

Now: **a year of the book's own coupons and level principal, and the new bond's, within 25% of twelve months' tax**
(`yearOfService()`, `yearOfServiceOn()`, both in `LongPlaytest`). Ontario's Annual Repayment Limit (O. Reg. 403/02) is 25%
of own-source revenue less the annual principal and interest. A bullet is counted as the sinking fund a municipality pays
into (face over term), a serial as its slice, a note as its face within the year, a linked bond as its indexed principal.
The revenue is `getTaxIncome()` as main read it (taxes, fees, contributions and premiums; not land sales, the fund's
transfer or the central bank's remittance). `-Dplaytest.servicing=interest` keeps main's rule for paired runs.

Sources (ontario.ca refuses automated fetches, so these are search extracts): the regulation,
[O. Reg. 403/02](https://www.ontario.ca/laws/regulation/020403) (25% of own-source revenue, excluding grants from Ontario,
Canada and other municipalities), [The Nation's limit](https://www.nationmun.ca/media/file/f-19-2023-arl-updateen-accessible)
and [East Hawkesbury's](https://www.easthawkesbury.ca/media/gg2bqxep/arl2018-east-hawkesbury-tp.pdf) ("estimated
average annual principal and interest payable"). Not verified: the statute's treatment of sinking funds and balloons.

## 4. What it does: the first bond refused that main sold, and the end

★ A city's path forks at the first refusal, so one pair is a reading and not an effect. The two cities, on the laptop on
0.9.235 (`main's rule` is `-Dplaytest.servicing=interest`, which is main's):

| | 1900 city, 2,400 months | | today's Rotterdam, 1,400 months | |
|---|---|---|---|---|
| | main's rule | principal | main's rule | principal |
| the first bond refused that the interest alone lends | | **m119**, 1k: the book's year 32.6% of the revenue (debt 1,213k, 3,172 people) | | **m64**, 405k: the book's 21.2% and the bond's 3.9% are 25.1% (debt 2,340k, 2,009 people) |
| first month the paths part | | m120 | | m65 |
| asked / refused / of these main lends | 115 / 33 / 0 | 162 / 129 / **62** | 338 / 208 / 0 | 280 / 216 / **24** |
| people at the end | 5,274,197 | 4,459,516 | 1,183,589 | 726,636 |
| GDP a head a year, nominal (price index) | $186.8k (171) | $153.6k (123) | $291.4k (155) | $678.6k (350) |
| debt at the end | 0 | 0 | $796bn | $845bn |
| interest as a part of tax, m241-480 | 32.8% | 36.5% | 95.1% | 12.3% |
| interest as a part of tax, m801-1200 | 10.9% | 14.6% | **42.4%** | **45.1%** |
| months any service under a fifth served | 120 | 225 (death care 112) | 119 | 138 |
| people at m840 | 88,152 | 25,402 | 34,185 | 127,448 |
| the automatic builder's bonds over the run | 87, $4.08bn | 83, $4.45bn | 133, $151bn | 222, **$887bn** |

- **It slows the 1900 city.** 480,000 people at m1200 become 108,000; at m2400 the gap is 15%. Services short: 225 months
  with some service under a fifth against 120, most of it death care (112 against 4), because the village has no room to
  borrow for a cemetery until it grows. Its debt reaches nought by about m1800 (main) and after m1900 (principal).
- **It does not hold Rotterdam under 25% of its tax: 45.1% of the tax is interest at m801-1200, against 42.4%.** The
  player's test gates only the player's own bonds. The city's book is mostly what the game's automatic builder borrows
  (222 bonds, $887bn over the run, its own limit 240% of a year's GDP) with what its treasury rolls over; the player's 64
  grants (130 under main's rule) are the small side. The row's premise, that the 32-37% is the test's doing, holds for
  the interest alone; the figure now is the automatic builder's.
- **Not built, the orchestrator's call (2026-11-30):** the automatic builder borrows within both limits, its 240% of GDP and
  a year's principal and interest within 25% of the city's own revenue; the player's own borrowing unchanged. Row ARL2 in
  the ship file.

## 5. Calls taken, with the recommendations (★ for Jerus)

1. ★ The principal is level over the term (a bullet as its sinking fund), interest on the whole face, not an annuity: at
   3% it counts 8.0c a year per dollar where an annuity is 6.7c, the stricter reading of "average annual principal and
   interest" and, for a bullet, the literal one. Recommend it stays.
2. The revenue is the month's tax x 12, as the test always read it. Ontario's excludes grants, of which the city has
   few; the fund's transfer, land sales and the central bank's remittance are not in it.
3. A dollar bond is tested at the home quote, and maturing paper rolled over is not tested, as before.
4. The bounds' rule keeps a standing bound that is tighter (Unfunded) instead of widening it. Recommend it.
5. The summary prints what the test was asked, refused, and which refusals the interest alone would have lent, with the
   first in words (`...the test for borrowing (ARL1, ...)`).
6. Prose left as it stands: `Forms1900Check` section 12 ("a cell too small to settle takes its part of the row's fees")
   and `MoneyAudit`'s `UnsettledFees` and rent texts describe the skip RES3 removed. No assertion rests on the words, they
   are outside this batch's files, and HL2 deletes MoneyAudit's nine lines.

## 6. Checks

- **ER1Check** (0 FAILED, about 18 s): a city with no revenue is lent nothing; the largest bond lent and the least
  refused either side of a quarter of the revenue (within a part in a million); the interest rule lends the bond refused,
  and it is counted; each of six kinds (Term, Serial, Note, Float, Linked, Term abroad) a year of its own schedule; the
  book's coupons do not move with the dial; a bond lent with nothing owed is refused with the book owed. **Nine mutations,
  all red:** the coupon doubled (8 FAIL), no principal (7), the note twice (2), a serial left (7), the new bond without
  principal (1), the old rule (3), the book left out (4), the refusal uncounted (1), no-revenue lent (1).
- **The eight traces.** Over 605 months of the 1900 city, main's `LongPlaytest` and ARL1's with
  `-Dplaytest.servicing=interest` are **equal in all eight**. With the rule on, **all eight md5s move** on both cities
  (bank, bonds, borrow, build, house, labour, month, pop), from m120 and m65: the refused bond is not sold and the city
  builds later. Nothing outside `LongPlaytest` moved. On the 1900 city (2,405 months; ARL1's code, then the rule off):
  bank 5cb061aa4d72 / b17dc762fee3, bonds 7ab1702f25e5 / e7d8202f1966, borrow 6da8b8accf73 / 85e65a1f353f, build
  d5c5be1a96f0 / 6f749e8b13e2, house 3301444bb7ef / 666ae162b6ec, labour b0d1dc2be1c5 / c9d7ad5b0390, month
  ff0422887ce4 / e599abf6dfda, pop 3143f4f2119b / 8b933a09640b. ASH4-A (0.9.236) merged after them and moves them all.
- **The ensemble is owed.** `tools/ensemble/Ensemble.java:471` and `:493` call `LongPlaytest.advise(g)`, which reaches
  `build()`, `buyWhole()`, `fundGround()` and `pave()`, whose loans go through `canService()`. Every policy plays
  through it, so every policy's borrowing reads the change.
- `./batch-check.sh --fast` exit 0, maps regenerated. `--pick` on the merged code (0.9.239, main db8e5f5d5) names 99 of
  279 harnesses, "review not needed - no money, saves or threading in the diff"; the pick is not ALL, so **no dry run**. It
  ran on the gate box: **exit 3**, only reds main's records name (InvestCheck, HousingDoorCheck, OrderDoorCheck,
  RoadCheck among them). ER1Check and LongPlaytest are green in it. An earlier attempt of the pick, a runner in pieces on
  the laptop, was stopped at its 2-hour background limit and not restarted; its script went on as an orphan beside a second
  run in the same `target/checks`, so its tree was ended by its own process ids and its results are not counted here. After
  the pick only comments and one bound (`UnsettledShopping` back to 7e-5) changed: ER1Check and LongPlaytest ran again on the
  laptop, exit 0.

- **Review and shipping:** the orchestrator read the whole diff at 05b29c5a0 (the limit the right law, the bounds only
  tightened) and asked for no other review. ARL1 rides with SW2, which merges this branch: one ensemble and one dry run
  for both, SW2's. No ensemble or dry run of ARL1's own was run.

## 7. Where the runs are

`target/arl1/` (not committed): d1900-new, d1900-old, rtoday-new, rtoday-old, dtoday-new, d1900-4000 (each
`LongPlaytest.log`, with the eight traces where they were written); `eq/`, the 605-month equality; `mut.txt` and
`target/mutb`, the mutations. R1g's "1900" is the gate's city. Rotterdam founded in 1900 (`-Dplaytest.earth=rotterdam`)
was not run: the brief's two cities are R1g's 1900 and today's Rotterdam.

## 8. For the manual

Not this batch's (no edition). Nothing a player sees changes: the test player's borrowing rule moved, the game's did not.
One line for the notes on the households' books, true since 0.9.216: "every cell that holds anyone pays its fees, however
few households it holds".
