# HouseholdBalance.java - 6,855 lines · 417 methods · 57 constants · model

`ham/citybuildersim/HouseholdBalance.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [Household](Household.md) (340), [PayTier](PayTier.md) (52), [FamilyStructure](FamilyStructure.md) (45), [Equity](Equity.md) (43), [AgeBand](AgeBand.md) (41), [AdultStage](AdultStage.md) (33), [WorkingHousehold](WorkingHousehold.md) (13), [UnemployedHousehold](UnemployedHousehold.md) (10), [RetiredHousehold](RetiredHousehold.md) (7), [HouseholdAccounts](HouseholdAccounts.md) (6), [Bank](Bank.md) (5), [TaxPolicy](TaxPolicy.md) (5), [StudentHousehold](StudentHousehold.md) (5), [FamilyModel](FamilyModel.md) (5), [OwnerHousehold](OwnerHousehold.md) (5), [OutwardInvestment](OutwardInvestment.md) (5), [BondMarket](BondMarket.md) (4), [OrphanHousehold](OrphanHousehold.md) (3), [PrisonerHousehold](PrisonerHousehold.md) (3), [JobType](JobType.md) (2), [EstateCustody](EstateCustody.md) (2), [Restaurants](Restaurants.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [Exchange](Exchange.md) (2), [Debt](Debt.md) (2), [DebtStatistics](DebtStatistics.md) (2), [WageBand](WageBand.md) (1), [FundLedger](FundLedger.md) (1), [HousingMarket](HousingMarket.md) (1), [Retail](Retail.md) (1)... and 2 more

**Used by (88):** [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [Auction](Auction.md), [AuctionCheck](AuctionCheck.md), [BankCheck](BankCheck.md), [BankScreen](BankScreen.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [Buyback](Buyback.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CityBasket](CityBasket.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CrimeCheck](CrimeCheck.md), [DebtStatistics](DebtStatistics.md), [DebtStatisticsCheck](DebtStatisticsCheck.md), [DenominationCheck](DenominationCheck.md), [EducationCheck](EducationCheck.md), [Equity](Equity.md), [EquityCheck](EquityCheck.md), [EstateCustody](EstateCustody.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [FamilyModel](FamilyModel.md), [FinancialOwnerFinding](FinancialOwnerFinding.md), [FloatLinkCheck](FloatLinkCheck.md), [ForestryCheck](ForestryCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [Household](Household.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HungerCheck](HungerCheck.md), [KeptBench](KeptBench.md), [LongPlaytest](LongPlaytest.md), [LuxuryCounter](LuxuryCounter.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MarketCheck](MarketCheck.md), [MaterialsCheck](MaterialsCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Motoring](Motoring.md), [Offending](Offending.md), [OrderDoorCheck](OrderDoorCheck.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCohorts](PopulationCohorts.md), [PrizeCheck](PrizeCheck.md), [QuarryingCheck](QuarryingCheck.md), [ReadPathCheck](ReadPathCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [Retail](Retail.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [TradeScreen](TradeScreen.md), [WoodProductsCheck](WoodProductsCheck.md)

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
| 815 | · the doors follow the people (RES3c, 2026-11-25) |
| 875 | THE PRICE AT THE CLINIC DOOR (2026-09-19) |
| 955 | · the student loan's rate (2026-09-21) |
| 969 | · the bank's account fee (0.7.7) |
| 1057 | · the month |
| 1151 | EVERY HOUSEHOLD, OR ONE OF THEM |
| 1361 | THE MONTH |
| 1464 | · ...AND A MEAL OUT IS FOOD (2026-09-18) |
| 1885 | THE STOCK BELONGS TO THE PEOPLE, NOT TO THE CELLS |
| 2139 | · the last sale, carried with its people (PH1) |
| 2406 | POSITIVE WEIGHTED HOUSEHOLDS OWN THEIR POSITIONS (RES3) |
| 2524 | MONEY FOLLOWS PEOPLE (HS1, 2026-11-18) |
| 2692 | · the retired's money against the working's (HS1) |
| 3215 | · EVERY SHARE HERE IS A FRACTION, AND IS HELD TO BEING ONE (2026-09-16) |
| 3335 | THE CARS (2026-09-16) |
| 3414 | AND THEY BORROW FOR IT (2026-09-17) |
| 3499 | THE SECOND-HAND MARKET (2026-09-17) |
| 3702 | WHOLE CARS, AND WHY THE FLOOR IS LOAD-BEARING (2026-09-16) |
| 3893 | · the second-hand market |
| 3958 | GROCERIES AT A PRICE, AND FOOD ASSISTANCE (0.7.43) |
| 4148 | · who goes without, read for the screens (0.7.45) |
| 4193 | THE LUXURY COUNTER (2026-09-17) |
| 4294 | THE TABLE (2026-09-18) |
| 4595 | THE MARKET |
| 4664 | THE WORLD'S PAPER |
| 4682 | THE ROUNDING FLOOR, AND WHY IT IS SEEDED (2026-09-16) |
| 4783 | · THE COUPON IS PAID HOME, NOT ROLLED (2026-09-17) |
| 4881 | THE CITY'S PAPER, AT HOME (0.7.1) |
| 5131 | THE BUSINESSES' BONDS, AT HOME (0.7.12) |
| 5397 | · the people outside the families |
| 5472 | · what the bank is owed |
| 5657 | · reading |
| 5791 | THEFT (2026-09-11) |
| 5870 | THE OFFER |
| 6227 | · saving |
| 6490 | · THE SLOT COUNT ALONE DOES NOT SAY WHAT THE SLOTS ARE (2026-09-12) |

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
| 821 | `HouseholdBalance.HousingRoute.NONE` | `new HousingRoute(java.util.Map.of(), java.util.Map.of())` |  |
| 2423 | `HouseholdBalance.EMPTY_CELL` | `.5` | Minimum cohort for the existing optional eligibility paths; actual positive financial recipients still settle. |
| 2603 | `HouseholdBalance.FLOW_RETIRE` | `0, FLOW_AGE_ON = 1, FLOW_DIE_ADULT = 2, FLOW_DIE_SENIOR = 3, FLOW_DIE_ELDER =...` | Slots of the month's flows, as setFlows() strikes them and flowsToSave() writes them: the shares of a band, and the evicted who left, a share of the out of work off benefits: every slot a share, so a scaled city's sav... |
| 2611 | `HouseholdBalance.RETIRING` | `0, AGEING_ON = 1, PARTNER_DIES = 2, DYING_ALONE = 3, LEAVING = 4, MOVING_UP =...` | The kinds of flow, for the month's record (getFlowHouseholds(), getFlowSavings()); MOVING_UP is the young turning 35 (HS2). |
| 2741 | `HouseholdBalance.OUT_OF_THE_CITY` | `- 1, AN_ESTATE = - 2` | A Move's destination when it leaves the city, or is an estate. |
| 3372 | `HouseholdBalance.CAR_LIFE_MONTHS` | `180` | How long a car lasts. |
| 3384 | `HouseholdBalance.CAR_ADOPTION` | `.02` | What share of the households who have never owned a car buy one in a month, before they are asked whether they can afford it. |
| 3412 | `HouseholdBalance.TRANSIT_DETERRENT` | `.5` | How much of the wanting a fully-served transit system takes away. |
| 3471 | `HouseholdBalance.CAR_DEPOSIT` | `.20` | The least of a car's price a household must find in cash before a lender will put up the rest. |
| 3497 | `HouseholdBalance.CAR_CREDIT_SHARE` | `.5` | How much of what a household could still borrow a lender will actually advance against a car. |
| 3556 | `HouseholdBalance.USED_CAR_FLOOR` | `.15` | What a scrapper pays, as a share of a new car. |
| 3565 | `HouseholdBalance.USED_CAR_CEILING` | `.70` | ...and what one fetches when buyers are queueing, on the same terms. |
| 3915 | `HouseholdBalance.CAR_SALE_HORIZON_MONTHS` | `CREDIT_LIMIT_MONTHS` | How far ahead a household looks before it decides the car has to go. |
| 3997 | `HouseholdBalance.FOOD_ASSISTANCE_MEANS_SHARE` | `.5` | A household is eligible for food assistance when a basket a head would take more than this share of what it has after its fixed bills and its investment income over the year: half. |
| 4011 | `HouseholdBalance.MEANS_INCOME_MONTHS` | `12` | Months the means test's investment income is smoothed over, as an exponential average - a twelfth of the gap a month, the year Expectations smooths inflation over (0.7.45; the UI spec's B16). |
| 4712 | `HouseholdBalance.MIN_MOVE` | `PriceLevel.atFounding(1e-12)` |  |
| 4924 | `HouseholdBalance.HOUSEHOLD_PAPER_APPETITE` | `20` | The share of an issue the households take, per unit of spread between its yield and the deposit rate: 20 - a fifth of an issue for each point. |
| 4927 | `HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE` | `.5` | ...and, for a BUSINESS issue, never more than this share of one: half, because a bond market with no bank in it is no longer the bank's market (BondMarket). |
| 5884 | `HouseholdBalance.SHARE_CUSHION_MONTHS` | `3` | Months of take-home, or of the month's outgoings where they are more (cushion()), a household keeps in the bank before it buys a share; months of take-home its spending budgets leave there (spendingCushion()). |
| 5936 | `HouseholdBalance.SHARE_OF_EXCESS` | `.30` | The share of what is past the cushion it puts into one offering. |
| 6293 | `HouseholdBalance.CELL_SLOTS_BEFORE_SHARES` | `8` | Figures carried per cell before the shares were appended (2026-09-10, evening). |
| 6296 | `HouseholdBalance.CELL_SLOTS_BEFORE_ABROAD` | `CELL_SLOTS_BEFORE_SHARES + Equity.COMPANIES.length` | ...and before the dollars abroad were (2026-09-11). |
| 6299 | `HouseholdBalance.CELL_SLOTS_BEFORE_STUDENT_DEBT` | `CELL_SLOTS_BEFORE_ABROAD + 1` | ...and before the student loans were (2026-09-11, afternoon). |
| 6302 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARS` | `CELL_SLOTS_BEFORE_STUDENT_DEBT + 1` | ...and before the cars were (2026-09-16). |
| 6305 | `HouseholdBalance.CELL_SLOTS_BEFORE_INVESTMENT_INCOME` | `CELL_SLOTS_BEFORE_CARS + 1` | ...and before the month's investment income was (2026-09-17). |
| 6315 | `HouseholdBalance.CELL_SLOTS_BEFORE_MEALS` | `CELL_SLOTS_BEFORE_INVESTMENT_INCOME + 1` | ...and the dinners, appended 2026-09-18. |
| 6325 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARE` | `CELL_SLOTS_BEFORE_MEALS + 1` | ...and the share of the cell's people who paid for care, appended 2026-09-19. |
| 6334 | `HouseholdBalance.CELL_SLOTS_BEFORE_PAPER` | `CELL_SLOTS_BEFORE_CARE + 1` | ...and the city's paper, appended 2026-09-22 (0.7.1). |
| 6346 | `HouseholdBalance.CELL_SLOTS_BEFORE_BONDS` | `CELL_SLOTS_BEFORE_PAPER + 1` | ...and the cell's bonds at face, all together, appended 0.7.12: since round 2 the sum of what it holds bond by bond (saved under its own key, householdBondsByCell), and in a round-1 save its claim on the households' o... |
| 6360 | `HouseholdBalance.CELL_SLOTS_BEFORE_GROCERIES` | `CELL_SLOTS_BEFORE_BONDS + 1` | ...and the last sale's groceries, appended 0.7.43: the baskets each household got, the baskets it asked for at the price, the baskets it needed, and the food assistance paid on them - written at the bottom of the mont... |
| 6368 | `HouseholdBalance.CELL_SLOTS_BEFORE_MEANS_INCOME` | `CELL_SLOTS_BEFORE_GROCERIES + 4` | ...and the investment income the food assistance means test reads, smoothed over MEANS_INCOME_MONTHS, appended 0.7.45. |
| 6378 | `HouseholdBalance.CELL_SLOTS_BEFORE_AFTER_FIXED` | `CELL_SLOTS_BEFORE_MEANS_INCOME + 1` | ...and before each cell's income after its fixed bills was carried (A4). |
| 6381 | `HouseholdBalance.CELL_SLOTS_BEFORE_BASIS` | `CELL_SLOTS_BEFORE_AFTER_FIXED + 1` | Figures carried per cell, in the order toCellSaveArray() writes them: the eight, a share count per company, the dollars abroad, the student loan, the cars, the month's investment income, the month's meals eaten out, t... |
| 6383 | `HouseholdBalance.CELL_SLOTS_BEFORE_SECURED_TAX` | `CELL_SLOTS_BEFORE_BASIS + Equity.COMPANIES.length + 2` | Basis by company, loss carry and the current month's taxable gains appended by HT1. |
| 6385 | `HouseholdBalance.CELL_SLOTS_BEFORE_CARDS` | `CELL_SLOTS_BEFORE_SECURED_TAX + 2 * Equity.COMPANIES.length` | The tagged units and limited claims, appended after the basis checkpoint. |
| 6387 | `HouseholdBalance.CELL_SLOTS_BEFORE_EVERYDAY` | `CELL_SLOTS_BEFORE_CARDS + 16` | Four card stocks, ten settled figures and two pending departure positions (HC1). |
| 6389 | `HouseholdBalance.CELL_SLOTS` | `CELL_SLOTS_BEFORE_EVERYDAY + 1` | The plan's everyday spending, the cushion's measure of spending (ASH4); an older save reads it as nothing until the month plans. |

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
| 824 | `private HousingRoute housingRoute` | The route the last housing quote struck (strikeHousingBudgets()): a quote's, not saved, struck again each month. |
| 869 | `private ToDoubleFunction<Household> outsideDependants` | Dependants living in each cell the family matrix does not hold. |
| 910 | `private double[] careBillByRow` | This month's treatment fees by row, as the households were billed them, or null for a caller that does not price care. |
| 913 | `private double[] careBillFullByRow` | ...and the treatment bill the same rows would have faced at full service. |
| 916 | `private double lastCareSkipped` | The care bills the households skipped this month, summed over the city: what they ate instead. |
| 962 | `private double studentLoanRate` |  |
| 980 | `private double accountFee` |  |
| 981 | `private ToDoubleFunction<Household> housedShares` |  |
| 1059 | `private double lastWrittenOff` |  |
| 1061 | `private double lastSeized` | What the month's bankrupt households' savings repaid the bank before the rest of their debt was written off (HL1; Household.discharge()), in total: part of totalRepaid(). |
| 1062 | `private double lastLeaving` |  |
| 1063 | `private double lastEvicted` |  |
| 1064 | `private double lastStudentDebtTakenAway` |  |
| 1065 | `private double lastTakenAway` |  |
| 1067 | `private double lastArrivedWith` | What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. |
| 1074 | `private double lastUnfunded` | Bills the sellers booked in full and a household could not fund (Household.settle, unfunded), summed over the households: money the shops were paid that no savings held. |
| 1076 | `private double lastUnsettledIncome` | Row take-home with no positive recipient weight: the row total less what actual households settled. |
| 1078 | `private double lastUnsettledFees` | ...the fees the row was billed for treatment and tuition that no settled cell was charged. |
| 1080 | `private double lastUnsettledShopping` | ...the row's shopping that no settled cell paid: the sellers booked the sale, the cell that was to pay it was skipped. |
| 1082 | `private double lastUnsettledRent` | Rent booked without a positive household recipient; retained as an explicit reconciliation guard. |
| 1084 | `private double lastParkingBilled` | RES4: the parking the month's settled cells were billed (per-household bill times households), in the fixed bills with the fees. |
| 1086 | `private double lastCensusStranded` | Savings left in a pool nobody is handed: a shrinking cell with no grown-ups releases its savings to a stock group that has none to claim them (moveStock, the savings stock only). |
| 1088 | `private double lastCensusCreated` | Savings a growing cell with no grown-ups keeps per household on more households: money made by the census (moveStock, the savings stock only). |
| 1089 | `private double graduating` |  |
| 1090 | `private double lastGraduated` |  |
| 1091 | `private double lastDepositInterest` |  |
| 1092 | `private double lastDelivered` |  |
| 1093 | `private double plannedSpend` |  |
| 1094 | `private double hungryPeople` |  |
| 1096 | `private double totalPeople` | The people the hunger was measured on (PH1): nobody is no reading. |
| 1098 | `private double hungryAtFullShelves` | ...of whom hungry even had the shops handed over all that was planned: the money half (0.7.27). |
| 1926 | `private int[] bondStockIds` | The bonds' ids in the order stocks() last listed them, one stock each from its named slot. |
| 2197 | `final double[] delta` | the households that came out of the pools: the cell's growth less the newcomers |
| 2200 | `final double cityKeep` | the households that came out of the pools: the cell's growth less the newcomers |
| 2426 | `private int lastCellsFolded` | Ownerless cells whose remaining positions were cleared. |
| 2513 | `private double[] spreadHad` | spread()'s reads of the cells' holdings, one array kept rather than one a call. |
| 2608 | `private final double[] flows` | The month's flows, as the demographics struck them, waiting for the next census. |
| 2614 | `private final double[] lastFlowHouseholds` |  |
| 2615 | `private final double[] lastFlowSavings` |  |
| 2617 | `private double lastEstateRepaid` | What the estates repaid the bank out of the dead's savings this month: part of totalRepaid(). |
| 2619 | `private double lastEstateWrittenOff` | ...the debt their savings did not cover, written off with the leavers' (in getWrittenOff()). |
| 2621 | `private double lastEstatePassed` | ...the savings passed in kind to the heirs. |
| 2623 | `private double lastPoolSavings` | Savings the pool moved between cells this month, from its row and city pools: what the flows did not explain. |
| 2728 | `final int kind, from, to, tier, heirs` |  |
| 2729 | `double out, in` |  |
| 2730 | `boolean bankrupt` |  |
| 2745 | `final java.util.List<Move> moves` |  |
| 2746 | `final double[] after` |  |
| 3332 | `private final double[] lastSharesTakenAway` | Shares of each company that left the city with their holders this month. |
| 3568 | `private final double[] carsToReplace` | What died this month, per cell, waiting to be replaced. |
| 3571 | `private double lastCarsTakenAway` | ...and the cars whose owners left the city. |
| 4014 | `private double satiationPrice` | The price a full basket is still wanted at, in today's money: told by Retail at its sale and by Game where the households plan (Retail.getSatiationPrice()). |
| 4017 | `private double foodAssistance` | The food assistance dial, 0 to 1: the share of an eligible household's baskets the treasury's voucher covers. |
| 4020 | `private double lastFoodAssistancePaid, lastFedByAssistance` | What the treasury paid toward the households' groceries at the last sale, and the baskets that bought. |
| 4397 | `private double lastMealsBought, lastMealSpend, lastMealsEaten` |  |
| 4418 | `private double lastLuxuriesBought, lastLuxurySpend` |  |
| 4537 | `private double lastUsedOffered, lastUsedTraded, lastUsedSpend, lastUsedFinanced, lastUsedPrice, lastUsedNew...` |  |
| 4575 | `private double lastUsedLoanFees` |  |
| 4577 | `private double lastCarsBought` |  |
| 4578 | `private double lastCarsFinanced` |  |
| 4592 | `private double lastCarLoanFees` |  |
| 4603 | `private Exchange exchange` |  |
| 4604 | `private Equity register` |  |
| 4605 | `private Bank bank` |  |
| 4606 | `private Household.Liquidity liquidity` |  |
| 4715 | `private double minMove` | The founding-money floor in the current unit. |
| 4749 | `private double localPerUsd` | Local currency per dollar, this month: what the paper abroad is worth here. |
| 4758 | `private double lastAbroadTakenAway` | Dollars the households that left this month took with them. |
| 4939 | `private PaperDesk paperDesk` |  |
| 4954 | `private double paperRatio` | What a dollar of face of the households' paper is worth this month: the households' book at the curve over its face (DebtManager .householdBookRatio()), struck once a month by Game before the households' strike and SA... |
| 4971 | `private double spendFactor` | The month's spend factor (0.7.3): what share of its spending above subsistence every household plans, struck by Game once a month on the real deposit rate (Game.spendFactor()) before the households plan - see the bann... |
| 5146 | `private BondMarket bondMarket` |  |
| 5159 | `private double bondRatio` | What a dollar of face of the households' bonds is worth this month: every cell's holdings at the bonds' value over their face, struck by the market at its step and SAVED, because the plan reads it and the load path mu... |
| 5168 | `private double lastBondsTakenAway` | The face that left the city this month with its holders, every bond together. |
| 5208 | `private java.util.Map<String, Household> cellIndex` |  |
| 6398 | `private java.util.function.DoubleSupplier carAssetPrice` |  |
| 6399 | `private java.util.function.DoubleSupplier assetExchangeRate` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 93 | 6763 | **type** `public class HouseholdBalance` | The households' balance sheet: what they have saved, what they owe, and what happens in the month they cannot cover the shop. |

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

### the cells (lines 394-814)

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
| 710 | 1 | **type** `public record HousingResources(double count, double budget)` |  |
| 712 | 3 | `public double incomingHousingBudget(Household c, double netWage, HouseholdAccounts accounts, double foodPrice)` | An incoming worker starts without the city's existing household debts; all recurring fees and food still have a payer. |
| 715 | 5 | `public double incomingHousingBudget(Household c, double netWage, HouseholdAccounts accounts, double foodPrice, double plannedFa...` |  |
| 721 | 5 | `private static double housingBid(double resources, double committedRent, double factor)` | Saving changes an additional housing bid, while a funded current lease remains committed and cash is the ceiling. |
| 727 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Quotes the staged census against paid source income and recurring fees without moving live stocks. |
| 732 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Current scheduled wages/pensions precede the later cash strike; old row totals describe last month's people. |
| 737 | 4 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Live housing reserves the opening card balance's contractual bill at the bank's current price. |
| 742 | 46 | `public java.util.Map<String, HousingResources> strikeHousingBudgets(FamilyModel families, HouseholdAccounts accounts, double fo...` | Housing bids read this month's ex-ante saving response before the later household cash strike. |
| 790 | 24 | `Household[] housingCensusCells(FamilyModel families, double[] fresh)` | A derived census quote: route actual saved stocks on a detached ledger, never arrivals' future cash. |

### the doors follow the people (RES3c, 2026-11-25) (lines 815-874)

| line | len | member | says |
|---:|---:|---|---|
| 820 | 3 | **type** `public record HousingRoute(java.util.Map<String, Double> before, java.util.Map<String, java.util.Map<String...` | Who changes cell this month, for the typed market's leases (HousingMarket.carry()): each cell's households coming into the month (before), and the households it sends to each other cell (moved). |
| 825 | 1 | `public HousingRoute housingRoute()` |  |
| 831 | 24 | `private HousingRoute route(double[] fresh, Plan plan)` | The month's moves between cells as the money takes them: the flows' own (ageing on, retiring, a partner's death), then the census's net change routed as SecurityRoute routes a stock with every household weighing one, ... |
| 856 | 3 | `public void setRentShares(ToDoubleFunction<Household> shares)` |  |
| 871 | 3 | `public void setOutsideDependants(ToDoubleFunction<Household> kin)` |  |

### THE PRICE AT THE CLINIC DOOR (2026-09-19) (lines 875-954)

| line | len | member | says |
|---:|---:|---|---|
| 924 | 4 | `public void setCareBills(double[] treatmentBilled, double[] treatmentAtFullService)` | Hands the strike the month's treatment bills, by row: what the households were billed (HouseholdAccounts.getRowCareBilled) and what the same rows would have been billed at full service (getRowCareFull). |
| 934 | 10 | `public double carePaidShare(int row)` | Of a row's people, the share who paid for care at the last strike - people-weighted over its cells, 1 for a row with nobody in it. |
| 946 | 5 | `public double[] carePaidShares()` | The same, for every row at once, in row order. |
| 953 | 1 | `public double getCareSkipped()` | What the city's households skipped of their care bills this month, in money - and ate instead. |

### the student loan's rate (2026-09-21) (lines 955-968)

| line | len | member | says |
|---:|---:|---|---|
| 965 | 3 | `public void setStudentLoanRate(double annual)` | Sets the annual rate the graduates are charged this month. |

### the bank's account fee (0.7.7) (lines 969-1056)

| line | len | member | says |
|---:|---:|---|---|
| 983 | 1 | `public void setAccountFee(double perHousehold)` |  |
| 984 | 1 | `public double getAccountFee()` |  |
| 996 | 7 | `public void setCapitalRule(double monthlyGrowth, boolean keepGoingOnly)` | THE BANK'S CAPITAL RULE FOR THE MONTH (0.7.8), from Bank.lendingGrowthLimit() and lendsOnlyToKeepBorrowersGoing(), set by Game at the top of the month before any family borrows: each cell may owe at most what it owes ... |
| 1011 | 3 | `void setCardLenderOpenForHarness(boolean open)` | Harness-only lender input for a native window with no card offers or draws. |
| 1016 | 1 | `public double lossAllowance()` | What the bank sets aside against the families' debt (0.7.8), summed cell by cell - see Household.lossAllowance(). |
| 1019 | 1 | `public double debtInTrouble()` | ...and how much of their debt is in cells that are in trouble. |
| 1021 | 3 | `public void setHousedShares(ToDoubleFunction<Household> shares)` |  |
| 1026 | 4 | `private double accountFeeFor(Household c, double households)` | The fee one household is charged: every positive weighted household pays for its housed share. |
| 1038 | 9 | `public double[] accountFeesByRow(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | What each row's households will be charged in account fees this month, on this census: the figure the household books show on their own line (HouseholdAccounts.setAccountFees()), struck BEFORE the cells settle - the b... |
| 1049 | 1 | `public double totalAccountFees()` | What the households paid the bank in account fees this month: the sum the bank takes. |
| 1052 | 1 | `public double totalLoanFees()` | ...and the loan fees the bank added to what they owe on the credit they drew this month. |
| 1055 | 1 | `public double getStudentLoanRate()` | The annual rate the cells were last told. |

### the month (lines 1057-1150)

| line | len | member | says |
|---:|---:|---|---|
| 1100 | 50 | `public HouseholdBalance()` |  |

### EVERY HOUSEHOLD, OR ONE OF THEM (lines 1151-1360)

| line | len | member | says |
|---:|---:|---|---|
| 1159 | 3 | `public Household cell(FamilyStructure shape, PayTier tier)` | The cell for this shape at this tier: for a retired shape, the tier its people retired from (HS1); for a working shape, the established's (HS2: cell(shape, tier, stage) for either). |
| 1164 | 5 | `public Household cell(FamilyStructure shape, PayTier tier, AdultStage stage)` | A working shape's cell at a tier for one adult stage (HS2), or null where the stage forms no such shape; a retired shape's is its cell(shape, tier) whatever the stage. |
| 1171 | 8 | `public java.util.List<Household> stagesOf(FamilyStructure shape, PayTier tier)` | Every working cell of a shape at a tier, the established's first (HS2): what a screen's one cell of the matrix is the sum of. |
| 1185 | 8 | `public java.util.List<Household> cells(FamilyStructure shape)` | A retired shape's cells, one for each tier its people retired from, in tier order (HS1: there was one cell a shape, cell(shape), until the retired kept their former tier). |
| 1195 | 5 | `public double retiredHouseholds(FamilyStructure shape)` | Households of a retired shape, every former tier together. |
| 1207 | 5 | `public double tierShareOf(Household c)` | A retired cell's share of its shape's households, every former tier together, as the last census left them: a sixth each when the shape is empty, so the shares always add to one. |
| 1214 | 3 | `public UnemployedHousehold unemployed(UnemployedHousehold.Status status)` | The out-of-work cell in this situation. |
| 1219 | 1 | `public StudentHousehold students()` | The students' cell. |
| 1222 | 4 | `public OrphanHousehold orphans(AgeBand band)` | The orphans of a child band, or null for a band that has none. |
| 1228 | 1 | `public PrisonerHousehold prisoners()` | The prisoners' ledger. |
| 1231 | 1 | `public OwnerHousehold owners()` | The owner families' ledger: one two-adult household per company with a family. |
| 1234 | 1 | `public void setOwnerLine(boolean on)` | Switches the owner line on or off (BO1); see ownerLine. |
| 1236 | 1 | `public boolean isOwnerLine()` |  |
| 1239 | 5 | `public int ownerFamilies()` | How many companies have an owner family. |
| 1246 | 1 | `public boolean hasOwnerFamily(int company)` | True when this company (Equity.COMPANIES index) has an owner family. |
| 1249 | 7 | `public java.util.Map<String, Integer> ownerLineForSave()` | The line's state for the save: company key to months at the floor, only the companies with a family, in company order. |
| 1258 | 13 | `public void restoreOwnerLine(java.util.Map<String, Integer> line)` | Restores the line from a save; null or a missing key means no family, an unknown key is skipped. |
| 1288 | 22 | `public void tallyOwnersAtFloor(java.util.function.IntPredicate atFloor, java.util.function.IntPredicate listed)` | A YEAR AT THE FLOOR SENDS A FAMILY BACK (BO1; Jerus, 2026-11-02: "if sector goes broke he just joins the regular pop pool"). |
| 1316 | 5 | `public void ownerCompanyFailed(int company)` | A company whose equity was taken (a failed bank's resolution) has nothing left to own: its family leaves the line at once, for the working population (BO1). |
| 1323 | 1 | `public java.util.List<Household> cells()` | Every cell, in the fixed order. |
| 1325 | 1 | `public int cellCount()` |  |
| 1327 | 3 | `public void forEach(Consumer<Household> action)` |  |
| 1332 | 5 | `public double sum(ToDoubleFunction<Household> figure)` | Adds a figure up across every cell. |
| 1339 | 5 | `public double sumRow(int row, ToDoubleFunction<Household> figure)` | ...or across one row: a tier's cells, or the retired. |
| 1346 | 3 | `public double rowHouseholds(int row)` | Households in the row: the denominator of every per-household row figure. |
| 1351 | 9 | `private double perHousehold(int row, ToDoubleFunction<Household> perCell)` | A row total, per household of the row. |

### THE MONTH (lines 1361-1884)

| line | len | member | says |
|---:|---:|---|---|
| 1394 | 323 | `public void advanceMonth(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] rowDisposable, double rentPerHousehold, ...` | months owed sit on (Bank.householdRate() since 0.7.7; the city's own borrowing rate before it) |
| 1724 | 5 | `private static double[] padRows(double[] rows)` | A seven-row array - the tiers and the retired, from a caller written before the people outside the families had rows - padded with empty rows (or a ten-row one from before the prisons, an eleven-row one from before th... |
| 1731 | 5 | `private static double sumOfRows(double[] rows)` | The sum of a row array, nothing for no array (HL1: what the rows were handed, against what the cells took). |
| 1746 | 9 | **type** `public interface Census extends ToDoubleBiFunction<FamilyStructure, PayTier>` | A census by adult stage (HS2): the working households of a shape at a tier in one stage. |
| 1747 | 1 | `double households(FamilyStructure shape, PayTier tier, AdultStage stage)` _(in HouseholdBalance.Census)_ |  |
| 1749 | 5 | `default double applyAsDouble(FamilyStructure shape, PayTier tier)` _(in HouseholdBalance.Census)_ |  |
| 1757 | 4 | `static Census byStage(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | A census read by stage: itself when it is one, and otherwise its counts all established. |
| 1763 | 3 | `private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | Who lives in each cell now, in cell order: the month's flows planned and not used up, for a reader before the month (the account fees). |
| 1778 | 33 | `private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] after)` | Who lives in each cell now, in cell order. |
| 1818 | 26 | `private double[] retiredMix(double[] after, double[] fresh)` | The tiers a retired shape with nobody in it yet is split by: every retired household's after the flows, by people; in a city with none (a founding), the working census's grown-ups this month, so the first retirees ret... |
| 1855 | 13 | `private double[] splitIncome(double[] fresh, double[] rowTotal)` | A row's take-home, per household of each of its cells. |
| 1870 | 14 | `private double[] splitByPeople(double[] fresh, double[] rowTotal)` | A row's fees, per household of each of its cells, by the people in them. |

### THE STOCK BELONGS TO THE PEOPLE, NOT TO THE CELLS (lines 1885-2138)

| line | len | member | says |
|---:|---:|---|---|
| 1929 | 16 | **type** `private interface Stock` | One stock a household carries, for followThePeople() to move. |
| 1930 | 1 | `double get(Household c)` _(in HouseholdBalance.Stock)_ |  |
| 1931 | 1 | `void set(Household c, double perHousehold)` _(in HouseholdBalance.Stock)_ |  |
| 1933 | 1 | `default boolean notAChildsToClaim()` _(in HouseholdBalance.Stock)_ | A stock an orphan never claims from the pool (HS1's review): a debt, a loan or a car - no credit, no licence. |
| 1935 | 1 | `default int securityCompany()` _(in HouseholdBalance.Stock)_ | The share holding whose distribution this basis follows, or -1 for another stock. |
| 1936 | 1 | `default int securityPart()` _(in HouseholdBalance.Stock)_ |  |
| 1937 | 1 | `default boolean lossStock()` _(in HouseholdBalance.Stock)_ |  |
| 1939 | 1 | `default boolean borrowerStatus()` _(in HouseholdBalance.Stock)_ | Borrower status ends with the borrower; an estate settles the debt separately. |
| 1941 | 1 | `default double bankruptPosition(Household c)` _(in HouseholdBalance.Stock)_ | A charged-off household leaves with no card debt or active card status. |
| 1942 | 1 | `default int custodyKind()` _(in HouseholdBalance.Stock)_ |  |
| 1943 | 1 | `default int bondId()` _(in HouseholdBalance.Stock)_ | 1 USD, 2 cars, 3 city paper |
| 1953 | 152 | `private java.util.List<Stock> stocks(int[] named)` | Every stock a household carries, in the order followThePeople() moves them and foldEmptyCells() folds them. |
| 2122 | 6 | `private void memories(java.util.List<Stock> stocks)` | What a household remembers and takes with it when it changes cell (PH1), carried as its stocks are and never a holding: the year's investment income its food assistance is judged on, and the most it may owe on the ban... |
| 2130 | 8 | **type** `private record Memory(ToDoubleFunction<Household> read, java.util.function.ObjDoubleConsumer<Household> wri...` | One of memories(): whether it is an allowance of debt, which ends with the household, a child never claims and a charged-off household leaves without. |
| 2132 | 1 | `public double get(Household c)` _(in HouseholdBalance.Memory)_ |  |
| 2133 | 1 | `public void set(Household c, double v)` _(in HouseholdBalance.Memory)_ |  |
| 2134 | 1 | `public double bankruptPosition(Household c)` _(in HouseholdBalance.Memory)_ |  |
| 2135 | 1 | `public boolean borrowerStatus()` _(in HouseholdBalance.Memory)_ |  |
| 2136 | 1 | `public boolean notAChildsToClaim()` _(in HouseholdBalance.Memory)_ |  |

### the last sale, carried with its people (PH1) (lines 2139-2405)

| line | len | member | says |
|---:|---:|---|---|
| 2142 | 1 | `private static double[] meal(Household c)` | The figures of a meal, per household of the cell: the people a last sale measured, those who went short at it, and those who would have at full shelves. |
| 2144 | 1 | `private static void meal(Household c, double[] v)` |  |
| 2157 | 5 | `private static void carryMeal(double[] into, Household from, double households, double room)` | Adds the meals of households leaving a cell to `into`, in people: those still there of a household that grew smaller, each at its outcome. |
| 2164 | 3 | `private static void shareOf(double[] meal, double people, double room)` | A meal of `people`, cut to the ones there is room for. |
| 2169 | 5 | `private static void addMeal(Household c, double before, double now, double[] brought)` | Puts the meals brought, in people, with a cell's own: `before` households of it, `now` with the ones who came. |
| 2176 | 18 | `private void poolMeals(double[] fresh, double[] before, SecurityRoute route)` | The meals the pool moves (the reshuffles no flow explains), by the savings' own route: released at the average, claimed by grown-ups, nothing with a newcomer. |
| 2196 | 51 | **type** `private final class SecurityRoute` | One existing row/city routing calculation shared by every component of each security. |
| 2201 | 26 | `SecurityRoute(double[] fresh, double[] before, Stock stock)` _(in HouseholdBalance.SecurityRoute)_ |  |
| 2227 | 19 | `void move(double[] fresh, double[] before)` _(in HouseholdBalance.SecurityRoute)_ |  |
| 2247 | 1 | `private static double[] security(Household h, int c)` |  |
| 2248 | 3 | `private static void security(Household h, int c, double[] v)` |  |
| 2251 | 18 | `private boolean spreadSecurity(int company, double[] amount, int group)` |  |
| 2281 | 3 | `private void followThePeople(double[] fresh, double[] buffer, Plan plan)` | Moves every stock with the people, then sets every cell's count. |
| 2285 | 120 | `private void followThePeople(double[] fresh, double[] buffer, Plan plan, boolean quote)` |  |

### POSITIVE WEIGHTED HOUSEHOLDS OWN THEIR POSITIONS (RES3) (lines 2406-2523)

| line | len | member | says |
|---:|---:|---|---|
| 2434 | 1 | `int foldEmptyCells()` | Clears ownerless positions while preserving every positive weighted owner. |
| 2436 | 31 | `private int foldEmptyCells(java.util.List<Stock> stocks)` |  |
| 2475 | 36 | `private boolean spread(Stock s, double amount, int group)` | One stock's amount onto the cells that are not empty, in one stock group (or the whole city, for -1): pro rata to what each holds of it, or by households when none holds any. |
| 2516 | 4 | `boolean holdsAnything(Household c)` | True when the cell holds any stock at all, including a positive fractional owner. |
| 2522 | 1 | `public int getCellsFolded()` | Ownerless cells whose remaining weighted positions were folded this month. |

### MONEY FOLLOWS PEOPLE (HS1, 2026-11-18) (lines 2524-2691)

| line | len | member | says |
|---:|---:|---|---|
| 2633 | 8 | `public void setFlows(PopulationCohorts cohorts)` | Hands the month's flows to the next census (HS1), from the pyramid's own month: the shares of the adults who retired and of the seniors who aged on, of each band who died, the share of every band the month's net migra... |
| 2643 | 4 | `void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder, double leave, double evictedLeft)` | The same, by hand: for a harness that causes one flow at a time. |
| 2653 | 15 | `void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder, double leave, double evictedLeft...` | ...and with the stages' own (HS2): the share of the established who retire, and of the young who turn 35 and move up to the established cell of their shape and tier. |
| 2669 | 1 | `private static double clampShare(double s)` |  |
| 2672 | 1 | `public double[] flowsToSave()` | The month's flows waiting for the next census, in FLOW_ slot order: for the save. |
| 2675 | 5 | `public void restoreFlows(double[] saved)` | ...and back; null or short (a save from before HS1, or HS2's nine slots) leaves none waiting: the first census back moves money by the pool alone. |
| 2682 | 1 | `public double getFlowHouseholds(int kind)` | Households, by the flow's kind (RETIRING and the rest), that the last census's flows carried out of the cells they left. |
| 2684 | 1 | `public double getFlowSavings(int kind)` | ...and the savings they carried with them. |
| 2686 | 1 | `public double getEstateRepaid()` | The last census's estates: what they repaid the bank, what was written off, and the savings the heirs were handed. |
| 2687 | 1 | `public double getEstateWrittenOff()` |  |
| 2688 | 1 | `public double getEstatePassed()` |  |
| 2690 | 1 | `public double getPoolSavings()` | Savings the census's pool moved between cells at the last census: what no flow explained. |

### the retired's money against the working's (HS1) (lines 2692-3334)

| line | len | member | says |
|---:|---:|---|---|
| 2700 | 1 | `public double getRetiredToWorkingNetWorth()` | Every retired household's net worth, per household, over a working household's. |
| 2702 | 3 | `public double getSeniorsAloneToWorkingNetWorth()` | The seniors living alone, the same way: the cell the study found poorest. |
| 2706 | 3 | `public double getElderCouplesToWorkingNetWorth()` | The elder couples, the same way. |
| 2710 | 15 | `private double netWorthOver(java.util.function.Predicate<Household> which)` |  |
| 2727 | 12 | **type** `private static final class Move` | One flow out of a cell: households out of `from`, into `to` (a cell), or out of the city, or an estate to `tier` - to the heirs' adult stage there first, `heirs` (HS2; -1 for either). |
| 2731 | 3 | `Move(int kind, int from, int to, int tier, double out, double in)` _(in HouseholdBalance.Move)_ |  |
| 2734 | 4 | `Move(int kind, int from, int to, int tier, int heirs, double out, double in)` _(in HouseholdBalance.Move)_ |  |
| 2744 | 5 | **type** `private static final class Plan` | The month's flows, planned off the households coming in: the moves, and every cell's households after them. |
| 2747 | 1 | `Plan(double[] after)` _(in HouseholdBalance.Plan)_ |  |
| 2758 | 85 | `private Plan planFlows(ToDoubleBiFunction<FamilyStructure, PayTier> census, boolean useUp)` | The month's flows as moves between cells, struck off each cell's households coming into the month and the flows setFlows() handed on - used up only for the month itself (useUp), so the account fees struck before it re... |
| 2851 | 11 | `private void dying(Plan plan, int i, double h, double share, PayTier tier)` | The band's dead in one cell: in a couple, one of them, and the household goes whole to the alone cell of its row and tier - the survivor keeps everything; otherwise an estate, their share of the household, to the form... |
| 2870 | 7 | `private static int heirsOf(Household c)` | The adult stage an estate goes to first, in the dead's own tier (HS2): a retiree's to the established, their children's age; an established adult's to the young, theirs; a young adult's to the established, their paren... |
| 2879 | 9 | `private void into(Plan plan, int kind, int i, double households, int grownUps, double[] shares, PayTier tier)` | People going on to the shapes of a band at the tier they left: `households` of cell i, each `grownUps` people, split by the shapes' shares. |
| 2890 | 13 | `private int aloneOf(Household c)` | The alone cell a couple's survivor goes to, in its row and tier: the senior or elder alone, a single adult, or a single parent where there were children. |
| 2910 | 28 | `private double[] shapeShares(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] b0, AgeBand band)` | The shares of a band's people that go to each retired shape holding the band: by the census's own growth in the shape this month, by its grown-ups where nothing grew, by the census where it holds nobody yet, and to th... |
| 2948 | 99 | `private double[] carryTheFlows(Plan plan, java.util.List<Stock> stocks, double[] left, int loanSlot, boolean quote)` | Carries the plan's money (see the banner above): every outflow at its cell's average coming in, then every inflow, then the estates. |
| 3054 | 46 | `private void passOn(double[] e, PayTier tier, AdultStage heirs, double[] b, java.util.List<Stock> stocks, double[] left, boolea...` | An estate, in kind, to the working households of the tier by grown-ups - those of the heirs' adult stage first (HS2), then the tier's either - with none, the city's; with none at all (no heir after the flows), out wit... |
| 3102 | 8 | `private boolean hasHeir(PayTier tier, AdultStage heirs, double[] counts)` | Whether a cell inherits in a pass of passOn(): 0 the tier's heirs' stage, 1 the tier's, 2 the city's working households. |
| 3110 | 6 | `private static boolean heirOf(Household c, double households, int pass, PayTier tier, AdultStage heirs)` |  |
| 3131 | 32 | `private double[] carryGraduatesLoans(double[] before)` | The graduates' student loans, handed to the working families before the census moves anything. |
| 3177 | 3 | `private static int poolWeight(Household c, Stock stock)` | What a household of a cell weighs in the pool: its grown-ups, and a cell with none (the orphans) by its people (OH1). |
| 3193 | 137 | `private double moveStock(Stock stock, double[] fresh, double[] before, double[] arrival)` | One stock through the pool: released by the cells that shrank at their own average, claimed by the cells that grew - within the row first, then across the city - and what nobody claimed returned. |
| 3333 | 1 | `public double getSharesTakenAway(int company)` |  |

### THE CARS (2026-09-16) (lines 3335-3413)

### AND THEY BORROW FOR IT (2026-09-17) (lines 3414-3498)

### THE SECOND-HAND MARKET (2026-09-17) (lines 3499-3701)

| line | len | member | says |
|---:|---:|---|---|
| 3573 | 1 | `public double getCarsTakenAway()` |  |
| 3576 | 1 | `public double totalCars()` | Every car in the city. |
| 3589 | 7 | `public double[] commuteWorkersByRow()` | The working cells' commuters by row: households times grown-ups. |
| 3598 | 9 | `public double[] commuteCarsByRow()` | ...and the cars they hold by row, at most one per grown-up: households times the lesser of the two. |
| 3609 | 6 | `public double captiveShare()` | The share of those commuters with no car of their own; 1 with no commuters. |
| 3617 | 4 | `public double carsPerHousehold()` | Cars per household, 0 to 1 - what the road reads. |
| 3632 | 12 | `public double wearOutCars()` | Fifteen years on, every car in the city is scrapped. |
| 3655 | 18 | `public double creditScrappedCars(double total)` | What the Scrap Yards paid for the steel in the cars scrapped this month (0.7.123, batch I4; OldMetal): into savings, each cell its share by the cars it scrapped at the month's top (wearOutCars()) - by households where... |
| 3695 | 6 | `public double carsWanted(double price, double ceiling)` | What the households would buy this month at this price, before the market says how many there are. |

### WHOLE CARS, AND WHY THE FLOOR IS LOAD-BEARING (2026-09-16) (lines 3702-3892)

| line | len | member | says |
|---:|---:|---|---|
| 3734 | 49 | `private double wantOf(int i, double price, double ceiling)` | What one cell would buy this month, in whole cars. |
| 3797 | 3 | `public double takeCars(double units, double price, double ceiling)` | Hands out the cars the market actually had, pro rata over who wanted them, and takes the money out of savings. |
| 3830 | 62 | `public double takeCars(double units, double price, double wantPrice, double ceiling)` | Hands out the cars a draw sized at one price brought in at another: each household's want read at {@code wantPrice}, the price the draw was sized at, and its bill at {@code price}, what the draw cost. |

### the second-hand market (lines 3893-3957)

| line | len | member | says |
|---:|---:|---|---|
| 3944 | 13 | `private double offerOf(int i, double floorPrice)` | What one cell would put up for sale this month, in whole cars. |

### GROCERIES AT A PRICE, AND FOOD ASSISTANCE (0.7.43) (lines 3958-4147)

| line | len | member | says |
|---:|---:|---|---|
| 4022 | 1 | `public void setSatiationPrice(double price)` |  |
| 4023 | 1 | `public double getSatiationPrice()` |  |
| 4025 | 3 | `public void setFoodAssistance(double share)` |  |
| 4028 | 1 | `public double getFoodAssistance()` |  |
| 4031 | 1 | `public double getFoodAssistancePaid()` | What the treasury paid toward the groceries at the last sale: every voucher, up to the baskets got at the price charged. |
| 4034 | 1 | `public double getFedByAssistance()` | ...and the baskets that bought, at the price charged. |
| 4041 | 8 | `public double groceryDemandOf(Household c, double price)` | What one of these households would buy at this price, in baskets: the curve in the banner. |
| 4051 | 5 | `public double groceriesWanted(double price)` | What the city's households would buy at this price, in baskets: every cell's demand times its households. |
| 4058 | 5 | `public double groceriesNeeded()` | The baskets the city's households need, one a head: what the demand is a share of. |
| 4079 | 18 | `public void allocateGroceries(double sold, double pAlloc, double pCharged)` | Hands out the baskets the shops sold, and pays the vouchers on them. |
| 4104 | 3 | `public double foodAssistanceFor(Household c, double price)` | The voucher one of these households holds at this shelf price: the dial's share of its baskets at the price, when they would take more than FOOD_ASSISTANCE_MEANS_SHARE of what it has after its fixed bills and its inve... |
| 4109 | 8 | `double foodAssistanceFor(Household c, double price, double share)` | ...at a dial of the caller's: the Policy tab's preview (PolicyPreview.foodAssistanceAt()). |
| 4125 | 8 | `public double foodAssistanceAt(double share, double price)` | What the vouchers would have paid at the last sale at another dial: each eligible household's voucher at that share, up to the baskets it got at the price - the same rule allocateGroceries() pays by, against the baske... |
| 4135 | 5 | `public double householdsEligibleForFoodAssistance(double price)` | Households whose baskets would take more than FOOD_ASSISTANCE_MEANS_SHARE of their means at this price: who a voucher would go to. |
| 4142 | 5 | `public double[] foodAssistanceByRow()` | What the treasury paid toward each row's groceries at the last sale, row by row: the cells that were paid, summed. |

### who goes without, read for the screens (0.7.45) (lines 4148-4192)

| line | len | member | says |
|---:|---:|---|---|
| 4154 | 7 | **type** `public record GroceryRow(int row, double need, double asked, double got, double households, double eligible...` | The baskets one row of households needed at the last sale, asked for at the price, and got; its households, those a voucher would go to at a price, and those a voucher was paid to. |
| 4157 | 1 | `public double gotShare()` _(in HouseholdBalance.GroceryRow)_ | Baskets got per basket needed: 1 is fed. |
| 4159 | 1 | `public double askedShare()` _(in HouseholdBalance.GroceryRow)_ | Baskets asked for at the price per basket needed: under 1 is priced out. |
| 4163 | 17 | `public GroceryRow[] groceriesByRow(double price)` | Every row's groceries at the last sale, with who a voucher would go to at this price (ROWS order). |
| 4182 | 5 | `public double getHouseholdsAssisted()` | The households a voucher was paid to at the last sale. |
| 4189 | 3 | `public double foodAssistanceBasketsAt(double share, double price)` | The baskets the vouchers would have paid for at the last sale at another dial: foodAssistanceAt() at the price, in baskets. |

### THE LUXURY COUNTER (2026-09-17) (lines 4193-4293)

| line | len | member | says |
|---:|---:|---|---|
| 4220 | 4 | `public double luxuriesWanted(double price)` | What the city's households would buy at this price, in whole pieces. |
| 4226 | 5 | `private double luxuryBudget()` | What the city's households would put over a counter, in money. |
| 4242 | 7 | `private double luxuryBudgetOf(Household c)` | What one cell would buy, in whole pieces. |
| 4263 | 30 | `public double takeLuxuries(double units, double price)` | Hands out the pieces the shops actually had, pro rata over who wanted them, and takes the money out of savings. |

### THE TABLE (2026-09-18) (lines 4294-4594)

| line | len | member | says |
|---:|---:|---|---|
| 4312 | 16 | `public double mealsWanted(double price)` | What the city's households would eat out at this price, in whole meals. |
| 4330 | 5 | `private double mealBudget()` | What the city's households would put on a table, in money. |
| 4349 | 7 | `private double mealBudgetOf(Household c)` | What one cell would spend eating out. |
| 4368 | 28 | `public double takeMeals(double meals, double price)` | Hands out the meals the kitchens actually served, pro rata over who wanted them, takes the money out of savings and REMEMBERS THE MEALS. |
| 4404 | 4 | `public void clearMealsBought()` | The month starts with no meals bought (FW6, 2026-10-25). |
| 4410 | 1 | `public double getMealsEaten()` | Meals the city ate out in the month the hunger measure just read. |
| 4413 | 1 | `public double getMealsBought()` | Meals the households ate out this month. |
| 4416 | 1 | `public double getMealSpend()` | ...and what they paid for them. |
| 4421 | 4 | `public void clearLuxuriesBought()` | ...and none of the pieces (FW6, 2026-10-25): see clearMealsBought(), and the counter's shop(). |
| 4427 | 1 | `public double getLuxuriesBought()` | Pieces the households took this month. |
| 4430 | 1 | `public double getLuxurySpend()` | ...and what they paid for them. |
| 4433 | 1 | `public double getLuxuryWant()` | What every household in the city would like to put over a counter this month. |
| 4436 | 5 | `public double carsOffered(double floorPrice)` | What the city's households would put up for sale at this floor. |
| 4464 | 72 | `public double clearUsedCars(double newPrice, double ceiling)` | Clears the month's second-hand market: strikes a price, moves the cars that find a buyer, and pays the households that sold them. |
| 4541 | 1 | `public double getUsedCarsOffered()` | Cars put up for sale this month, whether or not anybody took them. |
| 4544 | 1 | `public double getUsedCarsTraded()` | ...and the ones that found a buyer. |
| 4547 | 1 | `public double getUsedCarPrice()` | What they went for. |
| 4560 | 3 | `public double getUsedCarShare()` | ...as a share of what a NEW one cost the month it was struck, which is the only honest denominator and is between USED_CAR_FLOOR and USED_CAR_CEILING by construction. |
| 4565 | 1 | `public double getUsedCarSpend()` | What the buyers paid, all in. |
| 4571 | 1 | `public double getUsedCarsFinanced()` | ...and what of that a lender advanced, which the bank has to be told about in the same month. |
| 4574 | 1 | `public double getUsedCarLoanFees()` | ...and the bank's fee on that, added to what the buyers owe (0.7.7). |
| 4581 | 1 | `public double getCarsBought()` | Cars the households actually took this month. |
| 4588 | 1 | `public double getCarsFinanced()` | ...and what of that a lender advanced, which the bank has to be told about in the same month or the money audit sees a pool fall for no reason. |
| 4591 | 1 | `public double getCarLoanFees()` | ...and the bank's fee on it, added to what the buyers owe rather than paid (0.7.7). |

### THE MARKET (lines 4595-4663)

| line | len | member | says |
|---:|---:|---|---|
| 4608 | 6 | `public void setMarket(Exchange exchange, Equity register, Bank bank)` |  |
| 4620 | 15 | `private void rebuildLiquidity()` | The waterfall's two sales, in one object: the city's paper to the bank's desk first (0.7.1), then shares on the exchange. |
| 4642 | 1 | `Household[] cellsForMarket()` | The cells, for the exchange and the bond market to post their orders from (0.7.12 round 2: each household type is its own participant). |
| 4645 | 5 | `public void splitShares(int company, double k)` | A split or consolidation: every household's count of the company by the factor. |
| 4652 | 4 | `public double marketValueOfShares()` | What the households' shares are worth at the exchange's price - the last trade on each book, or fair value before one. |
| 4658 | 5 | `public double totalSold()` | What the households raised this month selling shares to cover the shop. |

### THE WORLD'S PAPER (lines 4664-4681)

### THE ROUNDING FLOOR, AND WHY IT IS SEEDED (2026-09-16) (lines 4682-4880)

| line | len | member | says |
|---:|---:|---|---|
| 4718 | 3 | `public void seedConstants(double unit)` | Re-seeds the floor at a given unit. |
| 4738 | 1 | `boolean owes(Household c)` | WHETHER A CELL OWES ANYTHING, READ AT THE SAME FLOOR (0.7.12 round 6). |
| 4741 | 6 | `public double debtFreeShare(Household c)` | Share whose cash may buy investments: cards/exclusion belong to their holders, not every neighbour (HC1). |
| 4751 | 3 | `public void setExchangeRate(double localPerUsd)` |  |
| 4755 | 1 | `public double getExchangeRate()` |  |
| 4761 | 1 | `static double foreignCouponUsd(double dollars, double worldRate)` | The existing foreign coupon is paid home; the USD principal stays abroad. |
| 4775 | 71 | `public void investAbroad(double depositRate, double worldRate, double rate)` | Every household decides where to keep its idle money: what is past the cushion goes abroad towards the target share, a little a month; what is abroad comes home when the target falls. |
| 4848 | 5 | `public double totalAbroadUsd()` | Dollars every household holds abroad. |
| 4855 | 1 | `public double totalAbroadValue()` | ...worth this much at home, at the month's rate. |
| 4858 | 5 | `public double getSentAbroad()` | Sent abroad this month, all households, local money. |
| 4865 | 5 | `public double getBroughtHome()` | Brought home this month - to keep to the target or to eat - all households, local money. |
| 4872 | 5 | `public double getForeignInterest()` | What the world paid the households this month, rolled abroad. |
| 4879 | 1 | `public double getAbroadTakenAway()` | Dollars that left with the households that left this month. |

### THE CITY'S PAPER, AT HOME (0.7.1) (lines 4881-5130)

| line | len | member | says |
|---:|---:|---|---|
| 4934 | 4 | **type** `public interface PaperDesk` | Where the households' paper is sold, for what, and what it does to the paper on the other side. |
| 4936 | 1 | `void buy(double face, double cash, double heldBefore)` _(in HouseholdBalance.PaperDesk)_ | The desk buys face / heldBefore of the opening household book for this much cash. |
| 4941 | 4 | `public void setPaperDesk(PaperDesk desk)` |  |
| 4956 | 3 | `public void setPaperRatio(double ratio)` |  |
| 4960 | 1 | `public double getPaperRatio()` |  |
| 4973 | 3 | `public void setSpendFactor(double factor)` |  |
| 4978 | 1 | `public double getSpendFactor()` | The factor the last plan was struck at. |
| 4981 | 1 | `public double totalPaper()` | Every cell's paper, at face - DebtManager.householdPrincipal() from the other side. |
| 4984 | 1 | `public double marketValueOfPaper()` | ...at this month's market value. |
| 4987 | 5 | `public double totalPaperSold()` | Sold to the desk this month, all households, in cash. |
| 4994 | 5 | `public double totalPaperIncome()` | Coupons and principal the city paid the households on their paper this month. |
| 5000 | 3 | `private boolean mayBuyPaper(Household c)` |  |
| 5004 | 3 | `private double spareFor(Household c)` |  |
| 5009 | 5 | `public double spareForPaper()` | What every eligible household could put into paper: savings past the cushion, in total. |
| 5021 | 17 | `public double buyAtIssue(double cash, double facePerCash)` | The households buy at issue: this much cash in total, from each eligible cell pro rata to what is past its cushion, for this much face per dollar. |
| 5040 | 3 | `private double paperWeight(Household c, double total)` | Pro rata to the paper held: what a dollar of face in the households' book is spread as, cell by cell. |
| 5045 | 13 | `public void creditPaperCoupon(double total)` | A coupon on the households' share, into savings and the month's investment income, pro rata to the paper. |
| 5060 | 13 | `public void creditPaperPrincipal(double face)` | Principal on their share, into savings with the paper down by the same, pro rata. |
| 5081 | 10 | `public void creditPaperBuyback(double face, double price)` | A bond bought back: this much of their face off the paper, this much of the price into savings, pro rata. |
| 5093 | 10 | `private double sellPaperToDesk(Household c, double needPer)` | One cell sells to the desk for up to needPer a household. |
| 5113 | 17 | `public double sellPaperForSpread(double bookYield, double depositRate)` | THE SPREAD HAS GONE: when the households' paper yields no more than the bank pays savers, the target for it is nothing, and they sell a little a month - HOME_SPEED of it, the pace the dollars abroad come home at - int... |

### THE BUSINESSES' BONDS, AT HOME (0.7.12) (lines 5131-5396)

| line | len | member | says |
|---:|---:|---|---|
| 5148 | 4 | `public void setBondMarket(BondMarket market)` |  |
| 5161 | 3 | `public void setBondRatio(double ratio)` |  |
| 5165 | 1 | `public double getBondRatio()` |  |
| 5169 | 1 | `public double getBondsTakenAway()` |  |
| 5172 | 1 | `public double totalBonds()` | Every cell's bonds, at face: the households' face in every bond. |
| 5175 | 1 | `public double marketValueOfBonds()` | ...at this month's value. |
| 5178 | 5 | `public double totalBondsSold()` | Sold this month, in cash, and the coupons and principal received. |
| 5184 | 5 | `public double totalBondIncome()` |  |
| 5191 | 1 | `public double getBonds(int row)` | One row's bonds, per household of the row. |
| 5194 | 5 | `public double bondFaceHeld(int id)` | Every cell's face in one bond, together. |
| 5201 | 7 | `public Household cellByKey(String key)` | The cell with this key, or null - from an index built once, because the markets ask on every fill. |
| 5211 | 1 | `public double bondSpare()` | What every eligible household could put into bonds: savings past the cushion - the city's paper's rule. |
| 5214 | 1 | `public double bondSpare(Household c)` | ...one cell's, every household of it: nothing for a cell that may not buy (the city's paper's eligibility). |
| 5223 | 19 | `public double payForBonds(int id, double cash, double face)` | A new issue's households' part, at issue: this much cash out of every eligible cell's savings past its cushion, pro rata, for this much face of the bond, which each cell holds in the same proportion. |
| 5254 | 30 | `public double creditBondCoupons(java.util.Map<String, Double> dueByCell)` | THE MONTH'S COUPONS, to the cells that held the bonds at the record date (BondMarket.strikeCoupons()): into savings and the month's investment income. |
| 5286 | 13 | `public double creditBondPrincipal(int id)` | One bond's principal at maturity: every cell paid its own face of it, into savings, and the bond gone from it. |
| 5306 | 14 | `public void writeDownBonds(java.util.Collection<Integer> ids, double keep)` | A default on one issuer's bonds together: every cell's face of each down to this share, and its total recounted once - a slice writes an issuer's bonds down every month it is past the curve's floor, and a recount per ... |
| 5322 | 12 | `public double writeDownBonds(int id, double keep)` | A default on one bond: every cell's face of it down to this share. |
| 5338 | 10 | `public java.util.Map<String, java.util.Map<String, Double>> bondsByCellToSave()` | Every cell's bonds, per household, by the cell's key and the bond's id: the save's (0.7.12 round 2). |
| 5354 | 16 | `public void restoreBondsByCell(java.util.Map<String, java.util.Map<String, Double>> saved)` | ...back, by name: a cell this build does not have is dropped, as the cell arrays' rule is, and a bond id that does not parse is skipped. |
| 5381 | 15 | `public void claimPooledBonds(java.util.Map<Integer, Double> poolById)` | A SAVE FROM ROUND 1 held the households' bonds as one pool, each cell with a claim on it at face (Household.bonds): the pool is handed to the cells by those claims - every bond's households' face split across the cell... |

### the people outside the families (lines 5397-5471)

| line | len | member | says |
|---:|---:|---|---|
| 5400 | 1 | `public double getEvicted()` | Out-of-work households that lost their home this month. |
| 5403 | 1 | `public double totalStudentBorrowed()` | Student loans drawn this month, all students - the treasury's money out. |
| 5406 | 1 | `public double totalStudentRepaid()` | ...and repaid by graduates, the treasury's money back: principal, which is what the journal's line carries. |
| 5409 | 1 | `public double totalStudentInterest()` | ...and the interest the graduates paid on top of it this month: the treasury's revenue. |
| 5412 | 3 | `public double studentInterestAt(double annualRate)` | What a month's interest would come to at an annual rate, on the balances that are charged it - for a screen previewing a rate. |
| 5417 | 1 | `public double totalStudentDebt()` | What every household owes the treasury in student loans. |
| 5420 | 3 | `public double totalGraduateDebt()` | ...and the part of it that is in repayment: the graduates' balances, which the rate is charged on. |
| 5425 | 1 | `public double getStudentDebtTakenAway()` | Student loans that left the city with graduates who left. |
| 5446 | 1 | `public void setGraduates(double people)` | THE GRADUATES LEAVE THE STUDENT BODY WITH THEIR LOANS. |
| 5449 | 1 | `public double getLastGraduated()` | Students who left the student body with what they carried, at the last month's census. |
| 5452 | 1 | `public double getGraduating()` | The students who finished and wait for the next census to carry their loans (setGraduates()). |
| 5463 | 1 | `public double[] graduatesToSave()` | ...AND BOTH ACROSS A SAVE (0.7.63). |
| 5466 | 5 | `public void restoreGraduates(double[] saved)` | ...and back; null, a save from before 0.7.63, leaves both at nothing, as every load until then did. |

### what the bank is owed (lines 5472-5656)

| line | len | member | says |
|---:|---:|---|---|
| 5475 | 1 | `public double getWrittenOff()` | Written off this month, which is the bank's loss. |
| 5478 | 1 | `public double getSeizedAtBankruptcy()` | What the month's bankrupt households' savings repaid the bank with, before the rest was written off (HL1): already in totalRepaid(). |
| 5481 | 1 | `public double getTakenAway()` | Savings that left the city with the households that left. |
| 5484 | 1 | `public double getArrivedWith()` | What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. |
| 5487 | 1 | `public double getUnfunded()` | Bills the sellers booked in full and the households could not fund, this month, summed over the households (HL1: an open fault, named for HL2). |
| 5490 | 1 | `public double getUnsettledIncome()` | Income the month's rows were handed with no positive recipient weight (HL1 reconciliation). |
| 5493 | 1 | `public double getUnsettledFees()` | Fees the month's rows were billed that no settled cell was charged (HL1: an open fault, named for HL2). |
| 5496 | 1 | `public double getUnsettledShopping()` | Shopping the month's rows were billed for that no settled cell paid (HL1: an open fault, named for HL2). |
| 5499 | 1 | `public double getUnsettledRent()` | Rent booked without a positive household recipient (HL1 reconciliation). |
| 5502 | 1 | `public double getLastParkingBilled()` | RES4: the parking the month's settled cells were billed: Real Estate's bays let plus the common accounts' receipts. |
| 5505 | 1 | `public void restoreParkingBilled(double saved)` | RES4: the month's parking bill put back from a save (REV-RES4); a save without it reads 0, as does a figure that is not finite or is negative. |
| 5508 | 1 | `public double getCensusStranded()` | Savings the census left in a pool nobody is handed (HL1: an open fault, named for HL2). |
| 5511 | 1 | `public double getCensusCreated()` | Savings the census made, a growing cell with no grown-ups keeping its per-household savings on more households (HL1: an open fault, named for HL2). |
| 5514 | 1 | `public double getBankrupt(int row)` | Households discharged this month, and the share of them leaving the city. |
| 5515 | 1 | `public double getLeavingCity()` |  |
| 5518 | 3 | **type** `public record BankruptcyDepartures(double[] ages, double[] stages)` | The actual source families, rather than a city-wide average household size. |
| 5519 | 1 | `public double people()` _(in HouseholdBalance.BankruptcyDepartures)_ |  |
| 5523 | 28 | `public BankruptcyDepartures prepareBankruptcyDepartures(PopulationCohorts cohorts)` | Bound one source-preserving departure plan to the people still alive this month. |
| 5553 | 9 | `public BankruptcyDepartures limitBankruptcyDepartures(BankruptcyDepartures plan, double admitted)` | Migration may cap total departures; apply that same cap to every source and its cash. |
| 5564 | 1 | `public boolean isLockedOut(int row)` | True when any cell of the row the bank has stopped lending to is still locked out. |
| 5567 | 7 | `public int getLockout(int row)` | Legacy row indicator: a shut-out share exists; the actual position is Household.shutOut(). |
| 5576 | 1 | `public double bookOwed()` | Everything the households owe the bank. |
| 5585 | 21 | `void censusOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census)` | The census alone (HS1): the month's flows used up, the pool, the fold - no month settled and nobody arriving with a buffer, so a harness reads what the people carried to the cent (HouseholdFlowCheck). |
| 5623 | 33 | `public void planOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] rowDisposable, double rentPerHousehold, doub...` | The plan alone, without settling a month. |

### reading (lines 5657-5790)

| line | len | member | says |
|---:|---:|---|---|
| 5660 | 1 | `public double getSpendingCapacity()` | What the shops can sell next month, in money. |
| 5663 | 1 | `public double getWantedSpend()` | What they would spend if money were no object - the demand behind the cap. |
| 5666 | 1 | `public double getSubsistence(int row)` | One basket a head, per household of the row: what going short is measured against. |
| 5679 | 12 | `public double[] plannedShare()` | The share of each row's groceries, for splitting what retail actually sold back across the rows. |
| 5700 | 10 | `private void countHunger()` | The hungry, on the census the month settles (PH1): each cell's people at the last sale as they lived it, whichever cell they bought from, out of the people it measured. |
| 5716 | 1 | `public boolean isHungerMeasured()` | Whether the last sale measured anybody who is here: without one the hunger has no reading (a city's first month, or a city of newcomers alone), and no screen may say that everybody eats. |
| 5724 | 3 | `public double getHungerRate()` | Share of the people the last sale measured who went short of food, 0-1. |
| 5728 | 1 | `public double getHungryPeople()` |  |
| 5736 | 3 | `public double getHungerPricedOut()` | Of getHungerRate(), the share of the city short of a basket that could not afford one at the price - the money half, at full shelves - and the share the shelves left short (0.7.45): the two add to the rate. |
| 5741 | 1 | `public double getHungerShortOfStock()` | ...and the rest of it: the shelves ran short. |
| 5752 | 1 | `public double getHungryAtFullShelves()` | Of getHungryPeople(), the ones who would have gone hungry even with the shelves full: the baskets they asked for at the price (0.7.43; their own plan until then), every one handed over, came up short of a basket - the... |
| 5764 | 1 | `public double getDeliveredShare()` | The share of what households asked for at the price (0.7.43; what they planned to buy until then) that the shops could hand over - and therefore which of the two hungers is biting. |
| 5777 | 13 | `public void creditDepositInterest(double total)` | Interest the bank paid on what these households have saved. |

### THEFT (2026-09-11) (lines 5791-5869)

| line | len | member | says |
|---:|---:|---|---|
| 5810 | 16 | `public double takeFromSavings(double total)` | Takes up to `total` from the households' savings, each cell in proportion to what it has saved. |
| 5840 | 8 | `public double creditableWeight(double[] weight)` | Of a weight per cell, in the cells' order, the part creditByWeight would pay: the cells with households in them (HS2, 2026-11-19). |
| 5855 | 11 | `public double creditByWeight(double total, double[] weight)` | Credits `total` to the cells in proportion to a weight per cell, in the cells' order - what the offenders' households took home. |
| 5868 | 1 | `public double getDepositInterest()` | What the bank paid the city's savers this month. |

### THE OFFER (lines 5870-6226)

| line | len | member | says |
|---:|---:|---|---|
| 5915 | 3 | `public static double cushion(Household c)` | The cushion itself, per household: SHARE_CUSHION_MONTHS of the larger of its take-home and its month's outgoings (Household.everyday: its recurring bills, then the basket and what income adds to it, the wealth term ap... |
| 5931 | 3 | `public static double spendingCushion(Household c)` | The cushion a household's spending leaves in the bank, per household: SHARE_CUSHION_MONTHS of its take-home, the rule cushion() had before ASH4, unchanged. |
| 5951 | 24 | `public double subscribe(int company, double offered, double price)` | Puts an offering to every household, and takes up what they will buy. |
| 5981 | 5 | `public double offeringMeans()` | What the households would put into an offering today, in all (REV-FC2b): subscribe()'s own weighing, cell by cell, of a share (SHARE_OF_EXCESS) of what a cell that may buy shares holds past SHARE_CUSHION_MONTHS of its... |
| 5988 | 9 | `private double offeringWant(Household c)` | One cell's want for an offering, as subscribe() weighs it: nothing for a cell that may not, or will not, buy. |
| 6020 | 3 | `public boolean grantFounders(int company, double shares)` | Hands out a company's founding shares to the people who founded it. |
| 6024 | 20 | `public boolean grantFounders(int company, double shares, double price)` |  |
| 6050 | 19 | `public double creditDividend(int company, double perShare)` | Pays every household its dividend, straight into its savings. |
| 6081 | 13 | `public double creditLendingFee(int company, double perShare)` | Pays every household the lending fee on the shares of one company it lends, per share it holds, straight into its savings (EM2): the world pays it for the shares it sold short, which the cells lend pro rata to what ea... |
| 6105 | 16 | `public double surrenderShares(int company)` | EVERY CELL GIVES UP ITS SHARES OF ONE COMPANY, for nothing: a failed bank's resolution (0.7.14; Equity.takeAllForCity() - the old owners are wiped out, CDIC). |
| 6123 | 5 | `public double sharesHeld(int company)` | Shares of this company the city's households hold between them. |
| 6130 | 5 | `public double totalDividends()` | What the households were paid in dividends this month. |
| 6138 | 1 | `public double getSavings(int row)` | ---- the row, per household of it: what the screens and the fixtures read ---- |
| 6141 | 1 | `public double getHouseholds(int row)` | Households this row was struck for - the multiplier on every per-row figure. |
| 6142 | 1 | `public double getDebt(int row)` |  |
| 6143 | 1 | `public double getAfterFixed(int row)` |  |
| 6145 | 1 | `public double getDisposable(int row)` | What one household of the row had to spend this month, from its own ledger (0.7.27: Policy's pension lines foot on it). |
| 6147 | 1 | `public double getFixedCosts(int row)` | ...and its rent, fees and interest: what came off that before the shop - the ledger's own, so the three foot. |
| 6148 | 1 | `public double getInterest(int row)` |  |
| 6164 | 14 | `public double disposableWithRowMoved(int row, double rowChange)` | What one household of a row would have had to spend with the row's income moved by `rowChange` (0.7.36, the Policy spec's M11): the move split across the row's cells by advanceMonth()'s own rule - splitIncome(), by ea... |
| 6178 | 1 | `public double getDrawn(int row)` |  |
| 6181 | 1 | `public double getUnfunded(int row)` | What this row wanted, could not fund, and did not get. |
| 6184 | 4 | `public boolean isCutOff(int row)` | True when the bank has stopped lending to any cell of this row - ceiling or lockout. |
| 6188 | 1 | `public double getBorrowed(int row)` |  |
| 6189 | 1 | `public double getRepaid(int row)` |  |
| 6190 | 1 | `public double getBanked(int row)` |  |
| 6191 | 1 | `public double getWant(int row)` |  |
| 6192 | 1 | `public double getPlanned(int row)` |  |
| 6193 | 1 | `public double getRate(int row)` |  |
| 6196 | 4 | `public boolean isGoingShort(int row)` | True when this row is buying less food than it wants. |
| 6202 | 1 | `public double totalSavings()` | City totals, for the headline lines on the screen. |
| 6203 | 1 | `public double totalDebt()` |  |
| 6204 | 1 | `public double totalInterest()` |  |
| 6213 | 4 | `public double averageRate()` | What the families' credit lines cost them this month on average: each cell's rate weighted by what it owes - the bank's household rate plus RISK_SLOPE for every month of income owed, capped at MAX_RATE (Household.sett... |
| 6219 | 1 | `public double totalBorrowed()` | New lending to families this month - the bank's money out the door. |
| 6222 | 1 | `public double totalRepaid()` | ...and what came back: the cells' repayments and the estates' (HS1, the dead's debt settled from their savings). |
| 6225 | 1 | `public double totalNetWorth()` | What every household in the city has, less what it owes. |

### saving (lines 6227-6855)

| line | len | member | says |
|---:|---:|---|---|
| 6247 | 44 | `public double[] toSaveArray()` | The row array an older build reads: ROWS*8+5 since 0.7.27 (ROWS*8+3 before), per household of the row. |
| 6392 | 3 | `public double totalEmergencyBills()` | The name of every cell, in the order toCellSaveArray() writes them. |
| 6396 | 1 | `public DebtStatistics.Snapshot debtStatistics()` |  |
| 6402 | 1 | `public void setCarAssetPrice(java.util.function.DoubleSupplier price)` | The city's current used-car mark, injected like its rent/census readers. |
| 6405 | 1 | `public void setAssetExchangeRate(java.util.function.DoubleSupplier rate)` | Closing exchange rate for valuing assets, distinct from the settlement's opening rate. |
| 6408 | 3 | `public double assets(Household c)` | The assets this model has: financial holdings and cars; owner homes arrive with HO1. |
| 6413 | 8 | `public double financialAssets(Household c)` | A cell's financial assets at this month's marks, per household (HC2). |
| 6422 | 5 | `public String[] cellKeys()` |  |
| 6429 | 47 | `public double[] toCellSaveArray()` | CELL_SLOTS per cell, in cellKeys() order, then the three city figures. |
| 6488 | 175 | `public boolean restoreCells(String[] keys, double[] saved, String[] savedCompanies)` | Puts the cells back, by name. |
| 6682 | 58 | `public void restore(double[] saved, ToDoubleBiFunction<FamilyStructure, PayTier> census)` | Puts a ROW array back, seeding every cell of the row with the row's position: the save from a build that kept the stocks per tier. |
| 6749 | 8 | `private void seedGroceries(Household c)` | The last sale's baskets for a household from a save before 0.7.43, which carries the money measure its hunger was struck on: its plan times the share the shops handed over, against subsistence - turned into baskets by... |
| 6759 | 1 | `public void restore(double[] saved)` | The row array alone, with no census: the cells wait for the plan to count them. |
| 6761 | 50 | `public void reset()` |  |
| 6818 | 36 | `public void redenominate(double scale)` | The households' stocks and this month's working, in the new unit. |

