# HousingViewCheck.java - 1,147 lines · 42 methods · 2 constants · harnesses

`ham/citybuildersim/HousingViewCheck.java` - generated 2026-12-07 by CodeMap; line numbers are as of that run.

> The Real Estate page's homes as figures and as a picture (REU1): HousingView's every figure against the getter it reads, and
> HousingPicture's boxes to scale and its words against those figures, each on a city built to cause the condition.
> 
> WHY. HousingView sums the model's getters and HousingPicture lays the sums out; neither holds a formula of its own, so the ways
> they go wrong are a figure read from the wrong place, a form's homes that do not add up, a bar not drawn to the one scale, a
> pictogram or a box for each home (a hundred thousand of them in a big city), a parking pool that does not reconcile
> (S = I + L + V), a figure that changes when the same city is saved and loaded, and a word that does not say the figure beside
> it. Jerus asked for Industry-style "pictograms and stuff" (2026-11-20, study RES1, star 4): aggregate, proportional,
> labelled with their counts.
> 
> What this has to prove (docs/queue/REU1.md; every fixture CAUSES its condition before the view is read):
>  1. an empty city draws nothing: no form, no box, mark or word, a height of nothing, and every count in the strip reads 0;
>  2. in a mixed city every form's classes add to its homes and to the buildings' doors, the forms add to the inventory's and the
>     building manager's homes, each class's four owners' titles, lived-in homes and listings are the inventory's own, and reading
>     the page changes nothing (the mixed city, and the played village of HomeMarketCheck.costCity beside it);
>  3. the market's figures per class are HousingMarket's and HomeMarket's rows, the owners' charge is HomeMarket.charge(), who
>     the month left out is HousingMarket's result and the books are the landlords' statement;
>  4. the picture is to scale: every part's box is its homes times the one scale, the parts of a form add to its homes, what is
>     listed lies inside its part, what is on site follows them, the widest bar fills the room, the legend adds to the city, and
>     a form is ONE mark, never a mark or a box for each home;
>  5. a city of four times the buildings of the same forms draws the same marks and boxes at a smaller scale;
>  6. a parking shortage: S = I + L + V in every pool and in the view's sums, the cars with no bay are counted, the bays' boxes
>     are to their own scale and the parking cell's rows read the pools;
>  7. homes listed for sale: the rows are Real Estate's ordinary lots, its exits and the cohorts, each row's ask and age a model
>     row's, and they are the inventory's listings but for a household's own (no step of the model makes one: the fixture does,
>     hatched in the owners' parts and counted in the cell, with no row, having no ask or age); they add no door, the page
>     writes the first rows and sums the rest, and the legend's hatching and the For sale cell count the homes listed once;
>  8. a form its households own whole: Real Estate holds none of it, its common account is whole and its due is the owners', the
>     month's budget is conserved between the owners' part and Real Estate's, and the account's due is what commonDue() says;
>  9. a city saved and loaded reads as the city that saved, but for the three things that are live;
> 10. the words: the strip's rows and the table's lines carry the view's figures as HousingPicture writes them.

