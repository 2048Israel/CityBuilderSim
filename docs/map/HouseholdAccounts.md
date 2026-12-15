# HouseholdAccounts.java - 1,856 lines · 158 methods · 15 constants · model

`ham/citybuildersim/HouseholdAccounts.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The city's residents, treated as one household.
> 
> Every other participant in this economy had books before this: shops, mills,
> landlords, builders, the utilities, the city itself. The people did not, even
> though they are the largest single flow in the game - they earn every wage
> paid and they are the customer at the other end of every rent cheque and
> every till.
> 
> WHERE THE NUMBERS COME FROM
> 
> Nothing here is estimated or re-derived. Wages are the figure PopulationManager
> already computes for filled jobs; the wage tax is what the city already
> collects; rent and shopping are the two halves of consumption that
> NationalAccounts already measures, because the money households spend IS
> consumption. Building this account is a matter of putting existing figures on
> the other side of the ledger from the businesses that receive them.
> 
> WHAT IT IS FOR
> 
> It answers a question nothing else in the game could: can the people afford
> to live here? Retail spending is currently driven by how many residents there
> are rather than by what they earn - there is no budget constraint anywhere in
> the model - so households CAN be made to spend more than they take home, and
> that shortfall would be money appearing from nowhere. Now it is a visible
> negative line rather than an invisible one.
> 
> AND NOW, SEVEN SETS OF BOOKS
> 
> The note that used to sit here said splitting residents into income groups was
> "the obvious next step" and "a long way off". It is here: the city total, plus
> one statement per pay tier and one for the retired, who have no tier because
> they have no earner.
> 
> NOTHING IN THE SPLIT IS ESTIMATED, which is the only reason it is worth having.
> Wages come from the job mix by tier. The tax is the SAME banded calculation the
> city collects, split rather than re-derived. Rent is charged per resident at a
> uniform price, and shopping is driven by headcount, so allocating both by the
> people living in each tier's households is exact arithmetic rather than an
> apportionment.
> 
> That last point is also the finding. Income across the tiers varies about
> tenfold; rent and shopping per head do not vary at all, because nothing in the
> model lets what a household earns affect what it spends. So the poorest tier
> runs a deficit and the richest banks almost everything, and both are artefacts
> of a missing budget constraint rather than results. The screen says so.

**Uses:** [Household](Household.md) (30), [PayTier](PayTier.md) (25), [Statement](Statement.md) (16), [FamilyModel](FamilyModel.md) (15), [HouseholdJournal](HouseholdJournal.md) (13), [FamilyStructure](FamilyStructure.md) (12), [HouseholdFlow](HouseholdFlow.md) (9), [HouseholdBalance](HouseholdBalance.md) (6), [AdultStage](AdultStage.md) (2), [WorkingHousehold](WorkingHousehold.md) (2), [UnemployedHousehold](UnemployedHousehold.md) (2), [AgeBand](AgeBand.md) (2), [SocialSecurity](SocialSecurity.md) (1), [RetiredHousehold](RetiredHousehold.md) (1), [StudentHousehold](StudentHousehold.md) (1)

**Used by (39):** [BankCheck](BankCheck.md), [EducationCheck](EducationCheck.md), [FloorView](FloorView.md), [Forms1900Check](Forms1900Check.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdBooks](HouseholdBooks.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlow](HouseholdFlow.md), [HouseholdJournal](HouseholdJournal.md), [HousingCheck](HousingCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [OilCheck](OilCheck.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [ReadPathCheck](ReadPathCheck.md), [Recipes](Recipes.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md), [ShadowBasket](ShadowBasket.md)

## Sections

| line | section |
|---:|---|
| 52 | · this month |
| 232 | THE FARE (2026-09-16) |
| 272 | · THE COMMUTE, BY ROW (0.7.49) |
| 324 | · THE HOMES' LAMP OIL AND COAL (R0c, 2026-11-05) |
| 358 | · THE BANK'S ACCOUNT FEE (0.7.7) |
| 501 | · the statement |
| 585 | · per head |
| 614 | THE SAME STATEMENT, PER PAY TIER |
| 688 | WHO PAID FOR CARE, AND WHO WAS TURNED AWAY (2026-09-19) |
| 1016 | ONE HOUSEHOLD OF A GIVEN SHAPE, AT A GIVEN TIER |
| 1481 | THE MONTH'S STATEMENT, CARRIED |

## Enum constants

| line | constant | says |
|---:|---|---|
| 1104 | `HouseholdAccounts.Basis.HOUSEHOLD` |  |
| 1104 | `HouseholdAccounts.Basis.TIER` |  |
| 1104 | `HouseholdAccounts.Basis.BASKET` |  |
| 1104 | `HouseholdAccounts.Basis.UNSPLIT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 630 | `HouseholdAccounts.RETIRED` | `PayTier.values().length` | Index of the retired row, which sits after the six tiers. |
| 633 | `HouseholdAccounts.UNEMPLOYED` | `Household.UNEMPLOYED_ROW` | The out of work, the students and the orphans, after the retired - Household's rows. |
| 634 | `HouseholdAccounts.STUDENTS` | `Household.STUDENT_ROW` |  |
| 635 | `HouseholdAccounts.ORPHANS` | `Household.ORPHAN_ROW` |  |
| 637 | `HouseholdAccounts.PRISONERS` | `Household.PRISON_ROW` | ...and the prisoners, since 2026-09-11 (night). |
| 639 | `HouseholdAccounts.OWNERS` | `Household.OWNER_ROW` | ...and the owner families, one two-adult household a company that has listed (BO1). |
| 640 | `HouseholdAccounts.ROWS` | `Household.ROWS` |  |
| 643 | `HouseholdAccounts.ROWS_BEFORE_OUTSIDE` | `RETIRED + 1` | The rows a save from before 2026-09-11 carries: the tiers and the retired. |
| 1107 | `HouseholdAccounts.Deductions.NONE` | `new Deductions(0, 0, 0, 0)` |  |
| 1454 | `HouseholdAccounts.FeeParts.NONE` | `new FeeParts(0, 0, 0, 0, 0, 0, 0, 0)` |  |
| 1542 | `HouseholdAccounts.STATE_SCALARS` | `19, STATE_ROWS = 20` | Scalars and row arrays in the statement's state since 0.7.49. |
| 1545 | `HouseholdAccounts.SCALARS_BEFORE_FUEL` | `18, ROWS_BEFORE_FUEL = 19` | ...and the shape before the households' fuel was a line on it (0.7.7 to 0.7.48). |
| 1548 | `HouseholdAccounts.SCALARS_BEFORE_ACCOUNT_FEES` | `17, ROWS_BEFORE_ACCOUNT_FEES = 18` | ...and the shape before the bank's account fee was a line on it (0.7.7). |
| 1551 | `HouseholdAccounts.SCALARS_BEFORE_HEALTH` | `16, ROWS_BEFORE_HEALTH = 15` | ...and the shape before the health premium was a line on it (2026-09-19). |
| 1554 | `HouseholdAccounts.SCALARS_BEFORE_FARES` | `15, ROWS_BEFORE_FARES = 14` | ...and the shape before the transit fare was a line on it (2026-09-16). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 53 | `private double wages` |  |
| 54 | `private double wageTax` |  |
| 55 | `private double rent` |  |
| 56 | `private double shopping` |  |
| 67 | `private double contributions` | Pension contributions off the workers, and pensions in to the retired. |
| 68 | `private double pensions` |  |
| 76 | `private double eiPremiums` | THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11): the EI premium off every wage, the EI benefit to the out of work, and the grant to the students. |
| 77 | `private double eiBenefits` |  |
| 78 | `private double studentGrants` |  |
| 86 | `private double healthPremiums` | THE HEALTH PREMIUM (2026-09-19): a share of every wage into the treasury, employee side, in the EI premium's shape. |
| 111 | `private double eiAtTableShare` | THE OUT OF WORK AT A FAMILY'S TABLE (HF1): of the month's EI, the share paid to claimants who live with another adult, and the out of work at the tables of each tier's households, which that share is put on the tier r... |
| 112 | `private final double[] atTableByTier` |  |
| 145 | `private double foodAssistance` | FOOD ASSISTANCE (0.7.43): what the treasury paid toward the households' groceries at the sale these books settle - the vouchers, up to the baskets got (HouseholdBalance.allocateGroceries()) - in total and by row, each... |
| 146 | `private final double[] rowFoodAssistance` |  |
| 160 | `private HouseholdBalance ledgers` | The display reads the last sale and settled board. |
| 165 | `private HouseholdJournal reopened` | Only the display reads the reopened journal. |
| 166 | `private boolean missingDetail` |  |
| 228 | `private double healthcare` | What the people paid the healthcare service this month. |
| 229 | `private double tuition` |  |
| 230 | `private double interest` |  |
| 263 | `private double fares` |  |
| 284 | `private double fuel` |  |
| 285 | `private final double[] riderWeight` |  |
| 286 | `private final double[] driverWeight` |  |
| 287 | `private final double[] rowFuel` |  |
| 290 | `private double fuelImports` | ...and the part of it the world was paid (0.7.62): the rest was the refiners', a sale on their statement. |
| 334 | `private double homeFuel` |  |
| 335 | `private final double[] rowHomeFuel` |  |
| 338 | `private double homeFuelImports` | ...and the part of it Retail paid the world (Retail's own import, on its own books; the money audit's household import lines read none of it). |
| 366 | `private double accountFees` |  |
| 367 | `private final double[] rowAccountFees` |  |
| 384 | `private long population` |  |
| 385 | `private long workforce` |  |
| 386 | `private long jobsFilled` |  |
| 397 | `private double cumulativeSaving` | Everything households have not spent, accumulated. |
| 645 | `private final double[] rowWages` |  |
| 646 | `private final double[] rowTax` |  |
| 647 | `private final double[] rowRent` |  |
| 649 | `private java.util.function.IntToDoubleFunction typedRents` | Actual typed rents by row in a live city; a bare accounts fixture keeps its pooled input. |
| 652 | `private java.util.function.IntToDoubleFunction typedParking` | RES4: the row's total parking bill in a live city (the bays its households lease); a bare accounts fixture pays none. |
| 657 | `private java.util.function.IntToDoubleFunction typedPower` | PW8: the row's total power bill in a live city (the homes its households live in); a bare accounts fixture pays none. |
| 667 | `private final double[] rowShopping` |  |
| 668 | `private final double[] rowPeople` |  |
| 669 | `private final double[] rowHouseholds` |  |
| 670 | `private final double[] rowContributions` |  |
| 671 | `private final double[] rowPensions` |  |
| 672 | `private final double[] rowHealthcare` |  |
| 673 | `private final double[] rowTuition` |  |
| 674 | `private final double[] rowFares` |  |
| 675 | `private final double[] rowInterest` |  |
| 676 | `private final double[] rowEiPremiums` |  |
| 682 | `private final double[] rowDoors` | Doors each row's households pay for: one a household, a fifth sharing, none with no home. |
| 684 | `private final double[] rowBenefits` | EI to the out of work, grants to the students. |
| 686 | `private final double[] rowHealthPremiums` | The health premium, a slice off the same payslip the EI premium comes off (2026-09-19). |
| 710 | `private double[] carePaid` | Of each row's people, the share who paid for care last month; null is everybody. |
| 713 | `private double careBilled, careFull` | The treatment fees the households were billed - Healthcare.getTreatmentFees() - and the same at full service. |
| 716 | `private final double[] rowCareBilled` | ...and each by row: the billed over the heads who paid, the full over every head. |
| 717 | `private final double[] rowCareFull` |  |
| 1037 | `double homes, board, paid, food, investments, deposits` |  |
| 1038 | `double net, fixed, payments, interest, payShare, ei, rent, sharedFees, account, parking, power, ownership` |  |
| 1039 | `boolean itemised` |  |
| 1273 | `private double pensionPerSenior` | What one pensioner receives, as the policy currently sets it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 1807 | **type** `public class HouseholdAccounts` | The city's residents, treated as one household. |

