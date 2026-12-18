# LST1 — sale listings in a long city

## Study before the build, 2026-12-17

Main `0bbeb54d5` (0.9.353). I read WRS1 §3(5) and WRS2 through
`2c2eb4185`. The 316,839 rows at 4,731 were **before WRS1**. Its
market cut already deals with that shape. WRS2 combined prices below
the market, changing which households could finance a purchase. That
changed the city and raised its cost. Neither run is today's baseline.

I replayed the KeptCheck fixture in `~/cbs/scratch-LST1/base` on the box.
A scratch Danzik from `probeTodayCity`, wage pinned at the going rate,
`probePlay` to 600 then to 3,230 without screen actions or restarting
the advisor. A scratch observer took the simulation thread's CPU around
each one-month run, then wrote the sales and, every hundred months and
through 1,721–1,735, every row in order. `times`, `sales.gz` and `rows.gz`
are the measurements. The only changes to main were those probes.
The first attempt stopped on the observer reading a leaver's null cell.
The completed run treats that as a seller with no cell.

Each triplet counts asks below / at / above the class quote rounded
down to the price grid. Ages are months listed, weighted when rows
meet. A row can be a tiny fraction of a home.

| Month | Estates | Leavers | Defaults | Traders | Rows | Age median / p90 / max |
|---|---|---|---|---|---:|---|
| 1,300 | 3 / 30 / 0 | 0 / 3 / 0 | 6 / 131 / 0 | 16 / 71 / 208 | 468 | 3 / 286 / 434 |
| 3,200 | 50,670 / 476 / 0 | 1,391 / 14 / 0 | 55,476 / 663 / 0 | 23,404 / 120 / 308 | 132,522 | 111 / 311 / 1,755 |

No spare rows at either point. At 3,200, 130,941 are below the
market. They **can** sell. Intake can also join an existing row up to
`JOIN_STEPS` below its point, and the WRS1 cut can bring rows together.
The quote in WRS2's example rose. Here even a falling quote left long
runs of earlier offers separate. For example the uninsured outbound
seller in recipe 0, H120, had 36 rows at 1,722 and 30 at 1,734.
Its homes at the market's step grew from 277.069 to 305.672.
The following rows stayed separate with the same quantities through
all thirteen observations as that step fell from 866 to 815.

| Homes | Age at 1,722 → 1,734 | Ask step at 1,722 → 1,734 |
|---:|---:|---:|
| 113.1678951581 | 185 → 197 | 826 → 814 |
| 1.642532 | 232 → 244 | 805 → 793 |
| 0.834960 | 233 → 245 | 802 → 790 |
| 0.843055 | 234 → 246 | 798 → 786 |
| 0.851167 | 235 → 247 | 791 → 779 |
| 0.861355 | 236 → 248 | 786 → 774 |

Means over the 100 calls **ending** in each month. Rows at month
end, listings at sale (many sellers at one price share a lot), CPU
ms per call. Market includes intake through markdown.

| End | People | Rows | Listings | Whole | Market | Accrue | List | Buyers | Close | Markdown and rekey |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1,300 | 16,248 | 748 | 139 | 53.65 | 7.49 | .03 | .11 | 5.09 | .97 | .08 |
| 1,700 | 18,385 | 14,025 | 448 | 56.20 | 12.48 | .19 | .92 | 7.99 | .82 | 1.00 |
| 2,200 | 9,250 | 27,722 | 1,001 | 58.76 | 20.50 | .36 | 1.70 | 15.23 | .56 | 2.04 |
| 2,700 | 18,058 | 56,931 | 1,314 | 96.39 | 43.47 | .92 | 3.85 | 27.61 | 3.07 | 5.14 |
| 3,200 | 16,143 | 113,915 | 3,342 | 191.91 | 121.41 | 2.91 | 15.24 | 74.67 | 6.49 | 14.45 |

The failure is visible at nearly equal population. The whole month
grew 3.58 times and the market accounts for 82% of the rise.
The largest part is the search. `list` already groups sellers by
kind, class and ask. `search` then groups at the same price for buyers,
but `Shopper.weighed` tests every suitable vacant price **per search**
and sorts the passes before keeping at most `MAX_LOTS` per class.
At the other end, every cohort is marked down and a linked map of
seller and price is allocated anew. Bank and loan package reads
also walk this order repeatedly.

## Design proposed before the build

★ Keep every price and its sellers. Index vacant offers by dwelling
class and price once. A class has one score per shopper, so its first
`MAX_LOTS` affordable prices in price and original-index order are
exactly what the present sort keeps. Keep the tests at the finance
boundary, shadows, tenants, the cheapest guarantee, rationing order
and Real Estate's access to **all** listings. Test how many prices
actually reach finance on the existing fixture, without timing a check.

★ Keep ordered individual rows for claims, ages, sales and saves.
Use a compact price lookup, share work at equal asks and class quotes,
and preserve accumulation order, including markdown and loans. Do
not compound months of arrears in one calculation or change the grid.
Keep snapshot order and schema. Compare all default trace files,
monthly trades and rows with the baseline. Stop on a change to a sale.
