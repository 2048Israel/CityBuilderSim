# WRD1-A · Policy and the first financial reports

[WRD1-A1](WRD1-A1-notes.md) shipped the tutorial, launch note, map panels
and Build in 0.9.341. This part starts from that merge. No rules, prices,
orders or saved values change.

## What players see

★ I counted visible text with the same probe as A1. A whitespace token
containing a letter counts once, including amounts with units. A number
alone does not count. I counted the panel and its controls, excluding
the city and the shared console. JavaFX text must intersect the window
and every scroll clip. A partially visible line counts. No hovers or
closed folds. The views overlap when scrolled, so the rows do not add up.

The replay uses the same quick start and default opening choices. Ravenna,
44.4204 N and 12.22 E, Earth seed 562393446, path 871218370, is paused on
1 January 1900, month 1. Pictures and visible text are in the ignored
`target/WRD1-A-pictures/`. Each pair uses one main and the same founding
record with a new scratch profile. These are 1280 × 720 counts.

| Screen | Before | After |
| --- | ---: | ---: |
| Policy | 110 | 85 |
| Policy at the bottom | 131 | 93 |
| Policy › Wages | 141 | 118 |
| Wages at 33% | 123 | 104 |
| Wages at 66% | 110 | 87 |
| Wages at the bottom | 113 | 84 |
| Transfers, formerly Promises | 115 | 115 |
| Tutorial card 5 including the controls | 13 | 13 |

### Policy on main `9d1f2ccd8`

The first panel said “the floor, a month”, “no band is pinned to the
floor”, “the capital minimum binds” and “the bank has lent nothing yet”.
The wages page labelled $18 as “THE FLOOR”. The current dial already
said “THE MINIMUM WAGE”. There was no remaining “Lowest wage” label
in the opening tutorial. At $21 unskilled base pay the unrounded ratio
displayed as 85%. There were zero filled jobs, zero bands meeting the
surplus test, no branches, an 8.00% minimum capital ratio, zero active
researchers and seven available engineering projects. The city reported
$15 take-home pay and no living costs, so the coverage method returned
its 0% default. Both versions show those figures. The new card explicitly
warns that there are no recorded costs in this case.

★ Policy's first page includes every alert, setting, gauge and link,
including what appears after scrolling and in Wide. Wages also gets its
full page, including staged changes. The tax tile still opens Taxes.
TXS2 owns the tax page. Wages uses “minimum wage” for the law, “base
pay” for the unskilled benchmark and “Market min.” on the short tick
for 70% of the benchmark. The worker's actual unskilled wage is a
separate mark. A higher minimum can affect pay during a shortage.
It need not affect every job.

★ Jerus asked through desk-chat for the three wage ranges to name the
conditions again, a plain count of wage bands and a standard name for
Promises. “Transfers” matches the monthly amount on the card. The band
count has two tests. A band near its market or legal minimum still needs
more workers than jobs. This also explains why a city with people on the
minimum wage can show zero here. The three ranges retain both endpoints.

★ The area name doubles as a navigation key. I changed the area and home
page together, used the same constant on incoming links, and retained
the old name in `homeOf` so previous links keep their destination. Five
`research.json` descriptions also name the tab. Only the tab name
changed there. Research rules, IDs, series and values are untouched.

### Text and evidence

The methods without a class name below are in `ui/PolicyScreen`.
The same rows apply to the narrow panel and Wide. Where one row lists
several labels, the method selects or draws them together.

