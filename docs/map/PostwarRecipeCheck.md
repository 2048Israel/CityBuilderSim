# PostwarRecipeCheck.java - 1,017 lines · 25 methods · 1 constants · harnesses

`ham/citybuildersim/PostwarRecipeCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The postwar engineering and business discoveries run their sourced earlier
> figures, compose in either order, retain saved decisions and leave default
> founding modern.
> WHY (R2e): knowing a catalogue date did not remove its modern productivity
> from an unfitted city. Every transition stands the affected template and
> crosses the real entry month. The identical fixture also runs on main's
> compiled model and data, using this branch's source JSON as its oracle.
> R2e-PE4: the Cement Plant's PE4 is defined against its rotary kiln, so a
> plant with the rotary kiln and without PE4 burns the study's 30% and every
> kiln step saves on the one before; sections 7-10 and 13 hold it, and each
> fails on the earlier calibration (rotary without PE4 at 6,160 t, PE4 a loss).

**Uses:** [Good](Good.md) (85), [EquipmentFit](EquipmentFit.md) (51), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (44), [LicenceFees](LicenceFees.md) (37), [Game](Game.md) (36), [BuildingsTemplate](BuildingsTemplate.md) (32), [JobType](JobType.md) (32), [Recipes](Recipes.md) (30), [ResearchCatalog](ResearchCatalog.md) (24), [BuildingsStacks](BuildingsStacks.md) (19), [Equipment](Equipment.md) (13), [RecipeCheck](RecipeCheck.md) (12), [RecipeChange](RecipeChange.md) (12), [JobQualifications](JobQualifications.md) (6), [RecipeChanges](RecipeChanges.md) (5), [DataSave](DataSave.md) (4), [Recipe](Recipe.md) (4), [FittingCheck](FittingCheck.md) (4), [Sector](Sector.md) (4), [MaterialsCheck](MaterialsCheck.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [PolicyDates](PolicyDates.md) (2), [RefineryFlow](RefineryFlow.md) (2), [EquipmentCheck](EquipmentCheck.md) (2), [Forms1900Check](Forms1900Check.md) (2), [Founding](Founding.md) (1), [BuildingManager](BuildingManager.md) (1)

**Used by (1):** [ModernRowsCheck](ModernRowsCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 913 | `PostwarRecipeCheck.OLD_PLANT_MORE_HOUSES` | `250` | The Houses stood beside the village's 400 for section 13's crews (RES3): a door holds one household, so the village's 400 Houses hold 1,534 people where main's held 2,139, and the builders' fill (0.19) leaves the kiln... |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 30 | 988 | **type** `public final class PostwarRecipeCheck` | The postwar engineering and business discoveries run their sourced earlier figures, compose in either order, retain saved decisions and leave default founding modern. |
| 31 | 1 | `private PostwarRecipeCheck()` |  |
| 33 | 6 | `static void knownExcept(Game game, Set<String> except)` |  |
| 40 | 1 | `static boolean postwar(String code)` |  |
| 42 | 6 | `private static Map<String, Double> withCrew(Map<String, Double> figures, double noDiploma, double diploma)` |  |
| 50 | 3 | `private static Map<String, Double> undatedCrew(BuildingsTemplate t, Map<String, Double> figures)` | Recipe undo figures use the crew before the calendar transfer. |
| 55 | 5 | `static Map<String, Double> datedCrew(Map<String, Double> figures, double share)` | Calendar qualifications redistribute these two bands of the same crew. |
| 61 | 56 | `static void transitions(JsonObject data) throws Exception` |  |
| 118 | 31 | `static void pair(String name, String firstCode, String firstPiece, String secondCode, String secondPiece) throws Exception` |  |
| 150 | 47 | `static void stages() throws Exception` |  |
| 198 | 30 | `static void catalogueAndDefaults(JsonObject data) throws Exception` |  |
| 229 | 42 | `static void clockAndFlows() throws Exception` |  |
| 272 | 51 | `static void licenceCapture(String code) throws Exception` |  |
| 324 | 82 | `static void scopedStages() throws Exception` |  |
| 407 | 9 | `private static boolean assemblyCrew(BuildingsTemplate works, int noDiploma, double share)` |  |
| 417 | 10 | `static double entryGain(Game game, BuildingsTemplate template, RecipeChange entry) throws Exception` |  |
| 428 | 5 | `static double actualValue(BuildingsTemplate template, Recipes.Prices prices)` |  |
| 434 | 55 | `static void everyScopedGain(JsonObject data) throws Exception` |  |
| 490 | 66 | `static void kilnAccounting() throws Exception` |  |
| 557 | 29 | `static void newCementPlant() throws Exception` |  |
| 588 | 11 | `static Set<String> proposedPieces(Game game, BuildingsTemplate template) throws Exception` |  |
| 600 | 4 | `static boolean paysAt(Equipment piece, BuildingsTemplate template, Game game, double gain, EquipmentFit.Verdict quote)` |  |
| 605 | 189 | `static void chosenSetAndRefit(JsonObject data) throws Exception` |  |
| 795 | 112 | `static void wholeNetAndSavedProcess() throws Exception` |  |
| 915 | 70 | `static void oldPlantRefits() throws Exception` |  |
| 986 | 31 | `public static void main(String[] args) throws Exception` |  |

