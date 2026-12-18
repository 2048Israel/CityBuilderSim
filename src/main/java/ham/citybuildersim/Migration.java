package ham.citybuildersim;

/**
 * Why people move to this city, and the much narrower question of why they leave.
 *
 * This class is what replaced `min(housing, jobs * 2.25)`. That expression was
 * the population: derived fresh every month from nothing, with no memory, so a
 * finished tower filled instantly and a demolished one erased its residents. It
 * is now a TARGET that migration chases, and the chasing is what gives the city
 * inertia.
 *
 * ==================== JERUS'S SPEC ====================
 *
 *   "make it so its city housing space and current jobs available. If a city is
 *    full but has jobs, they'll still move in."
 *
 *   "homes pull too, but not as much as jobs. Crowding slows but jobs is still
 *    the main factor."
 *
 *   "they only leave if the respective job tier cashflow is declining for 12
 *    months straight or is zero."
 *
 * ======================================================
 *
 * THE PULL is a weighted target, jobs three parts to housing one:
 *
 *   jobs  -> every post supports RESIDENTS_PER_JOB people, worker and household
 *   homes -> the people the city's residential buildings comfortably hold
 *
 * Weighting them rather than taking the smaller of the two is the whole change
 * Jerus asked for. A minimum makes housing a GATE - build one house too few and
 * the city stops dead no matter how many jobs are going begging. A weighted sum
 * makes it a PULL: a city with jobs and no houses still attracts people, they
 * just arrive into a shortage. Which is what actually happens, and what the
 * flatshare model in FamilyModel was built to absorb.
 *
 * Since WG2 the pulls lift the HOMES' draw only. Senior care, cheap rents and
 * a safe city change how many people the city's homes draw; the jobs' draw is
 * cut by a dear or an unsafe city and never raised by anything, and arrivals
 * slow as the city's out-of-work share passes HEALTHY_OUT_OF_WORK and stop at
 * ARRIVALS_STOP_OUT_OF_WORK (see MIGRATION AIMS AT A HEALTHY SLACK).
 *
 * Housing gets a say twice, and the second is the interesting one: it also
 * DAMPS. A crowded city keeps attracting people, more slowly, until there is
 * physically nowhere left to put them - and that point is asked of FamilyModel
 * rather than typed in here, because it has to be the same line as the one where
 * the squeeze runs out of valves. See crowdingFactor().
 *
 * THE PUSH is deliberately hard to trigger. A negative gap does NOT empty a
 * city; a city with more people than jobs is a city with unemployment, not a
 * city with an exodus. People only leave when a pay tier has been shrinking for
 * a solid year or has stopped paying anything at all - which means a bust takes
 * a year to start and then years to play out, and a bad month is just a bad
 * month. That asymmetry is the point of the twelve-month gate.
 *
 * One push has joined it since WG2, and it is the unemployment the paragraph
 * above says is no exodus: the jobless past HEALTHY_OUT_OF_WORK of the labour
 * force leave too, whatever their wage, a drift and no evacuation: the excess
 * over the healthy rate is counted in labour-force adults, but SURPLUS_DEPARTURE_RATE
 * of it (a fiftieth) a month is counted in PEOPLE, and the people who go leave as
 * the city's own do, households and all (cohorts.migrate() takes them out of every
 * age band at the city's shape). So the jobless excess itself falls by about that
 * rate times the adult share of those who go, while arrivals have slowed to meet it.
 */
public class Migration {

    /* ------------------------------- the dials ------------------------------- */

    /* =====================================================================
       HOW MANY RESIDENTS A JOB SUPPORTS

       This used to be the constant 2.25, inherited from Jerus's original
       `totalJobs * (1 + adultPercent) * 1.5` with adultPercent at .5. Nobody
       ever typed 2.25; it was 1.5 x 1.5, and what it MEANT was buried.

       What it meant, reconstructed: with half the city working, two residents
       staff one job exactly. At exactly two the city would have precisely enough
       workers for precisely the jobs - no unemployment, every adult employed,
       and a labour market with no slack at all, oscillating between fully
       staffed and one person short. 2.25 is 12.5% more workers than posts, which
       is about 11% unemployment.

       So 2.25 = 1.125 / 0.5, and written that way it derives itself.

       WHY IT HAD TO STOP BEING A CONSTANT. The workforce is no longer half the
       city - it is the actual adults, around 57.5% in a settled one. The same
       2.25 then supplies 1.294 workers per post rather than 1.125, and the
       number that meant "11% unemployment" quietly came to mean 23%. It drifted
       without anyone touching it, because the thing underneath it moved.

       Now it follows the age structure. A city that ages has fewer workers per
       resident and therefore needs more residents per job, and the target moves
       with it instead of disagreeing with it in silence. At a 50% adult share
       this returns exactly 2.25 - Jerus's number, reconstructed rather than
       replaced.
       ===================================================================== */

    /** Workers per post the city aims to have, over and above one each. */
    public static final double TARGET_LABOUR_SLACK = .125;

    /**
     * Below this the arithmetic stops meaning anything - a city that is 10%
     * adults would demand ten residents per job and grow without limit. Nothing
     * plausible comes near it; it is here so nothing implausible can.
     */
    public static final double MIN_ADULT_SHARE = .25;

    public static double residentsPerJob(double adultShare) {
        double share = adultShare > 0 ? adultShare
                : PopulationCohorts.equilibriumShare(AgeBand.ADULT);
        return (1 + TARGET_LABOUR_SLACK) / Math.max(MIN_ADULT_SHARE, share);
    }

    /** Jobs are the main factor, per Jerus. Homes pull, but less. */
    public static final double JOB_WEIGHT  = .75;
    public static final double HOME_WEIGHT = .25;

    /* ===================================================================
       WHY A CITY WITH GOOD SENIOR CARE IS WORTH MOVING TO

       Jerus's, and it is the answer to a problem the model created for
       itself. Seniors are pure burden here: they draw a pension, occupy a
       home, need the most expensive care in the game and work not at all. An
       ageing pyramid was therefore something to be endured, and the only
       rational play was to hope your city stayed young - which is not a game,
       it is a wait.

       So senior care buys something. At full coverage the city's homes draw
       30% more people, not just old ones: places that look after their
       parents are places people are willing to raise children. It is a
       multiplier on the homes' half of the TARGET rather than on the arrival
       rate, because the claim is about how big a city these conditions
       support, not how fast it fills - the same distinction JOB_WEIGHT and
       ARRIVAL_RATE already make.

       IT WAS A MULTIPLIER ON THE WHOLE TARGET until WG2, and that is why it
       changed: it raised the jobs' draw too, so a city with full senior care
       aimed at 1.46 workers a post and sat at a fifth of its people out of
       work. A place people want to settle is not a place with more jobs; the
       jobs' draw is no longer raised by it (see MIGRATION AIMS AT A HEALTHY
       SLACK, below).
       =================================================================== */

    /** How much more attractive full senior coverage makes the city. */
    public static final double SENIOR_CARE_PULL = .30;

    /* =====================================================================
       WHO ARRIVES, NOT JUST HOW MANY

       Until now an arrival was an undifferentiated person. The city could not
       be short of DOCTORS, only of people - which is why PopulationManager was
       able to staff two hundred doctor posts out of a pool of labourers.

       Now what comes free is a high school diploma and nothing more:
       every band above it starts at zero and is BOUGHT, at a
       premium over the going rate, out of a world that has few graduates to
       spare (WageBand.arrivalCeiling). A small city can import its doctor while
       a big one cannot import two hundred at any price. That is the whole
       reason schools are worth building, and it needs no rule to enforce it.

       And until 0.7.18 nobody arrived WITHOUT a diploma either: the
       unskilled band was fed only by this city's own children ageing out of
       the teen band while the high schools were full or missing - a report
       card on the schools, not an import. Now it is bought like the graduate
       bands, for the wage: nobody at the going rate, the world's own share of
       migrants with no diploma at the ceiling (WageBand.arrivalCeiling()).
       A city that pays its labourers the going rate still grows its own.
       ===================================================================== */

    /**
     * How far a premium has travelled from the going rate to the ceiling.
     *
     * 0 at the going rate, 1 at LabourMarket.MAX_MULTIPLE, straight line
     * between. It is what turns a wage into a REASON TO MOVE for everybody
     * above a diploma: at the going rate there is none, because the going rate
     * is what this trade costs everywhere.
     *
     * Straight rather than curved on purpose. The old model raised the premium
     * to the power 1.6, which reads as "money is worth more than
     * proportionally" - true enough - but it was multiplying a band's fixed
     * world share, so even a band paying 0.70x (nobody hiring, wage on the
     * floor) still drew at 0.56 strength forever. That was the bug Jerus kept
     * finding by playing. Anchoring at 1.00 instead of at 0 is the whole fix;
     * the shape above it is then a tuning question, and a line is the version
     * whose numbers a player can predict.
     *
     * At 2x the going rate a band draws at a third of its ceiling; at 4x, all
     * of it.
     */
    public static double reach(double premium) {
        double span = LabourMarket.MAX_MULTIPLE - 1;
        if (span <= 0) return 0;
        return Math.max(0, Math.min(1, (premium - 1) / span));
    }

    /**
     * What share of a band's unemployable surplus leaves each month, once its
     * wage has stopped falling.
     *
     * THE PUSH FACTOR THE MODEL WAS MISSING (backlog L2: "nothing pushes them
     * out again"). A wage that can still fall is a market still trying to clear;
     * a wage pinned at its floor with workers to spare is a market that has
     * given up, and the adjustment has to happen in people instead. That is
     * precisely what a binding minimum wage does in the real world.
     *
     * Small on purpose. This is a drift out of a town with no work, not an
     * evacuation - and it compounds, so 2% a month is a quarter of the surplus
     * gone within a year.
     */
    public static final double SURPLUS_DEPARTURE_RATE = .02;