| Words on screen | Source | When shown and why it holds |
| --- | --- | --- |
| Policy, review settings, preview and apply | `hubPage`, `open`, `openArea`, `applyFoot` | Opening Policy shows the five areas. A dial change is staged before it is applied. |
| Policy alerts, Highlighted, No policy alerts, No highlighted alerts, Other alerts | `needsSection`, `needRow`, `quietLine` | Highlighted counts the full rows. An empty list shows the first empty state. If there are only smaller notices the second appears. The + count includes the first smaller notice and Other alerts excludes it. |
| Settings, 5 areas, badges | `AREAS`, `lawsSection`, `tiles`, `tileCard` | Each badge counts all notices for that area, in the most severe colour. The same five names are on the area's tabs. |
| Residents measured who lacked food, Unaffordable, Supply shortage, not measured yet, Food assistance | `CityNeeds.food`, `CityNeeds.unmeasured`, `HouseholdBalance.getHungerRate`, `TaxPolicy.getFoodAssistance` | Only a food alert. The denominator is the people measured at the last sale. The two causes and any unmeasured people are separate. The link shows the current assistance rate and opens Food. |
| Seniors, No pension, Retirement budget shortfall, Pensions | `pensionerMonth`, `retirementShortfall`, `EconomyManager.getSeniors`, `TaxPolicy.pensionPerSenior` | A retired household row exists and its monthly budget is short. The number is all seniors, the replacement rate is the setting, and no pension means no positive pension per senior. |
| Planned food, hunger and illness, Savings withdrawn, Borrowed | `HouseholdBalance.isGoingShort`, `getDrawn`, `getBorrowed`, `Health.advanceMonth` | A plan below desired purchases is a budget warning. Illness uses measured hunger. Otherwise funds after fixed costs are below subsistence. Withdrawals and positive borrowing are averages per retired household. |
| Active researchers, Projects, Education, Research, No public operating costs | `ResearchView.overview`, `projectCounts`, `go` | Below half a researcher at work, the row highlights open projects if there are any. Field counts are in reach. Cost text depends on the public bill. Education opens Build's Education list and Research opens Policy's Research page. |
| Surplus workers, pay near market minimum or at most 2% above minimum wage, workers may leave | `PopulationManager.surplusInBand`, `LabourMarket.isPinned`, `isPaidTheFloor` | For each affected band the surplus is workforce less staffable posts. The statutory test is tried first. The other case is near that band's market minimum. The number is a surplus, not a forecast of departures. |
| Sector cannot borrow, sectors cannot borrow, months, Subsidies | `BusinessDebtManager.isBorrowingBlocked`, `getBlockedMonths`, `go` | One row counts blocked sectors. Each gets its own remaining term and unit. The alert belongs to Credit and the button opens Transfers › Subsidies. |
| Courses at or above the affordability limit, net tuition, reference pay, City share, Schools | `PolicyPreview.schoolBurden`, `Education.MAX_BURDEN`, `needs` | Excludes NONE. Each fee after scale and subsidy is compared with pay in the required band or unskilled work. One course is named, several are counted. The limit indicates cost pressure. |
| Pensions funded by contributions, Monthly shortfall, general revenue | `EconomyManager.getPensionCoverage`, `getPensionShortfall` | Only with pensions paid and contributions covering less than half. The shortfall is the uncovered amount. |
| Sectors eligible for automatic subsidies, Subsidies last month | `Game.isAutoSubsidised`, `getTotalSubsidyPaid` | Only with eligible sectors and positive spending. Eligibility counts sectors. The sum includes the actual subsidies paid. |
| Rate under the policy rule, Limit, Policy rate, The dials | `DebtManager.ruleRate`, `advisedPolicyRate`, `getPolicyRate`, `go` | For a manual rate at least one point from advice, show the uncapped rule result and any different capped advice. The current rate stays distinct. The button opens the rate in Bank. |
| Central bank credibility, Falling, smoothed inflation, target, Standard rule, below 50% | `CityNeeds.prices`, `credibilityDetail`, `Expectations.missFrom`, `DebtManager.holdingPath` | Only a negative credibility step. If the policy rate also disagrees, credibility stays in the detail. The two signed gaps are in points. The second applies when lean is below one. Only the low-credibility warning explains the expectations weights. |
| Change per US dollar, gold convertibility or peg ended, floating rate and credibility risk | `ForeignAccounts.breakTheHold`, `getLastBreakJump`, `breakReason` | In the break month the percentage is the change in local currency per US dollar. The saved regime identifies gold or the peg, even if policy has changed again. |
| Insufficient reserves, gold cover, purchase limit, loss of confidence, no cause recorded | `ForeignAccounts.BreakCause`, `breakReason` | The recorded reason chooses exactly one explanation. The gold case covers both available gold and the cover test. A missing reason does not imply a particular cause. |
| Gold backing for M0, Required, months of imports, Minimum, The currency | `Game.getGoldCover`, `ForeignAccounts.importCover`, `needs`, `go` | Outside the break month, gold shows low cover and highlights a breach. The peg shows thin reserves only with positive imports. The currency button opens the exchange-rate page. |
| Time to minimum, under a month, at least 10 years, no current reserve sales, at or below the minimum | `reserveTime`, `ForeignAccounts.monthsToFloor` | Positive sales give time at the current pace, allowing for M0 that can be retired under gold. Zero or negative time, no sales and the two display bounds are separate cases. |
| Times the founding price level, Currency reform available, purchasing power | `Game.canReformCurrency`, `PriceIndex.getIndex`, `go` | Only when the reform action is available. The multiple compares price levels. Redenomination changes the currency unit. The button opens the reform controls. |
| Maximum base tax rate, profit, sales, wage, Taxes | `needs`, `TaxPolicy.MAX_INCOME_TAX`, `homeOf` | One, two or three base rates at the limit. The limit is on rates. Receipts can still change. The link selects the single tax when there is one. |
| Zones below land allocations, zone name, Land office | `ZoningView.shortfall`, `ZoningScreen.zonePage`, `open` | Desired area exceeds held area. The one-zone case names and opens that zone. Several open the land overview. |
| Taxes, last month, Base rates, Profit, Sales, Wage, Property per year | `taxesTile`, `CityNeeds.taxRaised`, `taxesBooked`, `TaxPolicy.incomeRatesSplit` | The amount and four chart segments use the last books. One equal base rate or all three different entries use today's settings. Property is annual. |
| Wages, minimum wage/month, minimum wage set/month, base pay, Minimum | `wagesTile`, `FloorView.of`, `LabourMarket.cashGoingRate`, `datesDiffer` | Always the set monthly amount and its share of unskilled base pay. If indexation will produce a different printed value, the separate amount and condition apply from next month. |
| Never binds, Surplus only, Only in surplus, Even in shortage | `wagesTile`, `wageLine`, `FloorView.zoneOf`, `LabourMarket.MIN_MULTIPLE` | Below 70% the market minimum is higher. From 70% through 100% the legal minimum can matter when workers outnumber jobs. Over 100% it can also matter in a shortage. The tips explain the comparison. |
| Wage bands near minimum with excess labour | `CityNeeds.pinnedBands`, `LabourMarket.isPinned`, `PopulationManager.surplusInBand` | Counts bands with excess workers and pay at most 2% above the higher of the market and statutory minima. Zero means no band meets both tests. |
| Credit, minimum capital ratio, minimum leverage ratio, Actual, Exposure, Risk-weighted assets | `creditTile`, `Bank.leverageBinds`, `bindingMinimum`, `bindingRatio` | Compare the two equity requirements. Exposure times the leverage minimum must strictly exceed the capital requirement to lead. The displayed amount always uses the selected denominator. The other ratio has its own minimum. |
| Failed bank, No operating branches, No risk-weighted assets, No exposure | `creditTile`, `Bank.isInsolvent`, `getBranches`, `getWeightedBook`, `exposure` | Failure takes precedence. Otherwise absent branches or a zero denominator explain why a lending ratio may be unavailable. |
| Min, Bank, Required, Actual, Below the required ratio | `creditTile`, `BankRules.Dial` | The dial defines the range. The requirement and, when available, actual bank ratio share that scale. The tinted region is below the minimum. |
| Transfers, net transfers last month, Contributions / pensions, No pensions paid, Automatic subsidies | `promisesTile`, `PolicyPreview.promises`, `EconomyManager.getPensionCoverage`, `Game.isAutoSubsidised` | The total adds pension and EI shortfalls, subsidies, grants and food assistance. The contribution ratio may exceed 100%. With no pension payments the ratio is omitted. The count is eligible sectors. |
| Pensions, EI, Food, Care, Schools, Subsidies, Gross spending | `promisesTile`, `PromisesFlow.of`, `promise` | The six segments show gross outlays, including care and schooling. Their tooltips distinguish these amounts from the net transfer figure. |
| Research, active researchers, discoveries Local and Abroad, available projects, fields, idle staff, Public operating cost | `researchTile`, `ResearchView.overview`, `projectCounts`, `EconomyManager.getResearchBill` | The headline excludes idle staff. The field chart includes them. Each field lists its available projects, including zero. A positive public bill includes payroll and operating expenses. Otherwise the zero-cost label appears. |
| Recent decisions, no decisions recorded, month, History | `recentDecisions`, `isPolicyKind`, `decisionsCard` | Up to three matching entries show their stored labels and open History at the stated month. The empty state makes no claim about current values. The generic link opens History on revenue and surplus. |
| Bank, policy rate and currency reform, The dials, Land office, forest protection, Zoning | `movedLine`, `go`, `open` | The two links always open the Bank's rate controls and the first Zoning page. Currency reform and forest protection belong to the indicated areas. |

