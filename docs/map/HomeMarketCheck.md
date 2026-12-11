# HomeMarketCheck.java - 8,254 lines · 260 methods · 29 constants · harnesses

`ham/citybuildersim/HomeMarketCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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
>      the policy rate; the quote steps stickily; Real Estate lists only above its reserve (its value let, or what another costs while no more
>      than the natural share stands empty over the year: HO1-G), at the pace, never past its stock.
>  17. ONE CLOSING: titles once, cash conserved to the cent, the premium financed and paid once, Real Estate's debt prepaid first, the
> ... (53 more lines in the source)

**Uses:** [HomeMarket](HomeMarket.md) (809), [HomeLoan](HomeLoan.md) (415), [HousingInventory](HousingInventory.md) (192), [Household](Household.md) (168), [Game](Game.md) (167), [FamilyStructure](FamilyStructure.md) (120), [PayTier](PayTier.md) (113), [Bank](Bank.md) (98), [HouseholdBalance](HouseholdBalance.md) (92), [HomeContracts](HomeContracts.md) (46), [ParkingCheck](ParkingCheck.md) (45), [Parking](Parking.md) (41), [EconomyManager](EconomyManager.md) (29), [BuildingsTemplate](BuildingsTemplate.md) (27), [CreditRules](CreditRules.md) (27), [HouseholdFlowCheck](HouseholdFlowCheck.md) (24), [WorkingHousehold](WorkingHousehold.md) (17), [MoneyAudit](MoneyAudit.md) (17), [CellSpread](CellSpread.md) (14), [HousingChoice](HousingChoice.md) (12), [SectorStatements](SectorStatements.md) (10), [HousingForms](HousingForms.md) (9), [BusinessDebtManager](BusinessDebtManager.md) (8), [HousingMarket](HousingMarket.md) (8), [BuildingManager](BuildingManager.md) (7), [NationalAccounts](NationalAccounts.md) (6), [AdultStage](AdultStage.md) (5), [RetiredHousehold](RetiredHousehold.md) (5), [FamilyModel](FamilyModel.md) (5), [RealEstate](RealEstate.md) (5)... and 25 more

**Used by (6):** [HomeRowsCheck](HomeRowsCheck.md), [HousingViewCheck](HousingViewCheck.md), [PackageCheck](PackageCheck.md), [RES5Check](RES5Check.md), [SaveFileCheck](SaveFileCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md)

## Sections

| line | section |
|---:|---|
| 272 | · 1. the annuity |
| 299 | · 2. the down payment and the insurance |
| 348 | · 3. GDS, TDS and the stress test |
| 397 | · 4. the cash test counts the whole fee |
| 450 | · 5. the financed premium |
| 484 | · 6. the regions of a cell |
| 561 | · 7. split, merge, scale and order |
| 684 | 45: owners through life (HO2) |
| 1288 | 39: what each loan pays (REV-HO1 1, and its second look) |
| 1548 | 40: a home destroyed (REV-HO1 8, and its second look, 3) |
| 1887 | 41: what is common is shared over what stands (REV-HO1's second look, 2) |
| 2000 | 8 to 12: the homes households own, as positions that move with the people |
| 2844 | 13: the bank's home book |
| 3177 | 14: Real Estate's side of an owned home (slice 4a) |
| 3495 | 15 to 20: the market for the homes households own (slice 4b1) |
| 4707 | 21 to 25: the households' search for a home (slice 4b2) |
| 5380 | 26: the month, live (slice 4c1) |
| 5800 | 27 and 28: the owners in the renters' clearing, and the city that crosses a save |
| 6040 | 29: the market's cost |
| 6322 | 30: the quote waits at the lender's value |
| 6578 | 31: the books explain the homes' cash |
| 6648 | 32: a home waiting for a buyer still owes its loan, and a bill paid on for an owner pays no sales tax twice |
| 6694 | 33: a home a family owns is not the landlords' to sell to the city, and no demolition takes it |
| 6749 | 34 |
| 6802 | 35 |
| 6883 | 36 |
| 7008 | 37 |
| 7102 | 38 |
| 7202 | 42: the cheap search is the search (AP11, in HO1) |
| 7731 | 44: the city's lending rules (HO4) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 145 | `HomeMarketCheck.EPS` | `1e-6` | A millionth: how far under or over a line a fixture puts itself. |
| 147 | `HomeMarketCheck.RATE` | `.05` | The contract rate of the fixtures. |
| 148 | `HomeMarketCheck.AM` | `HomeLoan.AMORTIZATION_MONTHS` |  |
| 149 | `HomeMarketCheck.TOP` | `HomeLoan.DOWN_TIERS.length - 1` |  |
| 190 | `HomeMarketCheck.CELL` | `buyer(12_000, 8_500, 2_000, 300, 100_000)` |  |
| 687 | `HomeMarketCheck.STAGE_SHARE` | `.5` | The share of the established who retire, and of the young who turn 35, in the months section 45 moves a stage: half, so the homes that move are plain to count. |
| 689 | `HomeMarketCheck.LIFT` | `1e3` | The factor section 45 lifts a door's quote by to put it past what anyone can pay. |
| 691 | `HomeMarketCheck.UNDER` | `.5` | The share of the least owed on a home of a class that section 45 sets the class's quote to, so every owner of the class is under water. |
| 693 | `HomeMarketCheck.EDGE` | `.99` | ...and the share it sets it to for a home just under water (REV-HO2 3): the equity lost is a sliver of the savings, so the buyer's test alone would still pass and the guard alone keeps them. |
| 695 | `HomeMarketCheck.DEAR` | `{ 1.25, 1.5, 2, 3, 4, 6 }` | The factors section 45 tries, of a door's quote, for the price it lists the traders' door at alone (REV-HO2 1): the first that some but not all of those who passed at the quote can pay. |
| 697 | `HomeMarketCheck.BOOKS_OVER` | `1e-3` | ...and how far past one home a household a filler position takes the cell of the first traders' group reckoned (REV-HO2's delta), so the books cannot hold what it bought. |
| 1299 | `HomeMarketCheck.LOANS` | `new HomeKey(1, "house", false)` |  |
| 2002 | `HomeMarketCheck.HOUSE` | `new HomeKey(1, "house", true)` |  |
| 2003 | `HomeMarketCheck.CONDO` | `new HomeKey(2, "condo", false)` |  |
| 2005 | `HomeMarketCheck.LOST` | `HOUSE.destroyed()` | A house that was destroyed, what was owed on it still owed. |
| 2006 | `HomeMarketCheck.KINDS` | `{ HOUSE, CONDO, LOST }` |  |
| 2008 | `HomeMarketCheck.FIX` | `contracted(new HomeContracts())` | The contracts these positions' loans are on, in every ledger that holds them: two of each kind, of two rates and two lives. |
| 2028 | `HomeMarketCheck.FIELD` | `{ "homes", "basis", "balance", "rate weight", "payment", "behind", "owed loan...` |  |
| 2031 | `HomeMarketCheck.TOL` | `1e-9` | How close an average times a count, and back, must come: far inside any figure a position holds. |
| 2154 | `HomeMarketCheck.AGEING_SENIORS` | `40, AGEING_ELDERS = 20, AGE_ON =.25` |  |
| 2847 | `HomeMarketCheck.BANK_SECTOR` | `9_000_000, BANK_CARDS = 500_000, BANK_INSURED = 500_000, BANK_UNINSURED = 1_0...` | What the fixtures' banks are owed: by the businesses, on the families' cards, and on home mortgages insured and not. |
| 2849 | `HomeMarketCheck.BANK_SAVINGS` | `100_000_000` | What the city has banked with a fixture's bank, so much that its funding does not bind unless a fixture says so. |
| 2851 | `HomeMarketCheck.HOME_LEND` | `250_000, HOME_PRINCIPAL = 120_000, HOME_INTEREST = 7_000, HOME_LOSS = 40_000,...` | The month's loan, the owners' payment on principal and in interest, a loss, and the families' allowance the cards' loss draws on. |
| 2853 | `HomeMarketCheck.LINES_AFTER_HOME` | `5` | The bank's month lines appended after HO1's four: BWP1's window past-due increment, then LP1's four on the loans it sold. |
| 3497 | `HomeMarketCheck.RE_OWNER` | `HousingInventory.Owner.REAL_ESTATE, HH_OWNER = HousingInventory.Owner.HOUSEHOLD` |  |
| 3498 | `HomeMarketCheck.LANDLORD_YIELD` | `ham.citybuildersim.sectors.RealEstate.LANDLORD_YIELD` |  |
| 4508 | `HomeMarketCheck.GSON` | `new com.google.gson.Gson()` | ---- 20 ---- |
| 5810 | `HomeMarketCheck.VACANT_BLOCKS` | `1` | The blocks of Low-Rise Apartments sections 28 and 29 stand at the village's founding beyond its three, so a class has whole homes vacant to sell (MED2, 2026-12-04: on its path the village let every class to within a f... |
| 7262 | `HomeMarketCheck.SINGLES` | `40, COUPLES_ = 10` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 141 | `static int fails` |  |
| 142 | `static int checks` |  |
| 707 | `final Map<String, java.util.TreeMap<HomeKey, Double>> moved` | The homes the movers brought, by the cell and the class (HouseholdBalance.takeStageMoves()), of the cells the market weighs (a take-home and a door to choose). |
| 709 | `final Map<String, Key> door` | The door each of those cells would choose as the market read it. |
| 711 | `final List<HomeMarket.Search> searches` | The trader searches the market built from them. |
| 713 | `double brought, above, below, inDoor, under` | The homes brought in all; of them in classes of more bedrooms than their cell's door, of fewer, in the door's own class, and under water (the class's quote not over what is owed on a home). |
| 715 | `final Map<String, Double> ownBefore` | REV-HO2 3: what each cell's own search sought (searches(): its first buyers) as the trades began, and, of the cells that traded, as their last trader search was put up. |
| 986 | `static double tradedUpWhenMoving` |  |
| 5400 | `static double budgetGap, homeRevenue, homeClaimed, billsTax, forcedTax, closingTax, homePremiums` | What of the owners' money the budget's lines have not, over the months asked; and what they had. |
| 5417 | `static double bridgeGap, earnedGap` |  |
| 5418 | `static boolean homeLineOnBridge` |  |
| 5802 | `static String richCell` |  |
| 5803 | `static double cheapestQuote` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 139 | 8116 | **type** `public class HomeMarketCheck` | Owning a home: the underwriting of a household mortgage, and the sharing of a market's homes among the households that can afford more than one (HO1). |
| 151 | 5 | `static void check(String label, boolean ok)` |  |
| 157 | 7 | `static void close(String label, double actual, double expected, double tol)` |  |
| 165 | 4 | `static void section(String title)` |  |
| 170 | 8 | `static boolean refused(double down)` |  |
| 180 | 4 | `static Buyer buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean)` | A cell's mean household with the savings mean the fixture chooses. |
| 186 | 3 | `static Buyer rich(double gross, double takeHome, double essentials, double otherDebt)` | A cell whose income tests, not its savings, decide (savings are far beyond any price). |
| 192 | 5 | `static double total(List<Region> rs)` |  |
| 199 | 5 | `static double marginal(List<Region> rs, int k)` | The share of the cell that can afford offer k, summed over the regions that hold it. |
| 208 | 5 | `static double savingsShare(Buyer b, double lo, double hi)` | The staircase closed forms below are the harness's own: they cut the cell by tiers pair by pair and never by the bands regions() cuts, so the two agree only if the partition is right. |
| 214 | 3 | `static double incomeShareAbove(Buyer b, double u)` |  |
| 218 | 3 | `static double nextSavings(Tier[] t, int i)` |  |
| 223 | 7 | `static double single(Buyer b, Tier[] t)` | P(offer affordable): per tier, the savings band it owns times the incomes at or above its threshold. |
| 232 | 11 | `static double both(Buyer b, Tier[] a, Tier[] c)` | P(both offers affordable): per pair of tiers, the savings where both tiers hold times the incomes both need. |
| 245 | 12 | `static List<Request> requestsOf(List<Region> rs, double households)` | One request per region: its households, asking every offer its tier reaches, lowest index first. |
| 258 | 5 | `static double[] listingTotals(double[][] got, int listings)` |  |
| 264 | 5 | `static double sum(double[] a)` |  |
| 270 | 413 | `public static void main(String[] args)` |  |

### 45: owners through life (HO2) (lines 684-1287)

| line | len | member | says |
|---:|---:|---|---|
| 699 | 1 | `static String f5(double v)` |  |
| 705 | 62 | **type** `static final class LifeLog` | What a month of stage movers showed the market, captured as it ran by hooks on two lists the model clears as it takes them (the balance's stage moves, the market's trader searches: private to the model, so set by refl... |
| 717 | 5 | `static double seekers(List<HomeMarket.Search> searches, String cell)` _(in HomeMarketCheck.LifeLog)_ |  |
| 723 | 29 | `void take(Game g, Map<String, java.util.TreeMap<HomeKey, Double>> in)` _(in HomeMarketCheck.LifeLog)_ |  |
| 754 | 5 | `double sought(String cell)` _(in HomeMarketCheck.LifeLog)_ | The homes a cell's traders sought: the seekers of its trader searches. |
| 760 | 6 | `double inClass(String cell, Key key)` _(in HomeMarketCheck.LifeLog)_ |  |
| 768 | 7 | `static void hookField(Object o, String name, Object value)` |  |
| 776 | 18 | `static LifeLog watch(Game g)` |  |
| 796 | 4 | `static void lifeMonth(Game g, String why)` | One month played and its money audited: every month section 45 plays is held to the audit. |
| 802 | 6 | `static LifeLog stageMonth(Game g, double retire, double ageUp, String why)` | One month of the stage flows asked, set right before it (the month's own demographics strike the next month's after the market). |
| 814 | 16 | `static Game lifeVillage(String label)` | The live village at the start of section 45: buying on, a pension paid (the founding opens it at zero, OP1, so its retired would have no take-home, and a cell without one neither buys nor trades as the market reads it... |
| 831 | 4 | `static int bedroomsOf(Map<Key, HomeMarket.Info> infos, HomeKey k)` |  |
| 837 | 1 | **type** `record Premise(Household from, Household to, HomeKey held, int has, int wants, double homes)` | A cell holding homes, the cell its movers go to, one class held (its bedrooms and homes) and the bedrooms the new cell's door has. |
| 844 | 29 | `static Premise premiseOf(Game g, boolean up)` | The village's own premise of a stage move, found and not made: of the established cells (down: they retire to the retired cells of their tier, every one of which must choose fewer bedrooms than the class) or of the yo... |
| 875 | 1 | **type** `record Asked(int searches, int asks, double homes, int outside, int tied, int downAsks, int upAsks)` | What the traders' searches of a month would buy of the market as it stands after it: how many asks, their homes, and how many are outside the bedrooms the search was built to look at, and how many searches stand on a ... |
| 877 | 22 | `static Asked tradersAsk(Game g, LifeLog log)` |  |
| 901 | 5 | `static double tradeLeft(HomeMarket hm)` | Homes of the TRADE kind still for sale, of every cell and class. |
| 907 | 14 | `static void ownersThroughLife()` |  |
| 927 | 43 | `static Asked tradeMonth(Game g, LifeLog l, String what)` | What a month of stage movers left, held to the model's own account of it: its counts against what the movers brought into the cells that buy, each cell's traders against the homes it brought that were not at its door,... |
| 971 | 14 | `static void tradingDown(Game base)` |  |
| 988 | 13 | `static void tradingUp(Game base)` |  |
| 1003 | 5 | `static HomeMarket.Snapshot requoted(HomeMarket hm, java.util.function.ToDoubleFunction<HomeMarket.ClassRow> to)` | The class rows of a market's snapshot, a class's quote set by `to` of its present one. |
| 1009 | 60 | `static void staying(Game base)` |  |
| 1075 | 32 | `static void pastTheirDoor(Game base)` | REV-HO2 1: the door the traders passed at is not listed at its quote, only dear, every other class out of reach: those of them who can pay the dear door buy it, and the rest find no door. |
| 1113 | 16 | `static void slivers(Game base)` | REV-HO2: a month of slivers. |
| 1137 | 46 | `static void refusedBooks(Game base)` | REV-HO2's delta: the books refuse a group of traders' doors. |
| 1185 | 7 | `static Object component(Object rec, String name)` | A record's component by name (the market's private trades, read as section 45 watches its private lists). |
| 1193 | 62 | `static void theSale(Game base)` |  |
| 1256 | 31 | `static void theSave(Game base)` |  |

### 39: what each loan pays (REV-HO1 1, and its second look) (lines 1288-1547)

| line | len | member | says |
|---:|---:|---|---|
| 1291 | 7 | `static HouseholdBalance loansTown(java.util.function.ToDoubleFunction<Boolean> now)` | A town of one cell that owns one kind of home, its loans nothing but loans: no charges, the day's rate `now` (none: each keeps its own). |
| 1301 | 1 | `static Household loansCell(HouseholdBalance b)` |  |
| 1304 | 7 | `static void lend(HouseholdBalance b, int month, boolean insured, double homes, double loan, double rate, int life)` | Lends as a month's closing does: homes of the town's kind, their loan on the month's contract of the kind, rate and life. |
| 1313 | 4 | `static HomeContracts.Contract madeIn(HouseholdBalance b, boolean insured, int month)` | The contract of a kind made in a month, null when none of it is owing. |
| 1318 | 5 | `static double balanceOf(HouseholdBalance b)` |  |
| 1324 | 5 | `static double paymentOf(HouseholdBalance b)` |  |
| 1331 | 1 | `static double loansMonth(HouseholdBalance b, double hole)` | A town's bill for the month, all of it paid but `hole` a household. |
| 1333 | 5 | `static boolean sameContracts(List<HomeContracts.Contract> a, List<HomeContracts.Contract> b)` |  |
| 1340 | 4 | `static boolean sameContract(HomeContracts.Contract x, HomeContracts.Contract y)` | ...to the bit, wherever it stands among its kind's. |
| 1345 | 202 | `static void whatEachLoanPays()` |  |

### 40: a home destroyed (REV-HO1 8, and its second look, 3) (lines 1548-1886)

| line | len | member | says |
|---:|---:|---|---|
| 1550 | 5 | `static double titlesOf(Game g, BuildingsTemplate t, HousingInventory.Owner o)` |  |
| 1556 | 5 | `static double owedOnHomes(Game g)` |  |
| 1563 | 5 | `static double titlesOff(Game g)` | How far a class's household titles are from the positions, the most over the classes. |
| 1569 | 251 | `static void homesBurn()` |  |
| 1822 | 5 | `static double lostOwed(Game g)` | What the households owe on homes they lost, and how many of them do. |
| 1828 | 5 | `static double lostOwers(Game g)` |  |
| 1835 | 4 | `static double commonOf(Game g, int recipe)` | The share of a recipe's facility its common account holds, as the pool has it written. |
| 1841 | 44 | `static void lostDebtAlone()` | What is left of a loan on a home that was lost, alone: its own contract's payments to its last month, its arrears after them. |

### 41: what is common is shared over what stands (REV-HO1's second look, 2) (lines 1887-1999)

| line | len | member | says |
|---:|---:|---|---|
| 1890 | 5 | `static double shareOff(Game g, int recipe)` | How far what a recipe's account and its facility hold written is from the share its titles hold of what stands now. |
| 1896 | 4 | `static double billedOf(Game g, int recipe)` |  |
| 1902 | 16 | `static void nextBill(Game g, int recipe, String what)` | A month, the households' buying off: the bays are billed at the share the titles hold of what stands, and the month after Real Estate and the account have the receipts at it. |
| 1919 | 80 | `static void theSharesFollowTheStructures()` |  |

### 8 to 12: the homes households own, as positions that move with the people (lines 2000-2843)

| line | len | member | says |
|---:|---:|---|---|
| 2010 | 4 | `static HomeContracts contracted(HomeContracts c)` |  |
| 2016 | 5 | `static HouseholdBalance homeLedger()` | A ledger with those contracts. |
| 2023 | 5 | `static Town homeTown()` | ...and a town. |
| 2037 | 11 | `static HomePosition holding(double homes, double k)` | A position per household: `homes` is the share owning, the arrears are a quarter of the homes, every other field is its own multiple of k, so a field read as another's cannot come out right, and it carries two loans. |
| 2050 | 6 | `static HomePosition owing(double lost, double k)` | The same of a home that was lost: no home and no cost of one, and the households that owe on it. |
| 2058 | 6 | `static HomePosition part(HomePosition p, double share, double arrears)` | A share of a position, with another share of its arrears: its sums struck again. |
| 2065 | 4 | `static double got(Household c, HomeKey key, int f)` |  |
| 2071 | 5 | `static double heldOf(HouseholdBalance b, HomeKey key, int f)` | The city's total of one field of one kind: each cell's per household figure times its households. |
| 2077 | 5 | `static double flowOf(List<HomeFlow> flows, HomeKey key, int f)` |  |
| 2083 | 5 | `static double[][] snapshot(HouseholdBalance b)` |  |
| 2090 | 8 | `static void conserved(String what, double[][] before, HouseholdBalance b, List<HomeFlow> estate, List<HomeFlow> outbound)` | For every kind and every field: what the cells hold now, with what the estates and the leavers took, is what they held. |
| 2099 | 3 | `static boolean near(double a, double b)` |  |
| 2104 | 5 | `static boolean positionIs(HomePosition p, HomePosition expect, double n)` | True when every field of `p` is `expect` times `n`, to the tolerance. |
| 2110 | 5 | `static boolean sameExactly(HomePosition a, HomePosition b)` |  |
| 2117 | 4 | `static HomePosition copyOf(Household c, HomeKey key)` | What a cell's one kind of position was, to compare against later: a copy, or null for none. |
| 2122 | 4 | `static HomeFlow flowFor(List<HomeFlow> flows, String cell, HomeKey key)` |  |
| 2127 | 8 | `static boolean refusedIAE(Runnable r)` |  |
| 2136 | 11 | `static boolean sameRows(List<HomeRow> a, List<HomeRow> b)` |  |
| 2148 | 5 | `static int records(HouseholdBalance b)` |  |
| 2157 | 13 | `static Town ageingTown(double s, Household[] cellsOut)` | Seniors living alone, a quarter of whom age on into elders who already own a house: the destination holds a kind the source has and a kind it has not. |
| 2172 | 61 | `static void positionsFollowHouseholds()` | ---- 8 ---- |
| 2235 | 119 | `static void death()` | ---- 9 ---- |
| 2356 | 39 | `static Town mixTown(double s)` | The mixed city of HouseholdFlowCheck's section 6, every count times s, with homes in most of its cells and a card bankruptcy in one. |
| 2397 | 118 | `static void leaving()` | ---- 10 ---- |
| 2517 | 74 | `static void countScaling()` | ---- 11 ---- |
| 2593 | 212 | `static void saveRestoreAndCensus()` | ---- 12 ---- |
| 2806 | 8 | `static boolean tierRefused(double down)` |  |
| 2815 | 6 | `static boolean allHold(List<Region> rs)` |  |
| 2822 | 8 | `static boolean masksAgree(List<Region> rs)` |  |
| 2831 | 5 | `static boolean withinSupply(double[][] got, double[] supply)` |  |
| 2837 | 6 | `static boolean withinQuantity(double[][] got, List<Request> requests)` |  |

### 13: the bank's home book (lines 2844-3176)

| line | len | member | says |
|---:|---:|---|---|
| 2856 | 6 | `static void strike(Bank bank, double sector, double cards, double insured, double uninsured, double savings)` | Game.refreshBank()'s strike on a bank: its books, the families' weighed as it weighs them, and the home mortgages inside them. |
| 2864 | 7 | `static Bank homeBank(double sector, double cards, double insured, double uninsured, double equity, double savings)` | A bank of one branch with no cash, its book funded from abroad down to this equity: what it is owed less what it borrowed. |
| 2873 | 5 | `static Bank homeBankAt(double x, double sector, double cards, double insured, double uninsured, double savings)` | ...at a risk-based capital ratio x of the way from the minimum to the target (past 1 over it, under 0 under the minimum). |
| 2879 | 3 | `static Bank midBank()` |  |
| 2884 | 5 | `static double uninsuredRoom(Bank b)` | The room Bank.homeLendingRoom() is the nearer of, for an uninsured loan: the funding, the capital at the loan's weight, the growth cap. |
| 2890 | 286 | `static void bankHomeBook()` |  |

### 14: Real Estate's side of an owned home (slice 4a) (lines 3177-3494)

| line | len | member | says |
|---:|---:|---|---|
| 3180 | 11 | `static Game reCity(String scratch)` | A founded city with the console quiet while it is built: the narrowest real fixture that has an economy, residential templates, a lender and a bank. |
| 3192 | 1 | `static boolean sameBits(double a, double b)` |  |
| 3199 | 15 | `static double carryAsItWas(Game g, BuildingsTemplate t)` | housingCarry() as it was written before it was split into parts: the harness's own copy of the old expression, off the public readers, less the home's power since PW8 (the household pays its home's power to the utilit... |
| 3216 | 8 | **type** `record Books(double assessed, double tax, double under, double billed, double expense, double land, double ...` | What Real Estate's books and roll read, and what any other sector's do, as the sheets are pushed and the tax charged. |
| 3218 | 5 | `boolean sameAs(Books b)` _(in HomeMarketCheck.Books)_ |  |
| 3225 | 11 | `static Books booksOf(Game g)` |  |
| 3238 | 6 | `static ham.citybuildersim.sectors.RealEstate landlordThatClosed(double before, double places)` | A landlord that counted `before` places and then `places` of them, its closed homes' share the difference. |
| 3245 | 249 | `static void realEstatesSide()` |  |

### 15 to 20: the market for the homes households own (slice 4b1) (lines 3495-4706)

| line | len | member | says |
|---:|---:|---|---|
| 3501 | 3 | `static Game homeCity(String label, int structures)` | A city with every housing form built (n structures of each), priced, quoted and pooled as ParkingCheck's allocated() strikes it, on a scratch directory. |
| 3506 | 26 | `static Game homeCity(String label, int structures, java.util.function.Function<Game, List<HousingChoice.Demand>> demand)` | ...its one clearing made on the demand the caller builds from the city (the cells it wants leases for). |
| 3534 | 4 | `static void fullOccupancy(HousingInventory inv, HousingInventory.Key key)` | Real Estate's homes all let: its listings cleared first, since a listing cannot stand on a home that is no longer vacant. |
| 3540 | 8 | `static void lean(Game g)` | Utilities and wages at nothing, so that a home's operating carry is its repairs and its tax and the lender's value is a figure: the anchor rent asks 5.8% a year and no more. |
| 3549 | 1 | `static HomeMarket marketOf(Game g)` |  |
| 3550 | 1 | `static HousingInventory invOf(Game g)` |  |
| 3551 | 1 | `static boolean commonStock(HousingInventory.Stock s)` |  |
| 3554 | 6 | `static HousingInventory.Stock pickClass(Game g, boolean common, double homes, int skip)` | A standing class of a common (or freehold) recipe with at least `homes` vacant homes of Real Estate's, not of recipe `skip`. |
| 3562 | 7 | `static Household workingCell(Game g, int index, double households, double savingsEach)` | The index-th working cell, made n households with this saving each. |
| 3570 | 4 | `static double classCapital(Game g, HousingInventory.Key key)` |  |
| 3575 | 4 | `static double classAsk(Game g, HousingInventory.Key key)` |  |
| 3581 | 7 | `static double phiOf(Game g, HousingInventory.Stock s)` | phi of a standing recipe as the housing market strikes it, and the home's operating carry (1 - phi) w P, without any debt. |
| 3589 | 1 | `static double weightOf(HousingInventory.Stock s)` |  |
| 3592 | 5 | `static Parking.Capital projectOf(Game g, HousingInventory.Stock s)` | One project of a standing class's form as built: its homes' capital, its optional facility's (structure and land) and the whole, at today's market value. |
| 3599 | 4 | `static double builtFor(Game g, HousingInventory.Stock s)` | What one home of a class was built for: its dwelling's own share of the structure and the land, and its weight of the facility where the project is held in common. |
| 3604 | 1 | `static double wholeOf(Game g, HousingInventory.Stock s)` |  |
| 3607 | 6 | `static double collateralOf(Game g)` | The capital Real Estate's housing debt is secured on: its own titles' and its projects' under construction. |
| 3615 | 5 | `static double facilityNormalOf(Game g, HousingInventory.Stock s)` | What a home's weight of one structure's facility makes a month let in full at its anchor, after its carry. |
| 3622 | 4 | `static double serviceOf(Game g, EconomyManager.CarryParts p)` | The manager's own people on one structure, billed as a taxable service: the pay, with the sector's sales tax passed on. |
| 3628 | 4 | `static double budgetOf(Game g, HousingInventory.Stock s)` | One structure's common budget (no facility): the roof's share of the repairs, the staff as billed and the water; no power since PW8, which the households pay the utility themselves. |
| 3634 | 18 | `static void seedReceipts(Game g, int recipe, double receipts)` | Sets what a recipe's bays took in last (all structures'), as the parking clearing left it: its leases' bills, the whole of it on one of them. |
| 3653 | 3 | `static double opCarryOf(Game g, HousingInventory.Stock s)` |  |
| 3658 | 3 | `static double normalAskOf(double capital, double op)` | A class's NORMAL ask: the landlords' yield on its capital, or what carries it and the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 3663 | 3 | `static double capOf(double normal, double op, double facility, double title, double move)` | The cap rate of the restated V_L: the yield the normal net income (rent and facility) makes on the title's capital (not under MIN_CAP), plus PASS of the rate move, not under MIN_CAP in all. |
| 3668 | 4 | `static double lenderValue(double ask, double occupancy, double op, double capital, double move)` | V_L of a home with no facility: a freehold's, whose title is its rental capital. |
| 3679 | 33 | `static void capitalAtTheNormalAsk(Game g, String which)` | V_L at each standing class's NORMAL ask, full occupancy, its facility let in full at its anchor and the neutral rate is the title's whole capital (the home's and its weight of the facility), whatever the carry: the ca... |
| 3714 | 4 | `static void bankRoom(Game g, double need)` | The bank is given the funding to lend `need` as insured home mortgages and then some: its deposits from abroad raised. |
| 3719 | 5 | `static double citySavings(Game g)` |  |
| 3726 | 3 | **type** `record Cash(double savings, double realEstate, double bank, double pending, double treasury)` | Where the cash is: households' savings, Real Estate's till, the bank's cash and what is repaid to it at the settle, the treasury. |
| 3727 | 1 | `double total()` _(in HomeMarketCheck.Cash)_ |  |
| 3730 | 6 | `static Cash cashOf(Game g)` |  |
| 3737 | 6 | `static HomePosition totalPosition(double homes, double price, double loanPerHome, double rate, double owedLoan, double owedFee,...` |  |
| 3745 | 6 | `static HomePosition heldPosition(Game g, boolean insured, double homes, double price, double loanPerHome, double rate, double o...` | ...a cell's own to hold: its loan lent on the month's contract of its kind. |
| 3752 | 4 | `static HomeMarket.Cohort cohortOf(HomeMarket hm, HomeMarket.Kind kind, String cell, HousingInventory.Key key)` |  |
| 3757 | 4 | `static HomeMarket.Listing listingOf(List<HomeMarket.Listing> ls, HomeMarket.Kind kind, HousingInventory.Key key)` |  |
| 3762 | 4 | `static HomeMarket.Listing realEstateListing(List<HomeMarket.Listing> ls, HousingInventory.Key key, boolean occupied)` |  |
| 3768 | 6 | `static List<HousingInventory.Stock> recipes(Game g)` | Every recipe of the stock, once: its first class's stock row. |
| 3777 | 80 | `static void unitCharges()` | ---- 15 ---- |
| 3860 | 156 | `static void lenderValue()` | ---- 16 ---- |
| 4019 | 135 | `static void closing()` | ---- 17 ---- |
| 4158 | 5 | `static void giveTitles(Game g, HousingInventory.Key key, double n)` | Gives the households n of a class's homes as Real Estate's sold, vacant and then lived in: the titles a position stands on. |
| 4164 | 247 | `static void cohorts()` |  |
| 4415 | 6 | `static void seedPool(Game g, int recipe, double cash)` | Sets what a pool's common account holds, by the pool's own save and load (the only way in: its cash is never set from outside). |
| 4422 | 83 | `static void commonAccount()` |  |
| 4510 | 1 | `static HomeMarket.Snapshot copyOf(HomeMarket.Snapshot s)` |  |
| 4512 | 9 | `static boolean refusedRestore(HomeMarket m, HomeMarket.Snapshot bad)` |  |
| 4523 | 5 | `static Game richMarket(String label, int structures, double scale)` | A market with a class row for every class, a cohort of each kind, an account, and the month's flows: the save's fixture. |
| 4530 | 25 | `static void scenario(Game g, HomeMarket hm, double scale)` | ...on a market of the caller's, so that two scales run on one city: the sums are in homes, so every one of them times `scale`. |
| 4556 | 150 | `static void saveAndScale()` |  |

### 21 to 25: the households' search for a home (slice 4b2) (lines 4707-5379)

| line | len | member | says |
|---:|---:|---|---|
| 4710 | 7 | `static Game buyersCity(String label, int structures, double...counts)` | A city whose first working cells are made `counts` households each, placed by the renters' clearing in the homes they like best: their leases are the tenancy the buyers read. |
| 4718 | 5 | `static Map<Key, Double> tenancy(Game g, String cell)` |  |
| 4724 | 4 | `static HomeMarket.Search searchOf(List<HomeMarket.Search> all, String cell)` |  |
| 4729 | 4 | `static HomeMarket.Group groupOf(HomeMarket.Search s, Key tenancy)` |  |
| 4734 | 5 | `static double seekersOf(HomeMarket.Search s)` |  |
| 4740 | 5 | `static double bought(List<HomeMarket.Purchase> ps)` |  |
| 4747 | 5 | `static double massAt(List<Region> rs, int tier)` | The mass of the regions of ONE offer that buy it at a tier. |
| 4754 | 6 | `static Offer offerFor(Game g, HomeMarket hm, Key k, double price, double cars)` | One home's offer to a buyer: its price and its class's struck charges, with the parking the pool would bill `cars` cars a household. |
| 4762 | 1 | `static HousingChoice.Demand anyone(String cell)` | A household that fits any home: the demand of a synthetic search, so that only the money decides. |
| 4765 | 3 | `static Buyer fixed(double gross, double takeHome, double essentials, double otherDebt, double savings)` | A cell with no spread at all: its savings and its income are what they say, so a line is crossed or it is not. |
| 4769 | 3 | `static HomeMarket.Search lone(String cell, Buyer b, Key tenancy, double seekers)` |  |
| 4774 | 1 | `static HomeMarket.Search anywhere(HomeMarket.Search s)` | The same search, for a household that fits any home. |
| 4776 | 1 | `static HomeMarket.Listing vacantListing(Key k, double left, double price)` |  |
| 4778 | 1 | `static HomeMarket.Listing tenantsListing(Key k, double left, double price)` |  |
| 4781 | 5 | `static HomeMarket.MonthContext knowing(Game g, HomeMarket hm, Collection<Key> keys)` | The month's facts of these classes alone, as a market that held no other: a search weighs the shadow of every class Real Estate holds and does not list, so a fixture about the listings it gives must not have the city'... |
| 4788 | 4 | `static double classHomes(Game g, Key k)` | All the homes of a class, whoever owns them: what the pressure on its quote is read against (SELL_PACE of them a month). |
| 4794 | 4 | `static double pressure(double wanted, double offered, double homes)` | The harness's own pressure: the funded matches sought less the homes offered, over the most of the two and a month's turnover of the class, within -1 and 1. |
| 4800 | 8 | `static void roomy(Game g, double book)` | The game's bank at the middle of its capital band (13's midBank) with a book of about `book`: room to lend, insured and not. |
| 4810 | 6 | `static HousingInventory.Stock pickEmpty(Game g, double vacant)` | A freehold class of Real Estate's with vacant homes and no tenant. |
| 4819 | 114 | `static void tenants()` | ---- 21 ---- |
| 4936 | 98 | `static void outsiders()` | ---- 22 ---- |
| 5038 | 4 | `static double[] buysOne(Game g, HomeMarket hm, HomeMarket.Listing l, Buyer b, double seekers)` | What a cell with no spread buys of one listing: the tier of its one row, or -1 for none, and the quantity of it. |
| 5043 | 67 | `static void thresholds()` |  |
| 5112 | 10 | `static double liveMass(Game g, HomeMarket hm, Household cell, HomeMarket.Listing l, Offer offer, double rate)` | What the live cell asks for of one listing, checked against the kernel's own masses for the buyer the books read: the quantity. |
| 5126 | 1 | **type** `record Pair(Game g, HomeMarket hm, HomeMarket.Listing l, List<HomeMarket.Purchase> ps, Key k, double price,...` | Five households of one cell at the 5% tier (insured) and five of another at the 20% tier (not), each asking for the same vacant listing; the game, the market, the two cells' keys and the asks. |
| 5128 | 14 | `static Pair pair(String label)` |  |
| 5144 | 9 | `static double[] closeAsks(Pair p, java.util.function.Consumer<Game> squeeze)` | What the two cells own after the asks close, the bank's room for each kind beforehand, and the vacant homes the closing consumed. |
| 5154 | 105 | `static void marketMoves()` |  |
| 5263 | 5 | `static Map<String, Double> byListingAndTier(List<HomeMarket.Purchase> ps)` | The purchases summed by listing and tier, whoever asked. |
| 5269 | 5 | `static boolean sameSums(Map<String, Double> a, Map<String, Double> b, double factor)` |  |
| 5275 | 52 | `static void equivalence()` |  |
| 5334 | 39 | `static void considered(Game g, HomeMarket hm, List<Key> keys, Buyer rich)` | A group weighs at most MAX_CONSIDERED offers and its cheapest REAL one is always among them: nineteen offers, six classes at three prices each (a tenth of the class's capital apart, so MAX_LOTS or fewer a class) and o... |
| 5375 | 4 | `static List<HomeMarket.Listing> listingsOf(Game g, List<Key> keys, double scale)` | Three listings of the classes: two vacant (the second a tenth dearer) and the third class's tenants' homes, scarce enough to be rationed, `scale` times as many. |

### 26: the month, live (slice 4c1) (lines 5380-5799)

| line | len | member | says |
|---:|---:|---|---|
| 5383 | 5 | `static double bookGap(Game g)` | The bank's book of home mortgages less what the cells and the sellers' rows owe of them. |
| 5390 | 8 | `static void audited(Game g, String when)` | The pools' and the households' residuals of the month just played, within the audit's own tolerance (to the cent). |
| 5403 | 14 | `static void budgeted(Game g, HomeMarket hm)` | The month's budget lines for the homes against what was paid (the bills, the closings, the sales' claims), and the bridges that must foot with them. |
| 5421 | 7 | `static double positionHomes(Game g, Key k)` | The homes the households hold in the cells' positions (a position per household times the cell's households), of a class or of every class (null). |
| 5430 | 99 | `static void soldShort(Game g, HomeMarket hm, Household source, Household buyer, Key key, HomeKey uninsuredKey, HomeKey insuredK...` | Spare homes sold for less than is owed on them: their sellers' to pay, then to owe; no insurer's, no write-off. |
| 5531 | 7 | `static void spareOf(HouseholdBalance b, Household cell, HomeKey key, HomePosition p, double households)` | What `households` of a cell hold is spare, as the month's moves say it (HouseholdBalance's capture, private to them). |
| 5540 | 5 | `static Household biggestOwners(Game g)` | The cell whose households own the most homes. |
| 5551 | 6 | `static Household biggestWorkingOwners(Game g)` | ...of the cells that earn a wage, as the buyer is picked: the starved owner cell. |
| 5558 | 241 | `static void liveMonths()` |  |

### 27 and 28: the owners in the renters' clearing, and the city that crosses a save (lines 5800-6039)

| line | len | member | says |
|---:|---:|---|---|
| 5813 | 1 | `static Game ownerVillage(String label)` | The live village at the start of sections 27 and 28: the quotes lifted so Real Estate lists, one rich working cell, and nobody buying yet. |
| 5816 | 19 | `static Game ownerVillage(String label, int moreBlocks)` | ...with `moreBlocks` more blocks of Low-Rise Apartments standing at its founding. |
| 5837 | 14 | `static Game reloaded(Game g, String why)` | The city saved into its own scratch files (slot 10, never a player's) and loaded into a new game, quietly: a load rebuilds and trades nothing. |
| 5853 | 1 | **type** `record Month(double leased, double rent, double occupied, double owners, double ownersHere, double vacant, ...` | One month's figures of a cell's rentals and of the city's homes. |
| 5855 | 9 | `static Month figuresOf(Game g, String cell)` |  |
| 5866 | 13 | `static double titleBreach(Game g, double gap)` | The titles' invariants of a month: Real Estate's occupied never past what it owns, the households' homes lived in (to the gap), and nobody in an estate's or a leaver's. |
| 5880 | 106 | `static void ownersAndTheClearing()` |  |
| 5987 | 1 | `static String jsonOf(Object o)` |  |
| 5989 | 50 | `static void saveAndLoadLive()` |  |

### 29: the market's cost (lines 6040-6321)

| line | len | member | says |
|---:|---:|---|---|
| 6046 | 8 | `static Map<Key, Integer> askLots(HomeMarket hm, java.util.Set<Key> listed)` | The cohort lots each listed class may list (restated in RES5, which keys a row by its ask: HO1's bound was kinds x steps of the asking age): one for each seller kind and ask its rows hold, read after list(), which str... |
| 6061 | 39 | `static Game costCity(String label)` | The live village (buyers on) with a market's worth of cohorts the fixture CAUSES: in two classes, two leavers' rows and three cells' rows of every other kind (estates, defaults, spare homes and, since HO2, trades), ag... |
| 6102 | 21 | `static com.google.gson.JsonElement ledger(Game g)` | Every figure the closings move, as one saved-form tree: the market, the positions, the titles, the cash and the debts. |
| 6125 | 7 | `static boolean dust(com.google.gson.JsonElement row)` | A saved title row (HousingInventory.Holding) whose every quantity is within differs()' 1e-12 of nothing; its recipe is a key, not a quantity. |
| 6134 | 23 | `static String differs(com.google.gson.JsonElement a, com.google.gson.JsonElement b, String path)` | The first place two figure trees differ by more than a rounding (a billionth of the figure, a cent's worth at ten million), or null. |
| 6159 | 1 | **type** `interface Tweak` | What a month's asks do to the twin that closes them: made to both twins after the asks are struck and before anything closes. |
| 6159 | 1 | `void apply(Game g, List<HomeMarket.Listing> listings, List<HomeMarket.Purchase> asks)` _(in HomeMarketCheck.Tweak)_ |  |
| 6161 | 8 | `static boolean sameAsks(List<HomeMarket.Purchase> a, List<HomeMarket.Purchase> b)` |  |
| 6175 | 26 | `static int agree(String what, Game g0, Tweak tweak)` | One month's closings both ways on twins of the same saved city: the asks (the same on both) closed in AGGREGATE by closeMonth on one twin and one by one through close() on the other, after `tweak` has been made to bot... |
| 6202 | 119 | `static void marketCost()` |  |

### 30: the quote waits at the lender's value (lines 6322-6577)

| line | len | member | says |
|---:|---:|---|---|
| 6325 | 5 | `static void setQuote(HomeMarket hm, Key k, double quote)` | One class's quote put (through the saved row, as a load puts it), the rest of the market as it was. |
| 6332 | 5 | `static void setEmpty(HomeMarket hm, Key k, double empty)` | One class's year's mean of empty homes put (through the saved row, as a load puts it), the rest of the market as it was. |
| 6339 | 8 | `static void setQuotes(Game g, HomeMarket hm, double times)` | Every class's quote put at `times` of its V_L (a class whose V_L is nothing is left). |
| 6349 | 6 | `static HousingInventory.Stock pickOwned(Game g, int skip)` | A freehold class standing, of a recipe but `skip`, that Real Estate owns at least a home of (let or not: the lean city has every home let). |
| 6357 | 7 | `static Game leanCity(String label)` | The lean city of section 16: wages and utilities at nothing, the policy rate neutral, every standing class let to its last home. |
| 6365 | 212 | `static void quoteWaits()` |  |

### 31: the books explain the homes' cash (lines 6578-6647)

| line | len | member | says |
|---:|---:|---|---|
| 6581 | 5 | `static String unexplained(Game g)` | The first sector whose cash flow statement does not explain its till this month (to the audit's tolerance), or null. |
| 6587 | 60 | `static void homesInTheBooks()` |  |

### 32: a home waiting for a buyer still owes its loan, and a bill paid on for an owner pays no sales tax twice (lines 6648-6693)

| line | len | member | says |
|---:|---:|---|---|
| 6650 | 43 | `static void loansWaitingForABuyer()` |  |

### 33: a home a family owns is not the landlords' to sell to the city, and no demolition takes it (lines 6694-6748)

| line | len | member | says |
|---:|---:|---|---|
| 6696 | 52 | `static void notTheLandlordsToSell()` |  |

### 34 (lines 6749-6801)

| line | len | member | says |
|---:|---:|---|---|
| 6751 | 50 | `static void aMonthOnce()` |  |

### 35 (lines 6802-6882)

| line | len | member | says |
|---:|---:|---|---|
| 6805 | 9 | `static void fundedTo(Bank b, double wanted)` | A bank whose funding room is `wanted`, its book all insured home loans (which weigh nothing) and nine tenths of it capital: nothing but the funding is near. |
| 6815 | 67 | `static void oneRoom()` |  |

### 36 (lines 6883-7007)

| line | len | member | says |
|---:|---:|---|---|
| 6886 | 6 | `static void poolState(Game g, int recipe, java.util.function.Consumer<Parking.PoolState> set)` | Sets a pool's saved figures. |
| 6894 | 8 | `static HousingInventory.Stock pickFacility(Game g, double homes)` | A common class with homes to sell and a parking facility that costs something to run. |
| 6903 | 104 | `static void theFacilitysOwners()` |  |

### 37 (lines 7008-7101)

| line | len | member | says |
|---:|---:|---|---|
| 7010 | 91 | `static void aTitlesCapital()` |  |

### 38 (lines 7102-7201)

| line | len | member | says |
|---:|---:|---|---|
| 7105 | 5 | **type** `record Sold(double all, double agent)` | What Real Estate's month so far says it sold as upkeep, and what of it as an agent. |
| 7106 | 1 | `static Sold of(Game g)` _(in HomeMarketCheck.Sold)_ |  |
| 7107 | 1 | `Sold since(Sold o)` _(in HomeMarketCheck.Sold)_ |  |
| 7108 | 1 | `double own()` _(in HomeMarketCheck.Sold)_ |  |
| 7111 | 71 | `static void theManagersService()` |  |
| 7184 | 6 | `static double conveyed(HousingInventory inv, BuildingsTemplate t)` | The homes of a kind of building that somebody other than Real Estate holds the title to. |
| 7192 | 9 | `static boolean identical(Object live, Object loaded)` | Two saved forms the same to the bit; where they differ, the first place is printed (what a load did not carry). |

### 42: the cheap search is the search (AP11, in HO1) (lines 7202-7730)

| line | len | member | says |
|---:|---:|---|---|
| 7205 | 27 | `static Map<List<Integer>, Double> regionsSlowly(Buyer b, List<Offer> offers, double rate)` | A cell's regions as they are said: every cut of savings by every cut of income, an offer bought at the largest tier whose savings the band reaches if its income is reached too; by tiers, the shares added up. |
| 7234 | 8 | `static HomePosition full(java.util.Random x, int n)` | A position with everything in it, its loans on some of `n` contracts of a kind. |
| 7244 | 5 | `static boolean sameClose(HomePosition a, HomePosition b, boolean loans)` | Whether two positions are the same to the arithmetic's rounding, and their loans. |
| 7251 | 10 | `static boolean arraysAgree(HomeContracts h)` | Whether what a kind's contracts stand at in the arrays is what each of them stands at. |
| 7265 | 10 | `static Town weddingTown(double s)` | Singles who all own, half of whom marry into a couples' cell of half the households they were: the couples then hold five homes for every four of them. |
| 7277 | 52 | `static void oneHomeAHousehold()` | ---- 43 ---- |
| 7331 | 10 | `static Town flatTown(double singles, double flats, double couples)` | Singles of one stage and tier, two in five of them owners (and some who owe on a home lost), and the flatshares made of them; married couples beside. |
| 7343 | 67 | `static void flatshares()` | ---- 43, the flatshares ---- |
| 7411 | 5 | `static List<HomeFlow> concat(List<HomeFlow> a, List<HomeFlow> b)` |  |
| 7417 | 313 | `static void theCheapSearch()` |  |

### 44: the city's lending rules (HO4) (lines 7731-8254)

| line | len | member | says |
|---:|---:|---|---|
| 7734 | 5 | `static boolean sameBits(double[] a, double[] b)` | Two arrays the same to the last bit. |
| 7740 | 3 | `static boolean sameBit(double a, double b)` |  |
| 7745 | 3 | `static boolean sameTerms(HomeLoan.Terms a, HomeLoan.Terms b)` | Two terms the same to the last bit: every step's savings, contract payment and stress payment, and the GDS and TDS shares. |
| 7750 | 6 | `static boolean sameRegionLists(List<Region> a, List<Region> b)` | Two lists of regions the same to the last bit: their masses and their tiers, in order (Region.equals reads the tiers alone). |
| 7758 | 5 | `static CreditRules rules(Dial dial, double value)` | The default rules with one dial set. |
| 7764 | 3 | `static String percent(double share)` |  |
| 7769 | 8 | `static double reachLine(Offer o, CreditRules r, double otherDebt)` | The gross at which a cell's top thousandth just reaches an offer under the rules: found by halving between one that cannot and one that can. |
| 7778 | 321 | `static void theCitysLendingRules()` |  |
| 8101 | 97 | `static void lendingRulesLive()` | f: a played market under every rule moved, the books of section 26's live months kept, and what the rules say of the loans it made. |
| 8200 | 10 | `static void movedRules(CreditRules rules, double minDown)` | Every rule moved off its default by whole steps inside its range, the minimum down payment as given (the premise of f). |
| 8217 | 23 | `static double[] thinCityDown(String label, double minDown)` | Twelve months of section 26's live city under the moved rules and the minimum down payment given, every household with nothing saved at the start of each month (struck again before each month) so that what a household... |
| 8242 | 12 | `static void lendingMinimumBinds()` | f, the minimum down payment caused: in a city of households with nothing saved the households put down less than the minimum unless it is held, and held, they put down no less. |

