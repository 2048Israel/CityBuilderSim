# WRD1-A1 · Plain words on the opening screens

This first part of [WRD1-A](WRD1-A.md) covers the eight tutorial cards,
the launch note, the map's advice, alerts and goal, and Build. WRD1-A keeps
Finances, Bank and Policy until CUR1 and WGB1 ship. The tutorial now uses the
existing Policy tab names, including Wages. This part leaves the wage
control and all three of those screens alone.

## What a new player sees

★ I counted the requested panel, including its controls and figures with
units, once per view. Headers and controls shared by the entire game would
otherwise dominate a short card. Each whitespace token containing a letter
counts once, including a unit like km² and a sum like $430k. Digits alone,
symbols and punctuation do not count. The probe reads JavaFX Text nodes
that intersect the scene and their scroll clips, including partially visible
lines. It ignores hidden text, hovers and unopened folds.

The comparison used main `5e9310975` and the same quick start on the
branch. The bench opened a fresh profile in scratch, pressed New city and
accepted the first Earth site, Ravenna (44.4204, 12.22, world 562393446,
random path 871218370). It replayed those founding choices with the default
opening policies. The table uses the paused January 1900 city at 1280 × 720
unless stated otherwise. The capture names are in
`target/WRD1-A-pictures/{before,delta2}/` in cl-WRD1-A, outside Git.

| Visible words | Before | After |
| --- | ---: | ---: |
| Launch note | 93 | 70 |
| Tutorial 1 · Public services | 23 | 18 |
| Tutorial 2 · Private investment | 25 | 19 |
| Tutorial 3 · Automatic building, off | 41 | 36 |
| Tutorial 4 · Borrowing | 27 | 22 |
| Tutorial 5 · Policy | 24 | 13 |
| Tutorial 6 · Alerts | 26 | 21 |
| Tutorial 7 · Reports | 60 | 40 |
| Tutorial 8 · Start | 26 | 23 |
| Eight cards together | 252 | 192 |
| Map advice, alerts and goal | 15 | 9 |
| Same panels in March with an alert | 15 | 12 |
| Build overview | 112 | 61 |
| Build scrolled to Automatic building | 183 | 146 |
| Build > Infrastructure | 130 | 106 |
| Same list with Gravel Road selected | 136 | 114 |

★ I used Infrastructure and Gravel Road because the March recommendation
names Gravel Road. The list stays visible above the card, so both count in
that row. The map rows include the quick advice itself, its suggested
building when present, the alert row and the population goal. Reorder and
More are separate controls. March is a second view after two months with
automatic building on. The first revision and main both extended
past the sides of the 1280 scene in March. The second revision fits. The
wide pictures at 1536 × 864 do not enter the counts. Desk-chat got the
first paths in mail 20261214-223612-204-WRD1-A-df69.

## Findings and decisions

* Jerus's month 3 picture showed six chip names over five different names
  on Build. A check comparing the rendered lists failed on main in month 1
  too. Power, Water, Roads, Schools, Care and Police became Utilities,
  Infrastructure, Healthcare, Education and Safety, in Build's order.
  FirstHourCheck still compares all the building types, including both
  electricity and water and both infrastructure and ports. It now also
  compares each name and its position with BuildAdvice.categories().
* Main's 15% margin told the player that every network also kept a quarter
  in reserve. AutoBuilder's orders use BuildAdvice.opening, maintained and
  supplyDemand. They allow for demand at opening and the planning horizon.
  The water and electricity warnings have their own thresholds. They do
  not add a universal quarter to the order. ★ The sentence now says
  “Automatic building targets capacity 15% above forecast demand for
  essential services.” The percentage comes from the slider. FirstHourCheck
  reads it on the existing visit to Build. No extra city or harness.
* ★ The tutorial follows the actual choices. DistrictPlan places buildings.
  BusinessInvestment considers profitability, and Build also lets the
  player order private buildings. Investors keep their earnings.
  AutoBuilder can borrow as well as use the treasury. TOUR2's 16-city
  comparison found higher population in 16 after a year and 11 after 30
  years. The recommendation and real switch stay. Game.getCreditRating
  derives AAA through CCC from the city's rate. The rating therefore
  reflects the rate. It does not set it. The alert card distinguishes red
  from yellow and uses the city's own warnings or the same examples. The
  report list follows the left menu. Replay uses the current year and
  FirstGoal's next region, including the case above the largest region.
* The launch note keeps the late January 2027 release, 1950 limit,
  transfer on purchase, bug and save warnings, tutorial and feedback routes.
  The map names the subject of an alert, the cost of recommended orders
  and the next population goal. In January both builds show Hobart at
  60,001 and Ravenna at 0. In March both show 15 people, $2.59M in the
  treasury, +$1,347 a month, GDP $40.1k, one yellow homes alert and two
  recommended Gravel Roads for about $430k.
* Build distinguishes the total debt limit from the summary's bonds and
  bills. Above the limit automatic building stops borrowing. The player
  chooses whether to order from available cash. Each retry uses the
  current yield limit with a floor at fair yield. ★ I kept the
  service thresholds, quantities and charges in place, and formatted zero
  spare highway trips without the minus sign. Gravel Road still shows 900
  trips a month, $156,884 total, $60,205 base, 0.0418 km², $308 per trip
  over 20 years including land, no staff, $23.5k sales tax returned during
  construction and about nine months in the current queue. The separate
  West 19 land offer stays at 0.0288 km² and US$19,413.

## Checks

### First review submission

* Main and branch compiled with `./batch-check.sh --fast`. Stale had
  zero firm findings. The before and after checks of rendered category
  names failed and passed respectively. The same cost and warning figures
  were present in both captures.
* On the gate box, AlertsCheck, BuildCardCheck, DrawnEdgeCheck,
  FirstGoalCheck, LaunchNoteCheck, NeedsBarCheck, NewGameCheck and
  OpeningPoliciesCheck passed. FirstHourCheck caught a missing condition
  in both paused and running advice after Build. I restored “If a project
  needs funding” and kept the exact wording check in both cases.
  FirstHourCheck then passed with the new margin check, as did
  MoneyWordsCheck, NeedsBarCheck and PanelPagesCheck.
* On `batch/WRD1-A1` at `9d57b6a13` against `5e9310975`, both
  `./batch-check.sh --fast` and `./batch-check.sh --pick` exited 0.
  Maps were current and Stale found zero firm findings. All eight picks
  passed on the laptop, one at a time. They were DemoCapCheck,
  FirstGoalCheck, FirstHourCheck, LaunchNoteCheck, MoneyWordsCheck,
  NeedsBarCheck, TimingCheck and UiSteadyCheck. KeptTimingCheck also
  ran and passed.

### Second review submission

