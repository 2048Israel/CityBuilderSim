package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.BusinessInvestment;
import ham.citybuildersim.FamilyModel;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.NewUnit;
import ham.citybuildersim.GoodsMarket;
import ham.citybuildersim.Markets;
import ham.citybuildersim.MoneyAudit;
import ham.citybuildersim.PayTier;
import ham.citybuildersim.Sector;
import ham.citybuildersim.Trade;

import java.util.List;
import java.util.Map;

/**
 * The landlords. Own every home in the city and let them by the month.
 *
 * THE LARGEST SECTOR CLASS, because rent is the most-argued price in the
 * game and none of the argument belongs in the template. What it overrides:
 *
 *   the price     two rents, per person of dwelling capacity - family doors
 *                 and studios - each walking a twelfth of the way a month
 *                 toward a target struck from what a new home costs, how
 *                 tight its segment is, and what the standing stock costs to
 *                 hold. See TWO RENTS and RENT AS A MARKET below, kept from
 *                 the old CommercialHandler because the reasoning is the
 *                 mechanic.
 *   the sale      HOUSING to the households, billed off the actual match -
 *                 FamilyModel puts households behind doors that fit them and
 *                 hands back the weight each segment bills on.
 *   planning      off jobs, not population: population is capped by housing,
 *                 so a landlord that watched population would conclude
 *                 demand had stopped exactly when it was the one causing
 *                 the shortage. And a shortage of family doors is its own
 *                 reason to build, which more studios cannot answer.
 *   shrinking     an occupied home is never scrapped out from under anyone,
 *                 and a segment with no doors to spare sheds nothing.
 *
 * Everything else - the books, the credit, the listing, the property tax on
 * the whole stock, the repair order it places with the builders - is the
 * template's.
 *
 * ======================================================================
 * RENT
 *
 * WHAT IT USED TO BE: $350 a month PER RESIDENT. Babies paid rent. Measured
 * on a city of 1,218, rent came to 106% of the entire wage bill and a large
 * family was bankrupt before it bought food. WHAT IT IS NOW: one household,
 * one rent, scaled by how big the home is - charged per person of DWELLING
 * CAPACITY, not per resident, because a flat is what a landlord charges for.
 *
 * RENT AS A MARKET. Jerus: "real estates margin, plus homes vs households
 * both ways, with lag", and rent should be free to leave affordability
 * entirely rather than being capped the way the shelf price is. A cost
 * floor, a scarcity multiple, and a lag:
 *
 *   THE FLOOR is what it costs to supply one more person of capacity - the
 *   cheapest residential building the city could put up, at today's
 *   materials and today's land, over the return a landlord wants. Expensive
 *   land and expensive concrete reach households through their rent.
 *   THE MULTIPLE is households against front doors, both ways and unbounded.
 *   Short of doors, rent rises without limit; overbuild and it falls below
 *   cost and the landlords eat it, which is what makes overbuilding a real
 *   mistake rather than a free one.
 *   THE LAG is a twelve-month lease: a twelfth of tenancies come up for
 *   renewal each month, so a twelfth of the gap closes each month.
 *
 * Unbounded is safe because dear rent empties the city - through the
 * household balance sheet, which discharges households that cannot meet
 * their fixed costs and sends a share of them away. The runaway has a brake
 * with people in it.
 *
 * TWO RENTS, BECAUSE THERE ARE TWO DECISIONS. Jerus: "theyll rent at zero
 * profit, but they wont build more if new rent is zero profit." THE FLOOR -
 * rentBreakEven() - is what the EXISTING stock costs to hold this month, per
 * person of capacity: this month's maintenance, property tax, interest and
 * payroll (HD1) over the capacity they are spread across, and rent never goes
 * below it.
 * THE HURDLE - EconomyManager.housingBuildHurdle() - is what a NEW building
 * would have to earn, and it gates the crane, not the price.
 *
 * TWO SEGMENTS. A door a child is not allowed in is a different good with
 * its own scarcity and its own price; one price for both let a city hold
 * 25,000 spare studios while ten thousand families doubled up. Each segment
 * is priced off the cheapest building THAT SEGMENT can supply, on its own
 * pressure, and the two legs are lifted together only when their blend falls
 * short of the company's carry - see targetFor() and carryLift().
 *
 * ======================================================================
 * ITS STAFF (HD1, 2026-10-29; back in RE2, {next}, 2026-11-08)
 *
 * Jerus: "gotta add workers to real estate". The sector let every home in the
 * city, took $57B a month in rent in his city, and employed nobody. The
 * National Apartment Association's "Best Practices: Staffing" (naahq.org,
 * 2020) staffs a property at one full-time office employee and one full-time
 * maintenance employee per 100 units, a further team member once a property
 * passes 51 units toward the next hundred (its 2019 survey: about one
 * employee per 45 units across all on-site staff). So a Studio Apartments
 * (80 units) and a Low-Rise Apartments (63) each have one office post and one
 * maintenance post, and a House (one unit, under the 51) has none: a single
 * house's repairs are already the builders' order (MAINTENANCE_PER_YEAR). Both
 * posts are DIPLOMA (the BLS Occupational Outlook Handbook's typical entry
 * education for property managers and for general maintenance workers is a
 * high school diploma).
 *
 * THE LANDLORDS DO NOT ASK IF THEY CAN STAFF IT (ordersOnlyWhatItCanStaff()
 * is false): homes come before workers. Population is min(housing, jobs x
 * 2.25), the landlords build for the jobs, and their own posts are filled by
 * the people the homes bring; a block that waited for spare diploma workers
 * would wait for the very people it houses. Capacity and rent do not read the
 * staffing either: the block counts whole in the city's housing and bills off
 * its weights and prices with its posts empty. The landlords now pay wages, so
 * rentBreakEven() carries the payroll.
 * ======================================================================
 */
public final class RealEstate extends Sector {
    private final ham.citybuildersim.HousingMarket housingMarket=new ham.citybuildersim.HousingMarket();
    public ham.citybuildersim.HousingMarket housingMarket() { return housingMarket; }
    /** RES4: the parking pools beside the housing market: one per housing recipe, struck once a month after the homes clear. */
    private final ham.citybuildersim.Parking parking = new ham.citybuildersim.Parking();
    public ham.citybuildersim.Parking parking() { return parking; }
    /** HO1: the market for the homes households own, beside the housing market and the parking pools; the wiring slice runs its month. */
    private final ham.citybuildersim.HomeMarket homeMarket = new ham.citybuildersim.HomeMarket();
    public ham.citybuildersim.HomeMarket homeMarket() { return homeMarket; }
    /**
     * RES4: the common account's share of the facility's carry, paid to its manager at cost (spec section 9). Booked as upkeep
     * sold, as HL1's is, so the audit stays whole between the presses: the cash left the common account (counted in this
     * pool, MoneyAudit.pools()) and reaches the till at bank().
     *
     * HO1 (REV-HO1 6): WHAT OF IT IS ITS OWN SALE. The owners' fee to their corporation is exempt (Excise Tax Act, Schedule V, Part I,
     * section 13) and taxed nowhere here; what the corporation's manager bills the corporation is not. `service` is the manager's own
     * people's work, a taxable supply like any other (billed with the tax passed on: EconomyManager.managementBill()); the rest is the
     * builders', the utilities' and the treasury's bills it paid as the owners' agent and is paid back to the dollar, each of them taxed
     * where its supplier sold it (an agent's disbursement is no consideration of the agent's own: CRA P-182R, P-209R).
     */
    public void parkingRecovered(double amount, double service) { bookUpkeepSold(amount, amount - service); }
    /**
     * HO1: what the owners pay it for their homes' private costs (HouseholdBalance's owner bills) and what a forced sale's proceeds pay of a
     * seller's cost claims: at cost (markup 0), booked as upkeep sold like the parking's, its own people's work in it (service) as its sale.
     */
    public void homeCostsRecovered(double amount, double service) { bookUpkeepSold(amount, amount - service); }

    /** What share of a working household's income rent should take. The affordability yardstick. */
    public static final double TARGET_RENT_BURDEN = .30;

    /** The household the yardstick is struck against: a couple both working... */
    public static final int REFERENCE_EARNERS = 2;

    /** ...in a home for four. A yardstick, not the House's spec, which grew to six. */
    public static final int REFERENCE_HOME_CAPACITY = 4;

    /**
     * What a landlord wants back each year for what the building cost. 5.80%
     * is the Global Property Guide gross rental yield for Canada; 17.3% was
     * what left the opening rent where it was on the day rent became a
     * market, and was paid off with the rebalance of 2026-09-09.
     */
    public static final double LANDLORD_YIELD = .058;

