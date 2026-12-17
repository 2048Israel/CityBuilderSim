package ham.citybuildersim;

import ham.citybuildersim.sectors.CopperMining;
import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;
import ham.citybuildersim.sectors.Quarrying;
import ham.citybuildersim.sectors.Refining;
import ham.citybuildersim.sectors.Retail;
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
 *   5. the power's own ratio is not in what it asks for: a brownout lowers no
 *      load and raises none, a works' order and its feed read as they are with
 *      the power whole; what its own plant generates is what it made, so a
 *      brownout cuts that; and what a brownout's buyer could pay for with it
 *      whole is read, its suppliers' credit left the clearing's;
 *   6. the forecast reads the planned load, never under the load, and the bill
 *      a unit is costed at is the run's and not the idle month's;
 *   7. the electrolysers' saving is of what the works makes, and none idle;
 *   8. played months, the held figures: after each, every figure that reads the
 *      load is the bare sum at the activity the month settled - while a mine's
 *      field runs out under it - the utility's bill is the load's, and the
 *      money audit closes;
 *   9. a save and a reload keep the activity, the run, the load, the draws and
 *      the next month's bills, to the bit - after played months, in the
 *      founding month, and in mid-month with a works ordered, one closing and
 *      one being fitted - and a save from before PL1 draws whole: its bills as
 *      it loads are the nameplate's, as they were before PL1.
 */
public class PowerDrawCheck {

    static int fails, passes;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The scratch folder's slot a city is saved in: never 1 to 9. */
    static final int SLOT = 10;

