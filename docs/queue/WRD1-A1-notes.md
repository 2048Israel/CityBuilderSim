# WRD1-A1 · Plain words on the opening screens

This first part of [WRD1-A](WRD1-A.md) covers the eight tutorial cards,
the launch note, the map's advice, alerts and goal, and Build. WRD1-A keeps
Finances, Bank and Policy until CUR1 and WGB1 ship. The tutorial now uses the
existing Policy tab names, including Wages. This part leaves the wage
control and the text on all three screens alone. A caption on the map’s
Borrow ticket can now wrap.

## What a new player sees

★ I counted the requested panel, including its controls and figures with
units, once per view. Headers and controls shared by the entire game would
otherwise dominate a short card. Each whitespace token containing a letter
counts once, including a unit like km² and a sum like $430k. Digits alone,
symbols and punctuation do not count. The probe reads JavaFX Text nodes
that intersect the scene and their scroll clips, including partially visible
lines. It ignores hidden text, hovers and unopened folds.

The comparison used main `da2501283` and the same quick start on the
branch. The bench opened a fresh profile in scratch, pressed New city and
accepted the first Earth site, Ravenna (44.4204, 12.22, world 562393446,
random path 871218370). It replayed those founding choices with the default
opening policies. The table uses the paused January 1900 city at 1280 × 720
unless stated otherwise. The capture names are in
`target/WRD1-A-pictures/{main340,changed340}/` in cl-WRD1-A, outside Git.

| Visible words | Before | After |
| --- | ---: | ---: |
| Launch note | 93 | 70 |
| Tutorial 1 · Public services | 23 | 18 |
| Tutorial 2 · Private investment | 25 | 19 |
| Tutorial 3 · Automatic building, off | 41 | 36 |
| Tutorial 4 · Borrowing | 27 | 23 |
| Tutorial 5 · Policy | 24 | 13 |
| Tutorial 6 · Alerts | 26 | 22 |
| Tutorial 7 · Reports | 60 | 40 |
| Tutorial 8 · Start | 26 | 29 |
| Eight cards together | 252 | 200 |
| Map advice, alerts and goal | 15 | 9 |
| Same panels in March with an alert | 15 | 13 |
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

## Review of fc5fcf031

I traced the other words on these screens as well, including tooltips,
the open alert, the selected building's details and the smaller pieces of
text inserted when a condition changes. The tables below include the words
that were there before this batch. Rows group variants that have the same
source. The ten findings in the second review were all reproducible.

| Finding | What the player sees and why |
| --- | --- |
| 1 | **Insufficient funds for this purchase.** `Game.bestOffer` can return a parcel when no purchase is affordable. `BuildScreen.bestLandTip` keeps the reason, the dry area and the way to review funding in Land office. The available payment method determines whether the shortfall is in reserves or the treasury. |
| 2 | In March the recommendation used to show “Population growth +×12.9”. It now says **+1286.7%**. `BuildAdvice.opening` supplies a multiplier on current population. `BuildScreen.growthWords` subtracts one and formats the increase as a percentage even beyond the point where `Formats.percentage` switches units. A factor of 13.9 gives +1290.0%. Trade retains `pct1` for shares. |
| 3 | **Automatic building deferrals** counts `AutoBuilder.held` entries. `holdLink` can report an island with no feasible crossing. One entry still gives the actual obstacle. |
| 4 | **Government · low, limited or high net wealth**. `GovernmentView.of` includes investments and subtracts debt. At 0.05 years of revenue the first warning can be active while wealth is positive. `Alerts.wealthWords` supplies the same band to `AlertRow.shortName`, the expanded title and `FirstHour.warningWords`. |
| 5 | **Burial plot supply** in months and **Projected backlog** in people. `BuildAdvice.needFor` can select PLOTS for a death care order. Both forms of the recommendation now use `BuildScreen.plotsAndBacklog`. An arrow between readings is reserved for comparable units. |
| 6 | **Pending bond sales**. `AutoBuilder.reoffer` can defer a sale for the grid, crews or land. A monthly review can lead to another offer at the current yield limit. Withdrawal leaves proceeds in the treasury and debt outstanding. The same conditions appear in the tooltip and in `Alerts.deferral`. |
| 7 | **City orders** in both lists and the legend. `BuildTiles.Tile.mine` filters private types by unfinished city orders. When the order is complete, the resulting private building can remain even after the last city order leaves this filter. |
| 8 | **Blocked project · …** with the project's position and the specific reason. `BuildScreen.allPress` counts the paving entries too. On a financing gap it gives the amount and directs the player to the Treasury bill and bond options. Neither issue is guaranteed to sell. |
| 9 | **Burial and cremation**, **Police coverage** and **Arrested but not held** use the services and figures named in `BuildAdvice` and `Crime.advanceMonth`. Both star tooltips use `BuildPanel.bestWords` and the profitable subset for a private group. |
| 10 | **Business defaults or restructuring** and **Short-term capital** with **Reserves**. The expanded alert reads `Alerts.Alert.title` and `line`. `BusinessDebtManager.defaultsAreNews` includes restructuring. Reserve coverage divides reserves by `CapitalFlows.getStock`. The stop still names a currency fall, foreign default or bank failure when applicable. |

★ I kept the saved reading, notice and deferral identifiers. The changed
title and detail accessors describe what the existing calculation found.
`Alerts.deferral` replaces the fixed wording of a recorded reason when
displayed. It leaves the quantities, land or staffing constraints, yield,
proceeds, dates and any original names in the reason. A saved decision
and its history stay intact. FWR1 arrived during the checks. Its correction
on load and `GovernmentView.yearsWords` still report a net liability as
“Owes … years of its revenue”. The warning also says when the comparison
is unavailable.

★ I used “of demand” for capacity divided by demand. In the March picture,
`BuildAdvice.verdictAfter` takes street capacity from 417% to 23 times
demand for two Gravel Roads. Flow is 100%. The old wording implied the city
could serve more trips than people made. The growth percentage, flow,
two-road order, 15% margin, 78 months to completion and 90-month forecast
remain separate.

### Fit and pictures in the third submission

I repeated the full comparison on `da2501283` after merging FWR1 and
WGB1. The two builds use the same main and the same Ravenna founding.
All extracted words and figures match the earlier pictures. Only the
map behind the tutorial offer differed between the two sets of captures. The 25 views at
960 × 540 are in `target/WRD1-A-pictures/{main340-960,changed340-960}/`.
The corresponding 1280 × 720 views are in `{main340,changed340}/` alongside
the larger layout checks. Desk-chat received the final paths in
`20261215-091819-596-WRD1-A-930b`, after the earlier pictures in
`20261215-040906-703-WRD1-A-6ed8` and `20261215-061454-660-WRD1-A-9a21`.

* The 19 earlier views plus the tutorial offer and the open treasury alert
  fit at 960 × 540. In `expanded-TREASURY.png` I temporarily set the
  March scratch treasury to −$50.0k, clicked the red mark and restored
  cash before another month. It shows the overdraft, when it opened,
  Finances and Dismiss. The amber housing alert and the complete “City 15”
  remain visible. This caused warning is outside the count.
* The four extra pictures are `house`, `house-wide`, `ticket` and
  `household`. The private House at $2,342.40 showed “Ho…”, part of its
  category and “Real Es…” in Wide. This also happened on main. ★ I let
  `BuildScreen.chosenHead` wrap the words and put the category below the
  name in Wide. The card now shows House, Private investment, Homes and
  Real Estate, with 6 residents, $390 per resident, 743 m² and $351 tax.
  The map legend opened by this card says “None built” once. The long
  lists and details still scroll.
* ★ The header correction exposed two layout dependencies outside the
  requested words. At 1280 × 560 the old oversized scene gave Household
  money 207 px columns instead of 155 px. A note then took four lines at
  the actual width. `PeopleScreen.inColumn` measures word wrapping at
  the label font. Notes longer than two lines use the existing full-width
  space. `BorrowTicket.title` allows the currency caption to wrap. The
  12-month CAD, AUD and CHF captions had been cut at 1280 × 800. These
  two adjustments change no text or transaction. The April pictures show
  Household money and a CAD quote. I did not issue the bill.
* At 960 the corrected window uses the console's existing narrow layout.
  With the panel open, optional Reorder and Next due can be absent where
  the overflowing baseline showed them. The map alert, advice, goal,
  selected card, cost and order controls fit. The title strip still scales
  independently.

### Checks in the third submission

* The six named checks `AlertsCheck`, `BuildCardCheck`, `BuildMenuCheck`,
  `FirstGoalCheck`, `FirstHourCheck` and `StepsCheck` passed. The checks
  cover the replay words, the example and live alerts, net wealth,
  the island deferral, the 13.9 population factor and a partial 7.50%
  bond sale with $50 of $80 raised and $30 still needed.
* The pick caught old wording in `KeptCheck`, `FrameCheck`,
  `MoneyWordsCheck` and `NeedsBarCheck`. The new checks still require
  the New label, research positions and targets, dismissal return date,
  currency, 100% and all three care readings with the same colours and
  counts of people unable to afford care. The separate run of Frame,
  MoneyWords, NeedsBar and PanelPages passed. The latter exercises both
  household layouts.
* `NewUnitCheck` still distinguishes the 900 and 600 jobs from the
  fleet's 300 and 200, requires fuel oil in Inputs, and distinguishes
  sawlogs and pulpwood at 500 m³ each from 1,000 each. All 94 assertions
  passed. `BorrowScreenCheck` passed all 48 ticket choices and checked the
  figures in the panel and Wide too.
* `BuildMenuCheck` keeps the zero-output cases and tests the new capacity
  labels. My first extension also treated monthly trade of zero as zero
  rail capacity. The new city has no trade yet. Each rail card now has to
  show its actual positive capacity (50,000, 200,000, 500,000 or 50,000
  t/month) and both zero trade figures. The named check passed.
* `MapHooksCheck` first found that `MapBench.siteBox` and `siteTip`
  were searching for the former Under construction label. Both now
  locate the new label. The exact queue time, count, disabled box,
  highlighting, full tooltip and uncut legend checks passed on the
  merged tree.
* On `44bb58f53` the 53-check pick against `5e9310975` ran 56 checks
  including dependencies. 55 passed. Only main's CKP1 row failed.
  The 2,405 months of LongPlaytest agreed with the TOUR2 gate run
  `cbs-gate-TOUR2-msaMVwAA`. All seven differing lines out of 762
  were JVM options, timestamps or timings. The city ended with
  5,337,853 people, 25 sectors and 513 home-market rows.
* The next pick on `38e6b818c` yielded the box to FWR1's ensemble.
  The laptop fallback reached the two-hour limit. I merged FWR1
  (`a7c63d5d0`), regenerated the maps and repeated the checks.
* `./batch-check.sh --fast` passed on `c1098be28`. `GovernmentViewCheck`,
  `FundCheck` and `AlertsCheck` then passed separately. WGB1 shipped.
  I merged `da2501283` into `51702a04c` and kept the change that gives
  `Game.askBaseline` the terms for that particular financing option.
  `./batch-check.sh --fast` and `./batch-check.sh --pick` both compiled
  this tree. The maps are current. Stale found zero firm and 262 soft.
* `sh tools/pick.sh origin/main HEAD` selected 56 of 324. The gate box
  ran 59 in 1,039 seconds. 58 passed. The only failure was `KeptCheck`
  on Services > Health > General care, with 25 of 26 rows reused. The
  WGB1 gate has the same failure. `docs/notes/known-reds.txt` already
  records it as CKP1. Exit 3, no new red or exemption. The soft timings
  were `SaveSlotCheck` at 39.3 ms against 25 ms and `MapCheck` at
  552 ms against 500 ms and 5.8 ms against 5 ms.
* `LongPlaytest` passed all audits and reloads for 2,405 months.
  I compared its log to the WGB1 gate's `cbs-kept-WGB1/checks/LongPlaytest.log`
  in the system temp directory. 743 of 750 lines were byte-identical.
  The other seven were JVM options, timings and timestamps. All simulation
  figures matched, including the final 3,381,568 residents, 25 sectors
  and 558 home-market rows. The merged main changed the city relative to
  the earlier run. WRD1-A1 did not. The pick reports UI-wide review for
  `UserInterface`. Its scope line still calls for the full suite at the gate.

