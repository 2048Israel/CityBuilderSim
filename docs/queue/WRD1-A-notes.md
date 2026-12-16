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
`target/WRD1-A-pictures/`. All final pairs use main `60c11b625` and the same founding
record with a new scratch profile. These are 1280 × 720 counts.

| Screen | Before | After |
| --- | ---: | ---: |
| Policy | 110 | 100 |
| Policy at the bottom | 131 | 92 |
| Policy › Wages | 141 | 117 |
| Wages at 33% | 123 | 103 |
| Wages at 66% | 110 | 87 |
| Wages at the bottom | 113 | 84 |
| Transfers, formerly Promises | 115 | 115 |
| Tutorial card 5 including the controls | 13 | 13 |
| Finances | 101 | 83 |
| Finances at 33% | 132 | 99 |
| Finances at 66% | 156 | 113 |
| Finances at the bottom | 152 | 121 |
| Finances with a $50,000 overdraft | 117 | 100 |
| Bank | 127 | 93 |
| Bank at 33% | 117 | 95 |
| Bank at 66% | 111 | 90 |
| Bank at the bottom | 110 | 76 |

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
Promises. “Transfers” names the programmes on the tab. The band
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
| Planned discretionary spending, Savings withdrawn, Borrowed | `HouseholdBalance.isGoingShort`, `getDrawn`, `getBorrowed` | Compare the retired group’s discretionary plan with its desired spending. The other branch reports withdrawals and positive borrowing per household when fixed costs leave less than the price of a basic basket. |
| Active researchers, Projects, Education, Research, No public operating costs | `ResearchView.overview`, `projectCounts`, `go` | Below half a researcher at work, the row highlights open projects if there are any. Field counts are in reach. Cost text depends on the public bill. Education opens Build's Education list and Research opens Policy's Research page. |
| Surplus workers, pay near market minimum or at most 2% above minimum wage, workers may leave | `PopulationManager.surplusInBand`, `LabourMarket.isPinned`, `isPaidTheFloor` | For each affected band the surplus is workforce less staffable posts. The statutory test is tried first. The other case is near that band's market minimum. The number is a surplus, not a forecast of departures. |
| Sector cannot borrow, sectors cannot borrow, months, Subsidies | `BusinessDebtManager.isBorrowingBlocked`, `getBlockedMonths`, `go` | One row counts blocked sectors. Each gets its own remaining term and unit. The alert belongs to Credit and the button opens Transfers › Subsidies. |
| Courses at or above the affordability limit, net tuition, reference pay, Tuition waived, Schools | `PolicyPreview.schoolBurden`, `Education.MAX_BURDEN`, `needs` | Excludes NONE. Each fee after scale and subsidy is compared with pay in the required band or unskilled work. One course is named, several are counted. Reaching the limit can prevent enrolment. |
| Pensions funded by contributions, Monthly shortfall, general revenue | `EconomyManager.getPensionCoverage`, `getPensionShortfall` | Only with a positive current pension cost and contributions covering less than half. The shortfall is the uncovered amount. |
| Sectors eligible for automatic subsidies, Subsidies last month | `Game.isAutoSubsidised`, `getTotalSubsidyPaid` | Only with eligible sectors and positive spending. Eligibility counts sectors. The sum includes the actual subsidies paid. |
| Rate under the policy rule, Limit, Policy rate, The dials | `DebtManager.ruleRate`, `advisedPolicyRate`, `getPolicyRate`, `go` | For a manual rate at least one point from advice, show the uncapped rule result and any different capped advice. The current rate stays distinct. The button opens the rate in Bank. |
| Central bank credibility, Falling, smoothed inflation, target, Standard rule, below 50% | `CityNeeds.prices`, `credibilityDetail`, `Expectations.missFrom`, `DebtManager.holdingPath` | Only a negative credibility step. If the policy rate also disagrees, credibility stays in the detail. The two signed gaps are in points. The second applies when lean is below one. Only the low-credibility warning explains the expectations weights. |
| Change per US dollar, gold convertibility or peg ended, floating rate and credibility risk | `ForeignAccounts.breakTheHold`, `getLastBreakJump`, `breakReason` | In the break month the percentage is the change in local currency per US dollar. The saved regime identifies gold or the peg, even if policy has changed again. |
| Insufficient reserves, gold cover, purchase limit, loss of confidence, no cause recorded | `ForeignAccounts.BreakCause`, `breakReason` | The recorded reason chooses exactly one explanation. The gold case covers both available gold and the cover test. A missing reason does not imply a particular cause. |
| Gold backing for M0, Required, months of imports, Minimum or Reference, The currency | `Game.getGoldCover`, `ForeignAccounts.importCover`, `needs`, `go` | Outside the break month, gold shows low cover and highlights a breach. The peg shows thin reserves only with positive imports. Canada’s dated peg uses exhaustion as the break point. The currency button opens the exchange-rate page. |
| Time to minimum or reference, under a month, at least 10 years, no current reserve sales, at or below the minimum | `reserveTime`, `ForeignAccounts.monthsToFloor` | Positive sales give time at the current pace, allowing for M0 that can be retired under gold. Zero or negative time, no sales and the two display bounds are separate cases. |
| Times the founding price level, Currency reform available, purchasing power | `Game.canReformCurrency`, `PriceIndex.getIndex`, `go` | Only when the reform action is available. The multiple compares price levels. Redenomination changes the currency unit. The button opens the reform controls. |
| Maximum base tax rate, profit, sales, wage, Taxes | `needs`, `TaxPolicy.MAX_INCOME_TAX`, `homeOf` | One, two or three base rates at the limit. The limit is on rates. Receipts can still change. The link selects the single tax when there is one. |
| Zones below land allocations, zone name, Land office | `ZoningView.shortfall`, `ZoningScreen.zonePage`, `open` | Desired area exceeds held area. The one-zone case names and opens that zone. Several open the land overview. |
| Taxes, last month, Base rates, Profit, Sales, Wage, Property per year | `taxesTile`, `CityNeeds.taxRaised`, `taxesBooked`, `TaxPolicy.incomeRatesSplit` | The amount and four chart segments use the last books. One equal base rate or all three different entries use today's settings. Property is annual. |
| Wages, minimum wage/month, minimum wage set/month, base pay, Minimum | `wagesTile`, `FloorView.of`, `LabourMarket.cashGoingRate`, `datesDiffer` | Always the set monthly amount and its share of unskilled base pay. If indexation will produce a different printed value, the separate amount and condition apply from next month. |
| Below target range, Below 70%, May bind in surplus, May bind in shortage | `wagesTile`, `wageLine`, `FloorView.zoneOf`, `LabourMarket.marketTarget`, `wageStep` | The zones compare the legal minimum with unskilled market targets. Below 70% it is below the target range. From 70% through 100% it can bind in surplus or while wages rise in a shortage. Above 100% it can bind even against a shortage target. |
| Wage bands near minimum with excess labour | `CityNeeds.pinnedBands`, `LabourMarket.isPinned`, `PopulationManager.surplusInBand` | Counts bands with excess workers and pay at most 2% above the higher of the market and statutory minima. Zero means no band meets both tests. |
| Credit, minimum risk-based ratio, minimum leverage ratio, Actual, Total assets, Risk-weighted assets | `creditTile`, `Bank.leverageBinds`, `bindingMinimum`, `bindingRatio` | Compare the two equity requirements. Total assets times the leverage minimum must strictly exceed the capital requirement to lead. The displayed amount always uses the selected denominator. The other ratio has its own minimum. |
| Failed bank, No operating branches, No risk-weighted assets, Leverage ratio unavailable | `creditTile`, `Bank.isInsolvent`, `getBranches`, `getWeightedBook`, `exposure` | Failure takes precedence. Otherwise absent branches or a zero denominator explain why a lending ratio may be unavailable. |
| Min, Bank, Required, Actual, Below the required ratio | `creditTile`, `BankRules.Dial` | The dial defines the range. The requirement and, when available, actual bank ratio share that scale. The tinted region is below the minimum. |
| Transfers, pension and EI gaps plus subsidies, student grants and food assistance, Contributions / current pensions, Automatic subsidies | `vitalCells`, `promisesTile`, `PolicyPreview.promises`, `EconomyManager.getPensionCoverage`, `Game.isAutoSubsidised` | Positive gaps add separately. Pensions use the current rate even while paused. Coverage may exceed 100%. Zero current cost replaces the ratio with a notice. The count is eligible sectors. |
| Pensions, EI, Food assistance, Health, Schools, Subsidies, Gross spending | `promisesTile`, `PromisesFlow.of`, `promise` | The six segments show gross outlays, including care and schooling. Their tooltips distinguish these amounts from the five components above. |
| Research, active researchers, discoveries Local and Abroad, available projects, fields, idle staff, Monthly public operating cost | `researchTile`, `ResearchView.overview`, `projectCounts`, `EconomyManager.getResearchBill` | The headline excludes idle staff. The field chart includes them. Each field lists its available projects, including zero. A positive public bill includes payroll and operating expenses. Otherwise the zero-cost label appears. |
| Recent decisions, no decisions recorded, month, History | `recentDecisions`, `isPolicyKind`, `decisionsCard`, `decisionWords` | Up to three matching entries show the recorded decisions with the price basis for minimum wage amounts and open History at the stated month. The empty state makes no claim about current values. The generic link opens History on revenue and surplus. |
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
| Current share, current average, awaiting wage data, target, indexed to living costs, fixed monthly amount | `enteringWords`, `FloorView.enteringShare`, `LabourMarket.getTieShare` | Before a switch, the entering target is bounded. Out-of-range shares show the possible direction unless the relevant setting bound precludes it. Missing average pay uses the default target. Prices shows founding money and fixed shows current money. |
| Apply, Leave it as it is, After school | `tieFoot`, `Game.setFloorTie`, `wagesPage`, `ServicesScreen.AFTER_SCHOOL` | Apply changes indexation. Cancelling clears the pending selection. The education link opens Services › Education › After school. |

