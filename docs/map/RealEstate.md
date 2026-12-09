# RealEstate.java - 1,296 lines · 115 methods · 10 constants · sectors

`ham/citybuildersim/sectors/RealEstate.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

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

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (13), [BusinessInvestment](BusinessInvestment.md) (12), [FamilyModel](FamilyModel.md) (9), [HousingInventory](HousingInventory.md) (6), [HousingMarket](HousingMarket.md) (5), [Game](Game.md) (5), [Trade](Trade.md) (4), [Parking](Parking.md) (3), [HomeMarket](HomeMarket.md) (3), [PayTier](PayTier.md) (3), [Good](Good.md) (2), [Retail](Retail.md) (2), [MoneyAudit](MoneyAudit.md) (2), [NewUnit](NewUnit.md) (2), [SectorStatements](SectorStatements.md) (2), [Formats](Formats.md) (2), [Sector](Sector.md) (1), [BuildingType](BuildingType.md) (1), [PowerDispatch](PowerDispatch.md) (1), [Markets](Markets.md) (1), [GoodsMarket](GoodsMarket.md) (1), [HousingChoice](HousingChoice.md) (1), [BuildingsStacks](BuildingsStacks.md) (1)

**Used by (32):** [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [DiscoveryCheck](DiscoveryCheck.md), [EconomyManager](EconomyManager.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdCheck](HouseholdCheck.md), [HousingCheck](HousingCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [InvestCheck](InvestCheck.md), [LabourCheck](LabourCheck.md), [LongPlaytest](LongPlaytest.md), [Migration](Migration.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PopulationCheck](PopulationCheck.md), [RES5Check](RES5Check.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [RoadCheck](RoadCheck.md), [SectorFlow](SectorFlow.md), [SectorScreen](SectorScreen.md), [Sectors](Sectors.md), [StaffingDrawCheck](StaffingDrawCheck.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md)

## Sections

| line | section |
|---:|---|
| 204 | · the prices |
| 233 | · the doors |
| 282 | · WHAT A HOME DRAWS BY THE YEAR (PW8, the orchestrator's fold of HDY1's early draw, 2026-12-08) |
| 320 | INPUTS FROM THE CITY, set each month by EconomyManager and Game |
| 454 | · readers |
| 506 | THE PRICE |
| 696 | THE SALE, at the bottom of the month |
| 740 | PLANNING - off jobs, and off the segment that is short |
| 1142 | THE SCREEN |
| 1217 | SAVE, RESET, THE REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 150 | `RealEstate.TARGET_RENT_BURDEN` | `.30` | What share of a working household's income rent should take. |
| 153 | `RealEstate.REFERENCE_EARNERS` | `2` | The household the yardstick is struck against: a couple both working... |
| 156 | `RealEstate.REFERENCE_HOME_CAPACITY` | `4` | ...in a home for four. |
| 164 | `RealEstate.LANDLORD_YIELD` | `.058` | What a landlord wants back each year for what the building cost. |
| 187 | `RealEstate.MAINTENANCE_PER_YEAR` | `.01` | Repairs: one percent a year of what a building cost to put up, placed as a real order with the builders in the building's own inputs. |
| 190 | `RealEstate.SCARCITY_ELASTICITY` | `1.0` | How hard rent answers a shortage of front doors. |
| 193 | `RealEstate.GLUT_PRESSURE` | `1.0` | Households a door below which a segment is in glut and its rent is not lifted to cover the carry, an empty flat being the landlord's loss (Jerus, 2026-10-31, RN1). |
| 196 | `RealEstate.LEASE_MONTHS` | `12` | The lease, in months, which is also the lag. |
| 199 | `RealEstate.BUILD_MARGIN` | `.33` | The margin a new building has to clear over its own costs to be worth putting up, a home's costs counting its power and its tenants' takings counting the bill they pay for it, because a developer underwrites on what a... |
| 202 | `RealEstate.MIN_HOMES_FOR_A_MARKET` | `10` | Below this many front doors the ratio stops meaning anything. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 123 | `private final ham.citybuildersim.HousingMarket housingMarket` |  |
| 126 | `private final ham.citybuildersim.Parking parking` | RES4: the parking pools beside the housing market: one per housing recipe, struck once a month after the homes clear. |
| 129 | `private final ham.citybuildersim.HomeMarket homeMarket` | HO1: the market for the homes households own, beside the housing market and the parking pools; the wiring slice runs its month. |
| 207 | `private double rentPrice` | Rent per person of dwelling capacity, family doors. |
| 210 | `private double studioRentPrice` | The studio price, per person of capacity. |
| 216 | `private double wageAnchor` | The unskilled wage the founding rent is struck on (R0d): PayTier's in every city but one founded the 1900 way, which opens on 1901's (WageLadder.anchor()). |
| 230 | `private double lastRentTarget` |  |
| 231 | `private double lastStudioTarget` |  |
| 235 | `private long homes` |  |
| 236 | `private double occupiedHomes` |  |
| 238 | `private long household` | Household CAPACITY - the people the residential buildings hold. |
| 239 | `private long population` |  |
| 240 | `private double householdCount` |  |
| 241 | `private double marginalHousingCost` |  |
| 244 | `private double structurePerCapacity` | What supplying one more person of capacity costs, land included - the cheapest home. |
| 245 | `private double landPerCapacity` |  |
| 247 | `private double studioCostPerCapacity` | ...and per segment, off the cheapest building that segment can supply. |
| 248 | `private double familyCostPerCapacity` |  |
| 252 | `private double ownedCapacity` | Last counted RE-owned places, from HousingInventory including sites, excluding the founding endowment. |
| 254 | `private double loadedCapacity` | ...the count a save held, waiting for the load's rebuild to have counted (RN2): see restoreLoadedCapacity(); NaN when none waits (a count of none is a count: REV-FB16). |
| 261 | `private double strandedDebtShare` | The share, in [0,1], of the company's debt whose homes are gone (RN1, 2026-11-09): Game.retire sells the land back and leaves the mortgage on the company, so what is left of the debt is the closed homes' and not the s... |
| 263 | `private long studioHomes, familyHomes` |  |
| 264 | `private double studioSeekers, familySeekers` |  |
| 265 | `private double studioSeekerHeads, familySeekerHeads` |  |
| 268 | `private double studioRentWeight, familyRentWeight` | What the households behind the doors add up to, per segment. |
| 270 | `private double rBilledStudioWeight, rBilledFamilyWeight` | The weights the month's rent was actually billed on. |
| 272 | `private double rRentIncome` |  |
| 289 | `private java.util.function.DoubleSupplier homeKwh` | The kWh a month the year lets a home draw (Consumption.homeKwhAt(), infinity for no cap): Game's, live; none until Game hands it in. |
| 471 | `private double heldElsewhereCapacity` | The places the HOUSEHOLDS, estates and leavers hold, which Real Estate still operates and does not own (HO1): told with the count of what it owns (EconomyManager.repriceHousingCosts()), 0 while no home is sold. |
| 634 | `private double expectedMonthly` | Expected inflation a month, which each rent drifts at between leases (0.7.43): told by Game before the month's sale; never saved. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 122 | 1175 | **type** `public final class RealEstate extends Sector` | The landlords. |
| 124 | 1 | `public ham.citybuildersim.HousingMarket housingMarket()` |  |
| 127 | 1 | `public ham.citybuildersim.Parking parking()` |  |
| 130 | 1 | `public ham.citybuildersim.HomeMarket homeMarket()` |  |
| 142 | 1 | `public void parkingRecovered(double amount, double service)` | RES4: the common account's share of the facility's carry, paid to its manager at cost (spec section 9). |
| 147 | 1 | `public void homeCostsRecovered(double amount, double service)` | HO1: what the owners pay it for their homes' private costs (HouseholdBalance's owner bills) and what a forced sale's proceeds pay of a seller's cost claims: at cost (markup 0), booked as upkeep sold like the parking's... |

### the prices (lines 204-232)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 3 | `public void setWageAnchor(double anchor)` | Takes the founding wage a reset seeds the rent from (R0d); the standing rents are left where they are, as a load restores them. |
| 224 | 5 | `public void foundOn(double anchor)` | A city founded on a wage (R0d): the anchor, and both rents at the rent for it, as a fresh sector opens at PayTier's. |

### the doors (lines 233-281)

| line | len | member | says |
|---:|---:|---|---|
| 274 | 7 | `public RealEstate()` |  |

### WHAT A HOME DRAWS BY THE YEAR (PW8, the orchestrator's fold of HDY1's early draw, 2026-12-08) (lines 282-319)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 3 | `public void setHomeDrawSeries(java.util.function.DoubleSupplier kwhMonth)` | Hands in the kWh a month the year lets a home draw, read live each time a draw is asked (Game, for a city founded the 1900 way). |
| 297 | 3 | `public double homeKwhMonth()` | The kWh a month the year lets a home draw: infinity, no cap, where none is handed in or the year scales nothing. |
| 307 | 7 | `public double drawScale(BuildingsTemplate t)` | A home's share of its own draw the year lets it draw: min(1, the year's kWh a month over the building's kWh a door a month at full, its kW times PowerDispatch.MONTH_HOURS over its doors), so a home never draws more th... |
| 316 | 3 | `public static double rentFor(double unskilledWage)` | Rent per person of capacity at a given unskilled wage: the founding value and the yardstick. |

### INPUTS FROM THE CITY, set each month by EconomyManager and Game (lines 320-453)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 1 | `public void setHomes(long homes)` |  |
| 332 | 5 | `public void setOccupiedHomes(double occupied)` | How many doors have somebody behind them. |
| 338 | 1 | `public void setHousehold(long capacity)` |  |
| 339 | 1 | `public void setPopulation(long population)` |  |
| 340 | 1 | `public void setHouseholdCount(double count)` |  |
| 341 | 1 | `public void setMarginalHousingCost(double perCapacity)` |  |
| 343 | 4 | `public void setHousingCosts(double structurePerCapacity, double landPerCapacity)` |  |
| 348 | 4 | `public void setSegmentHousingCosts(double studioPerCapacity, double familyPerCapacity)` |  |
| 364 | 11 | `public void setOwnedHousingCapacity(double capacity)` | Told by the economy each month. |
| 385 | 4 | `public void restoreLoadedCapacity()` | The count the save held put back, once the load's rebuild has counted (RN2, 2026-11-22; Game.rebuildSimulationState(), after the economy's updateEcon()). |
| 391 | 1 | `public double strandedDebtShare()` | The share of the debt whose homes are closed (RN1): see setOwnedHousingCapacity(). |
| 394 | 1 | `public double carriedInterest()` | The interest of the homes still standing: all of it but the closed homes' share (RN1). |
| 411 | 3 | `public void homesSold(double capacitySold, double debtBefore, double debtAfter)` | HOMES SOLD TO HOUSEHOLDS, with their mortgage prepaid at the sale (HO1). |
| 416 | 11 | `public void homesSold(double capacitySold, double collateral, double debtBefore, double debtAfter)` | ...where the titles sold were `collateral` of the capital the debt is secured on (HomeMarket: a title's capital, its facility share in it, over the projects' whole), and not their share of the places. |
| 434 | 10 | `public void setSegments(long studioHomes, long familyHomes, double studioSeekers, double familySeekers, double studioSeekerHead...` | Real Estate holds every home it has and never retires one for money (HO1; the brief, item 10: "stop residential financial demolition immediately"; spec-real-estate 10: "hold unsold structures and their carrying bills"). |
| 446 | 4 | `public void setRentWeight(double studio, double family)` | Both halves, from FamilyModel.house(). |
| 452 | 1 | `public void setRentWeight(double weight)` | The old single-weight setter: everything in the family half. |

### readers (lines 454-505)

| line | len | member | says |
|---:|---:|---|---|
| 456 | 1 | `public long getHomes()` |  |
| 457 | 1 | `public double getOccupiedHomes()` |  |
| 458 | 1 | `public long getHousehold()` |  |
| 459 | 1 | `public double getHouseholdCount()` |  |
| 460 | 1 | `public double getMarginalHousingCost()` |  |
| 461 | 1 | `public double getStructurePerCapacity()` |  |
| 462 | 1 | `public double getLandPerCapacity()` |  |
| 463 | 1 | `public double getStudioCostPerCapacity()` |  |
| 464 | 1 | `public double getFamilyCostPerCapacity()` |  |
| 466 | 1 | `public double getOwnedHousingCapacity()` | The last inventory count used to allocate the debt; the live inventory is BuildingManager.getHousingInventory(). |
| 472 | 1 | `public void setHeldElsewhereCapacity(double capacity)` |  |
| 473 | 1 | `public double getHeldElsewhereCapacity()` |  |
| 474 | 1 | `public long getStudioHomes()` |  |
| 475 | 1 | `public long getFamilyHomes()` |  |
| 476 | 1 | `public double getStudioSeekers()` |  |
| 477 | 1 | `public double getFamilySeekers()` |  |
| 478 | 1 | `public double getStudioSeekerHeads()` |  |
| 479 | 1 | `public double getFamilySeekerHeads()` |  |
| 480 | 1 | `public double getRentWeight()` |  |
| 481 | 1 | `public double getStudioRentWeight()` |  |
| 482 | 1 | `public double getFamilyRentWeight()` |  |
| 483 | 1 | `public double getBilledRentWeight()` |  |
| 484 | 1 | `public double getBilledStudioWeight()` |  |
| 485 | 1 | `public double getBilledFamilyWeight()` |  |
| 486 | 1 | `public double getRentPrice()` |  |
| 487 | 1 | `public double getStudioRentPrice()` |  |
| 488 | 1 | `public double getRentTarget()` |  |
| 489 | 1 | `public double getStudioRentTarget()` |  |
| 491 | 1 | `public double getRentIncomeBilled()` | Rent billed in the month last sold - the figure the households were charged. |
| 493 | 1 | `public void setRentPrice(double price)` |  |
| 494 | 1 | `public void setStudioRentPrice(double price)` |  |
| 497 | 1 | `public double averageHomeSize()` | Capacity per front door, averaged over whatever the city has built. |
| 500 | 5 | `public double averageHouseholdSize(boolean family)` | Average household size in one segment. |

### THE PRICE (lines 506-695)

| line | len | member | says |
|---:|---:|---|---|
| 533 | 9 | `public double rentBreakEven()` | What the standing stock costs to hold this month, per person of capacity - this month's actual maintenance, property tax and interest over the capacity they are spread across. |
| 544 | 5 | `public double rentRequired()` | What a landlord WANTS on a new building, before scarcity: the yield on what the cheapest home costs. |
| 551 | 5 | `public double rentRequired(boolean family)` | The same required return, on the cheapest home THIS segment can supply. |
| 558 | 4 | `public double rentFloor()` | The floor under rent: the measured break-even, or the required return while there is nothing to measure. |
| 564 | 4 | `public double housingPressure()` | Households per front door: above one is a shortage, below one a glut. |
| 569 | 4 | `private double segmentPressure(long doors, double seekers)` |  |
| 574 | 1 | `public double studioPressure()` |  |
| 575 | 1 | `public double familyPressure()` |  |
| 577 | 1 | `public double rentScarcityMultiple()` |  |
| 579 | 4 | `public double scarcityMultipleOf(double pressure)` |  |
| 584 | 1 | `public double rentTarget()` |  |
| 585 | 1 | `public double studioRentTarget()` |  |
| 600 | 7 | `private double targetFor(double pressure, boolean family)` | One segment's target: what its own next building costs, times how tight that segment is, lifted so the COMPANY still covers its carry. |
| 609 | 4 | `public boolean glutWaivesLift(boolean family)` | Whether this leg is in glut with a carry lift waiting that its glut has waived (RN1). |
| 621 | 11 | `private double carryLift()` | How far short of the carry the two legs come, struck on their own costs, weighted by what is actually billed. |
| 637 | 3 | `public void setExpectedMonthly(double monthly)` | Told by Game each month (Expectations.monthlyExpected()); anything not finite is ignored. |
| 650 | 16 | `public void repriceRent()` | Moves each rent a lease-length closer to what its market says it should be - in logs since 0.7.43, and drifting with expected inflation as it goes: the one form every seller in the city prices by (Retail.stickyPrice()... |
| 668 | 6 | `public double getAverageRentPaid()` | CPI rent level: like-for-like paid class prices, chained on the preceding month's occupied doors. |
| 676 | 6 | `public double blendedRentTarget()` | Where that average is heading - the invariant HousingCheck asserts the break-even against. |
| 688 | 7 | `public double getRentIncome()` | The month's rent, billed off the actual match: each segment's weight at its own price. |

### THE SALE, at the bottom of the month (lines 696-739)

| line | len | member | says |
|---:|---:|---|---|
| 701 | 25 | `public void sellOwnPriced(Markets markets, Game game)` |  |
| 732 | 3 | `public void endOfMonth(Game game)` | Rent walks here, and only here: moving a lagged price one step toward its target IS a month passing, and the load path must not do it. |
| 738 | 1 | `public double getInventoryValue()` | The landlords hold no stock: a home is not a unit in a warehouse. |

### PLANNING - off jobs, and off the segment that is short (lines 740-1141)

| line | len | member | says |
|---:|---:|---|---|
| 750 | 1 | `public boolean ordersOnlyWhatItCanStaff()` | False (HD1): the landlords build homes before anyone can staff them. |
| 753 | 162 | `public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game)` |  |
| 917 | 3 | `public double doorShortfall(boolean family)` | Households in one segment with no door of their own, or fewer than none. |
| 927 | 3 | `private double doorsWanted(boolean family)` | The same shortfall as a planner reads it: less the doors of that segment already on the landlords' sites (0.7.17) - see plan(), "AND SO DO THE HOMES ON SITE". |
| 932 | 12 | `private double doorsOnSite(boolean family)` | Doors of one segment on the landlords' sites. |
| 946 | 3 | `private double capacityOnSite()` | People of capacity on the landlords' sites. |
| 954 | 4 | `public double monthsOfWorkOnSite()` | Months of the builders' site output the landlords' sites owe (0.7.17), for the investor page. |
| 960 | 4 | `private boolean hasDoorsToSpare(BuildingsTemplate t)` | Whether the segment this template belongs to has spare doors. |
| 971 | 7 | `public double latentHeadShortfall()` | The head shortage plan() would see if it were asked right now - for the credit check, and the harnesses. |
| 986 | 7 | `private double fillableDoors(BuildingsTemplate t, double headShortfall)` | How many of this template's doors the city would actually put somebody in: a studio only a studio-seeker; a family unit a family first and then a studio-seeker the studios have no room for. |
| 1000 | 8 | `private double doorsNeeded(boolean family, double headShortfall)` | Doors one segment is short: households here with nowhere, plus the ones the job market is about to bring, at the segment's own household size. |
| 1010 | 3 | `public ham.citybuildersim.HousingMarket.Forecast forecast()` | The housing forecast the landlords weigh a home on now (KT3), built at this call: what one reading of the city hands every home it weighs; null off the typed market, where a weighing reads none. |
| 1015 | 4 | `public double priceForSegment(BuildingsTemplate t)` | The price the segment this template belongs to is charging. |
| 1028 | 3 | `public double estimatedMonthlyProfit(NewUnit u, BusinessInvestment plans)` | What the city's households would pay for it, not what it would collect if it were full. |
| 1039 | 10 | `public double estimatedMonthlyProfit(NewUnit u, BusinessInvestment plans, ham.citybuildersim.HousingMarket.Forecast forecast)` | ...on a housing forecast in hand (KT3), or on one of its own with none given. |
| 1056 | 4 | `public double[] retirementDemandAndCapacity(Game game)` | Housing: demand is people actually living in it. |
| 1063 | 1 | `public boolean sellsStanding(BuildingsTemplate t)` | RES5: a home is sold standing, never demolished for money: a rule that sheds one lists its titles (HomeMarket.exit()). |
| 1067 | 1 | `public long standingHeld(BuildingsTemplate t)` | RES5: the structures' worth of a recipe's homes it holds outside its exits. |
| 1100 | 19 | `public boolean mayRetire(BuildingsTemplate t)` | A residential holding is only sheddable if ITS OWN segment has doors to spare - AND NOBODY IN THE CITY IS SHARING A DOOR THEY DID NOT CHOOSE. |
| 1121 | 10 | `public long limitSpareRetirement(BuildingsTemplate t, long quantity, double keepAtLeast)` | Every class of a retired structure must come from actual vacant RE titles. |
| 1133 | 4 | `public String noRetirementReason(boolean distress)` |  |
| 1140 | 1 | `public double unitsOf(BuildingsTemplate t)` | People, not doors: the measure the spare-capacity rule counts in. |

### THE SCREEN (lines 1142-1216)

| line | len | member | says |
|---:|---:|---|---|
| 1148 | 1 | `public ham.citybuildersim.SectorStatements.Format statementFormat()` | Its formal statements' format (0.7.74, spec-sector-statements 4.6): a landlord, whose middle line is its net operating income, before its mortgages. |
| 1151 | 1 | `public String inputLabel()` |  |
| 1154 | 1 | `public boolean hasPlantBlock()` |  |
| 1157 | 59 | `public List<Line> ownLines(Game game)` |  |

### SAVE, RESET, THE REFORM (lines 1217-1296)

| line | len | member | says |
|---:|---:|---|---|
| 1222 | 16 | `protected void saveExtras(Map<String, Double> extras)` |  |
| 1240 | 18 | `protected void restoreExtras(Map<String, Double> extras)` |  |
| 1260 | 18 | `protected void resetExtras()` |  |
| 1281 | 15 | `protected void redenominateExtras(double scale)` | The prices and the per-capacity costs are money; the doors, the weights and the rates are not. |

