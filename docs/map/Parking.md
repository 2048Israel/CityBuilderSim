# Parking.java - 764 lines · 62 methods · 2 constants · model

`ham/citybuildersim/Parking.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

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

**Uses:** [HousingInventory](HousingInventory.md) (18), [HousingRecipe](HousingRecipe.md) (11), [FamilyModel](FamilyModel.md) (5), [RealEstate](RealEstate.md) (5), [HousingForms](HousingForms.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [HouseholdBalance](HouseholdBalance.md) (2), [HousingChoice](HousingChoice.md) (2), [Household](Household.md) (2), [Retail](Retail.md) (1), [Game](Game.md) (1), [OwnerHousehold](OwnerHousehold.md) (1), [OrphanHousehold](OrphanHousehold.md) (1), [PrisonerHousehold](PrisonerHousehold.md) (1)

**Used by (5):** [DataSave](DataSave.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [ParkingCheck](ParkingCheck.md), [RealEstate](RealEstate.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `Parking.SHARING_HOUSEHOLDS` | `5` | Households in one lease unit of a '#sharing' cell: Game.clearTypedHousing's groups of five. |
| 33 | `Parking.MAX_HOUSEHOLDS_PER_DOOR` | `100_000` | The most households one door may hold in door(): a guard against a runaway lease, far past the census line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 77 | `public int recipe` |  |
| 78 | `public double structures, supply, included, privateBays, privateUsed, includedUsed, lettable, ask, anchor, ...` |  |
| 81 | `public double billedShare` | The common share the month's bills were struck at: Real Estate's booking and the settlement split the same bills by it. |
| 97 | `public int month` | The month struck; Integer.MIN_VALUE until the first allocate. |
| 98 | `public List<PoolState> pools` |  |
| 99 | `public List<Lease> leases` |  |
| 100 | `public Map<String, Double> unservedByCell` |  |
| 101 | `public double noSupply, fullPool, pricedOut, noHome, outside, newCarParking` |  |
| 117 | `private int month` | ---------------------------------------------------------------- state |
| 118 | `private final Map<Integer, PoolState> pools` |  |
| 119 | `private List<Lease> leases` |  |
| 120 | `private Map<String, Double> unservedByCell` |  |
| 121 | `private double noSupply, fullPool, pricedOut, noHome, outside, newCarParking` |  |
| 123 | `private List<Need> lastNeeds` | The needs the last month() struck from the game, for a measurement (ParkingCheck's fee sensitivity): not saved, empty after a load. |
| 286 | `final String cell` |  |
| 287 | `final HousingInventory.Key home` |  |
| 288 | `double fundedOptional, fundedExtra, noSupply, priced, privateUsed, includedUsed, retained, leased` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 29 | 736 | **type** `public final class Parking` | Aggregate shared parking pools, rights and leases over the housing stock. |
| 38 | 12 | **type** `public record Lease(String cell, HousingInventory.Key home, double optional, double extra, double bill)` | The bays a (cell, home) cohort has let from its pool: the optional and the extra ones, and what it is billed. |
| 39 | 4 | `{ ... }` _(in Parking.Lease)_ |  |
| 43 | 1 | `public double bays()` _(in Parking.Lease)_ |  |
| 44 | 1 | `public Lease scale(double f)` _(in Parking.Lease)_ |  |
| 45 | 4 | `public Lease plus(Lease o)` _(in Parking.Lease)_ |  |
| 57 | 9 | **type** `public record Need(String cell, HousingInventory.Key home, double households, double cars, double privateUs...` | What one housing lease's households bring: households (actual households, sharing units already multiplied), cars on the lease, bays of their own used, the bays they need from the pool split optional (a home with no b... |
| 59 | 5 | `{ ... }` _(in Parking.Need)_ |  |
| 64 | 1 | `public double bays()` _(in Parking.Need)_ |  |
| 72 | 2 | **type** `public record Capital(double structure, double land, double homes, double optionalStructure, double optiona...` | The capital of ONE structure of a form: homes (what its dwellings' shares carry, RES3's rental capital, which excludes the separately let parking), the optional capital (structure and land the dwellings' shares do not... |
| 76 | 17 | **type** `public static final class PoolState` | A pool's saved figures: public mutable fields so Gson saves them as they stand. |
| 82 | 1 | `public PoolState()` _(in Parking.PoolState)_ |  |
| 83 | 9 | `public PoolState copy()` _(in Parking.PoolState)_ |  |
| 95 | 8 | **type** `public static final class State` | The saved snapshot: the pools, the leases and the month's counters; the three after noHome are the adapter's. |
| 105 | 4 | **type** `public record Pool(int recipe, double structures, double supply, double included, double privateBays, doubl...` | A read-only view of one pool: every PoolState figure, the bays let (leased), the vacant (supply - included - leased) and the common share the month's bills were struck at. |
| 111 | 1 | **type** `public record Settlement(double received, double recovered)` | What one month's common settlement moved: the receipts the common account took in and the carry it paid out. |
| 113 | 1 | `private static boolean quantity(double n)` |  |
| 126 | 1 | `List<Need> lastNeeds()` | The needs the last month() struck: what the households on each lease brought, with their slack. |
| 131 | 4 | `static String owner(String cell)` | The household cell a lease's cell belongs to: a sharing key carries its cell's before the '#', as rentFor() reads. |
| 137 | 11 | `private static double[] weights(int k, double p)` | The binomial weights of x cars on a door of k households of car probability p (exact at 0 and 1). |
| 149 | 1 | `private static double clamp01(double p)` |  |
| 151 | 3 | `private static void checkRights(double ePrivate, double eIncluded)` |  |
| 156 | 10 | `private static double[] doorExact(int k, double p, double ePrivate, double eIncluded)` | The expectations at a whole number k of households on the door. |
| 174 | 12 | `static double[] door(double m, double p, double ePrivate, double eIncluded)` | What one door's households do with its bays, per door: X ~ Binomial(k, p) cars on a door of k households; privateUsed(x) = min(x, ePrivate); includedUsed(x) = min(max(x - ePrivate, 0), eIncluded); need(x) = max(x - eP... |
| 192 | 10 | `static double addedCarNeed(double m, double p, double e)` | The probability a car added to a door of m households needs a pool bay: E[need(X + 1)] - E[need(X)], X the cars of the door's OTHER m - 1 households (the same fractional mixing, on m - 1), e = ePrivate + eIncluded the... |
| 203 | 6 | `private static double addedExact(int k, double p, double e)` |  |
| 211 | 4 | `public static double includedRights(HousingInventory inv, HousingInventory.Key key, HousingInventory.Owner owner, HousingRecipe...` | The included rights a title carries: the homes held times each home's included bays, so a partial transfer moves them atomically. |
| 221 | 19 | `public static Capital capital(HousingForms.Form f, double structure, double land)` | The capital of ONE structure of form f: its homes' shares of the structure and the land, and the optional rest, the capital of the bays RES3's shares leave out. |
| 246 | 4 | `static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households, double p,...` | What the households on one lease bring: count doors of the dwelling d hold households between them, each with a car at probability p. |
| 256 | 9 | `static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households, double pe...` | ...where a door of the lease holds at most perDoor of its households. |
| 267 | 4 | `static double riding(double count, double households, double perDoor)` | The households of a lease past perDoor to each of its count doors: the guests riding on their hosts' doors. |
| 275 | 8 | **type** `private record SlotKey(String cell, int recipe, String dwelling) implements Comparable<SlotKey>` | A (cell, home) cohort in sorted order: the order every sum runs in, so no input order is a priority. |
| 276 | 5 | `public int compareTo(SlotKey o)` _(in Parking.SlotKey)_ |  |
| 281 | 1 | `static SlotKey of(String cell, HousingInventory.Key home)` _(in Parking.SlotKey)_ |  |
| 285 | 7 | **type** `private static final class Slot` | One cohort's working figures inside allocate(). |
| 289 | 1 | `Slot(String cell, HousingInventory.Key home)` _(in Parking.Slot)_ |  |
| 290 | 1 | `double funded()` _(in Parking.Slot)_ |  |
| 294 | 44 | `private Map<Integer, PoolState> strike(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction c...` | What strike() hands allocate(): the pools as the stock stands. |
| 348 | 89 | `public void allocate(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction carryPerStructure, ...` | THE CORE. |
| 438 | 7 | `private static List<Lease> coalesce(List<Lease> in)` |  |
| 450 | 18 | `public static List<Lease> carry(List<Lease> leases, HouseholdBalance.HousingRoute route)` | Who changes cell this month takes its bays and bill along, by HousingMarket.carry()'s own formula: each cell sends the share of its households the route moves to each cell, and the unmoved stay. |
| 475 | 11 | `public void reprice(double expectedMonthly)` | The housing rule, with its constants: a pool's ask walks (Retail.stickyPrice, at a lease's speed) toward its anchor scaled by the pressure of the funded demand on its lettable bays (RealEstate.SCARCITY_ELASTICITY), an... |
| 490 | 6 | `public double billFor(String cell, double count)` | What a household cell pays a month per door: the bills of its leases (a '#sharing' cell's too) over its doors. |
| 498 | 5 | `public double receipts()` | Every bill of the month. |
| 505 | 4 | `public double receipts(int recipe)` | One pool's bills of the month. |
| 511 | 5 | `public double realEstateReceipts()` | What Real Estate books: each pool's receipts less the share of the facility its common account holds. |
| 522 | 16 | `public Settlement settleCommon()` | Once a month, at the household settlement: each pool's common account takes its share of the receipts and pays its share of the facility's carry as far as its cash goes, and what it cannot pay it owes (callDue). |
| 540 | 7 | `public void transferToCommon(int recipe, double fraction)` | Moves a fraction of the WHOLE facility to its common account: 0 <= fraction <= 1 - commonShare, else refused with no change. |
| 552 | 6 | `public double quote(HousingInventory.Key home, HousingRecipe.Dwelling d, double carsPerHousehold, double householdsPerDoor)` | The expected monthly parking bill per household of a class at its pool's ask: the bays its doors need from the pool (door()) over its households, times the ask; 0 where the pool has nothing to let. |
| 561 | 5 | `private double leasedBays(int recipe)` | ---------------------------------------------------------------- reads |
| 567 | 6 | `private Pool view(PoolState s)` |  |
| 574 | 5 | `public List<Pool> pools()` |  |
| 579 | 1 | `public Pool pool(int recipe)` |  |
| 580 | 1 | `public List<Lease> leases()` |  |
| 581 | 1 | `public Map<String, Double> unservedByCell()` |  |
| 582 | 1 | `public double noSupply()` |  |
| 583 | 1 | `public double fullPool()` |  |
| 584 | 1 | `public double pricedOut()` |  |
| 585 | 1 | `public double noHome()` |  |
| 586 | 1 | `public double outside()` |  |
| 587 | 1 | `public int month()` |  |
| 589 | 1 | `public double newCarParking()` | The cars-with-nowhere-to-park cost a new car would add: set by the adapter, saved. |
| 590 | 4 | `public void setNewCarParking(double v)` |  |
| 594 | 4 | `public void setNoHome(double v)` |  |
| 598 | 4 | `public void setOutside(double v)` |  |
| 602 | 5 | `public double commonCash()` |  |
| 607 | 5 | `public double callDue()` |  |
| 615 | 10 | `public State forSave()` | ---------------------------------------------------------------- save |
| 626 | 4 | `private static boolean finiteQuantities(double...v)` |  |
| 632 | 23 | `private static void validate(State s)` | Refuses the whole snapshot on the first thing wrong with it: a load never half-applies. |
| 657 | 12 | `public void restore(State s)` | Replaces the state with a snapshot, validated whole first; null resets. |
| 670 | 8 | `public void reset()` |  |
| 680 | 11 | `public void redenominate(double scale)` | A redenomination: every money figure moves by the scale and no quantity does. |
| 701 | 63 | `public void month(Game game, HouseholdBalance.HousingRoute route)` | Strikes the month from the game: every housing lease's households bring cars (door()), the pool lets them bays (allocate()), and the cars no bay and no home holds are counted: noHome (cars of cells with no lease to pa... |

