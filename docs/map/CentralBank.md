# CentralBank.java - 1,713 lines · 154 methods · 13 constants · model

`ham/citybuildersim/CentralBank.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's central bank: the balance sheet its money is made on, and the one
> place money is made or destroyed.
> 
> ==================== WHY THIS EXISTS (0.7.0) ====================
> 
> The game had a central bank before this, and it was the rest of the world.
> The commercial bank placed its spare cash ABROAD at the world's 2%
> (Bank.PLACEMENT_RATE) and funded its shortfalls ABROAD at the city's own
> paper rate plus two points plus a stretch (FUNDING_SPREAD,
> FUNDING_STRETCH), so the marginal price of money in the city was not the
> player's: the policy dial
> only floored the lending rate on top, which is why it stopped mattering past
> 17%. And the treasury's overdraft was an emergency note the commercial bank
> bought - free until 0.6.11, and at 27-36% once the bank really paid for it,
> which compounded a broke seed to $193 quadrillion (the-bank-that-never-paid.md
> section 3). A free number had been holding a floor.
> 
> Jerus: "the feds sheet would show how much debt it holds, like debt to
> itself aka money printing."
> 
> So the marginal role comes home. The commercial bank's spare cash sits here
> earning the policy rate; its shortfalls are borrowed from the WINDOW at the
> policy rate plus WINDOW_PENALTY; the treasury's overdraft is ADVANCED from
> here at the policy rate, up to a ceiling in months of its revenue (the
> player's dial since 0.7.2, DEFAULT_ADVANCES_MONTHS until it is moved); and the
> profit on all of it goes back to the treasury as the remittance. Nothing
> lends below what reserves earn, and nothing borrows above what the window
> charges, so the dial is the price of money.
> 
> ==================== WHAT IT IS IN THE AUDIT ====================
> 
> A BOUNDARY PARTICIPANT, like the world and the households - not a pool.
> Every operation below moves money across the edge of MoneyAudit's pools and
> counts itself as ISSUED (central bank to a pool: an advance, interest on
> reserves, the remittance) or RETIRED (a pool to the central bank: a
> repayment, the window's interest, the advances' interest). The audit
> declares both under Scope.MONEY, and the month's issued less retired is the
> change in M0 to the cent (CentralBankCheck). The commercial bank's end of
> each flow moves in Bank.fundToCover() and its pool; the treasury's in
> Game.settleTreasury(). Each method here books both sides of THIS balance
> sheet and returns what the caller moves, so the two ends are one figure.
> 
> ==================== THE TWO SIDES ====================
> 
> ASSETS: advances to the commercial bank (the window), advances to the
> treasury (the overdraft - what "printed" means on the screens), the city's
> paper it holds (its open-market book since 0.7.1, at amortised cost since
> CBAC1: its face, and the premium it paid over it net of discounts, not yet
> amortised - see THE HOLDINGS DIAL), and the vault. The vault is READ from
> ForeignAccounts, not moved: foreign reserves are a central bank's asset and
> the page lists them as this one's, but the treasury still buys and sells
> them and the field stays where the currency's code can see it.
> 
> LIABILITIES: reserves and currency, and together they are M0. Currency is
> zero - nobody in this city holds cash outside the bank - and kept so that
> the day somebody does, it has a line.
> 
> RESERVES ARE A LEDGER OF WHAT THIS BANK HAS MADE, not a reading of the
> commercial bank's till, and that is the one place this balance sheet reads
> differently from a textbook's. In a city with one bank and no cash in hand
> ... (33 more lines in the source)

**Uses:** [DecisionLog](DecisionLog.md) (7), [HoldingsRules](HoldingsRules.md) (3), [MoneyAudit](MoneyAudit.md) (1)

**Used by (49):** [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [Bank](Bank.md), [BankCheck](BankCheck.md), [BankLabels](BankLabels.md), [BankRules](BankRules.md), [BankRulesCheck](BankRulesCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankScreen](CentralBankScreen.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [CentralBankStatements](CentralBankStatements.md), [CentralDials](CentralDials.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [Danger](Danger.md), [DebtManager](DebtManager.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignCheck](ForeignCheck.md), [FundCheck](FundCheck.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GapFunding](GapFunding.md), [GapFundingCheck](GapFundingCheck.md), [GdpOverYearCheck](GdpOverYearCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentScreen](GovernmentScreen.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [IssueCapCheck](IssueCapCheck.md), [LongPlaytest](LongPlaytest.md), [MoneyAudit](MoneyAudit.md), [MoneyBench](MoneyBench.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [ReformPanelTwin](ReformPanelTwin.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md)

## Sections

| line | section |
|---:|---|
| 122 | · the dials |
| 150 | · the balance sheet |
| 252 | · the month |
| 286 | · the city's life |
| 357 | THE WINDOW |
| 474 | THE TREASURY |
| 633 | THE HOLDINGS DIAL (0.7.1) |
| 949 | THE DEFENCE (0.7.2) |
| 1122 | THE CEILING |
| 1170 | READING |
| 1295 | ITS OWN STATEMENTS (CBK1, 2026-11-26) |
| 1510 | THE SAVE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 1324 | `CentralBank.Line.WINDOW_INTEREST` |  |
| 1324 | `CentralBank.Line.ADVANCES_INTEREST` |  |
| 1324 | `CentralBank.Line.PAPER_COUPONS` |  |
| 1324 | `CentralBank.Line.PAPER_GAINS` |  |
| 1324 | `CentralBank.Line.RESERVES_INTEREST` |  |
| 1325 | `CentralBank.Line.PROFIT` |  |
| 1325 | `CentralBank.Line.LOSS_RECOVERED` |  |
| 1325 | `CentralBank.Line.TO_REMIT` |  |
| 1325 | `CentralBank.Line.LOSS_ADDED` |  |
| 1325 | `CentralBank.Line.REMITTED` |  |
| 1326 | `CentralBank.Line.ADVANCED_TO_BANK` |  |
| 1326 | `CentralBank.Line.ADVANCED_TO_TREASURY` |  |
| 1326 | `CentralBank.Line.BOUGHT_PAPER` |  |
| 1326 | `CentralBank.Line.BOUGHT_FROM_BANK` |  |
| 1326 | `CentralBank.Line.BOUGHT_FROM_HOUSEHOLDS` |  |
| 1326 | `CentralBank.Line.BOUGHT_FROM_WORLD` |  |
| 1327 | `CentralBank.Line.BOUGHT_AT_ISSUE` |  |
| 1327 | `CentralBank.Line.PAR_AT_ISSUE` |  |
| 1327 | `CentralBank.Line.DOLLARS_BOUGHT` |  |
| 1327 | `CentralBank.Line.GOLD_MINTED` |  |
| 1328 | `CentralBank.Line.REPAID_BY_BANK` |  |
| 1328 | `CentralBank.Line.REPAID_BY_TREASURY` |  |
| 1328 | `CentralBank.Line.SOLD_PAPER` |  |
| 1328 | `CentralBank.Line.PAPER_REDEEMED` |  |
| 1328 | `CentralBank.Line.BOUGHT_BACK` |  |
| 1328 | `CentralBank.Line.GOLD_REDEEMED` |  |
| 1329 | `CentralBank.Line.DEFENDED` |  |
| 1329 | `CentralBank.Line.ISSUED` |  |
| 1329 | `CentralBank.Line.RETIRED` |  |
| 1329 | `CentralBank.Line.M0_AT_START` |  |
| 1330 | `CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE` |  |
| 1332 | `CentralBank.Line.BOUGHT_AT_AUCTION` | CBK2: the auction share, after every line before it (a save keeps its lines in this order, led by their count). |
| 1332 | `CentralBank.Line.PAR_AT_AUCTION` |  |
| 1334 | `CentralBank.Line.PAPER_ACCRETED` | CBAC1: its premium amortised or discount accreted, in the profit, after every line before it. |
| 1339 | `CentralBank.Sheet.WINDOW` |  |
| 1339 | `CentralBank.Sheet.TREASURY` |  |
| 1339 | `CentralBank.Sheet.PAPER` |  |
| 1339 | `CentralBank.Sheet.REDEMPTION_DUE` |  |
| 1339 | `CentralBank.Sheet.VAULT` |  |
| 1339 | `CentralBank.Sheet.ASSETS` |  |
| 1339 | `CentralBank.Sheet.RESERVES` |  |
| 1339 | `CentralBank.Sheet.CURRENCY` |  |
| 1339 | `CentralBank.Sheet.LIABILITIES` |  |
| 1339 | `CentralBank.Sheet.EQUITY` |  |
| 1340 | `CentralBank.Sheet.LOSS_CARRIED` |  |
| 1340 | `CentralBank.Sheet.REMITTANCE_DUE` |  |
| 1340 | `CentralBank.Sheet.WINDOW_INTEREST_DUE` |  |
| 1342 | `CentralBank.Sheet.PAPER_PREMIUM` | CBAC1: the premium on its paper not yet amortised, net of discounts (its own discount, the sign turned), an asset beside PAPER's face. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 125 | `CentralBank.WINDOW_PENALTY` | `.0025` | What the window charges over the policy rate: a quarter of a point since 0.7.7 (a point before), the Bank of Canada's own spread - its Bank Rate is the overnight target plus 25 basis points - so borrowing reserves alw... |
| 127 | `CentralBank.WINDOW_ARREARS_PENALTY` | `.05` | Past-due window obligations pay 500 basis points above the applicable loan rate (Federal Reserve OC10 4.2). |
| 130 | `CentralBank.DEFAULT_ADVANCES_MONTHS` | `6` | The most the treasury may owe this bank, in months of its trailing revenue, until the player moves the dial (advancesCeilingMonths): the ceiling a new city opens with and an older save reads; past it the arrears rule ... |
| 133 | `CentralBank.MAX_ADVANCES_CEILING` | `36` | The highest the player may set that ceiling, in months of revenue - three years: a bound on the dial, not a policy. |
| 136 | `CentralBank.REVENUE_MONTHS` | `12` | How many months of the treasury's revenue the ceiling is averaged over. |
| 139 | `CentralBank.MAX_QE_SHARE` | `1.0` | The most of the city's term paper the holdings dial may aim at: all of it since 0.7.15, half before - Jerus: "central bank bond holding can ve 100% if one wants", a backstop for when the bank and investors will not ho... |
| 142 | `CentralBank.FULL_COMPRESSION_SHARE` | `.5` | The holding at which the term premium is wholly compressed: half the term paper, where it has been since 0.7.1 - MAX_QE_SHARE's value until the dial went past it (DebtManager.compression()). |
| 145 | `CentralBank.QE_SPEED` | `.25` | The most it moves its book in a month: this share of the larger of the dial and the setting before it, of the term paper outstanding - a quarter, so a move from one setting to another, buying toward a new target or se... |
| 148 | `CentralBank.QE_COMPRESSION` | `1.0` | How much of the term premium a holding of FULL_COMPRESSION_SHARE takes away: all of it, at 1. |
| 1268 | `CentralBank.FINANCING_MONTHS` | `12` | How many months financedLately is read over: its payments fall a twelfth a month, about a year's. |
| 1345 | `CentralBank.LINES` | `Line.values()` |  |
| 1346 | `CentralBank.SHEETS` | `Sheet.values()` |  |
| 1349 | `CentralBank.SHEET_MONTHS` | `12` | How many months of its sheet it keeps, for the balance sheet's year-ago column: a year, the commercial bank's. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 101 | `private transient DecisionLog decisions` | Where the player's change to its holdings dial or its advances ceiling is written (DecisionLog, 0.7.23); null for one no city holds. |
| 113 | `private final HoldingsRules holdingsRules` | Its rules for the holdings (CBK2): the pace, how the book shrinks, the auction share and the law on direct purchases. |
| 153 | `private double advancesToBank` | Advances to the commercial bank at the window: what its funding past its deposits owes here. |
| 161 | `private double windowDeferred` | What the last settle asked the bank to repay and the reserves could not take (repayFromBank()): owed here past what its funding needs, and priced at the window's rate in the next month (Bank.fundToCover()). |
| 164 | `private double windowInterestDue` | Accrued window interest not yet collected: a receivable, never an unsecured monetary advance. |
| 166 | `private double windowInterestDueChange` | The month's signed accrual less collection, saved separately from the closing receivable. |
| 169 | `private double advancesToTreasury` | Advances to the treasury: its overdraft, funded by money this bank made. |
| 172 | `private double moneyScale` | One founding unit in current money, for arithmetic tolerances. |
| 180 | `private double paperHeld` | The city's paper this bank holds, AT FACE - principal, the one convention for every holder, and the figure the holdings dial is a share of. |
| 192 | `private double paperDiscount` | ITS OWN DISCOUNT ON THAT PAPER (CBAC1): its face less what this bank carries it at, signed - a premium it paid over face below nothing, a discount above - every line's own (Debt.centralBankAccrete(), the book's DebtMa... |
| 201 | `private double targetShare` | The holdings dial (0.7.1): the share of the city's outstanding domestic TERM paper - serials and term loans, not notes - this bank aims to hold, 0 to MAX_QE_SHARE (a half until 0.7.15, all of it since). |
| 209 | `private double previousTarget` | ...and the setting before it: the pace is struck from the larger of the two, so selling a book down to a dial of nothing goes at the pace it was bought at rather than slowing for ever as it shrinks. |
| 218 | `private double redemptionDue, redemptionGainDue` | What the treasury paid for this bank's share of a bond it bought back between two presses, and the gain or loss on it against face, both settled at the top of the next month - the money retired there, inside the audit... |
| 221 | `private double reserves` | What this bank owes the banking system: every dollar it has made and not taken back. |
| 224 | `private double currency` | Cash in circulation outside the bank. |
| 235 | `private double lossCarried` | A LOSS IS NOT REMITTED. |
| 238 | `private double remittanceDue` | Last month's profit, owed to the treasury and paid at the top of this one. |
| 250 | `private double advancesCeilingMonths` | THE CEILING AS A DIAL (0.7.2): the most the treasury may owe here, in months of its trailing revenue, 0 to MAX_ADVANCES_CEILING. |
| 254 | `private double issued, retired` |  |
| 255 | `private double advancedToBank, repaidByBank` |  |
| 256 | `private double advancedToTreasury, repaidByTreasury` |  |
| 258 | `private double repaymentMet` | The reserves the treasury's repayment met this month, the most it could take (NO MORE THAN IT MADE); a month's figure, not saved: read in the month it is made. |
| 259 | `private double interestOnReserves, windowInterest, advancesInterest` |  |
| 260 | `private double remitted` |  |
| 262 | `private double boughtPaper, soldPaper, paperCoupons, paperRedeemed, boughtBack, paperGains` | The holdings' month (0.7.1): paid for paper and received for it, the coupons and principal on it, what a buyback redeemed, and the gains and losses against face. |
| 264 | `private double paperAccreted` | ...and its premium amortised (below nothing) or discount accreted, by the interest method, every line's (CBAC1): not cash, in the profit. |
| 266 | `private double boughtFromHouseholds` | ...and of what it paid for paper, what it paid the households for theirs (0.7.15): money made and paid straight into their savings. |
| 268 | `private double boughtFromWorld` | ...and what it paid the world for the city's paper it holds (CD2, slice 5): money made and paid abroad. |
| 270 | `private double boughtAtIssue, parAtIssue` | ...and what it paid the treasury at issue, and the par it took, rolling its own maturing paper (0.7.15, round 2): money made into the treasury's cash. |
| 272 | `private double boughtAtAuction, parAtAuction` | ...and what it paid the treasury for its auction share (CBK2): new paper past its own rollover, under the law on direct purchases, and its par. |
| 274 | `private double defendedThisMonth` | The defence's month (0.7.2): the local price of the vault's dollars sold at this month's reprice - equity spent, not money destroyed. |
| 276 | `private double dollarsBought` | The mirror of the defence (XR2): the local price of the dollars it bought for the vault this month at the strong edge of a band or a peg, in money made and paid abroad for them. |
| 278 | `private double goldRedeemed` | The gold's own defence (FB14): the local price of the gold the mint paid out at the last reprice under Gold, retired here this month - M0 falls with the gold (THE GOLD'S OWN DEFENCE). |
| 281 | `private double goldMinted` | New D$ paid for domestically mined gold this month (GD4). |
| 284 | `private double goldMintedLifetime` | New D$ paid for domestically mined gold since founding (GD4). |
| 289 | `private double printedLifetime` | Advanced to the treasury since founding - "printed since founding". |
| 290 | `private double issuedLifetime, retiredLifetime, remittedLifetime` |  |
| 292 | `private double boughtPaperLifetime, soldPaperLifetime` | Paid for the city's paper and received for it since founding (0.7.1). |
| 294 | `private double boughtFromHouseholdsLifetime` | ...and of what it paid, what it paid the households since founding (0.7.15). |
| 296 | `private double boughtAtIssueLifetime, parAtIssueLifetime` | ...and what it paid at issue for its own maturing paper rolled, and the par, since founding (0.7.15, round 2). |
| 298 | `private double boughtAtAuctionLifetime, parAtAuctionLifetime` | ...and what it paid for its auction share, and the par, since founding (CBK2). |
| 307 | `private double financedLately` | WHAT IT HAS LENT THE TREASURY AT AUCTION LATELY (CBK2): its auction share's payments, each month's added and the whole falling a FINANCING_MONTHS-th a month - about the last year's, the measure the real cases are size... |
| 309 | `private double defendedLifetime` | Spent defending the currency since founding (0.7.2): the vault's dollars at the rates they were sold at. |
| 311 | `private double dollarsBoughtLifetime` | ...and what it paid, in money made, for the dollars it bought for the vault since founding (XR2). |
| 313 | `private double goldRedeemedLifetime` | ...and the gold the mint paid out under Gold since founding, the D$ it took back retired (FB14). |
| 315 | `private double goldRedeemDue` | The local price of the gold the mint paid out at the last reprice, owed here and retired at the top of the next month (FB14; settleGoldRedeemed()). |
| 318 | `private final double[] revenue` | The treasury's revenue, the last REVENUE_MONTHS of it, for the ceiling. |
| 319 | `private int revenueFilled, revenueNext` |  |
| 322 | `private final java.util.function.DoubleSupplier vault` | Where the vault is read from. |
| 367 | `private java.util.function.DoubleSupplier windowCapacity` |  |
| 433 | `WindowProbe windowProbeForTest` | Where the playtest's audit reads what the window was struck under (LongPlaytest.WindowWatch). |
| 1352 | `private double struckProfit, lossRecovered, toRemit, lossAdded` | What closeMonth() struck this month: the profit, and of it what made good a loss carried and what is owed the treasury; or the loss it carried. |
| 1354 | `private double m0AtStart` | M0 as this month opened, before anything moved (fileMonth()). |
| 1356 | `private final double[] lastLines` | Last month's lines, in Line's order, and how many months have been filed since founding (or since an older save was opened). |
| 1357 | `private int monthsFiled` |  |
| 1359 | `private final double[][] sheetRing` | The sheet at the end of each of the last SHEET_MONTHS months, a ring, and how many have been filed. |
| 1360 | `private int sheetsFiled` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 98 | 1616 | **type** `public final class CentralBank` | The city's central bank: the balance sheet its money is made on, and the one place money is made or destroyed. |
| 104 | 1 | `public void recordTo(DecisionLog log)` | Wires this to its city's decision log (Game.buildWorld()). |
| 116 | 1 | `public HoldingsRules holdingsRules()` | The holdings' rules (CBK2). |
| 118 | 3 | `private void decided(String kind, String label)` |  |

### the dials (lines 122-149)

### the balance sheet (lines 150-251)

### the month (lines 252-285)

### the city's life (lines 286-356)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 1 | `public CentralBank()` |  |
| 326 | 3 | `public CentralBank(java.util.function.DoubleSupplier vault)` |  |
| 334 | 19 | `public void startMonth()` | Clears the month's flows. |
| 354 | 1 | `private void issue(double x)` |  |
| 355 | 1 | `private void retire(double x)` |  |

### THE WINDOW (lines 357-473)

| line | len | member | says |
|---:|---:|---|---|
| 370 | 3 | `public void setWindowCapacity(java.util.function.DoubleSupplier capacity)` | The borrower's lendable collateral, supplied by the bank; never reconstructed from M0. |
| 374 | 1 | `public double getWindowCapacity()` |  |
| 377 | 4 | `public double advanceToBank(double x)` | Money made and lent to the commercial bank, capped by its remaining eligible collateral. |
| 383 | 8 | `private double issueWindowAdvance(double x)` | Posts an amount already capped in this operation; no economic mutation intervenes. |
| 398 | 8 | `public double repayFromBank(double x)` | ...and repaid, which destroys it: no more than this bank has made (its reserves), as settleGoldRedeemed() retires, and the rest left owed here for the next settle. |
| 413 | 12 | `public void settleWindow(double owed)` | Brings the window to what the bank owes past its deposits, once a month at the settle: advances the difference or takes the repayment. |
| 427 | 4 | **type** `interface WindowProbe` | Told of each settle of the window, false as it opens and true once it has closed, and of each advance as it is posted (WM1). |
| 428 | 1 | `void settle(boolean closed)` _(in CentralBank.WindowProbe)_ |  |
| 429 | 1 | `void advanced(double x)` _(in CentralBank.WindowProbe)_ |  |
| 436 | 1 | `public double getWindowDeferred()` | What the last settle left owed past the bank's funding, the reserves short of it: the next month's charge prices what the tranche has not grown back into. |
| 439 | 6 | `public double payInterestOnReserves(double x)` | Interest on reserves: the policy rate on the bank's spare cash, paid in money made for it. |
| 452 | 21 | `public double chargeWindow(double x)` | Accrues the window's bill and collects what reserves can pay, including older unpaid interest. |

### THE TREASURY (lines 474-632)

| line | len | member | says |
|---:|---:|---|---|
| 513 | 1 | `private double takable(double x)` | What of a payment this bank can take back in its own money: no more than it has made and not taken back (its reserves), never under nothing. |
| 524 | 15 | `private double takeFromTreasury(double x)` | A treasury payment of x to this bank, booked on its own line by the caller first: retired whole, the part past the reserves lent back on the overdraft as it is paid (NO MORE THAN IT MADE), so M0 falls by what the rese... |
| 541 | 8 | `public double advanceToTreasury(double x)` | The treasury's shortfall, advanced in money made for it. |
| 551 | 9 | `public double repayFromTreasury(double x)` | ...and repaid out of cash above zero, which destroys it: no further than the reserves, the rest still owed (NO MORE THAN IT MADE). |
| 562 | 3 | `public double advancesInterestDue(double policyAnnual)` | What a month on the advances outstanding costs at this policy rate. |
| 567 | 3 | `public static double advanceRate(double policyAnnual)` | The rate a year the advances are charged at this policy rate: the rate itself, never below nothing. |
| 572 | 3 | `public static double interestOn(double advance, double policyAnnual)` | What a month on this much of the advances costs at this policy rate - advancesInterestDue()'s sum, for an advance not yet drawn (UX16: the overdraft a build page quotes). |
| 577 | 5 | `public double chargeAdvances(double x)` | The treasury's interest on its advances: income here, and money destroyed; past the reserves, lent back on the overdraft (NO MORE THAN IT MADE). |
| 590 | 9 | `public double remit()` | The profit, to the treasury: last month's, struck at closeMonth() and paid at the top of this one - a revenue line, "Central bank remittance". |
| 612 | 15 | `public void closeMonth()` | Strikes the month's profit and decides what is owed to the treasury. |
| 629 | 3 | `public double monthProfit()` | This month's income less what reserves cost, so far. |

### THE HOLDINGS DIAL (0.7.1) (lines 633-948)

| line | len | member | says |
|---:|---:|---|---|
| 704 | 9 | `public double buyPaper(double price, double face)` | Buys this much face for this price, in money made for it. |
| 723 | 6 | `public double buyPaperFromHouseholds(double price, double face)` | Buys this much face from the households for this price, in money made for them (0.7.15): the paper the bank could not sell it. |
| 738 | 5 | `public double buyPaperFromWorld(double price, double face)` | Buys this much face from the world for this price (CD2, slice 5), in money made for it, the last the dial reaches: the same purchase as buyPaper(), counted apart because the money made leaves the city for the world - ... |
| 754 | 10 | `public double buyAtAuction(double price, double face)` | Its auction share (CBK2): this much face of the city's new term paper, past its own rollover, for this price - the auction's own on each unit of face - paid to the treasury in money made for it, under the law on direc... |
| 776 | 10 | `public double buyAtIssue(double price, double face)` | Its add-on at issue (0.7.15, round 2): this much face of the city's new paper for this price - the issue's own price on each unit of face - paid to the treasury in money made for it. |
| 797 | 6 | `public double saleRoom()` | This bank's part of what an open-market sale may fetch: the reserves it is paid in (NO MORE THAN IT MADE), never under nothing, less what the top of the next month takes back of them first, in the month's own order an... |
| 805 | 3 | `public double sellPaper(double price, double face)` | ...and sells it back, which destroys the price; its own discount on the face leaves with it pro rata to the book (see the next). |
| 813 | 10 | `public double sellPaper(double price, double face, double own)` | ...with `own`, its own discount on the face sold, the lines' (Debt.sell() returns it): the gain is the price less what it carried the face at, the face less its own (CBAC1; against face until then). |
| 825 | 4 | `private double ownOn(double face)` | Its own discount on this much of its face, pro rata to the book, and all of it on the whole book: for a caller with no lines. |
| 835 | 5 | `public void takeAccretion(double step)` | ITS PREMIUM AMORTISED, ITS DISCOUNT ACCRETED (CBAC1): the month's step on its own discount by the interest method, every line's (DebtManager.getAccretedForCentralBank(), struck in processAllDebts() before the month's ... |
| 842 | 5 | `public double takeCoupon(double x)` | The coupon on its share, from the treasury: income here, and money destroyed; past the reserves, lent back on the overdraft (NO MORE THAN IT MADE). |
| 852 | 6 | `public double takePrincipal(double x)` | Principal repaid on its share: off the book at face, and destroyed; past the reserves, rolled into the overdraft (NO MORE THAN IT MADE). |
| 865 | 3 | `public void paperBoughtBack(double price, double face)` | The treasury buys back a bond this bank holds part of, between two presses: the face comes off the book now, and the price and the gain against face wait for the top of the next month (settleRedemptions()), where the ... |
| 870 | 6 | `public void paperBoughtBack(double price, double face, double own)` | ...with `own`, its own discount on the face bought back, the line's: the gain is the price less what it carried it at (CBAC1). |
| 882 | 9 | `public double settleRedemptions()` | ...and settled: the price destroyed, the gain into this month's profit; past the reserves, lent back on the overdraft (NO MORE THAN IT MADE). |
| 893 | 1 | `public double getRedemptionDue()` | What the treasury has paid for this bank's share of a buyback and it has not yet settled: carried in the treasury's pool until it has. |
| 895 | 1 | `public double getTargetShare()` |  |
| 896 | 1 | `public double getPreviousTarget()` |  |
| 899 | 8 | `public void setTargetShare(double share)` | The dial, held to 0..MAX_QE_SHARE. |
| 915 | 3 | `public void restoreTargetShare(double share)` | The dial as a save left it, WITHOUT moving the memory of where it was: the load path's setter. |
| 927 | 7 | `public double stepFor(double termPrincipal)` | The most the book may move this month, at face, against this much term paper outstanding: the pace dial's share of it (CBK2), or at Auto, the pace before CBK2, QE_SPEED of the larger of the dial, the setting before it... |
| 944 | 4 | `public double runoffCap(double termPrincipal)` | THE RUNOFF'S CAP (CBK2): the most of its maturing paper past its dial it lets run off in a month rather than roll, at face. |

### THE DEFENCE (0.7.2) (lines 949-1121)

| line | len | member | says |
|---:|---:|---|---|
| 1007 | 5 | `public void dollarsSold(double local)` | The vault's dollars were sold at the reprice for this much local money. |
| 1014 | 1 | `public double getDefendedThisMonth()` | Spent defending the currency at this month's reprice, at the rate the dollars were sold at. |
| 1016 | 1 | `public double getDefendedLifetime()` | ...and since founding. |
| 1023 | 1 | `public double vaultSpent()` | Spent defending the currency since founding: the local price of every dollar the defence has sold. |
| 1033 | 7 | `public double buyDollarsForVault(double local)` | Pays this much local money, made for the purpose, for the dollars the vault bought at the strong edge (the mirror of the defence; Game .settleTheEdge()). |
| 1064 | 4 | `public void goldPaidOut(double local)` | The gold the mint paid out at this month's reprice under Gold fetched this much local money: owed here, and retired at the top of the next month. |
| 1073 | 13 | `public double settleGoldRedeemed()` | Retires what the gold paid out at the last reprice fetched (Game, at the top of the month, beside settleTheEdge()): M0 down by it, up to what this bank has made, and the rest booked as a defence's (dollarsSold()). |
| 1088 | 1 | `public double getGoldRedeemed()` | What the gold the mint paid out retired this month, M0 down by it (FB14). |
| 1090 | 1 | `public double getGoldRedeemedLifetime()` | ...and since founding. |
| 1092 | 1 | `public double getGoldRedeemDue()` | ...and what the last reprice's gold fetched, still to be retired at the top of the next month. |
| 1101 | 1 | `public double vaultInNewMoney()` | What the vault holds in money this bank made, net: the dollars it bought at the strong edge in new money, and the gold the mint bought from the city's own miners in new money (GD4; GM1), less what the gold it paid out... |
| 1104 | 6 | `public void mintGold(double local)` | Issues the mint's payment to a domestic miner, thousands of D$ (GD4): M0 up with the vault's gold, equity where it was (vaultInNewMoney()). |
| 1112 | 1 | `public double getGoldMinted()` | The month's domestic mint payment, kept on save for the audit and the books. |
| 1115 | 1 | `public double getGoldMintedLifetime()` | The domestic mint's new money since founding. |
| 1118 | 1 | `public double getDollarsBought()` | What it paid, in new money, for the dollars it bought for the vault this month. |
| 1120 | 1 | `public double getDollarsBoughtLifetime()` | ...and since founding. |

### THE CEILING (lines 1122-1169)

| line | len | member | says |
|---:|---:|---|---|
| 1125 | 6 | `public void noteRevenue(double monthRevenue)` | Files a month of the treasury's revenue, for the ceiling. |
| 1133 | 6 | `public double trailingRevenue()` | The treasury's revenue a month, averaged over what has been filed. |
| 1141 | 1 | `public double ceiling()` | The most the treasury may owe here before the arrears rule decides who is paid: the dial's months of its trailing revenue. |
| 1144 | 4 | `public double ceilingAt(double months)` | ...at a ceiling of the caller's, in months (0.7.36): what the dial would allow at that setting, held to its range - the Policy tab's ceiling preview. |
| 1150 | 1 | `public double getAdvancesCeilingMonths()` | The ceiling dial, in months of revenue. |
| 1153 | 10 | `public void setAdvancesCeilingMonths(double months)` | Sets the ceiling dial, held to 0..MAX_ADVANCES_CEILING; a number that is not one reads the default. |
| 1165 | 1 | `public double headroom()` | What the treasury may still draw for anything that is not a promise. |
| 1168 | 1 | `public boolean ceilingBound()` | True once the treasury owes the ceiling or more. |

### READING (lines 1170-1294)

| line | len | member | says |
|---:|---:|---|---|
| 1172 | 1 | `public double getAdvancesToBank()` |  |
| 1173 | 1 | `public double getAdvancesToTreasury()` |  |
| 1174 | 1 | `public double getPaperHeld()` |  |
| 1176 | 1 | `public double getPaperDiscount()` | CBAC1: its own discount on its paper, signed (a premium below nothing): the face less what it carries it at. |
| 1178 | 1 | `public double getPaperCarried()` | ...and what it carries the paper at: amortised cost, the face less its own discount. |
| 1180 | 1 | `public double getVault()` | The vault, at today's rate, read from ForeignAccounts. |
| 1181 | 1 | `public double getReserves()` |  |
| 1182 | 1 | `public double getCurrency()` |  |
| 1184 | 3 | `public double totalAssets()` |  |
| 1189 | 1 | `public double m0()` | M0: everything this bank owes, which is every dollar it has made and not taken back. |
| 1196 | 1 | `public double m0AfterGoldDue()` | M0 as the gold's cover reads it (FB14; REV-FB14): m0() less what the gold paid out at the last reprice will retire at the top of the next month (settleGoldRedeemed(), up to the reserves), so the cover shown between th... |
| 1199 | 1 | `public double goldRetirable()` | ...and what a further sale of gold could still retire, M0 down by it: the reserves past the due, never under nothing (settleGoldRedeemed()'s cap). |
| 1201 | 1 | `public double totalLiabilities()` |  |
| 1203 | 1 | `public double equity()` |  |
| 1205 | 1 | `public double getLossCarried()` |  |
| 1206 | 1 | `public double getRemittanceDue()` |  |
| 1208 | 1 | `public double getIssued()` |  |
| 1209 | 1 | `public double getRetired()` |  |
| 1212 | 1 | `public double getM0Moved()` | What M0 moved by this month: the money made less the money destroyed (0.7.32, the Finances tab's THIS MONTH, which subtracted them itself). |
| 1213 | 1 | `public double getAdvancedToBank()` |  |
| 1214 | 1 | `public double getRepaidByBank()` |  |
| 1216 | 1 | `public double getAdvancedToTreasury()` | Printed this month: what was advanced to the treasury. |
| 1217 | 1 | `public double getRepaidByTreasury()` |  |
| 1219 | 1 | `public double getRepaymentMet()` | The reserves the month's repayment of the overdraft met, the most it could take back (NO MORE THAN IT MADE; REV-GM1). |
| 1220 | 1 | `public double getInterestOnReserves()` |  |
| 1221 | 1 | `public double getWindowInterest()` |  |
| 1222 | 1 | `public double getWindowInterestDue()` |  |
| 1224 | 1 | `public double getWindowInterestCollected()` | Cash received this month: the accrued bill less the saved change in what remains uncollected. |
| 1225 | 1 | `public double getAdvancesInterest()` |  |
| 1227 | 1 | `public double getRemitted()` | The remittance paid to the treasury this month. |
| 1229 | 1 | `public double getBoughtPaper()` | The holdings' month (0.7.1). |
| 1230 | 1 | `public double getSoldPaper()` |  |
| 1231 | 1 | `public double getPaperCoupons()` |  |
| 1232 | 1 | `public double getPaperRedeemed()` |  |
| 1234 | 1 | `public double getBoughtBack()` | What a buyback redeemed of its paper, settled this month. |
| 1236 | 1 | `public double getPaperAccreted()` | CBAC1: the month's premium amortised (below nothing) or discount accreted on its paper, in its profit. |
| 1237 | 1 | `public double getPaperGains()` |  |
| 1238 | 1 | `public double getBoughtPaperLifetime()` |  |
| 1239 | 1 | `public double getSoldPaperLifetime()` |  |
| 1241 | 1 | `public double getBoughtFromHouseholds()` | Of what it paid for paper this month, what it paid the households (0.7.15); the treasury at issue, getBoughtAtIssue() (round 2); the rest it paid the bank. |
| 1243 | 1 | `public double getBoughtFromWorld()` | ...and the world (CD2, slice 5). |
| 1245 | 1 | `public double getBoughtFromHouseholdsLifetime()` | ...and since founding. |
| 1247 | 1 | `public double getBoughtAtIssue()` | What it paid the treasury this month for its add-ons at issue, rolling its own maturing paper (0.7.15, round 2). |
| 1249 | 1 | `public double getParAtIssue()` | ...their par: what of its maturing paper it rolled this month. |
| 1251 | 1 | `public double getBoughtAtIssueLifetime()` | ...and since founding, what it paid. |
| 1253 | 1 | `public double getParAtIssueLifetime()` | ...and the par. |
| 1255 | 1 | `public double getBoughtAtAuction()` | What it paid the treasury this month for its auction share (CBK2): new paper past its rollover, money made. |
| 1257 | 1 | `public double getParAtAuction()` | ...its par. |
| 1259 | 1 | `public double getBoughtAtAuctionLifetime()` | ...and since founding, what it paid. |
| 1261 | 1 | `public double getParAtAuctionLifetime()` | ...and the par. |
| 1263 | 1 | `public double getFinancedLately()` | What it has lent the treasury at auction lately: see financedLately. |
| 1265 | 1 | `void setFinancedLatelyForTest(double lately)` | A check's own lending lately (GdpOverYearCheck, section 9): the month turns it as it turns what it lent. |
| 1277 | 6 | `public void turnFinancing()` | The month's turn of what it lent the treasury at auction lately (CBK2): the whole falls a FINANCING_MONTHS-th and this month's auction share joins it; read against a year's GDP (financedShare()), the share Expectation... |
| 1285 | 4 | `public double financedShare(double yearGdp)` | What it has lent the treasury at auction lately over a year's GDP: 0 with nothing lent, unbounded with no GDP. |
| 1290 | 1 | `public double getPrintedLifetime()` |  |
| 1291 | 1 | `public double getIssuedLifetime()` |  |
| 1292 | 1 | `public double getRetiredLifetime()` |  |
| 1293 | 1 | `public double getRemittedLifetime()` |  |

### ITS OWN STATEMENTS (CBK1, 2026-11-26) (lines 1295-1509)

| line | len | member | says |
|---:|---:|---|---|
| 1323 | 13 | **type** `public enum Line` | A line of its month, as its own pages read it: what this month booked, and last month's beside it (lastMonth()). |
| 1338 | 6 | **type** `public enum Sheet` | ...and a line of its balance sheet, as they read it: this month's and a year ago's (yearAgo()). |
| 1363 | 8 | `private void fileMonth()` | Last month's lines and its sheet filed, and M0 noted as this month opens: startMonth()'s first step. |
| 1373 | 5 | `private void forgetFiled()` | Nothing filed: a bank whose last month and year ago are not known (reset()). |
| 1380 | 38 | `public double thisMonth(Line line)` | One line of this month, as booked so far. |
| 1420 | 38 | `private void restoreLine(Line line, double v)` | ...the save's way back in, for every line but the one worked out from the others (BOUGHT_FROM_BANK). |
| 1463 | 1 | `public boolean knowsLastMonth()` | Whether last month is known: two months filed, since the first filing is of a month nobody played here - the one before a city's first, or the month an older save was opened in, whose lines that save did not keep. |
| 1466 | 1 | `public double lastMonth(Line line)` | One line of last month; 0 until it is known. |
| 1469 | 1 | `public double getBoughtFromBank()` | What it paid the commercial bank for paper this month: the rest of getBoughtPaper() once the households, the world and the treasury at issue are out. |
| 1472 | 1 | `public double getStruckProfit()` | What closeMonth() struck as this month's profit (a loss negative): monthProfit() at the strike. |
| 1474 | 1 | `public double getLossRecovered()` | ...of a profit, what made good a loss carried from before. |
| 1476 | 1 | `public double getToRemit()` | ...and the rest, owed to the treasury and paid at the top of the next month (remit()). |
| 1478 | 1 | `public double getLossAdded()` | ...or a loss, carried to be made good from future profit and not remitted. |
| 1480 | 1 | `public double getM0AtStart()` | M0 as this month opened, before anything moved: M0 now less it is getM0Moved() in a month with no reform in it. |
| 1483 | 18 | `public double sheet(Sheet line)` | One line of the sheet now. |
| 1503 | 1 | `public boolean knowsYearAgo()` | Whether a year of sheets is filed, so a year ago is known. |
| 1506 | 3 | `public double yearAgo(Sheet line)` | One line of the sheet as it stood a year ago, at the end of the month twelve before this one; 0 until a year is filed. |

### THE SAVE (lines 1510-1713)

| line | len | member | says |
|---:|---:|---|---|
| 1531 | 50 | `public double[] toSaveArray()` | Everything above that is state rather than this month's flow, as one array under its own key (DataSave.centralBank). |
| 1582 | 61 | `public void restore(double[] saved)` |  |
| 1645 | 24 | `public void reset()` | An empty bank: nothing lent, nothing made. |
| 1671 | 1 | `void seedMoneyTolerance(double unit)` | Restores the currency scale used by arithmetic tolerances. |
| 1678 | 35 | `public void redenominate(double scale)` | Every figure on this balance sheet, in the new unit. |

