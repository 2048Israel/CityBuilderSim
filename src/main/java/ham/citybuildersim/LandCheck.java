package ham.citybuildersim;

import ham.citybuildersim.sectors.Mining;

/**
 * Verifies the land ledger: what the city owns, what it can allocate, what it
 * charges, and that the three numbers never drift apart.
 *
 * The one thing worth being paranoid about here is that allocated land can only
 * ever go up by exactly what was built. A leak in either direction is invisible
 * for a hundred months and then the city is either mysteriously full or
 * mysteriously infinite.
 *
 * Sections 1-11 are the ledger and the market. The land office has its own
 * at the end: land priced in dollars and the two ways to pay for it (0.7.6,
 * sections 12-13); and, since 0.7.13, the office in square kilometres (14),
 * the funding page a city short of the price is offered, converting and
 * from the vault, with the window abroad open and shut (15), and the next N
 * plots bought at once ending exactly as N bought one by one (16); and,
 * since 0.7.26, the three figures the redrawn office takes from the model:
 * the going rate, which it used to work out itself, the GROUND row's
 * verdict and the receipt in the screens' money (17); and, since 0.7.55,
 * the ground priced by how crowded the city is rather than how big, at the
 * world's price level and not the city's (18); and, since 0.7.57, the land
 * on the world (spec-land.md, batch J1b): offers priced from batch I's ground
 * and holding the world's fields (5 to 5f) - forty, ten a side, each the next
 * band of its lane, until 0.7.66; since 0.7.67 (batch M3, spec-grid.md) six
 * places a side, each a rectangle of whole blocks against the city or none
 * while its side has no room, listed once there is, the city's level setting
 * the blocks and the books its plots counted - the world's totals kept to the tonne, the ground worked
 * out in the order it was bought, ground set by hand, forest's regrowth and
 * the best offer for each need (19), a saved city's land field for field
 * (20), and an older save's land converted - the three research cities' (21);
 * and the playtest's player keeping its ground ahead, as the build advice
 * keeps slack (22, batch J1d; since 0.7.67, batch M3b, its room to grow
 * weighed from the same line). From 0.7.58 to 0.7.63 (batch J1c) a field was
 * shared site by site among the ground its sites lie under; since 0.7.64
 * (batch L) a field goes whole again to the one piece of ground holding its
 * centre, an offer priced by its fields' tonnes, a new city's iron a
 * significant investment the funding page sizes a bond to (5e, 19); and the
 * playtest's player buys its iron a whole field at a time, the cheapest
 * standing, with cash or that bond - since 0.7.67 (batch M3b) only once the
 * mines it would carry pay it back (23); and, since 0.7.68 (batch M4), the
 * units the player reads land in - square metres under a hundredth of a
 * square kilometre, square kilometres from it, ground prices a square
 * metre (24); and, since 0.7.107 (batch Z1), the ledger with zones and the
 * forest law - a sector's allocation on its zone's ground first, the three
 * numbers still closing, forest dry ground a building can take until a law
 * keeps it (25; ZoningCheck plays the rest); and, since 0.7.110 (batch I1),
 * the ground by type - sites and tonnes by type adding up to the whole, E
 * by type the walk's reading of E until a works digs by type, a typed dig
 * moving its own type's E and nothing else, W by type to the tonne, the
 * state through a save, and where a works fits (fits()), pure (26); and,
 * since 0.7.138 (batch I9), where Forestry's cut and the clearing meet - the
 * clearing taking the crews' cut-over ground first, the salvage the standing
 * wood alone and taken once, cleared ground never grown back by the planted
 * stands, W exact (27); and, since ET1, the books by relief - a holding's,
 * an offer's and the centre's dry ground split flat, foothill, steep and very
 * steep, and its shallow sea, counted in the same pass as the five areas and
 * adding up to them plot for plot, all flat on a generated world, on Perth's
 * window of the Earth's fixture and, where the file is named, on Medellin and
 * Halifax (28); and, since BL1, the player's ground drafted into the office - a draft priced as
 * an offer of that rectangle is, bought through the offers' own door with the same books, the
 * offers its ground bit leaving the shelf and the rest standing as they were, never in the
 * listing, the going rate or a save, re-priced with the month and dropped once the city owns
 * its ground (29); and, since I13-L, the land office's Ore card for every ore -
 * the model's rows (OreView) iron's, coal's, copper's, stone's and uranium's
 * as the getters the sector pages read give them, "nothing is digging" for an
 * ore with a deposit and no mine, and not for one a mine stands on, iron's as
 * it was (30); and, since LM1, the founding's water as one patch of blocks,
 * never a strip along a river, the square widened a block at a time to
 * FRESH_PATCH_MOST where FRESH_PATCH holds too little (section 1,
 * theFoundingsWaterIsOnePatch()); and, since AP2, the centre's stamp kept
 * between its changes - the hash CityMap's ground asks at every plot a search
 * reads, the same as drawn afresh from the centre's blocks, moved by each
 * restatement and carried by a copy (31, theCentresStamp()); and, since LND1-A,
 * land receipts that count dry ground and water (never "0 m2" for a plot of
 * water, never dropping water from "in all", and its GameLog note) and
 * nextLandParcels() / "Buy the best N" stopping where the dry ground ends, so
 * water-only plots are bought only when picked directly (32, waterReceiptsAndBestDry()).
 */
public class LandCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected) {
        // 1e-6 of a thousand is a dollar of today's money: at the founding's level (EP1) it is the same share of a price, a dollar times PriceLevel.FACTOR
        boolean ok = Math.abs(actual - expected) < 1e-6 * PriceLevel.FACTOR;
        if (!ok) fails++;
        System.out.printf("%-52s %14.4f  expected %14.4f  %s%n",
                label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-52s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.printf("%-52s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    /** ...and to a part in `relative` of the expected figure (0.7.55): prices a ten-thousandth of a unit, where check()'s 1e-6 is no test. */
    static void near(String label, double actual, double expected, double relative) {
        boolean ok = Math.abs(actual - expected) <= relative * Math.abs(expected);
        if (!ok) fails++;
        System.out.printf("%-52s %14.8g  expected %14.8g  %s%n", label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void quietly(Runnable work) {
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    public static void main(String[] args) throws Exception {

        /* ==================== 1. what the city starts with ==================== */
        /*
         * THE CENTRE'S DRAWN DRY PLOTS (0.7.67, batch M3). Until 0.7.66 a new
         * city owned exactly STARTING_SQ_FT, its centre sized to hold it. On
         * the block grid the centre is whole blocks of 120 m round the site
         * until their dry plots reach it (CityLand.found()), and the books
         * follow the map: the city owns the dry plots drawn - 315 on the
         * default world for STARTING_SQ_FT's 309.7, 1.7% more.
         */
        System.out.println("--- opening position ---");

        LandManager lm = new LandManager();
        CityLand opening = lm.getCityLand();
        double founded = LandManager.sqFt(opening.totalKm2(CityLand.DRY));
        long dryPlots = 0;
        for (LandGrid.Fill f : opening.centreRects()) {
            byte[] t = new byte[World.TILE * World.TILE];
            for (long y = f.y0(); y < f.y1(); y++) for (long x = f.x0(); x < f.x1(); x++) {
                World.of(opening.seed()).tileTerrain(Math.floorDiv(x, World.TILE), Math.floorDiv(y, World.TILE), t);
                byte c = t[(int) (Math.floorMod(y, World.TILE) * World.TILE + Math.floorMod(x, World.TILE))];
                if (c != World.SALT && c != World.FRESH) dryPlots++;
            }
        }
        System.out.printf("   founded on %d blocks of %.0f m: %d dry plots, %,.0f sq ft (STARTING_SQ_FT %,.0f)%n",
                opening.centreRects().size(), (1L << opening.level()) * World.PLOT_M, dryPlots, founded, LandManager.STARTING_SQ_FT);
        check("owned: the centre's drawn dry plots", lm.getOwnedSqFt(), LandManager.sqFt(dryPlots * World.KM2_PER_PLOT));
        assertTrue("...whole blocks holding at least STARTING_SQ_FT, and less than a block more",
                founded >= LandManager.STARTING_SQ_FT && founded - LandManager.STARTING_SQ_FT
                        < LandManager.sqFt((1L << (2 * opening.level())) * World.KM2_PER_PLOT));
        /*
         * ...AND THE FOUNDING LAKE, ONE PLANT'S WATER (0.7.106, Jerus's A24).
         * The rings are what they were - the centre's first blocks, round the
         * site until their dry plots reach STARTING_SQ_FT - and past them the
         * centre takes the founding lake's blocks, most fresh water first from
         * the lake's centre, until its lake and river reach FOUNDING_FRESH_KM2:
         * an island of the city's ground 2.4 km off. On the default world it is
         * open water, so the dry ground above is the rings' alone.
         */
        World w0 = World.of(opening.seed());
        CityLand rings = CityLand.found(w0, w0.foundingX(), w0.foundingY(), LandManager.km2(LandManager.STARTING_SQ_FT));
        int r0 = rings.centreRects().size();
        double block = (1L << (2 * opening.level())) * World.KM2_PER_PLOT;
        World.River lake = w0.river();
        System.out.printf("   the rings: %d blocks; the lake: %d blocks, %.4f km2 of lake and river in all (FOUNDING_FRESH_KM2 %.4f),"
                        + " its centre %.0f plots from the site%n", r0, opening.centreRects().size() - r0,
                opening.centreKm2(CityLand.FRESH), LandManager.FOUNDING_FRESH_KM2,
                Math.hypot(lake.lakeX() - opening.siteX(), lake.lakeY() - opening.siteY()));
        assertTrue("the rings are the centre's first blocks, in their order, and all its dry ground: the lake's hold none here",
                opening.centreRects().size() > r0 && opening.centreRects().subList(0, r0).equals(rings.centreRects())
                        && opening.centreKm2(CityLand.DRY) == rings.centreKm2(CityLand.DRY));
        assertTrue("THE CENTRE HOLDS ONE WATER PLANT'S FRESH WATER: at least FOUNDING_FRESH_KM2, and less than a block more",
                opening.centreKm2(CityLand.FRESH) >= LandManager.FOUNDING_FRESH_KM2
                        && opening.centreKm2(CityLand.FRESH) - LandManager.FOUNDING_FRESH_KM2 < block);
        boolean lakeBlocks = true, onTheLake = false;
        java.util.List<LandGrid.Fill> blocks = opening.centreRects();
        for (int i = r0; i < blocks.size(); i++) {
            LandGrid.Fill b = blocks.get(i);
            boolean touches = i == r0;
            for (int j = r0; j < i && !touches; j++) {
                LandGrid.Fill a = blocks.get(j);
                touches = (a.x0() == b.x1() || a.x1() == b.x0()) && a.y0() == b.y0()
                        || (a.y0() == b.y1() || a.y1() == b.y0()) && a.x0() == b.x0();
            }
            lakeBlocks &= touches && b.x1() - b.x0() == 1L << opening.level() && b.y1() - b.y0() == 1L << opening.level();
            onTheLake |= b.x0() <= lake.lakeX() && lake.lakeX() < b.x1() && b.y0() <= lake.lakeY() && lake.lakeY() < b.y1();
        }
        assertTrue("...the lake's whole blocks of the city's level, each edge to edge with the lake's before it", lakeBlocks);
        assertTrue("...one of them holding the lake's centre", onTheLake);
        assertTrue("...and the world's totals untouched", java.util.Arrays.equals(lm.getWorldTotalsState(), w0.totals()));
        check("allocated", lm.getAllocatedSqFt(), 0);
        check("available", lm.getAvailableSqFt(), founded);
        check("thirty blocks and a little", lm.getAvailableBlocks(), founded / LandManager.BLOCK_SQ_FT);
        check("nothing built on -> 0% used", lm.getUtilisation(), 0);
        check("no blocks bought yet", lm.getBlocksPurchased(), 0);
        theFoundingsWaterIsOnePatch(opening, r0);

        /* ==================== 2. allocating ==================== */
        System.out.println("\n--- building on it ---");

        double rest = founded - 600000;
        assertTrue("room for a 600,000 sq ft plant", lm.canAllocate(600000));
        assertTrue("allocation succeeds", lm.allocate(600000));
        check("allocated", lm.getAllocatedSqFt(), 600000);
        check("available", lm.getAvailableSqFt(), rest);
        check("a fifth of it used, near enough", lm.getUtilisation(), 600000 / founded);

        // Exactly the remainder is allowed; a square foot more is not.
        assertTrue("exactly what is left fits", lm.canAllocate(rest));
        assertTrue("one sq ft more does not", !lm.canAllocate(rest + 1));

        assertTrue("an oversized allocation is refused", !lm.allocate(rest + 1));
        check("...and took nothing when it refused", lm.getAllocatedSqFt(), 600000);

        // Refusal leaving the ledger untouched is the whole point: the caller
        // reads the boolean and must not build, and if the land had been taken
        // anyway the city would lose a plot to a building that never went up.
        check("available unchanged after a refusal", lm.getAvailableSqFt(), rest);

        /* ==================== 3. filling up ==================== */
        System.out.println("\n--- full ---");

        assertTrue("the last of it fits", lm.allocate(rest));
        check("nothing left", lm.getAvailableSqFt(), 0);
        check("100% used", lm.getUtilisation(), 1);
        assertTrue("even one sq ft is refused now", !lm.canAllocate(1));

        // Zero is not a request for land, and must never be refused - a
        // building with no footprint set would otherwise become unbuildable.
        assertTrue("zero always fits", lm.canAllocate(0));

        /* ==================== 4. releasing ==================== */
        System.out.println("\n--- demolition, when it exists ---");

        lm.release(900000);
        check("freed", lm.getAvailableSqFt(), 900000);
        lm.release(1e9);
        check("over-releasing floors at zero", lm.getAllocatedSqFt(), 0);
        check("...and cannot invent land", lm.getOwnedSqFt(), founded);

        /* ==================== 5. the listing ==================== */
        /*
         * SIX OFFERS A SIDE (0.7.67, batch M3; Jerus, 2026-10-07). Until 0.7.57
         * "nine plots are listed": a shelf of parcels drawn from a generator;
         * from 0.7.57 to 0.7.66 forty, the next band of each of ten lanes a
         * side. On the block grid each side has six places, and each place
         * one offer standing - a rectangle of whole blocks against the city's
         * edge (GridOffers) - or none while the side has no room for it. A new
         * city of 120 m blocks lists 19, each 1 x 2 blocks (spec-grid 1.5) -
         * 20 since its founding lake (0.7.106, Jerus's A24): North 6, which
         * had no room against the rings, stands against the lake's blocks.
         */
        System.out.println("\n--- six offers a side ---");

        LandManager buy = new LandManager();
        buy.updateMarket(0);
        CityLand ground = buy.getCityLand();
        LandGrid grid = ground.grid();

        java.util.List<LandParcel> listing = buy.getListing();
        int waiting = 0;
        for (int side = 0; side < CityLand.SIDES; side++) waiting += buy.getMarket().emptyOn(side);
        System.out.printf("   %d offers listed, %d places waiting for room (North %d, East %d, South %d, West %d)%n", listing.size(), waiting,
                buy.getMarket().emptyOn(0), buy.getMarket().emptyOn(1), buy.getMarket().emptyOn(2), buy.getMarket().emptyOn(3));
        check("a new city lists every place it has room for: twenty of twenty-four (nineteen until its lake, 0.7.106)",
                listing.size(), 20);
        check("...the other places waiting", waiting, LandMarket.OFFERS - listing.size());
        boolean placeEach = true, against = true, whole = true, theirArea = true, apart = true;
        for (int side = 0; side < CityLand.SIDES; side++) {
            for (int place = 0; place < LandMarket.OFFERS_A_SIDE; place++) {
                LandParcel p = buy.getMarket().offerIn(side, place);
                if (p != null) placeEach &= p.getSide() == side && p.getPlace() == place;
            }
        }
        long b2 = 1L << LandGrid.MIN_LEVEL;
        for (LandParcel p : listing) {
            against &= touchesOwned(grid, p) && grid.owned(p.getX0(), p.getY0(), p.getX1(), p.getY1()) == 0;
            whole &= p.getLevel() == LandGrid.MIN_LEVEL && p.blocksAcross() == 1 && p.blocksDeep() == GridOffers.DEPTH_OVER_WIDTH
                    && p.getX0() % b2 == 0 && p.getY0() % b2 == 0 && p.getX1() % b2 == 0 && p.getY1() % b2 == 0;
            theirArea &= p.getKm2() == (p.getX1() - p.getX0()) * (p.getY1() - p.getY0()) * World.KM2_PER_PLOT;
            for (LandParcel q : listing) if (q != p) apart &= !(p.getX0() < q.getX1() && q.getX0() < p.getX1() && p.getY0() < q.getY1() && q.getY0() < p.getY1());
        }
        assertTrue("...one in each place, place by place", placeEach);
        assertTrue("a new city's offers lie against its centre, on ground it does not own", against);
        assertTrue("...each 1 x 2 blocks of 120 m, whole blocks of the grid", whole);
        assertTrue("...each its rectangle's area, 0.0288 km2, every plot of it unowned", theirArea);
        assertTrue("...and no two of them share a plot", apart);
        near("the ground costs batch I's price at the founding: the base, the founding's US prices, no crowding",
                buy.getGroundUsdPerSqFt(), LandMarket.openingUsdPerSqFt() * 1 * LandMarket.crowdingPremium(0), 0);
        check("...which is what it costs here at the founding rate", buy.getAcquisitionCostPerSqFt(),
                buy.getGroundUsdPerSqFt() * ForeignAccounts.OPENING_RATE);
        boolean priced = true;
        for (LandParcel p : listing) {
            double[] km2 = new double[CityLand.AREAS], amounts = new double[CityLand.KINDS];
            for (int a = 0; a < CityLand.AREAS; a++) km2[a] = p.getKm2(a);
            for (Resource r : Resource.values()) amounts[r.ordinal()] = p.getAmount(r);
            priced &= p.getPriceUsd() == LandMarket.price(km2, amounts, buy.getGroundUsdPerSqFt(), 1);
        }
        assertTrue("...and every offer is priced at it: dry ground, water cheaper, ore at its share", priced);

        // The point of a listing rather than a price: they have to differ, or
        // there is no decision in it. A new city's are one size (spec-grid
        // 1.5: 0.0288 km2 each), so they differ in what that ground holds -
        // its dry ground, its water - and so in price.
        double smallest = Double.MAX_VALUE, largest = 0, cheapestUsd = Double.MAX_VALUE, dearestUsd = 0;
        int withIron = 0;
        boolean sized = true;
        for (LandParcel parcel : listing) {
            smallest = Math.min(smallest, parcel.getDryKm2());
            largest = Math.max(largest, parcel.getDryKm2());
            cheapestUsd = Math.min(cheapestUsd, parcel.getPriceUsd());
            dearestUsd = Math.max(dearestUsd, parcel.getPriceUsd());
            if (parcel.hasIron()) withIron++;
            sized &= parcel.getKm2() > 0 && parcel.getPriceUsd() > 0;
        }
        assertTrue("every offer has an area and a price", sized);
        assertTrue("the offers differ: in their dry ground and so in price (0.7.67; a new city's are one size)",
                largest > smallest * 2 && dearestUsd > cheapestUsd);
        System.out.printf("   offers of %.4f to %.4f km2 dry, US$%,.0fk to US$%,.0fk, round a centre of %.4f km2 (%.4f dry), %d with iron%n",
                smallest, largest, cheapestUsd, dearestUsd, ground.centreKm2(CityLand.TOTAL), ground.centreKm2(CityLand.DRY), withIron);

        // The same world and the same city give the same offers, field for
        // field: what lets a reload never be a reroll.
        LandManager twin = new LandManager();
        twin.updateMarket(0);
        boolean identical = twin.getListing().size() == listing.size();
        for (int i = 0; identical && i < listing.size(); i++) identical = listing.get(i).same(twin.getListing().get(i));
        assertTrue("the same city always sees the same offers, field for field", identical);

        /* ==================== 5b. buying one ==================== */
        System.out.println("\n--- buying an offer ---");

        LandParcel wanted = buy.getListing().get(3);
        double before = buy.getOwnedSqFt();

        // A bare land office converts at the founding rate, 1.00 (0.7.6).
        double paid = buy.buyParcel(wanted.getId(), 1e9, 0);
        check("paid exactly what was listed", paid,
                wanted.localPrice(ForeignAccounts.OPENING_RATE));
        check("owned grew by the offer's dry ground",
                buy.getOwnedSqFt(), before + wanted.getSizeSqFt());
        check("recorded as a purchase this month", buy.getLandPurchasesThisMonth(), paid);
        assertTrue("every place with room stands again, as many as before or more", buy.getListing().size() >= listing.size());
        assertTrue("...and that offer is gone from them",
                buy.getMarket().find(wanted.getId()) == null);
        LandParcel next = buy.getMarket().offerIn(wanted.getSide(), wanted.getPlace());
        boolean claimed = true;
        for (long y = wanted.getY0(); y < wanted.getY1(); y++) {
            for (long x = wanted.getX0(); x < wanted.getX1(); x++) claimed &= ground.holdingOf(x, y) == ground.purchases().size();
        }
        assertTrue("its rectangle's plots are the city's, the new holding's (the grid's next)", claimed
                && ground.purchases().size() == 1 && ground.grid().ownedPlots() == ground.centreRects().size() * b2 * b2
                        + (wanted.getX1() - wanted.getX0()) * (wanted.getY1() - wanted.getY0()));
        assertTrue("its place lists its next: against the city, on ground it does not own, under a new id", next != null
                && touchesOwned(ground.grid(), next) && ground.grid().owned(next.getX0(), next.getY0(), next.getX1(), next.getY1()) == 0
                && next.getId() > wanted.getId());

        // What is listed stays listed: everything the player was weighing up is
        // still there, field for field, after somebody buys something else.
        boolean held = true;
        for (LandParcel parcel : listing) {
            if (parcel.getId() == wanted.getId()) continue;
            held &= parcel.same(buy.getMarket().find(parcel.getId()));
        }
        assertTrue("the other offers did not move, field for field", held);

        assertTrue("buying an unlisted offer does nothing",
                buy.buyParcel(999999, 1e9, 0) == 0);

        // AN EMPTY PLACE LISTS ONCE THERE IS ROOM (0.7.67): a new city's five
        // waiting places, the sides bought in turn - the cheapest of each -
        // each lists at the first update its side has room for it, and no
        // update leaves a place empty that has room.
        LandManager even = new LandManager();
        even.updateMarket(0);
        java.util.Set<Integer> waited = new java.util.HashSet<>();
        for (int i = 0; i < LandMarket.OFFERS; i++) {
            if (even.getMarket().offerIn(i / LandMarket.OFFERS_A_SIDE, i % LandMarket.OFFERS_A_SIDE) == null) waited.add(i);
        }
        boolean neverWithRoom = even.getMarket().emptyWithRoom() == 0;
        int allBy = -1;
        for (int k = 0; k < 24 && allBy < 0; k++) {
            int side = k % CityLand.SIDES;
            LandParcel pick = null;
            for (LandParcel p : even.getMarket().offersOn(side)) if (pick == null || p.getPriceUsd() < pick.getPriceUsd()) pick = p;
            if (pick == null) continue;
            even.buyParcel(pick.getId(), 1e12, 0);
            neverWithRoom &= even.getMarket().emptyWithRoom() == 0;
            if (even.getListing().size() == LandMarket.OFFERS) allBy = k + 1;
        }
        System.out.printf("   %d places waited at the founding; all %d stand after purchase %d, the sides bought in turn%n",
                waited.size(), LandMarket.OFFERS, allBy);
        assertTrue("fixture: a new city has places waiting for room", !waited.isEmpty());
        assertTrue("an empty place lists once there is room: no update leaves one empty with room for it", neverWithRoom);
        assertTrue("...and, the sides bought in turn, every place comes to stand (GridCheck 4 holds the design's 4th to 12th)",
                allBy > 0);

        /* ============ 5c. a more crowded city pays more ============ */
        /*
         * CROWDED, NOT BIG (0.7.55). Until then this was "a bigger city pays
         * more ... but only slightly": forty blocks and eight thousand people
         * on, under four times a new city's price. The premium reads the
         * city's crowding now (LandMarket, THE CROWDING PREMIUM; section 18),
         * and that city is 12,302 people a square kilometre, past anything
         * played, so it pays near the curve's ceiling: "only slightly" was a
         * premise of the size premium, and went with it. What stands: more
         * people on the ground makes it dearer, and nothing makes it dearer
         * without limit.
         */
        System.out.println("\n--- and a more crowded city pays more ---");

        double smallCityRate = new LandManager() {{ updateMarket(0); }}
                .getAcquisitionCostPerSqFt();

        LandManager bigCity = new LandManager();
        bigCity.setOwnedSqFt(LandManager.STARTING_SQ_FT + 40 * LandManager.BLOCK_SQ_FT);
        bigCity.updateMarket(8000);

        assertTrue("more people on the land means dearer land",
                bigCity.getAcquisitionCostPerSqFt() > smallCityRate);
        System.out.printf("   $%.4f/sq ft for a new city, $%.4f for a crowded one (%,.0f people a km2)%n",
                smallCityRate, bigCity.getAcquisitionCostPerSqFt(), bigCity.getCrowding());
        assertTrue("...but never past the ceiling, however crowded",
                bigCity.getAcquisitionCostPerSqFt() <= smallCityRate * LandMarket.CROWDING_CEILING);

        /* ==================== 5d. supply and demand inside the city ========= */
        System.out.println("\n--- what businesses pay ---");

        LandManager empty = new LandManager();
        empty.updateMarket(0);
        double emptyPrice = empty.getPricePerSqFt();

        LandManager full = new LandManager();
        full.allocate(LandManager.STARTING_SQ_FT * .95);
        full.updateMarket(0);

        assertTrue("a full city sells land dearer than an empty one",
                full.getPricePerSqFt() > emptyPrice);

        /*
         * THE OLD ASSERTION HERE WAS "and both are above what the city paid for
         * it", and it is now DELIBERATELY FALSE at the empty end.
         *
         * That invariant only held because the sale price was the acquisition
         * price times a markup that never dropped below 1.15 - which is also why
         * scarcity did nothing: measured over 2,400 months the markup sat
         * between 85% and 105% for the whole game while utilisation sat between
         * 86% and 100%. The word "scarcity" was decoration.
         *
         * Inside land is priced on how much is left now, so a city holding far
         * more ground than it can build on sells below what it paid, and eats
         * the difference. Over-annexing is supposed to cost something.
         */
        assertTrue("a city with nothing built sells BELOW what it paid",
                emptyPrice < empty.getAcquisitionCostPerSqFt());
        assertTrue("...and a built-out one sells well above",
                full.getPricePerSqFt() > full.getAcquisitionCostPerSqFt() * 1.4);

        System.out.printf("   $%.4f/sq ft empty (%.0f%% of cost), "
                        + "$%.4f/sq ft full (%.0f%% of cost)%n",
                emptyPrice, emptyPrice / empty.getAcquisitionCostPerSqFt() * 100,
                full.getPricePerSqFt(),
                full.getPricePerSqFt() / full.getAcquisitionCostPerSqFt() * 100);

        /*
         * The property Jerus actually asked for, stated outright: annexing more
         * ground makes the ground already inside CHEAPER. It is the reason the
         * old measure had to go - utilisation moved so little that buying land
         * barely registered.
         */
        LandManager tight = new LandManager();
        tight.allocate(LandManager.STARTING_SQ_FT * .92);
        tight.updateMarket(2000);
        double whenTight = tight.getPricePerSqFt();

        tight.setOwnedSqFt(tight.getOwnedSqFt() + LandManager.BLOCK_SQ_FT * 12);
        tight.updateMarket(2000);
        double afterBuying = tight.getPricePerSqFt();

        System.out.printf("   tight $%.4f -> after annexing twelve blocks $%.4f%n",
                whenTight, afterBuying);
        assertTrue("buying land makes land cheaper for investors",
                afterBuying < whenTight);

        // And the curve is monotone, which a saturating ratio could get wrong.
        LandMarket curve = new LandMarket();
        double previous = -1;
        boolean rising = true;
        for (double built = .05; built <= 1.0; built += .05) {
            double m = curve.scarcityMultiplier(1_000_000, 1_000_000 * built);
            if (m < previous) rising = false;
            previous = m;
        }
        assertTrue("the scarcity curve never goes backwards", rising);
        check("nothing built is the cheapest it gets",
                curve.scarcityMultiplier(1_000_000, 0), .65);
        check("completely full is the dearest",
                curve.scarcityMultiplier(1_000_000, 1_000_000), 1.90);
        check("...and bad data cannot price below that",
                curve.scarcityMultiplier(1_000_000, 1_200_000), 1.90);

        /* ==================== 5e. iron in the ground ==================== */
        /*
         * THE WORLD'S FIELDS (0.7.57). Until then "some plot on offer has iron
         * under it": the office drew ore at random onto a fifth of its
         * parcels. An offer holds the world's fields now, every one whose
         * centre lies on its ground, whole - so a new city's first offers, a
         * few hundred metres out, seldom hold any, and the city finds its ore
         * by growing toward it: until 0.7.98 the founding site had an iron
         * field within World.SITE_IRON_KM; since 0.7.99 (batch W1) a founding
         * asks none, and the nearest field lies where its cluster does, some
         * twelve kilometres out on the default world - and buying toward it
         * reaches it. (From 0.7.58 to
         * 0.7.63, batch J1c, an offer held each site whose own centre lay in
         * its band, with its share of its field; whole again since 0.7.64,
         * batch L - Jerus: "whole iron fields as one offer". On the block grid
         * since 0.7.67: the fields whose centre plots are on an offer's free
         * plots, and the city grown toward a field by the offer nearest it.)
         */
        System.out.println("\n--- ore: the world's fields ---");

        LandManager ore = new LandManager();
        ore.updateMarket(0);
        CityLand oreLand = ore.getCityLand();
        double[] inCentre = recountOn(oreLand, Resource.IRON, (x, y) -> oreLand.holdingOf(x, y) == CityLand.CENTRE);
        check("a new city holds the iron fields the world centred on its centre's plots, whole, and no more",
                ore.getIronDeposits(), inCentre[0]);
        check("...and their tonnes", ore.getIronReserveTonnes(), inCentre[1]);
        Deposit field = nearestUnowned(oreLand, Resource.IRON);
        assertTrue("fixture: an iron field lies near the founding site", field != null);
        LandParcel deposit = ore.getMarket().richest(Resource.IRON);
        for (int i = 0; i < 400 && deposit == null && field != null; i++) {
            LandParcel push = MiningCheck.nearestOffer(ore.getMarket(), field.x(), field.y());
            ore.buyParcel(push.getId(), 1e12, 0);
            deposit = ore.getMarket().richest(Resource.IRON);
        }
        assertTrue("buying toward it, the offer nearest it each time, an offer comes to hold iron", deposit != null);

        if (deposit != null) {
            double[] counted = offerFields(oreLand, deposit, Resource.IRON);
            check("its iron sites are the world's fields centred on its free plots, recounted, whole",
                    deposit.getDeposits(), counted[0]);
            check("...and its tonnes theirs, whole, to the tonne", deposit.getIronTonnes(), counted[1]);
            double groundPart = ore.getGroundUsdPerSqFt() * LandManager.SQ_FT_PER_KM2
                    * (deposit.getDryKm2() + LandMarket.FRESH_PRICE_SHARE * deposit.getKm2(CityLand.FRESH)
                    + LandMarket.SEA_PRICE_SHARE * deposit.getKm2(CityLand.SEA));
            double orePart = counted[1] * Good.IRON.worldExportPrice() * Resource.IRON.inGroundShare();
            assertTrue("a deposit costs more than the ground it sits on", deposit.getPriceUsd() > groundPart);
            assertTrue("...by its fields' tonnes at the in-ground price, US$0.40 a tonne (Jerus's D), to the US$5k it is rounded to",
                    Math.abs(deposit.getPriceUsd() - groundPart - orePart) <= 2.5);
            System.out.printf("   %s: %d sites, %,.0fk tonnes: US$%,.0fk against US$%,.0fk for its ground%n",
                    deposit.where(), deposit.getDeposits(), deposit.getIronTonnes() / 1000, deposit.getPriceUsd(), groundPart);

            int sitesBefore = ore.getIronDeposits();
            double tonnesBefore = ore.getIronReserveTonnes();
            ore.buyParcel(deposit.getId(), 1e12, 0);

            int sites = sitesBefore + deposit.getDeposits();
            check("buying it gives the city its sites", ore.getIronDeposits(), sites);
            check("...and its tonnage", ore.getIronReserveTonnes(), tonnesBefore + deposit.getIronTonnes());

            assertTrue("the sites support that many mines", ore.hasUnminedDeposit(sites - 1));
            assertTrue("...and not one more", !ore.hasUnminedDeposit(sites));

            double lifted = ore.extractIron(50000);
            check("mining takes ore out of the ground", lifted, 50000);
            check("...and the reserve falls",
                    ore.getIronReserveTonnes(), tonnesBefore + deposit.getIronTonnes() - 50000);

            // Finite means finite. A mine on an empty deposit lifts nothing and
            // still costs its payroll, which is the point of depletion.
            ore.extractIron(1e18);
            check("a deposit can be worked out", ore.getIronReserveTonnes(), 0);
            check("...and then yields nothing", ore.extractIron(1000), 0);
            assertTrue("...and supports no more mines", !ore.hasUnminedDeposit(0));
        }

        /* ============ 5f. the level rule ============ */
        /*
         * Jerus, after the hand-played run: buying ~200 parcels one click at a
         * time to reach 581 blocks was the single biggest time sink in playing
         * the game. Until 0.7.57 nothing smaller than a block and a floor that
         * rose a block for every forty bought answered it; from 0.7.57 to
         * 0.7.66 the size rule, a multiple of a block or of 1% of the city
         * drawn from the offer's id. On the block grid since 0.7.67 (spec-grid
         * star 2) the city's level does: its blocks are the largest of which
         * FACE_BLOCKS fit across a square of its area, an offer w x 2w of them
         * (or one level finer where its side has no room at its own), so an
         * offer is about 2 to 3% of the city at any size. Its ground is its
         * rectangle's free plots, counted plot by plot: the books to the plot.
         */
        System.out.println("\n--- the level rule ---");

        LandManager young = new LandManager();
        young.updateMarket(0);
        check("a new city's blocks are MIN_LEVEL's, 120 m", young.getMarket().getLevel(), LandGrid.MIN_LEVEL);
        check("...four plots a side", young.getMarket().getBlockPlots(), 1L << LandGrid.MIN_LEVEL);

        System.out.println("\n--- and the level grows with the city ---");

        LandManager grown = new LandManager();
        grown.updateMarket(0);
        grown.setOwnedSqFt(LandManager.STARTING_SQ_FT + 1_000 * LandManager.BLOCK_SQ_FT);
        grown.updateMarket(20000);
        CityLand grownLand = grown.getCityLand();
        int level = grownLand.level();
        check("a city of 9.6 km2 has the level FACE_BLOCKS blocks across it make", level,
                LandGrid.levelFor(grownLand.grid().ownedPlots()));
        assertTrue("...past a new city's", level > LandGrid.MIN_LEVEL);
        boolean levels = true, aspect = true, alignedBlocks = true, freeGround = true, booked = true;
        for (LandParcel p : grown.getListing()) {
            long bl = 1L << p.getLevel();
            levels &= p.getLevel() == level || p.getLevel() == Math.max(LandGrid.MIN_LEVEL, level - 1);
            aspect &= p.blocksDeep() <= 2 * p.blocksAcross() && p.blocksAcross() <= 2 * p.blocksDeep();
            alignedBlocks &= p.getX0() % bl == 0 && p.getY0() % bl == 0 && p.getX1() % bl == 0 && p.getY1() % bl == 0;
            freeGround &= grownLand.grid().unowned(p.getX0(), p.getY0(), p.getX1(), p.getY1()) > 0;
            double[] counted = freePlotsCounted(grownLand, p);
            for (int a = 0; a < CityLand.AREAS; a++) booked &= p.getKm2(a) == counted[a];
        }
        System.out.printf("   a city of %.2f km2 (%.2f dry), level %d (%.0f m blocks): %d offers, %d places waiting%n",
                grownLand.totalKm2(CityLand.TOTAL), LandManager.km2(grown.getOwnedSqFt()), level, (1L << level) * World.PLOT_M,
                grown.getListing().size(), LandMarket.OFFERS - grown.getListing().size());
        assertTrue("...every offer of blocks of its level, or one finer where its side has no room", levels);
        assertTrue("...whole blocks of the grid, never past 2:1", alignedBlocks && aspect);
        assertTrue("...each holding ground the city does not own yet", freeGround);
        assertTrue("...its books the plots of its rectangle the city does not own, counted plot by plot", booked);

        // EXACT AT EVERY SIZE (the orchestrator's decision, 2026-10-07): a rectangle of PARALLEL_TILES tiles or more is
        // counted over the machine's cores, from tiles' kept counts where the city owns none of a tile - and gives
        // what one core counting every plot gives, to the plot.
        long side = (long) Math.ceil(Math.sqrt(CityLand.PARALLEL_TILES)) * World.TILE;
        long bx0 = grownLand.grid().minX() - side / 2, by0 = grownLand.grid().minY() - side / 2;
        LandParcel big = new LandParcel(0, 0, 0, 5, bx0 + 3, by0 + 5, bx0 + side + 3, by0 + side + 5, null, null, null, 0, 0);
        long tBig = System.nanoTime();
        double[] fast = grownLand.groundOf(big.getX0(), big.getY0(), big.getX1(), big.getY1());
        double fastMs = (System.nanoTime() - tBig) / 1e6;
        tBig = System.nanoTime();
        double[] slow = freePlotsCounted(grownLand, big);
        double slowMs = (System.nanoTime() - tBig) / 1e6;
        boolean exactBig = true;
        for (int a = 0; a < CityLand.AREAS; a++) exactBig &= fast[a] == slow[a];
        System.out.printf("   a rectangle of %,d tiles round the city, not on tile lines: %.2f km2 free, %.2f dry; counted over the cores in %.0f ms,"
                + " plot by plot on one in %.0f ms%n", (side / World.TILE) * (side / World.TILE), fast[CityLand.TOTAL], fast[CityLand.DRY], fastMs, slowMs);
        assertTrue("a rectangle of PARALLEL_TILES tiles or more is counted over the cores to the plot, as one core counts it",
                exactBig && fast[CityLand.TOTAL] > 0 && fast[CityLand.TOTAL] < side * side * World.KM2_PER_PLOT);

        System.out.println("\n--- the offers survive a save, field for field ---");

        LandMarket reloaded = new LandMarket();
        reloaded.attach(grown.getCityLand());
        reloaded.restoreOffers(grown.getMarket().getOffersState(), grown.getMarket().getNextOfferId());
        boolean survived = reloaded.getListing().size() == grown.getListing().size();
        for (int i = 0; survived && i < grown.getListing().size(); i++) {
            survived = grown.getListing().get(i).same(reloaded.getListing().get(i));
        }
        assertTrue("...every field of every offer", survived);
        check("...and the next id", reloaded.getNextOfferId(), grown.getMarket().getNextOfferId());
        double[][] torn = grown.getMarket().getOffersState();
        int tornAt = 7 % torn.length;
        LandParcel tornOffer = grown.getListing().get(tornAt);
        torn[tornAt] = java.util.Arrays.copyOf(torn[tornAt], 5);
        LandMarket mended = new LandMarket();
        mended.attach(grown.getCityLand());
        mended.restoreOffers(torn, grown.getMarket().getNextOfferId());
        check("a record of the wrong width is dropped", mended.getListing().size(), grown.getListing().size() - 1);
        mended.update(grown.getOwnedSqFt(), grown.getAllocatedSqFt(), 20000);
        LandParcel relisted = mended.offerIn(tornOffer.getSide(), tornOffer.getPlace());
        boolean clear = relisted != null && touchesOwned(grown.getCityLand().grid(), relisted);
        for (LandParcel q : mended.getListing()) {
            if (relisted != null && q != relisted) clear &= !(q.getX0() < relisted.getX1() && relisted.getX0() < q.getX1()
                    && q.getY0() < relisted.getY1() && relisted.getY0() < q.getY1());
        }
        assertTrue("...and its place lists its next, against the city and apart from the others", clear);
        check("...under the next id", relisted == null ? -1 : relisted.getId(), grown.getMarket().getNextOfferId());

        /* ==================== 6. not affording it ==================== */
        System.out.println("\n--- an empty treasury ---");

        LandManager broke = new LandManager();
        broke.updateMarket(0);
        LandParcel offer = broke.getListing().get(0);

        double offerLocal = offer.localPrice(ForeignAccounts.OPENING_RATE);
        check("cannot afford it -> pays nothing",
                broke.buyParcel(offer.getId(), offerLocal - 1, 0), 0);
        check("...and gets nothing: the ground it was founded on still", broke.getOwnedSqFt(),
                LandManager.sqFt(broke.getCityLand().totalKm2(CityLand.DRY)));
        check("...and is not recorded", broke.getLandPurchasesThisMonth(), 0);
        assertTrue("...and it is still on offer",
                broke.getMarket().find(offer.getId()) != null);
        check("exactly enough does buy it",
                broke.buyParcel(offer.getId(), offerLocal, 0), offerLocal);

        /* ==================== 7. selling ==================== */
        System.out.println("\n--- selling to businesses ---");

        LandManager sell = new LandManager();

        check("opening price is $1/sq ft", sell.getPricePerSqFt(), .001 * PriceLevel.FACTOR);
        check("a 8,000 sq ft house plot", sell.priceFor(8000), 8 * PriceLevel.FACTOR);
        check("margin at the opening price", sell.getMarginPerSqFt(), (.001 - .0007) * PriceLevel.FACTOR);

        sell.recordSale(8000);
        check("sale recorded", sell.getLandSalesThisMonth(), 8 * PriceLevel.FACTOR);
        check("sq ft recorded", sell.getSqFtSoldThisMonth(), 8000);

        sell.recordSale(8000);
        check("sales accumulate over the month", sell.getLandSalesThisMonth(), 16 * PriceLevel.FACTOR);

        sell.clearMonth();
        check("cleared for the next month", sell.getLandSalesThisMonth(), 0);
        check("...sq ft too", sell.getSqFtSoldThisMonth(), 0);
        check("...and purchases", sell.getLandPurchasesThisMonth(), 0);

        // Clearing the month's flows must not touch the stock figures.
        check("owned survives the clear", sell.getOwnedSqFt(), LandManager.STARTING_SQ_FT);

        /* ==================== 8. the player's price ==================== */
        System.out.println("\n--- the price is the player's lever ---");

        sell.setPricePerSqFt(.003 * PriceLevel.FACTOR);
        check("price set", sell.getPricePerSqFt(), .003 * PriceLevel.FACTOR);
        check("the same plot now costs more", sell.priceFor(8000), 24 * PriceLevel.FACTOR);
        check("fatter margin", sell.getMarginPerSqFt(), (.003 - .0007) * PriceLevel.FACTOR);

        // Selling below cost is allowed - subsidising land to attract industry
        // is a real policy - but it must read as the loss it is.
        sell.setPricePerSqFt(.0004 * PriceLevel.FACTOR);
        assertTrue("below cost reads as a negative margin", sell.getMarginPerSqFt() < 0);

        sell.setPricePerSqFt(0);
        check("free land is allowed", sell.getPricePerSqFt(), 0);
        check("...and costs the buyer nothing", sell.priceFor(8000), 0);

        sell.setPricePerSqFt(-5);
        check("a negative price floors at zero", sell.getPricePerSqFt(), 0);

        /* ==================== 9. reset ==================== */
        System.out.println("\n--- new game ---");

        sell.allocate(1500000);
        sell.buyBlock(1e6);
        sell.setPricePerSqFt(.05 * PriceLevel.FACTOR);
        sell.reset();

        check("owned back to the start", sell.getOwnedSqFt(), LandManager.STARTING_SQ_FT);
        check("nothing allocated", sell.getAllocatedSqFt(), 0);
        check("no blocks bought", sell.getBlocksPurchased(), 0);
        check("price back to default", sell.getPricePerSqFt(), .001 * PriceLevel.FACTOR);
        check("block cost back to the first", sell.getNextBlockCost(), 70 * PriceLevel.FACTOR);
        check("no flows", sell.getLandSalesThisMonth(), 0);

        /* ============ 10. every building fits on a starting city ============ */
        System.out.println("\n--- the buildings themselves ---");

        BuildingManager bm = new BuildingManager();
        bm.initializeTemplates();

        boolean allHaveLand = true, seaHasNone = true;
        int atSea = 0;
        double biggest = 0;
        String biggestName = "";

        for (BuildingsTemplate t : bm.getTemplates()) {
            // ...the oil at sea (0.7.91) stands on none of the city's dry ground: an offshore platform, its wells, a pipeline.
            if (t.standsAtSea()) {
                atSea++;
                seaHasNone &= t.getLandSqFt() == 0;
                continue;
            }
            if (t.getLandSqFt() <= 0) {
                allHaveLand = false;
                System.out.println("  no footprint: " + t.getName());
            }
            if (t.getLandSqFt() > biggest) {
                biggest = t.getLandSqFt();
                biggestName = t.getName();
            }
        }

        assertTrue("every building on the ground has a footprint", allHaveLand);
        assertTrue("...and the three at sea none (0.7.91: the offshore platform, its wells, the crude pipeline)",
                seaHasNone && atSea == 3);
        System.out.printf("   largest: %s at %,.0f sq ft (%.1f blocks)%n",
                biggestName, biggest, biggest / LandManager.BLOCK_SQ_FT);

        // The opening ten blocks have to be enough for the player's first moves,
        // or the mechanic is a wall rather than a constraint.
        // THE OIL-FIRED PLANT, NOT THE COAL (PW2, 2026-11-23). Until PW2 the Coal Power Plant's 2M sq ft fitted here. The
        // study gives it 200 acres for its 325 MW (spec-electricity 2.3), 87 blocks, which no starting land holds, and Jerus,
        // asked whether the 30 blocks or the plant should move, kept both: "Well you just buy more land no? Obviously its not
        // going to fit". So the first plant the starting land holds is the Oil-Fired Plant (30 acres), and a coal plant
        // buys its ground (coalBuysItsGround(), below).
        LandManager fresh = new LandManager();
        BuildingsTemplate oilPlant = bm.getTemplateByName("Oil-Fired Plant");
        assertTrue("a power plant fits on the starting land: the oil-fired plant",
                fresh.canAllocate(oilPlant.getLandSqFt()));
        assertTrue("...and the coal plant does not: its ground is bought",
                !fresh.canAllocate(bm.getTemplateByName("Coal Power Plant").getLandSqFt()));

        double house = bm.getTemplateByName("House").getLandSqFt();
        check("the starting land holds this many houses",
                Math.floor(LandManager.STARTING_SQ_FT / house), 375);

        // Both utilities fit, and between them they take 21 of the 30 blocks -
        // so a player who builds power and water first has room for a materials
        // plant, and is out of land for another plant a few orders later. That
        // is the mechanic introducing itself.
        double bothUtilities = oilPlant.getLandSqFt()
                + bm.getTemplateByName("Water Treatment Plant").getLandSqFt();

        assertTrue("both utilities fit", fresh.canAllocate(bothUtilities));
        fresh.allocate(bothUtilities);
        check("...and leave nine of the thirty blocks, to the nearest block",
                Math.round(fresh.getAvailableBlocks()), BLOCKS_AFTER_POWER_AND_WATER);
        System.out.printf("   after power + water: %,.0f sq ft left (%.1f blocks)%n",
                fresh.getAvailableSqFt(), fresh.getAvailableBlocks());

        double materials = bm.getTemplateByName("Construction Materials Plant").getLandSqFt();
        assertTrue("...a materials plant then fits", fresh.canAllocate(materials));
        fresh.allocate(materials);
        assertTrue("...and then the land binds: a second oil-fired plant does not",
                !fresh.canAllocate(oilPlant.getLandSqFt()));

        coalBuysItsGround();

        /* ============ 11. the price is a density policy ============ */
        System.out.println("\n--- dear land should push developers upward ---");

        BuildingsTemplate detached = bm.getTemplateByName("House");
        BuildingsTemplate studio = bm.getTemplateByName("Studio Apartments");

        LandManager policy = new LandManager();

        // Cost of housing one resident, land included. Houses are cheap to
        // build and hungry for land; apartments are the reverse. Which one wins
        // is therefore a function of what land costs - which is the player's
        // lever, and the reason it is theirs to set.
        double cheapHouse = (detached.getCashCost()
                + policy.priceFor(detached.getLandSqFt())) / detached.getCapacity();
        double cheapFlat = (studio.getCashCost()
                + policy.priceFor(studio.getLandSqFt())) / studio.getCapacity();

        assertTrue("at the default price, sprawl is cheaper", cheapHouse < cheapFlat);
        System.out.printf("   $%.2f/resident in a house vs $%.2f in a studio%n",
                cheapHouse, cheapFlat);

        policy.setPricePerSqFt(.020);
        double dearHouse = (detached.getCashCost()
                + policy.priceFor(detached.getLandSqFt())) / detached.getCapacity();
        double dearFlat = (studio.getCashCost()
                + policy.priceFor(studio.getLandSqFt())) / studio.getCapacity();

        assertTrue("at $20/sq ft, density is cheaper", dearFlat < dearHouse);
        System.out.printf("   $%.2f/resident in a house vs $%.2f in a studio%n",
                dearHouse, dearFlat);

        inDollars();
        bothWays();
        inSquareKilometres();
        whenShort();
        severalAtOnce();
        theOfficesFigures();
        crowdedNotBig();
        onTheWorld();
        savedAndLoaded();
        converted();
        groundKeptAhead();
        ironAWholeFieldAtATime();
        inThePlayersUnits();
        zonesOnTheLedger();
        byType();
        cutAndCleared();
        byRelief();
        playersGround();
        theOreCard();
        theCentresStamp();
        waterReceiptsAndBestDry();
        quickPicksAndNoHouses();

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ==================================================================
       10b. A COAL PLANT BUYS ITS GROUND (PW2, 2026-11-23)

       Jerus, asked whether the starting land or the study's 200-acre coal plant should move: "Well you just buy more land
       no? Obviously its not going to fit". A coal plant ordered on the starting land is short of ground: the order is
       refused NO_LAND and nothing is placed. The city buys the shortfall from the land office's bare ground, offer by
       offer as AutoBuilder's THE GROUND ITS ORDERS NEED picks them (AutoBuilder.shortcutOffer()): no offer covers 200
       acres, and the 24 standing hold less, so the most bare ground a dollar, the place's next offer listed after
       each, until what is left is covered. It pays the office once for each, and the same order is placed. Both sides
       are caused through the model's inputs: the founding's own ground, then the offers bought. Section 10 calls it.
       ================================================================== */

    /** The blocks of the starting land's thirty that power and water leave, to the nearest block: nine (PW2: the Oil-Fired Plant's 30 acres and the water works' 800,000 sq ft). */
    static final int BLOCKS_AFTER_POWER_AND_WATER = 9;

    static void coalBuysItsGround() {
        System.out.println("\n--- a coal plant on the starting land buys its ground ---");

        Game g = new Game(GameFiles.scratch("landcheck-coal"));
        quietly(() -> { g.newGame(); g.setCashForTest(Founding.WEALTHY_CASH); g.toggleNextMonth(); });
        BuildingManager bm = g.getBuildingManager();
        LandManager land = g.getLandManager();
        BuildingsTemplate coal = bm.getTemplateByName("Coal Power Plant");
        assertTrue("fixture: the founding owns water, so the cooling gate passes the plant", g.hasCoolingFor(coal));
        assertTrue("fixture: the city pays for land from its cash, converting", !g.isLandPaidFromVault());

        double lacking = g.landNeededFor(coal, 1) - land.getAvailableSqFt();
        assertTrue("short of ground: the plant needs more than the starting land has free", lacking > 0);
        System.out.printf("   the plant needs %,.0f sq ft; the city has %,.0f free%n",
                g.landNeededFor(coal, 1), land.getAvailableSqFt());
        int sites = bm.siteKeysOnSite().size();
        double owned = land.getOwnedSqFt(), cashBefore = g.getCash();
        Game.BuildResult[] r = new Game.BuildResult[1];
        quietly(() -> r[0] = g.buildStack(coal, 1, false));
        assertTrue("...so the order is refused NO_LAND", r[0] == Game.BuildResult.NO_LAND);
        assertTrue("...and nothing is placed, bought or paid",
                bm.siteKeysOnSite().size() == sites && land.getOwnedSqFt() == owned && g.getCash() == cashBefore);

        // The 24 offers standing hold less than the shortfall, so the plan is bought in turn, as the office lists each
        // place's next offer after a purchase (LandManager.buyParcel()): AutoBuilder.shortcutOffer(), the bare offer
        // that covers what is left, or with none the most bare ground a dollar.
        double rate = g.getForeignAccounts().getRate();
        double pending = g.getForeignAccounts().getLandUsdPending();
        double cash = g.getCash();
        double[] pools = MoneyAudit.pools(g);
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        double usd = 0, sqFt = 0;
        int tries = 0, bought = 0;
        boolean bare = true;
        for (double lack = lacking; lack > 0 && tries < 4 * LandMarket.OFFERS; tries++) {
            LandParcel p = AutoBuilder.shortcutOffer(g, lack, java.util.Set.of());
            if (p == null) break;
            bare &= LandMarket.bareGround(p);
            ids.add(p.getId());
            usd += p.getPriceUsd();
            sqFt += p.getSizeSqFt();
            int[] one = new int[1];
            quietly(() -> one[0] = g.buyLandParcels(java.util.List.of(p.getId())));
            bought += one[0];
            if (one[0] != 1) break;
            lack = g.landNeededFor(coal, 1) - land.getAvailableSqFt();
        }
        double[] shift = moved(pools, MoneyAudit.pools(g));
        double paid = cash - g.getCash();
        System.out.printf("   %d offers bought, %,.0f sq ft for the %,.0f lacking%n", bought, sqFt, lacking);
        assertTrue("the land office's bare ground covers the shortfall, offer by offer",
                g.landNeededFor(coal, 1) <= land.getAvailableSqFt());
        assertTrue("...every offer bare ground, bought once", bare && bought == ids.size() && bought > 1);
        check("...the city paying the office their price, usd x rate", paid, usd * rate);
        check("...the office owed their dollars once", g.getForeignAccounts().getLandUsdPending() - pending, usd);
        double others = 0;
        for (int i = 1; i < shift.length; i++) others += Math.abs(shift[i]);
        check("...the city's pool fell by exactly that - money across the edge", shift[0], -paid);
        check("...and no other pool took it", others, 0);
        check("...and the city owns their ground", land.getOwnedSqFt() - owned, sqFt);

        quietly(() -> r[0] = g.buildStack(coal, 1, false));
        assertTrue("on the ground bought, the same order is placed", r[0] == Game.BuildResult.SUCCESS);
        assertTrue("...a site on", bm.siteKeysOnSite().size() == sites + 1);

        quietly(g::toggleNextMonth);
        assertTrue("the month after closes its audit", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
        check("...its budget carries the land once, at what the city paid",
                g.getEconomyManager().getNationalAccounts().getLandPurchases(), paid);
        check("...for their dollars, once", g.getForeignAccounts().getLandUsdThisMonth(), usd);
    }

    /* =====================================================================
       LM1: THE FOUNDING'S WATER IS ONE PATCH (2026-11-11, Jerus's city 7.8 km
       west-northwest of Stockholm). CityLand.freshPatch() takes the fresh
       plots a block holds as a function, so the fixtures paint a map of
       them: blocks of the default level round a site in the middle of the
       world, rings of dry ground on it that hold none unless a fixture says
       so, and the lake's centre at the site, as on an Earth world. Each
       fixture is built to cause its condition and asserts that it does.
       (a)-(d) are freshPatch(): the Stockholm shape, a river alone, a lake
       against the rings, the default world. (e) is freshWater(), which
       widens the square a block at a time to FRESH_PATCH_MOST where
       FRESH_PATCH holds too little: a wide river that needs more than
       FRESH_PATCH and stops at the first half-side that holds the target,
       a river too thin even at FRESH_PATCH_MOST that takes its best patch,
       and (a)'s map, which is not widened.
       ===================================================================== */

    /** A painted map of fresh plots a block (by CityLand.blockKey()), as CityLand.freshPatch() reads one. */
    static java.util.function.LongBinaryOperator painted(java.util.Map<Long, Long> map) {
        return (bx, by) -> map.getOrDefault(CityLand.blockKey(bx, by), 0L);
    }

    /** Whether the blocks (CityLand.blockKey()s) are one piece, each edge to edge with another. */
    static boolean onePiece(java.util.Collection<Long> blocks) {
        if (blocks.isEmpty()) return true;
        java.util.Set<Long> in = new java.util.HashSet<>(blocks), seen = new java.util.HashSet<>();
        java.util.ArrayDeque<Long> todo = new java.util.ArrayDeque<>();
        long first = in.iterator().next();
        seen.add(first);
        todo.add(first);
        while (!todo.isEmpty()) {
            long k = todo.poll();
            for (long[] d : new long[][] { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } }) {
                long nk = CityLand.blockKey((k >> 32) + d[0], (int) k + d[1]);
                if (in.contains(nk) && seen.add(nk)) todo.add(nk);
            }
        }
        return seen.size() == in.size();
    }

    /** The fresh plots the blocks (CityLand.blockKey()s) hold on a map. */
    static long freshOn(java.util.Collection<Long> blocks, java.util.Map<Long, Long> map) {
        long n = 0;
        for (long k : blocks) n += map.getOrDefault(k, 0L);
        return n;
    }

    /** Whether every block lies within `patch` blocks of the first, L-infinity: the square the patch grew in. */
    static boolean inSquareOfFirst(java.util.List<Long> blocks, long patch) {
        long first = blocks.get(0);
        for (long k : blocks) if (Math.abs((k >> 32) - (first >> 32)) > patch || Math.abs((int) k - (int) first) > patch) return false;
        return true;
    }

    /**
     * What the best patch on a map holds, worked out apart from the model: from each fresh block as a seed, the fresh
     * blocks edge to edge with it inside its square of `patch` blocks, which is all a patch takes when no target stops it.
     */
    static long bestSquareHolds(java.util.Map<Long, Long> map, long patch) {
        long best = 0;
        for (long seed : map.keySet()) {
            java.util.Set<Long> in = new java.util.HashSet<>(java.util.List.of(seed));
            java.util.ArrayDeque<Long> todo = new java.util.ArrayDeque<>(java.util.List.of(seed));
            while (!todo.isEmpty()) {
                long k = todo.poll();
                for (long[] d : new long[][] { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } }) {
                    long bx = (k >> 32) + d[0], by = (int) k + d[1];
                    if (Math.abs(bx - (seed >> 32)) > patch || Math.abs(by - (int) seed) > patch) continue;
                    long nk = CityLand.blockKey(bx, by);
                    if (map.containsKey(nk) && in.add(nk)) todo.add(nk);
                }
            }
            best = Math.max(best, freshOn(in, map));
        }
        return best;
    }

    static void theFoundingsWaterIsOnePatch(CityLand opening, int r0) {
        System.out.println("\n--- LM1: the founding's water is one patch ---");
        long b = 1L << opening.level(), last = World.SIDE / b - 1, reach = (CityLand.FRESH_REACH + b - 1) / b, patch = CityLand.FRESH_PATCH;
        long target = (long) Math.ceil(LandManager.FOUNDING_FRESH_KM2 / World.KM2_PER_PLOT - LandDrawing.WHOLE_PLOT);
        long sbx = last / 2, sby = last / 2;
        double lx = sbx * b + b / 2.0, ly = sby * b + b / 2.0;
        java.util.Set<Long> rings = new java.util.HashSet<>();
        for (long dx = -2; dx <= 2; dx++) for (long dy = -2; dy <= 2; dy++) rings.add(CityLand.blockKey(sbx + dx, sby + dy));
        // A lake of whole blocks, in blocks round its centre: it fits a square of 2 * FRESH_PATCH + 1 blocks and holds more than the target there.
        double lakeRadius = 3.6;
        // The Stockholm city's river winds at least this many blocks between its lakes (its strip was over a hundred).
        long winds = 30;

        /* (a) the Stockholm city's shape: two lakes joined by a river one plot wide that winds far, the nearest of it about 12 blocks off */
        java.util.Map<Long, Long> river = new java.util.LinkedHashMap<>(), both = new java.util.HashMap<>();
        long prev = -15;
        for (long x = -13; x <= 16; x++) {
            long y = Math.round(-15 + 3 * Math.sin(x / 2.0));
            for (long yy = Math.min(prev, y); yy <= Math.max(prev, y); yy++) river.put(CityLand.blockKey(sbx + x, sby + yy), b);
            prev = y;
        }
        for (long yy = prev; yy <= 11; yy++) river.put(CityLand.blockKey(sbx + 16, sby + yy), b);
        both.putAll(river);
        java.util.Set<Long> lakes = new java.util.HashSet<>();
        for (double[] c : new double[][] { { -17, -15 }, { 16, 15 } }) {
            for (long dx = (long) c[0] - 5; dx <= c[0] + 5; dx++) for (long dy = (long) c[1] - 5; dy <= c[1] + 5; dy++) {
                if (Math.hypot(dx - c[0], dy - c[1]) > lakeRadius) continue;
                both.put(CityLand.blockKey(sbx + dx, sby + dy), b * b);
                lakes.add(CityLand.blockKey(sbx + dx, sby + dy));
            }
        }
        double nearestRiver = Double.MAX_VALUE, nearestLake = Double.MAX_VALUE;
        long nearestFresh = Long.MIN_VALUE;
        for (long k : both.keySet()) {
            double d = Math.hypot((k >> 32) - sbx, (int) k - sby);
            if (lakes.contains(k)) nearestLake = Math.min(nearestLake, d); else nearestRiver = Math.min(nearestRiver, d);
            if (nearestFresh == Long.MIN_VALUE || d < Math.hypot((nearestFresh >> 32) - sbx, (int) nearestFresh - sby)) nearestFresh = k;
        }
        assertTrue("the fixture: a river one plot wide (a block of it holds its side in fresh plots) that winds " + winds + " blocks and more",
                river.size() >= winds && river.values().stream().allMatch(v -> v == b));
        assertTrue("...its nearest point nearer the site than either lake, and so the fresh block nearest the lake's centre a river block",
                nearestRiver < nearestLake && !lakes.contains(nearestFresh));
        System.out.printf("   %d river blocks, the nearest %.1f blocks from the site; the lakes' %d blocks, the nearest %.1f; the target %d plots, reach %d blocks%n",
                river.size(), nearestRiver, lakes.size(), nearestLake, target, reach);
        java.util.List<Long> water = CityLand.freshPatch(painted(both), rings, sbx, sby, reach, last, lx, ly, b, target, patch);
        long held = freshOn(water, both), inLakes = freshOn(water.stream().filter(lakes::contains).toList(), both);
        long riverBest = bestSquareHolds(river, patch);
        System.out.printf("   the patch: %d blocks holding %d plots, %d of them in a lake; the river alone, its best patch holds %d%n",
                water.size(), held, inLakes, riverBest);
        assertTrue("...the river alone could not hold the target in a patch, its best holds less: the water has to come from a lake", riverBest < target);
        assertTrue("the Stockholm shape: the patch reaches the target", held >= target);
        assertTrue("...is one piece, edge to edge, outside the rings", onePiece(water) && water.stream().noneMatch(rings::contains));
        assertTrue("...lies inside the square of 2 * FRESH_PATCH + 1 blocks round its first block", inSquareOfFirst(water, patch));
        assertTrue("...starts in a lake and not on the river that was nearest, and holds more lake than river",
                lakes.contains(water.get(0)) && water.get(0) != nearestFresh && inLakes > held - inLakes);

        /* (b) a river and no lake: its best patch, whatever the target */
        java.util.List<Long> bank = CityLand.freshPatch(painted(river), rings, sbx, sby, reach, last, lx, ly, b, target, patch);
        long bankHeld = freshOn(bank, river);
        System.out.printf("   river only: a patch of %d blocks holding %d plots of the target's %d (the best square of the river holds %d)%n",
                bank.size(), bankHeld, target, riverBest);
        assertTrue("a river and no lake: the patch holds less than the target", !bank.isEmpty() && bankHeld < target);
        assertTrue("...it is the river's best patch: what the best seed's square holds of the river edge to edge with it", bankHeld == riverBest);
        assertTrue("...one piece inside the square of 2 * FRESH_PATCH + 1 blocks round its first block", onePiece(bank) && inSquareOfFirst(bank, patch));
        assertTrue("...and no river and no lake takes nothing",
                CityLand.freshPatch(painted(new java.util.HashMap<>()), rings, sbx, sby, reach, last, lx, ly, b, target, patch).isEmpty());

        /* (c) a lake edge to edge with the rings and partly in them: the patch touches the rings, so the centre is one piece */
        java.util.Map<Long, Long> shore = new java.util.HashMap<>();
        for (long dx = -2; dx <= 11; dx++) for (long dy = -5; dy <= 5; dy++) {
            if (Math.hypot(dx - 5, dy) <= lakeRadius) shore.put(CityLand.blockKey(sbx + dx, sby + dy), b * b);
        }
        long ringsHold = 0;
        boolean edgeToEdge = false;
        for (long k : shore.keySet()) {
            if (rings.contains(k)) ringsHold += shore.get(k);
            else for (long[] d : new long[][] { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } }) edgeToEdge |= rings.contains(CityLand.blockKey((k >> 32) + d[0], (int) k + d[1]));
        }
        java.util.List<Long> beach = CityLand.freshPatch(painted(shore), rings, sbx, sby, reach, last, lx + 5 * b, ly, b, target, patch);
        long beachHeld = freshOn(beach, shore);
        java.util.List<Long> centre = new java.util.ArrayList<>(rings);
        centre.addAll(beach);
        System.out.printf("   a lake against the rings: they hold %d plots of it, the patch %d blocks and %d more, for the target's %d%n", ringsHold, beach.size(), beachHeld, target);
        assertTrue("the fixture: a lake with blocks in the rings and blocks edge to edge with them, the rings holding some of its water", ringsHold > 0 && edgeToEdge);
        assertTrue("a lake against the rings: the rings' water counts, so the centre reaches the target with a patch that holds less",
                ringsHold + beachHeld >= target && beachHeld < target);
        assertTrue("...the patch touches the rings, so the centre is one piece", !beach.isEmpty() && onePiece(centre));
        assertTrue("...inside the square of 2 * FRESH_PATCH + 1 blocks round its first block", inSquareOfFirst(beach, patch));
        assertTrue("...and rings that hold the target already take no water",
                CityLand.freshPatch(painted(shore), rings, sbx, sby, reach, last, lx + 5 * b, ly, b, ringsHold, patch).isEmpty());

        /* (d) the default world: its water, the blocks after the rings, is one patch inside FRESH_PATCH of its first block */
        java.util.List<Long> lake = new java.util.ArrayList<>();
        for (int i = r0; i < opening.centreRects().size(); i++) {
            LandGrid.Fill f = opening.centreRects().get(i);
            lake.add(CityLand.blockKey(f.x0() >> opening.level(), f.y0() >> opening.level()));
        }
        System.out.printf("   the default world: %d blocks of water, %.4f km2 of fresh water in the centre (FOUNDING_FRESH_KM2 %.4f)%n",
                lake.size(), opening.centreKm2(CityLand.FRESH), LandManager.FOUNDING_FRESH_KM2);
        assertTrue("the default world's water is one patch inside FRESH_PATCH of its first block", !lake.isEmpty() && onePiece(lake) && inSquareOfFirst(lake, patch));
        assertTrue("...holding FOUNDING_FRESH_KM2, and less than a block more", opening.centreKm2(CityLand.FRESH) >= LandManager.FOUNDING_FRESH_KM2
                && opening.centreKm2(CityLand.FRESH) - LandManager.FOUNDING_FRESH_KM2 < b * b * World.KM2_PER_PLOT);

        /* (e) the square widens where FRESH_PATCH holds too little (freshWater()): to the first half-side that holds the target, to FRESH_PATCH_MOST's best where none does, and not at all where FRESH_PATCH holds it */
        long most = CityLand.FRESH_PATCH_MOST;
        // e1: a river four blocks across, each block holding the same share of its plots, the share such that the target is held at a half-side of FRESH_PATCH + 2 and (checked below, not assumed) not a block narrower
        long rows = 4, intended = patch + 2, across = rows * (2 * intended + 1);
        long share = (target + across - 1) / across;
        java.util.Map<Long, Long> wide = new java.util.HashMap<>();
        for (long x = -14; x <= 14; x++) for (long y = 4; y < 4 + rows; y++) wide.put(CityLand.blockKey(sbx + x, sby + y), share);
        long wideRings = freshOn(rings, wide), wide3 = bestSquareHolds(wide, patch), needs = 0;
        for (long r = patch; r <= most && needs == 0; r++) if (wideRings + bestSquareHolds(wide, r) >= target) needs = r;
        System.out.printf("   a wide river: %d blocks of %d of their %d plots; the best square holds %d at %d blocks, the target %d plots; the least half-side that holds it is %d (%d held there, %d one block narrower)%n",
                wide.size(), share, b * b, wide3, patch, target, needs, needs > 0 ? bestSquareHolds(wide, needs) : -1, needs > patch ? bestSquareHolds(wide, needs - 1) : -1);
        assertTrue("the fixture: a river " + rows + " blocks across whose blocks hold no more than a block does, and the rings none of it",
                share >= 1 && share <= b * b && wideRings == 0 && wide.keySet().stream().noneMatch(rings::contains));
        assertTrue("...the square of FRESH_PATCH blocks holds less than the target", wideRings + wide3 < target);
        assertTrue("...but some square of at most FRESH_PATCH_MOST blocks holds it, the least a half-side r over FRESH_PATCH", needs > patch && needs <= most);
        java.util.List<Long> widened = CityLand.freshWater(painted(wide), rings, sbx, sby, reach, last, lx, ly, b, target);
        long widenedHeld = freshOn(widened, wide);
        System.out.printf("   freshWater: %d blocks holding %d plots after widening to r = %d%n", widened.size(), widenedHeld, needs);
        assertTrue("a river FRESH_PATCH could not hold: freshWater's patch reaches the target", wideRings + widenedHeld >= target);
        assertTrue("...is one piece, edge to edge, outside the rings", onePiece(widened) && widened.stream().noneMatch(rings::contains));
        assertTrue("...lies inside the square of 2 * r + 1 blocks round its first block", inSquareOfFirst(widened, needs));
        assertTrue("...and the square of r - 1 could not hold it, so it widened and stopped at the first that does",
                wideRings + bestSquareHolds(wide, needs - 1) < target && !inSquareOfFirst(widened, needs - 1)
                && widened.equals(CityLand.freshPatch(painted(wide), rings, sbx, sby, reach, last, lx, ly, b, target, needs)));

        // e2: the river of (a), one plot wide, too thin to hold the target in any square up to FRESH_PATCH_MOST
        long thinRings = freshOn(rings, river), thin3 = bestSquareHolds(river, patch), thinMost = bestSquareHolds(river, most);
        java.util.List<Long> thinWater = CityLand.freshWater(painted(river), rings, sbx, sby, reach, last, lx, ly, b, target);
        long thinHeld = freshOn(thinWater, river);
        System.out.printf("   a thin river: the best square holds %d at %d blocks and %d at %d, the target %d plots; freshWater takes %d blocks holding %d%n",
                thin3, patch, thinMost, most, target, thinWater.size(), thinHeld);
        assertTrue("the fixture: a river one plot wide holds less than the target even in the square of FRESH_PATCH_MOST blocks", thinRings + thinMost < target);
        assertTrue("...and more there than in the square of FRESH_PATCH blocks, so widening takes more", thinMost > thin3);
        assertTrue("a river too thin for the target: freshWater is freshPatch at FRESH_PATCH_MOST, the widest square's best patch",
                thinWater.equals(CityLand.freshPatch(painted(river), rings, sbx, sby, reach, last, lx, ly, b, target, most)));
        assertTrue("...holding the widest square's best, short of the target, and more than FRESH_PATCH's best",
                thinHeld == thinMost && thinRings + thinHeld < target && thinHeld > thin3);
        assertTrue("...one piece inside the square of 2 * FRESH_PATCH_MOST + 1 blocks round its first block", onePiece(thinWater) && inSquareOfFirst(thinWater, most));

        // e3: (a)'s map, where the square of FRESH_PATCH blocks reaches the target: no widening
        java.util.List<Long> stays = CityLand.freshWater(painted(both), rings, sbx, sby, reach, last, lx, ly, b, target);
        System.out.printf("   (a)'s map: freshWater takes %d blocks, as freshPatch at FRESH_PATCH does (%d)%n", stays.size(), water.size());
        assertTrue("the Stockholm shape, where the square of FRESH_PATCH blocks holds the target: freshWater is freshPatch at FRESH_PATCH, the same blocks in the same order",
                held >= target && stays.equals(water));
    }

    /* ==================================================================
       18. CROWDED, NOT BIG, AND THE DOLLAR'S OWN INFLATION (0.7.55)

       Jerus: "Yes for land price do that, but tie it to inflation as well,
       usd inflation not domestic inflation." The premium on the ground is
       the city's crowding - its people per square kilometre of the land it
       owns - so a city a million times bigger and as crowded is quoted
       exactly what the small one is; and the dollar price is the base at
       the world's price level, which the city's own price level does not
       reach. A town of 6,000 people on 330 blocks (1,957 a square kilometre,
       city600's crowding) against the same a million times over: six billion
       people. Since 0.7.67 the copy's land is the town's records with its
       books a million times over (timesOver()), as ScaleCheck's copies are:
       its ground is counted plot by plot, and three million square
       kilometres drawn and counted is minutes, not a harness's seconds.
       ================================================================== */
    static void crowdedNotBig() {
        System.out.println("\n--- the premium is crowding, not size ---");

        LandManager town = new LandManager();
        town.setOwnedSqFt(LandManager.STARTING_SQ_FT + 300 * LandManager.BLOCK_SQ_FT);
        town.allocate(town.getOwnedSqFt() * .9);
        town.updateMarket(6_000);
        long k = 1_000_000;
        LandManager metropolis = timesOver(town, k);
        metropolis.allocate(town.getAllocatedSqFt() * k);
        metropolis.updateMarket(6_000L * k);
        System.out.printf("   %,d people on %.2f km2 against %,d on %,.0f km2: %,.1f and %,.1f a km2%n",
                6_000, LandManager.km2(town.getOwnedSqFt()), 6_000L * k, LandManager.km2(metropolis.getOwnedSqFt()),
                town.getCrowding(), metropolis.getCrowding());
        assertTrue("fixture: the town is crowded enough to pay a premium",
                town.getCrowdingPremium() > 2);
        near("two cities equally crowded have the same premium", metropolis.getCrowdingPremium(),
                town.getCrowdingPremium(), 1e-12);
        near("...the world asks them the same dollars a sq ft", metropolis.getGroundUsdPerSqFt(),
                town.getGroundUsdPerSqFt(), 1e-12);
        near("...and their businesses pay the same", metropolis.getPricePerSqFt(), town.getPricePerSqFt(), 1e-12);

        LandManager crowded = new LandManager();
        crowded.setOwnedSqFt(town.getOwnedSqFt());
        crowded.allocate(town.getAllocatedSqFt());
        crowded.updateMarket(12_000);
        assertTrue("twice the people on the same ground pays more", crowded.getCrowdingPremium() > town.getCrowdingPremium());
        LandManager spread = new LandManager();
        spread.setOwnedSqFt(town.getOwnedSqFt() * 2);
        spread.allocate(town.getAllocatedSqFt());
        spread.updateMarket(6_000);
        assertTrue("...and the same people on twice the ground pays less", spread.getCrowdingPremium() < town.getCrowdingPremium());
        near("the premium is the curve's at the city's crowding", town.getCrowdingPremium(),
                LandMarket.crowdingPremium(6_000 / LandManager.km2(town.getOwnedSqFt())), 1e-15);
        near("...half way to the ceiling at CROWDING_MIDPOINT", LandMarket.crowdingPremium(LandMarket.CROWDING_MIDPOINT),
                (1 + LandMarket.CROWDING_CEILING) / 2, 1e-15);
        check("...and nothing on an empty city", LandMarket.crowdingPremium(0), 1);
        near("...and the ceiling at the limit", LandMarket.crowdingPremium(Double.POSITIVE_INFINITY),
                LandMarket.CROWDING_CEILING, 1e-15);

        System.out.println("\n--- the dollar price follows the world's prices, not the city's ---");

        double[] usPrices = { 1.0 };
        LandManager office = new LandManager(() -> ForeignAccounts.OPENING_RATE, () -> usPrices[0]);
        office.setOwnedSqFt(town.getOwnedSqFt());
        office.allocate(town.getAllocatedSqFt());
        office.updateMarket(6_000);
        double usd = office.getGroundUsdPerSqFt(), anchor = office.getMarket().getMarketPricePerSqFt();
        near("the parts: the base x the world's level x the premium", usd,
                LandMarket.openingUsdPerSqFt() * office.getUsPriceLevel() * office.getCrowdingPremium(), 1e-15);

        usPrices[0] = 1.25;
        office.updateMarket(6_000);
        near("US prices up 25%: the dollar price up 25%", office.getGroundUsdPerSqFt(), usd * 1.25, 1e-12);
        near("...what the treasury pays with it, at the same rate", office.getAcquisitionCostPerSqFt(),
                usd * 1.25 * ForeignAccounts.OPENING_RATE, 1e-12);
        near("...and the businesses' anchor not at all", office.getMarket().getMarketPricePerSqFt(), anchor, 1e-12);

        // The city's own inflation: the money constants struck at three times
        // the price level (seedConstants() takes the unit over the expected
        // level, Game.restrikeMoneyConstants()).
        office.seedConstants(1 / 3.0);
        office.updateMarket(6_000);
        near("the city's prices tripled: the dollar price is where the world put it",
                office.getGroundUsdPerSqFt(), usd * 1.25, 1e-12);
        near("...while the businesses' anchor follows the city's own prices",
                office.getMarket().getMarketPricePerSqFt(), anchor * 3, 1e-12);

        // Saved with the prices, so the office can name them after a load.
        LandMarket back = new LandMarket();
        back.restorePriceState(office.getMarket().getPriceState());
        near("the parts survive a save: the crowding", back.getCrowding(), office.getCrowding(), 0);
        near("...the premium", back.getCrowdingPremium(), office.getCrowdingPremium(), 0);
        near("...and the world's level", back.getUsPriceLevel(), 1.25, 0);
        LandMarket older = new LandMarket();
        double[] four = java.util.Arrays.copyOf(office.getMarket().getPriceState(), 4);
        older.restorePriceState(four);
        near("a save from before reads its price as the premium, at US prices of 1",
                older.getCrowdingPremium() * older.getUsPriceLevel(), office.getGroundUsdPerSqFt() / LandMarket.openingUsdPerSqFt(), 1e-12);
    }

    /**
     * A land office holding a city's land k times over, by its records (0.7.67):
     * the town's blocks, holdings and offers, each holding's five areas and
     * its forest's timber times k, and the figure times k - a copy K times
     * over as ScaleCheck's scaler writes one, which no harness can draw.
     */
    static LandManager timesOver(LandManager town, long k) {
        CityLand t = town.getCityLand();
        double[] centre = t.centreState();
        int timber = CityLand.AREAS + CityLand.KINDS + Resource.FOREST.ordinal();
        for (int a = 0; a < CityLand.AREAS; a++) centre[a] *= k;
        centre[timber] *= k;
        double[][] holdings = t.holdingsState();
        int at = LandParcel.PURCHASE_FIELDS - 2 * CityLand.KINDS - CityLand.AREAS - 2;
        for (double[] row : holdings) {
            for (int a = 0; a < CityLand.AREAS; a++) row[at + a] *= k;
            row[at + timber] *= k;
        }
        LandManager copy = new LandManager();
        copy.install(CityLand.restore(t.seed(), centre, t.centreRectsState(), holdings, t.partFieldsState(), null),
                town.getDepletionState(), town.getWorldTotalsState(), town.getWorldSeaTheta());
        copy.getMarket().restoreOffers(town.getMarket().getOffersState(), town.getMarket().getNextOfferId());
        copy.restoreOwnedSqFt(town.getOwnedSqFt() * k);
        return copy;
    }

    /* ==================================================================
       12. LAND IS PRICED IN DOLLARS (0.7.6)

       Jerus: "when you buy land, make it so that it costs USD not domestic
       currency". A land office reading a rate that moves under it: the
       listing's dollar prices stay put, what they cost here is exactly
       usd x rate on the day, and what businesses pay does not read the
       rate at all. Against a twin at the founding rate, so "does not move"
       is measured against something.
       ================================================================== */
    static void inDollars() {
        System.out.println("\n--- land is priced in dollars; what it costs here is the day's rate ---");

        double[] rate = { ForeignAccounts.OPENING_RATE };
        LandManager dollars = new LandManager(() -> rate[0]);
        dollars.updateMarket(0);
        LandManager atPar = new LandManager();
        atPar.updateMarket(0);
        LandParcel held = dollars.getListing().get(2);
        double heldUsd = held.getPriceUsd();

        rate[0] = 1.6;
        dollars.updateMarket(0);
        check("a listed parcel's dollar price does not move when the rate does",
                dollars.getMarket().find(held.getId()).getPriceUsd(), heldUsd);
        check("...nor the office's ground price in dollars",
                dollars.getGroundUsdPerSqFt(), atPar.getGroundUsdPerSqFt());
        check("...while what it quotes here is that at today's rate",
                dollars.getAcquisitionCostPerSqFt(), dollars.getGroundUsdPerSqFt() * 1.6);
        check("...and what businesses pay does not read the rate at all",
                dollars.getPricePerSqFt(), atPar.getPricePerSqFt());
        check("...so the margin carries the currency",
                dollars.getMarginPerSqFt(),
                dollars.getPricePerSqFt() - dollars.getGroundUsdPerSqFt() * 1.6);

        double paid = dollars.buyParcel(held.getId(), 1e9, 0);
        check("what a parcel costs is exactly its dollars times the rate", paid, heldUsd * 1.6);
        check("...and that is what the month's land purchases carry",
                dollars.getLandPurchasesThisMonth(), heldUsd * 1.6);
        LandParcel next = dollars.getListing().get(0);
        check("...and a parcel it cannot pay that for is refused",
                dollars.buyParcel(next.getId(), next.getPriceUsd() * 1.6 - 1, 0), 0);

        // A reform divides the local money; the dollars are the world's.
        java.util.List<LandParcel> board = dollars.getListing();
        double saleBefore = dollars.getPricePerSqFt();
        double groundBefore = dollars.getGroundUsdPerSqFt();
        dollars.redenominate(.01);
        boolean sameBoard = board.size() == dollars.getListing().size();
        for (int i = 0; sameBoard && i < board.size(); i++) {
            sameBoard = board.get(i).getId() == dollars.getListing().get(i).getId()
                    && board.get(i).getPriceUsd() == dollars.getListing().get(i).getPriceUsd();
        }
        assertTrue("a currency reform leaves the listing's dollar prices alone", sameBoard);
        check("...and the office's dollar ground price",
                dollars.getGroundUsdPerSqFt(), groundBefore);
        check("...while what businesses pay is reformed with every local price",
                dollars.getPricePerSqFt(), saleBefore * .01);
    }

    /* ==================================================================
       13. THE TWO WAYS TO PAY (0.7.6)

       Jerus: "a little toggle at the top to choose, when you buy land, to
       use up your USD reserves or to convert cash into usd exactly to buy
       the land, and the default is that you convert." Two cities founded
       the same way and ticked once (so the purchase is in an ordinary
       window, not the founding one), the rate held at 1.60 so local money
       and dollars differ - and neither currency defends itself with its
       vault, so the only difference between them is the way they paid.
       ================================================================== */
    static Game dollarCity(String label) {
        Game g = new Game(GameFiles.scratch(label));
        quietly(() -> { g.newGame(); g.toggleNextMonth(); });
        g.getForeignAccounts().pinRate(1.6);
        return g;
    }

    static double[] moved(double[] before, double[] after) {
        double[] m = new double[before.length];
        for (int i = 0; i < m.length; i++) m[i] = after[i] - before[i];
        return m;
    }

    static void bothWays() throws Exception {
        System.out.println("\n--- converting: the treasury buys the dollars and pays them over ---");

        Game convert = dollarCity("landcheck-convert");
        Game vault = dollarCity("landcheck-vault");
        assertTrue("fixture: a new city converts by default", !convert.isLandPaidFromVault());
        vault.setLandPaidFromVault(true);

        LandParcel plot = convert.getLandManager().getMarket().bestValue();
        double usd = plot.getPriceUsd();
        double rate = convert.getForeignAccounts().getRate();
        assertTrue("fixture: both cities list the same plot at the same dollars",
                vault.getLandManager().getMarket().find(plot.getId()) != null
                        && vault.getLandManager().getMarket().find(plot.getId()).getPriceUsd() == usd);

        double cash = convert.getCash();
        double dollarsHeld = convert.getForeignAccounts().getReservesUsd();
        double bought = convert.getForeignAccounts().getBoughtThisMonth();
        double[] pools = MoneyAudit.pools(convert);
        assertTrue("fixture: the plot is bought", convert.buyLandParcel(plot.getId()));
        double[] shift = moved(pools, MoneyAudit.pools(convert));

        check("converting: the treasury pays usd x rate", convert.getCash(), cash - usd * rate);
        check("...the vault ends where it began",
                convert.getForeignAccounts().getReservesUsd(), dollarsHeld);
        check("...the seller is paid the parcel's dollars",
                convert.getForeignAccounts().getLandUsdPending(), usd);
        check("...and nothing was bought for the vault",
                convert.getForeignAccounts().getBoughtThisMonth(), bought);
        double others = 0;
        for (int i = 1; i < shift.length; i++) others += Math.abs(shift[i]);
        check("...the city's pool fell by exactly that - money across the edge", shift[0], -usd * rate);
        check("...and no other pool took it", others, 0);
        assertTrue("...and the receipt names the conversion",
                convert.getLastLandReceipt().contains("converting"));

        System.out.println("\n--- from the vault: the dollars leave it, and no money moves ---");

        cash = vault.getCash();
        dollarsHeld = vault.getForeignAccounts().getReservesUsd();
        double intervention = vault.getForeignAccounts().getLifetimeIntervention();
        pools = MoneyAudit.pools(vault);
        assertTrue("fixture: the vault can pay for the plot", dollarsHeld > usd);
        assertTrue("fixture: the plot is bought", vault.buyLandParcel(plot.getId()));
        shift = moved(pools, MoneyAudit.pools(vault));

        check("from the vault: the treasury's cash does not move", vault.getCash(), cash);
        check("...the vault falls by the parcel's dollars",
                vault.getForeignAccounts().getReservesUsd(), dollarsHeld - usd);
        check("...its record by their local price, as a sale's would",
                vault.getForeignAccounts().getLifetimeIntervention(), intervention - usd * rate);
        double any = 0;
        for (double d : shift) any += Math.abs(d);
        check("...and no pool moved at all", any, 0);
        TreasuryJournal.Entry entry = null;
        for (TreasuryJournal.Entry e : vault.getTreasuryJournalBook().thisMonth()) {
            if (e.label().startsWith("Bought land with US$")) entry = e;
        }
        assertTrue("...the journal names it", entry != null);
        check("...at usd x rate, the other way up from the budget's land line",
                entry == null ? 0 : entry.amount(), usd * rate);
        assertTrue("...and the receipt says it came out of the vault",
                vault.getLastLandReceipt().contains("out of the vault"));

        System.out.println("\n--- and each month closes ---");

        quietly(convert::toggleNextMonth);
        quietly(vault::toggleNextMonth);
        for (Game g : new Game[] { convert, vault }) {
            String way = g == convert ? "converting" : "from the vault";
            assertTrue("the land receipt expires with the purchase month, " + way, g.getLastLandReceipt().isEmpty());
            assertTrue("the month after land bought " + way + " closes its audit",
                    Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
            assertTrue("...nothing moved after it struck", Math.abs(g.getPostAuditDrift()) < 1e-6);
            check("...the budget carries the land at usd x rate",
                    g.getEconomyManager().getNationalAccounts().getLandPurchases(), usd * rate);
            check("...and the month's dollars paid for it",
                    g.getForeignAccounts().getLandUsdThisMonth(), usd);
            check("...which cost here what the budget's line carries",
                    g.getForeignAccounts().getLandLocalThisMonth(), usd * rate);
        }
        check("the vault's part of them, converting", convert.getForeignAccounts()
                .getLandUsdFromVaultThisMonth(), 0);
        check("...and from the vault", vault.getForeignAccounts()
                .getLandUsdFromVaultThisMonth(), usd);
        check("the bridge leaves the same over either way: the journal carries the vault's",
                vault.getTreasuryResidual(), convert.getTreasuryResidual());

        System.out.println("\n--- a short vault pays what it holds and converts the rest ---");

        LandParcel dear = vault.getLandManager().getMarket().bestValue();
        double dearUsd = dear.getPriceUsd();
        double half = dearUsd / 2;
        rate = vault.getForeignAccounts().getRate();
        quietly(() -> vault.sellForeignCurrency(
                (vault.getForeignAccounts().getReservesUsd() - dearUsd / 2) * vault.getForeignAccounts().getRate()));
        double held = vault.getForeignAccounts().getReservesUsd();
        assertTrue("fixture: the vault holds about half the parcel",
                Math.abs(held - half) < 1e-3 && held < dearUsd);
        cash = vault.getCash();
        assertTrue("a purchase never fails for the toggle's sake", vault.buyLandParcel(dear.getId()));
        check("the vault paid what it held", vault.getForeignAccounts().getReservesUsd(), 0);
        check("...and the rest was converted from cash", vault.getCash(), cash - (dearUsd - held) * rate);
        Formats fmt = Formats.INSTANCE;
        Currency own = vault.getCurrency();
        assertTrue("...and the receipt gives the vault's dollars and the exact cash price of the balance",
                vault.getLastLandReceipt().contains("The vault held only " + fmt.usdPrice(held, own)
                        + ", so that went and the other " + fmt.usdPrice(dearUsd - held, own)
                        + " was converted from " + fmt.amount((dearUsd - held) * rate, own) + " of cash."));
        System.out.println("   " + vault.getLastLandReceipt());

        System.out.println("\n--- the toggle survives a save, and an older listing reads as dollars ---");

        GameFiles files = GameFiles.scratch("landcheck-save");
        Game saved = new Game(files);
        quietly(() -> { saved.newGame(); saved.toggleNextMonth(); });
        saved.getForeignAccounts().pinRate(1.6);
        saved.setLandPaidFromVault(true);
        java.util.List<LandParcel> board = saved.getLandListing();
        quietly(() -> saved.saveGame(4, "land in dollars"));

        Game[] back = new Game[1];
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(4); });
        assertTrue("fixture: it loads", back[0].getLoadFailure() == null);
        assertTrue("the toggle survives a save", back[0].isLandPaidFromVault());
        boolean same = board.size() == back[0].getLandListing().size();
        for (int i = 0; same && i < board.size(); i++) {
            same = board.get(i).getPriceUsd() == back[0].getLandListing().get(i).getPriceUsd();
        }
        assertTrue("...and a dollar listing comes back to the cent", same);
        check("...and the office's dollar quote with it",
                back[0].getLandManager().getGroundUsdPerSqFt(),
                saved.getLandManager().getGroundUsdPerSqFt());

        /*
         * AN OLDER SAVE, written by hand from this one: format 30, no toggle
         * key, the parcels in the old marker with LOCAL prices that are not
         * this listing's dollars at any rate, and the office's prices three
         * slots long. Its quote reads as dollars at the loading rate (0.7.6);
         * since 0.7.57 its parcels are not read at all - the conversion lists
         * offers in their place, priced at that quote (forty until 0.7.66;
         * every place with room of twenty-four since).
         */
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                java.nio.file.Files.readString(files.saveFile(4))).getAsJsonObject();
        assertTrue("fixture: the save carried the toggle", json.has("landPaidFromVault"));
        json.remove("landPaidFromVault");
        for (String key : new String[] { "worldSeaTheta", "worldTotals", "landCentre", "landCentreRects", "landHoldings",
                "landPartFields", "landConverted", "landLanes", "landPurchases", "landOffers", "nextOfferId", "depletion" }) json.remove(key);
        json.addProperty("saveFormat", 30);
        com.google.gson.JsonArray listing = new com.google.gson.JsonArray();
        listing.add(-5.0);
        listing.add(10.0);
        int parcels = 9;
        for (int i = 0; i < parcels; i++) {
            for (double v : new double[] { i + 1, 250_000 + i * 1000, 1_000.0 + i * 10, 0, 0 }) listing.add(v);
        }
        json.add("landListing", listing);
        com.google.gson.JsonArray prices = json.getAsJsonArray("landMarketPrices");
        double localQuote = prices.get(0).getAsDouble();
        while (prices.size() > 3) prices.remove(prices.size() - 1);
        java.nio.file.Files.writeString(files.saveFile(4), json.toString());
        byte[] before = java.nio.file.Files.readAllBytes(files.saveFile(4));

        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(4); });
        Game old = back[0];
        /*
         * REFUSED SINCE 0.7.120 (batch I3): format 30 is below the floor
         * (GameVersion.OLDEST_LOADABLE_FORMAT, raised to 37 by the rule: old
         * saves need not load until the game is published). Until then it
         * loaded at the rate it was saved at, converted: the office's local
         * quote read as dollars at the loading rate, its nine parcels not read
         * and every place listed or waiting in their place, each priced at
         * that quote (localQuote, the save's).
         */
        assertTrue("an older save (format 30) is refused since 0.7.120, below the floor: in P7's words, nothing of it applied, its"
                + " file as it was (its local quote " + localQuote + " never read)", SaveFileCheck.refusedAtTheFloor(files, 4, old, before));
    }

    /* ==================================================================
       14. THE OFFICE IN SQUARE KILOMETRES (0.7.13)

       Jerus: "purely for visual purposes, instead of blocks, say km^2". The
       model keeps square feet; the office shows the same figure converted
       exactly, to three significant figures so the smallest plot it sells
       does not read 0.00.
       ================================================================== */
    static void inSquareKilometres() {
        System.out.println("\n--- the office in square kilometres ---");

        check("a square foot is 0.3048 m squared, exactly", LandManager.SQ_M_PER_SQ_FT, .3048 * .3048);
        check("a block is its square feet in square kilometres",
                LandManager.km2(LandManager.BLOCK_SQ_FT),
                LandManager.BLOCK_SQ_FT * LandManager.SQ_M_PER_SQ_FT / LandManager.SQ_M_PER_KM2);
        String block = LandManager.km2Words(LandManager.BLOCK_SQ_FT);
        System.out.println("   one block: " + block);
        assertTrue("...which reads 0.00929, not 0.00", block.startsWith("0.00929 "));
        LandManager office = new LandManager();
        office.updateMarket(0);
        boolean allRead = true;
        for (LandParcel parcel : office.getListing()) {
            String words = LandManager.km2Words(parcel.getSizeSqFt());
            double read = Double.parseDouble(words.substring(0, words.indexOf(' ')));
            double exact = LandManager.km2(parcel.getSizeSqFt());
            if (!(read > 0) || Math.abs(read - exact) > exact * 5e-3) allRead = false;
        }
        assertTrue("every plot on offer reads within half a percent of its area, and none as nothing", allRead);
    }

    /* ==================================================================
       24. THE UNITS THE PLAYER READS (0.7.68, batch M4)

       The project's spec-grid.md 2.5 and star 10: every area the player
       reads is in square metres under a hundredth of a square kilometre and
       in square kilometres from it, three figures, grouped from a thousand,
       through LandManager.areaWords(); a part of an area in its whole's
       unit (partFigure()); a ground price a square metre (perM2()). The
       model keeps square feet and prices a square foot, so each is the same
       figure converted exactly, and the unit is picked after the rounding.
       ================================================================== */
    static void inThePlayersUnits() {
        System.out.println("\n--- the units the player reads ---");
        String m2 = " m\u00b2", km2 = " km\u00b2";
        double line = LandManager.M2_WORDS_BELOW / LandManager.SQ_M_PER_KM2;

        String block = LandManager.areaWords(LandManager.BLOCK_SQ_FT);
        System.out.println("   one of spec-land's blocks: " + block);
        assertTrue("an area under a hundredth of a km2 reads in m2", block.endsWith(m2));
        assertTrue("...within half a percent of it, to three figures",
                readsAs(block, LandManager.BLOCK_SQ_FT * LandManager.SQ_M_PER_SQ_FT));
        assertTrue("the line itself reads in km2",
                LandManager.areaWords(LandManager.sqFt(line)).equals("0.01" + km2));
        assertTrue("...and so does an area that rounds up to it, never \"10,000 m2\"",
                LandManager.areaWords(LandManager.sqFt(line * (1 - 1e-4))).equals("0.01" + km2));
        assertTrue("one that rounds under it reads in m2",
                LandManager.areaWords(LandManager.sqFt(line * (1 - 1e-3))).endsWith(m2));
        assertTrue("no ground reads 0 m2", LandManager.areaWords(0).equals("0" + m2));
        String huge = LandManager.areaWords(LandManager.sqFt(1_760_034.2));
        System.out.println("   ten billion people's dry ground (spec-grid 2.5): " + huge);
        assertTrue("km2 are grouped from a thousand", huge.equals(String.format("%,d", 1_760_000L) + km2));

        LandManager office = new LandManager();
        office.updateMarket(0);
        boolean allRead = true;
        for (LandParcel parcel : office.getListing()) {
            String words = LandManager.areaWords(parcel.getSizeSqFt());
            if (!readsAs(words, parcel.getSizeSqFt() * LandManager.SQ_M_PER_SQ_FT)) allRead = false;
        }
        assertTrue("every offer standing reads within half a percent of its area, in its unit", allRead);

        double whole = LandManager.sqFt(line / 2), part = whole * .9;
        assertTrue("a part reads bare, in its whole's m2",
                readsAs(LandManager.partFigure(part, whole) + m2, part * LandManager.SQ_M_PER_SQ_FT));
        whole = LandManager.sqFt(line * 10);
        assertTrue("...and in its whole's km2, however small",
                readsAs(LandManager.partFigure(whole / 100, whole) + km2, whole / 100 * LandManager.SQ_M_PER_SQ_FT));

        near("a price a square metre is a square foot's over SQ_M_PER_SQ_FT",
                LandManager.perM2(LandMarket.openingUsdPerSqFt()) * LandManager.SQ_M_PER_SQ_FT,
                LandMarket.openingUsdPerSqFt(), 1e-12);
        assertTrue("...so a square metre costs more than a square foot",
                LandManager.perM2(LandMarket.openingUsdPerSqFt()) > LandMarket.openingUsdPerSqFt());
    }

    /** Whether words like "7,430 m2" or "0.0301 km2" read `squareMetres` to half a percent, never as nothing. */
    static boolean readsAs(String words, double squareMetres) {
        int at = words.lastIndexOf(' ');
        double figure = Double.parseDouble(words.substring(0, at).replace(",", ""));
        double read = words.endsWith("km\u00b2") ? figure * LandManager.SQ_M_PER_KM2 : figure;
        return read > 0 && Math.abs(read - squareMetres) <= squareMetres * 5e-3;
    }

    /* ==================================================================
       15. SHORT OF THE PRICE: THE FUNDING PAGE (0.7.13)

       Jerus: "if you are on buy by converting and you dont have enough, you
       can stilll click buy, just the popup to issue debt appears, but if you
       are in buy with reserves, and click buy, then pop up to issue foreign
       debt should appear (aka the short or the 20y, like with buildings)".
       The page prints the model's figures (Game, WHEN THE CITY IS SHORT, AND
       SEVERAL AT ONCE), so they are asserted here: each offer sized to the
       gap in the money the toggle pays in, the plot bought once it is
       taken, and the month after closing its audit. Each fixture causes its
       shortage: the treasury given 40% of the plot, or the vault sold down to
       30% of it; and the window abroad shut by its own rule, a city that
       borrows dollars while it sells nothing abroad.
       ================================================================== */
    static void whenShort() throws Exception {
        System.out.println("\n--- short while converting: the build screen's two offers, sized to the gap ---");

        for (String paper : new String[] { "bond", "note" }) {
            Game g = dollarCity("landcheck-short-" + paper);
            LandParcel plot = g.landShelf().get(0);
            java.util.List<Integer> just = java.util.List.of(plot.getId());
            double price = plot.localPrice(g.getForeignAccounts().getRate());
            g.setCashForTest(price * .4);    // the treasury holds 40% of the plot
            double gap = g.landCashGap(just);
            assertTrue("fixture (" + paper + "): the treasury is short of the plot",
                    gap > 0 && !g.canAffordParcel(plot));
            check("the gap is the plot's local price less the cash", gap, price - g.getCash());
            assertTrue("...so its button opens the funding page", g.landNeedsFunding(just));
            boolean bond = paper.equals("bond");
            double granule = g.issueLot(bond ? "Term" : "Note");
            DebtQuote quote = bond
                    ? g.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, granule)
                    : g.quoteTBill(gap, Game.BUILD_NOTE_MONTHS, granule);
            assertTrue("the " + paper + "'s cash covers the gap", quote.cashReceived() >= gap - 1e-9);
            assertTrue("...by no more than a granule of face", quote.cashReceived() - gap <= granule);
            int debts = g.getDebtManager().getDebt().size();
            quietly(() -> {
                if (bond) g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, granule);
                else g.handleTBillLogic(gap, Game.BUILD_NOTE_MONTHS, granule);
            });
            assertTrue("...issued, it is on the books", g.getDebtManager().getDebt().size() == debts + 1);
            double owned = g.getLandManager().getOwnedSqFt();
            assertTrue("...and the plot is bought", g.buyLandParcels(just) == 1);
            check("...the city owns it", g.getLandManager().getOwnedSqFt(), owned + plot.getSizeSqFt());
            check("...and the treasury keeps what the solver left over, as the build screen's does",
                    g.getCash(), quote.cashReceived() - gap);
            quietly(g::toggleNextMonth);
            assertTrue("...and the month after closes its audit", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
            assertTrue("...with nothing moved after it struck", Math.abs(g.getPostAuditDrift()) < 1e-6);
        }

        System.out.println("\n--- short from the vault: dollar paper, sized to the dollar gap, into the vault ---");

        for (String type : new String[] { "Term", "Note" }) {
            Game g = dollarCity("landcheck-vault-" + type);
            g.setLandPaidFromVault(true);
            LandParcel plot = g.landShelf().get(0);
            java.util.List<Integer> just = java.util.List.of(plot.getId());
            double usd = plot.getPriceUsd();
            quietly(() -> g.sellForeignCurrency(      // the vault sold down to 30% of the plot
                    (g.getForeignAccounts().getReservesUsd() - usd * .3) * g.getForeignAccounts().getRate()));
            double held = g.getForeignAccounts().getReservesUsd();
            double gapUsd = g.landVaultGapUsd(just);
            assertTrue("fixture (" + type + "): the vault holds 30% of the plot", Math.abs(held - usd * .3) < 1e-6);
            check("the gap is in dollars: the plot less the vault", gapUsd, usd - held);
            assertTrue("fixture: the cash would cover the rest", g.canAffordParcel(plot) && g.landTopUpCovers(just));
            assertTrue("...and still the button opens the funding page: the rest converted is a choice, not the default",
                    g.landNeedsFunding(just));
            assertTrue("fixture: the window abroad is open", g.foreignWindowOpen());
            boolean bond = type.equals("Term");
            int term = bond ? Game.BUILD_BOND_YEARS : Game.BUILD_NOTE_MONTHS;
            double granule = BondMarket.issueLot(g, type, "USD");
            DebtQuote quote = g.quoteForeignForCash(type, gapUsd, term, granule);
            assertTrue("the dollar " + (bond ? "bond" : "note") + "'s dollars cover the gap",
                    quote.cashReceived() >= gapUsd - 1e-9);
            assertTrue("...by no more than a granule of face", quote.cashReceived() - gapUsd <= granule);
            check("...at the world's curve: the existing dollar quote at that face",
                    quote.marketRate(), g.quoteForeign(type, quote.requested(), term, granule).marketRate());
            double cash = g.getCash();
            quietly(() -> g.handleForeignForCash(type, gapUsd, term, granule, true));
            assertTrue("...issued abroad, it is dollar paper on the books", g.getDebtManager().hasForeignDebt());
            check("...the dollars land in the vault", g.getForeignAccounts().getReservesUsd(),
                    held + quote.cashReceived());
            check("...and the treasury's cash is where it was", g.getCash(), cash);
            assertTrue("...and the plot is bought", g.buyLandParcels(just) == 1);
            check("...out of the vault", g.getForeignAccounts().getReservesUsd(),
                    held + quote.cashReceived() - usd);
            check("...and no cash converted for it", g.getCash(), cash);
            quietly(g::toggleNextMonth);
            assertTrue("...and the month after closes its audit", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
            assertTrue("...with nothing moved after it struck", Math.abs(g.getPostAuditDrift()) < 1e-6);
            check("...its dollars, the whole plot, the vault's", g.getForeignAccounts().getLandUsdFromVaultThisMonth(), usd);
        }

        System.out.println("\n--- with the window abroad shut, no dollar offer ---");

        Game g = dollarCity("landcheck-shut");
        g.setLandPaidFromVault(true);
        quietly(() -> g.handleForeignLogic("Note", 1_000, Game.BUILD_NOTE_MONTHS, Game.BUILD_NOTE_GRANULE, true));
        assertTrue("fixture: the window is shut - it owes dollars and sells nothing abroad", !g.foreignWindowOpen());
        System.out.println("   the window: " + g.foreignWindowReason());
        LandParcel plot = g.landShelf().get(0);
        java.util.List<Integer> just = java.util.List.of(plot.getId());
        double usd = plot.getPriceUsd();
        quietly(() -> g.sellForeignCurrency(
                (g.getForeignAccounts().getReservesUsd() - usd * .3) * g.getForeignAccounts().getRate()));
        double gapUsd = g.landVaultGapUsd(just);
        assertTrue("fixture: the vault is short of the plot", gapUsd > 0 && g.landNeedsFunding(just));
        assertTrue("no dollar bond is quoted",
                g.quoteForeignForCash("Term", gapUsd, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE).isEmpty());
        assertTrue("...nor a dollar note",
                g.quoteForeignForCash("Note", gapUsd, Game.BUILD_NOTE_MONTHS, Game.BUILD_NOTE_GRANULE).isEmpty());
        int debts = g.getDebtManager().getDebt().size();
        String[] said = new String[1];
        quietly(() -> said[0] = g.handleForeignForCash("Term", gapUsd, Game.BUILD_BOND_YEARS,
                Game.BUILD_BOND_GRANULE, true));
        assertTrue("...and asked anyway, nothing is issued", g.getDebtManager().getDebt().size() == debts);
        assertTrue("...and it says why, in the window's own words", said[0].contains(g.foreignWindowReason()));
        assertTrue("what remains is offered: the vault's dollars, the rest converted", g.landTopUpCovers(just));
        double held = g.getForeignAccounts().getReservesUsd(), cash = g.getCash();
        assertTrue("...which buys the plot", g.buyLandParcels(just) == 1);
        check("...the vault emptied into it", g.getForeignAccounts().getReservesUsd(), 0);
        check("...and the rest converted from cash", g.getCash(),
                cash - (usd - held) * g.getForeignAccounts().getRate());
        quietly(g::toggleNextMonth);
        assertTrue("...and the month after closes its audit", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
    }

    /* ==================================================================
       16. THE NEXT N PLOTS, AT ONCE (0.7.13)

       Jerus: "add a button to buy multiple, so for example buy the next 5
       land options, and then also debt popup appears if not enough". Two
       cities founded alike; one buys the first five plots on the office's
       shelf in one go (Game.buyLandParcels()), the other one at a time
       (buyLandParcel()), and they must end the same to the cent - the same
       plots, the same prices, the same trail - converting, and from a vault
       that runs dry half way through, where the batch crosses from the vault
       to converting as five clicks would. A purchase moves only the plots
       listed after it (LandMarket, WHAT IS LISTED STAYS LISTED): asserted
       too, since it is why the two are the same. Then a total the treasury
       cannot cover opens the funding page, sized to the whole gap.
       ================================================================== */
    static void severalAtOnce() throws Exception {
        for (boolean fromVault : new boolean[] { false, true }) {
            String way = fromVault ? "from the vault" : "converting";
            System.out.println("\n--- the next five plots, " + way + ": at once is one by one ---");

            Game atOnce = dollarCity("landcheck-five-" + fromVault);
            Game oneByOne = dollarCity("landcheck-each-" + fromVault);
            java.util.List<Integer> ids = atOnce.nextLandParcels(5);
            java.util.List<LandParcel> shelf = atOnce.landShelf();
            boolean first = ids.size() == 5;
            for (int i = 0; first && i < 5; i++) first = shelf.get(i).getId() == ids.get(i);
            boolean ascending = true;
            for (int i = 1; i < shelf.size(); i++) {
                if (shelf.get(i).getUsdPerSqFt() < shelf.get(i - 1).getUsdPerSqFt()) ascending = false;
            }
            assertTrue("the next five are the first five on the office's shelf", first);
            assertTrue("...which is cheapest ground first", ascending);
            assertTrue("fixture: both cities list the same five", ids.equals(oneByOne.nextLandParcels(5)));
            double listed = 0;
            for (int id : ids) listed += atOnce.getLandManager().getMarket().find(id).getPriceUsd();
            check("their price together is their listed prices added", atOnce.landPriceUsd(ids), listed);
            check("...and in local money at today's rate", atOnce.landPriceLocal(ids),
                    listed * atOnce.getForeignAccounts().getRate());

            if (fromVault) {
                for (Game g : new Game[] { atOnce, oneByOne }) {
                    g.setLandPaidFromVault(true);
                    double keep = listed * .5;    // the vault holds half of the five
                    quietly(() -> g.sellForeignCurrency(
                            (g.getForeignAccounts().getReservesUsd() - keep) * g.getForeignAccounts().getRate()));
                }
                assertTrue("fixture: the vault runs dry part way through the five",
                        atOnce.landVaultGapUsd(ids) > 0 && atOnce.canAffordLandParcels(ids));
            } else {
                assertTrue("fixture: the treasury covers the five", !atOnce.landNeedsFunding(ids));
            }

            LandManager batchLand = atOnce.getLandManager(), singleLand = oneByOne.getLandManager();
            long batchHydro = batchLand.getHydroSites().recounts(), singleHydro = singleLand.getHydroSites().recounts();
            long batchFields = batchLand.unlinkedSiteRefreshes(), singleFields = singleLand.unlinkedSiteRefreshes();
            int bought = atOnce.buyLandParcels(ids);
            java.util.Map<Integer, Double> before = new java.util.HashMap<>();
            for (int id : ids) before.put(id, oneByOne.getLandManager().getMarket().find(id).getPriceUsd());
            boolean stood = true;
            for (int i = 0; i < ids.size(); i++) {
                oneByOne.buyLandParcel(ids.get(i));
                for (int j = i + 1; j < ids.size(); j++) {
                    LandParcel still = oneByOne.getLandManager().getMarket().find(ids.get(j));
                    if (still == null || still.getPriceUsd() != before.get(ids.get(j))) stood = false;
                }
            }
            assertTrue("all five were bought at once", bought == 5);
            assertTrue("each purchase left the plots still to come at their listed price", stood);
            assertTrue("one batch recounts hydro sites and field sites once each", batchLand.getHydroSites().recounts() == batchHydro + 1
                    && batchLand.unlinkedSiteRefreshes() == batchFields + 1);
            assertTrue("five single purchases recount both site summaries five times", singleLand.getHydroSites().recounts() == singleHydro + ids.size()
                    && singleLand.unlinkedSiteRefreshes() == singleFields + ids.size());
            check("the same cash, " + way, atOnce.getCash(), oneByOne.getCash());
            check("...the same vault", atOnce.getForeignAccounts().getReservesUsd(),
                    oneByOne.getForeignAccounts().getReservesUsd());
            check("...the same land owned", atOnce.getLandManager().getOwnedSqFt(),
                    oneByOne.getLandManager().getOwnedSqFt());
            check("...the same land purchases on the month's budget",
                    atOnce.getLandManager().getLandPurchasesThisMonth(),
                    oneByOne.getLandManager().getLandPurchasesThisMonth());
            check("...the same deposits", atOnce.getLandManager().getIronDeposits(),
                    oneByOne.getLandManager().getIronDeposits());
            assertTrue("cash, reserves and the month's land purchases agree to the bit",
                    Double.doubleToLongBits(atOnce.getCash()) == Double.doubleToLongBits(oneByOne.getCash())
                    && Double.doubleToLongBits(atOnce.getForeignAccounts().getReservesUsd()) == Double.doubleToLongBits(oneByOne.getForeignAccounts().getReservesUsd())
                    && Double.doubleToLongBits(batchLand.getLandPurchasesThisMonth()) == Double.doubleToLongBits(singleLand.getLandPurchasesThisMonth()));
            assertTrue("...and the same plots on offer after, at the same prices", listingsAlike(atOnce.landShelf(), oneByOne.landShelf()));
            assertTrue("the receipt names the five", atOnce.getLastLandReceipt().startsWith("Bought 5 plots"));
            assertTrue("...and ends with the same last receipt", atOnce.getLastLandReceipt().endsWith("The last: " + oneByOne.getLastLandReceipt()));
            quietly(atOnce::toggleNextMonth);
            quietly(oneByOne::toggleNextMonth);
            assertTrue("the month after closes its audit, at once", Math.abs(atOnce.getLastMoneyAudit().relative()) < 1e-9);
            assertTrue("...and one by one", Math.abs(oneByOne.getLastMoneyAudit().relative()) < 1e-9);
            check("...and the two cities end it with the same cash", atOnce.getCash(), oneByOne.getCash());
            check("...the month's dollars for land the five's, at once", atOnce.getForeignAccounts().getLandUsdThisMonth(), listed);
            check("...and one by one", oneByOne.getForeignAccounts().getLandUsdThisMonth(), listed);
            check("...the vault's part of them the same either way",
                    atOnce.getForeignAccounts().getLandUsdFromVaultThisMonth(),
                    oneByOne.getForeignAccounts().getLandUsdFromVaultThisMonth());
            if (fromVault) {
                assertTrue("fixture: the vault paid part of them and not all",
                        atOnce.getForeignAccounts().getLandUsdFromVaultThisMonth() > 0
                                && atOnce.getForeignAccounts().getLandUsdFromVaultThisMonth() < listed);
            }
        }

        System.out.println("\n--- a total the treasury cannot cover opens the funding page, for the whole gap ---");

        Game g = dollarCity("landcheck-five-short");
        java.util.List<Integer> ids = g.nextLandParcels(5);
        double rate = g.getForeignAccounts().getRate();
        LandParcel firstPlot = g.getLandManager().getMarket().find(ids.get(0));
        LandParcel second = g.getLandManager().getMarket().find(ids.get(1));
        LandManager land = g.getLandManager();
        long hydroBefore = land.getHydroSites().recounts(), fieldsBefore = land.unlinkedSiteRefreshes();
        g.setCashForTest(0);
        assertTrue("the batch stops at an unaffordable first offer without doing a site recount",
                g.buyLandParcels(ids) == 0 && g.nextLandParcels(5).equals(ids) && g.getLastLandReceipt().isEmpty()
                        && land.getHydroSites().recounts() == hydroBefore && land.unlinkedSiteRefreshes() == fieldsBefore);
        g.setCashForTest(firstPlot.localPrice(rate) + second.localPrice(rate) / 2);   // one and a half plots
        assertTrue("fixture: the first plot alone is covered", !g.landNeedsFunding(ids.subList(0, 1)));
        assertTrue("the five are not, and open the funding page", g.landNeedsFunding(ids));
        double gap = g.landCashGap(ids);
        check("...for the whole gap", gap, g.landPriceLocal(ids) - g.getCash());
        DebtQuote quote = g.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE);
        assertTrue("the bond's cash covers it", quote.cashReceived() >= gap - 1e-9);
        quietly(() -> g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
        assertTrue("...and, issued, the five are bought", g.buyLandParcels(ids) == 5);
        check("...leaving what the solver left over", g.getCash(), quote.cashReceived() - gap);
        quietly(g::toggleNextMonth);
        assertTrue("...and the month after closes its audit", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9);
    }

    /* ==================================================================
       17. THE OFFICE'S OWN FIGURES, IN THE MODEL (0.7.26)

       Jerus, on the screens not yet redone: "the others are still full of
       text and the design could be more intuitive and fun". The land office
       redrawn takes three things from the model: the going rate each plot
       is judged against - the median the screen took of the listing,
       LandMarket.goingUsdPerSqFt() now; the GROUND row its ground-free cell
       is coloured by - CityNeeds.ground(), the row NEEDS YOU lists, which
       Build's LAND FREE and the left panel read too, so none of them colours
       the ground used; and the receipt, which the model always wrote but in
       its own thousands ("US$101,800k"), in the screens' money now
       (Formats.amount() and rate()). Hand-made listings and a city's free
       ground set by hand cause each case.
       ================================================================== */
    static void theOfficesFigures() {
        System.out.println("\n--- the going rate is the listing's median, a square foot ---");

        LandMarket market = new LandMarket();
        // Nine offers of different sizes, priced so the median a square foot
        // (US$5) is neither the mean (US$14) nor the median of the prices.
        double[] perSqFt = { .007, .001, .090, .003, .005, .002, .008, .004, .006 };
        double[] sizes   = { 200_000, 9_000_000, 400_000, 1_000_000, 300_000, 7_000_000, 500_000,
                             2_000_000, 600_000 };
        market.putOffers(handMade(perSqFt, sizes, 9));
        assertTrue("fixture: the nine hand-made offers are listed", market.getListing().size() == 9);
        check("the going rate is the median of the offers' dollars a square foot",
                market.goingUsdPerSqFt(), .005);
        double mean = 0;
        for (double r : perSqFt) mean += r / perSqFt.length;
        assertTrue("...not their mean, which the one dear offer drags", Math.abs(market.goingUsdPerSqFt() - mean) > 1e-3);
        double[] prices = new double[9];
        for (int i = 0; i < 9; i++) prices[i] = perSqFt[i] * sizes[i];
        java.util.Arrays.sort(prices);
        double plotAtMedianPrice = 0;
        for (LandParcel p : market.getListing()) if (p.getPriceUsd() == prices[4]) plotAtMedianPrice = p.getUsdPerSqFt();
        assertTrue("...nor the dollars a square foot of the offer at the median price",
                Math.abs(market.goingUsdPerSqFt() - plotAtMedianPrice) > 1e-6);

        market.putOffers(handMade(new double[] { .001, .002, .003, .004, .005, .006, .007, .090 },
                new double[] { 1e6, 1e6, 1e6, 1e6, 1e6, 1e6, 1e6, 1e6 }, 8));
        check("with an even count, the upper of the two middle prices", market.goingUsdPerSqFt(), .005);
        market.putOffers(handMade(new double[0], new double[0], 0));
        check("with nothing listed, none", market.goingUsdPerSqFt(), 0);

        System.out.println("\n--- the ground's verdict is NEEDS YOU's GROUND row, on free ground alone ---");

        Game g = dollarCity("landcheck-ground");
        LandManager land = g.getLandManager();
        double owned = land.getOwnedSqFt();
        double allocated = land.getAllocatedSqFt();
        double[] frees = { 0, 50_000, CityNeeds.GROUND_YELLOW, CityNeeds.GROUND_YELLOW + 1_000, owned * .05 };
        int[] levels = { 2, 1, 1, 0, 0 };
        for (int i = 0; i < frees.length; i++) {
            land.setAllocatedSqFt(owned - frees[i]);
            CityNeeds.Need alone = CityNeeds.ground(g, CityNeeds.PLAIN);
            CityNeeds.Need listed = null;
            for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
                if (n.kind() == CityNeeds.Kind.GROUND) listed = n;
            }
            System.out.printf("   %,.0f sq ft free, %.1f%% used: %s%n", frees[i], land.getUtilisation() * 100,
                    alone.reading());
            check("the GROUND row's level is its free ground's", alone.level(), levels[i]);
            assertTrue("...is the row measure() lists, word for word",
                    listed != null && listed.level() == alone.level() && listed.reading().equals(alone.reading()));
        }
        assertTrue("fixture: the last is over 90% used, and still fine", land.getUtilisation() > .9);
        land.setAllocatedSqFt(allocated);

        System.out.println("\n--- the receipt writes its money as the office does ---");

        Game buyer = dollarCity("landcheck-receipt");
        LandParcel plot = buyer.landShelf().get(0);
        double rate = buyer.getForeignAccounts().getRate();
        assertTrue("fixture: the plot is bought", buyer.buyLandParcel(plot.getId()));
        String receipt = buyer.getLastLandReceipt();
        System.out.println("   " + receipt);
        assertTrue("the receipt prices the plot as the screens do",
                receipt.contains(" for " + Formats.INSTANCE.usdPrice(plot.getPriceUsd(), buyer.getCurrency()) + ","));
        assertTrue("...and the cash it converted",
                receipt.contains(Formats.INSTANCE.amount(plot.localPrice(rate)) + " of cash"));
        assertTrue("...at the rate as the screens write it",
                receipt.contains(buyer.getCurrency().write(Formats.INSTANCE.rate(rate)) + " to the dollar"));
        assertTrue("...and no thousands with a k stuck on", !receipt.matches(".*[0-9]k[ ,.].*"));
    }

    /** A listing of `n` offers by hand: dry ground of each size at its dollars a square foot, ids from 1, each in its own place on no ground of the grid, no ore. */
    static java.util.List<LandParcel> handMade(double[] perSqFt, double[] sizes, int n) {
        java.util.List<LandParcel> list = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) {
            double km2 = LandManager.km2(sizes[i]);
            list.add(new LandParcel(i + 1, i / LandMarket.OFFERS_A_SIDE, i % LandMarket.OFFERS_A_SIDE, 0, 0, 0, 0, 0,
                    new double[] { km2, km2, 0, 0, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS],
                    perSqFt[i] * sizes[i], 0));
        }
        return list;
    }

    /* ------------------------- the grid's own tests (0.7.67) ------------------------- */

    /** Whether an offer's rectangle holds or borders ground the city owns (GridCheck.touches()). */
    static boolean touchesOwned(LandGrid g, LandParcel p) {
        return GridCheck.touches(g, p.rect());
    }

    /** Every field of a resource whose centre plot passes `on`, within the nine cells round a city's site and its owned box's: its sites and amount, whole - read off the world's cells. */
    static double[] recountOn(CityLand land, Resource kind, java.util.function.BiPredicate<Long, Long> on) {
        World world = World.of(land.seed());
        LandGrid g = land.grid();
        double far = World.CELL;
        double x0 = Math.min(land.siteX() - far, g.minX()), y0 = Math.min(land.siteY() - far, g.minY());
        double x1 = Math.max(land.siteX() + far, g.maxX()), y1 = Math.max(land.siteY() + far, g.maxY());
        double sites = 0, amount = 0;
        for (int cell : CityLand.cellsUnder(x0, y0, x1, y1)) {
            for (Deposit d : world.fieldsInCell(cell, kind)) {
                if (on.test(d.x(), d.y())) {
                    sites += d.sites();
                    amount += d.amount();
                }
            }
        }
        return new double[] { sites, amount };
    }

    /** An offer's fields of one resource, recounted from the world: every field whose centre plot is one of its rectangle's free plots, whole (spec-land star 12 on the grid). */
    static double[] offerFields(CityLand land, LandParcel offer, Resource kind) {
        return recountOn(land, kind, (x, y) -> offer.contains(x, y) && !land.ownsPlot(x, y));
    }

    /** An offer's five areas counted again, plot by plot from the world's tiles: the plots of its rectangle the city does not own (0.7.67, the books to the plot). */
    static double[] freePlotsCounted(CityLand land, LandParcel p) {
        long[] cls = new long[5];
        byte[] t = new byte[World.TILE * World.TILE];
        World world = World.of(land.seed());
        for (long ty = Math.floorDiv(p.getY0(), World.TILE); ty <= Math.floorDiv(p.getY1() - 1, World.TILE); ty++) {
            for (long tx = Math.floorDiv(p.getX0(), World.TILE); tx <= Math.floorDiv(p.getX1() - 1, World.TILE); tx++) {
                world.tileTerrain(tx, ty, t);
                for (int i = 0; i < t.length; i++) {
                    long x = tx * World.TILE + i % World.TILE, y = ty * World.TILE + i / World.TILE;
                    if (p.contains(x, y) && !land.ownsPlot(x, y)) cls[t[i]]++;
                }
            }
        }
        return LandDrawing.km2Of(cls);
    }

    /* ==================================================================
       19. THE LAND ON THE WORLD (0.7.57)

       The project's spec-land.md, batch J1b. The world's totals are kept to
       the tonne: what no city owns, what remains in the city's ground and
       what it has taken out add up to the world's, through a purchase and
       through extraction. The ground is worked out in the order it was
       bought, the centre first. A restated city keeps its iron and what it
       has taken out. Forest grows back. And the best offer for each need.
       ================================================================== */
    /** Iron ore in the ground, a tonne in thousands: US$0.40, the land office's charge since 0.7.57, kept when ore fell to its world price (Jerus's D, 2026-10-08; 0.7.120). Today's figure, priced at the founding's level (EP1). */
    static final double IRON_IN_THE_GROUND = .0004 * PriceLevel.FACTOR;

    static void onTheWorld() {
        System.out.println("\n--- the world's totals are kept to the tonne ---");

        LandManager land = new LandManager();
        land.updateMarket(0);
        CityLand city = land.getCityLand();
        double[] stored = land.getWorldTotalsState();
        double[] again = new World(city.seed()).computeTotals();
        assertTrue("the city stores the world's totals, recomputed to the tonne", java.util.Arrays.equals(stored, again));
        near("...and its sea's level", land.getWorldSeaTheta(), World.of(city.seed()).seaTheta(), 0);

        // A purchase with iron in it, and one more resource it holds, if any.
        Deposit field = nearestUnowned(city, Resource.IRON);
        LandParcel rich = land.getMarket().richest(Resource.IRON);
        for (int i = 0; i < 400 && rich == null && field != null; i++) {
            land.buyParcel(MiningCheck.nearestOffer(land.getMarket(), field.x(), field.y()).getId(), 1e12, 0);
            rich = land.getMarket().richest(Resource.IRON);
        }
        assertTrue("fixture: an offer with iron in it", rich != null);
        double[] w = new double[CityLand.KINDS], u = new double[CityLand.KINDS], o = new double[CityLand.KINDS];
        boolean adds = true;
        for (Resource r : Resource.values()) {
            w[r.ordinal()] = land.getWorldTotal(r);
            u[r.ordinal()] = land.getUnowned(r);
            o[r.ordinal()] = land.getRemaining(r);
            adds &= land.getUnowned(r) + land.getRemaining(r) + land.getExtracted(r) == land.getWorldTotal(r);
        }
        assertTrue("unowned, remaining and extracted add up to the world's, every resource", adds);
        if (rich != null) {
            land.buyParcel(rich.getId(), 1e12, 0);
            boolean moved = true, still = true;
            for (Resource r : Resource.values()) {
                moved &= land.getUnowned(r) == u[r.ordinal()] - rich.getAmount(r)
                        && land.getRemaining(r) == o[r.ordinal()] + rich.getAmount(r);
                still &= land.getUnowned(r) + land.getRemaining(r) + land.getExtracted(r) == w[r.ordinal()];
            }
            assertTrue("a purchase moves exactly what it listed from the world's unowned to the city's ground", moved);
            assertTrue("...and the three still add up to the world's, to the tonne", still);
        }
        double lifted = land.extractIron(1_234_567.5);
        boolean taken = land.getExtracted(Resource.IRON) == lifted && lifted == 1_234_567.5;
        double sum = land.getUnowned(Resource.IRON) + land.getRemaining(Resource.IRON) + land.getExtracted(Resource.IRON);
        assertTrue("extraction moves what was lifted from the ground to the extracted", taken);
        near("...and the three still add up to the world's (to a part in 1e15)", sum,
                land.getWorldTotal(Resource.IRON), 1e-15);

        System.out.println("\n--- a field goes whole to the one piece of ground holding its centre ---");

        /*
         * Since 0.7.64 (batch L), as at 0.7.57: every site and every tonne of
         * a field belongs to the piece of ground holding the field's centre,
         * wherever its sites lie. From 0.7.58 to 0.7.63 (batch J1c) each site
         * went to the piece holding the site's own centre, with its share of
         * the field. Conservation needs every field held once whoever lists
         * what when. On the block grid (0.7.67) the pieces are the holdings and
         * the offers standing, which never share a plot: so the plane near the
         * site is cut into them and the rest, and every field's centre plot is
         * in exactly one - the fields whose sites lie under more than one are
         * the fixture, those the two rules part on.
         *
         * Since 0.7.99 (batch W1) the default site has no field within ten
         * kilometres - the deposits are fewer and bigger, in clusters, and a
         * founding asks no iron - so the city here is founded on the centre
         * plot of the iron field nearest that site on dry ground (foundedOn();
         * the nearest cluster lies in a lake): it holds that field, and the
         * rest of its cluster lies round it.
         */
        Deposit onIron = nearestOnDryGround(new LandManager().getCityLand(), Resource.IRON);
        LandManager tiled = foundedOn(onIron.x(), onIron.y());
        tiled.updateMarket(0);
        CityLand t = tiled.getCityLand();
        // The field its centre holds goes whole with that ground: no offer round the new city carries any of it, though its sites reach under them.
        int sitesUnderOffers = 0;
        boolean noneCarry = t.holdingOf(onIron.x(), onIron.y()) == CityLand.CENTRE;
        for (LandParcel p : tiled.getListing()) {
            int under = 0;
            for (int k = 0; k < onIron.sites(); k++) {
                long[] at = LandDrawing.sitePlot(onIron, k);
                if (p.contains(at[0], at[1]) && !t.ownsPlot(at[0], at[1])) under++;
            }
            sitesUnderOffers += under;
            double[] own = offerFields(t, p, Resource.IRON);
            if (under > 0) noneCarry &= p.getSites(Resource.IRON) == own[0] && p.getAmount(Resource.IRON) == own[1];
        }
        System.out.printf("   a city founded on the iron field nearest the default site on dry ground (%d sites, %,.0f Mt, %.1f km out): %d of its sites under"
                        + " its first offers%n", onIron.sites(), onIron.amount() / 1e6,
                LandDrawing.radius(onIron.x() - World.of(t.seed()).foundingX(), onIron.y() - World.of(t.seed()).foundingY()) * World.PLOT_M / 1000,
                sitesUnderOffers);
        assertTrue("fixture: a new city's centre holds an iron field some of whose sites lie under its first offers", sitesUnderOffers > 0);
        assertTrue("no offer of a new city's carries any of the field its centre holds: it goes whole with the ground its centre is on", noneCarry);
        for (int i = 0; i < 24; i++) tiled.buyParcel(tiled.getMarket().cheapest().getId(), 1e12, 0);
        World world = World.of(t.seed());
        int fieldsCut = 0, sitesAcross = 0, sitesAll = 0;
        boolean onePiece = true, sitesWhole = true, offersHold = true;
        double far = 220;
        long[] offerSites = new long[CityLand.KINDS];
        for (LandParcel p : tiled.getListing()) for (Resource r : Resource.values()) offerSites[r.ordinal()] += p.getSites(r);
        long[] counted = new long[CityLand.KINDS];
        for (int cell : CityLand.cellsUnder(t.siteX() - far, t.siteY() - far, t.siteX() + far, t.siteY() + far)) {
            for (Resource r : Resource.values()) {
                if (!r.inFields()) continue;
                for (Deposit d : world.fieldsInCell(cell, r)) {
                    if (LandDrawing.radius(d.x() - t.siteX(), d.y() - t.siteY()) > far) continue;
                    double each = 0;
                    for (int k = 0; k < d.sites(); k++) each += d.siteAmount(k);
                    sitesWhole &= each == d.amount();
                    int pieces = t.ownsPlot(d.x(), d.y()) ? 1 : 0;
                    for (LandParcel p : tiled.getListing()) {
                        if (p.contains(d.x(), d.y()) && !t.ownsPlot(d.x(), d.y())) {
                            pieces++;
                            counted[r.ordinal()] += d.sites();
                        }
                    }
                    // Where its sites lie: under how many pieces (the old rule's test, site by site).
                    java.util.Set<Integer> under = new java.util.HashSet<>();
                    for (int k = 0; k < d.sites(); k++) {
                        long[] at = LandDrawing.sitePlot(d, k);
                        int h = t.holdingOf(at[0], at[1]);
                        if (h < 0) for (LandParcel p : tiled.getListing()) if (p.contains(at[0], at[1])) h = -1000 - p.getId();
                        under.add(h);
                    }
                    fieldsCut++;
                    sitesAll += d.sites();
                    if (under.size() > 1) sitesAcross++;
                    onePiece &= pieces <= 1;
                }
            }
        }
        for (Resource r : Resource.values()) offersHold &= !r.inFields() || offerSites[r.ordinal()] >= counted[r.ordinal()];
        System.out.printf("   %d fields centred within %.0f plots of the site (%d sites), the sites of %d of them under more than one piece%n",
                fieldsCut, far, sitesAll, sitesAcross);
        assertTrue("fixture: fields near the site, some with their sites under more than one piece", fieldsCut > 10 && sitesAcross > 0);
        assertTrue("a field's sites' shares of its amount sum to it exactly", sitesWhole);
        assertTrue("every field is held by one piece of ground at most - a holding or an offer standing - whole, wherever its sites lie",
                onePiece && offersHold);

        // The founding field: the iron field nearest the site - until 0.7.98 the one the site's fourth test (an iron field within
        // World.SITE_IRON_KM) found; since 0.7.99 (batch W1) a founding asks no iron, and the nearest lies where its cluster does.
        LandManager fresh = new LandManager();
        fresh.updateMarket(0);
        CityLand t0 = fresh.getCityLand();
        Deposit founding = nearestUnowned(t0, Resource.IRON);
        assertTrue("fixture: an iron field in the nine cells round the founding site", founding != null);
        if (founding != null) {
            LandParcel first = MiningCheck.nearestOffer(fresh.getMarket(), founding.x(), founding.y());
            System.out.printf("   the founding field: %d sites, %,.0f Mt, its centre %.0f plots out; the offer nearest it, %s, runs [%d, %d) x [%d, %d)%n",
                    founding.sites(), founding.amount() / 1e6, LandDrawing.radius(founding.x() - t0.siteX(), founding.y() - t0.siteY()),
                    first.where(), first.getX0(), first.getX1(), first.getY0(), first.getY1());
            /*
             * IRON IN THE GROUND STAYS US$0.40 A TONNE (0.7.120, batch I3;
             * Jerus's D, 2026-10-08): ore fell to .085 abroad (Good.IRON), and
             * Resource.IRON's in-ground share was re-struck to 1/212.5 of it
             * (1/350 of the old .14), so the field a city buys costs what it
             * did - this one about US$185M of ore, where the old share of the
             * new price would have made it about US$112M. The study's own
             * reference, "the founding field's US$180M", went with W1's world.
             */
            double perTonne = Resource.IRON.inGroundShare() * Good.IRON.worldExportPrice();
            assertTrue(String.format("iron in the ground is US$0.40 a tonne (Jerus's D): the in-ground share 1/212.5 of ore's .085 - this"
                            + " field's %,.0f Mt US$%,.1fM of ore", founding.amount() / 1e6, founding.amount() * perTonne / 1000),
                    Math.abs(perTonne - IRON_IN_THE_GROUND) < 1e-15 && Resource.IRON.inGroundShare() == 1.0 / 212.5);
        }

        System.out.println("\n--- a new city's iron is a significant investment, and the funding page sizes to it ---");

        /*
         * Whole fields (0.7.64): the default world puts no iron field in a new
         * city's first ring, and its founding field - 35 sites, 449 Mt to
         * 0.7.98 - comes whole in the one offer holding its centre, at its
         * ground and its tonnes at the in-ground price: about US$180M against
         * a founding treasury of D$100M at 1.00. (At 0.7.58-0.7.63 the
         * cheapest offer with iron was a single shared site in the first
         * ring, 12.8 Mt for about US$5.3M, out of the founding treasury.)
         * Since 0.7.99 (batch W1) the nearest field is ten times the old
         * world's on the mean and lies where its cluster does, some twelve
         * kilometres out on the default world. Buying toward its centre, the
         * offer nearest it each time (its lane pushed out until 0.7.66),
         * lists it; the land office's funding page then sizes its bond to the
         * gap (Game.landCashGap()), and the bond's cash buys it.
         */
        Game founded = new Game(GameFiles.scratch("landcheck-whole-iron"));
        quietly(() -> { founded.newGame(); founded.toggleNextMonth(); });
        boolean noneFirst = true;
        for (LandParcel p : founded.getLandListing()) noneFirst &= !p.hasIron();
        assertTrue("a new default city is offered no iron in its first ring", noneFirst);
        LandManager fm = founded.getLandManager();
        CityLand fl = founded.getCityLand();
        LandParcel whole = null;
        if (founding != null) {
            for (int i = 0; i < 400 && whole == null; i++) {
                LandParcel next = MiningCheck.nearestOffer(fm.getMarket(), founding.x(), founding.y());
                if (next == null) break;
                if (next.contains(founding.x(), founding.y()) && !fl.ownsPlot(founding.x(), founding.y())) whole = next;
                else fm.buyParcel(next.getId(), 1e12, 0);
            }
        }
        assertTrue("buying toward its centre, the offer nearest it each time, lists the founding field", whole != null);
        if (whole != null) {
            double[] onIt = offerFields(fl, whole, Resource.IRON);
            assertTrue("...whole, in one offer: every one of its sites and tonnes",
                    whole.getDeposits() >= founding.sites() && whole.getIronTonnes() >= founding.amount());
            check("...with every other iron field centred on its free plots, recounted", whole.getDeposits(), onIt[0]);
            check("...and their tonnes, to the tonne", whole.getIronTonnes(), onIt[1]);
            java.util.List<Integer> ids = java.util.List.of(whole.getId());
            double rate = founded.getForeignAccounts().getRate();
            System.out.printf("   %s: %d site(s), %,.1f Mt, for US$%,.1fM; the treasury holds %s%,.1fM at %.2f to the dollar%n",
                    whole.where(), whole.getDeposits(), whole.getIronTonnes() / 1e6, whole.getPriceUsd() / 1000,
                    founded.getCurrency().qualifiedSymbol(), founded.getCash() / 1000, rate);
            assertTrue("...past a new city's founding treasury", !founded.canAffordParcel(whole) && founded.landNeedsFunding(ids));
            // The map's hover says whose a field is, whole, wherever the site under the pointer lies.
            int outside = 0;
            for (int k = 0; k < founding.sites(); k++) {
                double[] at = founding.siteAt(k);
                long px = Math.round(founding.x() + at[0]), py = Math.round(founding.y() + at[1]);
                LandMap.Pick under = LandMap.pick(fl, fm.getMarket(), px, py);
                if (under.owner() != LandMap.OFFER || under.offer().getId() != whole.getId()) outside++;
            }
            assertTrue("fixture: some of its sites lie outside the offer's rectangle", outside > 0);
            assertTrue("the map's hover gives the field to the offer holding its centre, whole: \""
                    + LandMap.fieldOwnerWords(fl, fm.getMarket(), founding) + "\"",
                    LandMap.fieldOwnerWords(fl, fm.getMarket(), founding).equals("all of it with " + whole.where() + ", on offer"));
            check("the funding page's gap is the offer's price here less the cash", founded.landCashGap(ids),
                    whole.localPrice(rate) - founded.getCash());
            DebtQuote bond = founded.quoteLongBondForCash(founded.landCashGap(ids), Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE);
            assertTrue("...its bond's cash covers the gap", bond.cashReceived() >= founded.landCashGap(ids));
            int sitesBefore = fm.getIronDeposits();
            double tonnesBefore = fm.getIronReserveTonnes();
            quietly(() -> founded.handleLongBondForCash(founded.landCashGap(ids), Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
            assertTrue("...and once it is issued the cash covers the offer", !founded.landNeedsFunding(ids));
            boolean[] bought = new boolean[1];
            int wholeId = whole.getId();
            quietly(() -> bought[0] = founded.buyLandParcel(wholeId));
            assertTrue("...which the Buy then buys", bought[0]);
            check("the city gains the whole field's sites", fm.getIronDeposits(), sitesBefore + whole.getDeposits());
            check("...and its tonnes", fm.getIronReserveTonnes(), tonnesBefore + whole.getIronTonnes());
            assertTrue("...and the hover gives the field to the city, whole",
                    LandMap.fieldOwnerWords(fl, fm.getMarket(), founding).equals("the city's, whole"));
        }

        System.out.println("\n--- the ground is worked out in the order it was bought ---");

        LandManager order = new LandManager();
        order.updateMarket(0);
        order.restoreIron(2, 3_000_000);           // the centre: two sites, 3 Mt
        CityLand ordered = order.getCityLand();
        field = nearestUnowned(ordered, Resource.IRON);
        LandParcel first = order.getMarket().richest(Resource.IRON);
        for (int i = 0; i < 400 && first == null && field != null; i++) {
            order.buyParcel(MiningCheck.nearestOffer(order.getMarket(), field.x(), field.y()).getId(), 1e12, 0);
            first = order.getMarket().richest(Resource.IRON);
        }
        assertTrue("fixture: an offer with iron, after the centre's", first != null);
        if (first != null) {
            order.buyParcel(first.getId(), 1e12, 0);
            double[] held = ordered.amountsInOrder(Resource.IRON);
            int last = held.length - 1;
            order.extractIron(1_000_000);
            double[] left = order.remainingByHolding(Resource.IRON);
            check("a million tonnes out comes out of the centre first", left[0], 2_000_000);
            check("...leaving the purchase whole", left[last], held[last]);
            order.extractIron(2_500_000);
            left = order.remainingByHolding(Resource.IRON);
            check("past the centre's 3 Mt, the centre is worked out", left[0], 0);
            check("...and the rest comes out of the next bought", left[last], held[last] - 500_000);
            double all = 0;
            for (double d : left) all += d;
            check("...the holdings' remainders add to what remains", all, order.getIronReserveTonnes());
        }

        System.out.println("\n--- ground set by hand: the land drawn again, the iron kept ---");

        /*
         * Since 0.7.67 (spec-grid 2.6: restate() draws as a format-30 save is
         * drawn) the centre is blocks of the figure's level round the site,
         * the last split down to the plot, so its dry ground is the figure to
         * within a plot and never less (a part in a billion until 0.7.66, when
         * a centre's half-side was sized to hold it exactly); the figure is the
         * one set.
         */
        LandManager hand = new LandManager();
        hand.updateMarket(0);
        hand.restoreIron(5, 40_000_000);
        hand.extractIron(1_000_000);
        double want = LandManager.STARTING_SQ_FT + 400 * LandManager.BLOCK_SQ_FT;
        hand.setOwnedSqFt(want);
        CityLand drawn = hand.getCityLand();
        double plotSqFt = LandManager.sqFt(World.KM2_PER_PLOT);
        check("the city owns exactly the figure", hand.getOwnedSqFt(), want);
        assertTrue("...and its land's dry ground is that figure to within a plot, and never less",
                hand.getLandDrySqFt() >= want - 1e-6 && hand.getLandDrySqFt() < want + plotSqFt && LandDrawing.sameGround(want, hand.getLandDrySqFt()));
        check("...all of it in the centre, nothing bought", drawn.purchases().size(), 0);
        check("its iron sites are kept", hand.getIronDeposits(), 5);
        check("...and what remains of its tonnes", hand.getIronReserveTonnes(), 39_000_000);
        check("...and what it had taken out", hand.getExtracted(Resource.IRON), 1_000_000);
        boolean edge = !hand.getListing().isEmpty();
        for (LandParcel p : hand.getListing()) edge &= touchesOwned(drawn.grid(), p);
        assertTrue("offers stand round the new centre, each against it", edge);

        System.out.println("\n--- forest grows back: a twentieth left in sixty years ---");

        // World 2, whose founding coast is wooded: 32.9 of the first 37.4 km2
        // of dry ground round its site (measured; the default world's site
        // stands among lakes, with none).
        LandManager wood = new LandManager(() -> ForeignAccounts.OPENING_RATE, () -> 1.0, () -> 2L, () -> 0);
        wood.setOwnedSqFt(LandManager.STARTING_SQ_FT + 4_000 * LandManager.BLOCK_SQ_FT);
        wood.updateMarket(0);
        double timber = wood.getRemaining(Resource.FOREST);
        assertTrue("fixture: the city's ground has forest on it", timber > 0);
        double cut = wood.extract(Resource.FOREST, timber / 2);
        wood.clearMonth();
        check("clearing a month's flows grows nothing back (a load does that)", wood.getExtracted(Resource.FOREST), cut);
        for (int m = 0; m < 240; m++) wood.endMonth();
        near("each month's end takes FOREST_REGROWTH off what was cut: after twenty years",
                wood.getExtracted(Resource.FOREST), cut * Math.pow(1 - LandManager.FOREST_REGROWTH, 240), 1e-12);
        for (int m = 240; m < 720; m++) wood.endMonth();
        assertTrue("...and after sixty, 95% has grown back", wood.getExtracted(Resource.FOREST) <= cut * .05);

        System.out.println("\n--- the best offer for each need ---");

        Game g = dollarCity("landcheck-best");
        LandMarket market = g.getLandManager().getMarket();
        LandParcel best = g.bestOffer(Game.LandNeed.room());
        boolean bestRoom = best != null && !best.isMostlySea() && g.canAffordParcel(best);
        for (LandParcel p : market.getListing()) {
            if (p.isMostlySea() || !g.canAffordParcel(p)) continue;
            bestRoom &= p.getDryKm2PerUsd() <= best.getDryKm2PerUsd();
        }
        assertTrue("room: the most dry ground a dollar the city can afford, never mostly sea", bestRoom);
        double need = 0;
        for (LandParcel p : market.getListing()) need = Math.max(need, p.getSizeSqFt() / 2);
        LandParcel covers = g.bestOffer(Game.LandNeed.shortfall(need));
        boolean cheapestCovering = covers != null;
        for (LandParcel p : market.getListing()) {
            if (p.getSizeSqFt() >= need) cheapestCovering &= covers.getSizeSqFt() >= need && p.getPriceUsd() >= covers.getPriceUsd();
        }
        assertTrue("a shortfall: the cheapest offer whose dry ground covers it", cheapestCovering);
        // A deposit (0.7.64, batch L2; the most sites a dollar until then): the cheapest offer holding it, what
        // the test player buys - on a city grown toward the iron field nearest its site, the offer nearest it each time, until an offer holds iron.
        Game listed = ironListed("landcheck-best-deposit");
        LandMarket ironMarket = listed.getLandManager().getMarket();
        LandParcel deposit = listed.bestOffer(Game.LandNeed.deposit(Resource.IRON));
        boolean cheapestHolding = deposit != null && deposit.getSites(Resource.IRON) > 0 && deposit == ironMarket.cheapestWith(Resource.IRON);
        for (LandParcel p : ironMarket.getListing()) {
            if (p.getSites(Resource.IRON) > 0 && p.getAmount(Resource.IRON) > 0) cheapestHolding &= p.getPriceUsd() >= deposit.getPriceUsd();
        }
        assertTrue("a deposit: the cheapest offer holding it (LandMarket.cheapestWith()), what the test player buys", cheapestHolding);
        assertTrue("...for oil the same, or none when no offer holds any",
                g.bestOffer(Game.LandNeed.deposit(Resource.OIL)) == market.cheapestWith(Resource.OIL));
        assertTrue("a coast: the cheapest offer with sea in it",
                g.bestOffer(Game.LandNeed.coast()) == market.cheapestWithSea());
    }

    /* ==================================================================
       20. A CITY SAVED AND LOADED IS THE SAME LAND (0.7.57)

       Two cities founded alike buy the same offer; one is saved and loaded.
       Its land comes back field for field - the centre and its blocks, the
       purchase, the offers, what was taken out, the world's totals - the
       other offers as they were listed, and its next month plays to the same
       people, cash and offers as the one that was not. (Since 0.7.67 the
       grid is replayed from the rectangles, node for node.)
       ================================================================== */
    static void savedAndLoaded() throws Exception {
        System.out.println("\n--- a city saved and loaded is the same land ---");

        GameFiles files = GameFiles.scratch("landcheck-world-save");
        Game live = new Game(files);
        quietly(() -> { live.newGame(); live.toggleNextMonth(); });
        LandParcel bought = live.getLandManager().getMarket().bestValue();
        java.util.List<LandParcel> others = live.getLandListing();
        assertTrue("fixture: the city buys an offer", live.buyLandParcel(bought.getId()));
        // ET1: the purchase's ground by relief, given by hand (a generated world has none), crosses the save in keys of its own.
        live.getCityLand().setPurchaseRelief(0, ReadPathCheck.handRelief(bought.getDryKm2()));
        quietly(() -> live.saveGame(4, "land on the world"));
        Game[] back = new Game[1];
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(4); });
        Game loaded = back[0];
        assertTrue("fixture: it loads", loaded.getLoadFailure() == null);
        CityLand a = live.getCityLand(), b = loaded.getCityLand();
        assertTrue("the centre, its blocks and the purchase come back field for field, the grid node for node", a.same(b));
        assertTrue("...the purchase's ground by relief as given, foothill, steep, very steep and shallow sea (ET1)", b.purchases().size() == 1
                && java.util.Arrays.equals(b.purchases().get(0).offer().reliefRow(), ReadPathCheck.handRelief(bought.getDryKm2()))
                && b.totalReliefKm2(CityLand.RELIEF_FOOTHILL) == a.totalReliefKm2(CityLand.RELIEF_FOOTHILL) && b.totalReliefKm2(CityLand.RELIEF_FOOTHILL) > 0);
        boolean offers = live.getLandListing().size() == loaded.getLandListing().size();
        for (int i = 0; offers && i < live.getLandListing().size(); i++) {
            offers = live.getLandListing().get(i).same(loaded.getLandListing().get(i));
        }
        assertTrue("...the offers", offers);
        boolean stood = true;
        for (LandParcel p : others) {
            if (p.getId() == bought.getId()) continue;
            stood &= p.same(loaded.getLandManager().getMarket().find(p.getId()));
        }
        assertTrue("...the others exactly as listed before the purchase", stood);
        check("...the next offer's id", loaded.getLandManager().getMarket().getNextOfferId(),
                live.getLandManager().getMarket().getNextOfferId());
        assertTrue("...what was taken out of the ground",
                java.util.Arrays.equals(live.getLandManager().getDepletionState(), loaded.getLandManager().getDepletionState()));
        assertTrue("...the world's totals and its sea's level",
                java.util.Arrays.equals(live.getLandManager().getWorldTotalsState(), loaded.getLandManager().getWorldTotalsState())
                        && live.getLandManager().getWorldSeaTheta() == loaded.getLandManager().getWorldSeaTheta());
        check("...the square feet owned", loaded.getLandManager().getOwnedSqFt(), live.getLandManager().getOwnedSqFt());
        check("...and the office's block level", loaded.getLandManager().getMarket().getLevel(),
                live.getLandManager().getMarket().getLevel());

        quietly(live::toggleNextMonth);
        quietly(loaded::toggleNextMonth);
        check("its next month plays to the same population", loaded.getPopulationManager().getPopulation(),
                live.getPopulationManager().getPopulation());
        check("...the same cash", loaded.getCash(), live.getCash());
        assertTrue("...and the same land and offers",
                live.getCityLand().same(loaded.getCityLand())
                        && java.util.Arrays.deepEquals(live.getLandManager().getMarket().getOffersState(),
                                loaded.getLandManager().getMarket().getOffersState()));
    }

    /* ==================================================================
       21. AN OLDER SAVE'S LAND IS CONVERTED (0.7.57)

       spec-land 2.9: a save of format 30 carries one figure of ground, a
       pool of iron and nine parcels. The three research cities' land, as
       their saves carry it - city600 at month 612, city2400 at 2412, Jerus's
       at 1851: each one's square feet, iron sites and tonnes, its mines and
       the world seed its 0.7.56 save derives (fixJ1a's notes) - written into
       a format-30 save by hand, and loaded: since 0.7.67 a centre of blocks
       round J1b's site holding its dry ground to within a plot and never
       less, the city's figure its dry plots (a part in a billion, and the
       save's figure, until 0.7.66); at least as many iron sites as mines, its
       tonnes exact, twenty-four places listed. And a city with more mines
       than sites, which are raised to them.

       REFUSED SINCE 0.7.120 (batch I3): format 30 is below the floor
       (GameVersion.OLDEST_LOADABLE_FORMAT, raised to 37 by the rule: old
       saves need not load until the game is published), so each of the four
       is turned away in P7's words, its file untouched, and the conversion
       above is not reached; HA1 removes its unreachable converters.
       ================================================================== */

    /** One research city's land as its save carries it: its name, its world's seed, its square feet, iron sites and tonnes, and its Iron Mines. */
    record Research(String name, long seed, double landOwned, int ironSites, double ironTonnes, int mines) { }

    /** The three research saves' land (the autosaves at months 612, 2412 and 1851), and a city whose mines outnumber its sites. */
    static final Research[] RESEARCH = {
        new Research("city600 m612", 906013741141069877L, 32_635_000, 10, 36200450.60153519, 1),
        new Research("city2400 m2412", -8480926900264452605L, 358_285_000, 64, 218643630.67146584, 0),
        new Research("Jerus m1851", -2365104814562977942L, 964_751_000, 155, 508088779.4794291, 21),
        new Research("more mines than sites", Founding.DEFAULT_WORLD_SEED, 30_000_000, 1, 2_000_000, 3),
    };

    static void converted() throws Exception {
        System.out.println("\n--- an older save's land: refused since 0.7.120 (to 0.7.119 put on the world, once) ---");

        for (Research r : RESEARCH) {
            GameFiles files = GameFiles.scratch("landcheck-convert-" + r.seed());
            Game city = new Game(files);
            quietly(() -> {
                city.newGame();
                BuildingsTemplate mine = city.getBuildingManager().getTemplate(Mining.IRON_MINE);
                if (r.mines() > 0) city.getBuildingManager().addStack(mine, r.mines(), true);
                city.saveGame(4, "older land");
            });
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                    java.nio.file.Files.readString(files.saveFile(4))).getAsJsonObject();
            for (String key : new String[] { "worldSeaTheta", "worldTotals", "landCentre", "landCentreRects", "landHoldings",
                    "landPartFields", "landConverted", "landLanes", "landPurchases", "landOffers", "nextOfferId", "depletion" }) json.remove(key);
            json.addProperty("saveFormat", 30);
            json.addProperty("worldSeed", r.seed());
            json.addProperty("landOwned", r.landOwned());
            json.addProperty("ironDeposits", r.ironSites());
            json.addProperty("ironReserveTonnes", r.ironTonnes());
            com.google.gson.JsonArray parcels = new com.google.gson.JsonArray();
            parcels.add(-105.0);
            parcels.add(10.0);
            for (int i = 0; i < 9; i++) for (double v : new double[] { i + 1, 250_000, 175, 0, 0 }) parcels.add(v);
            json.add("landListing", parcels);
            java.nio.file.Files.writeString(files.saveFile(4), json.toString());
            byte[] before = java.nio.file.Files.readAllBytes(files.saveFile(4));

            Game[] back = new Game[1];
            quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(4); });
            assertTrue("(" + r.name() + ") the format-30 save is refused since 0.7.120, below the floor: in P7's words, nothing of it"
                    + " applied, its file as it was", SaveFileCheck.refusedAtTheFloor(files, 4, back[0], before));
        }
    }

    /** The iron field nearest a city's site, in the nine cells round it, whose centre the city does not own; null when none. */
    static Deposit nearestUnowned(CityLand land, Resource kind) {
        World world = World.of(land.seed());
        long cx = land.siteX() / World.CELL, cy = land.siteY() / World.CELL;
        Deposit nearest = null;
        double best = Double.MAX_VALUE;
        for (long y = cy - 1; y <= cy + 1; y++) {
            for (long x = cx - 1; x <= cx + 1; x++) {
                if (x < 0 || y < 0 || x >= World.CELLS || y >= World.CELLS) continue;
                for (Deposit d : world.fieldsInCell((int) (y * World.CELLS + x), kind)) {
                    double r = LandDrawing.radius(d.x() - land.siteX(), d.y() - land.siteY());
                    if (land.ownsPlot(d.x(), d.y()) || r >= best) continue;
                    best = r;
                    nearest = d;
                }
            }
        }
        return nearest;
    }

    /** The field of a resource nearest a city's site, in the nine cells round it, whose centre plot is dry ground and not the city's (0.7.99): where foundedOn() puts a fixture's city. */
    static Deposit nearestOnDryGround(CityLand land, Resource kind) {
        World world = World.of(land.seed());
        long cx = land.siteX() / World.CELL, cy = land.siteY() / World.CELL;
        Deposit nearest = null;
        double best = Double.MAX_VALUE;
        for (long y = cy - 1; y <= cy + 1; y++) {
            for (long x = cx - 1; x <= cx + 1; x++) {
                if (x < 0 || y < 0 || x >= World.CELLS || y >= World.CELLS) continue;
                for (Deposit d : world.fieldsInCell((int) (y * World.CELLS + x), kind)) {
                    byte c = world.terrainAt(d.x(), d.y());
                    double r = LandDrawing.radius(d.x() - land.siteX(), d.y() - land.siteY());
                    if (c == World.SALT || c == World.FRESH || land.ownsPlot(d.x(), d.y()) || r >= best) continue;
                    best = r;
                    nearest = d;
                }
            }
        }
        return nearest;
    }

    /**
     * A land office whose city is founded on the default world at plot (x, y)
     * rather than its founding site (0.7.99, batch W1): a centre of whole
     * blocks round it holding a new city's dry ground (CityLand.found()),
     * nothing taken out, its figure its dry plots - as LandManager.land()
     * founds one. What a fixture needs a deposit near the city for: since the
     * deposits are fewer and bigger, the default site has none within ten
     * kilometres.
     */
    static LandManager foundedOn(long x, long y) {
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        LandManager lm = new LandManager();
        lm.install(CityLand.found(w, x, y, LandManager.km2(lm.getOwnedSqFt())), new double[CityLand.KINDS], w.totals(), w.seaTheta());
        lm.restoreOwnedSqFt(lm.getLandDrySqFt());
        return lm;
    }

    /** Read by nothing since 0.7.67: the width of the bands section 19 tiled the plane with until then, 7 plots, which no offer was - the pieces are the holdings and the offers standing now. */
    static final double DEAL = 7;

    /* ==================================================================
       22. THE TEST PLAYER KEEPS ITS GROUND AHEAD (0.7.58, batch J1d)

       LongPlaytest.keepGroundAhead(), at each of the playtest's looks: the
       best value for room until no more of the dry ground is built on than
       the ground in use grown BuildAdvice.HORIZON months by the businesses'
       growthFactor(), with BuildAdvice.SLACK past it, spending at most
       GROUND_AHEAD_CASH_SHARE of the cash. The fixtures build a new city's
       ground to 99% and give it its founding treasury, then a tenth too
       little for the best offer, and leave a third city as it was founded.
       Since 0.7.67 (M3b) the room-to-grow move is priced from the same line
       (LongPlaytest.roomToGrow()): the 99% city past it, kept to it, and a
       fourth city built half-way between .85 and the line.
       ================================================================== */
    static void groundKeptAhead() {
        System.out.println("\n--- the test player keeps its ground ahead (0.7.58) ---");

        Game g = dollarCity("landcheck-ahead");
        LandManager land = g.getLandManager();
        double line = LongPlaytest.groundAheadUtilisation(g);
        check("the line is the ground in use HORIZON months out, SLACK past it", line,
                1 / (g.getBusinessInvestment().growthFactor(BuildAdvice.HORIZON) * (1 + BuildAdvice.SLACK)));
        assertTrue("...never more built on than 1 / (1 + SLACK)", line <= 1 / (1 + BuildAdvice.SLACK) + 1e-12);
        land.allocate(land.getAvailableSqFt() - .01 * land.getOwnedSqFt());
        assertTrue("fixture: 99% of the ground is built on, past the line",
                land.getAllocatedSqFt() / land.getOwnedSqFt() > line);
        // The room-to-grow move, priced from the same line (0.7.67, M3b).
        double used = land.getAllocatedSqFt() / land.getOwnedSqFt();
        near("past the line, room to grow is weighed at the output from the line to a city built full (0.7.67)",
                LongPlaytest.roomToGrow(g), Math.max(1, g.getEconomyManager().getMonthGdp()) * (used - line) / (1 - line), 1e-12);
        double cash = g.getCash(), owned = land.getOwnedSqFt();
        int bought = LongPlaytest.groundAheadBought, purchases = g.getCityLand().purchases().size();
        quietly(() -> LongPlaytest.keepGroundAhead(g));
        int made = g.getCityLand().purchases().size() - purchases;
        System.out.printf("   %d offer(s), %.4f km2 dry, D$%,.0fk of D$%,.0fk; built on %.4f against the line %.4f%n",
                made, LandManager.km2(land.getOwnedSqFt() - owned), cash - g.getCash(), cash,
                land.getAllocatedSqFt() / land.getOwnedSqFt(), line);
        assertTrue("it bought ground, each purchase counted", made > 0 && LongPlaytest.groundAheadBought - bought == made);
        assertTrue("...until no more is built on than the line",
                land.getAllocatedSqFt() / land.getOwnedSqFt() <= line);
        assertTrue("...for no more than the cash share",
                cash - g.getCash() <= LongPlaytest.GROUND_AHEAD_CASH_SHARE * cash * (1 + 1e-12));
        assertTrue("...and kept to the line, room to grow is weighed at nothing (0.7.67)", LongPlaytest.roomToGrow(g) == 0);

        /*
         * BETWEEN .85 AND THE LINE (0.7.67, M3b): the old price, gdp x (u - .85)
         * / .15, weighed a city kept at the line as 45 to 67% of its output
         * lost for want of ground, and outranked its power and roads (ensemble
         * seed 14, months 477-490). The fixture builds a new city's ground
         * to half-way between the two.
         */
        Game between = dollarCity("landcheck-room-between");
        LandManager bl = between.getLandManager();
        double betweenLine = LongPlaytest.groundAheadUtilisation(between);
        bl.allocate((.85 + betweenLine) / 2 * bl.getOwnedSqFt() - bl.getAllocatedSqFt());
        double betweenUsed = bl.getAllocatedSqFt() / bl.getOwnedSqFt();
        assertTrue("fixture: built on past .85, within the ground-ahead line", betweenUsed > .85 && betweenUsed <= betweenLine);
        assertTrue("...where room to grow is weighed at nothing: the projection's ground holds",
                LongPlaytest.roomToGrow(between) == 0);

        Game poor = dollarCity("landcheck-ahead-poor");
        LandManager pl = poor.getLandManager();
        pl.allocate(pl.getAvailableSqFt() - .01 * pl.getOwnedSqFt());
        LandParcel best = poor.bestOffer(Game.LandNeed.room());
        double price = best.localPrice(poor.getForeignAccounts().getRate());
        poor.setCashForTest(price / LongPlaytest.GROUND_AHEAD_CASH_SHARE * .9);
        double poorCash = poor.getCash(), poorOwned = pl.getOwnedSqFt();
        int poorShort = LongPlaytest.groundAheadShort;
        assertTrue("fixture: the best value is past the cash share, inside the cash",
                price > LongPlaytest.GROUND_AHEAD_CASH_SHARE * poorCash && poor.canAffordParcel(best));
        quietly(() -> LongPlaytest.keepGroundAhead(poor));
        assertTrue("a look the cash share cannot cover buys nothing", pl.getOwnedSqFt() == poorOwned && poor.getCash() == poorCash);
        assertTrue("...and is counted stopped short", LongPlaytest.groundAheadShort == poorShort + 1);

        Game founded = dollarCity("landcheck-ahead-founded");
        LandManager fl = founded.getLandManager();
        double foundedOwned = fl.getOwnedSqFt();
        assertTrue("fixture: a city as founded is under the line",
                fl.getAllocatedSqFt() / fl.getOwnedSqFt() <= LongPlaytest.groundAheadUtilisation(founded));
        quietly(() -> LongPlaytest.keepGroundAhead(founded));
        assertTrue("...and buys nothing", fl.getOwnedSqFt() == foundedOwned);
    }

    /* ==================================================================
       23. THE TEST PLAYER BUYS ITS IRON A WHOLE FIELD AT A TIME (0.7.64, batch L)

       LongPlaytest.ironWhenNeeded(), at each of the playtest's looks: when an
       Iron Mine would pay (wouldPay()) and every iron site the city owns has
       a mine on it or ordered, the cheapest offer holding iron
       (LandMarket.cheapestWith()) - out of the cash when it covers it, else
       on the land office's funding page's bond (BUILD_BOND_YEARS, sized to
       Game.landCashGap()) when the player's own test for borrowing passes
       (canService()); neither, nothing, and the look counted. Jerus: "Yes
       whole iron fields as one offer, yes that means significant
       investment." The fixtures grow a new city toward the default world's
       iron field nearest its site, the offer nearest it each time (its lane
       pushed out until 0.7.66), until it is listed - to 0.7.98 the founding
       field (35 sites, 449 Mt, about US$180M at 1.6 to the dollar), since
       0.7.99 (batch W1) a field of the fewer and bigger, some twelve
       kilometres out - then hand the treasury the price and
       more, the price less a few thousand, and nothing; a fourth city is
       left as founded, with no iron listed.

       Since 0.7.67 (M3b) the rule buys only a field that pays itself back:
       the mines it would carry (LongPlaytest.fieldEarnings(): staffable,
       each paying on the mining sector's screen) earn a month at least the
       level payment repaying its price over BUILD_BOND_YEARS
       (fieldPayment()). A new city of a month can staff none of them, so on
       these fixtures the field does not pay back and is not bought,
       whatever the cash; the land office's Buy and the funding page's bond,
       which the rule pays with once a field does, are held through
       LongPlaytest.buyWhole() on the same fixtures.
       ================================================================== */
    static void ironAWholeFieldAtATime() {
        System.out.println("\n--- the test player buys its iron a whole field at a time (0.7.64) ---");

        Game rich = ironListed("landcheck-iron-cash");
        LandManager rl = rich.getLandManager();
        LandParcel cheapest = rl.getMarket().cheapestWith(Resource.IRON);
        boolean isCheapest = cheapest != null && cheapest.hasIron();
        for (LandParcel p : rl.getListing()) {
            if (p.hasIron()) isCheapest &= p.getPriceUsd() >= cheapest.getPriceUsd();
        }
        assertTrue("the cheapest whole field: the offer holding iron at the least price, whatever its size", isCheapest);
        assertTrue("fixture: an Iron Mine would pay, and the city owns no unworked iron site",
                LongPlaytest.wouldPay(rich, LongPlaytest.nameOf(rich, Mining.IRON_MINE), Sectors.MINING) && rl.getIronDeposits() <= rich.minesCommitted());
        double rate = rich.getForeignAccounts().getRate();
        rich.setCashForTest(cheapest.localPrice(rate) * 1.25);
        double cash = rich.getCash(), owed = rich.getDebtManager().getAllPrincipal();
        int sites = rl.getIronDeposits(), bought = LongPlaytest.ironFieldsBought;

        /* --- the payback (0.7.67, M3b) --- */
        BuildingsTemplate mine = rich.getBuildingManager().getTemplate(Mining.IRON_MINE);
        double[] earns = LongPlaytest.fieldEarnings(rich, cheapest.getDeposits());
        double payment = LongPlaytest.fieldPayment(rich, cheapest);
        int months = Game.BUILD_BOND_YEARS * 12;
        double monthly = rich.getDebtManager().quoteRate(cheapest.localPrice(rate), months) / 12, repaid = 0;
        for (int k = 1; k <= months; k++) repaid += payment / Math.pow(1 + monthly, k);
        near("a field's payment repays its price here over BUILD_BOND_YEARS at the market's rate", repaid,
                cheapest.localPrice(rate), 1e-9);
        int staffable = rich.getSectors().byKey(Sectors.MINING).staffableCount(mine, cheapest.getDeposits());
        assertTrue("its mines no more than its sites and than the mining sector could staff",
                earns[0] <= Math.min(cheapest.getDeposits(), staffable));
        assertTrue("fixture: a new city of a month staffs none of the field's mines, so it does not pay back",
                staffable == 0 && earns[0] == 0 && earns[1] < payment);
        int noPay = LongPlaytest.ironDoesNotPay;
        quietly(() -> LongPlaytest.ironWhenNeeded(rich));
        System.out.printf("   %s: %d site(s), %,.1f Mt, US$%,.1fM, D$%,.1fM here, D$%,.1fM of cash; %.0f mine(s) earning D$%,.0fk a"
                        + " month against a payment of D$%,.0fk%n", cheapest.where(), cheapest.getDeposits(),
                cheapest.getIronTonnes() / 1e6, cheapest.getPriceUsd() / 1000, cheapest.localPrice(rate) / 1000, cash / 1000,
                earns[0], earns[1], payment);
        assertTrue("with the cash to cover it, a field that does not pay back is not bought, nor anything borrowed",
                rl.getMarket().find(cheapest.getId()) != null && rl.getIronDeposits() == sites && rich.getCash() == cash
                        && rich.getDebtManager().getAllPrincipal() == owed && LongPlaytest.ironFieldsBought == bought);
        assertTrue("...and the look is counted, to ask again at the next", LongPlaytest.ironDoesNotPay == noPay + 1);

        /* --- the payment, once a field pays back: the land office's Buy and the funding page (0.7.64) --- */
        String[] paid = new String[1];
        quietly(() -> paid[0] = LongPlaytest.buyWhole(rich, cheapest, "an iron field"));
        assertTrue("with the cash to cover it, it buys that offer, whole, out of the cash",
                "cash".equals(paid[0]) && rl.getMarket().find(cheapest.getId()) == null
                        && rl.getIronDeposits() == sites + cheapest.getDeposits());
        near("...the cash down by its price here", cash - rich.getCash(), cheapest.localPrice(rate), 1e-9);
        assertTrue("...and nothing borrowed", rich.getDebtManager().getAllPrincipal() == owed);
        int again = rl.getIronDeposits();
        quietly(() -> LongPlaytest.ironWhenNeeded(rich));
        assertTrue("with a site unworked it buys no more", rl.getIronDeposits() == again && LongPlaytest.ironFieldsBought == bought);

        Game shortBy = ironListed("landcheck-iron-bond");
        LandManager sl = shortBy.getLandManager();
        LandParcel field = sl.getMarket().cheapestWith(Resource.IRON);
        double here = field.localPrice(shortBy.getForeignAccounts().getRate());
        shortBy.setCashForTest(here - 5 * PriceLevel.FACTOR);   // five thousand short: today's figure, priced at the founding's level (EP1)
        java.util.List<Integer> ids = java.util.List.of(field.getId());
        assertTrue("fixture: a few thousand short, which the player's test for borrowing carries",
                shortBy.landNeedsFunding(ids) && LongPlaytest.canService(shortBy, shortBy.landCashGap(ids)));
        double owedBefore = shortBy.getDebtManager().getAllPrincipal();
        String[] onBond = new String[1];
        quietly(() -> onBond[0] = LongPlaytest.buyWhole(shortBy, field, "an iron field"));
        assertTrue("short, it borrows the funding page's bond for the gap and buys the offer, whole",
                "bond".equals(onBond[0]) && sl.getMarket().find(field.getId()) == null && sl.getIronDeposits() == field.getDeposits()
                        && shortBy.getDebtManager().getAllPrincipal() > owedBefore);
        assertTrue("...the bond's cash covering it: the treasury not overdrawn", shortBy.getCash() >= 0);

        Game poor = ironListed("landcheck-iron-wait");
        LandManager pl = poor.getLandManager();
        LandParcel dear = pl.getMarket().cheapestWith(Resource.IRON);
        java.util.List<Integer> dearIds = java.util.List.of(dear.getId());
        assertTrue("fixture: a founding treasury, far short, which the player's test for borrowing refuses",
                poor.landNeedsFunding(dearIds) && !LongPlaytest.canService(poor, poor.landCashGap(dearIds)));
        double poorCash = poor.getCash(), poorOwed = poor.getDebtManager().getAllPrincipal();
        String[] neither = { "" };
        quietly(() -> neither[0] = LongPlaytest.buyWhole(poor, dear, "an iron field"));
        assertTrue("neither, it buys nothing and borrows nothing",
                neither[0] == null && pl.getMarket().find(dear.getId()) != null && pl.getIronDeposits() == 0
                        && poor.getCash() == poorCash && poor.getDebtManager().getAllPrincipal() == poorOwed);

        Game founded = dollarCity("landcheck-iron-none");
        ironPays(founded);
        int none = LongPlaytest.ironNoneListed;
        boolean listed = founded.getLandManager().getMarket().cheapestWith(Resource.IRON) != null;
        quietly(() -> LongPlaytest.ironWhenNeeded(founded));
        assertTrue("with no iron listed - a new city's first ring - it buys nothing, and counts the look",
                !listed && founded.getLandManager().getIronDeposits() == 0 && LongPlaytest.ironNoneListed == none + 1);
    }

    /**
     * WN3: iron ore at the goods' literal band (Good.worldImportPrice(), worldExportPrice()), set on its market by hand as CopperRefiningCheck
     * sets copper's. These fixtures' premise is that an Iron Mine would pay; on the world's band at the founding's January (the Random path
     * starts from the prices of January 2000) ore's export floor is .035 against the literal .085 and the mine, 20,000 kg a month against
     * its diesel, loses about 25 a month, so the player's rule would never look at the iron. Nothing here moves a month, so the price holds.
     */
    static void ironPays(Game g) {
        g.getMarkets().get(Good.IRON).setWorldPrices(Good.IRON.worldImportPrice(), Good.IRON.worldExportPrice());
    }

    /** A new city at 1.6 to the dollar grown, by hand, toward the iron field nearest its site (nearestUnowned(); its founding field until 0.7.98) - the offer nearest it each time - until an offer holds iron. */
    static Game ironListed(String label) {
        Game g = dollarCity(label);
        ironPays(g);
        CityLand land = g.getCityLand();
        LandManager lm = g.getLandManager();
        Deposit field = nearestUnowned(land, Resource.IRON);
        for (int i = 0; i < 400 && lm.getMarket().cheapestWith(Resource.IRON) == null; i++) {
            lm.buyParcel(MiningCheck.nearestOffer(lm.getMarket(), field.x(), field.y()).getId(), 1e12, 0);
        }
        return g;
    }

    /** Every field of a resource centred within `out` plots of a city's site (L-infinity) whose centre, seen from the site, passes `in`: its sites and its amount, whole - read off the world's cells, with none of CityLand's short cuts. Called by nothing since 0.7.67: recountOn() is the grid's. */
    static double[] recount(CityLand land, Resource kind, double out, java.util.function.BiPredicate<Double, Double> in) {
        World world = World.of(land.seed());
        double sites = 0, amount = 0;
        for (int cell : CityLand.cellsUnder(land.siteX() - out, land.siteY() - out, land.siteX() + out, land.siteY() + out)) {
            for (Deposit d : world.fieldsInCell(cell, kind)) {
                if (in.test((double) (d.x() - land.siteX()), (double) (d.y() - land.siteY()))) {
                    sites += d.sites();
                    amount += d.amount();
                }
            }
        }
        return new double[] { sites, amount };
    }

    /* ==================================================================
       25. THE LEDGER WITH ZONES AND THE FOREST LAW (0.7.107, batch Z1)

       The three numbers still close with zones and a law: what is owned is
       what is built, what the law keeps from building, what the zones hold
       and what is free for anyone. A sector with no zone allocates and
       releases exactly as anyone does; a zoned sector's allocation comes off
       its zone's held ground first and raises allocated by exactly what was
       built; a refusal takes nothing. And forest is dry ground a building
       can take - it always was - until a law keeps it.
       ================================================================== */
    static void zonesOnTheLedger() {
        System.out.println("\n--- 25. the ledger with zones and the forest law (0.7.107) ---");
        LandManager lm = new LandManager();
        quietly(() -> lm.setOwnedSqFt(LandManager.sqFt(40)));
        double owned = lm.getOwnedSqFt(), forest = lm.getForestSqFt();
        assertTrue("forest is dry ground: part of what the city owns", forest > 0 && forest < owned);
        check("...and with no law, every foot of it free to build on", lm.getAvailableSqFt(), owned);

        assertTrue("a sector with no zone allocates as anyone does", lm.allocate(600000, Sectors.MINING));
        check("...allocated by exactly what was built", lm.getAllocatedSqFt(), 600000);
        check("...and the zone it has not got records nothing", lm.usedBy(Sectors.MINING), 0);
        lm.release(100000, Sectors.MINING);
        check("...and releases as anyone does", lm.getAllocatedSqFt(), 500000);

        lm.getZoning().set(Sectors.MINING, Zoning.Size.KM2, 2, .5);
        lm.getZoning().setForestLaw(.1, .3);
        double kept = .3 * forest;
        near("the ledger closes: owned = built + kept from building + held by zones + free for anyone",
                lm.getAllocatedSqFt() + kept + lm.heldByZones() + lm.getAvailableSqFt(), owned, 1e-12);
        double before = lm.getAllocatedSqFt(), held = lm.heldBy(Sectors.MINING);
        assertTrue("a zoned sector's plot comes off its zone's held ground", lm.allocate(3 * 400000, Sectors.MINING));
        check("...allocated up by exactly what was built", lm.getAllocatedSqFt(), before + 1200000);
        check("...recorded as the zone's used ground", lm.usedBy(Sectors.MINING), 1200000);
        near("...and the zone holds that much less", lm.heldBy(Sectors.MINING), held - 1200000, 1e-12);
        double anyone = lm.getAvailableSqFt();
        assertTrue("another sector's plot past the ground free for anyone is refused", !lm.allocate(anyone + 1, Sectors.RETAIL));
        check("...and took nothing when it refused", lm.getAllocatedSqFt(), before + 1200000);
        near("the ledger still closes",
                lm.getAllocatedSqFt() + kept + lm.heldByZones() + lm.getAvailableSqFt(), owned, 1e-12);
        lm.getZoning().remove(Sectors.MINING);
        lm.getZoning().setForestLaw(0, 0);
        check("un-zoned and the law lifted, the free ground is owned less allocated again",
                lm.getAvailableSqFt(), owned - lm.getAllocatedSqFt());
    }

    /* ==================================================================
       26. THE GROUND BY TYPE (0.7.110, batch I1; docs/studies/spec-materials.md 2.4)

       Each field is of one type (Deposit.type()), and the city's ground is
       counted by type per holding, its fields as far as each holding listed
       and what it listed past them the first type. A city on world
       MiningCheck.IRON_SEED buys iron until it holds both of iron's types.
       Its sites and tonnes by type add up to the whole, each type's to the
       fields of that type it holds; a dig on ANY takes the ground in the
       order it was bought, so E by type is the walk's first E tonnes and
       nothing is kept for it; a dig by type moves that type's E and the
       resource's by exactly what it lifted, and no other; a dig on ANY after
       it takes the walk's next unworked tonne; W = unowned + the remaining
       by type + E by type to the tonne throughout. E by type survives the
       state a save carries, and a save without it reads as the walk. And a
       works of n sites fits only where a piece of its type has n sites free
       - 1-site works fill every site and not one more, a standing works the
       packing cannot place counts against the free sites first - with
       nothing moved. Since 0.7.124 (batch I5) the Iron Mines stand on
       hematite, a site each, a Large Open-Pit Mine on twenty, and the order
       gate packs them (Game.claimsOn(), LandManager.fits()).
       ================================================================== */
    static void byType() {
        System.out.println("\n--- 26. the ground by type (0.7.110) ---");
        final Resource iron = Resource.IRON;
        final Deposit.FieldType hem = Deposit.FieldType.HEMATITE, mag = Deposit.FieldType.MAGNETITE;
        LandManager land = new LandManager(null, null, () -> MiningCheck.IRON_SEED, null);
        land.updateMarket(0);
        CityLand city = land.getCityLand();
        for (int i = 0; i < 300 && (land.getSites(iron, hem) == 0 || land.getSites(iron, mag) == 0); i++) {
            LandParcel offer = land.getMarket().richest(iron);
            if (offer == null) {
                Deposit f = nearestUnowned(city, iron);
                if (f == null) break;
                offer = MiningCheck.nearestOffer(land.getMarket(), f.x(), f.y());
            }
            land.buyParcel(offer.getId(), 1e12, 0);
        }
        assertTrue("fixture: the city holds iron fields of both types", land.getSites(iron, hem) > 0 && land.getSites(iron, mag) > 0);

        // Sites and tonnes by type: the whole, and the fields of each type it holds.
        boolean adds = true, perType = true;
        for (Resource r : Resource.values()) {
            java.util.List<Deposit.FieldType> types = r.typesOf();
            long sites = 0;
            double tonnes = 0;
            long[] held = new long[types.size()];
            double[] heldT = new double[types.size()];
            for (java.util.List<CityLand.Held> h : city.heldFields(r)) {
                for (CityLand.Held f : h) {
                    held[types.indexOf(f.field().type())] += f.sites();
                    heldT[types.indexOf(f.field().type())] += f.amount();
                }
            }
            long[] byCity = city.sitesByType(r);
            for (int t = 0; t < types.size(); t++) {
                sites += land.getSites(r, types.get(t));
                tonnes += land.getOwnedAmount(r, types.get(t));
                perType &= !r.inFields() || (land.getSites(r, types.get(t)) == held[t] && land.getOwnedAmount(r, types.get(t)) == heldT[t]);
                adds &= byCity[t] == land.getSites(r, types.get(t));
            }
            adds &= sites == land.getSites(r) && tonnes == land.getOwnedAmount(r) && land.getSites(r, null) == land.getSites(r);
        }
        System.out.printf("   iron: %d sites, %d hematite and %d magnetite; %,.0f t, %,.0f and %,.0f; %d holdings%n", land.getSites(iron),
                land.getSites(iron, hem), land.getSites(iron, mag), land.getOwnedAmount(iron), land.getOwnedAmount(iron, hem),
                land.getOwnedAmount(iron, mag), 1 + city.purchases().size());
        assertTrue("every resource's sites and tonnes by type add up to its sites and tonnes, exactly", adds);
        assertTrue("...each type's the sites and tonnes of the fields of that type the city holds", perType);
        assertTrue("a type not the resource's holds nothing; a resource of one type is all NONE",
                land.getSites(iron, Deposit.FieldType.LIMESTONE) == 0 && land.getOwnedAmount(iron, Deposit.FieldType.COKING) == 0
                        && land.getSites(Resource.OIL, Deposit.FieldType.NONE) == land.getSites(Resource.OIL)
                        && land.getOwnedAmount(Resource.OIL, Deposit.FieldType.NONE) == land.getOwnedAmount(Resource.OIL));
        assertTrue("W by type: unowned + remaining by type + taken out by type is the world's, to the tonne", wByType(land));

        // A dig on ANY takes the ground in the order it was bought: E by type is the walk's first E tonnes.
        double[][] runs = land.typeRuns(iron);
        int first = (int) runs[0][1], other = 1 - first;
        Deposit.FieldType firstType = iron.typesOf().get(first), otherType = iron.typesOf().get(other);
        double half = Math.floor(runs[0][0] / 2);
        double lifted = land.extract(iron, half);
        double[] e = land.getExtractedByType(iron);
        System.out.printf("   %d runs of one type, the first %s's %,.0f t; half of it dug on ANY%n", runs.length, firstType, runs[0][0]);
        assertTrue("fixture: the ground has a run of each type", runs.length >= 2 && (int) runs[1][1] == other);
        assertTrue("a dig on ANY takes the first run's type and nothing else", lifted == half && e[first] == half && e[other] == 0);
        assertTrue("...and nothing is kept for it: the save carries no E by type", land.getDepletionByTypeState() == null);
        LandManager walker = new LandManager(null, null, () -> MiningCheck.IRON_SEED, null);
        walker.install(city, new double[CityLand.KINDS], land.getWorldTotalsState(), land.getWorldSeaTheta());
        double into = Math.floor((runs[1][0] - runs[0][0]) / 2);
        walker.extract(iron, runs[0][0] + into);
        double[] w2 = walker.getExtractedByType(iron);
        assertTrue("...one past the first run takes the next run's type: the walk", w2[first] == runs[0][0] && w2[other] == into);
        assertTrue("...W by type to the tonne", wByType(land) && wByType(walker));

        // A dig by type moves that type's E and the resource's by what it lifted, and no other.
        double[] before = land.getExtractedByType(iron);
        double eBefore = land.getExtracted(iron), leftOther = land.getRemaining(iron, otherType), leftFirst = land.getRemaining(iron, firstType);
        double dug = land.extract(iron, otherType, 1_000_000);
        double[] after = land.getExtractedByType(iron);
        assertTrue("a dig by type lifts what it asked while its type has it", dug == 1_000_000);
        assertTrue("...its type's E and the resource's rise by exactly that, the other type's not at all", after[other] == before[other] + dug
                && after[first] == before[first] && land.getExtracted(iron) == eBefore + dug);
        assertTrue("...its type's remainder falls by that, the other's not at all",
                land.getRemaining(iron, otherType) == leftOther - dug && land.getRemaining(iron, firstType) == leftFirst);
        assertTrue("...and from then on the resource keeps its E by type", land.getDepletionByTypeState() != null
                && java.util.Arrays.equals(land.getDepletionByTypeState()[iron.ordinal()], after));
        assertTrue("...W by type to the tonne", wByType(land));

        // A dig on ANY after it takes the walk's next unworked tonne: the first run's, before the other type's dug ahead.
        double any = land.extract(iron, 1_000);
        double[] then = land.getExtractedByType(iron);
        assertTrue("a dig on ANY then takes the walk's next unworked tonne, the first run's, not the type dug ahead",
                any == 1_000 && then[first] == after[first] + 1_000 && then[other] == after[other]);
        double toEnd = runs[0][0] - then[first];
        land.extract(iron, toEnd + 500);
        double[] across = land.getExtractedByType(iron);
        assertTrue("...and past the first run's end, the other type's next unworked tonne, after what was dug of it by type",
                across[first] == runs[0][0] && across[other] == then[other] + 500);
        assertTrue("...W by type to the tonne", wByType(land));

        double[] byHolding = land.remainingByHolding(iron);
        double sum = 0;
        for (double h : byHolding) sum += h;
        assertTrue("fixture: some remains", land.getRemaining(iron) > 0);
        near("what remains holding by holding adds up to what remains, each type's E out of its own fields", sum,
                land.getRemaining(iron), 1e-12);

        // Capped at the type's remainder.
        double rest = land.getRemaining(iron, otherType);
        double all = land.extract(iron, otherType, 1e18);
        assertTrue("a dig by type takes at most what remains of its type, then nothing",
                all == rest && land.getRemaining(iron, otherType) == 0 && land.extract(iron, otherType, 1_000) == 0);
        assertTrue("...a type not the resource's gives nothing", land.extract(iron, Deposit.FieldType.LIMESTONE, 1_000) == 0);
        assertTrue("...W by type to the tonne", wByType(land));

        // The state a save carries; one without it reads as the walk.
        LandManager loaded = new LandManager(null, null, () -> MiningCheck.IRON_SEED, null);
        loaded.install(city, land.getDepletionState(), land.getWorldTotalsState(), land.getWorldSeaTheta());
        loaded.restoreDepletionByType(land.getDepletionByTypeState());
        assertTrue("E by type comes back from the save's state to the bit",
                java.util.Arrays.equals(loaded.getExtractedByType(iron), land.getExtractedByType(iron)));
        loaded.restoreDepletionByType(null);
        LandManager walked = new LandManager(null, null, () -> MiningCheck.IRON_SEED, null);
        walked.install(city, new double[CityLand.KINDS], land.getWorldTotalsState(), land.getWorldSeaTheta());
        walked.extract(iron, land.getExtracted(iron));
        assertTrue("...and a save without it reads as a city that dug all of E on ANY", loaded.getDepletionByTypeState() == null
                && java.util.Arrays.equals(loaded.getExtractedByType(iron), walked.getExtractedByType(iron)));

        // Ground by fiat is the first type: a fixture's ore on the default world, whose centre holds no iron field.
        LandManager fiat = new LandManager();
        fiat.restoreIron(7, 12_345_678);
        boolean byFiat = true;
        for (CityLand.Piece piece : fiat.getCityLand().typedPieces(iron)) byFiat &= piece.field() == null;
        assertTrue("ore by fiat is all the first type, its sites and its tonnes", byFiat && fiat.getSites(iron, hem) == 7
                && fiat.getSites(iron, mag) == 0 && fiat.getOwnedAmount(iron, hem) == 12_345_678 && fiat.getDepletionByTypeState() == null);

        // Where a works fits.
        LandManager fresh = new LandManager(null, null, () -> MiningCheck.IRON_SEED, null);
        fresh.install(city, new double[CityLand.KINDS], land.getWorldTotalsState(), land.getWorldSeaTheta());
        int bigHem = 0, bigMag = 0, sitesMag = fresh.getSites(iron, mag);
        for (CityLand.Piece piece : city.typedPieces(iron)) {
            if (piece.type() == hem) bigHem = Math.max(bigHem, piece.sites());
            if (piece.type() == mag) bigMag = Math.max(bigMag, piece.sites());
        }
        java.util.List<LandManager.Claim> none = java.util.List.of();
        System.out.printf("   the largest piece: hematite %d sites, magnetite %d%n", bigHem, bigMag);
        assertTrue("a works fits on its type's largest piece and not on a site more",
                fresh.fits(iron, hem, none, bigHem) && !fresh.fits(iron, hem, none, bigHem + 1)
                        && fresh.fits(iron, mag, none, bigMag) && !fresh.fits(iron, mag, none, bigMag + 1));
        assertTrue("...a 20-site works only where a field of its type has 20 sites", fresh.fits(iron, hem, none, 20) == (bigHem >= 20)
                && fresh.fits(iron, mag, none, 20) == (bigMag >= 20));
        int hemSites = fresh.getSites(iron, hem);
        assertTrue("1-site works on a type fill every site of it, and not one more",
                fresh.fits(iron, hem, java.util.List.of(new LandManager.Claim(hem, 1, hemSites - 1)), 1)
                        && !fresh.fits(iron, hem, java.util.List.of(new LandManager.Claim(hem, 1, hemSites)), 1));
        assertTrue("...ANY works fill both types' sites, the first type's first",
                fresh.fits(iron, null, java.util.List.of(new LandManager.Claim(null, 1, fresh.getSites(iron) - 1)), 1)
                        && !fresh.fits(iron, null, java.util.List.of(new LandManager.Claim(null, 1, fresh.getSites(iron))), 1)
                        && !fresh.fits(iron, mag, java.util.List.of(new LandManager.Claim(null, 1, hemSites)), sitesMag + 1)
                        && fresh.fits(iron, mag, java.util.List.of(new LandManager.Claim(null, 1, hemSites)), bigMag));
        assertTrue("a standing works the packing cannot place counts against its type's free sites first",
                fresh.fits(iron, mag, java.util.List.of(new LandManager.Claim(mag, bigMag + 1, 1)), 1) == (sitesMag > bigMag + 1)
                        && !fresh.fits(iron, mag, java.util.List.of(new LandManager.Claim(mag, sitesMag + 1, 1)), 1));
        assertTrue("a works taking no site always fits; one on a type not the resource's never",
                fresh.fits(iron, mag, java.util.List.of(new LandManager.Claim(null, 1, fresh.getSites(iron))), 0)
                        && !fresh.fits(iron, Deposit.FieldType.LIMESTONE, none, 1));
        long[] sitesBefore = city.sitesByType(iron);
        boolean same = true;
        for (int k = 0; k < 3; k++) same &= fresh.fits(iron, hem, java.util.List.of(new LandManager.Claim(null, 2, 3)), bigHem);
        assertTrue("...and packing is pure: the same answer every time, nothing moved", same
                && java.util.Arrays.equals(city.sitesByType(iron), sitesBefore) && fresh.getDepletionByTypeState() == null
                && fresh.getExtracted(iron) == 0);

        // Game: the sites the buildings on a resource take, by type - the Iron Mine on hematite since 0.7.124 (batch I5).
        Game g = dollarCity("landcheck-bytype");
        BuildingManager bm = g.getBuildingManager();
        bm.addStack(bm.getTemplate(Mining.IRON_MINE), 3, true);
        bm.addStack(bm.getTemplate(74), 2, true);
        assertTrue("the Iron Mines take one site each, on hematite (on ANY to 0.7.123): committedOn counts their sites, none on ANY",
                g.committedOn(iron) == 3 && g.committedOn(iron, null) == 0 && g.committedOn(iron, hem) == 3 && g.committedOn(iron, mag) == 0
                        && g.committedOn(Resource.OIL) == 2);
        bm.addStack(bm.getTemplate(Mining.LARGE_OPEN_PIT), 1, true);
        assertTrue("...a Large Open-Pit Mine twenty (0.7.124), and the claims fits() packs are each template's type, sites and count",
                g.committedOn(iron) == 23 && g.committedOn(iron, hem) == 23 && g.minesCommitted() == 23
                        && g.claimsOn(iron).equals(java.util.List.of(new LandManager.Claim(hem, 1, 3), new LandManager.Claim(hem, 20, 1))));

        // The order gate packs (0.7.124): a works of n sites where a field of its type has n free past the works standing.
        LandManager gl = g.getLandManager();
        gl.restoreSites(iron, 43, 43 * iron.amountPerSite());
        BuildingsTemplate pit = bm.getTemplate(Mining.LARGE_OPEN_PIT), mine = bm.getTemplate(Mining.IRON_MINE),
                magnetite = bm.getTemplate(Mining.MAGNETITE_MINE);
        System.out.printf("   %d hematite sites by fiat, one field, %d taken by the works standing%n", gl.getSites(iron, hem), g.committedOn(iron));
        assertTrue("fixture: a 43-site hematite field by fiat, none magnetite", gl.getSites(iron, hem) == 43 && gl.getSites(iron, mag) == 0
                && gl.getCityLand().typedPieces(iron).size() == 1);
        assertTrue("the order gate is the packing: past the pit's twenty and the mines' three, one more pit fits on the twenty left and"
                        + " not two, twenty Iron Mines and not twenty-one, and no magnetite works on hematite",
                g.hasDepositFor(pit, 1) && !g.hasDepositFor(pit, 2) && g.hasDepositFor(mine, 20) && !g.hasDepositFor(mine, 21)
                        && !g.hasDepositFor(magnetite, 1));
    }

    /** Unowned + the remaining by type + E by type is the world's total, every resource, to the tonne. */
    static boolean wByType(LandManager land) {
        boolean ok = true;
        for (Resource r : Resource.values()) {
            double sum = land.getUnowned(r);
            double[] e = land.getExtractedByType(r);
            for (int t = 0; t < r.typesOf().size(); t++) sum += land.getRemaining(r, r.typesOf().get(t)) + e[t];
            ok &= sum == land.getWorldTotal(r);
        }
        return ok;
    }


    /* ==================================================================
       27. WHERE THE CUT AND THE CLEARING MEET (0.7.138, batch I9;
           docs/studies/spec-materials.md 2.11, 2.15)

       Forestry's crews cut the forest the law lets them (extract(FOREST):
       E), and a building on open forest clears it (C): cut-over ground
       first, its wood moving from E to C, then standing forest, whose wood
       is the salvage cut Forestry sells (takeSalvage()). Where they meet the
       books still close: the salvage is the standing wood only, never the
       crews' cut over again; the cleared ground never grows back, whatever
       the planted stands grow; and W = unowned + remaining + C + E.
       ================================================================== */
    static void cutAndCleared() {
        System.out.println("\n--- 27. where the cut and the clearing meet (0.7.138) ---");
        LandManager lm = new LandManager();
        quietly(() -> lm.setOwnedSqFt(LandManager.sqFt(400)));
        Resource f = Resource.FOREST;
        double km2Wood = World.FOREST_M3_PER_KM2;
        lm.allocate(lm.getBareSqFt());
        assertTrue("fixture: the bare ground built on to the foot, forest beyond it, nothing cleared, nothing to salvage",
                lm.getForestSqFt() > LandManager.sqFt(20) && lm.getForestClearedSqFt() == 0 && lm.getSalvagePending() == 0);
        double cut = lm.extract(f, 2 * km2Wood);
        double standing = lm.getRemaining(f);
        check("the crews cut two square kilometres' wood: E", lm.getDepletionState()[f.ordinal()], cut);
        lm.allocate(LandManager.sqFt(3));
        check("three square kilometres built past the bare ground clear the two cut over first - no salvage in them - and one"
                + " standing, its wood the salvage", lm.getSalvagePending(), km2Wood);
        check("...E is the crews' cut moved into C, nothing of it left to regrow", lm.getDepletionState()[f.ordinal()], 0);
        check("...what stands is less only the standing square kilometre", lm.getRemaining(f), standing - km2Wood);
        near("...and W holds: unowned + remaining + taken out", lm.getUnowned(f) + lm.getRemaining(f) + lm.getExtracted(f),
                lm.getWorldTotal(f), 1e-12);
        double salvage = lm.takeSalvage();
        check("Forestry takes the salvage once: the standing wood, and nothing waits after it", salvage, km2Wood);
        check("...nothing twice", lm.takeSalvage(), 0);
        double cut2 = lm.extract(f, 5 * km2Wood);
        lm.setPlantedGrowth(1e12);
        lm.endMonth();
        check("the crews cut again and stands growing past it bring E to nothing: the forest full again but for the cleared ground",
                lm.getRemaining(f), lm.getOwnedAmount(f) - lm.getForestClearedM3());
        assertTrue("...which never grows back: C still the three square kilometres' wood, W exact",
                cut2 == 5 * km2Wood && lm.getForestClearedM3() == 3 * km2Wood
                && Math.abs(lm.getUnowned(f) + lm.getRemaining(f) + lm.getExtracted(f) - lm.getWorldTotal(f)) <= 1e-9 * lm.getWorldTotal(f));
    }


    /* ==================================================================
       28. THE BOOKS BY RELIEF (ET1, spec-earth2-terrain 3.3)

       A holding's five areas stay what they were; beside them its dry
       ground splits by relief - flat, foothill, steep, very steep - and its
       shallow sea has a figure, counted in the same pass over the same
       plots (CityLand.tally()), for the centre, every offer standing and
       every purchase. The four reliefs add up to the dry ground and the
       shallow sea is a part of the sea. Each is counted again here plot by
       plot, by another road: World.reliefAt() and terrainAt() a plot at a
       time, over a rectangle's plots or the plots the grid says a holding
       owns; the figures are held to the bit, the sum of four products
       against one to a part in a billion. A generated world has no slope:
       all flat, and nothing shallow. The Earth's window of Perth, in the
       fixture, has foothill and a shallow coast, so the condition is caused
       with no file at all; Medellin (hills, steep ground) and Halifax (a
       shallow coast) where earth-2.bin is named. The holdings on the Earth
       are bought by hand, rectangles chosen for the relief in them
       (CityLand.extend(), as IslandNetCheck buys its islands), since a
       land office's offers a block wide would take a hundred rounds to reach
       the hills.
       ================================================================== */

    /** Plots by relief counted by another road: {flat, foothill, steep, very steep, shallow sea, dry, sea} over the plots of [x0, x1) x [y0, y1) that `counted` takes - World.terrainAt() and reliefAt() a plot at a time. */
    static long[] reliefCounted(CityLand land, long x0, long y0, long x1, long y1, java.util.function.BiPredicate<Long, Long> counted) {
        World w = World.of(land.key());
        long[] n = new long[CityLand.RELIEF_AREAS + 2];
        for (long y = Math.max(0, y0); y < Math.min(World.SIDE, y1); y++) {
            for (long x = Math.max(0, x0); x < Math.min(World.SIDE, x1); x++) {
                if (!counted.test(x, y)) continue;
                byte c = w.terrainAt(x, y);
                if (World.dry(c)) {
                    n[w.reliefAt(x, y)]++;
                    n[CityLand.RELIEF_AREAS]++;
                }
                if (c == World.SHALLOW) n[CityLand.RELIEF_SHALLOW]++;
                if (World.salt(c)) n[CityLand.RELIEF_AREAS + 1]++;
            }
        }
        return n;
    }

    /** Whether a record's relief figures (flat to shallow, km2) are the plots counted again, to the bit, add up to its dry area, and its shallow sea lies in its sea. */
    static boolean booked(double[] relief, double dryKm2, double seaKm2, long[] counted) {
        double sum = 0;
        boolean exact = true;
        for (int i = 0; i < CityLand.RELIEF_AREAS; i++) exact &= relief[i] == counted[i] * World.KM2_PER_PLOT;
        for (int i = 0; i < World.RELIEFS; i++) sum += relief[i];
        return exact && Math.abs(sum - dryKm2) <= 1e-9 * Math.max(1, dryKm2) && relief[CityLand.RELIEF_SHALLOW] <= seaKm2 + 1e-12
                && dryKm2 == counted[CityLand.RELIEF_AREAS] * World.KM2_PER_PLOT && seaKm2 == counted[CityLand.RELIEF_AREAS + 1] * World.KM2_PER_PLOT;
    }

    /** 1 where a relief record holds foothill or steeper ground. */
    static int hilly(double[] relief) {
        return relief[CityLand.RELIEF_FOOTHILL] + relief[CityLand.RELIEF_STEEP] + relief[CityLand.RELIEF_VERY_STEEP] > 0 ? 1 : 0;
    }

    /**
     * One city's books by relief held to the plots: the centre's, each purchase's (over the plots the grid gives that holding), the
     * total's, and each of `offers` (over the plots of its rectangle no holding owns). Returns {purchases with foothill or steeper
     * ground, purchases with shallow sea, steep or very steep ground in the city's total as a 0 or 1}.
     */
    static int[] reliefBooks(String name, CityLand land, java.util.List<LandParcel> offers) {
        boolean centre = booked(land.centreReliefState(), land.centreKm2(CityLand.DRY), land.centreKm2(CityLand.SEA),
                reliefCounted(land, land.grid().minX(), land.grid().minY(), land.grid().maxX(), land.grid().maxY(), (x, y) -> land.holdingOf(x, y) == CityLand.CENTRE));
        assertTrue(name + ": the centre's dry ground by relief and its shallow sea are its plots', and its four reliefs add up to its dry ground", centre);
        int hills = 0, shallow = 0;
        boolean holdings = true;
        double[] sum = land.centreReliefState();
        for (int k = 0; k < land.purchases().size(); k++) {
            LandParcel p = land.purchases().get(k).offer();
            final int holding = k + 1;
            holdings &= booked(p.reliefRow(), p.getDryKm2(), p.getKm2(CityLand.SEA),
                    reliefCounted(land, p.getX0(), p.getY0(), p.getX1(), p.getY1(), (x, y) -> land.holdingOf(x, y) == holding));
            hills += hilly(p.reliefRow());
            shallow += p.getReliefKm2(CityLand.RELIEF_SHALLOW) > 0 ? 1 : 0;
            for (int i = 0; i < CityLand.RELIEF_AREAS; i++) sum[i] += p.getReliefKm2(i);
        }
        if (!land.purchases().isEmpty()) assertTrue(name + ": ...so are each of its " + land.purchases().size() + " purchases'", holdings);
        boolean total = true;
        for (int i = 0; i < CityLand.RELIEF_AREAS; i++) total &= Math.abs(land.totalReliefKm2(i) - sum[i]) <= 1e-9 * Math.max(1, sum[i]);
        double four = 0;
        for (int i = 0; i < World.RELIEFS; i++) four += land.totalReliefKm2(i);
        assertTrue(name + ": ...the city's total is the centre's and the purchases' added, its four reliefs its dry ground and its shallow sea within its sea",
                total && Math.abs(four - land.totalKm2(CityLand.DRY)) <= 1e-9 * Math.max(1, four)
                        && land.totalReliefKm2(CityLand.RELIEF_SHALLOW) <= land.totalKm2(CityLand.SEA) + 1e-12);
        boolean standing = true;
        for (LandParcel p : offers) {
            standing &= booked(p.reliefRow(), p.getDryKm2(), p.getKm2(CityLand.SEA),
                    reliefCounted(land, p.getX0(), p.getY0(), p.getX1(), p.getY1(), (x, y) -> !land.ownsPlot(x, y)));
        }
        if (!offers.isEmpty()) assertTrue(name + ": ...and each of its " + offers.size() + " offers', over the plots it holds", standing);
        return new int[] { hills, shallow, land.totalReliefKm2(CityLand.RELIEF_STEEP) + land.totalReliefKm2(CityLand.RELIEF_VERY_STEEP) > 0 ? 1 : 0 };
    }

    /**
     * Holdings bought by hand on the Earth: windows of 16 x 16 plots round the founding site that hold the most foothill or steeper
     * ground (`hills`) or the most shallow sea (`shallow`), the best that leave the ground they take unowned, each bought as the offer
     * it would have been (counted as the market counts it: CityLand.groundWithRelief()).
     */
    static void handBuy(CityLand land, int hills, int shallow) {
        World w = World.of(land.key());
        long reach = 2 * EarthSite.CARD_PLOTS, win = 16;
        java.util.List<long[]> byHills = new java.util.ArrayList<>(), byShallow = new java.util.ArrayList<>();
        for (long y0 = land.siteY() - reach; y0 < land.siteY() + reach; y0 += win) {
            for (long x0 = land.siteX() - reach; x0 < land.siteX() + reach; x0 += win) {
                long steepish = 0, shallowPlots = 0;
                for (long y = y0; y < y0 + win; y++) {
                    for (long x = x0; x < x0 + win; x++) {
                        byte c = w.terrainAt(x, y);
                        if (World.dry(c) && w.reliefAt(x, y) != World.FLAT) steepish++;
                        if (c == World.SHALLOW) shallowPlots++;
                    }
                }
                byHills.add(new long[] { x0, y0, steepish });
                byShallow.add(new long[] { x0, y0, shallowPlots });
            }
        }
        byHills.sort((a, b) -> Long.compare(b[2], a[2]));
        byShallow.sort((a, b) -> Long.compare(b[2], a[2]));
        int id = 1;
        for (int pass = 0; pass < 2; pass++) {
            java.util.List<long[]> from = pass == 0 ? byHills : byShallow;
            int want = pass == 0 ? hills : shallow, got = 0;
            for (long[] c : from) {
                if (got >= want || c[2] == 0) break;
                if (land.grid().unowned(c[0], c[1], c[0] + win, c[1] + win) != win * win) continue;
                CityLand.Ground g = land.groundWithRelief(c[0], c[1], c[0] + win, c[1] + win);
                land.extend(new LandParcel(id++, 1, 0, land.level(), c[0], c[1], c[0] + win, c[1] + win, g.km2(), g.relief(), null, null, 0, 0), 1, 0);
                got++;
            }
        }
    }

    static void byRelief() throws Exception {
        System.out.println("\n--- the books by relief (ET1): flat, foothill, steep, very steep and the shallow sea, beside the five areas ---");

        // A generated world has no slope and no shallow sea: all flat, in the centre, each purchase and each offer.
        LandManager gen = new LandManager();
        gen.updateMarket(0);
        gen.buyParcel(gen.getMarket().bestValue().getId(), 1e12, 0);
        gen.updateMarket(0);
        CityLand generated = gen.getCityLand();
        boolean flat = generated.centreReliefKm2(CityLand.RELIEF_FLAT) == generated.centreKm2(CityLand.DRY)
                && generated.totalReliefKm2(CityLand.RELIEF_FLAT) == generated.totalKm2(CityLand.DRY);
        for (int i = CityLand.RELIEF_FOOTHILL; i < CityLand.RELIEF_AREAS; i++) flat &= generated.centreReliefKm2(i) == 0 && generated.totalReliefKm2(i) == 0;
        java.util.List<LandParcel> everyParcel = new java.util.ArrayList<>(gen.getMarket().getListing());
        for (CityLand.Purchase p : generated.purchases()) everyParcel.add(p.offer());
        for (LandParcel p : everyParcel) {
            flat &= p.getReliefKm2(CityLand.RELIEF_FLAT) == p.getDryKm2();
            for (int i = CityLand.RELIEF_FOOTHILL; i < CityLand.RELIEF_AREAS; i++) flat &= p.getReliefKm2(i) == 0;
        }
        assertTrue("a generated city is all flat: the centre's, the total's, every purchase's and every offer's dry ground flat, nothing steep, nothing shallow",
                flat && !generated.purchases().isEmpty() && everyParcel.size() > 1);
        reliefBooks("a generated city", generated, gen.getMarket().getListing());

        // An Earth holding: Perth's window of the fixture always (hills at its edge, a shallow coast), Medellin and Halifax on the full file.
        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE), expect = EarthCheck.resource(EarthCheck.EXPECT);
        assertTrue("fixture: EarthCheck's fixture and its expected figures are beside the classes", fixture != null && expect != null);
        if (fixture == null || expect == null) return;
        String id = EarthTerrain.use(EarthData.of(fixture));
        double[] perth = null;
        for (String line : new String(expect, java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
            String[] f = line.split("\t", -1);
            if (f.length > 4 && f[1].equals("window") && f[2].equals("Perth")) perth = new double[] { Double.parseDouble(f[3]), Double.parseDouble(f[4]) };
        }
        assertTrue("fixture: Perth's window", perth != null);
        if (perth == null) return;
        earthRelief("Perth (the fixture)", World.Key.earth(Founding.DEFAULT_WORLD_SEED, perth[0], perth[1], id), true, false);
        java.nio.file.Path file = EarthData.locate();
        if (file == null || !java.nio.file.Files.isRegularFile(file)) {
            System.out.println("earth-2.bin not named (-D" + EarthData.PROPERTY + "=<path>): Medellin's hills and Halifax's shallow coast, whole, were not counted;"
                    + " the fixture's Perth held foothill and a shallow coast");
            return;
        }
        earthRelief("Medellin", World.Key.earth(Founding.DEFAULT_WORLD_SEED, 6.25, -75.57, EarthData.EARTH_2), false, true);
        earthRelief("Halifax", World.Key.earth(Founding.DEFAULT_WORLD_SEED, 44.65, -63.57, EarthData.EARTH_2), true, false);
    }

    /**
     * An Earth city's books by relief held to the plots: a land office's centre and its twenty-four offers as it lists them, then a
     * city founded the same way with holdings bought by hand where the ground has hills (and shallow sea where `coast`, steep ground
     * where `steep`).
     */
    static void earthRelief(String name, World.Key key, boolean coast, boolean steep) {
        LandManager office = new LandManager(null, null, () -> key, () -> 0);
        office.updateMarket(0);
        reliefBooks(name + " (the office)", office.getCityLand(), office.getMarket().getListing());
        CityLand land = LandManager.foundingLand(key);
        handBuy(land, 3, coast ? 3 : 0);
        int[] held = reliefBooks(name + " (bought)", land, java.util.List.of());
        System.out.printf("   %s: %.3f km2 dry in the city - flat %.3f, foothill %.3f, steep %.3f, very steep %.3f; shallow sea %.3f of its %.3f sea; %d purchases with hills, %d with shallow sea%n",
                name, land.totalKm2(CityLand.DRY), land.totalReliefKm2(CityLand.RELIEF_FLAT), land.totalReliefKm2(CityLand.RELIEF_FOOTHILL),
                land.totalReliefKm2(CityLand.RELIEF_STEEP), land.totalReliefKm2(CityLand.RELIEF_VERY_STEEP), land.totalReliefKm2(CityLand.RELIEF_SHALLOW),
                land.totalKm2(CityLand.SEA), held[0], held[1]);
        assertTrue(name + ": fixture: the ground holds what the check is for - foothill in a purchase" + (coast ? ", shallow sea in a purchase" : "")
                + (steep ? ", steep ground in the city" : ""), held[0] > 0 && (!coast || held[1] > 0) && (!steep || held[2] > 0));
    }

    /* ==================================================================
       29. THE PLAYER'S GROUND: A DRAFT BOUGHT AS AN OFFER IS (BL1)

       Jerus, 2026-10-26: "revamp how buy land works ... perhaps more
       freedom on the exact selection?" The office lists twenty-four
       rectangles; the map's block picks (MapCheck 14e) ask it to DRAFT the
       ground the player picked, measured as an offer of that rectangle is
       and bought through the offers' own door (docs/queue/BL1-notes.md 1).
       What this holds is the model's half: the price is the office's rule
       (measure()), the purchase leaves the books as an offer's does (a twin
       city buys the offer of the same ground and the grids, the totals, the
       holding and the listing after are the same), the offers the draft's
       ground bit leave the shelf and every other stands as it was, and a
       draft is nowhere the city's own paths look - the listing, the going
       rate, the best-offer rules, the save - and is the month's price's and
       the city's ground's, never an offer's (a month re-prices it under its
       id; the city owning its ground drops it).
       ================================================================== */

    /** An offer's rectangle as plots {x0, y0, x1, y1}. */
    static long[] rectOf(LandParcel p) {
        return new long[] { p.getX0(), p.getY0(), p.getX1(), p.getY1() };
    }

    /** An offer's rectangle in plots. */
    static long plotsOf(LandParcel p) {
        return (p.getX1() - p.getX0()) * (p.getY1() - p.getY0());
    }

    /** Whether two parcels hold the same ground to the plot's figures: the five areas, the sites and amounts of every resource. */
    static boolean sameGround(LandParcel a, LandParcel b) {
        boolean same = true;
        for (int k = 0; k < CityLand.AREAS; k++) same &= Math.abs(a.getKm2(k) - b.getKm2(k)) < 1e-9;
        for (int k = 0; k < CityLand.RELIEF_AREAS; k++) same &= Math.abs(a.getReliefKm2(k) - b.getReliefKm2(k)) < 1e-9;
        for (Resource r : Resource.values()) same &= a.getSites(r) == b.getSites(r) && Math.abs(a.getAmount(r) - b.getAmount(r)) < 1e-6;
        return same;
    }

    /** The standing offers whose free ground the rectangle meets, counted plot by plot: what a draft of it must take off the shelf. */
    static java.util.Set<Integer> bittenBy(CityLand land, java.util.List<LandParcel> listing, long[] r) {
        java.util.Set<Integer> out = new java.util.HashSet<>();
        for (LandParcel o : listing) {
            long x0 = Math.max(o.getX0(), r[0]), y0 = Math.max(o.getY0(), r[1]), x1 = Math.min(o.getX1(), r[2]), y1 = Math.min(o.getY1(), r[3]);
            if (x0 >= x1 || y0 >= y1) continue;
            long free = 0;
            for (long y = y0; y < y1; y++) for (long x = x0; x < x1; x++) if (!land.ownsPlot(x, y)) free++;
            if (free > 0) out.add(o.getId());
        }
        return out;
    }

    static void playersGround() throws Exception {
        System.out.println("\n--- 29. the player's ground: a draft bought as an offer is (BL1) ---");

        // ---- priced as an offer of it is, and not in the office's own figures
        LandManager lm = new LandManager();
        lm.updateMarket(0);
        LandMarket market = lm.getMarket();
        CityLand land = lm.getCityLand();
        java.util.List<LandParcel> listing = market.getListing();
        LandParcel big = listing.get(0);
        for (LandParcel p : listing) if (plotsOf(p) > plotsOf(big)) big = p;
        long b = 1L << big.getLevel();
        int idsBefore = market.getNextOfferId(), listed = listing.size();
        double going = market.goingUsdPerSqFt();
        LandParcel bestBefore = market.bestValue(), cheapBefore = market.cheapest();
        double[][] rowsBefore = market.getOffersState();
        double[][] reliefBefore = market.getOffersReliefState();

        java.util.List<LandParcel> whole = market.draft(java.util.List.of(rectOf(big)));
        LandParcel d = whole.isEmpty() ? null : whole.get(0);
        assertTrue("fixture: the office's largest offer has two blocks or more along one axis to cut in halves",
                (big.getX1() - big.getX0()) / b >= 2 || (big.getY1() - big.getY0()) / b >= 2);
        assertTrue("a draft of a rectangle the office listed: one draft, under a negative id (-1, the counter's first), standing in getDrafts()",
                whole.size() == 1 && d.getId() == -1 && market.getDrafts().size() == 1 && market.getDrafts().get(0) == d);
        if (d == null) return;
        check("...priced to the cent at what the office listed that rectangle at (measure(): the price struck last)", d.getPriceUsd(), big.getPriceUsd());
        assertTrue("...holding the offer's ground, its relief, its fields and its forest, figure for figure", sameGround(d, big));
        assertTrue("...find() knows it, and the office's own offer of the same ground is still listed under its own id",
                market.find(d.getId()) == d && market.find(big.getId()) == big);
        int at = GridOffers.sidePlace((d.getX0() + d.getX1()) / 2.0 - (land.siteX() + 0.5), (d.getY0() + d.getY1()) / 2.0 - (land.siteY() + 0.5));
        assertTrue("...on a side and place as GridOffers sees its centre from the site, so a holding bought from it records them like any",
                d.getSide() == at / GridOffers.PLACES && d.getPlace() == at % GridOffers.PLACES && d.getLevel() == land.level());
        LandParcel q = market.quote(d.getX0(), d.getY0(), d.getX1(), d.getY1());
        assertTrue("quote() is the same measure with no id and nothing kept: the draft's price, id 0, still one draft standing",
                q != null && q.getId() == 0 && q.getPriceUsd() == d.getPriceUsd() && sameGround(q, d) && market.getDrafts().size() == 1);

        // Two drafts of its halves: the ground, the sites and the amounts are the whole's exactly, the price is by the US$5k rounding each is struck at.
        long[] first, second;
        if ((big.getX1() - big.getX0()) / b >= 2) {
            long mid = big.getX0() + ((big.getX1() - big.getX0()) / b / 2) * b;
            first = new long[] { big.getX0(), big.getY0(), mid, big.getY1() };
            second = new long[] { mid, big.getY0(), big.getX1(), big.getY1() };
        } else {
            long mid = big.getY0() + ((big.getY1() - big.getY0()) / b / 2) * b;
            first = new long[] { big.getX0(), big.getY0(), big.getX1(), mid };
            second = new long[] { big.getX0(), mid, big.getX1(), big.getY1() };
        }
        java.util.List<LandParcel> halves = market.draft(java.util.List.of(first, second));
        assertTrue("drafts of its two halves replace the draft standing: two, under new ids (-2, -3), the whole's id gone",
                halves.size() == 2 && halves.get(0).getId() == -2 && halves.get(1).getId() == -3 && market.find(-1) == null
                        && market.getDrafts().size() == 2);
        double sum = halves.get(0).getPriceUsd() + halves.get(1).getPriceUsd();
        assertTrue("...together they cost the whole's price (the rule is linear: the halves differ by at most the one US$5k rounding the pieces add)",
                Math.abs(sum - big.getPriceUsd()) <= 5 + 1e-9);
        double km2 = 0, dry = 0, sea = 0;
        for (LandParcel h : halves) { km2 += h.getKm2(); dry += h.getKm2(CityLand.DRY); sea += h.getKm2(CityLand.SEA); }
        check("...hold the whole's area to the square metre", km2, big.getKm2());
        check("...its dry ground", dry, big.getKm2(CityLand.DRY));
        check("...its sea", sea, big.getKm2(CityLand.SEA));
        boolean fields = true;
        for (Resource r : Resource.values()) {
            fields &= halves.get(0).getSites(r) + halves.get(1).getSites(r) == big.getSites(r)
                    && Math.abs(halves.get(0).getAmount(r) + halves.get(1).getAmount(r) - big.getAmount(r)) < 1e-6;
        }
        assertTrue("...and every field in it, whole, to one half or the other: the sites and amounts of each resource add up", fields);
        java.util.List<LandParcel> again = market.draft(java.util.List.of(second, first));
        assertTrue("drafting the same two rectangles again, in the other order, keeps their ids (the card is keyed by them), each with its own",
                again.size() == 2 && again.get(0).getId() == -3 && again.get(1).getId() == -2
                        && again.get(0).getX0() == second[0] && again.get(1).getX0() == first[0]);
        java.util.List<LandParcel> repeated = market.draft(java.util.List.of(first, first));
        assertTrue("a rectangle given twice is one draft", repeated.size() == 1 && repeated.get(0).getId() == -2);

        // ---- nowhere the city's own paths look
        java.util.List<LandParcel> redrafted = market.draft(java.util.List.of(first, second));
        int idFirst = redrafted.get(0).getId(), idSecond = redrafted.get(1).getId();
        assertTrue("fixture: the halves are drafted again, the first keeping its id (the other, not standing, takes a new one)", idFirst == -2 && idSecond == -4);
        assertTrue("drafts are not in getListing(): the same offers, none under a negative id, the same count",
                market.getListing().size() == listed && market.getListing().stream().noneMatch(p -> p.getId() < 0)
                        && market.getListing().equals(listing));
        check("...the going rate is the offers' alone", market.goingUsdPerSqFt(), going);
        assertTrue("...so are the pickers' bests: the best value, the cheapest, and the shelf the build screens rank",
                market.bestValue() == bestBefore && market.cheapest() == cheapBefore);
        assertTrue("...the next offer's number did not move for drafting (no draft takes nextId)", market.getNextOfferId() == idsBefore);
        assertTrue("...nor did the offers' saved rows, or their relief's, change by a figure: DataSave carries the offers and no draft",
                java.util.Arrays.deepEquals(rowsBefore, market.getOffersState()) && java.util.Arrays.deepEquals(reliefBefore, market.getOffersReliefState()));
        assertTrue("...and offerIn() and emptyWithRoom() read the twenty-four alone", market.emptyWithRoom() == 0
                && market.offersOn(0).stream().allMatch(p -> p.getId() > 0));

        // ---- a month's price, and the city's own ground
        double was = market.find(idFirst).getPriceUsd();
        market.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), 0, 2.0, 5);
        LandParcel repriced = market.find(idFirst);
        LandParcel wouldBe = repriced == null ? null : market.quote(repriced.getX0(), repriced.getY0(), repriced.getX1(), repriced.getY1());
        assertTrue("update() measures the drafts again at the month's price: ids kept, the world's price level doubled, every draft re-priced",
                repriced != null && market.find(idSecond) != null && market.getDrafts().size() == 2 && repriced.getPriceUsd() != was);
        if (repriced == null) return;
        assertTrue("...twice what it was to the rounding (LandMarket.PRICE_STEP_USD, US$5k of today's money) each price is struck at (price(): the ground and the resources both at the price level)",
                Math.abs(repriced.getPriceUsd() - 2 * was) <= LandMarket.PRICE_STEP_USD + 1e-9);
        check("...and to the cent what an offer of that rectangle would be listed at now", repriced.getPriceUsd(), wouldBe.getPriceUsd());
        // A draft longer than an offer: the offer's rectangle and the block beyond it outward, so the city's buying the offer leaves it ground.
        LandParcel beyond = null;
        for (LandParcel p : market.getListing()) if (beyond == null || plotsOf(p) < plotsOf(beyond)) beyond = p;
        int[] out = GridOffers.OUT[beyond.getSide()];
        long bb = 1L << beyond.getLevel();
        long[] longer = { beyond.getX0() + Math.min(0, out[0] * bb), beyond.getY0() + Math.min(0, out[1] * bb),
                beyond.getX1() + Math.max(0, out[0] * bb), beyond.getY1() + Math.max(0, out[1] * bb) };
        java.util.List<LandParcel> pair = market.draft(java.util.List.of(longer));
        long standingFree = land.grid().unowned(longer[0], longer[1], longer[2], longer[3]);
        assertTrue("fixture: the longer draft holds the offer's ground and a block beyond it", pair.size() == 1
                && standingFree > land.grid().unowned(beyond.getX0(), beyond.getY0(), beyond.getX1(), beyond.getY1()));
        int longerId = pair.get(0).getId();
        double longerBefore = pair.get(0).getKm2();
        // The city buys the offer under it (from the shelf: the offer, not the draft).
        assertTrue("fixture: the offer the longer draft overlaps is on the shelf", market.find(beyond.getId()) != null);
        lm.buyParcel(beyond.getId(), 1e12, 0);
        LandParcel longerNow = market.find(longerId);
        assertTrue("a draft whose ground the city then buys in part keeps its id and holds what is left: the block beyond, less than it held",
                longerNow != null && longerNow.getKm2() < longerBefore && longerNow.getKm2() > 0);
        // ...and one the city now owns whole is dropped: a draft of the bought offer's own ground, then the city buys the offer.
        java.util.List<LandParcel> owned = market.getListing();
        LandParcel gone = owned.get(owned.size() / 2);
        java.util.List<LandParcel> mine = market.draft(java.util.List.of(rectOf(gone)));
        int goneId = mine.get(0).getId();
        lm.buyParcel(gone.getId(), 1e12, 0);
        assertTrue("a draft whose ground the city came to own whole is dropped at the update that follows the purchase: not found, not listed in getDrafts()",
                market.find(goneId) == null && market.getDrafts().isEmpty());
        assertTrue("fixture: the bought-whole draft's ground is the city's, every plot", land.grid().unowned(gone.getX0(), gone.getY0(), gone.getX1(), gone.getY1()) == 0);
        assertTrue("a rectangle the city wholly owns, drafted, is no draft", market.draft(java.util.List.of(rectOf(gone))).isEmpty() && market.getDrafts().isEmpty());
        int lastId = market.draft(java.util.List.of(rectOf(market.getListing().get(0)))).get(0).getId();
        market.attach(land);
        assertTrue("attach() - a new city, a load, a restatement - drops the drafts", market.getDrafts().isEmpty() && market.find(lastId) == null);

        // ---- bought as an offer is: a twin city buys the offer of the same ground
        System.out.println("\n--- 29b. a draft bought leaves the books as an offer's purchase does ---");
        LandManager offer = new LandManager(), drafted = new LandManager();
        offer.updateMarket(0);
        drafted.updateMarket(0);
        LandParcel twin = offer.getListing().get(0);
        for (LandParcel p : offer.getListing()) if (plotsOf(p) > plotsOf(twin)) twin = p;
        LandParcel same = drafted.getMarket().find(twin.getId());
        assertTrue("fixture: two cities founded alike list the same offer", same != null && same.same(twin));
        long[] wholeRect = rectOf(twin);
        int draftId = drafted.getMarket().draft(java.util.List.of(wholeRect)).get(0).getId();
        double paidOffer = offer.buyParcel(twin.getId(), 1e12, 0), paidDraft = drafted.buyParcel(draftId, 1e12, 0);
        check("the draft is bought through LandManager.buyParcel() as an offer is: the price paid", paidDraft, paidOffer);
        check("...the owned square feet", drafted.getOwnedSqFt(), offer.getOwnedSqFt());
        check("...the month's land purchases", drafted.getLandPurchasesThisMonth(), offer.getLandPurchasesThisMonth());
        assertTrue("...the blocks purchased, and one purchase in the books", drafted.getBlocksPurchased() == offer.getBlocksPurchased()
                && drafted.getCityLand().purchases().size() == offer.getCityLand().purchases().size());
        assertTrue("...the grid, node for node: the same plots the city's, under the same holding", drafted.getCityLand().grid().sameAs(offer.getCityLand().grid()));
        boolean totals = true;
        for (int k = 0; k < CityLand.AREAS; k++) totals &= Math.abs(drafted.getCityLand().totalKm2(k) - offer.getCityLand().totalKm2(k)) < 1e-9;
        for (int k = 0; k < CityLand.RELIEF_AREAS; k++) totals &= Math.abs(drafted.getCityLand().totalReliefKm2(k) - offer.getCityLand().totalReliefKm2(k)) < 1e-9;
        for (Resource r : Resource.values()) {
            totals &= drafted.getCityLand().totalSites(r) == offer.getCityLand().totalSites(r)
                    && Math.abs(drafted.getCityLand().totalAmount(r) - offer.getCityLand().totalAmount(r)) < 1e-6;
        }
        assertTrue("...the city's ground by area and by relief, and its sites and amounts of every resource, to the tonne", totals);
        LandParcel held = drafted.getCityLand().purchases().get(0).offer(), heldOffer = offer.getCityLand().purchases().get(0).offer();
        assertTrue("...the holding records the ground, the fields and the price (its id, side and place are the draft's own)",
                sameGround(held, heldOffer) && held.getPriceUsd() == heldOffer.getPriceUsd() && held.getId() == draftId
                        && held.getX0() == heldOffer.getX0() && held.getY1() == heldOffer.getY1());
        assertTrue("...and the shelf after: the same offers in the same places under the same ids, field for field, the draft's own place listed again as the offer's",
                listingsAlike(drafted.getListing(), offer.getListing()));
        assertTrue("...and no draft is left", drafted.getMarket().getDrafts().isEmpty());

        for (boolean vault : new boolean[] { false, true }) {
            String way = vault ? "from the vault" : "converting";
            Game g = dollarCity("landcheck-draft-" + (vault ? "vault" : "convert"));
            if (vault) g.setLandPaidFromVault(true);
            LandMarket gm = g.getLandManager().getMarket();
            LandParcel plot = gm.bestValue();
            LandParcel dp = gm.draft(java.util.List.of(rectOf(plot))).get(0);
            double usd = dp.getPriceUsd(), rate = g.getForeignAccounts().getRate();
            double cash = g.getCash(), reserves = g.getForeignAccounts().getReservesUsd(), ownedBefore = g.getLandManager().getOwnedSqFt();
            assertTrue("fixture (" + way + "): the draft is priced and the vault holds the dollars for it", usd > 0 && (!vault || reserves > usd));
            double[] pools = MoneyAudit.pools(g);
            assertTrue("a draft is bought by Game.buyLandParcel(" + way + ")", g.buyLandParcel(dp.getId()));
            double[] shift = moved(pools, MoneyAudit.pools(g));
            if (vault) {
                check(way + ": the treasury's cash does not move", g.getCash(), cash);
                check("...the vault falls by the draft's dollars", g.getForeignAccounts().getReservesUsd(), reserves - usd);
            } else {
                check(way + ": the treasury pays the draft's dollars at the rate", g.getCash(), cash - usd * rate);
                check("...the vault ends where it began", g.getForeignAccounts().getReservesUsd(), reserves);
                check("...and the city's pool fell by exactly that, money across the edge", shift[0], -usd * rate);
            }
            check("...the city owns the draft's dry ground more", g.getLandManager().getOwnedSqFt(), ownedBefore + dp.getSizeSqFt());
            assertTrue("...the receipt names its area and how it was paid", g.getLastLandReceipt().contains(LandManager.areaWords(dp.getSizeSqFt()))
                    && g.getLastLandReceipt().contains(vault ? "out of the vault" : "converting"));
            quietly(g::toggleNextMonth);
            assertTrue("the month after, bought " + way + ", closes its audit and the draft is no draft", Math.abs(g.getLastMoneyAudit().relative()) < 1e-9
                    && Math.abs(g.getPostAuditDrift()) < 1e-6 && gm.getDrafts().isEmpty());
            check("...the budget carries the land at the draft's dollars x the rate",
                    g.getEconomyManager().getNationalAccounts().getLandPurchases(), usd * rate);
            check("...and the month's dollars paid for it", g.getForeignAccounts().getLandUsdThisMonth(), usd);
        }

        // ---- the offers a draft's ground bit leave the shelf; the rest stand as they were
        System.out.println("\n--- 29c. the offers a draft bites leave the shelf, unbought; every other stands as it was ---");
        LandManager bite = new LandManager();
        bite.updateMarket(0);
        LandMarket bm = bite.getMarket();
        CityLand bl = bite.getCityLand();
        java.util.List<LandParcel> shelf = bm.getListing();
        // a block of an offer's free ground, in the middle of the shelf; the block across to its neighbour on the same side too
        LandParcel victim = shelf.get(shelf.size() / 2);
        long vb = 1L << victim.getLevel();
        long[] block = null;
        for (long y = victim.getY0(); y < victim.getY1() && block == null; y += vb) {
            for (long x = victim.getX0(); x < victim.getX1() && block == null; x += vb) {
                if (bl.grid().unowned(x, y, x + vb, y + vb) > 0) block = new long[] { x, y, x + vb, y + vb };
            }
        }
        assertTrue("fixture: the victim offer has a free block to draft", block != null);
        java.util.Set<Integer> expectedBitten = bittenBy(bl, shelf, block);
        assertTrue("fixture: a block of the victim's free ground bites the victim", expectedBitten.contains(victim.getId()));
        int nextBefore = bm.getNextOfferId();
        int dBlock = bm.draft(java.util.List.of(block)).get(0).getId();
        double paid = bite.buyParcel(dBlock, 1e12, 0);
        assertTrue("fixture: the block is bought", paid > 0);
        boolean offShelf = true, standing = true;
        for (LandParcel p : shelf) {
            LandParcel now = bm.find(p.getId());
            if (expectedBitten.contains(p.getId())) offShelf &= now == null;
            else standing &= now != null && now.same(p);
        }
        assertTrue("every offer whose free ground the draft's rectangle met is off the shelf, bought by no one (counted plot by plot: "
                + expectedBitten.size() + " of " + shelf.size() + ")", offShelf);
        assertTrue("...and every one it did not touch stands with its id, its rectangle, its ground and its price, field for field", standing);
        LandParcel relisted = bm.offerIn(victim.getSide(), victim.getPlace());
        assertTrue("...the victim's place is listed again, against the city as it stands: free ground, touching what the city owns, under a new id past the old counter",
                relisted != null && relisted.getId() >= nextBefore && touchesOwned(bl.grid(), relisted)
                        && bl.grid().unowned(relisted.getX0(), relisted.getY0(), relisted.getX1(), relisted.getY1()) > 0);
        assertTrue("...and the shelf is full wherever there is room (an empty place lists once there is: no place waits with room)", bm.emptyWithRoom() == 0);
        // A rectangle over two offers' ground takes both.
        LandManager two = new LandManager();
        two.updateMarket(0);
        LandMarket tm = two.getMarket();
        java.util.List<LandParcel> pairShelf = tm.getListing();
        LandParcel a0 = pairShelf.get(0), a1 = null;
        for (LandParcel p : pairShelf) if (p != a0 && p.getSide() == a0.getSide()) { a1 = p; break; }
        if (a1 != null) {
            long[] across = { Math.min(a0.getX0(), a1.getX0()), Math.min(a0.getY0(), a1.getY0()), Math.max(a0.getX1(), a1.getX1()), Math.max(a0.getY1(), a1.getY1()) };
            java.util.Set<Integer> expected = bittenBy(two.getCityLand(), pairShelf, across);
            int spanId = tm.draft(java.util.List.of(across)).get(0).getId();
            two.buyParcel(spanId, 1e12, 0);
            boolean gone2 = true, stood = true;
            for (LandParcel p : pairShelf) {
                LandParcel now = tm.find(p.getId());
                if (expected.contains(p.getId())) gone2 &= now == null;
                else stood &= now != null && now.same(p);
            }
            assertTrue("a draft across two offers' ground (and what lies between them) takes off the shelf every offer it met - " + expected.size()
                    + " - and no other", expected.size() >= 2 && gone2 && stood);
        } else {
            assertTrue("fixture: two offers on one side to draft across", false);
        }
        // Ground no offer holds: nothing leaves.
        LandManager gapCity = new LandManager();
        gapCity.updateMarket(0);
        LandMarket gm2 = gapCity.getMarket();
        CityLand gl = gapCity.getCityLand();
        java.util.List<LandParcel> gShelf = gm2.getListing();
        long gb = 1L << gm2.getLevel();
        long[] gap = null;
        long cx0 = Math.floorDiv(gl.grid().minX(), gb) - 1, cx1 = Math.floorDiv(gl.grid().maxX() - 1, gb) + 1;
        long cy0 = Math.floorDiv(gl.grid().minY(), gb) - 1, cy1 = Math.floorDiv(gl.grid().maxY() - 1, gb) + 1;
        for (long by = cy0; by <= cy1 && gap == null; by++) {
            for (long bx = cx0; bx <= cx1 && gap == null; bx++) {
                long[] r = { bx * gb, by * gb, bx * gb + gb, by * gb + gb };
                if (bx >= 0 && by >= 0 && GridOffers.onFrontier(gl.grid(), gm2.getLevel(), bx, by) && bittenBy(gl, gShelf, r).isEmpty()) gap = r;
            }
        }
        if (gap == null) {
            // none beside the city (the shelf covers its whole frontier): ground a block past the frontier's furthest block is nobody's offer
            gap = new long[] { gl.grid().maxX() + 40 * gb, gl.siteY() / gb * gb, gl.grid().maxX() + 41 * gb, gl.siteY() / gb * gb + gb };
        }
        int gid = gm2.draft(java.util.List.of(gap)).get(0).getId();
        gapCity.buyParcel(gid, 1e12, 0);
        boolean all = true;
        for (LandParcel p : gShelf) all &= gm2.find(p.getId()) != null && gm2.find(p.getId()).same(p);
        assertTrue("a draft of ground no offer holds takes no offer off the shelf: all " + gShelf.size() + " stand as they were", all);

        // ---- a save holding drafts
        System.out.println("\n--- 29d. drafts are never saved or restored ---");
        GameFiles files = GameFiles.scratch("landcheck-drafts");
        Game saved = new Game(files);
        quietly(() -> { saved.newGame(); saved.toggleNextMonth(); });
        LandMarket sm = saved.getLandManager().getMarket();
        int nextSaved = sm.getNextOfferId();
        LandParcel somewhere = sm.getListing().get(1);
        // The city's own pickers, asked before and after: the build screen's land shortcut (AutoBuilder), the best offer for a need, the shelf.
        double lack = LandManager.sqFt(1e-3);
        LandParcel shortcutBefore = AutoBuilder.shortcutOffer(saved, lack, java.util.Set.of());
        LandParcel roomBefore = saved.bestOffer(Game.LandNeed.room());
        int shelfBefore = saved.landShelf().size();
        sm.draft(java.util.List.of(rectOf(somewhere), rectOf(sm.getListing().get(2))));
        assertTrue("fixture: drafts stand in the city saved, and drafting moved no offer's number", sm.getDrafts().size() == 2 && sm.getNextOfferId() == nextSaved);
        assertTrue("the AutoBuilder's pick (the build screen's land shortcut), the best offer for a need and the shelf the screens rank are the offers' alone, as they were with no draft",
                AutoBuilder.shortcutOffer(saved, lack, java.util.Set.of()) == shortcutBefore && shortcutBefore.getId() > 0
                        && saved.bestOffer(Game.LandNeed.room()) == roomBefore && roomBefore.getId() > 0
                        && saved.landShelf().size() == shelfBefore && saved.landShelf().stream().allMatch(p -> p.getId() > 0));
        quietly(() -> saved.saveGame(5, "drafts in the office"));
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(5));
        assertTrue("fixture: the save loads", back.getLoadFailure() == null);
        assertTrue("a city saved holding drafts loads with none, and no negative id is anywhere in the loaded office",
                back.getLandManager().getMarket().getDrafts().isEmpty() && back.getLandManager().getMarket().find(-1) == null
                        && back.getLandManager().getListing().stream().allMatch(p -> p.getId() > 0));
        assertTrue("...its offers come back as saved, field for field, and the next offer's number is as it was",
                back.getLandManager().getMarket().getNextOfferId() == nextSaved
                        && listingsAlike(back.getLandManager().getListing(), sm.getListing()));
    }

    /* ============================ 30. THE ORE CARD, EVERY ORE (I13-L) ============================ */

    /** The land office's screen on the interface bound to the city (no window), by reflection, as ZoningViewCheck reaches Policy's: its `ore()` and `otherOres()` words. */
    static Object landScreen(Game g) throws ReflectiveOperationException {
        ham.citybuildersim.ui.UserInterface ui = new ham.citybuildersim.ui.UserInterface(g);
        java.lang.reflect.Field f = ham.citybuildersim.ui.UserInterface.class.getDeclaredField("landScreen");
        f.setAccessible(true);
        return f.get(ui);
    }

    /** A package-private record's component, by name: the card's words are the ui package's own. */
    static Object component(Object record, String name) throws ReflectiveOperationException {
        java.lang.reflect.Method m = record.getClass().getDeclaredMethod(name);
        m.setAccessible(true);
        return m.invoke(record);
    }

    /** The screen's other-ore lines, by name: {name -> record}. */
    static java.util.Map<String, Object> otherOres(Object screen) throws ReflectiveOperationException {
        java.lang.reflect.Method m = screen.getClass().getDeclaredMethod("otherOres");
        m.setAccessible(true);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        for (Object line : (java.util.List<?>) m.invoke(screen)) out.put((String) component(line, "name"), line);
        return out;
    }

    static Object ironLine(Object screen) throws ReflectiveOperationException {
        java.lang.reflect.Method m = screen.getClass().getDeclaredMethod("ore");
        m.setAccessible(true);
        return m.invoke(screen);
    }

    static void theOreCard() throws Exception {
        System.out.println("\n--- 30. the Ore card covers every ore: each its deposits, tonnes and mines, and \"nothing is digging\" where a deposit has no mine (I13-L) ---");
        // A city with coal (three thermal sites by fiat on a whole coking field) and iron (three sites by fiat), no mine of either.
        Game g = CoalMiningCheck.coalTown("landcheck-orecard", 3);
        LandManager land = g.getLandManager();
        BuildingManager b = g.getBuildingManager();
        quietly(() -> land.restoreSites(Resource.IRON, 3, 3 * Resource.IRON.amountPerSite()));
        Object screen = landScreen(g);

        java.util.List<OreView.Ore> rows = OreView.ores(g);
        OreView.Ore iron = rows.get(0), coal = rows.stream().filter(o -> o.resource() == Resource.COAL).findFirst().orElse(null);
        assertTrue("fixture: three iron sites and a coal field with no mine of either, and iron the first row",
                iron.resource() == Resource.IRON && iron.deposits() == 3 && coal != null && coal.deposits() >= 3
                && g.committedOn(Resource.IRON) == 0 && g.committedOn(Resource.COAL) == 0);
        boolean figures = true;
        for (OreView.Ore o : rows) {
            figures &= o.deposits() == land.getSites(o.resource()) && o.tonnes() == land.getRemaining(o.resource())
                    && o.mines() == g.committedOn(o.resource()) && o.undug() == (o.mines() < o.deposits());
        }
        assertTrue("every row's figures are the getters the sector pages read: sites, tonnes in the ground, sites the mines take", figures);
        boolean listed = true;
        for (OreView.Ore o : rows) listed &= o.resource() != Resource.OIL && o.resource() != Resource.FOREST && (o == iron || o.deposits() > 0);
        assertTrue("...the oil (a line of its own) and the forest (not in fields) are not rows, and an ore past iron is a row only where a site is owned", listed);
        assertTrue("...and each is dug by the industry that has it: iron by Mining, coal by Coal Mining, copper by Copper Mining, stone by Quarrying, uranium by none",
                Sectors.MINING.equals(OreView.diggerOf(g, Resource.IRON)) && Sectors.COAL_MINING.equals(OreView.diggerOf(g, Resource.COAL))
                && Sectors.COPPER_MINING.equals(OreView.diggerOf(g, Resource.COPPER)) && Sectors.QUARRYING.equals(OreView.diggerOf(g, Resource.STONE))
                && OreView.diggerOf(g, Resource.URANIUM) == null);

        // Neither dug: the card says so of each - iron's words as they were, coal's in its own.
        Object ironCard = ironLine(screen);
        Object coalCard = otherOres(screen).get("Coal");
        assertTrue("nothing digging: iron's card says \"3 deposits\" and flags ore that nothing is digging, as it always did",
                "3 deposits".equals(component(ironCard, "deposits")) && Boolean.TRUE.equals(component(ironCard, "undug")));
        assertTrue("...and the card has a line for coal, flagged \"coal that nothing is digging\", Coal Mining the industry it goes to",
                coalCard != null && Boolean.TRUE.equals(component(coalCard, "undug"))
                && "coal that nothing is digging".equals(component(coalCard, "undugWords"))
                && component(coalCard, "industry") == g.getSectors().byKey(Sectors.COAL_MINING));

        // A coal mine on every coal site: coal is dug, and iron, with no mine, is still flagged.
        quietly(() -> b.addStack(b.getTemplate(ham.citybuildersim.sectors.CoalMining.SURFACE_MINE), 1, true));
        long taken = g.committedOn(Resource.COAL);
        assertTrue("fixture: a surface coal mine stands on " + taken + " of the coal sites", taken >= 1 && taken < coal.deposits());
        quietly(() -> land.restoreSites(Resource.COAL, taken, taken * Resource.COAL.amountPerSite()));
        coal = OreView.ores(g).stream().filter(o -> o.resource() == Resource.COAL).findFirst().orElse(null);
        coalCard = otherOres(screen).get("Coal");
        assertTrue("with a mine on every coal deposit coal is not flagged, and the line still shows its mines",
                coal != null && coal.deposits() == taken && coal.mines() == taken && !coal.undug()
                && coalCard != null && Boolean.FALSE.equals(component(coalCard, "undug")));
        assertTrue("...while iron, with still no mine, is flagged as before", OreView.ores(g).get(0).undug()
                && Boolean.TRUE.equals(component(ironLine(screen), "undug")));

        // An iron mine on every iron site: iron is dug too, and its words are the same ones.
        quietly(() -> b.addStack(b.getTemplate(Mining.IRON_MINE), 1, true));
        long ironTaken = g.committedOn(Resource.IRON);
        assertTrue("fixture: an iron mine stands on " + ironTaken + " of the three iron sites", ironTaken >= 1 && ironTaken < 3);
        quietly(() -> land.restoreSites(Resource.IRON, ironTaken, ironTaken * Resource.IRON.amountPerSite()));
        ironCard = ironLine(screen);
        assertTrue("with a mine on every iron deposit iron is not flagged, and its card reads as it always did",
                !OreView.ores(g).get(0).undug() && Boolean.FALSE.equals(component(ironCard, "undug"))
                && component(ironCard, "mines").equals(ironTaken + " under mines, standing or on site")
                && component(ironCard, "deposits").equals(ironTaken + (ironTaken == 1 ? " deposit" : " deposits")));

        // Uranium, which no industry digs: a line, with no industry to go to.
        quietly(() -> land.restoreSites(Resource.URANIUM, 2, 2 * Resource.URANIUM.amountPerSite()));
        Object uranium = otherOres(screen).get("Uranium");
        assertTrue("an ore no industry digs has a line too, its words that none does and no industry to go to",
                uranium != null && "no industry digs uranium yet".equals(component(uranium, "undugWords"))
                && component(uranium, "industry") == null);
    }

    /** Whether two shelves hold the same offers, field for field, in the same order. */
    static boolean listingsAlike(java.util.List<LandParcel> a, java.util.List<LandParcel> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!a.get(i).same(b.get(i))) return false;
        return true;
    }

    /* ============================ 31. THE CENTRE'S STAMP (AP2) ============================ */

    /** The dry ground a section 31 city is founded on, in km2, and what a restatement draws it again to: four times as much, so more blocks. */
    static final double DRY_KM2 = 1.0, MORE_KM2 = 4 * DRY_KM2;

    static void theCentresStamp() {
        System.out.println("\n--- 31. the centre's stamp is kept between its changes and moves with them (AP2) ---");
        World world = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(world);
        CityLand land = CityLand.found(world, place[0], place[1], DRY_KM2);
        int blocks = land.centreRects().size();
        long first = land.centreStamp();
        long drawn = land.centreStampDrawn();
        report("a founded centre's stamp is the hash drawn from its blocks", first == drawn, blocks + " blocks");
        assertTrue("...and asked again, the same", land.centreStamp() == drawn && land.centreStamp() == first);

        CityLand before = land.copy();
        assertTrue("a restored copy has the original's stamp, kept and drawn", before.centreStamp() == first && before.centreStampDrawn() == first);

        // A restatement with more ground, round the same site (LandDrawing.restate()).
        LandDrawing.Result more = LandDrawing.draw(world, land.siteX(), land.siteY(), MORE_KM2, 0, 0, 0, false);
        land.redraw(more);
        long after = land.centreStamp();
        report("after a restatement with more ground the stamp is the hash of the new blocks", after == land.centreStampDrawn(),
                land.centreRects().size() + " blocks now");
        assertTrue("...and is not the stamp it was", after != first && land.centreRects().size() != blocks);
        assertTrue("...asked again, the same", land.centreStamp() == after);
        assertTrue("a copy taken before it keeps the stamp it had", before.centreStamp() == first && before.centreStamp() != after);

        CityLand later = land.copy();
        assertTrue("a copy taken after it has the new stamp", later.centreStamp() == after && later.centreStampDrawn() == after);

        // A second restatement on the heels of the first, the stamp kept from it: it moves again.
        LandDrawing.Result less = LandDrawing.draw(world, land.siteX(), land.siteY(), DRY_KM2, 0, 0, 0, false);
        land.redraw(less);
        long third = land.centreStamp();
        report("a second restatement, to less ground, moves the kept stamp again to the hash of its blocks",
                third == land.centreStampDrawn() && third != after, land.centreRects().size() + " blocks now");
        assertTrue("...asked again, the same", land.centreStamp() == third);
    }

    /* ==================== 32. WATER IN RECEIPTS AND BEST N STOPS AT DRY GROUND (LND1-A) ==================== */

    /** Captures System.out while `work` runs, for checking GameLog.note() lines beside getLastLandReceipt(). */
    static String captureOut(Runnable work) {
        java.io.PrintStream real = System.out;
        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(buf, true, java.nio.charset.StandardCharsets.UTF_8));
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
        return buf.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    /** A coastal city on the default world pushed outward to the sea until its shelf holds dry-only, mixed and at least three water-only offers. */
    static Game coastalShelfCity(String label) {
        Game g = dollarCity(label);
        g.setCashForTest(50_000_000);
        CityLand ground = g.getCityLand();
        World world = g.getWorld();
        long[] sea = null;
        for (int r = 1; r <= 120 && sea == null; r++) {
            for (int dx = -r; dx <= r && sea == null; dx++) {
                for (int dy = -r; dy <= r && sea == null; dy++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;
                    if (world.terrainAt(ground.siteX() + dx, ground.siteY() + dy) == World.SALT) {
                        sea = new long[] { ground.siteX() + dx, ground.siteY() + dy };
                    }
                }
            }
        }
        if (sea == null) return g;
        for (int pushed = 0; pushed < 60; pushed++) {
            int waterOnly = 0;
            for (LandParcel p : g.landShelf()) {
                if (p.getDryKm2() == 0 && p.getKm2(CityLand.FRESH) + p.getKm2(CityLand.SEA) > 0) waterOnly++;
            }
            if (waterOnly >= 3) break;
            LandParcel target = null;
            double bestDist = Double.POSITIVE_INFINITY;
            for (LandParcel p : g.landShelf()) {
                double cx = (p.getX0() + p.getX1()) * 0.5, cy = (p.getY0() + p.getY1()) * 0.5;
                double dist = Math.hypot(cx - sea[0], cy - sea[1]);
                if (dist < bestDist) { bestDist = dist; target = p; }
            }
            if (target == null) break;
            int id = target.getId();
            quietly(() -> g.buyLandParcel(id));
        }
        return g;
    }

    static Object screenNext(Object screen, int askCount) throws ReflectiveOperationException {
        java.lang.reflect.Field nc = screen.getClass().getDeclaredField("nextCount");
        nc.setAccessible(true);
        nc.setInt(screen, askCount);
        java.lang.reflect.Method m = screen.getClass().getDeclaredMethod("next");
        m.setAccessible(true);
        return m.invoke(screen);
    }

    static String screenBestEmptyLine(Object screen) {
        try {
            java.lang.reflect.Method m = screen.getClass().getDeclaredMethod("bestEmptyLine");
            m.setAccessible(true);
            return (String) m.invoke(screen);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** True when `s` writes a standalone "0 m²" (never matching "900 m²" or "1,800 m²"). */
    static boolean saysZeroArea(String s) {
        return java.util.regex.Pattern.compile("(?<![0-9.,])0 m\u00b2").matcher(s).find();
    }

    static void waterReceiptsAndBestDry() throws Exception {
        System.out.println("\n--- 32. land receipts count water, and the best N stops where dry ground ends (LND1-A) ---");

        Game g = coastalShelfCity("landcheck-lnd1a-coast");
        java.util.List<LandParcel> shelf = g.landShelf();
        java.util.List<Integer> allIds = new java.util.ArrayList<>();
        java.util.List<Integer> dryIds = new java.util.ArrayList<>();
        java.util.List<LandParcel> dryOnly = new java.util.ArrayList<>();
        java.util.List<LandParcel> mixed = new java.util.ArrayList<>();
        java.util.List<LandParcel> waterOnly = new java.util.ArrayList<>();
        for (LandParcel p : shelf) {
            allIds.add(p.getId());
            double d = p.getDryKm2(), w = p.getKm2(CityLand.FRESH) + p.getKm2(CityLand.SEA);
            if (d > 0) dryIds.add(p.getId());
            if (d > 0 && w == 0) dryOnly.add(p);
            else if (d > 0 && w > 0) mixed.add(p);
            else if (d == 0 && w > 0) waterOnly.add(p);
        }
        System.out.printf("   month %d coastal shelf: %d listed (%d dry-only, %d mixed, %d water-only); total dry price US$%.2fk vs whole shelf US$%.2fk%n",
                g.getMonth(), shelf.size(), dryOnly.size(), mixed.size(), waterOnly.size(),
                g.landPriceUsd(dryIds), g.landPriceUsd(allIds));
        assertTrue("fixture: coastal shelf holds dry-only, mixed and at least three water-only offers",
                dryOnly.size() >= 2 && mixed.size() >= 2 && waterOnly.size() >= 3
                        && dryIds.size() < shelf.size() && g.landPriceUsd(allIds) > g.landPriceUsd(dryIds));

        // --- Fault 2: Game.nextLandParcels(n) stops where dry ground ends ---
        java.util.List<Integer> bestAll = g.nextLandParcels(LandMarket.OFFERS);
        java.util.List<Integer> bestPast = g.nextLandParcels(dryIds.size() + 1);
        java.util.List<Integer> bestExact = g.nextLandParcels(dryIds.size());
        report("nextLandParcels(OFFERS) stops at the offers that have dry ground",
                bestAll.equals(dryIds), "got " + bestAll.size() + ", expected " + dryIds.size() + " of " + shelf.size());
        assertTrue("nextLandParcels(dryCount + 1) equals nextLandParcels(dryCount) and takes no water-only offer",
                bestPast.equals(dryIds) && bestExact.equals(dryIds)
                        && bestAll.stream().allMatch(id -> g.getLandManager().getMarket().find(id).getDryKm2() > 0));
        assertTrue("nextLandParcels(1) takes the cheapest dry offer and nextLandParcels(0) is empty",
                g.nextLandParcels(1).equals(dryIds.subList(0, 1)) && g.nextLandParcels(0).isEmpty());

        // --- Fault 2: LandScreen's button N, stepper cap and price show what it will really buy ---
        Object screen = landScreen(g);
        g.setLandPaidFromVault(false);
        g.setCashForTest(g.landPriceLocal(allIds) + 1_000);
        Object nxtConv = screenNext(screen, LandMarket.OFFERS);
        int btnN = (Integer) component(nxtConv, "n");
        int btnListed = (Integer) component(nxtConv, "listed");
        @SuppressWarnings("unchecked")
        java.util.List<Integer> btnIds = (java.util.List<Integer>) component(nxtConv, "ids");
        String btnTotal = (String) component(nxtConv, "total");
        String btnMain = (String) component(component(nxtConv, "button"), "main");
        String expectedDryLocal = ham.citybuildersim.ui.Money.money(g.landPriceLocal(dryIds));
        String expectedAllLocal = ham.citybuildersim.ui.Money.money(g.landPriceLocal(allIds));
        assertTrue("fixture: dry-only total (" + expectedDryLocal + ") differs from whole-shelf total (" + expectedAllLocal + ")",
                !expectedDryLocal.equals(expectedAllLocal));
        report("LandScreen.next() caps N and listed to the dry offers (" + dryIds.size() + "), not the whole shelf (" + shelf.size() + ")",
                btnN == dryIds.size() && btnListed == dryIds.size() && btnIds.equals(dryIds),
                "n=" + btnN + " listed=" + btnListed + " ids=" + btnIds.size());
        report("the button label names the dry count (\"Buy the best " + dryIds.size() + "\") and the total prices only the dry offers",
                ("Buy the best " + dryIds.size()).equals(btnMain) && expectedDryLocal.equals(btnTotal),
                "button=\"" + btnMain + "\" total=\"" + btnTotal + "\" expected=\"" + expectedDryLocal + "\"");

        // Short of cash: "... on credit" still names the dry count and prices only the dry offers.
        g.setCashForTest(g.landPriceLocal(dryIds) * 0.5);
        Object nxtCredit = screenNext(screen, LandMarket.OFFERS);
        String creditMain = (String) component(component(nxtCredit, "button"), "main");
        String creditTotal = (String) component(nxtCredit, "total");
        report("short of cash, the button says \"Buy the best " + dryIds.size() + " on credit\" at the dry offers' price",
                ("Buy the best " + dryIds.size() + " on credit").equals(creditMain) && expectedDryLocal.equals(creditTotal),
                "button=\"" + creditMain + "\" total=\"" + creditTotal + "\"");

        // Paying from the vault: total is in USD for the dry offers alone.
        g.setCashForTest(50_000_000);
        g.setLandPaidFromVault(true);
        Object nxtVault = screenNext(screen, LandMarket.OFFERS);
        String vaultTotal = (String) component(nxtVault, "total");
        String expectedDryUsd = ham.citybuildersim.ui.Money.usd(g.getMoneyReform().shownUsd(g.landPriceUsd(dryIds)));
        report("from the vault, the total prices only the dry offers in US$",
                expectedDryUsd.equals(vaultTotal) && (Integer) component(nxtVault, "n") == dryIds.size(),
                "total=\"" + vaultTotal + "\" expected=\"" + expectedDryUsd + "\"");
        g.setLandPaidFromVault(false);

        // Buying nextLandParcels(OFFERS) on a twin city leaves every water-only offer standing.
        Game dryBuyer = coastalShelfCity("landcheck-lnd1a-buybest");
        java.util.List<Integer> standingWaterIds = new java.util.ArrayList<>();
        int dryCountTwin = 0;
        for (LandParcel p : dryBuyer.landShelf()) {
            if (p.getDryKm2() > 0) dryCountTwin++;
            else standingWaterIds.add(p.getId());
        }
        int boughtDry = quietly(() -> dryBuyer.buyLandParcels(dryBuyer.nextLandParcels(LandMarket.OFFERS)), true);
        boolean allWaterLeft = true;
        for (int wid : standingWaterIds) {
            if (dryBuyer.getLandManager().getMarket().find(wid) == null) allWaterLeft = false;
        }
        report("buying nextLandParcels(OFFERS) buys all " + dryCountTwin + " dry offers and leaves all " + standingWaterIds.size() + " water-only offers standing",
                boughtDry == dryCountTwin && allWaterLeft,
                "bought=" + boughtDry + " allWaterLeft=" + allWaterLeft);

        // --- Fault 1: receipts & GameLog notes report dry ground and water accurately ---
        // (a) Single dry-only plot
        LandParcel d1 = dryOnly.get(0);
        String logDry = captureOut(() -> g.buyLandParcel(d1.getId()));
        String recDry = g.getLastLandReceipt();
        String wantDry = LandManager.areaWords(d1.getSizeSqFt()) + " of dry ground";
        report("single dry-only plot receipt names dry ground",
                recDry.startsWith("Bought " + wantDry + " for ") && !saysZeroArea(recDry) && !recDry.contains("of water")
                        && logDry.contains(recDry),
                recDry);

        // (b) Single mixed plot (dry + water)
        LandParcel m1 = mixed.get(0);
        double m1Water = m1.getKm2(CityLand.FRESH) + m1.getKm2(CityLand.SEA);
        String logMixed = captureOut(() -> g.buyLandParcel(m1.getId()));
        String recMixed = g.getLastLandReceipt();
        String wantMixed = LandManager.areaWords(m1.getSizeSqFt()) + " of dry ground and "
                + LandManager.areaWords(LandManager.sqFt(m1Water)) + " of water";
        report("single mixed plot receipt names both dry ground and water",
                recMixed.startsWith("Bought " + wantMixed + " for ") && !saysZeroArea(recMixed)
                        && logMixed.contains(recMixed),
                recMixed);

        // (c) Single pure-water plot picked directly (converting, out of the vault, and short vault top-up)
        LandParcel w1 = waterOnly.get(0);
        double w1Area = w1.getKm2(CityLand.FRESH) + w1.getKm2(CityLand.SEA);
        String wantW1 = LandManager.areaWords(LandManager.sqFt(w1Area)) + " of water";
        String logW1 = captureOut(() -> g.buyLandParcel(w1.getId()));
        String recW1 = g.getLastLandReceipt();
        report("single pure-water plot (converting) names its water, never \"0 m\u00b2\"",
                recW1.startsWith("Bought " + wantW1 + " for ") && !saysZeroArea(recW1) && !recW1.contains("of dry ground")
                        && recW1.contains("converting") && logW1.contains(recW1),
                recW1);

        // (d) Multi-plot batch: dry-only + mixed + pure-water (ending on pure-water, Jerus's screenshot case)
        LandParcel d2 = dryOnly.get(1), m2 = mixed.get(1), w2 = waterOnly.get(1);
        double sumDry = d2.getDryKm2() + m2.getDryKm2();
        double w2Area = w2.getKm2(CityLand.FRESH) + w2.getKm2(CityLand.SEA);
        double sumWater = m2.getKm2(CityLand.FRESH) + m2.getKm2(CityLand.SEA) + w2Area;
        String wantBatch = LandManager.areaWords(LandManager.sqFt(sumDry)) + " of dry ground and "
                + LandManager.areaWords(LandManager.sqFt(sumWater)) + " of water";
        String wantW2 = LandManager.areaWords(LandManager.sqFt(w2Area)) + " of water";
        int[] batchGot = { 0 };
        String logBatch = captureOut(() -> batchGot[0] = g.buyLandParcels(java.util.List.of(d2.getId(), m2.getId(), w2.getId())));
        String recBatch = g.getLastLandReceipt();
        report("batch ending on a water plot counts both dry ground and water in all, and names the last plot's water",
                batchGot[0] == 3
                        && recBatch.startsWith("Bought 3 plots, " + wantBatch + " in all, for ")
                        && recBatch.contains(". The last: Bought " + wantW2 + " for ")
                        && !saysZeroArea(recBatch),
                recBatch);
        report("...and its GameLog note records both dry ground and water in all",
                logBatch.contains("Bought 3 plots, " + wantBatch + " in all, for ")
                        && logBatch.contains("Bought " + wantW2 + " for "),
                logBatch.trim());

        // (e) Vault and short-vault receipts on pure-water plots, plus all-water batch and all-water shelf
        Game waterShelfCity = dollarCity("landcheck-lnd1a-allwater");
        waterShelfCity.setCashForTest(50_000_000);
        LandParcel pFresh = new LandParcel(501, 0, 0, 0, 0, 0, 0, 0,
                new double[] { 0.1008, 0, 0.1008, 0, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 1.5, 1);
        LandParcel pSea = new LandParcel(502, 0, 1, 0, 0, 0, 0, 0,
                new double[] { 0.2016, 0, 0, 0.2016, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 2.0, 1);
        LandParcel pBothW = new LandParcel(503, 0, 2, 0, 0, 0, 0, 0,
                new double[] { 0.4032, 0, 0.0927, 0.3105, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 3.5, 1);
        waterShelfCity.getLandManager().getMarket().putOffers(java.util.List.of(pFresh, pSea, pBothW));
        assertTrue("all-water shelf: nextLandParcels(5) returns empty", waterShelfCity.nextLandParcels(5).isEmpty());
        Object waterScreen = landScreen(waterShelfCity);
        Object waterNext = screenNext(waterScreen, 5);
        int wN = (Integer) component(waterNext, "n");
        int wListed = (Integer) component(waterNext, "listed");
        @SuppressWarnings("unchecked")
        java.util.List<Integer> wIds = (java.util.List<Integer>) component(waterNext, "ids");
        String emptyLine = screenBestEmptyLine(waterScreen);
        report("all-water shelf: LandScreen.next() has n=0, listed=0, empty ids and says no offer has dry ground",
                wN == 0 && wListed == 0 && wIds.isEmpty() && emptyLine != null && emptyLine.toLowerCase(java.util.Locale.ROOT).contains("dry ground"),
                "n=" + wN + " listed=" + wListed + " ids=" + wIds.size() + " emptyLine=\"" + emptyLine + "\"");
        java.lang.reflect.Method officeBestM = waterScreen.getClass().getDeclaredMethod("officeBest");
        officeBestM.setAccessible(true);
        java.lang.reflect.Method sideChipsM = waterScreen.getClass().getDeclaredMethod("sideChips");
        sideChipsM.setAccessible(true);
        Object waterBest = officeBestM.invoke(waterScreen);
        boolean anyWaterBestChip = false;
        for (Object chip : (java.util.List<?>) sideChipsM.invoke(waterScreen)) {
            if (Boolean.TRUE.equals(component(chip, "bestValue"))) anyWaterBestChip = true;
        }

        // Vault payment on a single pure-water plot
        waterShelfCity.setLandPaidFromVault(true);
        double reserves = waterShelfCity.getForeignAccounts().getReservesUsd();
        assertTrue("fixture: vault holds enough for the fresh-water plot", reserves > pFresh.getPriceUsd());
        boolean boughtVault = quietly(() -> waterShelfCity.buyLandParcel(pFresh.getId()), true);
        String recVault = waterShelfCity.getLastLandReceipt();
        String wantFresh = LandManager.areaWords(LandManager.sqFt(0.1008)) + " of water";
        report("pure-water plot paid out of the vault names its water, never \"0 m\u00b2\"",
                boughtVault && recVault.startsWith("Bought " + wantFresh + " for ")
                        && recVault.contains("out of the vault") && !saysZeroArea(recVault),
                recVault);

        // Short vault top-up on a multi-water batch (2 water-only plots)
        double keepUsd = pSea.getPriceUsd() + pBothW.getPriceUsd() * 0.5;
        quietly(() -> waterShelfCity.sellForeignCurrency(
                (waterShelfCity.getForeignAccounts().getReservesUsd() - keepUsd) * waterShelfCity.getForeignAccounts().getRate()));
        int[] wbGot = { 0 };
        String logWb = captureOut(() -> wbGot[0] = waterShelfCity.buyLandParcels(java.util.List.of(pSea.getId(), pBothW.getId())));
        String recWb = waterShelfCity.getLastLandReceipt();
        String wantSumW = LandManager.areaWords(LandManager.sqFt(0.2016 + 0.4032)) + " of water";
        String wantLastW = LandManager.areaWords(LandManager.sqFt(0.4032)) + " of water";
        report("batch of two water-only plots (short vault top-up) sums water in all and names the last plot's water",
                wbGot[0] == 2
                        && recWb.startsWith("Bought 2 plots, " + wantSumW + " in all, for ")
                        && recWb.contains(". The last: Bought " + wantLastW + " for ")
                        && recWb.contains("held only")
                        && !saysZeroArea(recWb) && !recWb.contains("of dry ground")
                        && logWb.contains("Bought 2 plots, " + wantSumW + " in all, for "),
                recWb);

        // (f) Ice-only parcel priced by LandMarket.price() (Earth polar ground: total > 0, dry == 0, water == 0 -> price == 0)
        Game iceCity = dollarCity("landcheck-lnd1a-ice");
        iceCity.setCashForTest(50_000_000);
        double[] iceKm2 = new double[] { 0.1152, 0, 0, 0, 0 };
        double icePrice = LandMarket.price(iceKm2, new double[Resource.values().length],
                iceCity.getLandManager().getGroundUsdPerSqFt(), 1);
        assertTrue("fixture: LandMarket.price() prices bare ice at zero", icePrice == 0);
        LandParcel pIce = new LandParcel(601, 0, 0, 0, 0, 0, 0, 0,
                iceKm2, new int[Resource.values().length], new double[Resource.values().length], icePrice, 1);
        iceCity.getLandManager().getMarket().putOffers(java.util.List.of(pIce));
        assertTrue("ice-only shelf: nextLandParcels(5) returns empty", iceCity.nextLandParcels(5).isEmpty());

        // Finding 4: no BEST VALUE on all-water or ice-only shelves, and ice-only empty line does not say "water"
        Object iceScreen = landScreen(iceCity);
        Object iceBest = officeBestM.invoke(iceScreen);
        boolean anyIceBestChip = false;
        for (Object chip : (java.util.List<?>) sideChipsM.invoke(iceScreen)) {
            if (Boolean.TRUE.equals(component(chip, "bestValue"))) anyIceBestChip = true;
        }
        report("all-water and ice-only shelves have no BEST VALUE offer and no BEST VALUE side chip",
                waterBest == null && iceBest == null && !anyWaterBestChip && !anyIceBestChip,
                "waterBest=" + waterBest + " iceBest=" + iceBest + " chips=" + anyWaterBestChip + "/" + anyIceBestChip);
        String iceEmptyLine = screenBestEmptyLine(iceScreen);
        report("ice-only shelf empty line names dry ground and does not tell the player to pick water",
                iceEmptyLine != null && iceEmptyLine.toLowerCase(java.util.Locale.ROOT).contains("dry ground")
                        && !iceEmptyLine.toLowerCase(java.util.Locale.ROOT).contains("water"),
                "emptyLine=\"" + iceEmptyLine + "\"");

        // Finding 2: buying bare ice priced at zero succeeds, writes & logs its receipt, and does not stop a batch early
        boolean[] boughtIce = { false };
        String logIce = captureOut(() -> boughtIce[0] = iceCity.buyLandParcel(pIce.getId()));
        String recIce = iceCity.getLastLandReceipt();
        String wantIce = LandManager.areaWords(LandManager.sqFt(0.1152)) + " of ice";
        String wantZeroUsd = Formats.INSTANCE.usdPrice(0, iceCity.getCurrency());
        report("zero-priced bare-ice plot reads as bought, logs receipt, and does not claim conversion or vault",
                boughtIce[0] && recIce.startsWith("Bought " + wantIce + " for " + wantZeroUsd)
                        && !saysZeroArea(recIce) && !recIce.contains("converting") && !recIce.contains("vault")
                        && logIce.contains(recIce),
                "bought=" + boughtIce[0] + " receipt=\"" + recIce + "\"");
        LandParcel pIce2 = new LandParcel(602, 0, 0, 0, 0, 0, 0, 0,
                iceKm2, new int[CityLand.KINDS], new double[CityLand.KINDS], icePrice, 1);
        LandParcel pAfterIce = new LandParcel(603, 0, 1, 0, 0, 0, 0, 0,
                new double[] { 0.1008, 0.1008, 0, 0, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 2.5, 1);
        iceCity.getLandManager().getMarket().putOffers(java.util.List.of(pIce2, pAfterIce));
        int[] iceBatch = { 0 };
        String logIceBatch = captureOut(() -> iceBatch[0] = iceCity.buyLandParcels(java.util.List.of(pIce2.getId(), pAfterIce.getId())));
        String recIceBatch = iceCity.getLastLandReceipt();
        report("batch starting with zero-priced bare ice buys both plots and does not stop early",
                iceBatch[0] == 2 && iceCity.getLandManager().getMarket().find(pAfterIce.getId()) == null
                        && recIceBatch.startsWith("Bought 2 plots, ") && logIceBatch.contains("Bought 2 plots, "),
                "bought=" + iceBatch[0] + " receipt=\"" + recIceBatch + "\"");

        // (g) Finding 1: buying 2 of 5 funded plots leaves live-only funding, and missing IDs never abort buyLandParcels()
        Game fundCity = dollarCity("landcheck-lnd1a-funding");
        java.util.List<Integer> five = fundCity.nextLandParcels(5);
        assertTrue("fixture: five dry offers standing for funding test", five.size() == 5);
        double firstTwoPrice = fundCity.landPriceLocal(five.subList(0, 2));
        double thirdPrice = fundCity.landPriceLocal(five.subList(2, 3));
        fundCity.setCashForTest(firstTwoPrice + thirdPrice / 2);
        java.util.List<Integer> covered = fundCity.landCovered(five);
        assertTrue("fixture: cash covers first 2 of 5 plots", covered.equals(five.subList(0, 2)));
        Object fundScreen = landScreen(fundCity);
        java.lang.reflect.Method stageFundingM = fundScreen.getClass().getDeclaredMethod("stageFunding", java.util.List.class);
        stageFundingM.setAccessible(true);
        java.lang.reflect.Method settleFundingM = fundScreen.getClass().getDeclaredMethod("settleFunding");
        settleFundingM.setAccessible(true);
        java.lang.reflect.Field fundingIdsF = fundScreen.getClass().getDeclaredField("fundingIds");
        fundingIdsF.setAccessible(true);
        java.lang.reflect.Method fundingM = fundScreen.getClass().getDeclaredMethod("funding", java.util.List.class);
        fundingM.setAccessible(true);
        java.lang.reflect.Method offersM = fundScreen.getClass().getDeclaredMethod("offers", java.util.List.class);
        offersM.setAccessible(true);
        stageFundingM.invoke(fundScreen, five);
        int boughtTwo = quietly(() -> fundCity.buyLandParcels(covered), true);
        assertTrue("fixture: 2 covered plots bought", boughtTwo == 2);
        settleFundingM.invoke(fundScreen);
        @SuppressWarnings("unchecked")
        java.util.List<Integer> afterSettle = (java.util.List<Integer>) fundingIdsF.get(fundScreen);
        java.util.List<Integer> restThree = five.subList(2, 5);
        Object settledSummary = fundingM.invoke(fundScreen, afterSettle == null ? java.util.List.of() : afterSettle);
        String settledPriceLine = (String) component(settledSummary, "priceLine");
        java.util.List<?> settledOffers = (java.util.List<?>) offersM.invoke(fundScreen, afterSettle == null ? java.util.List.of() : afterSettle);
        String settledBtn = settledOffers.isEmpty() ? "" : (String) component(component(settledOffers.get(0), "action"), "main");
        java.util.List<?> staleOffers = (java.util.List<?>) offersM.invoke(fundScreen, five);
        String staleBtn = staleOffers.isEmpty() ? "" : (String) component(component(staleOffers.get(0), "action"), "main");
        report("settleFunding drops bought plots: fundingIds shrinks 5->3 and offers say \"Buy 3 plots\"",
                restThree.equals(afterSettle) && settledPriceLine.startsWith("3 plots cost ")
                        && settledBtn.startsWith("Buy 3 plots") && staleBtn.startsWith("Buy 3 plots"),
                "fundingIds=" + afterSettle + " priceLine=\"" + settledPriceLine + "\" btn=\"" + settledBtn + "\" staleBtn=\"" + staleBtn + "\"");
        fundCity.setCashForTest(thirdPrice * 1.1);
        java.util.List<Integer> coveredStale = fundCity.landCovered(five);
        report("landCovered skips missing IDs and covers the next live plot",
                coveredStale.equals(java.util.List.of(five.get(2))),
                "coveredStale=" + coveredStale + " expected=[" + five.get(2) + "]");
        fundCity.setCashForTest(fundCity.landPriceLocal(restThree) * 2);
        int boughtRest = quietly(() -> fundCity.buyLandParcels(five), true);
        report("buyLandParcels skips missing IDs and buys the remaining 3 live plots",
                boughtRest == 3, "bought=" + boughtRest);

        // (h) Finding 3: single dry offer keeps the cents in both currencies
        Game oneDryCity = dollarCity("landcheck-lnd1a-onedry");
        oneDryCity.setCashForTest(50_000_000);
        double rateOne = oneDryCity.getForeignAccounts().getRate();
        // Pick a USD price under 10k whose exact cents differ from rounded integer dollars in both USD and local
        double oneUsd = 5.56494375;
        double oneLocal = oneUsd * rateOne;
        LandParcel pOneDry = new LandParcel(701, 0, 0, 0, 0, 0, 0, 0,
                new double[] { 0.1008, 0.1008, 0, 0, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], oneUsd, 1);
        LandParcel pOneWater = new LandParcel(702, 0, 1, 0, 0, 0, 0, 0,
                new double[] { 0.1008, 0, 0, 0.1008, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 1.5, 1);
        oneDryCity.getLandManager().getMarket().putOffers(java.util.List.of(pOneDry, pOneWater));
        Currency own = oneDryCity.getCurrency();
        double shownUsd = oneDryCity.getMoneyReform().shownUsd(oneUsd);
        String wantOneLocal = Formats.INSTANCE.paid(oneLocal, 1, own);
        String wantOneUsd = Formats.INSTANCE.usdPrice(shownUsd, own);
        String roundedLocal = Formats.INSTANCE.paid(Math.round(oneLocal * 1000) / 1000.0, 1, own);
        String roundedUsd = Formats.INSTANCE.usdPrice(Math.round(shownUsd * 1000) / 1000.0, own);
        assertTrue("fixture: single dry offer keeps cents that whole-dollar rounding drops in both moneys",
                !wantOneLocal.equals(roundedLocal) && !wantOneUsd.equals(roundedUsd));
        Object oneDryScreen = landScreen(oneDryCity);
        Object oneNextConv = screenNext(oneDryScreen, 5);
        String oneConvTotal = (String) component(oneNextConv, "total");
        String oneConvOther = (String) component(oneNextConv, "other");
        report("single dry offer (converting) shows the exact local unit price and listed USD price",
                wantOneLocal.equals(oneConvTotal) && (wantOneUsd + " listed").equals(oneConvOther),
                "total=\"" + oneConvTotal + "\" (want \"" + wantOneLocal + "\"), other=\"" + oneConvOther + "\" (want \"" + wantOneUsd + " listed\")");
        oneDryCity.setLandPaidFromVault(true);
        Object oneNextVault = screenNext(oneDryScreen, 5);
        String oneVaultTotal = (String) component(oneNextVault, "total");
        String oneVaultOther = (String) component(oneNextVault, "other");
        report("single dry offer (vault) shows the exact USD and local prices",
                wantOneUsd.equals(oneVaultTotal) && (wantOneLocal + " at today's rate").equals(oneVaultOther),
                "total=\"" + oneVaultTotal + "\" (want \"" + wantOneUsd + "\"), other=\"" + oneVaultOther + "\" (want \"" + wantOneLocal + " at today's rate\")");

        // (i) Finding 5: overdrawn treasury on an all-water shelf does not claim funding for zero plots
        Game overdrawnWater = dollarCity("landcheck-lnd1a-overdrawn-water");
        overdrawnWater.setCashForTest(-500);
        overdrawnWater.getLandManager().getMarket().putOffers(java.util.List.of(
                new LandParcel(801, 0, 0, 0, 0, 0, 0, 0,
                        new double[] { 0.1008, 0, 0, 0.1008, 0 }, new int[CityLand.KINDS], new double[CityLand.KINDS], 1.5, 1)));
        Object odScreen = landScreen(overdrawnWater);
        Object odNext = screenNext(odScreen, 5);
        report("overdrawn all-water shelf: empty ids have zero gap, need no funding, and next().funding is false",
                overdrawnWater.nextLandParcels(5).isEmpty()
                        && overdrawnWater.landCashGap(java.util.List.of()) == 0
                        && !overdrawnWater.landNeedsFunding(java.util.List.of())
                        && Boolean.FALSE.equals(component(odNext, "funding")),
                "gap=" + overdrawnWater.landCashGap(java.util.List.of())
                        + " needs=" + overdrawnWater.landNeedsFunding(java.util.List.of())
                        + " nextFunding=" + component(odNext, "funding"));

        // (j) Finding 6: offerInfo() separates sentences and explains ranking by price per dry km²
        java.lang.reflect.Method offerInfoM = waterScreen.getClass().getDeclaredMethod("offerInfo");
        offerInfoM.setAccessible(true);
        String info = (String) offerInfoM.invoke(waterScreen);
        report("offerInfo() separates sentences at \"waits. Pick\" and describes ranking by price per dry km\u00b2",
                info.contains("waits. Pick") && !info.contains("waits.Pick")
                        && info.contains("price per dry km\u00b2") && !info.contains("cheapest offers")
                        && info.contains("plots without dry ground"),
                info);
    }

    /* ==================== 33. QUICK PICKS ON THE MAIN MAP AND NO HOUSES (LND1-B) ==================== */

    static void quickPicksAndNoHouses() throws Exception {
        System.out.println("\n--- 33. Pick it for me (compact dry-only patches) and no house comparisons (LND1-B) ---");

        // (a) Coastal city: up to 3 compact connected dry-only patches, monotonically increasing dry area, exact price match with LandMap.Picks.
        Game g = coastalShelfCity("landcheck-lnd1b-coast");
        LandManager lm = g.getLandManager();
        CityLand land = g.getCityLand();
        LandMarket market = lm.getMarket();
        int level = market.getLevel();
        java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> picks = ham.citybuildersim.ui.LandQuickPicks.compute(lm);
        java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> again = ham.citybuildersim.ui.LandQuickPicks.compute(lm);
        report("coastal city yields 2-3 quick picks deterministically",
                picks.size() >= 2 && picks.size() <= 3 && picks.equals(again),
                "count=" + picks.size() + " deterministic=" + picks.equals(again));

        boolean monotonic = true, allDryBlocks = true, allConnected = true, exactPrices = true;
        double prevDry = 0;
        LandMarket.Quoter quoter = market.quoter();
        for (ham.citybuildersim.ui.LandQuickPicks.Pick qp : picks) {
            if (qp.dryKm2() <= prevDry) monotonic = false;
            prevDry = qp.dryKm2();
            // Every single block in a quick pick must contain dry ground (water-only blocks never suggested).
            for (long key : qp.blocks()) {
                long[] r = LandMap.blockRect(level, key);
                LandParcel bq = quoter.quote(r[0], r[1], r[2], r[3]);
                if (bq == null || bq.getDryKm2() <= 1e-9) allDryBlocks = false;
            }
            // Blocks must connect to the city through LandMap.Picks and match LandMap.card() price to the cent.
            LandMap.Picks simPicks = new LandMap.Picks();
            java.util.List<long[]> remaining = new java.util.ArrayList<>(qp.rects());
            while (!remaining.isEmpty()) {
                boolean prog = false;
                for (java.util.Iterator<long[]> it = remaining.iterator(); it.hasNext(); ) {
                    long[] r = it.next();
                    if (simPicks.addBox(g, r[0], r[1], r[2], r[3]) > 0) { it.remove(); prog = true; }
                }
                if (!prog) break;
            }
            java.util.List<Integer> ids = simPicks.live(g);
            if (!remaining.isEmpty() || ids.isEmpty()) {
                allConnected = false;
            } else {
                LandMap.Card card = LandMap.card(g, ids);
                // Finding 21: exact to the cent (1e-5 thousands = $0.01), never $1 slack.
                if (Math.abs(card.usd() - qp.usd()) > 1e-5 || Math.abs(card.dryKm2() - qp.dryKm2()) > 1e-6) {
                    exactPrices = false;
                }
            }
            simPicks.clear();
        }
        report("quick picks strictly increase in dry area and contain zero water-only blocks",
                monotonic && allDryBlocks, "monotonic=" + monotonic + " allDryBlocks=" + allDryBlocks);
        report("every quick pick connects to the city and matches LandMap.Picks price (to the cent) and dry area",
                allConnected && exactPrices, "connected=" + allConnected + " exactPrices=" + exactPrices);

        // (b) Standing-offer price preference (Finding 21: exact cheapest rate, no 15% slack).
        Game play = LongPlaytest.probeCity(GameFiles.scratch("landcheck-lnd1b-play"), null);
        quietly(() -> { LongPlaytest.probePlay(play, 142); return null; }, true);
        java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> playPicks = ham.citybuildersim.ui.LandQuickPicks.compute(play.getLandManager());
        LandParcel cheapestOffer = play.landShelf().stream().filter(p -> p.getDryKm2() > 0).findFirst().orElse(null);
        double cheapRateUsdPerKm2 = cheapestOffer == null ? Double.POSITIVE_INFINITY : cheapestOffer.getPriceUsd() / cheapestOffer.getDryKm2();
        double firstPickRate = playPicks.isEmpty() ? Double.POSITIVE_INFINITY : playPicks.get(0).usd() / playPicks.get(0).dryKm2();
        report("on a crowded month-144 city with cheap frozen offers, Pick it for me matches the exact cheapest dry offer rate (no 15% slack)",
                playPicks.size() == 3 && firstPickRate <= cheapRateUsdPerKm2 * (1.0 + 1e-6),
                String.format("count=%d pick0=%.4f US$/km2 vs cheapestOffer=%.4f US$/km2", playPicks.size(), firstPickRate, cheapRateUsdPerKm2));

        // (c) LandScreen tab label and no-house figures.
        Object screen = landScreen(g);
        java.lang.reflect.Field tabsF = screen.getClass().getDeclaredField("TABS");
        tabsF.setAccessible(true);
        String[] tabs = (String[]) tabsF.get(null);
        java.lang.reflect.Method panelFigs = screen.getClass().getDeclaredMethod("panelFigures");
        panelFigs.setAccessible(true);
        java.util.List<?> figs = (java.util.List<?>) panelFigs.invoke(screen);
        boolean anyHouse = figs.stream().anyMatch(f -> f.toString().toLowerCase(java.util.Locale.ROOT).contains("house"));
        report("LandScreen tab is \"Buy land\" and panelFigures() contains no house comparison",
                tabs.length == 2 && "Buy land".equals(tabs[0]) && "Zoning".equals(tabs[1]) && !anyHouse,
                java.util.Arrays.toString(tabs) + " anyHouse=" + anyHouse);

        // (d) Findings 1 & 21: multi-draft L-shape and offer+draft purchases debit the exact quoted price to the cent (Cash, Vault, Funded).
        {
            // d1: L-shaped 2-draft Cash debit on a crowded city (crowding falls after draft 1, so mid-batch draft repricing must NOT alter draft 2).
            Game lCash = LongPlaytest.probeCity(GameFiles.scratch("landcheck-lnd1b-lshape-cash"), null);
            quietly(() -> { LongPlaytest.probePlay(lCash, 142); return null; }, true);
            lCash.setCashForTest(500_000_000);
            java.util.List<Integer> lIds = pickLShapeDrafts(lCash);
            LandMap.Card lCard = lIds.size() >= 2 ? LandMap.card(lCash, lIds) : null;
            double cashBefore = lCash.getCash();
            int boughtL = lCard == null ? 0 : quietly(() -> lCash.buyLandParcels(lIds), true);
            double cashDebited = cashBefore - lCash.getCash();
            report("Finding 1/21: L-shaped multi-draft Cash buy charges exact quoted local price to the cent",
                    lCard != null && boughtL == lIds.size() && Math.abs(cashDebited - lCard.local()) <= 1e-5,
                    lCard == null ? "no L-shape fixture"
                            : String.format("ids=%s bought=%d quoted=%.6f debited=%.6f diff=%.6f", lIds, boughtL, lCard.local(), cashDebited, cashDebited - lCard.local()));

            // d2: Standing offer + adjacent draft Cash debit.
            Game odCash = LongPlaytest.probeCity(GameFiles.scratch("landcheck-lnd1b-offerdraft-cash"), null);
            quietly(() -> { LongPlaytest.probePlay(odCash, 142); return null; }, true);
            odCash.setCashForTest(500_000_000);
            java.util.List<Integer> odIds = pickOfferPlusDraft(odCash);
            LandMap.Card odCard = odIds.size() >= 2 ? LandMap.card(odCash, odIds) : null;
            double odBefore = odCash.getCash();
            int boughtOd = odCard == null ? 0 : quietly(() -> odCash.buyLandParcels(odIds), true);
            double odDebited = odBefore - odCash.getCash();
            report("Finding 1/21: standing offer + draft Cash buy charges exact quoted local price to the cent",
                    odCard != null && boughtOd == odIds.size() && Math.abs(odDebited - odCard.local()) <= 1e-5,
                    odCard == null ? "no offer+draft fixture"
                            : String.format("ids=%s bought=%d quoted=%.6f debited=%.6f diff=%.6f", odIds, boughtOd, odCard.local(), odDebited, odDebited - odCard.local()));

            // d3: L-shaped multi-draft Vault debit.
            Game lVault = LongPlaytest.probeCity(GameFiles.scratch("landcheck-lnd1b-lshape-vault"), null);
            quietly(() -> { LongPlaytest.probePlay(lVault, 142); return null; }, true);
            lVault.setCashForTest(500_000_000);
            lVault.setLandPaidFromVault(true);
            java.util.List<Integer> vIds = pickLShapeDrafts(lVault);
            LandMap.Card vCard = vIds.size() >= 2 ? LandMap.card(lVault, vIds) : null;
            if (vCard != null) {
                double needUsd = vCard.usd() + 10_000;
                double haveUsd = lVault.getForeignAccounts().getReservesUsd();
                if (haveUsd < needUsd) lVault.getForeignAccounts().buyReserves((needUsd - haveUsd) * lVault.getForeignAccounts().getRate());
            }
            double resBefore = lVault.getForeignAccounts().getReservesUsd();
            double vCashBefore = lVault.getCash();
            int boughtV = vCard == null ? 0 : quietly(() -> lVault.buyLandParcels(vIds), true);
            double resDebited = resBefore - lVault.getForeignAccounts().getReservesUsd();
            report("Finding 1/21: L-shaped multi-draft Vault buy charges exact quoted USD to the cent and moves no cash",
                    vCard != null && boughtV == vIds.size() && Math.abs(resDebited - vCard.usd()) <= 1e-5
                            && Math.abs(lVault.getCash() - vCashBefore) <= 1e-6,
                    vCard == null ? "no vault L-shape fixture"
                            : String.format("ids=%s bought=%d quotedUsd=%.6f debitedUsd=%.6f cashDiff=%.6f", vIds, boughtV, vCard.usd(), resDebited, lVault.getCash() - vCashBefore));

            // d4: Funded L-shaped multi-draft buy (short cash -> bond for exact gap -> buy all drafts -> exact borrowing and net spend vs displayed terms, REV-LND1-B r2 #5).
            Game lFund = LongPlaytest.probeCity(GameFiles.scratch("landcheck-lnd1b-lshape-fund"), null);
            quietly(() -> { LongPlaytest.probePlay(lFund, 142); return null; }, true);
            java.util.List<Integer> fIds = pickLShapeDrafts(lFund);
            LandMap.Card fCard = fIds.size() >= 2 ? LandMap.card(lFund, fIds) : null;
            boolean fundFixture = fCard != null;
            boolean fundOk = false;
            String fundMsg = "no funded L-shape fixture";
            if (fCard != null) {
                double startCash = fCard.local() * 0.4;
                lFund.setCashForTest(startCash);
                double gap = lFund.landCashGap(fIds);
                GapFunding.Quote q = GapFunding.paper(lFund, GapFunding.Way.BOND, gap, GapFunding.defaultTerm(GapFunding.Way.BOND), Auction.Cap.DEFAULT);
                fundFixture = q != null && q.covers() && q.paper() != null;
                double cashBeforeLoan = lFund.getCash();
                double debtBeforeLoan = totalDebtPrincipal(lFund);
                int[] fBought = { 0 };
                double[] afterLoanCash = { 0 };
                quietly(() -> {
                    GapFunding.issueThen(lFund, q, Auction.Cap.DEFAULT, () -> {
                        afterLoanCash[0] = lFund.getCash();
                        fBought[0] = lFund.buyLandParcels(fIds);
                    });
                    return null;
                }, true);
                double actualProceeds = afterLoanCash[0] - cashBeforeLoan;
                double expectedProceeds = q.paper().cashReceived();
                double expectedFace = q.paper().faceValue();
                double debtAdded = totalDebtPrincipal(lFund) - debtBeforeLoan;
                double spent = afterLoanCash[0] - lFund.getCash();
                double netSpend = cashBeforeLoan - lFund.getCash();
                double expectedNetSpend = fCard.local() - expectedProceeds;
                double expectedLeftCash = cashBeforeLoan + expectedProceeds - fCard.local();
                fundOk = fundFixture
                        && fBought[0] == fIds.size()
                        && Math.abs(q.paper().requested() - gap) <= 1e-5
                        && Math.abs(debtAdded - expectedFace) <= 1e-5
                        && Math.abs(actualProceeds - expectedProceeds) <= 1e-5
                        && Math.abs(spent - fCard.local()) <= 1e-5
                        && Math.abs(netSpend - expectedNetSpend) <= 1e-5
                        && Math.abs(lFund.getCash() - expectedLeftCash) <= 1e-5
                        && lFund.getCash() >= -1e-5;
                fundMsg = String.format("bought=%d/%d quoted=%.6f spent=%.6f debtAdded=%.6f expFace=%.6f proceeds=%.6f expProceeds=%.6f netSpend=%.6f expNet=%.6f leftCash=%.6f expLeft=%.6f",
                        fBought[0], fIds.size(), fCard.local(), spent, debtAdded, expectedFace, actualProceeds, expectedProceeds, netSpend, expectedNetSpend, lFund.getCash(), expectedLeftCash);
            }
            report("Finding 1/21 fixture: funded L-shaped multi-draft quote covers exact gap", fundFixture, fundMsg);
            report("Finding 1/21: funded L-shaped multi-draft buy matches displayed bond face, net proceeds, land debit and ending cash to the cent",
                    fundOk, fundMsg);
        }

        // (e) Finding 5: usable buildable dry land excludes steep slopes (LandManager.getLinkedBuildableDrySqFt & LandMarket.buildableSqFt).
        {
            LandParcel steepParcel = new LandParcel(9901, 0, 0, 0, 0, 0, 16, 16,
                    new double[] { 1.0, 1.0, 0, 0, 0 },
                    new double[] { 0.2, 0.1, 0.5, 0.2, 0.0 },
                    new int[CityLand.KINDS], new double[CityLand.KINDS], 10.0, 1);
            double buildableSqFt = LandMarket.buildableSqFt(steepParcel);
            double allDryRoomSqFt = LandmassView.roomSqFt(steepParcel);
            report("Finding 5 fixture: steep parcel has less buildable room than total dry room",
                    buildableSqFt < allDryRoomSqFt * 0.5 && Math.abs(buildableSqFt - LandManager.sqFt(0.3)) <= 1e-3,
                    String.format("buildable=%.1f vs allDry=%.1f", buildableSqFt, allDryRoomSqFt));
            boolean hasGetter = false;
            try {
                LandManager.class.getMethod("getLinkedBuildableDrySqFt");
                hasGetter = true;
            } catch (NoSuchMethodException ignored) { }
            report("Finding 5: LandManager exposes getLinkedBuildableDrySqFt() matching getUsedShare()'s denominator",
                    hasGetter, "hasGetter=" + hasGetter);
            java.nio.file.Path earthFile = EarthData.locate();
            if (earthFile != null && java.nio.file.Files.isRegularFile(earthFile)) {
                World.Key medellinKey = World.Key.earth(Founding.DEFAULT_WORLD_SEED, 6.25, -75.57, EarthData.EARTH_2);
                LandManager med = new LandManager(null, null, () -> medellinKey, () -> 0);
                med.updateMarket(0);
                World medW = World.of(medellinKey);
                CityLand medLand = med.getCityLand();
                long sx = medLand.siteX(), sy = medLand.siteY();
                long steepX = -1, steepY = -1;
                for (int r = 8; r <= 240 && steepX < 0; r += 8) {
                    for (int dy = -r; dy <= r && steepX < 0; dy += 8) {
                        for (int dx = -r; dx <= r && steepX < 0; dx += 8) {
                            if (Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;
                            long px = sx + dx, py = sy + dy;
                            if (!medLand.ownsPlot(px, py) && World.dry(medW.terrainAt(px, py)) && medW.reliefAt(px, py) >= World.STEEP) {
                                steepX = px; steepY = py;
                            }
                        }
                    }
                }
                if (steepX >= 0) med.buyRectForTest(steepX - 8, steepY - 8, steepX + 8, steepY + 8, 1);
                double medOwned = med.getLinkedOwnedSqFt();
                double medBuild = med.getLinkedBuildableDrySqFt();
                double medSlope = med.getSlopeSqFt();
                report("Finding 5 (Medellin): getLinkedBuildableDrySqFt() excludes steep slopes (" + LandManager.areaWords(medBuild) + " < " + LandManager.areaWords(medOwned) + ")",
                        medSlope > 0 && Math.abs((medOwned - medSlope) - medBuild) <= 1e-3,
                        String.format("owned=%.1f slope=%.1f buildable=%.1f", medOwned, medSlope, medBuild));
            }
        }

        // (f) Finding 6: quick picks never include wholly underwater squares inside offers or almost-entirely-wet individual blocks.
        {
            Game wet = coastalShelfCity("landcheck-lnd1b-wetoffer");
            CityLand wLand = wet.getCityLand();
            LandMarket wMarket = wet.getLandManager().getMarket();
            int wLevel = wMarket.getLevel();
            long wBlock = 1L << wLevel;
            LandMarket.Quoter wQuoter = wMarket.quoter();
            // Find an adjacent pair of frontier/near-frontier blocks: one dry + one wholly underwater.
            java.util.List<Long> frontier = findFrontierForTest(wLand, wLevel);
            long[] mixedRect = null;
            for (long fk : frontier) {
                long[] r1 = LandMap.blockRect(wLevel, fk);
                LandParcel p1 = wQuoter.quote(r1[0], r1[1], r1[2], r1[3]);
                if (p1 == null || p1.getDryKm2() <= 0) continue;
                long bx = LandMap.blockX(fk), by = LandMap.blockY(fk);
                for (long[] d : new long[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
                    long nx = bx + d[0], ny = by + d[1];
                    if (nx < 0 || ny < 0 || nx >= (World.SIDE >> wLevel) || ny >= (World.SIDE >> wLevel)) continue;
                    if (wLand.grid().cover(wLevel, nx, ny) == LandGrid.ALL) continue;
                    long[] r2 = LandMap.blockRect(wLevel, LandMap.blockKey(nx, ny));
                    LandParcel p2 = wQuoter.quote(r2[0], r2[1], r2[2], r2[3]);
                    if (p2 != null && p2.getDryKm2() <= 1e-9 && p2.getKm2() > 0) {
                        mixedRect = new long[] { Math.min(r1[0], r2[0]), Math.min(r1[1], r2[1]),
                                Math.max(r1[2], r2[2]), Math.max(r1[3], r2[3]) };
                        break;
                    }
                }
                if (mixedRect != null) break;
            }
            boolean noUnderwaterInOffer = false;
            String f6Msg = "no dry+water adjacent block pair found";
            if (mixedRect != null) {
                LandParcel mBase = wQuoter.quote(mixedRect[0], mixedRect[1], mixedRect[2], mixedRect[3]);
                LandParcel cheapWetOffer = new LandParcel(99901, 0, 0, wLevel,
                        mixedRect[0], mixedRect[1], mixedRect[2], mixedRect[3],
                        new double[] { mBase.getKm2(), mBase.getDryKm2(), mBase.getKm2(CityLand.FRESH), mBase.getKm2(CityLand.SEA), mBase.getKm2(CityLand.FOREST) },
                        mBase.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS], 0.001, 1);
                java.util.List<LandParcel> injected = new java.util.ArrayList<>(wMarket.getListing());
                injected.set(0, cheapWetOffer);
                wMarket.putOffers(injected);
                java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> wPicks = ham.citybuildersim.ui.LandQuickPicks.compute(wet.getLandManager());
                boolean anyUnderwater = false, anyPredominantlyWet = false;
                for (ham.citybuildersim.ui.LandQuickPicks.Pick qp : wPicks) {
                    for (long k : qp.blocks()) {
                        long[] br = LandMap.blockRect(wLevel, k);
                        LandParcel bp = wQuoter.quote(br[0], br[1], br[2], br[3]);
                        if (bp == null || bp.getDryKm2() <= 1e-9) anyUnderwater = true;
                        else if (bp.getDryKm2() < bp.getKm2() * 0.50 - 1e-9) anyPredominantlyWet = true;
                    }
                }
                noUnderwaterInOffer = !wPicks.isEmpty() && !anyUnderwater && !anyPredominantlyWet;
                f6Msg = "picks=" + wPicks.size() + " anyUnderwater=" + anyUnderwater + " anyPredominantlyWet=" + anyPredominantlyWet;
            }
            report("Finding 6: quick picks reject offers containing wholly underwater squares and predominantly wet (<50% dry) blocks",
                    noUnderwaterInOffer, f6Msg);
        }

        // (g) Finding 7 & 12: on Earth (Rotterdam fixture), quick picks reject unlinked islands (both owned & unowned), never fall back to islands, and take immutable OfferSnap.
        {
            byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
            if (fixture != null) {
                EarthData ed = EarthData.of(fixture);
                String eid = EarthTerrain.use(ed);
                World.Key rotterdamKey = World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, eid);
                LandmassCheck.City islandCity = new LandmassCheck.City("landcheck-lnd1b-island", rotterdamKey, 0);
                World earthW = World.of(rotterdamKey);
                Landmasses lms = islandCity.lm.getLandmasses();
                int homeLm = lms.home();
                java.util.Set<Integer> linked = new java.util.HashSet<>();
                for (int idLm : lms.linkedIds()) linked.add(idLm);
                CityLand eLand = islandCity.g.getCityLand();
                int eLevel = islandCity.lm.getMarket().getLevel();
                long eBlock = 1L << eLevel;
                // Rotterdam's Overflakkee island (landmass 648, LandmassCheck.java:613).
                long[] islandPlot = LandmassCheck.plotOf(earthW, 51.848, 3.998);
                long islandX = islandPlot[0], islandY = islandPlot[1];
                long foundX = -1, foundY = -1;
                for (long dy = -48; dy <= 48 && foundX < 0; dy += 2) {
                    for (long dx = -48; dx <= 48 && foundX < 0; dx += 2) {
                        long px = islandX + dx, py = islandY + dy;
                        if (World.dry(earthW.terrainAt(px, py))) {
                            int lmId = Landmasses.fieldLandmass(earthW, px, py);
                            if (lmId > 0 && !linked.contains(lmId)) { foundX = px; foundY = py; }
                        }
                    }
                }
                boolean noUnlinkedPicked = false;
                String f7Msg = "no unlinked island found near Rotterdam Overflakkee";
                if (foundX >= 0) {
                    long bx = Math.floorDiv(foundX, eBlock), by = Math.floorDiv(foundY, eBlock);
                    // Buy one block on the unlinked island so unlinked island blocks sit on the frontier, and inject an ultra-cheap offer on that island.
                    islandCity.lm.buyRectForTest(bx * eBlock, by * eBlock, (bx + 1) * eBlock, (by + 1) * eBlock, 1);
                    LandMarket eMarket = islandCity.lm.getMarket();
                    LandMarket.Quoter eQuoter = eMarket.quoter();
                    long[] islRect = LandMap.blockRect(eLevel, LandMap.blockKey(bx + 1, by));
                    LandParcel islBase = eQuoter.quote(islRect[0], islRect[1], islRect[2], islRect[3]);
                    if (islBase != null && islBase.getDryKm2() > 0) {
                        LandParcel ultraIsl = new LandParcel(99902, 0, 0, eLevel,
                                islRect[0], islRect[1], islRect[2], islRect[3],
                                new double[] { islBase.getKm2(), islBase.getDryKm2(), islBase.getKm2(CityLand.FRESH), islBase.getKm2(CityLand.SEA), islBase.getKm2(CityLand.FOREST) },
                                islBase.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS], 0.001, 1);
                        java.util.List<LandParcel> mod = new java.util.ArrayList<>(eMarket.getListing());
                        mod.set(0, ultraIsl);
                        eMarket.putOffers(mod);
                    }
                    java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> ePicks = ham.citybuildersim.ui.LandQuickPicks.compute(islandCity.lm);
                    boolean anyUnlinkedBlock = false;
                    for (ham.citybuildersim.ui.LandQuickPicks.Pick qp : ePicks) {
                        for (long k : qp.blocks()) {
                            long[] br = LandMap.blockRect(eLevel, k);
                            for (long y = br[1]; y < br[3] && !anyUnlinkedBlock; y++) {
                                for (long x = br[0]; x < br[2] && !anyUnlinkedBlock; x++) {
                                    if (eLand.ownsPlot(x, y) || !World.dry(earthW.terrainAt(x, y))) continue;
                                    int lmId = Landmasses.fieldLandmass(earthW, x, y);
                                    int eff = lmId == 0 ? homeLm : lmId;
                                    if (!linked.contains(eff)) anyUnlinkedBlock = true;
                                }
                            }
                        }
                    }
                    boolean noLiveParcelParam = !java.util.Arrays.stream(ham.citybuildersim.ui.LandQuickPicks.class.getMethods())
                            .anyMatch(m -> m.getName().equals("compute") && m.toGenericString().contains("LandParcel"));
                    // Also prove NO fallback to unlinked islands when linked set is empty (no linked dry land borders the city).
                    java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> noLinkedPicks = ham.citybuildersim.ui.LandQuickPicks.compute(
                            eLand, eMarket.quoter(), eLevel, islandCity.lm.getLinkedBuildableDrySqFt(), homeLm,
                            java.util.Set.of(), ham.citybuildersim.ui.LandQuickPicks.OfferSnap.snapshot(eMarket.getListing()));
                    noUnlinkedPicked = !ePicks.isEmpty() && !anyUnlinkedBlock && noLiveParcelParam && noLinkedPicks.isEmpty();
                    f7Msg = "picks=" + ePicks.size() + " anyUnlinkedBlock=" + anyUnlinkedBlock
                            + " noLiveParcelParam=" + noLiveParcelParam + " emptyWhenNoLinked=" + noLinkedPicks.isEmpty();
                }
                report("Finding 7/12: Earth quick picks reject unlinked islands via linkedIds() and take immutable OfferSnap (no live LandParcel)",
                        noUnlinkedPicked, f7Msg);
            }
        }

        // (h) Finding 8: duplicate winner across size tiers tries runner-up / extension so all 3 distinct sizes are returned.
        {
            Game dup = dollarCity("landcheck-lnd1b-runnerup");
            CityLand dLand = dup.getCityLand();
            LandMarket dm = dup.getLandManager().getMarket();
            int dLevel = dm.getLevel();
            long dBlock = 1L << dLevel;
            // Construct TWO disjoint 2x2 (4-block) dry frontier offers BOTH priced at $0.001k so tier 0 and tier 1 both face
            // two identical-area 4-block lots; Finding 8 (REV-LND1-B r2 #2) must still return three strictly distinct sizes!
            java.util.List<Long> dFront = findFrontierForTest(dLand, dLevel);
            long[] quadRect1 = null, quadRect2 = null;
            for (long fk : dFront) {
                long bx = LandMap.blockX(fk), by = LandMap.blockY(fk);
                long[] cand = { bx * dBlock, by * dBlock, (bx + 2) * dBlock, (by + 2) * dBlock };
                boolean allFree = true;
                for (long yy = by; yy < by + 2; yy++) for (long xx = bx; xx < bx + 2; xx++) {
                    if (dLand.grid().cover(dLevel, xx, yy) == LandGrid.ALL) allFree = false;
                }
                if (!allFree) continue;
                if (quadRect1 != null) {
                    boolean overlap = cand[0] < quadRect1[2] && cand[2] > quadRect1[0]
                            && cand[1] < quadRect1[3] && cand[3] > quadRect1[1];
                    if (overlap) continue;
                }
                LandParcel q = dm.quoter().quote(cand[0], cand[1], cand[2], cand[3]);
                if (q != null && q.getDryKm2() >= q.getKm2() * 0.9) {
                    if (quadRect1 == null) quadRect1 = cand;
                    else { quadRect2 = cand; break; }
                }
            }
            boolean threeDistinctSizes = false;
            String f8Msg = "fewer than 2 disjoint 2x2 dry frontier blocks found";
            if (quadRect1 != null && quadRect2 != null) {
                LandParcel qb1 = dm.quoter().quote(quadRect1[0], quadRect1[1], quadRect1[2], quadRect1[3]);
                LandParcel qb2 = dm.quoter().quote(quadRect2[0], quadRect2[1], quadRect2[2], quadRect2[3]);
                LandParcel ultra4A = new LandParcel(99903, 0, 0, dLevel,
                        quadRect1[0], quadRect1[1], quadRect1[2], quadRect1[3],
                        new double[] { qb1.getKm2(), qb1.getDryKm2(), qb1.getKm2(CityLand.FRESH), qb1.getKm2(CityLand.SEA), qb1.getKm2(CityLand.FOREST) },
                        qb1.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS], 0.001, 1);
                LandParcel ultra4B = new LandParcel(99904, 1, 0, dLevel,
                        quadRect2[0], quadRect2[1], quadRect2[2], quadRect2[3],
                        new double[] { qb2.getKm2(), qb2.getDryKm2(), qb2.getKm2(CityLand.FRESH), qb2.getKm2(CityLand.SEA), qb2.getKm2(CityLand.FOREST) },
                        qb2.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS], 0.001, 1);
                java.util.List<LandParcel> mod = new java.util.ArrayList<>(dm.getListing());
                mod.set(0, ultra4A);
                mod.set(1, ultra4B);
                dm.putOffers(mod);
                java.util.List<ham.citybuildersim.ui.LandQuickPicks.Pick> dp = ham.citybuildersim.ui.LandQuickPicks.compute(dup.getLandManager());
                boolean strictBlocks = dp.size() == 3
                        && dp.get(0).blockCount() < dp.get(1).blockCount()
                        && dp.get(1).blockCount() < dp.get(2).blockCount();
                boolean strictArea = dp.size() == 3
                        && dp.get(0).dryKm2() < dp.get(1).dryKm2() - 1e-6
                        && dp.get(1).dryKm2() < dp.get(2).dryKm2() - 1e-6;
                boolean distinctLabels = dp.size() == 3
                        && !LandManager.areaWords(dp.get(0).drySqFt()).equals(LandManager.areaWords(dp.get(1).drySqFt()))
                        && !LandManager.areaWords(dp.get(1).drySqFt()).equals(LandManager.areaWords(dp.get(2).drySqFt()))
                        && !LandManager.areaWords(dp.get(0).drySqFt()).equals(LandManager.areaWords(dp.get(2).drySqFt()));
                threeDistinctSizes = strictBlocks && strictArea && distinctLabels;
                f8Msg = "count=" + dp.size()
                        + " sizes=" + dp.stream().map(ham.citybuildersim.ui.LandQuickPicks.Pick::blockCount).toList()
                        + " labels=" + dp.stream().map(p -> LandManager.areaWords(p.drySqFt())).toList();
            }
            report("Finding 8: two cheap identical-area 4-block lots still produce 3 strictly distinct sizes (blocks, dry km2 and labels)",
                    threeDistinctSizes, f8Msg);
        }

        // (i) Finding 16: terrain words accurately name ice, dry+ice, and mixed fresh+sea.
        {
            java.lang.reflect.Method sizeWords = Class.forName("ham.citybuildersim.ui.LandScreen")
                    .getDeclaredMethod("pickSizeWords", LandMap.Card.class);
            sizeWords.setAccessible(true);
            LandMap.Card iceOnly = new LandMap.Card(java.util.List.of(1), 1.0, 0.0, 0.0, 0.0, 0.0,
                    new int[CityLand.KINDS], new double[CityLand.KINDS], 1.0, 1.0, false, 10.0, 9.0, false, 0.0, null, null);
            LandMap.Card dryIce = new LandMap.Card(java.util.List.of(1), 1.0, 0.6, 0.0, 0.0, LandManager.sqFt(0.6),
                    new int[CityLand.KINDS], new double[CityLand.KINDS], 1.0, 1.0, false, 10.0, 9.0, false, 0.0, null, null);
            LandMap.Card freshSea = new LandMap.Card(java.util.List.of(1), 1.0, 0.0, 0.4, 0.6, 0.0,
                    new int[CityLand.KINDS], new double[CityLand.KINDS], 1.0, 1.0, false, 10.0, 9.0, false, 0.0, null, null);
            String sIce = (String) sizeWords.invoke(null, iceOnly);
            String sDryIce = (String) sizeWords.invoke(null, dryIce);
            String sFreshSea = (String) sizeWords.invoke(null, freshSea);
            report("Finding 16: ice-only pick reads as ice (not water/sea)",
                    sIce.contains("ice") && !sIce.contains("water") && !sIce.contains("sea"), sIce);
            report("Finding 16: dry+ice pick names both dry and ice (not all dry)",
                    sDryIce.contains("dry") && sDryIce.contains("ice") && !sDryIce.contains("all dry"), sDryIce);
            report("Finding 16: mixed fresh+sea pick names both fresh water and sea (not all sea)",
                    sFreshSea.contains("fresh water") && sFreshSea.contains("sea") && !sFreshSea.contains("all sea"), sFreshSea);
        }
    }

    /** Picks 3 connected blocks forming an L-shape (2 separate draft rectangles) on the city's frontier. */
    private static java.util.List<Integer> pickLShapeDrafts(Game g) {
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = market.getLevel();
        java.util.List<Long> frontier = findFrontierForTest(land, level);
        long maxIdx = (World.SIDE >> level) - 1;
        for (long a : frontier) {
            long ax = LandMap.blockX(a), ay = LandMap.blockY(a);
            for (long[][] pair : new long[][][] {
                    { { 1, 0 }, { 0, 1 } }, { { -1, 0 }, { 0, 1 } }, { { 1, 0 }, { 0, -1 } }, { { -1, 0 }, { 0, -1 } } }) {
                long bx = ax + pair[0][0], by = ay + pair[0][1];
                long cx = ax + pair[1][0], cy = ay + pair[1][1];
                if (bx < 0 || by < 0 || bx > maxIdx || by > maxIdx || cx < 0 || cy < 0 || cx > maxIdx || cy > maxIdx) continue;
                if (land.grid().cover(level, bx, by) == LandGrid.ALL || land.grid().cover(level, cx, cy) == LandGrid.ALL) continue;
                LandMap.Picks p = new LandMap.Picks();
                p.toggleBlock(g, a);
                p.toggleBlock(g, LandMap.blockKey(bx, by));
                p.toggleBlock(g, LandMap.blockKey(cx, cy));
                java.util.List<Integer> ids = p.live(g);
                long negCount = ids.stream().filter(id -> id < 0).count();
                if (negCount >= 2) return ids;
                p.clear();
            }
        }
        return java.util.List.of();
    }

    /** Picks a standing offer plus one adjacent draft block (1 positive id + 1 negative draft id). */
    private static java.util.List<Integer> pickOfferPlusDraft(Game g) {
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = market.getLevel();
        long maxIdx = (World.SIDE >> level) - 1;
        for (LandParcel o : g.landShelf()) {
            if (o.getDryKm2() <= 0) continue;
            java.util.Set<Long> ob = ham.citybuildersim.ui.LandQuickPicks.parcelBlocks(land, o, level);
            for (long k : ob) {
                long bx = LandMap.blockX(k), by = LandMap.blockY(k);
                for (long[] d : new long[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
                    long nx = bx + d[0], ny = by + d[1];
                    if (nx < 0 || ny < 0 || nx > maxIdx || ny > maxIdx) continue;
                    long nk = LandMap.blockKey(nx, ny);
                    if (ob.contains(nk) || land.grid().cover(level, nx, ny) == LandGrid.ALL) continue;
                    LandMap.Picks p = new LandMap.Picks();
                    p.only(g, o.getId());
                    if (p.pickable(g, nk)) {
                        p.toggleBlock(g, nk);
                        java.util.List<Integer> ids = p.live(g);
                        if (ids.stream().anyMatch(id -> id > 0) && ids.stream().anyMatch(id -> id < 0)) return ids;
                    }
                    p.clear();
                }
            }
        }
        return java.util.List.of();
    }

    private static java.util.List<Long> findFrontierForTest(CityLand land, int level) {
        LandGrid grid = land.grid();
        long b = 1L << level, maxIdx = (World.SIDE >> level) - 1;
        long bx0 = Math.max(0, Math.floorDiv(grid.minX(), b) - 1), bx1 = Math.min(maxIdx, Math.floorDiv(grid.maxX() - 1, b) + 1);
        long by0 = Math.max(0, Math.floorDiv(grid.minY(), b) - 1), by1 = Math.min(maxIdx, Math.floorDiv(grid.maxY() - 1, b) + 1);
        java.util.List<Long> out = new java.util.ArrayList<>();
        for (long by = by0; by <= by1; by++) {
            for (long bx = bx0; bx <= bx1; bx++) {
                long k = LandMap.blockKey(bx, by);
                if (LandMap.pickable(land, level, k, java.util.Set.of(), java.util.List.of())) out.add(k);
            }
        }
        return out;
    }

    private static double totalDebtPrincipal(Game g) {
        double sum = 0;
        for (Debt d : g.getDebtManager().getDebt()) sum += d.getOustandingPrincipal();
        return sum;
    }

    static <T> T quietly(java.util.function.Supplier<T> work, boolean quiet) {
        java.io.PrintStream real = System.out;
        if (quiet) System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { return work.get(); } finally { System.setOut(real); }
    }

}
