# HouseholdBalance.java - 8,026 lines · 514 methods · 59 constants · model

`ham/citybuildersim/HouseholdBalance.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

> The households' balance sheet: what they have saved, what they owe, and what
> happens in the month they cannot cover the shop.
> 
> ==================== WHY THIS EXISTS ====================
> 
> Retail demand was `min(storeCoverage, population)` - a headcount, with no
> reference whatever to what anybody earned. So the shops sold the same basket
> to an unskilled single adult on $552 and to an Elite household on $18,673,
> and the household screen carried a five-line paragraph admitting it:
> 
>     "Nothing in the model ties spending to income yet - rent is the same per
>      head for everyone and so is the weekly shop - so a poor household is
>      charged what a rich one is. Those deficits are a missing budget
>      constraint, not a result."
> 
> A deficit that nothing funds is money from nowhere. This is the constraint.
> 
> ==================== THE WATERFALL ====================
> 
> Jerus's design, and it is the right shape: a household short of money does
> not simply eat less. It spends its savings, then it borrows, and only when
> both are gone does it go without - at which point going without is a health
> problem rather than an accounting one.
> 
>     payslip  ->  rent  ->  fees (healthcare, tuition, interest)  ->  food
> 
>     food short?   savings first, then credit, then go hungry
>     food spare?   pay down the debt first, then bank it
> 
>     ...and the clinic's fee is the one bill that gives way before food
>     (2026-09-19): a household that has run through its income, its
>     savings, its shares and its credit and would still eat less skips
>     the care bill first, and that share of its people goes untreated.
>     See Household.affordCare().
> 
> Debt before hunger and repayment before saving are both deliberate: they are
> what a household actually does, and each is the direction that makes the
> failure arrive slowly enough for the player to see it coming. The waterfall
> itself lives in Household.settle(); this class decides what each household
> is handed and adds up what they did.
> 
> ==================== SIXTY-EIGHT CELLS, NOT SEVEN ROWS ====================
> 
> Jerus, 2026-09-10: "I need it per household and pay tier type."
> 
> Until then the stocks were kept per pay tier - seven rows - and the header
> here argued that the shape could not carry a stock because FamilyModel
> rebuilds every household from scratch each month: "a stock attached to
> 'unskilled couple with a teen' would be a stock of nothing, handed to a
> different set of people every month." The tier survived; the shape did not.
> 
> It does now, because the money follows the people. Every cell of the family
> matrix is a Household object with its own savings, debt and credit line, and
> when the monthly rebuild moves households between cells - a child ages into
> a teen, five singles take a flatshare, a worker retires - their money moves
> with them. See followThePeople(). What used to be seven rows of arrays is
> sixty-eight objects (ninety-nine since HS1, a hundred and forty-one since
> HS2's young working cells) this class holds, sums and
> strikes; the row getters the screens read are sums of the cells, and the
> tier is a view rather than the unit.
> ... (24 more lines in the source)

**Uses:** [Household](Household.md) (543), [PayTier](PayTier.md) (61), [FamilyStructure](FamilyStructure.md) (52), [Equity](Equity.md) (43), [AgeBand](AgeBand.md) (41), [AdultStage](AdultStage.md) (37), [WorkingHousehold](WorkingHousehold.md) (17), [UnemployedHousehold](UnemployedHousehold.md) (11), [HouseholdAccounts](HouseholdAccounts.md) (8), [RetiredHousehold](RetiredHousehold.md) (8), [FamilyModel](FamilyModel.md) (7), [HomeContracts](HomeContracts.md) (6), [HomeMarket](HomeMarket.md) (6), [Bank](Bank.md) (5), [TaxPolicy](TaxPolicy.md) (5), [StudentHousehold](StudentHousehold.md) (5), [CreditRules](CreditRules.md) (5), [OwnerHousehold](OwnerHousehold.md) (5), [OutwardInvestment](OutwardInvestment.md) (5), [BondMarket](BondMarket.md) (4), [OrphanHousehold](OrphanHousehold.md) (3), [PrisonerHousehold](PrisonerHousehold.md) (3), [HousingInventory](HousingInventory.md) (3), [JobType](JobType.md) (2), [EstateCustody](EstateCustody.md) (2), [LoanPackage](LoanPackage.md) (2), [Restaurants](Restaurants.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [Exchange](Exchange.md) (2), [Debt](Debt.md) (2)... and 7 more

**Used by (100):** [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [Auction](Auction.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BankScreen](BankScreen.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondFacesCheck](BondFacesCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [Buyback](Buyback.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CityBasket](CityBasket.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CrimeCheck](CrimeCheck.md), [DataSave](DataSave.md), [DebtStatistics](DebtStatistics.md), [DebtStatisticsCheck](DebtStatisticsCheck.md), [DenominationCheck](DenominationCheck.md), [EducationCheck](EducationCheck.md), [Equity](Equity.md), [EquityCheck](EquityCheck.md), [EstateCustody](EstateCustody.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [FamilyModel](FamilyModel.md), [FinancialOwnerFinding](FinancialOwnerFinding.md), [FloatLinkCheck](FloatLinkCheck.md), [ForestryCheck](ForestryCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [Household](Household.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [LuxuryCounter](LuxuryCounter.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MarketCheck](MarketCheck.md), [MaterialsCheck](MaterialsCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Motoring](Motoring.md), [Offending](Offending.md), [OrderDoorCheck](OrderDoorCheck.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCohorts](PopulationCohorts.md), [PrizeCheck](PrizeCheck.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [ReadPathCheck](ReadPathCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [Retail](Retail.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [TradeScreen](TradeScreen.md), [WoodProductsCheck](WoodProductsCheck.md)

## Sections

| line | section |
|---:|---|
| 104 | · the dials |
| 159 | AND A HOUSEHOLD SPENDS OUT OF WHAT IT HAS, NOT ONLY OUT OF WHAT IT |
| 224 | ...AND WHAT IT SPENDS EATING OUT (2026-09-18) |
| 250 | AND THE CEILING, WHICH IS IN MEALS AND NOT IN MONEY (2026-09-18) |
| 266 | AND IT IS NOT ENOUGH, WHICH IS THE REAL ANSWER (2026-09-17) |
| 295 | AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) |
| 369 | BANKRUPTCY |
| 394 | · the cells |
| 841 | · the doors follow the people (RES3c, 2026-11-25) |
| 901 | THE PRICE AT THE CLINIC DOOR (2026-09-19) |
| 981 | · the student loan's rate (2026-09-21) |
| 1020 | · the bank's account fee (0.7.7) |
| 1108 | · the month |
| 1204 | EVERY HOUSEHOLD, OR ONE OF THEM |
| 1449 | THE MONTH |
| 1554 | · ...AND A MEAL OUT IS FOOD (2026-09-18) |
| 2026 | THE STOCK BELONGS TO THE PEOPLE, NOT TO THE CELLS |
| 2285 | · the last sale, carried with its people (PH1) |
| 2556 | POSITIVE WEIGHTED HOUSEHOLDS OWN THEIR POSITIONS (RES3) |
| 2676 | MONEY FOLLOWS PEOPLE (HS1, 2026-11-18) |
| 2844 | · the retired's money against the working's (HS1) |
| 3391 | · EVERY SHARE HERE IS A FRACTION, AND IS HELD TO BEING ONE (2026-09-16) |
| 3691 | THE CARS (2026-09-16) |
| 3770 | AND THEY BORROW FOR IT (2026-09-17) |
| 3855 | THE SECOND-HAND MARKET (2026-09-17) |
| 4058 | WHOLE CARS, AND WHY THE FLOOR IS LOAD-BEARING (2026-09-16) |
| 4249 | · the second-hand market |
| 4314 | GROCERIES AT A PRICE, AND FOOD ASSISTANCE (0.7.43) |
| 4504 | · who goes without, read for the screens (0.7.45) |
| 4549 | THE LUXURY COUNTER (2026-09-17) |
| 4650 | THE TABLE (2026-09-18) |
| 4951 | THE MARKET |
| 5020 | THE WORLD'S PAPER |
| 5038 | THE ROUNDING FLOOR, AND WHY IT IS SEEDED (2026-09-16) |
| 5139 | · THE COUPON IS PAID HOME, NOT ROLLED (2026-09-17) |
| 5237 | THE CITY'S PAPER, AT HOME (0.7.1) |
| 5490 | THE BUSINESSES' BONDS, AT HOME (0.7.12) |
| 5756 | · the people outside the families |
| 5831 | · what the bank is owed |
| 6097 | · reading |
| 6241 | THEFT (2026-09-11) |
| 6320 | THE OFFER |
| 6677 | · saving |
| 6940 | · THE SLOT COUNT ALONE DOES NOT SAY WHAT THE SLOTS ARE (2026-09-12) |
| 7307 | HOMES OWNED (HO1) |
| 7789 | · the owners' bills (HO1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 99 | `HouseholdBalance.ROWS` | `Household.ROWS` | One row per pay tier, the retired, and since 2026-09-11 the out of work, the students and the orphans - the same shape as HouseholdAccounts. |
| 102 | `HouseholdBalance.ROWS_BEFORE_OUTSIDE` | `Household.RETIRED_ROW + 1` | The rows before the people outside the families had books: the six tiers and the retired. |
| 116 | `HouseholdBalance.CREDIT_LIMIT_MONTHS` | `6` | How many months of take-home a household can owe before the lender stops. |
| 135 | `HouseholdBalance.RISK_SLOPE` | `.015` | Extra spread per month of income owed. |
| 138 | `HouseholdBalance.MAX_RATE` | `Bank.CARD_RATE_CAP` | Nobody is charged more than this, however deep they are. |
| 157 | `HouseholdBalance.MARGINAL_PROPENSITY` | `.80` | How much of the money above subsistence a household spends. |
| 202 | `HouseholdBalance.WEALTH_SPENT_A_MONTH` | `.0033` | What share of its net worth a household spends in a month, over and above what it spends out of income. |
| 222 | `HouseholdBalance.LUXURY_SHARE_OF_SURPLUS` | `.5` | What share of the income a household does NOT spend on food goes over a luxury counter instead of into the bank. |
| 237 | `HouseholdBalance.MEAL_SHARE_OF_SURPLUS` | `.25` |  |
| 248 | `HouseholdBalance.MEAL_SHARE_OF_WEALTH` | `.5` | ...and the share of a FORTUNE'S monthly spend that goes on a table. |
| 264 | `HouseholdBalance.MOST_MEALS_EATEN_OUT` | `1 / 3.0` |  |
| 339 | `HouseholdBalance.SAVING_RESPONSE` | `1.0` | How hard a household's spending above subsistence answers the real deposit rate: at 1.0 ten points of real return cut it by a tenth and ten points of negative real return raise it by a tenth (provisional - Jerus's num... |
| 342 | `HouseholdBalance.SPEND_FLOOR` | `.5` | The least share of its spending above subsistence a household keeps however well saving pays: half - no real return makes a household spend nothing above a basket a head. |
| 345 | `HouseholdBalance.SPEND_CEILING` | `1.5` | The most it spends however badly saving pays: half as much again - no negative real return makes a household spend without limit. |
| 367 | `HouseholdBalance.OPENING_BUFFER_MONTHS` | `1.5` | A month's savings a founding city's households already have. |
| 389 | `HouseholdBalance.LOCKOUT_MONTHS` | `12` | Months a discharged household cannot borrow. |
| 392 | `HouseholdBalance.LEAVE_ON_BANKRUPTCY` | `.25` | ...and the share of them who give up on the city entirely. |
| 431 | `HouseholdBalance.TAX_FLOW_SLOTS` | `9` | Fixed tax-book slots: two receipts, two call counts, domestic/foreign gains receipts, assessment, loss, consolidation. |
| 432 | `HouseholdBalance.CG` | `0, DIV = 1, GAINS_CALLS = 2, DIV_CALLS = 3, DOMESTIC_CG = 4, FOREIGN_CG = 5, ...` |  |
| 695 | `HouseholdBalance.BoardStrike.NONE` | `new BoardStrike(java.util.Map.of(), java.util.Map.of(), 0)` |  |
| 805 | `HouseholdBalance.EVERY_HOME` | `new Household.HomeKey(0, null, false), EVERY_HOME_LOST = EVERY_HOME.destroyed()` | The kinds a census quote's homes are: those that stand, and those lost. |
| 847 | `HouseholdBalance.HousingRoute.NONE` | `new HousingRoute(java.util.Map.of(), java.util.Map.of())` |  |
| 2573 | `HouseholdBalance.EMPTY_CELL` | `.5` | Minimum cohort for the existing optional eligibility paths; actual positive financial recipients still settle. |
| 2755 | `HouseholdBalance.FLOW_RETIRE` | `0, FLOW_AGE_ON = 1, FLOW_DIE_ADULT = 2, FLOW_DIE_SENIOR = 3, FLOW_DIE_ELDER =...` | Slots of the month's flows, as setFlows() strikes them and flowsToSave() writes them: the shares of a band, and the evicted who left, a share of the out of work off benefits: every slot a share, so a scaled city's sav... |
| 2763 | `HouseholdBalance.RETIRING` | `0, AGEING_ON = 1, PARTNER_DIES = 2, DYING_ALONE = 3, LEAVING = 4, MOVING_UP =...` | The kinds of flow, for the month's record (getFlowHouseholds(), getFlowSavings()); MOVING_UP is the young turning 35 (HS2). |
| 2893 | `HouseholdBalance.OUT_OF_THE_CITY` | `- 1, AN_ESTATE = - 2` | A Move's destination when it leaves the city, or is an estate. |
| 3728 | `HouseholdBalance.CAR_LIFE_MONTHS` | `180` | How long a car lasts. |
| 3740 | `HouseholdBalance.CAR_ADOPTION` | `.02` | What share of the households who have never owned a car buy one in a month, before they are asked whether they can afford it. |
| 3768 | `HouseholdBalance.TRANSIT_DETERRENT` | `.5` | How much of the wanting a fully-served transit system takes away. |
| 3827 | `HouseholdBalance.CAR_DEPOSIT` | `.20` | The least of a car's price a household must find in cash before a lender will put up the rest. |
| 3853 | `HouseholdBalance.CAR_CREDIT_SHARE` | `.5` | How much of what a household could still borrow a lender will actually advance against a car. |
| 3912 | `HouseholdBalance.USED_CAR_FLOOR` | `.15` | What a scrapper pays, as a share of a new car. |
| 3921 | `HouseholdBalance.USED_CAR_CEILING` | `.70` | ...and what one fetches when buyers are queueing, on the same terms. |
| 4271 | `HouseholdBalance.CAR_SALE_HORIZON_MONTHS` | `CREDIT_LIMIT_MONTHS` | How far ahead a household looks before it decides the car has to go. |
| 4353 | `HouseholdBalance.FOOD_ASSISTANCE_MEANS_SHARE` | `.5` | A household is eligible for food assistance when a basket a head would take more than this share of what it has after its fixed bills and its investment income over the year: half. |
| 4367 | `HouseholdBalance.MEANS_INCOME_MONTHS` | `12` | Months the means test's investment income is smoothed over, as an exponential average - a twelfth of the gap a month, the year Expectations smooths inflation over (0.7.45; the UI spec's B16). |
| 5068 | `HouseholdBalance.MIN_MOVE` | `PriceLevel.atFounding(1e-12)` |  |
| 5280 | `HouseholdBalance.HOUSEHOLD_PAPER_APPETITE` | `20` | The share of an issue the households take, per unit of spread between its yield and the deposit rate: 20 - a fifth of an issue for each point. |
| 5283 | `HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE` | `.5` | ...and, for a BUSINESS issue, never more than this share of one: half, because a bond market with no bank in it is no longer the bank's market (BondMarket). |
| 6334 | `HouseholdBalance.SHARE_CUSHION_MONTHS` | `3` | Months of take-home, or of the month's outgoings where they are more (cushion()), a household keeps in the bank before it buys a share; months of take-home its spending budgets leave there (spendingCushion()). |
| 6386 | `HouseholdBalance.SHARE_OF_EXCESS` | `.30` | The share of what is past the cushion it puts into one offering. |
| 6743 | `HouseholdBalance.CELL_SLOTS_BEFORE_SHARES` | `8` | Figures carried per cell before the shares were appended (2026-09-10, evening). |
| 6746 | `HouseholdBalance.CELL_SLOTS_BEFORE_ABROAD` | `CELL_SLOTS_BEFORE_SHARES + Equity.COMPANIES.length` | ...and before the dollars abroad were (2026-09-11). |
| 6749 | `HouseholdBalance.CELL_SLOTS_BEFORE_STUDENT_DEBT` | `CELL_SLOTS_BEFORE_ABROAD + 1` | ...and before the student loans were (2026-09-11, afternoon). |
| 6752 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARS` | `CELL_SLOTS_BEFORE_STUDENT_DEBT + 1` | ...and before the cars were (2026-09-16). |
| 6755 | `HouseholdBalance.CELL_SLOTS_BEFORE_INVESTMENT_INCOME` | `CELL_SLOTS_BEFORE_CARS + 1` | ...and before the month's investment income was (2026-09-17). |
| 6765 | `HouseholdBalance.CELL_SLOTS_BEFORE_MEALS` | `CELL_SLOTS_BEFORE_INVESTMENT_INCOME + 1` | ...and the dinners, appended 2026-09-18. |
| 6775 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARE` | `CELL_SLOTS_BEFORE_MEALS + 1` | ...and the share of the cell's people who paid for care, appended 2026-09-19. |
| 6784 | `HouseholdBalance.CELL_SLOTS_BEFORE_PAPER` | `CELL_SLOTS_BEFORE_CARE + 1` | ...and the city's paper, appended 2026-09-22 (0.7.1). |
| 6796 | `HouseholdBalance.CELL_SLOTS_BEFORE_BONDS` | `CELL_SLOTS_BEFORE_PAPER + 1` | ...and the cell's bonds at face, all together, appended 0.7.12: since round 2 the sum of what it holds bond by bond (saved under its own key, householdBondsByCell), and in a round-1 save its claim on the households' o... |
| 6810 | `HouseholdBalance.CELL_SLOTS_BEFORE_GROCERIES` | `CELL_SLOTS_BEFORE_BONDS + 1` | ...and the last sale's groceries, appended 0.7.43: the baskets each household got, the baskets it asked for at the price, the baskets it needed, and the food assistance paid on them - written at the bottom of the mont... |
| 6818 | `HouseholdBalance.CELL_SLOTS_BEFORE_MEANS_INCOME` | `CELL_SLOTS_BEFORE_GROCERIES + 4` | ...and the investment income the food assistance means test reads, smoothed over MEANS_INCOME_MONTHS, appended 0.7.45. |
| 6828 | `HouseholdBalance.CELL_SLOTS_BEFORE_AFTER_FIXED` | `CELL_SLOTS_BEFORE_MEANS_INCOME + 1` | ...and before each cell's income after its fixed bills was carried (A4). |
| 6831 | `HouseholdBalance.CELL_SLOTS_BEFORE_BASIS` | `CELL_SLOTS_BEFORE_AFTER_FIXED + 1` | Figures carried per cell, in the order toCellSaveArray() writes them: the eight, a share count per company, the dollars abroad, the student loan, the cars, the month's investment income, the month's meals eaten out, t... |
| 6833 | `HouseholdBalance.CELL_SLOTS_BEFORE_SECURED_TAX` | `CELL_SLOTS_BEFORE_BASIS + Equity.COMPANIES.length + 2` | Basis by company, loss carry and the current month's taxable gains appended by HT1. |
| 6835 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARDS` | `CELL_SLOTS_BEFORE_SECURED_TAX + 2 * Equity.COMPANIES.length` | The tagged units and limited claims, appended after the basis checkpoint. |
| 6837 | `HouseholdBalance.CELL_SLOTS_BEFORE_EVERYDAY` | `CELL_SLOTS_BEFORE_CARDS + 16` | Four card stocks, ten settled figures and two pending departure positions (HC1). |
| 6839 | `HouseholdBalance.CELL_SLOTS` | `CELL_SLOTS_BEFORE_EVERYDAY + 1` | The plan's everyday spending, the cushion's measure of spending (ASH4); an older save reads it as nothing until the month plans. |
| 7348 | `HouseholdBalance.HOME_DUST` | `1e-9` | How far, relative to the figure, a total taken apart into households and put back may differ before addHomes() or a restore calls it more than there is. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 406 | `private final Household[] cells` | Every meaningful cell of the family matrix, in one fixed order: the working shapes by declaration, each across the six tiers - the established's eleven, then the young's seven (HS2) - then the four retired shapes, eac... |
| 407 | `private final int[][] index` |  |
| 410 | `private final int[][] youngIndex` | The young's cells by shape and tier (HS2): -1 for a shape the young do not form (AdultStage.forms). |
| 412 | `private final java.util.List<Household> view` |  |
| 413 | `private final int[] unemployedIndex` |  |
| 414 | `private int studentIndex` |  |
| 415 | `private final int[] orphanIndex` |  |
| 416 | `private int prisonerIndex` |  |
| 417 | `private int ownerIndex` |  |
| 425 | `private boolean ownerLine` | True when a listing company's founders' shares go to the owner families (BO1) and not to every household. |
| 427 | `private TaxPolicy investmentPolicy` |  |
| 428 | `private java.util.function.BiConsumer<String, Double> investmentTaxReceipt` |  |
| 429 | `private java.util.function.IntToDoubleFunction investmentPrice` |  |
| 434 | `private final double[] taxFlows` |  |
| 435 | `private boolean taxWindow` |  |
| 436 | `private final double[] governmentClaim` |  |
| 437 | `private final double[] departingTaxShares` |  |
| 438 | `private final double[] departingTaxClaim` |  |
| 439 | `private boolean departuresHandedOff` |  |
| 440 | `private Equity investmentRegister` |  |
| 441 | `private java.util.function.IntToDoubleFunction sharesShort` |  |
| 586 | `private EstateCustody custody` |  |
| 587 | `private BondMarket custodyBonds` |  |
| 592 | `final double[][] security` |  |
| 593 | `double loss, cashTax` |  |
| 636 | `private final int[] ownerFloorMonths` | Per company: -1 when it has no owner family; 0 or more when it has one, and then the number is the months its fair value has sat at the exchange's floor (the family gives up after OwnerHousehold.OWNER_BROKE_MONTHS). |
| 650 | `private ToDoubleFunction<Household> outsideCensus` | How many households are in each cell the family matrix does not hold - the out of work, the students, the orphans. |
| 661 | `private ToDoubleFunction<Household> rentShares` | The share of a door's rent one household of a cell pays: 1 alone in its own home, a fifth sharing, half doubled up, none with no door. |
| 663 | `private ToDoubleFunction<Household> rentBills` | RES3 actual class bill per household; NaN retains the bare-model pooled-rent API. |
| 666 | `private ToDoubleFunction<Household> parkingBills` | RES4: the bays a cell's households lease, per household per month; a fixed bill beside the rent, 0 until the game wires it. |
| 674 | `private ToDoubleFunction<Household> parkingTotals` | RES4: a cell's whole parking bill struck for the month (its leases' bills, whatever its households), for the cell with none left to bill; 0 until the game wires it. |
| 681 | `private ToDoubleFunction<Household> rentTotals` | REV-RES4: a cell's whole rent struck for the month (its leases' rents, whatever its households), for the cell with none left to bill; 0 until the game wires it. |
| 699 | `private java.util.function.Function<HouseholdBalance, BoardStrike> board` |  |
| 700 | `private java.util.function.Supplier<BoardStrike> boardStruck` |  |
| 850 | `private HousingRoute housingRoute` | The route the last housing quote struck (strikeHousingBudgets()): a quote's, not saved, struck again each month. |
| 895 | `private ToDoubleFunction<Household> outsideDependants` | Dependants living in each cell the family matrix does not hold. |
| 936 | `private double[] careBillByRow` | This month's treatment fees by row, as the households were billed them, or null for a caller that does not price care. |
| 939 | `private double[] careBillFullByRow` | ...and the treatment bill the same rows would have faced at full service. |
| 942 | `private double lastCareSkipped` | The care bills the households skipped this month, summed over the city: what they ate instead. |
| 988 | `private double studentLoanRate` |  |
| 999 | `private CreditRules credit` | THE CITY'S LENDING RULES (HO4): the bank's CreditRules, read live, so a cap or a minimum the player moves reaches the next settlement. |
| 1031 | `private double accountFee` |  |
| 1032 | `private ToDoubleFunction<Household> housedShares` |  |
| 1110 | `private double lastWrittenOff` |  |
| 1112 | `private double lastSeized` | What the month's bankrupt households' savings repaid the bank before the rest of their debt was written off (HL1; Household.discharge()), in total: part of totalRepaid(). |
| 1113 | `private double lastLeaving` |  |
| 1114 | `private double lastEvicted` |  |
| 1115 | `private double lastStudentDebtTakenAway` |  |
| 1116 | `private double lastTakenAway` |  |
| 1118 | `private double lastArrivedWith` | What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. |
| 1125 | `private double lastUnfunded` | Bills the sellers booked in full and a household could not fund (Household.settle, unfunded), summed over the households: money the shops were paid that no savings held. |
| 1127 | `private double lastUnsettledIncome` | Row take-home with no positive recipient weight: the row total less what actual households settled. |
| 1129 | `private double lastUnsettledFees` | ...the fees the row was billed for treatment and tuition that no settled cell was charged. |
| 1131 | `private double lastUnsettledShopping` | ...the row's shopping that no settled cell paid: the sellers booked the sale, the cell that was to pay it was skipped. |
| 1133 | `private double lastUnsettledRent` | Rent booked without a positive household recipient; retained as an explicit reconciliation guard. |
| 1135 | `private double lastParkingBilled` | RES4: the parking the month's settled cells were billed (per-household bill times households), in the fixed bills with the fees. |
| 1137 | `private double lastCensusStranded` | Savings left in a pool nobody is handed: a shrinking cell with no grown-ups releases its savings to a stock group that has none to claim them (moveStock, the savings stock only). |
| 1139 | `private double lastCensusCreated` | Savings a growing cell with no grown-ups keeps per household on more households: money made by the census (moveStock, the savings stock only). |
| 1140 | `private double graduating` |  |
| 1141 | `private double lastGraduated` |  |
| 1142 | `private double lastDepositInterest` |  |
| 1143 | `private double lastDelivered` |  |
| 1144 | `private double plannedSpend` |  |
| 1145 | `private double hungryPeople` |  |
| 1147 | `private double totalPeople` | Everybody here at the census the hunger was struck on, whether the last sale measured them or not. |
| 1149 | `private double measuredPeople` | The people the hunger was measured on (PH1): nobody is no reading. |
| 1151 | `private double hungryAtFullShelves` | ...of whom hungry even had the shops handed over all that was planned: the money half (0.7.27). |
| 1987 | `private final double[] tableBenefits` | THE OUT OF WORK AT A FAMILY'S TABLE (HF1, FamilyModel's banner on the out of work): a family's adult who lost a job is no earner at its tier, and the family's income is its earners' wages and that adult's benefit. |
| 2067 | `private int[] bondStockIds` | The bonds' ids in the order stocks() last listed them, one stock each from its named slot. |
| 2343 | `final double[] delta` | the households that came out of the pools: the cell's growth less the newcomers |
| 2346 | `final double cityKeep` | the households that came out of the pools: the cell's growth less the newcomers |
| 2576 | `private int lastCellsFolded` | Ownerless cells whose remaining positions were cleared. |
| 2665 | `private double[] spreadHad` | spread()'s reads of the cells' holdings, one array kept rather than one a call. |
| 2760 | `private final double[] flows` | The month's flows, as the demographics struck them, waiting for the next census. |
| 2766 | `private final double[] lastFlowHouseholds` |  |
| 2767 | `private final double[] lastFlowSavings` |  |
| 2769 | `private double lastEstateRepaid` | What the estates repaid the bank out of the dead's savings this month: part of totalRepaid(). |
| 2771 | `private double lastEstateWrittenOff` | ...the debt their savings did not cover, written off with the leavers' (in getWrittenOff()). |
| 2773 | `private double lastEstatePassed` | ...the savings passed in kind to the heirs. |
| 2775 | `private double lastPoolSavings` | Savings the pool moved between cells this month, from its row and city pools: what the flows did not explain. |
| 2880 | `final int kind, from, to, tier, heirs` |  |
| 2881 | `double out, in` |  |
| 2882 | `boolean bankrupt` |  |
| 2897 | `final java.util.List<Move> moves` |  |
| 2898 | `final double[] after` |  |
| 3512 | `final Household.HomeKey[] kinds` |  |
| 3513 | `final Household.HomePosition[][] of` |  |
| 3550 | `final double[] stay, now` |  |
| 3688 | `private final double[] lastSharesTakenAway` | Shares of each company that left the city with their holders this month. |
| 3924 | `private final double[] carsToReplace` | What died this month, per cell, waiting to be replaced. |
| 3927 | `private double lastCarsTakenAway` | ...and the cars whose owners left the city. |
| 4370 | `private double satiationPrice` | The price a full basket is still wanted at, in today's money: told by Retail at its sale and by Game where the households plan (Retail.getSatiationPrice()). |
| 4373 | `private double foodAssistance` | The food assistance dial, 0 to 1: the share of an eligible household's baskets the treasury's voucher covers. |
| 4376 | `private double lastFoodAssistancePaid, lastFedByAssistance` | What the treasury paid toward the households' groceries at the last sale, and the baskets that bought. |
| 4753 | `private double lastMealsBought, lastMealSpend, lastMealsEaten` |  |
| 4774 | `private double lastLuxuriesBought, lastLuxurySpend` |  |
| 4893 | `private double lastUsedOffered, lastUsedTraded, lastUsedSpend, lastUsedFinanced, lastUsedPrice, lastUsedNew...` |  |
| 4931 | `private double lastUsedLoanFees` |  |
| 4933 | `private double lastCarsBought` |  |
| 4934 | `private double lastCarsFinanced` |  |
| 4948 | `private double lastCarLoanFees` |  |
| 4959 | `private Exchange exchange` |  |
| 4960 | `private Equity register` |  |
| 4961 | `private Bank bank` |  |
| 4962 | `private Household.Liquidity liquidity` |  |
| 5071 | `private double minMove` | The founding-money floor in the current unit. |
| 5105 | `private double localPerUsd` | Local currency per dollar, this month: what the paper abroad is worth here. |
| 5114 | `private double lastAbroadTakenAway` | Dollars the households that left this month took with them. |
| 5295 | `private PaperDesk paperDesk` |  |
| 5313 | `private double paperRatio` | What a dollar of face of the households' paper is worth this month: the households' book at the curve over its face (DebtManager .householdBookRatio()), struck once a month by Game before the households' strike and SA... |
| 5330 | `private double spendFactor` | The month's spend factor (0.7.3): what share of its spending above subsistence every household plans, struck by Game once a month on the real deposit rate (Game.spendFactor()) before the households plan - see the bann... |
| 5505 | `private BondMarket bondMarket` |  |
| 5518 | `private double bondRatio` | What a dollar of face of the households' bonds is worth this month: every cell's holdings at the bonds' value over their face, struck by the market at its step and SAVED, because the plan reads it and the load path mu... |
| 5527 | `private double lastBondsTakenAway` | The face that left the city this month with its holders, every bond together. |
| 5567 | `private java.util.Map<String, Household> cellIndex` |  |
| 6848 | `private java.util.function.DoubleSupplier carAssetPrice` |  |
| 6849 | `private java.util.function.DoubleSupplier assetExchangeRate` |  |
| 7291 | `private int[][] flatshares` |  |
| 7335 | `private final HomeContracts homeContracts` | The loans' contracts (HO1): what a dollar first lent on each owes and pays, which the positions' loans are counted on. |
| 7339 | `private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> homesToEs...` | This month's estates' homes by the source cell's key and the kind, in the order the flows struck them; the live ledger's only. |
| 7341 | `private final java.util.TreeMap<Household.HomeKey, Household.HomePosition> homesOutbound` | ...and the homes that left the city, by kind. |
| 7343 | `private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> homesSpare` | ...and the homes a cell had over one a household once its people had moved, by the cell's key and the kind. |
| 7345 | `private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> stageMoved` | ...and the homes the month's stage movers carried into a cell, by its key and the kind, a count (HO2: takeStageMoves()). |
| 7351 | `private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> estateHomeCash` | ...and what the estates had to pay on the homes they had lost. |
| 7685 | `public String cell` |  |
| 7686 | `public int recipe` |  |
| 7687 | `public String dwelling` |  |
| 7688 | `public boolean insured, lost` |  |
| 7689 | `public double homes, basis, behind, owedLoan, owedFee, owedTax, owedCost, latePrincipal, lateRate, lostHomes` |  |
| 7691 | `public int from` | The dollars first lent on the kind's contracts from `from` on (DataSave's homeContracts are the contracts); none without a loan. |
| 7692 | `public double[] lent` |  |
| 7694 | `public double unit, balance, rateWeight, payment` | What each of them is times, and the sums over the loans as they stood (none in a row without a loan, or an edited one's: struck from the loans then). |
| 7798 | `private java.util.function.Function<Household.HomeKey, HomeMarket.Charge> homeCharges` | The charge per home of a kind that the owners are billed this month (HomeMarket's unit charges struck last month): none for a kind the market has no row for. |
| 7800 | `private java.util.function.ToDoubleFunction<Boolean> homeRate` | ...and the rate a renewing contract reprices to today, insured or not (Bank.homeMortgageRate at the policy rate): none keeps each contract's own. |
| 7810 | `final Household.HomeKey key` |  |
| 7811 | `final Household.HomePosition p` |  |
| 7812 | `final double interest, principal, tax, fee, cost, cureLate, cureLoan, cureTax, cureFee, cureCost, cure` |  |
| 7840 | `private final java.util.Map<String, Double> ownerBill` | What a cell's owners were billed this month per household of the cell, by cell: the housing quote leaves it out of the renters' fixed bills. |
| 7842 | `private final double[] ownerPrincipalPaid` | The month's owner bills paid, totals over the households: the bank's principal and interest by whether the loan is insured, the treasury's tax, the common accounts' fees by recipe, Real Estate's costs. |
| 7843 | `private double ownerTaxPaid, ownerBilled` |  |
| 7844 | `private final ByRecipe ownerFeesPaid` |  |
| 7848 | `private double[] sum` |  |
| 7849 | `private boolean[] has` |  |
| 7866 | `private double unpaidInterest, unpaidPrincipal, unpaidTax, unpaidFees, unpaidCosts` | ...and not paid (arrears, never booked by a recipient): the interest, the principal that stays in the balance, the tax, the fees and the costs, totals. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 93 | 7934 | **type** `public class HouseholdBalance` | The households' balance sheet: what they have saved, what they owe, and what happens in the month they cannot cover the shop. |

### the dials (lines 104-158)

### AND A HOUSEHOLD SPENDS OUT OF WHAT IT HAS, NOT ONLY OUT OF WHAT IT (lines 159-223)

### ...AND WHAT IT SPENDS EATING OUT (2026-09-18) (lines 224-249)

### AND THE CEILING, WHICH IS IN MEALS AND NOT IN MONEY (2026-09-18) (lines 250-265)

### AND IT IS NOT ENOUGH, WHICH IS THE REAL ANSWER (2026-09-17) (lines 266-294)

### AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) (lines 295-368)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 5 | `public static double spendFactor(double realDepositRate)` | The share of its spending above subsistence a household keeps at this real deposit rate (annual, a fraction): 1 at zero, less when saving pays, more when it costs, between SPEND_FLOOR and SPEND_CEILING. |

### BANKRUPTCY (lines 369-393)

### the cells (lines 394-840)

| line | len | member | says |
|---:|---:|---|---|
| 444 | 4 | `public void setInvestmentTaxes(TaxPolicy policy, java.util.function.IntToDoubleFunction prices, java.util.function.BiConsumer<S...` | Wires HT1 to the city's policy, live quotes and actual treasury receipts. |
| 448 | 4 | `public void attachInvestmentRegister(Equity register, java.util.function.IntToDoubleFunction shorts)` |  |
| 452 | 1 | `private void taxFlow(int slot, double amount)` |  |
| 453 | 5 | `public void beginTaxMonth()` |  |
| 458 | 1 | `public void closeTaxMonth()` |  |
| 459 | 5 | `private void resetTaxBook()` |  |
| 464 | 7 | `private void startDepartures()` |  |
| 471 | 1 | `boolean departuresHandedOff()` |  |
| 472 | 1 | `void departuresHandedOff(boolean done)` |  |
| 473 | 1 | `double departingTaxShares(int c)` |  |
| 474 | 1 | `double departingTaxClaim(int c)` |  |
| 477 | 5 | `double investmentWageRate(Household c)` | Working households use their job band's rate; every other holder uses the wage base. |
| 482 | 1 | `private void receiveInvestmentTax(boolean gain, double amount)` |  |
| 483 | 5 | `private void receiveInvestmentTax(boolean gain, double amount, boolean foreign)` |  |
| 489 | 3 | `void collectForeignTax(int company, double amount)` | Actual collection of an existing claim, not another assessment. |
| 492 | 1 | `void extinguishForeignTax(int company, double amount)` |  |
| 493 | 4 | `private void loseClaim(int company, double amount)` |  |
| 497 | 7 | `private double collectClaim(Household c, int company, double available)` |  |
| 504 | 4 | `private void extinguishClaim(Household c, int company)` |  |
| 510 | 12 | `double realizeGain(Household c, double gain)` | A month's losses offset gains in either fill order; only unused losses survive. |
| 522 | 15 | `double sellShares(Household c, int company, double quantity, double price)` |  |
| 537 | 1 | `public double getCapitalGainsTax()` |  |
| 538 | 1 | `public double getDividendTax()` |  |
| 539 | 1 | `public double getDomesticCapitalGainsTax()` |  |
| 540 | 1 | `public double getForeignCapitalGainsTax()` |  |
| 541 | 1 | `public double getCapitalTaxAssessed()` |  |
| 542 | 1 | `public double getCapitalTaxWrittenOff()` |  |
| 543 | 1 | `public double getCapitalTaxConsolidated()` |  |
| 544 | 1 | `public long getGainAssessments()` |  |
| 545 | 1 | `public long getDividendAssessments()` |  |
| 546 | 1 | `public double getCapitalTaxOutstanding()` |  |
| 547 | 6 | `public double securedClaimCounterpart()` |  |
| 553 | 6 | `public double[] investmentTaxesToSave()` |  |
| 559 | 11 | `public void restoreInvestmentTaxes(double[] state)` |  |
| 570 | 6 | `public double[] securedTaxesToSave()` |  |
| 576 | 9 | `public void restoreSecuredTaxes(double[] state)` |  |
| 588 | 1 | `public void attachCustody(EstateCustody owner, BondMarket market)` |  |
| 591 | 38 | **type** `private final class Deemed` | One transferred fraction, assessed before pooling; no person/estate history is retained. |
| 594 | 1 | `Deemed(Household from, double count, double cash)` _(in HouseholdBalance.Deemed)_ |  |
| 595 | 24 | `Deemed(Household from, double count, double cash, boolean collectCash)` _(in HouseholdBalance.Deemed)_ |  |
| 619 | 4 | `double stock(Stock st, Household from, double count)` _(in HouseholdBalance.Deemed)_ |  |
| 623 | 5 | `void leave()` _(in HouseholdBalance.Deemed)_ |  |
| 638 | 5 | `private static int[] newOwnerLine()` |  |
| 652 | 3 | `public void setOutsideCensus(ToDoubleFunction<Household> census)` |  |
| 664 | 1 | `public void setRentBills(ToDoubleFunction<Household> bills)` |  |
| 667 | 1 | `public void setParkingBills(ToDoubleFunction<Household> bills)` |  |
| 669 | 4 | `private double parkingBill(Household c)` | RES4: a cell's parking bill per household: never negative, and 0 where the function gives nothing finite. |
| 675 | 1 | `public void setParkingTotals(ToDoubleFunction<Household> totals)` |  |
| 676 | 4 | `private double parkingTotal(Household c)` |  |
| 682 | 1 | `public void setRentTotals(ToDoubleFunction<Household> totals)` |  |
| 683 | 4 | `private double rentTotal(Household c)` |  |
| 694 | 5 | **type** `public record BoardStrike(java.util.Map<String, Double> billed, java.util.Map<String, Double> received, dou...` | RES3: the board the last clearing's boarders owe their hosts, struck once the stock has followed the people, on the census the leases were struck on (REV-RES3b on 19fcb37f0), and billed the rents' own way (REV-RES3b o... |
| 696 | 1 | `double out(Household c)` _(in HouseholdBalance.BoardStrike)_ |  |
| 697 | 1 | `double in(Household c)` _(in HouseholdBalance.BoardStrike)_ |  |
| 701 | 3 | `public void setBoard(java.util.function.Function<HouseholdBalance, BoardStrike> strike, java.util.function.Supplier<BoardStrike...` |  |
| 705 | 1 | `public void setMoneyUnitSource(java.util.function.DoubleSupplier source)` | The student's large finite treasury allowance is money too, and follows the city's unit. |
| 706 | 4 | `private double rentBill(Household c, double pooled)` |  |
| 711 | 3 | **type** `public record HousingResources(double count, double budget, double owners)` | The RENTING households a cell holds in the staged census (HO1: the cell's less its owners), the housing budget of each, and how many households of the cell own their home: the projected owners() x the projected househ... |
| 712 | 1 | `public HousingResources(double count, double budget)` _(in HouseholdBalance.HousingResources)_ |  |
| 715 | 3 | `public double incomingHousingBudget(Household c, double netWage, HouseholdAccounts accounts, double foodPrice)` | An incoming worker starts without the city's existing household debts; all recurring fees and food still have a payer. |
| 718 | 5 | `public double incomingHousingBudget(Household c, double netWage, HouseholdAccounts accounts, double foodPrice, double plannedFa...` |  |
| 724 | 5 | `private static double housingBid(double resources, double committedRent, double factor)` | Saving changes an additional housing bid, while a funded current lease remains committed and cash is the ceiling. |
| 730 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Quotes the staged census against paid source income and recurring fees without moving live stocks. |
| 735 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Current scheduled wages/pensions precede the later cash strike; old row totals describe last month's people. |
| 740 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Live housing reserves the opening card balance's contractual bill at the bank's current price. |
| 745 | 58 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Housing bids read this month's ex-ante saving response before the later household cash strike. |
| 807 | 33 | `Household[] housingCensusCells(FamilyModel families, double[] fresh)` | A derived census quote: route actual saved stocks on a detached ledger, never arrivals' future cash. |

### the doors follow the people (RES3c, 2026-11-25) (lines 841-900)

| line | len | member | says |
|---:|---:|---|---|
| 846 | 3 | **type** `public record HousingRoute(java.util.Map<String, Double> before, java.util.Map<String, java.util.Map<String...` | Who changes cell this month, for the typed market's leases (HousingMarket.carry()): each cell's households coming into the month (before), and the households it sends to each other cell (moved). |
| 851 | 1 | `public HousingRoute housingRoute()` |  |
| 857 | 24 | `private HousingRoute route(double[] fresh, Plan plan)` | The month's moves between cells as the money takes them: the flows' own (ageing on, retiring, a partner's death), then the census's net change routed as SecurityRoute routes a stock with every household weighing one, ... |
| 882 | 3 | `public void setRentShares(ToDoubleFunction<Household> shares)` |  |
| 897 | 3 | `public void setOutsideDependants(ToDoubleFunction<Household> kin)` |  |

### THE PRICE AT THE CLINIC DOOR (2026-09-19) (lines 901-980)

| line | len | member | says |
|---:|---:|---|---|
| 950 | 4 | `public void setCareBills(double[] treatmentBilled, double[] treatmentAtFullService)` | Hands the strike the month's treatment bills, by row: what the households were billed (HouseholdAccounts.getRowCareBilled) and what the same rows would have been billed at full service (getRowCareFull). |
| 960 | 10 | `public double carePaidShare(int row)` | Of a row's people, the share who paid for care at the last strike - people-weighted over its cells, 1 for a row with nobody in it. |
| 972 | 5 | `public double[] carePaidShares()` | The same, for every row at once, in row order. |
| 979 | 1 | `public double getCareSkipped()` | What the city's households skipped of their care bills this month, in money - and ate instead. |

### the student loan's rate (2026-09-21) (lines 981-1019)

| line | len | member | says |
|---:|---:|---|---|
| 991 | 3 | `public void setStudentLoanRate(double annual)` | Sets the annual rate the graduates are charged this month. |
| 1002 | 1 | `public void setCreditRules(CreditRules rules)` | Reads the card's cap and minimum from these rules from now on. |
| 1005 | 1 | `public CreditRules creditRules()` | The rules the card is read by. |
| 1011 | 8 | `private void stampCredit(Household c)` | Stamps the card's cap and minimum on a cell before it settles, restrikes or is quoted, as the student loan's rate is; and what the bank's sales of card loans do to them (LP1): the share it sold of the year's new card ... |

### the bank's account fee (0.7.7) (lines 1020-1107)

| line | len | member | says |
|---:|---:|---|---|
| 1034 | 1 | `public void setAccountFee(double perHousehold)` |  |
| 1035 | 1 | `public double getAccountFee()` |  |
| 1047 | 7 | `public void setCapitalRule(double monthlyGrowth, boolean keepGoingOnly)` | THE BANK'S CAPITAL RULE FOR THE MONTH (0.7.8), from Bank.lendingGrowthLimit() and lendsOnlyToKeepBorrowersGoing(), set by Game at the top of the month before any family borrows: each cell may owe at most what it owes ... |
| 1062 | 3 | `void setCardLenderOpenForHarness(boolean open)` | Harness-only lender input for a native window with no card offers or draws. |
| 1067 | 1 | `public double lossAllowance()` | What the bank sets aside against the families' debt (0.7.8), summed cell by cell - see Household.lossAllowance(). |
| 1070 | 1 | `public double debtInTrouble()` | ...and how much of their debt is in cells that are in trouble. |
| 1072 | 3 | `public void setHousedShares(ToDoubleFunction<Household> shares)` |  |
| 1077 | 4 | `private double accountFeeFor(Household c, double households)` | The fee one household is charged: every positive weighted household pays for its housed share. |
| 1089 | 9 | `public double[] accountFeesByRow(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | What each row's households will be charged in account fees this month, on this census: the figure the household books show on their own line (HouseholdAccounts.setAccountFees()), struck BEFORE the cells settle - the b... |
| 1100 | 1 | `public double totalAccountFees()` | What the households paid the bank in account fees this month: the sum the bank takes. |
| 1103 | 1 | `public double totalLoanFees()` | ...and the loan fees the bank added to what they owe on the credit they drew this month. |
| 1106 | 1 | `public double getStudentLoanRate()` | The annual rate the cells were last told. |

### the month (lines 1108-1203)

| line | len | member | says |
|---:|---:|---|---|
| 1153 | 50 | `public HouseholdBalance()` |  |

### EVERY HOUSEHOLD, OR ONE OF THEM (lines 1204-1448)

| line | len | member | says |
|---:|---:|---|---|
| 1212 | 3 | `public Household cell(FamilyStructure shape, PayTier tier)` | The cell for this shape at this tier: for a retired shape, the tier its people retired from (HS1); for a working shape, the established's (HS2: cell(shape, tier, stage) for either). |
| 1217 | 5 | `public Household cell(FamilyStructure shape, PayTier tier, AdultStage stage)` | A working shape's cell at a tier for one adult stage (HS2), or null where the stage forms no such shape; a retired shape's is its cell(shape, tier) whatever the stage. |
| 1224 | 8 | `public java.util.List<Household> stagesOf(FamilyStructure shape, PayTier tier)` | Every working cell of a shape at a tier, the established's first (HS2): what a screen's one cell of the matrix is the sum of. |
| 1241 | 3 | `public double monthsOfCover(FamilyModel families, HouseholdAccounts accounts, FamilyStructure shape, PayTier tier)` | Months of cover (UX20, docs/queue/UX20.md 7): what a matrix cell's households have put by, per household across stagesOf(), over the month's shortfall its statement shows (HouseholdAccounts.cellStatement()'s left over... |
| 1250 | 5 | `public double monthsOfCover(FamilyModel families, HouseholdAccounts accounts, FamilyStructure shape, PayTier tier, AdultStage s...` | Months of cover for one adult stage's cell of a shape at a tier (cell(shape, tier, stage)), the matrix's band row: that stage's savings over the same statement's shortfall, cellStatement()'s (the stage changes how man... |
| 1257 | 10 | `private static double cover(java.util.List<Household> cells, double left)` | Months of cover of these cells at this left over: their savings a household over the shortfall; NaN with no household, infinite where never short. |
| 1273 | 8 | `public java.util.List<Household> cells(FamilyStructure shape)` | A retired shape's cells, one for each tier its people retired from, in tier order (HS1: there was one cell a shape, cell(shape), until the retired kept their former tier). |
| 1283 | 5 | `public double retiredHouseholds(FamilyStructure shape)` | Households of a retired shape, every former tier together. |
| 1295 | 5 | `public double tierShareOf(Household c)` | A retired cell's share of its shape's households, every former tier together, as the last census left them: a sixth each when the shape is empty, so the shares always add to one. |
| 1302 | 3 | `public UnemployedHousehold unemployed(UnemployedHousehold.Status status)` | The out-of-work cell in this situation. |
| 1307 | 1 | `public StudentHousehold students()` | The students' cell. |
| 1310 | 4 | `public OrphanHousehold orphans(AgeBand band)` | The orphans of a child band, or null for a band that has none. |
| 1316 | 1 | `public PrisonerHousehold prisoners()` | The prisoners' ledger. |
| 1319 | 1 | `public OwnerHousehold owners()` | The owner families' ledger: one two-adult household per company with a family. |
| 1322 | 1 | `public void setOwnerLine(boolean on)` | Switches the owner line on or off (BO1); see ownerLine. |
| 1324 | 1 | `public boolean isOwnerLine()` |  |
| 1327 | 5 | `public int ownerFamilies()` | How many companies have an owner family. |
| 1334 | 1 | `public boolean hasOwnerFamily(int company)` | True when this company (Equity.COMPANIES index) has an owner family. |
| 1337 | 7 | `public java.util.Map<String, Integer> ownerLineForSave()` | The line's state for the save: company key to months at the floor, only the companies with a family, in company order. |
| 1346 | 13 | `public void restoreOwnerLine(java.util.Map<String, Integer> line)` | Restores the line from a save; null or a missing key means no family, an unknown key is skipped. |
| 1376 | 22 | `public void tallyOwnersAtFloor(java.util.function.IntPredicate atFloor, java.util.function.IntPredicate listed)` | A YEAR AT THE FLOOR SENDS A FAMILY BACK (BO1; Jerus, 2026-11-02: "if sector goes broke he just joins the regular pop pool"). |
| 1404 | 5 | `public void ownerCompanyFailed(int company)` | A company whose equity was taken (a failed bank's resolution) has nothing left to own: its family leaves the line at once, for the working population (BO1). |
| 1411 | 1 | `public java.util.List<Household> cells()` | Every cell, in the fixed order. |
| 1413 | 1 | `public int cellCount()` |  |
| 1415 | 3 | `public void forEach(Consumer<Household> action)` |  |
| 1420 | 5 | `public double sum(ToDoubleFunction<Household> figure)` | Adds a figure up across every cell. |
| 1427 | 5 | `public double sumRow(int row, ToDoubleFunction<Household> figure)` | ...or across one row: a tier's cells, or the retired. |
| 1434 | 3 | `public double rowHouseholds(int row)` | Households in the row: the denominator of every per-household row figure. |
| 1439 | 9 | `private double perHousehold(int row, ToDoubleFunction<Household> perCell)` | A row total, per household of the row. |

### THE MONTH (lines 1449-2025)

| line | len | member | says |
|---:|---:|---|---|
| 1482 | 338 | `public void advanceMonth(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] rowDisposable, double rentPerHousehold, ...` | months owed sit on (Bank.householdRate() since 0.7.7; the city's own borrowing rate before it) |
| 1827 | 5 | `private static double[] padRows(double[] rows)` | A seven-row array - the tiers and the retired, from a caller written before the people outside the families had rows - padded with empty rows (or a ten-row one from before the prisons, an eleven-row one from before th... |
| 1834 | 5 | `private static double sumOfRows(double[] rows)` | The sum of a row array, nothing for no array (HL1: what the rows were handed, against what the cells took). |
| 1849 | 12 | **type** `public interface Census extends ToDoubleBiFunction<FamilyStructure, PayTier>` | A census by adult stage (HS2): the working households of a shape at a tier in one stage. |
| 1850 | 1 | `double households(FamilyStructure shape, PayTier tier, AdultStage stage)` _(in HouseholdBalance.Census)_ |  |
| 1853 | 1 | `default double outOfWorkAtTable(FamilyStructure shape)` _(in HouseholdBalance.Census)_ | The share of a cell's grown-ups out of work at its table (HF1): no earners, and the tier row's EI theirs. |
| 1855 | 5 | `default double applyAsDouble(FamilyStructure shape, PayTier tier)` _(in HouseholdBalance.Census)_ |  |
| 1863 | 4 | `static Census byStage(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | A census read by stage: itself when it is one, and otherwise its counts all established. |
| 1869 | 3 | `private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | Who lives in each cell now, in cell order: the month's flows planned and not used up, for a reader before the month (the account fees). |
| 1884 | 33 | `private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] after)` | Who lives in each cell now, in cell order. |
| 1924 | 26 | `private double[] retiredMix(double[] after, double[] fresh)` | The tiers a retired shape with nobody in it yet is split by: every retired household's after the flows, by people; in a city with none (a founding), the working census's grown-ups this month, so the first retirees ret... |
| 1961 | 18 | `private double[] splitIncome(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] fresh, double[] rowTotal)` | A row's take-home, per household of each of its cells. |
| 1990 | 7 | `public void setTableBenefits(double[] rowBenefits)` | The rows' EI at the families' tables (HF1): a tier row's benefit, none on any other row. |
| 1999 | 10 | `private double[] atTableOf(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | Each cell's share of its grown-ups out of work at its table, by the census (HF1); none but in a working cell. |
| 2011 | 14 | `private double[] splitByPeople(double[] fresh, double[] rowTotal)` | A row's fees, per household of each of its cells, by the people in them. |

### THE STOCK BELONGS TO THE PEOPLE, NOT TO THE CELLS (lines 2026-2284)

| line | len | member | says |
|---:|---:|---|---|
| 2070 | 16 | **type** `private interface Stock` | One stock a household carries, for followThePeople() to move. |
| 2071 | 1 | `double get(Household c)` _(in HouseholdBalance.Stock)_ |  |
| 2072 | 1 | `void set(Household c, double perHousehold)` _(in HouseholdBalance.Stock)_ |  |
| 2074 | 1 | `default boolean notAChildsToClaim()` _(in HouseholdBalance.Stock)_ | A stock an orphan never claims from the pool (HS1's review): a debt, a loan or a car - no credit, no licence. |
| 2076 | 1 | `default int securityCompany()` _(in HouseholdBalance.Stock)_ | The share holding whose distribution this basis follows, or -1 for another stock. |
| 2077 | 1 | `default int securityPart()` _(in HouseholdBalance.Stock)_ |  |
| 2078 | 1 | `default boolean lossStock()` _(in HouseholdBalance.Stock)_ |  |
| 2080 | 1 | `default boolean borrowerStatus()` _(in HouseholdBalance.Stock)_ | Borrower status ends with the borrower; an estate settles the debt separately. |
| 2082 | 1 | `default double bankruptPosition(Household c)` _(in HouseholdBalance.Stock)_ | A charged-off household leaves with no card debt or active card status. |
| 2083 | 1 | `default int custodyKind()` _(in HouseholdBalance.Stock)_ |  |
| 2084 | 1 | `default int bondId()` _(in HouseholdBalance.Stock)_ | 1 USD, 2 cars, 3 city paper |
| 2094 | 145 | `private java.util.List<Stock> stocks(int[] named)` | Every stock a household carries, in the order followThePeople() moves them and foldEmptyCells() folds them. |
| 2241 | 10 | `private static Stock savingsStock()` | The savings, stock 0 of stocks() (named so an estate's cash can move it alone). |
| 2268 | 6 | `private void memories(java.util.List<Stock> stocks)` | What a household remembers and takes with it when it changes cell (PH1), carried as its stocks are and never a holding: the year's investment income its food assistance is judged on, and the most it may owe on the ban... |
| 2276 | 8 | **type** `private record Memory(ToDoubleFunction<Household> read, java.util.function.ObjDoubleConsumer<Household> wri...` | One of memories(): whether it is an allowance of debt, which ends with the household, a child never claims and a charged-off household leaves without. |
| 2278 | 1 | `public double get(Household c)` _(in HouseholdBalance.Memory)_ |  |
| 2279 | 1 | `public void set(Household c, double v)` _(in HouseholdBalance.Memory)_ |  |
| 2280 | 1 | `public double bankruptPosition(Household c)` _(in HouseholdBalance.Memory)_ |  |
| 2281 | 1 | `public boolean borrowerStatus()` _(in HouseholdBalance.Memory)_ |  |
| 2282 | 1 | `public boolean notAChildsToClaim()` _(in HouseholdBalance.Memory)_ |  |

### the last sale, carried with its people (PH1) (lines 2285-2555)

| line | len | member | says |
|---:|---:|---|---|
| 2288 | 1 | `private static double[] meal(Household c)` | The figures of a meal, per household of the cell: the people a last sale measured, those who went short at it, and those who would have at full shelves. |
| 2290 | 1 | `private static void meal(Household c, double[] v)` |  |
| 2303 | 5 | `private static void carryMeal(double[] into, Household from, double households, double room)` | Adds the meals of households leaving a cell to `into`, in people: those still there of a household that grew smaller, each at its outcome. |
| 2310 | 3 | `private static void shareOf(double[] meal, double people, double room)` | A meal of `people`, cut to the ones there is room for. |
| 2315 | 5 | `private static void addMeal(Household c, double before, double now, double[] brought)` | Puts the meals brought, in people, with a cell's own: `before` households of it, `now` with the ones who came. |
| 2322 | 18 | `private void poolMeals(double[] fresh, double[] before, SecurityRoute route)` | The meals the pool moves (the reshuffles no flow explains), by the savings' own route: released at the average, claimed by grown-ups, nothing with a newcomer. |
| 2342 | 51 | **type** `private final class SecurityRoute` | One existing row/city routing calculation shared by every component of each security. |
| 2347 | 26 | `SecurityRoute(double[] fresh, double[] before, Stock stock)` _(in HouseholdBalance.SecurityRoute)_ |  |
| 2373 | 19 | `void move(double[] fresh, double[] before)` _(in HouseholdBalance.SecurityRoute)_ |  |
| 2393 | 1 | `private static double[] security(Household h, int c)` |  |
| 2394 | 3 | `private static void security(Household h, int c, double[] v)` |  |
| 2397 | 18 | `private boolean spreadSecurity(int company, double[] amount, int group)` |  |
| 2427 | 3 | `private void followThePeople(double[] fresh, double[] buffer, Plan plan)` | Moves every stock with the people, then sets every cell's count. |
| 2431 | 124 | `private void followThePeople(double[] fresh, double[] buffer, Plan plan, boolean quote)` |  |

### POSITIVE WEIGHTED HOUSEHOLDS OWN THEIR POSITIONS (RES3) (lines 2556-2675)

| line | len | member | says |
|---:|---:|---|---|
| 2584 | 1 | `int foldEmptyCells()` | Clears ownerless positions while preserving every positive weighted owner. |
| 2586 | 33 | `private int foldEmptyCells(java.util.List<Stock> stocks, boolean quote)` |  |
| 2627 | 36 | `private boolean spread(Stock s, double amount, int group)` | One stock's amount onto the cells that are not empty, in one stock group (or the whole city, for -1): pro rata to what each holds of it, or by households when none holds any. |
| 2668 | 4 | `boolean holdsAnything(Household c)` | True when the cell holds any stock at all, including a positive fractional owner. |
| 2674 | 1 | `public int getCellsFolded()` | Ownerless cells whose remaining weighted positions were folded this month. |

### MONEY FOLLOWS PEOPLE (HS1, 2026-11-18) (lines 2676-2843)

| line | len | member | says |
|---:|---:|---|---|
| 2785 | 8 | `public void setFlows(PopulationCohorts cohorts)` | Hands the month's flows to the next census (HS1), from the pyramid's own month: the shares of the adults who retired and of the seniors who aged on, of each band who died, the share of every band the month's net migra... |
| 2795 | 4 | `void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder, double leave, double evictedLeft)` | The same, by hand: for a harness that causes one flow at a time. |
| 2805 | 15 | `void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder, double leave, double evictedLeft...` | ...and with the stages' own (HS2): the share of the established who retire, and of the young who turn 35 and move up to the established cell of their shape and tier. |
| 2821 | 1 | `private static double clampShare(double s)` |  |
| 2824 | 1 | `public double[] flowsToSave()` | The month's flows waiting for the next census, in FLOW_ slot order: for the save. |
| 2827 | 5 | `public void restoreFlows(double[] saved)` | ...and back; null or short (a save from before HS1, or HS2's nine slots) leaves none waiting: the first census back moves money by the pool alone. |
| 2834 | 1 | `public double getFlowHouseholds(int kind)` | Households, by the flow's kind (RETIRING and the rest), that the last census's flows carried out of the cells they left. |
| 2836 | 1 | `public double getFlowSavings(int kind)` | ...and the savings they carried with them. |
| 2838 | 1 | `public double getEstateRepaid()` | The last census's estates: what they repaid the bank, what was written off, and the savings the heirs were handed. |
| 2839 | 1 | `public double getEstateWrittenOff()` |  |
| 2840 | 1 | `public double getEstatePassed()` |  |
| 2842 | 1 | `public double getPoolSavings()` | Savings the census's pool moved between cells at the last census: what no flow explained. |

### the retired's money against the working's (HS1) (lines 2844-3690)

| line | len | member | says |
|---:|---:|---|---|
| 2852 | 1 | `public double getRetiredToWorkingNetWorth()` | Every retired household's net worth, per household, over a working household's. |
| 2854 | 3 | `public double getSeniorsAloneToWorkingNetWorth()` | The seniors living alone, the same way: the cell the study found poorest. |
| 2858 | 3 | `public double getElderCouplesToWorkingNetWorth()` | The elder couples, the same way. |
| 2862 | 15 | `private double netWorthOver(java.util.function.Predicate<Household> which)` |  |
| 2879 | 12 | **type** `private static final class Move` | One flow out of a cell: households out of `from`, into `to` (a cell), or out of the city, or an estate to `tier` - to the heirs' adult stage there first, `heirs` (HS2; -1 for either). |
| 2883 | 3 | `Move(int kind, int from, int to, int tier, double out, double in)` _(in HouseholdBalance.Move)_ |  |
| 2886 | 4 | `Move(int kind, int from, int to, int tier, int heirs, double out, double in)` _(in HouseholdBalance.Move)_ |  |
| 2896 | 5 | **type** `private static final class Plan` | The month's flows, planned off the households coming in: the moves, and every cell's households after them. |
| 2899 | 1 | `Plan(double[] after)` _(in HouseholdBalance.Plan)_ |  |
| 2910 | 85 | `private Plan planFlows(ToDoubleBiFunction<FamilyStructure, PayTier> census, boolean useUp)` | The month's flows as moves between cells, struck off each cell's households coming into the month and the flows setFlows() handed on - used up only for the month itself (useUp), so the account fees struck before it re... |
| 3003 | 11 | `private void dying(Plan plan, int i, double h, double share, PayTier tier)` | The band's dead in one cell: in a couple, one of them, and the household goes whole to the alone cell of its row and tier - the survivor keeps everything; otherwise an estate, their share of the household, to the form... |
| 3022 | 7 | `private static int heirsOf(Household c)` | The adult stage an estate goes to first, in the dead's own tier (HS2): a retiree's to the established, their children's age; an established adult's to the young, theirs; a young adult's to the established, their paren... |
| 3031 | 9 | `private void into(Plan plan, int kind, int i, double households, int grownUps, double[] shares, PayTier tier)` | People going on to the shapes of a band at the tier they left: `households` of cell i, each `grownUps` people, split by the shapes' shares. |
| 3042 | 13 | `private int aloneOf(Household c)` | The alone cell a couple's survivor goes to, in its row and tier: the senior or elder alone, a single adult, or a single parent where there were children. |
| 3062 | 28 | `private double[] shapeShares(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] b0, AgeBand band)` | The shares of a band's people that go to each retired shape holding the band: by the census's own growth in the shape this month, by its grown-ups where nothing grew, by the census where it holds nobody yet, and to th... |
| 3100 | 113 | `private double[] carryTheFlows(Plan plan, java.util.List<Stock> stocks, double[] left, int loanSlot, boolean quote, HomeCarry h...` | Carries the plan's money (see the banner above): every outflow at its cell's average coming in, then every inflow, then the estates. |
| 3220 | 5 | `private void passOn(double[] e, PayTier tier, AdultStage heirs, double[] b, java.util.List<Stock> stocks, double[] left, boolea...` | An estate, in kind, to the working households of the tier by grown-ups - those of the heirs' adult stage first (HS2), then the tier's either - with none, the city's; with none at all (no heir after the flows), out wit... |
| 3227 | 21 | `private boolean heirsTake(double[] e, PayTier tier, AdultStage heirs, double[] b, java.util.List<Stock> stocks)` | passOn()'s heirs: the estate's stocks, in kind, onto the pass's households by grown-ups; false when no pass has one. |
| 3250 | 26 | `private void passToCustody(double[] e, java.util.List<Stock> stocks, boolean quote)` | passOn()'s last resort: with no heir at all the estate goes to the custody owner, in kind. |
| 3278 | 8 | `private boolean hasHeir(PayTier tier, AdultStage heirs, double[] counts)` | Whether a cell inherits in a pass of passOn(): 0 the tier's heirs' stage, 1 the tier's, 2 the city's working households. |
| 3286 | 6 | `private static boolean heirOf(Household c, double households, int pass, PayTier tier, AdultStage heirs)` |  |
| 3307 | 32 | `private double[] carryGraduatesLoans(double[] before)` | The graduates' student loans, handed to the working families before the census moves anything. |
| 3353 | 3 | `private static int poolWeight(Household c, Stock stock)` | What a household of a cell weighs in the pool: its grown-ups, and a cell with none (the orphans) by its people (OH1). |
| 3369 | 137 | `private double moveStock(Stock stock, double[] fresh, double[] before, double[] arrival)` | One stock through the pool: released by the cells that shrank at their own average, claimed by the cells that grew - within the row first, then across the city - and what nobody claimed returned. |
| 3511 | 36 | **type** `private final class HomeTable` | The cells' homes as a table while a month's people move: the kinds anybody owns, in their order, and each cell's positions by the kind's place (null when it has none). |
| 3515 | 17 | `HomeTable()` _(in HouseholdBalance.HomeTable)_ |  |
| 3534 | 4 | `private static int place(java.util.List<Household.HomeKey> kinds, int at, Household.HomeKey k)` _(in HouseholdBalance.HomeTable)_ | The first place from `at` on that is not before the kind. |
| 3540 | 6 | `void put(int cell, int kind, Household.HomePosition p)` _(in HouseholdBalance.HomeTable)_ | A cell's position of a kind is this one now (nothing, when it is empty), in the cell too. |
| 3549 | 4 | **type** `private static final class HomeCarry` | Where the flows' moves left the cells that anybody arrived in, for their homes to follow: the households that stayed, and those there are now (0: nobody arrived). |
| 3551 | 1 | `HomeCarry(int n)` _(in HouseholdBalance.HomeCarry)_ |  |
| 3568 | 112 | `private void moveHomes(Plan plan, HomeCarry carried, double[] fresh, double[] before, boolean quote)` | The homes follow the people (HO1), a kind at a time and its loans contract by contract with it: first the flows' moves, as carryTheFlows() moves a stock (a kind the cell holds or the arrivals bring, at the cell's aver... |
| 3682 | 4 | `private void restateHomes()` | Every cell's sums struck from its loans (HomePosition.restate()): after anything that moved them, or a month of their contracts. |
| 3689 | 1 | `public double getSharesTakenAway(int company)` |  |

### THE CARS (2026-09-16) (lines 3691-3769)

### AND THEY BORROW FOR IT (2026-09-17) (lines 3770-3854)

### THE SECOND-HAND MARKET (2026-09-17) (lines 3855-4057)

| line | len | member | says |
|---:|---:|---|---|
| 3929 | 1 | `public double getCarsTakenAway()` |  |
| 3932 | 1 | `public double totalCars()` | Every car in the city. |
| 3945 | 7 | `public double[] commuteWorkersByRow()` | The working cells' commuters by row: households times grown-ups. |
| 3954 | 9 | `public double[] commuteCarsByRow()` | ...and the cars they hold by row, at most one per grown-up: households times the lesser of the two. |
| 3965 | 6 | `public double captiveShare()` | The share of those commuters with no car of their own; 1 with no commuters. |
| 3973 | 4 | `public double carsPerHousehold()` | Cars per household, 0 to 1 - what the road reads. |
| 3988 | 12 | `public double wearOutCars()` | Fifteen years on, every car in the city is scrapped. |
| 4011 | 18 | `public double creditScrappedCars(double total)` | What the Scrap Yards paid for the steel in the cars scrapped this month (0.7.123, batch I4; OldMetal): into savings, each cell its share by the cars it scrapped at the month's top (wearOutCars()) - by households where... |
| 4051 | 6 | `public double carsWanted(double price, double ceiling)` | What the households would buy this month at this price, before the market says how many there are. |

### WHOLE CARS, AND WHY THE FLOOR IS LOAD-BEARING (2026-09-16) (lines 4058-4248)

| line | len | member | says |
|---:|---:|---|---|
| 4090 | 49 | `private double wantOf(int i, double price, double ceiling)` | What one cell would buy this month, in whole cars. |
| 4153 | 3 | `public double takeCars(double units, double price, double ceiling)` | Hands out the cars the market actually had, pro rata over who wanted them, and takes the money out of savings. |
| 4186 | 62 | `public double takeCars(double units, double price, double wantPrice, double ceiling)` | Hands out the cars a draw sized at one price brought in at another: each household's want read at {@code wantPrice}, the price the draw was sized at, and its bill at {@code price}, what the draw cost. |

### the second-hand market (lines 4249-4313)

| line | len | member | says |
|---:|---:|---|---|
| 4300 | 13 | `private double offerOf(int i, double floorPrice)` | What one cell would put up for sale this month, in whole cars. |

### GROCERIES AT A PRICE, AND FOOD ASSISTANCE (0.7.43) (lines 4314-4503)

| line | len | member | says |
|---:|---:|---|---|
| 4378 | 1 | `public void setSatiationPrice(double price)` |  |
| 4379 | 1 | `public double getSatiationPrice()` |  |
| 4381 | 3 | `public void setFoodAssistance(double share)` |  |
| 4384 | 1 | `public double getFoodAssistance()` |  |
| 4387 | 1 | `public double getFoodAssistancePaid()` | What the treasury paid toward the groceries at the last sale: every voucher, up to the baskets got at the price charged. |
| 4390 | 1 | `public double getFedByAssistance()` | ...and the baskets that bought, at the price charged. |
| 4397 | 8 | `public double groceryDemandOf(Household c, double price)` | What one of these households would buy at this price, in baskets: the curve in the banner. |
| 4407 | 5 | `public double groceriesWanted(double price)` | What the city's households would buy at this price, in baskets: every cell's demand times its households. |
| 4414 | 5 | `public double groceriesNeeded()` | The baskets the city's households need, one a head: what the demand is a share of. |
| 4435 | 18 | `public void allocateGroceries(double sold, double pAlloc, double pCharged)` | Hands out the baskets the shops sold, and pays the vouchers on them. |
| 4460 | 3 | `public double foodAssistanceFor(Household c, double price)` | The voucher one of these households holds at this shelf price: the dial's share of its baskets at the price, when they would take more than FOOD_ASSISTANCE_MEANS_SHARE of what it has after its fixed bills and its inve... |
| 4465 | 8 | `double foodAssistanceFor(Household c, double price, double share)` | ...at a dial of the caller's: the Policy tab's preview (PolicyPreview.foodAssistanceAt()). |
| 4481 | 8 | `public double foodAssistanceAt(double share, double price)` | What the vouchers would have paid at the last sale at another dial: each eligible household's voucher at that share, up to the baskets it got at the price - the same rule allocateGroceries() pays by, against the baske... |
| 4491 | 5 | `public double householdsEligibleForFoodAssistance(double price)` | Households whose baskets would take more than FOOD_ASSISTANCE_MEANS_SHARE of their means at this price: who a voucher would go to. |
| 4498 | 5 | `public double[] foodAssistanceByRow()` | What the treasury paid toward each row's groceries at the last sale, row by row: the cells that were paid, summed. |

### who goes without, read for the screens (0.7.45) (lines 4504-4548)

| line | len | member | says |
|---:|---:|---|---|
| 4510 | 7 | **type** `public record GroceryRow(int row, double need, double asked, double got, double households, double eligible...` | The baskets one row of households needed at the last sale, asked for at the price, and got; its households, those a voucher would go to at a price, and those a voucher was paid to. |
| 4513 | 1 | `public double gotShare()` _(in HouseholdBalance.GroceryRow)_ | Baskets got per basket needed: 1 is fed. |
| 4515 | 1 | `public double askedShare()` _(in HouseholdBalance.GroceryRow)_ | Baskets asked for at the price per basket needed: under 1 is priced out. |
| 4519 | 17 | `public GroceryRow[] groceriesByRow(double price)` | Every row's groceries at the last sale, with who a voucher would go to at this price (ROWS order). |
| 4538 | 5 | `public double getHouseholdsAssisted()` | The households a voucher was paid to at the last sale. |
| 4545 | 3 | `public double foodAssistanceBasketsAt(double share, double price)` | The baskets the vouchers would have paid for at the last sale at another dial: foodAssistanceAt() at the price, in baskets. |

### THE LUXURY COUNTER (2026-09-17) (lines 4549-4649)

| line | len | member | says |
|---:|---:|---|---|
| 4576 | 4 | `public double luxuriesWanted(double price)` | What the city's households would buy at this price, in whole pieces. |
| 4582 | 5 | `private double luxuryBudget()` | What the city's households would put over a counter, in money. |
| 4598 | 7 | `private double luxuryBudgetOf(Household c)` | What one cell would buy, in whole pieces. |
| 4619 | 30 | `public double takeLuxuries(double units, double price)` | Hands out the pieces the shops actually had, pro rata over who wanted them, and takes the money out of savings. |

### THE TABLE (2026-09-18) (lines 4650-4950)

| line | len | member | says |
|---:|---:|---|---|
| 4668 | 16 | `public double mealsWanted(double price)` | What the city's households would eat out at this price, in whole meals. |
| 4686 | 5 | `private double mealBudget()` | What the city's households would put on a table, in money. |
| 4705 | 7 | `private double mealBudgetOf(Household c)` | What one cell would spend eating out. |
| 4724 | 28 | `public double takeMeals(double meals, double price)` | Hands out the meals the kitchens actually served, pro rata over who wanted them, takes the money out of savings and REMEMBERS THE MEALS. |
| 4760 | 4 | `public void clearMealsBought()` | The month starts with no meals bought (FW6, 2026-10-25). |
| 4766 | 1 | `public double getMealsEaten()` | Meals the city ate out in the month the hunger measure just read. |
| 4769 | 1 | `public double getMealsBought()` | Meals the households ate out this month. |
| 4772 | 1 | `public double getMealSpend()` | ...and what they paid for them. |
| 4777 | 4 | `public void clearLuxuriesBought()` | ...and none of the pieces (FW6, 2026-10-25): see clearMealsBought(), and the counter's shop(). |
| 4783 | 1 | `public double getLuxuriesBought()` | Pieces the households took this month. |
| 4786 | 1 | `public double getLuxurySpend()` | ...and what they paid for them. |
| 4789 | 1 | `public double getLuxuryWant()` | What every household in the city would like to put over a counter this month. |
| 4792 | 5 | `public double carsOffered(double floorPrice)` | What the city's households would put up for sale at this floor. |
| 4820 | 72 | `public double clearUsedCars(double newPrice, double ceiling)` | Clears the month's second-hand market: strikes a price, moves the cars that find a buyer, and pays the households that sold them. |
| 4897 | 1 | `public double getUsedCarsOffered()` | Cars put up for sale this month, whether or not anybody took them. |
| 4900 | 1 | `public double getUsedCarsTraded()` | ...and the ones that found a buyer. |
| 4903 | 1 | `public double getUsedCarPrice()` | What they went for. |
| 4916 | 3 | `public double getUsedCarShare()` | ...as a share of what a NEW one cost the month it was struck, which is the only honest denominator and is between USED_CAR_FLOOR and USED_CAR_CEILING by construction. |
| 4921 | 1 | `public double getUsedCarSpend()` | What the buyers paid, all in. |
| 4927 | 1 | `public double getUsedCarsFinanced()` | ...and what of that a lender advanced, which the bank has to be told about in the same month. |
| 4930 | 1 | `public double getUsedCarLoanFees()` | ...and the bank's fee on that, added to what the buyers owe (0.7.7). |
| 4937 | 1 | `public double getCarsBought()` | Cars the households actually took this month. |
| 4944 | 1 | `public double getCarsFinanced()` | ...and what of that a lender advanced, which the bank has to be told about in the same month or the money audit sees a pool fall for no reason. |
| 4947 | 1 | `public double getCarLoanFees()` | ...and the bank's fee on it, added to what the buyers owe rather than paid (0.7.7). |

### THE MARKET (lines 4951-5019)

| line | len | member | says |
|---:|---:|---|---|
| 4964 | 6 | `public void setMarket(Exchange exchange, Equity register, Bank bank)` |  |
| 4976 | 15 | `private void rebuildLiquidity()` | The waterfall's two sales, in one object: the city's paper to the bank's desk first (0.7.1), then shares on the exchange. |
| 4998 | 1 | `Household[] cellsForMarket()` | The cells, for the exchange and the bond market to post their orders from (0.7.12 round 2: each household type is its own participant). |
| 5001 | 5 | `public void splitShares(int company, double k)` | A split or consolidation: every household's count of the company by the factor. |
| 5008 | 4 | `public double marketValueOfShares()` | What the households' shares are worth at the exchange's price - the last trade on each book, or fair value before one. |
| 5014 | 5 | `public double totalSold()` | What the households raised this month selling shares to cover the shop. |

### THE WORLD'S PAPER (lines 5020-5037)

### THE ROUNDING FLOOR, AND WHY IT IS SEEDED (2026-09-16) (lines 5038-5236)

| line | len | member | says |
|---:|---:|---|---|
| 5074 | 3 | `public void seedConstants(double unit)` | Re-seeds the floor at a given unit. |
| 5094 | 1 | `boolean owes(Household c)` | WHETHER A CELL OWES ANYTHING, READ AT THE SAME FLOOR (0.7.12 round 6). |
| 5097 | 6 | `public double debtFreeShare(Household c)` | Share whose cash may buy investments: cards/exclusion belong to their holders, not every neighbour (HC1). |
| 5107 | 3 | `public void setExchangeRate(double localPerUsd)` |  |
| 5111 | 1 | `public double getExchangeRate()` |  |
| 5117 | 1 | `static double foreignCouponUsd(double dollars, double worldRate)` | The existing foreign coupon is paid home; the USD principal stays abroad. |
| 5131 | 71 | `public void investAbroad(double depositRate, double worldRate, double rate)` | Every household decides where to keep its idle money: what is past the cushion goes abroad towards the target share, a little a month; what is abroad comes home when the target falls. |
| 5204 | 5 | `public double totalAbroadUsd()` | Dollars every household holds abroad. |
| 5211 | 1 | `public double totalAbroadValue()` | ...worth this much at home, at the month's rate. |
| 5214 | 5 | `public double getSentAbroad()` | Sent abroad this month, all households, local money. |
| 5221 | 5 | `public double getBroughtHome()` | Brought home this month - to keep to the target or to eat - all households, local money. |
| 5228 | 5 | `public double getForeignInterest()` | What the world paid the households this month, rolled abroad. |
| 5235 | 1 | `public double getAbroadTakenAway()` | Dollars that left with the households that left this month. |

### THE CITY'S PAPER, AT HOME (0.7.1) (lines 5237-5489)

| line | len | member | says |
|---:|---:|---|---|
| 5290 | 4 | **type** `public interface PaperDesk` | Where the households' paper is sold, for what, and what it does to the paper on the other side. |
| 5292 | 1 | `void buy(double face, double cash, double heldBefore)` _(in HouseholdBalance.PaperDesk)_ | The desk buys face / heldBefore of the opening household book for this much cash. |
| 5298 | 1 | `PaperDesk paperDesk()` | The desk as set, for a harness that watches what it buys (BondPremiumCheck section 3). |
| 5300 | 4 | `public void setPaperDesk(PaperDesk desk)` |  |
| 5315 | 3 | `public void setPaperRatio(double ratio)` |  |
| 5319 | 1 | `public double getPaperRatio()` |  |
| 5332 | 3 | `public void setSpendFactor(double factor)` |  |
| 5337 | 1 | `public double getSpendFactor()` | The factor the last plan was struck at. |
| 5340 | 1 | `public double totalPaper()` | Every cell's paper, at face - DebtManager.householdPrincipal() from the other side. |
| 5343 | 1 | `public double marketValueOfPaper()` | ...at this month's market value. |
| 5346 | 5 | `public double totalPaperSold()` | Sold to the desk this month, all households, in cash. |
| 5353 | 5 | `public double totalPaperIncome()` | Coupons and principal the city paid the households on their paper this month. |
| 5359 | 3 | `private boolean mayBuyPaper(Household c)` |  |
| 5363 | 3 | `private double spareFor(Household c)` |  |
| 5368 | 5 | `public double spareForPaper()` | What every eligible household could put into paper: savings past the cushion, in total. |
| 5380 | 17 | `public double buyAtIssue(double cash, double facePerCash)` | The households buy at issue: this much cash in total, from each eligible cell pro rata to what is past its cushion, for this much face per dollar. |
| 5399 | 3 | `private double paperWeight(Household c, double total)` | Pro rata to the paper held: what a dollar of face in the households' book is spread as, cell by cell. |
| 5404 | 13 | `public void creditPaperCoupon(double total)` | A coupon on the households' share, into savings and the month's investment income, pro rata to the paper. |
| 5419 | 13 | `public void creditPaperPrincipal(double face)` | Principal on their share, into savings with the paper down by the same, pro rata. |
| 5440 | 10 | `public void creditPaperBuyback(double face, double price)` | A bond bought back: this much of their face off the paper, this much of the price into savings, pro rata. |
| 5452 | 10 | `private double sellPaperToDesk(Household c, double needPer)` | One cell sells to the desk for up to needPer a household. |
| 5472 | 17 | `public double sellPaperForSpread(double bookYield, double depositRate)` | THE SPREAD HAS GONE: when the households' paper yields no more than the bank pays savers, the target for it is nothing, and they sell a little a month - HOME_SPEED of it, the pace the dollars abroad come home at - int... |

### THE BUSINESSES' BONDS, AT HOME (0.7.12) (lines 5490-5755)

| line | len | member | says |
|---:|---:|---|---|
| 5507 | 4 | `public void setBondMarket(BondMarket market)` |  |
| 5520 | 3 | `public void setBondRatio(double ratio)` |  |
| 5524 | 1 | `public double getBondRatio()` |  |
| 5528 | 1 | `public double getBondsTakenAway()` |  |
| 5531 | 1 | `public double totalBonds()` | Every cell's bonds, at face: the households' face in every bond. |
| 5534 | 1 | `public double marketValueOfBonds()` | ...at this month's value. |
| 5537 | 5 | `public double totalBondsSold()` | Sold this month, in cash, and the coupons and principal received. |
| 5543 | 5 | `public double totalBondIncome()` |  |
| 5550 | 1 | `public double getBonds(int row)` | One row's bonds, per household of the row. |
| 5553 | 5 | `public double bondFaceHeld(int id)` | Every cell's face in one bond, together. |
| 5560 | 7 | `public Household cellByKey(String key)` | The cell with this key, or null - from an index built once, because the markets ask on every fill. |
| 5570 | 1 | `public double bondSpare()` | What every eligible household could put into bonds: savings past the cushion - the city's paper's rule. |
| 5573 | 1 | `public double bondSpare(Household c)` | ...one cell's, every household of it: nothing for a cell that may not buy (the city's paper's eligibility). |
| 5582 | 19 | `public double payForBonds(int id, double cash, double face)` | A new issue's households' part, at issue: this much cash out of every eligible cell's savings past its cushion, pro rata, for this much face of the bond, which each cell holds in the same proportion. |
| 5613 | 30 | `public double creditBondCoupons(java.util.Map<String, Double> dueByCell)` | THE MONTH'S COUPONS, to the cells that held the bonds at the record date (BondMarket.strikeCoupons()): into savings and the month's investment income. |
| 5645 | 13 | `public double creditBondPrincipal(int id)` | One bond's principal at maturity: every cell paid its own face of it, into savings, and the bond gone from it. |
| 5665 | 14 | `public void writeDownBonds(java.util.Collection<Integer> ids, double keep)` | A default on one issuer's bonds together: every cell's face of each down to this share, and its total recounted once - a slice writes an issuer's bonds down every month it is past the curve's floor, and a recount per ... |
| 5681 | 12 | `public double writeDownBonds(int id, double keep)` | A default on one bond: every cell's face of it down to this share. |
| 5697 | 10 | `public java.util.Map<String, java.util.Map<String, Double>> bondsByCellToSave()` | Every cell's bonds, per household, by the cell's key and the bond's id: the save's (0.7.12 round 2). |
| 5713 | 16 | `public void restoreBondsByCell(java.util.Map<String, java.util.Map<String, Double>> saved)` | ...back, by name: a cell this build does not have is dropped, as the cell arrays' rule is, and a bond id that does not parse is skipped. |
| 5740 | 15 | `public void claimPooledBonds(java.util.Map<Integer, Double> poolById)` | A SAVE FROM ROUND 1 held the households' bonds as one pool, each cell with a claim on it at face (Household.bonds): the pool is handed to the cells by those claims - every bond's households' face split across the cell... |

### the people outside the families (lines 5756-5830)

| line | len | member | says |
|---:|---:|---|---|
| 5759 | 1 | `public double getEvicted()` | Out-of-work households that lost their home this month. |
| 5762 | 1 | `public double totalStudentBorrowed()` | Student loans drawn this month, all students - the treasury's money out. |
| 5765 | 1 | `public double totalStudentRepaid()` | ...and repaid by graduates, the treasury's money back: principal, which is what the journal's line carries. |
| 5768 | 1 | `public double totalStudentInterest()` | ...and the interest the graduates paid on top of it this month: the treasury's revenue. |
| 5771 | 3 | `public double studentInterestAt(double annualRate)` | What a month's interest would come to at an annual rate, on the balances that are charged it - for a screen previewing a rate. |
| 5776 | 1 | `public double totalStudentDebt()` | What every household owes the treasury in student loans. |
| 5779 | 3 | `public double totalGraduateDebt()` | ...and the part of it that is in repayment: the graduates' balances, which the rate is charged on. |
| 5784 | 1 | `public double getStudentDebtTakenAway()` | Student loans that left the city with graduates who left. |
| 5805 | 1 | `public void setGraduates(double people)` | THE GRADUATES LEAVE THE STUDENT BODY WITH THEIR LOANS. |
| 5808 | 1 | `public double getLastGraduated()` | Students who left the student body with what they carried, at the last month's census. |
| 5811 | 1 | `public double getGraduating()` | The students who finished and wait for the next census to carry their loans (setGraduates()). |
| 5822 | 1 | `public double[] graduatesToSave()` | ...AND BOTH ACROSS A SAVE (0.7.63). |
| 5825 | 5 | `public void restoreGraduates(double[] saved)` | ...and back; null, a save from before 0.7.63, leaves both at nothing, as every load until then did. |

### what the bank is owed (lines 5831-6096)

| line | len | member | says |
|---:|---:|---|---|
| 5834 | 1 | `public double getWrittenOff()` | Written off this month, which is the bank's loss. |
| 5837 | 1 | `public double getSeizedAtBankruptcy()` | What the month's bankrupt households' savings repaid the bank with, before the rest was written off (HL1): already in totalRepaid(). |
| 5840 | 1 | `public double getTakenAway()` | Savings that left the city with the households that left. |
| 5843 | 1 | `public double getArrivedWith()` | What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. |
| 5846 | 1 | `public double getUnfunded()` | Bills the sellers booked in full and the households could not fund, this month, summed over the households (HL1: an open fault, named for HL2). |
| 5849 | 1 | `public double getUnsettledIncome()` | Income the month's rows were handed with no positive recipient weight (HL1 reconciliation). |
| 5852 | 1 | `public double getUnsettledFees()` | Fees the month's rows were billed that no settled cell was charged (HL1: an open fault, named for HL2). |
| 5855 | 1 | `public double getUnsettledShopping()` | Shopping the month's rows were billed for that no settled cell paid (HL1: an open fault, named for HL2). |
| 5858 | 1 | `public double getUnsettledRent()` | Rent booked without a positive household recipient (HL1 reconciliation). |
| 5861 | 1 | `public double getLastParkingBilled()` | RES4: the parking the month's settled cells were billed: Real Estate's bays let plus the common accounts' receipts. |
| 5864 | 1 | `public void restoreParkingBilled(double saved)` | RES4: the month's parking bill put back from a save (REV-RES4); a save without it reads 0, as does a figure that is not finite or is negative. |
| 5867 | 1 | `public double getCensusStranded()` | Savings the census left in a pool nobody is handed (HL1: an open fault, named for HL2). |
| 5870 | 1 | `public double getCensusCreated()` | Savings the census made, a growing cell with no grown-ups keeping its per-household savings on more households (HL1: an open fault, named for HL2). |
| 5873 | 1 | `public double getBankrupt(int row)` | Households discharged this month, and the share of them leaving the city. |
| 5874 | 1 | `public double getLeavingCity()` |  |
| 5877 | 3 | **type** `public record BankruptcyDepartures(double[] ages, double[] stages)` | The actual source families, rather than a city-wide average household size. |
| 5878 | 1 | `public double people()` _(in HouseholdBalance.BankruptcyDepartures)_ |  |
| 5882 | 28 | `public BankruptcyDepartures prepareBankruptcyDepartures(PopulationCohorts cohorts)` | Bound one source-preserving departure plan to the people still alive this month. |
| 5912 | 9 | `public BankruptcyDepartures limitBankruptcyDepartures(BankruptcyDepartures plan, double admitted)` | Migration may cap total departures; apply that same cap to every source and its cash. |
| 5923 | 1 | `public boolean isLockedOut(int row)` | True when any cell of the row the bank has stopped lending to is still locked out. |
| 5926 | 7 | `public int getLockout(int row)` | Legacy row indicator: a shut-out share exists; the actual position is Household.shutOut(). |
| 5935 | 1 | `public double bookOwed()` | Everything the households owe the bank. |
| 5938 | 8 | `public double homeMortgageBalance(boolean insured)` | What the households owe on their home mortgages (HO1) of one kind, insured or not: every cell's position balance times its households, over the kinds whose HomeKey says so (a lost home's debt has no insurer). |
| 5948 | 8 | `public double lostHomeBalance()` | ...the part of the uninsured owed on homes that are gone: a debt no property secures, whatever the loan was (HomeKey.lost). |
| 5958 | 8 | `public double homeLoanBalance(boolean insured)` | What the households owe on the loans of one contract kind (LP1), the HomeKey's insured flag, lost homes' debts included: a loan stays on its contract's side when its home is destroyed, as the packages sold on it do. |
| 5972 | 19 | `public double heldLostBalance(boolean insured, double[] soldShares)` | What the bank holds of what is owed on lost homes of one contract kind (LP1): each lost position's balance less what the packages own of its loans on each contract (its dollars first lent there times what one owes tim... |
| 5998 | 18 | `public double[] lentByContract(boolean insured)` | The city's dollars first lent on each live contract of one kind (LP1), indexed from homeContracts().first(insured): every cell's positions of the kind (the HomeKey's insured flag, the contract's own kind) times the ce... |
| 6024 | 21 | `void censusOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | The census alone (HS1): the month's flows used up, the pool, the fold - no month settled and nobody arriving with a buffer, so a harness reads what the people carried to the cent (HouseholdFlowCheck). |
| 6062 | 34 | `public void planOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] rowDisposable, double rentPerHousehold, doub...` | The plan alone, without settling a month. |

### reading (lines 6097-6240)

| line | len | member | says |
|---:|---:|---|---|
| 6100 | 1 | `public double getSpendingCapacity()` | What the shops can sell next month, in money. |
| 6103 | 1 | `public double getWantedSpend()` | What they would spend if money were no object - the demand behind the cap. |
| 6106 | 1 | `public double getSubsistence(int row)` | One basket a head, per household of the row: what going short is measured against. |
| 6119 | 12 | `public double[] plannedShare()` | The share of each row's groceries, for splitting what retail actually sold back across the rows. |
| 6140 | 10 | `private void countHunger()` | The hungry, on the census the month settles (PH1): each cell's people at the last sale as they lived it, whichever cell they bought from, out of the people it measured. |
| 6156 | 1 | `public boolean isHungerMeasured()` | Whether the last sale measured anybody who is here: without one the hunger has no reading (a city's first month, or a city of newcomers alone), and no screen may say that everybody eats. |
| 6159 | 1 | `public double getMeasuredPeople()` | The people here the last sale measured: what the hunger is a share of. |
| 6162 | 5 | `public double getUnmeasuredPeople()` | The people here it did not, who buy their own food: who came since. |
| 6174 | 3 | `public double getHungerRate()` | Share of the people the last sale measured who went short of food, 0-1. |
| 6178 | 1 | `public double getHungryPeople()` |  |
| 6186 | 3 | `public double getHungerPricedOut()` | Of getHungerRate(), the share of the city short of a basket that could not afford one at the price - the money half, at full shelves - and the share the shelves left short (0.7.45): the two add to the rate. |
| 6191 | 1 | `public double getHungerShortOfStock()` | ...and the rest of it: the shelves ran short. |
| 6202 | 1 | `public double getHungryAtFullShelves()` | Of getHungryPeople(), the ones who would have gone hungry even with the shelves full: the baskets they asked for at the price (0.7.43; their own plan until then), every one handed over, came up short of a basket - the... |
| 6214 | 1 | `public double getDeliveredShare()` | The share of what households asked for at the price (0.7.43; what they planned to buy until then) that the shops could hand over - and therefore which of the two hungers is biting. |
| 6227 | 13 | `public void creditDepositInterest(double total)` | Interest the bank paid on what these households have saved. |

### THEFT (2026-09-11) (lines 6241-6319)

| line | len | member | says |
|---:|---:|---|---|
| 6260 | 16 | `public double takeFromSavings(double total)` | Takes up to `total` from the households' savings, each cell in proportion to what it has saved. |
| 6290 | 8 | `public double creditableWeight(double[] weight)` | Of a weight per cell, in the cells' order, the part creditByWeight would pay: the cells with households in them (HS2, 2026-11-19). |
| 6305 | 11 | `public double creditByWeight(double total, double[] weight)` | Credits `total` to the cells in proportion to a weight per cell, in the cells' order - what the offenders' households took home. |
| 6318 | 1 | `public double getDepositInterest()` | What the bank paid the city's savers this month. |

### THE OFFER (lines 6320-6676)

| line | len | member | says |
|---:|---:|---|---|
| 6365 | 3 | `public static double cushion(Household c)` | The cushion itself, per household: SHARE_CUSHION_MONTHS of the larger of its take-home and its month's outgoings (Household.everyday: its recurring bills, then the basket and what income adds to it, the wealth term ap... |
| 6381 | 3 | `public static double spendingCushion(Household c)` | The cushion a household's spending leaves in the bank, per household: SHARE_CUSHION_MONTHS of its take-home, the rule cushion() had before ASH4, unchanged. |
| 6401 | 24 | `public double subscribe(int company, double offered, double price)` | Puts an offering to every household, and takes up what they will buy. |
| 6431 | 5 | `public double offeringMeans()` | What the households would put into an offering today, in all (REV-FC2b): subscribe()'s own weighing, cell by cell, of a share (SHARE_OF_EXCESS) of what a cell that may buy shares holds past SHARE_CUSHION_MONTHS of its... |
| 6438 | 9 | `private double offeringWant(Household c)` | One cell's want for an offering, as subscribe() weighs it: nothing for a cell that may not, or will not, buy. |
| 6470 | 3 | `public boolean grantFounders(int company, double shares)` | Hands out a company's founding shares to the people who founded it. |
| 6474 | 20 | `public boolean grantFounders(int company, double shares, double price)` |  |
| 6500 | 19 | `public double creditDividend(int company, double perShare)` | Pays every household its dividend, straight into its savings. |
| 6531 | 13 | `public double creditLendingFee(int company, double perShare)` | Pays every household the lending fee on the shares of one company it lends, per share it holds, straight into its savings (EM2): the world pays it for the shares it sold short, which the cells lend pro rata to what ea... |
| 6555 | 16 | `public double surrenderShares(int company)` | EVERY CELL GIVES UP ITS SHARES OF ONE COMPANY, for nothing: a failed bank's resolution (0.7.14; Equity.takeAllForCity() - the old owners are wiped out, CDIC). |
| 6573 | 5 | `public double sharesHeld(int company)` | Shares of this company the city's households hold between them. |
| 6580 | 5 | `public double totalDividends()` | What the households were paid in dividends this month. |
| 6588 | 1 | `public double getSavings(int row)` | ---- the row, per household of it: what the screens and the fixtures read ---- |
| 6591 | 1 | `public double getHouseholds(int row)` | Households this row was struck for - the multiplier on every per-row figure. |
| 6592 | 1 | `public double getDebt(int row)` |  |
| 6593 | 1 | `public double getAfterFixed(int row)` |  |
| 6595 | 1 | `public double getDisposable(int row)` | What one household of the row had to spend this month, from its own ledger (0.7.27: Policy's pension lines foot on it). |
| 6597 | 1 | `public double getFixedCosts(int row)` | ...and its rent, fees and interest: what came off that before the shop - the ledger's own, so the three foot. |
| 6598 | 1 | `public double getInterest(int row)` |  |
| 6614 | 14 | `public double disposableWithRowMoved(int row, double rowChange)` | What one household of a row would have had to spend with the row's income moved by `rowChange` (0.7.36, the Policy spec's M11): the move split across the row's cells by advanceMonth()'s own rule - splitIncome(), by ea... |
| 6628 | 1 | `public double getDrawn(int row)` |  |
| 6631 | 1 | `public double getUnfunded(int row)` | What this row wanted, could not fund, and did not get. |
| 6634 | 4 | `public boolean isCutOff(int row)` | True when the bank has stopped lending to any cell of this row - ceiling or lockout. |
| 6638 | 1 | `public double getBorrowed(int row)` |  |
| 6639 | 1 | `public double getRepaid(int row)` |  |
| 6640 | 1 | `public double getBanked(int row)` |  |
| 6641 | 1 | `public double getWant(int row)` |  |
| 6642 | 1 | `public double getPlanned(int row)` |  |
| 6643 | 1 | `public double getRate(int row)` |  |
| 6646 | 4 | `public boolean isGoingShort(int row)` | True when this row is buying less food than it wants. |
| 6652 | 1 | `public double totalSavings()` | City totals, for the headline lines on the screen. |
| 6653 | 1 | `public double totalDebt()` |  |
| 6654 | 1 | `public double totalInterest()` |  |
| 6663 | 4 | `public double averageRate()` | What the families' credit lines cost them this month on average: each cell's rate weighted by what it owes - the bank's household rate plus RISK_SLOPE for every month of income owed, capped at MAX_RATE (Household.sett... |
| 6669 | 1 | `public double totalBorrowed()` | New lending to families this month - the bank's money out the door. |
| 6672 | 1 | `public double totalRepaid()` | ...and what came back: the cells' repayments and the estates' (HS1, the dead's debt settled from their savings). |
| 6675 | 1 | `public double totalNetWorth()` | What every household in the city has, less what it owes. |

### saving (lines 6677-7306)

| line | len | member | says |
|---:|---:|---|---|
| 6697 | 44 | `public double[] toSaveArray()` | The row array an older build reads: ROWS*8+5 since 0.7.27 (ROWS*8+3 before), per household of the row. |
| 6842 | 3 | `public double totalEmergencyBills()` | The name of every cell, in the order toCellSaveArray() writes them. |
| 6846 | 1 | `public DebtStatistics.Snapshot debtStatistics()` |  |
| 6852 | 1 | `public void setCarAssetPrice(java.util.function.DoubleSupplier price)` | The city's current used-car mark, injected like its rent/census readers. |
| 6855 | 1 | `public void setAssetExchangeRate(java.util.function.DoubleSupplier rate)` | Closing exchange rate for valuing assets, distinct from the settlement's opening rate. |
| 6858 | 3 | `public double assets(Household c)` | The assets this model has: financial holdings and cars; owner homes arrive with HO1. |
| 6863 | 8 | `public double financialAssets(Household c)` | A cell's financial assets at this month's marks, per household (HC2). |
| 6872 | 5 | `public String[] cellKeys()` |  |
| 6879 | 47 | `public double[] toCellSaveArray()` | CELL_SLOTS per cell, in cellKeys() order, then the three city figures. |
| 6938 | 176 | `public boolean restoreCells(String[] keys, double[] saved, String[] savedCompanies)` | Puts the cells back, by name. |
| 7116 | 1 | `public double hungerMeasuredToSave()` | The measured people to a save (REV-MKR2, 2026-11-30): beside the two arrays, whose slot for the people stays everybody here. |
| 7119 | 3 | `public void restoreHungerMeasured(Double saved)` | ...and back, after the cells: null on a save from before it, which keeps measuredAsItWas(). |
| 7128 | 4 | `private double measuredAsItWas()` | The measured people of a save that does not say: everybody it counted, as it read its own hunger, in a city that has made a sale; nobody in one that has made none, which read as fed and had fed nobody. |
| 7151 | 59 | `public void restore(double[] saved, ToDoubleBiFunction<FamilyStructure, PayTier> census)` | Puts a ROW array back, seeding every cell of the row with the row's position: the save from a build that kept the stocks per tier. |
| 7219 | 8 | `private void seedGroceries(Household c)` | The last sale's baskets for a household from a save before 0.7.43, which carries the money measure its hunger was struck on: its plan times the share the shops handed over, against subsistence - turned into baskets by... |
| 7229 | 1 | `public void restore(double[] saved)` | The row array alone, with no census: the cells wait for the plan to count them. |
| 7237 | 42 | `public void redenominate(double scale)` | The households' stocks and this month's working, in the new unit. |
| 7281 | 10 | `private int[][] flatshares()` | A stage's and a tier's single adults: the cell of those alone and the cell of their flatshares, for every pair of them (places in `cells`). |
| 7294 | 12 | `private void ownersAlone(HomeTable homes, int alone, int flat, double adults, double[] fresh)` | What the single adults of a pair hold, a position per adult of `adults`, is theirs who live alone, to a home each; the flats hold what is over that. |

### HOMES OWNED (HO1) (lines 7307-7788)

| line | len | member | says |
|---:|---:|---|---|
| 7330 | 3 | **type** `public record HomeFlow(String cell, Household.HomeKey key, Household.HomePosition total, double cash)` | Homes the people left behind, in totals (the position per household times the households that moved): `cell` is the source cell's key, and null for the homes that left the city. |
| 7331 | 1 | `public HomeFlow(String cell, Household.HomeKey key, Household.HomePosition total)` _(in HouseholdBalance.HomeFlow)_ |  |
| 7336 | 1 | `public HomeContracts homeContracts()` |  |
| 7354 | 5 | `private void captureEstateHomes(String cell, Household.HomeKey key, Household.HomePosition p, double households, double cash)` | An estate's homes: `households` of the cell's, and what they leave to pay on one lost. |
| 7361 | 4 | `void captureOutboundHomes(Household.HomeKey key, Household.HomePosition p, double households)` | Leavers' homes: `households` of a cell's (package: HomeMarketCheck makes a leaver's). |
| 7367 | 4 | `private void captureSpareHomes(String cell, Household.HomeKey key, Household.HomePosition p, double households)` | A cell's spare homes: what `households` of it would hold, which is what it has over one a household. |
| 7378 | 14 | `java.util.Map<String, Double> whereTheyAre(String cell)` | Where the people of a cell are, in shares that come to one: the cell, while it has any; else the cells of its row, by their grown-ups, as the census's change places them first; else the city's. |
| 7398 | 5 | `public java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> takeStageMoves()` | HO2: the homes the month's stage movers carried into each cell (MOVING_UP, RETIRING, AGEING_ON: isStageMove()), by the cell's key and the kind, a count; the moves cleared. |
| 7405 | 1 | `static boolean isStageMove(int kind)` | Whether a flow is a household moving into another stage of its life (HO2): the young turning 35, the established retiring, the seniors turning elders. |
| 7412 | 10 | `public HomeFlow tradeHomes(String cell, Household.HomeKey key, double homes)` | HO2: `homes` of a cell's homes of one kind put up to trade, as a share of the kind (its loans, its arrears and its cost with them, the cell's average, as every capture is), in totals; the share stays the cell's no more. |
| 7424 | 7 | `public java.util.List<HomeFlow> takeHomesSpare()` | The homes a cell's households had over one each, in totals with their cell, and the capture cleared: the home market sells them for it. |
| 7433 | 10 | `public java.util.List<HomeFlow> takeHomesToEstate()` | The homes the month's estates left (a household that died alone), in totals with their source cell, and the capture cleared: the home market sells them. |
| 7445 | 7 | `public java.util.List<HomeFlow> takeHomesOutbound()` | The homes that left the city (leavers, bankrupt leavers, what no cell claimed, an ownerless cell's), in totals with no cell, and the capture cleared. |
| 7453 | 5 | `private Household homeCell(String cell)` |  |
| 7459 | 1 | `private static void checkHomeAmounts(Household.HomePosition p, String what)` |  |
| 7462 | 7 | `private static void checkHomeAmounts(Household.HomePosition p, String what, double slack)` | ...and less than nothing only by `slack`, what a subtraction of two equal sums leaves in a saved row (HOME_DUST). |
| 7476 | 1 | `public void addHomes(String cell, Household.HomeKey key, Household.HomePosition total, double cashFromSavings)` | A purchase: `total` homes of one kind (totals, not per household) go to the cell's owners, at the cell's average, and the cash they paid comes out of the cell's savings. |
| 7482 | 21 | `public void addHomes(String cell, Household.HomeKey key, Household.HomePosition total, double cashFromSavings, double leaving)` | ...and as a stage's traders buy (HO2, REV-HO2's delta): `leaving` of the cell's homes (totals), its traders' old ones, which the market sells once this purchase is booked (HomeMarket.closeBatch()), count as gone from ... |
| 7513 | 3 | `public java.util.List<HomeFlow> takeDefaults(double rate)` | The homes in arrears that default: `rate` of the homes behind, in every cell. |
| 7521 | 3 | `public java.util.List<HomeFlow> takeDefaults(double insuredRate, double uninsuredRate)` | ...at one rate for the positions on an insured mortgage (their HomeKey's insured flag) and another for the rest: a bank that passes on the risk of loans with no insurer makes worse ones (LP1, LoanPackage.LAX_PD). |
| 7533 | 49 | `public java.util.List<HomeFlow> takeDefaults(double insuredRate, double uninsuredRate, double[] tilt)` | ...and, on an uninsured mortgage, a rate of each contract's own: `tilt` is what the uninsured rate is times, for the contract of each place from homeContracts().first(false) (LoanPackage.Book.laxTilt(), at the laxity ... |
| 7588 | 18 | `java.util.List<HomeFlow> loseHomes(int recipe, double share)` | Homes of a recipe destroyed (HO1; HomeMarket.destroyed()): the share of every cell's positions in it that goes, every total of it in that share, its loans too, and what went, in totals with its source cell. |
| 7612 | 7 | `void oweOnLost(String cell, Household.HomeKey key, Household.HomePosition total)` | ...and what is still owed on them, a total: a personal debt of the households whose homes they were (REV-HO1's second look, 3). |
| 7621 | 7 | `double payFromSavings(String cell, double amount, double saved)` | What some of a cell's households pay out of their savings, a total: no more than `households` of them have saved. |
| 7630 | 6 | `public void receiveCash(String cell, double amount)` | A defaulted seller's surplus: the amount, shared over the cell's households, into their savings. |
| 7641 | 3 | `public void receiveEstateCash(String cell, double amount)` | An estate's net home proceeds, paid as passOn() pays the cash of an estate: to the heirs of the source cell's tier and stage first, then the tier's, then the city's working households, by grown-ups; with none, to the ... |
| 7650 | 32 | `public void receiveEstateCash(java.util.Map<String, Double> amounts)` | Several cells' estate cash, each paid as receiveEstateCash(cell, amount) pays it, in the map's order: the census and the one stock a dollar estate moves (the savings; the others have no part in it) are built once for ... |
| 7684 | 12 | **type** `public static final class HomeRow` | One cell's owned homes in a save, PER HOUSEHOLD of the cell (Gson-friendly: public fields, no constructor). |
| 7701 | 19 | **type** `static final class Packed extends com.google.gson.TypeAdapter<double[]>` | A row's contracts as one Base64 string of their doubles' bits, in order (HO1): a city of owners holds up to 360 in each of some thousands of rows, and the save wrote each on its own line (24 MB of a 35 MB save at mont... |
| 7702 | 6 | `public void write(com.google.gson.stream.JsonWriter out, double[] v) throws java.io.IOException` _(in HouseholdBalance.Packed)_ |  |
| 7708 | 11 | `public double[] read(com.google.gson.stream.JsonReader in) throws java.io.IOException` _(in HouseholdBalance.Packed)_ |  |
| 7722 | 15 | `public java.util.List<HomeRow> homePositionsForSave()` | Every position in the cells, per household, cell by cell and kind by kind, for the save. |
| 7743 | 43 | `public void restoreHomePositions(java.util.List<HomeRow> rows, java.util.List<HomeContracts.Contract> contracts)` | Loads the positions a save held, replacing every cell's: the whole list is checked first and nothing changes if any row is refused (an unknown cell, a figure negative or not finite, a loan on a contract the list has n... |
| 7787 | 1 | `private static boolean close(double held, double struck)` |  |

### the owners' bills (HO1) (lines 7789-8026)

| line | len | member | says |
|---:|---:|---|---|
| 7803 | 4 | `public void setHomeTerms(java.util.function.Function<Household.HomeKey, HomeMarket.Charge> charges, java.util.function.ToDouble...` | Sets where the owners' unit charges and the day's mortgage rate come from: Game sets them before each settlement. |
| 7809 | 18 | **type** `private static final class OwnerLine` | One position's bill for the month, per household of its cell: the loans' payments split into interest and principal, the unit charges on its homes, and the cure of what is owed. |
| 7813 | 12 | `OwnerLine(Household.HomeKey key, Household.HomePosition p, HomeMarket.Charge ch)` _(in HouseholdBalance.OwnerLine)_ |  |
| 7825 | 1 | `double total()` _(in HouseholdBalance.OwnerLine)_ |  |
| 7828 | 10 | `private java.util.List<OwnerLine> ownerLinesOf(Household c)` |  |
| 7847 | 17 | **type** `private static final class ByRecipe` | A sum of money a recipe, by its id. |
| 7850 | 5 | `void add(int recipe, double v)` _(in HouseholdBalance.ByRecipe)_ |  |
| 7855 | 1 | `void clear()` _(in HouseholdBalance.ByRecipe)_ |  |
| 7856 | 1 | `void scale(double f)` _(in HouseholdBalance.ByRecipe)_ |  |
| 7857 | 1 | `double total()` _(in HouseholdBalance.ByRecipe)_ |  |
| 7858 | 5 | `java.util.TreeMap<Integer, Double> map()` _(in HouseholdBalance.ByRecipe)_ |  |
| 7868 | 9 | `private void clearOwnerMonth()` |  |
| 7878 | 8 | `private void scaleOwnerMonth(double scale)` |  |
| 7893 | 33 | `private void payOwnerBills(Household c, java.util.List<OwnerLine> lines, double bill)` | Pays a cell's owner bills after its settlement: the unpaid part is the lesser of the bill and the cell's unfunded hole times the share of its households that were billed (the hole is spread over its households), the p... |
| 7931 | 11 | `private void homeMonth()` | The loans' month, once the cells' bills are paid: every contract a payment on and one whose term has ended at the day's rate (HomeContracts.advance()), the cells' sums struck from them, and a lost home's debt that is ... |
| 7944 | 9 | `double settleOwners(Household c, double hole)` | One cell's owner bills alone, with `hole` a household it could not fund, settled as advanceMonth() settles them and the loans' month with them, and what they came to a household: the harness's month, of a city of one ... |
| 7955 | 1 | `public double homeBillsPrincipal(boolean insured)` | The month's owner bills PAID, totals over the households (HO1): the principal the bank was paid, of insured loans or all of them. |
| 7956 | 1 | `public double homeBillsPrincipal()` |  |
| 7958 | 1 | `public double homeBillsInterest(boolean insured)` | ...the interest, of insured loans or all of them (the cure of what was owed on a loan is interest). |
| 7959 | 1 | `public double homeBillsInterest()` |  |
| 7961 | 1 | `public double homeBillsTax()` | ...the property tax, for the treasury. |
| 7963 | 1 | `public java.util.Map<Integer, Double> homeBillsFees()` | ...the common fees by recipe, for the common accounts (a copy), and their sum. |
| 7964 | 1 | `public double homeBillsFeesTotal()` |  |
| 7966 | 1 | `public double homeBillsCosts()` | ...the private costs, for Real Estate. |
| 7968 | 1 | `public java.util.Map<Integer, Double> homeBillsCostsByRecipe()` | ...by the building they are for (HomeMarket.serviceOf() tells the manager's own work in them from what it paid on). |
| 7970 | 1 | `public double homeBillsBilled()` | Everything the month's owners were billed, and what they paid; the difference is the unpaid. |
| 7971 | 1 | `public double homeBillsPaid()` |  |
| 7973 | 1 | `public double homeBillsUnpaidInterest()` | The month's owner bills NOT paid, by part: arrears on the positions, no recipient's income (the interest and the cure of the loan, the principal that stays in the balance, tax, fees, costs), and their sum. |
| 7974 | 1 | `public double homeBillsUnpaidPrincipal()` |  |
| 7975 | 1 | `public double homeBillsUnpaidTax()` |  |
| 7976 | 1 | `public double homeBillsUnpaidFees()` |  |
| 7977 | 1 | `public double homeBillsUnpaidCosts()` |  |
| 7978 | 1 | `public double homeBillsUnpaid()` |  |
| 7980 | 1 | `public double ownerBillOf(String cell)` | What a cell's owners were billed this month per household of the cell (0 for a cell with none, or one skipped by the settlement). |
| 7983 | 1 | **type** `public record OwnerCohort(String cell, HousingInventory.Key home, double homes, double billPerHome)` | One cell's owner households of one class (insured or not): the homes they hold, one household living in each, and what each home costs its owner a month at the positions NOW (the mortgage, the tax, the fee and the cos... |
| 7990 | 25 | `public java.util.List<OwnerCohort> ownerCohorts()` | The owner cohorts, cell by cell and class by class (HO1): what Parking asks of the households that live in the homes they own, the cars of whom lease the pool's bays past the home's own like a renter's. |
| 8017 | 1 | `public double owners(String cell)` | The share of one cell's households that own their home, per household of the cell. |
| 8020 | 5 | `public double ownerHouseholds()` | The households that own their home, in the whole city. |