### Links to Transfers

| Words on screen | Source | When shown and why it holds |
| --- | --- | --- |
| Transfers, Policy › Transfers | `PolicyScreen.AREAS`, `PROMISES_HOME`, `homeOf`, `Frame.path` | The tile, tab, page, breadcrumb and dock identify the same area. The old route also opens the matching page. |
| Policy, Taxes, Wages, Credit, Transfers | `FirstHour.POLICIES`, `FirstHour` policy chips, `FirstHourBench.policyTabs` | Card 5 names four actual tabs, including Wages. Internal chip IDs stay fixed. |
| Use the defaults, change later in Policy › Transfers | `OpeningPolicies.panel`, `titleWithDefaults`, `startAsItStands`, `FirstHour.DEFAULTS` | The initial settings can be changed later. First-city defaults starts without applying a staged change. |
| Policy › Transfers › Food or Pensions | `Alerts.Page`, `NeedsBar.pageWords`, `PolicyScreen.go` | The two alert targets and the food link retain their specific pages. |
| Policy › Transfers, Subsidies, Pensions, Out of work, Health, Schools, Food | `GovernmentScreen.policyPlace`, `journalDoor`, `pensionAlarm`, `subsidiesSpendDetail`, `ServicesScreen.priceLine`, `subsidyLine`, `SummaryScreen.goTo`, `PeopleScreen.outsideGroup` | Their existing buttons and row clicks use the area constant and their original subpage. The EI link still opens Out of work. |
| Monthly transfers, Gross costs on six programmes | `promisesMoney`, `PromisesFlow.total` | The Money view combines the six costs at the current pension rate before subtracting their dedicated funding. |
| Transfers › Food, EI claimants and benefits, last month's payments | `outOfWorkPage`, `eiNow`, `PromisesFlow.of` | The EI estimate is for current claimants. The list shows booked payments. The food link quotes the assistance setting. |
| Transfers in the five research descriptions | `research.json` lines 525, 537, 543, 549, 555, `ResearchScreen.touchesWords` | Names match the tab for pensions, student loans, EI and health. These descriptions do not unlock controls. |

### Pictures and checks

`base341` and `policyFinal` hold the first 1280 × 720 sets. Append `-960`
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

### Finances and Bank on main `60c11b625`

★ After CUR1 I built both sets of pictures on that main. The first
four rows for each report in the count above use the same scroll
positions in the panel. I also checked Wide and repeated each size with
an overdraft. Changing a label can let another row into the visible
area. I counted that row too.

At month 1 the quick start has $2.59M in the treasury, no revenue,
no issued debt and a 3.00% rate, rated AAA. In the second fixture I
set cash to −$50,000 without issuing any debt. Main showed “no debts”
beside $50.0k owed in the bottom console. Finances also said “no city
debt” and “Nothing owed”, alongside a $50.0k overdraft and a 13.00%
rate, rated CCC. Both builds have zero maturities, zero coupons and
the same $50.0k liability. The error was in the scope of the labels.

★ The console now counts issues. It still shows total debt beside
the count. The report names the face value, carrying value and market
value where each is used. The cash balance can change before settlement.
The warning describes what happens to the shortfall that remains.
All amounts, currency marks and units still go through CUR1's formats.

### Finances text and evidence

The screen methods here belong to `FinancesScreen` unless qualified.
The rows group a label, its values and its help where they have the
same source.

