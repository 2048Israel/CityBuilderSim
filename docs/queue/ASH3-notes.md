# ASH3 - four small mends from Ashbourne, and the founding year's hunger (HG2)

Brief: docs/queue/ASH3.md (Jerus's Ashbourne findings 13, 15, 10 and 6, and HG2). Builder: ASH3 (Opus), with two Sonnet
slices (parts 1 and 2). Cut from origin/main b6fc346b9 (0.9.222). Ashbourne itself was never opened: every condition is
caused on a scratch fixture of the batch's own (AshbourneMendsCheck).

★ marks a design call of mine; each says what I recommend and why.

## 1. The buyback shows the bank's loss (finding 13)

- **Found.** The bank carries city paper at amortised cost; a buyback or a holdings-dial trade books the whole unearned
  discount on the bank's capital at once, and neither card said so.
- **Changed.**
  - `Bank.paperSaleGain(price, face, unearned)` is the gain `sellPaperBack` books (byte-identical, now one function), and
    `Bank.ratioAfterPaperSale` / `ratioAfterPaperTrade` the bank's `bindingRatio()` (the figure the Bank tab's gauge prints)
    as it would stand after the trade: equity plus the gain, over the weighted book less the paper's own weight
    (`Bank.cityPaperWeight`, which `Game.refreshBank` now weighs with too, in the same multiplication order).
  - `Game.bankBuybackGain` / `bankRatioAfterBuyback` on the buyback's quote; the buyback card (FinancesScreen, "WHAT THIS
    BUYBACK WOULD BOOK") says the bank's part, its gain or loss and its ratio from-to, only when the bank holds some.
  - The dial: `Game.openMarketOperation`'s deciding part is now the pure `holdingsPlan(ranOff)` (a `HoldingsPlan` record)
    and openMarketOperation executes it (the trades still book the unearned `Debt.pass()` returns, so nothing moved);
    `bankGainOnHoldingsMove` / `bankRatioAfterHoldingsMove` read it; PolicyScreen.holdingsCard (and so the Central Bank
    tab) says the bank's part of the next move when there is one. When the central bank SELLS to the bank the model books
    a gain or loss too (face less the central bank's unearned, against the price), so the line says that.
- **Stays.** Held-to-maturity accounting: the card is the warning, not a new accounting.
- ★ The ratio quoted is the per-paper figure the press's refresh lands on; between a sale and the next press the Bank tab
  shows the pro-rata book, which differs in the fourth decimal in the fixture. Recommend leaving it: the press is when the
  tab is read.

## 2. A licence wait counts as demand for its school (finding 15)

- **Found.** `CityNeeds.hires()` counted only posts, so Business Services' "Holding: 39 more engineering licences" put no
  demand on the school that grants them (the Institute of Technology quoted 0.0).
- **Changed.** `BusinessServices.licencesShort(game, licence)` (lifted out of `plan()`, whose behaviour is unchanged) is the
  nearest practice's licence shortfall; `CityNeeds.hires()`' professional branch reads `max(vacant, licencesShort)`: max,
  not sum, because the shortfall counts the licences of practices already on site, whose posts are already in the vacancy.
- **Held figures.** `hires()` is not cached; it reads the held `PopulationManager.getJobVacancy()`, whose stamp
  (`vacancyInputs()`) already carries `licensed[]`, so no raise was added. Section 2 proves it: the held vacancy against the
  bare after a licence write; with the `licensed` line removed from `vacancyInputs()` three assertions went red
  ("...the held wait is the bare wait, to the bit FAIL 19.411016 against 39.000000"), and the line was put back.
- ★ One office's wait (39) is under a first Institute's threshold (FIRST_SCHOOL_SHARE x 520 seats = 156), so NEEDS YOU
  lists no row for it alone: the need is quoted, and the row appears when the waits and posts together reach a school's
  worth. Recommend keeping the threshold: no town founds a faculty for 39 graduates; several waiting practices, or the
  posts with them, list it.

## 3. The rollover nets against the operating balance (finding 10)

- **Found.** `Game.rolloverPlan()` netted maturities against `surplusOverLastYear()`, the budget balance with the city's
  capital spending in it: Ashbourne's Cr 22.1M substation made the year -Cr 22M and the rollover re-borrowed what an
  operating surplus of Cr 170-360k a month could have netted.
- **Changed.** A saved monthly series, HistorySave "cityCapital" (`NationalAccounts.getCapitalSpending()`, written beside
  debtExchange, scaled at a redenomination, padded NaN for old saves so they read as before);
  `Game.operatingSurplusOverLastYear()` is the surplus with the year's capital spending added back; `rolloverPlan()` nets
  against it. The fund's pay-in keeps the whole surplus. The rollover card says "operating surplus, what the city built
  left out"; Rollover's javadoc says the same.
- **Restated checks.** TreasuryCheck's roads section (a deficit year nets nothing) is now caused by operations (every tax
  rate zeroed) and asserts the real effect too: the rollover's year reads above the budget's by the capital spent;
  TreasuryCheck and CentralBankCheck read `operatingSurplusOverLastYear()` where they restate the netting.
