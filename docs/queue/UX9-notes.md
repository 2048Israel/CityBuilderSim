# UX9 - People, Services, Infrastructure and the Land office in the panel: the notes

Brief: `docs/queue/UX9.md` (UX1's audit 2, its five worst problems; mockup 1). Built on 0.9.239 and merged up to 0.9.245
(MWT1; bundle B; MKR2, PH1, OX2, AP10; SW2, ARL1, PB1; UX15; EDU2, BKH1) and to `batch/UX10` 3441d8d01, with which it ships (bundle D: this block
and UX10's are one; UX10's ship file is folded in and gone). The interface, and getters on the model; nothing that moves the city moves (no ensemble).

## 1. What was built

- **`Frame.NARROW`** gains `showPopulationInfoMenu`, `showHouseholdMenu`, `showServicesStatsMenu`, `showInfrastructureMenu`,
  `showLandMenu`, `showLandFunding` and `showLandFellShort`: the four tabs open in the 560 px panel beside the map. Each page
  has its two forms in two `Kept` scopes ("panel", "wide") from the same view of the model; the wide form is today's page with
  the brief's items 2 to 6 applied.
- **`ui/PanelPieces`** (new): the one drawing of a panel page: the tabs, the figures in one row, a card as a row (ring, line,
  bar, "Build for it ›"), a table as a line and "Open wide", one line for a page with nothing built, the widths.
- **Health**: the care cards as rows with UX4's ring; the sick rate's walk; **the causes of death are those of the era**
  (`CausesOfDeath.canKill(month)`, `belonging()`); the books whole.
- **Education**: the stages as rows, the gauges share bars, the four professions, the books whole.
- **Utilities and Safety**: POWER, WATER, UNSERVED and what the plants earn in the first row (the Roads dot is gone from
  Services; Streets is Infrastructure's); the power's month; crime, police, prisons; the books whole, a $0 bill explained.
- **Infrastructure**: Roads, Transit, Freight, Ports and a fifth page, **Books**, with the upkeep of the roads and the lines in it.
- **People**: seven figures (ORPHANS and NO HOME among them, GOING SHORT with the hunger in its note), the pyramid, the month,
  why people come, the care rings (Services' own), the households a row a shape, the jobs.
- **Household money**: five figures (WITHOUT ENOUGH new), the verdict in one sentence, the tiers, the retired and the others as
  rows, a household's books as a card, the city's month as a statement, put by, debt.
- **The Land office**: the figures, the pay toggle with its line, the four sides as tabs, the offers as rows with one pill (Buy,
  or "Fund it ›" outlined with "short $x"), the best N with a real stepper, the ground bar, the strip's other figures, the worth
  cards (near-empty ones a line), the landmasses, the details. No map of its own in the panel: the real one stands beside it, a
  click on an offer on it picks the row, the row under the pointer lights the offer, "Pick on the map ›" lays the buying tools
  out (Expand). The funding page and the fell-short page have panel forms.
- **`PanelPagesCheck`** (new, 14 sections, in `AllChecks`) on **`ui/PanelBench`** (new).

Getters added to the model, each with its sentence: `CausesOfDeath` (`KILLED`, `canKill`, `hasKilled`, `belonging`, `killers`),
`CityNeeds` (`CRIME_BENCHMARK`, `crimeLevel`, `notHeldLevel`, `powerDelivered`), `BuildingManager.getFoundingOfficers()`,
`EconomyManager` (`getRoadUpkeep`, `getPortUpkeep`, `getInfrastructureNet`), `FreightView.Berth` (`full`, `inUse`,
`listed`), `FreightView.PortsPage` (`listed`, `inUse`, `onSite`) and `FreightView.inPlay(Game)`.

## 2. The brief's items, as main had them (0.9.239; the pictures "before")

| item | on main | now |
|---|---|---|
| 1 | every page 1,040 to 1,700 px wide over a dimmed map | the panel, the map beside it |
| 2 | "Nobody feeds the orphans" a red box 1,470 px down; "87.9% ate less than a basket" in body text; "no school stands" under three empty tracks | ORPHANS and GOING SHORT in People's first row (the food alert is Alerts' own); the sentence is Household money's first line; Education's first line and figure |
| 3 | Health's, Education's, Utilities' and Safety's books one chart and "details"; Prisons, Transit, Ports charts of zeros | the statements open; one line |
| 4 | "Build for it", "Build", "Build more" and unlabelled pills; five ring drawings; Roads a Utilities dot; the roads' upkeep in no book of Infrastructure's | `buildFor`; UX4's ring; `getRoadUpkeep()` in Books |
| 5 | The officers on shift 437 (the month's) in the figures and 438 (today's staffing) on the card beside it; Roads' "61% flow" over a curve marked 59%, with highways standing and not a word why; Health's "served" beside "short by" of another figure; Death care's full ground green; berths full in body ink; "$0" police and power with staff on shift | one figure each (the ring's share), `groundFull()` red, full berths WARN, both explained in a line; the officers and the cells are the month's everywhere (`policeFigures`, `cellFigures`), as the cover and the prisoners are; with a highway the Roads page says the curve is the streets' and FLOW every trip's |
| 6 | 8 px cells (Freight's 30 rows, Household money's grid), causes of death of 2000 in 1900, the pyramid's and the mosaic's cut labels | 10 px and over on every panel page, Freight's table with its heading, the era's causes |
| F1 | UiSteadyCheck `-services-`, `-infrastructure-` listed red | mended by **UX2** already (the frame's own, `UX2-notes`); both green here, the rows retire with this batch |

## 3. Calls (★ a design choice of mine, the brief silent on it)

- ★ **No new alert kind for the orphans**: the alert row is UX3's, nothing the city can build answers them (a voucher does: the
  tooltip says so), and FOOD already alerts. Orphans and hunger stand in People's first row.
- ★ **LIVING HERE is never red**; a falling city is the note's business.
- ★ **A cause of death shows** if it killed in the last twelve months or can kill now. Crematoria with no staffed oven: one line.
- ★ **"No school stands"** is no seat for any course; a course nobody would come to says so first and has no build button.
- ★ **With no cell open the wide Household money shows the most common household's books** (`commonCell`); the panel's card has
  "× close".
- ★ **The verdict's** `left()` is after the baskets they could get, so it is worded "have money left after shopping; N other
  kinds go hungry, M live on savings".
- ★ **A $0 step** of the wide waterfall is dropped (`|dollars| < .5`); the panel names the zero lines once.
- ★ **`TILE_MIN` 56 to 64, `TILE_TALL` 62 to 66**: no wide mosaic label is cut.
- ★ **No depot**: a one-line card on Freight. ★ **Debt filters** are two toggles and two captioned chip strips.
- ★ **The cheapest dry ground** of a side (and of the first row) is by the price of a dry km², the figure beside it; main chose it
  by the price of the whole ground and then showed the dry price.
- ★ **The land office's best N**: one bordered stepper in both forms, with ±10 from ten on. Its bar is numbered only when every
  number fits; the shares in words add to 100% (largest remainder).
- ★ **The wide land rows** are 32 px (28) with "short $x" under a price the city cannot pay; `ROW_DEPOSIT_CHARS` 20 to 17.
- ★ **A pick's tint** is drawn on the ground while the office is shown or its tools are out, and no longer under other pages.
- ★ **The officers on shift are the month's** (`Crime.getOfficers()`, which the cover is struck on), today's staffing only before the
  first month; the cells the same.
- ★ **The Roads curve stays the streets'** with a highway standing, its point on its line (a dot at every trip's flow would hang off
  the curve), and a line under it names both figures where they round apart.
