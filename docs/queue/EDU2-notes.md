# EDU2 - notes

The brief is `docs/queue/EDU2.md`. Branch `batch/EDU2`, cut from 0.9.235
(2006d58fe), origin/main 0.9.236 merged in. `[J]` is Jerus's words, `*` a
design choice of the builder's.

## The design

A founded city holds `FoundingSchools`: NONE, Y1900 or TODAY, by how it was
founded (`Founding.isUnfitted()` is 1900's way). It is set in
`Game.buildWorld()`, saved by name, and multiplied by the founding endowments
(FW9), as the care and the constabulary are.

Places, an endowment (`Education`, "THE FOUNDING SCHOOLS"):

| level | today | 1900 | today's number is |
|---|---|---|---|
| elementary | 61.05 | 43.90 | every child of the age in a town of 1,200 (the model's own age bands) |
| middle | 45.79 | 32.92 | the same |
| high | 73.04 | 0 | 95.8% of the teens: 16.7 of 17.4 million aged 14-17 in fall 2021 |
| college | 16.92 | 0 | 1.41% of the people: 4,682,596 at two-year colleges of 331.9 million |
| university | 50.52 | 0 | 4.21% of the people: 13,977,255 at four-year institutions |
| professional | 0 | 0 | no town of 1,200 has one; a doctor there arrived with the licence |

The sum of today's is 247 and their mean 49.5: [J] "say 50 seats at each
step". Each is a share of `Healthcare.FOUNDING_CITY` through the model's age
bands, so it stays right if either moves.

Faculty, an endowment: today's two science and two policy university-band
staff, so each of the four fields has one; 1900's two science staff
(engineering and medicine, one each) and none in business or law. Their
researchers are the faculty's 40% (1.6 today, .8 in 1900), and the posts they
make room for are 2 a field (`Research.POSTS_PER_STAFF` 2.7, whole posts).
[J] "only a few".

`*` **An endowment, not a building.** "They stand somewhere, cost what a
founding endowment costs (as its care and constabulary do), are staffed and
paid, and close or are replaced as those are." The founding doctor and the
constabulary have no plot, payroll, worker, upkeep or staffing discount and
never close; a school the city builds adds to them. The founding schools are
the same. Pupils and students are billed as any are
(`Education.charge()`), the gross cost of these places is 0, and the money
audit closes every month.

`*` **The faculty are an endowment, the posts are real.** With real posts for
the faculty, the labour market of a village of 124 people would have to find
university-band workers it does not have (0.1 of one at month 12), so they
would stand empty and the endowment be none; and they would take workers from
the bakery. The founding doctor is an endowment for the same reason. The posts
they make room for are the city's own: a grant buys them, the labour market
fills them and the treasury pays.

`*` **1900 has no high school, college or university.** "Levels that a town of
1900 did not have, it does not start with (cite what it had)." Does a town of
1,200 have one of its own?

| level | in the country | one for | a town of 1,200 |
|---|---|---|---|
| common school | 248,279 public schools, 1899-1900 (NCES Digest 2007 table 83) | 306 people | has one (or a few) |
| high school | 7,983, 6,005 of them public, 1900 | 9,500 people | no |
| college | 977 (NCES Digest 2007 table 178) | 78,000 people | no |

1900's common-school places are 71.9% of the children: the enrolment rate of
those aged 5-17 in 1899-1900 (NCES Digest 2007 table 32). A first build used
10.2% of teens at high school (Digest 2022 t.201.20) for 7.8 seats. The model
fills a basic stage's seats with whoever is the age (`cover()`), so eight
seats taught .63, .29, .13 and .08 of a 1900 village's teens at months 12, 30,
60 and 120 (the 10.2% was the country's average), and displaced R1g's
apprentices: five years' worth was .04 of one in `Village1900Check`. At the
1,200 size 10.2% is below the trade share of .23, so the net effect is about
nil. So the level is absent, which is also the history, and its young learn
their trades at work (R1g's apprentices; they are the diploma band of 1900).

`*` **An older save has none.** The brief's bounds say an old save gains the
places on load; the launch prompt says "an older save has none, and reads as
it did". The prompt is the later one. The places derive from a saved name
(`DataSave.foundingSchools`), absent in an older save, which reads NONE.

Not a level of its own: no founding professional school, preschool or
nursery place (the nursery is the founding care's own).

## Reproduced first

`target/edu2/FspCheck.java` (never committed): `LongPlaytest`'s own months on
today's founding and on R1g's 1900 playtest, the same seed (s0, the
playtest's own; s1 another), with and without the places. "No place" is months
in which a level has no staffed place, of the run's months.

The cause has partly changed since the brief. R1g's apprentices shipped in
0.9.206, so a 1900 city without a school no longer loses its diploma workers
(R1g: 59 at month 60 to .3 at month 1,800; today's main without the schools:
137 at month 60, 779 at 300, 301,202 at 1,800), and it builds schools, the
first at month 143 (R1g: none in 2,400 months). What the places still mend is
the first twelve years, the faculty from month 1 and the early growth.

**Months with no place at all**: elementary / middle / high / college /
university.

| founding, run | without | with |
|---|---|---|
| today s0, 2,400 | 144 / 147 / 157 / 443 / 1,079 | 0 / 0 / 0 / 0 / 0 |
| today s1, 1,200 | 144 / 149 / 163 / 209 / 1,199 (never) | 0 / 0 / 0 / 0 / 0 |
| 1900 s0, 2,400 | 141 / 143 / 178 / 316 / 1,448 | 0 / 0 / 144 / 266 / 1,437 |

So today's founding has no school for twelve years, no college for 17 to 37
and no university for 90 and more; and the same for a medical school (1,083).

**Today, the village.** Skilled is the share of workers with a diploma or
more; gdp is per head; the university's research is the researchers.

| | pop | workers | skilled | univ. band | studying | gdp | researchers |
|---|---|---|---|---|---|---|---|
| m30 s0 without | 415 | 232 | .954 | .8 | 0 | .215 | 0 |
| m30 s0 with | 411 | 225 | .978 | .8 | 5 | 1.156 | 1.6 |
| m60 without | 1,178 | 630 | .979 | 3.0 | 0 | .293 | 0 |
| m60 with | 1,073 | 517 | 1.000 | 2.4 | 67 | .165 | 1.6 |
| m120 without | 1,754 | 921 | .834 | 4.2 | 0 | .225 | 0 |
| m120 with | 1,574 | 770 | .926 | 42.1 | 53 | .215 | 1.6 |
| m120 s1 without | 1,687 | 875 | .860 | 5.0 | 0 | .160 | 0 |
| m120 s1 with | 1,522 | 747 | .928 | 42.6 | 48 | .207 | 1.6 |
| m300 s0 without / with | 4,764 / 6,284 | 2,332 / 2,986 | .914 / .921 | 11 / 143 | 0 / 166 | .208 / .280 | 0 / 1.6 |
| m300 s1 without / with | 6,174 / 6,423 | 3,021 / 3,021 | .908 / .923 | 17 / 135 | 49 / 201 | .248 / .309 | 0 / 1.6 |
| m1200 s0 without / with | 814,811 / 382,714 | - | .991 / .989 | - | - | 6.8 / 3.2 | 78 / 18 |
| m1200 s1 without / with | 457,525 / 781,340 | - | 1.0 / .98 | - | - | 7.2 / 8.2 | 13 / 64 |
| m1800 s0 without / with | 2,987,366 / 1,433,226 | | | | | 26 / 17 | 234 / 84 |
| m2400 s0 without / with | 6,203,981 / 5,894,377 | | | | | 155 / 51 | 379 / 1,785 |

Read it so: with the schools, from month 12 its children and teens are at
school (coverage 1.00, then .52 at month 120 as it outgrows the places), the
university band is 42 at month 120 against 4, and research has started from
month 1 where without it the city has none for 1,079 months (s0). The price is
in the first ten years: full-time students do not work, so the village has 7%
to 10% fewer people at months 60 and 120 and fewer workers (517 against 630),
and by month 300 it is larger than the twin. From month 600 on the two seeds
disagree by more than the effect, and in both directions (814 k against 383 k
at m1200 s0, 458 k against 781 k at s1), which is the playtest's own
divergence, so the 80-run ensemble is the reading of the long run.

**1900, s0** (R1g's 2,400-month playtest). Population at months 12, 30, 60,
120, 300, 600, 900, 1,200, 1,800, 2,400:

- with: 191, 442, 947, 1,988, 4,336, 7,967, 22,805, 68,522, 1,007,190,
  3,640,836; skilled share at 30, 60, 120, 300, 600, 1,200: .279, .290, .288,
  .408, .542, .728; researchers .8 from month 1 (in all 2,399 months).
- without: 191, 445, 934, 1,181, 3,507, 6,190, 23,773, 83,426, 839,255,
  3,252,629; skilled .278, .296, .298, .415, .525, .731; researchers none for
  1,422 months (in 977 of the 2,399).

At month 120 the village with the places has 1,988 people and the twin 1,181;
from month 600 on the two swap the lead, as today's two seeds do.

The audit of every month holds in all the runs: worst .076 of its tolerance.

## Checks

`FoundingSchoolsCheck` (new, seven sections; its header lists what each
proves). Restated, each for a reason of the model and not to hide a red:

- `ResearchViewCheck`: the founding faculty is in the words, the counts and
  the school rows (a 4th row).
- `DiscoveryCheck`: the room for posts includes the founding faculty
  (`foundingRoomOf`); section 17's "a city without a research school" is
  founded without the schools; section 19's demolished school leaves the
  founding faculty's two posts and no more.
- `EducationCheck.city()`, `ChildcareCheck.town()` (the shared town of eight
  harnesses): "the schools are the ones it builds", founded NONE, since they
  measure what a town with no school, or the schools it builds, is like.
- `BuildAdviceCheck.higherRows`: "no school of its kind" is seats at or below
  the founding places.
- `Village1900Check`: "there being no high school", and the household alone's
  rent compared with its 1900 twin, not with the fixed target.
- `CityNeeds.listsSchool`: the founding places are no school of its kind, so
  a town with fifty university places is not asked for a university of
  2,000 for its fifty-first student.

- `DeathCareFirstCheck.city()` (the construction harnesses' town, sized by the
  builders' month it was built for): founded NONE, as `ChildcareCheck.town()`;
  `ConstructionControlCheck` 8: the restart is priced at home's multiple, as
  REV-FC2 has the model (`Game.quoteRestart()`). The two multiples were equal
  on every path the harness had played.
- `TreasuryCheck` 5: a hands-off city's "everything else" row is its students'
  loans and nothing else, to the same tolerance (the founding college's
  students borrow, principal and no budget line; the journal names it), with a
  fixture that they were lent to in over half the months. The row had been
  zero on a hands-off city only because it never had a college (main's, with
  one built, shows the same line).
- `CrimeCheck`'s twins, `HousingCheck`'s unstaffed town and
  `AshbourneCheck.town()` (IssueCapCheck's and SaveFileCheck's ASH4 town) are
  founded NONE: the first compares the pool with the labour market at the
  month's end, which part by the month's enrolments in any town with
  students; the others' rents, spare and bank's room are their own town's.
- `ScaleCheck` 9: the bank is given capital before its city is copied
  (`TRACK_BANK_CAPITAL`) and neither copy's bank may fail. On this path the
  grown city's bank stood at its equity's nothing: one copy failed in month 1
  by 5.5 a copy, the other, 3.8 on the right side, in month 5. The schools'
  own figures track to six digits (fees 1.285769 a copy in both, month 1).
- `AshbourneMendsCheck` 3: the roads of its fixture are given the cash for
  them (its town's year now has a surplus of 545 thousand where the roads'
  cost needed funding).
- `ScaleCheck`: section 10's 1900 town is founded NONE. With the schools two
  of its classes of home are within a hair of a tie at month 122, so the small
  copy's whole cells and the K-times copy's take different ones (a 5e-7
  difference of rent, 1,159 of one class wanted against 2,009) and the 1900
  TRACK laws compare two homes markets. On main's path the same parting comes
  at month 124 to 126 and stays inside the laws. The schools' own scaling is
  `FoundingSchoolsCheck` 2 and section 9. And the bank's equity identity reads
  a floor at the size of the sheet as well as of the equity: on this path the
  K = 479,754 copy's equity is 1.2e8 in one month, under the 2.6e8 where the
  relative tolerance starts, and the 5.4e-6 it missed is one or two steps of
  a sheet of 2.1e10. On main's path the same copy misses 5.9e-5, ten times
  that, and passes, its equity being past 2.6e8. Nothing else of the identity
  moved; its floor stays under what it was at 2.6e8.

`FoundingSchoolsCheck` (124 assertions, green) is red on main: with the line
`setFoundingSchools` removed from `Game.buildWorld()` 65 of them fail
(`target/edu2/mut`, out of the tree).

Runs, by `batch-check`: 133 of the 279 by name, on the laptop and the gate
box (those of the town, its people, its money and its saves), green but for main's known reds
(FundCheck, HoldersCheck, BondCheck, OrderDoorCheck, HealthCheck,
DeathRecordCheck, CarCheck, GroundSkipCheck, UiSteadyCheck), and the reds
above, each mended and rerun green. The whole suite is the dry run's.

## For the manual

(Not this batch's.) A founded city starts with the places above, per
founding endowment, and their faculty; they cost the city nothing, never
close and are not staffed by it; the schools built add to them. A 1900 city
has a common school and no high school. The Research screen's list of schools
ends with "the founding faculty".

## Calls

- RW1 (the world's delay): the founding faculty now researches from month 1
  in every founded city, so RW1's question of whether it waits on the
  faculty is answered: it need not.
- EDU3 (a Queued row): attendance by year. A high school a 1900 city BUILDS
  teaches every teen it can seat, where one in ten went; the same of its
  college. Recommend it after RW1; not needed for this one.
- My `--pick` on the box was stopped twice by a `gate --status` there: main's
  GB8 row (5514bd914), so none of mine.
- HTI1 (a Queued row): two classes of home near a tie flip whole household
  cells between them, 5e-7 of rent apart (`ScaleCheck` 10, above); main's too.
  Recommend a smooth share over the tie.
- Children of a village of 124 have 61 elementary places for 6 of the age:
  the spare is real (a town's school serves the country about it too) and
  costs nothing.
- The launch price: students not working is [J]'s own rule; a village of 124
  with 50 university places loses workers for it. Recommend leaving it.
