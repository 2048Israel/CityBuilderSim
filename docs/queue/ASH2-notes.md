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
- **The market prices the bank's rule.** Broadbent (Bank of England, speech at NIESR with the Money, Macro and
  Finance Society, March 2022,
  https://www.bankofengland.co.uk/speech/2022/march/ben-broadbent-speech-at-niesr-in-partnership-with-the-money-macro-and-finance-society):
  the market prices the bank's known reaction function. The orchestrator's source for its call on ASH2-A (below);
  a rule that smooths is priced smoothing.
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
  red with the mend removed). The first mend took the mix's own term off the dial the currency's aim left, and
  the review (REV-ASH2 P1-2) found the hole: the gap moves, and with the world and the rule at 3%, a 1% term in
  the old dial and a 2% one today, it kept the dial at 4% where it belongs at 5%, so a rise in the gap was
  damped by the half-life. Now every month the rule does not hold the dial its shadow is the dial less the
  currency's term that month's regime put in it (`followDial(currencyTermInDial())`: a peg's, gold's or a
  band's currency aim's CURRENCY_WEIGHT × gap, the dial over the anchor's rate; nothing under the player's hand
  or the gold's defence), and the mix adds today's term to it whole. A hand-over (`setAutopilot`, off to on)
  still starts the shadow at the dial.
- ★ **The market prices the rule's own smoothing** (REV-ASH2's ASH2-A, the orchestrator's call; Broadbent 2022,
  above). While the rule held the dial, the curve's expected path closed the dial's gap to the rule by e in
  `DRIFT_MONTHS` (6, Jerus's D15) whoever held the dial, and the rule now closes it in a nine-month half-life,
  an e-fold of 13: the front end expected the bank to move twice as fast as it does. A market prices the
  reaction function it knows, so with the rule on the dial the path is the rule's own recurrence
  (`YieldCurve.ruledPath()`): from the rule's shadow, s(t) = s(t-1) + RULE_CLOSE × (R(t) - s(t-1)), R(t) the
  rule at the inflation expected t months on; what stands over the shadow today (the bank's floor over the
  dial, the dial's step, a mix's currency term) closes at `DRIFT_MONTHS` on top, as the tied case closes.
  `DRIFT_MONTHS` stays 6 and stays his, for a dial in the player's hand, whose path the market cannot know, and
  for a month the rule cannot hold the dial (a peg, gold under another aim, a band's currency aim, the first
  year of prices). Nothing is left of his to move. WHO HOLDS THE DIAL IS READ AS IT STANDS (REV-ASH2's second
  look): the first mend struck the shadow with the month's pair, so a dial taken by hand after a ruled month
  kept the rule's path, and one handed back after a hand's month kept the hand's, until the next month. Now the
  path asks `ruleHoldsTheDial()` (the autopilot, and `Game.theRuleCanHoldTheDial()`, the month's own branch)
  and the shadow as they stand at each reading.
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
  `ruleMonth(inflation, extra)` and its pure twin `ruledDial()`; the reasons say core and the steps. After the
  review: `followDial(term)` and `currencyTermInDial()` (P1-2); `setRuleSource()` and `ruleHoldsTheDial()`, who
  holds the dial now, and the live shadow, in both path caches' keys and choosing the path (`pathFor()`,
  `expectedPolicyPath()`).
- `YieldCurve.ruledPath()`: the rule's recurrence from its shadow (ASH2-A); `expectedPath()` and
  `DRIFT_MONTHS`' sentence now say they are the hand's path.
- `Game`: the month's autopilot branch calls `ruleMonth(priceIndex.ruleInflation(), the mix's term)`; a peg,
  gold or a band's currency aim `followDial(currencyTermInDial())` after setting the dial, the player's hand
  `followDial()`; the ruled branch asks `theRuleCanHoldTheDial()`, which the manager's rule source reads too;
  the curve's struck inflation and the expectations' holding rate read `ruleInflation()`; the save writes the
  shadow as held, and the load sets it whatever the save carries,
  a missing one as unset (P1-1: an initialised `loadGame()` reads into the managers it has, so the conditional
  kept the playing game's shadow).
- `ui/FinancesScreen`: the curve's and the expected path's (i) and the card's line say the autopilot's dial is
  priced on the rule's smoothing, a dial in the hand on `DRIFT_MONTHS`.
- `DataSave.policyRuleShadow` (null on an older save, and on one made after a hand-over before the rule's
  first month; the dial less the currency's term on one made while a currency aim held the dial).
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
- After the review: `CurrencyRegimeCheck` section 7's mix restated on a gap that moves (the currency month at a
  5% log gap, the mix's at 8%): the shadow the currency month left is its dial less CURRENCY_WEIGHT of its gap,
  and the mix's dial is that shadow's month plus today's term whole; `CurveCheck`'s autopilot press restated to
  the recurrence (the expected dial `DRIFT_MONTHS` on is the rule's recurrence from the shadow plus the floor
  over the shadow an e-fold down), and after the second look its new `handChanged()`: taken by hand at the
  same rate, handed back, turned off, with no month or strike between, the hand's, the rule's from the dial,
  the hand's.

## Held figures (AP5-AP8)

No new writer of a held figure. The curve's expected path (`YieldCurve.expectedPath`) keys its cache on the
struck inflation, and `strikeTheCurve()` now strikes `ruleInflation()`: the same writer, struck once a month
after the dial is set, as before; the path's cache raises on a new struck figure as it did. The auction's
book and the households' bond orders read the dial and the curve, both set in the month as before.

ASH2-A adds INPUTS to the held path: who holds the dial and the rule's shadow, as they stand. Both caches
(`pathFor()`'s and `expectedPolicyPath()`'s) key on one figure that carries both, the shadow while
`ruleHoldsTheDial()` and NaN otherwise, compared at every reading, so every writer raises them at its next
reading without a hook: `setAutopilot()` and `takeTheDial()` (the hand; the reviewer's second look found the
first mend's strike-time flag missed both), `ruleMonth()`, `followDial()`, `setRuleShadow()` (the shadow), and
the regime, the aim and the year of prices through the rule source. The curve built on the path keys on the
path's object, so it raises with it. `RateRuleCheck` section 4 (`theRuledPath()`), one strike and none again:
the shadow moved, the hand taken at the same rate, handed back, the autopilot off, the city not letting the
rule hold it, each read against the formula written out in the harness to the bit, and the held path against
the bare `YieldCurve.ruledPath()` over the whole horizon. Shown red by mutation: the shadow out of both keys
(14 in `RateRuleCheck`, 3 in `CurveCheck`), and the live hand out of `ruleHoldsTheDial()` with the hand-over
keeping the old shadow (17 and 4).

## Saves

No `SAVE_FORMAT` bump (the old-saves rule, `docs/contract.md`): an old save has no `policyRuleShadow`, and
Gson leaves it null, so the shadow starts at the dial; its price index's array is `CORE_TAIL` short, so the
core starts its ring at the load and the rule reads the headline for a year (`restore()` takes either length).
Both are what the new game does on the same month; nothing reads wrongly.

The market's path needs nothing new in the save: the hand (`policyAutopilot`), the shadow, the regime, the aim
and the price index are saved already, and the path reads them as they stand. `RateRuleCheck` section 5
(`theHandChangedAndSaved()`): the town's dial taken by hand, saved and loaded on a fresh game, prices the
hand's path to the bit, the town's own; handed back, saved and loaded, the rule's from the dial, to the bit.
The load sets the shadow whatever the save carries (REV-ASH2
P1-1): `RateRuleCheck` section 5 loads the save from before into a game already playing (`loadGame()` on an
initialised game, its own shadow 12%): the shadow is the loaded dial, and its first month equals the cold
load's to the bit; with the old conditional back, both red.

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
The review's ASH2-A (the market prices the rule's smoothing) leaves the volatility, the dial's history, which
the path does not write; the curve's front end under the rule moves with it, and the call's price was not
measured again on that curve.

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
- After the review's mends (P1-1, P1-2, ASH2-A): `--fast` green; `RateRuleCheck`, `CurrencyRegimeCheck`,
  `CurveCheck`, `SaveFileCheck`, `ReloadCheck`, `DeskCheck`, `FloatLinkCheck`, `GovernmentViewCheck`,
  `CurrencyCheck`, `BuybackCheck`, `CentralBankPaceCheck` green, one at a time. Shown red by mutation, one run:
  the load's conditional back (2, the warm load), `currencyTermInDial()` at 0 (5 in `RateRuleCheck`, 2 in
  `CurrencyRegimeCheck`), the shadow out of the caches' keys (5). `CentralBankCheck` again, directly:
  all checks passed (section 21: 30 of 30 months under the target at Standard's rate, 450 of 450 over it cheaper, the dial the rule's month in 480 of 480).
- After the second look (the live hand): `--fast` green; `RateRuleCheck`, `CurveCheck`, `CurrencyRegimeCheck`,
  `SaveFileCheck`, `ReloadCheck`, `DeskCheck`, `FloatLinkCheck`, `GovernmentViewCheck`, `CurrencyCheck`,
  `BuybackCheck`, `CentralBankPaceCheck` green, one at a time; the mutations under Held figures. `CentralBankCheck`
  again, directly: all checks passed, its output line for line the run before's.

### CreditCrunchCheck: the played city moved

Section 4's city is played to m270 under the rule, so a smoothed rule on the core plays another city. Before main's
0.9.223 merged, main's known red there (HT1-H, "after the native household issue means the next slice still lacks
mortgage capital") passed, and the fixture "the prior bank offer issues new shares in a listed bank at its native traded
price" was red (no traded shares before the hand offer). ASH4 restated that fixture (the month's own offer price) and
priced the order at the played city's insured rate where it is lower. On the merged head, main's HT1-H line is red as on
main, and one line more: "the door trimmed the order for the bank's capital, what equity did not cover, and built what the
till buys". This m270 city stands at a policy rate of 5.25%, the played insured rate 6.06% and inflation 5.35%, where
ASH4's calm city stands at 1.48% and 2.38%. At 6.06% the lender's test passes 2 of the 6 blocks, and the door trims to them
and names the lender's test ("trimmed from 6 - the lender's test passes 2"), not the bank's capital, though the bank
is short of capital for the whole order's mortgage.
Every other line of the section passes. That is a fixture finding its condition in a played city, HT1-H's class, so it
passes by name there (the known-reds row).

On the merged head with main's 0.9.224 (ASH3), section 4 causes its own lender and owners' shortfall (ASH3's
cf629c955: the insured rate stepped down from ORDER_RATE until the lender's own reading passes more than the till, the
owners' bank offers repeated until the next slice still needs the bank), so it no longer leans on the played city's
rates: CreditCrunchCheck is green, exit 0, and the row is gone from the ship file.

### KeptCheck: the bank's call for capital lands on a page that fit (the dry run's red)

The first dry run (cbs-gate-ASH2-u76aXpbM, on 22652fb45) was red on one line, KeptCheck section 106's "...a month
landing leaves the kept scroller where it was put", on the central bank's Inflation & credibility page ("-273 px to
scroll; scrolled to 0.600000; a month later it stayed: false (at 0.000000)"). Found with a node-tree probe, local,
on Monocle, not committed. KeptCheck's city (Danzik, LongPlaytest.probeTodayCity played CITY_MONTHS) is played under
the rule, so a smoothed rule on the core plays another city. In the month the check lands on that page, the commercial
bank falls under its minimum, and BankScreen.actionCards(), drawn at the head of every bank page, central or
commercial, adds two cards, "It is under the minimum" and "The bank asks the city for capital", 299 px between them.
The page was 273 px short of its window and grows to 26 px past it (506 px to 805 px, a 779 px viewport). A page that
fits has no pixel but its top, so the kept scroller stays at pixel 0, and the fraction reads 0, which the check took
for a reset. The scroller is the same node and the page is equal to a page built new: the screen is right.
In ASH4's gate, main's city drew these pages longer than the window (the Overview 386 px to scroll, where this city
leaves 243 px to spare), so a card at the head moved a positive fraction. The check is restated in that one case:
a page that fit and grew past its window passes on the same scroller alone. Every other case reads as before, on the
same scroller and a fraction above 0, and a rebuilt scroller is still red. The printed line now carries the room after
the month. Local run, Monocle: section 106 all 37 pass, the Inflation page "stayed: true (at 0.000000, 26 px to scroll)".
Dry run 2 (cbs-gate-ASH2-PYD8Drao, on f85413416): gate exit 0, the suite exit 3, known reds only, in 1855 s;
KeptCheck all pass, the Inflation page "stayed: true (at 0.000000, 28 px to scroll)".

### KeptCheck again: the cards leave, and a page comes to fit (dry run 3's red)

Dry run 3 (cbs-gate-ASH2-qe661Yr4, on 25abb1457, after the lean's mend) stopped on one new red, KeptCheck section 106's
"...a month landing leaves the kept scroller where it was put", twice: the central bank's Income statement page (317 px
to scroll, -310 after the month) and its Inflation & credibility page (307, -305). This is the mirror of the case above.
A probe (local, Monocle, not committed; the same figures as the box) printed the bank's state around each month. In
Danzik under the mended rule the commercial bank swings between UNDER_MINIMUM with the city's capital offer pending and
REBUILDING with none:

| month | stance | offer |
|---|---|---|
| m2255 | UNDER_MINIMUM | pending |
| m2256 | REBUILDING | none |
| m2259 | UNDER_MINIMUM | pending |
| m2260 | REBUILDING | none |

The two action cards at the head of every bank page, about 615 px, come and go with it. The Income statement page goes
from 1096 px to 469 px, so it fits its window and its scroller can stand only at the top. It is the same scroller node,
and the page is equal to a page built new, so the screen is right.

The orchestrator agreed this is the real law and asked for it narrow. The check now reads the page crossing its window's
edge either way, grown past it from a page that fit or come to fit it. In that case the kept place is exactly what is
possible, the top (a fraction of exactly 0), on the same scroller node. Every other case reads as before, on the same
scroller at a fraction above 0, and a rebuilt scroller is still red. The case is cited in the check's comment.

The flicker itself is main's: `Bank.payoutStance()` is struck fresh from each month's equity, with no hysteresis around
the minimum. It is queued as BKH1, with no build here (the ship file's Queued section; its brief is `docs/queue/BKH1.md`).
UX2, which changes how Kept holds a scroller's place, merges this KeptCheck after ASH2 ships.
Local run on 4cedd5d82, Monocle: KeptCheck ALL OK, exit 0. In section 106 the Income statement page reads "stayed: true
(at 0.000000, -310 px to scroll)", and the Inflation & credibility page "stayed: true (at 0.000000, -305 px to scroll)".

CentralBankCheck on 8ccd64cc0, run directly here, passed every check, in 2,710 s. The 12 harnesses that read the lean,
credibility or the holding rate are green on it: ExpectationsCheck, MonetaryCheck, CurveCheck, CurrencyRegimeCheck,
PolicyPreviewCheck, CentralBankPaceCheck, CreditCrunchCheck, CurrencyCheck, HouseholdCheck, InterestAbroadCheck,
WorksFinanceCheck and BuildCardCheck. RateRuleCheck passes 190 of 190.

### The merge of 0.9.224 (ASH3)

Merged at 6667cff64: AllChecks keeps RateRuleCheck beside ASH3's AshbourneMendsCheck; the generated indexes
regenerated. `--fast` green. Run one at a time on the merged head, each exit 0 with no FAIL line: CreditCrunchCheck,
AshbourneMendsCheck, MonetaryCheck, GoldStandardCheck, HungerCheck, TreasuryCheck, CapitalFlowCheck, AutoBuildCheck,
RateRuleCheck (the harnesses ASH3 changed, and the rule's own).
`CentralBankCheck`, which ASH3 changed too, run directly on the merged head (2,680 s): all checks passed.

### The merge of 0.9.225 (RES4), and dry run 2

Merged at ff494d898: the sources merged clean (AllChecks keeps RateRuleCheck beside RES4's ParkingCheck); the generated
indexes were taken from main and regenerated. `--fast` green. Run one at a time on the merged head, each exit 0 with no
FAIL line: RateRuleCheck (190 of 190), ParkingCheck and HousingMarketCheck. The ensemble on it is ASH2-6 (below).

Dry run 2 (cbs-gate-ASH2-5FXAZla2, on 3bc9ba512, on the gate box): **gate exit 0.** The suite took 1,862 s and exited 3
on main's known reds only, every one named by `docs/notes/gate.txt`: CarCheck, CopperRefiningCheck, DeathRecordCheck,
DenominationCheck, FundCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, InvestCheck, OrderDoorCheck, PlanCheck,
PriceLevelCheck, RailDrawCheck, RoadCheck, SectorFlowCheck and UiSteadyCheck. `unnamed.txt` is empty. KeptCheck passes
there, with section 106 as restated.

## A1 measured: the core runs with the headline (the orchestrator's check, 2026-11-29)

The orchestrator asked for the headline-core gap behind A1 (its call: a core-only rule lets the headline sit above its
aim for good). AUTO2's 16 seeds were replayed on the gate box from ASH2-3's snapshot (6667cff64), with the rule's
inflation (`PriceIndex.ruleInflation`, the core once it has a year), the headline and the core flag as extra columns;
the replays match the ensemble's runs to the digit (seed 3's index at m2400, 157.893381 both). Means of the
twelve-month rates over m241-2400, median [min to max] of the 16 seeds:

- headline 3.46% [2.71% to 4.04%], core 3.46% [2.77% to 4.05%]; the gap -0.04 points [-0.21 to +0.08], over 0 in 6
  of 16 seeds, the headline over the core in 47% of months [46% to 52%]. A1 from the index, 3.36%, as scored.
- Food and energy do run ahead in spells: the longest with the headline over half a point above the core lasts 47
  months [33 to 64]. Over the window the spells cancel.
- Against main's AUTO2 (0.9.224's baseline runs, ASH3-2, 16 seeds), means from m240: inflation 3.46% against 2.98%,
  the policy rate 6.19% against 5.05%, expected inflation 2.87% against 2.29%, the dial at 0% in 1.1% of months
  against 20.9%.

So the cause given for A1 and K2 on the earlier runs, "a rule on the core lets the headline drift", is not what the
runs show: the core itself sits 1.46 points over the target, under a rule that reads it and holds a higher rate than
main's. A medium-term aim on the headline would not move A1. What lifts the core is not found here.

## The cause of A1 and K2, found and mended (the orchestrator's (c), 2026-11-29)

The orchestrator withdrew its acceptance of A1 and K2: no central bank holds the core 1.5 points over target for 180
years under a rule that reads the core. A helper on the box replays (AUTO2's 16 seeds, both trees, the core, the
rule's terms, credibility, expected inflation and the lean as columns each month; scripts and outputs in
`target/ash/ash2h2/`) found it. Medians of per-seed means over m241-2400, ASH2 against main 0.9.224:

- **Not the rule's terms.** The smoothed dial tracks its own rule to +0.02 points and holds a real rate 0.7 points
  higher than main's; the neutral rate and phi the shadow applies are the Standard rule's. The hand-over costs 0.01.
  0.43 of the gap is inside float rule months, so it is not the regimes. The headline-core gap is -0.04.
- **Expectations.** Credibility 49.8% [40.5 to 57.4] against 73.5% [65.1 to 77.7], expected inflation 2.87% against
  2.29%. Across the 32 runs A1 follows expected inflation (corr 0.92) and credibility (-0.68). A regression of the
  year's change in the headline on the dial, the headline and expected inflation splits the long-run gap of +0.48
  into expected +0.42, dial -0.41 and the tree +0.45.
- **The lean.** Expectations measured the lean against `holdingRate()`, the Standard rule's whole advice at this
  month's core. A dial closing RULE_CLOSE of its gap a month trails that advice for years in a lasting miss, and
  each month it trails counts as a bank that does not lean. In months with the miss past tolerance the lean was 58.6%
  against main's 89.2%, and credibility fell 0.13 a month (x100) against 0.03. Rebuilt with the dial at the unsmoothed
  rule, ASH2's credibility is 61.6% and expected inflation 2.67%; main's is unchanged (its dial is the rule).
- **Main's own bias, which the floor masked.** In rule months with the headline above zero, main runs 4.28% at a
  2.10% real rate. In the 21.6% at or under zero (-2.07%, the dial at 0.16%, 53 spells a seed) its mean is pulled down
  to 2.98%. The economy's neutral real rate in main's replays, where the headline stops moving, is 2.1% on the dial
  less the headline and 2.7% on the dial less expected inflation, against the rule's 1%. With phi 1.5 that gap of
  1.1 to 1.7 points sets inflation 2.2 to 3.4 points over target, as the 4.28% outside the floor shows. ASH2's dial
  leaves zero within its 9-month half-life, so it is at 0% in 1.1% of months against main's 20.9%.

**Two variants on the box (AUTO2 x16, patched classes):** V1 measures the lean on the rule's path. It gives A1 2.73%
[2.28 to 3.41], 13 of 16 in the band, expected 2.18%, credibility 76.6%, the dial 5.54%, at 0% in 0.4% of months,
the lean averaging 0.80. V3 has no smoothing at all: A1 2.74% [2.35 to 3.97], 13 of 16, expected 2.31%, credibility
67.1%, the dial 5.24%, at 0% in 24.8%, the lean 0.67. Main is 2.91% [2.31 to 3.36], 12 of 16.

**The mend (29e4fb82e) is V1.** `DebtManager.holdingPath(inflation)`: while the rule holds the dial, its shadow plus
the Standard rule's distance from the bank's own rule at that inflation (the shadow itself at Standard); under the
hand, a peg, gold or a band's currency aim, `holdingRate()` itself. REV-ASH2's P1 restated the form off Standard
(below). Game's month gives it to
`Expectations.takeMonth()` as the lean's yardstick, read at the core as before. CityNeeds' inflation reading and the
Policy tab's "no lean counted" words read the same, so the three agree. It is pure and read live: no held figure reads
it (the needs are measured at each draw), and no save field. RateRuleCheck section 6 proves it, and the money audit is
now section 7. In a bare sustained miss at 6% against 2%, the path's lean averages 0.996 against the whole advice's
0.890. Credibility after 127 months is 0.8308 on the path against 0.8354 for a bank on the rule's own rate and 0.7484
by main's measure, so the path loses 5% of what main's measure takes. Loose leans less (0.645). A peg or the hand gets
`holdingRate()` to the bit. In the town (Standard, the dial at neutral under the lowest target), the lean is struck
against the path to the bit in all 12 months, and would have been another in 11. Red by mutation, both ways: Game's
call back on `holdingRate()` fails the town's line (the lean 0.083 against the path's 1.0); `holdingPath()` returning
the whole advice fails 6 lines.

**REV-ASH2's P1 on the mend, and its form restated.** The form above, the shadow plus the Standard rule's distance from
the bank's own, flipped the judgment for a stricter bank. Take 6% against a 2% target, from a 3% dial. Very strict asks
12% where the Standard asks 9%, and its first shadow is 3.667%, so the path stood at 0.667%, under neutral. A 3.75% dial
then leaned none, while Standard's 3.5% leaned fully. Strict's first two months and Very strict's first five read so.
The path is now the Standard rule's advice, closed by the share of the way the bank's own shadow has come from neutral
toward its own advice, held between none and the whole (`DebtManager.holdingPath()`):

    path = neutral + clamp[0,1]((shadow - neutral) / (own - neutral)) x (Standard - neutral)

At Standard that is the shadow itself, held between neutral and the advice (written so, to the bit). With the rule asking
neutral, a loose bank inside its band, it is the whole advice. **This is a model assumption, stated here:** the market
judges a smoothing bank by how far its own rule has closed, and measures that closing on the Standard yardstick 0.7.52
chose. So the strictness still shows as it did at rest: a looser bank leans less, by its own rule's share of the
Standard's, and a stricter one never less than the Standard's.

What changes against 29e4fb82e:
- **Off Standard:** every month.
- **At Standard:** only where the shadow stands past the advice. There the path is now the advice and the lean whole,
  where the shadow's form docked a half-step rounding. Where it stands across neutral nothing changes, since the lean
  is none either way. Standard's trace therefore moves, and the ensemble ASH2-4 on 29e4fb82e was stopped at 58 of 80
  runs and run again on the mended head (below).

RateRuleCheck section 6 adds the fixtures. Across a year of 6% from neutral, Strict's and Very strict's lean is never
under the Standard's in the same month, and their credibility ends at 0.800000 against the Standard's 0.796260. In
Very strict's first month (the reviewer's case) the path stands at 3.445%, over neutral, and the lean is whole. Loose's
line restates as the closed share, worst 6.9e-18. Run against the 29e4fb82e form, the section fails six lines: Strict's
two, Very strict's two, the case and Loose's.

**The reality of an inertial benchmark.** The Federal Reserve's "Policy rules and how policymakers use them" lists an
inertial rule, R_t = 0.85 R_{t-1} + 0.15 [r_LR + pi + 0.5(pi - pi*) + (y - y_P)], which "prescribes a response of the
federal funds rate to economic developments that is spread out over time". The page notes that "This kind of gradual
adjustment is a feature often incorporated into policy rules; it damps volatility in short-term interest rates."

**Reality.** An inertial rule is a credible one: the bank is judged on the path it has announced. Clarida, Galí and
Gertler (2000) estimate the Fed's rule with a smoothing coefficient near 0.8 a quarter, and Woodford (2003) shows the
inertia itself steers expectations. Nobody reads a bank closing on its rule over quarters as a bank that does not
fight inflation. The residual is main's: a Taylor rule with phi 1.5 run on a neutral real rate a point under the
economy's runs inflation about two points over target. Taylor's own 1993 rule took 2% real, and central banks revise
their estimate as the evidence moves (the FOMC's longer-run projection of the funds rate, the New York Fed's
Holston-Laubach-Williams estimates). That is queued as ASH2-N (the ship file's Queued section, its brief in
`docs/queue/ASH2-N.md`), not built here. ASH2-H, the medium-term aim on the headline, is not queued: the gap it would
close is -0.04.

## The ensemble on 0.9.225 merged (label ASH2-6, on ff494d898: main's RES4 merged)

RES4 shipped as 0.9.225 (main 023c5f865) while ASH2 waited for the box, and it moves the trace (parking pools and
bills), so ASH2, the second to ship, reran the ensemble (contract 5). The merge took the generated indexes from main
and regenerated them; the sources merged clean. On the merged head here, RateRuleCheck, ParkingCheck and
HousingMarketCheck pass. 80 of 80 runs on the gate box (queued 33 minutes behind ASH4-A's), scored here against
`docs/ensemble/0.9.225.md`, RES4's baseline. Its baseline replaces ASH2-5's as `docs/ensemble/ASH2.md`, and the ship
file's changelog takes its figures. **Batch verdict PASS, hard 10 of 10.** 21 of 26 criteria passed (one retired).

- **M1**, months the money audit failed: 0 in every policy.
- **F1**: ZERO_HOT 1 of 16, "the window lent beyond eligible collateral after haircuts", the same as the baseline's
  1 of 16 (WM1's case). 0 of 16 in the other four.
- **AUTO2 A1 goes FAIL to PASS:** 2.76% [2.36% to 3.18%], 13 of 16 in the band, against RES4's 2.99% [2.22% to
  3.34%], 9 of 16. ASH2-5, on 0.9.224, had 2.83%.
- **ZERO_HOT H2 goes FAIL to PASS:** -1.97% against the twin, 16 of 16 below, against +1.19%.
- **SHOCK K2 PASS, as main:** 2.84% [0.68% to 5.64%], -0.26% over its twin, against 2.39% and -0.06%.
- **HIGH R2 and AUTO2 A2 FAIL, as main does:** R2 is +0.31 points against +0.43. A2's longest spell over 10% is 23
  months [12 to 37], against 12.
- **HIGH T2 goes PASS to FAIL, the smaller-twin class the orchestrator called for ASH2-5:** HIGH ends at 71,440,
  against 75% of 114,255. It stands at 83.14% of its AUTO2 twin at its end, against 77.66% in RES4's own runs (the
  same script on the box) and 83.03% in ASH2-5. AUTO2 itself passes T2 at 6,772,330 against 7,360,622 (92%).
- **SHOCK T2 FAILs, as main does:** 170,916 against 75% of 245,108. It stands at 95.79% of its twin, against RES4's
  98.70%.
- **Bank failures stay over main's, BPM1's class, by about the same share as in ASH2-5:** AUTO2 102 against 84
  (ASH2-5: 70 against 57), ZERO_SLACK 71 against 60, SHOCK 64 against 54, HIGH 57 against 53, ZERO_HOT 24 against 22.

## The ensemble on the mended head (label ASH2-5, on 8ccd64cc0)

80 of 80 runs on the gate box in 30.6 minutes, scored here against `docs/ensemble/0.9.224.md`. Its baseline is
committed as `docs/ensemble/ASH2.md` in place of ASH2-3's (and since replaced by ASH2-6's). **Batch verdict PASS, hard 10 of 10.** 22 of 26 criteria
passed (one retired). ASH2-4, on 29e4fb82e's form, was stopped at 58 of 80 when REV-ASH2's P1 moved the trace, and is
not scored.

- **M1**, months the money audit failed: 0 in every policy.
- **F1**: ZERO_HOT 1 of 16, seed 15 at month 82, "the window lent beyond eligible collateral after haircuts". That is
  WM1's case, as in ASH2-3, and it passes against the baseline's 1 (FAIL to PASS). 0 of 16 in the other four.
- **AUTO2 A1 PASS, as main:** inflation m240 to the end 2.83% [2.31% to 3.17%], 12 of 16 in the band, against main's
  2.91% [2.31% to 3.36%]. ASH2-3 had 3.36% and 4 of 16. The cause, the lean, is mended.
- **SHOCK K2 PASS, as main:** 2.93% [0.31% to 4.10%], -0.16% over its twin, against 2.62% and -0.20%.
- **HIGH R2 FAILs as main does:** +0.44 points against +0.30. ASH2-3's flip to PASS is gone with the lean.
- **AUTO2 A2 FAILs as main does:** the longest spell over 10% is 20 months [11 to 41] against 13, and 28 in ASH2-3.
- **HIGH T2 and SHOCK T2 go PASS to FAIL, the smaller-twin class the orchestrator called.** AUTO2 itself passes T2 at
  6,805,680 against 7,881,476 (86%).
  - HIGH ends at 78,926 against 75% of 143,856. It stands at 83.03% of its AUTO2 twin at its end, against the
    baseline's own 76.11%.
  - SHOCK ends at 161,578 against 75% of 340,984. It stands at 96.13% of its twin, against 98.18%, and ASH2-3 had
    157,566.
- **Bank failures stay over main's, BPM1's class, but by less:** AUTO2 70 against 57 (ASH2-3: 115), ZERO_SLACK 55
  against 44 (91), SHOCK 54 against 41 (49), HIGH 47 against 40 (46), ZERO_HOT 23 against 21 (23).

## The ensemble on 0.9.224 merged (label ASH2-3, on 6667cff64: main's ASH3 merged)

80 of 80 runs on the gate box in 31.1 minutes, scored here against `docs/ensemble/0.9.224.md` (ASH3's). Its
baseline is committed as `docs/ensemble/ASH2.md` in place of ASH2-2's. **Batch verdict PASS, hard 10 of 10.** 21 of
26 criteria passed (one retired). Every changed verdict is of a class the orchestrator already called.

- **M1**, months the money audit failed: 0 in every policy.
- **F1**, runs with a LongPlaytest finding: 0 of 16 in four policies, 1 of 16 in ZERO_HOT: seed 15, month 82, "the
  window lent beyond eligible collateral after haircuts". That is ASH3's own baseline case, WM1's, to the month, so
  it passes against the baseline's 1 (FAIL to PASS). ASH2-2's founding case, seed 3 at m130, does not recur.
- **AUTO2 A1** PASS to FAIL: inflation m240 to the end 3.36% [2.61% to 3.92%], 4 of 16 in the band, against 2.91%.
  A rule on the core lets the headline drift; accepted, then withdrawn by (c): the cause is the lean (above), mended.
- **SHOCK K2** PASS to FAIL: inflation m720-840 3.44% [0.15% to 7.09%] over the 3.00% bound, and only 0.05% over
  its twin's (the bound 1.00%), against 2.62% and -0.20%. The shock adds nothing: it is the headline's drift, A1's
  class; accepted, then withdrawn with A1's (above).
- **HIGH T2** PASS to FAIL: 76,265 against 75% of 143,856. HIGH over its AUTO2 twin at the same month is 94.72%
  against the baseline's own 76.11%, so the shortfall is all the smaller twin; accepted.
- **SHOCK T2** PASS to FAIL: 157,566 against 75% of 340,984 (ASH3 lifted SHOCK's baseline from 224,030). SHOCK over
  its twin is 100.06% against the baseline's own 98.18%: the smaller twin, HIGH T2's class; accepted.
- **HIGH R2** FAIL to PASS, as in both runs before: +0.54 points [-0.29 to 4.76] against +0.30. The 15% dial bites
  harder against a twin whose rule moves slowly.
- **Bank failures** stay about double, BPM1's class: AUTO2 115 against 57, ZERO_SLACK 91 against 44, SHOCK 49
  against 41, HIGH 46 against 40, ZERO_HOT 23 against 21.

## The ensemble on the merged head (label ASH2-2, on 74b19045a: main's 0.9.223 merged)

80 of 80 runs on the gate box, scored here against `docs/ensemble/0.9.223.md` (ASH4's), its baseline committed as
`docs/ensemble/ASH2.md` in place of the first run's. The runs waited behind the nightly; the local driver was stopped
at the shell's two-hour limit while it waited, its box half played the runs and brought them home, and they were
scored here (`ENS_PART=score`). **Batch verdict FAIL, hard 5 of 10, by one event of main's (WM1).** 15 of 25 criteria
passed (one vacuous, one retired).

- **M1**, months the money audit failed: 0 in every policy.
- **F1**, runs with a LongPlaytest finding: 1 of 16 in every policy, one event counted five times. It is seed 3 at
  month 130, in the founding, which all five policies play alike: "the window lent beyond eligible collateral after
  haircuts", main's known red WM1 (`docs/queue/WM1.md`), the case ASH4's ensemble ASH4e met on the same seed. A
  replay of AUTO2 seed 3 to month 132 on these classes matches the box's run in pop and fx in all 131 months. Month
  130's peg breaks, the rate going from 1.00 to 2.68, and the window of $10,084.58 stands against the $9,668.70 of
  collateral the break left; month 131's settle cuts the window to the cap, $9,264.78, exactly. Nothing was lent past
  the cap when it was struck. ASH2's diff touches none of Bank, CentralBank, ForeignAccounts or the window's check in
  LongPlaytest (its LongPlaytest change is the advice and the printout, on the core). Main's own seed 3 does not reach
  it (0.9.223's F1 is 0 of 16). **It passes by name** (the orchestrator, 2026-11-29: WM1 queued, the same case as
  ASH4e's, and no window code in the diff).
- **The two calls taken on the first run, design consequences** (the orchestrator, 2026-11-29):
  - **AUTO2 A1**, inflation from month 240: a rule on the core lets the headline drift, as real central banks that
    target core accept headline swings from food and energy. On this run: 3.08% [2.26% to 4.62%] against 2.86%, 7 of
    16 seeds in the band; the median itself is now over the band's 3%. A burst runs longer: A2's longest spell over
    10% is 26 months [16 to 39] against 12 [5 to 35]. The rule is tighter on average, its mean rate from month 240
    5.77% against 4.93%, and at 0% in 0.49% of months against 21.76%.
  - **HIGH T2**, the final population: the young city's dial is never at the floor, so the young city grows slower,
    and the 15% dial costs no more against its twin. On this run: 69,888 against 75% of 94,412 (74.0%); HIGH over its
    twin is 78.89%, against the baseline's own 74.33%.
- **Two flips more, of the same two classes, accepted with them** (the orchestrator, 2026-11-29):
  - **SHOCK K2**, inflation in months 720-840: 3.09% [1.66% to 8.48%] against the ≤ 3.00% asked (2.91% on main); its
    excess over its twin, 0.11%, passes. This is A1's class: the headline over 3% in the young city.
  - **SHOCK T2**, the final population: 155,536 against 75% of 224,030 (69.4%). SHOCK over its twin is 95.91%
    against the baseline's own 100.81%, so most of it is the smaller twin. This is HIGH T2's class.
- **Back to PASS or VACUOUS:** ZERO_HOT H2 PASS to VACUOUS (-1.19%, no burst to stop), HIGH R2 FAIL to PASS (+0.68
  points).
- **Holding:** AUTO2 T2 6,742,782 against 7,492,648 (90%), ZERO_SLACK T2 84%, ZERO_HOT T2 103%; ZERO_SLACK S1 PASS.
- **Bank failures** stay about double: AUTO2 102 against 55, ZERO_SLACK 91 against 45, SHOCK 79 against 43, HIGH 66
  against 44, ZERO_HOT 26 against 19 (the next section).

## The first run (label ASH2, on 56110aaac: bba8e586b merged with main's 27da0c63a)

80 of 80 runs on the gate box, scored here against `docs/ensemble/0.9.222.md` (PW9-G's), its baseline committed as
`docs/ensemble/ASH2.md`. **Batch verdict PASS**: the hard criteria 10 of 10 (M1, no month's money audit failed under
any policy; F1, no run with a LongPlaytest finding, 0 of 16 under each, as the baseline), 22 of 25 criteria passed (one
vacuous, one retired). Four verdicts changed, all info rows, a stop for none (`docs/contract.md` 4); two went to FAIL:

- **AUTO2 A1**, inflation from month 240 to the end, a year: 2.95% [2.30% to 3.63%] against 2.83% [1.86% to 3.59%],
  9 of 16 seeds in the 1%-3% band against the 12 asked: PASS to FAIL. The median is inside the band; seven seeds are
  over 3%, five of them by about 0.3 points or less. The excess is after the young city: inflation in months 240-600 is
  3.39% against 4.09%, lower, and the mean reading from month 240 3.05% against 2.90%. The rule is not looser: its mean
  rate from month 240 is 5.66% against 4.93%, and it sits at 0% in 1.18% of those months against 21.13%. What runs
  longer is a burst: the longest spell of inflation over 10% (A2, a FAIL before and now) is 19 months [12 to 43]
  against 13 [5 to 21]. That is the batch's design, both halves of it: a rule closing half its gap in nine months
  meets a burst later than one moving the dial at once, and a rule reading the core lets the headline, which A1
  reads and food is about a quarter of, run where food takes it. Which half carries how much, these runs cannot say.
- **HIGH T2**, the final population: 58,922 [8,696 to 130,925] against 75% of the baseline's 81,021 (60,766), 72.7%:
  PASS to FAIL. The 15% dial costs the city what it did: HIGH over its AUTO2 twin in the same month is 83.97%
  [68.89% to 106.91%] against the baseline's own 82.27% [66.35% to 113.09%]. What shrank is the twin. AUTO2's
  population at HIGH's last month is 68,903 (median, read from these runs) against about 98,500 implied by the
  baseline's two medians (81,021 / 82.27%; its runs are not on the laptop). The young city grows slower under the
  smoothed rule: from month 240 to HIGH's end the dial is at 0% in no month of any seed (its mean, the median seed's, 5.85%), where the
  old rule, moving at once, fell to the floor on a month's dip (finding 4) in about a fifth of months from month 240.
  SHOCK's T2 moves the same way and still passes (123,094 against 159,928, 77%; over its twin 98.62%), and AUTO2's
  own final population is 6,364,526 against 7,771,988 (82%, PASS).
- ZERO_HOT H2, the autopilot back after 0%: 0.00% [-3.53% to 6.72%] against -0.10%: FAIL to VACUOUS (no burst to
  stop; the numbers alone would pass).
- HIGH R2, unemployment minus the twin: +0.59 points [-0.18 to 2.87] against +0.41: FAIL to PASS. The 15% dial
  bites harder against a twin whose rule moves slowly: R1, its inflation minus the twin's, -3.06% against -2.13%.

Bank failures, an info row, rose: AUTO2 108 in 15 of 16 runs against 58 in 14, HIGH 62 against 42, SHOCK 64 against
47; ZERO_HOT fell, 18 against 31. Time per run (median): AUTO2 405.6 s, ZERO_SLACK 361.8, ZERO_HOT 25.6, SHOCK 92.3,
HIGH 64.5; 251.4 minutes in all.

## Bank failures: the premium the bank pays for the city's paper (main's floor, BPM1's)

The orchestrator asked for the cause of bank failures roughly doubling, from the runs' own output (a helper read them;
its scripts are in `target/ash/bankfail/`). First run, against main 0.9.222's runs of the same seeds: AUTO2 108 failures
in 15 of 16 runs against 58 in 14, ZERO_SLACK 92 against 46, SHOCK 64 against 47, HIGH 62 against 42, ZERO_HOT 18
against 31. The four autopilot policies play the same months until they switch, so a failure in the founding or the
young city is counted in each; AUTO2's own excess is +8 in the founding (before m240), +10 in the young city (m240-720)
and +32 later.

- **When, and at what rate.** Every extra failure falls on a falling rate: in AUTO2, 66 failures with the rate down
  over the year before against main's 16, and the rest 42 against 42. ASH2's stand at a median 5.6% (its year's mean
  6.5%), down 1.8 points over the year, and in 99 of 108 the dial had not been at 0% in the ten years before. Main's
  stand at 10.3%, up 4.2 points over the year, 26.5 months after the dial left 0%. A run's highest rate is lower,
  20.3% against 26.2%. The extra ones are both new episodes (47 against 27) and repeats within three years (61 against
  31).
- **Not the channel.** Loan defaults: unemployment at the failures is 8.4% against main's 12.5%, and the distress
  columns are flat over the year before. Deposit flight: household deposits are up 17% and M2 14% over the year
  before, where main's are down 9.9% and 7.6%, the run of a hike. The window: no advance before a failure, and
  borrowing only after it.
- **The channel** shows in two replays on the rerun's classes, AUTO2 seeds 2 and 4, with every term of the bank's
  equity movement as a column. Seed 2 matches the box's run in all 639 months, seed 4 to m894. The bank pays over
  face for the city's paper, and its book carries paper at face at most, its unearned discount floored at nothing
  (`Bank.takePaperOntoTheBook()`, `Debt.settled()`), so the premium is a loss to equity in the month it buys. It
  takes two paths:
  - **At the auction.** A line first sold at the peak is reopened (`Game.restrikeBankDiscount()`: "a premium the bank
    pays beyond its own discount on the line (the floor), as on main"). In seed 2, m373-383, lines sold at 25-29%
    were priced at 8-11% and the bank paid 1.8 to 2.5 times face. Each premium (3.2k to 9.8k) was more than the
    bank's equity (3.3k to 5.6k): eight failures in eleven months, each month's new paper paying for the last rescue.
  - **At the desk.** Households sell their paper to the bank while its market yield is under the bank's deposit
    rate, which moves a sixth of the way a month toward the rate its funding asks (`Bank.DEPOSIT_RATE_SPEED`;
    `HouseholdBalance.sellPaperForSpread()`). In seed 4,
    m1823-1830, households sold about a tenth of their paper a month, 269M of face down to 128M, at 1.46 to 1.62
    times face: -12.9M a month against equity of about 20M, and three failures. The sales stopped when the yield came
    back over the deposit rate, and the bank then earned +1.4M a month.

  Over seed 4's failure windows: paper -80.6M, auction premiums -74.8M, operating income +14.5M. In the replays,
  households sold paper to the bank before 22 of the 24 falling-rate failures; the other two were the desk's shares
  marked down (seed 4, m292 and m296).
- **On the merged head** (ASH2-2 against main 0.9.223's ASH4g, AUTO2), the same shape. Falling-rate failures are 66
  of 102 against 24 of 55, and the rest 36 against 31. Before a failure, the treasury's debt jumped over 5% (the
  auction's path) in 28 against 6, and household deposits rose over the year before in 73 against 22.
- **Why ASH2 meets it more.** The smoothed rule comes down slowly. Paper first sold at a peak is priced far over face
  for months, and the deposit rate stays above the paper's yield the whole way down, so households keep selling to
  the bank. Under main the dial dropped at once, and its failures came on the way up.
- **Reality.** A bank that buys a bond at its market price books no loss. At amortized cost a premium is a yield
  adjustment spread over the bond's life (the OCC's Bank Accounting Advisory Series, 1A question 16, BPM1's source);
  at fair value the bond is carried at what it fetched. Real failures under higher-for-longer rates come while the
  rates rise or stay high:
  - the savings and loans after 1981, on fixed-rate mortgages funded at market deposit rates (FDIC, *History of the
    Eighties*, 1997: 1,617 banks and 1,295 savings institutions failed or assisted in 1980-94);
  - SVB in 2023, on long bonds bought at low yields, then a run (the Federal Reserve's review by Barr, April 2023).

  Main's failures are that kind; the extra ones have no counterpart.
- **So it is a defect, and main's.** The floor is inherited (BD1 and BK2 left it, "as on main"), and its mend is
  queued: BPM1, carry and amortize the bank's purchased bond premiums, which stands right after ASH2 and ASH3. Its
  brief named the auction's path, and since 52cbaedda the desk's too (`Bank.takePaperOntoTheBook()`, under
  `buyPaperFromHouseholds()`, `buyPaperFromFirms()` and `buyPaperFromWorld()`), which carried seed 4's -80.6M. It is
  not mended here: BPM1 is not this batch's. The ship file names it as the mend.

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
- **The market knows the rule.** On autopilot the curve prices the rate the rule's way, half the gap in about
  nine months; a dial held by hand is expected back at the rule in about six.
- **"The rule disagrees with the dial"** shows only while the player holds the dial.

## Left for Jerus

Nothing. D15 (`DRIFT_MONTHS` = 6) stays his and unmoved: since the orchestrator's call on ASH2-A it prices a
dial in the player's hand only (above).