- ★ **The fell-short page stays** as a month lands (above): main's went to the office.
- ★ **The panel gives no foot to the toasts** (`ToastRoom.beside()`): they stand over the map, and the page shrank by 49 px and
  moved up to 5 px as one came. UX10's pages have it too.

Left: the wide pages' shared `limitCell` and `statementNote` type (9 px) is the Statements' own (UX6/7's); the power card of
Utilities › Books is two bars of zero while the founding grid runs free, with the line that says why.

## 4. The slices, and what the review changed

Ten slices, one at a time, each reviewed by its diff, its harness run again by me and its pictures looked at; five hit their
turn limit (A3, B1, C1a, C2a and D2) and were finished here.

- **A0** (mine): `PanelPieces`, `PanelBench`, `PanelPagesCheck` 1 to 4, the frame.
- **A1 Health**: "short by N" came from another figure than the ring; now the ring's. **A2 Education**. **A3 Utilities, Safety**:
  finished here. **B1 Infrastructure**: finished; **B2 Freight, Ports**: `inPlay`'s javadoc.
- **C1a People**: GOING SHORT's two figures merged with main's `goingShortFigure` at the 0.9.241 merge. **C1b**: grammar ("1
  flatshare"), a door drawn twice. **C2a, C2b Household money**.
- **D1 Land office**: an inner block left in the wide form, an indent, shares of 101% (D2). **D2**: the stepper over nothing
  listed is one line now; FrameCheck's fixtures (mine); the toast's foot (mine).

## 5. Checks

`PanelPagesCheck` (14 sections: every page of the four tabs, panel and wide, in the young town in both windows, and for the fit in
the 1900 city and in a city of millions): all OK. What each section proves is in its header; the orphans' section causes them (teens past what the town's families hold), the prison, the full cemetery and the
short treasury are caused too.

FrameCheck: sections 3, 6 and 13 take People's or the Land office's narrow form away for what is the wide sheet's and give it
back; section 8 drives Services' own panel; section 6 also asks Esc from the map's tools back to the office in the panel, the map on
the ground; section 13 ends with a toast beside the panel, which leaves its page, place and window as they were.

KeptCheck: sections 25 to 27's folds of the books pages are gone with the folds; a page with nothing built (the ladder with no seat,
prisons with none) has no fold, by the model's own word; `cityInThePanel` (new) draws the seven pages in the panel month after month,
reshaped, wide and back, each redraw equal to a page built new.