### this month (lines 52-231)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 3 | `public void setOutsideMoney(double eiPremiums, double eiBenefits, double studentGrants)` | The month's EI and grants, from the same figures the treasury books - set before update() or refresh(), which leave them as they are. |
| 97 | 7 | `public void setOutsideMoney(double eiPremiums, double eiBenefits, double studentGrants, double healthPremiums)` | ...and the health premium beside them, from the figure the treasury books (2026-09-19). |
| 115 | 6 | `public void setOutOfWorkAtTables(double claimantShare, double[] outOfWorkByTier)` | The claimants' share at a family's table, and the out of work at the tables of each tier (HF1). |
| 123 | 1 | `public double getOutOfWorkAtTable(PayTier tier)` | The out of work at the tables of a tier's households, as last set (HF1). |
| 125 | 1 | `public double getEiPremiums()` |  |
| 126 | 1 | `public double getEiBenefits()` |  |
| 127 | 1 | `public double getStudentGrants()` |  |
| 130 | 1 | `public double getHealthPremiums()` | What the people paid the treasury as health premium this month, off their wages. |
| 148 | 9 | `public void setFoodAssistance(double total, double[] byRow)` |  |
| 162 | 1 | `void setStatementLedgers(HouseholdBalance balance)` |  |
| 168 | 1 | `public boolean hasDetail()` |  |
| 170 | 4 | `public HouseholdJournal.Activity activity(Household c)` |  |
| 175 | 3 | `public HouseholdJournal.City cityBooks()` |  |
| 179 | 4 | `public HouseholdJournal.Transfers transfers(FamilyModel families)` |  |
| 184 | 5 | `private FeeParts charges(int row)` |  |
| 190 | 9 | `HouseholdJournal journal(FamilyModel families)` |  |
| 200 | 8 | `void restoreJournal(HouseholdJournal saved)` |  |
| 209 | 4 | `private void beginStatement()` |  |
| 215 | 1 | `public double getFoodAssistance()` | What the treasury paid toward the households' groceries at the sale these books settle. |
| 218 | 1 | `public double getRowFoodAssistance(int row)` | ...and toward one row's. |

