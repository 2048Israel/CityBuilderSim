# XC1 — the balance pull without the cap

XC1-S, 2026-12-10, model source `98a7b0ab5` (0.9.310). Jerus's requirement
(2026-11-02): "we do need to later solve the cap issue, aka be able to
remove cap and not have it spiral always". This follows
[the wealth study, §2.5 and §4](spec-wealth.md). No game source ships here.

**Recommendation:** remove only the clamp from the existing balance
**level**, retaining its weight and monthly adjustment speed. Do not add
the historical prototype's stronger, longer-lived accumulated pull. All
four level runs grow substantially over the second century and every conservation and reload check
passes. Their populations are 33.6–98.9% of matched main, so this is not a
promise of unchanged growth. Pure unclamping is **not yet ship-admitted**:
seed 2 has an unresolved power-budget calibration finding, and seed 3
exposes the existing MPL1 map-stability class. The final brief names those
admission conditions; no check is softened to conceal them.

## What the old experiment actually changed

The float's banner explicitly says that its pieces are levels, not speeds.
`ForeignAccounts.balanceTarget()` returns
`clamp(-BALANCE_WEIGHT * (currentTrailing + financialTrailing) / gdpTrailing,
-.20, .20)`. `repriceCurrency()` moves `balanceReached` halfway toward that
level each month. Positive overall balance supports a stronger currency;
the exchange rate is local currency per US dollar, so lower rate/parity
means a dearer local currency.

The original [make-fx.py](wealth/fx-prototype/make-fx.py) instead uses:

```
b[t] = 2^(-1/120) * b[t-1] - .025 * surplus/GDP
```

with a wide ±4 log guard. For constant surplus share `S`, its equilibrium
is `-.025*S / (1-2^(-1/120)) = -4.3406*S`. The uncapped existing level is
`-.5*S`: the old prototype multiplies the steady response by **8.68**.
At 60% surplus/GDP the balance contributions alone imply rate/parity .074
and .741 respectively. These are controlled mathematical comparisons,
not forecasts of the complete float, whose other components also move it.

That prototype is a leaky integrator, not unbounded drift for a fixed
surplus. GDP contraction can nevertheless enlarge its input and reinforce
appreciation. This study does not separately identify its larger gain and
longer memory; it establishes that neither needs to be added to remove
the level's cap.

## Method and matched figures

[xc1.py](wealth/xc1.py) patches detached scratch checkouts and runs the
complete current `LongPlaytest`, with every original money, household,
quantity, utility and save/reload check retained. Seeds 0–3 each reach
month 2,400 under each rule: twelve full runs. All use the current 1900
founding/player and the wealth study's 2% autopilot. Last-year flow ratios
use sums over months 2,389–2,400; stocks and FX stop exactly at 2,400 even
when the complete harness ends at 2,402 or 2,405. The float's own smoothed
trailing means need not equal a twelve-month box sum exactly.

After the repository's compile/classpath setup, reproduce at its root:

```
python docs/studies/wealth/xc1.py run --base 98a7b0ab5
python docs/studies/wealth/xc1.py power-control
python docs/studies/wealth/xc1.py report --output docs/studies/wealth/out/xc1.txt
```

The runner verifies the recorded input hashes and uses frozen copies.
Completed cases resume by manifest. Each lane is serial; a second isolated
lane requires explicit resource authorization and disjoint cases. These
runs were laptop-only: initially one at a time below 80% committed, then
two below 75% on the orchestrator's explicit go. Every guarded launcher
records its PID and reads `Get-Counter` before starting; LongPlaytest has
fresh admission too. No real save slot or box is used. Raw evidence and
input hashes are recorded in [XC1-S notes](../queue/XC1-S-notes.md).

| rule | only model change in scratch |
|---|---|
| main | none |
| pull | original `make-fx.py` defaults: .025, 120 months, ±4 guard |
| level | only replace the `BALANCE_CAP` clamp with `return raw` |

The ±4 guard binds **zero months on all four pull seeds**. The level has
no balance clamp. In seed 0 alone its raw target passes the former ±.20
boundary in 307 months, ranging from −2.83620 to +.50084; reached pressure
ranges from −2.11444 to +.49730. The cap removal has an observable effect,
rather than merely deleting an unused constant.

**Fixture limit:** `WealthRun`'s "line for line" comment has gone stale.
It calls `founding()` (a modern fitted city), while full LongPlaytest uses
`played()` (the default 1900 city). It also omits automatic works, periodic
ground looks, childcare moves and reload rounds, and still retires houses
directly. This study faithfully repeats the original currency patch using
the full current LongPlaytest requested by the brief. These paired results
are controlled; differences from §2.5's historical absolute figures do
**not** isolate the effect of the spending-side prerequisites.

