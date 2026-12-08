# The fortune's other spending (LQ3)

A study after LQ2, on main 0.9.303 (`415946a50`), 2026-12-08. It changes
no model, resource, save format or screen. The requirement is
[LQ1 §9.2](../luxury-budget.md#92-lq3). Its two questions need different
answers: replacing a household's existing debit can preserve its first
cash drain, but replacing imported goods with local services does not
increase total consumption and can lower consumption's share of GDP.

Today's common-window C is **28.58–34.67% of GDP**, while the counter is
**5.35–7.80%**, already below BEA other goods' 9.53%. Build real service
and travel destinations, retain the .5 meal term, and defer automatic
activation at .4. The much larger consumption-share gap needs a separate
boundary and income/output decision.

The measurements and calls below distinguish an actual payment from a
wish, a spending base from net worth, and a calculation on a fixed city
from a changed city played through time. No fixed-path prototype proves
that the resulting wages, profits, imports and exchange rate leave the
long-run pile unchanged. The proposed implementation batches owe that
proof; LQ3 does not grant it by relabelling money.

## 1. What was measured

The original `LongPlaytest.main` player, seed 0 through m4000, seed 1
and Rotterdam through m2400, founded with `playtest.founded=today` as
LQ1/LQ2 measured them. This means fitted equipment and known technology
at founding, while the game's calendar still starts in 1900. These are
modern-economy scale comparisons, not estimates of 1900 consumption.
Flows are summed over complete twelve-month blocks; a year's stock is
its monthly average divided by that same year's GDP. The headline is
the median annual ratio from m240 to m2400, not the ratio of medians.
The seed-0 old-city window is m2400–3996. All annual observations are
retained beside this note; the monthly files and logs stay in scratch.
LQ1's seed-0 **main headline** used the longer m240–3996 window (314
annual observations); its prototype comparisons already used m240–2400
(181). We retain the full-window convention as a fifth table row, rather
than attributing a changed window's effect to main. The year ending
m2400 belongs to both the common and old-city windows.
Annual audit diagnostic columns retain the maximum absolute monthly
error, rather than summing relative errors. Both money laws are checked
against each original monthly observation.

`run.ps1` compiles private observation copies of three files into
`target/fortune-spending/classes`; `prepare.py` refuses moved source
anchors. The copies add callbacks to `Household.plan`, the actual
`HouseholdBalance.takeLuxuries` debit, and the pure `mealsWanted` quote.
The native player, audits, laws and thresholds are retained. Scratch
round trips use slot 10 alone. `FortuneRun` exits after the requested
audited primary month, so this is a measurement receipt, **not a full
LongPlaytest harness verdict**. No game executable or real saves folder
is opened. PIDs and the immediately preceding committed-memory readings
are recorded; JVMs start serially on the laptop below 80% committed.
The final runs allow an 8GB heap, with the repository's diagnostic
GCLocker options. A 3GB pilot was retained after progress slowed sharply
around m2000; it supplies an independent byte-comparison control for
the observation/quote hooks, not a completed old-city result.
The later source diagnosis identifies the native 13-month map-layout
watch at m2001–2013; progress recovers after it. The slowdown was not
evidence of heap pressure, and restarting for a larger heap was not
necessary to clear that scheduled work. No watch is disabled.

The plan callback retains the actual `F × .0033 × W` and the household
weight at that instant. `W` is the **positive part in each cell** of
savings + converted foreign holdings + marked government paper + marked
bonds − revolving debt. It omits shares, homes, cars, student debt and
mortgages. This is the wealth base that the spending rule reads; it is
not total household net worth. `bookNetWorth` in the raw column names
is the model's unfortunately named `totalNetWorth()`: savings minus
revolving debt only. Neither is compared with the Fed's full net worth.

The source is `Household.plan`: K=.0033W and
F=clamp(1−real deposit rate, .5, 1.5). The counter wants F×K plus
.5 of the remaining surplus; meals already want .5×F×K plus .25 of
that surplus. The proposed .4 is a fraction of the counter's **one**
wealth term, not of all household consumption or of the combined 1.5
counter-and-meal terms. Native credit, shortage and savings-cushion gates then
limit what can actually be paid. The grocery/income path is retained;
this study does not remove an existing duplicated desire while claiming
only to change the destination of a payment. The 1.5 total here is for
the discretionary counter/meal channels: the existing grocery **desire**
also contains K. It is not counted as another observed wealth payment;
its income/quantity/price mechanism is a separate reconciliation in PCB1.

The purchase callback records each actual cell bill. Attributing a bill
between wealth and surplus pro rata to that cell's two planned terms is
an explicit convention for fungible money. It is not an observation of
which asset paid for a particular piece. The sum must match the native
counter's paid total. It avoids LQ1's stricter-than-native lockout gate:
the model refuses a completely shut-out cell, while the old probe also
excluded a partially shut-out one. Planned money and gated money do not
become a payment merely because a gate passed them.

