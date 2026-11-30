# HomeMarketCheck.java - 4,706 lines · 157 methods · 17 constants · harnesses

`ham/citybuildersim/HomeMarketCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> Owning a home: the underwriting of a household mortgage, and the sharing of a
> market's homes among the households that can afford more than one (HO1).
> 
> WHY: the old design priced one home per capacity and let each offer's own cap
> count its buyers independently, so two offers could each find "one qualified
> buyer" in the same wealthy tail and sell two homes to the same household. A
> rule that is only right when the cap is looked at one offer at a time hides
> that, so every threshold here is caused from BOTH sides (just under fails,
> just over passes) and every expected value comes from HomeLoan's own
> constants and functions, never a retyped number.
> 
> WHAT THIS HAS TO PROVE (the first seven are slice 1's, 8 to 12 slice 2a's; the rest are named
> here so that later slices add them to this file and not to a new one):
> 
>   1. THE THRESHOLDS FROM BOTH SIDES: the annuity, the minimum down payment,
>      the insured line, each premium band's edge, the amortization surcharge,
>      GDS, TDS and the stress rate (the two points bind where the contract
>      rate would pass).
>   2. FULL-FEE CASH FAILURE DESPITE A HALF-FEE CREDIT PASS: GDS and TDS count
>      half a condominium fee, the cash test all of it, and a house's heat
>      counts in GDS while an apartment's does not, so nothing is counted twice.
>   3. THE FINANCED PREMIUM: the loan is the base and its premium, and both
>      payments are struck on that loan; the premium is never paid in cash.
>   4. THE SHARED WEALTHY TAIL: when one household is the only one who can
>      afford either of two homes, they sell ONE home, not two.
>   5. SPLIT AND MERGE: a cell cut in two sells what the cell sells; regions
>      with identical tiers merge, and identical offers share their buyers.
>   6. 1000x SCALING: a thousand times the households and the homes is a
>      thousand times the sales and no more records.
>   7. NO LOOP-ORDER BIAS: the shares among askers do not depend on the order.
>   8. (slice 2a) POSITIONS FOLLOW HOUSEHOLDS: an ageing on or a moving up carries
>      the cell's average of every field, the source keeps its own, the city's
>      totals are conserved.
>   9. DEATH: a household dying alone leaves its homes to the estate capture with
>      their source cell and none reaches the heirs; a partner's death keeps them.
>  10. LEAVING: leavers, bankrupt leavers, an emptied cell and what no cell claims
>      go to the outbound capture; for every kind and field, cells + captures
>      is what was held, in every flow at once.
>  11. COUNT SCALING AND MERGE: a thousand times the households is the same
>      positions, a thousand times the captures, no more records; two positions
>      of one kind in one cell are one row.
>  12. SAVE, RESTORE AND THE CENSUS COPY: the rows round-trip and a bad one is
>      refused whole; the housing quote carries the owners and captures nothing;
>      a purchase, a default and a sum of cash move exactly what they say.
>  13. (slice 3) THE BANK'S HOME BOOK: the home mortgages sit inside the households' book,
>      the uninsured weigh RISK_UNINSURED_MORTGAGE and the insured nothing; the rate, the
>      room, the month's lending, repayment and loss each move cash, the counters, income
>      and equity exactly once; the held books, the month's lines, a reset and a
>      redenomination carry them.
>  14. (slice 4a) REAL ESTATE'S SIDE: the carry told into its five parts to the bit; the homes
>      it no longer owns taken off its roll, its tax and its books by exactly the share
>      of that template's structure and land, and nowhere else; the principal it prepays
>      off its mortgages and no other loan, pro rata, to the cash; the closed homes'
>      share a sale with a prepayment leaves right; and no home retired for money.
>  15. (slice 4b1) UNIT CHARGES: each part of a structure's carry (tax, repairs, staff, power, water) is charged once, to a home, a title,
>      Real Estate or the facility; the tax is the per-home part of what Real Estate's roll no longer carries.
>  16. V_L AND THE QUOTE: V_L is the capital at the anchor, full occupancy and the neutral rate and moves with the ask, the occupancy and
>      the policy rate; the quote steps stickily; Real Estate lists only above V_L, at the pace, never past its stock.
>  17. ONE CLOSING: titles once, cash conserved to the cent, the premium financed and paid once, Real Estate's debt prepaid first, the
>      position's fields; a partial sale, the last home of a class, a refusal that changes nothing, a seller that cannot fund its sale.
> ... (30 more lines in the source)

**Uses:** [HomeMarket](HomeMarket.md) (455), [HomeLoan](HomeLoan.md) (184), [HousingInventory](HousingInventory.md) (132), [Game](Game.md) (96), [Household](Household.md) (91), [Bank](Bank.md) (77), [FamilyStructure](FamilyStructure.md) (64), [PayTier](PayTier.md) (58), [HouseholdBalance](HouseholdBalance.md) (48), [ParkingCheck](ParkingCheck.md) (27), [HouseholdFlowCheck](HouseholdFlowCheck.md) (22), [EconomyManager](EconomyManager.md) (21), [BuildingsTemplate](BuildingsTemplate.md) (18), [Parking](Parking.md) (14), [HousingChoice](HousingChoice.md) (12), [MoneyAudit](MoneyAudit.md) (12), [SectorStatements](SectorStatements.md) (10), [WorkingHousehold](WorkingHousehold.md) (9), [BusinessDebtManager](BusinessDebtManager.md) (7), [HousingMarket](HousingMarket.md) (7), [CellSpread](CellSpread.md) (6), [RealEstate](RealEstate.md) (5), [UnemployedHousehold](UnemployedHousehold.md) (4), [FamilyModel](FamilyModel.md) (4), [BuildingManager](BuildingManager.md) (4), [HousingForms](HousingForms.md) (4), [RetiredHousehold](RetiredHousehold.md) (4), [Mortgage](Mortgage.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [HousingRecipe](HousingRecipe.md) (3)... and 12 more

**Used by (1):** [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 248 | · 1. the annuity |
| 275 | · 2. the down payment and the insurance |
| 324 | · 3. GDS, TDS and the stress test |
| 373 | · 4. the cash test counts the whole fee |
| 425 | · 5. the financed premium |
| 459 | · 6. the regions of a cell |
| 536 | · 7. split, merge, scale and order |
| 646 | 8 to 12: the homes households own, as positions that move with the people |
| 1414 | 13: the bank's home book |
| 1740 | 14: Real Estate's side of an owned home (slice 4a) |
| 2049 | 15 to 20: the market for the homes households own (slice 4b1) |
| 3029 | 21 to 25: the households' search for a home (slice 4b2) |
| 3702 | 26: the month, live (slice 4c1) |
| 3862 | 27 and 28: the owners in the renters' clearing, and the city that crosses a save |
| 4084 | 29: the market's cost |
| 4322 | 30: the quote waits at the lender's value |
| 4531 | 31: the books explain the homes' cash |
| 4593 | 32: a home waiting for a buyer still owes its loan, and what owners reimburse pays no sales tax |
| 4636 | 33: a home a family owns is not the landlords' to sell to the city, and no demolition takes it |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 121 | `HomeMarketCheck.EPS` | `1e-6` | A millionth: how far under or over a line a fixture puts itself. |
| 123 | `HomeMarketCheck.RATE` | `.05` | The contract rate of the fixtures. |
| 124 | `HomeMarketCheck.AM` | `HomeLoan.AMORTIZATION_MONTHS` |  |
| 125 | `HomeMarketCheck.TOP` | `HomeLoan.DOWN_TIERS.length - 1` |  |
| 166 | `HomeMarketCheck.CELL` | `buyer(12_000, 8_500, 2_000, 300, 100_000)` |  |
| 648 | `HomeMarketCheck.HOUSE` | `new HomeKey(1, "house", true)` |  |
| 649 | `HomeMarketCheck.CONDO` | `new HomeKey(2, "condo", false)` |  |
| 650 | `HomeMarketCheck.KINDS` | `{ HOUSE, CONDO }` |  |
| 651 | `HomeMarketCheck.FIELD` | `{ "homes", "basis", "balance", "rate weight", "months weight", "behind", "owe...` |  |
| 654 | `HomeMarketCheck.TOL` | `1e-9` | How close an average times a count, and back, must come: far inside any figure a position holds. |
| 757 | `HomeMarketCheck.AGEING_SENIORS` | `40, AGEING_ELDERS = 20, AGE_ON =.25` |  |
| 1417 | `HomeMarketCheck.BANK_SECTOR` | `9_000_000, BANK_CARDS = 500_000, BANK_INSURED = 500_000, BANK_UNINSURED = 1_0...` | What the fixtures' banks are owed: by the businesses, on the families' cards, and on home mortgages insured and not. |
| 1419 | `HomeMarketCheck.BANK_SAVINGS` | `100_000_000` | What the city has banked with a fixture's bank, so much that its funding does not bind unless a fixture says so. |
| 1421 | `HomeMarketCheck.HOME_LEND` | `250_000, HOME_PRINCIPAL = 120_000, HOME_INTEREST = 7_000, HOME_LOSS = 40_000,...` | The month's loan, the owners' payment on principal and in interest, a loss, and the families' allowance the cards' loss draws on. |
| 2051 | `HomeMarketCheck.RE_OWNER` | `HousingInventory.Owner.REAL_ESTATE, HH_OWNER = HousingInventory.Owner.HOUSEHOLD` |  |
| 2052 | `HomeMarketCheck.LANDLORD_YIELD` | `ham.citybuildersim.sectors.RealEstate.LANDLORD_YIELD` |  |
| 2838 | `HomeMarketCheck.GSON` | `new com.google.gson.Gson()` | ---- 20 ---- |

## Fields (state)

| line | field | says |
|---:|---|---|
| 117 | `static int fails` |  |
| 118 | `static int checks` |  |
| 3864 | `static String richCell` |  |
| 3865 | `static double cheapestQuote` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 115 | 4592 | **type** `public class HomeMarketCheck` | Owning a home: the underwriting of a household mortgage, and the sharing of a market's homes among the households that can afford more than one (HO1). |
| 127 | 5 | `static void check(String label, boolean ok)` |  |
| 133 | 7 | `static void close(String label, double actual, double expected, double tol)` |  |
| 141 | 4 | `static void section(String title)` |  |
| 146 | 8 | `static boolean refused(double down)` |  |
| 156 | 4 | `static Buyer buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean)` | A cell's mean household with the savings mean the fixture chooses. |
| 162 | 3 | `static Buyer rich(double gross, double takeHome, double essentials, double otherDebt)` | A cell whose income tests, not its savings, decide (savings are far beyond any price). |
| 168 | 5 | `static double total(List<Region> rs)` |  |
| 175 | 5 | `static double marginal(List<Region> rs, int k)` | The share of the cell that can afford offer k, summed over the regions that hold it. |
| 184 | 5 | `static double savingsShare(Buyer b, double lo, double hi)` | The staircase closed forms below are the harness's own: they cut the cell by tiers pair by pair and never by the bands regions() cuts, so the two agree only if the partition is right. |
| 190 | 3 | `static double incomeShareAbove(Buyer b, double u)` |  |
| 194 | 3 | `static double nextSavings(Tier[] t, int i)` |  |
| 199 | 7 | `static double single(Buyer b, Tier[] t)` | P(offer affordable): per tier, the savings band it owns times the incomes at or above its threshold. |
| 208 | 11 | `static double both(Buyer b, Tier[] a, Tier[] c)` | P(both offers affordable): per pair of tiers, the savings where both tiers hold times the incomes both need. |
| 221 | 12 | `static List<Request> requestsOf(List<Region> rs, double households)` | One request per region: its households, asking every offer its tier reaches, lowest index first. |
| 234 | 5 | `static double[] listingTotals(double[][] got, int listings)` |  |
| 240 | 5 | `static double sum(double[] a)` |  |
| 246 | 399 | `public static void main(String[] args)` |  |

### 8 to 12: the homes households own, as positions that move with the people (lines 646-1413)

| line | len | member | says |
|---:|---:|---|---|
| 660 | 7 | `static HomePosition holding(double homes, double k)` | A position per household: `homes` is the share owning, the arrears are a quarter of the homes, and every other field is its own multiple of k, so a field read as another's cannot come out right. |
| 668 | 4 | `static double got(Household c, HomeKey key, int f)` |  |
| 674 | 5 | `static double heldOf(HouseholdBalance b, HomeKey key, int f)` | The city's total of one field of one kind: each cell's per household figure times its households. |
| 680 | 5 | `static double flowOf(List<HomeFlow> flows, HomeKey key, int f)` |  |
| 686 | 5 | `static double[][] snapshot(HouseholdBalance b)` |  |
| 693 | 8 | `static void conserved(String what, double[][] before, HouseholdBalance b, List<HomeFlow> estate, List<HomeFlow> outbound)` | For every kind and every field: what the cells hold now, with what the estates and the leavers took, is what they held. |
| 702 | 3 | `static boolean near(double a, double b)` |  |
| 707 | 5 | `static boolean positionIs(HomePosition p, HomePosition expect, double n)` | True when every field of `p` is `expect` times `n`, to the tolerance. |
| 713 | 5 | `static boolean sameExactly(HomePosition a, HomePosition b)` |  |
| 720 | 4 | `static HomePosition copyOf(Household c, HomeKey key)` | What a cell's one kind of position was, to compare against later: a copy, or null for none. |
| 725 | 4 | `static HomeFlow flowFor(List<HomeFlow> flows, String cell, HomeKey key)` |  |
| 730 | 8 | `static boolean refusedIAE(Runnable r)` |  |
| 739 | 11 | `static boolean sameRows(List<HomeRow> a, List<HomeRow> b)` |  |
| 751 | 5 | `static int records(HouseholdBalance b)` |  |
| 760 | 13 | `static Town ageingTown(double s, Household[] cellsOut)` | Seniors living alone, a quarter of whom age on into elders who already own a house: the destination holds a kind the source has and a kind it has not. |
| 775 | 61 | `static void positionsFollowHouseholds()` | ---- 8 ---- |
| 838 | 95 | `static void death()` | ---- 9 ---- |
| 935 | 38 | `static Town mixTown(double s)` | The mixed city of HouseholdFlowCheck's section 6, every count times s, with homes in most of its cells and a card bankruptcy in one. |
| 975 | 118 | `static void leaving()` | ---- 10 ---- |
| 1095 | 72 | `static void countScaling()` | ---- 11 ---- |
| 1169 | 206 | `static void saveRestoreAndCensus()` | ---- 12 ---- |
| 1376 | 8 | `static boolean tierRefused(double down)` |  |
| 1385 | 6 | `static boolean allHold(List<Region> rs)` |  |
| 1392 | 8 | `static boolean masksAgree(List<Region> rs)` |  |
| 1401 | 5 | `static boolean withinSupply(double[][] got, double[] supply)` |  |
| 1407 | 6 | `static boolean withinQuantity(double[][] got, List<Request> requests)` |  |

### 13: the bank's home book (lines 1414-1739)

| line | len | member | says |
|---:|---:|---|---|
| 1424 | 6 | `static void strike(Bank bank, double sector, double cards, double insured, double uninsured, double savings)` | Game.refreshBank()'s strike on a bank: its books, the families' weighed as it weighs them, and the home mortgages inside them. |
| 1432 | 7 | `static Bank homeBank(double sector, double cards, double insured, double uninsured, double equity, double savings)` | A bank of one branch with no cash, its book funded from abroad down to this equity: what it is owed less what it borrowed. |
| 1441 | 5 | `static Bank homeBankAt(double x, double sector, double cards, double insured, double uninsured, double savings)` | ...at a risk-based capital ratio x of the way from the minimum to the target (past 1 over it, under 0 under the minimum). |
| 1447 | 3 | `static Bank midBank()` |  |
| 1452 | 5 | `static double uninsuredRoom(Bank b)` | The room Bank.homeLendingRoom() is the nearer of, for an uninsured loan: the funding, the capital at the loan's weight, the growth cap. |
| 1458 | 281 | `static void bankHomeBook()` |  |

### 14: Real Estate's side of an owned home (slice 4a) (lines 1740-2048)

| line | len | member | says |
|---:|---:|---|---|
| 1743 | 11 | `static Game reCity(String scratch)` | A founded city with the console quiet while it is built: the narrowest real fixture that has an economy, residential templates, a lender and a bank. |
| 1755 | 1 | `static boolean sameBits(double a, double b)` |  |
| 1758 | 16 | `static double carryAsItWas(Game g, BuildingsTemplate t)` | housingCarry() as it was written before it was split into parts: the harness's own copy of the old expression, off the public readers. |
| 1776 | 8 | **type** `record Books(double assessed, double tax, double under, double billed, double expense, double land, double ...` | What Real Estate's books and roll read, and what any other sector's do, as the sheets are pushed and the tax charged. |
| 1778 | 5 | `boolean sameAs(Books b)` _(in HomeMarketCheck.Books)_ |  |
| 1785 | 11 | `static Books booksOf(Game g)` |  |
| 1798 | 6 | `static ham.citybuildersim.sectors.RealEstate landlordThatClosed(double before, double places)` | A landlord that counted `before` places and then `places` of them, its closed homes' share the difference. |
| 1805 | 243 | `static void realEstatesSide()` |  |

### 15 to 20: the market for the homes households own (slice 4b1) (lines 2049-3028)

| line | len | member | says |
|---:|---:|---|---|
| 2055 | 3 | `static Game homeCity(String label, int structures)` | A city with every housing form built (n structures of each), priced, quoted and pooled as ParkingCheck's allocated() strikes it, on a scratch directory. |
| 2060 | 26 | `static Game homeCity(String label, int structures, java.util.function.Function<Game, List<HousingChoice.Demand>> demand)` | ...its one clearing made on the demand the caller builds from the city (the cells it wants leases for). |
| 2088 | 4 | `static void fullOccupancy(HousingInventory inv, HousingInventory.Key key)` | Real Estate's homes all let: its listings cleared first, since a listing cannot stand on a home that is no longer vacant. |
| 2094 | 8 | `static void lean(Game g)` | Utilities and wages at nothing, so that a home's operating carry is its repairs and its tax and the lender's value is a figure: the anchor rent asks 5.8% a year and no more. |
| 2103 | 1 | `static HomeMarket marketOf(Game g)` |  |
| 2104 | 1 | `static HousingInventory invOf(Game g)` |  |
| 2105 | 1 | `static boolean commonStock(HousingInventory.Stock s)` |  |
| 2108 | 6 | `static HousingInventory.Stock pickClass(Game g, boolean common, double homes, int skip)` | A standing class of a common (or freehold) recipe with at least `homes` vacant homes of Real Estate's, not of recipe `skip`. |
| 2116 | 7 | `static Household workingCell(Game g, int index, double households, double savingsEach)` | The index-th working cell, made n households with this saving each. |
| 2124 | 4 | `static double classCapital(Game g, HousingInventory.Key key)` |  |
| 2129 | 4 | `static double classAsk(Game g, HousingInventory.Key key)` |  |
| 2135 | 7 | `static double phiOf(Game g, HousingInventory.Stock s)` | phi of a standing recipe as the housing market strikes it, and the home's operating carry (1 - phi) w P, without any debt. |
| 2143 | 1 | `static double weightOf(HousingInventory.Stock s)` |  |
| 2145 | 3 | `static double opCarryOf(Game g, HousingInventory.Stock s)` |  |
| 2150 | 3 | `static double normalAskOf(double capital, double op)` | A class's NORMAL ask: the landlords' yield on its capital, or what carries it and the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 2155 | 3 | `static double capOf(double capital, double op, double move)` | The cap rate of the restated V_L: the yield the normal net rent makes on the capital (not under MIN_CAP), plus PASS of the rate move, not under MIN_CAP in all. |
| 2159 | 4 | `static double lenderValue(double ask, double occupancy, double op, double capital, double move)` |  |
| 2169 | 29 | `static void capitalAtTheNormalAsk(Game g, String which)` | V_L at each standing class's NORMAL ask, full occupancy and the neutral rate is the home's capital, whatever the carry: the cap rate is struck on the normal net rent, so a carry over the gross yield (a class that asks... |
| 2200 | 4 | `static void bankRoom(Game g, double need)` | The bank is given the funding to lend `need` as insured home mortgages and then some: its deposits from abroad raised. |
| 2205 | 5 | `static double citySavings(Game g)` |  |
| 2212 | 3 | **type** `record Cash(double savings, double realEstate, double bank, double pending, double treasury)` | Where the cash is: households' savings, Real Estate's till, the bank's cash and what is repaid to it at the settle, the treasury. |
| 2213 | 1 | `double total()` _(in HomeMarketCheck.Cash)_ |  |
| 2216 | 6 | `static Cash cashOf(Game g)` |  |
| 2223 | 6 | `static HomePosition totalPosition(double homes, double price, double loanPerHome, double rate, double owedLoan, double owedFee,...` |  |
| 2230 | 4 | `static HomeMarket.Cohort cohortOf(HomeMarket hm, HomeMarket.Kind kind, String cell, HousingInventory.Key key)` |  |
| 2235 | 4 | `static HomeMarket.Listing listingOf(List<HomeMarket.Listing> ls, HomeMarket.Kind kind, HousingInventory.Key key)` |  |
| 2240 | 4 | `static HomeMarket.Listing realEstateListing(List<HomeMarket.Listing> ls, HousingInventory.Key key, boolean occupied)` |  |
| 2246 | 6 | `static List<HousingInventory.Stock> recipes(Game g)` | Every recipe of the stock, once: its first class's stock row. |
| 2255 | 77 | `static void unitCharges()` | ---- 15 ---- |
| 2335 | 101 | `static void lenderValue()` | ---- 16 ---- |
| 2439 | 127 | `static void closing()` | ---- 17 ---- |
| 2570 | 5 | `static void giveTitles(Game g, HousingInventory.Key key, double n)` | Gives the households n of a class's homes as Real Estate's sold, vacant and then lived in: the titles a position stands on. |
| 2576 | 166 | `static void cohorts()` |  |
| 2746 | 6 | `static void seedPool(Game g, int recipe, double cash)` | Sets what a pool's common account holds, by the pool's own save and load (the only way in: its cash is never set from outside). |
| 2753 | 82 | `static void commonAccount()` |  |
| 2840 | 1 | `static HomeMarket.Snapshot copyOf(HomeMarket.Snapshot s)` |  |
| 2842 | 9 | `static boolean refusedRestore(HomeMarket m, HomeMarket.Snapshot bad)` |  |
| 2853 | 5 | `static Game richMarket(String label, int structures, double scale)` | A market with a class row for every class, a cohort of each kind, an account, and the month's flows: the save's fixture. |
| 2860 | 25 | `static void scenario(Game g, HomeMarket hm, double scale)` | ...on a market of the caller's, so that two scales run on one city: the sums are in homes, so every one of them times `scale`. |
| 2886 | 142 | `static void saveAndScale()` |  |

### 21 to 25: the households' search for a home (slice 4b2) (lines 3029-3701)

| line | len | member | says |
|---:|---:|---|---|
| 3032 | 7 | `static Game buyersCity(String label, int structures, double...counts)` | A city whose first working cells are made `counts` households each, placed by the renters' clearing in the homes they like best: their leases are the tenancy the buyers read. |
| 3040 | 5 | `static Map<Key, Double> tenancy(Game g, String cell)` |  |
| 3046 | 4 | `static HomeMarket.Search searchOf(List<HomeMarket.Search> all, String cell)` |  |
| 3051 | 4 | `static HomeMarket.Group groupOf(HomeMarket.Search s, Key tenancy)` |  |
| 3056 | 5 | `static double seekersOf(HomeMarket.Search s)` |  |
| 3062 | 5 | `static double bought(List<HomeMarket.Purchase> ps)` |  |
| 3069 | 5 | `static double massAt(List<Region> rs, int tier)` | The mass of the regions of ONE offer that buy it at a tier. |
| 3076 | 6 | `static Offer offerFor(Game g, HomeMarket hm, Key k, double price, double cars)` | One home's offer to a buyer: its price and its class's struck charges, with the parking the pool would bill `cars` cars a household. |
| 3084 | 1 | `static HousingChoice.Demand anyone(String cell)` | A household that fits any home: the demand of a synthetic search, so that only the money decides. |
| 3087 | 3 | `static Buyer fixed(double gross, double takeHome, double essentials, double otherDebt, double savings)` | A cell with no spread at all: its savings and its income are what they say, so a line is crossed or it is not. |
| 3091 | 3 | `static HomeMarket.Search lone(String cell, Buyer b, Key tenancy, double seekers)` |  |
| 3096 | 1 | `static HomeMarket.Search anywhere(HomeMarket.Search s)` | The same search, for a household that fits any home. |
| 3098 | 1 | `static HomeMarket.Listing vacantListing(Key k, double left, double price)` |  |
| 3100 | 1 | `static HomeMarket.Listing tenantsListing(Key k, double left, double price)` |  |
| 3103 | 5 | `static HomeMarket.MonthContext knowing(Game g, HomeMarket hm, Collection<Key> keys)` | The month's facts of these classes alone, as a market that held no other: a search weighs the shadow of every class Real Estate holds and does not list, so a fixture about the listings it gives must not have the city'... |
| 3110 | 4 | `static double classHomes(Game g, Key k)` | All the homes of a class, whoever owns them: what the pressure on its quote is read against (SELL_PACE of them a month). |
| 3116 | 4 | `static double pressure(double wanted, double offered, double homes)` | The harness's own pressure: the funded matches sought less the homes offered, over the most of the two and a month's turnover of the class, within -1 and 1. |
| 3122 | 8 | `static void roomy(Game g, double book)` | The game's bank at the middle of its capital band (13's midBank) with a book of about `book`: room to lend, insured and not. |
| 3132 | 6 | `static HousingInventory.Stock pickEmpty(Game g, double vacant)` | A freehold class of Real Estate's with vacant homes and no tenant. |
| 3141 | 114 | `static void tenants()` | ---- 21 ---- |
| 3258 | 98 | `static void outsiders()` | ---- 22 ---- |
| 3360 | 4 | `static double[] buysOne(Game g, HomeMarket hm, HomeMarket.Listing l, Buyer b, double seekers)` | What a cell with no spread buys of one listing: the tier of its one row, or -1 for none, and the quantity of it. |
| 3365 | 67 | `static void thresholds()` |  |
| 3434 | 10 | `static double liveMass(Game g, HomeMarket hm, Household cell, HomeMarket.Listing l, Offer offer, double rate)` | What the live cell asks for of one listing, checked against the kernel's own masses for the buyer the books read: the quantity. |
| 3448 | 1 | **type** `record Pair(Game g, HomeMarket hm, HomeMarket.Listing l, List<HomeMarket.Purchase> ps, Key k, double price,...` | Five households of one cell at the 5% tier (insured) and five of another at the 20% tier (not), each asking for the same vacant listing; the game, the market, the two cells' keys and the asks. |
| 3450 | 14 | `static Pair pair(String label)` |  |
| 3466 | 9 | `static double[] closeAsks(Pair p, java.util.function.Consumer<Game> squeeze)` | What the two cells own after the asks close, the bank's room for each kind beforehand, and the vacant homes the closing consumed. |
| 3476 | 105 | `static void marketMoves()` |  |
| 3585 | 5 | `static Map<String, Double> byListingAndTier(List<HomeMarket.Purchase> ps)` | The purchases summed by listing and tier, whoever asked. |
| 3591 | 5 | `static boolean sameSums(Map<String, Double> a, Map<String, Double> b, double factor)` |  |
| 3597 | 52 | `static void equivalence()` |  |
| 3656 | 39 | `static void considered(Game g, HomeMarket hm, List<Key> keys, Buyer rich)` | A group weighs at most MAX_CONSIDERED offers and its cheapest REAL one is always among them: nineteen offers, six classes at three prices each (a tenth of the class's capital apart, so MAX_LOTS or fewer a class) and o... |
| 3697 | 4 | `static List<HomeMarket.Listing> listingsOf(Game g, List<Key> keys, double scale)` | Three listings of the classes: two vacant (the second a tenth dearer) and the third class's tenants' homes, scarce enough to be rationed, `scale` times as many. |

### 26: the month, live (slice 4c1) (lines 3702-3861)

| line | len | member | says |
|---:|---:|---|---|
| 3705 | 8 | `static void audited(Game g, String when)` | The pools' and the households' residuals of the month just played, within the audit's own tolerance (to the cent). |
| 3715 | 7 | `static double positionHomes(Game g, Key k)` | The homes the households hold in the cells' positions (a position per household times the cell's households), of a class or of every class (null). |
| 3724 | 5 | `static Household biggestOwners(Game g)` | The cell whose households own the most homes. |
| 3730 | 131 | `static void liveMonths()` |  |

### 27 and 28: the owners in the renters' clearing, and the city that crosses a save (lines 3862-4083)

| line | len | member | says |
|---:|---:|---|---|
| 3868 | 19 | `static Game ownerVillage(String label)` | The live village at the start of sections 27 and 28: the quotes lifted so Real Estate lists, one rich working cell, and nobody buying yet. |
| 3889 | 14 | `static Game reloaded(Game g, String why)` | The city saved into its own scratch files (slot 10, never a player's) and loaded into a new game, quietly: a load rebuilds and trades nothing. |
| 3905 | 1 | **type** `record Month(double leased, double rent, double occupied, double owners, double ownersHere, double vacant, ...` | One month's figures of a cell's rentals and of the city's homes. |
| 3907 | 9 | `static Month figuresOf(Game g, String cell)` |  |
| 3918 | 13 | `static double titleBreach(Game g, double gap)` | The titles' invariants of a month: Real Estate's occupied never past what it owns, the households' homes lived in (to the gap), and nobody in an estate's or a leaver's. |
| 3932 | 100 | `static void ownersAndTheClearing()` |  |
| 4033 | 1 | `static String jsonOf(Object o)` |  |
| 4035 | 48 | `static void saveAndLoadLive()` |  |

### 29: the market's cost (lines 4084-4321)

| line | len | member | says |
|---:|---:|---|---|
| 4087 | 1 | `static int lotBound()` | The most cohort lots a class may list: every seller kind at every step of the asking age. |
| 4094 | 34 | `static Game costCity(String label)` | The live village (buyers on) with a market's worth of cohorts the fixture CAUSES: in two classes, estates of three cells, defaults of three cells and two leavers' rows, aged 1, 2, 2 / 4, 5, 8 / 13, 40 so that cohorts ... |
| 4130 | 14 | `static com.google.gson.JsonElement ledger(Game g)` | Every figure the closings move, as one saved-form tree: the market, the positions, the titles, the cash and the debts. |
| 4146 | 23 | `static String differs(com.google.gson.JsonElement a, com.google.gson.JsonElement b, String path)` | The first place two figure trees differ by more than a rounding (a billionth of the figure, a cent's worth at ten million), or null. |
| 4171 | 1 | **type** `interface Tweak` | What a month's asks do to the twin that closes them: made to both twins after the asks are struck and before anything closes. |
| 4171 | 1 | `void apply(Game g, List<HomeMarket.Listing> listings, List<HomeMarket.Purchase> asks)` _(in HomeMarketCheck.Tweak)_ |  |
| 4173 | 8 | `static boolean sameAsks(List<HomeMarket.Purchase> a, List<HomeMarket.Purchase> b)` |  |
| 4187 | 17 | `static int agree(String what, Game g0, Tweak tweak)` | One month's closings both ways on twins of the same saved city: the asks (the same on both) closed in AGGREGATE by closeMonth on one twin and one by one through close() on the other, after `tweak` has been made to bot... |
| 4205 | 116 | `static void marketCost()` |  |

### 30: the quote waits at the lender's value (lines 4322-4530)

| line | len | member | says |
|---:|---:|---|---|
| 4325 | 5 | `static void setQuote(HomeMarket hm, Key k, double quote)` | One class's quote put (through the saved row, as a load puts it), the rest of the market as it was. |
| 4332 | 8 | `static void setQuotes(Game g, HomeMarket hm, double times)` | Every class's quote put at `times` of its V_L (a class whose V_L is nothing is left). |
| 4342 | 6 | `static HousingInventory.Stock pickOwned(Game g, int skip)` | A freehold class standing, of a recipe but `skip`, that Real Estate owns at least a home of (let or not: the lean city has every home let). |
| 4350 | 7 | `static Game leanCity(String label)` | The lean city of section 16: wages and utilities at nothing, the policy rate neutral, every standing class let to its last home. |
| 4358 | 172 | `static void quoteWaits()` |  |

### 31: the books explain the homes' cash (lines 4531-4592)

| line | len | member | says |
|---:|---:|---|---|
| 4534 | 5 | `static String unexplained(Game g)` | The first sector whose cash flow statement does not explain its till this month (to the audit's tolerance), or null. |
| 4540 | 52 | `static void homesInTheBooks()` |  |

### 32: a home waiting for a buyer still owes its loan, and what owners reimburse pays no sales tax (lines 4593-4635)

| line | len | member | says |
|---:|---:|---|---|
| 4595 | 40 | `static void loansWaitingForABuyer()` |  |

### 33: a home a family owns is not the landlords' to sell to the city, and no demolition takes it (lines 4636-4706)

| line | len | member | says |
|---:|---:|---|---|
| 4638 | 49 | `static void notTheLandlordsToSell()` |  |
| 4689 | 6 | `static double conveyed(HousingInventory inv, BuildingsTemplate t)` | The homes of a kind of building that somebody other than Real Estate holds the title to. |
| 4697 | 9 | `static boolean identical(Object live, Object loaded)` | Two saved forms the same to the bit; where they differ, the first place is printed (what a load did not carry). |