| Words on screen | Source | States and proof |
| --- | --- | --- |
| Issues, Issues 0, Open Debt issues, total debt including overdraft, advances and indexation | `BottomConsole.wing`, `bookWords`, `Game.getCityDebt`, `DebtManager.getDebt` | The count is the register size even when cash is negative. OWED in the console adds the cash shortfall, advances and positive accrued indexation to principal. |
| Debt issues, No issues outstanding, No maturities | `BottomConsole.drawCard`, `debt`, `reading`, `BookDesk.of` | The link opens the register. An empty list has no issue to repay. An absent next issue gives no maturity date regardless of other liabilities. |
| About Finances, issued debt, payment schedule, up to five maturities, rollover, yield limit and bank resolution | `FinancesPanel.foot`, `pageInfo`, `HEAD_INFO`, `standingRow`, `nextDueCard`, `Auction.ceilingOf` | Both layouts. The register excludes advances and the overdraft. The chart covers scheduled payments. The next list is capped at five. A lower yield setting cannot lower the effective limit below fair yield. |
| TREASURY, Change last month, No prior data, Government | `FinanceFigures.hub`, `kpis`, `Game.getCash`, `hasTreasuryMonth`, `getTreasuryChange` | Signed cash on every draw. A closed month supplies the change, including zero. Before that there is no prior reading. The link opens Government. |
| ISSUED DEBT, Face value, % of GDP, No GDP, Overdraft, Advances | `FinanceFigures.hub`, `kpis`, `DebtManager.getAllPrincipal`, `Pieces.annualGdp` | Both layouts label issued principal and retain the face value note even at zero. Positive GDP permits the ratio. Wide adds each positive liability separately, including both together. |
| The book lists debt issues and market prices | `kpis`, `FinanceFigures.hub`, `FinanceSheets`, `BookDesk.of` | The link opens the register even when empty. A quoted market price is not a guaranteed reverse auction price. |
| Your rate, Treasury bill rate, rating, minimum, policy rate and risk premiums | `FinanceFigures.yourRate`, `kpis`, `Game.getInterestRate`, `DebtManager.getRate`, `floorRate` | The rate is the bill quote. Wide adds its floor and the rating. An issue with a different term can have a different yield. |
| COUPON, Next month, % of revenue, No revenue, Bill principal at maturity, last month's interest expense | `couponNote`, `kpis`, `FinanceFigures.hub`, `DebtManager.getMonthlyCoupon`, `getNotePrincipal`, `NationalAccounts.getInterestExpense` | Coupons sum the current issues. Nonpositive revenue suppresses the ratio. Positive bill principal is separately due at maturity. Accruals, including discounts, enter the closed month's expense. |
| NEXT DUE, None, No maturities, manual or rollover on, repayment schedule | `soonest`, `kpis`, `FinanceFigures.hub`, `nextDueCard` | No issue gives None. Otherwise the amount belongs to the earliest issue, even when several dates tie. The mode describes the setting without promising a sale. |
| Overdraft amount, central bank coverage at settlement, policy rate, limit in months of revenue, mandatory bills and arrears | `alertBands`, `DebtManager.getOverdraft`, `Game.settleTreasury`, `treasuryPays`, `discretionaryRoom`, `CentralBank.advanceToTreasury`, `advancesInterestDue` | Positive overdraft only. It enters the borrowing rate. The central bank creates money for the remaining gap and charges interest on advances. At the ceiling or with arrears, discretionary spending requires cash. Mandatory payments can exceed it. Unpaid discretionary bills accrue arrears. Refused purchases do not. |
| Treasury bill rate at its ceiling, more debt and the policy rate | `alertBands`, `DebtManager.atCeiling`, `getRate`, `YieldCurve` | At the cap the bill rate cannot rise further at this policy rate. The funding floor can contribute before both spreads reach their maxima. |
| Foreign default penalty before the cap, percentage points, months since default, about five years | `alertBands`, `DebtManager.countryPremium`, `getDefaultScar`, `foreignRate`, `Auction.ceilingOf` | From 0.05 percentage points. The factor 0.9885 per month halves the extra premium in about 60 months. The domestic bill formula has no direct penalty. Foreign bids can still affect auctions. |
| Bank failed, resolution cost, Resolve, ownership and funding | `alertBands`, `rescueWords`, `Game.canResolveBank`, `bankRecapitalisationNeeded`, `resolveBank`, `settleTreasury` | On the main page `showOnHub` scrolls to Settings. From another page `hubPage` opens the choices. The action is in `rescueRows`. The amount covers the deficit and capital required. Owners lose their shares. The fund takes ownership. The treasury pays and any remaining cash deficit becomes an advance. |
| Bank pages, Money, The bond market | `movedLine`, `CentralBankScreen.openBooks`, `BankScreen.openBonds` | Both layouts expose the same two links to Bank. Money is part of the central bank's books. |
| Cash, fund and issued debt, By line, By holder, green and red balances | `citySheetCard`, `CityBalance.of`, `BookDesk.of` | Treasury plus fund less debt at carrying value. The overdraft reduces cash. Central bank advances and physical assets sit outside this calculation. Both groupings use the same totals. |
| Cash + fund, Treasury cash, Fund assets including cash, empty, Open, The position, The city's fund | `ownsColumn`, `CityBalance.of` | Cash can be negative. A fund without a displayed balance still opens. A positive balance includes fund cash. The treasury block opens The position. |
| Issued debt, No issues outstanding, carrying value, Who holds it, Open this issue | `owesColumn`, `BookDesk.of` | With issues, each block gives carrying value by investor group or issue. A group links to Who holds it and a line to its details. Only By line shows the empty notice. By holder omits groups without a positive balance. |
| Cash + fund less issued debt, Face value of GDP, Market value and block instructions | `gapBlock`, `citySheetCard`, `DebtManager.getAllPrincipal`, `getTotalMarketValue` | The gap uses carrying value. The GDP percentage uses face value when available. Market value is separate. The issue or holder instruction appears only with rows. |
| Debt service, No revenue, Monthly coupon, Revenue, Due over 12 months, Next 12 months, Low, Moderate and High | `serviceBand`, `ServiceBand`, `FinanceFigures.service`, `CityNeeds.serviceLevel` | No ratio without positive revenue. One marker compares monthly coupons with revenue. The other compares principal and coupons due in 12 months with 12 times revenue. The grade is for the second measure. Low includes 12%, moderate includes 25%, high exceeds 25%. The link opens Debt service. |
| Payment schedule, principal and coupons by year, Later, broken column, No scheduled payments on issued debt | `ladderCard`, `ladderChart`, `ladderScale` | From next month through twelve calendar years, then one combined column. The break above twice the largest of the first twelve columns changes the height only. An empty schedule is possible with an overdraft. |
| Peak, payments over half of annualised revenue, refinancing cost warning, Foreign debt, proposal total, column details | `ladderChart`, `rungTip`, `ladderKey`, `CityNeeds.YEAR_WALL` | Peak uses amounts already owed. Positive revenue and a peak over 50% trigger the warning. Foreign amounts have their own edge and key. A positive proposal adds a separate total. Empty years have no scheduled payments. |
| No maturities, Due last month, Funds raised or No funds raised, Repaid last month | `nextDueCard`, `fellDueWords`, `Rollover.getLastDue`, `getLastRaised`, `Game.getTreasuryRepaid` | No issue leaves Borrow available. Last month's rollover reports whether any money was raised, including partial funding. Otherwise the chip gives principal repaid where recorded. |
| Settings, By hand, like for like, 12-month bills, yield setting, Fill it, Automatic, Wait for my button | `standingRow`, `rolloverWords`, `capWords`, `rescueWords`, `Auction.ceilingOf` | All three rollover modes. The cap names the tail, the selected percentage or the market limit. Fair yield sets the minimum. Resolution mode gives way to the action on failure. |
| Borrow at home, 10-year fair yield, Borrow abroad, Open and currency or Closed, Buy back and Treasury balance | `areaWords`, `rolloverFair`, `DebtManager.foreignWindowOpen`, `foreignRate`, `Game.getCash` | The domestic example is a 120-month issue. The foreign benchmark and currency appear only while the foreign market is open. Treasury balance remains signed. |
| Assets to sell for withdrawal, Unpaid transfer, Paid to treasury, Annual surplus share | `areaWords`, `TreasuryFund.getToRaise`, `payTransfer`, `getTransferShort`, `getTransferPaid`, `getDial` | In order of precedence, a positive asset sale target, a transfer shortfall, a payment, then the annual contribution setting. The fund's current value is separate. |

### Bank text and evidence

At month 1 a Commercial Bank already stands but has no open branch. On
main two explanations referred to the first month. The same condition
can occur after a later construction. The risk-based minimum and target
both read 8.0%, the upper threshold 10.5% and the required return 12.50%.
No loan or deposit balance has yet been recorded. Both versions show
the same annual rates, including 3.00% for policy, 0.00% for deposits,
3.36% for funding, 4.49% for prime, 21.34% for cards, 3.99% for the
carry trade and 4.01% for the ten-year insured rental mortgage.

★ I took desk-chat's suggestion to use “the bank” in all three opening
lines. The first monthly update after construction opens it. I kept
the no-bank, waiting and failed states separate. I also distinguished
the dividend rule from a payment and the warrant strike value from
the market value of an option. The methods below are on `BankScreen`
unless qualified.

