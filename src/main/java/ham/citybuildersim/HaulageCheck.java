package ham.citybuildersim;

import ham.citybuildersim.sectors.Freight;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;
import ham.citybuildersim.sectors.ProcessingSector;
import ham.citybuildersim.sectors.SpreadPlanner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Freight's trucks, held to FR2's brief: the city leg of every bulk tonne is
 * billed once, by Haulage, at a quote the trucks' own books set, and the vans
 * carry goods and nothing else.
 *
 * WHY THIS HARNESS EXISTS. Until FR2 every sector moved its own bulk in its own
 * vans, both sides of every door: an imported tonne paid its city leg twice, a
 * tonne between two works paid nobody and a siding saved nothing. FR2 (docs/queue/
 * FR2.md) moved the city leg to Freight's Haulage division. It was written by
 * one agent from the brief and is held here by another, from the brief's rules
 * and the model's own getters and constants: no figure below is typed in that a
 * getter or a constant could give. Ten claims, numbered as FR2.md section 6
 * numbers them (its 11, a real run, is LongPlaytest's), and an eleventh that
 * is FR8's (docs/queue/FR8.md), not FR2's:
 *
 *   1. THE SLOT. The twelfth key, Sectors.KEYS[11] (the brief's "position 12"),
 *      is "Freight", the registry has as many sectors as keys, and the twelfth
 *      is a Freight.
 *   2. TRUCKS. The world sells them and never buys them, one truck weighs 40 t
 *      gross less a load, and the Heavy Truck Plant alone makes them.
 *   3. EACH LEG ONCE. (FS7: the months short of trucks and the months with
 *      enough are caused, the fleet set to half the need at one month and to
 *      twice it at another, and read the month after each; the legs the plant's
 *      trade makes are still the play's.) In a played city with a mine selling ore at home to a
 *      pelletising plant that lands its coal and ships its pellets, every
 *      sector's "Haulage" line is its legs' tonnes at its own share in force and
 *      the quote, a tonne sold at home is its buyer's and nobody else's, a goods
 *      tonne has no truck leg, and Freight's revenue is the shippers' lines to
 *      the cent. And a reload bills the next month to the bit, with the same
 *      shares behind its need and the same fleet after it.
 *   4. THE SIDING. A railway carrying a share r of the imports takes
 *      RAIL_ROAD_RELIEF x r of their truck tonnes off the city leg; a share
 *      carried by sea alone relieves nothing (since FR6 a station beside a
 *      sea terminal is a port yard that does: HomeRailCheck 4). (FS7: the
 *      share is caused, 0 < r < 1: the spurs are floor(bulk offered / P) - 1,
 *      P a spur's sidings, so their sidings stand short of the bulk and are
 *      at least one; the sea city's "goes by sea, not rail" is still the play's.)
 *   5. VANS FOR GOODS. A works whose tonnes are all bulk keeps no vans; the
 *      vans of a sector with goods are its goods' tonnes over TONNES_PER_VAN.
 *   6. THE FREIGHT FACTOR. A bulk sector runs at MIN_VAN_RATE + (1 - MIN_VAN_RATE)
 *      x the trucks' share, a literal 1 when the trucks suffice, and the
 *      fifth factor is the lesser of that and its vans'.
 *   7. THE FLEET. The need (the plant standing, at nameplate, struck at each
 *      haul), the bid, the wear (a tenth faster past the depots' room), the
 *      seeding once and never again, and the bill never past what the trucks
 *      could carry.
 *   8. THE PRICE. The quote walks REPRICE_SPEED toward the rule's target, over
 *      what the trucks COULD carry, at the scarcity the tightness sets.
 *   9. THE DEPOT. Ordered once the fleet passes the room by DEPOT_ORDER_MARGIN of
 *      a depot, not before; and the drivers follow the trucks: a depot keeping
 *      fewer trucks than its room offers fewer driver posts, and the city counts
 *      and pays the same number.
 *  10. THE WEIGHING. A works is weighed with its legs at the quote, the vans
 *      only for its goods, the railed part of an import relieved by the siding.
 *  11. THE DEAL (FR8). When the trucks cannot carry the whole need the fleet's
 *      room is dealt per sector, the newest demand last: a giant works landing
 *      in a town whose fleet is full shortens its own sector and no other's
 *      (the city's share is still the fleet over the need, which is where the
 *      one-share rule would have put every bulk sector); a fleet with room
 *      leaves every sector whole; the growth is served pro rata from the room
 *      left; a sector that asked nothing at the haul is dealt a whole 1, and
 *      its first works, standing after the haul, waits for the next deal; a
 *      fleet that cannot cover what the sectors were carried the month before
 *      cuts the largest standing demand and leaves the smaller whole; and each
 *      sector's share and standing demand are saved, to the bit.
 *
 * It tests the model through its public getters and constants and changes
 * nothing in it; where the code and the brief disagree it says FAIL and the
 * line says where. The sections run in the order 1, 2, 3 (with the reload), 5, 6, 7, 8, 4, 9, 10, 11, because 5 and 6 read section 3's city
 * (6 changes it with hauls run by hand) and every later section plays a city of its own.
 * Since FR8 each sector is billed at its OWN share (Haulage.getShare(Sector)), the sum scaled to what the trucks could carry, so the
 * prediction below (Pred) works each sector's share out and the comparison holds every sector to its own.
 */
public class HaulageCheck {

    static int fails = 0;

    static void quietly(Runnable r) {
        java.io.PrintStream real = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { r.run(); } finally { System.setOut(real); }
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-68s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.printf("%-68s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    /** Bitwise, not near. See TradeCostCheck for why this harness family compares this way. */
    static boolean same(double a, double b) {
        return Double.compare(a, b) == 0 || (Double.isNaN(a) && Double.isNaN(b));
    }

    static boolean near(double a, double b, double tol) {
        return Math.abs(a - b) <= tol * Math.max(1, Math.abs(b));
    }

    /** A truck's gross weight, FR2.md section 2 (an EU 40 t articulated truck): the model states its tare, 40 t less a load. */
    static final double GROSS_TONNES = 40;

    /** The relief a siding gives a railed tonne's city leg (InfrastructureManager). */
    static final double RELIEF = InfrastructureManager.RAIL_ROAD_RELIEF;

    static final double T = Haulage.TONNES_A_TRUCK_MONTH;

    /**
     * Freight's place in Sectors.KEYS: FR2.md calls it "position 12" and "KEYS[12]", counting from one - the twelfth sector, Rail's
     * old place, index 11 (retail is the first). Index 12 is Automotive, as it always was.
     */
    static final int SLOT = 11;

    /* ================================================================
       THE FIXTURES
       ================================================================ */

    /**
     * A city with a bulk chain at home and trade both ways: three iron mines,
     * and a pelletising plant that buys their ore (and lands the rest, which
     * the mines cannot make), lands its coal and ships its pellets. Houses,
     * shops, roads, power and water around them. Not yet played.
     *
     * THE SECTORS THAT WOULD CHANGE THE PREMISE ARE HELD: the planner would
     * build a depot or a rail line under the trucks, or shed the plant. An
     * assertion whose subject is decided by a planner is an assertion about the
     * planner. AND FREIGHT IS GIVEN CASH: a founded Freight has none and buys
     * its trucks out of what it earns, which with a fleet of fifty-odd at
     * D$215k each and a bill of a few hundred dollars a month is never; in a
     * played city the investor funds it with its first depot.
     */
    static Game base(GameFiles files) { return base(files, true); }

    /** ...with or without the plant: mines and no works are a city whose ore all goes abroad. */
    static Game base(GameFiles files, boolean plant) { return base(files, plant, false); }

    /**
     * ...and, with `literals`, playing on the goods' literals (Game.playOnLiterals(): the flag is the harness's and not the save's, so a city so
     * made is not one to reload). For a section whose premise is the plant's ore and coal landed and its pellets shipped, every month:
     * on the world file's band under Random, in the draws of 1900 (EP1), pellets netted 0.0010 to the 0.0008 or 0.0014 their inputs cost (the ore at
     * the price the mines sell it at, or at the sea's), so a works that orders nothing it loses on (THE ORDER, FL1) ran every other month and in the
     * others landed no ore at all; at the literals pellets net 0.0032 to a cost of 0.0028, month after month.
     */
    static Game base(GameFiles files, boolean plant, boolean literals) {
        Game g = new Game(files);
        quietly(() -> {
            g.newGame();
            if (literals) g.playOnLiterals();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getForeignAccounts().pinRate(1.0);
            g.getWorldEconomy().pin();
            g.getLandManager().setOwnedSqFt(400_000_000L);
            BuildingManager b = g.getBuildingManager();
            g.buildStack(b.getTemplateByName("House"), 900, true);
            g.buildStack(b.getTemplateByName("Convenience Store"), 20, true);
            g.buildStack(b.getTemplateByName("Small Grocery Store"), 6, true);
            g.buildStack(b.getTemplateByName("Paved Road"), 60, true);
            g.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            g.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            g.buildStack(b.getTemplateByName("Construction Depot"), 4, true);
            g.getLandManager().restoreSites(Resource.IRON, 3, 50_000_000);
            g.buildStack(b.getTemplate(Mining.IRON_MINE), 3, true);
            if (plant) g.buildStack(b.getTemplate(HeavyIndustry.PELLETISING_PLANT), 1, true);
            g.getBusinessInvestment().holdSector(Sectors.FREIGHT);
            g.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
            g.getBusinessInvestment().holdSector(Sectors.MINING);
            // FIXTURE: D$1B for Freight to buy its trucks with. A founded Freight earns almost nothing, and its fleet grows only
            // out of its own revenue and its lender's credit, so without it these sections would read a fleet that never grew
            // (FR2-notes, the financing finding; Pending).
            g.getSectors().freight().setCash(1_000_000);
            // PW5: the built plant's load needs real wires before the fixture starts its months.
            SubstationCheck.peakWires(g);
        });
        return g;
    }

    /** ...played for `months`, which is long enough for the trucks to be seeded (at the first haul, at the plant's nameplate need) and the books settled. */
    static Game played(GameFiles files, int months) { return played(files, months, true); }

    static Game played(GameFiles files, int months, boolean plant) { return played(files, months, plant, false); }

    static Game played(GameFiles files, int months, boolean plant, boolean literals) {
        Game g = base(files, plant, literals);
        quietly(() -> { for (int i = 0; i < months; i++) g.toggleNextMonth(); });
        return g;
    }

    static Game played(String label, int months) { return played(GameFiles.scratch(label), months); }

    /** Track or depots, handed to the city rather than waited for, on their ground (RailCheck.lay()). */
    static void lay(Game game, String name, int count) {
        BuildingsTemplate t = game.getBuildingManager().getTemplateByName(name);
        game.getBuildingManager().addStack(t, count, true);
        game.getLandManager().allocate(t.getLandSqFt() * count);
    }

    /**
     * The month about to be billed, worked out from the model's own getters before the haul runs. `own` is each sector's share in
     * force (Haulage.getShare(Sector)), `share` the city's, `fit` the one figure the sectors' carried are scaled by when with the power plants' (carried
     * whole, first) they pass what the trucks could carry (1 when they do not), and `lowest` the least any sector with legs is billed at (0 with no legs).
     */
    static final class Pred {
        final Map<Sector, Double> legs = new LinkedHashMap<>(), own = new LinkedHashMap<>();
        double tonnes, capacity, quote, share, fit = 1, lowest;
        /**
         * THE POWER PLANTS' FUEL (PFR1), a shipper beside the sectors with no Sector of its own: the shares the cargo moves at (the weights of its row's
         * legs, read again after a month, whose top draws the row anew), its legs as the row stands now, the share its key (Trade.CITY) was dealt, and the sectors' own
         * tonnes (`sectorTonnes`, `tonnes` less the plants'), which a save carries to the bit where the plants' row, drawn at the top of each month, does not cross it.
         */
        final double[] rail = new double[Good.values().length], sea = new double[Good.values().length];
        double home, quay, plants, plantsOwn, sectorTonnes;

        /** The share of its legs the sector is billed at: its own share in force, scaled to the trucks' capacity. */
        double f(Sector s) { return own.getOrDefault(s, 0.0) * fit; }

        double bill(Sector s) { return legs.getOrDefault(s, 0.0) * f(s) * quote; }
    }

    /**
     * What the next haul bills, from the rows the month just run left: each
     * sector's legs (Haulage.legTonnes at the railway's share of each good in
     * force), at the share its own industry was dealt (FR8) and, the sectors'
     * carried together never more than the trucks can carry, scaled down to
     * that, at the quote in force. The brief's rule, not the code's loop.
     */
    static Pred predict(Game game) {
        Freight fr = game.getSectors().freight();
        Haulage h = fr.haulage();
        Pred p = new Pred();
        for (Sector s : game.getSectors().all()) {
            if (s == fr) continue;
            double t = 0;
            for (Good g : Good.values()) t += Haulage.legTonnes(s, g, fr.railShareInForce(g), fr.seaShareInForce(g), fr.getHomeShare(), fr.getQuayShare());
            if (t > 0) {
                p.legs.put(s, t);
                p.tonnes += t;
            }
        }
        for (Good g : Good.values()) {
            p.rail[g.ordinal()] = fr.railShareInForce(g);
            p.sea[g.ordinal()] = fr.seaShareInForce(g);
        }
        p.home = fr.getHomeShare();
        p.quay = fr.getQuayShare();
        // ...and the power plants' fuel (PFR1): the utility's row is a shipper, its legs in the haul and its share dealt under Trade.CITY.
        p.plants = plantsLegs(game, p);
        // ...at a share of 1, whatever its key was dealt (REV-PFR1 P3: the firm row; before its first deal "city" reads the newest share).
        p.plantsOwn = 1;
        p.sectorTonnes = p.tonnes;
        p.tonnes += p.plants;
        p.capacity = h.trucks() * T;
        p.quote = h.getQuote();
        p.share = h.getShare();
        // ...THE PLANTS ARE CARRIED WHOLE, FIRST (PFR1; REV-PFR1 item 2): the sectors' carried is scaled to the room the plants' leaves.
        double plantsCarried = p.plants * p.plantsOwn, carried = 0;
        for (Map.Entry<Sector, Double> e : p.legs.entrySet()) {
            double own = h.getShare(e.getKey());
            p.own.put(e.getKey(), own);
            carried += e.getValue() * own;
        }
        if (plantsCarried + carried > p.capacity) p.fit = carried > 0 ? Math.max(0, Math.min(1, (p.capacity - plantsCarried) / carried)) : 1;
        p.lowest = p.legs.isEmpty() && !(p.plants > 0) ? 0 : 1;
        for (Sector s : p.legs.keySet()) p.lowest = Math.min(p.lowest, p.f(s));
        if (p.plants > 0) p.lowest = Math.min(p.lowest, p.plantsOwn * plantsFit(p.plants, p.capacity));
        return p;
    }

    /**
     * The part of the power plants' legs the trucks carry (REV-PFR1 P2): all of them when the trucks reach, else what the trucks could
     * carry over the legs; the rest is hired outside the city (Haulage.OUTSIDE_AS) and no sector is carried at all.
     */
    static double plantsFit(double plantsLegs, double capacity) {
        return plantsLegs > capacity ? Math.max(0, capacity / plantsLegs) : 1;
    }

    /** The utility's fuel row (PFR1): the power plants as a shipper, whose legs the haul bills beside the sectors' and whose key in the deal is Trade.CITY. */
    static UtilitiesHandler.FuelRow plants(Game game) { return game.getServicesManager().getUtilitiesHandler().fuelRow(); }

    /** What the haul billed the power plants' fuel under one name (PFR1): "Haulage", "Rail freight" or "Port handling", city money, the month's. */
    static double plantsLine(Game game, String what) {
        return game.getServicesManager().getUtilitiesHandler().getFuelFreightBy().getOrDefault(what, 0.0);
    }

    /** The legs of the plants' fuel row as it stands, good by good, at the shares a prediction read (PFR1): what the haul bills them, once the month has drawn the row. */
    static double plantsLegs(Game game, Pred p) {
        double t = 0;
        for (Good g : Good.values()) t += Haulage.legTonnes(plants(game), g, p.rail[g.ordinal()], p.sea[g.ordinal()], p.home, p.quay);
        return t;
    }

    static double line(Sector s) { return s.otherInputParts().getOrDefault(Haulage.BILLED_AS, 0.0); }

    /** Where the last compare() found its worst miss: the sector, what it was billed, what the brief says. */
    static String worstWhere = "";

    /** What the builders' repair imports added to their line over the rows the prediction saw (positive), over every compare() so far. */
    static double topOfMonth = 0;

    /**
     * Every sector's "Haulage" line against the prediction. The brief's rule (FR8) is that each sector pays its legs x ITS OWN share x
     * the quote, the shares in force and the sectors' carried together never more than the trucks could carry, when every one is
     * scaled by the same figure. So the part of its own share every sector with legs was billed at must be the same figure (the worst
     * relative spread is the miss returned), and it must be a whole 1 (nothing capped) or less than it with the trucks' whole capacity
     * billed (the cap). The prediction's rows are all the harness can see between two months, and the builders' repair imports at the
     * top of the month are not among them (see below), so the figure it predicts is the most it can have been.
     * Returns {worst miss, sectors billed, the part of its own share each was billed at}.
     */
    static double[] compare(Game game, Pred p) {
        Freight fr = game.getSectors().freight();
        double worst = 0, billed = 0, fit = Double.NaN, lines = 0;
        for (Sector s : game.getSectors().all()) {
            if (s == fr) continue;
            double got = line(s), legs = p.legs.getOrDefault(s, 0.0), own = p.own.getOrDefault(s, 0.0);
            lines += got;
            if (got > 0) billed++;
            // THE BUILDERS BUY THEIR REPAIR MATERIALS AT THE TOP OF THE MONTH (Game.chargeBuildingMaintenance(), just before chargeFreight()):
            // those imports are in no row between two months, so a prediction cannot see them, and the haul bills them in the month they
            // were bought. Construction's line is therefore not predicted: it counts in the total the cap is held to.
            if (Sectors.CONSTRUCTION.equals(s.key())) {
                topOfMonth += Math.max(0, got - p.bill(s));
                continue;
            }
            if (legs > 0 && p.quote > 0 && own > 0) {
                double f = got / (legs * p.quote * own);
                if (Double.isNaN(fit)) fit = f;
                double miss = Math.abs(f - fit) / Math.max(1, Math.abs(fit));
                if (miss > worst) worstWhere = String.format("%s billed at %.9f of its share %.9f against %.9f (%.6f for %,.0f t of legs at %.8f)", s.key(), f, own, fit, got, legs, p.quote);
                worst = Math.max(worst, miss);
            } else if (got > 1e-12) {
                worstWhere = String.format("%s billed %.6f with no legs, or no share, in its rows", s.key(), got);
                worst = Math.max(worst, got);
            }
        }
        // ...AND THE POWER PLANTS' FUEL (PFR1), a shipper too: its legs are the utility's row after the month (the month's top draws it, just before
        // the haul), at the shares the prediction read; its share the one its key was dealt; its line the utility's. Billed WHOLE, at a 1 of its
        // share whatever part the sectors are (REV-PFR1 item 2: carried first), and its line is in the sum the cap is held to; past the trucks, the
        // trucks' capacity of them and the rest on the outside carriers' line (REV-PFR1 P2), at the same quote.
        double plantsGot = plantsLine(game, Haulage.BILLED_AS), plantsLegs = plantsLegs(game, p), plantsOut = plantsLine(game, Haulage.OUTSIDE_AS);
        lines += plantsGot;
        if (plantsGot > 0) billed++;
        if (plantsLegs > 0 && p.quote > 0 && p.plantsOwn > 0) {
            double whole = plantsFit(plantsLegs, p.capacity);
            double f = plantsGot / (plantsLegs * p.quote * p.plantsOwn), out = plantsOut / (plantsLegs * p.quote);
            double miss = Math.max(Math.abs(f - whole), Math.abs(out - (1 - whole)));
            if (miss > worst) worstWhere = String.format("the plants billed at %.9f of their share %.9f against %.9f, outside %.9f against %.9f (%.6f for %,.0f t of legs at %.8f)",
                    f, p.plantsOwn, whole, out, 1 - whole, plantsGot, plantsLegs, p.quote);
            worst = Math.max(worst, miss);
        } else if (plantsGot > 1e-12) {
            worstWhere = String.format("the plants billed %.6f with no legs, or no share, in their row", plantsGot);
            worst = Math.max(worst, plantsGot);
        }
        if (!Double.isNaN(fit)) {
            boolean uncapped = near(fit, 1, 1e-9);
            boolean capped = fit < 1 && near(lines, p.capacity * p.quote, 1e-9);
            boolean within = fit <= p.fit * (1 + 1e-9) + 1e-12;
            if (!(uncapped || capped) || !within) {
                worstWhere = String.format("billed at %.9f of each sector's share; the cap %.9f; %,.4fk billed against capacity x quote %,.4fk",
                        fit, p.fit, lines, p.capacity * p.quote);
                worst = Math.max(worst, 1);
            }
        }
        return new double[] { worst, billed, fit };
    }

    /**
     * What differs between two cities' deals (FR8), to the bit: each sector's share and standing demand, the newest share, the
     * standing share. Empty when nothing does. `back` is the other city's sectors by key.
     */
    static String dealtUnlike(Game live, Game back) {
        Haulage hl = live.getSectors().freight().haulage(), hb = back.getSectors().freight().haulage();
        StringBuilder d = new StringBuilder();
        for (Sector s : live.getSectors().all()) {
            Sector t = back.getSectors().byKey(s.key());
            if (!same(hl.getShare(s), hb.getShare(t))) d.append(String.format("%s share %.9f v %.9f; ", s.key(), hl.getShare(s), hb.getShare(t)));
            if (!same(hl.getStanding(s.key()), hb.getStanding(s.key()))) d.append(String.format("%s standing %,.3f v %,.3f; ", s.key(), hl.getStanding(s.key()), hb.getStanding(s.key())));
        }
        if (!same(hl.getNewestShare(), hb.getNewestShare())) d.append(String.format("newest %.9f v %.9f; ", hl.getNewestShare(), hb.getNewestShare()));
        if (!same(hl.getStandingShare(), hb.getStandingShare())) d.append(String.format("standing share %.9f v %.9f; ", hl.getStandingShare(), hb.getStandingShare()));
        if (!hl.sectorShares().equals(hb.sectorShares())) d.append("the shares dealt are not the same map; ");
        return d.toString();
    }

    static double sum(Game game) {
        double t = 0;
        for (Sector s : game.getSectors().all()) if (!(s instanceof Freight)) t += line(s);
        // ...and the power plants' (PFR1): the utility is billed its fuel's legs in the same haul, a shipper with no sector.
        return t + plantsLine(game, Haulage.BILLED_AS);
    }

    /** The GOODS tonnes a sector's standing plant moves, in and out, worked out from its capacities (no captive good in these cities). */
    static double goodsTonnes(Sector s) {
        double t = 0;
        for (Good g : s.goodsMade()) if (g.traffic() == Traffic.GOODS) t += s.getCapacity(g) * g.tonnesPerUnit();
        for (Good g : s.goodsUsed()) {
            if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.GOODS) continue;
            t += s.getInputAtCapacity(g) * g.tonnesPerUnit();
        }
        return t;
    }

    /** The BULK tonnes a sector's plant moves at nameplate. */
    static double bulkTonnes(Sector s) {
        double t = 0;
        for (Good g : s.goodsMade()) if (g.traffic() == Traffic.BULK) t += s.getCapacity(g) * g.tonnesPerUnit();
        for (Good g : s.goodsUsed()) {
            if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.BULK) continue;
            t += s.getInputAtCapacity(g) * g.tonnesPerUnit();
        }
        return t;
    }

    /** One haul, run by hand: the month's rows billed at the state in force, as Game.chargeFreight() runs it. */
    static void haul(Game game) { game.getSectors().freight().haul(game.getSectors(), game.getPorts()); }

    /**
     * Haulage's need and share put where a fixture wants them, through its own save and restore (the share is struck at a haul, so a
     * fixture cannot reach it by moving the pantry). Since FR8 EVERY sector is dealt the share it is given - the city's, the newest
     * demand's and each sector's own - so a fixture that sets one share still sets it for every sector.
     */
    static void setState(Haulage h, double need, double share) {
        Map<String, Double> ex = new HashMap<>();
        h.save(ex);
        ex.put("haul.need", need);
        ex.put("haul.share", share);
        ex.put("haul.newestShare", share);
        for (String key : new ArrayList<>(ex.keySet())) if (key.startsWith("haul.share.")) ex.put(key, share);
        h.restore(ex);
    }

    /** Trucks a fixture hands over (setPantry) were bought by nobody: Haulage's fleet account (★10) kept at nought for them, or their wear comes back to the shippers as a refund. */
    static void offTheBooks(Haulage h) {
        Map<String, Double> ex = new HashMap<>();
        h.save(ex);
        ex.put("haul.fleetOwed", 0.0);
        h.restore(ex);
    }

    /**
     * A good's shares of the city's trade, from the sectors' own month and the power plants' fuel row (PFR1): the units shipped abroad over those and the units bought at
     * home, and the units landed over those and the units bought at home - or, with nothing traded, 1 for a good the world buys (sells)
     * and 0 for one it does not. {import share, export share}. Haulage strikes them at each haul from these rows (FR2 review), so they
     * are the ones in force right after a haul run by hand, and the ones the next haul will strike between two months.
     */
    static double[] tradeShares(Game game, Good g) {
        double ex = 0, im = 0, home = 0;
        for (Sector s : game.getSectors().all()) {
            ex += Math.max(0, s.unitsExported(g));
            im += Math.max(0, s.unitsImported(g));
            home += Math.max(0, s.unitsBoughtLocal(g));
        }
        // ...and the power plants' fuel (PFR1), a shipper whose row Haulage tallies after the sectors': the coal a mine sells them is bought at home, no longer counted as shipped.
        ex += Math.max(0, plants(game).unitsExported(g));
        im += Math.max(0, plants(game).unitsImported(g));
        home += Math.max(0, plants(game).unitsBoughtLocal(g));
        double exp = ex + home > 0 ? Math.max(0, Math.min(1, ex / (ex + home))) : g.exportable() ? 1 : 0;
        double imp = im + home > 0 ? Math.max(0, Math.min(1, im / (im + home))) : g.importable() ? 1 : 0;
        return new double[] { imp, exp };
    }

    /**
     * The city-leg tonnes the plant standing asks for at nameplate, from the brief's weights (the FR2 review): every sector's but
     * Freight's BULK inputs at capacity x tpu x (1 - RELIEF x rail x import share), plus its BULK outputs at capacity x tpu x export
     * share x (1 - RELIEF x rail). The cities here make and use no captive good, so nothing is taken off for one. The power plants' fuel is in it too (PFR1; plantsNeed()).
     */
    static double nameplate(Game game, boolean railed) {
        Freight fr = game.getSectors().freight();
        double t = 0;
        for (Sector s : game.getSectors().all()) {
            if (s == fr) continue;
            for (Good g : s.goodsUsed()) {
                if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.BULK) continue;
                t += s.getInputAtCapacity(g) * g.tonnesPerUnit() * (1 - RELIEF * (railed ? fr.railShareInForce(g) : 0) * tradeShares(game, g)[0]);
            }
            for (Good g : s.goodsMade()) {
                if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.BULK) continue;
                t += s.getCapacity(g) * g.tonnesPerUnit() * tradeShares(game, g)[1] * (1 - RELIEF * (railed ? fr.railShareInForce(g) : 0));
            }
        }
        return t + plantsNeed(game, railed);
    }

    /**
     * ...AND THE POWER PLANTS' FUEL (PFR1), a shipper with no works, in the need beside the sectors': NOT at nameplate (a plant's dispatch reads no
     * truck, and a peaker's nameplate would buy trucks for fuel it never burns) but the fuel the struck book burned in the month last struck, each
     * BULK good received at the same weight as a works' input: tonnes a unit x (1 - RELIEF x rail x import share).
     */
    static double plantsNeed(Game game, boolean railed) {
        Freight fr = game.getSectors().freight();
        double t = 0;
        for (Good g : Good.values()) {
            if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.BULK) continue;
            t += game.getServicesManager().getUtilitiesHandler().getFuelBurned(g) * g.tonnesPerUnit()
                    * (1 - RELIEF * (railed ? fr.railShareInForce(g) : 0) * tradeShares(game, g)[0]);
        }
        return t;
    }

    /** The trucks set to `fleet` and a haul run by hand: the share is struck then, over the fleet held at its start (Haulage.getShare()). */
    static void strike(Game game, double fleet) {
        game.getSectors().freight().setPantry(Good.TRUCKS, fleet);
        haul(game);
    }

    public static void main(String[] args) {

        slot();
        trucks();

        /* ================================================================
           3. EACH LEG ONCE - and A RELOAD, on the same city
           ================================================================ */

        System.out.println("\n--- 3. each leg once: the city leg is billed to the buyer and the exporter, at its own share in force and the quote ---");

        GameFiles filesA = GameFiles.scratch("haulagecheck-a");
        Game a = base(filesA);
        Freight fr = a.getSectors().freight();
        Haulage h = fr.haulage();
        Sector plant = a.getSectors().heavyIndustry(), mine = a.getSectors().mining();
        // The ramp first: until the trucks are seeded and bought there is nothing billed.
        int guard = 0;
        while (!(h.getBill() > 0) && guard++ < 12) quietly(a::toggleNextMonth);
        assertTrue("fixture: the first bill has been raised, so Haulage has a fleet, a quote and legs to bill",
                h.getBill() > 0 && h.isQuoteKnown() && h.trucks() > 0 && h.getNeed() > 0);

        int months = 0, short_ = 0, enough = 0, capped = 0, sectorsBilled = 0;
        double worst = 0;
        boolean everyMonth = true, sumsToTheCent = true, goodsFree = true;
        // ...the power plants' "Haulage" lines over the months (PFR1): a shipper beside the sectors, so the part of the bill the sectors' lines do not hold.
        double plantsBilled = 0;
        long goodsCrossed = 0;
        double homeTonnes = 0, coalTonnes = 0, pelletTonnes = 0, oreImpTonnes = 0, fBefore = 0, quoteBefore = 0, soldLocalTonnes = 0;
        double mineBill = Double.NaN, mineExports = Double.NaN, plantWant = 0, plantGot = 0;
        StringBuilder misses = new StringBuilder();
        final int SHORT_AT = 2, ENOUGH_AT = 10;
        Pred pShort = null, pEnough = null;
        for (int m = 0; m < 16; m++) {
            // THE SHORTAGE IS CAUSED: the fleet is seeded at the plant's nameplate need, so left alone the trucks suffice every
            // month. Month 2 is run with half of them (Freight buys them back at an eighth of the need a month, so a few
            // months are short and the rest are not): both sides of the share are billed.
            if (m == SHORT_AT) fr.setPantry(Good.TRUCKS, h.getNeed() / T * .5);
            // FS7: the months short of trucks and the months with enough were counted off the run (the half fleet bought back over the months after the
            // second, the rest found "enough"). Both are caused now, the way sections 7 to 9 cause a fleet: the fleet set to twice the need at a month of its own,
            // so the share struck at that month's haul is a whole 1 for every sector, and each side is read at the month after the one that caused it (a share is
            // struck at a haul and billed from the next one).
            if (m == ENOUGH_AT) fr.setPantry(Good.TRUCKS, h.getNeed() / T * 2);
            Pred p = predict(a);
            if (m == SHORT_AT + 1) pShort = p;
            if (m == ENOUGH_AT + 1) pEnough = p;
            // A GOODS tonne has no truck leg, whatever crossed: counted, so the premise that goods crossed is caused and not assumed.
            for (Sector s : a.getSectors().all()) {
                for (Good g : Good.values()) {
                    if (g.traffic() != Traffic.GOODS) continue;
                    if (s.unitsImported(g) + s.unitsExported(g) + s.unitsBoughtLocal(g) > 0) {
                        goodsCrossed++;
                        goodsFree &= same(Haulage.legTonnes(s, g, 0), 0) && same(Haulage.legTonnes(s, g, 1), 0);
                    }
                }
            }
            if (m == 15) {
                double r = fr.railShareInForce(Good.IRON);
                homeTonnes = Good.IRON.tonnesPerUnit() * plant.unitsBoughtLocal(Good.IRON);
                oreImpTonnes = Good.IRON.tonnesPerUnit() * plant.unitsImported(Good.IRON) * (1 - RELIEF * r);
                coalTonnes = Good.THERMAL_COAL.tonnesPerUnit() * (plant.unitsBoughtLocal(Good.THERMAL_COAL)
                        + (plant.unitsImported(Good.THERMAL_COAL) + plant.unitsExported(Good.THERMAL_COAL)) * (1 - RELIEF * fr.railShareInForce(Good.THERMAL_COAL)));
                pelletTonnes = Good.PELLETS.tonnesPerUnit() * (plant.unitsBoughtLocal(Good.PELLETS)
                        + (plant.unitsImported(Good.PELLETS) + plant.unitsExported(Good.PELLETS)) * (1 - RELIEF * fr.railShareInForce(Good.PELLETS)));
                fBefore = p.f(plant);
                quoteBefore = p.quote;
                plantWant = (homeTonnes + oreImpTonnes + coalTonnes + pelletTonnes) * p.f(plant) * p.quote;
                Sector.Output ore = mine.outputRow(Good.IRON);
                soldLocalTonnes = ore == null ? 0 : Good.IRON.tonnesPerUnit() * ore.soldLocal;
                mineExports = mine.unitsExported(Good.IRON);
            }
            quietly(a::toggleNextMonth);
            months++;
            // FS7: compare()'s miss is a ratio of two billed fractions (each a share of its legs, about one), so its 1e-9 is a relative tolerance already.
            double[] c = compare(a, p);
            if (c[0] > 1e-9 && misses.length() < 600) misses.append("month " + m + ": " + worstWhere + "; ");
            worst = Math.max(worst, c[0]);
            sectorsBilled += (int) c[1];
            everyMonth &= c[0] <= 1e-9;
            if (p.lowest < 1) short_++; else enough++;
            if (p.fit < 1) capped++;
            sumsToTheCent &= near(sum(a), h.getBill(), 1e-9)
                    && near(h.getBill(), fr.otherRevenueParts().getOrDefault("Haulage billed", 0.0), 1e-9);
            plantsBilled += plantsLine(a, Haulage.BILLED_AS);
            if (m == 15) {
                plantGot = line(plant);
                mineBill = line(mine);
            }
        }
        report("every sector's \"Haulage\" line is its legs x its own share in force x the quote, every month",
                everyMonth && sectorsBilled > 0,
                String.format("%d months, %d sector-bills compared, worst miss %.2e; the builders' repair imports added %,.4fk at the top of the months %s",
                        months, sectorsBilled, worst, topOfMonth, misses));
        report("...and the months cover the trucks short and the trucks enough, so neither side is vacuous",
                pShort != null && pEnough != null && pShort.lowest < 1 && same(pEnough.lowest, 1) && pEnough.fit == 1,
                String.format("the month after the half fleet: the least share billed %.4f; the month after twice the need: %.4f; %d months short of trucks, %d enough, %d with the cap binding",
                        pShort == null ? Double.NaN : pShort.lowest, pEnough == null ? Double.NaN : pEnough.lowest, short_, enough, capped));
        report("the plant pays the ore it bought at home, the ore and coal it landed and the pellets it shipped, each a leg",
                homeTonnes > 0 && oreImpTonnes > 0 && coalTonnes > 0 && pelletTonnes > 0 && near(plantGot, plantWant, 1e-9),
                String.format("%,.0f t ore at home + %,.0f t ore landed + %,.0f t coal + %,.0f t pellets, x%.4f x D$%.5fk = %,.4fk against %,.4fk billed",
                        homeTonnes, oreImpTonnes, coalTonnes, pelletTonnes, fBefore, quoteBefore, plantWant, plantGot));
        report("the mine that sold its ore at home, and shipped none, was billed nothing for it",
                soldLocalTonnes > 0 && same(mineExports, 0) && same(mineBill, 0) && near(soldLocalTonnes, homeTonnes, 1e-9),
                String.format("sold %,.0f t at home (the plant bought %,.0f t), exported %.0f, billed %s", soldLocalTonnes, homeTonnes, mineExports, mineBill));
        report("...and a goods tonne that crossed, or was bought at home, has no truck leg, whatever the railway carries",
                goodsCrossed > 0 && goodsFree, goodsCrossed + " sector-goods rows crossed");
        report("Freight's \"Haulage billed\" is the shippers' lines to the cent, and the bill is in its other revenue",
                sumsToTheCent && h.getBill() > 0 && near(fr.statement().otherRevenue, h.getBill() + fr.otherRevenueParts().getOrDefault("Rail freight billed", 0.0), 1e-9),
                String.format("billed %,.6fk, shippers' lines %,.6fk, %s", h.getBill(), sum(a), fr.otherRevenueParts()));
        report("...and the power plants' fuel is among those shippers (PFR1): the utility was billed a \"Haulage\" line in the months compared",
                plantsBilled > 0, String.format("%,.6fk over %d months, the last month's %,.6fk of %,.6fk", plantsBilled, months, plantsLine(a, Haulage.BILLED_AS), h.getBill()));
        report("...and the bill is what the trucks carried: the carried share of the legs, within the trucks' capacity",
                h.getTonnes() > 0 && h.getCarried() > 0 && h.getCarried() <= h.getCapacityInForce() * (1 + 1e-12)
                        && h.getCarried() <= h.getTonnes() * (1 + 1e-12),
                String.format("%,.0f t of legs, %,.0f carried, %,.0f t capacity", h.getTonnes(), h.getCarried(), h.getCapacityInForce()));

        /* ---------------- the reload ---------------- */

        System.out.println("\n--- ...and a reload bills the next month as the live city does, to the bit ---");

        quietly(() -> a.saveGame(10));
        Game back = new Game(filesA);
        quietly(() -> back.loadGameSave(10));
        // The live city's exchange rate and the world's price level are pinned by the fixture (base()), and a pin is the harness's, not the save's:
        // the loaded city is pinned the same, or its markets would drift from the live city's and the two would price a month differently.
        back.getForeignAccounts().pinRate(1.0);
        back.getWorldEconomy().pin();
        Haulage hBack = back.getSectors().freight().haulage();
        Pred pLive = predict(a), pBack = predict(back);
        boolean legsBack = pLive.legs.size() == pBack.legs.size() && pLive.legs.size() > 0;
        for (Sector s : a.getSectors().all()) {
            legsBack &= same(pLive.legs.getOrDefault(s, 0.0), pBack.legs.getOrDefault(back.getSectors().byKey(s.key()), 0.0));
        }
        // THE PLANTS' ROW DOES NOT CROSS A SAVE (PFR1; Game.buyPowerFuel()): the fuel is drawn at the top of each month in the breath of the haul that bills it, so the
        // legs the sectors' rows hold are the live city's to the bit (their tonnes, sectorTonnes), the plants' row of the loaded city is empty until the month's top
        // draws it, and what of them is saved is the need (Haulage.plantsNeed(), the same figure in getNeed()) and the share dealt under Trade.CITY.
        report("the loaded city carries the month's units bought at home, landed and shipped: its legs are the live city's",
                legsBack && same(pLive.sectorTonnes, pBack.sectorTonnes) && same(pLive.quote, pBack.quote) && same(pLive.share, pBack.share)
                        && same(h.trucks(), hBack.trucks()) && same(h.getNeed(), hBack.getNeed()),
                String.format("%,.0f t of legs, quote %.6f, share %.6f, %,.2f trucks", pLive.sectorTonnes, pLive.quote, pLive.share, hBack.trucks()));
        report("...and the power plants' part (PFR1): the live city's row holds legs, the loaded city's is empty, and the need and the share dealt the plants are saved",
                pLive.plants > 0 && pBack.plants == 0 && h.plantsNeed() > 0 && same(h.plantsNeed(), hBack.plantsNeed())
                        && same(h.shareOf(Trade.CITY), hBack.shareOf(Trade.CITY)) && same(h.getStanding(Trade.CITY), hBack.getStanding(Trade.CITY)),
                String.format("legs %,.3f t live and %,.3f t loaded, need %,.3f t and %,.3f t", pLive.plants, pBack.plants, h.plantsNeed(), hBack.plantsNeed()));
        // ...and the freight the plants paid at the last haul is saved with the fuel bill (PowerState.fuelFreight, fuelFreightBy; REV-PFR1 item 3).
        UtilitiesHandler uLive = a.getServicesManager().getUtilitiesHandler(), uBack = back.getServicesManager().getUtilitiesHandler();
        report("...and the freight the power plants paid at the last haul, in all and line by line, is the live city's (PFR1)",
                uLive.getFuelFreight() > 0 && same(uLive.getFuelFreight(), uBack.getFuelFreight()) && uLive.getFuelFreightBy().equals(uBack.getFuelFreightBy()),
                String.format("%.9fk live, %.9fk loaded; %s v %s", uLive.getFuelFreight(), uBack.getFuelFreight(), uLive.getFuelFreightBy(), uBack.getFuelFreightBy()));
        // WHAT THE NEED AND THE LEG PRICE ARE WEIGHED WITH: the shares of each good the city imported and exported, struck at the
        // last haul from the sectors' month and saved with Haulage; read through the leg price they weight.
        StringBuilder shares = new StringBuilder();
        boolean sharesBack = true;
        Haulage.LegPrice priceLive = h.legPrice(), priceBack = hBack.legPrice();
        for (Good g : new Good[] { Good.IRON, Good.THERMAL_COAL, Good.PELLETS }) {
            sharesBack &= same(priceLive.in(g), priceBack.in(g)) && same(priceLive.out(g), priceBack.out(g));
            shares.append(String.format("%s in %.8f v %.8f out %.8f v %.8f; ", g.name(), priceLive.in(g), priceBack.in(g), priceLive.out(g), priceBack.out(g)));
        }
        report("the loaded city has the live city's leg price, which the shares the city struck at its last haul weigh",
                sharesBack, shares.toString());
        double needBefore = h.nameplateNeed(a.getSectors()), needBack = hBack.nameplateNeed(back.getSectors());
        report("...so the plant standing asks the same city leg of both before the first haul after the load",
                needBefore > 0 && same(needBefore, needBack) && same(nameplate(a, true), nameplate(back, true)),
                String.format("%,.0f t live against %,.0f t loaded", needBefore, needBack));
        // THE DEAL (FR8) is saved with the rest: each sector's share and standing demand, the newest and the standing share.
        String dealtLoaded = dealtUnlike(a, back);
        report("...and it has dealt its sectors what the live city has, to the bit: each one's share and standing demand, the newest and the standing share",
                dealtLoaded.isEmpty() && !h.sectorShares().isEmpty() && h.sectorShares().size() == hBack.sectorShares().size(),
                dealtLoaded.isEmpty() ? String.format("%d sectors dealt, newest %.6f, standing %.6f", h.sectorShares().size(), h.getNewestShare(), h.getStandingShare()) : dealtLoaded);
        quietly(() -> { a.toggleNextMonth(); back.toggleNextMonth(); });
        boolean linesSame = true;
        StringBuilder diff = new StringBuilder();
        for (Sector s : a.getSectors().all()) {
            double live = line(s), loaded = line(back.getSectors().byKey(s.key()));
            if (!same(live, loaded)) {
                linesSame = false;
                diff.append(String.format("%s %s v %s; ", s.key(), live, loaded));
            }
        }
        report("the next haul bills every sector the same \"Haulage\" line as the live city's, to the bit",
                linesSame && h.getBill() > 0 && same(h.getBill(), hBack.getBill()),
                diff.length() > 0 ? diff.toString() : String.format("%,.6fk billed by both", h.getBill()));
        // THE PLANTS TOO (REV-PFR1 item 3): the month's top draws the fuel the plants burned into both cities' rows, and the haul bills it at the saved share.
        report("...and bills the power plants the same freight as the live city's, to the bit, in all and line by line, for fuel the trucks carried (PFR1)",
                plantsLine(a, Haulage.BILLED_AS) > 0 && uLive.getFuelFreight() > 0 && same(uLive.getFuelFreight(), uBack.getFuelFreight())
                        && uLive.getFuelFreightBy().equals(uBack.getFuelFreightBy()) && same(plantsLine(a, Haulage.BILLED_AS), plantsLine(back, Haulage.BILLED_AS)),
                String.format("%.9fk live, %.9fk loaded; %s v %s", uLive.getFuelFreight(), uBack.getFuelFreight(), uLive.getFuelFreightBy(), uBack.getFuelFreightBy()));
        StringBuilder unlike = new StringBuilder();
        if (!same(h.getQuote(), hBack.getQuote())) unlike.append(String.format("quote %.8f v %.8f; ", h.getQuote(), hBack.getQuote()));
        if (!same(h.getTonnes(), hBack.getTonnes())) unlike.append(String.format("tonnes %,.1f v %,.1f; ", h.getTonnes(), hBack.getTonnes()));
        if (!same(h.getCarried(), hBack.getCarried())) unlike.append(String.format("carried %,.1f v %,.1f; ", h.getCarried(), hBack.getCarried()));
        if (!same(h.getCapacityInForce(), hBack.getCapacityInForce())) unlike.append(String.format("capacity %,.1f v %,.1f; ", h.getCapacityInForce(), hBack.getCapacityInForce()));
        if (!same(h.getAllowed(), hBack.getAllowed())) unlike.append(String.format("allowed %.6f v %.6f; ", h.getAllowed(), hBack.getAllowed()));
        if (!same(h.getNeed(), hBack.getNeed())) unlike.append(String.format("need %,.1f v %,.1f; ", h.getNeed(), hBack.getNeed()));
        if (!same(h.getShare(), hBack.getShare())) unlike.append(String.format("share %.8f v %.8f; ", h.getShare(), hBack.getShare()));
        if (!same(h.trucks(), hBack.trucks())) unlike.append(String.format("trucks %.6f v %.6f; ", h.trucks(), hBack.trucks()));
        unlike.append(dealtUnlike(a, back));
        if (unlike.length() > 0) {
            unlike.append(String.format("[diesel %.8f v %.8f, worn %.8f v %.8f, truck price %.6f v %.6f, diesel price %.8f v %.8f]", h.getDiesel(), hBack.getDiesel(),
                    h.getWorn(), hBack.getWorn(), a.getMarkets().get(Good.TRUCKS).landedPrice(), back.getMarkets().get(Good.TRUCKS).landedPrice(),
                    a.getMarkets().get(Good.DIESEL).landedPrice(), back.getMarkets().get(Good.DIESEL).landedPrice()));
        }
        report("...and prices, carries and fleets alike: quote, tonnes, carried, capacity, allowed, need, share, trucks, and each sector's deal",
                unlike.length() == 0, unlike.length() == 0 ? String.format("quote %.8f, %.6f trucks, need %,.0f t", h.getQuote(), h.trucks(), h.getNeed()) : unlike.toString());

        vans(a);
        factor(a);
        fleetAndPrice();
        siding();
        depot();
        weighing();
        deal();

        System.out.println();
        if (fails == 0) {
            System.out.println("Haulage works: each leg is billed once, at its own share in force and the quote; the siding"
                    + " relieves and the sea does not; the vans carry goods; the fleet, the price and the depot follow the brief;"
                    + " and the fleet's room is dealt per sector, the newest demand last.");
        } else {
            System.out.println(fails + " FAILED");
        }
        System.exit(fails);
    }

    /* ================================================================
       1. THE SLOT
       ================================================================ */

    static void slot() {
        System.out.println("--- 1. the slot: Freight is key 12, and the registry is the keys ---");
        Game g = new Game(GameFiles.scratch("haulagecheck-slot"));
        quietly(g::newGame);
        Sectors all = g.getSectors();
        report("the twelfth key (position 12, index " + SLOT + ") is \"Freight\", and Sectors.FREIGHT says the same",
                Sectors.KEYS.length > SLOT && "Freight".equals(Sectors.KEYS[SLOT]) && "Freight".equals(Sectors.FREIGHT),
                "KEYS[" + SLOT + "] = " + (Sectors.KEYS.length > SLOT ? Sectors.KEYS[SLOT] : "none"));
        boolean noRail = true, unique = true;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String k : Sectors.KEYS) {
            noRail &= !"Rail".equals(k);
            unique &= seen.add(k);
        }
        report("...no key is called \"Rail\" any more, and none is twice in the list",
                noRail && unique, Sectors.KEYS.length + " keys");
        boolean inStep = all.size() == Sectors.KEYS.length;
        for (int i = 0; i < Sectors.KEYS.length && i < all.size(); i++) inStep &= all.get(i).key().equals(Sectors.KEYS[i]);
        report("the registry has as many sectors as there are keys, each in its key's place",
                inStep, all.size() + " sectors against " + Sectors.KEYS.length + " keys");
        report("the twelfth sector is the Freight, found by index, by key and by accessor",
                all.get(SLOT) instanceof Freight && all.get(SLOT) == all.freight() && all.byKey("Freight") == all.freight()
                        && all.indexOf("Freight") == SLOT,
                all.get(SLOT).getClass().getSimpleName());
        report("...a Freight with a Haulage division of its own, and no fleet in a city that has not yet moved a tonne",
                all.freight().haulage() != null && same(all.freight().haulage().trucks(), 0),
                String.format("%.0f trucks", all.freight().haulage().trucks()));
    }

    /* ================================================================
       2. TRUCKS
       ================================================================ */

    static void trucks() {
        System.out.println("\n--- 2. TRUCKS: the world sells them and never buys, 15 t of tare, one plant makes them ---");
        report("the world sells a truck at a price: it is importable, at a finite world import price",
                Good.TRUCKS.importable() && Double.isFinite(Good.TRUCKS.worldImportPrice()) && Good.TRUCKS.worldImportPrice() > 0,
                String.format("D$%.1fk", Good.TRUCKS.worldImportPrice()));
        report("...and never buys one: no world export price, and not exportable",
                Double.isNaN(Good.TRUCKS.worldExportPrice()) && !Good.TRUCKS.exportable(),
                "export price " + Good.TRUCKS.worldExportPrice());
        report("a truck weighs 40 t gross less a full load: tonnesPerUnit() is 15",
                same(Good.TRUCKS.tonnesPerUnit(), GROSS_TONNES - Haulage.TONNES_A_LOAD) && same(Good.TRUCKS.tonnesPerUnit(), 15),
                String.format("%.1f t (%.0f gross less a %.0f t load)", Good.TRUCKS.tonnesPerUnit(), GROSS_TONNES, Haulage.TONNES_A_LOAD));
        report("...it drives in on its own wheels: the goods stream, a general cargo, a freight of 6.25% of its price",
                Good.TRUCKS.traffic() == Traffic.GOODS && Good.TRUCKS.cargo() == Ports.Cargo.GENERAL
                        && near(Good.TRUCKS.baseFreight(), .0625 * Good.TRUCKS.worldImportPrice(), 1e-12),
                String.format("freight %.4f of %.1f", Good.TRUCKS.baseFreight(), Good.TRUCKS.worldImportPrice()));
        BuildingManager bm = new BuildingManager();
        quietly(bm::initializeTemplates);
        int makers = 0, depots = 0;
        BuildingsTemplate plant = null, depot = null;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.makes(Good.TRUCKS) > 0) {
                makers++;
                plant = t;
            }
            if (t.getTruckRoom() > 0) {
                depots++;
                depot = t;
            }
        }
        report("exactly one building in the catalogue makes trucks: the Heavy Truck Plant, Automotive's",
                makers == 1 && plant != null && "Heavy Truck Plant".equals(plant.getName()) && plant.getId() == 140
                        && Sectors.AUTOMOTIVE.equals(plant.getSector()),
                plant == null ? "none" : String.format("%s (%d), %.0f a month", plant.getName(), plant.getId(), plant.makes(Good.TRUCKS)));
        report("...and exactly one keeps them: the Truck Depot, Freight's, with room for trucks and posts for their drivers",
                depots == 1 && depot != null && "Truck Depot".equals(depot.getName()) && depot.getId() == 139
                        && Sectors.FREIGHT.equals(depot.getSector()) && depot.getCategory() == BuildingType.HAULAGE
                        && depot.getTruckRoom() > 0 && depot.getJobs(JobType.DIPLOMA) > depot.getTruckRoom() * Haulage.DRIVERS_A_TRUCK,
                depot == null ? "none" : String.format("room %.0f trucks, %d DIPLOMA posts", depot.getTruckRoom(), depot.getJobs(JobType.DIPLOMA)));
        boolean noneUses = true;
        for (BuildingsTemplate t : bm.getTemplates()) noneUses &= t.uses(Good.TRUCKS) == 0;
        assertTrue("...and no building burns trucks as a feed: they are a fleet, bought by Freight alone", noneUses);
    }

    /* ================================================================
       5. VANS FOR GOODS
       ================================================================ */

    static void vans(Game a) {
        System.out.println("\n--- 5. vans for goods: bulk keeps none, goods keep TONNES_PER_VAN ---");
        Sector plant = a.getSectors().heavyIndustry(), mine = a.getSectors().mining(), retail = a.getSectors().retail();
        Freight fr = a.getSectors().freight();
        double bulk = bulkTonnes(plant);
        report("a works whose tonnes are all bulk (Iron & Steel's pelletising plant) keeps no vans, to the bit",
                bulk > 0 && same(goodsTonnes(plant), 0) && plant.hasBulkLegs() && same(plant.tonnesMoved(), 0)
                        && same(plant.vansNeeded(), 0) && same(plant.getVanRatio(), 1),
                String.format("%,.0f t of bulk, %.0f of goods, %.0f vans", bulk, plant.tonnesMoved(), plant.vansNeeded()));
        double mineGoods = goodsTonnes(mine), mineBulk = bulkTonnes(mine);
        report("a mine's ore is bulk and its diesel is goods: it keeps vans for the diesel alone",
                mineBulk > 100 * mineGoods && mineGoods > 0 && near(mine.tonnesMoved(), mineGoods, 1e-12)
                        && near(mine.vansNeeded(), mineGoods / Sector.TONNES_PER_VAN, 1e-12),
                String.format("%,.0f t of ore, %,.1f t of diesel -> %.3f vans", mineBulk, mineGoods, mine.vansNeeded()));
        double retailGoods = goodsTonnes(retail);
        report("a sector with goods keeps its goods' tonnes over TONNES_PER_VAN, and its bulk (the grain) is not among them",
                retailGoods > 0 && bulkTonnes(retail) > 0 && near(retail.tonnesMoved(), retailGoods, 1e-12)
                        && near(retail.vansNeeded(), retailGoods / Sector.TONNES_PER_VAN, 1e-12),
                String.format("%,.1f t of goods + %,.1f t of bulk -> %.3f vans", retailGoods, bulkTonnes(retail), retail.vansNeeded()));
        report("...and Freight itself, the fleet's owner, moves no goods and keeps no vans: the trucks do not haul themselves",
                same(fr.tonnesMoved(), 0) && same(fr.vansNeeded(), 0) && same(fr.getVanRatio(), 1),
                String.format("%.0f t", fr.tonnesMoved()));
    }

    /* ================================================================
       6. THE FREIGHT FACTOR
       ================================================================ */

    static void factor(Game a) {
        System.out.println("\n--- 6. the freight factor: MIN_VAN_RATE + (1 - MIN_VAN_RATE) x the trucks' share, a literal 1 when they suffice ---");
        Freight fr = a.getSectors().freight();
        Haulage h = fr.haulage();
        Sector plant = a.getSectors().heavyIndustry(), retail = a.getSectors().retail(), services = a.getSectors().businessServices();
        assertTrue("fixture: the plant and the shop have bulk to move, the office has none",
                plant.hasBulkLegs() && retail.hasBulkLegs() && !services.hasBulkLegs());

        // THE SHARE IS STRUCK AT A HAUL (FR2 review), over the fleet held when it starts: a fixture sets the fleet and runs one by hand.
        // A first haul with trucks to spare strikes the need the rest are read against (the rows do not move between hauls by hand).
        strike(a, h.getNeed() / T * 3);
        double need = h.getNeed();
        assertTrue("fixture: Haulage has a nameplate need to read the share against, and strikes the same one at every haul by hand",
                need > 0 && near(need, nameplate(a, true), 1e-9) && same(h.getShare(), 1));
        assertTrue("fixture: the power plants' fuel is a part of that need (PFR1): the check's own term for it is positive and is Haulage.plantsNeed(), to 1e-9",
                plantsNeed(a, true) > 0 && near(plantsNeed(a, true), h.plantsNeed(), 1e-9));
        double enoughTrucks = need / T;
        while (enoughTrucks * T < need) enoughTrucks = Math.nextUp(enoughTrucks);

        strike(a, need / T * .5);
        double shareHalf = h.getShare();
        report("the share is the fleet held at the haul x TONNES_A_TRUCK_MONTH over the need (capacity / need), struck at that haul",
                near(shareHalf, .5, 1e-9) && near(shareHalf, h.getCapacityInForce() / h.getNeed(), 1e-12) && near(h.getNeed(), need, 1e-12),
                String.format("%.4f trucks held of %.4f needed -> share %.6f (capacity %,.0f t of %,.0f t)", need / T * .5, h.trucksNeeded(), shareHalf,
                        h.getCapacityInForce(), h.getNeed()));
        // Since FR8 a sector reads the share its own industry was dealt (the plant, the largest standing demand, takes the cut), not the city's.
        double ownHalf = h.getShare(plant), ratio = Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * ownHalf;
        report("a bulk sector's haulage ratio is MIN_VAN_RATE + (1 - MIN_VAN_RATE) x its own share, the one its industry was dealt",
                near(plant.getHaulageRatio(), ratio, 1e-12) && plant.getHaulageRatio() < 1 && plant.getHaulageRatio() > Sector.MIN_VAN_RATE,
                String.format("%.6f (floor %.1f, its share %.3f of the city's %.3f)", plant.getHaulageRatio(), Sector.MIN_VAN_RATE, ownHalf, shareHalf));
        report("...and its freight ratio is the lesser of its vans' ratio and that: the plant keeps no vans, so it is the trucks'",
                same(plant.getVanRatio(), 1) && same(plant.getFreightRatio(), Math.min(plant.getVanRatio(), plant.getHaulageRatio()))
                        && same(plant.getFreightRatio(), plant.getHaulageRatio()),
                String.format("vans %.3f, trucks %.3f -> %.6f", plant.getVanRatio(), plant.getHaulageRatio(), plant.getFreightRatio()));
        // The fifth factor of the operating rate, in the order Sector.getOperatingRate() takes them.
        report("...and it is the fifth factor of the operating rate",
                same(plant.getOperatingRate(), plant.getAverageFill() * plant.getEnergyRatio() * plant.getWaterRatio()
                        * plant.getRoadRatio() * plant.getHealthRatio() * plant.getFreightRatio()),
                String.format("rate %.6f", plant.getOperatingRate()));
        // ...AND IT HOLDS FOR THE MONTH: the pantry moving between hauls moves nothing (the sectors that produced before the trucks were
        // bought ran at one rate and the ones after at another, when it was read live).
        fr.setPantry(Good.TRUCKS, 0);
        report("...and holds for the month: the trucks moving between two hauls do not move the share or the sectors' ratio",
                same(h.getShare(), shareHalf) && same(h.getShare(plant), ownHalf) && near(plant.getHaulageRatio(), ratio, 1e-12),
                String.format("share %.6f (the plant's %.6f) with %.0f trucks held", h.getShare(), h.getShare(plant), h.trucks()));

        // BOTH SIDES OF THE THRESHOLD: no trucks at all, a tenth short, exactly enough, plenty.
        strike(a, 0);
        report("with no trucks at all a bulk sector is slowed to the floor, not stopped",
                same(h.getShare(), 0) && same(plant.getHaulageRatio(), Sector.MIN_VAN_RATE) && plant.getOperatingRate() > 0,
                String.format("ratio %.1f%%, operating rate %.4f", plant.getHaulageRatio() * 100, plant.getOperatingRate()));
        strike(a, enoughTrucks * .9);
        report("...a tenth short of the need it runs just below one",
                near(h.getShare(), .9, 1e-6) && plant.getHaulageRatio() < 1
                        && near(plant.getHaulageRatio(), Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h.getShare(plant), 1e-12),
                String.format("share %.6f, the plant's %.6f -> %.6f", h.getShare(), h.getShare(plant), plant.getHaulageRatio()));
        strike(a, enoughTrucks);
        report("...trucks exactly at the need: the share is a literal 1 and so is the ratio, and the freight ratio",
                same(h.getShare(), 1) && same(plant.getHaulageRatio(), 1) && same(plant.getFreightRatio(), 1) && same(retail.getHaulageRatio(), 1),
                String.format("share %s, ratio %s", h.getShare(), plant.getHaulageRatio()));
        report("...and the operating rate is then the other four factors times a literal one, to the bit",
                same(plant.getOperatingRate(), plant.getAverageFill() * plant.getEnergyRatio() * plant.getWaterRatio()
                        * plant.getRoadRatio() * plant.getHealthRatio() * 1),
                String.format("rate %.6f", plant.getOperatingRate()));
        strike(a, enoughTrucks * 3);
        report("...and trucks past the need earn no bonus: still a literal 1",
                same(h.getShare(), 1) && same(plant.getHaulageRatio(), 1), String.format("share %s", h.getShare()));

        // A SECTOR WITH NO BULK LEGS reads one whatever the share; Freight itself too.
        strike(a, 0);
        report("a sector with no bulk legs reads a literal 1 whatever the share, and so does Freight itself",
                !services.hasBulkLegs() && same(services.getHaulageRatio(), 1) && same(services.getFreightRatio(), services.getVanRatio())
                        && same(fr.getHaulageRatio(), 1) && same(fr.getFreightRatio(), 1) && same(h.getShare(), 0),
                String.format("business services %s, Freight %s, at a share of %s", services.getHaulageRatio(), fr.getHaulageRatio(), h.getShare()));

        // THE LESSER OF THE TWO, from both sides, on a shop that keeps vans for its goods and has grain to haul.
        double vansNeeded = retail.vansNeeded();
        assertTrue("fixture: the shop keeps vans for its goods and its grain goes by truck", vansNeeded > 0 && retail.isFleetKnown());
        retail.setPantry(Good.VANS, vansNeeded * .25);
        strike(a, enoughTrucks * .9);
        double vanRatio = Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * .25, haulRatio = Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h.getShare(retail);
        report("a shop short of vans and a little short of trucks runs at its vans' ratio, the lesser",
                near(retail.getVanRatio(), vanRatio, 1e-9) && near(retail.getHaulageRatio(), haulRatio, 1e-12)
                        && same(retail.getFreightRatio(), retail.getVanRatio()) && retail.getVanRatio() < retail.getHaulageRatio(),
                String.format("vans %.4f, trucks %.4f -> %.4f", retail.getVanRatio(), retail.getHaulageRatio(), retail.getFreightRatio()));
        retail.setPantry(Good.VANS, vansNeeded * 2);
        // THE SHOP IS CAUSED SHORT: the trucks gone (a fleet of none carries nothing, so no sector has a standing demand), the half
        // fleet that follows is every sector's growth alike and is shared pro rata. Struck over the .9 fleet above, the half fleet
        // would have served the smaller standing demands whole and cut only the largest (11), and the shop might not be cut at all.
        // ...the power plants' fuel off the top of it first and whole (PFR1, REV-PFR1 item 2), so the sectors' pro rata share is the room it leaves over their growth.
        strike(a, 0);
        strike(a, enoughTrucks * .5);
        haulRatio = Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h.getShare(retail);
        double sectorsShare = (h.getCapacityInForce() - h.plantsNeed()) / (h.getNeed() - h.plantsNeed());
        report("...with vans to spare and the trucks half short it runs at the trucks' ratio, the lesser",
                same(retail.getVanRatio(), 1) && near(h.getShare(), .5, 1e-6) && h.plantsNeed() > 0 && near(h.getShare(retail), sectorsShare, 1e-6)
                        && near(h.getShare(retail), h.getNewestShare(), 1e-12) && same(h.shareOf(Trade.CITY), 1)
                        && retail.getHaulageRatio() < 1 && near(retail.getHaulageRatio(), haulRatio, 1e-12)
                        && same(retail.getFreightRatio(), retail.getHaulageRatio()),
                String.format("vans %.4f, trucks %.4f (its share %.4f of the city's %.4f) -> %.4f", retail.getVanRatio(), retail.getHaulageRatio(),
                        h.getShare(retail), h.getShare(), retail.getFreightRatio()));
    }

    /* ================================================================
       7. THE FLEET and 8. THE PRICE
       ================================================================ */

    static void fleetAndPrice() {
        System.out.println("\n--- 7. the fleet: the bid, the wear, the seeding once, the bill never past the trucks ---");
        Game g = played("haulagecheck-p", 16);
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        BuildingsTemplate depot = g.getBuildingManager().getTemplateByName("Truck Depot");
        double room = depot.getTruckRoom();

        // ---- the need: the plant standing at nameplate, struck at each haul, not last month's legs ----
        // (The shares that weight it are struck at the haul from the sectors' rows, which a haul run by hand leaves as they are:
        // the brief's sum over the rows now is the need the haul strikes, and nameplateNeed() afterwards agrees.)
        double indep = nameplate(g, true), plantsIndep = plantsNeed(g, true);
        haul(g);
        double np = h.nameplateNeed(g.getSectors());
        report("the need a haul strikes is the plant standing at nameplate: getNeed() is nameplateNeed(), the brief's weighted sum",
                np > 0 && near(indep, np, 1e-9) && near(h.getNeed(), np, 1e-9) && same(h.trucksNeeded(), h.getNeed() / T),
                String.format("need %,.0f t (nameplateNeed %,.0f, the brief's sum %,.0f) = %.2f trucks", h.getNeed(), np, indep, h.trucksNeeded()));
        report("...and the power plants' fuel is a part of it (PFR1): the fuel the struck book burned at the leg a received tonne weighs, positive, and Haulage.plantsNeed()",
                plantsIndep > 0 && near(plantsIndep, h.plantsNeed(), 1e-9) && plantsIndep < indep,
                String.format("%,.3f t of %,.0f t", plantsIndep, indep));
        report("...and not last month's legs: the legs billed are what the plant ran, the need what it stands for",
                h.getTonnes() > 0 && Math.abs(h.getNeed() - h.getTonnes()) > 1e-6 * np,
                String.format("%,.0f t of legs billed against a need of %,.0f t", h.getTonnes(), h.getNeed()));

        // ---- the bid ----
        double need = 30 * T;
        setState(h, need, 1);
        // The order is toward the plant standing AND the plant on site (Haulage.trucksAsked(), the review after this harness
        // was written): this city's works on site add their legs to the need it is bought toward.
        double asked = h.trucksAsked();
        boolean bids = true;
        StringBuilder bidLine = new StringBuilder();
        double eighth = asked / Sector.FLEET_DELIVERY_MONTHS;
        for (double have : new double[] { 0, 10, asked - eighth - 1, asked - eighth + 1, asked * .99, asked, asked + 5 }) {
            fr.setPantry(Good.TRUCKS, have);
            double want = Math.max(0, Math.min(asked - have, eighth));
            bids &= same(h.bid(), want) && same(fr.bid(Good.TRUCKS), want);
            bidLine.append(String.format("%.2f->%.3f ", have, h.bid()));
        }
        report("the bid is min(asked - have, asked / FLEET_DELIVERY_MONTHS) trucks, asked the need and the works on site's,"
                        + " and nothing at or past it",
                bids && asked > 3 * Sector.FLEET_DELIVERY_MONTHS && same(asked, (need + h.getNeedOnSite()) / T),
                String.format("asked %.2f (on site %,.0f t); have->bid: ", asked, h.getNeedOnSite()) + bidLine);
        fr.setPantry(Good.TRUCKS, 0);
        report("...a fleet of none asks for an eighth of what it is asked, not all of it (a fleet is built up, not conjured)",
                same(h.bid(), eighth) && h.bid() < asked, String.format("%.3f of %.1f", h.bid(), asked));
        fr.setPantry(Good.TRUCKS, asked);
        report("...and a fleet of exactly what it is asked asks for nothing, a literal zero",
                same(h.bid(), 0) && same(fr.bid(Good.TRUCKS), 0), String.format("%s", h.bid()));

        // ---- the wear ----
        Pred ready = predict(g);
        assertTrue("fixture: the city has legs to haul, so a haul runs its whole month", ready.tonnes > 0 && h.isQuoteKnown());
        double[][] cases = { { 60, 0 }, { 60, 1 }, { 150, 1 }, { 101, 1 }, { 100, 1 } };
        StringBuilder wearLine = new StringBuilder();
        boolean wears = true;
        int depots = 0;
        for (double[] c : cases) {
            while (depots < (int) c[1]) {
                lay(g, "Truck Depot", 1);
                depots++;
            }
            double have = c[0], standing = depots * room, street = Math.max(0, have - standing);
            fr.setPantry(Good.TRUCKS, have);
            haul(g);
            double wore = have - fr.getPantry(Good.TRUCKS);
            double want = (have - street) / Sector.VAN_LIFE_MONTHS + street * Haulage.STREET_WEAR / Sector.VAN_LIFE_MONTHS;
            wears &= near(wore, want, 1e-12) && near(h.getWorn(), want, 1e-12);
            wearLine.append(String.format("%.0f trucks/%.0f room: %.4f (want %.4f); ", have, standing, wore, want));
        }
        report("a month's wear is a truck's life's share of the trucks in the depots' room, and STREET_WEAR times that past it",
                wears, wearLine.toString());
        fr.setPantry(Good.TRUCKS, 150);
        double paid = 150.0 / Sector.VAN_LIFE_MONTHS;
        haul(g);
        double wore = 150 - fr.getPantry(Good.TRUCKS);
        report("...past the room the wear exceeds a depot-kept fleet's by exactly the tenth on the trucks past it",
                wore > paid && near(wore - paid, (150 - room) * (Haulage.STREET_WEAR - 1) / Sector.VAN_LIFE_MONTHS, 1e-9),
                String.format("%.5f against %.5f at %.0f room", wore, paid, room));

        // ---- the bill, never past what the trucks could carry ----
        Pred p = predict(g);
        setState(h, p.tonnes / 2, 1);
        fr.setPantry(Good.TRUCKS, p.tonnes / 2 / T);
        Pred q = predict(g);
        haul(g);
        double capped = h.getCapacityInForce() * q.quote;
        report("when the legs exceed the trucks the bill is the trucks' capacity at the quote, not the legs'",
                q.tonnes * q.share > q.capacity && near(h.getBill(), capped, 1e-9) && h.getBill() < q.tonnes * q.quote * .6
                        && h.getCarried() <= h.getCapacityInForce() * (1 + 1e-12),
                String.format("legs %,.0f t, trucks carry %,.0f t: billed %,.4fk (capacity x quote %,.4fk, legs x quote %,.4fk)",
                        q.tonnes, h.getCapacityInForce(), h.getBill(), capped, q.tonnes * q.quote));
        Pred r = predict(g);
        fr.setPantry(Good.TRUCKS, r.tonnes * 2 / T);
        setState(h, r.tonnes, 1);
        double quote2 = h.getQuote();
        haul(g);
        report("...and when the trucks have room to spare the bill is the legs' alone, below the capacity's",
                near(h.getBill(), r.tonnes * quote2, 1e-9) && h.getBill() < h.getCapacityInForce() * quote2,
                String.format("billed %,.4fk of a possible %,.4fk", h.getBill(), h.getCapacityInForce() * quote2));
        Pred s = predict(g);
        fr.setPantry(Good.TRUCKS, s.tonnes / T * .5);
        setState(h, s.tonnes, .5);
        double quote3 = h.getQuote();
        haul(g);
        report("...and with the trucks half the need, never past what they carry",
                h.getBill() <= h.getCapacityInForce() * quote3 * (1 + 1e-9) && h.getBill() > 0,
                String.format("billed %,.4fk, capacity x quote %,.4fk", h.getBill(), h.getCapacityInForce() * quote3));

        seeding();

        /* ================================================================
           8. THE PRICE
           ================================================================ */

        System.out.println("\n--- 8. the price: the quote walks REPRICE_SPEED toward allowed over what the trucks could carry, at the scarcity ---");
        Game pg = played("haulagecheck-price", 16);
        Freight pf = pg.getSectors().freight();
        Haulage ph = pf.haulage();
        assertTrue("fixture: a quote is known and no depot stands, so every truck is on the street", ph.isQuoteKnown() && same(ph.depotRoom(), 0));

        // Half the need: the capacity is the fleet held when the haul starts (before the month's wear, which the order replaces),
        // so half the nameplate need in trucks makes the tightness .5. The need a haul strikes is the brief's sum over the rows now.
        double nameplate = nameplate(pg, true);
        pf.setPantry(Good.TRUCKS, nameplate / 2 / T);
        double old = ph.getQuote();
        haul(pg);
        double target = ph.getAllowed() / ph.getCapacityInForce() * (1 + ph.getTightness() * (Freight.MAX_SCARCITY_MULTIPLE - 1));
        report("with the trucks at half the need the tightness is .5 and the scarcity is 1 + .5 x (MAX_SCARCITY_MULTIPLE - 1)",
                nameplate > 0 && near(ph.getNeed(), nameplate, 1e-9) && near(ph.getTightness(), .5, 1e-9)
                        && near(1 + ph.getTightness() * (Freight.MAX_SCARCITY_MULTIPLE - 1), 1 + .5 * (Freight.MAX_SCARCITY_MULTIPLE - 1), 1e-9),
                String.format("tightness %.9f, scarcity %.6f (MAX %.1f)", ph.getTightness(),
                        1 + ph.getTightness() * (Freight.MAX_SCARCITY_MULTIPLE - 1), Freight.MAX_SCARCITY_MULTIPLE));
        report("...the power plants' fuel is a part of the need the half fleet is half of (PFR1): positive, and Haulage.plantsNeed()",
                plantsNeed(pg, true) > 0 && near(plantsNeed(pg, true), ph.plantsNeed(), 1e-9) && plantsNeed(pg, true) < nameplate,
                String.format("%,.3f t of %,.0f t", plantsNeed(pg, true), nameplate));
        report("...and the quote is the old one plus REPRICE_SPEED of the way to allowed / capacity x scarcity",
                near(ph.getQuote(), old + (target - old) * Freight.REPRICE_SPEED, 1e-12) && ph.getAllowed() > 0 && target > old,
                String.format("%.8f -> %.8f (target %.8f, allowed %,.4fk over %,.0f t capacity)", old, ph.getQuote(), target, ph.getAllowed(), ph.getCapacityInForce()));

        // Plenty of trucks: no scarcity, and the divisor is the capacity, not the tonnes carried.
        pf.setPantry(Good.TRUCKS, nameplate * 3 / T);
        offTheBooks(ph);
        old = ph.getQuote();
        haul(pg);
        target = ph.getAllowed() / ph.getCapacityInForce() * (1 + ph.getTightness() * (Freight.MAX_SCARCITY_MULTIPLE - 1));
        double ifCarried = ph.getAllowed() / ph.getCarried();
        double stepOverCapacity = old + (target - old) * Freight.REPRICE_SPEED, stepOverCarried = old + (ifCarried - old) * Freight.REPRICE_SPEED;
        report("with trucks to spare the tightness is nought and the scarcity a plain one",
                same(ph.getTightness(), 0) && ph.getCarried() < ph.getCapacityInForce() * .6,
                String.format("tightness %s, %,.0f t carried of %,.0f", ph.getTightness(), ph.getCarried(), ph.getCapacityInForce()));
        report("...the quote walks toward allowed over what the trucks COULD carry, not what they did",
                near(ph.getQuote(), stepOverCapacity, 1e-12) && Math.abs(ph.getQuote() - stepOverCarried) > 1e-6 * Math.max(1, old),
                String.format("%.8f -> %.8f; over the capacity %.6f a tonne, over the carried %.6f", old, ph.getQuote(), target, ifCarried));
        report("...a fleet with idle trucks does not price its few tonnes at its whole cost",
                ph.getQuote() < stepOverCarried, String.format("%.8f against %.8f", ph.getQuote(), stepOverCarried));
        // Almost no trucks: the scarcity is at its multiple.
        pf.setPantry(Good.TRUCKS, nameplate / T * .0001);
        offTheBooks(ph);
        old = ph.getQuote();
        // ...the haul's lines before it, to read this haul's alone (a haul run by hand adds to the month's rows).
        UtilitiesHandler pu = pg.getServicesManager().getUtilitiesHandler();
        Map<String, Double> byBefore = new HashMap<>(pu.getFuelFreightBy());
        double plantsBefore = plantsLine(pg, Haulage.BILLED_AS), outBefore = plantsLine(pg, Haulage.OUTSIDE_AS), sectorsBefore = sum(pg) - plantsBefore;
        double fuelBefore = pu.getFuelFreight(), abroadBefore = pu.getFuelFreightAbroad();
        Pred pp = predict(pg);
        haul(pg);
        double scarce = 1 + ph.getTightness() * (Freight.MAX_SCARCITY_MULTIPLE - 1);
        double stepScarce = old + (ph.getAllowed() / ph.getCapacityInForce() * scarce - old) * Freight.REPRICE_SPEED;
        report("...and trucks almost none are the dearest: tightness near one, the scarcity near MAX_SCARCITY_MULTIPLE",
                ph.getTightness() > .99 && scarce > Freight.MAX_SCARCITY_MULTIPLE - .01 && ph.getCarried() > 0 && near(ph.getQuote(), stepScarce, 1e-12),
                String.format("tightness %.6f, scarcity %.4f, quote %.8f", ph.getTightness(), scarce, ph.getQuote()));

        // THE PLANTS' FUEL PAST THE TRUCKS (REV-PFR1 P2): the near-empty fleet is far short of the plants' legs alone. The trucks carry what they can,
        // all of it the plants' and no sector's; the rest is hired from outside the city, billed to the plants at the same quote and paid abroad.
        double plantsDelta = plantsLine(pg, Haulage.BILLED_AS) - plantsBefore, outDelta = plantsLine(pg, Haulage.OUTSIDE_AS) - outBefore;
        double sectorsDelta = sum(pg) - plantsLine(pg, Haulage.BILLED_AS) - sectorsBefore;
        double linesDelta = 0;
        for (Map.Entry<String, Double> e : pu.getFuelFreightBy().entrySet()) linesDelta += e.getValue() - byBefore.getOrDefault(e.getKey(), 0.0);
        report("the plants' fuel alone past a near-empty fleet (REV-PFR1 P2): the trucks carry their capacity, not a tonne past it, all of it the plants'",
                same(ph.getHorseShare(), 0) && ph.getCapacityInForce() > 0 && pp.plants > ph.getCapacityInForce() * 2
                        && near(ph.getCarried(), ph.getCapacityInForce(), 1e-12) && ph.getCarried() <= ph.getCapacityInForce() * (1 + 1e-12),
                String.format("%,.6f t carried of %,.6f t capacity; the plants' legs %,.3f t", ph.getCarried(), ph.getCapacityInForce(), pp.plants));
        report("...no sector is billed for the trucks, and the plants are billed the capacity at the quote the haul ran at: Haulage's whole bill (the month books it to Freight)",
                pp.sectorTonnes > 0 && Math.abs(sectorsDelta) <= 1e-12 * Math.max(1, plantsDelta) && plantsDelta > 0 && near(plantsDelta, ph.getCapacityInForce() * old, 1e-9)
                        && near(ph.getBill(), plantsDelta, 1e-9),
                String.format("sectors %.12fk (legs %,.0f t), plants %,.6fk = %,.6f t x %.8f, bill %,.6fk",
                        sectorsDelta, pp.sectorTonnes, plantsDelta, ph.getCapacityInForce(), old, ph.getBill()));
        report("...the rest of the plants' legs hired outside: Haulage's outside tonnes and bill, the plants' \"" + Haulage.OUTSIDE_AS + "\" line, and the utility's part paid abroad",
                ph.getOutsideTonnes() > 0 && near(ph.getCapacityInForce() + ph.getOutsideTonnes(), pp.plants, 1e-9)
                        && near(ph.getOutsideBill(), ph.getOutsideTonnes() * old, 1e-9) && near(outDelta, ph.getOutsideBill(), 1e-9)
                        && near(pu.getFuelFreightAbroad() - abroadBefore, outDelta, 1e-9),
                String.format("%,.3f t outside + %,.6f t trucked against %,.3f t of legs; billed %,.6fk, line %,.6fk, abroad %,.6fk",
                        ph.getOutsideTonnes(), ph.getCapacityInForce(), pp.plants, ph.getOutsideBill(), outDelta, pu.getFuelFreightAbroad() - abroadBefore));
        report("...money closed: the plants pay their whole legs at the quote, trucked or not, and their freight moved by their lines and nothing else",
                near(plantsDelta + outDelta, pp.plants * old, 1e-9) && near(pu.getFuelFreight() - fuelBefore, linesDelta, 1e-9) && linesDelta >= plantsDelta + outDelta - 1e-9,
                String.format("Haulage %,.6fk + outside %,.6fk against %,.3f t x %.8f = %,.6fk; freight %,.6fk, its lines %,.6fk",
                        plantsDelta, outDelta, pp.plants, old, pp.plants * old, pu.getFuelFreight() - fuelBefore, linesDelta));

        // NO TRUCKS, HALF THE HORSE FORM, AND THE PLANTS' LEGS (REV-PFR1's second look, a): below the whole horse form a city with no trucks carries
        // nothing on its own, the teams included, so the plants' legs let the haul bill them outside and change nothing for any sector.
        pf.setPantry(Good.TRUCKS, 0);
        ph.setHorseShare(.5);
        offTheBooks(ph);
        old = ph.getQuote();
        plantsBefore = plantsLine(pg, Haulage.BILLED_AS);
        outBefore = plantsLine(pg, Haulage.OUTSIDE_AS);
        sectorsBefore = sum(pg) - plantsBefore;
        pp = predict(pg);
        haul(pg);
        plantsDelta = plantsLine(pg, Haulage.BILLED_AS) - plantsBefore;
        outDelta = plantsLine(pg, Haulage.OUTSIDE_AS) - outBefore;
        sectorsDelta = sum(pg) - plantsLine(pg, Haulage.BILLED_AS) - sectorsBefore;
        report("no trucks below the whole horse form: no team is hired and no sector billed, the plants' legs there or not, and the plants' legs go wholly outside",
                same(ph.getHorseShare(), .5) && same(ph.getCapacityInForce(), 0) && pp.plants > 0 && pp.sectorTonnes > 0
                        && same(ph.getCarried(), 0) && same(ph.getBill(), 0) && same(sectorsDelta, 0) && same(plantsDelta, 0)
                        && near(ph.getOutsideTonnes(), pp.plants, 1e-9) && near(outDelta, pp.plants * old, 1e-9),
                String.format("carried %s t, bill %s, sectors %s, plants on Haulage %s; outside %,.3f t of %,.3f t, %,.6fk against %,.6fk",
                        ph.getCarried(), ph.getBill(), sectorsDelta, plantsDelta, ph.getOutsideTonnes(), pp.plants, outDelta, pp.plants * old));
        ph.setHorseShare(0);
    }

    /** The first fleet is given once, at the nameplate need, free; a city that is known to have run out is not given another. */
    static void seeding() {
        Game fresh = base(GameFiles.scratch("haulagecheck-seed"));
        Freight fr = fresh.getSectors().freight();
        Haulage h = fr.haulage();
        report("before any month there is no fleet and nothing to bid for",
                same(h.trucks(), 0) && same(h.bid(), 0) && same(h.getNeed(), 0), "");
        int guard = 0;
        while (!(h.getNeed() > 0) && guard++ < 6) quietly(fresh::toggleNextMonth);
        Sector.Split bought = fr.statement().bought.getOrDefault(Good.TRUCKS, new Sector.Split());
        report("the first haul seeds the fleet at the need, for nothing (a city with a plant standing has a need from its first month)",
                h.getNeed() > 0 && same(h.trucks(), h.trucksNeeded()) && h.trucks() > 0 && same(bought.total(), 0),
                String.format("%.4f trucks for a need of %,.0f t (%.4f trucks); bought %s", h.trucks(), h.getNeed(), h.trucksNeeded(), bought.total()));

        // A city that has run its fleet down is not given another: known, with no trucks, and no cash to buy any.
        Game spent = base(GameFiles.scratch("haulagecheck-unseeded"));
        Freight fs = spent.getSectors().freight();
        Haulage hs = fs.haulage();
        Map<String, Double> ex = new HashMap<>();
        hs.save(ex);
        ex.put("haul.trucksKnown", 1.0);
        hs.restore(ex);
        fs.setCash(0);
        quietly(() -> { for (int i = 0; i < 4; i++) spent.toggleNextMonth(); });
        report("a fleet already known, with no trucks and no money, is not handed one: the seeding happens once",
                hs.getNeed() > 0 && hs.trucks() < hs.trucksNeeded() * .01 && hs.bid() > 0,
                String.format("%.5f trucks of %.2f needed after four months, asking for %.3f", hs.trucks(), hs.trucksNeeded(), hs.bid()));
    }

    /* ================================================================
       4. THE SIDING
       ================================================================ */

    static void siding() {
        System.out.println("\n--- 4. the siding: a railed share of the imports relieves RAIL_ROAD_RELIEF of their truck tonnes; the sea relieves none ---");
        // ...on the goods' literals (base(): the plant's ore must land every month for the siding to relieve a landed tonne to read)
        Game b = played(GameFiles.scratch("haulagecheck-rail"), 14, true, true);
        Freight fr = b.getSectors().freight();
        // FS7: this laid one spur and found, four months on, that the railway carried a share strictly between none and all of the bulk (the play's
        // 50,000 t of sidings against whatever the bulk offered came to). The spurs are now sized from the bulk the played city offers while it has
        // no track (the haul runs every month, so the fourteenth's offer is read): floor(offered / P) - 1 of them, P a spur's sidings, which stand short of the
        // bulk by at least a spur's whole sidings and are at least one, so the railed share is its sidings over the bulk, past none and short of all, by construction.
        final double bulkPlayed = fr.getBulkOffered();
        final double spurSidings = b.getBuildingManager().getTemplateByName("Rail Spur").getRailCapacity();
        final int spursLaid = (int) Math.floor(bulkPlayed / spurSidings) - 1;
        assertTrue("fixture: the played city offers more than two spurs' sidings of bulk, so a spur count leaves the bulk past its sidings",
                spursLaid >= 1);
        quietly(() -> lay(b, "Rail Spur", Math.max(spursLaid, 0)));
        quietly(() -> { for (int i = 0; i < 4; i++) b.toggleNextMonth(); });
        Haulage h = fr.haulage();
        Sector plant = b.getSectors().heavyIndustry();
        double r = fr.railShareInForce(Good.IRON);
        assertTrue("fixture: the railway carries a share of the bulk stream, strictly between nothing and all",
                r > 0 && r < 1 && fr.trackTonnes() > 0 && fr.getHauledTonnes() > 0 && fr.sidingTonnes() == spursLaid * spurSidings
                        && fr.getBulkOffered() > fr.sidingTonnes());
        double imp = plant.unitsImported(Good.IRON), home = plant.unitsBoughtLocal(Good.IRON);
        double tpu = Good.IRON.tonnesPerUnit();
        double got = Haulage.legTonnes(plant, Good.IRON, r), none = Haulage.legTonnes(plant, Good.IRON, 0), all = Haulage.legTonnes(plant, Good.IRON, 1);
        report("a railed share r of the landed ore takes RAIL_ROAD_RELIEF x r off its truck tonnes: they are (1 - RELIEF x r) of the tonnes",
                imp > 0 && near(got, tpu * (home + imp * (1 - RELIEF * r)), 1e-12)
                        && near(none - got, tpu * imp * RELIEF * r, 1e-9) && got < none,
                String.format("r=%.4f: %,.0f t landed, %,.0f t by truck against %,.0f t unrailed (relief %.4f)", r, tpu * imp,
                        got - tpu * home, none - tpu * home, RELIEF * r));
        report("...a tonne bought at home is not railed at all: a full truck tonne whatever r is",
                home > 0 && near(none - tpu * imp, tpu * home, 1e-9) && near(all - tpu * imp * (1 - RELIEF), tpu * home, 1e-9),
                String.format("%,.0f t at home, in every leg", tpu * home));
        report("...and a share of 1 relieves at most RELIEF: a quarter of a truck tonne is left",
                near(all, tpu * (home + imp * (1 - RELIEF)), 1e-12) && RELIEF < 1,
                String.format("%,.0f t of %,.0f", all, none));
        Pred p = predict(b);
        double unrailed = 0;
        for (Good g : Good.values()) unrailed += Haulage.legTonnes(plant, g, 0);
        quietly(b::toggleNextMonth);
        double[] c = compare(b, p);
        report("the month's bill is at the railed share: the plant's \"Haulage\" line is its legs after the siding, at the share and the quote",
                c[0] <= 1e-9 && line(plant) > 0 && near(line(plant), p.bill(plant), 1e-9) && p.legs.get(plant) < unrailed,
                String.format("worst miss %.2e (%s), %,.0f t of legs against %,.0f unrailed, %,.4fk billed", c[0], worstWhere, p.legs.get(plant), unrailed, line(plant)));
        double railBilled = 0;
        for (Sector s : b.getSectors().all()) railBilled += s.otherInputParts().getOrDefault("Rail freight", 0.0);
        // ...and the power plants' (PFR1): the railway bills their fuel's railed part on the same line, and the haul its trucks' part on "Haulage".
        railBilled += plantsLine(b, "Rail freight");
        report("...and the railway's own bill is a separate line, \"Rail freight\", so the two are not mistaken for each other",
                railBilled > 0 && near(railBilled, fr.getHaulageBilled(), 1e-9) && h.getBill() > 0 && near(sum(b), h.getBill(), 1e-9)
                        && near(fr.statement().otherRevenue, railBilled + h.getBill(), 1e-9),
                String.format("rail %,.4fk, trucks %,.4fk", railBilled, h.getBill()));
        report("...and the power plants' fuel is in those lines (PFR1): the utility was billed a \"Haulage\" line this month, a part of the trucks' bill",
                plantsLine(b, Haulage.BILLED_AS) > 0 && plantsLine(b, Haulage.BILLED_AS) < h.getBill(),
                String.format("%,.4fk of %,.4fk, rail %,.4fk", plantsLine(b, Haulage.BILLED_AS), h.getBill(), plantsLine(b, "Rail freight")));

        // ---- the sea ----
        Game c2 = played("haulagecheck-sea", 14);
        quietly(() -> lay(c2, "Bulk Terminal", 1));
        quietly(() -> { for (int i = 0; i < 3; i++) c2.toggleNextMonth(); });
        Freight fs = c2.getSectors().freight();
        Sector plantSea = c2.getSectors().heavyIndustry();
        double sea = c2.getPorts().seaShareOf(Good.IRON, fs.getCarried()[Traffic.BULK.ordinal()]);
        double railed = fs.railShareInForce(Good.IRON);
        assertTrue("fixture: the ore goes by sea and not by rail", sea > 0 && same(railed, 0) && c2.getPorts().anyAtSea());
        double ti = Good.IRON.tonnesPerUnit();
        double fullTruck = ti * (plantSea.unitsBoughtLocal(Good.IRON) + plantSea.unitsImported(Good.IRON) + plantSea.unitsExported(Good.IRON));
        report("a share carried by sea alone relieves nothing: the landed ore is a full truck tonne from the quay to the door",
                plantSea.unitsImported(Good.IRON) > 0 && near(Haulage.legTonnes(plantSea, Good.IRON, railed), fullTruck, 1e-12),
                String.format("%.0f%% by sea, %,.0f t of truck tonnes for the ore", sea * 100, fullTruck));
        Pred ps = predict(c2);
        double others = 0;
        for (Good g : new Good[] { Good.THERMAL_COAL, Good.PELLETS }) {
            others += g.tonnesPerUnit() * (plantSea.unitsBoughtLocal(g) + (plantSea.unitsImported(g) + plantSea.unitsExported(g)) * (1 - RELIEF * fs.railShareInForce(g)));
        }
        double wantSea = (fullTruck + others) * ps.f(plantSea) * ps.quote;
        quietly(c2::toggleNextMonth);
        report("...and the bill agrees: the plant pays its whole tonnage at the quote, the sea having shortened nothing inside the city",
                near(line(plantSea), wantSea, 1e-9) && near(line(plantSea), ps.bill(plantSea), 1e-9) && line(plantSea) > 0,
                String.format("%,.0f t of legs, x%.4f x D$%.5fk = %,.4fk against %,.4fk billed", fullTruck + others, ps.f(plantSea), ps.quote, wantSea, line(plantSea)));
    }

    /* ================================================================
       9. THE DEPOT
       ================================================================ */

    static void depot() {
        System.out.println("\n--- 9. the depot: ordered past the room by DEPOT_ORDER_MARGIN of one, not before; the drivers follow the trucks ---");
        GameFiles files = GameFiles.scratch("haulagecheck-depot");
        Game g = played(files, 16);
        Freight fr = g.getSectors().freight();
        Haulage h = fr.haulage();
        BuildingManager bm = g.getBuildingManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        BuildingsTemplate depot = bm.getTemplateByName("Truck Depot");
        double room = depot.getTruckRoom(), margin = Haulage.DEPOT_ORDER_MARGIN * room;
        assertTrue("fixture: the fleet is known, no depot stands or is being built, and the margin is a fraction of a depot's room",
                same(h.depotRoom(), 0) && bm.countByName("Truck Depot") == 0 && h.trucks() > 0 && margin > 0 && margin < room);

        // ---- no depot stands: the threshold is the margin itself ----
        fr.setPantry(Good.TRUCKS, margin - 1);
        BusinessInvestment.Decision within = fr.plan(plans, g);
        report("trucks inside the margin of a depot's room: none is ordered",
                h.depotToOrder() == null && !(within.build && within.template != null && within.template.getTruckRoom() > 0),
                String.format("%.0f trucks, room 0, margin %.0f: %s", margin - 1, margin, within.build ? within.template.getName() : within.reason));
        fr.setPantry(Good.TRUCKS, margin);
        report("...and exactly at the margin still none (it has to be passed)",
                h.depotToOrder() == null, String.format("%.0f trucks", margin));
        fr.setPantry(Good.TRUCKS, margin + 1);
        BusinessInvestment.Decision past = fr.plan(plans, g);
        report("trucks past it: the plan orders a Truck Depot - or says the staff or the ground are why not",
                h.depotToOrder() == depot
                        && (past.build ? past.template == depot && past.quantity == 1
                            : past.reason != null && (past.reason.contains(depot.getName()) || past.landBlocked)),
                String.format("%.0f trucks: %s", margin + 1, past.build ? "orders a " + past.template.getName() : past.reason));

        // ---- a depot stands: the margin is past its room ----
        quietly(() -> lay(g, "Truck Depot", 1));
        fr.setPantry(Good.TRUCKS, room + margin - 1);
        BusinessInvestment.Decision within2 = fr.plan(plans, g);
        report("with a depot standing the margin is counted from its room: trucks short of room + margin order nothing",
                same(h.depotRoom(), room) && h.depotToOrder() == null && !(within2.build && within2.template != null && within2.template.getTruckRoom() > 0),
                String.format("%.0f trucks, room %.0f", room + margin - 1, h.depotRoom()));
        fr.setPantry(Good.TRUCKS, room + margin + 1);
        BusinessInvestment.Decision past2 = fr.plan(plans, g);
        report("...and past it another is ordered, or the reason is the staff or the ground",
                h.depotToOrder() == depot
                        && (past2.build ? past2.template == depot : past2.reason != null && (past2.reason.contains(depot.getName()) || past2.landBlocked)),
                String.format("%.0f trucks: %s", room + margin + 1, past2.build ? "orders a " + past2.template.getName() : past2.reason));

        // ---- the drivers follow the trucks ----
        System.out.println("\n--- ...and the drivers follow the trucks: a depot keeping fewer than its room offers fewer posts ---");
        int di = JobType.DIPLOMA.ordinal();
        double[] rates = g.getEconomyManager().getWageRates();
        long raw = bm.getJobArrayBySector(fr.key())[di];
        assertTrue("fixture: a depot stands, with driver posts at a wage, in a city that counts posts", raw >= depot.getJobs(JobType.DIPLOMA) && rates[di] > 0);

        // The room full: every post is offered.
        fr.setPantry(Good.TRUCKS, room * 1.5);
        h.strikeDrivers();
        fr.updateWages(rates, fr.postsPerTier());
        long[] fullOffered = bm.getPostsOfferedBySector(fr.key());
        long withheldFull = bm.getTotalJobsAtEveryPost(JobType.DIPLOMA) - bm.getTotalJobs(JobType.DIPLOMA);
        double payFull = fr.getPayrollAtFullStaffing();
        boolean everyTier = true;
        for (JobType t : JobType.values()) everyTier &= fullOffered[t.ordinal()] == bm.getJobArrayBySector(fr.key())[t.ordinal()];
        report("with the room full, every post is offered, in every tier",
                everyTier && same(h.offeredShare(JobType.DIPLOMA), 1) && fullOffered[di] == raw,
                String.format("%d of %d DIPLOMA posts", fullOffered[di], raw));

        double trucks = 30.7;
        fr.setPantry(Good.TRUCKS, trucks);
        h.strikeDrivers();
        double idle = Math.floor(room - trucks) * Haulage.DRIVERS_A_TRUCK;
        fr.updateWages(rates, fr.postsPerTier());
        long[] offered = bm.getPostsOfferedBySector(fr.key());
        long withheld = bm.getTotalJobsAtEveryPost(JobType.DIPLOMA) - bm.getTotalJobs(JobType.DIPLOMA);
        double pay = fr.getPayrollAtFullStaffing();
        report("a depot keeping fewer trucks than its room: the DIPLOMA posts offered are its posts less a driver for each empty place",
                idle > 0 && offered[di] == raw - (long) idle && offered[di] < raw,
                String.format("%.1f trucks in a room of %.0f: %d of %d posts offered (%.0f drivers laid off)", trucks, room, offered[di], raw, idle));
        boolean others = true;
        for (JobType t : JobType.values()) if (t != JobType.DIPLOMA) others &= offered[t.ordinal()] == bm.getJobArrayBySector(fr.key())[t.ordinal()];
        report("...the mechanics and every other tier are offered whole",
                others && same(h.offeredShare(JobType.COLLEGE_ENGINEERING), 1) && h.offeredShare(JobType.DIPLOMA) < 1,
                String.format("DIPLOMA share %.4f", h.offeredShare(JobType.DIPLOMA)));
        report("...the city's job count withholds the same number the sector does not offer",
                withheld - withheldFull == (long) idle,
                String.format("%d withheld against %d with the room full: %.0f", withheld, withheldFull, idle));
        double want = 0;
        for (JobType t : JobType.values()) want += rates[t.ordinal()] * offered[t.ordinal()];
        report("...and Freight's wage bill pays the posts offered and no more: its DIPLOMA wages are the wage a post times the posts offered",
                near(pay, want, 1e-9) && near(payFull - pay, rates[di] * idle, 1e-9) && pay < payFull,
                String.format("%,.4fk against %,.4fk with the room full (a post is D$%.4fk x %.0f)", pay, payFull, rates[di], idle));

        // Nothing to drive: all the depot's places empty, and no more posts laid off than there are.
        fr.setPantry(Good.TRUCKS, 0);
        h.strikeDrivers();
        long[] none = bm.getPostsOfferedBySector(fr.key());
        int mech = JobType.COLLEGE_ENGINEERING.ordinal();
        report("...and with no trucks at all the drivers are all laid off and not a post more: the mechanics' posts stand",
                none[di] == raw - (long) (Math.floor(room) * Haulage.DRIVERS_A_TRUCK) && none[di] >= 0
                        && none[mech] == bm.getJobArrayBySector(fr.key())[mech],
                String.format("%d of %d posts", none[di], raw));

        // ---- and the share crosses a save ----
        fr.setPantry(Good.TRUCKS, trucks);
        h.strikeDrivers();
        quietly(() -> g.saveGame(10));
        Game twin = new Game(files);
        quietly(() -> twin.loadGameSave(10));
        Freight frTwin = twin.getSectors().freight();
        long[] twinOffered = twin.getBuildingManager().getPostsOfferedBySector(frTwin.key());
        report("a reloaded city offers the posts the live one did (the drivers' share is saved)",
                same(frTwin.haulage().offeredShare(JobType.DIPLOMA), h.offeredShare(JobType.DIPLOMA))
                        && twinOffered[di] == bm.getPostsOfferedBySector(fr.key())[di] && twinOffered[di] < raw,
                String.format("%d v %d posts", twinOffered[di], bm.getPostsOfferedBySector(fr.key())[di]));
    }

    /* ================================================================
       10. THE WEIGHING
       ================================================================ */

    static void weighing() {
        System.out.println("\n--- 10. the weighing: a works is weighed with its legs at the quote and vans for its goods only ---");
        // ...on the goods' literals (base()): the plant buys the mines' ore at home and lands the rest every month, which these figures read
        Game b = played(GameFiles.scratch("haulagecheck-weigh"), 14, true, true);
        quietly(() -> lay(b, "Rail Spur", 1));
        quietly(() -> { for (int i = 0; i < 4; i++) b.toggleNextMonth(); });
        Freight fr = b.getSectors().freight();
        Haulage h = fr.haulage();
        Markets markets = b.getMarkets();
        BuildingManager bm = b.getBuildingManager();
        BuildingsTemplate pt = bm.getTemplate(HeavyIndustry.PELLETISING_PLANT), im = bm.getTemplate(Mining.IRON_MINE);

        // THE NEED, WITH A RAILWAY: struck at a haul, the siding's relief is in it (the railed part of an import is a quarter truck).
        haul(b);
        double railedNeed = nameplate(b, true), unrailedNeed = nameplate(b, false);
        report("with a railway carrying, the need struck at a haul is the nameplate plant's legs less the siding's relief: nameplateNeed() = the brief's sum",
                fr.railShareInForce(Good.IRON) > 0 && near(h.getNeed(), h.nameplateNeed(b.getSectors()), 1e-12)
                        && near(h.getNeed(), railedNeed, 1e-9) && railedNeed < unrailedNeed,
                String.format("need %,.0f t railed against %,.0f t on roads alone (r %.3f)", h.getNeed(), unrailedNeed, fr.railShareInForce(Good.IRON)));
        report("...and the power plants' fuel is a part of it (PFR1): positive, and Haulage.plantsNeed()",
                plantsNeed(b, true) > 0 && near(plantsNeed(b, true), h.plantsNeed(), 1e-9) && plantsNeed(b, true) < railedNeed,
                String.format("%,.3f t of %,.0f t", plantsNeed(b, true), railedNeed));
        SpreadPlanner.Values v = SpreadPlanner.values(markets);
        Haulage.LegPrice p = h.legPrice();
        // The steady quote (the rule on the trucks worn), which a planner weighs a works at since the review: the quote charged
        // carries the fleet's growth (Haulage.getSteadyQuote()).
        double q = h.getSteadyQuote(), rate = .8;

        report("the Pelletising Plant keeps no vans and buys none: all its tonnes are bulk, vansFor() and fleetCapital() are zero",
                same(ProcessingSector.vansFor(pt), 0) && same(ProcessingSector.fleetCapital(pt, v), 0)
                        && same(ProcessingSector.fleetRunning(pt, v, rate), 0),
                String.format("%.0f vans, D$%.0fk of them", ProcessingSector.vansFor(pt), ProcessingSector.fleetCapital(pt, v)));

        // The legs' price of a good, from the shares struck at the haul run just above (the sectors' rows) and the railway's.
        boolean pricesRight = true;
        StringBuilder shown = new StringBuilder();
        for (Good g : new Good[] { Good.IRON, Good.THERMAL_COAL, Good.PELLETS }) {
            double r = fr.railShareInForce(g);
            double impShare = tradeShares(b, g)[0];
            double expShare = tradeShares(b, g)[1];
            double wantIn = q * (1 - RELIEF * r * impShare);
            double wantOut = q * expShare * (1 - RELIEF * r);
            pricesRight &= near(p.in(g), wantIn, 1e-12) && near(p.out(g), wantOut, 1e-12) && p.in(g) <= q && p.out(g) <= q;
            shown.append(String.format("%s in %.6f out %.6f (r %.3f, imp %.3f, exp %.3f); ", g.name(), p.in(g), p.out(g), r, impShare, expShare));
        }
        report("legPrice(): a received tonne costs the quote less the siding's RELIEF x r x the import share; a made one the export share of it",
                pricesRight && q > 0, String.format("quote %.6f: %s", q, shown));
        double r = fr.railShareInForce(Good.IRON);
        double ironExported = 0;
        for (Sector s : b.getSectors().all()) ironExported += s.unitsExported(Good.IRON);
        double impShare = tradeShares(b, Good.IRON)[0];
        report("a railed share lowers p.in() for an imported good by exactly RAIL_ROAD_RELIEF x r x the import share (of the quote)",
                r > 0 && impShare > 0 && impShare < 1 && near(q - p.in(Good.IRON), q * RELIEF * r * impShare, 1e-9) && p.in(Good.IRON) < q,
                String.format("r %.4f, %.1f%% imported: %.6f off %.6f", r, impShare * 100, q - p.in(Good.IRON), q));
        report("...and a GOODS tonne has no leg price at all",
                same(p.in(Good.CARS), 0) && same(p.out(Good.CARS), 0) && same(p.in(Good.VANS), 0) && same(p.out(Good.TRUCKS), 0), "");

        double legs = 0;
        for (Good g : pt.goodsUsed().keySet()) if (g.traffic() == Traffic.BULK) legs += pt.uses(g) * g.tonnesPerUnit() * p.in(g);
        for (Good g : pt.goodsMade().keySet()) if (g.traffic() == Traffic.BULK) legs += pt.makes(g) * g.tonnesPerUnit() * p.out(g);
        report("cityLegs() is its bulk inputs' tonnes x p.in() plus its outputs' x p.out(), at the rate",
                legs > 0 && near(ProcessingSector.cityLegs(pt, rate, p), legs * rate, 1e-12) && same(ProcessingSector.cityLegs(pt, 0, p), 0)
                        && same(ProcessingSector.cityLegs((BuildingsTemplate) null, rate, p), 0),
                String.format("D$%,.1fk a month at a rate of %.1f", ProcessingSector.cityLegs(pt, rate, p), rate));
        report("...and the plant's freight is its legs and nothing else: freightRunning() = fleetRunning() + cityLegs(), vans being nought",
                near(ProcessingSector.freightRunning(pt, v, rate, p), ProcessingSector.cityLegs(pt, rate, p), 1e-12),
                String.format("D$%,.1fk", ProcessingSector.freightRunning(pt, v, rate, p)));

        // An Iron Mine, weighed by the same freightRunning: its ore shipped is its leg, its diesel its vans'.
        Mining mining = b.getSectors().mining();
        double mineVans = 0;
        for (Good g : im.goodsUsed().keySet()) if (g.traffic() == Traffic.GOODS && g != Good.VANS && g != Good.TRUCKS) mineVans += im.uses(g) * g.tonnesPerUnit() / Sector.TONNES_PER_VAN;
        double mineLegs = 0;
        for (Good g : im.goodsMade().keySet()) if (g.traffic() == Traffic.BULK) mineLegs += im.makes(g) * g.tonnesPerUnit() * p.out(g);
        report("an Iron Mine whose ore all sells at home is weighed with vans for its diesel alone and no leg for its ore: its buyer pays it",
                near(ProcessingSector.vansFor(im), mineVans, 1e-12) && mineVans > 0 && same(ironExported, 0) && same(p.out(Good.IRON), 0)
                        && same(mineLegs, 0) && same(ProcessingSector.cityLegs(im, rate, p), 0),
                String.format("%.3f vans; %,.0f t of ore exported, ore leg D$%.4fk", ProcessingSector.vansFor(im), ironExported, mineLegs * rate));

        // ...and one that ships its ore abroad pays the leg of every tonne: a city of mines and no works.
        Game mg = played(GameFiles.scratch("haulagecheck-mines"), 10, false);
        Freight mf = mg.getSectors().freight();
        Haulage mh = mf.haulage();
        Mining miners = mg.getSectors().mining();
        Pred shipped = predict(mg);
        double shippedTonnes = Good.IRON.tonnesPerUnit() * miners.unitsExported(Good.IRON);
        quietly(mg::toggleNextMonth);
        report("a mine that ships its ore abroad is billed for the tonnes it shipped, at the share in force and the quote: the exporter pays",
                shippedTonnes > 0 && near(shipped.legs.getOrDefault(miners, 0.0), shippedTonnes, 1e-12) && line(miners) > 0
                        && near(line(miners), shippedTonnes * shipped.f(miners) * shipped.quote, 1e-9),
                String.format("%,.0f t shipped x %.4f x D$%.5fk = %,.4fk against %,.4fk billed", shippedTonnes, shipped.f(miners), shipped.quote,
                        shippedTonnes * shipped.f(miners) * shipped.quote, line(miners)));
        haul(mg);   // strikes the shares from the rows the toggled month left
        Haulage.LegPrice pm = mh.legPrice();
        double qm = mh.getSteadyQuote();   // the steady quote a planner weighs at (Haulage.getSteadyQuote())
        double exportedShare = tradeShares(mg, Good.IRON)[1];
        double oreLeg = im.makes(Good.IRON) * Good.IRON.tonnesPerUnit() * pm.out(Good.IRON);
        SpreadPlanner.Values vm = SpreadPlanner.values(mg.getMarkets());
        Mining mm = mg.getSectors().mining();
        report("...so an Iron Mine there is weighed with its ore's leg at the share the city exports, and its diesel's vans",
                exportedShare > .99 && near(pm.out(Good.IRON), qm * exportedShare, 1e-12) && oreLeg > 0
                        && near(ProcessingSector.cityLegs(im, rate, pm), oreLeg * rate, 1e-12)
                        && near(ProcessingSector.vansFor(im), mineVans, 1e-12),
                String.format("%.1f%% of ore exported: ore leg D$%,.2fk a month at a rate of %.1f, %.3f vans", exportedShare * 100,
                        oreLeg * rate, rate, ProcessingSector.vansFor(im)));
        report("...and the mining sector's own weighing agrees with the pure one, the leg in it and no truck in its capital",
                near(mm.freightRunning(im, rate), ProcessingSector.freightRunning(im, vm, rate, pm), 1e-12)
                        && near(mm.freightRunning(im, rate), ProcessingSector.fleetRunning(im, vm, rate) + ProcessingSector.cityLegs(im, rate, pm), 1e-12)
                        && mm.freightRunning(im, rate) > ProcessingSector.fleetRunning(im, vm, rate)
                        && near(mm.fleetCapital(im), ProcessingSector.fleetCapital(im, vm), 1e-12),
                String.format("D$%,.2fk a month (vans' running D$%,.2fk), D$%,.2fk of vans", mm.freightRunning(im, rate),
                        ProcessingSector.fleetRunning(im, vm, rate), mm.fleetCapital(im)));
    }

    /* ================================================================
       11. THE DEAL (FR8)
       ================================================================ */

    /**
     * A played city whose trucks suffice, every sector with legs dealt a literal 1 and its standing demand noted: the town whose fleet
     * is full, before anything lands. A fleet of three times the need strikes it (the rows do not move between hauls by hand, so the
     * need is the same at every haul), and `standing` is what each sector was dealt at that haul, `standingTotal` their sum and the power plants' (`plants`, PFR1).
     */
    static final class Town {
        final GameFiles files;
        final Game game;
        final Freight fr;
        final Haulage h;
        final Map<String, Double> standing = new LinkedHashMap<>();
        /** The power plants' standing demand (PFR1), under Trade.CITY in the deal and apart from `standing`, which is the sectors': in `standingTotal` all the same. */
        double plants;
        double standingTotal;

        Town(String label) { this(label, false); }

        /**
         * ...with `bakery` an Industrial Bakery handed to the city before its first month (WN3, the world market): the sector with legs the
         * deal's save section counts a fourth of. At the literals' prices the investors raised a bakery of their own in the sixteen months, which
         * exported its bread and imported its crops (632 t carried); at the world's band for 2000 bread is dearer to import than to make and
         * they raised none, so only Retail, Heavy Industry and Restaurants carried anything (3 sectors with legs, 4 wanted).
         */
        Town(String label, boolean bakery) { this(label, bakery, null); }

        /**
         * ...with `held` a sector held out of the planner's hands through the sixteen months (CU2), so it stands no works at the haul. On the
         * chained world prices the investors raised a Manufacturing works of their own in them (2,462 t of standing need), and the growth
         * section's sector new at the haul was not new.
         */
        Town(String label, boolean bakery, String held) {
            files = GameFiles.scratch(label);
            Game built = base(files);
            if (held != null) built.getBusinessInvestment().holdSector(held);
            if (bakery) land(built, "Industrial Bakery", 1);
            quietly(() -> { for (int i = 0; i < 16; i++) built.toggleNextMonth(); });
            game = built;
            fr = game.getSectors().freight();
            h = fr.haulage();
            quietly(() -> game.setCashForTest(Founding.WEALTHY_CASH));
            strike(game, h.getNeed() / T * 3);
            for (Sector s : game.getSectors().all()) {
                double st = h.getStanding(s.key());
                if (st > 0) {
                    standing.put(s.key(), st);
                    standingTotal += st;
                }
            }
            // ...and the power plants' fuel (PFR1), dealt under Trade.CITY like a sector: what the fleet must cover to carry everyone what it was carried.
            plants = h.getStanding(Trade.CITY);
            standingTotal += plants;
        }
    }

    /** `count` more of a building, handed to the city finished and paid for from a fixture's cash (as base() builds its plant); whether it stood. */
    static boolean land(Game g, String building, int count) {
        Game.BuildResult[] result = new Game.BuildResult[1];
        quietly(() -> {
            g.setCashForTest(Founding.WEALTHY_CASH);
            result[0] = g.buildStack(g.getBuildingManager().getTemplateByName(building), count, true);
        });
        return result[0] == Game.BuildResult.SUCCESS;
    }

    /** The trucks that carry `tonnes` a month, and not an ulp short of it. */
    static double trucksFor(double tonnes) {
        double trucks = tonnes / T;
        while (trucks * T < tonnes) trucks = Math.nextUp(trucks);
        return trucks;
    }

    static void deal() {
        System.out.println("\n--- 11. the deal: the fleet's room dealt per sector, the newest demand last ---");

        /* ---- a. a giant works lands in a town whose fleet is full ---- */

        Town t = new Town("haulagecheck-deal", true);
        Game g = t.game;
        Freight fr = t.fr;
        Haulage h = t.h;
        Sector giant = g.getSectors().heavyIndustry();
        List<Sector> others = new ArrayList<>();
        Map<Sector, Double> needBefore = new LinkedHashMap<>();
        boolean everyoneWhole = true;
        for (Sector s : g.getSectors().all()) {
            if (s == fr || !(h.nameplateNeed(s) > 0)) continue;
            everyoneWhole &= same(h.getShare(s), 1) && near(h.getStanding(s.key()), h.nameplateNeed(s), 1e-9) && same(s.getHaulageRatio(), 1);
            needBefore.put(s, h.nameplateNeed(s));
            if (s != giant) others.add(s);
        }
        double giantStanding = t.standing.getOrDefault(giant.key(), 0.0);
        assertTrue("fixture: with the fleet full every sector with legs is dealt a literal 1 and its whole need is its standing demand, and there are others than the giant's",
                everyoneWhole && giantStanding > 0 && others.size() >= 2 && same(h.getShare(), 1) && same(h.getNewestShare(), 1) && same(h.getStandingShare(), 1));

        boolean landed = land(g, "Pelletising Plant", 3);
        boolean othersSame = true;
        for (Sector s : others) othersSame &= near(h.nameplateNeed(s), needBefore.get(s), 1e-12);
        double giantNeed = h.nameplateNeed(giant);
        assertTrue("fixture: the landing at least doubles the giant's own need and leaves every other sector's as it was",
                landed && giantNeed >= 2 * needBefore.get(giant) && othersSame);

        // THE FLEET AT EXACTLY THE STANDING TOTAL (and a part in a billion over it, so that the sum's last bit cannot cut a sector): the room for growth is nothing.
        strike(g, trucksFor(t.standingTotal * (1 + 1e-9)));
        double capacity = h.getCapacityInForce(), needNow = h.getNeed();
        report("a giant works lands in a town whose fleet is full: the city's share is the fleet over the whole need, the one share the old rule gave every sector",
                h.getShare() < 1 && capacity < needNow && near(h.getShare(), capacity / needNow, 1e-12) && near(capacity, t.standingTotal, 1e-6),
                String.format("%,.0f t of trucks over a need of %,.0f t (%,.0f t standing) -> %.6f", capacity, needNow, t.standingTotal, h.getShare()));
        double giantShare = h.getShare(giant);
        report("...but the giant's own sector alone is short: its share is what it was carried over what it now asks",
                giantShare < 1 && near(giantShare, giantStanding / giantNeed, 1e-6) && near(h.getStanding(giant.key()), giantStanding, 1e-6),
                String.format("%,.0f t carried before, %,.0f t asked now -> %.6f (the city's %.6f)", giantStanding, giantNeed, giantShare, h.getShare()));
        double oneShareRatio = Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h.getShare();
        boolean othersRun = true;
        StringBuilder spared = new StringBuilder();
        for (Sector s : others) {
            othersRun &= same(h.getShare(s), 1) && same(s.getHaulageRatio(), 1) && same(s.getFreightRatio(), s.getVanRatio());
            spared.append(String.format("%s %s; ", s.key(), s.getHaulageRatio()));
        }
        report("...every other sector's share is exactly what it was, a literal 1, and so is its haulage ratio: the one share would have slowed it",
                othersRun && oneShareRatio < 1 && oneShareRatio > Sector.MIN_VAN_RATE,
                String.format("%sthe one share would have run each at %.6f", spared, oneShareRatio));
        report("...and the giant's sector runs at MIN_VAN_RATE + (1 - MIN_VAN_RATE) x its own share",
                near(giant.getHaulageRatio(), Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * giantShare, 1e-12)
                        && giant.getHaulageRatio() < 1 && giant.getHaulageRatio() > Sector.MIN_VAN_RATE,
                String.format("%.6f at a share of %.6f", giant.getHaulageRatio(), giantShare));
        report("...the fleet covered what every sector was carried, so the whole shortfall is the newest demand's: the standing share is a literal 1",
                same(h.getStandingShare(), 1) && h.getNewestShare() >= 0 && h.getNewestShare() < 1e-6,
                String.format("standing share %s, the newest share %.3e", h.getStandingShare(), h.getNewestShare()));

        /* ---- e. it is saved (on the same town) ---- */

        System.out.println("\n--- ...and the deal is saved, and a reload deals the next haul as the live city does, to the bit ---");

        Map<String, Double> ex = new HashMap<>();
        h.save(ex);
        int shareKeys = 0, standingKeys = 0;
        boolean keysHold = ex.containsKey("haul.newestShare") && ex.containsKey("haul.standingShare")
                && same(ex.get("haul.newestShare"), h.getNewestShare()) && same(ex.get("haul.standingShare"), h.getStandingShare());
        for (String key : ex.keySet()) {
            if (key.startsWith("haul.share.")) shareKeys++;
            if (key.startsWith("haul.standing.")) standingKeys++;
        }
        boolean someShort = false;
        int withRoom = 0;
        for (Map.Entry<String, Double> e : h.sectorShares().entrySet()) {
            keysHold &= ex.containsKey("haul.share." + e.getKey()) && same(ex.get("haul.share." + e.getKey()), e.getValue());
            if (h.getStanding(e.getKey()) > 0) {
                withRoom++;
                keysHold &= ex.containsKey("haul.standing." + e.getKey()) && same(ex.get("haul.standing." + e.getKey()), h.getStanding(e.getKey()));
            }
            someShort |= e.getValue() < 1;
        }
        // THE POWER PLANTS ARE DEALT TOO (PFR1): their fuel's legs are in the need, so Trade.CITY has a share and a standing demand in the deal and in the save.
        assertTrue("fixture: the power plants' fuel was carried in this town, so Trade.CITY was dealt a share and a standing demand, and both are in the save",
                t.plants > 0 && h.sectorShares().containsKey(Trade.CITY) && same(h.getStanding(Trade.CITY), t.plants)
                        && ex.containsKey("haul.share." + Trade.CITY) && ex.containsKey("haul.standing." + Trade.CITY));
        report("the deal is saved: a share for every sector but Freight, a dealt tonnage for every one dealt any, the newest share and the standing share",
                keysHold && someShort && withRoom >= 4 && h.sectorShares().size() == g.getSectors().all().size() - 1 + 1   // ...and the plants' key
                        && shareKeys == h.sectorShares().size() && standingKeys == withRoom,
                String.format("%d sectors dealt, %d share keys and %d standing keys, one of them short", h.sectorShares().size(), shareKeys, standingKeys));
        Game fresh = base(GameFiles.scratch("haulagecheck-deal-fresh"));
        fresh.getSectors().freight().haulage().restore(ex);
        String restored = dealtUnlike(g, fresh);
        report("...and a fresh city restored from those keys has every sector's share and dealt tonnage, the newest and the standing share to the bit",
                restored.isEmpty() && fresh.getSectors().freight().haulage().getShare(giant) < 1,
                restored.isEmpty() ? String.format("the giant's sector at %.6f in both", giantShare) : restored);
        // An older save has none of these keys: the first month is dealt as the one share it ran at (no standing demand: all growth, alike).
        Map<String, Double> old = new HashMap<>(ex);
        old.keySet().removeIf(k -> k.startsWith("haul.share.") || k.startsWith("haul.standing.") || k.equals("haul.newestShare") || k.equals("haul.standingShare"));
        Haulage hOld = fresh.getSectors().freight().haulage();
        hOld.restore(old);
        report("...a save from before the deal has none of them: no sector dealt, and every sector reads the city's share it ran at",
                hOld.sectorShares().isEmpty() && same(hOld.getNewestShare(), hOld.getShare()) && same(hOld.getStandingShare(), 1)
                        && same(hOld.getShare(giant), hOld.getShare()) && same(hOld.getStanding(giant.key()), 0),
                String.format("city share %.6f, the giant's sector reads %.6f", hOld.getShare(), hOld.getShare(giant)));

        quietly(() -> g.saveGame(10));
        Game back = new Game(t.files);
        quietly(() -> back.loadGameSave(10));
        back.getForeignAccounts().pinRate(1.0);
        back.getWorldEconomy().pin();
        String loaded = dealtUnlike(g, back);
        report("a reloaded city has dealt every sector what the live city did: each one's share and standing demand, the newest and the standing share",
                loaded.isEmpty() && back.getSectors().freight().haulage().getShare(back.getSectors().heavyIndustry()) < 1
                        && same(back.getSectors().freight().haulage().getShare(), h.getShare()),
                loaded.isEmpty() ? String.format("%d sectors dealt, the giant's at %.6f", h.sectorShares().size(), giantShare) : loaded);
        quietly(() -> { g.toggleNextMonth(); back.toggleNextMonth(); });
        String next = dealtUnlike(g, back);
        report("...and the next haul on the reloaded city strikes the same shares and standing demands as on the live one, to the bit",
                next.isEmpty() && !h.sectorShares().isEmpty() && same(h.getBill(), back.getSectors().freight().haulage().getBill()),
                next.isEmpty() ? String.format("%d sectors dealt, city share %.6f, newest %.6f", h.sectorShares().size(), h.getShare(), h.getNewestShare()) : next);

        /* ---- b. the converse: the fleet has room ---- */

        System.out.println("\n--- ...and a town whose fleet has room for the landing leaves every sector whole ---");

        Town t2 = new Town("haulagecheck-deal-room");
        Game g2 = t2.game;
        Haulage h2 = t2.h;
        Sector giant2 = g2.getSectors().heavyIndustry();
        double giantBefore2 = h2.nameplateNeed(giant2);
        boolean landed2 = land(g2, "Pelletising Plant", 3);
        double wholeNeed = h2.nameplateNeed(g2.getSectors());
        assertTrue("fixture: the same landing at least doubles the giant's need, in a town that has a fleet for the whole of the new need",
                landed2 && h2.nameplateNeed(giant2) >= 2 * giantBefore2 && wholeNeed > t2.standingTotal);
        strike(g2, trucksFor(wholeNeed) * 1.05);
        boolean allOne = true, allRun = true;
        int dealt = 0;
        for (Sector s : g2.getSectors().all()) {
            if (s == t2.fr || !(h2.nameplateNeed(s) > 0)) continue;
            dealt++;
            allOne &= same(h2.getShare(s), 1) && near(h2.getStanding(s.key()), h2.nameplateNeed(s), 1e-9);
            allRun &= same(s.getHaulageRatio(), 1);
        }
        report("with the fleet at the whole of the new need or more, every sector is dealt a literal 1 and its whole need is carried",
                dealt >= 3 && allOne && same(h2.getShare(), 1) && same(h2.getNewestShare(), 1) && same(h2.getStandingShare(), 1)
                        && t2.plants > 0 && h2.sectorShares().containsKey(Trade.CITY) && same(h2.shareOf(Trade.CITY), 1)   // ...the power plants' (PFR1), dealt a whole 1 too
                        && h2.sectorShares().size() == g2.getSectors().all().size() - 1 + 1
                        && h2.sectorShares().values().stream().allMatch(v -> same(v, 1)),
                String.format("%d sectors dealt, %,.0f t of trucks over a need of %,.0f t", dealt, h2.getCapacityInForce(), h2.getNeed()));
        report("...and none is slowed: every sector's haulage ratio is a literal 1, the giant's too",
                allRun && same(giant2.getHaulageRatio(), 1) && same(giant2.getFreightRatio(), giant2.getVanRatio()),
                String.format("the giant's sector at %s", giant2.getHaulageRatio()));

        /* ---- c. the growth, pro rata, and the newest share ---- */

        System.out.println("\n--- ...the growth is served pro rata from what room is left, and a sector's first works is growth at the haul after it stands ---");

        Town t3 = new Town("haulagecheck-deal-growth", false, Sectors.MANUFACTURING);
        Game g3 = t3.game;
        Haulage h3 = t3.h;
        Sector heavy3 = g3.getSectors().heavyIndustry(), retail3 = g3.getSectors().retail(), works3 = g3.getSectors().manufacturing();
        boolean freshWorks = same(h3.getShare(works3), 1) && same(h3.getStanding(works3.key()), 0) && !(h3.nameplateNeed(works3) > 0);
        boolean landed3 = land(g3, "Pelletising Plant", 3) & land(g3, "Convenience Store", 40) & land(g3, "Fabrication Shop", 3);
        Sector[] growers = { heavy3, retail3, works3 };
        double growth = 0;
        boolean grows = true;
        StringBuilder growLine = new StringBuilder();
        for (Sector s : growers) {
            double was = t3.standing.getOrDefault(s.key(), 0.0), asks = h3.nameplateNeed(s);
            grows &= asks > was;
            growth += asks - was;
            growLine.append(String.format("%s %,.1f -> %,.1f t; ", s.key(), was, asks));
        }
        assertTrue("fixture: two sectors with plant standing grow, and a third that asked nothing at the last haul (dealt a whole 1) has its first works stand before this one: " + growLine,
                landed3 && freshWorks && grows && t3.standing.containsKey(heavy3.key()) && t3.standing.containsKey(retail3.key()) && growth > 0);
        double wanted = growth / 4;
        strike(g3, trucksFor(t3.standingTotal + wanted));
        double room = h3.getCapacityInForce() - t3.standingTotal, newest = h3.getNewestShare();
        report("the growth over what the sectors were carried is served pro rata from the room left: the newest share is the room over the growth",
                room > 0 && newest > 0 && newest < 1 && near(newest, room / growth, 1e-9) && near(newest, .25, 1e-6) && same(h3.getStandingShare(), 1),
                String.format("%,.1f t of room over %,.1f t of growth -> %.6f", room, growth, newest));
        boolean shareHolds = true;
        StringBuilder shareLine = new StringBuilder();
        for (Sector s : growers) {
            double was = t3.standing.getOrDefault(s.key(), 0.0), asks = h3.nameplateNeed(s);
            double want = (was + (asks - was) * newest) / asks;
            shareHolds &= h3.getShare(s) < 1 && near(h3.getShare(s), want, 1e-12) && near(h3.getStanding(s.key()), h3.getShare(s) * asks, 1e-12);
            shareLine.append(String.format("%s %.6f (want %.6f); ", s.key(), h3.getShare(s), want));
        }
        report("...and each growing sector's share is what it was carried plus the newest share of its growth, over what it now asks",
                shareHolds, shareLine.toString());
        report("...a sector new at the haul, carried nothing before, is dealt the newest share itself",
                h3.sectorShares().containsKey(works3.key()) && near(h3.getShare(works3), newest, 1e-12) && works3.getHaulageRatio() < 1,
                String.format("%s at %.6f against the newest %.6f", works3.key(), h3.getShare(works3), newest));
        report("...and only no sector at all (null) reads the city's share, while two sectors' own shares are their own",
                same(h3.getShare((Sector) null), h3.getShare()) && !same(h3.getShare(heavy3), h3.getShare(retail3)),
                String.format("heavy %.6f, retail %.6f, city %.6f", h3.getShare(heavy3), h3.getShare(retail3), h3.getShare()));
        // A SECTOR THAT ASKED NOTHING AT THE HAUL IS DEALT A WHOLE 1, and its first works standing after the haul waits for the next one,
        // as every growth waits a haul (the share is struck on the plant standing then); the next haul deals its legs as growth.
        Sector farms = g3.getSectors().agriculture();
        boolean farmsAskedNothing = same(h3.getShare(farms), 1) && same(h3.shareOf(farms.key()), 1) && same(h3.getStanding(farms.key()), 0)
                && !(h3.nameplateNeed(farms) > 0);
        boolean farmsLanded = farmsAskedNothing && land(g3, "Grain Farm", 3);
        report("a sector that asked nothing at the haul is dealt a whole 1, and its first works, standing after the haul, runs whole until the next",
                farmsLanded && farms.hasBulkLegs() && h3.nameplateNeed(farms) > 0 && same(h3.getShare(farms), 1) && same(farms.getHaulageRatio(), 1),
                String.format("%s reads %s with %,.1f t of legs standing, runs at %s", farms.key(), h3.getShare(farms), h3.nameplateNeed(farms), farms.getHaulageRatio()));
        strike(g3, trucksFor(t3.standingTotal + wanted));
        double newestNext = h3.getNewestShare();
        report("...and the next haul deals those legs as the newest demand: the farms' share is the newest share, and they run on it",
                h3.getShare(farms) < 1 && near(h3.getShare(farms), newestNext, 1e-12) && same(h3.getStanding(farms.key()), h3.getShare(farms) * h3.nameplateNeed(farms))
                        && near(farms.getHaulageRatio(), Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h3.getShare(farms), 1e-12),
                String.format("%s at %.6f against the newest %.6f, runs at %.6f", farms.key(), h3.getShare(farms), newestNext, farms.getHaulageRatio()));

        /* ---- d. standing demand the fleet cannot cover: the smallest first ---- */

        System.out.println("\n--- ...a fleet that cannot cover what the sectors were carried cuts the largest and leaves the smaller whole ---");

        Town t4 = new Town("haulagecheck-deal-short");
        Game g4 = t4.game;
        Haulage h4 = t4.h;
        String biggest = null;
        for (Map.Entry<String, Double> e : t4.standing.entrySet()) if (biggest == null || e.getValue() > t4.standing.get(biggest)) biggest = e.getKey();
        double biggestStanding = t4.standing.get(biggest);
        double shortBy = biggestStanding * .2;
        assertTrue("fixture: the town has smaller standing demands than its largest, and the shortfall is smaller than that largest",
                t4.standing.size() >= 3 && shortBy > 0 && shortBy < biggestStanding);
        strike(g4, trucksFor(t4.standingTotal - shortBy));
        double cover = h4.getCapacityInForce(), shortfall = t4.standingTotal - cover;
        Sector bigSector = g4.getSectors().byKey(biggest);
        // THE POWER PLANTS' FUEL COMES OFF THE TOP, WHOLE (PFR1; REV-PFR1 item 2): the sectors are dealt the room it leaves, so the standing share is the sectors' alone.
        double plantsTop = h4.plantsNeed(), sectorsStanding = t4.standingTotal - t4.plants;
        report("a fleet short of what the sectors were carried is a standing shortfall: the standing share is the room the power plants' fuel leaves over the sectors' standing demand",
                h4.getStandingShare() < 1 && plantsTop > 0 && near(plantsTop, t4.plants, 1e-9)
                        && near(h4.getStandingShare(), (cover - plantsTop) / sectorsStanding, 1e-9) && h4.getShare() < 1
                        && near(shortfall, shortBy, 1e-6) && same(h4.getNewestShare(), 0),
                String.format("%,.0f t of trucks less the plants' %,.0f t over %,.0f t standing -> %.6f (the city's share %.6f)", cover, plantsTop, sectorsStanding,
                        h4.getStandingShare(), h4.getShare()));
        boolean smallerWhole = true;
        StringBuilder small = new StringBuilder();
        for (String key : t4.standing.keySet()) {
            if (key.equals(biggest)) continue;
            Sector s = g4.getSectors().byKey(key);
            smallerWhole &= same(h4.getShare(s), 1) && same(s.getHaulageRatio(), 1);
            small.append(String.format("%s %s; ", key, h4.getShare(s)));
        }
        // ...the power plants' (PFR1) keeps its literal 1 whatever its size, served before any sector: no sector's haulage ratio to read, its share is.
        small.append(String.format("%s %s; ", Trade.CITY, h4.shareOf(Trade.CITY)));
        report("...the power plants' fuel first and whole, then the smallest standing demands first and whole: the plants and every sector but the largest keep a literal 1 and run at one",
                smallerWhole && t4.standing.size() >= 3 && t4.plants > 0 && same(h4.shareOf(Trade.CITY), 1) && same(h4.getStanding(Trade.CITY), plantsTop), small.toString());
        double cut = (biggestStanding - shortfall) / h4.nameplateNeed(bigSector);
        report("...and the largest is cut by the whole shortfall: its share is what it was carried less the shortfall, over what it asks",
                h4.getShare(bigSector) < 1 && near(h4.getShare(bigSector), cut, 1e-9) && near(h4.getStanding(biggest), biggestStanding - shortfall, 1e-9)
                        && near(bigSector.getHaulageRatio(), Sector.MIN_VAN_RATE + (1 - Sector.MIN_VAN_RATE) * h4.getShare(bigSector), 1e-12),
                String.format("%s %.6f of a need of %,.0f t (%,.0f t carried less %,.0f t)", biggest, h4.getShare(bigSector), h4.nameplateNeed(bigSector), biggestStanding, shortfall));
    }
}
