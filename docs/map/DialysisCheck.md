# DialysisCheck.java - 721 lines · 26 methods · 5 constants · harnesses

`ham/citybuildersim/DialysisCheck.java` - generated 2026-12-07 by CodeMap; line numbers are as of that run.

> Proves kidney failure's pool (MED5, KidneyPool): its incidence by band is USRDS's, M4's ramp serves it at general care's coverage
> from history's month or the city's find, and the new patients it does not serve are kidney failure's dead in the fourth risk.
> 
> WHY. Before MED5 dialysis (M4) moved nothing: kidney failure was a named share of today's base, held at its 1900 history, and the
> catalogue's row was typed "moves nothing". health.md 10.4 builds the pool: people enter it at USRDS's incidence by age, dialysis
> keeps them alive at its own death rate, and a city without dialysis, or without the general care to give it, loses its incidence each
> year. A pool whose incidence was mistyped, whose ramp ran from the wrong month, or whose unserved never reached the causes of death
> would move the dying silently, so each is held to its source and to the model's own readings.
> 
> What this has to prove:
> 
>   1. the incidence and the dialysis deaths are USRDS's: each band lies within its groups' rates, the bands written out where one group
>      or two make them, and the bands at the US's 2023 people give A.2's all-ages 378.3 a million
>   2. the adults' history: the knots are the three adult series' ratios to 2023, held before 1980 and 1 from 2023, the other bands
>      today's in every month; a city before dialysis dies of kidney failure within the US's record before dialysis, 1950 to 1960, and
>      its elders within a third of the US's 85 and over in the 1950s
>   3. M4's ramp: nought to research.json M4's month, 1 from DIALYSIS_FROM + DIALYSIS_YEARS, the least squares through nought of the
>      measured served shares and within .1 of each, a default city's on history's, and a find ahead moves it earlier by its months
>   4. a city with no M4 loses its whole incidence: nobody served, nobody pooled, the year's unserved the bands' people times
>      incidence, and a city that found M4 ahead loses fewer
>   5. a fully served city keeps its pool at the dialysis death rate: nobody unserved, the pool's dead the pool times
>      ON_DIALYSIS_DEATHS' monthly chance, the steady pool a fixed point, and at the US's people it lies between USRDS's 2023 dialysis
>      and all kidney failure a million
>   6. the unserved at low coverage: the unserved share is one less the coverage, a fall in coverage keeps the pool, and a month with no
>      general care, or before M4, takes it
>   7. the pool ages and leaves with the cohorts at the month's end: what ages leaves one band for the next and nothing is lost, and the leavers' share,
>      the discharged families' too, leaves each band
>   8. the causes of death book the unserved as kidney failure: rates() places the row (and the call without it does not), book()
>      gives kidney failure's excess the unserved, a served city has none, and ratePer100k1900() counts the pool's incidence and
>      the named rate less its dialysed
>   9. the save: the state round-trips to the bit, a null or a wrong length is refused and changes nothing, and an empty pool (a save
>      from before MED5) fills
>  10. today's named kidney dead hold the dialysed's: each band's dialysed share is its treated incidence over its coded rate, at most
>      the whole; before M4 the base loses it (undialysed()), less as the ramp serves and none from its end; a city that found M4 ahead
>      names its dialysed earlier; and the elders, whose kidney dead are mostly never dialysed, die no more in 2000 than in 1981
> 
> The 1901 city is CausesOfDeathCheck's: Canada's 1901 pyramid at 100,000 people.

**Uses:** [KidneyPool](KidneyPool.md) (146), [AgeBand](AgeBand.md) (68), [CausesOfDeath](CausesOfDeath.md) (53), [PopulationCohorts](PopulationCohorts.md) (8), [CausesOfDeathCheck](CausesOfDeathCheck.md) (7), [MedicalRows](MedicalRows.md) (7), [CityCalendar](CityCalendar.md) (5), [ResearchCatalog](ResearchCatalog.md) (3), [MedicineCheck](MedicineCheck.md) (2), [PolicyDates](PolicyDates.md) (1)

## Sections

