# AdviceValueOracle.java - 418 lines · 16 methods · 0 constants · model

`ham/citybuildersim/AdviceValueOracle.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Independent discounted arithmetic for BuildAdviceCheck's complete-plan law.
> WHY. Reading the value object back through its own factory could never find
> an omitted cost. This fixture helper reads quotes, stocks and physical model
> inputs, and computes the cash flows without calling WorksValue.

**Uses:** [BuildAdvice](BuildAdvice.md) (47), [BuildingsTemplate](BuildingsTemplate.md) (40), [Game](Game.md) (19), [NewUnit](NewUnit.md) (16), [LandManager](LandManager.md) (9), [JobType](JobType.md) (5), [CityLand](CityLand.md) (5), [Health](Health.md) (5), [StackCrew](StackCrew.md) (4), [Sector](Sector.md) (4), [BuildingType](BuildingType.md) (4), [PowerDispatch](PowerDispatch.md) (4), [Crime](Crime.md) (4), [BuildingsStacks](BuildingsStacks.md) (3), [BuildCard](BuildCard.md) (3), [Traffic](Traffic.md) (3), [Statement](Statement.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (2), [Zoning](Zoning.md) (2), [AutoBuilder](AutoBuilder.md) (2), [ConstructionControl](ConstructionControl.md) (2), [WageBand](WageBand.md) (1), [BuildingManager](BuildingManager.md) (1), [DebtQuote](DebtQuote.md) (1), [LandParcel](LandParcel.md) (1), [InfrastructureManager](InfrastructureManager.md) (1), [CareType](CareType.md) (1)

**Used by (3):** [BuildAdviceCheck](BuildAdviceCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 240 | `final Game game` |  |
| 241 | `final Set<Integer> parcels` |  |
| 242 | `final LandManager.Use use` |  |
| 243 | `double dry, steep, forest, taken, works, runs` |  |
| 244 | `double free, paid` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 403 | **type** `final class AdviceValueOracle` | Independent discounted arithmetic for BuildAdviceCheck's complete-plan law. |
| 17 | 1 | `private AdviceValueOracle()` |  |
| 19 | 103 | `static double[] value(Game g, BuildAdvice.Suggestion s, double land, double treasury)` |  |
| 123 | 10 | `private static double payslips(Game game, long[] crew)` |  |
| 134 | 12 | `private static boolean maintained(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> stock, BuildAdvice.Ahead at, Map<...` |  |
| 147 | 16 | `private static long powerCount(Game g, Map<BuildingsTemplate, Long> stock, BuildingsTemplate t, BuildAdvice.Ahead at, long limi...` |  |
| 165 | 38 | `static double[] powerService(Game g, Map<BuildingsTemplate, Long> stock, BuildAdvice.Ahead at, Map<BuildingsTemplate, Long> loads)` | Independent firm supply and pending draw: the founding grid has no posts; each plant has its own (REV-PW9). |
| 204 | 14 | `private static double firm(UtilitiesHandler utility, BuildingsTemplate t, NewUnit unit, long count, double[] fill, double share...` |  |
| 220 | 18 | `private static double[] credit(Game g, double gap, double discount, double months)` | Present cost and cash actually raised, including the quoted granule's excess. |
| 239 | 70 | **type** `private static final class Ground` |  |
| 245 | 14 | `Ground(Game g, BuildingsTemplate t, double free)` _(in AdviceValueOracle.Ground)_ |  |
| 259 | 16 | `private double available()` _(in AdviceValueOracle.Ground)_ |  |
| 275 | 33 | `double use(double area)` _(in AdviceValueOracle.Ground)_ |  |
| 310 | 12 | `private static Map<BuildingsTemplate, Long> ready(Game g, Map<BuildingsTemplate, Long> orders, double month)` |  |
| 323 | 10 | `private static double gross(Game g, NewUnit unit, double use)` |  |
| 334 | 26 | `private static double running(Game g, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> after, BuildAdvice.Ahea...` |  |
| 361 | 3 | `private static double fraction(double[] service)` |  |
| 365 | 53 | `private static double restored(Game g, BuildAdvice.Measure measure, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate,...` |  |