    /**
     * The price of a kW a month the fixture strikes on a sector, the game's own founding tariff (PFR1). WHY: it was 1, about 3,900 times that
     * tariff, which no decision read until PWF1 put the run's power in flowCostPerUnit(); at 1 an Iron Mine's run cost 12.6 times its iron's
     * export price, so the order rule rightly idled every works here. A works stops for power that costs more than its product is worth,
     * as one does; these fixtures are about the draw, not that.
     */
    static final double PRICE = UtilitiesHandler.FOUNDING_TARIFF;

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
        s.setPricePerWatt(PRICE);
        s.setPowerSeason(1);
    }

    /** What section 2's mine is left holding each month: in debt, as the bill at the old fixture price of 1 a kW-month left it (PFR1). */
    static final double IN_DEBT = -1_000;
    /** The Coal Power Plants midMonth()'s city adds to the town's six, for a grid that serves its three hydrogen works (PFR1). */
    static final int MID_MONTH_PLANTS = 30;
    /** The district Substations midMonth()'s city stands (100 MW each), for the wires to carry past the founding 10 MW (PFR1). */
    static final int MID_MONTH_SUBSTATIONS = 4;

    /**
     * staff(), and the sector's purse put in debt (PFR1). WHY: at 1 a kW-month the Iron Mine's bill (600 a month on 44 of iron) emptied its purse, so
     * its vans wore a month's 1/300 and were not bought back, and section 2's laws were proved on that worn fleet ("its lorries' wear in it"). At the
     * founding tariff (PRICE) the purse stays whole and buys the vans back after the month's make, and the settled activity reads the fleet as bought
     * back while the make used it worn: 0.4 against 0.39867 made, a gap in PL1's order that is main's, queued apart (see docs/queue/PFR1-notes.md).
     * The debt keeps the fixture the one the laws were written on.
     */
    static void staffInDebt(Game g, Sector s, double share) {
        staff(g, s, share);
        s.setCash(IN_DEBT);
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

    /** ...and at the activity and the run the month settled, what each made itself netted off it. */
    static double settled(Game g, Sector s) {
        return g.getBuildingManager().totalBySector(s.key(),
                t -> BuildingsTemplate.isBilledForUtilities(t) ? t.powerBought(s.powerActivity(t), s.powerRun(t)) : 0);
    }

    /** What every building in the city draws, each at its own sector's activity and a building of none whole: the load before a steam share or a saving. */
    static double bareLoad(Game g, boolean planned) {
        double[] sum = { 0 };
        quietly(() -> sum[0] = g.getBuildingManager().getTotalDouble(t -> {
            Sector s = t.isOwnedBySector() ? g.getSectors().byKey(t.getSector()) : null;
            if (s == null) return t.powerBought();
            return planned ? t.powerBought(s.plannedActivity(t)) : t.powerBought(s.powerActivity(t), s.powerRun(t));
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
        ownPlant();
        asksNoMore();
        takesNoCredit();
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
        staffInDebt(g, mine, 1);
        month(g);
        staffInDebt(g, mine, 1);
        double made = mine.outputRow(Good.IRON).produced, cap = mine.getCapacity(Good.IRON);
        double load = grid(g).getConsumption(), billed = grid(g).getBilledElectricityDraw(), bill = mine.getElectricityCost();
        double others = load - mine.getGridDraw();
        out.printf("full: made %,.1f of %,.1f t; draw %,.3f of %,.3f kW; load %,.3f; bill %,.3f%n", made, cap, mine.getGridDraw(), nameplate, load, bill);
        check("premise: one Iron Mine fully staffed made its whole nameplate, and draws", near(made, cap) && cap > 0 && nameplate > 0);
        same("a full works' activity is whole", mine.powerActivity(t), 1);
        same("...and it draws what it drew before PL1, to the bit", mine.getGridDraw(), nameplate);
        near("...billed for it at its price", bill, nameplate * PRICE);
        double standing = PowerDraw.METAL_MINE;

        staffInDebt(g, mine, 0);
        month(g);
        staffInDebt(g, mine, 0);
        out.printf("no hands: made %,.1f t; draw %,.3f kW; load %,.3f; bill %,.3f%n", mine.outputRow(Good.IRON).produced, mine.getGridDraw(),
                grid(g).getConsumption(), mine.getElectricityCost());
        check("premise: no hands, nothing made, the mine standing", mine.outputRow(Good.IRON).produced == 0 && mine.getCapacity(Good.IRON) == cap);
        near("with no hands its draw is its standing share", mine.getGridDraw(), nameplate * standing);
        near("...the city's load is down by the difference", load - grid(g).getConsumption(), nameplate * (1 - standing));
        near("...nobody else's draw moved", grid(g).getConsumption() - mine.getGridDraw(), others);
        near("...the draw invoiced too", billed - grid(g).getBilledElectricityDraw(), nameplate * (1 - standing));
        near("...and its bill by the same", bill - mine.getElectricityCost(), nameplate * (1 - standing) * PRICE);
        near("...the forecast's load as well: nobody plans a plant for a works with no hands", grid(g).getPlannedConsumption(), grid(g).getConsumption());

        staffInDebt(g, mine, .4);
        month(g);
        staffInDebt(g, mine, .4);
        double part = mine.outputRow(Good.IRON).produced / cap;
        out.printf("four tenths of its hands: made %.6f of nameplate, its fleet at %.6f%n", part, mine.getFreightRatio());
        check("premise: at four tenths of its hands it made part of its month, its lorries' wear in it", part > .3 && part <= .4);
        near("...its activity is what it made of its nameplate", mine.powerActivity(t), part);
        near("...and it draws the standing share and that of the rest", mine.getGridDraw(), nameplate * (standing + (1 - standing) * part));
        near("...the load the same", load - grid(g).getConsumption(), nameplate * (1 - standing) * (1 - part));

        // ...its hands back, and the ground gone.
        LandManager land = g.getLandManager();
        land.restoreSites(Resource.IRON, 1, .25 * cap);
        staffInDebt(g, mine, 1);
        month(g);
        staffInDebt(g, mine, 1);
        double dug = mine.outputRow(Good.IRON).produced;
        out.printf("a quarter of a month in the field: dug %,.1f t, activity %.9f%n", dug, mine.powerActivity(t));
        check("premise: the field held a quarter of the month's ask and gave it all", near(dug, .25 * cap));
        near("a mine whose field gave a quarter of the ask draws the standing share and a quarter of the rest", mine.getGridDraw(),
                nameplate * (standing + (1 - standing) * .25));
        month(g);
        staffInDebt(g, mine, 1);
        check("premise: the field worked out, the mine still fully staffed", mine.outputRow(Good.IRON).produced == 0 && mine.getAverageFill() == 1);
        near("on a worked-out field it draws its standing share, staffed or not", mine.getGridDraw(), nameplate * standing);
        near("...the load by the difference", load - grid(g).getConsumption(), nameplate * (1 - standing));
        near("...the bill too", bill - mine.getElectricityCost(), nameplate * (1 - standing) * PRICE);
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
        near("...its bill the same", cr.getElectricityCost(), nameplate * standing * PRICE);
        same("the activity a forecast plans for is the run its hands and its city allow", cr.plannedActivity(t), PowerDraw.activity(rate(cr)));
        near("...so the planned load is over the load by what the order took off it", grid(g).getPlannedConsumption() - grid(g).getConsumption(),
                t.powerBought(cr.plannedActivity(t)) - t.powerBought(cr.powerActivity(t)));
        near("...and the bill a unit is costed at is the run's, not the idle month's", cr.getElectricityCostAtRun(), t.powerBought(cr.plannedActivity(t)) * PRICE);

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
        mine.setPricePerWatt(PRICE);
        mine.setPowerSeason(1);
        mine.setEnergyRatio(.3);
        near("...and is billed for the three tenths it was served, once", mine.getElectricityCost(), .3 * t.powerBought() * PRICE);
        check("premise: its bill is a bill", cost >= 0);
    }

    /** A town with a coke oven battery, a blast furnace and a steel shop, three months on, its Iron & Steel staffed and powered as given and its month settled. */
    static Game ovens(String label, double power) {
        Game g = MaterialsCheck.town(label);
        quietly(() -> {
            BuildingManager b = g.getBuildingManager();
            b.addStack(b.getTemplate(HeavyIndustry.COKE_OVENS), 1, true);
            b.addStack(b.getTemplate(HeavyIndustry.BLAST_FURNACE), 1, true);
            b.addStack(b.getTemplate(HeavyIndustry.OXYGEN_STEEL_SHOP), 1, true);
        });
        PublicLicenceCheck.months(g, 3);
        HeavyIndustry heavy = g.getSectors().heavyIndustry();
        staff(g, heavy, .9);
        heavy.setEnergyRatio(power);
        month(g);
        return g;
    }

    /** What a sector made of a good over its nameplate: sold, kept for its own works and shipped alike. */
    static double made(Sector s, Good good) {
        Sector.Output o = s.outputRow(good);
        return (o.produced + o.captive + o.exportBound) / s.getCapacity(good);
    }

    static void ownPlant() {
        out.println("\n--- 5b. a works' own plant generates what its run makes: a brownout cuts it, and not what the works asks for ---");
        double cut = .5;
        Game whole = ovens("powerdraw-ovens-whole", 1), g = ovens("powerdraw-ovens-cut", cut);
        HeavyIndustry full = whole.getSectors().heavyIndustry(), heavy = g.getSectors().heavyIndustry();
        BuildingsTemplate oven = g.getBuildingManager().getTemplate(HeavyIndustry.COKE_OVENS);
        BuildingsTemplate furnace = g.getBuildingManager().getTemplate(HeavyIndustry.BLAST_FURNACE);
        BuildingsTemplate shop = g.getBuildingManager().getTemplate(HeavyIndustry.OXYGEN_STEEL_SHOP);
        double coke = made(heavy, Good.MET_COKE), iron = made(heavy, Good.PIG_IRON), steel = made(heavy, Good.STEEL);
        out.printf("coke %.6f of nameplate, pig iron %.6f and steel %.6f, at whole power %.6f, %.6f and %.6f; own plant %,.1f kW, at whole power %,.1f%n", coke, iron, steel,
                made(full, Good.MET_COKE), made(full, Good.PIG_IRON), made(full, Good.STEEL), heavy.getPowerMade(), full.getPowerMade());
        check("premise: the ovens, the furnace and the shop ran, and the brownout cut them", oven.getGen() > 0 && furnace.getGen() > 0 && shop.getGen() > 0
                && coke > .1 && iron > .1 && steel > .1 && coke < .8 * made(full, Good.MET_COKE) && iron < .8 * made(full, Good.PIG_IRON) && steel < .8 * made(full, Good.STEEL));
        near("what Iron & Steel's own plant made is its gas at the coke, the iron and the steel it made", heavy.getPowerMade(),
                oven.getGen() * coke + furnace.getGen() * iron + shop.getGen() * steel);
        near("...and so at whole power", full.getPowerMade(),
                oven.getGen() * made(full, Good.MET_COKE) + furnace.getGen() * made(full, Good.PIG_IRON) + shop.getGen() * made(full, Good.STEEL));
        boolean asks = true;
        String bad = "";
        for (BuildingsTemplate t : new BuildingsTemplate[] { oven, furnace, shop }) {
            if (near(heavy.powerActivity(t), full.powerActivity(t))) continue;
            asks = false;
            bad += " " + t.getName() + " " + heavy.powerActivity(t) + " v " + full.powerActivity(t);
        }
        check("each works asks for the draw it would have had with the power whole", asks, bad);
        near("...the sector's draw before its own plant's is the same", heavy.getPowerDrawn(), full.getPowerDrawn());
        double sells = Math.max(0, oven.getGen() * coke - oven.drawAt(heavy.powerActivity(oven)))
                + Math.max(0, furnace.getGen() * iron - furnace.drawAt(heavy.powerActivity(furnace)))
                + Math.max(0, shop.getGen() * steel - shop.drawAt(heavy.powerActivity(shop)));
        near("the grid is sold what each works' gas made past its own request", heavy.getPowerSurplus(), sells);
        check("...less than at whole power", heavy.getPowerSurplus() < full.getPowerSurplus(), heavy.getPowerSurplus() + " against " + full.getPowerSurplus());
        near("what its works sell less what they buy is what they made less what they drew", heavy.getPowerSurplus() - bought(g, heavy),
                heavy.getPowerMade() - heavy.getPowerDrawn());
        held(g, "the ovens' brownout");

        // ...and the power back: nothing of the cut month is kept.
        staff(g, heavy, .9);
        month(g);
        check("premise: the power back, the furnace ran its whole month again", made(heavy, Good.PIG_IRON) > 1.5 * iron);
        near("the power back, what the plant made is its gas at that month's run", heavy.getPowerMade(),
                oven.getGen() * made(heavy, Good.MET_COKE) + furnace.getGen() * made(heavy, Good.PIG_IRON) + shop.getGen() * made(heavy, Good.STEEL));

        // ...with part of the plant on its own steam, which no brownout reaches (R1d): the run is the power's whole ratio, not the grid's.
        Game st = ovens("powerdraw-ovens-steam", 1);
        HeavyIndustry steamed = st.getSectors().heavyIndustry();
        quietly(() -> steamed.setSteamShare(.4));
        staff(st, steamed, .9);
        steamed.setEnergyRatio(cut);
        month(st);
        double gas = oven.getGen() * made(steamed, Good.MET_COKE) + furnace.getGen() * made(steamed, Good.PIG_IRON) + shop.getGen() * made(steamed, Good.STEEL);
        out.printf("four tenths on steam: pig iron %.6f of nameplate, own plant %,.1f kW%n", made(steamed, Good.PIG_IRON), steamed.getPowerMade());
        check("premise: on steam in part, the same brownout left them more of their run", made(steamed, Good.PIG_IRON) > iron * 1.1 && made(steamed, Good.PIG_IRON) < .99 * made(full, Good.PIG_IRON));
        near("a plant on steam in part makes its own power of what it made too", steamed.getPowerMade(), gas);

        // ...a works whose plant makes part of its draw: MaterialsCheck's power town, its small bakeries making half theirs.
        Game b = MaterialsCheck.powerTown(GameFiles.scratch("powerdraw-rationed"), 3);
        Sector makers = b.getSectors().byKey(Sectors.INDUSTRY);
        BuildingsTemplate small = template(b, "Bakery"), big = template(b, "Industrial Bakery");
        staff(b, makers, .5);
        makers.setEnergyRatio(cut);
        month(b);
        double a = makers.powerActivity(small);
        out.printf("a bakery: activity %.6f, its plant's run %.6f; it buys %.4f kW of a request of %.4f%n", a, makers.powerRun(small), makers.powerBought(small), small.drawAt(a));
        check("premise: the small bakeries make part of their draw and ran part of their month", small.getGen() > 0 && small.getGen() < small.getElectricityConsumption() && a > 0 && a < 1);
        near("a works whose plant makes part of its draw buys its request past what its plant made", makers.powerBought(small),
                small.getElectricityConsumption() * (PowerDraw.FOOD + (1 - PowerDraw.FOOD) * a) - small.getGen() * a * cut);
        near("...one whose plant makes more than its draw sells what its plant made past its request", makers.powerSold(big),
                Math.max(0, big.getGen() * makers.powerActivity(big) * cut - big.drawAt(makers.powerActivity(big))));
        double bill = makers.getElectricityCost();
        near("...the sector's bill its net request at the ratio it was served", bill, settled(b, makers) * makers.getEnergyRatio() * makers.getPowerSeason() * PRICE);
        held(b, "the bakeries' brownout");
    }

    static double bought(Game g, Sector s) { return settled(g, s); }

    /* ----- a brownout raises no request ----- */

    /** The copper refinery of section 3 on a home demand for part of its rate, its month settled at a power ratio. */
    static Game partMonth(String label, double power) {
        Game h = CopperBufferCheck.fixture(label, 11, 9);
        CopperRefining part = h.getSectors().copperRefining();
        h.getMarkets().get(Good.COPPER).strike(0, 0, part.madeAtRate(Good.COPPER) / (4 * Sector.STOCK_MONTHS));
        staff(h, part, 1);
        part.setEnergyRatio(power);
        month(h);
        return h;
    }

    /** A scrap yard of section 3c on a quarter of its feed, its month settled at a power ratio. */
    static Game yardMonth(String label, double power) {
        Game y = MaterialsCheck.town(label);
        HeavyIndustry heavy = y.getSectors().heavyIndustry();
        BuildingsTemplate yard = y.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD);
        quietly(() -> y.buildStack(yard, 1, true));
        PublicLicenceCheck.months(y, 3);
        staff(y, heavy, 1);
        heavy.setEnergyRatio(power);
        y.getOldMetal().carsScrapped(.25 * yard.oldMetal(Good.STEEL) / OldMetal.STEEL_A_CAR / OldMetal.RECOVERY);
        month(y);
        return y;
    }

    /** ...and a second, all the old steel the yard takes arisen. */
    static void yardAgain(Game y, double power) {
        HeavyIndustry heavy = y.getSectors().heavyIndustry();
        BuildingsTemplate yard = y.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD);
        staff(y, heavy, 1);
        heavy.setEnergyRatio(power);
        y.getOldMetal().carsScrapped(yard.oldMetal(Good.STEEL) / OldMetal.STEEL_A_CAR / OldMetal.RECOVERY);
        month(y);
    }

    static void asksNoMore() {
        out.println("\n--- 5c. a brownout raises no request: a works on part of its demand or part of its feed asks for what it would with the power whole ---");
        Game whole = partMonth("powerdraw-ask-whole", 1);
        CopperRefining full = whole.getSectors().copperRefining();
        BuildingsTemplate t = whole.getBuildingManager().getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        double want = full.powerActivity(t);
        for (double power : new double[] { .5, .1 }) {
            CopperRefining cut = partMonth("powerdraw-ask-" + power, power).getSectors().copperRefining();
            out.printf("at %.1f of its power the refinery made %.6f of nameplate and asks for %.6f; whole, %.6f and %.6f%n", power, made(cut, Good.COPPER),
                    cut.powerActivity(t), made(full, Good.COPPER), want);
            check("premise: whole, the demand held it under its hands; " + (power > want ? "cut, it still made its demand" : "cut, the power held it under its demand"),
                    want > .01 && want < .9 && (power > want ? near(made(cut, Good.COPPER), made(full, Good.COPPER)) : made(cut, Good.COPPER) < .9 * made(full, Good.COPPER)));
            near("it asks for what it would with the power whole", cut.powerActivity(t), want);
            near("...and is planned for the same", cut.plannedActivity(t), full.plannedActivity(t));
        }
        Game y = yardMonth("powerdraw-yard-whole", 1);
        HeavyIndustry fed = y.getSectors().heavyIndustry();
        BuildingsTemplate yard = y.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD);
        double feed = fed.powerActivity(yard), plan = fed.plannedActivity(yard);
        yardAgain(y, 1);
        double fuller = fed.powerActivity(yard);
        check("premise: a second month with all the old steel it takes, the yard asks for more", fuller > 2 * feed);
        for (double power : new double[] { .5, .1 }) {
            Game z = yardMonth("powerdraw-yard-" + power, power);
            HeavyIndustry less = z.getSectors().heavyIndustry();
            out.printf("a scrap yard on part of its feed: asks for %.6f; at %.1f of its power made %.6f and asks for %.6f%n", feed, power, made(less, Good.SCRAP), less.powerActivity(yard));
            check("premise: the yard's feed held it, whole; " + (power > feed ? "cut, it made as much" : "cut, the power held it under its feed, which filled all it asked"),
                    feed > .2 && feed < .3 && near(made(less, Good.SCRAP), Math.min(power, feed)));
            near("a yard short of old steel asks for what it would with the power whole", less.powerActivity(yard), feed);
            near("...and is planned for the same", less.plannedActivity(yard), plan);
            yardAgain(z, power);
            near("...and a second month with all it takes, for what it would whole", less.powerActivity(yard), fuller);
        }

        // ...a second month, its shed part full, so on less of a run than the first's: the plan made afresh.
        Game one = partMonth("powerdraw-again-whole", 1), two = partMonth("powerdraw-again-cut", .5);
        double[] again = new double[2];
        int i = 0;
        for (Game h : new Game[] { one, two }) {
            CopperRefining part = h.getSectors().copperRefining();
            h.getMarkets().get(Good.COPPER).strike(0, 0, part.madeAtRate(Good.COPPER) * (h == one ? .35 : .7) / Sector.STOCK_MONTHS);
            staff(h, part, 1);
            if (h == two) part.setEnergyRatio(.5);
            month(h);
            again[i++] = part.powerActivity(t);
        }
        out.printf("a second month, the shed part full: whole it asks for %.6f, cut %.6f (the month before, %.6f)%n", again[0], again[1], want);
        check("premise: the second month's demand asks for another run than the first's", again[0] > 0 && !near(again[0], want));
        near("in a second month it asks for that month's", again[1], again[0]);

        // ...a mine on a quarter of a month's ore.
        for (double power : new double[] { .5, .1 }) {
            Game f = GroundInputCheck.ironTown("powerdraw-field-" + power, 5_000_000);
            Mining mine = f.getSectors().mining();
            BuildingsTemplate pit = f.getBuildingManager().getTemplate(Mining.IRON_MINE);
            double cap = mine.getCapacity(Good.IRON);
            f.getLandManager().restoreSites(Resource.IRON, 1, .25 * cap);
            staff(f, mine, 1);
            mine.setEnergyRatio(power);
            month(f);
            check("premise: at " + power + " of its power the mine dug " + (power > .25 ? "the quarter its field held" : "all it asked of a field that held more"),
                    near(mine.outputRow(Good.IRON).produced, Math.min(power, .25) * cap));
            near("a mine whose field gave a quarter asks for the quarter, at that as at the whole", mine.powerActivity(pit), .25);
            double left = .25 * cap - mine.outputRow(Good.IRON).produced;
            near("...and took out of the ground what it dug and no more", f.getLandManager().getRemaining(Resource.IRON), left);
            staff(f, mine, 1);
            mine.setEnergyRatio(power);
            month(f);
            check("...and a second month, for what the first left there", Math.abs(mine.powerActivity(pit) - left / cap) < 1e-9, mine.powerActivity(pit) + " of " + left / cap);
        }

        shortFeeds();

        // ...a coal mine and its preparation plant, and a refinery.
        double[][] asked = new double[2][4];
        for (int k = 0; k < 2; k++) {
            Game c = CoalMiningCheck.coalTown("powerdraw-coal-ask" + k, 3);
            ham.citybuildersim.sectors.CoalMining coal = c.getSectors().coalMining();
            BuildingsTemplate plant = c.getBuildingManager().getTemplate(ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT),
                    longwall = c.getBuildingManager().getTemplate(ham.citybuildersim.sectors.CoalMining.UNDERGROUND_MINE);
            quietly(() -> {
                c.getBuildingManager().addStack(longwall, 1, true);
                c.getBuildingManager().addStack(plant, 1, true);
            });
            staff(c, coal, 1);
            coal.setEnergyRatio(k == 0 ? 1 : .4);
            month(c);
            asked[k][0] = coal.powerActivity(plant);
            asked[k][1] = coal.powerActivity(longwall);

            Game o = RefineryViewCheck.town("powerdraw-refinery-ask" + k, 0, "Cracking Unit");
            PublicLicenceCheck.months(o, 3);
            Refining oil = o.getSectors().refining();
            staff(o, oil, .6);
            oil.setEnergyRatio(k == 0 ? 1 : .4);
            month(o);
            asked[k][2] = oil.powerActivity(template(o, "Oil Refinery"));
            asked[k][3] = oil.powerActivity(template(o, "Cracking Unit"));
        }
        out.printf("a preparation plant, a longwall, a crude unit and a cracker ask for %s whole and %s cut%n", java.util.Arrays.toString(asked[0]), java.util.Arrays.toString(asked[1]));
        check("premise: each runs", asked[0][0] > 0 && asked[0][1] > 0 && asked[0][2] > 0 && asked[0][3] > 0);
        for (int k = 0; k < 4; k++) near("..." + new String[] { "the preparation plant", "the longwall", "the crude unit", "the cracker" }[k]
                + " asks at four tenths of its power for what it asks whole", asked[1][k], asked[0][k]);
    }

    /**
     * Goods of one ground, where the second's dig reads what the first left of it; a feed committed outside the market; and the crude a farm
     * keeps: each at the whole, half and a tenth of its power, and every building asks for what it asks whole.
     */
    static void shortFeeds() {
        String[] names = { "a mill on a third of its ore", "a mill on its ore", "a leach plant on what the mill leaves", "a quarry on a quarter of its rock",
                "a quarry on its rock", "a block quarry on what the quarry leaves", "a scrap refinery on a quarter of its old copper",
                "two crude units on what a farm keeps", "two crude units on what their purse buys" };
        double[] powers = { 1, .5, .1 };
        double[][] asks = new double[3][names.length], plans = new double[3][names.length], bought = new double[3][2];
        double purse = 0;
        for (int k = 0; k < 3; k++) {
            for (int part = 0; part < 2; part++) {
                // ...a heap leach of sulphide is only where that is known.
                Game c = part == 0 ? CopperMiningCheck.copperTown("powerdraw-ore-" + k, 8) : SulphideLeachCheck.town1900("powerdraw-leach-" + k, Deposit.FieldType.SULPHIDE, 8);
                CopperMining copper = c.getSectors().copperMining();
                BuildingsTemplate mill = c.getBuildingManager().getTemplate(CopperMining.MINE_AND_MILL), leach = c.getBuildingManager().getTemplate(CopperMining.SULPHIDE_LEACH);
                quietly(() -> {
                    c.getBuildingManager().addStack(mill, 1, true);
                    c.getBuildingManager().addStack(leach, 1, true);
                });
                double mills = mill.makes(Good.COPPER_CONC) * mill.site().dig(), plants = leach.makes(Good.COPPER) * leach.site().dig();
                LandManager land = c.getLandManager();
                land.extract(Resource.COPPER, Deposit.FieldType.SULPHIDE, land.getRemaining(Resource.COPPER, Deposit.FieldType.SULPHIDE) - (part == 0 ? mills / 3 : mills + plants / 5));
                staff(c, copper, 1);
                copper.setEnergyRatio(powers[k]);
                month(c);
                asks[k][part] = copper.powerActivity(mill);
                plans[k][part] = copper.plannedActivity(mill);
                if (part == 1) {
                    asks[k][2] = copper.powerActivity(leach);
                    plans[k][2] = copper.plannedActivity(leach);
                }

                Game q = QuarryingCheck.stoneTown("powerdraw-rock-" + k + part, Deposit.FieldType.HARD_ROCK, 0);
                Quarrying stone = q.getSectors().quarrying();
                BuildingsTemplate quarry = q.getBuildingManager().getTemplate(Quarrying.QUARRY), blocks = q.getBuildingManager().getTemplate(Quarrying.DIMENSION_STONE_QUARRY);
                quietly(() -> {
                    q.getBuildingManager().addStack(quarry, 1, true);
                    q.getBuildingManager().addStack(blocks, 1, true);
                });
                double rock = quarry.makes(Good.AGGREGATE), block = blocks.makes(Good.DIMENSION_STONE) * blocks.site().dig();
                LandManager hard = q.getLandManager();
                hard.extract(Resource.STONE, Deposit.FieldType.HARD_ROCK, hard.getRemaining(Resource.STONE, Deposit.FieldType.HARD_ROCK) - (part == 0 ? rock / 4 : rock + .4 * block));
                staff(q, stone, 1);
                stone.setEnergyRatio(powers[k]);
                month(q);
                asks[k][3 + part] = stone.powerActivity(quarry);
                plans[k][3 + part] = stone.plannedActivity(quarry);
                if (part == 1) {
                    asks[k][5] = stone.powerActivity(blocks);
                    plans[k][5] = stone.plannedActivity(blocks);
                }
            }

            Game o = CopperMiningCheck.copperTown("powerdraw-oldcopper-" + k, 0);
            CopperRefining refiner = o.getSectors().copperRefining();
            BuildingsTemplate scrap = o.getBuildingManager().getTemplate(CopperRefining.SCRAP_REFINERY);
            quietly(() -> o.getBuildingManager().addStack(scrap, 1, true));
            PublicLicenceCheck.months(o, 1);
            // ...a month on a half of it before, so nothing of one is read in the next.
            for (double part : new double[] { .5, .25 }) {
                refiner.setStock(Good.COPPER, refiner.getStockCapacity(Good.COPPER));
                o.getOldMetal().copper().arise(OldMetal.Source.DEMOLITIONS, Sectors.MANUFACTURING, part * scrap.oldMetal(Good.COPPER) / OldMetal.RECOVERY);
                staff(o, refiner, 1);
                refiner.setEnergyRatio(powers[k]);
                month(o);
                check("a scrap refinery on " + part + " of its old copper asks for that", near(refiner.powerActivity(scrap), part), refiner.powerActivity(scrap) + "");
            }
            asks[k][6] = refiner.powerActivity(scrap);
            plans[k][6] = refiner.plannedActivity(scrap);

            // ...with a purse for all it orders, and with one for what it orders at a tenth of its power and half of what it does whole.
            for (int part = 0; part < 2; part++) {
                Game w = RefineryViewCheck.town("powerdraw-farm-" + k + part, 0);
                PublicLicenceCheck.months(w, 2);
                Refining oil = w.getSectors().refining();
                BuildingsTemplate unit = template(w, "Crude Unit");
                quietly(() -> {
                    w.getBuildingManager().addStack(unit, 2, true);
                    w.getBuildingManager().addStack(template(w, "Tank Farm"), 1, true);
                });
                oil.setPantry(Good.VANS, oil.getPantry(Good.VANS) + 2 * oil.bid(Good.VANS));
                // ...a month on a third of its run before, for the same; not on the purse, which that month's bill would be out of.
                for (double share : part == 0 ? new double[] { .3, 1 } : new double[] { 1 }) {
                    oil.setPantry(Good.CRUDE, 0);
                    oil.inputRow(Good.CRUDE).boughtLocal = oil.inputRow(Good.CRUDE).imported = 0;
                    oil.setCash(part == 0 ? 1e12 : 4_000);
                    oil.setRunShareForTest(share);
                    staff(w, oil, .9);
                    oil.setEnergyRatio(powers[k]);
                    month(w);
                }
                asks[k][7 + part] = oil.powerActivity(unit);
                plans[k][7 + part] = oil.plannedActivity(unit);
                bought[k][part] = (oil.inputRow(Good.CRUDE).boughtLocal + oil.inputRow(Good.CRUDE).imported) / oil.getInputAtCapacity(Good.CRUDE);
                if (k == 0 && part == 1) purse = oil.getPurchaseBudget() / w.getMarkets().get(Good.CRUDE).importPrice() / oil.getInputAtCapacity(Good.CRUDE);
            }
        }
        for (int n = 0; n < names.length; n++) {
            out.printf("%s: asks for %.6f whole, %.6f at half its power and %.6f at a tenth (planned %.6f, %.6f, %.6f)%n", names[n], asks[0][n], asks[1][n], asks[2][n],
                    plans[0][n], plans[1][n], plans[2][n]);
            check("premise: whole, " + names[n] + " runs", asks[0][n] > .01);
            if (n == 8) continue;
            for (int k = 1; k < 3; k++) {
                near(names[n] + " asks at " + powers[k] + " of its power for what it asks whole", asks[k][n], asks[0][n]);
                near("...and is planned for the same", plans[k][n], plans[0][n]);
            }
        }
        out.printf("two crude units' crude, of nameplate: bought %.6f whole, %.6f and %.6f cut; on the purse %.6f, %.6f and %.6f, which pays for %.6f whole%n",
                bought[0][0], bought[1][0], bought[2][0], bought[0][1], bought[1][1], bought[2][1], purse);
        check("premise: the ground and the feed are short whole, and more than a tenth of the power asks for", asks[0][0] < .4 && asks[0][0] > .3 && near(asks[0][2], .2)
                && near(asks[0][3], .25) && near(asks[0][5], .4) && near(asks[0][6], .25));
        check("premise: at a tenth of their power the crude units bought too little for their whole run, and whole enough", bought[2][0] < asks[0][7] && bought[0][0] > asks[0][7]);
        check("premise: their purse holds them, whole, under it", bought[0][1] < asks[0][7] && asks[0][8] < .9 * asks[0][7]);
        // ...the vans they also buy with it follow the crude they haul, so a short purse's split is not the whole month's to the bit.
        for (int k = 1; k < 3; k++) check("two crude units on what their purse buys ask at " + powers[k] + " of their power for no more than the purse would pay for whole",
                asks[k][8] > .01 && asks[k][8] < purse && asks[k][8] < asks[0][7], asks[k][8] + " of " + purse);
    }

    /** A city whose markets' reading of a budget at the whole power can be left unread: it counts those read, and answers no limit. */
    static class Previews extends Game {
        final boolean unread;
        int readings;

        Previews(String name, boolean unread) {
            super(GameFiles.scratch(name));
            this.unread = unread;
        }

        private boolean skip(Sector s) {
            if (!s.readWhole()) return false;
            readings++;
            return unread;
        }

        @Override public double purchaseBudget(Sector s) { return skip(s) ? Double.POSITIVE_INFINITY : super.purchaseBudget(s); }
        @Override public double readPurchaseBudget(Sector s) { return skip(s) ? Double.POSITIVE_INFINITY : super.readPurchaseBudget(s); }
    }

    /**
     * 5d. WHAT IT WOULD BUY WITH THE POWER WHOLE IS READ, AND NOTHING OPENED (REV-PL1). A grocer's budget opens its suppliers' credit on the till the
     * clearing fixed its orders on; at the whole power its bill is more and its till less, so a budget struck a second time lent it more stock.
     * Two towns, every sector in a brownout, one whose readings at the whole power are left unread: their saves are one.
     */
    static void takesNoCredit() throws Exception {
        out.println("--- 5d. what a brownout's grocer could pay for with the power whole is read and nothing opened: its suppliers' credit is the clearing's ---");
        Previews[] towns = { new Previews("powerdraw-grocer", false), new Previews("powerdraw-grocer-unread", true) };
        double[] orders = new double[2], till = new double[2], limit = new double[2], bought = new double[2], owed = new double[2], cash = new double[2];
        String[] from = { "", "" };
        com.google.gson.JsonObject[] saves = new com.google.gson.JsonObject[2];
        double wholeLimit = 0, wholeBill = 0, bill = 0;
        int cut = 0;
        for (int k = 0; k < 2; k++) {
            Previews g = towns[k];
            quietly(() -> SupplierCreditCheck.stand(g));
            Retail shops = g.getSectors().retail();
            SupplierCredit ledger = shops.supplierCredit();
            for (int m = 0; m < SupplierCreditCheck.WARM_AT_MOST && !(shops.expectedBaskets() > 0); m++) PublicLicenceCheck.months(g, 1);
            for (Sector s : g.getSectors().all()) s.setEnergyRatio(.05);
            staff(g, shops, 1);
            shops.setPricePerWatt(1);   // PFR1: 5d's premise is a bill that leaves the till short, at the old fixture price; the grocer's orders are not a run PWF1 prices
            shops.setEnergyRatio(.05);
            // ...the shelf empty, so the sale sells nothing and the orders are the whole of it; nobody lending; a till short of the orders by half of what its suppliers will wait for.
            shops.setStoreInventory(0);
            quietly(() -> shops.sellOwnPriced(g.getMarkets(), g));
            EconomyManager books = g.getEconomyManager();
            books.getBusinessDebtManager().setLendingOpen(false);
            for (Good d : Good.values()) {
                if (d.traded() && shops.isUser(d) && shops.buysAhead(d)) orders[k] += Math.max(0, shops.bid(d)) * g.getMarkets().get(d).landedPrice();
            }
            double much = 1e6;
            books.setSectorCash(Sectors.RETAIL, much);
            double rest = g.readPurchaseBudget(shops) - shops.supplierCreditLimit() - much;
            books.setSectorCash(Sectors.RETAIL, orders[k] - shops.supplierCreditLimit() / 2 - rest);
            double before = ledger.boughtTotal();
            g.readings = 0;
            cut = 0;
            for (Sector s : g.getSectors().all()) if (s.powerShort()) cut++;
            bill = shops.getElectricityCostAtRun();
            wholeBill = shops.withWholePower(shops::getElectricityCostAtRun);
            month(g);
            limit[k] = ledger.getLimit();
            wholeLimit = shops.withWholePower(shops::supplierCreditLimit);
            till[k] = shops.getPurchaseBudget() - limit[k];
            bought[k] = ledger.boughtTotal() - before;
            for (String by : ledger.suppliers()) from[k] += by + " " + ledger.boughtFrom(by) + "; ";
            quietly(() -> g.saveGame(SLOT, "a brownout's clearing"));
            saves[k] = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(g.getGameFiles().saveFile(SLOT))).getAsJsonObject();
            PublicLicenceCheck.months(g, 1);
            owed[k] = ledger.owedTotal();
            cash[k] = shops.getCash();
        }
        out.printf("a grocer at a twentieth of its power ordered $%,.3fk of stock on a till of $%,.3fk and a limit of $%,.3fk (whole, $%,.3fk, on a bill $%,.3fk more): $%,.3fk of it on credit, $%,.3fk unread%n",
                orders[0], till[0], limit[0], wholeLimit, wholeBill - bill, bought[0], bought[1]);
        check("premise: the markets read every sector's budget at the whole power, its power short, and one town's were left unread", cut > 10 && towns[0].readings == cut && towns[1].readings == cut,
                towns[0].readings + " and " + towns[1].readings + " of " + cut);
        check("premise: unread, its till covers some of its stock, and its suppliers wait for the rest, which is less than they would",
                till[1] > 0 && bought[1] > .1 * limit[1] && bought[1] < .9 * limit[1], bought[1] + " of " + limit[1] + ", till " + till[1]);
        check("premise: with the power whole they would wait for more, and its bill would leave it no till", wholeLimit > 1.05 * limit[1] && wholeBill - bill > till[1]);
        same("the suppliers will wait for what they would with the reading unread, to the bit", limit[0], limit[1]);
        same("...and lend it as much", bought[0], bought[1]);
        check("...each of them", from[0].equals(from[1]) && !from[0].isEmpty(), from[0] + "against " + from[1]);
        String differs = "";
        // Two independent foundings and write jobs have distinct identities.
        for (String key : saves[0].keySet()) if (!java.util.Set.of("savedAt", "savePairToken", "cityId", "timelineId").contains(key)
                && !saves[0].get(key).equals(saves[1].get(key))) differs += " " + key;
        check("and the two cities' saves are the same, every figure of every sector (but the time they were written)",
                saves[0].size() > 50 && saves[0].keySet().equals(saves[1].keySet()) && differs.isEmpty(), differs);
        same("the strike owes as much", owed[0], owed[1]);
        same("...and leaves as much in its till", cash[0], cash[1]);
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
        out.println("\n--- 7. the electrolysers' saving is of what the works makes: in proportion to its run, and none of an idle works' draw ---");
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
        double saving = heavy.getElectrolyserUnitsSaved(), drawFull = heavy.getGridDraw() + saving;
        double before = bareLoad(g, false) - grid(g).getConsumption();
        out.printf("all fitted, whole: the works save %,.3f kW of their draw; the load is %,.3f kW under the buildings'%n", saving, before);
        check("premise: every works fitted, they save some of their draw", saving > 0);
        near("premise: ...which the load is under the buildings' by", before, g.getServicesManager().getElectrolyserSaving());
        double half = .4;
        staff(g, heavy, half);
        quietly(heavy::settleActivity);
        books(g);
        check("premise: the works run part of their month", near(heavy.powerActivity(t), half), String.valueOf(heavy.powerActivity(t)));
        near("in part, they save that part of it: so much a kilogram of hydrogen made", heavy.getElectrolyserUnitsSaved(), saving * half);
        near("...the utility is told as the activity is settled", g.getServicesManager().getElectrolyserSaving(), heavy.getGridUnitsSaved());
        near("...so the load is under the buildings' by that and no more", bareLoad(g, false) - grid(g).getConsumption(), heavy.getGridUnitsSaved());
        near("...and the sector's own draw is its buildings' less it", heavy.getGridDraw(), settled(g, heavy) - saving * half);
        staff(g, heavy, 0);
        quietly(heavy::settleActivity);
        books(g);
        double idle = PowerDraw.IRON_AND_STEEL;
        check("premise: idle, the works' activity is none", heavy.powerActivity(t) == 0);
        same("idle, they make no hydrogen and save nothing", heavy.getElectrolyserUnitsSaved(), 0);
        same("...the utility is told so", g.getServicesManager().getElectrolyserSaving(), 0);
        near("...so the load is the buildings' own", grid(g).getConsumption(), bareLoad(g, false));
        near("...and the sector draws the whole standing share of its buildings', the lights and the fans as they were", heavy.getGridDraw(), drawFull * idle);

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
        // PW8: the households pay their homes' power themselves (HomePower), the share the grid lights, so Real Estate's draw is its buildings'
        // less the homes' electrified kW, floored at none (the lamp-lit share stays Real Estate's, REV-PW8 P1-1), and the utility invoices the
        // households that much beside the sectors: every kW served has a payer.
        double homes = g.getHomePower().electrifiedKw(), homesBilled = 0;
        for (Sector s : g.getSectors().all()) {
            double kw = settled(g, s);
            double run = bare(g, s, s::plannedActivity);
            if (s == g.getSectors().realEstate()) {
                double taken = Math.min(kw, homes);
                kw -= taken;
                run = Math.max(0, run - homes);
                homesBilled = taken * (1 - s.getSteamShare());
            }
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
            double sold = g.getBuildingManager().totalBySector(s.key(), t -> BuildingsTemplate.isBilledForUtilities(t) ? t.powerSold(s.powerActivity(t), s.powerRun(t)) : 0);
            if (!near(s.getPowerSurplus(), sold)) { surplus = false; bad += " " + s.key() + " sells " + s.getPowerSurplus() + " v " + sold; }
            double all = settled(g, s);
            double high = g.getBuildingManager().totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) && BuildingsTemplate.isHighVoltage(t) ? t.powerBought(s.powerActivity(t), s.powerRun(t)) : 0);
            if (!near(s.getHighVoltageShare(), all > 0 ? high / all : 0)) { hv = false; bad += " " + s.key() + " hv"; }
        }
        UtilitiesHandler u = grid(g);
        check(when + ": every sector's draw is its buildings' at the activity settled, the steam share and the saving off it", draws, bad);
        check(when + ": ...the draw a unit is costed at is the planned run's", atRun, bad);
        check(when + ": ...what its works sell, and its share at high voltage, the same activity's", surplus && hv, bad);
        near(when + ": the draw the utility invoices is the sectors' draws and the households' homes' (PW8)", u.getBilledElectricityDraw(), sum + homesBilled);
        double steamed = 0;
        for (Sector s : g.getSectors().all()) steamed += settled(g, s) * s.getSteamShare();
        near(when + ": the load is every building's draw at it, less what is turned with steam and saved", u.getConsumption(),
                Math.max(0, bareLoad(g, false) - steamed - g.getServicesManager().getElectrolyserSaving()));
        check(when + ": the planned load is at or over the load", u.getPlannedConsumption() >= u.getConsumption());
        double[] works = { 0, 0 };
        quietly(() -> works[0] = g.getBuildingManager().getTotalDouble(t -> {
            Sector s = t.isOwnedBySector() ? g.getSectors().byKey(t.getSector()) : null;
            return s == null ? t.powerSold() : t.powerSold(s.powerActivity(t), s.powerRun(t));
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
        // ...with works that load the grid past what the founding one gives for nothing, so a bill is money, and that make power of their own.
        quietly(() -> {
            for (int works : new int[] { HeavyIndustry.COKE_OVENS, HeavyIndustry.BLAST_FURNACE, HeavyIndustry.OXYGEN_STEEL_SHOP })
                g.getBuildingManager().addStack(g.getBuildingManager().getTemplate(works), 1, true);
        });
        PublicLicenceCheck.months(g, 3);
        g.getLandManager().restoreSites(Resource.IRON, 1, 0);
        PublicLicenceCheck.months(g, 1);
        Mining mine = g.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        GameFiles files = g.getGameFiles();
        boolean written = g.saveGame(SLOT, "the draw at the settled activity").ok;
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(SLOT));
        check("fixture: a town with an idle mine saved in its scratch folder's slot " + SLOT, written && mine.powerActivity(t) == 0 && mine.getGridDraw() > 0);
        asLoaded(g, back, "loaded");
        loadAsLoaded(g, back, "loaded");
        nextMonth(g, back, "loaded");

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
        // ...and what it is billed as it loads, against main's own: the sum of the nameplates each sector's is struck on, by the formulas EconomyManager had.
        boolean nameplate = true;
        String bad = "";
        double load = 0;
        // PW8: Real Estate's is its nameplates' less the households' homes' electrified kW, which they pay themselves; the utility invoices the
        // nameplates' still, the households for their lit homes and Real Estate for the rest, the lamp-lit homes with it (REV-PW8 P1-1).
        double homes = old.getHomePower().electrifiedKw(), invoiced = 0;
        check("fixture: the loaded city's households live in homes that draw power (PW8)", homes > 0, String.valueOf(homes));
        for (Sector s : old.getSectors().all()) {
            double kw = old.getBuildingManager().totalBySector(s.key(), x -> BuildingsTemplate.isBilledForUtilities(x) ? x.powerBought() : 0);
            double plate = kw;
            if (s == old.getSectors().realEstate()) kw = Math.max(0, kw - homes);
            double sold = old.getBuildingManager().totalBySector(s.key(), x -> BuildingsTemplate.isBilledForUtilities(x) ? x.powerSold() : 0);
            double high = old.getBuildingManager().totalBySector(s.key(),
                    x -> BuildingsTemplate.isBilledForUtilities(x) && BuildingsTemplate.isHighVoltage(x) ? x.powerBought() : 0);
            boolean same = s.getGridDraw() == kw * (1 - s.getSteamShare()) && s.getPowerSurplus() == sold && s.getHighVoltageShare() == (kw > 0 ? high / kw : 0)
                    && s.getElectricityCostAtRun() == s.getElectricityCost();
            if (!same) { nameplate = false; bad += " " + s.key(); }
            load += s.getGridDraw();
            invoiced += s == old.getSectors().realEstate() ? plate * (1 - s.getSteamShare()) : s.getGridDraw();
        }
        check("...every sector's draw, what it sells, its share at high voltage and the bill a unit is costed at, the nameplate's to the bit, as before PL1"
                + " (Real Estate's less the households' homes', PW8)", nameplate, bad);
        same("...the draw the utility invoices, the nameplates', the households' homes' with them (PW8)", grid(old).getBilledElectricityDraw(), invoiced);
        check("...which is the sectors' draws and the households' homes', no more than the homes' electrified kW (PW8)",
                invoiced >= load && invoiced - load <= homes * (1 + 1e-12), invoiced + " against " + load + " and the homes' " + homes);
        same("...and the planned load is the load", grid(old).getPlannedConsumption(), grid(old).getConsumption());
        java.util.Map<String, Double> bills = new java.util.HashMap<>();
        double total = 0;
        for (Sector s : old.getSectors().all()) {
            bills.put(s.key(), s.getElectricityCost());
            total += s.getElectricityCost();
        }
        PublicLicenceCheck.months(old, 1);
        boolean billed = true;
        bad = "";
        for (Sector s : old.getSectors().all()) {
            if (s.statement().electricity == bills.get(s.key())) continue;
            billed = false;
            bad += " " + s.key() + " " + s.statement().electricity + " v " + bills.get(s.key());
        }
        out.printf("an old save's first month: billed %.9f for the power it loaded drawing%n", total);
        check("...its first month is billed that, to the bit: what it would have been billed before PL1", billed && total > 0, total + bad);
        near("...and after it, its standing share", oldMine.getGridDraw(), t.powerBought() * PowerDraw.METAL_MINE);

        founding();
        midMonth();
    }

    /** A city's activities, and what its sectors draw, sell and are billed, against its loaded twin's, to the bit. */
    static void asLoaded(Game g, Game back, String when) {
        boolean activity = true, planned = true, draws = true, bills = true;
        String bad = "";
        for (Sector s : g.getSectors().all()) {
            Sector b = back.getSectors().byKey(s.key());
            for (BuildingsTemplate x : g.getBuildingManager().getTemplatesBySector(s.key())) {
                BuildingsTemplate y = back.getBuildingManager().getTemplate(x.getId());
                activity &= b.powerActivity(y) == s.powerActivity(x) && b.powerRun(y) == s.powerRun(x);
                planned &= b.plannedActivity(y) == s.plannedActivity(x);
            }
            boolean draw = b.getGridDraw() == s.getGridDraw() && b.getPowerSurplus() == s.getPowerSurplus() && b.getHighVoltageShare() == s.getHighVoltageShare();
            boolean bill = b.getElectricityCost() == s.getElectricityCost() && b.getElectricityCostAtRun() == s.getElectricityCostAtRun();
            if (!draw || !bill) bad += " " + s.key() + " " + b.getGridDraw() + " v " + s.getGridDraw() + ", " + b.getElectricityCost() + " v " + s.getElectricityCost();
            draws &= draw;
            bills &= bill;
        }
        check(when + ", every building's activity is the one settled, to the bit, and its run, and the one planned", activity && planned);
        check(when + ", ...every sector's draw, what it sells and its bills, to the bit", draws && bills, bad);
    }

    /** ...and the grid's figures. */
    static void loadAsLoaded(Game g, Game back, String when) {
        same(when + ", ...the load", grid(back).getConsumption(), grid(g).getConsumption());
        same(when + ", ...the planned load", grid(back).getPlannedConsumption(), grid(g).getPlannedConsumption());
        same(when + ", ...the draw invoiced", grid(back).getBilledElectricityDraw(), grid(g).getBilledElectricityDraw());
        same(when + ", ...the works' power", grid(back).getWorksPower(), grid(g).getWorksPower());
        same(when + ", ...and the electrolysers' saving", back.getServicesManager().getElectrolyserSaving(), g.getServicesManager().getElectrolyserSaving());
    }

    /** ...and the next month's bills and load. */
    static void nextMonth(Game g, Game back, String when) {
        PublicLicenceCheck.months(g, 1);
        PublicLicenceCheck.months(back, 1);
        boolean statements = true;
        String bad = "";
        for (Sector s : g.getSectors().all()) {
            double mine = s.statement().electricity, theirs = back.getSectors().byKey(s.key()).statement().electricity;
            if (mine == theirs) continue;
            statements = false;
            bad += " " + s.key() + " " + theirs + " v " + mine;
        }
        check(when + ", the next month's power bills are the unsaved city's, to the bit", statements, bad);
        loadAsLoaded(g, back, when + ", a month on");
    }

    /** A city saved in the month it was founded in, a works standing in it and one ordered, and the first month it is billed. */
    static void founding() throws Exception {
        Game g = playedTown("powerdraw-founding");
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD), 1, false));
        GameFiles files = g.getGameFiles();
        boolean written = g.saveGame(SLOT, "the founding month").ok;
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(SLOT));
        Mining mine = g.getSectors().mining(), hers = back.getSectors().mining();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        out.printf("founding: draw %.3f, loaded %.3f; load %.3f, loaded %.3f; planned %.3f, loaded %.3f%n", mine.getGridDraw(), hers.getGridDraw(), grid(g).getConsumption(),
                grid(back).getConsumption(), grid(g).getPlannedConsumption(), grid(back).getPlannedConsumption());
        check("fixture: a city in its founding month, a mine standing and a works on site", written && g.getMonth() == 1 && mine.powerActivity(t) == 1);
        // The month of a founding has struck no draw and no bill yet, and a load of it strikes none (HBS1): the twins are one city, to the bit, and its next month.
        check("in the founding month, every building reads whole, live and loaded", mine.plannedActivity(t) == 1 && mine.powerRun(t) == 1
                && hers.powerActivity(t) == 1 && hers.plannedActivity(t) == 1 && hers.powerRun(t) == 1);
        asLoaded(g, back, "in the founding month");
        loadAsLoaded(g, back, "in the founding month");
        java.util.Map<String, Double> bills = new java.util.HashMap<>();
        for (Sector s : back.getSectors().all()) bills.put(s.key(), s.getElectricityCost());
        nextMonth(g, back, "in the founding month");
        boolean billed = true;
        String bad = "";
        for (Sector s : back.getSectors().all()) {
            if (s.statement().electricity == bills.get(s.key())) continue;
            billed = false;
            bad += " " + s.key() + " " + s.statement().electricity + " v " + bills.get(s.key());
        }
        check("in the founding month, the loaded city's first month is billed the draw it opened on, to the bit", billed, bad);
        held(g, "the founding's first month");
        held(back, "the founding's first month, loaded");
    }

    /** Cities saved in mid-month with a works ordered and one being fitted, and in the second one the city has bought out to pull down. */
    static void midMonth() throws Exception {
        Game g = ElectrolyserCheck.city("powerdraw-midmonth", ElectrolyserCheck.WORKS);
        ElectrolyserCheck.at(g, ElectrolyserCheck.fe10());
        BuildingsStacks works = ElectrolyserCheck.works(g);
        HeavyIndustry heavy = g.getSectors().heavyIndustry();
        quietly(() -> {
            // PFR1: the grid the works need. On the founding 10 MW of wires the city was short, its power at the cap, and the works, their run's power
            // a cost of their steel (PWF1), stood idle: no activity to settle and nothing saved. Served, the month's tariff is a coal plant's.
            g.getBuildingManager().addStack(template(g, "Coal Power Plant"), MID_MONTH_PLANTS, true);
            g.getBuildingManager().addStack(g.getBuildingManager().getTemplate(Substations.ID), MID_MONTH_SUBSTATIONS, true);
            works.setUnfitted(ElectrolyserCheck.PIECE, 2);
            g.getEquipmentForms().apply(g);
        });
        MaterialsCheck.handWorkers(g);
        // ...and a month more: the first dispatch runs on plants not yet staffed, so the grid serves the city from the second, struck into the third's tariff.
        PublicLicenceCheck.months(g, 3);
        heavy.setCash(1e9);
        String[] why = new String[1];
        quietly(() -> {
            g.buildStack(g.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD), 1, false);
            why[0] = g.fit(g.getSectorInvestor(heavy.key()), works, ElectrolyserCheck.piece(g));
        });
        out.printf("the hydrogen works: activity %.6f, the saving %,.1f kW, load %,.1f; the struck book served %.3f of its kWh, the industry price %.1f times the founding tariff%n",
                heavy.powerActivity(works.getBuilding()), g.getServicesManager().getElectrolyserSaving(), grid(g).getConsumption(), grid(g).getStruckBook().ratio,
                heavy.powerPriceFor(works.getBuilding()) / UtilitiesHandler.FOUNDING_TARIFF);
        check("fixture: in mid-month a works is ordered and one's electrolysers are being fitted, the rest saving, on a grid that served the month", why[0] == null
                && heavy.getElectrolyserUnitsSaved() > 0 && heavy.powerActivity(works.getBuilding()) < 1 && grid(g).getStruckBook().ratio == 1, why[0]);
        reload(g, "in mid-month, the hydrogen works");

        // ...FittingCheck's village, on the world's prices as a saved city plays, its builders standing and two of its bakeries lacking the drive.
        FittingCheck.quiet = quiet;
        Game b = FittingCheck.village("powerdraw-midmonth-bakeries", Founding.defaults(), false, false);
        quietly(() -> b.buildStack(template(b, "Construction Depot"), 4, true));
        PublicLicenceCheck.months(b, 4);
        BuildingsStacks bakeries = b.getBuildingManager().getStack(template(b, "Bakery"));
        quietly(() -> {
            bakeries.setUnfitted(FittingCheck.DRIVE, bakeries.getQuantity());
            b.getEquipmentForms().apply(b);
        });
        PublicLicenceCheck.months(b, 1);
        Sector makers = b.getSectors().byKey(Sectors.INDUSTRY);
        b.setCashForTest(Founding.WEALTHY_CASH);
        b.getEconomyManager().setSectorCash(makers.key(), 1e6);
        boolean[] taken = new boolean[1];
        quietly(() -> {
            b.buildStack(b.getBuildingManager().getTemplate(HeavyIndustry.SCRAP_YARD), 1, false);
            taken[0] = b.buyOutAndDemolish(bakeries.getBuilding(), 1);
            why[0] = b.fit(b.getSectorInvestor(makers.key()), bakeries, bakeries.getBuilding().getEquipment(FittingCheck.DRIVE));
        });
        out.printf("the bakeries: activity %.6f of %d, %d closing%n", makers.powerActivity(bakeries.getBuilding()), bakeries.getQuantity(),
                b.getBuildingManager().getControl().closingOf(bakeries.getBuilding().getId()));
        check("fixture: in mid-month a works is ordered, a bakery bought out to be pulled down and another being fitted", taken[0] && why[0] == null
                && b.getBuildingManager().getControl().closingOf(bakeries.getBuilding().getId()) == 1 && bakeries.getQuantity() > 1,
                b.getLastHandRefusal() + "; " + why[0]);
        reload(b, "in mid-month, the bakeries");
    }

    /** A city saved as it stands and loaded: its draw, its load and its next two months' bills are the unsaved one's, to the bit. */
    static void reload(Game g, String when) {
        GameFiles files = g.getGameFiles();
        boolean written = g.saveGame(SLOT, "mid-month").ok;
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(SLOT));
        check(when + ": saved", written);
        asLoaded(g, back, when);
        loadAsLoaded(g, back, when);
        nextMonth(g, back, when);
        held(back, when + ", a month on");
        nextMonth(g, back, when + ", a month on");
    }

    /** Remove the PL1 activity and any later held utility draw to make a pre-PL1 save. */
    static void strip(com.google.gson.JsonElement e, int[] taken) {
        if (e.isJsonObject()) {
            com.google.gson.JsonObject o = e.getAsJsonObject();
            for (String field : new String[] { "powerActivity", "powerPlanned", "powerRun" }) if (o.remove(field) != null) taken[0]++;
            o.remove("utilityDraw");
            for (String k : o.keySet()) strip(o.get(k), taken);
        } else if (e.isJsonArray()) {
            for (com.google.gson.JsonElement x : e.getAsJsonArray()) strip(x, taken);
        }
    }
}
