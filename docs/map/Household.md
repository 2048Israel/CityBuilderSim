# Household.java - 2,083 lines · 177 methods · 13 constants · model

`ham/citybuildersim/Household.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [Bank](Bank.md) (22), [CellSpread](CellSpread.md) (20), [HouseholdBalance](HouseholdBalance.md) (13), [HomeContracts](HomeContracts.md) (5), [Equity](Equity.md) (4), [PayTier](PayTier.md) (3), [FamilyStructure](FamilyStructure.md) (3), [BondFaces](BondFaces.md) (2), [Currency](Currency.md) (2), [LoanPackage](LoanPackage.md) (1), [BondMarket](BondMarket.md) (1)

**Used by (87):** [AshbourneCheck](AshbourneCheck.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondFacesCheck](BondFacesCheck.md), [BondMarket](BondMarket.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CentralBankCheck](CentralBankCheck.md), [CityBasket](CityBasket.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCrunchCheck](CreditCrunchCheck.md), [DebtStatistics](DebtStatistics.md), [DebtStatisticsCheck](DebtStatisticsCheck.md), [DenominationCheck](DenominationCheck.md), [EducationCheck](EducationCheck.md), [EquityCheck](EquityCheck.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [FamilyModel](FamilyModel.md), [FinancialOwnerFinding](FinancialOwnerFinding.md), [FloatLinkCheck](FloatLinkCheck.md), [Forms1900Check](Forms1900Check.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoryCheck](HistoryCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRowsCheck](HomeRowsCheck.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdBooks](HouseholdBooks.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdJournal](HouseholdJournal.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [InvestCheck](InvestCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LongPlaytest](LongPlaytest.md), [MarketCheck](MarketCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Offending](Offending.md), [OrderDoorCheck](OrderDoorCheck.md), [OrphanHousehold](OrphanHousehold.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [OwnerHousehold](OwnerHousehold.md), [PackageCheck](PackageCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PrisonerHousehold](PrisonerHousehold.md), [PrizeCheck](PrizeCheck.md), [RES5Check](RES5Check.md), [ReadPathCheck](ReadPathCheck.md), [ReformFields](ReformFields.md), [RestaurantsCheck](RestaurantsCheck.md), [RetiredHousehold](RetiredHousehold.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [StudentHousehold](StudentHousehold.md), [UnemployedHousehold](UnemployedHousehold.md), [WorkingHousehold](WorkingHousehold.md)

## Sections

| line | section |
|---:|---|
| 110 | THE LOAN'S RATE (2026-09-21) |
| 147 | · the position |
| 855 | WHO CAN AFFORD THE CLINIC (2026-09-19) |
| 897 | GROCERIES AT A PRICE (0.7.43; the project's spec-inflation.md 2.6) |
| 1005 | · last month's working, per household |
| 1104 | · what differs |
| 1170 | · reading |
| 1177 | A SHAPE IS NOT ALWAYS THE CENSUS (2026-09-15) |
| 1372 | · the month |
| 1407 | · · what the lender charges this one |
| 1418 | · · the bills, in order |
| 1428 | · · settle what they actually spent |
| 1659 | · AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) |
| 1687 | · AND THE FORTUNE ALSO ASKS FOR WATCHES (2026-09-17) |
| 1722 | · AND WHAT IT WOULD SPEND EATING OUT (2026-09-18) |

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
| 435 | `Household.HomePosition.FIELDS` | `13` | The fields in the order a walk takes them: the six that describe the homes, then the arrears, then the homes lost. |
| 1795 | `Household.SHORT_ROUNDING` | `1e-12` | The share of a month's gap under which what is still short after savings, the paper, the money abroad, the bonds and the shares is the subtractions' rounding, and nothing is borrowed for it (settle(), A HAIR STILL SHO... |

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
| 186 | `transient double cardRateCap` | The card's cap and minimum under the city's rules (HO4, CreditRules): stamped by HouseholdBalance on each cell before it settles, restrikes or is quoted, as the student loan's rate is. |
| 193 | `transient double cardSoldShare, cardLaxity` | What selling card loans does to the cards (LP1), stamped with the cap and the minimum: the share of the bank's new card credit it has sold over the year (its approvals widen by it, Bank.cardAccess()) and the laxity of... |
| 260 | `double investmentIncome` | Dividends and foreign coupons received since this cell last planned a month. |
| 268 | `double meansIncome` | ...and the same, smoothed over HouseholdBalance.MEANS_INCOME_MONTHS (0.7.45): what the food assistance means test reads, so a coupon month does not take a household out of assistance and the next month put it back. |
| 279 | `double capitalCeiling` | THE MOST THIS CELL MAY OWE THIS MONTH ON THE BANK'S CAPITAL (0.7.8), per household: what it owed when the bank's rule was set at the top of the month, grown by the month's limit - infinite while the bank lends freely. |
| 288 | `double studentDebt` | What one of these households owes the treasury on student loans. |
| 300 | `final double[] shares` | Shares held in each of the city's companies, per household of the cell, indexed as Equity.COMPANIES. |
| 303 | `double dividends` | What the shares paid this month, per household. |
| 306 | `final double[] basis` | Average acquisition cost in each company, per household (HT1); a split leaves it standing. |
| 308 | `double lossCarried` | Net capital losses available against later gains, per household. |
| 310 | `final double[] taxShares` | Encumbered subset of shares, and its limited, interest-free unpaid gains tax (HT1). |
| 311 | `final double[] taxClaim` |  |
| 313 | `double taxedGains` | Gains taxed in the current month, eligible for a same-month loss refund. |
| 328 | `double abroad` | DOLLARS held abroad by one of these households: the world's paper, bought with savings past the cushion when the world pays more than the bank, sold when the bank pays more or the household needs the money. |
| 343 | `double paper` | THE CITY'S OWN PAPER, AT HOME (0.7.1): face held, per household of the cell, in local money - the fourth asset beside the bank balance, the shares and the dollars abroad. |
| 363 | `double bonds` | CORPORATE BONDS (0.7.12): the face this cell holds, per household of it, in the businesses' bonds, all together - the fifth asset, beside the bank balance, the shares, the dollars abroad and the city's paper. |
| 366 | `final BondFaces bondFace` | ...bond by bond: the face per household of the cell, by the bond's id (CorporateBond.id()). |
| 437 | `public double homes, basis, balance, rateWeight, payment, behind` | Homes owned (a count); what they cost (basis); the mortgage balance; rate x balance; the loans' level payments a month; homes in arrears (a count). |
| 439 | `public double owedLoan, owedFee, owedTax, owedCost` | The arrears owed on the homes behind: the loan's interest, the common fees, the property tax and the upkeep. |
| 441 | `public double latePrincipal, lateRate` | ...and the principal that fell due and was not paid, and its rate x balance: in the balance and the rate weight, on no contract's schedule. |
| 443 | `public double lost` | Households whose home was lost and who still owe on it (a count, like homes: a lost kind's only). |
| 445 | `int from` | The dollars first lent on each contract: `unit` times lent[i] on the contract `from` + i of the kind, null when it carries none. |
| 446 | `double[] lent` |  |
| 448 | `double unit` | What each of `lent` is times: a share of every loan alike that goes (a move out, a default) is taken of this, with no pass over the contracts (AP11). |
| 450 | `private double[] spare` | A list cleared, kept to be filled again (clear()). |
| 763 | `final java.util.TreeMap<HomeKey, HomePosition> homes` | ...the homes this cell's households own, by kind, PER HOUSEHOLD of the cell: a STOCK on the class header's terms, carried, saved by the cell's name (HouseholdBalance.homePositionsForSave()) and moved with the people (... |
| 812 | `double cars` | CARS THIS HOUSEHOLD OWNS, per household of the cell, 0 to 1 (2026-09-16). |
| 818 | `double luxuryWant` | What this household would spend on luxuries this month, per household. |
| 824 | `double mealWant` | ...and what it would spend eating out, per household. |
| 851 | `double mealsEaten` | MEALS this household ate out last month, per household. |
| 892 | `double carePaid` | Of this household's people, the share who paid for care at the last strike: 1 for all of them. |
| 895 | `double spendable` | What one of these households could fund next month: the plan's own figure, kept for the care test. |
| 918 | `double need` | Baskets one of these households needs a month: baskets(), struck by plan(). |
| 921 | `double foodMoney` | The money one of these households could put to food at the till: the plan's spendable and its food assistance voucher. |
| 924 | `double voucher` | The food assistance voucher one of these households holds this month, in money: HouseholdBalance.foodAssistanceFor(), set before plan(). |
| 927 | `double groceriesGot` | Baskets one of these households got at the last sale - a position, read at the next month's top. |
| 930 | `double groceriesAsked` | ...the baskets it asked for at the price the shelf charged, which it would have had at full shelves - the money half of the hunger. |
| 933 | `double groceriesNeed` | ...the baskets it needed at that sale: `need`, or nothing for a cell too empty to be struck - what the hunger is measured against. |
| 936 | `double assistance` | ...and what the treasury paid toward them, per household: the voucher, up to the baskets got at the price. |
| 946 | `double wentShort, shortAtFullShelves, fedPeople` | The last sale as one of these households lived it (PH1): its people who went short, its people who would have at full shelves, and its people the sale measured. |
| 957 | `double careSkipped` | The care bill this household skipped at the last strike, per household - what it ate instead. |
| 993 | `double carsSold` | ...and the ones this cell sold into the second-hand market this month, in total rather than per household. |
| 996 | `double sentAbroad, broughtHome, foreignInterest` | This month's, per household, in local money: sent abroad, brought home, and earned there (rolled, not paid home). |
| 1003 | `double households` | Households this cell was last struck for - the multiplier on every per-household figure, and the count the next month's census is compared against to see who moved. |
| 1015 | `double disposable` | Take-home this month: wages or pension, after tax and contributions. |
| 1016 | `double afterFixed` |  |
| 1017 | `double interest` |  |
| 1018 | `double drawn` |  |
| 1019 | `double unfunded` |  |
| 1020 | `double borrowed` |  |
| 1021 | `double repaid` |  |
| 1022 | `double banked` |  |
| 1023 | `double want` |  |
| 1024 | `double planned` |  |
| 1034 | `double everyday` | The month's outgoings, per household: its recurring bills (bills()) and its everyday spending - the basket and what income adds to it, without the wealth term `want` carries for the grocer (a want the shops cannot fil... |
| 1035 | `double rate` |  |
| 1036 | `double subsistence` |  |
| 1039 | `double bankrupt` | Households of this cell discharged this month - a count, not money. |
| 1042 | `double seizedSavings` | Savings the month's bankrupt share repaid the bank with, per household of the cell (HL1): part of `repaid`, nothing in a month nobody discharges. |
| 1045 | `double sold` | Shares sold this month to cover the shop, per household, in cash. |
| 1048 | `double paperSold, paperIncome` | The city's paper sold this month - to cover the shop or because the spread went - and its coupons and principal received, per household, in cash (0.7.1). |
| 1051 | `double bondsSold, bondIncome` | Its bonds sold this month - in the waterfall or at the market's step - and their coupons and principal received, per household, in cash (0.7.12). |
| 1054 | `double studentBorrowed, studentRepaid` | Student loan drawn this month, and repaid (principal), per household. |
| 1057 | `double studentInterest` | Interest charged on the student loan this month, per household: paid with the instalment, and the treasury's. |
| 1060 | `double studentLoanRate` | The annual rate the treasury charges a graduate on the loan: the city's one policy, told to every cell by HouseholdBalance before it settles. |
| 1063 | `double evicted` | Households of this cell that lost their home this month - a count, not money. |
| 1066 | `double accountFee` | The bank's account fee this household paid this month, with its other fixed bills (0.7.7); nothing without a home. |
| 1069 | `double loanFee` | The bank's fee on what it borrowed this month, added to what it owes rather than paid (0.7.7): Bank.LOAN_FEE of the credit drawn and the cars financed. |
| 1072 | `double rentShare` | What one of these households paid of a door's rent this month: 1 alone, a fifth sharing, 0 with no door. |
| 1203 | `double dependants` | Dependants who live in one of these households but are not its shape. |
| 1221 | `private String bondParticipant` |  |
| 1288 | `Allocation allocation` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 2025 | **type** `public abstract class Household` | Every household of one shape at one pay tier, as one ledger. |

### THE LOAN'S RATE (2026-09-21) (lines 110-146)

### the position (lines 147-854)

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
| 196 | 4 | `double cardAccess(double income)` | Available customers after the bank's income/access test, excluding children and prisoners. |
| 202 | 5 | `private double cardRate(double base, double income)` | The rate is on holders' own balances, capped at the criminal-rate default. |
| 209 | 4 | `double minimumPrincipal()` | Principal part of the fixed minimum, after its interest. |
| 215 | 5 | `double cardMinimumAt(double fundingRate, double income)` | The opening balance's next contractual bill; a housing quote changes no settled card flow. |
| 222 | 10 | `private void cardArrears(double spare)` | Probability and balance tails move into arrears at an annual hazard. |
| 234 | 7 | `void boundCards()` | Reassert subset bounds after a census pools wallets from different shapes. |
| 369 | 1 | `public double bondFace(int id)` | The face per household this cell holds of one bond. |
| 378 | 4 | `void setBondFace(int id, double perHousehold)` | ...set, per household, and the total with it; nothing held is not kept. |
| 384 | 3 | `void putBondFace(int id, double perHousehold)` | ...without the total, for a caller that sets many and recounts once (HouseholdBalance's coupons, principal and write-downs): the same sum, not the square of the bonds held. |
| 389 | 3 | `void recountBonds()` | The total, from the bonds themselves: after anything that moved many at once. |
| 398 | 20 | **type** `public record HomeKey(int recipe, String dwelling, boolean insured, boolean lost) implements Comparable<Hom...` | WHAT KIND OF HOME A POSITION IS (HO1): the recipe it was built from, the dwelling's type, whether its loan is insured, and whether the home is LOST: destroyed, with what was owed on it still owed (REV-HO1's second loo... |
| 400 | 1 | `public HomeKey(int recipe, String dwelling, boolean insured)` _(in Household.HomeKey)_ | A home that stands. |
| 402 | 1 | `public HomeKey destroyed()` _(in Household.HomeKey)_ | The same kind of home, destroyed: what is still owed on it. |
| 404 | 1 | `public boolean covered()` _(in Household.HomeKey)_ | Whether an insurer stands behind what is owed: it does not pay for a home's destruction, so a lost home's debt has none. |
| 405 | 12 | `public int compareTo(HomeKey o)` _(in Household.HomeKey)_ |  |
| 433 | 323 | **type** `public static final class HomePosition` | HOMES OWNED, AS ONE POSITION (HO1): no home and no mortgage has an identity here, only the sums of one kind of home in one cell. |
| 453 | 18 | `public double field(int k)` _(in Household.HomePosition)_ | Field k of FIELDS, in the order above. |
| 473 | 18 | `public void field(int k, double v)` _(in Household.HomePosition)_ | Sets field k of FIELDS. |
| 493 | 1 | `static boolean arrears(int k)` _(in Household.HomePosition)_ | Whether field k is of the arrears, which belong to the homes behind. |
| 496 | 1 | `public double holders()` _(in Household.HomePosition)_ | The households it is a position of: the owners of its homes, or those who still owe on one lost. |
| 499 | 1 | `public double owed()` _(in Household.HomePosition)_ | Everything owed on it: the balance and the arrears. |
| 502 | 8 | `public void lend(HomeContracts.Contract c, double dollars)` _(in Household.HomePosition)_ | Lends on a contract of its kind: the dollars join what it carries on it, and the sums with them (a dollar lent on a new contract owes a dollar). |
| 512 | 1 | `public double lentOn(int id)` _(in Household.HomePosition)_ | The dollars first lent it carries on a contract. |
| 515 | 5 | `public int contracts()` _(in Household.HomePosition)_ | The contracts it carries a loan on. |
| 522 | 14 | `private void reach(int lo, int hi)` _(in Household.HomePosition)_ | Makes room for the contracts from `lo` to before `hi`. |
| 541 | 30 | `void restate(HomeContracts contracts, boolean insured)` _(in Household.HomePosition)_ | The sums struck from the loans: what a kind's contracts stand at, over the dollars first lent it carries on each, and the principal overdue with them. |
| 573 | 1 | `private void none()` _(in Household.HomePosition)_ | It carries no loan. |
| 576 | 6 | `HomePosition clear()` _(in Household.HomePosition)_ | Nothing, its list kept to be filled again: one of the sums a month's moves are worked out in. |
| 584 | 4 | `private void trim(int lo, int hi)` _(in Household.HomePosition)_ | Keeps the contracts from place lo to before hi: the rest of the list is nothing. |
| 594 | 17 | `HomePosition takeDefault(double g, double share, double rate, boolean lostKind)` _(in Household.HomePosition)_ | Takes out the homes behind that default, `g` of them in the share given of the position, with the share `rate` of its arrears; returns what went, its sums alone (its loans are not a cell's any more). |
| 616 | 15 | `double[] tiltOf(HomeContracts contracts, boolean insured, double[] tilt)` _(in Household.HomePosition)_ | The mean, the lowest and the highest of `tilt` (indexed from contracts.first(insured), as the contracts are) over the contracts of the kind it carries loans on that owe, the mean weighed by the dollars first lent on e... |
| 638 | 34 | `HomePosition takeDefaultByContract(double g, double rate, boolean lostKind, HomeContracts contracts, boolean insured, double[] ...` _(in Household.HomePosition)_ | takeDefault() with a share of each contract's loans of its own (LP1): shares[j] of what it carries on the contract of the kind with id contracts.first(insured) + j (none where the list stops short), the homes behind t... |
| 674 | 6 | `HomePosition blend(double f, HomePosition o, double g)` _(in Household.HomePosition)_ | This position times f (a share: not less than none) and another times g, in place: what addScaled() of the two into a new one comes to (g 0 or no other: this one alone). |
| 682 | 9 | `double principalRate(HomeContracts contracts, boolean insured)` _(in Household.HomePosition)_ | Rate x principal of the month's payment, over its loans: what the principal it leaves unpaid bears. |
| 692 | 1 | `public HomePosition copy()` _(in Household.HomePosition)_ |  |
| 695 | 6 | `public boolean isEmpty()` _(in Household.HomePosition)_ | True when every field is zero: a position nobody holds is not kept. |
| 703 | 1 | `public HomePosition scaled(double f)` _(in Household.HomePosition)_ | A new position, every field times f (a per-household position times its households is the total, and back). |
| 710 | 8 | `HomePosition afterPrincipal(double paid)` _(in Household.HomePosition)_ | A new position of what is left once `paid` of its principal is paid, the late principal first (LP1: the bank's advance comes back before the contracts' loans): the contracts' loans, their rate weight and payment are c... |
| 720 | 12 | `public HomePosition addScaled(HomePosition o, double f)` _(in Household.HomePosition)_ | This position plus o times f, field by field and contract by contract; this one, for a chain. |
| 734 | 6 | `HomePosition addSums(HomePosition o, double f)` _(in Household.HomePosition)_ | ...field by field alone. |
| 742 | 6 | `void money(double scale)` _(in Household.HomePosition)_ | Every figure in money in the new unit; the homes, the homes behind and the homes lost are counts. |
| 750 | 5 | `HomePosition floor()` _(in Household.HomePosition)_ | No part of it less than nothing (a subtraction's residue). |
| 766 | 5 | `public double owners()` | The share of this cell's households that own their home (the homes of every kind, per household): 0 to 1. |
| 773 | 5 | `public double owingOnLost()` | The share of this cell's households whose home was lost and who still owe on it. |
| 780 | 5 | `public double lostHomePayment()` | What they pay a month on it, per household of the cell: the loans' level payments, a debt payment to a lender (TDS). |
| 787 | 1 | `public java.util.Map<HomeKey, HomePosition> homePositions()` | The cell's positions, by kind, per household: read only. |
| 853 | 1 | `public double mealsEaten()` |  |

### WHO CAN AFFORD THE CLINIC (2026-09-19) (lines 855-896)

### GROCERIES AT A PRICE (0.7.43; the project's spec-inflation.md 2.6) (lines 897-1004)

| line | len | member | says |
|---:|---:|---|---|
| 948 | 1 | `public double need()` |  |
| 949 | 1 | `public double foodMoney()` |  |
| 950 | 1 | `public double voucher()` |  |
| 951 | 1 | `public double groceriesGot()` |  |
| 952 | 1 | `public double groceriesAsked()` |  |
| 953 | 1 | `public double groceriesNeed()` |  |
| 954 | 1 | `public double assistance()` |  |
| 959 | 1 | `public double carePaid()` |  |
| 960 | 1 | `public double spendable()` |  |
| 961 | 1 | `public double careSkipped()` |  |
| 975 | 11 | `double affordCare(double fullBill, double paidBill)` | Decides how much of its care bill this household pays, after the month is settled and the plan is struck - the rule in the banner above. |

### last month's working, per household (lines 1005-1103)

| line | len | member | says |
|---:|---:|---|---|
| 1075 | 24 | **type** `interface Liquidity` | Somewhere a household short of money can sell shares before it borrows. |
| 1077 | 1 | `double sell(Household cell, double needPer)` _(in Household.Liquidity)_ |  |
| 1086 | 1 | `default double sellPaper(Household cell, double needPer)` _(in Household.Liquidity)_ | ...and the city's paper, first (0.7.1): sold to the bank's desk at the households' book ratio for exactly what is short, or everything held if that is less. |
| 1097 | 1 | `default double sellBonds(Household cell, double needPer)` _(in Household.Liquidity)_ | ...and the bonds (0.7.12), after the paper and the dollars abroad: asked on each bond's order book at the price that makes the buyer's yield this household's borrowing rate, and filled only by what rests there at that... |
| 1100 | 3 | `protected Household(FamilyStructure shape)` |  |

### what differs (lines 1104-1169)

| line | len | member | says |
|---:|---:|---|---|
| 1107 | 1 | `public abstract PayTier tier()` | The pay tier, or null for a household with no earner. |
| 1110 | 1 | `public abstract int row()` | The row this cell sums into: the tier's index, or RETIRED_ROW. |
| 1112 | 1 | `public abstract boolean isRetired()` |  |
| 1124 | 1 | `public abstract int grownUps()` | Who in the household carries the money: the earners, or the pensioners. |
| 1131 | 1 | `public double earningWeight()` | Who in the household the row's INCOME is split by. |
| 1134 | 1 | `public boolean canBeEvicted()` | True for a cell whose households lose their home when they cannot pay for it. |
| 1141 | 1 | `public int stockGroup()` | The row whose people this cell's people most often ARE, for the money to follow them: its own row, for everybody but the out of work. |
| 1148 | 1 | `protected double baskets()` | Baskets of food one of these households has to buy: one a head, for everybody but a prisoner, whom the city feeds (the prisons' upkeep). |
| 1154 | 1 | `protected boolean debtFrozen()` | True when the debt is frozen: no interest charged, nothing discharged, nothing borrowed. |
| 1161 | 1 | `public boolean canInvest()` | True when the household decides what to do with its savings - shares, paper abroad, an offering. |
| 1168 | 1 | `public boolean tradesShares()` | True when the household buys and sells shares by the households' rules: at an offering and on the exchange. |

### reading (lines 1170-1176)

| line | len | member | says |
|---:|---:|---|---|
| 1172 | 1 | `public FamilyStructure shape()` |  |
| 1175 | 1 | `public int size()` | People in one of these households, as its SHAPE declares them. |

### A SHAPE IS NOT ALWAYS THE CENSUS (2026-09-15) (lines 1177-1371)

| line | len | member | says |
|---:|---:|---|---|
| 1206 | 1 | `public double headcount()` | People in one of these households, counting anybody who came with them. |
| 1209 | 1 | `public double getDependants()` | ...of whom this many live here without being its shape's own. |
| 1211 | 4 | `public String label()` |  |
| 1217 | 3 | `public String key()` | "COUPLE_TEEN:SKILLED", or the shape alone for the retired. |
| 1224 | 4 | `final String bondParticipant()` | The order book's name for this cell. |
| 1229 | 1 | `public double households()` |  |
| 1231 | 1 | `public boolean isEmpty()` | Under HouseholdBalance.EMPTY_CELL households: too few to strike, to hold anything or to be paid. |
| 1233 | 1 | `public double people()` | People in the whole cell - its households times what each of them holds. |
| 1235 | 1 | `public double studentDebt()` |  |
| 1236 | 1 | `public double studentBorrowed()` |  |
| 1237 | 1 | `public double studentRepaid()` |  |
| 1239 | 1 | `public double studentInterest()` | The month's interest on the student loan, per household - paid on top of studentRepaid(). |
| 1240 | 1 | `public double totalStudentDebt()` |  |
| 1241 | 1 | `public double evicted()` |  |
| 1242 | 1 | `public double rentShare()` |  |
| 1245 | 1 | `public double savings()` | Per household. |
| 1246 | 1 | `public double debt()` |  |
| 1247 | 1 | `public int lockout()` |  |
| 1250 | 1 | `public double shares(int company)` | Shares held in this company, per household. |
| 1251 | 1 | `public double totalShares(int company)` |  |
| 1254 | 1 | `public double dividends()` | This month's dividends, per household. |
| 1257 | 1 | `public double abroad()` | Dollars held abroad, per household. |
| 1259 | 1 | `public double paper()` | The city's paper held, per household, at face (0.7.1). |
| 1261 | 1 | `public double paperSold()` | ...sold this month, and its coupons and principal received, per household, in cash. |
| 1262 | 1 | `public double paperIncome()` |  |
| 1264 | 1 | `public double bonds()` | Its bonds, per household, at face, all together (0.7.12; the cell's own since round 2 - see bonds). |
| 1265 | 1 | `public double bondsSold()` |  |
| 1266 | 1 | `public double bondIncome()` |  |
| 1267 | 1 | `public double cars()` |  |
| 1269 | 1 | `public double totalCars()` | Every car this cell's households own between them. |
| 1271 | 1 | `public double abroadValue(double localPerUsd)` | ...worth this much at home, per household, at a rate. |
| 1272 | 1 | `public double sentAbroad()` |  |
| 1273 | 1 | `public double broughtHome()` |  |
| 1274 | 1 | `public double foreignInterest()` |  |
| 1277 | 1 | `public double sold()` | Shares sold this month to cover the shop, per household, in cash. |
| 1278 | 1 | `public boolean isLockedOut()` |  |
| 1281 | 7 | **type** `public record Allocation(double payShare, double ei, double rent, double sharedFees, double account, double...` | Details of the last settlement that the next census and lease book cannot reproduce. |
| 1283 | 4 | `Allocation scaled(double factor)` _(in Household.Allocation)_ |  |
| 1290 | 1 | `public double disposable()` |  |
| 1291 | 1 | `public double afterFixed()` |  |
| 1297 | 1 | `public double bills()` | The month's recurring bills, per household: what settle() (or restrike()) took off its take-home before anything was spent - the rent, the fees, the card's interest and the minimum paid on it, the student loan's inter... |
| 1298 | 1 | `public double interest()` |  |
| 1299 | 1 | `public double drawn()` |  |
| 1300 | 1 | `public double unfunded()` |  |
| 1301 | 1 | `public double borrowed()` |  |
| 1303 | 1 | `public double loanFee()` | The bank's fee on this month's borrowing, added to the debt (0.7.7). |
| 1305 | 1 | `public double accountFee()` | The bank's account fee this month (0.7.7). |
| 1306 | 1 | `public double repaid()` |  |
| 1307 | 1 | `public double banked()` |  |
| 1308 | 1 | `public double want()` |  |
| 1309 | 1 | `public double planned()` |  |
| 1310 | 1 | `public double rate()` |  |
| 1311 | 1 | `public double subsistence()` |  |
| 1314 | 1 | `public double luxuryWant()` | What this household would put over a luxury counter this month. |
| 1317 | 1 | `public double carsSold()` | Cars this cell sold second-hand this month, in total. |
| 1318 | 1 | `public double bankrupt()` |  |
| 1319 | 1 | `public double seizedSavings()` |  |
| 1322 | 1 | `public boolean isCutOff()` | True when the bank has stopped lending to this cell - ceiling or lockout. |
| 1350 | 1 | `public boolean isGoingShort()` | Whether this household planned to spend less than it wanted to. |
| 1353 | 1 | `public double totalSavings()` | The cell's totals: the per-household figure times the households. |
| 1354 | 1 | `public double totalAbroad()` |  |
| 1355 | 1 | `public double totalPaper()` |  |
| 1356 | 1 | `public double totalBonds()` |  |
| 1357 | 1 | `public double totalDebt()` |  |
| 1358 | 1 | `public double totalInterest()` |  |
| 1359 | 1 | `public double totalBorrowed()` |  |
| 1360 | 1 | `public double totalAccountFees()` |  |
| 1361 | 1 | `public double totalLoanFees()` |  |
| 1362 | 1 | `public double totalRepaid()` |  |
| 1363 | 1 | `public double totalPlanned()` |  |
| 1364 | 1 | `public double totalWant()` |  |
| 1370 | 1 | `public double netWorth()` | Net worth of one of these households: what it has less what it owes. |

### the month (lines 1372-2083)

| line | len | member | says |
|---:|---:|---|---|
| 1391 | 4 | `void settle(double disposablePer, double rentPerHome, double feesPer, double spentPer, double foodPricePerHead, double riskFree...` | Settles a month: the bills in order, the shop against what was actually spent, and savings, then credit, then going without. |
| 1400 | 186 | `void settle(double disposablePer, double rentPerHome, double feesPer, double spentPer, double foodPricePerHead, double riskFree...` |  |
| 1592 | 3 | `double plan(double localPerUsd)` | Plans the next month, without settling one. |
| 1600 | 3 | `double plan(double localPerUsd, double paperRatio)` | (0.7.1): the households' book at the curve over its face |
| 1611 | 3 | `double plan(double localPerUsd, double paperRatio, double spendFactor)` | household plans (0.7.3): HouseholdBalance .spendFactor() on the month's real deposit rate, 1 at no real return - see AND WHAT IT SPENDS ANSWERS THE REAL RATE below |
| 1622 | 158 | `double plan(double localPerUsd, double paperRatio, double spendFactor, double bondRatio)` | this month (0.7.12): every cell's holdings together at the bonds' value over their face - in the net worth the wealth term reads, and not in what can be spent, because a bond sells only when somebody buys it |
| 1782 | 11 | `void restrike(double disposablePer, double rentPerHome, double feesPer, double foodPricePerHead, double riskFreeAnnual)` | Re-strikes the fixed part of the month for the plan alone: the load path. |
| 1805 | 6 | `protected double fundShortfall(double still, double disposablePer)` | What is still short after savings, the city's paper, the paper abroad and the shares: the revolving credit line, up to its ceiling. |
| 1813 | 47 | `private double fundCardShortfall(double still, double disposablePer)` | The bank's card draw, distinct from the student's tuition/living loan. |
| 1868 | 1 | `protected double planningRoom()` | What the plan may count on borrowing: the credit room, less the fee drawing it would add (0.7.7), for everyone but a student. |
| 1871 | 4 | `public double capitalRoom()` | What the bank's capital lets this cell draw this month, per household: up to its capitalCeiling. |
| 1877 | 3 | `public double lendableRoom(double disposablePer)` | What the bank will actually lend one of these this month: its credit room, and no more than its capital allows (0.7.8). |
| 1882 | 3 | `public double monthsOwed()` | Months of income this household owes - and with a debt and no income at all, past any credit ceiling. |
| 1887 | 4 | `public double lossAllowance()` | What the bank sets aside against this cell's debt, in total (0.7.8): Bank.cardAllowance() on its late balances - a year's loss on a frozen debt, which nothing discharges while it is frozen. |
| 1893 | 1 | `public double debtInTrouble()` | This cell's debt, in total, behind on its card minimums; nothing when it is not. |
| 1896 | 1 | `protected double studentRepayment()` | The month's student-loan instalment (principal), per household. |
| 1899 | 1 | `protected double studentInterestDue()` | The month's interest on the student loan at the city's rate, per household. |
| 1906 | 1 | `public double studentInterestAt(double annualRate)` | What a month's interest on the loan would be at an annual rate - the same figure studentInterestDue() charges, for a screen previewing a rate the city has not set. |
| 1909 | 6 | `public double creditRoom(double disposablePer)` | What the bank will still lend one of these: the ceiling less what is owed, or nothing. |
| 1923 | 35 | `double chargeOff()` | A share of late balances charges off after allowing for monthly cures. |
| 1966 | 8 | `void keepOwed(double cardInterest, double instalment)` | What this cell could not fund of its card's interest and its student instalment stays owed, per household (HL2, REV-HL2 r2): a lender does not forgive a missed payment. |
| 1976 | 14 | `void clearWorking()` | Nothing to strike: the working is blank, the position stands. |
| 1992 | 15 | `void clearAll()` | The cell is empty: no position either. |
| 2009 | 67 | `void redenominate(double scale)` | Everything in money, in the new unit. |
| 2078 | 5 | `public String toString()` |  |