    /**
     * Repairs: one percent a year of what a building cost to put up, placed
     * as a real order with the builders in the building's own inputs. About
     * $34 a home a month; a tenth to a fifth of gross rent, which is what
     * real landlords spend. The house rate: since 0.7.103 a road kind has its
     * own (BuildingsTemplate.repairsPerYear()).
     *
     * CALIBRATED AGAINST THE WORKS DEPARTMENT, AND NOT MOVED WITH IT (PT1-M4).
     * The works department's javadoc said housing maintenance was charged
     * against its 400 free points - at 100 a depot-less city with a thousand
     * flats spent a third of its works department on repairs, at 400 under a
     * tenth, the share this rate was set for. The works department is retired
     * and the city founds with a Builders' Yard of 160 points
     * (Game.foundingYard()), against which those thousand flats would take
     * about a fifth; but a city of a thousand flats has depots, and the
     * repairs are no longer taken out of a free month: they count in the work
     * the builders strike their crews for (sectors.Construction, THE CREWS THE
     * WORK NEEDS), so they are worked by crews kept on for them. A founding
     * village's repairs are a few points a month of the yard's 160. The rate
     * is the real one (above) and is not moved.
     */
    public static final double MAINTENANCE_PER_YEAR = .01;

    /** How hard rent answers a shortage of front doors. One: households per door is the multiple. */
    public static final double SCARCITY_ELASTICITY = 1.0;

    /** Households a door below which a segment is in glut and its rent is not lifted to cover the carry, an empty flat being the landlord's loss (Jerus, 2026-10-31, RN1). */
    public static final double GLUT_PRESSURE = 1.0;

    /** The lease, in months, which is also the lag. */
    public static final int LEASE_MONTHS = 12;

    /** The margin a new building has to clear over its own costs to be worth putting up, a home's costs counting its power and its tenants' takings counting the bill they pay for it, because a developer underwrites on what a tenant can pay for occupancy gross of utilities, the gross rent of HUD's Fair Market Rents and of the LIHTC cap, 26 U.S.C. 42(g)(2)(B)(ii) (PW8, EconomyManager.housingBuildHurdle). */
    public static final double BUILD_MARGIN = .33;

    /** Below this many front doors the ratio stops meaning anything. */
    private static final int MIN_HOMES_FOR_A_MARKET = 10;

    /* ------------------------------ the prices ------------------------------ */

    /** Rent per person of dwelling capacity, family doors. A LAGGED STATE, saved. */
    private double rentPrice = rentFor(PayTier.UNSKILLED.getMonthlyWage());

    /** The studio price, per person of capacity. Opens equal and goes its own way. */
    private double studioRentPrice = rentFor(PayTier.UNSKILLED.getMonthlyWage());

    /**
     * The unskilled wage the founding rent is struck on (R0d): PayTier's in every city but one founded the 1900 way, which opens on 1901's
     * (WageLadder.anchor()). Never saved - the rent is, by its own path - and set by Game.layTheLadder() from the saved founding.
     */
    private double wageAnchor = PayTier.UNSKILLED.getMonthlyWage();

    /** Takes the founding wage a reset seeds the rent from (R0d); the standing rents are left where they are, as a load restores them. */
    public void setWageAnchor(double anchor) {
        if (anchor > 0) wageAnchor = anchor;
    }

    /** A city founded on a wage (R0d): the anchor, and both rents at the rent for it, as a fresh sector opens at PayTier's. Founding only. */
    public void foundOn(double anchor) {
        setWageAnchor(anchor);
        rentPrice = rentFor(wageAnchor);
        studioRentPrice = rentPrice;
    }

    private double lastRentTarget;
    private double lastStudioTarget;

    /* ------------------------------ the doors ------------------------------ */

    private long homes;
    private double occupiedHomes;
    /** Household CAPACITY - the people the residential buildings hold. */
    private long household;
    private long population;
    private double householdCount;
    private double marginalHousingCost;

    /** What supplying one more person of capacity costs, land included - the cheapest home. */
    private double structurePerCapacity;
    private double landPerCapacity;
    /** ...and per segment, off the cheapest building that segment can supply. */
    private double studioCostPerCapacity;
    private double familyCostPerCapacity;

    /** Last counted RE-owned places, from HousingInventory including sites, excluding the founding endowment.
     * An accounting baseline, not another stock authority: RN2 saves it so the first month's count allocates debt correctly. */
    private double ownedCapacity;
    /** ...the count a save held, waiting for the load's rebuild to have counted (RN2): see restoreLoadedCapacity(); NaN when none waits (a count of none is a count: REV-FB16). */
    private double loadedCapacity = Double.NaN;
    /**
     * The share, in [0,1], of the company's debt whose homes are gone (RN1,
     * 2026-11-09): Game.retire sells the land back and leaves the mortgage on
     * the company, so what is left of the debt is the closed homes' and not
     * the standing ones' to carry. Saved; see setOwnedHousingCapacity().
     */
    private double strandedDebtShare;

    private long studioHomes, familyHomes;
    private double studioSeekers, familySeekers;
    private double studioSeekerHeads, familySeekerHeads;

    /** What the households behind the doors add up to, per segment. Set by FamilyModel.house(). */
    private double studioRentWeight, familyRentWeight;
    /** The weights the month's rent was actually billed on. */
    private double rBilledStudioWeight, rBilledFamilyWeight;

    private double rRentIncome;

    public RealEstate() {
        super("Real Estate", "Real Estate", BuildingType.RESIDENTIAL);
        makes(Good.HOUSING);
        blurb("Owns every home and lets them by the month. Rent walks toward what "
                + "a new home costs times how many households are chasing each door, "
                + "and never below what the standing stock costs to hold.");
    }

    /* ----- WHAT A HOME DRAWS BY THE YEAR (PW8, the orchestrator's fold of HDY1's early draw, 2026-12-08; its law restated on REV-PW8, 2026-12-09) -----
       A home's draw is its building's (buildings.json), set to today's homes: a House's 720 kWh a month, a Large house's 2,160 a door.
       A city founded the 1900 way draws the year's instead. The series is the year's average US residential customer (consumption.json's
       homeDraw, Consumption.homeKwhAt()), 22 kWh a month in 1912, 46 in 1930, 321 in 1960, 752 in 1980; the year scales every home by
       the same ratio, the series over today's customer (HOME_DRAW_REFERENCE_KWH_YEAR), until the series reaches it, December 2000, and from
       its last knot on nothing is scaled. A Large house draws three Houses' power in 1930 as today, and no home steps at any month.
       WHY (REV-PW8 on 30e2a6531): the fold capped each home at the average customer, min(1, series / the building's own), so a building
       over the average met its own draw only when the cap ended at 1980: the Large house stepped from 751 kWh a month to 2,160. */

    /** Today's average US residential customer, kWh a year, that the homes' buildings are set to: EIA's for 2022 ("How much electricity does an American home use?", 10,791 kWh, 899 a month; HDY1's reference). */
    public static final double HOME_DRAW_REFERENCE_KWH_YEAR = 10_791;

    /** The kWh a month the year lets the average home draw, by game month (Consumption.homeKwhAt(), infinity for no scale): Game's, live; none until Game hands it in. */
    private java.util.function.IntToDoubleFunction homeKwh;
    /** ...and the month it is now (Game's). */
    private java.util.function.IntSupplier homeMonth;

    /** Hands in the series by game month and the month it is, read live each time a draw is asked (Game, for a city founded the 1900 way). */
    public void setHomeDrawSeries(java.util.function.IntToDoubleFunction kwhMonthAt, java.util.function.IntSupplier now) {
        this.homeKwh = kwhMonthAt;
        this.homeMonth = now;
    }

    /** The kWh a month the year lets the average home draw in a game month: infinity, no scale, where none is handed in or the year scales nothing. */
    public double homeKwhAt(int month) {
        return homeKwh == null ? Double.POSITIVE_INFINITY : homeKwh.applyAsDouble(month);
    }

    /** ...this month. */
    public double homeKwhMonth() {
        return homeMonth == null ? homeKwhAt(0) : homeKwhAt(homeMonth.getAsInt());
    }

    /** The share of its building's draw a home draws in a game month: the series over today's customer, at most 1; 1, to the bit, where the year scales nothing. One ratio for every home. */
    public double homeDrawRatioAt(int month) {
        double year = homeKwhAt(month);
        if (!(year < Double.POSITIVE_INFINITY)) return 1;
        return Math.min(1, year / (HOME_DRAW_REFERENCE_KWH_YEAR / 12));
    }

