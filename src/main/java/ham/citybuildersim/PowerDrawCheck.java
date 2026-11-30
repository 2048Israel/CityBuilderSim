package ham.citybuildersim;

import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;
import ham.citybuildersim.sectors.Refining;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Map;

/**
 * A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()).
 *
 * WHY. Every building drew its whole nameplate every month, so a works with no
 * hands or no inputs asked the grid for what it draws flat out, was billed for
 * it, and the city's forecast built plants to serve it.
 *
 * What this has to prove:
 *   1. the dials and the formula: a standing share of 0 to 1 for every
 *      building, 1 for what keeps its whole draw; at full activity what it drew
 *      before PL1, to the bit, idle its standing share, and between the two in
 *      proportion; what it buys less what it sells is its draw less what it makes;
 *   2. one works staffed then idle - no hands, then no ground: its draw falls
 *      to the standing share to 1e-9, the city's load by the difference, and
 *      its bill with it; full it draws what it drew;
 *   3. a works whose month ordered no inputs does the same, and the forecast's
 *      load keeps it running; ordered in part, it draws for what it made; a
 *      refinery's units and a coal preparation plant, whose goods their sector
 *      makes together, draw for their share of its run; what a works sells the
 *      grid and the share it takes at high voltage are of the same activity, and
 *      a works short of its feed draws for what came;
 *   4. a building with nothing to make draws for its staffing;
 *   5. the power's own ratio is not in it: a brownout lowers no load;
 *   6. the forecast reads the planned load, never under the load, and the bill
 *      a unit is costed at is the run's and not the idle month's;
 *   7. the electrolysers' saving falls with the works that has it;
 *   8. played months, the held figures: after each, every figure that reads the
 *      load is the bare sum at the activity the month settled - while a mine's
 *      field runs out under it - the utility's bill is the load's, and the
 *      money audit closes;
 *   9. a save and a reload keep the activity, the load, the draws and the next
 *      month's bills, to the bit, and a save from before PL1 draws whole.
 */
public class PowerDrawCheck {

    static int fails, passes;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The scratch folder's slot a city is saved in: never 1 to 9. */
    static final int SLOT = 10;