### THE FARE (2026-09-16) (lines 232-271)

| line | len | member | says |
|---:|---:|---|---|
| 266 | 3 | `public void setTransitFares(double paid)` | What the city took in fares this month, told to the households who paid it. |
| 270 | 1 | `public double getFares()` |  |

### THE COMMUTE, BY ROW (0.7.49) (lines 272-323)

| line | len | member | says |
|---:|---:|---|---|
| 293 | 3 | `public void setCommute(double fuelBill, double[] riders, double[] drivers)` | The month's fuel bill, every litre of it imported, and each row's riders and drivers (any scale; only their shares are read). |
| 298 | 10 | `public void setCommute(double fuelBill, double fuelImported, double[] riders, double[] drivers)` | ...with the part of the bill the world was paid (0.7.62; Motoring.getFuelImports()), never more than the bill. |
| 310 | 1 | `public double getFuel()` | What the households paid for fuel this month: the refiners' shelf at its price and the world's at the import price (0.7.62); the drivers' petrol is this line and not in the shopping since PD1. |
| 313 | 1 | `public double getFuelImports()` | ...and what of it was paid to the world (0.7.62): all of it with no refinery. |
| 316 | 1 | `public double getRowFuel(int row)` | ...and what this row paid of it. |
| 319 | 1 | `public double rowFaresPerHead(int row)` | The fares one person of the row paid this month: the row's fares over its people (the People page's cell panel). |
| 322 | 1 | `public double rowFuelPerHead(int row)` | ...and the fuel. |

