# GDV2 - GDP priced right and read over twelve months

Jerus's own row (2026-12-18, desk chat), from GDV1's finding
(`docs/studies/GDV1.md`). On the proposal: "i agree 12 month figure, but
thiink about calculation more". Once he had the five points below: "Yes,
queue it". It takes no place among the 12 and sits at the bottom of the
queue. He gave it no other priority than the study's "non urgent".

## Why

GDV1 measured the city's GDP swinging 142% / 38% / 19% a month (years 1-3 /
4-10 / 11-50) against about 0.3-0.5% for real economies. About 87% of the
swing is Construction:
- **Home work in bursts.** This part is real and booked as work put in place.
- **The idle crews' work sold abroad.** Each point is priced at the founding
  cost per point of whatever is on the home site
  (`BuildingManager.pricePerPointOf`), so a road opening sells the same
  ~250 points for a tenth.
- **An abrupt stop.** The sale abroad stops at once past the queue's
  9-month knee.

The desk then read the code for how GDP is used.

## What

1. **Fix the price first.** Price a point of the crews' work sold abroad at
   a steady rate, not at the founding cost per point of what is on the home
   site. Sell it on term contracts that taper toward the queue's 9-month
   knee, instead of stopping at once. Smoothing alone would only hide a
   wrong number.
2. **Show GDP over 12 months on screens** (his pick). The strip and
   debt-to-GDP already use `NationalAccounts.getAnnualisedGdp()`: the last
   12 months, scaled up when the city is younger. What remains is the charts
   and any single-month GDP still shown.
3. **Read the same 12-month figure in the model.** The model reads one month
   times 12. Every model reader of GDP should take the same 12-month figure
   the screen shows, unless the builder finds a reason a reader needs the
   current month, and says so. The callers the desk saw on main (12-18):
   - `Auction.java:519` (`b.monthlyGdp() * 12`);
   - `BondMarket.java:832` and `:1498` (`yearOfOutput = monthlyGdp * 12`);
   - `Buyback.java:311/313`;
   - `Borrowing.java:372` (`rateOwing` with `getMonthGdp()`);
   - `Game.java:14394`, `:16930`, `:16974` (`foreign.takeMonth`) and `:17834`
     (`debtManager.setGDP(getMonthGdp())`).

   Find them again with `tools.Where`; the lines move. Today a 40%
   construction burst makes the city look 40% richer that month to the bond
   buyers, the rate quote, the debt manager and the foreign flows. Measure
   whether the exchange rate's 4% monthly swing comes down after this: it
   may be part of what the itch.io player called "too volatile".
4. **Divide GDP per person by the average population.**
   `NationalAccounts.getGdpPerCapita` divides 12 months of output by today's
   population, which reads low in a growing city. Divide by the average
   population over the same months, as statistics offices do.
5. **Known and accepted: the 12-month total lags.** In a city growing 10% a
   month, a trailing 12-month total sits about 38% below the current pace.
   That is how real debt-to-GDP is measured, so it is not a fault; note it in
   the record. Do not annualise a quarter unless the numbers show a reader
   that needs the current pace.

**Also check money units.** A currency reform, and CUR2's founding at a rate
(0.9.358), must convert the older months in the 12-month sum to today's
money, if `NationalAccounts.history` is not already rescaled.

## Done means

- GDV1's swing measures re-run on main and on the branch, young and grown,
  with the gain from the price fix and from the readers' change shown
  separately. GDV1's probe is kept in
  `%TEMP%\cbs-kept-GDV1\gdv1\probe`.
- The exchange rate's monthly swing before and after.
- Check reality in the record, against real monthly or annual GDP.
- The month's cost grows no faster than the city (`docs/contract.md` 1).
  This changes the city, so the LongPlaytest trace moves: run an 80 and
  judge it (`docs/contract.md` 4).

## The batch

Model-side: BuildingManager's foreign sale, NationalAccounts, the GDP
readers, and the charts that show a single month. The whole suite runs at
the gate. Raise the save format only if a saved field must change (format
70; capture the pair on the branch, memory format-bump-fixtures). Review: a
stranger's, for money. Not this batch's: the bond market's or the bank's
rules beyond the GDP they read, other speed work, the manual, Steam. Queue
no rows.
