# ParkingCheck.java - 1,458 lines · 63 methods · 13 constants · harnesses

`ham/citybuildersim/ParkingCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

> The aggregate parking model: pools, rights, leases and their bills (RES4, slice 1: the model's own sections, each on
> a synthetic fixture built from the recipes; no Game).
> 
> WHAT THIS HAS TO PROVE (sections 1-9, the model on synthetic fixtures; sections 10-17 follow):
> 
>   1. THE DOOR'S ARITHMETIC IS THE BINOMIAL ONE, fractional households included: the bays a door's households use of
>      their own and the bays they need from the pool equal an enumeration of every car subset, and a car added to a door
>      needs a bay with the probability the difference of two such expectations says.
>   2. THE CAPITAL IS EXACT: a form's homes plus its optional parking are its whole structure and land, a fully
>      included form (C14) has no optional capital, and per bay the optional capital reproduces the study's reference
>      ratio (C06 against C10: the catalogue's own anchors, 109 and 338).
>   3. PRIVATE, INCLUDED, OPTIONAL AND EXTRA BAYS BILL AS THEY ARE: a home's own bay bills nothing, an included right
>      bills nothing, a home with no bay bills its cars at the pool's ask, a second household on an included door
>      bills the car past the right. A partial title transfer moves the rights atomically.
>   4. THE RESERVATION STANDS UNUSED: included rights are reserved whether the cars come or not, and a household with no
>      car brings no bill: S = I + L + V with L zero.
>   5. A POOL FILLS AND EMPTIES: low demand leaves vacancy and leases every funded need, high demand fills it to its last bay,
>      the excess is shared pro rata whatever order the needs came in and is counted, never leased; a ask the households
>      cannot pay and a pool with nothing to let are counted apart; the ask walks up under high demand and down under low.
>   6. FRACTIONS CONSERVE: leases of a fraction of a door, households per door and car probabilities that are not whole
>      numbers sum exactly to the pool's lettings, and S = I + L + V with every term nonnegative.
>   7. INCUMBENTS KEEP THEIR BAYS over a newcomer, a pool that shrank cuts them pro rata, and a household route moves bays and
>      bills along with the households, totals unchanged.
>   8. THE COMMON POOL: a facility moves to its common account in parts that never pass the whole; the account takes its share
>      of the receipts, pays its share of the carry as far as its cash goes and owes the rest; Real Estate books the rest.
>   9. A SAVE ROUND TRIPS BIT FOR BIT, and a corrupt snapshot is refused with the old state intact.
> 
> RES4, slice 3: the same model in a played city (sections 10-17, each on a city of its own, a today's village with apartments built
> in it and its households held at the cars a section states, since a village's own cars come slowly):
> 
>  10. THE MONTH'S BOOKS CLOSE: S = I + L + V and every term nonnegative each month for twelve, the money audits exact, Real Estate's
>      parkingLet is the struck share of the bills the households paid, and the households were billed what was struck.
>  11. THE COMMON POOL SETTLES THROUGH THE GAME: the transfer's own month bills at the share struck before it, the account takes
>      billedShare x the receipts and pays the carry share as far as its cash goes, Real Estate banks the recovered carry as upkeep
>      sold at its next strike, the audit has the ParkingCommon line, and the books stay exact.
>  12. CONSTRUCTION: a stack on site adds no supply, completion adds exactly n x sharedParking, retirement trims by k x sharedParking
>      and no lease is left past the trimmed lettable.
>  13. A SHORTAGE DELETES NO CAR: cars past the lettable bays are counted unserved, split into full pool, priced out and no supply.
>  14. A PARTIAL TRANSFER OF TITLES moves the included rights with them, and the pool's I is unchanged.
>  15. THE PROJECT'S CARRY IS ALLOCATED ONCE: the pool carries phi of it, the homes the rest.
>  16. A RELOAD continues to the bit, and an older save with no parking loads empty and strikes its leases afresh.
>  17. MEASUREMENTS, written to target/RES4-parking-report.md: the recipes, a 36-month city, the fee sensitivity and full occupancy.
> 
> Every fixture CAUSES its condition: the cars come from the probability handed to door(), the full pool from needs that pass
> its lettable bays, the shortage from a pool with nothing to let.

**Uses:** [Parking](Parking.md) (235), [HousingInventory](HousingInventory.md) (39), [Game](Game.md) (36), [HousingForms](HousingForms.md) (24), [BuildingsTemplate](BuildingsTemplate.md) (9), [HousingRecipe](HousingRecipe.md) (7), [MoneyAudit](MoneyAudit.md) (7), [RealEstate](RealEstate.md) (6), [HouseholdBalance](HouseholdBalance.md) (5), [Household](Household.md) (5), [PriceLevel](PriceLevel.md) (3), [GameFiles](GameFiles.md) (3), [Sectors](Sectors.md) (2), [LongPlaytest](LongPlaytest.md) (2), [Sector](Sector.md) (2), [BuildingsStacks](BuildingsStacks.md) (1), [FamilyModel](FamilyModel.md) (1), [HousingChoice](HousingChoice.md) (1), [HousingMarket](HousingMarket.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 108 | `ParkingCheck.STRUCTURE` | `1e6, LAND = 2e5` | A structure's capital and its land, in the model's money: every form's partition is taken at this scale. |
| 110 | `ParkingCheck.RICH` | `1e12` | A budget no ask passes: the households that can pay whatever the pool asks. |
| 112 | `ParkingCheck.CATALOGUE` | `1e-4` | The catalogue's $m figures are printed to three decimals (5.600 on 47.988): a relative miss of 1e-4 is inside what it states. |
| 133 | `ParkingCheck.CAPS` | `id -> { HousingForms.Form f = HousingForms.of(id); return f = = null ? null :...` |  |
| 137 | `ParkingCheck.NO_CARRY` | `id -> 0` |  |
| 801 | `ParkingCheck.ENDOWMENT` | `2_000_000 * PriceLevel.FACTOR` | Two billion present-day dollars of fixture equity: HousingMarketCheck's endowment for a city, given before its first audit opens. |
| 803 | `ParkingCheck.CARS` | `.6` | The cars per household a motorised fixture holds its households at, since a village's own cars come slowly: the premise of the leasing sections. |
| 805 | `ParkingCheck.ALL_CARS` | `1` | Every household with a car: the premise of the shortage and the construction sections, where the cars must pass the bays. |
| 807 | `ParkingCheck.MOST_MONTHS` | `60` | The most months a stack ordered through the gates is waited for before its section calls the fixture failed. |
| 809 | `ParkingCheck.MULTIPLES` | `{.5, 1, 1.5, 2 }` | The ask multiples the fee sensitivity prices the last month at. |
| 811 | `ParkingCheck.REPORT` | `java.nio.file.Path.of("target", "RES4-parking-report.md")` | Where the measurements are written. |
| 813 | `ParkingCheck.QUIET` | `new PrintStream(new OutputStream() { @ Override public void write(int b) { } ...` | A stream the game's own monthly reports are written to, so the log keeps the harness's lines. |
| 818 | `ParkingCheck.FIGURES` | `new ArrayList<>()` | Every figure the measurements print, to be asserted finite. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `static int fails` |  |
| 69 | `static int checks` | The checks made so far: each section says how many it made. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 65 | 1394 | **type** `public class ParkingCheck` | The aggregate parking model: pools, rights, leases and their bills (RES4, slice 1: the model's own sections, each on a synthetic fixture built from the recipes; no Game). |
| 71 | 5 | `static void check(String label, boolean ok)` |  |
| 77 | 6 | `static void close(String label, double actual, double expected, double tol)` |  |
| 84 | 1 | `static boolean near(double a, double b)` |  |
| 86 | 3 | `static boolean refused(Runnable r)` |  |
| 90 | 1 | **type** `interface Section` |  |
| 90 | 1 | `void run() throws Exception` _(in ParkingCheck.Section)_ |  |
| 93 | 11 | `static void section(String title, Section s)` | A section that throws is a FAIL, and the next one still runs. |
| 114 | 3 | `static HousingForms.Form form(String code)` |  |
| 117 | 3 | `static HousingRecipe.Dwelling dwelling(String code, String id)` |  |
| 120 | 1 | `static HousingInventory.Key key(String code, String dwelling)` |  |
| 123 | 9 | `static List<HousingInventory.Stock> stock(long structures, String...codes)` | The stock rows of these forms, this many standing structures of each. |
| 139 | 3 | `static Parking.Need need(String cell, String code, String dw, double count, double households, double p, double slack)` |  |
| 143 | 3 | `static void alloc(Parking par, List<HousingInventory.Stock> stock, List<Parking.Need> needs, List<Parking.Lease> incumbents, in...` |  |
| 147 | 3 | `static double anchorOf(String code)` |  |
| 151 | 5 | `static double bays(Parking par, String cell)` |  |
| 160 | 11 | `static double[] bruteExact(int k, double p, double ePrivate, double eIncluded)` | Every car subset of k households, weighted: the definition the model's binomial sums must equal. |
| 172 | 9 | `static double[] brute(double m, double p, double ePrivate, double eIncluded)` |  |
| 182 | 10 | `static double bruteAddedExact(int k, double p, double e)` |  |
| 193 | 7 | `static double bruteAdded(double m, double p, double e)` |  |
| 203 | 26 | `public static void main(String[] args)` | ---------------------------------------------------------------- main |
| 232 | 50 | `static void doors()` | ---------------------------------------------------------------- 1 |
| 285 | 41 | `static void capitals()` | ---------------------------------------------------------------- 2 |
| 329 | 65 | `static void billing()` | ---------------------------------------------------------------- 3 |
| 397 | 20 | `static void reservation()` | ---------------------------------------------------------------- 4 |
| 420 | 62 | `static void fullAndEmpty()` | ---------------------------------------------------------------- 5 |
| 487 | 13 | `static double[] path(List<HousingInventory.Stock> st, double p, IntToDoubleFunction carry, double slack)` | 24 months of one cell's need against a C08 pool, each month's incumbents the last month's leases: {month 0 ask, ask after, lowest ask, last demand, most bays priced out in a month}. |
| 503 | 61 | `static void fractions()` | ---------------------------------------------------------------- 6 |
| 566 | 6 | `static void identity(String label, Parking.Pool p)` | S = I + L + V with every term nonnegative. |
| 575 | 47 | `static void incumbents()` | ---------------------------------------------------------------- 7 |
| 624 | 5 | `static boolean refusedFree(List<HousingInventory.Stock> st, Parking.Lease ghost)` | Whether an incumbent on a home that is not in the stock leaves no lease behind. |
| 632 | 51 | `static void common()` | ---------------------------------------------------------------- 8 |
| 687 | 22 | `static Parking busy()` | A parking state with every kind of thing in it: four pools, leases, a common account, the counters. |
| 710 | 16 | `static boolean sameBits(Parking.State a, Parking.State b)` |  |
| 727 | 70 | `static void saves()` |  |
| 820 | 1 | `static double fig(double v)` |  |
| 821 | 1 | `static double ratio(double a, double b)` |  |
| 822 | 1 | `static String codeOf(int recipe)` |  |
| 824 | 1 | `static BuildingsTemplate template(Game g, String code)` |  |
| 827 | 5 | `static void hold(Game g)` | Business investment and the auto-builder held, as HousingMarketCheck.holdHousingFixture holds a city's stock still. |
| 834 | 8 | `static Game city(String label)` | Today's city: the probe village with its depot and market, held, with the cash, the ground and Real Estate's equity a fixture builds on. |
| 844 | 6 | `static boolean build(Game g, String code, long n, boolean standing)` | An order for n of a form's structures, standing at once or through the gates (the depot, the crews and the cash). |
| 852 | 8 | `static void keepOnly(Game g, String code)` | Every housing form but this one retired, its ground released, as loadedDoorCensus clears a city for its fixture. |
| 862 | 4 | `static long standing(Game g, String code)` | The structures of a form standing, and on site: the most of its dwellings' stock rows, which each carry the whole stack. |
| 866 | 4 | `static long onSite(Game g, String code)` |  |
| 872 | 3 | `static void motorise(Game g, double perHousehold)` | Households brought up to this many cars each: the premise a section states, held before each month it strikes the bays on. |
| 877 | 7 | `static void play(Game g, double cars)` | One month, the game's own reports out of the log, the households motorised first when a section says how many cars. |
| 885 | 5 | `static double carsOf(Game g)` |  |
| 891 | 3 | `static double parkingLet(Game g)` |  |
| 896 | 8 | `static void audits(Game g)` | HousingMarketCheck.audits: the pools' and the households' residual of the month within the money audit's tolerance. |
| 907 | 41 | `static void played()` | ---------------------------------------------------------------- 10 |
| 951 | 53 | `static void commonPool()` | ---------------------------------------------------------------- 11 |
| 1007 | 54 | `static void construction()` | ---------------------------------------------------------------- 12 |
| 1064 | 33 | `static void shortage()` | ---------------------------------------------------------------- 13 |
| 1100 | 35 | `static void titles()` | ---------------------------------------------------------------- 14 |
| 1138 | 49 | `static void allocated()` | ---------------------------------------------------------------- 15 |
| 1190 | 61 | `static void reload() throws Exception` | ---------------------------------------------------------------- 16 |
| 1254 | 1 | `static String money(double v)` | ---------------------------------------------------------------- 17 |
| 1256 | 1 | `static double dollars(double v)` | A model money figure (thousands at the founding price level) in present-day dollars. |
| 1263 | 48 | `static Game grow(String label, double cars, int[] marks, StringBuilder md, String title)` | The city of the measurements: today's village with the auto-builder ON and its investment free (unlike the other fixtures), run for the months, a snapshot at each of the marks. |
| 1313 | 20 | `static double[] priced(Game g, double x)` | Bays let and the bills at the pool's ask, the needs' slack divided by x, on a copy of the city's pools with no incumbents. |
| 1334 | 31 | `static void measurements() throws Exception` |  |
| 1366 | 22 | `static String recipeTable(Game g)` |  |
| 1389 | 41 | `static String sensitivity(Game g)` |  |
| 1431 | 27 | `static String occupancy(Game g)` |  |