| Words on screen | Source | States and proof |
| --- | --- | --- |
| Overview, capital requirements, risks and interest rates, When the bank fails | `head`, `overviewPage`, `failsDoor`, `FinancesScreen.open` | The overview links figures to their reports. The failure link opens the resolution setting in Finances even if the bank is healthy. |
| The bank opens when you run the month, shareholder capital, interest-free central bank funding, commercial borrower rates, deposits | `bankNotOpenYet`, `statusNow`, `actionCards`, `Game.getBankBranchesStanding`, `Game.refreshBank`, `Bank.refresh`, `Bank.openBranches`, `Game.capitaliseBank` | A building stands but the branch count is zero. This covers founding and later construction. Opening requests capital. The central bank can supply funds before opening. Deposits can fund loans after opening. |
| No commercial bank, Build a Commercial Bank, shareholder and depositor funding | `actionCards`, `Bank.status`, `BuildScreen.openOnBuilding` | No open branch and none standing. The link selects Commercial Bank. A lender can use central bank funds while the city has no bank. |
| Equity does not match its components, Equity discrepancy, Please report | `actionCards`, `Bank.equitySplitResidual` | Only on a failed reconciliation. The amount is the absolute difference between equity and paid-in capital plus retained earnings and preferred shares. |
| Balance sheet does not balance, unexplained balance now and a year ago | `actionCards`, `Bank.sheetAddsUp`, `yearAgoSheetAddsUp`, `sheetResidual`, `yearAgoResidual` | Either test can trigger the warning. Both signed differences remain visible. A missing or duplicated entry is a possible cause. |
| Capital, risk-based ratio or leverage ratio, minimum, target, upper threshold, above scale, unavailable, Capital & owners | `capitalTip`, `gauge`, `capitalCard`, `Bank.leverageBinds`, `exposure`, `capitalRatio`, `leverageRatio` | Compare required equity in money. The larger requirement determines the gauge, risk-based on a tie. The denominators are risk-weighted assets and total exposure. A missing denominator gives no ratio. A failure or value above scale retains its warning. The other rule remains visible. |
| Failure, suspension of lending, equity to reopen, one branch's capital | `Bank.status`, `isInsolvent`, `resolutionExitEquity`, `resolveIfFailed` | Failed bank. Reopening requires the larger of the buffered minimum and the branch floor. The status names the basis of the percentage. |
| Under the minimum, limits on new lending, working capital and refinancing | `Bank.status`, `isUnderMinimum`, `Game.startOfMonthUpdate`, `BusinessDebtManager.setCapitalRule`, `capitalShortFor` | Below the minimum, new home mortgages and project loans stop. Working capital and refinancing can qualify. The leverage rule also stops insured rental mortgages. The risk-based rule exempts insured rentals. |
| Minimum, consecutive months completed, no payouts, monthly loan growth limit or no capital restriction | `Bank.payoutStance`, `onCapitalPlan`, `adequateCapitalMonths`, `lendingGrowthLimit`, `status` | Back at or above minimum while on a plan. Twelve consecutive month ends are required. The growth limit follows current equity even during the plan. At the target on the selected measure the group limit ends. A zero risk denominator also removes the group limit. |
| Rebuilding capital, monthly limit per business sector or household group, ratio and target | `Bank.growthLimitOn`, `groupLimitWords`, `BusinessDebtManager.rationedPrincipal`, `capitalRoom`, `HouseholdBalance.setCapitalRule` | Below either target outside a plan. The group limit may already be absent. The limit excludes bonds. Working capital loans can exceed it, as can interest. Insured rental mortgages enter only under the leverage rule. |
| Healthy capital, no risk-weighted assets or ratio against target, upper threshold for returning capital | `Bank.status`, `capitalStanceNow`, `bindingTarget`, `bindingTop` | At target the capital growth limit no longer applies. Returning capital requires exceeding both upper requirements and all branches’ initial capital. An empty book avoids division by zero. |
| Profit, income and expenses, this month and last n months, required return | `scorecardCells`, `yearWords`, `Bank.overYear`, `getNetIncome`, `returnOnEquityOverYear`, `requiredReturn` | Current profit and accumulated net income use the available history. Annualised return is 12 times average monthly net income divided by average equity, zero for nonpositive equity. The comparison is the required return. |
| Provisions, annualised share of loans and bonds, Lending | `scorecardCells`, `Bank.provisionRateOverYear` | Annualised average provisions divided by the average book. Zero without a positive book. The link opens Lending. |
| Lending capacity, capacity used, No capacity, Not open, No bank, failed, Funding | `scorecardCells`, `Bank.strain`, `capacity`, `bankNotOpenYet` | Failure and both zero-branch cases precede the percentage. A zero limit has its own label. Otherwise risk-weighted assets are compared with the lower capital or funding limit. |
| Net interest margin, annualised share of earning assets, Costs, Share of revenue, No positive revenue | `scorecardCells`, `Bank.netInterestMarginOverYear`, `costShareOverYear`, `yearWords` | Margin annualises net interest relative to earning assets. Costs use operating revenue and show a dash without a positive denominator. Both lead to Profit. |
| Lent out, loan principal and bonds at cost, Customer deposits, borrowers and deposits | `scorecardCells`, `Bank.getBook`, `getDeposits` | Both layouts include bonds in the amount lent. Deposits exclude wholesale funds. Links open Lending and Funding respectively. |
| No flagged indicators, What to watch | `watchCard`, `watchLine`, `scorecardCells` | Empty only if no scorecard item has a warning or bad colour. Action cards have their own tests. |
| Bank reports, Profit, The sheet or Financial position, total assets, a year ago, No annual comparison yet | `pageCards`, `pageCard`, `Bank.overYear`, `totalAssets`, `knowsYearAgo`, `yearAgo` | Profit covers income, expenses and distributions. The second title follows the active accounting view. The asset comparison requires a prior-year observation. |
| Lending, borrower groups under watch or none, Funding, central bank and foreign funding or none | `pageCards`, `Bank.getBooksWatched`, `getBook`, `wholesaleFunding` | Watched groups count businesses by sector and households together. The wholesale amount combines both sources even if only one contributes. |
| Capital & owners, failed, leverage or risk-based ratio, payouts before opening, failure, minimum, plan or rebuilding | `pageCards`, `payoutPolicy`, `Bank.payoutStance`, `dividendDue` | The card identifies the binding ratio when available. No ordinary payout before opening, without a bank, after failure, below minimum, during a plan or while rebuilding. |
| Payout target, excess capital available, History, months recorded | `payoutPolicy`, `Bank.PAYOUT_IN_BAND`, `excessCapital`, `dividendDue`, `pageCards` | The percentage is a target. Excess capital is subject to payout restrictions. History gives the available months and warns below two observations. |

### Bank rates, trading and actions