    /*
     * MAX_LICENSED_ARRIVALS is gone, and it is worth saying why rather than
     * just deleting it. It capped licence holders at 55% of the graduates they
     * were CARVED OUT OF, because four professions each multiplying a fixed
     * share by premium^1.6 could between them exceed the graduates that were
     * arriving at all. Professions are no longer a subset: each one is its own
     * pull, and the graduate it brings is ADDED to the university band. The cap
     * cannot be exceeded because there is nothing left to exceed - a licence
     * holder is one of the graduates by construction, counted once. LabourCheck
     * asserts that invariant so the deletion stays honest.
     */

    /**
     * What share of a band still moves here when there is no work at its level.
     *
     * THE WAGE ALONE WAS NOT A DETERRENT, and that is what Jerus found: a city
     * with no schools and almost no graduate posts still filled up with
     * graduates. A band with nothing hiring has its wage pinned at the bottom
     * of its range, which is only 0.70x base - and 0.70^1.6 is 0.56, so an
     * utterly unwanted skill was still arriving at more than half strength
     * forever.
     *
     * The missing term is not price, it is OPPORTUNITY. Nobody moves across the
     * country for a job that does not exist, whatever it pays. So the pull is
     * now also weighted by a band's chance of finding work at its own level -
     * its posts against the people already holding them.
     *
     * Not to zero, though. People move for families and weather and a hundred
     * things that are not a job, and a band that can never receive anybody is a
     * city that can never change its mind.
     */
    public static final double OPPORTUNITY_FLOOR = .15;

    /** The multiplier on the target, given senior-care coverage. */
    public static double seniorCarePull(double seniorCoverage) {
        return 1 + SENIOR_CARE_PULL * Math.max(0, Math.min(1, seniorCoverage));
    }

    /* =====================================================================
       AND A CITY NOBODY CAN AFFORD TO LIVE IN IS A CITY PEOPLE DO NOT MOVE TO
       ---------------------------------------------------------------------
       Jerus, asked whether expensive housing should change who moves in: "Yes,
       and it pushes people out too".

       Rent became a market on 2026-09-07 - a cost floor and a scarcity
       multiple, with NO CEILING, deliberately. Unbounded is only a defensible
       specification if something stops it, and the something has to be people:
       a price nobody responds to is not a price, it is a number on a screen,
       and a rent that can rise for ever in a city that never notices is a
       runaway with no brake in it.

       There are two responses and only one of them is new.

       THE PUSH ALREADY EXISTED. Rent is a fixed cost on the household balance
       sheet - HouseholdBalance subtracts it before food - so a household that
       cannot meet it borrows, and one that cannot service the borrowing is
       discharged, and a share of the discharged leave the city. That arrives
       here through setBankruptcyDepartures() and has been audited since the
       day it was written. Dear rent therefore empties a city already, through
       the household's books rather than through a rule about rent, which is
       the better way for it to happen: the city loses the people who cannot
       pay, not a fixed percentage of everybody.

       THE PULL IS NEW, and it is this. Somebody deciding whether to move here
       is not on the balance sheet yet and cannot go bankrupt in advance; they
       look at what a flat costs against what the work pays, and they do not
       come. That is a different mechanism from the push and it fires much
       earlier - long before anyone is discharged, a city can simply stop being
       worth moving to.

       Struck against TARGET_RENT_BURDEN, which is the game's own statement of
       what rent is supposed to cost a working household, so this needs no
       number of its own for "too dear": too dear is dearer than the game
       already says it should be. At the target the multiplier is exactly 1 and
       nothing changes, which is what makes it safe to add to a model that was
       balanced without it.
       ===================================================================== */

    /**
     * How much of the affordability excess turns into people not coming.
     *
     * At 1.0 a city where rent takes twice its target share of income is half
     * as attractive as one where it takes the target share. Hyperbolic rather
     * than linear so it can never reach zero: there is always somebody who will
     * move to an expensive city for the work, which is the whole reason
     * expensive cities exist.
     */
    public static final double PRICED_OUT_WEIGHT = 1.0;

    /**
     * The multiplier dear housing puts on how big a city these conditions
     * support. 1.0 at or below the target burden; falling above it.
     *
     * @param rentBurden rent as a share of take-home, from HouseholdAccounts
     */
    public static double affordabilityPull(double rentBurden) {
        if (!(rentBurden > 0)) return 1;            // no households yet, or no rent
        double excess = (rentBurden - ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN)
                / ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN;
        if (excess <= 0) return 1;
        return 1 / (1 + PRICED_OUT_WEIGHT * excess);
    }

    /**
     * What rent costs a household here, as a share of take-home.
     *
     * Carried in rather than derived, like bankruptcyPush and for the same
     * reason: it is a figure about the month that has just been settled, held
     * by HouseholdAccounts, and re-deriving it here would be reading a flow off
     * the state a month ended in.
     */
    private double rentBurden;

    public void setRentBurden(double burden) { this.rentBurden = Math.max(0, burden); }
    /** The rent burden the pull last weighed: the asking rent's on the typed market (HousingMarket.askedBurden()), else the paid. */
    public double getRentBurden() { return rentBurden; }

    public double getLastAffordabilityPull() { return lastAffordabilityPull; }

    private double lastAffordabilityPull = 1;

    /* =====================================================================
       AND A CITY WITH MORE CRIME THAN IT SHOULD HAVE (2026-09-11)
       ---------------------------------------------------------------------
       Jerus, asked what crime does to who comes and goes: "like dear rent".
       So the same two halves. Above Canada's rate, fewer arrive - the same
       hyperbola as affordabilityPull(), struck on how many times Canada's
       rate the city has - and a share of the city leaves every month in
       proportion to the excess. At or below Canada's rate nothing moves, which
       is what makes it safe to add to a model balanced without it.

       HOW STRONG is a measurement, not the rent's: Cullen and Levitt (1999)
       found a city loses about 1% of its people for every 10% more crime. So
       a city at twice Canada's rate should end about a tenth smaller, and the
       two dials are struck to do that together - the pull takes a tenth off
       the size the city's jobs and homes support, and the push drains 0.05%
       of it a month while the excess lasts. Set first at half the rent's
       weight and 0.2% a month, a college town with no police lost 38% of its
       people to 2x Canada's crime; that is not what crime does to a city.
       ===================================================================== */

    /** How much of the crime excess turns into people not coming: a tenth off at twice Canada's rate. */
    public static final double CRIME_PULL_WEIGHT = .1;

    /** The share of the city that leaves a month for each whole Canada of crime over Canada's. */
    public static final double CRIME_DEPARTURE_RATE = .0005;

    /** The multiplier crime puts on how big a city these conditions support. */
    public static double crimePull(double rateVsCanada) {
        double excess = rateVsCanada - 1;
        if (!(excess > 0)) return 1;
        return 1 / (1 + CRIME_PULL_WEIGHT * excess);
    }

    /** Crime's rate against Canada's, last month's. Carried in like the rent burden. */
    private double crimeVsCanada;
    public void setCrimeVsCanada(double ratio) { this.crimeVsCanada = Math.max(0, ratio); }

    private double lastCrimePull = 1;
    private double lastCrimeDepartures;
    public double getLastCrimePull()       { return lastCrimePull; }
    public double getLastCrimeDepartures() { return lastCrimeDepartures; }

    /**
     * How much of the gap closes each month.
     *
     * Arrivals are fast and departures are slow, which is how cities actually
     * behave - a boom fills in months and a bust empties over years. At 15% a
     * month a city closes most of a gap inside half a year; at 5% a shrinking
     * one takes about a year to shed a quarter of the surplus, and that is on
     * top of the twelve months it takes to qualify at all.
     */
    public static final double ARRIVAL_RATE   = .15;
    public static final double DEPARTURE_RATE = .05;

    /** Consecutive months of falling wages before a tier's people give up. */
    public static final int DECLINE_MONTHS = 12;

