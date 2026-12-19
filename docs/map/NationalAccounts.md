# NationalAccounts.java - 1,762 lines · 152 methods · 6 constants · model

`ham/citybuildersim/NationalAccounts.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's GDP, measured properly, plus the government's own books.
> 
> WHY THE OLD FIGURE WENT NEGATIVE
> 
> getMonthGdp() did two wrong things at once:
> 
>     GDP = totalWage + industrialHandler.getNetIncome() + commercialHandler.getNetIncome();
>     return Math.round((yearGDP / 12) * 100) / 100;
> 
> It ASSIGNED one thing and RETURNED another - the annualised figure divided by
> twelve, which is a different number that had been computed a month earlier.
> And what it assigned was an income-approach GDP with only two of its terms:
> wages plus profits. Once businesses started paying interest their profits went
> negative, swamped the wage bill, and the whole economy read as negative output
> while its shops were plainly full and its builders busy.
> 
> Profit is not production. A city where every firm loses money still grows food,
> builds houses and houses people, and GDP has to say so.
> 
> HOW IT IS MEASURED NOW
> 
> The expenditure approach - what everything produced actually gets spent on:
> 
>     GDP = C + I + G + NX
> 
>   C   households buying goods from shops, and paying rent for somewhere to live
>   I   construction work put in place, plus the change in stock held
>   G   what the city spends running the services it owns
>   NX  exports less imports; nothing is exported yet, so this is negative
> 
> Only FINAL spending is counted, which is what keeps intermediate trade from
> being counted twice: the food a store buys from a mill is not in C - only the
> food the store then sells to a household is. Imports are subtracted for the
> same reason, because they were produced somewhere else.
> 
> It cannot go negative for a bad month of trading, which is the whole point.
> 
> WHY IT WENT NEGATIVE ANYWAY, AND THE TWO ARITHMETIC ERRORS BEHIND IT
> 
> A hand-played city of 37,730 people reported monthly GDP of -$446,424 for a
> hundred months while its shops were full, its builders busy and its net income
> positive. The line above claimed only net exports could be negative. It was
> wrong twice.
> 
> 1. IMPORTED MATERIALS WERE SUBTRACTED AND NEVER ADDED BACK.
> 
>    Construction materials bought abroad were counted as an import the month
>    they were bought, but the stockpile they went into was not counted as
>    anything - inventory only ever meant food. So ordering 8,000 houses took
>    $480,000 straight off GDP on the spot, and the houses those materials
>    became were recognised gradually over the following years as construction
>    work. Buy in bulk and the city's measured output collapses in the month it
>    invests the most, which is exactly backwards.
> 
>    Materials in the yard are inventory. They are counted as such now, so the
>    import and the stock-build cancel in the month of purchase and the value
>    appears as output only when the work is actually put in place.
> 
> 2. INVENTORY WAS VALUED, NOT MEASURED.
> 
> ... (12 more lines in the source)

**Uses:** [Good](Good.md) (28), [EstateCustody](EstateCustody.md) (1)

**Used by (69):** [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowCheck](BorrowCheck.md), [BudgetLines](BudgetLines.md), [CarCheck](CarCheck.md), [CityNeeds](CityNeeds.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DebtManager](DebtManager.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DenominationCheck](DenominationCheck.md), [DeskCheck](DeskCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EconomyManager](EconomyManager.md), [EconomyPage](EconomyPage.md), [EducationCheck](EducationCheck.md), [FinanceFigures](FinanceFigures.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [FuelSplit](FuelSplit.md), [FundCheck](FundCheck.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GdpOverYearCheck](GdpOverYearCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GovernmentFlow](GovernmentFlow.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundInputCheck](GroundInputCheck.md), [HealthCheck](HealthCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdCheck](HouseholdCheck.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [Pieces](Pieces.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [ReformFields](ReformFields.md), [ReformFlowTwin](ReformFlowTwin.md), [ReformTwin](ReformTwin.md), [SankeyCheck](SankeyCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [SlopeCheck](SlopeCheck.md), [TreasuryCheck](TreasuryCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md)

## Sections

| line | section |
|---:|---|
| 85 | · GDP components |
| 126 | · government income |
| 177 | EVERY OTHER GOOD A SECTOR HOLDS IS THE FIFTH TERM (0.7.58, batch J1c) |
| 568 | · AND THE BOUTIQUE'S STOCKROOM IS THE FOURTH TERM (2026-09-17) |
| 602 | · A YARD SOLD BACK FULL IS WRITTEN OFF, NOT UNPRODUCED (0.7.133, |
| 627 | · EVERY TERM ADDS ITS WRITE-OFF BACK (0.7.136, batch FX1) |
| 1073 | · THE CITY'S PAPER ON AMORTISED COST (CD3, spec-city-debt.md section 5) |
| 1111 | · THE INFLATION UPLIFT ON LINKED BONDS (CD5, spec-city-debt.md 5.3-5.4) |
| 1156 | · THE EXCHANGE ON FOREIGN DEBT (CD7) |
| 1274 | THE MONTH THE GOVERNMENT ACTUALLY HAD |
| 1423 | · GDP |
| 1488 | · growth |
| 1573 | · government |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 83 | `NationalAccounts.HISTORY_MONTHS` | `120` | How many months of GDP the rolling history keeps - ten years - and the most a load seeds it with (seedHistory()). |
| 262 | `NationalAccounts.HELD` | `{ Good.CROPS, Good.VANS, Good.ROLLING_STOCK, Good.PETROL, Good.DIESEL, Good.L...` | The goods the fifth term measures, in the order the save keeps their units (slots 15 on, EconomyManager.getNationalAccountsState()): a new one goes on the end. |
| 269 | `NationalAccounts.HELD_BEFORE_FUEL` | `3` | ...and how many of them a save from 0.7.58 to 0.7.61 carries: the three before FUEL, which such a city held none of. |
| 272 | `NationalAccounts.HELD_WITH_FUEL` | `4` | ...and how many a save from 0.7.62 to 0.7.75 carries: the three and FUEL, which FuelSplit makes PETROL and DIESEL. |
| 275 | `NationalAccounts.NOT_HELD` | `Good.CARS` | ...and the one good a sector holds that no term measures, and why: see EVERY OTHER GOOD A SECTOR HOLDS. |
| 1302 | `NationalAccounts.GOVERNMENT_SLOTS_WITH_GRANTS` | `20` | The slots a block carries once EI and the grants are on it (2026-09-11): the grant bill is saved[19]. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 87 | `private double consumptionGoods` |  |
| 88 | `private double consumptionHousing` |  |
| 95 | `private double consumptionPower` | What the households paid the utility for their homes' power this month (PW8, REV-PW8 P1-3): final consumption, as PCE counts household electricity (BEA, NIPA table 2.4.5, "Electricity"), booked after the settlement th... |
| 96 | `private double investmentConstruction` |  |
| 97 | `private double investmentInventories` |  |
| 99 | `private double investmentValuables` | Newly mined fine gold acquired by the mint as valuables, before monetization (GD4). |
| 100 | `private double government` |  |
| 101 | `private double importsFood` |  |
| 102 | `private double importsMaterials` |  |
| 118 | `private double importsRawMaterial` | Raw material the businesses buy abroad - every sector's imports but Retail's food and Construction's materials, and the strategic reserve's crude (EconomyManager.updateNationalAccounts()) - and what the city ships bac... |
| 119 | `private double exports` |  |
| 121 | `private double gdp` |  |
| 124 | `private final List<Double> history` | Monthly GDP, oldest first. |
| 128 | `private double taxBusiness` |  |
| 129 | `private double taxIndustrial` |  |
| 130 | `private double taxSales` |  |
| 131 | `private double taxWage` |  |
| 133 | `private double capitalGainsTax, dividendTax` | HT1 cash receipts, reported separately from the wage and company taxes. |
| 134 | `private double[] custody` | cash, book received, loss, retirement gain, USD, cars, book held, reserved city face |
| 142 | `private double capitalTaxAssessed, capitalTaxOutstanding, capitalTaxWrittenOff, capitalTaxConsolidated` |  |
| 154 | `private double utilityIncome` |  |
| 155 | `private double landSales` |  |
| 163 | `private double propertyTax` | Property tax. |
| 165 | `private double interestExpense` |  |
| 166 | `private double capitalSpending` |  |
| 167 | `private double landPurchases` |  |
| 173 | `private double lastFoodVolume` | Stock held at the end of last month, in UNITS, so the change can be measured as a volume rather than as a value. |
| 174 | `private double lastMaterialUnits` |  |
| 175 | `private double lastLuxuryUnits` |  |
| 277 | `private final double[] lastHeldUnits` |  |
| 280 | `private final double[] heldWrittenOffUnits` | The month's units of each good in HELD written off with the yard that held them (0.7.133): a flow, read in the month it is handed in. |
| 283 | `private double foodWrittenOffVolume, materialsWrittenOffUnits, luxuriesWrittenOffUnits` | ...and the first three terms' (0.7.136, batch FX1): the food written off, as the fixed-weight volume foodUnits is; the materials and the luxuries, in units. |
| 286 | `private final double[] writtenOffAddedBack` | What each term added back of the month's write-offs, at the price it measured the change at: food, materials, luxuries, HELD's goods (0.7.136). |
| 289 | `private boolean heldBaselineKnown` | Whether lastHeldUnits is a real baseline: false only after loading a save from before 0.7.58, whose first month books no change in these goods. |
| 311 | `private double invFood` | The three parts of the inventory term, kept so a diagnostic can say which one moved rather than leaving the reader to infer it from the total. |
| 312 | `private double invMaterials` |  |
| 313 | `private double invLuxuries` |  |
| 314 | `private double invHeld` |  |
| 329 | `private boolean inventoryBaselineKnown` | Whether last month's stock is actually known. |
| 867 | `private double contributions` | Pension contributions in, pensions out. |
| 868 | `private double pensions` |  |
| 871 | `private double eiPremiums` | EI premiums in; EI benefits and student grants out. |
| 872 | `private double eiBenefits` |  |
| 873 | `private double studentGrants` |  |
| 876 | `private double healthPremiums` | The health premium off every wage, in; a revenue line beside the EI premium (2026-09-19). |
| 879 | `private double studentLoanInterest` | Interest the graduates paid on their student loans, in; a revenue line beside the premiums (2026-09-21). |
| 909 | `private double centralBankRemittance, centralBankInterest` | THE CENTRAL BANK'S TWO LINES (0.7.0): its profit remitted to the treasury, in; the interest the treasury paid it on its advances, out. |
| 930 | `private double mortgagePremiums, mortgageClaims` | THE CITY'S MORTGAGE INSURANCE (0.7.11): the premiums the landlords paid on the mortgages written this month, in; what the insurance paid the bank on insured mortgages the month's defaults wrote down, out. |
| 944 | `private double homePropertyTax, homeClosingTax, homePremiums, homeClaims` | WHAT THE OWNERS OF HOMES PAY THE TREASURY, AND WHAT IT PAYS FOR THEM (HO1): the property tax (their bills and a forced sale's), the closing tax, the premiums on the loans the city insures, and what its insurance paid ... |
| 968 | `private double feesUnpaid` | WHAT THE CITY WROTE OFF OF ITS OWN CHARGES (HL2, REV-HL2): the healthcare fees, the tuition, the fares and the fuel duty in a petrol bill that the city booked when it charged them and that no household could pay (Game... |
| 988 | `private double fundTransfer` | THE TRANSFER FROM THE CITY'S FUND (0.7.14): the withdrawal dial's share of the fund's value (0.7.48; by default a twelfth of TreasuryFund.TRANSFER_RATE, Norway's fiscal rule), paid from its cash and over the default f... |
| 1001 | `private double foodAssistance` | FOOD ASSISTANCE (0.7.43): the vouchers the treasury paid toward the households' groceries, a transfer like EI - a spending line, with its own setter for the fund transfer's reason: Game moves the cash where it is paid... |
| 1044 | `private double cityRepairs, arrearsPaid, reserveCrudeBought, reserveCrudeSold` | EVERY MONTHLY TREASURY FLOW INSIDE THE BUDGET'S TOTALS (0.7.102, Jerus's A15: "rec plus maintenance ... |
| 1066 | `private double publicIpCharges` | The licence the city's own patented works paid abroad at the month's strike (R2c-P; Game.settlePublicLicences()) - a spending line, saved on the government block's end. |
| 1097 | `private double interestNotCash, retiredGain` |  |
| 1139 | `private double inflationUplift, upliftPaid` |  |
| 1180 | `private double debtExchangeGain` |  |
| 1198 | `private double fuelDuty` | THE FUEL DUTY (0.7.103, batch P4; Jerus's A7): a duty a litre on the drivers' petrol at the pump (TaxPolicy, THE FUEL DUTY), a revenue line of its own - in the cash through the tax take, as the fares are, and set besi... |
| 1213 | `private double portDues` | THE PORT DUES (FR3, docs/queue/FR3.md; D9): what Freight's Ports division paid the city on the tonnes across its berths, a revenue line of its own - in the cash through the tax take, as the fuel duty is, from the divi... |
| 1231 | `private double safetySpending` | The police and the prisons: payroll and upkeep. |
| 1236 | `private double researchSpending` | The research grants' posts and laboratories (R3): the pay of the posts and the labs' other costs. |
| 1252 | `private double transitFares, transitSpending` | Fares in, the buses' and trams' wage bill out. |
| 1263 | `private double healthFees` | Patient and funeral fees in, the health service's bill out. |
| 1264 | `private double healthSpending` |  |
| 1267 | `private double educationFees` | Tuition in, and what the schools cost. |
| 1268 | `private double educationSpending` |  |
| 1271 | `private double subsidies` | What the city paid to hold a loss-making sector at break-even. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 80 | 1683 | **type** `public class NationalAccounts` | The city's GDP, measured properly, plus the government's own books. |

### GDP components (lines 85-125)

### government income (lines 126-176)

| line | len | member | says |
|---:|---:|---|---|
| 135 | 4 | `public void setEstateCustody(EstateCustody owner)` | cash, book received, loss, retirement gain, USD, cars, book held, reserved city face |
| 139 | 1 | `public double getUnclaimedReceipts()` |  |
| 140 | 1 | `public double getCustodyDebtGain()` |  |
| 141 | 1 | `public double[] getCustodyDisclosures()` |  |
| 143 | 4 | `public void setCapitalTaxClaims(double assessed, double outstanding, double writtenOff, double consolidated)` |  |
| 147 | 1 | `public double getCapitalTaxAssessed()` |  |
| 148 | 1 | `public double getCapitalTaxOutstanding()` |  |
| 149 | 1 | `public double getCapitalTaxWrittenOff()` |  |
| 150 | 1 | `public double getCapitalTaxConsolidated()` |  |
| 151 | 1 | `public void setInvestmentTaxes(double gains, double dividends)` |  |
| 152 | 1 | `public double getCapitalGainsTax()` |  |
| 153 | 1 | `public double getDividendTax()` |  |

### EVERY OTHER GOOD A SECTOR HOLDS IS THE FIFTH TERM (0.7.58, batch J1c) (lines 177-1072)

| line | len | member | says |
|---:|---:|---|---|
| 346 | 29 | `public void restore(double gdp, double lastFoodVolume, double consumptionGoods, double consumptionHousing, double investmentCon...` | Puts back the month a save was taken in. |
| 386 | 1 | `public double getLastFoodVolume()` | Last month's food inventory, as a VOLUME. |
| 387 | 1 | `public double getLastMaterialUnits()` |  |
| 388 | 1 | `public double getLastLuxuryUnits()` |  |
| 389 | 1 | `public double getInvFood()` |  |
| 390 | 1 | `public double getInventoryFood()` |  |
| 391 | 1 | `public double getInventoryMaterials()` |  |
| 392 | 1 | `public double getInventoryLuxuries()` |  |
| 394 | 1 | `public double getInventoryHeld()` | The fifth term: the change in every good in HELD that the sectors hold, priced at what one costs to bring in (0.7.58). |
| 396 | 1 | `public double[] getLastHeldUnits()` | Last month's units of each good in HELD, in its order (0.7.58). |
| 398 | 1 | `public double[] getHeldWrittenOff()` | The month's units of each good in HELD destroyed with the yard that held them, in its order, added back before the change was measured (0.7.133). |
| 400 | 1 | `public double getFoodWrittenOff()` | The month's food destroyed with the warehouse that held it, as a volume at fixed weights, added back before the change was measured (live since 0.7.136). |
| 402 | 1 | `public double getMaterialsWrittenOff()` | ...the materials plants' units (0.7.136). |
| 404 | 1 | `public double getLuxuriesWrittenOff()` | ...the luxuries' pieces (0.7.136). |
| 406 | 1 | `public double[] getWrittenOffAddedBack()` | What the month's terms added back of what was written off, at the price each measured the change at - {food, materials, luxuries, HELD's goods} (0.7.136): none in a month that books no change. |
| 407 | 1 | `public boolean isBaselineKnown()` |  |
| 414 | 9 | `public void restoreHeld(double[] lastHeld)` | ...and the units of HELD's goods last month (0.7.58), or null for a save from before them: then the first month books no change in them, rather than booking every fleet in the city as that month's output. |
| 436 | 12 | `public void update(double retailSales, double rentPaid, double constructionWorkDone, double foodUnits, double foodStockWrittenO...` | Measures the month. |
| 455 | 13 | `public void update(double retailSales, double rentPaid, double constructionWorkDone, double foodUnits, double foodStockWrittenO...` | ...and with every other good the sectors hold (0.7.58): heldUnits and heldPrices in HELD's order - the units held, every sector's stock and pantry together, and what one costs to bring in today. |
| 476 | 13 | `public void update(double retailSales, double rentPaid, double constructionWorkDone, double foodUnits, double foodStockWrittenO...` | ...and with the units of HELD's goods written off this month (0.7.133), in HELD's order, or null for none: stock destroyed with the yard that held it, added back before the change is measured as food's write-off is - ... |
| 496 | 14 | `public void update(double retailSales, double rentPaid, double constructionWorkDone, double foodUnits, double foodStockWrittenO...` | ...and with the materials and the luxuries written off this month (0.7.136, batch FX1), each in its own units beside its stock, as food's is: every term adds its write-off back - see EVERY TERM ADDS ITS WRITE-OFF BACK. |
| 511 | 216 | `public void update(double retailSales, double rentPaid, double constructionWorkDone, double foodUnits, double foodStockWrittenO...` |  |
| 729 | 6 | `private double guardedGdp()` | C + I + G + NX under the relative rounding guard above. |
| 741 | 5 | `public void bookHomesPower(double billed)` | The homes' power the month's settlement billed, booked into the month's C (PW8, REV-PW8 P1-3). |
| 748 | 4 | `private static double held(double[] values, int i)` | One good's figure from an array in HELD's order: 0 past its end, for null, or for anything not a finite number. |
| 763 | 7 | `public void updateGovernment(double business, double industrial, double sales, double wage, double utilities, double land, doub...` | The city's own budget for the month. |
| 783 | 8 | `public void updateGovernment(double business, double industrial, double sales, double wage, double utilities, double land, doub...` | The same, with the pension flows. |
| 793 | 10 | `public void updateGovernment(double business, double industrial, double sales, double wage, double utilities, double land, doub...` | The same again with healthcare but no schools, for the older callers. |
| 816 | 11 | `public void updateGovernment(double business, double industrial, double sales, double wage, double utilities, double land, doub...` | The same again, with healthcare. |
| 839 | 26 | `public void updateGovernment(double business, double industrial, double sales, double wage, double utilities, double land, doub...` | ...and with what the city paid to keep a sector alive. |
| 881 | 3 | `public void setOutsideLines(double eiPremiums, double eiBenefits, double studentGrants)` |  |
| 886 | 4 | `public void setOutsideLines(double eiPremiums, double eiBenefits, double studentGrants, double healthPremiums)` | ...and with the health premium beside them (2026-09-19). |
| 892 | 8 | `public void setOutsideLines(double eiPremiums, double eiBenefits, double studentGrants, double healthPremiums, double studentLo...` | ...and the student loan interest beside those (2026-09-21). |
| 911 | 4 | `public void setCentralBankLines(double remittance, double interest)` |  |
| 917 | 1 | `public double getCentralBankRemittance()` | What the central bank remitted: its profit, which is the interest the city paid itself less what reserves cost. |
| 919 | 1 | `public double getCentralBankInterest()` | What the treasury paid the central bank on its advances. |
| 932 | 4 | `public void setMortgageInsuranceLines(double premiums, double claims)` |  |
| 946 | 6 | `public void setHomeLines(double property, double closing, double premiums, double claims)` |  |
| 954 | 1 | `public double getHomePropertyTax()` | The property tax the owners of homes paid this month, a forced sale's with it: part of the property tax's line. |
| 956 | 1 | `public double getHomeClosingTax()` | The closing tax the buyers of homes paid this month: part of the property tax's line. |
| 958 | 1 | `public double getHomePremiums()` | The premiums the buyers of homes paid the city's insurance this month: part of the premiums' line. |
| 960 | 1 | `public double getHomeClaims()` | What the city's insurance paid the bank this month on the owners' loans: part of the claims' line. |
| 970 | 1 | `public void setFeesUnpaid(double amount)` |  |
| 972 | 1 | `public double getFeesUnpaid()` | The city's own charges no household could pay this month: a spending line, "Fees nobody paid" (BudgetLines). |
| 975 | 1 | `public double getMortgagePremiums()` | The premiums the landlords and the buyers of homes paid the city's insurance this month - a revenue line. |
| 990 | 1 | `public void setFundTransfer(double transfer)` |  |
| 993 | 1 | `public double getFundTransfer()` | What the city's fund paid the budget this month - a revenue line. |
| 1003 | 1 | `public void setFoodAssistance(double paid)` |  |
| 1006 | 1 | `public double getFoodAssistance()` | What the treasury paid toward the households' groceries this month - a spending line. |
| 1047 | 1 | `public void setCityRepairs(double paid)` | The month's repairs to the city's own buildings, as paid - a spending line (0.7.102). |
| 1049 | 1 | `public void setArrearsPaid(double paid)` | What the treasury paid down of what it owed the businesses this month - a spending line (0.7.102). |
| 1051 | 4 | `public void setReserveCrude(double bought, double sold)` | The strategic reserve's crude bought and sold at the month's strike - a spending line and a revenue line (0.7.102). |
| 1057 | 1 | `public double getCityRepairs()` | What the treasury paid this month to keep the city's own buildings up - a spending line since 0.7.102. |
| 1059 | 1 | `public double getArrearsPaid()` | What the treasury paid down this month of what it owed the businesses - a spending line since 0.7.102. |
| 1061 | 1 | `public double getReserveCrudeBought()` | The crude the treasury paid for at the month's strike, for the strategic reserve - a spending line since 0.7.102. |
| 1063 | 1 | `public double getReserveCrudeSold()` | ...and what the reserve's crude sold for - a revenue line since 0.7.102. |
| 1069 | 1 | `public void setPublicIpCharges(double charges)` | Sets the month's public works' licence (R2c-P), a spending line; a figure below 0 is 0. |
| 1071 | 1 | `public double getPublicIpCharges()` | The licence the city's own patented works paid abroad this month - a spending line (R2c-P). |

### THE CITY'S PAPER ON AMORTISED COST (CD3, spec-city-debt.md section 5) (lines 1073-1110)

| line | len | member | says |
|---:|---:|---|---|
| 1100 | 4 | `public void setDebtBooks(double interestNotCash, double retiredGain)` | The month's amortisation and the gain on paper retired in its window, as the strike hands them over. |
| 1106 | 1 | `public double getInterestNotCash()` | The discount the month amortised on the city's paper: the non-cash part of its interest (below nothing for a premium). |
| 1109 | 1 | `public double getRetiredGain()` | The gain (below nothing, a loss) on the paper the city retired in the window: the carrying value less the price. |

### THE INFLATION UPLIFT ON LINKED BONDS (CD5, spec-city-debt.md 5.3-5.4) (lines 1111-1155)

| line | len | member | says |
|---:|---:|---|---|
| 1142 | 4 | `public void setInflationUplift(double inflationUplift, double upliftPaid)` | The month's indexation booked and the uplift paid in cash, as the strike hands them over. |
| 1148 | 1 | `public double getInflationUplift()` | The month's inflation uplift on the linked bonds, booked: an expense of the budget, not cash; below nothing in a deflation month. |
| 1151 | 1 | `public double getUpliftPaidInCash()` | The uplift the month paid in cash: a linker's last month, the indexed principal over its face. |
| 1154 | 1 | `public double getUpliftNotCash()` | The part of the uplift that is not cash: what was booked less what was paid. |

### THE EXCHANGE ON FOREIGN DEBT (CD7) (lines 1156-1273)

| line | len | member | says |
|---:|---:|---|---|
| 1183 | 3 | `public void setDebtExchangeGain(double gain)` | The month's exchange gain (a loss below nothing) on the city's foreign-currency debt, as the reprice hands it over. |
| 1188 | 1 | `public double getDebtExchangeGain()` | The exchange gain (below nothing, a loss) on the city's foreign-currency debt this month: in the result, not in the totals, not cash. |
| 1200 | 1 | `public void setFuelDuty(double duty)` |  |
| 1203 | 1 | `public double getFuelDuty()` | The fuel duty the drivers paid on their petrol this month - a revenue line (0.7.103). |
| 1215 | 1 | `public void setPortDues(double dues)` |  |
| 1218 | 1 | `public double getPortDues()` | The port dues Freight paid on its berths' tonnes this month - a revenue line (FR3). |
| 1220 | 1 | `public double getMortgageClaims()` | What the city's insurance paid the bank this month on insured mortgages written down - a spending line. |
| 1222 | 1 | `public double getEiPremiums()` |  |
| 1224 | 1 | `public double getHealthPremiums()` | What the health premium raised this month - a government revenue line, against the health service's cost. |
| 1226 | 1 | `public double getStudentLoanInterest()` | What the graduates paid in interest on their student loans this month - a government revenue line; the principal is not one. |
| 1227 | 1 | `public double getEiBenefits()` |  |
| 1228 | 1 | `public double getStudentGrants()` |  |
| 1232 | 1 | `public void setSafetySpending(double spending)` |  |
| 1233 | 1 | `public double getSafetySpending()` |  |
| 1237 | 1 | `public void setResearchSpending(double spending)` |  |
| 1238 | 1 | `public double getResearchSpending()` |  |
| 1254 | 4 | `public void setTransitLines(double spending, double fares)` |  |
| 1259 | 1 | `public double getTransitSpending()` |  |
| 1260 | 1 | `public double getTransitFares()` |  |
| 1272 | 1 | `public double getSubsidies()` |  |

### THE MONTH THE GOVERNMENT ACTUALLY HAD (lines 1274-1422)

| line | len | member | says |
|---:|---:|---|---|
| 1304 | 57 | `double[] governmentToSave()` |  |
| 1362 | 53 | `void restoreGovernment(double[] saved)` |  |
| 1416 | 1 | `public double getContributions()` |  |
| 1417 | 1 | `public double getPensions()` |  |
| 1418 | 1 | `public double getHealthFees()` |  |
| 1419 | 1 | `public double getHealthSpending()` |  |
| 1420 | 1 | `public double getEducationFees()` |  |
| 1421 | 1 | `public double getEducationSpending()` |  |

### GDP (lines 1423-1487)

| line | len | member | says |
|---:|---:|---|---|
| 1425 | 1 | `public double getConsumption()` |  |
| 1426 | 1 | `public double getInvestment()` |  |
| 1427 | 3 | `public double getNetExports()` |  |
| 1431 | 1 | `public double getConsumptionGoods()` |  |
| 1432 | 1 | `public double getConsumptionHousing()` |  |
| 1434 | 1 | `public double getConsumptionPower()` | The households' homes' power, the third part of C (PW8). |
| 1436 | 1 | `private void setHomesPower(double billed)` | The homes' power in C: nothing that is not a number or below nothing (PW8). |
| 1437 | 1 | `public double getInvestmentConstruction()` |  |
| 1438 | 1 | `public double getInvestmentInventories()` |  |
| 1439 | 1 | `public double getInvestmentValuables()` |  |
| 1442 | 1 | `void restoreValuables(double value)` | The saved month's valuables acquisition, alongside its other restored GDP components. |
| 1444 | 1 | `void restoreHomesPower(double value)` | A save's homes' power in C (PW8); a file without it reads nothing. |
| 1445 | 1 | `public double getGovernment()` |  |
| 1446 | 1 | `public double getImportsFood()` |  |
| 1447 | 1 | `public double getImportsMaterials()` |  |
| 1448 | 1 | `public double getImportsRawMaterial()` |  |
| 1449 | 1 | `public double getExports()` |  |
| 1450 | 3 | `public double getTotalImports()` |  |
| 1454 | 1 | `public double getGdp()` |  |
| 1457 | 8 | `public double getAnnualGdp()` | The last twelve months, or as many as there are - not gdp * 12. |
| 1471 | 6 | `public double getAnnualisedGdp()` | A year of output as every screen reads it (UX15; ui/Pieces.annualGdp() until then, which now hands this on): the last twelve months', a shorter history scaled up to a year, 0 with none recorded - the GDP the strip sho... |
| 1484 | 3 | `public double getGdpPerCapita(double averagePopulation)` | A year of output a person (GDV2): getAnnualisedGdp(), the year the strip shows, over the people on average across the same months (Game.averagePopulationOverYear() hands it); 0 with nobody. |

### growth (lines 1488-1572)

| line | len | member | says |
|---:|---:|---|---|
| 1496 | 9 | `public double getMonthlyGrowthAnnualised()` | Month on month, as an annual rate. |
| 1507 | 8 | `public double getYearOnYearGrowth()` | This month against the same month a year ago. |
| 1521 | 8 | `public double getAnnualGrowth()` | The last twelve months' output against the twelve before them, as a fraction, before prices (GDV2): the year's own growth, which a builders' burst moves by a twelfth of what it moves a month's; NaN with fewer than 24 ... |
| 1531 | 5 | `public double getTrendGdp()` | Average monthly GDP over the last twelve, to smooth a lumpy month. |
| 1537 | 1 | `public int getMonthsRecorded()` |  |
| 1539 | 1 | `public List<Double> getHistory()` |  |
| 1563 | 9 | `public void seedHistory(List<Double> monthly)` | The rolling history put back after a load (0.7.31, the Government spec's B1): the last HISTORY_MONTHS of the graph history's GDP series (HistorySave.getGdp(), a month's GDP kept every month and saved), in place of the... |

### government (lines 1573-1762)

| line | len | member | says |
|---:|---:|---|---|
| 1575 | 1 | `public double getTaxBusiness()` |  |
| 1576 | 1 | `public double getTaxIndustrial()` |  |
| 1577 | 1 | `public double getTaxSales()` |  |
| 1578 | 1 | `public double getTaxWage()` |  |
| 1579 | 1 | `public double getUtilityIncome()` |  |
| 1580 | 1 | `public double getLandSales()` |  |
| 1582 | 1 | `public double getPropertyTax()` | The landlords' and the owners' property tax, and the buyers' closing tax (HO1). |
| 1584 | 24 | `public double getTotalRevenue()` |  |
| 1615 | 1 | `public double getInterestExpense()` | The budget's "Interest on the city's paper" (CD3): the effective interest - the cash coupons the month paid (interestExpense) and the discount it amortised (interestNotCash) together. |
| 1618 | 1 | `public double getInterestPaidInCash()` | The cash part of it: the coupons the month paid, every holder's, the dollar paper's at the month's rate. |
| 1619 | 1 | `public double getCapitalSpending()` |  |
| 1620 | 1 | `public double getLandPurchases()` |  |
| 1622 | 24 | `public double getTotalExpenses()` |  |
| 1656 | 4 | `public double getBalance()` | Surplus or deficit - the month's result. |
| 1662 | 4 | `public double getRevenueToGdp()` | Revenue as a share of output. |
| 1668 | 4 | `public double debtToRecordedYear(double debt)` | A debt over the output recorded in the last twelve months, unscaled: a first year's is over the months it has. |
| 1673 | 17 | `public void reset()` |  |
| 1711 | 50 | `public void redenominate(double scale)` | The month's national accounts, in the new unit. |

