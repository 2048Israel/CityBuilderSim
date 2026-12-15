# WRD1-A1 · Plain words on the opening screens

This first part of [WRD1-A](WRD1-A.md) covers the eight tutorial cards,
the launch note, the map's advice, alerts and goal, and Build. WRD1-A keeps
Finances, Bank and Policy until CUR1 and WGB1 ship. The tutorial's wage
label will change with Policy > Wages then.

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
`target/WRD1-A-pictures/{before,after}/` in cl-WRD1-A, outside Git.

| Visible words | Before | After |
| --- | ---: | ---: |
| Launch note | 93 | 70 |
| Tutorial 1 · Public services | 23 | 18 |
| Tutorial 2 · Private investment | 25 | 19 |
| Tutorial 3 · Automatic building, off | 41 | 36 |
| Tutorial 4 · Borrowing | 27 | 24 |
| Tutorial 5 · Policy | 24 | 16 |
| Tutorial 6 · Alerts | 26 | 21 |
| Tutorial 7 · Reports | 60 | 40 |
| Tutorial 8 · Start | 26 | 23 |
| Eight cards together | 252 | 197 |
| Map advice, alerts and goal | 15 | 9 |
| Same panels in March with an alert | 15 | 12 |
| Build overview | 112 | 60 |
| Build scrolled to Automatic building | 183 | 139 |
| Build > Infrastructure | 130 | 105 |
| Same list with Gravel Road selected | 136 | 112 |

★ I used Infrastructure and Gravel Road because the March recommendation
names Gravel Road. The list stays visible above the card, so both count in
that row. The map rows include the quick advice itself, its suggested
building when present, the alert row and the population goal. Reorder and
More are separate controls. March is a second view after two months with
automatic building on. At that date the full window extends past the sides
of the 1280 scene on both builds. The alert remains visible. See
`alerts-wide.png` and `advice-wide.png` at 1536 × 864 for the full window.
The wide pictures do not enter the counts. Desk-chat got the launch and
tutorial paths in mail 20261214-223612-204-WRD1-A-df69.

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
  chooses whether to order from available cash. The maximum bond yield
  still controls monthly offers for any unsold balance. ★ I kept the
  service thresholds, quantities and charges in place, and formatted zero
  spare highway trips without the minus sign. Gravel Road still shows 900
  trips a month, $156,884 total, $60,205 base, 0.0418 km², $308 per trip
  over 20 years including land, no staff, $23.5k sales tax returned during
  construction and about nine months in the current queue. The separate
  West 19 land offer stays at 0.0288 km² and US$19,413.

## Checks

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
* This is display work. No monthly calculation, default, save or conversion
  changed. No ensemble. The pick classified FirstHour and FirstGoal as
  simulation for the gate because they are outside the UI package. Their
  changes cover only the text and the tutorial's list of service names.

## For the manual

Build lists Public services and Private investment. The city places the
building. The five public service names match the tutorial. Automatic
building can use treasury funds and borrowing. Spare margin is a target
above forecast demand. The debt limit includes overdrafts and central bank
advances. Finances > Borrow shows the cost of borrowing. The credit rating
reflects the city's rate. The goal under Needs compares the city's population
with the next region in Rankings.