    /* =====================================================================
       MIGRATION AIMS AT A HEALTHY SLACK (WG2, {next}, 2026-11-10)
       ---------------------------------------------------------------------
       Jerus, 2026-11-02, asked how to cut the 21% his cities sit at (the
       wages study's call C2): "Cut the excess, honest label (Recommended)".

       WHY. His eight oldest cities ran 17.7% to 21.8% out of work, and the
       cause was the target itself, not the wages. Senior care's pull
       multiplied the WHOLE target, the jobs' draw with it: at full coverage a
       city aimed at 1.125 x 1.30 = 1.46 workers a post from its jobs alone
       and got the homes' quarter on top. The playtest reproduced it - the same
       city with senior care held at its full pull went from 12% out of work to
       30%. A pull that is meant to say "this is a place to settle" was making
       a place where nobody could find work (docs/studies/spec-wages.md, 2.4).

       So the rule has three parts (3.4, parts 1 to 3):

         1. THE PULLS LIFT THE HOMES' DRAW ONLY. Senior care, cheap rents and
            safety change how many people the city's homes draw. The jobs'
            draw is cut by a dear or an unsafe city and never raised by
            anything: jobsPull() is the rent's and the crime's, capped at 1;
            homesPull() adds the senior care.
         2. ARRIVALS SLOW PAST A HEALTHY RATE, from BRAKE_FROM_MONTH. Full at
            or under HEALTHY_OUT_OF_WORK, none at or over
            ARRIVALS_STOP_OUT_OF_WORK, a straight line between
            (arrivalBrake(), arrivalBrakeNow()).
         3. THE JOBLESS PAST THE HEALTHY RATE LEAVE, from BRAKE_FROM_MONTH.
            SURPLUS_DEPARTURE_RATE a month of the excess over it (of the
            labour force) leaves, counted in people and whatever their
            wage, less those the pinned bands already sent. Until now only a
            pinned band's surplus left, so under a real minimum wage that pins
            nobody, nobody left for want of work.

       A fourth part was measured and LEFT OUT: that the posts the staffing
       gate refused should draw people as posts do. With parts 2 and 3 it kept
       unemployment at 9.9% and every seed was still 30% to 75% smaller at month
       480; the refused posts are few while there are spare workers to staff
       them, which is most months. TARGET_LABOUR_SLACK stays .125.

       THE GATE'S DRAW READS THE SAME RULE (the staffing-gate study, GW0-C
       C4a, 2026-11-09). drawFor() counts the workers an order's posts would
       bring within a year with the jobs' pull of this section and cuts them by
       the brake after the room, as the month's arrivals are cut; a gate that
       counted workers migration would no longer send would let a business
       order what the city will not staff.

       NOT IN THE CITY'S FIRST TWENTY YEARS (BRAKE_FROM_MONTH). As first
       written the brake and the drift acted from month 1, and the young city
       paid for it, measured on the ensemble's 16 AUTO2 cities against GW1's
       (medians): 0.36x GW1's people at month 120 and 0.29x at month 240,
       smaller in every seed through month 480, and 10.6% out of work in
       months 24 to 240 against GW1's 6.0%. A village of a few hundred swings
       from 0% to 48% out of work as each works opens (seed 0: 36%, 0%, 32%,
       48%, 0% in months 12 to 48), and a brake read off that stops arrivals
       in the very months the city grows in. The wages study named the
       fallback (a brake that starts later, or from 8% to 16%) and both were
       run: 8% to 16% did not help (0.31x at month 240, 10.2% out of work from
       month 600). Brake and drift from month 240 did: 0.76x at month 120,
       0.68x at month 240, 5.4% out of work young, and the grown city at 8.9%
       (months 240 to 600) and 8.6% (from 600) against GW1's 12.9% and 10.7%,
       the final city 1.00x. The gap left in the young city is part 1's:
       senior care no longer lifts the jobs' draw, which Jerus accepted
       ("smaller in its young decades"). The city's age is this Migration's
       months recorded (recordWages()'s count, saved with it).
       ===================================================================== */

    /** The share of the labour force out of work that migration aims at: arrivals slow past it and the jobless over it leave (the middle of big rich-country cities, Tokyo 2.4% to Madrid 9%). */
    public static final double HEALTHY_OUT_OF_WORK = .06;

    /** The out-of-work share past which nobody moves here for work: twice the healthy rate, where the People screen's verdict turns red. */
    public static final double ARRIVALS_STOP_OUT_OF_WORK = .12;

    /** The city's age in months (this Migration's months recorded) before which arrivals are not braked and the jobless are not sent away, because a young city's out-of-work share swings with every works that opens. */
    public static final int BRAKE_FROM_MONTH = 240;

    /**
     * What the pulls leave of the jobs' draw: the rent's and the crime's, never above 1.
     * Senior care is not here - it lifts the homes' draw only (homesPull()).
     */
    public static double jobsPull(double affordability, double crime) {
        return Math.min(1, affordability * crime);
    }

    /** What the pulls make of the homes' draw: senior care, the rent and the crime, multiplied. */
    public static double homesPull(double senior, double affordability, double crime) {
        return senior * affordability * crime;
    }

    /**
     * The share of the arrivals that still come, given the share of the labour force out of work:
     * 1 at and under HEALTHY_OUT_OF_WORK, 0 at and past ARRIVALS_STOP_OUT_OF_WORK, a straight line between. NaN reads as 1.
     */
    public static double arrivalBrake(double outOfWork) {
        if (Double.isNaN(outOfWork)) return 1;
        double f = (ARRIVALS_STOP_OUT_OF_WORK - outOfWork) / (ARRIVALS_STOP_OUT_OF_WORK - HEALTHY_OUT_OF_WORK);
        return Math.max(0, Math.min(1, f));
    }

    /** True once this Migration has recorded BRAKE_FROM_MONTH months: the city is old enough for the brake and the drift to act. */
    public boolean brakeApplies() {
        return monthsRecorded >= BRAKE_FROM_MONTH;
    }

    /** The share of the arrivals that still come now: arrivalBrake() of the out-of-work share once brakeApplies(), else 1. */
    public double arrivalBrakeNow(double outOfWork) {
        return brakeApplies() ? arrivalBrake(outOfWork) : 1;
    }

    /* ------------------------------ what it carries ------------------------------ */

    private static final int TIERS = PayTier.values().length;

    /**
     * A rolling year of each tier's wage bill, oldest at index 0.
     *
     * SAVED, and it has to be. A streak is a flow, and this codebase has been
     * caught four times now by the same thing: you cannot reconstruct a flow from
     * the state a month ended in. A reloaded city that forgot its history would
     * have every tier's streak reset to zero and could not shed a single person
     * for a year, which is exactly the kind of quiet difference between a saved
     * game and a played one that this project keeps hunting down.
     */
    private final double[][] history = new double[TIERS][DECLINE_MONTHS];
    private final int[] decliningStreak = new int[TIERS];
    private int monthsRecorded;

    /* Last month's working, purely so the screen can show it. */
    /** The skills of the people who moved in this month, by band. */
    private double[] lastArrivalMix = new double[WageBand.values().length];

    /**
     * Each band's chance of work at its own level, as last computed.
     *
     * Kept so it can be asserted and shown rather than only felt. It is the
     * term that tells a graduate there is nothing here for them - the wage
     * cannot say that on its own, because a wage on the floor still looks like
     * a wage.
     */
    private final double[] lastOpportunity = new double[WageBand.values().length];

    /**
     * ...and which of them already hold a professional licence.
     *
     * ALREADY COUNTED inside the university band of lastArrivalMix: a doctor
     * who moves here is one graduate, counted once, about whom a second thing
     * is true. Their PULL is their own (see composeArrivals) - a hospital
     * shortage brings doctors whether or not anything is drawing graduates -
     * but the head they arrive on is a university head, not an extra one.
     *
     * Without this a city with no medical school could never have a doctor at
     * all - not slowly, never - because migration brings a level and the
     * licence is not a level. That would have taken the whole "import while you
     * are small, train once you are big" arc out of the game on the day the
     * professional schools arrived.
     */
    private double[] lastArrivalLicences = new double[JobType.values().length];

    /**
     * ...and of the ones who left, which is NOT the same shape.
     *
     * People pushed out by a pinned wage leave from the band that is
     * oversupplied. If departures were spread across the workforce in
     * proportion, an unskilled glut would take graduates with it and never
     * actually clear - the push factor would remove people without removing the
     * surplus, which is the mechanism failing while appearing to work.
     */
    private double[] lastDepartureMix = new double[WageBand.values().length];

    private double lastTarget;
    private double lastArrivals;
    private double lastDepartures;
    private double lastCrowding = 1;
    private double lastDecliningShare;
    private double lastSeniorPull = 1;
    private double lastResidentsPerJob = residentsPerJob(0);

    /** The people the placement had room for, the month's bound on arrivals (0.7.17); NaN with no census. */
    private double lastRoom = Double.NaN;

    /** The share of the draw's arrivals the brake let through last month (WG2-R): 1 unbraked, 0 stopped. */
    private double lastBrake = 1;

    /*
     * THE BRIDGE AND THE LEAVERS, KEPT (0.7.27). The two halves of the draw
     * before its pulls - the jobs' and the homes', each at its weight, with
     * the posts and the homes' capacity they were struck from - and, of the
     * month's leavers, the ones the work pushed out: a trade dying for a year
     * and a band pinned at its floor with people to spare. Stored as
     * monthlyNet() strikes them, so the People page draws the arithmetic
     * rather than doing it again; nothing in the month reads them.
     */
    private double lastJobs;
    private double lastHomeCapacity;
    private double lastJobDraw;
    private double lastHomeDraw;
    private double lastWorkDepartures;

    /* ------------------------------- reading ------------------------------- */

    public double getLastTarget()         { return lastTarget; }
    /** Whether a month's draw has been read: before the town's first month getLastTarget() is no reading but its 0. */
    public boolean hasDrawn()             { return monthsRecorded > 0; }
    /** What senior care multiplied the homes' draw by (since WG2 the jobs' draw is not lifted by it). 1 when there is none. */
    public double getLastSeniorPull()     { return lastSeniorPull; }
    public double getLastArrivals()       { return lastArrivals; }
    /** What the People screen's migration word reads, so it agrees with getLastArrivals(): the share of the draw's arrivals the brake let through that month; 1 unbraked (a young city, or no people read), 0 stopped. */
    public double getLastBrake()          { return lastBrake; }
    public double[] getLastArrivalMix()   { return lastArrivalMix; }
    public double[] getLastOpportunity()  { return lastOpportunity; }
    public double[] getLastArrivalLicences() { return lastArrivalLicences; }
    public double[] getLastDepartureMix() { return lastDepartureMix; }
    public double getLastDepartures()     { return lastDepartures; }
    public double getLastCrowding()       { return lastCrowding; }
    /** People the placement had room for this month, which arrivals may not exceed; NaN when it was not asked. */
    public double getLastRoom()           { return lastRoom; }
    public double getLastDecliningShare() { return lastDecliningShare; }
    public double getLastResidentsPerJob() { return lastResidentsPerJob; }
    public double getLastNet()            { return lastArrivals - lastDepartures; }
    /** The posts the month's draw was struck on (0.7.27). */
    public double getLastJobs()           { return lastJobs; }
    /** ...and the people the city's homes comfortably hold. */
    public double getLastHomeCapacity()   { return lastHomeCapacity; }
    /** The jobs' half of the draw: the posts, times the residents each supports, at JOB_WEIGHT. */
    public double getLastJobDraw()        { return lastJobDraw; }
    /** ...and the homes', at HOME_WEIGHT. The jobs' half times getLastJobsPull(), the homes' times getLastHomesPull(), are getLastTarget(). */
    public double getLastHomeDraw()       { return lastHomeDraw; }
    /** The two halves together: the draw before the pulls (senior care, the rent and crime) multiply it. */
    public double getLastDrawBeforePulls() { return lastJobDraw + lastHomeDraw; }
    /** What the pulls left of the jobs' draw: the rent's and the crime's, never above 1, from the last pulls. */
    public double getLastJobsPull()       { return jobsPull(lastAffordabilityPull, lastCrimePull); }
    /** What the pulls made of the homes' draw: senior care, the rent and the crime, from the last pulls. */
    public double getLastHomesPull()      { return homesPull(lastSeniorPull, lastAffordabilityPull, lastCrimePull); }
    /** The leavers the work pushed out - a dying trade, a band pinned with people to spare; with the crime's and the broke, the month's departures. */
    public double getLastWorkDepartures() { return lastWorkDepartures; }