### Wages, including proposals and indexation

| Words on screen | Source | When shown and why it holds |
| --- | --- | --- |
| Wages, minimum wage, public and private jobs, base pay, unemployment, gradual adjustment | `areaInfo`, `floorCard`, `LabourMarket.advanceMonth`, `wageStep`, `marketTarget` | The minimum applies to each job after the monthly step toward market pay. Unskilled base pay is the benchmark at balanced supply and demand. A higher minimum can prevent pay cuts and leave excess workers. |
| Minimum wage, per month, at founding prices, set, from next month, Of base pay | `reachHead`, `floorFigures`, `datesDiffer` | Both the cash amount and ratio show their date when the indexed value differs in amount, ratio or zone. Otherwise the caption gives the founding-price setting. |
| Paid up to 2% above the set minimum, unskilled wage, monthly cutoff, nobody, workers | `FloorView.PAID_LIMIT`, `paidUpTo`, `holdsWords`, `LabourMarket.isPaidTheFloor` | Includes workers below the set amount. A nonzero rounded count gives the inclusive upper limit. At zero the card shows actual unskilled pay. |
| Paid more than 2% and up to 10% above the set minimum, This group, share of filled jobs | `reachHead`, `FloorView.NEAR_LIMIT`, `LabourMarket.isNearTheFloor`, `FloorView.nearShare` | The second group excludes the first. The first group's count is repeated with its own cutoff. With no filled jobs the share has no denominator. |
| Expenses, Market min., Unskilled, Base pay, Average, Minimum wage | `wageLine`, `wageKnobWords`, `FloorView.costSum`, `unskilledWage`, `goingRate`, `averageWage` | The marks compare monthly living costs, 70% of unskilled base pay, actual unskilled pay, base pay and a positive finite average. The knob uses next month's effective minimum, including a staged change. A crowded name remains in its tooltip. |
| Current amount, adjustment, 1/200 of the range, Set minimum wage to | `floorCard`, `LabourMarket.cashAt`, `cashMinimumWage`, `Game.setMinimumWage` | The control works in founding prices. The button quotes today's cash value of the proposed setting. The signed adjustment and step are separate. Applying stores the setting. |
| Minimum wage at current prices, Setting, Proposed minimum, from next month | `floorFigures`, `floorEffects`, `PolicyPreview.floorNextAt`, `floorCappedAt` | The preview compares the two effective minima in today's money. Under average wage indexation the requested setting and effective amount can differ. |
| Maximum target, Minimum target, Target, share of average pay | `FloorView.tieWords`, `LabourMarket.tieShareSetAt` | Only when wage indexation changes the staged amount. The limit applies to the target share. The next minimum also respects the dial bounds. |
| What it would do, fixed employment, no migration, wages adjust over about a year | `floorEffects`, `PolicyPreview.floorHoldAt`, `targetsAt`, `LabourMarket.wageStep` | The estimates compare settings at the same employment and market conditions. The first month respects the new minimum. The longer projection uses wage targets. |
| Pay below the minimum unchanged, Below proposed minimum today, Workers paid less next month | `PolicyPreview.floorHoldAt`, `FloorView.nextUnchanged` | Same effective minimum, increase and cut are distinct. An increase counts people below next month's new minimum today. A cut counts only people who would earn less than under the old setting next month. |
| Their average pay next month, share of filled jobs | `FloorView.liftedPayToday`, `liftedPayNext`, `ofFilled` | For a change the row compares the affected group's average now and next month under the proposal. The count is accompanied by its share when positive. No group means no average. |
| Workers reaching the new minimum under either setting, average pay next month, workers getting a raise sooner, average target pay | `FloorView.anywayWords`, `PolicyPreview.floorHoldAt` | Only on a rise. Market pay next month reaches or exceeds the new minimum for the first subset. For the second only the target reaches it. Each average uses its own group's count. Empty groups are omitted. |
| Falling pay limited by the minimum, Pay above both minimums | `floorEffects`, `PolicyPreview.floorHoldAt`, `LabourMarket.wageStep` | A separate count appears when people starting at or above the new minimum would take a larger cut without it. Pay exceeding both minima next month is the same under either setting. |
| Payroll next month, monthly payroll in about a year, Public payroll | `FloorView.payrollNextThen`, `payrollThen`, `PolicyPreview.cityPayrollAt`, `staffPay` | The first two totals use all filled jobs. The public estimate adjusts the current education, healthcare and city-funded research payroll by the difference in target pay. |
| Full-time minimum wage, monthly take-home pay, deductions | `jobPaysCard`, `FloorView.of`, `TaxPolicy.payslipShare` | At the set minimum after the lowest wage band's wage tax, pension, EI and health deductions. A proposal leaves this example at the current setting. |
| Living alone, Rent, Purchases, Fees, Balance | `HouseholdAccounts.costOfLivingAlone`, `FloorView.left`, `jobPaysCard` | One household's average rent plus purchases and fees per person, including fares. A positive balance is take-home pay left over. |
| Coverage, below 100%, no living costs recorded, defaults to 0% | `PolicyPreview.floorJobCover`, `jobPaysCard` | Below 100% with costs, pay falls short. With zero costs the model returns zero. The original red indication stays and text identifies the missing costs. It does not infer a housing arrangement. |
| Minimum / average wage, Kaitz index, shaded range, OECD data, countries, Canada, proposed setting | `averageGaugeCard`, `FloorView.nearestRank`, `WorldMeasures.load` | The ratio needs an average wage. Country observations use finite ratios only. The range includes the 10th and 90th percentile marks. Extremes and Canada are drawn when available. The proposed share uses the effective amount. |
| Above the shaded range, unskilled and diploma jobs | `FloorView.readsHighWords`, `lowBandsShare` | Only with a defined ratio above the upper mark. The share counts filled jobs in the two lowest bands. It need not explain why the ratio is high. |
| Wage indexation, Prices, Average wage, Fixed amount, in force | `tieCard`, `tieName`, `tieSays`, `floorTieWords`, `LabourMarket.FloorTie` | Prices follows living costs by default. Average wage targets 15%–70% of previous average pay. Inflation reduces purchasing power of a fixed cash amount. The active choice is marked. |
| Current share, current average, awaiting wage data, target, indexed to living costs, fixed monthly amount | `enteringWords`, `FloorView.enteringShare`, `LabourMarket.getTieShare` | Before a switch, the entering target is bounded. An out-of-range current share is separate. Missing average pay uses the default target. Prices shows founding money and fixed shows current money. |
| Apply, Leave it as it is, After school | `tieFoot`, `Game.setFloorTie`, `wagesPage`, `ServicesScreen.AFTER_SCHOOL` | Apply changes indexation. Cancelling clears the pending selection. The education link opens Services › Education › After school. |