No monthly action, conservation check, save conversion or save slot
changed in WRD1-A1. No ensemble or dry run was started for this batch.

## Words and their sources

The tables group variants of the same label, including tooltips.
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
| 3 · Automatic building. Automatic building is on. Change this in Build. | `FirstHour.autoWords` uses `AutoBuilder.isOn`. `Tour.switchRow`, `flip`, `turnOn` and `BuildScreen.autoStatusCard` use the same `AutoBuilder.setOn`. |
| The city expands utilities, infrastructure, healthcare, education and safety using treasury funds or borrowing. | `AutoBuilder.pass` considers the services in `remit`. `canPay`, `spendableFor` and `sell` check available funds and bond proceeds before `place`. |
| Most cities grow faster with it on. RECOMMENDED | TOUR2's matched comparison of `AutoBuilder.setOn` on and off found larger populations with it on in 16 of 16 cities after one year and 11 of 16 after 30 years. The off card makes a recommendation. |
| 4 · Borrowing. Finances > Borrow raises funds with automatic repayments plus interest. | `FinancesScreen.DOORS` sends issuance to Borrow and early repurchases to The book. `Game.nextMonth` calls `DebtManager.processAllDebts` for scheduled payments. |
| Your credit rating reflects your borrowing rate. | `Game.getCreditRating` passes `DebtManager.getRate` and its bounds to `Game.ratingOf`. `FirstHour.ratingChips` shows the resulting scale. |
| 5 · Policy. Keep the defaults or adjust these policies. Taxes, Wages, Credit, Promises | `UserInterface.tabs` opens `PolicyScreen.showPolicyMenu`. `PolicyScreen.AREAS` gives the four tab names, followed by Research. `PolicyScreen.floorCard` already says THE MINIMUM WAGE. `FirstHourCheck` uses `FirstHourBench.policyTabs` to check the source labels for the tutorial. |
| 6 · Alerts. Act on red alerts and monitor yellow ones. Select an alert for details. | `FirstHour.warningsShown` and `Tour.warnings` use the city's visible alerts when present. `Alerts.Reading` carries severity. `AlertRow.card` opens `AlertsScreen.open` for that kind. |
| 11% unemployment · General care shortage | `Tour.warnings` uses `FirstHour.EXAMPLES` when `FirstHour.warningsShown` returns an empty list. `Alerts.people` reads the unemployment rate. `Alerts.services` reports the general care shortfall. |
| 7 · Reports. Open reports from the left menu. | `UserInterface.drawTabRail` builds the menu from `UserInterface.tabs`. `FirstHour.railControl` identifies the matching entries. |
| Land office · land purchases. People · population. Services · public services. | `LandScreen.showLandMenu`, `PeopleScreen.showPopulationInfoMenu` and `ServicesScreen.showServicesStatsMenu` are the three tab actions. |
| Sectors · production. Government · budget. Finances · cash and debt. | `SectorScreen.showSectorMenu`, `GovernmentScreen.showGovernmentMenu` and `FinancesScreen.showFinanceMenu` open these pages. |
| Bank · interest and bonds. History · charts. Rankings · city comparisons. | `BankScreen.showBankMenu`, `HistoryScreen.showHistoryMenu` and `RankingsScreen.showRankingsMenu` are the remaining three report actions. |
| 8 · It’s 1900. Your move. Check your progress in Rankings or below Needs on the map. | `FirstHour.goTitle` reads `CityCalendar.yearOf(game.getMonth())`. `FirstHour.goalLine` calls `FirstGoal.tourLine`. `GoalCard.place` positions the goal below `NeedsBar` when shown. `GoalCard.open` selects the same comparison in Rankings. |

### Map, advice and goal

| Words on screen | Source |
| --- | --- |
| Press Space to play. Play (Space) | `FirstHour.next` returns PLAY when paused at founding or after earlier steps. `UserInterface.start` handles Space. `UserInterface.doNextStep` starts the clock from the advice button. |
| Open Build to order projects or enable automatic building (recommended). | `UserInterface.doNextStep` opens Build. `BuildScreen.placeOrder` and `autoStatusCard` are the two actions. |
| If a project needs funding, check costs in Borrow. | `FirstHour.next` offers this after Build. `UserInterface.doNextStep` opens Finances at Borrow, where the city can quote a new issue. |
| Open Policy to review Taxes, Wages, Credit and Promises. | `UserInterface.doNextStep` opens Policy. `PolicyScreen.AREAS` supplies those names. |
| No alerts are visible. Review charts in History. Open History | `FirstHour.next` falls back to QUIET after the visible alerts and earlier steps. `UserInterface.doNextStep` selects History through the reports tab. |
| ADVICE · Total ≈ … · Advice · … × … · … total | `BottomConsole.readBuilds` filters paving via `BuildAdvice.builds`. `quick` uses `Suggestion.price` for an order. `adviceWords` uses the invoice for the shown orders, including their common materials stock. |
| REORDER · recent · on site · most common · City buildings | `BottomConsole.quick` uses player receipts first, otherwise `BuildCard.onSite` city orders then existing quantities by type for buildings outside the sectors. `BottomConsole.lastWords` names the sources used. |
| GOAL · City … · Exceed the population of … (… people). | `FirstGoal.of` reads `PopulationManager.getPopulation` and the ordered regions from `FirstGoal.ladder`. `passed` requires strictly more people. `yours` prints the city's population and `tourLine` uses the next region. |
| Rankings · Real world … · Regions with fewer residents · … of … · Select to view … in Rankings. | `FirstGoal.tip` uses the region, observation year, source, board year and count passed. `GoalCard.open` calls `RankingsScreen.openOn` with its ID. |
| Your city has the largest population. Next largest · … | `FirstGoal.tip` uses `Goal.pastTheTop` and the largest region from `Goal.top`. `FirstGoal.tourLine` omits the next goal when there is none. |

### Alert names on the map and in card 6

`Tour.warningWords` combines the alert figure with `AlertRow.shortName`.
The figure can come from the reading's headline in place of its raw value.

| Words on screen | Source |
| --- | --- |
| Through trips on highways · Unserved traffic in highway equivalents | `Alerts.services` prefers the share of through trips carried, `InfrastructureManager.getThroughServed`. Without that headline it uses `CityNeeds.measure`’s ratio of overflow to the capacity of one highway. |
| General care coverage · burial backlog · burial plot supply | `Alerts.services` uses the general care share, the count still awaiting burial or cremation, and `Healthcare.monthsOfPlotsLeft` respectively. |
| Automatic building deferrals | `Alerts.ground` reads the size of `AutoBuilder.held` when the automatic building notice is active. |
| Treasury · … to debt maturity | `Alerts.money` reads `CityNeeds.measure`'s treasury balance and months until the debt falls due. |
| … of lending capacity used · bank | `Alerts.money` uses `Bank.strain`, the book divided by capacity. The label reads “bank” when there is no figure. |
| Central bank credibility · sectors with defaults or restructuring | `Alerts.money` uses the PRICES credibility reading. For BUSTS it counts sectors for which `BusinessDebtManager.defaultsAreNews` holds in the month. |
| Low net wealth · Limited net wealth · High net wealth · Net wealth | `GovernmentView.of` expresses wealth in years of revenue. `bandFrom` retains the previous band near a threshold. The lowest band can include positive wealth below one tenth of annual revenue. `AlertRow.shortName` recognises its label without changing the stored band or other notices. |
| Unemployment · population change | `Alerts.people` reads `PopulationManager.getUnemploymentRate` and `Alerts.yearOf` for population relative to a year ago. |
| Import cover · reserve coverage of short-term capital · currency depreciation | `Alerts.abroad` uses `ForeignAccounts.importCover` in months, reserves divided by `CapitalFlows.getStock` for the backing share, or `CapitalFlows.stopFall` for a stop caused by a currency fall. |

### Build list and category controls

