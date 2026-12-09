package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.CementConcrete;
import ham.citybuildersim.sectors.Freight;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.Retail;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The farm's horses, the factory's steam, road freight's horse and wagon and the homes' lamp oil and coal, as forms a share of a sector or of the homes runs.
 *
 * WHAT THIS HAS TO PROVE (R0c, 2026-11-05; research-1900 section 4). The mechanics are SHARES, 0 to 1, of a sector that runs the 1900 way
 * (Agriculture.setHorseShare(), Sector.setSteamShare(), Haulage.setHorseShare()) or of the homes (HomeFuel.setLampShare(), setCoalShare()); R1 and
 * R0e will set them and nothing sets them in a played city yet, so what is checkable is that off the month is today's and that on each does what it says:
 *
 *   1. AT 0 THE MONTH IS TODAY'S, to the bit: two twin cities, one with every share set to 0 on every sector every month (Haulage's
 *      included), agree on the treasury, every sector's books, Haulage's fleet and quote and the city's power demand for twelve months, and
 *      the shares never put a good on a sector's list
 *   2. THE HORSES EAT THE FARM'S OWN CROP: captive, the horse share of HORSE_FEED_SHARE of what the farms made at the rate; no crop is bought
 *      or sold between the farm and itself, and the market saw the harvest less the feed
 *   3. THE HORSE FARM NEEDS MORE HANDS: its posts per tier, the payroll at full staffing and the posts the labour market is offered all
 *      read the horse posts alike
 *   4. STEAM TAKES THE FACTORY OFF THE GRID: its draw, its bill and the city's demand fall by the share, its coal need rises by the
 *      coal the engine burns for it, and the coal is bought at the rate
 *   5. A WORKS THAT ALREADY BURNS COAL ADDS THE STEAM COAL TO IT
 *   6. THE MONEY ADDS UP, with both forms on every sector, every month
 *   7. THE CARTS BURN NO DIESEL AND EAT CROPS: in a city whose bulk Haulage carries, at a horse share of 1 the trucks draw no diesel and the
 *      teams' feed is carried / TONNES_A_TEAM_MONTH teams x HORSES_A_TEAM x HORSE_FEED_TONNES_A_MONTH tonnes of crops, drawn on Freight's books
 *      from the farms or the world; at one half the diesel and the feed are each half a tonne's
 *   8. THE CARTERS ARE POSTS AND ARE PAID: the NO_DIPLOMA posts Freight offers, the city counts and the labour market fills rise by
 *      round(need / TONNES_A_TEAM_MONTH x CARTERS_A_TEAM), Haulage's payroll is the larger by their wages and the Rail division's is not
 *   9. A HORSE CITY BUYS FEWER TRUCKS: at 1 none are bought or held, at one half about half the twin's
 *  10. THE QUOTE PRICES THE HORSE: estimate() is the blend of today's and the teams' (feed and carters over a team's tonnes), and the
 *      reprice with a history is finite, positive and covers the feed and the carters
 *  11. THE MONEY ADDS UP, with the carts carrying every bulk tonne, every month
 *  12. A LAMP-LIT HOME BUYS LAMP OIL: with the lamp share at 1 the JET Retail sold to the households is the homes x LAMP_OIL_LITRES_A_HOME_MONTH,
 *      drawn on its books and sold at the pump's rule on its own wholesale with no fuel duty, and the bill is the sale's value exactly; at one
 *      half the litres a home are half
 *  13. A STOVE-HEATED HOME BUYS COAL: the same with the coal share, THERMAL_COAL the homes x COAL_TONNES_A_HOME_MONTH, the world's part the
 *      bill's imported part, and the city's own stock drawn before the world's
 *  14. THE HOUSEHOLDS PAY IT: with both shares at 1 their expenses rise by the bill over a twin with both at 0, the rows pay it by their
 *      doors (the orphans and prisoners none), it is in the waterfall the cells are settled by and the cells' fixed bills rise by it; with
 *      the shares back to 0 it is gone
 *  15. THE MONEY ADDS UP, with the homes buying lamp oil and coal every month
 *
 * Every fixture CAUSES its condition: the shares are set, and the sector asked is one with buildings standing that draw power (or, for 7 to
 * 11, a city with a bulk chain at home and trade both ways: HaulageCheck.base(); for 12 to 15, a town with homes and a grocery, the lamp and
 * coal shares set before the month). The figures are asserted against the model's own constants (HORSE_FEED_SHARE, HORSE_POSTS_FACTOR,
 * STEAM_COAL_KG_A_KWH, HydroSites.KWH_PER_UNIT, Haulage.HORSES_A_TEAM, HORSE_FEED_TONNES_A_MONTH, TONNES_A_TEAM_MONTH, CARTERS_A_TEAM,
 * HomeFuel.LAMP_OIL_LITRES_A_HOME_MONTH, COAL_TONNES_A_HOME_MONTH, Retail.pumpPrice()) and its own getters, never numbers copied from the brief.
 */