| line | section |
|---:|---|
| 74 | · the check's own readings |
| 157 | 1. the incidence and the dialysis deaths are USRDS's |
| 214 | 2. the adults' history |
| 283 | 3. M4's ramp |
| 344 | 4. a city with no M4 loses its whole incidence |
| 388 | 5. a fully served city keeps its pool at the dialysis death rate |
| 423 | 6. the unserved at low coverage |
| 479 | 7. the pool ages and leaves with the cohorts |
| 538 | 8. the causes of death book the unserved as kidney failure |
| 593 | 9. the save |
| 634 | 10. today's named kidney dead hold the dialysed's |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `DialysisCheck.out` | `System.out` |  |
| 76 | `DialysisCheck.BANDS` | `AgeBand.values()` |  |
| 77 | `DialysisCheck.KIDNEY` | `Cause.KIDNEY.ordinal()` |  |
| 278 | `DialysisCheck.US_85_1950S` | `{ 442.2, 383.4, 309.0, 279.9, 235.9, 217.2, 215.1, 198.7, 186.2, 151.9 }` | The US's deaths of nephritis and nephrosis (ICD-6 590-594) a 100,000 people of 85 and over, 1950 to 1959 (NCHS HIST290F) [DK-43]. |
| 281 | `DialysisCheck.US_65_74_1950S_MEAN` | `47.4, US_75_84_1950S_MEAN = 115.0` | ...and the means of 1950-59 at 65-74 and 75-84, which the seniors' 70-85 straddle, printed beside them [DK-43]. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 675 | **type** `public class DialysisCheck` | Proves kidney failure's pool (MED5, KidneyPool): its incidence by band is USRDS's, M4's ramp serves it at general care's coverage from history's month or the city's find, and the new patients it does not serve are kid... |
| 53 | 3 | `static void check(String label, boolean ok)` |  |
| 58 | 5 | `static void check(String label, boolean ok, String found)` | The same, with what was found printed under a failure. |
| 64 | 4 | `static void near(String label, double actual, double expected, double tolerance)` |  |
| 70 | 3 | `static void nearRel(String label, double actual, double expected, double rel)` | Within a relative tolerance of the expected value. |

### the check's own readings (lines 74-156)

| line | len | member | says |
|---:|---:|---|---|
| 79 | 3 | `static int month(int year, int monthOfYear)` |  |
| 84 | 3 | `static double decimalYear(int month)` | A game month's decimal year, January 1900 being 1900.0. |
| 89 | 3 | `static int monthAtOrAfter(double decimalYear)` | The first game month whose decimal year is at or after a decimal year. |
| 94 | 3 | `static double[] city1901()` | The 1901 city's people by band, 100,000 in all. |
| 99 | 5 | `static double[] usPeople()` | The US's 2023 people by band, as KidneyPool splits its groups. |
| 106 | 3 | `static double q(int b)` | A band's monthly chance of dying on dialysis. |
| 111 | 3 | `static double entered(double[] people, int b, int month)` | A band's month of new patients: its people times its incidence, over twelve. |
| 116 | 7 | `static KidneyPool holding(double[] pool)` | A pool holding these people by band, its flows nought. |
| 124 | 5 | `static double[] pool(KidneyPool k)` |  |
| 130 | 5 | `static double sum(double[] v)` |  |
| 137 | 3 | `static MedicalRows m4Ahead(int monthsAhead)` | A research that found M4 this many months before the world, as a 1900-way city knows it. |
| 141 | 15 | `public static void main(String[] args)` |  |

### 1. the incidence and the dialysis deaths are USRDS's (lines 157-213)

| line | len | member | says |
|---:|---:|---|---|
| 159 | 54 | `static void sectionOne()` |  |

### 2. the adults' history (lines 214-282)

| line | len | member | says |
|---:|---:|---|---|
| 216 | 60 | `static void sectionTwo()` |  |

### 3. M4's ramp (lines 283-343)

| line | len | member | says |
|---:|---:|---|---|
| 285 | 58 | `static void sectionThree()` |  |

### 4. a city with no M4 loses its whole incidence (lines 344-387)

| line | len | member | says |
|---:|---:|---|---|
| 346 | 41 | `static void sectionFour()` |  |

### 5. a fully served city keeps its pool at the dialysis death rate (lines 388-422)

| line | len | member | says |
|---:|---:|---|---|
| 390 | 32 | `static void sectionFive()` |  |

### 6. the unserved at low coverage (lines 423-478)

| line | len | member | says |
|---:|---:|---|---|
| 425 | 53 | `static void sectionSix()` |  |

### 7. the pool ages and leaves with the cohorts (lines 479-537)

| line | len | member | says |
|---:|---:|---|---|
| 481 | 56 | `static void sectionSeven()` |  |

### 8. the causes of death book the unserved as kidney failure (lines 538-592)

| line | len | member | says |
|---:|---:|---|---|
| 540 | 52 | `static void sectionEight()` |  |

### 9. the save (lines 593-633)

| line | len | member | says |
|---:|---:|---|---|
| 595 | 38 | `static void sectionNine()` |  |

### 10. today's named kidney dead hold the dialysed's (lines 634-721)

| line | len | member | says |
|---:|---:|---|---|
| 636 | 85 | `static void sectionTen()` |  |

