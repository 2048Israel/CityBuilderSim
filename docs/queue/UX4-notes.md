# UX4 - the needs sidebar: the notes

Brief: `docs/queue/UX4.md` (UX1's P2, mockup 1). Built on 0.9.230, merged up to 0.9.235 (KT2, HBS1, UX3; KTO1, CRL1, SW1; WM1; GB7) and `batch/KT3`.

## 1. What was built

- **`ui/NeedsBar`** (new): the city's eleven needs as small circles at the window's right edge, 112 px wide over the
  map, under three headings: PEOPLE (Homes, Jobs, Food), SERVICES (Power, Water, Health, Schools, Safety), GROUND
  (Streets, Freight, Land). A circle is 24 px: its ring is how far the need is met, coloured good, warning or bad, its
  mark inside (UX6's `Icons`), its word and a short figure beside it. Pointing tells the figure and its line
  ("Streets: 48% served · 4.6k trips on 2.2k of road") and what a click opens. A click opens the page `CityNeeds`' `Go`
  names. The circle whose page is open is lit. Drawn through `Kept`, keyed by circle: a month sets the rings, the words
  and the hovers on the nodes on show, and makes none.
- **`CityNeeds`**: one verdict for every kind. `Need.met()` is a need's share, colour and word, for the flags and the
  stocks too (homes, cells, dead, food, crime, plots, land); `Served` has its `words()`, `opens()`, `figure()` and
  `arc()`; `homes()`, `jobs()` and `freight()` are rows of their own; `least()` is the need that speaks for a group;
  `rings()` is the sidebar's eleven. `BuildAdvice.shown()` hands Build's and Services' rings the same verdict. The
  list (`measure()`, `biting()`, NEEDS YOU's order) and every line on it are as they were.
- **The screens** read it: Build's tiles and rings, the Services dots, rings and KPIs, the People page's homes and
  hunger, the (undrawn) dashboard's. Section 3 has each place whose word or colour changed.
- **`MapView`**: `headRoom()`/`sideRoom()` (UX3's, shared now) and `besideRight` with `cardsWidth()`: the hover's, the
  buying and a nation's card stand clear of the bar. `Frame` builds the bar and places it, one line each;
  `UserInterface` adds one child to the stage.
- **`NeedsBarCheck`** (new, on `NeedsBench` over `FrameBench`): nine sections, in `AllChecks`.

The model is the model's still: nothing that moves the city reads any of it. `CityNeeds`, `BuildAdvice` and one
constant of `Alerts` are model classes (screen advice), `UserInterface` is UI-wide: the review is asked for.

## 2. Calls

Each ★ is a design choice of mine, the brief silent on it.

- ★ **Where the bar stands.** Whole on the ground and beside a panel; on a wide page only its circles, in the map's
  44 px gutter; none on the game menus or in cinematic mode. Left of the construction panel when that is out; under the
  land office's map head, on its pane, when that is out.
- ★ **Never red from 100%.** The road's red line is 111% served, so a red ring read "104%". From 100% the worst a gauge
  says is "tight", amber. NEEDS YOU's own level on the row is untouched.
- ★ **The words**: "served, enough", "served, tight", "short". Where no line judges a share under 100% (a port's berths)
  the line says nothing.
- ★ **A ring is full exactly when the need is met**; a short one draws its share, at most 95%, so 99.8% shows a gap.
- ★ **`met()` for every kind**: the share is on the row's own line, so a ring is full while the row is off NEEDS YOU's
  list. Homes: the households with the home they want, of all. Cells: the caught who were held, of the caught. Dead: those
  a month dealt with, of them and the waiting. Food: the fed over the share fed at the line. Jobs: the employed over the
  share in work at the line. Crime: the line over the rate. Plots and land: what is left over the line.
- ★ **Jobs and Freight are not rows of NEEDS YOU**, so nothing is added to its list, to the alerts or to the advice.
  Jobs' lines are the People page's (3% and 7%, red at the share where nobody moves here for work), now `CityNeeds`'
  own `JOBLESS_*`, which Alerts' `OUT_OF_WORK` reads too. Freight is the city's own trucks over its own tonnes, red
  at half or under (`FREIGHT_RED`, the one new line).
- ★ **One need speaks for a group** (`least()`): the worst verdict, of equals the least met. The sidebar's circle,
  Build's tile, the ring Build's page opens on and the Services system's dot are all it, so "Streets" is the highways in
  a city whose streets are 72% and whose highways 39%.
- ★ **The figures** are at most twelve characters, the state beside the share when it is not enough: "48% · short",
  "104% · tight", "none" at nothing. The dot, because "90% short" reads as lacking 90%. The counts have their own:
  "2.4× Canada", "8 mo plots", "12 bodies", "5 unheld", "10.0% idle", "89% hungry".
- ★ **Food is green below 4%** hungry and red at 20%: NEEDS YOU's own FOOD lines. The People page's GOING SHORT (and the
  dashboard's HUNGRY) struck 1% and 10%, so a page was red over a need that was off the list.
- ★ **Power is one thing**: the lesser of the plants and the wires at the peak hour, `CityNeeds`' row. Services read the
  month's average.
- ★ **The People page's homes card is the HOMES row's**: its colour is who has no home or an overcrowded one, its chip
  "short of doors", "overcrowded", "everybody housed", "a door each"; sharing and doubling up stay in its line.
- ★ **Which circle a page lights**: the Build categories, Services' Health/Education/Safety, Infrastructure's Roads and
  Freight, the People page (Jobs), the land office (Land), the food policy (Food). Build › Utilities lights Power or
  Water by the ring it is on. Services › Utilities lights none: it is both.
- ★ **The lit row** is a raised ground and a 2 px accent bar at its left, the rail's own mark; in the gutter too.
- ★ **Cards clear of the bar** (`MapView`, outside the brief's files): the bar stands over the map, and the hover's card
  went under it at the picture's right. One width, read by the three placements.
- ★ **The ring's line says "short" once**: "short by 1.2k seats", where it was "served, short · short by 1.2k seats".
- ★ **A school the city does not need yet** has a dash and no arc: "not needed yet · 47 would come and be hired". It was
  "0%", an empty ring, over "served".

**Left, with the reason.** Alerts' red still comes from the list's level (`Need.level()`), so the road alert at 104–111%
served is red beside an amber "tight" circle: the alerts' steps are UX3's (queued: UX17). Infrastructure's curves keep their bands
(UX9 is that page's). UX5's `ui/MapCards` takes `f.width()` for its card's room; whichever of the two ships second makes
that `cardsWidth()`.

## 3. Each place whose word or colour changed, from what to what

| place | was | is |
|---|---|---|
| Build's rings, all | "served, short · short by 7 children" | "short by 7 children" |
| Build › Utilities | "served, short · 3.2 MW short" | "short by 3.2 MW" |
| the same, the wires' ring | no colour (unjudged) | the power's lines |
| Build and Services, a ring at 100–111% of the road's need | red, "served, tight" | amber, "served, tight" |
| the same at 95–99.9% | an arc that looks whole | at most 95% of it drawn |
| Build › Infrastructure, highways | its share held to 100%, "served" | "—" while none is wanted, else its share |
| Build › Education, a school off the list | "0%", "served · 47 would come" | "—", "not needed yet · 47 would come and be hired" |
| Services › Health and Build › Healthcare, death care | the ring of the dead in the plots' colour; Build's, deaths over them and the waiting (50% where nobody was dealt with) | the ring and the colour of one need, the dead's (the card's own "0% dealt with") or the plots' |
| Build › Healthcare, a care its fee turns people away from | the places over the people (150%, "everyone has a place") | who is treated (50%), "short by 50 people, 50 priced out"; the order bar the same |
| Build › Safety, police | full green ring, "71 officers short of full cover" | full green ring, "in hand · 71 more officers for full cover" |
| Build › Safety, cells | the cells over the caught at full sentences | the caught who were held, of the caught |
| Build's overview, a tile | the first row on NEEDS YOU | the least met of the worst verdict (its page opens there) |
| Services' dots | the worst by colour, first of equals | the same need the tile and the circle show |
| Services › Health, LEAST SERVED and the care rings | the month's coverage, held to 100%; "served, short · …" | the row's own share (388%); "short · …" |
| Services › Education, the stage rings | 100%, clamped | 229%, 235%, 303%, as Build's |
| Services › Education, a school off the list | "0%" | "—" |
| Services › Utilities, POWER | the month's average: "320% served, enough · a brownout", green | "5%", "short at the peak hour by the wires · a brownout", red |
| the same, its line | "spare 338 MW now" | "short 202 MW at the peak hour by the wires" |
| the same, WATER and ROADS | read again from the utilities | the rows' (same figures; the water's tick names the water's line, it named the power's) |
| Infrastructure, SERVED | "served, short: …" | "short: …" |
| People, the homes card | red "short of doors"/"doubled up", amber "flatsharing" | the HOMES row's colour; "short of doors", "overcrowded", "everybody housed", "a door each" |
| the same, its strip | HOMES SHORT, red, where everybody is housed by sharing | DOORS SHARED, the people's light blue |
| People, GOING SHORT | amber over 1%, red over 10% | 4% and 20%, the FOOD row's |
| the dashboard (drawn in no window since UX3) | OUT OF WORK 12%/20%; power, water, care on the old lines | the People page's lines; the rows' |

## 4. What the checks showed

`./batch-check.sh --fast` on the pushed commit: see the ship file. Each harness alone on this PC, on the merge of 0.9.233:

- NeedsBarCheck: green. FrameCheck: green, 170 lines (one run red on "W held on the map pans it" while another
  window held the focus; green on the rerun, and main's is green).
- UiSteadyCheck: 398 lines, one red, main's known one (055-government-revenue, "Capital gains: assessed …", UX10's); every
  page with the bar on show keeps its nodes and its place over an unchanged redraw and over a month, at both windows.
- KeptCheck: 3,774 assertions green and two red, neither the batch's: "Policy's Taxes › Profit page: a policyRow was
  found" is main's (HT1-H, `known-reds.txt`), and "soft-only renderer images have zero GC retention age" is my launch,
  without the suite's `-XX:SoftRefLRUPolicyMSPerMB=0`.
- AlertsCheck: green, 0.9.234 merged. Its section 9 asked that every `CityNeeds.Kind` have an alert; the sidebar's own two are
  on no list (`Kind.listed()`), so it asserts that of them and the old of the rest, and NeedsBarCheck that `measure()` holds neither.
- BuildCardCheck (section 10 restated: red only under 100%, "served" never under it), ReadPathCheck, BuildAdviceCheck,
  BuildMenuCheck, HungerCheck, PowerWiresCheck: green.
- **Mutations** (scratch classes, each alone): ten, all red in NeedsBarCheck: "served" said under a short ring (23 lines), red from 100%
  (5), no gap in a ring at 95.5% (19), Build's rings off the row's verdict (4), the cards as wide as the map (3), Utilities
  lighting Power on the water ring (2), three rows drawn lit (23), a row made anew at each draw (5), a click that opens
  nothing (9), the figure's face lost (3).

## 5. The figures' trace

LongPlaytest, 2,405 months, `-Dplaytest.trace`, this branch's classes: all passed, and the eight md5s are main's
(`trace-main`, 0.9.230; KT2, HBS1, UX3, KTO1, CRL1 and SW1 each say theirs does not move):

    b17dc762fee390f0a29891d7594ebb5d t-bank      666ae162b6ecb1cbfb5b7eecca2b903e t-house
    e7d8202f1966da022dc94abd5466c7fd t-bonds     c9d7ad5b039023e74215c6aca4edbd3f t-labour
    85e65a1f353fea983a8471301c1d2bbe t-borrow    e599abf6dfdaba032904fb9a5f5aa453 t-month
    6f749e8b13e286303b690bdde7cdd00a t-build     8b933a09640ba7e95ac99d85e5028ebf t-pop

## 6. The pictures

`ui.PagePictures`, the old city (slot 1, a scratch copy), main 0.9.233 against this branch at 1,920 × 1,040, and main
0.9.231 against it at 1,536 × 864; the playtest city of month 2,406, main 0.9.230 against it.

- **Every wide page** (103 pictures) moves in the 44 px gutter at the window's right alone, where the circles stand;
  left of it 0 pixels differ.
- **Moved left of the gutter, each with its reason**: the city, the city with an alert and with the alerts' list, the
  map (the bar itself, over the map); Build's overview (tiles), Utilities, Infrastructure, Healthcare, Education,
  Safety (the rings' lines; Healthcare opens on Senior care 90%, the least met, not General care 388%); People (the care
  rings' words, the homes card, GOING SHORT); Services › Health's six, Education's overview, Utilities' two;
  Infrastructure's four (SERVED). Section 3 says what each reads now.
- **Not this branch's**: the sector pages and Rankings differ between two runs of main; the finance, bank, trade and
  policy pages that differ in the playtest set are the real pointer's hover (seen on 063).
- **Seen at both widths**: the bar is clear of the zoom buttons, the alert row, the map's key and the land office's
  head; with the alerts' panel open the whole bar stands at the right; at 1,536 the eleven rows end at
  half the window's height, far above the zoom buttons (taken again on the final classes: the city, Build's overview, the
  land office, where the Land circle is lit in the gutter). In the playtest city (187,045 people): Schools "none", red, where it was one red dot; Health "1% · short";
  Safety "2.4× Canada"; Streets "39% · short", the highways; Freight "0% · short"; Food "89% hungry"; Jobs "10.0% idle",
  amber; Power "5% · short" beside Services › Utilities' 5%. That page's POWER card takes two lines for its words there,
  and the page sits 13 px lower.

## 7. The review (REV-UX4, Codex, at a681b8de5) and its mends

1. **P1, the dead.** The DEAD row's pair was a month's deaths over them and the waiting (main's ring did the same:
   1 − waiting/(died + waiting)), so ten dead with nowhere to go read 50% beside the card's "0% dealt with". It is
   `Healthcare.getDeathCareRatio()`'s own two now: buried and cremated, of them and the waiting. NeedsBarCheck's
   fixture is nothing dealt with at nothing met, and section 9 causes it: ten die, no plot, no oven: 0% everywhere.
2. **P1, the priced out.** The care row's share let spare beds stand in for the people the fee turned away: 200 places,
   100 people, 50 priced out read 150%, green, and the month applies 50%. `CityNeeds.treats()`: while the fee turns away
   a person or more, places serve no more than the people who can pay; with nobody turned away they read as they were,
   past 100% too. Build's rings, tiles, "now" and "after" (`BuildAdvice.served()`), Services' rings and LEAST SERVED and
   the sidebar read it, and the row and the ring say how many are priced out. ★ The list is as Jerus's A20 has it
   (`careCover()`: a city with room and a dear fee is not told to build), so such a ring is red off NEEDS YOU's list.
   Services' pages read the month's coverage until UX4, which was right there; Build's read 150% on main.
3. **P1, death care's row.** `BuildAdvice.rowOf()` is what a measure's ring shows, by `least()` as the sidebar and the
   tile; `needFor()`, the advice's and the auto-builder's, is untouched. A full cemetery with the dead waiting is "0 mo"
   on the sidebar, the tile, the page a click opens and Services' card.
4. **P2, the hover's card** is clamped left of the bar from the strip at its right too; the check points there.
5. **P2, the keyboard: left.** The strip's figures and the alert row's marks are reached by Tab no more than these
   (`AlertRow` and `Frame` have mouse handlers alone, and nothing in `ui/` gives a mark the focus), so a focus ring on
   one of the frame's bars alone would be a fourth habit; a batch that gives the frame the keyboard should give it all.

Main (2006d58fe, GB7) and `batch/KT3` (72c251ea3) merged: the two conflict in the generated docs alone.

**Checks on the mends**, each alone on this PC (the box was the ensemble's): NeedsBarCheck (nine sections), BuildCardCheck,
BuildAdviceCheck, AlertsCheck, ChildcareCheck, ReadPathCheck, HealthCheck, AutoBuildCheck, FrameCheck: green.
BuildCardCheck was red once: its ring line asked that a care's ring be its places over its people and the same as
`BuildAdvice.cover()`, in a town with people priced out beside spare places, which is finding 2's fault itself. It asks
`treats()`'s share of a care now and `cover()` of the places, as it was: `cover()` is what EssentialWorksCheck holds a
building's good by, and it is untouched. The order bar under Build's rings drew `cover()`; it draws the share its words say.
**Mutations**, five, all red in NeedsBarCheck: the dead's pair as it was (1 assertion), `treats()` the places (9: each care's
row, its rings and the sidebar's), `shown()` by `needFor()` (1), the ring's words by `needFor()` (1), the hover's card left
in the strip (1 at each window).
**The trace** again on the mended model classes, 2,405 months: all passed, the eight md5s are section 5's.
**The pictures** again: the old city's healthcare page and Services › Health's six have nobody priced out, and move in no
pixel left of the gutter (there the map's own pan); the city's one difference is the real pointer's hover card.
Taken with half of each care's people priced out and ten dead with nobody dealt with (set on the scratch copy; slot 1 and
the playtest city price nobody out): Build › Healthcare reads General care 50% red "short by 944 people, 944 priced out",
Childcare 48%, Senior care 45% "short by 51 seniors, 42 priced out", Death care 0% "10 unburied", the page opened on it;
Services › Health's four rings read 50%, 48%, 45%, 0% in the same colours. Every line stands whole in its card.

Main 0.9.236 (ASH4-A, 149f4ad1a) merged after: the generated docs and one line of `AllChecks`' list conflicted; `--fast`
clean on it, and `./batch-check.sh` NeedsBarCheck, BuildCardCheck, BuildAdviceCheck, AlertsCheck, FrameCheck, UiSteadyCheck:
known red only (UiSteadyCheck's 055, `gate.txt`). The trace was taken on 0.9.235, whose eight md5s these are; nothing of
ASH4-A's meets a class of this batch.

**The second look** (REV-UX4 at 90a16d680: the four mends and KT3's merge sound; one P1, in a check). BuildCardCheck's row
colour asked that no row off the list be red, so it refused finding 2's own mend. `inItsColour()` is the law restated: a care
its fee turns people away from is judged by who is treated, on the same lines, and is never better than the list; every other
kind's constraint is as it was, and so is cover() over the places. Its fixture: 200 places, 100 people, 50 priced out; and in
the town each care with half its people unable to pay (General care 3,018 places for 2,107, 1,075 priced out: 49.0%, level 0
on the list, red). Two mutations red there: the old law (1 assertion), `treats()` the places (2).

**UX8 merged** (33d1b5bfc, with FAR1 and KT4; 0.9.236 under it), to follow its gate. Outside the generated docs one hunk
conflicted, `BuildCard.investors()`: KT3's forecast in hand and UX8's `Formats.read()` of the investors' word, both kept. None
of this batch's words writes money: the sidebar's figures are shares, people, months and km², and Crime's "2.4× Canada" is
Build's ring's own. Slot 1 again at 1,920: the city with the bar, Build's overview and Utilities, People, Services'
utilities: the figures are UX8's, the bar and every ring as before. On the merge, `--fast` clean; NeedsBarCheck, BuildCardCheck, BuildAdviceCheck,
AlertsCheck, FrameCheck, ReadPathCheck, FormatsCheck, MoneyWordsCheck, MoneySignCheck, CurrencyCheck, UiSteadyCheck: green but
UiSteadyCheck's known 055; KeptCheck: to its section 103, red on the known policyRow and on
UX8's own two (the loss word, `scheduleRow`'s reflective signature), which its dry run met and UX8 mends. KT3's, UX8's, FAR1's
and KT4's changelog blocks are under this batch's in the ship file (the orchestrator, 17:14: they ship inside it); none queues.

Main 0.9.237 (FC3, 0f89da9c0) merged: the generated docs alone conflicted, `--fast` clean; BuildCardCheck, NeedsBarCheck,
BuildAdviceCheck, ForeignCrewsCheck, AlertsCheck and FormatsCheck green on it. UX8's mend (e892e4c0c: KeptCheck whole on its
tree, main's policyRow alone red) and main's records (5514bd914) merged after it; `--fast` clean.

### The dry run (221cec061 on main 5514bd914, pick ALL, the box)

`/home/jerus/cbs/runs/cbs-gate-UX4-q4EdEsS4`, the suite 2,035 s: every red named but one, KeptCheck's `fixture: Term 20
callable sold through the model, its proceeds fund the treasury and its buyers owe the settle` (`sellPiece()`, the Finances
section's second city). Run again on the box with the two sides printed (the print reverted, nothing committed):

| | before | after | change less `paid` |
|---|---|---|---|
| the treasury (thousands) | 2.5953459787501007E11 | 8.586202286916831E11 | 1.220703125E-4 |
| the piece's settle due | 0.0 | 5.99085630816673E11 | 0.0 |

`paid` 5.99085630816673E11, the face 6.0E11 all unsettled, one sale more (32 to 33), sold by auction. The miss is one ulp of
the new balance (2^-13); the bound is `Math.max(1e-9, 2 ulp)` of the balance BEFORE the sale, 6.103515625E-5, and the sale takes
the treasury across two binades. `MoneyAudit.tolerance(8.586E11)` is 0.859, 7,000 times the miss. So it is the check's rounding
and no money: main's row of 2026-11-26 is the same signature on Term 10, and FC3 moved the city that finds it (green on UX8's
run on 0.9.236). Named in the ship file to HT1-H on the orchestrator's word (19:14), the code unchanged since the run; the
check is mended by scaling its bound to the larger balance. The kept
run judged again with it: exit 3, known reds only (21 harnesses).

## 8. For the manual

- A sidebar at the right of the map holds the city's eleven needs; a circle's ring is how far the need is met, a full
  ring is met. Point for the figure, click for the page. On a wide page only the circles stay.
- Build, Services and the sidebar read one verdict. "Served" is said only of a need wholly met; "tight" is met with
  little to spare, amber; red only under 100%.
- Power's figure everywhere is the peak hour's, the lesser of the plants and the wires.
- People: GOING SHORT is amber from 4% and red from 20%; the homes card follows NEEDS YOU (sharing is housed).