| Words on screen | Source | States and proof |
| --- | --- | --- |
| Interest rates, annual components, Bank, Businesses, Households, Landlords, Reference, gap or quote | `ladderCard`, `rungs`, `borrowerRungs`, `Bank.ladder` | Solid segments use the borrower or rate component colours. An outline can mark a gap, reference or a quoted rate. The details preserve rates and percentage-point differences. |
| Policy rate, Central bank, Deposit rate, spread to policy, below policy | `rungs`, `Bank.ladder`, `depositRateAt` | The policy link opens its control. Deposit spread is signed. The gap is drawn when the deposit rate falls below policy. |
| Deposit rate target, no pressure, borrowings as a share of usable deposits, maximum, one sixth, proposed rate cut | `saversWhy`, `Bank.depositShare`, `fundingPosition`, `depositRateAt`, `ladder` | Zero borrowing gives zero pressure at an operating bank. No branch, resolution or a capped ratio gives the maximum. Otherwise the figure is the ratio. The normal adjustment is one sixth of the gap subject to limits. A reduction names the proposed rate when held for margin. |
| Funding cost, funding mix and term, spread to policy, central bank spread, foreign offer and funding shares | `rungs`, `Bank.ladder`, `fundsTransferPrice` | The benchmark term uses one term premium plus weighted funding cost. Only positive funding shares add source details. |
| Prime rate, Funding, Operations, Loss, Capital, spread to funding | `rungs`, `Bank.prime`, `runningCostRate`, `expectedLossRate`, `capitalCharge` | The benchmark combines the four components. Business sectors can have different quotes. |
| Borrowing rates, No sector has outstanding debt or a borrowing block | `owing`, `borrowerRungs`, `BusinessDebtManager.getPrincipal`, `isBorrowingBlocked` | Empty only if no sector has a loan, bond or block. Cards, carry trades, mortgages and city debt have separate rows. |
| Credit cards, debt-weighted rate and spread to prime, income surcharge, base rate and outline | `borrowerRungs`, `HouseholdBalance.averageRate`, `Bank.cardRate` | Positive debt-weighted rate uses the average. Otherwise the base appears as an outline. Each month of income owed contributes to the surcharge before the cap. |
| Carry trade, spread to prime, short-term funding | `borrowerRungs`, `Bank.carryRate` | The quote for borrowing locally to invest abroad excludes the term and expected loss charges. It can appear without a current trade. |
| Insured rental mortgage, ten-year funding, term premium, central bank share, operations, leverage minimum and target, spreads and renewal | `borrowerRungs`, `Bank.insuredMortgageRate`, `capitalCharge`, `Mortgage.MORTGAGE_TERM_MONTHS` | The rental mortgage rate resets at renewal. Insurance removes the expected loss component. Capital cost uses the leverage target. The displayed regulatory minimum is separate. A positive central bank share adds its weighted spread. |
| Treasury bill rate, market rate, spread to prime | `borrowerRungs`, `Game.getInterestRate`, `DebtManager.getRate` | The city quote responds to credit conditions. It does not have to equal the commercial bank's prime rate. |
| Reduction, expected loss adjustment, estimated annual default rate, quarterly debt-to-assets ratio, past losses, concentration and spread | `sectorRung`, `BusinessDebtManager.quoteParts`, `getQuarterDefaultRate`, `getQuarterLeverage` | When a breakdown exists, its signed adjustments and the quarterly inputs explain the quote. The default estimate is annual. The past-loss component appears when positive. |
| No sector breakdown yet, Ban, months, Default, Cash & debt | `sectorRung`, `BusinessDebtManager.getRate`, `getBlockedMonths`, `defaultsAreNews` | A missing breakdown can still have a rate. An active block shows its duration ahead of any default alert. The link opens the named sector. |
| Loan rate, bond spread, average coupon meets or falls below required yield, term, concentration and loss given default | `bondRung`, `BondMarket.bankYield`, `averageCoupon` | A positive spread adds a segment. The tick compares the outstanding average coupon with the required yield, including equality. Loss assumptions for bonds and loans remain separate. |
| Trading desk, holdings at carrying value, trading income, revaluation, Open Overview | `deskShows`, `deskCard`, `deskDoor`, `Bank.getSecurities`, `getTradingIncome`, `getMarkChange` | Holdings, trading income or trades can bring up the desk. Revaluation already enters trading income. The short card links to Overview. |
| Portfolio at fair value, largest company, equity, limits, no positive equity or exposure | `deskCard`, `Exchange.deskBookShare`, `deskPositionShare` | The limit comparisons use fair values divided by positive equity. A zero ratio can also be the fallback for nonpositive equity. No positive company ratio gives no largest name. |
| Ownership and carrying value per share, No shareholdings | `deskCard`, `Equity.deskShare`, `Exchange.mark` | Each chip gives the share of outstanding stock and the lower of the quote and fair value per share. The absence of chips does not rule out trades earlier this month. |
| Sold to or bought from households, emigrant share sales to all buyers, dividends and buyback proceeds | `deskLines`, `Exchange.deskSoldToHouseholds`, `deskBoughtFromHouseholds`, `getEmigrantsPaid`, `getBuybackToDesk`, `Equity.getDividendDeskThisMonth` | The flow rows retain their signs. Emigrant proceeds cover all buyers. They are a separate figure from the bank's purchases. |
| Trading prices, lower of quote and fair value, buy and sell orders, closed or no orders, revaluation and total losses | `deskInfo`, `Exchange.mark`, `Exchange.isOpen` | Each side shows total open shares and the best price separately. Without orders the text distinguishes closed trading. A trading loss with at least half from revaluation shows both loss amounts and possible causes. |
| Bank failed, new lending, recovery, Resolution cost, Current reopening threshold, Treasury cash, Cash shortfall | `bankRescue`, `Bank.resolutionExitEquity`, `recapitalisationNeeded`, `Game.bankResolutionAdvance` | Failure stops new loans. Earnings can restore capital. The required payment allows for leverage after adding assets. The current threshold is a separate reference. The shortfall uses available treasury cash. |
| Resolve bank and acquire shares, no compensation, preferred shares and warrants cancelled, automatic resolution, settlement | `bankRescue`, `Game.resolveBank`, `resolveIfAutomatic`, `Equity.takeAllForCity`, `Game.settleTreasury` | Resolution transfers all shares to the fund and reopens the bank. The treasury pays even if the remaining deficit needs advances above the usual limit. Automatic mode acts in the failure month. |
| Preferred share offer, amount or no request, consecutive months at minimum | `actionCards`, `preferredOffer`, `Game.considerPreferredOffer`, `Bank.preferredOfferSize`, `adequateCapitalMonths` | A breach can start the plan. A pending offer can drop to zero as capital recovers. The zero state shows the count and disables acceptance. |
| Annual dividend for five years, higher rate thereafter, redemption due at par after three years | `preferredOffer`, `Bank.Preferred.rate`, `redeemDuePreferred` | Annual rates are 5% then 9% from month 60. Redemption from excess capital and newly issued shares can be partial. The due date does not guarantee payment. |
| Arrears, common dividends, buybacks and suspension during the plan | `Bank.payPreferredDividends`, `payOwners`, `buysBackOwnShares`, `redeemDuePreferred` | Unpaid preferred dividends accumulate and block common dividends. For three years buybacks stop and common dividends per share are limited to the prior year's monthly average. The plan suspends payouts. |
| Warrant amount and strike, no shares outstanding, no price, existing share limit, no request | `Game.preferredOfferWarrantValue`, `preferredOfferStrike`, `noWarrantsWords`, `Bank.warrantRoom` | The amount measures underlying shares at strike. The separate zero reasons apply in that order. The share limit is 20% across existing warrants. The same explanations reach the letter. |
| Warrant repurchase, ten-year conversion, cancellation | `Game.settleThePreferred`, `resolveBank` | After redemption the bank can repurchase warrants. Positive remaining value converts to shares at ten years. Resolution cancels the instruments. Failure alone does not cancel them. |
| Offer limit and remaining shortfall, Treasury cash, Funding required | `preferredOffer`, `Bank.preferredOfferCapped`, `Bank.preferredOfferShortOfTarget` | The 3% ceiling uses risk-weighted assets. The remaining gap to target is distinct from the city's cash shortfall. Only insufficient cash brings up funding quotes. |
| Requested bond term, monthly coupons, principal due and actual months left, discount bill, annual yield, full repayment and possible rollover | `preferredOffer`, `Game.quoteLongBondForCash`, `quoteTBill`, `DebtQuote.termMonths`, `Pieces.coverCash` | A reopened bond can mature sooner than the requested 20 years. The six-month bill pays face value at maturity. Only automatic rollover mentions possible refinancing. An insufficient quote stays disabled. |
| Accept and buy, no capital requested, bank may finance its own recapitalisation | `preferredOffer`, `Game.fundPreferredOffer`, `nextMonth` | A positive purchase uses cash or issues debt first. Other investors can buy that debt. The bank can fund a residual portion and hold the new assets. CUR1's quote and press currency checks are unchanged. |
| Refusal, minimum wait, expiry and skipping time | `TreasuryFund.mayOffer`, `Game.considerPreferredOffer`, `Bank.onCapitalPlan` | Another request after refusal requires at least three months and renewed need. An unanswered request can lapse when the plan ends. Advancing time cannot accept it. |

### Financial checks and pictures

The ignored folders `base344` and `final344` contain the initial 1280 × 720
pairs. Append `-960` for 960 × 540. The files are `finances` and `bank`
with suffixes `-1`, `-2`, `-3` for scrolling and `-wide` for Wide,
plus `overdraft`. I inspected the panels, links and numbers at 960 × 540.
The insured mortgage label wraps. The percentage stays visible. I sent
desk-chat the first pair, the Bank pair and the revised opening text.
The last two changes describe restricted lending and carrying values
for shares held by the bank. Neither state occurs in these pictures.

* I searched for reflective access to the changed financial screens and
  benches. `KeptCheck` reflects on `FinancesScreen$AuctionChart`.
  The chart is unchanged. No direct lookup of a changed caption appeared.
* `FinancesPanelCheck`, `FirstHourCheck`, `UiSteadyCheck` and
  `MoneyReformCheck` passed on the first financial change.
  `FirstHourCheck` now tests a $50,000 overdraft with zero issues as
  well as the zero-cash-shortfall case. The tests keep both the number
  of issues and the debt amount.
* On `c7c2f7cd2` four assertions still expected old wording.
  `BorrowScreenCheck` saw $25.9M at face value, 455% of GDP. It now
  checks the exact principal next to ISSUED DEBT and the adjacent face value
  label. Its test for all liabilities on Borrow stays separate.
  `MoneyPagesCheck` saw Bank pages in panel and Wide. Both links
  already landed correctly. It now requires the heading and both
  destinations. `FundCheck` saw the restored $19.5k offer with a
  20% warrant limit. It checks the full explanation and still rejects
  any promise of warrants. `GovernmentPlayerCheck` also named the
  old zero-share explanation. All four passed after restatement.