    /**
     * A building's share of its own draw in a game month: the year's ratio (homeDrawRatioAt()) for a home with doors and a draw, 1 to the bit
     * for anything else. The month a proposed, pending or building home will stand is asked by the forecasts (NewUnit.drawIn()), this
     * month by everything that reads a standing one (drawScale()).
     */
    public double drawScaleAt(BuildingsTemplate t, int month) {
        if (t == null || t.getCategory() != BuildingType.RESIDENTIAL || t.getDwellings() <= 0 || t.getElectricityConsumption() <= 0) return 1;
        return homeDrawRatioAt(month);
    }

    /** ...this month: the one seam every reader of a standing home's draw takes (Sector.powerBought() and plannedPowerBought()). */
    @Override
    public double drawScale(BuildingsTemplate t) {
        return drawScaleAt(t, homeMonth == null ? 0 : homeMonth.getAsInt());
    }

    /** Rent per person of capacity at a given unskilled wage: the founding value and the yardstick. */
    public static double rentFor(double unskilledWage) {
        return TARGET_RENT_BURDEN * (REFERENCE_EARNERS * unskilledWage) / REFERENCE_HOME_CAPACITY;
    }

    /* ===================================================================
       INPUTS FROM THE CITY, set each month by EconomyManager and Game
       =================================================================== */

    public void setHomes(long homes) { this.homes = Math.max(0, homes); }

    /**
     * How many doors have somebody behind them. CLAMPED TO THE STOCK: what
     * arrives is FamilyModel.homesNeeded(), which can exceed the doors when
     * households arrive after the housing pass - a landlord cannot let a
     * flat that does not exist.
     */
    public void setOccupiedHomes(double occupied) {
        if(housingMarket.active()){occupiedHomes=housingMarket.occupied();return;}
        double want = Math.max(0, occupied);
        this.occupiedHomes = homes > 0 ? Math.min(want, homes) : want;
    }

    public void setHousehold(long capacity)           { this.household = Math.max(0, capacity); }
    public void setPopulation(long population)        { this.population = Math.max(0, population); }
    public void setHouseholdCount(double count)      { this.householdCount = Math.max(0, count); }
    public void setMarginalHousingCost(double perCapacity) { this.marginalHousingCost = Math.max(0, perCapacity); }

    public void setHousingCosts(double structurePerCapacity, double landPerCapacity) {
        this.structurePerCapacity = Math.max(0, structurePerCapacity);
        this.landPerCapacity = Math.max(0, landPerCapacity);
    }

    public void setSegmentHousingCosts(double studioPerCapacity, double familyPerCapacity) {
        this.studioCostPerCapacity = Math.max(0, studioPerCapacity);
        this.familyCostPerCapacity = Math.max(0, familyPerCapacity);
    }

    /**
     * Told by the economy each month. The capacity going down moves the share
     * of the debt that belongs to closed homes up (RN1, 2026-11-09): of what
     * was owed, the fraction of the places that went. Capacity going up dilutes
     * the share by places, which is an approximation - a new home is not
     * priced as an old one. From nothing (a city's first count, or a load's
     * rebuild) the share is left as it was. Since RN2 (2026-11-22) the count
     * is saved with the share and put back after the load's rebuild
     * (restoreLoadedCapacity()), so a reload's first month's count moves the
     * share as the live city's does.
     */
    public void setOwnedHousingCapacity(double capacity) {
        double before = ownedCapacity;
        double after = Math.max(0, capacity);
        if (before > 0 && after < before) {
            strandedDebtShare = strandedDebtShare + (1 - strandedDebtShare) * (before - after) / before;
        } else if (before > 0 && after > before) {
            strandedDebtShare = strandedDebtShare * before / after;
        }
        strandedDebtShare = Math.min(1, Math.max(0, strandedDebtShare));
        this.ownedCapacity = after;
    }

    /**
     * The count the save held put back, once the load's rebuild has counted (RN2, 2026-11-22; Game.rebuildSimulationState(),
     * after the economy's updateEcon()). The rebuild hands the landlord the month's inputs again, the count among them; from
     * nothing, it leaves the share as saved, and the count it set is the portfolio as loaded. The live city still holds the count
     * of its last month, and moves its share against it at the next month's count; so the count goes back to the saved one here,
     * and the reload's next count moves the share from where the live city's does. A count of none goes back too (REV-FB16: a city
     * whose every place closed, its share whole, and whose portfolio grew between the presses, counts from nothing at its next month
     * as the live city does). A save from before RN2 held no count: the rebuild's count stands, as every load's did before.
     */
    public void restoreLoadedCapacity() {
        if (!Double.isNaN(loadedCapacity)) ownedCapacity = loadedCapacity;
        loadedCapacity = Double.NaN;
    }

    /** The share of the debt whose homes are closed (RN1): see setOwnedHousingCapacity(). */
    public double strandedDebtShare() { return strandedDebtShare; }

    /** The interest of the homes still standing: all of it but the closed homes' share (RN1). */
    public double carriedInterest() { return getInterestExpense() * (1 - strandedDebtShare); }

    /**
     * HOMES SOLD TO HOUSEHOLDS, with their mortgage prepaid at the sale (HO1). A sale (HousingInventory.transfer() from REAL_ESTATE)
     * takes the places out of ownedCapacity(), and the monthly count (EconomyManager.repriceHousingCosts()) would move the closed
     * homes' share by them, as if they had been closed and their debt left on the company - which is right while the debt stays, and
     * wrong once it was paid: the share is a share of what is STILL owed. So the caller, having prepaid, says what it sold and what
     * was owed either side of the prepayment (BusinessDebtManager.getPrincipal()); the standing homes keep the debt they carried
     * (their share of the debt before, by places), and what is owed past that is the closed homes' - the sold homes' debt
     * left unpaid is stranded, as a closed home's is, and the prepaid part is not. The count it moves is the sold places only: any
     * other change since the last count (a home finished, a home closed) is still the next monthly count's to move. Nothing owed
     * after it leaves nothing stranded. A sale with no prepayment needs no call: the monthly count reaches the same share.
     *
     * @param capacitySold places that left the owned capacity (HousingInventory.ownedCapacity() before less after)
     * @param debtBefore   what the company owed before the prepayment
     * @param debtAfter    what it owes after it
     */
    public void homesSold(double capacitySold, double debtBefore, double debtAfter) {
        homesSold(capacitySold, ownedCapacity > 0 ? capacitySold / ownedCapacity : 0, debtBefore, debtAfter);
    }

    /** ...where the titles sold were `collateral` of the capital the debt is secured on (HomeMarket: a title's capital, its facility share in it, over the projects' whole), and not their share of the places. */
    public void homesSold(double capacitySold, double collateral, double debtBefore, double debtAfter) {
        double before = ownedCapacity;
        if (!(capacitySold > 0) || !(before > 0)) return;
        double after = Math.max(0, before - Math.min(capacitySold, before));
        if (!(debtAfter > 0)) strandedDebtShare = 0;
        else if (debtBefore > 0) {
            double carried = (1 - strandedDebtShare) * debtBefore * (1 - Math.min(1, Math.max(0, collateral)));
            strandedDebtShare = Math.min(1, Math.max(0, 1 - carried / debtAfter));
        }
        ownedCapacity = after;
    }

    /*
     * Real Estate holds every home it has and never retires one for money (HO1; the brief, item 10: "stop residential financial
     * demolition immediately"; spec-real-estate 10: "hold unsold structures and their carrying bills"). There is no switch: the rule
     * is the law of the city, in mayRetire(), limitSpareRetirement() and noRetirementReason(), and in EconomyManager.mayRetireForMoney().
     */

    public void setSegments(long studioHomes, long familyHomes,
                            double studioSeekers, double familySeekers,
                            double studioSeekerHeads, double familySeekerHeads) {
        this.studioHomes = Math.max(0, studioHomes);
        this.familyHomes = Math.max(0, familyHomes);
        this.studioSeekers = Math.max(0, studioSeekers);
        this.familySeekers = Math.max(0, familySeekers);
        this.studioSeekerHeads = Math.max(0, studioSeekerHeads);
        this.familySeekerHeads = Math.max(0, familySeekerHeads);
    }

    /** Both halves, from FamilyModel.house(). */
    public void setRentWeight(double studio, double family) {
        this.studioRentWeight = Math.max(0, studio);
        this.familyRentWeight = Math.max(0, family);
    }

    /** The old single-weight setter: everything in the family half. */
    public void setRentWeight(double weight) { setRentWeight(0, weight); }

    /* ------------------------------ readers ------------------------------ */

