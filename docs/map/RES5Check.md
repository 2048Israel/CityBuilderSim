# RES5Check.java - 1,264 lines · 53 methods · 0 constants · harnesses

`ham/citybuildersim/RES5Check.java` - generated 2026-12-07 by CodeMap; line numbers are as of that run.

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
> 13. rows meet where their asks agree: months of exits never hold two rows of a class and intent at one ask nor more than ROWS_APART,
>     every row reaching the tick is one row there, and a thousand times the homes make no more rows.
> The stranger review's (REV-RES5, on 786f08f2c), each through the search or the month as a player's city reaches it:
> 14. an exit's let homes of a class at several asks are several offers to its tenants: a fresh, dearer ask hides no older, cheaper one;
> 15. what tenants ask of their exit homes and do not get when the homes run out is not the class's demand: its quote stays its twin's;
> 16. a fresh inflow a month or two after a markdown lifts no continuing row's ask: fresh homes are a row and a lot of their own;
> 17. a quote under the tick strikes no ask under it, and nothing closes under it.
> Its delta look (on 1553f908f, where rows listed about as long met at the lower ask):
> 18. no row's ask falls faster than its own schedule: homes taken in at 100 and then 120 ask 98.01 and 118.80 a month on, and homes
>     entering beside an ancient row at the tick keep their own markdown, month after month past the old cap;
> 19. a seller past ROWS_APART asks of a class: the two nearest meet at the lower, so no ask rises, the oldest first in a steady market,
>     the rest on their own schedules.

