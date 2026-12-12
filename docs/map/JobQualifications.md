# JobQualifications.java - 50 lines · 4 methods · 3 constants · model

`ham/citybuildersim/JobQualifications.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The share of modern diploma posts a historical crew requires when no equipment sets its qualifications.
> 
> WHY (SCH1): work that gained a schooling requirement without a change of equipment should follow
> the spread of high school. The undated recipe supplies the whole crew at every date.

**Uses:** [JobType](JobType.md) (3), [CityCalendar](CityCalendar.md) (2)

**Used by (8):** [BuildingsTemplate](BuildingsTemplate.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnit](NewUnit.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 12 | `JobQualifications.FIRST_YEAR` | `1910` | The first year of the adult high school attainment series. |
| 15 | `JobQualifications.MODERN_YEAR` | `2019` | The last observation sets the catalogue's diploma share. |
| 18 | `JobQualifications.ATTAINMENT` | `{ 13.5, 16.4, 19.1, 24.5, 34.3, 41.1, 55.2, 68.6, 77.6, 84.1, 87.1, 90.1 }` | US adults 25+ with at least a high school education, in percent (NCES Digest 2019, table 104.10). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 42 | **type** `final class JobQualifications` | The share of modern diploma posts a historical crew requires when no equipment sets its qualifications. |
| 22 | 1 | `private JobQualifications()` |  |
| 25 | 12 | `static double share(int month)` | Each January observation joined linearly by month, relative to 2019. |
| 39 | 3 | `static int transferred(int diplomas, double share)` | The posts to move from diploma to no diploma after rounding the dated diploma count. |
| 44 | 6 | `static int posts(JobType type, int jobs, int transfer)` | Other qualifications keep their recipe's counts. |