    public long getHomes()                    { return homes; }
    public double getOccupiedHomes()         { return housingMarket.active()?housingMarket.occupied():occupiedHomes; }
    public long getHousehold()                { return household; }
    public double getHouseholdCount()        { return householdCount; }
    public double getMarginalHousingCost()   { return marginalHousingCost; }
    public double getStructurePerCapacity()  { return structurePerCapacity; }
    public double getLandPerCapacity()       { return landPerCapacity; }
    public double getStudioCostPerCapacity() { return studioCostPerCapacity; }
    public double getFamilyCostPerCapacity() { return familyCostPerCapacity; }
    /** The last inventory count used to allocate the debt; the live inventory is BuildingManager.getHousingInventory(). */
    public double getOwnedHousingCapacity()  { return ownedCapacity; }
    /**
     * The places the HOUSEHOLDS, estates and leavers hold, which Real Estate still operates and does not own (HO1): told with the
     * count of what it owns (EconomyManager.repriceHousingCosts()), 0 while no home is sold. Not saved: the count sets it.
     */
    private double heldElsewhereCapacity;
    public void setHeldElsewhereCapacity(double capacity) { this.heldElsewhereCapacity = Double.isFinite(capacity) ? Math.max(0, capacity) : 0; }
    public double getHeldElsewhereCapacity() { return heldElsewhereCapacity; }
    public long getStudioHomes()              { return studioHomes; }
    public long getFamilyHomes()              { return familyHomes; }
    public double getStudioSeekers()         { return studioSeekers; }
    public double getFamilySeekers()         { return familySeekers; }
    public double getStudioSeekerHeads()     { return studioSeekerHeads; }
    public double getFamilySeekerHeads()     { return familySeekerHeads; }
    public double getRentWeight()            { return studioRentWeight + familyRentWeight; }
    public double getStudioRentWeight()      { return studioRentWeight; }
    public double getFamilyRentWeight()      { return familyRentWeight; }
    public double getBilledRentWeight()      { return rBilledStudioWeight + rBilledFamilyWeight; }
    public double getBilledStudioWeight()    { return rBilledStudioWeight; }
    public double getBilledFamilyWeight()    { return rBilledFamilyWeight; }
    public double getRentPrice()             { return housingMarket.active()?housingMarket.paidPerCapacity(true):rentPrice; }
    public double getStudioRentPrice()       { return housingMarket.active()?housingMarket.paidPerCapacity(false):studioRentPrice; }
    public double getRentTarget()            { return lastRentTarget > 0 ? lastRentTarget : rentPrice; }
    public double getStudioRentTarget()      { return lastStudioTarget > 0 ? lastStudioTarget : studioRentPrice; }
    /** Rent billed in the month last sold - the figure the households were charged. */
    public double getRentIncomeBilled()      { return rRentIncome; }

    public void setRentPrice(double price)       { if (price > 0) rentPrice = price; }
    public void setStudioRentPrice(double price) { if (price > 0) studioRentPrice = price; }

    /** Capacity per front door, averaged over whatever the city has built. */
    public double averageHomeSize() { return homes > 0 ? household / (double) homes : 0; }

    /** Average household size in one segment. One when there is nobody to average. */
    public double averageHouseholdSize(boolean family) {
        double heads = family ? familySeekerHeads : studioSeekerHeads;
        double count = family ? familySeekers : studioSeekers;
        return count > 0 && heads > 0 ? heads / count : 1;
    }

    /* ===================================================================
       THE PRICE
       =================================================================== */

    /**
     * What the standing stock costs to hold this month, per person of
     * capacity - this month's actual maintenance, property tax and interest
     * over the capacity they are spread across. Over CAPACITY rather than
     * what is let, so an empty flat is a loss the landlord eats rather than
     * a reason to raise the rent on the full ones. Over what the COMPANY
     * OWNS, not the city's whole housing capacity, which includes the hundred
     * heads the city houses for free before any landlord exists.
     *
     * THE PAYROLL IS IN IT SINCE HD1 (ITS STAFF, above): the office and the
     * maintenance posts of the Studios and the Low-Rises, as filled.
     *
     * THE INTEREST IS A MORTGAGE'S SINCE 0.7.11 (Jerus: "Keep it"): the
     * landlords' buildings are on insured mortgages at a rate fixed for ten
     * years, so the interest part of this floor moves with the dial only as
     * the mortgages renew - and it is the interest alone: the principal each
     * payment repays is money owed going back, not a cost of holding a home.
     *
     * THE INTEREST COUNTED IS THE STANDING HOMES' (RN1, 2026-11-09): a home
     * closed leaves its mortgage on the company, and that interest is the
     * landlord's loss and not a reason to raise the rent on the homes left.
     * See carriedInterest(); the company still pays all of it.
     */
    public double rentBreakEven() {
        if (ownedCapacity <= 0) return 0;
        // HO1: the repairs and the staff of a home an owner holds are reimbursed at cost (HomeMarket), so the floor counts only the share of
        // them that falls on the homes Real Estate owns; with no home held elsewhere it is the old sum, to the bit.
        double carry = heldElsewhereCapacity > 0
                ? (getMaintenanceExpense() + getPayroll()) * (ownedCapacity / (ownedCapacity + heldElsewhereCapacity)) + getPropertyTaxExpense() + carriedInterest()
                : getMaintenanceExpense() + getPropertyTaxExpense() + carriedInterest() + getPayroll();
        return carry > 0 ? carry / ownedCapacity : 0;
    }

    /** What a landlord WANTS on a new building, before scarcity: the yield on what the cheapest home costs. */
    public double rentRequired() {
        double full = structurePerCapacity + landPerCapacity;
        if (full <= 0) return marginalHousingCost * LANDLORD_YIELD / 12;
        return full * LANDLORD_YIELD / 12;
    }

    /** The same required return, on the cheapest home THIS segment can supply. */
    public double rentRequired(boolean family) {
        double full = family ? familyCostPerCapacity : studioCostPerCapacity;
        if (full <= 0) return rentRequired();
        return full * LANDLORD_YIELD / 12;
    }

    /** The floor under rent: the measured break-even, or the required return while there is nothing to measure. */
    public double rentFloor() {
        double carry = rentBreakEven();
        return carry > 0 ? carry : rentRequired();
    }

    /** Households per front door: above one is a shortage, below one a glut. */
    public double housingPressure() {
        if (homes < MIN_HOMES_FOR_A_MARKET || householdCount <= 0) return 1;
        return householdCount / homes;
    }

    private double segmentPressure(long doors, double seekers) {
        if (doors < MIN_HOMES_FOR_A_MARKET || seekers <= 0) return housingPressure();
        return seekers / doors;
    }

    public double studioPressure() { return segmentPressure(studioHomes, studioSeekers); }
    public double familyPressure() { return segmentPressure(familyHomes, familySeekers); }

    public double rentScarcityMultiple() { return scarcityMultipleOf(housingPressure()); }

    public double scarcityMultipleOf(double pressure) {
        if (pressure <= 0) return 1;
        return Math.pow(pressure, SCARCITY_ELASTICITY);
    }

    public double rentTarget()       { return targetFor(familyPressure(), true); }
    public double studioRentTarget() { return targetFor(studioPressure(), false); }

    /**
     * One segment's target: what its own next building costs, times how
     * tight that segment is, lifted so the COMPANY still covers its carry.
     * The floor is a portfolio number and not a floor on a leg - a shortfall
     * against the carry is made up on the whole portfolio, so the two legs
     * keep the distance their costs put between them and the cheaper market
     * subsidises the dearer one, exactly as one company's rent roll does.
     *
     * THE LIFT BINDS ONLY ON A LEG THAT IS TIGHT OR BALANCED (RN1,
     * 2026-11-09): a leg under GLUT_PRESSURE is not lifted, and the other leg
     * is not raised to make up its shortfall - the landlord eats it as it
     * eats an empty flat (Jerus, 2026-10-31, "Take all (Recommended)").
     */
    private double targetFor(double pressure, boolean family) {
        double required = rentRequired(family);
        double breakEven = rentBreakEven();
        if (required <= 0) return breakEven > 0 ? breakEven : rentPrice;
        if (pressure < GLUT_PRESSURE) return required * scarcityMultipleOf(pressure);
        return required * scarcityMultipleOf(pressure) * carryLift();
    }

    /** Whether this leg is in glut with a carry lift waiting that its glut has waived (RN1). */
    public boolean glutWaivesLift(boolean family) {
        double pressure = family ? familyPressure() : studioPressure();
        return pressure < GLUT_PRESSURE && carryLift() > 1;
    }

    /**
     * How far short of the carry the two legs come, struck on their own
     * costs, weighted by what is actually billed. Never below one: a
     * portfolio already covering its carry is not asked to charge more.
     * Since RN1 (2026-11-09) the lift is applied only to a leg that is tight
     * or balanced (targetFor()); the blend here is still struck on both legs.
     */
    private double carryLift() {
        double breakEven = rentBreakEven();
        if (breakEven <= 0) return 1;
        double sw = Math.max(0, studioRentWeight), fw = Math.max(0, familyRentWeight);
        double weight = sw + fw;
        if (weight <= 0) return 1;
        double blend = (sw * rentRequired(false) * scarcityMultipleOf(studioPressure())
                      + fw * rentRequired(true) * scarcityMultipleOf(familyPressure())) / weight;
        if (blend <= 0) return 1;
        return Math.max(1, breakEven / blend);
    }