    public int getDecliningStreak(PayTier tier) {
        return decliningStreak[tier.ordinal()];
    }

    /** True once there is a full year of history to judge a streak against. */
    public boolean hasFullHistory() {
        return monthsRecorded >= DECLINE_MONTHS;
    }

    /**
     * True if this tier's people are entitled to leave.
     *
     * Two ways in, both Jerus's: a full year of consecutive decline, or a tier
     * that used to pay something and now pays nothing. The second is not
     * redundant - a plant that closes takes its tier to zero in one month, and
     * waiting a further year to notice would be absurd.
     */
    public boolean isDeclining(PayTier tier) {
        if (!hasFullHistory()) return false;
        int t = tier.ordinal();
        if (decliningStreak[t] >= DECLINE_MONTHS) return true;
        return newest(t) <= 0 && oldest(t) > 0;
    }

    private double newest(int t) { return history[t][DECLINE_MONTHS - 1]; }
    private double oldest(int t) { return history[t][0]; }

    /* =====================================================================
       A REFORM IS A CHANGE OF UNITS, AND THE STREAK IS TWELVE MONTHS LONG
       ---------------------------------------------------------------------
       history[][] is a year of each tier's wage bill in REAL terms, and real
       terms still means DOLLARS - deflated ones. So a currency reform has to
       divide it like any other money, and for a long time nothing did: Game's
       reform scaled twenty balances and eleven modules and never called this
       class at all.

       What that costs is not a rounding error. severity() is
       1 - newest/oldest, and after an unscaled reform newest is in new money
       while oldest is still in old, so EVERY qualifying tier reads as 99%
       destroyed. DenominationCheck caught it as 310 people leaving the
       reformed city in its first month against 100 leaving its twin - three
       times the exodus, from a button that was only supposed to relabel the
       axis.

       WHY IT HID FOR SO LONG, which is the more useful half. severity() is
       only ever asked of a tier that isDeclining(), and that needs a full
       twelve-month streak. On the old wage ladder no tier in this fixture ever
       reached twelve, so the ratio was never struck and the unscaled array was
       never read. Raising the ladder to real wages (2026-09-09) put UNSKILLED
       and SKILLED on a genuine thirteen-month decline, the gate opened, and a
       bug that had been sitting in the file since the reform was written
       showed up in a harness that had nothing to do with wages.

       The lesson worth keeping: a leak inside a branch is invisible until
       something opens the branch, and "the suite was green" only ever meant
       "green on the numbers we happened to be running".
       ===================================================================== */

    /**
     * Scales the wage history so a reformed city reads its own past correctly.
     *
     * Only the history moves. Streaks are counts of months, monthsRecorded is a
     * count of months, the mixes and the departure figures are PEOPLE, and the
     * rent burden is a ratio - none of them are money and none of them move.
     */
    public void redenominate(double scale) {
        if (!(scale > 0) || !Double.isFinite(scale)) return;
        for (int t = 0; t < TIERS; t++) {
            for (int m = 0; m < DECLINE_MONTHS; m++) history[t][m] *= scale;
        }
    }

    /* ------------------------------- recording ------------------------------- */

    /**
     * Files this month's wage bill per tier and updates every streak.
     *
     * Called once a month, before the migration is worked out, so the decision
     * sees the month it is deciding about.
     */
    public void recordWages(double[] wagePerTier) {
        recordWages(wagePerTier, 1);
    }

    /* =====================================================================
       IN REAL TERMS, OR EVERY DEFLATION IS AN EXODUS
       ---------------------------------------------------------------------
       Jerus's spec: "they only leave if the respective job tier cashflow is
       declining for 12 months straight or is zero." That sentence was written
       when this game had no price level, and with no price level it is
       unambiguous - a tier's cash wage bill falling IS that tier dying.

       It stopped being unambiguous the day prices could move, and the bill came
       due in Jerus's own save. His city at month 277: shops delivering 100% of
       what customers came for, nobody hungry, a housing SURPLUS, rent at 13% of
       take-home, and a migration target of 103,216 against a population of
       99,299 - a city that by every measure should have been growing. It was
       losing 760 people a month, and 96% of its payroll was filed as
       "declining".

       Nothing was declining. The city had mild deflation - the price index at
       0.885, falling about 1.2% a year - and wages are indexed to the cost of
       living, so every tier's CASH bill fell a little every month while the
       purchasing power behind it did not move at all. Twelve of those in a row
       opens the gate, and the gate does not know the difference.

       Which cuts both ways and the other way is worse: under inflation the same
       test would have hidden a genuine collapse, because a tier losing a third
       of its real pay can still post a rising cash bill.

       So the history is kept in REAL terms - this month's bill at this month's
       prices - and "declining" means declining in what it buys. That is what
       the spec meant in a world where it could only mean one thing.

       Same shape as MATERIAL_MONTHS, MAX_SETTABLE, MIN_RATE and MIN_TRADE
       before it: a quantity in one unit tested against a rule that assumed
       another. This one had a price level added underneath it two phases after
       it was written.
       ===================================================================== */

    /**
     * @param priceLevel what a basket costs against the base year; 1 in a city
     *                   whose index has not based yet, which is also what every
     *                   fixture that calls the one-argument form gets
     */
    public void recordWages(double[] wagePerTier, double priceLevel) {
        if (wagePerTier == null || wagePerTier.length != TIERS) {
            return;   // refused whole, per the standing rule on state arrays
        }

        double prices = priceLevel > 0 ? priceLevel : 1;

        for (int t = 0; t < TIERS; t++) {
            double previous = newest(t);

            System.arraycopy(history[t], 1, history[t], 0, DECLINE_MONTHS - 1);
            history[t][DECLINE_MONTHS - 1] = wagePerTier[t] / prices;

            // A streak needs something to have declined FROM, so month one of a
            // tier's existence is not a decline - it is an arrival.
            if (monthsRecorded > 0 && history[t][DECLINE_MONTHS - 1] < previous) {
                decliningStreak[t]++;
            } else {
                decliningStreak[t] = 0;
            }
        }
        monthsRecorded++;
    }

    /**
     * How much of the city's payroll sits in tiers whose people may leave.
     *
     * Weighted by what each tier was worth a YEAR AGO rather than today, and
     * that is the load-bearing detail. FamilyModel reassigns households to tiers
     * every month from the current job mix, so the month a tier's jobs vanish its
     * households vanish with them - weighting by today's payroll would give a
     * collapsed tier a weight of zero and let a city lose its entire steel
     * industry without losing a single resident. The people who leave are the
     * people who were there before it collapsed, so the weight is what the tier
     * was worth before it collapsed.
     */
    public double decliningShare() {
        if (!hasFullHistory()) return 0;

        double thenTotal = 0;
        for (int t = 0; t < TIERS; t++) thenTotal += oldest(t);
        if (thenTotal <= 0) return 0;

        double share = 0;
        for (PayTier tier : PayTier.values()) {
            if (isDeclining(tier)) share += oldest(tier.ordinal()) / thenTotal;
        }
        return Math.min(1, Math.max(0, share));
    }

    /**
     * How far a tier has fallen over the year, 0 to 1.
     *
     * The gate says WHETHER a trade is dying; this says HOW BADLY, and both are
     * needed. A tier that has slipped 3% across twelve months and one that has
     * shut its doors both pass the gate, and treating them the same would empty a
     * city over a rounding error.
     */
    public double severity(PayTier tier) {
        if (!isDeclining(tier)) return 0;
        int t = tier.ordinal();
        double then = oldest(t);
        if (then <= 0) return 0;
        return Math.max(0, Math.min(1, 1 - newest(t) / then));
    }

    /**
     * The share of the city's payroll that has actually been destroyed, as
     * opposed to merely sitting in a tier that qualifies.
     *
     * This is what departures are charged against: each tier's weight a year ago
     * times how much of it has gone. A city where one small trade has slipped
     * loses almost nobody; a city whose main employer has closed loses people
     * steadily.
     */
    public double decliningPressure() {
        if (!hasFullHistory()) return 0;

        double thenTotal = 0;
        for (int t = 0; t < TIERS; t++) thenTotal += oldest(t);
        if (thenTotal <= 0) return 0;

        double pressure = 0;
        for (PayTier tier : PayTier.values()) {
            pressure += oldest(tier.ordinal()) / thenTotal * severity(tier);
        }
        return Math.min(1, Math.max(0, pressure));
    }

    /* ------------------------------- deciding ------------------------------- */