| Words on screen | Source |
| --- | --- |
| Public services · Only the city builds public services. No current warnings. | `BuildAdvice.categories` and `Category.holds` identify city buildings, including ports and the strategic reserve. `BuildScreen.tileNeed` and `CityNeeds.least` select the highest warning level, then the lowest share served. |
| Private investment · Investors build when they expect a profit. Investors and the city can both build these. You can also build. | `Game.consider` and `buildFor` handle investor orders, including the staffing and credit tests. `Game.considerLabs` considers research funding. `BuildScreen.placeInTurn` lets the player order these types too. |
| If you build instead, the city pays and provides land. The business keeps the earnings. | `Game.buildStack` and `processBuildOrder` charge the order to the treasury and allocate land. `BuildingManager.advanceConstruction` and `BuildingsStacks.advanceConstruction` add the units. `Sectors.ownerOf`, `Sector.strike` and the bank's accounts determine who earns the income. |
| Show types with city orders under construction. City orders | `BuildPanel.filters` shows this option in private categories. `BuildTiles.Tile.mine` accepts market types with a positive city order on site. `BuildCard.onSite` splits unfinished quantities by contract. `BuildPanel.siteWords` labels the city's part. |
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
| Power · Power grid · Water · Streets · Through traffic · Care and school capacity vs. demand | `BuildScreen.doesWhat` compares `CityNeeds.Need.served` with `BuildAdvice.verdictAfter`. `BuildAdvice.served` compares available capacity with demand with relevant construction and the proposed order in place. `BuildAdvice.powerSupplyDemand` counts firm supply at peak demand. |
| Burial backlog · Burial plot supply · Projected backlog | `BuildAdvice.needFor` can select a burial plot warning for a death care project. `BuildAdvice.suggestionFor` copies the selected need's current value, in people for a backlog or months for plots. `BuildAdvice.figure` projects people still waiting via `BuildAdvice.unburiedNext` or months of plots via `Healthcare.monthsOfPlotsLeft`. `BuildScreen.doesWhat` labels the projected backlog separately when the units change. |
| Crime relative to Canada · Arrested but not held | `Crime.getRateVsCanada` compares annualised crimes per 100,000 people to Canada's benchmark. `BuildAdvice.figure` applies `Crime.crimesAt` to projected staffing. For prisons it compares the current `Crime.getNotHeld` count with arrests exceeding staffed cells divided by sentence length. |
| Cargo above berth capacity · Already under construction | `BuildAdvice.portUncovered` delegates to `Ports.uncovered` for monthly tonnes beyond available berths. `BuildAdvice.suggestion` counts positive units in the relevant construction plan via `BuildAdvice.units`. `AutoBuilder.pendingCapacity` can omit projects that will open too late. |
| Paving alone cannot meet the target. … alone cannot meet the target. | `BuildAdvice.count` and `BuildAdvice.powerPlan` distinguish a sufficient order from the best partial improvement. `BuildAdvice.weighPaving` limits the search to roads that `Game.paveable` allows. |
| Shortfall after earlier orders · … Paving requires cash. Build offers financing. | `BuildAdvice.suggest` deducts earlier quoted prices from available cash. `BuildAdvice.suggestion` reports the excess over remaining nonnegative cash. `Game.paveRoads` checks cash directly for manual paving. `BuildScreen.placeRun` checks the actual `Game.buildFundingGap` for eligible orders before opening financing. |
| Completion · Forecast … mo · Population growth +…% · No population growth · Housing limits population growth · Spare margin | `BuildAdvice.opening` adds `BusinessInvestment.horizonFor` to quoted construction time. `BusinessInvestment.growthFactor` floors projected growth at zero and caps it at housing standing and under construction. `BuildAdvice.powerPlan` uses the binding forecast month and `BuildAdvice.powerAheadAt` applies the margin at peak. |
| Land released · Land · Buy another … first. | `BuildAdvice.suggestion` uses order footprint, `Game.landNeededFor` and `BuildAdvice.availableGround` to show area and shortfall. `BuildAdvice.pavingFrees` measures the reduction in road footprint. `BuildAdvice.landValue` estimates the area's value using available land, reserves and land office prices. |
| Recommended order · Recommended partial order · Next best · Net cost · Order total | `BuildAdvice.suggestionFor` favours plans meeting the target, then lower net cost for non-power options. Power uses `BuildAdvice.screening`, `BuildAdvice.reserveRank`, `BuildAdvice.placeFarms` or `BuildAdvice.spread`. `BuildAdvice.suggestion` retains the runner-up. The fallback shows the order quote. |
| Spare capacity affects order size and does not count as lost output. | `WorksValue.of` and `WorksValue.paving` supply `WorksValue.Value.net`, the present cost of works, land, financing and operations less prevented output loss and payroll returned. `WorksValue.relief` sizes later orders with the margin and calculates output restored with zero margin. |
| Monthly orders · Manual orders · Turn automatic building off/on. Use manual orders only. Use these settings. The city reviews demand monthly. Enable monthly public service orders. | `BuildScreen.autoStatusCard` calls `AutoBuilder.setOn`. Turning it off also withdraws open requests for financing. `AutoBuilder.pass` reviews demand each month when enabled. Manual orders remain available in either state. |
| Each month the city checks public services and can order projects and buy land. Essential services include utilities, roads, healthcare, funeral services, schools, police and prisons. Automatic building targets capacity … above forecast demand for essential services. | `AutoBuilder.essential` includes electricity and grid, water, roads and highways, care, burial and cremation, schools, police and prisons. `AutoBuilder.place` buys needed parcels before placing the order. `AutoBuilder.setSlack` sets the margin used by `BuildAdvice.Ahead.scale` and `BuildAdvice.maintained` for forecast demand. |
| It reserves one month of tax revenue and can issue 20-year bonds within the debt limit. | `AutoBuilder.reserve` uses `CityNeeds.taxRaised`, the month's business, industrial, sales, wage and property taxes. `AutoBuilder.spendableFor` protects that reserve and other orders' proceeds. `AutoBuilder.bondQuote` uses `Game.BUILD_BOND_YEARS`. `AutoBuilder.canPay` checks proceeds and projected debt. |
| For other projects, the city targets one year of construction and may compare operating costs with net revenue and avoided output losses. If funding or benefits fall short, the city may consider alternatives. | `AutoBuilder.step` targets 12 months for nonessential orders and allows one longer unit when none is on site. `AutoBuilder.paysBackFirst` selects staffed nonessential projects. `AutoBuilder.payback` compares operating costs with net recurring revenue from people served plus avoided output loss. The builder may reduce the order, try another plan or defer it. |
| Current debt · Debt limit · … of GDP over the last year or since founding, whichever is shorter. Debt includes bonds, bills, overdrafts and central bank advances. Debt/GDP in the summary includes only bonds and bills. Total debt/GDP | `AutoBuilder.debt` adds bond and bill principal, the treasury overdraft and central bank advances. `AutoBuilder.ratio` divides by `NationalAccounts.getAnnualGdp`, the last 12 recorded months or fewer. Positive debt with no positive GDP produces a nonfinite ratio. `SummaryScreen.dashboardSections` uses only `DebtManager.getAllPrincipal` and annualises a partial year via `Pieces.annualGdp`. |
| Above the limit, automatic building stops borrowing. Pause new orders · Use available cash · Pause new orders and borrowing above the limit. Use only cash above one month of tax revenue. The city stops borrowing for construction. | `AutoBuilder.setDebtLimit` and `AutoBuilder.setCashAnyway` store the controls. Above the limit `AutoBuilder.canPay` permits new orders only from available cash when selected. `AutoBuilder.reoffer` can finish an already funded order without another bond sale. |
| No orders yet. … order(s) · … building(s) · Land · Borrowed | `AutoBuilder.place` and `AutoBuilder.link` accumulate successful orders, units and construction spending. Land purchases are recorded separately. Borrowing counts proceeds, including partial sales through `AutoBuilder.sell`. `AutoBuilder.latest` returns recent orders newest first. |
| Deferred · Check the inbox for details. | `AutoBuilder.hold` records reasons during the monthly pass. `BuildScreen.autoStatusWords` lists affected services and shows the full reasons on hover. `Inbox.takeMonth` uses the same `AutoBuilder.held` list for the notice. |

### Bond terms, service readings and building cards

| Words on screen | Action or calculation |
|---|---|
| Maximum bond yield · Automatic building issues 20-year bonds. | `BuildScreen.autoLimitCard` binds `CapChips.drawn` and `CapChips.commit` to `AutoBuilder.setCap`. `AutoBuilder.bondQuote` and `sell` pass that cap and `Game.BUILD_BOND_YEARS` (20) to `Game.quoteLongBondForCash` and `handleLongBondForCash`. `Game.bondQuote` uses the remaining months when reopening a benchmark bond. |
| The default limit is fair yield plus one percentage point. | `Auction.Cap.DEFAULT` sets `tail(MAX_TAIL)`, with `MAX_TAIL = .01`. `Game.auctionNow` prices the issue into the curve. `DebtManager.fairYieldOn` uses `YieldCurve.parYield` for these bonds. `Auction.ceilingOf` adds the tail to that fair yield. |
| Select “at …” to enter a yield. Fill it uses the market limit. The limit cannot fall below fair yield. If your limit is below fair yield, the city uses fair yield. | `CapChips.commit` sets `Auction.Cap.at`. `CapChips.drawn` selects `Auction.Cap.FILL`. `Auction.ceilingOf` raises a lower typed yield to fair. Fill it uses the world rate plus the country premium and `CapitalFlows.MAX_SPREAD`, also floored at fair. |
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
| Dry land · Insufficient funds for this purchase. Select to review funding in Land office. Select to buy now using the payment method set in Land office. | `BuildScreen.bestLandTip` shows `LandParcel.getDryKm2`. `Game.landNeedsFunding` checks either the reserve or treasury gap, according to the payment setting. `Game.bestOffer` prefers buildable land per dollar if available and can fall back to `LandMarket.bestValue`. |

### Full screen review after fc5fcf031

The rows above and below group labels from one control or one calculation.
An ellipsis stands for the number, name or date the game supplies. The
map and the sixth card use the same alerts. This table also covers strings
that already appeared on these screens before WRD1-A1.

#### Launch, tutorial, advice and goal

| Words on screen | Source and condition |
| --- | --- |
| Thanks for playing Civic Ledger · Send feedback · OK | `LaunchNote.title` reads `GameVersion.NAME`. `LaunchNoteScreen.show` opens `FeedbackScreen.show` or returns to `UserInterface.showMainMenu`. `LaunchNoteCheck` verifies OK is the default. |
| Your town is waiting, Mayor. Would you like a tutorial? Start tutorial · Skip | `Tour.buildOffer` uses `FirstHour.OFFER_TITLE`, `OFFER`, `TAKE` and `SKIP`. `Tour.press` calls `take` to open card 1. `Tour.skip` closes the offer. |
| Next · Skip tutorial · 1 of 8 through 8 of 8 | `Tour.buildCard` supplies the footer. `Tour.next` advances the card. `Tour.closeButton` names the ×, which calls `Tour.skip`. `Tour.dots` gives the current position and the size of `FirstHour.cards`. |
| Automatic building · Automatic building: on · Automatic building: off · Turn on · Keep off | `Tour.switchRow` shows the setting and names the switch state. When off, `Tour.buildCard` offers two actions. `Tour.press` calls `turnOn` then `next`. Keep off calls `next` alone. `Tour.flip` changes the switch immediately. |
| Enable automatic building to expand utilities, infrastructure, healthcare, education and safety using treasury funds or borrowing. | `FirstHour.autoWords` uses `AUTO_OFF` when `AutoBuilder.isOn` is false. Enabling it allows `AutoBuilder.pass` to review the services in `remit`. `canPay`, `spendableFor` and `sell` check available funds and bond proceeds. |
| AAA · AA · A · BBB · BB · B · CCC · Your rating | `Game.ratingOf` maps the borrowing rate to seven grades. `FirstHour.ratingChips` includes AAA, BBB, CCC and the current grade in order, without duplicates. `Tour.letters` marks the current grade only. |
| For example · 24% hungry | `Tour.warnings` uses `FirstHour.EXAMPLES` only when no live alert is shown. `Alerts.people` reads `CityNeeds.food`. The example exceeds `CityNeeds.HUNGER_RED` (20%). The 11% unemployment example falls between `CityNeeds.JOBLESS_HIGH` (7%) and `JOBLESS_FAR` (12%). `FirstHourCheck.cards` checks both colours. |
| Infrastructure · roads, ports | `FirstHour.RAIL` and `Tour.railList` use the Infrastructure entry in `UserInterface.tabs`. `InfrastructureScreen.showInfrastructureMenu` offers Roads and Ports in `INFRA_PAGES`. |
| Trade · imports, exports | `UserInterface.tabs` opens `TradeScreen.showForeignMenu`. `TradeScreen.tradeCard` shows purchases from abroad and sales abroad by good. |
| Space · play and pause · ← → · slower, faster | `Tour.keys` shows `FirstHour.KEYS`. In the city, `UserInterface.start` handles Space via `setClockRunning` and adjusts the speed index with the arrow keys. While a card is open, `Tour.key` handles the tutorial controls. |
| Start the city · Play | `FirstHour.lastButton` checks the current month against `Game.FOUNDING_MONTH`. Both buttons call `Tour.next` through `press`. On the last card, `finish` calls `end(true)` to start the clock. |
| … · … › · Open … | When no advice tile is shown, `BottomConsole.quick` asks `FirstHour.next` for the first visible alert with a destination, or the first alert’s group page if no earlier step applies. `FirstHour.warningWords` pairs its title and destination. `BottomConsole.nextTip` names the page and `UserInterface.doNextStep` calls `AlertsScreen.go` with the page and alert kind. |
| Open Build · Open Borrow · Open Policy | `BottomConsole.group` uses `BottomConsole.nextTip` for the advice link. `UserInterface.doNextStep` opens Build, Finances > Borrow or Policy according to `FirstHour.next`. |
| Recent order · … × … | `BuildScreen.noteReceipt` records each completed purchase with its quantity, newest first. `BottomConsole.quick` takes the most recent receipt for each displayed type. |
| City orders under construction · … × … | Without receipts, `BottomConsole.quick` uses `BuildCard.onSite` to count units under construction for the city. For a private building type the city’s share comes from contracts with the city as payer. |
| … on site · City orders · City orders … | `BottomConsole.tile` includes `BuildPanel.tipWords`. `BuildPanel.countWords` adds `siteWords` when construction is underway. For private buildings with city orders it identifies the payer, including the city’s share if both sides have orders. |
| Building name · quantity · Click to order one. The city selects the site. | `BottomConsole.tile` uses `twoLines` for the short label, the full name on hover and `BuildPanel.shortCount` for the suggested or prior quantity. `BottomConsole.quickTile` passes one unit to `BuildScreen.placeRun`, which can request funding. `DistrictPlan.place` assigns the site. |
| More › · More: open Build · Open Build | `BottomConsole.moreTile` supplies the label, accessible name and hover. `BottomConsole.quick` opens the Overview through `BuildScreen.openCategory`. |
| Quick build · QUICK BUILD · Close panel | `Frame.zoomButton` supplies the Quick build shortcut when neither side of the console shows it. `BottomConsole.title` identifies the same option. `BottomConsole.drawCard` opens `quick` and its close button calls `open(null)`. |
| Panel settings | `BottomConsole.quick` includes `BottomConsole.chooser` in the console. It opens `BottomConsole.settings` for the corresponding side, with figure choices for debt and gauges. |
| Fold console · Unfold console · Unfold console: quick build · Unfold the console | `BottomConsole.fold` switches between the two panels and their icons. `BottomConsole.foldIcon` names the selected panel and reopens the console. |
| … people · …, …: … people in … (…) · Your city · … people · Additional residents needed · … | `GoalCard.draw` uses `FirstGoal.figure` for the region’s population. `FirstGoal.tip` adds the country and source when available, the observation year and city population. `FirstGoal.Goal.toGo` gives the extra residents needed for a strict lead, including one more resident at a tie. |
| CITY REGIONS · All … are smaller. Largest · … | `FirstGoal.of` sets the next region to null after the city exceeds the largest population. `GoalCard.draw` uses `FirstGoal.HEAD_TOP`, `name` and `figure` to display the count and largest region. `GoalCard.open` selects that region in Rankings. |
| With data · 0 · No city region in Rankings has population data. | `FirstGoal.name` and `FirstGoal.tip` use the empty-data wording when neither a next region nor a largest region is available. `FirstGoalCheck` exercises this case with no population records. |

