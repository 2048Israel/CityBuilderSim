# HistoricalLicenceCheck.java - 873 lines · 28 methods · 0 constants · harnesses

`ham/citybuildersim/HistoricalLicenceCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> R2d's independent discoveries meet R2c's captured patent service.
> WHY (R2d): a net fitting estimate could charge for a patent whose real
> production bill stayed zero. Staffed works and rail invoices must pay,
> preserve their captured bills, and close the same month's money audit.

**Uses:** [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (102), [LicenceFees](LicenceFees.md) (81), [Good](Good.md) (58), [Game](Game.md) (39), [EquipmentFit](EquipmentFit.md) (20), [ResearchCatalog](ResearchCatalog.md) (20), [BuildingsTemplate](BuildingsTemplate.md) (17), [RecipeChanges](RecipeChanges.md) (17), [ResearchCheck](ResearchCheck.md) (15), [JobType](JobType.md) (11), [FittingCheck](FittingCheck.md) (11), [Recipes](Recipes.md) (10), [BuildingsStacks](BuildingsStacks.md) (9), [SectorState](SectorState.md) (9), [MoneyAudit](MoneyAudit.md) (8), [RecipeCheck](RecipeCheck.md) (7), [LicenceFeesCheck](LicenceFeesCheck.md) (7), [Founding](Founding.md) (6), [Equipment](Equipment.md) (5), [EquipmentCheck](EquipmentCheck.md) (5), [Sector](Sector.md) (5), [RefineryFlow](RefineryFlow.md) (5), [MaterialsCheck](MaterialsCheck.md) (4), [Resource](Resource.md) (4), [Freight](Freight.md) (4), [Trade](Trade.md) (4), [Forms1900Check](Forms1900Check.md) (4), [SubstationCheck](SubstationCheck.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [NewUnit](NewUnit.md) (3)... and 18 more

**Used by (14):** [FitoutCheck](FitoutCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [StandingThroughputCheck](StandingThroughputCheck.md), [SubstationCheck](SubstationCheck.md), [WaterPowerCheck](WaterPowerCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 16 | `private static int checks, fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 859 | **type** `public final class HistoricalLicenceCheck` | R2d's independent discoveries meet R2c's captured patent service. |
| 17 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 22 | 3 | `static boolean near(double a, double b)` |  |
| 27 | 10 | `static DoubleConsumer builderWageMultiple(Game game)` | Move the attached construction invoice without moving the works' crew, inputs, or the founding split. |
| 38 | 10 | `static EquipmentFit.Verdict rejectAttached(Game game, BuildingsTemplate template, Equipment piece, DoubleConsumer wages)` |  |
| 48 | 3 | `static Game town(String label, boolean historical)` |  |
| 52 | 3 | `static Game pricedTown(String label, boolean historical)` | A licence-value fixture with an explicitly owned district, so even a town below the free founding carry has a real wires price. |
| 55 | 8 | `private static Game town(String label, boolean historical, boolean priced)` |  |
| 63 | 11 | `static BuildingsTemplate stand(Game g, String name, int count)` |  |
| 74 | 27 | `static void tools() throws Exception` |  |
| 102 | 167 | `static void casterOpenings() throws Exception` |  |
| 270 | 11 | `private static double captureCasterBill(Game g, BuildingsStacks fleet, Sector mills, double rate)` |  |
| 282 | 5 | `private static double casterValue(Game g, BuildingsStacks fleet, Recipes.Prices prices, long without)` |  |
| 287 | 38 | `static void copper() throws Exception` |  |
| 325 | 53 | `static void cracker(boolean catalytic, boolean reject) throws Exception` |  |
| 378 | 32 | `static void publicPieces() throws Exception` |  |
| 411 | 50 | `static void demolishedRail() throws Exception` |  |
| 462 | 38 | `static void lastRailClosed() throws Exception` |  |
| 501 | 55 | `static void lastUnfittedRailClosed() throws Exception` |  |
| 557 | 48 | `static void railEligibility() throws Exception` |  |
| 606 | 7 | `static double railMemo(Game g)` |  |
| 614 | 100 | `static void rail() throws Exception` |  |
| 716 | 24 | `static Game closedSteamInvoice(String label) throws Exception` | A real steam-service period, then its last depot closed before the invoice. |
| 741 | 3 | `static double savedSteam(Game g)` |  |
| 745 | 11 | `static Game loadSteamInvoice(Game from)` |  |
| 758 | 18 | `static boolean saveChecks() throws Exception` | SaveFileCheck: the full writer/loader retains a steam period after its asset is gone. |
| 778 | 26 | `static boolean readChecks() throws Exception` | ReadPathCheck: live and loaded reads cannot reconstruct the saved period from no remaining assets. |
| 805 | 54 | `static void truckService() throws Exception` |  |
| 860 | 13 | `public static void main(String[] args) throws Exception` |  |

