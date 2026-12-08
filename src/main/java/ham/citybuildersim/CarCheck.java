package ham.citybuildersim;

/**
 * The cars: who buys one, what it costs them, and what it does to the road.
 *
 * WHY THIS HARNESS EXISTS. Transport steps 1 to 4 split the road's demand into
 * streams and gave the city three ways to serve it - highways, transit, rail -
 * and every one of them was a RELIEF on a baseline that never moved. A car is
 * the first thing in this game that makes the road worse, so for the first
 * time the promise "an existing city computes exactly what it computed
 * yesterday" is carried by a number that can be non-zero, and it needs holding
 * down in its own file.
 *
 * NINE CLAIMS.
 *
 *   1. A CITY WITH NO CARS IS THE CITY IT WAS, to the bit - the load, the
 *      ratio, the riders, and the pair of blends that serve a sector. Nothing
 *      below matters if this fails, because it is the promise that every save
 *      in existence still opens into the city it was saved from.
 *
 *   2. THE PENALTY IS THE STRAIGHT LINE IT SAYS IT IS, it lands only on the
 *      commuters who are still driving, and at saturation it is
 *      CAR_LOAD_AT_SATURATION and not some emergent number.
 *
 *   3. THE LOOP CLOSES. Jerus: "people drive until the road is full, then take
 *      the tram." A motorised city with a clear road puts nobody on transit; as
 *      the remembered commute worsens they come back, monotonically, and never
 *      past the ceiling any city's transit share has. Since 0.7.49 owners also
 *      choose the bus on cost, so the city is every commuter with a car of
 *      their own, driving at no fuel, at the default fare, and the jam's
 *      three quarters are walked down by that fare's curve.
 *
 *   4. A CAR IS PAID FOR. What the households' savings lose is exactly what the
 *      sellers and the world were paid, in the same month - the money identity
 *      this codebase exists to keep - and the imported half is declared to the
 *      audit, because Markets.draw() has no sector to book it against; since CI1
 *      the declared half is struck from what the households paid, so a month of
 *      cars all off a ship whose two roundings part (caused, at the end: the
 *      import price walked a bit at a time) declares what they paid. The
 *      fixture is a built town played two years whose households are then GIVEN
 *      the money (a car's price over their cushion, and no car): the month the car
 *      market runs (Motoring.month) is read at once, so no played rate or output
 *      decides whether a car is sold (FS7).
 *
 *   5. THE FLEET IS A STOCK. It wears out at CAR_LIFE_MONTHS whether or not
 *      anything can replace it, replacement is not throttled by the diffusion
 *      rate, and ownership saturates at one per household rather than
 *      plateauing on an accident of two constants.
 *
 *   6. IT SURVIVES A SAVE, both ways: a city reloads with the fleet, the
 *      ownership rate and the remembered commute it was saved with, and a save
 *      from before cars existed reloads owning none.
 *
 *   7. THE PLANTS' PAGE READS THE MONTH (B3, 0.7.47): what the car plants
 *      made of their nameplate, and what they ordered, bought and imported of
 *      their parts at the month's rate - the full-rate order is the note's. The
 *      fixture is the two works built, their month's rows SET at half the rate
 *      (made, ordered, bought and imported, both tones of the page), so the page
 *      is read against a month under the nameplate by construction (FS7).
 *
 *   8. THE BUYER WEIGHS THE FARE (0.7.49): a household without a car buys one
 *      only when its full monthly cost - the payment over its life at the
 *      household rate, and a month of fuel - beats a month's pass; where the
 *      fare deters nobody the ceiling on ownership is 1, and that town owns
 *      more cars ten years on. Since 0.7.78 (batch O2) the month of fuel is
 *      petrol on the research's wholesale ladder - since 0.7.83 at the
 *      forecourts' pump price on it - so at the default fare fewer owners
 *      take the bus on cost alone than 0.7.77's pump price sent there: cars
 *      gain on transit. The ten years are CAUSED (FS7): one rich carless cell
 *      buys for 120 months at each twin town's own ownership ceiling, the one
 *      its buyers weighed the fare to, so the fleets differ by the ceiling alone.
 *
 *   9. THE PLAYTEST'S PLAYER ORDERS NO MORE LINES THAN ITS RIDERS WOULD FILL
 *      (0.7.67): the jam town's street load and the month's output are SET from
 *      the model's own constants and sums (FS7), so a line pays its crew and the
 *      road's gap asks for more lines than one line's riders by construction.
 *
 * See claude/the-fifth-link.md, HouseholdBalance's cars section and
 * InfrastructureManager's.
 */
public class CarCheck {

    static int fails = 0;