#### Map alerts, expanded details and destinations

| Words on screen | Source and condition |
| --- | --- |
| Red marks · 1 alert · … alerts · … and … more | `AlertRow.drawMarks` and `mark` show separate red alerts with `Alerts.Reading.figure` when available. `compactMark` shows the figure or icon. `AlertRow.hands` adds a count badge above one, using `Alerts.Alert.count` for combined warnings. `watch` counts visible yellow alerts and `AlertRow.Names.fitting` lists as many full names as fit. `AlertsScreen.openWatch` opens the yellow filter. |
| Open since … · back since … · this month · … month(s) · … year(s) · Dismiss | `AlertRow.card` links the title to `AlertsScreen.open`. `AlertRow.since` reads `Standing.opened` and a later `Standing.shown`. `sinceWords` and `AlertsScreen.span` give elapsed time since opening. The card button and the right-click handler in `AlertRow.hands` call `UserInterface.dismissAlert`. `Alerts.move` can bring a warning back after deterioration or a year. |
| Dismissed · … · Undo · The alert returns at … · … of the workforce off sick from all causes · if it turns red · in … if the problem persists. It disappears when the problem is resolved. | `UserInterface.toastDismissed` shows the title and `AlertsScreen.backWhen`. `Reading.pastWords` supplies the next threshold. `Alerts.move` tests a worse step, a new red alert or `RETURN_MONTHS` elapsed. The illness threshold uses `Health.getSickRate` even if the figure shows influenza alone. `UserInterface.undismissAlert` calls `Alerts.undo`. |
| … › · Alert title · page · Open … | `AlertRow.card` shows `Alerts.Alert.title`, `line` and the first `Alerts.Page.label`. `FirstHour.next` takes the first visible alert with a destination. `FirstHour.warningWords` pairs its title and destination. `BottomConsole.nextTip` names that destination. `UserInterface.doNextStep` and the card button both call `AlertsScreen.go`. |
| Build > Utilities · Build > Infrastructure · Build > Healthcare · Build > Education · Build > Safety · Build > Homes · Build > Shops · Build > Overview | `AlertsScreen.go` calls `BuildScreen.openCategory` with each corresponding `BuildAdvice` category and `BuildScreen.showOverview` for deferred automatic orders. `Alerts.services`, `people` and `ground` select the first destination. |
| Services > Health · Land office · Land connections · Construction > Investors · Construction | `AlertsScreen.go` routes influenza to `ServicesScreen.open`, land shortages to `LandScreen.showLandMenu`, crew shortages and layoffs to `SectorScreen.openSectorBooks` for construction, and overtime to `ConstructionScreen.show`. `AlertsScreen.link` calls `UserInterface.openLandmass` for the unresolved connection. `LandmassView.noticeDoor` selects a port, bridge or Land office as applicable. |
| Policy > Promises > Food · Policy > Promises > Pensions · Policy > Wages · Policy > Taxes | `AlertsScreen.go` calls `PolicyScreen.open` with the area and, for Promises, the specific page. `CityNeeds.food` chooses Food first when affordability accounts for more hunger than shortages. Otherwise `Alerts.people` sends the player to Shops. |
| Finances · Finances > Your rate · Bank · Bank > Capital & owners · Bank > Lending · Bank > The dials | `AlertsScreen.go` opens `FinancesScreen.open` for the treasury or for upcoming maturities at `FinancesScreen.LADDER`, and selects Your rate for borrowing. `BankScreen.openOverview` and `openPage` handle bank, capital and sector alerts. `PolicyScreen.open` sends Money through `onTheDials` to `BankScreen.openCentral`. |
| Government > Overview · People · History · Trade · Trade > The reserves · Trade > The currency · Save and load | `AlertsScreen.go` uses `GovernmentScreen.GOV_PAGES` at index zero, `PeopleScreen.showPopulationInfoMenu`, `HistoryScreen.showHistoryMenu`, `TradeScreen.openExchange` for import cover, `TradeScreen.open` for reserve and currency pages, and `UserInterface.showSavingMenu`. |
| Percentages · multiples · counts · mo · years · currency · area | `Tour.warningWords` puts `Alerts.Reading.figure` before `AlertRow.shortName` when the figure exists. `Alerts.Reading.figure` uses the headline override or `valueWords`. `Alerts.words` formats shares, ratios, quantities, months, annual revenue equivalents, sums and land area. A missing value or a warning without a measurement has no figure. |
| … under construction · Earliest estimate · under a month · ~… mo · stalled | `CityNeeds.onTheWay` sums all matching units under construction and uses the earliest available `Game.onSitePaceMonths`. `Need.withOnSite` appends the count and estimate to the reading and can lower its level. `Alerts.siteTime` labels the estimate. |
| Power demand coverage · Power capacity warning · Power shortage · No electricity supply · … of demand at the peak hour · Grid constraint · … of the month’s load delivered | `CityNeeds.powerPeak` compares plant and grid supply relative to peak demand. `CityNeeds.network` gives peak coverage and `Need.withDelivered` can add monthly delivery. `CityNeeds.powerDelivered` reduces the displayed share if actual delivery is lower. `Alerts.Alert.capacity` distinguishes a warning at or above demand from a shortage. |
| Water demand coverage · Water capacity warning · Water shortage · No water supply · … of demand | `CityNeeds.measure` passes water consumption and production to `network`. `Alerts.served` reads the supply-to-demand ratio. `Alerts.needLine` keeps the zero-supply warning. |
| Street capacity vs. demand · Street capacity warning · Street shortage · … of demand · … flow | `CityNeeds.measure` compares `InfrastructureManager.getStreetCapacity` with `getStreetLoad` and reports `getThroughputRatio` separately. The warning can start before all street capacity is used. |
| Highway capacity warning · Through trips on highways · … of through traffic on highways · Unserved traffic in highway equivalents | `CityNeeds.measure` compares `InfrastructureManager.getThroughOverflow` with `BuildAdvice.highwayFlow` for one highway. `Alerts.services` gives `getThroughServed` precedence over this multiple for the figure. |
| General care coverage · General care shortage · Childcare · Senior care · capacity warning · shortage · … of demand · … unable to afford care | `CityNeeds.measure` separates the three types of care. `careReading` uses `careServed` and counts people unable to afford care. `careTreats` starts with staffed places and accounts for `Healthcare.getPricedOut`. `Alerts.services` can open general care at `Inbox.GENERAL_SAID` before the regular threshold. |
| Burial backlog · … unburied · Burial plot supply · Burial plots are running low. · … months left | `CityNeeds.measure` reports outstanding burials or cremations separately from `Healthcare.monthsOfPlotsLeft`. `Alerts.services` uses a count for the backlog and months of remaining plots for the second warning. |
| … of workers off sick · Influenza is in the city · … of the workforce off sick with influenza. The wave follows the historical calendar. · An ordinary outbreak is also running. · An outbreak is running · month … of the outbreak | `Inbox.takeMonth` uses recorded influenza deaths. `CausesOfDeath.influenzaShare` matches the month to the historical waves. `Alerts.services` shows `Health.getInfluenzaRate` for that alert, including when another outbreak coincides. For an ordinary outbreak alone it uses `Health.getSickRate` and the current month less `getOutbreakStarted` plus one. |
| School capacity vs. demand · … capacity warning · … shortage · … of demand | `CityNeeds.measure` takes `Education.basicCoverage` and names `Education.basicBottleneck`, the basic programme with the lowest coverage. `Alerts.services` displays that level of school and its coverage. |
| Higher education capacity vs. demand · Limited capacity in higher education · … seats · … expected enrolments (limited by graduate jobs) · Other warnings | `CityNeeds.seatsWanted` compares staffed places against `CityNeeds.wanted`, the lesser of `wouldComeAt` and `hires`. `Alerts.higherSchools` displays the lowest ratio, the programme and its two counts, plus the number of other warnings. |
| Crime relative to Canada · Crime exceeds Canada’s rate. · … × Canada’s crime rate · Insufficient prison capacity · … arrested but not held | `CityNeeds.measure` uses `Crime.getRateVsCanada`, the crime rate per 100,000 divided by the Canadian benchmark, and `Crime.getNotHeld`. `Alerts.services` displays the ratio and the separate count of arrests without admission to detention. |
| Housing shortage · Households needing housing · … households without housing | `CityNeeds.homes` uses `Game.getHouseholdsWantingAHome` for the total, which includes households sharing or in overcrowded homes. The detail gives `FamilyModel.getStillUnplaced` when that count reaches half a household, otherwise the total need. |
| Hunger · … hungry · Main constraint · Food supply · Affordability · … not measured yet | `CityNeeds.food` uses `HouseholdBalance.getHungerRate`. It compares `getHungerShortOfStock` with `getHungerPricedOut` and uses supply for a tie. `CityNeeds.unmeasured` supplies the separate count. |
| Unemployment · … of the workforce, … people · Population change · Population decline · … fewer people than a year ago | `Alerts.people` reads both `PopulationManager.getUnemploymentRate` and `getUnemployed`. `Alerts.yearOf` compares population with the same month last year. The change is signed and the decline is given as a positive magnitude. |
| Real output change · Real output decline · … less than a year earlier, adjusted for inflation | `Alerts.people` uses `YearBook.realGrowthTail` after at least one year of records. The headline reports the signed change and the comparison gives the size of the decline. |
| Land · No land available for construction · Limited land for construction · Businesses lack suitable land · … free · … zone holds … · … zones hold … | `Alerts.ground` combines `CityNeeds.ground` and the active land shortage notice. `LandManager.getAvailableSqFt` supplies unreserved land. `CityNeeds.zonesHoldWords` totals the land reserved by zones other than real estate and names a single sector when possible. |
| Unconnected landmasses · … No port connection · Most construction requires a port or bridge connection. · Landmasses without a port or bridge connection | `Inbox.takeIslands` creates one notice per `Landmasses.unlinkedIds` entry. `Alerts.ground` counts unresolved notices. `LandmassView.noticeTitle` supplies a single name. `Landmasses.closure` checks bridges and ports. `UserInterface.openLandmass` opens the indicated bridge or port in Build or the Land office. |
| Builders · Construction layoffs · Construction workers are losing jobs. · Construction capacity warning · All local crews are on repairs. · Foreign crews · … per construction point · Local construction surcharge · … on every order | `CityNeeds.measure` checks `BuildingManager.foreignTerms` for available site capacity, queue length and foreign premium. Otherwise it reads `BuildingManager.scarcityPremium` and `Game.isConstructionShedding`. `Alerts.Alert.line` retains the quoted percentage. |
| Overtime · Excessive overtime · Further overtime costs more and completes less work. | `Inbox.overtimeBody` lists active sites with at least two consecutive overtime months. It compares the coming month’s `ConstructionControl.overtimeOutput` and `OVERTIME_WAGE_BILL` with a regular month. `Alerts.ground` tests that notice. |
| Automatic building deferrals · … | `Inbox.takeMonth` sets the notice while automatic building is on and at least one deferral is recorded. `Alerts.ground` counts `AutoBuilder.held` entries. `AutoBuilder.step`, `place`, `hold`, `holdLink` and `reoffer` can defer an order or a connection. More than one entry gives a count. A single entry supplies the specific reason. |
| … on site · … opening in about … · no construction capacity is available · no order for it is due yet · … waits to preserve … · Buy land with a lake, a river or coast. · Buy land with a lake or a river. · … could not be placed · Island links · … cannot be connected | `AutoBuilder.onSiteWords` gives the outstanding types, quantities and first expected opening. `nothingWords` checks staffing and water access. `crewWords` identifies a higher priority service. `groundWords` supplies area requirements and the available land. `holdLink` records an unplaced port or bridge and the obstacle. |
| … cash and borrowing room are kept for … · … over your limit of … · Use available cash · Estimated benefits fall short of operating costs · … raised less than required at the yield limit … · … raised of … · … still to raise · The funding request expires after … months | `AutoBuilder.debtWords` and `firstWords` compare borrowing limits and cash with one unit plus any land. `paybackWords` reports the estimated service population, years, revenue, costs, avoided output loss and monthly operating costs. `askWords` identifies the order, bond term, cap, proceeds, outstanding amount or cash left and retry or expiry terms. |
| … requested · The city could not order a grid expansion with this project. No suitable land is available today. The order needs more funding. The city reviews it each month and may offer more bonds. | `Alerts.deferral` preserves the amounts and specific conditions from the saved decision. `AutoBuilder.step` checks whether the grid can carry more generation by opening and whether an upgrade can be ordered. `AutoBuilder.place` distinguishes a blocked order, unavailable land, a shortfall in available proceeds and a bond sale below the needed amount. `AutoBuilder.reoffer` checks the project again before making another offer. |
| Treasury · The treasury is low · The treasury is overdrawn · … below the monthly revenue threshold | `CityNeeds.measure` compares `Game.getCash` with the greater of one model currency unit and `CityNeeds.taxRaised`. It treats negative cash separately. `Alerts.money` displays the balance and retains the comparison amount for low cash. |
| Bank · The bank has failed · There is no bank · The city has no operating bank. · No remaining lending capacity · The bank has no lending capacity left. · … of lending capacity used | `CityNeeds.measure` checks insolvency, branches already standing and `Bank.strain`. `Alerts.money` distinguishes a missing or failed bank from a loan book above capacity. It suppresses the ratio when there is no meaningful denominator. |
| Bank capital · Bank capital below minimum · Bank capital recovery plan · Required minimum · Leverage ratio | `Alerts.money` uses `Bank.payoutStance` for the ongoing plan and `Bank.isUnderMinimum` for current severity. `bindingRatio` and `bindingMinimum` identify the applicable percentages. `leverageBinds` distinguishes leverage from the risk-based requirement. |
| Borrowing · The borrowing rate is at its maximum. · The quoted interest rate has reached its upper limit. | `CityNeeds.measure` checks `DebtManager.atCeiling`. The test compares `DebtManager.getRate` with `ceilingRate`. |
| … to debt maturity · City debt due soon · Principal due within … months · Next maturity · Manual rollover · Automatic rollover | `CityNeeds.fallsDue` sums outstanding principal through `FALLS_DUE_MONTHS` in `Need.a`. `Need.value` gives the first maturity in months. `Rollover.getMode` selects the repayment setting. `Alerts.Alert.line` shows both periods separately. |
| Monthly pension shortfall · Pension shortfall · … monthly shortfall | `EconomyManager.getPensionShortfall` measures pension payments above contributions. `CityNeeds.measure` tests the size of the gap against its revenue measure while the budget is in deficit. `Alerts.money` shows the amount in currency. |
| Wage bands at minimum wage · Wage bands at the minimum wage · Wage bands at minimum wage with surplus workers | `CityNeeds.pinnedBands` counts each `WageBand` for which `LabourMarket.isPinned` holds and `PopulationManager.surplusInBand` is positive. `Alerts.money` reports the number of bands. |
| Monthly budget deficit · Budget deficit · … monthly shortfall | `CityNeeds.measure` reads `NationalAccounts.getBalance`. `Alerts.money` uses the size of a negative balance for the amount and retains its share of the monthly revenue measure for severity. |
| Central bank credibility · Central bank credibility is falling. · Smoothed inflation · … pts over or under the target · policy rate · … pts under or over the rule or Standard rule | `CityNeeds.prices` checks for a negative `Expectations.getCredibilityStep`. `Expectations.missFrom` subtracts the target from smoothed inflation. When the policy response falls short, `DebtManager.holdingPath` and `getPolicyRate` give the second difference. `Alerts.trustWords` rounds the credibility percentage down. |
| Credibility is below 50%. Prices influence expectations more than the central bank does. | `CityNeeds.prices` adds this warning below `TRUST_RED`. `Expectations.takeMonth` weights the target by credibility and smoothed inflation by the remaining share. |
| Annual inflation · Prices are falling fast · … a year | `Alerts.money` compares the signed twelve-month `PriceIndex.inflation` rate with the negative of `Alerts.DEFLATION`. The figure retains its sign. |
| Sectors with defaults or restructuring · Business defaults or restructuring · Sector affected this month · Sectors affected this month | `Alerts.money` counts each sector once. `BusinessDebtManager.defaultsAreNews` accepts a restructuring this month or a default share at least `monthlyDefaultShare(INSOLVENCY_TRIGGER)`. A single sector is named. |
| Government · Low net wealth · Limited net wealth · High net wealth · Net wealth · Holds … years of its revenue · Owes … years of its revenue · Annual revenue comparison unavailable | `Alerts.money` uses the unresolved wealth notice for the band and `GovernmentView.of` for current net wealth in years of revenue. `GovernmentView.yearsWords` displays the magnitude with the sign expressed in words. A negative value that rounds to zero displays as zero held. `Alerts.wealthWords` distinguishes BROKE, THIN and HOARDING. `GovernmentView.bandFrom` can preserve a prior band near a threshold. Positive wealth of 0.05 years can be in the lowest band. |
| Import cover · Under … months of import cover · … in reserves · Monthly imports | `Alerts.abroad` tests `ForeignAccounts.importCover` against `THIN_COVER` when monthly imports are positive. `ForeignAccounts.getReserves` uses the current exchange rate. `monthlyImports` supplies the trailing import bill. |
| Reserve coverage of short-term capital · Low reserve coverage of short-term capital · Short-term capital · Reserves | `Alerts.abroad` compares reserves with `CapitalFlows.getStock` and warns below `CapitalFlows.PANIC_BACKING`. With no active stop the detail reports both amounts. |
| Sudden stop in capital inflows · Currency depreciation · The currency fell … in a year · The city defaulted abroad · The bank stopped lending · … backed by reserves · Months remaining in current stop | `CapitalFlows.takeMonth` records foreign default, annual currency depreciation or bank insolvency and the reserve share at that time when applicable. `Alerts.abroad` uses `CapitalFlows.getStopReason` and `stopMonthsLeft`. `stopFall` supplies the currency decline when present. Otherwise the figure uses current reserve coverage when available. |
| Dollar debt · US dollar debt exceeds reserves. · … in US dollar debt · Reserves | `ForeignAccounts.netForeignPosition` subtracts foreign debt from reserves. `Alerts.abroad` requires a negative result and positive debt. It leads with the debt balance and shows the reserves alongside it. |
| Autosave · The autosave could not be written · The autosave’s history could not be written · Autosaves are off · The game could not write the complete autosave and history. · The game has stopped autosaving. | `Inbox.autosaveWritten` distinguishes failure to write the save from failure to write its history. `Inbox.autosavesPaused` tracks suspension separately. `Alerts.files` uses the failure notice first when both are active. |
| Open Build · Open Borrow · Open Policy · Open History · Play (Space) | `BottomConsole.nextTip` names the actions in `UserInterface.doNextStep`. `FirstHour.next` checks founding, the clock and visible warnings. `FirstHour.done` checks pages visited, automatic building, existing debt and recorded policy decisions. |
| Panel settings · ADVICE · Advice · … × … · … total · Total ≈ … | `BottomConsole.chooser` opens settings for that side. `BottomConsole.readBuilds` takes up to three non-paving suggestions. `quick` shows each `Suggestion.price`. `adviceWords` calls `Game.buildRunInvoice` for the displayed quantities including their shared materials. |
| REORDER · recent · Recent order · on site · City orders under construction · most common · City buildings | `BottomConsole.quick` uses the player’s session receipts first. Without receipts it uses `BuildCard.onSite` for city orders and ranks completed non-sector buildings by quantity. `lastWords` lists the sources of the visible tiles. |
| Click to order one. The city selects the site. · More › · Open Build | `BottomConsole.tile` adds the order source and quantity to `BuildPanel.tipWords`, including the count, profit or loss, recommendation, current need and staffing or output warnings. `BottomConsole.quickTile` passes exactly one unit to `BuildScreen.placeRun`. `moreTile` opens Build at Overview. |