### Links to Transfers

| Words on screen | Source | When shown and why it holds |
| --- | --- | --- |
| Transfers, Policy › Transfers | `PolicyScreen.AREAS`, `PROMISES_HOME`, `homeOf`, `Frame.path` | The tile, tab, page, breadcrumb and dock identify the same area. The old route also opens the matching page. |
| Policy, Taxes, Wages, Credit, Transfers | `FirstHour.POLICIES`, `FirstHour` policy chips, `FirstHourBench.policyTabs` | Card 5 names four actual tabs, including Wages. Internal chip IDs stay fixed. |
| Use the defaults, change later in Policy › Transfers | `OpeningPolicies.panel`, `titleWithDefaults`, `startAsItStands`, `FirstHour.DEFAULTS` | The initial settings can be changed later. First-city defaults starts without applying a staged change. |
| Policy › Transfers › Food or Pensions | `Alerts.Page`, `NeedsBar.pageWords`, `PolicyScreen.go` | The two alert targets and the food link retain their specific pages. |
| Policy › Transfers, Subsidies, Pensions, Out of work, Health, Schools, Food | `GovernmentScreen.policyPlace`, `journalDoor`, `pensionAlarm`, `subsidiesSpendDetail`, `ServicesScreen.priceLine`, `subsidyLine`, `SummaryScreen.goTo`, `PeopleScreen.outsideGroup` | Their existing buttons and row clicks use the area constant and their original subpage. The EI link still opens Out of work. |
| Monthly transfers, Gross spending on six programmes | `promisesMoney`, `PromisesFlow.total` | The Money view combines the six outlays before subtracting their dedicated funding. |
| Transfers › Food, EI claimants and benefits, last month's payments | `outOfWorkPage`, `eiNow`, `PromisesFlow.of` | The EI estimate is for current claimants. The list shows booked payments. The food link quotes the assistance setting. |
| Transfers in the five research descriptions | `research.json` lines 525, 537, 543, 549, 555, `ResearchScreen.touchesWords` | Names match the tab for pensions, student loans, EI and health. These descriptions do not unlock controls. |

