package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;

/**
 * Childcare resized (0.7.71, batch N2): the three childcare centres, the
 * build advice's size that fits the need (BuildAdvice, THE SIZE THAT FITS
 * THE NEED), a city's old daycares kept as their ids' new centres, and the
 * test player's childcare rule.
 *
 * WHY. Jerus: "one city had 5k daycares and 2k residential buildings,
 * hilarious, the numbers children and housing wise make sense ... i think we
 * need to resize those, daycares are childcares and childcares are even
 * bigger." A Home Daycare held 8 children and was the cheapest a place to
 * put up, so the advice ordered them by the hundred - 629 in his city of
 * 24,000, 2,951 in the playtest's at m4,000 with a childcare rule on
 * (runs/fixN2-notes.md). Since 0.7.71 ids 15, 16 and 17 are centres of 80,
 * 220 and 360 places, a place cheaper the bigger, and the advice ranks a
 * living care building by its whole order over the places the need lacks.
 *
 * What this has to prove:
 *   1. THREE CENTRES, A PLACE CHEAPER THE BIGGER: ids 15, 16 and 17 are
 *      childcare, named centres (no "Daycare" left), in rising size; a place
 *      in a bigger one costs less to build all in, to keep, to stand on and to
 *      staff, and costs less to run in a played city; every one keeps between
 *      Ontario's infant and preschool ratios of children to an adult.
 *   2. THE SIZE THAT FITS THE NEED: in a town short of thousands of places
 *      and one short of hundreds the advice's childcare card is the order
 *      whose cost over its life - quote, ground and running (0.7.101, Jerus's
 *      A4; its quote and ground until then) - over the places it will fill
 *      over that life (the places lacking at its projection until then) is
 *      the least of the three, to the bit - short of thousands, not the
 *      Small Childcare Centre; with the gap brought under one small centre's
 *      places, the least count of its centre that closes it (until 0.7.101
 *      the Small Childcare Centres, where a place in one costs more than in
 *      the Large; since then the centre the town fills over its life); and
 *      the card's figure is the advice's own.
 *   3. A CITY'S BUILDINGS KEEP THEIR TYPE: a save holds its childcare by id,
 *      so a city of the old daycares loads as the same count of the ids'
 *      centres, with their places, posts and ground; overbuilt so, the advice
 *      says nothing for childcare and NEEDS YOU does not list it.
 *   4. THE TEST PLAYER'S RULE (-Dplaytest.childcare): where NEEDS YOU lists
 *      childcare it orders the advice's card, building and count; overbuilt,
 *      nothing.
 *   5. THE MAP DRAWS A CENTRE AS CARE: id 15 is no longer drawn as a home;
 *      home care (22) still is.
 *   6. THE PLACES A CITY WANTS AT REAL DEMAND (0.7.139, batch CC1): a baby
 *      wants CareType.CHILDCARE_UNDER_SIX of a place and a child
 *      CHILDCARE_SIX_TO_TWELVE, nobody else any; a pyramid of known bands
 *      wants exactly those places, under a third of the place a head the
 *      rule wanted until then; the founding's nursery is twelve hundred
 *      people's at those weights; the Large Childcare Centres that serve a
 *      known city whole are its places over one centre's, one fewer short;
 *      and NEEDS YOU's childcare row and the model's month read those places
 *      as the demand.
 *
 * WHY 6. Jerus, 2026-10-10, on the map: "real life doesnt have that many
 * like even with the expanded facilities i still check the map and its quite
 * the bit of childcares". Until 0.7.139 childcare wanted a whole place for
 * every child 0 to 12; in Canada 32% of the under-6s are in centre-based care
 * and 18.2% of the 6-to-12s in a before- or after-school programme
 * (CareType.placesPerHead()).
 *
 * Every fixture causes its condition. The fixtures (FS15): founding(), a founded city with its depots and homes stood and
 * no month played, its lack placed by hand (the people's pyramid, their workforce and a year's history), for sections 2
 * and 4, which until FS15 read the lack town() played into; town(), BuildAdviceCheck's short city played three years,
 * for section 3 (saved equal to loaded, its breadth) and for the harnesses that borrow it; a founded city for sections 1
 * and 6; the catalogue alone for section 5.
 */
