package ham.citybuildersim;

import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.Refining;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.function.DoubleSupplier;

/**
 * The order floors count the power a run saves (PWF1, 2026-12-02). Since PL1 a works' power bill follows what it makes (PowerDraw: a standing
 * share of its draw that is there whatever it makes, the rest in proportion to its activity), so the running part of its power is a cost a month
 * not run saves, as its inputs are. Two rules still left it out of the line they run to: Sector.flowCostPerUnit() (THE ORDER, FL1), under which a
 * flow good is ordered for export while its net price covers its inputs' cost, and Refining's run rule (THE RUN), under which the refinery runs a
 * barrel more while its products cover the crude and the units' other costs. Sector.runPowerCost() is that power, and both now read it.
 *
 * What this has to prove:
 *   1. THE SMELTER'S FLOOR COUNTS ITS RUN'S POWER: in a sector of Copper Smelters and no Electrolytic Refinery (the anode has no captive use, all
 *      of it is export spare) flowCostPerUnit(ANODE) is dearer than the same with the power prices at nothing by the smelters' runPowerCost() over
 *      the anode they make at nameplate. A net export price between the floor without the power and the floor with it orders NONE of the anode
 *      for export (and no concentrate: the order is what the smelters run to); at one over both, the whole spare.
 *   2. THE REFINERY'S RUN COUNTS ITS POWER: runPrices().perTonne() is dearer than the same with the power prices at nothing by the refinery's
 *      runPowerCost() over its nameplate crude. At a crude price where the first barrel's products beat the crude and the vans but not the power
 *      the run is none (RunStop.FIRST); at one where they beat all three it runs the whole nameplate. Both margins of it.
 *
 * Every expected figure is the model's own getter, and the prices that put a good between two floors are CAUSED from the two figures the
 * model gives (the floor with and without the power; the first barrel's value from RunVerdict.first()), never moved to get green. The cities are
 * scratch ones (GameFiles.scratch) and play no month: a city no month has run has struck no book, so each fixture strikes the founding's tariff
 * into the sectors (UtilitiesHandler.FOUNDING_TARIFF), and the sector's own prices are put to nothing and back around each read.
 */
public class PowerFloorCheck {

    static int fails = 0, checks = 0, sectionStart = 0;

    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** How many Copper Smelters the first section stands, more than one so that the count standing is what the sum multiplies by. */
    static final int SMELTERS = 2;

    /** How near two figures that are one sum two ways must be, of the larger. */
    static final double TO_THE_BIT = 1e-9;

