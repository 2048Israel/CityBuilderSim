# HouseholdMemoryCheck.java - 518 lines · 13 methods · 1 constants · harnesses

`ham/citybuildersim/HouseholdMemoryCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The households remember: the builder keeps what still fits.
> 
> Jerus, 2026-09-11: a record of the households of each type, "so when the
> model rebuilds it has a reference to try and keep but still allow change".
> Keep what still fits, 1% a month re-forming on its own, every cell, in the
> save and on the graphs. Every claim sets its own cause. See
> claude/the-households-remember.md.

**Uses:** [FamilyModel](FamilyModel.md) (49), [FamilyStructure](FamilyStructure.md) (48), [AdultStage](AdultStage.md) (31), [AgeBand](AgeBand.md) (25), [PayTier](PayTier.md) (16), [PopulationCohorts](PopulationCohorts.md) (14), [Game](Game.md) (4), [GameFiles](GameFiles.md) (2), [HistorySave](HistorySave.md) (2), [TempDirs](TempDirs.md) (1), [BuildingManager](BuildingManager.md) (1), [LandManager](LandManager.md) (1), [AshbourneCheck](AshbourneCheck.md) (1)

**Used by (5):** [AshbourneCheck](AshbourneCheck.md), [CardCheck](CardCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md)

## Sections

| line | section |
|---:|---|
| 52 | · the two adult stages (HS2) |
| 193 | · 1. a bare model does not remember |
| 207 | · 2. the same city a month later |
| 222 | · 3. kept, and the rest built from the people left over |
| 284 | · 4. a child grows up |
| 328 | · 5. the tiers follow the jobs |
| 356 | · 6. a save |
| 399 | · 7. a city |
| 458 | · 8. a lost job leaves the household standing (HF1, 2026-12-02) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `HouseholdMemoryCheck.WORKING` | `java.util.Arrays.stream(FamilyStructure.values()).filter(s -> ! s.isRetired()...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 14 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 12 | 507 | **type** `public class HouseholdMemoryCheck` | The households remember: the builder keeps what still fits. |
| 16 | 5 | `static void check(String label, double actual, double expected, double tol)` |  |
| 22 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 27 | 5 | `static void quietly(Runnable work)` |  |
| 34 | 7 | `static PopulationCohorts pyramid(double babies, double children, double teens, double adults, double seniors)` | A pyramid from the five bands this fixture cares about. |
| 46 | 5 | `static double total(FamilyModel f)` |  |

### the two adult stages (HS2) (lines 52-518)

| line | len | member | says |
|---:|---:|---|---|
| 59 | 5 | `static double totalOf(FamilyModel f, FamilyStructure s, AdultStage g)` | A shape's households of one stage, every tier. |
| 66 | 6 | `static double shareOf(AgeBand b, AdultStage g, PopulationCohorts c)` | Of a band in the families, the share a stage holds: the children by the dials, the adults by the pyramid. |
| 74 | 13 | `static PopulationCohorts staged(double babies, double children, double teens, double adults, double young)` | A pyramid with its adults' young named: the cohorts' own save, the two stages after its seven scalars. |
| 98 | 14 | `static FamilyModel builtFor(AdultStage g, double[] pool, double[] jobs)` | The bare builder's answer for one stage's own pool (babies, children, teens, adults): a pyramid whose adults are all that stage's; the other stage has no adults and forms nothing. |
| 114 | 5 | `static double youngLeftOf(FamilyModel builtYoung, AgeBand band, double pool)` | Of builtFor(YOUNG, pool)'s children of a band, what the young's builder left: its orphans less the established's share, who had no adults to go to. |
| 126 | 58 | `static double[] arrivalsAgainstTheReplica(FamilyModel memory, double[] monthOne, double[][] monthOneBy, PopulationCohorts grown...` | Section 3's law on the memory path: `memory`, built last month (monthOne, monthOneBy), is built on `grown`, and every shape is compared with last month's less the re-forming share plus the bare builder's answer for ea... |
| 185 | 280 | `public static void main(String[] args) throws Exception` |  |
| 477 | 41 | `static void lostJob(PopulationCohorts city, double[] jobs)` | 8. |

