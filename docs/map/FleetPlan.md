# FleetPlan.java - 138 lines · 21 methods · 1 constants · model

`ham/citybuildersim/FleetPlan.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit.

**Uses:** [Equipment](Equipment.md) (12), [Game](Game.md) (10), [Good](Good.md) (10), [Fitout](Fitout.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (5), [FleetEconomics](FleetEconomics.md) (5), [StackCrew](StackCrew.md) (4), [Markets](Markets.md) (4), [NewUnit](NewUnit.md) (2), [Landmasses](Landmasses.md) (1), [RecipeChanges](RecipeChanges.md) (1), [Recipes](Recipes.md) (1), [Fittings](Fittings.md) (1)

**Used by (7):** [BusinessInvestment](BusinessInvestment.md), [EquipmentFit](EquipmentFit.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Game](Game.md), [OpeningOrderCheck](OpeningOrderCheck.md), [RecipeChanges](RecipeChanges.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 92 | `FleetPlan.Delivery.NONE` | `new Delivery(Map.of(), 0, 0, 0)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 11 | `private final Game game` |  |
| 12 | `private final BuildingsTemplate template` |  |
| 13 | `private final Fitout fit` |  |
| 14 | `private final Equipment refit` |  |
| 15 | `private final long count` |  |
| 16 | `private final int landmass` |  |
| 17 | `private final double landCost` |  |
| 18 | `private final Delivery delivery` |  |
| 19 | `private StackCrew.Opening opening` |  |
| 20 | `private FleetEconomics economics` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 10 | 129 | **type** `public final class FleetPlan` | A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit. |
| 22 | 3 | `FleetPlan(Game game, Fitout fit, long count, int landmass, double landCost, Map<Good, Double> carriedAhead)` |  |
| 26 | 11 | `private FleetPlan(Game game, BuildingsTemplate template, Fitout fit, Equipment refit, long count, int landmass, double landCost...` |  |
| 38 | 4 | `static FleetPlan refit(Game game, BuildingsTemplate template, Equipment piece)` |  |
| 43 | 1 | `public BuildingsTemplate template()` |  |
| 44 | 1 | `public Fitout fit()` |  |
| 45 | 1 | `public long count()` |  |
| 46 | 1 | `public int landmass()` |  |
| 47 | 1 | `public double landCost()` |  |
| 48 | 1 | `public double equipmentCost()` |  |
| 49 | 1 | `public double deliveredTrucks()` |  |
| 51 | 1 | `Delivery delivery()` |  |
| 52 | 1 | `Equipment refitPiece()` |  |
| 54 | 3 | `boolean matchesRefit(Game game, BuildingsTemplate template, Equipment piece)` |  |
| 58 | 19 | `FleetEconomics economics(NewUnit unit)` |  |
| 78 | 4 | `StackCrew.Opening opening(NewUnit unit)` |  |
| 83 | 6 | `static Delivery openingDelivery(Game game, Fitout fit, long count, Map<Good, Double> carriedAhead)` |  |
| 91 | 47 | **type** `record Delivery(Map<Good, Markets.Purchase> goods, double total, double salesTax, double trucks)` | Every good is quoted once at the combined quantity the buyers will draw. |
| 94 | 3 | `static Delivery quote(Game game, List<Equipment> pieces, long count)` _(in FleetPlan.Delivery)_ |  |
| 98 | 23 | `static Delivery quote(Game game, List<Equipment> pieces, long count, Map<Good, Double> carriedAhead)` _(in FleetPlan.Delivery)_ |  |
| 122 | 3 | `static double trucksFor(Equipment piece, long count)` _(in FleetPlan.Delivery)_ |  |
| 126 | 3 | `void draw(Game game)` _(in FleetPlan.Delivery)_ |  |
| 130 | 6 | `void draw(Game game, double paid)` _(in FleetPlan.Delivery)_ |  |