* `AlertsCheck.figures` now distinguishes a 29% currency fall from thin
  reserves and a stop due to default. It also checks positive wealth at
  0.05 years of revenue. `FirstHourCheck` compares Policy labels and checks
  the whole goal on the last card. `NeedsBarCheck.theGoal` now also checks
  both horizontal bounds. The existing warning and figure checks remain.
* The initial height rule made 1536 × 540 act like 2048 × 720. In
  `FirstHourCheck.belowTheFold` at 36 months, the switch was already
  visible on card 2. I replaced that height rule with the menu's minimum
  and fitted the two map cards separately. The original short-window
  test still requires scrolling to reveal the switch. The check passed.
* At 1024 × 540, `ConsoleBench.quietDebtCountdown` added scene pixels to
  local scroll travel. I converted the two scene points to the pane's
  units before positioning the note. The two-pixel target, half-pixel
  tolerance, title and countdown checks all remain. `UiSteadyCheck`
  passed alone and again in the pick, including all 216 pages.
* `./batch-check.sh --fast` compiled the final source. The final `./batch-check.sh --pick`
  on `b5cc04bf7` against main `5e9310975` ran 22 harnesses on the gate box.
  It selected AlertsCheck, BondPremiumCheck, BuildMenuCheck, ClockCheck,
  DemoCapCheck, FirstGoalCheck, FirstHourCheck, FrameCheck, KeptCheck,
  LandCheck, LaunchNoteCheck, MapCheck, MapHooksCheck, MoneyWordsCheck,
  NeedsBarCheck, NewGameCheck, SaveFileCheck, TimingCheck, UiSteadyCheck
  and ZoningViewCheck. The suite also ran BridgeMapCheck and
  KeptTimingCheck. Maps were current. Stale had zero firm findings.
* 21 passed. KeptCheck had only main's CKP1 row for Services, Health,
  General care. It reused 25 of 26 nodes. Main's `docs/notes/gate.txt`
  line 34 has the identical result. The existing `known-reds.txt` entry
  records the alias between outbreak news and the generic row after
  the top. No new red or exemption. Two MapCheck timings were soft under the
  standard settings. The 10 billion sidecar read took 697 ms against 500
  and monthly map work at 5 billion took 25.9 ms against 19. The suite
  judge returned 3, known red only. I confirmed this with `./batch-check.sh --judge target/checks/suite.txt`
  because the outer PowerShell process reported a nonzero Bash exit as 1.
* No monthly logic, trace input, save or conversion changed. The default
  trace is unchanged by construction. I ran no ensemble or dry run.
  The pick is 20 of 324. Its scope line calls for the full suite at the
  gate because FirstHour and FirstGoal sit outside the UI package.

## Review of 088f1bf1b

★ I checked the action or the calculation behind each label. I used the
same source for each repeated figure, including the hover. The evidence
tables below cover the visible text, instructions, warnings and hovers.

| Review item | What changed |
| --- | --- |
| 1, 8 | Card 4 describes automatic repayments. The book handles early buybacks. Card 5 and the map use Taxes, Wages, Credit and Promises. |
| 2 | Before a player commits, Build explains the fair yield floor and why the current setting matters on each retry. The longer explanation covers partial sales and Fill it. |
| 3, 4, 13 | A Needed now tile can have spare capacity. Zero expected profit means break-even. The sort describes both unit costs and months of value added. |
| 5, 6 | Both readings use expected enrolments limited by jobs for graduates. The arrest count excludes people admitted to detention. |
| 7, 14 | The replay percentage names reserve coverage or currency depreciation. Positive net wealth in the lowest band reads “low net wealth”. |
| 9, 10 | A subtotal beside paving says “Excluding paving”. The funding hover and the recommendation both read `s.credit()`. With $100 in cash and orders of $60 then $80, the second gap is $40. The old hover showed −$20. |
| 11 | The city header fits the window, and the goal stays above the zoom controls. The checks now require the whole goal to be on screen. |
| 12 | Wide uses the same Private investment heading as the narrow list and explains that the player may order those buildings too. |

The same review distinguished a burial backlog from months of plots,
training places from employment, spare street trips from through trips,
and effective output from staff availability. A river or licensed workers
can be available in insufficient numbers for a large order. The card now
says that, shows the land offer's actual area and payment action, and
describes the bill and bond options for a funding gap.

### Fit and pictures

In March on main, the header needed about 1,425 px. Its minimum width
pushed the city left by about 72 px at 1280 and 232 px at 960. The first
revision placed “City 15” at x=1243 in a 1280 window, leaving just 37 px.
The last digit disappeared. The old “you 15” happened to fit there.

★ `UserInterface.CityHeader` now fits the strip independently, so a new
balance cannot resize the map. `CityPane` scales the city only below
1280 px wide or below the height needed by the header and menu. This
makes city text smaller on narrow screens. Dialogs and the tour retain
their own sizes. `Frame` gives `GoalCard` the zoom control's position.
Needs and the goal fit together in the remaining height. “City 15” now
starts at x=1171 at 1280 and x=878 at 960. Its full value fits at both.

I inspected all 19 before and after pairs at 960 × 540 in
`target/WRD1-A-pictures/{before960,delta2-960}/`. They include `launch`,
`tutorial-1` through `tutorial-8`, `map`, `alerts`, `build`, `margin`,
`settings`, `advice`, `overview`, `private`, `list` and `card`. The full
labels and figures fit. Longer pages still scroll. The companion
`delta2/short-wide.png` shows 1536 × 540. Desk-chat received the fresh
paths in mail 20261215-011710-494-WRD1-A-b27d. After the final hover and
conditional order text edits, I recaptured the map, Build, list and card
at both sizes. All eight PNG files matched the supplied images byte for
byte.

## Words and their sources

The left column groups variants of the same label, including the hovers.
An ellipsis stands for the city's own figure or name. The right column
follows the displayed words to the calculation, condition or action.

### Launch and tutorial