    static void check(String label, boolean ok, String detail) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + label + (detail == null || detail.isEmpty() ? "" : " - " + detail));
        checks++;
        if (!ok) fails++;
    }

    static void check(String label, boolean ok) { check(label, ok, null); }

    /** Whether two figures agree to tol of the larger. */
    static boolean near(double a, double b, double tol) {
        return a == b || Math.abs(a - b) <= tol * Math.max(Math.abs(a), Math.abs(b));
    }

    static String f(double v) { return String.format("%.9g", v); }

    static void section(String title) {
        System.out.println("\n--- " + title + " ---");
        sectionStart = checks;
    }

    static void sectionEnd() {
        System.out.println("  (" + (checks - sectionStart) + " checks)");
    }

    static void quietly(Runnable r) {
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(out); }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.CANADA);
        System.out.println("=== PowerFloorCheck: the order floors count the power a run saves (PWF1) ===");
        smelter();
        refinery();
        System.out.println(fails == 0 ? "PowerFloorCheck: all ok (" + checks + " checks)" : "PowerFloorCheck: " + fails + " FAILED of " + checks);
        System.exit(fails);
    }

    /* =====================================================================
       THE HELPERS
       ===================================================================== */

    static final double[] NO_POWER = { 0, 0, 0 };

    /** Strikes the founding's book into the sectors: a city no month has run has no struck price, so no power bill, and a run's power is nothing to read. UtilitiesHandler's own founding tariff, one price for the three. */
    static void foundingBook(Game g) {
        double tariff = UtilitiesHandler.FOUNDING_TARIFF;
        g.getEconomyManager().setPowerPrices(tariff, tariff, tariff);
    }

    /** The sector's three struck power prices a kW a month - commerce, industry, the works' surplus - read through a template of each class. */
    static double[] struck(Sector s, BuildingsTemplate light, BuildingsTemplate heavy) {
        return new double[] { s.powerPriceFor(light), s.powerPriceFor(heavy), s.worksTariff() };
    }

    /** What `read` says with the sector's power prices at `now`, the prices put back as they were `was`. */
    static double atPrices(Sector s, double[] was, double[] now, DoubleSupplier read) {
        s.setPowerPrices(now[0], now[1], now[2]);
        try {
            return read.getAsDouble();
        } finally {
            s.setPowerPrices(was[0], was[1], was[2]);
        }
    }

    /** Sets a good's world prices so that what an exporter nets of a unit is `target`: the band as wide as the literal's, its floor found by bisection (the net price rises with the floor). */
    static void netExportAt(GoodsMarket m, Good g, double target) {
        double width = g.worldImportPrice() - g.worldExportPrice(), low = 0, high = Math.max(1, 4 * target);
        for (int i = 0; i < 200; i++) {
            double mid = (low + high) / 2;
            m.setWorldPrices(mid + width, mid);
            if (m.netExportPrice() >= target) high = mid;
            else low = mid;
        }
        m.setWorldPrices(high + width, high);
        m.strike(0, 0, 0);
    }

    /* =====================================================================
       1. THE SMELTER
       ===================================================================== */

    /** The anode's order the smelters place this month: its share of nameplate and the concentrate bid, as planOrders() decides them. */
    static double[] orders(CopperRefining cr) {
        cr.planOrders();
        try {
            return new double[] { cr.orderShare(Good.ANODE), cr.bid(Good.COPPER_CONC) };
        } finally {
            cr.endOrders();
        }
    }

    static void smelter() {
        section("1. the smelter's floor counts its run's power");
        Game g = new Game(GameFiles.scratch("powerfloorcheck-smelter"));
        quietly(() -> {
            g.newGame();
            g.playOnLiterals();
            foundingBook(g);
            BuildingManager b = g.getBuildingManager();
            b.addStack(b.getTemplate(CopperRefining.SMELTER), SMELTERS, true);
        });
        BuildingManager b = g.getBuildingManager();
        CopperRefining cr = g.getSectors().copperRefining();
        BuildingsTemplate sm = b.getTemplate(CopperRefining.SMELTER), house = b.getTemplateByName("House");
        GoodsMarket anode = g.getMarkets().get(Good.ANODE);
        anode.strike(0, 0, 0);
        double[] was = struck(cr, house, sm);
        double n = b.getQuantity(sm.getId()), made = cr.getCapacity(Good.ANODE), run = cr.runPowerCost(sm);
        System.out.printf("   %.0f smelters draw %s kW and make %s t of anode a month; the struck prices a kW a month: commerce %s, industry %s, works %s%n",
                n, f(sm.getElectricityConsumption()), f(made), f(was[0]), f(was[1]), f(was[2]));
        check("fixture: the smelters stand, are billed, make anode, and the struck industry price and the run's power are positive",
                n == SMELTERS && made > 0 && BuildingsTemplate.isHighVoltage(sm) && was[1] > 0 && run > 0 && cr.getCapacity(Good.ANODE) == n * sm.makes(Good.ANODE),
                f(run) + " a month a smelter");
        check("a building nobody is billed for costs no power in its run", cr.runPowerCost(null) == 0);
        // THE LAW, from the brief's own words (docs/queue/PWF1.md): a works that makes no power runs its draw past the standing share,
        // (1 - PowerDraw.standing(t)) x t.drawAt(1), at the price the works pays a kW (the struck book's, powerPriceFor()), its electric share of it.
        double law = (1 - PowerDraw.standing(sm)) * sm.drawAt(1) * cr.getElectricShare() * cr.powerPriceFor(sm);
        check("a smelter's run costs its draw past its standing share at the struck industry price: (1 - standing) x its draw, to 1e-9",
                sm.genAt(1) == 0 && near(run, law, 1e-9), f(run) + " against " + f(law));
        // ...and one that makes power (the Coke Ovens' gas, 8,000 kW past its 2,200 kW draw) is credited by its run: the standing draw it
        // no longer buys at the class price, and its surplus past its draw sold at the works' price (PW1-R's ownCosts rule).
        BuildingsTemplate ovens = b.getTemplateByName("Coke Ovens");
        double credit = ovens == null ? Double.NaN
                : -PowerDraw.standing(ovens) * ovens.drawAt(1) * cr.getElectricShare() * cr.powerPriceFor(ovens)
                  - (ovens.genAt(1) - ovens.drawAt(1)) * cr.worksTariff();
        check("a works making more power than it draws is credited by its run: its standing draw at the class price and its surplus at the works' price, to 1e-9",
                ovens != null && ovens.genAt(1) > ovens.drawAt(1) && cr.worksTariff() > 0 && cr.runPowerCost(ovens) < 0 && near(cr.runPowerCost(ovens), credit, 1e-9),
                ovens == null ? "no Coke Ovens" : f(cr.runPowerCost(ovens)) + " against " + f(credit));

        double without = atPrices(cr, was, NO_POWER, () -> cr.flowCostPerUnit(Good.ANODE)), with = cr.flowCostPerUnit(Good.ANODE);
        double perTonne = n * cr.runPowerCost(sm) / made;
        System.out.printf("   a tonne of anode: the floor %s with the power prices at nothing, %s as they stand; the run's power a tonne %s%n", f(without), f(with), f(perTonne));
        check("fixture: with the power prices at nothing a tonne of anode costs its concentrate less its acid, and the sector's prices are put back",
                without > 0 && cr.powerPriceFor(sm) == was[1] && cr.worksTariff() == was[2] && cr.powerPriceFor(house) == was[0]);
        check("flowCostPerUnit(ANODE) is dearer by the smelters' runPowerCost over the anode they make at nameplate: the floor less the floor with no power prices, to 1e-9",
                perTonne > 0 && near(with - without, perTonne, TO_THE_BIT), f(with - without) + " against " + f(perTonne));

        // The floors the model gives: the net export prices that lie between them are CAUSED from the two.
        double floorWith = without + perTonne, gap = perTonne;
        double overBoth = floorWith * (1 + Sector.FLOW_EXPORT_HEADROOM) * 1.001;
        double[] prices = { without + .01 * gap, without + .5 * gap, without + .99 * gap };
        String[] words = { "just over the floor without the power", "half way between the floors", "just under the floor with it" };
        for (int i = 0; i < prices.length; i++) {
            netExportAt(anode, Good.ANODE, prices[i]);
            double net = anode.netExportPrice();
            double[] o = orders(cr);
            check("anode's net export price " + words[i] + ": the smelters order none of it for export, and no concentrate",
                    net > without && net < floorWith && o[0] == 0 && o[1] == 0,
                    "net " + f(net) + " between " + f(without) + " and " + f(floorWith) + "; share " + f(o[0]) + ", concentrate bid " + f(o[1]));
        }
        netExportAt(anode, Good.ANODE, overBoth);
        double net = anode.netExportPrice();
        double[] o = orders(cr);
        double need = cr.getInputAtCapacity(Good.COPPER_CONC) * cr.getOperatingRate();
        check("a net export price over both (the floor with the power, and its FLOW_EXPORT_HEADROOM): the smelters order the whole spare, the concentrate for all of it",
                net >= floorWith * (1 + Sector.FLOW_EXPORT_HEADROOM) && o[0] == 1 && need > 0 && near(o[1], need, TO_THE_BIT),
                "net " + f(net) + " against " + f(floorWith * (1 + Sector.FLOW_EXPORT_HEADROOM)) + "; share " + f(o[0]) + ", concentrate bid " + f(o[1]) + " of " + f(need));
        sectionEnd();
    }

    /* =====================================================================
       2. THE REFINERY
       ===================================================================== */

    /** The run's prices as they stand with the crude at `crude` a tonne, the wells' and the city's take of petrol, diesel and lubricants out of it (the first barrel is the one weighed) and `perTonne` for the rest. */
    static Refining.RunPrices at(Refining.RunPrices p, double crude, double perTonne) {
        return new Refining.RunPrices(p.home(), p.away(), new double[p.take().length], 0, 0, crude, crude, perTonne);
    }

    static void refinery() {
        section("2. the refinery's run counts its power");
        Game g = RefineryCheck.plannerTown("powerfloorcheck-refinery", false);
        g.playOnLiterals();
        quietly(() -> foundingBook(g));
        BuildingManager b = g.getBuildingManager();
        Refining r = g.getSectors().refining();
        BuildingsTemplate plant = b.getTemplateByName("Oil Refinery"), house = b.getTemplateByName("House");
        double[] was = struck(r, house, plant);
        double nameplate = r.getInputAtCapacity(Good.CRUDE);
        double power = b.totalBySector(r.key(), t -> r.runPowerCost(t)) / nameplate;
        System.out.printf("   a refinery's nameplate is %s t of crude a month, the struck prices a kW a month: commerce %s, industry %s, works %s%n",
                f(nameplate), f(was[0]), f(was[1]), f(was[2]));
        check("fixture: the refinery stands and takes crude, the units are billed and the run's power a tonne is positive",
                nameplate > 0 && BuildingsTemplate.isHighVoltage(plant) && was[1] > 0 && power > 0, f(power) + " a tonne");

        Refining.RunPrices stands = r.runPrices();
        double vans = atPrices(r, was, NO_POWER, () -> r.runPrices().perTonne());
        System.out.printf("   a tonne of the run costs %s past its crude as the model has it, %s with the power prices at nothing (the vans' diesel); the power a tonne %s%n",
                f(stands.perTonne()), f(vans), f(power));
        check("runPrices().perTonne() is dearer by the refinery's runPowerCost over its nameplate crude: the vans' diesel and the units' power, to 1e-9",
                vans >= 0 && power > 0 && near(stands.perTonne() - vans, power, TO_THE_BIT), f(stands.perTonne() - vans) + " against " + f(power));

        // What the first barrel's products fetch: runRule()'s own first figure at a crude of one a tonne and nothing else a tonne is its margin over it.
        double first = Refining.runRule(r.flow(), at(stands, 1, 0)).first();
        double value = 1 + first;
        check("fixture: the first barrel's products fetch more than the vans' diesel and the power cost together", Double.isFinite(value) && value > vans + power,
                f(value) + " a tonne of crude against " + f(vans + power));
        // The crude price at which the barrel beats the crude and the vans by `over` of the power a tonne: under 1 it does not also beat the power, over 1 it does.
        double[] over = { .01, .5, .99, 1.01, 2 };
        for (int i = 0; i < over.length; i++) {
            double crude = value - vans - over[i] * power;
            Refining.RunVerdict withPower = Refining.runRule(r.flow(), at(stands, crude, stands.perTonne()));
            Refining.RunVerdict vansOnly = Refining.runRule(r.flow(), at(stands, crude, vans));
            boolean pays = over[i] > 1;
            check("crude at " + f(crude) + " a tonne, the first barrel " + (pays ? "beating" : "beating the crude and the vans but not")
                            + " the power (" + f(over[i]) + " of it to spare): the run is " + (pays ? "the whole nameplate" : "none, at the first barrel"),
                    pays ? withPower.share() == 1 && withPower.stop() == Refining.RunStop.NAMEPLATE && withPower.first() > 0
                            : withPower.share() == 0 && withPower.stop() == Refining.RunStop.FIRST && withPower.first() < 0,
                    "share " + f(withPower.share()) + ", " + withPower.stop() + ", first " + f(withPower.first()));
            check("...and with the vans' diesel alone it would run the whole nameplate (the barrel beats the crude and the vans)",
                    vansOnly.share() == 1 && vansOnly.stop() == Refining.RunStop.NAMEPLATE && vansOnly.first() > 0, "share " + f(vansOnly.share()) + ", first " + f(vansOnly.first()));
        }
        sectionEnd();
    }
}
