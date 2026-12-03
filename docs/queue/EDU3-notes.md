# EDU3 - notes (with TG1)

Briefs: EDU3 is `docs/queue/EDU2-notes.md`, Calls ("a stage that teaches a share of its age lets 1900 have its high school, so
that one in ten gets the diploma"); TG1 is QUEUE.md's row (found by RES3 and REV-RES3; `docs/queue/RES3-notes.md`, grep TG1).
Branch `batch/EDU3`, cut from 2323f9252 (0.9.256). One builder, no slices; an explorer read the own lines' causes and a
helper traced Village1900Check's two played reds.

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
- `Game.buildWorld()`: `education.setAttendance(type -> foundedUnfitted() ? SchoolAttendance.at(type, getMonth()) : 1)`, set
  where `setStudyFinance` is, so it holds through a load as that does (SchoolAttendanceCheck 6).
- `BuildAdvice.schoolNeed()`'s basic branch reads `Education.basicNeed()`, one copy of the law (L961; SW3's hunk is at L1432).
- `docs/tree.md`: SchoolAttendance and its check. `docs/studies/licences.md`: NCES's two tables, a US government work (yes).

## Checks

| harness | result | what it proves |
|---|---|---|
| SchoolAttendanceCheck (new, in AllChecks) | 21 OK, about 17 s | 1. the knots against the dials (1e-12) and, to fall 1969, the thousands they divide (within .1); the lerp; before the first knot and from the last; adults read one. 2. today's city unchanged: attendance exactly one, and coverage and pupils equal the old law to the bit. 3. 1900's town: its founding high places, the share taught .1068-.1104 over the first 11 months (attendance x basic coverage, 1e-12), 0.727 diplomas in 36 months, and a village of 908 seats teaching the same share (at most 0.4% of its seats used). 4. taught + unseated + not sent = the age's heads, every month and stage, three cities (worst 3.55e-15). 5. the advice's need is the age times the share. 6. a save and load plays the next month to the bit |
| EducationCheck 13b (TG1) | green; red on main (3 FAIL, figures above) | a city with no founding schools, a TUITION_SHARE grant at `MAX_TUITION_GRANT_SHARE` and one college: the first-intake month pays nothing, the grant is paid once students are counted, no month has UnsettledIncome over a cent, paid equals received, the audit closes; and the rule itself, `grantBill(TUITION_SHARE, ..., 0 students, ...) == 0` |
| FoundingSchoolsCheck | green, restated | 1900's founding has the high school: section 1 (HIGH >= 1 both ways), section 4 (pupils at all three stages, diplomas both ways), the apprentices due "less those its high school gave the diploma" |
| Village1900Check | green, restated (three parts, below) | |
| LongPlaytest | green on the laptop (about 35 min) | section 13's own-line count, restated; the 1900 city's UnsettledIncome fires once (below). UnsettledRent fires in 8 months of its 2,400 (142.26, at most 84.37 at m1375, 0.00225 of its 0.1 ppm), main's line on another course: 15 months on MWT2's tree, 27 on HCT1's |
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

## LongPlaytest's own-line count (the brief: "find another cause")

LongPlaytest on the laptop (EDU3 at 871b2c7b6 and the restatement below, 2026-12-02): all green. Section 13's industrial
city, 240 months: Unfunded 232 months, **UnsettledIncome 0** (m137's 0.48 on 0.9.256); the college's 20.4 students at the
end, the month's grant 0.16. But the 1900 city's 2,400 months, which fired UnsettledIncome in no month on main (MWT2's,
MTI1's and HCT1's trees, 12-02: 0 of 2,404), **fire it once on EDU3's course: m414, 0.35**, a mean monthly share of 8.13e-8
against `OWN_BOUND_UNSETTLED_INCOME`'s 1e-7. That is the other cause, and it is in play.

**The cause (a helper's two runs stopped at m414):** wages paid on the live fill to a tier's row the last census left empty.
The PROFESSIONAL tier's only posts are six at UNIV_SCIENCE. It kept one professional to m404 and lost him at m405, as the
university and college heads thinned (EDU3's course: a tenth of 1900's teens at the high school, so fewer to college). At
m413's census all six posts were vacant, so no professional household was built. m413's graduates (step 101,
`applyBandFlow`) came after that census. They re-cleared the pooled labour market (`fillByBand`), and one of the 3.92
university heads took a post. At m414 `PopulationManager.getStaffedWagePerTier` (L280, the bill times the live fill, 1 of
6) paid 0.4106 gross, 0.3490 take-home, to row 3, whose 22 cells held nobody. `HouseholdBalance.splitIncome` (L1887) gave
no cell a share, and L1717 booked the row as UnsettledIncome. It is TG1's kind of lag, a payment on the live count to a row
built on last month's. It is main's code, in the family builder (HF1's to keep off) and HouseholdBalance's split (HL2's,
queued: "income, rent, fees and shopping split over the cells that settle"), so it is not this batch's to mend. EDU3's course
is what takes the tier through nought.

**The rule kept:** three times 8.13e-8 is past the bound that stood, so the bound stays at 1e-7, and its javadoc records the
measure. A second such month in a run would red the line. The box plays a few months differently from the laptop (KeptCheck's
1740 against 1729), so the dry run is the verdict. If it reds there, the known-reds row names TG2.

Before the run, an explorer read every path that pays a households' row for one that can pay a row with nobody in it:
- guarded by construction: employment insurance (`Unemployment.java` 145-149, 452-460), pensions (`EconomyManager.java`
  2347), and wages, which the run above shows guarded only while the tier has households;
- unguarded, the same fault as TG1's by its other door: the grant's back pay of arrears, `Game.payStudentGrants()`
  (L21430-21443). STUDENT_GRANTS is a discretionary line (`TreasuryLine` 91), so a short room owes the rest as arrears, and the
  back pay is credited to the students' row with no student counted;
- unguarded: construction overtime split by the depot's job mix (`Game` L11279-11291); LongPlaytest sets no overtime.

No run here reaches these two. Not mended (my call): the back pay is Game's arrears path, shared by every discretionary line, and
whether a debt to students waits for a student or is written off is a design call; overtime is construction's. Queued as
**TG2** (ship file). The count's assertion is restated: bills went unfunded; income went unsettled in none of the 240 months,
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
6. **TG2 queued, not mended** (above).

## For the manual

Not this batch's to publish (the edition is a milestone's or Jerus's). What changed for a player:
- In a city founded the 1900 way, a school teaches the share of its age who went that year: in 1900 about three children in
  four go to the common school and one teen in ten to the high school, rising with the years to every child by 1991 at the
  high school and 2020 at the common school. A 1900 town starts with a small high school (about eight places for 1,200
  people), and its diplomas count off the apprentices the trades take on.
- The build advice sizes a school for those who would go, not for every child of the age.
- A grant on a share of tuition pays nothing in a month with no student counted (a college's first month).

## For the ensemble

Moves 1900-founded runs only: their high school's diplomas and the attendance under the seats (the advice builds fewer basic
places for them). A city founded today's way is main's to the bit by construction. TG1 moves money only in the month after a
college's first intake under a TUITION_SHARE grant. Baseline: `docs/ensemble/0.9.255.md` (the orchestrator's).