| seed | rule at month 2,400 | rate/parity | population | net exports / last-year GDP | treasury cash / last-year GDP |
|---|---|---:|---:|---:|---:|
| 0 | main, capped level | 0.83078 | 4,430,535 | 44.149% | 1.674 |
| 0 | historical pull † | 0.49564 | 57,582 | 0.659% | 0.213 |
| 0 | uncapped level | 0.74268 | 4,265,634 | 52.936% | 1.485 |
| 1 | main, capped level | 0.91260 | 4,260,074 | 36.754% | 1.598 |
| 1 | historical pull | 0.45194 | 184,519 | 29.433% | 1.110 |
| 1 | uncapped level | 0.96690 | 4,212,568 | 11.701% | 0.471 |
| 2 | main, capped level | 1.06980 | 5,122,595 | 51.170% | 1.571 |
| 2 | historical pull | 0.49474 | 652,677 | 35.758% | 2.010 |
| 2 | uncapped level † | 1.03287 | 1,719,419 | 51.161% | 1.031 |
| 3 | main, capped level | 0.69998 | 6,719,648 | 65.393% | 0.749 |
| 3 | historical pull | 0.31011 | 1,943,893 | 37.819% | 2.224 |
| 3 | uncapped level ‡ | 0.61551 | 6,240,540 | 69.194% | 1.057 |

† PW8 power-budget median red: pull 0 is 5.93%, level 2 is 5.31%, against
the unchanged 1–4% calibration band. Neither has a year above the existing
8.714% country ceiling. ‡ MPL1 class: 77 of 17,797 standing map boxes move
in district (−4,3), month 1,801→1,802. Every other currency run is fully
green; **all twelve** pass the monetary, household, goods/utility and
reload identities. These prototype reds remain in
[the measured output](wealth/out/xc1.txt), not in an assertion waiver.

The historical pull does not reproduce an uninterrupted terminal spiral:
all four populations recover and reach their maximum at month 2,400.
From 1,200 to 2,400 they grow 7,744→57,582; 12,837→184,519;
43,106→652,677; and 106,439→1,943,893. But their endings are only
1.30%, 4.33%, 12.74% and 28.93% of matched main. Earlier real drawdowns
also occur (22.50% in seed 0, 8.31% in seed 1). Thus "no terminal collapse"
does not mean that the old treatment's growth penalty is cured.

The level ends 3.72%, 1.12%, 66.43% and 7.13% below matched main. Seed 2's
large growth lag is retained, not averaged away or declared noise. Its
population rises 55,905→290,172→1,719,419 at months 1,200/1,800/2,400;
it is not an ongoing population collapse. Its ending FX is near main's,
so an ending price alone misses the path. Conversely, level seed 1 ends
with a slightly weaker currency than main: its overall balance turns
negative (trade +11.701%, income −15.321%, financial −8.883% of GDP).
Removing the cap does not mechanically force appreciation in every city.

## Month-by-month pressure: which flow, and when

The portable record contains annual windows plus actual monthly windows
at founding, the early reversal, month 1,200 and month 2,400. Full monthly
observations and declared audit lines remain in `target/xc1-runs/` and are
recreated by the script; no flow is reconstructed from ending stocks.

- Pull 0, months 109–120: trade +32.726%, income +2.830%, financial
  +120.484% of GDP. Households bringing foreign principal home alone
  supplies +89.748%. Early pressure is chiefly financial.
- Months 349–360: households invest abroad again, 190.836% and 146.993%
  of GDP on pull seeds 0 and 1. Their overall balances reverse to
  −175.860% and −197.814%, despite seed 0's positive trade balance.
- Months 1,189–1,200: another outward-investment wave makes both overall
  balances negative, −96.247% and −106.166%. A surplus is not permanent.
- The year ending 2,400, pull 0: trade is only +.659% and current account
  −3.163% of GDP. The +8.951% overall surplus is chiefly principal coming
  home (+13.052%), partly offset by buybacks abroad (−3.856%).
- Pull 1 at that endpoint is different: trade +29.433%, income −8.682%,
  financial +.150%. Manufacturing and Automotive remain major net exporters.
  Pull 2 has +32.221% overall; pull 3 +25.902%, principally trade.

The corrective portfolio flows exist. The historical recurrence carries
earlier pressure for a ten-year half-life. A much stronger currency can
also reduce profits and growth without promptly eliminating a trade
surplus; that is not evidence that a new export-demand curve is the
smallest necessary repair. Quantity clearing, cost competitiveness and
endogenous spending all change here; these runs do not identify a partial
export-price elasticity.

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

## The power finding must remain an admission condition

The source audit corrects a tempting inference: the log's Diesel Station
label is the dearest plant that actually generated energy, **not** the
tariff setter. `UtilitiesHandler` prices actual generation cost of service
plus both wires; `RateCase` averages a test year. Running fuel and variable
upkeep, generation payroll, and used/useful capital plus fixed repairs
enter separately. No duplicate charge was demonstrated. The tariff/"kept
cost" ratio compares different definitions and periods, so it is not an
independent ordinary-grid benchmark.

The prototype's `power-control` action adds a separate matched section to
scratch `HomePowerCheck`; every original assertion is retained. Its two
catalogue fleets serve the same 100 MW mean draw and 187.519730 MW peak
plus reserve need, with full staffing, common wires/free founding 10 MW,
their own fuel quotes, and independently summed capital annuity/repairs.
At the same 899.25 kWh per home and a common independent spending benchmark:

| controlled fleet | US$/kWh | bill/home/month | spending share |
|---|---:|---:|---:|
| ordinary coal | .172469481 | 155.093181 | 2.27931% |
| diesel | .300119599 | 269.882550 | 3.96630% |

The benchmark is the EIA 2022 customer's 10,791 kWh/year and BLS 2023
average consumer-unit expenditure of US$77,280, CPI-adjusted in the model
to US$6,804.395508/month in 2025 dollars. BLS total expenditure is broader
than the played city's endogenous consumption, so this is an illustrative
controlled budget, not a fitted target. [EIA](https://www.eia.gov/tools/faqs/faq.php?id=97&t=3),
[archived BLS release](https://www.bls.gov/news.release/archives/cesan_09252024.htm).

All **168** HomePowerCheck assertions pass: 159 original plus nine new
controls. They establish higher diesel cost/bills, tariff components once,
annual billing/settlement and saved-tariff equality; the original live-town
cash, utility receipts, conservation and reload checks also run unchanged.
The pair is two dispatch/billing handlers, not two dynamically matched city
treasuries. It **does not reproduce a share above 4%, validate 5.31%, or
justify automatically qualifying level 2**.

Reality supports investigating the context, not declaring a new bound.
DOE reports rural-Alaska full electricity cost of 58¢/kWh before
adjustments; an Igiugig presentation gives 91¢ gross and a 72¢ PCE subsidy
for eligible consumption, about 19¢ after subsidy. Full service cost and a
subsidized paid bill are different benchmarks. Neither source establishes
exactly 5.31% of household consumption. Income-based all-energy burden
statistics cannot substitute for electricity's share of spending.
[DOE rural-Alaska report](https://www.energy.gov/documents/sustainable-energy-solutions-akpdf),
[Igiugig Village Council presentation](https://www.energy.gov/documents/resilient-and-autonomous-microgrid-powered-marine-renewable-energy-village-igiugig-alaska).

**PWP1 already owns electricity supply/dispatch and price versus income;
HDY1 owns household draw.** They must settle the played case's actual
tariff components, basket and an independent comparable ordinary-service
control. A diesel label or division by kept-cost markup grants no
exemption. If the reference service also violates the band, mend its
price/income/draw calibration; only a demonstrated, correctly costed
high-cost context can support a qualified law. Preserve the ordinary-grid
1–4% calibration, positive cost-effect tests and every accounting identity.
Do not retune FX to conceal this power finding.

## XC1's implementation brief

**Proposed model change:** remove only `ForeignAccounts.balanceTarget()`'s
±.20 clamp. Keep `BALANCE_WEIGHT` and `MARKET_SPEED`; use the existing
level, not the historical accumulated-pull recurrence. No new FX dial,
export-demand curve, forced foreign investment or household spending rule.

**Admission first:** the prototype is not an unconditional green build.
Resolve the level-2 PW8 finding through **PWP1 with HDY1**, using the exact
seed-2 fixture and component/basket controls above, before enabling this
change for shipment. This study does not authorize weakening the check or
silently taking those power mechanisms into XC1. **MPL1** owns the
level-3 moved-map class: fix it there, or name it as an independently
traced main-class red under the contract; never relax standing-box stability.
These are existing queued owners, not new duplicate follow-up rows.

**Files/methods:** `ForeignAccounts.balanceTarget()`, its float/dial prose,
`ExchangeRateCheck.theBalanceAndTheCover()`, and wording only in
`ui/TradeScreen.BALANCE_INFO` and its general float explanation (both
currently promise the cap). Find current methods with `Where`; do not
reuse this study's line numbers. Retire `BALANCE_CAP` and its references.

**Harness:** cause both signs beyond the old plateau with quiet market,
world and real gap, adequate cover, sufficient trade and fully open gate.
A year's deficit/surplus must reach `+BALANCE_WEIGHT`/`-BALANCE_WEIGHT`,
including the existing first-month `MARKET_SPEED` response. Prove continuity
across the former boundary and linear target scaling without a second
saturation. Hold a 60%-of-GDP surplus for 2,400 months: once settled,
another year must not add another year's appreciation. Reverse the balance
and assert the level follows; a current surplus exactly offset by financial
outflow must yield zero balance target. Keep the no-GDP/no-trade behaviour,
numeric rate guards, move attribution, regimes and redenomination checks.

`balanceReached` keeps its existing saved log-level interpretation; no new
saved field is required. Confirm the load path and unchanged round trips
under the standing old-saves rule; write no conversion. Check
`ExchangeRateCheck`, `ForeignCheck`, the picked regime/intervention and
save/reload checks, and `LongPlaytest`. Include modern fitted founding
coverage alongside the current 1900 fixture, then let the actual diff's
pick decide the full suite.

**Validation/publication:** revalidate on build-time main and its current
inputs after the admission conditions above. This is a money-rule change:
XC1 gets a stranger's review and the final model's ensemble, with growth
lags judged by the ensemble's existing guidance, then the authorized dry
run when the pick is ALL. Do not assert zero net exports/current account,
equal populations, or another maximum real premium as a replacement cap.
No conservation, utility/quantity or save assertion may be weakened.
