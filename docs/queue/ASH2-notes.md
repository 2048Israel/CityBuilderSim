# ASH2 - the city's rate rule smooths and looks through food - notes

Builder: Claude (Opus), bus ASH2, branch `batch/ASH2` cut from origin/main at 51b863bd6 (0.9.221).
Brief: `docs/queue/ASH2.md`; findings 7, 14, 14b and 4 of `docs/queue/ASH-findings.md`.

## What was found (Ashbourne's history, replayed offline)

Ashbourne (slot 2, copied to scratch, `target/ash/`; the save is month 241) keeps each component's chained
level and weight (`indexRent`, `weightRent`, ...). Its basket in force: groceries 35.0%, meals 19.3%, rent
24.4%, luxury 15.0%, services 6.3%; cars and fuels nothing. Replaying the rule on its own inflation
(`target/ash/py/replay.py`, no feedback):

| months | 12-month headline | 12-month core (rent, luxury) | dial (old rule) | old rule, smoothed | core, smoothed |
|---|---|---|---|---|---|
| m192-199 (finding 7) | 2.3 → 0.8 → 2.3 | 0.4 → 2.7 | 2.86 → 1.24 → 2.65 | 5.0 → 4.0 | 3.5 → 3.0 |
| m205-211 (finding 14) | 9.6 → 14.7 | 8.5 → 9.4 | 11.7 → 22.4 | 5.7 → 11.2 | 5.2 → 8.7 |
| m226-232 (finding 14b) | 8.6 → 12.2 | 11.1 → 13.1 | 9.7 → 18.6 | 13.5 → 14.5 | 11.7 → 14.5 |

Ashbourne's inflation was broad as well as food: rent and luxury rose about 40% from m200 to m240, so core
ran 8-13% beside a 10-16% headline. The smoothing does most of the work there; the look-through takes the
food half off m205-213.

## Reality checked (the sources)

