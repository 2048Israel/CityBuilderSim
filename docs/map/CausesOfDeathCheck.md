# CausesOfDeathCheck.java - 1,383 lines · 42 methods · 13 constants · harnesses

`ham/citybuildersim/CausesOfDeathCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Proves the causes of death of 1900 (R0b, slice 1): the model on its own,
> before the month hands its rates to the cohorts. Every claim below sets its
> own cause and is asserted against the model's constants and methods.
> 
>   1. the constants hold together (shares, seasons, the influenza's months, history's ends)
>   2. a 1900 city dies of each cause at its 1900 rate
>   3. the split leaves a 1900 baby's death rate where it was
>   4. seasons and outbreaks (and Health's own mean severity, measured)
>   5. history on its dates
>   6. the city's conditions raise a cause, never lower it
>   7. the 1918 influenza
>   8. booking the dead, the TB sick and the save
>   9. a real city's month books the causes (slice 2: the cohorts' fourth competing risk)
>  10. the 1918 influenza in a real city: its dead, its sick on Health's rate, its notice
>      (a) reloads played on, to the bit: the bulk-stocked city at months 3, 12 and 60, and January to March 1919
>          on both that city and the playtest's founding (SR1)
>      (b) the fixtures' hold kept across a load: a held twin loaded from September 1918 stays held to March 1920
>      (c) September 1918 twins with only Health's influenza held off: no delayed ring deaths beyond their economic drift (R0h)
>  11. today's causes (MED2): each share against Canada's 2024 rate
>  12. their history: H on its knots, 1 from 2024 on, the base's factor exactly 1 there and for babies and children
>  13. the base conserves: the named and the rest sum to the base by band, every month 1900-2100, and in a real run
>  14. naming is not dying: the bands and years the study calls a naming keep their deaths; the save holds the book
>  15. every band's 1921, 1951 and 1981 deaths in the default city against Statistics Canada's life tables
> 
> The 1900 city of sections 2, 4, 5 and 6 is Canada's 1901 pyramid at 100,000
> people with no childcare (the swing at its top), general care for everybody,
> piped water, nobody hungry, and the mean outbreak running. Sections 9 and 10
> play one real city, founded in 1900, a month at a time.

**Uses:** [CausesOfDeath](CausesOfDeath.md) (186), [AgeBand](AgeBand.md) (88), [Game](Game.md) (29), [Sickness](Sickness.md) (7), [MedicalRows](MedicalRows.md) (7), [Health](Health.md) (6), [PopulationCohorts](PopulationCohorts.md) (5), [MoneyAudit](MoneyAudit.md) (5), [CityCalendar](CityCalendar.md) (3), [Healthcare](Healthcare.md) (3), [GameFiles](GameFiles.md) (3), [MedicineCheck](MedicineCheck.md) (3), [LongPlaytest](LongPlaytest.md) (3), [CareType](CareType.md) (3), [DeterminismCheck](DeterminismCheck.md) (2), [BuildingManager](BuildingManager.md) (1), [Founding](Founding.md) (1), [Notice](Notice.md) (1)

**Used by (1):** [MedicineCheck](MedicineCheck.md)

## Sections

| line | section |
|---:|---|
| 198 | · 1. the constants hold together |
| 245 | · 2. a 1900 city dies of each cause at its 1900 rate |
| 264 | · 3. the split leaves a 1900 baby's rate where it was |
| 325 | · 4. seasons and outbreaks |
| 374 | · 5. history on its dates |
| 409 | · 6. the city's conditions raise a cause, never lower it |
| 463 | · 7. the 1918 influenza |
| 495 | · 8. booking the dead, the TB sick and the save |
| 640 | 11-15. TODAY'S CAUSES (MED2): named shares of the base, with history's factor |
| 707 | · 11. each share against Canada's 2024 rate |
| 750 | · 12. their history |
| 792 | · 13. the base conserves |
| 873 | · 14. naming is not dying; the save |
| 918 | · 15. against the life tables |
| 985 | 9. A REAL CITY'S MONTH BOOKS THE CAUSES |
| 1042 | 10. THE 1918 INFLUENZA IN A REAL CITY |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 59 | `CausesOfDeathCheck.CAUSES` | `Cause.values()` |  |
| 60 | `CausesOfDeathCheck.BANDS` | `AgeBand.values()` |  |
| 61 | `CausesOfDeathCheck.BABY` | `AgeBand.BABY.ordinal()` |  |
| 62 | `CausesOfDeathCheck.CHILD` | `AgeBand.CHILD.ordinal()` |  |
| 63 | `CausesOfDeathCheck.TEEN` | `AgeBand.TEEN.ordinal()` |  |
| 64 | `CausesOfDeathCheck.ADULT` | `AgeBand.ADULT.ordinal()` |  |
| 67 | `CausesOfDeathCheck.CITY` | `100_000` | The people in the 1900 city. |
| 645 | `CausesOfDeathCheck.TABLE_YEARS` | `{ 1921, 1951, 1981 }` | The three life tables' years: Statistics Canada's abridged tables for 1920-22, 1950-52 and 1980-82, both sexes [LT-N]. |
| 648 | `CausesOfDeathCheck.TABLE_AGES` | `{ 0, 1, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90 }` | The tables' ages, 90 and over the last interval. |
| 654 | `CausesOfDeathCheck.TABLE_L` | `{ { 100000, 91774, 89179, 87970, 87087, 85854, 84264, 82586, 80892, 78884, 76...` | Survivors at each age of 100,000 born, lx, [table][age]: D. |
| 661 | `CausesOfDeathCheck.TABLE_T` | `{ { 5972624, 5878313, 5518588, 5075715, 4638066, 4205567, 3780181, 3363036, 2...` | The years lived from each age on, Tx, [table][age], the same tables [LT-N]. |
| 921 | `CausesOfDeathCheck.ELDER_TOLERANCE` | `.05` | The elders' deaths in the default city stay this close to the life table in each table year: the fit's tolerance (MED2 notes). |
| 924 | `CausesOfDeathCheck.BAND_TOLERANCE` | `{ 9, 9, 9, 9, 9, 9 }` | Every other band's, the bands nothing was fitted to (MED2 notes: the error of each, with its cause). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 38 | 1346 | **type** `public class CausesOfDeathCheck` | Proves the causes of death of 1900 (R0b, slice 1): the model on its own, before the month hands its rates to the cohorts. |
| 42 | 6 | `static void check(String label, double actual, double expected, double tol)` |  |
| 50 | 3 | `static void checkRel(String label, double actual, double expected, double rel)` | Within a relative tolerance of the expected value. |
| 54 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 70 | 3 | `static int month(int year, int monthOfYear)` | The game month of a calendar month. |
| 74 | 5 | `static double sum(double[] v)` |  |
| 80 | 5 | `static double[] people()` |  |
| 87 | 3 | `static double births()` | Thirty births per 1,000 people a year, a month's worth. |
| 92 | 3 | `static double[] topOfSwing()` | Healthcare's factors with no childcare and everybody covered by general and senior care. |
| 97 | 5 | `static double[] swungAt(double f)` | The factors with the swung bands set to f. |
| 104 | 4 | `static double[][] city(CausesOfDeath m, int month, double piped, double hungry, double general, double severity, double[] factor)` | The 1900 city's month, with its conditions as given. |
| 110 | 3 | `static double[][] city(CausesOfDeath m, int month)` | The 1900 city's month at the mean outbreak, in the best of conditions. |
| 115 | 8 | `static double[] dead(double[][] rates)` | Each cause's dead in the month, for the city's people. |
| 125 | 8 | `static double[] year(CausesOfDeath m, int year)` | Each cause's dead in a calendar year, per 100,000 people. |
| 135 | 5 | `static double average(CausesOfDeath m, Cause c, int from, int to)` | One cause's yearly dead per 100,000, averaged over the years from..to inclusive. |
| 142 | 3 | `static String one(AgeBand band)` | A band's member, in the singular. |
| 147 | 5 | `static double meanHistory(Cause c, int year)` | The mean of a cause's history over a calendar year's twelve months. |
| 153 | 5 | `static void quietly(Runnable work)` |  |
| 164 | 10 | `static void stock(Game g)` | A city three times the size its founding doctor was meant for, SicknessCheck's fixture: without hospitals its general care is thin, and the dying has people to fall on. |
| 183 | 10 | `static Game founded()` | The real city of sections 9 and 10: founded in 1900, stocked, and played a month at a time. |
| 194 | 445 | `public static void main(String[] args)` |  |

### 11-15. TODAY'S CAUSES (MED2): named shares of the base, with history's factor (lines 640-706)

| line | len | member | says |
|---:|---:|---|---|
| 668 | 5 | `static double tableL(int k, double age)` | A table's survivors at an age, log-linear between its ages. |
| 675 | 7 | `static double tableT(int k, double age)` | A table's years lived from an age on: Tx at the age below, less the survivors' years between, on the same curve. |
| 684 | 5 | `static int tableAge(double age)` | the table's interval an age is in, below 90 |
| 694 | 6 | `static double lifeTableRate(int k, AgeBand b)` | A band's death rate in a life table, the deaths over the years lived in its ages, (l(from) - l(to)) / (T(from) - T(to)): the stationary population's, as AgeBand's own rates are struck. |
| 702 | 4 | `static MedicalRows[] readings()` | The readings of the medical rows the sections below sweep: none, today's, a 1900 city that found nothing, one that found streptomycin twenty years early. |

### 11. each share against Canada's 2024 rate (lines 707-749)

| line | len | member | says |
|---:|---:|---|---|
| 709 | 40 | `static void todaysSharesAreCanadas2024()` |  |

### 12. their history (lines 750-791)

| line | len | member | says |
|---:|---:|---|---|
| 752 | 39 | `static void todaysHistory()` |  |

### 13. the base conserves (lines 792-872)

| line | len | member | says |
|---:|---:|---|---|
| 794 | 60 | `static void theBaseConserves()` |  |
| 856 | 16 | `static String unconserved(Game g)` | Why a real city's month did not conserve its base, or null: the named and the rest against the base, by band, and the base against the cohorts' dead of age. |

### 14. naming is not dying; the save (lines 873-917)

| line | len | member | says |
|---:|---:|---|---|
| 875 | 18 | `static void namingIsNotDying()` |  |
| 894 | 23 | `static void todaysCausesSaved()` |  |

### 15. against the life tables (lines 918-984)

| line | len | member | says |
|---:|---:|---|---|
| 926 | 58 | `static void againstTheLifeTables()` |  |

### 9. A REAL CITY'S MONTH BOOKS THE CAUSES (lines 985-1041)

| line | len | member | says |
|---:|---:|---|---|
| 989 | 52 | `static void realCityBooksTheCauses(Game g)` |  |

### 10. THE 1918 INFLUENZA IN A REAL CITY (lines 1042-1383)

| line | len | member | says |
|---:|---:|---|---|
| 1046 | 87 | `static void theInfluenzaInARealCity(Game g)` |  |
| 1139 | 43 | `static String firstDifference(Game a, Game b)` | The first field in which two cities differ, with both values, or null when they are the same to the bit: the fingerprint DeterminismCheck takes, every pool the money audit reads, the cohorts' people in each band and t... |
| 1184 | 7 | `static void reloadedMidInfluenzaAndPlayedOn()` | (a) Keep the original complete bulk stock, and the playtest founding, beside their reloads (SR1). |
| 1193 | 34 | `static void stockedReloadsPlayedOn()` | R0g's earliest three failing saves, played on without changing founded()'s premise. |
| 1229 | 55 | `static void reloadedMidInfluenzaAndPlayedOn(Game city, String fixture)` | Both founding fixtures play to December 1918, reload, then match through March 1919, to the bit. |
| 1286 | 46 | `static void theInfluenzaCountedOnce(Game saved)` | R0g's September 1918 twins: only Health's influenza sick are held off, with causes on in both. |
| 1334 | 6 | `static double ringDeaths(Sickness ring, PopulationCohorts people)` | Ring deaths on opening cohorts; the fixture checks that competing-risk caps do not reduce them. |
| 1342 | 5 | `static void advanceChronic(Sickness ring, Game city)` | Replay only each twin's observed chronic inputs, retaining its own economic and care drift. |
| 1353 | 30 | `static void theHoldKeptAcrossALoad(Game g, double unheldFluRate)` | (b) A fixture's order: hold, then load. |

