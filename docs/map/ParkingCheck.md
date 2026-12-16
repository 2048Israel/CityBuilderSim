# ParkingCheck.java - 2,128 lines · 83 methods · 17 constants · harnesses

`ham/citybuildersim/ParkingCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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
>  18. A BAY BOOKED ON A CELL WITH NO HOUSEHOLDS LEFT is unsettled rent, whole (REV-RES4): the cell held a lease at the clearing and
>      its households fell to exactly none before the settlement; Real Estate books its share of the whole bill regardless.
>  19. THE COMMON ACCOUNTS EARN THE BANK'S INTEREST, PRO RATA TO THEIR CASH (REV-RES4 4): credited to each pool in proportion to what it
>      holds, recorded per pool as the month's figure, reset in a month that pays none, saved, redenominated and refused when not finite.
>  20. A TRUST ACCOUNT IS A BANK DEPOSIT (REV-RES4 4), not Real Estate's cash to spend: the sector deposits, M2 and the bank's own base
>      carry it, and the interest the bank pays on the sectors' deposits is conserved between the sectors' tills and the accounts, split
>      at the base the bank charged it on, none of the accounts' share going to Real Estate.
>  21. THE SAVE SCALES (ScaleCheck.scale(), the study's copy at K times): the copy loads with its parking accepted, the pools' bays, bills, cash
>      and cars, the leases, the cars counted by reason and the month's parking billed are K times, the asks, shares and the next car's fee are
>      the city's own, and each pool's receipts are still exactly its scaled leases' bills.
>  22. A CELL'S BILL IS ITS LEASES' BILLS, READ BARE (KT4): billFor() reads sums struck once a list of leases, and after everything that puts
>      another list in force - a month's allocation, a snapshot, none, a reset, a redenomination - every cell reads, to the bit, what a scan of
>      the leases in force adds up to. A played city's every household cell does too, each month (section 10).
> 
> Every fixture CAUSES its condition: the cars come from the probability handed to door(), the full pool from needs that pass
> its lettable bays, the shortage from a pool with nothing to let.

**Uses:** [Parking](Parking.md) (346), [Game](Game.md) (49), [HousingInventory](HousingInventory.md) (43), [HousingForms](HousingForms.md) (26), [Household](Household.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (10), [HouseholdBalance](HouseholdBalance.md) (10), [GameFiles](GameFiles.md) (10), [HousingRecipe](HousingRecipe.md) (7), [MoneyAudit](MoneyAudit.md) (7), [RealEstate](RealEstate.md) (6), [Sectors](Sectors.md) (4), [HomeMarket](HomeMarket.md) (4), [PriceLevel](PriceLevel.md) (3), [FamilyModel](FamilyModel.md) (2), [LongPlaytest](LongPlaytest.md) (2), [Sector](Sector.md) (2), [SaveWriter](SaveWriter.md) (2), [BuildingsStacks](BuildingsStacks.md) (1), [EconomyManager](EconomyManager.md) (1), [HousingChoice](HousingChoice.md) (1), [HousingMarket](HousingMarket.md) (1), [ScaleCheck](ScaleCheck.md) (1)

**Used by (5):** [HomeMarketCheck](HomeMarketCheck.md), [HousingViewCheck](HousingViewCheck.md), [PackageCheck](PackageCheck.md), [RES5Check](RES5Check.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 122 | `ParkingCheck.STRUCTURE` | `1e6, LAND = 2e5` | A structure's capital and its land, in the model's money: every form's partition is taken at this scale. |
| 124 | `ParkingCheck.RICH` | `1e12` | A budget no ask passes: the households that can pay whatever the pool asks. |
| 126 | `ParkingCheck.CATALOGUE` | `1e-4` | The catalogue's $m figures are printed to three decimals (5.600 on 47.988): a relative miss of 1e-4 is inside what it states. |
| 147 | `ParkingCheck.CAPS` | `id -> { HousingForms.Form f = HousingForms.of(id); return f = = null ? null :...` |  |
| 151 | `ParkingCheck.NO_CARRY` | `id -> 0` |  |
| 976 | `ParkingCheck.BILLED` | `{ "B", "B2", "D", "D#sharing", "D#sharing#b", "E", "E#x", "E#x#y", "X", "", n...` | The cells section 22 reads: one with leases of two homes, one whose name only opens with another's, a sharing cell and its owner, a name of two '#', its owners, and cells with none. |
| 1032 | `ParkingCheck.ENDOWMENT` | `2_000_000 * PriceLevel.FACTOR` | Two billion present-day dollars of fixture equity: HousingMarketCheck's endowment for a city, given before its first audit opens. |
| 1034 | `ParkingCheck.CARS` | `.6` | The cars per household a motorised fixture holds its households at, since a village's own cars come slowly: the premise of the leasing sections. |
| 1036 | `ParkingCheck.ALL_CARS` | `1` | Every household with a car: the premise of the shortage and the construction sections, where the cars must pass the bays. |
| 1038 | `ParkingCheck.MOST_MONTHS` | `60` | The most months a stack ordered through the gates is waited for before its section calls the fixture failed. |
| 1040 | `ParkingCheck.MULTIPLES` | `{.5, 1, 1.5, 2 }` | The ask multiples the fee sensitivity prices the last month at. |
| 1042 | `ParkingCheck.REPORT` | `java.nio.file.Path.of("target", "RES4-parking-report.md")` | Where the measurements are written. |
| 1044 | `ParkingCheck.QUIET` | `new PrintStream(new OutputStream() { @ Override public void write(int b) { } ...` | A stream the game's own monthly reports are written to, so the log keeps the harness's lines. |
| 1049 | `ParkingCheck.FIGURES` | `new ArrayList<>()` | Every figure the measurements print, to be asserted finite. |
| 1759 | `ParkingCheck.BANK_CAPITAL` | `400_000` | The capital the village's bank is given in trustDeposits(): enough, placed at the policy rate, that its margin pays the deposit rate it chooses. |
| 1828 | `ParkingCheck.POOL_EXTENSIVE` | `java.util.Set.of("structures", "supply", "included", "privateBays", "privateU...` | The pool figures that grow with the city (bays, bills, cash, cars): ScaleCheck.scale() multiplies them by K. |
| 1832 | `ParkingCheck.POOL_INTENSIVE` | `java.util.Set.of("recipe", "ask", "anchor", "commonShare", "billedShare")` | ...and the ones that are a price, a share or a name, which it leaves. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 81 | `static int fails` |  |
| 83 | `static int checks` | The checks made so far: each section says how many it made. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 79 | 2050 | **type** `public class ParkingCheck` | The aggregate parking model: pools, rights, leases and their bills (RES4, slice 1: the model's own sections, each on a synthetic fixture built from the recipes; no Game). |
| 85 | 5 | `static void check(String label, boolean ok)` |  |
| 91 | 6 | `static void close(String label, double actual, double expected, double tol)` |  |
| 98 | 1 | `static boolean near(double a, double b)` |  |
| 100 | 3 | `static boolean refused(Runnable r)` |  |
| 104 | 1 | **type** `interface Section` |  |
| 104 | 1 | `void run() throws Exception` _(in ParkingCheck.Section)_ |  |
| 107 | 11 | `static void section(String title, Section s)` | A section that throws is a FAIL, and the next one still runs. |
| 128 | 3 | `static HousingForms.Form form(String code)` |  |
| 131 | 3 | `static HousingRecipe.Dwelling dwelling(String code, String id)` |  |
| 134 | 1 | `static HousingInventory.Key key(String code, String dwelling)` |  |
| 137 | 9 | `static List<HousingInventory.Stock> stock(long structures, String...codes)` | The stock rows of these forms, this many standing structures of each. |
| 153 | 3 | `static Parking.Need need(String cell, String code, String dw, double count, double households, double p, double slack)` |  |
| 157 | 3 | `static void alloc(Parking par, List<HousingInventory.Stock> stock, List<Parking.Need> needs, List<Parking.Lease> incumbents, in...` |  |
| 161 | 3 | `static double anchorOf(String code)` |  |
| 165 | 5 | `static double bays(Parking par, String cell)` |  |
| 174 | 11 | `static double[] bruteExact(int k, double p, double ePrivate, double eIncluded)` | Every car subset of k households, weighted: the definition the model's binomial sums must equal. |
| 186 | 9 | `static double[] brute(double m, double p, double ePrivate, double eIncluded)` |  |
| 196 | 10 | `static double bruteAddedExact(int k, double p, double e)` |  |
| 207 | 7 | `static double bruteAdded(double m, double p, double e)` |  |
| 217 | 31 | `public static void main(String[] args)` | ---------------------------------------------------------------- main |
| 251 | 50 | `static void doors()` | ---------------------------------------------------------------- 1 |
| 304 | 41 | `static void capitals()` | ---------------------------------------------------------------- 2 |
| 348 | 65 | `static void billing()` | ---------------------------------------------------------------- 3 |
| 416 | 20 | `static void reservation()` | ---------------------------------------------------------------- 4 |
| 439 | 62 | `static void fullAndEmpty()` | ---------------------------------------------------------------- 5 |
| 506 | 13 | `static double[] path(List<HousingInventory.Stock> st, double p, IntToDoubleFunction carry, double slack)` | 24 months of one cell's need against a C08 pool, each month's incumbents the last month's leases: {month 0 ask, ask after, lowest ask, last demand, most bays priced out in a month}. |
| 522 | 61 | `static void fractions()` | ---------------------------------------------------------------- 6 |
| 585 | 6 | `static void identity(String label, Parking.Pool p)` | S = I + L + V with every term nonnegative. |
| 594 | 101 | `static void incumbents()` | ---------------------------------------------------------------- 7 |
| 697 | 5 | `static boolean refusedFree(List<HousingInventory.Stock> st, Parking.Lease ghost)` | Whether an incumbent on a home that is not in the stock leaves no lease behind. |
| 705 | 51 | `static void common()` | ---------------------------------------------------------------- 8 |
| 760 | 27 | `static Parking busy()` | A parking state with every kind of thing in it: four pools, leases, a common account, the counters. |
| 788 | 17 | `static boolean sameBits(Parking.State a, Parking.State b)` |  |
| 806 | 154 | `static void saves()` |  |
| 964 | 6 | `static double bareBill(Parking par, String cell, double count)` | What a cell's leases bill over its doors, read bare: every lease in force scanned, as billFor() did before KT4. |
| 971 | 3 | `static boolean sameBill(Parking par, String cell, double count)` |  |
| 979 | 12 | `static int bareBillsOf(String when, Parking par)` | Every cell of BILLED reads its leases bare; says how many of them bill anything. |
| 996 | 32 | `static void bareBills()` | Held figures are proved by what can change them: the sums are warmed on the leases in force, each act puts other leases in force, and the same cells are read again. |
| 1051 | 1 | `static double fig(double v)` |  |
| 1052 | 1 | `static double ratio(double a, double b)` |  |
| 1053 | 1 | `static String codeOf(int recipe)` |  |
| 1055 | 1 | `static BuildingsTemplate template(Game g, String code)` |  |
| 1058 | 5 | `static void hold(Game g)` | Business investment and the auto-builder held, as HousingMarketCheck.holdHousingFixture holds a city's stock still. |
| 1071 | 5 | `static Game ownerFreeCity(String label)` | The probe village as RES4 asserts it: no household buys a home from its first month (HomeMarket.startsBuying off while the village is built, HomeMarket.setHouseholdBuying(false) after). |
| 1078 | 4 | `static Game ownerFree(Game g)` | A loaded or rebuilt city's market, which starts buying again (nothing of it is saved): off, for a fixture that plays months as RES4's. |
| 1084 | 8 | `static Game city(String label)` | Today's city: the probe village with its depot and market, held, with the cash, the ground and Real Estate's equity a fixture builds on. |
| 1094 | 6 | `static boolean build(Game g, String code, long n, boolean standing)` | An order for n of a form's structures, standing at once or through the gates (the depot, the crews and the cash). |
| 1102 | 8 | `static void keepOnly(Game g, String code)` | Every housing form but this one retired, its ground released, as loadedDoorCensus clears a city for its fixture. |
| 1112 | 4 | `static long standing(Game g, String code)` | The structures of a form standing, and on site: the most of its dwellings' stock rows, which each carry the whole stack. |
| 1116 | 4 | `static long onSite(Game g, String code)` |  |
| 1122 | 3 | `static void motorise(Game g, double perHousehold)` | Households brought up to this many cars each: the premise a section states, held before each month it strikes the bays on. |
| 1127 | 1 | `static String slot(String cell, HousingInventory.Key home)` | A cohort's place in (cell, home) order. |
| 1129 | 3 | `static Parking.Lease both(Parking.Lease a, Parking.Lease b)` |  |
| 1134 | 7 | `static void play(Game g, double cars)` | One month, the game's own reports out of the log, the households motorised first when a section says how many cars. |
| 1142 | 5 | `static double carsOf(Game g)` |  |
| 1148 | 3 | `static double parkingLet(Game g)` |  |
| 1153 | 8 | `static void audits(Game g)` | HousingMarketCheck.audits: the pools' and the households' residual of the month within the money audit's tolerance. |
| 1164 | 53 | `static void played()` | ---------------------------------------------------------------- 10 |
| 1220 | 57 | `static void commonPool()` | ---------------------------------------------------------------- 11 |
| 1280 | 54 | `static void construction()` | ---------------------------------------------------------------- 12 |
| 1337 | 42 | `static void shortage()` | ---------------------------------------------------------------- 13 |
| 1381 | 48 | `static void fundedShortage(Game g, Parking live, List<Parking.Need> rawNeeds, int recipe)` | A separate funding counterfactual on copies; no original city budget, car or book is changed. |
| 1432 | 35 | `static void titles()` | ---------------------------------------------------------------- 14 |
| 1470 | 49 | `static void allocated()` | ---------------------------------------------------------------- 15 |
| 1522 | 86 | `static void reload() throws Exception` | ---------------------------------------------------------------- 16 |
| 1613 | 5 | `static ToDoubleFunction<Household> outsideCensusOf(HouseholdBalance hb) throws Exception` | The census of the cells the family matrix does not hold, as Game wired it: HouseholdBalance keeps it private, so a fixture that holds a cell at none for a month reads it back. |
| 1628 | 46 | `static void emptyCell() throws Exception` | REV-RES4 1: a cell holding a lease whose households fall to exactly none before the settlement. |
| 1676 | 7 | `static Household emptyCellTarget(HouseholdBalance hb, Parking par, int recipe)` | The cell outside the family matrix with the largest bay bill, of those leasing in a recipe's pool (any pool at -1), or null. |
| 1685 | 5 | `static int leasedRecipe(Parking par, String key)` | The recipe of the pool a cell's last lease stands in, or -1. |
| 1698 | 31 | `static void trustInterest()` | REV-RES4 4: the bank's interest on the common accounts' deposits is credited to each pool in proportion to its cash (a pool with none earns none), recorded per pool as the month's commonInterest, and a month that pays... |
| 1733 | 5 | `static double sectorsInCredit(Game g)` | What the sectors are in credit for (an overdraft is a loan, not a negative deposit): Game.getSectorDeposits() less the trust. |
| 1740 | 6 | `static void relative(String label, double actual, double expected)` | A figure against the model's to a part in a billion of the figure, with no absolute floor: the interest a trust account earns is a few cents. |
| 1748 | 9 | `static void refreshBank(Game g)` | The press's refresh of the bank's book (Game.refreshBank(), private), as the end of the month leaves the stocks: what a load re-reads. |
| 1769 | 55 | `static void trustDeposits()` | REV-RES4 4: a condominium's reserve is a bank deposit, so the parking pools' common accounts are in the sector deposits (and so M2) and in the bank's own base, though not Real Estate's cash to spend. |
| 1835 | 3 | `static boolean times(double actual, double was, long k)` | A quantity K times another, to a part in a billion. |
| 1846 | 71 | `static void scaled() throws Exception` | ScaleCheck.scale() on a city with parking: its copy K times over (the study's method) loads, the bays, bills, cash and cars of the pools, the leases and the cars counted by reason are K times, the asks, shares and the... |
| 1920 | 1 | `static String money(double v)` | ---------------------------------------------------------------- 17 |
| 1922 | 1 | `static double dollars(double v)` | A model money figure (thousands at the founding price level) in present-day dollars. |
| 1929 | 52 | `static Game grow(String label, double cars, int[] marks, StringBuilder md, String title)` | The city of the measurements: today's village with the auto-builder ON and its investment free (unlike the other fixtures), run for the months, a snapshot at each of the marks. |
| 1983 | 20 | `static double[] priced(Game g, double x)` | Bays let and the bills at the pool's ask, the needs' slack divided by x, on a copy of the city's pools with no incumbents. |
| 2004 | 31 | `static void measurements() throws Exception` |  |
| 2036 | 22 | `static String recipeTable(Game g)` |  |
| 2059 | 41 | `static String sensitivity(Game g)` |  |
| 2101 | 27 | `static String occupancy(Game g)` |  |