    /**
     * How crowded the city is, as a multiplier on arrivals: 1 is room to spare,
     * 0 is physically full.
     *
     * The zero point is asked of FamilyModel, not chosen here. It is the fewest
     * homes the current households could crowd into once every single adult has
     * taken a flatshare and every doubling the squeeze allows has happened -
     * below that line somebody would have nowhere to go, and nobody is homeless
     * in this model. So arrivals reach zero at exactly the same point the
     * crowding valves run out, and PopulationCheck asserts they agree.
     *
     * Between one-home-each and that floor it falls off linearly. There is no
     * defence of linear beyond its being the shape that makes the endpoints mean
     * what they say; the endpoints are the part that matters.
     *
     * THE DOORS THE HOUSEHOLDS ACTUALLY HAVE, NOT THE DOORS THE CITY HAS
     * (0.7.17; Jerus: "doubled-up households count as crowding"). The ramp
     * read the city's door count against its households, which says nothing
     * once doors have sizes: Jerus's year-149 city had homes enough by the
     * count, read 0.63, and had 143,443 households living in somebody else's
     * home because the doors were the wrong size. So the ramp reads the
     * households that have a door of their own - the placement's figure,
     * asked of the match run against the doors standing today
     * (FamilyModel.roomLeft()), or, with no census to match, last month's
     * placement less whoever it doubled up or left with nowhere - capped at
     * the doors there are. Every household doubled up is a door the ramp no
     * longer counts, so it falls as they double up and not only as the door
     * count falls behind the household count. Both ends mean what they did:
     * 1 with every household behind a door of its own, 0 at the floor. And
     * one-home-each is every household that wants a door
     * (FamilyModel.householdsSeekingDoors()) - the out of work and the
     * students too, as the floor already counted them - where it was the
     * family matrix alone.
     */
    public double crowdingFactor(long homes, FamilyModel families) {
        return crowdingFactor(homes, families, null);
    }

    /**
     * The same, read against the room the placement has left (the Game's
     * path), or against last month's placement when that is null.
     */
    public double crowdingFactor(long homes, FamilyModel families, FamilyModel.Room room) {
        double comfortable = families.householdsSeekingDoors();
        if (comfortable <= 0) return 1;               // nobody here yet

        /*
         * ASKED OF THE PLACEMENT, NOT RE-DERIVED FROM IT.
         *
         * Everything below is arithmetic on household counts, and it was exact
         * for as long as one door was as good as another. Since homes got
         * SIZES it cannot be: whether a given set of households fits a given
         * set of doors is a packing question, and no formula over totals
         * answers it. A city with a studio for every household is at
         * one-home-each by the count below and returns 1 - room to spare -
         * while every family in it has nowhere to go.
         *
         * The floor term handles the APPROACH, damping arrivals as the doors
         * that can help run short. The wall handled the rest: FamilyModel had
         * already run house() and the squeeze and knew the answer as a fact
         * rather than an estimate - if anybody was left with nowhere after
         * both valves, the city was full, whatever the totals said.
         *
         * THE WALL IS GONE (0.7.17). It returned 0 whenever last month's
         * placement had left anybody with nowhere, and jumped straight back
         * to the ramp the month it had not: in Jerus's city a month of
         * 25-32 thousand arrivals and then nothing, every nine to twenty-three
         * months. The packing question the wall answered is now asked twice
         * and answered with figures: here, by the households that have a door
         * of their own, and in monthlyNet(), by the room the placement has
         * left, which arrivals may not exceed.
         */
        double withADoor = room != null ? room.withADoor
                : Math.max(0, comfortable - families.getDoubledUpHouseholds() - families.getStillUnplaced());
        double occupied = Math.min(homes, withADoor);

        double floor = families.minimumHomesTolerable();
        if (occupied >= comfortable) return 1;
        if (occupied <= floor) return 0;

        return (occupied - floor) / (comfortable - floor);
    }

    /**
     * The door census this month's migration is asked against (0.7.17): the
     * homes standing, by size. Set by Game before monthlyNet() and consumed
     * by it, like the other pushes and pulls - a month that forgot to set it
     * reads last month's placement rather than last month's doors.
     */
    private long[] doors;

    public void setDoors(long[] homesBySize) {
        this.doors = homesBySize == null ? null : homesBySize.clone();
    }

    /**
     * The month's net migration: positive is people arriving.
     *
     * @param population       who lives here now
     * @param totalJobs        posts the city's buildings offer
     * @param householdCapacity people its residential buildings comfortably hold
     * @param homes            front doors, which is a different number
     * @param families         the household mix, for the crowding floor
     */
    public double monthlyNet(long population, long totalJobs, long householdCapacity,
                             long homes, FamilyModel families, double adultShare) {
        return monthlyNet(population, totalJobs, householdCapacity, homes,
                families, adultShare, 0);
    }

    /**
     * The same, with the draw good senior care adds.
     *
     * @param seniorCoverage places in senior care against the seniors who need
     *                       them; 0 in a city that has built none, which is
     *                       exactly how every city behaved before this existed
     */
    public double monthlyNet(long population, long totalJobs, long householdCapacity,
                             long homes, FamilyModel families, double adultShare,
                             double seniorCoverage) {

        lastResidentsPerJob = residentsPerJob(adultShare);
        double jobTarget  = totalJobs * lastResidentsPerJob;
        double homeTarget = householdCapacity;
        lastJobs = totalJobs;
        lastHomeCapacity = householdCapacity;
        lastJobDraw = JOB_WEIGHT * jobTarget;
        lastHomeDraw = HOME_WEIGHT * homeTarget;

        lastSeniorPull = seniorCarePull(seniorCoverage);
        lastAffordabilityPull = affordabilityPull(rentBurden);
        lastCrimePull = crimePull(crimeVsCanada);
        // WG2: the pulls lift the homes' draw only; the jobs' draw is cut by a dear or unsafe city, never raised (see the banner above).
        lastTarget = JOB_WEIGHT * jobTarget * jobsPull(lastAffordabilityPull, lastCrimePull)
                + HOME_WEIGHT * homeTarget * homesPull(lastSeniorPull, lastAffordabilityPull, lastCrimePull);
        lastArrivals = 0;
        lastBrake = 1;   // the 10-argument overload sets it where it brakes
        lastDepartures = 0;
        lastCrimeDepartures = 0;
        lastWorkDepartures = 0;
        lastCrowding = 1;
        lastDecliningShare = 0;

        double gap = lastTarget - population;
        FamilyModel.Room room = families == null ? null : families.roomLeft(doors);
        doors = null;
        lastCrowding = crowdingFactor(homes, families, room);

        /*
         * GROSS FLOWS, NOT NET. The two directions are computed independently
         * and netted at the end, and that is a deliberate correction rather than
         * how it was first written.
         *
         * The first version made departures the NEGATIVE BRANCH of arrivals -
         * people could only leave a city that was already oversized. Measured
         * over four thousand months: 53,528 people moved in and NOBODY EVER
         * LEFT. The decline gate opened fifteen times and never once mattered,
         * because a growing city never satisfied the other half of the
         * condition. An entire mechanic existed only in the harness.
         *
         * Both things happen at once in a real city, and they have to here: a
         * town whose steelworks has closed loses steelworkers even while its
         * shops are hiring. The cost is that a city can now bleed people while
         * its headline number still rises, which is exactly what a place hollowing
         * out looks like from the inside.
         */
        lastArrivals = gap > 0 ? gap * ARRIVAL_RATE * lastCrowding : 0;

        /*
         * AND NEVER MORE THAN THE PLACEMENT CAN TAKE (0.7.17). The room is the
         * placement's own (FamilyModel.roomLeft()): the free doors by size and
         * what the doubling valve still has, in households of the arrivals'
         * mix - so many with a child, who a studio refuses - and in people at
         * the arrivals' own people to a household. This is what answers the
         * packing question the wall was built for: sized doors make "is there
         * room" a question no total can answer, so it is asked of the match,
         * and the month's arrivals are capped at its answer rather than
         * stopped because last month's was not zero.
         */
        lastRoom = room == null ? Double.NaN : room.people();
        if (room != null) lastArrivals = Math.min(lastArrivals, Math.max(0, lastRoom));

        /*
         * And the push. A city with more people than jobs is NOT by itself a
         * reason for anybody to leave - that is unemployment, not an exodus.
         * Somebody only goes when the tier they earn in has been shrinking for a
         * full year or has stopped paying at all, and then in proportion to how
         * much of it has actually gone.
         */
        lastDecliningShare = decliningShare();
        lastDepartures = population * decliningPressure() * DEPARTURE_RATE;

        // Never evacuate. A month that would remove more people than live here
        // is arithmetic going wrong, not a city emptying.
        lastDepartures = Math.min(lastDepartures, population);
        lastWorkDepartures = lastDepartures;

        return lastArrivals - lastDepartures;
    }

    /**
     * Households the balance sheet discharged this month, whose people are
     * leaving because they are broke.
     *
     * Set by Game before the month's migration is struck, and consumed by it -
     * a push that has nothing to do with wages or with the labour market, so it
     * is carried in rather than derived here. Cleared on use, because it is a
     * FLOW: a month that forgot to set it must not re-spend last month's.
     */
    private double bankruptcyPush;

    public void setBankruptcyDepartures(double people) {
        this.bankruptcyPush = Math.max(0, people);
    }

    public double getLastBankruptcyDepartures() { return lastBankruptcyPush; }

    private double lastBankruptcyPush;

