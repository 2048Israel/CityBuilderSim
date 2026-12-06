# RES5Check.java - 764 lines · 34 methods · 0 constants · harnesses

`ham/citybuildersim/RES5Check.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing,
> and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a title, money or a price.
> 
> WHY: HO1 stopped Real Estate demolishing homes for money, and then nothing took the place of the exit: the ordinary and
> distressed rules refused ("its homes are held, not demolished for money") and the homes were held with their bills, listed
> to nobody. The sellers who must sell asked 80% of the quote at the least, and an ask tied to the quote rose with it.
> 
> What this has to prove (docs/queue/RES5.md, "Caused acceptance"; spec-real-estate 6.2):
>  1. an ordinary exit lists Real Estate's homes standing: structure, land, material and money stay where they were;
>  2. a distressed exit the same, its intent kept;
>  3. an unsold row's ask falls a markdown a month with no inflow and no trade, and a rise in the quote does not lift it;
>  4. a fresh, dearer inflow lifts a class's mean ask by composition only: the older row keeps falling, the markdown is its own flow;
>  5. a seller's ask at the tick still sells nothing a buyer cannot fund: the homes are held, the row kept;
>  6. a class Real Estate is selling lists its exit and no ordinary lot beside it: no home in two listings;
>  7. tenants buy their own homes or refuse and stay tenants; a vacant home sold is lived in by its buyer;
>  8. an exit sells under the lender's value to a household, and Real Estate buys no seller's lot in a class it is selling;
>  9. a short sale: Real Estate's spare cash pays the gap, or the sale is refused; no insurance claim, no bank loss;
> 10. a partial sale leaves the row and its ask; the last sale ends the row;
> 11. a city saved mid-marketing and loaded asks and closes the next month as the city that saved;
> 12. a redenomination scales the asks and the tick together;
> 13. bounded rows: months of exits make no more rows than classes x intents x bands, and a thousand times the homes no more.

**Uses:** [HomeMarket](HomeMarket.md) (158), [HomeMarketCheck](HomeMarketCheck.md) (76), [Game](Game.md) (28), [HousingInventory](HousingInventory.md) (25), [BuildingsTemplate](BuildingsTemplate.md) (10), [Household](Household.md) (10), [BusinessInvestment](BusinessInvestment.md) (7), [HousingRecipe](HousingRecipe.md) (3), [ParkingCheck](ParkingCheck.md) (3), [HousingForms](HousingForms.md) (2), [MoneyAudit](MoneyAudit.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [EconomyManager](EconomyManager.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [RealEstate](RealEstate.md) (1)

## Sections

| line | section |
|---:|---|
| 90 | fixtures |
| 151 | 1, 2: the exits |
| 235 | 3, 4: the asks |
| 364 | 5 to 10: the closings |
| 665 | 11 to 13: the save, the money, the rows |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `static int fails` |  |
| 37 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 731 | **type** `public class RES5Check` | Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing, and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a ti... |
| 39 | 5 | `static void check(String label, boolean ok)` |  |
| 45 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 49 | 4 | `static void section(String title)` |  |
| 54 | 35 | `public static void main(String[] args)` |  |

### fixtures (lines 90-150)

| line | len | member | says |
|---:|---:|---|---|
| 93 | 11 | `static double[] titles(Game g)` | Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). |
| 106 | 6 | **type** `record Physical(long homes, long stack, double land, double metal, double[] pools)` | What stands and where the money is: structures, land Real Estate uses, the city's old steel, and every money pool. |
| 107 | 4 | `static Physical of(Game g, BuildingsTemplate t)` _(in RES5Check.Physical)_ |  |
| 114 | 8 | `static Game city(String label)` | Every housing form standing, 40 structures each, all Real Estate's and nearly all vacant, its till full, the quotes struck; nobody buying. |
| 124 | 1 | `static HousingInventory.Stock freehold(Game g)` | A freehold class with twenty vacant homes or more (no common account), and its structure. |
| 126 | 1 | `static BuildingsTemplate templateOf(Game g, Key key)` |  |
| 128 | 4 | `static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int band)` |  |
| 133 | 5 | `static List<HomeMarket.Listing> lotsOf(List<HomeMarket.Listing> ls, Key key)` |  |
| 139 | 4 | `static HomeMarket.Listing exitLot(List<HomeMarket.Listing> ls, Key key, boolean occupied)` |  |
| 145 | 5 | `static void setExitAsks(HomeMarket hm, double ask)` | Sets every exit row's ask, as a save would hold it. |

### 1, 2: the exits (lines 151-234)

| line | len | member | says |
|---:|---:|---|---|
| 153 | 52 | `static void ordinaryExit()` |  |
| 206 | 28 | `static void distressedExit()` |  |

### 3, 4: the asks (lines 235-363)

| line | len | member | says |
|---:|---:|---|---|
| 237 | 49 | `static void declining()` |  |
| 288 | 38 | `static void cohortsDecline()` | ...and a seller who must sell (an estate's homes, as the month takes them in) the same: its own ask, marked down, not the quote's. |
| 327 | 4 | `static HomeMarket.Cohort estateOf(HomeMarket hm, Key key)` |  |
| 332 | 31 | `static void inflow()` |  |

### 5 to 10: the closings (lines 364-664)

| line | len | member | says |
|---:|---:|---|---|
| 366 | 37 | `static void unfunded()` |  |
| 404 | 4 | `static double countOf(Game g, Key key)` |  |
| 409 | 30 | `static void noDuplicate()` |  |
| 440 | 40 | `static void tenants()` |  |
| 486 | 9 | `static void letQuote()` | An exit's let homes are offered to their own tenants alone: not the class's supply, so a class all let and all up for sale keeps its twin's quote, month by month; its vacant homes are the market's, and a class all emp... |
| 500 | 26 | `static void tenantAsk()` | ...and a tenant's ask of its own exit home is not the class's demand either (counted, the tenants buying theirs, a thousand a month in a class of 100,000, would hold the pressure at +1 and lift the quote 4% a month); ... |
| 528 | 22 | `static double[] twinQuotes(String label, boolean let)` | Two twin cities, a freehold class all let (or all empty), the first putting all of it up; six months of the market: {its quote, the twin's, the first's vacant homes listed, the twin's listed}. |
| 551 | 46 | `static void noSelfBid()` |  |
| 598 | 38 | `static void shortSale()` |  |
| 637 | 27 | `static void partialAndLast()` |  |

### 11 to 13: the save, the money, the rows (lines 665-764)

| line | len | member | says |
|---:|---:|---|---|
| 667 | 22 | `static void reload()` |  |
| 691 | 21 | `static void unbuilt()` | A form Real Estate never built: none held, none put up, and the planner's questions of it answer without a fault (the played city, 12-06: the inventory refuses a class it does not know). |
| 713 | 6 | `static List<String> rows(HomeMarket hm)` |  |
| 720 | 15 | `static void redenomination()` |  |
| 736 | 28 | `static void bounded()` |  |