### THE HOMES' LAMP OIL AND COAL (R0c, 2026-11-05) (lines 324-357)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 4 | `public void setHomeFuel(double bill, double imported)` | The month's home fuel bill and the part of it the world was paid, before update() or refresh(); a bill that is not above 0 (or not a number) reads 0. |
| 347 | 1 | `public double getHomeFuel()` | What the households paid for lamp oil and coal this month. |
| 350 | 1 | `public double getHomeFuelImports()` | ...and what of it Retail paid the world. |
| 353 | 1 | `public double getRowHomeFuel(int row)` | ...and what this row paid of it. |
| 356 | 1 | `public double rowHomeFuelPerDoor(int row)` | ...and what one door of the row paid of it (statementFor()). |

### THE BANK'S ACCOUNT FEE (0.7.7) (lines 358-500)

| line | len | member | says |
|---:|---:|---|---|
| 370 | 9 | `public void setAccountFees(double[] byRow)` | What each row's households pay the bank in account fees this month. |
| 381 | 1 | `public double getAccountFees()` | What the people were charged in account fees this month; what no savings paid of it the bank takes back (HouseholdBalance.Unpaid.ACCOUNT_FEE, HL2). |
| 382 | 1 | `public double getRowAccountFees(int row)` |  |
| 400 | 4 | `public void update(double wages, double wageTax, double rent, double shopping, long population, long workforce, long jobsFilled)` | Feed it the month. |
| 405 | 6 | `public void update(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, long popu...` |  |
| 412 | 6 | `public void update(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, double he...` |  |
| 424 | 10 | `public void update(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, double he...` | same figure Education collects, not a second copy of it |
| 441 | 4 | `public void accruePower()` | The month's homes' power, taken off the running saving once the settlement has billed it (PW8, REV-PW8 P1-2). |
| 458 | 6 | `public void refresh(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, long pop...` | The same figures, WITHOUT adding a month to the running total. |
| 465 | 6 | `public void refresh(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, double h...` |  |
| 472 | 8 | `public void refresh(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, double h...` |  |
| 481 | 19 | `private void assign(double wages, double wageTax, double rent, double shopping, double contributions, double pensions, double h...` |  |

