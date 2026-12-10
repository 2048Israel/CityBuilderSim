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
the reproducible model base is `98a7b0ab5` (0.9.310), selected by the
runner's `--base 98a7b0ab5` option. It refuses to mix a different `src` tree
into an existing scratch checkout.
2 and 3 are the additional seeds. Each reaches at least month 2,400. The
player uses the 1900 founding, current default advisor/rhythm and the wealth
study's 2% autopilot. The comparison uses the same seed and policy flags in
each variant, not the old study's obsolete absolute figures.

**Fixture limit:** the original currency patch is repeated faithfully, but
the historical measuring driver is not silently treated as today's player.
`WealthRun`'s "line for line" comment is stale: it calls `founding()` (a
modern fitted city), whereas full LongPlaytest uses `played()` (the default
1900 city); it also omits automatic works, periodic ground looks, childcare
moves and save/reload rounds, and still retires houses directly. This study
uses the full current LongPlaytest as the brief requires. Its paired
comparisons are controlled; comparing its absolute figures with §2.5's old
table does **not** isolate the effect of the spending-side prerequisites.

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
[out/xc1.txt](wealth/out/xc1.txt). Runs are serial within each scratch
checkout on the laptop. The orchestrator authorized two isolated study
lanes below 75% committed memory after the first baseline; each launcher
and harness has fresh admission. No run uses Jerus's save folder or the box.

## What the priority reruns show

On completed seed 0, removing only the level's cap passes the full harness
and preserves the city's scale. All money audits and save/reload rounds
pass; PW8's median power share is 2.09%, inside its unchanged band.

| seed | rule at month 2,400 | rate/parity | population | net exports / last-year GDP | treasury / last-year GDP |
|---|---|---:|---:|---:|---:|
| 0 | main, capped level | .83078 | 4,430,535 | 44.149% | 1.674 |
| 0 | historical pull | .49564 | 57,582 | .659% | .213 |
| 0 | uncapped level | .74268 | 4,265,634 | 52.936% | 1.485 |
| 1 | main, capped level | .91260 | 4,260,074 | 36.754% | 1.598 |
| 1 | historical pull | .45194 | 184,519 | 29.433% | 1.110 |
| 2 | main, capped level | 1.06980 | 5,122,595 | 51.170% | 1.571 |
| 3 | main, capped level | .69998 | 6,719,648 | 65.393% | .749 |

The unclamped target actually passes the former ±.20 boundary in 307
months through 2,400: its range is −2.83620 to +.50084, and reached pressure
ranges from −2.11444 to +.49730. This is not an inactive-cap test. The rate
can move sharply and then recover; a level reached halfway each month does not
carry an earlier pulse for the historical prototype's ten-year half-life.
End population is 3.72% below paired main, against the pull's 98.70% deficit.
The other matched seeds are needed before generalizing this result.
Seed 1's pull is also much smaller than its own main comparison (95.67%
below it), despite both runs passing all checks.
This comparison does not separately identify the historical pull's larger
gain and longer memory; it shows that adding neither is necessary to remove
the level's cap.

The level's last-year overall surplus remains +40.243% of GDP (trade
+52.936%, income −12.121%, financial −.572%). Thus an external surplus
need not disappear for the rate and population to remain viable. The
float uses its own smoothed trailing means; the table's twelve-month sums
need not equal its instantaneous target input exactly.

The historical pull does **not** reproduce an uninterrupted terminal
spiral on seeds 0 or 1. Both reach their population maximum at month 2,400.
Seed 0 grows from 7,744 at 1,200 to 57,582 at 2,400; seed 1 grows from
12,837 to 184,519. Their ending rate/parity ratios are .49564 and .45194.
Neither touches the prototype's ±4 log guard. Earlier population drawdowns
are real (22.50% and 8.31%), but they are followed by recovery. The severe
growth penalty remains clear in paired seed 0: main reaches 4,430,535.

The external balance also corrects, contrary to a story of permanent
surplus in every month. In months 349–360 the overall balance is −175.86%
and −197.81% of GDP; households' outward investment is 190.84% and 146.99%
of GDP. Another outward-investment wave makes the overall balance negative
in months 1,189–1,200 on both seeds. These are actual flow sums, not a
balance inferred from ending foreign wealth.

By the year ending 2,400, pull seed 0's net exports are only .659% of GDP
and its current account is −3.163%. Its +8.951% overall surplus comes from
financial inflow, chiefly households bringing foreign principal home
(+13.052% of GDP), partly offset by buybacks abroad (−3.856%). Pull seed 1
instead still has net exports +29.433%, income −8.682% and net financial
flow +.150%: trade remains the main pressure there. There is no single
treasury-income explanation to apply to both.

