# HistoricalLicenceCheck.java - 780 lines · 25 methods · 0 constants · harnesses

`ham/citybuildersim/HistoricalLicenceCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> R2d's independent discoveries meet R2c's captured patent service.
> WHY (R2d): a net fitting estimate could charge for a patent whose real
> production bill stayed zero. Staffed works and rail invoices must pay,
> preserve their captured bills, and close the same month's money audit.

**Uses:** [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (101), [LicenceFees](LicenceFees.md) (74), [Good](Good.md) (58), [Game](Game.md) (36), [ResearchCatalog](ResearchCatalog.md) (19), [RecipeChanges](RecipeChanges.md) (16), [BuildingsTemplate](BuildingsTemplate.md) (15), [ResearchCheck](ResearchCheck.md) (14), [EquipmentFit](EquipmentFit.md) (14), [FittingCheck](FittingCheck.md) (11), [JobType](JobType.md) (10), [Recipes](Recipes.md) (10), [BuildingsStacks](BuildingsStacks.md) (8), [SectorState](SectorState.md) (8), [LicenceFeesCheck](LicenceFeesCheck.md) (7), [RecipeCheck](RecipeCheck.md) (6), [Founding](Founding.md) (6), [MoneyAudit](MoneyAudit.md) (6), [RefineryFlow](RefineryFlow.md) (5), [MaterialsCheck](MaterialsCheck.md) (4), [Equipment](Equipment.md) (4), [Sector](Sector.md) (4), [Resource](Resource.md) (4), [Freight](Freight.md) (4), [EquipmentCheck](EquipmentCheck.md) (4), [Forms1900Check](Forms1900Check.md) (4), [SubstationCheck](SubstationCheck.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [NewUnit](NewUnit.md) (3), [DataSave](DataSave.md) (3)... and 16 more

**Used by (12):** [FitoutCheck](FitoutCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [SubstationCheck](SubstationCheck.md), [WaterPowerCheck](WaterPowerCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 15 | `private static int checks, fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 767 | **type** `public final class HistoricalLicenceCheck` | R2d's independent discoveries meet R2c's captured patent service. |
| 16 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 21 | 3 | `static boolean near(double a, double b)` |  |
| 24 | 3 | `static Game town(String label, boolean historical)` |  |
| 28 | 3 | `static Game pricedTown(String label, boolean historical)` | A licence-value fixture with an explicitly owned district, so even a town below the free founding carry has a real wires price. |
| 31 | 8 | `private static Game town(String label, boolean historical, boolean priced)` |  |
| 39 | 11 | `static BuildingsTemplate stand(Game g, String name, int count)` |  |
| 50 | 27 | `static void tools() throws Exception` |  |
| 78 | 159 | `static void casterOpenings() throws Exception` |  |
| 238 | 11 | `private static double captureCasterBill(Game g, BuildingsStacks fleet, Sector mills, double rate)` |  |
| 250 | 5 | `private static double casterValue(Game g, BuildingsStacks fleet, Recipes.Prices prices, long without)` |  |
| 255 | 38 | `static void copper() throws Exception` |  |
| 293 | 53 | `static void cracker(boolean catalytic, boolean reject) throws Exception` |  |
| 346 | 32 | `static void publicPieces() throws Exception` |  |
| 379 | 50 | `static void demolishedRail() throws Exception` |  |
| 430 | 38 | `static void lastRailClosed() throws Exception` |  |
| 469 | 55 | `static void lastUnfittedRailClosed() throws Exception` |  |
| 525 | 46 | `static void railEligibility() throws Exception` |  |
| 572 | 7 | `static double railMemo(Game g)` |  |
| 580 | 100 | `static void rail() throws Exception` |  |
| 682 | 24 | `static Game closedSteamInvoice(String label) throws Exception` | A real steam-service period, then its last depot closed before the invoice. |
| 707 | 3 | `static double savedSteam(Game g)` |  |
| 711 | 11 | `static Game loadSteamInvoice(Game from)` |  |
| 724 | 18 | `static boolean saveChecks() throws Exception` | SaveFileCheck: the full writer/loader retains a steam period after its asset is gone. |
| 744 | 26 | `static boolean readChecks() throws Exception` | ReadPathCheck: live and loaded reads cannot reconstruct the saved period from no remaining assets. |
| 771 | 9 | `public static void main(String[] args) throws Exception` |  |