The native accounts include booked Retail, BusinessServices, Luxury
Retail, Restaurants, Refining household sales and RealEstate rents/
parking in C. The live counter and meal payments are already represented
there; adding them again would double count. They are observed beside C,
with their statement/booking phase retained. For the **other booked C**
column, the counter component is the preceding month's actual counter
payment, not `SectorBooks.revenue()` (which can include scrap receipts).
The source call graph proves that this pinned fresh-game player never
reforms its currency; that condition makes the one-month reconstruction
valid in a common unit. A different player/main must renew that proof or
observe the household-sales statement directly. New flow claims must use
retained transactions, not closing holdings. The prototype's replacement
import calculation is a marginal, inventory-neutral procurement scenario
at the observed landed price, not a claim that that month's customs
imports equal that month's pieces sold.
The landed quote excludes domestic rail, port handling/dues and import
VAT, which are billed separately. The receipt left after the assumed
foreign procurement is **before** those domestic costs, payroll and
taxes, not net shop profit. These domestic payments and their subsequent
fuel/import/tax responses are held fixed or unmodelled in the side books.
On this main the source-origin condition holds: the counter uses
importable `Good.LUXURIES`; shops produce the distinct `LUXURY_TRADE`.
None of the 25 registered sectors, the default recipes or the reserve
offers wholesale LUXURIES. Manufacturing makes steel fabrications,
machinery and wire/cable, not that counter good. The landed quote thus
selects the world import boundary, not a competing local supplier.

### What moved since LQ2

The helper's source comparison finds `Household.plan`, `NationalAccounts`,
`EconomyManager`, `LuxuryCounter`, `Restaurants` and `LuxuryRetail`
unchanged since shipped 0.9.266 (`cde1165fc`). The background did move:
HF1's families keep jobless adults/children and their incomes; HCT1,
RES5 and HO2 change housing allocation, exits and stage-home trades;
EDU3/TG2 change attendance/wages; SW3/PFR1 change works and fuel freight;
MA2/MA3 change world-price chains and plant books; CBAC1 changes the
central bank's paper; DK1 changes exchange dust; MED2–5 change mortality
and treatment. LQ2's matched treatment figures were on its earlier
0.9.247 background, not a measurement of shipped .266. Its old wealth
labels were corrected in its notes. None of those old figures is silently
carried forward as today's result.

PW8 and LP1 were in flight when this snapshot was taken. These runs use
main, never either branch. **PW8's household power bill will move fixed
spending, liquidity and these budgets when it ships.** LP1 can also move
credit and the cities' paths. A later implementation must rebaseline
against its merged main instead of adopting LQ3's cities as pins.

## 2. The native cities and the original premise

The complete generated results are in `out/summary.json`, the annual
observations in `out/*-annual.csv`. The final tables give current C/GDP,
the counter, meals, the wealth term, the spending base and the target gap.
The reproducible `finding.py` comparison is deliberately red on native
main when the median C/GDP falls below 67.6%; it is a design target,
not a new conservation or save law.

The earlier seed-0 headline used m240–3996: counter payments 18.4%,
meals 7.8% and C 42.8% of GDP. In that **same window** today they are
8.145%, 4.143% and 35.910%. The counter is below BEA other goods'
9.528%, and meals are .988 times food services rather than about 1.9.
The low aggregate consumption premise remains, but an oversized counter
or meal bill cannot be assumed. These are changed background-city
outcomes, not an identified effect of any single intervening batch.
The formula comparison and differences in wealth attribution are stated
above; neither is concealed by changing the annual window.

<!-- LQ3 measurements -->

These tables are generated by [report.py](report.py); the retained
[annual observations, summaries and provenance](out/) are their source.

Median annual ratios; flows summed before division, stocks averaged. Source: the adjacent annual CSVs and summary.json. Percentages below are percentages of native GDP unless a column says otherwise. Separate component medians need not sum to 100%; the underlying monthly GDP identities are checked.

| city/window | C | counter paid | meals paid | desired wealth term | spending base, years GDP |
|---|---:|---:|---:|---:|---:|
| seed 0 | 34.622 | 7.797 | 4.018 | 8.232 | 2.047 |
| seed 1 | 34.670 | 7.273 | 3.640 | 7.543 | 1.906 |
| Rotterdam | 28.583 | 5.346 | 2.916 | 5.676 | 1.422 |
| seed 0, old | 37.524 | 8.729 | 4.361 | 8.888 | 2.228 |
| seed 0, LQ1 full-window convention | 35.910 | 8.145 | 4.143 | 8.530 | 2.112 |

| city/window | booked counter C | other booked C | other C required at 67.6%, fixed Y and unchanged booked counter |
|---|---:|---:|---:|---:|
| seed 0 | 7.778 | 25.689 | 59.822 |
| seed 1 | 7.230 | 26.952 | 60.370 |
| Rotterdam | 5.303 | 22.860 | 62.297 |
| seed 0, old | 8.750 | 28.862 | 58.850 |
| seed 0, LQ1 full-window convention | 8.100 | 27.558 | 59.500 |

Booked counter C uses the prior monthly payment, under the pinned original player's no-currency-reform proof. It excludes scrap sales; live payments are shown separately above. Present and required other C are separate medians: subtracting those displayed columns need not equal the median annual target gap.