* On `773e27f19` the box passed `GovernmentPlayerCheck`,
  `FinancesPanelCheck`, `FirstHourCheck`, `PolicyPagesCheck`,
  `PolicyPreviewCheck`, `PanelPagesCheck`, `UiSteadyCheck`,
  `MoneyWordsCheck`, `DrawnEdgeCheck`, `FrameCheck` and
  `KeptCheck`. The separate `BorrowScreenCheck`, `MoneyPagesCheck`
  and `FundCheck` runs also passed.
* `BankCheck`, `CentralBankCheck`, `YoungBankCheck`, `BankStanceCheck`,
  `MortgageCheck`, `MoneyPagesCheck` and `KeptCheck` passed together on
  `f890c0545`. Review found an incorrect generalisation from the rental
  mortgages in `MortgageCheck` section 7 to insured home loans. The new
  `BankCheck` separates those cases below the minimum and during recovery.
* The bank values a share at the lower of its quote and fair value.
  I named the carrying value in the heading and kept the percentage
  and amount in the same chip. On `d17a33d15`, `MoneyReformCheck`,
  `MoneyPagesCheck`, `KeptCheck` and `DrawnEdgeCheck` passed.
* The initial `./batch-check.sh --fast` passed. Maps were current and
  Stale reported zero firm findings and 264 soft ones. The pick from
  `60c11b625` is ALL 325. Bank has 66 readers. The whole suite waits
  for review and a dry run slot.
* The gate classifies these files as simulation because they include
  `Bank`, `Game`, `FirstHour`, `Alerts`, `FloorView` and the research
  descriptions. The changes to them supply display text. There is no
  change to monthly decisions, money values, saving or loading. No
  ensemble or dry run has been started for this part.

## Review of `56e6656ae`

★ The first review found unclear distinctions between current settings,
recorded amounts and forecasts. I kept each figure and its formatting.
The short labels name the basis of comparison.
The table below covers the reviewed words in both layouts. Line numbers
refer to the source at `c6bd3ac3b`. The method references identify
where the value comes from or the rule applies.

