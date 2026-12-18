# FleetPlan.java - 246 lines · 35 methods · 2 constants · model

`ham/citybuildersim/FleetPlan.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit.

**Uses:** [FleetEconomics](FleetEconomics.md) (17), [Good](Good.md) (16), [Game](Game.md) (12), [Equipment](Equipment.md) (12), [BuildingsTemplate](BuildingsTemplate.md) (10), [Markets](Markets.md) (10), [StackCrew](StackCrew.md) (7), [Fitout](Fitout.md) (6), [NewUnit](NewUnit.md) (5), [Sector](Sector.md) (5), [Landmasses](Landmasses.md) (1), [JobType](JobType.md) (1), [RecipeChanges](RecipeChanges.md) (1), [Recipes](Recipes.md) (1)

**Used by (11):** [BusinessInvestment](BusinessInvestment.md), [EquipmentFit](EquipmentFit.md), [Fitout](Fitout.md), [FitoutCheck](FitoutCheck.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [RecipeChanges](RecipeChanges.md), [StackCrew](StackCrew.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 137 | `FleetPlan.ProjectedCity.EMPTY` | `new ProjectedCity(Map.of(), Map.of(), 0)` |  |
| 194 | `FleetPlan.Delivery.NONE` | `new Delivery(Map.of(), 0, 0, 0)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 10 | `private final Game game` |  |
| 11 | `private final BuildingsTemplate template` |  |
| 12 | `private final Fitout fit` |  |
| 13 | `private final Equipment refit` |  |
| 14 | `private final long count` |  |
| 15 | `private final int landmass` |  |
| 16 | `private final double landCost` |  |
| 17 | `private final Delivery delivery` |  |
| 18 | `private final ProjectedCity ahead` |  |
| 19 | `private StackCrew.Opening opening` |  |
| 20 | `private FleetEconomics economics` |  |
| 21 | `private FleetEconomics.PowerChange power` |  |
| 22 | `private boolean powerPriced` |  |
| 138 | `private final Map<BuildingsTemplate, FleetPlan> openings` |  |
| 139 | `private final Map<Good, Map<Sector, Double>> reserved` |  |
| 140 | `private final double deliveredTrucks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 238 | **type** `public final class FleetPlan` | A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit. |
| 24 | 3 | `FleetPlan(Game game, Fitout fit, long count, int landmass, double landCost, ProjectedCity ahead)` |  |
| 28 | 12 | `private FleetPlan(Game game, BuildingsTemplate template, Fitout fit, Equipment refit, long count, int landmass, double landCost...` |  |
| 41 | 4 | `static FleetPlan refit(Game game, BuildingsTemplate template, Equipment piece)` |  |
| 46 | 1 | `public BuildingsTemplate template()` |  |
| 47 | 1 | `public Fitout fit()` |  |
| 48 | 1 | `public long count()` |  |
| 49 | 1 | `public int landmass()` |  |
| 50 | 1 | `public double landCost()` |  |
| 51 | 1 | `public double equipmentCost()` |  |
| 52 | 1 | `public double deliveredTrucks()` |  |
| 54 | 5 | `public Map<Good, Markets.Draw> purchases()` |  |
| 60 | 1 | `Delivery delivery()` |  |
| 61 | 1 | `Equipment refitPiece()` |  |
| 63 | 8 | `long earlierLicensedPosts(JobType licence)` |  |
| 72 | 3 | `boolean matchesRefit(Game game, BuildingsTemplate template, Equipment piece)` |  |
| 76 | 3 | `boolean matchesOpening(Game game, BuildingsTemplate template, long count)` |  |
| 80 | 5 | `boolean sameCommitment(FleetPlan other)` |  |
| 86 | 21 | `FleetEconomics economics(NewUnit unit)` |  |
| 108 | 4 | `StackCrew.Opening opening(NewUnit unit)` |  |
| 113 | 14 | `FleetEconomics.PowerChange power(NewUnit unit)` |  |
| 128 | 6 | `static Delivery openingDelivery(Game game, Fitout fit, long count, ProjectedCity ahead)` |  |
| 136 | 55 | **type** `static final class ProjectedCity` | Commitments made by earlier rows, added to the city's standing and queued fleet. |
| 142 | 6 | `private ProjectedCity(Map<BuildingsTemplate, FleetPlan> openings, Map<Good, Map<Sector, Double>> reserved, double deliveredTrucks)` _(in FleetPlan.ProjectedCity)_ |  |
| 149 | 10 | `ProjectedCity withOpening(FleetPlan plan, Markets.Purchase materialsAllowance, Markets.Purchase paving)` _(in FleetPlan.ProjectedCity)_ |  |
| 160 | 5 | `private static void addPurchase(Map<Good, Map<Sector, Double>> goods, Markets.Purchase purchase)` _(in FleetPlan.ProjectedCity)_ |  |
| 166 | 1 | `Map<Sector, Double> remaining(Good good)` _(in FleetPlan.ProjectedCity)_ |  |
| 167 | 1 | `double deliveredTrucks()` _(in FleetPlan.ProjectedCity)_ |  |
| 168 | 1 | `boolean hasOpenings()` _(in FleetPlan.ProjectedCity)_ |  |
| 170 | 15 | `Map<BuildingsTemplate, FleetEconomics.State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites, ...` _(in FleetPlan.ProjectedCity)_ |  |
| 186 | 4 | `private static FleetEconomics.State add(FleetEconomics.State base, FleetPlan order)` _(in FleetPlan.ProjectedCity)_ |  |
| 193 | 53 | **type** `record Delivery(Map<Good, Markets.Purchase> goods, double total, double salesTax, double trucks)` | Every good is quoted once at the combined quantity the buyers will draw. |
| 196 | 3 | `static Delivery quote(Game game, List<Equipment> pieces, long count)` _(in FleetPlan.Delivery)_ |  |
| 200 | 23 | `static Delivery quote(Game game, List<Equipment> pieces, long count, ProjectedCity ahead)` _(in FleetPlan.Delivery)_ |  |
| 224 | 5 | `boolean sameDelivery(Delivery other)` _(in FleetPlan.Delivery)_ |  |
| 230 | 3 | `static double trucksFor(Equipment piece, long count)` _(in FleetPlan.Delivery)_ |  |
| 234 | 3 | `void draw(Game game)` _(in FleetPlan.Delivery)_ |  |
| 238 | 6 | `void draw(Game game, double paid)` _(in FleetPlan.Delivery)_ |  |