    /** Expected inflation a month, which each rent drifts at between leases (0.7.43): told by Game before the month's sale; never saved. */
    private double expectedMonthly;

    /** Told by Game each month (Expectations.monthlyExpected()); anything not finite is ignored. */
    public void setExpectedMonthly(double monthly) {
        if (Double.isFinite(monthly)) expectedMonthly = monthly;
    }

    /**
     * Moves each rent a lease-length closer to what its market says it should
     * be - in logs since 0.7.43, and drifting with expected inflation as it
     * goes: the one form every seller in the city prices by
     * (Retail.stickyPrice(), spec-inflation.md 2.7), at a lease's speed. A
     * landlord who expects prices to rise writes the next lease at more than
     * this one even with the market standing still. Linear until 0.7.43, with
     * no drift; a rent at nothing still steps linearly.
     */
    public void repriceRent() {
        // RES4: the pools' asks follow the same expected monthly as the rents.
        if(housingMarket.active()) { housingMarket.reprice(expectedMonthly); parking.reprice(expectedMonthly); return; }
        double target = rentTarget();
        if (target > 0) {
            lastRentTarget = target;
            rentPrice = Retail.stickyPrice(rentPrice, target, expectedMonthly, 1.0 / LEASE_MONTHS);
            if (rentPrice < 0) rentPrice = 0;
        }
        double studioTarget = studioRentTarget();
        if (studioTarget > 0) {
            lastStudioTarget = studioTarget;
            studioRentPrice = Retail.stickyPrice(studioRentPrice, studioTarget, expectedMonthly, 1.0 / LEASE_MONTHS);
            if (studioRentPrice < 0) studioRentPrice = 0;
        }
    }

    /** CPI rent level: like-for-like paid class prices, chained on the preceding month's occupied doors. */
    public double getAverageRentPaid() {
        if(housingMarket.active())return housingMarket.rentPriceIndex();
        double weight = studioRentWeight + familyRentWeight;
        if (weight <= 0) return rentPrice;
        return (studioRentWeight * studioRentPrice + familyRentWeight * rentPrice) / weight;
    }

    /** Where that average is heading - the invariant HousingCheck asserts the break-even against. */
    public double blendedRentTarget() {
        double sw = Math.max(0, studioRentWeight), fw = Math.max(0, familyRentWeight);
        double weight = sw + fw;
        if (weight <= 0) return getRentTarget();
        return (sw * studioRentTarget() + fw * rentTarget()) / weight;
    }

    /**
     * The month's rent, billed off the actual match: each segment's weight
     * at its own price. Two fallbacks, both real: a city with no homes
     * recorded, and the load path before the first housing pass.
     */
    public double getRentIncome() {
        if(housingMarket.active())return housingMarket.receipts();
        double weight = studioRentWeight + familyRentWeight;
        if (weight > 0) return studioRentWeight * studioRentPrice + familyRentWeight * rentPrice;
        if (homes <= 0) return Math.min(household, population) * rentPrice;
        return Math.min(occupiedHomes, homes) * averageHomeSize() * rentPrice;
    }

    /* ===================================================================
       THE SALE, at the bottom of the month
       =================================================================== */

    @Override
    public void sellOwnPriced(Markets markets, Game game) {
        GoodsMarket m = markets.get(Good.HOUSING);
        rBilledStudioWeight = studioRentWeight;
        rBilledFamilyWeight = familyRentWeight;
        double income = getRentIncome();
        rRentIncome = income;
        if(housingMarket.active()) {
            for(var c:housingMarket.classes())if(c.occupied>0) {
                double value=housingMarket.leases().stream().filter(l->l.home().equals(new ham.citybuildersim.HousingInventory.Key(c.recipe,c.dwelling)))
                        .mapToDouble(ham.citybuildersim.HousingChoice.Lease::bill).sum();
                bookSale(m.record(key(),Trade.HOUSEHOLDS,c.occupied,value/c.occupied));
            }
            // RES4: only Real Estate's share of the bays let is its revenue; the common share is paid into the common account at settlement.
            bookParkingLet(parking.realEstateReceipts());
            housingMarket.sold();return;
        }
        if (income <= 0) return;
        if (studioRentWeight + familyRentWeight > 0) {
            if (studioRentWeight > 0) bookSale(m.record(key(), Trade.HOUSEHOLDS, studioRentWeight, studioRentPrice));
            if (familyRentWeight > 0) bookSale(m.record(key(), Trade.HOUSEHOLDS, familyRentWeight, rentPrice));
        } else {
            double let = income / Math.max(rentPrice, game.getDenomination().money(1e-12));
            bookSale(m.record(key(), Trade.HOUSEHOLDS, let, rentPrice));
        }
    }

    /**
     * Rent walks here, and only here: moving a lagged price one step toward
     * its target IS a month passing, and the load path must not do it.
     */
    @Override
    public void endOfMonth(Game game) {
        repriceRent();
    }

    /** The landlords hold no stock: a home is not a unit in a warehouse. */
    @Override
    public double getInventoryValue() { return 0; }

    /* ===================================================================
       PLANNING - off jobs, and off the segment that is short
       =================================================================== */

    /**
     * False (HD1): the landlords build homes before anyone can staff them. Population is min(housing, jobs x
     * 2.25), so the people who would fill a block's office and maintenance posts are the ones its homes bring;
     * plan() never asks staffing(), and the investors' build card must not either (ITS STAFF, above).
     */
    @Override
    public boolean ordersOnlyWhatItCanStaff() { return false; }

