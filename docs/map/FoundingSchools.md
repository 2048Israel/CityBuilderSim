# FoundingSchools.java - 64 lines · 4 methods · 1 constants · model

`ham/citybuildersim/FoundingSchools.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The schools and the faculty a city is founded with (EDU2): which set of them, by the way it was founded.
> 
> WHY (Jerus, 2026-11-22: "city with nothing starts with some space, aka say 50 seats at each step, including college or something ... perhaps
> give the starting base a few high level posts as well? like only a few?"). A founded city held a doctor, a nursery, an almshouse, a churchyard
> and a constabulary (Healthcare.foundingCapacity(), SafetyType.foundingCapacity()) and no place at any school. Measured on today's founding at
> two seeds, the first elementary, middle and high school came after 144 to 163 months, the first college after 17 and 37 years and the first
> university after 90 and more than 100 (docs/queue/EDU2-notes.md). Nobody who came of age there before them had finished a school, and with
> no University there was no staff to research and no room for a research post.
> 
> It is an endowment as those are: what was already there. Nobody is on the payroll for it and it takes no worker, no plot and no upkeep, so it
> is not discounted by the fill; it never closes; and the city holds one for each founding endowment (BuildingManager.getFoundingEndowments(),
> FW9). Its pupils and students are billed as any are (Education.charge()), as the founding doctor's patients pay his fees. Its size is the use a
> town of Healthcare.FOUNDING_CITY people makes of each level, in its year: the dials are Education's (THE FOUNDING SCHOOLS).
> 
> The faculty are university-band staff who research in the time they keep for it (Research.FACULTY_SHARE) and make room for posts a grant buys
> (Research.POSTS_PER_STAFF); the posts themselves are jobs, filled and paid as any post is (Game, THE CITY'S RESEARCH IN THE MONTH).
> 
> Saved by name (DataSave.foundingSchools); a save without it holds NONE and reads as it did.

**Uses:** [EducationType](EducationType.md) (4), [Education](Education.md) (2), [Founding](Founding.md) (1), [JobType](JobType.md) (1)

**Used by (16):** [AshbourneCheck](AshbourneCheck.md), [BuildingManager](BuildingManager.md), [ChildcareCheck](ChildcareCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [Education](Education.md), [EducationCheck](EducationCheck.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [Game](Game.md), [HousingCheck](HousingCheck.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [PanelPagesCheck](PanelPagesCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [Village1900Check](Village1900Check.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 26 | `FoundingSchools.NONE` | No founding school: a city saved before EDU2, and a BuildingManager no founding built. |
| 29 | `FoundingSchools.Y1900` | A town of 1900's: the common school's two halves, and no high school or college; a station's scientists. |
| 32 | `FoundingSchools.TODAY` | A town of today's: every child taught, and the students such a town has at a college and a university; one of a faculty for each field. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `FoundingSchools.Held.PLACES` | `new double [ FoundingSchools.values().length ] [ EducationType.values().length ]` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 42 | **type** `public enum FoundingSchools` | The schools and the faculty a city is founded with (EDU2): which set of them, by the way it was founded. |
| 35 | 3 | `public static FoundingSchools of(Founding founding)` | The set a city founded this way starts with. |
| 40 | 4 | `public static FoundingSchools read(String saved)` | The set a save names; NONE for a save without one, or a name no build wrote. |
| 46 | 8 | **type** `private static final class Held` | The places of every set by level, worked out once: the build advice asks for them at every size and count it tries. |
| 48 | 5 | `static { ... }` _(in FoundingSchools.Held)_ |  |
| 56 | 3 | `public double places(EducationType type)` | One endowment's places at a level. |
| 61 | 3 | `public double staff(JobType type)` | One endowment's university-band staff of a kind. |