### Pictures and checks

`base341` and `policyFinal` hold both 1280 × 720 sets. Append `-960`
for 960 × 540. I inspected the new Policy panel, lower scroll, Wide,
Wages at four scroll positions and Wide, Transfers and tutorial card 5.
They fit. The short tick label leaves space at 480 px in the chart
fixture. Desk-chat received the first pair and both updates.

The extra `opening.png` pair records the tab reference on the old
opening form. It fits at 1280. On both builds its fixed-width panel
extends beyond the 960 window on both sides, including the defaults
button. GLB1-B owns that form and its fit under [GLB1](GLB1.md).
Only the instruction pointing at the renamed area changed here. No
start screen, founding, Esc or menu work is included.

* `PolicyPagesCheck.namesApart` caught the first long label in the
  spread fixture. The first shortening worked on Windows. On the box,
  all 120 permutations at 480 px still needed more than one row for
  $5, $14, $23, $32 and $41. “Expenses” and “Market min.” fit with
  the existing 6 px gap, marks and tooltip requirements. The box
  run before TXS2 passed all 1,411 assertions including the new wage
  scale, counts and two legacy links.
* `KeptCheck.researchSchoolsAndBooks` initially still looked for the
  old payroll label. After restating that label, the check found
  $59.5k of public payroll, including $6,221 in research, distinct
  from $53.3k for education and care alone. The saved page also held
  its nodes when redrawn. The gate box run had only the recorded
  CKP1 General care failure, 25 of 26 parts kept. The first laptop
  run also reproduced UIW1, the Household money and Sectors picture
  differences with equal signatures. Neither comparison changed.