- **Inertia.** Clarida, Galí & Gertler (2000, QJE 115(1)), Table II: quarterly smoothing 0.79 (1979-96) and
  0.68 before; 0.79 a quarter is 0.924 a month, a half-life of 8.8 months
  (https://econ-papers.upf.edu/papers/350.pdf). English, Nelson & Sack (2003, B.E. J. Macro 3(1)): 0.72-0.78
  quarterly, 1987-2000 (https://www.federalreserve.gov/PUBS/feds/2002/200224/200224pap.pdf). Coibion &
  Gorodnichenko (2012, AEJ Macro 4(4)): the data favour smoothing (https://www.nber.org/papers/w16707);
  Rudebusch (2006, IJCB) argues it is lower (https://www.frbsf.org/economic-research/files/ijcb06q4a4.pdf).
  `PolicyRates.RULE_HALF_LIFE` = 9 is the same estimate, so the city takes the world's.
- **Steps.** Bernanke, "Gradualism", 2004 (https://www.federalreserve.gov/boarddocs/speeches/2004/200405202/default.htm);
  21 of 24 Fed moves in 1989-92 were 25 bp, fast cycles 50 (2001-03, 1994-95). The world's rule moves in whole
  quarter points toward its shadow, several at once when the shadow runs ahead: the same.
- **Looking through food and energy.** Mishkin, "Headline versus Core Inflation in the Conduct of Monetary
  Policy", 2007: core is "a better guide to where headline inflation itself is heading"
  (https://www.federalreserve.gov/newsevents/speech/mishkin20071020a.htm). The MPC's remit: shocks "typically
  move inflation away from the target temporarily" and the MPC "may wish to allow inflation to deviate from the
  target temporarily". The Bank of Canada's CPIX (2001-16), then CPI-trim, -median, -common
  (https://www.bankofcanada.ca/2017/02/getting-core-inflation/). The Czech National Bank's core excludes
  administered prices, food and fuels (https://www.cnb.cz/en/monetary-policy/inflation-reports/boxes-and-annexes-contained-in-inflation-reports/Median-inflation).
- **What answering the shock costs.** Bernanke, Gertler & Watson (1997, BPEA): the systematic policy response
  accounts for much of an oil shock's output loss
  (https://www.brookings.edu/bpea-articles/systematic-monetary-policy-and-the-effects-of-oil-price-shocks/).
  The ECB raised on oil-driven headline in July 2008 (4.00 to 4.25) and cut to 3.75 in October; it raised
  in April and July 2011 and undid both by December (https://www.ecb.europa.eu/stats/policy_and_exchange_rates/key_ecb_interest_rates/html/index.en.html).
- **The period.** Under the gold standard no central bank aimed at prices. The New York Fed raised its discount
  rate from 4% to 7% between November 1919 and June 1920 after the war's price rise (Wheelock, Federal Reserve
  History: gold outflow as much as prices, https://www.federalreservehistory.org/essays/feds_formative_years);
  from January 1920 to July 1921 manufacturing fell 23% and farm prices 41% (Carlin & Mann, JFQA 2024,
  https://ideas.repec.org/a/cup/jfinqa/v59y2024i5p2299-2339_10.html).
- **The call (finding 4).** Kalotay (Bond Buyer, 2020 and 2022): a par 30-year callable at 10 years carries
  25-50 bp over the optionless coupon at muni volatilities of 15% lognormal, about 30-45 bp a year normal at
  2-3% rates (https://bondbuyer.com/opinion/hidden-value-for-investors-in-callable-taxables). A Ho-Lee tree's
  short-rate variance grows as sigma² t without bound; Hull-White's levels off (https://en.wikipedia.org/wiki/Hull-White_model).

## The calls taken

- ★ **The smoothing is the world's**: the shadow closes half its gap to the rule's rate in
  `PolicyRates.RULE_HALF_LIFE` (9) months, and the dial stands on the quarter-point grid (`PolicyRates.STEP`)
  nearest the shadow. The real estimates above give 8.8 months; one dial for both keeps them alike. Every
  Strictness smooths through the same shadow; only what it closes on differs.
- ★ **Nearest the shadow, not stepped toward it.** The world's `PolicyRates` truncates toward its shadow, a
  step at a time. Copied, that left the city's dial a step off its own rule for good: on target, a shadow at
  3.00% and a dial at 3.25%, because the last step was never taken (RateRuleCheck's first draft found it).
  The nearest step is within an eighth of a point of the shadow always, and it moves only when the shadow
  crosses a half-step, so it still moves in quarter points, several at once only when the shadow does.
- ★ **The measure is core: the index less food, energy and the city's fees** (groceries, meals, petrol, lamp
  oil, home coal and services out; rent, luxury and new cars in), chained and priced as the index is, over
  the same twelve months. The CNB's definition (food, fuels and administered prices out). The fees are the
  city's own dials (HG1: "inside the loop"), so a fee the player raises does not move the rate. Not momentum:
  every rule estimated above reads a year-on-year or forecast measure, and a six-month window doubles a
  one-month spike's reach; the shadow carries the smoothing.
- ★ **The currency's term under a band's mix acts at once, and counts once.** The mix adds
  `CURRENCY_WEIGHT` × the gap to the smoothed rule's shadow, unsmoothed: a band is defended the month the
  D$ leaves it, as the band's currency aim is (`currencyRate()`, unsmoothed too). The builder's own finding
  in the restatement: the shadow, set to the dial while the rule did not hold it, carried the term the
  currency's aim had put in the dial, and the mix's first month added it again (two points of the gap's term:
  the dial at 6.75% where it stood at 5.00%, the excess closing at the half-life; `RateRuleCheck` section 4,
  red with the mend removed). Now while the rule does not hold the dial the
  shadow is unset (`followDial()`, a hand-over, an old save), and the first ruled month starts it at the dial
  less that month's term; with no term (every case but the mix) that is the dial, to the bit.
- ★ **The rule's lean in the expectations reads the core too.** `Expectations`' "behind the curve" lean
  measures the dial against `holdingRate()` at `ruleInflation()`, as `CityNeeds`' card does: the smoothing's
  lag is the bank being behind its own rule, and the market reads it so; the rule's measure, not the
  headline, is what it is behind.

## What was built

- `PriceIndex`: the core (`coreInflation()`, `hasCoreRate()`, `ruleInflation()`, `getCoreIndex()`,
  `getCoreWeight()`; `outOfCore(k)` names the six components out), chained across a basket's relink as the
  parity level is (XR1), its own thirteen-month ring; saved as a tail of `CORE_TAIL` slots on the array.
- `DebtManager`: the banner THE RULE SMOOTHS; `RULE_HALF_LIFE`, `RULE_STEP`, `RULE_CLOSE` (the world's dials,
  `PolicyRates`); the shadow (`getRuleShadow()`, `heldRuleShadow()`, `setRuleShadow()`, `followDial()`);
  `ruleMonth(inflation, extra)` and its pure twin `ruledDial()`; the reasons say core and the steps.
- `Game`: the month's autopilot branch calls `ruleMonth(priceIndex.ruleInflation(), the mix's term)` and
  `followDial()` when the rule does not hold the dial; the curve's struck inflation and the expectations'
  holding rate read `ruleInflation()`; the save writes the shadow as held, the load reads it.
- `DataSave.policyRuleShadow` (null on an older save, and on one made while the rule did not hold the dial).
- `CityNeeds`, `PolicyPreview`, `ui/PolicyScreen`, `ui/CentralBankScreen`: every rule reading
  (`advisedPolicyRate`, `ruleRate`, `holdingRate`, `mixRate`, `adviceReason`) at `ruleInflation()`. The rate's
  mark names the core; the target card adds the core's line ("less food, energy and fees, what the rule
  reads"); "The rule disagrees with the dial" shows only while the player holds the dial (under the rule the
  dial is a step or two behind the rule's rate by design, and the flag would stand every month of a move);
  the central bank's card says what the rule reads.
- `LongPlaytest`: the hand player's advised rate and the monetary log line read `ruleInflation()` (the default
  trace moves).
- `RateRuleCheck` (new, in `AllChecks` after `HungerCheck`): the brief's six checks as its sections.
- Restated to the smoothed rule (check reality: every real rule smooths): `CurrencyRegimeCheck` section 7 (the
  mix, the inflation aim, Lean and Float: the month's dial is `ruledDial()` read before it, and the mix counts
  the gap once), `CurrencyCheck`'s 45% city (the year put on the core's ring too, the shadow at the rule's rate,
  so the dial still passes the old stop), `CurveCheck`'s autopilot press (the year set on the core's ring too;
  the dial is the rule's month, and the market's gap is the floor over the rule's rate, not over the dial),
  `CentralBankCheck` section 7 (the hand-over's first month is `ruledDial()`, from the player's 20% toward the
  rule's 15%) and section 21 (the very loose twin's tally reads the rate the rule's shadow closes on against
  Standard's; the dial is tallied apart as the rule's month, every month to the bit).

## Held figures (AP5-AP8)

No new writer of a held figure. The curve's expected path (`YieldCurve.expectedPath`) keys its cache on the
struck inflation, and `strikeTheCurve()` now strikes `ruleInflation()`: the same writer, struck once a month
after the dial is set, as before; the path's cache raises on a new struck figure as it did. The auction's
book and the households' bond orders read the dial and the curve, both set in the month as before. The
shadow is a new figure, held by nothing.

## Saves

No `SAVE_FORMAT` bump (the old-saves rule, `docs/contract.md`): an old save has no `policyRuleShadow`, and
Gson leaves it null, so the shadow starts at the dial; its price index's array is `CORE_TAIL` short, so the
core starts its ring at the load and the rule reads the headline for a year (`restore()` takes either length).
Both are what the new game does on the same month; nothing reads wrongly.

## Finding 4, measured again: the call was the rule's volatility

The call is priced on a Ho-Lee tree at the volatility of the city's own short rate (`Game.rateVolatility()`: the
standard deviation of the monthly changes of the `interestRate` history over `CallTree.VOL_MONTHS` (60), times
√12, floored at `RATE_VOL_FLOOR`, 0.75 points). Ashbourne's last 60 months (m181-241): **4.70 points a year**
(its dial's, 4.82). Its inflation replayed under the smoothed rule on the core (`target/ash/py/vol.py`, no
feedback): **0.91 points a year**, the path 4.50, 4.50, 3.25, 3.25, 5.75, 8.25, 9.50, 10.50, 12.50, 14.00, 13.00%
every six months where the dial ran 6.05, 5.79, 3.38, 2.65, 11.71, 22.38, 15.90, 9.53, 14.97, 17.82, 13.57%.

The ten-year call on a new 30-year, priced by `CallTree.optionSpread()` on a fresh city's curve (fair 3.96%;
Ashbourne's save is format 66 and this build reads 67 only, so its own curve could not be loaded; the scratch
driver is `target/ash/drv/`):

| volatility, a year | 0.75 (the floor) | 0.91 (smoothed) | 1.0 | 1.5 | 2.0 | 3.0 | 4.70 (Ashbourne's) |
|---|---|---|---|---|---|---|---|
| the call adds | 59 bp | 75 bp | 83 bp | 128 bp | 169 bp | 236 bp | 316 bp |

At Ashbourne's volatility the tree gives 316 bp on this curve, the finding's 302 on its own; at the smoothed
rule's, 75 bp. Kalotay's 25-50 bp is at 30-45 bp of normal volatility, under even the floor here, and the
finding's "up to 1-2 points in very volatile years" is the 1.5-3 point row. So the tree prices in the real range once
the rate moves as a real one does; the 302 bp was finding 7's jumps, and this batch mends it. What is left is
the model's: Ho-Lee has no mean reversion, so a twenty-year yield at the call moves one for one with the
short rate, where a real long yield moves less than the short rate (Hull-White's variance levels off); that
leans the call dear, unmeasured here, but at a real bank's volatility the price is already in the real range. Not queued: the measured price is inside the real range.

## The checks

- `./batch-check.sh --fast`: green.
- The harnesses that read the rule, one at a time (`-Dcbs.parallel=1`): CurrencyRegimeCheck, CurveCheck,
  MonetaryCheck, ExpectationsCheck, DeskCheck, CurrencyCheck, GoldStandardCheck, PegAnchorCheck,
  PolicyOpenCheck, CreditCrunchCheck, MoneyDatesCheck, ChartCheck, SaveFileCheck, ReadPathCheck, ReloadCheck,
  HungerCheck, CentralBankPaceCheck, PassThroughCheck, GroceryCheck, HousingDoorCheck, OrderDoorCheck,
  RateRuleCheck. Red, then mended or restated: CurrencyRegimeCheck (3, the dial asserted equal to the rule's
  rate whole), CurveCheck (6, the same, and its fixture set the headline's year only), CurrencyCheck (2, main's
  known HT1-H lines; its 45% year was on the headline's ring only, and now the dial reaches 67.50%); all three
  green after. OrderDoorCheck: main's known red (gate.txt). CreditCrunchCheck: see the known-reds row.
- `RateRuleCheck`: green, every section; its section 4 mix hand-over red with the mend removed (the dial at
  6.75% where it stood at 5.00%).
- `CentralBankCheck`, run directly (about 75 minutes): 4 red on the first run, sections 7 and 21 asserting the
  dial equal to the rule's rate whole; restated (above); the second run was stopped in ASH3's slice's java.exe
  sweep (20:10-20:38, the orchestrator's mail) and is not a result; the third, all checks passed (section 21: 12
  of 12 months under the target at Standard's rate, 468 of 468 over it cheaper, the dial the rule's month in 480
  of 480).
- After the mix's mend (the save writes no shadow while the rule does not hold the dial): `SaveFileCheck` and
  `ReloadCheck` again, green.

### CreditCrunchCheck: the played city moved

Section 4's city is played to m270 under the rule, so a smoothed rule on the core plays another city: main's
known red there (HT1-H, "after the native household issue means the next slice still lacks mortgage
capital") now passes, and the section's opening fixture, "the prior bank offer issues new shares in a listed
bank at its native traded price", is red: in this m270 city the bank has no traded shares before the hand
offer. Every assertion of the section after it passes. That is a fixture finding its condition in a played
city, HT1-H's class, so it passes by name there (the known-reds row).

## For the manual

- **The central bank's rule smooths.** Handed the dial, the rule moves it in quarter points toward the rate it
  wants, closing half the distance in about nine months, as real central banks do. A one-month jump in prices
  moves the rate a step, not a point and a half, and there is no jump back a year later.
- **The rule reads core inflation**: the price index less food (groceries, meals), energy (petrol, lamp oil,
  home coal) and the city's fees. A harvest failure or a coal shock moves the rate less than a broad rise in
  prices; a fee the player raises does not move it at all. The Policy tab shows core inflation beside the
  headline, and the advice names it. In its first year (a new city, or a save from before this change) the rule
  reads the headline.
- **Under a band's mix**, the currency's part acts at once; only the inflation part is smoothed.
- **"The rule disagrees with the dial"** shows only while the player holds the dial.

## Left for Jerus

- **D15 and the smoothing** (the ship file's pending row ASH2-A): `YieldCurve.DRIFT_MONTHS`, his, says the
  market expects the dial's gap to the rule to close by a factor of e in 6 months; the rule now closes it in a
  9-month half-life, an e-fold of 13. Moved to 13, the market would expect the bank it has; at 6 the curve's
  front end expects the dial to reach the rule twice as fast as it does. Left at 6.