| Words on screen | Source |
| --- | --- |
| The full game is free until the paid release in late January 2027. After that, the free demo ends in 1950. Your saves transfer if you buy the game. | `LaunchNote.paragraphs` retains Jerus's LN2 release plan. The date and transfer promise are product decisions. `DemoCap.stops` and `Game.ourMonth` apply the January 1950 limit only in a marked demo. `LaunchNoteCheck` checks all three promises. |
| Until then, you may encounter bugs. Updates may prevent older saves from loading. | `LaunchNote.paragraphs` retains both launch warnings from LN1. `LaunchNoteCheck` requires both. This batch leaves the loader and its supported versions alone. |
| The start screen offers a tutorial. Replay it in any city from Menu > Tutorial. | `UserInterface.showMainMenu` constructs the tutorial button for a newcomer or a returning player. `Tour.start` can use the open city. |
| Use Menu > Send feedback to contact me directly. | `UserInterface.showMainMenu` offers Send feedback. `FeedbackScreen.send` uses the game's feedback service. `LaunchNoteCheck` exercises the request against its test server. |
| 1 · Public services. Choose a service to build. The city selects the site. | `BuildScreen.openCategory` and `placeOrder` take a type and quantity. `DistrictPlan.place` and `placeOne` fit the buildings on the map. |
| Utilities, Infrastructure, Healthcare, Education, Safety | `BuildAdvice.categories` supplies the five public groups in this order. `FirstHour.SERVICES` uses their constants. `FirstHourCheck` checks the names, order and types. |
| 2 · Private investment. Investors build where they expect a profit. You can build these too. Homes, Shops, Farms, Industry | `BuildAdvice.categories` names these market groups. `BusinessInvestment.estimatedMonthlyProfit` and `RealEstate.estimatedMonthlyProfit` estimate earnings. `Game.consider` checks staffing and financing before `buildFor`. `BuildScreen.placeInTurn` also takes the player's orders. |
| 3 · Automatic building. Automatic building is on. Change in Build. | `FirstHour.autoWords` uses `AutoBuilder.isOn`. `Tour.switchRow`, `flip`, `turnOn` and `BuildScreen.autoStatusCard` use the same `AutoBuilder.setOn`. |
| The city expands utilities, infrastructure, healthcare, education and safety using treasury funds or borrowing. | `AutoBuilder.pass` considers the services in `remit`. `canPay`, `spendableFor` and `sell` check available funds and bond proceeds before `place`. |
| Most cities grow faster with it on. RECOMMENDED | TOUR2's matched comparison of `AutoBuilder.setOn` on and off found larger populations with it on in 16 of 16 cities after one year and 11 of 16 after 30 years. The off card makes a recommendation. |
| 4 · Borrowing. Finances > Borrow raises funds with automatic repayments plus interest. | `FinancesScreen.DOORS` sends issuance to Borrow and early repurchases to The book. `Game.nextMonth` calls `DebtManager.processAllDebts` for scheduled payments. |
| Your credit rating reflects your borrowing rate. | `Game.getCreditRating` passes `DebtManager.getRate` and its bounds to `Game.ratingOf`. `FirstHour.ratingChips` shows the resulting scale. |
| 5 · Policy. Keep the defaults or adjust these policies. Taxes, Wages, Credit, Promises | `UserInterface.tabs` opens `PolicyScreen.showPolicyMenu`. `PolicyScreen.AREAS` gives the four tab names, followed by Research. `PolicyScreen.floorCard` already says THE MINIMUM WAGE. `FirstHourCheck` uses `FirstHourBench.policyTabs` to check the source labels for the tutorial. |
| 6 · Alerts. Act on red alerts and monitor yellow ones. Select an alert for details. | `FirstHour.warningsShown` and `Tour.warnings` use the city's visible alerts when present. `Alerts.Reading` carries severity. `AlertRow.card` opens `AlertsScreen.open` for that kind. |
| 11% unemployed · Healthcare shortage | `Tour.warnings` uses `FirstHour.EXAMPLES` when `FirstHour.warningsShown` returns an empty list. `Alerts.people` reads the unemployment rate. `Alerts.services` reports the General care shortfall. The card introduces these with “For example”. |
| 7 · Reports. Open reports from the left menu. | `UserInterface.drawTabRail` builds the menu from `UserInterface.tabs`. `FirstHour.railControl` identifies the matching entries. |
| Land office · land purchases. People · population. Services · public services. | `LandScreen.showLandMenu`, `PeopleScreen.showPopulationInfoMenu` and `ServicesScreen.showServicesStatsMenu` are the three tab actions. |
| Sectors · production. Government · budget. Finances · cash and debt. | `SectorScreen.showSectorMenu`, `GovernmentScreen.showGovernmentMenu` and `FinancesScreen.showFinanceMenu` open these pages. |
| Bank · interest and bonds. History · charts. Rankings · city comparisons. | `BankScreen.showBankMenu`, `HistoryScreen.showHistoryMenu` and `RankingsScreen.showRankingsMenu` are the remaining three report actions. |
| 8 · It’s 1900. Your move. See your progress under Needs. | `FirstHour.goTitle` reads `CityCalendar.yearOf(game.getMonth())`. `FirstHour.goalLine` calls `FirstGoal.tourLine`. `GoalCard` positions the live goal below `NeedsBar` when shown. |

### Map, advice and goal

| Words on screen | Source |
| --- | --- |
| Press Space to start. Play (Space) | `FirstHour.next` returns PLAY when paused at founding. `UserInterface.start` handles Space. `UserInterface.doNextStep` handles the advice button. |
| Open Build to order projects or enable automatic building (recommended). | `UserInterface.doNextStep` opens Build. `BuildScreen.placeOrder` and `autoStatusCard` are the two actions. |
| If a project needs funding, check costs in Borrow. | `FirstHour.next` offers this after Build. `UserInterface.doNextStep` opens Finances at Borrow, where the city can quote a new issue. |
| Open Policy to review Taxes, Wages, Credit and Promises. | `UserInterface.doNextStep` opens Policy. `PolicyScreen.AREAS` supplies those names. |
| No alerts are visible. Review the year in History. Open History | `FirstHour.next` falls back to QUIET after the visible alerts and earlier steps. `UserInterface.doNextStep` selects the reports tab. |
| ADVICE · Total ≈ … · Advice · … × … · … total | `BottomConsole.readBuilds` filters paving via `BuildAdvice.builds`. `quick` uses `Suggestion.price` for an order. `adviceWords` uses the invoice for the shown orders, including their common materials stock. |
| REORDER · ordered · on site · built most · City buildings | `BottomConsole.quick` uses player receipts first, otherwise `BuildCard.onSite` city orders then standing quantities by type for buildings outside the sectors. `lastWords` names the sources used. |
| GOAL · City … · Exceed the population of … (… people). | `FirstGoal.of` reads `PopulationManager.getPopulation` and the ordered regions from `FirstGoal.ladder`. `passed` requires strictly more people. `yours` prints the city's population and `tourLine` uses the next region. |
| Rankings · Real world … · Regions with fewer residents · … of … · Select to view … in Rankings. | `FirstGoal.tip` uses the region, observation year, source, board year and count passed. `GoalCard.open` calls `RankingsScreen.openOn` with its ID. |
| Your city has more residents than any region in Rankings. The largest, …, has … people. Your city has the largest population. Next largest · … | `FirstGoal.line` and `FirstGoal.tip` use `Goal.pastTheTop` and the largest region from `Goal.top`. `tourLine` omits the next goal when there is none. |

### Alert names on the map and in card 6

`Tour.warningWords` prefixes `AlertRow.shortName` with `Alerts.Reading.figure`.
The figure can come from the reading's headline in place of its raw value.