**Uses:** [HousingPicture](HousingPicture.md) (188), [HousingView](HousingView.md) (87), [Game](Game.md) (39), [HomeMarket](HomeMarket.md) (33), [HousingInventory](HousingInventory.md) (21), [IndustryPicture](IndustryPicture.md) (21), [ParkingCheck](ParkingCheck.md) (12), [HomeMarketCheck](HomeMarketCheck.md) (10), [Parking](Parking.md) (6), [HousingForms](HousingForms.md) (4), [HousingMarket](HousingMarket.md) (4), [HousingChoice](HousingChoice.md) (3), [BuildingManager](BuildingManager.md) (3), [HouseholdBalance](HouseholdBalance.md) (2), [GameFiles](GameFiles.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [Sector](Sector.md) (1), [Statement](Statement.md) (1), [RefineryView](RefineryView.md) (1)

## Sections

| line | section |
|---:|---|
| 158 | the cities |
| 313 | helpers over the picture |
| 332 | 1 |
| 366 | 2 |
| 460 | 3 |
| 548 | 4 |
| 653 | 5 |
| 680 | 6 |
| 771 | 7 |
| 949 | 8 |
| 1018 | 9 |
| 1086 | 10 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 63 | `HousingViewCheck.WIDTH` | `1480` | The width every picture here is laid out at (the pane's own, wide enough that nothing is clamped). |
| 66 | `HousingViewCheck.BASE` | `10, SCALE_UP = 4` | Structures of every form in the base mixed city, and the factor the larger one has (section 5). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `static int fails` |  |
| 60 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 1091 | **type** `public class HousingViewCheck` | The Real Estate page's homes as figures and as a picture (REU1): HousingView's every figure against the getter it reads, and HousingPicture's boxes to scale and its words against those figures, each on a city built to... |
| 68 | 5 | `static void check(String label, boolean ok)` |  |
| 75 | 3 | `static void expect(String label, String firstBad)` | Fails with the first offender's words, or passes when there is none. |
| 79 | 3 | `static void same(String label, double got, double want)` |  |
| 83 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 88 | 1 | `static boolean near(double a, double b)` | Two counts of homes, bays or households that are one count (HousingView's own dust). |
| 91 | 1 | `static boolean rel(double a, double b)` | Two pixel widths that are one width. |
| 93 | 3 | `static void section(String title)` |  |
| 97 | 51 | `public static void main(String[] args)` |  |
| 149 | 3 | `static void run(Runnable section)` |  |
| 153 | 4 | `static void thrown(String what, RuntimeException e)` |  |

### the cities (lines 158-312)

| line | len | member | says |
|---:|---:|---|---|
| 160 | 1 | `static HousingInventory inv(Game g)` |  |
| 162 | 1 | `static HousingChoice.Demand planner(int k)` |  |
| 165 | 12 | `static Game emptyCity()` | A founded game on a scratch folder with every housing form taken down: no home stands and none is on site. |
| 185 | 39 | `static Game mixed(String label, int k, boolean unsold)` | Every housing form standing, base x k structures of each, priced and pooled (HomeMarketCheck.homeCity), one month played so that the landlords have a statement and the market has traded, the demand planner x k struck ... |
| 229 | 14 | `static Game traded(String label)` | The played village of HomeMarketCheck.costCity (RES-HO1: households buying for four months, rents and bills, estates', leavers', defaults' and spare homes' cohorts of two classes at ages), listed at the quotes and its... |
| 245 | 42 | `static void putUp(Game g)` | Real Estate's exits and the cohorts of every kind, listed, in forms and classes of their own. |
| 289 | 8 | `static Game parkingShort()` | RES4's shortage: four C08 and no other housing, the migrants come, every household motorised, four months. |
| 299 | 13 | `static Game twin(Game g, String why)` | The city saved to slot 10 of its own scratch folder and loaded into a new game, quietly. |

### helpers over the picture (lines 313-331)

| line | len | member | says |
|---:|---:|---|---|
| 315 | 5 | `static Map<String, Place> placesOf(IndustryPicture.Picture p)` |  |
| 321 | 5 | `static String figure(List<IndustryPicture.Cell> cells, String cell, String label)` |  |
| 327 | 4 | `static Form formOf(View v, int recipe)` |  |

### 1 (lines 332-365)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 31 | `static void empty()` |  |

### 2 (lines 366-459)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 4 | `static String stateOf(Game g)` | What the page reads, in the saved forms of the four models it reads: the home market, the parking, the housing market and the titles. |
| 375 | 13 | `static void pure(Game g, String which)` | Reading the page changes nothing (HousingView and HousingPicture are pure), and reads the same twice. |
| 389 | 70 | `static void counts(Game g, boolean fixture)` |  |

### 3 (lines 460-547)

| line | len | member | says |
|---:|---:|---|---|
| 462 | 59 | `static void market(Game g, boolean played)` |  |
| 523 | 24 | `static void books(Game g, View v, String which)` | The landlords' books in the view are their statement and sector getters, as a city's month left them. |

### 4 (lines 548-652)

| line | len | member | says |
|---:|---:|---|---|
| 550 | 102 | `static void toScale(Game g)` |  |

### 5 (lines 653-679)

| line | len | member | says |
|---:|---:|---|---|
| 655 | 24 | `static void scaling(Game small)` |  |

### 6 (lines 680-770)

| line | len | member | says |
|---:|---:|---|---|
| 682 | 10 | `static void parking(Game mixed, Game played)` |  |
| 694 | 76 | `static void pools(Game g, String which, boolean shortage)` | The parking's pools and the picture's bays and cell for them in one city, `short` when its cars are known to be left with no bay. |

### 7 (lines 771-948)

| line | len | member | says |
|---:|---:|---|---|
| 773 | 8 | `static String sellerWords(HomeMarket.Kind k)` |  |
| 782 | 3 | `static String rowKey(String seller, int recipe, String dwelling, double ask, int age)` |  |
| 786 | 48 | `static void listings(Game g)` |  |
| 836 | 13 | `static void listedOnePage(View v, String which)` | The homes listed are one figure on the page: the legend's hatching and the For sale cell count the same homes. |
| 850 | 1 | `static void listingRows(Game g, String which)` |  |
| 853 | 95 | `static void listingRows(Game g, View v, String which)` | The listings of any city against the model's exits and cohorts, the picture's doors and the inventory's own listings. |

### 8 (lines 949-1017)

| line | len | member | says |
|---:|---:|---|---|
| 951 | 66 | `static void owned()` |  |

### 9 (lines 1018-1085)

| line | len | member | says |
|---:|---:|---|---|
| 1021 | 31 | `static void diff(String path, Object a, Object b, List<String> out)` | Every place two figure trees differ by more than a rounding, as a path and the two figures. |
| 1054 | 3 | `static boolean live(String path)` | What a loaded city may read differently: its bills (the month's, live), the common accounts' due as struck now, and the landlords' months of work on site. |
| 1058 | 27 | `static void reload(String which, Game g)` |  |

### 10 (lines 1086-1147)

| line | len | member | says |
|---:|---:|---|---|
| 1088 | 59 | `static void words(Game g)` |  |

