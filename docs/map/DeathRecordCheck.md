# DeathRecordCheck.java - 775 lines · 20 methods · 5 constants · harnesses

`ham/citybuildersim/DeathRecordCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The running totals of the dead, by age and for the orphans and the unhoused.
> 
> Jerus, 2026-09-11: "in history/graphs track how many of each category have
> died cumulative over time" - by age band, and the orphans and the unhoused;
> graphs only. The months are recorded, the totals derived. Every claim sets
> its own cause.

**Uses:** [AgeBand](AgeBand.md) (34), [FamilyModel](FamilyModel.md) (19), [PopulationCohorts](PopulationCohorts.md) (17), [Game](Game.md) (16), [PayTier](PayTier.md) (13), [Unemployment](Unemployment.md) (7), [HistorySave](HistorySave.md) (5), [GameFiles](GameFiles.md) (3), [FamilyStructure](FamilyStructure.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [UnemployedHousehold](UnemployedHousehold.md) (2), [OwnerHousehold](OwnerHousehold.md) (2), [BuildingManager](BuildingManager.md) (1), [Household](Household.md) (1), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 556 | · 1. who among the dead |
| 586 | · 2. the running total |
| 596 | · 3. a city whose employer closes |
| 621 | · CLOSING THE MILL USED TO ORPHAN CHILDREN, AND IT NO LONGER DOES. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 272 | `DeathRecordCheck.SETTLE` | `120` | The months sections 5 and 6 settle their bare models for: section 4's 36 leave the orphan section still falling (54 to 4 in the next 50). |
| 389 | `DeathRecordCheck.RESIDUE_TOWNS` | `60` | The seeded towns section 5b reads the orphan section in, and its seed. |
| 390 | `DeathRecordCheck.RESIDUE_SEED` | `11` |  |
| 479 | `DeathRecordCheck.LATER_STARTS` | `{ 44, 48, 50, 54, 56, 60, 62, 66, 68, 72, 76, 80, 84 }` | 7. |
| 481 | `DeathRecordCheck.LATER_SLOT` | `7` | The scratch slot the later starts' town is saved into and loaded from twice. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 13 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 765 | **type** `public class DeathRecordCheck` | The running totals of the dead, by age and for the orphans and the unhoused. |
| 15 | 5 | `static void check(String label, double actual, double expected, double tol)` |  |
| 21 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 26 | 5 | `static void quietly(Runnable work)` |  |
| 33 | 3 | `static Game town(java.nio.file.Path root, String data, String legacy)` | Section 3's city: a founding with its houses, shops, mill and works stood free, 48 months played; a second one is its twin (same months, same path). |
| 38 | 15 | `static Game town(java.nio.file.Path root, String data, String legacy, int month)` | The same founding at a named month, keeping the buildings and the layoff unchanged (LD3). |
| 54 | 4 | `static double last(HistorySave h, String key)` |  |
| 60 | 7 | `static void keepHoused(Game g)` | Every household out of work has a year of what an unskilled one at work takes home saved, so it pays its rent whatever happens to its claim (HO1). |
| 69 | 87 | `static void layoffsBesideTwin(java.nio.file.Path root)` | LD3 measures the twins in the same month, across the whole two-year layoff window. |
| 165 | 55 | `static void waveEndsAtOnce()` | 4. |
| 227 | 35 | `static void nobodyComesHome()` | 4b. |
| 264 | 6 | `static FamilyModel settled(PopulationCohorts city, double[] jobs, double ownerAdults)` | Sections 5 and 6's city: section 4's pyramid and jobs, with the memory on, settled for SETTLE months. |
| 274 | 7 | `static double[] sectionFourJobs()` |  |
| 282 | 5 | `static PopulationCohorts sectionFourCity()` |  |
| 292 | 11 | `static double peopleGap(FamilyModel f, PopulationCohorts city)` | Every person of the pyramid's working and younger bands is somewhere: in a household of the families, in the orphan section, with an adult outside the families, or (an adult) outside them or unhoused. |
| 312 | 75 | `static void arrivalsComeAsFamilies()` | 5. |
| 398 | 30 | `static void roundingIsNoOrphan()` | 5b. |
| 437 | 33 | `static void familiesKeptFirst()` | 6. |
| 483 | 54 | `static void laterStarts(java.nio.file.Path root) throws java.io.IOException` |  |
| 539 | 14 | `static Game copyOf(Game g, java.nio.file.Path root, String name) throws java.io.IOException` | The city to the month in its own folders: g saved into LATER_SLOT, its saves copied, and loaded from the copy. |
| 554 | 221 | `public static void main(String[] args) throws Exception` |  |