    @Override
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {

        String sector = key();

        /*
         * NOT ONE ORDER AT A TIME (0.7.17), AND NO MONTHS OF WORK EITHER
         * (BA1). The landlords held orders while what their sites owed was
         * at most MAX_ORDER_MONTHS of the builders' site output, each order
         * sized to stay inside it (withinMonthsOfWork()), and a smaller home
         * tried when not one of the best fitted. None of that is left: an
         * order is sized to the shortage and the land (BusinessInvestment,
         * EVERY BUSINESS MAY BUILD AHEAD, Jerus: "why not let contracts
         * flow? ... too much and contracts get expensive thus business stop
         * trying to place orders"). What rations the landlords is what
         * rations everyone: the price of a point, each home priced on the
         * queue the ones before it leave (BuildersShort.meanPremium()), and
         * the lender's test on the loan grown over the wait (Game,
         * considerOnMortgage(); Mortgage.decide()).
         */
        // Every post, the builders' laid-off crews included (0.7.17): a post
        // laid off for want of work is a job that comes back with the work -
        // see BuildingManager.getPostsWithheld().
        long totalJobs = game.getPopulationManager().getTotalJobs() + buildings.getPostsWithheld();
        long housingCapacity = game.getHouseholdCapacity();

        /*
         * Population is min(housing, jobs x 2.25), so housing demand IS the
         * job market - and the job market a block of flats will open into is
         * not the one standing when it is ordered. Jobs on site count: they
         * are committed, funded and visible. A population trend does not: it
         * would be reading the landlords' own echo.
         */
        long jobsComing = buildings.getJobsUnderConstruction();
        // (HD1: the landlords' own posts are in these two - 2 a Studio or Low-Rise, at 2.25 heads each: about 2.8% more
        // latent demand on a 160-head block, a little that converges, since the block then houses those heads too.)
        double latentDemand = (totalJobs + jobsComing) * 2.25;
        /*
         * ...AND SO DO THE HOMES ON SITE (0.7.17), for the same reason and now
         * that there can be more than one order of them. With one order at a
         * time nothing of the landlords' was ever on site when they planned,
         * so the standing stock was the whole supply; holding work by the
         * month, a planner that did not count its own orders would order the
         * same shortage again every month until the first one opened - the
         * hog cycle BuildingManager.productionUnderConstruction() describes.
         */
        double comingCapacity = capacityOnSite();
        // Spare homes are a margin over demand, including the homes already ordered (RN1-H).
        double headShortfall = latentDemand * (1 + BusinessInvestment.TARGET_HEADROOM)
                - housingCapacity - comingCapacity;

        // A shortage of family doors is its own reason to build, and one that
        // building more studios cannot answer.
        double familyShortfall = doorsWanted(true);

        if (headShortfall <= 0 && familyShortfall <= 0 && (!housingMarket.active() || housingMarket.result().unplaced()+housingMarket.result().crowded()+housingMarket.sharingGroups()<=0)) {
            return BusinessInvestment.Decision.no(sector, comingCapacity > 0
                    ? String.format("housing ahead of jobs (%,d now, %,d coming), homes for %,.0f on site",
                            totalJobs, jobsComing, comingCapacity)
                    : String.format("housing ahead of jobs (%,d now, %,d coming)", totalJobs, jobsComing));
        }

        var typedForecast=forecast();
        BuildingsTemplate best = null;
        double bestScore = 0, bestDoors = 0;
        String blocked = null;
        String blockedLand = null;

        for (BuildingsTemplate t : buildings.getTemplatesBySector(sector)) {
            if (t.getCapacity() <= 0) continue;
            // ...nor a kind of home it is selling (RES5): no round trip, its own sale against its own new build.
            if (housingMarket.active() && homeMarket.exiting(t.getId())) { blocked = "it is selling its homes of this kind"; continue; }

            // What it would actually let, not what it holds.
            double doors = fillableDoors(t, headShortfall);
            // ...the rent the doors it would let bill, and the power bill their tenants pay the utility with it (PW8), off one match.
            var typedTake=typedForecast!=null?typedForecast.take(t,1):null;
            double typedIncome=typedTake!=null?typedTake.rent():0;
            if(housingMarket.active())doors=typedIncome>0?Math.min(t.getDwellings(),typedIncome/Math.max(game.getDenomination().money(1e-30),
                    housingMarket.meanPerCapacity(t)*t.getCapacity()/t.getDwellings())):0;
            if (doors <= 0) {
                blocked = "nobody the city has could live in one";
                continue;
            }
            double price = priceForSegment(t);

            // WHETHER to build is asked at full occupancy; WHICH on the doors
            // the city would actually fill. Asking both on fillable doors
            // stopped a city building housing entirely.
            double hurdle = game.getEconomyManager().housingBuildHurdle(t);
            // A block let to its last door at quotes struck on the hurdle (HousingMarket.unbuiltQuote()) earns the hurdle
            // itself with its tenants' power bill, to the rounding of the sum of its leases' bills. The hurdle is the tenant's
            // whole cost of the home, the carry and the power, and the rent is cleared with the bill (PW8, housingBuildHurdle()).
            double tie = housingMarket.active() ? Math.max(MoneyAudit.ULP_STEPS * Math.ulp(hurdle), MoneyAudit.RELATIVE_TOLERANCE * hurdle) : 0;
            double gross = housingMarket.active() ? (typedTake != null ? typedTake.gross() : 0)
                    : t.getCapacity() * price + game.getEconomyManager().housingTenantsBill(t);
            if (hurdle > 0 && gross < hurdle - tie) {
                blocked = String.format("rent does not cover a new %s", t.getName());
                continue;
            }
            if(plans.plotsAvailableFor(t)<1){
                if(blockedLand==null)blockedLand=plans.landReason(t);
                continue;
            }

            double income = housingMarket.active()?typedIncome:doors * FamilyModel.rentWeightOf(t.homeSize()) * price;
            double cost = plans.getCostOf(t, 1);
            if (cost <= 0) continue;
            // Rank the rent these doors would earn after their own operating
            // costs, before interest; the lender still judges the financing.
            double score = (income - game.getEconomyManager().housingCarry(t)) / cost;
            // Legacy partial-fill NOI ranks eligible positive-gross projects;
            // it must not add another profitability gate after the full hurdle.
            if (income > 0 && (best == null || score > bestScore)) {
                bestScore = score;
                best = t;
                bestDoors = doors;
            }
        }

        if (best == null) {
            if(blockedLand!=null)return BusinessInvestment.Decision.noLand(sector,blockedLand);
            if(housingMarket.active()&&headShortfall<=0&&familyShortfall<=0)
                return BusinessInvestment.Decision.no(sector,String.format("housing ahead of jobs (%,d now, %,d coming); %s",
                        totalJobs,jobsComing,blocked!=null?blocked:"new homes would not cover their costs"));
            return BusinessInvestment.Decision.no(sector, blocked != null ? blocked : "nothing worth building");
        }

        // Sized on whichever shortage is the bigger.
        double byHeads = headShortfall;
        double byDoors = typedForecast!=null?(double)typedForecast.quantityNeeded(best)*best.getCapacity()
                :bestDoors * FamilyModel.rentWeightOf(best.homeSize());
        double gap = Math.max(byHeads, byDoors);
        int wanted = best.getCapacity() > 0 ? Math.max(1, (int) Math.ceil(gap / best.getCapacity())) : 1;
        int plots = plans.plotsAvailableFor(best);
        if (plots < 1) return BusinessInvestment.Decision.noLand(sector, plans.landReason(best));

        // ...what the shortage needs, on the land there is: no months of the builders' work to fit it in (BA1, above).
        int quantity = Math.min(wanted, plots);
        if (typedForecast != null) {
            double hurdle = game.getEconomyManager().housingBuildHurdle(best);
            int rejected = 0;
            while (quantity > 1 && typedForecast.take(best, quantity).gross() < hurdle * quantity) {
                rejected = quantity;
                quantity = Math.max(1, quantity / 2);
            }
            // One project already cleared this forecast/hurdle above. Explore
            // the last rejected bracket without discarding the accepted lower.
            // Placement preferences do not imply globally monotone receipts;
            // every midpoint we accept must clear the actual hurdle itself.
            while (rejected - quantity > 1) {
                int midpoint = quantity + (rejected - quantity) / 2;
                if (typedForecast.take(best, midpoint).gross() >= hurdle * midpoint) quantity = midpoint;
                else rejected = midpoint;
            }
        }

        return new BusinessInvestment.Decision(sector, best, quantity,
                familyShortfall > 0 && headShortfall <= 0
                        ? String.format("%,.0f households need a door a child is allowed in", familyShortfall)
                        : String.format("%,.0f capacity needed for demand plus headroom against %,d units", byHeads, housingCapacity),
                true);
    }

    /** Households in one segment with no door of their own, or fewer than none. */
    public double doorShortfall(boolean family) {
        return family ? familySeekers - familyHomes : studioSeekers - studioHomes;
    }

    /**
     * The same shortfall as a planner reads it: less the doors of that
     * segment already on the landlords' sites (0.7.17) - see plan(), "AND SO
     * DO THE HOMES ON SITE". Standing doors only for whether a door may be
     * sold (hasDoorsToSpare()): a site is not a home anybody lives in.
     */
    private double doorsWanted(boolean family) {
        return doorShortfall(family) - doorsOnSite(family);
    }

    /** Doors of one segment on the landlords' sites. */
    private double doorsOnSite(boolean family) {
        double doors = 0;
        if (buildings == null) return 0;
        for (ham.citybuildersim.BuildingsStacks s : buildings.getStacksUnderConstruction()) {
            BuildingsTemplate t = s.getBuilding();
            if (!key().equals(t.getSector()) || t.getCapacity() <= 0) continue;
            if ((t.homeSize() > FamilyModel.STUDIO_MAX_SIZE) != family) continue;
            int units = t.getDwellings() > 0 ? t.getDwellings() : Math.max(1, t.getCapacity() / 4);
            doors += s.getUnderConstruction() * (double) units;
        }
        return doors;
    }

    /** People of capacity on the landlords' sites. */
    private double capacityOnSite() {
        return buildings == null ? 0 : buildings.underConstructionBySector(key(), t -> t.getCapacity());
    }

    /**
     * Months of the builders' site output the landlords' sites owe (0.7.17),
     * for the investor page. NaN with nothing on site.
     */
    public double monthsOfWorkOnSite() {
        if (game == null || game.getBusinessInvestment() == null) return Double.NaN;
        return game.getBusinessInvestment().monthsOfWorkOnSite(key(), game.getBuildingOutputAtEveryPost());
    }

    /** Whether the segment this template belongs to has spare doors. */
    private boolean hasDoorsToSpare(BuildingsTemplate t) {
        boolean family = t.homeSize() > FamilyModel.STUDIO_MAX_SIZE;
        return doorShortfall(family) < 0;
    }

    /**
     * The head shortage plan() would see if it were asked right now - for the credit check, and the harnesses. EVERY POST THE CITY OFFERS (R3b): the
     * buildings' (live, as the credit check always read them) and the research posts the grants buy, which are jobs the labour market fills and which
     * plan() counts through the population manager's jobs (Game.getJobs()); the buildings' alone left the credit check blind to them. Game.getJobs() is
     * the buildings' array with the posts added, so in a city with no post held it is the buildings' own figure and nothing here moves.
     */
    public double latentHeadShortfall() {
        long standing = buildings.getPostsWithheld();   // every post, as plan() reads them (0.7.17)
        for (long n : game == null ? buildings.getTotalJobs() : game.getJobs()) standing += n;
        double latent = (standing + buildings.getJobsUnderConstruction()) * 2.25;
        return latent * (1 + BusinessInvestment.TARGET_HEADROOM)
                - buildings.getTotalHouseCapacity() - capacityOnSite();
    }