    /**
     * The same month, with a labour market behind it.
     *
     * Two things the volume-only version cannot do: give the arrivals a skill
     * mix, and let a city that cannot employ its people lose them.
     *
     * @param market the wages, for the premium that draws people
     * @param people the workforce, for the surplus that pushes them out
     */
    public double monthlyNet(long population, long totalJobs, long householdCapacity,
                             long homes, FamilyModel families, double adultShare,
                             double seniorCoverage,
                             LabourMarket market, PopulationManager people) {

        double net = monthlyNet(population, totalJobs, householdCapacity, homes,
                families, adultShare, seniorCoverage);

        /*
         * THE BRAKE (WG2). Arrivals slow as the city's own out-of-work share
         * passes HEALTHY_OUT_OF_WORK and stop at ARRIVALS_STOP_OUT_OF_WORK:
         * people come for the chance of a job. Before composeArrivals(), which
         * splits lastArrivals by band, so the mix is of the braked arrivals.
         * The forms with no people are not braked, nor is a city younger
         * than BRAKE_FROM_MONTH months (arrivalBrakeNow()).
         */
        if (people != null) {
            double f = arrivalBrakeNow(people.getUnemploymentRate());
            net -= lastArrivals * (1 - f);
            lastArrivals *= f;
            lastBrake = f;
        }

        composeArrivals(market, people);

        if (market == null || people == null) return net;

        /*
         * THE PUSH. Counted band by band rather than city-wide, because "there
         * are more people than jobs" is not a reason to leave - that is
         * unemployment, and the existing decline term already covers a trade
         * actually dying. What makes somebody go is that their OWN line of work
         * is oversupplied and has stopped paying any better for it.
         */
        java.util.Arrays.fill(lastDepartureMix, 0);

        double pushed = 0;
        for (WageBand band : WageBand.values()) {
            if (!market.isPinned(band)) continue;

            /*
             * WEIGHTED BY MOBILITY, and that is the difference between a model
             * and a caricature. A graduate with no graduate work does not sit
             * in the city being unemployed at the same rate a labourer does -
             * their market is the whole country, so they go, at roughly twice
             * the rate. See WageBand.mobility() for the measurement.
             */
            double leaving = people.surplusInBand(band)
                    * SURPLUS_DEPARTURE_RATE * band.mobility();
            lastDepartureMix[band.ordinal()] += leaving;
            pushed += leaving;
        }

        /*
         * AND THE JOBLESS PAST THE HEALTHY RATE (WG2). SURPLUS_DEPARTURE_RATE
         * of the excess over HEALTHY_OUT_OF_WORK of the labour force leaves a
         * month, whatever their wage - so no mobility weight, and none of the
         * pinned band's wait for a floor - less those the pinned bands just
         * sent. The excess is in labour-force adults but what leaves is
         * counted in PEOPLE: cohorts.migrate() takes them out of every age
         * band, so the jobless excess falls by about that rate times the adult
         * share of those who go (applySkilledFlows() takes the adults'
         * share of the mix).
         * The labour force, not the workforce: getUnemploymentRate() is the
         * unemployed over the labour force, and the students are not looking.
         * They go from the bands that have a surplus, on each band's share of
         * it, so the graduates and the labourers who are out of work are the
         * ones who leave; with no band in surplus, on the population's share.
         * Not in a city younger than BRAKE_FROM_MONTH months: brakeApplies().
         */
        double over = Math.max(0, people.getUnemployed() - HEALTHY_OUT_OF_WORK * people.getLabourForce());
        double more = Math.max(0, over * SURPLUS_DEPARTURE_RATE - pushed);
        if (brakeApplies() && more > 0) {
            double[] surplus = new double[lastDepartureMix.length];
            double surplusTotal = 0;
            for (WageBand band : WageBand.values()) {
                surplus[band.ordinal()] = people.surplusInBand(band);
                surplusTotal += surplus[band.ordinal()];
            }
            double[] spread = surplusTotal > 0 ? surplus : people.getBandShare();
            double spreadTotal = 0;
            for (double s : spread) spreadTotal += s;
            for (WageBand band : WageBand.values()) {
                lastDepartureMix[band.ordinal()] += spreadTotal > 0 ? more * spread[band.ordinal()] / spreadTotal : 0;
            }
            pushed += more;
        }
        double surplusPushed = pushed;

        /*
         * The decline-driven departures are not about any one band, so the
         * TOTAL stays exactly as it was - that number is tuned, and this is not
         * the place to change how many people leave a dying trade. What changes
         * is WHICH of them go: weighted by mobility as well as by headcount, so
         * the graduates are over-represented among the leavers exactly as they
         * are in life.
         */
        double[] share = people.getBandShare();
        double weighted = 0;
        for (WageBand band : WageBand.values()) {
            weighted += share[band.ordinal()] * band.mobility();
        }
        for (WageBand band : WageBand.values()) {
            double slice = weighted > 0
                    ? share[band.ordinal()] * band.mobility() / weighted
                    : share[band.ordinal()];
            lastDepartureMix[band.ordinal()] += lastDepartures * slice;
        }

        /*
         * AND THE ONES WHO WENT BROKE.
         *
         * Spread on the population's own band share and NOT weighted by
         * mobility, unlike every other leaver here. The mobility weighting says
         * a graduate with no graduate work goes looking elsewhere because their
         * market is national; a family that has just been discharged is not
         * choosing between markets, it is leaving because it cannot pay the
         * rent. Weighting it would have made bankruptcy a graduate phenomenon,
         * which is the opposite of what it is.
         */
        lastBankruptcyPush = Math.min(bankruptcyPush, Math.max(0, population - lastDepartures));
        bankruptcyPush = 0;
        if (lastBankruptcyPush > 0) {
            for (WageBand band : WageBand.values()) {
                lastDepartureMix[band.ordinal()] += lastBankruptcyPush * share[band.ordinal()];
            }
        }
        pushed += lastBankruptcyPush;

        /*
         * AND THE ONES CRIME DROVE OUT. On the population's band share, like the
         * broke: nobody is choosing a better market, they are leaving a city
         * that frightens them.
         */
        double crimeExcess = Math.max(0, crimeVsCanada - 1);
        lastCrimeDepartures = Math.min(population * CRIME_DEPARTURE_RATE * crimeExcess,
                Math.max(0, population - lastDepartures - pushed));
        if (lastCrimeDepartures > 0) {
            for (WageBand band : WageBand.values()) {
                lastDepartureMix[band.ordinal()] += lastCrimeDepartures * share[band.ordinal()];
            }
        }
        pushed += lastCrimeDepartures;

        double before = lastDepartures;
        lastDepartures = Math.min(lastDepartures + pushed, population);

        // Scaled back together if the evacuation guard bit, so the mix always
        // sums to the number of people who actually left.
        double asked = before + pushed;
        if (asked > lastDepartures && asked > 0) {
            double keep = lastDepartures / asked;
            for (int b = 0; b < lastDepartureMix.length; b++) lastDepartureMix[b] *= keep;
        }
        // The ones the work pushed out (0.7.27): the dying trades and the
        // pinned bands, scaled with the rest when the guard bit.
        lastWorkDepartures = (before + surplusPushed)
                * (asked > lastDepartures && asked > 0 ? lastDepartures / asked : 1);
        return lastArrivals - lastDepartures;
    }

    /**
     * A band's chance of work at its own level, as a multiplier on its pull.
     *
     * @param open  posts its members can actually be put into
     * @param queue everybody competing for them - the band's own workers PLUS
     *              everyone above who came down, which is the whole point
     */
    public static double opportunity(double open, double queue) {
        double chance = queue > 0 ? Math.min(1, open / queue) : 1;
        return OPPORTUNITY_FLOOR + (1 - OPPORTUNITY_FLOOR) * chance;
    }

    /** Bands a harness has closed to arrivals, by ordinal; see holdArrivals(). Never saved. */
    private final boolean[] closed = new boolean[WageBand.values().length];

    /**
     * Harnesses only: nobody of this band arrives for the rest of the run,
     * whatever it is paid - the way BusinessInvestment.holdSector() holds a
     * sector out of the investment loop. A fixture that must measure what a
     * city makes of its own people with the city's imports of them out of
     * the way (EducationCheck, the unskilled band as a report card on the
     * schools), or that needs a band nobody can come for (InvestCheck, the
     * staffing test's band with no way in). The game never calls it.
     */
    public void holdArrivals(WageBand band) {
        if (band != null) closed[band.ordinal()] = true;
    }

    /**
     * Whether any migrant can come for this band at all (0.7.18): it has an
     * arrival ceiling above zero and no harness has closed it. Every band
     * has one since NONE's became the world's share of migrants with no
     * diploma, so in play this is always true; it is the third leg of the
     * staffing test's "nobody can fill" (Sector.Staffing.passes()).
     */
    public boolean admits(WageBand band) {
        return band != null && band.arrivalCeiling() > 0 && !closed[band.ordinal()];
    }

    /**
     * The year's skill mix this month's arrivals are drawn from (R0d slice 2), or null: null in every city but one founded the 1900 way, whose
     * Game sets it each month from ArrivalMix.at(), and so null is the model composeArrivals() has always run. Never saved: Game pushes it
     * before every month, like the doors and the rent burden, so a loaded city has it by the time anybody arrives.
     */
    private ArrivalMix.Point yearMix;

    /** Game, each month of a city founded the 1900 way: the mix of skills the month's arrivals are drawn from (ArrivalMix.at()); null for any other city. */
    public void setYearMix(ArrivalMix.Point mix) { this.yearMix = mix; }

    /** The year's skill mix set for this month, or null where the arrivals are drawn from today's ceilings alone. */
    public ArrivalMix.Point getYearMix() { return yearMix; }