| city/window | matched .4 booked counter | other C after fully reclassifying the paid diversion, fixed Y | other C required at 67.6%, that counter and fixed Y |
|---|---:|---:|---:|
| seed 0 | 3.374 | 30.948 | 64.226 |
| seed 1 | 3.175 | 31.551 | 64.425 |
| Rotterdam | 2.431 | 26.120 | 65.169 |
| seed 0, old | 3.604 | 34.036 | 63.996 |
| seed 0, LQ1 full-window convention | 3.442 | 32.391 | 64.158 |

This reclassification uses the previous month's paid wealth attribution for both sides, preserving native annual C and Y by construction. It is a phase-aligned component sensitivity, not a prediction of sales after changing desired shares or building services. The annual target gap is unchanged.

| city/window | paid wealth / counter bills, % | matched paid-diversion counter / native GDP | unconstrained frozen counter coefficient, fraction | meals / BEA food services, times |
|---|---:|---:|---:|---:|
| seed 0 | 95.242 | 3.376 | 1.239 | 0.958 |
| seed 1 | 95.015 | 3.181 | 1.329 | 0.868 |
| Rotterdam | 93.147 | 2.439 | 1.855 | 0.695 |
| seed 0, old | 97.972 | 3.615 | 1.093 | 1.040 |
| seed 0, LQ1 full-window convention | 97.085 | 3.445 | 1.175 | 0.988 |

| city/window | DPI | fixed-Y gap to 67.6% | net new fully domestic C needed | C after fees-only bridge | C after gross social-service bridge (not BEA PCE) |
|---|---:|---:|---:|---:|---:|
| seed 0 | 31.510 | 32.978 | 101.783 | 36.288 | 43.151 |
| seed 1 | 31.183 | 32.930 | 101.636 | 36.322 | 43.705 |
| Rotterdam | 28.799 | 39.017 | 120.424 | 29.613 | 36.372 |
| seed 0, old | 33.584 | 30.076 | 92.827 | 39.410 | 47.150 |
| seed 0, LQ1 full-window convention | 32.590 | 31.690 | 97.809 | 37.624 | 44.869 |

| city/window | investment / GDP | government / GDP | net exports / GDP | NX after fixed-Y C/NX shift (unfunded accounting option) |
|---|---:|---:|---:|---:|
| seed 0 | 6.136 | 12.103 | 41.665 | 12.746 |
| seed 1 | 11.656 | 12.396 | 37.998 | 7.757 |
| Rotterdam | 12.199 | 11.285 | 45.198 | 9.133 |
| seed 0, old | 2.018 | 13.906 | 46.109 | 16.419 |
| seed 0, LQ1 full-window convention | 2.766 | 12.966 | 43.619 | 15.020 |

| city/window | matched paid debit released | .6 of desired wealth term | additional meals, generous upper bound | cash retained with meals | all-local C/new GDP | all-travel C/new GDP | mixed C/new GDP |
|---|---:|---:|---:|---:|---:|---:|---:|
| seed 0 | 4.454 | 4.939 | 3.282 | 0.645 | 33.750 | 35.471 | 34.123 |
| seed 1 | 4.044 | 4.526 | 3.480 | 0.442 | 34.102 | 35.316 | 34.422 |
| Rotterdam | 2.958 | 3.406 | 2.508 | 0.330 | 28.103 | 29.097 | 28.269 |
| seed 0, old | 5.104 | 5.333 | 4.031 | 0.169 | 36.550 | 38.301 | 36.972 |
| seed 0, LQ1 full-window convention | 4.749 | 5.118 | 3.667 | 0.427 | 34.925 | 36.731 | 35.362 |

The local/travel/mixed arms retain zero released household cash at the matched transaction. The cut-only arm retains the whole released-debit column. These side books recognize live payments and marginal procurement simultaneously at current quotes, using native C/GDP as a reference baseline. Native counter statements lag those payments by one month: the scenario ratios are illustrative sensitivities, not booking-aligned annual replacements or played economies.

| city/window | total meals at generous bound / native GDP | bound meals / BEA food services, times |
|---|---:|---:|
| seed 0 | 7.781 | 1.855 |
| seed 1 | 7.223 | 1.722 |
| Rotterdam | 5.276 | 1.258 |
| seed 0, old | 8.510 | 2.029 |
| seed 0, LQ1 full-window convention | 8.159 | 1.946 |

| city/window | neutral local receipts | neutral travel | neutral travel / BEA gross outward travel, times | 75/25 world cash change (negative means retained in city) |
|---|---:|---:|---:|---:|
| seed 0 | 2.061 | 2.461 | 2.959 | -1.327 |
| seed 1 | 1.845 | 2.207 | 2.653 | -1.200 |
| Rotterdam | 1.384 | 1.578 | 1.897 | -0.825 |
| seed 0, old | 2.265 | 2.846 | 3.422 | -1.570 |
| seed 0, LQ1 full-window convention | 2.120 | 2.665 | 3.205 | -1.471 |

Neutral preserves the former foreign payment and household debit under zero-new-import local services, so C and GDP are unchanged in its fixed books. It does not establish a household wealth bound.

| city, endpoint | cut-only cash accumulated since m2 / native endpoint-year GDP |
|---|---:|
| seed0, m2400 | 1.824 |
| seed1, m2400 | 1.903 |
| rotterdam, m2400 | 1.585 |
| seed0, m3996 | 1.111 |