    /**
     * How many of this template's doors the city would actually put somebody
     * in: a studio only a studio-seeker; a family unit a family first and
     * then a studio-seeker the studios have no room for. Capped at what the
     * building has, plus the people who have not arrived yet, split between
     * the segments in the proportion the city's own households take.
     */
    private double fillableDoors(BuildingsTemplate t, double headShortfall) {
        int units = t.getDwellings() > 0 ? t.getDwellings() : Math.max(1, t.getCapacity() / 4);
        boolean family = t.homeSize() > FamilyModel.STUDIO_MAX_SIZE;
        double studioNeeded = doorsNeeded(false, headShortfall);
        if (!family) return Math.min(units, studioNeeded);
        return Math.min(units, doorsNeeded(true, headShortfall) + studioNeeded);
    }

    /**
     * Doors one segment is short: households here with nowhere, plus the
     * ones the job market is about to bring, at the segment's own household
     * size. The shortfall is SIGNED: arrivals move into the empty flats that
     * are already standing before they need new ones.
     */
    private double doorsNeeded(boolean family, double headShortfall) {
        double here = doorsWanted(family);
        if (headShortfall <= 0) return Math.max(0, here);
        double heads = studioSeekerHeads + familySeekerHeads;
        double share = heads > 0 ? (family ? familySeekerHeads : studioSeekerHeads) / heads : .5;
        double coming = headShortfall * share / Math.max(1, averageHouseholdSize(family));
        return Math.max(0, here + coming);
    }

    /** The housing forecast the landlords weigh a home on now (KT3), built at this call: what one reading of the city hands every home it weighs; null off the typed market, where a weighing reads none. */
    public ham.citybuildersim.HousingMarket.Forecast forecast() {
        return housingMarket.active() ? housingMarket.forecast(game) : null;
    }

    /** The price the segment this template belongs to is charging. */
    public double priceForSegment(BuildingsTemplate t) {
        if(housingMarket.active())return housingMarket.meanPerCapacity(t);
        return t.homeSize() <= FamilyModel.STUDIO_MAX_SIZE ? studioRentPrice : rentPrice;
    }

