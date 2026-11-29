# DeathRecordCheck.java - 584 lines · 16 methods · 1 constants · harnesses

`ham/citybuildersim/DeathRecordCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

> The running totals of the dead, by age and for the orphans and the unhoused.
> 
> Jerus, 2026-09-11: "in history/graphs track how many of each category have
> died cumulative over time" - by age band, and the orphans and the unhoused;
> graphs only. The months are recorded, the totals derived. Every claim sets
> its own cause.

**Uses:** [AgeBand](AgeBand.md) (29), [FamilyModel](FamilyModel.md) (15), [PopulationCohorts](PopulationCohorts.md) (15), [PayTier](PayTier.md) (12), [Game](Game.md) (8), [Unemployment](Unemployment.md) (7), [HistorySave](HistorySave.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (2), [FamilyStructure](FamilyStructure.md) (2), [OwnerHousehold](OwnerHousehold.md) (2), [GameFiles](GameFiles.md) (1), [BuildingManager](BuildingManager.md) (1), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 367 | · 1. who among the dead |
| 397 | · 2. the running total |
| 407 | · 3. a city whose employer closes |
| 432 | · CLOSING THE MILL USED TO ORPHAN CHILDREN, AND IT NO LONGER DOES. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 224 | `DeathRecordCheck.SETTLE` | `120` | The months sections 5 and 6 settle their bare models for: section 4's 36 leave the orphan section still falling (54 to 4 in the next 50). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 13 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 574 | **type** `public class DeathRecordCheck` | The running totals of the dead, by age and for the orphans and the unhoused. |
| 15 | 5 | `static void check(String label, double actual, double expected, double tol)` |  |
| 21 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 26 | 5 | `static void quietly(Runnable work)` |  |
| 33 | 3 | `static Game town(java.nio.file.Path root, String data, String legacy)` | Section 3's city: a founding with its houses, shops, mill and works stood free, 48 months played; a second one is its twin (same months, same path). |
| 38 | 15 | `static Game town(java.nio.file.Path root, String data, String legacy, int month)` | The same founding at a named month, keeping the buildings and the layoff unchanged (LD3). |
| 54 | 4 | `static double last(HistorySave h, String key)` |  |
| 60 | 48 | `static void layoffsBesideTwin(java.nio.file.Path root)` | LD3 measures the twins in the same month, across the whole two-year layoff window. |
| 117 | 55 | `static void waveEndsAtOnce()` | 4. |
| 179 | 35 | `static void nobodyComesHome()` | 4b. |
| 216 | 6 | `static FamilyModel settled(PopulationCohorts city, double[] jobs, double ownerAdults)` | Sections 5 and 6's city: section 4's pyramid and jobs, with the memory on, settled for SETTLE months. |
| 226 | 7 | `static double[] sectionFourJobs()` |  |
| 234 | 5 | `static PopulationCohorts sectionFourCity()` |  |
| 244 | 11 | `static double peopleGap(FamilyModel f, PopulationCohorts city)` | Every person of the pyramid's working and younger bands is somewhere: in a household of the families, in the orphan section, with an adult outside the families, or (an adult) outside them or unhoused. |
| 264 | 58 | `static void arrivalsComeAsFamilies()` | 5. |
| 331 | 33 | `static void familiesKeptFirst()` | 6. |
| 365 | 219 | `public static void main(String[] args) throws Exception` |  |