#### Build recommendations, settings and tooltips

| Words on screen | Source and condition |
| --- | --- |
| Only the city builds · Investors build too · Construction · Public services · Private investment · Select a service · You can also build these. | `BuildScreen.drawOverview` and `overviewLead` use `BuildAdvice.Category.cityBuilds`. `marketTile` counts completed units in `standingIn` and unfinished units in `onSiteIn`. `BuildScreen.openCategory` opens that list. |
| No current warnings · None under construction · … built · … on site · Select to view buildings. | `BuildScreen.jobTile` and `onSiteLine` use `tileNeed` and `onSiteIn`. `BuildPanel.category` reads the same category and current warning. |
| Capacity vs. demand · …% of demand · …× demand · before → after · … flow | `CityNeeds.servedShare` uses supply divided by demand without a ceiling. `servedPct` switches to a multiple from five times demand. `BuildAdvice.verdictAfter` includes the planned additions. `BuildScreen.suggestionLine`, `suggestionCard`, `doesWhat` and `gaugeText` keep the two readings. `InfrastructureManager.getThroughputRatio` gives flow. |
| Burial plot supply · … mo · Projected backlog · … unburied | `BuildAdvice.needFor` allows PLOTS for DEATH. `BuildScreen.plotsAndBacklog` separates the units on both cards. `beforeFigure` uses `BuildAdvice.measureOf` for the warning. `BuildAdvice.figure` reads `Healthcare.monthsOfPlotsLeft` or `unburiedNext` according to measure. |
| Select to review the order. Quantity · … · Show · Open … · Order … × … · Pave … × … | `BuildScreen.showSuggestion` opens the category at `Suggestion.count` or the paving control. `placeSuggestion` orders or paves that quantity. `suggestionPress` checks the quote before the action. |
| Blocked project · … · No available … deposit · No coastal land · No cooling water on city land · Not enough suitable river sites · No suitable crossing · Not enough licensed staff · Insufficient land. Buy land in Land office. | `BuildScreen.allPress` finds the blocked entry with `Game.buildRunStop` and the matching building, retaining each paving card in the displayed index. `Game.siteOf`, `BuildCard.depositWord`, `noCoastWhy` and `noBridgeWhy` supply the specific constraint. |
| Shortfall · … Review Treasury bill and bond options. | `BuildScreen.allPress` uses `Game.buildFundingGap` across the run. The funding choice quotes both instruments. `BuildScreen.creditLine` reads the individual suggestion’s accumulated shortfall. Paving still requires cash. |
| Population growth +…% · Forecast … mo | `BuildScreen.cardWords` reads `BuildAdvice.Ahead.k` as a population factor. `growthWords` displays 100 × (factor − 1). `FirstHourCheck` tests 13.9 as +1290.0%. The percentage describes the increase alone. |
| Present value over … years · Order · Land · Additional buildings · Cost including land · Financing · Operating costs | `BuildScreen.planWords` reads `WorksValue.Value`. `WorksValue.of` and `relief` include later units and land, financing and running costs. `BuildAdvice.LIFE_MONTHS` supplies the horizon. |
| Avoided output losses · Payroll taxes and contributions · Net cost · Average reduction in monthly shortage · Initial jobs · Vacancies · Initial monthly payroll · Time to open | `WorksValue.Value.net` deducts avoided output losses and payroll receipts. `TaxPolicy.payslipShare` includes wage taxes and contributions. `WorksValue.relief` computes the weighted shortage reduction. `WorksValue.of` uses the quote’s lead, posts, wages and current fill rates. |
| Automatic building deferred this project. Estimated benefits fall short of operating costs. Residents served · Monthly revenue and cost per resident · Avoided output losses per month · Net monthly benefit · Monthly operating costs · Share covered | `BuildScreen.deferralWords` keeps funding and crew holds first. `AutoBuilder.heldForPayback` identifies the project. `Payback.net` adds avoided loss to covered residents times revenue less cost per resident. `Payback.share` floors the covered amount at zero before dividing by monthly running cost. |
| Essential services have priority. For other projects, automatic building can count avoided output losses towards operating costs. You can still order this project. Check the inbox for details. | `AutoBuilder.step` and `payback` test nonessential work. `BuildScreen.suggestionPress` still offers the player’s order subject to the ordinary site, staffing and payment checks. |
| This month · Last month · … months ago · Land · Borrowed | `BuildScreen.autoStatusWords` reads `AutoBuilder.latest(3)`, including order month, count, building, price, land and debt when present. `Entry.why` retains the recorded explanation. |
| Over the limit · Pause new orders · Use available cash | `BuildScreen.autoCashWords` and `autoMarginCard` show the selection. `AutoBuilder.canPay` uses `cashAnyway` when the debt ratio is over the limit. |
| Pending bond sales · Pending orders · Reserved in the treasury · Order · Raised so far · Still to raise · Time open · This month · … months | `BuildScreen.autoAsks` and `askWords` read `AutoBuilder.asks`, `askedRaised` and `OpenAsk`. The remaining amount is `toRaise` at the last assessment. `monthsOpen` supplies elapsed months. |
| The city reserves bond proceeds for each order. Each month it reviews the order and may offer bonds for the remaining shortfall at the current yield limit. | `AutoBuilder.openAsk` reserves the proceeds. `reoffer` recomputes price and available cash, then checks funding, debt room and the current cap before a new sale. `Auction.ceilingOf` applies the fair yield floor. |
| Grid capacity, land or construction crews can delay a sale. The city needs enough proceeds and available cash to place the order. | `AutoBuilder.reoffer` can return on the grid, crew or ground checks with the request still open. Its covered branch places the project when funding suffices. `Alerts.deferral` renders this condition in the single alert and Build hover without changing the recorded decision. |
| Withdraw · Withdraw the funding request. The proceeds stay in the treasury. The city still owes the debt on bonds already sold. | `AutoBuilder.withdraw` releases the reservation. `AutoBuilder.sell` already booked the debt. `reoffer` also withdraws a project dropped from recommendations or barred from borrowing. `BuildScreen.autoAsks` and `WITHDRAW_INFO` explain the result before the click. |
| Expected price level relative to founding · Cash costs · Upkeep · Current wages | `BuildScreen.moneyBarInfo` reads `Expectations.getStruckLevel`. `Game.quoteBuild` and `BuildAdvice.rawRunningCostAt` use construction and operating prices and current wages. |
| Cost per trip · Construction, land, repairs and utilities · Base annual repairs · Heavy traffic · Discount rate · Borrowing rate less expected inflation · Minimum | `BuildScreen.roadBarInfo` reads the chosen template’s `repairsPerYear`. `BuildAdvice.lifetime` and `rawRunningCostAt` use `gravelRepairsAt` for gravel. `lifeRate` uses `BusinessInvestment.realTestRate` and `REAL_HURDLE_FLOOR`. |
| Electricity generation · Grid capacity at peak demand · Water treatment · Local road traffic · Through traffic · Public transport · General healthcare · Childcare · Senior care · Burial and cremation · Police coverage · Cargo handling capacity · Prison capacity | `BuildScreen.measureSubtitle` and `unitWords` use `BuildAdvice.Measure.kind`, care type and school. `BuildAdvice.supplyDemand` supplies each pair. `ringWords` distinguishes riders from available transit capacity. |
| No staff required · At least 99.5% of posts are filled in each occupation · Lowest staffing rate · … of posts filled · … roles | `BuildScreen.scarceOf` and `scarceWords` compare current job fill rates for the required occupations. The selected card shows how many additional job types are omitted, independent of its total post count. |
| Purchase complete. Select to view receipts. View recent purchases. | `BuildScreen.receiptCorner` distinguishes a recent purchase from browsing the receipt list. `BottomConsole.quick` also uses the last receipts for reordering. |