This is accumulated released cash with the native path otherwise fixed. It is not a simulated wealth path, an annual median, or an addition normalized by the candidate economy's GDP.

| seed 0, year ending | C/GDP | counter/GDP | meals/GDP | desired wealth/GDP | spending base/annual GDP |
|---|---:|---:|---:|---:|---:|
| 240 | 36.643 | 6.301 | 1.258 | 6.101 | 1.611 |
| 600 | 28.743 | 4.752 | 2.314 | 4.197 | 1.016 |
| 1200 | 38.012 | 9.905 | 4.952 | 9.705 | 2.471 |
| 2400 | 41.676 | 9.057 | 4.665 | 9.552 | 2.453 |
| 3996 | 32.908 | 7.406 | 3.702 | 7.712 | 1.917 |

<!-- /LQ3 measurements -->

## 3. Reality: what the missing consumption contains

The retained [BEA function extract](real-functions.csv) and
[sources, licences and definitions](sources.md) make the comparison
reproducible. The major functions, as shares of 2025 GDP, are:

| function, NIPA 2.5.5 | GDP share |
|---|---:|
| food and beverages at home | 4.94% |
| clothing and related services | 1.89% |
| housing, utilities and fuels | 12.45% |
| furnishings, equipment and household maintenance | 2.65% |
| health | 14.25% |
| transport | 6.02% |
| communication | 1.15% |
| recreation, goods and services | 6.34% |
| education | 1.21% |
| food services and accommodation | 4.85% |
| finance and insurance services | 5.34% |
| other goods and services | 4.38% |
| net foreign travel/expenditures abroad | 0.17% |
| nonprofit final consumption | 1.98% |

This is a disjoint function table. Do not add its recreation goods to
the counter's other goods, or its accommodation to food services twice.
The narrower product marks useful for the candidates are recreation
**services** $804.681bn/2.607% GDP; accommodation $201.843bn/.654%;
personal-care/clothing services $239.558bn/.776%; and gross outward
foreign travel $256.689bn/.832%. Repairs to motor vehicles are another
$283.802bn/.920% GDP, but the model's existing emergency repairs must
be netted out before calling all of that new consumption. Clubs, sports,
parks, admissions, museums and gambling alone are $520.496bn/1.687% GDP;
that narrower recreation basket aligns more closely with NAICS 71 than
all recreation services. Gambling is part of the statistical mark, not
a recommendation to make the city's service a casino.

BEA's 71/721/81 industries together produce gross output of **6.85% of
GDP**, add **3.94%** of GDP and pay **61.42% of their value added** in
compensation (2023–25). Their household-facing part is smaller than all
their output. They can support a meaningful local service economy, but
cannot justify arbitrarily assigning the entire missing C/GDP gap to
those three industries. A sold service needs people, premises, inputs,
a buyer and a payment; it is not an accounting plug.

The wealth literature also sets a limit on the inference. The Fed's
recent aggregate MPC is about 2.7 cents a dollar a year, with much higher
responses for less affluent households and housing than for equities.
The game's simple annual stock term is 3.96 cents before its rate
factor. Its existing additional half term for meals makes 5.94 cents of
desired spending across those two channels. Keeping the aggregate
stock rule while changing destinations is a bounded design experiment.
Dividing other-goods consumption by an estimated total wealth effect
does **not** estimate a marginal propensity to buy those goods; .4 is a
scenario to test, not a coefficient established by BEA or the papers.

## 4. The three candidates and the prototypes

Every arm is opt-in through `prototype.py --arm`; baseline changes no
book. All arms use the same measured monthly cities, prices and people.
The diversion is **.6 of actually paid wealth-attributed counter bills**,
not .6 of an unfunded wish. The larger `.6 × wealthPlan` is retained
beside it. A permanent split of the full desired term must arrange
capacity/liquidity for that larger number too; a matched paid-payment
experiment alone does not establish it.

The side books assume simultaneous recognition of that live payment and
its marginal procurement at the observed current quotes. They apply the
shocks to native C/GDP as a reference baseline; native counter statements
book the bill one month later. Annual scenario ratios are **illustrative
sensitivities**, not booking-aligned replacements of the transactions in
those reported annual accounts. The paid .4/inverse-share diagnostics
and the total-meal bound likewise measure live-payment scale against
native GDP, rather than exact booked-C components. The separately
reconstructed other-booked-C table retains its actual statement phase.
The separate .4 **component reclassification** uses that same phase on
both sides and holds native C and Y fixed; it is not the service/travel
production scenario or a prediction from changing the desired share.

### Services the city makes

The `local` arm replaces the matched debit with local service receipts.
Household cash retained is zero at that transaction; the old shop loses
the receipt less avoided foreign procurement, and local sellers receive
the whole replacement payment. With no additional imported inputs in
this upper domestic-output arm, GDP rises by the avoided imports while
C is unchanged. Wages, profits and household receipts later return some
of that money. Thus a matching immediate debit is necessary but is
**not sufficient** to keep the long-run household pile bounded.