- **Reality.** IMF GFSM 2014: the net operating balance is revenue less expense; net lending/borrowing is the net operating
  balance less the net acquisition of nonfinancial assets, so a government with an operating surplus that builds is a net
  borrower by its building, which it finances apart (the golden rule's reading). Sources: IMF, "About Government Finance
  Statistics" (https://www.imf.org/external/pubs/ft/gfs/manual/aboutgfs.htm); ABS, "The GFS framework, part B"
  (https://www.abs.gov.au/statistics/detailed-methodology-information/concepts-sources-methods/australian-system-government-finance-statistics-concepts-sources-and-methods/2015/4-gfs-framework/part-b-analytical-objectives-gfs-framework).

## 4. Retail weighs every format, and a short shelf prices its shortage (finding 6)

- **Found.**
  - Each format was weighed only if its OWN forecast (its own lead and horizon) was short. A growing town with busy
    builders reads the Small Grocery Store's longer wait as short and the Convenience Store's shorter one as covered, so
    the Convenience Store was never looked at (Ashbourne m195-196: the Grocery held at 61% staffable, the store with no
    college post skipped).
  - The test was `forecast > supply x 1.05`: a dead band of TARGET_HEADROOM (5%) of hunger, against the dial's own
    sentence ("Below this much spare capacity, start building") and the screen's "builds to 5% spare". Finding 6's 5.7%
    sat in it.
  - A shelf under its floor caught up FLOOR_CATCH_UP of the gap whatever the shortage, so while costs rose the price
    stayed pinned at the floor (finding 6's shelfPrice = shelfFloor throughout).
- **Changed.**
  - `Retail.forecasts()` and `plannedSupply()` (the plan's own figures, public); one shortage (`Retail.shortOf`: supply
    under the forecast plus TARGET_HEADROOM) and, if any format is short, every format is weighed by its score; the
    order is sized to the forecast plus the headroom.
  - `repriceShelf`: under the floor, a short shelf (clearing target above the floor) moves to the larger of the catch-up
    and the sticky move toward its target; nothing short, the catch-up exactly as before.
- **Reality.** Grocers ration a shortage by stockouts first and reprice over months, not at once: Cavallo & Kryvtsov,
  "What Can Stockouts Tell Us About Inflation?" (NBER w29209, https://www.nber.org/papers/w29209) - stockouts are a
  leading signal of price rises and the price effect lasts months; Cavallo, Cavallo & Rigobon, "Prices and Supply
  Disruptions during Natural Disasters" (NBER w19474, https://www.nber.org/papers/w19474) - availability fell at once and
  persistently while prices moved little ("fear of customer anger"). So CLEAR_SPEED (1/6 of the log gap a month) stays:
  the shelf now leaves the floor at the first short reprice (1.044 of the floor in section 4b) and climbs over months.

## 5. The founding year goes hungry (HG2)

- **Traced** (a helper's month-by-month driver, target/scratch Hg2Trace): the default town has 0 people, 12 arrive in
  month 1, and Retail's gate refused the Convenience Store until month 11: the fill's share of its 5 posts was .20-.65,
  under MIN_STAFFABLE_TO_ORDER (.80), while the town's gap was 12-150 baskets against the store's 480. Ordered m12, open
  m13, first sale m14 (HG1's 15-17).
- **The cause.** HG1's lift read a shop the town goes without by the share of its POSTS the fill staffs; a store whose
  nameplate is many times the town's need does all of the job at a fraction of its posts.
- **Changed.** `Sector.jobShareAtTheFill` (a hook, the share itself for every other sector) and Retail's override: the
  share at the fill scaled by the nameplate over the job it would do, `min(gap, nameplate)`, never more than 1. Staffed
  at .20 of its posts, a 480-basket store serving a 12-basket gap does all of it.
- **Since.** Ordered m03 (share 1.00); the bank's project room held it m03-m04 (CBK3's capital rule, kept; the investor's
  hold message no longer says "Infinity%"); on site m05, open m06, first sale m07; short of stock under HUNGER_YELLOW
  from m08 (AshbourneMendsCheck section 5: FOUNDED_FED_BOUND 10; main's town 15). Priced-out hunger of 12-17% remains:
  HG1's poverty, not this batch's.
- ★ The first stock comes the month after the opening (the shop's first purchase follows its first month's sales): a
  one-month lag left alone; recommend a later batch give a new shop an opening stock if Jerus wants the first month fed.
- **Reality.** A frontier settlement's general store was often its first business and opened within weeks: Seattle's
  first store, at Alki Point, recorded its first sale on 28 November 1851, fifteen days after the Denny party landed
  (Washington Secretary of State, "Seattle's first retail store sat on Alki Point",
  https://blogs.sos.wa.gov/fromourcorner/?p=23991; Legends of America, "Old-Fashioned Country Stores",
  https://www.legendsofamerica.com/ah-countrystores/). The model's seven months to a first sale, with a town's
  construction and a bank's credit in it, is long against that but inside a first year; FOUNDED_FED_BOUND 10 bounds it.

## REV-ASH3's P1: the closing count is asked on its own

- **The finding** (the first look, NOT SHIP). The job share lifts only `unitsAtTheFill()`'s count, the order that closes
  the gap: below it the nameplate is under the gap and its job is its posts, and above it the order is read whole. So
  the closing count can pass where one store fails (500 baskets short: one 480-basket store at 79% fails, the pair at
  75% does all of the job), and `staffableCount()` and Retail's gate, both halving from one, never reached the pair.
- **Changed.** The pass runs in two stretches, the counts under the closing one and the counts from it, each falling as
  the order grows (the fill's share falls with the posts, and a count past the closing one reads no more than the
  closing one). `Sector.staffableCount()` asks the closing count on its own and halves each stretch alone; with no
  closing count past one (every other sector, and a shop of one) it is the old search, step for step. `Retail.plan()`
  weighs a format whose one store fails but whose closing order passes, orders at least that many as the land allows,
  and holds it as before where the land holds fewer. The hooks' javadocs say the lift is the closing count's alone.
- ★ The build card still reads one store (`BuildCard`, `staffing(nu, 1)`): it is the player's own order of one, and
  that reading is true of one. Left alone.
- **The proof**, AshbourneMendsCheck 5b: the default town once its households have shopped (12 baskets short), a stall of one diploma post
  and 11 baskets (two close the gap), 6 diploma workers added: one at .482, the pair at .852. For every order of 1 to 5
  the search's count is the largest the gate passes with each count asked (1:0, 2:2, 3-5:2); the planner orders 2. BOTH
  SIDES: a worker fewer, the pair at .783, the planner holds; Restaurants, with no closing count, counts the same
  stall as each count asked says.
- **Red by mutation.** The old search put back: 3 FAIL ("2:0/2 3:0/2 4:0/2 5:0/2", "found 0", the planner "0 of none:
  the city could staff 0% of a HungerCheck's corner stall now"). The old gate alone (the closing order not asked): 1
  FAIL, the planner's.
- **The second look** (NOT SHIP, one P1): the planner's pair lost its minimum after planning. `Game.consider()`'s slice
  that carries its interest (`largestSliceThatCarries()`) and the door's halving on a lender's no could cut it to the one
  store the gate refused, and `buildFor()` built it unasked.
- **Changed.** `BusinessInvestment.Decision` carries `closes` and `underCloses`, the most under the closing count the gate
  passes on their own (`Retail.plan()` sets them on an order at or past a closing count past one; every other decision
  has none). `Decision.admissible(n)` is `n` at or past the closing count and at most `underCloses` under it. Both paths
  cut only to it: the slice declines ("only 1 would cover the interest on their whole cost, fewer than the 2 that close
  the town's gap, and fewer could not be staffed"), and the halving stops and holds ("Holding: the lender would not
  finance 2 ... and fewer than the 2 that close the town's gap could not be staffed"). With no closing count both
  paths are the old ones, step for step.
- **The proof**, 5b again, through `Game.consider()` by reflection as OrderDoorCheck puts an order. The stall is priced
  at its nameplate's share of a store, its shelf so it earns twice what the store does on its cost (the gate reads
  neither), its holdings abroad recalled, and the till set to hold 1.5 stalls at the door. Under a borrowing ban the
  slice is one stall: none built. With the bank's capital rule letting no debt grow, the door's no on the pair: none
  built. BOTH SIDES: with 15 workers, one stall passes on its own (1.000), and the ban's slice of one is built ("Built 1
  ... (trimmed from 2 - could not carry the interest on its whole cost)").
- **Red by mutation**, each alone: the slice uncut by the gate, 1 FAIL ("Built 1 ... (trimmed from 2 - could not carry
  the interest on its whole cost)", 1 built); the old halving, 1 FAIL ("Built 1 ... (trimmed from 2 - the bank is short
  of capital for a loan, so what its own funds buy outright)", 1 built).
- ★ (Superseded by the third look.) A half that lands under the closing count was cut on to `underCloses`.
- **The third look** (NOT SHIP, one P1, the same class): `admissible(affordable)` could put a smaller count that fails
  the money gate in place of a slice that passed the interest test, and `buildFor()` built it unchecked. The money test
  is not downward-closed either. In EP1's bond window (1-4 fail, 5-10 pass), with a closing count of 12 and the
  staffing gate passing 1-4, the slice of 10 was cut to 4, and 4 that fail their interest were bought outright. The
  mend is to the class, not the case.
- **Changed.** Every count `consider()` builds passes every gate it was ordered under, each asked of that count, never
  inferred from a neighbour's answer (Game's banner EVERY GATE, ASKED OF THE COUNT ITSELF):
  - **The order's own gate.** The Decision carries the planner's staffing test (`Decision.staffedBy(closes, test)`,
    `staffs(n)`). Retail hands it `staffing(format, n).passes()` on an order at or past a closing count past one. Every
    other decision has none (`staffs()` is true). `underCloses`, `closing()` and `admissible()` are gone.
  - **The search.** It asks interest, money and staffing together (`Slices.passesAll()`), so the count it returns is
    one it asked them all of. Where none passes, the order is declined. Where a count carried and the staffing gate
    refused it, the decline says so: "Declined ... - the counts that would cover the interest on their whole cost are
    fewer than the 12 that close the town's gap, and could not be staffed".
  - **The door's halving.** Each half is the same search at or under half the try, and the order holds where none
    passes, in the failing gate's words.
  - **The final check.** Just before every `buildFor()`, `passesItsGates()` asks the count once more. A count that
    fails is declined, not bought ("... no longer pass the tests they were ordered under, asked again before building").
  - **The landlords' path.** Its halving asks `Mortgage.decide()` of each half (it answers only a count it tested), and
    `lendsOn()` asks the count again before `buildFor()`.
- ★ **A change for every sector.** The door's halving now asks each half its interest; until now it halved unasked. On
  a run from one the half itself passes, so nothing changes. In a window the order is held rather than halved into a
  count that fails.
- **The proof**, AshbourneMendsCheck 5c, through `Game.consider()`:
  - The fixture: 5b's town and stall, an order of 12 whose staffing gate passes 1-4 and 12, and EP1's window by count
    through `Game.setOrderGate()` (5-10 struck on nothing, the rest at a million times their cost). Each count's
    interest is asked on the till and profit consider() judged on: `ssssmmmmmm.s`.
  - With a till for the whole order: none built, and the staffing decline.
  - With the window from 6, the bank lending nothing more, and a till (the order's own raise, 2.92) for 5 and not 10:
    the door's halving holds the 10 ("Holding: the lender would not finance 10 ... (the bank's capital), and no smaller
    order would carry the interest on its whole cost"), and none is built.
  - BOTH SIDES: with the staffing gate passing to 10 and a till for all of it, 10 are built.
  - 5b's lines now read "Declined ... are fewer than the 2 that close the town's gap, and could not be staffed" (the
    ban) and "Holding: ... (the bank's capital), and fewer than the 2 that close the town's gap could not be staffed".
- **Red by mutation**:
  - The old admissible (the interest-only search, cut to the most the staffing gate passes, halves unasked, no final
    check): 2 FAIL. 4 are built ("Built 4 ... (trimmed from 12 - could not carry the interest on its whole cost)"), and
    5 on the halving. 5b stays green under it, as at the second look.
  - The same with the final check kept: 0 built, and 2 FAIL on the words alone ("Declined ... - 4 no longer pass the
    tests they were ordered under"). The final check holds by itself.

## Held figures (AP5-AP8)

- Part 2 adds a reader (`hires()` of the licence shortfall) of a held figure; section 2 proves its raise, red by mutation.
- Parts 4 and 5 add no writer and no input: `jobShareAtTheFill` reads `basketsShort()` (the households' need, the shops
  standing and on site), which HG1's `unitsAtTheFill` already reads in the same gate, and the template's own coverage;
  the plan's shared shortage reads the forecasts it read before. `repriceShelf` is the shelf price's existing writer.
- Parts 1 and 3 are readings: `holdingsPlan()` and the buyback's quote are pure and unheld (the screens ask them each
  redraw, as they ask `rolloverPlan()`); "cityCapital" is a new saved series whose only reader is
  `operatingSurplusOverLastYear()`, unheld.

## The harness

AshbourneMendsCheck, registered last in AllChecks; about 20 s.

1. The buyback and the holdings dial: the quoted gain equals price - (face - unearned) and the trade books it to the
   cent, its ratio lands on the quote; BOTH SIDES (fair over carry quotes a gain); the dial's quote against what
   openMarketOperation books; no move, no line.
2. The licence wait: the school's need is the wait (39, main 0); BOTH SIDES (38 licences: 1; 39: 0); the held vacancy
   against the bare after a licence write.
3. The rollover: a town taxed to an operating surplus, a 3-month note, roads costing more than the year: the budget's
   year -1,745k, its capital 2,441k, the operating year 696k; nets 285k where the budget's reading nets 0; the press
   nets the plan; the operating year comes back from a save.
4. Retail: shortOf both sides at TARGET_HEADROOM; on the newGame() town (it grows past its first shops in its fourth
   year), 10 months with only the longer wait short, 7 with a staffable Convenience Store, each ordered; 7 orders of a
   format whose own forecast was covered (none possible on main) and 6 inside the headroom (none on main); the planner
   reads the shops ahead exactly when nothing is short. The shelf: short, it leaves the floor at the first reprice and
   stays above; slack, the catch-up exactly.
5. The founding: the default town goes hungry, the gate passes its store at month 3 on the job share while 49 posts
   outrun 12 people, fed after month 8 (bound 10); jobShareAtTheFill on both sides.
5b. The closing count (REV-ASH3, above): the search against every count asked, the planner's pair, both sides.
5c. Every count built passes every gate (the third look, above): the bond window under a closing count of 12, the
    door's halving in a window from 6, both sides.
6. The money audit: every month played exact (146 months, worst 0.000 of the tolerance).

## Checks

- `./batch-check.sh --fast`: exit 0 (compile, maps, Stale 0 firm findings, tree). `./batch-check.sh AshbourneMendsCheck`:
  exit 0. The pick (`sh tools/pick.sh origin/main HEAD`): ALL (AllChecks changed), so a dry run is owed.
- Named, one at a time, green: AshbourneMendsCheck, HungerCheck, GroceryCheck, TreasuryCheck, SaveFileCheck,
  ReadPathCheck, YearBookCheck, StaffingDrawCheck, StaffingTieCheck, PriceLevelCheck, FoodIndustryCheck,
  FoundingYardCheck, NewGameCheck, LuxuryRetailCheck, HousingCheck, BankCheck, DebtMoneysCheck, LicenceFeesCheck,
  SchoolingLadderCheck, Village1900Check, GapOrderCheck, YoungBankCheck, RestaurantsCheck, HouseholdCheck, LabourCheck,
  PopulationCheck, BuildCardCheck; by the slices BuybackCheck, CentralBankPaceCheck, BusinessServicesCheck,
  BuildAdviceCheck (CentralBankCheck showed 0 FAIL through 26 sections before the slice stopped it).
- After REV-ASH3's mend, named again, one at a time: AshbourneMendsCheck (5b included), HungerCheck, GroceryCheck,
  StaffingDrawCheck, StaffingTieCheck, LuxuryRetailCheck green; AutoBuildCheck FS12's known red alone;
  `./batch-check.sh --fast` exit 0.
- After the second look's mend, named again, one at a time: AshbourneMendsCheck, HungerCheck, GroceryCheck,
  MortgageCheck, BuildCardCheck, StaffingDrawCheck, StaffingTieCheck, LuxuryRetailCheck green; OrderDoorCheck,
  CreditCrunchCheck and HousingDoorCheck red only on their gate.txt lines (fixture premises, main's); AutoBuildCheck
  FS12's known red alone; `./batch-check.sh --fast` exit 0 on a full recompile.
- After the third look's mend, named again, one at a time: AshbourneMendsCheck (5b and 5c), OrderSearchCheck,
  HungerCheck, GroceryCheck, MortgageCheck, BuildCardCheck, StaffingDrawCheck, StaffingTieCheck, LuxuryRetailCheck,
  HousingCheck green; OrderDoorCheck, InvestCheck, CreditCrunchCheck and HousingDoorCheck red only on their gate.txt
  lines; AutoBuildCheck FS12's known red alone; `./batch-check.sh --fast` exit 0 on a full recompile.
- Main's known reds only: InvestCheck (gate.txt), AutoBuildCheck (FS12's replay premise), PlanCheck ((g) and (2),
  gate.txt), and PlanCheck's "each planned in no more than 40 ms" on the loaded laptop (no map code changed; the gate box
  judges timing).
- Village1900Check's known-red row (HT1-H, "today's twin's homes ask a household alone under 1.5 times
  TARGET_RENT_BURDEN", whose cause was the first year without a shop) is green here.
- Restated to the new law (check reality: a settlement's first store opens in weeks):
  - TreasuryCheck's roads (above).
  - HungerCheck sections 1, 2, 3 and 5: the trap now springs in the arrivals' first month, before they have shopped.
    - The planner is asked once they have (`plannedOnceAsked`), and orders at month 4.
    - The shelves' hunger is read in the months the shop is built (short from +2, at worst .787, fed once it sells
      +5).
    - The gate's share is the largest of the three readings.
    - The stall is 6 baskets, so the month-3 gap of 15 takes three.
  - AutoBuildCheck section 7: the first refused order is one of the young city's own shortages; its Streets rank first
    on the new path.
- ★ A slice stopped its own CentralBankCheck run with a process filter, which may have ended other sessions' JVMs (20:10
  to 20:38); the orchestrator was told. The second slice's brief forbade it.

## The ensemble (label ASH3, on b2d7f119c: dd74684f8 merged with main's 0.9.222)

80 of 80 runs on the gate box (33.4 min), scored here against `docs/ensemble/0.9.222.md` (PW9-G's). Its baseline is
committed as `docs/ensemble/ASH3.md`.

**Batch verdict PASS.** The hard criteria passed 10 of 10:
- M1: no month's money audit failed under any policy.
- F1: no run had a LongPlaytest finding, 0 of 16 under each policy, as in the baseline.

23 of 25 criteria passed (one vacuous, one retired, neither counted). Three verdicts changed, all info rows, so none
stops the ship (`docs/contract.md` 4):

- AUTO2 A1, inflation from m240 to the end: PASS to FAIL. The median is 2.79% [2.44% to 3.29%] against the baseline's
  2.83% [1.86% to 3.59%]; 10 of 16 seeds are in the 1-3% band, against the 12 asked. The median barely moved and the
  spread narrowed, but six seeds now sit just above 3%.
- ZERO_HOT H2: FAIL to VACUOUS (no burst to stop; the numbers alone would pass). It reads -1.37% [-4.75% to 3.93%]
  against -0.10%.
- HIGH R2, unemployment minus its twin: FAIL to PASS, +0.65 points [0.05 to 4.46] against +0.41.

**The every-sector halving change.** No row reads investment directly; it would show in growth:
- AUTO2 seeds reach 40,000 people at m586 [460 to 658], against m594 [484 to 660].
- AUTO2 final population is 7.26M [5.06M to 8.50M] against 7.77M [4.00M to 8.87M], or -6.6%, with the low end higher.
- Elsewhere final population moved +9% (ZERO_SLACK), +8% (SHOCK), -7% (HIGH) and -11% (ZERO_HOT), every policy inside
  its 75% band.

The moves go both ways and stay within seed noise. A2 (the longest spell of yoy over 10%) still FAILs as in the
baseline, 14 months [9 to 36] against 13 [5 to 21].

## The merge's dry run (cbs-gate-ASH3-apVFYxe5, on 5384936ad): five new reds, each caused

The dry run exited 1 on new red lines in five harnesses. Each is ASH3's path reaching a premise its fixture took from
main's. None is a fault in the batch's parts; each fixture now causes its premise, or its law reads what the new path
does (check reality).

- **CapitalFlowCheck 9, the coupon twins** (c1445c548). On ASH3's path, whose founding years run with fewer hungry
  months, the bank's margin pays its depositors (Bank.chooseDepositRate()), D$0.233k to the builders in the first
  struck month, shared by what each till holds after the profit tax. On main's path it paid the sectors nothing, and
  the twins read that. The twins now name the interest on the balance aside (BANK_PAYS), as they name the others.
  The balance-of-payments line names what the rest of the city sent abroad, an echo under a thousandth of the coupon.
  The buyback guard's tolerance is relative.
- **GoldStandardCheck 13** (068b7f881). The town on gold sold in 52 months on ASH3's path (D$741k), against 24
  (D$88.6k) on main's, and the last sales spent its reserves, so the sale by hand had none to pay it. The fixture now
  causes them: the bank borrows RESERVES_BY_HAND (D$4k) at the window first.
- **PassThroughCheck 3** (5c2652bb5). The saved city's goods' D$ is 0.486 on ASH3's path against 0.604, a fifth
  stronger. At DEAR 2 its own producers sold the shops their basket under the opening price, and the floor was the
  opening price for nine months (3 of 12 cost-set). The twins are struck at DEAR 4: 1.69-1.80 times the opening price
  in every month, in both twins. DEAR 3 dipped in the eleventh month (11 of 12).
- **CreditCrunchCheck 4** (cf629c955). The played crunch at m270 is not the same city from machine to machine: the
  box's and the laptop's runs part from m156.
  - On the box the lender read a block's rent at 0.268, tested at 0.0586 (main: 0.558 at 0.0473), and passed only the
    till's one block. The insured rate now steps down from ORDER_RATE by RATE_STEP, to RATE_FLOOR, until the lender's
    own reading (Game.lenderReads()) passes more than one.
  - On the laptop one bank offer left the owners 386.8 of 510.7, enough to buy the second block outright. The owners
    now offer again, at most BANK_OFFERS times, until what is left is under half the gap.
- **MonetaryCheck, the 40% rate's inflation** (b4c8b5cec). Bisected by mutant, each run to the original town's
  law:
  - The third look reverted: -0.48 points, unchanged.
  - Retail at the merge base: +0.72.
  - Only Retail.repriceShelf()'s ASH3 line reverted (a short shelf under its floor prices its shortage, finding 6):
    +0.72.
  The 40% rate stops the shops opening, and the groceries run short from about month 70 to the window's close in 14 of
  the 16 towns. The original town runs short in months 70-84 with that line or without it. Priced, the shortage lifts
  the closing shelf toward CLEARING_CAP over its floor: the 40% non-shelter basket rose 11.5% a year against 3.8% at
  3%, and the median town's effect read -11.03 points. At the shelf's floor every town is positive (+0.16 to +1.27).
  A rate that stops the shops investing raises the price of what they cannot stock: the supply side the check already
  holds the original town to (CBK3: BoE 2024, ECB Lane 2023; the cost channel, Barth and Ramey 2001). The laws are
  restated, each beside the line it replaces:
  - The original town's observed sign holds, or its own physical shortage carries the rise (the branch CBK3 wrote
    asserts it does).
  - The pooled headline effect and (b)'s median and 14 of 16 are read with the groceries at the shelf's floor, by the
    same bounds; the observed figures are printed beside them.
  - (c) is unchanged: each contrary town names its shortage.
  Here: pooled +2.14 points at the floor (-0.03 observed), 16 of 16 towns at the floor, median +1.02 (2 of 16
  observed, median -11.03); the observed figures are the box's to the digit.

Run here after the mends, one at a time, each green: CapitalFlowCheck, GoldStandardCheck, PassThroughCheck,
CreditCrunchCheck (Oracle 21.0.4, and Temurin 21.0.13 at 16 processors, the box's JDK), MonetaryCheck in full. The box's
CreditCrunch path is not reproducible here: by the lender's arithmetic on its readings (a block's rent 0.268 at
ORDER_RATE) the step stops near 3%, above RATE_FLOOR; the next dry run shows it.

### Merged with main after ASH4 shipped (f3824910a)

ASH4's dry-run mends (ebca8552c) changed three of the same harnesses. Each conflict keeps ASH4's form as the base.

- **PassThroughCheck:** ASH4's pin replaces ASH3's DEAR 4. It is struck from the city's own imported basket at
  RETAIL_MARKUP (DEAR 1.4), the sounder form of the same mend. Green on the merged path, struck at 2.46 times the saved
  city's goods' D$.
- **CreditCrunchCheck:** ASH4 caps the rate at the played city's own; ASH3's step down then runs from that cap. ASH4
  prices the first bank offer at the month's own price, and ASH3's repeated offers follow it. Green on both JDKs; one
  offer on the merged path, since ASH4's cushion leaves the owners 68.2 to offer after it.
- **MonetaryCheck:** ASH4 strikes (c)'s floor on one basket for both runs, the lowest rate's at the window's open. The
  pooled law reads the headline on that same basket (PriceWindow.headlineAtFloor()), and (b) counts on it.
  Green on the merged path: pooled +2.18 points at the floor (+0.20 observed), 16 of 16 towns at the floor, median
  +1.13 (3 of 16 observed, median -10.85), the original town -0.94 observed and +2.15 at its floors.
- **GoldStandardCheck 13, new on the merged path** (c08f605b3). The town on gold sold in 50 months (D$991k), and in
  the 119th a sale would have left the cover under the law's 40% (BreakCause.COVER). The town floated, and the
  premise "stayed on Gold for all 120" failed. A country whose gold drains is forced off it, as Britain was in
  September 1931. The town now stays on Gold for all 120 months, or leaves it once, by the gold's own break (the vault
  short, the cover, or doubt). The laws read its months on Gold, as before.
- **CapitalFlowCheck:** green unchanged.

- **PriceLevelCheck --twin-1900, new on the merged path: a known red of main's, for HT1-H.** The eight children part first
  at month 17, 16 pairs across the levels and none within one. The first series to part is mkt.DIESEL.demand,
  37.89090722 against 37.89090199. Traced back, one step at a time, on a scratch build that prints each step:
  - Retail's van diesel parts with the city's health ratio (0.92676986 against 0.92676972), and that ratio with the
    hungry share (0.13321384 against 0.13321472). The care, the population, the unburied, the unhoused and the injured
    are the same to the bit.
  - The hungry share parts in one cell (row 7) that held 2^-48 households at its last sale, a census residue that is
    the same at both levels. The census then puts 0.20 people in the cell.
  - At its last sale the cell held 1.3e-20 of a 1900 dollar in all, the last bit of a sum. Divided by its 2^-48
    households, that is 3.6e-6 a household at the factor and 0 at today's prices. So at the factor it asked 4.4e-4
    baskets a household, and at today's prices none.
  - Every other recorded series agrees within 1e-9 until month 43, apart from the homes' jet and coal (1.1e-9 apart
    in month 20, after the diesel).
  - The nudges at 1e-12 do not move that last bit: each level's four cities agree. So the law reads a rounding parting
    as the factor's. This is the latent premise HT1-H holds for PW5's --twin-built onset at month 81.
  - Mutant check: a scratch build that leaves out of the hunger any cell holding under 1e-12 households. The eight then
    part first at month 22 with 7 same-level pairs, a rounding parting, and the law passes.
  - Neither batch's code touches the census or the hunger count. The cell is reached only on the merged path: reverting
    ASH4's household classes, ASH3's Retail or ASH3's Sector each moves the onset to month 22-34, with same-level pairs.
  - The ship file's known-reds rows pass its three lines to HT1-H: cause the parting without a dust cell, and mend
    the census's residue cell or the hunger's reading of it.
- **CarCheck:** red only on its gate.txt lines (known).
- **KeptCheck:** stopped by my local 1500 s limit with no FAIL. The box judges it.

## The ensemble on the new main (label ASH3-2, on 70e49f354: the merge with ASH4's 0.9.223)

ASH4 shipped first, so this batch reran its ensemble on the new main (`docs/contract.md` 3). It ran on the gate box
at 70e49f354, 80 of 80 runs: 24 before it yielded to ASH2's dry run, then 56 in 14.3 min. It was scored here against
`docs/ensemble/0.9.223.md` (ASH4's). Its baseline replaces the first run's as `docs/ensemble/ASH3.md`.

**Batch verdict FAIL, hard 9 of 10.** 23 of 26 criteria pass (one retired, not counted).
- **M1** is 0 months of failed money audit in every policy.
- **F1** is 0 of 16 in four policies, and 1 of 16 in ZERO_HOT: seed 15, month 82, "the window lent beyond eligible
  collateral after haircuts". It is the only verdict that changed: no info verdict moved against ASH4's baseline.
- **The trace.** A scratch probe printed every settle and the audit's two figures. It replayed ZERO_HOT seed 15 to
  month 83 here and matched the box's CSV (fx 1.68094538 and 4175.48773 at m82):
  - Month 82's last settle struck the window at $4,921.28 under a cap of $5,433.12, on the peg.
  - The peg then broke (PEG to FLOAT, the rate 1.00 to 1.68), and the audit read the repriced collateral, $4,182.95.
    Nothing was lent past the cap.
  - Month 83's first settle cut the window to the new cap, $3,478.27, without deferral.
  - This is WM1's path (`docs/queue/WM1.md`; ASH4e's AUTO2 seed 3, m148), and its LongPlaytest row in
    `docs/notes/known-reds.txt` names it.
  - ASH3's diff touches no window, settle, peg, curve or audit code. Its Bank change moves the cards' gain and weight
    arithmetic into methods with the same formulas (paperSaleGain, cityPaperWeight, ratioAfterPaperSale).
  - Under gate rule 3 it passes by name, owned by WM1, as ASH4e's did: the orchestrator's call, 2026-11-29 06:35 ("it is
    WM1's path, the seed-15 m82 window struck before the peg broke, and your diff touches no window code").
- **Growth.** All 16 AUTO2 seeds reach 40,000 people, at m535 [492 to 716] against m590 [477 to 642]. Final
  populations pass T2: AUTO2 7.88M against 7.49M, ZERO_SLACK 5.63M against 5.57M, ZERO_HOT 15,498 against 16,042,
  SHOCK 341k against 224k.
- **Bank failures** (info): AUTO2 57 against 55, ZERO_SLACK 44 against 45, ZERO_HOT 21 against 19, HIGH 40 against 44.

## The second dry run (cbs-gate-ASH3-kUiHgL3e, on 963ca2dfc): one new red, AuctionCheck

The suite passed except one assertion, `AuctionCheck | fixture: the played
market covers the lineup serial` (section 7, lineupInCity), with its exit and
count lines. PriceLevelCheck's three rows held. Reproduced here on the merged
tree. Its cause is outside the batch, and it goes to HT1-H by rule 3:

- **What the fixture asks for.** It plays a city, gives the households
  `HANDED_SPARE` of savings (`handSpare`), and sells three issues in order: a
  10-year bond, a 6-month bill, then a 10-year serial. It requires the serial
  to sell in full at the ceiling. The households' share is caused; the bank's
  is not. `Auction.bankAt` bids the bank's whole room at fair, and the room
  (Game, the bidders' snapshot) is `(equity / capitalMinimum - weightedBook) /
  Bank.RISK_CITY - pending`. That is the played city's bank: its equity and
  its book of loans.
- **The probe** (a scratch AuctionCheck that prints each sale's result):
  - Merged path, the bill: 261.42 sold (households 71.84, bank 189.59).
  - Merged path, the serial: face 256.25, 205.96 sold, short at the ceiling
    4.89%, cover 0.80 (households 112.61, bank 93.35).
  - ASH4's household classes reverted (mX), the serial: sold in full, 240.72
    (households 43.44, bank 197.27), stopping at 3.60% under its 4.60%
    ceiling.
  - So the bank's room after the bond and the bill, 93.35 against 197.27, is
    the difference. The households bid more on the merged path, not less.
- **Bisect, the same fixture:**
  - Green with ASH4's Household, HouseholdBalance and Exchange at the base
    (mX), or with ASH3's Retail at the base (mR).
  - Red with Sector (mS) or Game (mG) at the base, with the same spare,
    $5,077k.
  - So it is reached only by the two batches together, as PriceLevelCheck's
    dust cell was. Neither change touches the auction, the bank's capital
    rule or the fixture.
- **The class.** The fixture finds the bank's room in main's played city
  instead of causing it: HT1-H's class, word for word. The mend there is
  the fixture's: set the bank's room it needs (equity, or a book it clears),
  as `handSpare` already does for the households. The rule after a dry run
  (only the notes and the ship file change) keeps that mend out of this batch.
- **The ship file's row:** `AuctionCheck | fixture: the played market covers
  the lineup serial | HT1-H | 2026-11-29 | ...`. The exit and count lines
  follow it, as PriceLevelCheck's did in this run.

## For the manual

- The buyback card and the holdings card say what the commercial bank books on the paper it gives up and its capital
  ratio after.
- A practice waiting on licences counts as demand for the school that grants them.
- The rollover nets against last year's OPERATING surplus: what the city built is left out.
- The shops build to keep TARGET_HEADROOM (5%) spare, weigh every format when any is short, and a short shelf's price
  climbs above its floor.
- A new town's first shop is ordered in its first months: a store that serves the whole town's need is staffed enough
  at a fraction of its posts.
- Where only the stores that close the town's gap could be staffed together, the shops order that many, and the money
  never cuts the order to fewer: the investor's line says the order is held or declined for it. A count is built only
  where it passes every test it was ordered under (its interest, the money, the staffing), each asked of that count.