#### Build filters, lists, selected cards and details

| Words on screen | Source and condition |
| --- | --- |
| Utilities · Infrastructure · Healthcare · Education · Safety · Homes · Shops · Industry · Offices · Farms · Freight · Vehicles · Luxury shops · Restaurants | `BuildPanel.categories` and `category` use `BuildAdvice.categories` and `Category.name`. The first five are public categories. `BuildTiles.of` groups the known templates in each category. |
| All · Needed now · Can staff · City orders · Find a building | `BuildPanel.filters` and `segment` show `BuildTiles.Page.count` by `Show` and optional city order, before text search. `Page.shown` searches building names without regard to case in the wide layout. `Tile.mine` checks unfinished city orders on a private type. |
| Estimated service must reach at least 99.5% of full capacity. Site conditions can limit output. The forecast must cover at least 99.5% of jobs, including arrivals. | `BuildCard.staffed` compares city service against `BuildAdvice.built` or uses `Figures.staffableWithArrivals` for other types. `BuildCard.STAFFED` is the common threshold. `BuildAdvice.unit` also checks cooling, hydro slots and fresh water. |
| Sort · By default order · By price · By shortfall · By building count | `BuildPanel.sorts` and `BuildTiles.Sort.PANEL` give the narrow menu. `Page.shown` sorts by descending `Cluster.lack` or descending completed count by group and type. `BuildTiles.price` sorts the first comparison value ascending within each group. `Sort.on` resets a wide-only sort when necessary. |
| No buildings match these filters · … The city has no orders in this category. No building name contains “…”. No buildings in this category are listed under Needed now. No buildings in this category pass the Can staff filter. No buildings are available in this category. | `BuildPanel.noneShown` calls `BuildTiles.noneShown`. More than one active filter lists all names and the search term. A single active filter names just that condition. |
| GROUP · BUILDING · PUBLIC · PRIVATE · CAPACITY · TOTAL · PRICE · UNIT COST · PROFIT · STAFF | `BuildCatalogue.columns` and `row` show `Cluster.title`, `Tile.name`, `citysStanding` and `marketsStanding` with contract counts, `Figures.figure` and its unit, `Figures.price`, `BuildScreen.barWords`, `Investors.estimate` only for `buysByEstimate`, and `Tile.posts`. Public pages omit private counts and profit headings. |
| Show the groups with the largest shortfalls first. Sort by building name. Show the most common completed buildings first. Show the highest total price first. | `BuildCatalogue.column` sets or clears the selected sort. `BuildTiles.Cluster.lack` uses service severity or the share of demand above capacity. `Page.shown` orders within families. `Sort.tiles` uses name, completed count or quoted price. |
| Sort by unit cost or months of value added, lowest first. Show the lowest cost per unit first. Show the highest estimated monthly profit per building first. Show the largest staffing requirement first. | `BuildTiles.Sort.tiles` orders by `Figures.bar1`, `Investors.estimate` or `Tile.posts`. `BuildCatalogue.column` binds each sortable heading and its tip. Non-comparable profit rows sort last. |
| Food · Metals · Making · Materials · Energy · Private investment · group(s) · type(s) · ×… | `BuildingLook.family` maps Industry groups to five families. `BuildPanel.family` counts `Fold.clusters` and `Fold.kinds`, shows pending quantities and uses `Fold.shortest` for the collapsed warning. `BuildScreen.chosenHead` shows the family and group in the selected card. |
| Homes · Groceries · Filling stations · The bank's branches · Food mills · Food processing · Iron & Steel · Fabrication & machinery · Iron Mining · Coal · Stone · Cement · Copper · Gold Mining · Wood · Oil · Oil platforms · Oil pipelines · Refining · Oil storage · Building materials · Builders · Offices · Farms · Rail · Haulage · Vehicles · Luxury shops · Restaurants · Reserve · Ports · Bridges | `BuildCard.group` uses the sector or category, with separate cases for facilities such as fuel storage and truck depots. `BuildCard.groups` and `ringless` supply the headings for `BuildPanel.groupHead`, `BuildCatalogue.group` and `BuildScreen.chosenHead`. Other city headings use `BuildAdvice.Measure.label`. |
| Building names · sector names · New · NEW | `BuildingsTemplate.getName` supplies each name from `buildings.json`. `BuildCard.ownerOf` supplies the private sector key. `BuildScreen.showsNew`, `shownNew` and `newOnPage` select newly available buildings through the month in which the card is first drawn for `newStrip`, `newWords`, `BuildPanel.category`, `tile` and `chosenHead`. |
| Inputs · … and … | `BuildScreen.groupSubtitle` and `andList` use `Refining.madeBy` for all outputs and `NewUnit.goodsUsed` for inputs. They remove inputs also made in the group and avoid repeating the group title. `Good.label` supplies each product name. |
| Capacity · Demand · Capacity 0 · Demand 0 | `BuildPanel.supplyWords`, `BuildScreen.groupNote` and `chosenUsed` show `BuildCard.supply` or `supplyOf`. `BuildCard.note` uses market demand and the sector’s production capacity for the planning good. A selected producer may use its own first good. These figures describe potential supply and demand. |
| Rail capacity · Trade · t · Population · customers · meals · Petrol purchases · L · Depot spaces · Trucks | `BuildCard.note` compares `Freight.getCapacityTonnes` with `getTradeTonnes`, `Retail.getStoreCoverage` with population, luxury coverage or restaurant seats with `getWanted`, and `getPumpCapacity` with `getPumpLitres` plus `getQueueLitres`. `counted` omits demand before the first month. `BuildCard.depot` compares trucks with depot room. |
| Studios · Family homes · … needed · … in surplus · No shortage | `BuildScreen.groupNote` and `doors` use `RealEstate.doorShortfall` for studio and family seekers less matching homes. Differences smaller than half a home in either direction round to balance. |
| … on site · City orders · … at today's queue · under a month · stalled | `BuildPanel.siteWords` and `BuildScreen.chosenHead` use `BuildCard.onSite` for the contract split, `BuildCard.of` for `Game.onSitePaceMonths`, and `Pieces.atTodaysQueue` and `monthsWait` for the wait. Selecting the underlined count opens `ConstructionScreen.showSite`. |
| Why · i · Show or hide building details and comparisons. | `BuildScreen.chosenHead` calls `why` for a measured service and `infoDot` for the pinned detail toggle. `chosen` includes `details` only while the building's key is pinned. |
| Carries · kW at the peak · Generates · kW · Makes · units a month · trips a month · riders · Serves · children · seniors · people | `BuildCard.doesWords` and `served` read `BuildAdvice.unit` for grid capacity, effective electricity generation, water treatment, transit and staffed care. Street and highway headlines use `BuildingsTemplate.getCapacity`. `BuildScreen.chosenFigures` uses `Money.power` for electricity generation. |
| Has · plots · Cremates · a month · Seats · children · students · Puts · officers on the street · Holds · prisoners · Handles · t a month · at full capacity | `BuildCard.doesWords` and `served` use plot count, staffed cremations, school places, officer or cell counts and `Ports.berthMonth`. `BuildScreen.chosenFigures` also displays `BuildAdvice.built` if estimated service is more than half a unit below full capacity. |
| Houses · residents · Serves · customers a month · meals a month · A branch for · customers · Sells · L of petrol a month · Keeps up to · trucks · Hauls up to · t a month across the boundary | `BuildCard.of` reads housing capacity, customer or meal coverage, `Bank.CUSTOMERS_PER_BRANCH`, `BuildingsTemplate.pumpLitres`, `getTruckRoom` and `getRailCapacity`. Quantities describe one facility. |
| Holds · L of the city's crude · L of the refiners’ crude and products · Handles up to · t a year of … · Carries a deck · m wide · Holds up to · wells on a sea field · Lays · km of pipe from a sea field ashore | `BuildCard.of` uses `BuildingsTemplate.stocks` for crude storage, `berthTonnesAYear` and `berthCargo`, `BridgeWorks.deckWidthM`, `platformSlots` and the one-kilometre pipeline unit. |
| Adds · building points a month · Exports · research posts · Grows · Lifts · Makes · Refines · Upgrades · Washes · t of raw coal a month · m³ of wood a month | `BuildCard.of` and `makerVerb` read `NewUnit.makes`, `Research.LAB_POSTS`, crude input, `BuildingsTemplate.feedPerMonth`, `getWash` and `Forestry.growthOf`. `goodWords` and `feedWords` supply the good, unit and period. |
| Cost per kW · unit · trip · rider · child · senior · patient · body · student · officer · tonne · prisoner · resident · customer · 1,000 meals a month · 1,000 L a month · truck kept · tonne a month · 1,000 L of room · 1,000 t a year · well's slot · km · point a month · m of deck | `BuildCard.perWords` and `of` choose the comparison unit. `Figures.bar1` divides the price by the service or capacity, scaling meal, fuel, storage and berth figures by 1,000. `BuildScreen.barWords` gives a dash if the comparison is undefined. |
| Price in months of export revenue · Price in months of value added · Land per … · Unfilled jobs per 100 including arrivals · Unfilled jobs per 10,000 … | `BuildScreen.cardBars` and `barWords` use `BuildCard.of`. The second bar divides footprint by output, monthly value added in thousands or incremental trips. For offices it measures unstaffable posts per 100 including arrivals. Other staffed city projects use `BuildAdvice.unfilledPosts` per 10,000 served. |
| Staff · none · +… · workers without diplomas · diploma holders · nurses · business-college graduates · technicians · doctors · lawyers · finance graduates · scientists · high-tech engineers · policy graduates | `BuildScreen.staffWords` sorts positive `NewUnit.getJobs` counts and shows the top two or four plus the count of other job types. `jobLabel` and `jobPlural` name each qualification or job in `needsWords`, which lists all requirements. |
| No staff required · Staffing now · About 100% with a year's arrivals · … now or with a year's arrivals · Insufficient land · … of available land · Upkeep and wages · No upkeep or wages | `BuildScreen.needsWords` compares `Figures.staffable` with `staffableWithArrivals` using `Sector.Staffing.arrivalsWords`. `Figures.landFree` is project-specific `Game.freeGroundFor`. `BuildCard.runningCost` adds upkeep and wages at present fill rates. |
| Materials · Construction points · Road load · Electricity · Water · Wages at full staffing · Owner’s estimated profit | `BuildScreen.details` reads template materials, construction points and road load, `NewUnit.getWaterConsumption` and `electricityWords`, which shows an opening draw below rated demand when applicable. Wages include every post at its current wage. Profit uses `BuildCard.investors` for one unit per month. |
| Build · Enter a quantity. Leave it blank to order 1. The city selects the site. Press Enter to submit all pending orders in this category. Press Backspace to clear them. ↵ builds pending orders · ⌫ clears them | `BuildScreen.countField` and `orderControls` quote at least one and submit that quantity through `placeRun`. `orderAll` and `clearPending` iterate the whole category, including hidden tiles. `pendingHintLabel` is visible while counts remain. |
| Build … · … on credit · Buy … · area and US price · Land shortage · No suitable land available | `BuildScreen.orderPress` uses `Formats.paid` on `BuildCard.verdict`’s total. `BILL` compares cost and treasury cash and `placeRun` reviews funding. `NO_LAND` compares project land with the eligible area and `orderControls` offers `Game.bestOffer` if available. |
| Insufficient … sites · Check deposits in Land office. No coastal land · Check coastal sites in Land office. No cooling water on city land · Check coastal, lake or river sites in Land office. No suitable crossing · See the reason below. Check sites in Land office. | `BuildScreen.orderPress` and `quoteVerdict` follow `BuildCard.verdict` in order. `Game.hasDepositFor` checks the entire quantity. `BuildCard.depositWord` names the resource. `Game.hasCoastFor`, `hasCoolingFor` and `hasBridgeFor` apply site requirements. `LandmassView.noShoreTitle` and `noShoreQuote` can identify a specific island. |
| Preparing … of foothill land · Cuts, viaducts and tunnels · foothill · steep · very steep · under 1% · Span · Water depth · construction points and costs | `BuildScreen.prepWords`, `worksWords`, `bridgeSpanWords` and `deepWaterWords` read the full `Game.BuildQuote`. Each applicable line keeps its area, slope shares, span length or depth, additional work and cost. |
| Local discovery · Foreign discovery · date · school · years before international availability · projected dates | `BuildScreen.originPlace`, `originWords` and `newStrip` use `ResearchView.origin`, `Source.HERE`, `Origin.yearsAhead`, `ResearchView.marked` and `CityCalendar.format`. |
| Licence · none · local discovery · no patent · patent ended · fee share · patent count · first and last expiry dates · monthly cost | `BuildScreen.licenceLine` calls `ResearchView.licenceWords`. `LicenceKind` distinguishes local, independent, free, expired and active rights. `Licence.perMonth` supplies the estimated charge when positive. |
| Lab · research posts · field · Policy > Research · prize · idle months · no open problem · first research target | `BuildScreen.labWords` and `labLines` use `Research.LAB_POSTS`, `LAB_IDLE_MONTHS`, `Game.foundedUnfitted`, `Research.prize` and `labTarget` for that field, month and wage schedule. `ResearchScreen.fieldName` and the target name identify the work. |
| Construction at base price or +…% · Queue ≈ … months · Foreign crews +…% per point · beyond … months · paid abroad | `BuildScreen.dearBuilders` and `shortLine` read `BuildingManager.scarcityPremium`, `ForeignTerms.monthsQueued` and `Game.abroadOfOrder` for one unit. `OrderAbroad.share`, `thresholdMonths` and `buildings` give the surcharge, threshold and actual use of foreign crews. |
| Local and foreign premiums · exchange rate · foreign capacity · payment abroad · exports of spare capacity | `BuildScreen.buildersShortInfo` uses `BuildersShort.KNEE_MONTHS`, `CEILING`, `FOREIGN_EXCESS`, `capShare` and `SURE_MONTHS` for the local threshold, maximum premium, premium at parity, initial ceiling and latest switch to foreign crews. The currency name comes from `Game.getCurrency`. |
| Pave gravel roads · Paving costs less per trip. Traffic relief per road · trips · Land released · price per road · Lifetime cost per trip · Paving · New road | `BuildScreen.pavingBlock` calls `BuildCard.paving`. `BuildAdvice.pavingUnit`, `pavingFrees` and `Game.quotePave` give the incremental trip relief, released area and price for one conversion. `Paving.beatsPaved` compares the lifetime cost per trip against a new Paved Road. |
| Pave · all · … of … available · … being paved · sales tax · queue · No roads available to pave · All gravel roads are being paved. No gravel roads are complete. Shortfall · The treasury must cover paving. Paving refused · … | `BuildScreen.pavingWords` and `pavePress` use `Game.paveable`, `pavingNow`, `quotePave`, `getCash` and `getLastHandRefusal`. `pavingBlock` clamps the selected count to eligible roads and displays any refusal. |
| Where · Destination · landmass names · link status · crossing length and depth · span and landings | `BuildScreen.portChooser` and `bridgeBlock` use `LandmassView.choiceNames`, `currentChoice` and `linkWords` with `Game.choosePortLandmass` or `chooseBridgeLandmass`. `BuildCard.bridge` supplies the survey, span price and work and landing costs to `BuildScreen.bridgeWords`. |
| No shore owned · No shore on linked ground · No shore on … · No bridgeable path · deep water · no dry land · maximum length · same landmass · no landing | `LandmassView.noShoreTitle`, `noShoreQuote` and `NO_SHORE_WAY` distinguish the linked land requirement and port selection. `BridgeView.refusal` uses the survey result, actual depth, offshore distance or crossing length and `capWords`. `crossingWords` shows the destination and water type on success. |
| No river sites with a drop in elevation · Insufficient capacity for a station · Available station slots · sites · Best site · metres wide · metres of head | `BuildCard.hydro` reads linked sites and `Game.hydroSlots` and `hydroSlotsFree` for that template. `BuildScreen.hydroWords` reports site count, slot availability and selected width and head, with distinct no-site and no-capacity warnings. |
| Payback period · Dues · Monthly upkeep · Below the investment threshold · No additional revenue · No payback · No payback yet · threshold at current dues | `BuildAdvice.berthPayback` distinguishes no cargo, zero dues, sufficient berths, volume below `Ports.berthPaysBack`, insufficient dues to cover upkeep, and payback. `BuildScreen.paybackLine` displays price divided by annual net dues in years when positive and qualified. |
| Dues per tonne · Additional freight · cargo above capacity · price · monthly upkeep · recommendation threshold · Policy > Taxes > Port dues | `BuildScreen.paybackLine` shows `BerthPayback.duesRate`, `carriedAYear`, `uncovered` and `needed` annualised, `price` and `upkeep`. `tonnesAYear` selects t, kt or Mt. A non-finite threshold is shown as never. |
| Investors · construction · includes city orders · deferred · selected building · no decision recorded since founding or loading · Owner’s estimated profit · Open … > Investors. | `BuildScreen.investorsLine`, `investorsWords` and `investorsTip` use `BuildCard.investors`, `site` and `slot`. `Game.getLastInvestment` supplies the latest sector decision via `Formats.read`. `Investors.showPlanned` and `showOwn` choose the current reason separately. The link opens `SectorScreen.openSectorBooks` on Investors. |
| Trucks above depot capacity · Threshold · no trucks · sufficient depot space | `BuildScreen.depotWords` uses `BuildCard.depot`’s truck count, street parking, decision and trigger count. A current private order takes precedence and includes the wait. |
| Insufficient onshore oil sites · Insufficient … sites · owned · committed · deposit required · spare licensed workers · staffing · land required and free · no expected profit · monthly loss | `BuildScreen.gateWords` uses `BuildCard.gate`, `landGate` and `lossGate`. Site and licence counts, any staffing or land refusal, missing feedstock and profit come from the investment tests. The oil case distinguishes onshore sites. The count includes already committed sites. |
| Required profit · interest on total cost · monthly interest and real rate · borrowing ban and months remaining | `BuildScreen.interestWords` uses `BuildCard.interestGate`, `BusinessInvestment.PROFIT_OVER_INTEREST` and `Game.InterestTest.interest` and `real`. `BuildCard.banWords` supplies any credit restriction. |
| Required down payment · Available cash · mortgage debt-to-income limit · annual net rent · Mortgage · Monthly payment · Insured rate · Real rate · Net operating income · Debt service coverage · Minimum | `BuildCard.lenderGate` and `BuildScreen.lenderWords` use `Game.LenderTest` for a mortgaged property. The down payment, income cap and coverage failures have separate messages. The borrower’s cash and the required contribution are distinct. |
| Housing · residents per home · adults only or children welcome · Paid-in capital · City construction output · Pump price · Wholesale · Petrol price unavailable | `BuildScreen.heroDetail` reads `BuildCard.of`’s detail array. Housing uses dwellings, home size and age eligibility. Other entries use `Bank.PAID_IN_PER_BRANCH`, `Game.getConstructionOutput`, `Retail.pumpPriceToday` and the petrol market’s landed price. |
| Eligible cargo last month · berth capacity · share covered · bridge landings and span · maximum water depth · eligible offshore sites · well slots · wells · installed pipeline length · connected fields · tanker tonnes | `BuildCard.of` supplies `Ports.carriable`, `berths` and `share` or `Oil.platformFields`, `slotsStanding`, `platformWellsInSlots`, `pipeKmStanding`, `pipedFields` and `getShuttleTonnes`. `BuildScreen.heroDetail` separates the bridge’s landing price from the span charged at order. |
| Crude oil · held and capacity · refinery stocks · export revenue per month · seat price · research prizes · forestry growth | `BuildScreen.heroDetail` reads `StrategicReserve.getTonnes` and `room`, `Refining.getPantry` and `crudeKept`, and `BuildCard.priceOf` and `valueAdded`. `ResearchView.isLab` and `Forestry.isStand` identify facilities without direct sales. |
| Inputs · Other outputs · value added at current prices · platform slots · committed · remaining tonnes · deposit required | `BuildScreen.heroDetail`, `crudeUnitWords` and `goodsList` use `Refining.madeBy` and `NewUnit.goodsMade` and `goodsUsed`. `BuildCard.of` collects `Game.sitesFor`, `committedFor` and `remainingFor`. `siteCountWord` names the site unit. `BuildScreen.crudeUnitWords` gives petrol, diesel, total remaining litres and the count of other exported products. |
| Site requirement · field type · City sites · committed · remaining ore · suitable sites · limestone or aggregate | `BuildScreen.materialsWords` and `standsWords` use `BuildCard.stands`, `ExtractionSector.fieldWords`, `oreWords`, `Stands.byType`, `committed`, `left`, `fits` and `makes`. A quarry can use either type of deposit. |
| Investment including land and vehicles · fleet cost · estimated monthly profit or loss · monthly return · required monthly profit | `BuildCard.weighed` obtains the planner’s candidate cost, vehicle count, fleet capital, earnings and hurdle. `BuildScreen.weighedWords` uses `Weighed.score` for monthly earnings divided by investment. |
| On-site generation · demand · grid purchases or sales · monthly value · local scrap steel or copper · intake · price per tonne · share of export price · recovered and purchased tonnes | `BuildScreen.powerWords` reads `BuildCard.power` for generation, draw, purchases, sales and sale value. `oldMetalWords` reads `BuildCard.oldMetal` for intake, price, supply and existing processors’ intake. `OldMetal.PAY_SHARE` sets the price fraction. |
| Internal use first · sector buyers · full-capacity purchases · no plants built · exports · harvestable timber · supply with another crew · minimum months · additional and total crews | `BuildScreen.outletWords` uses `BuildCard.outlets` and `Outlet.ships` to show captive demand, other buyers and possible exports. `crewWords` reads `BuildCard.crewRule` and `Forestry.FOREST_CREW_MONTHS` for harvest limits and remaining crews. |
| Homes and residents · groceries, storage and customers · petrol capacity, markup, taxes, duty, pump price and queue premium · construction points | `BuildScreen.whatItDoes` uses `BuildingsTemplate.getDwellings`, `getCapacity`, `getCoverage`, `getStock` and `pumpLitres`, `Retail.PUMP_MARGIN` and `pumpPriceToday`, and `NewUnit.makes` for construction work. |
| Monthly goods output, value, unit price and stock · inputs, current cost and imports · crude and product storage | `BuildScreen.whatItDoes` and `unitsOf` read `Refining.madeBy`, `NewUnit.goodsUsed`, the local market price, `Good.unit` and `importable` and the template's stock. `conversionUnitLines` uses the feed, daily barrel rating, monthly feed volume and conversion type. |
| Reformer hydrogen · hydrocracker ratio · cracked gas · coke and residue · heavy crude · processing margin | `BuildScreen.conversionUnitLines` branches on `BuildingsTemplate.refineryUnit` and reports the conversion process and feed constraints. `RefineryFlow` allocates common streams by margin. |
| Forest growth, area and zoning · oil, iron, stone and coal deposits · thermal and coking coal yields · washing capacity | `BuildScreen.whatItDoes` uses `Forestry.growthOf`, the stand area, `Game.siteOf` and `BuildingsTemplate.site`, `getWash` and `CoalMining` yield constants. |
| Annual cargo capacity and freight share · crude tanker storage · offshore platform and well depths, slots, cost and upkeep factors · pipeline costs, years and required payback · strategic reserve litres and tonnes | `BuildScreen.whatItDoes` and `cargoWords` use `Ports.Cargo.seaFreightShare`, `Oil.depthOfNext`, `platformCostFactor`, `wellCostFactor`, `upkeepFactor`, `PIPE_LIFE_MONTHS`, `PIPE_PAYBACK` and `Refining.CRUDE_LITRES_PER_TONNE`. `Oil.payShuttle` records foreign freight for local deliveries. `Oil.pipelinePays` compares savings after repairs and property tax with the required multiple of cost over the shorter of remaining production and pipeline life. |
| Bridge limits and deck costs · bank customers, branch capital and fees · grid capacity and founding grid · generation and latitude · seawater treatment and electricity · fresh water per km² | `BuildScreen.whatItDoes` reads `BridgeView.shallowWords` and `capWords`, `BridgeWorks.deckUsdPerM2`, `Bank.CUSTOMERS_PER_BRANCH` and `getPaidInPerBranch`, `Substations.unitKw`, `UtilitiesHandler.getFoundingGridKw`, `NewUnit.getProduction1`, `getElectricityConsumption` and `UtilitiesHandler.FRESH_UNITS_PER_KM2`. |
| Commuters · through trips · land and construction points per 1,000 trips · road life · paving eligibility · rail and lorry charges · freight volumes · depot capacity and order threshold | `BuildScreen.whatItDoes` uses transit and road capacity, template land and work, `BuildAdvice.LIFE_MONTHS`, `ConstructionControl.paves`, `Freight.lorryRatePerTonne`, `getQuote`, `getTradeTonnes`, `getCapacityTonnes`, `BuildCard.ownerOf` and `Haulage.DEPOT_ORDER_MARGIN`. |
| Seats · course years · monthly graduates · licence · prerequisites and education level · tuition and city contribution | `BuildScreen.whatItDoes` divides capacity by `EducationType.months` and rounds to at least one. `licenses`, `isProfessional`, `isBasic`, `requires`, `produces` and `Education.feeFor` determine each course description. |
| Officers · full coverage and Canadian benchmark · crime reduction · arrest rate · current coverage · crimes per 100,000 · prison cells · six-month sentences · arrested but not held | `BuildScreen.whatSafetyItGives` uses `Crime.FULL_OFFICERS_PER_100K`, `CAUGHT_AT_FULL`, `getCoverage`, `getRatePer100k`, `getRateVsCanada` and `getNotHeld`. `Crime.deterrence` reduces crime by 90% at full coverage. `Crime.caughtShare` gives the arrest share. `Crime.advanceMonth` limits admissions to available cells. |
| Childcare · general care · senior care · people served · mortality and birth rates · illness and recovery · senior migration · plots and burials · cremations · fee and full-use revenue | `BuildScreen.whatCareItGives` uses template capacity, `Healthcare.CHILDCARE_SWING`, `Health.UNTREATED_RATE` and `WELL_SERVED_RATE`, `recoveryAt`, `servedRecovery`, `Migration.SENIOR_CARE_PULL` and `Healthcare.feeNow`. `Healthcare.mortalityFactor` and `swing` set mortality relative to half coverage. `Healthcare.birthFactor` compares births with zero childcare. `Sickness.shareFor` caps extra illness risk for babies and seniors. Capacity times the fee gives revenue over all plots for burial or per full month for repeat services. |
| Build · category name · Wide · Back to the panel · On the map · Close | `Frame.drawPath` reads the page path. `widen` switches between the panel and the map width. `MapCards.showPage` opens the selected buildings on the map when available. `Frame.showGround` returns to the map. |
| Automatic building on · auto · Construction · Sites · … site(s) · Open Construction for projects, completion dates and demolition options. | `BuildScreen.ways` links to the settings when `AutoBuilder.isOn` and opens `ConstructionScreen.show`. `BuildingManager.getUnderConstruction` counts active construction stacks once each, even for multiple buildings together. |
| Pending bond sales · It can withdraw the request if the project is no longer recommended or borrowing would exceed the debt limit. | `AutoBuilder.reoffer` checks the current recommendation and borrowing room. `BuildScreen.autoAsks` supplies the conditions on the request before the player decides to withdraw it. |
| Rail capacity · … t/month of external trade · Monthly trade · … t. Rail can cover … t. | `BuildScreen.whatItDoes` reads `BuildingsTemplate.getRailCapacity` for the new line. Current trade is `Freight.getTradeTonnes` and the amount rail can cover is limited to `Freight.getCapacityTonnes`. `BuildMenuCheck` requires all three figures even in a city with no freight yet. |
| Selection · name · Selected building types · None built · … built. The rest of the map dims. | `MapCards.pageSet` combines the current Build selection and positive order quantities. `MapBuildings.of` reads completed counts by type. `MapCards.legendKids` sums them, including zero when a type has only orders. `MapHooksCheck` exercises the dimmed map and the empty case. |
| Type · … built · … other types · Highlight only this type on the map. Highlight all selected types. | `MapBuildings.Lit.present` includes completed buildings and sites under construction. `MapCards.kindRow` shows the completed count and its share. `legendKids` sums the remaining rows. `aloneToggle` restricts the highlight on the first click and restores the set on the next. |
| Under construction · Queue · ~… mo · Buildings appear on the map when they open. This box cannot highlight them during construction. | `MapBuildings.Lit.onSite` totals unfinished units. `MapCards.siteRow` leaves its box inactive. `ConstructionScreen.queueWords` reports the city's queue in months when it is at least 0.05 months. |
| Zoom in and select a building to open its card. Select a box to highlight one type. Clear selection (Esc) | `MapCards.legendKids` offers the instructions with completed buildings and the close action for a held selection. `kindRow` only wires the type box for a completed building. `MapHooksCheck` presses the type boxes, tests close-up selection and clears the selection. |