Useful goods are ordinary recreation, short stays/accommodation and
personal/household care and repair, with 71/721/81's distinct payroll and
input books. A single undifferentiated luxury-service price must not
give accommodation the personal-care industry's labour intensity. The
existing BusinessServices sector sells emergency repair/replacement
services; it is not an empty household-services account. Existing care,
childcare and paid repairs must not be charged again.

### The tables, through MEAL_SHARE_OF_WEALTH

The `meals` arm asks the original model's **pure quote**, at the original
struck meal price, after raising the wealth share from .5 to 1.1 and
temporarily restoring the exact cash released by the counter cut.
Every modified double is restored in `finally` before normal simulation
continues. The native lockout/shortage/liquidity/cushion gates, citywide
appetite cap and one citywide floor decide the extra units wanted.
These are quotes in the original played cities, not new cities with
more restaurants or a changed price.

The reported additional spend is a generous **fixed-price turnover
upper bound**: the alternative quote limited by nominal seats, less
native served meals, valued at the observed price and capped by the
released debit. It even admits the native queue that had gone unserved;
those transactions cannot all be attributed to the new dial. Staffing
and food supply can only reduce this bound. A miss means the .5→1.1
quote plus released cash cannot replace the drain in that observed state
at that price, even after relaxing supply to nominal seats. It is not a
general impossibility result: different prices or a changed path may
change revenue and gates. New kitchens still need a played supply/price
experiment and a food-services scale check; the old study's 1.9-times
statement is not sufficient. The meals arm's GDP calculation also assumes
no new imported food or pantry depletion, an optimistic upper domestic-
output scenario; actual imports/inventory must be booked in a real run.

### Travel abroad

The `travel` arm sends the matched payment abroad. It books both C and
imports, with no local production claim. Compared with the original
imported goods purchase, the city's GDP loses the receipt less foreign
procurement under the stated fixed-domestic-payment scenario;
the household's immediate cash debit remains the same. Its foreign
payment also removes money from the domestic pools, which local services
do not. It is the cleanest external outlet when domestic capacity is
short, but treating all the diverted wealth term as holidays can greatly
exceed the real gross-travel mark. Net travel's .17% GDP is the wrong
ceiling for residents' gross payments: visitors' spending is subtracted
in that net line.

`mixed` is a sensitivity arm, **75% local / 25% abroad** of the released
paid debit; `cut-only` leaves all of it with households. These percentages
are explicit scenarios, not measured preference parameters. The side
ledger names households, old retailers, local sellers and the world;
their cash changes sum to zero. Its C/I/G/NX changes must reproduce the
new GDP exactly. Those identities test the prototype's accounting, not
the native simulation under a newly built service economy.

`neutral` adds a stricter accounting control: send the former foreign
procurement abroad and the remaining receipt to local services. With
zero new service imports, both the household debit and the external
payment match the original, and C and GDP are unchanged. This is not an
estimated preference or a proof about household wealth. The table prices
the travel it requires against the real gross-travel mark. Local services
with imported inputs could require less travel, but their actual import
content must be built and measured, not invented to make the split fit.
The 75/25 arm can retain more money **in the city** than the original
goods purchase even while household cash retained at the first payment
is zero. These are different stocks and different conditions.

For clarity, D is the matched released debit and q is the boundary
procurement quote divided by the paid unit price, capped at 1. The
report retains q's range and how often that cap is used. These are the
side-book changes; old retailers' cash changes by −(1−q)D in every
nonbaseline arm, before the unchanged domestic bills described above.

| arm | household cash retained | local receipts | world cash change | change in C | change in GDP |
|---|---:|---:|---:|---:|---:|
| cut only | D | 0 | −qD | −D | −(1−q)D |
| local | 0 | D | −qD | 0 | qD |
| travel | 0 | 0 | (1−q)D | 0 | −(1−q)D |
| meals, paid bound L | D−L | L | −qD | L−D | L−(1−q)D |
| 75/25 mixed | 0 | .75D | (.25−q)D | 0 | (q−.25)D |
| same external payment | 0 | (1−q)D | 0 | 0 | 0 |

## 5. What consumption at 67.6% would require

Let current annual GDP be Y, consumption C, and t=.676. The gap measured
against today's output is **tY − C**. If net new household spending is
fully imported, it raises C and imports together, so that is the amount
needed at unchanged Y. If it is fully domestic with no new imports and
all other spending fixed, it raises Y too: the amount is
**(tY − C)/(1−t)**. For an imported share m of the extra consumption,
the denominator is **1−t(1−m)**. These are accounting scenarios, not
predictions with an estimated multiplier or financing supply.

For the question about **other** consumption, let B be the booked counter
component. Other C is C−B now and must be **.676Y−B** at fixed Y and an
unchanged counter. The second table measures both amounts. Redirecting D
from the counter to another consumption category increases both other C
and its required level by D; it does not close their difference. These
component calculations use booked B, while the paid-diversion experiments
use actual household bills and current procurement/meal quotes.
The phase-aligned .4 table measures those new component levels directly,
rather than adding or subtracting separately reported medians.

