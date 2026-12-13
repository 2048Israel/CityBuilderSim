# Recipe.java - 259 lines · 33 methods · 2 constants · model

`ham/citybuildersim/Recipe.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> A way a building runs: what it uses, what it makes, who it needs and what it draws, and when it is known and what piece of equipment it needs.
> Immutable; read from buildings.json's "recipes" (BuildingCatalog.readRecipes()) and held by the template (BuildingsTemplate.getRecipes()).
> 
> WHY (R1c, 2026-11-05; docs/studies/research-design.md 2.1). Before R1c a building had one way to run, its template's top-level figures, and a
> second way of making the same thing (coke in by-product ovens instead of beehive ovens, a farm on a tractor instead of on horses) had nowhere to
> live but a second template, which is a different building with a different id and a different price, and a save keyed by it. A recipe is a
> way the SAME building runs: "a building can know several; each month it runs the best one it knows at the city's own prices (Recipes), and
> switching costs nothing". The top-level makes, uses and jobs stay as the default recipe, so that "a building with everything known runs exactly
> today's buildings.json figures" (research-design 9) and no template without a list is touched.
> 
> A Recipe always holds all seven figures. The ones the file does not state are the template's top level, filled in when the recipe is read
> (the catalogue), so that nothing downstream asks where a figure comes from. The figures are the template's own, in the template's own units:
> makes and uses in units of a good a month at nameplate, jobs in posts by JobType, electricity and gen in kW, water in units, consumables in
> thousands of the world's money (at the founding's price level once the template is priced, as the top level's are).
> 
> "since" is a year (a whole number, as text or digits) or a catalogue code; a year is known from its January, a code from its entry's month in
> research.json (R2: ResearchCatalog.knownFrom(), the one reading Equipment and BuildingsTemplate share), and a code that is not in the
> catalogue never. needsEquipment is the id of a piece of equipment on the SAME template, or null for none;
> which part of a stack of buildings may run the recipe (the fitted or the unfitted) follows from it (Recipes).

**Uses:** [Good](Good.md) (17), [JobType](JobType.md) (13), [Equipment](Equipment.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [ResearchCatalog](ResearchCatalog.md) (1), [Research](Research.md) (1), [JobQualifications](JobQualifications.md) (1)

**Used by (24):** [BuildingCatalog](BuildingCatalog.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [ChainView](ChainView.md), [DiscoveryCheck](DiscoveryCheck.md), [EquipmentFit](EquipmentFit.md), [FreightView](FreightView.md), [Game](Game.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [LabourCheck](LabourCheck.md), [LicenceFees](LicenceFees.md), [LicenceFeesCheck](LicenceFeesCheck.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [ResearchCheck](ResearchCheck.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [Sector](Sector.md), [WaterPowerCheck](WaterPowerCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `Recipe.DEFAULT_ID` | `"default"` | The id of the recipe a template with no list has: its top level. |
| 34 | `Recipe.DEFAULT_SINCE` | `"1900"` | The year a template's own top level is known from: the start (Equipment's "1900"). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private final String id` |  |
| 37 | `private final String name` |  |
| 38 | `private final String since` |  |
| 39 | `private final boolean year` |  |
| 40 | `private final int knownFrom` |  |
| 41 | `private final String needsEquipment` |  |
| 42 | `private final boolean isDefault` |  |
| 43 | `private final Map<Good, Double> makes` |  |
| 44 | `private final Map<Good, Double> uses` |  |
| 45 | `private final int[] jobs` |  |
| 46 | `private final int diplomaTransfer` |  |
| 47 | `private final long[] fleetJobs` |  |
| 48 | `private final long fleetSize` |  |
| 50 | `private final double diplomaPosts` | A homogeneous opening crew retains its diploma requirement before whole-post rounding. |
| 51 | `private final int electricity` |  |
| 52 | `private final double gen` |  |
| 53 | `private final double water` |  |
| 54 | `private final double consumables` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 28 | 232 | **type** `public final class Recipe` | A way a building runs: what it uses, what it makes, who it needs and what it draws, and when it is known and what piece of equipment it needs. |
| 71 | 4 | `public Recipe(String id, String name, String since, String needsEquipment, boolean isDefault, Map<Good, Double> makes, Map<Good...` |  |
| 76 | 5 | `Recipe(String id, String name, String since, String needsEquipment, boolean isDefault, Map<Good, Double> makes, Map<Good, Doubl...` |  |
| 82 | 6 | `Recipe(String id, String name, String since, String needsEquipment, boolean isDefault, Map<Good, Double> makes, Map<Good, Doubl...` |  |
| 89 | 34 | `private Recipe(String id, String name, String since, String needsEquipment, boolean isDefault, Map<Good, Double> makes, Map<Goo...` |  |
| 124 | 13 | `private static Map<Good, Double> copyOf(String id, String what, Map<Good, Double> units)` |  |
| 142 | 3 | `public static Recipe topLevelOf(BuildingsTemplate t)` | A template's top level as a recipe: id {@link #DEFAULT_ID}, since {@link #DEFAULT_SINCE}, needing nothing, every figure the template's own now. |
| 147 | 6 | `public static Recipe topLevelOf(BuildingsTemplate t, String id, String name, String since, String needsEquipment)` | A template's top level as a recipe of this id, name, since and needsEquipment, flagged as the default. |
| 155 | 4 | `Recipe withConsumablesTimes(double factor)` | The same recipe with its consumables times a factor: BuildingsTemplate.pricedAtFoundingLevel() prices a recipe's as it prices the top level's. |
| 161 | 4 | `Recipe withName(String label)` | The same immutable figures with a human name for a composed historical way. |
| 167 | 1 | `public String getId()` | The recipe's permanent key on its template. |
| 170 | 1 | `public String getName()` | What the screens call it. |
| 173 | 1 | `public String getSince()` | The year it is known from, as text, or the catalogue code that says (research.json). |
| 176 | 1 | `public boolean isYear()` | Whether "since" is a year (it parses as a whole number) and not a catalogue code. |
| 179 | 1 | `public int knownFrom()` | The game month it is known from: a year's January, a code's entry's month (ResearchCatalog.knownFrom()); Integer.MAX_VALUE for a code not in the catalogue. |
| 182 | 3 | `public boolean knownAt(int gameMonth)` | Whether it is known at a game month (month 1 = January 1900): from the month it is known from on. |
| 191 | 3 | `public boolean knownAt(int gameMonth, Research found)` | Whether it is known at a game month in a city whose research may have found it first (R3): from history's month, or from the month the city found its code, whichever is first (Research.foundMonth()). |
| 196 | 3 | `public boolean knownIn(int calendarYear)` | Whether it is known by a calendar year's January: knownAt() of that month (Equipment.januaryOf()), so that a screen that asks by the year agrees with the model that asks by the month. |
| 201 | 1 | `public String getNeedsEquipment()` | The id of the piece of equipment on the template it needs, or null for a recipe that needs none. |
| 204 | 1 | `public boolean isDefault()` | Whether this is the template's top level: today's way, which the figures of the template's buildings are when nothing else is chosen. |
| 207 | 1 | `public Map<Good, Double> makes()` | Units of each good it makes a month at nameplate; unmodifiable, only the goods it makes. |
| 210 | 1 | `public Map<Good, Double> uses()` | Units of each good it uses a month at nameplate; unmodifiable, only the goods it uses. |
| 213 | 1 | `public int getJobs(JobType type)` | Posts of a job type. |
| 216 | 1 | `int physicalJobs(JobType type)` | The process crew used for physical rounding, before changing qualifications. |
| 218 | 3 | `double unroundedDiplomaPosts()` |  |
| 223 | 8 | `long openingJobs(JobType type, long count)` | The total for identical new units of this recipe, preserving their physical crew and higher bands. |
| 233 | 1 | `boolean hasFleetJobs()` | A mixed fleet retains its whole crew alongside the rounded one-building figures. |
| 235 | 3 | `long fleetJobs(JobType type, long quantity)` |  |
| 239 | 3 | `double averageJobs(JobType type)` |  |
| 244 | 1 | `public int getElectricity()` | kW it draws, its whole draw (the template's electricity), of which what it makes itself (getGen()) it does not buy. |
| 247 | 1 | `public double getGen()` | kW it makes itself. |
| 250 | 1 | `public double getWater()` | Water units it draws. |
| 253 | 1 | `public double getConsumables()` | Its consumables a month at nameplate, thousands of the world's money. |
| 256 | 3 | `public String toString()` |  |

