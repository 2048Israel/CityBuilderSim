# Parking.java - 1,038 lines · 77 methods · 3 constants · model

`ham/citybuildersim/Parking.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Aggregate shared parking pools, rights and leases over the housing stock. One pool per housing recipe (template id):
> its supply S (standing structures x recipe.sharedParking), the included rights I (standing structures x the sum over
> dwellings of count x includedParking, reserved whether used or not, whoever holds the title), the bays let L (the sum
> of the saved leases) and the vacant V = S - I - L, so S = I + L + V with every term nonnegative. Private bays (homes x
> privateParking) belong to their homes, outside the identity. No bay, car, lease object per space or building id:
> quantities by pool and by household-lease cohort.
> 
> WHY (RES4): the recipes carried bays since RES2 and RES3 priced rents net of the separately let parking, but nothing
> let a bay, billed one or reported a car with nowhere to park (spec-real-estate section 5, decision star 3).
> 
> The month in one line: a household lease brings cars (door()), the cars beyond its own bays need pool bays, the pool
> lets what households can pay for to its incumbents first and shares the rest pro rata (allocate()), prices next month's
> ask on the demand it saw (reprice()), and the facility's carry is recovered from its receipts (settleCommon()).

**Uses:** [HousingInventory](HousingInventory.md) (26), [HousingRecipe](HousingRecipe.md) (12), [FamilyModel](FamilyModel.md) (7), [RealEstate](RealEstate.md) (5), [HouseholdBalance](HouseholdBalance.md) (4), [HousingForms](HousingForms.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Household](Household.md) (3), [Game](Game.md) (2), [HousingChoice](HousingChoice.md) (2), [Retail](Retail.md) (1), [EconomyManager](EconomyManager.md) (1), [OwnerHousehold](OwnerHousehold.md) (1), [OrphanHousehold](OrphanHousehold.md) (1), [PrisonerHousehold](PrisonerHousehold.md) (1)

**Used by (12):** [DataSave](DataSave.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [ParkingCheck](ParkingCheck.md), [RealEstate](RealEstate.md), [ReformPanelTwin](ReformPanelTwin.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `Parking.SHARING_HOUSEHOLDS` | `5` | Households in one lease unit of a '#sharing' cell: Game.clearTypedHousing's groups of five. |
| 33 | `Parking.MAX_HOUSEHOLDS_PER_DOOR` | `100_000` | The most households one door may hold in door(): a guard against a runaway lease, far past the census line. |
| 938 | `Parking.OWNED` | `"#own"` | The suffix of a cell's OWNER cohort in the leases: the households that live in the homes they own, whose cars lease bays as renters' do (HO1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 77 | `public int recipe` |  |
| 78 | `public double structures, supply, included, privateBays, privateUsed, includedUsed, lettable, ask, anchor, ...` |  |
| 81 | `public double billedShare` | The common share the month's bills were struck at: Real Estate's booking and the settlement split the same bills by it. |
| 85 | `public double addedNeed` | RES4 (REV-RES4 3): the weight of the next car this pool would bay, summed over its leases (households without a car x the chance an added car needs a pool bay); newCarParking() is these times the asks over the weight,... |
| 87 | `public double commonInterest` | REV-RES4 4: what the bank paid this pool's common account on its deposit this month (Parking.creditInterest()): a flow, set every month, 0 when none was paid. |
| 93 | `public double commonCarry, service, callService` | HO1 (REV-HO1 4, 5, 6): what the WHOLE facility costs a month where its owners hold it in common: the carry without the property tax, which is assessed on their titles (HomeMarket.Charge), and with the sales tax on the... |
| 111 | `public int month` | The month struck; Integer.MIN_VALUE until the first allocate. |
| 112 | `public List<PoolState> pools` |  |
| 113 | `public List<Lease> leases` |  |
| 114 | `public Map<String, Double> unservedByCell` |  |
| 115 | `public double noSupply, fullPool, pricedOut, noHome, outside, newCarParking` |  |
| 117 | `public double newCarWeight` | The households without a car the adapter weighed the next car over (PoolState.addedNeed's denominator). |
| 137 | `private int month` | ---------------------------------------------------------------- state |
| 138 | `private final Map<Integer, PoolState> pools` |  |
| 139 | `private List<Lease> leases` |  |
| 143 | `private Bills bills` |  |
| 144 | `private Map<String, Double> unservedByCell` |  |
| 145 | `private double noSupply, fullPool, pricedOut, noHome, outside, newCarParking, newCarWeight` |  |
| 147 | `private List<Need> lastNeeds` | The needs the last month() struck from the game, for a measurement (ParkingCheck's fee sensitivity): not saved, empty after a load. |
| 304 | `private final Map<String, Integer> cellAt` |  |
| 305 | `private final Map<HousingInventory.Key, Integer> homeAt` |  |
| 306 | `private final List<String> cells` |  |
| 307 | `private final List<HousingInventory.Key> homes` |  |
| 308 | `private final List<Object[]> rows` |  |
| 309 | `private final java.util.function.BiFunction<String, HousingInventory.Key, T> make` |  |
| 310 | `private String lastCell` |  |
| 311 | `private int last` |  |
| 356 | `final String cell` |  |
| 357 | `final HousingInventory.Key home` |  |
| 358 | `double optional, extra, bill` |  |
| 365 | `final String cell` |  |
| 366 | `final HousingInventory.Key home` |  |
| 367 | `double fundedOptional, fundedExtra, noSupply, priced, privateUsed, includedUsed, held, retained, leased` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 29 | 1010 | **type** `public final class Parking` | Aggregate shared parking pools, rights and leases over the housing stock. |
| 38 | 12 | **type** `public record Lease(String cell, HousingInventory.Key home, double optional, double extra, double bill)` | The bays a (cell, home) cohort has let from its pool: the optional and the extra ones, and what it is billed. |
| 39 | 4 | `{ ... }` _(in Parking.Lease)_ |  |
| 43 | 1 | `public double bays()` _(in Parking.Lease)_ |  |
| 44 | 1 | `public Lease scale(double f)` _(in Parking.Lease)_ |  |
| 45 | 4 | `public Lease plus(Lease o)` _(in Parking.Lease)_ |  |
| 57 | 9 | **type** `public record Need(String cell, HousingInventory.Key home, double households, double cars, double privateUs...` | What one housing lease's households bring: households (actual households, sharing units already multiplied), cars on the lease, bays of their own used, the bays they need from the pool split optional (a home with no b... |
| 59 | 5 | `{ ... }` _(in Parking.Need)_ |  |
| 64 | 1 | `public double bays()` _(in Parking.Need)_ |  |
| 72 | 2 | **type** `public record Capital(double structure, double land, double homes, double optionalStructure, double optiona...` | The capital of ONE structure of a form: homes (what its dwellings' shares carry, RES3's rental capital, which excludes the separately let parking), the optional capital (structure and land the dwellings' shares do not... |
| 76 | 31 | **type** `public static final class PoolState` | A pool's saved figures: public mutable fields so Gson saves them as they stand. |
| 94 | 1 | `public PoolState()` _(in Parking.PoolState)_ |  |
| 95 | 11 | `public PoolState copy()` _(in Parking.PoolState)_ |  |
| 109 | 10 | **type** `public static final class State` | The saved snapshot: the pools, the leases and the month's counters; the three after noHome are the adapter's. |
| 121 | 5 | **type** `public record Pool(int recipe, double structures, double supply, double included, double privateBays, doubl...` | A read-only view of one pool: every PoolState figure, the bays let (leased), the vacant (supply - included - leased) and the common share the month's bills were struck at. |
| 128 | 1 | **type** `public record Settlement(double received, double recovered, double service)` | What one month's common settlement moved: the receipts the common account took in and the carry it paid out, `service` of it the manager's own (taxed), the rest paid to others for it. |
| 131 | 1 | **type** `public record CommonCost(double carry, double service)` | What one structure's whole project costs a month where its owners hold it in common (PoolState.commonCarry): all of it, and the manager's own service in it. |
| 133 | 1 | `private static boolean quantity(double n)` |  |
| 142 | 1 | **type** `private record Bills(List<Lease> of, Map<String, Double> byCell)` | Each cell's bills in one list of leases, a '#sharing' cell's on its owner's too: what billFor() reads. |
| 150 | 1 | `List<Need> lastNeeds()` | The needs the last month() struck: what the households on each lease brought, with their slack. |
| 155 | 4 | `static String owner(String cell)` | The household cell a lease's cell belongs to: a sharing key carries its cell's before the '#', as rentFor() reads. |
| 161 | 11 | `private static double[] weights(int k, double p)` | The binomial weights of x cars on a door of k households of car probability p (exact at 0 and 1). |
| 173 | 1 | `private static double clamp01(double p)` |  |
| 175 | 3 | `private static void checkRights(double ePrivate, double eIncluded)` |  |
| 180 | 10 | `private static double[] doorExact(int k, double p, double ePrivate, double eIncluded)` | The expectations at a whole number k of households on the door. |
| 198 | 12 | `static double[] door(double m, double p, double ePrivate, double eIncluded)` | What one door's households do with its bays, per door: X ~ Binomial(k, p) cars on a door of k households; privateUsed(x) = min(x, ePrivate); includedUsed(x) = min(max(x - ePrivate, 0), eIncluded); need(x) = max(x - eP... |
| 216 | 10 | `static double addedCarNeed(double m, double p, double e)` | The probability a car added to a door of m households needs a pool bay: E[need(X + 1)] - E[need(X)], X the cars of the door's OTHER m - 1 households (the same fractional mixing, on m - 1), e = ePrivate + eIncluded the... |
| 227 | 6 | `private static double addedExact(int k, double p, double e)` |  |
| 235 | 4 | `public static double includedRights(HousingInventory inv, HousingInventory.Key key, HousingInventory.Owner owner, HousingRecipe...` | The included rights a title carries: the homes held times each home's included bays, so a partial transfer moves them atomically. |
| 245 | 19 | `public static Capital capital(HousingForms.Form f, double structure, double land)` | The capital of ONE structure of form f: its homes' shares of the structure and the land, and the optional rest, the capital of the bays RES3's shares leave out. |
| 270 | 4 | `static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households, double p,...` | What the households on one lease bring: count doors of the dwelling d hold households between them, each with a car at probability p. |
| 280 | 9 | `static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households, double pe...` | ...where a door of the lease holds at most perDoor of its households. |
| 291 | 4 | `static double riding(double count, double households, double perDoor)` | The households of a lease past perDoor to each of its count doors: the guests riding on their hosts' doors. |
| 303 | 50 | **type** `private static final class Grid<T>` | Figures by (cell, home) cohort, given back in sorted order (the cell, then the recipe, then the dwelling): the order every sum runs in, so no input order is a priority. |
| 313 | 1 | `Grid(java.util.function.BiFunction<String, HousingInventory.Key, T> make)` _(in Parking.Grid)_ |  |
| 316 | 6 | `T find(String cell, HousingInventory.Key home)` _(in Parking.Grid)_ | The cohort's figures, or null where it has none. |
| 324 | 13 | `T at(String cell, HousingInventory.Key home)` _(in Parking.Grid)_ | The cohort's figures, made where it has none yet. |
| 339 | 13 | `List<T> sorted()` _(in Parking.Grid)_ | Every cohort's figures, in sorted order. |
| 355 | 7 | **type** `private static final class Bays` | One cohort's bays while its parts are added up. |
| 359 | 1 | `Bays(String cell, HousingInventory.Key home)` _(in Parking.Bays)_ |  |
| 360 | 1 | `void add(double optional, double extra, double bill)` _(in Parking.Bays)_ |  |
| 364 | 7 | **type** `private static final class Slot` | One cohort's working figures inside allocate(). |
| 368 | 1 | `Slot(String cell, HousingInventory.Key home)` _(in Parking.Slot)_ |  |
| 369 | 1 | `double funded()` _(in Parking.Slot)_ |  |
| 373 | 48 | `private Map<Integer, PoolState> strike(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction c...` | What strike() hands allocate(): the pools as the stock stands. |
| 431 | 4 | `public void allocate(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction carryPerStructure, ...` | THE CORE. |
| 437 | 97 | `public void allocate(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction carryPerStructure, ...` | ...with what a whole project costs its owners in common (null: the same carry, all of it paid to others on their account). |
| 536 | 5 | `private static Map<Integer, Double> billedByPool(List<Lease> leases)` | Each pool's bills, summed over the leases in their order: the one sum allocate(), redenominate() and validate() strike. |
| 542 | 5 | `private static List<Lease> coalesce(List<Lease> in)` |  |
| 548 | 5 | `private static List<Lease> leasesOf(Grid<Bays> merged)` |  |
| 558 | 36 | `public static List<Lease> carry(List<Lease> leases, HouseholdBalance.HousingRoute route)` | Who changes cell this month takes its bays and bill along, by HousingMarket.carry()'s own formula: each cell sends the share of its households the route moves to each cell, and the unmoved stay. |
| 601 | 13 | `public void reprice(double expectedMonthly)` | The housing rule, with its constants: a pool's ask walks (Retail.stickyPrice, at a lease's speed) toward its anchor scaled by the pressure of the funded demand on its lettable bays (RealEstate.SCARCITY_ELASTICITY), an... |
| 616 | 6 | `private double newCarQuote()` | The ask the next car would pay: each pool's added need at its ask (a pool with nothing to let asks nothing), over the weight. |
| 632 | 6 | `public double billFor(String cell, double count)` | What a household cell pays a month per door: the bills of its leases (a '#sharing' cell's too) over its doors. |
| 640 | 9 | `private static Map<String, Double> billsByCell(List<Lease> leases)` | Each cell's bills, summed over the leases in their order: a lease is billed to its own cell and, as "A#sharing" is to "A", to every cell its name opens with before a '#'. |
| 651 | 5 | `public double receipts()` | Every bill of the month. |
| 658 | 4 | `public double receipts(int recipe)` | One pool's bills of the month. |
| 664 | 5 | `public double realEstateReceipts()` | What Real Estate books: each pool's receipts less the share of the facility its common account holds. |
| 676 | 17 | `public Settlement settleCommon()` | Once a month, at the household settlement: each pool's common account takes its share of the receipts and pays its share of the facility's carry (commonCarry) as far as its cash goes, and what it cannot pay it owes (c... |
| 695 | 8 | `public double payCall(int recipe, double amount)` | What a pool's common account still owes Real Estate, down by a payment its owners' account made (HO1: the facility's deficit is the owners' to pay); returns the service in what was paid. |
| 705 | 7 | `public void transferToCommon(int recipe, double fraction)` | Moves a fraction of the WHOLE facility to its common account: 0 <= fraction <= 1 - commonShare, else refused with no change. |
| 717 | 6 | `public void setCommonShare(int recipe, double share)` | Sets the share of the WHOLE facility its common account holds, up or down (HO1: the owners' weight share changes with every closing, in either direction): 0 to 1, else refused with no change. |
| 728 | 7 | `public double drawCommon(int recipe, double amount)` | Draws cash out of a pool's common account, no more than it holds (HO1: the parking surplus that pays the homes' common bill before the owners are asked); returns what was drawn. |
| 740 | 6 | `public double quote(HousingInventory.Key home, HousingRecipe.Dwelling d, double carsPerHousehold, double householdsPerDoor)` | The expected monthly parking bill per household of a class at its pool's ask: the bays its doors need from the pool (door()) over its households, times the ask; 0 where the pool has nothing to let. |
| 749 | 5 | `private double leasedBays(int recipe)` | ---------------------------------------------------------------- reads |
| 755 | 7 | `private Pool view(PoolState s)` |  |
| 763 | 5 | `public List<Pool> pools()` |  |
| 768 | 1 | `public Pool pool(int recipe)` |  |
| 769 | 1 | `public List<Lease> leases()` |  |
| 770 | 1 | `public Map<String, Double> unservedByCell()` |  |
| 771 | 1 | `public double noSupply()` |  |
| 772 | 1 | `public double fullPool()` |  |
| 773 | 1 | `public double pricedOut()` |  |
| 774 | 1 | `public double noHome()` |  |
| 775 | 1 | `public double outside()` |  |
| 776 | 1 | `public int month()` |  |
| 778 | 1 | `public double newCarParking()` | The cars-with-nowhere-to-park cost a new car would add: set by the adapter, saved. |
| 779 | 4 | `public void setNewCarParking(double v)` |  |
| 783 | 4 | `public void setNoHome(double v)` |  |
| 787 | 4 | `public void setOutside(double v)` |  |
| 792 | 5 | `public double commonCash()` | What the common accounts hold, all of it on deposit with the bank: a trust account is a deposit, counted in M2 and in the bank's funding (Game.getSectorDeposits()), though it is not Real Estate's cash to spend. |
| 803 | 10 | `public double creditInterest(double interest)` | The bank's interest on the common accounts' deposits (REV-RES4 4): credited to each pool in proportion to its cash, never to Real Estate's, and recorded per pool as the month's commonInterest. |
| 815 | 5 | `public double commonInterest()` | The interest the common accounts were credited this month. |
| 820 | 5 | `public double callDue()` |  |
| 828 | 10 | `public State forSave()` | ---------------------------------------------------------------- save |
| 839 | 4 | `private static boolean finiteQuantities(double...v)` |  |
| 845 | 38 | `private static void validate(State s)` | Refuses the whole snapshot on the first thing wrong with it: a load never half-applies. |
| 885 | 12 | `public void restore(State s)` | Replaces the state with a snapshot, validated whole first; null resets. |
| 898 | 8 | `public void reset()` |  |
| 908 | 15 | `public void redenominate(double scale)` | A redenomination: every money figure moves by the scale and no quantity does. |
| 933 | 3 | `public void month(Game game, HouseholdBalance.HousingRoute route)` | Strikes the month from the game: every housing lease's households bring cars (door()), the pool lets them bays (allocate()), and the cars no bay and no home holds are counted: noHome (cars of cells with no lease to pa... |
| 947 | 91 | `public void month(Game game, HouseholdBalance.HousingRoute route, Map<String, Double> housingBudgets)` | ...with every household cell's housing budget (HouseholdBalance.strikeHousingBudgets(), per household before any housing cost), so that a cell whose households all own, which brings no renting demand, has a budget for... |

