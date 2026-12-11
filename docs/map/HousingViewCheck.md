# HousingViewCheck.java - 1,538 lines · 54 methods · 2 constants · harnesses

`ham/citybuildersim/HousingViewCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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
> 10. the words: the strip's rows and the table's lines carry the view's figures as HousingPicture writes them;
> 11. (HO5) who owns their home is the cells': HousingView.owning() against HouseholdBalance's cells and the inventory's titles, on the
>     played village and on the trading one (HomeMarketCheck's village of section 45 in a month its established retire);
> 12. (HO5) the home market as the people meet it: the mean price, the month's sales, what stands listed, pay and mortgage rates, and
>     the stage traders' flows with HO2's laws (bought + kept = seeking; the homes put up to trade = the homes bought);
> 13. (HO5) the bank's card and mortgage books against the Bank's own getters, the mortgage book reconciled to what the owners and the
>     cohorts owe, and a defaulted home sold. Reading the homes changes nothing, and a saved and loaded city reads the same.

**Uses:** [HousingPicture](HousingPicture.md) (188), [HousingView](HousingView.md) (136), [HomeMarket](HomeMarket.md) (59), [Game](Game.md) (53), [HomeMarketCheck](HomeMarketCheck.md) (25), [HousingInventory](HousingInventory.md) (24), [IndustryPicture](IndustryPicture.md) (21), [Household](Household.md) (13), [ParkingCheck](ParkingCheck.md) (12), [Parking](Parking.md) (6), [HouseholdBalance](HouseholdBalance.md) (4), [HousingForms](HousingForms.md) (4), [HousingMarket](HousingMarket.md) (4), [HousingChoice](HousingChoice.md) (3), [BuildingManager](BuildingManager.md) (3), [Bank](Bank.md) (2), [GameFiles](GameFiles.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [Sector](Sector.md) (1), [Statement](Statement.md) (1), [RefineryView](RefineryView.md) (1), [DebtStatistics](DebtStatistics.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [AshbourneMendsCheck](AshbourneMendsCheck.md) (1), [WorkingHousehold](WorkingHousehold.md) (1), [RetiredHousehold](RetiredHousehold.md) (1)

## Sections

| line | section |
|---:|---|
| 185 | the cities |
| 340 | helpers over the picture |
| 359 | 1 |
| 393 | 2 |
| 487 | 3 |
| 575 | 4 |
| 680 | 5 |
| 707 | 6 |
| 798 | 7 |
| 979 | 8 |
| 1048 | 9 |
| 1144 | 10 |
| 1206 | the trading city (HO5) |
| 1234 | 11 |
| 1330 | 12 |
| 1403 | 13 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 69 | `HousingViewCheck.WIDTH` | `1480` | The width every picture here is laid out at (the pane's own, wide enough that nothing is clamped). |
| 72 | `HousingViewCheck.BASE` | `10, SCALE_UP = 4` | Structures of every form in the base mixed city, and the factor the larger one has (section 5). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `static int fails` |  |
| 66 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 1476 | **type** `public class HousingViewCheck` | The Real Estate page's homes as figures and as a picture (REU1): HousingView's every figure against the getter it reads, and HousingPicture's boxes to scale and its words against those figures, each on a city built to... |
| 74 | 5 | `static void check(String label, boolean ok)` |  |
| 81 | 3 | `static void expect(String label, String firstBad)` | Fails with the first offender's words, or passes when there is none. |
| 85 | 3 | `static void same(String label, double got, double want)` |  |
| 89 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 94 | 1 | `static boolean near(double a, double b)` | Two counts of homes, bays or households that are one count (HousingView's own dust). |
| 97 | 1 | `static boolean rel(double a, double b)` | Two pixel widths that are one width. |
| 99 | 3 | `static void section(String title)` |  |
| 103 | 72 | `public static void main(String[] args)` |  |
| 176 | 3 | `static void run(Runnable section)` |  |
| 180 | 4 | `static void thrown(String what, RuntimeException e)` |  |

### the cities (lines 185-339)

| line | len | member | says |
|---:|---:|---|---|
| 187 | 1 | `static HousingInventory inv(Game g)` |  |
| 189 | 1 | `static HousingChoice.Demand planner(int k)` |  |
| 192 | 12 | `static Game emptyCity()` | A founded game on a scratch folder with every housing form taken down: no home stands and none is on site. |
| 212 | 39 | `static Game mixed(String label, int k, boolean unsold)` | Every housing form standing, base x k structures of each, priced and pooled (HomeMarketCheck.homeCity), one month played so that the landlords have a statement and the market has traded, the demand planner x k struck ... |
| 256 | 14 | `static Game traded(String label)` | The played village of HomeMarketCheck.costCity (RES-HO1: households buying for four months, rents and bills, estates', leavers', defaults' and spare homes' cohorts of two classes at ages), listed at the quotes and its... |
| 272 | 42 | `static void putUp(Game g)` | Real Estate's exits and the cohorts of every kind, listed, in forms and classes of their own. |
| 316 | 8 | `static Game parkingShort()` | RES4's shortage: four C08 and no other housing, the migrants come, every household motorised, four months. |
| 326 | 13 | `static Game twin(Game g, String why)` | The city saved to slot 10 of its own scratch folder and loaded into a new game, quietly. |

### helpers over the picture (lines 340-358)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 5 | `static Map<String, Place> placesOf(IndustryPicture.Picture p)` |  |
| 348 | 5 | `static String figure(List<IndustryPicture.Cell> cells, String cell, String label)` |  |
| 354 | 4 | `static Form formOf(View v, int recipe)` |  |

### 1 (lines 359-392)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 31 | `static void empty()` |  |

### 2 (lines 393-486)

| line | len | member | says |
|---:|---:|---|---|
| 396 | 4 | `static String stateOf(Game g)` | What the page reads, in the saved forms of the four models it reads: the home market, the parking, the housing market and the titles. |
| 402 | 13 | `static void pure(Game g, String which)` | Reading the page changes nothing (HousingView and HousingPicture are pure), and reads the same twice. |
| 416 | 70 | `static void counts(Game g, boolean fixture)` |  |

### 3 (lines 487-574)

| line | len | member | says |
|---:|---:|---|---|
| 489 | 59 | `static void market(Game g, boolean played)` |  |
| 550 | 24 | `static void books(Game g, View v, String which)` | The landlords' books in the view are their statement and sector getters, as a city's month left them. |

### 4 (lines 575-679)

| line | len | member | says |
|---:|---:|---|---|
| 577 | 102 | `static void toScale(Game g)` |  |

### 5 (lines 680-706)

| line | len | member | says |
|---:|---:|---|---|
| 682 | 24 | `static void scaling(Game small)` |  |

### 6 (lines 707-797)

| line | len | member | says |
|---:|---:|---|---|
| 709 | 10 | `static void parking(Game mixed, Game played)` |  |
| 721 | 76 | `static void pools(Game g, String which, boolean shortage)` | The parking's pools and the picture's bays and cell for them in one city, `short` when its cars are known to be left with no bay. |

### 7 (lines 798-978)

| line | len | member | says |
|---:|---:|---|---|
| 800 | 9 | `static String sellerWords(HomeMarket.Kind k)` |  |
| 810 | 3 | `static String rowKey(String seller, int recipe, String dwelling, double ask, int age)` |  |
| 814 | 48 | `static void listings(Game g)` |  |
| 864 | 13 | `static void listedOnePage(View v, String which)` | The homes listed are one figure on the page: the legend's hatching and the For sale cell count the same homes. |
| 878 | 1 | `static void listingRows(Game g, String which)` |  |
| 881 | 97 | `static void listingRows(Game g, View v, String which)` | The listings of any city against the model's exits and cohorts, the picture's doors and the inventory's own listings. |

### 8 (lines 979-1047)

| line | len | member | says |
|---:|---:|---|---|
| 981 | 66 | `static void owned()` |  |

### 9 (lines 1048-1143)

| line | len | member | says |
|---:|---:|---|---|
| 1051 | 31 | `static void diff(String path, Object a, Object b, List<String> out)` | Every place two figure trees differ by more than a rounding, as a path and the two figures. |
| 1084 | 5 | `static boolean live(String path)` | What a loaded city may read differently: its bills (the month's, live), the common accounts' due as struck now, and the landlords' months of work on site. |
| 1090 | 1 | `static void reload(String which, Game g)` |  |
| 1092 | 29 | `static void reload(String which, Game g, boolean homes)` |  |
| 1123 | 20 | `static void reloadHomes(String which, HousingView.Homes before, HousingView.Homes after)` | HO5: who owns, the market and the bank's books of the city that saved and of the city that loaded it (the view they sit beside is compared above). |

### 10 (lines 1144-1205)

| line | len | member | says |
|---:|---:|---|---|
| 1146 | 59 | `static void words(Game g)` |  |

### the trading city (HO5) (lines 1206-1233)

| line | len | member | says |
|---:|---:|---|---|
| 1213 | 13 | `static Game trading(String label)` | HomeMarketCheck section 45's village (lifeVillage: buying on, owners in the cells' positions, none of its own trades for sale), loaded as tradingDown loads it, and the month its established retire played (setFlows, th... |
| 1228 | 5 | `static double soldHomes(HomeMarket hm)` | The homes the month's closings sold, by every seller (HomeMarket.closedHomes()). |

### 11 (lines 1234-1329)

| line | len | member | says |
|---:|---:|---|---|
| 1237 | 9 | `static void pureHomes(Game g, String which)` | Reading the households' homes changes nothing and reads the same twice (HousingView.homes() is pure). |
| 1248 | 81 | `static void owning(Game g, String which)` | Who owns, against the cells, the debt statistics' stages, the loans' balances and the inventory's titles. |

### 12 (lines 1330-1402)

| line | len | member | says |
|---:|---:|---|---|
| 1333 | 53 | `static void meeting(Game g, String which, boolean trades)` | The market as the people meet it, against HomeMarket's quotes, closings, flows and rates, and the households' pay. |
| 1388 | 14 | `static void noSale()` | A city that sold no home: months' supply is infinite, the mean sale price and the price over pay are none, with nothing priced. |

### 13 (lines 1403-1538)

| line | len | member | says |
|---:|---:|---|---|
| 1410 | 31 | `static void lostArrears(Game g, String which)` | What an owner was behind on when a disaster took the home stays owed: HomeMarket carries it to the lost key and the balance bills its cure, so the owners' arrears count it (REV-HO5 P3-1), as their loans count the lost... |
| 1443 | 25 | `static void creditFigures(Game g, String which)` | Every figure of the bank's books, against the getter it reads. |
| 1474 | 34 | `static void lending(Game g, String which, boolean causes)` | The bank's books, the figures against the getters and the mortgage book against what is owed on the homes (the owners' and the cohorts'). |
| 1513 | 25 | `static void defaultSold(Game g, String which)` | A defaulted home sold, at a size: the months of the fixtures sell a sliver of one (lending() asserts it), so one of the defaults' lots is sold through the market's own close to the richest cell that can pay, and the b... |

