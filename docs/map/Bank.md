# Bank.java - 7,836 lines · 573 methods · 85 constants · model

`ham/citybuildersim/Bank.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Uses:** [BankRules](BankRules.md) (16), [BusinessDebtManager](BusinessDebtManager.md) (13), [DebtManager](DebtManager.md) (9), [Sectors](Sectors.md) (7), [LoanPackage](LoanPackage.md) (7), [CreditRules](CreditRules.md) (4), [Currency](Currency.md) (4), [LargeExposures](LargeExposures.md) (3), [PriceLevel](PriceLevel.md) (3), [Mortgage](Mortgage.md) (3), [PayTier](PayTier.md) (3), [Ladder](Ladder.md) (3), [CentralBank](CentralBank.md) (2), [Equity](Equity.md) (1), [HomeLoan](HomeLoan.md) (1), [TreasuryFund](TreasuryFund.md) (1), [Debt](Debt.md) (1), [MoneyAudit](MoneyAudit.md) (1)

**Used by (107):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankPanel](BankPanel.md), [BankRules](BankRules.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankSheetFlow](BankSheetFlow.md), [BankStanceCheck](BankStanceCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BusinessDebtManager](BusinessDebtManager.md), [BusinessInvestment](BusinessInvestment.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CentralBankCheck](CentralBankCheck.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CreditRules](CreditRules.md), [Danger](Danger.md), [DataSave](DataSave.md), [DebtManager](DebtManager.md), [DebtStatistics](DebtStatistics.md), [DenominationCheck](DenominationCheck.md), [EquityCheck](EquityCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FinancesScreen](FinancesScreen.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [FormatsCheck](FormatsCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [Household](Household.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [Inbox](Inbox.md), [InterestAbroadCheck](InterestAbroadCheck.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LargeExposureCheck](LargeExposureCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [MarketCheck](MarketCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Mortgage](Mortgage.md), [MortgageCheck](MortgageCheck.md), [Motoring](Motoring.md), [NewUnitCheck](NewUnitCheck.md), [OutsideCheck](OutsideCheck.md), [PackageCheck](PackageCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [QuarryingCheck](QuarryingCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorStatements](SectorStatements.md), [ShortSellingCheck](ShortSellingCheck.md), [SummaryScreen](SummaryScreen.md), [TimeSkipReport](TimeSkipReport.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 92 | · the dials |
| 211 | · what a dollar of book WEIGHS |
| 307 | · the position |
| 362 | · the month's working |
| 421 | · the month |
| 633 | THE CORPORATE BONDS IT HOLDS (0.7.12) |
| 724 | · loans sold (LP1) |
| 775 | · carry |
| 835 | WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) |
| 928 | · the four parts |
| 1082 | THE BANK PRICES CONCENTRATION (0.7.12) |
| 1467 | · what the four parts remember |
| 1713 | · the arithmetic |
| 1743 | THE TRADING DESK |
| 1821 | · the desk held to its capital (0.7.8) |
| 2465 | THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED |
| 3168 | · the flows |
| 3310 | THE CITY'S PAPER CHANGES HANDS (0.7.1) |
| 3695 | FEES (0.7.7) |
| 3770 | THE FUNDING SIDE |
| 4197 | · · SPLIT THREE WAYS, NOT TWO, AND IT USED TO LOSE MONEY. |
| 4246 | WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. |
| 4396 | THE THREE STATEMENTS |
| 4508 | · tax |
| 4633 | · LAST MONTH, KEPT ON PURPOSE |
| 4786 | THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) |
| 4865 | · the allowance |
| 5144 | · what it holds |
| 5286 | · the leverage ratio (0.7.11, round 2) |
| 5370 | · what it does with profit |
| 5409 | · the capital plan (BKH1) |
| 5574 | · its own shares |
| 5740 | · what it lends |
| 5899 | · the save |
| 6114 | · reading |
| 6141 | THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) |
| 6409 | · a branch whose fees do not cover it is closed (0.7.19) |
| 6886 | WHAT THE BANK TAB READS (0.7.9) |
| 6918 | · the interest, by who paid it |
| 6955 | · what moved it between two presses |
| 6992 | · its year of statements |
| 7215 | · its balance sheet (0.7.13) |
| 7310 | · when the lines do not add up (BI1, 2026-11-20) |
| 7435 | · its rates, in a ladder |
| 7488 | · in words |
| 7560 | · what its book weighs |
| 7603 | · its funding |
| 7635 | · another branch |
| 7649 | · how its equity moved |
| 7718 | · its equity, in two parts |

## Enum constants

| line | constant | says |
|---:|---|---|
| 5379 | `Bank.Payout.NO_BANK` |  |
| 5379 | `Bank.Payout.FAILED` |  |
| 5379 | `Bank.Payout.UNDER_MINIMUM` |  |
| 5379 | `Bank.Payout.REBUILDING` |  |
| 5379 | `Bank.Payout.PAYING` |  |
| 5379 | `Bank.Payout.RETURNING` |  |
| 7005 | `Bank.Line.INTEREST` |  |
| 7005 | `Bank.Line.FROM_BUSINESSES` |  |
| 7005 | `Bank.Line.FROM_HOUSEHOLDS` |  |
| 7005 | `Bank.Line.FROM_CITY` |  |
| 7005 | `Bank.Line.FROM_CARRY` |  |
| 7005 | `Bank.Line.FROM_RESERVES` |  |
| 7005 | `Bank.Line.DISCOUNT` |  |
| 7006 | `Bank.Line.SAVERS` |  |
| 7006 | `Bank.Line.WINDOW` |  |
| 7006 | `Bank.Line.NET_INTEREST` |  |
| 7007 | `Bank.Line.FEES` |  |
| 7007 | `Bank.Line.ACCOUNT_FEES` |  |
| 7007 | `Bank.Line.LOAN_FEES_PAID` |  |
| 7007 | `Bank.Line.LOAN_FEES_OWED` |  |
| 7008 | `Bank.Line.PROVISIONS` |  |
| 7008 | `Bank.Line.WRITE_OFFS` |  |
| 7008 | `Bank.Line.TRADING` |  |
| 7008 | `Bank.Line.PAPER_GAINS` |  |
| 7008 | `Bank.Line.REVENUE` |  |
| 7009 | `Bank.Line.COSTS` |  |
| 7009 | `Bank.Line.PAYROLL` |  |
| 7009 | `Bank.Line.UPKEEP` |  |
| 7009 | `Bank.Line.PRE_TAX` |  |
| 7009 | `Bank.Line.TAX` |  |
| 7009 | `Bank.Line.NET` |  |
| 7010 | `Bank.Line.DIVIDENDS` |  |
| 7010 | `Bank.Line.BUYBACKS` |  |
| 7010 | `Bank.Line.ISSUED` |  |
| 7010 | `Bank.Line.RETAINED` |  |
| 7011 | `Bank.Line.BOOK` |  |
| 7011 | `Bank.Line.EQUITY` |  |
| 7013 | `Bank.Line.FROM_BONDS` | 0.7.12's: the coupons on its bonds, its underwriting fees and its gains on bonds. |
| 7013 | `Bank.Line.UNDERWRITING` |  |
| 7013 | `Bank.Line.BOND_GAINS` |  |
| 7014 | `Bank.Line.WHOLESALE_ABROAD` |  |
| 7016 | `Bank.Line.PACKAGE_GAINS` | LP1's: the gain on loans sold, the servicing it keeps of them, the interest it passes on and the losses their buyers bore. |
| 7016 | `Bank.Line.SERVICING` |  |
| 7016 | `Bank.Line.PASSED_INTEREST` |  |
| 7016 | `Bank.Line.PASSED_LOSSES` |  |
| 7231 | `Bank.Sheet.RESERVES` |  |
| 7231 | `Bank.Sheet.BUSINESS_LOANS` |  |
| 7231 | `Bank.Sheet.INTERIM` |  |
| 7231 | `Bank.Sheet.MORTGAGES` |  |
| 7231 | `Bank.Sheet.FAMILIES` |  |
| 7231 | `Bank.Sheet.CARRY` |  |
| 7231 | `Bank.Sheet.CITY_PAPER` |  |
| 7231 | `Bank.Sheet.BONDS` |  |
| 7231 | `Bank.Sheet.ALLOWANCE` |  |
| 7231 | `Bank.Sheet.DESK` |  |
| 7232 | `Bank.Sheet.ASSETS` |  |
| 7233 | `Bank.Sheet.DEPOSIT_FUNDING` |  |
| 7233 | `Bank.Sheet.WINDOW` |  |
| 7233 | `Bank.Sheet.FOREIGN_DEPOSITS` |  |
| 7233 | `Bank.Sheet.DESK_SHORT` |  |
| 7233 | `Bank.Sheet.UNEARNED_DISCOUNT` |  |
| 7234 | `Bank.Sheet.LIABILITIES` |  |
| 7235 | `Bank.Sheet.EQUITY` |  |
| 7236 | `Bank.Sheet.HOUSEHOLD_DEPOSITS` |  |
| 7236 | `Bank.Sheet.SECTOR_DEPOSITS` |  |
| 7237 | `Bank.Sheet.PAID_IN` |  |
| 7237 | `Bank.Sheet.RETAINED` |  |
| 7239 | `Bank.Sheet.PREFERRED` | The city's preferred at par (0.7.14): equity's third part, beside paid in and retained. |
| 7240 | `Bank.Sheet.WHOLESALE_ABROAD` |  |
| 7240 | `Bank.Sheet.WINDOW_INTEREST_DUE` |  |
| 7563 | `Bank.Book.BUSINESSES` |  |
| 7563 | `Bank.Book.CITY` |  |
| 7563 | `Bank.Book.FAMILIES` |  |
| 7563 | `Bank.Book.CARRY` |  |
| 7563 | `Bank.Book.DESK` |  |
| 7563 | `Bank.Book.MORTGAGES` |  |
| 7563 | `Bank.Book.BONDS` |  |
| 7563 | `Bank.Book.CONCENTRATION` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 101 | `Bank.LEVERAGE` | `6` | How many times its deposits the bank will lend. |
| 130 | `Bank.CAPITAL_RATIO` | `.08` | Equity a bank must hold against its risk-weighted book. |
| 160 | `Bank.LEVERAGE_RATIO_MIN` | `.03` | Equity a bank must hold against everything it has lent, whatever that weighs: 3%, Basel III's leverage ratio (0.7.11, round 2). |
| 206 | `Bank.PAID_IN_PER_BRANCH` | `32_000 * PriceLevel.FACTOR` | What the shareholders put up when a branch opens. |
| 234 | `Bank.RISK_CITY` | `.20` | The city cannot default on its own paper. |
| 237 | `Bank.RISK_BUSINESS` | `1.00` | A business can be restructured, and in this game regularly is. |
| 240 | `Bank.RISK_HOUSEHOLD` | `1.00` | ...and a family can be discharged. |
| 256 | `Bank.RISK_CARRY` | `1.00` | A foreign carry borrower, against the risk weights above. |
| 273 | `Bank.RISK_INSURED_MORTGAGE` | `0.0` | An insured mortgage (0.7.11): 0%. |
| 276 | `Bank.RISK_UNINSURED_MORTGAGE` | `0.35` | An uninsured home mortgage (HO1): 35%, OSFI's Capital Adequacy Requirements (2027) chapter 4, Table 10, the weight of a residential mortgage in the 70-80% loan-to-value band that a buyer putting 20% down starts in. |
| 279 | `Bank.SHORTEST_WEIGHT` | `.40` | What a loan repaying tomorrow weighs against one repaying never. |
| 282 | `Bank.LONG_TERM_MONTHS` | `60` | Months of remaining term at which a loan weighs its full amount. |
| 297 | `Bank.EASY_STRAIN` | `.80` | How much of its capacity the bank lends before it counts itself full: the carry trade is lent only the room below it. |
| 901 | `Bank.BASE_LOSS_RATE` | `.004` | What a sound loan is expected to lose a year through the cycle, as a share of the book: 0.4%, about what Canada's big banks provision for credit losses in a normal year (RBC, 2025). |
| 904 | `Bank.HOME_LOSS_RATE` | `.001` | What an uninsured home mortgage is expected to lose a year (HO1): a probability of default near 0.5% times a loss given default near 20%, so 0.1%, where an insured loan's loss is the insurer's. |
| 907 | `Bank.LOSS_WATCH` | `2` | How many times BASE_LOSS_RATE a year of provisions runs at before the Bank tab's CREDIT LOSSES is a warning: twice what a sound book loses (0.7.33; the screen's own literal until then). |
| 910 | `Bank.COST_WINDOW_MONTHS` | `12` | Months of payroll and upkeep the running costs are measured over: a year, so one month's building bill is not a price. |
| 913 | `Bank.PRIME_TERM_MONTHS` | `BusinessDebtManager.LOAN_TERM_MONTHS` | The term prime is struck at: a business loan's, BusinessDebtManager.LOAN_TERM_MONTHS, which takes the short end's term premium. |
| 926 | `Bank.MIN_MARGIN` | `.01` | The least a lender takes for writing the loan at all. |
| 1153 | `Bank.IRB_CONFIDENCE` | `.999` | The confidence the IRB capital is struck at: 99.9% of years, BCBS (2006) paragraph 272. |
| 1156 | `Bank.IRB_CORRELATION_HIGH` | `.24` | The IRB corporate correlation for the soundest firms: 24%, BCBS (2006) paragraph 272. |
| 1159 | `Bank.IRB_CORRELATION_LOW` | `.12` | ...and for the riskiest: 12%, the same paragraph. |
| 1162 | `Bank.IRB_CORRELATION_DECAY` | `50` | How fast the correlation falls from the one to the other as the default rate rises: the 50 in exp(-50 x PD), the same paragraph. |
| 1165 | `Bank.IRB_MATURITY_YEARS` | `2.5` | The effective maturity of a corporate exposure under the foundation IRB approach: 2.5 years, BCBS (2006) paragraph 318 - where the maturity adjustment reads 1 / (1 - 1.5 b). |
| 1168 | `Bank.IRB_MATURITY_A` | `.11852` | The maturity adjustment's slope, b(PD) = (0.11852 - 0.05478 ln PD)^2: its constant, BCBS (2006) paragraph 272. |
| 1171 | `Bank.IRB_MATURITY_B` | `.05478` | ...and its log coefficient, the same paragraph. |
| 1186 | `Bank.SECTOR_CORRELATION_MULTIPLIER` | `1.25` | HOW MUCH MORE CORRELATED THE FIRMS OF ONE INDUSTRY ARE than the IRB's corporate correlation, which is struck for a book spread across every industry: 1.25, the asset value correlation multiplier Basel III applies to e... |
| 1214 | `Bank.IRB_QUANTILE` | `inverseNormal(IRB_CONFIDENCE)` | The standard normal quantile at IRB_CONFIDENCE, G(0.999) in the IRB formula: struck once. |
| 1374 | `Bank.CARD_NEUTRAL_RATE` | `.2135` | Bank of Canada card APR at a neutral policy rate (S2, spec-credit-housing); source, transformations and free-at-source notice: tools/world/ATTRIBUTION.txt, Credit-card rate (CRL2). |
| 1376 | `Bank.CARD_SPREAD` | `CARD_NEUTRAL_RATE - DebtManager.NEUTRAL_RATE - BASE_LOSS_RATE -(CAPITAL_RATIO...` | Spread over a sound bank's neutral household line, before borrower risk. |
| 1379 | `Bank.CARD_RATE_CAP` | `.35` | Canada's criminal APR ceiling, effective January 2025 (S29). |
| 1381 | `Bank.CARD_MINIMUM` | `.03` | Issuers' common Canadian minimum (FCAC, S5). |
| 1383 | `Bank.CARD_MIN_PRINCIPAL` | `.01` | Principal paid alongside the interest when that exceeds the percentage minimum. |
| 1385 | `Bank.CARD_SHOCK_CHANCE` | `1.0 / 6` | Estimated unexpected expenses: two in a year. |
| 1387 | `Bank.CARD_SHOCK_MONTHS` | `.75` | Estimated unexpected bill in months of take-home. |
| 1389 | `Bank.CARD_PAYDOWN` | `.12` | Estimated spare income used for additional repayment. |
| 1391 | `Bank.CARD_CURE` | `.15` | Estimated share of late balances catching up each month. |
| 1393 | `Bank.CARD_CHARGE_OFF_MONTHS` | `12 * 2.85 / 3.82` | Stock/hazard equivalent of Fed 3.82% charge-offs / 2.85% delinquency (S3). |
| 1395 | `Bank.CARD_BOTTOM_ACCESS` | `.60` | Estimated lender acceptance in the bottom tier. |
| 1397 | `Bank.CARD_OTHER_ACCESS` | `.95` | Estimated lender acceptance above the bottom tier. |
| 1759 | `Bank.RISK_EQUITY` | `1.50` | What a dollar of shares on the desk weighs against capital. |
| 2119 | `Bank.RESOLUTION_EXIT_BUFFER` | `1.5` | How far above the required ratio a rescued bank comes out. |
| 2324 | `Bank.DOMESTIC_CAPITAL_SCALE` | `400_000 * PriceLevel.FACTOR` | Deposits at which half of new bank capital is found at home. |
| 2539 | `Bank.PREFERRED_MIN_SHARE` | `.01` | The least preferred the bank asks for, of its risk-weighted assets: 1%, TARP's "not less than 1% of its risk-weighted assets". |
| 2542 | `Bank.PREFERRED_MAX_SHARE` | `.03` | ...and the most: 3%, TARP's "not more than ... |
| 2545 | `Bank.PREFERRED_RATE` | `.05` | The preferred's dividend, a year, until its fifth anniversary: 5%, TARP's "cumulative dividends at a rate of 5% per annum until the fifth anniversary". |
| 2548 | `Bank.PREFERRED_STEP_RATE` | `.09` | ...and after it: 9%, TARP's "thereafter at a rate of 9% per annum". |
| 2551 | `Bank.PREFERRED_STEP_MONTHS` | `60` | The months to the step: the fifth anniversary. |
| 2554 | `Bank.PREFERRED_CONSENT_MONTHS` | `36` | The months the city's consent binds - no buyback, no rise in the common dividend a share: three years, TARP's "until the third anniversary". |
| 2557 | `Bank.PREFERRED_REDEEM_MONTHS` | `36` | When a block is redeemed whole: its third anniversary, the first TARP's term sheet allows it from anything but new common ("may not be redeemed for a period of three years ... |
| 2560 | `Bank.WARRANT_SHARE` | `.15` | The warrants' reach, of the preferred's amount: 15%, TARP's "aggregate market price equal to 15% of the Senior Preferred amount". |
| 2563 | `Bank.WARRANT_TERM_MONTHS` | `120` | The warrants' term, in months: ten years, TARP's. |
| 2571 | `Bank.WARRANT_MAX_SHARE` | `.20` | The most of the bank's shares in issue the city's warrants may reach, every block together (FWR1): a fifth, the line past which the exchanges ask the shareholders to approve an issue below market (NYSE Listed Company ... |
| 3724 | `Bank.ACCOUNT_FEE` | `.012 * PriceLevel.FACTOR` | A month's account fee on every housed household, in founding thousands: $12, the middle of what an everyday chequing account costs a month at Canada's big banks ($10-15, 2025). |
| 3727 | `Bank.LOAN_FEE` | `.01` | The fee on new lending, a share of the principal: one per cent, a typical arrangement fee on a commercial loan. |
| 3882 | `Bank.BUSINESS_COLLATERAL_HAIRCUT` | `.30` | Secured business/mortgage loan haircut: BoC SLF secured business loans; ELA mortgages (CBK3 notes). |
| 3884 | `Bank.HOUSEHOLD_COLLATERAL_HAIRCUT` | `.85` | Unsecured household loan haircut: BoC SLF's unsecured consumer portfolio. |
| 3886 | `Bank.GOVERNMENT_COLLATERAL_HAIRCUT` | `.05` | Government paper haircut: the Fed's conservative long-duration Treasury margin. |
| 3888 | `Bank.WINDOW_COLLATERAL_SHARE` | `1` | The window's maximum share of collateral after haircuts. |
| 3890 | `Bank.WHOLESALE_TERM_MONTHS` | `12` | Replacement wholesale funding has a one-year term, qualifying as stable funding under NSFR. |
| 3892 | `Bank.WHOLESALE_CAPITAL_SPREAD` | `1.05` | What foreign lenders add to the bank's term quote for each point its capital ratio stands under its target: 1.05 points a point, the IMF's measure of how much a bank's funding cost falls per point of regulatory capita... |
| 3895 | `Bank.LOAN_STABLE_SHARE` | `.85` | Basel NSFR required stable funding for ordinary performing long loans. |
| 3897 | `Bank.MORTGAGE_STABLE_SHARE` | `.65` | Basel NSFR required stable funding for low-risk residential mortgages. |
| 3899 | `Bank.GOVERNMENT_STABLE_SHARE` | `.05` | Basel NSFR required stable funding for Level 1 government paper. |
| 3901 | `Bank.HOUSEHOLD_STABLE_SHARE` | `.95` | Basel NSFR available stable funding from stable retail deposits. |
| 3903 | `Bank.BUSINESS_STABLE_SHARE` | `.50` | Basel NSFR available stable funding from short non-financial corporate deposits. |
| 4303 | `Bank.DEPOSIT_SHARE_FLUSH` | `.35` | The share of the policy rate a bank flush with reserves passes to its savers: about a third, because its next deposit only earns the policy rate at the central bank less the cost of the account - set so that this bank... |
| 4306 | `Bank.DEPOSIT_SHARE_AT_WINDOW` | `.90` | ...and the share a bank funding at the window passes on: nine-tenths, because every deposit it finds saves it the window's rate, so it pays close to the policy rate for one - the way banks short of funding bid for it ... |
| 4309 | `Bank.DEPOSIT_RATE_SPEED` | `1.0 / 6` | How far from last month's rate toward the one its funding asks for the bank moves in a month: a sixth, so most of a move reaches savers inside a year and none of it in a single step. |
| 4868 | `Bank.SECTOR_WATCH_LEVERAGE` | `BusinessDebtManager.MAX_LOAN_TO_ASSETS` | Risk-staging reference at the original 90% business loan/assets ceiling. |
| 4872 | `Bank.HOUSEHOLD_BOOK` | `"Households"` | The key the families' book is saved and shown under, beside the sectors' names. |
| 5147 | `Bank.CONSERVATION_BUFFER` | `.025` | The least buffer a bank holds over the minimum: the Basel III capital conservation buffer, 2.5% of risk-weighted assets (BCBS, December 2010). |
| 5165 | `Bank.BUFFER_BEFORE_L8` | `0` | The least buffer a bank holds over the minimum before Basel III (L8): none was required, so its buffer is its worst year alone (BIS, 12 Sep 2010: the conservation buffer is Basel III's). |
| 5181 | `Bank.MANAGEMENT_CUSHION` | `.025` | How far over its target a bank runs before it calls its capital surplus: 2.5 points, the gap between the ~13.5% Canada's big banks held and the 11% OSFI expected of them (June 2026). |
| 5184 | `Bank.YEAR_MONTHS` | `12` | A year, in months: the loss record's window, the dividends' and buybacks' "over the year", and how long an excess takes to return. |
| 5275 | `Bank.MAX_BUFFER` | `.085` | The most buffer a bank holds over the minimum, however bad a year it has seen: 8.5 points, the whole Basel III stack - the 2.5-point conservation buffer, a countercyclical buffer at its 2.5-point ceiling and the 3.5-p... |
| 5373 | `Bank.PAYOUT_IN_BAND` | `.45` | The share of its profit after tax a bank inside its band pays its owners: 45%, inside the 40-50% payout range Canada's big banks target; RBC paid 43% of its 2025 earnings. |
| 5376 | `Bank.EXCESS_PAYOUT_MONTHS` | `YEAR_MONTHS` | How many months a bank over the top of its band takes to return the excess: a year, the term of a normal-course issuer bid on the TSX. |
| 5440 | `Bank.RESTORATION_MONTHS` | `12` | The monthly closes in a row at or over its minimum that end a bank's capital plan: a year, the four quarters a restoration plan is guaranteed over (12 USC 1831o(e)(2)(C)). |
| 5662 | `Bank.OWN_ISSUE_DEAD_BAND` | `1e-9` | How far under its target, as a share of it, the bank must be before it issues its own shares: a billionth - rounding, not a rule - so a buyback that stopped exactly on the target does not turn into an issue on the las... |
| 5743 | `Bank.RATIONED_GROWTH` | `.01` | A borrower's debt may grow this much a month halfway between the minimum and the target: 1%, the top of the 0-1% a month Jerus's brief gave a bank short of capital; nothing at the minimum, no limit at the target (lend... |
| 5992 | `Bank.CAPITAL_RECORD` | `3 + 4 * YEAR_MONTHS` | The capital record's length before the capital plan's three (BKH1). |
| 6234 | `Bank.CUSTOMERS_PER_BRANCH` | `16_000` | The customers one branch serves: 16,000, TD's clients per branch - "approximately 16 million clients in Canadian Personal and Business banking" through "more than 1,000 branches" (TD, corporate information, as of Apri... |
| 7244 | `Bank.SHEET_ASSETS` | `{ Sheet.RESERVES, Sheet.BUSINESS_LOANS, Sheet.INTERIM, Sheet.MORTGAGES, Sheet...` | The asset lines, in the page's order: they sum to totalAssets(). |
| 7248 | `Bank.SHEET_LIABILITIES` | `{ Sheet.DEPOSIT_FUNDING, Sheet.WINDOW, Sheet.FOREIGN_DEPOSITS, Sheet.DESK_SHO...` | ...and the liability lines: they sum to totalLiabilities(). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 75 | `private final BankRules rules` |  |
| 78 | `private final LargeExposures largeExposures` | Its borrowers and connected groups, and the large-exposure limit held against its Tier 1 capital, its equity with the city's preferred (LE1). |
| 82 | `private final CreditRules credit` | The city's rules for lending to households (HO4): the card's cap and minimum, the home loan's stress test, GDS, TDS, down payment and amortization. |
| 209 | `private double paidInPerBranch` | The same, in today's money - struck at the expected price level since 0.7.42 (seedConstants(), from Game.restrikeMoneyConstants()). |
| 309 | `private double cash` |  |
| 310 | `private double branches` |  |
| 311 | `private double deposits` |  |
| 314 | `private double householdDeposits` | The two halves of that, because they are paid separately. |
| 315 | `private double sectorDeposits` |  |
| 318 | `private double sectorBook` | What is lent out, by whom it is owed. |
| 319 | `private double cityBook` |  |
| 320 | `private double householdBook` |  |
| 328 | `private double mortgageBook` | The insured mortgages inside sectorBook (0.7.11): part of what the businesses owe, weighed at RISK_INSURED_MORTGAGE rather than RISK_BUSINESS, so the weight table shows them as their own row. |
| 329 | `private double mortgageWeighted` |  |
| 341 | `private double homeMortgageBook` | The households' home mortgages inside householdBook (HO1), the insured ones apart: the whole of them and the insured part of that, so what the cards and lines hold is householdBook less the first (getCardBook()). |
| 342 | `private double insuredHomeMortgageBook` |  |
| 350 | `private final double[] loansBySector` | ...and what the businesses owe it sector by sector, in Sectors.KEYS order, with the interim financing (InterimLoan) apart (0.7.13): the Balance sheet page's detail, set by Game.refreshBank() from the same loans sector... |
| 351 | `private final double[] interimBySector` |  |
| 352 | `private double interimBook` |  |
| 355 | `private double insuranceClaims` | What the treasury paid it this month on insured mortgages the month's defaults wrote down (0.7.11): cash for a claim on its book, so no income and no loss. |
| 358 | `private double sectorWeighted` | The same three, weighted for risk and remaining term. |
| 359 | `private double cityWeighted` |  |
| 360 | `private double householdWeighted` |  |
| 364 | `private double interestEarned` |  |
| 365 | `private double writeOffs` |  |
| 366 | `private double payroll` |  |
| 367 | `private double upkeep` |  |
| 368 | `private double lentToHouseholds` |  |
| 369 | `private double repaidByHouseholds` |  |
| 370 | `private double fundingCost` |  |
| 373 | `private double windowOwedCost` | The part on the actual advance still held past the active tranche, saved with the month's statement lines. |
| 375 | `private double windowPastDueCost` | BWP1: the past-due increment on the window principal owed past its tranche, inside windowFundingCost. |
| 418 | `private double placementIncome` | WHAT ITS SPARE CASH EARNS: THE POLICY RATE, AT THE CENTRAL BANK (0.7.0). |
| 419 | `private double openingEquity` |  |
| 433 | `private double carryBook` | The fourth book: what foreigners have borrowed to take abroad. |
| 434 | `private double carryLent, carryRepaid, carryInterest` |  |
| 653 | `private double bondBook` | What its bonds cost it, less what defaults took: their carrying value, on its book. |
| 655 | `private double bondWeighted` | ...weighed as loans to their issuers. |
| 657 | `private double bondFace` | ...and their face. |
| 659 | `private double bondGains, underwritingFees, interestFromBonds` | The month's gain on bonds sold or repaid over what they cost it, its underwriting fees, and its coupons. |
| 727 | `private final LoanPackage.Book packages` | The loans it has sold as packages, and what the buyers and the market's pool still owe on them (LoanPackage.Book). |
| 729 | `private double packageGains, passedInterest, servicingFees, passedLosses` | The month's gain on loans sold over their balance, the interest it passed to the buyers of its packages, the servicing it kept of it, and the losses the buyers bore. |
| 1249 | `private final java.util.Map<String, Exposure> exposures` |  |
| 1250 | `private final java.util.Map<String, Double> concentrationMarginal` |  |
| 1251 | `private double concentrationHerfindahl, concentrationAddOn, concentrationExposure` |  |
| 1470 | `private double lastWindowShare` | The funding blend and the running-cost rate, struck at the last close. |
| 1471 | `private double lastRunningCost` |  |
| 1477 | `private final double[] costRing` | The record the running costs are struck from: a year of payroll and upkeep beside the book they served, in rings indexed by closed months. |
| 1478 | `private final double[] costBookRing` |  |
| 1479 | `private int pricedMonths` |  |
| 1571 | `private double lastCostOfFunds` | What money cost this bank over the month that just closed. |
| 1762 | `private double securities` | The desk's inventory, at the exchange's mark. |
| 1770 | `private double tradingIncome` | The trading result so far this month: cash from what it sold less cash for what it bought, plus the change in what it holds at the mark, plus the dividends its inventory was paid. |
| 1782 | `private double markChange` | The part of the trading result that is the re-mark: every change in what the inventory is carried at this month, summed. |
| 1958 | `private double foreignDeposits` |  |
| 1996 | `private double hotMoneyIn, hotMoneyOut` |  |
| 2068 | `private boolean inResolution` | Failed, and not yet put back on its feet. |
| 2069 | `private int failures` |  |
| 2078 | `private double shortfallThisMonth, shortfallLifetime` | THE HOLE WHEN IT FAILED (0.7.14): its equity below nothing the month it went under, this month's and over its life - what the city's resolution then pays, with the capital to reopen. |
| 2097 | `private double resolutionLossThisMonth` | ONE FIELD WAS BEING ASKED TO BE A FLOW AND A STOCK. |
| 2098 | `private double resolutionLossLifetime` |  |
| 2336 | `private double domesticCapitalScale` | The same, in today's money. |
| 2414 | `private double dividendsPaid` |  |
| 2583 | `double par` |  |
| 2584 | `double arrears` |  |
| 2585 | `int issued` |  |
| 2586 | `double capPerShare` |  |
| 2587 | `double warrantShares` |  |
| 2588 | `double strike` |  |
| 2589 | `int warrantsExpire` |  |
| 2590 | `boolean warrantsOut` |  |
| 2622 | `private final java.util.List<Preferred> preferred` |  |
| 2626 | `private int month` | The city's month, for the preferred's anniversaries: set by Game at the top of each month and on load. |
| 2629 | `private double preferredIn, preferredOut, preferredDividendsThisMonth, preferredAccruedThisMonth` | The month's causes (0.7.14), cleared at startMonth(), saved with the month's lines. |
| 2630 | `private double warrantsBoughtBackThisMonth, ownersWiped, preferredCancelled` |  |
| 2632 | `private double preferredDividendsLifetime, preferredRedeemedLifetime, warrantsBoughtBackLifetime` | ...and over its life. |
| 2635 | `private double repaymentRaisedThisMonth, repaymentRaisedLifetime` | What its offerings of new common raised to repay the city, this month and over its life, and the months a repayment - a due block, or the warrants - was left part-paid because the public did not take the whole. |
| 2636 | `private int repaymentShortLifetime` |  |
| 3074 | `private double capitalInjected` |  |
| 3075 | `private double capitalFromHome` |  |
| 3076 | `private double bailoutReceived` |  |
| 3077 | `private double foundingSettlement` |  |
| 3149 | `private double branchesCapitalised` |  |
| 3181 | `private double internalInterest` |  |
| 3325 | `private double paperGains` | The gain or loss on the city's paper that changed hands this month. |
| 3328 | `private double paperBoughtFromHouseholds` | What the desk paid households for their paper this month: money leaving the pools for a household, which MoneyAudit declares. |
| 3335 | `private double paperBoughtFromFirms` | ...and what it paid the businesses for theirs (EM1): a company asks its till for the cushion and the buyback it bids for, and what its dollars abroad cannot cover it raises by selling the city's paper to the desk (Out... |
| 3338 | `private double paperSoldToCentralBank, paperBoughtFromCentralBank` | What the central bank paid it for paper this month, and what it paid the central bank. |
| 3352 | `private double unearnedDiscount` | THE UNEARNED DISCOUNT (0.7.1): the part of what the bank paid under face for the city's paper it has not yet accreted into income, carried as a liability against the book - so equity does not jump by the discount the ... |
| 3523 | `private double discountRestruck` | The month's gain or loss from the pooled discount being re-struck: a cause of the equity's movement, routed to retained earnings and outside getPaperGains(). |
| 3527 | `private double buybackGains` | Gains less losses on paper the treasury bought back, over the city's life. |
| 3594 | `private double homeLent, homeRepaid, homeInterest, homeWrittenOff` | THE HOME MORTGAGES' MONTH (HO1): the families' home loans have their own counters beside the cards', because the money audit and the Bank tab read the cards' flows as the cards (getLentToHouseholds() and getRepaidByHo... |
| 3662 | `private double upkeepPerLater` | This month's operating cost a later branch carries, and whether the month's operating cost left the charter out. |
| 3663 | `private boolean charterExempt` |  |
| 3692 | `private double operatingCost` | The branches' operating cost this month, inside getUpkeep(): what leaves the audited pools rather than reaching the builders. |
| 3730 | `private double accountFeeBase` | ACCOUNT_FEE in today's unit - reseeded and reformed with the other money constants, and struck at the expected price level since 0.7.42. |
| 3739 | `private double accountFees, loanFeesPaid, loanFeesOwed` | The month's fees: accounts, loans paid in cash (a business's), and loans added to what is owed (a household's). |
| 3749 | `private double customers` | The households paying this month's account fee (0.7.19): the bank's customers, whom its branches share. |
| 3793 | `private double depositRate` |  |
| 3794 | `private double depositInterestToHouseholds` |  |
| 3795 | `private double depositInterestToSectors` |  |
| 3805 | `private double depositInterestToForeign` | ...and what the hot money is paid for parking here. |
| 3813 | `private boolean depositPayoutHeld` |  |
| 3863 | `private double fundingRate` | THE PRICE OF WHOLESALE MONEY WAS TWO DIALS until 0.7.0: FUNDING_SPREAD, two points over the risk-free rate "for being a bank rather than a treasury", and FUNDING_STRETCH, six points more at a reach of one deposit book... |
| 3905 | `private java.util.function.DoubleSupplier settledWindow` |  |
| 3910 | `private java.util.function.DoubleSupplier windowInterestDue` |  |
| 3917 | `private double foreignWholesale, foreignWholesaleIn, foreignWholesaleOut` |  |
| 3918 | `private double foreignFundingCost, windowFundingCost` |  |
| 3920 | `private double foreignFundingRate` | BFW1: the rate the stock is locked at, its tranches' average, and the market's quote for new term money before the bank's own spread. |
| 3922 | `private double foreignMaturing` | BFW1: the twelfth of the stock falling due this month, set at its start and rolled or repaid at its first settle; never saved, as no month ends with it owed. |
| 3924 | `private double wholesaleRefused` | BFW1: the new money a closed market refused this month. |
| 3925 | `private double lastForeignShare` |  |
| 3927 | `private java.util.function.DoubleSupplier governmentCollateral` |  |
| 4332 | `private double chosenDepositRate` | The rate the bank chose this month, before rule 2 asked whether its margin could pay it. |
| 4384 | `private int monthsPayoutHeld` | HOW OFTEN RULE 2 HELD THE SAVERS UNDER THE CHOSEN RATE - counted for the run, not saved, for the reason the bid-up's counter was: a rule that never binds looks exactly like one that does not exist. |
| 4535 | `private double taxPaid` | Jerus: "quick question banks are taxed right?" |
| 4536 | `private double profitLastMonth` |  |
| 4616 | `private double struckProfit, carriedLate, restoredLate` | PROFIT THAT LANDS AFTER THE CLOSE (0.7.7). |
| 4617 | `private boolean closedThisMonth` |  |
| 4652 | `private double lastPayroll, lastUpkeep, lastInterest, lastBook` |  |
| 4655 | `private double lastOperating, lastUpkeepPerLater` | Last month's operating cost and what one later branch carried of it (revised 0.7.19): see laterBranchCost(). |
| 4658 | `private double lastKept` | Last month's interest margin and fees - what its book KEPT, which the branch test asked of a counter from 0.7.7 to 0.7.18; still struck and saved, and read by no rule since. |
| 4983 | `private final java.util.Map<String, Double> sectorAllowance` | Each sector's allowance by name, what each held when the month opened, and what each was written off by this month. |
| 4984 | `private final java.util.Map<String, Double> openingSectorAllowance` |  |
| 4985 | `private final java.util.Map<String, Double> writtenOffBySector` |  |
| 4987 | `private final java.util.Set<String> sectorsWatched` | The sectors whose books are in stage 2, as the last provide() found them. |
| 4989 | `private final java.util.Map<String, Double> stageTwoShares` | ...and the share of each sector's book in stage 2, firm by firm (0.7.8). |
| 4992 | `private double householdAllowance, openingHouseholdAllowance, householdWrittenOff, householdWatchedDebt` | The families' allowance, the same three, and how much of their debt is in cells in trouble. |
| 4995 | `private double openingAllowance, allowanceUsed` | The whole allowance as the month opened, and how much of the month's write-offs it covered. |
| 5107 | `private final java.util.Map<String, double[]> allowanceReadings` |  |
| 5168 | `private boolean conservationBufferRequired` | Whether the Basel III conservation buffer is the city's rule this month: true until Game says otherwise, as in every city that knows L8. |
| 5187 | `private final double[] lossRing` | The last year's provisions and weighted book, a ring of the months the bank had a branch. |
| 5188 | `private final double[] riskRing` |  |
| 5189 | `private int lossMonths` |  |
| 5191 | `private double worstLossRate` | The worst year's provisions over its average weighted book it has recorded: the loss the buffer is sized to take. |
| 5443 | `private boolean restoring` | True from the first close under its minimum to the close that ends the plan; struck once a month (strikePayoutStance()), saved. |
| 5445 | `private int adequateCapitalMonths` | The closes in a row at or over its minimum so far, on the plan. |
| 5447 | `private int payoutStanceMonth` | The last month struck: a month's close counts once. |
| 5449 | `private transient boolean payoutStanceMissing` | Between restoreCapitalRecord() and the end of the load: the save carried no plan. |
| 5569 | `private double payoutProfit, payoutExcess, payoutOverTarget` | What the month's payout read: the profit after tax it was paid on, what the bank held over the top of its band, and over its target. |
| 5605 | `private double sharesBoughtBack, sharesIssued` | THE DESK DEALS IN THE BANK'S OWN SHARES BY ITS CAPITAL RULE (0.7.8): it buys them back from whoever sells while the bank is at or over its own target (buysBackOwnShares()) and only with what it holds over it (buybackR... |
| 5726 | `private final double[] dividendRing` | The owners' year: dividends and buybacks, a ring of months with this one in it. |
| 5727 | `private final double[] buybackRing` |  |
| 5728 | `private int payoutMonths` |  |
| 5856 | `private double homeLentInsured, homeLentUninsured` | What the bank has lent on home mortgages, insured and not, since its book was last struck with them (setHomeMortgageBook()): the room those loans took, until the book shows them. |
| 6326 | `private transient java.util.function.DoubleSupplier newBranchExtra` | THE NEW BRANCH'S OWN CREW (QN1, 2026-11-19; docs/queue/QN1.md, REV-R2e-6 finding 4). |
| 6426 | `private int uncoveredMonths` | Closed months in a row the fees have not covered the branches past the first; struck at closeMonth(), carried in lastMonthToSave(). |
| 6929 | `private double interestFromBusinesses, interestFromCity, interestFromHouseholds, discountAccreted` | The month's interest by who paid it: the businesses, the city's coupons, the families' credit lines, and the discount on the city's paper as it is earned. |
| 6963 | `private double treasuryBuybackGain` | What the treasury buying its paper back gained the bank (negative: lost it) since the month opened. |
| 6972 | `private double allowanceOpened` | The allowance a save from before 0.7.8 was given on load (openAllowance()): its equity fell by it between two presses. |
| 6980 | `private double bailoutsLifetime` | What the city has put into it in rescues over its life - resolutions since 0.7.14 (takeResolutionCapital()), gifts before - carried in the solvency record since 0.7.9; a save from before counts from its load. |
| 6989 | `private boolean monthKnown` | True once the month's lines are a month's: one played, or lines a save carried. |
| 7084 | `private final double[][] statementRing` | The months before this one, a year of them less this one: each filed whole at the top of the month after (startMonth()), when everything booked after its close is in it. |
| 7085 | `private int statementsFiled` |  |
| 7365 | `private final double[][] sheetRing` | The sheet at the top of each of the last YEAR_MONTHS months - every line, then the loans and the interim financing by sector - filed at startMonth() before anything moves, so the oldest is the sheet exactly a year bef... |
| 7366 | `private int sheetsFiled` |  |
| 7762 | `private double paidInOpening, retainedOpening` | ITS EQUITY, IN TWO PARTS (0.7.13, round 2). |
| 7763 | `private boolean splitKnown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 7764 | **type** `public class Bank` | The city's commercial bank: every loan in it, and every default. |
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

### the dials (lines 92-210)

### what a dollar of book WEIGHS (lines 211-306)

| line | len | member | says |
|---:|---:|---|---|
| 291 | 4 | `public static double maturityWeight(double remainingMonths)` | How much of its face a loan with this long left to run counts for. |

### the position (lines 307-361)

### the month's working (lines 362-420)

### the month (lines 421-632)

| line | len | member | says |
|---:|---:|---|---|
| 443 | 30 | `public void refresh(double branches, double householdSavings, double sectorCash, double sectorBook, double cityBook, double hou...` | Re-reads the city and re-prices credit. |
| 482 | 5 | `public void setWeightedBook(double sector, double city, double household)` | The same book, weighed by what each loan actually is. |
| 493 | 4 | `public void setMortgageBook(double insured, double weighted)` | ...and the insured mortgages inside the businesses' book (0.7.11), which the weight table shows at RISK_INSURED_MORTGAGE. |
| 499 | 1 | `public double getMortgageBook()` | The insured mortgages it holds, part of getSectorBook(). |
| 510 | 7 | `public void setHomeMortgageBook(double insured, double uninsured)` | ...and the households' home mortgages inside THEIR book (HO1): the insured and the uninsured, which the weight table's FAMILIES row carries at the weights Game.refreshBank() sets with them (RISK_INSURED_MORTGAGE, RISK... |
| 519 | 1 | `public double getHomeMortgageBook()` | The home mortgages it holds, insured and not, part of getHouseholdBook(). |
| 522 | 1 | `public double getInsuredHomeMortgageBook()` | ...the insured part of them, part of getHomeMortgageBook(). |
| 525 | 1 | `public double getCardBook()` | What the families owe it on their cards and lines: the households' book less the home mortgages. |
| 534 | 8 | `public void setSectorLoans(double[] loans, double[] interim)` | ...and the rest of the businesses' book by sector, with the interim financing apart (0.7.13): for each sector in Sectors.KEYS order, its loans that are neither an insured mortgage nor interim financing, and its interi... |
| 549 | 26 | **type** `public record HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double m...` | The held local-money book amounts read by the next startMonth's sheet and opening equity. |
| 553 | 4 | `{ ... }` _(in Bank.HeldBooks)_ |  |
| 558 | 6 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | The components before HO1's home mortgages, which are none. |
| 565 | 7 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | ...and before LE1's weighted city book, which the load's refresh then re-derives. |
| 572 | 1 | `public double[] loansBySector()` _(in Bank.HeldBooks)_ |  |
| 573 | 1 | `public double[] interimBySector()` _(in Bank.HeldBooks)_ |  |
| 576 | 5 | `public HeldBooks heldBooksForSave()` |  |
| 583 | 24 | `public void restoreHeldBooks(HeldBooks saved)` | Put the held books over the load's final refresh and deposit reconstruction, without settling anything. |
| 609 | 1 | `public double getLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owes it outside its insured mortgages and its interim financing. |
| 611 | 1 | `public double getInterimToSector(int sector)` | ...and its interim financing. |
| 613 | 1 | `public double getInterimBook()` | The interim financing it holds, every sector's: part of getSectorBook(). |
| 615 | 1 | `public double getBusinessLoans()` | What the businesses owe it outside the insured mortgages and the interim financing: the sector book less both. |
| 624 | 5 | `public void receiveInsuranceClaim(double amount)` | THE CITY PAYS AN INSURED LOSS (0.7.11): cash from the treasury for the part of a borrower's write-down that came off an insured mortgage. |
| 631 | 1 | `public double getInsuranceClaims()` | What the treasury paid it on insured mortgages this month. |

### THE CORPORATE BONDS IT HOLDS (0.7.12) (lines 633-723)

| line | len | member | says |
|---:|---:|---|---|
| 666 | 5 | `public void setBondBook(double carrying, double weighted, double face)` | The bonds on its book as the market holds them - what they cost it, weighed, and their face - set by Game.refreshBank() beside the other books. |
| 673 | 6 | `public void buyBond(double cost, double weighted)` | It buys a bond: cash out, the bond on its book at what it paid, and what that weighs (RISK_BUSINESS for the months left, as Game.refreshBank() weighs it). |
| 681 | 7 | `public void sellBond(double proceeds, double cost)` | It sells one: cash in, what it cost off its book, the difference a gain or a loss this month. |
| 690 | 1 | `public void redeemBond(double face, double cost)` | ...or its issuer repays it at maturity: the face in, what it cost off its book. |
| 693 | 5 | `public void bondsWrittenDown(double cost)` | A default took this much of what its bonds cost it off its book: the write-off is booked with the issuer's loans' (writeOffSector()). |
| 700 | 7 | `public void takeBondCoupons(double amount)` | The coupons on its bonds this month: interest from a business, inside the pools. |
| 709 | 5 | `public void takeUnderwriting(double fee)` | Its fee for bringing an issue - the issue's costs, out of the proceeds: a transfer between two pools. |
| 716 | 1 | `public double getBondBook()` | What its bonds cost it, on its book; their face; what they weigh. |
| 717 | 1 | `public double getBondFace()` |  |
| 718 | 1 | `public double getBondWeighted()` |  |
| 720 | 1 | `public double getBondGains()` | The month's gain on bonds sold or repaid, its underwriting fees, and its coupons. |
| 721 | 1 | `public double getUnderwritingFees()` |  |
| 722 | 1 | `public double getInterestFromBonds()` |  |

### loans sold (LP1) (lines 724-774)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 1 | `public LoanPackage.Book packages()` | The sold packages' book: live packages, the buyers' memory and the month's tallies. |
| 739 | 14 | `public void sellPackage(LoanPackage.Kind kind, double balance, double proceeds)` | It sells a package of one kind of home mortgage: the balance leaves its household book at once, with its weight (insured loans weigh RISK_INSURED_MORTGAGE, uninsured RISK_UNINSURED_MORTGAGE, as Game.refreshBank() weig... |
| 759 | 6 | `public void passToHolders(double interest, double servicing, double principal, double losses)` | The month's pass-through to the holders of its packages: the loans' interest less its servicing fee, and the principal they were repaid, go out of its cash; the interest is an expense and the servicing an income, and ... |
| 767 | 1 | `public double getPackageGains()` | The month's gain on packages sold over the balance they took off its book. |
| 769 | 1 | `public double getPassedInterest()` | The loans' interest passed on to the buyers of its packages this month, before its servicing fee. |
| 771 | 1 | `public double getServicingFees()` | The servicing fee it kept of that interest this month. |
| 773 | 1 | `public double getPassedLosses()` | The losses the buyers of its packages bore this month, which lower its provision. |

### carry (lines 775-834)

| line | len | member | says |
|---:|---:|---|---|
| 787 | 6 | `public void lendCarry(double amount)` | Lend to a foreigner who is about to take it abroad. |
| 795 | 7 | `public void repayCarry(double amount)` | ...and they bring it home. |
| 812 | 6 | `public void takeCarryInterest(double amount)` | The coupon, which arrives from abroad. |
| 828 | 1 | `public void setCarryBook(double amount)` | The carry book, set from the stock that owns it. |
| 830 | 1 | `public double getCarryBook()` |  |
| 831 | 1 | `public double getCarryLent()` |  |
| 832 | 1 | `public double getCarryRepaid()` |  |
| 833 | 1 | `public double getCarryInterest()` |  |

### WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) (lines 835-927)

### the four parts (lines 928-1081)

| line | len | member | says |
|---:|---:|---|---|
| 942 | 3 | `public double windowShare()` | The share of the bank's marginal money that comes from the window, 0 to 1: struck at the close from how the month ended funded - what it owed the window over everything it had borrowed, 0 while it holds reserves - and... |
| 953 | 6 | `public double fundsTransferPrice(double policyAnnual, int months)` | THE FUNDS-TRANSFER PRICE: what a dollar lent for this many months costs the bank - the policy rate, plus the window's penalty on the share of its money that is the window's, plus the city's term premium for the term (... |
| 977 | 1 | `public double runningCostRate()` | THE RUNNING COSTS: the last year's payroll and upkeep over the book they served, a year - or over what the bank's capital could carry at its own target (capitalTarget(); a fixed 11% until 0.7.8), whichever is larger. |
| 1010 | 1 | `public double expectedLossRate()` | THE EXPECTED LOSS: BASE_LOSS_RATE, what a sound book loses a year through the cycle. |
| 1013 | 3 | `public static double requiredReturn()` | The return the bank's owners are priced to want: Equity.requiredYield() at the world's rate, 12.5% at the defaults. |
| 1027 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight)` | THE CAPITAL CHARGE: the equity a loan of this risk ties up at the bank's own capital target (capitalPerDollar(); the target is capitalTarget() since 0.7.8, and before that the minimum plus a fixed three points), times... |
| 1047 | 3 | `public double capitalPerDollar(double riskWeight)` | THE EQUITY A DOLLAR LENT TIES UP at the bank's own target: its risk weight times capitalTarget(), and never less than the leverage requirement on the same dollar, leverageTarget() (0.7.11, round 2). |
| 1059 | 4 | `public double capitalPerDollar(double riskWeight, String sector)` | ...A DOLLAR LENT TO THIS SECTOR (0.7.12): the same formula with the capital its concentration adds - concentrationPerDollar(), the marginal add-on at the minimum, carried at the bank's own target in the proportion its... |
| 1065 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight, String sector)` | THE CAPITAL CHARGE ON A LOAN TO THIS SECTOR (0.7.12): capitalPerDollar() with its concentration, at the owners' return over the money. |
| 1077 | 4 | `public double concentrationCharge(double policyAnnual, int months, String sector)` | WHAT THE BOOK'S CONCENTRATION ADDS TO A LOAN TO THIS SECTOR, a year: its capital charge with the concentration less its capital charge without - the one formula, read twice. |

### THE BANK PRICES CONCENTRATION (0.7.12) (lines 1082-1466)

| line | len | member | says |
|---:|---:|---|---|
| 1189 | 5 | `public static double irbCorrelation(double pd)` | The IRB corporate asset correlation at this default rate, R(PD): 24% for the soundest, 12% for the riskiest, blended by exp(-50 PD). |
| 1196 | 4 | `public static double effectiveCorrelation(double pd, double herfindahl)` | ...and the book's, at its sector Herfindahl index: R(PD) x (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) x H). |
| 1202 | 10 | `public static double inverseNormal(double p)` | The inverse of the standard normal distribution, by bisection on BusinessDebtManager.normalCdf() - the game's one N - to the last bit. |
| 1217 | 5 | `public static double maturityAdjustment(double pd)` | The maturity adjustment at IRB_MATURITY_YEARS: (1 + (M - 2.5) b) / (1 - 1.5 b), b = (IRB_MATURITY_A - IRB_MATURITY_B ln PD)^2. |
| 1224 | 8 | `public static double irbCapital(double pd, double lgd, double rho)` | THE IRB CAPITAL a dollar needs at the minimum, K(PD, LGD, rho): the loss at the 99.9th percentile year less the expected loss, times the maturity adjustment. |
| 1234 | 11 | `public static double irbCapitalSlope(double pd, double lgd, double rho)` | ...its slope in the correlation, dK/drho: what the Euler rule's second term reads. |
| 1247 | 1 | **type** `public record Exposure(double amount, double pd, double lgd)` | One sector's exposure as the concentration reads it: what the bank stands to lose on it, its default rate, and the loss given default of what it holds. |
| 1259 | 43 | `public void setConcentration(java.util.Map<String, Exposure> bySector)` | THE BOOK'S CONCENTRATION, struck from every sector's exposure: its Herfindahl index, the add-on at the minimum and the weight it adds, and each sector's marginal add-on by the Euler rule. |
| 1304 | 3 | `public double concentrationPerDollar(String sector)` | A dollar lent to this sector: the capital its concentration adds at the minimum, the Euler rule's marginal add-on. |
| 1309 | 1 | `public double getConcentrationHerfindahl()` | The book's sector Herfindahl index, the add-on at the minimum, the weight it adds and the exposure it was struck on. |
| 1310 | 1 | `public double getConcentrationAddOn()` |  |
| 1311 | 1 | `public double getConcentrationWeighted()` |  |
| 1312 | 1 | `public double getConcentrationExposure()` |  |
| 1314 | 1 | `public Exposure getExposure(String sector)` | One sector's exposure as the book was struck, or null. |
| 1317 | 4 | `public double loanRate(double policyAnnual, int months, double riskWeight)` | A loan of this term and risk weight: the four parts, added up. |
| 1323 | 3 | `public double prime(double policyAnnual)` | PRIME: what a sound business pays - the four parts at RISK_BUSINESS, for a business loan's term. |
| 1344 | 5 | `public double insuredMortgageRate(double policyAnnual)` | AN INSURED MORTGAGE (0.7.11): what the money costs for its term - the funds-transfer price at Mortgage.MORTGAGE_TERM_MONTHS, the curve's ten-year point - running the bank, and the capital it ties up; no expected loss,... |
| 1361 | 6 | `public double homeMortgageRate(double policyAnnual, boolean insured)` | A HOME MORTGAGE (HO1): what the money costs for HomeLoan.TERM_MONTHS - the funds-transfer price at the curve's five-year point - running the bank, and the capital it ties up at its weight: RISK_INSURED_MORTGAGE, nothi... |
| 1369 | 3 | `public double householdRate(double policyAnnual)` | What a household's credit line starts from: the four parts at RISK_HOUSEHOLD, revolving, so no term premium. |
| 1400 | 3 | `public double cardRate(double policyAnnual)` | The card's base price; Household adds its holders' own risk and enforces the cap (the city's, CreditRules.cardRateCap()). |
| 1405 | 3 | `public double cardRate(double policyAnnual, CreditRules r)` | ...under a set of rules: what a preview of a moved cap reads (PolicyPreview.creditAt()). |
| 1413 | 3 | `public static double minimumShare(double annualRate, double minimum)` | The share of a card balance due in a month at an annual rate: the minimum's share, or the month's interest and CARD_MIN_PRINCIPAL if that is more (Household's arrears line divides what is spare by it). |
| 1418 | 3 | `public static double cardAccess(double income, PayTier tier, double shutOut)` | No card without positive income; a charge-off excludes its share, not its neighbours. |
| 1426 | 6 | `public static double cardAccess(double income, PayTier tier, double shutOut, double soldShare)` | ...with the bank's approvals widened by LAX_VOLUME for every unit of the card loans it sells on (LP1, LoanPackage.Book.lambda()), never past everyone: exactly the three-argument access where it sells none. |
| 1434 | 5 | `public static double cardAllowance(double debt, double late)` | Performing balances' annual loss plus late balances' charge-off before cure. |
| 1446 | 3 | `public double lendingRate(double policyAnnual)` | What a good credit pays to borrow here: prime, since 0.7.7. |
| 1462 | 4 | `public double carryRate(double policyAnnual)` | What the carry trade pays to borrow here: the same costs, at RISK_CARRY and short, since the money is taken abroad and wanted back on demand - with NO expected loss, because Jerus's call is that a carry borrower never... |

### what the four parts remember (lines 1467-1712)

| line | len | member | says |
|---:|---:|---|---|
| 1482 | 19 | `private void strikePrices()` | Adds the month that has just closed to the rings and strikes the two parts that read flows. |
| 1503 | 10 | `public double[] pricingHistoryToSave()` | The record, for the save: the count, then the two cost rings. |
| 1515 | 9 | `public void restorePricingHistory(double[] in)` | ...and back. |
| 1568 | 1 | `public double marginalCostOfFunds()` | WHAT THE NEXT DOLLAR OF LENDING COSTS THIS BANK TO FUND. |
| 1590 | 8 | `private double blendedCostOfFunds()` | The two tranches, blended at the weights the bank actually used them. |
| 1600 | 112 | `public void startMonth()` | Clears the month's flows. |

### the arithmetic (lines 1713-1742)

| line | len | member | says |
|---:|---:|---|---|
| 1725 | 1 | `public double getBook()` | Everything lent, carry included. |
| 1734 | 8 | `public double getWeightedBook()` | The book as CAPACITY sees it: risk- and maturity-weighted. |

### THE TRADING DESK (lines 1743-1820)

| line | len | member | says |
|---:|---:|---|---|
| 1785 | 5 | `public void markSecurities(double value)` | The exchange re-marks the inventory. |
| 1792 | 5 | `public void deskPays(double cash)` | The desk paid cash for shares. |
| 1799 | 5 | `public void deskReceives(double cash)` | ...and was paid for shares it sold. |
| 1806 | 5 | `public void receiveDividend(double amount)` | Dividends on the inventory: income, and cash. |
| 1813 | 1 | `public void restoreSecurities(double value)` | The load path puts the mark back without calling it income. |
| 1815 | 1 | `public double getSecurities()` |  |
| 1816 | 1 | `public double getTradingIncome()` |  |
| 1819 | 1 | `public double getMarkChange()` | What re-marking the inventory did to this month's trading result. |

### the desk held to its capital (0.7.8) (lines 1821-2464)

| line | len | member | says |
|---:|---:|---|---|
| 1881 | 4 | `public double deskCanCarry(double inventory, double price, double mark)` | HOW MANY OF A COMPANY'S SHARES THE DESK MAY STILL BUY ON THE CAPITAL IT HAS: as many as leave the bank at or over its target (targetEquity()) with them on its books - the shares carried at the weight the weighted book... |
| 1887 | 18 | `double deskCapitalCanCarry(double inventory, double price, double mark)` | Capital-only share room, kept separate so an actual posting can name the cash limit that binds it. |
| 1907 | 3 | `public double stableDeskRoom()` | Cash plus core deposits left for customer market-making after hot money leaves. |
| 1912 | 4 | `public double weightingRelief()` | How much lighter the weighting makes the book. |
| 1927 | 12 | `public double capacity()` | The most the bank can lend before it is funding itself at the central bank's window (abroad, until 0.7.0). |
| 1953 | 4 | `public double depositsGathered()` | What the bank has gathered: everything the city has banked with it - the households' savings and the businesses' cash - PLUS whatever the world has parked here. |
| 1961 | 1 | `public double getForeignDeposits()` | Hot money currently funding this bank, in local money. |
| 1964 | 4 | `public void setForeignDeposits(double amount)` | Told by Game each month, from CapitalFlows. |
| 1976 | 5 | `public void receiveHotMoney(double amount)` | Hot money arriving, as cash. |
| 1990 | 5 | `public void returnHotMoney(double amount)` | ...and leaving, which is the whole danger. |
| 1998 | 1 | `public double getHotMoneyIn()` |  |
| 1999 | 1 | `public double getHotMoneyOut()` |  |
| 2013 | 4 | `public double hotFundingShare()` | The share of the bank's funding that could leave at any time. |
| 2019 | 3 | `public double capitalLimit()` | What its capital supports, on the risk-weighted book - at the book's present mix, under the larger of the two requirements since round 2 of 0.7.11 (weightedBookSupportedBy()). |
| 2034 | 5 | `private double weightedBookSupportedBy(double equity)` | THE WEIGHTED BOOK THIS MUCH EQUITY SUPPORTS: equity over CAPITAL_RATIO while the risk-based minimum is the larger. |
| 2041 | 3 | `public boolean capitalBound()` | True when it is the capital that binds rather than the funding. |
| 2051 | 4 | `public double capitalRatio()` | Equity against the risk-weighted book - the ratio a regulator reads. |
| 2081 | 1 | `public double getShortfallThisMonth()` | The hole it failed with this month; nothing in a month it did not fail. |
| 2083 | 1 | `public double getShortfallLifetime()` | ...and over its life. |
| 2085 | 1 | `public boolean isInResolution()` | True while it waits for the city: failed, frozen, not yet resolved. |
| 2100 | 1 | `public boolean isInsolvent()` |  |
| 2102 | 1 | `public double getResolutionLoss()` | Over the city's life. |
| 2104 | 1 | `public double getResolutionLossThisMonth()` | This month only. |
| 2105 | 1 | `public int getFailures()` |  |
| 2148 | 6 | `public double[] solvencyToSave()` | The solvency record, for the save. |
| 2155 | 10 | `public void restoreSolvency(double[] state)` |  |
| 2192 | 29 | `public void resolveIfFailed()` | The bank fails: it is frozen, and it waits for the city. |
| 2231 | 4 | `private double exitTolerance(double moved)` | How near its exit level a frozen bank's equity must be to count as there: a hair of the largest figure that struck it - its balance sheet, or the capital just paid in - what those sums round by. |
| 2247 | 23 | `public double resolutionExitEquity()` | The equity at which the freeze lifts, however the bank gets there. |
| 2295 | 16 | `public double recapitalisationNeeded()` | What it would take to put the bank back on its feet. |
| 2339 | 5 | `public double domesticCapitalShare()` | The share of new paid-in capital the city's own savers can find. |
| 2368 | 13 | `public void injectCapital(double amount)` | Shareholders' money, put in as capital - and WHOSE shareholders. |
| 2392 | 7 | `public void injectCapital(double fromHome, double fromAbroad)` | Shareholders' money, put in as capital, and whose: the households' part came out of their savings through the register, the rest from the world. |
| 2407 | 6 | `public void payDividend(double amount)` | Pays the owners. |
| 2417 | 1 | `public double getDividendsPaid()` | What it paid its shareholders this month. |
| 2454 | 10 | `public void takeResolutionCapital(double amount)` | The city's capital in a resolution (0.7.14): the treasury's money, for every common share (Game.resolveBank()). |

### THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED (lines 2465-3167)

| line | len | member | says |
|---:|---:|---|---|
| 2582 | 39 | **type** `public static final class Preferred implements Cloneable` | One block of the city's senior preferred, as it was bought: what is outstanding at par, the dividends accrued on it and unpaid, the month it was issued, the common dividend a share a month it may not rise past while t... |
| 2592 | 1 | `Preferred()` _(in Bank.Preferred)_ |  |
| 2595 | 7 | `Preferred copy()` _(in Bank.Preferred)_ | A copy that shares nothing with this block (UP1, 2026-10-22): the autosave's, while the live block's arrears and par go on changing. |
| 2603 | 1 | `public double par()` _(in Bank.Preferred)_ |  |
| 2604 | 1 | `public double arrears()` _(in Bank.Preferred)_ |  |
| 2605 | 1 | `public int issued()` _(in Bank.Preferred)_ |  |
| 2606 | 1 | `public double capPerShare()` _(in Bank.Preferred)_ |  |
| 2607 | 1 | `public double warrantShares()` _(in Bank.Preferred)_ |  |
| 2608 | 1 | `public double strike()` _(in Bank.Preferred)_ |  |
| 2609 | 1 | `public int warrantsExpire()` _(in Bank.Preferred)_ |  |
| 2610 | 1 | `public boolean warrantsOut()` _(in Bank.Preferred)_ |  |
| 2613 | 1 | `public double rate(int month)` _(in Bank.Preferred)_ | Its dividend rate this month: PREFERRED_RATE, PREFERRED_STEP_RATE from the fifth anniversary. |
| 2616 | 1 | `public boolean inConsent(int month)` _(in Bank.Preferred)_ | True while the city's consent binds: outstanding, and under three years old. |
| 2619 | 1 | `public boolean due(int month)` _(in Bank.Preferred)_ | True once it is due to be redeemed: outstanding, at or past its third anniversary. |
| 2639 | 1 | `public void setMonth(int month)` | The city's month, for the preferred's anniversaries. |
| 2640 | 1 | `public int getMonth()` |  |
| 2643 | 5 | `public double preferredOutstanding()` | The city's preferred outstanding at par, every block: an equity line of its own ("Preferred shares (the city)"). |
| 2650 | 1 | `public java.util.List<Preferred> getPreferred()` | Every block, oldest first. |
| 2653 | 5 | `public double getPreferredArrears()` | The preferred dividends owed and unpaid, every block together: not a liability on the sheet until paid, as preferred arrears are not. |
| 2660 | 4 | `public boolean inConsentPeriod()` | True while any block's consent binds: no buyback, no rise in the common dividend a share. |
| 2666 | 1 | `public boolean wantsPreferred()` | True when a standing bank is under its minimum, or on the capital plan that began there (BKH1), and would ask the city for preferred. |
| 2674 | 4 | `private double preferredNeed()` | What it takes back to its target: recapitalisationNeeded() for a standing bank under its minimum, and, while its capital plan holds over it (BKH1), what it is still short of that same target - which is the one reading... |
| 2685 | 6 | `public double preferredOfferSize()` | WHAT IT ASKS THE CITY FOR: what takes it back to its target, held between PREFERRED_MIN_SHARE and PREFERRED_MAX_SHARE of its risk-weighted assets (getWeightedBook()). |
| 2693 | 3 | `public boolean preferredOfferCapped()` | True when 3% of its risk-weighted assets does not reach its target: it asks for 3%, and the rest is left to its own share issues. |
| 2698 | 3 | `public double preferredOfferShortOfTarget()` | ...and what the 3% leaves short of the target. |
| 2715 | 17 | `public double issuePreferred(double par, double price, double capPerShare, double shares)` | THE CITY BUYS ITS PREFERRED: cash in at par, an equity line of its own, warrants on WARRANT_SHARE of the par at `price` - last month's price of a share, which is their strike - for WARRANT_TERM_MONTHS - and never on m... |
| 2754 | 24 | `public double payPreferredDividends()` | THE MONTH'S PREFERRED DIVIDEND: every block accrues a twelfth of its rate on its par, into its own arrears, and the bank pays what it can of them, oldest block first - standing, and only from what it holds over its ta... |
| 2811 | 33 | `public double[] redeemDuePreferred(java.util.function.DoubleUnaryOperator offering)` | THE BLOCKS AT THEIR THIRD ANNIVERSARY ARE REDEEMED WHOLE (0.7.14; Jerus: "Sell new shares to repay"), oldest first, at the term sheet's price - "All redemptions of the Senior Preferred shall be at 100% of its issue pr... |
| 2864 | 33 | `public double repurchaseWarrants(double price, double sigma, double riskFree, double shares, double held, java.util.function.Do...` | THE CITY'S WARRANTS BOUGHT BACK, once no preferred is left: every warrant still out, at its fair value (warrantValue(), Black-Scholes) - the term sheet's "Following the redemption in whole of the Senior Preferred held... |
| 2899 | 1 | `public double getRepaymentRaisedThisMonth()` | What the offerings to repay the city raised this month, and over the bank's life. |
| 2900 | 1 | `public double getRepaymentRaisedLifetime()` |  |
| 2902 | 1 | `public int getRepaymentShortLifetime()` | How often a repayment was left part-paid, the public not taking the whole offering: once a month for each due block short, and once for the warrants. |
| 2913 | 12 | `public double exerciseExpiredWarrants(double price)` | WARRANTS AT THEIR EXPIRY, still out: exercised if in the money, cashless - the city takes new shares worth what the warrants are over the strike, warrantShares x (price - strike) / price - and gone if not. |
| 2927 | 5 | `private double calls(Preferred p, double price, double sigma, double riskFree)` | One block's warrants as plain calls, undiluted: Black-Scholes on the shares they reach for the term they have left, no call worth more than the share. |
| 2934 | 4 | `private double dilution(double shares, double held)` | What each call is worth to the city once every warrant out is exercised (FWR1): the other owners' shares over the shares in issue after it. |
| 2958 | 7 | `public double warrantValue(double price, double sigma, double riskFree, double shares, double held)` | WHAT THE CITY'S WARRANTS ARE WORTH TO IT (FWR1): the fund's mark on them and the buyback's price. |
| 2967 | 3 | `public double warrantRoom(double shares)` | The warrant shares a new block may still reach (FWR1): WARRANT_MAX_SHARE of the shares in issue, less the warrants already out. |
| 2983 | 13 | `public double repairWarrants(double shares)` | A SAVE'S WARRANTS PUT RIGHT AT ITS LOAD (FWR1): a block written before WARRANT_MAX_SHARE - at a quote on the exchange's floor the rule put warrants on WARRANT_SHARE x par / price shares, 2.04 trillion on a bank with t... |
| 2998 | 5 | `public double warrantSharesOut()` | How many shares the warrants still out reach. |
| 3011 | 6 | `public double[] cancelPreferred()` | THE HOLE TOOK THEM: every block of preferred and its warrants cancelled at a failure - they were capital. |
| 3025 | 5 | `public void wipeOwners()` | THE OLD OWNERS ARE WIPED OUT: their paid-in capital is written off against the losses, before the city's capital goes in - losses fall on common shareholders first (CDIC). |
| 3032 | 8 | `public void splitShares(double k)` | A split or consolidation of its shares: the dividend cap a share and the warrants' strike by the inverse, their count by the factor. |
| 3041 | 1 | `public double getPreferredIn()` |  |
| 3042 | 1 | `public double getPreferredRedeemedThisMonth()` |  |
| 3043 | 1 | `public double getPreferredDividendsThisMonth()` |  |
| 3044 | 1 | `public double getPreferredAccruedThisMonth()` |  |
| 3045 | 1 | `public double getWarrantsBoughtBackThisMonth()` |  |
| 3046 | 1 | `public double getOwnersWipedThisMonth()` |  |
| 3047 | 1 | `public double getPreferredCancelledThisMonth()` |  |
| 3048 | 1 | `public double getPreferredDividendsLifetime()` |  |
| 3049 | 1 | `public double getPreferredRedeemedLifetime()` |  |
| 3050 | 1 | `public double getWarrantsBoughtBackLifetime()` |  |
| 3053 | 4 | `public double[] preferredRecordToSave()` | The preferred's record, for the save: the arrears (the blocks carry their own; this is their sum, for reading), the three lifetime figures and what its offerings to repay raised. |
| 3059 | 14 | `public void restorePreferred(java.util.List<Preferred> blocks, double[] record)` | ...and back, with the blocks. |
| 3083 | 1 | `public double getFoundingSettlement()` | The one-off jump in the bank's cash when the city's first branch opens and it takes over the standing loan book. |
| 3086 | 1 | `public double getCapitalInjected()` | Shareholders' money from OUTSIDE the city. |
| 3095 | 1 | `public double getCapitalFromHome()` | ...and from the city's own savers. |
| 3098 | 1 | `public double getBailoutReceived()` | The treasury's money - a resolution's since 0.7.14, a gift before - from inside it. |
| 3112 | 36 | `public double openBranches(double nowStanding)` | Opens whatever branches have been built since last month, and says what capital they need. |
| 3150 | 1 | `public double getBranchesCapitalised()` |  |
| 3151 | 1 | `public void setBranchesCapitalised(double n)` |  |
| 3162 | 5 | `public double strain()` | Book over capacity. |

### the flows (lines 3168-3309)

| line | len | member | says |
|---:|---:|---|---|
| 3174 | 6 | `public void takeInterest(double amount)` | Interest arriving from a SECTOR or the CITY - both inside the audit, so this is a transfer between pools and declares nothing. |
| 3184 | 1 | `public double getInternalInterest()` | The part of the month's interest that came from inside the city's pools. |
| 3195 | 6 | `public void takeDiscount(double amount)` | Paper bought below par: income the bank earns without any cash moving - and since BPM1 paper bought above it, signed: the month's premium amortised comes off the interest it earned, a yield adjustment over the paper's... |
| 3220 | 3 | `public double sellPaperBack(double price, double principal)` | THE TREASURY BUYS ITS PAPER BACK FROM THE BANK (0.7.0), which is who holds it: the price arrives as cash, the book drops by the principal at once rather than at the next refresh, and the difference is the bank's gain ... |
| 3231 | 13 | `public double sellPaperBack(double price, double principal, double unearned)` | ...and since 0.7.1 at amortised cost: the unearned discount riding on the face that leaves goes with it, so the gain is the price less what the book carried the paper at - face less the discount not yet earned. |
| 3251 | 5 | `public double paperSaleGain(double price, double face, double unearned)` | What this sale would book, struck before it happens (ASH3, Jerus's Ashbourne finding 13: the player cannot see what a buyback or the holdings dial costs the bank): the price less what the book carries the paper at - t... |
| 3264 | 3 | `private double unearnedLeaving(double unearned)` | BPM1: the unearned discount a sale of this paper takes off the book with its face: the slice's own, signed, so a premium the book carries leaves with it, and a discount whole. |
| 3269 | 3 | `public static double cityPaperWeight(double face, double remainingMonths)` | What a face of the city's paper weighs against capital with this long left: the weight the refresh gives it (Game.refreshBank()), and so the weight that leaves the book with it. |
| 3279 | 7 | `public double ratioAfterPaperSale(Debt d, double price, double face, double unearned)` | The ratio the Bank tab shows (bindingRatio(): the leverage ratio when that binds, the risk-based one otherwise) as it would stand when the bank has sold this face of this piece at this price, with this much unearned d... |
| 3293 | 9 | `public double ratioAfterPaperTrade(double cashChange, double faceChange, double unearnedChange, double weightChange)` | ...and as it would stand after a trade of the city's paper of any direction (the holdings dial's): the cash, the face on the book, the unearned discount and the weight each change by what is given, signed - a sale's c... |
| 3304 | 5 | `private double bindingRatioOf(double equity, double exposure, double weighted)` | The binding ratio of an equity over an exposure and a risk-weighted book: bindingRatio()'s own reading, given the three. |

### THE CITY'S PAPER CHANGES HANDS (0.7.1) (lines 3310-3694)

| line | len | member | says |
|---:|---:|---|---|
| 3340 | 1 | `public double getPaperSoldToCentralBank()` |  |
| 3341 | 1 | `public double getPaperBoughtFromCentralBank()` |  |
| 3354 | 1 | `public void setUnearnedDiscount(double amount)` |  |
| 3355 | 1 | `public double getUnearnedDiscount()` | BPM1: signed, a premium carried |
| 3356 | 1 | `public double getPaperGains()` |  |
| 3357 | 1 | `public double getPaperBoughtFromHouseholds()` |  |
| 3358 | 1 | `public double getPaperBoughtFromFirms()` |  |
| 3360 | 6 | `private void addToCityBook(double face)` |  |
| 3368 | 5 | `public double buyPaperFromHouseholds(double price, double face, double unearned)` | A household sells this face to the desk for this price. |
| 3381 | 5 | `public double buyPaperFromFirms(double price, double face, double unearned)` | A business sells this face to the desk for this price (CD2, slice 4): the households' trade, and the same book entry. |
| 3395 | 4 | `public double buyPaperFromWorld(double price, double face, double unearned)` | The world sells this face to the desk for this price (CD2, slice 5): the households' trade, whatever the bank's room (as it buys theirs), and the same book entry. |
| 3406 | 8 | `private double takePaperOntoTheBook(double price, double face, double unearned)` | The desk pays this price and the face joins its book with the unearned discount riding on it: the month's gain or loss is the difference. |
| 3416 | 11 | `public double sellPaperToCentralBank(double price, double face, double unearned)` | The central bank buys this face from the bank's book, in money it made. |
| 3429 | 4 | `public double paperSaleToCentralBankGain(double price, double face, double unearned)` | What selling the central bank this face at this price would book, struck before it happens (ASH3): the price less the face less the discount not yet earned on it. |
| 3435 | 3 | `public double paperPurchaseFromCentralBankGain(double price, double face, double unearned)` | ...and what buying it back from the central bank would book: the face less its discount, less the price; nothing since BPM1, the discount handed in being the purchase's own (face less the price: Game.holdingsPlan()). |
| 3440 | 10 | `public double buyPaperFromCentralBank(double price, double face, double unearned)` | ...and sells it back: the bank pays, and the face returns to its book. |
| 3477 | 4 | `public void restrikeDiscount(double gain)` | THE DISCOUNT RE-STRUCK (BK1): the part of the month's gains on the city's paper that is the pooled discount re-blending at a reopening, not a trade. |
| 3516 | 5 | `public void restrikeCarriedDiscount(double gain)` | THE DISCOUNT RE-STRUCK WHERE IT HAPPENS (BD1): the gain or loss from the pooled discount moving the book's figure for the bank (DebtManager.bankUnearnedDiscount()) by more or less than the trade that moved it carried,... |
| 3524 | 1 | `public double getDiscountRestruck()` |  |
| 3528 | 1 | `public double getBuybackGains()` |  |
| 3531 | 4 | `public void takeRepayment(double amount)` | Principal coming back. |
| 3537 | 4 | `public void lend(double amount)` | Money out the door. |
| 3543 | 5 | `public void lendToHouseholds(double amount)` | Lending to a family, which crosses the audit's boundary and is counted. |
| 3550 | 4 | `public void takeFromHouseholds(double principal, double interest)` | ...and from a household, which is outside, so both halves are declared. |
| 3563 | 4 | `public void writeOff(double amount)` | A loan that will not be repaid. |
| 3574 | 5 | `public void writeOffSector(String sector, double amount)` | ...on a business's book, by name (0.7.8), so the month's provide() can draw it against the allowance that sector's book opened the month holding. |
| 3581 | 5 | `public void writeOffHouseholds(double amount)` | ...and on the families' book, the debts of those discharged this month. |
| 3600 | 6 | `public void lendHomeMortgage(double amount, boolean insured)` | A home mortgage lent: the cash goes out to the seller (HO1), for the buyer, who owes it. |
| 3612 | 9 | `public void takeHomeMortgage(double principal, double interest)` | ...and what the owners paid on their home mortgages: the principal and the interest, both cash in. |
| 3629 | 5 | `public void writeOffHomeMortgages(double amount)` | ...and an UNINSURED home mortgage that will not be repaid, the loss recognised (HO1). |
| 3636 | 1 | `public double getHomeLent()` | What it lent on home mortgages this month. |
| 3638 | 1 | `public double getHomeRepaid()` | ...the principal the owners repaid on them. |
| 3640 | 1 | `public double getHomeInterest()` | ...the interest they paid, inside getInterestFromHouseholds(). |
| 3642 | 1 | `public double getHomeWrittenOff()` | ...and the uninsured loss it recognised on them, inside getWriteOffs(). |
| 3645 | 3 | `public void payRunning(double payroll, double upkeep)` | Wages and running costs, which are real money leaving. |
| 3655 | 5 | `public void payRunning(double payroll, double repairs, double operating, double operatingPerLaterBranch)` | ...and with the operating cost one LATER branch carries (0.7.19, revised: the charter is exempt from it - see THE BRANCHES, BY THEIR CUSTOMERS). |
| 3684 | 6 | `public void payRunning(double payroll, double repairs, double operating)` | Wages, the branches' repairs and their operating costs (0.7.19): upkeep is the repairs and the running costs together, which is what every reader of it - the profit, the running-cost rate a loan is priced on, the bran... |
| 3693 | 1 | `public double getOperatingCost()` |  |

### FEES (0.7.7) (lines 3695-3769)

| line | len | member | says |
|---:|---:|---|---|
| 3733 | 4 | `public double accountFee(double priceIndex)` | A month's account fee per housed household, the base times this factor (Game passes 1 since 0.7.42: the base is struck at the expected price level; it passed the price index), in today's money - nothing in a city with... |
| 3742 | 5 | `public void takeAccountFees(double amount)` | The households' account fees, in cash from outside the pools. |
| 3750 | 1 | `public void setCustomers(double households)` |  |
| 3751 | 1 | `public double getCustomers()` |  |
| 3754 | 5 | `public void takeLoanFees(double amount)` | Loan fees a business paid out of its proceeds: cash from another pool. |
| 3761 | 4 | `public void bookLoanFees(double amount)` | Loan fees added to what the households owe: income now, no cash until they repay, and the book carries them from the next refresh. |
| 3766 | 1 | `public double getAccountFees()` |  |
| 3767 | 1 | `public double getLoanFeesPaid()` |  |
| 3768 | 1 | `public double getLoanFeesOwed()` |  |

### THE FUNDING SIDE (lines 3770-4245)

| line | len | member | says |
|---:|---:|---|---|
| 3808 | 1 | `public double depositRate()` | The rate savers are being paid, a year: the month's payout over the deposits - the rate the bank chose, unless its interest margin could not pay it (isDepositPayoutHeld()). |
| 3811 | 1 | `public boolean isDepositPayoutHeld()` | True when rule 2 of WHAT TO PAY SAVERS held the savers under the rate the bank chose - its margin, after its running costs or at the savers' share, could not pay it. |
| 3815 | 1 | `public double getDepositInterestToHouseholds()` |  |
| 3816 | 1 | `public double getDepositInterestToSectors()` |  |
| 3817 | 1 | `public double getDepositInterestToForeign()` |  |
| 3818 | 4 | `public double depositInterest()` |  |
| 3839 | 1 | `public double earningAssets()` | Everything that earns it interest, as it stands: its loans, the bonds and the city's paper it holds, the carry and the families' credit lines (getBook()), and its reserves at the central bank, which earn the policy ra... |
| 3847 | 4 | `public double netInterestMargin()` | What it charges borrowers and earns on its reserves, less what it pays savers, the window and foreign wholesale creditors, at a yearly rate on the assets that earn it interest (earningAssets()): a bank's whole busines... |
| 3866 | 1 | `public double borrowings()` | Everything it owes: the mirror of a negative cash position. |
| 3876 | 1 | `public double depositFunding()` | The cheap tranche - the city's own money, lent back out. |
| 3879 | 1 | `public double wholesaleFunding()` | Funding past deposits, split between the collateralised window and foreign wholesale. |
| 3907 | 1 | `public void setSettledWindow(java.util.function.DoubleSupplier outstanding)` | The central bank's actual claim, including the inherited claim of a newly loaded city. |
| 3908 | 1 | `public double getWindowOutstanding()` |  |
| 3911 | 1 | `public void setWindowInterestDue(java.util.function.DoubleSupplier due)` |  |
| 3912 | 1 | `public double getWindowInterestDue()` |  |
| 3915 | 1 | `public void payWindowInterest(double paid)` | Cash collected by the window; its expense was already accrued by fundToCover(). |
| 3928 | 1 | `public void setGovernmentCollateral(java.util.function.DoubleSupplier value)` |  |
| 3931 | 10 | `public double windowCollateral()` | Eligible domestic loans net of allowances and government paper at market, after haircuts; no equity or carry. |
| 3943 | 11 | `public double windowFunding()` | Window tranche: collateralised and with every dollar of equity inventory kept out of it. |
| 3956 | 1 | `public double windowCreditLimit()` | The ceiling on total issued principal, separate from the current funding request. |
| 3959 | 8 | `public double requiredStableFunding()` | NSFR approximation by book: the equity desk is wholly stable-funded, with no overnight allowance. |
| 3969 | 4 | `public double coreStableFunding()` | Own capital and core deposits; hot money and overnight advances have no stable value. |
| 3975 | 1 | `public double getForeignWholesale()` | The foreign wholesale liability actually settled, distinct from hot deposits. |
| 3976 | 1 | `public double getForeignWholesaleIn()` |  |
| 3977 | 1 | `public double getForeignWholesaleOut()` |  |
| 3978 | 1 | `public double getForeignFundingCost()` |  |
| 3980 | 1 | `public double getForeignFundingRate()` | The rate the foreign stock is locked at: its tranches' average, each struck at the offer of the month it was lent or rolled (BFW1). |
| 3982 | 1 | `public double getForeignQuote()` | The foreign lenders' quote for new term money before the bank's own spread: the sovereign's local-money term rate (BFW1). |
| 3984 | 1 | `public double getWholesaleRefused()` | The new money a closed market refused this month: what the bank asked of it while insolvent or in resolution (BFW1). |
| 3985 | 1 | `public double foreignShare()` |  |
| 3986 | 1 | `public double getWindowFundingCost()` |  |
| 4009 | 1 | `public boolean wholesaleMarketOpen()` | True while foreign lenders will add money: a bank with branches that is neither insolvent nor in resolution. |
| 4012 | 5 | `public double wholesaleSpread()` | What foreign lenders add to the sovereign's term quote for this bank's own credit: none at or over its capital target. |
| 4019 | 1 | `public double wholesaleOffer()` | The annual rate new term money costs it this month: the quote and its own spread. |
| 4022 | 20 | `public void settleForeignFunding(double window)` | Refinance the residual abroad; net cash already carries the borrowing, so only its gross pool moves. |
| 4044 | 4 | `public double[] fundingToSave()` | Stocks and flows kept together so loading cannot reconstruct a month's financing. |
| 4050 | 16 | `public void restoreFunding(double[] saved)` | ...and read back. |
| 4068 | 1 | `public void setForeignFundingRate(double annual)` | Foreign lenders' term quote in local money, including the city's credit spread; the bank's own is added at the settle (wholesaleOffer()). |
| 4075 | 1 | `public double fundingRate()` | The weighted annual price of its external funding: the collateralised window at policy plus its saved spread and foreign term money at its local-money quote. |
| 4088 | 6 | `public void fundToCover(double policyAnnual)` | Settles the funding for the month: charge for what was borrowed, then borrow what is short or repay what is spare. |
| 4103 | 142 | `public void fundToCover(double policyAnnual, double windowDeferred, double windowHeld)` | ...and the advance the window holds past that tranche, which the last settle asked back and the central bank's reserves could not take (CentralBank.getWindowDeferred()): owed all the same, and priced at the window's r... |

### WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. (lines 4246-4395)

| line | len | member | says |
|---:|---:|---|---|
| 4317 | 7 | `public double fundingPosition()` | How the bank is funded, 0 to 1: 0 while it holds reserves (its cash is positive), 1 once it is borrowing at the window, and in between the share of what its branches gathered that it has lent out. |
| 4326 | 4 | `public double depositShare()` | The share of the policy rate the bank's funding asks it to pass on: between DEPOSIT_SHARE_FLUSH and DEPOSIT_SHARE_AT_WINDOW, by fundingPosition(). |
| 4333 | 1 | `public double getChosenDepositRate()` |  |
| 4345 | 19 | `private double chooseDepositRate(double policyAnnual)` | The month's deposit interest, in money. |
| 4375 | 7 | `public double depositRateAt(double policyAnnual)` | RULE 1 ON ITS OWN, at a policy rate of the caller's (0.7.36): the rate the bank would choose for its savers next month - the rate its funding asks for (depositShare() of the dial, under the window's), moved a sixth of... |
| 4385 | 1 | `public int getMonthsPayoutHeld()` |  |
| 4388 | 1 | `public double getFundingCost()` | What the window charged this month, paid to the central bank. |
| 4390 | 1 | `public double getWindowOwedCost()` | ...of which on the advance the last settle left owed past the tranche, the central bank's reserves short of its repayment. |
| 4392 | 1 | `public double getWindowPastDueCost()` | The month's past-due increment on that principal, OC10 4.2's 500bp, billed with the window's interest (BWP1). |
| 4394 | 1 | `public double getPlacementIncome()` | What its reserves earned at the central bank this month, at the policy rate. |

### THE THREE STATEMENTS (lines 4396-4507)

| line | len | member | says |
|---:|---:|---|---|
| 4419 | 1 | `public double cashReserves()` | Cash it is actually sitting on. |
| 4426 | 1 | `public double totalAssets()` | Total assets: the loan book net of what it has set aside against it (netLoans(), since 0.7.8), whatever cash it has not lent, and what the desk holds. |
| 4429 | 1 | `public double netLoans()` | The loans as the balance sheet carries them (0.7.8): what is owed, less the allowance for what will not come back. |
| 4432 | 1 | `public double shortSecurities()` | ...and a desk that is short owes the shares: a liability at the mark. |
| 4459 | 3 | `public double totalLiabilities()` | What the bank owes: what it borrowed to fund its book (past its deposits, at the central bank's window since 0.7.0), and the hot money. |
| 4471 | 1 | `public double equity()` | The residual - and, once the two above are written out, simply the book plus the cash position. |
| 4474 | 1 | `public double getOpeningEquity()` | Equity as it stood at the top of the month. |
| 4479 | 1 | `public double interestIncome()` | What every borrower paid it this month. |
| 4482 | 3 | `public double netInterestIncome()` | ...less what it paid savers and what it paid the window. |
| 4487 | 1 | `public double feeIncome()` | ...plus its fees, since 0.7.7: the accounts, and the loans written. |
| 4497 | 1 | `public double afterLosses()` | ...less the provision for the loans that will not come back (0.7.8): what the allowance rose by, and whatever the month wrote off that it had not already set aside - provisions(). |
| 4500 | 1 | `public double operatingExpenses()` | ...less the tellers and the lights. |
| 4503 | 1 | `public double afterTrading()` | ...plus what the desk made or lost. |
| 4506 | 1 | `public double profitBeforeTax()` | What it made before the city took its share. |

### tax (lines 4508-4632)

| line | len | member | says |
|---:|---:|---|---|
| 4551 | 1 | `public double getProfitLastMonth()` | Profit the tax is charged on: the month that has just finished - and, since 0.7.7, what the month before it earned after its own close (getCarriedLate(); see PROFIT THAT LANDS AFTER THE CLOSE). |
| 4554 | 54 | `public void closeMonth()` | Called at the end of the month, once the profit is final. |
| 4620 | 3 | `public double lateProfit()` | What this month earned after its close: the part of its profit next month's tax and dividend will carry. |
| 4625 | 1 | `public double getCarriedLate()` | What last month earned after its close, inside getProfitLastMonth(). |
| 4628 | 4 | `public void restoreLateProfit(double value)` | The load path: what the saved month earned after its close. |

### LAST MONTH, KEPT ON PURPOSE (lines 4633-4785)

| line | len | member | says |
|---:|---:|---|---|
| 4660 | 15 | `public double[] lastMonthToSave()` |  |
| 4699 | 25 | `public void restoreLastMonth(double[] state)` | ...AND THE TWO PRICES THE MONTH CLOSED AT, added 2026-09-13 with the cost-of-funds floor. |
| 4726 | 1 | `public void setProfitLastMonth(double value)` | Restored from the save, so next month taxes the right figure. |
| 4738 | 1 | `public void setDepositRate(double rate)` | What savers were paid in the month this save was taken in. |
| 4741 | 1 | `public double getTaxPaid()` | What the city took this month. |
| 4754 | 5 | `public double chargeTax(double annualProfitRate)` | Hands the city its share of last month's profit. |
| 4761 | 3 | `private static double taxOn(double profit, double profitTaxRate)` | The city's share of a month's profit at this rate: nothing on a loss. |
| 4772 | 3 | `public double taxAt(double annualProfitRate)` | What chargeTax() would take at the top of next month at this rate (0.7.36): the profit the month just closed on, taxed at it. |
| 4782 | 3 | `public double getProfitAfterTaxLastMonth(double profitTaxRate)` | Last month's profit AFTER the tax it will be charged at this rate: what the owners are paid a share of (Game.payDividends()) and what the register records (Equity.recordMonth()), as every sector's own net income is. |

### THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) (lines 4786-4864)

### the allowance (lines 4865-5143)

| line | len | member | says |
|---:|---:|---|---|
| 4875 | 3 | `public static double lossIfDefaulted(double principal, double assets)` | What the BACKSTOP would cost the bank on a business owing this against these assets (BusinessDebtManager.restructure()): everything owed past BusinessDebtManager.RESTRUCTURE_TARGET of its assets - all of it, for a sec... |
| 4880 | 4 | `public static boolean sectorWatched(double principal, double assets)` | A business borrower in trouble: owing past SECTOR_WATCH_LEVERAGE of its assets, or anything at all against none. |
| 4893 | 6 | `public static double stageTwoShare(double principal, double assets)` | The share of a sector's firms, by what they owe, past the watch line: the curve's spread of fortunes (BusinessDebtManager.ASSET_VOLATILITY) read at SECTOR_WATCH_LEVERAGE instead of the default point, N(ln(L / SECTOR_W... |
| 4931 | 3 | `public static double sectorAllowance(double principal, double assets)` | The allowance a business's book holds, read off the curve its firms default on (0.7.8) - the same PD(L) that writes the month's slice off (BusinessDebtManager.defaultProbability()), so the allowance is what the slices... |
| 4944 | 3 | `public static double sectorAllowance(double owed, double principal, double assets)` | ...ON WHAT IT OWES NOW, READ AT ITS QUARTER (0.7.8): the curve read at principal over assets - the averages of its last quarter's readings (BusinessDebtManager.quarterPrincipal(), quarterAssets()) - and the loss struc... |
| 4957 | 13 | `public static double sectorAllowance(double owed, double principal, double assets, double lossGivenDefault)` | ...AT A LOSS GIVEN DEFAULT OF ITS OWN (0.7.12): a loan's for what the sector owes the bank, a bond's for the sector's bonds it holds (BusinessDebtManager, RECOVERIES BY INSTRUMENT, since round 2; round 1 read the two ... |
| 4978 | 3 | `private static double floorAt(double lgd)` | THE FLOOR IS THE SOUND BOOK'S LOSS, at this loss given default (0.7.12): BASE_LOSS_RATE is a sound LOAN's loss, so at a loan's loss given default it is BASE_LOSS_RATE, and a dollar that loses more when it defaults - a... |
| 5015 | 17 | `public void provide(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | THE MONTH'S PROVISION: sets every book's allowance from its borrowers as they stand now, and draws the month's write-offs against what each book held when the month opened. |
| 5040 | 11 | `public void openAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | ...and a bank that has never held one: the allowance its borrowers call for, set up WITHOUT a provision - the month it opens on holds it from its start. |
| 5052 | 27 | `private void strikeAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` |  |
| 5081 | 5 | `public double getAllowance()` | Everything set aside against the book. |
| 5088 | 1 | `public double getSectorAllowance()` | ...against the businesses' book, all of it. |
| 5090 | 1 | `public double getSectorAllowance(String sector)` | ...against one sector's. |
| 5103 | 4 | `public double[] getAllowanceReading(String sector)` | What the allowance on a sector was struck on, as Game.bankReadings() handed it over at the month's provision: {the quarter's principal, its assets, what it owes that nobody insures, the loans' loss given default, the ... |
| 5109 | 1 | `public double getWrittenOff(String sector)` | What this month wrote off one sector's book - its defaulted firms' slice, or the backstop (0.7.8: the Bank tab's "this month", beside the allowance). |
| 5111 | 1 | `public double getHouseholdAllowance()` | ...against the families'. |
| 5113 | 1 | `public int getStage(String sector)` | 2 when that sector's book is in trouble - most of its firms past the watch line - 1 when most are sound. |
| 5115 | 1 | `public double getStageTwoShare(String sector)` | The share of that sector's book in stage 2, as the last provide() struck it (stageTwoShare()). |
| 5117 | 1 | `public int getHouseholdStage()` | 2 when any family's line is in trouble, 1 when none is. |
| 5119 | 1 | `public double getHouseholdWatchedDebt()` | The families' debt in the cells that are in trouble. |
| 5121 | 1 | `public java.util.Set<String> getSectorsWatched()` | The sectors whose books are in stage 2. |
| 5123 | 1 | `public int getBooksWatched()` | How many of its books are in stage 2: each sector's, and the families' as one (0.7.9, the Bank tab's count of borrowers in trouble). |
| 5125 | 1 | `public double getOpeningAllowance()` | The allowance the month opened with. |
| 5133 | 1 | `public double provisions()` | THE PROVISION, the income statement's line: what the allowance rose by this month and whatever was written off that it had not set aside - which is the allowance's move plus every write-off. |
| 5136 | 1 | `public double getAllowanceUsed()` | The month's write-offs that the allowance had already set aside. |
| 5139 | 1 | `public double getWriteOffsBeyondAllowance()` | ...and the part it had not, which reached the statement the month it was written off. |
| 5142 | 1 | `public double getProvisionCharge()` | The part of the provision that went into the allowance: its rise less what the write-offs drew out of it. |

### what it holds (lines 5144-5285)

| line | len | member | says |
|---:|---:|---|---|
| 5171 | 1 | `public void hearCapitalRule(boolean basel3)` | Hears which capital rule stands this month: true from the month L8 is known (always, in a city founded the default way). |
| 5174 | 1 | `public boolean conservationBufferRequired()` | Whether the Basel III conservation buffer is the rule this month (L8). |
| 5177 | 2 | `public double bufferFloor()` | The least buffer the rule asks over the minimum this month: CONSERVATION_BUFFER once L8 is known, BUFFER_BEFORE_L8 before. |
| 5194 | 10 | `private void recordLosses()` | Files the month that has just closed into the loss record. |
| 5221 | 8 | `public double trailingLossRate()` | The last twelve recorded months' provisions over their average weighted book - or over what its branches' founding capital is built to carry at the minimum (branches x paidInPerBranch / CAPITAL_RATIO), whichever is la... |
| 5231 | 1 | `public double getWorstLossRate()` | The worst year it has lived through, as the capital target reads it. |
| 5278 | 1 | `public double capitalBuffer()` | Its buffer over the minimum: the worst year it has recorded, never less than the rule's floor (bufferFloor(): CONSERVATION_BUFFER from L8) nor more than MAX_BUFFER. |
| 5281 | 1 | `public double capitalTarget()` | THE TARGET it chooses: the city's minimum and its own buffer. |
| 5284 | 1 | `public double capitalTop()` | ...and the top of its band. |

### the leverage ratio (0.7.11, round 2) (lines 5286-5369)

| line | len | member | says |
|---:|---:|---|---|
| 5308 | 1 | `public double exposure()` | THE EXPOSURE MEASURE the leverage ratio is struck on: everything on its balance sheet at the value the sheet carries it at, whatever it weighs - totalAssets(). |
| 5311 | 4 | `public double leverageRatio()` | Equity over the exposure measure: the leverage ratio a regulator reads. |
| 5323 | 4 | `public double leverageTarget()` | ITS OWN LEVERAGE TARGET: scale the leverage minimum by the risk target over the original CAPITAL_RATIO. |
| 5329 | 4 | `public double leverageTop()` | ...and the top of its band, retaining its management cushion over that independent baseline. |
| 5349 | 3 | `public double minimumEquity()` | THE MINIMUM THE CITY REQUIRES, IN MONEY: the larger of the risk-based one, CAPITAL_RATIO of the weighted book, and the leverage one, LEVERAGE_RATIO_MIN of the exposure. |
| 5354 | 3 | `public boolean leverageBinds()` | True when the leverage requirement is the larger - when a bank's zero-weighted assets are what its capital is short against. |
| 5359 | 1 | `public double bindingRatio()` | Its capital as a ratio on the measure that binds: the leverage ratio when leverageBinds(), the risk-based capitalRatio() otherwise - the figure the Bank tab's bar and status read. |
| 5362 | 1 | `public double bindingMinimum()` | The minimum on the binding measure: LEVERAGE_RATIO_MIN or CAPITAL_RATIO. |
| 5365 | 1 | `public double bindingTarget()` | Its target on the binding measure: leverageTarget() or capitalTarget(). |
| 5368 | 1 | `public double bindingTop()` | ...and the top of its band on it: leverageTop() or capitalTop(). |

### what it does with profit (lines 5370-5408)

| line | len | member | says |
|---:|---:|---|---|
| 5379 | 1 | **type** `public enum Payout` | What the bank does with its profit, as its capital stands. |
| 5386 | 3 | `public double targetEquity()` | The equity its target calls for on the book it has: the larger of its target on the weighted book and its leverage target on the exposure (0.7.11, round 2 - minimumEquity() says why). |
| 5398 | 4 | `public double topEquity()` | The equity at the top of its band - and NEVER LESS THAN WHAT ITS STANDING BRANCHES WERE FOUNDED WITH, paidInPerBranch each: the capital a counter is opened with is what the running costs are already priced on (strikeP... |
| 5404 | 4 | `public double excessCapital()` | What it holds past the top of its band: what it returns, a twelfth a month. |

### the capital plan (BKH1) (lines 5409-5573)

| line | len | member | says |
|---:|---:|---|---|
| 5457 | 11 | `public void strikePayoutStance()` | THE MONTH'S CLOSE, read for the capital plan: once a month, when the last thing that moves its equity or its minimum has (Game.nextMonth(), before the audit). |
| 5470 | 7 | `public void initializePayoutStance()` | An older save carries no plan: one is on it if its own restored books are under the minimum, its count at nothing. |
| 5479 | 1 | `public boolean onCapitalPlan()` | True while a standing bank is on its capital plan: the last close struck was under its minimum, or within RESTORATION_MONTHS after one that was. |
| 5482 | 1 | `public int adequateCapitalMonths()` | The closes in a row at or over its minimum so far, on its plan; nothing off it. |
| 5485 | 1 | `public boolean isUnderMinimum()` | True when a standing bank's capital is under its minimum as its books are now, whatever the plan. |
| 5488 | 1 | `public Payout payoutStance()` | Where its capital puts it, for the words and the rules: its books as they are, held under its minimum while its capital plan is (BKH1). |
| 5491 | 9 | `Payout capitalStanceNow()` | ...and with no plan: what its equity says now. |
| 5502 | 10 | `public String payoutDecision()` | ...in words, for the Bank tab. |
| 5522 | 12 | `public double dividendDue(double profitAfterTax)` | WHAT IT PAYS ITS OWNERS this month, on last month's profit after tax. |
| 5542 | 3 | `public double payOwners(double profitAfterTax)` | Pays its owners what dividendDue() says, and keeps what the rule read - the profit it was paid on, the excess over the top and the room over the target - so the month's decision can be read back. |
| 5554 | 13 | `public double payOwners(double profitAfterTax, double sharesInIssue)` | ...and with the shares in issue, for the city's consent (0.7.14): while a block of its preferred is under three years old the common dividend a share does not rise past what it was the year before the city bought it (... |
| 5570 | 1 | `public double getPayoutProfit()` |  |
| 5571 | 1 | `public double getPayoutExcess()` |  |
| 5572 | 1 | `public double getPayoutOverTarget()` |  |

### its own shares (lines 5574-5739)

| line | len | member | says |
|---:|---:|---|---|
| 5608 | 6 | `public void buyBackOwnShares(double paid)` | The desk bought the bank's own shares back and cancelled them: cash out, equity down, no income. |
| 5616 | 5 | `public void issueOwnShares(double received)` | ...and issued new ones: cash in, equity up, no income. |
| 5628 | 7 | `public boolean buysBackOwnShares()` | True when the desk buys the bank's own shares back from whoever sells: standing, off its capital plan (BKH1), and at or over its own capital target. |
| 5656 | 4 | `public boolean issuesOwnShares()` | ...and when it issues new ones to whoever buys: standing, lending, and UNDER its own target - raising the capital its rule says it is short of, and never while it holds what it wants. |
| 5674 | 3 | `public double spareCapital(double inventory)` | WHAT IT HOLDS OVER ITS TARGET: its equity less targetEquity(), with the desk's inventory carried at `inventory` rather than at the securities line's last mark - the line lags the desk's deals within a month until the ... |
| 5679 | 6 | `private double spareOnRisk(double inventory)` | Its spare capital against its target on the weighted book, the inventory carried at `inventory`. |
| 5691 | 6 | `private double spareOnLeverage(double inventory)` | ...and against its leverage target on the exposure (0.7.11, round 2). |
| 5699 | 1 | `public double spareCapital()` | ...on the books as they stand: equity() less targetEquity(). |
| 5718 | 3 | `public double buybackRoom(double inventory)` | THE MOST IT MAY SPEND BUYING ITS OWN SHARES BACK NOW: what it holds over its target, spareCapital(inventory), so that no purchase takes it under the target - a month's buybacks never exceed the capital over target at ... |
| 5722 | 1 | `public double getSharesBoughtBack()` |  |
| 5723 | 1 | `public double getSharesIssued()` |  |
| 5731 | 1 | `public double dividendsOverYear()` | Dividends over the last twelve months, this one included. |
| 5733 | 1 | `public double buybacksOverYear()` | ...and its own shares bought back. |
| 5736 | 3 | `public double returnOnEquity()` | This month's net income over the equity it opened with, a year: the return a bank is read by. |

### what it lends (lines 5740-5898)

| line | len | member | says |
|---:|---:|---|---|
| 5754 | 5 | `public double lendingGrowthLimit()` | HOW FAST THE BANK LETS A BORROWER'S DEBT GROW THIS MONTH, on the capital it has: no limit at or over its target (and with no branch - a city with no bank is lent to from outside); none under the minimum or failed; in ... |
| 5761 | 25 | `private double growthLimitOn(double equity)` | lendingGrowthLimit()'s curve on this much equity and the book as it stands: equity() for the month's rule, less the month's known losses for the band's share (MC2, bandShare()). |
| 5788 | 7 | `public boolean lendsOnlyToKeepBorrowersGoing()` | True when it lends only what keeps its existing borrowers going: under the minimum, or failed. |
| 5815 | 1 | `public double homeLendingRoom(boolean insured)` | WHAT IT WILL LEND ON HOME MORTGAGES, in principal, on the book as the last refresh left it (HO1; the caller lending several in a month takes what it has lent, getHomeLent(), off it). |
| 5829 | 15 | **type** `public record HomeRoom(double funding, double capital, double growth, double exposure, double leverage)` | The bank's limits on the month's home loans TOGETHER (REV-HO1 2), read once for a month's closings: the funding is one pool both kinds draw on, an insured dollar and an uninsured one alike (fundingLimit() reads the de... |
| 5831 | 6 | `public double left(boolean insured, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | The most a loan of this kind may be, with so much already accepted of each kind. |
| 5838 | 1 | `public double shared()` _(in Bank.HomeRoom)_ | What the two kinds may come to together. |
| 5840 | 3 | `public boolean refuses(boolean insured, double loan, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | Whether a loan is past the room its kind has left: by more than the rounding of the sums accepted before it. |
| 5846 | 8 | `public HomeRoom homeRoom()` | ...as they stand now; none of either kind in resolution, or while it lends only to keep its borrowers going. |
| 5859 | 1 | `public double getHomeLentUnbooked(boolean insured)` | ...the insured, and the uninsured. |
| 5862 | 6 | `public double lendingLimit()` | The growth of the book the capital rule allows this month, in money: infinite when it lends freely. |
| 5870 | 8 | `public String lendingStance()` | ...in words. |

### the save (lines 5899-6113)

| line | len | member | says |
|---:|---:|---|---|
| 5910 | 18 | `public java.util.Map<String, double[]> allowanceToSave()` | The allowance, book by book (0.7.8): each sector's name, and HOUSEHOLD_BOOK for the families, to {the allowance, what it held when the month opened, what the month wrote off, and whether it is in trouble - 1 or 0 for ... |
| 5930 | 29 | `public boolean restoreAllowance(java.util.Map<String, double[]> saved)` | ...and back. |
| 5960 | 5 | `private static double sum(java.util.Map<String, Double> m)` |  |
| 5975 | 15 | `public double[] capitalRecordToSave()` | The record the target and the owners' year are struck from (0.7.8): the months recorded, the worst year, the rings of provisions and of the weighted book, the owners' month count and the rings of dividends and buyback... |
| 5994 | 19 | `public void restoreCapitalRecord(double[] in)` |  |
| 6023 | 34 | `public double[] monthLinesToSave()` | THE MONTH'S STATEMENT LINES (0.7.8), for the save. |
| 6059 | 54 | `public void restoreMonthLines(double[] v)` | ...and back. |

### reading (lines 6114-6140)

| line | len | member | says |
|---:|---:|---|---|
| 6116 | 1 | `public double getCash()` |  |
| 6117 | 1 | `public double getDeposits()` |  |
| 6118 | 1 | `public double getBranches()` |  |
| 6119 | 1 | `public double getSectorBook()` |  |
| 6120 | 1 | `public double getCityBook()` |  |
| 6121 | 1 | `public double getHouseholdBook()` |  |
| 6122 | 1 | `public double getInterestEarned()` |  |
| 6123 | 1 | `public double getWriteOffs()` |  |
| 6124 | 1 | `public double getPayroll()` |  |
| 6125 | 1 | `public double getUpkeep()` |  |
| 6126 | 1 | `public double getLentToHouseholds()` |  |
| 6127 | 1 | `public double getRepaidByHouseholds()` |  |
| 6137 | 3 | `public double getNetIncome()` | The month's profit: interest earned, less the cost of the money, less the loans that died, less the cost of running the place. |

### THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) (lines 6141-6408)

| line | len | member | says |
|---:|---:|---|---|
| 6242 | 1 | `public boolean wantsBranch()` | True when the city should be opening another counter: a city with loans and no bank at all always wants its first, the charter; after that, only while there are customers for another and their fees would cover it - se... |
| 6245 | 46 | `public boolean wantsBranch(double standing)` | ...counting these branches standing - see THE BRANCHES, BY THEIR CUSTOMERS. |
| 6293 | 1 | `public boolean customersForAnother()` | Whether there are customers for another branch: more than CUSTOMERS_PER_BRANCH for every branch standing. |
| 6294 | 3 | `public boolean customersForAnother(double standing)` |  |
| 6305 | 1 | `public boolean feesWouldCoverAnother()` | Whether the month's fees would still cover every branch with one more, at what each carries (revised 0.7.19): the charter's cost and a later branch's for each of the rest - fees >= (branches + 1) x a later branch's co... |
| 6306 | 4 | `public boolean feesWouldCoverAnother(double standing)` |  |
| 6329 | 1 | `public void setNewBranchExtra(java.util.function.DoubleSupplier extra)` | The investors hand in C_new - C for the branch they would open (BusinessInvestment.newBranchExtra()); null for none. |
| 6332 | 1 | `double newBranchExtra()` | C_new - C: what a new branch's own crew costs over a later branch's cached cost; 0 with none handed in. |
| 6335 | 4 | `public double newBranchCost()` | C_new: what the branch opened next would cost a month, a later branch's cost and its own crew's difference; 0 with nothing known to cost. |
| 6340 | 3 | `public double laterBranchCost()` |  |
| 6345 | 1 | `public double feesPerBranch()` | What one branch takes in fees this month: the month's account fees over the branches standing. |
| 6348 | 1 | `public double feesPerBranchWithAnother()` | ...and another branch would, with it standing: the fees over one more. |
| 6349 | 1 | `public double feesPerBranchWithAnother(double standing)` |  |
| 6352 | 1 | `public double customersPerBranch()` | The customers one branch serves this month: the customers over the branches standing. |
| 6361 | 5 | `public double branchesTheFeesCover()` | The most branches the month's fees cover at what each cost last month: the charter at its cost, the rest at a later branch's (revised 0.7.19) - n of them cost n later branches less the charter's exempt operating cost ... |
| 6372 | 1 | `public int branchesToClose()` | How many branches close this month (0.7.19): every one past what the month's fees cover, at once, and never the first. |
| 6375 | 4 | `public int branchesToClose(double standing)` | ...counting these branches standing. |
| 6384 | 1 | `public String branchHoldReason()` | Why no branch is opening, in the investment advisor's words (0.7.19), or null when one would. |
| 6385 | 15 | `public String branchHoldReason(double standing)` |  |
| 6402 | 6 | `public String branchOpenReason(double standing)` | ...and the case for one that would: its customers and its fees against its cost. |

### a branch whose fees do not cover it is closed (0.7.19) (lines 6409-6885)

| line | len | member | says |
|---:|---:|---|---|
| 6429 | 1 | `public boolean closesBranch()` | Whether any branch closes this month: see branchesToClose(). |
| 6430 | 1 | `public boolean closesBranch(double standing)` |  |
| 6433 | 1 | `public int getUncoveredMonths()` | Closed months in a row the fees have not covered the branches past the first. |
| 6447 | 8 | `public double capacityWith(double branchCount)` | Capacity this bank would have with a given number of branches. |
| 6468 | 10 | `public double headroom()` | How much more it could lend before it counts itself full (EASY_STRAIN): what the carry trade may take - and, since 0.7.8, no more than keeps the bank at its own capital target. |
| 6512 | 1 | `public double projectHeadroom()` | Growth commitments fit the target even above it (BF1). |
| 6515 | 1 | `public double settledProjectHeadroom()` | ...once the month's loan book has settled and its losses are on it: headroom() at or over the target, the band's share under it (MC2). |
| 6517 | 9 | `private double growthHeadroom(double loss)` |  |
| 6528 | 1 | `public double leverageHeadroom()` | Insured growth consumes exposure, with no risk weight or assumed business-loan mix: the room to the leverage target over it, the band's share under it (MC2, projectHeadroom()). |
| 6531 | 1 | `public double projectLeverageHeadroom()` | The same leverage room before the month's known losses have reached the loan book. |
| 6533 | 7 | `private double insuredHeadroom(double loss)` |  |
| 6552 | 6 | `private double bandShare(double equityLeft, double toMinimum)` | THE BAND'S SHARE IN MONEY (MC2): the growth limit's share of the book the binding measure counts, as lendingLimit() takes it, on this much equity - RATIONED_GROWTH x x/(1-x) of the exposure while the leverage ratio bi... |
| 6559 | 7 | `private double unsettledCreditLoss()` |  |
| 6567 | 1 | `public void setCash(double value)` |  |
| 6569 | 99 | `public void reset()` |  |
| 6688 | 189 | `public void redenominate(double scale)` | Every figure on the bank's balance sheet, in the new unit. |
| 6880 | 5 | `public void seedConstants(double unit)` | Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit over the expected price level they are struck at, every month (Game.restrikeMoneyConstants()). |

### WHAT THE BANK TAB READS (0.7.9) (lines 6886-6917)

### the interest, by who paid it (lines 6918-6954)

| line | len | member | says |
|---:|---:|---|---|
| 6936 | 9 | `public void takeInterest(double fromCity, double fromBusinesses)` | The businesses' interest and the city's coupons, settled together: the same cash and income as takeInterest() on their sum, to the bit, and each kept by who paid it. |
| 6947 | 1 | `public double getInterestFromBusinesses()` | What the businesses paid it in interest this month. |
| 6949 | 1 | `public double getInterestFromCity()` | ...the city, in coupons on the paper the bank holds. |
| 6951 | 1 | `public double getInterestFromHouseholds()` | ...the families, on their credit lines. |
| 6953 | 1 | `public double getDiscountAccreted()` | ...and the discount on the city's paper it earned this month, which no cash carries. |

### what moved it between two presses (lines 6955-6991)

| line | len | member | says |
|---:|---:|---|---|
| 6964 | 1 | `public double getTreasuryBuybackGain()` |  |
| 6973 | 1 | `public double getAllowanceOpened()` |  |
| 6981 | 1 | `public double getBailoutsLifetime()` |  |
| 6990 | 1 | `public boolean isMonthKnown()` |  |

### its year of statements (lines 6992-7214)

| line | len | member | says |
|---:|---:|---|---|
| 7004 | 14 | **type** `public enum Line` | The lines of a month's statement the Bank tab sets beside last month's and adds up over a year, every one money: the interest and who paid it; what savers and the window were paid; fees and their three kinds; provisio... |
| 7020 | 1 | `public double revenue()` | What it earned before provisions and costs: net interest, fees, the desk and the city's paper - what its costs are read against. |
| 7031 | 1 | `public double getRetained()` | What it kept of the month's profit once its owners were paid: net income less the dividend and its own shares bought back. |
| 7034 | 43 | `public double thisMonth(Line line)` | A line as this month stands. |
| 7087 | 5 | `private void fileStatement()` |  |
| 7094 | 1 | `public boolean knowsLastMonth()` | True when last month is on file: a month was played before this one, or a save carried it. |
| 7097 | 4 | `public double lastMonth(Line line)` | A line as last month ended, everything booked after its close included. |
| 7103 | 1 | `public int monthsInYear()` | How many months the year's figures cover: this one and those on file, YEAR_MONTHS at most. |
| 7106 | 8 | `public double overYear(Line line)` | A line added up over monthsInYear(), this month included - for the flows; the two stocks want averageOverYear(). |
| 7116 | 1 | `public double averageOverYear(Line line)` | ...and averaged over them: a month's worth. |
| 7123 | 4 | `public double returnOnEquityOverYear()` | What it earned over the year, at a yearly rate, on the equity it held on average: the return a bank is read by, and steadier than a month's (returnOnEquity()). |
| 7133 | 4 | `public double provisionRateOverYear()` | Provisions over the year, at a yearly rate, as a share of the book it held on average: its credit losses as a bank reports them - a sound book's is BASE_LOSS_RATE. |
| 7144 | 4 | `public double netInterestMarginOverYear()` | Net interest income over the year, at a yearly rate, on the assets that earned it interest on average (averageEarningAssetsOverYear()): its net interest margin, steadier than a month's (netInterestMargin()). |
| 7158 | 8 | `public double averageEarningAssetsOverYear()` | Its earning assets (earningAssets()) averaged over the months the year's flows cover (monthsInYear()): this month's, and those of the sheets filed at the close of the months before it, read from the year of balance sh... |
| 7168 | 6 | `private static double earningLines(double[] filedSheet)` | The eight lines of one filed sheet that earn interest, added: what earningAssets() was when it was filed. |
| 7180 | 4 | `public double costShareOverYear()` | Its staff and branches over the year as a share of what it earned before them (revenue()): the efficiency ratio, about 50-60% at a real bank. |
| 7186 | 10 | `public double[] statementYearToSave()` | The year of statements, for the save: how many are filed, how many lines each, then the ring's months in slot order. |
| 7203 | 11 | `public void restoreStatementYear(double[] in)` | ...and back. |

### its balance sheet (0.7.13) (lines 7215-7309)

| line | len | member | says |
|---:|---:|---|---|
| 7230 | 12 | **type** `public enum Sheet` | THE LINES OF ITS BALANCE SHEET, as the model books it (THE THREE STATEMENTS): what totalAssets() and totalLiabilities() sum, line by line, the allowance negative, and equity() the residual; then the two deposits it co... |
| 7268 | 30 | `public double sheet(Sheet line)` | A line of its balance sheet as it stands: its reserves at the central bank (the cash it is not borrowing; its placements abroad came home to the central bank in 0.7.0); what the businesses owe it outside the insured m... |
| 7305 | 1 | `public double sheetResidual()` | What its lines leave unexplained: the asset lines, less the liability lines, less equity. |
| 7308 | 1 | `public double yearAgoResidual()` | ...and the same of the sheet a year ago; nothing when none is on file. |

### when the lines do not add up (BI1, 2026-11-20) (lines 7310-7434)

| line | len | member | says |
|---:|---:|---|---|
| 7322 | 3 | `public static boolean addsUp(double residual, double size)` | Whether a residual is within what MoneyAudit.tolerance() allows a book of this size; a residual or a size that is not a finite number is not, so the page says so rather than hiding it. |
| 7327 | 1 | `public double sheetSize()` | The size of the sheet the lines are read against: every line's magnitude, each carrying its own rounding into the sum (the allowance is negative on the page). |
| 7330 | 1 | `public double yearAgoSheetSize()` | ...the sheet a year ago; nothing when none is on file. |
| 7333 | 1 | `public boolean sheetAddsUp()` | True when its lines add up within MoneyAudit.tolerance() of the sheet's size: the page's "Its lines do not add up" is its opposite. |
| 7336 | 1 | `public boolean yearAgoSheetAddsUp()` | ...and the sheet a year ago; true when none is on file, which the page has nothing to say of. |
| 7338 | 6 | `private static double sizeOf(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7346 | 1 | `public double liabilitiesAndEquity()` | The other side of the sheet: its liabilities and its equity together. |
| 7349 | 1 | `public double yearAgoLiabilitiesAndEquity()` | ...and a year ago; nothing when none is on file. |
| 7351 | 6 | `private static double residual(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7368 | 10 | `private void fileSheet()` |  |
| 7380 | 1 | `public boolean knowsYearAgo()` | True when the sheet a year before this one is on file: a year played in this build, or a save that carried one. |
| 7383 | 3 | `public double yearAgo(Sheet line)` | A line of the sheet a year before this one; nothing when none is on file. |
| 7388 | 3 | `public double yearAgoLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owed it a year ago, outside its insured mortgages and interim financing. |
| 7393 | 4 | `public double yearAgoInterimToSector(int sector)` | ...and its interim financing then. |
| 7399 | 11 | `public double[] sheetYearToSave()` | The year of sheets, for the save: how many are filed, the lines and the sectors each holds, then the ring's months in slot order. |
| 7417 | 17 | `public void restoreSheetYear(double[] in)` | ...and back. |

### its rates, in a ladder (lines 7435-7487)

| line | len | member | says |
|---:|---:|---|---|
| 7451 | 22 | **type** `public record Ladder(double policy, double savers, double saversChose, double saversShare, double fundingPo...` | THE LADDER OF ITS RATES at one policy rate, read at one moment: the policy rate; what savers were paid, the rate the bank chose, the share of the policy rate its funding asks it to pass on and the funding position tha... |
| 7457 | 1 | `public double saversOverPolicy()` _(in Bank.Ladder)_ | Savers' rate less the policy rate: under it by the bank's margin on a deposit. |
| 7459 | 1 | `public double transferOverPolicy()` _(in Bank.Ladder)_ | The funds-transfer price over the policy rate: the window's penalty on its share, and the term premium. |
| 7461 | 1 | `public double primeOverTransfer()` _(in Bank.Ladder)_ | Prime over the funds-transfer price: the running costs, the expected loss and the capital charge. |
| 7463 | 1 | `public double parts()` _(in Bank.Ladder)_ | The four parts added up in prime's own order - which is prime. |
| 7465 | 1 | `public double overPrime(double rate)` _(in Bank.Ladder)_ | A borrower's rate over prime: the step each borrower's rung is labelled with - its own risk, or for the carry trade the costs it does not carry. |
| 7467 | 1 | `public double mortgageTransferOverPolicy()` _(in Bank.Ladder)_ | An insured mortgage's money over the policy rate: the window's penalty on its share, and the ten-year term premium. |
| 7469 | 1 | `public double mortgageOverTransfer()` _(in Bank.Ladder)_ | An insured mortgage's rate over its money: running the bank, and the capital its leverage requirement ties up (round 2). |
| 7471 | 1 | `public double mortgageRunning()` _(in Bank.Ladder)_ | ...the first of those two: what running the bank adds to an insured mortgage (0.7.33; the Bank tab worked it out until then), so its money, this and mortgageCapital add up to mortgage. |
| 7475 | 12 | `public Ladder ladder(double policyAnnual)` | The ladder at this policy rate. |

### in words (lines 7488-7559)

| line | len | member | says |
|---:|---:|---|---|
| 7503 | 32 | `public String status()` | THE BANK'S STATE IN ONE SENTENCE, with the figure that decides it: the first thing the Bank tab says. |
| 7537 | 22 | `public String targetReason()` | Why its capital target is what it is, in words: the cap, its worst year, or the standard buffer and why. |

### what its book weighs (lines 7560-7602)

| line | len | member | says |
|---:|---:|---|---|
| 7563 | 1 | **type** `public enum Book` | The eight things on its books that capacity weighs: the four it lends on, the insured mortgages inside the businesses' (0.7.11), the desk's shares, and since 0.7.12 the businesses' bonds it holds and the weight the bo... |
| 7571 | 1 | **type** `public record WeightRow(Book book, double face, double term, double risk, double weighted)` | One row of what the book weighs: its face; the share of it its remaining term counts for (maturityWeight(), on average over its loans - 1 where nothing runs off); its risk weight; and what it weighs, face x term x risk. |
| 7580 | 17 | `public java.util.List<WeightRow> weightTable()` | Every row, the desk's shares included: the weighted column foots to getWeightedBook(). |
| 7598 | 4 | `private static WeightRow weightRow(Book book, double face, double risk, double weighted)` |  |

### its funding (lines 7603-7634)

| line | len | member | says |
|---:|---:|---|---|
| 7606 | 1 | `public double getHouseholdDeposits()` | What the families have banked with it. |
| 7608 | 1 | `public double getSectorDeposits()` | ...and what the businesses hold in credit. |
| 7620 | 5 | `public void restoreDeposits(double household, double sector)` | The deposit book as the month last set it, put back by the load path (FW2, 2026-10-24; F-S1-1). |
| 7627 | 1 | `public double getPaidInPerBranch()` | What its owners put up when a branch opens, in today's money: PAID_IN_PER_BRANCH, reformed, and struck at the expected price level since 0.7.42 (seedConstants()). |
| 7630 | 1 | `public double localDeposits()` | The city's own savings with it: everything banked, less the world's - all of it gathered since 0.7.19 (depositsGathered()). |
| 7633 | 1 | `public double fundingLimit()` | What its funding would carry: what it gathered, lent LEVERAGE times over - the second of capacity()'s two limits. |

### another branch (lines 7635-7648)

| line | len | member | says |
|---:|---:|---|---|
| 7638 | 1 | `public double capacityAnotherBranchWouldAdd()` | The capacity one more branch would add: the capital it would open with, since 0.7.19 - it brings no deposits the bank does not already reach. |
| 7641 | 1 | `public double runningCostPerBranch()` | What a branch cost to run last month on average: the payroll, the repairs and (since 0.7.19) the operating cost the branches past the charter paid, over the branches standing. |
| 7644 | 4 | `public double feeCover()` | This month's fees against this month's running costs, over every branch: what each branch past the first is held to (0.7.19). |

### how its equity moved (lines 7649-7717)

| line | len | member | says |
|---:|---:|---|---|
| 7669 | 34 | **type** `public record EquityMovement(double opening, double kept, double fromShareholders, double fromCity, double ...` | HOW ITS EQUITY MOVED since the month opened, every cause named: what it kept (net income); capital put in by its shareholders at home and abroad, and by the city in a rescue; the founding settlement, the month the cit... |
| 7675 | 6 | `public double residual()` _(in Bank.EquityMovement)_ | What none of the causes explains. |
| 7683 | 8 | `public double scale()` _(in Bank.EquityMovement)_ | The size of the figures residual() is made of, each as a magnitude: what MoneyAudit.tolerance() reads it against (0.7.54). |
| 7701 | 1 | `public boolean addsUp()` _(in Bank.EquityMovement)_ | True when the causes explain the month's change in equity within MoneyAudit.tolerance() of scale() - the rule of the sheet and its split (addsUp(), BI1) - and the page's "Something moved its equity without telling it"... |
| 7710 | 7 | `public EquityMovement equityMovement()` | The month's movement, as it stands. |

### its equity, in two parts (lines 7718-7836)

| line | len | member | says |
|---:|---:|---|---|
| 7766 | 1 | `public boolean knowsEquitySplit()` | True when this bank has kept its equity in two parts since it was founded; false on a save from before 0.7.13's round 2. |
| 7775 | 4 | `public double paidInThisMonth()` | What its owners and the city put in this month: its offerings at home and abroad, new shares, less shares bought back, and the city's capital in a resolution - and since 0.7.14, less the old owners' paid-in written of... |
| 7792 | 6 | `public double retainedThisMonth()` | ...and everything else that moved its equity this month: its net income, less its dividend, the founding settlement, what its creditors absorbed (before 0.7.14), the treasury's buybacks, an older save's allowance - an... |
| 7800 | 1 | `public double paidInCapital()` | Its paid-in capital as it stands. |
| 7803 | 1 | `public double retainedEarnings()` | Its retained earnings as they stand - the Balance sheet page's, not getRetained()'s month's payout. |
| 7806 | 3 | `public double equitySplitResidual()` | What the parts leave unexplained against equity() - paid in, retained and, since 0.7.14, the city's preferred: nothing when every cause is routed, and nothing when !knowsEquitySplit(). |
| 7811 | 3 | `public double equitySplitSize()` | The size of what the split is read against: the magnitudes of its three parts and of equity, each carrying its own rounding into the sum; nothing when !knowsEquitySplit(). |
| 7816 | 1 | `public boolean equitySplitAddsUp()` | True when the parts add up to equity within MoneyAudit.tolerance() of the split's size (see sheetAddsUp()); true when !knowsEquitySplit(), which the page has nothing to say of. |
| 7819 | 1 | `public double paidInOpening()` | Its paid-in capital at the top of the month, for the save; nothing when !knowsEquitySplit(). |
| 7822 | 1 | `public double retainedOpening()` | ...and its retained earnings. |
| 7829 | 6 | `public void restoreEquitySplit(Double paidIn, Double retained)` | The load path: the two counters at the top of the saved month, after the month's lines are restored (restoreMonthLines()). |

