# TOUR1 - the first hour: notes

Builder: Claude (Opus), batch/TOUR1, cut from origin/main 639610256, merged 559325c54.

## Step 0: is a typical first half hour a decline? (mailed 12-11 14:39)

Source: `docs/ensemble/0.9.313.md`, label R3b-R (commit 33b6113fc), its 80 CSVs
copied from the gate box to `target/tour1-step0/R3b-R/`. Policy AUTO2, the
game's default start (a new game turns the central bank's autopilot on); 16
seeds. ZERO_SLACK, SHOCK and HIGH equal AUTO2 at m325 in all 16 seeds.

30 minutes = month 325: the default speed (1x) is 5 s a month, 12 months a
real minute, so 30 unpaused minutes is m360; Jerus's screenshot city read
1927 (founded 1900, `CityCalendar.EPOCH_YEAR`), month ~325, which fits 1x with
about a tenth of the time paused.

GDP change is the GDP tile's "a year, real" (`YearBook.realGrowthTail`): the
last twelve months' real GDP against the twelve before.

| month | population | real GDP a year | unemployment | pop fell over the year | GDP falling |
|---|---|---|---|---|---|
| 12 | 225 [213-228] | - | 0.4% [0-9.7] | 0/16 | - |
| 120 | 2,536 [2,006-3,408] | -19.1% [-43.7 to +22.5] | 17.2% [6.9-29.5] | 0/16 | 11/16 |
| 240 | 4,778 [3,433-6,639] | -4.9% [-10.8 to +2.8] | 16.9% [7.5-24.8] | 11/16 | 13/16 |
| **325** | **4,372 [3,192-6,116]** | **-1.4% [-21.2 to +8.5]** | **11.4% [9.1-12.9]** | 3/16 | 10/16 |
| 360 | 5,071 [3,326-6,428] | +9.1% [-7.6 to +36.3] | 8.7% [4.2-11.1] | 1/16 | 4/16 |

At m325, 15 of 16 seeds sit below the population peak they reached at
m145-285 (median 88.5% of it). Warnings: the CSVs carry no player alert
count (`findings_*` are audit findings, 0 throughout), so none is reported.

Verdict, plainly: the typical first half hour is a boom to about 1917-20 and
then a stall: people about 12% off their peak, real GDP slightly falling,
unemployment near 11%; it turns near m360. The 80 is auto-built (AutoBuilder
on, spending past cash; a new game starts with it off), and Jerus's 1,272
people at m325 is under every seed (lowest 2,627), so a hand-played first city
reads worse. That is a balance question no tutorial fixes. The advice is
written to it: it says what the GDP and jobs figures mean and what the game
can do about them, and never calls a stall growth.

## What was built, and the calls

- **One source of wording:** `FirstHour.java` (model package, pure): the
  tour's stops (stable id, the control's node id, the rail page it opens, its
  words), the rail's lines in the rail's order, and `next()`, the advice box's
  next step. The tour and the box read the same constants (PLAY, BUILD, AUTO,
  DEBT, POLICIES, QUIET, RAIL).
