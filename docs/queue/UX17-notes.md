# UX17, EIF1, EDL1: the alert row from one verdict, the first month's cards, the map's lit checks

The queue's rows UX17, EIF1 and EDL1 are done here and come out with it. Cut from 47a920150 (0.9.246), merged with 3f045f47b
(0.9.247), 73ec4f53b (0.9.248), 62a04e49b (0.9.249; `MapHooksCheck` keeps UX7's 14 before this batch's 15 to 17) and 222cb4ea1 (0.9.250). One commit a row. Interface, words and checks; the model's rules, saves and dials are as they were (one pure method
added: `Unemployment.insuredCapAt()`, the arithmetic `advanceMonth()` had, which it now calls).

## 1. UX17: what one verdict is, and what reads it

**The brief's account, against the source.** It holds. `Alerts.Books.row()` was red by `Need.level() >= 2`, the list's own level; the
sidebar's circle, Build's ring and the page's row are coloured by `Need.met()` (`verdictLevel()`). A road's list is red under its red
line, which stands above 100% served, so at 104 to 111% the mark was red, "The streets are tight", beside an amber "tight" circle:
reproduced by `AlertsCheck` 13 on main (104, 108, 110, 111%). And the same two figures part in other places, which the section found
red on main too (25 assertions):

| on main | months of the default city (581 samples to month 1,895) |
|---|---|
| STREETS: a red mark over an amber verdict | 4 |
| STREETS, POWER: an amber mark over a red verdict, with a building on site | 5, 6 |
| GENERAL CARE: a red verdict and no mark at all (listed only past `Inbox.GENERAL_SAID`) | 26 |
| SENIOR CARE: a red verdict and no mark | 2 |
| CRIME: struck red, a station on site, the circle amber (eased with the list) | 1 |
| POWER: the month left load unserved, the circle at the peak hour's share alone | 434, the list red in every one: none parts there |
| OUT OF WORK: the Jobs circle red past 12%, its mark amber always | none (the city stays under 12%); `AlertsCheck` 13's fixture |

★ **One verdict is `Need.met()`**: the figure against its own lines, where the share served is under 100% red, from 100% amber
("tight") at the worst. `verdictLevel()` is its level. The alert's red (`Alerts.red()`), the row's order and its "+N", the card, the
card's chart, the sidebar's circle, Build's ring, the need's page, its figures and its dots all read it. `Need.level()` keeps what it
was for: what NEEDS YOU lists, the order it lists it in, and what the builders ask (`AutoBuilder`, `BuildAdvice.needFor`): nothing in
the model reads `met()`, so nothing in the model moved.

★ **Three colours one place drew and the others did not are now the verdict's own**, each amber or red everywhere or nowhere:

1. *A building on site changes no colour.* `onTheWay()` eases the LIST from red to amber (0.7.20). A served row's ring kept its red
   since 0.7.41; a flag's and a stock's (HOMES, PLOTS, DEAD, CRIME, CELLS) was eased with the list, and the Services page's was not. The
   verdict is of the figure as struck (`Need.struck`): a police station on site is no less crime.
2. *Crime above Canada's rate and one caught person not held* are amber before the list names them (`crimeLevel()`, `notHeldLevel()`,
   the Services page's own since UX9): the sidebar's circle read "in hand" under an amber page.
3. *Power's share* is the smaller of the peak hour's and the share of the month's load the dispatch delivered (`powerDelivered()`, the
   page's own since UX9; the row carries it as `Need.delivered`). At 96% delivered and 300% at the peak hour the circle and the mark were
   green and none while the page was red. The reading says which: "96% of the month's load delivered · ...".

**What is open, its steps, its return.**