| Words on screen | Source |
| --- | --- |
| Through trips on highways · highway load | `Alerts.services` prefers the share of through trips carried, `InfrastructureManager.getThroughServed`. Without that headline it uses the highway load reading from `CityNeeds.measure`. |
| General care coverage · burial backlog · burial plot supply | `Alerts.services` uses the general care share, the count still awaiting burial or cremation, and `Healthcare.monthsOfPlotsLeft` respectively. |
| Services below target | `Alerts.ground` reads the size of `AutoBuilder.held` when the automatic building notice is active. |
| Treasury · … to debt maturity | `Alerts.money` reads `CityNeeds.measure`'s treasury balance and months until the debt falls due. |
| … of lending capacity used · bank | `Alerts.money` uses `Bank.strain`, the book divided by capacity. The label reads “bank” when there is no figure. |
| Central bank credibility · sectors with business failures | `Alerts.money` uses the PRICES credibility reading. For BUSTS it counts sectors for which `BusinessDebtManager.defaultsAreNews` holds in the month. |
| Low net wealth · net wealth | `GovernmentView.of` expresses wealth in years of revenue. `bandFrom` retains the previous band near a threshold. The lowest band can include positive wealth below one tenth of annual revenue. `AlertRow.shortName` recognises its label without changing the stored band or other notices. |
| Unemployment · population change | `Alerts.people` reads `PopulationManager.getUnemploymentRate` and `Alerts.yearOf` for population relative to a year ago. |
| Import cover · reserve coverage of short-term capital · currency depreciation | `Alerts.abroad` uses `ForeignAccounts.importCover` in months, reserves divided by `CapitalFlows.getStock` for the backing share, or `CapitalFlows.stopFall` for a stop caused by a currency fall. |

### Build list and category controls

| Words on screen | Source |
| --- | --- |
| Public services · Only the city builds public services. No current warnings. | `BuildAdvice.categories` and `Category.holds` identify city buildings, including ports and the strategic reserve. `BuildScreen.tileNeed` and `CityNeeds.least` select the highest warning level, then the lowest share served. |
| Private investment · Investors build when they expect a profit. Investors and the city can both build these. You can also build. | `Game.consider` and `buildFor` handle investor orders, including the staffing and credit tests. `Game.considerLabs` considers research funding. `BuildScreen.placeInTurn` lets the player order these types too. |
| If you build instead, the city pays and provides land. The business keeps the earnings. | `Game.buildStack` and `processBuildOrder` charge the order to the treasury and allocate land. `BuildingManager.advanceConstruction` and `BuildingsStacks.advanceConstruction` add the units. `Sectors.ownerOf`, `Sector.strike` and the bank's accounts determine who earns the income. |
| Show only building types the city has ordered. City orders | `BuildPanel.filters` shows this option in private categories. `BuildTiles.Tile.mine` accepts market types with a positive city order on site. `BuildCard.onSite` splits unfinished quantities by contract. `BuildPanel.siteWords` labels the city's part. |
| Sort by default order, price, shortfall or building count. Price compares cost per unit or months of value added. | `BuildPanel.sorts` offers the four choices. `BuildTiles.Page.shown` orders groups by shortfall or types by standing count or `BuildTiles.price`. That last comparison uses `BuildCard.Figures.bar1`, including cost per trip for roads. |
| Public · Private · None built · Dashed · None built | `BuildCard.of` reads `BuildingManager.getQuantity`. `BuildCard.citys` classifies the type. `BuildTiles.Tile.none` tests for zero completed units. `BuildPanel.countWords` and the unselected tile's dashed outline use this test. |
| No expected profit · The owner expects a loss. The owner expects to break even. | `BuildCard.loses` includes zero. `BuildPanel.tipWords` distinguishes a negative `BuildCard.Investors.estimate` from zero, as does `BuildScreen.losesLine`. |
| Best value per … in this group · profitable only · among profitable options in this group | `BuildTiles.cluster` and `BuildCard.bestThatPays` choose the lowest eligible finite cost within the group. In a market group the loss flag also excludes break-even options. The comparison excludes labs and tank farms. |
| Listed under Needed now. | `BuildCard.needed` is the filter itself. It includes amber warnings from `BuildAdvice.shown`, housing gaps and other requirements. `CityNeeds.servedLines` can already flag water at 80% use, with 20% spare. |
| Expected output is below capacity. The forecast includes arrivals and still shows a staff shortage. | `BuildCard.staffed` compares effective and full output for city types. For market types it checks `Sector.staffing` including potential arrivals. Both tests use 99.5%. The threshold for placing an order can be lower. |
| View traffic in Infrastructure. View ridership in Infrastructure. View details in Services. | `BuildPanel.whyDoor` calls `BuildScreen.why`. Road and transit measures lead to the matching Infrastructure pages. Other services use `ServicesScreen.pageFor`. |

### Build overview, recommendations and automatic building