Output need not grow if other final demand falls. At fixed Y, an equal
value can instead move from I, G or NX to C. The table's C/NX sensitivity
leaves NX = NX−(tY−C); it is an accounting residual, **not a funded
prototype**. Redirecting exports forgoes foreign receipts, cutting
investment forgoes future capacity, and reducing public provision costs
its services. Households still need income/financing and output they
can consume: the city's industrial exports cannot simply be renamed
household services. PCB1 must price that reallocation as well as new
output/imports. The fully domestic amount above holds I, G and NX fixed;
it is not a claim that GDP must double under every way of meeting the
target.

Replacing an already paid counter bill changes no total C. Local
replacement raises Y and **lowers C/Y**; travel replacement removes the
old receipt less foreign procurement and raises C/Y slightly. Neither fills a
large missing consumption gap. Funding net new C out of earnings,
credit or additional wealth is a separate economic choice; it cannot
be hidden inside a reallocation that claims to keep total spending fixed.

The accounts boundary matters before choosing that new spending. In
the game public health, schools and transit are inside G at provision
cost. BEA includes third-party purchases on households' behalf, but
**excludes direct provision at government-owned facilities**. Moving
all the game's public costs into C would therefore give a different
social-consumption measure, not BEA PCE. The tables report two explicit
fixed-Y sensitivities: move only household fees from G to C, or move
gross health/education/transit output from G to C. In both, C+G and GDP
stay unchanged; fees are never added on top of gross costs. Neither
scenario is silently adopted as the correct national-account boundary.
Market purchases from government enterprises can be PCE; public
ownership alone does not exclude a household's paid fare or fee. That
makes the retained fees worth reconciling, without moving the whole
tax-financed service to C.

Other real candidates found in the crosswalk are owner-occupied housing
services, communications, household repairs, private health/education
and financial/insurance services. Owner rent alone is **$2,521.870bn /
8.172% GDP** in BEA; imputation raises C and GDP but drains no household
cash. Car purchases are also absent from the game's C sum despite their
cash payment. Home purchases and mortgage principal must stay outside
C; interest must not become a fictitious service fee. Health premiums
are financing transfers, not another copy of the care output. These
items need measured, mutually exclusive account definitions before any
promise of a 67.6% calibration. Public provision and the city's unusually
large investment/export shares can also make a lower C/Y economically
coherent. 67.6% is the requested US comparator, not a universal city law.

## 6. The calls for Jerus

The final recommendations use the measured tables; each choice below
states the cost and remains his call. No question is waiting on him.

**★1 — Build a real local-service destination and an outward-travel
destination before changing the split. Recommended.** Recreation,
accommodation and personal/household care need distinct cost books; the
gross 71/721/81 mark is 6.852% GDP across all buyers, not a licence to
assign all of that to residents. Travel needs its own foreign settlement,
with .832% GDP as the gross-resident comparison. The cost is LQ4's large
producer/save batch and LQ5's medium money/save batch. An all-local
replacement preserves the first debit but returns wages/profits locally;
all travel exports the whole payment and can exceed that real travel
scale. The 75/25 arm prices one mixed alternative; it is not an estimated
preference or the recommended fixed split. Choose the paid portfolio on
the resulting capacity, input imports and wealth path.
Use the neutral arm as an external-payment control: its required travel
can be much larger than .832% GDP. Matching only the household debit
can reduce the city's old import drain; matching that drain with travel
alone can oversize holidays. A local input book must price the trade-off
before promising that a particular mix will control household wealth.

The common-window matched release is **2.958–4.454% of native GDP**,
against **3.406–4.939%** for .6 of the desired term. In the zero-new-import
neutral control, local receipts are 1.384–2.061% and travel 1.578–2.461%
of GDP; that travel is **1.90–2.96 times** the gross real mark. The 75/25
arm instead retains .825–1.327% of GDP in the city at the world boundary.
These are measured costs of the scenarios, not an estimated household
preference or an acceptable long-run wealth result.

**★2 — Keep MEAL_SHARE_OF_WEALTH at .5 while building those destinations.
Recommended.** Raising it to 1.1 is the explicit tested alternative. Its
generous turnover bound is in the table, including any old unserved queue;
assigning the whole release to meals requires both the missing paid
turnover and a played restaurant/input/price expansion. The cost of
keeping .5 is that meals cannot be claimed as the new drain. The cost of
the higher share is more restaurant output, food and labour, with no
guarantee that funded demand or a realistic food-service share supports
it. It must not silently enlarge the discretionary 1.5-term desired
wealth budget while also adding services/travel.

At the generous bound, total meals reach **5.276–7.781% of native GDP**
(1.258–1.855 times real food services), yet households retain a median
**.330–.645% of GDP** per annual window. Across all three cities, 5,484
of the 8,083 months from m240 onward still retain released cash. More
meals alone do not provide the measured full replacement at these quotes.

**★3 — Recalibrate the activation share on merged main; do not promise
an unconditional .4 today. Recommended.** The table gives both the
matched paid-diversion counter and the unconstrained frozen coefficient
that would match other goods at today's GDP. These invert a fixed paid
attribution; they do not predict what changing a desired share will do
to capacity-limited sales. A diagnostic above 1 means the
uncut counter is already below that product mark. Local replacement
also changes the denominator, so even a share inside 0–1 needs the new
played economy. The cost is delaying the full split until LQ6 can show
funded destinations, product shares and the existing wealth bound.
Choosing .4 regardless buys diversification at the cost of a smaller
other-goods counter; choosing a cut without replacement retains the
released cash shown in the negative control. Neither is a proven way
to stop the pile growing. Retain the old effective share during an
unfunded capacity ramp.