| Finding and words | States | Method and line | Why the words hold |
| --- | --- | --- | --- |
| 1 · Default, Ban 12 mo | Active ban, new default without a ban, neither | `BankScreen.sectorRung` 2047–48, `stepInInfo` 1806–12, `BusinessDebtManager.getBlockedMonths` 3019, `defaultsAreNews` 3787 | A ban takes priority and prints the actual remaining months. Both examples fit twelve characters. Red warnings stay beside the row even for longer durations. With neither condition there is no warning. |
| 2 · Retirement budget shortfall, planned discretionary spending | Retired row present, planned spending below desired spending, with or without adequate groceries | `PolicyScreen.needs` 1547–55, `retirementShortfall` 1713–19, `pensionerMonth` 6847–60, `HouseholdBalance.isGoingShort` 6859–61, `Household` 900–08 | The red test compares sums of planned and desired discretionary spending. Food has its own budget and measurement. |
| 2 · Below basic costs, savings withdrawn, borrowed, covered, no basket cost | No discretionary shortfall, money after fixed costs below or at least equal to the basket price, missing basket price | `Household` 1424–26, `HouseholdBalance.getSubsistence` 6319, `getAfterFixed` 6806, `getDrawn` 6841, `getBorrowed` 6851, `PolicyScreen.pensionerMonth` 6853–60 | Amber reports the actual withdrawal, including zero, and positive borrowing. A positive basket that fits is covered. A zero cost has a separate label. |
| 3 · Current pension cost, Contributions / current pensions, No pension due at current rates | Paused rate changes, no seniors, zero benefit, coverage below or above 100% | `EconomyManager.getPensionsPaid`, `getPensionShortfall`, `getPensionCoverage` 2439–44, `PromisesFlow.of` 145–48, `PolicyScreen.promisesTile` 1878–80, `whomRow` 6672 | Current seniors times the current pension changes immediately. Contributions remain booked. Zero cost suppresses the ratio. Other rows retain their own monthly amounts. |
| 4 · Pension and EI gaps plus subsidies, student grants and food assistance | No gap, either gap, both, one programme running a surplus | `PolicyPreview.Promises.total` 508–10, `promises` 514–17, `EconomyManager.getPensionShortfall` 2440, `PolicyScreen.vitalCells` 586–90 | Each gap has a zero minimum. The five amounts add without offsetting a surplus. The individual pension gap still appears when positive. |
| 4 · Gross spending by programme, Gross costs of six programmes | Any mix of six positive or zero costs, including Health and Schools | `PromisesFlow.of` 145–77 and 193–224, `PolicyScreen.promisesTile` 1865–81, `promisesMoney` 6735–46 | Gross costs include health and school operations. The chart shows the six amounts before funding. Pensions use the current rate. |
| 5 · New home mortgages and project loans suspended, insured rental mortgages | Under the risk minimum, under the leverage minimum, back above minimum on a plan | `Bank.status` 7576–85, `homeRoom` 5912–18, `BusinessDebtManager.capitalShortFor` 2308, `rationedPrincipal` 2755 | Both minimum breaches stop new home mortgages, including insured ones. Only the risk rule exempts insured rentals. Working capital and refinancing can still qualify. The restoration plan has separate terms. |
| 6 · Monthly growth per business sector or household group, interest can exceed the limit | A finite limit during recovery or a capital plan, including a zero limit | `Bank.groupLimitWords` 7603–09, `BusinessDebtManager.capitalRoom` 2765–69, `HouseholdBalance.setCapitalRule` 1064–69, `Household.fundCardShortfall` 1849–50 | The base is pooled by sector or household group. Interest can take the balance over the limit. The leverage rule includes insured rental lending in the base. |
| 7 · No monthly group limit, below the other capital target | One required minimum leads but the other target is unmet, or the selected measure has met its target while on a plan | `Bank.leverageBinds` 5412–14, `targetEquity` 5444–45, `growthLimitOn` 5835–48, `status` 7583–90, `groupLimitWords` 7603–05 | The limit on the selected measure can be infinite even in recovery. It prints in words. A target already reached in REBUILDING means the other one still requires equity. |
| 8 · Upper threshold for this ratio, both upper requirements and initial capital | Paying, returning capital, no risk-weighted assets | `Bank.topEquity` 5456–58, `excessCapital` 5464, `capitalStanceNow` 5555–56, `status` 7591–98 | Positive excess requires more equity than the largest of three amounts. Only a returning bank with a defined ratio shows that ratio’s threshold. |
| 9 · Failed, Not open, No bank, No capacity, percentage used | Frozen, waiting for opening, absent, zero capacity with or without loans, positive capacity | `BankScreen.scorecardCells` 1638–41, `Bank.capacity` 1927, `strain` 3220–23, `fundingLimit` 7708 | Bank state comes first. With zero capacity, including zero usable deposits, the screen skips the ratio. Otherwise it shows risk-weighted assets divided by capacity. |
| 10 · Total buy orders, Total sell orders, Best bid, Best ask | No orders, either side alone, both, single or multiple prices, market closed | `BankScreen.deskInfo` 2517–34, `Exchange.postDesk` 945–51, `OrderBook.resting` 488–91 | Open quantity sums the whole side. The price is the best on that side. Without orders the existing empty and closed messages remain. |
| 11 · Minimum or Reference, reserve sales and time remaining | Thin import cover with positive imports under a chosen peg or Canada’s dated gold peg, zero sales, already at the reference | `PolicyScreen.needs` 1666–74, `reserveTime` 1753–61, `ForeignAccounts.isCanadaGold` 1534–35, `repriceCurrency` 1125–30, `vaultFloorUsd` 1852, `monthsToFloor` 1884–86 | Canada can use its reserves to exhaustion. One month of imports is a reference there. The ordinary peg tests the floor. The time estimate keeps the same threshold and handles no sales and nonpositive time. |
| 12 · Below target range, May bind in surplus, May bind in shortage | Current or staged minimum below 70%, from 70% through 100%, above 100%, pay still adjusting | `FloorView.zoneOf` 56–60, `LabourMarket.marketTarget` 707–12, `wageStep` 717–19, `PolicyScreen.wagesTile` 1812–28, `zoneName` 4359–65 | Market targets are bounded. Each step moves 12% of the gap and then applies the minimum. A shortage target of 110% from 75% gives 79.2% before an 85% minimum lifts it to 85%. |
| 13 · No data, 0%, share of residents measured, unaffordable and supply shares | First sale pending, newcomers only, partial or complete coverage with zero or positive hunger | `HouseholdBalance.isHungerMeasured` 6369, `getHungerRate` 6387–88, `getHungerPricedOut` 6399–6400, `getHungerShortOfStock` 6404, `CityNeeds.unmeasured` 1009–11, `PolicyScreen.whom` 6533–42 | Only a positive measured population can produce a percentage. The split appears for a positive shortfall. The unmeasured count appears independently. |
| 14 · Tuition waived, loss of revenue, price multiplier | Zero, partial or full waiver, courses above or below the affordability limit | `Education.charge` 899–903, `getSubsidy` 1028, `PolicyPreview.schoolBurden` 582–87, `PromisesFlow.of` 172–76 and 223–24, `PolicyScreen.whom` 6603–06, `promisesMoney` 6768–69 | The percentage reduces the student’s fee. Forgone revenue is outside the spending chart. The price multiplier remains separate. |
| 14 · Payroll deductions before wage band adjustments | Zero or positive rates, with or without band offsets | `TaxPolicy.payslipShare` 1416–18, `PolicyScreen.payslipCard` 6698–6732 | The null band uses base wage tax plus pension contributions, EI and health premiums. The four rows keep their rates and destinations. |
| 15 · Due last month, Funds raised or No funds raised, Repaid last month | Last rollover with a maturity and full, partial or zero funding, other principal repayment, no prior activity | `Rollover.record` 287–94, `Game.getTreasuryRepaid` 21970, `FinancesScreen.fellDueWords` 2204–13 | The rollover month must immediately precede this one. Any positive proceeds count as raised. Without that rollover, only a recorded repayment appears. Future maturities are independent. |
| 16 · Next 12 months, Low, Moderate, High | Positive revenue including a bills-only city, no revenue | `FinanceFigures.service` 127–37, `CityNeeds.serviceLevel` 425, `FinancesScreen.serviceBand` 1748–59 | The grade uses upcoming principal and coupons over twelve months of revenue. A zero coupon can coexist with high maturities. No grade without revenue. |
| 17 · ISSUED DEBT, Face value, OWED, Total debt | No issues, positive principal, overdraft, advances or accrued indexation, with or without GDP | `DebtManager.getAllPrincipal` 1630, `Game.getCityDebt` 13242, `FinanceFigures.hub` 106–11, `FinancesScreen.kpis` 850–78, `BottomConsole.reading` 1202 | Issued principal stays at $0 in the overdraft fixture. Total debt is $50,000. The ratio only uses positive GDP. |
| 18 · Cash required, unpaid bills, refused purchases | Positive overdraft below or at the advance ceiling, existing arrears, mandatory and discretionary spending | `Game.discretionaryRoom` 22424–26, `TreasuryLine.accruesArrears` 184, `FinancesScreen.alertBands` 1014–18 | At the limit or during arrears the discretionary budget is available cash only. Mandatory payments can exceed the limit. Refused purchases create no arrears. |
| 19 · High tuition can prevent enrolment | One or several courses at or above the limit | `Education.participation` 837–40, `affordability` 886–95, `PolicyPreview.schoolBurden` 582–87, `PolicyScreen.needs` 1595–1610 | The net fee relative to reference pay can reduce participation to zero. The alert keeps the course count, limit and waived share. |
| 19 · Switching can lower or raise the minimum wage | Choosing average pay above or below the target range, at a setting bound, inside the range, no average | `FloorView` 147 and 194–96, `LabourMarket.floorSetAt` 1065–68, `floorStruck` 1091–94, `PolicyScreen.enteringWords` 4579–88 | The target share is bounded. A high share can pull the minimum down and a low one can lift it unless the setting already prevents that move. No average leaves the share undefined. |
| 20 · Monthly public operating cost, No monthly public operating costs | Positive bill or zero | `EconomyManager.getResearchBill` 2364, `ResearchView.overview` 685, `PolicyScreen.researchTile` 1894 | This is public payroll plus research costs for one month. Both branches retain the monthly unit. |
| 21 · Minimum wage at founding prices, target share, Price indexation, Fixed cash amount | Recorded amount, average pay, prices or fixed setting, also after loading an existing decision | `LabourMarket.setMinimumWage` 920–25, `setFloorTie` 1042–44, `DecisionLog.price` 132, `record` 145, `PolicyScreen.decisionWords` 2051–63, `decisionsCard` 2076 | Render the recorded amount in its recorded currency and identify founding prices. The average option retains the percentage. Other entries pass through unchanged. |
| 22 · Seniors, spending shortfall, basic costs, Food assistance, Health, months remaining | No retirees, no pension, shortfall or covered budget, one or several sectors blocked | `PolicyScreen.pensionLevel` 6490–94, `whom` 6535–55 and 6571–74, `BusinessDebtManager.isBorrowingBlocked` 3015–20, `promisesTile` 1869–81 | The label follows the budget test. The retired household amounts remain separate from the senior count. Each sector has its own duration and unit. Programme names match the control or page. |
| 22 · Programme funding, excess revenue, no costs, tuition waived | Zero, funded or partly funded programmes, excess receipts, fees waived | `PromisesFlow.of` 145–77 and 219–24, `zeros` 238–54, `PolicyScreen.promisesMoney` 6735–77 | The chart applies each source only up to the cost it covers. Excess goes to the treasury. Zero amounts keep their links. The footnote states the pension basis and the recorded month for other costs. |
| 23 · Who holds it, By hand, Fill it, Wait for my button | Holder block with debt, manual rollover, market yield setting, manual resolution | `FinancesScreen` holder view 164 and 182, `owesColumn` 1522, `rolloverWords` 1904, `capWords` 1917, `rescueWords` 1925, chip lists 2236 and 2432, `CapChips.names` 80 | The holder opens its named view. The settings reuse the actual selector text. The existing failed-bank action still takes precedence. |
| 24 · Recovery through earnings or resolution | Manual resolution while frozen, earnings restore equity, player resolves, automatic setting | `Bank.resolveIfFailed` 2217–19, `FinancesScreen.RESCUE_INFO` and option text 2432–43 | Recovery clears the freeze when equity reaches the exit requirement. The manual option also permits intervention. Automatic resolution still names the failure month. |
| 25 · No funding interest before opening, commercial borrower rates, insured rental mortgage over ten years | No bank building, waiting for the branch, operating bank, rental and home loans | `Bank.fundToCover` 4176–84, `BusinessDebtManager.projectRate` 1109, `Bank.insuredMortgageRate` 1344, `homeMortgageRate` 1351–62, `BankScreen.actionCards` 1168–75, `borrowerRungs` 1981–88 | With no branches the bank incurs no funding interest. The quote is for borrowers. The ten-year rental quote is distinct from five-year home financing. |
| 26 · Risk-based ratio, Total assets, leverage ratio unavailable | Either minimum leads, both tie, a denominator is zero, no branch, failure | `Bank.exposure` 5366, `leverageBinds` 5412–14, `PolicyScreen.creditTile` 1832–58 | Leverage compares equity to total assets. The risk rule uses risk-weighted assets and wins a tie. Missing denominators and failure have their own messages. |
| 26 · The sheet or Financial position | Picture or Statement in the panel or Wide | `BankScreen.PICTURE_JUMPS` and `STATEMENT_JUMPS` 207–08 and the part selection at 218, `pageCard` 2150–58, `MoneyPagesCheck` 1511–18 and 1731–34 | The visible title and tip use the selected view’s second jump. The internal link still opens the same part of Its books. |
| 27 · Later above twice the largest of the first twelve columns | No later debt, no positive early column, equality or a larger later total | `FinancesScreen.tallestYear` 2038–41, `laterBroken` 2045–47, `ladderScale` 2051–54 | The break requires a positive early peak and a strictly greater later total than twice that peak. One later payment can cause it. |
| 28 · Opening form | At 960 × 540 the lead and defaults control extend beyond the window | `OpeningPolicies.panel` 255, `FirstHour.DEFAULTS` 110 | Both captures show the existing overflow. The orchestrator assigned it to GLB1-B. This round leaves it untouched. |

