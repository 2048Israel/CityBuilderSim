# SchoolAttendance.java - 141 lines · 5 methods · 4 constants · model

`ham/citybuildersim/SchoolAttendance.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Who goes to school by year: the share of a basic stage's age who would take a seat there, in a city founded the 1900 way.
> 
> WHY A SHARE BY YEAR (EDU3, 2026-12-02; docs/queue/EDU2-notes.md, Calls: "a stage that teaches a share of its age lets 1900 have its high
> school, so that one in ten gets the diploma"). Education.advanceMonth() filled a basic stage's seats with whoever was the age and gave the
> high school's the diploma, which is today's model: every teen goes where there is a seat. So EDU2 could not give 1900's town the high school
> it had: the 7.8 seats a first build gave it taught .63, .29, .13 and .08 of a village's teens at months 12, 30, 60 and 120, where one in ten
> of the country's went (10.2%), and the diplomas displaced R1g's apprentices. Here the age's heads who would go are the age times the year's
> share, and the seats and the ladder's minimum are struck on them: a seat-rich 1900 village teaches a tenth of its teens, and a town with as
> many seats as the share fills them. As ArrivalMix.tradeShareAt() has the apprentices by year, and read the same way: a city founded the
> default way (Game.foundedUnfitted() false) never reads this class, and its share is 1, to the bit the arithmetic it always ran.
> 
> THE SHARE IS THE YEAR'S RATIO OVER TODAY'S, held at one. The model's today is every child and teen at school who has a seat (the seats say
> how many: Education.FOUNDING_HIGH is the 95.8% of 2021's teens at high school, today's town's seats for them). So a year's share is its
> ratio against today's own, and a 1900 town's seats for its year's 10.2% are filled at today's 95.8% coverage, as today's town's are. From
> the last knot's January on the share is one, the model every other city is on: the year each ratio first stood at today's.
> 
> TWO SERIES. The high school: grades 9-12 enrolled against the population aged 14 to 17, every school, public and private. The common
> school's two stages (elementary and middle, one series, as EDU2's dials have them: the common school's upper grades taught the middle ones
> until the junior high came in 1909): the public schools' enrolment against the population aged 5 to 17, the series EDU2's 71.9% is from.
> It counts the public schools alone, so the parochial schools' growth after 1940 reads as a dip (84.4 in 1939-40, 82.2 in 1959-60); it is
> the series the founding's dials were read from, and its share is used as it stands.
> 
> Sources (public domain, a work of the United States government, 17 U.S.C. 105; commercial use allowed):
>   [D22-201.20]  NCES, Digest of Education Statistics 2022, table 201.20, "Enrollment in grades 9 through 12 in public and private schools
>                 compared with population 14 to 17 years of age: Selected years, 1889-90 through fall 2021",
>                 https://nces.ed.gov/programs/digest/d22/tables/dt22_201.20.asp (a gross enrolment ratio through fall 1969, a rate after)
>   [D22-201.10]  NCES, Digest of Education Statistics 2022, table 201.10, "Historical summary of public elementary and secondary school
>                 statistics: Selected school years, 1869-70 through 2019-20", row "Enrollment as a percent of 5- to 17-year-olds",
>                 https://nces.ed.gov/programs/digest/d22/tables/dt22_201.10.asp

**Uses:** [ArrivalMix](ArrivalMix.md) (4), [EducationType](EducationType.md) (2), [Education](Education.md) (1)

**Used by (2):** [Game](Game.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md)

## Sections

| line | section |
|---:|---|
| 47 | THE HIGH SCHOOL: grades 9-12 over the population aged 14 to 17 [D22-201.20] |
| 65 | THE COMMON SCHOOL: the public schools over the population aged 5 to 17 [D22-201.10] |
| 97 | THE LOOK-UP |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `SchoolAttendance.HIGH_TODAY` | `Education.FOUNDING_HIGH` | Today's high-school ratio, which the model's every teen stands for: fall 2021's 95.8%, the figure Education.FOUNDING_HIGH is (the same table and year). |
| 53 | `SchoolAttendance.HIGH` | `List.of(new Knot(1900, 10.2, "1899-1900: 630 thousand in grades 9-12 of 6,152...` | The high school's knots, in year order; the last is the first year the ratio stood at today's, and from its January on the share is one. |
| 68 | `SchoolAttendance.COMMON_TODAY` | `.949` | Today's common-school ratio, which the model's every child stands for: 2019-20's 94.9%, the table's latest. |
| 71 | `SchoolAttendance.COMMON` | `List.of(new Knot(1900, 71.9, "1899-1900: Education.FOUNDING_ELEMENTARY_1900's...` | The common school's knots, elementary and middle alike, in year order; the last is today's, from whose January the share is one. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 106 | **type** `public final class SchoolAttendance` | Who goes to school by year: the share of a basic stage's age who would take a seat there, in a city founded the 1900 way. |
| 38 | 1 | `private SchoolAttendance()` |  |
| 45 | 1 | **type** `public record Knot(int year, double percent, String note)` | One school year's ratio, at January of its year (the 1899-1900 school year at January 1900; a fall's at the January after it), as the table prints it, a percentage. |

### THE HIGH SCHOOL: grades 9-12 over the population aged 14 to 17 [D22-201.20] (lines 47-64)

### THE COMMON SCHOOL: the public schools over the population aged 5 to 17 [D22-201.10] (lines 65-96)

| line | len | member | says |
|---:|---:|---|---|
| 86 | 10 | `static { ... }` |  |

### THE LOOK-UP (lines 97-141)

| line | len | member | says |
|---:|---:|---|---|
| 100 | 8 | `public static List<Knot> seriesOf(EducationType type)` | The series a basic stage reads, or null for any other: the common school's for elementary and middle, the high school's for high. |
| 110 | 3 | `public static double todayOf(List<Knot> series)` | Today's ratio a series is read against. |
| 115 | 3 | `public static double shareOf(Knot knot, List<Knot> series)` | One knot's share: its ratio over today's, held at one. |
| 124 | 17 | `public static double at(EducationType type, int month)` | The share of a basic stage's age who would go, in a game month (month 1 is January 1900, ArrivalMix.januaryOf()), in a city founded the 1900 way: the first knot's before its January; between two knots the shares inter... |

