# TreasuryFund.java - 1,515 lines · 191 methods · 15 constants · model

`ham/citybuildersim/TreasuryFund.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The city's fund: the government's holding of its own city's companies and their bonds, bought on the order book by a rule and by the player's hand, and the bank it took over in a rescue (0.7.14).
> 
> WHY. Until 0.7.14 the treasury could buy nothing but land, buildings, the
> vault's dollars and its own paper back, and a failed bank was put back on
> its feet with a gift - capital from the treasury for no shares, the owners
> keeping theirs, the hole "absorbed from outside" by creditors who were in
> fact the central bank's window. It had been on the list since 0.7.12
> (the-firms-sell-bonds.md: "the treasury as a buyer, with rescue-for-shares,
> comes in the next batch"). Jerus's answers, 2026-09-27:
> 
>   who absorbs a failed bank's hole  "City takes the shares ... but later
>                                      bank can dilute by issuing shares...
>                                      we dont want commercial to be owned by
>                                      government fully in the long run"
>   when the rescue happens           "Treasury setting, auto"
>   a standing bank under its minimum "Preferred shares ... and its a popup
>                                      message saying bank wants to issue you
>                                      shares or something"
>   the fund                          "Rule plus your hand"
>   how the city's stake comes down   "New issues only"
>   when the treasury can't pay       "Central bank advances it"
>   what goes into the fund           "dial, default 0, max 300%" - of "the
>                                      year's surplus"
>   where it invests                  "Home only"
> 
> WHAT IT HOLDS, and where each holding is kept - where the others' are:
> 
>   THE MARKET BOOK. Company shares, the bank's among them, on the register
>   (Equity's city holding, cityShares less the rescue book), and the
>   businesses' bonds (CorporateBond.city). Bought on the book by the rule
>   below and by the player's hand; never at an issue - not an offering
>   (Equity.offer()), not the bank's own new shares
>   (Bank.issuesOwnShares(), refused on the book by Exchange's clearing),
>   not a bond's bookbuild. That is Jerus's "new issues only": the city's
>   stake in anything falls as the company sells new shares to others.
> 
>   THE RESCUE BOOK. The bank's shares taken in a resolution
>   (Equity.takeAllForCity(); the register's cityRescue), and the senior
>   preferred and its warrants bought when a standing bank asked
>   (Bank.Preferred, TARP's terms). A separate book: outside the rule's
>   70/30 mix and outside its 10% limit, and the rule never sells it. The
>   hand may.
> 
>   ITS CASH, here. It earns nothing: the treasury's cash earns nothing in
>   this model (the bank pays deposit interest to households and sectors,
>   never to the city), and the fund's is the government's too.
> 
> WHAT IT IS WORTH is each holding at the mark every other holder uses -
> but for a share whose last trade is over a year old (0.7.48, C4): a
> share at the exchange's price (Exchange.price(), the last trade or fair
> value before one - what the households' shares are valued at) while that
> trade is no older than Exchange.STALE_MARK_MONTHS, and the register's fair
> value after (Exchange.cityMark()), a bond at
> the market's valuation (BondMarket.modelPrice(), what every participant
> bids around), the preferred at par, the price it is redeemed at, and the
> warrants at Black-Scholes (callValue()) - plus its cash. Game.fundValue()
> adds them up.
> 
> THE RULE (Norway's Government Pension Fund Global, where Jerus's numbers
> come from):
> ... (56 more lines in the source)

**Uses:** [FundLedger](FundLedger.md) (8), [LoanPackage](LoanPackage.md) (5), [Equity](Equity.md) (3), [SaveCopy](SaveCopy.md) (3), [Exchange](Exchange.md) (1)

**Used by (58):** [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [Bank](Bank.md), [BankFailureCheck](BankFailureCheck.md), [BankScreen](BankScreen.md), [BankStanceCheck](BankStanceCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [ChartCheck](ChartCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [DataSave](DataSave.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FundCheck](FundCheck.md), [FundLedger](FundLedger.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GovernmentPlayer](GovernmentPlayer.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentScreen](GovernmentScreen.md), [HomeRailCheck](HomeRailCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [Inbox](Inbox.md), [KeptCheck](KeptCheck.md), [LandmassCheck](LandmassCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [MapCheck](MapCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PlanCheck](PlanCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [ShortSellingCheck](ShortSellingCheck.md), [SlopeCheck](SlopeCheck.md), [TreasuryCheck](TreasuryCheck.md), [Village1900Check](Village1900Check.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 128 | the dials |
| 175 | the settings |
| 214 | the preferred offer |
| 222 | the rescues |
| 271 | the hand |
| 352 | the cost basis (0.7.39) |
| 369 | the record |
| 414 | the money |
| 434 | money in: the dial |
| 486 | the mix |
| 513 | money out: the transfer |
| 520 | · the withdrawal dial (0.7.48, C1) |
| 567 | · the limit on the holding (RB1) |
| 580 | · the idle cash (RB1) |
| 814 | what it receives |
| 949 | the rescue |
| 970 | the preferred offer |
| 999 | the hand |
| 1125 | reading |
| 1207 | the warrants' value |
| 1271 | save and load |

## Enum constants

| line | constant | says |
|---:|---|---|
| 180 | `TreasuryFund.RescueMode.AUTOMATIC` | The city steps in the month the bank fails - a new game's setting. |
| 182 | `TreasuryFund.RescueMode.BUTTON` | The bank waits frozen, carrying its hole at the central bank's window, until the player presses the Bank tab's button - an old save's, and the bare constructor city's. |
| 192 | `TreasuryFund.WithdrawalRule.SHARE_OF_WORTH` | A share of all it is worth a month, the withdrawal dial's steps (0.7.48, C1): Norway's rule by default - a new city's and an older save's. |
| 197 | `TreasuryFund.WithdrawalRule.WHAT_IT_EARNS` | The month's dividends and coupons, paid at the next month's transfer (and, LP1, the net interest of its loan packages) and kept back from the rule's bids until then (cashForTheRule()), so the fund never draws down: no... |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 131 | `TreasuryFund.MAX_DIAL` | `3.0` | The most the dial takes: three times the year's surplus - Jerus's "max 300%"; past 100% the extra comes from the treasury's cash. |
| 134 | `TreasuryFund.EQUITY_WEIGHT` | `.70` | The share of the market book in company shares: 70%, the Government Pension Fund Global's strategic equity weight (nbim.no/en/investments); the rest is the businesses' bonds. |
| 137 | `TreasuryFund.REBALANCE_OVER` | `.74` | Rebalanced when its equity share passes this: 74%, the GPFG mandate's "If the equity share ... |
| 140 | `TreasuryFund.REBALANCE_UNDER` | `.04` | ...or falls this far under EQUITY_WEIGHT: four points, the same mandate's "more than four percentage points lower than the weight in the strategic benchmark index". |
| 143 | `TreasuryFund.RULE_PREMIUM` | `Exchange.SPREAD / 2` | The rule bids at the desk's ask: the cheapest price anybody stands ready to sell at; at fair value it met nobody (C3). |
| 146 | `TreasuryFund.OWNERSHIP_LIMIT` | `.10` | The most of any one company's shares the rule holds: 10%, the GPFG mandate's "may not be invested in more than 10 per cent of the voting shares in an individual company" (14 May 2018). |
| 149 | `TreasuryFund.LIMIT_SALE_SHARE` | `.10` | The share of a market-book holding's excess over OWNERSHIP_LIMIT the rule offers a month, ahead of the companies' buybacks (RB1): a tenth (★est., spec-wealth 3.3), fast enough that a buyback cannot outrun it and slow ... |
| 152 | `TreasuryFund.IDLE_TRANSFER_SHARE` | `1.0 / 24` | The share of the fund's idle cash - the cash its caps leave no room for - transferred to the budget a month (RB1): a 24th, two years (★est., spec-wealth 3.3), so it is never a jolt. |
| 155 | `TreasuryFund.TRANSFER_RATE` | `.03` | Norway's fiscal rule, a year of the fund's whole value: 3% - transfers follow the fund's expected real return, 3% since 2017 (regjeringen.no). |
| 158 | `TreasuryFund.YEAR_MONTHS` | `12` | A year, in months: the transfer's twelfth and the surplus's year. |
| 161 | `TreasuryFund.WITHDRAWAL_STEP` | `TRANSFER_RATE / YEAR_MONTHS` | The withdrawal dial's step, a share of the fund's whole value a month: a twelfth of TRANSFER_RATE, so Norway's rule is one step (Jerus, 2026-10-05: "even 0 or 10% a month"). |
| 164 | `TreasuryFund.DEFAULT_WITHDRAWAL_STEPS` | `1` | A new city's and an older save's withdrawal: Norway's rule, the transfer paid since 0.7.14 to the bit. |
| 167 | `TreasuryFund.MAX_WITHDRAWAL_STEPS` | `40` | The most it withdraws: 10% of its value a month. |
| 170 | `TreasuryFund.VOLATILITY_MONTHS` | `12` | The months of the bank share's price history its volatility is read over, for the warrants' value: a year of the monthly prices the history keeps (HistorySave's share prices). |
| 173 | `TreasuryFund.OFFER_AGAIN_MONTHS` | `3` | A declined offer comes back after this many months while the bank's capital plan holds (under its minimum until BKH1): a quarter (Jerus, round 2: "Quarter") - and the bank asks no sooner after an accepted one either, ... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 200 | `private double cash` |  |
| 201 | `private double dial` |  |
| 203 | `private int withdrawalSteps` | The withdrawal dial, in whole steps of WITHDRAWAL_STEP (0.7.48, C1). |
| 205 | `private WithdrawalRule withdrawalRule` | Which rule the transfer is struck by (UX22): the share of worth by default. |
| 211 | `private double earnedDue` | Under WHAT_IT_EARNS, the closed month's dividends and coupons, taken at the top of the month (startMonth()) and paid at its transfer (payTransfer()), which clears it: between the two it is owed, and outside them nothi... |
| 212 | `private RescueMode rescue` |  |
| 216 | `private boolean offerPending` |  |
| 217 | `private int offerMonth` |  |
| 218 | `private int declinedMonth` |  |
| 219 | `private int acceptedMonth` |  |
| 220 | `private int offersMade, offersAccepted, offersDeclined` |  |
| 225 | `private double rescueCost` | What the city paid for the rescue book's shares it still holds: their cost, reduced in proportion when the hand sells some. |
| 234 | `int month` |  |
| 235 | `double paid, fromCash, advanced, shortfall, exitCapital` |  |
| 236 | `double shares, householdsShares, householdsValue, worldShares, worldValue, fundShares, fundValue` |  |
| 237 | `double preferredCancelled, warrantsCancelled` |  |
| 269 | `private final List<Resolution> resolutions` |  |
| 284 | `boolean bond` |  |
| 285 | `int company` |  |
| 286 | `int bondId` |  |
| 287 | `boolean buy` |  |
| 288 | `double amount` |  |
| 289 | `int month` |  |
| 291 | `double limit` | The price a unit it is to post at: money a share, or a price a unit of face; 0 for the rule's (0.7.39). |
| 293 | `int postedMonth` | Once posted: the month, the units it asked for, the price it rested at, and what of it filled for how much. |
| 294 | `double units, price, filled, spent` |  |
| 347 | `private final List<HandOrder> hand` |  |
| 350 | `private final List<HandOrder> posted` | The player's orders on the books: posted at the last step, resting until the next (0.7.39). |
| 355 | `private FundLedger ledger` | What each holding cost, and everything the fund did: FundLedger. |
| 358 | `private boolean ledgerToSeed` | True after a save from before the ledger: Game seeds it once the city is back (Game.seedFundLedger()). |
| 372 | `private int lastPayInMonth` | The last year-end pay-in, and the year's transfers so far (the Finances page's "this year"). |
| 373 | `private double lastPayInYearSurplus, lastPayInFromSurplus, lastPayInFromCash` |  |
| 374 | `private int transferYear` |  |
| 375 | `private double transfersThisYear, transferShortThisYear` |  |
| 378 | `private double paidInFromSurplus, paidInFromCash, handPaidIn, handDrawnOut` | Over the fund's life, for the page and the playtest. |
| 379 | `private double transfersPaid, transfersShort` |  |
| 381 | `private double transfersFromIdle` | ...and how much of the transfers paid was struck on the idle cash (RB1; RB1-R: paid, not due). |
| 382 | `private double dividendsMarket, dividendsRescue, coupons, principal, bondFaceLost` |  |
| 384 | `private double lendingFees` | The lending fee the world paid it for the shares its market book lent a short (EM2; LF1: a counter of its own, and a row). |
| 385 | `private double preferredBought, preferredDividends, preferredRedeemed, warrantsBoughtBack, warrantSharesTaken` |  |
| 386 | `private double sharesBought, sharesSold, bondsBought, bondsSold, rescueSold` |  |
| 392 | `private double transferDue, transferPaid` | This month's working, cleared at the top of the month: the transfer (a budget line too - NationalAccounts carries it) and what came in and went out, which the Fund page reads after the month has closed - and so saved ... |
| 394 | `private double transferFromIdle` | ...and the part of what was paid that was struck on the idle cash (RB1, idlePartAt(); RB1-R: paid, not due). |
| 395 | `private double monthDividends, monthCoupons, monthPrincipal, monthBought, monthSold, monthLendingFees` |  |
| 397 | `private double packagesBought, packageInterest, packagePrincipal, packageLosses` | LP1: the loan packages it bought, and what they paid it, over its life and in the month (saved: the life's and the order at the end of State.life, the month's at the end of State.month; an older save reads 0). |
| 398 | `private double monthPackagesBought, monthPackageInterest, monthPackagePrincipal, monthPackageLosses` |  |
| 400 | `private double packageOrder` | The player's order for packages, in money, waiting for the month's packages (orderPackages()). |
| 402 | `private final double[] packageOrderBy` | LP4: the player's orders for packages of one kind, in money, by LoanPackage.Kind (insured, uninsured, cards), waiting for the month's packages of that kind (orderPackages(Kind, double)). |
| 406 | `private double toRaise, transferPaidLate` | Over the default withdrawal (C1): what the month's cash could not cover, sold from the market book at the step and paid at the next month's top - carried, so not cleared with the month - and what that payment was. |
| 412 | `private double transferBase` | The value the month's due was struck on: payTransfer()'s, after last month's toRaise is reserved (REV-FWR1 delta 3). |
| 1275 | `double cash, dial` |  |
| 1277 | `Integer withdrawalSteps` | The withdrawal dial's steps (0.7.48, C1): null in an older save, which reads Norway's rule. |
| 1279 | `String withdrawalRule` | The withdrawal's rule by name (UX22): null in an older save (format 68 before it), which reads the share of worth. |
| 1280 | `String rescue` |  |
| 1281 | `boolean offerPending` |  |
| 1282 | `int offerMonth, declinedMonth, acceptedMonth, offersMade, offersAccepted, offersDeclined` |  |
| 1283 | `double rescueCost` |  |
| 1284 | `List<Resolution> resolutions` |  |
| 1285 | `List<HandOrder> hand` |  |
| 1287 | `List<HandOrder> posted` | The hand's orders resting on the books (0.7.39). |
| 1289 | `FundLedger ledger` | What each holding cost, and the record (0.7.39): absent from an older save, which Game seeds. |
| 1290 | `int lastPayInMonth, transferYear` |  |
| 1291 | `double lastPayInYearSurplus, lastPayInFromSurplus, lastPayInFromCash, transfersThisYear, transferShortThisYear` |  |
| 1292 | `double[] life` |  |
| 1294 | `double[] month` | The month just closed: its transfer due and paid, and what came in and went out; slots 7 and 8 (0.7.48) what it sells for to pay next month, and what this month paid late; slot 9 the lending fees (LF1); slot 10 the pa... |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 126 | 1390 | **type** `public final class TreasuryFund` | The city's fund: the government's holding of its own city's companies and their bonds, bought on the order book by a rule and by the player's hand, and the bank it took over in a rescue (0.7.14). |

### the dials (lines 128-174)

### the settings (lines 175-213)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 6 | **type** `public enum RescueMode` | When the bank fails: resolved the month it fails, or frozen until the player presses the button. |
| 190 | 9 | **type** `public enum WithdrawalRule` | What the fund pays the treasury each month (UX22, docs/queue/UX22.md, "Two model changes"; mockup 6). |

### the preferred offer (lines 214-221)

### the rescues (lines 222-270)

| line | len | member | says |
|---:|---:|---|---|
| 233 | 35 | **type** `public static final class Resolution implements Cloneable` | One resolution, as it happened: the month; what the city paid and how - from its cash, and what the central bank will advance; the hole and the capital to reopen; the shares it took, and from whom, at the price they l... |
| 239 | 1 | `Resolution()` _(in TreasuryFund.Resolution)_ |  |
| 242 | 7 | `Resolution copy()` _(in TreasuryFund.Resolution)_ | A copy that shares nothing with this one: the autosave's (UP1). |
| 250 | 1 | `public int month()` _(in TreasuryFund.Resolution)_ |  |
| 251 | 1 | `public double paid()` _(in TreasuryFund.Resolution)_ |  |
| 252 | 1 | `public double fromCash()` _(in TreasuryFund.Resolution)_ |  |
| 253 | 1 | `public double advanced()` _(in TreasuryFund.Resolution)_ |  |
| 254 | 1 | `public double shortfall()` _(in TreasuryFund.Resolution)_ |  |
| 255 | 1 | `public double exitCapital()` _(in TreasuryFund.Resolution)_ |  |
| 256 | 1 | `public double shares()` _(in TreasuryFund.Resolution)_ |  |
| 257 | 1 | `public double householdsShares()` _(in TreasuryFund.Resolution)_ |  |
| 258 | 1 | `public double householdsValue()` _(in TreasuryFund.Resolution)_ |  |
| 259 | 1 | `public double worldShares()` _(in TreasuryFund.Resolution)_ |  |
| 260 | 1 | `public double worldValue()` _(in TreasuryFund.Resolution)_ |  |
| 261 | 1 | `public double fundShares()` _(in TreasuryFund.Resolution)_ |  |
| 262 | 1 | `public double fundValue()` _(in TreasuryFund.Resolution)_ |  |
| 263 | 1 | `public double preferredCancelled()` _(in TreasuryFund.Resolution)_ |  |
| 264 | 1 | `public double warrantsCancelled()` _(in TreasuryFund.Resolution)_ |  |
| 266 | 1 | `public double ownersLost()` _(in TreasuryFund.Resolution)_ | What the old owners lost, at the last price: the households', the world's and the fund's own market book. |

### the hand (lines 271-351)

| line | len | member | says |
|---:|---:|---|---|
| 283 | 63 | **type** `public static final class HandOrder implements Cloneable` | One of the player's orders, waiting for the month's step: a company's shares (company, Equity's index) or a bond (bondId), to buy with this much money or to sell this many shares or this much face. |
| 296 | 1 | `HandOrder()` _(in TreasuryFund.HandOrder)_ |  |
| 299 | 7 | `HandOrder copy()` _(in TreasuryFund.HandOrder)_ | A copy that shares nothing with this one: the autosave's (UP1) - `filled` and `spent` grow as the order fills. |
| 307 | 3 | `HandOrder(boolean bond, int company, int bondId, boolean buy, double amount, int month)` _(in TreasuryFund.HandOrder)_ |  |
| 311 | 9 | `HandOrder(boolean bond, int company, int bondId, boolean buy, double amount, int month, double limit)` _(in TreasuryFund.HandOrder)_ |  |
| 321 | 1 | `public boolean bond()` _(in TreasuryFund.HandOrder)_ |  |
| 322 | 1 | `public int company()` _(in TreasuryFund.HandOrder)_ |  |
| 323 | 1 | `public int bondId()` _(in TreasuryFund.HandOrder)_ |  |
| 324 | 1 | `public boolean buy()` _(in TreasuryFund.HandOrder)_ |  |
| 326 | 1 | `public double amount()` _(in TreasuryFund.HandOrder)_ | Money to spend on a buy; shares or face to sell. |
| 328 | 1 | `public int month()` _(in TreasuryFund.HandOrder)_ | The month it was placed in. |
| 330 | 1 | `public double limit()` _(in TreasuryFund.HandOrder)_ | The price it posts at, a unit: 0 for fair value (a bond's: its value) - what the rule asks at; it bids a share RULE_PREMIUM over (0.7.48). |
| 332 | 1 | `public int postedMonth()` _(in TreasuryFund.HandOrder)_ | The month it was posted at the step, or -1 while it waits. |
| 334 | 1 | `public double units()` _(in TreasuryFund.HandOrder)_ | Posted: the units it asked for (shares, or face). |
| 336 | 1 | `public double price()` _(in TreasuryFund.HandOrder)_ | ...the price it rested at, a unit. |
| 338 | 1 | `public double filled()` _(in TreasuryFund.HandOrder)_ | ...what of it has filled, and what that cost or brought in. |
| 339 | 1 | `public double spent()` _(in TreasuryFund.HandOrder)_ |  |
| 341 | 4 | `public double reserved()` _(in TreasuryFund.HandOrder)_ | What a buy still holds of the fund's cash: its amount while it waits; posted, the units still to fill at its price. |

### the cost basis (0.7.39) (lines 352-368)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 1 | `public FundLedger getLedger()` | The fund's cost basis and record. |
| 364 | 1 | `public boolean needsLedgerSeed()` | True while a save from before 0.7.39 waits for its ledger to be seeded. |
| 367 | 1 | `void ledgerSeeded()` | The seed, done (Game.seedFundLedger()). |

### the record (lines 369-413)

### the money (lines 414-433)

| line | len | member | says |
|---:|---:|---|---|
| 417 | 1 | `public double getCash()` | Its cash: what waits for the book, and what the transfer is paid from. |
| 420 | 1 | `void receive(double amount)` | Cash in: a dividend, a coupon, a sale, a pay-in. |
| 423 | 1 | `void pay(double amount)` | Cash out: a purchase, the transfer, a draw-out. |
| 426 | 1 | `public double getDial()` | The dial: a share of the year's budget surplus, 0 to MAX_DIAL. |
| 429 | 1 | `public void setDial(double d)` | ...set by the player (the Finances tab), clamped to 0-MAX_DIAL. |
| 431 | 1 | `public RescueMode getRescueMode()` |  |
| 432 | 1 | `public void setRescueMode(RescueMode mode)` |  |

### money in: the dial (lines 434-485)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 9 | `public static double[] payIn(double dial, double yearSurplus, double unused, double cash, double floor)` | WHAT THE DIAL TAKES AT A YEAR END, from the year's budget surplus and from the treasury's cash: {from the surplus, from cash}. |
| 464 | 4 | `public static double reservedFor(double dial, double surplusThisYearSoFar)` | WHAT THE ROLLOVER MUST LEAVE FOR THE FUND during a year: the dial's share of this calendar year's surplus so far, which the year-end pay-in will claim - so the dial's share is taken before the rollover nets (Jerus's e... |
| 470 | 9 | `void notePayIn(int month, double yearSurplus, double fromSurplus, double fromCash)` | A year-end pay-in, booked: the surplus's part and the cash's, off the treasury into the fund (the caller moves the treasury's cash). |
| 481 | 1 | `void notePaidInByHand(double amount)` | The player pays in by hand: the caller moves the treasury's cash. |
| 484 | 1 | `void noteDrawnOutByHand(double amount)` | ...and draws out. |

### the mix (lines 486-512)

| line | len | member | says |
|---:|---:|---|---|
| 494 | 5 | `public static double sharesOver(double shares, double bonds, double cash)` | WHAT THE RULE SELLS OF ITS SHARES to rebalance, in money at its marks: the excess over EQUITY_WEIGHT of its market book and cash when its shares are more than REBALANCE_OVER of them; nothing otherwise. |
| 507 | 5 | `public static double bondsOver(double shares, double bonds, double cash)` | ...AND OF ITS BONDS: the excess over the rest of the weight when its shares are more than REBALANCE_UNDER under EQUITY_WEIGHT and its bonds over theirs - the mandate's lower trigger. |

### money out: the transfer (lines 513-519)

| line | len | member | says |
|---:|---:|---|---|
| 516 | 3 | `public static double transferOn(double value)` | A month's transfer on a fund of this value at Norway's rule, the default withdrawal: a twelfth of TRANSFER_RATE of it. |

### the withdrawal dial (0.7.48, C1) (lines 520-566)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 1 | `public double getWithdrawal()` | The withdrawal, a share of the fund's whole value a month: whole steps of WITHDRAWAL_STEP, 0 to MAX_WITHDRAWAL_STEPS of them; at the default the very double transferOn() multiplies by. |
| 526 | 1 | `public int getWithdrawalSteps()` | ...in its steps. |
| 529 | 1 | `public void setWithdrawal(double share)` | ...set by the player (Finances > The city's fund > Rules & cash): rounded to whole steps and held at 0-MAX_WITHDRAWAL_STEPS (stepsFor()); a share that is not a number leaves Norway's rule. |
| 532 | 1 | `public WithdrawalRule getWithdrawalRule()` | The rule the transfer is struck by (UX22): the share of worth, the dial's steps, or what it earns. |
| 535 | 1 | `public void setWithdrawalRule(WithdrawalRule rule)` | ...set by the player (Finances > The city's fund, its docked rules); null leaves the share of worth. |
| 538 | 1 | `public boolean paysWhatItEarns()` | True under What it earns. |
| 546 | 3 | `public double earnedOwed()` | What the treasury is owed of the fund's income and not yet paid (UX22), under What it earns: the closed month's dividends and coupons until the month's transfer pays them, and this month's as they come in, which the n... |
| 551 | 5 | `public static int stepsFor(double share)` | The whole steps a share a month comes to, as the dial takes it: rounded, and held at 0-MAX_WITHDRAWAL_STEPS; a share that is not a number, the default. |
| 558 | 3 | `public double withdrawalOn(double value)` | A month's withdrawal on a fund of this value at the dial in force: transferOn() at the default, to the bit. |
| 563 | 3 | `public static double withdrawalAt(double share, double value)` | ...and at a share of the caller's, as the dial would take it (stepsFor()): withdrawalOn() at the dial in force, to the bit - the preview's (PolicyPreview.fundWithdrawalAt()). |

### the limit on the holding (RB1) (lines 567-579)

| line | len | member | says |
|---:|---:|---|---|
| 576 | 3 | `public static double limitSale(double held, double inIssue)` | What the rule offers of a market-book holding a month (RB1): a tenth (LIMIT_SALE_SHARE) of what `held` is over OWNERSHIP_LIMIT of the `inIssue` shares - the companies' buybacks retire shares under the fund and lift it... |

### the idle cash (RB1) (lines 580-813)

| line | len | member | says |
|---:|---:|---|---|
| 583 | 3 | `private static double plus(double x)` | A figure that is a positive number, else 0: a NaN or a negative is nothing here. |
| 603 | 5 | `public static double idleCash(double cash, double reserve, double shareRoom, double bondRoom)` | The fund's idle cash (RB1): the cash its caps leave no room for, which would otherwise pile up (the probe: past the 10% limit on every company the rule had nowhere to put it). |
| 610 | 3 | `private static double idleIn(double value, double idle)` | The idle cash as the due reads it: held to 0 and the fund's value, a figure that is not a number nothing. |
| 623 | 7 | `public static double dueAt(int steps, double value, double idle)` | A month's transfer on a fund of this value and this much idle cash at `steps` of the dial (RB1): the dial's share of what is invested, and the larger of the dial and IDLE_TRANSFER_SHARE of the idle cash. |
| 632 | 5 | `public static double idlePartAt(int steps, double value, double idle)` | ...and the part of that due struck on the idle cash: 0 at a dial of nothing, or with none idle. |
| 643 | 4 | `public double dueOn(double value, double idle)` | A month's transfer on a fund of this value and idle cash at the dial in force: dueAt(). |
| 649 | 3 | `public double valueAfterToRaise(double value)` | The value left for a new withdrawal after reserving last month's positive toRaise (RB2): callers read gross value before that cash leaves. |
| 654 | 1 | `public boolean sellsToPay()` | True while the dial is over Norway's rule: what its cash cannot cover is sold from the market book to pay, and the rule buys nothing (a fund drawn past its expected return is being spent). |
| 657 | 1 | `public double getToRaise()` | What the month's cash could not cover over the default, which the step sells the market book for and the next month's top pays: 0 at or under the default. |
| 660 | 1 | `public double getTransferPaidLate()` | What this month's top paid of last month's toRaise, from what it sold: 0 at or under the default. |
| 682 | 48 | `double payTransfer(double value, double idle, int year)` | Pays the month's transfer on a fund worth `value`, `idle` of it cash its rule cannot invest (idleCash()), and returns what was paid. |
| 769 | 18 | `double[] capPendingTransfer(double value)` | AN OLDER SAVE'S PENDING TRANSFER, AT ITS LOAD (REV-FWR1 delta 3): the pending demand - the month's due and the toRaise it left, which the next month pays first, whatever the dial then - held to the most any setting of... |
| 789 | 1 | `public double getTransferBase()` | The value the month's due was struck on (transferBase), or the one an older save's load assessed it on: NaN only between that load's read and its assessment. |
| 792 | 1 | `void forgetTransferBaseForCheck()` | ...forgotten, as a save from before the rule wrote none (FundCheck's old cities, REV-FWR1 delta 3). |
| 795 | 3 | `double payTransfer(double value, int year)` | The same with no idle cash: the dial's share of the whole value (fixtures; the city's step passes the idle cash). |
| 800 | 1 | `public double getTransferFromIdle()` | The part of what this month paid that is struck on the idle cash (RB1, RB1-R: paid, not due): 0 with none idle, or at a dial of nothing. |
| 803 | 1 | `public double getTransfersFromIdle()` | ...and the part of what was paid, over the fund's life. |
| 806 | 1 | `public double getTransferDue()` | This month's transfer as due, and as paid. |
| 807 | 1 | `public double getTransferPaid()` |  |
| 809 | 1 | `public double getTransferShort()` | ...and what the cash could not cover of it this month. |
| 811 | 1 | `public double getTransfersThisYear()` | This calendar year's transfers, paid and unpaid. |
| 812 | 1 | `public double getTransferShortThisYear()` |  |

### what it receives (lines 814-948)

| line | len | member | says |
|---:|---:|---|---|
| 817 | 8 | `void receiveDividend(double amount, double rescueShare)` | A dividend on its shares, split between its books by what each holds. |
| 831 | 7 | `void receiveLendingFee(String company, double amount, int month)` | The lending fee the world pays the fund for the shares its market book lends (EM2, Exchange.strikeLending()): cash in, income from the world - and, since LF1, the fund's own income counters (the month's and the life's... |
| 840 | 1 | `void receiveCoupon(double amount)` | A coupon on its bonds. |
| 843 | 1 | `void receivePrincipal(double amount)` | A bond's principal at its maturity. |
| 846 | 1 | `void noteBondLoss(double face)` | Face a default took off its bonds: a loss, no cash. |
| 851 | 6 | `void buyPackages(double cost)` | The fund bought a package of the bank's loans: the cost out of its cash, in the month's and the life's tally. |
| 859 | 6 | `void receivePackages(double interest, double principal, double losses)` | What its packages paid it this month: the interest net of the bank's servicing and the principal repaid in cash, and the losses they bore, which are no cash. |
| 867 | 1 | `void orderPackages(double money)` | The player's order for packages, in money: held back from the rule's cash, spent on the next month's packages of any kind, and dropped with that month. |
| 873 | 1 | `void orderPackages(LoanPackage.Kind kind, double money)` | LP4: the player's order for packages of one kind, in money: held back from the rule's cash as the order of any kind is, spent on the next month's packages of that kind alone, and dropped with that month. |
| 876 | 5 | `double cancelPackageOrder(LoanPackage.Kind kind)` | LP4: the player's order for packages of one kind withdrawn before the month's packages take it: its cash is the rule's again. |
| 886 | 8 | `double takePackageOrder(LoanPackage.Kind kind, double money)` | The hand takes up to this much for a package of a kind, never more than the cash it has: the kind's own order first (LP4), then the order of any kind; what it may spend, each order less what it gave. |
| 896 | 4 | `void dropPackageOrder()` | The month's end for an order: what the packages did not take is dropped, of any kind and of each (LP4), and the cash they held is the rule's again. |
| 902 | 3 | `void receivePreferredDividend(double amount)` | A preferred dividend the bank paid it. |
| 907 | 4 | `void receiveRedemption(double par, double warrants)` | The bank redeemed preferred at par, and bought warrants back at their value. |
| 913 | 1 | `void notePreferredBought(double par)` | The treasury bought preferred for the rescue book: its cost, for the record (the treasury paid). |
| 916 | 1 | `void noteWarrantShares(double n)` | Warrants exercised at their expiry: new shares into the rescue book, for nothing. |
| 919 | 6 | `void noteBought(double money, boolean bond)` | A trade on the book: shares or a bond bought or sold, and how much of a sale came out of the rescue book. |
| 925 | 6 | `void noteSold(double money, boolean bond)` |  |
| 933 | 5 | `void noteRescueSold(double sharesSoldFromRescue, double rescueHeldBefore, double money)` | The hand sold rescue-book shares: their cost comes off the book's cost in proportion, and the sale is counted. |
| 940 | 8 | `void startMonth()` | Clears the month's working. |

### the rescue (lines 949-969)

| line | len | member | says |
|---:|---:|---|---|
| 952 | 4 | `void noteResolution(Resolution r)` | A resolution happened: the shares are the rescue book's, at what the city paid. |
| 958 | 5 | `static Resolution newResolution(int month)` | Builds a resolution's record; Game fills it. |
| 965 | 1 | `public List<Resolution> getResolutions()` | Every resolution the city has made, oldest first. |
| 968 | 1 | `public double getRescueCost()` | What the city paid for the rescue book's shares it still holds. |

### the preferred offer (lines 970-998)

| line | len | member | says |
|---:|---:|---|---|
| 973 | 1 | `public boolean isOfferPending()` | True while the bank's offer waits for the player's answer. |
| 975 | 1 | `public int getOfferMonth()` | The month it was made, or -1. |
| 977 | 1 | `public int getDeclinedMonth()` | The month it was last declined, or -1. |
| 979 | 1 | `public int getAcceptedMonth()` | The month one was last accepted, or -1. |
| 982 | 4 | `public boolean mayOffer(int month)` | Whether the bank may ask again this month: nothing pending, and a quarter since the city last answered, either way. |
| 987 | 1 | `void noteOffered(int month)` |  |
| 988 | 3 | `void noteAccepted(int month, double par)` |  |
| 991 | 1 | `void noteDeclined(int month)` |  |
| 993 | 1 | `void noteLapsed()` | The bank's capital plan is over: the offer lapses, answered by nobody. |
| 995 | 1 | `public int getOffersMade()` |  |
| 996 | 1 | `public int getOffersAccepted()` |  |
| 997 | 1 | `public int getOffersDeclined()` |  |

### the hand (lines 999-1124)

| line | len | member | says |
|---:|---:|---|---|
| 1002 | 1 | `void queue(HandOrder order)` | Queues one of the player's orders for the next step. |
| 1005 | 1 | `public List<HandOrder> getHandOrders()` | The orders waiting for the next step, oldest first. |
| 1008 | 1 | `public List<HandOrder> getPosted()` | The orders posted at the last step and resting until the next, oldest first (0.7.39). |
| 1011 | 4 | `HandOrder cancel(int i)` | Cancels the order waiting at this place, before the step posts it (0.7.39). |
| 1024 | 8 | `public double handReserve()` | WHAT THE HAND'S BUYS HOLD OF THE FUND'S CASH (0.7.39; the spec's B9): a waiting order's whole amount, and a posted one's units still to fill at its price. |
| 1034 | 7 | `double cashForTheRule()` | The fund's cash the rule may spend: its cash less the hand's reserve, never under nothing. |
| 1043 | 9 | `void notePosted(HandOrder o, String key, double units, double price, int month)` | A hand order posted at the step, `units` at `price` a unit: it rests until the next step, and the ledger opens its row. |
| 1054 | 3 | `void noteDropped(HandOrder o, String key, double units, double price, String why, int month)` | A hand order that could not be posted, and why: the ledger's row. |
| 1059 | 15 | `void handFilled(boolean bond, int which, boolean buy, double q, double cash)` | One of the hand's fills, on a company's book or a bond's: the posted orders on it, oldest first, take it. |
| 1076 | 17 | `void noteSplit(int company, double k, int month)` | A company's shares split by k (a consolidation under one): the player's orders in them, waiting or on the book, count in the new shares and price in them; the ledger's row (0.7.39). |
| 1095 | 10 | `void closePosted(boolean bond)` | The step withdrew every order on one market: the hand's posted there close, and what they did not fill lapses. |
| 1107 | 3 | `List<HandOrder> takeHandOrders(boolean bonds)` | ...taken by the market that posts them: the share orders, or the bond orders. |
| 1112 | 1 | `List<HandOrder> takeShareSales()` | Share sales post before their potential buyers decide (RS1); buys keep their place after the rule. |
| 1115 | 9 | `private List<HandOrder> takeHandOrders(boolean bonds, boolean salesOnly)` | Removes just the requested orders, preserving the queue and reservations of the rest. |

### reading (lines 1125-1206)

| line | len | member | says |
|---:|---:|---|---|
| 1127 | 1 | `public int getLastPayInMonth()` |  |
| 1128 | 1 | `public double getLastPayInYearSurplus()` |  |
| 1129 | 1 | `public double getLastPayInFromSurplus()` |  |
| 1130 | 1 | `public double getLastPayInFromCash()` |  |
| 1131 | 1 | `public double getPaidInFromSurplus()` |  |
| 1132 | 1 | `public double getPaidInFromCash()` |  |
| 1133 | 1 | `public double getHandPaidIn()` |  |
| 1134 | 1 | `public double getHandDrawnOut()` |  |
| 1135 | 1 | `public double getTransfersPaid()` |  |
| 1136 | 1 | `public double getTransfersShort()` |  |
| 1137 | 1 | `public double getDividendsMarket()` |  |
| 1138 | 1 | `public double getDividendsRescue()` |  |
| 1139 | 1 | `public double getCoupons()` |  |
| 1140 | 1 | `public double getPrincipal()` |  |
| 1141 | 1 | `public double getBondFaceLost()` |  |
| 1142 | 1 | `public double getPreferredBought()` |  |
| 1143 | 1 | `public double getPreferredDividends()` |  |
| 1144 | 1 | `public double getPreferredRedeemed()` |  |
| 1145 | 1 | `public double getWarrantsBoughtBack()` |  |
| 1146 | 1 | `public double getWarrantSharesTaken()` |  |
| 1147 | 1 | `public double getSharesBought()` |  |
| 1148 | 1 | `public double getSharesSold()` |  |
| 1149 | 1 | `public double getBondsBought()` |  |
| 1150 | 1 | `public double getBondsSold()` |  |
| 1151 | 1 | `public double getRescueSold()` |  |
| 1152 | 1 | `public double getMonthDividends()` |  |
| 1153 | 1 | `public double getMonthCoupons()` |  |
| 1154 | 1 | `public double getMonthLendingFees()` |  |
| 1155 | 1 | `public double getLendingFees()` |  |
| 1156 | 1 | `public double getMonthPrincipal()` |  |
| 1157 | 1 | `public double getMonthBought()` |  |
| 1158 | 1 | `public double getMonthSold()` |  |
| 1160 | 1 | `public double getPackagesBought()` | What it has paid for loan packages, over its life. |
| 1162 | 1 | `public double getPackageInterest()` | The interest, net of the bank's servicing, its packages have paid it, over its life. |
| 1164 | 1 | `public double getPackagePrincipal()` | The principal its packages have repaid it, over its life. |
| 1166 | 1 | `public double getPackageLosses()` | The losses its packages' loans have cost it, over its life. |
| 1168 | 1 | `public double getMonthPackagesBought()` | What it paid for loan packages this month. |
| 1170 | 1 | `public double getMonthPackageInterest()` | The interest, net of servicing, its packages paid it this month. |
| 1172 | 1 | `public double getMonthPackagePrincipal()` | The principal its packages repaid it this month. |
| 1174 | 1 | `public double getMonthPackageLosses()` | The losses its packages' loans cost it this month. |
| 1176 | 1 | `public double getPackageOrder()` | The money of the player's order for packages that is still to be spent. |
| 1178 | 1 | `public double getPackageOrder(LoanPackage.Kind kind)` | LP4: the money of the player's order for packages of one kind that is still to be spent. |
| 1181 | 5 | `public double getRescuesPaid()` | What every resolution paid for the rescue book, over the fund's life (0.7.39). |
| 1192 | 3 | `public double getPutIn()` | WHAT THE CITY HAS PUT INTO ITS FUND, over its life (0.7.39): the dial's pay-ins and the hand's, what the rescues paid, and the preferred the treasury bought - each money the city's own that became the fund's. |
| 1197 | 3 | `public double getTakenOut()` | ...AND WHAT IT HAS TAKEN OUT: the transfers paid to the budget and the hand's draw-outs. |
| 1202 | 4 | `public boolean isEmpty()` | True when it holds nothing and has never been asked for anything: a fund that has not begun. |

### the warrants' value (lines 1207-1270)

| line | len | member | says |
|---:|---:|---|---|
| 1222 | 10 | `public static double callValue(double price, double strike, double rate, double sigma, double years)` | WHAT A CALL IS WORTH, Black and Scholes (1973): S N(d1) - K e^(-rT) N(d2), d1 = (ln(S/K) + (r + sigma^2/2) T) / (sigma sqrt T), d2 = d1 - sigma sqrt T. |
| 1237 | 9 | `public static double normalCdf(double x)` | The standard normal distribution function: Zelen and Severo's approximation, Abramowitz and Stegun (1964) 26.2.17, to within 7.5e-8. |
| 1253 | 17 | `public static double annualVolatility(double[] prices)` | A share's volatility, a year, from its monthly prices: the standard deviation of the last VOLATILITY_MONTHS monthly log returns, times the square root of twelve. |

### save and load (lines 1271-1515)

| line | len | member | says |
|---:|---:|---|---|
| 1274 | 43 | **type** `public static final class State implements Cloneable` | Everything the fund carries from one month to the next, by name. |
| 1302 | 14 | `State copy()` _(in TreasuryFund.State)_ | A copy that shares nothing with this state (UP1, 2026-10-22): toState() lists the fund's own resolutions and orders and holds a copy of its ledger. |
| 1318 | 42 | `public State toState()` |  |
| 1366 | 76 | `public void restore(State s)` | Puts a saved fund back. |
| 1444 | 1 | `private static double savedSum(double v)` | A saved sum of money: itself, or 0 if it is not a number or is below zero. |
| 1447 | 31 | `public void reset()` | A fund that has not begun: nothing held, the dial at 0, the withdrawal at Norway's rule, the rescue on the button. |
| 1480 | 35 | `public void redenominate(double scale)` | Every figure it keeps in money, in the new unit (Game, THE CURRENCY REFORM); share counts and the two dials do not move. |