| Build overview text | Source and meaning |
| --- | --- |
| Public services · Select a service. Private investment · You can also build these. The city builds public services. You can also order buildings listed under Private investment. | `BuildAdvice.categories` marks five public categories and nine private ones. `BuildScreen.jobTile`, `BuildScreen.jobLine` and `BuildScreen.marketTile` open the selected category through `BuildScreen.openCategory`. Players can order from either group through `BuildScreen.placeOrder`. |
| No utility warnings · No infrastructure warnings · No healthcare warnings · No education warnings · No safety warnings | `BuildScreen.tileNeed` uses `CityNeeds.least` to select the highest warning level and then the lowest share served. `BuildScreen.fine` supplies these captions when that category has no flagged need. They describe the warning thresholds. |
| … trips · Road capacity · … through trips · Free-flow capacity | `BuildAdvice.supplyDemand` pairs `InfrastructureManager.getStreetLoad` with `InfrastructureManager.getStreetCapacity`. For highways it compares `InfrastructureManager.getThroughLoad` with raw highway capacity multiplied by `InfrastructureManager.FREE_FLOW` (90%). Both loads are monthly. |
| … without care · … cannot afford care · Sufficient places | `CityNeeds.measure` compares the relevant population with `CityNeeds.careTreats`. `CityNeeds.careHave` adjusts staffed places for `Healthcare.getPricedOut` (offered minus served). `BuildScreen.shown` caps the affordability count at the shortfall and treats a gap below half a person as sufficient. |
| Awaiting burial · No burial backlog · … deaths/month · Burial plot supply | `Healthcare.settleDeaths` carries forward the people still awaiting burial or cremation, subject to the backlog cap. `CityNeeds.measure` reads that count and `BuildScreen.shown` reads `Healthcare.getDeaths`. `Healthcare.monthsOfPlotsLeft` divides unused plots by the month's burials. |
| Short … places · Sufficient places · … seats · … expected enrolments (limited by graduate jobs) | `BuildAdvice.supplyDemand` compares staffed seats with `BuildAdvice.schoolNeed`. `Education.basicNeed` applies attendance to each school age group. For higher education `CityNeeds.wanted` takes the lower of `CityNeeds.wouldComeAt` and `CityNeeds.hires`, which includes vacancies, jobs under construction and replacement needs. |
| Police coverage · Arrests leading to detention | `BuildAdvice.officers` and `BuildAdvice.supplyDemand` compare staffed officers with the population benchmark, capped at 100% in `BuildScreen.shown`. `Crime.advanceMonth` allocates available cells. `CityNeeds.measure` and `CityNeeds.Need.met` compare admissions with all those caught, counting a gap below half a person as covered. |
| Recommended projects · No projects are recommended. | `BuildAdvice.suggest` considers the services in `AutoBuilder.remit` order and takes up to three plans from `BuildAdvice.suggestFor`. `BuildScreen.drawOverview` and `BuildScreen.overviewPanel` receive the same list. `BuildScreen.adviceRow` shows the empty message when the list is empty. |
| Total ≈ … · Excluding paving ≈ … · Treasury · This estimate uses available materials in order and excludes paving and land purchases. | `BuildAdvice.builds` removes paving. `BuildAdvice.run` groups the remaining orders in sequence. `Game.buildRunInvoice` prices each with the materials remaining after earlier orders, including site work but excluding land purchases. `Game.getCash` supplies the treasury balance. |
| No cooling water on city land | `BuildScreen.allPress` reads `Game.buildRunStop`. `Game.runAhead` returns `NO_WATER` when a plant needs cooling and `Game.hasCoolingFor` finds neither sea nor fresh water in city ownership. |
| Power · Power grid · Water · Streets · Through traffic · Care and school coverage | `BuildScreen.doesWhat` compares `CityNeeds.Need.served` with `BuildAdvice.verdictAfter`. `BuildAdvice.served` measures the share of current demand served with relevant construction and the proposed order in place. `BuildAdvice.powerSupplyDemand` counts firm supply at peak demand. |
| Burial backlog · Burial plot supply · Projected backlog | `BuildAdvice.needFor` can select a burial plot warning for a death care project. `BuildAdvice.suggestionFor` copies the selected need's current value, in people for a backlog or months for plots. `BuildAdvice.figure` projects people still waiting via `BuildAdvice.unburiedNext` or months of plots via `Healthcare.monthsOfPlotsLeft`. `BuildScreen.doesWhat` labels the projected backlog separately when the units change. |
| Crime relative to Canada · Arrested but not held | `Crime.getRateVsCanada` compares annualised crimes per 100,000 people to Canada's benchmark. `BuildAdvice.figure` applies `Crime.crimesAt` to projected staffing. For prisons it compares the current `Crime.getNotHeld` count with arrests exceeding staffed cells divided by sentence length. |
| Cargo above berth capacity · Already under construction | `BuildAdvice.portUncovered` delegates to `Ports.uncovered` for monthly tonnes beyond available berths. `BuildAdvice.suggestion` counts positive units in the relevant construction plan via `BuildAdvice.units`. `AutoBuilder.pendingCapacity` can omit projects that will open too late. |
| Paving alone cannot meet the target. … alone cannot meet the target. | `BuildAdvice.count` and `BuildAdvice.powerPlan` distinguish a sufficient order from the best partial improvement. `BuildAdvice.weighPaving` limits the search to roads that `Game.paveable` allows. |
| Shortfall after earlier orders · … Paving requires cash. Build offers financing. | `BuildAdvice.suggest` deducts earlier quoted prices from available cash. `BuildAdvice.suggestion` reports the excess over remaining nonnegative cash. `Game.paveRoads` checks cash directly for manual paving. `BuildScreen.placeRun` checks the actual `Game.buildFundingGap` for eligible orders before opening financing. |
| Completion · Forecast … mo · Population growth +… · No population growth · Housing limits population growth · Spare margin | `BuildAdvice.opening` adds `BusinessInvestment.horizonFor` to quoted construction time. `BusinessInvestment.growthFactor` floors projected growth at zero and caps it at housing standing and under construction. `BuildAdvice.powerPlan` uses the binding forecast month and `BuildAdvice.powerAheadAt` applies the margin at peak. |
| Land released · Land · Buy another … first. | `BuildAdvice.suggestion` uses order footprint, `Game.landNeededFor` and `BuildAdvice.availableGround` to show area and shortfall. `BuildAdvice.pavingFrees` measures the reduction in road footprint. `BuildAdvice.landValue` estimates the area's value using available land, reserves and land office prices. |
| Recommended order · Recommended partial order · Next best · Net cost · Order total | `BuildAdvice.suggestionFor` favours plans meeting the target, then lower net cost for non-power options. Power uses `BuildAdvice.screening`, `BuildAdvice.reserveRank`, `BuildAdvice.placeFarms` or `BuildAdvice.spread`. `BuildAdvice.suggestion` retains the runner-up. The fallback shows the order quote. |
| Spare capacity affects order size and does not count as lost output. | `WorksValue.of` and `WorksValue.paving` supply `WorksValue.Value.net`, the present cost of works, land, financing and operations less prevented output loss and payroll returned. `WorksValue.relief` sizes later orders with the margin and calculates output restored with zero margin. |
| Monthly orders · Manual orders · Turn automatic building off/on. Use manual orders only. Use these settings. The city reviews demand monthly. Enable monthly public service orders. | `BuildScreen.autoStatusCard` calls `AutoBuilder.setOn`. Turning it off also withdraws open requests for financing. `AutoBuilder.pass` reviews demand each month when enabled. Manual orders remain available in either state. |
| Each month the city checks public services and can order projects and buy land. Essential services include utilities, roads, healthcare, funeral services, schools, police and prisons. Automatic building targets capacity … above forecast demand for essential services. | `AutoBuilder.essential` includes electricity and grid, water, roads and highways, care, burial and cremation, schools, police and prisons. `AutoBuilder.place` buys needed parcels before placing the order. `AutoBuilder.setSlack` sets the margin used by `BuildAdvice.Ahead.scale` and `BuildAdvice.maintained` for forecast demand. |
| It reserves one month of tax revenue and can issue 20-year bonds within the debt limit. | `AutoBuilder.reserve` uses `CityNeeds.taxRaised`, the month's business, industrial, sales, wage and property taxes. `AutoBuilder.spendableFor` protects that reserve and other orders' proceeds. `AutoBuilder.bondQuote` uses `Game.BUILD_BOND_YEARS`. `AutoBuilder.canPay` checks proceeds and projected debt. |
| For other projects, the city targets one year of construction and may compare operating costs with net revenue and avoided output losses. If funding or benefits fall short, the city may consider alternatives. | `AutoBuilder.step` targets 12 months for nonessential orders and allows one longer unit when none is on site. `AutoBuilder.paysBackFirst` selects staffed nonessential projects. `AutoBuilder.payback` compares operating costs with net recurring revenue from people served plus avoided output loss. The builder may reduce the order, try another plan or defer it. |
| Current debt · Debt limit · … of GDP over the last year or since founding, whichever is shorter. Debt includes bonds, bills, overdrafts and central bank advances. Debt/GDP in the summary includes only bonds and bills. Total debt/GDP | `AutoBuilder.debt` adds bond and bill principal, the treasury overdraft and central bank advances. `AutoBuilder.ratio` divides by `NationalAccounts.getAnnualGdp`, the last 12 recorded months or fewer. Positive debt with no positive GDP produces a nonfinite ratio. `SummaryScreen.dashboardSections` uses only `DebtManager.getAllPrincipal` and annualises a partial year via `Pieces.annualGdp`. |
| Above the limit, automatic building stops borrowing. Pause new orders and borrowing above the limit. Use only cash above one month of tax revenue. The city stops borrowing for construction. | `AutoBuilder.setDebtLimit` and `AutoBuilder.setCashAnyway` store the controls. Above the limit `AutoBuilder.canPay` permits new orders only from available cash when selected. `AutoBuilder.reoffer` can finish an already funded order without another bond sale. |
| No orders yet. … order(s) · … building(s) · Land · Borrowed | `AutoBuilder.place` and `AutoBuilder.link` accumulate successful orders, units and construction spending. Land purchases are recorded separately. Borrowing counts proceeds, including partial sales through `AutoBuilder.sell`. `AutoBuilder.latest` returns recent orders newest first. |
| Deferred · Check the inbox for details. | `AutoBuilder.hold` records reasons during the monthly pass. `BuildScreen.autoStatusWords` lists affected services and shows the full reasons on hover. `Inbox.takeMonth` uses the same `AutoBuilder.held` list for the notice. |

