# Bank.java - 7,654 lines · 559 methods · 84 constants · model

`ham/citybuildersim/Bank.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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

**Uses:** [BankRules](BankRules.md) (16), [BusinessDebtManager](BusinessDebtManager.md) (13), [DebtManager](DebtManager.md) (9), [Sectors](Sectors.md) (7), [Currency](Currency.md) (4), [LargeExposures](LargeExposures.md) (3), [PriceLevel](PriceLevel.md) (3), [Mortgage](Mortgage.md) (3), [Ladder](Ladder.md) (3), [PayTier](PayTier.md) (2), [CentralBank](CentralBank.md) (2), [Equity](Equity.md) (1), [HomeLoan](HomeLoan.md) (1), [TreasuryFund](TreasuryFund.md) (1), [Debt](Debt.md) (1), [MoneyAudit](MoneyAudit.md) (1)

**Used by (94):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankPanel](BankPanel.md), [BankRules](BankRules.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankStanceCheck](BankStanceCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BusinessDebtManager](BusinessDebtManager.md), [BusinessInvestment](BusinessInvestment.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CentralBankCheck](CentralBankCheck.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [Danger](Danger.md), [DataSave](DataSave.md), [DebtManager](DebtManager.md), [DebtStatistics](DebtStatistics.md), [EquityCheck](EquityCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FinancesScreen](FinancesScreen.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [FormatsCheck](FormatsCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [Household](Household.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [Inbox](Inbox.md), [InterestAbroadCheck](InterestAbroadCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LongPlaytest](LongPlaytest.md), [MarketCheck](MarketCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Mortgage](Mortgage.md), [MortgageCheck](MortgageCheck.md), [Motoring](Motoring.md), [NewUnitCheck](NewUnitCheck.md), [OutsideCheck](OutsideCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [QuarryingCheck](QuarryingCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorStatements](SectorStatements.md), [ShortSellingCheck](ShortSellingCheck.md), [SummaryScreen](SummaryScreen.md), [TimeSkipReport](TimeSkipReport.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 88 | · the dials |
| 207 | · what a dollar of book WEIGHS |
| 303 | · the position |
| 358 | · the month's working |
| 417 | · the month |
| 629 | THE CORPORATE BONDS IT HOLDS (0.7.12) |
| 720 | · carry |
| 780 | WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) |
| 873 | · the four parts |
| 1027 | THE BANK PRICES CONCENTRATION (0.7.12) |
| 1390 | · what the four parts remember |
| 1634 | · the arithmetic |
| 1664 | THE TRADING DESK |
| 1742 | · the desk held to its capital (0.7.8) |
| 2379 | THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED |
| 3008 | · the flows |
| 3150 | THE CITY'S PAPER CHANGES HANDS (0.7.1) |
| 3535 | FEES (0.7.7) |
| 3610 | THE FUNDING SIDE |
| 4037 | · · SPLIT THREE WAYS, NOT TWO, AND IT USED TO LOSE MONEY. |
| 4086 | WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. |
| 4236 | THE THREE STATEMENTS |
| 4348 | · tax |
| 4473 | · LAST MONTH, KEPT ON PURPOSE |
| 4626 | THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) |
| 4705 | · the allowance |
| 4984 | · what it holds |
| 5126 | · the leverage ratio (0.7.11, round 2) |
| 5210 | · what it does with profit |
| 5249 | · the capital plan (BKH1) |
| 5414 | · its own shares |
| 5580 | · what it lends |
| 5739 | · the save |
| 5946 | · reading |
| 5973 | THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) |
| 6241 | · a branch whose fees do not cover it is closed (0.7.19) |
| 6710 | WHAT THE BANK TAB READS (0.7.9) |
| 6742 | · the interest, by who paid it |
| 6779 | · what moved it between two presses |
| 6816 | · its year of statements |
| 7033 | · its balance sheet (0.7.13) |
| 7128 | · when the lines do not add up (BI1, 2026-11-20) |
| 7253 | · its rates, in a ladder |
| 7306 | · in words |
| 7378 | · what its book weighs |
| 7421 | · its funding |
| 7453 | · another branch |
| 7467 | · how its equity moved |
| 7536 | · its equity, in two parts |

## Enum constants

| line | constant | says |
|---:|---|---|
| 5219 | `Bank.Payout.NO_BANK` |  |
| 5219 | `Bank.Payout.FAILED` |  |
| 5219 | `Bank.Payout.UNDER_MINIMUM` |  |
| 5219 | `Bank.Payout.REBUILDING` |  |
| 5219 | `Bank.Payout.PAYING` |  |
| 5219 | `Bank.Payout.RETURNING` |  |
| 6829 | `Bank.Line.INTEREST` |  |
| 6829 | `Bank.Line.FROM_BUSINESSES` |  |
| 6829 | `Bank.Line.FROM_HOUSEHOLDS` |  |
| 6829 | `Bank.Line.FROM_CITY` |  |
| 6829 | `Bank.Line.FROM_CARRY` |  |
| 6829 | `Bank.Line.FROM_RESERVES` |  |
| 6829 | `Bank.Line.DISCOUNT` |  |
| 6830 | `Bank.Line.SAVERS` |  |
| 6830 | `Bank.Line.WINDOW` |  |
| 6830 | `Bank.Line.NET_INTEREST` |  |
| 6831 | `Bank.Line.FEES` |  |
| 6831 | `Bank.Line.ACCOUNT_FEES` |  |
| 6831 | `Bank.Line.LOAN_FEES_PAID` |  |
| 6831 | `Bank.Line.LOAN_FEES_OWED` |  |
| 6832 | `Bank.Line.PROVISIONS` |  |
| 6832 | `Bank.Line.WRITE_OFFS` |  |
| 6832 | `Bank.Line.TRADING` |  |
| 6832 | `Bank.Line.PAPER_GAINS` |  |
| 6832 | `Bank.Line.REVENUE` |  |
| 6833 | `Bank.Line.COSTS` |  |
| 6833 | `Bank.Line.PAYROLL` |  |
| 6833 | `Bank.Line.UPKEEP` |  |
| 6833 | `Bank.Line.PRE_TAX` |  |
| 6833 | `Bank.Line.TAX` |  |
| 6833 | `Bank.Line.NET` |  |
| 6834 | `Bank.Line.DIVIDENDS` |  |
| 6834 | `Bank.Line.BUYBACKS` |  |
| 6834 | `Bank.Line.ISSUED` |  |
| 6834 | `Bank.Line.RETAINED` |  |
| 6835 | `Bank.Line.BOOK` |  |
| 6835 | `Bank.Line.EQUITY` |  |
| 6837 | `Bank.Line.FROM_BONDS` | 0.7.12's: the coupons on its bonds, its underwriting fees and its gains on bonds. |
| 6837 | `Bank.Line.UNDERWRITING` |  |
| 6837 | `Bank.Line.BOND_GAINS` |  |
| 6838 | `Bank.Line.WHOLESALE_ABROAD` |  |
| 7049 | `Bank.Sheet.RESERVES` |  |
| 7049 | `Bank.Sheet.BUSINESS_LOANS` |  |
| 7049 | `Bank.Sheet.INTERIM` |  |
| 7049 | `Bank.Sheet.MORTGAGES` |  |
| 7049 | `Bank.Sheet.FAMILIES` |  |
| 7049 | `Bank.Sheet.CARRY` |  |
| 7049 | `Bank.Sheet.CITY_PAPER` |  |
| 7049 | `Bank.Sheet.BONDS` |  |
| 7049 | `Bank.Sheet.ALLOWANCE` |  |
| 7049 | `Bank.Sheet.DESK` |  |
| 7050 | `Bank.Sheet.ASSETS` |  |
| 7051 | `Bank.Sheet.DEPOSIT_FUNDING` |  |
| 7051 | `Bank.Sheet.WINDOW` |  |
| 7051 | `Bank.Sheet.FOREIGN_DEPOSITS` |  |
| 7051 | `Bank.Sheet.DESK_SHORT` |  |
| 7051 | `Bank.Sheet.UNEARNED_DISCOUNT` |  |
| 7052 | `Bank.Sheet.LIABILITIES` |  |
| 7053 | `Bank.Sheet.EQUITY` |  |
| 7054 | `Bank.Sheet.HOUSEHOLD_DEPOSITS` |  |
| 7054 | `Bank.Sheet.SECTOR_DEPOSITS` |  |
| 7055 | `Bank.Sheet.PAID_IN` |  |
| 7055 | `Bank.Sheet.RETAINED` |  |
| 7057 | `Bank.Sheet.PREFERRED` | The city's preferred at par (0.7.14): equity's third part, beside paid in and retained. |
| 7058 | `Bank.Sheet.WHOLESALE_ABROAD` |  |
| 7058 | `Bank.Sheet.WINDOW_INTEREST_DUE` |  |
| 7381 | `Bank.Book.BUSINESSES` |  |
| 7381 | `Bank.Book.CITY` |  |
| 7381 | `Bank.Book.FAMILIES` |  |
| 7381 | `Bank.Book.CARRY` |  |
| 7381 | `Bank.Book.DESK` |  |
| 7381 | `Bank.Book.MORTGAGES` |  |
| 7381 | `Bank.Book.BONDS` |  |
| 7381 | `Bank.Book.CONCENTRATION` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 97 | `Bank.LEVERAGE` | `6` | How many times its deposits the bank will lend. |
| 126 | `Bank.CAPITAL_RATIO` | `.08` | Equity a bank must hold against its risk-weighted book. |
| 156 | `Bank.LEVERAGE_RATIO_MIN` | `.03` | Equity a bank must hold against everything it has lent, whatever that weighs: 3%, Basel III's leverage ratio (0.7.11, round 2). |
| 202 | `Bank.PAID_IN_PER_BRANCH` | `32_000 * PriceLevel.FACTOR` | What the shareholders put up when a branch opens. |
| 230 | `Bank.RISK_CITY` | `.20` | The city cannot default on its own paper. |
| 233 | `Bank.RISK_BUSINESS` | `1.00` | A business can be restructured, and in this game regularly is. |
| 236 | `Bank.RISK_HOUSEHOLD` | `1.00` | ...and a family can be discharged. |
| 252 | `Bank.RISK_CARRY` | `1.00` | A foreign carry borrower, against the risk weights above. |
| 269 | `Bank.RISK_INSURED_MORTGAGE` | `0.0` | An insured mortgage (0.7.11): 0%. |
| 272 | `Bank.RISK_UNINSURED_MORTGAGE` | `0.35` | An uninsured home mortgage (HO1): 35%, OSFI's Capital Adequacy Requirements (2027) chapter 4, Table 10, the weight of a residential mortgage in the 70-80% loan-to-value band that a buyer putting 20% down starts in. |
| 275 | `Bank.SHORTEST_WEIGHT` | `.40` | What a loan repaying tomorrow weighs against one repaying never. |
| 278 | `Bank.LONG_TERM_MONTHS` | `60` | Months of remaining term at which a loan weighs its full amount. |
| 293 | `Bank.EASY_STRAIN` | `.80` | How much of its capacity the bank lends before it counts itself full: the carry trade is lent only the room below it. |
| 846 | `Bank.BASE_LOSS_RATE` | `.004` | What a sound loan is expected to lose a year through the cycle, as a share of the book: 0.4%, about what Canada's big banks provision for credit losses in a normal year (RBC, 2025). |
| 849 | `Bank.HOME_LOSS_RATE` | `.001` | What an uninsured home mortgage is expected to lose a year (HO1): a probability of default near 0.5% times a loss given default near 20%, so 0.1%, where an insured loan's loss is the insurer's. |
| 852 | `Bank.LOSS_WATCH` | `2` | How many times BASE_LOSS_RATE a year of provisions runs at before the Bank tab's CREDIT LOSSES is a warning: twice what a sound book loses (0.7.33; the screen's own literal until then). |
| 855 | `Bank.COST_WINDOW_MONTHS` | `12` | Months of payroll and upkeep the running costs are measured over: a year, so one month's building bill is not a price. |
| 858 | `Bank.PRIME_TERM_MONTHS` | `BusinessDebtManager.LOAN_TERM_MONTHS` | The term prime is struck at: a business loan's, BusinessDebtManager.LOAN_TERM_MONTHS, which takes the short end's term premium. |
| 871 | `Bank.MIN_MARGIN` | `.01` | The least a lender takes for writing the loan at all. |
| 1098 | `Bank.IRB_CONFIDENCE` | `.999` | The confidence the IRB capital is struck at: 99.9% of years, BCBS (2006) paragraph 272. |
| 1101 | `Bank.IRB_CORRELATION_HIGH` | `.24` | The IRB corporate correlation for the soundest firms: 24%, BCBS (2006) paragraph 272. |
| 1104 | `Bank.IRB_CORRELATION_LOW` | `.12` | ...and for the riskiest: 12%, the same paragraph. |
| 1107 | `Bank.IRB_CORRELATION_DECAY` | `50` | How fast the correlation falls from the one to the other as the default rate rises: the 50 in exp(-50 x PD), the same paragraph. |
| 1110 | `Bank.IRB_MATURITY_YEARS` | `2.5` | The effective maturity of a corporate exposure under the foundation IRB approach: 2.5 years, BCBS (2006) paragraph 318 - where the maturity adjustment reads 1 / (1 - 1.5 b). |
| 1113 | `Bank.IRB_MATURITY_A` | `.11852` | The maturity adjustment's slope, b(PD) = (0.11852 - 0.05478 ln PD)^2: its constant, BCBS (2006) paragraph 272. |
| 1116 | `Bank.IRB_MATURITY_B` | `.05478` | ...and its log coefficient, the same paragraph. |
| 1131 | `Bank.SECTOR_CORRELATION_MULTIPLIER` | `1.25` | HOW MUCH MORE CORRELATED THE FIRMS OF ONE INDUSTRY ARE than the IRB's corporate correlation, which is struck for a book spread across every industry: 1.25, the asset value correlation multiplier Basel III applies to e... |
| 1159 | `Bank.IRB_QUANTILE` | `inverseNormal(IRB_CONFIDENCE)` | The standard normal quantile at IRB_CONFIDENCE, G(0.999) in the IRB formula: struck once. |
| 1319 | `Bank.CARD_NEUTRAL_RATE` | `.2135` | Bank of Canada card APR at a neutral policy rate (S2, spec-credit-housing); source, transformations and free-at-source notice: tools/world/ATTRIBUTION.txt, Credit-card rate (CRL2). |
| 1321 | `Bank.CARD_SPREAD` | `CARD_NEUTRAL_RATE - DebtManager.NEUTRAL_RATE - BASE_LOSS_RATE -(CAPITAL_RATIO...` | Spread over a sound bank's neutral household line, before borrower risk. |
| 1324 | `Bank.CARD_RATE_CAP` | `.35` | Canada's criminal APR ceiling, effective January 2025 (S29). |
| 1326 | `Bank.CARD_MINIMUM` | `.03` | Issuers' common Canadian minimum (FCAC, S5). |
| 1328 | `Bank.CARD_MIN_PRINCIPAL` | `.01` | Principal paid alongside the interest when that exceeds the percentage minimum. |
| 1330 | `Bank.CARD_SHOCK_CHANCE` | `1.0 / 6` | Estimated unexpected expenses: two in a year. |
| 1332 | `Bank.CARD_SHOCK_MONTHS` | `.75` | Estimated unexpected bill in months of take-home. |
| 1334 | `Bank.CARD_PAYDOWN` | `.12` | Estimated spare income used for additional repayment. |
| 1336 | `Bank.CARD_CURE` | `.15` | Estimated share of late balances catching up each month. |
| 1338 | `Bank.CARD_CHARGE_OFF_MONTHS` | `12 * 2.85 / 3.82` | Stock/hazard equivalent of Fed 3.82% charge-offs / 2.85% delinquency (S3). |
| 1340 | `Bank.CARD_BOTTOM_ACCESS` | `.60` | Estimated lender acceptance in the bottom tier. |
| 1342 | `Bank.CARD_OTHER_ACCESS` | `.95` | Estimated lender acceptance above the bottom tier. |
| 1680 | `Bank.RISK_EQUITY` | `1.50` | What a dollar of shares on the desk weighs against capital. |
| 2040 | `Bank.RESOLUTION_EXIT_BUFFER` | `1.5` | How far above the required ratio a rescued bank comes out. |
| 2238 | `Bank.DOMESTIC_CAPITAL_SCALE` | `400_000 * PriceLevel.FACTOR` | Deposits at which half of new bank capital is found at home. |
| 2451 | `Bank.PREFERRED_MIN_SHARE` | `.01` | The least preferred the bank asks for, of its risk-weighted assets: 1%, TARP's "not less than 1% of its risk-weighted assets". |
| 2454 | `Bank.PREFERRED_MAX_SHARE` | `.03` | ...and the most: 3%, TARP's "not more than ... |
| 2457 | `Bank.PREFERRED_RATE` | `.05` | The preferred's dividend, a year, until its fifth anniversary: 5%, TARP's "cumulative dividends at a rate of 5% per annum until the fifth anniversary". |
| 2460 | `Bank.PREFERRED_STEP_RATE` | `.09` | ...and after it: 9%, TARP's "thereafter at a rate of 9% per annum". |
| 2463 | `Bank.PREFERRED_STEP_MONTHS` | `60` | The months to the step: the fifth anniversary. |
| 2466 | `Bank.PREFERRED_CONSENT_MONTHS` | `36` | The months the city's consent binds - no buyback, no rise in the common dividend a share: three years, TARP's "until the third anniversary". |
| 2469 | `Bank.PREFERRED_REDEEM_MONTHS` | `36` | When a block is redeemed whole: its third anniversary, the first TARP's term sheet allows it from anything but new common ("may not be redeemed for a period of three years ... |
| 2472 | `Bank.WARRANT_SHARE` | `.15` | The warrants' reach, of the preferred's amount: 15%, TARP's "aggregate market price equal to 15% of the Senior Preferred amount". |
| 2475 | `Bank.WARRANT_TERM_MONTHS` | `120` | The warrants' term, in months: ten years, TARP's. |
| 3564 | `Bank.ACCOUNT_FEE` | `.012 * PriceLevel.FACTOR` | A month's account fee on every housed household, in founding thousands: $12, the middle of what an everyday chequing account costs a month at Canada's big banks ($10-15, 2025). |
| 3567 | `Bank.LOAN_FEE` | `.01` | The fee on new lending, a share of the principal: one per cent, a typical arrangement fee on a commercial loan. |
| 3722 | `Bank.BUSINESS_COLLATERAL_HAIRCUT` | `.30` | Secured business/mortgage loan haircut: BoC SLF secured business loans; ELA mortgages (CBK3 notes). |
| 3724 | `Bank.HOUSEHOLD_COLLATERAL_HAIRCUT` | `.85` | Unsecured household loan haircut: BoC SLF's unsecured consumer portfolio. |
| 3726 | `Bank.GOVERNMENT_COLLATERAL_HAIRCUT` | `.05` | Government paper haircut: the Fed's conservative long-duration Treasury margin. |
| 3728 | `Bank.WINDOW_COLLATERAL_SHARE` | `1` | The window's maximum share of collateral after haircuts. |
| 3730 | `Bank.WHOLESALE_TERM_MONTHS` | `12` | Replacement wholesale funding has a one-year term, qualifying as stable funding under NSFR. |
| 3732 | `Bank.WHOLESALE_CAPITAL_SPREAD` | `1.05` | What foreign lenders add to the bank's term quote for each point its capital ratio stands under its target: 1.05 points a point, the IMF's measure of how much a bank's funding cost falls per point of regulatory capita... |
| 3735 | `Bank.LOAN_STABLE_SHARE` | `.85` | Basel NSFR required stable funding for ordinary performing long loans. |
| 3737 | `Bank.MORTGAGE_STABLE_SHARE` | `.65` | Basel NSFR required stable funding for low-risk residential mortgages. |
| 3739 | `Bank.GOVERNMENT_STABLE_SHARE` | `.05` | Basel NSFR required stable funding for Level 1 government paper. |
| 3741 | `Bank.HOUSEHOLD_STABLE_SHARE` | `.95` | Basel NSFR available stable funding from stable retail deposits. |
| 3743 | `Bank.BUSINESS_STABLE_SHARE` | `.50` | Basel NSFR available stable funding from short non-financial corporate deposits. |
| 4143 | `Bank.DEPOSIT_SHARE_FLUSH` | `.35` | The share of the policy rate a bank flush with reserves passes to its savers: about a third, because its next deposit only earns the policy rate at the central bank less the cost of the account - set so that this bank... |
| 4146 | `Bank.DEPOSIT_SHARE_AT_WINDOW` | `.90` | ...and the share a bank funding at the window passes on: nine-tenths, because every deposit it finds saves it the window's rate, so it pays close to the policy rate for one - the way banks short of funding bid for it ... |
| 4149 | `Bank.DEPOSIT_RATE_SPEED` | `1.0 / 6` | How far from last month's rate toward the one its funding asks for the bank moves in a month: a sixth, so most of a move reaches savers inside a year and none of it in a single step. |
| 4708 | `Bank.SECTOR_WATCH_LEVERAGE` | `BusinessDebtManager.MAX_LOAN_TO_ASSETS` | Risk-staging reference at the original 90% business loan/assets ceiling. |
| 4712 | `Bank.HOUSEHOLD_BOOK` | `"Households"` | The key the families' book is saved and shown under, beside the sectors' names. |
| 4987 | `Bank.CONSERVATION_BUFFER` | `.025` | The least buffer a bank holds over the minimum: the Basel III capital conservation buffer, 2.5% of risk-weighted assets (BCBS, December 2010). |
| 5005 | `Bank.BUFFER_BEFORE_L8` | `0` | The least buffer a bank holds over the minimum before Basel III (L8): none was required, so its buffer is its worst year alone (BIS, 12 Sep 2010: the conservation buffer is Basel III's). |
| 5021 | `Bank.MANAGEMENT_CUSHION` | `.025` | How far over its target a bank runs before it calls its capital surplus: 2.5 points, the gap between the ~13.5% Canada's big banks held and the 11% OSFI expected of them (June 2026). |
| 5024 | `Bank.YEAR_MONTHS` | `12` | A year, in months: the loss record's window, the dividends' and buybacks' "over the year", and how long an excess takes to return. |
| 5115 | `Bank.MAX_BUFFER` | `.085` | The most buffer a bank holds over the minimum, however bad a year it has seen: 8.5 points, the whole Basel III stack - the 2.5-point conservation buffer, a countercyclical buffer at its 2.5-point ceiling and the 3.5-p... |
| 5213 | `Bank.PAYOUT_IN_BAND` | `.45` | The share of its profit after tax a bank inside its band pays its owners: 45%, inside the 40-50% payout range Canada's big banks target; RBC paid 43% of its 2025 earnings. |
| 5216 | `Bank.EXCESS_PAYOUT_MONTHS` | `YEAR_MONTHS` | How many months a bank over the top of its band takes to return the excess: a year, the term of a normal-course issuer bid on the TSX. |
| 5280 | `Bank.RESTORATION_MONTHS` | `12` | The monthly closes in a row at or over its minimum that end a bank's capital plan: a year, the four quarters a restoration plan is guaranteed over (12 USC 1831o(e)(2)(C)). |
| 5502 | `Bank.OWN_ISSUE_DEAD_BAND` | `1e-9` | How far under its target, as a share of it, the bank must be before it issues its own shares: a billionth - rounding, not a rule - so a buyback that stopped exactly on the target does not turn into an issue on the las... |
| 5583 | `Bank.RATIONED_GROWTH` | `.01` | A borrower's debt may grow this much a month halfway between the minimum and the target: 1%, the top of the 0-1% a month Jerus's brief gave a bank short of capital; nothing at the minimum, no limit at the target (lend... |
| 5832 | `Bank.CAPITAL_RECORD` | `3 + 4 * YEAR_MONTHS` | The capital record's length before the capital plan's three (BKH1). |
| 6066 | `Bank.CUSTOMERS_PER_BRANCH` | `16_000` | The customers one branch serves: 16,000, TD's clients per branch - "approximately 16 million clients in Canadian Personal and Business banking" through "more than 1,000 branches" (TD, corporate information, as of Apri... |
| 7062 | `Bank.SHEET_ASSETS` | `{ Sheet.RESERVES, Sheet.BUSINESS_LOANS, Sheet.INTERIM, Sheet.MORTGAGES, Sheet...` | The asset lines, in the page's order: they sum to totalAssets(). |
| 7066 | `Bank.SHEET_LIABILITIES` | `{ Sheet.DEPOSIT_FUNDING, Sheet.WINDOW, Sheet.FOREIGN_DEPOSITS, Sheet.DESK_SHO...` | ...and the liability lines: they sum to totalLiabilities(). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 75 | `private final BankRules rules` |  |
| 78 | `private final LargeExposures largeExposures` | Its borrowers and connected groups, and the large-exposure limit held against its Tier 1 capital, its equity with the city's preferred (LE1). |
| 205 | `private double paidInPerBranch` | The same, in today's money - struck at the expected price level since 0.7.42 (seedConstants(), from Game.restrikeMoneyConstants()). |
| 305 | `private double cash` |  |
| 306 | `private double branches` |  |
| 307 | `private double deposits` |  |
| 310 | `private double householdDeposits` | The two halves of that, because they are paid separately. |
| 311 | `private double sectorDeposits` |  |
| 314 | `private double sectorBook` | What is lent out, by whom it is owed. |
| 315 | `private double cityBook` |  |
| 316 | `private double householdBook` |  |
| 324 | `private double mortgageBook` | The insured mortgages inside sectorBook (0.7.11): part of what the businesses owe, weighed at RISK_INSURED_MORTGAGE rather than RISK_BUSINESS, so the weight table shows them as their own row. |
| 325 | `private double mortgageWeighted` |  |
| 337 | `private double homeMortgageBook` | The households' home mortgages inside householdBook (HO1), the insured ones apart: the whole of them and the insured part of that, so what the cards and lines hold is householdBook less the first (getCardBook()). |
| 338 | `private double insuredHomeMortgageBook` |  |
| 346 | `private final double[] loansBySector` | ...and what the businesses owe it sector by sector, in Sectors.KEYS order, with the interim financing (InterimLoan) apart (0.7.13): the Balance sheet page's detail, set by Game.refreshBank() from the same loans sector... |
| 347 | `private final double[] interimBySector` |  |
| 348 | `private double interimBook` |  |
| 351 | `private double insuranceClaims` | What the treasury paid it this month on insured mortgages the month's defaults wrote down (0.7.11): cash for a claim on its book, so no income and no loss. |
| 354 | `private double sectorWeighted` | The same three, weighted for risk and remaining term. |
| 355 | `private double cityWeighted` |  |
| 356 | `private double householdWeighted` |  |
| 360 | `private double interestEarned` |  |
| 361 | `private double writeOffs` |  |
| 362 | `private double payroll` |  |
| 363 | `private double upkeep` |  |
| 364 | `private double lentToHouseholds` |  |
| 365 | `private double repaidByHouseholds` |  |
| 366 | `private double fundingCost` |  |
| 369 | `private double windowOwedCost` | The part on the actual advance still held past the active tranche, saved with the month's statement lines. |
| 371 | `private double windowPastDueCost` | BWP1: the past-due increment on the window principal owed past its tranche, inside windowFundingCost. |
| 414 | `private double placementIncome` | WHAT ITS SPARE CASH EARNS: THE POLICY RATE, AT THE CENTRAL BANK (0.7.0). |
| 415 | `private double openingEquity` |  |
| 429 | `private double carryBook` | The fourth book: what foreigners have borrowed to take abroad. |
| 430 | `private double carryLent, carryRepaid, carryInterest` |  |
| 649 | `private double bondBook` | What its bonds cost it, less what defaults took: their carrying value, on its book. |
| 651 | `private double bondWeighted` | ...weighed as loans to their issuers. |
| 653 | `private double bondFace` | ...and their face. |
| 655 | `private double bondGains, underwritingFees, interestFromBonds` | The month's gain on bonds sold or repaid over what they cost it, its underwriting fees, and its coupons. |
| 1194 | `private final java.util.Map<String, Exposure> exposures` |  |
| 1195 | `private final java.util.Map<String, Double> concentrationMarginal` |  |
| 1196 | `private double concentrationHerfindahl, concentrationAddOn, concentrationExposure` |  |
| 1393 | `private double lastWindowShare` | The funding blend and the running-cost rate, struck at the last close. |
| 1394 | `private double lastRunningCost` |  |
| 1400 | `private final double[] costRing` | The record the running costs are struck from: a year of payroll and upkeep beside the book they served, in rings indexed by closed months. |
| 1401 | `private final double[] costBookRing` |  |
| 1402 | `private int pricedMonths` |  |
| 1494 | `private double lastCostOfFunds` | What money cost this bank over the month that just closed. |
| 1683 | `private double securities` | The desk's inventory, at the exchange's mark. |
| 1691 | `private double tradingIncome` | The trading result so far this month: cash from what it sold less cash for what it bought, plus the change in what it holds at the mark, plus the dividends its inventory was paid. |
| 1703 | `private double markChange` | The part of the trading result that is the re-mark: every change in what the inventory is carried at this month, summed. |
| 1879 | `private double foreignDeposits` |  |
| 1917 | `private double hotMoneyIn, hotMoneyOut` |  |
| 1989 | `private boolean inResolution` | Failed, and not yet put back on its feet. |
| 1990 | `private int failures` |  |
| 1999 | `private double shortfallThisMonth, shortfallLifetime` | THE HOLE WHEN IT FAILED (0.7.14): its equity below nothing the month it went under, this month's and over its life - what the city's resolution then pays, with the capital to reopen. |
| 2018 | `private double resolutionLossThisMonth` | ONE FIELD WAS BEING ASKED TO BE A FLOW AND A STOCK. |
| 2019 | `private double resolutionLossLifetime` |  |
| 2250 | `private double domesticCapitalScale` | The same, in today's money. |
| 2328 | `private double dividendsPaid` |  |
| 2487 | `double par` |  |
| 2488 | `double arrears` |  |
| 2489 | `int issued` |  |
| 2490 | `double capPerShare` |  |
| 2491 | `double warrantShares` |  |
| 2492 | `double strike` |  |
| 2493 | `int warrantsExpire` |  |
| 2494 | `boolean warrantsOut` |  |
| 2526 | `private final java.util.List<Preferred> preferred` |  |
| 2530 | `private int month` | The city's month, for the preferred's anniversaries: set by Game at the top of each month and on load. |
| 2533 | `private double preferredIn, preferredOut, preferredDividendsThisMonth, preferredAccruedThisMonth` | The month's causes (0.7.14), cleared at startMonth(), saved with the month's lines. |
| 2534 | `private double warrantsBoughtBackThisMonth, ownersWiped, preferredCancelled` |  |
| 2536 | `private double preferredDividendsLifetime, preferredRedeemedLifetime, warrantsBoughtBackLifetime` | ...and over its life. |
| 2539 | `private double repaymentRaisedThisMonth, repaymentRaisedLifetime` | What its offerings of new common raised to repay the city, this month and over its life, and the months a repayment - a due block, or the warrants - was left part-paid because the public did not take the whole. |
| 2540 | `private int repaymentShortLifetime` |  |
| 2914 | `private double capitalInjected` |  |
| 2915 | `private double capitalFromHome` |  |
| 2916 | `private double bailoutReceived` |  |
| 2917 | `private double foundingSettlement` |  |
| 2989 | `private double branchesCapitalised` |  |
| 3021 | `private double internalInterest` |  |
| 3165 | `private double paperGains` | The gain or loss on the city's paper that changed hands this month. |
| 3168 | `private double paperBoughtFromHouseholds` | What the desk paid households for their paper this month: money leaving the pools for a household, which MoneyAudit declares. |
| 3175 | `private double paperBoughtFromFirms` | ...and what it paid the businesses for theirs (EM1): a company asks its till for the cushion and the buyback it bids for, and what its dollars abroad cannot cover it raises by selling the city's paper to the desk (Out... |
| 3178 | `private double paperSoldToCentralBank, paperBoughtFromCentralBank` | What the central bank paid it for paper this month, and what it paid the central bank. |
| 3192 | `private double unearnedDiscount` | THE UNEARNED DISCOUNT (0.7.1): the part of what the bank paid under face for the city's paper it has not yet accreted into income, carried as a liability against the book - so equity does not jump by the discount the ... |
| 3363 | `private double discountRestruck` | The month's gain or loss from the pooled discount being re-struck: a cause of the equity's movement, routed to retained earnings and outside getPaperGains(). |
| 3367 | `private double buybackGains` | Gains less losses on paper the treasury bought back, over the city's life. |
| 3434 | `private double homeLent, homeRepaid, homeInterest, homeWrittenOff` | THE HOME MORTGAGES' MONTH (HO1): the families' home loans have their own counters beside the cards', because the money audit and the Bank tab read the cards' flows as the cards (getLentToHouseholds() and getRepaidByHo... |
| 3502 | `private double upkeepPerLater` | This month's operating cost a later branch carries, and whether the month's operating cost left the charter out. |
| 3503 | `private boolean charterExempt` |  |
| 3532 | `private double operatingCost` | The branches' operating cost this month, inside getUpkeep(): what leaves the audited pools rather than reaching the builders. |
| 3570 | `private double accountFeeBase` | ACCOUNT_FEE in today's unit - reseeded and reformed with the other money constants, and struck at the expected price level since 0.7.42. |
| 3579 | `private double accountFees, loanFeesPaid, loanFeesOwed` | The month's fees: accounts, loans paid in cash (a business's), and loans added to what is owed (a household's). |
| 3589 | `private double customers` | The households paying this month's account fee (0.7.19): the bank's customers, whom its branches share. |
| 3633 | `private double depositRate` |  |
| 3634 | `private double depositInterestToHouseholds` |  |
| 3635 | `private double depositInterestToSectors` |  |
| 3645 | `private double depositInterestToForeign` | ...and what the hot money is paid for parking here. |
| 3653 | `private boolean depositPayoutHeld` |  |
| 3703 | `private double fundingRate` | THE PRICE OF WHOLESALE MONEY WAS TWO DIALS until 0.7.0: FUNDING_SPREAD, two points over the risk-free rate "for being a bank rather than a treasury", and FUNDING_STRETCH, six points more at a reach of one deposit book... |
| 3745 | `private java.util.function.DoubleSupplier settledWindow` |  |
| 3750 | `private java.util.function.DoubleSupplier windowInterestDue` |  |
| 3757 | `private double foreignWholesale, foreignWholesaleIn, foreignWholesaleOut` |  |
| 3758 | `private double foreignFundingCost, windowFundingCost` |  |
| 3760 | `private double foreignFundingRate` | BFW1: the rate the stock is locked at, its tranches' average, and the market's quote for new term money before the bank's own spread. |
| 3762 | `private double foreignMaturing` | BFW1: the twelfth of the stock falling due this month, set at its start and rolled or repaid at its first settle; never saved, as no month ends with it owed. |
| 3764 | `private double wholesaleRefused` | BFW1: the new money a closed market refused this month. |
| 3765 | `private double lastForeignShare` |  |
| 3767 | `private java.util.function.DoubleSupplier governmentCollateral` |  |
| 4172 | `private double chosenDepositRate` | The rate the bank chose this month, before rule 2 asked whether its margin could pay it. |
| 4224 | `private int monthsPayoutHeld` | HOW OFTEN RULE 2 HELD THE SAVERS UNDER THE CHOSEN RATE - counted for the run, not saved, for the reason the bid-up's counter was: a rule that never binds looks exactly like one that does not exist. |
| 4375 | `private double taxPaid` | Jerus: "quick question banks are taxed right?" |
| 4376 | `private double profitLastMonth` |  |
| 4456 | `private double struckProfit, carriedLate, restoredLate` | PROFIT THAT LANDS AFTER THE CLOSE (0.7.7). |
| 4457 | `private boolean closedThisMonth` |  |
| 4492 | `private double lastPayroll, lastUpkeep, lastInterest, lastBook` |  |
| 4495 | `private double lastOperating, lastUpkeepPerLater` | Last month's operating cost and what one later branch carried of it (revised 0.7.19): see laterBranchCost(). |
| 4498 | `private double lastKept` | Last month's interest margin and fees - what its book KEPT, which the branch test asked of a counter from 0.7.7 to 0.7.18; still struck and saved, and read by no rule since. |
| 4823 | `private final java.util.Map<String, Double> sectorAllowance` | Each sector's allowance by name, what each held when the month opened, and what each was written off by this month. |
| 4824 | `private final java.util.Map<String, Double> openingSectorAllowance` |  |
| 4825 | `private final java.util.Map<String, Double> writtenOffBySector` |  |
| 4827 | `private final java.util.Set<String> sectorsWatched` | The sectors whose books are in stage 2, as the last provide() found them. |
| 4829 | `private final java.util.Map<String, Double> stageTwoShares` | ...and the share of each sector's book in stage 2, firm by firm (0.7.8). |
| 4832 | `private double householdAllowance, openingHouseholdAllowance, householdWrittenOff, householdWatchedDebt` | The families' allowance, the same three, and how much of their debt is in cells in trouble. |
| 4835 | `private double openingAllowance, allowanceUsed` | The whole allowance as the month opened, and how much of the month's write-offs it covered. |
| 4947 | `private final java.util.Map<String, double[]> allowanceReadings` |  |
| 5008 | `private boolean conservationBufferRequired` | Whether the Basel III conservation buffer is the city's rule this month: true until Game says otherwise, as in every city that knows L8. |
| 5027 | `private final double[] lossRing` | The last year's provisions and weighted book, a ring of the months the bank had a branch. |
| 5028 | `private final double[] riskRing` |  |
| 5029 | `private int lossMonths` |  |
| 5031 | `private double worstLossRate` | The worst year's provisions over its average weighted book it has recorded: the loss the buffer is sized to take. |
| 5283 | `private boolean restoring` | True from the first close under its minimum to the close that ends the plan; struck once a month (strikePayoutStance()), saved. |
| 5285 | `private int adequateCapitalMonths` | The closes in a row at or over its minimum so far, on the plan. |
| 5287 | `private int payoutStanceMonth` | The last month struck: a month's close counts once. |
| 5289 | `private transient boolean payoutStanceMissing` | Between restoreCapitalRecord() and the end of the load: the save carried no plan. |
| 5409 | `private double payoutProfit, payoutExcess, payoutOverTarget` | What the month's payout read: the profit after tax it was paid on, what the bank held over the top of its band, and over its target. |
| 5445 | `private double sharesBoughtBack, sharesIssued` | THE DESK DEALS IN THE BANK'S OWN SHARES BY ITS CAPITAL RULE (0.7.8): it buys them back from whoever sells while the bank is at or over its own target (buysBackOwnShares()) and only with what it holds over it (buybackR... |
| 5566 | `private final double[] dividendRing` | The owners' year: dividends and buybacks, a ring of months with this one in it. |
| 5567 | `private final double[] buybackRing` |  |
| 5568 | `private int payoutMonths` |  |
| 5696 | `private double homeLentInsured, homeLentUninsured` | What the bank has lent on home mortgages, insured and not, since its book was last struck with them (setHomeMortgageBook()): the room those loans took, until the book shows them. |
| 6158 | `private transient java.util.function.DoubleSupplier newBranchExtra` | THE NEW BRANCH'S OWN CREW (QN1, 2026-11-19; docs/queue/QN1.md, REV-R2e-6 finding 4). |
| 6258 | `private int uncoveredMonths` | Closed months in a row the fees have not covered the branches past the first; struck at closeMonth(), carried in lastMonthToSave(). |
| 6753 | `private double interestFromBusinesses, interestFromCity, interestFromHouseholds, discountAccreted` | The month's interest by who paid it: the businesses, the city's coupons, the families' credit lines, and the discount on the city's paper as it is earned. |
| 6787 | `private double treasuryBuybackGain` | What the treasury buying its paper back gained the bank (negative: lost it) since the month opened. |
| 6796 | `private double allowanceOpened` | The allowance a save from before 0.7.8 was given on load (openAllowance()): its equity fell by it between two presses. |
| 6804 | `private double bailoutsLifetime` | What the city has put into it in rescues over its life - resolutions since 0.7.14 (takeResolutionCapital()), gifts before - carried in the solvency record since 0.7.9; a save from before counts from its load. |
| 6813 | `private boolean monthKnown` | True once the month's lines are a month's: one played, or lines a save carried. |
| 6902 | `private final double[][] statementRing` | The months before this one, a year of them less this one: each filed whole at the top of the month after (startMonth()), when everything booked after its close is in it. |
| 6903 | `private int statementsFiled` |  |
| 7183 | `private final double[][] sheetRing` | The sheet at the top of each of the last YEAR_MONTHS months - every line, then the loans and the interim financing by sector - filed at startMonth() before anything moves, so the oldest is the sheet exactly a year bef... |
| 7184 | `private int sheetsFiled` |  |
| 7580 | `private double paidInOpening, retainedOpening` | ITS EQUITY, IN TWO PARTS (0.7.13, round 2). |
| 7581 | `private boolean splitKnown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 7582 | **type** `public class Bank` | The city's commercial bank: every loan in it, and every default. |
| 76 | 1 | `public BankRules rules()` |  |
| 79 | 1 | `public LargeExposures largeExposures()` |  |
| 80 | 1 | `public double windowSpread()` |  |
| 81 | 1 | `public double mortgageLoanToCost()` |  |
| 82 | 1 | `public double businessLoanToAssets()` |  |
| 83 | 1 | `public double capitalMinimum()` |  |
| 84 | 1 | `public double leverageMinimum()` |  |
| 85 | 1 | `public double reserveRequired()` |  |
| 86 | 1 | `public double usableDeposits()` |  |

### the dials (lines 88-206)

### what a dollar of book WEIGHS (lines 207-302)

| line | len | member | says |
|---:|---:|---|---|
| 287 | 4 | `public static double maturityWeight(double remainingMonths)` | How much of its face a loan with this long left to run counts for. |

### the position (lines 303-357)

### the month's working (lines 358-416)

### the month (lines 417-628)

| line | len | member | says |
|---:|---:|---|---|
| 439 | 30 | `public void refresh(double branches, double householdSavings, double sectorCash, double sectorBook, double cityBook, double hou...` | Re-reads the city and re-prices credit. |
| 478 | 5 | `public void setWeightedBook(double sector, double city, double household)` | The same book, weighed by what each loan actually is. |
| 489 | 4 | `public void setMortgageBook(double insured, double weighted)` | ...and the insured mortgages inside the businesses' book (0.7.11), which the weight table shows at RISK_INSURED_MORTGAGE. |
| 495 | 1 | `public double getMortgageBook()` | The insured mortgages it holds, part of getSectorBook(). |
| 506 | 7 | `public void setHomeMortgageBook(double insured, double uninsured)` | ...and the households' home mortgages inside THEIR book (HO1): the insured and the uninsured, which the weight table's FAMILIES row carries at the weights Game.refreshBank() sets with them (RISK_INSURED_MORTGAGE, RISK... |
| 515 | 1 | `public double getHomeMortgageBook()` | The home mortgages it holds, insured and not, part of getHouseholdBook(). |
| 518 | 1 | `public double getInsuredHomeMortgageBook()` | ...the insured part of them, part of getHomeMortgageBook(). |
| 521 | 1 | `public double getCardBook()` | What the families owe it on their cards and lines: the households' book less the home mortgages. |
| 530 | 8 | `public void setSectorLoans(double[] loans, double[] interim)` | ...and the rest of the businesses' book by sector, with the interim financing apart (0.7.13): for each sector in Sectors.KEYS order, its loans that are neither an insured mortgage nor interim financing, and its interi... |
| 545 | 26 | **type** `public record HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double m...` | The held local-money book amounts read by the next startMonth's sheet and opening equity. |
| 549 | 4 | `{ ... }` _(in Bank.HeldBooks)_ |  |
| 554 | 6 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | The components before HO1's home mortgages, which are none. |
| 561 | 7 | `public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook, double mortgageBook, double interim...` _(in Bank.HeldBooks)_ | ...and before LE1's weighted city book, which the load's refresh then re-derives. |
| 568 | 1 | `public double[] loansBySector()` _(in Bank.HeldBooks)_ |  |
| 569 | 1 | `public double[] interimBySector()` _(in Bank.HeldBooks)_ |  |
| 572 | 5 | `public HeldBooks heldBooksForSave()` |  |
| 579 | 24 | `public void restoreHeldBooks(HeldBooks saved)` | Put the held books over the load's final refresh and deposit reconstruction, without settling anything. |
| 605 | 1 | `public double getLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owes it outside its insured mortgages and its interim financing. |
| 607 | 1 | `public double getInterimToSector(int sector)` | ...and its interim financing. |
| 609 | 1 | `public double getInterimBook()` | The interim financing it holds, every sector's: part of getSectorBook(). |
| 611 | 1 | `public double getBusinessLoans()` | What the businesses owe it outside the insured mortgages and the interim financing: the sector book less both. |
| 620 | 5 | `public void receiveInsuranceClaim(double amount)` | THE CITY PAYS AN INSURED LOSS (0.7.11): cash from the treasury for the part of a borrower's write-down that came off an insured mortgage. |
| 627 | 1 | `public double getInsuranceClaims()` | What the treasury paid it on insured mortgages this month. |

### THE CORPORATE BONDS IT HOLDS (0.7.12) (lines 629-719)

| line | len | member | says |
|---:|---:|---|---|
| 662 | 5 | `public void setBondBook(double carrying, double weighted, double face)` | The bonds on its book as the market holds them - what they cost it, weighed, and their face - set by Game.refreshBank() beside the other books. |
| 669 | 6 | `public void buyBond(double cost, double weighted)` | It buys a bond: cash out, the bond on its book at what it paid, and what that weighs (RISK_BUSINESS for the months left, as Game.refreshBank() weighs it). |
| 677 | 7 | `public void sellBond(double proceeds, double cost)` | It sells one: cash in, what it cost off its book, the difference a gain or a loss this month. |
| 686 | 1 | `public void redeemBond(double face, double cost)` | ...or its issuer repays it at maturity: the face in, what it cost off its book. |
| 689 | 5 | `public void bondsWrittenDown(double cost)` | A default took this much of what its bonds cost it off its book: the write-off is booked with the issuer's loans' (writeOffSector()). |
| 696 | 7 | `public void takeBondCoupons(double amount)` | The coupons on its bonds this month: interest from a business, inside the pools. |
| 705 | 5 | `public void takeUnderwriting(double fee)` | Its fee for bringing an issue - the issue's costs, out of the proceeds: a transfer between two pools. |
| 712 | 1 | `public double getBondBook()` | What its bonds cost it, on its book; their face; what they weigh. |
| 713 | 1 | `public double getBondFace()` |  |
| 714 | 1 | `public double getBondWeighted()` |  |
| 716 | 1 | `public double getBondGains()` | The month's gain on bonds sold or repaid, its underwriting fees, and its coupons. |
| 717 | 1 | `public double getUnderwritingFees()` |  |
| 718 | 1 | `public double getInterestFromBonds()` |  |

### carry (lines 720-779)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 6 | `public void lendCarry(double amount)` | Lend to a foreigner who is about to take it abroad. |
| 740 | 7 | `public void repayCarry(double amount)` | ...and they bring it home. |
| 757 | 6 | `public void takeCarryInterest(double amount)` | The coupon, which arrives from abroad. |
| 773 | 1 | `public void setCarryBook(double amount)` | The carry book, set from the stock that owns it. |
| 775 | 1 | `public double getCarryBook()` |  |
| 776 | 1 | `public double getCarryLent()` |  |
| 777 | 1 | `public double getCarryRepaid()` |  |
| 778 | 1 | `public double getCarryInterest()` |  |

### WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7) (lines 780-872)

### the four parts (lines 873-1026)

| line | len | member | says |
|---:|---:|---|---|
| 887 | 3 | `public double windowShare()` | The share of the bank's marginal money that comes from the window, 0 to 1: struck at the close from how the month ended funded - what it owed the window over everything it had borrowed, 0 while it holds reserves - and... |
| 898 | 6 | `public double fundsTransferPrice(double policyAnnual, int months)` | THE FUNDS-TRANSFER PRICE: what a dollar lent for this many months costs the bank - the policy rate, plus the window's penalty on the share of its money that is the window's, plus the city's term premium for the term (... |
| 922 | 1 | `public double runningCostRate()` | THE RUNNING COSTS: the last year's payroll and upkeep over the book they served, a year - or over what the bank's capital could carry at its own target (capitalTarget(); a fixed 11% until 0.7.8), whichever is larger. |
| 955 | 1 | `public double expectedLossRate()` | THE EXPECTED LOSS: BASE_LOSS_RATE, what a sound book loses a year through the cycle. |
| 958 | 3 | `public static double requiredReturn()` | The return the bank's owners are priced to want: Equity.requiredYield() at the world's rate, 12.5% at the defaults. |
| 972 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight)` | THE CAPITAL CHARGE: the equity a loan of this risk ties up at the bank's own capital target (capitalPerDollar(); the target is capitalTarget() since 0.7.8, and before that the minimum plus a fixed three points), times... |
| 992 | 3 | `public double capitalPerDollar(double riskWeight)` | THE EQUITY A DOLLAR LENT TIES UP at the bank's own target: its risk weight times capitalTarget(), and never less than the leverage requirement on the same dollar, leverageTarget() (0.7.11, round 2). |
| 1004 | 4 | `public double capitalPerDollar(double riskWeight, String sector)` | ...A DOLLAR LENT TO THIS SECTOR (0.7.12): the same formula with the capital its concentration adds - concentrationPerDollar(), the marginal add-on at the minimum, carried at the bank's own target in the proportion its... |
| 1010 | 4 | `public double capitalCharge(double policyAnnual, int months, double riskWeight, String sector)` | THE CAPITAL CHARGE ON A LOAN TO THIS SECTOR (0.7.12): capitalPerDollar() with its concentration, at the owners' return over the money. |
| 1022 | 4 | `public double concentrationCharge(double policyAnnual, int months, String sector)` | WHAT THE BOOK'S CONCENTRATION ADDS TO A LOAN TO THIS SECTOR, a year: its capital charge with the concentration less its capital charge without - the one formula, read twice. |

### THE BANK PRICES CONCENTRATION (0.7.12) (lines 1027-1389)

| line | len | member | says |
|---:|---:|---|---|
| 1134 | 5 | `public static double irbCorrelation(double pd)` | The IRB corporate asset correlation at this default rate, R(PD): 24% for the soundest, 12% for the riskiest, blended by exp(-50 PD). |
| 1141 | 4 | `public static double effectiveCorrelation(double pd, double herfindahl)` | ...and the book's, at its sector Herfindahl index: R(PD) x (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) x H). |
| 1147 | 10 | `public static double inverseNormal(double p)` | The inverse of the standard normal distribution, by bisection on BusinessDebtManager.normalCdf() - the game's one N - to the last bit. |
| 1162 | 5 | `public static double maturityAdjustment(double pd)` | The maturity adjustment at IRB_MATURITY_YEARS: (1 + (M - 2.5) b) / (1 - 1.5 b), b = (IRB_MATURITY_A - IRB_MATURITY_B ln PD)^2. |
| 1169 | 8 | `public static double irbCapital(double pd, double lgd, double rho)` | THE IRB CAPITAL a dollar needs at the minimum, K(PD, LGD, rho): the loss at the 99.9th percentile year less the expected loss, times the maturity adjustment. |
| 1179 | 11 | `public static double irbCapitalSlope(double pd, double lgd, double rho)` | ...its slope in the correlation, dK/drho: what the Euler rule's second term reads. |
| 1192 | 1 | **type** `public record Exposure(double amount, double pd, double lgd)` | One sector's exposure as the concentration reads it: what the bank stands to lose on it, its default rate, and the loss given default of what it holds. |
| 1204 | 43 | `public void setConcentration(java.util.Map<String, Exposure> bySector)` | THE BOOK'S CONCENTRATION, struck from every sector's exposure: its Herfindahl index, the add-on at the minimum and the weight it adds, and each sector's marginal add-on by the Euler rule. |
| 1249 | 3 | `public double concentrationPerDollar(String sector)` | A dollar lent to this sector: the capital its concentration adds at the minimum, the Euler rule's marginal add-on. |
| 1254 | 1 | `public double getConcentrationHerfindahl()` | The book's sector Herfindahl index, the add-on at the minimum, the weight it adds and the exposure it was struck on. |
| 1255 | 1 | `public double getConcentrationAddOn()` |  |
| 1256 | 1 | `public double getConcentrationWeighted()` |  |
| 1257 | 1 | `public double getConcentrationExposure()` |  |
| 1259 | 1 | `public Exposure getExposure(String sector)` | One sector's exposure as the book was struck, or null. |
| 1262 | 4 | `public double loanRate(double policyAnnual, int months, double riskWeight)` | A loan of this term and risk weight: the four parts, added up. |
| 1268 | 3 | `public double prime(double policyAnnual)` | PRIME: what a sound business pays - the four parts at RISK_BUSINESS, for a business loan's term. |
| 1289 | 5 | `public double insuredMortgageRate(double policyAnnual)` | AN INSURED MORTGAGE (0.7.11): what the money costs for its term - the funds-transfer price at Mortgage.MORTGAGE_TERM_MONTHS, the curve's ten-year point - running the bank, and the capital it ties up; no expected loss,... |
| 1306 | 6 | `public double homeMortgageRate(double policyAnnual, boolean insured)` | A HOME MORTGAGE (HO1): what the money costs for HomeLoan.TERM_MONTHS - the funds-transfer price at the curve's five-year point - running the bank, and the capital it ties up at its weight: RISK_INSURED_MORTGAGE, nothi... |
| 1314 | 3 | `public double householdRate(double policyAnnual)` | What a household's credit line starts from: the four parts at RISK_HOUSEHOLD, revolving, so no term premium. |
| 1345 | 3 | `public double cardRate(double policyAnnual)` | The card's base price; Household adds its holders' own risk and enforces the cap. |
| 1350 | 5 | `public static double cardAccess(double income, PayTier tier, double shutOut)` | No card without positive income; a charge-off excludes its share, not its neighbours. |
| 1357 | 5 | `public static double cardAllowance(double debt, double late)` | Performing balances' annual loss plus late balances' charge-off before cure. |
| 1369 | 3 | `public double lendingRate(double policyAnnual)` | What a good credit pays to borrow here: prime, since 0.7.7. |
| 1385 | 4 | `public double carryRate(double policyAnnual)` | What the carry trade pays to borrow here: the same costs, at RISK_CARRY and short, since the money is taken abroad and wanted back on demand - with NO expected loss, because Jerus's call is that a carry borrower never... |

### what the four parts remember (lines 1390-1633)

| line | len | member | says |
|---:|---:|---|---|
| 1405 | 19 | `private void strikePrices()` | Adds the month that has just closed to the rings and strikes the two parts that read flows. |
| 1426 | 10 | `public double[] pricingHistoryToSave()` | The record, for the save: the count, then the two cost rings. |
| 1438 | 9 | `public void restorePricingHistory(double[] in)` | ...and back. |
| 1491 | 1 | `public double marginalCostOfFunds()` | WHAT THE NEXT DOLLAR OF LENDING COSTS THIS BANK TO FUND. |
| 1513 | 8 | `private double blendedCostOfFunds()` | The two tranches, blended at the weights the bank actually used them. |
| 1523 | 110 | `public void startMonth()` | Clears the month's flows. |

### the arithmetic (lines 1634-1663)

| line | len | member | says |
|---:|---:|---|---|
| 1646 | 1 | `public double getBook()` | Everything lent, carry included. |
| 1655 | 8 | `public double getWeightedBook()` | The book as CAPACITY sees it: risk- and maturity-weighted. |

### THE TRADING DESK (lines 1664-1741)

| line | len | member | says |
|---:|---:|---|---|
| 1706 | 5 | `public void markSecurities(double value)` | The exchange re-marks the inventory. |
| 1713 | 5 | `public void deskPays(double cash)` | The desk paid cash for shares. |
| 1720 | 5 | `public void deskReceives(double cash)` | ...and was paid for shares it sold. |
| 1727 | 5 | `public void receiveDividend(double amount)` | Dividends on the inventory: income, and cash. |
| 1734 | 1 | `public void restoreSecurities(double value)` | The load path puts the mark back without calling it income. |
| 1736 | 1 | `public double getSecurities()` |  |
| 1737 | 1 | `public double getTradingIncome()` |  |
| 1740 | 1 | `public double getMarkChange()` | What re-marking the inventory did to this month's trading result. |

### the desk held to its capital (0.7.8) (lines 1742-2378)

| line | len | member | says |
|---:|---:|---|---|
| 1802 | 4 | `public double deskCanCarry(double inventory, double price, double mark)` | HOW MANY OF A COMPANY'S SHARES THE DESK MAY STILL BUY ON THE CAPITAL IT HAS: as many as leave the bank at or over its target (targetEquity()) with them on its books - the shares carried at the weight the weighted book... |
| 1808 | 18 | `double deskCapitalCanCarry(double inventory, double price, double mark)` | Capital-only share room, kept separate so an actual posting can name the cash limit that binds it. |
| 1828 | 3 | `public double stableDeskRoom()` | Cash plus core deposits left for customer market-making after hot money leaves. |
| 1833 | 4 | `public double weightingRelief()` | How much lighter the weighting makes the book. |
| 1848 | 12 | `public double capacity()` | The most the bank can lend before it is funding itself at the central bank's window (abroad, until 0.7.0). |
| 1874 | 4 | `public double depositsGathered()` | What the bank has gathered: everything the city has banked with it - the households' savings and the businesses' cash - PLUS whatever the world has parked here. |
| 1882 | 1 | `public double getForeignDeposits()` | Hot money currently funding this bank, in local money. |
| 1885 | 4 | `public void setForeignDeposits(double amount)` | Told by Game each month, from CapitalFlows. |
| 1897 | 5 | `public void receiveHotMoney(double amount)` | Hot money arriving, as cash. |
| 1911 | 5 | `public void returnHotMoney(double amount)` | ...and leaving, which is the whole danger. |
| 1919 | 1 | `public double getHotMoneyIn()` |  |
| 1920 | 1 | `public double getHotMoneyOut()` |  |
| 1934 | 4 | `public double hotFundingShare()` | The share of the bank's funding that could leave at any time. |
| 1940 | 3 | `public double capitalLimit()` | What its capital supports, on the risk-weighted book - at the book's present mix, under the larger of the two requirements since round 2 of 0.7.11 (weightedBookSupportedBy()). |
| 1955 | 5 | `private double weightedBookSupportedBy(double equity)` | THE WEIGHTED BOOK THIS MUCH EQUITY SUPPORTS: equity over CAPITAL_RATIO while the risk-based minimum is the larger. |
| 1962 | 3 | `public boolean capitalBound()` | True when it is the capital that binds rather than the funding. |
| 1972 | 4 | `public double capitalRatio()` | Equity against the risk-weighted book - the ratio a regulator reads. |
| 2002 | 1 | `public double getShortfallThisMonth()` | The hole it failed with this month; nothing in a month it did not fail. |
| 2004 | 1 | `public double getShortfallLifetime()` | ...and over its life. |
| 2006 | 1 | `public boolean isInResolution()` | True while it waits for the city: failed, frozen, not yet resolved. |
| 2021 | 1 | `public boolean isInsolvent()` |  |
| 2023 | 1 | `public double getResolutionLoss()` | Over the city's life. |
| 2025 | 1 | `public double getResolutionLossThisMonth()` | This month only. |
| 2026 | 1 | `public int getFailures()` |  |
| 2069 | 6 | `public double[] solvencyToSave()` | The solvency record, for the save. |
| 2076 | 10 | `public void restoreSolvency(double[] state)` |  |
| 2113 | 29 | `public void resolveIfFailed()` | The bank fails: it is frozen, and it waits for the city. |
| 2152 | 4 | `private double exitTolerance(double moved)` | How near its exit level a frozen bank's equity must be to count as there: a hair of the largest figure that struck it - its balance sheet, or the capital just paid in - what those sums round by. |
| 2168 | 23 | `public double resolutionExitEquity()` | The equity at which the freeze lifts, however the bank gets there. |
| 2216 | 9 | `public double recapitalisationNeeded()` | What it would take to put the bank back on its feet. |
| 2253 | 5 | `public double domesticCapitalShare()` | The share of new paid-in capital the city's own savers can find. |
| 2282 | 13 | `public void injectCapital(double amount)` | Shareholders' money, put in as capital - and WHOSE shareholders. |
| 2306 | 7 | `public void injectCapital(double fromHome, double fromAbroad)` | Shareholders' money, put in as capital, and whose: the households' part came out of their savings through the register, the rest from the world. |
| 2321 | 6 | `public void payDividend(double amount)` | Pays the owners. |
| 2331 | 1 | `public double getDividendsPaid()` | What it paid its shareholders this month. |
| 2368 | 10 | `public void takeResolutionCapital(double amount)` | The city's capital in a resolution (0.7.14): the treasury's money, for every common share (Game.resolveBank()). |

### THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED (lines 2379-3007)

| line | len | member | says |
|---:|---:|---|---|
| 2486 | 39 | **type** `public static final class Preferred implements Cloneable` | One block of the city's senior preferred, as it was bought: what is outstanding at par, the dividends accrued on it and unpaid, the month it was issued, the common dividend a share a month it may not rise past while t... |
| 2496 | 1 | `Preferred()` _(in Bank.Preferred)_ |  |
| 2499 | 7 | `Preferred copy()` _(in Bank.Preferred)_ | A copy that shares nothing with this block (UP1, 2026-10-22): the autosave's, while the live block's arrears and par go on changing. |
| 2507 | 1 | `public double par()` _(in Bank.Preferred)_ |  |
| 2508 | 1 | `public double arrears()` _(in Bank.Preferred)_ |  |
| 2509 | 1 | `public int issued()` _(in Bank.Preferred)_ |  |
| 2510 | 1 | `public double capPerShare()` _(in Bank.Preferred)_ |  |
| 2511 | 1 | `public double warrantShares()` _(in Bank.Preferred)_ |  |
| 2512 | 1 | `public double strike()` _(in Bank.Preferred)_ |  |
| 2513 | 1 | `public int warrantsExpire()` _(in Bank.Preferred)_ |  |
| 2514 | 1 | `public boolean warrantsOut()` _(in Bank.Preferred)_ |  |
| 2517 | 1 | `public double rate(int month)` _(in Bank.Preferred)_ | Its dividend rate this month: PREFERRED_RATE, PREFERRED_STEP_RATE from the fifth anniversary. |
| 2520 | 1 | `public boolean inConsent(int month)` _(in Bank.Preferred)_ | True while the city's consent binds: outstanding, and under three years old. |
| 2523 | 1 | `public boolean due(int month)` _(in Bank.Preferred)_ | True once it is due to be redeemed: outstanding, at or past its third anniversary. |
| 2543 | 1 | `public void setMonth(int month)` | The city's month, for the preferred's anniversaries. |
| 2544 | 1 | `public int getMonth()` |  |
| 2547 | 5 | `public double preferredOutstanding()` | The city's preferred outstanding at par, every block: an equity line of its own ("Preferred shares (the city)"). |
| 2554 | 1 | `public java.util.List<Preferred> getPreferred()` | Every block, oldest first. |
| 2557 | 5 | `public double getPreferredArrears()` | The preferred dividends owed and unpaid, every block together: not a liability on the sheet until paid, as preferred arrears are not. |
| 2564 | 4 | `public boolean inConsentPeriod()` | True while any block's consent binds: no buyback, no rise in the common dividend a share. |
| 2570 | 1 | `public boolean wantsPreferred()` | True when a standing bank is under its minimum, or on the capital plan that began there (BKH1), and would ask the city for preferred. |
| 2578 | 4 | `private double preferredNeed()` | What it takes back to its target: recapitalisationNeeded() for a standing bank under its minimum, and, while its capital plan holds over it (BKH1), what it is still short of that same target - which is the one reading... |
| 2589 | 6 | `public double preferredOfferSize()` | WHAT IT ASKS THE CITY FOR: what takes it back to its target, held between PREFERRED_MIN_SHARE and PREFERRED_MAX_SHARE of its risk-weighted assets (getWeightedBook()). |
| 2597 | 3 | `public boolean preferredOfferCapped()` | True when 3% of its risk-weighted assets does not reach its target: it asks for 3%, and the rest is left to its own share issues. |
| 2602 | 3 | `public double preferredOfferShortOfTarget()` | ...and what the 3% leaves short of the target. |
| 2616 | 16 | `public double issuePreferred(double par, double price, double capPerShare)` | THE CITY BUYS ITS PREFERRED: cash in at par, an equity line of its own, warrants on WARRANT_SHARE of the par at `price` - last month's price of a share, which is their strike - for WARRANT_TERM_MONTHS. |
| 2654 | 24 | `public double payPreferredDividends()` | THE MONTH'S PREFERRED DIVIDEND: every block accrues a twelfth of its rate on its par, into its own arrears, and the bank pays what it can of them, oldest block first - standing, and only from what it holds over its ta... |
| 2711 | 33 | `public double[] redeemDuePreferred(java.util.function.DoubleUnaryOperator offering)` | THE BLOCKS AT THEIR THIRD ANNIVERSARY ARE REDEEMED WHOLE (0.7.14; Jerus: "Sell new shares to repay"), oldest first, at the term sheet's price - "All redemptions of the Senior Preferred shall be at 100% of its issue pr... |
| 2763 | 31 | `public double repurchaseWarrants(double price, double sigma, double riskFree, java.util.function.DoubleUnaryOperator offering)` | THE CITY'S WARRANTS BOUGHT BACK, once no preferred is left: every warrant still out, at its fair value (warrantValue(), Black-Scholes) - the term sheet's "Following the redemption in whole of the Senior Preferred held... |
| 2796 | 1 | `public double getRepaymentRaisedThisMonth()` | What the offerings to repay the city raised this month, and over the bank's life. |
| 2797 | 1 | `public double getRepaymentRaisedLifetime()` |  |
| 2799 | 1 | `public int getRepaymentShortLifetime()` | How often a repayment was left part-paid, the public not taking the whole offering: once a month for each due block short, and once for the warrants. |
| 2810 | 12 | `public double exerciseExpiredWarrants(double price)` | WARRANTS AT THEIR EXPIRY, still out: exercised if in the money, cashless - the city takes new shares worth what the warrants are over the strike, warrantShares x (price - strike) / price - and gone if not. |
| 2824 | 5 | `private double warrantValue(Preferred p, double price, double sigma, double riskFree)` | What one block's warrants are worth: Black-Scholes on the shares they reach, for the term they have left. |
| 2831 | 5 | `public double warrantValue(double price, double sigma, double riskFree)` | Every block's warrants still out, at their value: the city's fund's mark on them. |
| 2838 | 5 | `public double warrantSharesOut()` | How many shares the warrants still out reach. |
| 2851 | 6 | `public double[] cancelPreferred()` | THE HOLE TOOK THEM: every block of preferred and its warrants cancelled at a failure - they were capital. |
| 2865 | 5 | `public void wipeOwners()` | THE OLD OWNERS ARE WIPED OUT: their paid-in capital is written off against the losses, before the city's capital goes in - losses fall on common shareholders first (CDIC). |
| 2872 | 8 | `public void splitShares(double k)` | A split or consolidation of its shares: the dividend cap a share and the warrants' strike by the inverse, their count by the factor. |
| 2881 | 1 | `public double getPreferredIn()` |  |
| 2882 | 1 | `public double getPreferredRedeemedThisMonth()` |  |
| 2883 | 1 | `public double getPreferredDividendsThisMonth()` |  |
| 2884 | 1 | `public double getPreferredAccruedThisMonth()` |  |
| 2885 | 1 | `public double getWarrantsBoughtBackThisMonth()` |  |
| 2886 | 1 | `public double getOwnersWipedThisMonth()` |  |
| 2887 | 1 | `public double getPreferredCancelledThisMonth()` |  |
| 2888 | 1 | `public double getPreferredDividendsLifetime()` |  |
| 2889 | 1 | `public double getPreferredRedeemedLifetime()` |  |
| 2890 | 1 | `public double getWarrantsBoughtBackLifetime()` |  |
| 2893 | 4 | `public double[] preferredRecordToSave()` | The preferred's record, for the save: the arrears (the blocks carry their own; this is their sum, for reading), the three lifetime figures and what its offerings to repay raised. |
| 2899 | 14 | `public void restorePreferred(java.util.List<Preferred> blocks, double[] record)` | ...and back, with the blocks. |
| 2923 | 1 | `public double getFoundingSettlement()` | The one-off jump in the bank's cash when the city's first branch opens and it takes over the standing loan book. |
| 2926 | 1 | `public double getCapitalInjected()` | Shareholders' money from OUTSIDE the city. |
| 2935 | 1 | `public double getCapitalFromHome()` | ...and from the city's own savers. |
| 2938 | 1 | `public double getBailoutReceived()` | The treasury's money - a resolution's since 0.7.14, a gift before - from inside it. |
| 2952 | 36 | `public double openBranches(double nowStanding)` | Opens whatever branches have been built since last month, and says what capital they need. |
| 2990 | 1 | `public double getBranchesCapitalised()` |  |
| 2991 | 1 | `public void setBranchesCapitalised(double n)` |  |
| 3002 | 5 | `public double strain()` | Book over capacity. |

### the flows (lines 3008-3149)

| line | len | member | says |
|---:|---:|---|---|
| 3014 | 6 | `public void takeInterest(double amount)` | Interest arriving from a SECTOR or the CITY - both inside the audit, so this is a transfer between pools and declares nothing. |
| 3024 | 1 | `public double getInternalInterest()` | The part of the month's interest that came from inside the city's pools. |
| 3035 | 6 | `public void takeDiscount(double amount)` | Paper bought below par: income the bank earns without any cash moving - and since BPM1 paper bought above it, signed: the month's premium amortised comes off the interest it earned, a yield adjustment over the paper's... |
| 3060 | 3 | `public double sellPaperBack(double price, double principal)` | THE TREASURY BUYS ITS PAPER BACK FROM THE BANK (0.7.0), which is who holds it: the price arrives as cash, the book drops by the principal at once rather than at the next refresh, and the difference is the bank's gain ... |
| 3071 | 13 | `public double sellPaperBack(double price, double principal, double unearned)` | ...and since 0.7.1 at amortised cost: the unearned discount riding on the face that leaves goes with it, so the gain is the price less what the book carried the paper at - face less the discount not yet earned. |
| 3091 | 5 | `public double paperSaleGain(double price, double face, double unearned)` | What this sale would book, struck before it happens (ASH3, Jerus's Ashbourne finding 13: the player cannot see what a buyback or the holdings dial costs the bank): the price less what the book carries the paper at - t... |
| 3104 | 3 | `private double unearnedLeaving(double unearned)` | BPM1: the unearned discount a sale of this paper takes off the book with its face: the slice's own, signed, so a premium the book carries leaves with it, and a discount whole. |
| 3109 | 3 | `public static double cityPaperWeight(double face, double remainingMonths)` | What a face of the city's paper weighs against capital with this long left: the weight the refresh gives it (Game.refreshBank()), and so the weight that leaves the book with it. |
| 3119 | 7 | `public double ratioAfterPaperSale(Debt d, double price, double face, double unearned)` | The ratio the Bank tab shows (bindingRatio(): the leverage ratio when that binds, the risk-based one otherwise) as it would stand when the bank has sold this face of this piece at this price, with this much unearned d... |
| 3133 | 9 | `public double ratioAfterPaperTrade(double cashChange, double faceChange, double unearnedChange, double weightChange)` | ...and as it would stand after a trade of the city's paper of any direction (the holdings dial's): the cash, the face on the book, the unearned discount and the weight each change by what is given, signed - a sale's c... |
| 3144 | 5 | `private double bindingRatioOf(double equity, double exposure, double weighted)` | The binding ratio of an equity over an exposure and a risk-weighted book: bindingRatio()'s own reading, given the three. |

### THE CITY'S PAPER CHANGES HANDS (0.7.1) (lines 3150-3534)

| line | len | member | says |
|---:|---:|---|---|
| 3180 | 1 | `public double getPaperSoldToCentralBank()` |  |
| 3181 | 1 | `public double getPaperBoughtFromCentralBank()` |  |
| 3194 | 1 | `public void setUnearnedDiscount(double amount)` |  |
| 3195 | 1 | `public double getUnearnedDiscount()` | BPM1: signed, a premium carried |
| 3196 | 1 | `public double getPaperGains()` |  |
| 3197 | 1 | `public double getPaperBoughtFromHouseholds()` |  |
| 3198 | 1 | `public double getPaperBoughtFromFirms()` |  |
| 3200 | 6 | `private void addToCityBook(double face)` |  |
| 3208 | 5 | `public double buyPaperFromHouseholds(double price, double face, double unearned)` | A household sells this face to the desk for this price. |
| 3221 | 5 | `public double buyPaperFromFirms(double price, double face, double unearned)` | A business sells this face to the desk for this price (CD2, slice 4): the households' trade, and the same book entry. |
| 3235 | 4 | `public double buyPaperFromWorld(double price, double face, double unearned)` | The world sells this face to the desk for this price (CD2, slice 5): the households' trade, whatever the bank's room (as it buys theirs), and the same book entry. |
| 3246 | 8 | `private double takePaperOntoTheBook(double price, double face, double unearned)` | The desk pays this price and the face joins its book with the unearned discount riding on it: the month's gain or loss is the difference. |
| 3256 | 11 | `public double sellPaperToCentralBank(double price, double face, double unearned)` | The central bank buys this face from the bank's book, in money it made. |
| 3269 | 4 | `public double paperSaleToCentralBankGain(double price, double face, double unearned)` | What selling the central bank this face at this price would book, struck before it happens (ASH3): the price less the face less the discount not yet earned on it. |
| 3275 | 3 | `public double paperPurchaseFromCentralBankGain(double price, double face, double unearned)` | ...and what buying it back from the central bank would book: the face less its discount, less the price; nothing since BPM1, the discount handed in being the purchase's own (face less the price: Game.holdingsPlan()). |
| 3280 | 10 | `public double buyPaperFromCentralBank(double price, double face, double unearned)` | ...and sells it back: the bank pays, and the face returns to its book. |
| 3317 | 4 | `public void restrikeDiscount(double gain)` | THE DISCOUNT RE-STRUCK (BK1): the part of the month's gains on the city's paper that is the pooled discount re-blending at a reopening, not a trade. |
| 3356 | 5 | `public void restrikeCarriedDiscount(double gain)` | THE DISCOUNT RE-STRUCK WHERE IT HAPPENS (BD1): the gain or loss from the pooled discount moving the book's figure for the bank (DebtManager.bankUnearnedDiscount()) by more or less than the trade that moved it carried,... |
| 3364 | 1 | `public double getDiscountRestruck()` |  |
| 3368 | 1 | `public double getBuybackGains()` |  |
| 3371 | 4 | `public void takeRepayment(double amount)` | Principal coming back. |
| 3377 | 4 | `public void lend(double amount)` | Money out the door. |
| 3383 | 5 | `public void lendToHouseholds(double amount)` | Lending to a family, which crosses the audit's boundary and is counted. |
| 3390 | 4 | `public void takeFromHouseholds(double principal, double interest)` | ...and from a household, which is outside, so both halves are declared. |
| 3403 | 4 | `public void writeOff(double amount)` | A loan that will not be repaid. |
| 3414 | 5 | `public void writeOffSector(String sector, double amount)` | ...on a business's book, by name (0.7.8), so the month's provide() can draw it against the allowance that sector's book opened the month holding. |
| 3421 | 5 | `public void writeOffHouseholds(double amount)` | ...and on the families' book, the debts of those discharged this month. |
| 3440 | 6 | `public void lendHomeMortgage(double amount, boolean insured)` | A home mortgage lent: the cash goes out to the seller (HO1), for the buyer, who owes it. |
| 3452 | 9 | `public void takeHomeMortgage(double principal, double interest)` | ...and what the owners paid on their home mortgages: the principal and the interest, both cash in. |
| 3469 | 5 | `public void writeOffHomeMortgages(double amount)` | ...and an UNINSURED home mortgage that will not be repaid, the loss recognised (HO1). |
| 3476 | 1 | `public double getHomeLent()` | What it lent on home mortgages this month. |
| 3478 | 1 | `public double getHomeRepaid()` | ...the principal the owners repaid on them. |
| 3480 | 1 | `public double getHomeInterest()` | ...the interest they paid, inside getInterestFromHouseholds(). |
| 3482 | 1 | `public double getHomeWrittenOff()` | ...and the uninsured loss it recognised on them, inside getWriteOffs(). |
| 3485 | 3 | `public void payRunning(double payroll, double upkeep)` | Wages and running costs, which are real money leaving. |
| 3495 | 5 | `public void payRunning(double payroll, double repairs, double operating, double operatingPerLaterBranch)` | ...and with the operating cost one LATER branch carries (0.7.19, revised: the charter is exempt from it - see THE BRANCHES, BY THEIR CUSTOMERS). |
| 3524 | 6 | `public void payRunning(double payroll, double repairs, double operating)` | Wages, the branches' repairs and their operating costs (0.7.19): upkeep is the repairs and the running costs together, which is what every reader of it - the profit, the running-cost rate a loan is priced on, the bran... |
| 3533 | 1 | `public double getOperatingCost()` |  |

### FEES (0.7.7) (lines 3535-3609)

| line | len | member | says |
|---:|---:|---|---|
| 3573 | 4 | `public double accountFee(double priceIndex)` | A month's account fee per housed household, the base times this factor (Game passes 1 since 0.7.42: the base is struck at the expected price level; it passed the price index), in today's money - nothing in a city with... |
| 3582 | 5 | `public void takeAccountFees(double amount)` | The households' account fees, in cash from outside the pools. |
| 3590 | 1 | `public void setCustomers(double households)` |  |
| 3591 | 1 | `public double getCustomers()` |  |
| 3594 | 5 | `public void takeLoanFees(double amount)` | Loan fees a business paid out of its proceeds: cash from another pool. |
| 3601 | 4 | `public void bookLoanFees(double amount)` | Loan fees added to what the households owe: income now, no cash until they repay, and the book carries them from the next refresh. |
| 3606 | 1 | `public double getAccountFees()` |  |
| 3607 | 1 | `public double getLoanFeesPaid()` |  |
| 3608 | 1 | `public double getLoanFeesOwed()` |  |

### THE FUNDING SIDE (lines 3610-4085)

| line | len | member | says |
|---:|---:|---|---|
| 3648 | 1 | `public double depositRate()` | The rate savers are being paid, a year: the month's payout over the deposits - the rate the bank chose, unless its interest margin could not pay it (isDepositPayoutHeld()). |
| 3651 | 1 | `public boolean isDepositPayoutHeld()` | True when rule 2 of WHAT TO PAY SAVERS held the savers under the rate the bank chose - its margin, after its running costs or at the savers' share, could not pay it. |
| 3655 | 1 | `public double getDepositInterestToHouseholds()` |  |
| 3656 | 1 | `public double getDepositInterestToSectors()` |  |
| 3657 | 1 | `public double getDepositInterestToForeign()` |  |
| 3658 | 4 | `public double depositInterest()` |  |
| 3679 | 1 | `public double earningAssets()` | Everything that earns it interest, as it stands: its loans, the bonds and the city's paper it holds, the carry and the families' credit lines (getBook()), and its reserves at the central bank, which earn the policy ra... |
| 3687 | 4 | `public double netInterestMargin()` | What it charges borrowers and earns on its reserves, less what it pays savers, the window and foreign wholesale creditors, at a yearly rate on the assets that earn it interest (earningAssets()): a bank's whole busines... |
| 3706 | 1 | `public double borrowings()` | Everything it owes: the mirror of a negative cash position. |
| 3716 | 1 | `public double depositFunding()` | The cheap tranche - the city's own money, lent back out. |
| 3719 | 1 | `public double wholesaleFunding()` | Funding past deposits, split between the collateralised window and foreign wholesale. |
| 3747 | 1 | `public void setSettledWindow(java.util.function.DoubleSupplier outstanding)` | The central bank's actual claim, including the inherited claim of a newly loaded city. |
| 3748 | 1 | `public double getWindowOutstanding()` |  |
| 3751 | 1 | `public void setWindowInterestDue(java.util.function.DoubleSupplier due)` |  |
| 3752 | 1 | `public double getWindowInterestDue()` |  |
| 3755 | 1 | `public void payWindowInterest(double paid)` | Cash collected by the window; its expense was already accrued by fundToCover(). |
| 3768 | 1 | `public void setGovernmentCollateral(java.util.function.DoubleSupplier value)` |  |
| 3771 | 10 | `public double windowCollateral()` | Eligible domestic loans net of allowances and government paper at market, after haircuts; no equity or carry. |
| 3783 | 11 | `public double windowFunding()` | Window tranche: collateralised and with every dollar of equity inventory kept out of it. |
| 3796 | 1 | `public double windowCreditLimit()` | The ceiling on total issued principal, separate from the current funding request. |
| 3799 | 8 | `public double requiredStableFunding()` | NSFR approximation by book: the equity desk is wholly stable-funded, with no overnight allowance. |
| 3809 | 4 | `public double coreStableFunding()` | Own capital and core deposits; hot money and overnight advances have no stable value. |
| 3815 | 1 | `public double getForeignWholesale()` | The foreign wholesale liability actually settled, distinct from hot deposits. |
| 3816 | 1 | `public double getForeignWholesaleIn()` |  |
| 3817 | 1 | `public double getForeignWholesaleOut()` |  |
| 3818 | 1 | `public double getForeignFundingCost()` |  |
| 3820 | 1 | `public double getForeignFundingRate()` | The rate the foreign stock is locked at: its tranches' average, each struck at the offer of the month it was lent or rolled (BFW1). |
| 3822 | 1 | `public double getForeignQuote()` | The foreign lenders' quote for new term money before the bank's own spread: the sovereign's local-money term rate (BFW1). |
| 3824 | 1 | `public double getWholesaleRefused()` | The new money a closed market refused this month: what the bank asked of it while insolvent or in resolution (BFW1). |
| 3825 | 1 | `public double foreignShare()` |  |
| 3826 | 1 | `public double getWindowFundingCost()` |  |
| 3849 | 1 | `public boolean wholesaleMarketOpen()` | True while foreign lenders will add money: a bank with branches that is neither insolvent nor in resolution. |
| 3852 | 5 | `public double wholesaleSpread()` | What foreign lenders add to the sovereign's term quote for this bank's own credit: none at or over its capital target. |
| 3859 | 1 | `public double wholesaleOffer()` | The annual rate new term money costs it this month: the quote and its own spread. |
| 3862 | 20 | `public void settleForeignFunding(double window)` | Refinance the residual abroad; net cash already carries the borrowing, so only its gross pool moves. |
| 3884 | 4 | `public double[] fundingToSave()` | Stocks and flows kept together so loading cannot reconstruct a month's financing. |
| 3890 | 16 | `public void restoreFunding(double[] saved)` | ...and read back. |
| 3908 | 1 | `public void setForeignFundingRate(double annual)` | Foreign lenders' term quote in local money, including the city's credit spread; the bank's own is added at the settle (wholesaleOffer()). |
| 3915 | 1 | `public double fundingRate()` | The weighted annual price of its external funding: the collateralised window at policy plus its saved spread and foreign term money at its local-money quote. |
| 3928 | 6 | `public void fundToCover(double policyAnnual)` | Settles the funding for the month: charge for what was borrowed, then borrow what is short or repay what is spare. |
| 3943 | 142 | `public void fundToCover(double policyAnnual, double windowDeferred, double windowHeld)` | ...and the advance the window holds past that tranche, which the last settle asked back and the central bank's reserves could not take (CentralBank.getWindowDeferred()): owed all the same, and priced at the window's r... |

### WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT. (lines 4086-4235)

| line | len | member | says |
|---:|---:|---|---|
| 4157 | 7 | `public double fundingPosition()` | How the bank is funded, 0 to 1: 0 while it holds reserves (its cash is positive), 1 once it is borrowing at the window, and in between the share of what its branches gathered that it has lent out. |
| 4166 | 4 | `public double depositShare()` | The share of the policy rate the bank's funding asks it to pass on: between DEPOSIT_SHARE_FLUSH and DEPOSIT_SHARE_AT_WINDOW, by fundingPosition(). |
| 4173 | 1 | `public double getChosenDepositRate()` |  |
| 4185 | 19 | `private double chooseDepositRate(double policyAnnual)` | The month's deposit interest, in money. |
| 4215 | 7 | `public double depositRateAt(double policyAnnual)` | RULE 1 ON ITS OWN, at a policy rate of the caller's (0.7.36): the rate the bank would choose for its savers next month - the rate its funding asks for (depositShare() of the dial, under the window's), moved a sixth of... |
| 4225 | 1 | `public int getMonthsPayoutHeld()` |  |
| 4228 | 1 | `public double getFundingCost()` | What the window charged this month, paid to the central bank. |
| 4230 | 1 | `public double getWindowOwedCost()` | ...of which on the advance the last settle left owed past the tranche, the central bank's reserves short of its repayment. |
| 4232 | 1 | `public double getWindowPastDueCost()` | The month's past-due increment on that principal, OC10 4.2's 500bp, billed with the window's interest (BWP1). |
| 4234 | 1 | `public double getPlacementIncome()` | What its reserves earned at the central bank this month, at the policy rate. |

### THE THREE STATEMENTS (lines 4236-4347)

| line | len | member | says |
|---:|---:|---|---|
| 4259 | 1 | `public double cashReserves()` | Cash it is actually sitting on. |
| 4266 | 1 | `public double totalAssets()` | Total assets: the loan book net of what it has set aside against it (netLoans(), since 0.7.8), whatever cash it has not lent, and what the desk holds. |
| 4269 | 1 | `public double netLoans()` | The loans as the balance sheet carries them (0.7.8): what is owed, less the allowance for what will not come back. |
| 4272 | 1 | `public double shortSecurities()` | ...and a desk that is short owes the shares: a liability at the mark. |
| 4299 | 3 | `public double totalLiabilities()` | What the bank owes: what it borrowed to fund its book (past its deposits, at the central bank's window since 0.7.0), and the hot money. |
| 4311 | 1 | `public double equity()` | The residual - and, once the two above are written out, simply the book plus the cash position. |
| 4314 | 1 | `public double getOpeningEquity()` | Equity as it stood at the top of the month. |
| 4319 | 1 | `public double interestIncome()` | What every borrower paid it this month. |
| 4322 | 3 | `public double netInterestIncome()` | ...less what it paid savers and what it paid the window. |
| 4327 | 1 | `public double feeIncome()` | ...plus its fees, since 0.7.7: the accounts, and the loans written. |
| 4337 | 1 | `public double afterLosses()` | ...less the provision for the loans that will not come back (0.7.8): what the allowance rose by, and whatever the month wrote off that it had not already set aside - provisions(). |
| 4340 | 1 | `public double operatingExpenses()` | ...less the tellers and the lights. |
| 4343 | 1 | `public double afterTrading()` | ...plus what the desk made or lost. |
| 4346 | 1 | `public double profitBeforeTax()` | What it made before the city took its share. |

### tax (lines 4348-4472)

| line | len | member | says |
|---:|---:|---|---|
| 4391 | 1 | `public double getProfitLastMonth()` | Profit the tax is charged on: the month that has just finished - and, since 0.7.7, what the month before it earned after its own close (getCarriedLate(); see PROFIT THAT LANDS AFTER THE CLOSE). |
| 4394 | 54 | `public void closeMonth()` | Called at the end of the month, once the profit is final. |
| 4460 | 3 | `public double lateProfit()` | What this month earned after its close: the part of its profit next month's tax and dividend will carry. |
| 4465 | 1 | `public double getCarriedLate()` | What last month earned after its close, inside getProfitLastMonth(). |
| 4468 | 4 | `public void restoreLateProfit(double value)` | The load path: what the saved month earned after its close. |

### LAST MONTH, KEPT ON PURPOSE (lines 4473-4625)

| line | len | member | says |
|---:|---:|---|---|
| 4500 | 15 | `public double[] lastMonthToSave()` |  |
| 4539 | 25 | `public void restoreLastMonth(double[] state)` | ...AND THE TWO PRICES THE MONTH CLOSED AT, added 2026-09-13 with the cost-of-funds floor. |
| 4566 | 1 | `public void setProfitLastMonth(double value)` | Restored from the save, so next month taxes the right figure. |
| 4578 | 1 | `public void setDepositRate(double rate)` | What savers were paid in the month this save was taken in. |
| 4581 | 1 | `public double getTaxPaid()` | What the city took this month. |
| 4594 | 5 | `public double chargeTax(double annualProfitRate)` | Hands the city its share of last month's profit. |
| 4601 | 3 | `private static double taxOn(double profit, double profitTaxRate)` | The city's share of a month's profit at this rate: nothing on a loss. |
| 4612 | 3 | `public double taxAt(double annualProfitRate)` | What chargeTax() would take at the top of next month at this rate (0.7.36): the profit the month just closed on, taxed at it. |
| 4622 | 3 | `public double getProfitAfterTaxLastMonth(double profitTaxRate)` | Last month's profit AFTER the tax it will be charged at this rate: what the owners are paid a share of (Game.payDividends()) and what the register records (Equity.recordMonth()), as every sector's own net income is. |

### THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) (lines 4626-4704)

### the allowance (lines 4705-4983)

| line | len | member | says |
|---:|---:|---|---|
| 4715 | 3 | `public static double lossIfDefaulted(double principal, double assets)` | What the BACKSTOP would cost the bank on a business owing this against these assets (BusinessDebtManager.restructure()): everything owed past BusinessDebtManager.RESTRUCTURE_TARGET of its assets - all of it, for a sec... |
| 4720 | 4 | `public static boolean sectorWatched(double principal, double assets)` | A business borrower in trouble: owing past SECTOR_WATCH_LEVERAGE of its assets, or anything at all against none. |
| 4733 | 6 | `public static double stageTwoShare(double principal, double assets)` | The share of a sector's firms, by what they owe, past the watch line: the curve's spread of fortunes (BusinessDebtManager.ASSET_VOLATILITY) read at SECTOR_WATCH_LEVERAGE instead of the default point, N(ln(L / SECTOR_W... |
| 4771 | 3 | `public static double sectorAllowance(double principal, double assets)` | The allowance a business's book holds, read off the curve its firms default on (0.7.8) - the same PD(L) that writes the month's slice off (BusinessDebtManager.defaultProbability()), so the allowance is what the slices... |
| 4784 | 3 | `public static double sectorAllowance(double owed, double principal, double assets)` | ...ON WHAT IT OWES NOW, READ AT ITS QUARTER (0.7.8): the curve read at principal over assets - the averages of its last quarter's readings (BusinessDebtManager.quarterPrincipal(), quarterAssets()) - and the loss struc... |
| 4797 | 13 | `public static double sectorAllowance(double owed, double principal, double assets, double lossGivenDefault)` | ...AT A LOSS GIVEN DEFAULT OF ITS OWN (0.7.12): a loan's for what the sector owes the bank, a bond's for the sector's bonds it holds (BusinessDebtManager, RECOVERIES BY INSTRUMENT, since round 2; round 1 read the two ... |
| 4818 | 3 | `private static double floorAt(double lgd)` | THE FLOOR IS THE SOUND BOOK'S LOSS, at this loss given default (0.7.12): BASE_LOSS_RATE is a sound LOAN's loss, so at a loan's loss given default it is BASE_LOSS_RATE, and a dollar that loses more when it defaults - a... |
| 4855 | 17 | `public void provide(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | THE MONTH'S PROVISION: sets every book's allowance from its borrowers as they stand now, and draws the month's write-offs against what each book held when the month opened. |
| 4880 | 11 | `public void openAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` | ...and a bank that has never held one: the allowance its borrowers call for, set up WITHOUT a provision - the month it opens on holds it from its start. |
| 4892 | 27 | `private void strikeAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched)` |  |
| 4921 | 5 | `public double getAllowance()` | Everything set aside against the book. |
| 4928 | 1 | `public double getSectorAllowance()` | ...against the businesses' book, all of it. |
| 4930 | 1 | `public double getSectorAllowance(String sector)` | ...against one sector's. |
| 4943 | 4 | `public double[] getAllowanceReading(String sector)` | What the allowance on a sector was struck on, as Game.bankReadings() handed it over at the month's provision: {the quarter's principal, its assets, what it owes that nobody insures, the loans' loss given default, the ... |
| 4949 | 1 | `public double getWrittenOff(String sector)` | What this month wrote off one sector's book - its defaulted firms' slice, or the backstop (0.7.8: the Bank tab's "this month", beside the allowance). |
| 4951 | 1 | `public double getHouseholdAllowance()` | ...against the families'. |
| 4953 | 1 | `public int getStage(String sector)` | 2 when that sector's book is in trouble - most of its firms past the watch line - 1 when most are sound. |
| 4955 | 1 | `public double getStageTwoShare(String sector)` | The share of that sector's book in stage 2, as the last provide() struck it (stageTwoShare()). |
| 4957 | 1 | `public int getHouseholdStage()` | 2 when any family's line is in trouble, 1 when none is. |
| 4959 | 1 | `public double getHouseholdWatchedDebt()` | The families' debt in the cells that are in trouble. |
| 4961 | 1 | `public java.util.Set<String> getSectorsWatched()` | The sectors whose books are in stage 2. |
| 4963 | 1 | `public int getBooksWatched()` | How many of its books are in stage 2: each sector's, and the families' as one (0.7.9, the Bank tab's count of borrowers in trouble). |
| 4965 | 1 | `public double getOpeningAllowance()` | The allowance the month opened with. |
| 4973 | 1 | `public double provisions()` | THE PROVISION, the income statement's line: what the allowance rose by this month and whatever was written off that it had not set aside - which is the allowance's move plus every write-off. |
| 4976 | 1 | `public double getAllowanceUsed()` | The month's write-offs that the allowance had already set aside. |
| 4979 | 1 | `public double getWriteOffsBeyondAllowance()` | ...and the part it had not, which reached the statement the month it was written off. |
| 4982 | 1 | `public double getProvisionCharge()` | The part of the provision that went into the allowance: its rise less what the write-offs drew out of it. |

### what it holds (lines 4984-5125)

| line | len | member | says |
|---:|---:|---|---|
| 5011 | 1 | `public void hearCapitalRule(boolean basel3)` | Hears which capital rule stands this month: true from the month L8 is known (always, in a city founded the default way). |
| 5014 | 1 | `public boolean conservationBufferRequired()` | Whether the Basel III conservation buffer is the rule this month (L8). |
| 5017 | 2 | `public double bufferFloor()` | The least buffer the rule asks over the minimum this month: CONSERVATION_BUFFER once L8 is known, BUFFER_BEFORE_L8 before. |
| 5034 | 10 | `private void recordLosses()` | Files the month that has just closed into the loss record. |
| 5061 | 8 | `public double trailingLossRate()` | The last twelve recorded months' provisions over their average weighted book - or over what its branches' founding capital is built to carry at the minimum (branches x paidInPerBranch / CAPITAL_RATIO), whichever is la... |
| 5071 | 1 | `public double getWorstLossRate()` | The worst year it has lived through, as the capital target reads it. |
| 5118 | 1 | `public double capitalBuffer()` | Its buffer over the minimum: the worst year it has recorded, never less than the rule's floor (bufferFloor(): CONSERVATION_BUFFER from L8) nor more than MAX_BUFFER. |
| 5121 | 1 | `public double capitalTarget()` | THE TARGET it chooses: the city's minimum and its own buffer. |
| 5124 | 1 | `public double capitalTop()` | ...and the top of its band. |

### the leverage ratio (0.7.11, round 2) (lines 5126-5209)

| line | len | member | says |
|---:|---:|---|---|
| 5148 | 1 | `public double exposure()` | THE EXPOSURE MEASURE the leverage ratio is struck on: everything on its balance sheet at the value the sheet carries it at, whatever it weighs - totalAssets(). |
| 5151 | 4 | `public double leverageRatio()` | Equity over the exposure measure: the leverage ratio a regulator reads. |
| 5163 | 4 | `public double leverageTarget()` | ITS OWN LEVERAGE TARGET: scale the leverage minimum by the risk target over the original CAPITAL_RATIO. |
| 5169 | 4 | `public double leverageTop()` | ...and the top of its band, retaining its management cushion over that independent baseline. |
| 5189 | 3 | `public double minimumEquity()` | THE MINIMUM THE CITY REQUIRES, IN MONEY: the larger of the risk-based one, CAPITAL_RATIO of the weighted book, and the leverage one, LEVERAGE_RATIO_MIN of the exposure. |
| 5194 | 3 | `public boolean leverageBinds()` | True when the leverage requirement is the larger - when a bank's zero-weighted assets are what its capital is short against. |
| 5199 | 1 | `public double bindingRatio()` | Its capital as a ratio on the measure that binds: the leverage ratio when leverageBinds(), the risk-based capitalRatio() otherwise - the figure the Bank tab's bar and status read. |
| 5202 | 1 | `public double bindingMinimum()` | The minimum on the binding measure: LEVERAGE_RATIO_MIN or CAPITAL_RATIO. |
| 5205 | 1 | `public double bindingTarget()` | Its target on the binding measure: leverageTarget() or capitalTarget(). |
| 5208 | 1 | `public double bindingTop()` | ...and the top of its band on it: leverageTop() or capitalTop(). |

### what it does with profit (lines 5210-5248)

| line | len | member | says |
|---:|---:|---|---|
| 5219 | 1 | **type** `public enum Payout` | What the bank does with its profit, as its capital stands. |
| 5226 | 3 | `public double targetEquity()` | The equity its target calls for on the book it has: the larger of its target on the weighted book and its leverage target on the exposure (0.7.11, round 2 - minimumEquity() says why). |
| 5238 | 4 | `public double topEquity()` | The equity at the top of its band - and NEVER LESS THAN WHAT ITS STANDING BRANCHES WERE FOUNDED WITH, paidInPerBranch each: the capital a counter is opened with is what the running costs are already priced on (strikeP... |
| 5244 | 4 | `public double excessCapital()` | What it holds past the top of its band: what it returns, a twelfth a month. |

### the capital plan (BKH1) (lines 5249-5413)

| line | len | member | says |
|---:|---:|---|---|
| 5297 | 11 | `public void strikePayoutStance()` | THE MONTH'S CLOSE, read for the capital plan: once a month, when the last thing that moves its equity or its minimum has (Game.nextMonth(), before the audit). |
| 5310 | 7 | `public void initializePayoutStance()` | An older save carries no plan: one is on it if its own restored books are under the minimum, its count at nothing. |
| 5319 | 1 | `public boolean onCapitalPlan()` | True while a standing bank is on its capital plan: the last close struck was under its minimum, or within RESTORATION_MONTHS after one that was. |
| 5322 | 1 | `public int adequateCapitalMonths()` | The closes in a row at or over its minimum so far, on its plan; nothing off it. |
| 5325 | 1 | `public boolean isUnderMinimum()` | True when a standing bank's capital is under its minimum as its books are now, whatever the plan. |
| 5328 | 1 | `public Payout payoutStance()` | Where its capital puts it, for the words and the rules: its books as they are, held under its minimum while its capital plan is (BKH1). |
| 5331 | 9 | `Payout capitalStanceNow()` | ...and with no plan: what its equity says now. |
| 5342 | 10 | `public String payoutDecision()` | ...in words, for the Bank tab. |
| 5362 | 12 | `public double dividendDue(double profitAfterTax)` | WHAT IT PAYS ITS OWNERS this month, on last month's profit after tax. |
| 5382 | 3 | `public double payOwners(double profitAfterTax)` | Pays its owners what dividendDue() says, and keeps what the rule read - the profit it was paid on, the excess over the top and the room over the target - so the month's decision can be read back. |
| 5394 | 13 | `public double payOwners(double profitAfterTax, double sharesInIssue)` | ...and with the shares in issue, for the city's consent (0.7.14): while a block of its preferred is under three years old the common dividend a share does not rise past what it was the year before the city bought it (... |
| 5410 | 1 | `public double getPayoutProfit()` |  |
| 5411 | 1 | `public double getPayoutExcess()` |  |
| 5412 | 1 | `public double getPayoutOverTarget()` |  |

### its own shares (lines 5414-5579)

| line | len | member | says |
|---:|---:|---|---|
| 5448 | 6 | `public void buyBackOwnShares(double paid)` | The desk bought the bank's own shares back and cancelled them: cash out, equity down, no income. |
| 5456 | 5 | `public void issueOwnShares(double received)` | ...and issued new ones: cash in, equity up, no income. |
| 5468 | 7 | `public boolean buysBackOwnShares()` | True when the desk buys the bank's own shares back from whoever sells: standing, off its capital plan (BKH1), and at or over its own capital target. |
| 5496 | 4 | `public boolean issuesOwnShares()` | ...and when it issues new ones to whoever buys: standing, lending, and UNDER its own target - raising the capital its rule says it is short of, and never while it holds what it wants. |
| 5514 | 3 | `public double spareCapital(double inventory)` | WHAT IT HOLDS OVER ITS TARGET: its equity less targetEquity(), with the desk's inventory carried at `inventory` rather than at the securities line's last mark - the line lags the desk's deals within a month until the ... |
| 5519 | 6 | `private double spareOnRisk(double inventory)` | Its spare capital against its target on the weighted book, the inventory carried at `inventory`. |
| 5531 | 6 | `private double spareOnLeverage(double inventory)` | ...and against its leverage target on the exposure (0.7.11, round 2). |
| 5539 | 1 | `public double spareCapital()` | ...on the books as they stand: equity() less targetEquity(). |
| 5558 | 3 | `public double buybackRoom(double inventory)` | THE MOST IT MAY SPEND BUYING ITS OWN SHARES BACK NOW: what it holds over its target, spareCapital(inventory), so that no purchase takes it under the target - a month's buybacks never exceed the capital over target at ... |
| 5562 | 1 | `public double getSharesBoughtBack()` |  |
| 5563 | 1 | `public double getSharesIssued()` |  |
| 5571 | 1 | `public double dividendsOverYear()` | Dividends over the last twelve months, this one included. |
| 5573 | 1 | `public double buybacksOverYear()` | ...and its own shares bought back. |
| 5576 | 3 | `public double returnOnEquity()` | This month's net income over the equity it opened with, a year: the return a bank is read by. |

### what it lends (lines 5580-5738)

| line | len | member | says |
|---:|---:|---|---|
| 5594 | 5 | `public double lendingGrowthLimit()` | HOW FAST THE BANK LETS A BORROWER'S DEBT GROW THIS MONTH, on the capital it has: no limit at or over its target (and with no branch - a city with no bank is lent to from outside); none under the minimum or failed; in ... |
| 5601 | 25 | `private double growthLimitOn(double equity)` | lendingGrowthLimit()'s curve on this much equity and the book as it stands: equity() for the month's rule, less the month's known losses for the band's share (MC2, bandShare()). |
| 5628 | 7 | `public boolean lendsOnlyToKeepBorrowersGoing()` | True when it lends only what keeps its existing borrowers going: under the minimum, or failed. |
| 5655 | 1 | `public double homeLendingRoom(boolean insured)` | WHAT IT WILL LEND ON HOME MORTGAGES, in principal, on the book as the last refresh left it (HO1; the caller lending several in a month takes what it has lent, getHomeLent(), off it). |
| 5669 | 15 | **type** `public record HomeRoom(double funding, double capital, double growth, double exposure, double leverage)` | The bank's limits on the month's home loans TOGETHER (REV-HO1 2), read once for a month's closings: the funding is one pool both kinds draw on, an insured dollar and an uninsured one alike (fundingLimit() reads the de... |
| 5671 | 6 | `public double left(boolean insured, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | The most a loan of this kind may be, with so much already accepted of each kind. |
| 5678 | 1 | `public double shared()` _(in Bank.HomeRoom)_ | What the two kinds may come to together. |
| 5680 | 3 | `public boolean refuses(boolean insured, double loan, double insuredLent, double uninsuredLent)` _(in Bank.HomeRoom)_ | Whether a loan is past the room its kind has left: by more than the rounding of the sums accepted before it. |
| 5686 | 8 | `public HomeRoom homeRoom()` | ...as they stand now; none of either kind in resolution, or while it lends only to keep its borrowers going. |
| 5699 | 1 | `public double getHomeLentUnbooked(boolean insured)` | ...the insured, and the uninsured. |
| 5702 | 6 | `public double lendingLimit()` | The growth of the book the capital rule allows this month, in money: infinite when it lends freely. |
| 5710 | 8 | `public String lendingStance()` | ...in words. |

### the save (lines 5739-5945)

| line | len | member | says |
|---:|---:|---|---|
| 5750 | 18 | `public java.util.Map<String, double[]> allowanceToSave()` | The allowance, book by book (0.7.8): each sector's name, and HOUSEHOLD_BOOK for the families, to {the allowance, what it held when the month opened, what the month wrote off, and whether it is in trouble - 1 or 0 for ... |
| 5770 | 29 | `public boolean restoreAllowance(java.util.Map<String, double[]> saved)` | ...and back. |
| 5800 | 5 | `private static double sum(java.util.Map<String, Double> m)` |  |
| 5815 | 15 | `public double[] capitalRecordToSave()` | The record the target and the owners' year are struck from (0.7.8): the months recorded, the worst year, the rings of provisions and of the weighted book, the owners' month count and the rings of dividends and buyback... |
| 5834 | 19 | `public void restoreCapitalRecord(double[] in)` |  |
| 5863 | 32 | `public double[] monthLinesToSave()` | THE MONTH'S STATEMENT LINES (0.7.8), for the save. |
| 5897 | 48 | `public void restoreMonthLines(double[] v)` | ...and back. |

### reading (lines 5946-5972)

| line | len | member | says |
|---:|---:|---|---|
| 5948 | 1 | `public double getCash()` |  |
| 5949 | 1 | `public double getDeposits()` |  |
| 5950 | 1 | `public double getBranches()` |  |
| 5951 | 1 | `public double getSectorBook()` |  |
| 5952 | 1 | `public double getCityBook()` |  |
| 5953 | 1 | `public double getHouseholdBook()` |  |
| 5954 | 1 | `public double getInterestEarned()` |  |
| 5955 | 1 | `public double getWriteOffs()` |  |
| 5956 | 1 | `public double getPayroll()` |  |
| 5957 | 1 | `public double getUpkeep()` |  |
| 5958 | 1 | `public double getLentToHouseholds()` |  |
| 5959 | 1 | `public double getRepaidByHouseholds()` |  |
| 5969 | 3 | `public double getNetIncome()` | The month's profit: interest earned, less the cost of the money, less the loans that died, less the cost of running the place. |

### THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) (lines 5973-6240)

| line | len | member | says |
|---:|---:|---|---|
| 6074 | 1 | `public boolean wantsBranch()` | True when the city should be opening another counter: a city with loans and no bank at all always wants its first, the charter; after that, only while there are customers for another and their fees would cover it - se... |
| 6077 | 46 | `public boolean wantsBranch(double standing)` | ...counting these branches standing - see THE BRANCHES, BY THEIR CUSTOMERS. |
| 6125 | 1 | `public boolean customersForAnother()` | Whether there are customers for another branch: more than CUSTOMERS_PER_BRANCH for every branch standing. |
| 6126 | 3 | `public boolean customersForAnother(double standing)` |  |
| 6137 | 1 | `public boolean feesWouldCoverAnother()` | Whether the month's fees would still cover every branch with one more, at what each carries (revised 0.7.19): the charter's cost and a later branch's for each of the rest - fees >= (branches + 1) x a later branch's co... |
| 6138 | 4 | `public boolean feesWouldCoverAnother(double standing)` |  |
| 6161 | 1 | `public void setNewBranchExtra(java.util.function.DoubleSupplier extra)` | The investors hand in C_new - C for the branch they would open (BusinessInvestment.newBranchExtra()); null for none. |
| 6164 | 1 | `double newBranchExtra()` | C_new - C: what a new branch's own crew costs over a later branch's cached cost; 0 with none handed in. |
| 6167 | 4 | `public double newBranchCost()` | C_new: what the branch opened next would cost a month, a later branch's cost and its own crew's difference; 0 with nothing known to cost. |
| 6172 | 3 | `public double laterBranchCost()` |  |
| 6177 | 1 | `public double feesPerBranch()` | What one branch takes in fees this month: the month's account fees over the branches standing. |
| 6180 | 1 | `public double feesPerBranchWithAnother()` | ...and another branch would, with it standing: the fees over one more. |
| 6181 | 1 | `public double feesPerBranchWithAnother(double standing)` |  |
| 6184 | 1 | `public double customersPerBranch()` | The customers one branch serves this month: the customers over the branches standing. |
| 6193 | 5 | `public double branchesTheFeesCover()` | The most branches the month's fees cover at what each cost last month: the charter at its cost, the rest at a later branch's (revised 0.7.19) - n of them cost n later branches less the charter's exempt operating cost ... |
| 6204 | 1 | `public int branchesToClose()` | How many branches close this month (0.7.19): every one past what the month's fees cover, at once, and never the first. |
| 6207 | 4 | `public int branchesToClose(double standing)` | ...counting these branches standing. |
| 6216 | 1 | `public String branchHoldReason()` | Why no branch is opening, in the investment advisor's words (0.7.19), or null when one would. |
| 6217 | 15 | `public String branchHoldReason(double standing)` |  |
| 6234 | 6 | `public String branchOpenReason(double standing)` | ...and the case for one that would: its customers and its fees against its cost. |

### a branch whose fees do not cover it is closed (0.7.19) (lines 6241-6709)

| line | len | member | says |
|---:|---:|---|---|
| 6261 | 1 | `public boolean closesBranch()` | Whether any branch closes this month: see branchesToClose(). |
| 6262 | 1 | `public boolean closesBranch(double standing)` |  |
| 6265 | 1 | `public int getUncoveredMonths()` | Closed months in a row the fees have not covered the branches past the first. |
| 6279 | 8 | `public double capacityWith(double branchCount)` | Capacity this bank would have with a given number of branches. |
| 6300 | 10 | `public double headroom()` | How much more it could lend before it counts itself full (EASY_STRAIN): what the carry trade may take - and, since 0.7.8, no more than keeps the bank at its own capital target. |
| 6344 | 1 | `public double projectHeadroom()` | Growth commitments fit the target even above it (BF1). |
| 6347 | 1 | `public double settledProjectHeadroom()` | ...once the month's loan book has settled and its losses are on it: headroom() at or over the target, the band's share under it (MC2). |
| 6349 | 9 | `private double growthHeadroom(double loss)` |  |
| 6360 | 1 | `public double leverageHeadroom()` | Insured growth consumes exposure, with no risk weight or assumed business-loan mix: the room to the leverage target over it, the band's share under it (MC2, projectHeadroom()). |
| 6363 | 1 | `public double projectLeverageHeadroom()` | The same leverage room before the month's known losses have reached the loan book. |
| 6365 | 7 | `private double insuredHeadroom(double loss)` |  |
| 6384 | 6 | `private double bandShare(double equityLeft, double toMinimum)` | THE BAND'S SHARE IN MONEY (MC2): the growth limit's share of the book the binding measure counts, as lendingLimit() takes it, on this much equity - RATIONED_GROWTH x x/(1-x) of the exposure while the leverage ratio bi... |
| 6391 | 7 | `private double unsettledCreditLoss()` |  |
| 6399 | 1 | `public void setCash(double value)` |  |
| 6401 | 96 | `public void reset()` |  |
| 6517 | 184 | `public void redenominate(double scale)` | Every figure on the bank's balance sheet, in the new unit. |
| 6704 | 5 | `public void seedConstants(double unit)` | Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit over the expected price level they are struck at, every month (Game.restrikeMoneyConstants()). |

### WHAT THE BANK TAB READS (0.7.9) (lines 6710-6741)

### the interest, by who paid it (lines 6742-6778)

| line | len | member | says |
|---:|---:|---|---|
| 6760 | 9 | `public void takeInterest(double fromCity, double fromBusinesses)` | The businesses' interest and the city's coupons, settled together: the same cash and income as takeInterest() on their sum, to the bit, and each kept by who paid it. |
| 6771 | 1 | `public double getInterestFromBusinesses()` | What the businesses paid it in interest this month. |
| 6773 | 1 | `public double getInterestFromCity()` | ...the city, in coupons on the paper the bank holds. |
| 6775 | 1 | `public double getInterestFromHouseholds()` | ...the families, on their credit lines. |
| 6777 | 1 | `public double getDiscountAccreted()` | ...and the discount on the city's paper it earned this month, which no cash carries. |

### what moved it between two presses (lines 6779-6815)

| line | len | member | says |
|---:|---:|---|---|
| 6788 | 1 | `public double getTreasuryBuybackGain()` |  |
| 6797 | 1 | `public double getAllowanceOpened()` |  |
| 6805 | 1 | `public double getBailoutsLifetime()` |  |
| 6814 | 1 | `public boolean isMonthKnown()` |  |

### its year of statements (lines 6816-7032)

| line | len | member | says |
|---:|---:|---|---|
| 6828 | 12 | **type** `public enum Line` | The lines of a month's statement the Bank tab sets beside last month's and adds up over a year, every one money: the interest and who paid it; what savers and the window were paid; fees and their three kinds; provisio... |
| 6842 | 1 | `public double revenue()` | What it earned before provisions and costs: net interest, fees, the desk and the city's paper - what its costs are read against. |
| 6853 | 1 | `public double getRetained()` | What it kept of the month's profit once its owners were paid: net income less the dividend and its own shares bought back. |
| 6856 | 39 | `public double thisMonth(Line line)` | A line as this month stands. |
| 6905 | 5 | `private void fileStatement()` |  |
| 6912 | 1 | `public boolean knowsLastMonth()` | True when last month is on file: a month was played before this one, or a save carried it. |
| 6915 | 4 | `public double lastMonth(Line line)` | A line as last month ended, everything booked after its close included. |
| 6921 | 1 | `public int monthsInYear()` | How many months the year's figures cover: this one and those on file, YEAR_MONTHS at most. |
| 6924 | 8 | `public double overYear(Line line)` | A line added up over monthsInYear(), this month included - for the flows; the two stocks want averageOverYear(). |
| 6934 | 1 | `public double averageOverYear(Line line)` | ...and averaged over them: a month's worth. |
| 6941 | 4 | `public double returnOnEquityOverYear()` | What it earned over the year, at a yearly rate, on the equity it held on average: the return a bank is read by, and steadier than a month's (returnOnEquity()). |
| 6951 | 4 | `public double provisionRateOverYear()` | Provisions over the year, at a yearly rate, as a share of the book it held on average: its credit losses as a bank reports them - a sound book's is BASE_LOSS_RATE. |
| 6962 | 4 | `public double netInterestMarginOverYear()` | Net interest income over the year, at a yearly rate, on the assets that earned it interest on average (averageEarningAssetsOverYear()): its net interest margin, steadier than a month's (netInterestMargin()). |
| 6976 | 8 | `public double averageEarningAssetsOverYear()` | Its earning assets (earningAssets()) averaged over the months the year's flows cover (monthsInYear()): this month's, and those of the sheets filed at the close of the months before it, read from the year of balance sh... |
| 6986 | 6 | `private static double earningLines(double[] filedSheet)` | The eight lines of one filed sheet that earn interest, added: what earningAssets() was when it was filed. |
| 6998 | 4 | `public double costShareOverYear()` | Its staff and branches over the year as a share of what it earned before them (revenue()): the efficiency ratio, about 50-60% at a real bank. |
| 7004 | 10 | `public double[] statementYearToSave()` | The year of statements, for the save: how many are filed, how many lines each, then the ring's months in slot order. |
| 7021 | 11 | `public void restoreStatementYear(double[] in)` | ...and back. |

### its balance sheet (0.7.13) (lines 7033-7127)

| line | len | member | says |
|---:|---:|---|---|
| 7048 | 12 | **type** `public enum Sheet` | THE LINES OF ITS BALANCE SHEET, as the model books it (THE THREE STATEMENTS): what totalAssets() and totalLiabilities() sum, line by line, the allowance negative, and equity() the residual; then the two deposits it co... |
| 7086 | 30 | `public double sheet(Sheet line)` | A line of its balance sheet as it stands: its reserves at the central bank (the cash it is not borrowing; its placements abroad came home to the central bank in 0.7.0); what the businesses owe it outside the insured m... |
| 7123 | 1 | `public double sheetResidual()` | What its lines leave unexplained: the asset lines, less the liability lines, less equity. |
| 7126 | 1 | `public double yearAgoResidual()` | ...and the same of the sheet a year ago; nothing when none is on file. |

### when the lines do not add up (BI1, 2026-11-20) (lines 7128-7252)

| line | len | member | says |
|---:|---:|---|---|
| 7140 | 3 | `public static boolean addsUp(double residual, double size)` | Whether a residual is within what MoneyAudit.tolerance() allows a book of this size; a residual or a size that is not a finite number is not, so the page says so rather than hiding it. |
| 7145 | 1 | `public double sheetSize()` | The size of the sheet the lines are read against: every line's magnitude, each carrying its own rounding into the sum (the allowance is negative on the page). |
| 7148 | 1 | `public double yearAgoSheetSize()` | ...the sheet a year ago; nothing when none is on file. |
| 7151 | 1 | `public boolean sheetAddsUp()` | True when its lines add up within MoneyAudit.tolerance() of the sheet's size: the page's "Its lines do not add up" is its opposite. |
| 7154 | 1 | `public boolean yearAgoSheetAddsUp()` | ...and the sheet a year ago; true when none is on file, which the page has nothing to say of. |
| 7156 | 6 | `private static double sizeOf(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7164 | 1 | `public double liabilitiesAndEquity()` | The other side of the sheet: its liabilities and its equity together. |
| 7167 | 1 | `public double yearAgoLiabilitiesAndEquity()` | ...and a year ago; nothing when none is on file. |
| 7169 | 6 | `private static double residual(java.util.function.ToDoubleFunction<Sheet> at)` |  |
| 7186 | 10 | `private void fileSheet()` |  |
| 7198 | 1 | `public boolean knowsYearAgo()` | True when the sheet a year before this one is on file: a year played in this build, or a save that carried one. |
| 7201 | 3 | `public double yearAgo(Sheet line)` | A line of the sheet a year before this one; nothing when none is on file. |
| 7206 | 3 | `public double yearAgoLoansToSector(int sector)` | What the sector at this index of Sectors.KEYS owed it a year ago, outside its insured mortgages and interim financing. |
| 7211 | 4 | `public double yearAgoInterimToSector(int sector)` | ...and its interim financing then. |
| 7217 | 11 | `public double[] sheetYearToSave()` | The year of sheets, for the save: how many are filed, the lines and the sectors each holds, then the ring's months in slot order. |
| 7235 | 17 | `public void restoreSheetYear(double[] in)` | ...and back. |

### its rates, in a ladder (lines 7253-7305)

| line | len | member | says |
|---:|---:|---|---|
| 7269 | 22 | **type** `public record Ladder(double policy, double savers, double saversChose, double saversShare, double fundingPo...` | THE LADDER OF ITS RATES at one policy rate, read at one moment: the policy rate; what savers were paid, the rate the bank chose, the share of the policy rate its funding asks it to pass on and the funding position tha... |
| 7275 | 1 | `public double saversOverPolicy()` _(in Bank.Ladder)_ | Savers' rate less the policy rate: under it by the bank's margin on a deposit. |
| 7277 | 1 | `public double transferOverPolicy()` _(in Bank.Ladder)_ | The funds-transfer price over the policy rate: the window's penalty on its share, and the term premium. |
| 7279 | 1 | `public double primeOverTransfer()` _(in Bank.Ladder)_ | Prime over the funds-transfer price: the running costs, the expected loss and the capital charge. |
| 7281 | 1 | `public double parts()` _(in Bank.Ladder)_ | The four parts added up in prime's own order - which is prime. |
| 7283 | 1 | `public double overPrime(double rate)` _(in Bank.Ladder)_ | A borrower's rate over prime: the step each borrower's rung is labelled with - its own risk, or for the carry trade the costs it does not carry. |
| 7285 | 1 | `public double mortgageTransferOverPolicy()` _(in Bank.Ladder)_ | An insured mortgage's money over the policy rate: the window's penalty on its share, and the ten-year term premium. |
| 7287 | 1 | `public double mortgageOverTransfer()` _(in Bank.Ladder)_ | An insured mortgage's rate over its money: running the bank, and the capital its leverage requirement ties up (round 2). |
| 7289 | 1 | `public double mortgageRunning()` _(in Bank.Ladder)_ | ...the first of those two: what running the bank adds to an insured mortgage (0.7.33; the Bank tab worked it out until then), so its money, this and mortgageCapital add up to mortgage. |
| 7293 | 12 | `public Ladder ladder(double policyAnnual)` | The ladder at this policy rate. |

### in words (lines 7306-7377)

| line | len | member | says |
|---:|---:|---|---|
| 7321 | 32 | `public String status()` | THE BANK'S STATE IN ONE SENTENCE, with the figure that decides it: the first thing the Bank tab says. |
| 7355 | 22 | `public String targetReason()` | Why its capital target is what it is, in words: the cap, its worst year, or the standard buffer and why. |

### what its book weighs (lines 7378-7420)

| line | len | member | says |
|---:|---:|---|---|
| 7381 | 1 | **type** `public enum Book` | The eight things on its books that capacity weighs: the four it lends on, the insured mortgages inside the businesses' (0.7.11), the desk's shares, and since 0.7.12 the businesses' bonds it holds and the weight the bo... |
| 7389 | 1 | **type** `public record WeightRow(Book book, double face, double term, double risk, double weighted)` | One row of what the book weighs: its face; the share of it its remaining term counts for (maturityWeight(), on average over its loans - 1 where nothing runs off); its risk weight; and what it weighs, face x term x risk. |
| 7398 | 17 | `public java.util.List<WeightRow> weightTable()` | Every row, the desk's shares included: the weighted column foots to getWeightedBook(). |
| 7416 | 4 | `private static WeightRow weightRow(Book book, double face, double risk, double weighted)` |  |

### its funding (lines 7421-7452)

| line | len | member | says |
|---:|---:|---|---|
| 7424 | 1 | `public double getHouseholdDeposits()` | What the families have banked with it. |
| 7426 | 1 | `public double getSectorDeposits()` | ...and what the businesses hold in credit. |
| 7438 | 5 | `public void restoreDeposits(double household, double sector)` | The deposit book as the month last set it, put back by the load path (FW2, 2026-10-24; F-S1-1). |
| 7445 | 1 | `public double getPaidInPerBranch()` | What its owners put up when a branch opens, in today's money: PAID_IN_PER_BRANCH, reformed, and struck at the expected price level since 0.7.42 (seedConstants()). |
| 7448 | 1 | `public double localDeposits()` | The city's own savings with it: everything banked, less the world's - all of it gathered since 0.7.19 (depositsGathered()). |
| 7451 | 1 | `public double fundingLimit()` | What its funding would carry: what it gathered, lent LEVERAGE times over - the second of capacity()'s two limits. |

### another branch (lines 7453-7466)

| line | len | member | says |
|---:|---:|---|---|
| 7456 | 1 | `public double capacityAnotherBranchWouldAdd()` | The capacity one more branch would add: the capital it would open with, since 0.7.19 - it brings no deposits the bank does not already reach. |
| 7459 | 1 | `public double runningCostPerBranch()` | What a branch cost to run last month on average: the payroll, the repairs and (since 0.7.19) the operating cost the branches past the charter paid, over the branches standing. |
| 7462 | 4 | `public double feeCover()` | This month's fees against this month's running costs, over every branch: what each branch past the first is held to (0.7.19). |

### how its equity moved (lines 7467-7535)

| line | len | member | says |
|---:|---:|---|---|
| 7487 | 34 | **type** `public record EquityMovement(double opening, double kept, double fromShareholders, double fromCity, double ...` | HOW ITS EQUITY MOVED since the month opened, every cause named: what it kept (net income); capital put in by its shareholders at home and abroad, and by the city in a rescue; the founding settlement, the month the cit... |
| 7493 | 6 | `public double residual()` _(in Bank.EquityMovement)_ | What none of the causes explains. |
| 7501 | 8 | `public double scale()` _(in Bank.EquityMovement)_ | The size of the figures residual() is made of, each as a magnitude: what MoneyAudit.tolerance() reads it against (0.7.54). |
| 7519 | 1 | `public boolean addsUp()` _(in Bank.EquityMovement)_ | True when the causes explain the month's change in equity within MoneyAudit.tolerance() of scale() - the rule of the sheet and its split (addsUp(), BI1) - and the page's "Something moved its equity without telling it"... |
| 7528 | 7 | `public EquityMovement equityMovement()` | The month's movement, as it stands. |

### its equity, in two parts (lines 7536-7654)

| line | len | member | says |
|---:|---:|---|---|
| 7584 | 1 | `public boolean knowsEquitySplit()` | True when this bank has kept its equity in two parts since it was founded; false on a save from before 0.7.13's round 2. |
| 7593 | 4 | `public double paidInThisMonth()` | What its owners and the city put in this month: its offerings at home and abroad, new shares, less shares bought back, and the city's capital in a resolution - and since 0.7.14, less the old owners' paid-in written of... |
| 7610 | 6 | `public double retainedThisMonth()` | ...and everything else that moved its equity this month: its net income, less its dividend, the founding settlement, what its creditors absorbed (before 0.7.14), the treasury's buybacks, an older save's allowance - an... |
| 7618 | 1 | `public double paidInCapital()` | Its paid-in capital as it stands. |
| 7621 | 1 | `public double retainedEarnings()` | Its retained earnings as they stand - the Balance sheet page's, not getRetained()'s month's payout. |
| 7624 | 3 | `public double equitySplitResidual()` | What the parts leave unexplained against equity() - paid in, retained and, since 0.7.14, the city's preferred: nothing when every cause is routed, and nothing when !knowsEquitySplit(). |
| 7629 | 3 | `public double equitySplitSize()` | The size of what the split is read against: the magnitudes of its three parts and of equity, each carrying its own rounding into the sum; nothing when !knowsEquitySplit(). |
| 7634 | 1 | `public boolean equitySplitAddsUp()` | True when the parts add up to equity within MoneyAudit.tolerance() of the split's size (see sheetAddsUp()); true when !knowsEquitySplit(), which the page has nothing to say of. |
| 7637 | 1 | `public double paidInOpening()` | Its paid-in capital at the top of the month, for the save; nothing when !knowsEquitySplit(). |
| 7640 | 1 | `public double retainedOpening()` | ...and its retained earnings. |
| 7647 | 6 | `public void restoreEquitySplit(Double paidIn, Double retained)` | The load path: the two counters at the top of the saved month, after the month's lines are restored (restoreMonthLines()). |

