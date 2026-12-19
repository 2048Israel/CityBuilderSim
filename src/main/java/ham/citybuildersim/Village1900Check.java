package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;

/**
 * Why the 1900 city stalls (R1g's finding), and what R1g's two switches change: the playtest's village founded the 1900 way, played the
 * playtest's way for five years beside its twin founded today's way. Not part of the game.
 *
 * WHAT THIS HAS TO PROVE (R1g, 2026-11-19; docs/queue/R1g-notes.md, the cause and the fix). R1d's 1900 playtest stalled: 472 people at month
 * 60 and 159 at month 900, against today's city's 1,674 and 23,180. It stalls on two things together, each of which the controls in the notes
 * show is not enough alone, and neither is the dated money. Sections 1-4 are the village as R1g found it, both switches off:
 *
 *   1. THE TWO CITIES: one founding, the playtest's (LongPlaytest.founding()), one of them founded the 1900 way, both founded and played the
 *      way LongPlaytest.main() does it (its switches, the village by hand, the advisor at the run's stops, the automatic works)
 *   2. THE RENT: 1901's wages pay for today's homes, so the 1900 village's homes ask a household alone well over TARGET_RENT_BURDEN of
 *      its households' take-home in rent (HousingMarket.aloneBurden(); RES3: on the typed market doubled-up households pay little or
 *      nothing, so the paid burden is not what a mover reads), and today's twin's ask under DEAR_RENT times the target, the line the
 *      village is over (0.331 at month 60 on 0.9.174, 0.232 on 0.9.159), without the founding schools (EDU2) and for the paid burden with
 *      them; with them its students are housed and earn nothing, and its homes ask a household alone more, under the village's. So the village doubles up as 1900's households did, two
 *      households to a door on paid half shares, a larger share of them than today's twin's, and a mover there weighs a half share's
 *      ask (HousingMarket.askedBurden(), the orchestrator's call of 2026-11-25), under a household alone's. The affordability pull still
 *      cuts its draw below today's twin's, and the rent is what binds: the pull strikes more off the city the village's jobs and homes
 *      would support than the room it leaves the village to grow, and that room (the target over its people, less one) is under today's
 *      twin's
 *   3. THE SKILLS: the 1900 village's diploma posts outnumber its diploma workers while today's twin's are covered, when a funded public-works order
 *      calls the standing builders' crews back in isolated month-60 copies; the unchanged played samples are kept for every
 *      other finding. Early builders do some of the same work without the diploma. On the 1900 copy, fitting high-speed tools
 *      to a working Fabrication Shop raises its diploma demand. That first export plant meets the historical shortage at the gate month:
 *      today's twin's diploma workers cover the plant's diploma posts and the 1900 village's do not, and the village cannot pass the
 *      staffing gate, Sector.MIN_STAFFABLE_TO_ORDER
 *   4. THE DRAW: the 1900 village draws a smaller share of today's twin's arrivals over the last two of the five years than its
 *      affordability pull is of the twin's, so the rent holds it (section 2), and no exporter stands there, its manufacturing held
 *      at the staffing gate; and the 1900 village's
 *      treasury pays for real road work (on a bond where its cash falls short), services any debt and holds more cash a head,
 *      net of what it owes, than today's growing twin,
 *      so the dated money (no central bank until 1935) is not what holds it
 *
 * ...and the fix, at its switches (on unless -Dr1g.home=off, -Dr1g.apprentices=off or -Dr1g.walk=off; each section fails with its own off):
 *
 *   5. THE 1900 HOME (Recipes.HOMES_1900): each of the 1900 village's homes is built at the scale it stands at (Recipes.datedScale();
 *      homeScale() with the walk off) of today's twin's (the cash cost as the catalogue states it, the materials and the points; the land not
 *      moved), its households are asked under the stalled village's rent, at most DEAR_RENT times the target, and it draws more of
 *      the arrivals over the five years than the stalled village does (with the home off the two are one village)
 *   6. THE APPRENTICES (PopulationManager.APPRENTICES_1900): the five years' apprentices are the teens who came of age times the year's
 *      trade share (ArrivalMix.tradeShareAt()), less those the high school gave the diploma (EDU3), and the village holds more diploma-holders than it would
 *      without them: that month's, every one
 *   7. TODAY'S CITY DOES NOT MOVE: today's twin played with both switches on is today's twin played with both off, to the bit
 *   8. THE WALK (Recipes.HOME_WALK; Jerus, 2026-11-20: the home's "cost moves with WAGES"): each month of the 1900 home's village takes the
 *      households' pay once (Recipes.homeScaleOfPay() as the month before ended), the window holding the last Recipes.PAY_MONTHS, and its
 *      House stands at their mean, which the village's pay has moved off homeScale(); the months are saved, so the village loaded into a
 *      fresh Game from its scratch folder stands where it stood, and a month on, where the unsaved one does, to the bit
 *   9. THE LAST HORSE: a farm's crop feeds its horses, then fitting every tractor takes the horse share to zero and the reused output
 *      row clears its captive feed (the 1900 played city's reload fault, mended in Sector).
 *  10. SCHOOL DIPLOMAS COVER THE QUOTA BEFORE DEGREE OUTFLOW: on the actual Game month, gross school completions cover the apprentice
 *      quota while college/university completions take net diploma movement below it; apprentices add nobody and the skilled heads
 *      equal an identically founded control's month with apprentices off.
 *
 * Every fixture CAUSES its condition: the cities are founded on scratch folders by the playtest's own founding and played by the
 * playtest's own advisor and automatic works; section 3 buys ground if needed and orders one Paved Road in scratch copies without advancing the month,
 * so real paid work calls for existing standing posts. A paid shop and its refit then exercise the equipment law in the 1900 copy.
 * Section 4 reads the separate, unmodified playtest's automatic road order and closed treasury ledger. Section 9 sets fitted
 * counts and section 10 seeds a funded school town and finishing
 * students through the existing fixtures' model restores. Figures are asserted against the
 * model's own constants and methods (RealEstate.TARGET_RENT_BURDEN, Sector.MIN_STAFFABLE_TO_ORDER, Recipes.homeScale(),
 * ArrivalMix.tradeShareAt()) and the twins' figures, with the margins below stated once.
 */
public class Village1900Check {

