# FoundingSchoolsCheck.java - 438 lines · 27 methods · 4 constants · harnesses

`ham/citybuildersim/FoundingSchoolsCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The founding schools (EDU2, 2026-11-30): a founded city holds school places at every level its year had, and a few of a research faculty.
> 
> WHY. Jerus: "city with nothing starts with some space, aka say 50 seats at each step, including college or something ... perhaps give the starting
> base a few high level posts as well? like only a few?" A founded city had no place at any school until the town was large enough to warrant one,
> so nobody who grew up in it before then finished any school, and no research could be done in it (FoundingSchools has the whole of it).
> 
> What this has to prove:
>   1. EACH PRESET, TODAY'S FOUNDING AND 1900'S: the places at every level are the dials', none where the year had none and none at a professional
>      school, with no school standing; the faculty, the room they make and the posts a grant could buy; and against a twin without them the
>      founding's cash, vault, debt, ground, posts and workers are the same: they cost what the founding doctor costs, nothing. Through both doors.
>   2. ONE SET FOR EACH FOUNDING ENDOWMENT: K of them, K sets, as the care and the police are.
>   3. A SCHOOL BUILT ADDS TO THEM: its own seats at its own staffing beside the founding's, which no staffing discounts; pulled down, they are left.
>   4. THE PLACES TEACH: pupils at each stage the year had, diplomas (1900's at the year's share of its teens since EDU3), and today's students
>      at the college and the university; their fees reach the treasury, the schools cost it nothing, and the money audit closes every month.
>      A 1900 village's young learn their trades at work as they did, less those its high school gave the diploma. The twin teaches nobody.
>   5. THE FACULTY RESEARCH, AND A GRANT BUYS THE POSTS THEY HAVE ROOM FOR: the researchers are the faculty's share of the staff; the posts are
>      jobs of the city's, filled and paid as any, two in each field the faculty are in and none in the rest. The twin's grant buys nothing. A city
>      founded on today's discoveries has nothing for them to find.
>   6. SAVED: a city saved at its founding, before its first month, loads with the same places and plays on to the bit; a save without the key (an older build's) loads without
>      them, whatever the world it loads into was founded with, and writes none.
>   7. NO SCHOOL IS LISTED FOR THEIR SAKE: with only the founding's places a university is listed at a first school's share and not before, and
>      with a school of its kind standing, at a class's worth.

**Uses:** [Game](Game.md) (34), [EducationType](EducationType.md) (26), [Education](Education.md) (20), [Founding](Founding.md) (18), [FoundingSchools](FoundingSchools.md) (11), [CityNeeds](CityNeeds.md) (10), [Research](Research.md) (8), [LongPlaytest](LongPlaytest.md) (7), [JobType](JobType.md) (3), [AgeBand](AgeBand.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [DeterminismCheck](DeterminismCheck.md) (3), [WorldEconomy](WorldEconomy.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [EducationCheck](EducationCheck.md) (2), [GameFiles](GameFiles.md) (1), [MoneyAudit](MoneyAudit.md) (1), [Healthcare](Healthcare.md) (1), [ArrivalMix](ArrivalMix.md) (1), [ResearchView](ResearchView.md) (1)

**Used by (1):** [SchoolAttendanceCheck](SchoolAttendanceCheck.md)

## Sections

| line | section |
|---:|---|
| 87 | · the fixtures |
| 172 | · 1 |
| 220 | · 2 |
| 239 | · 3 |
| 260 | · 4 |
| 320 | · 5 |
| 359 | · 6 |
| 419 | · 7 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `FoundingSchoolsCheck.out` | `System.out` |  |
| 46 | `FoundingSchoolsCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 49 | `FoundingSchoolsCheck.VILLAGE_MONTHS` | `18` | The months a fixture village is played: past its first crews, pupils and students. |
| 52 | `FoundingSchoolsCheck.TAUGHT_MONTHS` | `30` | The months a village is taught: past a college's course. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 44 | `static int fails` |  |
| 264 | `double diplomas, fees, cost, college, university, professional, apprentices, apprenticesDue` |  |
| 265 | `boolean audited` |  |
| 266 | `Game g` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 397 | **type** `public class FoundingSchoolsCheck` | The founding schools (EDU2, 2026-11-30): a founded city holds school places at every level its year had, and a few of a research faculty. |
| 54 | 1 | `static void check(String label, boolean ok)` |  |
| 56 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 61 | 5 | `static void quietly(Runnable work)` |  |
| 67 | 19 | `public static void main(String[] args) throws Exception` |  |

### the fixtures (lines 87-171)

| line | len | member | says |
|---:|---:|---|---|
| 89 | 6 | `static Founding founding(Founding.Preset preset, boolean the1900Way)` |  |
| 97 | 10 | `static Game founded(String label, Founding f, boolean schools)` | A city founded and started, or its twin: the same city without the founding schools, as a city of an older save's is. |
| 109 | 9 | `static Game village(String label, boolean the1900Way, boolean schools)` | ...with the playtest's village laid out in it: people to teach. |
| 119 | 3 | `static boolean audited(Game g)` |  |
| 123 | 5 | `static double[] fill(Game g, double share)` |  |
| 130 | 12 | `static double expected(boolean the1900Way, EducationType type)` | What the dials say a level's places come to for one endowment, worked out here. |
| 143 | 1 | `static boolean near(double a, double b)` |  |
| 146 | 10 | `static boolean places(Game g, boolean the1900Way, int k)` | Whether a city's places are K sets of its year's, staffed or not. |
| 157 | 7 | `static int schoolsStanding(Game g)` |  |
| 165 | 6 | `static Map<Field, Integer> postsWithRoom(Game g)` |  |

### 1 (lines 172-219)

| line | len | member | says |
|---:|---:|---|---|
| 174 | 45 | `static void eachPreset()` |  |

### 2 (lines 220-238)

| line | len | member | says |
|---:|---:|---|---|
| 222 | 16 | `static void eachEndowment()` |  |

### 3 (lines 239-259)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 18 | `static void aSchoolAdds()` |  |

### 4 (lines 260-319)

| line | len | member | says |
|---:|---:|---|---|
| 263 | 5 | **type** `static class Taught` | What a village's schools did over its months. |
| 269 | 27 | `static Taught taught(String label, boolean the1900Way, boolean schools)` |  |
| 297 | 22 | `static void theyTeach()` |  |

### 5 (lines 320-358)

| line | len | member | says |
|---:|---:|---|---|
| 322 | 3 | `static void grants(Game g)` |  |
| 326 | 32 | `static void theyResearch()` |  |

### 6 (lines 359-418)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 5 | `static Game loaded(Game g)` |  |
| 367 | 3 | `static void save(Game g)` |  |
| 371 | 8 | `static List<String> months(Game g, int n)` |  |
| 380 | 33 | `static void saved() throws Exception` |  |
| 414 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### 7 (lines 419-438)

| line | len | member | says |
|---:|---:|---|---|
| 421 | 17 | `static void listed()` |  |