- ★ *Open* is still the list's line (and the inbox's, for general care), and besides it wherever the verdict is red: no alert Jerus
  asked for is lost (`open(n)` = listed or red), and no red circle is without its mark. UX3's 38 kinds are measured as they
  were, and each one's condition to open is main's or wider (the bank's title alone is mended); `AlertsCheck` 1 to 12 stand as they were.
- ★ *The steps* (where a mark put away comes back worse) stay the figure's: the list's two lines, then 100, 75, 50, 25 and 10% served.
  They are levels of a figure, not colours, and Jerus's, so they stand. One is moved by a hair: 100% is crossed **under** 100% and not
  at it (`below()`: `Math.nextDown(1)`), where the verdict turns red, so the mark's return and its red are one line. At 100% exactly the
  circle is amber "tight", and the step was crossed.
- ★ *The return* has no margin of its own (no hysteresis). The mark has to be the circle's colour at every redraw, and a margin on one
  of them is the two disagreeing again. A mark goes down the month its figure is off its line. What holds a figure that sits on its line
  is what held it: up again within `SAME_MONTHS` (3) it is the same episode, no news, and put away it stays put away; and one put away comes back only past the
  step it was put away at, or when it turns red and was not red then, or after twelve months. A site that opens is no worsening: the verdict was not eased while it was building, so
  nothing "turns red" in the month it is done (on main it came back then, red again at an unmoved figure: "stays away when it has
  opened", seven kinds red).

★ **Out of work** is red past 12% (`CityNeeds.joblessLevel()`), as the Jobs circle is; its line, 7% (`JOBLESS_HIGH`), is as it was. ★ **The bank's** row and
the rows with no share (land, sick, trust, hunger) have no `met()` share and keep their level; the bank's "There is no bank" is said while
there is none, with a first bank on site too (it read "The bank has lent all it can, 0% of what it can fund is lent"). ★ **Freight** has a
circle and no alert kind: none is added.

**Colours, sounds, count.** The mark's colour, its place in the row and the "+N" read `Reading.bad()`, which is the verdict. There is no
sound in the game (no audio class in the tree) and no chip with a count since UX3: there is nothing else to follow.

### Places that drew their own threshold and no longer do

| place | drew | reads |
|---|---|---|
| `Alerts`, every served kind, care, crime, out of work, land, bank | `level() >= 2` (out of work: never red) | `red(n)` = `verdictLevel()` |
| `CityNeeds.met()`: HOMES, PLOTS, DEAD, CRIME, CELLS | the list's eased level | the level the figure was struck at |
| `CityNeeds.served()`: POWER | the peak hour alone | the smaller of it and the month's |
| the sidebar's circles for HOMES, DEAD, CRIME, CELLS ("in hand", "all housed") | `level() == 0` | `met().level() == 0` |
| `Inbox` (crime, not held) | 1.5, 1 | `CRIME_RED`, `CELLS_YELLOW`: the same numbers, one place |
| `ui/ServicesScreen.areaLevel()` (a system's dot) | the rows and two page-only readings | the rows' verdicts; `areaNotListed()` is gone |
| `ui/ServicesScreen` Safety's figures, crime and cells, four places | `crimeLevel()`, `notHeldLevel()` | `verdictOf(all, kind)` |
| `ui/ServicesScreen.powerStory()` | its own minimum | the row's `met()` |
| `ui/ServicesScreen.ladderTable()` (the narrowest stage) | amber whatever it served | its own verdict while it is short |
| `ui/InfrastructureScreen`: "trucks short", the share of haulage | amber always | the Freight circle's verdict, amber at least (`haulageShort()`) |
| `ui/LandScreen`: WAITING ON GROUND, the alarm's line, the row and the card | red always | the ground's verdict, amber at least (`waitingTone()`) |
| `ui/LandScreen`: GROUND FREE, groundFullTone's `none` | `level()` | `verdictLevel()` (the same for land, which has no site to ease it) |

### Places left, with the reason

NO HOME's cell and tile, `groundFullTone`, `deathCareFilling` and the ladder's event are figures of their own with no needs row (a count,
a forecast, a dated change); the wide ladder page's stages are a comparison between stages; the road's status words are the traffic's
(free, busy, jammed), not the served share's; the sick statement is a rate. LAND's landlock half is a notice with no figure.
`SummaryScreen` draws no page. `BuildScreen`'s own notes (682, 737, 818, 1590, 3297, 4230, 4555) and `ConstructionScreen`'s are a
building's or a site's, not a need's. `SectorScreen`'s are SFP1's area, `BuildAdvice.clear` AP12's. Finances, Government, Policy, Bank
and Trade colour money kinds, which have no `met()`.

## 2. EIF1: before a city's first month

**On main** (the brief's account holds, and it reaches further): at month 1 the wage bill is $0, nobody lives here, no senior, nobody on EI,
and `Unemployment.getInsuredCap()` is 0, for it is struck by `advanceMonth()`. So the EI benefit's card read "up to the insured maximum of
$0 a month"; the contribution's, the EI premium's and the pension's read "Against last month's payroll" ($0) and "Against today's number
of seniors" (none), "Covered 100%" of nothing; and the health premium's the same on the Policy tab. Month 2 has a cap ($174; $42 in a 1900
city) and still no wage; the first payroll is month 3's.

- ★ **The insured maximum** shown is the month's own, and while none has been struck what today's unskilled wage makes it, from the model's
  own arithmetic (`Unemployment.insuredCapAt()`, which `advanceMonth()` now calls): "$149 a month at today's unskilled wage" ($35 in 1900).
  The words say so because the wage moves in the month: the first cap struck is about 17% above it ($174; $42 in 1900). No figure is
  forecast.
- ★ **A payroll that does not exist is said**: "No wage is paid here yet, so there is no payroll to count these on." for the contribution,
  the EI premium and the health premium; "No senior lives here yet, so there is no pension to pay." for the pension; "Nobody is on EI, so
  there is nothing to pay." for the benefit; "Covered" is "no pension paid" where none is. Each turns to the month's words in the month
  that strikes its figure. Both the opening policies and the Policy tab draw the same cards, so the words are one.
- The cover card on the Policy tab reads "Insured to, at today's unskilled wage" until the first month.
- "Covered" with no pension paid: its words say "no pension paid" and its two bars stand empty (they were drawn full, to the model's
  whole share of nothing: seen in the pictures and mended; `OpeningBench.covered()` reads the figures the bars are drawn to).

`OpeningPoliciesCheck` 8 (both foundings, popup, Policy tab, Health, six months): 46 red on main, none here.

★ **The harness's own heap.** Section 8's two more windows took `OpeningPoliciesCheck` to its 2 GB: a closed stage is kept by its
`AnimationTimer`s, so fourteen windows with their tiles were alive (1.4 GB of pixels) and the software renderer's effect buffer was
null, and the JavaFX thread waited for it. `OpeningBench.close()` now stops the window's timers and lets its screens go: one window is
alive at the last section, 0.5 GB of pixels, the check as it was otherwise.

## 3. EDL1: the map's lit checks

1. **`ui/MapLit`**: a tile in view is counted whole, so the district of a site that reaches over onto it has to be read wherever on the
   tile the view begins; the loop took the districts of the view's own plots and 8 more, so from 9 to 31 plots in, a neighbouring
   district's site was neither counted nor tinted its tile. It reads from the tiles' bounds now. `MapHooksCheck` 15: every site of a coast
   worked (1,685 in 136 districts), twelve views on each of the four sides 20 plots into the tile, and 0.5. **On main 0 of 12 on each of
   the four sides.**
2. **`CityMap.atSeaApart`**: `MapHooksCheck` 16: three platforms and six wells off the coast and at the world's far corner, lit together
   and each kind alone; outlined each on its own plot, or their tiles tinted with none made, indexed once a change of the oil at sea.
   Green on main: the path was right, and unasked.
3. **Section 12's held W**: the bench gives the window the focus, as its peer tells it (`FrameBench.focus()`), so the key is heard on any
   machine, and the sitting followed hears it too; the fixture asks for all three gestures where it let the key go unheard.
4. **The globe's hold**: `MapHooksCheck` 17: a sitting on the ground of a city on Earth, near (the plane) and far out (the globe's
   picture): the wheel, a drag, a key held in each; the log has each view as the plain ground's and the globe's, and followed the ground
   has those views and no other, in their turn, and ends in the last. Green on main.

Found on the way, not mended: in section 15's coast one mine's site stands twice on one box (a 6 x 6 iron site at plots 366135, 372664,
`siteList()` of district 4,-5 has it two times): a model matter, queued below.

## 4. The checks: what each section proves, red on main

| section | proves | on main (47a920150) |
|---|---|---|
| `AlertsCheck` 13, one verdict: the mark, the circle and the row | power, water and the roads served from 300% to 10%: the mark red exactly while the circle and the row are, turning red a step of its figure, crossed under 100% and not at it; streets at 104, 108, 110 and 111% an amber "The streets are tight"; eight kinds red with a building on site (the colleges with a site for each school listed); put away with one on site, it stays away when it has opened; 96% of the month's load delivered at 300% peak: red mark, red circle; general care at 40% off the list: red circle, red mark; out of work past 12%: red; a first bank on site: "There is no bank" | 25 red, and the colleges' fixture added since red there too (A7 is main's line) |
| `NeedsBarCheck` 2b, amber before the list names it; 7 | crime above Canada's and a caught person not held colour the circle by the page's level, "in hand" only at 0; with a building on site a ring's colour, word and figure are the same at every share; POWER's ring is the smaller share and says which | red (by mutation C1-C3, C7, C8 below) |
| `PanelPagesCheck` 7, 8, 9, 10, 13 | the Utilities ring, dot and circle of POWER the row's verdict; Safety's crime and cells the rows' verdicts; the ladder's narrowest stage in its verdict's colour; haulage's share and trucks short the Freight circle's colour, amber and red both caused; the Land alarm red as its circle, amber while it only waits | red (by mutation C3, C4, C6, L1, I1, S1-S4) |
| `OpeningPoliciesCheck` 8, before the first month | both foundings (today's and 1900's), the opening policies and the Policy tab, the cover card and the health premium; then six months with a pension, a contribution and EI set, each card turning to the month's own figure in the month that strikes it | 46 red (main's PolicyScreen, the section's bench) |
| `MapHooksCheck` 15, a neighbouring district's site | 1,685 sites in 136 districts, twelve views a side 20 plots and 0.5 plot into the tile | 4 red: 0 of 12 on each side |
| `MapHooksCheck` 16, what stands on the sea | platforms and wells, lit together and each kind alone, outlined or tinted, indexed once a change | green (the path was right) |
| `MapHooksCheck` 17, the globe's hold | the wheel, a drag and a key held, near and far out; followed, the log's views and no other | green |
| `MapHooksCheck` 12, the held W | the bench holds the focus the window's peer gives it; all three gestures moved | green, and unheard where a window has no focus |

## 5. Red by mutation

Each mutant compiled alone over the branch's classes, and the section that owns it run alone (its method called by a driver on
scratch; `PanelPagesCheck` with `-Dpanel.tabs=` its tab), or the whole harness on the gate box where no section is named (S, K1,
E10). Reds are the FAIL lines.

| id | the mutant | section | red |
|---|---|---|---|
| A1 | `Alerts.red()` reads `level() >= 2` (main's) | AlertsCheck 13 | 20 |
| A2 | 100% stays a step (no `nextDown`) | AlertsCheck 13 | 3 (0 at first: "crossed under 100% and not at it" added) |
| A3 | "There is no bank" only at level 2 (main's) | AlertsCheck 13 | 1 |
| A4 | out of work never red (main's) | AlertsCheck 13 | 1 |
| A5 | general care red by its level | AlertsCheck 13 | 1 |
| A6 | crime red by its level | AlertsCheck 13 | 2 |
| A7 | the colleges' mark red by the list's level | AlertsCheck 13 | 2 (0 at first: the fixture's university and medical school stayed red on the list; a site for each school listed added) |
| A8 | the ground's mark red by its level | AlertsCheck 13 | **0**, equivalent: the ground has no site to ease it, so its level is its verdict |
| A9 | open only where red (the list's line lost) | AlertsCheck 13 | 13 |
| C1 | the verdict at the eased level, not the struck | AlertsCheck 13, NeedsBarCheck 7 | 4, 5 |
| C2 | cells without `notHeldLevel()` | NeedsBarCheck 2b | 3 |
| C3 | crime without `crimeLevel()` | NeedsBarCheck 2b, PanelPagesCheck 8 | 3, 2 |
| C4 | POWER served by the peak hour alone | AlertsCheck 13, NeedsBarCheck 7, PanelPagesCheck 7 | 1, 1, 5 |
| C5 | the reading does not say "of the month's load delivered" | AlertsCheck 13, NeedsBarCheck 7 | 1, 1 |
| C6 | the row never takes what the dispatch delivered | AlertsCheck 13, PanelPagesCheck 7 | 1, 5 |
| C7, C8 | crime's, cells' "in hand" by the list's level | NeedsBarCheck 2b | 3, 3 |
| C9 | a served row's struck level is the eased one | AlertsCheck 13, NeedsBarCheck 7 | 4, 5 |
| S1 | a system's dot from the rows' list levels (`areaLevel()`) | PanelPagesCheck | 2 |
| S2 | the narrowest stage amber whatever it served (main's) | PanelPagesCheck | 2 |
| S3 | Safety's figures by the list's level (`verdictOf()`) | PanelPagesCheck | 3 |
| S4 | the power story without what the month delivered | PanelPagesCheck | 2 |
| L1 | WAITING ON GROUND red always (main's) | PanelPagesCheck, land | 2 |
| I1 | "trucks short" amber always (main's) | PanelPagesCheck, infrastructure | 2 |
| E1 | the insured maximum is the struck cap ($0 before a month) | OpeningPoliciesCheck 8 | 6 |
| E2 | the payroll's words whatever the wage bill | OpeningPoliciesCheck 8 | 16 |
| E3 | the seniors' words with none | OpeningPoliciesCheck 8 | 4 |
| E4 | the claimants' words with none | OpeningPoliciesCheck 8 | 16 |
| E5 | "Covered" with no pension paid | OpeningPoliciesCheck 8 | 4 |
| E6, E7 | the cap and the cover card without "at today's unskilled wage" | OpeningPoliciesCheck 8 | 4, 2 |
| E8 | the health premium "Against this month's payroll" always | OpeningPoliciesCheck 8 | 4 |
| E9 | the month's cap 1% off the rule's arithmetic | OpeningPoliciesCheck 8 | 12 |
| E10 | the Covered bars drawn with no pension paid | OpeningPoliciesCheck | 4 |
| B1-B4 | each of the four bounds from the view's plots (main's) | MapHooksCheck 15 | 1 each (a side each) |
| D1 | a platform a plot east of its jacket | MapHooksCheck 16 | 4 |
| D2, D3 | no wells; a well's plot turned | MapHooksCheck 16 | 13, 10 |
| D4, D5, D6 | the sea's boxes kept across a change of kind or of the oil | MapHooksCheck 16 | 13, 1, 7 |
| D7, D8 | the sea lit only for platforms, only for wells | MapHooksCheck 16 | 6, 6 |
| G1 | the follower takes no globe view from the log | MapHooksCheck 17 | 3 |
| G2 | W A S D move the globe while Follow holds it | MapHooksCheck 17 | 1 |
| G4 | the logged globe view not put on | MapHooksCheck 17 | 3 |
| K1 | W A S D move the plain ground while Follow holds it | MapHooksCheck | 2 |
| G3, G3b | the wheel's guard in a replay off on the globe, or gone | MapHooksCheck 17 | **0**: see below |

**G3 and G3b are not red, and why.** `MapView.replayWheel()`'s first line (UX5's) makes a re-enacted wheel do nothing while Follow holds
the plain ground. Turned off on the globe (G3), or taken out (G3b), section 17 stays green, and so does section 12: Follow puts the
ground back on the log's view wherever it is not on it, each frame (`ReplayMode`, REV-UX5 1, "a wheel's easing ... would else leave the
next click in another view"), and the log has the wheel's own view next, so the easing a re-enacted wheel starts is undone before a
follower's look (`MapBench.followGround()`, every `FOLLOW_LOOK_MS`) can see it. A viewer's own wheel ends Follow
(`ReplayMode.viewerPressed()`). So the line is a belt to the put-back's braces: what a player can see of the hold is driven (G1, G2, G4,
K1), and this one line is named, not asserted.

## 6. The trace of the default city is unmoved

Three ways, each on its own:

1. **`Ux17Survey`** (scratch: the default playtest city, `LongPlaytest.probeCity`, stepped by `probePlay` a look at a time, and at every
   look its population, cash, joblessness, national accounts' balance and hunger written as hex doubles): on 47a920150 against the
   branch on it, all 581 looks to month 1,895 the same to the bit; after the merge, main's 3f045f47b (0.9.247) against the branch on
   it, all 631 looks to month 2,372 the same to the bit.
2. **`LongPlaytest`** (in the pick, on the gate box, 2,400 months audited): main's two findings and no other, in main's months
   ("a building on the map moved", months 1802-1804; "industry stands farther out than the homes", month 2400): `docs/notes/gate.txt`.
3. **By construction**: nothing in the model reads what changed. `Need.met()`, `verdictLevel()`, `struck` and `delivered` are read by
   `Alerts`, `BuildAdvice.shown()` (the rings' reading) and `ui/` alone, and `Alerts`' standings and stories by the row, the inbox's
   letters and the toast: nothing in a month reads either; `Need.level()`, which the builders,
   `BuildAdvice.needFor` and NEEDS YOU read, is as it was. `Unemployment.insuredCapAt()` is the arithmetic `advanceMonth()` had, called
   from it (OpeningPoliciesCheck 8 asserts the month's cap equal to it at every month). `MapLit` and the benches are the interface.

## 7. The checks run

- `./batch-check.sh --fast` on the merge with 0.9.247: compile, maps, Stale (0 firm: one orphaned javadoc of mine in `ServicesScreen`
  found and moved), tree.
- The pick (`tools/pick.sh origin/main HEAD`, 41 of 292 harnesses for the branch's files) with `UiSteadyCheck` and `KeptCheck`, 43, on the gate box
  on the merge with 0.9.248: **known red only**, two harnesses, each line main's in `docs/notes/gate.txt`: `RoadCheck` (2, FS12's) and
  `LongPlaytest` (2, above). `AlertsCheck`, `NeedsBarCheck`, `PanelPagesCheck`, `OpeningPoliciesCheck`, `MapHooksCheck`, `InboxCheck`,
  `BuildCardCheck`, `FrameCheck`, `NewGameCheck`, `PolicyPreviewCheck`, `GovernmentViewCheck`, `UiSteadyCheck`, `KeptCheck` green.
- `OpeningPoliciesCheck` again on the box after the Covered bars (section 8, 16 more lines): green, 356 OK.
- On the merge with 0.9.249 (573f7dd92): `./batch-check.sh --fast` (compile, maps regenerated, Stale 0 firm, tree), and the five
  harnesses that own the rows, whole, on the laptop one at a time (the box held by DM5's gate): `AlertsCheck` (with the colleges'
  fixture), `NeedsBarCheck`, `OpeningPoliciesCheck` (356 OK), `MapHooksCheck` (UX7's 14 and this batch's 15 to 17 together),
  `PanelPagesCheck` (all four tabs): each exit 0, no FAIL line. The pick on it (42 harnesses) did not reach the box before DM5's gate.
- REV-UX17 (Codex, at 9a9460d29): SHIP, no findings.
- On the merge with 0.9.250 (DM5: `DistrictPlan`, `MapCheck`, the map's plan): `--fast` green, and `MapHooksCheck` whole again, green
  (section 15 stands on `MapCheck`'s coast and `DistrictPlan`). MSB1 still stands there: the same 6 x 6 iron site twice in district
  (4, -5)'s `siteList()` (a probe on scratch: 1,685 sites, one twice).
- No conservation, save or Kept check is loosened; no harness's assertion was changed but by adding to it. No ensemble (the interface).

## 8. For the manual

Not this batch's; what a page on the alerts and the opening policies would say now:

- An alert's colour is its need's: red where the sidebar's circle is red, which for a share served is under 100%, amber from 100%
  ("tight") and wherever NEEDS YOU lists it. A building on site does not turn a mark or a circle amber; it is said in the reading.
- An alert is open while NEEDS YOU lists its need, and whenever its circle is red; general care also under 90% served, the inbox's line (as before).
- A mark put away comes back when its figure crosses the next step down (the list's two lines, then 100, 75, 50, 25 and 10% served),
  when it turns red and was not red when it was put away, or after twelve months; up again within three months it is the same alarm.
- Out of work is a red alert past 12% of the workforce, amber past 7%.
- Crime above Canada's rate and anyone caught and not held are amber on the sidebar, the page and the mark before NEEDS YOU names them.
- Power is short where either the peak hour's share or the share of the month's load delivered is under 100%; the reading says which.
- Before the first month the policy cards say that no wage is paid yet (so no payroll), that no senior lives here and that nobody is on
  EI; EI's insured maximum is the one today's unskilled wage makes it, and the first month strikes it on the month's wage.

## 9. The queue's rows

- **UX17, EIF1 and EDL1 are done here**: the orchestrator takes the three rows out (`QUEUE.md` lines of UX17, EIF1 and EDL1; this
  batch's ship file names UX17, and EIF1's and EDL1's are retired by these notes).
- **MSB1** is queued (this batch's ship file): the iron site that stands twice in one district's list, found by section 15.

## 10. Left, and to know

- No sound is played by the game (no audio class in the tree), and the row has had no count chip since UX3: "the alert's sounds and the
  panel's count" have nothing to follow. The Alerts page's "All open · N" counts the open alerts, and opens the same set as before or more.
- `MapHooksCheck` 13 and 14 are UX7's this week: 15, 16 and 17 are at the end and touch neither; where UX7's section 14 lands, the
  numbers stay.
- The two `PagePictures` cities are main's saves: drawn by the branch at month 0 of the load, so the pairs differ in the reading alone.
- `OpeningBench.close()` now stops a closed window's `AnimationTimer`s and empties its scene: a harness that opens many windows keeps one.
  `FrameBench.focus()` and `MapBench.focus()`, `logged()`, `followGround()` and `OpeningBench.says()`, `covered()` and `noPayroll()` are new
  bench readings; nothing shared in `ui/Pieces` or `ui/Frame` was changed.
