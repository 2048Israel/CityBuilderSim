# FamilyModel.java - 3,363 lines · 170 methods · 20 constants · model

`ham/citybuildersim/FamilyModel.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> How the city's people are arranged into households, and what each earns.
> 
> ==================== THIS IS A PLACEHOLDER ====================
> 
> It rebuilds every month, it is saved, and it is displayed. It changes NOTHING.
> `PopulationCheck` asserts a city with it running is identical to one without.
> See the note in PopulationCohorts about why that assertion exists.
> 
> ==============================================================
> 
> WHAT IT DOES
> 
> Two inputs: the age pyramid (how many babies, children, teens, adults,
> seniors) and the employed job mix (how many adults are in each pay tier). Out
> of those it assembles households - a count for every FamilyStructure crossed
> with every PayTier.
> 
> ALLOCATION, NOT SIMULATION. Nobody is tracked. The model takes the totals and
> arranges them into the shapes that fit, in a fixed order, drawing people down
> until it runs out. Run it twice on the same inputs and you get the same
> answer, which is what makes it safe to rebuild from scratch every month
> instead of carrying households across the tick - and carrying them would be a
> far larger change than this is meant to be.
> 
> THE ORDER IS THE MODEL, and it is worth being honest that it is a choice
> rather than a derivation:
> 
>   1. Seniors first, into their own households, because they cannot be in any
>      other shape and so cannot compete for anything.
>   2. Then the shapes with dependants, largest first, so children actually end
>      up in families rather than being left over after every adult has been
>      packed into a childless couple.
>   3. Then couples, then single adults, to soak up whoever is left.
> 
> Doing it in any other order changes the answer. Largest-first is the version
> that leaves no orphans, which is the property worth having.
> 
> WHAT IT DOES NOT DO, so this list is on the record rather than discovered:
> 
>   - No multi-generational households. Seniors live alone or as couples.
>   - No mixed-tier couples, per the design: one tier per household.
>   - Unemployed adults are given a tier by proportion rather than left out,
>     because a household with no tier has nowhere to sit in the matrix.
>   - Households do not persist. Nobody has a family they keep.

**Uses:** [FamilyStructure](FamilyStructure.md) (139), [AgeBand](AgeBand.md) (81), [PayTier](PayTier.md) (50), [AdultStage](AdultStage.md) (28), [PopulationCohorts](PopulationCohorts.md) (8), [Household](Household.md) (5), [HousingChoice](HousingChoice.md) (5), [StudentHousehold](StudentHousehold.md) (3), [UnemployedHousehold](UnemployedHousehold.md) (3), [MoneyAudit](MoneyAudit.md) (2), [HousingInventory](HousingInventory.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [WorkingHousehold](WorkingHousehold.md) (1)

**Used by (49):** [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [BusinessInvestment](BusinessInvestment.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [EconomyManager](EconomyManager.md), [EducationCheck](EducationCheck.md), [Game](Game.md), [HealthCheck](HealthCheck.md), [HistorySave](HistorySave.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdBooks](HouseholdBooks.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlow](HouseholdFlow.md), [HouseholdJournal](HouseholdJournal.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingCheck](HousingCheck.md), [HousingChoice](HousingChoice.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [InvestCheck](InvestCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LongPlaytest](LongPlaytest.md), [Migration](Migration.md), [MoneyWordsCheck](MoneyWordsCheck.md), [Offending](Offending.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PromisesFlow](PromisesFlow.md), [RealEstate](RealEstate.md), [ReformFields](ReformFields.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md), [StaffingDrawCheck](StaffingDrawCheck.md)

## Sections

| line | section |
|---:|---|
| 64 | THE TWO ADULT STAGES FORM THEIR OWN HOUSEHOLDS (HS2, 2026-11-19) |
| 120 | THE HOUSEHOLDS REMEMBER (2026-09-11) |
| 196 | THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11) |
| 357 | · reading |
| 397 | READING THE TIER COLUMN HONESTLY |
| 470 | · building |
| 493 | THE ADULTS WHO LEFT WORK ARE STILL AT THE KITCHEN TABLE (2026-09-15) |
| 584 | THE OUT OF WORK STAY WHERE THEY LIVE (HF1, 2026-12-02) |
| 758 | THE POOL'S CHILDREN ARE PLACED WHILE ITS ADULTS LAST (ORB1, 2026-12-02) |
| 1223 | · the children one stage cannot place (HS2, 2026-11-19) |
| 1410 | THE CHILDREN COME HOME WITH THEIR PARENTS (OX1, 2026-11-17) |
| 1541 | THE ARRIVALS' CHILDREN COME WITH THEIR ADULTS (OX2, 2026-11-29) |
| 1695 | WHEN THERE ARE NOT ENOUGH HOMES |
| 1860 | PUTTING HOUSEHOLDS BEHIND DOORS THAT FIT |
| 1889 | TWO SEGMENTS, BECAUSE A STUDIO AND A THREE-BED ARE NOT THE SAME GOOD |
| 2516 | THE ROOM THE PLACEMENT HAS LEFT (0.7.17) |
| 2641 | AND WHEN THEY CANNOT AFFORD ONE |
| 2849 | · saving |

## Enum constants

| line | constant | says |
|---:|---|---|
| 226 | `FamilyModel.Seeker.UNEMPLOYED` |  |
| 226 | `FamilyModel.Seeker.STUDENT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 94 | `FamilyModel.YOUNG_SHARE_OF_BABIES` | `.5` | Of the babies in the families, the share with a young parent (under 35): half. |
| 96 | `FamilyModel.YOUNG_SHARE_OF_CHILDREN` | `.25` | Of the children (6-12), the share with a young parent: a quarter, the parents being six to twelve years older than at the birth. |
| 98 | `FamilyModel.YOUNG_SHARE_OF_TEENS` | `0` | Of the teens (13-17), the share with a young parent: none, so the young form no shape with a teen in it (AdultStage.forms). |
| 146 | `FamilyModel.REFORMING_EACH_MONTH` | `.01` | The share of households that re-form on their own each month. |
| 232 | `FamilyModel.SEEKERS` | `Seeker.values().length` |  |
| 896 | `FamilyModel.TAKE_IN_ROUNDS` | `8` | The rounds takeInLeftOver() lets households of adults alone go in: each places what the adults freed can hold, the last the dust. |
| 1239 | `FamilyModel.CHILD_BANDS` | `3` | The bands of the children in a stage's pool, in its order (babies, children, teens). |
| 1408 | `FamilyModel.SHAPE_TAKE` | `.5` | The share of what is still possible a shape takes in one pass of the builder, every shape but the last: half, so a large family does not eat every child and the couples leave single adults behind. |
| 1460 | `FamilyModel.HOME_PASSES` | `64` | The most passes the children who came back are placed in: each places at least SHAPE_TAKE of every band while the adults last, so this leaves under a child in 10^19. |
| 1693 | `FamilyModel.FIT_ZERO` | `1e-200` | A cell fitTiers() leaves under this share of its stage's households holds none: where the jobs' mix and the shapes' totals cannot both be met with it, the fit's limit is zero, and 500 passes leave a residue that divid... |
| 1933 | `FamilyModel.STUDIO_MAX_SIZE` | `2` | The largest unit that counts as a studio. |
| 2665 | `FamilyModel.MAX_SHARING` | `.85` | Not everybody doubles up, however dear the rent. |
| 2737 | `FamilyModel.COUPLED_SENIORS` | `.55` | What share of a retired band lives as a couple rather than alone. |
| 2738 | `FamilyModel.COUPLED_ELDERS` | `.25` |  |
| 2860 | `FamilyModel.LEGACY_SHAPES` | `{ "SENIOR_ALONE", "SENIOR_COUPLE", "SINGLE_ADULT", "COUPLE", "SINGLE_PARENT",...` | The shapes a save written before the names travelled must be read with. |
| 2882 | `FamilyModel.OUTSIDE_SLOTS` | `outsideSlots(AgeBand.values().length)` | What the people outside the families add to the save: see toSaveArray(). |
| 2927 | `FamilyModel.KIN_SLOTS` | `kinSlots(AgeBand.values().length)` |  |
| 2944 | `FamilyModel.MEMORY_SLOTS` | `FamilyStructure.values().length * PayTier.values().length + 1 + 4` | ...and what the households remember: the formed matrix, whether there is one, the month's four counts. |
| 3052 | `FamilyModel.STAGE_SLOTS` | `2 * FamilyStructure.values().length * PayTier.values().length` | ...and the young part of the matrix and of the record (HS2): shapes by tiers, twice. |
| 3059 | `FamilyModel.ALONE_SLOTS` | `aloneSlots(AgeBand.values().length)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `private final double[][] households` | How many households of each shape, at each pay tier. |
| 62 | `private double unhoused` | Adults left over with no household, which should be zero. |
| 101 | `private final double[][] young` | The young part of each cell of the matrix: households[shape][tier] less this is the established. |
| 148 | `private boolean remembers` |  |
| 149 | `private final double[][] formed` |  |
| 151 | `private boolean haveFormed` |  |
| 152 | `private double lastKept, lastReformed, lastNoLongerFit, lastNew` |  |
| 167 | `private final double[][] formedYoung` | ...the young part of it (HS2): the established are getFormed less this. |
| 219 | `private double outsideAdults` | Adults this month's families were NOT built from: the out of work and the students. |
| 222 | `private final double[] orphans` | Children no family holds, by band. |
| 227 | `private final String label` |  |
| 235 | `private final double[] seekers` | One-adult households of each group looking for a door this month. |
| 238 | `private final double[] seekersSharing` | ...of whom this many live five to a home, with their own kind only. |
| 241 | `private final double[] seekersDoubled` | ...and this many doubled up two to a door, with their own kind only. |
| 244 | `private final double[] seekersUnhoused` | ...and this many with no door at all after both valves. |
| 247 | `private final double[] seekersUnplaced` | What the last match left unplaced, by group, before the valves. |
| 250 | `private final double[] seekersUnplacedHomes` | ...the same, in the households the match counts - a flatshare is one. |
| 253 | `private final double[] unhousedByShape` | Households of each shape the final match and the doubling valve could not place. |
| 256 | `private final double[] unplacedByShape` | Households of each shape the last match left unplaced. |
| 537 | `private final double[] outsideDependants` | Children of the adults who left work but not the house, by band. |
| 540 | `private double atHomeAdults` | Adults outside the families who still live with their dependants. |
| 555 | `private double ownerAdults` | Adults of the owner families (BO1): outside the families, no dependants. |
| 627 | `private double aloneOutOfWork` | The out of work who live alone, taken out of the one-adult households this month: the out of work's own households. |
| 630 | `private final double[] aloneDependants` | ...the children of those households, by band (single parents'). |
| 633 | `private double housedOutOfWorkIn` | The housed out of work this month's families were built with. |
| 787 | `private double lastPoolChildren, lastPoolChildrenHome` |  |
| 790 | `private boolean poolFirst` | A bare build that places the pool's children first, as the memory's builder does (ORB1); package-private, and Game never sets it. |
| 924 | `private double lastTakeInAloneFell, lastTakeInWithChildrenRose, lastTakeInPoolUsed, lastTakeInLeftToBuild` | ...AND WHAT IT DID, READ OFF THE HOUSEHOLDS (REV-HF1 P2): around each take-in that freed anyone, the households of adults alone the matrix lost, the adults its households with children gained, the pool's own adults it... |
| 1462 | `private double lastBackAdults, lastBackChildren, lastBackChildrenHome` |  |
| 1578 | `private double lastArrivedAdults, lastArrivedChildren, lastArrivedChildrenHome` |  |
| 1579 | `private double lastAloneAdultsNeeded, lastAloneAdultsLeft, lastAloneAdultsKept, lastAloneAdultsTakingIn, la...` |  |
| 1719 | `private double doubledUp` |  |
| 1858 | `private long[] lastHomesBySize` | The latest door census from house() or the typed clearing/load projection. |
| 1887 | `private double rentWeight` | What the landlords can bill for, in person-equivalents. |
| 1919 | `private double studioRentWeight` | The part of rentWeight billed on units of size 1-2. |
| 1922 | `private double familyRentWeight` | ...and on units of size 3 and up. |
| 1976 | `private double crowdedHouseholds` | Households living somewhere too small for them. |
| 1979 | `private double refusedByStudio` | Households a studio turned away because they have a child. |
| 2237 | `private double[] occupiedBySize` | Books a let: its weight to the whole, and to the segment the DOOR is in. |
| 2410 | `private double stillUnplaced` | Households both valves failed to place. |
| 2557 | `public final double familyDoorsFree, studiosFree` | Doors of size three and up, and studios, that nobody would be behind. |
| 2559 | `public final double doublingRoom` | Households the families' doubling valve could still take. |
| 2561 | `public final double seeking, withADoor` | Households that want a door (householdsSeekingDoors()), and those that would have one of their own. |
| 2563 | `public final double withDependants, peoplePerHousehold` | The arrivals' mix: the share of their households with a dependant, and people to a household. |
| 2608 | `private java.util.function.Function<Room, Room> typedRoom` | The room the placement has left against a door census, asked of the match rather than worked out from totals (see the banner above). |
| 2667 | `private double pricedOutShares` |  |
| 3277 | `private double carriedUnplaced` | What the save said was left with nowhere, or -1 on a save from before it was carried. |
| 3283 | `private double carriedDoubledUp` | ...and what it said was crowded. |
| 3284 | `private double[] carriedSeekersDoubled` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 49 | 3315 | **type** `public class FamilyModel implements HouseholdBalance.Census` | How the city's people are arranged into households, and what each earns. |

### THE TWO ADULT STAGES FORM THEIR OWN HOUSEHOLDS (HS2, 2026-11-19) (lines 64-119)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 8 | `public static double youngShareOf(AgeBand band)` | Of the dependants of a band, the share living with a young parent; the adults split by the pyramid, not by this. |
| 115 | 4 | `private static double shareOfStage(AgeBand band, AdultStage stage)` | ...and of a stage: the young's share, or the rest for the established. |

### THE HOUSEHOLDS REMEMBER (2026-09-11) (lines 120-195)

| line | len | member | says |
|---:|---:|---|---|
| 155 | 1 | `public void rememberHouseholds(boolean on)` | Switches the memory on; Game does, a bare model does not. |
| 156 | 1 | `public boolean remembersHouseholds()` |  |
| 159 | 1 | `public boolean hasRecord()` | Whether there is a record to keep from - false in a new city and a save from before. |
| 162 | 3 | `public double getFormed(FamilyStructure shape, PayTier tier)` | What the builder formed last month, before the valves. |
| 171 | 5 | `public double getFormed(FamilyStructure shape, PayTier tier, AdultStage stage)` | What one stage formed last month (HS2). |
| 178 | 8 | `private double[][] formedOf(AdultStage stage)` | One stage's part of last month's record, a matrix of its own. |
| 188 | 1 | `public double getLastKept()` | Households kept from last month's record this month. |
| 190 | 1 | `public double getLastReformed()` | Households that re-formed on their own, at REFORMING_EACH_MONTH. |
| 192 | 1 | `public double getLastNoLongerFit()` | Households the pyramid no longer had the people for: a death, a child grown, a lost job. |
| 194 | 1 | `public double getLastNew()` | Households the builder formed from the people left over. |

### THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11) (lines 196-356)

| line | len | member | says |
|---:|---:|---|---|
| 225 | 6 | **type** `public enum Seeker` | The groups of one-adult households the matrix does not hold but the housing match does. |
| 228 | 1 | `Seeker(String label)` _(in FamilyModel.Seeker)_ |  |
| 229 | 1 | `public String label()` _(in FamilyModel.Seeker)_ |  |
| 259 | 1 | `public double getOutsideAdults()` | Adults outside the families this month. |
| 262 | 1 | `public double getOrphans(AgeBand band)` | Children of this band in no household. |
| 264 | 5 | `public double getOrphansTotal()` |  |
| 277 | 9 | `public void setSeekers(double unemployedHoused, double students)` | Tells the match who else wants a door this month, before house(). |
| 287 | 1 | `public double getSeekers(Seeker g)` |  |
| 288 | 1 | `public double getSeekersSharing(Seeker g)` |  |
| 289 | 1 | `public double getSeekersDoubled(Seeker g)` |  |
| 290 | 1 | `public double getSeekersUnhoused(Seeker g)` |  |
| 293 | 4 | `private double seekerHouseholds(int g)` | A group's households as doors see them: one each alone, a fifth each sharing. |
| 303 | 8 | `public double seekerDoorShare(Seeker g)` | What one household of the group pays of a door's rent: all of it alone, a fifth sharing, half doubled up, none with no door. |
| 313 | 5 | `private double seekerDoors(int g)` | Doors a group is behind: alone, and a fifth of one for each sharer. |
| 320 | 5 | `public double householdsSeekingDoors()` | Every household that wants a door: the family matrix, and the seekers outside it. |
| 327 | 4 | `public double seekerUnhousedShare(Seeker g)` | The share of a group with no door. |
| 333 | 1 | `public double getUnhoused(FamilyStructure shape)` | Households of this shape with no door after both valves. |
| 336 | 4 | `public double unhousedShareOf(FamilyStructure shape)` | The share of a shape's households with no door; they pay no rent. |
| 346 | 10 | `public double[] unhousedPeopleByBand()` | People with no door, by band: the families both valves failed, and the seekers their own kind's valves failed. |

### reading (lines 357-396)

| line | len | member | says |
|---:|---:|---|---|
| 359 | 3 | `public double get(FamilyStructure shape, PayTier tier)` |  |
| 364 | 5 | `public double get(FamilyStructure shape, PayTier tier, AdultStage stage)` | The households of one adult stage in a cell (HS2): the two add to get(shape, tier). |
| 371 | 3 | `public double households(FamilyStructure shape, PayTier tier, AdultStage stage)` | The census the households' books are struck by, a stage at a time (HS2): get(shape, tier, stage). |
| 376 | 8 | `public double workingHouseholdsOf(AdultStage stage)` | The working households of one adult stage, every shape and tier (HS2). |
| 385 | 5 | `public double totalOf(FamilyStructure shape)` |  |
| 391 | 5 | `public double totalOf(PayTier tier)` |  |

### READING THE TIER COLUMN HONESTLY (lines 397-469)

| line | len | member | says |
|---:|---:|---|---|
| 412 | 8 | `public double workingHouseholdsIn(PayTier tier)` | Households with an earner at this tier. |
| 422 | 8 | `public double peopleIn(PayTier tier)` | Everybody living in those households - earners, partners and children. |
| 432 | 7 | `public double retiredHouseholds()` | Households with nobody of working age in them. |
| 440 | 7 | `public double retiredPeople()` |  |
| 448 | 5 | `public double totalHouseholds()` |  |
| 454 | 3 | `public double getUnhousedAdults()` |  |
| 459 | 10 | `public double averageHouseholdSize()` | People per household, the figure a housing model would eventually want. |

### building (lines 470-492)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 3 | `public void rebuild(PopulationCohorts cohorts, double[] jobsByTier)` | Rebuilds every household from the current pyramid and job mix. |
| 489 | 3 | `public void rebuild(PopulationCohorts cohorts, double[] jobsByTier, double outsideAdults)` | counted as away: nobody takes a child with them. |

### THE ADULTS WHO LEFT WORK ARE STILL AT THE KITCHEN TABLE (2026-09-15) (lines 493-583)

| line | len | member | says |
|---:|---:|---|---|
| 543 | 1 | `public double getOutsideDependants(AgeBand band)` | Children of this band living with an adult outside the families. |
| 545 | 5 | `public double getOutsideDependantsTotal()` |  |
| 552 | 1 | `public double getAtHomeAdults()` | Adults outside the families who took their children with them. |
| 557 | 1 | `public double getOwnerAdults()` |  |
| 560 | 1 | `public double getOwnerFamilies()` | The owner families this month: two adults each. |
| 568 | 3 | `public void restoreOwnerAdults(double adults)` | On a load: the owner adults the save's census counted (DataSave's, zero on a save from before BO1). |
| 579 | 4 | `public double dependantsPerOutsideHousehold()` | Dependants per outside household, for the cells that carry them. |

### THE OUT OF WORK STAY WHERE THEY LIVE (HF1, 2026-12-02) (lines 584-757)

| line | len | member | says |
|---:|---:|---|---|
| 636 | 1 | `public double getAloneOutOfWork()` | The out of work who live alone this month: their own households, outside the families. |
| 639 | 1 | `public double getHousedOutOfWork()` | The housed out of work the families were built with this month (HF1). |
| 642 | 1 | `public double getAloneDependants(AgeBand band)` | Children of this band in the alone out of work's households. |
| 649 | 3 | `public double outOfWorkAloneShare()` | Of the housed out of work, the share who live alone: their own households, the rest at their family's table. |
| 654 | 5 | `public double dependantsPerAloneHousehold()` | Dependants per alone out-of-work household (HF1): the single parents' children over those households. |
| 661 | 5 | `public double dependantsPerAtHomeHousehold()` | Dependants per household of the adults at home outside the families (the students, the unhoused): the city's rate. |
| 671 | 7 | `public double[] childrenOfAlone(double households)` | The children who go with this many alone out-of-work households, by band: their own, at the households' rate (DRC1: the evicted who leave the city take them). |
| 680 | 3 | `public double countedHouseholds()` | Every household the city counts (HF1): the families' and the alone out of work's, who keep the door they had. |
| 685 | 12 | `private double sharedTableAdults(PayTier only)` | The adults of the households with more than one (HF1): where the out of work at a family's table live. |
| 699 | 3 | `public double getOutOfWorkAtTable()` | The housed out of work at a family's table this month (HF1): the housed less those alone. |
| 708 | 4 | `public double outOfWorkAtTableShare()` | The share of the adults of a household with more than one who are out of work at its table (HF1): the housed out of work's share of the families' adults, the same in every such shape and tier, and none in a single adu... |
| 714 | 4 | `public double outOfWorkAtTable(FamilyStructure shape)` | ...of one cell's grown-ups: the share above in a shape of two adults or more, none otherwise. |
| 720 | 3 | `public double outOfWorkAtTableIn(PayTier tier)` | The out of work at the tables of one tier's households (HF1): what that tier's row is paid their EI by. |
| 729 | 28 | `private void takeOutAlone()` | Takes the alone out of work's households out of the one-adult cells (HF1, the banner above): the housed out of work's share of the families' adults, of every single adult's and single parent's household, tier by tier ... |

### THE POOL'S CHILDREN ARE PLACED WHILE ITS ADULTS LAST (ORB1, 2026-12-02) (lines 758-1222)

| line | len | member | says |
|---:|---:|---|---|
| 796 | 1 | `void placePoolFirst(boolean on)` | Builds the people as the memory's builder builds the people left over, the pool's children first (ORB1): HouseholdMemoryCheck's replica of the builder's answer, which a bare build gave until ORB1. |
| 799 | 1 | `public double getLastPoolChildren()` | The children in the builder's pool this month, both stages (after the arrivals, those back and the kept households). |
| 801 | 1 | `public double getLastPoolChildrenHome()` | ...of whom this many the builder placed in a household. |
| 804 | 4 | `private static void placePool(FamilyStructure[] order, double[] tierShare, double[] rem, double[][] m)` | One stage's pool, its children first (ORB1, the banner above). |
| 824 | 70 | `private double takeInLeftOver(FamilyStructure[] order, double[] tierShare, double[] rem, double[][] m, PopulationCohorts cohort...` | ---- ORB1: A CHILD LEFT OVER TAKES AN ADULT FROM A HOUSEHOLD OF ADULTS ALONE ---- |
| 899 | 8 | `private static double aloneHouseholdsIn(double[][] m)` | The households of adults alone in a stage's matrix: the shapes takeInLeftOver() lets go. |
| 909 | 8 | `private static double adultsWithChildrenIn(double[][] m)` | The adults of a stage's matrix in households with children. |
| 925 | 1 | `double getLastTakeInAloneFell()` |  |
| 926 | 1 | `double getLastTakeInWithChildrenRose()` |  |
| 927 | 1 | `double getLastTakeInPoolUsed()` |  |
| 928 | 1 | `double getLastTakeInLeftToBuild()` |  |
| 938 | 4 | `public void rebuild(PopulationCohorts cohorts, double[] jobsByTier, double awayAdults, double atHomeAdults)` | not at home either - the prisoners. |
| 949 | 4 | `public void rebuild(PopulationCohorts cohorts, double[] jobsByTier, double awayAdults, double atHomeAdults, double ownerAdults)` | are the owner families' (two a company; BO1): no job and no dependants, so they take none with them. |
| 960 | 262 | `public void rebuild(PopulationCohorts cohorts, double[] jobsByTier, double awayAdults, double atHomeAdults, double ownerAdults,...` | everybody else, and those of them who live alone then taken out of the one-adult households, household by household (the banner on the out of work, below). |

### the children one stage cannot place (HS2, 2026-11-19) (lines 1223-1409)

| line | len | member | says |
|---:|---:|---|---|
| 1242 | 7 | `private static void offerChildren(double[] from, double[] to)` | Moves the children a stage's builder left (`from`) into the next stage's pool (`to`), before the orphan section. |
| 1257 | 17 | `private double keepDrawing(double[][] had, FamilyStructure[] order, double[][] m, double[] own, double[] young)` | The established's kept households (2b), out of their own people and, for the children, what the young's kept households left of theirs (`young`). |
| 1276 | 89 | `private double keepFormed(double[][] had, FamilyStructure[] order, double[][] m, double[] remaining, boolean childrenFirst)` | One stage's kept households (2b): last month's record of the stage less the share that re-forms, shrunk to the people the stage has, the households with children first when `childrenFirst` (the established's, OX2); re... |
| 1367 | 30 | `private static void build(FamilyStructure[] order, double[] tierShare, double[] remaining, double[][] m)` | The builder proper (3): every shape in the order takes half of what is still possible, and the last takes the rest. |
| 1399 | 7 | `private void recordFormed()` | What this month's builder formed, before the valves: next month's reference. |

### THE CHILDREN COME HOME WITH THEIR PARENTS (OX1, 2026-11-17) (lines 1410-1540)

| line | len | member | says |
|---:|---:|---|---|
| 1465 | 1 | `public double getLastBackAdults()` | Adults back in the families this month: last month's adults at home less this month's, when that fell, and no more than the families' adults grew by beyond the arrivals' (OX2). |
| 1467 | 1 | `public double getLastBackChildren()` | The children who came back with them, at last month's rate to an adult at home. |
| 1469 | 1 | `public double getLastBackChildrenHome()` | ...of whom this many were placed in a household with them: all, while their adults last. |
| 1480 | 25 | `private void bringHome(double hadAtHome, double[] hadWithThem, double familiesGrew, double youngShare, FamilyStructure[][] orde...` | Places the adults back in the families with their children, after the arrivals and before the kept households and the pool (OX2); see the banner above; `familiesGrew` is the families' adult gain less the arrivals' adu... |
| 1507 | 17 | `private static double placeTogether(double[] group, FamilyStructure[] order, double[] tierShare, double[] remaining, double[][] m)` | Forms a group's households by the builder's order and half a shape, pass after pass, until its children are placed; returns the children placed and takes the group's placed people out of the pool. |
| 1526 | 8 | `private double adultsFormed()` | The adults in last month's formed households: the families' adults when the builder last ran, since the single adults take every adult the other shapes leave. |
| 1535 | 5 | `private static double childrenIn(double[] group)` |  |

### THE ARRIVALS' CHILDREN COME WITH THEIR ADULTS (OX2, 2026-11-29) (lines 1541-1694)

| line | len | member | says |
|---:|---:|---|---|
| 1582 | 1 | `public double getLastArrivedAdults()` | The arrivals' adults in the families this month: the families' adults at the month's net arrivals' share of the city, when it rose. |
| 1584 | 1 | `public double getLastArrivedChildren()` | The children who came with them, band by band at the same share of the families' children. |
| 1586 | 1 | `public double getLastArrivedChildrenHome()` | ...of whom this many were placed in a household with them: all, while their adults last. |
| 1588 | 1 | `public double getLastAloneAdultsNeeded()` | The adults those households need, and the adults the families with children left for them. |
| 1589 | 1 | `public double getLastAloneAdultsLeft()` |  |
| 1591 | 1 | `public double getLastAloneAdultsKept()` | ...and the adults in the households of adults alone kept: every adult left them, up to what they need. |
| 1593 | 1 | `public double getLastAloneAdultsTakingIn()` | ...less these: the adults of kept households of adults alone let go to take in the children left over (ORB1, takeInLeftOver()). |
| 1595 | 1 | `public double getLastAloneLetGo()` | ...and those households, let go: in getLastNoLongerFit() beside the households short of their own bands. |
| 1598 | 16 | `private double arrive(PopulationCohorts cohorts, FamilyStructure[][] orders, double[] tierShare, double[][] rem, double[][][] b...` | Places the month's arrivals in the families with their children, before the kept households; returns the arrivals' adults. |
| 1632 | 54 | `private static void fitTiers(FamilyStructure[] shapes, double[] tierShare, double[][] households)` | THE PAY TIERS FOLLOW THE JOBS, and each shape keeps its total. |

### WHEN THERE ARE NOT ENOUGH HOMES (lines 1695-1859)

| line | len | member | says |
|---:|---:|---|---|
| 1722 | 5 | `public double getDoubledUpHouseholds()` | Households with no door of their own, living in somebody else's: the families', and the seekers' with their own kind. |
| 1728 | 3 | `public double getSharedHouseholds()` |  |
| 1733 | 1 | `public double getDoubledUpFamilies()` | The families' own doubled-up households - guests in somebody else's home - without the seekers'. |
| 1741 | 4 | `public double doubledUpShare()` | The share of the families' households living crowded because of doubling up: every guest and the host they moved in with. |
| 1750 | 7 | `public double seekerCrowdedShare(Seeker g)` | The share of a seeker group WITH a door who are crowded: five to a home with their own kind, or two to a door - guest and host alike. |
| 1759 | 7 | `public double homesNeeded()` | Homes actually occupied, counting doubled-up households as one home. |
| 1789 | 12 | `public double minimumHomesTolerable()` | The fewest homes this household mix could crowd into before somebody would genuinely have nowhere to go. |
| 1835 | 17 | `private double doorsThatCannotHelp()` | Doors the city has that the households who need one cannot enter. |

### PUTTING HOUSEHOLDS BEHIND DOORS THAT FIT (lines 1860-1888)

### TWO SEGMENTS, BECAUSE A STUDIO AND A THREE-BED ARE NOT THE SAME GOOD (lines 1889-2515)

| line | len | member | says |
|---:|---:|---|---|
| 1924 | 1 | `public double studioRentWeight()` |  |
| 1925 | 1 | `public double familyRentWeight()` |  |
| 1928 | 3 | `public static boolean needsFamilyDoor(FamilyStructure shape)` | Whether a household of this shape needs a door a child is allowed in. |
| 1936 | 8 | `public double studioSeekers()` | Households that could live in a studio: adults only, one or two of them - the seekers outside the families among them. |
| 1946 | 7 | `public double familySeekers()` | Households that need a door of size three or more. |
| 1962 | 1 | `public double studioSeekerHeads()` | The PEOPLE in each segment, as opposed to the households. |
| 1964 | 1 | `public double familySeekerHeads()` |  |
| 1966 | 8 | `private double seekerHeads(boolean family)` |  |
| 1996 | 1 | `public double rentWeight()` | The rent base: what the let homes add up to, in people of capacity. |
| 2011 | 1 | `public void setRentWeight(double weight)` | Puts back the weight the month was actually billed on. |
| 2020 | 5 | `public void setRentWeight(double studio, double family)` | Puts back BOTH weights the month was billed on. |
| 2027 | 5 | `void restoreRentWeight(double total, double studio, double family)` | Restore the three saved aggregates without changing their accumulation rounding. |
| 2032 | 1 | `public double getCrowdedHouseholds()` |  |
| 2033 | 1 | `public double getRefusedByStudio()` |  |
| 2036 | 3 | `public static double rentWeightOf(int unitSize)` | What one let home of this size bills, whoever is in it. |
| 2055 | 10 | `public double marginalRentWeight(int unitSize)` | What one more home of this size would earn, in person-equivalents. |
| 2072 | 16 | `public double house(long[] homesBySize)` | Matches households to homes by size, and reports what would not fit. |
| 2099 | 4 | `static double packingRounding(double households)` | What the packing's own arithmetic may leave of households it placed exactly, at a size of `households` (OE1): MoneyAudit's rule in households for dollars, RELATIVE_TOLERANCE of the size and never under ULP_STEPS of a ... |
| 2115 | 113 | `private double[] match(long[] homesBySize, double[] free, boolean record)` | The match itself: house() when it records, and the room the placement has left when it does not (roomLeft(), 0.7.17) - one loop, so the two cannot come to disagree about who fits where. |
| 2240 | 1 | `public double[] occupiedBySize()` | Actual lets by door size; BO1-H's owner-family seekers belong in the match. |
| 2243 | 1 | `public void beginTypedHousing(long[] homes)` | Starts the single typed housing pass; the existing bare-model valves remain available to their fixtures. |
| 2246 | 15 | `public double shareForTypedHousing(Household source, double groups)` | Only unplaced singles enter a newly funded sharing group; financial stocks move by the existing census path. |
| 2263 | 43 | `public void acceptTypedHousing(java.util.List<HousingChoice.Demand> demand, HousingChoice.Result result, java.util.List<Househo...` | RES3 projects the single typed clearing into the existing crowding and rent readers. |
| 2307 | 7 | `private void bill(int unitSize, double homes)` |  |
| 2320 | 7 | `public void squeeze(long homesAvailable)` | Crowds households until they fit the homes available. |
| 2335 | 63 | `public void squeezeUnplaced(double excess)` | The same two valves, on households house() could not place. |
| 2411 | 1 | `public double getStillUnplaced()` |  |
| 2421 | 94 | `public void noteUnplaced(double left)` | Records what the FINAL match left over, after both valves have run. |

### THE ROOM THE PLACEMENT HAS LEFT (0.7.17) (lines 2516-2640)

| line | len | member | says |
|---:|---:|---|---|
| 2555 | 46 | **type** `public static final class Room` | What the placement could still take, and the arithmetic it was struck from. |
| 2565 | 10 | `Room(double familyDoorsFree, double studiosFree, double doublingRoom, double seeking, double withADoor, double withDependants, ...` _(in FamilyModel.Room)_ |  |
| 2589 | 6 | `public double households()` _(in FamilyModel.Room)_ | Households of the arrivals' mix the placement could still take. |
| 2597 | 3 | `public double people()` _(in FamilyModel.Room)_ | ...and as people, at the arrivals' own people to a household. |
| 2610 | 1 | `public void setTypedRoom(java.util.function.Function<Room, Room> projection)` | Derived city context; bare fixtures keep the size-only projection. |
| 2611 | 29 | `public Room roomLeft(long[] homesBySize)` |  |

### AND WHEN THEY CANNOT AFFORD ONE (lines 2641-2848)

| line | len | member | says |
|---:|---:|---|---|
| 2670 | 1 | `public double getPricedOutShares()` | Flatshares formed because a wage could not cover a home, not because there was none. |
| 2675 | 21 | `public void shareByAffordability(double[] pressure)` |  |
| 2698 | 10 | `private void shareSingles(int t, double moving)` | Five singles at a tier into one flatshare, the young among them in the share they hold of the tier's singles, so each stage's flatshares are its own singles' (HS2). |
| 2717 | 8 | `public void shareSeekersByAffordability(double[] pressure)` | The seekers' own affordability valve: the share of each group living alone who share five to a home rather than go short. |
| 2748 | 24 | `private void placeRetired(AgeBand band, FamilyStructure coupleShape, FamilyStructure aloneShape, double people, boolean keep, d...` | One retired band into its own two shapes. |
| 2774 | 10 | `private static double capacityFor(FamilyStructure shape, double[] remaining)` | How many of this shape the remaining people could fill. |
| 2786 | 14 | `private static void place(FamilyStructure shape, double count, double[] tierShare, double[] remaining, double[][] m)` | Commits a number of households of one shape, split across the tiers, to one stage's matrix. |
| 2809 | 8 | `private static FamilyStructure[] byDependantsDescending()` | Working-age shapes, most dependants first, then most adults. |
| 2833 | 3 | `private static FamilyStructure[] formableShapes()` | The shapes rebuild() may actually form, in the order it forms them. |
| 2838 | 10 | `private static FamilyStructure[] formableShapes(AdultStage stage)` | ...the shapes one adult stage forms, in the same order (HS2): the young form none with a teen and no two-child family, and SINGLE_ADULT stays last in both. |

### saving (lines 2849-3363)

| line | len | member | says |
|---:|---:|---|---|
| 2867 | 6 | `public static String[] saveShapes()` | The shape names this build would write beside the matrix. |
| 2875 | 5 | `private static FamilyStructure shapeNamed(String name)` | The shape of that name, or null if this build has no such shape. |
| 2899 | 3 | `private static int outsideSlots(int bands)` | The same block measured against a SAVE's band count, not this build's. |
| 2903 | 3 | `private static int outsideSlots(int bands, int shapes)` |  |
| 2908 | 3 | `private static int memorySlots(int shapes)` | The formed-household memory, measured against a SAVE's shape count. |
| 2923 | 3 | `private static int kinSlots(int bands)` | The children who went out of work with their parent, appended 2026-09-15 as a TAIL rather than widened into the outside block. |
| 2939 | 3 | `public static int slotsBeforeMemory()` | Slots a save carries before the formed-household memory. |
| 2957 | 93 | `public double[] toSaveArray()` | Flattened row by row. |
| 3055 | 3 | `static int aloneSlots(int bands)` | The out of work's own households (HF1), at a save's own band count: the housed, the alone, their children by band. |
| 3062 | 3 | `static int stageSlots(int shapes)` | The stages' block, at a save's own shape count. |
| 3103 | 3 | `public void restore(double[] saved)` | Puts the households back. |
| 3107 | 3 | `public void restore(String[] bands, double[] saved)` |  |
| 3121 | 144 | `public void restore(String[] bands, String[] shapes, double[] saved)` | BOTH AXES COME FROM THE SAVE. |
| 3267 | 5 | `private static AgeBand bandNamed(String name)` | The band of that name, or null if this build has no such band. |
| 3296 | 3 | `public void adoptCarriedUnplaced()` | The saved residual wins over the load path's one-pass re-derivation. |
| 3325 | 7 | `public void adoptCarriedDoubling()` | The saved crowding wins over the load path's one-pass re-derivation. |
| 3333 | 30 | `public void reset()` |  |