### the statement (lines 501-584)

| line | len | member | says |
|---:|---:|---|---|
| 503 | 1 | `public double getWages()` |  |
| 504 | 1 | `public double getWageTax()` |  |
| 505 | 1 | `public double getRent()` |  |
| 506 | 1 | `public double getShopping()` |  |
| 507 | 1 | `public double getContributions()` |  |
| 508 | 1 | `public double getPensions()` |  |
| 509 | 1 | `public double getHealthcare()` |  |
| 510 | 1 | `public double getTuition()` |  |
| 511 | 1 | `public double getInterest()` |  |
| 520 | 4 | `public double getDisposableIncome()` | What the people actually have to spend after the city has taken its share. |
| 534 | 6 | `public double getSpending()` | Everything that leaves a household in a month. |
| 542 | 6 | `private double spendingBeforePower()` | Everything that leaves a household in a month but its homes' power, which the settlement bills (accruePower()). |
| 550 | 3 | `public double getNetSaving()` | Income less tax less everything paid out, and the food assistance in (0.7.43). |
| 554 | 3 | `public double getCumulativeSaving()` |  |
| 559 | 3 | `public void setCumulativeSaving(double value)` | For the load path. |
| 570 | 4 | `public double getSavingRate()` | Saving as a share of take-home pay. |
| 576 | 4 | `public double getRentBurden()` | Rent as a share of take-home. |
| 581 | 3 | `public double getEffectiveTaxRate()` |  |

### per head (lines 585-613)

| line | len | member | says |
|---:|---:|---|---|
| 587 | 3 | `public double getIncomePerResident()` |  |
| 591 | 3 | `public double getSpendingPerResident()` |  |
| 596 | 3 | `public double getAverageWage()` | What a filled job pays on average. |
| 601 | 3 | `public double getDependencyRatio()` | How many people each working resident is carrying, themselves included. |
| 605 | 1 | `public long getPopulation()` |  |
| 606 | 1 | `public long getWorkforce()` |  |
| 607 | 1 | `public long getJobsFilled()` |  |
| 610 | 3 | `public boolean isLivingBeyondIncome()` | True when the people are being made to spend more than they earn. |

### THE SAME STATEMENT, PER PAY TIER (lines 614-687)

