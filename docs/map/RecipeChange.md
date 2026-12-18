# RecipeChange.java - 73 lines · 5 methods · 0 constants · model

`ham/citybuildersim/RecipeChange.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> One discovery's signed undo, relative to a template's immutable modern figures.
> 
> WHY (R2d; R1c calls 4 and 8): whole recipes could not keep the binder beside
> the tractor. Additive changes preserve both, with one final rounding.
> Physical units are the template's; money is priced once on read.

**Uses:** [Good](Good.md) (8), [JobType](JobType.md) (4), [ResearchCatalog](ResearchCatalog.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (1), [Equipment](Equipment.md) (1), [PriceLevel](PriceLevel.md) (1), [Research](Research.md) (1)

**Used by (14):** [BuildingCatalog](BuildingCatalog.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [EquipmentCheck](EquipmentCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [StandingThroughputCheck](StandingThroughputCheck.md), [Village1900Check](Village1900Check.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 59 | **type** `public record RecipeChange(String code, String since, String piece, String after, String source, Map<Good, ...` | One discovery's signed undo, relative to a template's immutable modern figures. |
| 21 | 27 | `static RecipeChange read(JsonObject o, BuildingsTemplate t)` | Reads a sourced undo; bad entries cost that change, never half its fields. |
| 49 | 9 | `private static Map<Good, Double> goods(JsonObject o, String key)` |  |
| 59 | 5 | `private static double finite(JsonElement e)` |  |
| 65 | 3 | `private static double number(JsonObject o, String key)` |  |
| 70 | 3 | `public boolean knownAt(int month, Research found)` | Known on history's date or an earlier discovery here. |

