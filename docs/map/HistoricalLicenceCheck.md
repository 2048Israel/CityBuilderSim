# HistoricalLicenceCheck.java - 812 lines · 27 methods · 0 constants · harnesses

`ham/citybuildersim/HistoricalLicenceCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> R2d's independent discoveries meet R2c's captured patent service.
> WHY (R2d): a net fitting estimate could charge for a patent whose real
> production bill stayed zero. Staffed works and rail invoices must pay,
> preserve their captured bills, and close the same month's money audit.

**Uses:** [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (98), [LicenceFees](LicenceFees.md) (76), [Good](Good.md) (55), [Game](Game.md) (38), [EquipmentFit](EquipmentFit.md) (20), [ResearchCatalog](ResearchCatalog.md) (19), [BuildingsTemplate](BuildingsTemplate.md) (16), [RecipeChanges](RecipeChanges.md) (16), [ResearchCheck](ResearchCheck.md) (14), [FittingCheck](FittingCheck.md) (11), [JobType](JobType.md) (10), [Recipes](Recipes.md) (10), [BuildingsStacks](BuildingsStacks.md) (8), [SectorState](SectorState.md) (8), [LicenceFeesCheck](LicenceFeesCheck.md) (7), [RecipeCheck](RecipeCheck.md) (6), [Founding](Founding.md) (6), [MoneyAudit](MoneyAudit.md) (6), [Equipment](Equipment.md) (5), [EquipmentCheck](EquipmentCheck.md) (5), [RefineryFlow](RefineryFlow.md) (5), [MaterialsCheck](MaterialsCheck.md) (4), [Sector](Sector.md) (4), [Resource](Resource.md) (4), [Freight](Freight.md) (4), [Forms1900Check](Forms1900Check.md) (4), [SubstationCheck](SubstationCheck.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [NewUnit](NewUnit.md) (3), [DataSave](DataSave.md) (3)... and 17 more

**Used by (14):** [FitoutCheck](FitoutCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [StandingThroughputCheck](StandingThroughputCheck.md), [SubstationCheck](SubstationCheck.md), [WaterPowerCheck](WaterPowerCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 16 | `private static int checks, fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 798 | **type** `public final class HistoricalLicenceCheck` | R2d's independent discoveries meet R2c's captured patent service. |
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
| 557 | 46 | `static void railEligibility() throws Exception` |  |
| 604 | 7 | `static double railMemo(Game g)` |  |
| 612 | 100 | `static void rail() throws Exception` |  |
| 714 | 24 | `static Game closedSteamInvoice(String label) throws Exception` | A real steam-service period, then its last depot closed before the invoice. |
| 739 | 3 | `static double savedSteam(Game g)` |  |
| 743 | 11 | `static Game loadSteamInvoice(Game from)` |  |
| 756 | 18 | `static boolean saveChecks() throws Exception` | SaveFileCheck: the full writer/loader retains a steam period after its asset is gone. |
| 776 | 26 | `static boolean readChecks() throws Exception` | ReadPathCheck: live and loaded reads cannot reconstruct the saved period from no remaining assets. |
| 803 | 9 | `public static void main(String[] args) throws Exception` |  |