- ★ **The next step's order:** PLAY while the city has not run a month; then
  the first alert on the row that the Alerts model gives a page (red before
  amber, the row's order), its words the alert's title and the page's label
  (`Alerts.Page`, the page the alert card's button opens); then the first-hour
  sequence BUILD, DEBT, POLICIES, each done once its page was opened this
  session or the model shows it done (automatic building on; the city owes
  anything; a decision in the log); then PLAY paused, QUIET running ("Nothing
  is short this month. History shows how the city's year went."). Every step's
  action is a door the game already has: play, Build, Borrow, Policy,
  History, the alert's page. Which steps were seen is the window's, for the
  session: nothing saved.
- ★ **The advice never says the city grows** (step 0): the stall shows as the
  Output, Population and Out of work warnings, and the box names their pages.
- **The launch note:** only its "There is no tutorial yet." line changed, to
  "A short tutorial is offered when you found a city, and Tutorial in the
  menu opens it again."; LaunchNoteCheck's point 3 restated to it.
- **Quick start** (slice 1): on the real Earth, in a player's launch, the
  founding page opens with Random spot pressed; Random spot now names the city
  for its place as a search pick does (FoundingName: a typed name stays).
  ★ Gated on `UserInterface.launched()`: `OpeningBench.openFoundingScreen`
  turns the page to Generated as the Earth data arrives, and an ungated pick
  would race it; a bench window opens the page as before (section 1 asserts
  it). No harness asserted the old empty opening.
- **The defaults button** (slice 1): on a first city (no readable save in any
  slot or the autosave, what YOUR CITIES and Continue read) "Use the defaults
  (change later in Policy > Promises)" on the title's row (★ not a row of its
  own: at 1536x864 that put OpeningPoliciesCheck's "four rows stand whole"
  17.6 px over). It is "Start as it stands" by another name. ★ Enter presses
  it only while nothing is staged; with a dial staged Enter starts the city
  with it, as before, so staged dials are never dropped silently.
- ★ **The policies step** is done by a decision of `FirstHour.POLICY_KINDS`
  (tax, promise: what Policy itself writes), not by any decision: slice 2
  found a real borrowing logs a `borrowing` decision, which skipped the step.
- ★ **The names are the brief's:** the offer is "Tutorial" or "Skip", a stop's
  buttons "Next" and "Skip tour", the menu's "Tutorial"; the launch note's
  line says "A short tutorial is offered when you found a city, and Tutorial
  in the menu opens it again."
- ★ **The relabels** (slice 4, from a survey of the chrome a new player
  meets first; each old string's readers moved to its constant, and
  FirstHourCheck 7 holds the old words off the window at 1536x864 and
  1920x1080):

  | where | was | is |
  |---|---|---|
  | INFLATION tile, before the first rate | rate in ~37 mo | first rate in ~37 months; in ~37 months where the tile has not the room |
  | OUT OF WORK tile, Jobs circle, People note | nobody spare / none spare | no workers free / none free |
  | OUT OF WORK tile, between the lines | healthy slack / slack | normal |
  | GDP tile, second year | growth from month 24 / m24 | growth at month 24 / m24 |
  | rollover (console tail, Finances chip and hub, `Rollover`) | same structure | like for like |
  | the console's debt link and OWED | the book: N pieces, at face | debts: N, no debts, to repay |
  | alert chip | trust, capital, busts, owed | bank trust, bank capital, firms bust, dollar debt |
  | government wealth bands | thin, hoarding | running low, idle cash |

  ★ The INFLATION figure's longer wording takes only spare room: a figure
  is never cut, so in slice 4 its ten more letters came out of the other
  tiles' lines (at 1,536 a second-year city's GDP line, FirstHourCheck 7; at
  1920 a big city's POPULATION "this month", AlertsCheck), and a window
  drawn wide and then made narrow kept it and pushed the strip past the
  window (NeedsBarCheck's bar at 1536). A window-width rule could not hold
  all three, so `Headline.shorter` gives a tile a shorter figure:
  `HeadlineTile` is measured by it (least width, `lined()`) and draws the
  longer only where it stands with the shortest line beside it, and
  `HeadlineRow` gives the tile the longer's room only where no other tile
  then has less than its longest line needs or than it had (a founded city
  at 1920 shows "first rate in ~37 months"; DrawnEdgeCheck's young town,
  red on the overflow, stands YOUR LAST's three again). The shorter,
  "in ~37 months", is as wide as the old "rate in ~37 mo", so the strip is
  laid out as main lays it. ★ "idle cash", not "sitting on cash": the longer one
  overflowed the strip's treasury block at 1536. Left as they were: "idle"
  (the needs bar's 12-character figure), "exp 2.0%" (AlertsCheck reads its
  words, and its long form is plain), the "BBB" chip, "· 14 mo" on the
  Building chip, "· tight" (a constant every ring shares), and the People
  page's "a healthy slack" (its sentence says what it means).

## No 80 owed

The model is untouched: no `Game`, sector or month code changed, and nothing
is saved. The defaults button is "Start as it stands" by another name (the
city as `Founding.defaults()` founds it: FirstHourCheck 2 holds it the same
save as "Start as it stands" and the same books as the city `newGame()`
founds with no window); the quick start only chooses the
spot and the name the player would have chosen by hand; the advice box and
the tour read the model and act only through doors the game already has.
`moves_playtest=no`.

## For the manual

Not this batch's (the manual is published from its page, not edited here);
what a page about the first hour would say:

- When you found a city you are offered a short tutorial: Tutorial walks you
  through where to build, automatic building and the investors, borrowing,
  the policies, and then each entry of the rail; Skip puts it away. The clock
  stands while it is up and comes back as it was. Tutorial in the menu opens
  it again.
- On a new profile the founding page opens on a random place of the real
  Earth with its name filled in: Found the city starts at once, or pick
  another spot.
- On your first city the opening policies have "Use the defaults": the city
  as founded, every promise at its default, changed later in Policy >
  Promises.
- The advice box always names a next step: Build's own advice first; with
  none, play while the city has not run a month, then the page the game names
  for the first warning on the alert row, then Build, Borrow and Policy until
  you have seen them, then History. A click on the step takes you there.