    /**
     * What the city's households would pay for it, not what it would collect
     * if it were full. THE SAME VALUATION plan() uses, and it has to be: this
     * decides whether the sector may BORROW for the building.
     *
     * ...for one new building already resolved (QN1; NewUnit): its dwellings, capacity and home size are the template's.
     */
    @Override
    protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order) {
        return rentForOrder(u.template(), order.count(), plans, null);
    }

    /**
     * ...on a housing forecast in hand (KT3), or on one of its own with none given. WHY: a forecast is the planner's read of
     * every household, vacant door and funded site (HousingMarket.forecast()), some 2 ms at 30,000 people, and one home's
     * income on it a tenth of that; a page that weighs all fourteen homes built 42 to 84 of them, one to each question.
     * Whoever weighs several in one reading of the city builds one (forecast()) and hands it to each. It is nobody's to
     * keep: the next draw, or the next line of the month, builds its own.
     */
    public double rentForOrder(BuildingsTemplate t, long count, BusinessInvestment plans, ham.citybuildersim.HousingMarket.Forecast forecast) {
        if(t!=null&&housingMarket.active())return forecast!=null?forecast.income(t,count):housingMarket.candidateIncome(game,t,count);
        double units = count * (double) (t.getDwellings() > 0 ? t.getDwellings() : Math.max(1, t.getCapacity() / 4));
        FamilyModel families = plans.families();
        if (families == null) return count * t.getCapacity() * rentPrice;
        double doors = Math.min(units, fillableDoors(t, latentHeadShortfall()));
        if (doors <= 0) doors = units * (families.marginalRentWeight(t.homeSize()) > 0 ? 1 : 0);
        return doors * FamilyModel.rentWeightOf(t.homeSize()) * priceForSegment(t);
    }

    /**
     * Housing: demand is people actually living in it. Empty units can go; occupied ones never.
     * RES5: under the home market, its own book (HomeMarket.ownBook()): the people in its let titles against all its titles' room, outside
     * what it already has up for sale, since a sale moves a title and never a home, and the city's totals would never see one.
     */
    @Override
    public double[] retirementDemandAndCapacity(Game game) {
        if (game != null && housingMarket.active()) return homeMarket.ownBook(game);
        return new double[] { population, game == null ? household : game.getHouseholdCapacity() };
    }

    /** RES5: a home is sold standing, never demolished for money: a rule that sheds one lists its titles (HomeMarket.exit()). */
    @Override
    public boolean sellsStanding(BuildingsTemplate t) { return t != null && t.getHousingRecipe() != null && housingMarket.active(); }

    /** RES5: the structures' worth of a recipe's homes it holds outside its exits. */
    @Override
    public long standingHeld(BuildingsTemplate t) { return game == null || !sellsStanding(t) ? 0 : homeMarket.standingHeld(game, t); }

    /**
     * A residential holding is only sheddable if ITS OWN segment has doors to
     * spare - AND NOBODY IN THE CITY IS SHARING A DOOR THEY DID NOT CHOOSE.
     *
     * THE SEGMENT TEST ALONE LET A CITY DEMOLISH ITSELF, and the run that found
     * it is worth writing down. A distressed landlord in a city of 32,022
     * people sold 5,800 of its 13,272 homes in SEVEN MONTHS - beds went from
     * 40,650 to 22,858, under a population that did not move - and left 1,137
     * households with nowhere for the next hundred and forty months.
     *
     * The segment totals were telling the truth and were still the wrong
     * question. There were twice as many doors as households, so both segments
     * read "spare" throughout; what they cannot see is that a segment's slack
     * is spread over four different SIZES and the doors being sold were the
     * ones people were living in. Whether a given set of households fits a
     * given set of doors is a packing question and no comparison of totals
     * answers it - which is exactly what FamilyModel's own header says about
     * the same arithmetic, and this method had not caught up.
     *
     * FamilyModel knows the answer as a FACT rather than an estimate, because
     * it has just done the packing: anybody it could not place, and anybody it
     * could only place by doubling them up with someone else. Neither is a
     * normal state - the doubling valve runs only when the first pass fails -
     * so either one means the city is short of doors, whatever the totals say,
     * and a landlord in a city short of doors does not get to sell one.
     *
     * A PROPER FIX IS SIZE-LEVEL SLACK and it is a bigger piece of work: the
     * retirement rule should ask which sizes are free rather than which
     * segments. This is the guard that stops the damage while that is written.
     */
    @Override
    public boolean mayRetire(BuildingsTemplate t) {
        // ...never a home (HO1): held with their carrying bills, not demolished for money.
        if(t!=null&&t.getHousingRecipe()!=null)return false;
        if(housingMarket.active()&&t!=null&&t.getHousingRecipe()!=null){
            var standing=buildings.getStack(t);
            if(standing==null||standing.getQuantity()==0)return false;
            var inventory=buildings.getHousingInventory();
            for(var d:t.getHousingRecipe().mix()){
                var key=new ham.citybuildersim.HousingInventory.Key(t.getId(),d.id());
                if(inventory.owned(key,ham.citybuildersim.HousingInventory.Owner.REAL_ESTATE)-d.count()
                        <inventory.occupied(key,ham.citybuildersim.HousingInventory.Owner.REAL_ESTATE))return false;
            }
        }
        if (game != null && game.getFamilies() != null) {
            ham.citybuildersim.FamilyModel f = game.getFamilies();
            if (f.getStillUnplaced() > 0 || f.getDoubledUpHouseholds() > 0) return false;
        }
        return hasDoorsToSpare(t);
    }

    /** Every class of a retired structure must come from actual vacant RE titles. RES5: a home's, from its titles not already up for sale. */
    @Override public long limitSpareRetirement(BuildingsTemplate t,long quantity,double keepAtLeast){
        if(t!=null&&t.getHousingRecipe()!=null)return Math.max(0,Math.min(quantity,standingHeld(t)));
        if(!housingMarket.active()||t==null||t.getHousingRecipe()==null)return quantity;
        var inventory=buildings.getHousingInventory();long allowed=quantity;
        for(var d:t.getHousingRecipe().mix()){
            var key=new ham.citybuildersim.HousingInventory.Key(t.getId(),d.id());
            allowed=Math.min(allowed,(long)Math.floor(inventory.vacant(key,ham.citybuildersim.HousingInventory.Owner.REAL_ESTATE)/d.count()));
        }
        return Math.max(0,allowed);
    }

    @Override
    public String noRetirementReason(boolean distress) {
        // HO1: no home is demolished for money; RES5: one is sold standing, so a rule finds nothing to shed only when every title is up.
        return "every home it holds is already up for sale";
    }

    /** People, not doors: the measure the spare-capacity rule counts in. */
    @Override
    public double unitsOf(BuildingsTemplate t) { return t.getCapacity(); }

    /* ===================================================================
       THE SCREEN
       =================================================================== */

    /** Its formal statements' format (0.7.74, spec-sector-statements 4.6): a landlord, whose middle line is its net operating income, before its mortgages. */
    @Override
    public ham.citybuildersim.SectorStatements.Format statementFormat() { return ham.citybuildersim.SectorStatements.Format.LANDLORDS; }

    @Override
    public String inputLabel() { return "Repairs"; }

    @Override
    public boolean hasPlantBlock() { return false; }

    @Override
    public List<Line> ownLines(Game game) {
        Formats f = Formats.INSTANCE;
        List<Line> lines = new java.util.ArrayList<>();
        lines.add(Line.head("The doors"));
        lines.add(Line.of("Homes owned", f.count(homes)));
        lines.add(Line.of("Let", f.count(occupiedHomes)));
        double empty = Math.max(0, homes - occupiedHomes);
        lines.add(Line.of("Standing empty", f.count(empty), empty > 0 ? Line.Tone.WARN : Line.Tone.GOOD));

        double perDoor = game == null ? 0 : game.getHouseholds().rentPerHousehold();
        double beds = rentPrice > 0 ? perDoor / rentPrice : 0;

        lines.add(Line.head("Family homes, per person of capacity"));
        lines.add(Line.of("Charged now", f.amount(rentPrice)));
        lines.add(Line.of("Heading for", f.amount(getRentTarget()),
                getRentTarget() > rentPrice ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.of("Households per door", String.format("%.2f", familyPressure()),
                familyPressure() > 1.2 ? Line.Tone.BAD : familyPressure() > 1 ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.note("Rent moves toward its target a fraction of the gap a month rather than "
                + "jumping — leases do not all end in the same week. So a rent that is "
                + "about to rise is visible here months before it is felt."));

        lines.add(Line.head("Studios and one-beds"));
        lines.add(Line.of("Charged now", f.amount(studioRentPrice)));
        lines.add(Line.of("Heading for", f.amount(getStudioRentTarget()),
                getStudioRentTarget() > studioRentPrice ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.of("Households per door", String.format("%.2f", studioPressure()),
                studioPressure() > 1.2 ? Line.Tone.BAD : studioPressure() > 1 ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.of("Doors", f.count(studioHomes) + " against " + f.count(familyHomes) + " family"));
        lines.add(Line.note("Nobody with a child may live in a studio, so the two are priced as two "
                + "markets. If the family figure is high and this one is low, the city is "
                + "not short of housing — it is short of the right shape of it, and "
                + "building more studios will not touch it."));

        lines.add(Line.of(beds > 0 ? String.format("What one let home pays, billed for %.1f", beds)
                                   : "What one let home pays",
                perDoor > 0 ? f.amount(perDoor) : "not struck yet",
                perDoor > 0 ? Line.Tone.HEAD : Line.Tone.MUTED));
        lines.add(Line.note("The price above is per head of capacity, not per front door. This line is "
                + "the same money over the other denominator, read from the households' own "
                + "ledger — it is the rent figure the People screens print."
                + (perDoor > 0 ? "" : " It is struck when a month closes, so it reads nothing"
                        + " until a month has passed.")));

        lines.add(Line.head("What sets the price"));
        lines.add(Line.of("The cost of the next home", f.amount(structurePerCapacity + landPerCapacity)));
        lines.add(Line.note(String.format("Per person of capacity: %s of building and %s of ground. What it would "
                + "cost to put up one more, which is what a balanced market pays for. "
                + "Cheap land and cheap materials are a rent policy.",
                f.amount(structurePerCapacity), f.amount(landPerCapacity))));
        lines.add(Line.of("They will not go below", f.amount(rentBreakEven()), Line.Tone.MUTED));
        lines.add(Line.note("Repairs, property tax and interest on what the company already owes, "
                + "over every head its buildings hold — what the standing stock costs "
                + "to hold whether anyone is in it or not. Rent can be pushed down to "
                + "this by a glut and no further: below it the landlords are paying to "
                + "house people. An empty home still costs this, which is why building "
                + "doors nobody wants is not free."));
        return lines;
    }

    /* ===================================================================
       SAVE, RESET, THE REFORM
       =================================================================== */

    @Override
    protected void saveExtras(Map<String, Double> extras) {
        extras.put("rentPrice", rentPrice);
        extras.put("studioRentPrice", studioRentPrice);
        extras.put("lastRentTarget", lastRentTarget);
        extras.put("lastStudioTarget", lastStudioTarget);
        extras.put("studioRentWeight", studioRentWeight);
        extras.put("familyRentWeight", familyRentWeight);
        extras.put("billedStudioWeight", rBilledStudioWeight);
        extras.put("billedFamilyWeight", rBilledFamilyWeight);
        extras.put("rentIncome", rRentIncome);
        extras.put("homes", (double) homes);
        extras.put("occupiedHomes", getOccupiedHomes());
        extras.put("strandedDebtShare", strandedDebtShare);
        // RN2: the count the share moves against, so a reload's first count moves the share as the live city's does (see setOwnedHousingCapacity()).
        extras.put("ownedCapacity", ownedCapacity);
    }

    @Override
    protected void restoreExtras(Map<String, Double> extras) {
        rentPrice = extras.getOrDefault("rentPrice", rentPrice);
        studioRentPrice = extras.getOrDefault("studioRentPrice", studioRentPrice);
        lastRentTarget = extras.getOrDefault("lastRentTarget", 0.0);
        lastStudioTarget = extras.getOrDefault("lastStudioTarget", 0.0);
        studioRentWeight = extras.getOrDefault("studioRentWeight", 0.0);
        familyRentWeight = extras.getOrDefault("familyRentWeight", 0.0);
        rBilledStudioWeight = extras.getOrDefault("billedStudioWeight", 0.0);
        rBilledFamilyWeight = extras.getOrDefault("billedFamilyWeight", 0.0);
        rRentIncome = extras.getOrDefault("rentIncome", 0.0);
        homes = Math.round(extras.getOrDefault("homes", 0.0));
        occupiedHomes = extras.getOrDefault("occupiedHomes", 0.0);
        strandedDebtShare = extras.getOrDefault("strandedDebtShare", 0.0);
        // RN2: the count waits for the load's rebuild, which counts from nothing (the share kept as saved), and goes back after it:
        // see restoreLoadedCapacity(). A save from before RN2 has none, and loads as every save did before: the rebuild's count stands.
        ownedCapacity = 0;
        loadedCapacity = extras.getOrDefault("ownedCapacity", Double.NaN);
    }

    @Override
    protected void resetExtras() {
        housingMarket.reset();
        parking.reset();                                                  // RES4: a new city has no bays let
        homeMarket.reset();                                               // HO1: a new city has sold no home
        rentPrice = rentFor(wageAnchor);
        studioRentPrice = rentPrice;
        lastRentTarget = lastStudioTarget = 0;
        studioRentWeight = familyRentWeight = 0;
        rBilledStudioWeight = rBilledFamilyWeight = 0;
        rRentIncome = 0;
        homes = 0; occupiedHomes = 0; household = 0; population = 0; householdCount = 0;
        strandedDebtShare = 0;
        marginalHousingCost = structurePerCapacity = landPerCapacity = 0;
        studioCostPerCapacity = familyCostPerCapacity = ownedCapacity = 0;
        loadedCapacity = Double.NaN;
        studioHomes = familyHomes = 0;
        studioSeekers = familySeekers = studioSeekerHeads = familySeekerHeads = 0;
    }

    /** The prices and the per-capacity costs are money; the doors, the weights and the rates are not. */
    @Override
    protected void redenominateExtras(double scale) {
        housingMarket.redenominate(scale);
        parking.redenominate(scale);                                      // RES4: the asks, carries and common cash are money
        homeMarket.redenominate(scale);                                   // HO1: the quotes, the carrying charges, the cohorts and the accounts are money
        rentPrice *= scale;
        studioRentPrice *= scale;
        lastRentTarget *= scale;
        lastStudioTarget *= scale;
        rRentIncome *= scale;
        marginalHousingCost *= scale;
        structurePerCapacity *= scale;
        landPerCapacity *= scale;
        studioCostPerCapacity *= scale;
        familyCostPerCapacity *= scale;
    }
}
