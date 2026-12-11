# SectorState.java - 337 lines · 6 methods · 0 constants · model

`ham/citybuildersim/SectorState.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> One sector, as a save carries it.
> 
> KEYED BY NAME, EVERYWHERE. The sector by its key, the stocks by the good's
> name, the purchases by the supplier's key, the extras by whatever the
> sector called them. Gson matches by name, so a save from a build with a
> sector or a good this one does not have loses that line and not the load,
> and a build that adds a field reads zero from an older save - which is
> what the older city had.
> 
> This replaced five differently-shaped report arrays, three arrays indexed
> by BuildingType.ordinal(), and a dozen loose fields (commercialCash,
> industryFoodInventory, retailFillBasis...) that DataSave carried one by
> one. Jerus: "clean break" - the save format moved, and nothing here reads
> the old shape.

**Uses:** [Sector](Sector.md) (16), [Good](Good.md) (13), [Statement](Statement.md) (4)

**Used by (19):** [BooksCheck](BooksCheck.md), [DataSave](DataSave.md), [EconomyManager](EconomyManager.md), [FreightViewCheck](FreightViewCheck.md), [FuelSplit](FuelSplit.md), [GoldMiningCheck](GoldMiningCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HomeRailCheck](HomeRailCheck.md), [HousingCheck](HousingCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [PortCheck](PortCheck.md), [RailCheck](RailCheck.md), [Sector](Sector.md), [SectorStatementCheck](SectorStatementCheck.md), [Sectors](Sectors.md), [TradeBandCheck](TradeBandCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [VanCheck](VanCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 24 | `public String key` |  |
| 25 | `public double cash` |  |
| 28 | `public double interest, propertyTax, maintenance, taxRate` | The three bills of the month and the rate it was taxed at, as set at the top of it. |
| 31 | `public double[] payrollPerType` | The held full-staffing payroll per job type, in local money, before the next statement is struck. |
| 45 | `public Double energyRatio, waterRatio, roadRatio, healthRatio` | ...and the four ratios its month was run at - power, water, the road and the clinics - as the sector held them when the save was taken (0.7.63). |
| 56 | `public boolean vansKnown` | Whether this sector's van fleet is a fact about the sector. |
| 58 | `public Map<String, Double> stock` |  |
| 59 | `public Map<String, Double> pantry` |  |
| 60 | `public Map<String, Double> pantryUsed` |  |
| 62 | `public LedgerState ledger` |  |
| 63 | `public StatementState statement` |  |
| 73 | `public double[] borrowingChargesLeft` | What its borrowing cost it up front and it is still to expense (0.7.102, A16): the month's charge by how many months it has still to run (index k, k months), to its last charge. |
| 85 | `public Map<String, Double> exported, imported` | The month's trade in units by good name: what it shipped and what it landed in the month the save was taken (A1, 0.7.46). |
| 94 | `public Map<String, Double> boughtLocal` | ...and the units of each good it bought at home in that month (FR2, 2026-10-18): the third of a bulk tonne's city-leg tonnes, which Freight's Haulage bills at the top of the next month with the two above (Sector.units... |
| 103 | `public Map<String, Double> writtenOff` | ...and the units of each good written off in that month (0.7.133, batch I8): stock a yard sold back or demolished could not hold, which the national accounts add back at the next strike - see Sector, WHAT A MONTH WROT... |
| 113 | `public Map<String, Double> powerActivity, powerPlanned` | The activity each of its buildings' draw was settled at that month, by the template's id (PL1, 2026-11-30): the one the load, the bill and the water works read until the next month settles it, and the one a forecast p... |
| 119 | `public Map<String, Double> powerRun` | ...and the run its own generation was at, where a brownout held it under the activity (Sector.powerRun()); a building with no line ran at it. |
| 131 | `public double atHome, abroad` |  |
| 159 | `public Map<String, Double> extras` | A sector's own state - a price it walks, an order book - by name. |
| 163 | `public double localSales, exports, otherRevenue, imports, salesToHouseholds` |  |
| 164 | `public Map<String, Double> purchasesBySupplier` |  |
| 165 | `public Map<String, Double> unitsSold` |  |
| 166 | `public Map<String, Double> unitsBought` |  |
| 167 | `public Map<String, SplitState> sold` |  |
| 168 | `public Map<String, SplitState> bought` |  |
| 170 | `public Map<String, Double> otherInputs` | The named non-goods part of the month's purchases. |
| 172 | `public double paidEarlier` | Sector.Ledger.paidEarlier (0.7.8); an older save reads none. |
| 174 | `public Map<String, Double> capitalBySupplier` | Sector.Ledger.capitalBySupplier (0.7.19): the builders' work on its premises this month, which the tax credit is struck on at the next strike. |
| 176 | `public double oldMetalSold` | Sector.Ledger.oldMetalSold (0.7.123, batch I4): its old steel sold to the yards this month, named apart at the strike. |
| 178 | `public double upkeepSold` | Sector.Ledger.upkeepSold (HL1): the upkeep sold to the city's services and the bank this month, in transit until the next strike. |
| 180 | `public double upkeepAsAgent` | ...and the part of it paid on as an agent (HO1; Sector.Ledger.upkeepAsAgent). |
| 182 | `public double householdServices` | The pending household-service receipt, named and struck next month (HC1). |
| 184 | `public double parkingLet` | Sector.Ledger.parkingLet (RES4): the bays let households this month, struck next month. |
| 186 | `public double unpaidSales` | Sector.Ledger.unpaidSales (HL2): the sales the households' settlement found nobody paid for, given back at the next strike. |
| 188 | `public double unpaidExempt` | Sector.Ledger.unpaidExempt (HL2, REV-HL2): the part of those exempt from the sales tax, the rent. |
| 190 | `public double paidToCity` | Sector.Ledger.paidToCity (FR3): the dues it pays the city this month, in its inputs. |
| 192 | `public Map<String, Double> servicesSold` | Sector.Ledger.servicesSold (FC2): the exports with no good behind them, by name (the builders' work sold abroad), in transit until the next strike. |
| 257 | `public double revenue, inputs, payroll, electricity, water, maintenance` |  |
| 258 | `public double operatingIncome, interest, propertyTax, salesTax, preTaxIncome, profitTax, netIncome` |  |
| 259 | `public double localSales, exports, otherRevenue, salesToHouseholds, localPurchases, imports` |  |
| 260 | `public Map<String, Double> purchasesBySupplier` |  |
| 261 | `public Map<String, SplitState> sold` |  |
| 262 | `public Map<String, SplitState> bought` |  |
| 263 | `public Map<String, Double> otherParts` |  |
| 265 | `public double upkeepAsAgent` | Sector.Statement.upkeepAsAgent (HO1); a save without it reads none. |
| 267 | `public double unpaidExempt` | Sector.Statement.unpaidExempt (HL2, REV-HL2); a save without it reads none. |
| 269 | `public Map<String, Double> otherInputs` | The named non-goods part of the input line. |
| 271 | `public double paidEarlier` | Sector.Statement.paidEarlier (0.7.8); an older save reads none. |
| 273 | `public Map<String, Double> capitalBySupplier` | Sector.Statement.capitalBySupplier and capitalTaxCredit (0.7.19); an older save reads none. |
| 274 | `public double capitalTaxCredit` |  |
| 276 | `public double borrowingCosts` | Sector.Statement.borrowingCosts (0.7.102, A16); an older save reads none, which is what it expensed. |
| 278 | `public double powerSold` | Sector.Statement.powerSold (0.7.112, batch I2); an older save reads none, which is what it sold. |
| 280 | `public double foreignIncome` | Sector.Statement.foreignIncome (HD1, 2026-10-29): the coupon on its dollars abroad, paid home and inside the profit; an older save reads none, which is what it earned. |
| 282 | `public Map<String, Double> servicesSold` | Sector.Statement.servicesSold (FC2): the struck month's exports with no good behind them, by name, inside its exports and revenue. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 316 | **type** `public final class SectorState` | One sector, as a save carries it. |
| 130 | 3 | **type** `public static final class SplitState` | A good's money in a save: what it sold or bought at home and abroad. |
| 134 | 10 | `static Map<String, SplitState> splitsOf(Map<Good, Sector.Split> from)` |  |
| 145 | 12 | `static Map<Good, Sector.Split> splitsTo(Map<String, SplitState> from)` |  |
| 162 | 92 | **type** `public static final class LedgerState` | The month in progress, unstruck. |
| 194 | 26 | `static LedgerState of(Sector.Ledger l)` _(in SectorState.LedgerState)_ |  |
| 221 | 32 | `Sector.Ledger toLedger()` _(in SectorState.LedgerState)_ |  |
| 256 | 81 | **type** `public static final class StatementState` | The month last struck. |
| 284 | 25 | `static StatementState of(Sector.Statement t)` _(in SectorState.StatementState)_ |  |
| 310 | 26 | `Sector.Statement toStatement()` _(in SectorState.StatementState)_ |  |

