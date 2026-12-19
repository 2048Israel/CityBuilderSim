# Materials.java - 144 lines · 7 methods · 1 constants · sectors

`ham/citybuildersim/sectors/Materials.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The materials plant. THE SEVENTH SECTOR (2026-09-11, Jerus's call).
> 
> Until the sector template the Construction Materials Plant's 160 units a
> month went into the city's yard for free, and the builders imported the
> rest at a fixed world price - a building that was never paid for what it
> made. It sells on the materials market now: every build order and every
> repair draws on the yard first, then on this plant's stock at the local
> price, then on the world. A city that builds hard makes materials dear,
> and a plant near the builders is the first thing in the game that gets
> cheaper for the buyer AND richer for the maker at once.
> 
> Stockable, importable, exportable - the same three as food, so the same
> template rules: it makes for the demand it can see, holds three months of
> output, and ships spare nameplate abroad at the export wedge.

**Uses:** [BusinessInvestment](BusinessInvestment.md) (6), [Good](Good.md) (5), [NewUnit](NewUnit.md) (2), [Sector](Sector.md) (1), [BuildingType](BuildingType.md) (1), [ProcessingSector](ProcessingSector.md) (1), [EconomyManager](EconomyManager.md) (1)

**Used by (2):** [InvestCheck](InvestCheck.md), [Sectors](Sectors.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `Materials.FIRST_PLANT_UTILISATION` | `.5` | Half a plant's nameplate, a month, before the first one is sunk. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 120 | **type** `public final class Materials extends Sector` | The materials plant. |
| 37 | 7 | `public Materials()` |  |
| 46 | 1 | `public double firstPlantUtilisation()` |  |
| 49 | 9 | `public BusinessInvestment.OperatingCeiling openingEarningsCeiling(NewUnit unit, BusinessInvestment plans)` |  |
| 60 | 22 | `public BusinessInvestment.OperatingCeiling refineOpeningEarningsCeiling(NewUnit unit, BusinessInvestment plans, long lo, long h...` |  |
| 113 | 6 | `public double visibleDemandOver(double months, ham.citybuildersim.EconomyManager economy)` | ITS CUSTOMERS' ORDER BOOK IS PUBLIC. |
| 122 | 3 | `public String visibleDemandWords(double months)` | The book in the investors' words (MTI1): the sites' owed material over the months asked, and the repairs. |
| 138 | 6 | `public double getPlannedOutput(Good g)` | THE SHED IS THE BUSINESS. |