    static int fails = 0;
    static PrintStream out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-118s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail == null ? "" : "  " + detail);
    }

    /** The months the two cities are played: five years, the stall's start (R1d: 472 people at month 60, nobody arriving from month 55). */
    static final int MONTHS = 60;

    /** The month the exporters' first plant is weighed: the end of the playtest's first skip, its first look after the founding's months by hand. */
    static final int GATE_MONTH = 30;

    /** The last months the arrivals are printed over, five, besides the two years the draw is read over (GROWTH_MONTHS): where a round of homes and posts falls, no longer a stop (EDU3: the 1900 village drew 50.5 in months 56-60 against its twin's 47.4, R1d nobody from month 55). */
    static final int QUIET_MONTHS = 5;

    /** The last months the draw (section 4, since EDU3) and the 1900 home's village growing (section 5) are read over: two years, longer than one round of homes and posts (it stands at its target for five or six months between two). */
    static final int GROWTH_MONTHS = 24;

    /** How many times TARGET_RENT_BURDEN the 1900 village's households are asked at the least, a household alone: one and a half (R1g measured 2.0 at month 60). */
    static final double DEAR_RENT = 1.5;

    /** One cent in the ledger's thousands of currency units. */
    static final double CENT = 0.00001;

    /** The exporters' sector, the advisor's first word on the 1900 village's stall (R1g's probe: "could staff 0% of a Wire & Cable Works now"). */
    static final String EXPORTER = "Manufacturing";

    /** The exporters' first plant. */
    static final String FIRST_PLANT = "Fabrication Shop";

    /** The house the homes are weighed by: the village's own, 60 of them laid by hand at the founding. */
    static final String HOUSE = "House";

    /** The switches as this run was started: each fix section's city plays at its own, so -Dr1g.home=off or -Dr1g.apprentices=off takes it out. */
    static final boolean HOME = Recipes.HOMES_1900, APPRENTICES = PopulationManager.APPRENTICES_1900;

    /** What one city shows at the gate month and at the end. */
    static final class Seen {
        final boolean the1900Way;
        double gateShare = Double.NaN, gateDiplomaWanted = Double.NaN, gateDiplomaWorkers = Double.NaN;
        double arrivalsLate, arrivalsGrowing, arrivalsAll;
        /** The apprentices of every month, and the coming-of-age teens times the year's trade share less the schools' diploma-holders. */
        double apprentices, apprenticesExpected;
        /** Each month played, the pay the walk took at its top (NaN with none), its window's length, and homeScaleOfPay() as the month ended. */
        final java.util.List<Double> took = new java.util.ArrayList<>(), after = new java.util.ArrayList<>();
        final java.util.List<Integer> windowed = new java.util.ArrayList<>();
        RoadFunding roads;
        Game g;
        Seen(boolean the1900Way) { this.the1900Way = the1900Way; }
    }

    public static void main(String[] args) {
        out = System.out;
        out.println("Village1900Check - why the 1900 city stalls, and the two switches (R1g)");
        out.printf("   the switches: the 1900 home %s, the apprentices %s%n", HOME ? "on" : "OFF", APPRENTICES ? "on" : "OFF");

        Seen y1900 = play(SHORTFALL_PLAY, true, false, false);
        Seen today = play("village1900-today", false, false, false);

        out.println("\n--- 1. the two cities: the playtest's founding, the 1900 way and today's, played the playtest's way ---");
        check("the 1900 village is founded the 1900 way", y1900.g.foundedUnfitted());
        check("today's twin is founded today's way", !today.g.foundedUnfitted());
        check("both are played to month " + MONTHS, y1900.g.getMonth() >= MONTHS && today.g.getMonth() >= MONTHS,
                y1900.g.getMonth() + " and " + today.g.getMonth());
        out.printf("   population at month %d: 1900 %d, today %d%n", MONTHS,
                y1900.g.getPopulationManager().getPopulation(), today.g.getPopulationManager().getPopulation());

        // The shortfall first, while slot 10 still holds the village it kept (the plays and the demand probe after it write the slot).
        shortfall(y1900);
        rent(y1900, today, play("village1900-schoolless", false, false, false, FoundingSchools.NONE));
        skills(y1900, today);
        stall(y1900, today);

        Seen home = play("village1900-home", true, HOME, false);
        home(home, y1900, today);
        Seen taught = play("village1900-apprentices", true, false, APPRENTICES);
        apprentices(taught, y1900);
        Seen todayOn = play("village1900-today-on", false, true, true);
        todayUnmoved(todayOn, today);
        walk(home);
        lastHorse(home.g);
        schoolPlusDegrees();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ---------------------------------------------------------------- 2 */

    static void rent(Seen y1900, Seen today, Seen schoolless) {
        out.println("\n--- 2. the rent: 1901's wages pay for today's homes ---");
        double target = ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN;
        Migration m1900 = y1900.g.getMigration(), mToday = today.g.getMigration();
        double b1900 = m1900.getRentBurden(), bToday = mToday.getRentBurden();
        out.printf("   rent asked as a share of take-home, the burden the pull weighs: 1900 %.3f, today %.3f (the target %.2f); paid: 1900 %.3f, today %.3f%n",
                b1900, bToday, target, y1900.g.getHouseholds().getRentBurden(), today.g.getHouseholds().getRentBurden());
        out.printf("   affordability pull: 1900 %.3f, today %.3f; the city the conditions support: 1900 %.0f for %d, today %.0f for %d%n",
                m1900.getLastAffordabilityPull(), mToday.getLastAffordabilityPull(),
                m1900.getLastTarget(), y1900.g.getPopulationManager().getPopulation(),
                mToday.getLastTarget(), today.g.getPopulationManager().getPopulation());
        // RES3 (the orchestrator's calls of 2026-11-25): a household that fits two to a share weighs a paid half share's ask, so the
        // burden the pull weighs is a shared door's where the households double up. The village's homes are as dear as R1g found them,
        // asked of a household alone; its households meet it as 1900's did, two households to a door (RES3-notes, "What they did"):
        // the 1901 census of England and Wales counted 7.04 million families or separate occupiers in 6.26 million inhabited houses,
        // about 1.12 to a house (the General Report and its county tables, visionofbritain.org.uk, EW1901GEN and EW1901COU).
        HousingMarket market1900 = y1900.g.getSectors().realEstate().housingMarket();
        HousingMarket marketToday = today.g.getSectors().realEstate().housingMarket();
        double alone1900 = market1900.aloneBurden(y1900.g, y1900.g.getHouseholds().getDisposableIncome());
        double aloneToday = marketToday.aloneBurden(today.g, today.g.getHouseholds().getDisposableIncome());
        double[] shared1900 = halfShares(market1900), sharedToday = halfShares(marketToday);
        out.printf("   a household alone is asked: 1900 %.3f, today %.3f; households in half shares: 1900 %.1f of %.1f, today %.1f of %.1f%n",
                alone1900, aloneToday, shared1900[0], shared1900[1], sharedToday[0], sharedToday[1]);
        check("the 1900 village's homes ask a household alone over " + DEAR_RENT + " times TARGET_RENT_BURDEN of its households' take-home in rent",
                alone1900 > DEAR_RENT * target, String.format("%.3f", alone1900));
        // The line is the one drawn for a town without the founding schools (EDU2; REV-EDU2 P1-4). Their full-time students earn nothing and are
        // housed, so the homes ask more of the take-home that is left, as today's do: 59% of college-student renters were cost-burdened in
        // 2017, 13 points over the other renters (Harvard's JCHS on the ACS, "Are Cost Burdens High in Small, University-Dominated Metros?").
        double aloneSchoolless = schoolless.g.getSectors().realEstate().housingMarket().aloneBurden(schoolless.g, schoolless.g.getHouseholds().getDisposableIncome());
        check("a twin of today's without the founding schools: its homes ask a household alone under " + DEAR_RENT + " times TARGET_RENT_BURDEN, the line the 1900 village's are over",
                aloneSchoolless < DEAR_RENT * target, String.format("%.3f", aloneSchoolless));
        double students = today.g.getPopulationManager().getStudyingTotal();
        check("...and today's twin's, with its students counted, ask more of theirs, and less than the 1900 village's",
                students > 0 && schoolless.g.getPopulationManager().getStudyingTotal() == 0 && aloneToday > aloneSchoolless && aloneToday < alone1900,
                String.format("%.3f with %.0f students, against %.3f and %.3f", aloneToday, students, aloneSchoolless, alone1900));
        check("today's twin's homes ask under " + DEAR_RENT + " times TARGET_RENT_BURDEN, the line the 1900 village's are over",
                bToday < DEAR_RENT * target, String.format("%.3f", bToday));
        check("so the 1900 village doubles up: a larger share of its households pay half shares, two households to a door, than today's twin's",
                shared1900[0] * sharedToday[1] > sharedToday[0] * shared1900[1],
                String.format("%.3f against %.3f", shared1900[0] / shared1900[1], sharedToday[0] / sharedToday[1]));
        check("...and a mover there weighs a half share's ask, under what a household alone is asked", b1900 < alone1900,
                String.format("%.3f against %.3f", b1900, alone1900));
        check("so the affordability pull cuts the 1900 village's draw, as Migration.affordabilityPull() strikes it",
                m1900.getLastAffordabilityPull() < 1 && m1900.getLastAffordabilityPull() < mToday.getLastAffordabilityPull(),
                String.format("%.3f against %.3f", m1900.getLastAffordabilityPull(), mToday.getLastAffordabilityPull()));
        long pop1900 = y1900.g.getPopulationManager().getPopulation(), popToday = today.g.getPopulationManager().getPopulation();
        double bare1900 = m1900.getLastDrawBeforePulls(), bareToday = mToday.getLastDrawBeforePulls();
        double room1900 = m1900.getLastTarget() / pop1900 - 1, roomToday = mToday.getLastTarget() / popToday - 1;
        out.printf("   the city the jobs and homes would support before the pulls: 1900 %.0f for %d, today %.0f for %d; the room left to grow (the target over the people, less one): 1900 %.3f, today %.3f%n",
                bare1900, pop1900, bareToday, popToday, room1900, roomToday);
        // RES3: doubled up, the village grows nearer what its jobs and homes would support (1.50 times its people at month 60, where
        // R1g's measured over two), so the rent binds as what the pull strikes off that support against the room it leaves.
        double struck1900 = bare1900 - m1900.getLastTarget(), roomLeft1900 = m1900.getLastTarget() - pop1900;
        check("the rent is what binds: the pull strikes more off the city the 1900 village's jobs and homes would support than the room it leaves the village to grow",
                struck1900 > 0 && struck1900 > roomLeft1900, String.format("%.0f struck, %.0f left (%.0f for %d)", struck1900, roomLeft1900, bare1900, pop1900));
        check("...so the room it leaves the village to grow (the target over its people, less one) is under today's twin's",
                room1900 < roomToday, String.format("%.3f against %.3f", room1900, roomToday));
        check("while today's twin's supports more than its people", mToday.getLastTarget() > today.g.getPopulationManager().getPopulation(),
                String.format("%.0f for %d", mToday.getLastTarget(), today.g.getPopulationManager().getPopulation()));
    }

    /** The households in paid half shares and all the households the market's leases hold. */
    static double[] halfShares(HousingMarket market) {
        double half = 0, all = 0;
        for (HousingChoice.Lease l : market.leases()) { half += l.funding().half(); all += l.funding().households(); }
        return new double[] {half, all};
    }

    /* ---------------------------------------------------------------- 3 */

    static void skills(Seen y1900, Seen today) {
        out.println("\n--- 3. the skills: standing jobs, historical qualifications and the exporter's gate ---");
        int diploma = WageBand.DIPLOMA.ordinal();
        out.printf("   unchanged played samples at month %d: diploma posts/workers 1900 %.0f/%.1f, today %.0f/%.1f%n", MONTHS,
                postsByBand(y1900.g)[diploma], y1900.g.getPopulationManager().workforceByBand()[diploma],
                postsByBand(today.g)[diploma], today.g.getPopulationManager().workforceByBand()[diploma]);
        Game[] demand = aggregateDemand(y1900.g, today.g);
        double[] p1900 = postsByBand(demand[0]), pToday = postsByBand(demand[1]);
        double[] w1900 = demand[0].getPopulationManager().workforceByBand(), wToday = demand[1].getPopulationManager().workforceByBand();
        out.printf("   offered standing diploma posts and workers with funded work at month %d: 1900 %.0f for %.1f, today %.0f for %.1f%n", MONTHS,
                p1900[diploma], w1900[diploma], pToday[diploma], wToday[diploma]);
        check("the 1900 village's funded demand still leaves diploma posts vacant",
                p1900[diploma] > w1900[diploma] && demand[0].getPopulationManager().getJobVacancy()[JobType.DIPLOMA.ordinal()] > 0,
                String.format("%.0f for %.1f", p1900[diploma], w1900[diploma]));
        check("today's twin's diploma workers cover its diploma posts", wToday[diploma] >= pToday[diploma],
                String.format("%.1f for %.0f", wToday[diploma], pToday[diploma]));
        workingDepots(demand[0]);
        out.printf("   the %s at month %d: the share the city could staff 1900 %.3f, today %.3f (the gate %.2f); diploma posts wanted 1900 %.0f, today %.0f%n",
                FIRST_PLANT, GATE_MONTH, y1900.gateShare, today.gateShare, Sector.MIN_STAFFABLE_TO_ORDER,
                y1900.gateDiplomaWanted, today.gateDiplomaWanted);
        check("the 1900 " + FIRST_PLANT + " at the gate needs fewer diploma posts than the fully fitted twin",
                y1900.gateDiplomaWanted > 0 && y1900.gateDiplomaWanted < today.gateDiplomaWanted,
                String.format("%.0f against %.0f", y1900.gateDiplomaWanted, today.gateDiplomaWanted));
        check("the 1900 village could staff under MIN_STAFFABLE_TO_ORDER of a " + FIRST_PLANT + " at month " + GATE_MONTH,
                y1900.gateShare < Sector.MIN_STAFFABLE_TO_ORDER, String.format("%.3f", y1900.gateShare));
        out.printf("   diploma workers against the %s's diploma posts at month %d: 1900 %.1f for %.0f, today %.1f for %.0f%n",
                FIRST_PLANT, GATE_MONTH, y1900.gateDiplomaWorkers, y1900.gateDiplomaWanted, today.gateDiplomaWorkers, today.gateDiplomaWanted);
        check("today's twin's diploma workers at month " + GATE_MONTH + " cover its " + FIRST_PLANT + "'s diploma posts",
                today.gateDiplomaWorkers >= today.gateDiplomaWanted, String.format("%.1f for %.0f", today.gateDiplomaWorkers, today.gateDiplomaWanted));
        check("while the 1900 village's do not cover its own", y1900.gateDiplomaWorkers < y1900.gateDiplomaWanted,
                String.format("%.1f for %.0f", y1900.gateDiplomaWorkers, y1900.gateDiplomaWanted));
        if (demand[0] != y1900.g) workshop(demand[0]);
    }

    /** Compare a real called-back depot with the catalogue crew for the same number of modern depots. */
    static void workingDepots(Game g) {
        BuildingsTemplate depot = LongPlaytest.template(g, "Construction Depot");
        var buildings = g.getBuildingManager();
        int ordinary = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        long depots = buildings.getQuantity(depot.getId());
        long modernOrdinary = depots * depot.defaultRecipe().getJobs(JobType.NO_DIPLOMA);
        long modernDiploma = depots * depot.defaultRecipe().getJobs(JobType.DIPLOMA);
        long[] jobs = buildings.getJobArrayByName(depot.getName());
        var people = g.getPopulationManager();
        double fill = people.getJobFillRate()[ordinary];
        double filled = jobs[ordinary] * fill, modernFilledAtSameRate = modernOrdinary * fill;
        out.printf("   standing depots: ordinary/diploma posts %d/%d, fitted catalogue %d/%d; %.1f ordinary filled, %.1f at catalogue mix and same fill%n",
                jobs[ordinary], jobs[diploma], modernOrdinary, modernDiploma, filled, modernFilledAtSameRate);
        check("the funded road calls back depots with ordinary hires above the fitted catalogue mix at the same labour fill",
                g.getSectors().construction().getPostsOfferedShare() == 1 && depots > 0 && filled > modernFilledAtSameRate
                        && people.getWagesPerType()[ordinary] > 0);
        check("the early depots reserve fewer places for diploma-holders while keeping the same combined crew",
                jobs[diploma] > 0 && jobs[diploma] < modernDiploma
                        && jobs[ordinary] + jobs[diploma] == modernOrdinary + modernDiploma);
    }

    /** Make the same shop work on the same date before and after a paid high-speed tool fitting. */
    static void workshop(Game g) {
        BuildingsTemplate shop = LongPlaytest.template(g, FIRST_PLANT);
        var buildings = g.getBuildingManager();
        String highSpeed = "high-speed-tools", carbide = "carbide-tools";
        double debt = g.getCityDebt();
        int month = g.getMonth(), ordinary = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        // Fund the deliberate order on this copy, as for the road. Let the land office and both held orders charge their usual prices.
        for (int i = 0; i < 10 && g.getLandManager().getAvailableSqFt() < shop.getLandSqFt(); i++) quietly(g::buyLandBlock);
        Game.BuildRun held = g.quoteBuildRun(Fitout.without(shop, Set.of(highSpeed, carbide)), 1);
        if (g.getCash() < held.total()) g.setCashForTest(held.total());
        double cash = g.getCash();
        Game.BuildRunResult[] order = { null };
        quietly(() -> order[0] = g.placeBuildRun(held));
        var stack = buildings.getStack(shop);
        boolean paid = order[0].placed() == 1 && order[0].replacement() == null && stack != null
                && stack.getQuantity() == 0 && stack.getUnderConstruction() == 1
                && held.readyInvoice() > 0 && cents(cash - g.getCash(), held.readyInvoice()) && g.getCityDebt() == debt;
        check("fixture: the held unfitted shop invoice is paid and one workshop goes on site", paid, order[0].toString());
        if (!paid) return;
        quietly(() -> {
            FleetOrderSweepCheck.work(g, Integer.MAX_VALUE);
            g.getSimulationEngineForTest().updatePopulation(g);
        });
        long[] early = buildings.getJobArrayByName(FIRST_PLANT);
        long[] cityEarly = g.getPopulationManager().getJobs().clone();
        double fill = g.getPopulationManager().getJobFillRate()[ordinary];
        var output = java.util.Map.copyOf(shop.goodsMade());
        boolean working = stack.getQuantity() == 1 && stack.getUnfitted(highSpeed) == 1 && stack.getUnfitted(carbide) == 1
                && early[ordinary] * fill > 0 && !output.isEmpty()
                && early[ordinary] > shop.defaultRecipe().getJobs(JobType.NO_DIPLOMA)
                && early[diploma] > 0 && early[diploma] < shop.defaultRecipe().getJobs(JobType.DIPLOMA);
        check("the early workshop actually employs ordinary workers and reserves fewer posts for diploma-holders", working);
        Game.CityRefit fitting = g.quoteCityRefit(shop, highSpeed);
        if (fitting.refusal() == null && g.getCash() < fitting.cost()) g.setCashForTest(fitting.cost());
        double refitCash = g.getCash();
        Game.CityRefitResult[] result = { null };
        quietly(() -> result[0] = g.placeCityRefit(fitting));
        boolean fitted = result[0].refusal() == null && result[0].replacement() == null && fitting.cost() > 0
                && cents(refitCash - g.getCash(), fitting.cost()) && g.getCityDebt() == debt;
        check("fixture: the same shop's held high-speed tool invoice is paid and enters the fitting queue", fitted,
                String.valueOf(result[0].refusal()));
        if (!fitted) return;
        quietly(() -> {
            for (int pass = 0; pass < 120 && stack.getUnfitted(highSpeed) > 0; pass++) {
                g.getSimulationEngineForTest().updatePopulation(g);
                g.workTheFittings();
            }
            g.getRecipes().apply(g);
            g.getSimulationEngineForTest().updatePopulation(g);
        });
        long[] later = buildings.getJobArrayByName(FIRST_PLANT);
        long[] cityLater = g.getPopulationManager().getJobs();
        RecipeChange withoutTools = shop.getRecipeChanges().stream().filter(change -> highSpeed.equals(change.piece()))
                .findFirst().orElseThrow();
        long diplomaAdded = withoutTools.diplomaTransfer() - Math.round(withoutTools.jobs().get(JobType.DIPLOMA));
        long ordinaryRemoved = withoutTools.diplomaTransfer() + Math.round(withoutTools.jobs().getOrDefault(JobType.NO_DIPLOMA, 0.0));
        out.printf("   paid shop on m%d: ordinary/diploma %d/%d -> %d/%d after fitting, %.1f ordinary filled before fitting%n",
                month, early[ordinary], early[diploma], later[ordinary], later[diploma], early[ordinary] * fill);
        check("installing the high-speed tools creates the catalogue's qualified posts and releases ordinary work at the same output",
                g.getMonth() == month && stack.getQuantity() == 1 && stack.getUnfitted(highSpeed) == 0
                        && stack.getUnfitted(carbide) == 1 && output.equals(shop.goodsMade())
                        && diplomaAdded > 0 && later[diploma] - early[diploma] == diplomaAdded
                        && ordinaryRemoved > 0 && early[ordinary] - later[ordinary] == ordinaryRemoved
                        && cityLater[diploma] > cityEarly[diploma]);
    }

    /** One native public-works order calls for the standing crews, without changing either played sample or its calendar. */
    static Game[] aggregateDemand(Game... played) {
        Game[] towns = played.clone();
        for (int i = 0; i < played.length; i++) {
            Game source = played[i];
            String arm = source.foundedUnfitted() ? "1900" : "today";
            double[] sourceState = skillState(source);
            double sourceCash = source.getCash(), sourceDebt = source.getCityDebt();
            boolean[] saved = { false };
            Game[] loaded = { null };
            quietly(() -> {
                saved[0] = source.saveGame(10, "aggregate-demand").ok;
                if (saved[0]) {
                    loaded[0] = new Game(source.getGameFiles());
                    loaded[0].loadGameSave(10);
                }
            });
            Game g = loaded[0];
            boolean restored = saved[0] && g != null && g.getLoadFailure() == null;
            check("fixture " + arm + ": a scratch copy keeps the played month, population and diploma workforce", restored
                    && g.getMonth() == MONTHS && g.foundedUnfitted() == source.foundedUnfitted()
                    && g.getPopulationManager().getPopulation() == source.getPopulationManager().getPopulation()
                    && java.util.Arrays.equals(g.getPopulationManager().workforceByBand(), source.getPopulationManager().workforceByBand())
                    && java.util.Arrays.equals(g.getPopulationManager().getSkilledHeads(), source.getPopulationManager().getSkilledHeads()));
            if (!restored) continue; // The fixture is red; keep the original town for the aggregate findings as well.
            towns[i] = g;
            double[] before = skillState(g);
            BuildingsTemplate road = LongPlaytest.template(g, "Paved Road");
            double free = g.getLandManager().getAvailableSqFt();
            if (free < road.getLandSqFt()) {
                double owned = g.getLandManager().getOwnedSqFt(), landCash = g.getCash(), landDebt = g.getCityDebt();
                quietly(g::buyLandBlock);
                double freeAfter = g.getLandManager().getAvailableSqFt();
                check("fixture " + arm + ": the land office sells enough owned ground for the road without borrowing",
                        freeAfter >= road.getLandSqFt() && g.getLandManager().getOwnedSqFt() > owned
                                && g.getCash() < landCash && g.getCityDebt() == landDebt);
                out.printf("   %s road land free %.0f -> %.0f, cash spent %.6f%n",
                        arm, free, freeAfter, landCash - g.getCash());
            }
            Game.BuildQuote invoice = g.quoteBuild(road, 1);
            // MA3: give the scratch copy the road's invoice if short. The played treasury keeps its own cash.
            if (g.getCash() < invoice.total) g.setCashForTest(invoice.total);
            double cash = g.getCash(), debt = g.getCityDebt(), owed = g.getBuildingManager().getRemainingConstructionPoints();
            long roads = g.getBuildingManager().getQuantity(road.getId()), exporters = standing(g, EXPORTER);
            long sites = g.getBuildingManager().getStack(road) == null ? 0 : g.getBuildingManager().getStack(road).getUnderConstruction();
            int diploma = WageBand.DIPLOMA.ordinal();
            long buildersBefore = g.getBuildingManager().getPostsOfferedBySector("Construction")[JobType.DIPLOMA.ordinal()];
            double postsBefore = postsByBand(g)[diploma], shareBefore = g.getSectors().construction().getPostsOfferedShare();
            check("fixture " + arm + ": one ordinary road is affordable on owned land and adds no posts itself",
                    invoice.total > 0 && invoice.total <= cash && road.getLandSqFt() <= g.getLandManager().getAvailableSqFt()
                            && road.getTotalJobs() == 0 && road.getConstructionPoints() > 0);
            Game.BuildResult[] order = { null };
            quietly(() -> order[0] = g.buildStack(road, 1, false));
            check("fixture " + arm + ": the normal land, funding and construction gates accept the road", order[0] == Game.BuildResult.SUCCESS);
            check("fixture " + arm + ": cash pays the actual invoice without borrowing",
                    g.getCash() == cash - invoice.total && g.getCityDebt() == debt);
            check("fixture " + arm + ": the paid order adds real site work, leaving standing roads and exporters unchanged",
                    g.getBuildingManager().getRemainingConstructionPoints() - owed >= road.getConstructionPoints()
                            && g.getBuildingManager().getStack(road).getUnderConstruction() == sites + 1
                            && g.getBuildingManager().getQuantity(road.getId()) == roads && standing(g, EXPORTER) == exporters);
            quietly(() -> g.getSimulationEngineForTest().updatePopulation(g));
            long buildersAfter = g.getBuildingManager().getPostsOfferedBySector("Construction")[JobType.DIPLOMA.ordinal()];
            double postsAfter = postsByBand(g)[diploma];
            check("fixture " + arm + ": real work calls for all standing builder posts, reoffering any idle crews",
                    g.getSectors().construction().getPostsOfferedShare() == 1 && buildersAfter > 0
                            && (shareBefore < 1 ? buildersAfter > buildersBefore : buildersAfter == buildersBefore));
            check("fixture " + arm + ": the offered aggregate changes by the existing builders' actual posts alone",
                    postsAfter - postsBefore == buildersAfter - buildersBefore
                            && g.getPopulationManager().getJobs()[JobType.DIPLOMA.ordinal()] == g.getJobs()[JobType.DIPLOMA.ordinal()]);
            check("fixture " + arm + ": demand changes no month, cohort, skill, school pipeline or apprentice flow",
                    g.getMonth() == MONTHS && java.util.Arrays.equals(before, skillState(g)));
            check("fixture " + arm + ": the played sample keeps all people, schooling, cash and debt",
                    java.util.Arrays.equals(sourceState, skillState(source)) && source.getCash() == sourceCash && source.getCityDebt() == sourceDebt);
            out.printf("   %s road invoice %.6f, work owed %.0f -> %.0f, builder diploma posts %d -> %d, aggregate %.0f -> %.0f%n",
                    arm, invoice.total, owed, g.getBuildingManager().getRemainingConstructionPoints(), buildersBefore, buildersAfter, postsBefore, postsAfter);
        }
        return towns;
    }

    /** Stocks and kept school/apprentice flows observed before and after the fixture's order and native jobs phase. */
    static double[] skillState(Game g) {
        java.util.List<Double> state = new java.util.ArrayList<>();
        for (AgeBand age : AgeBand.values()) { state.add(g.getCohorts().get(age)); state.add(g.getCohorts().getPromoted(age)); }
        for (AdultStage stage : AdultStage.values()) { state.add(g.getCohorts().get(stage)); state.add(g.getCohorts().getPromoted(stage)); }
        for (double[] row : new double[][] { g.getPopulationManager().getSkilledHeads(), g.getPopulationManager().getLicensedHeads(),
                g.getPopulationManager().workforceByBand(), g.getEducation().getStudying(), g.getEducation().getGraduates(), g.getEducation().getEverGraduated() })
            for (double value : row) state.add(value);
        for (EducationType type : EducationType.values()) for (double value : g.getEducation().cohortsInFlight(type)) state.add(value);
        state.add(g.getEducation().getNewDiplomas()); state.add(g.getEducation().getFinished()); state.add(g.getPopulationManager().getLastApprentices());
        return state.stream().mapToDouble(Double::doubleValue).toArray();
    }

    /* ---------------------------------------------------------------- 4 */

    /** Reconcile the automatic works pass and its closing budget in the unmodified played town. */
    static final class RoadFunding {
        double cashBefore, debtBefore, groundBefore;
        long[] sitesBefore;
        double proceeds, face, proceedsThisMonth, capitalThisMonth, groundThisMonth, cityMaterialsThisMonth;
        int closingMonth = -1, cashRoads, bondRoads;
        /** Whether the village is still kept before each works pass (until its first road on a bond, or its first paid from cash that bought ground), and the month of that cash road (-1: a bond came first, or neither). */
        boolean keeping;
        int keptMonth = -1;
        record RoadOpened(BuildingsTemplate template, long atLeast) {}
        final List<RoadOpened> roads = new java.util.ArrayList<>();

        void observe(Game g, boolean after) {
            var buildings = g.getBuildingManager();
            if (!after) {
                cityMaterialsThisMonth = 0;
                cashBefore = g.getCash();
                debtBefore = g.getDebtManager().getAllPrincipal();
                groundBefore = g.getLandManager().getLandPurchasesThisMonth();
                sitesBefore = buildings.getUnderConstructionById();
                // Until its first road paid from cash that bought ground, the village as it stands before each works pass, kept for the
                // shortfall (shortfall()): that road can be ordered again from that city with its cash short, ground and all.
                if (keeping) quietly(() -> g.saveGame(SHORTFALL_SLOT));
                return;
            }
            List<AutoBuilder.Step> paid = g.getAutoBuilder().steps().stream()
                    .filter(step -> step.outcome() == AutoBuilder.Outcome.ORDERED).toList();
            List<AutoBuilder.Step> paidRoads = paid.stream()
                    .filter(step -> BuildAdvice.roadKind(step.measure()) && step.ordered() > 0).toList();
            if (paidRoads.isEmpty()) return;
            List<AutoBuilder.Step> fundedRoads = paidRoads.stream().filter(step -> step.borrowed() > 0).toList();
            boolean onABond = !fundedRoads.isEmpty();
            var sales = g.getAutoSalesThisMonth().stream().filter(sale -> sale.by().equals("Automatic building")
                    && sale.paper().endsWith("-year bond") && sale.sold() > 0 && sale.raised() > 0).toList();
            double cashRaised = sales.stream().mapToDouble(TimeSkipReport.AutoSale::raised).sum();
            double faceSold = sales.stream().mapToDouble(TimeSkipReport.AutoSale::sold).sum();
            double roadProceeds = fundedRoads.stream().mapToDouble(AutoBuilder.Step::borrowed).sum();
            double roadCost = paidRoads.stream().mapToDouble(AutoBuilder.Step::cost).sum();
            double roadGround = paidRoads.stream().mapToDouble(AutoBuilder.Step::landCost).sum();
            if (keeping && (onABond || roadGround > 0)) {
                keeping = false;
                keptMonth = onABond ? -1 : g.getMonth();
            }
            double totalCost = paid.stream().mapToDouble(AutoBuilder.Step::cost).sum();
            double ground = paid.stream().mapToDouble(AutoBuilder.Step::landCost).sum();
            boolean ownGround = cents(g.getLandManager().getLandPurchasesThisMonth() - groundBefore, ground);
            boolean cashFoots = cents(cashBefore + cashRaised - totalCost - ground, g.getCash());
            if (onABond) {
                check("the automatic road bond's actual cash proceeds match the funded order and its face enters the debt book",
                        faceSold > 0 && cents(cashRaised, roadProceeds)
                                && cents(g.getDebtManager().getAllPrincipal() - debtBefore, faceSold));
                check("the works pass uses the proceeds and existing cash for paid construction and ground",
                        roadCost > 0 && roadGround > 0 && roadProceeds < roadCost + roadGround && ownGround && cashFoots,
                        String.format("proceeds %.6fk, cash %.6fk before, %.6fk after, work %.6fk and ground %.6fk of which roads %.6fk and %.6fk",
                                roadProceeds, cashBefore, g.getCash(), totalCost, ground, roadCost, roadGround));
            } else {
                // GDV2 (REV-GDV2 6): a road paid out of cash is held as a bond-funded one is, and borrows nothing. A treasury that can pays
                // as it goes (pay-as-you-go budgeting); on the batch's path the village paid main's m48 bond-funded roads from cash.
                boolean nothingBorrowed = paid.stream().noneMatch(step -> step.borrowed() > 0);
                check("a road paid out of cash borrows nothing: no order borrowed, so no bond sold, nothing raised and the debt book unmoved",
                        nothingBorrowed && sales.isEmpty() && cents(cashRaised, 0) && cents(g.getDebtManager().getAllPrincipal(), debtBefore));
                check("...and the works pass pays its work and ground from the cash it had, to the cent",
                        roadCost > 0 && ownGround && cashFoots,
                        String.format("cash %.6fk before, %.6fk after, work %.6fk and ground %.6fk of which roads %.6fk and %.6fk",
                                cashBefore, g.getCash(), totalCost, ground, roadCost, roadGround));
            }
            for (AutoBuilder.Step order : paidRoads) {
                BuildingsTemplate t = LongPlaytest.template(g, order.building());
                long queued = buildings.getStack(t).getUnderConstruction() - sitesBefore[t.getId()];
                check("the works pass puts its paid " + order.building() + " onto the village's construction queue" + (onABond ? ", on the bond" : ", out of cash"),
                        queued == order.ordered() && queued > 0);
                roads.add(new RoadOpened(t, buildings.getQuantity(t.getId()) + sitesBefore[t.getId()] + order.ordered()));
                if (order.borrowed() > 0) bondRoads++;
                else cashRoads++;
            }
            proceeds += cashRaised;
            face += faceSold;
            proceedsThisMonth = cashRaised;
            capitalThisMonth = totalCost;
            groundThisMonth = groundBefore + ground;
            closingMonth = g.getMonth() + 1;
            out.printf("   road works m%d: %s, face %.6fk, cash %.6fk, work %.6fk and ground %.6fk%n",
                    closingMonth, onABond ? "on a bond" : "out of cash", faceSold, cashRaised, roadCost, roadGround);
        }

        void observeSiteSettlement(Game g, double cashBeforeSettlement) {
            // The calendar has advanced by settlement. Treasury cash gives the city's share, with refunds negative.
            if (g.getMonth() == closingMonth) cityMaterialsThisMonth += cashBeforeSettlement - g.getCash();
        }

        void closed(Game g) {
            if (g.getMonth() != closingMonth) return;
            var budget = g.getEconomyManager().getNationalAccounts();
            double netCapital = capitalThisMonth + cityMaterialsThisMonth;
            check("the closed budget records the road bond proceeds, capital paid and the ground it bought",
                    cents(proceedsThisMonth, g.getTreasuryRaised()) && cents(budget.getCapitalSpending(), netCapital)
                            && cents(budget.getLandPurchases(), groundThisMonth),
                    String.format("raised %.6fk for %.6fk, capital %.6fk for %.6fk (orders %.6fk, material adjustment %+.6fk), ground %.6fk for %.6fk",
                            g.getTreasuryRaised(), proceedsThisMonth, budget.getCapitalSpending(), netCapital,
                            capitalThisMonth, cityMaterialsThisMonth, budget.getLandPurchases(), groundThisMonth));
        }

        boolean allOpened(Game g) {
            var buildings = g.getBuildingManager();
            return !roads.isEmpty() && roads.stream()
                    .allMatch(road -> buildings.getQuantity(road.template().getId()) >= road.atLeast());
        }
    }

    static boolean cents(double a, double b) {
        return Math.abs(a - b) <= CENT;
    }

    /** The scratch slot the 1900 village is kept in before its works passes, for the shortfall: a check's, never 1-9. */
    static final int SHORTFALL_SLOT = 10;

    /** The play whose village is kept for the shortfall: the 1900 village of section 1, no other. */
    static final String SHORTFALL_PLAY = "village1900-1900";

    /** The share of its cash the shortfall leaves the village before the works pass that paid its first road from cash: too little for the road. */
    static final double SHORTFALL_CASH = 0.1;

    /**
     * THE BOND PATH, CAUSED (GDV2, REV-GDV2 6): when the played village paid every road from cash, the city as it stood before the works pass
     * of its first that bought ground, kept by the observer, loaded with a tenth of its cash and played that month under a fresh observer - so the bond's checks
     * (proceeds, face, the queue, the cash and the ground to the cent, the closing budget) run on a road the cash falls short of.
     */
    static void shortfall(Seen y1900) {
        out.println("\n--- 1b. the bond path, caused: the village's first road paid from cash, ordered again with its cash short (REV-GDV2 6) ---");
        RoadFunding played = y1900.roads;
        if (played == null) return;
        if (played.bondRoads > 0) {
            out.println("   the played village sold a road bond itself: its bond checks ran on the played path");
            return;
        }
        check("fixture: the played village was kept as it stood before the works pass of its first road paid from cash that bought ground", played.keptMonth > 0,
                "month " + played.keptMonth);
        if (played.keptMonth <= 0) return;
        RoadFunding bond = new RoadFunding();
        Game twin = new Game(y1900.g.getGameFiles()) {
            @Override
            public void settleSiteContracts(List<BuildingsStacks.Due> dues) {
                double cashBeforeSettlement = getCash();
                super.settleSiteContracts(dues);
                bond.observeSiteSettlement(this, cashBeforeSettlement);
            }
        };
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            twin.loadGameSave(SHORTFALL_SLOT);
            double cash = twin.getCash();
            twin.setCashForTest(cash * SHORTFALL_CASH);
            out.printf("   the shortfall: the village before its m%d works pass, its cash %.6fk cut to %.6fk%n", twin.getMonth() + 1, cash, twin.getCash());
            twin.autoBuildProbeForTest = after -> bond.observe(twin, after);
            twin.simulateMonths(1);
            bond.closed(twin);
        } finally {
            System.setOut(real);
        }
        check("the shortfall: the village's road is ordered again, on a bond, and the bond's checks above ran on it", bond.bondRoads > 0,
                bond.bondRoads + " on a bond, " + bond.cashRoads + " out of cash");
    }

    static void stall(Seen y1900, Seen today) {
        out.println("\n--- 4. the draw: smaller than the rent pull, no exporter built, and the money not what holds it ---");
        long ex1900 = standing(y1900.g, EXPORTER), exToday = standing(today.g, EXPORTER);
        String word = String.valueOf(y1900.g.getLastInvestment(EXPORTER));
        out.printf("   arrivals in months %d-%d: 1900 %.1f, today %.1f; %s buildings standing: 1900 %d, today %d%n",
                MONTHS - QUIET_MONTHS + 1, MONTHS, y1900.arrivalsLate, today.arrivalsLate, EXPORTER, ex1900, exToday);
        out.printf("   %s's word: 1900 \"%s\"; today \"%s\"%n", EXPORTER, word, today.g.getLastInvestment(EXPORTER));
        // The stall against its cause (R1g, 0.9.200): the village draws a smaller share of the twin's arrivals than its rent pull is of the twin's. On
        // 0.9.157-0.9.177 it drew none at all here (under a tenth of the twin's); on today's main a trickle closes the gap to the city its rent leaves (section 2).
        // Over two years and not the last five months (EDU3, as section 5's since EDU2): the village grows by rounds of homes and posts, so five
        // months read where in a round month 60 falls. With 1900's high school its village took a round of homes later (1,022 places for 948) and
        // drew 50.5 in months 56-60 against the twin's 47.4, 1.067 of it under a pull of .775, where main's drew 19.5 (.411 under .709).
        out.printf("   arrivals in months %d-%d: 1900 %.1f, today %.1f%n", MONTHS - GROWTH_MONTHS + 1, MONTHS, y1900.arrivalsGrowing, today.arrivalsGrowing);
        double drawShare = today.arrivalsGrowing > 0 ? y1900.arrivalsGrowing / today.arrivalsGrowing : Double.NaN;
        double pullShare = y1900.g.getMigration().getLastAffordabilityPull() / today.g.getMigration().getLastAffordabilityPull();
        check("the 1900 village draws a smaller share of today's twin's arrivals over the last two of the five years than its affordability pull is of the twin's",
                today.arrivalsGrowing >= 1 && drawShare < pullShare, String.format("%.3f against %.3f (%.1f against %.1f arrivals)", drawShare, pullShare, y1900.arrivalsGrowing, today.arrivalsGrowing));
        check("while people still arrive in today's twin", today.arrivalsLate >= 1, String.format("%.1f", today.arrivalsLate));
        check("no " + EXPORTER + " plant stands in the 1900 village after " + MONTHS + " months", ex1900 == 0, ex1900 + " standing");
        check("and its " + EXPORTER + " is held at the staffing gate (\"could staff\")", word.contains("could staff"), word);
        double cash = y1900.g.getCash(), owed = y1900.g.getDebtManager().getAllPrincipal();
        double owedToday = today.g.getDebtManager().getAllPrincipal();
        out.printf("   the treasury at month %d: 1900 cash %.1f, owed %.1f; today cash %.1f, owed %.1f%n", MONTHS, cash, owed,
                today.g.getCash(), owedToday);
        RoadFunding roads = y1900.roads;
        // GDV2: restated from "uses real bond proceeds": the village pays for its roads, on a bond where its cash falls short (the
        // observer then holds the bond to the cent, its proceeds, face and budget lines), out of cash where it does not.
        out.printf("   roads ordered by the works pass: %d out of cash, %d on a bond for %.6fk of proceeds%n",
                roads == null ? 0 : roads.cashRoads, roads == null ? 0 : roads.bondRoads, roads == null ? 0 : roads.proceeds);
        check("the played village pays for real roads that open by month " + MONTHS + ", on a bond where its cash falls short, the bonds' face on its books",
                roads != null && roads.allOpened(y1900.g) && (roads.bondRoads > 0) == (roads.proceeds > 0)
                        && cents(owed, roads.face));
        Game g = y1900.g;
        double interest = g.getEconomyManager().getNationalAccounts().getInterestPaidInCash();
        out.printf("   road bonds: cash interest %.6fk this month, cash after reserving face %.6fk%n", interest, cash - owed);
        check("the village pays the interest on any road bond and can cover its remaining face from cash",
                cash > owed && (owed == 0 ? cents(interest, 0) : interest > 0) && cents(interest, g.getDebtManager().getMonthlyCoupon())
                        && cents(g.getDebtManager().getOverdraft(), 0) && cents(g.getCentralBank().getAdvancesToTreasury(), 0)
                        && cents(g.getArrearsTotal(), 0),
                String.format("cash %.1f, owed %.1f, interest paid %.6f for %.6fk, overdraft %.6fk, advances %.6fk, arrears %.6fk",
                        cash, owed, interest, g.getDebtManager().getMonthlyCoupon(), g.getDebtManager().getOverdraft(),
                        g.getCentralBank().getAdvancesToTreasury(), g.getArrearsTotal()));
        // GDV2: net of what each owes - a treasury's own money, not what it borrowed (main's village held more only on its road bond's cash).
        double head1900 = (cash - owed) / Math.max(1, y1900.g.getPopulationManager().getPopulation());
        double headToday = (today.g.getCash() - owedToday) / Math.max(1, today.g.getPopulationManager().getPopulation());
        check("and it holds more cash a head, net of what it owes, than today's twin, which grows on less", head1900 > headToday,
                String.format("%.3f against %.3f", head1900, headToday));
    }

    /* ---------------------------------------------------------------- 5 */

    static void home(Seen home, Seen stalled, Seen today) {
        out.println("\n--- 5. the 1900 home (Recipes.HOMES_1900): built to 1900's standard, and the rent a 1901 household pays ---");
        double scale = Recipes.homeScale(), dated = home.g.getRecipes().datedScale(home.g.getBuildingManager().getTemplateByName(HOUSE));
        BuildingsTemplate h = home.g.getBuildingManager().getTemplateByName(HOUSE), t = today.g.getBuildingManager().getTemplateByName(HOUSE);
        out.printf("   the %s: cash %.4f of today's (the scale it stands at %.4f, homeScale() %.4f), materials %d for %d, points %d for %d, land %.0f for %.0f sq ft%n", HOUSE,
                h.getFoundingCashCost() / t.getFoundingCashCost(), dated, scale, h.getConstructionMaterials(), t.getConstructionMaterials(),
                h.getConstructionPoints(), t.getConstructionPoints(), h.getLandSqFt(), t.getLandSqFt());
        check("the 1900 home is built at about three tenths of today's: Recipes.homeScale() between a fifth and two fifths", scale > .2 && scale < .4,
                String.format("%.4f", scale));
        check("the village's " + HOUSE + " is struck at the scale it stands at (Recipes.datedScale(); homeScale() with the walk off) of today's twin's",
                Math.abs(h.getFoundingCashCost() / t.getFoundingCashCost() - dated) < 1e-9 && (Recipes.HOME_WALK || dated == scale),
                String.format("%.6f against %.6f", h.getFoundingCashCost() / t.getFoundingCashCost(), dated));
        check("its materials and its points are today's times the scale, rounded",
                h.getConstructionMaterials() == Math.max(1, Math.round(t.getConstructionMaterials() * dated))
                        && h.getConstructionPoints() == Math.max(1, Math.round(t.getConstructionPoints() * dated)),
                h.getConstructionMaterials() + " and " + h.getConstructionPoints());
        check("and its plot is today's", h.getLandSqFt() == t.getLandSqFt(), h.getLandSqFt() + " for " + t.getLandSqFt());
        check("the city knows the home is dated", home.g.getRecipes().datedHome(h) && !stalled.g.getRecipes().datedHome(
                stalled.g.getBuildingManager().getTemplateByName(HOUSE)));
        double target = ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN;
        double bHome = home.g.getMigration().getRentBurden(), bStalled = stalled.g.getMigration().getRentBurden();
        out.printf("   at month %d: rent asked as a share of take-home %.3f (stalled %.3f, today %.3f; paid %.3f), pull %.3f, %d people (stalled %d), arrivals in the last %d months %.1f, in the last %d %.1f (stalled %.1f), in the five years %.1f (stalled %.1f)%n",
                MONTHS, bHome, bStalled, today.g.getMigration().getRentBurden(), home.g.getHouseholds().getRentBurden(), home.g.getMigration().getLastAffordabilityPull(),
                home.g.getPopulationManager().getPopulation(), stalled.g.getPopulationManager().getPopulation(), QUIET_MONTHS, home.arrivalsLate,
                GROWTH_MONTHS, home.arrivalsGrowing, stalled.arrivalsGrowing, home.arrivalsAll, stalled.arrivalsAll);
        check("the 1900 home's homes ask at most " + DEAR_RENT + " times TARGET_RENT_BURDEN, under the stalled village's",
                bHome <= DEAR_RENT * target && bHome < bStalled, String.format("%.3f against %.3f", bHome, bStalled));
        // Over the five years, not the last two (EDU3 on 0.9.267, after EDU2 moved it from the last five months for where a round of homes falls): a
        // village's posts after month 30 are now the fixture's to decide. Where the market's own Industrial Bakery is not staffable at 80% by month 30
        // (Sector's order gate, MIN_STAFFABLE_TO_ORDER), the playtest player's food rule (LongPlaytest, "food plant") has the treasury buy four
        // Bakeries, 216 posts, and the village draws on them through month 41. EDU3's founding high school's 0.84 more diploma-holders by month 27
        // open the market's bakery first (.805 against .789 at the line), and the rule never fires in the home's village: with the high school off
        // it fires and the village draws 444.2 over the two years, with it on 250.9, where the stalled village drew 273.4. So the two years read
        // where the rule fell, and the five years the home's draw (605 people at month 60 against 538; on main 0.9.267, 900 against 524).
        // FOR THE NEXT BUILDER (REV-EDU3): until the rule counts plants being built (FRB1, queued), a batch that moves a 1900 village's diploma-
        // holders by about one can flip which village the treasury's Bakeries go to, and with it the two years; the five years carry the margin
        // on the early months, so read a red here against that rule's months first.
        check("and it draws more arrivals over the five years than the stalled village",
                home.arrivalsAll > stalled.arrivalsAll, String.format("%.1f against %.1f (today's twin %.1f; the last two years %.1f against %.1f)",
                        home.arrivalsAll, stalled.arrivalsAll, today.arrivalsAll, home.arrivalsGrowing, stalled.arrivalsGrowing));
    }

    /* ---------------------------------------------------------------- 6 */

    static void apprentices(Seen taught, Seen stalled) {
        out.println("\n--- 6. the apprentices (PopulationManager.APPRENTICES_1900): the young learn the year's trade at work ---");
        int diploma = WageBand.DIPLOMA.ordinal();
        double wTaught = taught.g.getPopulationManager().workforceByBand()[diploma], wStalled = stalled.g.getPopulationManager().workforceByBand()[diploma];
        out.printf("   five years' apprentices %.2f (the coming of age at the trade share %.2f, the share %.5f); diploma workers at month %d: %.1f (stalled %.1f)%n",
                taught.apprentices, taught.apprenticesExpected, ArrivalMix.tradeShareAt(MONTHS), MONTHS, wTaught, wStalled);
        check("the young learn trades in the 1900 village", taught.apprentices > 0, String.format("%.3f", taught.apprentices));
        check("as many as came of age times the year's trade share, less those the high school gave the diploma (EDU3: 1900's has one)",
                Math.abs(taught.apprentices - taught.apprenticesExpected) <= 1e-9 * Math.max(1, taught.apprenticesExpected),
                String.format("%.9f against %.9f", taught.apprentices, taught.apprenticesExpected));
        /*
         * HO1 (2026-12-01): beside ITSELF without them, not beside the stalled village. Two villages founded two ways are two cities (712 people and 544 at month 60
         * here), and five years' apprentices are 4.1 of 64 diploma workers: what came in somebody's head is fifteen times it, and the stalled village's 68.1 were
         * no reading of the switch. The village is saved at its last month and its next is played twice from the save, the apprentices on and off.
         */
        Game[] next = new Game[2];
        boolean was = PopulationManager.APPRENTICES_1900;
        boolean[] kept = { false };
        try {
            quietly(() -> {
                kept[0] = taught.g.saveGame(10, "apprentices").ok;
                for (int i = 0; kept[0] && i < next.length; i++) {
                    next[i] = new Game(taught.g.getGameFiles());
                    next[i].loadGameSave(10);
                    PopulationManager.APPRENTICES_1900 = i == 0;
                    next[i].simulateMonths(1);
                }
            });
        } finally {
            PopulationManager.APPRENTICES_1900 = was;
        }
        check("fixture: the village's next month is played twice from one save, the apprentices on and off", kept[0] && next[1] != null
                && next[0].getLoadFailure() == null && next[1].getLoadFailure() == null && next[0].getMonth() == taught.g.getMonth() + 1 && next[1].getMonth() == next[0].getMonth());
        if (next[1] == null) return;
        double learnt = next[0].getPopulationManager().getLastApprentices();
        double with = next[0].getPopulationManager().getSkilledHeads()[diploma], without = next[1].getPopulationManager().getSkilledHeads()[diploma];
        check("so the village holds more diploma-holders than it would without them: that month's apprentices, every one",
                learnt > 0 && next[1].getPopulationManager().getLastApprentices() == 0 && Math.abs(with - without - learnt) <= 1e-9 * with,
                String.format("%.6f against %.6f, %.6f learnt", with, without, learnt));
        check("and the stalled village, the switch off, made none", stalled.apprentices == 0, String.format("%.3f", stalled.apprentices));
    }

    /* ---------------------------------------------------------------- 7 */

    static void todayUnmoved(Seen on, Seen off) {
        out.println("\n--- 7. today's city does not move: both switches on and both off, the same city to the bit ---");
        Game a = on.g, b = off.g;
        check("the same people", a.getPopulationManager().getPopulation() == b.getPopulationManager().getPopulation(),
                a.getPopulationManager().getPopulation() + " and " + b.getPopulationManager().getPopulation());
        check("the same cash and the same month's GDP", a.getCash() == b.getCash()
                && a.getEconomyManager().getMonthGdp() == b.getEconomyManager().getMonthGdp(),
                a.getCash() + " and " + b.getCash());
        check("the same rent burden and the same workers by band", a.getHouseholds().getRentBurden() == b.getHouseholds().getRentBurden()
                && java.util.Arrays.equals(a.getPopulationManager().workforceByBand(), b.getPopulationManager().workforceByBand()));
        check("the same " + HOUSE + ", undated", a.getBuildingManager().getTemplateByName(HOUSE).getFoundingCashCost()
                == b.getBuildingManager().getTemplateByName(HOUSE).getFoundingCashCost()
                && !a.getRecipes().datedHome(a.getBuildingManager().getTemplateByName(HOUSE)));
        check("and no apprentice", on.apprentices == 0, String.format("%.3f", on.apprentices));
    }


    /* ---------------------------------------------------------------- 8 */

    static void walk(Seen home) {
        out.println("\n--- 8. the walk (Recipes.HOME_WALK): the home's cost moves with the households' pay, on its last twelve months' mean ---");
        Game g = home.g;
        BuildingsTemplate h = g.getBuildingManager().getTemplateByName(HOUSE);
        Recipes recipes = g.getRecipes();
        int played = home.took.size();
        double[] window = recipes.payIndicesForSave();
        out.printf("   at month %d: the %s stands at %.4f of today's (homeScale() %.4f); the window %s%n", g.getMonth(), HOUSE,
                recipes.datedScale(h), Recipes.homeScale(), window == null ? "empty" : window.length + " months, " + String.format("%.4f to %.4f",
                        java.util.Arrays.stream(window).min().orElse(0), java.util.Arrays.stream(window).max().orElse(0)));
        boolean once = played > Recipes.PAY_MONTHS;
        for (int m = 0; m < played && once; m++) once = home.windowed.get(m) == Math.min(Recipes.PAY_MONTHS, home.windowed.get(0) + m);
        check("each month takes the households' pay once: the window grows by a month a month to PAY_MONTHS and holds there", once,
                home.windowed.toString());
        double worst = 0;
        for (int m = 1; m < played; m++) worst = Math.max(worst, Math.abs(home.took.get(m) - home.after.get(m - 1)));
        check("the pay each month takes is Recipes.homeScaleOfPay() as the month before ended (the households' pay, founding money, over today's)",
                played > 1 && worst < 1e-12, String.format("worst %.3g", worst));
        double sum = 0;
        for (int m = Math.max(0, played - Recipes.PAY_MONTHS); m < played; m++) sum += home.took.get(m);
        double mean = played == 0 ? Double.NaN : sum / Math.min(played, Recipes.PAY_MONTHS);
        check("the " + HOUSE + " stands at the mean of the last PAY_MONTHS months taken", Math.abs(recipes.datedScale(h) - mean) < 1e-12,
                String.format("%.6f against %.6f", recipes.datedScale(h), mean));
        check("...which the village's pay has moved off homeScale(), 1901's household, by more than a hundredth",
                Math.abs(recipes.datedScale(h) - Recipes.homeScale()) > .01, String.format("%.4f against %.4f", recipes.datedScale(h), Recipes.homeScale()));

        // The months are saved: the village saved on its scratch folder and loaded into a fresh Game stands where it stood, and a month on, where it does.
        GameFiles files = g.getGameFiles();
        quietly(() -> g.saveGame(10, "village1900-walk"));
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        BuildingsTemplate hb = back.getBuildingManager().getTemplateByName(HOUSE);
        check("the village saved and loaded into a fresh Game holds the same months, to the bit, and its " + HOUSE + " the same scale and cost",
                java.util.Arrays.equals(back.getRecipes().payIndicesForSave(), window) && back.getRecipes().datedScale(hb) == recipes.datedScale(h)
                        && hb.getCashCost() == h.getCashCost(),
                String.format("%.6f against %.6f, cost %.6f against %.6f", back.getRecipes().datedScale(hb), recipes.datedScale(h), hb.getCashCost(), h.getCashCost()));
        quietly(() -> LongPlaytest.runPlayer(g, 1));
        quietly(() -> LongPlaytest.runPlayer(back, 1));
        check("...and a month on, both have taken the same month's pay and stand at the same scale, to the bit",
                java.util.Arrays.equals(back.getRecipes().payIndicesForSave(), recipes.payIndicesForSave())
                        && back.getRecipes().datedScale(hb) == recipes.datedScale(h),
                String.format("%.9f against %.9f", back.getRecipes().datedScale(hb), recipes.datedScale(h)));
    }

    /** Runs a step with the console quiet, the model's chatter left out of the report. */
    static void quietly(Runnable step) {
        PrintStream real = System.out, report = LongPlaytest.out;
        System.setOut(QUIET);
        LongPlaytest.out = QUIET;
        try {
            step.run();
        } finally {
            LongPlaytest.out = report;
            System.setOut(real);
        }
    }
    /* ---------------------------------------------------------------- the fixture */

    /**
     * A city founded on the playtest's founding, the 1900 way or today's, founded and played as LongPlaytest.main() founds and plays it: the
     * same switches, the automatic works on before the village is laid, the founding's months by hand, then the run's rhythm (a skip, a look
     * with up to movesPerLook() moves of the advisor, two months), up to MONTHS. main() founds the run's own way only (LongPlaytest.played()),
     * so its sequence is followed here with the founding chosen; its audits (the layout's watch, the retirement watch) are left out, as they
     * change nothing in the model (LongPlaytest, the layout's watch: "the eight CSVs are the proof it changed nothing"). R1g's two switches
     * are set for the city's play and put back after it.
     */
    static Seen play(String label, boolean the1900Way, boolean home, boolean apprentices) {
        return play(label, the1900Way, home, apprentices, null);
    }

    /** ...and with the founding schools given, or its founding's own where none is (EDU2). */
    static Seen play(String label, boolean the1900Way, boolean home, boolean apprentices, FoundingSchools schools) {
        Seen seen = new Seen(the1900Way);
        PrintStream real = System.out, report = LongPlaytest.out;
        System.setOut(QUIET);
        LongPlaytest.out = QUIET;
        boolean wasHome = Recipes.HOMES_1900, wasApprentices = PopulationManager.APPRENTICES_1900;
        Recipes.HOMES_1900 = home;
        PopulationManager.APPRENTICES_1900 = apprentices;
        try {
            Founding founding = the1900Way ? LongPlaytest.founding().withUnfitted(true) : LongPlaytest.founding();
            LongPlaytest.resetTheFloat();
            GameFiles files = GameFiles.scratch(label);
            Game g;
            if (the1900Way && !home && !apprentices) {
                RoadFunding roads = new RoadFunding();
                roads.keeping = label.equals(SHORTFALL_PLAY);
                seen.roads = roads;
                g = new Game(files, founding) {
                    @Override
                    public void settleSiteContracts(List<BuildingsStacks.Due> dues) {
                        double cashBeforeSettlement = getCash();
                        super.settleSiteContracts(dues);
                        roads.observeSiteSettlement(this, cashBeforeSettlement);
                    }
                };
            } else {
                g = new Game(files, founding);
            }
            seen.g = g;
            g.run();
            if (schools != null) g.getBuildingManager().setFoundingSchools(schools);
            g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
            g.setRolloverMode(LongPlaytest.ROLLOVER);
            g.getCityMap();
            g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
            g.getExchange().setShortSelling(LongPlaytest.SHORTS);
            g.setFundDial(LongPlaytest.FUND_DIAL);
            LongPlaytest.seedMarket(g, 0);
            LongPlaytest.startAutomaticWorks(g);
            if (seen.roads != null) {
                g.autoBuildProbeForTest = after -> seen.roads.observe(g, after);
            }
            LongPlaytest.villageBuild(g, "House", 40);
            LongPlaytest.villageBuild(g, "Convenience Store", 3);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
            months(seen, 3);
            LongPlaytest.villageBuild(g, "House", 20);
            months(seen, 4);
            LongPlaytest.villageBuild(g, "Convenience Store", 2);
            LongPlaytest.villageBuild(g, "Construction Depot", 1);
            months(seen, 5);
            LongPlaytest.advise(g);
            months(seen, 6);
            LongPlaytest.ensureSchools(g);
            LongPlaytest.childcareWhenNeeded(g);
            int stop = 0;
            while (g.getMonth() < MONTHS) {
                stop++;
                int skip = switch (stop % 6) {
                    case 0 -> 100;
                    case 1 -> 12;
                    case 2 -> 24;
                    case 3 -> 60;
                    case 4 -> 6;
                    default -> 120;
                };
                months(seen, Math.min(skip, LongPlaytest.longestSkip()));
                if (g.getMonth() >= MONTHS) break;
                LongPlaytest.ensureSchools(g);
                LongPlaytest.childcareWhenNeeded(g);
                for (int move = 0; move < LongPlaytest.movesPerLook() && g.getMonth() < MONTHS; move++) {
                    if (LongPlaytest.advise(g) == null) break;
                    months(seen, 1);
                }
                months(seen, 2);
            }
            if (Double.isNaN(seen.gateShare)) weigh(seen);
            return seen;
        } finally {
            LongPlaytest.out = report;
            Recipes.HOMES_1900 = wasHome;
            PopulationManager.APPRENTICES_1900 = wasApprentices;
            System.setOut(real);
        }
    }

    /** Up to n of the player's months (LongPlaytest.runPlayer()), never past MONTHS: the gate weighed at the end of GATE_MONTH, the last arrivals summed. */
    static void months(Seen seen, int n) {
        Game g = seen.g;
        for (int i = 0; i < n && g.getMonth() < MONTHS; i++) {
            LongPlaytest.runPlayer(g, 1);
            if (seen.roads != null) {
                seen.roads.closed(g);
            }
            double[] window = g.getRecipes().payIndicesForSave();
            seen.took.add(window == null ? Double.NaN : window[window.length - 1]);
            seen.windowed.add(window == null ? 0 : window.length);
            seen.after.add(Recipes.homeScaleOfPay(g));
            seen.apprentices += g.getPopulationManager().getLastApprentices();
            if (seen.the1900Way && PopulationManager.APPRENTICES_1900) seen.apprenticesExpected += Math.max(0,
                    g.getCohorts().getPromoted(AgeBand.TEEN) * ArrivalMix.tradeShareAt(g.getMonth())
                            - Math.max(0, g.getEducation().getNewDiplomas()));
            if (g.getMonth() == GATE_MONTH) weigh(seen);
            if (g.getMonth() > MONTHS - QUIET_MONTHS) seen.arrivalsLate += g.getMigration().getLastArrivals();
            if (g.getMonth() > MONTHS - GROWTH_MONTHS) seen.arrivalsGrowing += g.getMigration().getLastArrivals();
            seen.arrivalsAll += g.getMigration().getLastArrivals();
        }
    }

    /** The staffing gate on the exporters' first plant, and the diploma posts it wants. */
    static void weigh(Seen seen) {
        Game g = seen.g;
        Sector s = g.getSectors().byKey(EXPORTER);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(EXPORTER)) {
            if (!t.getName().equals(FIRST_PLANT)) continue;
            Sector.Staffing st = s.staffing(t, 1);
            seen.gateShare = st.share;
            seen.gateDiplomaWanted = st.wanted()[WageBand.DIPLOMA.ordinal()];
            seen.gateDiplomaWorkers = g.getPopulationManager().workforceByBand()[WageBand.DIPLOMA.ordinal()];
        }
    }

    /** The city's posts by wage band, as the playtest's labour trace adds them. */
    static double[] postsByBand(Game g) {
        long[] jobs = g.getPopulationManager().getJobs();
        double[] posts = new double[WageBand.values().length];
        for (JobType j : JobType.values()) posts[WageBand.of(j).ordinal()] += jobs[j.ordinal()];
        return posts;
    }

    /** R1g: the last horse leaves no feed behind on a reused output row (the played city's reload fault). */
    static void lastHorse(Game g) {
        out.println("\n--- 9. the last horse: fitting every farm clears the captive crop ---");
        var farms = g.getSectors().agriculture();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(farms.key())) {
            BuildingsStacks st = g.getBuildingManager().getStack(t);
            if (st != null && t.getEquipment("tractor") != null) st.setUnfitted("tractor", st.getQuantity());
        }
        g.getRecipes().apply(g);
        g.getEquipmentForms().apply(g);
        farms.produceStock(Good.CROPS, null);
        Sector.Output crops = farms.outputRow(Good.CROPS);
        check("fixture: unfitted farms feed their horses from the crop", farms.getHorseShare() > 0 && crops != null && crops.captive > 0,
                crops == null ? "no crop row" : "horse share " + farms.getHorseShare() + ", feed " + crops.captive);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(farms.key())) {
            BuildingsStacks st = g.getBuildingManager().getStack(t);
            if (st != null && t.getEquipment("tractor") != null) st.setUnfitted("tractor", 0);
        }
        g.getRecipes().apply(g);
        g.getEquipmentForms().apply(g);
        check("fixture: every farm now has its tractor, so no crop is captive", farms.getHorseShare() == 0 && !farms.captive(Good.CROPS),
                "horse share " + farms.getHorseShare());
        farms.produceStock(Good.CROPS, null);
        check("the next crop keeps none of the last horse's feed", crops != null && crops.captive == 0,
                crops == null ? "no crop row" : "feed " + crops.captive);
    }

    /** REV-R1gc2-1: gross school leavers cover the quota even when degrees make the diploma band's net flow smaller. */
    static void schoolPlusDegrees() {
        out.println("\n--- 10. school diplomas cover the apprentice quota before degree outflow ---");
        boolean wasApprentices = PopulationManager.APPRENTICES_1900;
        Game[] twins = new Game[2];
        boolean[] seeded = new boolean[4];
        try {
            // A six-month school town, not the long played village. EducationCheck's normal pipeline restore causes the completions.
            PopulationManager.APPRENTICES_1900 = false;
            quietly(() -> { for (int i = 0; i < twins.length; i++) {
                LongPlaytest.resetTheFloat();
                Game g = new Game(GameFiles.scratch("village1900-school-degrees-" + i), LongPlaytest.founding().withUnfitted(true));
                twins[i] = g;
                g.run();
                // EDU3: a 1900 town's high school teaches the year's share of its teens (SchoolAttendance, a tenth), whose diplomas fall under
                // the trade quota (1.10 for 2.17 at m7). This section is the quota's arithmetic against gross diplomas, so its towns teach every
                // teen with a seat, as from 1991 on, and the diplomas cover the quota as they did before EDU3.
                g.getEducation().setAttendance(type -> 1);
                g.getGovernmentInvestor().spend(-900_000_000 * PriceLevel.FACTOR);
                g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
                for (String sector : Sectors.KEYS) g.getBusinessInvestment().holdSector(sector);
                EducationCheck.build(g, "Low-Rise Apartments", 120);
                EducationCheck.build(g, "General Hospital", 3);
                EducationCheck.build(g, "Small Grocery Store", 14);
                EducationCheck.build(g, "Coal Power Plant", 4);
                EducationCheck.build(g, "Water Treatment Plant", 4);
                EducationCheck.build(g, "Paved Road", 60);
                EducationCheck.build(g, "Construction Depot", 6);
                EducationCheck.schools(g);
                g.getEconomyManager().getTaxPolicy().setTuitionScale(0);
                g.simulateMonths(EducationCheck.TOWN_MONTHS - 1);
                EducationCheck.skillsSet(g);
                double leavers = g.getCohorts().get(AgeBand.TEEN) / AgeBand.TEEN.spanMonths();
                seeded[2 * i] = EducationCheck.seeded(g, EducationType.COLLEGE, leavers, 1);
                seeded[2 * i + 1] = EducationCheck.seeded(g, EducationType.UNIVERSITY, leavers, 1);
            } });
            Game g = twins[0], off = twins[1];
            check("fixture: both school towns are founded the 1900 way with the same skilled heads", g.foundedUnfitted() && off.foundedUnfitted()
                    && java.util.Arrays.equals(g.getPopulationManager().getSkilledHeads(), off.getPopulationManager().getSkilledHeads()));
            check("fixture: college and university students are due to finish next month", seeded[0] && seeded[1] && seeded[2] && seeded[3]
                    && g.getEducation().cohortsInFlight(EducationType.COLLEGE)[0] > 0
                    && g.getEducation().cohortsInFlight(EducationType.UNIVERSITY)[0] > 0);
            PopulationManager.APPRENTICES_1900 = true;
            quietly(() -> g.simulateMonths(1));
            PopulationManager.APPRENTICES_1900 = false;
            quietly(() -> off.simulateMonths(1));
            Education school = g.getEducation();
            double gross = school.getNewDiplomas(), net = school.getGraduates()[WageBand.DIPLOMA.ordinal()];
            double degrees = school.getGraduates()[WageBand.COLLEGE.ordinal()] + school.getGraduates()[WageBand.UNIVERSITY.ordinal()];
            double quota = g.getCohorts().getPromoted(AgeBand.TEEN) * ArrivalMix.tradeShareAt(g.getMonth());
            out.printf("   m%d: gross school diplomas %.6f, degree completions %.6f, net diploma movement %.6f, apprentice quota %.6f%n",
                    g.getMonth(), gross, degrees, net, quota);
            check("fixture: gross school diplomas already cover a positive apprentice quota", quota > 0 && gross >= quota);
            check("fixture: college and university completions leave the diploma band and put net movement below the quota",
                    school.getGraduates()[WageBand.COLLEGE.ordinal()] > 0 && school.getGraduates()[WageBand.UNIVERSITY.ordinal()] > 0 && net < quota
                    && Math.abs(gross - net - degrees) < 1e-9 * Math.max(1, degrees));
            check("fixture: both controls have the same gross diplomas and net school/degree flows", off.getEducation().getNewDiplomas() == gross
                    && java.util.Arrays.equals(school.getGraduates(), off.getEducation().getGraduates()));
            check("Game adds no extra trade qualification after the schools cover the quota", g.getPopulationManager().getLastApprentices() == 0,
                    "added " + g.getPopulationManager().getLastApprentices());
            check("the actual Game month keeps the school-only control's skilled heads, including degree outflow",
                    java.util.Arrays.equals(g.getPopulationManager().getSkilledHeads(), off.getPopulationManager().getSkilledHeads()),
                    java.util.Arrays.toString(g.getPopulationManager().getSkilledHeads()) + " against "
                            + java.util.Arrays.toString(off.getPopulationManager().getSkilledHeads()));
        } finally {
            PopulationManager.APPRENTICES_1900 = wasApprentices;
        }
    }

    /** How many buildings of a sector stand. */
    static long standing(Game g, String sector) {
        long n = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(sector)) {
            BuildingsStacks st = g.getBuildingManager().getStack(t);
            if (st != null) n += st.getQuantity();
        }
        return n;
    }
}
