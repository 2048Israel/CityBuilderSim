<!-- readiness: provisional -->
## changelog
### {next} — GDV2, GDP priced right and read over twelve months — 2026-12-18, ready, see docs/queue/GDV2-notes.md
GDP is now read over the last twelve months. The Economy page shows GDP
per person and the year against the year before. The summary shows a
year, and the graph's per-person line uses the year's average people.
Lenders, bond buyers, the exchange rate and foreign flows read the same
year, so a month of heavy building no longer makes the city look richer
to its lenders. Builders sell spare work abroad at a steady price: what
the city's standing buildings cost to build, at the exchange rate. One
expensive order at home no longer moves it tenfold. A young city's GDP
swings 22% a month instead of 38%, a grown city's 12% instead of 19%.

## cost
- rise: 2.29 yardsticks. LongPlaytest's month 2000-2400 read 17.47 yardsticks in the branch's suite (box, 12-18,
  yardstick 7.83 ms under the box's full load) against main's 13.98 at 6.06 ms, which is 15.18 matched to the load
  (tools/cost.sh's exponent 0.32).
- content: 3.37 yardsticks. The batch's path ends the playtest's city 22.2% larger: 4,704,645 people at month 2405
  against main's 3,849,646, and 608 home-market rows against 449. Main's matched month in proportion to its people
  is 15.18 x 1.222 = 18.55 yardsticks, above the 17.47 measured: a person costs less a month, not more. The month
  runs nothing new but a twelve-entry sum (NationalAccounts.getAnnualisedGdp()) read by six readers, and the
  standing mix's price a point.
- The suite: GdpOverYearCheck is new, 37 s on the laptop under load (one city of 14 months, one of 4, two
  save round trips). Re-caused fixtures add a little: LongPlaytest's bond town up to 24 months (4 on the
  branch), Village1900Check six saves and one month replayed, MoneyPagesCheck one bare central bank,
  AutoBuildCheck one save and load, AuctionCheck one callable sale. Nothing was cut to pay for them: the
  readers of GDP had no harness.

## pending
## queued
## known-reds
