# EDU2 - notes

The brief is `docs/queue/EDU2.md`. Branch `batch/EDU2`, cut from 0.9.235
(2006d58fe), origin/main through 0.9.239 merged in. `[J]` is Jerus's words, `*` a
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
| college | 6.00 | 0 | .50% of the people: 1,643,235 full time at two-year colleges of 331.9 million (4,682,596 enrolled) |
| university | 28.44 | 0 | 2.37% of the people: 7,856,529 full-time undergraduates at four-year institutions (13,977,255 enrolled; 2,909,295 study part time, 3,211,431 are postgraduates) |
| professional | 0 | 0 | no town of 1,200 has one; a doctor there arrived with the licence |

NCES Digest 2022, table 303.60 (fall 2021). The sum of today's is 214 and
their mean 43: [J] "say 50 seats at each step". A student here studies full
time and is out of the labour force (`getStudying()`), so the dials count
those who do and not the heads enrolled (REV-EDU2 P1-1; the first build's 17
and 51 were heads). Each is a share of `Healthcare.FOUNDING_CITY` through the model's age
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

`*` **1900 has no high school, college or university of its own.** "Levels
that a town of 1900 did not have, it does not start with (cite what it had)."
Common schools: one for 306 people (248,279 public schools of 1899-1900, NCES
Digest 2007 table 83), and 71.9% of the children enrolled (aged 5-17, table
32), which are 1900's places. A high school: one in ten of its teens went
(10.2%, Digest 2022 table 201.20), and a college 977 in the whole country, one
for 78,000 people (Digest 2007 table 178). 1900 had high schools, so the
reason its town here starts without is the model's (the reviewer's P2-1; the
orchestrator's ruling): `cover()` fills a basic stage's seats with whoever is
the age and gives them the diploma, so the 7.8 seats a first build gave 1900
taught .63, .29, .13 and .08 of a village's teens at months 12, 30, 60 and 120
(the 10.2% is the country's average), and displaced R1g's apprentices (five
years' worth was .04 of one in `Village1900Check`). A stage that
teaches a share of its age is EDU3, the next step (below, and the ship file).
Until it, 1900's young learn their trades at work, as R1g's do.

`*` **An older save has none.** The brief's bounds say an old save gains the
places on load; the launch prompt says "an older save has none, and reads as
it did". The prompt is the later one. The places derive from a saved name
(`DataSave.foundingSchools`), absent in an older save, which reads NONE.

Not a level of its own: no founding professional school, preschool or
nursery place (the nursery is the founding care's own).

## Reproduced first

`target/edu2/FspCheck.java` (never committed): `LongPlaytest`'s own months on
today's founding and on R1g's 1900 playtest, the same seed (s0, the
playtest's own; s1 another), with and without the places. Every figure here is
re-measured on 0.9.239, after the dials became full-time students. "No place"
is months in which a level has no staffed place, of the run's months.

The cause has partly changed since the brief. R1g's apprentices shipped in
0.9.206, so a 1900 city without a school no longer loses its diploma workers
(R1g: 59 at month 60 to .3 at month 1,800; today's main without the schools:
137 at month 60, 778 at 300, 307,923 at 1,800), and it builds schools, the
first at month 143 (R1g: none in 2,400 months). What the places still mend is
the first twelve years, and the faculty from month 1.

**Months with no place at all**: elementary / middle / high / college /
university.

| founding, run | without | with |
|---|---|---|
| today s0, 2,400 | 138 / 143 / 210 / 417 / 1,042 | 0 / 0 / 0 / 0 / 0 |
| today s1, 1,200 | 144 / 149 / 163 / 481 / 1,199 (never) | 0 / 0 / 0 / 0 / 0 |
| 1900 s0, 2,400 | 141 / 143 / 178 / 316 / 1,455 | 0 / 0 / 144 / 266 / 1,418 |

So today's founding has no elementary or middle school for twelve years, no
high school for 14 to 18, no college for 35 to 40 and no university for 87
and more.

**Today, twelve villages** (first houses 36 to 47, the playtest's are 40;
each with and without, 300 months). A village's growth varies more with its
first houses than with anything else, so the pairs are the reading, and one
seed is not. With against without:

| month | people, median (sd) | workers, median | skilled share | univ. band | studying | larger in |
|---|---|---|---|---|---|---|
| 30 | -0.5% (1%) | -3% | .978 / .955 | .8 / .8 | 5 / 0 | 2 of 12 |
| 60 | -9% (9%) | -12% | 1.000 / .969 | 2.5 / 2.7 | 34 / 0 | 4 of 12 |
| 120 | -9% (17%) | -14% | .939 / .839 | 25 / 4.4 | 27 / 0 | 4 of 12 |
| 300 | +21% (41%) | +19% | .923 / .855 | 79 / 14 | 161 / 137 | 8 of 12 |

Read it so. Full-time students do not work (34 at month 60, 6 of them at the
college and 28 at the university, and 2 at month 12), so at months 60 and 120
the village has a median 9% fewer people and 12 to 14% fewer workers: a price
paid in the median and not in every village. By month 300 it is the larger in
8 of 12, a median 21% ahead with a spread of 41%: a tendency and no law, and
the ship file says only that. What is systematic, in every pair: skilled .94
against .84 at month 120 (.92 to .98 against .81 to .86), the university band
25 against 4 (24 to 27 against 4 to 6) and 79 against 14 at 300. The gdp a
head, the mean of its last twelve months: .252 against .205 at month 30, .167
against .178 at 60, .185 against .192 at 120, .257 against .240 at 300.

**The gdp a head of the first record (P2-3)** was one month's. A village's
gdp is its construction: in one of the twelve, months 26 to 34, 70 to 320 of
gdp, construction 0 to 385 of it, so a month in which a project falls due
reads 1.156 a head (with, s0, month 30) and the twin's, .215, one in which it
did not. The twelve months' mean of the same two is .286 and .202. And at
month 2,400 the first record's 51 against 155 was the price level and two
runs; re-measured on 0.9.239 it is 50.2 with and 56.1 without, at price
indexes of 378 and 421 (.133 and .133 a head at month 0's prices).

**Today, the two seeds' longer run.** Treasury cash, city debt, students'
loans lent and fees charged since the founding, in thousands (k), millions
(M) and billions (B) of dollars:

| | pop w/o | with | univ w/o | with | cash w/o | with | debt w/o | with | lent w/o | with | fees w/o | with |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| s0 m120 | 1,792 | 1,565 | 4 | 24 | 2.39 M | 1.93 M | 0 | 0 | 0 | 187 k | 0 | 54 k |
| s0 m300 | 3,829 | 6,224 | 9 | 92 | 5.90 M | 8.16 M | 1.92 M | 11.4 M | 0 | 1.95 M | 207 k | 673 k |
| s0 m600 | 11,341 | 16,730 | 28 | 137 | 56.1 M | 50.6 M | 4.06 M | 2.72 M | 4.04 M | 12.1 M | 3.54 M | 5.56 M |
| s0 m1200 | 737,853 | 743,552 | 4,941 | 11,536 | 19.7 B | 35.6 B | 20.2 B | 26.3 B | 2.67 B | 4.74 B | 848 M | 1.52 B |
| s0 m2400 | 4.97 M | 6.94 M | 48,485 | 105,247 | 1,411 B | 4,857 B | 329 B | 1,039 B | 741 B | 1,043 B | 264 B | 357 B |
| s1 m120 | 1,687 | 1,470 | 5 | 25 | 2.01 M | 1.16 M | 0 | 0 | 0 | 178 k | 0 | 53 k |
| s1 m300 | 4,543 | 4,362 | 14 | 95 | 23.2 M | 15.8 M | 5.89 M | 5.11 M | 0 | 1.26 M | 335 k | 447 k |
| s1 m1200 | 252,455 | 476,334 | 584 | 4,422 | 7.55 B | 1.53 B | 3.93 B | 18.1 B | 810 M | 1.62 B | 248 M | 488 M |

The treasury at month 120 is .46 M to .86 M lower with the schools: .18 M to
.19 M of it is the students' loans (a claim on them, not spent) and the rest the
smaller village. From month 300 the two seeds disagree in both directions
(cash 5.9 M against 8.2 M, 23.2 M against 15.8 M), which is the playtest's own
divergence: the 80-run ensemble is the reading of the long run.

**1900, s0** (R1g's 2,400-month playtest). Population at months 12, 30, 60,
120, 300, 600, 900, 1,200, 1,800, 2,400:

- with: 191, 442, 947, 1,988, 4,336, 6,106, 24,258, 75,510, 1,060,193,
  3,420,292; skilled share at 30, 60, 120, 300, 600, 1,200: .279, .290, .288,
  .408, .545, .727.
- without: 191, 445, 934, 1,181, 3,508, 6,042, 24,171, 84,124, 800,504,
  3,196,887; skilled .278, .296, .298, .415, .531, .737.
- the treasury (cash / city debt / loans lent / fees, since the founding):
  month 120 with 1.77 M / 0 / 0 / 8 k, without 2.45 M / 0 / 0 / 0; month 300
  2.19 M / 10.3 M / 172 k / 295 k against 2.75 M / 10.8 M / 0 / 198 k; month
  1,200 3.42 B / 298 M / 591 M / 146 M against 1.06 B / 293 M / 178 M / 75 M;
  month 2,400 16,623 B / 3,775 B / 1,923 B / 815 B against 2,719 B / 528 B /
  454 B / 169 B (price indexes 3,619 and 754).
- researchers: .8 from month 1 with (143 at month 2,400), none for 1,455
  months without (160 at 2,400).
- **What 1900's researcher found: nothing**, in the 2,400 months, as the twin
  found nothing. Four tenths of a researcher a field take 40 years on the
  smallest problem of 1901 (16 researcher-years, `PE3`; 102 entries, the
  largest 30,623), and the world has it at its date. The faculty is the room
  for the posts and the seed of the university's work, not a finder; a city
  of today finds nothing either (everything is known at its founding).

**What grows the village by 68% (P1-5): nothing the schools do.** At month
120 the 1900 pair of s0 is 1,988 against 1,181 people, and other starts are
not: eighteen pairs (first houses 30 to 47) are above in 10 at month 60 and
in 11 at 120, mean +1% (sd 19%) and +8% (sd 30%), median +1% and +2%; skilled
.294 against .291, unemployment .312 against .307. The trace of s0: the towns
are the same buildings to month 22 and part by the fees (2 dollars a month at
month 2, 22 at month 14: a pupil's share of the bill) and then by one Compact
house at month 23, a rent of .02 a share apart. The player's looks at months
31 and 58 do the same thing in both (a mill and no more), so it is no
decision of the player's, and the auto-builder holds nothing in either
(`held()` is empty; no school is ordered until months 131 and 143). At month
65 the one town has 1,132 people and 128% of its streets served, so it orders
a gravel road (162 k) and then a bus network (502 k) and home care (16 k),
whose builders and posts (446 to 719 at month 70) bring the rest of the
arrivals; the other, at 1,062 people, orders nothing after month 59 to month
119, and its treasury keeps the 700 k. That is a threshold of the streets'
rule crossed by one path and not the other. The sentence is dropped from the
ship file, with "regained by month 300" and the 7 to 10%, restated above. No
mechanism that is a defect was found; the schools of 1900 teach nobody to a
diploma (coverage 1.00 to .30 of 44 elementary and 33 middle pupils).

The audit of every month holds in all the runs: worst .081 of its tolerance.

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
- `Village1900Check`: "there being no high school"; main's line on the rent a
  household alone meets stays, on a twin founded NONE, and today's twin, with
  its students counted, is above it and under the 1900 village's (.476 against
  .43). Full-time students earn nothing and are housed: 59% of college-student
  renters were cost-burdened in 2017, 13 points over the other renters
  (Harvard's JCHS on the ACS).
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
- `CrimeCheck` and `OutsideCheck` (REV-EDU2 P1-3): the pool is the unemployed
  at the strike, which is the month's end's less the month's change in the
  students, and the fixture asks for a change that moves the rounded figure:
  2.9 students in OutsideCheck's town (pool 61, 59 out of work at the month's
  end), 34 caused in CrimeCheck's (pool 1,140 and 1,106: the places empty at
  the dearest tuition until the last month, and newcomers looking for work in
  it, since that town has more posts than people and an empty pool reads the
  same either way). They keep the schools.
- `HousingCheck`'s unstaffed town and `AshbourneCheck.town()` (IssueCapCheck's
  and SaveFileCheck's ASH4 town) are founded NONE: their rents, spare and the
  bank's room are their own town's.
- `ScaleCheck` 9: the bank is given capital before its city is copied
  (`TRACK_BANK_CAPITAL`) and neither copy's bank may fail, read by its
  failures (`getFailures()`, REV-EDU2 P1-2: the treasury resolves a failed
  bank in the same month, so `isInsolvent()` would be read too late). On this path the
  grown city's bank stood at its equity's nothing: one copy failed in month 1
  by 5.5 a copy, the other, 3.8 on the right side, in month 5. The schools'
  own figures track to six digits (fees 1.285769 a copy in both, month 1).
- `AshbourneMendsCheck` 3: the roads of its fixture are given the cash for
  them (its town's year now has a surplus of 545 thousand where the roads'
  cost needed funding).
- `ScaleCheck` 10: the 1900 town keeps its schools (a fixture says so) and is
  struck at month 138 (`HISTORICAL_FIXTURE_MONTHS`), so section 10 is the
  schools' scaling too, with `FoundingSchoolsCheck` 2 and section 9. Twelve
  strikes were tried, 96 to 150 (every six, 121 and 130). At 120, 132, 144 and
  150 the two copies part; 96, 102, 108, 114, 121,
  126, 130 and 138 do not. 120 and 150 miss a law and 132 and 144 stay inside
  it (people to 8.3e-3 of .015); 138 is the cleanest (people 4.4e-5, prices
  2.0e-5).
- What parts (traced by `-Dscale.housingTrace` and a lease trace): in all four
  a whole cell of households takes a different class of home in the one copy,
  SENIOR_ALONE (1,700 at 120, 1,350 at 132), ELDER_ALONE (1,000 at 144) or
  ELDER_COUPLE (183 at 150). At 120 two classes' rents are 5e-7 apart (1,159
  wanted of one against 2,009). At 150 it is an affordability line and no tie:
  the elder couples share a home two to a door at half its rent, D90's half is
  .0033471, and their one budget in month 1 is .0033933 in the city's copy
  (D90, 183 households) and .0033337 in the K-times copy (T100). The budgets
  part by 6.0e-5 a household. It is main's and not the schools': founded NONE at
  150 the same cell's budgets part by 6.2e-5 (.0011558 and .0010935) and no
  line is near, so nothing flips and every law holds; the savings of the two
  sizes part in month 1 by 1.6e-3 with the schools and 1.3e-3 without (the law
  is .016; 8.4e-4 at 138). What turns it into a missed law is the groceries'
  price, which rises 7.0% in a month at 150: in month 5 in the city's copy and
  in month 6 in the K-times copy (the price index .778 against .745), and in
  both copies in the same month at 138. The cause of the rise was not traced. So any
  path that moves can redden section 10 (HTI1's row); none of the four is
  EDU2's, and there is nothing to mend in it.
- `ScaleCheck`: the bank's equity identity reads a floor at the size of the sheet as well as of the equity: on this path the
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

- On 0.9.243 (SW2+ARL1 over MKR2's bundle) two more were red on the bundle:
  - `Village1900Check` 5, the 1900 home's village draws more arrivals than the
    stalled one "at the end of the five years" (the last five months): 7.8
    against 20.1, 71.6 against 1.3 on main. The village grows by rounds of homes
    and posts (2, 2, 2, 2 and 0 arrivals in months 54 to 58, then 28), so five
    months read where in a round month 60 falls. Twelve pairs on this tree (first
    houses 36 to 46, with the schools and founded NONE): ahead in ten over the
    last five months (the two behind are one with and one NONE) and in twelve
    over the last 24, 1.34 times or more. The law is read over 24 months
    (`GROWTH_MONTHS`): 330 against 241 here, about 455 against 207 NONE. At month
    120 the home's village is the larger in all twelve. Lost with the five months:
    only a stall in those five alone (REV-EDU2).
  - `MaterialsCheck` 14: the statement's month before had .52 kW of surplus of
    14,400 on main and none here (15.7 a month on), so the town is played five
    months and not four. Every other figure of the section is as it was.
  `AshbourneMendsCheck`'s roads are main's (MKR2 counts them to their quote): the
  cash EDU2 set for them is gone.
- The eight reds the bundle's named runs found on 0.9.243 (n13 to n16, each red
  with BKH1's hold off, `Bank.onCapitalPlan()` false, and green with the schools
  off, so EDU2's path). 0.9.243 moved them all the same way: SW2 gives the city's
  water works the crews first while water is short and ARL1 refuses bonds the
  interest alone lent (the test player's), so the fixtures' towns are played
  another month's crews and another month's cash, and the schools' students, who
  work less early, move them again. No bound is widened (REV-EDU2 found one that
  was, 15b's, and it is mended below) and no game class is touched. The law each
  now reads, with REV-EDU2's second look at 5b2c66bed taken:
  - `CurrencyRegimeCheck` 7 plays a year of prices rising `PRICE_RISE` so the
    inflation rule's dial is its own, and asserts it is not the peg's (the US's rate
    plus the spread). At 6% the rule's 7.96% stood beside the peg's 7.75% on main
    and 7.76% on this path: a hundredth of a point on the same side. The year rises
    9%; the assertion and the rule are as they were.
  - `PopulationCheck`, the dear twin: the law is the rent's effect alone, at most
    1 on every draw (REV-MR1, RES3). The line read the target against the draws at
    no pull at all, which is the law only while senior care's lift
    (`Migration.seniorCarePull()`, homes only) is smaller than the rent's cut; the
    played twin's homes pull is 1.157 (the rent's .968, senior care's lift 1.195,
    crime 1), the target 471.5 and the two draws 464.9. Each pull is now under the
    same pull with no rent in it, by the model's own `jobsPull(1, crime)` and
    `homesPull(getLastSeniorPull(), 1, crime)`, and the target under the draws at
    them. REV-EDU2: the first mend (dividing the twin's own pulls by its affordability)
    could not fail. Shown red by mutation: the rent dropped from `homesPull()` reads
    "the homes' pull 1.195030 under ... 1.195030 FAIL" alone (that line and nothing
    else of the harness), and from `jobsPull()` two lines red.
  - `HealthCheck` 15b, fees 0 and a premium serve the same people as fees 1x: the
    law is that what the clinics *offer* does not depend on who pays, and a fee
    turns away whoever cannot pay it (`served = offered x affordability`, the
    check's own section 12). The line read the served alone, the same thing only
    where a standard fee is within everybody's means. The people are the served and
    the priced out together, the insured city prices out nobody, and (REV-EDU2) the
    fee's half is bound by who could not pay, for served plus priced out is the
    offered whoever the fee turns away: every cell of half a household or more pays
    whole, exactly; what is left is at most 1e-4 of the offered (`FEE_PRICED_OUT`;
    read 1.4e-5 at the nurseries, 1.2e-5 at the wards); and each cell below 1 has
    its money under its basket and its bill. The cell is the one the affordability
    implied and the check now names it: the out of work whose EI has run out, .026 of
    a household, with .0000045 against a basket of .0098 and a full bill of .00077.
    The tolerance of the first line is the one before. The mutation: a care payment
    capped at .9 of the bill (`Household.affordCare()`) reds five of these lines
    (the cells, the naming, and the three of 1e-4; the mutant's 0 of 61 cells pay
    whole).
  - `ParkingCheck` 18, the empty cell: the cell outside the matrix with the
    largest bay bill was picked before the month the pool's transfer is struck,
    and a month later the lease had gone (a cell of a few households moves). The
    cell is picked again, in the same recipe's pool, in the month it is read.
  - `TownGridCheck` 4b: the Substation's first month had none of the contractor's
    crews. His month is his book's, and the book is what the other payers' orders
    hand him past the threshold (`Construction.handAbroad()`): with the schools off
    400 points were settled on it in the order's month and 154 were left, and on this
    path none was handed him that month (the book 0) and 160 were worked the next. The fixture
    plays on to the first month his crews worked, at most `CONTRACTOR_MONTHS` (6);
    it fails with none in six months. A late contractor is tolerated, not read.
  - `GroundSkipCheck` 1's premise, the ground holds `HORIZON` months' growth and
    not the skip's: the town's forecast at m242 was .04% a month, and a town
    standing still outgrows its ground in no skip. The town is played on to the
    first stop where the premise stands, m248 here (growth 1.058 over the horizon).
    The line "the landlords are never held for land" is main's known red (LP-G2).
  - `MonetaryCheck`, three lines. "the whole policy curve has no upward trend"
    is the third of ASH3's: the pooled effect and (b) read the demand channel with
    the groceries at the shelf's floor since the 40% rate's shortage is priced, and
    this read the observed curve (.75 of a point over the dial's range, .09 with the
    schools off). REV-EDU2: the shortage did not move it, for the non-shelter
    low-to-high effect is as it was (-7.77 against -7.52); the curve's low end
    fell: the mean CPI at 3 / 10 / 20 / 40% is 12.17 / 10.74 / 11.37 / 12.42 against
    13.50 / 13.15 / 12.70 / 13.52, the rents' (below). It reads the curve at the
    floor, with the same bound (`ORDERING_RESOLUTION`; -1.66 points), and prints both
    slopes. The towns' effects at the floor are as they were (16 of 16 positive, +2.02
    points pooled against +2.10) and a broken demand channel still fails the pooled
    point, (a) and (b). New (d): wherever a rate's shelf closes over its floor the
    groceries ran short in its window ((c) reads the 3 and 40% runs only). 64 of 64
    rates of 16 towns: 21 close over by 12.6% or more, each short; town 21's 3 and 10%
    runs close 1.25 and .93% over with none (a shelf settling after the January
    solve of month 61, `SHELF_SETTLING` 2%). The two rents' lines are known reds.
  - Named under `## known-reds`, with the same probe (hold off red, schools off
    green), for a mend was not obvious: `MonetaryCheck`'s "that higher-rate supply
    shortage raises the same class's rents later" and its paid-rent twin. The law
    stated is that fewer homes started at the higher rate raise the rents later
    (starts fall, and it is asserted: 78 at 3%, 54 at 10%). The sign it reads is
    not the town's alone (REV-EDU2, read again off the logs' family rent per
    capacity at the window's end, 10% against 3%): with the schools it is lower in 16
    of the 17 towns (mean -3.4%, the original -4.4%) and lower at 20 and 40% in
    all 17 (-4.2%, -4.7%); with the schools off lower in 9 of 17 (mean -.9%, the
    original +.4%). So main's line held on one seed at about even odds, and on this
    path demand outweighs the supply shortfall across the towns. (The C01 rent itself,
    -.04%, is printed for the original town only.) What decides it, the demand the
    rate cuts against the supply it cuts (Dias and Duarte find rents rise after a
    tightening), is queued under HT1-H as RTS1.
  - `DenominationCheck`'s "a decade on, as many people live there, to the person"
    is red on the gate box (n16) and green on the laptop (n17) on this same tree:
    the eighth of the "a decade on" lines, whose seven siblings are main's known
    reds on HCT1 (2026-11-30). The decade's twins part in the housing clearing's
    last digit and which last digit each machine's arithmetic leaves; on the box it
    parts far enough to move one person. Named on HCT1. The schools' and the hold's
    arms would say nothing (it is the machine).

- The bundle's first ALL dry run (6973ff48a, on 0.9.244; 13 unnamed lines, three
  harnesses). Two are EDU2's own effect met by a fixture and one is the box's path:
  - `KeptCheck` (five lines; it was the dry run's to read). Sections 99 to 101 read
    the research schools and the no-researcher line as they were before the
    founding faculty (EDU2's `ResearchView.schoolRows()` gives them a row of their
    own, kind NONE, last). The kinds of school are the three standing and the
    faculty's row; the schools' cards on Services are the standing schools' alone
    (the faculty has no building), and the played city's Overview says its
    researchers are the schools' own staff and claims no post a grant bought. The
    line "with no researcher there is no such line" now reads a city with no
    researcher, founded without the founding faculty, for a founded city has some.
  - `LongPlaytest` section 13, "the books closed WITH their own lines": the
    240-month industrial city fired no `UnsettledIncome` (0 of 240; main's run
    fired it). The line arises only in the month the first college's first intake is
    paid its tuition grant with no student household yet counted (RES3c), and a
    founded city has students, and so the household, from its first month since
    EDU2. The section's city is founded without the founding's schools
    (`FoundingSchools.NONE`) and the new college's first intake is its first again.
    The line, the 1e-4 of the money audit and the bounds are as they were; the
    founded city's schools are in the trace's 2,400 months.
  - `PassThroughCheck` section 3, "fixture: the imported cost sets the shelf in both
    twins in each of the 12 months" (11 of 12, the floor 1.00 to 1.39 times the
    opening price) with its law, main's known red (the pass-through, -58.6% of the
    step). The box's path alone: on the laptop this tree reads 12 of 12 (1.26 to
    1.39) and 12.6%, the schools off 12 of 12, the hold off 12 of 12, and main's
    box run 12 of 12 and 12.9%. The twins' saved city ends 240 months with the
    D$ at .3427 on the box and .3477 on the laptop (a last digit, HCT1's class), and
    in one month of one twin the shops' own basket cost stood under the opening
    price. Not traced past that month. Named on HT1-H beside the three rows of the
    same section's fixture that main carries.
- The bundle's second ALL dry run (f004ac691, on 0.9.244) is green: exit 0 on the
  gate box, no unnamed line, 2,186 s; run
  `/home/jerus/cbs/runs/cbs-gate-EDU2-glkY52Yc`. Its reds are main's and the ship
  file's rows: DenominationCheck's person to the decade (HCT1), PassThroughCheck's
  twelve months (HT1-H) and the rents' two lines of MonetaryCheck (HT1-H).

## For the ensemble (REV-EDU2's reader's list)

- 34 students at month 60, so a median 9% fewer people and 12 to 14% fewer
  workers at months 60 to 120.
- "Regained by month 300" is 8 of 12 villages (sd 41%): read T1, ZERO_HOT and
  SHOCK's T2 as before and expect no sure sign at month 300.
- The university band is about 25 at month 120 (4 without) and 79 (14) at 300:
  read skills and R2 for it.

The bundle (BKH1 with it, merged at 7eb758ee6 from 9df229461):

- One 80 for both, in pairs by seed against the newest baseline. BKH1's list is
  `docs/queue/BKH1-notes.md`, "Reading the 80": over about 175 failures or 65
  runs with one is a finding (set on 0.9.239's 139 in 57: restate both on a
  newer baseline), as is a failure within 24 months after a withheld month.
  Do not read the stance's month count: it counts the plan's months now.
- A smaller village moves mortgages, homes and building loans in level, so read
  those a head.
- The split, if one is over its line, on the failing policy only: `Bank.
  onCapitalPlan()` made to return false is main's on every line of the 8 trace
  files (BKH1-M, 2,405 months), so a hold-off build of this branch is EDU2
  alone and hold-on against hold-off is BKH1 alone.

## The ensemble (the bundle, one 80)

On the box at db8573057 (0.9.243 in, the last game class of the branch is
BKH1's merge and main's), runs in `/home/jerus/cbs/tools/db8573057bb68702a16f69ab9d24673c5d3b5c5e/target/ensemble/EDU2`,
scored here; `docs/ensemble/EDU2.md`. Against 0.9.243 (SW2b): hard 10 of 10, M1 0,
F1 0, 22 of 26 criteria (21 of 25). Everything below is against 0.9.243 and in
pairs by seed (a median of the pairs' ratios, and how many of 16 rose).

- T1: 40,000 people at month 564 (489 to 611) against 624 (508 to 1,150); 0.9.242
  had 590. The baseline's slow seeds 1, 3 and 7 are ARL1's, so the tail is read
  with them in mind.
- AUTO2 people: month 60 1.00 (8), 120 1.05 (8), 300 1.20 (10), 600 1.30 (11),
  720 1.76 (11), 1,200 1.17 (10), 2,400 .98 (8). No sure sign at 300, as the
  reader's list said; ahead at 480 to 720 in 11 or 12 of 16, level at 2,400.
- SHOCK's T2 264k against 156k (1.31 in pairs at month 840, 11) and HIGH's 138k
  against 55k (1.47, 12): the same early growth. Both PASS; HIGH's was FAIL.
- K2 (SHOCK, info) FAIL: inflation m720-840 3.56% against 2.61%, and minus the
  twin's -.08% against -.06%: the level is the twin's (AUTO2's price index is
  1.34 in pairs at month 840, with the larger city), not the shock's.
- A1 8 of 16 in band against 11, median 2.96% against 2.92%: the band's edge is
  3.00%. Unattributed beyond the larger young city.
- The young city's inflation (m240-600) is 4.19% against 3.07%, with gdp 1.4 to 2
  times at months 300 to 600. Not the only reading: people are 1.2 to 1.3 times
  there, so it is the growth's, unattributed in detail.
- R2 .32 against .31. Skills are not in the CSV; the university band is read in
  the notes above. A student moves no served measure: the schools read 1 in both.
- Bank failures 120 in 63 runs against 114 in 58: BKH1's line, restated on this
  baseline (the same 2 x 17 over its total, and 8 runs over its 58), is about 148
  and 66. A pair's difference has a standard deviation of 2.1. The largest rise is
  seed 2's, 1 to 6 in AUTO2, SHOCK, HIGH and ZERO_SLACK alike: four of the six at
  months 105 to 112 and two at 398 and 402, in a town whose baseline failed at 258.
  Before month 200, 6 of 16 AUTO2 seeds have a failure against 3: not a finding on
  that count, and not a withheld month (a plan is read after a fall), but the
  earliest of the list to watch.
- Not read, because the ensemble's CSV has no trace: the stance, the preferred's
  arrears and the dividends against buybacks, failures within 24 months after a
  withheld month (no seed's failures reached the line that asks for the traces).
- No split arm was owed: nothing failed that is hard or over its line.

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
- EDU3 (a Queued row, the next step): attendance by year. A stage that
  teaches a share of its age lets 1900 have its high school, so that one in
  ten gets the diploma; a high school a 1900 city builds teaches every teen it
  can seat now, and the same of its college. Recommend it after RW1.
- My `--pick` on the box was stopped twice by a `gate --status` there: main's
  GB8 row (5514bd914), so none of mine.
- HTI1 (a Queued row): whole household cells flip between two classes of
  home, on a hair of rent (120) or a budget at a home's half rent (150), and a
  third of twelve strikes part (above). Recommend a smooth share over the tie
  and over the affordability line, with a control on main's path.
- Children of a village of 124 have 61 elementary places for 6 of the age:
  the spare is real (a town's school serves the country about it too) and
  costs nothing.
- The launch price: students not working is [J]'s own rule; a village of 124
  with 28 university places loses workers for it (a median 12 to 14% at months
  60 and 120, above). Recommend leaving it.
