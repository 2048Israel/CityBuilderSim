# XC1 — the balance pull without the cap

XC1-S, 2026-12-10. Jerus's requirement (2026-11-02): "we do need to later
solve the cap issue, aka be able to remove cap and not have it spiral always".
This follows [the wealth study, §2.5 and §4](spec-wealth.md). This is a study;
the game's source is unchanged.

## What the old experiment actually changed

The float's banner explicitly says that its pieces are levels, not speeds.
`ForeignAccounts.balanceTarget()` returns
`clamp(-BALANCE_WEIGHT * (currentTrailing + financialTrailing) / gdpTrailing,
-.20, .20)`. `repriceCurrency()` moves `balanceReached` halfway toward that
level each month. A positive overall balance supports a stronger currency;
the exchange rate is local currency per US dollar, so a lower rate/parity
means a dearer local currency.

The original [make-fx.py](wealth/fx-prototype/make-fx.py) instead uses:

```
b[t] = 2^(-1/120) * b[t-1] - .025 * surplus/GDP
```

with a wide ±4 log guard. At a constant surplus share `S`, its equilibrium
is `-.025*S / (1-2^(-1/120)) = -4.3406*S`. The uncapped existing level is
`-.5*S`: the prototype therefore multiplies the response by **8.68**.
At 60% surplus/GDP, the balance contributions alone imply rate/parity about
.074 and .741 respectively. These are controlled mathematical comparisons,
not forecasts of the complete model: its parity trend, real interest gap,
world shocks, seeded market, cover and interventions also move the rate.

The prototype is a leaky integrator with a finite steady state, not an
unbounded drift for a fixed surplus. A continuing collapse in output can
still enlarge the surplus/GDP input and feed a further appreciation. Removing
the ±.20 limit does not itself require either that integrator or its gain.

## Measure the current city first

[xc1.py](wealth/xc1.py) prepares a detached scratch checkout and runs the
complete current `LongPlaytest`, with its money, household, monthly and
save/reload checks intact. Seeds 0 and 1 repeat the old study's seed choices;
2 and 3 are the additional seeds. Each reaches at least month 2,400. The
player uses the 1900 founding, current default advisor/rhythm and the wealth
study's 2% autopilot. The comparison uses the same seed and policy flags in
each variant, not the old study's obsolete absolute figures.

Three variants separate the causes:

| variant | only change to the model in scratch |
|---|---|
| main | none |
| pull | the original `make-fx.py` recurrence, defaults .025 and 120 months, including its ±4 guard |
| level | replace `return max(-BALANCE_CAP, min(BALANCE_CAP, raw))` with `return raw` |

The observer records actual completed monthly `MoneyAudit` flows and their
detailed lines. GDP shares use sums over twelve completed months; stocks
at month 2,400 use that year's GDP. Rate/parity is an ending-month ratio,
not the pure balance contribution. Raw resumable runs are under
`target/xc1-runs/`; the portable measured record is
[out/xc1.txt](wealth/out/xc1.txt). All runs are serial, on the laptop, with
fresh committed-memory admission below 80%; none uses Jerus's save folder.

## Which flows can keep pushing

`ForeignAccounts.takeMonth()` obtains the current and financial accounts
from the audit and smooths them beside GDP. It excludes valuation changes.
Consequently a large number elsewhere in the accounts need not be a cause
of appreciation:

- **Exports:** `Markets.clear()` ships makers' unsold flow through
  `Sector.shipUnsoldFlow()`. `GoodsMarket.exportPrice()` pays the world quote
  times FX; `Sector.getExportBoundOutput()` gates spare production by
  marginal cost and feed. Appreciation reduces local receipts and profits,
  but does not impose a foreign demand curve that exhausts all exports.
  Quantity clearing and existing world-price band slopes must be distinguished.
- **Businesses' income abroad:** `MoneyAudit` records foreign interest as
  INCOME and the same amount reinvested as FINANCIAL out. These cancel in
  the overall balance, even though they increase the current account.
- **Households' income abroad:** foreign interest is paid home and banked;
  it is an external receipt. Their actual outward investment and repatriation
  are separate financial flows and must be counted beside it.
- **The treasury and vault:** foreign debt coupons are income paid abroad.
  `earnVaultInterest()` adds interest to the vault's foreign-currency units;
  that interest is absent from the audit's current-account input to the
  float. A rising vault therefore does not prove this income is driving
  `balanceReached`. Do not add a hypothetical vault-income receipt to the trace.
- **The fund and remittance:** domestic dividends, the fund's payment to the
  budget and the central bank's remittance redistribute domestic money.
  Their indirect effect on spending can change imports; the domestic payment
  itself is not a second external receipt. Securities sold abroad and fund
  lending fees have their own external audit lines.

## Reality: a surplus need not disappear when the currency rises

Switzerland provides a particularly close check. SNB research finds that
the headline current-account balance is largely insensitive to the real
exchange rate, while appreciation reduces GDP and profits in exposed
industries. A persistent surplus plus damaged domestic production is
therefore possible; zero current account is not an appropriate harness law.
[SNB Working Paper 14/2022](https://www.snb.ch/en/publications/research/working-papers/2022/working_paper_2022_14).
The franc also reflects relative inflation, interest and demand for safety.
[SNB, the Swiss franc](https://www.snb.ch/en/snb-explained/swiss-franc).

China's 2025 current-account surplus of US$734.9 billion accompanied a
US$760.2 billion capital-and-financial-account deficit: money also went out.
[SAFE, 2025 balance of payments](https://www.safe.gov.cn/en/2026/0213/2389.html).
The IMF describes real depreciation alongside the widening surplus, weak
domestic prices and capital outflows. This is evidence against automatically
turning each year's gross export surplus into another year's appreciation.
[IMF, China Article IV 2026](https://www.elibrary.imf.org/view/journals/002/2026/044/article-A001-en.xml).

Norway invests petroleum receipts abroad through its fund; spending the
receipts domestically creates different pressure on the krone and the real
economy. The matching outward investment matters as much as the export
receipt. [Norges Bank, 2015 petroleum and policy address](https://www.norges-bank.no/en/news-events/news/Speeches/2015/27032015-Olsen-New-York/).

Japan's overseas retained earnings appear in primary income and matching
outward direct investment, helping explain how its current-account surplus
can persist despite a weaker goods balance. That is the distinction already
present in the model's paired business-interest/reinvestment lines.
[Bank of Japan, 7 November 2026 address](https://www.boj.or.jp/en/about/press/koen_2026/ko261107a.htm).

These cases do not identify a universal exchange-rate coefficient. They
support the narrower choice: keep real price and profit responses, include
financial flows, and test whether the float needs an accumulated balance
term at all before adding demand elasticities or forced foreign investment.

## XC1's implementation brief

The measured verdict and acceptance thresholds are completed after the runs.
The candidate is the smallest change: retain the existing balance level and
its adjustment speed, remove its ±.20 clamp, and retire `BALANCE_CAP`'s code,
comments and harness assumptions. No new trading mechanism, portfolio rule
or player lever is part of that candidate.
