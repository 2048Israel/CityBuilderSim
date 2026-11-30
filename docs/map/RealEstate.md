# RealEstate.java - 1,223 lines · 108 methods · 10 constants · sectors

`ham/citybuildersim/sectors/RealEstate.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The landlords. Own every home in the city and let them by the month.
> 
> THE LARGEST SECTOR CLASS, because rent is the most-argued price in the
> game and none of the argument belongs in the template. What it overrides:
> 
>   the price     two rents, per person of dwelling capacity - family doors
>                 and studios - each walking a twelfth of the way a month
>                 toward a target struck from what a new home costs, how
>                 tight its segment is, and what the standing stock costs to
>                 hold. See TWO RENTS and RENT AS A MARKET below, kept from
>                 the old CommercialHandler because the reasoning is the
>                 mechanic.
>   the sale      HOUSING to the households, billed off the actual match -
>                 FamilyModel puts households behind doors that fit them and
>                 hands back the weight each segment bills on.
>   planning      off jobs, not population: population is capped by housing,
>                 so a landlord that watched population would conclude
>                 demand had stopped exactly when it was the one causing
>                 the shortage. And a shortage of family doors is its own
>                 reason to build, which more studios cannot answer.
>   shrinking     an occupied home is never scrapped out from under anyone,
>                 and a segment with no doors to spare sheds nothing.
> 
> Everything else - the books, the credit, the listing, the property tax on
> the whole stock, the repair order it places with the builders - is the
> template's.
> 
> ======================================================================
> RENT
> 
> WHAT IT USED TO BE: $350 a month PER RESIDENT. Babies paid rent. Measured
> on a city of 1,218, rent came to 106% of the entire wage bill and a large
> family was bankrupt before it bought food. WHAT IT IS NOW: one household,
> one rent, scaled by how big the home is - charged per person of DWELLING
> CAPACITY, not per resident, because a flat is what a landlord charges for.
> 
> RENT AS A MARKET. Jerus: "real estates margin, plus homes vs households
> both ways, with lag", and rent should be free to leave affordability
> entirely rather than being capped the way the shelf price is. A cost
> floor, a scarcity multiple, and a lag:
> 
>   THE FLOOR is what it costs to supply one more person of capacity - the
>   cheapest residential building the city could put up, at today's
>   materials and today's land, over the return a landlord wants. Expensive
>   land and expensive concrete reach households through their rent.
>   THE MULTIPLE is households against front doors, both ways and unbounded.
>   Short of doors, rent rises without limit; overbuild and it falls below
>   cost and the landlords eat it, which is what makes overbuilding a real
>   mistake rather than a free one.
>   THE LAG is a twelve-month lease: a twelfth of tenancies come up for
>   renewal each month, so a twelfth of the gap closes each month.
> 
> Unbounded is safe because dear rent empties the city - through the
> household balance sheet, which discharges households that cannot meet
> their fixed costs and sends a share of them away. The runaway has a brake
> with people in it.
> 
> TWO RENTS, BECAUSE THERE ARE TWO DECISIONS. Jerus: "theyll rent at zero
> profit, but they wont build more if new rent is zero profit." THE FLOOR -
> rentBreakEven() - is what the EXISTING stock costs to hold this month, per
> ... (39 more lines in the source)

**Uses:** [BusinessInvestment](BusinessInvestment.md) (11), [BuildingsTemplate](BuildingsTemplate.md) (10), [FamilyModel](FamilyModel.md) (9), [HousingInventory](HousingInventory.md) (6), [Game](Game.md) (5), [Trade](Trade.md) (4), [HousingMarket](HousingMarket.md) (3), [Parking](Parking.md) (3), [HomeMarket](HomeMarket.md) (3), [PayTier](PayTier.md) (3), [Good](Good.md) (2), [Retail](Retail.md) (2), [MoneyAudit](MoneyAudit.md) (2), [SectorStatements](SectorStatements.md) (2), [Formats](Formats.md) (2), [Sector](Sector.md) (1), [BuildingType](BuildingType.md) (1), [Markets](Markets.md) (1), [GoodsMarket](GoodsMarket.md) (1), [HousingChoice](HousingChoice.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [NewUnit](NewUnit.md) (1)

**Used by (30):** [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [DiscoveryCheck](DiscoveryCheck.md), [EconomyManager](EconomyManager.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdCheck](HouseholdCheck.md), [HousingCheck](HousingCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [InvestCheck](InvestCheck.md), [LabourCheck](LabourCheck.md), [LongPlaytest](LongPlaytest.md), [Migration](Migration.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [RoadCheck](RoadCheck.md), [SectorFlow](SectorFlow.md), [SectorScreen](SectorScreen.md), [Sectors](Sectors.md), [StaffingDrawCheck](StaffingDrawCheck.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md)

## Sections

| line | section |
|---:|---|
| 205 | · the prices |
| 234 | · the doors |
| 288 | INPUTS FROM THE CITY, set each month by EconomyManager and Game |
| 417 | · readers |
| 469 | THE PRICE |
| 659 | THE SALE, at the bottom of the month |
| 703 | PLANNING - off jobs, and off the segment that is short |
| 1069 | THE SCREEN |
| 1144 | SAVE, RESET, THE REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 151 | `RealEstate.TARGET_RENT_BURDEN` | `.30` | What share of a working household's income rent should take. |
| 154 | `RealEstate.REFERENCE_EARNERS` | `2` | The household the yardstick is struck against: a couple both working... |
| 157 | `RealEstate.REFERENCE_HOME_CAPACITY` | `4` | ...in a home for four. |
| 165 | `RealEstate.LANDLORD_YIELD` | `.058` | What a landlord wants back each year for what the building cost. |
| 188 | `RealEstate.MAINTENANCE_PER_YEAR` | `.01` | Repairs: one percent a year of what a building cost to put up, placed as a real order with the builders in the building's own inputs. |
| 191 | `RealEstate.SCARCITY_ELASTICITY` | `1.0` | How hard rent answers a shortage of front doors. |
| 194 | `RealEstate.GLUT_PRESSURE` | `1.0` | Households a door below which a segment is in glut and its rent is not lifted to cover the carry, an empty flat being the landlord's loss (Jerus, 2026-10-31, RN1). |
| 197 | `RealEstate.LEASE_MONTHS` | `12` | The lease, in months, which is also the lag. |
| 200 | `RealEstate.BUILD_MARGIN` | `.33` | The margin a new building has to clear over its own costs to be worth putting up. |
| 203 | `RealEstate.MIN_HOMES_FOR_A_MARKET` | `10` | Below this many front doors the ratio stops meaning anything. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 123 | `private final ham.citybuildersim.HousingMarket housingMarket` |  |
| 126 | `private final ham.citybuildersim.Parking parking` | RES4: the parking pools beside the housing market: one per housing recipe, struck once a month after the homes clear. |
| 129 | `private final ham.citybuildersim.HomeMarket homeMarket` | HO1: the market for the homes households own, beside the housing market and the parking pools; the wiring slice runs its month. |
| 208 | `private double rentPrice` | Rent per person of dwelling capacity, family doors. |
| 211 | `private double studioRentPrice` | The studio price, per person of capacity. |
| 217 | `private double wageAnchor` | The unskilled wage the founding rent is struck on (R0d): PayTier's in every city but one founded the 1900 way, which opens on 1901's (WageLadder.anchor()). |
| 231 | `private double lastRentTarget` |  |
| 232 | `private double lastStudioTarget` |  |
| 236 | `private long homes` |  |
| 237 | `private double occupiedHomes` |  |
| 239 | `private long household` | Household CAPACITY - the people the residential buildings hold. |
| 240 | `private long population` |  |
| 241 | `private double householdCount` |  |
| 242 | `private double marginalHousingCost` |  |
| 245 | `private double structurePerCapacity` | What supplying one more person of capacity costs, land included - the cheapest home. |
| 246 | `private double landPerCapacity` |  |
| 248 | `private double studioCostPerCapacity` | ...and per segment, off the cheapest building that segment can supply. |
| 249 | `private double familyCostPerCapacity` |  |
| 253 | `private double ownedCapacity` | Last counted RE-owned places, from HousingInventory including sites, excluding the founding endowment. |
| 255 | `private double loadedCapacity` | ...the count a save held, waiting for the load's rebuild to have counted (RN2): see restoreLoadedCapacity(); NaN when none waits (a count of none is a count: REV-FB16). |
| 262 | `private double strandedDebtShare` | The share, in [0,1], of the company's debt whose homes are gone (RN1, 2026-11-09): Game.retire sells the land back and leaves the mortgage on the company, so what is left of the debt is the closed homes' and not the s... |
| 264 | `private long studioHomes, familyHomes` |  |
| 265 | `private double studioSeekers, familySeekers` |  |
| 266 | `private double studioSeekerHeads, familySeekerHeads` |  |
| 269 | `private double studioRentWeight, familyRentWeight` | What the households behind the doors add up to, per segment. |
| 271 | `private double rBilledStudioWeight, rBilledFamilyWeight` | The weights the month's rent was actually billed on. |
| 273 | `private double rRentIncome` |  |
| 434 | `private double heldElsewhereCapacity` | The places the HOUSEHOLDS, estates and leavers hold, which Real Estate still operates and does not own (HO1): told with the count of what it owns (EconomyManager.repriceHousingCosts()), 0 while no home is sold. |
| 597 | `private double expectedMonthly` | Expected inflation a month, which each rent drifts at between leases (0.7.43): told by Game before the month's sale; never saved. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 122 | 1102 | **type** `public final class RealEstate extends Sector` | The landlords. |
| 124 | 1 | `public ham.citybuildersim.HousingMarket housingMarket()` |  |
| 127 | 1 | `public ham.citybuildersim.Parking parking()` |  |
| 130 | 1 | `public ham.citybuildersim.HomeMarket homeMarket()` |  |
| 136 | 1 | `public void parkingRecovered(double amount)` | RES4: the common account's share of the facility's carry, paid to its manager at cost (spec section 9). |
| 141 | 1 | `public void homeCostsRecovered(double amount)` | HO1: what the owners pay it for their homes' private costs (HouseholdBalance's owner bills) and what a forced sale's proceeds pay of a seller's cost claims: reimbursement at cost (markup 0), booked as upkeep sold like... |
| 148 | 1 | `public boolean reimbursedUpkeepIsExempt()` | Its upkeep "sold" is the owners' common and private costs it is reimbursed at cost (markup 0): not a supply it makes of the city's tax. |

### the prices (lines 205-233)

| line | len | member | says |
|---:|---:|---|---|
| 220 | 3 | `public void setWageAnchor(double anchor)` | Takes the founding wage a reset seeds the rent from (R0d); the standing rents are left where they are, as a load restores them. |
| 225 | 5 | `public void foundOn(double anchor)` | A city founded on a wage (R0d): the anchor, and both rents at the rent for it, as a fresh sector opens at PayTier's. |

### the doors (lines 234-287)

| line | len | member | says |
|---:|---:|---|---|
| 275 | 7 | `public RealEstate()` |  |
| 284 | 3 | `public static double rentFor(double unskilledWage)` | Rent per person of capacity at a given unskilled wage: the founding value and the yardstick. |

### INPUTS FROM THE CITY, set each month by EconomyManager and Game (lines 288-416)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 1 | `public void setHomes(long homes)` |  |
| 300 | 5 | `public void setOccupiedHomes(double occupied)` | How many doors have somebody behind them. |
| 306 | 1 | `public void setHousehold(long capacity)` |  |
| 307 | 1 | `public void setPopulation(long population)` |  |
| 308 | 1 | `public void setHouseholdCount(double count)` |  |
| 309 | 1 | `public void setMarginalHousingCost(double perCapacity)` |  |
| 311 | 4 | `public void setHousingCosts(double structurePerCapacity, double landPerCapacity)` |  |
| 316 | 4 | `public void setSegmentHousingCosts(double studioPerCapacity, double familyPerCapacity)` |  |
| 332 | 11 | `public void setOwnedHousingCapacity(double capacity)` | Told by the economy each month. |
| 353 | 4 | `public void restoreLoadedCapacity()` | The count the save held put back, once the load's rebuild has counted (RN2, 2026-11-22; Game.rebuildSimulationState(), after the economy's updateEcon()). |
| 359 | 1 | `public double strandedDebtShare()` | The share of the debt whose homes are closed (RN1): see setOwnedHousingCapacity(). |
| 362 | 1 | `public double carriedInterest()` | The interest of the homes still standing: all of it but the closed homes' share (RN1). |
| 379 | 11 | `public void homesSold(double capacitySold, double debtBefore, double debtAfter)` | HOMES SOLD TO HOUSEHOLDS, with their mortgage prepaid at the sale (HO1). |
| 397 | 10 | `public void setSegments(long studioHomes, long familyHomes, double studioSeekers, double familySeekers, double studioSeekerHead...` | Real Estate holds every home it has and never retires one for money (HO1; the brief, item 10: "stop residential financial demolition immediately"; spec-real-estate 10: "hold unsold structures and their carrying bills"). |
| 409 | 4 | `public void setRentWeight(double studio, double family)` | Both halves, from FamilyModel.house(). |
| 415 | 1 | `public void setRentWeight(double weight)` | The old single-weight setter: everything in the family half. |

### readers (lines 417-468)

| line | len | member | says |
|---:|---:|---|---|
| 419 | 1 | `public long getHomes()` |  |
| 420 | 1 | `public double getOccupiedHomes()` |  |
| 421 | 1 | `public long getHousehold()` |  |
| 422 | 1 | `public double getHouseholdCount()` |  |
| 423 | 1 | `public double getMarginalHousingCost()` |  |
| 424 | 1 | `public double getStructurePerCapacity()` |  |
| 425 | 1 | `public double getLandPerCapacity()` |  |
| 426 | 1 | `public double getStudioCostPerCapacity()` |  |
| 427 | 1 | `public double getFamilyCostPerCapacity()` |  |
| 429 | 1 | `public double getOwnedHousingCapacity()` | The last inventory count used to allocate the debt; the live inventory is BuildingManager.getHousingInventory(). |
| 435 | 1 | `public void setHeldElsewhereCapacity(double capacity)` |  |
| 436 | 1 | `public double getHeldElsewhereCapacity()` |  |
| 437 | 1 | `public long getStudioHomes()` |  |
| 438 | 1 | `public long getFamilyHomes()` |  |
| 439 | 1 | `public double getStudioSeekers()` |  |
| 440 | 1 | `public double getFamilySeekers()` |  |
| 441 | 1 | `public double getStudioSeekerHeads()` |  |
| 442 | 1 | `public double getFamilySeekerHeads()` |  |
| 443 | 1 | `public double getRentWeight()` |  |
| 444 | 1 | `public double getStudioRentWeight()` |  |
| 445 | 1 | `public double getFamilyRentWeight()` |  |
| 446 | 1 | `public double getBilledRentWeight()` |  |
| 447 | 1 | `public double getBilledStudioWeight()` |  |
| 448 | 1 | `public double getBilledFamilyWeight()` |  |
| 449 | 1 | `public double getRentPrice()` |  |
| 450 | 1 | `public double getStudioRentPrice()` |  |
| 451 | 1 | `public double getRentTarget()` |  |
| 452 | 1 | `public double getStudioRentTarget()` |  |
| 454 | 1 | `public double getRentIncomeBilled()` | Rent billed in the month last sold - the figure the households were charged. |
| 456 | 1 | `public void setRentPrice(double price)` |  |
| 457 | 1 | `public void setStudioRentPrice(double price)` |  |
| 460 | 1 | `public double averageHomeSize()` | Capacity per front door, averaged over whatever the city has built. |
| 463 | 5 | `public double averageHouseholdSize(boolean family)` | Average household size in one segment. |

### THE PRICE (lines 469-658)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 9 | `public double rentBreakEven()` | What the standing stock costs to hold this month, per person of capacity - this month's actual maintenance, property tax and interest over the capacity they are spread across. |
| 507 | 5 | `public double rentRequired()` | What a landlord WANTS on a new building, before scarcity: the yield on what the cheapest home costs. |
| 514 | 5 | `public double rentRequired(boolean family)` | The same required return, on the cheapest home THIS segment can supply. |
| 521 | 4 | `public double rentFloor()` | The floor under rent: the measured break-even, or the required return while there is nothing to measure. |
| 527 | 4 | `public double housingPressure()` | Households per front door: above one is a shortage, below one a glut. |
| 532 | 4 | `private double segmentPressure(long doors, double seekers)` |  |
| 537 | 1 | `public double studioPressure()` |  |
| 538 | 1 | `public double familyPressure()` |  |
| 540 | 1 | `public double rentScarcityMultiple()` |  |
| 542 | 4 | `public double scarcityMultipleOf(double pressure)` |  |
| 547 | 1 | `public double rentTarget()` |  |
| 548 | 1 | `public double studioRentTarget()` |  |
| 563 | 7 | `private double targetFor(double pressure, boolean family)` | One segment's target: what its own next building costs, times how tight that segment is, lifted so the COMPANY still covers its carry. |
| 572 | 4 | `public boolean glutWaivesLift(boolean family)` | Whether this leg is in glut with a carry lift waiting that its glut has waived (RN1). |
| 584 | 11 | `private double carryLift()` | How far short of the carry the two legs come, struck on their own costs, weighted by what is actually billed. |
| 600 | 3 | `public void setExpectedMonthly(double monthly)` | Told by Game each month (Expectations.monthlyExpected()); anything not finite is ignored. |
| 613 | 16 | `public void repriceRent()` | Moves each rent a lease-length closer to what its market says it should be - in logs since 0.7.43, and drifting with expected inflation as it goes: the one form every seller in the city prices by (Retail.stickyPrice()... |
| 631 | 6 | `public double getAverageRentPaid()` | CPI rent level: like-for-like paid class prices, chained on the preceding month's occupied doors. |
| 639 | 6 | `public double blendedRentTarget()` | Where that average is heading - the invariant HousingCheck asserts the break-even against. |
| 651 | 7 | `public double getRentIncome()` | The month's rent, billed off the actual match: each segment's weight at its own price. |

### THE SALE, at the bottom of the month (lines 659-702)

| line | len | member | says |
|---:|---:|---|---|
| 664 | 25 | `public void sellOwnPriced(Markets markets, Game game)` |  |
| 695 | 3 | `public void endOfMonth(Game game)` | Rent walks here, and only here: moving a lagged price one step toward its target IS a month passing, and the load path must not do it. |
| 701 | 1 | `public double getInventoryValue()` | The landlords hold no stock: a home is not a unit in a warehouse. |

### PLANNING - off jobs, and off the segment that is short (lines 703-1068)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 1 | `public boolean ordersOnlyWhatItCanStaff()` | False (HD1): the landlords build homes before anyone can staff them. |
| 716 | 155 | `public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game)` |  |
| 873 | 3 | `public double doorShortfall(boolean family)` | Households in one segment with no door of their own, or fewer than none. |
| 883 | 3 | `private double doorsWanted(boolean family)` | The same shortfall as a planner reads it: less the doors of that segment already on the landlords' sites (0.7.17) - see plan(), "AND SO DO THE HOMES ON SITE". |
| 888 | 12 | `private double doorsOnSite(boolean family)` | Doors of one segment on the landlords' sites. |
| 902 | 3 | `private double capacityOnSite()` | People of capacity on the landlords' sites. |
| 910 | 4 | `public double monthsOfWorkOnSite()` | Months of the builders' site output the landlords' sites owe (0.7.17), for the investor page. |
| 916 | 4 | `private boolean hasDoorsToSpare(BuildingsTemplate t)` | Whether the segment this template belongs to has spare doors. |
| 927 | 7 | `public double latentHeadShortfall()` | The head shortage plan() would see if it were asked right now - for the credit check, and the harnesses. |
| 942 | 7 | `private double fillableDoors(BuildingsTemplate t, double headShortfall)` | How many of this template's doors the city would actually put somebody in: a studio only a studio-seeker; a family unit a family first and then a studio-seeker the studios have no room for. |
| 956 | 8 | `private double doorsNeeded(boolean family, double headShortfall)` | Doors one segment is short: households here with nowhere, plus the ones the job market is about to bring, at the segment's own household size. |
| 966 | 4 | `public double priceForSegment(BuildingsTemplate t)` | The price the segment this template belongs to is charging. |
| 979 | 10 | `public double estimatedMonthlyProfit(NewUnit u, BusinessInvestment plans)` | What the city's households would pay for it, not what it would collect if it were full. |
| 992 | 3 | `public double[] retirementDemandAndCapacity(Game game)` | Housing: demand is people actually living in it. |
| 1027 | 19 | `public boolean mayRetire(BuildingsTemplate t)` | A residential holding is only sheddable if ITS OWN segment has doors to spare - AND NOBODY IN THE CITY IS SHARING A DOOR THEY DID NOT CHOOSE. |
| 1048 | 10 | `public long limitSpareRetirement(BuildingsTemplate t, long quantity, double keepAtLeast)` | Every class of a retired structure must come from actual vacant RE titles. |
| 1060 | 4 | `public String noRetirementReason(boolean distress)` |  |
| 1067 | 1 | `public double unitsOf(BuildingsTemplate t)` | People, not doors: the measure the spare-capacity rule counts in. |

### THE SCREEN (lines 1069-1143)

| line | len | member | says |
|---:|---:|---|---|
| 1075 | 1 | `public ham.citybuildersim.SectorStatements.Format statementFormat()` | Its formal statements' format (0.7.74, spec-sector-statements 4.6): a landlord, whose middle line is its net operating income, before its mortgages. |
| 1078 | 1 | `public String inputLabel()` |  |
| 1081 | 1 | `public boolean hasPlantBlock()` |  |
| 1084 | 59 | `public List<Line> ownLines(Game game)` |  |

### SAVE, RESET, THE REFORM (lines 1144-1223)

| line | len | member | says |
|---:|---:|---|---|
| 1149 | 16 | `protected void saveExtras(Map<String, Double> extras)` |  |
| 1167 | 18 | `protected void restoreExtras(Map<String, Double> extras)` |  |
| 1187 | 18 | `protected void resetExtras()` |  |
| 1208 | 15 | `protected void redenominateExtras(double scale)` | The prices and the per-capacity costs are money; the doors, the weights and the rates are not. |