Pull seed 1 passes the complete harness. Pull seed 0 has one finding:
PW8's median household-power spending share is 5.93%, outside its existing
1–4% calibration band; no year exceeds its 8.71% country ceiling. Its
conservation and save/reload checks pass. The experiment remains red;
neither the check nor the model is changed to admit this rejected prototype.
The uncapped-level and remaining-seed comparisons complete the recommendation.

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
exchange rate at business-cycle frequency, while appreciation reduces GDP and profits in exposed
industries. A persistent surplus plus damaged domestic production is
therefore possible; zero current account is not an appropriate harness law.
[SNB Working Paper 14/2022](https://www.snb.ch/en/publications/research/working-papers/2022/working_paper_2022_14).
The franc also reflects relative inflation, interest and demand for safety.
[SNB, the Swiss franc](https://www.snb.ch/en/snb-explained/swiss-franc).

China's preliminary 2025 current-account surplus of US$734.9 billion accompanied a
US$760.2 billion capital-and-financial-account deficit: money also went out.
[SAFE, 2025 balance of payments](https://www.safe.gov.cn/en/2026/0213/2389.html).
That release includes reserve assets and its stated errors and omissions;
its financial-account total is not identical to the model's non-reserve
capital flow.
The IMF describes real depreciation alongside the widening surplus, weak
domestic prices and capital outflows. This is evidence against automatically
turning each year's gross export surplus into another year's appreciation.
[IMF, China Article IV 2026, Appendix II](https://www.imf.org/en/publications/cr/issues/2026/02/17/peoples-republic-of-china-2025-article-iv-consultation-press-release-staff-report-and-574028).

Norway invests petroleum receipts abroad through its fund; spending the
receipts domestically creates different pressure on the krone and the real
economy. The matching outward investment matters as much as the export
receipt. [Norges Bank, 2015 petroleum and policy address](https://www.norges-bank.no/en/news-events/news/Speeches/2015/27032015-Olsen-New-York/).

Japan's overseas retained earnings appear in primary income and matching
outward direct investment, helping explain how its current-account surplus
can persist despite a weaker goods balance. That is the distinction already
present in the model's paired business-interest/reinvestment lines.
[Bank of Japan, address delivered 6 November and published 7 November 2026](https://www.boj.or.jp/en/about/press/koen_2026/ko261107a.htm).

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

Expected implementation area: `ForeignAccounts.balanceTarget()`, the float's
banner/dial prose, and `ExchangeRateCheck.theBalanceAndTheCover()`; follow
references to `BALANCE_CAP` rather than the old study's line numbers. Keep
`ui/TradeScreen`'s `BALANCE_INFO` and its general float explanation in scope
for wording only: both currently promise the 20% limit. No screen redesign.
Keep
the existing `BALANCE_WEIGHT` and `MARKET_SPEED`. No save-array change is
needed: `balanceReached` remains the same log-level stock, already saved;
no existing value is reinterpreted. Confirm this against the source when
building, under the standing old-saves rule.

The harness must cause both signs beyond the old plateau, with the market,
world and real gap quiet and adequate cover. Assert a year's deficit and
surplus produce `+BALANCE_WEIGHT` and `-BALANCE_WEIGHT`, including the
existing first-month `MARKET_SPEED` response. Prove continuity across the
former boundary, and linear scaling of the target rather than a second
hidden saturation. Run a constant 60%-of-GDP surplus for 2,400 months:
after settling, another year must not add another year's appreciation.
Reverse the balance and assert the level follows it, and retain the no-GDP,
no-trade gate, rate guards, move attribution, regime, redenomination and
save/reload checks. A current-account surplus offset by an equal financial
outflow must leave the balance target at zero.

Check `ExchangeRateCheck`, `ForeignCheck`, the regime/intervention checks
picked by the final diff, `SaveFileCheck`/`ReloadCheck` as selected, and
`LongPlaytest`. The implementation should also cause the uncapped rule on a
modern fitted founding, the old driver's coverage, alongside the current
1900 fixture. The pick decides the full suite. This changes the game's
money rule, so **XC1's implementation requires a stranger's review and the
ensemble on the final model**, followed by the authorized dry run when the
pick is ALL. XC1-S itself changes no model trace and needs neither.

No conservation or save assertion may be weakened. Do not assert zero net
exports, zero current account, equality of populations, or a maximum real
currency premium as a substitute for the removed cap. The reference runs
measure a small set of played cities, not every possible economy.
