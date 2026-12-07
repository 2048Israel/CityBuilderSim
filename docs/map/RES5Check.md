# RES5Check.java - 1,048 lines · 45 methods · 0 constants · harnesses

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
> The stranger review's (REV-RES5, on 786f08f2c), each through the search or the month as a player's city reaches it:
> 14. an exit's let homes of a class in several bands are several offers to its tenants: a fresh, dearer band hides no older, cheaper one;
> 15. what tenants ask of their exit homes and do not get when the homes run out is not the class's demand: its quote stays its twin's;
> 16. a fresh inflow a month or two after a markdown lifts no continuing row's ask: fresh homes keep a band of their own until first
>     marked down, and rows that meet take the lower ask, the cut booked as markdown;
> 17. a quote under the tick strikes no ask under it, and nothing closes under it.

**Uses:** [HomeMarket](HomeMarket.md) (231), [HomeMarketCheck](HomeMarketCheck.md) (103), [Game](Game.md) (35), [HousingInventory](HousingInventory.md) (33), [Household](Household.md) (18), [BuildingsTemplate](BuildingsTemplate.md) (13), [BusinessInvestment](BusinessInvestment.md) (7), [HousingRecipe](HousingRecipe.md) (3), [ParkingCheck](ParkingCheck.md) (3), [HousingForms](HousingForms.md) (2), [HomeLoan](HomeLoan.md) (2), [MoneyAudit](MoneyAudit.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [EconomyManager](EconomyManager.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [RealEstate](RealEstate.md) (1)

## Sections

| line | section |
|---:|---|
| 104 | fixtures |
| 165 | 1, 2: the exits |
| 249 | 3, 4: the asks |
| 378 | 5 to 10: the closings |
| 679 | 11 to 13: the save, the money, the rows |
| 779 | 14 to 17: the stranger review's (REV-RES5) |

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `static int fails` |  |
| 43 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 1009 | **type** `public class RES5Check` | Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing, and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a ti... |
| 45 | 5 | `static void check(String label, boolean ok)` |  |
| 51 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 55 | 4 | `static void section(String title)` |  |
| 60 | 43 | `public static void main(String[] args)` |  |

### fixtures (lines 104-164)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 11 | `static double[] titles(Game g)` | Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). |
| 120 | 6 | **type** `record Physical(long homes, long stack, double land, double metal, double[] pools)` | What stands and where the money is: structures, land Real Estate uses, the city's old steel, and every money pool. |
| 121 | 4 | `static Physical of(Game g, BuildingsTemplate t)` _(in RES5Check.Physical)_ |  |
| 128 | 8 | `static Game city(String label)` | Every housing form standing, 40 structures each, all Real Estate's and nearly all vacant, its till full, the quotes struck; nobody buying. |
| 138 | 1 | `static HousingInventory.Stock freehold(Game g)` | A freehold class with twenty vacant homes or more (no common account), and its structure. |
| 140 | 1 | `static BuildingsTemplate templateOf(Game g, Key key)` |  |
| 142 | 4 | `static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int band)` |  |
| 147 | 5 | `static List<HomeMarket.Listing> lotsOf(List<HomeMarket.Listing> ls, Key key)` |  |
| 153 | 4 | `static HomeMarket.Listing exitLot(List<HomeMarket.Listing> ls, Key key, boolean occupied)` |  |
| 159 | 5 | `static void setExitAsks(HomeMarket hm, double ask)` | Sets every exit row's ask, as a save would hold it. |

### 1, 2: the exits (lines 165-248)

| line | len | member | says |
|---:|---:|---|---|
| 167 | 52 | `static void ordinaryExit()` |  |
| 220 | 28 | `static void distressedExit()` |  |

### 3, 4: the asks (lines 249-377)

| line | len | member | says |
|---:|---:|---|---|
| 251 | 49 | `static void declining()` |  |
| 302 | 38 | `static void cohortsDecline()` | ...and a seller who must sell (an estate's homes, as the month takes them in) the same: its own ask, marked down, not the quote's. |
| 341 | 4 | `static HomeMarket.Cohort estateOf(HomeMarket hm, Key key)` |  |
| 346 | 31 | `static void inflow()` |  |

### 5 to 10: the closings (lines 378-678)

| line | len | member | says |
|---:|---:|---|---|
| 380 | 37 | `static void unfunded()` |  |
| 418 | 4 | `static double countOf(Game g, Key key)` |  |
| 423 | 30 | `static void noDuplicate()` |  |
| 454 | 40 | `static void tenants()` |  |
| 500 | 9 | `static void letQuote()` | An exit's let homes are offered to their own tenants alone: not the class's supply, so a class all let and all up for sale keeps its twin's quote, month by month; its vacant homes are the market's, and a class all emp... |
| 514 | 26 | `static void tenantAsk()` | ...and a tenant's ask of its own exit home is not the class's demand either (counted, the tenants buying theirs, a thousand a month in a class of 100,000, would hold the pressure at +1 and lift the quote 4% a month); ... |
| 542 | 22 | `static double[] twinQuotes(String label, boolean let)` | Two twin cities, a freehold class all let (or all empty), the first putting all of it up; six months of the market: {its quote, the twin's, the first's vacant homes listed, the twin's listed}. |
| 565 | 46 | `static void noSelfBid()` |  |
| 612 | 38 | `static void shortSale()` |  |
| 651 | 27 | `static void partialAndLast()` |  |

### 11 to 13: the save, the money, the rows (lines 679-778)

| line | len | member | says |
|---:|---:|---|---|
| 681 | 22 | `static void reload()` |  |
| 705 | 21 | `static void unbuilt()` | A form Real Estate never built: none held, none put up, and the planner's questions of it answer without a fault (the played city, 12-06: the inventory refuses a class it does not know). |
| 727 | 6 | `static List<String> rows(HomeMarket hm)` |  |
| 734 | 15 | `static void redenomination()` |  |
| 750 | 28 | `static void bounded()` |  |

### 14 to 17: the stranger review's (REV-RES5) (lines 779-1048)

| line | len | member | says |
|---:|---:|---|---|
| 782 | 5 | `static void setExitAsk(HomeMarket hm, Key key, double ask)` | Sets the ask of a class's exit rows only, as a save would hold it. |
| 789 | 3 | `static double leastDown(Game g, double price)` | The savings a household needs to put down the least it may on a home at this price, with the closing tax. |
| 794 | 5 | `static void allLet(Game g, Key key)` | A class every home of which is Real Estate's and let. |
| 805 | 38 | `static void tenantBands()` | A class's let homes put up in two bands, an older one marked down and a fresh one at the quote, are two offers to its tenants, its tenants spread over them as the homes are: those who can pay only the older one's ask ... |
| 849 | 36 | `static void tenantsLeft()` | Tenants who ask more of their exit homes than there are: what they are left wanting is not the class's demand (its let homes for sale are not its supply, list()), so the month's quote is its twin's, whose tenants aske... |
| 887 | 9 | `static double[] oldest(HomeMarket hm, Key key, HomeMarket.Kind kind)` | The row of a class's exits, or its cohorts of a kind, that has stood longest (rows that meet keep the older months). |
| 898 | 5 | `static double cohortHomes(HomeMarket hm, HomeMarket.Kind kind, Key key)` | The homes of a class a seller kind holds for sale, all its rows. |
| 904 | 1 | `static double soldValue(HomeMarket hm)` |  |
| 912 | 49 | `static void freshApart()` | Fresh homes one month and two after the first were marked down, at a quote 20% up each time: a leaver's through the month's intake, and an exit's; the row that has stood longest asks its own ask less the markdown, no ... |
| 967 | 33 | `static boolean[] freshLots(int months)` | A leaver's homes and an exit listed and marked down for so many months, then fresh ones of each at a quote 20% up, taken in as the month takes them in and listed as it lists them: {the leaver's fresh homes came in, th... |
| 1005 | 43 | `static void subTick()` | A class quoted under the tick: an exit put up and a leaver's homes taken in by the month ask the tick, are marked down no further, and close at it (REV-RES5 4: the intake took a positive quote as it stood, and a row u... |