| line | len | member | says |
|---:|---:|---|---|
| 650 | 1 | `public void setTypedRents(java.util.function.IntToDoubleFunction rents)` |  |
| 653 | 1 | `public void setTypedParking(java.util.function.IntToDoubleFunction parking)` |  |
| 655 | 1 | `public double getRowParking(int row)` | ...and what the row's households paid for their bays this month (UX20: a tier's flow), nothing where none is leased or it is not a number. |
| 658 | 1 | `public void setTypedPower(java.util.function.IntToDoubleFunction power)` |  |
| 660 | 1 | `public double getRowPower(int row)` | ...and what the row's households paid the utility for their homes' power this month, nothing where none is billed or it is not a number. |
| 662 | 5 | `public double getPower()` | ...and the rows' sum. |

### WHO PAID FOR CARE, AND WHO WAS TURNED AWAY (2026-09-19) (lines 688-1015)

| line | len | member | says |
|---:|---:|---|---|
| 724 | 1 | `public void setCarePaid(double[] shareByRow)` | Tells the split who paid for care: the share of each row's people the clinic's fee did not turn away, from HouseholdBalance.carePaidShare(). |
| 731 | 4 | `public void setCareBills(double treatmentBilled, double treatmentAtFullService)` | Tells the split the month's treatment bill, from Healthcare: what was charged (getTreatmentFees) and what would have been at full service (fullTreatmentFees). |
| 736 | 4 | `private double carePaidOf(int row)` |  |
| 742 | 1 | `public double getRowCareBilled(int row)` | The treatment fees this row's people were billed, over the heads who paid. |
| 745 | 1 | `public double getRowCareFull(int row)` | The treatment fees this row would have been billed had every one of its people paid. |
| 771 | 4 | `public void updateByTier(double[] wagesPerTier, double[] taxPerTier, double[] peoplePerRow, double[] housePerRow)` | Splits the month across the tiers. |
| 783 | 6 | `public void updateByTier(double[] wagesPerTier, double[] taxPerTier, double[] peoplePerRow, double[] housePerRow, double[] spen...` | HouseholdBalance - who could AFFORD to shop, not who was hungry. |
| 794 | 193 | `public void updateByTier(double[] wagesPerTier, double[] taxPerTier, double[] peoplePerRow, double[] housePerRow, double[] spen...` | null for one door a household, as before |
| 997 | 18 | `private void strayWages()` | WAGES GO TO A ROW THE CENSUS COUNTS (TG2, EDU3, 2026-12-02; REV-EDU3). |

### ONE HOUSEHOLD OF A GIVEN SHAPE, AT A GIVEN TIER (lines 1016-1480)