    static void check(String label, boolean ok, String shown) {
        if (ok) passes++;
        else fails++;
        out.println((ok ? "  ok    " : "  FAIL  ") + label + (ok ? "" : "  [" + shown + "]"));
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    static void near(String label, double a, double b) { check(label, near(a, b), a + " against " + b); }

    /** To the bit. */
    static void same(String label, double a, double b) {
        check(label, Double.doubleToLongBits(a) == Double.doubleToLongBits(b), a + " against " + b);
    }

    static void quietly(Runnable work) {
        System.setOut(quiet);
        try { work.run(); }
        finally { System.setOut(out); }
    }

    /* ----- the fixture ----- */

    /** Every tier of a sector's posts filled at one share, its wage bill struck on it, and the city whole around it: its own rate and nobody else's. */
    static void staff(Game g, Sector s, double share) {
        double[] fill = new double[JobType.values().length];
        java.util.Arrays.fill(fill, share);
        s.updateJobFillRate(fill);
        s.updateWages(g.getPopulationManager().getWagesPerType(), s.postsPerTier());
        s.setEnergyRatio(1);
        s.setWaterRatio(1);
        s.setRoadRatio(1);
        s.setHealthRatio(1);
        s.setPricePerWatt(1);
        s.setPowerSeason(1);
    }

    /** The market pass, which settles the month's activity, then the draws and the load it is billed and dispatched on (Game.nextMonth()'s order). */
    static void month(Game g) {
        quietly(() -> g.getMarkets().clearMonth(g.getSectors(), g));
        books(g);
    }

    static void books(Game g) {
        quietly(() -> {
            g.getEconomyManager().setElectricityConsumption();
            g.getServicesManager().updateServices();
        });
    }

    static UtilitiesHandler grid(Game g) { return g.getServicesManager().getUtilitiesHandler(); }

    static BuildingsTemplate template(Game g, String name) { return g.getBuildingManager().getTemplateByName(name); }

    /** The bare reading of a sector's draw: each of its buildings' standing share and the rest at the activity given, billed or not. */
    static double bare(Game g, Sector s, java.util.function.ToDoubleFunction<BuildingsTemplate> activity) {
        return g.getBuildingManager().totalBySector(s.key(),
                t -> BuildingsTemplate.isBilledForUtilities(t) ? t.powerBought(activity.applyAsDouble(t)) : 0);
    }

    /** What every building in the city draws, each at its own sector's activity and a building of none whole: the load before a steam share or a saving. */
    static double bareLoad(Game g, boolean planned) {
        double[] sum = { 0 };
        quietly(() -> sum[0] = g.getBuildingManager().getTotalDouble(t -> {
            Sector s = t.isOwnedBySector() ? g.getSectors().byKey(t.getSector()) : null;
            if (s == null) return t.powerBought();
            return planned ? t.powerBought(s.plannedActivity(t)) : t.powerBought(s.powerActivity(t));
        }));
        return sum[0];
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        formula();
        staffedThenIdle();
        noInputs();
        together();
        sold();
        staffing();
        brownout();
        forecast();
        electrolysers();
        played();
        saved();
        out.println(fails == 0 ? "PowerDrawCheck: all " + passes + " ok" : "PowerDrawCheck: " + fails + " FAILED of " + (passes + fails));
        System.exit(fails);
    }

    /* ============================ 1. the formula ============================ */

    static void formula() {
        out.println("--- 1. the dials and the formula: full to the bit what it drew, idle its standing share, between in proportion ---");
        Game g = new Game(GameFiles.scratch("powerdraw-formula"));
        quietly(g::newGame);
        int seen = 0, follows = 0;
        boolean range = true, full = true, idle = true, half = true, identity = true, whole = true, monotone = true;
        String bad = "";
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            seen++;
            double standing = PowerDraw.standing(t);
            if (!(standing > 0 && standing <= 1)) { range = false; bad += " " + t.getName(); }
            full &= t.powerBought(1) == t.powerBought() && t.powerSold(1) == t.powerSold() && t.drawAt(1) == t.drawAt(2)
                    && t.drawAt(1) - t.genAt(1) == t.drawAt(Double.NaN) - t.genAt(Double.NaN);
            double draw = t.drawAt(1);
            idle &= near(t.drawAt(0), draw * standing) && near(t.drawAt(-1), draw * standing);
            half &= near(t.drawAt(.5), draw * (standing + (1 - standing) / 2));
            for (double a : new double[] { 0, .25, .5, .9, 1 }) {
                identity &= near(t.powerBought(a) - t.powerSold(a), t.drawAt(a) - t.genAt(a));
                monotone &= t.drawAt(a) <= draw;
            }
            if (!t.isOwnedBySector()) whole &= standing == PowerDraw.WHOLE && t.powerBought(0) == t.powerBought();
            if (standing < 1) follows++;
        }
        check("every building has a standing share over 0 and up to 1, over " + seen + " of them, " + follows + " of which follow their activity", range && seen > 100 && follows > 50, bad);
        check("at full activity every one draws, makes, buys and sells what it did, to the bit, and an activity that is no number is full", full);
        check("idle, every one draws its standing share of it, and one under 0 is idle", idle);
        check("at half, half way between the two", half);
        check("at any activity what it buys less what it sells is its draw less what it makes, and it never draws more than its whole", identity && monotone);
        check("what no sector owns - a home the city holds, a school, a station, a plant - keeps its whole draw, idle or not", whole);
        for (String key : Sectors.KEYS) {
            boolean keeps = key.equals(Sectors.REAL_ESTATE) || key.equals(Sectors.OIL) || key.equals(Sectors.FORESTRY) || key.equals(Sectors.FREIGHT);
            boolean any = false, kept = true;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                if (!t.isOwnedBySector() || !key.equals(t.getSector())) continue;
                any = true;
                if (t.getCategory() != BuildingType.HAULAGE) kept &= PowerDraw.standing(t) == PowerDraw.WHOLE;
            }
            if (any) check(key + (keeps ? " keeps its whole draw (no survey splits it)" : " has a sourced standing share"), kept == keeps);
        }
    }

    /* ============================ 2. staffed, then idle ============================ */

    static void staffedThenIdle() {
        out.println("\n--- 2. one works staffed then idle - no hands, then no ground: its draw falls to the standing share, the load and the bill with it ---");
        Game g = GroundInputCheck.ironTown("powerdraw", 5_000_000);
        Mining mine = g.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        double nameplate = t.powerBought();
        staff(g, mine, 1);
        month(g);
        staff(g, mine, 1);
        double made = mine.outputRow(Good.IRON).produced, cap = mine.getCapacity(Good.IRON);
        double load = grid(g).getConsumption(), billed = grid(g).getBilledElectricityDraw(), bill = mine.getElectricityCost();
        double others = load - mine.getGridDraw();
        out.printf("full: made %,.1f of %,.1f t; draw %,.3f of %,.3f kW; load %,.3f; bill %,.3f%n", made, cap, mine.getGridDraw(), nameplate, load, bill);
        check("premise: one Iron Mine fully staffed made its whole nameplate, and draws", near(made, cap) && cap > 0 && nameplate > 0);
        same("a full works' activity is whole", mine.powerActivity(t), 1);
        same("...and it draws what it drew before PL1, to the bit", mine.getGridDraw(), nameplate);
        same("...billed for it at its price", bill, nameplate);
        double standing = PowerDraw.METAL_MINE;

        staff(g, mine, 0);
        month(g);
        staff(g, mine, 0);
        out.printf("no hands: made %,.1f t; draw %,.3f kW; load %,.3f; bill %,.3f%n", mine.outputRow(Good.IRON).produced, mine.getGridDraw(),
                grid(g).getConsumption(), mine.getElectricityCost());
        check("premise: no hands, nothing made, the mine standing", mine.outputRow(Good.IRON).produced == 0 && mine.getCapacity(Good.IRON) == cap);
        near("with no hands its draw is its standing share", mine.getGridDraw(), nameplate * standing);
        near("...the city's load is down by the difference", load - grid(g).getConsumption(), nameplate * (1 - standing));
        near("...nobody else's draw moved", grid(g).getConsumption() - mine.getGridDraw(), others);
        near("...the draw invoiced too", billed - grid(g).getBilledElectricityDraw(), nameplate * (1 - standing));
        near("...and its bill by the same", bill - mine.getElectricityCost(), nameplate * (1 - standing));
        near("...the forecast's load as well: nobody plans a plant for a works with no hands", grid(g).getPlannedConsumption(), grid(g).getConsumption());

        staff(g, mine, .4);
        month(g);
        staff(g, mine, .4);
        double part = mine.outputRow(Good.IRON).produced / cap;
        out.printf("four tenths of its hands: made %.6f of nameplate, its fleet at %.6f%n", part, mine.getFreightRatio());
        check("premise: at four tenths of its hands it made part of its month, its lorries' wear in it", part > .3 && part <= .4);
        near("...its activity is what it made of its nameplate", mine.powerActivity(t), part);
        near("...and it draws the standing share and that of the rest", mine.getGridDraw(), nameplate * (standing + (1 - standing) * part));
        near("...the load the same", load - grid(g).getConsumption(), nameplate * (1 - standing) * (1 - part));

        // ...its hands back, and the ground gone.
        LandManager land = g.getLandManager();
        land.restoreSites(Resource.IRON, 1, .25 * cap);
        staff(g, mine, 1);
        month(g);
        staff(g, mine, 1);
        double dug = mine.outputRow(Good.IRON).produced;
        out.printf("a quarter of a month in the field: dug %,.1f t, activity %.9f%n", dug, mine.powerActivity(t));
        check("premise: the field held a quarter of the month's ask and gave it all", near(dug, .25 * cap));
        near("a mine whose field gave a quarter of the ask draws the standing share and a quarter of the rest", mine.getGridDraw(),
                nameplate * (standing + (1 - standing) * .25));
        month(g);
        staff(g, mine, 1);
        check("premise: the field worked out, the mine still fully staffed", mine.outputRow(Good.IRON).produced == 0 && mine.getAverageFill() == 1);
        near("on a worked-out field it draws its standing share, staffed or not", mine.getGridDraw(), nameplate * standing);
        near("...the load by the difference", load - grid(g).getConsumption(), nameplate * (1 - standing));
        near("...the bill too", bill - mine.getElectricityCost(), nameplate * (1 - standing));
    }

    /* ============================ 3. no inputs ============================ */

    static void noInputs() {
        out.println("\n--- 3. a works whose month ordered no inputs draws its standing share, and the forecast keeps it running ---");
        Game g = CopperBufferCheck.fixture("powerdraw", 11, 9);
        CopperRefining cr = g.getSectors().copperRefining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        double nameplate = t.powerBought(), standing = PowerDraw.COPPER_WORKS;
        staff(g, cr, 1);
        month(g);
        staff(g, cr, 1);
        Sector.Output cu = cr.outputRow(Good.COPPER);
        double made = cu.produced + cu.exportBound + cu.captive;
        out.printf("dear anode: made %,.3f t; activity %.9f, planned %.9f; draw %,.3f of %,.3f kW%n", made, cr.powerActivity(t), cr.plannedActivity(t),
                cr.getGridDraw(), nameplate);
        check("premise: a fully staffed refinery whose anode costs more than its cathode fetches orders none and makes none", made == 0 && nameplate > 0);
        near("it draws its standing share", cr.getGridDraw(), nameplate * standing);
        near("...its bill the same", cr.getElectricityCost(), nameplate * standing);
        same("the activity a forecast plans for is the run its hands and its city allow", cr.plannedActivity(t), PowerDraw.activity(rate(cr)));
        near("...so the planned load is over the load by what the order took off it", grid(g).getPlannedConsumption() - grid(g).getConsumption(),
                t.powerBought(cr.plannedActivity(t)) - t.powerBought(cr.powerActivity(t)));
        near("...and the bill a unit is costed at is the run's, not the idle month's", cr.getElectricityCostAtRun(), t.powerBought(cr.plannedActivity(t)));

        // ...the same works on an anode worth running for, and a home demand it makes part of its rate for.
        Game h = CopperBufferCheck.fixture("powerdraw-part", 11, 9);
        CopperRefining part = h.getSectors().copperRefining();
        double home = part.madeAtRate(Good.COPPER) / (4 * Sector.STOCK_MONTHS);
        h.getMarkets().get(Good.COPPER).strike(0, 0, home);
        staff(h, part, 1);
        month(h);
        staff(h, part, 1);
        Sector.Output row = part.outputRow(Good.COPPER);
        double ran = (row.produced + row.exportBound + row.captive) / part.getCapacity(Good.COPPER);
        out.printf("home demand for a quarter: made %.6f of nameplate; activity %.6f%n", ran, part.powerActivity(t));
        check("premise: the month's order cut the run to part of it", ran > .01 && ran < .9);
        near("ordered in part, its activity is what it made of its nameplate", part.powerActivity(t), ran);
        near("...and it draws the standing share and that of the rest", part.getGridDraw(), nameplate * (standing + (1 - standing) * ran));
    }

    /** A sector's operating rate with its power whole. */
    static double rate(Sector s) {
        s.setEnergyRatio(1);
        return s.getOperatingRate();
    }

    /* ----- the works whose buildings make their goods together ----- */

    static void together() {
        out.println("\n--- 3b. a refinery's buildings and a coal preparation plant run as their sector's line does ---");
        Game g = RefineryViewCheck.town("powerdraw-refinery", 0, "Cracking Unit");
        Refining oil = g.getSectors().refining();
        BuildingsTemplate topping = template(g, "Oil Refinery"), unit = template(g, "Cracking Unit");
        PublicLicenceCheck.months(g, 3);
        staff(g, oil, .6);
        month(g);
        oil.setEnergyRatio(1);
        double run = oil.getOperatingRate();
        double feed = oil.unitFeed(false)[unit.refineryUnit().ordinal()], took = oil.flow().run(unit.refineryUnit());
        double cracked = run * Math.min(1, took / feed);
        out.printf("run %.6f (its plant's rate %.6f); the cracker's feed %,.0f of %,.0f; activities %.6f and %.6f%n", run, oil.plantRate(), took, feed,
                oil.powerActivity(topping), oil.powerActivity(unit));
        check("premise: the refinery ran part of its month, the cracker standing", run > 0 && run < 1 && feed > 0);
        near("the crude unit's activity is the refinery's run", oil.powerActivity(topping), run);
        near("...the cracker's is the share of its feed the run gave it", oil.powerActivity(unit), cracked);
        near("...and the two draw the standing share and that of the rest", oil.getGridDraw(),
                bare(g, oil, x -> x == topping ? run : x == unit ? cracked : oil.powerActivity(x)));
        near("...its products' bill the month's as it ran", oil.getElectricityCostAtRun(), oil.getElectricityCost());
        staff(g, oil, 0);
        month(g);
        check("premise: no hands", oil.getAverageFill() == 0);
        near("with no hands the whole refinery draws its standing share", oil.getGridDraw(), bare(g, oil, x -> 0));
        BuildingManager at = g.getBuildingManager();
        near("...which is the refineries' of the crude unit's and the cracker's", bare(g, oil, x -> x == topping || x == unit ? 0 : 1) - bare(g, oil, x -> 1),
                -(1 - PowerDraw.REFINERY) * (at.getQuantity(topping.getId()) * topping.powerBought() + at.getQuantity(unit.getId()) * unit.powerBought()));

        Game c = CoalMiningCheck.coalTown("powerdraw-coal", 3);
        ham.citybuildersim.sectors.CoalMining coal = c.getSectors().coalMining();
        BuildingManager b = c.getBuildingManager();
        BuildingsTemplate plant = b.getTemplate(ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT),
                longwall = b.getTemplate(ham.citybuildersim.sectors.CoalMining.UNDERGROUND_MINE);
        quietly(() -> {
            b.addStack(longwall, 1, true);
            b.addStack(plant, 1, true);
        });
        staff(c, coal, 1);
        month(c);
        Sector.Output ck = coal.outputRow(Good.COKING_COAL);
        ham.citybuildersim.sectors.CoalMining.Flow lift = coal.lift();
        double share = (ck.planned + ck.exportBound) / lift.coking();
        out.printf("washed %,.0f t of %,.0f t, coking's order %.6f; the plant's activity %.6f, the longwall's %.6f%n", lift.washed(), lift.wash(), share,
                coal.powerActivity(plant), coal.powerActivity(longwall));
        check("premise: one longwall's raw coal fills part of the plant's wash", lift.washed() > 0 && lift.washed() < lift.wash() && share > 0);
        near("the plant's activity is the share of its wash the raw coal it was ordered filled", coal.powerActivity(plant),
                coal.getOperatingRate() * lift.washed() / lift.wash() * share);
        near("...and it draws the standing share and that of the rest", coal.powerBought(plant),
                plant.powerBought() * (PowerDraw.COAL_MINE + (1 - PowerDraw.COAL_MINE) * coal.powerActivity(plant)));
    }

    /* ----- what a works sells, what it takes at high voltage, and a flow good's shortfall ----- */

    static void sold() {
        out.println("\n--- 3c. a works' surplus and its share at high voltage are of the same activity, and a works short of its feed draws for what came ---");
        // MaterialsCheck's power town: bakeries handed power of their own, three times the big ones' draw.
        Game g = MaterialsCheck.powerTown(GameFiles.scratch("powerdraw-sold"), 3);
        Sector makers = g.getSectors().byKey(Sectors.INDUSTRY);
        BuildingsTemplate big = template(g, "Industrial Bakery");
        staff(g, makers, .5);
        month(g);
        double a = makers.powerActivity(big), n = g.getBuildingManager().getQuantity(big.getId());
        out.printf("activity %.6f; the bakeries sell the grid %.2f kW of %.2f at full%n", a, makers.getPowerSurplus(), n * big.powerSold());
        check("premise: the bakeries make more than they draw, and ran part of their month", big.powerSold() > 0 && a > 0 && a < 1);
        near("their own plant follows the run and so does what they sell: its making less the draw, both at the activity", makers.getPowerSurplus(),
                n * Math.max(0, big.getGen() * a - big.getElectricityConsumption() * (PowerDraw.FOOD + (1 - PowerDraw.FOOD) * a)));
        near("...and the grid is sold the same", grid(g).getWorksPower(), makers.getPowerSurplus());
        held(g, "a month of the works that make power");

        // No sector of the catalogue holds both a high voltage works and another, so the fixture moves a quarry into the bakeries'.
        BuildingsTemplate quarry = template(g, "Quarry");
        quietly(() -> {
            big.setGen(0);
            quarry.setSector(Sectors.INDUSTRY);
            g.getBuildingManager().addStack(quarry, 1, true);
        });
        staff(g, makers, .5);
        month(g);
        double mix = quarry.powerBought(makers.powerActivity(quarry));
        double all = bare(g, makers, makers::powerActivity), whole = bare(g, makers, x -> 1);
        out.printf("the quarry's draw %.2f of the sector's %.2f: %.4f at the activities, %.4f at nameplate%n", mix, all, mix / all, quarry.powerBought() / whole);
        check("premise: a sector with both, whose share at the activities is not its nameplate's", mix > 0 && mix < all && !near(mix / all, quarry.powerBought() / whole));
        near("the share it takes at high voltage is its high voltage works' of the draw as it ran", makers.getHighVoltageShare(), mix / all);

        // A Scrap Yard makes what old steel arose: a flow good short of its feed, no field of its own.
        Game y = MaterialsCheck.town("powerdraw-scrap");
        HeavyIndustry heavy = y.getSectors().heavyIndustry();
        BuildingsTemplate yard = y.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD);
        quietly(() -> y.buildStack(yard, 1, true));
        PublicLicenceCheck.months(y, 3);
        staff(y, heavy, 1);
        y.getOldMetal().carsScrapped(.25 * yard.oldMetal(Good.STEEL) / OldMetal.STEEL_A_CAR / OldMetal.RECOVERY);
        double arose = y.getOldMetal().available();
        month(y);
        Sector.Output scrap = heavy.outputRow(Good.SCRAP);
        double came = (scrap.produced + scrap.captive) / yard.makes(Good.SCRAP);
        out.printf("%,.0f t of old steel arose; the yard made %.6f of its nameplate, activity %.6f%n", arose, came, heavy.powerActivity(yard));
        check("premise: the yard's feed held it under its hands", came > 0 && came < .9 * heavy.getOperatingRate());
        near("a yard short of old steel draws for the share it made", heavy.powerActivity(yard), came);
        near("...the standing share and that of the rest", heavy.powerBought(yard),
                yard.powerBought() * (PowerDraw.IRON_AND_STEEL + (1 - PowerDraw.IRON_AND_STEEL) * came));
    }

    /* ============================ 4. staffing ============================ */

    static void staffing() {
        out.println("\n--- 4. a building with nothing to make draws for its staffing ---");
        Game g = new Game(GameFiles.scratch("powerdraw-shop"));
        quietly(() -> {
            g.newGame();
            g.getBuildingManager().addStack(template(g, "Small Grocery Store"), 3, true);
        });
        Sector shops = g.getSectors().byKey(Sectors.RETAIL);
        BuildingsTemplate t = template(g, "Small Grocery Store");
        double whole = bare(g, shops, x -> 1);
        for (double share : new double[] { 1, .35, 0 }) {
            staff(g, shops, share);
            month(g);
            staff(g, shops, share);
            near("a shop with " + share + " of its posts filled is at that activity", shops.powerActivity(t), share);
            near("...planned the same", shops.plannedActivity(t), share);
            near("...and draws the standing share and that of the rest", shops.getGridDraw(), whole * (PowerDraw.SHOP + (1 - PowerDraw.SHOP) * share));
        }
        quietly(() -> g.getBuildingManager().addStack(template(g, "House"), 5, true));
        Sector homes = g.getSectors().byKey(Sectors.REAL_ESTATE);
        month(g);
        same("a home keeps its whole draw", homes.getGridDraw(), bare(g, homes, x -> 1));
        check("premise: the homes draw", homes.getGridDraw() > 0);
    }

    /* ============================ 5. the power's own ratio ============================ */

    static void brownout() {
        out.println("\n--- 5. a brownout lowers no load: the power's own ratio is not in the activity ---");
        Game g = GroundInputCheck.ironTown("powerdraw-brownout", 5_000_000);
        Mining mine = g.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        staff(g, mine, 1);
        mine.setEnergyRatio(.3);
        month(g);
        double made = mine.outputRow(Good.IRON).produced, cap = mine.getCapacity(Good.IRON);
        double cost = mine.getElectricityCost();
        out.printf("at .3 of its power: made %,.1f of %,.1f t; activity %.6f; load %,.3f%n", made, cap, mine.powerActivity(t), grid(g).getConsumption());
        check("premise: a mine on three tenths of its power made three tenths", near(made, .3 * cap));
        same("...it asks the grid for a whole month's power all the same", mine.getGridDraw(), t.powerBought());
        mine.setPricePerWatt(1);
        mine.setPowerSeason(1);
        mine.setEnergyRatio(.3);
        near("...and is billed for the three tenths it was served, once", mine.getElectricityCost(), .3 * t.powerBought());
        check("premise: its bill is a bill", cost >= 0);
    }

    /* ============================ 6. the forecast ============================ */

    static void forecast() {
        out.println("\n--- 6. the forecast reads the planned load, never under the load ---");
        Game g = CopperBufferCheck.fixture("powerdraw-forecast", 11, 9);
        CopperRefining cr = g.getSectors().copperRefining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        staff(g, cr, 1);
        month(g);
        UtilitiesHandler u = grid(g);
        check("premise: the refinery stands idle by order, so the planned load is over the load", u.getPlannedConsumption() > u.getConsumption());
        near("the load is the bare sum at the settled activities", u.getConsumption(), bareLoad(g, false));
        near("...and the planned load the bare sum at the planned ones", u.getPlannedConsumption(), bareLoad(g, true));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        double[] now = BuildAdvice.supplyDemand(g, power, Map.of(), BuildAdvice.NOW);
        double held = u.getPlannedConsumption();
        double growth = now[1] / held;
        u.setPlannedConsumption(held + 1000);
        double[] more = BuildAdvice.supplyDemand(g, power, Map.of(), BuildAdvice.NOW);
        u.setPlannedConsumption(held);
        out.printf("the advice's demand %,.3f on a planned load of %,.3f; 1,000 kW more planned asks %,.3f more%n", now[1], held, more[1] - now[1]);
        check("the power the city is advised to build for is the planned load's", growth >= 1 - 1e-9 && more[1] - now[1] >= 1000 * (1 - 1e-9), growth + ", " + (more[1] - now[1]));
        BuildAdvice.Measure wires = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        double[] gridNow = BuildAdvice.supplyDemand(g, wires, Map.of(), BuildAdvice.NOW);
        u.setPlannedConsumption(held + 1000);
        double[] gridMore = BuildAdvice.supplyDemand(g, wires, Map.of(), BuildAdvice.NOW);
        u.setPlannedConsumption(held);
        check("...and the wires' too", gridMore[1] > gridNow[1], gridMore[1] + " against " + gridNow[1]);
    }

    /* ============================ 7. the electrolysers ============================ */

    static void electrolysers() {
        out.println("\n--- 7. the electrolysers' saving falls with the works that has it ---");
        Game g = ElectrolyserCheck.city("powerdraw-electrolyser", ElectrolyserCheck.WORKS);
        HeavyIndustry heavy = g.getSectors().heavyIndustry();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(HeavyIndustry.HYDROGEN_WORKS);
        ElectrolyserCheck.at(g, ElectrolyserCheck.fe10());
        quietly(() -> {
            ElectrolyserCheck.works(g).setUnfitted(ElectrolyserCheck.PIECE, 0);
            g.getEquipmentForms().apply(g);
            heavy.forgetActivity();
            g.getServicesManager().setElectrolyserSaving(heavy.getGridUnitsSaved(), heavy.getGridUnitsPlanned());
        });
        books(g);
        double saving = heavy.getElectrolyserUnitsSaved(), drawFull = heavy.getGridDraw();
        double before = bareLoad(g, false) - grid(g).getConsumption();
        out.printf("all fitted, whole: the works save %,.3f kW of their draw; the load is %,.3f kW under the buildings'%n", saving, before);
        check("premise: every works fitted, they save some of their draw", saving > 0);
        near("premise: ...which the load is under the buildings' by", before, g.getServicesManager().getElectrolyserSaving());
        staff(g, heavy, 0);
        quietly(heavy::settleActivity);
        books(g);
        double idle = PowerDraw.IRON_AND_STEEL;
        near("idle, the works save the standing share of it", heavy.getElectrolyserUnitsSaved(), saving * idle);
        near("...the utility is told as the activity is settled", g.getServicesManager().getElectrolyserSaving(), heavy.getGridUnitsSaved());
        near("...so the load is under the buildings' by that and no more", bareLoad(g, false) - grid(g).getConsumption(), heavy.getGridUnitsSaved());
        near("...and the sector's own draw is its buildings' less it, never under 0", heavy.getGridDraw(),
                Math.max(0, bare(g, heavy, heavy::powerActivity) - heavy.getElectrolyserUnitsSaved()));
        near("...the standing share of what it drew whole", heavy.getGridDraw(), drawFull * idle);
        check("premise: the works' activity is none", heavy.powerActivity(t) == 0);

        // ...and a month played, the saving held from a whole month as it begins: what the load keeps is the month's own.
        heavy.forgetActivity();
        quietly(() -> g.getEquipmentForms().apply(g));
        double whole = g.getServicesManager().getElectrolyserSaving();
        PublicLicenceCheck.months(g, 1);
        out.printf("a month played: activity %.6f, the utility's saving %,.1f kW of a whole works' %,.1f%n", heavy.powerActivity(t),
                g.getServicesManager().getElectrolyserSaving(), whole);
        check("premise: the month's activity is not the whole of it", heavy.powerActivity(t) < 1 && whole > 0);
        held(g, "a month of the electrolysers");
    }

    /* ============================ 8. played months ============================ */

    /** Every held figure that reads the load, against the bare reading of the standing buildings at the activity the month settled. */
    static void held(Game g, String when) {
        boolean draws = true, atRun = true, surplus = true, hv = true;
        String bad = "";
        double sum = 0;
        for (Sector s : g.getSectors().all()) {
            double kw = bare(g, s, s::powerActivity);
            double run = bare(g, s, s::plannedActivity);
            if (s instanceof HeavyIndustry h) {
                kw = Math.max(0, kw - h.getElectrolyserUnitsSaved());
                run = Math.max(0, run - h.getElectrolyserUnitsPlanned());
            }
            double steam = 1 - s.getSteamShare();
            if (!near(s.getGridDraw(), kw * steam)) { draws = false; bad += " " + s.key() + " " + s.getGridDraw() + " v " + kw * steam; }
            sum += s.getGridDraw();
            if (!(s instanceof Refining) && run > 0 && s.getGridDraw() > 0) {
                double ratio = s.getElectricityCostAtRun() * s.getGridDraw(), want = s.getElectricityCost() * run * steam;
                if (Math.abs(ratio - want) > 1e-9 * Math.max(1, Math.abs(want))) { atRun = false; bad += " " + s.key() + " run " + ratio + " v " + want; }
            }
            double sold = g.getBuildingManager().totalBySector(s.key(), t -> BuildingsTemplate.isBilledForUtilities(t) ? t.powerSold(s.powerActivity(t)) : 0);
            if (!near(s.getPowerSurplus(), sold)) { surplus = false; bad += " " + s.key() + " sells " + s.getPowerSurplus() + " v " + sold; }
            double all = bare(g, s, s::powerActivity);
            double high = g.getBuildingManager().totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) && BuildingsTemplate.isHighVoltage(t) ? t.powerBought(s.powerActivity(t)) : 0);
            if (!near(s.getHighVoltageShare(), all > 0 ? high / all : 0)) { hv = false; bad += " " + s.key() + " hv"; }
        }
        UtilitiesHandler u = grid(g);
        check(when + ": every sector's draw is its buildings' at the activity settled, the steam share and the saving off it", draws, bad);
        check(when + ": ...the draw a unit is costed at is the planned run's", atRun, bad);
        check(when + ": ...what its works sell, and its share at high voltage, the same activity's", surplus && hv, bad);
        near(when + ": the draw the utility invoices is the sectors' draws", u.getBilledElectricityDraw(), sum);
        double steamed = 0;
        for (Sector s : g.getSectors().all()) steamed += bare(g, s, s::powerActivity) * s.getSteamShare();
        near(when + ": the load is every building's draw at it, less what is turned with steam and saved", u.getConsumption(),
                Math.max(0, bareLoad(g, false) - steamed - g.getServicesManager().getElectrolyserSaving()));
        check(when + ": the planned load is at or over the load", u.getPlannedConsumption() >= u.getConsumption());
        double[] works = { 0, 0 };
        quietly(() -> works[0] = g.getBuildingManager().getTotalDouble(t -> {
            Sector s = t.isOwnedBySector() ? g.getSectors().byKey(t.getSector()) : null;
            return s == null ? t.powerSold() : t.powerSold(s.powerActivity(t));
        }));
        near(when + ": the works' power the grid is sold is theirs at it", u.getWorksPower(), works[0]);
        near(when + ": the electrolysers' saving held for the load is the works' own", g.getServicesManager().getElectrolyserSaving(),
                g.getSectors().heavyIndustry().getGridUnitsSaved());
    }

    static Game playedTown(String label) {
        Game g = MaterialsCheck.town(label);
        quietly(() -> {
            LandManager land = g.getLandManager();
            BuildingManager b = g.getBuildingManager();
            land.restoreSites(Resource.IRON, 1, 5_000_000);
            b.addStack(b.getTemplate(Mining.IRON_MINE), 1, true);
        });
        return g;
    }

    static void played() throws Exception {
        out.println("\n--- 8. played months: every held figure is the bare reading at the activity settled, the bill is the load's, the audit closes ---");
        Game g = playedTown("powerdraw-played");
        Mining mine = g.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        for (int m = 1; m <= 6; m++) {
            // ...the figures warmed, and the ground gone under the mine in month 4: the activity moves and every one of them must follow.
            grid(g).getConsumption();
            if (m == 4) g.getLandManager().restoreSites(Resource.IRON, 1, 0);
            double expected = 0;
            PublicLicenceCheck.months(g, 1);
            String when = "month " + m;
            double made = mine.outputRow(Good.IRON).produced, cap = mine.getCapacity(Good.IRON);
            out.printf("%s: the mine made %,.1f of %,.1f t, activity %.6f, draws %,.1f kW; load %,.1f, planned %,.1f%n", when, made, cap, mine.powerActivity(t),
                    mine.getGridDraw(), grid(g).getConsumption(), grid(g).getPlannedConsumption());
            if (m >= 4) near(when + ": the mine on a worked-out field draws its standing share", mine.getGridDraw(), t.powerBought() * PowerDraw.METAL_MINE + expected);
            held(g, when);
            MoneyAudit.Result r = g.getLastMoneyAudit();
            double revenue = r.figure("chk utility revenue"), bills = r.figure("chk sector utility bills");
            check(when + ": the utility's revenue is the sectors' bills, to the cent", Math.abs(revenue - bills) < .005 / 1000, revenue + " against " + bills);
            check(when + ": the money audit closes", Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()), String.valueOf(r.residual));
        }
    }

    /* ============================ 9. the save ============================ */

    static void saved() throws Exception {
        out.println("\n--- 9. a save and a reload, to the bit; a save from before PL1 draws whole ---");
        Game g = playedTown("powerdraw-saved");
        PublicLicenceCheck.months(g, 2);
        g.getLandManager().restoreSites(Resource.IRON, 1, 0);
        PublicLicenceCheck.months(g, 1);
        Mining mine = g.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        GameFiles files = g.getGameFiles();
        boolean written = g.saveGame(SLOT, "the draw at the settled activity").ok;
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(SLOT));
        check("fixture: a town with an idle mine saved in its scratch folder's slot " + SLOT, written && mine.powerActivity(t) == 0 && mine.getGridDraw() > 0);
        boolean activity = true, planned = true, draws = true, bills = true;
        for (Sector s : g.getSectors().all()) {
            Sector b = back.getSectors().byKey(s.key());
            for (BuildingsTemplate x : g.getBuildingManager().getTemplatesBySector(s.key())) {
                BuildingsTemplate y = back.getBuildingManager().getTemplate(x.getId());
                activity &= b.powerActivity(y) == s.powerActivity(x);
                planned &= b.plannedActivity(y) == s.plannedActivity(x);
            }
            draws &= b.getGridDraw() == s.getGridDraw() && b.getPowerSurplus() == s.getPowerSurplus();
            bills &= b.getElectricityCost() == s.getElectricityCost() && b.getElectricityCostAtRun() == s.getElectricityCostAtRun();
        }
        check("loaded, every building's activity is the one settled, to the bit, and the one planned", activity && planned);
        check("...every sector's draw, what it sells and its bills, to the bit", draws && bills);
        same("...the load", grid(back).getConsumption(), grid(g).getConsumption());
        same("...the planned load", grid(back).getPlannedConsumption(), grid(g).getPlannedConsumption());
        same("...the draw invoiced", grid(back).getBilledElectricityDraw(), grid(g).getBilledElectricityDraw());
        same("...and the works' power", grid(back).getWorksPower(), grid(g).getWorksPower());
        PublicLicenceCheck.months(g, 1);
        PublicLicenceCheck.months(back, 1);
        boolean statements = true;
        for (Sector s : g.getSectors().all()) statements &= back.getSectors().byKey(s.key()).statement().electricity == s.statement().electricity;
        check("the next month's power bills are the unsaved city's, to the bit", statements);
        same("...and its load", grid(back).getConsumption(), grid(g).getConsumption());

        // ...and the same save with nothing settled in it.
        java.nio.file.Path file = files.saveFile(SLOT);
        String text = java.nio.file.Files.readString(file);
        com.google.gson.JsonObject j = com.google.gson.JsonParser.parseString(text).getAsJsonObject();
        int[] taken = { 0 };
        strip(j, taken);
        java.nio.file.Files.writeString(file, new com.google.gson.Gson().toJson(j));
        Game old = new Game(files);
        quietly(() -> old.loadGameSave(SLOT));
        java.nio.file.Files.writeString(file, text);
        Mining oldMine = old.getSectors().mining();
        check("fixture: the save's activities taken out of it, " + taken[0] + " of them", taken[0] > 0);
        same("a save from before PL1 draws whole until its first month settles it", oldMine.getGridDraw(),
                old.getBuildingManager().getTemplate(Mining.IRON_MINE).powerBought());
        PublicLicenceCheck.months(old, 1);
        near("...and after it, its standing share", oldMine.getGridDraw(), t.powerBought() * PowerDraw.METAL_MINE);
    }

    /** Every powerActivity and powerPlanned taken out of a save. */
    static void strip(com.google.gson.JsonElement e, int[] taken) {
        if (e.isJsonObject()) {
            com.google.gson.JsonObject o = e.getAsJsonObject();
            for (String field : new String[] { "powerActivity", "powerPlanned" }) if (o.remove(field) != null) taken[0]++;
            for (String k : o.keySet()) strip(o.get(k), taken);
        } else if (e.isJsonArray()) {
            for (com.google.gson.JsonElement x : e.getAsJsonArray()) strip(x, taken);
        }
    }
}
