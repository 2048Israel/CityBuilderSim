# OrderDoorCheck.java - 709 lines · 25 methods · 12 constants · harnesses

`ham/citybuildersim/OrderDoorCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> An order at the door (FB15, 2026-11-20): a landlord's order sized, and its
> owners asked, at the price buildFor() charges; a project's order the lender
> says no to asked again of half, down to one.
> 
> WHY: HN1 left two rows (docs/queue/HN1-notes.md, section 6). HN1-A: while
> the city buys materials in, the planner prices a landlord's home 2-5% under
> the door (BusinessInvestment.getCostOf() at the builders' materials price,
> buildFor() at the market's draw), and consider() raised the owners' money to
> the plan's down payment exactly, so the door said "needs more of its own for
> the 15% down payment" even on one block, and an order of more lost half of
> it. HN1-B: consider()'s order with no mortgage was still all or nothing at
> the door on the bank's capital, where HN1 had made the landlords' a halving.
> 
> The city is the ensemble's AUTO2 seed 12, founded and played as the
> ensemble plays it, to month FROM. There the two conditions of HN1-A's edge
> that are prices are set by hand (FS9): the yard left YARD_SHARE of a block's
> materials, and the market's materials, made here and imported, at DEAR over
> the planner's world price (GoodsMarket.setLocalPrice(), setWorldPrices()).
> WHY: the harness searched m200-420 for the first month the played landlord
> stood at the edge, and on HT1's path (0.9.184) none did: the door was at or
> under the planner in 170 of 220 months, the yard holding a block or the
> market's materials cheaper than the world's. Each order is then put to
> Game.consider() itself, by reflection (as BankFailureCheck puts one to
> retire()), between months, on the till the fixture sets.
> 
> What this has to prove:
>   1. the fixture: a month whose landlord is past its first year and asks its
>      register for nothing on two blocks, holds nothing abroad, whose quote
>      supports an issue, whose yard is short of a block's materials so the
>      door's price of one is over the planner's (both set by hand, the
>      market's price read back at the door's draw), the lender's test passing
>      two on the down payment at the door's price and the bank not short of
>      capital for them; and a shopkeeper whose register and money abroad
>      bring its till at the door to under half a store. Ground for three
>      blocks, and later for SIX stores, is bought a plot at a time, as the
>      ensemble's player buys it (Game.buyLandBlock());
>   2. HN1-A: the order is priced as the door charges (the order's price of
>      one and of two, the build card's lender test); an order of one, the
>      till empty and the owners asked for its down payment, is built on a
>      mortgage, not held at the door; an order of two the same way is built
>      whole, not halved at the door;
>   3. HN1-B: an order of SIX stores whose slice carries its interest, the
>      bank's capital rule letting no borrower's debt grow and the till
>      holding one at the door's price but not six, is built in part: the
>      largest the till buys outright, paid at the door's price, in
>      the advisor's words, and not left marked as refused for capital; from
>      the other side, a till short of one is held whole, in the bank's words;
>      and with the bank shut, as past the default point, the order is held
>      whole with the till holding one, as on main (REV-FB15: there the till is
>      the sector's last money).

**Uses:** [Game](Game.md) (52), [LongPlaytest](LongPlaytest.md) (42), [BusinessInvestment](BusinessInvestment.md) (18), [BuildingsTemplate](BuildingsTemplate.md) (17), [Mortgage](Mortgage.md) (14), [BusinessDebtManager](BusinessDebtManager.md) (8), [Equity](Equity.md) (7), [EconomyManager](EconomyManager.md) (7), [Good](Good.md) (5), [GameFiles](GameFiles.md) (5), [HouseholdBalance](HouseholdBalance.md) (4), [GoodsMarket](GoodsMarket.md) (4), [Household](Household.md) (3), [InvestCheck](InvestCheck.md) (2), [BuildingManager](BuildingManager.md) (2), [LandManager](LandManager.md) (2), [Fitout](Fitout.md) (2), [SubstationCheck](SubstationCheck.md) (2), [DebtManager](DebtManager.md) (2), [TreasuryFund](TreasuryFund.md) (2), [Sectors](Sectors.md) (1), [SectorBooks](SectorBooks.md) (1), [Investor](Investor.md) (1), [Zoning](Zoning.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [Founding](Founding.md) (1), [LandParcel](LandParcel.md) (1)

**Used by (6):** [AgricultureCheck](AgricultureCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [CreditCheck](CreditCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [InvestCheck](InvestCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md)

## Sections

| line | section |
|---:|---|
| 621 | THE ENSEMBLE'S FOUNDING (as HousingDoorCheck plays it), to the edge |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 66 | `OrderDoorCheck.SEED` | `12` | The ensemble's seed HN1's harness plays (HousingDoorCheck.SEED). |
| 68 | `OrderDoorCheck.FROM` | `200` | The month the city is played to, the edge's prices then set by hand (FS9: no search). |
| 70 | `OrderDoorCheck.YARD_SHARE` | `.5` | ★ The yard the fixture leaves, a share of one block's materials: short of a block, as main's own edge was (204 of 377 at m206). |
| 72 | `OrderDoorCheck.DEAR` | `.035` | ★ The market's materials at the door over the planner's world price, set by hand: within HN1-A's measured 2-5%. |
| 74 | `OrderDoorCheck.TARGET` | `.02` | The ensemble's AUTO2: the autopilot at this target, every month (Ensemble.TARGET). |
| 75 | `OrderDoorCheck.RE` | `Sectors.REAL_ESTATE` |  |
| 76 | `OrderDoorCheck.BLOCK` | `"Low-Rise Apartments", STORE = "Convenience Store"` |  |
| 78 | `OrderDoorCheck.SIX` | `6` | The project's order, and its till in stores at the door's price: one, and not two. |
| 79 | `OrderDoorCheck.TILL` | `1.5, SHORT_TILL =.5` |  |
| 81 | `OrderDoorCheck.MAX_PLOTS` | `60` | The plots the fixture may buy for its ground. |
| 83 | `OrderDoorCheck.OWNERS_COVER` | `2` | What the households' means for an offering stand at, over the order's down payment, once the fixture has lifted them: the offering is taken whole, never pro rata of a shortfall. |
| 85 | `OrderDoorCheck.LIFT_ROUNDS` | `30` | The rounds the fixture lifts the households' savings in, each reading the model's means after it (liftOwnersMeans()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static PrintStream out` |  |
| 63 | `static int fails` |  |
| 235 | `static long asked, passed` | What the landlord's order told the door: asked, its price of one and of the order, the till, what the lender passed. |
| 236 | `static double priceOne, priceAsked, tillAtOrder` |  |
| 238 | `static double tillAtProject` | What the project's order told the door: the till, and the slice that carries its interest. |
| 239 | `static long carried` |  |
| 625 | `static boolean stuck` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 650 | **type** `public class OrderDoorCheck` | An order at the door (FB15, 2026-11-20): a landlord's order sized, and its owners asked, at the price buildFor() charges; a project's order the lender says no to asked again of half, down to one. |
| 87 | 4 | `static void check(String label, boolean ok)` |  |
| 92 | 3 | `static boolean near(double a, double b)` |  |
| 97 | 3 | `static double door(Game g, BuildingsTemplate t, long n)` | What buildFor() charges for n of these, read as HousingDoorCheck reads the door: the quote and the plot. |
| 101 | 3 | `static boolean ground(Game g, BuildingsTemplate t, long n)` |  |
| 106 | 6 | `static double raise(Game g, String sector, double cost)` | What its register would ask its owners for on this cost (Equity.raiseFor()); nothing for a sector not listed. |
| 114 | 5 | `static boolean raisesNothing(Game g, String sector, double cost)` | Past its first year and asking its register for nothing on this cost. |
| 121 | 6 | `static boolean lenderPasses(Game g, BuildingsTemplate t, long n)` | The lender's test of n blocks with the down payment at the door's price in hand, as lenderReads() asks it. |
| 136 | 9 | `static void liftOwnersMeans(Game g, double lift)` | Lifts the households' savings until their means for an offering, the model's own (HouseholdBalance.offeringMeans(), subscribe()'s weighing), stand at `lift` or over it: every cell with households in it by the same sum... |
| 147 | 13 | `static boolean landlordAtTheEdge(Game g)` | HN1-A's landlord at its edge, its ground apart (bought: buyGround()), read and never acted on. |
| 162 | 4 | `static double shopBrings(Game g, BuildingsTemplate store)` | What the shopkeeper's register raises on SIX and it holds abroad: what reaches its till before the door. |
| 168 | 7 | `static boolean shopkeeperReady(Game g)` | A shopkeeper HN1-B's order can be put to: lending open, not banned, and bringing under half a store to its till. |
| 177 | 5 | `static int buyGround(Game g, BuildingsTemplate t, long n)` | Free ground for n of these, bought the cheapest plot at a time while the city can pay; how many plots it took. |
| 188 | 7 | `static void shortAndDear(Game g, BuildingsTemplate block)` | HN1-A's two prices, by hand: the yard left YARD_SHARE of a block, and the market's materials, the makers' and the world's landed, at DEAR over what the planner prices them at (BuildingManager.getConstructionMaterialPr... |
| 197 | 3 | `static double dearPrice(Game g)` | What the fixture prices the market's materials at: DEAR over the planner's price. |
| 202 | 31 | `static void edgeParts(Game g, BuildingsTemplate block)` | Each condition of the edge, printed, so a fixture that misses it says which. |
| 241 | 7 | `static void consider(Game g, BusinessInvestment.Decision d) throws Exception` |  |
| 250 | 23 | `static void traceClosedCards() throws Exception` | A failed played premise gets a native input control, without moving the tested city's edge. |
| 275 | 26 | `static Game independent(Game prepared, String label) throws Exception` | Independent orders start with the prepared town's real cash, material stock and holdings. |
| 302 | 16 | `static void watch(Game g)` |  |
| 320 | 62 | `static void paidInvoiceBounds() throws Exception` | The planner can carry a full order whose real material and zoned-ground bill the bank refuses. |
| 384 | 61 | `static void importedInvoiceBounds() throws Exception` | Cheap local material is unavailable, so the winner imports it and borrows part of its invoice. |
| 447 | 168 | `public static void main(String[] args) throws Exception` |  |
| 616 | 4 | `static void finish()` |  |

### THE ENSEMBLE'S FOUNDING (as HousingDoorCheck plays it), to the edge (lines 621-709)

| line | len | member | says |
|---:|---:|---|---|
| 628 | 10 | `static void run(Game g, int months)` | ...and stopped at the month-end FROM, every later step a no-op (FS9: the edge is then caused, not searched for). |
| 639 | 70 | `static void foundAndPlay(Game g)` |  |

