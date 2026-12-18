# MoneyAudit.java - 1,828 lines · 46 methods · 9 constants · model

`ham/citybuildersim/MoneyAudit.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Where the money went this month, and whether it all went somewhere.
> 
> THE IDENTITY
> 
> Every dollar in the game sits in one of a handful of pools, as pools()
> reads them: the treasury (plus what a buyback between two presses has paid
> its holders outside the pools and the next month has not yet declared,
> since 0.7.1); every sector's cash, in Sectors.KEYS order; the
> construction sector's order book (a build is paid for up front and earned
> as the work is done, so the unearned part is money the builder holds and
> has not yet booked); the bank's cash, plus what it owes the central
> bank's window and less what it still owes the treasury for the city's paper
> (sold between two presses, paid for at the next settle); and, since 0.7.14,
> the city's fund's cash (TreasuryFund). Everything else -
> households, other cities, the world and, since 0.7.0, the central bank - is
> OUTSIDE, and money only ever crosses that boundary in a known set of ways:
> wages out, shopping and rent in, imports out, exports in, loans in,
> repayments and interest out, pensions and subsidies out, fees and wage tax
> in, the city's paper bought by households in and its coupons, principal and
> buybacks paid to them out (0.7.1) - and money the central bank makes in,
> and money paid back to it, which it destroys, out (Scope.MONEY).
> 
> So for one month tick:
> 
>     pooled(after) - pooled(before)  ==  inflows - outflows
> 
> and the difference between the two sides is the RESIDUAL. A residual is a
> dollar that appeared from nowhere or vanished into nothing, and every one of
> this codebase's money bugs - the quote that charged the city for a private
> investor's materials, the tax collected on money the sector kept, the VAT
> struck on sales nobody paid for - was a residual that nothing was measuring.
> 
> WHAT IT IS NOT
> 
> Not a second set of books. Every figure here is read off the statement the
> sector already wrote for the month, so this cannot disagree with the screen.
> What it CAN disagree with is the cash, and that is the point: a statement
> that says one thing while the bank balance moves by another is exactly what
> this catches. Internal flows - a shop paying a mill, a mill paying a mine,
> the city collecting a tax - are deliberately not listed. They cancel if both
> sides booked the same number, and show up as residual if they did not.
> 
> THE HOUSEHOLDS' IDENTITY (HL1, 2026-11-11)
> 
> The households are still outside the pools, but their savings are now
> reconciled against the DOMESTIC lines each month, a second strike beside the
> first (Households, householdsHeld()): the change in what they hold is what
> the pools paid them, less what they paid the pools, and the residual is money
> a household gained or lost that no line names. So a DOMESTIC line must be a
> household's - a line with no counterparty is not one, and is Scope.BOOK, as
> the write-offs' pools-side halves are - and a payment to a household, or from
> one to the world, has a line on each side, a pair, as the bonds' have. It is
> struck and kept (Game.getLastHouseholdsAudit()) and IS asserted now, by
> LongPlaytest.audit() and LongPlaytest.MoneyFixtures, at the pools' own tolerance:
> 
>     held(after) - held(before) == (toHouseholds - fromHouseholds) + own
> 
> Two kinds of term close it besides the pools' DOMESTIC lines. (K) Money in
> transit goes INTO householdsHeld(): the pools pay or are credited in one
> press, the households are handed or charged the same money at their next
> ... (37 more lines in the source)

**Uses:** [Sector](Sector.md) (18), [Sectors](Sectors.md) (14), [HomeMarket](HomeMarket.md) (10), [Game](Game.md) (8), [Trade](Trade.md) (4), [EconomyManager](EconomyManager.md) (2), [ForeignAccounts](ForeignAccounts.md) (2), [SupplierCredit](SupplierCredit.md) (2), [Equity](Equity.md) (2), [OldMetal](OldMetal.md) (2), [PopulationManager](PopulationManager.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [PriceLevel](PriceLevel.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [Healthcare](Healthcare.md) (1), [Education](Education.md) (1), [BondMarket](BondMarket.md) (1), [CentralBank](CentralBank.md) (1), [LicenceFees](LicenceFees.md) (1)

**Used by (135):** [AshbourneCheck](AshbourneCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [Bank](Bank.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankStanceCheck](BankStanceCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BorrowCheck](BorrowCheck.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBank](CentralBank.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DenominationCheck](DenominationCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [ER1Check](ER1Check.md), [EconomyManager](EconomyManager.md), [EducationCheck](EducationCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FamilyModel](FamilyModel.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignAccounts](ForeignAccounts.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoryCheck](HistoryCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HungerCheck](HungerCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InvestCheck](InvestCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBondMarket](KeptBondMarket.md), [KeptPaperFixture](KeptPaperFixture.md), [LandCheck](LandCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MaterialsCheck](MaterialsCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OrderBook](OrderBook.md), [OutsideCheck](OutsideCheck.md), [PackageCheck](PackageCheck.md), [ParkingCheck](ParkingCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PortCheck](PortCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerViewCheck](PowerViewCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PrizeCheck](PrizeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RateRuleCheck](RateRuleCheck.md), [RealEstate](RealEstate.md), [RefineryCheck](RefineryCheck.md), [ReformFields](ReformFields.md), [ReplayCheck](ReplayCheck.md), [RoadCheck](RoadCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [SectorsViewCheck](SectorsViewCheck.md), [ShortSellingCheck](ShortSellingCheck.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TreasuryCheck](TreasuryCheck.md), [VaultMoneysCheck](VaultMoneysCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md)

## Sections

| line | section |
|---:|---|
| 718 | HOW CLOSE IS CLOSE ENOUGH, AT ANY SIZE (0.7.54) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 611 | `MoneyAudit.Scope.DOMESTIC` |  |
| 611 | `MoneyAudit.Scope.TRADE` |  |
| 611 | `MoneyAudit.Scope.INCOME` |  |
| 611 | `MoneyAudit.Scope.FINANCIAL` |  |
| 611 | `MoneyAudit.Scope.VALUATION` |  |
| 611 | `MoneyAudit.Scope.RESERVE` |  |
| 611 | `MoneyAudit.Scope.MONEY` |  |
| 611 | `MoneyAudit.Scope.BOOK` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 106 | `MoneyAudit.Result.NONE` | `new Result(0, 0, 0, 0, 0, 0)` |  |
| 317 | `MoneyAudit.Households.NONE` | `new Households(0, 0, 0, 0, 0, 0, "", null)` |  |
| 462 | `MoneyAudit.PENSIONS_PAID` | `"- e PensionsPaid", WAGE_TAX = "+ e WageTax"` | The pensions' line and the wage tax's, whose struck figures the next sync hands on (HL2; Game.keepHandOn()). |
| 472 | `MoneyAudit.PUBLIC_PAYROLLS` | `{ "- bank Payroll", "- utilities UtilityPayroll", "- care Payroll", "- school...` | The strike's own labels for the public payrolls, whose sum the next sync hands on (publicPayrollsStruck()). |
| 477 | `MoneyAudit.OWN_LINES` | `{ "- households UnsettledIncome", "+ households UnsettledRent", "+ households...` | The households' own lines (HL1's nine; HL2 mended five and keeps these four as guards, held at nought) by the label households() notes them under, in the order it adds them; the first character is the sign each enters... |
| 626 | `MoneyAudit.POOL_NAMES` | `poolNames()` | The pools, by name: the city, every sector in the registry's order, the builders' order book, the bank, and since 0.7.14 the city's fund (on the end, so every other pool keeps its place). |
| 775 | `MoneyAudit.CENT` | `.01 * PriceLevel.FACTOR` | A harness's cent: 0.01 of a unit of a thousand dollars at today's prices, times PriceLevel.FACTOR - the least a money comparison has allowed, priced at the founding's level (EP1, the ship gate's review: the cent staye... |
| 778 | `MoneyAudit.RELATIVE_TOLERANCE` | `1e-12` | ...and the share of the figures compared that their own rounding is allowed past it: a part in a trillion. |
| 791 | `MoneyAudit.ULP_STEPS` | `64` | ...and the least a floor allows, in a double's steps at the size of the figures compared (0.7.64; 8 in 0.7.63): the most an identity held to a floor under a cent was measured to miss by, in steps of the figures it is ... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 108 | `public final int month` |  |
| 109 | `public final double before` |  |
| 110 | `public final double after` |  |
| 111 | `public final double inflows` |  |
| 112 | `public final double outflows` |  |
| 114 | `public final double residual` | (after - before) - (inflows - outflows). |
| 117 | `public final String detail` | Every pool and flow by name, for chasing a residual. |
| 126 | `public final java.util.Map<String, Double> figures` | The figures behind detail's lines, as the model recorded them (EP2): label to amount, in the order the lines were struck, a label struck twice keeping its first amount, and nothing for an amount of zero (detail prints... |
| 140 | `public final double[] poolsAtOpen` | The pools as this month's strike found them, and as it left them. |
| 141 | `public final double[] poolsAtClose` |  |
| 146 | `public final double tradeIn` | Goods and services sold abroad. |
| 148 | `public final double tradeOut` | ...and bought abroad. |
| 150 | `public final double incomeIn` | Interest received from foreign borrowers. |
| 152 | `public final double incomeOut` | ...and paid to foreign lenders. |
| 154 | `public final double financialIn` | Capital arriving from abroad. |
| 156 | `public final double financialOut` | ...and leaving. |
| 158 | `public final double valuationIn` | Foreign claims written off or settled, in the city's favour. |
| 160 | `public final double valuationOut` | ...and against it. |
| 162 | `public final double reserveIn` | Reserves sold for local money - the financing item, below the line. |
| 164 | `public final double reserveOut` | ...and bought with it. |
| 169 | `public final double moneyIn` | Money the central bank made and paid into the pools: advances, interest on reserves, the remittance. |
| 171 | `public final double moneyOut` | ...and money paid back to it, which it destroyed: repayments, and the window's and the advances' interest. |
| 176 | `public final double toHouseholds` | The sum of every DOMESTIC debit ("- ...") the strike recorded: what the pools paid households this month. |
| 178 | `public final double fromHouseholds` | The sum of every DOMESTIC credit ("+ ...") the strike recorded: what households paid the pools this month. |
| 319 | `public final int month` |  |
| 321 | `public final double before` | The households' savings as householdsHeld() read them at the top of the month. |
| 323 | `public final double after` | ...and at the strike. |
| 325 | `public final double toHouseholds` | What the pools paid households this month: Result.toHouseholds. |
| 327 | `public final double fromHouseholds` | What households paid the pools this month: Result.fromHouseholds. |
| 333 | `public final double own` | The households' own lines, signed: money their own settling made or lost with no pool on the other side. |
| 335 | `public final String detail` | The own lines by name, one to a line that is not zero, as Result.detail prints the pools'. |
| 337 | `public final java.util.Map<String, Double> figures` | The figures behind detail's lines, unrounded, label to amount, as Result.figures are (the label's sign is its direction; PublicWagesRestruck's amount is signed). |
| 339 | `public final double residual` | (after - before) - (toHouseholds - fromHouseholds) - own. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 102 | 1727 | **type** `public final class MoneyAudit` | Where the money went this month, and whether it all went somewhere. |
| 105 | 198 | **type** `public static final class Result` | One month's strike. |
| 181 | 1 | `public double moneyMade()` _(in MoneyAudit.Result)_ | What the month did to M0, as the audit saw it cross the edge. |
| 184 | 1 | `public double tradeBalance()` _(in MoneyAudit.Result)_ | Exports less imports. |
| 187 | 1 | `public double incomeBalance()` _(in MoneyAudit.Result)_ | What the city earns on foreign assets, less what it pays on foreign debts. |
| 190 | 1 | `public double currentAccount()` _(in MoneyAudit.Result)_ | The two together. |
| 193 | 1 | `public double financialAccount()` _(in MoneyAudit.Result)_ | Capital in less capital out. |
| 199 | 1 | `public double valuationChange()` _(in MoneyAudit.Result)_ | Claims forgiven or settled. |
| 208 | 1 | `public double foreignBalance()` _(in MoneyAudit.Result)_ | What the city's foreign position moved by this month. |
| 211 | 3 | `public double foreignIn()` _(in MoneyAudit.Result)_ | Everything crossing the edge that is foreign, in each direction. |
| 214 | 3 | `public double foreignOut()` _(in MoneyAudit.Result)_ |  |
| 219 | 1 | `public double reserveChange()` _(in MoneyAudit.Result)_ | What the treasury did to its own reserve stock this month. |
| 227 | 1 | `public double domesticIn()` _(in MoneyAudit.Result)_ | ...and everything crossing it that is not. |
| 228 | 1 | `public double domesticOut()` _(in MoneyAudit.Result)_ |  |
| 230 | 3 | `Result(int month, double before, double after, double inflows, double outflows, double residual)` _(in MoneyAudit.Result)_ |  |
| 234 | 4 | `Result(int month, double before, double after, double inflows, double outflows, double residual, String detail, double[] foreign)` _(in MoneyAudit.Result)_ |  |
| 239 | 5 | `Result(int month, double before, double after, double inflows, double outflows, double residual, String detail, double[] foreig...` _(in MoneyAudit.Result)_ |  |
| 245 | 5 | `Result(int month, double before, double after, double inflows, double outflows, double residual, String detail, double[] foreig...` _(in MoneyAudit.Result)_ |  |
| 251 | 29 | `Result(int month, double before, double after, double inflows, double outflows, double residual, String detail, double[] foreig...` _(in MoneyAudit.Result)_ |  |
| 282 | 4 | `public double figure(String label)` _(in MoneyAudit.Result)_ | The figure detail printed for this label, unrounded; 0 when no such line was struck (EP2). |
| 288 | 3 | `public double moved()` _(in MoneyAudit.Result)_ | What crossed the edge this month, both ways: the size the residual is read against (MoneyAudit.tolerance(), 0.7.54). |
| 293 | 4 | `public double relative()` _(in MoneyAudit.Result)_ | Residual as a share of what moved, so a $3 leak in a $3B city reads as 0. |
| 298 | 4 | `public String toString()` _(in MoneyAudit.Result)_ |  |
| 316 | 60 | **type** `public static final class Households` | One month's strike of the HOUSEHOLDS' identity (HL1, 2026-11-11), the second the audit makes, beside the pools': |
| 341 | 13 | `Households(int month, double before, double after, double toHouseholds, double fromHouseholds, double own, String detail, java....` _(in MoneyAudit.Households)_ |  |
| 356 | 4 | `public double figure(String label)` _(in MoneyAudit.Households)_ | The figure detail printed for this own line, unrounded; 0 when no such line was struck. |
| 362 | 3 | `public double moved()` _(in MoneyAudit.Households)_ | What crossed between the pools and the households this month, both ways: the size the residual is read against. |
| 367 | 3 | `public double relative()` _(in MoneyAudit.Households)_ | Residual as a share of what moved, as Result.relative() reads the pools' (what moved is held to at least 1, so a month nothing moved in reads 0, not noise). |
| 371 | 4 | `public String toString()` _(in MoneyAudit.Households)_ |  |
| 387 | 3 | `public static double householdsHeld(Game g)` | The households' savings, as the identity above reads them (HL1, 2026-11-11): HouseholdBalance's total LESS what a buyback between two presses has already paid them and the next month has not yet declared - the same ti... |
| 401 | 47 | `static double householdsInTransit(Game g)` | What the pools have paid, or been paid, that the households' savings have not yet felt (HL1, 2026-11-11), signed as it adds to what they hold: the pools pay or are credited in ONE press, and the households are handed ... |
| 450 | 3 | `private static double handOn(double kept, double live)` | A figure the strike kept for the next sync to hand on (HL2), or the live one before any strike kept it. |
| 455 | 5 | `static double publicWagesLive(Game g)` | The public wages live: everyone's wages less the sectors' own payrolls, what is left being the bank's, utilities', care's, schools', research's, safety's and transit's. |
| 465 | 5 | `static double publicPayrollsStruck(Result struck)` | The public payrolls the strike debited (HL2): what the next sync hands the households, Game.keepHandOn(). |
| 486 | 23 | `static Households households(Game g, double before, Result pools)` | Strikes the households' identity for the month: householdsHeld() now, against the opening figure, the sums the pools' strike recorded, and the households' OWN lines (HL1): faults of the model's, named here; HL2 mended... |
| 511 | 7 | `private static double ownLine(StringBuilder detail, java.util.Map<String, Double> figures, String label, double amount, int sign)` | One own line: noted as Result.detail's lines are when it is not zero, and its share of the own sum returned (sign 1 adds the amount, -1 takes it off). |
| 519 | 1 | `private MoneyAudit()` |  |
| 611 | 1 | **type** `public enum Scope` | WHICH SIDE OF WHICH BOUNDARY A FLOW CROSSES. |
| 614 | 3 | **type** `private interface Tagged` | Label, amount and scope, for one line of the month. |
| 615 | 1 | `double apply(String label, double amount, Scope scope)` _(in MoneyAudit.Tagged)_ |  |
| 628 | 10 | `private static String[] poolNames()` |  |
| 640 | 77 | `public static double[] pools(Game g)` | The pools, in POOL_NAMES order. |