| line | len | member | says |
|---:|---:|---|---|
| 1032 | 1 | **type** `public record Receipt(String key, String label, double amount, boolean supplement)` | A receipt on the statement. |
| 1036 | 54 | **type** `private static final class LedgerTotals` | One cell, a weighted mean across stages or a row total. |
| 1041 | 27 | `void add(Household c, HouseholdBalance.BoardStrike strike)` _(in HouseholdAccounts.LedgerTotals)_ |  |
| 1069 | 20 | `void perHousehold()` _(in HouseholdAccounts.LedgerTotals)_ |  |
| 1092 | 11 | `private static java.util.List<Receipt> receipts(IncomeParts pay, int row, double other, LedgerTotals ledger)` | The single list for all statements, both flows and the balance used for cover. |
| 1104 | 1 | **type** `public enum Basis` |  |
| 1106 | 4 | **type** `public record Deductions(double wageTax, double contributions, double ei, double health)` |  |
| 1108 | 1 | `double total()` _(in HouseholdAccounts.Deductions)_ |  |
| 1111 | 4 | `private Deductions deductions(int row, double share)` |  |
| 1117 | 24 | **type** `public record Statement(double households, double people, java.util.List<Receipt> receipts, Deductions dedu...` | The fixed total is the ledger's deduction before shopping. |
| 1120 | 1 | `public double tax()` _(in HouseholdAccounts.Statement)_ |  |
| 1122 | 5 | `public double income()` _(in HouseholdAccounts.Statement)_ | Income on the payslip, before the separate receipts on the ledger. |
| 1127 | 1 | `public double takeHome()` _(in HouseholdAccounts.Statement)_ |  |
| 1128 | 5 | `public double comesIn()` _(in HouseholdAccounts.Statement)_ |  |
| 1133 | 4 | `public double foodHelp()` _(in HouseholdAccounts.Statement)_ |  |
| 1137 | 1 | `public double fees()` _(in HouseholdAccounts.Statement)_ |  |
| 1138 | 1 | `public double goesOut()` _(in HouseholdAccounts.Statement)_ |  |
| 1139 | 1 | `public double left()` _(in HouseholdAccounts.Statement)_ |  |
| 1143 | 1 | `public double wageTaxOf(Statement s, PayTier tier)` | The two original payslip lines, separate from EI and health premiums. |
| 1145 | 1 | `public double contributionsOf(Statement s, PayTier tier)` |  |
| 1147 | 1 | `public double rowWageTaxRate(int row)` |  |
| 1150 | 6 | `public double rentPerHousehold()` | Rent one let home pays, whoever lives in it. |
| 1157 | 1 | `public double getRowDoors(int row)` |  |
| 1160 | 3 | `public double costOfLivingAlone()` | What living alone costs a person a month: a home's rent, a basket and the fees (livingAlonePressure()'s figure, and the one the floor's job cover, PolicyPreview.floorJobCover(), is set against). |
| 1184 | 23 | `public double[] livingAlonePressure(FamilyModel families)` | How badly a single adult in each tier cannot afford to live alone, 0-1. |
| 1209 | 5 | `public double feesPerHead()` | Healthcare, tuition and the fares, per person over the whole city: the living-alone pressure's figure. |
| 1228 | 5 | `public double careAndSchoolPerHead()` | The clinic's and the schools' fees, per person: feesPerHead() without the fares. |
| 1235 | 5 | `public double faresPerHead()` | The fares, per person over the whole city: the rest of feesPerHead(). |
| 1242 | 4 | `public double interestPerHousehold(PayTier tier)` | What one household of the tier pays in interest on what it owes: its row's interest per household. |
| 1248 | 4 | `public double accountFeePerHousehold(PayTier tier)` | ...and in the bank's account fee: its row's fees per household. |
| 1261 | 10 | `public double wagePerEarner(FamilyModel families, PayTier tier)` | What one earner of the tier is paid this month: the tier's wage bill over its earners, every family shape's earners counted (0.7.27, out of statementFor(), which calls it). |
| 1274 | 1 | `public void setPensionPerSenior(double value)` |  |
| 1275 | 1 | `public double getPensionPerSenior()` |  |
| 1278 | 5 | `public double shoppingPerHead()` | The weekly shop, per person, which is how retail demand is counted. |
| 1292 | 14 | `public double[] seekerPressure(double[] households)` | How badly one of each group living outside the families cannot afford a door of their own, 0-1 - livingAlonePressure()'s arithmetic on what they live on: EI for the out of work (nothing past the twelfth month), the gr... |
| 1313 | 3 | `public Statement statementFor(FamilyModel families, FamilyStructure shape, PayTier tier)` | What one household of this shape and tier earns, pays and keeps. |
| 1318 | 25 | `private Statement statement(FamilyModel families, FamilyStructure shape, PayTier tier, PayTier former, AdultStage stage)` | A stage or a household-weighted mean. |
| 1346 | 23 | `private Statement settledStatement(FamilyStructure shape, int row, LedgerTotals l)` | Disposable already contains board. |
| 1372 | 12 | `public Statement statementFor(FamilyModel families, Household c)` | The same statement for every selectable ledger. |
| 1386 | 15 | `public Statement tierStatement(int row)` | A whole row. |
| 1412 | 4 | **type** `public record IncomeParts(double wages, double benefit, double pension)` | What one household of a shape at a tier brings in, by kind (HF1): its earners' wages, the benefit of the out-of-work adults at its table, and its pensions. |
| 1414 | 1 | `public double total()` _(in HouseholdAccounts.IncomeParts)_ | The three together, in statementFor()'s order: its income to the bit. |
| 1418 | 3 | `public IncomeParts incomePartsFor(FamilyModel families, FamilyStructure shape, PayTier tier)` | Project income for a shape without a settled ledger. |
| 1422 | 9 | `private IncomeParts incomeParts(FamilyModel families, FamilyStructure shape, PayTier tier, double wagePerEarner)` |  |
| 1433 | 3 | `public Statement statementFor(FamilyModel families, FamilyStructure shape, PayTier tier, AdultStage stage)` | One adult stage, with its own count and its own voucher. |
| 1438 | 3 | `public Statement cellStatement(FamilyModel families, FamilyStructure shape, PayTier tier)` | Retired cells are identified by their former tier. |
| 1452 | 6 | **type** `public record FeeParts(double careAndSchool, double fares, double fuel, double interest, double bankFees, d...` | What one household's fees are made of (UX20, docs/queue/UX20.md 7): the eight parts statementFor() adds into {@link Statement#fees()}, each from the same per-unit rate it charges. |
| 1456 | 1 | `public double total()` _(in HouseholdAccounts.FeeParts)_ | The eight everyday charges. |
| 1460 | 11 | `public FeeParts feePartsFor(FamilyStructure shape, PayTier tier)` | Project fees for a shape without a settled ledger. |
| 1472 | 1 | `public double getRowWages(int row)` |  |
| 1473 | 1 | `public double getRowTax(int row)` |  |
| 1474 | 1 | `public double getRowRent(int row)` |  |
| 1475 | 1 | `public double getRowShopping(int row)` |  |
| 1476 | 1 | `public double getRowFares(int row)` |  |
| 1477 | 1 | `public double getRowPeople(int row)` |  |
| 1478 | 1 | `public double getRowHouseholds(int row)` |  |
| 1479 | 1 | `public int getRowCount()` |  |

