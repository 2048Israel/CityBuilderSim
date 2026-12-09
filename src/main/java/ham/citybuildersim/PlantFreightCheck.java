package ham.citybuildersim;

import ham.citybuildersim.sectors.Freight;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.PortDivision;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn
 * from the market with no buyer's row (Game.buyPowerFuel()), so no haul was paid, carried or counted in the fleet's need for them, and the
 * planner priced the plants' coal at the mine. REV-PW1's low, left by PW1-R.
 *
 * THE TIMING, which every section reads by. The fuel of month t-1's dispatch is drawn at the top of month t, in the same breath as the
 * haul of month t-1's cargo (Game.startOfMonthUpdate(): buyPowerFuel() just before chargeFreight()), so the plants' fuel is billed at the
 * shares in force while it moved, in the same haul as the works' cargo, and no row crosses a save. A harness reads the sectors' rows and
 * the shares BEFORE the month that bills them runs, and Haulage's figures and the statements after it.
 * These modern coal fixtures assert that automatic building, historical forms and pending demolitions cannot change their nameplates
 * before the haul. Nameplate quantities are held before it too: construction can open a shop after the haul. The held quantities are weighed by
 * Haulage.nameplateNeed() after the haul has struck its trade shares; closing nameplates belong to the next haul.
 *
 * What this has to prove:
 *   1. THE PLANTS' COAL FROM THE CITY'S OWN MINE IS HAULED: in a city that burns coal from its own mine and has no works buying coal,
 *      the legs the haul bills exceed the sectors' own by the plants' legs (the plants' row, at the shares in force), the row holds what
 *      the market drew for the city, and the utility pays a freight bill.
 *   2. THE HAUL IS PAID TO THE CENT: the utility's freight is the Haulage, rail and port lines its row was billed, it is what Freight
 *      booked from the plants (its bills less the sectors' lines), the utility's income falls by exactly it, and the money audit closes.
 *   3. THE FLEET COUNTS THE PLANTS: the need holds the plants' fuel burned in the month last struck at the leg a received tonne weighs,
 *      the deal holds a share for them, and the mine's coal sold to the plants is no longer counted as exported.
 *   4. THE PLANNER PRICES THE FUEL DELIVERED: a plant's marginal cost a kWh, the merit order's and the planner's year, is the fuel at the city's price and the
 *      haul of a unit of it (Haulage's leg price of a received tonne x the unit's tonnes), so the year the plants run is dearer by it.
 *   5. COAL BOUGHT ABROAD TOO IS HAULED: a month the mine held half of what the book burns, the row holds both parts and the haul bills both.
 *   6. A SHORT FLEET CARRIES THE PLANTS FIRST AND WHOLE (REV-PFR1 item 2): in a town whose plants' coal is the largest standing demand,
 *      a fleet cut short of the standing deals the plants a literal 1 and the mine the shortfall, and the next haul bills the plants all
 *      their legs and the mine its cut share, the money conserving. Dealt like a works, the plants took the shortfall and moved free.
 *   7. THE PLANTS' FUEL PAST THE TRUCKS IS HIRED OUTSIDE (REV-PFR1 P2): a fleet of half the plants' standing demand carries its capacity, all of it
 *      the plants', and no sector's; the rest of their legs is billed at the same tonne's price as outside haulage, paid abroad: its own TRADE line
 *      in the money audit, which closes, and a service in the trade record's bridge to the accounts (TradeFoot).
 *
 * Every expected figure is the model's own constant or getter; the fixture is PowerPriceCheck's coal town (the plants burn the coal of
 * the city's own mine, and no works buys coal), and it CAUSES its condition: the harness asserts the plants bought coal at home before
 * a section reads a figure.
 */
public class PlantFreightCheck {

    static int fails = 0, checks = 0, sectionStart = 0;

    /** The most months a town is played past its warm-up while it waits for the plants to buy coal at home, before the fixture is called wrong. */
    static final int MONTHS_TO_COAL = 24;

    /** How near two money figures that are one sum two ways must be, of the larger. */
    static final double TO_THE_CENT = 1e-9;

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

    /* =====================================================================
       THE FIXTURE
       ===================================================================== */

    /** The nameplate quantities that stood before the haul, with its later trade weights applied by the real Haulage method. */
    static final class Nameplate extends Sector {
        final double[] input = new double[Good.values().length], output = new double[Good.values().length];
        final boolean[] captive = new boolean[Good.values().length];

        Nameplate(Sector s) {
            super(s.key(), s.label(), s.group());
            for (Good g : s.goodsUsed()) uses(g);
            for (Good g : s.goodsMade()) makes(g);
            for (Good g : Good.values()) {
                input[g.ordinal()] = s.getInputAtCapacity(g);
                output[g.ordinal()] = s.getCapacity(g);
                captive[g.ordinal()] = s.captive(g);
            }
        }

        @Override public double getInputAtCapacity(Good g) { return input[g.ordinal()]; }
        @Override public double getCapacity(Good g) { return output[g.ordinal()]; }
        @Override public boolean captive(Good g) { return captive[g.ordinal()]; }
    }

    /** One month run: what stood before the haul billed it, and what Haulage and the statements held after. */
    static final class Month {
        /** PowerPriceCheck's step: the book the fuel was struck from, the units drawn at home and abroad. */
        PowerPriceCheck.Step step;
        /** Before: the shares in force while the cargo moved, by good, and the city's own bulk's. */
        final double[] rail = new double[Good.values().length], sea = new double[Good.values().length];
        double home, quay;
        /** Before: the sectors' own legs at those shares, summed over Haulage.legTonnes(); the coal the sectors' rows hold bought at home and shipped. */
        double sectorsLegs, sectorsCoalHome, sectorsCoalExported;
        /** After: the plants' row's legs at those shares (Haulage.legTonnes() of the row), and the units it holds. */
        double plantsLegs, rowLocal, rowImported;
        /** After: Haulage's tonnes billed, carried and need, the held sectors' nameplates at the haul's trade weights, and the plants' part. */
        double tonnes, carried, need, sectorsNeed, plantsNeed;
        final Map<String, Double> sectorsNeedBy = new LinkedHashMap<>();
        /** After: the utility's freight paid, and by what it was billed as. */
        double freight;
        Map<String, Double> freightBy;
    }

    /** The sectors' own city-leg tonnes of the rows they hold now, at the month's shares: what the haul of the next month bills them, the plants apart. */
    static double sectorsLegs(Game g, Month m) {
        Freight fr = g.getSectors().freight();
        double legs = 0;
        for (Sector s : g.getSectors().all()) {
            if (s == fr) continue;
            for (Good good : Good.values()) legs += Haulage.legTonnes(s, good, m.rail[good.ordinal()], m.sea[good.ordinal()], m.home, m.quay);
        }
        return legs;
    }

    /** Runs one month of a city, reading the sectors' rows and the shares before it and Haulage and the utility after. */
    static Month month(PowerPriceCheck.City c) {
        Game g = c.g;
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        Month m = new Month();
        for (Good good : Good.values()) {
            m.rail[good.ordinal()] = fr.railShareInForce(good);
            m.sea[good.ordinal()] = fr.seaShareInForce(good);
        }
        m.home = fr.getHomeShare();
        m.quay = fr.getQuayShare();
        // nextMonth() runs the auto-builder, recipe/form resets and pending closures before startOfMonthUpdate() hauls.
        // They are inactive in these fixtures: pass() returns while off; Recipes returns for modern founding; no form or closure is pending.
        boolean allFitted = g.getBuildingManager().getStacksView().stream().noneMatch(BuildingsStacks::hasUnfitted);
        boolean closing = g.getBuildingManager().getControl().demolitions().stream().anyMatch(d -> d.closing);
        check("fixture: no pre-haul auto-build, historical recipe/form reset or pending demolition can change the held nameplates",
                !g.getAutoBuilder().isOn() && !g.foundedUnfitted() && allFitted && g.getEquipmentForms().driven().isEmpty()
                        && !closing && g.autoBuildProbeForTest == null,
                "auto " + g.getAutoBuilder().isOn() + ", historical " + g.foundedUnfitted() + ", all fitted " + allFitted + ", closing " + closing);
        Map<String, Nameplate> nameplates = new LinkedHashMap<>();
        for (Sector s : g.getSectors().all()) if (s != fr) nameplates.put(s.key(), new Nameplate(s));
        m.sectorsLegs = sectorsLegs(g, m);
        for (Sector s : g.getSectors().all()) {
            m.sectorsCoalHome += s.unitsBoughtLocal(Good.THERMAL_COAL);
            m.sectorsCoalExported += s.unitsExported(Good.THERMAL_COAL);
        }
        m.step = PowerPriceCheck.run(c);
        UtilitiesHandler.FuelRow row = c.u.fuelRow();
        for (Good good : Good.values()) m.plantsLegs += Haulage.legTonnes(row, good, m.rail[good.ordinal()], m.sea[good.ordinal()], m.home, m.quay);
        m.rowLocal = row.unitsBoughtLocal(Good.THERMAL_COAL);
        m.rowImported = row.unitsImported(Good.THERMAL_COAL);
        m.tonnes = h.getTonnes();
        m.carried = h.getCarried();
        m.need = h.getNeed();
        m.plantsNeed = h.plantsNeed();
        for (Nameplate s : nameplates.values()) {
            double need = h.nameplateNeed(s);
            m.sectorsNeedBy.put(s.key(), need);
            m.sectorsNeed += need;
        }
        m.freight = c.u.getFuelFreight();
        m.freightBy = new LinkedHashMap<>(c.u.getFuelFreightBy());
        return m;
    }

    /** The coal town played until the plants have bought coal at home: the warm-up, then months until a month's draw was bought of the mine. */
    static PowerPriceCheck.City town() {
        PowerPriceCheck.City c = PowerPriceCheck.town("pfr1", true, 0);
        PowerPriceCheck.play(c, PowerPriceCheck.WARM);
        for (int i = 0; i < MONTHS_TO_COAL && c.last().localUnits <= 0; i++) PowerPriceCheck.run(c);
        return c;
    }

    /** What the sectors' statements were billed under one name this month, summed over every sector but Freight. */
    static double sectorsLines(Game g, String what) {
        Freight fr = g.getSectors().freight();
        double total = 0;
        for (Sector s : g.getSectors().all()) if (s != fr) total += s.otherInputParts().getOrDefault(what, 0.0);
        return total;
    }

    /* =====================================================================
       MAIN
       ===================================================================== */

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        System.out.println("=== PlantFreightCheck: the power plants' fuel pays its freight, through the game's own month (PFR1) ===");
        PowerPriceCheck.City c = town();
        Month m = month(c);
        hauled(c, m);
        paid(c, m);
        counted(c, m);
        opening();
        delivered(c);
        both(c);
        firstAndWhole();
        pastTheTrucks();
        int red = fails + PowerPriceCheck.fails;
        System.out.println(red == 0 ? "PlantFreightCheck: all ok (" + checks + " checks)" : "PlantFreightCheck: " + red + " FAILED of " + checks);
        System.exit(red);
    }

    /* ---------- 1 ---------- */

    static void hauled(PowerPriceCheck.City c, Month m) {
        section("1. the plants' coal from the city's own mine is hauled");
        PowerPriceCheck.Step st = m.step;
        double tpu = Good.THERMAL_COAL.tonnesPerUnit();
        double burned = st.book.fuel.getOrDefault("THERMAL_COAL", 0.0);
        System.out.printf("   month %d: plants' coal %.3f units burned (%.3f t), drawn %.3f at home + %.3f abroad; Haulage billed %.3f t, carried %.3f t; need %.3f t "
                        + "(the sectors' own nameplates %.3f t); the legs without the plants %.3f t, the plants' legs %.3f t; the utility paid %s freight%n",
                st.month, burned, burned * tpu, st.localUnits, st.importedUnits, m.tonnes, m.carried, m.need, m.sectorsNeed, m.sectorsLegs, m.plantsLegs, f(m.freight));
        check("fixture: the plants burned coal and bought it of the city's own mine", burned > 0 && st.localUnits > 0, f(st.localUnits) + " units at home");
        check("fixture: no works buys coal at home", m.sectorsCoalHome == 0, f(m.sectorsCoalHome) + " units");
        check("fixture: the sectors' own legs are a month's cargo the haul billed", m.sectorsLegs > 0 && m.tonnes > 0, f(m.sectorsLegs) + " t of " + f(m.tonnes) + " t");
        check("the plants' row holds what the market drew for the city, at home and abroad", near(m.rowLocal, st.localUnits, 1e-12) && near(m.rowImported, st.importedUnits, 1e-12),
                f(m.rowLocal) + " + " + f(m.rowImported) + " against " + f(st.localUnits) + " + " + f(st.importedUnits));
        check("the plants' legs are positive and no more than the coal's tonnes", m.plantsLegs > 0 && m.plantsLegs <= (st.localUnits + st.importedUnits) * tpu * (1 + 1e-9),
                f(m.plantsLegs) + " t of " + f((st.localUnits + st.importedUnits) * tpu) + " t");
        check("the haul billed the plants' coal: the legs it billed are the sectors' own plus the plants' legs, to 1e-9", near(m.tonnes, m.sectorsLegs + m.plantsLegs, 1e-9),
                f(m.tonnes) + " t against " + f(m.sectorsLegs) + " + " + f(m.plantsLegs));
        check("the utility paid a freight bill for it", m.freight > 0, f(m.freight));
        sectionEnd();
    }

    /* ---------- 2 ---------- */

    static void paid(PowerPriceCheck.City c, Month m) {
        section("2. the haul is paid to the cent");
        Game g = c.g;
        UtilitiesHandler u = c.u;
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        double haulage = m.freightBy.getOrDefault(Haulage.BILLED_AS, 0.0);
        double rail = m.freightBy.getOrDefault("Rail freight", 0.0);
        double ports = m.freightBy.getOrDefault(PortDivision.BILLED_AS, 0.0);
        double lines = haulage + rail + ports;
        double fromHaulage = h.getBill() - sectorsLines(g, Haulage.BILLED_AS);
        double fromRail = fr.getHaulageBilled() - sectorsLines(g, "Rail freight");
        double fromPorts = fr.portDivision().getHandlingBilled() - sectorsLines(g, PortDivision.BILLED_AS);
        System.out.printf("   freight paid %s = Haulage %s + rail %s + ports %s; Freight booked %s + %s + %s beyond the sectors' lines; the lines billed: %s%n",
                f(m.freight), f(haulage), f(rail), f(ports), f(fromHaulage), f(fromRail), f(fromPorts), m.freightBy);
        check("fixture: Haulage carried the plants' coal and billed it a line", haulage > 0, f(haulage));
        check("the utility's freight paid is the Haulage, rail and port lines its row was billed, to 1e-9", near(m.freight, lines, TO_THE_CENT), f(m.freight) + " against " + f(lines));
        check("...and nothing else was billed it: every line is one of the three", near(m.freight, haulage + rail + ports, TO_THE_CENT) && m.freightBy.size() <= 3, m.freightBy + "");
        check("Haulage's bill less the sectors' Haulage lines is the plants' Haulage line, to 1e-9", near(fromHaulage, haulage, TO_THE_CENT), f(fromHaulage) + " against " + f(haulage));
        check("the railway's bill less the sectors' Rail freight lines is the plants' rail line, to 1e-9",
                near(fromRail, rail, TO_THE_CENT) || Math.abs(fromRail - rail) <= TO_THE_CENT * Math.max(1, fr.getHaulageBilled()), f(fromRail) + " against " + f(rail));
        check("the ports' handling less the sectors' lines is the plants' port line, to 1e-9",
                near(fromPorts, ports, TO_THE_CENT) || Math.abs(fromPorts - ports) <= TO_THE_CENT * Math.max(1, fr.portDivision().getHandlingBilled()), f(fromPorts) + " against " + f(ports));
        check("Freight's other revenue is every shipper's lines, the plants' beside the sectors': the freight the plants paid is in it, to 1e-9",
                fr.statement().otherRevenue >= m.freight * (1 - TO_THE_CENT)
                        && near(fr.statement().otherRevenue, sectorsLines(g, Haulage.BILLED_AS) + sectorsLines(g, "Rail freight") + m.freight + sectorsLines(g, PortDivision.BILLED_AS), TO_THE_CENT),
                f(fr.statement().otherRevenue) + " against the sectors' " + f(sectorsLines(g, Haulage.BILLED_AS) + sectorsLines(g, "Rail freight")) + " + " + f(m.freight));

        // The utility's income, with and without the freight: the same month, the row's freight taken off the handler and put back.
        Map<String, Double> by = new LinkedHashMap<>(u.getFuelFreightBy());
        double paid = u.getFuelFreight(), income = u.getElectricityIncome(), net = g.getServicesManager().getServiceNetIncome();
        u.fuelRow().reset();
        double incomeWithout = u.getElectricityIncome(), netWithout = g.getServicesManager().getServiceNetIncome();
        u.fuelRow().restoreFreight(paid, by);
        check("the electricity income falls by exactly the freight paid, against the same month without it, to 1e-9",
                paid > 0 && near(incomeWithout - income, paid, TO_THE_CENT), f(incomeWithout - income) + " against " + f(paid));
        check("...and the services' net the treasury takes falls by it too", near(netWithout - net, paid, TO_THE_CENT), f(netWithout - net) + " against " + f(paid));
        check("the handler's freight is what it was before the comparison", u.getFuelFreight() == paid && u.getFuelFreightBy().equals(by) && u.getElectricityIncome() == income);

        MoneyAudit.Result r = m.step.audit;
        check("the audit notes the plants' freight: its \"chk - utilities Freight\" line is the freight paid, to 1e-9", near(r.figure("chk - utilities Freight"), paid, TO_THE_CENT),
                f(r.figure("chk - utilities Freight")) + " against " + f(paid));
        int open = 0;
        double worst = 0;
        for (int i = 0; i < PowerPriceCheck.audits.size(); i++) {
            MoneyAudit.Result a = PowerPriceCheck.audits.get(i);
            if (Math.abs(a.residual) > MoneyAudit.tolerance(a.moved())) {
                open++;
                System.out.println("  open: " + PowerPriceCheck.auditCities.get(i) + " " + a);
            }
            worst = Math.max(worst, Math.abs(a.residual));
        }
        check("the money audit closes in every month of the fixture (" + PowerPriceCheck.audits.size() + " months), the freight's month among them",
                open == 0 && Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()), open + " months open; worst residual " + f(worst) + ", this month's " + f(r.residual));
        sectionEnd();
    }

    /* ---------- 3 ---------- */

    static void counted(PowerPriceCheck.City c, Month m) {
        section("3. the fleet counts the plants");
        Game g = c.g;
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        Haulage.LegPrice price = h.legPrice();
        double q = h.getSteadyQuote();
        // A city with no railway and no berth has no relief on a received tonne: the leg's weight is the truck's, whole.
        check("fixture: no railed home tonne and no quay share, so a received tonne's leg is the leg price over the quote (the railed part of it nothing)",
                fr.getHomeShare() == 0 && fr.getQuayShare() == 0 && q > 0, "home " + fr.getHomeShare() + ", quay " + fr.getQuayShare() + ", quote " + f(q));
        double want = 0;
        for (Map.Entry<String, Double> e : m.step.book.fuel.entrySet()) {
            Good good = Good.byName(e.getKey());
            if (good == null || good.traffic() != Traffic.BULK || !(e.getValue() > 0)) continue;
            want += e.getValue() * good.tonnesPerUnit() * price.in(good) / q;
        }
        System.out.printf("   need %.3f t = the sectors' %.3f t + the plants' %.3f t (the fuel burned %s at the leg price over the quote: %.3f t); standing %.3f t, share dealt %s%n",
                m.need, m.sectorsNeed, m.plantsNeed, m.step.book.fuel, want, h.getStanding(Trade.CITY), h.sectorShares().get(Trade.CITY));
        System.out.println("   held sector nameplates at the haul's weights: " + m.sectorsNeedBy);
        check("the need holds the plants' legs: the need less the sectors' own nameplates is plantsNeed(), positive, to 1e-9",
                m.plantsNeed > 0 && near(m.need - m.sectorsNeed, m.plantsNeed, TO_THE_CENT), f(m.need - m.sectorsNeed) + " against " + f(m.plantsNeed));
        check("plantsNeed() is the fuel the struck book burned at its tonnes a unit and the leg a received tonne weighs, to 1e-9", near(m.plantsNeed, want, TO_THE_CENT),
                f(m.plantsNeed) + " against " + f(want));
        check("the deal holds a share for the plants under Trade.CITY, and the tonnes it was dealt are its share of the need", h.sectorShares().containsKey(Trade.CITY)
                && near(h.getStanding(Trade.CITY), h.sectorShares().get(Trade.CITY) * m.plantsNeed, TO_THE_CENT), f(h.getStanding(Trade.CITY)) + " dealt");
        // The coal's export share struck at the haul is the units shipped over those and the units bought at home (Haulage.strikeTrade()); a made tonne's leg weighs it, with no railway and no berth.
        double shipped = m.sectorsCoalExported, boughtHome = m.sectorsCoalHome + m.rowLocal, exportShare = shipped / (shipped + boughtHome);
        check("fixture: the mine ships coal abroad beside what the plants buy of it, so the coal's export share is a share, and the plants' coal is a part of what it did not ship",
                shipped > 0 && m.rowLocal > 0 && exportShare < 1, f(shipped) + " units shipped, " + f(boughtHome) + " bought at home");
        check("the mine's coal sold to the plants is no longer counted as exported: the export share struck at the haul counts it among the units bought at home, to 1e-9",
                near(price.out(Good.THERMAL_COAL) / q, exportShare, TO_THE_CENT), f(price.out(Good.THERMAL_COAL) / q) + " against " + f(exportShare) + " (all of it shipped, 1, before)");
        sectionEnd();
    }

    /* ---------- 3b ---------- */

    /** A shop explicitly finishing after the haul must not enter the saved need until the following haul. */
    static void opening() {
        section("3b. a store opening after the haul belongs to the next haul's nameplates");
        PowerPriceCheck.City c = PowerPriceCheck.town("pfr1-opening", true, 0);
        PowerPriceCheck.play(c, PowerPriceCheck.WARM);
        Game g = c.g;
        BuildingManager b = g.getBuildingManager();
        BuildingsTemplate store = b.getTemplateByName("Convenience Store");
        long before = b.countByName(store.getName());
        Game.BuildResult placed = g.buildStack(store, 1, false);
        BuildingsStacks site = b.getStack(store);
        check("fixture: an ordinary store order is on site, with no new store standing before the haul",
                placed == Game.BuildResult.SUCCESS && site != null && site.getUnderConstruction() > 0 && b.countByName(store.getName()) == before, placed + "");
        if (site == null) { sectionEnd(); return; }
        // Gift the scratch site its earlier work; the real month must supply its last point and open it after charging freight.
        site.setConstructionProgress(site.pointsOnSite() - 1);
        check("fixture: the store site owes exactly its last point before the month runs", site.owedPoints() == 1,
                f(site.owedPoints()) + " points owed");
        Month m = month(c);
        long opened = b.countByName(store.getName()) - before;
        int waited = 1;
        for (; opened == 0 && site.owedPoints() > 0 && waited < OPENING_MONTHS; waited++) {
            m = month(c);
            opened = b.countByName(store.getName()) - before;
        }
        Haulage h = g.getSectors().freight().haulage();
        double closingNeed = 0;
        for (Sector s : g.getSectors().all()) closingNeed += h.nameplateNeed(s);
        double added = opened * store.uses(Good.GRAINS) * Good.GRAINS.tonnesPerUnit();
        double retailChange = h.nameplateNeed(g.getSectors().retail()) - m.sectorsNeedBy.get(Sectors.RETAIL);
        System.out.printf("   opened %d store(s) in the %d month(s) run: Retail gained %.9f t, the stores' grains %.9f t; held sectors %.9f t, closing sectors %.9f t, saved need %.9f t%n",
                opened, waited, retailChange, added, m.sectorsNeed, closingNeed, m.need);
        check("fixture: the month really opened the store after the haul, adding its own grain legs at nameplate",
                opened > 0 && b.getPointsBuilt() >= 1 && added > 0 && near(retailChange, added, TO_THE_CENT),
                f(retailChange) + " against " + f(added) + "; actual work " + f(b.getPointsBuilt()));
        check("closing nameplates cannot replace the haul's held nameplates: the late read breaks the original 1e-9 equality",
                closingNeed > m.sectorsNeed && !near(m.need - closingNeed, m.plantsNeed, TO_THE_CENT), f(m.need - closingNeed) + " against " + f(m.plantsNeed));
        check("the actual whole haul is still the sectors' cargo plus the plants' legs, all carried, to 1e-9",
                near(m.tonnes, m.sectorsLegs + m.plantsLegs, TO_THE_CENT) && near(m.carried, m.tonnes, TO_THE_CENT),
                f(m.tonnes) + " against " + f(m.sectorsLegs) + " + " + f(m.plantsLegs));
        check("the actual bill is the sectors' Haulage lines plus the plants' line, the utility pays its lines, and money conserves",
                near(h.getBill(), sectorsLines(g, Haulage.BILLED_AS) + m.freightBy.getOrDefault(Haulage.BILLED_AS, 0.0), TO_THE_CENT)
                        && near(m.freight, m.freightBy.values().stream().mapToDouble(Double::doubleValue).sum(), TO_THE_CENT)
                        && Math.abs(m.step.audit.residual) <= MoneyAudit.tolerance(m.step.audit.moved()), f(h.getBill()) + "; audit " + f(m.step.audit.residual));
        sectionEnd();
        counted(c, m);
    }

    /* ---------- 4 ---------- */

    static void delivered(PowerPriceCheck.City c) {
        section("4. the planner prices the plants' fuel delivered");
        Game g = c.g;
        UtilitiesHandler u = c.u;
        Haulage h = g.getSectors().freight().haulage();
        BuildingsTemplate coal = g.getBuildingManager().getTemplateByName("Coal Power Plant");
        Good fuel = Good.THERMAL_COAL;
        // The haul of a unit of coal: its tonnes at Haulage's leg price of a received tonne, as the works are weighed (ProcessingSector's legs).
        double haul = fuel.tonnesPerUnit() * h.legPrice().in(fuel);
        double perKwh = coal.fuelPerKwh();
        // The city's own freight source (Game's wiring) first, then none, then put back: the only difference between the two reads is the source.
        double with = u.marginalOf(coal), yearWith = u.yearRunning(Map.of());
        u.setFuelFreight(null);
        double without = u.marginalOf(coal), yearWithout = u.yearRunning(Map.of());
        u.setFuelFreight(good -> good.tonnesPerUnit() * g.getSectors().freight().haulage().legPrice().in(good));
        double back = u.marginalOf(coal), yearBack = u.yearRunning(Map.of());
        System.out.printf("   coal: the haul of a unit is %s, a kWh burns %s of a unit: marginal %s with the freight, %s without; the planner's year %s against %s%n",
                f(haul), f(perKwh), f(with), f(without), f(yearWith), f(yearWithout));
        check("fixture: the haul of a unit of coal is positive (Haulage has a quote, and a received tonne a leg) and a kWh burns coal", haul > 0 && perKwh > 0 && coal.getFuel() == fuel, f(haul) + " a unit, " + f(perKwh) + " a kWh");
        check("a kWh of the coal plant costs the haul of the fuel it burns more with the city's freight source than without, to 1e-12: tonnes a unit x the leg price of a received tonne x the fuel a kWh",
                with - without > 0 && near(with - without, haul * perKwh, 1e-12), f(with - without) + " against " + f(haul * perKwh));
        check("the planner's year the plants run (yearRunning, no plant added) is the higher with the freight", yearWith > yearWithout, f(yearWith) + " against " + f(yearWithout));
        check("the freight source put back prices as the city's own did: the marginal and the year are what they were, to 1e-12",
                near(back, with, 1e-12) && near(yearBack, yearWith, 1e-12), f(back) + " against " + f(with) + ", year " + f(yearBack) + " against " + f(yearWith));
        sectionEnd();
    }

    /* ---------- 5 ---------- */

    static void both(PowerPriceCheck.City c) {
        section("5. coal bought abroad too is hauled");
        Sector coal = c.g.getSectors().byKey(Sectors.COAL_MINING);
        double burn = c.u.getStruckBook().fuel.getOrDefault("THERMAL_COAL", 0.0);
        coal.setStock(Good.THERMAL_COAL, burn / 2);
        Month m = month(c);
        PowerPriceCheck.Step st = m.step;
        double tpu = Good.THERMAL_COAL.tonnesPerUnit();
        System.out.printf("   month %d: burned %.3f, drawn %.3f at home + %.3f abroad; Haulage billed %.3f t = the sectors' %.3f + the plants' %.3f; the utility paid %s%n",
                st.month, st.book.fuel.getOrDefault("THERMAL_COAL", 0.0), st.localUnits, st.importedUnits, m.tonnes, m.sectorsLegs, m.plantsLegs, f(m.freight));
        check("fixture: the mine held half of the burn, so the plants bought at home and abroad", st.localUnits > 0 && st.importedUnits > 0, f(st.localUnits) + " + " + f(st.importedUnits));
        check("the row holds both parts, as the market drew them", near(m.rowLocal, st.localUnits, 1e-12) && near(m.rowImported, st.importedUnits, 1e-12));
        check("the haul bills both: the legs are the sectors' own plus the plants' legs, which are positive and no more than the coal's tonnes",
                near(m.tonnes, m.sectorsLegs + m.plantsLegs, 1e-9) && m.plantsLegs > 0 && m.plantsLegs <= (st.localUnits + st.importedUnits) * tpu * (1 + 1e-9),
                f(m.tonnes) + " t against " + f(m.sectorsLegs) + " + " + f(m.plantsLegs));
        check("the utility paid for it, and its lines are the freight paid to 1e-9", m.freight > 0 && near(m.freight, m.freightBy.values().stream().mapToDouble(Double::doubleValue).sum(), TO_THE_CENT), f(m.freight));
        check("the month's money audit closes", Math.abs(st.audit.residual) <= MoneyAudit.tolerance(st.audit.moved()), f(st.audit.residual));
        sectionEnd();
    }

    /* ---------- 6 ---------- */

    /**
     * The houses' draw in section 6's and 7's towns, a share of a Coal Power Plant's output (PowerPriceCheck.town()'s ask): the plants' coal the
     * largest standing demand on the trucks, the mine still exporting the rest (40,524 t against the mine's 19,087 t when written, REV-PFR1 item 2).
     * 0.45 since PW8's tariff at the cost of service, from 0.5: the town's power is about a fifth dearer at m7-m8 (6.2e-7 a kWh against 5.2e-7),
     * the mine's coal grows 12,600 t less by m8, and at 0.5 it had no legs at the last haul (the plants 43,344 t, the mine 0 t). At 0.4 the mine's
     * exports pass the plants' coal.
     */
    static final double PLANTS_LARGEST_ASK = 0.45;

    /** The part of the mine's standing demand section 6's fleet is cut short by: half, so a deal that served the plants first cuts the mine and leaves it some. */
    static final double SHORT_OF_MINE = 0.5;

    /**
     * The months 3b waits at most for its store to open after the haul: a month that orders the builders' own depot can hand it all the
     * crews' work first (BuildingManager, THE BUILDERS' OWN DEPOTS FIRST), the store's last point with it (PW8's path on the merge with
     * MA3: a Construction Depot ordered and finished in month 10 took the whole 400 points), and the next month opens it.
     */
    static final int OPENING_MONTHS = 3;

    /** A sector's city-leg tonnes of the rows it holds now, at the shares in force: what the next haul bills it. */
    static double legsOf(Game g, Shipper s) {
        Freight fr = g.getSectors().freight();
        double legs = 0;
        for (Good good : Good.values()) legs += Haulage.legTonnes(s, good, fr.railShareInForce(good), fr.seaShareInForce(good), fr.getHomeShare(), fr.getQuayShare());
        return legs;
    }

    static void firstAndWhole() {
        section("6. a short fleet carries the plants' fuel first and whole, and the works take the shortfall");
        PowerPriceCheck.City c = PowerPriceCheck.town("pfr1-short", true, PLANTS_LARGEST_ASK);
        PowerPriceCheck.play(c, PowerPriceCheck.WARM);
        for (int i = 0; i < MONTHS_TO_COAL && c.last().localUnits <= 0; i++) PowerPriceCheck.run(c);
        Game g = c.g;
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        Sector mine = g.getSectors().byKey(Sectors.COAL_MINING);

        // The standing demands the last haul left, the fleet sufficing: every key with legs dealt its whole need.
        // ...and the sectors that stood with legs, the ones the cut deals first (a sector asking for the first time is dealt the newest share, FR8).
        java.util.Set<String> stood = new java.util.HashSet<>();
        double plantsStanding = h.getStanding(Trade.CITY), mineStanding = h.getStanding(mine.key()), sectorsStanding = 0, largest = 0;
        int withLegs = 0;
        for (Sector s : g.getSectors().all()) {
            double st = h.getStanding(s.key());
            if (!(st > 0)) continue;
            withLegs++;
            stood.add(s.key());
            sectorsStanding += st;
            largest = Math.max(largest, st);
        }
        System.out.printf("   standing at the last haul: the plants %.3f t, the sectors %.3f t (Coal Mining %.3f t, %d with legs); the city's share %.6f%n",
                plantsStanding, sectorsStanding, mineStanding, withLegs, h.getShare());
        check("fixture: the fleet sufficed at the last haul, the plants' coal is the largest standing demand, the mine the largest sector's, and another sector has legs",
                !(h.getShare() < 1) && plantsStanding > largest && mineStanding == largest && withLegs >= 2 && c.last().localUnits > 0,
                f(plantsStanding) + " t against the largest sector's " + f(largest));

        // THE FLEET CUT: short of the standing by half the mine's, before the month whose top hauls and deals on it. The plants' part is
        // the coming haul's: the fuel the struck book burned, at the leg a received tonne weighs now (section 3's rule), since the plants
        // are dealt first and whole; at the last haul's standing, a month whose burn fell by more than half the mine's dealt no cut (PW8's
        // path: 40,530 t coming against 43,388 t standing).
        double plantsComing = 0, quote = h.getSteadyQuote();
        for (Map.Entry<String, Double> e : g.getServicesManager().getUtilitiesHandler().getStruckBook().fuel.entrySet()) {
            Good good = Good.byName(e.getKey());
            if (good != null && good.traffic() == Traffic.BULK && e.getValue() > 0 && quote > 0) plantsComing += e.getValue() * good.tonnesPerUnit() * h.legPrice().in(good) / quote;
        }
        double cover = plantsComing + sectorsStanding - SHORT_OF_MINE * mineStanding, trucks = cover / h.tonnesATruck();
        while (trucks * h.tonnesATruck() < cover) trucks = Math.nextUp(trucks);
        fr.setPantry(Good.TRUCKS, trucks);
        Month dealtMonth = month(c);

        double fleet = h.getCapacityInForce(), plantsNow = h.plantsNeed(), room = fleet - plantsNow, others = 0;
        boolean othersWhole = true, newcomersNewest = true;
        int newcomers = 0;
        StringBuilder shares = new StringBuilder();
        for (Sector s : g.getSectors().all()) {
            if (!(h.getStanding(s.key()) > 0) && !(h.nameplateNeed(s) > 0)) continue;
            shares.append(String.format("%s %.6f; ", s.key(), h.shareOf(s.key())));
            if (s == mine) continue;
            others += h.getStanding(s.key());
            if (stood.contains(s.key())) othersWhole &= h.shareOf(s.key()) == 1;
            else { newcomers++; newcomersNewest &= h.shareOf(s.key()) == h.openingShare(); }
        }
        shares.append(String.format("%s %s", Trade.CITY, h.shareOf(Trade.CITY)));
        System.out.printf("   the haul dealt on %.3f t of trucks: the plants %.3f t, the room left %.3f t; %s%n", fleet, plantsNow, room, shares);
        check("fixture: the fleet the haul dealt on is short of the standing, by less than the mine's",
                h.getShare() < 1 && room > 0 && fleet < plantsNow + sectorsStanding && h.getStanding(mine.key()) > 0, f(fleet) + " t");
        check("the plants' fuel is served first and whole: a literal 1, dealt its whole need",
                h.shareOf(Trade.CITY) == 1 && h.getStanding(Trade.CITY) == plantsNow && plantsNow > 0, h.shareOf(Trade.CITY) + ", " + f(h.getStanding(Trade.CITY)) + " t of " + f(plantsNow));
        check("...every other sector that stood keeps a literal 1, one asking for the first time is dealt the newest share (FR8: the room the standing leave), and the mine, the largest sector,"
                        + " takes the whole shortfall: it is dealt the room the plants and the others leave, to 1e-9",
                othersWhole && newcomersNewest && h.shareOf(mine.key()) < 1 && near(h.getStanding(mine.key()), room - others, 1e-9),
                f(h.getStanding(mine.key())) + " t against " + f(room - others) + " t; " + newcomers + " asking for the first time, the newest share " + h.openingShare() + "; " + shares);
        check("...so the standing share is the sectors' alone: under 1, and no less than the room left over what they were carried (each asks no more than that)",
                h.getStandingShare() < 1 && h.getStandingShare() >= room / sectorsStanding * (1 - 1e-9),
                f(h.getStandingShare()) + " against " + f(room / sectorsStanding));

        // THE NEXT HAUL BILLS ON THAT DEAL: the plants' row whole, the mine at its cut share.
        double mineLegs = legsOf(g, mine), mineShare = h.shareOf(mine.key());
        Month billed = month(c);
        double price = h.getCarried() > 0 ? h.getBill() / h.getCarried() : 0;
        double plantsLine = billed.freightBy.getOrDefault(Haulage.BILLED_AS, 0.0), mineLine = mine.otherInputParts().getOrDefault(Haulage.BILLED_AS, 0.0);
        System.out.printf("   month %d's haul: %.3f t carried for %s, a tonne at %s; the plants' %.3f t of legs billed %s; the mine's %.3f t at its share %.6f billed %s%n",
                billed.step.month, h.getCarried(), f(h.getBill()), f(price), billed.plantsLegs, f(plantsLine), mineLegs, mineShare, f(mineLine));
        check("the plants are carried and billed in full: their Haulage line is all their legs at the tonne's price, to 1e-9",
                plantsLine > 0 && billed.plantsLegs > 0 && near(plantsLine, billed.plantsLegs * price, TO_THE_CENT), f(plantsLine) + " against " + f(billed.plantsLegs * price));
        check("...and the mine is billed for its cut share at most: its line is no more than its legs at its share at that price, and less than its legs whole",
                mineLine > 0 && mineLegs > 0 && mineLine <= mineLegs * mineShare * price * (1 + 1e-9) && mineLine < mineLegs * price,
                f(mineLine) + " against " + f(mineLegs * mineShare * price) + " at its share, " + f(mineLegs * price) + " whole");
        check("the money conserves: Haulage's bill is the sectors' lines and the plants' line, the utility paid its lines, and the month's audit closes",
                near(h.getBill(), sectorsLines(g, Haulage.BILLED_AS) + plantsLine, TO_THE_CENT)
                        && near(billed.freight, billed.freightBy.values().stream().mapToDouble(Double::doubleValue).sum(), TO_THE_CENT)
                        && Math.abs(billed.step.audit.residual) <= MoneyAudit.tolerance(billed.step.audit.moved())
                        && Math.abs(dealtMonth.step.audit.residual) <= MoneyAudit.tolerance(dealtMonth.step.audit.moved()),
                f(h.getBill()) + " against " + f(sectorsLines(g, Haulage.BILLED_AS)) + " + " + f(plantsLine) + "; residuals " + f(dealtMonth.step.audit.residual) + ", " + f(billed.step.audit.residual));
        sectionEnd();
    }

    /* ---------- 7 ---------- */

    /** The part of the plants' standing demand section 7's fleet holds: half, so the plants' fuel alone passes what the trucks could carry (REV-PFR1 P2). */
    static final double FLEET_OF_PLANTS = 0.5;

    static void pastTheTrucks() {
        section("7. a fleet short of the plants' fuel alone carries what it can of it and no sector's, and the rest is hired outside and paid abroad");
        PowerPriceCheck.City c = PowerPriceCheck.town("pfr1-outside", true, PLANTS_LARGEST_ASK);
        PowerPriceCheck.play(c, PowerPriceCheck.WARM);
        for (int i = 0; i < MONTHS_TO_COAL && c.last().localUnits <= 0; i++) PowerPriceCheck.run(c);
        Game g = c.g;
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();

        // THE FLEET CUT to half the plants' standing demand, before the month whose top hauls on it.
        double plantsStanding = h.getStanding(Trade.CITY);
        fr.setPantry(Good.TRUCKS, FLEET_OF_PLANTS * plantsStanding / h.tonnesATruck());
        Month m = month(c);
        double fleet = h.getCapacityInForce(), price = h.getCarried() > 0 ? h.getBill() / h.getCarried() : 0;
        double plantsLine = m.freightBy.getOrDefault(Haulage.BILLED_AS, 0.0), outLine = m.freightBy.getOrDefault(Haulage.OUTSIDE_AS, 0.0);
        double lines = m.freightBy.values().stream().mapToDouble(Double::doubleValue).sum(), sectors = sectorsLines(g, Haulage.BILLED_AS);
        MoneyAudit.Result r = m.step.audit;
        System.out.printf("   month %d's haul on %.3f t of trucks: carried %.3f t for %s, a tonne at %s; the plants' %.3f t of legs: Haulage %s, outside %s (%.3f t); the sectors' %.3f t of legs billed %s%n",
                m.step.month, fleet, m.carried, f(h.getBill()), f(price), m.plantsLegs, f(plantsLine), f(outLine), h.getOutsideTonnes(), m.sectorsLegs, f(sectors));
        check("fixture: no horse form, the plants bought coal at home, and the plants' legs this haul pass the fleet it ran on by half again, the sectors having legs too",
                h.getHorseShare() == 0 && c.last().localUnits > 0 && fleet > 0 && m.plantsLegs > fleet * 1.5 && m.sectorsLegs > 0,
                f(m.plantsLegs) + " t against " + f(fleet) + " t");
        // "No sector", exactly: the plants alone over the trucks leave no room (Haulage.billMonth()), not capacity less firmSum x firmFit, its rounding.
        check("the trucks carry what they could and no more, all of it the plants': carried is the fleet, no sector is billed Haulage, the plants the fleet at the tonne's price, and Freight books that as its Haulage",
                near(m.carried, fleet, 1e-12) && sectors == 0 && plantsLine > 0 && near(plantsLine, fleet * price, TO_THE_CENT) && near(h.getBill(), plantsLine, TO_THE_CENT)
                        && near(fr.otherRevenueParts().getOrDefault("Haulage billed", 0.0), h.getBill(), TO_THE_CENT),
                f(m.carried) + " t of " + f(fleet) + "; sectors " + f(sectors) + ", plants " + f(plantsLine) + " against " + f(fleet * price) + ", Freight's Haulage " + f(fr.otherRevenueParts().getOrDefault("Haulage billed", 0.0)));
        check("...the rest of the plants' legs is hired outside at the same price: Haulage's outside tonnes and bill, the plants' \"" + Haulage.OUTSIDE_AS + "\" line, the utility's part paid abroad",
                near(h.getOutsideTonnes(), m.plantsLegs - fleet, 1e-9) && outLine > 0 && near(outLine, h.getOutsideTonnes() * price, TO_THE_CENT)
                        && near(h.getOutsideBill(), outLine, TO_THE_CENT) && near(c.u.getFuelFreightAbroad(), outLine, TO_THE_CENT),
                f(h.getOutsideTonnes()) + " t against " + f(m.plantsLegs - fleet) + "; " + f(outLine) + " against " + f(h.getOutsideTonnes() * price) + ", abroad " + f(c.u.getFuelFreightAbroad()));
        check("...so the plants pay their whole legs at the tonne's price, trucked or not, and their freight is their lines",
                near(plantsLine + outLine, m.plantsLegs * price, TO_THE_CENT) && near(m.freight, lines, TO_THE_CENT),
                f(plantsLine + outLine) + " against " + f(m.plantsLegs * price) + "; freight " + f(m.freight) + ", lines " + f(lines));
        check("the money conserves: the audit notes the freight paid at home, debits the outside haulage in TRADE, and the month closes",
                near(r.figure("- utilities OutsideHaulage"), outLine, TO_THE_CENT) && near(r.figure("chk - utilities Freight"), m.freight - outLine, TO_THE_CENT)
                        && r.tradeOut >= outLine && Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()),
                "outside " + f(r.figure("- utilities OutsideHaulage")) + ", at home " + f(r.figure("chk - utilities Freight")) + ", residual " + f(r.residual));
        // ...and the trade record bridges to the accounts in that month (TradeFoot, MTI1): the outside haulage is a service bought abroad with no good
        // behind it, so no partner counts it, and it is among the bridge's services.
        TradeFoot tf = TradeFoot.of(g);
        String why = tf == null ? "no record to read" : PartnersCheck.bridgeFails(tf, null);
        check("...and the trade record bridges to the accounts that month, the outside haulage among the services bought abroad (TradeFoot)",
                why == null && tf.bought().services() >= outLine * (1 - 1e-12), why == null ? "services bought " + f(tf.bought().services()) + ", the outside haulage " + f(outLine) : why);
        sectionEnd();
    }
}