### HOW CLOSE IS CLOSE ENOUGH, AT ANY SIZE (0.7.54) (lines 718-1828)

| line | len | member | says |
|---:|---:|---|---|
| 794 | 3 | `public static double tolerance(double scale)` | How far two money figures of about this size may miss and still agree: CENT, or RELATIVE_TOLERANCE of the size, whichever is more. |
| 805 | 6 | `public static double tolerance(double floor, double scale)` | ...for a comparison held to a floor of its own: the floor while RELATIVE_TOLERANCE of the size is under a cent, and past that the larger of the two - and since 0.7.63 the floor never under ULP_STEPS of a double's step... |
| 817 | 5 | `public static double pooled(Game g)` | Every dollar in the pools: the city's, its businesses', the builders' order book, and the bank's - plus what it owes the window, less what it owes for the city's paper - and the city's fund's (0.7.14). |
| 831 | 3 | `static Result strike(Game g, double before, double interestDue)` | Strikes the month. |
| 836 | 961 | `static Result strike(Game g, double before, double[] poolsBefore, double interestDue)` | As above, and with the opening pools the result can say which pool moved unexplained. |
| 1799 | 8 | `static double oldMetalBoughtOfHouseholds(Sectors sectors)` | What the Scrap Yards' struck statements bought of the households' old steel (0.7.123; OldMetal): their input billed by Trade.HOUSEHOLDS, which nothing else is. |
| 1809 | 5 | `static double unpaidSalesStruck(Sectors sectors)` | The sales nobody paid that the sellers' struck statements took off their revenue (HL2; Sector.UNPAID_SALES, a negative part), as a positive amount. |
| 1816 | 5 | `static double unpaidSalesInTransit(Sectors sectors)` | ...and those booked on the sellers' pending ledgers that no strike has taken yet (HL2): in their tills, never in the savings. |
| 1823 | 5 | `static double oldMetalInTransit(Sectors sectors)` | What the yards have bought of the households and paid into their savings (HouseholdBalance.creditScrappedCars()) that their books have not struck yet: in the savings, not yet out of the pools. |

