# KidneyPool.java - 453 lines · 29 methods · 21 constants · model

`ham/citybuildersim/KidneyPool.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The people living with kidney failure, band by band: who enters it each
> month, whom dialysis serves, and who dies of it unserved (MED5,
> docs/studies/health.md 6, call 2 (a)).
> 
> WHY. Kidney failure was one of today's causes (MED2), a named share of the
> base at Canada's 2024 rate with a history factor, and dialysis (M4) moved
> nothing: a city in 1900 and a city with no hospital lost no more of their
> people to it than a city today. But untreated kidney failure kills in days
> to weeks [DK-38], and dialysis turned that death into years as a patient.
> The pool holds those patients. Each month the city's people enter it at the
> US's incidence by age [DK-40]; the share dialysis serves joins it, and the
> rest die in the month, booked as kidney failure: the cohorts' fourth
> competing risk, beside the causes of 1900. The served die at the dialysis
> death rate, and those deaths are in today's base already, so they are not
> added again. Before March 1960 nobody is served, so a 1900 city loses its
> whole incidence each year: the deaths dialysis later removed.
> 
> WHO SERVES IT (call 2 (a)): general care. Canada's dialysis is the
> hospitals', 27 regional renal programmes running 94 locations [DK-28], and
> the General Hospital's figures are today's, dialysis in them; so the pool
> is served at general care's coverage once M4 is known, on history's ramp
> from its row's month (servedShare()), and nothing new is built or billed.
> 
> THE SERVED KEEP THEIR PLACES. The month's new patients are served at the
> month's share, and the rest die; a patient on dialysis keeps a place while
> general care serves anybody at all, since a renal programme does not drop
> its patients when the city outgrows its hospitals, the way the share falls
> between two openings. Only a month with no general care, or before M4, takes
> the pool with it.
> 
> NOBODY DIES HERE. Like CausesOfDeath, this class says how likely each band
> is to die unserved this month; PopulationCohorts does the dying, off the
> same opening balance as the other risks, and CausesOfDeath books it under
> KIDNEY. The pool ages with the cohorts and leaves the city with them, at
> the month's end once theirs is whole (follow()), so a save keeps it moved.

**Uses:** [AgeBand](AgeBand.md) (14), [CityCalendar](CityCalendar.md) (4), [MedicalRows](MedicalRows.md) (3), [PopulationCohorts](PopulationCohorts.md) (1)

**Used by (7):** [CausesOfDeath](CausesOfDeath.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [DialysisCheck](DialysisCheck.md), [Game](Game.md), [MedicineCheck](MedicineCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 44 | THE INCIDENCE - USRDS's, by age [DK-40] |
| 256 | DIALYSIS - M4's ramp, and who the served lose |
| 263 | · state |
| 280 | THE MONTH |
| 377 | · reading it |
| 406 | · saving |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `KidneyPool.BANDS` | `AgeBand.values()` |  |
| 59 | `KidneyPool.GROUP_FROM` | `{ 0, 5, 10, 14, 18, 22, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85 }` | The groups' first ages, the next group's first age its end; the last runs to 120, AgeBand's end. |
| 62 | `KidneyPool.PEOPLE_2023` | `{ 18_511_160, 20_152_757, 16_526_291, 17_641_653, 17_408_648, 13_144_624, 22_...` | The US's people in each group on 1 July 2023 (table M.1) [DK-40]. |
| 68 | `KidneyPool.NEW_PER_MILLION_2023` | `{ 12.2, 5.5, 11.7, 17.1, 26.5, 45.3, 80.1, 129.9, 174.0, 252.9, 370.3, 491.9,...` | The US's new kidney-failure patients per million people of each group in 2023, unadjusted (table A.2) [DK-40]: those starting dialysis or taking a kidney. |
| 73 | `KidneyPool.ON_DIALYSIS_2023` | `{ 463, 266, 280, 557, 1_097, 1_859, 6_222, 12_106, 18_063, 25_505, 34_616, 48...` | The US's patients on dialysis in each group on 31 December 2023 (table D.6) [DK-40]: the weights of the death rates. |
| 78 | `KidneyPool.DEATHS_PER_1000_2023` | `{ 79.9, 56.5, 30.0, 26.2, 38.5, 41.7, 47.6, 62.1, 63.2, 77.5, 89.6, 107.9, 12...` | Deaths per 1,000 patient-years on dialysis in each group in 2023, unadjusted (table H.4) [DK-40]. |
| 83 | `KidneyPool.INCIDENCE` | `byBand(NEW_PER_MILLION_2023, PEOPLE_2023, 1e-6)` | The chance a person of each band enters kidney failure in a year, today, in band order: USRDS's 2023 by age (above). |
| 86 | `KidneyPool.ON_DIALYSIS_DEATHS` | `byBand(DEATHS_PER_1000_2023, ON_DIALYSIS_2023, 1e-3)` | The chance a patient on dialysis of each band dies in a year, in band order: USRDS's 2023 by age, weighted by its patients (above). |
| 102 | `KidneyPool.ADULT_SERIES_YEARS` | `{ 1980, 1990, 2000, 2016 }` | The years of the US's adults' series: 1980, 1990 and 2000 from the 2013 ADR's table A.2 [DK-42], 2016 from the 2018 ADR's [DK-41]. |
| 105 | `KidneyPool.YOUNG_ADULT_SERIES` | `{ 55.6, 103.3, 123.1, 136.0 }` | The US's new patients per million aged 20-44 in each (22-44 in 2016), unadjusted [DK-41, DK-42]... |
| 108 | `KidneyPool.MIDDLE_ADULT_SERIES` | `{ 156.2, 370.6, 514.8, 551.9 }` | ...aged 45-64... |
| 111 | `KidneyPool.OLDER_ADULT_SERIES` | `{ 232.8, 736.7, 1270.0, 1159.6 }` | ...and aged 65-74, which holds the band's 65-69 [DK-41, DK-42]. |
| 114 | `KidneyPool.ADULT_2023` | `{ 127.2, 552.7, 994.6 }` | The same three groups in 2023, unadjusted (2025 ADR table A.2: 18-44, 45-64 and 65-74) [DK-40]. |
| 122 | `KidneyPool.ADULT_INCIDENCE_H` | `adultHistory()` | The adults' incidence over today's, {year, factor}: each series year's three groups over 2023's, weighted by the adults' new patients of 2023 in 18-44, 45-64 and 65-69. |
| 125 | `KidneyPool.SERVED_YEARS` | `{ 1980, 1990 }` | The share of kidney failure the US's dialysis took in a year: 1980 and 1990, the two years the line runs through below... |
| 128 | `KidneyPool.SERVED_ADJUSTED` | `{ 87.1, 237.5 }` | ...its new patients per million in each, adjusted to its 2011 people by age, sex and race (2018 ADR table 1.1) [DK-41]... |
| 131 | `KidneyPool.SERVED_ADJUSTED_2016` | `348.2` | ...and in 2016, the series' last year, taken as all served. |
| 134 | `KidneyPool.DIALYSIS_FROM` | `1960 + 2 / 12.0` | The year M4's ramp starts: March 1960, Clyde Shields in Seattle, the row's own month (research.json M4) [DK-27], so a find ahead takes it from nought. |
| 145 | `KidneyPool.DIALYSIS_YEARS` | `rampYears()` | The years it takes to serve everybody: the straight line from DIALYSIS_FROM through the share served in mid-1980 and mid-1990, least squares through nought. |
| 261 | `KidneyPool.ROW` | `"M4"` | Dialysis's row in the catalogue (research.json M4: Seattle, March 1960). |
| 409 | `KidneyPool.STATE_LENGTH` | `4 * BANDS.length + 1` | The state's length: the pool, then last month's entered, unserved and served dead by band, then the share served. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 266 | `private final double[] pool` | The people living with kidney failure whom dialysis serves, by band. |
| 269 | `private final double[] lastEntered` | The people who entered the pool's ages of kidney failure last month, by band: served and unserved. |
| 272 | `private final double[] lastUnserved` | Those of them, and of the pool, whom dialysis did not serve last month, by band: the dead of it booked as kidney failure. |
| 275 | `private final double[] lastServedDead` | The served who died last month, by band, at the dialysis death rate: deaths of today's base, not added again. |
| 278 | `private double lastServed` | The share dialysis served last month: general care's coverage times M4's ramp. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 414 | **type** `public final class KidneyPool` | The people living with kidney failure, band by band: who enters it each month, whom dialysis serves, and who dies of it unserved (MED5, docs/studies/health.md 6, call 2 (a)). |

### THE INCIDENCE - USRDS's, by age [DK-40] (lines 44-255)

| line | len | member | says |
|---:|---:|---|---|
| 148 | 4 | `public static double incidence(AgeBand band, int month)` | A band's chance of entering kidney failure in a year in a game month: INCIDENCE times the adults' history. |
| 154 | 5 | `static double servedShareMeasured(int year, double adjusted)` | The share of today's kidney failure the US's dialysis served in a calendar year of SERVED_YEARS' (or 2016): measured as DIALYSIS_YEARS' sentence says. |
| 161 | 9 | `static double incidenceAtUs(double year)` | the pool's incidence over today's at the US's 2023 people, in a decimal year: each band's new patients of 2023 times its history |
| 172 | 8 | `static double usPeople(AgeBand band)` | the US's people of a band in 2023, each group's split evenly by year of age |
| 181 | 14 | `private static double[] byBand(double[] rate, double[] weight, double unit)` |  |
| 197 | 5 | `static int group(int age)` | the group a single year of age is in |
| 204 | 4 | `static int width(int g)` | a group's years: to the next group's first age, the last to AgeBand's end |
| 209 | 19 | `private static double[][] adultHistory()` |  |
| 229 | 9 | `private static double rampYears()` |  |
| 240 | 10 | `private static double along(double[][] knots, double year)` | knots {year, value} joined in a straight line, the first's value before it and the last's after it |
| 252 | 3 | `private static double decimalYear(int month)` | a game month as a decimal year, January 1900 being 1900.0 |

### DIALYSIS - M4's ramp, and who the served lose (lines 256-262)

### state (lines 263-279)

### THE MONTH (lines 280-376)

| line | len | member | says |
|---:|---:|---|---|
| 285 | 4 | `public static double servedShare(int month, double generalCoverage, MedicalRows rows)` | The share dialysis serves in a game month: general care's coverage, held to [0, 1], times M4's ramp. |
| 297 | 6 | `public static double ramp(int month, MedicalRows rows)` | M4's ramp in a game month: history's straight line from DIALYSIS_FROM over DIALYSIS_YEARS, nought before it and 1 after, moved earlier by the months the city found M4 ahead of the world (as a step's, R2f: so a find ah... |
| 318 | 26 | `public double[] month(int month, double[] people, double generalCoverage, MedicalRows rows)` | Plays the pool's month and gives each band's MONTHLY chance of dying of kidney failure unserved, to hand CausesOfDeath.rates() as kidney failure's row of the fourth risk. |
| 360 | 16 | `public void follow(PopulationCohorts cohorts, double[] discharged)` | Moves the pool with the cohorts once their month is whole: what aged moves up a band at the cohorts' promoted share, the top band first so nobody moves twice; then each band keeps the share of its people who stayed in... |

### reading it (lines 377-405)

| line | len | member | says |
|---:|---:|---|---|
| 380 | 1 | `public double getPool(AgeBand band)` | The people in the pool in one band: living with kidney failure, served by dialysis. |
| 383 | 1 | `public double getPool()` | The people in the pool, every band. |
| 386 | 1 | `public double getLastEntered(AgeBand band)` | The people who entered kidney failure last month in one band, served and unserved. |
| 389 | 1 | `public double getLastEntered()` | The people who entered kidney failure last month, every band. |
| 392 | 1 | `public double getLastUnserved(AgeBand band)` | The people dialysis did not serve last month in one band: the new it could not take, and the pool in a month that served nobody; they die of kidney failure in the month. |
| 395 | 1 | `public double getLastUnserved()` | The unserved last month, every band. |
| 398 | 1 | `public double getLastServedDead(AgeBand band)` | The served who died last month in one band, at ON_DIALYSIS_DEATHS: deaths of today's base, not booked again. |
| 401 | 1 | `public double getLastServedDead()` | The served who died last month, every band. |
| 404 | 1 | `public double getLastServed()` | The share dialysis served last month: general care's coverage times M4's ramp. |

### saving (lines 406-453)

| line | len | member | says |
|---:|---:|---|---|
| 412 | 10 | `public double[] getState()` | The state, in order: the pool by band, last month's entered, unserved and served dead by band, the share served. |
| 424 | 10 | `public boolean restore(double[] saved)` | Puts a saved state back; false, and nothing changed, for a null (a save from before MED5) or a wrong length. |
| 436 | 7 | `public void reset()` | An empty pool, as a city founded today or a save from before MED5 begins. |
| 444 | 5 | `private static double sum(double[] a)` |  |
| 450 | 3 | `private static double clean(double v)` |  |

