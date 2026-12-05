package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Policy › Zoning's figures (0.7.109, batch Z2): ZoningView, and the words
 * zoning puts on the screens it does not own - NEEDS YOU's GROUND row, the
 * build card's land gate, an order's quote - held to the model's own reads.
 *
 * WHY. The screens Z2 draws (ui/ZoningScreen) paint ZoningView's figures
 * and nothing else, so a figure the view worked out wrong is a figure the
 * player decides by. A bar whose parts did not add up to the dry ground, a
 * held ground that was not what the zone keeps from everyone else, a staged
 * zone whose "after" was not what the city reads once it is applied, or a
 * build card that refused a zoned sector's building the ground its own zone
 * holds would each be a screen that says one thing while the model does
 * another. Nothing in the default playtest sets a zone, so this is the
 * only place the screens' figures are played.
 *
 * What this has to prove:
 *   1. NOTHING SET: the four figures read nothing zoned, nothing held,
 *      nothing given up and the forest kept "none"; the bar is the built
 *      ground and the bare ground and open forest free for anyone, adding
 *      up to the dry ground; no zone has a row.
 *   2. THE HUB'S FIGURES ARE THE MODEL'S: zoned is the zones' sizes,
 *      held is what they hold, the price given up and the relief are
 *      PolicyPreview's, the forest kept is the protected and working forest.
 *   3. THE GROUND BAR adds up to the dry ground: each zone's used and held
 *      ground its own, the bare ground and open forest free for anyone
 *      LandManager.freeForAnyone(), the built ground the allocated less the
 *      zones' used, the working and protected forest the law's - and built
 *      past what the law keeps, still the dry ground, no part below nothing.
 *   4. A ZONE'S ROW is its zone: size, share, used, held, its price a
 *      square foot, its three rates and offsets (one dial, two doors: a
 *      move through the zone's door reads on its row and on Policy › Taxes),
 *      what each tax raised last month; a zone bigger than the free ground
 *      reads short.
 *   5. A SECTOR'S PAGE, STAGED, MOVES NOTHING, and applied reads as staged:
 *      what the zone holds, the ground free for anyone, what it carries
 *      and a plot at its price - for a new zone, a re-sized one and one
 *      taken off.
 *   6. THE FOREST LAW'S PAGE, the same: the three kinds, the wood kept
 *      standing for ever and the wood that may be cut.
 *   7. ZONING HAS A DECISION KIND OF ITS OWN: a zone set, re-priced or taken
 *      off and the law each record one ZONING line, nothing when nothing
 *      moves; a zone's tax row records TAX, being the sector's offset.
 *   8. THE WORDS ELSEWHERE: listed, NEEDS YOU's GROUND row names what the
 *      zones hold (not the homes' own zone); the build card's land gate and
 *      an order's quote count a zoned sector's zone, and an unzoned
 *      building's gate says what is zoned for others.
 *   9. WHAT IS BITING (FW8): a zone short of what it wants - one, or two
 *      sharing the free ground alike - raises the Policy hub's zoning flag,
 *      its figures the zones' rows and its words saying what it holds of
 *      what it wants, and none is free for anyone else; the hub's own list
 *      carries it, its door on Zoning; a zone the free ground covers, small
 *      or large, and no zone at all raise none; with no free ground the
 *      zone holds none of its want.
 *  10. ONE PALETTE FOR ZONES (ZT1): Policy > Zoning paints a zone in its
 *      sector's colour, the map's own (LandMap.zoneColour), for every sector
 *      of the registry; a zone's colour does not change when an earlier zone
 *      comes off; the map's legend and the screen give a zone the same
 *      colour; and no sector's colour is within ZONE_GROUND_APART of the
 *      ground the screen draws its zones against.
 *  11. ZONING MOVED IN (UX21 S7a): the build screen's zoned door opens the Land
 *      office's Zoning tab at the zone's page - the ground for more than one zone -
 *      under "Land office ›", and a new city leaves the office on Buy ground.
 *
 * Every fixture causes its condition.
 */
public class ZoningViewCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-104s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Money is in thousands, so this is a cent. */
    static final double CENT = 1e-5;

    static boolean near(double a, double b) { return Math.abs(a - b) <= CENT; }

    /** ...and two ground figures the same to a part in a billion of the larger, or of the dry ground they are cut from: one rounding, not a square foot. */
    static boolean same(double a, double b) { return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b))); }

    static boolean same(double a, double b, double whole) { return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.abs(whole)); }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /** ZoningCheck's orders: a small city with homes, shops, diners and works. */
    static final String[][] ORDERS = {
            { "House", "580" }, { "Convenience Store", "12" }, { "Diner", "2" }, { "Construction Depot", "6" },
            { "Coal Power Plant", "2" }, { "Water Treatment Plant", "2" }, { "Industrial Bakery", "3" },
            { "Commercial Bank", "1" }, { "Elementary School", "3" }, { "Walk-in Clinic", "3" }, { "Paved Road", "20" } };

    /** The ground the city is drawn to round the default world's founding site: ZoningCheck's land office's 80 km², forest and bare ground both. */
    static final double CITY_KM2 = 80;

    /** A played city, ZoningCheck's: the orders put up finished out of a Wealthy treasury, its ground drawn to CITY_KM2, then `months` played. */
    static Game city(Path root, String name, int months) {
        Game g = new Game(new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy")));
        quietly(() -> {
            g.run();
            // The premise is a zone's mechanics; zoning and a zone's tax rows (sections 4 and 7: the sector's own profit and sales offsets) are open
            // from the founding (OP1; from R0 to OP1 the fixture opened them, history's dates being 1924, 1916 and 1920).
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getGovernmentInvestor().spend(-2_000_000 * PriceLevel.FACTOR);
            g.getLandManager().setOwnedSqFt(LandManager.sqFt(CITY_KM2));
            g.getBusinessInvestment().holdSector(Sectors.AGRICULTURE);
            for (String[] w : ORDERS) {
                BuildingsTemplate t = LongPlaytest.template(g, w[0]);
                if (t != null) g.buildStack(t, Integer.parseInt(w[1]), true);
            }
            g.simulateMonths(months);
        });
        return g;
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("zoningviewcheck");

        Game g = city(root, "city", 12);
        LandManager land = g.getLandManager();
        out.printf("%n      the city: month %d, %,d people; %s dry, %s of it forest, %s built on%n",
                g.getMonth(), g.getPopulationManager().getPopulation(), LandManager.areaWords(land.getOwnedSqFt()),
                LandManager.areaWords(land.getForestSqFt()), LandManager.areaWords(land.getAllocatedSqFt()));
        nothingSet(g);
        zoned(g);
        theHubsFigures(g);
        theGroundBar(g);
        theRows(g);
        aSectorsPage(g);
        theForestLaw(g);
        theDecisionKind(g);
        theWordsElsewhere(g);
        whatIsBiting(g);
        onePalette(g);
        inTheLandOffice(g);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ 1. NOTHING SET ============================ */

    static void nothingSet(Game g) {
        out.println("\n--- 1. nothing set: nothing zoned, held or given up, the forest kept \"none\", the bar the built and the free ---");
        LandManager land = g.getLandManager();
        assertTrue("fixture: a played city with no zone and the law at 0 and 0, built on, with forest",
                g.getZoning().isEmpty() && land.getAllocatedSqFt() > 0 && land.getForestSqFt() > 0);
        ZoningView.Figures f = ZoningView.figures(g);
        assertTrue("the four: nothing zoned in no zone, nothing held, no price given up, no relief, no law",
                f.zonedSqFt() == 0 && f.zones() == 0 && f.heldSqFt() == 0 && f.priceGivenUp() == 0 && f.taxRelief() == 0
                && !f.lawSet() && f.keptSqFt() == 0 && f.drySqFt() == land.getOwnedSqFt());
        List<ZoningView.Part> bar = ZoningView.ground(g);
        assertTrue("the bar: the built ground is the allocated; the bare ground and open forest are free for anyone",
                ZoningView.total(bar, ZoningView.Kind.BUILT) == land.getAllocatedSqFt()
                && same(ZoningView.total(bar, ZoningView.Kind.BARE) + ZoningView.total(bar, ZoningView.Kind.OPEN),
                        land.freeForAnyone(), land.getOwnedSqFt())
                && ZoningView.total(bar, ZoningView.Kind.WORKING) == 0 && ZoningView.total(bar, ZoningView.Kind.PROTECTED) == 0);
        assertTrue("...and it adds up to the dry ground the city owns", same(ZoningView.total(bar), land.getOwnedSqFt()));
        assertTrue("no zone has a row, and the closer bar is the bare ground alone",
                ZoningView.zones(g).isEmpty() && ZoningView.closer(g).size() == 1
                && ZoningView.closer(g).get(0).kind() == ZoningView.Kind.BARE);
    }

    /** Two zones - Mining's a share at 40% of the going price, Restaurants' in km² for nothing, a Diner built in it - and a law. */
    static void zoned(Game g) {
        quietly(() -> {
            g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4);
            g.setZone(Sectors.RESTAURANTS, Zoning.Size.KM2, .5, 0);
            g.setForestLaw(.1, .25);
            g.getSectors().byKey(Sectors.RESTAURANTS).addCash(1_000_000);
            g.buildFor(g.getSectorInvestor(Sectors.RESTAURANTS), LongPlaytest.template(g, "Diner"), 1);
            g.toggleNextMonth();
        });
        out.printf("%n      zoned: Mining 2%% of the dry ground at 40%%, Restaurants 0.5 km² free, a Diner in it; "
                + "the law 10%% protected, 25%% kept%n");
    }

    /* ============================ 2. THE HUB'S FIGURES ============================ */

    static void theHubsFigures(Game g) {
        out.println("\n--- 2. the hub's four figures are the model's ---");
        LandManager land = g.getLandManager();
        Zoning z = g.getZoning();
        assertTrue("fixture: two zones, one with ground used in it and both holding ground, and a law",
                z.zones().size() == 2 && land.usedBy(Sectors.RESTAURANTS) > 0 && land.heldBy(Sectors.MINING) > 0
                && land.heldBy(Sectors.RESTAURANTS) > 0 && z.keptShare() == .25);
        ZoningView.Figures f = ZoningView.figures(g);
        double zoned = land.zoneSizeOf(Sectors.MINING) + land.zoneSizeOf(Sectors.RESTAURANTS);
        assertTrue("ZONED: the zones' sizes together, two of them, and their share of the dry ground",
                same(f.zonedSqFt(), zoned) && f.zones() == 2 && same(f.zonedShare(), zoned / land.getOwnedSqFt()));
        assertTrue("HELD FOR THEM: what the zones hold, LandManager.heldByZones()", f.heldSqFt() == land.heldByZones());
        PolicyPreview.ZoneAt mining = PolicyPreview.zoneAt(g, z, Sectors.MINING);
        PolicyPreview.ZoneAt diners = PolicyPreview.zoneAt(g, z, Sectors.RESTAURANTS);
        assertTrue("PRICE GIVEN UP: PolicyPreview's price given up and tax relief, summed over the zones",
                near(f.priceGivenUp(), mining.priceGivenUp() + diners.priceGivenUp())
                && near(f.taxRelief(), mining.taxRelief() + diners.taxRelief()) && f.priceGivenUp() > 0);
        assertTrue("FOREST KEPT: the protected and the working forest, the law's two shares",
                same(f.keptSqFt(), land.getProtectedForestSqFt() + land.getWorkingForestSqFt())
                && f.protectedSqFt() == land.getProtectedForestSqFt() && f.lawSet()
                && same(f.keptSqFt(), .25 * land.getForestSqFt()));
        out.printf("      zoned %s in %d zones, held %s, given up $%,.1fk, relief $%,.3fk a month, kept %s%n",
                LandManager.areaWords(f.zonedSqFt()), f.zones(), LandManager.areaWords(f.heldSqFt()), f.priceGivenUp(),
                f.taxRelief(), LandManager.areaWords(f.keptSqFt()));
    }

    /* ============================ 3. THE GROUND BAR ============================ */

    static void theGroundBar(Game g) {
        out.println("\n--- 3. the ground bar adds up to the dry ground, each part the model's ---");
        LandManager land = g.getLandManager();
        List<ZoningView.Part> bar = ZoningView.ground(g);
        double dry = land.getOwnedSqFt();
        assertTrue("its parts add up to the dry ground the city owns", same(ZoningView.total(bar), dry));
        boolean zones = true;
        for (ZoningView.Part p : bar) {
            if (p.kind() == ZoningView.Kind.USED) zones &= p.sqFt() == land.usedBy(p.sector());
            if (p.kind() == ZoningView.Kind.HELD) zones &= p.sqFt() == land.heldBy(p.sector());
        }
        assertTrue("each zone's used and held ground is its own, used before held, in the zones' order",
                zones && bar.get(1).kind() == ZoningView.Kind.USED && Sectors.MINING.equals(bar.get(1).sector())
                && bar.get(4).kind() == ZoningView.Kind.HELD && Sectors.RESTAURANTS.equals(bar.get(4).sector()));
        assertTrue("the built ground and the zones' used ground are the allocated",
                same(ZoningView.total(bar, ZoningView.Kind.BUILT) + ZoningView.total(bar, ZoningView.Kind.USED),
                        land.getAllocatedSqFt(), dry));
        assertTrue("the bare ground and the open forest free for anyone are freeForAnyone()",
                same(ZoningView.total(bar, ZoningView.Kind.BARE) + ZoningView.total(bar, ZoningView.Kind.OPEN),
                        land.freeForAnyone(), dry));
        assertTrue("...and the zones' held ground HELD FOR THEM", same(ZoningView.total(bar, ZoningView.Kind.HELD), land.heldByZones(), dry));
        assertTrue("the working and protected forest are the law's",
                same(ZoningView.total(bar, ZoningView.Kind.WORKING), land.getWorkingForestSqFt(), dry)
                && ZoningView.total(bar, ZoningView.Kind.PROTECTED) == land.getProtectedForestSqFt());
        List<ZoningView.Part> closer = ZoningView.closer(g);
        assertTrue("the closer bar: the zones' used and held ground and the bare ground free for anyone, no more",
                closer.size() == 5 && same(ZoningView.total(closer), ZoningView.total(bar, ZoningView.Kind.USED)
                        + ZoningView.total(bar, ZoningView.Kind.HELD) + ZoningView.total(bar, ZoningView.Kind.BARE), dry));
        for (ZoningView.Part p : bar) {
            out.printf("      %-10s %-12s %s%n", p.kind(), p.sector() == null ? "" : p.sector(), LandManager.areaWords(p.sqFt()));
        }
        // Built past what the law keeps, by hand: a city that built over its forest before the law was set.
        double allocated = land.getAllocatedSqFt(), kept = land.getProtectedForestSqFt() + land.getWorkingForestSqFt();
        land.setAllocatedSqFt(dry - .1 * kept);
        try {
            List<ZoningView.Part> over = ZoningView.ground(g);
            boolean none = true;
            for (ZoningView.Part p : over) none &= p.sqFt() >= 0;
            assertTrue("fixture: the city built over all but a tenth of the forest the law keeps", land.freeForAnyone() == 0
                    && land.heldByZones() == 0);
            assertTrue("built past what the law keeps, the bar still adds up to the dry ground, no part below nothing",
                    same(ZoningView.total(over), dry) && none);
            assertTrue("...the built ground the allocated, the law's forest only the tenth the built ground left, nothing free",
                    same(ZoningView.total(over, ZoningView.Kind.BUILT) + ZoningView.total(over, ZoningView.Kind.USED), dry - .1 * kept, dry)
                    && same(ZoningView.total(over, ZoningView.Kind.WORKING) + ZoningView.total(over, ZoningView.Kind.PROTECTED), .1 * kept, dry)
                    && ZoningView.total(over, ZoningView.Kind.BARE) + ZoningView.total(over, ZoningView.Kind.OPEN)
                            + ZoningView.total(over, ZoningView.Kind.HELD) == 0);
        } finally {
            land.setAllocatedSqFt(allocated);
        }
    }

    /* ============================ 4. THE ROWS ============================ */

    static void theRows(Game g) {
        out.println("\n--- 4. a zone's row is its zone, its taxes the sector's own ---");
        LandManager land = g.getLandManager();
        EconomyManager em = g.getEconomyManager();
        List<ZoningView.Row> rows = ZoningView.zones(g);
        assertTrue("a row a zone, in the zones' order", rows.size() == 2 && Sectors.MINING.equals(rows.get(0).sector())
                && Sectors.RESTAURANTS.equals(rows.get(1).sector()));
        ZoningView.Row mining = rows.get(0), diners = rows.get(1);
        assertTrue("its size as given and as ground, its share of the dry ground",
                mining.kind() == Zoning.Size.SHARE && mining.size() == .02 && same(mining.share(), .02)
                && diners.kind() == Zoning.Size.KM2 && same(diners.sizeSqFt(), LandManager.sqFt(.5))
                && same(diners.share(), LandManager.sqFt(.5) / land.getOwnedSqFt()));
        assertTrue("its used and held ground, and its price a square foot (groundPriceFor())",
                diners.usedSqFt() == land.usedBy(Sectors.RESTAURANTS) && diners.heldSqFt() == land.heldBy(Sectors.RESTAURANTS)
                && mining.pricePerSqFt() == land.groundPriceFor(Sectors.MINING) && diners.pricePerSqFt() == 0
                && same(mining.pricePerSqFt(), .4 * land.getPricePerSqFt()));
        boolean rates = true;
        for (ZoningView.Row r : rows) {
            for (Zoning.Tax t : Zoning.Tax.values()) rates &= r.rate()[t.ordinal()] == g.zoneTaxRate(r.sector(), t);
        }
        assertTrue("its three rates are the sector's (Game.zoneTaxRate())", rates);
        assertTrue("what each raised last month: the books' profit tax, the ledger's net sales tax, the property charged",
                diners.paid()[0] == g.getSectorBooks().get(Sectors.RESTAURANTS).tax()
                && diners.paid()[1] == em.getSalesTaxLedger().getNet(Sectors.RESTAURANTS)
                && diners.paid()[2] == em.getPropertyTaxCharged(Sectors.RESTAURANTS));
        quietly(() -> g.setZoneTax(Sectors.RESTAURANTS, Zoning.Tax.SALES, -.02));
        ZoningView.Row moved = ZoningView.row(g, Sectors.RESTAURANTS);
        TaxPolicy p = em.getTaxPolicy();
        assertTrue("one dial, two doors: a move through the zone's door reads on its row and is Policy › Taxes' offset",
                moved.offset()[1] == -.02 && p.getSalesOffset(Sectors.RESTAURANTS) == -.02
                && moved.rate()[1] == p.effectiveSalesRate(Sectors.RESTAURANTS));
        quietly(() -> g.setZoneTax(Sectors.RESTAURANTS, Zoning.Tax.SALES, 0));
        assertTrue("neither zone is short while the free ground covers both", !mining.isShort() && !diners.isShort());
        Zoning big = ZoningView.with(g.getZoning(), Sectors.MANUFACTURING, Zoning.Size.SHARE, 1, 1);
        double held = land.heldUnder(big, Sectors.MANUFACTURING);
        assertTrue("fixture: a zone of all the dry ground holds less than it wants", held < land.getOwnedSqFt());
        quietly(() -> g.setZone(Sectors.MANUFACTURING, Zoning.Size.SHARE, 1, 1));
        ZoningView.Row whole = ZoningView.row(g, Sectors.MANUFACTURING);
        assertTrue("...and its row reads short, holding what is free (Z10)", whole.isShort() && whole.heldSqFt() == land.heldBy(Sectors.MANUFACTURING));
        quietly(() -> g.removeZone(Sectors.MANUFACTURING));
        assertTrue("a sector with no zone has no row", ZoningView.row(g, Sectors.MANUFACTURING) == null);
    }

    /* ============================ 5. A SECTOR'S PAGE ============================ */

    static boolean samePage(ZoningView.Page a, ZoningView.Page b) {
        return same(a.zone().heldSqFt(), b.zone().heldSqFt()) && same(a.freeForAnyone(), b.freeForAnyone())
                && same(a.zone().sizeSqFt(), b.zone().sizeSqFt()) && a.carries() == b.carries()
                && near(a.plotAtZone(), b.plotAtZone()) && near(a.zone().priceGivenUp(), b.zone().priceGivenUp())
                && near(a.zone().heldAtGoingPrice(), b.zone().heldAtGoingPrice());
    }

    static void aSectorsPage(Game g) {
        out.println("\n--- 5. a sector's page: staged it moves nothing, applied it reads as staged ---");
        LandManager land = g.getLandManager();
        double anyone = land.freeForAnyone(), mining = land.heldBy(Sectors.MINING);
        int decisions = g.getDecisions().size();

        // A new zone: Retail, 1 km² at half the going price.
        Zoning staged = ZoningView.with(g.getZoning(), Sectors.RETAIL, Zoning.Size.KM2, 1, .5);
        ZoningView.Page before = ZoningView.page(g, g.getZoning(), Sectors.RETAIL);
        ZoningView.Page after = ZoningView.page(g, staged, Sectors.RETAIL);
        assertTrue("staged, the city is untouched: no Retail zone, the ground free for anyone and Mining's held as they were, no decision",
                g.getZoning().zone(Sectors.RETAIL) == null && land.freeForAnyone() == anyone
                && land.heldBy(Sectors.MINING) == mining && g.getDecisions().size() == decisions);
        BuildingsTemplate plot = ZoningView.plotOf(g, Sectors.RETAIL);
        assertTrue("before, no zone: it holds nothing and carries nothing, and a plot pays the going price",
                before.zone().heldSqFt() == 0 && before.carries() == 0 && near(before.plotAtZone(), before.plotAtGoing()));
        assertTrue("after: it holds the km² (the free ground covers it), the ground free for anyone falls by as much",
                same(after.zone().heldSqFt(), LandManager.sqFt(1)) && same(after.freeForAnyone(), anyone - LandManager.sqFt(1), anyone));
        // The plot the sector builds most of, by ground standing and on site: a Convenience Store in this city until BA1
        // (2026-11-02), whose shops now order a Small Grocery Store in the months the sections above play, its 40,000 ft²
        // on site past the six stores' 30,000.
        BuildingManager pbm = g.getBuildingManager();
        double plotGround = -1, mostGround = 0;
        for (BuildingsTemplate t : pbm.getTemplatesBySector(Sectors.RETAIL)) {
            BuildingsStacks st = pbm.getStack(t);
            double ground = st == null ? 0 : t.getLandSqFt() * (st.getQuantity() + st.getUnderConstruction());
            mostGround = Math.max(mostGround, ground);
            if (t == plot) plotGround = ground;
        }
        out.printf("   the plot: %s, %,.0f ft² of the sector's ground standing and on site%n", plot == null ? "none" : plot.getName(), plotGround);
        assertTrue("...it carries as many of the plot the sector builds most of as fit, and a plot pays half",
                plot != null && mostGround > 0 && plotGround == mostGround
                && after.carries() == (long) Math.floor(LandManager.sqFt(1) / plot.getLandSqFt() + 1e-9)
                && near(after.plotAtZone(), after.plotAtGoing() / 2));
        quietly(() -> g.setZone(Sectors.RETAIL, Zoning.Size.KM2, 1, .5));
        assertTrue("applied, the city reads what was staged", samePage(after, ZoningView.page(g, g.getZoning(), Sectors.RETAIL)));

        // Re-sized and re-priced: Mining to 3% at nothing.
        Zoning resized = ZoningView.with(g.getZoning(), Sectors.MINING, Zoning.Size.SHARE, .03, 0);
        ZoningView.Page staged2 = ZoningView.page(g, resized, Sectors.MINING);
        assertTrue("a zone re-sized and re-priced, staged, keeps what it has used",
                staged2.zone().usedSqFt() == land.usedBy(Sectors.MINING) && staged2.zone().priceShare() == 0
                && staged2.plotAtZone() == 0);
        quietly(() -> g.setZone(Sectors.MINING, Zoning.Size.SHARE, .03, 0));
        assertTrue("...and applied reads as staged", samePage(staged2, ZoningView.page(g, g.getZoning(), Sectors.MINING)));

        // Taken off.
        Zoning off = ZoningView.without(g.getZoning(), Sectors.RETAIL);
        ZoningView.Page gone = ZoningView.page(g, off, Sectors.RETAIL);
        assertTrue("taken off, staged: it holds nothing, and its ground is free for anyone again",
                gone.zone().heldSqFt() == 0 && same(gone.freeForAnyone(), land.freeForAnyone() + land.heldBy(Sectors.RETAIL), anyone));
        quietly(() -> g.removeZone(Sectors.RETAIL));
        assertTrue("...and applied reads as staged", samePage(gone, ZoningView.page(g, g.getZoning(), Sectors.RETAIL)));
        quietly(() -> g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4));
    }

    /* ============================ 6. THE FOREST LAW ============================ */

    static void theForestLaw(Game g) {
        out.println("\n--- 6. the forest law's page: staged it moves nothing, applied it reads as staged ---");
        LandManager land = g.getLandManager();
        double cuttable = land.cuttableForest(), protectedWood = land.getProtectedWood();
        ZoningView.Forest now = ZoningView.forest(g, g.getZoning());
        assertTrue("at the city's own law the page is the model's: the three kinds, the wood kept and the wood that may be cut",
                now.at().protectedSqFt() == land.getProtectedForestSqFt() && now.at().workingSqFt() == land.getWorkingForestSqFt()
                && now.at().openSqFt() == land.getOpenForestSqFt() && same(now.at().cuttableWood(), cuttable)
                && same(now.at().protectedWood(), protectedWood) && now.standingM3() == land.getRemaining(Resource.FOREST));
        // Kept under protected: the model's clamp lifts it.
        Zoning staged = ZoningView.withLaw(g.getZoning(), .4, .3);
        ZoningView.Forest after = ZoningView.forest(g, staged);
        assertTrue("staged 40% protected and 30% kept, the kept is the protected (the model's clamp), and nothing in the city moves",
                staged.keptShare() == .4 && g.getZoning().protectedShare() == .1 && land.cuttableForest() == cuttable
                && same(after.at().protectedSqFt(), .4 * land.getForestSqFt()) && after.at().workingSqFt() == 0);
        assertTrue("...more wood kept standing for ever, less that may be cut, less forest a building may take",
                after.at().protectedWood() > now.at().protectedWood() && after.at().cuttableWood() < now.at().cuttableWood()
                && after.at().openSqFt() < now.at().openSqFt());
        quietly(() -> g.setForestLaw(.4, .3));
        ZoningView.Forest applied = ZoningView.forest(g, g.getZoning());
        assertTrue("applied, the city reads what was staged",
                same(applied.at().protectedSqFt(), after.at().protectedSqFt()) && same(applied.at().openSqFt(), after.at().openSqFt())
                && same(applied.at().cuttableWood(), after.at().cuttableWood()) && same(applied.at().freeForAnyone(), after.at().freeForAnyone())
                && same(land.cuttableForest(), after.at().cuttableWood()));
        out.printf("      at 40%%: %s protected, %s open, %,.0f m³ kept standing, %,.0f m³ may be cut%n",
                LandManager.areaWords(applied.at().protectedSqFt()), LandManager.areaWords(applied.at().openSqFt()),
                applied.at().protectedWood(), applied.at().cuttableWood());
        quietly(() -> g.setForestLaw(.1, .25));
    }

    /* ============================ 7. THE DECISION KIND ============================ */

    /** The hand, then exactly one new entry of this kind. */
    static boolean records(Game g, String kind, Runnable hand) {
        DecisionLog log = g.getDecisions();
        int before = log.size();
        quietly(hand);
        return log.size() == before + 1 && kind.equals(log.last().kind());
    }

    static void theDecisionKind(Game g) {
        out.println("\n--- 7. zoning has a decision kind of its own ---");
        assertTrue("a zone set: one ZONING line", records(g, DecisionLog.ZONING,
                () -> g.setZone(Sectors.RETAIL, Zoning.Size.SHARE, .01, 1)));
        assertTrue("...re-priced: one ZONING line", records(g, DecisionLog.ZONING,
                () -> g.setZone(Sectors.RETAIL, Zoning.Size.SHARE, .01, .5)));
        DecisionLog log = g.getDecisions();
        int before = log.size();
        quietly(() -> g.setZone(Sectors.RETAIL, Zoning.Size.SHARE, .01, .5));
        assertTrue("...set to what it already is: nothing", log.size() == before);
        assertTrue("...taken off: one ZONING line", records(g, DecisionLog.ZONING, () -> g.removeZone(Sectors.RETAIL)));
        assertTrue("the forest law: one ZONING line", records(g, DecisionLog.ZONING, () -> g.setForestLaw(.2, .25)));
        assertTrue("a zone's tax row: one TAX line - the sector's own offset, as Policy › Taxes logs it",
                records(g, DecisionLog.TAX, () -> g.setZoneTax(Sectors.MINING, Zoning.Tax.PROFIT, .01)));
        quietly(() -> { g.setZoneTax(Sectors.MINING, Zoning.Tax.PROFIT, 0); g.setForestLaw(.1, .25); });
    }

    /* ============================ 8. THE WORDS ELSEWHERE ============================ */

    static void theWordsElsewhere(Game g) {
        out.println("\n--- 8. the words elsewhere: NEEDS YOU's GROUND row, the build card's land gate, an order's quote ---");
        LandManager land = g.getLandManager();
        double allocated = land.getAllocatedSqFt();
        CityNeeds.Need roomy = CityNeeds.ground(g, CityNeeds.PLAIN);
        assertTrue("with room to build the GROUND row is not listed and names no zone",
                roomy.level() == 0 && !roomy.reading().contains("zone"));
        // Ground set by hand: a block and a half free, short of what the two zones want.
        double free = 1.5 * LandManager.BLOCK_SQ_FT;
        land.setAllocatedSqFt(land.getOwnedSqFt() - .25 * land.getForestSqFt() - free);
        try {
            assertTrue("fixture: the zones hold all the free ground, so none is free for anyone",
                    same(land.heldByZones(), free) && land.freeForAnyone() < 1e-6 * free);
            CityNeeds.Need row = CityNeeds.ground(g, CityNeeds.PLAIN);
            assertTrue("listed, the GROUND row names what the zones hold: \"" + row.reading() + "\"",
                    row.level() == 2 && row.reading().endsWith("2 zones hold " + LandManager.areaWords(land.heldByZones())));
            BuildingsTemplate diner = LongPlaytest.template(g, "Diner"), store = LongPlaytest.template(g, "Convenience Store");
            BuildCard.Appraisal zoned = BuildCard.appraise(g, diner);
            assertTrue("fixture: a Diner's plot fits in what Restaurants' zone holds, and is more than is free for anyone",
                    diner.getLandSqFt() <= land.heldBy(Sectors.RESTAURANTS) && diner.getLandSqFt() > land.freeForAnyone());
            assertTrue("the build card's land gate counts the zone: a Diner passes it", zoned.at(BuildCard.GateKind.LAND) == BuildCard.Mark.PASS);
            assertTrue("...an order's quote reads the ground its sector may build on, freeFor()",
                    g.quoteBuild(diner, 1).landFree == land.freeFor(Sectors.RESTAURANTS)
                    && BuildCard.of(g, diner, null).landFree() == land.freeFor(Sectors.RESTAURANTS));
            BuildCard.Appraisal shop = BuildCard.appraise(g, store);
            BuildCard.Gate gate = null;
            for (BuildCard.GateMark m : shop.gates()) if (m.kind() == BuildCard.GateKind.LAND) gate = m.failure();
            assertTrue("an unzoned shop fails it, and its gate says what is zoned for others: \"" + (gate == null ? "" : gate.why()) + "\"",
                    gate != null && BusinessInvestment.zonedForOthersWords(land.heldByZones()).equals(gate.why()));
            quietly(() -> {
                g.removeZone(Sectors.MINING);
                g.removeZone(Sectors.RESTAURANTS);
                g.setZone(Sectors.REAL_ESTATE, Zoning.Size.KM2, 1, 1);
            });
            CityNeeds.Need homes = CityNeeds.ground(g, CityNeeds.PLAIN);
            assertTrue("the homes' own zone is not named: the GROUND row says only what is free",
                    homes.level() == 2 && !homes.reading().contains("zone") && land.heldBy(Sectors.REAL_ESTATE) > 0);
            BuildCard.Appraisal alone = BuildCard.appraise(g, store);
            BuildCard.Gate own = null;
            for (BuildCard.GateMark m : alone.gates()) if (m.kind() == BuildCard.GateKind.LAND) own = m.failure();
            assertTrue("...though to a shop it is ground zoned for others", own != null && own.why() != null);
        } finally {
            land.setAllocatedSqFt(allocated);
            quietly(() -> g.removeZone(Sectors.REAL_ESTATE));
        }
        BuildCard.Appraisal none = BuildCard.appraise(g, LongPlaytest.template(g, "Convenience Store"));
        BuildCard.Gate unzoned = null;
        for (BuildCard.GateMark m : none.gates()) if (m.kind() == BuildCard.GateKind.LAND) unzoned = m.failure();
        assertTrue("with no zone and room, the shop passes the land gate as it always did",
                none.at(BuildCard.GateKind.LAND) == BuildCard.Mark.PASS && unzoned == null);
    }

    /* ============================ 9. WHAT IS BITING ============================ */

    /**
     * The Policy hub's WHAT IS BITING flags as the hub lists them - area, heading, body, page, door - from its own
     * policyFlags() on an interface bound to the city (no window: BuildMenuCheck's binding), by reflection, because the
     * screen and its flags are the interface's own.
     */
    static List<String[]> hubFlags(Game g) {
        try {
            ham.citybuildersim.ui.UserInterface ui = new ham.citybuildersim.ui.UserInterface(g);
            java.lang.reflect.Field field = ham.citybuildersim.ui.UserInterface.class.getDeclaredField("policyScreen");
            field.setAccessible(true);
            Object screen = field.get(ui);
            java.lang.reflect.Method flags = screen.getClass().getDeclaredMethod("policyFlags");
            flags.setAccessible(true);
            String[] names = { "area", "heading", "body", "page", "door" };
            List<String[]> out = new java.util.ArrayList<>();
            for (Object f : (List<?>) flags.invoke(screen)) {
                String[] parts = new String[names.length];
                for (int i = 0; i < names.length; i++) {
                    java.lang.reflect.Method m = f.getClass().getDeclaredMethod(names[i]);
                    m.setAccessible(true);
                    parts[i] = (String) m.invoke(f);
                }
                out.add(parts);
            }
            return out;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("the hub's flags could not be read: " + e, e);
        }
    }

    /** ...the ones in Zoning's area. */
    static List<String[]> zoningFlags(Game g) {
        List<String[]> out = new java.util.ArrayList<>();
        for (String[] f : hubFlags(g)) if ("Zoning".equals(f[0])) out.add(f);
        return out;
    }

    static void whatIsBiting(Game g) {
        out.println("\n--- 9. what is biting: a zone short of what it wants raises the flag, a zone with enough raises none ---");
        LandManager land = g.getLandManager();
        assertTrue("fixture: no zone stands, and the city has free ground", !g.getZoning().hasZones() && land.getFreeSqFt() > 0);
        assertTrue("with no zone nothing is short and the hub has no zoning flag",
                ZoningView.shortfall(g) == null && zoningFlags(g).isEmpty());

        quietly(() -> g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4));
        ZoningView.Row small = ZoningView.row(g, Sectors.MINING);
        assertTrue("fixture: a zone of 2% of the dry ground wants less than is free, and holds all it wants",
                small.wantSqFt() > 0 && small.wantSqFt() < land.getFreeSqFt() && !small.isShort()
                && same(small.heldSqFt(), small.wantSqFt()));
        assertTrue("...so a zone with enough raises no flag", ZoningView.shortfall(g) == null && zoningFlags(g).isEmpty());

        // One zone past the city's dry ground: Agriculture's, in km².
        quietly(() -> {
            g.removeZone(Sectors.MINING);
            g.setZone(Sectors.AGRICULTURE, Zoning.Size.KM2, 1.25 * CITY_KM2, 1);
        });
        ZoningView.Row fields = ZoningView.row(g, Sectors.AGRICULTURE);
        assertTrue("fixture: Agriculture's zone of " + LandManager.areaWords(fields.sizeSqFt()) + " wants more than the "
                + LandManager.areaWords(land.getFreeSqFt()) + " free, so its row reads short",
                fields.wantSqFt() > land.getFreeSqFt() && fields.isShort());
        ZoningView.Shortfall one = ZoningView.shortfall(g);
        assertTrue("a zone short of what it wants is flagged: one row, its own",
                one != null && one.rows().size() == 1 && Sectors.AGRICULTURE.equals(one.rows().get(0).sector()));
        assertTrue("...its want is the row's, and what it holds is all the free ground (heldBy(), getFreeSqFt())",
                one != null && one.wantSqFt() == fields.wantSqFt() && one.heldSqFt() == land.heldBy(Sectors.AGRICULTURE)
                && same(one.heldSqFt(), land.getFreeSqFt()) && land.freeForAnyone() < 1e-6 * land.getFreeSqFt()
                && same(one.share(), land.getFreeSqFt() / fields.wantSqFt(), 1));
        String label = g.getSectors().byKey(Sectors.AGRICULTURE).label();
        String heading = one == null ? "" : one.heading(), body = one == null ? "" : one.body();
        assertTrue("the heading names the zone: \"" + heading + "\"", heading.equals(label + "'s zone holds less than it wants"));
        assertTrue("its first sentence is what it holds of what it wants: \"" + body + "\"",
                one != null && body.startsWith("It holds " + LandManager.km2Words(one.heldSqFt()) + " of the "
                        + LandManager.km2Words(one.wantSqFt()) + " it wants: all the free ground there is. ")
                && body.contains("Nothing is left for anyone else to build on."));
        List<String[]> hub = zoningFlags(g);
        assertTrue("the hub's WHAT IS BITING carries it, once, in Zoning's area with the view's words",
                hub.size() == 1 && heading.equals(hub.get(0)[1]) && body.equals(hub.get(0)[2]));
        assertTrue("...its door opens the zone's page: \"" + (hub.isEmpty() ? "" : hub.get(0)[4]) + "\"",
                hub.size() == 1 && ("zone:" + Sectors.AGRICULTURE).equals(hub.get(0)[3]) && (label + "'s zone").equals(hub.get(0)[4]));

        // Two zones together past the free ground, each alone within it.
        quietly(() -> {
            g.setZone(Sectors.AGRICULTURE, Zoning.Size.SHARE, .6, 1);
            g.setZone(Sectors.MINING, Zoning.Size.SHARE, .5, .4);
        });
        ZoningView.Row mine = ZoningView.row(g, Sectors.MINING), farm = ZoningView.row(g, Sectors.AGRICULTURE);
        assertTrue("fixture: two zones that each want less than is free and together more",
                mine.wantSqFt() < land.getFreeSqFt() && farm.wantSqFt() < land.getFreeSqFt()
                && mine.wantSqFt() + farm.wantSqFt() > land.getFreeSqFt());
        ZoningView.Shortfall two = ZoningView.shortfall(g);
        List<ZoningView.Row> rows = ZoningView.zones(g);
        assertTrue("both are flagged, in the zones' order", two != null && two.rows().size() == 2
                && two.rows().get(0).sector().equals(rows.get(0).sector()) && two.rows().get(1).sector().equals(rows.get(1).sector()));
        assertTrue("...each holding the same share of its want (Z10), together all the free ground",
                two != null && same(mine.heldSqFt() / mine.wantSqFt(), two.share(), 1)
                && same(farm.heldSqFt() / farm.wantSqFt(), two.share(), 1)
                && same(two.wantSqFt(), mine.wantSqFt() + farm.wantSqFt()) && same(two.heldSqFt(), land.getFreeSqFt()));
        String heading2 = two == null ? "" : two.heading(), body2 = two == null ? "" : two.body();
        assertTrue("the heading counts them: \"" + heading2 + "\"", heading2.equals("2 zones hold less than they want"));
        assertTrue("...and its first sentence says they share alike: \"" + body2 + "\"",
                two != null && body2.startsWith("They hold " + LandManager.km2Words(two.heldSqFt()) + " of the "
                        + LandManager.km2Words(two.wantSqFt()) + " they want: all the free ground there is, each the same share"));
        List<String[]> hubTwo = zoningFlags(g);
        assertTrue("the hub carries one flag for them, its door the ground's page",
                hubTwo.size() == 1 && heading2.equals(hubTwo.get(0)[1]) && "The ground".equals(hubTwo.get(0)[3]));

        // Agriculture's zone off: Mining's half of the dry ground alone is within the free ground.
        quietly(() -> g.removeZone(Sectors.AGRICULTURE));
        ZoningView.Row half = ZoningView.row(g, Sectors.MINING);
        assertTrue("fixture: Mining's zone alone, half the dry ground, wants less than is free",
                half.wantSqFt() < land.getFreeSqFt() && !half.isShort());
        assertTrue("...so a large zone the free ground covers raises none", ZoningView.shortfall(g) == null && zoningFlags(g).isEmpty());

        // No free ground at all, set by hand: the zone holds none of its want.
        double allocated = land.getAllocatedSqFt();
        land.setAllocatedSqFt(land.getOwnedSqFt());
        try {
            assertTrue("fixture: built to the edge, nothing is free", land.getFreeSqFt() == 0);
            ZoningView.Shortfall none = ZoningView.shortfall(g);
            assertTrue("the zone is flagged holding none of what it wants: \"" + (none == null ? "" : none.body()) + "\"",
                    none != null && none.heldSqFt() == 0 && none.share() == 0
                    && none.body().startsWith("It holds none of the " + LandManager.km2Words(none.wantSqFt())
                            + " it wants: the city has no free ground."));
        } finally {
            land.setAllocatedSqFt(allocated);
            quietly(() -> g.removeZone(Sectors.MINING));
        }
        assertTrue("every zone off, nothing is flagged again", ZoningView.shortfall(g) == null && zoningFlags(g).isEmpty());
    }

    /* ============================ 10. ONE PALETTE FOR ZONES ============================ */

    /** Policy > Zoning's screen on the interface bound to the city (no window), by reflection, as hubFlags reads the hub's. */
    static Object zoningScreen(Game g) {
        try {
            ham.citybuildersim.ui.UserInterface ui = new ham.citybuildersim.ui.UserInterface(g);
            java.lang.reflect.Field policy = ham.citybuildersim.ui.UserInterface.class.getDeclaredField("policyScreen");
            policy.setAccessible(true);
            Object screen = policy.get(ui);
            java.lang.reflect.Field zoning = screen.getClass().getDeclaredField("zoning");
            zoning.setAccessible(true);
            return zoning.get(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Zoning's screen could not be reached: " + e, e);
        }
    }

    /** The colour the screen paints a sector's zone in ("#rrggbb"): the screen's own zoneColour. */
    static String screenColour(Object zoningScreen, String sector) {
        try {
            java.lang.reflect.Method m = zoningScreen.getClass().getDeclaredMethod("zoneColour", String.class);
            m.setAccessible(true);
            return (String) m.invoke(zoningScreen, sector);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Zoning's zoneColour could not be read: " + e, e);
        }
    }

    /** One of the screen's static colour constants ("#rrggbb"): the ground it draws its zones against. */
    static String screenConstant(Object zoningScreen, String name) {
        try {
            java.lang.reflect.Field f = zoningScreen.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Zoning's " + name + " could not be read: " + e, e);
        }
    }

    /** "#rrggbb" as the opaque ARGB int the map keeps its colours in. */
    static int argb(String hex) { return 0xff000000 | Integer.parseInt(hex.substring(1), 16); }

    static void onePalette(Game g) {
        out.println("\n--- 10. one palette for zones: Zoning paints a zone in its sector's colour, the map's own (ZT1) ---");
        Object screen = zoningScreen(g);
        assertTrue("fixture: no zone stands, so no colour can be a zone's place in a list", !g.getZoning().hasZones());

        // Every sector's colour on the screen is the map's.
        boolean every = true;
        String firstOff = null;
        for (String sector : Sectors.KEYS) {
            if (argb(screenColour(screen, sector)) != LandMap.zoneColour(sector)) {
                every = false;
                if (firstOff == null) firstOff = sector;
            }
        }
        assertTrue("for every one of the " + Sectors.KEYS.length + " sectors, Zoning's colour for its zone is the map's tint colour, ARGB for ARGB"
                + (firstOff == null ? "" : " (first off: " + firstOff + ")"), every && Sectors.KEYS.length > 0);

        // Two zones; the later one's colour does not move when the earlier comes off.
        quietly(() -> {
            g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4);
            g.setZone(Sectors.FORESTRY, Zoning.Size.SHARE, .02, .4);
        });
        List<Zoning.Zone> two = g.getZoning().zones();
        assertTrue("fixture: Mining's zone first and Forestry's after it, as the list holds them",
                two.size() == 2 && two.get(0).sector().equals(Sectors.MINING) && two.get(1).sector().equals(Sectors.FORESTRY));
        String laterBefore = screenColour(screen, Sectors.FORESTRY), earlierBefore = screenColour(screen, Sectors.MINING);
        quietly(() -> g.removeZone(Sectors.MINING));
        assertTrue("fixture: with Mining's zone off, Forestry's is the first in the list now",
                g.getZoning().zones().size() == 1 && g.getZoning().zones().get(0).sector().equals(Sectors.FORESTRY));
        String laterAfter = screenColour(screen, Sectors.FORESTRY);
        assertTrue("a zone's colour does not change when an earlier zone is removed: Forestry's " + laterBefore + " is " + laterAfter,
                laterBefore.equals(laterAfter));
        assertTrue("...and it is the map's tint colour for Forestry before and after", argb(laterAfter) == LandMap.zoneColour(Sectors.FORESTRY));
        assertTrue("...Mining's, off, is still the map's for Mining and not Forestry's",
                argb(earlierBefore) == LandMap.zoneColour(Sectors.MINING) && !earlierBefore.equals(laterAfter));

        // The map's legend gives a zone the same colour as the screen.
        quietly(() -> g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4));
        List<LandMap.Entry> legend = LandMap.zoneLegend(LandMap.zoneAreas(g.getLandManager()), null);
        boolean same = legend.size() == 2;
        for (int i = 0; same && i < legend.size(); i++) {
            String sector = g.getZoning().zones().get(i).sector();
            same = legend.get(i).colour() == argb(screenColour(screen, sector));
        }
        assertTrue("the map's legend has an entry a zone, its colour the one Zoning paints that zone in", same);
        quietly(() -> {
            g.removeZone(Sectors.MINING);
            g.removeZone(Sectors.FORESTRY);
        });
        assertTrue("every zone off again", !g.getZoning().hasZones());

        // No two zones alike, and none lost against the ground the screen draws them on.
        boolean distinct = true;
        for (int i = 0; i < Sectors.KEYS.length; i++)
            for (int j = i + 1; j < Sectors.KEYS.length; j++) distinct &= LandMap.zoneColour(Sectors.KEYS[i]) != LandMap.zoneColour(Sectors.KEYS[j]);
        assertTrue("no two sectors share a zone colour, so two zones are never one colour on the ground bar", distinct);
        assertTrue("fixture: the gap is a distance: a colour is 0 from itself, black to white is 100",
                LandMap.colourGap(0xff5c6b75, 0xff5c6b75) == 0 && Math.abs(LandMap.colourGap(0xff000000, 0xffffffff) - 100) < 0.01);
        String[] ground = { "BUILT_COLOUR", "FREE_COLOUR", "FOREST_OPEN", "FOREST_WORKING", "FOREST_PROTECTED" };
        double least = Double.MAX_VALUE;
        String leastWords = "";
        for (String name : ground) {
            int groundColour = argb(screenConstant(screen, name));
            for (String sector : Sectors.KEYS) {
                double gap = LandMap.colourGap(LandMap.zoneColour(sector), groundColour);
                if (gap < least) {
                    least = gap;
                    leastWords = sector + " against " + name;
                }
            }
        }
        assertTrue("every sector's colour is at least " + LandMap.ZONE_GROUND_APART + " apart from each of Zoning's five ground colours (the least: "
                + String.format("%.1f", least) + ", " + leastWords + ")", least >= LandMap.ZONE_GROUND_APART);
    }

    /* ============================ 11. ZONING IN THE LAND OFFICE ============================ */

    /** A field of a screen, by reflection (the interface's screens are its own). */
    static Object screenField(Object owner, String name) {
        try {
            java.lang.reflect.Field f = owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("the field " + name + " could not be read: " + e, e);
        }
    }

    /** A method of a screen taking Strings, by reflection. */
    static Object screenCall(Object owner, String name, String... args) {
        try {
            Class<?>[] types = new Class<?>[args.length];
            java.util.Arrays.fill(types, String.class);
            java.lang.reflect.Method m = owner.getClass().getDeclaredMethod(name, types);
            m.setAccessible(true);
            return m.invoke(owner, (Object[]) args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("the method " + name + " could not be called: " + e, e);
        }
    }

    static void inTheLandOffice(Game g) {
        out.println("\n--- 11. zoning moved in (UX21 S7a): BuildScreen's zoned door opens the Land office's Zoning tab, at the zone's page, under \"Land office ›\" ---");
        assertTrue("fixture: no zone stands", !g.getZoning().hasZones());
        ham.citybuildersim.ui.UserInterface ui = new ham.citybuildersim.ui.UserInterface(g);
        Object land = screenField(ui, "landScreen"), build = screenField(ui, "buildScreen");
        assertTrue("a city's office opens on Buy ground: the Zoning tab is not the one open",
                Boolean.FALSE.equals(screenField(land, "zoningTab")) && screenField(land, "zoningPage") == null);

        // One zone: the door names its own page, the tab lands there and its head reads Land office › Zoning › the sector.
        quietly(() -> g.setZone(Sectors.MINING, Zoning.Size.SHARE, .02, .4));
        String name = g.getSectors().byKey(Sectors.MINING).label();
        Object door = screenCall(build, "zonedAt");
        assertTrue("with one zone the build screen's zoned door opens at that zone's page (\"zone:" + Sectors.MINING + "\"), was " + door,
                ("zone:" + Sectors.MINING).equals(door));
        screenCall(land, "zoningAt", (String) door);
        assertTrue("the door lands on the Land office's Zoning tab, on the zone's page",
                Boolean.TRUE.equals(screenField(land, "zoningTab")) && door.equals(screenField(land, "zoningPage")));
        assertTrue("its head reads \"Land office › Zoning › " + name + "\", the way Policy's read \"Policy › Zoning › " + name + "\"",
                List.of("Land office", "Zoning", name).equals(screenCall(land, "zoningPath")));

        // Two zones: the door opens the ground, and the head is Land office › Zoning alone.
        quietly(() -> g.setZone(Sectors.FORESTRY, Zoning.Size.SHARE, .02, .4));
        Object ground = screenCall(build, "zonedAt");
        assertTrue("with two zones the zoned door opens Zoning's ground (\"The ground\"), was " + ground, "The ground".equals(ground));
        screenCall(land, "zoningAt", (String) ground);
        assertTrue("...the tab on its ground: no zone's page, the head \"Land office › Zoning\"",
                screenField(land, "zoningPage") == null && List.of("Land office", "Zoning").equals(screenCall(land, "zoningPath")));

        // A page that is no zone's of this city's sectors is the ground, and the forest law's page is on the ground here.
        screenCall(land, "zoningAt", "zone:No such sector");
        assertTrue("a zone of a sector the city does not have is the ground", screenField(land, "zoningPage") == null);
        screenCall(land, "zoningAt", (String) "The forest law");
        assertTrue("the forest law's page is on the ground: the law's dials are on it", screenField(land, "zoningPage") == null);

        // A new city or a load leaves the office on Buy ground, as the rest of its state.
        screenCall(land, "zoningAt", (String) door);
        screenCall(land, "forget");
        assertTrue("another city's office opens on Buy ground again, Zoning's page forgotten",
                Boolean.FALSE.equals(screenField(land, "zoningTab")) && screenField(land, "zoningPage") == null);
        quietly(() -> {
            g.removeZone(Sectors.MINING);
            g.removeZone(Sectors.FORESTRY);
        });
        assertTrue("every zone off again", !g.getZoning().hasZones());
    }
}