* Searches for reflective readers covered all seven touched UI
  classes. No direct `Class.forName` lookup of a changed caption
  was found. The staging, policy flags and Government coupon checks
  still exercise the same fields and methods.
* `./batch-check.sh --fast` passed with no firm stale findings. The
  named run on `0eb0808a9` passed PolicyPagesCheck, PolicyPreviewCheck,
  PanelPagesCheck, FirstHourCheck, OpeningPoliciesCheck, NewGameCheck,
  NeedsBarCheck, ZoningViewCheck, MoneyWordsCheck, AlertsCheck,
  PolicyOpenCheck, DiscoveryCheck, ResearchViewCheck, DrawnEdgeCheck
  and FB13Check. The CUR1d ensemble took the box during the run and
  the script completed on the laptop.
* In that run `KeptCheck` section 103 also saw two different pixels
  on the fourth fixed Partners chart. The chart and its fixed inputs
  are unchanged from main. The same rendering problem is recorded in
  [HT1-H2](HT1-H2-notes.md) and [SFP1](SFP1-notes.md). The untouched
  repeat on the laptop gave 0, 0, 0, 0, 0 differing pixels and exit 3
  with known failures only. No tolerance, warning, signature or fixture
  changed. No exception added.
* Merge `66901302d` took TXS2 from `edaf3c716`. Its Taxes page,
  extra slider and signature check in `KeptCheck.policyDialsKeep`
  remain intact. The link to Schools now uses Transfers.
  `--fast` had zero firm findings. `PolicyPagesCheck` passed all
  1,533 assertions. `FirstHourCheck` and `PolicyPreviewCheck` passed.
  `KeptCheck` ended with known failures only (exit 3).
* Merge `f0232442e` took HHS2 from `21d034fe9`. The employment
  insurance link on People still opens Out of work under Transfers.
  `HouseholdAccounts.costOfLivingAlone` still adds rent per household,
  purchases per person and fees per person. `--fast` had zero firm
  findings and the box passed `PanelPagesCheck`, `MoneyWordsCheck`
  and `PolicyPagesCheck`. Main's next change, `740920e7b`, only
  amended the review rules. The pick is ALL because the five tab
  references in `research.json` bring in the building templates.

## For the manual

The Policy tabs are Taxes, Wages, Credit, Transfers and Research.
Transfers includes pensions, employment insurance, food assistance,
health, schools and subsidies. The Wages panel compares the monthly
minimum wage with unskilled base pay and average pay. Its employment
groups refer to filled jobs at current wages. The staged estimates
compare next month's pay with longer-term targets at fixed employment.