The matched paid .4 counter is only **2.439–3.376% of native GDP**;
the frozen coefficients at the other-goods mark are **1.239–1.855**,
all above the existing share of 1. A cut without replacement accumulates
**1.585–1.903 years of endpoint-year native GDP** in extra household cash
by m2400 under the fixed-path control. Neither diagnostic is a forecast
from changing the desired share.

**★4 — Reconcile the consumption boundary before funding a 67.6% target.
Recommended.** PCB1 is a medium study, independent of constructing the
destinations. The fee-only and gross-public-service sensitivities quantify
what relabelling could do; only a valid sale/account correction belongs
in BEA PCE. Owner-equivalent rent is a real additional accounting
candidate, but no cash drain. Already paid cars and financial services
need a once-only flow reconciliation. The cost is another bounded study
and its resulting accounting work; accepting the present boundary costs
continued noncomparability with US PCE. Moving all public costs to C is
the cheaper calculation and the wrong BEA definition.

The fee-only sensitivity raises C to **29.613–36.322% of GDP**; even the
gross social-service bridge gives only **36.372–43.705%** and is not BEA
PCE. Owner-equivalent rent's real 8.172% GDP mark offers no cash drain.
Those quantities price why an account reconciliation is useful and why
it cannot substitute for the drain's production and payment books.

**★5 — Treat the residual consumption gap as a separate income/output
choice, not as the remainder of the wealth split. Recommended.** The
fixed-Y/imported and fully domestic amounts are reported separately.
New domestic spending raises its own GDP denominator; adding merely
the fixed-Y gap as domestic services misses the target. The cost of
forcing 67.6% is financing and delivering that much additional household
consumption through new output/imports or a shift from other final
demand, with employment, trade and income consequences beyond LQ3.
Keeping a more export-oriented city's lower share costs giving up a
US national calibration target, not a conservation law. PCB1 must price
those alternatives before a later budget calibration is queued.

Other booked C is **22.860–26.952% of GDP**, against **59.822–62.297%**
required at an unchanged counter and GDP. After the phase-aligned .4
paid reclassification, the required other C is **64.226–65.169%**; the
annual gap remains. Financing it with new imports needs **32.930–39.017%**
of native GDP; fully domestic new output with I/G/NX fixed needs
**101.636–120.424%**. A fixed-Y shift from NX leaves the table's
7.757–12.746% residual, but still owes household financing and usable
output while forgoing foreign receipts. All these ranges are the three
common-window annual medians, not interchangeable sums of medians.

## 7. Proposed batches

The proposed rows and their acceptance laws follow the final calls.
They are publisher input in `docs/queue/LQ3-ship.md`, never direct
edits to QUEUE.md. The drain is built and proved before the counter's
share is cut. No row is implemented by this study.

### PCB1 — Consumption on one boundary, a study

**Size:** one builder, medium study, docs/prototypes only; independent of
building the drain. First reconcile a year's native C/I/G/NX with the
BEA functions: already paid car purchases, bank/service fees, emergency
repairs, the public/private health/education boundary, owner-equivalent
rent, consumer-price sales/import taxes and household income financing.
Measure present payments before
proposing a new budget. Price an imputed owner service at the same
property/quality's rental equivalent, with its matching output/income
entry and no cash transfer. Measure gross rather than net foreign travel.
End in bounded accounting/budget implementation rows, not a plug that
forces every export city to the US consumption share.
Price output reallocation and its lost exports/investment/public service
alongside the fixed-other-demand domestic and imported additions.

**Checks:** reproduce every existing payment from retained flows, reconcile
the entire annual GDP identity, show each category once, and distinguish
an account correction, an imputation, a transfer and new production.
Private prototypes must name counterparties and financing. This study
owes no model ensemble or save migration. Its result constrains any
income-budget calibration used with the wealth split.

### LQ4 — Household services the city makes

**Size:** one builder, large model batch in three parts: the producer and
budget interface; saved flows and accounting; caused checks and generic
sector presentation. After the ★ service choice, add a household-services
producer with separately costed recreation, accommodation and personal/
household-care lines, using the 71/721/81 marks. Append sector/building ids;
never repurpose BusinessServices or renumber the registry. Account for
household receipts, each line's inputs, utilities, compensation, profits,
capacity, staffing and prices. Deduct only funded, delivered services;
record the household debit and seller credit in the same phase. Existing
care/repairs cannot be sold a second time. Preserve the real-rate factor,
credit/shortage gates and savings cushion. Add the destination facility
before activating a lower counter share; no cash is destroyed for an
unfilled service order. Leave a measured interface for the common budget
that LQ6 activates, rather than a second independent claim on its cash.

**Checks:** caused empty/part-filled/full service markets; rich and poor,
partly/fully shut-out and going-short cells; price/capacity/staff/input
limits; household debit = seller receipt; all native MoneyAudit and GDP
identities; default and moved-denomination twins. SaveFileCheck,
ReadPathCheck and ReloadCheck retain the actual paid flows/lines and
next-month continuation. Apply the old-saves rule to the chosen encoding,
without conversion code. Name a HouseholdServicesCheck plus the existing
household, GDP and save harnesses. Expect ALL and a money/save review;
run the 80 if its default trace moves. Do not infer a safe wealth path
from the accounting prototype.