    static void quietly(Runnable r) {
        java.io.PrintStream real = System.out;
        System.setOut(new java.io.PrintStream(new java.io.OutputStream() {
            @Override public void write(int b) { }
        }));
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

    /** Bitwise. Same family as RailCheck and TradeCostCheck, same reason. */
    static boolean same(double a, double b) {
        return Double.compare(a, b) == 0 || (Double.isNaN(a) && Double.isNaN(b));
    }

    static InfrastructureManager network() {
        InfrastructureManager n = new InfrastructureManager();
        n.setBuiltCapacity(10_000);
        n.setLoad(12_000);
        n.setBreakdown(new double[] { 8_600, 400, 3_000 });
        n.setModes(0, 0);
        return n;
    }

    /* =====================================================================
       THE VEHICLES MOVED WITH THE STEEL IN THEM (0.7.120, batch I3; Jerus's
       C, 2026-10-08: "car, van and train prices move with the steel in
       them"). Steel went to the world's price, fabricated steel and
       machinery fell by the steel in them (Q6b: -.665 and -.9 a tonne, at
       both ends), and each vehicle by its fabricated steel and machinery at
       those: a car -2.6875, a van -3.865, a wagon set -97.8. So what an
       assembly plant makes of a vehicle over the parts in it is what it
       was, to the cent - the vehicle at either end, its fabricated steel at
       its floor (the world will not sell a beam) and its machinery at the
       same end. The prices before, written down: the past is only
       checkable if somebody writes it down (TradeCostCheck's DELIVERED).
       ===================================================================== */

    /** The prices to 0.7.119, written down: cars in and out, vans and wagon sets in; fabricated steel out; machinery in and out. */
    static final double CARS_WAS_IN = 44 * PriceLevel.FACTOR, CARS_WAS_OUT = 36 * PriceLevel.FACTOR, VANS_WAS_IN = 72 * PriceLevel.FACTOR, ROLLING_WAS_IN = 2400 * PriceLevel.FACTOR,
            FABRICATED_WAS = 2.21 * PriceLevel.FACTOR, MACHINERY_WAS_IN = 14.3 * PriceLevel.FACTOR, MACHINERY_WAS_OUT = 9.0 * PriceLevel.FACTOR;

    /** What a plant makes of one vehicle over the parts in it (pure): the vehicle at `price`, its fabricated steel at `fab` and its machinery at `mach`, a vehicle's worth of each off its template. */
    static double marginOf(BuildingsTemplate t, Good vehicle, double price, double fab, double mach) {
        double n = t.makes(vehicle);
        return price - t.uses(Good.FABRICATED_STEEL) / n * fab - t.uses(Good.MACHINERY) / n * mach;
    }

    /** The section's assertions for one vehicle and its plants, at the ends the world quotes (CarCheck, VanCheck and RailCheck call it). */
    static boolean marginsHeld(BuildingManager bm, Good vehicle, double wasIn, double wasOut, java.util.List<String> lines) {
        boolean held = true;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.makes(vehicle) <= 0) continue;
            double now = marginOf(t, vehicle, vehicle.worldImportPrice(), Good.FABRICATED_STEEL.worldExportPrice(),
                    Good.MACHINERY.worldImportPrice());
            double was = marginOf(t, vehicle, wasIn, FABRICATED_WAS, MACHINERY_WAS_IN);
            held &= Math.abs(now - was) < 1e-5;
            lines.add(String.format("%s %.4f (was %.4f) landed", t.getName(), now, was));
            if (vehicle.exportable()) {
                double nowOut = marginOf(t, vehicle, vehicle.worldExportPrice(), Good.FABRICATED_STEEL.worldExportPrice(),
                        Good.MACHINERY.worldExportPrice());
                double wasOutM = marginOf(t, vehicle, wasOut, FABRICATED_WAS, MACHINERY_WAS_OUT);
                held &= Math.abs(nowOut - wasOutM) < 1e-5;
                lines.add(String.format("%.4f (was %.4f) shipped", nowOut, wasOutM));
            }
        }
        return held && !lines.isEmpty();
    }

    public static void main(String[] args) {

        /* ================================================================
           1. A CITY WITH NO CARS
           ================================================================ */

        System.out.println("--- a city with nobody driving is the city it was ---");

        InfrastructureManager plain = network();
        double loadBefore = plain.getEffectiveLoad();
        double ratioBefore = plain.getThroughputRatio();
        double cityBefore = plain.cityThroughput();
        double forBefore = plain.throughputFor(new double[] { 240, 0, 0 });

        report("the factor is one, and it is one exactly",
                same(plain.carRoadFactor(), 1), String.valueOf(plain.carRoadFactor()));
        report("...and so is the willingness to ride",
                same(plain.willingToRide(), 1), String.valueOf(plain.willingToRide()));

        plain.setCarOwnership(0);
        report("setting the ownership to zero changes nothing, to the bit",
                same(plain.getEffectiveLoad(), loadBefore)
                        && same(plain.getThroughputRatio(), ratioBefore)
                        && same(plain.cityThroughput(), cityBefore)
                        && same(plain.throughputFor(new double[] { 240, 0, 0 }), forBefore),
                String.format("%s vs %s", plain.getEffectiveLoad(), loadBefore));

        /*
         * AND THE MEMORY OF A CLEAR ROAD IS STILL CLEAR. noteCongestion() walks
         * an average toward what it is told; told 1 for ever it has to stay at
         * 1 and not at 1 - 1e-16, because getJam() divides the shortfall and
         * willingToRide() multiplies the load by the answer.
         */
        for (int i = 0; i < 50; i++) plain.noteCongestion(1);
        report("...and a road that was never jammed is remembered as clear",
                same(plain.getRememberedThroughput(), 1) && same(plain.getJam(), 0),
                String.format("%s, jam %s", plain.getRememberedThroughput(), plain.getJam()));

        /* ================================================================
           2. THE PENALTY
           ================================================================ */

        System.out.println("\n--- what a car costs the street ---");

        InfrastructureManager driven = network();
        driven.setCarOwnership(1);
        report("a fully motorised city asks CAR_LOAD_AT_SATURATION of the road",
                same(driven.carRoadFactor(), InfrastructureManager.CAR_LOAD_AT_SATURATION),
                String.format("%.2fx", driven.carRoadFactor()));

        driven.setCarOwnership(.5);
        report("...and half way there is half way up the line",
                same(driven.carRoadFactor(),
                        1 + .5 * (InfrastructureManager.CAR_LOAD_AT_SATURATION - 1)),
                String.format("%.3fx", driven.carRoadFactor()));

        driven.setCarOwnership(1);
        double jammed = driven.getEffectiveLoad();
        report("a city where everybody drives is a different city",
                jammed > loadBefore * 2 && jammed < loadBefore * 3,
                String.format("%,.0f trips against %,.0f, ratio %.3f -> %.3f",
                        jammed, loadBefore, ratioBefore, driven.getThroughputRatio()));

        /*
         * ONLY THE DRIVERS PAY IT. A city whose transit carries every commuter
         * it is allowed to carry should feel the multiplier on what is LEFT,
         * not on the whole stream - otherwise a city that motorises and builds
         * a metro is charged twice for one journey.
         */
        InfrastructureManager metro = network();
        metro.setModes(0, 20_000);
        metro.setFare(0);
        metro.setCarOwnership(1);
        /*
         * AND THE JAM IS REMEMBERED, which this comparison cannot be made
         * without and the first draft of it forgot. A motorised city on a road
         * it remembers as clear puts NOBODY on a tram - that is the model
         * working, it is the first half of Jerus's sentence, and it makes a
         * metro worth exactly nothing until the street stops moving. Asking
         * what transit saves has to be asked of a city that would use it.
         */
        for (int i = 0; i < 60; i++) metro.noteCongestion(InfrastructureManager.MIN_THROUGHPUT);
        double commuters = metro.getLoad(Traffic.COMMUTERS);
        double riders = metro.getTransitRiders();
        double expected = (commuters - riders) * metro.carRoadFactor()
                + metro.getLoad(Traffic.GOODS) + metro.getLoad(Traffic.BULK);
        report("the penalty lands on the commuters still driving and no others",
                Math.abs(metro.getEffectiveLoad() - expected) < 1e-9,
                String.format("%,.0f of %,.0f still driving", commuters - riders, commuters));

        InfrastructureManager noMetro = network();
        noMetro.setCarOwnership(1);
        for (int i = 0; i < 60; i++) noMetro.noteCongestion(InfrastructureManager.MIN_THROUGHPUT);
        InfrastructureManager walkingMetro = network();
        walkingMetro.setModes(0, 20_000);
        walkingMetro.setFare(0);
        for (int i = 0; i < 60; i++) walkingMetro.noteCongestion(InfrastructureManager.MIN_THROUGHPUT);
        double savedDriving = noMetro.getEffectiveLoad() - metro.getEffectiveLoad();
        double savedWalking = network().getEffectiveLoad() - walkingMetro.getEffectiveLoad();
        report("...so a rider taken off a jammed motorised street is worth more than one off a walking street",
                savedDriving > savedWalking * 1.5,
                String.format("saves %,.0f trips against %,.0f", savedDriving, savedWalking));

        /* ================================================================
           3. THE LOOP
           ================================================================ */

        System.out.println("\n--- people drive until the road is full, then take the tram ---");

        /*
         * EVERY COMMUTER WITH A CAR OF THEIR OWN AND AT THE DEFAULT FARE
         * (0.7.49). Owners choose the bus on cost now (InfrastructureManager,
         * WHO RIDES, BY WHAT THEY PAY), so "everybody owns a car" is every
         * commuter (setCommute(0, ...)), and free transit would draw them on
         * cost - so the fare is the default, at no fuel, and the jam is the
         * one reason left to ride. Its share is walked down by the default
         * fare's curve, ninety-five percent.
         */
        InfrastructureManager loop = network();
        loop.setModes(0, 20_000);
        loop.setCommute(0, 0);
        loop.setFare(TaxPolicy.DEFAULT_TRANSIT_FARE);
        loop.setCarOwnership(1);
        for (int i = 0; i < 60; i++) loop.noteCongestion(1);
        report("a city where everybody owns a car and the road is clear rides nothing",
                same(loop.getTransitRiders(), 0),
                String.format("%.6f riders", loop.getTransitRiders()));

        double last = -1;
        boolean monotone = true, bounded = true;
        for (int step = 0; step <= 10; step++) {
            double ratio = 1 - step * (1 - InfrastructureManager.MIN_THROUGHPUT) / 10.0;
            InfrastructureManager at = network();
            at.setModes(0, 20_000);
            at.setCommute(0, 0);
            at.setFare(TaxPolicy.DEFAULT_TRANSIT_FARE);
            at.setCarOwnership(1);
            for (int i = 0; i < 60; i++) at.noteCongestion(ratio);
            double now = at.getTransitRiders();
            if (now < last - 1e-9) monotone = false;
            if (now > at.getLoad(Traffic.COMMUTERS) * InfrastructureManager.TRANSIT_MAX_SHARE + 1e-9) bounded = false;
            last = now;
        }
        assertTrue("...and rides more of it the worse the commute gets, all the way down", monotone);
        assertTrue("...but never past the share any city's transit can carry", bounded);

        InfrastructureManager grid = network();
        grid.setModes(0, 20_000);
        grid.setCommute(0, 0);
        grid.setFare(TaxPolicy.DEFAULT_TRANSIT_FARE);
        grid.setCarOwnership(1);
        for (int i = 0; i < 60; i++) grid.noteCongestion(InfrastructureManager.MIN_THROUGHPUT);
        /*
         * A MEMORY ARRIVES ASYMPTOTICALLY, so this is near and not bitwise:
         * sixty months at JAM_MEMORY leaves about a hundredth of a millionth of
         * the way to go, and a harness that demanded the last ulp would be
         * asserting on the exponential rather than on the rule.
         */
        report("at a standstill, three quarters of the car owners are on the tram, at the default fare's 95%",
                Math.abs(grid.ownersRidingAt(TaxPolicy.DEFAULT_TRANSIT_FARE) - InfrastructureManager.CAR_OWNER_RIDES_AT_GRIDLOCK
                        * InfrastructureManager.ridershipAt(TaxPolicy.DEFAULT_TRANSIT_FARE)) < 1e-6,
                String.format("%.1f%% riding", grid.ownersRidingAt(TaxPolicy.DEFAULT_TRANSIT_FARE) * 100));

        /*
         * AND THE MEMORY IS WHAT STOPS IT OSCILLATING. One clear month inside a
         * jammed decade must not empty the trams; that is the difference
         * between a lag and a memory, and it is the reason JAM_MEMORY exists.
         */
        double before = grid.getTransitRiders();
        grid.noteCongestion(1);
        report("one good month does not empty the trams",
                grid.getTransitRiders() > before * .7,
                String.format("%,.0f riders after, %,.0f before", grid.getTransitRiders(), before));

        /* ================================================================
           4, 5, 6. IN A CITY
           ================================================================ */

        System.out.println("\n--- and now a city that buys them ---");

        GameFiles files = GameFiles.scratch("carcheck");
        Game game = new Game(files);
        double[] carOpening = new double[3];

        quietly(() -> {
            game.newGame();
            // HT1-H: cause the import-only shelf before any production month. No fabrication or car works stand or are on site;
            // native holds prevent private orders, while the town still trades. The manually built plants below use their own town.
            game.getBusinessInvestment().holdSector(Sectors.MANUFACTURING);
            game.getBusinessInvestment().holdSector(Sectors.AUTOMOTIVE);
            Sector fabrication = game.getSectors().manufacturing();
            carOpening[0] = fabrication.getCapacity(Good.FABRICATED_STEEL) + fabrication.getPipeline(Good.FABRICATED_STEEL);
            for (Sector maker : game.getSectors().all()) if (maker.isMaker(Good.CARS)) {
                carOpening[1] += maker.getCapacity(Good.CARS) + maker.getPipeline(Good.CARS);
                carOpening[2] += maker.getStock(Good.CARS);
            }
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            game.setCashForTest(Founding.WEALTHY_CASH);
            game.getLandManager().setOwnedSqFt(400_000_000L);
            BuildingManager b = game.getBuildingManager();
            game.buildStack(b.getTemplateByName("House"), 900, true);
            game.buildStack(b.getTemplateByName("Convenience Store"), 20, true);
            game.buildStack(b.getTemplateByName("Small Grocery Store"), 6, true);
            game.buildStack(b.getTemplateByName("Paved Road"), 60, true);
            game.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            game.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            game.buildStack(b.getTemplateByName("Construction Depot"), 4, true);
            for (int i = 0; i < 24; i++) game.toggleNextMonth();
        });
        report("the import-only opening: no fabrication or car capacity, pipeline or cars on the makers' shelves",
                carOpening[0] == 0 && carOpening[1] == 0 && carOpening[2] == 0,
                String.format("fabrication %.0f, cars %.0f (capacity plus pipeline); %.0f cars on shelves",
                        carOpening[0], carOpening[1], carOpening[2]));

        HouseholdBalance homes = game.getHouseholdBalance();
        InfrastructureManager roads = game.getInfrastructureManager();

        /*
         * FS7: this section PLAYED a town 24 months and found it had motorised (cars > 0, the road told) and that its next month sold a car at
         * about the market's price - which holds or not by the policy rate the played town's households borrow at (HS2's path: a car $19.08 a
         * month against $11.48 and no car sold in the month). The town is still built and still played the 24 months (its households, its
         * roads and its saves are the later sections'), but the buying is CAUSED now: every household that can buy is given a car's price
         * over its cushion in the bank and no car, and the car market's month (Motoring.month, the body of the game's month that sells
         * the cars) is read at once, so what is sold, to whom and at what price is the model's, from savings nobody's rate decided.
         */
        GoodsMarket carMarket = game.getMarkets().get(Good.CARS);
        /*
         * FS7, on HS2's households (merged at 0.9.168): this town's cells that hold 1 / CAR_ADOPTION households or more - the size at which a
         * cell wants a whole car, the most it buys - are its retired and its unemployed (106, 65, 57 and 351 households), discharged (lockout)
         * and going short, and its working cells are under that size: none wanted a car (0 of 53 able cells). So the money is given whole:
         * every cell's debt cleared, its lockout lifted and a car's price over its cushion put in the bank, and one month played on it, so that
         * the month's plan is made with the money (none short, none discharged again); the buying below is then read as it was.
         */
        quietly(() -> {
            for (Household c : homes.cells()) {
                if (c.isEmpty()) continue;
                c.debt = 0;
                c.shutOut = 0;
                c.savings = HouseholdBalance.cushion(c) + 2 * carMarket.getLocalPrice();
            }
            game.toggleNextMonth();
        });
        double carAsking = carMarket.getLocalPrice();
        int able = 0;
        for (Household c : homes.cells()) {
            if (c.isEmpty()) continue;
            c.savings = HouseholdBalance.cushion(c) + 2 * carAsking;
            c.cars = 0;
            if (c.shutOut < 1 && !c.isGoingShort()) able++;
        }
        // ...what the households want at the ceiling the last month's buyers weighed (a cell buys whole cars, so the sum can be none in a thin town).
        double carsWantedNow = homes.carsWanted(carAsking, game.getMotoring().getOwnershipCeiling());
        // ...the prices the month's draw is struck at: the shelf's share at the local price, the rest at the import price (Markets.draw).
        double shelfPrice = carMarket.getLocalPrice(), importPrice = carMarket.importPrice();
        double savingsBefore = homes.totalSavings();
        double[] carsSold = new double[1];
        double[] paid = new double[1];
        double[] imported = new double[1];
        double[] credit = new double[1];
        double[] usedCredit = new double[1];
        quietly(() -> {
            game.getMotoring().month(game);
            carsSold[0] = game.getHouseholdCarsBought();
            paid[0] = game.getHouseholdCarSpend();
            imported[0] = game.getHouseholdCarImports();
            credit[0] = game.getMotoring().getHouseholdCarCredit();
            usedCredit[0] = game.getMotoring().getUsedCarCredit();
        });

        report("a city with money in the bank motorises",
                able > 0 && carsWantedNow >= 1 && homes.totalCars() > 0 && roads.getCarOwnership() > 0,
                String.format("%,.0f cars, %.1f%% of households, %d cells able to buy, %,.0f wanted",
                        homes.totalCars(), roads.getCarOwnership() * 100, able, carsWantedNow));
        report("...and the road is told about them",
                roads.carRoadFactor() > 1,
                String.format("%.3fx on the commuters", roads.carRoadFactor()));

        /* ---- the money ---- */

        /*
         * What has to hold is the narrower thing the savings' other movements
         * (wages land, the shops are paid, the exchange takes a bid) would
         * hide in a played month: what takeCars() says it charged is what the
         * cells were actually charged - cash for what they had, a loan for the
         * rest, and every household here had the cash - and the import half
         * is declared.
         */
        report("a month of car sales is a month of real money",
                paid[0] > 0 && carsSold[0] > 0 && imported[0] >= 0 && imported[0] <= paid[0],
                String.format("%,.0f cars for $%,.0fk, $%,.0fk of it imported",
                        carsSold[0], paid[0], imported[0]));
        // FS7: the .35 of the market's price this was read within is the model's own band: a car is drawn at the local price for the share
        // the makers' shelves hold and at the import price for the rest (Markets.draw), so what a car cost is between the two, to the bit.
        double perCar = paid[0] / carsSold[0];
        double lowPrice = Math.min(shelfPrice, importPrice), highPrice = Math.max(shelfPrice, importPrice);
        report("...and every car sold was paid for at the same price",
                perCar >= lowPrice * (1 - 1e-12) && perCar <= highPrice * (1 + 1e-12),
                String.format("$%,.1fk a car against a market at $%,.1fk and an import at $%,.1fk", perCar, shelfPrice, importPrice));
        report("...and the savings really left",
                Math.abs((savingsBefore - homes.totalSavings()) - (paid[0] - credit[0] - usedCredit[0])) <= 1e-9 * paid[0],
                String.format("$%,.3fk left the savings of $%,.3fk charged", savingsBefore - homes.totalSavings(),
                        paid[0] - credit[0] - usedCredit[0]));

        /* ---- whole cars, which is what makes a reform safe ---- */
        boolean whole = true;
        double onTheRoad = 0;
        for (Household c : homes.cells()) {
            onTheRoad += c.totalCars();
            if (c.cars() < 0 || c.cars() > 1) whole = false;
        }
        assertTrue("no household owns less than none of a car, or more than one", whole);
        report("...and the fleet is the cells' own count",
                Math.abs(onTheRoad - homes.totalCars()) < 1e-9,
                String.format("%,.1f cars", onTheRoad));

        /* ---- the fleet is a stock ---- */

        System.out.println("\n--- and a fleet is a stock, not a flow ---");

        HouseholdBalance bench = new HouseholdBalance();
        Household cell = bench.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        cell.households = 1000;
        cell.savings = 10_000;
        cell.disposable = 10;
        cell.cars = 1;
        double scrapped = bench.wearOutCars();
        report("a fleet wears out at one part in CAR_LIFE_MONTHS a month",
                Math.abs(scrapped - 1000 / HouseholdBalance.CAR_LIFE_MONTHS) < 1e-9,
                String.format("%.2f of 1,000 cars scrapped", scrapped));

        double wantedNow = bench.carsWanted(1, 1);
        report("...and a household whose car died replaces it at once, not at the diffusion rate",
                wantedNow >= Math.floor(scrapped),
                String.format("%.0f wanted against %.2f scrapped", wantedNow, scrapped));

        /*
         * SATURATION IS ONE PER HOUSEHOLD AND IS REACHED. Put the diffusion
         * rate on replacement as well and a fleet settles at about 78% for
         * ever, which is an arithmetic accident of two constants and not a
         * fact about anywhere. Run a rich cell out for a century and it has to
         * finish full.
         */
        HouseholdBalance rich = new HouseholdBalance();
        Household plenty = rich.cell(FamilyStructure.COUPLE, PayTier.ELITE);
        plenty.households = 1000;
        plenty.savings = 1_000_000;
        plenty.disposable = 10;
        for (int i = 0; i < 1200; i++) {
            rich.wearOutCars();
            rich.takeCars(rich.carsWanted(1, 1), 1, 1);
            plenty.savings = 1_000_000;   // a household that never runs out of money
        }
        /* =================================================================
           WHY THE BAR IS 95% AND NOT 100%, and why it is not the plateau this
           assertion exists to rule out.

           A cell buys WHOLE cars (see HouseholdBalance.wantOf, and the reform
           it is there to survive), so the fractional tail of a month's
           replacement is dropped rather than carried. At full ownership a
           thousand households scrap 5.56 cars a month and want floor(5.56 +
           0.02 x room) of them, and the two meet where room is about a car -
           which is a couple of percent of a cell and is the grain of the model,
           not a mechanism.

           THE PLATEAU THIS RULES OUT IS 78%, and it is a different animal
           entirely: put the diffusion rate on replacement as well as on new
           owners and a fleet settles at 0.02g = (1-g)/180 for ever, which is an
           arithmetic accident of two constants that a player would read as a
           design statement about how many people want a car. The distance
           between 97% and 78% is the whole of what this line is watching.
           ================================================================= */
        report("a city that can afford cars ends up with one per household, bar the grain of a whole car",
                rich.carsPerHousehold() > .95,
                String.format("%.1f%% after a century - the throttled-replacement plateau is 78%%",
                        rich.carsPerHousehold() * 100));

        /*
         * NO CASH AND NO CREDIT, which is what "cannot afford" has to mean
         * since 2026-09-17: a household finances four fifths of a car now (see
         * HouseholdBalance.CAR_DEPOSIT), so savings of zero alone no longer
         * settles it. Disposable of zero closes both doors at once - no
         * deposit, and creditRoom() of nothing.
         */
        HouseholdBalance broke = new HouseholdBalance();
        Household poor = broke.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        poor.households = 1000;
        poor.savings = 0;
        poor.disposable = 0;
        poor.cars = 1;
        for (int i = 0; i < 1200; i++) {
            broke.wearOutCars();
            broke.takeCars(broke.carsWanted(1, 1), 1, 1);
        }
        report("...and a city that cannot loses its fleet over the life of a car",
                broke.carsPerHousehold() < .01,
                String.format("%.2f%% left", broke.carsPerHousehold() * 100));

        /* ================================================================
           THE DEPOSIT AND THE LOAN (2026-09-17)
           ================================================================ */

        System.out.println("\n--- and they borrow for it ---");

        double priceOne = 100;

        /*
         * A CELL THAT CANNOT QUITE PAY CASH. It is short by half the bill, so
         * half of what it buys is borrowed - which is the case the whole change
         * exists for. Under the rule this replaced it would have bought half as
         * many cars and owed nothing.
         */
        HouseholdBalance lender = new HouseholdBalance();
        Household buyer = lender.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        buyer.households = 1000;
        buyer.disposable = 10;
        buyer.savings = 1 + HouseholdBalance.SHARE_CUSHION_MONTHS * 10;   // $1 spare each
        lender.wearOutCars();

        double wanted = lender.carsWanted(priceOne, 1);
        double billPer = wanted * priceOne / buyer.households();
        report("a household short of the cash still buys, on credit",
                wanted > 0 && billPer > 1,
                String.format("%,.0f cars - $%,.2f each against $1.00 of spare cash",
                        wanted, billPer));

        double cashWas = buyer.savings();
        double debtBefore = buyer.debt();
        double paidOut = lender.takeCars(wanted, priceOne, 1);
        double cashPaid = (cashWas - buyer.savings()) * buyer.households();
        double owed = (buyer.debt() - debtBefore) * buyer.households();
        // What the household owes now is what was lent PLUS the bank's fee on
        // it, added to the debt (0.7.7); the principal is the rest.
        double borrowed = owed - lender.getCarLoanFees();

        report("...and the seller is paid in full",
                Math.abs(paidOut - wanted * priceOne) < 1e-6,
                String.format("$%,.0f for %,.0f cars", paidOut, wanted));
        report("...of which the household paid every penny it had spare",
                Math.abs(cashPaid - 1 * buyer.households()) < 1e-6,
                String.format("$%,.0f of $%,.0f", cashPaid, paidOut));
        report("...and a lender found the difference, and said so",
                borrowed > 0 && Math.abs(lender.getCarsFinanced() - borrowed) < 1e-6,
                String.format("$%,.0f, reported as $%,.0f", borrowed, lender.getCarsFinanced()));
        report("...and the financed car creates actual cardholders in the cell",
                debtBefore == 0 && buyer.revolving() > 0 && buyer.revolving() <= buyer.cardAccess(buyer.disposable()),
                String.format("%.3f%% carrying the card balance", 100 * buyer.revolving()));
        report("...and the two halves are the whole price",
                Math.abs(cashPaid + borrowed - paidOut) < 1e-6, "");
        report("...and the bank's fee on the loan is added to what they owe, a share of it",
                Math.abs(lender.getCarLoanFees() - Bank.LOAN_FEE * lender.getCarsFinanced()) < 1e-9
                        && lender.getCarLoanFees() > 0,
                String.format("$%,.2f on $%,.0f", lender.getCarLoanFees(), lender.getCarsFinanced()));

        /*
         * AND A HOUSEHOLD THAT CAN PAY CASH OWES NOTHING, which is what makes
         * this change incapable of refusing anybody the old rule would have
         * served. The first draft of it could: a fixed fifth down and the rest
         * borrowed moved the binding constraint from savings, which this
         * model's households have in abundance, to a credit line sized off
         * income, which they do not - and ownership at month 266 fell from 42%
         * to 11%. The ensemble caught it.
         */
        HouseholdBalance rich2 = new HouseholdBalance();
        Household flush = rich2.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        flush.households = 1000;
        flush.disposable = 10;
        flush.savings = 100_000;
        rich2.wearOutCars();
        double bought2 = rich2.carsWanted(priceOne, 1);
        rich2.takeCars(bought2, priceOne, 1);
        report("a household that can pay cash borrows nothing",
                bought2 > 0 && same(flush.debt(), 0) && same(rich2.getCarsFinanced(), 0),
                String.format("%,.0f cars, $%,.2f of debt", bought2, flush.debt()));

        /*
         * NO CASH AND NO CREDIT IS STILL NO CAR. The deposit test is what stops
         * a family borrowing one into existence with nothing down.
         */
        HouseholdBalance maxedOut = new HouseholdBalance();
        Household stretched = maxedOut.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        stretched.households = 1000;
        stretched.disposable = 10;
        stretched.savings = HouseholdBalance.SHARE_CUSHION_MONTHS * 10;   // nothing spare
        stretched.debt = HouseholdBalance.CREDIT_LIMIT_MONTHS * 10;       // at the ceiling
        report("a household with nothing down and no room left buys nothing",
                same(maxedOut.carsWanted(priceOne, 1), 0),
                String.format("room $%,.2f", stretched.creditRoom(stretched.disposable())));

        /*
         * AND OWING SOMETHING IS NOT OWING EVERYTHING. The old rule refused any
         * household with a dollar of debt - copied from the share offer, where
         * it belongs - and that is the line this batch exists to remove.
         */
        HouseholdBalance owing = new HouseholdBalance();
        Household indebted = owing.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        indebted.households = 1000;
        indebted.disposable = 10;
        indebted.savings = 1_000;
        indebted.debt = 1;
        report("...but a household that owes a little still buys one",
                owing.carsWanted(priceOne, 1) > 0,
                String.format("%,.0f cars while owing $1 each",
                        owing.carsWanted(priceOne, 1)));

        /* =================================================================
           AND A FAMILY IN TROUBLE SELLS IT (2026-09-17)

           Jerus: "if they are doing bad they cut back expenses, sell their
           cars or go for cheaper groceries and so on."

           The waterfall in Household.settle() ran savings, then the paper
           abroad, then the shares, then the credit line, then going without -
           and a CAR was in none of it. This is the missing step, and the
           second-hand market that has to exist for it to mean anything.
           ================================================================= */
        System.out.println("\n--- and a family in trouble sells the car ---");

        double sticker = 100;
        double floorPrice = sticker * HouseholdBalance.USED_CAR_FLOOR;
        double ceilPrice = sticker * HouseholdBalance.USED_CAR_CEILING;

        /*
         * A CITY OF TWO CELLS. One has a car and cannot feed itself: its wage
         * after the fixed bills is half what the food costs, and it has nothing
         * saved and nothing left to borrow. The other has money and no car.
         * That is the whole market.
         */
        HouseholdBalance town = new HouseholdBalance();
        Household skint = town.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        skint.households = 1000;
        skint.disposable = 4;
        skint.afterFixed = 1;
        skint.subsistence = 3;                       // short by $2 a month
        skint.savings = 0;
        skint.debt = HouseholdBalance.CREDIT_LIMIT_MONTHS * 4;   // no room left
        skint.cars = 1;

        Household comfortable = town.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        comfortable.households = 1000;
        comfortable.disposable = 10;
        comfortable.afterFixed = 8;
        comfortable.subsistence = 3;
        comfortable.savings = 10_000;
        town.wearOutCars();

        double offered = town.carsOffered(floorPrice);
        report("a household that cannot feed itself puts the car up",
                offered > 0,
                String.format("%,.0f cars offered", offered));

        double fleetBefore = town.totalCars();
        double skintCashWas = skint.savings();
        double buyerCashWas = comfortable.savings();
        double traded = town.clearUsedCars(sticker, 1);
        double price = town.getUsedCarPrice();

        report("...and somebody buys it",
                traded > 0, String.format("%,.0f cars changed hands at $%,.2f", traded, price));
        report("...for less than a new one, and more than scrap",
                price > floorPrice && price < ceilPrice,
                String.format("$%,.2f, between $%,.2f and $%,.2f", price, floorPrice, ceilPrice));

        /*
         * THE FLEET DOES NOT SHRINK, WHICH IS THE WHOLE ARGUMENT FOR A DOMESTIC
         * MARKET OVER SELLING THEM ABROAD. A used car is not consumed by being
         * sold; it moves from a family that cannot keep it to one that could
         * never have afforded a new one.
         */
        report("the fleet did not shrink - it changed hands",
                same(town.totalCars(), fleetBefore),
                String.format("%,.2f cars before, %,.2f after", fleetBefore, town.totalCars()));
        report("...off the family that could not keep it",
                skint.cars() < 1 - 1e-12,
                String.format("%.4f cars each, from 1.0000", skint.cars()));
        report("...and onto the one that could",
                comfortable.cars() > 0,
                String.format("%.4f cars each, from 0", comfortable.cars()));

        /*
         * AND THE MONEY IS A TRANSFER. What the buyers paid is what the sellers
         * got, to the penny, which is what lets the audit see nothing: both
         * pools are household savings. The only cash crossing a boundary is
         * what a buyer borrowed, and Motoring.month() tells the bank about that.
         */
        double sellerGot = (skint.savings() - skintCashWas) * skint.households();
        double buyerPaid = (buyerCashWas - comfortable.savings()) * comfortable.households();
        double lent = town.getUsedCarsFinanced();
        report("the seller was paid what the car went for",
                Math.abs(sellerGot - traded * price) < 1e-6,
                String.format("$%,.2f for %,.0f cars at $%,.2f", sellerGot, traded, price));
        report("...and every dollar of it came out of a buyer or a lender",
                Math.abs(buyerPaid + lent - sellerGot) < 1e-6,
                String.format("$%,.2f paid + $%,.2f lent = $%,.2f", buyerPaid, lent, sellerGot));

        /*
         * A HOUSEHOLD THAT CAN RIDE IT OUT KEEPS THE CAR, which is the other
         * half of the rule and the reason it is not simply "the poor sell".
         * Same wage, same food bill, same car - and six months of savings.
         */
        HouseholdBalance patient = new HouseholdBalance();
        Household squeezed = patient.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        squeezed.households = 1000;
        squeezed.disposable = 4;
        squeezed.afterFixed = 1;
        squeezed.subsistence = 3;
        squeezed.debt = HouseholdBalance.CREDIT_LIMIT_MONTHS * 4;
        squeezed.cars = 1;
        squeezed.savings = HouseholdBalance.CAR_SALE_HORIZON_MONTHS * 2 + 1;   // one more than the gap needs
        patient.wearOutCars();
        report("a household that can ride the gap out keeps it",
                same(patient.carsOffered(floorPrice), 0),
                String.format("$%,.2f saved against a $2.00 gap for %.0f months",
                        squeezed.savings(), HouseholdBalance.CAR_SALE_HORIZON_MONTHS));

        /*
         * AND THE PART NOBODY HAD TO WRITE: A CITY CANNOT SELL ITS WAY OUT OF A
         * CRASH. The price is struck the way GoodsMarket strikes one, so when
         * everybody is selling and nobody is buying the position is zero and the
         * price is the floor. Personal bad luck is insurable; a downturn is not.
         */
        HouseholdBalance crash = new HouseholdBalance();
        Household ruined = crash.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        ruined.households = 10_000;
        ruined.disposable = 4;
        ruined.afterFixed = 1;
        ruined.subsistence = 3;
        ruined.savings = 0;
        ruined.debt = HouseholdBalance.CREDIT_LIMIT_MONTHS * 4;
        ruined.cars = 1;
        crash.wearOutCars();
        // ...measured after the wear, which takes its 1/180 whatever the market
        // does: what this asserts is that the MARKET moved nothing.
        double stuck = ruined.cars();
        double dumped = crash.clearUsedCars(sticker, 1);
        report("a city where everybody is selling gets the floor and nothing else",
                same(crash.getUsedCarPrice(), floorPrice) && same(dumped, 0)
                        && crash.getUsedCarsOffered() > 0,
                String.format("%,.0f offered, %,.0f sold, at $%,.2f - the floor is $%,.2f",
                        crash.getUsedCarsOffered(), dumped, crash.getUsedCarPrice(), floorPrice));
        report("...so the cars stay where they were, and so does the hunger",
                same(ruined.cars(), stuck),
                String.format("%.4f cars each, exactly what they had", ruined.cars()));

        /* ---- transit deters the purchase ---- */

        InfrastructureManager served = network();
        served.setModes(0, 1_000_000);
        report("a city whose transit could carry everybody halves what it will own",
                same(served.getTransitCover(), 1)
                        && same(1 - HouseholdBalance.TRANSIT_DETERRENT * served.getTransitCover(), .5),
                String.format("cover %.0f%%, ceiling %.2f cars per household",
                        served.getTransitCover() * 100,
                        1 - HouseholdBalance.TRANSIT_DETERRENT * served.getTransitCover()));
        report("...and a city with no transit deters nobody, exactly",
                same(network().getTransitCover(), 0), "");

        /*
         * AND THE CEILING WORKS BACKWARDS, which is the whole reason it is a
         * ceiling rather than a brake on the adoption rate. A city that
         * motorises and then builds its metro does not lose its cars; it stops
         * replacing them, and the fleet walks down to what the new ceiling
         * allows over the life of a car.
         */
        HouseholdBalance late = new HouseholdBalance();
        Household them = late.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        them.households = 1000;
        them.savings = 1_000_000;
        them.disposable = 10;
        them.cars = 1;
        for (int i = 0; i < 400; i++) {
            late.wearOutCars();
            late.takeCars(late.carsWanted(1, .5), 1, .5);
            them.savings = 1_000_000;
        }
        report("a metro built after the cars unmotorises the city to its ceiling",
                late.carsPerHousehold() < .52 && late.carsPerHousehold() > .45,
                String.format("%.0f%% left of a fully motorised city, against a ceiling of 50%%",
                        late.carsPerHousehold() * 100));

        /* ---- the save ---- */

        System.out.println("\n--- and it all survives a save ---");

        double fleet = homes.totalCars();
        double owned = roads.getCarOwnership();
        double remembered = roads.getRememberedThroughput();
        quietly(() -> game.saveGame(10));
        Game back = new Game(files);
        quietly(() -> { back.run(); back.loadGame(10); });

        report("a reloaded city has the same fleet",
                Math.abs(back.getHouseholdBalance().totalCars() - fleet) < 1e-9,
                String.format("%,.1f against %,.1f", back.getHouseholdBalance().totalCars(), fleet));
        report("...the same ownership rate on the road",
                same(back.getInfrastructureManager().getCarOwnership(), owned),
                String.format("%s against %s", back.getInfrastructureManager().getCarOwnership(), owned));
        report("...and the same memory of the commute",
                same(back.getInfrastructureManager().getRememberedThroughput(), remembered),
                String.format("%s against %s",
                        back.getInfrastructureManager().getRememberedThroughput(), remembered));

        /*
         * AND THE OTHER DIRECTION, which is the one every save in existence is
         * about to take: a cell array one slot short - the shape written by
         * every build before this one - restores a city that owns no cars,
         * rather than reading the next cell's savings as a car park.
         */
        HouseholdBalance older = new HouseholdBalance();
        String[] keys = older.cellKeys();
        double[] old = new double[keys.length * HouseholdBalance.CELL_SLOTS_BEFORE_CARS + 3];
        for (int i = 0; i < old.length; i++) old[i] = i + 1;
        boolean took = older.restoreCells(keys, old, Equity.COMPANIES);
        report("a save from before cars existed still loads",
                took, String.valueOf(HouseholdBalance.CELL_SLOTS_BEFORE_CARS) + " slots a cell");
        report("...and the city it loads owns none",
                same(older.totalCars(), 0) && same(older.carsPerHousehold(), 0), "");

        /* ================================================================
           7. THE PLANTS' PAGE READS THE MONTH (B3, 0.7.47)
           ================================================================ */

        System.out.println("\n--- and the car plants' page reads the month ---");

        /*
         * FS7: this section PLAYED a works town 10 months and found the car plants made cars under their nameplate and ordered their parts under
         * the full rate - which is the staffing and the ratios of a played month (the plants' operating rate), and what the page has to show
         * apart from the nameplate. The works are BUILT now (the shop and the car works, instantly) and the month's rows are SET: a month
         * the plants ran at HALF their rate (a fixture's own figure: the page reads the rows, so any rate under one shows the difference),
         * what they made split between the home market and the ship, their steel bought whole, here and from abroad, and their machinery
         * short of what they ordered - so both tones of the page are on it, by construction.
         */
        final double worksRate = .5;
        GameFiles worksFiles = GameFiles.scratch("carcheck-works");
        Game works = new Game(worksFiles);
        quietly(() -> {
            works.newGame();
            works.setCashForTest(Founding.WEALTHY_CASH);
            works.getLandManager().setOwnedSqFt(400_000_000L);
            BuildingManager b = works.getBuildingManager();
            works.buildStack(b.getTemplateByName("Fabrication Shop"), 1, true);
            works.buildStack(b.getTemplateByName("Vehicle Works"), 1, true);
        });
        ham.citybuildersim.sectors.Automotive plants = works.getSectors().automotive();
        Formats f = Formats.INSTANCE;
        double carCap = plants.getCapacity(Good.CARS);
        double steelFull = plants.getInputAtCapacity(Good.FABRICATED_STEEL);
        double machineryFull = plants.getInputAtCapacity(Good.MACHINERY);
        Sector.Output carRow = plants.output(Good.CARS);
        carRow.produced = carCap * worksRate * .8;
        carRow.exportBound = carCap * worksRate * .2;
        carRow.soldLocal = carRow.produced * .5;
        carRow.exported = carRow.exportBound;
        Sector.Input steel = plants.input(Good.FABRICATED_STEEL);
        steel.bid = steelFull * worksRate;
        steel.boughtLocal = steel.bid * .6;
        steel.imported = steel.bid * .4;
        Sector.Input machinery = plants.input(Good.MACHINERY);
        machinery.bid = machineryFull * worksRate;
        machinery.boughtLocal = machinery.bid * .5;
        machinery.imported = 0;
        double made = carRow.produced + carRow.exportBound;
        report("fixture: a town with a fabrication shop makes cars under its nameplate, ordering under the full rate",
                carCap > 0 && steelFull > 0 && machineryFull > 0
                        && made > 0 && made < carCap && steel.bid > 0 && steel.bid < steelFull && machinery.bid > 0 && machinery.bid < machineryFull,
                String.format("made %.1f of %.0f, steel ordered %.1f of %.0f", made, carCap, steel.bid, steelFull));

        java.util.List<Sector.Line> page = plants.ownLines(works);
        boolean reads = false, parts = true, note = false;
        int partLines = 0;
        for (Sector.Line l : page) {
            if (l.label().equals(Good.CARS.label()))
                reads = l.value().equals(String.format("made %s of its %s a month · %s sold here · %s shipped",
                        f.count(made), f.count(carCap), f.count(carRow.soldLocal), f.count(carRow.exported)));
            for (Good g : new Good[] { Good.FABRICATED_STEEL, Good.MACHINERY }) {
                if (!l.label().equals(g.label())) continue;
                Sector.Input in = plants.input(g);
                partLines++;
                parts &= l.value().equals(String.format("%s ordered at this month's rate · %s bought here · %s imported",
                                f.count(in.bid), f.count(in.boughtLocal), f.count(in.imported)))
                        && (l.tone() == Sector.Line.Tone.WARN) == (in.boughtLocal + in.imported < in.bid * .9);
            }
            if (l.kind() == Sector.Line.Kind.NOTE) note = l.label().contains(f.count(steelFull) + " tonnes of fabricated steel");
        }
        report("Automotive's lines read the month: made, ordered, bought",
                reads && parts && partLines == 2 && note,
                String.format("cars %b, parts %b (%d lines), the full-rate order in the note %b", reads, parts, partLines, note));

        /* ================================================================
           8. THE BUYER WEIGHS THE FARE (0.7.49)
           ================================================================ */

        plantBooks(works);

        System.out.println("\n--- and the buyer weighs the fare ---");

        /*
         * Jerus: "acquiring car costs 500 a month and transit is 250 then they
         * take transit". A household without a car weighs a month's pass
         * against a car's full monthly cost - its payment over its life at
         * the household rate, and a month of fuel - and the share who would
         * rather ride scales how far good transit lowers the ceiling on
         * ownership. Two towns the same but for the fare, with lines that
         * could carry every commuter: at the default fare a pass is under
         * half a car's cost, so the ceiling is the one transit always set;
         * at the ceiling fare it is over twice it, so transit deters nobody -
         * and ten years on that town owns more cars a household.
         */
        Game[] towns = new Game[2];
        for (int k = 0; k < 2; k++) {
            final Game fareTown = new Game(GameFiles.scratch("carcheck-fare" + k));
            final boolean dear = k == 1;
            quietly(() -> {
                fareTown.newGame();
                /*
                 * WN3 (after EM1): the railway is held out of both towns. The fixture is a town whose petrol comes in at the world's
                 * import price with nothing moved off the band (the "no refinery" line below asserts importPrice() == the world's price
                 * x the exchange rate, so the freight in the band has to stand at its literal). On the merged model the town's
                 * investors order a railway in month 102 (7,262 people; sectors.Freight.plan(): a station once the tonnes crossing the
                 * boundary fill 60% of the smallest) that carries all of petrol's stream, so the lorries' freight leaves the band
                 * (freightFactor 0, the import price $0.8650 a litre against the world's $0.9077) and the line compared the ladder with
                 * a price the railway had lowered; the ladder itself (journey = litres x pump price on the import price) held to the bit.
                 * On main 0.8.74 and on WN3 before the merge this line was green, so no railway carried petrol's freight by month 120.
                 * A held sector orders nothing (BusinessInvestment.holdSector()); both towns hold it, so they stay the same but for the
                 * fare, which is what the section weighs.
                 */
                fareTown.getBusinessInvestment().holdSector(Sectors.FREIGHT);
                fareTown.setCashForTest(Founding.WEALTHY_CASH);
                fareTown.getLandManager().setOwnedSqFt(400_000_000L);
                BuildingManager b = fareTown.getBuildingManager();
                fareTown.buildStack(b.getTemplateByName("House"), 900, true);
                fareTown.buildStack(b.getTemplateByName("Convenience Store"), 20, true);
                fareTown.buildStack(b.getTemplateByName("Small Grocery Store"), 6, true);
                fareTown.buildStack(b.getTemplateByName("Paved Road"), 60, true);
                fareTown.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
                fareTown.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
                fareTown.buildStack(b.getTemplateByName("Construction Depot"), 4, true);
                fareTown.buildStack(b.getTemplateByName("Bus Network"), 6, true);
                TaxPolicy fares = fareTown.getEconomyManager().getTaxPolicy();
                fares.setTransitFare(dear ? fares.maxTransitFare() : TaxPolicy.DEFAULT_TRANSIT_FARE);
                // Two months: the buyers of the first read a network that had not yet been told its lines.
                fareTown.toggleNextMonth();
                fareTown.toggleNextMonth();
            });
            towns[k] = fareTown;
        }
        Motoring cheapBuyers = towns[0].getMotoring(), dearBuyers = towns[1].getMotoring();
        double cheapCover = towns[0].getInfrastructureManager().getTransitCover();
        double dearCover = towns[1].getInfrastructureManager().getTransitCover();
        report("fixture: both towns' lines could carry every commuter",
                same(cheapCover, 1) && same(dearCover, 1),
                String.format("cover %.0f%% and %.0f%%", cheapCover * 100, dearCover * 100));
        report("a household without a car buys one only when its full cost beats the fare",
                same(cheapBuyers.getPrefersTransit(), 1) && same(dearBuyers.getPrefersTransit(), 0)
                        && same(cheapBuyers.getOwnershipCeiling(), 1 - HouseholdBalance.TRANSIT_DETERRENT * cheapCover)
                        && same(dearBuyers.getOwnershipCeiling(), 1),
                String.format("ceilings %.2f at the default fare, %.2f at the ceiling fare",
                        cheapBuyers.getOwnershipCeiling(), dearBuyers.getOwnershipCeiling()));
        /*
         * FS7: this section PLAYED the twin towns on to month 120 and read the fleets (0.210 against 0.215 on BO1-S's moved path, 0.327 against
         * 0.318 on main's: the played stock follows the households' savings and rates, which the fare does not decide, so the fare's own
         * difference was lost in a played city). The buying is CAUSED now, from the same state: one household cell of a thousand, rich
         * (its savings put back to plenty each month, so no money bars a car) and carless, buys by HouseholdBalance's own rule - wear,
         * the replacement, the diffusion into the room to the ceiling - for ten years (120 months) at each town's ceiling, the one the
         * town's buyers weighed the fare to (Motoring.getOwnershipCeiling(): 1 - TRANSIT_DETERRENT x the cover where a pass beats a car,
         * 1 where the fare deters nobody). What differs is the ceiling and nothing else, so the stock the dear town reaches is more than
         * the cheap town's, which is above nothing (the diffusion alone, CAR_ADOPTION a month of the room, puts a fleet there).
         * The towns are played the two months the first lines read; the lines below that read a town (the car's price, the household
         * rate, the journey's fuel) read the town at month 2 and not 120 - they are the model's own identities, to the bit, at any month.
         */
        double[] tenYearsOn = new double[2];
        for (int k = 0; k < 2; k++) {
            double fareCeiling = towns[k].getMotoring().getOwnershipCeiling();
            double fareCar = towns[k].getMarkets().get(Good.CARS).getLocalPrice();
            HouseholdBalance fareBench = new HouseholdBalance();
            Household fareCell = fareBench.cell(FamilyStructure.COUPLE, PayTier.ELITE);
            fareCell.households = 1000;
            fareCell.savings = 1_000_000;
            fareCell.disposable = 10;
            for (int month = 0; month < 120; month++) {
                fareBench.wearOutCars();
                fareBench.takeCars(fareBench.carsWanted(fareCar, fareCeiling), fareCar, fareCeiling);
                fareCell.savings = 1_000_000;
            }
            tenYearsOn[k] = fareBench.carsPerHousehold();
        }
        double cheapOwn = tenYearsOn[0];
        double dearOwn = tenYearsOn[1];
        report("...and ten years on the town where the fare deters nobody owns more cars a household",
                dearOwn > cheapOwn && cheapOwn > 0,
                String.format("%.3f against %.3f", dearOwn, cheapOwn));

        Game priced = towns[0];
        double carPrice = priced.getMarkets().get(Good.CARS).getLocalPrice();
        double rate = priced.getBank().cardRate(priced.getDebtManager().getPolicyRate());
        double perMonth = rate / 12, discounted = 0;
        for (int m = 1; m <= HouseholdBalance.CAR_LIFE_MONTHS; m++) discounted += Math.pow(1 + perMonth, -m);
        double byHand = carPrice / discounted;
        report("the car's monthly cost is its payment over its life at the card rate",
                carPrice > 0 && rate > 0 && Math.abs(Motoring.carPayment(carPrice, rate) - byHand) <= 1e-9 * byHand
                        && Motoring.carPayment(carPrice, 0) == carPrice / HouseholdBalance.CAR_LIFE_MONTHS,
                String.format("$%,.2f a month for a $%,.0f car at %.2f%%",
                        Motoring.carPayment(carPrice, rate) * 1000, carPrice * 1000, rate * 100));

        /*
         * ...AND ITS MONTH OF FUEL IS PETROL AT WHOLESALE (0.7.78, batch O2;
         * docs/studies/spec-oil.md 2.1 and 6 A, Jerus: "yes wholesale"). A town
         * with no refinery buys a journey's 1.2 litres at petrol's import price
         * - the research's ladder, 1.20 of crude's world middle a litre, x1.08
         * - where until 0.7.77 it paid a journey's $2.00 at the pump. The
         * owners weigh the same journey's fuel against a ride (WHO RIDES, BY
         * WHAT THEY PAY), so at the default fare fewer of them take the bus on cost
         * alone than the pump price sent there.
         *
         * ...AT THE FORECOURTS' PRICE ON IT SINCE 0.7.83 (batch O6): the
         * grocers sell the drivers' petrol at the wholesale they paid times 1 +
         * Retail.PUMP_MARGIN, their sales tax passed on, and a journey's fuel
         * is what the sign says (sectors.Retail, THE FORECOURTS). Until then:
         * "a journey's fuel is its litres of petrol at the import price, in a
         * town with no refinery: the wholesale ladder".
         */
        InfrastructureManager pricedRoads = priced.getInfrastructureManager();
        GoodsMarket petrol = priced.getMarkets().get(Good.PETROL);
        double journey = pricedRoads.getFuelPerJourney();
        double grocersTax = priced.getEconomyManager().getTaxPolicy().effectiveSalesRate(priced.getSectors().retail());
        // ...the world's import price in force (WN3: where the world market has struck the band it is its price, else the good's literal).
        double worldIn = Double.isNaN(petrol.getWorldImportSet()) ? Good.PETROL.worldImportPrice() : petrol.getWorldImportSet();
        report("a journey's fuel is its litres of petrol at the pump price on the import price, in a town with no refinery:"
                        + " the wholesale ladder, the forecourts' margin and the sales tax on it",
                priced.getSectors().refining().buildingsStanding() == 0 && journey > 0
                        && Math.abs(journey - Motoring.LITRES_PER_JOURNEY
                                * ham.citybuildersim.sectors.Retail.pumpPrice(petrol.importPrice(), grocersTax)) <= 1e-12 * journey
                        && petrol.importPrice() == worldIn * petrol.getExchangeRate(),
                String.format("$%,.4f a journey: %.1f L at $%,.4f a litre wholesale", journey * 1000, Motoring.LITRES_PER_JOURNEY,
                        petrol.importPrice() * 1000));
        double dial = priced.getEconomyManager().getTaxPolicy().getTransitFare();
        double ride = dial * pricedRoads.getFareLevel();
        double atPump = Motoring.CAR_FUEL_PER_JOURNEY * petrol.getExchangeRate();
        double onCost = pricedRoads.ownersChoosingAt(dial), onCostAtPump = InfrastructureManager.transitChosen(atPump, ride);
        report("...so at the default fare fewer owners take the bus on cost alone than the pump price's journey sent there",
                dial == TaxPolicy.DEFAULT_TRANSIT_FARE && same(onCost, InfrastructureManager.transitChosen(journey, ride))
                        && onCost < onCostAtPump,
                String.format("%.1f%% of owners against %.1f%% at the pump's $%,.2f (a ride $%,.2f)", onCost * 100,
                        onCostAtPump * 100, atPump * 1000, ride * 1000));

        /* ================================================================
           THE PLAYTEST'S PLAYER ORDERS NO MORE LINES THAN ITS RIDERS FILL
           (0.7.67, batch M3b). LongPlaytest.addRoadThrottle() sizes a
           transit order to the road's gap - a share of output, 25 lines at a
           full outage - capped at the lines the riders the city could still
           put on transit would fill (room over a line's seats). The cap was
           in lines against the share, 25 times too loose: ensemble seed 14
           ordered 16 Bus Networks in two moves for a city of 8,000, and their
           wages ran to half and then all of its revenue. The fixture is a
           town of 900 houses on four gravel roads two years on, the road's
           gap asking for more lines than its riders would fill.
           ================================================================ */
        System.out.println("\n--- and the playtest's player orders no more lines than its riders would fill (0.7.67) ---");
        final Game jam = new Game(GameFiles.scratch("carcheck-jam"));
        quietly(() -> {
            jam.newGame();
            jam.setCashForTest(Founding.WEALTHY_CASH);
            jam.getLandManager().setOwnedSqFt(400_000_000L);
            BuildingManager b = jam.getBuildingManager();
            jam.buildStack(b.getTemplateByName("House"), 900, true);
            jam.buildStack(b.getTemplateByName("Convenience Store"), 20, true);
            jam.buildStack(b.getTemplateByName("Small Grocery Store"), 6, true);
            jam.buildStack(b.getTemplateByName("Gravel Road"), 4, true);
            jam.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            jam.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            jam.buildStack(b.getTemplateByName("Construction Depot"), 4, true);
            for (int i = 0; i < 24; i++) jam.toggleNextMonth();
        });
        /* FS7: THE JAM AND THE OUTPUT ARE CAUSED. This fixture PLAYED the town 24 months and then up to 12 more, to the first month a line
           paid its crew at the month's output (LongPlaytest.linesThatPay(): the gain is the output times the throughput a line restores,
           with the riders' fares) - the output a played town struck was lumpy (13,600 one month, 5,000 to 7,000 the next; FR7), and 445 on
           main's path against 516 on HS2's, so within the year no line paid and the move was never offered. The town is built and played
           the two years (its households, its wages, its gravel), then the road and the output are SET, as a town the player WOULD buy a
           line for: (1) the street's load is set so the roads move six tenths of what a free street does (jamShare, a fixture's own figure:
           throughputAt() is FREE_FLOW over the utilisation past free flow, so the load is capacity x FREE_FLOW / jamShare), with the
           commuters in it only half a line's seats over TRANSIT_MAX_SHARE - so the riders the city could put on transit (room, 65% of
           the commuters) are half a line, one line to fill, while the road's gap (the 40% the street loses) asks for ten on
           addThrottle's scale of 25; (2) the month's output (GDP) is set from the model's own sums: the break-even is what the
           line's crew costs over its fares, over the throughput the line restores (the same sums linesThatPay() makes for one line,
           off InfrastructureManager.with()), and the output is set at twice it - and, as the other side, at half it no line pays. */
        final double jamShare = .6;
        InfrastructureManager jamRoads = jam.getInfrastructureManager();
        BuildingsTemplate bus = jam.getBuildingManager().getTemplateByName("Bus Network");
        double lineSeats = bus.getTransitCapacity();
        double jamCommuters = .5 * lineSeats / InfrastructureManager.TRANSIT_MAX_SHARE;
        double jamLoad = Math.max(jamCommuters, jamRoads.getCapacity() * InfrastructureManager.FREE_FLOW / jamShare);
        double[] jamStreams = new double[Traffic.values().length];
        jamStreams[Traffic.COMMUTERS.ordinal()] = jamCommuters;
        jamStreams[Traffic.GOODS.ordinal()] = jamLoad - jamCommuters;
        jamRoads.setLoad(jamLoad);
        jamRoads.setBreakdown(jamStreams);
        double[] lineStreams = new double[Traffic.values().length];
        for (Traffic s : Traffic.values()) lineStreams[s.ordinal()] = bus.loadOf(s);
        InfrastructureManager withOneLine = jamRoads.with(0, 0, lineSeats, bus.getRoadLoad(), lineStreams);
        double lift = withOneLine.getThroughputRatio() - jamRoads.getThroughputRatio();
        double lineFares = (withOneLine.getTransitRiders() - jamRoads.getTransitRiders())
                * jam.getEconomyManager().getTaxPolicy().monthlyFare();
        double crewCost = LongPlaytest.runningCost(jam, bus);
        double breakEven = lift > 0 ? Math.max(0, crewCost - lineFares) / lift : Double.POSITIVE_INFINITY;
        NationalAccounts accounts = jam.getEconomyManager().getNationalAccounts();
        accounts.restore(Math.max(1, breakEven / 2), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, true);
        int linesBelow = LongPlaytest.linesThatPay(jam, bus, 25);
        accounts.restore(Math.max(2, breakEven * 2), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, true);
        int linesAbove = LongPlaytest.linesThatPay(jam, bus, 25);
        report("fixture: a Bus Network pays its crew at the town's output, so the player offers the move",
                lift > 0 && Double.isFinite(breakEven) && linesAbove >= 1 && (breakEven <= 0 || linesBelow == 0),
                String.format("%d line(s) pay at a month's output of %,.0f; %d at half of the break-even output of %,.0f", linesAbove,
                        jam.getEconomyManager().getMonthGdp(), linesBelow, breakEven));
        double jamRiders = Math.max(0, Math.min(jamRoads.getLoad(Traffic.COMMUTERS) * InfrastructureManager.TRANSIT_MAX_SHARE,
                jamRoads.getCapacity() * InfrastructureManager.TRANSIT_NEEDS_ROAD) - jamRoads.getUsableTransit());
        int fill = (int) Math.ceil(jamRiders / bus.getTransitCapacity());
        double gap = 1 - jam.getRoadRatio();
        report("fixture: the road's gap asks for more lines than the riders would fill",
                fill >= 1 && Math.ceil(gap * 25) > fill,
                String.format("roads at %.1f%%: %.0f line(s) on addThrottle's scale, %,.0f riders for %d", jam.getRoadRatio() * 100,
                        Math.ceil(gap * 25), jamRiders, fill));
        java.util.List<LongPlaytest.Move> moves = new java.util.ArrayList<>();
        LongPlaytest.addRoadThrottle(moves, jam, Math.max(1, jam.getEconomyManager().getMonthGdp()) * gap);
        LongPlaytest.Move buses = null;
        for (LongPlaytest.Move m : moves) if (m.label().equals("buses")) buses = m;
        BuildingManager jb = jam.getBuildingManager();
        long busesBefore = jb.getQuantity(bus.getId()) + (jb.getStack(bus) == null ? 0 : jb.getStack(bus).getUnderConstruction());
        final LongPlaytest.Move busMove = buses;
        boolean[] acted = new boolean[1];
        if (busMove != null) quietly(() -> acted[0] = busMove.act().getAsBoolean());
        long ordered = jb.getQuantity(bus.getId()) + (jb.getStack(bus) == null ? 0 : jb.getStack(bus).getUnderConstruction()) - busesBefore;
        report("the bus move orders no more Bus Networks than the riders would fill",
                busMove != null && acted[0] && ordered >= 1 && ordered <= fill,
                String.format("%d ordered, %d at most", ordered, fill));

        System.out.println("\n--- and a car moved with the steel in it, its plants' margin a car to the cent (0.7.120) ---");
        report("a car is the world's at 41.3125 in and 33.3125 out: 44 and 36 less 3.5 t of fabricated steel at .665 and 0.4 t of"
                        + " machinery at .9", Good.CARS.worldImportPrice() == 41.3125 * PriceLevel.FACTOR && Good.CARS.worldExportPrice() == 33.3125 * PriceLevel.FACTOR
                        && Math.abs(CARS_WAS_IN - Good.CARS.worldImportPrice() - (3.5 * (FABRICATED_WAS - Good.FABRICATED_STEEL.worldExportPrice())
                        + .4 * (MACHINERY_WAS_IN - Good.MACHINERY.worldImportPrice()))) < 1e-9,
                String.format("%.4f / %.4f", Good.CARS.worldImportPrice(), Good.CARS.worldExportPrice()));
        BuildingManager catalogue = new BuildingManager();
        catalogue.initializeTemplates();
        java.util.List<String> carLines = new java.util.ArrayList<>();
        report("...so each car plant makes of a car over the parts in it what it did, landed and shipped, to the cent",
                marginsHeld(catalogue, Good.CARS, CARS_WAS_IN, CARS_WAS_OUT, carLines), String.join("; ", carLines));

        drawnIsPaid(game, homes, carMarket);
        importsArePaid(game, homes, carMarket);

        System.out.println();
        if (fails == 0) {
            System.out.println("The cars work: an unmotorised city is untouched, a motorised one"
                    + " pays for its road, and the tram fills up when the street stops moving.");
        } else {
            System.out.println(fails + " FAILED");
        }
        System.exit(fails);
    }

    /* ===== THE CAR PLANTS' BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4) ======================
       Each plant buys what its industry buys besides its recipe (★1), is built at its industry's assets a sale (★3), and
       Automotive's planner weighs the purchases (its own estimatedMonthlyProfit()). Source: U.S. Bureau of Economic Analysis,
       input-output use tables before redefinitions, summary (motor vehicles, bodies and trailers, and parts, 3361MV), and U.S.
       Census Bureau, 2022 Economic Census (motor vehicles, 3361): both US public domain. ========================================== */

    /** Motor vehicles', bodies' and parts' (BEA's 3361MV) purchases outside over their output net of their own, the mean of BEA's 2017, 2022 and 2023 use tables (proto.py's BEA). */
    static final double VEHICLES_BOUGHT = .6663;

    /** ...and of that, what the game books on a line of its own (power, water, freight, repairs, rent, finance), which no plant's consumables count. */
    static final double VEHICLES_ELSEWHERE = .0663;

    /** Motor vehicles' (3361) gross depreciable assets at the year's end, at cost, over a year's shipments (the census's ASTEND over RCPTOT): a plant's build cost is this many years of its sales at the literals' mid-band. */
    static final double VEHICLES_ASSETS_A_SALE = .2852;

    /** BEA's operating surplus of 3361MV over its output net of its own purchases, its lowest and highest year of 1997-2023 (the study's 5): the industry whose purchases the plants buy. */
    static final double VEHICLES_SURPLUS_LOW = .13, VEHICLES_SURPLUS_HIGH = .19;

    /** The five plants' build on 0.9.298, before MA3 - cash (thousands at 2025's prices), construction points, materials - cut as one to the census's. */
    static final java.util.Map<String, double[]> PLANT_BUILD_WAS = java.util.Map.of(
            "Vehicle Works", new double[] { 66000, 7260, 1580 }, "Assembly Plant", new double[] { 221000, 24300, 5300 },
            "Commercial Vehicle Plant", new double[] { 132000, 14500, 3170 }, "Locomotive Works", new double[] { 130000, 14300, 3120 },
            "Heavy Truck Plant", new double[] { 16600, 1830, 400 });

    /** Every car plant's books against its industry's, and Automotive's planner weighing its consumables in `works`, a city with markets and a Vehicle Works standing. */
    static void plantBooks(Game works) {
        System.out.println("\n--- and a car plant buys what its industry buys, costs what its industry's plant costs, and its planner weighs it (MA3) ---");
        BuildingManager catalogue = works.getBuildingManager();
        for (java.util.Map.Entry<String, double[]> e : new java.util.TreeMap<>(PLANT_BUILD_WAS).entrySet()) {
            BuildingsTemplate t = catalogue.getTemplateByName(e.getKey());
            if (t == null) { report(e.getKey() + " exists", false, ""); continue; }
            Good vehicle = t.goodsMade().keySet().iterator().next();
            double sales = t.makes(vehicle) * ManufacturingCheck.midBand(vehicle), goods = ManufacturingCheck.goodsAtMid(t);
            double want = (VEHICLES_BOUGHT - VEHICLES_ELSEWHERE) * sales - goods;
            report(e.getKey() + ": its consumables are its industry's purchases less its recipe's goods, at the literals' mid-band (BEA 3361MV)",
                    Math.abs(t.getConsumables() - want) <= .05 * PriceLevel.FACTOR + 1e-9,
                    String.format("%.1f%% of its sales, its goods %.1f%%", t.getConsumables() / sales * 100, goods / sales * 100));
            double[] was = e.getValue();
            double k = VEHICLES_ASSETS_A_SALE * 12 * sales / PriceLevel.FACTOR / was[0];
            report(e.getKey() + ": its build is its industry's assets a sale, " + String.format("%.2f", VEHICLES_ASSETS_A_SALE)
                            + " of a year's sales at the mid-band (the 2022 Economic Census), its points and materials cut with its cash",
                    Math.abs(t.getCashCost() / PriceLevel.FACTOR - k * was[0]) <= .5 && Math.abs(t.getConstructionPoints() - k * was[1]) <= .5
                            && Math.abs(t.getConstructionMaterials() - k * was[2]) <= .5 && k < 1,
                    String.format("%.2f of the old: D$%,.0fk, %d points, %d materials", k, t.getCashCost(), t.getConstructionPoints(),
                            t.getConstructionMaterials()));
            // ...so what it keeps at the mid-band, its wages at the ladder and its own lines at its industry's share, is its industry's:
            // BEA's surplus of 3361MV ran 13-19% of output, within the spread ManufacturingCheck allows the census's margin.
            double keeps = (sales - goods - t.getConsumables() - ManufacturingCheck.payrollOf(t)) / sales - VEHICLES_ELSEWHERE;
            report(e.getKey() + ": at the literals' mid-band it keeps its industry's surplus, within the census's spread of it",
                    keeps >= VEHICLES_SURPLUS_LOW - ManufacturingCheck.MARGIN_SPREAD && keeps <= VEHICLES_SURPLUS_HIGH + ManufacturingCheck.MARGIN_SPREAD,
                    String.format("%.1f%% of its sales; its wages %.1f%%", keeps * 100, ManufacturingCheck.payrollOf(t) / sales * 100));
        }
        // Automotive's planner (its own estimatedMonthlyProfit(), MA3) weighs a plant's consumables as Manufacturing weighs its works'.
        ham.citybuildersim.sectors.Automotive plants = works.getSectors().automotive();
        BusinessInvestment plans = works.getBusinessInvestment();
        BuildingsTemplate t = catalogue.getTemplateByName("Vehicle Works");
        NewUnit u = plans.newUnit(t);
        double rate = plants.plannedRate(u);
        double others = ham.citybuildersim.sectors.SpreadPlanner.ownCosts(u, rate, works.getMarkets().getExchangeRate(), plants.powerPriceFor(t),
                plants.worksTariff());
        double legs = ham.citybuildersim.sectors.ProcessingSector.cityLegs(u, rate, plants.legPrice());
        double got = plants.estimatedMonthlyProfit(u, plans);
        report("a Vehicle Works' estimate is the maker's less its consumables at the exchange factor and its city legs, to the bit - what"
                        + " Automotive's plan and Game.consider() read",
                others > 0 && got == plans.estimatedMakerProfit(plants, u) - legs - others,
                String.format("D$%,.1fk a month; its consumables D$%,.1fk, its legs D$%,.1fk", got, others, legs));
    }

    /* ===== A CAR DRAWN IS A CAR PAID FOR (OE1, 2026-11-20) ============================================================== */

    /** The households in each cell the edge is searched in: a power of two, so the take's count of cars is exact, and enough to want seven whole cars at a free ceiling. */
    static final double EDGE_HOUSEHOLDS = 1024;

    /**
     * Causes a draw the take refuses: one household's money on the whole-car edge, a car within it at the price the draw is
     * sized at and not at the price it is struck at, and the car market's month read once.
     *
     * WHY: OE1's ensemble on 0.9.171 found F1 at AUTO2 seed 6 month 655, $11.42 of the households' money on no named line.
     * Motoring sizes the draw at the quote's price per car (the cost of the cars wanted at the shelf's price, over them) and
     * billed the take at the draw's own (the cost of the cars drawn, over them), and HouseholdBalance.takeCars read each
     * household's want at that second price. In exact arithmetic the second is never the dearer (it is cheaper by real money
     * when a short shelf holds the cars afforded but not the cars wanted); in doubles it can be a few bits dearer, and the
     * household whose money stretched to a car at the one and not the other had the car drawn, booked to its seller, and
     * never placed or paid for. This city is the buying city above, at the end of the harness, so nothing after it reads it.
     */
    static void drawnIsPaid(Game game, HouseholdBalance homes, GoodsMarket carMarket) {
        System.out.println("\n--- and a car drawn is a car placed and paid for, on the whole-car edge (OE1) ---");
        // ASH4: car demand spends past spendingCushion, not the larger reserve for buying paper. At that opening none wants a
        // car, and none holds one, so none is scrapped or offered second-hand; no probe may buy before the edge is given money.
        java.util.List<Household> buyers = new java.util.ArrayList<>();
        for (Household c : homes.cells()) {
            if (c.isEmpty()) continue;
            c.cars = 0;
            c.debt = 0;
            c.shutOut = 0;
            c.savings = HouseholdBalance.spendingCushion(c);
            if (c.canInvest() && !c.isGoingShort()) buyers.add(c);
        }
        double openingWanted = homes.carsWanted(1e-9, 1);
        report("the opening: at the spending cushion no household wants a car", openingWanted == 0,
                String.format("%.0f cars wanted before the edge is funded", openingWanted));
        if (openingWanted != 0) return;
        buyers.sort((a, b) -> Double.compare(b.households, a.households));
        /*
         * FC2, 2026-11-23: the cells the edge is searched in are given EDGE_HOUSEHOLDS each. On FC2's path the edge was found in a
         * cell of 333.5426 households, and the take (HouseholdBalance.takeCars) places a cell's cars as want * scale / households
         * a household and counts them back as that times households: (1 / 333.5426) * 333.5426 is 0.99999999999999990 in doubles,
         * so the one car the draw was sized for was placed (a household's 1/333.5426 of a car, paid for to the cent) and counted
         * a bit under one, 0.99999999999999990 placed of 1 drawn, in a take whose law is placed == drawn. The count is exact only
         * where the cell's size is, and a town's cells are whatever its census made them (typed homes split them again). A cell
         * wants at most CAR_ADOPTION of its room in cars, so one of under about 150 households can never want three whole cars
         * and a draw of one, two or four cars is struck exactly (w times p over w is p), where no edge exists. So the fixture
         * sizes the cells it searches: a power of two, big enough to want seven whole cars at a free ceiling, whatever the town's.
         */
        for (Household c : buyers.subList(0, Math.min(3, buyers.size()))) c.households = EDGE_HOUSEHOLDS;
        /*
         * The price the edge is put at: a hundredth under the power of two below the world's price. A price whose leading binary
         * digits are near two is one whose product with a few cars rounds by most of a bit, which is what the quote's price per
         * car has to do to miss the draw's; at a mantissa near one a handful of cars, all from the world, never rounds so.
         */
        double target = .99 * Math.pow(2, Math.floor(Math.log(carMarket.importPrice()) / Math.log(2)));
        double[] ceiling = new double[1];
        Runnable probe = () -> quietly(() -> {
            // ...the month's own ceiling, read from two months nobody buys in (the second reads the road the first told).
            game.getMotoring().month(game);
            game.getMotoring().month(game);
            ceiling[0] = game.getMotoring().getOwnershipCeiling();
        });
        Household edge = null;
        double edgePrice = Double.NaN, shelf = Double.NaN, sizedAt = Double.NaN, wanted = 0;
        int trials = 0;
        search:
        for (Household c : buyers.subList(0, Math.min(3, buyers.size()))) {
            double cushion = HouseholdBalance.spendingCushion(c);
            for (double cut : new double[] {3.5, 5.5, 6.5, 7.5}) {
                c.savings = cushion;
                // The shelf a cut of the edge's price, so the households size the draw for several cars at it and can buy one at the world's.
                carMarket.setLocalPrice(target / cut);
                probe.run();
                // ...a household of a size that wants a whole car at the ceiling, given the money (CAR_ADOPTION of its room).
                c.savings = cushion + target / c.households;
                if (!(homes.carsWanted(1e-9, ceiling[0]) >= 1)) {
                    c.savings = cushion;
                    continue;
                }
                // ...the spare money whose last car's price is the target: the price a household can last buy at rises with its money.
                double lo = 0, hi = target;
                for (int k = 0; k < 60; k++) {
                    double mid = (lo + hi) / 2;
                    c.savings = cushion + mid / c.households;
                    if (firstPriceWithout(homes, ceiling[0], 1e-9, 1e12) < target) lo = mid; else hi = mid;
                }
                for (int t = 0; t < 400; t++) {
                    trials++;
                    c.savings = cushion + hi * (1 + t * 2.3e-8) / c.households;
                    double p = firstPriceWithout(homes, ceiling[0], 1e-9, 1e12);
                    if (!importAt(carMarket, p)) continue;
                    double w = homes.carsWanted(carMarket.getLocalPrice(), ceiling[0]);
                    if (!(w >= 1)) continue;
                    Markets.Draw quote = game.getMarkets().quote(Good.CARS, w, game.getSectors());
                    double perCar = quote.cost() / w;
                    if (quote.local() == 0 && homes.carsWanted(perCar, ceiling[0]) >= 1) {
                        edge = c;
                        edgePrice = p;
                        shelf = carMarket.getLocalPrice();
                        sizedAt = perCar;
                        wanted = w;
                        break search;
                    }
                }
                c.savings = cushion;
            }
        }
        report("the fixture: one household's money buys a car at the price the draw is sized at and none at the price it is struck at",
                edge != null && sizedAt < edgePrice && homes.carsWanted(edgePrice, ceiling[0]) == 0,
                edge == null ? trials + " trials, no edge found"
                        : String.format("%.0f households; %.0f cars wanted at the shelf's %.4f, a car sized at %.17g, struck at %.17g; %d trials",
                                edge.households, wanted, shelf, sizedAt, edgePrice, trials));
        if (edge == null) return;
        double heldBefore = MoneyAudit.householdsHeld(game);
        double ceilingThen = ceiling[0];
        double[] drawn = new double[1], spend = new double[1], imports = new double[1], credit = new double[1], read = new double[1];
        int rowsBefore = carMarket.monthsDraws().size();
        quietly(() -> {
            game.getMotoring().month(game);
            drawn[0] = game.getHouseholdCarsBought();
            spend[0] = game.getHouseholdCarSpend();
            imports[0] = game.getHouseholdCarImports();
            credit[0] = game.getMotoring().getHouseholdCarCredit() + game.getMotoring().getUsedCarCredit();
            read[0] = game.getMotoring().getOwnershipCeiling();
        });
        double moved = MoneyAudit.householdsHeld(game) - heldBefore;
        // The world's price is read off the ship's own row: since CI1 the import declared is what the households paid, a rounding apart.
        double shipUnits = 0, shipPrice = Double.NaN;
        java.util.List<Trade> rows = carMarket.monthsDraws();
        for (Trade t : rows.subList(rowsBefore, rows.size()))
            if (t.isImport() && Trade.HOUSEHOLDS.equals(t.buyer())) { shipUnits += t.units(); shipPrice = t.price(); }
        report("...and the month is the one found: its ceiling the probe's, one car drawn from the world at the edge's price",
                read[0] == ceilingThen && drawn[0] == 1 && shipUnits == 1 && shipPrice == edgePrice,
                String.format("ceiling %.6f against %.6f, %.0f drawn, %.0f off the ship at $%.4f", read[0], ceilingThen, drawn[0],
                        shipUnits, shipPrice));
        report("every car drawn is a car placed: the take places the car the draw was sized for",
                homes.getCarsBought() == drawn[0] && homes.totalCars() > 0,
                String.format("%.6f placed of %.0f drawn", homes.getCarsBought(), drawn[0]));
        report("...and paid for: the households' money moves by what the world was paid less what the bank lent them, to the cent",
                Math.abs(moved - (credit[0] - imports[0])) <= MoneyAudit.tolerance(imports[0])
                        && Math.abs(spend[0] - imports[0]) <= MoneyAudit.tolerance(imports[0]),
                String.format("held %+.6f against %+.6f (lent %.6f, imported %.6f), spent %.6f", moved, credit[0] - imports[0],
                        credit[0], imports[0], spend[0]));
    }

    /** The cheapest price, to the bit, at which the households want no car, given one they want a car at (lo) and one they want none at (hi). */
    static double firstPriceWithout(HouseholdBalance homes, double ceiling, double lo, double hi) {
        long a = Double.doubleToLongBits(lo), b = Double.doubleToLongBits(hi);
        while (b - a > 1) {
            long mid = a + (b - a) / 2;
            if (homes.carsWanted(Double.longBitsToDouble(mid), ceiling) >= 1) a = mid; else b = mid;
        }
        return Double.longBitsToDouble(b);
    }

    /** Sets the world's price of a car so the city's import price is p to the bit, if its exchange rate and freight let it be; true when it is. */
    static boolean importAt(GoodsMarket m, double p) {
        double x = p / m.getExchangeRate() - m.freightChange();
        for (int k = 0; k < 64; k++) {
            m.setWorldPrices(x, Double.NaN);
            double got = m.importPrice();
            if (got == p) return true;
            x = got < p ? Math.nextUp(x) : Math.nextDown(x);
        }
        return false;
    }

    /* ===== THE IMPORTS DECLARED ARE WHAT THE HOUSEHOLDS PAID (CI1, 2026-11-22) ========================================== */

    /** How many steps of the import price, a bit each, importsArePaid() walks for a month whose two roundings part (CI1). */
    static final int IMPORT_BITS_TRIED = 256;

    /**
     * Causes a month of cars all off a ship in which the two roundings of its one sum part, and reads what the month declares.
     *
     * WHY: Motoring declared the households' car imports as the draw's importCost(), the ship's one product (the cars short
     * times the import price), and charged them takeCars()' sum of the cells' cars at cost / units: one sum rounded two
     * ways. OE1's city, all 11 cars off a ship, read 13.07876547080566 paid against 13.078765470805662 imported (OE1's notes,
     * section 10), so "a month of car sales is a month of real money" took imported over paid; the town above on 0.9.181
     * reads the two alike. Since CI1 the declared half is the spend times the draw's import share, which is one when the
     * shelf sold none. The month is found, not waited for: no maker in this town holds a car, every household is given two
     * cars' price past its cushion and no car, and the import price is walked a bit at a time (importAt()) until the cells'
     * sum and the ship's product, read off the market's own draw, part. The buying city above, at the end of the harness.
     */
    static void importsArePaid(Game game, HouseholdBalance homes, GoodsMarket carMarket) {
        System.out.println("\n--- and the imports declared are what the households paid, to the bit (CI1) ---");
        double carsOnShelves = 0;
        for (Sector s : game.getSectors().all()) if (s.isMaker(Good.CARS)) carsOnShelves += s.getStock(Good.CARS);
        double p = carMarket.importPrice();
        double[] spend = new double[1], declared = new double[1], drawn = new double[1];
        double ship = Double.NaN;
        boolean found = false;
        int trials = 0;
        for (; trials < IMPORT_BITS_TRIED && !found; trials++) {
            if (trials > 0) {
                p = Math.nextUp(p);
                if (!importAt(carMarket, p)) continue;
            }
            for (Household c : homes.cells()) {
                if (c.isEmpty()) continue;
                c.cars = 0;
                c.debt = 0;
                c.shutOut = 0;
                c.savings = HouseholdBalance.cushion(c) + 2 * p;
            }
            int before = carMarket.monthsDraws().size();
            quietly(() -> {
                game.getMotoring().month(game);
                drawn[0] = game.getHouseholdCarsBought();
                spend[0] = game.getHouseholdCarSpend();
                declared[0] = game.getHouseholdCarImports();
            });
            ship = 0;
            java.util.List<Trade> rows = carMarket.monthsDraws();
            for (Trade t : rows.subList(before, rows.size())) if (t.isImport() && Trade.HOUSEHOLDS.equals(t.buyer())) ship += t.value();
            found = drawn[0] > 0 && Double.compare(spend[0], ship) != 0;
        }
        report("fixture: a month of cars all off a ship whose two roundings part: the cells' sum at cost / units against the ship's one product",
                found && carsOnShelves == 0,
                String.format("%.0f cars, %d step(s) of the import price; paid %.17g, the ship's product %.17g; %.1f cars on the makers' shelves",
                        drawn[0], trials, spend[0], ship, carsOnShelves));
        report("...and the imports declared are what the households paid, not the ship's product: to the bit",
                found && same(declared[0], spend[0]), String.format("declared %.17g, paid %.17g", declared[0], spend[0]));
    }
}