### Bond terms, service readings and building cards

| Words on screen | Action or calculation |
|---|---|
| Maximum bond yield · Automatic building issues 20-year bonds. | `BuildScreen.autoLimitCard` binds `CapChips.drawn` and `CapChips.commit` to `AutoBuilder.setCap`. `AutoBuilder.bondQuote` and `sell` pass that cap and `Game.BUILD_BOND_YEARS` (20) to `Game.quoteLongBondForCash` and `handleLongBondForCash`. `Game.bondQuote` uses the remaining months when reopening a benchmark bond. |
| The default limit is fair yield plus one percentage point. | `Auction.Cap.DEFAULT` sets `tail(MAX_TAIL)`, with `MAX_TAIL = .01`. `Game.auctionNow` prices the issue into the curve. `DebtManager.fairYieldOn` uses `YieldCurve.parYield` for these bonds. `Auction.ceilingOf` adds the tail to that fair yield. |
| Enter a yield or choose Fill it to use the market limit. The limit cannot fall below fair yield. If your limit is below fair yield, the city uses fair yield. | `CapChips.commit` sets `Auction.Cap.at`. `CapChips.drawn` selects `Auction.Cap.FILL`. `Auction.ceilingOf` raises a lower typed yield to fair. Fill it uses the world rate plus the country premium and `CapitalFlows.MAX_SPREAD`, also floored at fair. |
| All buyers receive the lowest yield that sells the issue. If bids fall short, the city sells only the amount bid at the limit. | `Auction.run` and `sale` compare `bidsAt` with face value and find one yield from fair through the effective ceiling. A short auction sells only the amount bid at the ceiling. `Game.bondQuote` uses the common stop yield and net proceeds. |
| “Borrow and rollover have separate settings.” | `FinancesScreen` binds the two `CapChips` controls to its own `borrowCap` and to `Game.getRolloverCap` and `setRolloverCap` on `Rollover`. Neither changes `AutoBuilder.cap`. |
| Each monthly retry uses the current setting and fair yield. | `Game.nextMonth` calls `AutoBuilder.pass`. While enabled, `orderKeptMeasure` and `reoffer` reassess the order and can hold or withdraw it. `stillToRaise` recalculates the gap. `sell` quotes it at the current setting. Both the setting and fair yield can change. |
| The order waits until the city can pay. | `AutoBuilder.spendableFor` assigns remaining proceeds to open orders and adds cash above reserve. `funded` takes the larger of that amount and proceeds raised, avoiding a double count. `covered` also requires `payable`, checked against `Game.discretionaryRoom` including any available overdraft. `reoffer` calls `place` only after both tests. |
| “Adequate” | `BuildScreen.ringWords` tests `CityNeeds.Served.enough` (level zero). `BuildAdvice.shown` uses `CityNeeds.Need.met` for the matching need or `BuildAdvice.verdict` otherwise. `CityNeeds.servedLines`, `served` and `highwayVerdict` apply service-specific thresholds. Having just enough capacity may still trigger a warning. |
| … trips over capacity · … spare trips on roads | `BuildAdvice.supplyDemand` compares `InfrastructureManager.getStreetCapacity` (excludes highway capacity) with `getStreetLoad` (effective trips less those carried by highways). `BuildScreen.ringWords` shows their difference as a positive spare count or zero via `Math.abs`. |
| “through trips on local roads” · “spare trips” on highways | `BuildAdvice.supplyDemand` subtracts highway capacity times `InfrastructureManager.FREE_FLOW` from `getThroughLoad`. `InfrastructureManager.carriedAt` caps highway trips there. The positive difference stays in `getStreetLoad`. The opposite difference is spare highway capacity. |
| No usable transit capacity | `BuildAdvice.supplyDemand` reads `InfrastructureManager.getUsableTransit`, the smaller of installed capacity and street capacity times `TRANSIT_NEEDS_ROAD`. Zero usable transit can coexist with transit infrastructure. |
| “Burial plot supply” | `CityNeeds.measure` uses `Healthcare.monthsOfPlotsLeft`, unused plots divided by this month's burials. It displays the watched plot shortage only. `BuildAdvice.rowOf` can select that row for death care. |
| … unburied · No burial backlog | `Healthcare.settleDeaths` assigns deaths plus the backlog to burial plots and cremation slots, then caps the outstanding backlog. `BuildScreen.ringWords` checks for any positive backlog, including a value under half a person. `CityNeeds.measure` uses the same condition. |
| “Sufficient places” at basic schools | `BuildAdvice.schoolNeed` reads `Education.basicNeed` (stage population times attendance). `BuildingManager.getStaffedEducationPlaces` supplies usable seats. `BuildAdvice.shown` also respects `Education.basicCoverage` for the weakest stage. `ringWords` requires the displayed share to reach one. |
| … seats · … expected enrolments (limited by graduate jobs) | `BuildingManager.getStaffedEducationPlaces` counts staffed seats. `BuildAdvice.schoolNeed` calls `CityNeeds.wanted`, the lower of `wouldComeAt` (eligible and willing entrants over course length) and `hires` (graduate vacancies, including future posts and licence needs, plus replacements). This line appears from `CityNeeds.SEATS_FLOOR` (25). |
| At or below Canada’s rate | `Crime.getRatePer100k` annualises this month's crimes per 100,000. `getRateVsCanada` divides by the Canadian benchmark. `CityNeeds.measure`, `Need.met` and `crimeLevel` allow the positive verdict at or below that benchmark. “At or below Canada's crime rate” specifies the comparison. |
| “additional officers needed for full coverage” · “Full coverage” | `BuildAdvice.supplyDemand` uses population times `Crime.FULL_OFFICERS_PER_100K` divided by 100,000, as in `Crime.coverageOf`. `BuildScreen.ringWords` subtracts the staffed officers counted by `BuildAdvice.officers` from that requirement and treats gaps below half an officer as zero. |
| Arrested but not held · … | `Crime.advanceMonth` limits admissions to vacant cells and sets `notHeld = caught - admitted`. `BuildScreen.ringWords` shows the count, including “<1” for a positive value that would round to zero. `BuildScreen.doesWhat` compares current and projected counts. |
| “t/month above berth capacity” · “Sufficient berth capacity” | `Ports.carriable` counts the month's inbound and outbound trade in the cargo class, excluding crude when held back. `BuildAdvice.portUncovered` uses `Ports.uncovered` and `berths` to subtract standing capacity (`berthMonth` divides annual tonnes by 12). `ringWords` rounds gaps below half a tonne to zero. |
| “Sufficient places” for healthcare | `BuildAdvice.carePlaces` and `CityNeeds.treats` account for staffing and patients priced out by fees. `BuildAdvice.served` compares service with `CareType.populationServed`. `ringWords` uses the positive text when the displayed share reaches one. |
| Select a building for costs and staffing. Expected monthly loss per building · … The owner expects to break even at current prices. The business keeps the earnings even if the city builds it. | `BuildPanel.pick` sets the selection. `BuildScreen.drawCategory`, `foot` and `chosenFigures` display price and posts. `BuildScreen.details` shows the owner's estimate for market cards. `BuildCard.investors` and `estimate` call `RealEstate.estimatedMonthlyProfit` or `BusinessInvestment.estimatedMonthlyProfit`. `BuildCard.loses` includes zero for purchases judged on that estimate. `BuildScreen.losesLine` distinguishes a loss from breaking even. |
| “Available land” · “Buy land in Land office.” | `LandManager.getAvailableSqFt` calls `freeForAnyone`. `freeSqFt` deducts allocated and protected land from linked holdings. General building land also excludes zone reserves and idle slopes. `BuildScreen.idle` opens `LandScreen.showLandMenu`, which remembers the last tab. Purchases go through `Game.buyLandParcels`. |
| “Zoning reserves this land for specific sectors.” · “Open Land office > Zoning.” | `BuildScreen.zonedWords` reads `LandManager.heldByZones`. `heldByZone` subtracts each sector's built area from its target and scales reserves to fit free land. `LandManager.freeFor` adds the sector's own reserve. `BuildScreen.zonedAt` directs `LandScreen.openZoning` to the single zone or the overview. |
| “Materials” · “in stock” | `Game.getConstructionMaterials` returns `BuildingManager.getConstructionMaterials`, the current stock. `BuildingManager.finalUpdateBuildings` adds production and `handleConstructionMaterials` draws stock for orders. |
| “Import price” | `BuildingManager.getConstructionMaterialPrice` returns `materialsCost`. `BuildingManager.setExchangeRate` multiplies `Good.MATERIALS.worldImportPrice()` by the rate supplied by `EconomyManager.setExchangeRate`. |
| “Builders” · “pts/month” | `Game.getConstructionOutput` rounds `BuildingManager.getTotalConstructionCapacity` (standing building work) times posts offered, average staffing, road throughput and the health work ratio. |
| “None built” · “public” · “private” | `BuildTiles.Tile.none` tests `BuildCard.of`'s `BuildingManager.getQuantity` for finished units. `BuildTiles.cluster` uses `BuildCard.citys` for city-only types, strategic reserves, ports and bridges. “Private” marks a market type even for city-placed orders. |
| “View owner.” · “Close card.” | `BuildScreen.chosenHead` passes `BuildCard.investors`' owning sector from `BuildCard.ownerOf` to `SectorScreen.openSectorBooks` at the sector home. Close clears `panel.picked` and calls `again`. `BuildScreen.foot` then shows `idle`. |
| “Total price” · “Base” | `BuildCard.of` calls `Game.quoteBuild` for one unit. “Base” is the non-material price adjusted for fitout and scarcity, including applicable site works. `Game.BuildQuote` adds purchased materials and bitumen and passes through the builders' sales tax after input credits. |
| Land required · … of … available for general use | `BuildScreen.chosenFigures` compares one template's `BuildingsTemplate.getLandSqFt` with general land from `LandManager.getAvailableSqFt`. General availability can differ from project eligibility. `Game.freeGroundFor` checks the sector, use and island. `BuildCard.verdict` checks the order's required area against that amount. |
| Price · of exports · of value added | `BuildScreen.barWords` formats `BuildCard.of`'s price divided by monthly `BuildCard.valueAdded` in months. `BuildCard.priceOf` uses `BusinessServices.priceOfSeat` (net export price) for office services. Makers deduct inputs from output at local prices, including feed and coal adjustments. Zero or negative value gives a dash. |
| “Cost” | `BuildCard.of` divides total price by the stated amount of output, service, capacity or deck width. For roads, `BuildAdvice.lifetime` adds land value and operating costs over `LIFE_MONTHS` (20 years) to the quoted price. The denominator is the incremental trips from `BuildAdvice.unit`. |
| Below capacity · Staff shortage | `BuildTiles.Tile.posts` sums new jobs. `BuildScreen.chosenFigures` still shows “staff” and “none” for zero. `BuildCard.staffed` tests 99.5% of posts including arrivals via `Sector.staffing` for market units, but effective versus full output via `BuildAdvice.unit` and `built` for city units. Water, coastal access, hydro sites and cooling can limit city output even at full staffing. |
| “includes … sales tax returned to the treasury during construction.” | `BuildCard.verdict` quotes the selected quantity through `Game.quoteBuild`. `Game.BuildQuote.salesTax` is total less base and supplier costs. `Game.processBuildOrder` pays and books the contract. `Game.recogniseSiteWork` and `Construction.recogniseWork` recognise revenue as work proceeds. `EconomyManager.settleSalesTax` and `SalesTaxLedger.settle` net input credits. `EconomyManager.taxTake` and `Game.finalUpdateEconomy` credit the treasury. The quote estimates the tax at current rates. |
| “Housing” · “Luxury retail” · “Food retail” · “Food service” | `BuildScreen.groupSubtitle` reads the first card's `BuildCard.kindOf`. Residential templates house residents. `Good.LUXURY_TRADE` and `GROCERIES` distinguish the two customer groups. `Good.MEALS` identifies food service. `BuildCard.of` reads residential capacity or monthly customer and meal coverage. |
| “Bank branches” · “Petrol sales” | `BuildCard.kindOf` selects commercial templates without a sector owner for branches and `Retail.isStation` for filling stations. `BuildCard.of` uses `Bank.CUSTOMERS_PER_BRANCH` and `BuildingsTemplate.pumpLitres` per month respectively. |
| “Intercity freight” · “Truck storage” · “Construction capacity” | `BuildCard.kindOf` and `of` identify freight by `BuildingsTemplate.getRailCapacity` (monthly tonnes across the boundary), truck depots by `getTruckRoom` and building depots by `NewUnit.makes(Good.BUILDING_WORK)` in points per month. |
| “Crude oil storage” · “Oil and fuel storage” | `BuildScreen.groupSubtitle` distinguishes `StrategicReserve.isReserve` from `Refining.isTankFarm`. `StrategicReserve.room` counts stored crude capacity. `Refining.getStockCapacity` allocates tankage to crude and products. |
| “Maritime trade” · “Water crossings” | `BuildCard.kindOf` uses `Ports.isPort` and `BuildingsTemplate.isBridge`. `Ports.berths` counts cargo capacity. `BuildCard.of` reads `BridgeWorks.deckWidthM`, and `Game.processBuildOrder` records the surveyed bridge crossing. |
| “Offshore well capacity” · “Offshore oil transport” | `BuildCard.kindOf` recognises platforms and pipelines. `BuildCard.of` reads `BuildingsTemplate.platformSlots`, `Oil.platformWellsInSlots` and `Oil.pipedFields`, which identifies sea fields linked to shore by installed pipe. |
| Business services | `BuildCard.kindOf`, `group` and `groups` put known Business Services templates together under Offices. `BusinessServices.getSeats` totals support, back-office and engineering export capacity. Research labs are in this group too. `BuildCard.of` shows research posts for labs. “Business services” covers the whole group. |