    /**
     * Splits this month's arrivals across the skill bands.
     *
     * The world's own mix, weighted by what the city is paying over the going
     * rate. Note it is the PREMIUM and not the wage: a city paying a doctor
     * eight thousand is not thereby attractive to doctors, because eight
     * thousand is simply what doctors cost. Only paying MORE than that moves
     * anybody, which is what makes the number the player can see - the premium
     * on the People screen - the one that actually does something.
     *
     * In a city founded the 1900 way (yearMix, ArrivalMix) the ceilings and the unconditional no-diploma arrivals are the year's rather than
     * WageBand's; how many arrive is the same budget either way.
     */
    private void composeArrivals(LabourMarket market, PopulationManager people) {
        double[] weight = new double[WageBand.values().length];
        double[] licenceWeight = new double[lastArrivalLicences.length];
        double total = 0;

        // Staffable, not raw: an empty doctor post is not an opportunity for a
        // graduate who has no licence, and treating it as one made a hospital
        // shortage pull ordinary graduates.
        double[] posts = people == null ? null : people.staffablePostsByBand();
        // SUPPLY, not the band's own workers. The people you are competing
        // with for a diploma job are every diploma-holder in town PLUS every
        // graduate who could not find graduate work and came down for it -
        // which is the whole cascade, and it is the difference between a
        // market that looks open and one that is full. See below.
        double[] here  = people == null ? null : people.supplyByBand();

        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();

            /*
             * The chance of working at your own level if you come. A band with
             * three times as many people as posts is one you arrive in to
             * labour, whatever your degree says - and that is a reason not to
             * come, which the wage on its own never expressed.
             *
             * COUNTED AGAINST THE WHOLE QUEUE, cascade included (Jerus, 2026-09-07:
             * "demand isn't just those who don't have a diploma but also those
             * left over from above"). It read the band's OWN workers before,
             * which is the one number that cannot see the competition: a city
             * whose colleges have flooded the diploma jobs with graduates
             * showed an incoming diploma-holder a wide-open market, because
             * the people already taking those jobs were filed one band up.
             *
             * The wage already knew - LabourMarket prices tightness against
             * supplyByBand() - so the price said full and the opportunity said
             * empty, out of the same city, in the same month. One of them was
             * reading the wrong array.
             */
            double opportunity = opportunity(
                    posts == null ? 0 : posts[b],
                    here  == null ? 0 : here[b]);
            lastOpportunity[b] = opportunity;

            /*
             * THE DIPLOMA BAND IS THE BASE AND IS NOT COMPETED FOR.
             *
             * Its pull is 1 whatever the city pays, because a high school
             * diploma is simply what an ordinary person has - there is no
             * shortage of them anywhere to bid for. Every band above it starts
             * at ZERO and is bought: reach() is 0 at the going rate, so a city
             * paying the market rate for graduates receives none, which is the
             * entire point of the rewrite. Below it the same holds since
             * 0.7.18 (Jerus: "allow arrivals without a diploma when the
             * unskilled wage is high"): NONE is bought exactly as the graduate
             * bands are, on its premium and its chance of work, up to the
             * world's share of migrants with no diploma. See
             * WageBand.arrivalCeiling().
             */
            double pull = band == WageBand.DIPLOMA
                    ? 1
                    : reach(market == null ? 1 : market.bandPremium(band));

            if (yearMix == null) {
                weight[b] = admits(band) ? band.arrivalCeiling() * pull * opportunity : 0;
            } else {
                /*
                 * A CITY FOUNDED THE 1900 WAY (R0d slice 2; ArrivalMix): the ordinary arrival may hold no diploma. The year's mix
                 * gives the no-diploma arrivals who come at the going rate (ordinary(), unconditional, per diploma arrival) and the
                 * graduate bands' ceilings; the bought part of every band is the ceiling times the pull, as above, and the NONE band's
                 * sits on top of its ordinary arrivals. The diploma band is still its 1 and the opportunity is still the band's own.
                 * Only the weight differs; the opportunity, the pull, the professions' pull and the one budget below are shared.
                 */
                weight[b] = admits(band) ? (yearMix.ordinary(band) + yearMix.ceiling(band) * pull) * opportunity : 0;
            }
            total += weight[b];
        }

        /*
         * AND THE PROFESSIONS, EACH PULLING ON ITS OWN.
         *
         * Jerus's call, and it is the right one. A licensed profession used to
         * be a SUBSET carved out of whatever graduates happened to arrive - so
         * a city drowning in graduates drew no doctors however empty its
         * hospitals were, because the graduate band was in glut and nothing was
         * pulling graduates at all. Two different shortages were reading off
         * one number.
         *
         * Now a doctor is his own stream, priced on doctors
         * (LabourMarket.licencePremium: what the profession is paid over its
         * OWN band) and ADDED to the university band rather than taken out of
         * it - because a doctor is still a graduate, counted once, about whom a
         * second thing is true.
         *
         * The world's scarcity survives the change: the ceiling is the
         * university band's own, times the share of graduates anywhere who hold
         * that licence. So all four professions at maximum desperation together
         * are about a twentieth of a month's arrivals, and a hospital city
         * still has to build the school.
         */
        java.util.Arrays.fill(lastArrivalLicences, 0);
        for (EducationType type : EducationType.values()) {
            if (!type.isProfessional()) continue;
            JobType job = type.licenses();
            if (job == null) continue;

            double pull = admits(WageBand.UNIVERSITY) ? reach(market == null ? 1 : market.licencePremium(job)) : 0;
            // The university figure is the year's where the city has one (R0d slice 2): the licence shares are today's in every year.
            double w = yearMix == null
                    ? WageBand.UNIVERSITY.arrivalCeiling() * type.worldLicenceShare() * pull
                    : yearMix.university() * type.worldLicenceShare() * pull;

            licenceWeight[job.ordinal()] = w;
            total += w;
        }