### THE MONTH'S STATEMENT, CARRIED (lines 1481-1856)

| line | len | member | says |
|---:|---:|---|---|
| 1507 | 33 | `public double[] getStatementState()` |  |
| 1561 | 7 | `private static boolean statementShape(int length, int rows)` | True when a statement this long is one of the shapes from the fare's onward with this many rows in each row array: today's rows, or a save's from before the owner families had one (BO1). |
| 1575 | 130 | `public boolean restoreStatement(double[] in)` | Puts a saved statement back, exactly as it was written. |
| 1707 | 8 | `private static double[] padOlder(double[] rows)` | A row array from an older caller, padded to today's rows; anything else as it came. |
| 1716 | 1 | `public double getRowContributions(int row)` |  |
| 1717 | 1 | `public double getRowPensions(int row)` |  |
| 1718 | 1 | `public double getRowHealthcare(int row)` |  |
| 1719 | 1 | `public double getRowTuition(int row)` |  |
| 1720 | 1 | `public double getRowInterest(int row)` |  |
| 1721 | 1 | `public double getRowEiPremiums(int row)` |  |
| 1723 | 1 | `public double getRowHealthPremiums(int row)` | The health premium this row's wages carried (2026-09-19). |
| 1725 | 1 | `public double getRowBenefits(int row)` | EI for the out of work (on a tier row, the EI of those at its families' tables, HF1), the grant for the students; zero for every other row. |
| 1727 | 4 | `public double getRowDisposable(int row)` |  |
| 1732 | 4 | `public double getRowSpending(int row)` |  |
| 1737 | 3 | `public double getRowSaving(int row)` |  |
| 1746 | 3 | `public double getRowLeftOver(int row)` | What a tier row has left after every charge a household's statement makes (statementFor()'s fees, UX20): including the latest receipts and settled board. |
| 1751 | 4 | `public double getRowLeftOverPerHousehold(int row)` | One household's share of getRowLeftOver(): the row's left over over its households, 0 for a row with none (UX20: the "every household" row's cell). |
| 1757 | 4 | `public double getRowSavingRate(int row)` | Saving as a share of take-home. |
| 1762 | 9 | `public String getRowLabel(int row)` |  |
| 1772 | 54 | `public void reset()` |  |
| 1828 | 27 | `public void redenominate(double scale)` | The households' income statement, in the new unit. |