### Land offer, unit costs and order checks

| Words on screen | Source |
| --- | --- |
| Buy land · location · area · US price | `BuildScreen.idle` takes `Game.bestOffer` for room. `BuildScreen.bestLandWords` shows `LandParcel.where`, total area from `getKm2` and the listing price from `getPriceUsd`. `BuildScreen.buyBestLand` passes that parcel's ID to `LandScreen.showLandFunding` if `Game.landNeedsFunding` is true, otherwise to `Game.buyLandParcels`. |
| Cost per trip · 20 years including land | For roads and highways, `BuildCard.of` divides `BuildAdvice.lifetime` by `BuildAdvice.unit`, the reduction in road overload or through traffic on local roads. The cost includes `Game.quoteBuild`, `BuildAdvice.landValue` and running costs discounted over `BuildAdvice.LIFE_MONTHS` by `BuildAdvice.lifeFactorAt`. |
| Cost per other unit | `BuildScreen.barWords` changes only the `BuildCard.ROAD_PER` label. Other costs keep the unit from `Figures.per` and the value from `Figures.bar1`. |
| No coastal land | `BuildCard.verdict` and `Game.blocker` use `Game.hasCoastFor`. A building that needs a coast requires owned sea on a single landmass. On multiple landmasses the test uses `Landmasses.portLandmass` or `Landmasses.linkedShore`, and `BuildScreen.noCoastWhy` keeps the specific `LandmassView.noShoreQuote`. |
| Not enough suitable river sites · Check the available sites. | `Game.hasRiverFor` compares the order count with `Game.hydroSlotsFree`. This is capacity for the selected station at linked sites from `HydroSites.slots`, less `Game.hydroCommitted`. `BuildScreen.drawNoRiver` shows slots and free slots when sites exist. |
| No cooling water on city land | `Game.hasCoolingFor` rejects a plant that needs cooling when both `LandManager.getSeaKm2` and `LandManager.getFreshKm2` are zero. Both measure city land. |
| No suitable crossing | `Game.hasBridgeFor` requires a successful `Game.bridgeSurvey` for a bridge. `BuildScreen.noBridgeWhy` uses `BridgeView.refusal` whenever the survey gives a specific reason. |
| Not enough licensed staff · Check the licence requirements. | `Game.hasLicencesFor` compares `PopulationManager.spareLicences` for the required job with `Game.licencesNeededFor`, half the licensed posts across the order under `Game.LICENCE_COVER_TO_OPEN`. `BuildScreen.drawNoLicence` shows the required and spare licence counts. |
| Land shortage · area | `Game.quoteBuild` multiplies the building's footprint by the count and gets usable land from `Game.freeGroundFor`. `BuildCard.verdict` subtracts land available from land needed and `BuildScreen.quoteVerdict` shows the difference through `LandManager.areaWords`. |
| Shortfall · … Review Treasury bill and bond options. | `BuildCard.verdict` subtracts `Game.getCash` from the quoted total. `BuildScreen.placeRun` opens funding for a positive `Game.buildFundingGap` on eligible orders. `BuildScreen.runOffers` quotes both a bill and a bond via `GapFunding.paper`. Choosing it calls `GapFunding.issue`. |
| Current queue · months | `Game.quoteBuild` uses `Game.quoteCityMonths` and `BuildingManager.cityOrderWait` for the order, including extra site work. `BuildCard.verdict` passes those months to `BuildScreen.quoteVerdict`. `Pieces.monthsWait` retains the rounded estimate, “under a month” and “stalled” for zero output. |
| Dry land · Select to review funding in Land office. Select to buy now using the payment method set in Land office. | `BuildScreen.bestLandTip` shows `LandParcel.getDryKm2`. `Game.landNeedsFunding` checks either the reserve or treasury gap, according to the payment setting. `Game.bestOffer` prefers buildable land per dollar if available and can fall back to `LandMarket.bestValue`. |

## For the manual

Build lists Public services and Private investment. The city selects the
site. The five public service names match the tutorial. Automatic
building can use treasury funds and borrowing. Spare margin is a target
above forecast demand. The debt limit includes overdrafts and central bank
advances. The yield limit cannot fall below fair yield. Each
retry uses the current setting. Finances > Borrow issues debt. Scheduled
repayments are automatic. The book offers early buybacks. The credit rating
reflects the city's rate. The goal under Needs compares the city's population
with the next region in Rankings.
