# MedicineCheck.java - 866 lines · 41 methods · 3 constants · harnesses

`ham/citybuildersim/MedicineCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Proves the research catalogue's medical rows (R2f) move the constants they map to: a medical row a 1900 city finds ahead of the world brings
> its step on a cause of death forward, and a row it lacks leaves its constant undone until the month history had it or the month the city found
> it - and a city that found nothing, or was founded the default way, is the city it was before R2f, to the bit.
> 
> WHY. Before R2f a found medical row changed nothing: the catalogue (R2) dated the sixteen rows and the city's schools could find them (R3),
> but no constant read the finds, so a 1900 city that found streptomycin ten years early died of TB on history's dates all the same, and its
> general care cured the sick at today's rate in 1900. Research-design Q17 (Jerus, "rec all", 2026-10-18) maps each medical discovery to the
> constants it moves. A row mapped to the wrong constant, or to none, or a step that does not come home to history's own, would move the
> dying silently, and the default city (which finds nothing) must not move at all. So the map is held to the catalogue, the steps to history,
> the undone constants to the row's month, and a real city to the model's own readings.
> 
> What this has to prove:
> 
>   1. every medical row is mapped: the catalogue's medicine rows in file order, then the law rows with a step on a cause of death (L6,
>      health.md call 4 (a)), are exactly MedicalRows.CODES, each has a group (a step, a stays row, the TB drugs' long slot, the breathing
>      machine, the building, kidney failure's pool (MED5), or nothing), and the rows that move nothing are in no other group
>   2. the steps are history's: each step's factor is what history's knots do over its dates
>   3. a city that found nothing is history's path to the bit (TODAY, and a 1900 city with an empty research): ahead() and aheadNamed() are 1
>      for every cause, band and month to 2100, todayLevel() and keptFactor() are those of no rows with ==, rates() equals the rates of no
>      rows cell for cell, and Sickness's static factors are today's
>   4. a row found ahead of the world brings its step on the excess of 1900 forward, and history then has it: the product of the step's
>      factors before history's ramp, 1 after it, one cell of the fixture's rates times the factor, and the formula written out for a find
>      only a year ahead
>   5. the undone constants switch at the row's month, and at a find: the long slot's recovery (M1), the served long sick's deaths (M2) and
>      general care's stays (PM5 and the later rows)
>   6. a ring reads them: two Sickness twins seeded and turned a month (the last slot's tail before M1, the deaths before M2, the recovery
>      before the stays rows, and TODAY the ring of before R2f)
>   7. a real city reads them: a 1900 village and a default village played, M1 found here, a twin with PM1 found at month 1, and M8's building
>   8. the steps on today's causes (MED3): history holds each in its bands, a city that found the row ten years ahead takes the ramp from
>      nought at its find and has each factor at its ramp's end ten years early, in its bands and its part only, and what the band dies of
>      moves by it
> 
> The 1900 city of sections 3 and 4 is CausesOfDeathCheck's: Canada's 1901 pyramid at 100,000 people with no childcare, general care for
> everybody, piped water, nobody hungry, and the mean outbreak running.

**Uses:** [Sickness](Sickness.md) (81), [CausesOfDeath](CausesOfDeath.md) (74), [MedicalRows](MedicalRows.md) (40), [AgeBand](AgeBand.md) (28), [Research](Research.md) (12), [Game](Game.md) (8), [CausesOfDeathCheck](CausesOfDeathCheck.md) (4), [ResearchCatalog](ResearchCatalog.md) (3), [CityCalendar](CityCalendar.md) (3), [FittingCheck](FittingCheck.md) (2), [Founding](Founding.md) (2), [PolicyDates](PolicyDates.md) (1), [EquipmentCheck](EquipmentCheck.md) (1), [KidneyPool](KidneyPool.md) (1), [BuildingManager](BuildingManager.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [CareType](CareType.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (2):** [CausesOfDeathCheck](CausesOfDeathCheck.md), [DialysisCheck](DialysisCheck.md)

## Sections

| line | section |
|---:|---|
| 92 | · the check's own readings |
| 230 | 1. every medical row is mapped |
| 289 | 2. the steps are history's |
| 312 | 3. a city that found nothing is history's path to the bit |
| 387 | 4. a row found ahead of the world brings its step forward, and history then has it |
| 447 | 5. the undone constants switch at the row's month, and at a find |
| 494 | 6. a ring reads them |
| 595 | 7. a real city reads them |
| 692 | 8. the steps on today's causes (MED3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 154 | `MedicineCheck.Group.STEP` |  |
| 154 | `MedicineCheck.Group.STAYS` |  |
| 154 | `MedicineCheck.Group.LONG` |  |
| 154 | `MedicineCheck.Group.SERVED` |  |
| 154 | `MedicineCheck.Group.BUILDING` |  |
| 154 | `MedicineCheck.Group.POOL` |  |
| 154 | `MedicineCheck.Group.NOTHING` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 61 | `MedicineCheck.out` | `System.out` | The real output: quietly() swaps System.out, and the log is this. |
| 157 | `MedicineCheck.TABLE` | `new LinkedHashMap<>()` | Every medical row's group or groups, typed from research-design Q17, R2f's notes and MED3's (health.md 4); section 1 holds the model to it. |
| 512 | `MedicineCheck.RATE` | `.05` | The sick rate the twins are seeded at. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 63 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 811 | **type** `public class MedicineCheck` | Proves the research catalogue's medical rows (R2f) move the constants they map to: a medical row a 1900 city finds ahead of the world brings its step on a cause of death forward, and a row it lacks leaves its constant... |
| 65 | 5 | `static void quietly(Runnable r)` |  |
| 71 | 3 | `static void check(String label, boolean ok)` |  |
| 76 | 5 | `static void check(String label, boolean ok, String found)` | The same, with what was found printed under a failure. |
| 82 | 4 | `static void near(String label, double actual, double expected, double tolerance)` |  |
| 88 | 3 | `static void nearRel(String label, double actual, double expected, double rel)` | Within a relative tolerance of the expected value. |

### the check's own readings (lines 92-229)

| line | len | member | says |
|---:|---:|---|---|
| 94 | 3 | `static int month(int year, int monthOfYear)` |  |
| 98 | 3 | `static int world(String code)` |  |
| 103 | 3 | `static double decimalYear(int month)` | A game month's decimal year, as history's knots and the steps read it. |
| 108 | 3 | `static int monthAtOrAfter(double decimalYear)` | The first game month whose decimal year is at or after a decimal year. |
| 112 | 3 | `static double clamp01(double v)` |  |
| 117 | 5 | `static Research finds(Map<String, Integer> found)` | A research that found each code at the given month, and nothing else. |
| 124 | 3 | `static Research foundAhead(String code, int monthsAhead)` | A research that found one code this many months before the world. |
| 129 | 3 | `static MedicalRows nothingFound()` | What a 1900-way city that found nothing knows. |
| 134 | 7 | `static double stepsProduct(String code, Cause cause, AgeBand band, boolean named)` | The product of the factors of one row's steps on one cause that act in a band, on the excess of 1900 (named false) or on the named share of today's base (named true): 1 where it has none. |
| 143 | 4 | `static double[][] cityWith(CausesOfDeath m, int month, MedicalRows rows)` | The 1900 city's month with the rows given: CausesOfDeathCheck's fixture, at the mean outbreak, in the best of conditions. |
| 149 | 3 | `static double[][] cityWithout(CausesOfDeath m, int month)` | The same with no rows: the call that was before R2f. |
| 154 | 1 | **type** `enum Group` | Where a row's group sits in the check's table. |
| 159 | 3 | `static void row(String code, Group first, Group...more)` |  |
| 163 | 29 | `static { ... }` |  |
| 194 | 7 | `static List<String> staysRows()` | The rows that shorten general care's stays: PM5 first, then the later four, then the rows with their own measure (M12, R6f). |
| 203 | 3 | `static double staysShare(String code)` | A stays row's share, typed here from the constants: PM5's, M12's, or the even split's. |
| 208 | 3 | `static double allStaysBefore()` | A 1900 city's stays factor before any stays row: STAYS_BEFORE_PM5, STAYS_BEFORE_LATER_ROW for each later row, and STAYS_BEFORE_M12. |
| 212 | 17 | `public static void main(String[] args)` |  |

### 1. every medical row is mapped (lines 230-288)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 56 | `static void sectionOne()` |  |

### 2. the steps are history's (lines 289-311)

| line | len | member | says |
|---:|---:|---|---|
| 291 | 20 | `static void sectionTwo()` |  |

### 3. a city that found nothing is history's path to the bit (lines 312-386)

| line | len | member | says |
|---:|---:|---|---|
| 314 | 72 | `static void sectionThree()` |  |

### 4. a row found ahead of the world brings its step forward, and history then has it (lines 387-446)

| line | len | member | says |
|---:|---:|---|---|
| 389 | 57 | `static void sectionFour()` |  |

### 5. the undone constants switch at the row's month, and at a find (lines 447-493)

| line | len | member | says |
|---:|---:|---|---|
| 449 | 44 | `static void sectionFive()` |  |

### 6. a ring reads them (lines 494-594)

| line | len | member | says |
|---:|---:|---|---|
| 497 | 5 | `static MedicalRows knowing(List<String> codes)` | Every code in the list found at month 1: those rows are known in any month. |
| 504 | 6 | `static Sickness twin(MedicalRows rows, double coverage)` | A ring seeded at the rate with the month-1 medicine of the rows, general care at the coverage. |
| 514 | 5 | `static double ringSum(Sickness s, AgeBand band)` |  |
| 521 | 12 | `static void keepsItsShare(String name, Sickness s, double coverage)` | One advanceMonth on a twin keeps every slot finite and every ring at its band's share. |
| 534 | 60 | `static void sectionSix()` |  |

### 7. a real city reads them (lines 595-691)

| line | len | member | says |
|---:|---:|---|---|
| 598 | 9 | `static Game hospitalVillage(String label, boolean the1900Way)` | A village (FittingCheck.village) with a General Hospital stack standing and the staff handed; founded the 1900 way or the default way. |
| 608 | 3 | `static void play(Game g, int months)` |  |
| 612 | 4 | `static boolean stands(Game g, String name)` |  |
| 617 | 74 | `static void sectionSeven()` |  |

### 8. the steps on today's causes (MED3) (lines 692-866)

| line | len | member | says |
|---:|---:|---|---|
| 695 | 3 | `static int monthAt(double year)` | The game month a decimal year starts: section 8 reads MED3's ramps' dates there (they start at a month's start and take whole months, and section 8 asserts it). |
| 700 | 6 | `static double stepTerm(Step s, int month, int monthsAhead)` | A step's term for a city that found its row this many months ahead, in a month, written out from the step's fields: (1 - (1 - factor) q) over (1 - (1 - factor) p). |
| 708 | 3 | `static double historyStep(Step s, int month)` | What history's own step is in a month: 1 - (1 - factor) p, p being the fraction of its ramp done. |
| 713 | 3 | `static double cityStep(Step s, AgeBand band, int month, MedicalRows rows)` | The step's path in the city's own months: aheadNamed() in the band times history's own step in the month. |
| 721 | 10 | `static String namedStray(String code, Cause cause, AgeBand band, int month, int monthsAhead, MedicalRows rows, double tol)` | Where a city that found one row ahead reads aheadNamed() of a cause and band other than the step's own: null where it is what the row's steps there make of it (their terms' product within tol, and exactly 1 where the ... |
| 732 | 134 | `static void sectionEight()` |  |