**On the merge with 0.9.245** (EDU2's founding schools, BKH1): by hand only Education. A city with its founding schools alone bills tuition
and spends nothing, so three words were no longer true and are by what was spent now: "0% back in tuition" (the figure and the Books'
bottom line) and, with nothing billed yet, "Nothing is spent on the schools yet: advance a month". `ServicesScreen.foundingSeats()` is the
one sum `educationNotRunYet()` and they read. PanelPagesCheck 6 asks the founding schools alone first, then takes them and whoever is in
class away (the save from before both) for the city with no school: its fixture, where retiring the city's own schools was enough before EDU2.

**The dry run of 978c966ea** on 0.9.245's main (0b0ed123e): the whole suite in 2539 s on the gate box, known reds only, exit 0
(`cbs-gate-UX9-uVp57cC5`).

**The first dry run** (on the merge with 0.9.245, the whole suite) had one red, KeptCheck 84, and it was this batch's: the rows of WHO GOES SHORT in
the panel are a line each while every kind got one share and a bar each when the shares part, and both shapes were drawn under one kept key, so
a month that changed the shape left the row the other's alignment. A key a shape now, and the same for the schools' rows (built, not built) and
the crematoria's. Whether the city parts them in section 84's months is its path (the box's did, the laptop's did not), so
`KeptBench.shortRowsReshaped()` draws one shape over the other on any city (KeptCheck 84; red with the one key put back).

**On the merge with 0.9.244** (UX15): `--fast` (Stale 0 firm) and 38 harnesses of UX9, UX10 and UX15 on the box, all green but KeptCheck 84,
which found a fault of this batch: an open household whose cell empties put itself away in the middle of Household money's draw, after the
page had chosen what to show, so that month drew the quiet card and the next draw the most common household's books. It is put away before
the draw now (`PeopleScreen.closeGone()`, `stands()`); PanelPagesCheck 9 opens four cells with nobody in them in each form (8 red with the put-away
out), and KeptCheck 82 to 84 on the same city are green with it (one red before).

**After the review (60fce1081)**, on the box: 23 harnesses, all green: PanelPagesCheck, KeptCheck, UiSteadyCheck, FrameCheck,
MapHooksCheck, NeedsBarCheck, MoneyWordsCheck, NewGameCheck, BooksPanelCheck, CausesOfDeathCheck, FreightViewCheck,
InfrastructureCheck, HealthCheck, CrimeCheck, LandCheck, MapCheck, AlertsCheck, ChartFitCheck, HungerCheck, HouseholdFlowCheck,
ToastCheck and OpeningPoliciesCheck (and one more their names match); Stale 0 firm. The whole walk of PanelPagesCheck with the bench that sees a cut, on
the laptop: all OK. 20 mutants, each red (section 8).

**On the merge with 0.9.243** (and UX10), all green, on the box or the laptop as it was free: KeptCheck, UiSteadyCheck (173 pages of
the walk in both windows: `-services-` and `-infrastructure-` green, UX10's `-government-revenue` green, nothing new), FrameCheck,
NeedsBarCheck, PanelPagesCheck, BooksPanelCheck, SchoolingPageCheck, SchoolingLadderCheck, CausesOfDeathCheck, FreightViewCheck,
MoneyWordsCheck, ChartFitCheck, HungerCheck, HouseholdFlowCheck, NewGameCheck, MapHooksCheck, ToastCheck, OpeningPoliciesCheck,
BooksCheck. `--fast`: compile, maps, Stale 0 firm, tree. The first pass had these red, each mended:

- NewGameCheck 19: `PeopleScreen.shownCell` was another city's: `leaveCity()` puts it back.
- MoneyWordsCheck 2: "cleared at $0" was a "$" in a Krona city: `tightMoney(0)`. 3: the estate line with nothing left in it is named in
  the one line (C2b), and a row of $0 was asked for; the check says now that it is out of the rows and named, and that nothing but
  the rows of the lines with nothing was let go.
- UiSteadyCheck `025-land-short` (a page this batch added to the walk): its redraw was the office (main's, `again` = `showLandMenu()`),
  so a month landing took the red card that says what was not bought away. It redraws itself now, its words in the past.
- NeedsBarCheck 6: Jobs, Freight and Land open in the panel; the mode asked is the page's own ("panel" where it has the form).
- MapHooksCheck 7: Services opens in the panel with its buildings lit beside it and no "On the map" needed; Wide has it, as the books do.
- PanelPagesCheck: a note of CARS ran to four lines ("per household · 1.01× on the commute"): "a household · the commute ×1.01".

## 6. Pictures

Six pairs in `docs/studies/ux9/` (its README says what each shows): People, Household money and Health of the big city; the Land
office, Safety's books and Freight of the young town. Every page of the four tabs, panel and wide, both cities, before and after,
was drawn and looked at (scratch, named in the README). What the last look found: the two contradictions of item 5 above.

## 7. For the manual

- People, Services, Infrastructure and the Land office open in the panel beside the map; Wide lays a page over the map, Esc folds it.
- People's first row has ORPHANS, NO HOME and GOING SHORT; the households' grid is behind Wide, a household's books open on its row.
- Services: a system's card is a row with its served ring; "Build for it" is every page's one build action; the books stand open.
- Health's causes of death are those that can kill in the year, or killed in the last twelve months.
- Safety: $0 police with officers on shift is the founding constabulary, which is not on the payroll.
- Infrastructure has five pages; Books has the roads' upkeep, transit and the ports. With a highway the Roads curve is the streets'
  and FLOW every trip's, the highways' trips free.
- The Land office in the panel: the sides are tabs, the offers rows; a click on an offer on the map picks its row; "Pick on the map"
  lays the buying tools out; an offer the treasury cannot pay says "short $x" and "Fund it".

## 8. What the strangers' review changed (REV-UX9A, REV-UX9B on 01a6de97c: SHIP after one P1 each)

| finding | what it became | red by mutation in PanelPagesCheck |
|---|---|---|
| A1 (P1) the "filling up" notice never said once the ground is full | its own `if` on both screens (`ServicesScreen.deathCareFilling()`: strained, and the ovens near full or a plot free; with no plot free and idle ovens the full ground's own notice says it) | the notice only with ground free: 6 (both words, overview, death care, People, both forms) |
| A2 a full ground red for good | `groundFullTone()`: a warning while all of the dead are dealt with, NEEDS YOU's own step in the month it counts the plots' months, red while somebody lies unburied; the ring keeps its own arc; with somebody unburied the card's ring is Build's; People's alert in its tone (`Pieces.alert(…, tone)`) | red while the dead are dealt with: 6; never red: 1; the ring at nought: 3; the alert red: 2 |
| A3 the Police ring's arc the cover, its colour the crime's | `BuildScreen.ringWords(POLICE)`: figure, arc and colour one reading; the cover is the bar's and the words' | the arc the cover: 1 |
| A4 "No hospital stands" keyed on the money | what stands decides: "No care building stands; nothing is spent." or "Nothing was spent on care this month, and no fee came back."; Safety's line the same; both cases caused in the check | one line whatever stands: 2 |
| A5 | stands, as the review had it | |
| A6 | WITHOUT ENOUGH is "—" with no working household (and a tier's "0 of 0 kinds short" is "no working household"); UNSERVED under half a MWh is its kWh; the funnel's short line says how many the fee turned away ("short by 52 people, 12 of them priced out"); BY PAY TIER's hint follows the view | whole MWh: 1; the fee left out: 1; the hint a household's: 1 (WITHOUT ENOUGH's dash is under no check) |
| B1 (P1) "short US$98.4k" cut in the wide row under the vault's toggle | the price column 82 to 90 px (14 characters of the 10 px mono are 84), the dry km² 78 to 80, the ground bar's 64 to 56; `held("land wide, from the vault")` with a row of 14 characters asked for. The bench could not have seen it: its "cut" looked for "…" and JavaFX draws "..." (`PanelBench.cut()` now asks the control its own ellipsis, or nothing drawn); a page's words held to a letter's width are asked to be a fault in the walk, and the whole walk was run again, every page, with none | 82 px and 78: 1; the bench on "…" alone: 2 |
| B2 the hovered row's light left under other pages | the draw reads `MapView.litOffer()` (none where the office is not on show), and the page leaving clears it (`LandScreen.officeLeft()`) | neither: 2; the gate alone: 1 |
| B3 a first terminal on site, a month's tonnes after the last | `Berth.listed()`, `PortsPage.listed()`: the rows; the table only of what has a berth, a tonne or a bill; both caused in the check | on site not listed: 2; no berth not in use: 2 |
| B4 the Books' split | the sum was right: the words are "Upkeep of the roads and the transit lines", "Transit's crews and fares", and under Transit's net that its repairs are in the upkeep above; the row always $0 is drawn only when it is not ("Services bought for the lines and terminals") | the note gone: 2 |
| B5 "the stock city" in these notes | section 14 walks every page, panel and wide, in the 1900 city and in a city of millions (the young town's buildings and people 10,000 times over, 400 of every building of care, school, safety, road, line and port). It found one: Education's wide "Research posts" ran to five lines of 9 px (now the body's) | the line at the caption: 1 |
| B6 | "No road is kept" is asked against in a town with a road; the funding page's head is asked to be absent and its name to be the path's; a berth on site is in the check; a click on the plain ground picks no offer on the globe's picture, which draws none (`offersDrawn()`, not under a check: the bench has no globe there); "no dry ground" has 2 px to spare | "none is kept" said with a road: 3; the head back in the panel: 1 |

## 9. Left, and to know

- `docs/notes/known-reds.txt`: the rows `-services-` and `-infrastructure-` (UX9) retire with this ship. UX10's row
  (`UiSteadyCheck | -government-revenue | UX10`) is in UX9's ship file under UX9's id (`## known-reds`), so the same ship retires it
  (`tools/known-reds.sh UX9` says the three). UX10's QUEUE row no ship file of UX9's can take out (`ship.sh` takes the row of its own
  id): it goes out with the bundle's records.
- **UX10's "`PanelPagesCheck.TABS` takes `sectors` and `government` when the two meet"** (its notes 8): tried on the merge
  (`-Dpanel.tabs=sectors,government`) and not taken. Nothing is cut, past the side or overprinted in the panel (BooksPanelCheck's own
  walk asks the same); what it finds there is this batch's type floor, which UX10's brief does not ask: Operations' throttle bars at 9 px,
  Income's bridge names at 9 px over 3 to 5 lines, Output's imports line and TREND's note at 10 px over 4, the list's throttle line at 10 px
  over 4 in a city of millions. In the wide forms, main's: Investors' 9 px table, "Build ▸ Industry", and the list's "money ... a Bottling
  Plant would run at 8%" over its tag. UX10's pages stay as its review read them.
- **UX15 where they meet**: `Frame.openWide()` is UX15's `widen(true)` and `Frame.narrowNow()` its `inPanel()` (one method each;
  `UserInterface.narrowNow()` is still what a page asks); a page is the panel's by `narrowPage()`, so Finances' Borrow is too, and the toast
  over it moves no page (ToastRoom asks the same). `PagePictures` has UX15's four asks and this batch's `-wide` pages.
- The pictures of `docs/studies/ux9/` are of the branch before the last three words changed (README).