### Checks and pictures after review

★ I kept the original figures and added checks for the cases the
previous assertions missed.

* `BankCheck` still checks the displayed ratio, target and growth rate.
  With assets of 100, weighted assets of 30 and equity of 5, a 12% risk
  minimum leads a 3% leverage minimum. With the 2.5 point buffer the
  risk target requires 4.35 and leverage requires 5.4375. The check
  requires both the absence of a group cap and zero project room.
  It also exercises the all-branch threshold and the two sorts of
  insured mortgages. `CentralBankCheck`, `YoungBankCheck`,
  `BankStanceCheck` and `MortgageCheck` passed alongside it.
* `BorrowScreenCheck`, `FinancesPanelCheck` and `FirstHourCheck` passed
  with the issued principal, face value, total debt and actual rollover
  and rescue options. Four `MoneyPagesCheck` presses in that run still
  looked for the old Balance sheet title. The new presses require the
  visible title for each view, the same page, the sheet in view and the
  correct selected part, in the panel and Wide.
* The next box run passed all eight checks. `MoneyPagesCheck` exercised
  both paths. `PolicyPagesCheck` checked the wage zones, current pension
  basis, measured food share, payroll rates, durations and exact excess
  revenue. `PolicyPreviewCheck` checked the 79.2% step and the 85%
  minimum plus the original boundary tests. `KeptCheck` checked both
  monthly research labels with the bill. `PromisesFlowCheck`,
  `MoneyWordsCheck`, `PanelPagesCheck` and `DrawnEdgeCheck` passed.
  A further search for reflective screen references found no additional
  caption to restate.
* `./batch-check.sh --fast` passed after the code commits. The maps
  regenerated and Stale found zero firm and 264 soft findings. The pick
  remains ALL 325. The orchestrator assigns the dry run after review.
  No new known failure was recorded.
* The first review pictures in `target/WRD1-A-pictures` pair `curpolicy` with
  `r2policy` and `base344` with `r2money`. The `-960` folders repeat the
  same views at 960 × 540. I checked the wage ranges, transfer labels,
  no-data state, debt figures, bank rate and the opening form there.
  Both opening pictures reproduce finding 28. Desk-chat has the paths.
  The new wage counts below supersede that pair.

## Second review of `0291933c2`

Only the four returned findings changed. The line numbers here refer to
`cfa274beb`.

| Finding and visible words | States | Method and line | Check |
| --- | --- | --- | --- |
| 1 (6) · Working capital loans are exempt. Interest can exceed this limit. | Finite monthly growth cap during recovery or on a capital plan. With no cap, the existing uncapped message applies. | `Bank.groupLimitWords` 7603–08, `BusinessDebtManager.coverShortfall` 1670–78, 1715 and 1780. The bank uses borrowing room for the working capital line. The calculation with the growth cap measures what the old rule would have allowed. | `BankStanceCheck.lending` 232–36 requires the percentage and both exceptions with and without a plan. In `CreditCheck` 1749–58 a sector with zero growth room borrowed 10,101.0101 including fees on 10,000. The bank refused a 1,000 project loan. |
| 2 (12) · Below 70% | The first range ends just below 70% of unskilled base pay. A high mark leaves less space. | `FloorView.zoneOf` 56–60, `PolicyScreen.wageLine` 4322–28, `LINE_NEVER` 4257, `Line.layoutChildren` 4221–26. The largest mark determines the scale, with another 12% above it. | `PolicyPreviewCheck` checks the threshold on either side. `PolicyPagesCheck.narrowZones` 1261–65 requires the first label to be drawn in full without a tooltip at five times base pay on a 480 px line. |
| 3 (22) · Wider bands show larger amounts. Pensions use the current rate. Other costs are from last month. | Transfers › The money, including an empty chart. With positive amounts, the thinnest bands can share a minimum width. | `PromisesFlow.build` 265–69 passes the amounts to `Sankey.thickness` 534–35. `PolicyScreen.promisesMoney` 6768 puts width and timing in the visible label. | `PolicyPagesCheck.promisesFlow` 2608–09 requires the whole key on the page in the young town and the city of millions. |
| 4 (24) · New lending stops until earnings restore enough capital or you resolve the bank here or in Bank. | Wait for my button, both before failure and while frozen. A return to sufficient equity can end the freeze. | `Game.startOfMonthUpdate` 16377–78 closes lending on failure. `Bank.resolveIfFailed` 2217–19 checks recovery. `FinancesScreen.RESCUE_LINES` 2437 and `rescueRows` 2457–58 pass the consequence to `Settings.row` 72–79. | `FinancesPanelCheck.doorsAndOrders` 1015–18 requires the warning and both recovery paths in the dock and Wide. |

★ The first wage label took 94.25 px with 55 px available in the
480 px test. The replacement takes 43.36 px. At 560 px the available
width is 65 px. The old label went to a tooltip at both widths. The
new one stayed visible at both. The threshold comes from
`FloorView.NEVER_UNDER`.

The paired Ravenna captures on main `60c11b625` are in `r3base` and
`r3policy` under `target/WRD1-A-pictures`, with `-960` for 960 × 540.
I checked `wages.png`, `transfer-key.png` and `resolution.png` at the
smaller size and sent the paths to desk-chat. Only Wages and Wages
at 33% changed in the opening counts. They now show 117 and 103 words.

The box passed all twelve checks in the named run. They were
`BankCheck`, `BankStanceCheck`, `CentralBankCheck`, `YoungBankCheck`,
`CreditCheck`, `SupplierCreditCheck`, `FinancesPanelCheck`,
`PolicyPagesCheck`, `PolicyPreviewCheck`, `PromisesFlowCheck`,
`KeptCheck` and `DrawnEdgeCheck`. The final `--fast` passed with no
firm Stale findings and 264 soft findings. The four fixes still pick
ALL 325 through `Bank`. The provisional marker remains for review.

## For the manual

The Policy tabs are Taxes, Wages, Credit, Transfers and Research.
Transfers includes pensions, employment insurance, food assistance,
health, schools and subsidies. The Wages panel compares the monthly
minimum wage with unskilled base pay and average pay. Its employment
groups refer to filled jobs at current wages. The staged estimates
compare next month's pay with longer-term targets at fixed employment.
Pay adjusts gradually, so the minimum can apply while wages rise.
Transfers uses the current pension rate. The Policy total adds pension
and EI shortfalls, subsidies, student grants and food assistance.
The spending chart includes gross health and school costs. Wider bands
show larger amounts.

The console counts outstanding debt issues. Total debt also includes
any overdraft, central bank advances and accrued indexation. Finances
labels the face value ISSUED DEBT and shows carrying value beside
cash and the fund. An overdraft remaining at settlement becomes a
central bank advance. Discretionary spending requires cash at the
advance ceiling or during arrears. The payment schedule covers issued
debt. The debt service grade includes principal and coupons due over
the next twelve months.

Bank compares capital with both requirements. The gauge uses the one
that requires more equity at the minimum. Below either minimum new
home mortgages stop. Insured rental mortgages remain eligible under
the risk-based rule. The leverage rule includes them. Working capital
loans are exempt from the monthly growth cap. Under manual resolution,
new lending stops until earnings restore sufficient capital or the
player resolves the bank in Finances or Bank. Resolution
transfers shares to the city's fund without compensation. A preferred
share offer is a separate way to provide capital before failure.
