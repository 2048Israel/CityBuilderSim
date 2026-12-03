# SchoolAttendanceCheck.java - 350 lines · 15 methods · 10 constants · harnesses

`ham/citybuildersim/SchoolAttendanceCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Verifies who goes to school by year (EDU3, 2026-12-02; SchoolAttendance): a basic stage teaches the year's share of its age in a city
> founded the 1900 way, and every child of it in every other. Not part of the game.
> 
> WHY. Until EDU3 a basic stage seated whoever was the age, so EDU2 could not give 1900's town its high school: a handful of seats taught
> every teen of a village (.63 of them at month 12), where one in ten of the country's went. The figures that would look plausible wrong are
> a share read off the wrong year or the wrong table, a today's city that moved, and pupils who are neither taught nor left out.
> 
> What this has to prove:
>   1. THE SERIES ARE THE TABLES': each knot's ratio is its table's (the high school's thousands divide to it), the share is the ratio over
>      today's held at one, today's high-school ratio is Education.FOUNDING_HIGH's own, and the look-up is the first knot's share before its
>      January, a straight line by month between knots and one from the last knot's January on; a stage that is not basic reads one.
>   2. TODAY'S CITY IS UNCHANGED, THE SERIES SAYING EVERY TEEN ATTENDS: a city founded today's way reads one at every basic stage in every
>      month, those who would go are the whole age to the bit, and its coverage and pupils are the law before EDU3 to the bit
>      (cover(places, age), min(places, age), min(places, teens x the ladder's minimum)); a 1900 city reads one too from each series' last
>      knot.
>   3. 1900'S TOWN HAS ITS HIGH SCHOOL, AND ONE IN TEN OF ITS TEENS TAKES THE DIPLOMA: the founding's high places are FOUNDING_HIGH_1900's
>      share of a town's teens; the village's high school teaches the year's share of its teens, one in ten in its first year, and gives
>      them the diploma; a High School built to seat every teen teaches that share and no more, its other seats empty.
>   4. THOSE TAUGHT AND THOSE NOT CONSERVE BY AGE, TO THE PERSON: every month and every basic stage, in both villages, the taught, the
>      unseated and those the year does not send are the age's heads, none of them under nothing, and the two common stages split the
>      children at Education.ELEMENTARY_SHARE.
>   5. THE BUILD ADVICE SIZES A BASIC SCHOOL FOR WHO WOULD GO: BuildAdvice.schoolNeed() at NOW is Education.basicNeed(), the age times the
>      year's attendance in the 1900 village and the whole age in today's.
>   6. A LOAD KEEPS IT: a 1900 village saved and loaded reads the year's attendance (the binding is Game's, not the save's) and plays its
>      next month to the bit as the unsaved one does.

**Uses:** [SchoolAttendance](SchoolAttendance.md) (55), [EducationType](EducationType.md) (54), [Game](Game.md) (11), [Education](Education.md) (9), [ArrivalMix](ArrivalMix.md) (4), [AgeBand](AgeBand.md) (4), [FoundingSchoolsCheck](FoundingSchoolsCheck.md) (2), [Healthcare](Healthcare.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [FoundingSchools](FoundingSchools.md) (2), [BuildAdvice](BuildAdvice.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (1), [EducationCheck](EducationCheck.md) (1), [BuildingManager](BuildingManager.md) (1)

## Sections

| line | section |
|---:|---|
| 95 | · 1 |
| 153 | · the villages |
| 241 | · 2 |
| 255 | · 3 |
| 286 | · 4 |
| 299 | · 5 |
| 319 | · 6 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `SchoolAttendanceCheck.out` | `System.out` |  |
| 38 | `SchoolAttendanceCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 41 | `SchoolAttendanceCheck.MONTHS` | `36` | The months each village is played: three years, past the first pupils and the first diplomas. |
| 44 | `SchoolAttendanceCheck.FIRST_YEAR` | `12` | The months of the 1900 village's first year, in which the share is one in ten (10.2% of 1900's teens over today's 95.8%, rising to 14.3% by 1910). |
| 47 | `SchoolAttendanceCheck.ONE_IN_TEN_LOW` | `.10` | One in ten, the lower end of the first year's share... |
| 50 | `SchoolAttendanceCheck.ONE_IN_TEN_HIGH` | `1 / 9.0` | ...and its upper end: under one in nine. |
| 53 | `SchoolAttendanceCheck.GROSS_TO` | `1970` | The last knot's January the high school's ratio is a gross one (fall 1969's, at January 1970); from fall 1970 the table prints a rate. |
| 56 | `SchoolAttendanceCheck.ROUNDING` | `.1` | How far a gross ratio worked from the table's rounded thousands may miss its printed tenth: a tenth of a point (1929-30's 4,741 of 9,341 is 50.76, printed 50.7). |
| 59 | `SchoolAttendanceCheck.TO_THE_PERSON` | `1e-6` | How far a conserved count may miss, in heads: a millionth of a person. |
| 74 | `SchoolAttendanceCheck.BASIC` | `{ EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH }` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `static int fails` |  |
| 157 | `Game g` |  |
| 158 | `boolean the1900Way, seatsEveryTeen` |  |
| 159 | `int months, taughtMonths, firstYearMonths` |  |
| 160 | `double lowestShare` |  |
| 161 | `double highPlaces, worstPupilsOverSeats` |  |
| 162 | `boolean attendanceRead` |  |
| 163 | `String firstMiss` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 317 | **type** `public class SchoolAttendanceCheck` | Verifies who goes to school by year (EDU3, 2026-12-02; SchoolAttendance): a basic stage teaches the year's share of its age in a city founded the 1900 way, and every child of it in every other. |
| 61 | 1 | `static void check(String label, boolean ok)` |  |
| 63 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 68 | 5 | `static void quietly(Runnable work)` |  |
| 77 | 4 | `static double coverBefore(double have, double need)` | The law before EDU3, Education.cover() as it stands: a stage's seats over the heads it serves, held to one. |
| 82 | 12 | `public static void main(String[] args)` |  |

### 1 (lines 95-152)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 53 | `static void theSeries()` |  |
| 151 | 1 | `static SchoolAttendance.Knot last(List<SchoolAttendance.Knot> s)` |  |

### the villages (lines 153-240)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 9 | **type** `static class Played` | What a village's basic stages did, month by month. |
| 170 | 19 | `static Played play(String label, boolean the1900Way, boolean seatsEveryTeen)` | A village of FoundingSchoolsCheck's, founded the 1900 way or today's, with the founding's schools; seatsEveryTeen builds High Schools for every teen the town at founding size would have, staffed at once. |
| 190 | 48 | `static void read(Played p, Game g)` |  |
| 239 | 1 | `static int schoolsStanding(Game g)` |  |

### 2 (lines 241-254)

| line | len | member | says |
|---:|---:|---|---|
| 243 | 11 | `static void todayUnchanged(Played today)` |  |

### 3 (lines 255-285)

| line | len | member | says |
|---:|---:|---|---|
| 257 | 28 | `static void theHighSchool(Played y1900, Played seated)` |  |

### 4 (lines 286-298)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 10 | `static void conserved(Played...villages)` |  |

### 5 (lines 299-318)

| line | len | member | says |
|---:|---:|---|---|
| 301 | 17 | `static void theAdvice(Played y1900, Played today)` |  |

### 6 (lines 319-350)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 29 | `static void theLoad(Played y1900)` |  |

