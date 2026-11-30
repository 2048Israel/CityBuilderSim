# SectorState.java - 304 lines · 6 methods · 0 constants · model

`ham/citybuildersim/SectorState.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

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
| 25 | `public String key` |  |
| 26 | `public double cash` |  |
| 29 | `public double interest, propertyTax, maintenance, taxRate` | The three bills of the month and the rate it was taxed at, as set at the top of it. |
| 32 | `public double[] payrollPerType` | The held full-staffing payroll per job type, in local money, before the next statement is struck. |
| 46 | `public Double energyRatio, waterRatio, roadRatio, healthRatio` | ...and the four ratios its month was run at - power, water, the road and the clinics - as the sector held them when the save was taken (0.7.63). |
| 57 | `public boolean vansKnown` | Whether this sector's van fleet is a fact about the sector. |
| 59 | `public Map<String, Double> stock` |  |
| 61 | `public Map<String, List<Double>> stockRest` | What each shed held past its stock's last digit (Sector.stockRest, MKR1): written only where there is any; none in a save from before 2026-11-29, which reads as none. |
| 62 | `public Map<String, Double> pantry` |  |
| 63 | `public Map<String, Double> pantryUsed` |  |
| 65 | `public LedgerState ledger` |  |
| 66 | `public StatementState statement` |  |
| 76 | `public double[] borrowingChargesLeft` | What its borrowing cost it up front and it is still to expense (0.7.102, A16): the month's charge by how many months it has still to run (index k, k months), to its last charge. |
| 88 | `public Map<String, Double> exported, imported` | The month's trade in units by good name: what it shipped and what it landed in the month the save was taken (A1, 0.7.46). |
| 97 | `public Map<String, Double> boughtLocal` | ...and the units of each good it bought at home in that month (FR2, 2026-10-18): the third of a bulk tonne's city-leg tonnes, which Freight's Haulage bills at the top of the next month with the two above (Sector.units... |
| 106 | `public Map<String, Double> writtenOff` | ...and the units of each good written off in that month (0.7.133, batch I8): stock a yard sold back or demolished could not hold, which the national accounts add back at the next strike - see Sector, WHAT A MONTH WROT... |
| 118 | `public double atHome, abroad` |  |
| 146 | `public Map<String, Double> extras` | A sector's own state - a price it walks, an order book - by name. |
| 150 | `public double localSales, exports, otherRevenue, imports, salesToHouseholds` |  |
| 151 | `public Map<String, Double> purchasesBySupplier` |  |
| 152 | `public Map<String, Double> unitsSold` |  |
| 153 | `public Map<String, Double> unitsBought` |  |
| 154 | `public Map<String, SplitState> sold` |  |
| 155 | `public Map<String, SplitState> bought` |  |
| 157 | `public Map<String, Double> otherInputs` | The named non-goods part of the month's purchases. |
| 159 | `public double paidEarlier` | Sector.Ledger.paidEarlier (0.7.8); an older save reads none. |
| 161 | `public Map<String, Double> capitalBySupplier` | Sector.Ledger.capitalBySupplier (0.7.19): the builders' work on its premises this month, which the tax credit is struck on at the next strike. |
| 163 | `public double oldMetalSold` | Sector.Ledger.oldMetalSold (0.7.123, batch I4): its old steel sold to the yards this month, named apart at the strike. |
| 165 | `public double upkeepSold` | Sector.Ledger.upkeepSold (HL1): the upkeep sold to the city's services and the bank this month, in transit until the next strike. |
| 167 | `public double householdServices` | The pending household-service receipt, named and struck next month (HC1). |
| 169 | `public double parkingLet` | Sector.Ledger.parkingLet (RES4): the bays let households this month, struck next month. |
| 171 | `public double paidToCity` | Sector.Ledger.paidToCity (FR3): the dues it pays the city this month, in its inputs. |
| 173 | `public Map<String, Double> servicesSold` | Sector.Ledger.servicesSold (FC2): the exports with no good behind them, by name (the builders' work sold abroad), in transit until the next strike. |
| 232 | `public double revenue, inputs, payroll, electricity, water, maintenance` |  |
| 233 | `public double operatingIncome, interest, propertyTax, salesTax, preTaxIncome, profitTax, netIncome` |  |
| 234 | `public double localSales, exports, otherRevenue, salesToHouseholds, localPurchases, imports` |  |
| 235 | `public Map<String, Double> purchasesBySupplier` |  |
| 236 | `public Map<String, SplitState> sold` |  |
| 237 | `public Map<String, SplitState> bought` |  |
| 238 | `public Map<String, Double> otherParts` |  |
| 240 | `public Map<String, Double> otherInputs` | The named non-goods part of the input line. |
| 242 | `public double paidEarlier` | Sector.Statement.paidEarlier (0.7.8); an older save reads none. |
| 244 | `public Map<String, Double> capitalBySupplier` | Sector.Statement.capitalBySupplier and capitalTaxCredit (0.7.19); an older save reads none. |
| 245 | `public double capitalTaxCredit` |  |
| 247 | `public double borrowingCosts` | Sector.Statement.borrowingCosts (0.7.102, A16); an older save reads none, which is what it expensed. |
| 249 | `public double powerSold` | Sector.Statement.powerSold (0.7.112, batch I2); an older save reads none, which is what it sold. |
| 251 | `public double foreignIncome` | Sector.Statement.foreignIncome (HD1, 2026-10-29): the coupon on its dollars abroad, paid home and inside the profit; an older save reads none, which is what it earned. |
| 253 | `public Map<String, Double> servicesSold` | Sector.Statement.servicesSold (FC2): the struck month's exports with no good behind them, by name, inside its exports and revenue. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 282 | **type** `public final class SectorState` | One sector, as a save carries it. |
| 117 | 3 | **type** `public static final class SplitState` | A good's money in a save: what it sold or bought at home and abroad. |
| 121 | 10 | `static Map<String, SplitState> splitsOf(Map<Good, Sector.Split> from)` |  |
| 132 | 12 | `static Map<Good, Sector.Split> splitsTo(Map<String, SplitState> from)` |  |
| 149 | 80 | **type** `public static final class LedgerState` | The month in progress, unstruck. |
| 175 | 23 | `static LedgerState of(Sector.Ledger l)` _(in SectorState.LedgerState)_ |  |
| 199 | 29 | `Sector.Ledger toLedger()` _(in SectorState.LedgerState)_ |  |
| 231 | 73 | **type** `public static final class StatementState` | The month last struck. |
| 255 | 23 | `static StatementState of(Sector.Statement t)` _(in SectorState.StatementState)_ |  |
| 279 | 24 | `Sector.Statement toStatement()` _(in SectorState.StatementState)_ |  |