        /*
         * One budget, shared. Everybody who moved in is placed exactly once, so
         * a city bidding for four professions at once is not thereby a bigger
         * city - it simply gets a different mix of the same arrivals.
         */
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            lastArrivalMix[b] = total > 0 ? lastArrivals * weight[b] / total : 0;
        }
        int uni = WageBand.UNIVERSITY.ordinal();
        for (int i = 0; i < licenceWeight.length; i++) {
            if (licenceWeight[i] <= 0) continue;
            double arriving = total > 0 ? lastArrivals * licenceWeight[i] / total : 0;
            lastArrivalLicences[i] = arriving;
            lastArrivalMix[uni] += arriving;
        }
    }

    /**
     * The workers per wage band migration would bring for an order's posts within {@code window} months of its opening, for the staffing
     * gate (Sector.staffing(), GW1).
     *
     * WHAT IT COUNTS: only the part of migration's gap that the order itself makes positive, and no more than the doors have room for.
     * The posts raise the target by {@code delta} = JOB_WEIGHT x posts x last month's residents a job x jobsPull() (the pulls on
     * the jobs' draw: rent and crime, never above 1, never senior care), as monthlyNet() builds lastTarget. monthlyNet() brings people only while the target stands above
     * the population, so the gap now is {@code gapNow} = lastTarget - population, and the order's part of it is
     * max(0, gapNow + delta) - max(0, gapNow): nothing where the population stands above the target even with the order, all of the
     * delta where the gap was already positive, and what rises above zero where the delta takes the gap from negative to positive. A
     * gap closes at ARRIVAL_RATE x last month's crowding a month, so {@code window} months close 1 - (1 - that)^window of it. The people
     * so drawn are cut to the room monthlyNet() puts on arrivals (lastRoom less lastArrivals: the doors last month left free after its
     * own arrivals) when the city has a census to place them against (lastRoom is NaN with none). The city's workers per resident
     * (getWorkforceForSave() / getPopulation()) turn people into workers. They split by band as composeArrivals() splits a month's
     * arrivals, with the order's posts added to each band's open posts, and the licences to the university band. Every figure it reads
     * is last month's and saved (LAST_SCALARS, lastRoom with them), so a loaded city's draw is its twin's.
     *
     * THE PULL RULE AND THE BRAKE (WG2). The jobs' pull is jobsPull(), as lastTarget has it since WG2: senior care lifts the homes' draw only, so it no
     * longer raises the workers an order's posts would draw. And the people drawn are cut by arrivalBrakeNow() of the city's out-of-work share, after the
     * room, as monthlyNet() cuts the month's arrivals: whole at or under HEALTHY_OUT_OF_WORK, nothing at or past ARRIVALS_STOP_OUT_OF_WORK, a straight
     * line between, and whole whatever the share before BRAKE_FROM_MONTH, so the gate's draw is unbraked in a young city as its arrivals are. A city migration would stop sending people to is not counted as sending them to an order (spec-staffing-gate, C4a).
     *
     * WHY, what it counted before: JOB_WEIGHT x posts x residents a job x the pulls x the closing share, whatever the gap and the room.
     * That overstated the draw wherever migration would not bring the people: it counted when lastTarget stood at or below the
     * population, where monthlyNet() brings nobody (YearBookCheck's city had 7,738 posts against a labour force of 6,326 at month 60,
     * and every order's whole addition was still counted), and it ignored the room that monthlyNet() caps arrivals at.
     *
     * NO BAND PREMIUM IS READ, and WHY. composeArrivals() pulls every band but the diploma band by reach(market.bandPremium(band)), and
     * the band premium is priced on the posts the gate REFUSED (Game.repriceLabour(), WantedPosts.pricedOn, LD1). Read here, a refused
     * order's own posts would raise the wage that draws the workers that let it pass: a loop, and it breaks repriceLabour()'s own word
     * that the gate's test "still read only the posts that exist". So the gate counts the draw at the going wage: a band's pull here is
     * 1 for the diploma band and 0 for every other (the 1900 mix's ordinary() arrivals, who come at the going rate, stay). The licences'
     * weights on the university band are as composeArrivals() has them, since WantedPosts does not price licences.
     *
     * {@code mix} is the year's, passed in and not read from yearMix: Game pushes yearMix only at the month's migration step, which runs
     * after the planners, and never saves it, so a loaded 1900 city's first planners would read null and its gate would part from its
     * twin's. Null is the default founding's model, as in composeArrivals(). It is a pure read: no field of Migration is written.
     *
     * @param wanted the order's posts per band
     * @param market the labour market, read for the professions' licence premiums only (null reads the going rate)
     * @param mix    the year's arrival mix, or null in a city founded the default way
     * @return the workers drawn per band, all zeros where nothing is drawn (no people, window or posts, an empty city, a population at
     *         or above the target with the order's delta, or no room)
     */
    public double[] drawFor(double[] wanted, LabourMarket market, PopulationManager people, int window, ArrivalMix.Point mix) {
        int n = WageBand.values().length;
        double[] out = new double[n];
        if (people == null || window <= 0 || wanted == null) return out;
        double posts = 0;
        for (double w : wanted) posts += Math.max(0, w);
        double workers = workersDrawn(posts, people, window);
        if (!(workers > 0)) return out;

        double[] postsNow = people.staffablePostsByBand();
        double[] here = people.supplyByBand();
        double[] weight = new double[n];
        double total = 0;
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            double open = (postsNow == null ? 0 : postsNow[b]) + (b < wanted.length ? Math.max(0, wanted[b]) : 0);
            double opportunity = opportunity(open, here == null ? 0 : here[b]);
            double pull = band == WageBand.DIPLOMA ? 1 : 0;   // no band premium: the gate counts the draw at the going wage
            weight[b] = !admits(band) ? 0 : mix == null
                    ? band.arrivalCeiling() * pull * opportunity
                    : (mix.ordinary(band) + mix.ceiling(band) * pull) * opportunity;
            total += weight[b];
        }
        int uni = WageBand.UNIVERSITY.ordinal();
        for (EducationType type : EducationType.values()) {
            if (!type.isProfessional()) continue;
            JobType job = type.licenses();
            if (job == null) continue;
            double pull = admits(WageBand.UNIVERSITY) ? reach(market == null ? 1 : market.licencePremium(job)) : 0;
            double w = (mix == null ? WageBand.UNIVERSITY.arrivalCeiling() : mix.university())
                    * type.worldLicenceShare() * pull;
            weight[uni] += w;
            total += w;
        }
        for (int b = 0; b < n; b++) out[b] = total > 0 ? workers * weight[b] / total : 0;
        return out;
    }

    /** Before sharing arrivals across the bands, the draw increases with posts up to the room. */
    double workersDrawn(double posts, PopulationManager people, int window) {
        long pop = people.getPopulation();
        if (posts <= 0 || pop <= 0) return 0;
        double jobPull = jobsPull(lastAffordabilityPull, lastCrimePull);
        double delta = JOB_WEIGHT * posts * lastResidentsPerJob * jobPull;
        double gapNow = lastTarget - pop;
        double orderGap = Math.max(0, gapNow + delta) - Math.max(0, gapNow);
        double monthly = Math.max(0, Math.min(1, ARRIVAL_RATE * lastCrowding));
        double close = 1 - Math.pow(1 - monthly, window);
        double drawnPeople = orderGap * close;
        if (!Double.isNaN(lastRoom)) drawnPeople = Math.min(drawnPeople, Math.max(0, lastRoom - lastArrivals));
        drawnPeople *= arrivalBrakeNow(people.getUnemploymentRate());
        return drawnPeople * people.getWorkforceForSave() / (double) pop;
    }

    /* ------------------------------- saving ------------------------------- */

    /*
     * THE LAST MONTH RIDES AFTER THE HISTORY (0.7.27, SAVE_FORMAT 30). The
     * array was the wage history and its streaks and nothing of the month,
     * so a reloaded People page read "a city this good draws 0", moved in 0,
     * moved out 0 and an empty arrival mix until a month ran - a flow read
     * off the state a month ended in, which is nothing. So the month's
     * figures go on the end: the draw and its parts, the pulls, the flows
     * and who made them up, the mixes and the licences. None of them is
     * read by the next month, which strikes each afresh; they are for the
     * screen, and (GW1) for the staffing gate's draw, drawFor(), which reads
     * the target, the pulls, the crowding, the arrivals and the room, so a
     * loaded city's gate is its twin's only because they ride the save. A
     * save from before them is the history alone and loads with
     * the month at its defaults, as it always did. One from before the room
     * (GW1 appended lastRoom, the seventeenth scalar) has sixteen: it reads
     * them and the mixes, the room NaN ("no census", which drawFor() reads
     * as no cap), so its history, streaks and month are not lost on load.
     * WG2-R appended one slot after the licences: lastBrake, the share of
     * the draw's arrivals the brake let through, which the People screen's
     * migration word reads so that it agrees with the month's arrivals
     * rather than with today's out-of-work share. A save without it (the
     * length before it, or either of the two shorter before the room) reads
     * the brake as 1, "unbraked", for its first month: incomplete, not wrong,
     * and the next month strikes it. No save format bump.
     * Any other length is refused whole.
     */

    /** The wage history, its streaks and the months recorded: the array before 0.7.27. */
    private static final int HISTORY_SLOTS = TIERS * DECLINE_MONTHS + TIERS + 1;

    /** The month's scalars that follow it, in toSaveArray()'s order; the last of them is lastRoom (GW1), and a save from before it has one fewer. */
    static final int LAST_SCALARS = 17;

    /** ...then the arrival mix and the departure mix by band, and the licences by job. */
    private static int lastSlots() {
        return LAST_SCALARS + 2 * WageBand.values().length + JobType.values().length;
    }

    /** The slots after the licences: lastBrake (WG2-R), which a save from before it does not have. */
    static final int BRAKE_SLOTS = 1;

    public double[] toSaveArray() {
        double[] out = new double[HISTORY_SLOTS + lastSlots() + BRAKE_SLOTS];
        int i = 0;
        for (double[] row : history) {
            for (double v : row) out[i++] = v;
        }
        for (int s : decliningStreak) out[i++] = s;
        out[i++] = monthsRecorded;
        double[] last = {
            lastTarget, lastArrivals, lastDepartures, lastCrowding, lastDecliningShare,
            lastSeniorPull, lastResidentsPerJob, lastAffordabilityPull, lastCrimePull,
            lastCrimeDepartures, lastBankruptcyPush, lastWorkDepartures,
            lastJobs, lastHomeCapacity, lastJobDraw, lastHomeDraw,
            Double.isNaN(lastRoom) ? -1 : lastRoom };   // NaN (no census) is written -1: DataSave's Gson cannot write it
        for (double v : last) out[i++] = v;
        for (double v : lastArrivalMix) out[i++] = v;
        for (double v : lastDepartureMix) out[i++] = v;
        for (double v : lastArrivalLicences) out[i++] = v;
        out[i++] = lastBrake;
        return out;
    }

    public void restore(double[] saved) {
        if (saved == null) return;
        boolean withBrake = saved.length == HISTORY_SLOTS + lastSlots() + BRAKE_SLOTS;
        boolean beforeBrake = saved.length == HISTORY_SLOTS + lastSlots();   // written before WG2-R appended lastBrake
        boolean beforeRoom = saved.length == HISTORY_SLOTS + lastSlots() - 1;   // written before GW1 appended lastRoom, and so before the brake
        boolean withMonth = withBrake || beforeBrake || beforeRoom;
        if (!withMonth && saved.length != HISTORY_SLOTS) {
            return;   // refused whole rather than half-read
        }
        int i = 0;
        for (double[] row : history) {
            for (int m = 0; m < row.length; m++) row[m] = saved[i++];
        }
        for (int t = 0; t < TIERS; t++) decliningStreak[t] = (int) saved[i++];
        monthsRecorded = (int) saved[i++];
        if (!withMonth) return;
        lastTarget            = saved[i++];
        lastArrivals          = saved[i++];
        lastDepartures        = saved[i++];
        lastCrowding          = saved[i++];
        lastDecliningShare    = saved[i++];
        lastSeniorPull        = saved[i++];
        lastResidentsPerJob   = saved[i++];
        lastAffordabilityPull = saved[i++];
        lastCrimePull         = saved[i++];
        lastCrimeDepartures   = saved[i++];
        lastBankruptcyPush    = saved[i++];
        lastWorkDepartures    = saved[i++];
        lastJobs              = saved[i++];
        lastHomeCapacity      = saved[i++];
        lastJobDraw           = saved[i++];
        lastHomeDraw          = saved[i++];
        double room           = beforeRoom ? -1 : saved[i++];
        lastRoom              = room < 0 ? Double.NaN : room;   // a room is never below 0, so the -1 written for NaN reads back as NaN
        for (int b = 0; b < lastArrivalMix.length; b++) lastArrivalMix[b] = saved[i++];
        for (int b = 0; b < lastDepartureMix.length; b++) lastDepartureMix[b] = saved[i++];
        for (int j = 0; j < lastArrivalLicences.length; j++) lastArrivalLicences[j] = saved[i++];
        lastBrake             = withBrake ? saved[i++] : 1;   // a save from before the brake was kept reads it unbraked
    }

    public void reset() {
        for (double[] row : history) java.util.Arrays.fill(row, 0);
        java.util.Arrays.fill(decliningStreak, 0);
        monthsRecorded = 0;
        lastTarget = 0;
        lastArrivals = 0;
        lastBrake = 1;
        lastDepartures = 0;
        lastCrowding = 1;
        lastRoom = Double.NaN;
        doors = null;
        lastDecliningShare = 0;
        lastSeniorPull = 1;
        lastResidentsPerJob = residentsPerJob(0);
        crimeVsCanada = 0;
        lastCrimePull = 1;
        lastCrimeDepartures = 0;
        lastBankruptcyPush = 0;
        lastWorkDepartures = 0;
        lastJobs = 0;
        lastHomeCapacity = 0;
        lastJobDraw = 0;
        lastHomeDraw = 0;
        lastAffordabilityPull = 1;
        java.util.Arrays.fill(lastArrivalMix, 0);
        java.util.Arrays.fill(lastDepartureMix, 0);
        java.util.Arrays.fill(lastArrivalLicences, 0);
    }
}
