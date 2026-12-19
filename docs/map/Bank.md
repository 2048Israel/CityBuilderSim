# Bank.java - 7,938 lines · 579 methods · 85 constants · model

`ham/citybuildersim/Bank.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's commercial bank: every loan in it, and every default.
> 
> ==================== WHY THIS EXISTS ====================
> 
> There were three lenders in this game and none of them was anybody. A sector
> short of cash borrowed from `BusinessDebtManager`, the city sold bonds to a
> market, and - since the household balance sheet went in - a family short of
> the shop borrowed from nobody at all. Money arrived from outside the city and
> interest disappeared out of it, and when a sector was written down in a
> restructure the loss was written off against nothing.
> 
> Jerus: "we need to add a commercial bank, which will be the one everyone,
> everyone lends money from, the one earning all the interest, and the one
> getting billed the horrible bankruptcies."
> 
> So there is one now, and it is a building. What changes is not the arithmetic
> of any single loan - the rates and schedules are the same - but that the
> money has somewhere to come from and somewhere to go, and that somewhere can
> run out and can be bankrupted.
> 
> ==================== WHAT SETS THE PRICE ====================
> 
> Two limits, and the tighter one binds - Jerus's answer, and it is the right
> one because the two fail differently:
> 
>   DEPOSITS. A bank lends a multiple of what the city has banked with it -
>   households' savings and the sectors' cash. A city with no savings is a city
>   with nothing to lend, whatever it has built.
> 
>   BRANCHES were the second limit until 0.7.19: one branch reached
>   DEPOSITS_PER_BRANCH of the city's savings, a founding-money constant, so
>   a city with deep savings and one branch was a city queueing at one
>   counter. Savings reach the bank wherever its branches are since then
>   (online banking, Jerus's choice) - the limit is what the city has banked
>   with it - and a branch is a counter for its CUSTOMERS, each one past
>   the first, the city's charter, paying for itself from their fees (THE
>   BRANCHES, BY THEIR CUSTOMERS). The second limit now is its CAPITAL, the
>   book its equity carries (capitalLimit(); WHAT ACTUALLY CONSTRAINS A
>   BANK, below).
> 
> Past the tighter of the two the bank does not refuse - it funds the rest
> at the central bank's window (abroad, until 0.7.0) and prices what that
> money costs it into what it charges. Until 0.7.7 it also charged a STRAIN
> PREMIUM, up to eighteen points on every rate in the city once the book
> passed 80% of capacity and the full eighteen with no branch at all - the
> "credit at a punitive rate" a city with no bank was asked to pay. It is
> gone: a loan is priced from what it costs to make (WHAT A LOAN COSTS,
> below), a city with no branch is priced the same way with the window as
> its marginal money, and strain() survives only as a measure.
> 
> ==================== WHAT IS AND IS NOT INSIDE ====================
> 
> The bank holds cash and it is one of MoneyAudit's pools, so lending to a
> SECTOR or to the CITY is now an internal transfer that cancels - the money
> moves from the bank's account to theirs and back with interest, and none of
> it enters or leaves the city any more. That is a strictly better identity
> than the one it replaces, where both ends were the outside world.
> 
> HOUSEHOLDS ARE STILL OUTSIDE IT, as they have always been - wages leave the
> audited system and rent and shopping come back into it - so lending to a
> ... (8 more lines in the source)

**Uses:** [BankRules](BankRules.md) (16), [MoneyText](MoneyText.md) (14), [BusinessDebtManager](BusinessDebtManager.md) (13), [DebtManager](DebtManager.md) (9), [Sectors](Sectors.md) (7), [LoanPackage](LoanPackage.md) (7), [CreditRules](CreditRules.md) (4), [LargeExposures](LargeExposures.md) (3), [PriceLevel](PriceLevel.md) (3), [Mortgage](Mortgage.md) (3), [PayTier](PayTier.md) (3), [Ladder](Ladder.md) (3), [CentralBank](CentralBank.md) (2), [Equity](Equity.md) (1), [HomeLoan](HomeLoan.md) (1), [TreasuryFund](TreasuryFund.md) (1), [Debt](Debt.md) (1), [MoneyAudit](MoneyAudit.md) (1)

**Used by (115):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankLabels](BankLabels.md), [BankPanel](BankPanel.md), [BankRules](BankRules.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankSheetFlow](BankSheetFlow.md), [BankStanceCheck](BankStanceCheck.md), [BankView](BankView.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BusinessDebtManager](BusinessDebtManager.md), [BusinessInvestment](BusinessInvestment.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CentralBankCheck](CentralBankCheck.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CreditRules](CreditRules.md), [CurrencyCheck](CurrencyCheck.md), [Danger](Danger.md), [DataSave](DataSave.md), [DebtManager](DebtManager.md), [DebtStatistics](DebtStatistics.md), [DenominationCheck](DenominationCheck.md), [EquityCheck](EquityCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FinancesScreen](FinancesScreen.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [FormatsCheck](FormatsCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [Household](Household.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [Inbox](Inbox.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InvestCheck](InvestCheck.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LargeExposureCheck](LargeExposureCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [MarketCheck](MarketCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Mortgage](Mortgage.md), [MortgageCheck](MortgageCheck.md), [Motoring](Motoring.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [OutsideCheck](OutsideCheck.md), [PackageCheck](PackageCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [QuarryingCheck](QuarryingCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReformPanelTwin](ReformPanelTwin.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorStatements](SectorStatements.md), [ShortSellingCheck](ShortSellingCheck.md), [SummaryScreen](SummaryScreen.md), [TimeSkipReport](TimeSkipReport.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 92 | · the dials |
| 214 | · what a dollar of book WEIGHS |
| 310 | · the position |
| 365 | · the month's working |
| 424 | · the month |
| 636 | THE CORPORATE BONDS IT HOLDS (0.7.12) |
| 727 | · loans sold (LP1) |
| 778 | · carry |
| 838 | WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) |
| 931 | · the four parts |
| 1085 | THE BANK PRICES CONCENTRATION (0.7.12) |
| 1470 | · what the four parts remember |
| 1716 | · the arithmetic |
| 1746 | THE TRADING DESK |
| 1824 | · the desk held to its capital (0.7.8) |
| 2468 | THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED |
| 3229 | · the flows |
| 3371 | THE CITY'S PAPER CHANGES HANDS (0.7.1) |
| 3756 | FEES (0.7.7) |
| 3831 | THE FUNDING SIDE |
| 4258 | · · SPLIT THREE WAYS, NOT TWO, AND IT USED TO LOSE MONEY. |
| 4307 | WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. |
| 4457 | THE THREE STATEMENTS |
| 4569 | · tax |
| 4694 | · LAST MONTH, KEPT ON PURPOSE |
| 4847 | THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) |
| 4926 | · the allowance |
| 5205 | · what it holds |
| 5347 | · the leverage ratio (0.7.11, round 2) |
| 5431 | · what it does with profit |
| 5470 | · the capital plan (BKH1) |
| 5635 | · its own shares |
| 5809 | · what it lends |
| 5968 | · the save |
| 6183 | · reading |
| 6210 | THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) |
| 6490 | · a branch whose fees do not cover it is closed (0.7.19) |
| 6979 | WHAT THE BANK TAB READS (0.7.9) |
| 7011 | · the interest, by who paid it |
| 7048 | · what moved it between two presses |
| 7085 | · its year of statements |
| 7308 | · its balance sheet (0.7.13) |
| 7403 | · when the lines do not add up (BI1, 2026-11-20) |
| 7528 | · its rates, in a ladder |
| 7581 | · in words |
| 7662 | · what its book weighs |
| 7705 | · its funding |
| 7737 | · another branch |
| 7751 | · how its equity moved |
| 7820 | · its equity, in two parts |

## Enum constants

| line | constant | says |
|---:|---|---|
| 5440 | `Bank.Payout.NO_BANK` |  |
| 5440 | `Bank.Payout.FAILED` |  |
| 5440 | `Bank.Payout.UNDER_MINIMUM` |  |
| 5440 | `Bank.Payout.REBUILDING` |  |
| 5440 | `Bank.Payout.PAYING` |  |
| 5440 | `Bank.Payout.RETURNING` |  |
| 7098 | `Bank.Line.INTEREST` |  |
| 7098 | `Bank.Line.FROM_BUSINESSES` |  |
| 7098 | `Bank.Line.FROM_HOUSEHOLDS` |  |
| 7098 | `Bank.Line.FROM_CITY` |  |
| 7098 | `Bank.Line.FROM_CARRY` |  |
| 7098 | `Bank.Line.FROM_RESERVES` |  |
| 7098 | `Bank.Line.DISCOUNT` |  |
| 7099 | `Bank.Line.SAVERS` |  |
| 7099 | `Bank.Line.WINDOW` |  |
| 7099 | `Bank.Line.NET_INTEREST` |  |
| 7100 | `Bank.Line.FEES` |  |
| 7100 | `Bank.Line.ACCOUNT_FEES` |  |
| 7100 | `Bank.Line.LOAN_FEES_PAID` |  |
| 7100 | `Bank.Line.LOAN_FEES_OWED` |  |
| 7101 | `Bank.Line.PROVISIONS` |  |
| 7101 | `Bank.Line.WRITE_OFFS` |  |
| 7101 | `Bank.Line.TRADING` |  |
| 7101 | `Bank.Line.PAPER_GAINS` |  |
| 7101 | `Bank.Line.REVENUE` |  |
| 7102 | `Bank.Line.COSTS` |  |
| 7102 | `Bank.Line.PAYROLL` |  |
| 7102 | `Bank.Line.UPKEEP` |  |
| 7102 | `Bank.Line.PRE_TAX` |  |
| 7102 | `Bank.Line.TAX` |  |
| 7102 | `Bank.Line.NET` |  |
| 7103 | `Bank.Line.DIVIDENDS` |  |
| 7103 | `Bank.Line.BUYBACKS` |  |
| 7103 | `Bank.Line.ISSUED` |  |
| 7103 | `Bank.Line.RETAINED` |  |
| 7104 | `Bank.Line.BOOK` |  |
| 7104 | `Bank.Line.EQUITY` |  |
| 7106 | `Bank.Line.FROM_BONDS` | 0.7.12's: the coupons on its bonds, its underwriting fees and its gains on bonds. |
| 7106 | `Bank.Line.UNDERWRITING` |  |
| 7106 | `Bank.Line.BOND_GAINS` |  |
| 7107 | `Bank.Line.WHOLESALE_ABROAD` |  |
| 7109 | `Bank.Line.PACKAGE_GAINS` | LP1's: the gain on loans sold, the servicing it keeps of them, the interest it passes on and the losses their buyers bore. |
| 7109 | `Bank.Line.SERVICING` |  |
| 7109 | `Bank.Line.PASSED_INTEREST` |  |
| 7109 | `Bank.Line.PASSED_LOSSES` |  |
| 7324 | `Bank.Sheet.RESERVES` |  |
| 7324 | `Bank.Sheet.BUSINESS_LOANS` |  |
| 7324 | `Bank.Sheet.INTERIM` |  |
| 7324 | `Bank.Sheet.MORTGAGES` |  |
| 7324 | `Bank.Sheet.FAMILIES` |  |
| 7324 | `Bank.Sheet.CARRY` |  |
| 7324 | `Bank.Sheet.CITY_PAPER` |  |
| 7324 | `Bank.Sheet.BONDS` |  |
| 7324 | `Bank.Sheet.ALLOWANCE` |  |
| 7324 | `Bank.Sheet.DESK` |  |
| 7325 | `Bank.Sheet.ASSETS` |  |
| 7326 | `Bank.Sheet.DEPOSIT_FUNDING` |  |
| 7326 | `Bank.Sheet.WINDOW` |  |
| 7326 | `Bank.Sheet.FOREIGN_DEPOSITS` |  |
| 7326 | `Bank.Sheet.DESK_SHORT` |  |
| 7326 | `Bank.Sheet.UNEARNED_DISCOUNT` |  |
| 7327 | `Bank.Sheet.LIABILITIES` |  |
| 7328 | `Bank.Sheet.EQUITY` |  |
| 7329 | `Bank.Sheet.HOUSEHOLD_DEPOSITS` |  |
| 7329 | `Bank.Sheet.SECTOR_DEPOSITS` |  |
| 7330 | `Bank.Sheet.PAID_IN` |  |
| 7330 | `Bank.Sheet.RETAINED` |  |
| 7332 | `Bank.Sheet.PREFERRED` | The city's preferred at par (0.7.14): equity's third part, beside paid in and retained. |
| 7333 | `Bank.Sheet.WHOLESALE_ABROAD` |  |
| 7333 | `Bank.Sheet.WINDOW_INTEREST_DUE` |  |
| 7665 | `Bank.Book.BUSINESSES` |  |
| 7665 | `Bank.Book.CITY` |  |
| 7665 | `Bank.Book.FAMILIES` |  |
| 7665 | `Bank.Book.CARRY` |  |
| 7665 | `Bank.Book.DESK` |  |
| 7665 | `Bank.Book.MORTGAGES` |  |
| 7665 | `Bank.Book.BONDS` |  |
| 7665 | `Bank.Book.CONCENTRATION` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 101 | `Bank.LEVERAGE` | `6` | How many times its deposits the bank will lend. |
| 130 | `Bank.CAPITAL_RATIO` | `.08` | Equity a bank must hold against its risk-weighted book. |
| 160 | `Bank.LEVERAGE_RATIO_MIN` | `.03` | Equity a bank must hold against everything it has lent, whatever that weighs: 3%, Basel III's leverage ratio (0.7.11, round 2). |
| 206 | `Bank.PAID_IN_PER_BRANCH` | `32_000 * PriceLevel.FACTOR` | What the shareholders put up when a branch opens. |
| 237 | `Bank.RISK_CITY` | `.20` | The city cannot default on its own paper. |
| 240 | `Bank.RISK_BUSINESS` | `1.00` | A business can be restructured, and in this game regularly is. |
| 243 | `Bank.RISK_HOUSEHOLD` | `1.00` | ...and a family can be discharged. |
| 259 | `Bank.RISK_CARRY` | `1.00` | A foreign carry borrower, against the risk weights above. |
| 276 | `Bank.RISK_INSURED_MORTGAGE` | `0.0` | An insured mortgage (0.7.11): 0%. |
| 279 | `Bank.RISK_UNINSURED_MORTGAGE` | `0.35` | An uninsured home mortgage (HO1): 35%, OSFI's Capital Adequacy Requirements (2027) chapter 4, Table 10, the weight of a residential mortgage in the 70-80% loan-to-value band that a buyer putting 20% down starts in. |
| 282 | `Bank.SHORTEST_WEIGHT` | `.40` | What a loan repaying tomorrow weighs against one repaying never. |
| 285 | `Bank.LONG_TERM_MONTHS` | `60` | Months of remaining term at which a loan weighs its full amount. |
| 300 | `Bank.EASY_STRAIN` | `.80` | How much of its capacity the bank lends before it counts itself full: the carry trade is lent only the room below it. |
| 904 | `Bank.BASE_LOSS_RATE` | `.004` | What a sound loan is expected to lose a year through the cycle, as a share of the book: 0.4%, about what Canada's big banks provision for credit losses in a normal year (RBC, 2025). |
| 907 | `Bank.HOME_LOSS_RATE` | `.001` | What an uninsured home mortgage is expected to lose a year (HO1): a probability of default near 0.5% times a loss given default near 20%, so 0.1%, where an insured loan's loss is the insurer's. |
| 910 | `Bank.LOSS_WATCH` | `2` | How many times BASE_LOSS_RATE a year of provisions runs at before the Bank tab's CREDIT LOSSES is a warning: twice what a sound book loses (0.7.33; the screen's own literal until then). |
| 913 | `Bank.COST_WINDOW_MONTHS` | `12` | Months of payroll and upkeep the running costs are measured over: a year, so one month's building bill is not a price. |
| 916 | `Bank.PRIME_TERM_MONTHS` | `BusinessDebtManager.LOAN_TERM_MONTHS` | The term prime is struck at: a business loan's, BusinessDebtManager.LOAN_TERM_MONTHS, which takes the short end's term premium. |
| 929 | `Bank.MIN_MARGIN` | `.01` | The least a lender takes for writing the loan at all. |
| 1156 | `Bank.IRB_CONFIDENCE` | `.999` | The confidence the IRB capital is struck at: 99.9% of years, BCBS (2006) paragraph 272. |
| 1159 | `Bank.IRB_CORRELATION_HIGH` | `.24` | The IRB corporate correlation for the soundest firms: 24%, BCBS (2006) paragraph 272. |
| 1162 | `Bank.IRB_CORRELATION_LOW` | `.12` | ...and for the riskiest: 12%, the same paragraph. |
| 1165 | `Bank.IRB_CORRELATION_DECAY` | `50` | How fast the correlation falls from the one to the other as the default rate rises: the 50 in exp(-50 x PD), the same paragraph. |
| 1168 | `Bank.IRB_MATURITY_YEARS` | `2.5` | The effective maturity of a corporate exposure under the foundation IRB approach: 2.5 years, BCBS (2006) paragraph 318 - where the maturity adjustment reads 1 / (1 - 1.5 b). |
| 1171 | `Bank.IRB_MATURITY_A` | `.11852` | The maturity adjustment's slope, b(PD) = (0.11852 - 0.05478 ln PD)^2: its constant, BCBS (2006) paragraph 272. |
| 1174 | `Bank.IRB_MATURITY_B` | `.05478` | ...and its log coefficient, the same paragraph. |
| 1189 | `Bank.SECTOR_CORRELATION_MULTIPLIER` | `1.25` | HOW MUCH MORE CORRELATED THE FIRMS OF ONE INDUSTRY ARE than the IRB's corporate correlation, which is struck for a book spread across every industry: 1.25, the asset value correlation multiplier Basel III applies to e... |
| 1217 | `Bank.IRB_QUANTILE` | `inverseNormal(IRB_CONFIDENCE)` | The standard normal quantile at IRB_CONFIDENCE, G(0.999) in the IRB formula: struck once. |
| 1377 | `Bank.CARD_NEUTRAL_RATE` | `.2135` | Bank of Canada card APR at a neutral policy rate (S2, spec-credit-housing); source, transformations and free-at-source notice: tools/world/ATTRIBUTION.txt, Credit-card rate (CRL2). |
| 1379 | `Bank.CARD_SPREAD` | `CARD_NEUTRAL_RATE - DebtManager.NEUTRAL_RATE - BASE_LOSS_RATE -(CAPITAL_RATIO...` | Spread over a sound bank's neutral household line, before borrower risk. |
| 1382 | `Bank.CARD_RATE_CAP` | `.35` | Canada's criminal APR ceiling, effective January 2025 (S29). |
| 1384 | `Bank.CARD_MINIMUM` | `.03` | Issuers' common Canadian minimum (FCAC, S5). |
| 1386 | `Bank.CARD_MIN_PRINCIPAL` | `.01` | Principal paid alongside the interest when that exceeds the percentage minimum. |
| 1388 | `Bank.CARD_SHOCK_CHANCE` | `1.0 / 6` | Estimated unexpected expenses: two in a year. |
| 1390 | `Bank.CARD_SHOCK_MONTHS` | `.75` | Estimated unexpected bill in months of take-home. |
| 1392 | `Bank.CARD_PAYDOWN` | `.12` | Estimated spare income used for additional repayment. |
| 1394 | `Bank.CARD_CURE` | `.15` | Estimated share of late balances catching up each month. |
| 1396 | `Bank.CARD_CHARGE_OFF_MONTHS` | `12 * 2.85 / 3.82` | Stock/hazard equivalent of Fed 3.82% charge-offs / 2.85% delinquency (S3). |
| 1398 | `Bank.CARD_BOTTOM_ACCESS` | `.60` | Estimated lender acceptance in the bottom tier. |
| 1400 | `Bank.CARD_OTHER_ACCESS` | `.95` | Estimated lender acceptance above the bottom tier. |
| 1762 | `Bank.RISK_EQUITY` | `1.50` | What a dollar of shares on the desk weighs against capital. |
| 2122 | `Bank.RESOLUTION_EXIT_BUFFER` | `1.5` | How far above the required ratio a rescued bank comes out. |
| 2327 | `Bank.DOMESTIC_CAPITAL_SCALE` | `400_000 * PriceLevel.FACTOR` | Deposits at which half of new bank capital is found at home. |
| 2543 | `Bank.PREFERRED_MIN_SHARE` | `.01` | The least preferred the bank asks for, of its risk-weighted assets: 1%, TARP's "not less than 1% of its risk-weighted assets". |
| 2546 | `Bank.PREFERRED_MAX_SHARE` | `.03` | ...and the most: 3%, TARP's "not more than ... |
| 2549 | `Bank.PREFERRED_RATE` | `.05` | The preferred's dividend, a year, until its fifth anniversary: 5%, TARP's "cumulative dividends at a rate of 5% per annum until the fifth anniversary". |
| 2552 | `Bank.PREFERRED_STEP_RATE` | `.09` | ...and after it: 9%, TARP's "thereafter at a rate of 9% per annum". |
| 2555 | `Bank.PREFERRED_STEP_MONTHS` | `60` | The months to the step: the fifth anniversary. |
| 2558 | `Bank.PREFERRED_CONSENT_MONTHS` | `36` | The months the city's consent binds - no buyback, no rise in the common dividend a share: three years, TARP's "until the third anniversary". |
| 2561 | `Bank.PREFERRED_REDEEM_MONTHS` | `36` | When a block is redeemed whole: its third anniversary, the first TARP's term sheet allows it from anything but new common ("may not be redeemed for a period of three years ... |
| 2564 | `Bank.WARRANT_SHARE` | `.15` | The warrants' reach, of the preferred's amount: 15%, TARP's "aggregate market price equal to 15% of the Senior Preferred amount". |
| 2567 | `Bank.WARRANT_TERM_MONTHS` | `120` | The warrants' term, in months: ten years, TARP's. |
| 2577 | `Bank.WARRANT_MAX_SHARE` | `.20` | The most of the bank's shares in issue the city's warrants may reach, every block together (FWR1): a fifth, kept through every issue, split, retirement and exercise. |
| 3785 | `Bank.ACCOUNT_FEE` | `.012 * PriceLevel.FACTOR` | A month's account fee on every housed household, in founding thousands: $12, the middle of what an everyday chequing account costs a month at Canada's big banks ($10-15, 2025). |
| 3788 | `Bank.LOAN_FEE` | `.01` | The fee on new lending, a share of the principal: one per cent, a typical arrangement fee on a commercial loan. |
| 3943 | `Bank.BUSINESS_COLLATERAL_HAIRCUT` | `.30` | Secured business/mortgage loan haircut: BoC SLF secured business loans; ELA mortgages (CBK3 notes). |
| 3945 | `Bank.HOUSEHOLD_COLLATERAL_HAIRCUT` | `.85` | Unsecured household loan haircut: BoC SLF's unsecured consumer portfolio. |
| 3947 | `Bank.GOVERNMENT_COLLATERAL_HAIRCUT` | `.05` | Government paper haircut: the Fed's conservative long-duration Treasury margin. |
| 3949 | `Bank.WINDOW_COLLATERAL_SHARE` | `1` | The window's maximum share of collateral after haircuts. |
| 3951 | `Bank.WHOLESALE_TERM_MONTHS` | `12` | Replacement wholesale funding has a one-year term, qualifying as stable funding under NSFR. |
| 3953 | `Bank.WHOLESALE_CAPITAL_SPREAD` | `1.05` | What foreign lenders add to the bank's term quote for each point its capital ratio stands under its target: 1.05 points a point, the IMF's measure of how much a bank's funding cost falls per point of regulatory capita... |
| 3956 | `Bank.LOAN_STABLE_SHARE` | `.85` | Basel NSFR required stable funding for ordinary performing long loans. |
| 3958 | `Bank.MORTGAGE_STABLE_SHARE` | `.65` | Basel NSFR required stable funding for low-risk residential mortgages. |
| 3960 | `Bank.GOVERNMENT_STABLE_SHARE` | `.05` | Basel NSFR required stable funding for Level 1 government paper. |
| 3962 | `Bank.HOUSEHOLD_STABLE_SHARE` | `.95` | Basel NSFR available stable funding from stable retail deposits. |
| 3964 | `Bank.BUSINESS_STABLE_SHARE` | `.50` | Basel NSFR available stable funding from short non-financial corporate deposits. |
| 4364 | `Bank.DEPOSIT_SHARE_FLUSH` | `.35` | The share of the policy rate a bank flush with reserves passes to its savers: about a third, because its next deposit only earns the policy rate at the central bank less the cost of the account - set so that this bank... |
| 4367 | `Bank.DEPOSIT_SHARE_AT_WINDOW` | `.90` | ...and the share a bank funding at the window passes on: nine-tenths, because every deposit it finds saves it the window's rate, so it pays close to the policy rate for one - the way banks short of funding bid for it ... |
| 4370 | `Bank.DEPOSIT_RATE_SPEED` | `1.0 / 6` | How far from last month's rate toward the one its funding asks for the bank moves in a month: a sixth, so most of a move reaches savers inside a year and none of it in a single step. |
| 4929 | `Bank.SECTOR_WATCH_LEVERAGE` | `BusinessDebtManager.MAX_LOAN_TO_ASSETS` | Risk-staging reference at the original 90% business loan/assets ceiling. |
| 4933 | `Bank.HOUSEHOLD_BOOK` | `"Households"` | The key the families' book is saved and shown under, beside the sectors' names. |
| 5208 | `Bank.CONSERVATION_BUFFER` | `.025` | The least buffer a bank holds over the minimum: the Basel III capital conservation buffer, 2.5% of risk-weighted assets (BCBS, December 2010). |
| 5226 | `Bank.BUFFER_BEFORE_L8` | `0` | The least buffer a bank holds over the minimum before Basel III (L8): none was required, so its buffer is its worst year alone (BIS, 12 Sep 2010: the conservation buffer is Basel III's). |
| 5242 | `Bank.MANAGEMENT_CUSHION` | `.025` | How far over its target a bank runs before it calls its capital surplus: 2.5 points, the gap between the ~13.5% Canada's big banks held and the 11% OSFI expected of them (June 2026). |
| 5245 | `Bank.YEAR_MONTHS` | `12` | A year, in months: the loss record's window, the dividends' and buybacks' "over the year", and how long an excess takes to return. |
| 5336 | `Bank.MAX_BUFFER` | `.085` | The most buffer a bank holds over the minimum, however bad a year it has seen: 8.5 points, the whole Basel III stack - the 2.5-point conservation buffer, a countercyclical buffer at its 2.5-point ceiling and the 3.5-p... |
| 5434 | `Bank.PAYOUT_IN_BAND` | `.45` | The share of its profit after tax a bank inside its band pays its owners: 45%, inside the 40-50% payout range Canada's big banks target; RBC paid 43% of its 2025 earnings. |
| 5437 | `Bank.EXCESS_PAYOUT_MONTHS` | `YEAR_MONTHS` | How many months a bank over the top of its band takes to return the excess: a year, the term of a normal-course issuer bid on the TSX. |
| 5501 | `Bank.RESTORATION_MONTHS` | `12` | The monthly closes in a row at or over its minimum that end a bank's capital plan: a year, the four quarters a restoration plan is guaranteed over (12 USC 1831o(e)(2)(C)). |
| 5731 | `Bank.OWN_ISSUE_DEAD_BAND` | `1e-9` | How far under its target, as a share of it, the bank must be before it issues its own shares: a billionth - rounding, not a rule - so a buyback that stopped exactly on the target does not turn into an issue on the las... |
| 5812 | `Bank.RATIONED_GROWTH` | `.01` | A borrower's debt may grow this much a month halfway between the minimum and the target: 1%, the top of the 0-1% a month Jerus's brief gave a bank short of capital; nothing at the minimum, no limit at the target (lend... |
| 6061 | `Bank.CAPITAL_RECORD` | `3 + 4 * YEAR_MONTHS` | The capital record's length before the capital plan's three (BKH1). |
| 6303 | `Bank.CUSTOMERS_PER_BRANCH` | `16_000` | The customers one branch serves: 16,000, TD's clients per branch - "approximately 16 million clients in Canadian Personal and Business banking" through "more than 1,000 branches" (TD, corporate information, as of Apri... |
| 7337 | `Bank.SHEET_ASSETS` | `{ Sheet.RESERVES, Sheet.BUSINESS_LOANS, Sheet.INTERIM, Sheet.MORTGAGES, Sheet...` | The asset lines, in the page's order: they sum to totalAssets(). |
| 7341 | `Bank.SHEET_LIABILITIES` | `{ Sheet.DEPOSIT_FUNDING, Sheet.WINDOW, Sheet.FOREIGN_DEPOSITS, Sheet.DESK_SHO...` | ...and the liability lines: they sum to totalLiabilities(). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 75 | `private final BankRules rules` |  |
| 78 | `private final LargeExposures largeExposures` | Its borrowers and connected groups, and the large-exposure limit held against its Tier 1 capital, its equity with the city's preferred (LE1). |
| 82 | `private final CreditRules credit` | The city's rules for lending to households (HO4): the card's cap and minimum, the home loan's stress test, GDS, TDS, down payment and amortization. |
| 209 | `private double paidInPerBranch` | The same, in today's money - struck at the expected price level since 0.7.42 (seedConstants(), from Game.restrikeMoneyConstants()). |
| 212 | `private double moneyScale` | One founding unit in current money, for arithmetic tolerances. |
| 312 | `private double cash` |  |
| 313 | `private double branches` |  |
| 314 | `private double deposits` |  |
| 317 | `private double householdDeposits` | The two halves of that, because they are paid separately. |
| 318 | `private double sectorDeposits` |  |
| 321 | `private double sectorBook` | What is lent out, by whom it is owed. |
| 322 | `private double cityBook` |  |
| 323 | `private double householdBook` |  |
| 331 | `private double mortgageBook` | The insured mortgages inside sectorBook (0.7.11): part of what the businesses owe, weighed at RISK_INSURED_MORTGAGE rather than RISK_BUSINESS, so the weight table shows them as their own row. |
| 332 | `private double mortgageWeighted` |  |
| 344 | `private double homeMortgageBook` | The households' home mortgages inside householdBook (HO1), the insured ones apart: the whole of them and the insured part of that, so what the cards and lines hold is householdBook less the first (getCardBook()). |
| 345 | `private double insuredHomeMortgageBook` |  |
| 353 | `private final double[] loansBySector` | ...and what the businesses owe it sector by sector, in Sectors.KEYS order, with the interim financing (InterimLoan) apart (0.7.13): the Balance sheet page's detail, set by Game.refreshBank() from the same loans sector... |
| 354 | `private final double[] interimBySector` |  |
| 355 | `private double interimBook` |  |
| 358 | `private double insuranceClaims` | What the treasury paid it this month on insured mortgages the month's defaults wrote down (0.7.11): cash for a claim on its book, so no income and no loss. |
| 361 | `private double sectorWeighted` | The same three, weighted for risk and remaining term. |
| 362 | `private double cityWeighted` |  |
| 363 | `private double householdWeighted` |  |
| 367 | `private double interestEarned` |  |
| 368 | `private double writeOffs` |  |
| 369 | `private double payroll` |  |
| 370 | `private double upkeep` |  |
| 371 | `private double lentToHouseholds` |  |
| 372 | `private double repaidByHouseholds` |  |
| 373 | `private double fundingCost` |  |
| 376 | `private double windowOwedCost` | The part on the actual advance still held past the active tranche, saved with the month's statement lines. |
| 378 | `private double windowPastDueCost` | BWP1: the past-due increment on the window principal owed past its tranche, inside windowFundingCost. |
| 421 | `private double placementIncome` | WHAT ITS SPARE CASH EARNS: THE POLICY RATE, AT THE CENTRAL BANK (0.7.0). |
| 422 | `private double openingEquity` |  |
| 436 | `private double carryBook` | The fourth book: what foreigners have borrowed to take abroad. |
| 437 | `private double carryLent, carryRepaid, carryInterest` |  |
| 656 | `private double bondBook` | What its bonds cost it, less what defaults took: their carrying value, on its book. |
| 658 | `private double bondWeighted` | ...weighed as loans to their issuers. |
| 660 | `private double bondFace` | ...and their face. |
| 662 | `private double bondGains, underwritingFees, interestFromBonds` | The month's gain on bonds sold or repaid over what they cost it, its underwriting fees, and its coupons. |
| 730 | `private final LoanPackage.Book packages` | The loans it has sold as packages, and what the buyers and the market's pool still owe on them (LoanPackage.Book). |
| 732 | `private double packageGains, passedInterest, servicingFees, passedLosses` | The month's gain on loans sold over their balance, the interest it passed to the buyers of its packages, the servicing it kept of it, and the losses the buyers bore. |
| 1252 | `private final java.util.Map<String, Exposure> exposures` |  |
| 1253 | `private final java.util.Map<String, Double> concentrationMarginal` |  |
| 1254 | `private double concentrationHerfindahl, concentrationAddOn, concentrationExposure` |  |
| 1473 | `private double lastWindowShare` | The funding blend and the running-cost rate, struck at the last close. |
| 1474 | `private double lastRunningCost` |  |
| 1480 | `private final double[] costRing` | The record the running costs are struck from: a year of payroll and upkeep beside the book they served, in rings indexed by closed months. |
| 1481 | `private final double[] costBookRing` |  |
| 1482 | `private int pricedMonths` |  |
| 1574 | `private double lastCostOfFunds` | What money cost this bank over the month that just closed. |
| 1765 | `private double securities` | The desk's inventory, at the exchange's mark. |
| 1773 | `private double tradingIncome` | The trading result so far this month: cash from what it sold less cash for what it bought, plus the change in what it holds at the mark, plus the dividends its inventory was paid. |
| 1785 | `private double markChange` | The part of the trading result that is the re-mark: every change in what the inventory is carried at this month, summed. |
| 1961 | `private double foreignDeposits` |  |
| 1999 | `private double hotMoneyIn, hotMoneyOut` |  |
| 2071 | `private boolean inResolution` | Failed, and not yet put back on its feet. |
| 2072 | `private int failures` |  |
| 2081 | `private double shortfallThisMonth, shortfallLifetime` | THE HOLE WHEN IT FAILED (0.7.14): its equity below nothing the month it went under, this month's and over its life - what the city's resolution then pays, with the capital to reopen. |
| 2100 | `private double resolutionLossThisMonth` | ONE FIELD WAS BEING ASKED TO BE A FLOW AND A STOCK. |
| 2101 | `private double resolutionLossLifetime` |  |
| 2339 | `private double domesticCapitalScale` | The same, in today's money. |
| 2417 | `private double dividendsPaid` |  |
| 2589 | `double par` |  |
| 2590 | `double arrears` |  |
| 2591 | `int issued` |  |
| 2592 | `double capPerShare` |  |
| 2593 | `double warrantShares` |  |
| 2594 | `double strike` |  |
| 2595 | `int warrantsExpire` |  |
| 2596 | `boolean warrantsOut` |  |
| 2628 | `private final java.util.List<Preferred> preferred` |  |
| 2632 | `private int month` | The city's month, for the preferred's anniversaries: set by Game at the top of each month and on load. |
| 2635 | `private double preferredIn, preferredOut, preferredDividendsThisMonth, preferredAccruedThisMonth` | The month's causes (0.7.14), cleared at startMonth(), saved with the month's lines. |
| 2636 | `private double warrantsBoughtBackThisMonth, ownersWiped, preferredCancelled` |  |
| 2638 | `private double preferredDividendsLifetime, preferredRedeemedLifetime, warrantsBoughtBackLifetime` | ...and over its life. |
| 2641 | `private double repaymentRaisedThisMonth, repaymentRaisedLifetime` | What its offerings of new common raised to repay the city, this month and over its life, and the months a repayment - a due block, or the warrants - was left part-paid because the public did not take the whole. |
| 2642 | `private int repaymentShortLifetime` |  |
| 3135 | `private double capitalInjected` |  |
| 3136 | `private double capitalFromHome` |  |
| 3137 | `private double bailoutReceived` |  |
| 3138 | `private double foundingSettlement` |  |
| 3210 | `private double branchesCapitalised` |  |
| 3242 | `private double internalInterest` |  |
| 3386 | `private double paperGains` | The gain or loss on the city's paper that changed hands this month. |
| 3389 | `private double paperBoughtFromHouseholds` | What the desk paid households for their paper this month: money leaving the pools for a household, which MoneyAudit declares. |
| 3396 | `private double paperBoughtFromFirms` | ...and what it paid the businesses for theirs (EM1): a company asks its till for the cushion and the buyback it bids for, and what its dollars abroad cannot cover it raises by selling the city's paper to the desk (Out... |
| 3399 | `private double paperSoldToCentralBank, paperBoughtFromCentralBank` | What the central bank paid it for paper this month, and what it paid the central bank. |
| 3413 | `private double unearnedDiscount` | THE UNEARNED DISCOUNT (0.7.1): the part of what the bank paid under face for the city's paper it has not yet accreted into income, carried as a liability against the book - so equity does not jump by the discount the ... |
| 3584 | `private double discountRestruck` | The month's gain or loss from the pooled discount being re-struck: a cause of the equity's movement, routed to retained earnings and outside getPaperGains(). |
| 3588 | `private double buybackGains` | Gains less losses on paper the treasury bought back, over the city's life. |
| 3655 | `private double homeLent, homeRepaid, homeInterest, homeWrittenOff` | THE HOME MORTGAGES' MONTH (HO1): the families' home loans have their own counters beside the cards', because the money audit and the Bank tab read the cards' flows as the cards (getLentToHouseholds() and getRepaidByHo... |
| 3723 | `private double upkeepPerLater` | This month's operating cost a later branch carries, and whether the month's operating cost left the charter out. |
| 3724 | `private boolean charterExempt` |  |
| 3753 | `private double operatingCost` | The branches' operating cost this month, inside getUpkeep(): what leaves the audited pools rather than reaching the builders. |
| 3791 | `private double accountFeeBase` | ACCOUNT_FEE in today's unit - reseeded and reformed with the other money constants, and struck at the expected price level since 0.7.42. |
| 3800 | `private double accountFees, loanFeesPaid, loanFeesOwed` | The month's fees: accounts, loans paid in cash (a business's), and loans added to what is owed (a household's). |
| 3810 | `private double customers` | The households paying this month's account fee (0.7.19): the bank's customers, whom its branches share. |
| 3854 | `private double depositRate` |  |
| 3855 | `private double depositInterestToHouseholds` |  |
| 3856 | `private double depositInterestToSectors` |  |
| 3866 | `private double depositInterestToForeign` | ...and what the hot money is paid for parking here. |
| 3874 | `private boolean depositPayoutHeld` |  |
| 3924 | `private double fundingRate` | THE PRICE OF WHOLESALE MONEY WAS TWO DIALS until 0.7.0: FUNDING_SPREAD, two points over the risk-free rate "for being a bank rather than a treasury", and FUNDING_STRETCH, six points more at a reach of one deposit book... |
| 3966 | `private java.util.function.DoubleSupplier settledWindow` |  |
| 3971 | `private java.util.function.DoubleSupplier windowInterestDue` |  |
| 3978 | `private double foreignWholesale, foreignWholesaleIn, foreignWholesaleOut` |  |
| 3979 | `private double foreignFundingCost, windowFundingCost` |  |
| 3981 | `private double foreignFundingRate` | BFW1: the rate the stock is locked at, its tranches' average, and the market's quote for new term money before the bank's own spread. |
| 3983 | `private double foreignMaturing` | BFW1: the twelfth of the stock falling due this month, set at its start and rolled or repaid at its first settle; never saved, as no month ends with it owed. |
| 3985 | `private double wholesaleRefused` | BFW1: the new money a closed market refused this month. |
| 3986 | `private double lastForeignShare` |  |
| 3988 | `private java.util.function.DoubleSupplier governmentCollateral` |  |
| 4393 | `private double chosenDepositRate` | The rate the bank chose this month, before rule 2 asked whether its margin could pay it. |
| 4445 | `private int monthsPayoutHeld` | HOW OFTEN RULE 2 HELD THE SAVERS UNDER THE CHOSEN RATE - counted for the run, not saved, for the reason the bid-up's counter was: a rule that never binds looks exactly like one that does not exist. |
| 4596 | `private double taxPaid` | Jerus: "quick question banks are taxed right?" |
| 4597 | `private double profitLastMonth` |  |
| 4677 | `private double struckProfit, carriedLate, restoredLate` | PROFIT THAT LANDS AFTER THE CLOSE (0.7.7). |
| 4678 | `private boolean closedThisMonth` |  |
| 4713 | `private double lastPayroll, lastUpkeep, lastInterest, lastBook` |  |
| 4716 | `private double lastOperating, lastUpkeepPerLater` | Last month's operating cost and what one later branch carried of it (revised 0.7.19): see laterBranchCost(). |
| 4719 | `private double lastKept` | Last month's interest margin and fees - what its book KEPT, which the branch test asked of a counter from 0.7.7 to 0.7.18; still struck and saved, and read by no rule since. |
| 5044 | `private final java.util.Map<String, Double> sectorAllowance` | Each sector's allowance by name, what each held when the month opened, and what each was written off by this month. |
| 5045 | `private final java.util.Map<String, Double> openingSectorAllowance` |  |
| 5046 | `private final java.util.Map<String, Double> writtenOffBySector` |  |
| 5048 | `private final java.util.Set<String> sectorsWatched` | The sectors whose books are in stage 2, as the last provide() found them. |
| 5050 | `private final java.util.Map<String, Double> stageTwoShares` | ...and the share of each sector's book in stage 2, firm by firm (0.7.8). |
| 5053 | `private double householdAllowance, openingHouseholdAllowance, householdWrittenOff, householdWatchedDebt` | The families' allowance, the same three, and how much of their debt is in cells in trouble. |
| 5056 | `private double openingAllowance, allowanceUsed` | The whole allowance as the month opened, and how much of the month's write-offs it covered. |
| 5168 | `private final java.util.Map<String, double[]> allowanceReadings` |  |
| 5229 | `private boolean conservationBufferRequired` | Whether the Basel III conservation buffer is the city's rule this month: true until Game says otherwise, as in every city that knows L8. |
| 5248 | `private final double[] lossRing` | The last year's provisions and weighted book, a ring of the months the bank had a branch. |
| 5249 | `private final double[] riskRing` |  |
| 5250 | `private int lossMonths` |  |
| 5252 | `private double worstLossRate` | The worst year's provisions over its average weighted book it has recorded: the loss the buffer is sized to take. |
| 5504 | `private boolean restoring` | True from the first close under its minimum to the close that ends the plan; struck once a month (strikePayoutStance()), saved. |
| 5506 | `private int adequateCapitalMonths` | The closes in a row at or over its minimum so far, on the plan. |
| 5508 | `private int payoutStanceMonth` | The last month struck: a month's close counts once. |
| 5510 | `private transient boolean payoutStanceMissing` | Between restoreCapitalRecord() and the end of the load: the save carried no plan. |
| 5630 | `private double payoutProfit, payoutExcess, payoutOverTarget` | What the month's payout read: the profit after tax it was paid on, what the bank held over the top of its band, and over its target. |
| 5666 | `private double sharesBoughtBack, sharesIssued` | THE DESK DEALS IN THE BANK'S OWN SHARES BY ITS CAPITAL RULE (0.7.8): it buys them back from whoever sells while the bank is at or over its own target (buysBackOwnShares()) and only with what it holds over it (buybackR... |
| 5795 | `private final double[] dividendRing` | The owners' year: dividends and buybacks, a ring of months with this one in it. |
| 5796 | `private final double[] buybackRing` |  |
| 5797 | `private int payoutMonths` |  |
| 5925 | `private double homeLentInsured, homeLentUninsured` | What the bank has lent on home mortgages, insured and not, since its book was last struck with them (setHomeMortgageBook()): the room those loans took, until the book shows them. |
| 6395 | `private transient java.util.function.DoubleSupplier newBranchExtra` | THE NEW BRANCH'S OWN CREW (QN1, 2026-11-19; docs/queue/QN1.md, REV-R2e-6 finding 4). |
| 6507 | `private int uncoveredMonths` | Closed months in a row the fees have not covered the branches past the first; struck at closeMonth(), carried in lastMonthToSave(). |
| 7022 | `private double interestFromBusinesses, interestFromCity, interestFromHouseholds, discountAccreted` | The month's interest by who paid it: the businesses, the city's coupons, the families' credit lines, and the discount on the city's paper as it is earned. |
| 7056 | `private double treasuryBuybackGain` | What the treasury buying its paper back gained the bank (negative: lost it) since the month opened. |
| 7065 | `private double allowanceOpened` | The allowance a save from before 0.7.8 was given on load (openAllowance()): its equity fell by it between two presses. |
| 7073 | `private double bailoutsLifetime` | What the city has put into it in rescues over its life - resolutions since 0.7.14 (takeResolutionCapital()), gifts before - carried in the solvency record since 0.7.9; a save from before counts from its load. |
| 7082 | `private boolean monthKnown` | True once the month's lines are a month's: one played, or lines a save carried. |
| 7177 | `private final double[][] statementRing` | The months before this one, a year of them less this one: each filed whole at the top of the month after (startMonth()), when everything booked after its close is in it. |
| 7178 | `private int statementsFiled` |  |
| 7458 | `private final double[][] sheetRing` | The sheet at the top of each of the last YEAR_MONTHS months - every line, then the loans and the interim financing by sector - filed at startMonth() before anything moves, so the oldest is the sheet exactly a year bef... |
| 7459 | `private int sheetsFiled` |  |
| 7864 | `private double paidInOpening, retainedOpening` | ITS EQUITY, IN TWO PARTS (0.7.13, round 2). |
| 7865 | `private boolean splitKnown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 7866 | **type** `public class Bank` | The city's commercial bank: every loan in it, and every default. |
| 76 | 1 | `public BankRules rules()` |  |
| 80 | 1 | `public LargeExposures largeExposures()` |  |
| 83 | 1 | `public CreditRules credit()` |  |
| 84 | 1 | `public double windowSpread()` |  |
| 85 | 1 | `public double mortgageLoanToCost()` |  |
| 86 | 1 | `public double businessLoanToAssets()` |  |
| 87 | 1 | `public double capitalMinimum()` |  |
| 88 | 1 | `public double leverageMinimum()` |  |
| 89 | 1 | `public double reserveRequired()` |  |
| 90 | 1 | `public double usableDeposits()` |  |

### the dials (lines 92-213)

### what a dollar of book WEIGHS (lines 214-309)

| line | len | member | says |
|---:|---:|---|---|
| 294 | 4 | `public static double maturityWeight(double remainingMonths)` | How much of its face a loan with this long left to run counts for. |

### the position (lines 310-364)

### the month's working (lines 365-423)

### the month (lines 424-635)

| line | len | member | says |
|---:|---:|---|---|
| 446 | 30 | `public void refresh(double branches, double householdSavings, double sectorCash, double sectorBook, double cityBook, double hou...` | Re-reads the city and re-prices credit. |
| 485 | 5 | `public void setWeightedBook(double sector, double city, double household)` | The same book, weighed by what each loan actually is. |
| 496 | 4 | `public void setMortgageBook(double insured, double weighted)` | ...and the insured mortgages inside the businesses' book (0.7.11), which the weight table shows at RISK_INSURED_MORTGAGE. |
| 502 | 1 | `public double getMortgageBook()` | The insured mortgages it holds, part of getSectorBook(). |
| 513 | 7 | `public void setHomeMortgageBook(double insured, double uninsured)` | ...and the households' home mortgages inside THEIR book (HO1): the insured and the uninsured, which the weight table's FAMILIES row carries at the weights Game.refreshBank() sets with them (RISK_INSURED_MORTGAGE, RISK... |
| 522 | 1 | `public double getHomeMortgageBook()` | The home mortgages it holds, insured and not, part of getHouseholdBook(). |
| 525 | 1 | `public double getInsuredHomeMortgageBook()` | ...the insured part of them, part of getHomeMortgageBook(). |
| 528 | 1 | `public double getCardBook()` | What the families owe it on their cards and lines: the households' book less the home mortgages. |
| 537 | 8 | `public void setSectorLoans(double[] loans, double[] interim)` | ...and the rest of the businesses' book by sector, with the interim financing apart (0.7.13): for each sector in Sectors.KEYS order, its loans that are neither an insured mortgage nor interim financing, and its interi... |
| 552 | 26 | **type** `public record HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double m...` | The held local-money book amounts read by the next startMonth's sheet and opening equity. |
| 556 | 4 | `{ ... }` _(in Bank.HeldBooks)_ |  |
| 561 | 6 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | The components before HO1's home mortgages, which are none. |
| 568 | 7 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | ...and before LE1's weighted city book, which the load's refresh then re-derives. |
| 575 | 1 | `public double[] loansBySector()` _(in Bank.HeldBooks)_ |  |
| 576 | 1 | `public double[] interimBySector()` _(in Bank.HeldBooks)_ |  |
| 579 | 5 | `public HeldBooks heldBooksForSave()` |  |
| 586 | 24 | `public void restoreHeldBooks(HeldBooks saved)` | Put the held books over the load's final refresh and deposit reconstruction, without settling anything. |
| 612 | 1 | `public double getLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owes it outside its insured mortgages and its interim financing. |
| 614 | 1 | `public double getInterimToSector(int sector)` | ...and its interim financing. |
| 616 | 1 | `public double getInterimBook()` | The interim financing it holds, every sector's: part of getSectorBook(). |
| 618 | 1 | `public double getBusinessLoans()` | What the businesses owe it outside the insured mortgages and the interim financing: the sector book less both. |
| 627 | 5 | `public void receiveInsuranceClaim(double amount)` | THE CITY PAYS AN INSURED LOSS (0.7.11): cash from the treasury for the part of a borrower's write-down that came off an insured mortgage. |
| 634 | 1 | `public double getInsuranceClaims()` | What the treasury paid it on insured mortgages this month. |

### THE CORPORATE BONDS IT HOLDS (0.7.12) (lines 636-726)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 5 | `public void setBondBook(double carrying, double weighted, double face)` | The bonds on its book as the market holds them - what they cost it, weighed, and their face - set by Game.refreshBank() beside the other books. |
| 676 | 6 | `public void buyBond(double cost, double weighted)` | It buys a bond: cash out, the bond on its book at what it paid, and what that weighs (RISK_BUSINESS for the months left, as Game.refreshBank() weighs it). |
| 684 | 7 | `public void sellBond(double proceeds, double cost)` | It sells one: cash in, what it cost off its book, the difference a gain or a loss this month. |
| 693 | 1 | `public void redeemBond(double face, double cost)` | ...or its issuer repays it at maturity: the face in, what it cost off its book. |
| 696 | 5 | `public void bondsWrittenDown(double cost)` | A default took this much of what its bonds cost it off its book: the write-off is booked with the issuer's loans' (writeOffSector()). |
| 703 | 7 | `public void takeBondCoupons(double amount)` | The coupons on its bonds this month: interest from a business, inside the pools. |
| 712 | 5 | `public void takeUnderwriting(double fee)` | Its fee for bringing an issue - the issue's costs, out of the proceeds: a transfer between two pools. |
| 719 | 1 | `public double getBondBook()` | What its bonds cost it, on its book; their face; what they weigh. |
| 720 | 1 | `public double getBondFace()` |  |
| 721 | 1 | `public double getBondWeighted()` |  |
| 723 | 1 | `public double getBondGains()` | The month's gain on bonds sold or repaid, its underwriting fees, and its coupons. |
| 724 | 1 | `public double getUnderwritingFees()` |  |
| 725 | 1 | `public double getInterestFromBonds()` |  |

### loans sold (LP1) (lines 727-777)

| line | len | member | says |
|---:|---:|---|---|
| 735 | 1 | `public LoanPackage.Book packages()` | The sold packages' book: live packages, the buyers' memory and the month's tallies. |
| 742 | 14 | `public void sellPackage(LoanPackage.Kind kind, double balance, double proceeds)` | It sells a package of one kind of home mortgage: the balance leaves its household book at once, with its weight (insured loans weigh RISK_INSURED_MORTGAGE, uninsured RISK_UNINSURED_MORTGAGE, as Game.refreshBank() weig... |
| 762 | 6 | `public void passToHolders(double interest, double servicing, double principal, double losses)` | The month's pass-through to the holders of its packages: the loans' interest less its servicing fee, and the principal they were repaid, go out of its cash; the interest is an expense and the servicing an income, and ... |
| 770 | 1 | `public double getPackageGains()` | The month's gain on packages sold over the balance they took off its book. |
| 772 | 1 | `public double getPassedInterest()` | The loans' interest passed on to the buyers of its packages this month, before its servicing fee. |
| 774 | 1 | `public double getServicingFees()` | The servicing fee it kept of that interest this month. |
| 776 | 1 | `public double getPassedLosses()` | The losses the buyers of its packages bore this month, which lower its provision. |

### carry (lines 778-837)

| line | len | member | says |
|---:|---:|---|---|
| 790 | 6 | `public void lendCarry(double amount)` | Lend to a foreigner who is about to take it abroad. |
| 798 | 7 | `public void repayCarry(double amount)` | ...and they bring it home. |
| 815 | 6 | `public void takeCarryInterest(double amount)` | The coupon, which arrives from abroad. |
| 831 | 1 | `public void setCarryBook(double amount)` | The carry book, set from the stock that owns it. |
| 833 | 1 | `public double getCarryBook()` |  |
| 834 | 1 | `public double getCarryLent()` |  |
| 835 | 1 | `public double getCarryRepaid()` |  |
| 836 | 1 | `public double getCarryInterest()` |  |

### WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) (lines 838-930)

### the four parts (lines 931-1084)

| line | len | member | says |
|---:|---:|---|---|
| 945 | 3 | `public double windowShare()` | The share of the bank's marginal money that comes from the window, 0 to 1: struck at the close from how the month ended funded - what it owed the window over everything it had borrowed, 0 while it holds reserves - and... |
| 956 | 6 | `public double fundsTransferPrice(double policyAnnual, int months)` | THE FUNDS-TRANSFER PRICE: what a dollar lent for this many months costs the bank - the policy rate, plus the window's penalty on the share of its money that is the window's, plus the city's term premium for the term (... |
| 980 | 1 | `public double runningCostRate()` | THE RUNNING COSTS: the last year's payroll and upkeep over the book they served, a year - or over what the bank's capital could carry at its own target (capitalTarget(); a fixed 11% until 0.7.8), whichever is larger. |
| 1013 | 1 | `public double expectedLossRate()` | THE EXPECTED LOSS: BASE_LOSS_RATE, what a sound book loses a year through the cycle. |
| 1016 | 3 | `public static double requiredReturn()` | The return the bank's owners are priced to want: Equity.requiredYield() at the world's rate, 12.5% at the defaults. |
| 1030 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight)` | THE CAPITAL CHARGE: the equity a loan of this risk ties up at the bank's own capital target (capitalPerDollar(); the target is capitalTarget() since 0.7.8, and before that the minimum plus a fixed three points), times... |
| 1050 | 3 | `public double capitalPerDollar(double riskWeight)` | THE EQUITY A DOLLAR LENT TIES UP at the bank's own target: its risk weight times capitalTarget(), and never less than the leverage requirement on the same dollar, leverageTarget() (0.7.11, round 2). |
| 1062 | 4 | `public double capitalPerDollar(double riskWeight, String sector)` | ...A DOLLAR LENT TO THIS SECTOR (0.7.12): the same formula with the capital its concentration adds - concentrationPerDollar(), the marginal add-on at the minimum, carried at the bank's own target in the proportion its... |
| 1068 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight, String sector)` | THE CAPITAL CHARGE ON A LOAN TO THIS SECTOR (0.7.12): capitalPerDollar() with its concentration, at the owners' return over the money. |
| 1080 | 4 | `public double concentrationCharge(double policyAnnual, int months, String sector)` | WHAT THE BOOK'S CONCENTRATION ADDS TO A LOAN TO THIS SECTOR, a year: its capital charge with the concentration less its capital charge without - the one formula, read twice. |

### THE BANK PRICES CONCENTRATION (0.7.12) (lines 1085-1469)

| line | len | member | says |
|---:|---:|---|---|
| 1192 | 5 | `public static double irbCorrelation(double pd)` | The IRB corporate asset correlation at this default rate, R(PD): 24% for the soundest, 12% for the riskiest, blended by exp(-50 PD). |
| 1199 | 4 | `public static double effectiveCorrelation(double pd, double herfindahl)` | ...and the book's, at its sector Herfindahl index: R(PD) x (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) x H). |
| 1205 | 10 | `public static double inverseNormal(double p)` | The inverse of the standard normal distribution, by bisection on BusinessDebtManager.normalCdf() - the game's one N - to the last bit. |
| 1220 | 5 | `public static double maturityAdjustment(double pd)` | The maturity adjustment at IRB_MATURITY_YEARS: (1 + (M - 2.5) b) / (1 - 1.5 b), b = (IRB_MATURITY_A - IRB_MATURITY_B ln PD)^2. |
| 1227 | 8 | `public static double irbCapital(double pd, double lgd, double rho)` | THE IRB CAPITAL a dollar needs at the minimum, K(PD, LGD, rho): the loss at the 99.9th percentile year less the expected loss, times the maturity adjustment. |
| 1237 | 11 | `public static double irbCapitalSlope(double pd, double lgd, double rho)` | ...its slope in the correlation, dK/drho: what the Euler rule's second term reads. |
| 1250 | 1 | **type** `public record Exposure(double amount, double pd, double lgd)` | One sector's exposure as the concentration reads it: what the bank stands to lose on it, its default rate, and the loss given default of what it holds. |
| 1262 | 43 | `public void setConcentration(java.util.Map<String, Exposure> bySector)` | THE BOOK'S CONCENTRATION, struck from every sector's exposure: its Herfindahl index, the add-on at the minimum and the weight it adds, and each sector's marginal add-on by the Euler rule. |
| 1307 | 3 | `public double concentrationPerDollar(String sector)` | A dollar lent to this sector: the capital its concentration adds at the minimum, the Euler rule's marginal add-on. |
| 1312 | 1 | `public double getConcentrationHerfindahl()` | The book's sector Herfindahl index, the add-on at the minimum, the weight it adds and the exposure it was struck on. |
| 1313 | 1 | `public double getConcentrationAddOn()` |  |
| 1314 | 1 | `public double getConcentrationWeighted()` |  |
| 1315 | 1 | `public double getConcentrationExposure()` |  |
| 1317 | 1 | `public Exposure getExposure(String sector)` | One sector's exposure as the book was struck, or null. |
| 1320 | 4 | `public double loanRate(double policyAnnual, int months, double riskWeight)` | A loan of this term and risk weight: the four parts, added up. |
| 1326 | 3 | `public double prime(double policyAnnual)` | PRIME: what a sound business pays - the four parts at RISK_BUSINESS, for a business loan's term. |
| 1347 | 5 | `public double insuredMortgageRate(double policyAnnual)` | AN INSURED MORTGAGE (0.7.11): what the money costs for its term - the funds-transfer price at Mortgage.MORTGAGE_TERM_MONTHS, the curve's ten-year point - running the bank, and the capital it ties up; no expected loss,... |
| 1364 | 6 | `public double homeMortgageRate(double policyAnnual, boolean insured)` | A HOME MORTGAGE (HO1): what the money costs for HomeLoan.TERM_MONTHS - the funds-transfer price at the curve's five-year point - running the bank, and the capital it ties up at its weight: RISK_INSURED_MORTGAGE, nothi... |
| 1372 | 3 | `public double householdRate(double policyAnnual)` | What a household's credit line starts from: the four parts at RISK_HOUSEHOLD, revolving, so no term premium. |
| 1403 | 3 | `public double cardRate(double policyAnnual)` | The card's base price; Household adds its holders' own risk and enforces the cap (the city's, CreditRules.cardRateCap()). |
| 1408 | 3 | `public double cardRate(double policyAnnual, CreditRules r)` | ...under a set of rules: what a preview of a moved cap reads (PolicyPreview.creditAt()). |
| 1416 | 3 | `public static double minimumShare(double annualRate, double minimum)` | The share of a card balance due in a month at an annual rate: the minimum's share, or the month's interest and CARD_MIN_PRINCIPAL if that is more (Household's arrears line divides what is spare by it). |
| 1421 | 3 | `public static double cardAccess(double income, PayTier tier, double shutOut)` | No card without positive income; a charge-off excludes its share, not its neighbours. |
| 1429 | 6 | `public static double cardAccess(double income, PayTier tier, double shutOut, double soldShare)` | ...with the bank's approvals widened by LAX_VOLUME for every unit of the card loans it sells on (LP1, LoanPackage.Book.lambda()), never past everyone: exactly the three-argument access where it sells none. |
| 1437 | 5 | `public static double cardAllowance(double debt, double late)` | Performing balances' annual loss plus late balances' charge-off before cure. |
| 1449 | 3 | `public double lendingRate(double policyAnnual)` | What a good credit pays to borrow here: prime, since 0.7.7. |
| 1465 | 4 | `public double carryRate(double policyAnnual)` | What the carry trade pays to borrow here: the same costs, at RISK_CARRY and short, since the money is taken abroad and wanted back on demand - with NO expected loss, because Jerus's call is that a carry borrower never... |

### what the four parts remember (lines 1470-1715)

| line | len | member | says |
|---:|---:|---|---|
| 1485 | 19 | `private void strikePrices()` | Adds the month that has just closed to the rings and strikes the two parts that read flows. |
| 1506 | 10 | `public double[] pricingHistoryToSave()` | The record, for the save: the count, then the two cost rings. |
| 1518 | 9 | `public void restorePricingHistory(double[] in)` | ...and back. |
| 1571 | 1 | `public double marginalCostOfFunds()` | WHAT THE NEXT DOLLAR OF LENDING COSTS THIS BANK TO FUND. |
| 1593 | 8 | `private double blendedCostOfFunds()` | The two tranches, blended at the weights the bank actually used them. |
| 1603 | 112 | `public void startMonth()` | Clears the month's flows. |

### the arithmetic (lines 1716-1745)

| line | len | member | says |
|---:|---:|---|---|
| 1728 | 1 | `public double getBook()` | Everything lent, carry included. |
| 1737 | 8 | `public double getWeightedBook()` | The book as CAPACITY sees it: risk- and maturity-weighted. |

### THE TRADING DESK (lines 1746-1823)

| line | len | member | says |
|---:|---:|---|---|
| 1788 | 5 | `public void markSecurities(double value)` | The exchange re-marks the inventory. |
| 1795 | 5 | `public void deskPays(double cash)` | The desk paid cash for shares. |
| 1802 | 5 | `public void deskReceives(double cash)` | ...and was paid for shares it sold. |
| 1809 | 5 | `public void receiveDividend(double amount)` | Dividends on the inventory: income, and cash. |
| 1816 | 1 | `public void restoreSecurities(double value)` | The load path puts the mark back without calling it income. |
| 1818 | 1 | `public double getSecurities()` |  |
| 1819 | 1 | `public double getTradingIncome()` |  |
| 1822 | 1 | `public double getMarkChange()` | What re-marking the inventory did to this month's trading result. |

### the desk held to its capital (0.7.8) (lines 1824-2467)

| line | len | member | says |
|---:|---:|---|---|
| 1884 | 4 | `public double deskCanCarry(double inventory, double price, double mark)` | HOW MANY OF A COMPANY'S SHARES THE DESK MAY STILL BUY ON THE CAPITAL IT HAS: as many as leave the bank at or over its target (targetEquity()) with them on its books - the shares carried at the weight the weighted book... |
| 1890 | 18 | `double deskCapitalCanCarry(double inventory, double price, double mark)` | Capital-only share room, kept separate so an actual posting can name the cash limit that binds it. |
| 1910 | 3 | `public double stableDeskRoom()` | Cash plus core deposits left for customer market-making after hot money leaves. |
| 1915 | 4 | `public double weightingRelief()` | How much lighter the weighting makes the book. |
| 1930 | 12 | `public double capacity()` | The most the bank can lend before it is funding itself at the central bank's window (abroad, until 0.7.0). |
| 1956 | 4 | `public double depositsGathered()` | What the bank has gathered: everything the city has banked with it - the households' savings and the businesses' cash - PLUS whatever the world has parked here. |
| 1964 | 1 | `public double getForeignDeposits()` | Hot money currently funding this bank, in local money. |
| 1967 | 4 | `public void setForeignDeposits(double amount)` | Told by Game each month, from CapitalFlows. |
| 1979 | 5 | `public void receiveHotMoney(double amount)` | Hot money arriving, as cash. |
| 1993 | 5 | `public void returnHotMoney(double amount)` | ...and leaving, which is the whole danger. |
| 2001 | 1 | `public double getHotMoneyIn()` |  |
| 2002 | 1 | `public double getHotMoneyOut()` |  |
| 2016 | 4 | `public double hotFundingShare()` | The share of the bank's funding that could leave at any time. |
| 2022 | 3 | `public double capitalLimit()` | What its capital supports, on the risk-weighted book - at the book's present mix, under the larger of the two requirements since round 2 of 0.7.11 (weightedBookSupportedBy()). |
| 2037 | 5 | `private double weightedBookSupportedBy(double equity)` | THE WEIGHTED BOOK THIS MUCH EQUITY SUPPORTS: equity over CAPITAL_RATIO while the risk-based minimum is the larger. |
| 2044 | 3 | `public boolean capitalBound()` | True when it is the capital that binds rather than the funding. |
| 2054 | 4 | `public double capitalRatio()` | Equity against the risk-weighted book - the ratio a regulator reads. |
| 2084 | 1 | `public double getShortfallThisMonth()` | The hole it failed with this month; nothing in a month it did not fail. |
| 2086 | 1 | `public double getShortfallLifetime()` | ...and over its life. |
| 2088 | 1 | `public boolean isInResolution()` | True while it waits for the city: failed, frozen, not yet resolved. |
| 2103 | 1 | `public boolean isInsolvent()` |  |
| 2105 | 1 | `public double getResolutionLoss()` | Over the city's life. |
| 2107 | 1 | `public double getResolutionLossThisMonth()` | This month only. |
| 2108 | 1 | `public int getFailures()` |  |
| 2151 | 6 | `public double[] solvencyToSave()` | The solvency record, for the save. |
| 2158 | 10 | `public void restoreSolvency(double[] state)` |  |
| 2195 | 29 | `public void resolveIfFailed()` | The bank fails: it is frozen, and it waits for the city. |
| 2234 | 4 | `private double exitTolerance(double moved)` | How near its exit level a frozen bank's equity must be to count as there: a hair of the largest figure that struck it - its balance sheet, or the capital just paid in - what those sums round by. |
| 2250 | 23 | `public double resolutionExitEquity()` | The equity at which the freeze lifts, however the bank gets there. |
| 2298 | 16 | `public double recapitalisationNeeded()` | What it would take to put the bank back on its feet. |
| 2342 | 5 | `public double domesticCapitalShare()` | The share of new paid-in capital the city's own savers can find. |
| 2371 | 13 | `public void injectCapital(double amount)` | Shareholders' money, put in as capital - and WHOSE shareholders. |
| 2395 | 7 | `public void injectCapital(double fromHome, double fromAbroad)` | Shareholders' money, put in as capital, and whose: the households' part came out of their savings through the register, the rest from the world. |
| 2410 | 6 | `public void payDividend(double amount)` | Pays the owners. |
| 2420 | 1 | `public double getDividendsPaid()` | What it paid its shareholders this month. |
| 2457 | 10 | `public void takeResolutionCapital(double amount)` | The city's capital in a resolution (0.7.14): the treasury's money, for every common share (Game.resolveBank()). |

### THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED (lines 2468-3228)

| line | len | member | says |
|---:|---:|---|---|
| 2588 | 39 | **type** `public static final class Preferred implements Cloneable` | One block of the city's senior preferred, as it was bought: what is outstanding at par, the dividends accrued on it and unpaid, the month it was issued, the common dividend a share a month it may not rise past while t... |
| 2598 | 1 | `Preferred()` _(in Bank.Preferred)_ |  |
| 2601 | 7 | `Preferred copy()` _(in Bank.Preferred)_ | A copy that shares nothing with this block (UP1, 2026-10-22): the autosave's, while the live block's arrears and par go on changing. |
| 2609 | 1 | `public double par()` _(in Bank.Preferred)_ |  |
| 2610 | 1 | `public double arrears()` _(in Bank.Preferred)_ |  |
| 2611 | 1 | `public int issued()` _(in Bank.Preferred)_ |  |
| 2612 | 1 | `public double capPerShare()` _(in Bank.Preferred)_ |  |
| 2613 | 1 | `public double warrantShares()` _(in Bank.Preferred)_ |  |
| 2614 | 1 | `public double strike()` _(in Bank.Preferred)_ |  |
| 2615 | 1 | `public int warrantsExpire()` _(in Bank.Preferred)_ |  |
| 2616 | 1 | `public boolean warrantsOut()` _(in Bank.Preferred)_ |  |
| 2619 | 1 | `public double rate(int month)` _(in Bank.Preferred)_ | Its dividend rate this month: PREFERRED_RATE, PREFERRED_STEP_RATE from the fifth anniversary. |
| 2622 | 1 | `public boolean inConsent(int month)` _(in Bank.Preferred)_ | True while the city's consent binds: outstanding, and under three years old. |
| 2625 | 1 | `public boolean due(int month)` _(in Bank.Preferred)_ | True once it is due to be redeemed: outstanding, at or past its third anniversary. |
| 2645 | 1 | `public void setMonth(int month)` | The city's month, for the preferred's anniversaries. |
| 2646 | 1 | `public int getMonth()` |  |
| 2649 | 5 | `public double preferredOutstanding()` | The city's preferred outstanding at par, every block: an equity line of its own ("Preferred shares (the city)"). |
| 2656 | 1 | `public java.util.List<Preferred> getPreferred()` | Every block, oldest first. |
| 2659 | 5 | `public double getPreferredArrears()` | The preferred dividends owed and unpaid, every block together: not a liability on the sheet until paid, as preferred arrears are not. |
| 2666 | 4 | `public boolean inConsentPeriod()` | True while any block's consent binds: no buyback, no rise in the common dividend a share. |
| 2672 | 1 | `public boolean wantsPreferred()` | True when a standing bank is under its minimum, or on the capital plan that began there (BKH1), and would ask the city for preferred. |
| 2680 | 4 | `private double preferredNeed()` | What it takes back to its target: recapitalisationNeeded() for a standing bank under its minimum, and, while its capital plan holds over it (BKH1), what it is still short of that same target - which is the one reading... |
| 2691 | 6 | `public double preferredOfferSize()` | WHAT IT ASKS THE CITY FOR: what takes it back to its target, held between PREFERRED_MIN_SHARE and PREFERRED_MAX_SHARE of its risk-weighted assets (getWeightedBook()). |
| 2699 | 3 | `public boolean preferredOfferCapped()` | True when 3% of its risk-weighted assets does not reach its target: it asks for 3%, and the rest is left to its own share issues. |
| 2704 | 3 | `public double preferredOfferShortOfTarget()` | ...and what the 3% leaves short of the target. |
| 2721 | 17 | `public double issuePreferred(double par, double price, double capPerShare, double shares)` | THE CITY BUYS ITS PREFERRED: cash in at par, an equity line of its own, warrants on WARRANT_SHARE of the par at `price` - last month's price of a share, which is their strike - for WARRANT_TERM_MONTHS - and never on m... |
| 2760 | 24 | `public double payPreferredDividends()` | THE MONTH'S PREFERRED DIVIDEND: every block accrues a twelfth of its rate on its par, into its own arrears, and the bank pays what it can of them, oldest block first - standing, and only from what it holds over its ta... |
| 2817 | 33 | `public double[] redeemDuePreferred(java.util.function.DoubleUnaryOperator offering)` | THE BLOCKS AT THEIR THIRD ANNIVERSARY ARE REDEEMED WHOLE (0.7.14; Jerus: "Sell new shares to repay"), oldest first, at the term sheet's price - "All redemptions of the Senior Preferred shall be at 100% of its issue pr... |
| 2877 | 37 | `public double repurchaseWarrants(double price, double sigma, double riskFree, java.util.function.DoubleSupplier shares, java.ut...` | THE CITY'S WARRANTS BOUGHT BACK, once no preferred is left: every warrant still out, at its fair value (warrantValue(), Black-Scholes) - the term sheet's "Following the redemption in whole of the Senior Preferred held... |
| 2916 | 1 | `public double getRepaymentRaisedThisMonth()` | What the offerings to repay the city raised this month, and over the bank's life. |
| 2917 | 1 | `public double getRepaymentRaisedLifetime()` |  |
| 2919 | 1 | `public int getRepaymentShortLifetime()` | How often a repayment was left part-paid, the public not taking the whole offering: once a month for each due block short, and once for the warrants. |
| 2947 | 20 | `public double exerciseExpiredWarrants(double price, double shares)` | WARRANTS AT THEIR EXPIRY, still out: exercised if in the money, cashless - and gone if not. |
| 2969 | 5 | `private double calls(Preferred p, double price, double sigma, double riskFree)` | One block's warrants as plain calls, undiluted: Black-Scholes on the shares they reach for the term they have left, no call worth more than the share. |
| 2976 | 4 | `private double dilution(double shares, double held)` | What each call is worth to the city once every warrant out is exercised (FWR1): the other owners' shares over the shares in issue after it. |
| 3000 | 7 | `public double warrantValue(double price, double sigma, double riskFree, double shares, double held)` | WHAT THE CITY'S WARRANTS ARE WORTH TO IT (FWR1): the fund's mark on them and the buyback's price. |
| 3013 | 4 | `public double warrantRoom(double shares)` | The warrant shares a new block may still reach (FWR1): WARRANT_MAX_SHARE of the shares in issue, less the warrants already out; none when what is left is 1e-9 of that line or less, the rounding of a count cut to it (r... |
| 3023 | 3 | `public double retireRoom(double shares)` | The most of its own shares the bank may buy back and cancel (REV-FWR1 5): what leaves the warrants out on no more than WARRANT_MAX_SHARE of what remains in issue. |
| 3044 | 13 | `public double repairWarrants(double shares)` | A SAVE'S WARRANTS PUT RIGHT AT ITS LOAD (FWR1): a block written before WARRANT_MAX_SHARE - at a quote on the exchange's floor the rule put warrants on WARRANT_SHARE x par / price shares, 2.04 trillion on a bank with t... |
| 3059 | 5 | `public double warrantSharesOut()` | How many shares the warrants still out reach. |
| 3072 | 6 | `public double[] cancelPreferred()` | THE HOLE TOOK THEM: every block of preferred and its warrants cancelled at a failure - they were capital. |
| 3086 | 5 | `public void wipeOwners()` | THE OLD OWNERS ARE WIPED OUT: their paid-in capital is written off against the losses, before the city's capital goes in - losses fall on common shareholders first (CDIC). |
| 3093 | 8 | `public void splitShares(double k)` | A split or consolidation of its shares: the dividend cap a share and the warrants' strike by the inverse, their count by the factor. |
| 3102 | 1 | `public double getPreferredIn()` |  |
| 3103 | 1 | `public double getPreferredRedeemedThisMonth()` |  |
| 3104 | 1 | `public double getPreferredDividendsThisMonth()` |  |
| 3105 | 1 | `public double getPreferredAccruedThisMonth()` |  |
| 3106 | 1 | `public double getWarrantsBoughtBackThisMonth()` |  |
| 3107 | 1 | `public double getOwnersWipedThisMonth()` |  |
| 3108 | 1 | `public double getPreferredCancelledThisMonth()` |  |
| 3109 | 1 | `public double getPreferredDividendsLifetime()` |  |
| 3110 | 1 | `public double getPreferredRedeemedLifetime()` |  |
| 3111 | 1 | `public double getWarrantsBoughtBackLifetime()` |  |
| 3114 | 4 | `public double[] preferredRecordToSave()` | The preferred's record, for the save: the arrears (the blocks carry their own; this is their sum, for reading), the three lifetime figures and what its offerings to repay raised. |
| 3120 | 14 | `public void restorePreferred(java.util.List<Preferred> blocks, double[] record)` | ...and back, with the blocks. |
| 3144 | 1 | `public double getFoundingSettlement()` | The one-off jump in the bank's cash when the city's first branch opens and it takes over the standing loan book. |
| 3147 | 1 | `public double getCapitalInjected()` | Shareholders' money from OUTSIDE the city. |
| 3156 | 1 | `public double getCapitalFromHome()` | ...and from the city's own savers. |
| 3159 | 1 | `public double getBailoutReceived()` | The treasury's money - a resolution's since 0.7.14, a gift before - from inside it. |
| 3173 | 36 | `public double openBranches(double nowStanding)` | Opens whatever branches have been built since last month, and says what capital they need. |
| 3211 | 1 | `public double getBranchesCapitalised()` |  |
| 3212 | 1 | `public void setBranchesCapitalised(double n)` |  |
| 3223 | 5 | `public double strain()` | Book over capacity. |

### the flows (lines 3229-3370)

| line | len | member | says |
|---:|---:|---|---|
| 3235 | 6 | `public void takeInterest(double amount)` | Interest arriving from a SECTOR or the CITY - both inside the audit, so this is a transfer between pools and declares nothing. |
| 3245 | 1 | `public double getInternalInterest()` | The part of the month's interest that came from inside the city's pools. |
| 3256 | 6 | `public void takeDiscount(double amount)` | Paper bought below par: income the bank earns without any cash moving - and since BPM1 paper bought above it, signed: the month's premium amortised comes off the interest it earned, a yield adjustment over the paper's... |
| 3281 | 3 | `public double sellPaperBack(double price, double principal)` | THE TREASURY BUYS ITS PAPER BACK FROM THE BANK (0.7.0), which is who holds it: the price arrives as cash, the book drops by the principal at once rather than at the next refresh, and the difference is the bank's gain ... |
| 3292 | 13 | `public double sellPaperBack(double price, double principal, double unearned)` | ...and since 0.7.1 at amortised cost: the unearned discount riding on the face that leaves goes with it, so the gain is the price less what the book carried the paper at - face less the discount not yet earned. |
| 3312 | 5 | `public double paperSaleGain(double price, double face, double unearned)` | What this sale would book, struck before it happens (ASH3, Jerus's Ashbourne finding 13: the player cannot see what a buyback or the holdings dial costs the bank): the price less what the book carries the paper at - t... |
| 3325 | 3 | `private double unearnedLeaving(double unearned)` | BPM1: the unearned discount a sale of this paper takes off the book with its face: the slice's own, signed, so a premium the book carries leaves with it, and a discount whole. |
| 3330 | 3 | `public static double cityPaperWeight(double face, double remainingMonths)` | What a face of the city's paper weighs against capital with this long left: the weight the refresh gives it (Game.refreshBank()), and so the weight that leaves the book with it. |
| 3340 | 7 | `public double ratioAfterPaperSale(Debt d, double price, double face, double unearned)` | The ratio the Bank tab shows (bindingRatio(): the leverage ratio when that binds, the risk-based one otherwise) as it would stand when the bank has sold this face of this piece at this price, with this much unearned d... |
| 3354 | 9 | `public double ratioAfterPaperTrade(double cashChange, double faceChange, double unearnedChange, double weightChange)` | ...and as it would stand after a trade of the city's paper of any direction (the holdings dial's): the cash, the face on the book, the unearned discount and the weight each change by what is given, signed - a sale's c... |
| 3365 | 5 | `private double bindingRatioOf(double equity, double exposure, double weighted)` | The binding ratio of an equity over an exposure and a risk-weighted book: bindingRatio()'s own reading, given the three. |

### THE CITY'S PAPER CHANGES HANDS (0.7.1) (lines 3371-3755)

| line | len | member | says |
|---:|---:|---|---|
| 3401 | 1 | `public double getPaperSoldToCentralBank()` |  |
| 3402 | 1 | `public double getPaperBoughtFromCentralBank()` |  |
| 3415 | 1 | `public void setUnearnedDiscount(double amount)` |  |
| 3416 | 1 | `public double getUnearnedDiscount()` | BPM1: signed, a premium carried |
| 3417 | 1 | `public double getPaperGains()` |  |
| 3418 | 1 | `public double getPaperBoughtFromHouseholds()` |  |
| 3419 | 1 | `public double getPaperBoughtFromFirms()` |  |
| 3421 | 6 | `private void addToCityBook(double face)` |  |
| 3429 | 5 | `public double buyPaperFromHouseholds(double price, double face, double unearned)` | A household sells this face to the desk for this price. |
| 3442 | 5 | `public double buyPaperFromFirms(double price, double face, double unearned)` | A business sells this face to the desk for this price (CD2, slice 4): the households' trade, and the same book entry. |
| 3456 | 4 | `public double buyPaperFromWorld(double price, double face, double unearned)` | The world sells this face to the desk for this price (CD2, slice 5): the households' trade, whatever the bank's room (as it buys theirs), and the same book entry. |
| 3467 | 8 | `private double takePaperOntoTheBook(double price, double face, double unearned)` | The desk pays this price and the face joins its book with the unearned discount riding on it: the month's gain or loss is the difference. |
| 3477 | 11 | `public double sellPaperToCentralBank(double price, double face, double unearned)` | The central bank buys this face from the bank's book, in money it made. |
| 3490 | 4 | `public double paperSaleToCentralBankGain(double price, double face, double unearned)` | What selling the central bank this face at this price would book, struck before it happens (ASH3): the price less the face less the discount not yet earned on it. |
| 3496 | 3 | `public double paperPurchaseFromCentralBankGain(double price, double face, double unearned)` | ...and what buying it back from the central bank would book: the face less its discount, less the price; nothing since BPM1, the discount handed in being the purchase's own (face less the price: Game.holdingsPlan()). |
| 3501 | 10 | `public double buyPaperFromCentralBank(double price, double face, double unearned)` | ...and sells it back: the bank pays, and the face returns to its book. |
| 3538 | 4 | `public void restrikeDiscount(double gain)` | THE DISCOUNT RE-STRUCK (BK1): the part of the month's gains on the city's paper that is the pooled discount re-blending at a reopening, not a trade. |
| 3577 | 5 | `public void restrikeCarriedDiscount(double gain)` | THE DISCOUNT RE-STRUCK WHERE IT HAPPENS (BD1): the gain or loss from the pooled discount moving the book's figure for the bank (DebtManager.bankUnearnedDiscount()) by more or less than the trade that moved it carried,... |
| 3585 | 1 | `public double getDiscountRestruck()` |  |
| 3589 | 1 | `public double getBuybackGains()` |  |
| 3592 | 4 | `public void takeRepayment(double amount)` | Principal coming back. |
| 3598 | 4 | `public void lend(double amount)` | Money out the door. |
| 3604 | 5 | `public void lendToHouseholds(double amount)` | Lending to a family, which crosses the audit's boundary and is counted. |
| 3611 | 4 | `public void takeFromHouseholds(double principal, double interest)` | ...and from a household, which is outside, so both halves are declared. |
| 3624 | 4 | `public void writeOff(double amount)` | A loan that will not be repaid. |
| 3635 | 5 | `public void writeOffSector(String sector, double amount)` | ...on a business's book, by name (0.7.8), so the month's provide() can draw it against the allowance that sector's book opened the month holding. |
| 3642 | 5 | `public void writeOffHouseholds(double amount)` | ...and on the families' book, the debts of those discharged this month. |
| 3661 | 6 | `public void lendHomeMortgage(double amount, boolean insured)` | A home mortgage lent: the cash goes out to the seller (HO1), for the buyer, who owes it. |
| 3673 | 9 | `public void takeHomeMortgage(double principal, double interest)` | ...and what the owners paid on their home mortgages: the principal and the interest, both cash in. |
| 3690 | 5 | `public void writeOffHomeMortgages(double amount)` | ...and an UNINSURED home mortgage that will not be repaid, the loss recognised (HO1). |
| 3697 | 1 | `public double getHomeLent()` | What it lent on home mortgages this month. |
| 3699 | 1 | `public double getHomeRepaid()` | ...the principal the owners repaid on them. |
| 3701 | 1 | `public double getHomeInterest()` | ...the interest they paid, inside getInterestFromHouseholds(). |
| 3703 | 1 | `public double getHomeWrittenOff()` | ...and the uninsured loss it recognised on them, inside getWriteOffs(). |
| 3706 | 3 | `public void payRunning(double payroll, double upkeep)` | Wages and running costs, which are real money leaving. |
| 3716 | 5 | `public void payRunning(double payroll, double repairs, double operating, double operatingPerLaterBranch)` | ...and with the operating cost one LATER branch carries (0.7.19, revised: the charter is exempt from it - see THE BRANCHES, BY THEIR CUSTOMERS). |
| 3745 | 6 | `public void payRunning(double payroll, double repairs, double operating)` | Wages, the branches' repairs and their operating costs (0.7.19): upkeep is the repairs and the running costs together, which is what every reader of it - the profit, the running-cost rate a loan is priced on, the bran... |
| 3754 | 1 | `public double getOperatingCost()` |  |

### FEES (0.7.7) (lines 3756-3830)

| line | len | member | says |
|---:|---:|---|---|
| 3794 | 4 | `public double accountFee(double priceIndex)` | A month's account fee per housed household, the base times this factor (Game passes 1 since 0.7.42: the base is struck at the expected price level; it passed the price index), in today's money - nothing in a city with... |
| 3803 | 5 | `public void takeAccountFees(double amount)` | The households' account fees, in cash from outside the pools. |
| 3811 | 1 | `public void setCustomers(double households)` |  |
| 3812 | 1 | `public double getCustomers()` |  |
| 3815 | 5 | `public void takeLoanFees(double amount)` | Loan fees a business paid out of its proceeds: cash from another pool. |
| 3822 | 4 | `public void bookLoanFees(double amount)` | Loan fees added to what the households owe: income now, no cash until they repay, and the book carries them from the next refresh. |
| 3827 | 1 | `public double getAccountFees()` |  |
| 3828 | 1 | `public double getLoanFeesPaid()` |  |
| 3829 | 1 | `public double getLoanFeesOwed()` |  |

### THE FUNDING SIDE (lines 3831-4306)

| line | len | member | says |
|---:|---:|---|---|
| 3869 | 1 | `public double depositRate()` | The rate savers are being paid, a year: the month's payout over the deposits - the rate the bank chose, unless its interest margin could not pay it (isDepositPayoutHeld()). |
| 3872 | 1 | `public boolean isDepositPayoutHeld()` | True when rule 2 of WHAT TO PAY SAVERS held the savers under the rate the bank chose - its margin, after its running costs or at the savers' share, could not pay it. |
| 3876 | 1 | `public double getDepositInterestToHouseholds()` |  |
| 3877 | 1 | `public double getDepositInterestToSectors()` |  |
| 3878 | 1 | `public double getDepositInterestToForeign()` |  |
| 3879 | 4 | `public double depositInterest()` |  |
| 3900 | 1 | `public double earningAssets()` | Everything that earns it interest, as it stands: its loans, the bonds and the city's paper it holds, the carry and the families' credit lines (getBook()), and its reserves at the central bank, which earn the policy ra... |
| 3908 | 4 | `public double netInterestMargin()` | What it charges borrowers and earns on its reserves, less what it pays savers, the window and foreign wholesale creditors, at a yearly rate on the assets that earn it interest (earningAssets()): a bank's whole busines... |
| 3927 | 1 | `public double borrowings()` | Everything it owes: the mirror of a negative cash position. |
| 3937 | 1 | `public double depositFunding()` | The cheap tranche - the city's own money, lent back out. |
| 3940 | 1 | `public double wholesaleFunding()` | Funding past deposits, split between the collateralised window and foreign wholesale. |
| 3968 | 1 | `public void setSettledWindow(java.util.function.DoubleSupplier outstanding)` | The central bank's actual claim, including the inherited claim of a newly loaded city. |
| 3969 | 1 | `public double getWindowOutstanding()` |  |
| 3972 | 1 | `public void setWindowInterestDue(java.util.function.DoubleSupplier due)` |  |
| 3973 | 1 | `public double getWindowInterestDue()` |  |
| 3976 | 1 | `public void payWindowInterest(double paid)` | Cash collected by the window; its expense was already accrued by fundToCover(). |
| 3989 | 1 | `public void setGovernmentCollateral(java.util.function.DoubleSupplier value)` |  |
| 3992 | 10 | `public double windowCollateral()` | Eligible domestic loans net of allowances and government paper at market, after haircuts; no equity or carry. |
| 4004 | 11 | `public double windowFunding()` | Window tranche: collateralised and with every dollar of equity inventory kept out of it. |
| 4017 | 1 | `public double windowCreditLimit()` | The ceiling on total issued principal, separate from the current funding request. |
| 4020 | 8 | `public double requiredStableFunding()` | NSFR approximation by book: the equity desk is wholly stable-funded, with no overnight allowance. |
| 4030 | 4 | `public double coreStableFunding()` | Own capital and core deposits; hot money and overnight advances have no stable value. |
| 4036 | 1 | `public double getForeignWholesale()` | The foreign wholesale liability actually settled, distinct from hot deposits. |
| 4037 | 1 | `public double getForeignWholesaleIn()` |  |
| 4038 | 1 | `public double getForeignWholesaleOut()` |  |
| 4039 | 1 | `public double getForeignFundingCost()` |  |
| 4041 | 1 | `public double getForeignFundingRate()` | The rate the foreign stock is locked at: its tranches' average, each struck at the offer of the month it was lent or rolled (BFW1). |
| 4043 | 1 | `public double getForeignQuote()` | The foreign lenders' quote for new term money before the bank's own spread: the sovereign's local-money term rate (BFW1). |
| 4045 | 1 | `public double getWholesaleRefused()` | The new money a closed market refused this month: what the bank asked of it while insolvent or in resolution (BFW1). |
| 4046 | 1 | `public double foreignShare()` |  |
| 4047 | 1 | `public double getWindowFundingCost()` |  |
| 4070 | 1 | `public boolean wholesaleMarketOpen()` | True while foreign lenders will add money: a bank with branches that is neither insolvent nor in resolution. |
| 4073 | 5 | `public double wholesaleSpread()` | What foreign lenders add to the sovereign's term quote for this bank's own credit: none at or over its capital target. |
| 4080 | 1 | `public double wholesaleOffer()` | The annual rate new term money costs it this month: the quote and its own spread. |
| 4083 | 20 | `public void settleForeignFunding(double window)` | Refinance the residual abroad; net cash already carries the borrowing, so only its gross pool moves. |
| 4105 | 4 | `public double[] fundingToSave()` | Stocks and flows kept together so loading cannot reconstruct a month's financing. |
| 4111 | 16 | `public void restoreFunding(double[] saved)` | ...and read back. |
| 4129 | 1 | `public void setForeignFundingRate(double annual)` | Foreign lenders' term quote in local money, including the city's credit spread; the bank's own is added at the settle (wholesaleOffer()). |
| 4136 | 1 | `public double fundingRate()` | The weighted annual price of its external funding: the collateralised window at policy plus its saved spread and foreign term money at its local-money quote. |
| 4149 | 6 | `public void fundToCover(double policyAnnual)` | Settles the funding for the month: charge for what was borrowed, then borrow what is short or repay what is spare. |
| 4164 | 142 | `public void fundToCover(double policyAnnual, double windowDeferred, double windowHeld)` | ...and the advance the window holds past that tranche, which the last settle asked back and the central bank's reserves could not take (CentralBank.getWindowDeferred()): owed all the same, and priced at the window's r... |

### WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. (lines 4307-4456)

| line | len | member | says |
|---:|---:|---|---|
| 4378 | 7 | `public double fundingPosition()` | How the bank is funded, 0 to 1: 0 while it holds reserves (its cash is positive), 1 once it is borrowing at the window, and in between the share of what its branches gathered that it has lent out. |
| 4387 | 4 | `public double depositShare()` | The share of the policy rate the bank's funding asks it to pass on: between DEPOSIT_SHARE_FLUSH and DEPOSIT_SHARE_AT_WINDOW, by fundingPosition(). |
| 4394 | 1 | `public double getChosenDepositRate()` |  |
| 4406 | 19 | `private double chooseDepositRate(double policyAnnual)` | The month's deposit interest, in money. |
| 4436 | 7 | `public double depositRateAt(double policyAnnual)` | RULE 1 ON ITS OWN, at a policy rate of the caller's (0.7.36): the rate the bank would choose for its savers next month - the rate its funding asks for (depositShare() of the dial, under the window's), moved a sixth of... |
| 4446 | 1 | `public int getMonthsPayoutHeld()` |  |
| 4449 | 1 | `public double getFundingCost()` | What the window charged this month, paid to the central bank. |
| 4451 | 1 | `public double getWindowOwedCost()` | ...of which on the advance the last settle left owed past the tranche, the central bank's reserves short of its repayment. |
| 4453 | 1 | `public double getWindowPastDueCost()` | The month's past-due increment on that principal, OC10 4.2's 500bp, billed with the window's interest (BWP1). |
| 4455 | 1 | `public double getPlacementIncome()` | What its reserves earned at the central bank this month, at the policy rate. |

### THE THREE STATEMENTS (lines 4457-4568)

| line | len | member | says |
|---:|---:|---|---|
| 4480 | 1 | `public double cashReserves()` | Cash it is actually sitting on. |
| 4487 | 1 | `public double totalAssets()` | Total assets: the loan book net of what it has set aside against it (netLoans(), since 0.7.8), whatever cash it has not lent, and what the desk holds. |
| 4490 | 1 | `public double netLoans()` | The loans as the balance sheet carries them (0.7.8): what is owed, less the allowance for what will not come back. |
| 4493 | 1 | `public double shortSecurities()` | ...and a desk that is short owes the shares: a liability at the mark. |
| 4520 | 3 | `public double totalLiabilities()` | What the bank owes: what it borrowed to fund its book (past its deposits, at the central bank's window since 0.7.0), and the hot money. |
| 4532 | 1 | `public double equity()` | The residual - and, once the two above are written out, simply the book plus the cash position. |
| 4535 | 1 | `public double getOpeningEquity()` | Equity as it stood at the top of the month. |
| 4540 | 1 | `public double interestIncome()` | What every borrower paid it this month. |
| 4543 | 3 | `public double netInterestIncome()` | ...less what it paid savers and what it paid the window. |
| 4548 | 1 | `public double feeIncome()` | ...plus its fees, since 0.7.7: the accounts, and the loans written. |
| 4558 | 1 | `public double afterLosses()` | ...less the provision for the loans that will not come back (0.7.8): what the allowance rose by, and whatever the month wrote off that it had not already set aside - provisions(). |
| 4561 | 1 | `public double operatingExpenses()` | ...less the tellers and the lights. |
| 4564 | 1 | `public double afterTrading()` | ...plus what the desk made or lost. |
| 4567 | 1 | `public double profitBeforeTax()` | What it made before the city took its share. |

### tax (lines 4569-4693)

| line | len | member | says |
|---:|---:|---|---|
| 4612 | 1 | `public double getProfitLastMonth()` | Profit the tax is charged on: the month that has just finished - and, since 0.7.7, what the month before it earned after its own close (getCarriedLate(); see PROFIT THAT LANDS AFTER THE CLOSE). |
| 4615 | 54 | `public void closeMonth()` | Called at the end of the month, once the profit is final. |
| 4681 | 3 | `public double lateProfit()` | What this month earned after its close: the part of its profit next month's tax and dividend will carry. |
| 4686 | 1 | `public double getCarriedLate()` | What last month earned after its close, inside getProfitLastMonth(). |
| 4689 | 4 | `public void restoreLateProfit(double value)` | The load path: what the saved month earned after its close. |

### LAST MONTH, KEPT ON PURPOSE (lines 4694-4846)

| line | len | member | says |
|---:|---:|---|---|
| 4721 | 15 | `public double[] lastMonthToSave()` |  |
| 4760 | 25 | `public void restoreLastMonth(double[] state)` | ...AND THE TWO PRICES THE MONTH CLOSED AT, added 2026-09-13 with the cost-of-funds floor. |
| 4787 | 1 | `public void setProfitLastMonth(double value)` | Restored from the save, so next month taxes the right figure. |
| 4799 | 1 | `public void setDepositRate(double rate)` | What savers were paid in the month this save was taken in. |
| 4802 | 1 | `public double getTaxPaid()` | What the city took this month. |
| 4815 | 5 | `public double chargeTax(double annualProfitRate)` | Hands the city its share of last month's profit. |
| 4822 | 3 | `private static double taxOn(double profit, double profitTaxRate)` | The city's share of a month's profit at this rate: nothing on a loss. |
| 4833 | 3 | `public double taxAt(double annualProfitRate)` | What chargeTax() would take at the top of next month at this rate (0.7.36): the profit the month just closed on, taxed at it. |
| 4843 | 3 | `public double getProfitAfterTaxLastMonth(double profitTaxRate)` | Last month's profit AFTER the tax it will be charged at this rate: what the owners are paid a share of (Game.payDividends()) and what the register records (Equity.recordMonth()), as every sector's own net income is. |

### THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) (lines 4847-4925)

### the allowance (lines 4926-5204)

| line | len | member | says |
|---:|---:|---|---|
| 4936 | 3 | `public static double lossIfDefaulted(double principal, double assets)` | What the BACKSTOP would cost the bank on a business owing this against these assets (BusinessDebtManager.restructure()): everything owed past BusinessDebtManager.RESTRUCTURE_TARGET of its assets - all of it, for a sec... |
| 4941 | 4 | `public static boolean sectorWatched(double principal, double assets)` | A business borrower in trouble: owing past SECTOR_WATCH_LEVERAGE of its assets, or anything at all against none. |
| 4954 | 6 | `public static double stageTwoShare(double principal, double assets)` | The share of a sector's firms, by what they owe, past the watch line: the curve's spread of fortunes (BusinessDebtManager.ASSET_VOLATILITY) read at SECTOR_WATCH_LEVERAGE instead of the default point, N(ln(L / SECTOR_W... |
| 4992 | 3 | `public static double sectorAllowance(double principal, double assets)` | The allowance a business's book holds, read off the curve its firms default on (0.7.8) - the same PD(L) that writes the month's slice off (BusinessDebtManager.defaultProbability()), so the allowance is what the slices... |
| 5005 | 3 | `public static double sectorAllowance(double owed, double principal, double assets)` | ...ON WHAT IT OWES NOW, READ AT ITS QUARTER (0.7.8): the curve read at principal over assets - the averages of its last quarter's readings (BusinessDebtManager.quarterPrincipal(), quarterAssets()) - and the loss struc... |
| 5018 | 13 | `public static double sectorAllowance(double owed, double principal, double assets, double lossGivenDefault)` | ...AT A LOSS GIVEN DEFAULT OF ITS OWN (0.7.12): a loan's for what the sector owes the bank, a bond's for the sector's bonds it holds (BusinessDebtManager, RECOVERIES BY INSTRUMENT, since round 2; round 1 read the two ... |
| 5039 | 3 | `private static double floorAt(double lgd)` | THE FLOOR IS THE SOUND BOOK'S LOSS, at this loss given default (0.7.12): BASE_LOSS_RATE is a sound LOAN's loss, so at a loan's loss given default it is BASE_LOSS_RATE, and a dollar that loses more when it defaults - a... |
| 5076 | 17 | `public void provide(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | THE MONTH'S PROVISION: sets every book's allowance from its borrowers as they stand now, and draws the month's write-offs against what each book held when the month opened. |
| 5101 | 11 | `public void openAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | ...and a bank that has never held one: the allowance its borrowers call for, set up WITHOUT a provision - the month it opens on holds it from its start. |
| 5113 | 27 | `private void strikeAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` |  |
| 5142 | 5 | `public double getAllowance()` | Everything set aside against the book. |
| 5149 | 1 | `public double getSectorAllowance()` | ...against the businesses' book, all of it. |
| 5151 | 1 | `public double getSectorAllowance(String sector)` | ...against one sector's. |
| 5164 | 4 | `public double[] getAllowanceReading(String sector)` | What the allowance on a sector was struck on, as Game.bankReadings() handed it over at the month's provision: {the quarter's principal, its assets, what it owes that nobody insures, the loans' loss given default, the ... |
| 5170 | 1 | `public double getWrittenOff(String sector)` | What this month wrote off one sector's book - its defaulted firms' slice, or the backstop (0.7.8: the Bank tab's "this month", beside the allowance). |
| 5172 | 1 | `public double getHouseholdAllowance()` | ...against the families'. |
| 5174 | 1 | `public int getStage(String sector)` | 2 when that sector's book is in trouble - most of its firms past the watch line - 1 when most are sound. |
| 5176 | 1 | `public double getStageTwoShare(String sector)` | The share of that sector's book in stage 2, as the last provide() struck it (stageTwoShare()). |
| 5178 | 1 | `public int getHouseholdStage()` | 2 when any family's line is in trouble, 1 when none is. |
| 5180 | 1 | `public double getHouseholdWatchedDebt()` | The families' debt in the cells that are in trouble. |
| 5182 | 1 | `public java.util.Set<String> getSectorsWatched()` | The sectors whose books are in stage 2. |
| 5184 | 1 | `public int getBooksWatched()` | How many of its books are in stage 2: each sector's, and the families' as one (0.7.9, the Bank tab's count of borrowers in trouble). |
| 5186 | 1 | `public double getOpeningAllowance()` | The allowance the month opened with. |
| 5194 | 1 | `public double provisions()` | THE PROVISION, the income statement's line: what the allowance rose by this month and whatever was written off that it had not set aside - which is the allowance's move plus every write-off. |
| 5197 | 1 | `public double getAllowanceUsed()` | The month's write-offs that the allowance had already set aside. |
| 5200 | 1 | `public double getWriteOffsBeyondAllowance()` | ...and the part it had not, which reached the statement the month it was written off. |
| 5203 | 1 | `public double getProvisionCharge()` | The part of the provision that went into the allowance: its rise less what the write-offs drew out of it. |

### what it holds (lines 5205-5346)

| line | len | member | says |
|---:|---:|---|---|
| 5232 | 1 | `public void hearCapitalRule(boolean basel3)` | Hears which capital rule stands this month: true from the month L8 is known (always, in a city founded the default way). |
| 5235 | 1 | `public boolean conservationBufferRequired()` | Whether the Basel III conservation buffer is the rule this month (L8). |
| 5238 | 2 | `public double bufferFloor()` | The least buffer the rule asks over the minimum this month: CONSERVATION_BUFFER once L8 is known, BUFFER_BEFORE_L8 before. |
| 5255 | 10 | `private void recordLosses()` | Files the month that has just closed into the loss record. |
| 5282 | 8 | `public double trailingLossRate()` | The last twelve recorded months' provisions over their average weighted book - or over what its branches' founding capital is built to carry at the minimum (branches x paidInPerBranch / CAPITAL_RATIO), whichever is la... |
| 5292 | 1 | `public double getWorstLossRate()` | The worst year it has lived through, as the capital target reads it. |
| 5339 | 1 | `public double capitalBuffer()` | Its buffer over the minimum: the worst year it has recorded, never less than the rule's floor (bufferFloor(): CONSERVATION_BUFFER from L8) nor more than MAX_BUFFER. |
| 5342 | 1 | `public double capitalTarget()` | THE TARGET it chooses: the city's minimum and its own buffer. |
| 5345 | 1 | `public double capitalTop()` | ...and the top of its band. |

### the leverage ratio (0.7.11, round 2) (lines 5347-5430)

| line | len | member | says |
|---:|---:|---|---|
| 5369 | 1 | `public double exposure()` | THE EXPOSURE MEASURE the leverage ratio is struck on: everything on its balance sheet at the value the sheet carries it at, whatever it weighs - totalAssets(). |
| 5372 | 4 | `public double leverageRatio()` | Equity over the exposure measure: the leverage ratio a regulator reads. |
| 5384 | 4 | `public double leverageTarget()` | ITS OWN LEVERAGE TARGET: scale the leverage minimum by the risk target over the original CAPITAL_RATIO. |
| 5390 | 4 | `public double leverageTop()` | ...and the top of its band, retaining its management cushion over that independent baseline. |
| 5410 | 3 | `public double minimumEquity()` | THE MINIMUM THE CITY REQUIRES, IN MONEY: the larger of the risk-based one, CAPITAL_RATIO of the weighted book, and the leverage one, LEVERAGE_RATIO_MIN of the exposure. |
| 5415 | 3 | `public boolean leverageBinds()` | True when the leverage requirement is the larger - when a bank's zero-weighted assets are what its capital is short against. |
| 5420 | 1 | `public double bindingRatio()` | Its capital as a ratio on the measure that binds: the leverage ratio when leverageBinds(), the risk-based capitalRatio() otherwise - the figure the Bank tab's bar and status read. |
| 5423 | 1 | `public double bindingMinimum()` | The minimum on the binding measure: LEVERAGE_RATIO_MIN or CAPITAL_RATIO. |
| 5426 | 1 | `public double bindingTarget()` | Its target on the binding measure: leverageTarget() or capitalTarget(). |
| 5429 | 1 | `public double bindingTop()` | ...and the top of its band on it: leverageTop() or capitalTop(). |

### what it does with profit (lines 5431-5469)

| line | len | member | says |
|---:|---:|---|---|
| 5440 | 1 | **type** `public enum Payout` | What the bank does with its profit, as its capital stands. |
| 5447 | 3 | `public double targetEquity()` | The equity its target calls for on the book it has: the larger of its target on the weighted book and its leverage target on the exposure (0.7.11, round 2 - minimumEquity() says why). |
| 5459 | 4 | `public double topEquity()` | The equity at the top of its band - and NEVER LESS THAN WHAT ITS STANDING BRANCHES WERE FOUNDED WITH, paidInPerBranch each: the capital a counter is opened with is what the running costs are already priced on (strikeP... |
| 5465 | 4 | `public double excessCapital()` | What it holds past the top of its band: what it returns, a twelfth a month. |

### the capital plan (BKH1) (lines 5470-5634)

| line | len | member | says |
|---:|---:|---|---|
| 5518 | 11 | `public void strikePayoutStance()` | THE MONTH'S CLOSE, read for the capital plan: once a month, when the last thing that moves its equity or its minimum has (Game.nextMonth(), before the audit). |
| 5531 | 7 | `public void initializePayoutStance()` | An older save carries no plan: one is on it if its own restored books are under the minimum, its count at nothing. |
| 5540 | 1 | `public boolean onCapitalPlan()` | True while a standing bank is on its capital plan: the last close struck was under its minimum, or within RESTORATION_MONTHS after one that was. |
| 5543 | 1 | `public int adequateCapitalMonths()` | The closes in a row at or over its minimum so far, on its plan; nothing off it. |
| 5546 | 1 | `public boolean isUnderMinimum()` | True when a standing bank's capital is under its minimum as its books are now, whatever the plan. |
| 5549 | 1 | `public Payout payoutStance()` | Where its capital puts it, for the words and the rules: its books as they are, held under its minimum while its capital plan is (BKH1). |
| 5552 | 9 | `Payout capitalStanceNow()` | ...and with no plan: what its equity says now. |
| 5563 | 10 | `public String payoutDecision()` | ...in words, for the Bank tab. |
| 5583 | 12 | `public double dividendDue(double profitAfterTax)` | WHAT IT PAYS ITS OWNERS this month, on last month's profit after tax. |
| 5603 | 3 | `public double payOwners(double profitAfterTax)` | Pays its owners what dividendDue() says, and keeps what the rule read - the profit it was paid on, the excess over the top and the room over the target - so the month's decision can be read back. |
| 5615 | 13 | `public double payOwners(double profitAfterTax, double sharesInIssue)` | ...and with the shares in issue, for the city's consent (0.7.14): while a block of its preferred is under three years old the common dividend a share does not rise past what it was the year before the city bought it (... |
| 5631 | 1 | `public double getPayoutProfit()` |  |
| 5632 | 1 | `public double getPayoutExcess()` |  |
| 5633 | 1 | `public double getPayoutOverTarget()` |  |

### its own shares (lines 5635-5808)

| line | len | member | says |
|---:|---:|---|---|
| 5669 | 6 | `public void buyBackOwnShares(double paid)` | The desk bought the bank's own shares back and cancelled them: cash out, equity down, no income. |
| 5677 | 5 | `public void issueOwnShares(double received)` | ...and issued new ones: cash in, equity up, no income. |
| 5697 | 7 | `public boolean buysBackOwnShares()` | True when the desk buys the bank's own shares back from whoever sells: standing, off its capital plan (BKH1), and at or over its own capital target. |
| 5725 | 4 | `public boolean issuesOwnShares()` | ...and when it issues new ones to whoever buys: standing, lending, and UNDER its own target - raising the capital its rule says it is short of, and never while it holds what it wants. |
| 5743 | 3 | `public double spareCapital(double inventory)` | WHAT IT HOLDS OVER ITS TARGET: its equity less targetEquity(), with the desk's inventory carried at `inventory` rather than at the securities line's last mark - the line lags the desk's deals within a month until the ... |
| 5748 | 6 | `private double spareOnRisk(double inventory)` | Its spare capital against its target on the weighted book, the inventory carried at `inventory`. |
| 5760 | 6 | `private double spareOnLeverage(double inventory)` | ...and against its leverage target on the exposure (0.7.11, round 2). |
| 5768 | 1 | `public double spareCapital()` | ...on the books as they stand: equity() less targetEquity(). |
| 5787 | 3 | `public double buybackRoom(double inventory)` | THE MOST IT MAY SPEND BUYING ITS OWN SHARES BACK NOW: what it holds over its target, spareCapital(inventory), so that no purchase takes it under the target - a month's buybacks never exceed the capital over target at ... |
| 5791 | 1 | `public double getSharesBoughtBack()` |  |
| 5792 | 1 | `public double getSharesIssued()` |  |
| 5800 | 1 | `public double dividendsOverYear()` | Dividends over the last twelve months, this one included. |
| 5802 | 1 | `public double buybacksOverYear()` | ...and its own shares bought back. |
| 5805 | 3 | `public double returnOnEquity()` | This month's net income over the equity it opened with, a year: the return a bank is read by. |

### what it lends (lines 5809-5967)

| line | len | member | says |
|---:|---:|---|---|
| 5823 | 5 | `public double lendingGrowthLimit()` | HOW FAST THE BANK LETS A BORROWER'S DEBT GROW THIS MONTH, on the capital it has: no limit at or over its target (and with no branch - a city with no bank is lent to from outside); none under the minimum or failed; in ... |
| 5830 | 25 | `private double growthLimitOn(double equity)` | lendingGrowthLimit()'s curve on this much equity and the book as it stands: equity() for the month's rule, less the month's known losses for the band's share (MC2, bandShare()). |
| 5857 | 7 | `public boolean lendsOnlyToKeepBorrowersGoing()` | True when it lends only what keeps its existing borrowers going: under the minimum, or failed. |
| 5884 | 1 | `public double homeLendingRoom(boolean insured)` | WHAT IT WILL LEND ON HOME MORTGAGES, in principal, on the book as the last refresh left it (HO1; the caller lending several in a month takes what it has lent, getHomeLent(), off it). |
| 5898 | 15 | **type** `public record HomeRoom(double funding, double capital, double growth, double exposure, double leverage)` | The bank's limits on the month's home loans TOGETHER (REV-HO1 2), read once for a month's closings: the funding is one pool both kinds draw on, an insured dollar and an uninsured one alike (fundingLimit() reads the de... |
| 5900 | 6 | `public double left(boolean insured, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | The most a loan of this kind may be, with so much already accepted of each kind. |
| 5907 | 1 | `public double shared()` _(in Bank.HomeRoom)_ | What the two kinds may come to together. |
| 5909 | 3 | `public boolean refuses(boolean insured, double loan, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | Whether a loan is past the room its kind has left: by more than the rounding of the sums accepted before it. |
| 5915 | 8 | `public HomeRoom homeRoom()` | ...as they stand now; none of either kind in resolution, or while it lends only to keep its borrowers going. |
| 5928 | 1 | `public double getHomeLentUnbooked(boolean insured)` | ...the insured, and the uninsured. |
| 5931 | 6 | `public double lendingLimit()` | The growth of the book the capital rule allows this month, in money: infinite when it lends freely. |
| 5939 | 8 | `public String lendingStance()` | ...in words. |

### the save (lines 5968-6182)

| line | len | member | says |
|---:|---:|---|---|
| 5979 | 18 | `public java.util.Map<String, double[]> allowanceToSave()` | The allowance, book by book (0.7.8): each sector's name, and HOUSEHOLD_BOOK for the families, to {the allowance, what it held when the month opened, what the month wrote off, and whether it is in trouble - 1 or 0 for ... |
| 5999 | 29 | `public boolean restoreAllowance(java.util.Map<String, double[]> saved)` | ...and back. |
| 6029 | 5 | `private static double sum(java.util.Map<String, Double> m)` |  |
| 6044 | 15 | `public double[] capitalRecordToSave()` | The record the target and the owners' year are struck from (0.7.8): the months recorded, the worst year, the rings of provisions and of the weighted book, the owners' month count and the rings of dividends and buyback... |
| 6063 | 19 | `public void restoreCapitalRecord(double[] in)` |  |
| 6092 | 34 | `public double[] monthLinesToSave()` | THE MONTH'S STATEMENT LINES (0.7.8), for the save. |
| 6128 | 54 | `public void restoreMonthLines(double[] v)` | ...and back. |

### reading (lines 6183-6209)

| line | len | member | says |
|---:|---:|---|---|
| 6185 | 1 | `public double getCash()` |  |
| 6186 | 1 | `public double getDeposits()` |  |
| 6187 | 1 | `public double getBranches()` |  |
| 6188 | 1 | `public double getSectorBook()` |  |
| 6189 | 1 | `public double getCityBook()` |  |
| 6190 | 1 | `public double getHouseholdBook()` |  |
| 6191 | 1 | `public double getInterestEarned()` |  |
| 6192 | 1 | `public double getWriteOffs()` |  |
| 6193 | 1 | `public double getPayroll()` |  |
| 6194 | 1 | `public double getUpkeep()` |  |
| 6195 | 1 | `public double getLentToHouseholds()` |  |
| 6196 | 1 | `public double getRepaidByHouseholds()` |  |
| 6206 | 3 | `public double getNetIncome()` | The month's profit: interest earned, less the cost of the money, less the loans that died, less the cost of running the place. |

### THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) (lines 6210-6489)

| line | len | member | says |
|---:|---:|---|---|
| 6311 | 1 | `public boolean wantsBranch()` | True when the city should be opening another counter: a city with loans and no bank at all always wants its first, the charter; after that, only while there are customers for another and their fees would cover it - se... |
| 6314 | 46 | `public boolean wantsBranch(double standing)` | ...counting these branches standing - see THE BRANCHES, BY THEIR CUSTOMERS. |
| 6362 | 1 | `public boolean customersForAnother()` | Whether there are customers for another branch: more than CUSTOMERS_PER_BRANCH for every branch standing. |
| 6363 | 3 | `public boolean customersForAnother(double standing)` |  |
| 6374 | 1 | `public boolean feesWouldCoverAnother()` | Whether the month's fees would still cover every branch with one more, at what each carries (revised 0.7.19): the charter's cost and a later branch's for each of the rest - fees >= (branches + 1) x a later branch's co... |
| 6375 | 4 | `public boolean feesWouldCoverAnother(double standing)` |  |
| 6398 | 1 | `public void setNewBranchExtra(java.util.function.DoubleSupplier extra)` | The investors hand in C_new - C for the branch they would open (BusinessInvestment.newBranchExtra()); null for none. |
| 6401 | 1 | `double newBranchExtra()` | C_new - C: what a new branch's own crew costs over a later branch's cached cost; 0 with none handed in. |
| 6404 | 4 | `public double newBranchCost()` | C_new: what the branch opened next would cost a month, a later branch's cost and its own crew's difference; 0 with nothing known to cost. |
| 6409 | 3 | `public double laterBranchCost()` |  |
| 6414 | 1 | `public double feesPerBranch()` | What one branch takes in fees this month: the month's account fees over the branches standing. |
| 6417 | 1 | `public double feesPerBranchWithAnother()` | ...and another branch would, with it standing: the fees over one more. |
| 6418 | 1 | `public double feesPerBranchWithAnother(double standing)` |  |
| 6421 | 3 | `double feesForNewBranches(long standing, long added)` | The share of the actual account-fee pool a lot of new branches would have to cover its operation. |
| 6426 | 1 | `public double customersPerBranch()` | The customers one branch serves this month: the customers over the branches standing. |
| 6435 | 5 | `public double branchesTheFeesCover()` | The most branches the month's fees cover at what each cost last month: the charter at its cost, the rest at a later branch's (revised 0.7.19) - n of them cost n later branches less the charter's exempt operating cost ... |
| 6446 | 1 | `public int branchesToClose()` | How many branches close this month (0.7.19): every one past what the month's fees cover, at once, and never the first. |
| 6449 | 4 | `public int branchesToClose(double standing)` | ...counting these branches standing. |
| 6458 | 1 | `public String branchHoldReason()` | Why no branch is opening, in the investment advisor's words (0.7.19), or null when one would. |
| 6459 | 4 | `public String branchHoldReason(double standing)` |  |
| 6464 | 15 | `MoneyText branchHoldText(double standing)` |  |
| 6481 | 1 | `public String branchOpenReason(double standing)` | ...and the case for one that would: its customers and its fees against its cost. |
| 6483 | 6 | `MoneyText branchOpenText(double standing)` |  |

### a branch whose fees do not cover it is closed (0.7.19) (lines 6490-6978)

| line | len | member | says |
|---:|---:|---|---|
| 6510 | 1 | `public boolean closesBranch()` | Whether any branch closes this month: see branchesToClose(). |
| 6511 | 1 | `public boolean closesBranch(double standing)` |  |
| 6514 | 1 | `public int getUncoveredMonths()` | Closed months in a row the fees have not covered the branches past the first. |
| 6528 | 8 | `public double capacityWith(double branchCount)` | Capacity this bank would have with a given number of branches. |
| 6549 | 10 | `public double headroom()` | How much more it could lend before it counts itself full (EASY_STRAIN): what the carry trade may take - and, since 0.7.8, no more than keeps the bank at its own capital target. |
| 6593 | 1 | `public double projectHeadroom()` | Growth commitments fit the target even above it (BF1). |
| 6596 | 1 | `public double settledProjectHeadroom()` | ...once the month's loan book has settled and its losses are on it: headroom() at or over the target, the band's share under it (MC2). |
| 6598 | 9 | `private double growthHeadroom(double loss)` |  |
| 6609 | 1 | `public double leverageHeadroom()` | Insured growth consumes exposure, with no risk weight or assumed business-loan mix: the room to the leverage target over it, the band's share under it (MC2, projectHeadroom()). |
| 6612 | 1 | `public double projectLeverageHeadroom()` | The same leverage room before the month's known losses have reached the loan book. |
| 6614 | 7 | `private double insuredHeadroom(double loss)` |  |
| 6633 | 6 | `private double bandShare(double equityLeft, double toMinimum)` | THE BAND'S SHARE IN MONEY (MC2): the growth limit's share of the book the binding measure counts, as lendingLimit() takes it, on this much equity - RATIONED_GROWTH x x/(1-x) of the exposure while the leverage ratio bi... |
| 6640 | 7 | `private double unsettledCreditLoss()` |  |
| 6648 | 1 | `public void setCash(double value)` |  |
| 6650 | 100 | `public void reset()` |  |
| 6770 | 197 | `public void redenominate(double scale)` | Every figure on the bank's balance sheet, in the new unit. |
| 6970 | 1 | `void seedMoneyTolerance(double unit)` | Restores the currency scale used by arithmetic tolerances. |
| 6973 | 5 | `public void seedConstants(double unit)` | Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit over the expected price level they are struck at, every month (Game.restrikeMoneyConstants()). |

### WHAT THE BANK TAB READS (0.7.9) (lines 6979-7010)

### the interest, by who paid it (lines 7011-7047)

| line | len | member | says |
|---:|---:|---|---|
| 7029 | 9 | `public void takeInterest(double fromCity, double fromBusinesses)` | The businesses' interest and the city's coupons, settled together: the same cash and income as takeInterest() on their sum, to the bit, and each kept by who paid it. |
| 7040 | 1 | `public double getInterestFromBusinesses()` | What the businesses paid it in interest this month. |
| 7042 | 1 | `public double getInterestFromCity()` | ...the city, in coupons on the paper the bank holds. |
| 7044 | 1 | `public double getInterestFromHouseholds()` | ...the families, on their credit lines. |
| 7046 | 1 | `public double getDiscountAccreted()` | ...and the discount on the city's paper it earned this month, which no cash carries. |

### what moved it between two presses (lines 7048-7084)

| line | len | member | says |
|---:|---:|---|---|
| 7057 | 1 | `public double getTreasuryBuybackGain()` |  |
| 7066 | 1 | `public double getAllowanceOpened()` |  |
| 7074 | 1 | `public double getBailoutsLifetime()` |  |
| 7083 | 1 | `public boolean isMonthKnown()` |  |

### its year of statements (lines 7085-7307)

| line | len | member | says |
|---:|---:|---|---|
| 7097 | 14 | **type** `public enum Line` | The lines of a month's statement the Bank tab sets beside last month's and adds up over a year, every one money: the interest and who paid it; what savers and the window were paid; fees and their three kinds; provisio... |
| 7113 | 1 | `public double revenue()` | What it earned before provisions and costs: net interest, fees, the desk and the city's paper - what its costs are read against. |
| 7124 | 1 | `public double getRetained()` | What it kept of the month's profit once its owners were paid: net income less the dividend and its own shares bought back. |
| 7127 | 43 | `public double thisMonth(Line line)` | A line as this month stands. |
| 7180 | 5 | `private void fileStatement()` |  |
| 7187 | 1 | `public boolean knowsLastMonth()` | True when last month is on file: a month was played before this one, or a save carried it. |
| 7190 | 4 | `public double lastMonth(Line line)` | A line as last month ended, everything booked after its close included. |
| 7196 | 1 | `public int monthsInYear()` | How many months the year's figures cover: this one and those on file, YEAR_MONTHS at most. |
| 7199 | 8 | `public double overYear(Line line)` | A line added up over monthsInYear(), this month included - for the flows; the two stocks want averageOverYear(). |
| 7209 | 1 | `public double averageOverYear(Line line)` | ...and averaged over them: a month's worth. |
| 7216 | 4 | `public double returnOnEquityOverYear()` | What it earned over the year, at a yearly rate, on the equity it held on average: the return a bank is read by, and steadier than a month's (returnOnEquity()). |
| 7226 | 4 | `public double provisionRateOverYear()` | Provisions over the year, at a yearly rate, as a share of the book it held on average: its credit losses as a bank reports them - a sound book's is BASE_LOSS_RATE. |
| 7237 | 4 | `public double netInterestMarginOverYear()` | Net interest income over the year, at a yearly rate, on the assets that earned it interest on average (averageEarningAssetsOverYear()): its net interest margin, steadier than a month's (netInterestMargin()). |
| 7251 | 8 | `public double averageEarningAssetsOverYear()` | Its earning assets (earningAssets()) averaged over the months the year's flows cover (monthsInYear()): this month's, and those of the sheets filed at the close of the months before it, read from the year of balance sh... |
| 7261 | 6 | `private static double earningLines(double[] filedSheet)` | The eight lines of one filed sheet that earn interest, added: what earningAssets() was when it was filed. |
| 7273 | 4 | `public double costShareOverYear()` | Its staff and branches over the year as a share of what it earned before them (revenue()): the efficiency ratio, about 50-60% at a real bank. |
| 7279 | 10 | `public double[] statementYearToSave()` | The year of statements, for the save: how many are filed, how many lines each, then the ring's months in slot order. |
| 7296 | 11 | `public void restoreStatementYear(double[] in)` | ...and back. |

### its balance sheet (0.7.13) (lines 7308-7402)

| line | len | member | says |
|---:|---:|---|---|
| 7323 | 12 | **type** `public enum Sheet` | THE LINES OF ITS BALANCE SHEET, as the model books it (THE THREE STATEMENTS): what totalAssets() and totalLiabilities() sum, line by line, the allowance negative, and equity() the residual; then the two deposits it co... |
| 7361 | 30 | `public double sheet(Sheet line)` | A line of its balance sheet as it stands: its reserves at the central bank (the cash it is not borrowing; its placements abroad came home to the central bank in 0.7.0); what the businesses owe it outside the insured m... |
| 7398 | 1 | `public double sheetResidual()` | What its lines leave unexplained: the asset lines, less the liability lines, less equity. |
| 7401 | 1 | `public double yearAgoResidual()` | ...and the same of the sheet a year ago; nothing when none is on file. |

### when the lines do not add up (BI1, 2026-11-20) (lines 7403-7527)

| line | len | member | says |
|---:|---:|---|---|
| 7415 | 3 | `public static boolean addsUp(double residual, double size)` | Whether a residual is within what MoneyAudit.tolerance() allows a book of this size; a residual or a size that is not a finite number is not, so the page says so rather than hiding it. |
| 7420 | 1 | `public double sheetSize()` | The size of the sheet the lines are read against: every line's magnitude, each carrying its own rounding into the sum (the allowance is negative on the page). |
| 7423 | 1 | `public double yearAgoSheetSize()` | ...the sheet a year ago; nothing when none is on file. |
| 7426 | 1 | `public boolean sheetAddsUp()` | True when its lines add up within MoneyAudit.tolerance() of the sheet's size: the page's "Its lines do not add up" is its opposite. |
| 7429 | 1 | `public boolean yearAgoSheetAddsUp()` | ...and the sheet a year ago; true when none is on file, which the page has nothing to say of. |
| 7431 | 6 | `private static double sizeOf(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7439 | 1 | `public double liabilitiesAndEquity()` | The other side of the sheet: its liabilities and its equity together. |
| 7442 | 1 | `public double yearAgoLiabilitiesAndEquity()` | ...and a year ago; nothing when none is on file. |
| 7444 | 6 | `private static double residual(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7461 | 10 | `private void fileSheet()` |  |
| 7473 | 1 | `public boolean knowsYearAgo()` | True when the sheet a year before this one is on file: a year played in this build, or a save that carried one. |
| 7476 | 3 | `public double yearAgo(Sheet line)` | A line of the sheet a year before this one; nothing when none is on file. |
| 7481 | 3 | `public double yearAgoLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owed it a year ago, outside its insured mortgages and interim financing. |
| 7486 | 4 | `public double yearAgoInterimToSector(int sector)` | ...and its interim financing then. |
| 7492 | 11 | `public double[] sheetYearToSave()` | The year of sheets, for the save: how many are filed, the lines and the sectors each holds, then the ring's months in slot order. |
| 7510 | 17 | `public void restoreSheetYear(double[] in)` | ...and back. |

### its rates, in a ladder (lines 7528-7580)

| line | len | member | says |
|---:|---:|---|---|
| 7544 | 22 | **type** `public record Ladder(double policy, double savers, double saversChose, double saversShare, double fundingPo...` | THE LADDER OF ITS RATES at one policy rate, read at one moment: the policy rate; what savers were paid, the rate the bank chose, the share of the policy rate its funding asks it to pass on and the funding position tha... |
| 7550 | 1 | `public double saversOverPolicy()` _(in Bank.Ladder)_ | Savers' rate less the policy rate: under it by the bank's margin on a deposit. |
| 7552 | 1 | `public double transferOverPolicy()` _(in Bank.Ladder)_ | The funds-transfer price over the policy rate: the window's penalty on its share, and the term premium. |
| 7554 | 1 | `public double primeOverTransfer()` _(in Bank.Ladder)_ | Prime over the funds-transfer price: the running costs, the expected loss and the capital charge. |
| 7556 | 1 | `public double parts()` _(in Bank.Ladder)_ | The four parts added up in prime's own order - which is prime. |
| 7558 | 1 | `public double overPrime(double rate)` _(in Bank.Ladder)_ | A borrower's rate over prime: the step each borrower's rung is labelled with - its own risk, or for the carry trade the costs it does not carry. |
| 7560 | 1 | `public double mortgageTransferOverPolicy()` _(in Bank.Ladder)_ | An insured mortgage's money over the policy rate: the window's penalty on its share, and the ten-year term premium. |
| 7562 | 1 | `public double mortgageOverTransfer()` _(in Bank.Ladder)_ | An insured mortgage's rate over its money: running the bank, and the capital its leverage requirement ties up (round 2). |
| 7564 | 1 | `public double mortgageRunning()` _(in Bank.Ladder)_ | ...the first of those two: what running the bank adds to an insured mortgage (0.7.33; the Bank tab worked it out until then), so its money, this and mortgageCapital add up to mortgage. |
| 7568 | 12 | `public Ladder ladder(double policyAnnual)` | The ladder at this policy rate. |

### in words (lines 7581-7661)

| line | len | member | says |
|---:|---:|---|---|
| 7595 | 33 | `public String status()` | THE BANK'S STATE IN ONE SENTENCE, with the figure that decides it: the first thing the Bank tab says. |
| 7630 | 7 | `private String groupLimitWords()` | BusinessDebtManager.capitalRoom and HouseholdBalance.setCapitalRule, separate from the bank's project limit. |
| 7639 | 22 | `public String targetReason()` | Why its capital target is what it is, in words: the cap, its worst year, or the standard buffer and why. |

### what its book weighs (lines 7662-7704)

| line | len | member | says |
|---:|---:|---|---|
| 7665 | 1 | **type** `public enum Book` | The eight things on its books that capacity weighs: the four it lends on, the insured mortgages inside the businesses' (0.7.11), the desk's shares, and since 0.7.12 the businesses' bonds it holds and the weight the bo... |
| 7673 | 1 | **type** `public record WeightRow(Book book, double face, double term, double risk, double weighted)` | One row of what the book weighs: its face; the share of it its remaining term counts for (maturityWeight(), on average over its loans - 1 where nothing runs off); its risk weight; and what it weighs, face x term x risk. |
| 7682 | 17 | `public java.util.List<WeightRow> weightTable()` | Every row, the desk's shares included: the weighted column foots to getWeightedBook(). |
| 7700 | 4 | `private static WeightRow weightRow(Book book, double face, double risk, double weighted)` |  |

### its funding (lines 7705-7736)

| line | len | member | says |
|---:|---:|---|---|
| 7708 | 1 | `public double getHouseholdDeposits()` | What the families have banked with it. |
| 7710 | 1 | `public double getSectorDeposits()` | ...and what the businesses hold in credit. |
| 7722 | 5 | `public void restoreDeposits(double household, double sector)` | The deposit book as the month last set it, put back by the load path (FW2, 2026-10-24; F-S1-1). |
| 7729 | 1 | `public double getPaidInPerBranch()` | What its owners put up when a branch opens, in today's money: PAID_IN_PER_BRANCH, reformed, and struck at the expected price level since 0.7.42 (seedConstants()). |
| 7732 | 1 | `public double localDeposits()` | The city's own savings with it: everything banked, less the world's - all of it gathered since 0.7.19 (depositsGathered()). |
| 7735 | 1 | `public double fundingLimit()` | What its funding would carry: what it gathered, lent LEVERAGE times over - the second of capacity()'s two limits. |

### another branch (lines 7737-7750)

| line | len | member | says |
|---:|---:|---|---|
| 7740 | 1 | `public double capacityAnotherBranchWouldAdd()` | The capacity one more branch would add: the capital it would open with, since 0.7.19 - it brings no deposits the bank does not already reach. |
| 7743 | 1 | `public double runningCostPerBranch()` | What a branch cost to run last month on average: the payroll, the repairs and (since 0.7.19) the operating cost the branches past the charter paid, over the branches standing. |
| 7746 | 4 | `public double feeCover()` | This month's fees against this month's running costs, over every branch: what each branch past the first is held to (0.7.19). |

### how its equity moved (lines 7751-7819)

| line | len | member | says |
|---:|---:|---|---|
| 7771 | 34 | **type** `public record EquityMovement(double opening, double kept, double fromShareholders, double fromCity, double ...` | HOW ITS EQUITY MOVED since the month opened, every cause named: what it kept (net income); capital put in by its shareholders at home and abroad, and by the city in a rescue; the founding settlement, the month the cit... |
| 7777 | 6 | `public double residual()` _(in Bank.EquityMovement)_ | What none of the causes explains. |
| 7785 | 8 | `public double scale()` _(in Bank.EquityMovement)_ | The size of the figures residual() is made of, each as a magnitude: what MoneyAudit.tolerance() reads it against (0.7.54). |
| 7803 | 1 | `public boolean addsUp()` _(in Bank.EquityMovement)_ | True when the causes explain the month's change in equity within MoneyAudit.tolerance() of scale() - the rule of the sheet and its split (addsUp(), BI1) - and the page's "Something moved its equity without telling it"... |
| 7812 | 7 | `public EquityMovement equityMovement()` | The month's movement, as it stands. |

### its equity, in two parts (lines 7820-7938)

| line | len | member | says |
|---:|---:|---|---|
| 7868 | 1 | `public boolean knowsEquitySplit()` | True when this bank has kept its equity in two parts since it was founded; false on a save from before 0.7.13's round 2. |
| 7877 | 4 | `public double paidInThisMonth()` | What its owners and the city put in this month: its offerings at home and abroad, new shares, less shares bought back, and the city's capital in a resolution - and since 0.7.14, less the old owners' paid-in written of... |
| 7894 | 6 | `public double retainedThisMonth()` | ...and everything else that moved its equity this month: its net income, less its dividend, the founding settlement, what its creditors absorbed (before 0.7.14), the treasury's buybacks, an older save's allowance - an... |
| 7902 | 1 | `public double paidInCapital()` | Its paid-in capital as it stands. |
| 7905 | 1 | `public double retainedEarnings()` | Its retained earnings as they stand - the Balance sheet page's, not getRetained()'s month's payout. |
| 7908 | 3 | `public double equitySplitResidual()` | What the parts leave unexplained against equity() - paid in, retained and, since 0.7.14, the city's preferred: nothing when every cause is routed, and nothing when !knowsEquitySplit(). |
| 7913 | 3 | `public double equitySplitSize()` | The size of what the split is read against: the magnitudes of its three parts and of equity, each carrying its own rounding into the sum; nothing when !knowsEquitySplit(). |
| 7918 | 1 | `public boolean equitySplitAddsUp()` | True when the parts add up to equity within MoneyAudit.tolerance() of the split's size (see sheetAddsUp()); true when !knowsEquitySplit(), which the page has nothing to say of. |
| 7921 | 1 | `public double paidInOpening()` | Its paid-in capital at the top of the month, for the save; nothing when !knowsEquitySplit(). |
| 7924 | 1 | `public double retainedOpening()` | ...and its retained earnings. |
| 7931 | 6 | `public void restoreEquitySplit(Double paidIn, Double retained)` | The load path: the two counters at the top of the saved month, after the month's lines are restored (restoreMonthLines()). |