**Uses:** [HomeMarket](HomeMarket.md) (269), [HomeMarketCheck](HomeMarketCheck.md) (110), [Game](Game.md) (40), [HousingInventory](HousingInventory.md) (36), [Household](Household.md) (26), [BuildingsTemplate](BuildingsTemplate.md) (18), [BusinessInvestment](BusinessInvestment.md) (7), [HousingRecipe](HousingRecipe.md) (3), [ParkingCheck](ParkingCheck.md) (3), [HousingForms](HousingForms.md) (2), [HomeLoan](HomeLoan.md) (2), [MoneyAudit](MoneyAudit.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [EconomyManager](EconomyManager.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [RealEstate](RealEstate.md) (1)

## Sections

| line | section |
|---:|---|
| 113 | fixtures |
| 175 | 1, 2: the exits |
| 259 | 3, 4: the asks |
| 388 | 5 to 10: the closings |
| 689 | 11 to 13: the save, the money, the rows |
| 813 | 14 to 17: the stranger review's (REV-RES5) |
| 1085 | 18: its delta look's (REV-RES5 on 1553f908f) |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `static int fails` |  |
| 48 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 1220 | **type** `public class RES5Check` | Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing, and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a ti... |
| 50 | 5 | `static void check(String label, boolean ok)` |  |
| 56 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 60 | 4 | `static void section(String title)` |  |
| 65 | 47 | `public static void main(String[] args)` |  |

### fixtures (lines 113-174)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 11 | `static double[] titles(Game g)` | Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). |
| 129 | 6 | **type** `record Physical(long homes, long stack, double land, double metal, double[] pools)` | What stands and where the money is: structures, land Real Estate uses, the city's old steel, and every money pool. |
| 130 | 4 | `static Physical of(Game g, BuildingsTemplate t)` _(in RES5Check.Physical)_ |  |
| 137 | 8 | `static Game city(String label)` | Every housing form standing, 40 structures each, all Real Estate's and nearly all vacant, its till full, the quotes struck; nobody buying. |
| 147 | 1 | `static HousingInventory.Stock freehold(Game g)` | A freehold class with twenty vacant homes or more (no common account), and its structure. |
| 149 | 1 | `static BuildingsTemplate templateOf(Game g, Key key)` |  |
| 152 | 4 | `static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int age)` | A class's exit row of an intent listed so many months (RES5: rows are keyed by their asks, and only rows at one ask are one). |
| 157 | 5 | `static List<HomeMarket.Listing> lotsOf(List<HomeMarket.Listing> ls, Key key)` |  |
| 163 | 4 | `static HomeMarket.Listing exitLot(List<HomeMarket.Listing> ls, Key key, boolean occupied)` |  |
| 169 | 5 | `static void setExitAsks(HomeMarket hm, double ask)` | Sets every exit row's ask, as a save would hold it. |

### 1, 2: the exits (lines 175-258)

| line | len | member | says |
|---:|---:|---|---|
| 177 | 52 | `static void ordinaryExit()` |  |
| 230 | 28 | `static void distressedExit()` |  |

### 3, 4: the asks (lines 259-387)

| line | len | member | says |
|---:|---:|---|---|
| 261 | 49 | `static void declining()` |  |
| 312 | 38 | `static void cohortsDecline()` | ...and a seller who must sell (an estate's homes, as the month takes them in) the same: its own ask, marked down, not the quote's. |
| 351 | 4 | `static HomeMarket.Cohort estateOf(HomeMarket hm, Key key)` |  |
| 356 | 31 | `static void inflow()` |  |

### 5 to 10: the closings (lines 388-688)

| line | len | member | says |
|---:|---:|---|---|
| 390 | 37 | `static void unfunded()` |  |
| 428 | 4 | `static double countOf(Game g, Key key)` |  |
| 433 | 30 | `static void noDuplicate()` |  |
| 464 | 40 | `static void tenants()` |  |
| 510 | 9 | `static void letQuote()` | An exit's let homes are offered to their own tenants alone: not the class's supply, so a class all let and all up for sale keeps its twin's quote, month by month; its vacant homes are the market's, and a class all emp... |
| 524 | 26 | `static void tenantAsk()` | ...and a tenant's ask of its own exit home is not the class's demand either (counted, the tenants buying theirs, a thousand a month in a class of 100,000, would hold the pressure at +1 and lift the quote 4% a month); ... |
| 552 | 22 | `static double[] twinQuotes(String label, boolean let)` | Two twin cities, a freehold class all let (or all empty), the first putting all of it up; six months of the market: {its quote, the twin's, the first's vacant homes listed, the twin's listed}. |
| 575 | 46 | `static void noSelfBid()` |  |
| 622 | 38 | `static void shortSale()` |  |
| 661 | 27 | `static void partialAndLast()` |  |

### 11 to 13: the save, the money, the rows (lines 689-812)

| line | len | member | says |
|---:|---:|---|---|
| 691 | 22 | `static void reload()` |  |
| 715 | 21 | `static void unbuilt()` | A form Real Estate never built: none held, none put up, and the planner's questions of it answer without a fault (the played city, 12-06: the inventory refuses a class it does not know). |
| 737 | 6 | `static List<String> rows(HomeMarket hm)` |  |
| 744 | 15 | `static void redenomination()` |  |
| 760 | 52 | `static void bounded()` |  |

### 14 to 17: the stranger review's (REV-RES5) (lines 813-1084)

| line | len | member | says |
|---:|---:|---|---|
| 816 | 5 | `static void setExitAsk(HomeMarket hm, Key key, double ask)` | Sets the ask of a class's exit rows only, as a save would hold it. |
| 823 | 3 | `static double leastDown(Game g, double price)` | The savings a household needs to put down the least it may on a home at this price, with the closing tax. |
| 828 | 5 | `static void allLet(Game g, Key key)` | A class every home of which is Real Estate's and let. |
| 839 | 38 | `static void tenantBands()` | A class's let homes put up at two asks, an older one marked down and a fresh one at the quote, are two offers to its tenants, its tenants spread over them as the homes are: those who can pay only the older one's ask b... |
| 883 | 36 | `static void tenantsLeft()` | Tenants who ask more of their exit homes than there are: what they are left wanting is not the class's demand (its let homes for sale are not its supply, list()), so the month's quote is its twin's, whose tenants aske... |
| 921 | 9 | `static double[] oldest(HomeMarket hm, Key key, HomeMarket.Kind kind)` | The row of a class's exits, or its cohorts of a kind, that has stood longest (rows that meet keep the older months). |
| 932 | 5 | `static double cohortHomes(HomeMarket hm, HomeMarket.Kind kind, Key key)` | The homes of a class a seller kind holds for sale, all its rows. |
| 938 | 1 | `static double soldValue(HomeMarket hm)` |  |
| 946 | 51 | `static void freshApart()` | Fresh homes one month and two after the first were marked down, at a quote 20% up each time: a leaver's through the month's intake, and an exit's; the row that has stood longest asks its own ask less the markdown, exa... |
| 1003 | 33 | `static boolean[] freshLots(int months)` | A leaver's homes and an exit listed and marked down for so many months, then fresh ones of each at a quote 20% up, taken in as the month takes them in and listed as it lists them: {the leaver's fresh homes came in, th... |
| 1041 | 43 | `static void subTick()` | A class quoted under the tick: an exit put up and a leaver's homes taken in by the month ask the tick, are marked down no further, and close at it (REV-RES5 4: the intake took a positive quote as it stood, and a row u... |

### 18: its delta look's (REV-RES5 on 1553f908f) (lines 1085-1264)

| line | len | member | says |
|---:|---:|---|---|
| 1088 | 1 | `static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote)` | A class's quote set, as a save would hold it, then a leaver's three homes (the month's intake takes them in) and an exit's, put up. |
| 1091 | 7 | `static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote, double homes)` | ...the leaver's homes so many. |
| 1100 | 8 | `static boolean[] onSchedule(HomeMarket hm, Key key, int age, double ask)` | {a class's leavers' row listed so many months asks this, its exit row the same}. |
| 1110 | 7 | `static String asksOf(HomeMarket hm, Key key, double per)` | A class's leavers' and exit rows, each "kind ask (months listed)", the asks per hundred of a quote. |
| 1125 | 55 | `static void ownSchedule()` | No row's ask falls faster than its own schedule, the quote it came in at less MARKDOWN for each month listed (REV-RES5's delta look on 1553f908f: rows listed about as long met at the lower ask, so homes taken in at 10... |
| 1182 | 6 | `static List<List<double[]>> rowsOf(HomeMarket hm, Key key)` | {the leavers' rows of a class, its exit rows}, each a row's {months listed, ask, homes}. |
| 1190 | 5 | `static boolean onSchedule(List<double[]> rows, double q)` | Every row asks its oldest homes' schedule, the quote q less MARKDOWN for each month listed, to a rounding. |
| 1203 | 61 | `static void rowsApart()` | A seller's homes of a class put up every month at one quote, a leaver's (the month's intake) and an exit's, ROWS_APART + 1 months: the seller's ROWS_APART + 1 asks are ROWS_APART after the month, the two oldest met at... |