### LQ5 — A household's travel abroad

**Size:** one builder, medium money/save batch, after LQ4's budget interface.
Add a separately retained household service-import payment, expressed in
home currency at the actual exchange rate. Its flow debits the household,
names the foreign recipient, records C **and** imports, and participates
in the exchange settlement and both money audits. It is not domestic
tourism output and not a purchase of foreign financial assets. Expose
desired, funded and paid travel separately. Build the destination before
the share cut; its activation and common envelope are LQ6's. Save actual
last-month payments and any persistent allocation state, including their
history and redenomination. Do not touch LP1's package/servicing machinery.

**Checks:** a caused outward payment at a moved rate; C and imports rise
equally with no invented domestic value added; empty/poor/locked/short
households pay nothing; funded payments respect the existing cushion;
all household/pool/cross-border books close; save/load and next-month
continuation, denomination and real-rate response. A TravelCheck owns the
mechanic; GDP, household, foreign, exchange and save harnesses cover its
seams. Expect ALL and a money/save review; ensemble only on a moved trace.

### LQ6 — Split the wealth term, with the drain beside it

**Size:** one builder, medium integration/calibration batch after LQ4 and
LQ5, and the ★ portfolio decision. One per-cell envelope allocates the
wealth term once: about .4 to the counter and the chosen remainder to
services/travel, **retaining the existing .5 meal term unless separately
decided**. Keep the .0033 stock coefficient and real-rate response. Keep
income-financed surplus separate; the dead-surplus/grocery duplication
must not be silently changed with a wealth-allocation dial. During a
capacity ramp, return unfilled destination allowance to the established
counter where it can actually be spent, or retain the old share until
replacement is funded. Display the effective paid allocation; a .4 wish
with unpaid services is not a successful .4 paid portfolio. Price any
income-budget correction only after PCB1 reconciles the categories.
The .4 is a switched treatment, not an unconditional acceptance target:
complete PCB1's boundary reconciliation, then remeasure the counter
against the matched other-goods boundary on
merged main. Activate only the supported split. If today's uncut counter
already lies below that product mark, retain its share while testing the
destinations; do not cut it further merely to reproduce LQ1's old ratio.

**Checks:** the same caused households at both sides of every gate and
capacity threshold; no double claim on cash; desired shares conserve
the envelope exactly: counter + services + travel = F × .0033 × W,
with meals = .5 × F × .0033 × W separately. Keep the .5/.25 surplus
terms. The alternative 1.1 meal prototype must not be activated beside
the same .6 services/travel remainder. Paid transfers have named recipients and actual service
delivery; rate response, denomination, save/load and continuation remain
green. A WealthBudgetCheck causes ample capacity and funded counter
spending before demonstrating a cut-only negative control and
the funded replacement. Re-run LQ3's three paths and old-city window,
then the final model's 80: both money audits and F1 stay hard stops;
retain the existing wealth-bound/turn-back law and compare the measured
spending-base path with current main before calling the pile controlled.
If local income/import feedback raises it, mend the allocation or keep
the old share; do not weaken a bound or waive a conservation/save check.
Before activation, declare the counter-product crosswalk and externally
justified scale tolerance/window rule. Show paid counter/GDP on current
main and the candidate across all three paths and the old-city window,
using the candidate's GDP. Reject or defer a split that materially worsens
an already-on-mark counter; preserved cash alone cannot pass this law.
Expect ALL, a money/save review and the authorized box gate/dry-run flow.

## Reproduce

First run the repository's guarded `./batch-check.sh --fast` through
Git Bash with the main data paths in JDK_JAVA_OPTIONS. Reproduce this
archive in a scratch checkout of main `415946a50`, with this study folder
copied beside that source; the runner refuses a different model base.
Its booking/no-reform proof is specific to that source and original
player. Measuring a later main requires renewing those source proofs,
not merely changing the pin. Then from the repository root, one call/JVM
at a time, with fresh output names:

```powershell
powershell -NoProfile -File docs/studies/fortune-spending/run.ps1 -Compile -Name seed0 -Seed 0 -Months 4000
powershell -NoProfile -File docs/studies/fortune-spending/run.ps1 -Name seed1 -Seed 1 -Months 2400
powershell -NoProfile -File docs/studies/fortune-spending/run.ps1 -Name rotterdam -Seed 0 -Earth Rotterdam -Months 2400
python -I docs/studies/fortune-spending/report.py target/fortune-spending docs/studies/fortune-spending/out
python -I docs/studies/fortune-spending/finding.py docs/studies/fortune-spending/out/summary.json
python -I docs/studies/fortune-spending/prototype.py target/fortune-spending/seed0.csv --arm mixed --out target/LQ3-mixed.csv
```

The finding command is expected to return 1 for a target miss. Its
comparison does not amend any game check. The report/prototype commands
return 0 only when their money, observation and accounting checks hold.
`report.py --city seed0` can validate a completed case while the other
serial runs finish; the published report uses all three cases.
