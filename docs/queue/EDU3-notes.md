# EDU3 - notes (with TG1)

Briefs: EDU3 is `docs/queue/EDU2-notes.md`, Calls ("a stage that teaches a share of its age lets 1900 have its high school, so
that one in ten gets the diploma"); TG1 is QUEUE.md's row (found by RES3 and REV-RES3; `docs/queue/RES3-notes.md`, grep TG1).
Branch `batch/EDU3`, cut from 2323f9252 (0.9.256), merged with main to 0.9.267. One builder, no slices; an explorer read the own lines' causes and a
helper traced Village1900Check's two played reds. REV-EDU3 (a stranger) gave SHIP on 9e214653a with three asks, all done here (below).

## What was found

- **1900 had no high school.** `Education.advanceMonth()` filled a basic stage's seats with whoever was the age, today's
  model: every child and teen goes where there is a seat. So EDU2 set `FOUNDING_HIGH_1900` to 0: the 7.8 seats a first build
  gave a village taught .63, .29, .13 and .08 of its teens at months 12, 30, 60 and 120, where one in ten of the country's went,
  and the diplomas displaced R1g's apprentices.
- **TG1.** `TaxPolicy.grantBill()`'s TUITION_SHARE was struck on the student body's tuition with no `students > 0` guard, where
  SURPLUS_SHARE has one. The body is charged by education (month step 99) after the census rebuilt the families (step 87), and
  the grant is paid at step 65 of the next month on the census's count: in the month after a college's first intake the
  students' row is paid with nobody in it, and HouseholdBalance books it as UnsettledIncome. Reproduced on main with
  EducationCheck 13b (below): month 5, tuition $0.05 at the open, the grant $0.10 paid to nobody, $0.0990 unsettled, 3 FAIL.
  LongPlaytest's industrial city: m137, the row's 0.48 (RES3c's record, the reason its fixture has the grant).

## What changed

- `TaxPolicy.grantBill()`: `case TUITION_SHARE: return students > 0 ? amount * Math.max(0, studentBodyTuition) : 0;`, its
  javadoc saying why (TG1).
- `SchoolAttendance` (new): who goes to school by year, in a city founded the 1900 way. Two series of knots, at January of a
  school year's spring (a fall's at the January after), interpolated by month; a stage's share is its year's ratio over today's,
  held at one, and one from the last knot's January on (the year each first stood at today's):
  - the high school, NCES Digest 2022 table 201.20, grades 9-12 over the population 14-17: 1900 10.2, 1910 14.3, 1920 31.2,
    1930 50.7, 1940 72.6, 1950 76.1, fall 1959 83.4, fall 1969 92.2 (the last gross ratio), fall 1980 93.4 and fall 1990 95.8
    (rates, the table's from fall 1970), against today's `Education.FOUNDING_HIGH` .958 (fall 2021, the same table);
  - the common school (elementary and middle, one series as EDU2's dials have it), table 201.10, public enrolment as a percent
    of the 5-17s: 1900 71.9 to 2019-20 94.9, today's.
  So 1900's high school share is .1065, its common school's .7576; 1910's .149.
- `Education`: a transient binding `setAttendance(ToDoubleFunction<EducationType>)` and `attendance(type)` (one for an adult
  course or unbound). `advanceMonth()` strikes a basic stage on its attending heads, the age times the share: coverage
  `cover(places, attending)`; pupils `min(places, attending)` (elementary, middle) and `min(places, attending x basic)`
  (high); diplomas on `attending_high x basic`; `schoolLeavers()` the same. New month figures `getAgeHeads`, `getAttending`,
  `getUnseated`, `getNotAttending`, and `basicNeed(type, pyramid)`, the age times the share. `FOUNDING_HIGH_1900` .102
  (630 thousand of 6,152 thousand aged 14-17 in 1899-1900): 1900's town founds with its high school, 7.78 places for a town of
  1,200 (76.2 teens).
- `FOUNDING_ELEMENTARY_1900` and `FOUNDING_MIDDLE_1900`, .719 to .719 / `SchoolAttendance.COMMON_TODAY` x today's (.758;
  REV-EDU3's P3). The series is the public schools', today's 94.9%, while the model's today seats every child
  (`FOUNDING_ELEMENTARY` 1): EDU2's .719 opened 1900's common school at .949 of those who would go, under the summary's .95
  warning (`SummaryScreen` L1194), where today's opens at one. Now each basic stage's founding seats are its year's share of
  today's, so a 1900 town's schools open as today's twin's do (SchoolAttendanceCheck 1 and 3: coverage of those who would go
  [1, 1, 1, 1] both, 1e-9), as `SchoolAttendance`'s L19 says. About 5% more common-school places at a 1900 founding.
- `HouseholdAccounts.strayWages()` (TG2, REV-EDU3's P2): wages, and their tax, struck on a tier whose row the census left with
  no household go to the rows that hold households, by their people (the tuition's pattern, L787-789), before the
  contributions follow the wages. The payers pay what they paid; the money stays in the households; a no-op unless a tier's
  row is empty and paid, so a city that never empties a tier is main's to the bit. Overtime enters the tiers' wages
  (`PopulationManager` L213), so it is covered too.
- `Game.payStudentGrants()` (TG2): the back pay of the grant's arrears waits for a student the census counts, as the bill does
  since TG1; the arrears stay owed meanwhile.
- `Village1900Check`'s header (item 4, "over the last two of the five years") and the `QUIET_MONTHS` and `GROWTH_MONTHS`
  javadocs restated for section 4's two-year window (REV-EDU3's P3): the last five months are where a round of homes and
  posts falls, no longer a stop (50.5 arrivals in months 56-60 against the twin's 47.4).
- `Game.buildWorld()`: `education.setAttendance(type -> foundedUnfitted() ? SchoolAttendance.at(type, getMonth()) : 1)`, set
  where `setStudyFinance` is, so it holds through a load as that does (SchoolAttendanceCheck 6).
- `BuildAdvice.schoolNeed()`'s basic branch reads `Education.basicNeed()`, one copy of the law (L956-969). No clash with SW3:
  its hunk is in `lacksNow` (L1425-1475) and reads no school figure; a trial `git merge-tree` against `origin/batch/SW3`
  conflicts only in the generated docs.
- `docs/tree.md`: SchoolAttendance and its check. `docs/studies/licences.md`: NCES's two tables, a US government work (yes).

## Checks

| harness | result | what it proves |
|---|---|---|
| SchoolAttendanceCheck (new, in AllChecks) | green, about 17 s | 1. the knots against the dials (1e-12): each basic stage's 1900 founding seats are its year's share of today's, and to fall 1969, the thousands they divide (within .1); the lerp; before the first knot and from the last; adults read one. 2. today's city unchanged: attendance exactly one, and coverage and pupils equal the old law to the bit. 3. 1900's town: its founding high places, the share taught .1068-.1104 over the first 11 months (attendance x basic coverage, 1e-12), 0.727 diplomas in 36 months, and a village of 908 seats teaching the same share (at most 0.4% of its seats used); its schools open as today's twin's do (the first month's coverage of those who would go, three stages and the least, within 1e-9). 4. taught + unseated + not sent = the age's heads, every month and stage, three cities (worst 3.55e-15). 5. the advice's need is the age times the share. 6. a save and load plays the next month to the bit |
| EducationCheck 13b (TG1) | green; red on main (3 FAIL, figures above) | a city with no founding schools, a TUITION_SHARE grant at `MAX_TUITION_GRANT_SHARE` and one college: the first-intake month pays nothing, the grant is paid once students are counted, no month has UnsettledIncome over a cent, paid equals received, the audit closes; and the rule itself, `grantBill(TUITION_SHARE, ..., 0 students, ...) == 0` |
| EducationCheck 13c (TG2, wages) | green; red on main by mutation (`strayWages()` returning at once): 2 FAIL | the schools' town with three Universities, no university head and none let in, so the census builds no professional household; university students seeded to finish fill posts after the next census. Month 9 opens with 0 professional households counted and the tier owed $20.97 on the live fill: the row is handed nothing (main: $20.97), the tiers' $731.39 owed are paid to the rows with households to the cent, no income unsettled (main: $16.23), the audit and the households' books close |
| EducationCheck 13d (TG2, back pay) | green; red on main by mutation (the guard off): 3 FAIL; extended for REV-EDU3, red by two more mutations (below) | 13b's town with no college yet: $100 of the grant owed as arrears through `Game.treasuryPays()`, no student counted. The month pays nothing (main: $100 paid and received), the arrears stay owed to the cent (main: 0), no income unsettled (main: $100), the audit closes. Then it builds a Community College, is saved at month 4 still owing $100 and loaded owing $100, and plays to the first counted student (month 6): $100 comes off the arrears and is paid as back pay, $0 still owed, the grant paid $100.34 and received $100.34, no month unsettled, the audit closes. Mutations: a guard that never pays (`&& Boolean.FALSE`) reds 2 (back pay $0, still owed $100); arrears dropped on load (`Game`'s load path) reds 3 (loaded owing $0, back pay $0) |
| FoundingSchoolsCheck | green, restated | 1900's founding has the high school: section 1 (HIGH >= 1 both ways), section 4 (pupils at all three stages, diplomas both ways), the apprentices due "less those its high school gave the diploma" |
| Village1900Check | green, restated (four parts, below; the fourth after merging SW3) | |
| LongPlaytest | green on the laptop (about 35 min), before and after TG2 | section 13's own-line count, restated. Before TG2 the 1900 city's UnsettledIncome fired once (m414, below); after it, 0 of 2,404, and the industrial city's 0 of 240. UnsettledRent fires in 9 months of the 1900 city's 2,404 after TG2 (1.99, at most 0.88 at m1858; 8 months, 142.26, before), main's line on another course: 15 months on MWT2's tree, 27 on HCT1's |
| after TG2 and the seats: FoundingSchoolsCheck, Village1900Check, Forms1900Check, ArrivalMixCheck, NewGameCheck (1900 foundings); HouseholdCheck, HousingMarketCheck, OwnerCheck, SaveFileCheck (the harnesses that read the households' rows or UnsettledIncome); EducationCheck, SchoolAttendanceCheck | green on the laptop, with LongPlaytest | |
| `--fast`; AshbourneMendsCheck, BuildCardCheck, HistoryCheck, PanelPagesCheck, ReadPathCheck (the harnesses that read schoolNeed, basicCoverage, the 1900 dial, grantBill or the diplomas) | green on the laptop | the pick is ALL (AllChecks changed): the dry run on the box is the whole verdict |

**Village1900Check, by check reality** (a helper ran main and two variants, each part of EDU3 alone):

| run | diploma posts / workers at m60 | arrivals m56-60 (today's twin 47.4) | pull | people |
|---|---|---|---|---|
| main (no high school, all attend) | 142 / 68.1 | 19.5 (.411 against .709) | .709 | 544 |
| attendance alone | 144 / 67.1 | 15.8 | .682 | 537 |
| the high school alone | 142 / 65.3 | 8.4 | .656 | 513 |
| EDU3 | 144 / 75.5 | 50.5 (1.067 against .775) | .775 | 581 |

- Section 4's draw was read over the last five months, which say where in a round of homes month 60 falls (the village waits
  for each round, as section 5's comment has had since EDU2). EDU3's village took a round later (home places 1,022 for 948, the
  rent asked .387 for .423): neither part alone does it, each lowers the draw. Restated over the last two years, as section 5's:
  286.5 against today's twin's 575.2, .498 under the pull's .775.
- Section 3's `SHORT_OF_DIPLOMAS` 2 to 1.5: 1.91 on EDU3 (2.09 on main, 2.4 at R1g), half the bigger village, half the high
  school's diplomas (about 4 over the run). The village is still short where today's twin covers its posts.
- Section 10's school towns teach every teen with a seat (`setAttendance(type -> 1)`): its subject is the quota's arithmetic
  against gross diplomas, and a 1900 town's tenth gives 1.10 diplomas for a quota of 2.17 at m7.
- **Section 5, after merging SW3 (0.9.267): over the five years, not the last two.** Merged, section 5's "draws more arrivals
  over the last two of the five years than the stalled village" read 250.9 against 273.4, NEW red. Two helpers traced it on
  the laptop. Main 0.9.267 alone: green, 900 people at m60. EDU3 with `FOUNDING_HIGH_1900` 0: green at main's figures, 895.
  The attendance, the .758 seats and `strayWages()` change little or nothing. The mechanism is not a cost of the high school:
  its places have no staff or upkeep (`BuildingManager.getStaffedEducationPlaces`), and this village plays without
  apprentices and builds no school. Its 0.03 diplomas a month give 43.05 diploma workers at m27 against 42.21. That puts
  the market's own Industrial Bakery over Sector's order gate (`MIN_STAFFABLE_TO_ORDER` .80, `Sector.java:707`) at m27, .805
  against .789, so it orders at m28 and opens at m30. With the high school off, the bakery clears only at m29 and opens at m33.
  So at the m30 look the playtest player's food rule (`LongPlaytest`, "food plant": production under the shops' coverage)
  fires only in the village without the high school: the treasury buys four Bakeries, 216 posts, which draw 26-37 arrivals a
  month from m33 to m41. SW3's earlier roads (three Gravel Roads at m4 where 0.9.266 built them at m11-12) are what brought
  the bakery's staffing to the 80% line at m27-29. On 0.9.266 neither village passed, and both got the treasury's Bakeries.
  A town with a few more diploma-holders getting its bakery opened by the market sooner is what the real world does, so
  the check is restated, not the model mended. The two years now read whether the fixture's food rule fell in the window,
  so the draw is read over the five years (`Seen.arrivalsAll`): 646.5 against the stalled village's 558.2. The two years
  stay printed beside it. The home's other signs hold: rent .212 against .490, pull 1.000, 605 people against 538. The
  header's item 5 is restated to match. REV-EDU3 gave SHIP on it (b3d362bea), with three asks, done:
  - **With the home off it reds** (`-Dr1g.home=off`, b3d362bea; a helper): "at month 60: rent asked as a share of
    take-home 0.490 (stalled 0.490, today 0.246; paid 0.921), pull 0.613, 538 people (stalled 538), ... in the last 24
    273.4 (stalled 273.4), in the five years 558.2 (stalled 558.2)", and "and it draws more arrivals over the five years
    than the stalled village FAIL 558.2 against 558.2 (today's twin 1250.5; the last two years 273.4 against 273.4)",
    beside "the city knows the home is dated" and the rent line (0.490 against 0.490). The five years test the home.
  - **The food rule fired in the stalled village**: four Bakeries, two at m31 and two at m32, opened m33, m34, m36 and
    m38; the market's own Industrial Bakery never ordered there in the 60 months. In the home's village it never fired:
    the market's ordered at m28 and opened at m30, and a second ordered at m58. Arrivals m28-m45: stalled 207.4 (none
    m26-m32, then 10-21 a month), the home's 151.3. So the five-year pass is a margin won against the confound, not with
    it. The rule asks only whether any food plant is open: a Bakery makes 332,000 and an Industrial Bakery 304,000 against
    store coverage of 960, so the condition is false from the month one opens.
  - The fixture's fault is queued as **FRB1** (ship file): the rule counts plants being built. Section 5's comment tells the
    next builder that until then a move of about one diploma-holder can flip which village gets the treasury's Bakeries.

## LongPlaytest's own-line count (the brief: "find another cause")

LongPlaytest on the laptop (EDU3 at 871b2c7b6 and the restatement below, 2026-12-02): all green. Section 13's industrial
city, 240 months: Unfunded 232 months, **UnsettledIncome 0** (m137's 0.48 on 0.9.256); the college's 20.4 students at the
end, the month's grant 0.16. But the 1900 city's 2,400 months, which fired UnsettledIncome in no month on main (MWT2's,
MTI1's and HCT1's trees, 12-02: 0 of 2,404), **fire it once on EDU3's course: m414, 0.35**, a mean monthly share of 8.13e-8
against `OWN_BOUND_UNSETTLED_INCOME`'s 1e-7. That is the other cause, and it is in play.

**The cause (a helper's two runs stopped at m414):** wages paid on the live fill to a tier's row the last census left empty.
The PROFESSIONAL tier's only posts are six at UNIV_SCIENCE. It kept one professional to m404 and lost that one at m405, as the
university and college heads thinned (EDU3's course: a tenth of 1900's teens at the high school, so fewer to college). At
m413's census all six posts were vacant, so no professional household was built. m413's graduates (step 101,
`applyBandFlow`) came after that census. They re-cleared the pooled labour market (`fillByBand`), and one of the 3.92
university heads took a post. At m414 `PopulationManager.getStaffedWagePerTier` (L280, the bill times the live fill, 1 of
6) paid 0.4106 gross, 0.3490 take-home, to row 3, whose 22 cells held nobody. `HouseholdBalance.splitIncome` (L1887) gave
no cell a share, and L1717 booked the row as UnsettledIncome. It is TG1's kind of lag, a payment on the live count to a row
built on last month's. The mechanism is main's; the trigger is EDU3's course, which takes the tier through nought.

**Mended here (TG2, REV-EDU3's P2):** wages paid to nobody are a defect, not reality, and one such month stood at 81% of the
bound. The wage door is shut where the rows are struck, `HouseholdAccounts.updateByTier()`: a tier's wages and tax on a row
the census left empty go to the rows that hold households, by their people (`strayWages()`). Not at the payers (the bill is
debited per payer and job type, about eight files) and not by the census following the fill (the family builder, HF1's).
The money conserves by construction: the payers pay what they did, and the households get every cent (13c: $731.39 owed and
paid). LongPlaytest on the laptop after it: the 1900 city's **UnsettledIncome fired in 0 of 2,404 months** (3.9e-17 a
month), the industrial city's 0 of 240; all ten harnesses run green (below). `OWN_BOUND_UNSETTLED_INCOME` stays at 1e-7,
its javadoc saying so.

Before the run, an explorer read every path that pays a households' row for one that can pay a row with nobody in it:
- guarded by construction: employment insurance (`Unemployment.java` 145-149, 452-460), pensions (`EconomyManager.java`
  2347), and wages, which the run above shows guarded only while the tier has households;
- unguarded, the same fault as TG1's by its other door: the grant's back pay of arrears, `Game.payStudentGrants()`
  (L21430-21443). STUDENT_GRANTS is a discretionary line (`TreasuryLine` 91), so a short room owes the rest as arrears, and the
  back pay is credited to the students' row with no student counted;
- unguarded: construction overtime split by the depot's job mix (`Game` L11279-11291); LongPlaytest sets no overtime.

Both are shut by TG2 too. The back pay waits, owed, for a student the census counts (`Game.payStudentGrants()`, 13d): a debt
to students is kept, not written off. Overtime is added to the wages per job type (`PopulationManager.getStaffedWagePerType()`
L260-263), so `strayWages()` covers it. TG2's queued row is retired. The count's assertion is restated: bills went unfunded; income went unsettled in none of the 240 months,
the first intake's under the grant included (a fixture line: the college's students and the month's grant above nought at the
end). `OWN_BOUND_UNSETTLED_INCOME` was already held to `OWN_BOUND_UNFIRED` (RES3).

## Calls (mine, each with its recommendation)

1. **The share is the year's ratio over today's, held at one** (recommended): the model's today is every child at school who
   has a seat, and the seats say how many (`FOUNDING_HIGH` is 2021's 95.8%). Raw ratios would teach today's town 95.8% of
   its teens on top of seats already sized for 95.8%.
2. **One series for elementary and middle**, the public schools over the 5-17s (EDU2's dials, its 71.9%). It counts public
   schools alone, so the parochial schools' growth after 1940 reads as a dip (84.4 to 82.2 by 1959-60); used as it stands.
3. **The adult stages are not touched**: college and university have their own entry (study finance, the leavers).
4. **Gated on `foundedUnfitted()`**, as the apprentices are: a city founded today's way reads one, and x * 1.0 == x, so its
   schools are main's to the bit (SchoolAttendanceCheck 2). A 1900 city played to 1991 reaches one by the series.
5. **The ladder's minimum struck on those attending**: high's pupils are `min(places, attending x basic)`, so a teen not sent
   to the common school is not at the high school either.
6. **TG2 mended here, at the households' rows** (above): `strayWages()` hands the rows with households what a tier's empty
   row was paid, by people, rather than holding it back from the payers or rebuilding the census on the fill (HF1's ground).
   It mends the money, not the people (REV-EDU3's P3): m414's earner was a graduate counted in STUDENTS at m413's census. The
   true door is the census following the fill, in HF1's family builder; until then the filler's own row (STUDENTS, or
   UNEMPLOYED for a hire from the pool) is the nearer one. Queued as **CEN1**, after HF1 (ship file). HF1 edits
   `updateByTier` beside `strayWages()`'s call, with no conflict in the source.
8. **The grant's arrears with no student are carried without end** (REV-EDU3's P3, left to me; recommended as built). They
   are owed until a student is counted, then paid whole (13d), never written off: a debt to the students is kept, and a
   write-off would be a rule for the treasury's arrears on every line, not this batch's. The cost: while any arrears stand,
   `Game.discretionaryRoom()` is the cash alone, without the central bank's headroom, and the arrears pay-down skips this
   line, so a city with no college carries it, and that tighter room, until it next counts a student. It is reached only if
   a short treasury refused the grant while students were counted and then no student was counted before cash returned (no
   run here meets it), and the Government tab lists it as owed.
7. **The common school's 1900 seats are the year's share of today's** (.719 / .949, REV-EDU3's P3), not the series' 71.9%
   itself: the public-only series' 94.9% stands for the model's every child, as the high school's 95.8% does.

## For the manual

Not this batch's to publish (the edition is a milestone's or Jerus's). What changed for a player:
- In a city founded the 1900 way, a school teaches the share of its age who went that year: in 1900 about three children in
  four go to the common school and one teen in ten to the high school, rising with the years to every child by 1991 at the
  high school and 2020 at the common school. A 1900 town starts with a small high school (about eight places for 1,200
  people), and its diplomas count off the apprentices the trades take on.
- The build advice sizes a school for those who would go, not for every child of the age.
- A grant on a share of tuition pays nothing in a month with no student counted (a college's first month), and a grant owed
  from a short month waits for a student.

## For the ensemble

Moves 1900-founded runs only: their high school's diplomas and the attendance under the seats (the advice builds fewer basic
places for them; their common school founds with about 5% more places). A few more diploma-holders can move when a works
first clears its staffing gate, and with it whether the playtest player's rules build for the city (Village1900Check's
village: the market's bakery at m30, so no treasury Bakeries, 605 people at m60 against 895). A city founded today's way is
main's to the bit by construction. TG1 moves money only in the month after a college's first intake under a TUITION_SHARE
grant; TG2 only in a month a tier's row is empty and paid, or the grant is owed with no student. Baseline:
`docs/ensemble/0.9.267.md`, the newest since SW3 (merged, with its model; 0.9.255.md, then 0.9.266.md, until then).

**The 80** (2026-12-04, on the box at ed8e52093, the branch on 0.9.271, so with HCT1; its baseline replaced by the 80 below):
batch PASS, hard 10/10 (M1 0 and F1 0/16 in every policy), 19/26. Info verdicts changed: AUTO2 A1 FAIL (inflation
2.92% from m240, 10/16 in band, against 2.85%), A3 FAIL (a deflation spell to 13 months in one seed), HIGH R2 and R3 FAIL,
ZERO_HOT T2 FAIL (5,850 at m402 against 12,122; mains' history 10,480 to 14,697), H2 VACUOUS to PASS. AUTO2's final people
6,292,754 against 6,639,468 (.95); T1 16/16 at m685 against m642 (mains' history m564 to m657).

**The lag** (tools/ensemble/README.md, "Reading a lag"). AUTO2 geometric means against 0.9.267's: .78/.51/.48/.50/.66/
.70/.75 at m282/402/480/600/720/960/1200, past 2x at m402 to m600. About half of it is HCT1's (0.9.270's own 80 against
0.9.267: .74 at m480, .67 at m720). So the control was run on the same footing (the orchestrator's go): AUTO2, seeds 16
to 31, to m1200, in both trees, EDU3 at ed8e52093 and main 0.9.271 at 44477102f (HCT1's trace), read with seeds 0 to 15
from the 80 and from HCT1's 80. Thirty-two against thirty-two, EDU3 over main:

| month | 12 | 162 | 282 | 402 | 480 | 600 | 720 | 960 | 1200 |
|---|---|---|---|---|---|---|---|---|---|
| geometric mean | 1.00 | 1.03 | .84 | .65 | .57 | .66 | .86 | .82 | .80 |
| Welch's t, logs | 0.0 | 0.4 | -2.7 | -6.1 | -6.2 | -3.2 | -1.0 | -1.0 | -1.0 |
| seeds 0-15 | 1.00 | | .81 | .66 | .65 | .74 | .99 | | 1.06 |
| seeds 16-31 | 1.00 | | .86 | .63 | .50 | .60 | .74 | | .61 |

The founding is the same in both trees (m12, sd .03), and both blocks show the lag. It is real: 1.55x at m402, 1.76x at m480
and 1.51x at m600, about 1922 to 1950 for a 1900 founding. From m720 it is within the draw (1.16x to 1.25x, t -1.0,
log sd .55 to .94), and at m2400 .99 of 0.9.270's median (6.29M against 6.38M). Under 2x, so no mechanism is owed. The
likely cause is EDU3's own subject: from 1900 to 1950 the town graduates at the year's NCES rate, about one in ten at first,
while every works still staffs to today's bands, so a skilled works clears Sector's .80 order gate later, as
Village1900Check's bakery showed at its knife-edge. The era's lower graduation is the history. What the era's works asked
of their staff is not modelled; that is a question for the design, not a defect here.

**The 80 redone on 0.9.274** (2026-12-04, the orchestrator's go: PFR1 and MED2 move the playtest and shipped first; on the
box at fd5428442, EDU3 with main 0.9.274; `docs/ensemble/EDU3.md` is this one): batch PASS, hard 10/10 (M1 0 and F1 0/16 in
every policy), 19/25. Info verdicts changed: AUTO2 A1 FAIL, HIGH R2 FAIL, ZERO_HOT, SHOCK and HIGH T2 FAIL, SHOCK K2 FAIL to
PASS. AUTO2's final people 5,524,618 against 6,639,468, T1 m747 against m642. The stalled seed (377,655 at m2400) and the
low SHOCK and HIGH minimums are main's: MED2's own 80 (MED2b, 0.9.274) has 256,917, 4,686 and 4,344. Against that 80,
geometric means .70/.50/.42/.46/.55/.55/.60/.79/.98 at m282/402/480/600/720/960/1200/1800/2400; MED2b against 0.9.267
reads .82 to .90 with no t past 1.1. Past 2x, so the same control: AUTO2, seeds 16 to 31, to m1200, EDU3 at fd5428442
and main at e89cb7aed. Thirty-two against thirty-two, EDU3 over main 0.9.274:

| month | 12 | 162 | 282 | 402 | 480 | 600 | 720 | 960 | 1200 |
|---|---|---|---|---|---|---|---|---|---|
| geometric mean | 1.00 | .98 | .79 | .57 | .48 | .49 | .59 | .57 | .58 |
| Welch's t, logs | 0.0 | -0.3 | -3.8 | -7.2 | -7.1 | -5.0 | -2.9 | -2.7 | -2.2 |
| seeds 16-31 | 1.00 | 1.10 | .88 | .64 | .56 | .52 | .64 | .60 | .56 |

Real again, and larger than on 0.9.271: 2.07x at m480 and 2.04x at m600 (about 1940 to 1950), 1.7x still at m720 to m1200
(t -2.2 to -2.9, past the draw now), level by m2400 (.98 in seeds 0 to 15, t -0.1). The founding is the same (m12, sd .03),
and both blocks show it. On 0.9.271 the peak was 1.76x and the lag gone by m720, so PFR1 or MED2 deepens it. Both are period
mechanics too: the plants' fuel shipped, and today's causes of death with each one's history factor. No mechanism is hunted
here; whether one is owed at the 2x peak is the orchestrator's call.

**Where it stopped** (2026-12-04, before the laptop's 05:00 restart; done since, above): at d9fb15f2a, main 0.9.273 merged, nothing running.
The 80 is to be redone on the new main (PFR1 and MED2 move the playtest and ship first): when MED2 ships, merge that main,
then wait for "EDU3 80 go", run it against `docs/ensemble/0.9.267.md`, and read the lag as above. Then the dry run, then the gate.
