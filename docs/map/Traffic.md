# Traffic.java - 60 lines · 3 methods · 0 constants · model

`ham/citybuildersim/Traffic.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The three things that move, which used to be one number.
> 
> WHY (2026-09-16). `BuildingsTemplate.roadLoad` was a single figure and it
> mixed two completely different demands. An Iron Mine was 420 on sixty jobs
> and thirteen hundred tonnes of ore; a Contact Centre was 240 on three
> hundred jobs and nothing shipped at all; Low-Rise Apartments were 100 on no
> jobs whatever. One network carried ore trucks and nurses' cars in the same
> figure, and the only lever a player had was to build more road.
> 
> Jerus: "a mine and an apartment building shouldn't be creating the same kind
> of transportation demand." A freight problem and a commuter problem have
> different answers - a rail line against a transit line - and until the
> demands are separate the city cannot say which one it has.
> 
> WHY BULK IS ITS OWN STREAM AND NOT JUST MORE GOODS. Jerus again: "two types
> of freighting, goods and large goods, large goods would be stuff like ore".
> The split is not about weight for its own sake, it is about WHAT CAN CARRY
> IT. A tonne of ore or aggregate goes by rail happily; a shop's weekly
> delivery of bread and milk is a van at a back door, and no railway ever
> built solves it. So the rail-eligibility rule falls out of the classes
> rather than needing a table of exceptions:
> 
>                 inside the city          across the boundary
>   COMMUTERS     transit, capped               -
>   GOODS         road only                 rail-eligible
>   BULK          rail-eligible             rail-eligible
> 
> COMMUTERS NEVER CROSS THE BOUNDARY, which is why there is no fourth
> constant for it: somebody who moves to the city is migration, not a
> commute, and this game has no suburbs to commute in from.
> 
> ORDINAL IS NOT A SAVED KEY today and nothing here is indexed by it in a
> file - the loads are derived from the building stock every month (see
> ServicesManager.updateInfrastructure), which is why this could be added at
> all without moving the save format. If that ever stops being true, new
> constants go on the END, for the reason BuildingType's header gives.

**Used by (45):** [AdviceValueOracle](AdviceValueOracle.md), [BuildAdvice](BuildAdvice.md), [BuildingsTemplate](BuildingsTemplate.md), [CarCheck](CarCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [EconomyManager](EconomyManager.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ForestryCheck](ForestryCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [Good](Good.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HomeRailCheck](HomeRailCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InfrastructureManager](InfrastructureManager.md), [InfrastructureScreen](InfrastructureScreen.md), [IslandLinkCheck](IslandLinkCheck.md), [LandlordPortCheck](LandlordPortCheck.md), [LongPlaytest](LongPlaytest.md), [MaterialsCheck](MaterialsCheck.md), [OilCheck](OilCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PortCheck](PortCheck.md), [Ports](Ports.md), [PowerPlanCheck](PowerPlanCheck.md), [ProcessingSector](ProcessingSector.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [Sector](Sector.md), [ServicesManager](ServicesManager.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [VanCheck](VanCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 44 | `Traffic.COMMUTERS` | People, to and from work. |
| 47 | `Traffic.GOODS` | Palletised and packaged - the shelf, mostly. |
| 50 | `Traffic.BULK` | Ore, steel, crops, aggregate. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `private final String label` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 41 | 20 | **type** `public enum Traffic` | The three things that move, which used to be one number. |
| 54 | 1 | `Traffic(String label)` |  |
| 56 | 1 | `public String label()` |  |
| 59 | 1 | `public boolean isFreight()` | True for the two that are things rather than people. |

