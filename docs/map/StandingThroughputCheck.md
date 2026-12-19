# StandingThroughputCheck.java - 224 lines · 18 methods · 7 constants · harnesses

`ham/citybuildersim/StandingThroughputCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The same kiln at unchanged prices and crew-fill, with only completed physical production different.

**Uses:** [JobType](JobType.md) (9), [Good](Good.md) (7), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (7), [Game](Game.md) (6), [Sector](Sector.md) (5), [RecipeCheck](RecipeCheck.md) (5), [EquipmentFit](EquipmentFit.md) (4), [Trade](Trade.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2), [Equipment](Equipment.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (2), [RecipeChange](RecipeChange.md) (2), [LicenceFees](LicenceFees.md) (2), [FittingCheck](FittingCheck.md) (2), [EquipmentCheck](EquipmentCheck.md) (2), [ResearchCatalog](ResearchCatalog.md) (1), [GoodsMarket](GoodsMarket.md) (1), [RecipeChanges](RecipeChanges.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 11 | `StandingThroughputCheck.PIECE` | `"long-kiln"` |  |
| 12 | `StandingThroughputCheck.LIME` | `Good.LIME` |  |
| 13 | `StandingThroughputCheck.COAL` | `Good.THERMAL_COAL` |  |
| 14 | `StandingThroughputCheck.NAMEPLATE` | `18_000` |  |
| 15 | `StandingThroughputCheck.OLD_COAL` | `5_400` |  |
| 16 | `StandingThroughputCheck.NEW_COAL` | `3_600` |  |
| 17 | `StandingThroughputCheck.COAL_AT_M45` | `.002015240` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 18 | `private static int checks` |  |
| 19 | `private static int failures` |  |
| 20 | `private static int badPremises` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 10 | 215 | **type** `public final class StandingThroughputCheck` | The same kiln at unchanged prices and crew-fill, with only completed physical production different. |
| 22 | 5 | **type** `private record Town(Game game, BuildingsTemplate kiln, Sector owner)` |  |
| 23 | 1 | `Equipment piece()` _(in StandingThroughputCheck.Town)_ |  |
| 24 | 1 | `BuildingsStacks stack()` _(in StandingThroughputCheck.Town)_ |  |
| 25 | 1 | `EquipmentFit.Verdict verdict()` _(in StandingThroughputCheck.Town)_ |  |
| 28 | 2 | **type** `private record Observed(double lime, double coal, double fuelBill, double licence, double payroll, long ord...` |  |
| 31 | 8 | `private static void expect(String label, boolean ok, String actual, boolean premise)` |  |
| 40 | 4 | `private static void same(String label, double want, double got, boolean premise)` |  |
| 45 | 24 | `private static Town city(String label, boolean fitted, boolean fixedCrew, boolean mixed) throws Exception` |  |
| 70 | 4 | `private static void freezeCoal(Game g)` |  |
| 75 | 6 | `private static void price(Game g, Good good, double city)` |  |
| 82 | 11 | `private static void service(Town t, double road)` |  |
| 94 | 15 | `private static Observed produce(Town t, double road)` |  |
| 110 | 10 | `private static Town restored(Town t, String label)` |  |
| 121 | 9 | `private static void quote(String label, Town t, double expected)` |  |
| 131 | 16 | `private static void compareRuns(String label, boolean fixedCrew) throws Exception` |  |
| 148 | 3 | `private static double openingGain(Town t)` |  |
| 152 | 33 | `private static double paired(String label, Town bare, Town fitted, double road, boolean fixedCrew, double openingGain)` |  |
| 186 | 6 | `private static void noLimeMarket(Town t)` |  |
| 193 | 17 | `private static void mixed() throws Exception` |  |
| 211 | 13 | `public static void main(String[] args) throws Exception` |  |

