# BuildingsStacks.java - 1,038 lines · 96 methods · 0 constants · model

`ham/citybuildersim/BuildingsStacks.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One building type in the city: how many stand, how many are on site, and
> the progress, material and contract its sites carry.

**Uses:** [Fitout](Fitout.md) (6), [BuildingManager](BuildingManager.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [StackCrew](StackCrew.md) (1), [JobType](JobType.md) (1)

**Used by (117):** [AdviceValueOracle](AdviceValueOracle.md), [AgricultureCheck](AgricultureCheck.md), [AlertsCheck](AlertsCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuilder](AutoBuilder.md), [BooksPanelCheck](BooksPanelCheck.md), [BottomConsole](BottomConsole.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingManager](BuildingManager.md), [BuildingStackCheck](BuildingStackCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityNeeds](CityNeeds.md), [ConstructionControl](ConstructionControl.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [EconomyManager](EconomyManager.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquipmentFit](EquipmentFit.md), [EquipmentForms](EquipmentForms.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [Game](Game.md), [GovernmentViewCheck](GovernmentViewCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HousingInventory](HousingInventory.md), [HungerCheck](HungerCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFees](LicenceFees.md), [LongPlaytest](LongPlaytest.md), [MapBuildings](MapBuildings.md), [MapHooksCheck](MapHooksCheck.md), [MedicineCheck](MedicineCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnitCheck](NewUnitCheck.md), [Oil](Oil.md), [OilView](OilView.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [Ports](Ports.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RankingsCheck](RankingsCheck.md), [RealEstate](RealEstate.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [Refining](Refining.md), [ReformPayments](ReformPayments.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SankeyCheck](SankeyCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md), [SectorsViewCheck](SectorsViewCheck.md), [ServicesScreen](ServicesScreen.md), [SlopeCheck](SlopeCheck.md), [StackCrew](StackCrew.md), [StandingThroughputCheck](StandingThroughputCheck.md), [SubstationCheck](SubstationCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [TownGridCheck](TownGridCheck.md), [UserInterface](UserInterface.md), [Village1900Check](Village1900Check.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 11 | `private BuildingsTemplate template` |  |
| 12 | `private long quantity` |  |
| 13 | `private long underConstruction` |  |
| 16 | `private long lastFinished` | Finished in the most recent advanceConstruction() call. |
| 19 | `private double lastApplied` | Points the most recent advanceConstruction() call put into buildings: never more than the stack owed (0.7.17). |
| 22 | `private double lastAbroadApplied, lastAbroadMaterials` | ...of which the foreign crews' part (FC2b), and the units that part drew. |
| 23 | `private double constructionProgress` |  |
| 43 | `private double materialsOwed` | Units of material the sites still have to take. |
| 46 | `private double materialsDue` | What this month's work drew on. |
| 60 | `private double contractValue` | What the sites are still owed FOR, in money: the builders' contract for the work on site, recognised as the work is done. |
| 63 | `private double revenueDue` | ...and what this month's work earned of it. |
| 86 | `public final String payer` | "City", or a sector's key: whoever placed the order and pays its escalation. |
| 88 | `public boolean creditable` | Whether the payer gets any of the sales tax on it back - a business building for its own taxable trade, or a landlord's rebate. |
| 90 | `double recovered` | ...and what share of it: one for a credit or a purpose-built rental's rebate, less for a smaller rebate. |
| 91 | `double value, units, allowance` |  |
| 93 | `double points` | The points of work its payer's orders put on site still owed (FC2b), earned at the same fraction as its value: what a payer's share of a shared site is read by. |
| 109 | `public final String payer` |  |
| 110 | `public final boolean creditable` |  |
| 112 | `public final double recovered` | The share of the tax on it the payer gets back. |
| 113 | `public final double revenue, units, allowance` |  |
| 115 | `public final boolean abroad` | Whether it is the payer's contract handed to the foreign crews (FC2b), earned by their part of the site's work and not the city's builders'. |
| 124 | `private final java.util.LinkedHashMap<String, Contract> contracts` |  |
| 132 | `private final java.util.LinkedHashMap<String, Contract> abroadContracts` | ...and the contracts handed to the foreign crews (FC2b; ConstructionControl, G. |
| 133 | `private final java.util.List<Due> dues` |  |
| 414 | `private double lastHomeEarned` | What this month's work earned of the home contracts, the part handed abroad (FC2b) apart; nothing for a site that had nothing on it. |
| 419 | `private double lastHomeAllowance` | ...and of it the material allowance the home contracts priced in, for the material the month's work drew (R1g). |
| 474 | `private final java.util.TreeMap<String, Long> unfitted` | ===== THE UNFITTED (R1, 2026-11-05; Equipment, EquipmentForms, docs/queue/R1-notes.md call 4) ===== |
| 503 | `private java.util.function.Consumer<BuildingsStacks> onScrap` |  |
| 554 | `public long buildings` | How many of the order's buildings are still on site. |
| 556 | `public java.util.List<String> without` | The pieces they come without, by id; empty for every piece. |
| 558 | `private transient Fitout fit` | The fitout these read as on this stack's template; not saved (Gson skips a transient field), read again from the ids. |
| 584 | `private final java.util.ArrayList<Lot> lots` |  |
| 587 | `private long lastFinishedLoose` | Finished in the most recent advanceConstruction() call with no lot: loose, theirs to be decided at the finish. |
| 589 | `private final java.util.TreeMap<String, Long> lastFinishedWithout` | ...and of those that finished in lots, how many came without each piece, by id. |
| 684 | `private double abroadClaim` | This site's claim on the foreign crews' book (REV-FC2, the second review; BuildingManager.noteAbroad(), abroadOwedOf()): the work its orders handed him, in a unit only the claims of the sites with points owed share - ... |
| 736 | `private java.util.function.LongPredicate mayRemove` | for immediate add |
| 737 | `private java.util.function.Consumer<BuildingsStacks> physicalChanged` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 1030 | **type** `public class BuildingsStacks` | One building type in the city: how many stand, how many are on site, and the progress, material and contract its sites carry. |
| 84 | 22 | **type** `public static final class Contract` | WHO PAID FOR THE CONTRACT, AND FOR THE MATERIAL IN IT (0.7.19). |
| 94 | 1 | `Contract(String payer, boolean creditable)` _(in BuildingsStacks.Contract)_ |  |
| 95 | 5 | `Contract(String payer, double recovered)` _(in BuildingsStacks.Contract)_ |  |
| 100 | 1 | `public double getValue()` _(in BuildingsStacks.Contract)_ |  |
| 101 | 1 | `public double getUnits()` _(in BuildingsStacks.Contract)_ |  |
| 102 | 1 | `public double getAllowance()` _(in BuildingsStacks.Contract)_ |  |
| 103 | 1 | `public double getRecovered()` _(in BuildingsStacks.Contract)_ |  |
| 104 | 1 | `public double getPoints()` _(in BuildingsStacks.Contract)_ |  |
| 108 | 15 | **type** `public static final class Due` | ...and one payer's share of this month's work: the contract it earned, the units drawn for it and the allowance they took. |
| 116 | 1 | `Due(Contract c, double revenue, double units, double allowance)` _(in BuildingsStacks.Due)_ |  |
| 117 | 5 | `Due(Contract c, double revenue, double units, double allowance, boolean abroad)` _(in BuildingsStacks.Due)_ |  |
| 143 | 5 | `public BuildingsStacks(BuildingsTemplate template, int initialQuantity)` | The parameter used to be accepted and then thrown away - the body assigned quantity = 0 regardless. |
| 149 | 3 | `public void startConstruction(long n)` |  |
| 158 | 6 | `public void startConstruction(long n, Fitout fit)` | ...and the order's fitout with it (R1e; Fitout): an order a city founded the 1900 way chose goes on site as a lot of its own, behind the lots already there, and keeps its set and its points until it finishes. |
| 172 | 4 | `void addPreparation(double points)` | A foothill site's preparation, owed as work (ET2; SitePreparation): the stack owes `points` more before its first building finishes, which is progress below nothing - advanceConstruction() reads it as owedPoints = on ... |
| 178 | 3 | `public void bookContract(double amount)` | The builders' price for an order just placed on this stack. |
| 187 | 14 | `public void bookContract(String payer, double recovered, double amount, double units, double allowance)` | ...and who placed it (0.7.19): the price, the material units beyond the yard the sites will draw for it, and the allowance priced into it for them. |
| 203 | 3 | `public void restoreContract(String payer, double recovered, double value, double units, double allowance)` | Restores one payer's contract from a save, or sets an older save's up (Game, OLD CONTRACTS). |
| 208 | 10 | `public void restoreContract(String payer, double recovered, double value, double units, double allowance, double points, boolea...` | ...with the points it still owes (FC2b), into the contracts handed abroad when {@code abroad}; an older save's carry none. |
| 220 | 1 | `public java.util.Collection<Contract> getContracts()` | The payers' contracts on this stack, in the order they were placed. |
| 227 | 5 | `void addPoints(String payer, double points)` | Adds the points an order of this payer's put on site (FC2b) to its home contract: what a payer's share of a shared site is read by (homePointsShare()). |
| 234 | 3 | `public java.util.Collection<Contract> getAbroadContracts()` | The contracts handed to the foreign crews (FC2b), in the order they went: an unmodifiable view, empty for a site none is abroad on. |
| 239 | 1 | `public boolean hasAbroad()` | Whether any of this site's work is handed to the foreign crews (FC2b). |
| 247 | 6 | `public java.util.List<String> payers()` | Every payer with work on this site, each once, in the order the orders were placed: those with a contract at home first, then those whose work is all with the foreign crews (UX23, CHECK 2: a payer's whole contract mov... |
| 268 | 24 | `double handAbroad(String payer, double points)` | Hands {@code points} of a payer's work at home to the foreign crews (FC2b): of its home contract, the share those points are of the payer's own points of the site (its share of what is owed, homePointsShare()) moves -... |
| 294 | 4 | `private double handedShare(String payer, double points)` | The share of the payer's home contract that {@code points} of its work take abroad: what they are of its own points of the site, one for all of them (to rounding) or for a payer whose own points come to nothing. |
| 300 | 4 | `double handedUnits(String payer, double points)` | The units of material handAbroad() would move with {@code points} of the payer's work, none moved: what the part abroad is to draw. |
| 310 | 6 | `void bookAbroad(String payer, double amount)` | What the payer paid the foreign crews over its home contract (FC2b): booked to its abroad contract and to the stack's own book (contractValue), earned as their part of the work is done. |
| 322 | 10 | `public double homePointsShare(String payer)` | The payer's share of the work still owed at home (FC2b): its points over the home contracts' points, or - when none carries any (an older save) - its value over their values, or - when none carries a value - an equal ... |
| 340 | 6 | `public boolean isCitysOwn()` | Whether what is on site is the city's alone (0.7.22): buildings on site, and every order on them the city's - the sites the player may reorder, rush and stop (ConstructionControl). |
| 356 | 14 | `double[] stopForShell()` | Takes everything on site off the stack, for the shell a cancelled order leaves (0.7.22; ConstructionControl, C. |
| 376 | 3 | `void resumeShell(long buildings, double progress, double owedUnits)` | ...and a shell put back on site (0.7.22): its buildings, the work in them and the material they still owe, beside whatever is on site already. |
| 381 | 9 | `void resumeShell(long buildings, double progress, double owedUnits, java.util.List<Lot> stopped)` | ...with the lots it was stopped with (R1e): back on site behind what is there, each with its set; a shell with none comes back loose. |
| 392 | 1 | `public java.util.List<Due> getDues()` | This month's work, payer by payer - per the last advanceConstruction() call. |
| 400 | 12 | `private void takeDues(java.util.Map<String, Contract> map, double fraction, boolean drawn, boolean abroad)` | Each payer's share of the month's work, of the contracts in {@code map} (the home ones, or the ones handed abroad, FC2b): the same fraction of its contract, its units, its allowance and its points as the work was of w... |
| 416 | 1 | `public double getLastHomeEarned()` |  |
| 421 | 1 | `public double getLastHomeAllowance()` |  |
| 424 | 1 | `private static double spare(Contract c)` | What a contract holds past the material allowance still in it: what earnAhead() may take. |
| 427 | 5 | `public double getHomeSpare()` | What the home contracts hold past the material allowances in them, never more than the site's value, the ones handed abroad (FC2b) apart: what earnAhead() may still take of the site (FC3). |
| 445 | 19 | `public double earnAhead(double amount)` | Earns {@code amount} of the home contracts now, ahead of the work that would have earned it, each payer's contract by its share of what they hold past their material (R1g; BuildingManager, THE CONTRACTOR'S POINTS EARN... |
| 477 | 4 | `public long getUnfitted(String id)` | How many of this stack's buildings are still without the piece of equipment of this id: 0 for a piece none lacks. |
| 483 | 9 | `public void setUnfitted(String id, long n)` | Sets how many of this stack's buildings are without a piece: clamped to 0..quantity, and 0 takes the piece off the count. |
| 494 | 3 | `public java.util.Map<String, Long> getUnfittedView()` | Every piece some of this stack's buildings lack, with how many, in the pieces' id order; unmodifiable, and empty for a stack that is fully fitted. |
| 499 | 3 | `public boolean hasUnfitted()` | Whether any of this stack's buildings lacks any piece. |
| 506 | 1 | `void setOnScrap(java.util.function.Consumer<BuildingsStacks> listener)` | The city's fitting queue hears every removal, retirement and a harness's immediate removal included, after the counts are lowered (R1d). |
| 509 | 9 | `java.util.Map<String, Long> unfittedAfterScrapping(long removed, long remaining)` | The fitting counts that would remain after scrapping buildings, without moving the stack or the fitting queue. |
| 520 | 3 | `private static long remainingUnfitted(long missing, long removed, long remaining)` | Scrapping takes the unfitted buildings first (the older plants), bounded by the stock that remains. |
| 525 | 12 | `private void lowerUnfitted(long before)` | Updates the fitting counts and queue after the quantity fell from `before`. |
| 552 | 31 | **type** `public static final class Lot` | One order's buildings on site and the pieces they come without (R1e): plain fields, so the save and a shell carry it. |
| 560 | 1 | `public Lot()` _(in BuildingsStacks.Lot)_ |  |
| 562 | 5 | `Lot(long buildings, Fitout fit)` _(in BuildingsStacks.Lot)_ |  |
| 569 | 4 | `public Fitout fitOf(BuildingsTemplate t)` _(in BuildingsStacks.Lot)_ | Its fitout on `t`: the ids it was saved with, those the template no longer carries dropped (Fitout.without()). |
| 575 | 7 | `public Lot copy()` _(in BuildingsStacks.Lot)_ | A copy that shares nothing with this one: a shell's, the save's. |
| 592 | 5 | `private void addLot(long n, Fitout fit)` | A lot of n behind the others; one with the same set as the last joins it, which finishes the same buildings in the same order. |
| 599 | 10 | `private void trimLots()` | No lot holds more buildings than are on site: the newest give way first (a site cut by hand, a save's count). |
| 610 | 5 | `private long lotted()` |  |
| 617 | 3 | `public long getLooseOnSite()` | The buildings on site with no lot, the front of the site: every building on site where there is no lot. |
| 622 | 3 | `void countSiteAbsences(long opening, java.util.Set<String> looseFitted, java.util.Map<String, Long> counts)` | Counts the equipment absent from the first buildings due to open, in the queue's actual finish order. |
| 626 | 11 | `void countSiteAbsences(long opening, long skipLoose, java.util.Set<String> looseFitted, java.util.Map<String, Long> counts)` |  |
| 639 | 5 | `public java.util.List<Lot> getLots()` | The lots on site, front first: copies, for the save and a shell. |
| 646 | 5 | `public void restoreLots(java.util.List<Lot> saved)` | Puts a save's lots back, front first, after the site's count (BuildingManager.restoreLots()): none, or empty, restores none. |
| 656 | 5 | `public double pointsOnSite()` | The points every building on site takes, before any progress: the loose at the template's points, each lot at its fitout's. |
| 663 | 13 | `public double pointsOfFirst(long k)` | ...and the first k of them, front first: what the site owes before its k-th building finishes, progress aside. |
| 686 | 1 | `public double getAbroadClaim()` |  |
| 687 | 1 | `public void setAbroadClaim(double claim)` |  |
| 696 | 1 | `private void claimAfresh()` | New work on a site that owed nothing starts with no claim on his book (REV-FC2, the third review): what its orders before claimed was the work of a site that has finished, or stopped, and a load reads none for it (Bui... |
| 699 | 3 | `public double owedPoints()` | Points still owed on site: every building's points less the progress made (a foothill's preparation owed reads as more). |
| 704 | 4 | `private double nextPoints()` | The points the building at the front of the site takes: a loose one's the template's, else the first lot's. |
| 710 | 14 | `private void finishFront(long k)` | Takes k finished buildings off the front, the loose first, and counts what they come without. |
| 726 | 3 | `public long getLastFinishedLoose()` | Of the buildings the most recent advanceConstruction() call finished, those with no lot: their pieces are decided at the finish. |
| 731 | 3 | `public java.util.Map<String, Long> getLastFinishedWithout()` | ...and of those it finished in lots, how many came without each piece, by id: unmodifiable, empty when every one came with all. |
| 740 | 4 | `void bindHousing(java.util.function.LongPredicate guard, java.util.function.Consumer<BuildingsStacks> changed)` | Inventory hooks protect conveyed titles; stacks remain physical authority. |
| 745 | 9 | `public void addQuantity(long n)` |  |
| 755 | 3 | `public void advanceConstruction(double constructionOutput)` |  |
| 769 | 124 | `public void advanceConstruction(double homeOutput, double abroadOutput, double abroadOwed, double abroadMaterials)` | The month's work on a site with part of it handed to the foreign crews (FC2b): {@code homeOutput} is what the city's crews' rule gives it, {@code abroadOutput} what the foreign crews build on it, {@code abroadOwed} th... |
| 903 | 3 | `public long getLastFinished()` | How many finished in the most recent advanceConstruction() call. |
| 908 | 3 | `public double getLastApplied()` | Points the most recent advanceConstruction() call put into buildings. |
| 913 | 3 | `public double getLastAbroadApplied()` | ...of which the foreign crews' part on a site handed them (FC2b), per the last advanceConstruction() call. |
| 918 | 3 | `public double getLastAbroadMaterials()` | The units the abroad part drew (FC2b), per the last advanceConstruction() call: part of getMaterialsDue(). |
| 928 | 7 | `public double clearBankedProgress()` | Drops progress past what the stack owes - all of it with nothing on site - and returns how many points that was. |
| 937 | 3 | `public long getTotalJobs(JobType type)` | getters |
| 941 | 3 | `public long getQuantity()` |  |
| 946 | 10 | `public void removeQuantity(long amount)` | Scraps finished buildings. |
| 957 | 3 | `public long getUnderConstruction()` |  |
| 961 | 3 | `public String getName()` |  |
| 965 | 3 | `public double getConstructionProgress()` |  |
| 969 | 7 | `public void increaseQuantity(long amount)` |  |
| 977 | 3 | `public BuildingsTemplate getBuilding()` |  |
| 981 | 6 | `public boolean getIfUnderConstruction()` |  |
| 989 | 3 | `public double getMaterialsOwed()` | Units the sites still have to draw. |
| 994 | 3 | `public double getMaterialsDue()` | Units this month's work drew on, per the last advanceConstruction() call. |
| 999 | 3 | `public double getContractValue()` | The builders' contract still on site. |
| 1004 | 3 | `public double getRevenueDue()` | What this month's work earned of it, per the last advanceConstruction() call. |
| 1008 | 3 | `public void setContractValue(double amount)` |  |
| 1013 | 5 | `public void redenominate(double scale)` | A reform: the contract is money. |
| 1020 | 3 | `public void setConstructionProgress(double progress)` | setters |
| 1024 | 4 | `public void setUnderConstruction(long quantity)` |  |
| 1029 | 3 | `public void setMaterialsOwed(double units)` |  |
| 1034 | 3 | `public void deliverMaterials(double units)` | Material that reached the sites without a purchase - the city's yard, on the order day. |