#### Technical details on building cards

| Words on screen | Source and condition |
| --- | --- |
| Course duration · Estimated monthly completions at steady full enrolment · Entry education · Qualification · Professional licence · Tuition | `Education.study` and `advanceMonth` track the cohorts. `BuildScreen.whatItDoes` divides places by course length for the monthly estimate. `EducationType` supplies the qualification and study length. |
| Lowest remaining cost · Full team · Discovery abroad · Each local discovery earns one prize, split according to work contributed. | `Research.chaseOf`, `remaining` and `beforeTheWorld` select eligible projects. `Research.month` pays for a local discovery proportionally. `BuildMenuCheck` verifies the field, post count, recipient and current target or exact reason for none. |
| Full coverage eliminates the extra crime from police shortages and deters 90% of the remaining crime. · Arrests · Six-month sentence · Staffed cells · Arrested but not held | `Crime.crimesAt` and `deterrence` apply both effects. `Crime.advanceMonth` limits admissions to free staffed cells, records arrests without a place and can release prisoners if staffing falls. |
| Annual mortality for children under 13 · Illness in children under six · Birth rate · Baseline illness · Monthly recovery · Senior care · Housing component of the migration target | `Healthcare.mortalityFactor` and `birthFactor` supply the comparisons. `PopulationCohorts.advanceMonth`, `Sickness.shareFor` and `AgeBand` give the applicable ages and sickness limits. `Migration.monthlyNet` applies `seniorCarePull` to `homesPull`. |
| Burial plots · Lifetime revenue · Fee per cremation · Monthly revenue at full use · Founding wages | `Healthcare.seedConstants` and `feeNow` set fees. `BuildScreen.whatCareItGives` multiplies the fee by places or plots. `BuildCard.runningCost` uses current wages, which can change the margin. |
| Offshore and onshore price per km · Shuttle tankers · The oil producer pays the international freight rate abroad. · Freight savings after repairs and property tax | `Oil.payShuttle` charges Oil. `Oil.pipelinePays` compares net savings over production until depletion or `PIPE_LIFE_MONTHS`, whichever comes first, to the cost threshold. |

## For the manual

Build lists Public services and Private investment. The city chooses the
site. City orders shows private building types with unfinished city orders.
The star identifies the best value per unit of money in the group. Only
profitable private choices qualify. An alert can mean low spare capacity
even before there is a shortage.

Automatic building can use the treasury and issue bonds. Spare margin
targets capacity above forecast demand for essential services. The debt
limit includes overdrafts and central bank advances. The effective yield
limit is at least fair yield. The city reviews pending projects monthly.
Land, grid capacity or crews can delay another sale. Any new offer uses
the current settings. Withdrawing a request leaves prior proceeds in the
treasury and the bonds outstanding.

Finances > Borrow issues debt. Scheduled repayments are automatic.
The book offers early buybacks. The credit rating reflects the city's
borrowing rate. Government net wealth includes investments and debt.
The alert for automatic building counts deferrals, including blocked
connections. The goal below Needs compares population with the next
region in Rankings.
