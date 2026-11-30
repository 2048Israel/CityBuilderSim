# Household.java - 1,627 lines · 140 methods · 12 constants · model

`ham/citybuildersim/Household.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> Every household of one shape at one pay tier, as one ledger.
> 
> ==================== WHY A CLASS AND NOT A ROW ====================
> 
> Jerus, 2026-09-10: "I need it per household and pay tier type... create an
> object, being the basic, and then each extends... that way it's a lot easier
> to sum everything up, or modify across all."
> 
> Before this the households' money was seven rows - one per pay tier and one
> for the retired - so an unskilled single adult and an unskilled large family
> drew on the same savings and owed the same debt, and the screen admitted it by
> giving every shape in a tier the tier's position. The two households whose
> money differs most were the same number.
> 
> This is one CELL of the family matrix with its own books: how many households
> it holds, what each of them has saved and owes, whether the bank has stopped
> lending to them, and what last month did to them. Ninety-nine of them - eleven
> working shapes across six tiers, four retired shapes across the six tiers they
> retired from (HS1), and the nine outside the families with the owners - and
> HouseholdBalance is the thing that holds them all, sums them, and strikes them
> every month.
> 
> THE BASE CLASS IS THE LEDGER. Everything a household has or owes lives here,
> so anything that has to be summed across the city, or changed for everybody at
> once - a new stock, a redenomination, a stock that has to follow people when
> they change shape - is written once and applies to every cell. The subclasses
> say only what differs: where the income comes from, and who in the household
> carries the money.
> 
> ==================== PER HOUSEHOLD, NOT PER CELL ====================
> 
> Every money figure here is PER HOUSEHOLD of the cell, in the game's
> thousands, and the cell's total is that figure times `households`. The reason
> is the same one HouseholdBalance has always given: a total would be diluted
> every month the city grew, and a screen would show a city getting poorer for
> growing. A newcomer arrives with what a household like theirs has.
> 
> ==================== THE CELL SURVIVES THE REBUILD ====================
> 
> FamilyModel re-allocates every household from scratch each month - "nobody
> keeps the family they had last month" - which was the argument for keeping
> the stocks per tier rather than per cell. It is answered by HouseholdBalance
> .followThePeople(): when a cell loses households, their money goes into a
> pool, and the cells that gain draw on it, so a child ageing into a teen moves
> a family's savings from one cell to the next rather than losing them. Nothing
> in this class needs to know that; it just carries the position.
> 
> ==================== ADDING A STOCK ====================
> 
> A future stock - savings held abroad, a pension pot - is a field here, a
> line in redenominate(), a slot in HouseholdBalance's cell save array, and
> an entry in followThePeople()'s list so it moves with the people. Four
> places, all of them named, none of them in a screen. The shares in the
> city's companies were the first to go in that way, the same evening.

**Uses:** [Bank](Bank.md) (25), [CellSpread](CellSpread.md) (20), [HouseholdBalance](HouseholdBalance.md) (13), [Equity](Equity.md) (4), [PayTier](PayTier.md) (3), [FamilyStructure](FamilyStructure.md) (3), [Currency](Currency.md) (2)

**Used by (67):** [AshbourneCheck](AshbourneCheck.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CentralBankCheck](CentralBankCheck.md), [CityBasket](CityBasket.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [DebtStatistics](DebtStatistics.md), [DebtStatisticsCheck](DebtStatisticsCheck.md), [DenominationCheck](DenominationCheck.md), [EducationCheck](EducationCheck.md), [EquityCheck](EquityCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [FamilyModel](FamilyModel.md), [FinancialOwnerFinding](FinancialOwnerFinding.md), [FloatLinkCheck](FloatLinkCheck.md), [Forms1900Check](Forms1900Check.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HistoryCheck](HistoryCheck.md), [HoldersCheck](HoldersCheck.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [InvestCheck](InvestCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [MarketCheck](MarketCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Offending](Offending.md), [OrderDoorCheck](OrderDoorCheck.md), [OrphanHousehold](OrphanHousehold.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [OwnerHousehold](OwnerHousehold.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [PrisonerHousehold](PrisonerHousehold.md), [PrizeCheck](PrizeCheck.md), [ReadPathCheck](ReadPathCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RetiredHousehold](RetiredHousehold.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [StudentHousehold](StudentHousehold.md), [UnemployedHousehold](UnemployedHousehold.md), [WorkingHousehold](WorkingHousehold.md)

## Sections

| line | section |
|---:|---|
| 110 | THE LOAN'S RATE (2026-09-21) |
| 147 | · the position |
| 446 | WHO CAN AFFORD THE CLINIC (2026-09-19) |
| 488 | GROCERIES AT A PRICE (0.7.43; the project's spec-inflation.md 2.6) |
| 595 | · last month's working, per household |
| 700 | · what differs |
| 766 | · reading |
| 773 | A SHAPE IS NOT ALWAYS THE CENSUS (2026-09-15) |
| 949 | · the month |
| 984 | · · what the lender charges this one |
| 995 | · · the bills, in order |
| 1005 | · · settle what they actually spent |
| 1236 | · AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) |
| 1264 | · AND THE FORTUNE ALSO ASKS FOR WATCHES (2026-09-17) |
| 1299 | · AND WHAT IT WOULD SPEND EATING OUT (2026-09-18) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `Household.RETIRED_ROW` | `PayTier.values().length` | The row the retired sum into, after the six tiers. |
| 72 | `Household.UNEMPLOYED_ROW` | `RETIRED_ROW + 1` | The out of work: on EI, off it, and those who have lost their home. |
| 74 | `Household.STUDENT_ROW` | `RETIRED_ROW + 2` | Full-time students, living on a grant, their savings and a student loan. |
| 76 | `Household.ORPHAN_ROW` | `RETIRED_ROW + 3` | Children no family holds, by band. |
| 82 | `Household.PRISON_ROW` | `RETIRED_ROW + 4` | Adults serving a sentence (2026-09-11). |
| 91 | `Household.OWNER_ROW` | `RETIRED_ROW + 5` | The owner families (BO1): one two-adult household per company that has listed and not gone broke. |
| 93 | `Household.ROWS` | `RETIRED_ROW + 6` | Every row: the six tiers, the retired, and the five above. |
| 95 | `Household.STOCK_GROUPS` | `ROWS + 2 * PayTier.values().length` | Every stock group (stockGroup()): the rows', then the retired by the tier they left, one a tier (HS1), then the young working households by their tier (HS2). |
| 97 | `Household.ROWS_BEFORE_PRISON` | `RETIRED_ROW + 4` | The rows a save from before the prisons carries (pinned: ROWS has moved on). |
| 99 | `Household.ROWS_BEFORE_OWNER` | `RETIRED_ROW + 5` | The rows a save from before the owner families carries. |
| 108 | `Household.STUDENT_LOAN_MONTHS` | `114` | How long a graduate takes to repay a student loan, in months: nine and a half years, the Canada Student Loan standard term (Alberta Student Aid's repayment page; the six-month grace is not modelled). |
| 1372 | `Household.SHORT_ROUNDING` | `1e-12` | The share of a month's gap under which what is still short after savings, the paper, the money abroad, the bonds and the shares is the subtractions' rounding, and nothing is borrowed for it (settle(), A HAIR STILL SHO... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 145 | `protected final FamilyStructure shape` | The family shape, or null for a household that is not one: the unemployed, a student, an orphan. |
| 153 | `double savings` | What one of these households has in the bank. |
| 156 | `double debt` | ...and what it owes the bank on its revolving credit. |
| 159 | `double revolving, lateDebt, lateShare, shutOut` | Shares of households carrying cards, late, and excluded; lateDebt is part of debt (HC1). |
| 161 | `double minimumPaid, emergencyBill, cardWrittenOff, minimumDue, depositIncome` | The settled month's minimum principal, emergency bill, and net write-off, per household. |
| 163 | `double bankruptcyLeaving, bankruptcyCash` | Next census's debt-free departing share, and its remaining cash per original household. |
| 179 | `transient boolean cardLenderOpenForHarness` | Harness-only lender input, not a borrower stock: a closed lender offers no card room, even as an exclusion ages. |
| 245 | `double investmentIncome` | Dividends and foreign coupons received since this cell last planned a month. |
| 253 | `double meansIncome` | ...and the same, smoothed over HouseholdBalance.MEANS_INCOME_MONTHS (0.7.45): what the food assistance means test reads, so a coupon month does not take a household out of assistance and the next month put it back. |
| 264 | `double capitalCeiling` | THE MOST THIS CELL MAY OWE THIS MONTH ON THE BANK'S CAPITAL (0.7.8), per household: what it owed when the bank's rule was set at the top of the month, grown by the month's limit - infinite while the bank lends freely. |
| 273 | `double studentDebt` | What one of these households owes the treasury on student loans. |
| 285 | `final double[] shares` | Shares held in each of the city's companies, per household of the cell, indexed as Equity.COMPANIES. |
| 288 | `double dividends` | What the shares paid this month, per household. |
| 291 | `final double[] basis` | Average acquisition cost in each company, per household (HT1); a split leaves it standing. |
| 293 | `double lossCarried` | Net capital losses available against later gains, per household. |
| 295 | `final double[] taxShares` | Encumbered subset of shares, and its limited, interest-free unpaid gains tax (HT1). |
| 296 | `final double[] taxClaim` |  |
| 298 | `double taxedGains` | Gains taxed in the current month, eligible for a same-month loss refund. |
| 313 | `double abroad` | DOLLARS held abroad by one of these households: the world's paper, bought with savings past the cushion when the world pays more than the bank, sold when the bank pays more or the household needs the money. |
| 328 | `double paper` | THE CITY'S OWN PAPER, AT HOME (0.7.1): face held, per household of the cell, in local money - the fourth asset beside the bank balance, the shares and the dollars abroad. |
| 348 | `double bonds` | CORPORATE BONDS (0.7.12): the face this cell holds, per household of it, in the businesses' bonds, all together - the fifth asset, beside the bank balance, the shares, the dollars abroad and the city's paper. |
| 351 | `final java.util.TreeMap<Integer, Double> bondFace` | ...bond by bond: the face per household of the cell, by the bond's id (CorporateBond.id()). |
| 403 | `double cars` | CARS THIS HOUSEHOLD OWNS, per household of the cell, 0 to 1 (2026-09-16). |
| 409 | `double luxuryWant` | What this household would spend on luxuries this month, per household. |
| 415 | `double mealWant` | ...and what it would spend eating out, per household. |
| 442 | `double mealsEaten` | MEALS this household ate out last month, per household. |
| 483 | `double carePaid` | Of this household's people, the share who paid for care at the last strike: 1 for all of them. |
| 486 | `double spendable` | What one of these households could fund next month: the plan's own figure, kept for the care test. |
| 509 | `double need` | Baskets one of these households needs a month: baskets(), struck by plan(). |
| 512 | `double foodMoney` | The money one of these households could put to food at the till: the plan's spendable and its food assistance voucher. |
| 515 | `double voucher` | The food assistance voucher one of these households holds this month, in money: HouseholdBalance.foodAssistanceFor(), set before plan(). |
| 518 | `double groceriesGot` | Baskets one of these households got at the last sale - a position, read at the next month's top. |
| 521 | `double groceriesAsked` | ...the baskets it asked for at the price the shelf charged, which it would have had at full shelves - the money half of the hunger. |
| 524 | `double groceriesNeed` | ...the baskets it needed at that sale: `need`, or nothing for a cell too empty to be struck - what the hunger is measured against. |
| 527 | `double assistance` | ...and what the treasury paid toward them, per household: the voucher, up to the baskets got at the price. |
| 536 | `double wentShort, shortAtFullShelves, fedPeople` | The last sale as one of these households lived it (PH1): its people who went short, its people who would have at full shelves, and its people at all. |
| 547 | `double careSkipped` | The care bill this household skipped at the last strike, per household - what it ate instead. |
| 583 | `double carsSold` | ...and the ones this cell sold into the second-hand market this month, in total rather than per household. |
| 586 | `double sentAbroad, broughtHome, foreignInterest` | This month's, per household, in local money: sent abroad, brought home, and earned there (rolled, not paid home). |
| 593 | `double households` | Households this cell was last struck for - the multiplier on every per-household figure, and the count the next month's census is compared against to see who moved. |
| 605 | `double disposable` | Take-home this month: wages or pension, after tax and contributions. |
| 606 | `double afterFixed` |  |
| 607 | `double interest` |  |
| 608 | `double drawn` |  |
| 609 | `double unfunded` |  |
| 610 | `double borrowed` |  |
| 611 | `double repaid` |  |
| 612 | `double banked` |  |
| 613 | `double want` |  |
| 614 | `double planned` |  |
| 624 | `double everyday` | The month's outgoings, per household: its recurring bills (bills()) and its everyday spending - the basket and what income adds to it, without the wealth term `want` carries for the grocer (a want the shops cannot fil... |
| 625 | `double rate` |  |
| 626 | `double subsistence` |  |
| 629 | `double bankrupt` | Households of this cell discharged this month - a count, not money. |
| 632 | `double seizedSavings` | Savings the month's bankrupt share repaid the bank with, per household of the cell (HL1): part of `repaid`, nothing in a month nobody discharges. |
| 635 | `double sold` | Shares sold this month to cover the shop, per household, in cash. |
| 638 | `double paperSold, paperIncome` | The city's paper sold this month - to cover the shop or because the spread went - and its coupons and principal received, per household, in cash (0.7.1). |
| 641 | `double bondsSold, bondIncome` | Its bonds sold this month - in the waterfall or at the market's step - and their coupons and principal received, per household, in cash (0.7.12). |
| 644 | `double studentBorrowed, studentRepaid` | Student loan drawn this month, and repaid (principal), per household. |
| 647 | `double studentInterest` | Interest charged on the student loan this month, per household: paid with the instalment, and the treasury's. |
| 650 | `double studentLoanRate` | The annual rate the treasury charges a graduate on the loan: the city's one policy, told to every cell by HouseholdBalance before it settles. |
| 656 | `boolean studentLoansOpen` | Whether the treasury makes student loans yet (R0): told to every cell with the rate, true for a cell no city holds. |
| 659 | `double evicted` | Households of this cell that lost their home this month - a count, not money. |
| 662 | `double accountFee` | The bank's account fee this household paid this month, with its other fixed bills (0.7.7); nothing without a home. |
| 665 | `double loanFee` | The bank's fee on what it borrowed this month, added to what it owes rather than paid (0.7.7): Bank.LOAN_FEE of the credit drawn and the cars financed. |
| 668 | `double rentShare` | What one of these households paid of a door's rent this month: 1 alone, a fifth sharing, 0 with no door. |
| 799 | `double dependants` | Dependants who live in one of these households but are not its shape. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 1569 | **type** `public abstract class Household` | Every household of one shape at one pay tier, as one ledger. |

### THE LOAN'S RATE (2026-09-21) (lines 110-146)

### the position (lines 147-445)

| line | len | member | says |
|---:|---:|---|---|
| 165 | 1 | `public double revolving()` |  |
| 166 | 1 | `public double lateDebt()` |  |
| 167 | 1 | `public double lateShare()` |  |
| 168 | 1 | `public double shutOut()` |  |
| 169 | 1 | `public double minimumPaid()` |  |
| 170 | 1 | `public double minimumDue()` |  |
| 171 | 1 | `public double emergencyBill()` |  |
| 172 | 1 | `public double cardWrittenOff()` |  |
| 182 | 4 | `double cardAccess(double income)` | Available customers after the bank's income/access test, excluding children and prisoners. |
| 188 | 5 | `private double cardRate(double base, double income)` | The rate is on holders' own balances, capped at the criminal-rate default. |
| 195 | 4 | `double minimumPrincipal()` | Principal part of the fixed minimum, after its interest. |
| 201 | 5 | `double cardMinimumAt(double fundingRate, double income)` | The opening balance's next contractual bill; a housing quote changes no settled card flow. |
| 208 | 9 | `private void cardArrears(double spare)` | Probability and balance tails move into arrears at an annual hazard. |
| 219 | 7 | `void boundCards()` | Reassert subset bounds after a census pools wallets from different shapes. |
| 354 | 1 | `public double bondFace(int id)` | The face per household this cell holds of one bond. |
| 363 | 4 | `void setBondFace(int id, double perHousehold)` | ...set, per household, and the total with it; nothing held is not kept. |
| 369 | 3 | `void putBondFace(int id, double perHousehold)` | ...without the total, for a caller that sets many and recounts once (HouseholdBalance's coupons, principal and write-downs): the same sum, not the square of the bonds held. |
| 374 | 5 | `void recountBonds()` | The total, from the bonds themselves: after anything that moved many at once. |
| 444 | 1 | `public double mealsEaten()` |  |

### WHO CAN AFFORD THE CLINIC (2026-09-19) (lines 446-487)

### GROCERIES AT A PRICE (0.7.43; the project's spec-inflation.md 2.6) (lines 488-594)

| line | len | member | says |
|---:|---:|---|---|
| 538 | 1 | `public double need()` |  |
| 539 | 1 | `public double foodMoney()` |  |
| 540 | 1 | `public double voucher()` |  |
| 541 | 1 | `public double groceriesGot()` |  |
| 542 | 1 | `public double groceriesAsked()` |  |
| 543 | 1 | `public double groceriesNeed()` |  |
| 544 | 1 | `public double assistance()` |  |
| 549 | 1 | `public double carePaid()` |  |
| 550 | 1 | `public double spendable()` |  |
| 551 | 1 | `public double careSkipped()` |  |
| 565 | 11 | `double affordCare(double fullBill, double paidBill)` | Decides how much of its care bill this household pays, after the month is settled and the plan is struck - the rule in the banner above. |

### last month's working, per household (lines 595-699)

| line | len | member | says |
|---:|---:|---|---|
| 671 | 24 | **type** `interface Liquidity` | Somewhere a household short of money can sell shares before it borrows. |
| 673 | 1 | `double sell(Household cell, double needPer)` _(in Household.Liquidity)_ |  |
| 682 | 1 | `default double sellPaper(Household cell, double needPer)` _(in Household.Liquidity)_ | ...and the city's paper, first (0.7.1): sold to the bank's desk at the households' book ratio for exactly what is short, or everything held if that is less. |
| 693 | 1 | `default double sellBonds(Household cell, double needPer)` _(in Household.Liquidity)_ | ...and the bonds (0.7.12), after the paper and the dollars abroad: asked on each bond's order book at the price that makes the buyer's yield this household's borrowing rate, and filled only by what rests there at that... |
| 696 | 3 | `protected Household(FamilyStructure shape)` |  |

### what differs (lines 700-765)

| line | len | member | says |
|---:|---:|---|---|
| 703 | 1 | `public abstract PayTier tier()` | The pay tier, or null for a household with no earner. |
| 706 | 1 | `public abstract int row()` | The row this cell sums into: the tier's index, or RETIRED_ROW. |
| 708 | 1 | `public abstract boolean isRetired()` |  |
| 720 | 1 | `public abstract int grownUps()` | Who in the household carries the money: the earners, or the pensioners. |
| 727 | 1 | `public double earningWeight()` | Who in the household the row's INCOME is split by. |
| 730 | 1 | `public boolean canBeEvicted()` | True for a cell whose households lose their home when they cannot pay for it. |
| 737 | 1 | `public int stockGroup()` | The row whose people this cell's people most often ARE, for the money to follow them: its own row, for everybody but the out of work. |
| 744 | 1 | `protected double baskets()` | Baskets of food one of these households has to buy: one a head, for everybody but a prisoner, whom the city feeds (the prisons' upkeep). |
| 750 | 1 | `protected boolean debtFrozen()` | True when the debt is frozen: no interest charged, nothing discharged, nothing borrowed. |
| 757 | 1 | `public boolean canInvest()` | True when the household decides what to do with its savings - shares, paper abroad, an offering. |
| 764 | 1 | `public boolean tradesShares()` | True when the household buys and sells shares by the households' rules: at an offering and on the exchange. |

### reading (lines 766-772)

| line | len | member | says |
|---:|---:|---|---|
| 768 | 1 | `public FamilyStructure shape()` |  |
| 771 | 1 | `public int size()` | People in one of these households, as its SHAPE declares them. |

### A SHAPE IS NOT ALWAYS THE CENSUS (2026-09-15) (lines 773-948)

| line | len | member | says |
|---:|---:|---|---|
| 802 | 1 | `public double headcount()` | People in one of these households, counting anybody who came with them. |
| 805 | 1 | `public double getDependants()` | ...of whom this many live here without being its shape's own. |
| 807 | 4 | `public String label()` |  |
| 813 | 3 | `public String key()` | "COUPLE_TEEN:SKILLED", or the shape alone for the retired. |
| 817 | 1 | `public double households()` |  |
| 819 | 1 | `public boolean isEmpty()` | Under HouseholdBalance.EMPTY_CELL households: too few to strike, to hold anything or to be paid. |
| 821 | 1 | `public double people()` | People in the whole cell - its households times what each of them holds. |
| 823 | 1 | `public double studentDebt()` |  |
| 824 | 1 | `public double studentBorrowed()` |  |
| 825 | 1 | `public double studentRepaid()` |  |
| 827 | 1 | `public double studentInterest()` | The month's interest on the student loan, per household - paid on top of studentRepaid(). |
| 828 | 1 | `public double totalStudentDebt()` |  |
| 829 | 1 | `public double evicted()` |  |
| 830 | 1 | `public double rentShare()` |  |
| 833 | 1 | `public double savings()` | Per household. |
| 834 | 1 | `public double debt()` |  |
| 835 | 1 | `public int lockout()` |  |
| 838 | 1 | `public double shares(int company)` | Shares held in this company, per household. |
| 839 | 1 | `public double totalShares(int company)` |  |
| 842 | 1 | `public double dividends()` | This month's dividends, per household. |
| 845 | 1 | `public double abroad()` | Dollars held abroad, per household. |
| 847 | 1 | `public double paper()` | The city's paper held, per household, at face (0.7.1). |
| 849 | 1 | `public double paperSold()` | ...sold this month, and its coupons and principal received, per household, in cash. |
| 850 | 1 | `public double paperIncome()` |  |
| 852 | 1 | `public double bonds()` | Its bonds, per household, at face, all together (0.7.12; the cell's own since round 2 - see bonds). |
| 853 | 1 | `public double bondsSold()` |  |
| 854 | 1 | `public double bondIncome()` |  |
| 855 | 1 | `public double cars()` |  |
| 857 | 1 | `public double totalCars()` | Every car this cell's households own between them. |
| 859 | 1 | `public double abroadValue(double localPerUsd)` | ...worth this much at home, per household, at a rate. |
| 860 | 1 | `public double sentAbroad()` |  |
| 861 | 1 | `public double broughtHome()` |  |
| 862 | 1 | `public double foreignInterest()` |  |
| 865 | 1 | `public double sold()` | Shares sold this month to cover the shop, per household, in cash. |
| 866 | 1 | `public boolean isLockedOut()` |  |
| 867 | 1 | `public double disposable()` |  |
| 868 | 1 | `public double afterFixed()` |  |
| 874 | 1 | `public double bills()` | The month's recurring bills, per household: what settle() (or restrike()) took off its take-home before anything was spent - the rent, the fees, the card's interest and the minimum paid on it, the student loan's inter... |
| 875 | 1 | `public double interest()` |  |
| 876 | 1 | `public double drawn()` |  |
| 877 | 1 | `public double unfunded()` |  |
| 878 | 1 | `public double borrowed()` |  |
| 880 | 1 | `public double loanFee()` | The bank's fee on this month's borrowing, added to the debt (0.7.7). |
| 882 | 1 | `public double accountFee()` | The bank's account fee this month (0.7.7). |
| 883 | 1 | `public double repaid()` |  |
| 884 | 1 | `public double banked()` |  |
| 885 | 1 | `public double want()` |  |
| 886 | 1 | `public double planned()` |  |
| 887 | 1 | `public double rate()` |  |
| 888 | 1 | `public double subsistence()` |  |
| 891 | 1 | `public double luxuryWant()` | What this household would put over a luxury counter this month. |
| 894 | 1 | `public double carsSold()` | Cars this cell sold second-hand this month, in total. |
| 895 | 1 | `public double bankrupt()` |  |
| 896 | 1 | `public double seizedSavings()` |  |
| 899 | 1 | `public boolean isCutOff()` | True when the bank has stopped lending to this cell - ceiling or lockout. |
| 927 | 1 | `public boolean isGoingShort()` | Whether this household planned to spend less than it wanted to. |
| 930 | 1 | `public double totalSavings()` | The cell's totals: the per-household figure times the households. |
| 931 | 1 | `public double totalAbroad()` |  |
| 932 | 1 | `public double totalPaper()` |  |
| 933 | 1 | `public double totalBonds()` |  |
| 934 | 1 | `public double totalDebt()` |  |
| 935 | 1 | `public double totalInterest()` |  |
| 936 | 1 | `public double totalBorrowed()` |  |
| 937 | 1 | `public double totalAccountFees()` |  |
| 938 | 1 | `public double totalLoanFees()` |  |
| 939 | 1 | `public double totalRepaid()` |  |
| 940 | 1 | `public double totalPlanned()` |  |
| 941 | 1 | `public double totalWant()` |  |
| 947 | 1 | `public double netWorth()` | Net worth of one of these households: what it has less what it owes. |

### the month (lines 949-1627)

| line | len | member | says |
|---:|---:|---|---|
| 968 | 4 | `void settle(double disposablePer, double rentPerHome, double feesPer, double spentPer, double foodPricePerHead, double riskFree...` | Settles a month: the bills in order, the shop against what was actually spent, and savings, then credit, then going without. |
| 977 | 186 | `void settle(double disposablePer, double rentPerHome, double feesPer, double spentPer, double foodPricePerHead, double riskFree...` |  |
| 1169 | 3 | `double plan(double localPerUsd)` | Plans the next month, without settling one. |
| 1177 | 3 | `double plan(double localPerUsd, double paperRatio)` | (0.7.1): the households' book at the curve over its face |
| 1188 | 3 | `double plan(double localPerUsd, double paperRatio, double spendFactor)` | household plans (0.7.3): HouseholdBalance .spendFactor() on the month's real deposit rate, 1 at no real return - see AND WHAT IT SPENDS ANSWERS THE REAL RATE below |
| 1199 | 158 | `double plan(double localPerUsd, double paperRatio, double spendFactor, double bondRatio)` | this month (0.7.12): every cell's holdings together at the bonds' value over their face - in the net worth the wealth term reads, and not in what can be spent, because a bond sells only when somebody buys it |
| 1359 | 11 | `void restrike(double disposablePer, double rentPerHome, double feesPer, double foodPricePerHead, double riskFreeAnnual)` | Re-strikes the fixed part of the month for the plan alone: the load path. |
| 1382 | 6 | `protected double fundShortfall(double still, double disposablePer)` | What is still short after savings, the city's paper, the paper abroad and the shares: the revolving credit line, up to its ceiling. |
| 1390 | 47 | `private double fundCardShortfall(double still, double disposablePer)` | The bank's card draw, distinct from the student's tuition/living loan. |
| 1445 | 1 | `protected double planningRoom()` | What the plan may count on borrowing: the credit room, less the fee drawing it would add (0.7.7), for everyone but a student. |
| 1448 | 4 | `public double capitalRoom()` | What the bank's capital lets this cell draw this month, per household: up to its capitalCeiling. |
| 1454 | 3 | `public double lendableRoom(double disposablePer)` | What the bank will actually lend one of these this month: its credit room, and no more than its capital allows (0.7.8). |
| 1459 | 3 | `public double monthsOwed()` | Months of income this household owes - and with a debt and no income at all, past any credit ceiling. |
| 1464 | 4 | `public double lossAllowance()` | What the bank sets aside against this cell's debt, in total (0.7.8): Bank.cardAllowance() on its late balances - a year's loss on a frozen debt, which nothing discharges while it is frozen. |
| 1470 | 1 | `public double debtInTrouble()` | This cell's debt, in total, behind on its card minimums; nothing when it is not. |
| 1473 | 1 | `protected double studentRepayment()` | The month's student-loan instalment (principal), per household. |
| 1476 | 1 | `protected double studentInterestDue()` | The month's interest on the student loan at the city's rate, per household. |
| 1483 | 1 | `public double studentInterestAt(double annualRate)` | What a month's interest on the loan would be at an annual rate - the same figure studentInterestDue() charges, for a screen previewing a rate the city has not set. |
| 1486 | 6 | `public double creditRoom(double disposablePer)` | What the bank will still lend one of these: the ceiling less what is owed, or nothing. |
| 1500 | 23 | `double chargeOff()` | A share of late balances charges off after allowing for monthly cures. |
| 1525 | 13 | `void clearWorking()` | Nothing to strike: the working is blank, the position stands. |
| 1540 | 14 | `void clearAll()` | The cell is empty: no position either. |
| 1556 | 64 | `void redenominate(double scale)` | Everything in money, in the new unit. |
| 1622 | 5 | `public String toString()` |  |