public class ChildcareCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** Children to an adult in Ontario's infant groups, 3 adults to 10 (O. Reg. 137/15, Schedule 1): the most adults a place any centre here keeps. */
    static final double ONTARIO_INFANTS_PER_ADULT = 10.0 / 3;

    /** ...and in its preschool groups, 1 to 8: the fewest. */
    static final double ONTARIO_PRESCHOOL_PER_ADULT = 8;

    /** The three centres' ids in buildings.json: the Small Childcare Centre, the Childcare Centre and the Large. */
    static final int SMALL = 15, CENTRE = 16, LARGE = 17;

    /** FS15: the places past the founding's a city short of thousands lacks, in Large Childcare Centres: eight, past the five the section asks. */
    static final double THOUSANDS_LARGES = 8;

    /** ...and one short of hundreds: two and a half, past the one it asks. */
    static final double HUNDREDS_LARGES = 2.5;

    /** ...whose population grew by this much over the year before (founding()'s history), so its projection grows. */
    static final double GROWING = 1.3;

    /** The advice's measure for childcare, which the sections here read the need, the site and the card through. */
    static final BuildAdvice.Measure CHILDCARE = BuildAdvice.Measure.care(CareType.CHILDCARE);

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-104s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void bits(String label, double actual, double expected) {
        boolean ok = Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected);
        if (!ok) fails++;
        out.printf("%-104s %s  %s against %s%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static BuildingsTemplate byId(Game g, int id) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getId() == id) return t;
        throw new IllegalStateException("no template with id " + id);
    }

    static BuildingsTemplate template(Game g, String name) {
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(name);
        if (t == null) throw new IllegalStateException("no template named " + name);
        return t;
    }

    static int staff(BuildingsTemplate t) {
        int n = 0;
        for (JobType j : JobType.values()) n += t.getJobs(j);
        return n;
    }

    /**
     * The fixture: BuildAdviceCheck's short city with no daycare of its own -
     * nine hundred houses, its schools, college, university and four medical
     * schools for the posts that bring the people, every sector held - played
     * three years: its children far past the founding's places (calibrated:
     * scratch-n2/h/cc-2.txt). Until 0.7.139 more than a Large Childcare Centre
     * holds; at real demand (CareType's weights) about 194 places wanted
     * against the founding's 49, so section 2 asks four and sixteen times it.
     */
    static Game town(Path root, String name) {
        return town(root, name, 1);
    }

    /**
     * ...with every building `k` times over: at k 4 a city of thousands of
     * children (calibrated: scratch-n2/h/cc-3.txt). Since 0.7.139 k copies of
     * the town as it is built, each on the founders' cash and its own ground,
     * where until then each building was ordered k at once on one cash and one
     * ground, and the dearest of them refused for want of it (the Coal Power
     * Plants, the University and the Medical Schools at k 4; past k 4 the
     * houses too). At real demand (CareType's weights) k 4 is short of
     * hundreds of places, k 16 - some 67,000 people - of thousands
     * (calibrated: scratch-cc1/probe2). At k 1 the town to the bit.
     */
    static Game town(Path root, String name, int k) {
        return town(root, name, k, TOWN_HOUSES);
    }

    /** The Houses a copy of the town stands with (a door holds one household since RES3, so a town of more posts than people has more of them: see the overload below). */
    static final int TOWN_HOUSES = 900;

    /** The site points a month withBuilders() leaves the town's builders past its repairs, at the least: an order's, whatever the next months' repairs take. */
    static final int SPARE_POINTS = 100;

    /**
     * HO1 (2026-12-01): a town whose builders have points for an order past the repairs, for a section that orders in the months after. town() stands depots
     * until they have any; on HO1's path that was 2 points a month, and the repairs had them all the month after. Paid, standing depots, on ground of their own, a month's labour after each.
     */
    static Game withBuilders(Game g) {
        BuildingsTemplate depot = template(g, "Construction Depot");
        LandManager land = g.getLandManager();
        quietly(() -> {
            for (int months = 0; g.getBuildingOutputAtEveryPost() < SPARE_POINTS && months < 12; months++) {
                double cash = g.getCash();
                g.setCashForTest(Math.max(cash, Founding.WEALTHY_CASH));
                land.setOwnedSqFt(land.getOwnedSqFt() + (long) Math.ceil(depot.getLandSqFt()));
                if (g.buildStack(depot, 1, true) != Game.BuildResult.SUCCESS) throw new AssertionError("the fixture could not stand its builders' depot");
                g.setCashForTest(cash);
                g.simulateMonths(1);
            }
        });
        if (g.getBuildingOutputAtEveryPost() < SPARE_POINTS) throw new AssertionError("the fixture's builders have no points to spare after twelve added depots");
        return g;
    }

    /**
     * ...with `houses` Houses in each copy: the town's other buildings are the same, so a caller whose staffed site output
     * needs more people for the same posts (EssentialWorksCheck.professionalDemand, at four copies) asks for more doors.
     */
    static Game town(Path root, String name, int k, int houses) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.run();
            // Its callers (AutoBuildCheck, AuctionCheck, HydroCheck) need a town whose automatic builder orders in its months; on history's dates
            // (R0 to OP1) a 1900 town had no income taxes or wage floor to 1916-1920 and its builder ordered nothing in 24 months. Every lever is
            // open from the founding since OP1, and the defaults are put back before a month (call 17's class).
            // WG2 added the fifth depot when fewer arrivals left four depots below the repairs' work. RES3's typed housing
            // changes that draw again: main's 431 points / 344.05 repairs become 302 / 344.05 with the same standing stock.
            // Five is the starting stock, not a promise of staffed capacity; cause the positive site output below.
            g.getEconomyManager().getTaxPolicy().reset();
            // THE SCHOOLS ARE THE ONES IT BUILDS (EDU2): its callers' shortages of places are of the buildings below, and one calls its school unserved.
            g.getBuildingManager().setFoundingSchools(FoundingSchools.NONE);
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 80_000_000L * k);
            for (Sector s : g.getSectors().all()) g.getBusinessInvestment().holdSector(s.key());
            for (int copy = 0; copy < k; copy++) {
                if (copy > 0) g.setCashForTest(Founding.WEALTHY_CASH);
                for (String[] w : new String[][] {
                        { "Industrial Bakery", "4" }, { "Coal Power Plant", "1" }, { "Water Treatment Plant", "1" },
                        { "Commercial Bank", "1" }, { "Convenience Store", "10" }, { "House", Integer.toString(houses) },
                        { "Elementary School", "1" }, { "Middle School", "1" }, { "High School", "1" },
                        { "Community College", "1" }, { "University", "1" }, { "Medical School", "4" },
                        { "Construction Depot", "5" }, { "Paved Road", "1" }, { "Police Station", "2" },
                        { "Home Care Service", "2" } }) {
                    g.buildStack(template(g, w[0]), Integer.parseInt(w[1]), true);
                }
            }
            g.simulateMonths(36);
            // The callers exercise service orders, so the builders must have points left after repairs. Typed homes change
            // who can move into this town and hence the crews it can staff; another fixed depot count would only hide the cliff
            // until the next population change. Add paid, standing depots and let the actual labour month staff them, stopping
            // only on the site's own capacity gate. Keep the shortages of roads, schools and care that the callers test.
            for (int months = 0; g.getBuildingOutputAtEveryPost() <= 0 && months < 12; months++) {
                g.setCashForTest(Founding.WEALTHY_CASH);
                if (g.buildStack(template(g, "Construction Depot"), 1, true) != Game.BuildResult.SUCCESS)
                    throw new AssertionError("the service-order fixture could not stand its builders' depot");
                g.simulateMonths(1);
            }
            if (g.getBuildingOutputAtEveryPost() <= 0)
                throw new AssertionError("the service-order fixture has no staffed site output after twelve added depots");
            g.setCashForTest(Founding.WEALTHY_CASH);
        });
        return g;
    }

    /**
     * FS15: sections 2's and 4's city, its lack caused. A founded city with the town's five Construction Depots stood by
     * buildStack on the founders' cash and ground, no month played; then the people placed by hand: a settled pyramid
     * (PopulationCohorts.equilibriumShare()) of as many people as want the founding's places and `larges` Large Childcare
     * Centres' more at CareType's weights, the population and its workforce theirs, homes for twice them (room for the
     * projection to grow into: BusinessInvestment.growthFactor() is held to the homes there are), and a year of population
     * history that grew by `growth` (1: flat). Until FS15 these sections read the lack a town played 36 months happened to
     * find (town(), x4 and x16, kept for its borrowers: AutoBuildCheck, AuctionCheck, EssentialWorksCheck, HydroCheck,
     * SaveFileCheck).
     */
    static Game founding(Path root, String name, double larges, double growth) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.run();
            g.getEconomyManager().getTaxPolicy().reset();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 80_000_000L);
            g.buildStack(template(g, "Construction Depot"), 5, true);
            long people = peopleWanting(Healthcare.foundingCapacity(CareType.CHILDCARE) + larges * byId(g, LARGE).getCapacity());
            BuildingsTemplate house = template(g, "House");
            g.buildStack(house, (int) Math.ceil(2.0 * people / house.getCapacity()), true);
            double[] bands = new double[AgeBand.values().length + 2];   // the bands, then the month's births and deaths (none)
            for (AgeBand b : AgeBand.values()) bands[b.ordinal()] = people * PopulationCohorts.equilibriumShare(b);
            g.getCohorts().restore(PopulationCohorts.saveBands(), bands);
            PopulationManager pm = g.getPopulationManager();
            pm.setPopulation(people);
            pm.recomputeWorkforce();
            // The year before, in both the businesses' trend (growthFactor(), the order's projection) and the city's history
            // (BuildAdvice.lifeTrend(), the places an order fills over its life): `growth` over twelve months, ending at them.
            List<Long> history = new ArrayList<>();
            for (int month = 0; month <= 12; month++) history.add(Math.round(people / growth * (1 + (growth - 1) * month / 12.0)));
            g.getBusinessInvestment().restorePopulationHistory(history);
            HistorySave h = g.getHistorySave();
            h.getPopulation().clear();
            h.getMonth().clear();
            for (int month = 0; month <= 12; month++) {
                h.getMonth().add(g.getMonth() - 12 + month);
                h.getPopulation().add(history.get(month));
            }
            g.setCashForTest(Founding.WEALTHY_CASH);
        });
        return g;
    }

    /** The people of a settled pyramid (equilibriumShare()) who want `places` of childcare at CareType's weights. */
    static long peopleWanting(double places) {
        double perHead = 0;
        for (AgeBand b : AgeBand.values()) perHead += PopulationCohorts.equilibriumShare(b) * CareType.CHILDCARE.placesPerHead(b);
        return (long) Math.ceil(places / perHead);
    }

    static CityNeeds.Need need(Game g) {
        return BuildAdvice.needFor(CityNeeds.measure(g, CityNeeds.PLAIN), CHILDCARE);
    }

    static BuildAdvice.Suggestion advice(Game g) {
        CityNeeds.Need need = need(g);
        return need == null ? null
                : BuildAdvice.suggestFor(g, need, CHILDCARE, g.getCash(), g.getLandManager().getAvailableSqFt());
    }

    /** The places the need lacks at a suggestion's own projection: its demand less what is on site. */
    static double lacks(Game g, BuildAdvice.Ahead p) {
        double[] sd = BuildAdvice.supplyDemand(g, CHILDCARE, BuildAdvice.onSite(g, CHILDCARE), p);
        return sd[1] - sd[0];
    }

    /**
     * One centre weighed as suggestFor() weighs it: the advice's own card with the other two centres left out (its skip), so
     * its count at the demand its own order opens to, whether it closes the need, and its plan's figure.
     *
     * WHY (FS15). Until FS15 this was a second copy of the count (0.7.101's): the count today at SLACK, the opening of that
     * count's quote, and the count there, once. HW1 sized an essential measure's order (care is one, AutoBuilder.essential())
     * to the demand its own whole order opens to, the count re-quoted until it stands, at the builder's slack: on a growing
     * town the copy counted at the first lead alone, and on HS1's path the advice's card was Large x5 at 2.4404 a place where
     * the copy weighed the Large at x4 and picked the Childcare Centre x7 (HS1-notes.md, the dry run's reds). The law is the
     * same; the weighing is the model's, called, so no copy is left to part from it.
     */
    record Weighed(BuildingsTemplate t, long count, boolean closes, double per, double net) { }

    static Weighed weigh(Game g, BuildingsTemplate t) {
        Set<BuildingsTemplate> skip = new HashSet<>(g.getBuildingManager().getTemplates());
        skip.remove(t);
        BuildAdvice.Suggestion alone = BuildAdvice.suggestFor(g, need(g), CHILDCARE, g.getCash(),
                g.getLandManager().getAvailableSqFt(), g.getAutoBuilder().getSlack(), skip);
        return alone == null || alone.template() != t ? null
                : new Weighed(t, alone.count(), alone.closes(), alone.pricePerUnit(), alone.value().net());
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("childcarecheck");

        threeCentres(root);
        sizeThatFits(root);
        keepTheirType(root);
        thePlayer(root);
        theMap(root);
        realDemand(root);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ---------------------------------------------------------------- 1 */

    static void threeCentres(Path root) {
        out.println("--- 1. three centres, a place cheaper the bigger ---");
        GameFiles files = new GameFiles(root.resolve("founded"), root.resolve("founded-no-legacy"));
        Game g = new Game(files);
        quietly(() -> { g.run(); g.simulateMonths(24); });
        BuildingsTemplate[] c = { byId(g, SMALL), byId(g, CENTRE), byId(g, LARGE) };
        boolean care = true, named = true;
        for (BuildingsTemplate t : c) {
            care &= t.getCare() == CareType.CHILDCARE && t.getCategory() == BuildingType.HEALTHCARE;
            named &= t.getName().contains("Childcare Centre") && !t.getName().contains("Daycare");
        }
        int daycares = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getName().contains("Daycare")) daycares++;
        assertTrue("ids 15, 16 and 17 are childcare (" + c[0].getName() + ", " + c[1].getName() + ", " + c[2].getName() + ")", care);
        assertTrue("...named centres, and no building in the catalogue is a daycare any more (" + daycares + ")",
                named && daycares == 0);
        assertTrue(String.format("...in rising size: %d, %d, %d places", c[0].getCapacity(), c[1].getCapacity(), c[2].getCapacity()),
                c[0].getCapacity() < c[1].getCapacity() && c[1].getCapacity() < c[2].getCapacity());
        String[] what = { "to build all in (cash and material at the world price)", "to keep (upkeep)", "to stand on (land)",
                "to staff (posts)", "to run in a played city (upkeep and posts at its wages, BuildCard.runningCost())" };
        for (int k = 0; k < what.length; k++) {
            double[] per = new double[3];
            for (int i = 0; i < 3; i++) {
                BuildingsTemplate t = c[i];
                double v = switch (k) {
                    case 0 -> t.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * t.getConstructionMaterials();
                    case 1 -> t.getUpkeep();
                    case 2 -> t.getLandSqFt();
                    case 3 -> staff(t);
                    default -> BuildCard.runningCost(g, t);
                };
                per[i] = v / t.getCapacity();
            }
            assertTrue(String.format("a place costs less %s the bigger the centre: %.4f > %.4f > %.4f", what[k],
                    per[0], per[1], per[2]), per[0] > per[1] && per[1] > per[2]);
        }
        boolean ratios = true;
        StringBuilder said = new StringBuilder();
        for (BuildingsTemplate t : c) {
            double r = t.getCapacity() / (double) staff(t);
            ratios &= r >= ONTARIO_INFANTS_PER_ADULT && r <= ONTARIO_PRESCHOOL_PER_ADULT;
            said.append(String.format(" %.2f", r));
        }
        assertTrue("every centre keeps between Ontario's infant (3:10) and preschool (1:8) ratios: children an adult" + said,
                ratios);
    }

    /* ---------------------------------------------------------------- 2 */

    static void sizeThatFits(Path root) {
        out.println("\n--- 2. the size that fits the need ---");
        BuildAdvice.Suggestion s;

        // Short of thousands (FS15: caused): a founding whose people want eight Large Childcare Centres' places more than
        // the founding's nursery holds, on a flat year. The town sixteen times over, played three years, until FS15 (four
        // times over until 0.7.139, when a child wanted a whole place).
        Game big = founding(root, "short-of-thousands", THOUSANDS_LARGES, 1);
        BuildingsTemplate small = byId(big, SMALL), large = byId(big, LARGE);
        s = advice(big);
        double gap = s == null ? 0 : lacks(big, s.ahead());
        out.printf("      short of thousands: %,d people, %,.0f places wanted; lacks %,.0f at the card's projection%n",
                big.getPopulationManager().getPopulation(), CareType.CHILDCARE.populationServed(big.getCohorts()), gap);
        assertTrue("fixture: the founding short of thousands lacks more places than five Large Childcare Centres hold",
                s != null && gap > 5 * large.getCapacity());
        if (s != null) {
            theLeast(big, s, "short of thousands");
            assertTrue("...and short of thousands it is not the Small Childcare Centre (" + s.count() + " x "
                    + s.template().getName() + ")", s.template() != small);
        }

        // Short of hundreds (FS15: caused): a founding whose people want two and a half Large Childcare Centres' places
        // more, on a year that grew by GROWING: the projection grows past today's lack, so the advice's count is the one
        // that stands at its own order's opening (HW1). The town four times over, played three years, until FS15.
        Game g = founding(root, "short-of-hundreds", HUNDREDS_LARGES, GROWING);
        small = byId(g, SMALL);
        large = byId(g, LARGE);
        s = advice(g);
        gap = s == null ? 0 : lacks(g, s.ahead());
        out.printf("      short of hundreds: %,d people, %,.0f places wanted, %,.0f places staffed; lacks %,.0f at the card's projection"
                        + " (x%.3f)%n", g.getPopulationManager().getPopulation(), CareType.CHILDCARE.populationServed(g.getCohorts()),
                g.getBuildingManager().getStaffedCareCapacity(CareType.CHILDCARE, g.getPopulationManager().getJobFillRate()), gap,
                s == null ? Double.NaN : s.ahead().k());
        assertTrue("fixture: the founding short of hundreds lacks more places than one Large Childcare Centre holds, and its"
                + " projection grows", s != null && gap > large.getCapacity() && s.ahead().k() > 1);
        if (s != null) theLeast(g, s, "short of hundreds");

        // Short of a few: standing centres added to the town - Large while what it lacks today
        // (the advice's own test, opening(0)) is more than two of them, then small ones - until
        // that is no more than one small centre's places.
        int guard = 0;
        while (guard++ < 400) {
            double l = lacks(g, BuildAdvice.opening(g, 0));
            if (l <= BuildAdvice.unit(g, CHILDCARE, small)) break;
            BuildingsTemplate add = l > 2 * BuildAdvice.unit(g, CHILDCARE, large) ? large : small;
            quietly(() -> g.buildStack(add, 1, true));
        }
        double today = lacks(g, BuildAdvice.opening(g, 0));
        assertTrue(String.format("fixture: what it lacks today brought under one small centre's places (%.1f of %.1f)", today,
                BuildAdvice.unit(g, CHILDCARE, small)), today > 0 && today <= BuildAdvice.unit(g, CHILDCARE, small));
        BuildAdvice.Suggestion one = advice(g);
        assertTrue("...where the advice still orders", one != null);
        if (one != null) {
            theLeast(g, one, "short of a few");
            double l = lacks(g, one.ahead()), unit = BuildAdvice.unit(g, CHILDCARE, one.template());
            assertTrue(String.format("...and short of a few, the least count of its centre that closes it (%d x %s for %.1f lacking"
                    + " at %.1f each) - the Small Childcare Centre until 0.7.101, when the places past the gap were idle for good;"
                    + " since then the one the town fills over its life on its own trend", one.count(), one.template().getName(), l,
                    unit), one.count() * unit >= l && (one.count() - 1) * unit < l);
            double landLeft = g.getLandManager().getAvailableSqFt();
            double perSmall = (g.quoteBuild(small, 1).total + BuildAdvice.landValue(g, small.getLandSqFt(), landLeft))
                    / BuildAdvice.unit(g, CHILDCARE, small);
            double perLarge = (g.quoteBuild(large, 1).total + BuildAdvice.landValue(g, large.getLandSqFt(), landLeft))
                    / BuildAdvice.unit(g, CHILDCARE, large);
            out.printf("      a place in one, quote and ground (the rule before 0.7.71): Small %,.4f, Large %,.4f%n",
                    perSmall, perLarge);
            BuildCard.Group group = BuildCard.groups(g, BuildAdvice.HEALTHCARE, CHILDCARE).get(0);
            assertTrue("Build's childcare page shows the three centres", group.cards().size() == 3);
        }
    }

    /**
     * The suggestion is the centre whose order over its life over the places it will fill is the least (0.7.101; its order
     * over the places lacking until then), one that closes the need before one that cannot (the advice's tier), each centre
     * weighed alone; and the card's figure is its plan's, recomputed here through WorksValue at the card's count, to the bit.
     */
    static void theLeast(Game g, BuildAdvice.Suggestion s, String when) {
        Weighed best = null;
        StringBuilder said = new StringBuilder();
        boolean all = true;
        for (int id : new int[] { SMALL, CENTRE, LARGE }) {
            Weighed w = weigh(g, byId(g, id));
            if (w == null) { all = false; said.append(" [" + byId(g, id).getName() + ": no card]"); continue; }
            said.append(String.format(" [%s: %d%s, %,.4f a place filled over its life, net %,.4f]", w.t().getName(), w.count(),
                    w.closes() ? "" : " (does not close)", w.per(), w.net()));
            if (best == null || (w.closes() && !best.closes()) || (w.closes() == best.closes() && w.net() < best.net())) best = w;
        }
        out.printf("     %s:%s%n", when, said);
        out.printf("     %s: the advice's card %d x %s, %,.4f a place, net %,.4f%n", when, s.count(), s.template().getName(),
                s.pricePerUnit(), s.value().net());
        assertTrue("fixture: each of the three centres alone has a card (" + when + ")", all);
        assertTrue("the centre's whole plan has the least net present value, including running, land and physical losses ("
                + when + ")", best != null && s.template() == best.t() && s.count() == best.count());
        WorksValue.Value value = WorksValue.of(g, CHILDCARE, BuildAdvice.onSite(g, CHILDCARE), s.template(), s.count(),
                g.getLandManager().getAvailableSqFt(), g.getCash());
        bits("...its figure is that, recomputed here, to the bit", s.pricePerUnit(), value.perUsed());
    }

    /* ---------------------------------------------------------------- 3 */

    static void keepTheirType(Path root) throws Exception {
        out.println("\n--- 3. a city's buildings keep their type ---");
        Game g = town(root, "kept");
        BuildingsTemplate small = byId(g, SMALL);
        double kids = CareType.CHILDCARE.populationServed(g.getCohorts());
        // As many of id 15 as Jerus's city held of it per child (629 for 6,845): eight times the places they needed
        // when a child wanted a whole one, and since 0.7.139 (CareType's weights) about thirty times the places wanted.
        double heads = g.getCohorts().get(AgeBand.BABY) + g.getCohorts().get(AgeBand.CHILD);
        int n = (int) Math.ceil(heads * 629 / 6845.0);
        quietly(() -> g.buildStack(small, n, true));
        double founding = Healthcare.foundingCapacity(CareType.CHILDCARE);
        quietly(() -> g.saveGame(10, "childcarecheck"));
        GameFiles files = g.getGameFiles();
        JsonObject saved = JsonParser.parseString(Files.readString(files.saveFile(10), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonArray held = saved.getAsJsonArray("buildings");
        assertTrue("a save holds the city's buildings by id: index 15 holds " + n, held.size() > SMALL
                && held.get(SMALL).getAsInt() == n);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        BuildingManager bm = back.getBuildingManager();
        assertTrue("...and loads as that many of id 15, the Small Childcare Centre", bm.getQuantity(SMALL) == n
                && byId(back, SMALL).getName().equals("Small Childcare Centre"));
        bits("...with its places: the founding's and " + n + " x " + small.getCapacity(),
                bm.getCareCapacity(CareType.CHILDCARE), founding + n * (double) small.getCapacity());
        long posts = bm.getJobArrayPerCategory(BuildingType.HEALTHCARE)[JobType.NO_DIPLOMA.ordinal()];
        long others = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.getCategory() == BuildingType.HEALTHCARE && t.getId() != SMALL) {
                others += (long) bm.getQuantity(t.getId()) * t.getJobs(JobType.NO_DIPLOMA);
            }
        }
        assertTrue("...its posts: " + n + " x " + small.getJobs(JobType.NO_DIPLOMA) + " unskilled",
                posts - others == (long) n * small.getJobs(JobType.NO_DIPLOMA));
        double ground = 0;
        for (BuildingsTemplate t : bm.getTemplates()) ground += bm.getQuantity(t.getId()) * (double) t.getLandSqFt();
        assertTrue(String.format("...and its ground in the city's: %,.0f sq ft of %,.0f", n * (double) small.getLandSqFt(), ground),
                ground >= n * (double) small.getLandSqFt());
        List<CityNeeds.Need> all = CityNeeds.measure(back, CityNeeds.PLAIN);
        CityNeeds.Need need = BuildAdvice.needFor(all, CHILDCARE);
        assertTrue(String.format("fixture: overbuilt - %,.0f places for %,.0f wanted (%,.0f babies and children)",
                bm.getCareCapacity(CareType.CHILDCARE), kids, heads), bm.getCareCapacity(CareType.CHILDCARE) > 4 * kids);
        assertTrue("overbuilt so, the advice says nothing for childcare", need == null
                || BuildAdvice.suggestFor(back, need, CHILDCARE, back.getCash(), back.getLandManager().getAvailableSqFt()) == null);
        boolean listed = false;
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(back, all)) listed |= s.measure().equals(CHILDCARE);
        assertTrue("...nor does the overview, and NEEDS YOU does not list childcare",
                !listed && (need == null || !CityNeeds.biting(all).contains(need)));
    }

    /* ---------------------------------------------------------------- 4 */

    static void thePlayer(Path root) {
        out.println("\n--- 4. the test player's rule (-Dplaytest.childcare) ---");
        // FS15: the lack placed by hand on a founding (founding()), where until FS15 the town played three years found it.
        Game g = founding(root, "player", HUNDREDS_LARGES, 1);
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        CityNeeds.Need need = BuildAdvice.needFor(all, CHILDCARE);
        assertTrue("fixture: NEEDS YOU lists the town's childcare", need != null && CityNeeds.biting(all).contains(need));
        BuildAdvice.Suggestion card = advice(g);
        long[] before = new long[3];
        for (int i = 0; i < 3; i++) {
            BuildingsStacks st = g.getBuildingManager().getStack(byId(g, SMALL + i));
            before[i] = st == null ? 0 : st.getUnderConstruction();
        }
        BuildAdvice.Suggestion[] placed = new BuildAdvice.Suggestion[1];
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        quietly(() -> placed[0] = LongPlaytest.orderChildcare(g));
        assertTrue("it orders the advice's card", placed[0] != null && card != null
                && placed[0].template() == card.template() && placed[0].count() == card.count());
        if (placed[0] != null) {
            BuildingsStacks st = g.getBuildingManager().getStack(placed[0].template());
            int i = placed[0].template().getId() - SMALL;
            assertTrue("...and that is what went on site: " + placed[0].count() + " x " + placed[0].template().getName(),
                    st != null && st.getUnderConstruction() - before[i] == placed[0].count());
        }
        // ...and its full twin: the same founding with twice the places it wants and two Large Childcare Centres more stood by buildStack.
        Game full = founding(root, "player-full", HUNDREDS_LARGES, 1);
        int kids = (int) CareType.CHILDCARE.populationServed(full.getCohorts());
        quietly(() -> full.buildStack(byId(full, LARGE), kids / byId(full, LARGE).getCapacity() * 2 + 2, true));
        BuildAdvice.Suggestion[] none = new BuildAdvice.Suggestion[1];
        quietly(() -> none[0] = LongPlaytest.orderChildcare(full));
        LongPlaytest.out = was;
        long site = 0;
        for (int id : new int[] { SMALL, CENTRE, LARGE }) {
            BuildingsStacks st = full.getBuildingManager().getStack(byId(full, id));
            site += st == null ? 0 : st.getUnderConstruction();
        }
        assertTrue("overbuilt, it orders nothing", none[0] == null && site == 0);
    }

    /* ---------------------------------------------------------------- 5 */

    static void theMap(Path root) {
        out.println("\n--- 5. the map draws a centre as care ---");
        BuildingManager bm = new BuildingManager();
        bm.initializeTemplates();
        BuildingsTemplate small = null, home = null;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.getId() == SMALL) small = t;
            if (t.getId() == 22) home = t;
        }
        assertTrue("id 15 is drawn as care, not as a home", small != null
                && BuildingVisual.of(small).cls() == BuildingVisual.classOf(BuildingType.HEALTHCARE)
                && BuildingVisual.of(small).cls() != BuildingVisual.HOME);
        assertTrue("...and home care (22) still as a home", home != null && BuildingVisual.of(home).cls() == BuildingVisual.HOME);
    }

    /* ---------------------------------------------------------------- 6 */

    static void realDemand(Path root) {
        out.println("\n--- 6. the places a city wants at real demand (0.7.139) ---");
        double under = CareType.CHILDCARE_UNDER_SIX, over = CareType.CHILDCARE_SIX_TO_TWELVE;
        bits("a baby wants the share of under-6s in centre-based care of a place",
                CareType.CHILDCARE.placesPerHead(AgeBand.BABY), under);
        bits("...a child the share of 6-to-12s in a before- or after-school programme",
                CareType.CHILDCARE.placesPerHead(AgeBand.CHILD), over);
        boolean nobodyElse = true;
        for (AgeBand b : AgeBand.values()) {
            if (b != AgeBand.BABY && b != AgeBand.CHILD) nobodyElse &= CareType.CHILDCARE.placesPerHead(b) == 0;
        }
        assertTrue("...and nobody else any", nobodyElse);
        assertTrue(String.format("...each a share of a place, a child's less than a baby's (%.3f, %.3f)", under, over),
                0 < over && over < under && under < 1);
        assertTrue("childcare counts places, as senior care does, and general care heads",
                CareType.CHILDCARE.countsPlaces() && CareType.SENIOR.countsPlaces() && !CareType.GENERAL.countsPlaces());

        // A pyramid of known bands: 4,000 babies and 5,000 children in a city of 48,500.
        double babies = 4_000, children = 5_000;
        double[] bands = { babies, children, 3_000, 30_000, 5_000, 1_500, 0, 0, 0 };
        PopulationCohorts p = new PopulationCohorts();
        p.restore(PopulationCohorts.saveBands(), bands);
        assertTrue("fixture: the pyramid holds its 4,000 babies and 5,000 children",
                p.get(AgeBand.BABY) == babies && p.get(AgeBand.CHILD) == children);
        double wanted = CareType.CHILDCARE.populationServed(p);
        bits("a city of 4,000 babies and 5,000 children wants their places at those weights", wanted,
                babies * under + children * over);
        assertTrue(String.format("...%,.0f places, under a third of the %,.0f a place a head wanted until 0.7.139",
                wanted, babies + children), wanted < (babies + children) / 3);

        double founding = Healthcare.foundingCapacity(CareType.CHILDCARE);
        bits("the founding's nursery is twelve hundred people's babies and children at those weights", founding,
                Healthcare.FOUNDING_CITY * (PopulationCohorts.equilibriumShare(AgeBand.BABY) * under
                        + PopulationCohorts.equilibriumShare(AgeBand.CHILD) * over));

        // Its centres: the Large Childcare Centres that serve it whole, on the founding's places.
        BuildingManager bm = new BuildingManager();
        quietly(bm::initializeTemplates);
        BuildingsTemplate large = null;
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getId() == LARGE) large = t;
        if (large == null) { assertTrue("fixture: the catalogue has the Large Childcare Centre", false); return; }
        int n = (int) Math.ceil((wanted - founding) / large.getCapacity());
        bm.addStack(large, n - 1, true);
        double shortOne = Health.coverageOf(bm.getCareCapacity(CareType.CHILDCARE), wanted);
        bm.addStack(large, 1, true);
        double whole = Health.coverageOf(bm.getCareCapacity(CareType.CHILDCARE), wanted);
        assertTrue(String.format("%d Large Childcare Centres serve it whole (%.1f%%), and %d do not (%.1f%%)", n, whole * 100,
                n - 1, shortOne * 100), whole == 1 && shortOne < 1);
        double headRule = Health.coverageOf(bm.getCareCapacity(CareType.CHILDCARE), babies + children);
        assertTrue(String.format("...where a place a head, the same %d would have served %.1f%% of its babies and children",
                n, headRule * 100), headRule < 1.0 / 3);

        // NEEDS YOU and the month read those places: a founded city with that pyramid.
        GameFiles files = new GameFiles(root.resolve("demand"), root.resolve("demand-no-legacy"));
        Game g = new Game(files);
        quietly(g::run);
        g.getCohorts().restore(PopulationCohorts.saveBands(), bands);
        CityNeeds.Need need = need(g);
        assertTrue("fixture: NEEDS YOU has a childcare row for the city", need != null);
        if (need != null) bits("NEEDS YOU's childcare row wants those places", need.b(), wanted);
        double[] fill = g.getPopulationManager().getJobFillRate();
        double staffed = g.getBuildingManager().getStaffedCareCapacity(CareType.CHILDCARE, fill);
        quietly(() -> g.simulateMonths(1));
        double afford = g.getHealthcare().getAffordability(CareType.CHILDCARE);
        bits("...and the month's coverage is its places over them, times the share who can pay",
                g.getHealthcare().getCoverage(CareType.CHILDCARE), Health.coverageOf(staffed, wanted) * afford);
    }
}
