# HistoricalLicenceCheck.java - 720 lines · 24 methods · 0 constants · harnesses

`ham/citybuildersim/HistoricalLicenceCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> R2d's independent discoveries meet R2c's captured patent service.
> WHY (R2d): a net fitting estimate could charge for a patent whose real
> production bill stayed zero. Staffed works and rail invoices must pay,
> preserve their captured bills, and close the same month's money audit.

**Uses:** [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (93), [LicenceFees](LicenceFees.md) (66), [Good](Good.md) (53), [Game](Game.md) (35), [ResearchCatalog](ResearchCatalog.md) (18), [RecipeChanges](RecipeChanges.md) (16), [BuildingsTemplate](BuildingsTemplate.md) (15), [EquipmentFit](EquipmentFit.md) (14), [ResearchCheck](ResearchCheck.md) (13), [FittingCheck](FittingCheck.md) (11), [Recipes](Recipes.md) (10), [JobType](JobType.md) (8), [SectorState](SectorState.md) (8), [BuildingsStacks](BuildingsStacks.md) (7), [LicenceFeesCheck](LicenceFeesCheck.md) (7), [RecipeCheck](RecipeCheck.md) (6), [Founding](Founding.md) (6), [MoneyAudit](MoneyAudit.md) (6), [RefineryFlow](RefineryFlow.md) (5), [MaterialsCheck](MaterialsCheck.md) (4), [Equipment](Equipment.md) (4), [Resource](Resource.md) (4), [Freight](Freight.md) (4), [EquipmentCheck](EquipmentCheck.md) (4), [Forms1900Check](Forms1900Check.md) (4), [SubstationCheck](SubstationCheck.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [DataSave](DataSave.md) (3), [Sector](Sector.md) (2), [Trade](Trade.md) (2)... and 14 more

**Used by (12):** [FitoutCheck](FitoutCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [SubstationCheck](SubstationCheck.md), [WaterPowerCheck](WaterPowerCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 15 | `private static int checks, fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 707 | **type** `public final class HistoricalLicenceCheck` | R2d's independent discoveries meet R2c's captured patent service. |
| 16 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 21 | 3 | `static boolean near(double a, double b)` |  |
| 24 | 3 | `static Game town(String label, boolean historical)` |  |
| 28 | 3 | `static Game pricedTown(String label, boolean historical)` | A licence-value fixture with an explicitly owned district, so even a town below the free founding carry has a real wires price. |
| 31 | 8 | `private static Game town(String label, boolean historical, boolean priced)` |  |
| 39 | 11 | `static BuildingsTemplate stand(Game g, String name, int count)` |  |
| 50 | 27 | `static void tools() throws Exception` |  |
| 78 | 111 | `static void casterOpenings() throws Exception` |  |
| 190 | 5 | `private static double casterValue(Game g, BuildingsStacks fleet, Recipes.Prices prices, long without)` |  |
| 195 | 38 | `static void copper() throws Exception` |  |
| 233 | 53 | `static void cracker(boolean catalytic, boolean reject) throws Exception` |  |
| 286 | 32 | `static void publicPieces() throws Exception` |  |
| 319 | 50 | `static void demolishedRail() throws Exception` |  |
| 370 | 38 | `static void lastRailClosed() throws Exception` |  |
| 409 | 55 | `static void lastUnfittedRailClosed() throws Exception` |  |
| 465 | 46 | `static void railEligibility() throws Exception` |  |
| 512 | 7 | `static double railMemo(Game g)` |  |
| 520 | 100 | `static void rail() throws Exception` |  |
| 622 | 24 | `static Game closedSteamInvoice(String label) throws Exception` | A real steam-service period, then its last depot closed before the invoice. |
| 647 | 3 | `static double savedSteam(Game g)` |  |
| 651 | 11 | `static Game loadSteamInvoice(Game from)` |  |
| 664 | 18 | `static boolean saveChecks() throws Exception` | SaveFileCheck: the full writer/loader retains a steam period after its asset is gone. |
| 684 | 26 | `static boolean readChecks() throws Exception` | ReadPathCheck: live and loaded reads cannot reconstruct the saved period from no remaining assets. |
| 711 | 9 | `public static void main(String[] args) throws Exception` |  |

