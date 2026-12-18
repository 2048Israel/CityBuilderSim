# RecipeCheck.java - 1,361 lines · 48 methods · 3 constants · harnesses

`ham/citybuildersim/RecipeCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Recipes (R1c): the ways a building runs, as data on its template, chosen at the city's prices in a city founded the 1900 way, set on the template's
> figures weighted by the buildings of each part of a stack, and saved.
> 
> WHAT THIS HAS TO PROVE (R1c, 2026-11-05; docs/queue/R1c-notes.md; research-design 2.1 and 9). R1 and R1b made a piece of equipment the count of a
> stack's buildings still without it. This part lets a building know several ways to run, and a city founded the 1900 way run the best each part
> of a stack can, at its own prices. What is checkable:
> 
>   1. THE CATALOG READS RECIPES: a figure a recipe does not state is the template's top level, "uses": {} states uses nothing, the one entry that
>      states no figure is the default, a template with no list has one default recipe whose figures are its top level, a recipe's consumables are
>      priced at the founding's level as the top level's are, and each bad entry (two defaults or none, an unknown good or job type, a piece the
>      building does not carry, a piece that ends no form and that no recipe needs, two recipe pieces) is reported and skipped or its list dropped
>   2. A CITY FOUNDED THE DEFAULT WAY CHOOSES NOTHING: after months pressed, and with the driver asked outright, every template's figures are its
>      default recipe's, nothing is chosen and nothing is saved - including a template given recipes that would earn more
>   3. A CITY FOUNDED THE 1900 WAY RUNS THE BEST RECIPE AT ITS PRICES: the value of a month is the model's own sum, equal to the planners' running
>      cost with the power a works makes and its consumables; two recipes differing in one input flip with the price of it either side of the
>      break-even; a tie keeps the default and then the file's order; and in the city, the template's figures after the choice are the chosen
>      recipe's with the year's qualifications, from the driver called outright and from the month
>   4. KNOWN AND RUNNABLE: a recipe whose since is after the city's month, or a code not in the catalogue, is never chosen; on a template with a recipe piece the unfitted
>      part never runs a recipe that needs it, the fitted part never runs one that needs nothing (even when that earns more), and a part with
>      none it can run runs the default
>   5. THE MIX: of five buildings, two unfitted, the template's makes and uses are the weighted mean of the two recipes, its posts and its draw
>      rounded; with no unfitted building the fitted recipe's figures alone and with all of them the unfitted part's; with no building at all the
>      fitted part's; both parts on the default is exactly the top level, to the bit, and sets back what a mix had changed
>   6. THE FIT'S GAIN FOR A RECIPE PIECE: for a piece that ends no form it is the value of the best recipe a fitted building could run less that of
>      an unfitted one, and its verdict goes from NOT_YET to PAYS as a price crosses the break-even; a piece that ends a form keeps its form's
>      gain, a piece nothing needs adds nothing
>   7. SAVE AND LOAD: the choices are written only where a part runs other than the default and come back on a load, which ends on them and does
>      not strike them again from the loaded prices; the next month strikes them afresh, and an unbroken town and its reloaded twin run the same
>   8. A GAME THAT PLAYED A 1900 TOWN, then founded the default way, keeps no choice and no template off its top level
>   9. THE SHIPPED ROWS (R1c's data, buildings.json): in a town founded the 1900 way every template the file gives recipes has the choice read, its
>      unfitted part runs a recipe that needs nothing and is known in 1900 and its fitted part one that needs the piece (the farms' tractor is
>      PE14's, June 1917, so theirs runs the default in 1900), each the best its part can run at the city's prices by the model's own value(), and its figures are
>      the mix; the Oxygen Steel Shop's unfitted part runs the Bessemer converter and its fitted part the open hearth; the Pulp Mill, with no
>      piece, cannot run kraft before kraft's year and can from it, and runs the best it can; the farms buy no fuel on horses and the template's
>      fuel times the farms standing in a default town; each recipe piece is priced (PAYS or NOT_YET, its gain Recipes.gainOf()), never
>      NOT_KNOWN; and a reload of the town ends on the same choices and the same figures
> 
> Every fixture CAUSES its condition: the prices are moved across a break-even the harness solves from the model's own value function (affine in a
> price, so two evaluations give it), the recipes of 1 to 8 are given to the town's own templates (a city's templates are its own, and the Bakery they
> use has no shipped row), the counts are set on the stacks, and each figure is asserted against the recipes' own and the model's functions. The towns
> of 1 to 8 are 1900 villages that meet the shipped rows too, so each of their fixtures asks about its own template (choiceOf()), and 9 reads the rows.

**Uses:** [Recipes](Recipes.md) (130), [Good](Good.md) (115), [Recipe](Recipe.md) (86), [BuildingsTemplate](BuildingsTemplate.md) (61), [JobType](JobType.md) (46), [EquipmentFit](EquipmentFit.md) (42), [Game](Game.md) (36), [EquipmentCheck](EquipmentCheck.md) (23), [JobQualifications](JobQualifications.md) (17), [Equipment](Equipment.md) (12), [BuildingsStacks](BuildingsStacks.md) (11), [FittingCheck](FittingCheck.md) (7), [Sector](Sector.md) (7), [GameFiles](GameFiles.md) (7), [PolicyDates](PolicyDates.md) (5), [Founding](Founding.md) (4), [CityCalendar](CityCalendar.md) (4), [PriceLevel](PriceLevel.md) (3), [BuildingType](BuildingType.md) (3), [Forms1900Check](Forms1900Check.md) (2), [RecipeChange](RecipeChange.md) (2), [RecipeChanges](RecipeChanges.md) (2), [BuildingCatalog](BuildingCatalog.md) (2), [ResearchCatalog](ResearchCatalog.md) (2), [Fitout](Fitout.md) (2), [ProcessingSector](ProcessingSector.md) (1), [ExtractionSector](ExtractionSector.md) (1), [ResearchView](ResearchView.md) (1), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (1)

**Used by (10):** [FitoutCheck](FitoutCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [StandingThroughputCheck](StandingThroughputCheck.md), [SubstationCheck](SubstationCheck.md)

## Sections

| line | section |
|---:|---|
| 153 | · helpers |
| 315 | 1. the catalog reads recipes |
| 464 | 2. a city founded the default way chooses nothing |
| 505 | 3. a city founded the 1900 way runs the best recipe at its prices |
| 667 | 4. known and runnable |
| 762 | 5. the mix |
| 874 | 6. the fit's gain for a recipe piece |
| 1001 | 7. save and load |
| 1085 | 8. a Game that played a 1900 town, then founded the default way |
| 1117 | 9. the shipped rows |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `RecipeCheck.DRIVE` | `EquipmentCheck.DRIVE` |  |
| 317 | `RecipeCheck.WORKS` | `""" {"buildings": [ {"id": 1, "name": "Test Works", "category": "INDUSTRIAL",...` |  |
| 331 | `RecipeCheck.BAD` | `""" {"buildings": [ {"id": 1, "name": "Bad Works", "category": "INDUSTRIAL", ...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `static int fails` |  |
| 69 | `static PrintStream out` |  |
| 70 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 66 | 1296 | **type** `public class RecipeCheck` | Recipes (R1c): the ways a building runs, as data on its template, chosen at the city's prices in a city founded the 1900 way, set on the template's figures weighted by the buildings of each part of a stack, and saved. |
| 74 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 79 | 1 | `static void check(String label, boolean ok)` |  |
| 82 | 4 | `static void near(String label, double actual, double expected, double rel)` | A figure against the harness's own, to a relative tolerance (and an absolute floor for a figure that is nothing). |
| 87 | 5 | `static void quietly(Runnable r)` |  |
| 94 | 1 | `static void step(Game g, int months)` | One press of the clock, as the player's button makes it, quietly. |
| 96 | 1 | `static BuildingsStacks stack(Game g, String template)` |  |
| 98 | 9 | `static BuildingsTemplate template(Game g, String name)` |  |
| 113 | 1 | `static List<String> choiceOf(Game g, BuildingsTemplate t)` | What the city chose for one template: [the fitted part's recipe id, the unfitted part's], or null when it chose nothing for it (both parts run the default). |
| 116 | 9 | `static List<String> savedChoice(String json, BuildingsTemplate t)` | What a save file holds for one template's recipe choice, or null when it holds none. |
| 126 | 1 | `static double cityPrice(Game g, Good good)` |  |
| 128 | 24 | `public static void main(String[] args) throws Exception` |  |

### helpers (lines 153-314)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 3 | `static String differs(BuildingsTemplate t, Recipe r)` | Why a template's live figures are not a recipe's (every figure, to the bit), or null when they are. |
| 161 | 4 | `static String differs(BuildingsTemplate t, Recipe r, double diplomaShare)` | The same comparison for a template with calendar qualifications. |
| 166 | 13 | `private static String differs(BuildingsTemplate t, Recipe r, ToIntFunction<JobType> jobs)` |  |
| 180 | 1 | `static boolean runs(BuildingsTemplate t, Recipe r)` |  |
| 183 | 16 | `static String notMixWithChanges(Game g, BuildingsTemplate t, Recipe fitted, long nf, Recipe unfitted, long nu)` | R2d: the original process-mix law, with every independent equipment undo composed on it. |
| 201 | 3 | `static Recipe composedChoice(Game g, BuildingsTemplate t, Recipe base, Recipes.Prices prices)` | The process id with its independently chosen recipe undos, as saved by the driver. |
| 207 | 3 | `static String differs(BuildingsTemplate a, BuildingsTemplate b)` | Two templates' live figures alike, to the bit: the first difference, or null. |
| 215 | 10 | `static Recipe like(Recipe base, String id, String since, String needs, double makesTimes, double usesTimes, int noDiploma, int ...` | A recipe like `base`, not the default, with the changes asked for: makes and uses times a factor, the posts of NO_DIPLOMA, the draw and what it makes itself (a negative figure leaves it as the base's). |
| 227 | 11 | `static Recipe plus(Recipe base, Good made, double madeUnits, Good used, double usedUnits)` | `base` with one good more made and one more used: goods a bakery's sector does not declare in its constructor (same id, since and piece as the base's). |
| 240 | 5 | `static Map<String, String> declared(Game g)` | What every sector declares, by key: the goods it makes and the goods it uses, in the order declared. |
| 247 | 5 | `static Recipes.Prices frozen(Recipes.Prices p)` | The prices of a moment held still: a Prices whose goods are what they were when this was called (the city's read live, a market moved later would move them). |
| 254 | 5 | `static double outputValue(Recipe r, Recipes.Prices p)` | What the recipe's output is worth at these prices: its makes alone (the harness sizes a fixture with it). |
| 261 | 4 | `static double zeroOf(DoubleUnaryOperator affine)` | The x at which an affine function of it is nothing, from its values at 0 and at 1. |
| 267 | 4 | `static double lead(Recipe a, Recipe b, Recipes.Prices p, Good good, double price)` | What a recipe is worth over another at these prices with one good's price put at `price`: the model's own value() twice. |
| 273 | 6 | `static Game town(String label, boolean unfitted)` | A town on the goods' literals with its sectors held, founded the 1900 way (every piece unfitted) or the default way. |
| 280 | 5 | `static GameFiles.Result save10(Game g, String name)` |  |
| 286 | 8 | `static Game load10(Game from)` |  |
| 295 | 1 | `static int year(Game g)` |  |
| 298 | 1 | `static int jan(int year)` | The game month of a calendar year's January: the month Recipes and EquipmentFit ask by since R2 (a year since is known from it). |
| 301 | 13 | `static List<BuildingsTemplate> parse(String json, String[] said)` | A catalogue reading, with what it reported. |

### 1. the catalog reads recipes (lines 315-463)

| line | len | member | says |
|---:|---:|---|---|
| 363 | 91 | `static void sectionOne()` |  |
| 455 | 8 | `static boolean throwsOnSet(BuildingsTemplate t, List<Recipe> list)` |  |

### 2. a city founded the default way chooses nothing (lines 464-504)

| line | len | member | says |
|---:|---:|---|---|
| 466 | 38 | `static void sectionTwo() throws Exception` |  |

### 3. a city founded the 1900 way runs the best recipe at its prices (lines 505-666)

| line | len | member | says |
|---:|---:|---|---|
| 507 | 118 | `static void sectionThree()` |  |
| 627 | 39 | `static void datedPayrollChoice(Game g, BuildingsTemplate bakery, Recipe base)` | Dated payroll moves the break-even when the two recipes need different crews. |

### 4. known and runnable (lines 667-761)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 92 | `static void sectionFour()` |  |

### 5. the mix (lines 762-873)

| line | len | member | says |
|---:|---:|---|---|
| 765 | 27 | `static String notMix(BuildingsTemplate t, Recipe a, int na, Recipe b, int nb, double diplomaShare)` | Whether a template's live figures are the mean of two recipes weighted na and nb, the posts and the draw rounded; the first thing that is not, or null. |
| 793 | 80 | `static void sectionFive()` |  |

### 6. the fit's gain for a recipe piece (lines 874-1000)

| line | len | member | says |
|---:|---:|---|---|
| 876 | 112 | `static void sectionSix()` |  |
| 989 | 5 | `private static long[] driveCrew(Game g, BuildingsStacks fleet, long unfitted)` |  |
| 995 | 5 | `private static double payrollSaved(long[] before, long[] after, double[] wages)` |  |

### 7. save and load (lines 1001-1084)

| line | len | member | says |
|---:|---:|---|---|
| 1003 | 81 | `static void sectionSeven() throws Exception` |  |

### 8. a Game that played a 1900 town, then founded the default way (lines 1085-1116)

| line | len | member | says |
|---:|---:|---|---|
| 1087 | 29 | `static void sectionEight()` |  |

### 9. the shipped rows (lines 1117-1361)

| line | len | member | says |
|---:|---:|---|---|
| 1120 | 10 | `static void stand(Game g, BuildingsTemplate t, int n, int[] direct)` | Stands at least n of the template in the town: bought without construction where the ground has room for it, else put on the books; each order that took the second way adds one to direct[0]. |
| 1132 | 4 | `static double score(Recipe r, Recipes.Prices p)` | A recipe's value for a ranking: not a number is the worst there is, as Recipes.best() reads it. |
| 1141 | 10 | `static String notBest(BuildingsTemplate t, Recipe run, boolean fitted, int month, Recipes.Prices p)` | Why a part does not run the best recipe it can, by the model's own value(), or null when it does: it cannot run it (the default is run where the part can run none), or another it can run is worth more at these prices. |
| 1152 | 209 | `static void sectionNine() throws Exception` |  |