public class Forms1900Check {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-96s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail == null ? "" : "  " + detail);
    }

    static void check(String label, boolean ok) { check(label, ok, null); }

    /** A figure against the model's, to a relative tolerance (and an absolute floor for a figure that is nothing). */
    static void near(String label, double actual, double expected, double rel) {
        boolean ok = Math.abs(actual - expected) <= rel * Math.max(Math.abs(expected), 1e-12) + 1e-12;
        check(label, ok, String.format("%.9g != %.9g", actual, expected));
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static void play(Game g, int months) {
        quietly(() -> g.simulateMonths(months));
    }

    /** The months a fixture city is played before anything is asked of it, so its farms and bakeries are running. */
    static final int SETTLE = 6;

    /** The months the twin cities are compared over, and the money audit is held over. */
    static final int MONTHS = 12;

    /** A town with farms for the horses and bakeries for the steam: roads, homes, groceries, power and water, the farms and the ovens standing at once. */
    static Game town(String label) {
        return town(label, SETTLE);
    }

    /** The same town at a named month, for checks that must observe counts before a retirement (RT2). */
    static Game town(String label, int settle) {
        Game g = new Game(GameFiles.scratch(label));
        quietly(() -> {
            g.run();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
            BuildingManager b = g.getBuildingManager();
            g.buildStack(b.getTemplateByName("Gravel Road"), 6, true);
            g.buildStack(b.getTemplateByName("House"), 400, true);
            g.buildStack(b.getTemplateByName("Small Grocery Store"), 4, true);
            g.buildStack(b.getTemplateByName("Mixed Farm"), 2, true);
            g.buildStack(b.getTemplateByName("Grain Farm"), 1, true);
            g.buildStack(b.getTemplateByName("Industrial Bakery"), 2, true);
            g.buildStack(b.getTemplateByName("Bakery"), 2, true);
            g.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            g.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            MaterialsCheck.handWorkers(g);
            g.simulateMonths(settle);
        });
        return g;
    }

    /** Every figure the twins are compared on, with its name: the treasury, the city's power demand, and each sector's books and rate. */
    static void snapshot(Game g, List<String> names, List<Double> values) {
        names.add("treasury");
        values.add(g.getCash());
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        names.add("power demand");
        values.add(u.getConsumption());
        names.add("power billed draw");
        values.add(u.getBilledElectricityDraw());
        names.add("energy ratio");
        values.add(u.getEnergyRatio());
        for (Sector s : g.getSectors().all()) {
            Sector.Statement st = s.statement();
            names.add(s.key() + " revenue");
            values.add(st.revenue);
            names.add(s.key() + " inputs");
            values.add(st.inputs);
            names.add(s.key() + " payroll");
            values.add(st.payroll);
            names.add(s.key() + " electricity");
            values.add(st.electricity);
            names.add(s.key() + " operating rate");
            values.add(s.getOperatingRate());
            names.add(s.key() + " grid draw");
            values.add(s.getGridDraw());
            names.add(s.key() + " coal at capacity");
            values.add(s.getInputAtCapacity(Good.THERMAL_COAL));
            names.add(s.key() + " crops at capacity");
            values.add(s.getInputAtCapacity(Good.CROPS));
            names.add(s.key() + " posts offered");
            values.add((double) s.getPostsOffered());
        }
        // ...and Freight's trucks: the fleet, what it carried, the share it was dealt, the quote and the posts' payroll (the horse form, R0c).
        Freight freight = g.getSectors().freight();
        Haulage haulage = freight.haulage();
        names.add("trucks");
        values.add(haulage.trucks());
        names.add("haulage carried");
        values.add(haulage.getCarried());
        names.add("haulage diesel");
        values.add(haulage.getDiesel());
        names.add("haulage share");
        values.add(haulage.getShare());
        names.add("haulage quote");
        values.add(haulage.getQuote());
        names.add("haulage payroll");
        values.add(freight.haulagePayroll());
        names.add("rail payroll");
        values.add(freight.railPayroll());
        // ...and the homes' lamp oil and coal (the home form, R0c): what the shops sold, what the households were charged, and their expenses.
        Retail retail = g.getSectors().retail();
        HouseholdAccounts books = g.getHouseholds();
        names.add("retail JET sold");
        values.add(unitsSold(retail, Good.JET));
        names.add("retail THERMAL_COAL sold");
        values.add(unitsSold(retail, Good.THERMAL_COAL));
        names.add("home fuel bill held");
        values.add(g.getHomeFuel().getBill());
        names.add("households home fuel");
        values.add(books.getHomeFuel());
        names.add("households spending");
        values.add(books.getSpending());
        names.add("households net saving");
        values.add(books.getNetSaving());
    }

    /** The first figure two cities do not agree on, to the bit, or null for none. */
    static String firstDifference(Game a, Game b) {
        List<String> names = new ArrayList<>(), namesB = new ArrayList<>();
        List<Double> x = new ArrayList<>(), y = new ArrayList<>();
        snapshot(a, names, x);
        snapshot(b, namesB, y);
        if (x.size() != y.size()) return "the snapshots differ in length";
        for (int i = 0; i < x.size(); i++) {
            if (Double.doubleToLongBits(x.get(i)) != Double.doubleToLongBits(y.get(i))) {
                return String.format("%s: %s != %s", names.get(i), x.get(i), y.get(i));
            }
        }
        return null;
    }

    /** What a city's posts are, per job type, as the labour market is offered them. */
    static long[] cityPosts(Game g) { return g.getBuildingManager().getTotalJobs(); }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());

        Game a = town("forms1900-a");
        Game b = town("forms1900-b");
        sectionOne(a, b);
        sectionTwoAndThree(a, b);
        Game c = town("forms1900-c");
        sectionFour(c);
        sectionFive();
        sectionSix(c, a);
        sectionsSevenToEleven();
        sectionTwelve();
        sectionThirteen();
        sectionFourteen();
        sectionFifteen();

        out.println(fails == 0 ? "\nAll Forms1900Check assertions passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ 1. at 0 the month is today's ============================ */

    static void sectionOne(Game a, Game b) {
        out.println("--- 1. at 0 the month is today's: twin cities, one with every share set to 0 each month, agree to the bit ---");
        Agriculture agriB = b.getSectors().agriculture();
        check("fixture: the farms stand and run", agriB.getCapacity(Good.CROPS) > 0 && agriB.getOperatingRate() > 0,
                String.format("capacity %.1f, rate %.3f", agriB.getCapacity(Good.CROPS), agriB.getOperatingRate()));
        check("fixture: the bakeries stand and draw power", b.getSectors().industry().getPowerDrawn() > 0);
        check("fixture: the twins start equal", firstDifference(a, b) == null, firstDifference(a, b));
        check("a city that never sets a share has the farms as no buyer of crops", !a.getSectors().agriculture().isUser(Good.CROPS)
                && !a.getSectors().agriculture().captive(Good.CROPS));
        String diverged = null;
        int month = 0;
        for (int m = 1; m <= MONTHS && diverged == null; m++) {
            agriB.setHorseShare(0);
            b.getSectors().freight().haulage().setHorseShare(0);
            for (Sector s : b.getSectors().all()) s.setSteamShare(0);
            b.getHomeFuel().setLampShare(0);
            b.getHomeFuel().setCoalShare(0);
            play(a, 1);
            play(b, 1);
            month = m;
            diverged = firstDifference(a, b);
        }
        check("...and for " + MONTHS + " months the treasury, every sector's books, Freight's trucks and quote and the city's power demand agree to the bit",
                diverged == null, "month " + month + ", " + diverged);
        boolean listed = true;
        for (Sector s : b.getSectors().all()) listed &= s.goodsUsed().equals(a.getSectors().byKey(s.key()).goodsUsed());
        check("...and a share of 0 puts no good on any sector's list of inputs", listed && !agriB.isUser(Good.CROPS));
        boolean untouched = true;
        for (Game g : new Game[] { a, b }) {
            Retail r = g.getSectors().retail();
            untouched &= !g.getHomeFuel().isOn() && !g.getHomeFuel().hasSale() && g.getHouseholds().getHomeFuel() == 0
                    && r.outputRow(Good.JET) == null && r.outputRow(Good.THERMAL_COAL) == null
                    && r.inputRow(Good.JET) == null && r.inputRow(Good.THERMAL_COAL) == null;
        }
        check("...and the homes' lamp oil and coal at 0 draw, book and tell nothing: no JET or coal on Retail's books, no sale held, no home fuel line on the households'",
                untouched);
    }

    /* ============================ 2 and 3. the horses ============================ */

    /** Turns the twins into a horse farm at share 1 and one at half, and plays the month. */
    static void sectionTwoAndThree(Game a, Game b) {
        out.println("\n--- 2. the horses eat the farm's own crop, captive: the market sees the harvest less the feed ---");
        Agriculture full = a.getSectors().agriculture(), half = b.getSectors().agriculture();
        long[] base = a.getBuildingManager().getJobArrayBySector(full.key());
        long[] cityBase = cityPosts(a);
        String same = firstDifference(a, b);
        check("fixture: the twins are still equal, so the two shares are the only difference", same == null, same);

        full.setHorseShare(1);
        half.setHorseShare(0.5);
        check("a farm run on horses uses crops, and feeds itself first", full.isUser(Good.CROPS) && full.captive(Good.CROPS));
        long[] cityHorse = cityPosts(a);
        boolean cityAtStart = true;
        for (int i = 0; i < base.length; i++) cityAtStart &= cityHorse[i] - cityBase[i] == Math.round(base[i] * Agriculture.HORSE_POSTS_FACTOR) - base[i];
        check("the city's own count of posts, as the labour market is offered them, rises by the horse posts at once", cityAtStart);
        long[] farmPosts = full.postsPerTier();
        double feedAtCapacity = full.getHorseFeedAtCapacity();
        near("the crop need at nameplate is HORSE_FEED_SHARE of what the farms can make", feedAtCapacity,
                Agriculture.HORSE_FEED_SHARE * full.getCapacity(Good.CROPS), 1e-9);
        near("...the farms' crop need as the market reads it, getInputAtCapacity()", full.getInputAtCapacity(Good.CROPS), feedAtCapacity, 1e-9);
        near("at a share of one half the need at nameplate is half", half.getHorseFeedAtCapacity(), feedAtCapacity / 2, 1e-9);

        play(a, 1);
        play(b, 1);
        Sector.Output rowFull = full.outputRow(Good.CROPS), rowHalf = half.outputRow(Good.CROPS);
        check("fixture: the farms made crops in the month", rowFull != null && rowHalf != null && rowFull.capacity > 0 && rowHalf.capacity > 0);
        if (rowFull != null && rowHalf != null) {
            double madeFull = rowFull.produced + rowFull.exportBound + rowFull.idled + rowFull.captive;
            double madeHalf = rowHalf.produced + rowHalf.exportBound + rowHalf.idled + rowHalf.captive;
            check("fixture: the harvest is what the farms make at the rate", madeFull > 0 && madeHalf > 0);
            near("share 1: the captive crop is HORSE_FEED_SHARE of the harvest made at the rate", rowFull.captive,
                    Agriculture.HORSE_FEED_SHARE * madeFull, 1e-9);
            near("share 0.5: it is half of that share", rowHalf.captive, 0.5 * Agriculture.HORSE_FEED_SHARE * madeHalf, 1e-9);
            near("...so the feed at half the horses is half the feed per tonne harvested", rowHalf.captive / madeHalf,
                    0.5 * rowFull.captive / madeFull, 1e-9);
            near("the market saw the harvest less the feed: what the farms made for the shed, the ship and left idle is the rest",
                    rowFull.produced + rowFull.exportBound + rowFull.idled, madeFull - rowFull.captive, 1e-9);
        }
        check("no crop is bought by the farms: nothing at home, nothing from the world",
                full.unitsBoughtLocal(Good.CROPS) == 0 && full.unitsImported(Good.CROPS) == 0
                        && half.unitsBoughtLocal(Good.CROPS) == 0 && half.unitsImported(Good.CROPS) == 0);
        check("...and they bid for none: the feed is their own", full.inputRow(Good.CROPS) == null || full.inputRow(Good.CROPS).bid == 0);
        play(a, 1);
        play(b, 1);
        Sector.Split boughtCrops = full.statement().bought.get(Good.CROPS);
        check("...and the month's statement books no purchase of crops against the farms", boughtCrops == null || boughtCrops.total() == 0,
                boughtCrops == null ? null : String.format("%.1f", boughtCrops.total()));

        out.println("\n--- 3. the horse farm needs more hands: the posts, the payroll at full staffing and the labour market read them alike ---");
        check("fixture: the farms have posts to multiply", total(base) > 0);
        boolean exact = true, more = false;
        StringBuilder wrong = new StringBuilder();
        for (int i = 0; i < base.length; i++) {
            long want = Math.round(base[i] * Agriculture.HORSE_POSTS_FACTOR);
            if (farmPosts[i] != want) { exact = false; wrong.append(String.format(" tier %d: %d != %d", i, farmPosts[i], want)); }
            more |= want > base[i];
        }
        check("a horse farm's posts per tier at share 1 are the buildings' times HORSE_POSTS_FACTOR, rounded", exact, wrong.toString());
        check("...and there are more of them", more);
        long[] cityNow = cityPosts(a);
        full.setHorseShare(0);
        long[] atZero = full.postsPerTier();
        long[] cityAtZero = cityPosts(a);
        full.setHorseShare(1);
        long[] liveBase = a.getBuildingManager().getJobArrayBySector(full.key());
        check("at a share of 0 the posts per tier are the buildings' own, untouched", java.util.Arrays.equals(atZero, liveBase));
        boolean cityAgrees = true;
        for (int i = 0; i < cityNow.length; i++) {
            cityAgrees &= cityNow[i] - cityAtZero[i] == Math.round(liveBase[i] * Agriculture.HORSE_POSTS_FACTOR) - liveBase[i];
        }
        check("...and after the months the same extra posts, tier by tier, are in the city's count as are in the farm's payroll", cityAgrees);
        double[] rates = a.getEconomyManager().getWageRates();
        double fullStaffing = 0, atBase = 0;
        long[] offered = full.postsOfferedPerTier();
        for (int i = 0; i < offered.length && i < rates.length; i++) {
            fullStaffing += rates[i] * offered[i];
            atBase += rates[i] * liveBase[i];
        }
        check("the posts the farm offers after the month are the horse posts", total(offered) == total(full.postsPerTier()),
                total(offered) + " != " + total(full.postsPerTier()));
        near("the payroll at full staffing is the wage schedule on those posts", full.getPayrollAtFullStaffing(), fullStaffing, 1e-9);
        check("...and is more than the same schedule on the buildings' own posts", full.getPayrollAtFullStaffing() > atBase);
        check("the farm offers more posts at share 1 than at one half",
                full.getPostsOffered() >= half.getPostsOffered() && full.getPostsOffered() > total(base));
        near("a half-horse farm's posts sit between", half.getPostsOffered(), total(half.postsPerTier()), 1e-9);
    }

    static long total(long[] posts) {
        long t = 0;
        for (long p : posts) t += p;
        return t;
    }

    /* ============================ 4. steam takes the factory off the grid ============================ */

    static void sectionFour(Game c) {
        out.println("\n--- 4. steam takes the factory off the grid: its draw, its bill, the city's demand, and the coal it burns ---");
        Sector plant = c.getSectors().industry();
        UtilitiesHandler grid = c.getServicesManager().getUtilitiesHandler();
        check("fixture: the sector is the bakeries (Food Industry): it draws power from the grid and uses no coal today, with ovens standing",
                plant.getGridDraw() > 0 && plant.getInputAtCapacity(Good.THERMAL_COAL) == 0 && !plant.isUser(Good.THERMAL_COAL)
                        && plant.buildingsStanding() > 0 && plant.getPowerMade() == 0,
                String.format("grid draw %.1f, coal %.1f, ovens %d", plant.getGridDraw(), plant.getInputAtCapacity(Good.THERMAL_COAL), plant.buildingsStanding()));
        quietly(() -> c.getServicesManager().updateServices());
        // ...what it draws, at the activity the month settled, and its whole draw, which its engines' coal at nameplate is for (PL1).
        double kw = plant.getGridDraw(), whole = c.getBuildingManager().totalBySector(plant.key(), t -> BuildingsTemplate.isBilledForUtilities(t) ? t.powerBought() : 0);
        double demand0 = grid.getConsumption(), billed0 = grid.getBilledElectricityDraw(), bill0 = plant.getElectricityCost();
        check("fixture: the sector is billed for the power (the bill is a price on the draw)", bill0 > 0 || c.getEconomyManager().getPricePerWatt() == 0);

        plant.setSteamShare(0.5);
        quietly(() -> c.getServicesManager().updateServices());
        near("share 0.5: half the draw is left on the grid", plant.getGridDraw(), kw / 2, 1e-9);
        near("...so the power bill is half", plant.getElectricityCost(), bill0 / 2, 1e-9);
        near("...the city's own power demand falls by the half of the draw", demand0 - grid.getConsumption(), kw / 2, 1e-9);
        near("...so does the billed draw the grid is invoiced on", billed0 - grid.getBilledElectricityDraw(), kw / 2, 1e-9);
        double coalHalf = plant.getSteamCoalAtCapacity();
        near("...and the coal it burns a month at nameplate is half the whole draw's kWh at STEAM_COAL_KG_A_KWH, in tonnes", coalHalf,
                0.5 * whole * HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000, 1e-9);
        check("...which is its whole coal need, there being no other", plant.isUser(Good.THERMAL_COAL));
        near("...as the market reads it", plant.getInputAtCapacity(Good.THERMAL_COAL), coalHalf, 1e-9);

        plant.setSteamShare(1);
        quietly(() -> c.getServicesManager().updateServices());
        check("share 1: the grid draw is 0", plant.getGridDraw() == 0);
        check("...the power bill is 0", plant.getElectricityCost() == 0);
        near("...the city's own power demand falls by exactly the kW it drew", demand0 - grid.getConsumption(), kw, 1e-9);
        near("...and the billed draw by the same", billed0 - grid.getBilledElectricityDraw(), kw, 1e-9);
        double coal = plant.getSteamCoalAtCapacity();
        near("...the coal need at capacity is the whole draw in kWh at STEAM_COAL_KG_A_KWH, in tonnes", coal,
                whole * HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000, 1e-9);
        near("...and twice share one half's", coal, 2 * coalHalf, 1e-9);

        play(c, 1);
        double need = plant.inputRow(Good.THERMAL_COAL) == null ? 0 : plant.inputRow(Good.THERMAL_COAL).needed;
        double bought = plant.unitsBoughtLocal(Good.THERMAL_COAL) + plant.unitsImported(Good.THERMAL_COAL);
        check("fixture: the sector ran the month and ordered coal", need > 0 && plant.getOperatingRate() > 0,
                String.format("needed %.3f, rate %.3f", need, plant.getOperatingRate()));
        near("after a month the coal it needed is its need at capacity at the rate it ran", need,
                plant.getInputAtCapacity(Good.THERMAL_COAL) * plant.getOperatingRate(), 1e-6);
        near("...and what it bought, at home or from the world, is that need", bought, need, 1e-9);
        check("the mines hold none, so the dock supplies it: the coal came in from the world",
                plant.unitsImported(Good.THERMAL_COAL) > 0 || plant.unitsBoughtLocal(Good.THERMAL_COAL) > 0);
        check("its power bill for the month is 0 and the grid is billed none of it", plant.getElectricityCost() == 0 && plant.getGridDraw() == 0);
    }

    /* ============================ 5. a works that already burns coal ============================ */

    static void sectionFive() {
        out.println("\n--- 5. a works that already burns coal adds the steam coal to it: Cement & Concrete ---");
        Game g = new Game(GameFiles.scratch("forms1900-cement"));
        quietly(() -> {
            g.run();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
            g.buildStack(g.getBuildingManager().getTemplate(CementConcrete.CEMENT_PLANT), 1, true);
        });
        CementConcrete works = g.getSectors().cementConcrete();
        BuildingsTemplate plant = g.getBuildingManager().getTemplate(CementConcrete.CEMENT_PLANT);
        double own = works.getInputAtCapacity(Good.THERMAL_COAL);
        check("fixture: a Cement Plant stands, and the works use coal today without any steam", works.buildingsStanding() == 1 && own > 0
                && works.isUser(Good.THERMAL_COAL), String.format("coal %.1f", own));
        near("...its own coal need is its building's", own, plant.uses(Good.THERMAL_COAL), 1e-9);
        double kw = plant.powerBought();
        check("fixture: the plant draws power from the grid", kw > 0);
        works.setSteamShare(1);
        near("at share 1 its coal need is its building's own plus the steam coal", works.getInputAtCapacity(Good.THERMAL_COAL),
                own + kw * HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000, 1e-9);
        near("...the steam coal alone being getSteamCoalAtCapacity()", works.getSteamCoalAtCapacity(),
                kw * HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000, 1e-9);
        works.setSteamShare(0);
        check("and at 0 again its need is its building's own, to the bit", works.getInputAtCapacity(Good.THERMAL_COAL) == own);
    }

    /* ============================ 6. the money adds up ============================ */

    static void sectionSix(Game c, Game untouched) {
        out.println("\n--- 6. the money adds up: both forms on every sector, the audit closed every month ---");
        Agriculture farms = c.getSectors().agriculture();
        farms.setHorseShare(1);
        for (Sector s : c.getSectors().all()) s.setSteamShare(1);
        int closed = 0;
        String first = null;
        for (int m = 1; m <= MONTHS; m++) {
            play(c, 1);
            MoneyAudit.Result r = c.getLastMoneyAudit();
            if (r != null && Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved())) closed++;
            else if (first == null) first = r == null ? "month " + m + ": no audit" : "month " + m + ": " + r;
        }
        check("the month's money audit closes in each of " + MONTHS + " months with horses and steam on", closed == MONTHS, first);
        Sector.Output feed = farms.outputRow(Good.CROPS);
        Sector bakeries = c.getSectors().industry();
        check("the forms ran: the farms fed their horses from their own harvest",
                farms.captive(Good.CROPS) && feed != null && feed.captive > 0, feed == null ? "no row" : String.format("%.3f", feed.captive));
        check("...and the bakeries burned coal, bought at home or from the world",
                bakeries.unitsBoughtLocal(Good.THERMAL_COAL) + bakeries.unitsImported(Good.THERMAL_COAL) > 0);
        check("...and the comparison has teeth: the city with the forms on differs from the untouched twin", firstDifference(c, untouched) != null);
    }

    /* ============================ 7 to 11. road freight's horse and wagon ============================ */

    /** The months the cart cities are played: the fleet and the money audit are held over them. */
    static final int CART_MONTHS = 12;

    /** Half a cent, in the model's thousands: the allowance is the haul's own sums, so it covers them to the cent (Forms1900Check 11). */
    static final double ALLOWANCE_CENT = .000005;

    /** One month of a city's Haulage, as the sections read it, taken the moment the month was played. */
    static final class Month {
        double need, carried, truckTonnes, teamTonnes, litres, diesel, teams, feedTonnes, feedTonnesImported, feed, feedImported;
        double trucks, share, quote, allowed, haulagePay;
        boolean quoteKnown, auditCloses;
        String audit = "";
        /** What Freight's statement booked of crops at home and abroad (-1: no line), and of trucks. */
        double cropsHome = -1, cropsAbroad = -1, trucksBought, hire, hirePerTeam;
        /** The rate the world's prices were struck at that month (Markets.getExchangeRate()). */
        double struck;
    }

    /** HaulageCheck's city (mines and a pelletising plant that lands its coal and ships its pellets, trade both ways, the goods' literals) with Haulage's horse share set before the first month. */
    static Game cartTown(String label, double horses) {
        Game g = HaulageCheck.base(GameFiles.scratch(label), true, true);
        g.getSectors().freight().haulage().setHorseShare(horses);
        return g;
    }

    static void step(Game g, int months) {
        quietly(() -> { for (int i = 0; i < months; i++) g.toggleNextMonth(); });
    }

    /** Plays `months` months one at a time, and takes Haulage's figures after each (index 1 to months). */
    static Month[] run(Game g, int months) {
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        Month[] rows = new Month[months + 1];
        for (int m = 1; m <= months; m++) {
            step(g, 1);
            Month r = new Month();
            r.need = h.getNeed();
            r.carried = h.getCarried();
            r.truckTonnes = h.getTruckTonnes();
            r.teamTonnes = h.getTeamTonnes();
            r.litres = h.getDieselLitres();
            r.diesel = h.getDiesel();
            r.teams = h.getTeams();
            r.hirePerTeam = h.teamHirePerMonth();
            r.struck = g.getMarkets().getExchangeRate();
            r.hire = fr.statement().otherInputs.getOrDefault(Haulage.TEAM_HIRE, 0.0);
            r.feedTonnes = h.getFeedTonnes();
            r.feedTonnesImported = h.getFeedTonnesImported();
            r.feed = h.getFeed();
            r.feedImported = h.getFeedImported();
            r.trucks = h.trucks();
            r.share = h.getShare();
            r.quote = h.getQuote();
            r.quoteKnown = h.isQuoteKnown();
            r.allowed = h.getAllowed();
            r.haulagePay = fr.haulagePayroll();
            Sector.Split crops = fr.statement().bought.get(Good.CROPS);
            if (crops != null) {
                r.cropsHome = crops.atHome;
                r.cropsAbroad = crops.abroad;
            }
            Sector.Split trucks = fr.statement().bought.get(Good.TRUCKS);
            r.trucksBought = trucks == null ? 0 : trucks.total();
            MoneyAudit.Result a = g.getLastMoneyAudit();
            r.auditCloses = a != null && Math.abs(a.residual) <= MoneyAudit.tolerance(a.moved());
            if (!r.auditCloses) r.audit = "month " + m + ": " + a;
            rows[m] = r;
        }
        return rows;
    }

    static void sectionsSevenToEleven() {
        Game none = cartTown("forms1900-cart-0", 0);
        Game half = cartTown("forms1900-cart-half", 0.5);
        Game full = cartTown("forms1900-cart-1", 1);
        double founding = full.getSectors().freight().haulage().trucks();
        Month[] z = run(none, CART_MONTHS), hh = run(half, CART_MONTHS), f = run(full, CART_MONTHS);
        sectionSeven(z, hh, f);
        sectionEight();
        sectionNine(founding, z, hh, f);
        sectionTen(full, f);
        sectionEleven(f);
    }

    /** The month the per-tonne comparisons are read in: the trucks are seeded, the plant has run, and none of the three cities is short of trucks. */
    static final int READ = 6;

    /** The months the farm city is played before its books are read: the farms have a shelf by the third. */
    static final int FARM_MONTHS = 4;

    static void sectionSeven(Month[] z, Month[] hh, Month[] f) {
        out.println("\n--- 7. the carts burn no diesel and eat crops: the trucks carry (1 - h), the teams h, and the horses' feed is drawn on Freight's books ---");
        final double perTeam = Haulage.HORSES_A_TEAM * Haulage.HORSE_FEED_TONNES_A_MONTH;
        final double perTonne = Haulage.DIESEL_LITRES_A_TONNE;
        check("fixture: the three cities have the same plant standing at the first haul (the same legs at nameplate)",
                z[1].need > 0 && Math.abs(z[1].need - f[1].need) <= 1e-9 * z[1].need && Math.abs(z[1].need - hh[1].need) <= 1e-9 * z[1].need,
                String.format("%.3f, %.3f, %.3f", z[1].need, hh[1].need, f[1].need));

        // ---- h = 1, the first month ----
        check("fixture: at a share of 1 the first month's bulk is carried, by teams alone, with no trucks yet",
                f[1].carried > 0 && f[1].teamTonnes == f[1].carried && f[1].truckTonnes == 0 && f[1].trucks == 0,
                String.format("carried %.3f, teams' %.3f, trucks' %.3f, trucks %.1f", f[1].carried, f[1].teamTonnes, f[1].truckTonnes, f[1].trucks));
        check("the carts burn no diesel: no litres drawn and none paid for", f[1].litres == 0 && f[1].diesel == 0,
                String.format("%.3f L, D$%.6f", f[1].litres, f[1].diesel));
        near("the teams hired are the tonnes carried over TONNES_A_TEAM_MONTH", f[1].teams, f[1].carried / Haulage.TONNES_A_TEAM_MONTH, 1e-9);
        near("the crops drawn are carried / TONNES_A_TEAM_MONTH teams x HORSES_A_TEAM x HORSE_FEED_TONNES_A_MONTH tonnes", f[1].feedTonnes,
                f[1].carried / Haulage.TONNES_A_TEAM_MONTH * perTeam, 1e-9);
        check("...and a share of 1 over the whole run draws no diesel in any of the " + CART_MONTHS + " months", allMonths(f, m -> m.litres == 0 && m.diesel == 0));
        check("Freight's books show the purchase of crops: bought at home and abroad it is what the draw cost",
                f[1].cropsHome >= 0 && Math.abs(f[1].cropsHome + f[1].cropsAbroad - f[1].feed) <= 1e-9 * Math.max(1, f[1].feed),
                String.format("books %.6f + %.6f, draw %.6f", f[1].cropsHome, f[1].cropsAbroad, f[1].feed));
        check("...the city having no farm, the world sold it: all of it was imported", f[1].feedTonnesImported == f[1].feedTonnes && f[1].feedTonnes > 0
                && f[1].cropsHome == 0, String.format("%.3f of %.3f t imported", f[1].feedTonnesImported, f[1].feedTonnes));

        // ---- h = 1/2 against h = 0 and h = 1, in a month where every fleet suffices ----
        Month a = z[READ], b = hh[READ], c = f[READ];
        check("fixture: month " + READ + ", every city carried bulk, and the fleets suffice (a literal 1) wherever there are trucks",
                a.carried > 0 && b.carried > 0 && c.carried > 0 && a.share == 1 && b.share == 1 && c.share == 1,
                String.format("carried %.1f, %.1f, %.1f; shares %.4f, %.4f, %.4f", a.carried, b.carried, c.carried, a.share, b.share, c.share));
        near("at h = 0 the trucks carry all of it: diesel is DIESEL_LITRES_A_TONNE a tonne carried", a.litres / a.carried, perTonne, 1e-9);
        near("at h = 0.5 the trucks carry half the tonnes", b.truckTonnes, 0.5 * b.carried, 1e-9);
        near("...and the teams the other half", b.teamTonnes, 0.5 * b.carried, 1e-9);
        near("...so the diesel per tonne carried is half of h = 0's for the same tonnes", b.litres / b.carried, 0.5 * a.litres / a.carried, 1e-9);
        near("...and the feed per tonne carried is half of h = 1's", b.feedTonnes / b.carried, 0.5 * c.feedTonnes / c.carried, 1e-9);
        near("...the feed itself being the teams' (h x carried / TONNES_A_TEAM_MONTH) x HORSES_A_TEAM x HORSE_FEED_TONNES_A_MONTH", b.feedTonnes,
                0.5 * b.carried / Haulage.TONNES_A_TEAM_MONTH * perTeam, 1e-9);
        check("the team capital hire is a real named imported service, charged once per team", allMonths(f,
                m -> m.teams > 0 && m.hire > 0 && Math.abs(m.hire - m.teams * m.hirePerTeam) <= 1e-9 * Math.max(1, m.hire)));
        check("a city carried only by trucks hires no horse capital", allMonths(z, m -> m.hire == 0));
        // R1d: TEAM_CAPITAL_1900 is a figure in 1900's dollars, which are the founding's money at its price level: struck at the month's
        // world rate it is that figure again, not today's equivalent of it (a hire priced at today's level is HISTORICAL_FACTOR too dear).
        near("a team's hire is the capital of TEAM_CAPITAL_1900 at the founding's price level, struck at the month's rate, over its life and the fleet's return",
                f[1].hirePerTeam / f[1].struck / (1.0 / Haulage.TEAM_LIFE_MONTHS + Freight.TARGET_RETURN),
                Haulage.TEAM_CAPITAL_1900 * ham.citybuildersim.PriceLevel.FACTOR / ham.citybuildersim.PriceLevel.HISTORICAL_FACTOR, 1e-9);
        check("h = 0 draws no feed at all", allMonths(z, m -> m.feedTonnes == 0 && m.teams == 0 && m.teamTonnes == 0));

        // ---- the farms ----
        Game farm = cartTown("forms1900-cart-farm", 1);
        quietly(() -> {
            BuildingManager bm = farm.getBuildingManager();
            farm.buildStack(bm.getTemplateByName("Mixed Farm"), 2, true);
            farm.buildStack(bm.getTemplateByName("Grain Farm"), 1, true);
        });
        Month[] fm = run(farm, FARM_MONTHS);
        Month e = fm[FARM_MONTHS];
        Agriculture farms = farm.getSectors().agriculture();
        check("fixture: farms stand and made crops, and the carts carried bulk", farms.getCapacity(Good.CROPS) > 0 && e.carried > 0,
                String.format("farm capacity %.1f, carried %.1f", farms.getCapacity(Good.CROPS), e.carried));
        near("with farms in the city the crops drawn are still carried / TONNES_A_TEAM_MONTH x HORSES_A_TEAM x HORSE_FEED_TONNES_A_MONTH", e.feedTonnes,
                e.carried / Haulage.TONNES_A_TEAM_MONTH * perTeam, 1e-9);
        check("...the farms sold some of it: Freight's books show crops bought at home, and the rest from the world",
                e.cropsHome > 0 && e.cropsAbroad > 0 && e.feedTonnesImported > 0 && e.feedTonnesImported < e.feedTonnes,
                String.format("books %.6f at home, %.6f abroad; %.3f of %.3f t imported", e.cropsHome, e.cropsAbroad, e.feedTonnesImported, e.feedTonnes));
        check("...and what the books show is what the draw cost: at home plus abroad is the feed, abroad is the imported part",
                Math.abs(e.cropsHome + e.cropsAbroad - e.feed) <= 1e-9 * Math.max(1, e.feed) && Math.abs(e.cropsAbroad - e.feedImported) <= 1e-9 * Math.max(1, e.feed),
                String.format("books %.6f + %.6f, draw %.6f (imported %.6f)", e.cropsHome, e.cropsAbroad, e.feed, e.feedImported));
    }

    interface Pick { boolean of(Month m); }

    /** Whether every month of a run (1 to its last) satisfies the test. */
    static boolean allMonths(Month[] rows, Pick pick) {
        for (int m = 1; m < rows.length; m++) if (!pick.of(rows[m])) return false;
        return true;
    }

    static void sectionEight() {
        out.println("\n--- 8. the carters are posts and are paid: offered by Freight, counted by the city, filled by the labour market, Haulage's payroll ---");
        Game g = cartTown("forms1900-carters", 0);
        step(g, 3);
        // A railway line and a depot standing, so the Rail division has a payroll to leave alone and Haulage one of its own.
        quietly(() -> {
            HaulageCheck.lay(g, "Rail Spur", 1);
            HaulageCheck.lay(g, "Truck Depot", 1);
        });
        step(g, 2);
        Freight fr = g.getSectors().freight();
        Haulage hl = fr.haulage();
        BuildingManager bm = g.getBuildingManager();
        final int k = JobType.NO_DIPLOMA.ordinal();
        // The wage pass as the month makes it, off the fill the labour market last set.
        g.getEconomyManager().updateJobFillRate(g.getPopulationManager().getJobFillRate());
        final double[] rates = g.getEconomyManager().getWageRates();
        quietly(() -> fr.updateWages(rates, fr.postsPerTier()));
        long[] posts0 = fr.postsPerTier(), city0 = bm.getTotalJobs(), offered0 = fr.postsOfferedPerTier();
        double rail0 = fr.railPayroll(), haul0 = fr.haulagePayroll(), full0 = fr.getPayrollAtFullStaffing();
        double fillNo = g.getPopulationManager().getJobFillRate()[k];
        long carters = Math.round(hl.getNeed() / Haulage.TONNES_A_TEAM_MONTH * Haulage.CARTERS_A_TEAM);
        check("fixture: a rail line and a depot stand and are paid (each division has a payroll), the city leg has a need, and a carter has a wage and a fill",
                rail0 > 0 && haul0 > 0 && carters > 0 && rates[k] > 0 && fillNo > 0 && hl.getCarters() == 0,
                String.format("rail %.4f, haulage %.4f, carters %d, wage %.4f, fill %.4f", rail0, haul0, carters, rates[k], fillNo));

        hl.setHorseShare(1);
        near("Haulage hires round(need / TONNES_A_TEAM_MONTH x CARTERS_A_TEAM) carters", hl.getCarters(), carters, 1e-12);
        long[] posts1 = fr.postsPerTier(), city1 = bm.getTotalJobs();
        boolean freightRises = true, cityRises = true;
        for (int i = 0; i < posts1.length; i++) {
            freightRises &= posts1[i] - posts0[i] == (i == k ? carters : 0);
            cityRises &= city1[i] - city0[i] == (i == k ? carters : 0);
        }
        check("Freight's NO_DIPLOMA posts rise by the carters at once, and no other tier's", freightRises);
        check("...and the city's count of posts, as the labour market is offered them, by the same", cityRises);
        quietly(() -> fr.updateWages(rates, fr.postsPerTier()));
        long[] offered1 = fr.postsOfferedPerTier();
        boolean offeredRises = true;
        for (int i = 0; i < offered1.length; i++) offeredRises &= offered1[i] - offered0[i] == (i == k ? carters : 0);
        check("...and the posts it offers, the payroll's, rise by the same", offeredRises);
        near("the payroll at full staffing is the larger by the carters at the NO_DIPLOMA wage", fr.getPayrollAtFullStaffing() - full0, carters * rates[k], 1e-9);
        near("Haulage's payroll is the larger by their wages: carters x wage x the tier's fill", fr.haulagePayroll() - haul0, carters * rates[k] * fillNo, 1e-9);
        near("...the Rail division's payroll is unchanged", fr.railPayroll(), rail0, 1e-9);
        near("...and the divisions' payrolls still come to the sector's", fr.railPayroll() + fr.haulagePayroll() + fr.portsPayroll(), fr.getPayroll(), 1e-9);
        near("...of which the carters' own are carterPayroll()", fr.carterPayroll(), carters * rates[k] * fillNo, 1e-9);

        step(g, 1);
        double[] fillNow = g.getPopulationManager().getJobFillRate();
        check("after a month at a share of 1 the labour market fills the tier, so the carters are hands and not vacancies", fillNow[k] > 0 && fr.getWorkers() > 0,
                String.format("fill %.4f", fillNow[k]));
        check("...and the posts Freight offers in the NO_DIPLOMA tier are its buildings' and the carters the need now asks for",
                fr.postsOfferedPerTier()[k] == bm.getJobArrayBySector(fr.key())[k] + hl.getCarters(),
                String.format("%d offered, %d in the buildings, %d carters", fr.postsOfferedPerTier()[k], bm.getJobArrayBySector(fr.key())[k], hl.getCarters()));
        check("...and the month's divisions' payrolls come to the sector's, with the carters in Haulage's",
                Math.abs(fr.railPayroll() + fr.haulagePayroll() + fr.portsPayroll() - fr.getPayroll()) <= 1e-9 * Math.max(1, fr.getPayroll())
                        && fr.haulagePayroll() >= fr.carterPayroll() && fr.carterPayroll() > 0);
    }

    static void sectionNine(double founding, Month[] z, Month[] hh, Month[] f) {
        out.println("\n--- 9. a horse city buys fewer trucks: none at a share of 1, about half the twin's at one half ---");
        check("fixture: the h = 0 twin seeded and bought a fleet over the " + CART_MONTHS + " months", z[CART_MONTHS].trucks > founding,
                String.format("%.1f trucks at month %d, %.1f at founding", z[CART_MONTHS].trucks, CART_MONTHS, founding));
        check("at a share of 1 the city holds no truck past what it held at founding, in any of the " + CART_MONTHS + " months", allMonths(f, m -> m.trucks <= founding),
                String.format("%.1f at month %d, %.1f at founding", f[CART_MONTHS].trucks, CART_MONTHS, founding));
        check("...and buys none: Freight's books show no purchase of trucks in any of them", allMonths(f, m -> m.trucksBought == 0));
        double ratio = hh[CART_MONTHS].trucks / z[CART_MONTHS].trucks;
        check("at a share of one half the fleet at month " + CART_MONTHS + " is about half the h = 0 twin's (within 15% of a half)",
                Math.abs(ratio - 0.5) <= 0.15 * 0.5, String.format("%.1f against %.1f, a ratio of %.3f", hh[CART_MONTHS].trucks, z[CART_MONTHS].trucks, ratio));
        double seeded = hh[2].trucks / z[2].trucks;
        check("...and the first fleet was seeded at (1 - h) of the need: half the twin's at month 2 too (within 15% of a half)",
                z[2].trucks > 0 && Math.abs(seeded - 0.5) <= 0.15 * 0.5, String.format("%.1f against %.1f", hh[2].trucks, z[2].trucks));
    }

    static void sectionTen(Game full, Month[] f) {
        out.println("\n--- 10. the quote prices the horse: the estimate is the blend of today's and the teams', the reprice covers the feed and the carters ---");
        Freight fr = full.getSectors().freight();
        Haulage hl = fr.haulage();
        final int k = JobType.NO_DIPLOMA.ordinal();
        double wage = full.getEconomyManager().getWageRates()[k];
        GoodsMarket cropsMarket = fr.markets().get(Good.CROPS);
        double crops = cropsMarket != null && Double.isFinite(cropsMarket.landedPrice()) ? cropsMarket.landedPrice() : Good.CROPS.worldImportPrice();
        // The formula, from the model's own dials and getters: a team's feed at the crops' price, its carters' month and its capital hire, over the tonnes a team carries.
        double formula = (Haulage.HORSES_A_TEAM * Haulage.HORSE_FEED_TONNES_A_MONTH * crops
                + Haulage.CARTERS_A_TEAM * wage + hl.teamHirePerMonth()) / Haulage.TONNES_A_TEAM_MONTH;
        check("fixture: the crops have a price and a carter a wage", crops > 0 && wage > 0, String.format("crops D$%.6f, wage D$%.4f", crops, wage));
        hl.setHorseShare(0);
        double today = hl.estimate();
        hl.setHorseShare(1);
        double asHorse = hl.estimate();
        hl.setHorseShare(0.5);
        double asBlend = hl.estimate();
        hl.setHorseShare(1);
        near("estimate() at a share of 1 is the teams' price: (HORSES_A_TEAM x HORSE_FEED_TONNES_A_MONTH x the crops' price + CARTERS_A_TEAM x the wage) / TONNES_A_TEAM_MONTH",
                asHorse, formula, 1e-9);
        near("...horseEstimate() is the same figure", hl.horseEstimate(), formula, 1e-9);
        near("at one half it is the blend: half today's and half the teams'", asBlend, 0.5 * today + 0.5 * formula, 1e-9);
        check("...today's being the trucks' price, finite and positive, and the teams' price not the same figure", today > 0 && Double.isFinite(today) && Math.abs(today - formula) > 1e-12,
                String.format("trucks D$%.6f, teams D$%.6f", today, formula));
        hl.setHorseShare(0);
        check("and at 0 it is today's again, to the bit", Double.doubleToLongBits(hl.estimate()) == Double.doubleToLongBits(today));
        hl.setHorseShare(1);

        Month m = f[6];
        check("the city leg's price after 6 months at a share of 1 is a quote struck from the month's carriage (not the estimate), finite and positive",
                m.quoteKnown && Double.isFinite(m.quote) && m.quote > 0, String.format("D$%.6f a tonne, known %b", m.quote, m.quoteKnown));
        // FC2, 2026-11-23: on FC2's path the carters' tier filled from 0.19 to 0.25 in month 6 (a third more in a month, the labour market not yet having filled the 30,456 carters),
        // so the pay read after the month was D$1,372.10 against the D$1,019.24 the haul priced it at, and the allowance,
        // D$1,156.95, was the haul's own pay plus the feed D$71.59 and the teams' hire D$66.12 to the cent. The rule prices the payroll as the month before
        // closed it (Haulage.closeMonth() reads Freight.haulagePayroll() at the haul), so the pay it must cover is that month's, and that is the figure read: with it
        // the allowance covers the three to the cent (REV-FC2b), and the 0.9 the read after the month needed is gone.
        Month before = f[5];
        check("...and the rule's allowance covers the month's feed, the teams' hire and the carters' pay the haul priced (the month before), to the cent",
                m.feed > 0 && m.hire > 0 && before.haulagePay > 0 && m.allowed >= m.feed + m.hire + before.haulagePay - ALLOWANCE_CENT,
                String.format("allowed D$%.4f, feed D$%.4f, hire D$%.4f, carters D$%.4f as the month before closed them (D$%.4f after this month)",
                        m.allowed, m.feed, m.hire, before.haulagePay, m.haulagePay));
        check("...and the quote is finite and positive in every one of the " + CART_MONTHS + " months", allMonths(f, x -> x.quoteKnown && Double.isFinite(x.quote) && x.quote > 0));
    }

    static void sectionEleven(Month[] f) {
        out.println("\n--- 11. the money adds up with the carts carrying every bulk tonne: the audit closed every month ---");
        int closed = 0, ran = 0;
        String first = null;
        for (int m = 1; m <= CART_MONTHS; m++) {
            if (f[m].auditCloses) closed++;
            else if (first == null) first = f[m].audit;
            if (f[m].teams > 0 && f[m].feedTonnes > 0) ran++;
        }
        check("the month's money audit closes in each of " + CART_MONTHS + " months at a share of 1", closed == CART_MONTHS, first);
        check("...the carts having run in each of them: teams hired and crops drawn", ran == CART_MONTHS, ran + " of " + CART_MONTHS);
    }

    /* ============================ 12 to 15. the homes' lamp oil and coal ============================ */

    /** The units of a good a sector sold to local buyers in its last month, as its output line has them (0 for no line). */
    static double unitsSold(Sector s, Good g) {
        Sector.Output o = s.outputRow(g);
        return o == null ? 0 : o.soldLocal;
    }

    /** The money a sector's statement books for the sale of a good (0 for no line). */
    static double soldValue(Sector s, Good g) {
        Sector.Split x = s.statement().sold.get(g);
        return x == null ? 0 : x.total();
    }

    /** ...and for its purchase of a good, in all and from the world alone. */
    static double boughtValue(Sector s, Good g) {
        Sector.Split x = s.statement().bought.get(g);
        return x == null ? 0 : x.total();
    }

    static double boughtAbroad(Sector s, Good g) {
        Sector.Split x = s.statement().bought.get(g);
        return x == null ? 0 : x.abroad;
    }

    /** A figure against the model's, to the bit. */
    static void same(String label, double actual, double expected) {
        check(label, Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected), String.format("%.17g != %.17g", actual, expected));
    }

    /** What the cells of a city owe before they spend: the take-home less what is left after the fixed bills (rent, fees, interest, loans), summed over their households. */
    static double fixedBills(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!c.isEmpty()) t += c.households() * (c.disposable() - c.afterFixed());
        }
        return t;
    }

    /** PW8: what the standing cells paid on their cards' minimum this month (Household.minimumPaid()), out of the same cash as their fixed bills. */
    static double cardMinimum(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!c.isEmpty()) t += c.households() * c.minimumPaid();
        }
        return t;
    }

    /** PW8: the homes' power the settled cells were handed: each standing cell's settled bill (HomePower.settled()). */
    static double cellsPower(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!c.isEmpty()) t += g.getHomePower().settled().getOrDefault(c.key(), 0.0);
        }
        return t;
    }

    /** The home fuel bill the settled cells were handed: each row's part, by the people in the cells that settle (a cell under HouseholdBalance.EMPTY_CELL households settles nothing), as the balance splits a row's fees. */
    static double homeFuelSettled(Game g) {
        HouseholdAccounts books = g.getHouseholds();
        double[] weight = new double[Household.ROWS], settles = new double[Household.ROWS];
        for (Household c : g.getHouseholdBalance().cells()) {
            double w = c.households() * c.headcount();
            weight[c.row()] += w;
            if (!c.isEmpty()) settles[c.row()] += w;
        }
        double t = 0;
        for (int r = 0; r < Household.ROWS; r++) if (weight[r] > 0) t += books.getRowHomeFuel(r) * settles[r] / weight[r];
        return t;
    }

    static void sectionTwelve() {
        out.println("\n--- 12. a lamp-lit home buys lamp oil: JET drawn on Retail's books and sold at the pump's rule, the bill the sale's value exactly ---");
        Game g = town("forms1900-lamp");
        HomeFuel hf = g.getHomeFuel();
        Retail retail = g.getSectors().retail();
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        tax.setFuelDuty(tax.maxFuelDuty() / 2);
        check("fixture: a town with a grocery and homes, the fuel duty on, and no share set: nothing struck",
                retail.buildingsStanding() > 0 && tax.chargedFuelDuty() > 0 && !hf.isOn() && !hf.hasSale() && hf.getLampShare() == 0 && hf.getCoalShare() == 0);

        // FC2, 2026-11-23: on FC2's path no household in the town owned a car in months 7 to 14 (0 cars among 342 to 465 households, the captive share 1, the drivers 0,
        // the cells wanting 0 cars at the showroom's D$1.27 with 0.48 to 0.90 saved a household against 0.13 to 0.17 a month disposable and 87 to 146 households going short), so the pump
        // sold no petrol and the duty, on for it, struck nothing (petrol duty 0.000000): the line below that the bill is not the duty's had nothing to be tested on. The
        // households are handed the cars whole, as CarCheck hands its buyers their money, half a car a grown-up (one at most) in each working cell: the drivers are then
        // the town's commuters with a car (339 of them in the month, a duty of D$0.21), whatever the savings and the cell sizes the path brought.
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!c.isEmpty() && c.row() < Household.RETIRED_ROW) c.cars = 0.5 * Math.min(1, c.grownUps());
        }
        hf.setLampShare(1);
        play(g, 1);
        final double perHome = HomeFuel.LAMP_OIL_LITRES_A_HOME_MONTH;
        // The first month's sale, taken the moment it was struck; Retail's statement is the month's after the next (it is struck as the next begins).
        final double homes = hf.getHomes(), litres = hf.getLitres(), bill = hf.getBill(), cost = hf.getCost(), imported = hf.getImported();
        check("fixture: the month had homes to light and the shop sold them lamp oil", homes > 0 && litres > 0 && retail.getFuelDuty() > 0,
                String.format("homes %.1f, litres %.1f, petrol duty %.6f", homes, litres, retail.getFuelDuty()));
        near("the JET Retail sold to the households is the homes x LAMP_OIL_LITRES_A_HOME_MONTH", unitsSold(retail, Good.JET), homes * perHome, 1e-9);
        near("...which is what HomeFuel struck", litres, homes * perHome, 1e-9);
        check("...and no coal was asked, drawn or sold", hf.getTonnes() == 0 && retail.outputRow(Good.THERMAL_COAL) == null && retail.inputRow(Good.THERMAL_COAL) == null);
        play(g, 1);
        double sold = soldValue(retail, Good.JET);
        check("Retail's statement books the sale: JET sold, a value inside what it sold the households", sold > 0 && retail.statement().salesToHouseholds >= sold,
                String.format("JET %.6f of %.6f", sold, retail.statement().salesToHouseholds));
        same("the bill the households are charged is the sale's value, exactly (the fuel duty, on for the petrol, is not in it)", bill, sold);
        near("Retail paid for the lamp oil at wholesale, on its own books: its purchase of JET is what the draw cost", boughtValue(retail, Good.JET), cost, 1e-9);
        near("...and what it paid the world is what its statement books abroad", boughtAbroad(retail, Good.JET), imported, 1e-9);
        check("...the town having no refinery, the world sold it all", imported > 0 && imported <= cost * (1 + 1e-12), String.format("imported %.6f of %.6f", imported, cost));
        double rate = tax.effectiveSalesRate(retail);
        near("the price a litre is the pump's rule on its own wholesale: pumpPrice(wholesale, the sales rate)", sold / litres,
                Retail.pumpPrice(cost / litres, rate), 1e-9);
        check("...a margin over what it cost", sold > cost, String.format("sold %.6f, cost %.6f", sold, cost));

        hf.setLampShare(0.5);
        play(g, 1);
        near("at a lamp share of one half the litres a home are half: LAMP_OIL_LITRES_A_HOME_MONTH / 2", unitsSold(retail, Good.JET) / hf.getHomes(), perHome / 2, 1e-9);

        near("the model asks lampShare x homes x LAMP_OIL_LITRES_A_HOME_MONTH of lamp oil", hf.lampOilLitres(1000), 0.5 * 1000 * perHome, 1e-12);
        hf.setLampShare(7);
        boolean clamped = hf.getLampShare() == 1;
        hf.setLampShare(-3);
        clamped &= hf.getLampShare() == 0;
        hf.setLampShare(Double.NaN);
        clamped &= hf.getLampShare() == 0;
        hf.setLampShare(1);
        check("a share past 1 reads 1, below 0 reads 0, and not a number reads 0", clamped);
        check("...and homes that are not a number, or below 0, ask for nothing", hf.lampOilLitres(Double.NaN) == 0 && hf.lampOilLitres(-5) == 0 && hf.coalTonnes(Double.NaN) == 0);

        hf.setLampShare(0);
        play(g, 1);
        check("with the share back at 0 the held sale is cleared at the next strike and nothing more is sold",
                !hf.hasSale() && hf.getBill() == 0 && unitsSold(retail, Good.JET) == 0,
                String.format("held %b, bill %.6f, JET %.6f", hf.hasSale(), hf.getBill(), unitsSold(retail, Good.JET)));
        play(g, 1);
        check("...and the month after, Retail's statement books none", soldValue(retail, Good.JET) == 0 && g.getHouseholds().getHomeFuel() == 0,
                String.format("JET %.6f, households %.6f", soldValue(retail, Good.JET), g.getHouseholds().getHomeFuel()));
    }

    static void sectionThirteen() {
        out.println("\n--- 13. a stove-heated home buys coal: THERMAL_COAL drawn and sold the same way, the city's own stock first ---");
        Game g = town("forms1900-coal");
        HomeFuel hf = g.getHomeFuel();
        Retail retail = g.getSectors().retail();
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        hf.setCoalShare(1);
        play(g, 1);
        final double perHome = HomeFuel.COAL_TONNES_A_HOME_MONTH;
        double homes = hf.getHomes();
        // The first month's sale, taken the moment it was struck; Retail's statement is the month's after the next (it is struck as the next begins).
        final double tonnes = hf.getTonnes(), bill = hf.getBill(), cost = hf.getCost(), imported = hf.getImported();
        check("fixture: the month had homes to heat and the shop sold them coal", homes > 0 && tonnes > 0, String.format("homes %.1f, tonnes %.3f", homes, tonnes));
        near("the THERMAL_COAL Retail sold to the households is the homes x COAL_TONNES_A_HOME_MONTH", unitsSold(retail, Good.THERMAL_COAL), homes * perHome, 1e-9);
        near("...which is what HomeFuel struck", tonnes, homes * perHome, 1e-9);
        check("...and no lamp oil was asked, drawn or sold", hf.getLitres() == 0 && retail.outputRow(Good.JET) == null && retail.inputRow(Good.JET) == null);
        play(g, 1);
        double sold = soldValue(retail, Good.THERMAL_COAL);
        check("Retail's statement books the sale: coal sold, a value inside what it sold the households", sold > 0 && retail.statement().salesToHouseholds >= sold);
        same("the bill the households are charged is the sale's value, exactly", bill, sold);
        near("Retail's purchase of coal is what the draw cost", boughtValue(retail, Good.THERMAL_COAL), cost, 1e-9);
        near("...and what it paid the world is what its statement books abroad: the draw's imported part is the bill's", boughtAbroad(retail, Good.THERMAL_COAL), imported, 1e-9);
        check("...the town having no coal mine, the world sold it all", imported > 0 && imported <= cost * (1 + 1e-12), String.format("imported %.6f of %.6f", imported, cost));
        near("the price a tonne is the pump's rule on its own wholesale", sold / tonnes, Retail.pumpPrice(cost / tonnes, tax.effectiveSalesRate(retail)), 1e-9);

        hf.setCoalShare(0.5);
        play(g, 1);
        near("at a coal share of one half the tonnes a home are half: COAL_TONNES_A_HOME_MONTH / 2", unitsSold(retail, Good.THERMAL_COAL) / hf.getHomes(), perHome / 2, 1e-9);
        near("the model asks coalShare x homes x COAL_TONNES_A_HOME_MONTH of coal", hf.coalTonnes(1000), 0.5 * 1000 * perHome, 1e-12);

        // The city's own stock first: a maker of coal holding a quarter of what is asked, the rest from the world at the import price.
        Sector mine = null;
        for (Sector s : g.getSectors().all()) if (s.isMaker(Good.THERMAL_COAL)) { mine = s; break; }
        check("fixture: the city has a sector that makes coal", mine != null);
        if (mine != null) {
            GoodsMarket m = g.getMarkets().get(Good.THERMAL_COAL);
            final double asked = 100, held = 25;
            mine.setStock(Good.THERMAL_COAL, held);
            double localPrice = m.getLocalPrice(), importPrice = m.importPrice();
            Retail.HomeFuelSale s = retail.sellHomeFuel(0, asked, g);
            near("the coal is all supplied: the tonnes sold are the tonnes asked", s.tonnes(), asked, 1e-12);
            near("the city's own coal went first: the maker's stock is drawn to nothing", mine.getStock(Good.THERMAL_COAL), 0, 1e-12);
            near("...at the local price, and the rest from the world at the import price", s.cost(), held * localPrice + (asked - held) * importPrice, 1e-9);
            near("...so the imported part is only the world's tonnes", s.imported(), (asked - held) * importPrice, 1e-9);
            check("...and the bill is more than the cost (the pump's margin)", s.bill() > s.cost() && s.litres() == 0);
            Retail.HomeFuelSale none = retail.sellHomeFuel(0, 0, g);
            check("and nothing asked draws, books and returns nothing", none.litres() == 0 && none.tonnes() == 0 && none.bill() == 0 && none.cost() == 0 && none.imported() == 0);
        }
    }

    static void sectionFourteen() {
        out.println("\n--- 14. the households pay it: in their expenses, by the doors, out of the cells' cash like the drivers' fuel ---");
        Game both = town("forms1900-home-both"), twin = town("forms1900-home-none");
        HomeFuel hf = both.getHomeFuel();
        HouseholdAccounts hb = both.getHouseholds(), ht = twin.getHouseholds();
        hf.setLampShare(1);
        hf.setCoalShare(1);
        twin.getHomeFuel().setLampShare(0);
        twin.getHomeFuel().setCoalShare(0);
        play(both, 1);
        play(twin, 1);
        // The first month's sale, taken the moment it was struck; the households pay it the month after, and Retail's statement shows it then.
        final double bill = hf.getBill();
        // FC2, 2026-11-23: the homes this month's sale was struck for, taken now with the bill. The books split the bill a month later by the doors they held then, which
        // are this strike's count to the bit (380.415135 both), so the count to read is this one; read after the second month it was the second strike's (403.05, 6% on
        // as the town grew into its houses), a month further on than the bill the doors split.
        final double homesStruck = hf.getHomes();
        check("fixture: the first month sold both goods and struck a bill", bill > 0 && hf.getLitres() > 0 && hf.getTonnes() > 0,
                String.format("bill %.6f, %.1f L, %.3f t", bill, hf.getLitres(), hf.getTonnes()));
        check("the households are told it next month, as the drivers' fuel is: their books show none yet, and spend what the twin does",
                hb.getHomeFuel() == 0 && ht.getHomeFuel() == 0 && Double.doubleToLongBits(hb.getSpending()) == Double.doubleToLongBits(ht.getSpending()),
                String.format("%.9g against %.9g", hb.getSpending(), ht.getSpending()));

        play(both, 1);
        play(twin, 1);
        Retail shop = both.getSectors().retail();
        same("the bill is the two sales' values on Retail's statement, to the bit", bill, soldValue(shop, Good.JET) + soldValue(shop, Good.THERMAL_COAL));
        same("the month after, the households' home fuel bill is the sale's, to the bit", hb.getHomeFuel(), bill);
        check("...and the twin pays none", ht.getHomeFuel() == 0 && ht.getRowHomeFuel(0) == 0);
        // PW8: a lamp-lit home pays no power (HomePower bills the electrified share), so the twin, on the grid, pays the homes' power
        // and the town on lamp oil none: the expenses differ by the fuel bill less that power.
        final double powerOff = ht.getPower() - hb.getPower();
        check("fixture (PW8): the twin on the grid pays the homes' power and the lamp-lit town none", ht.getPower() > 0 && hb.getPower() == 0,
                String.format("twin %.9g, lamp-lit %.9g", ht.getPower(), hb.getPower()));
        near("their expenses rise by the bill over the twin, less the power the lamp-lit homes do not pay", hb.getSpending() - ht.getSpending(), bill - powerOff, 1e-9);
        near("...the sale is a line of its own and not shopping as well: the shopping is the twin's, the shop's sales less the lamp oil and coal", hb.getShopping(), ht.getShopping(), 1e-9);
        check("...the twin's other lines being equal: wages, rent, healthcare, tuition, fares, fuel, interest and the bank's fee",
                hb.getWages() == ht.getWages() && hb.getRent() == ht.getRent() && hb.getHealthcare() == ht.getHealthcare()
                        && hb.getTuition() == ht.getTuition() && hb.getFares() == ht.getFares() && hb.getFuel() == ht.getFuel()
                        && hb.getInterest() == ht.getInterest() && hb.getAccountFees() == ht.getAccountFees(),
                String.format("wages %.9g/%.9g, rent %.9g/%.9g, fuel %.9g/%.9g", hb.getWages(), ht.getWages(), hb.getRent(), ht.getRent(), hb.getFuel(), ht.getFuel()));
        near("...so the saving falls by the bill, less that power: the cash they spent is gone from it", ht.getNetSaving() - hb.getNetSaving(), bill - powerOff, 1e-9);

        double parts = 0, doors = 0;
        for (int r = 0; r < hb.getRowCount(); r++) {
            parts += hb.getRowHomeFuel(r);
            doors += hb.getRowDoors(r);
        }
        near("the rows' parts add to the bill", parts, bill, 1e-9);
        boolean byDoors = doors > 0;
        for (int r = 0; r < hb.getRowCount() && doors > 0; r++) {
            byDoors &= Math.abs(hb.getRowHomeFuel(r) - bill * hb.getRowDoors(r) / doors) <= 1e-9 * bill;
        }
        check("each row pays its share of the doors, the doors the rent is split by", byDoors);
        check("...the orphans and the prisoners, who have no door, pay none", hb.getRowDoors(HouseholdAccounts.ORPHANS) == 0 && hb.getRowDoors(HouseholdAccounts.PRISONERS) == 0
                && hb.getRowHomeFuel(HouseholdAccounts.ORPHANS) == 0 && hb.getRowHomeFuel(HouseholdAccounts.PRISONERS) == 0);
        near("...and the homes the month was struck for are about the doors the books split it by (the same count, a few weeks on)", homesStruck, doors, 0.05);

        boolean waterfall = true;
        for (int r = 0; r < hb.getRowCount(); r++) {
            waterfall &= both.getRowFeesSettled(r) == hb.getRowHealthcare(r) + hb.getRowTuition(r) + hb.getRowFares(r) + hb.getRowFuel(r) + hb.getRowHomeFuel(r);
        }
        check("it is paid out of the waterfall like the clinic's fee and the drivers' fuel: each row's fees settled include it, to the bit", waterfall);
        double settled = homeFuelSettled(both);
        // PW8, REV-PW8 on 30e2a6531: the line was red by 9e-5 of the figure, without the card term. Not the count the power is shared over:
        // billed over the cells' own households in place of the families' count (Game.housingCellCount), the figures were the same to the
        // digit, the two counts being one at the settlement. It was one cell short of cash in both towns (ELDER_ALONE:UNSKILLED): its cash
        // went to the twin's power first, and it paid that much less of its card's minimum (Household.settle()), which the fixed bills hold.
        double cardLess = cardMinimum(both) - cardMinimum(twin);
        near("...and the cells' fixed bills, out of the cash they hold, rise over the twin's by the bill the settled cells were handed (the row's, by people), less the homes' power the twin's cells were handed, and by what a cell short of cash paid less of its card's minimum in the twin",
                fixedBills(both) - fixedBills(twin), settled - (cellsPower(twin) - cellsPower(both)) + cardLess, 1e-6);
        out.printf("   (the card's minimum the twin's short cells paid less: %.6g)%n", cardLess);
        check("...which is nearly all of it: a cell too small to settle (HouseholdBalance.EMPTY_CELL) takes its part of the row's fees with it, as it does the drivers'",
                settled > 0.9 * bill && settled <= bill * (1 + 1e-9), String.format("%.6f of %.6f", settled, bill));

        // Turned back off: the held sale clears at the next strike, and the households stop paying a month after.
        hf.setLampShare(0);
        hf.setCoalShare(0);
        play(both, 1);
        play(twin, 1);
        check("with both shares back at 0 the sale is cleared at the next strike", !hf.hasSale() && hf.getBill() == 0);
        play(both, 1);
        double left = 0;
        for (int r = 0; r < hb.getRowCount(); r++) left += hb.getRowHomeFuel(r);
        check("...and the month after, the households pay none and their books hold none", hb.getHomeFuel() == 0 && left == 0 && hb.getHomeFuelImports() == 0,
                String.format("%.6f, rows %.6f", hb.getHomeFuel(), left));
    }

    static void sectionFifteen() {
        out.println("\n--- 15. the money adds up with the homes buying lamp oil and coal: the audit closed every month ---");
        Game g = town("forms1900-home-audit");
        HomeFuel hf = g.getHomeFuel();
        hf.setLampShare(1);
        hf.setCoalShare(1);
        int closed = 0, sold = 0, charged = 0;
        String first = null;
        for (int m = 1; m <= MONTHS; m++) {
            play(g, 1);
            MoneyAudit.Result r = g.getLastMoneyAudit();
            if (r != null && Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved())) closed++;
            else if (first == null) first = r == null ? "month " + m + ": no audit" : "month " + m + ": " + r;
            if (hf.getBill() > 0 && hf.getLitres() > 0 && hf.getTonnes() > 0) sold++;
            if (m > 1 && g.getHouseholds().getHomeFuel() > 0) charged++;
        }
        check("the month's money audit closes in each of " + MONTHS + " months with the homes on lamp oil and coal", closed == MONTHS, first);
        check("...the homes having bought both goods in each of them", sold == MONTHS, sold + " of " + MONTHS);
        check("...and the households having paid it in each month after the first", charged == MONTHS - 1, charged + " of " + (MONTHS - 1));
    }
}
