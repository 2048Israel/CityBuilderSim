package ham.citybuildersim;

import ham.citybuildersim.sectors.Construction;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * The balance of payments, and whether the boundary it is drawn on is honest.
 *
 * WHAT IS ACTUALLY BEING ASKED
 *
 * MoneyAudit has always tracked every flow across the city's edge. What it could
 * not do was tell a HOUSEHOLD from a FOREIGNER - both sat outside the audited
 * pools, for entirely different reasons - and the balance of payments is exactly
 * the foreign half of that list.
 *
 * So the question this file exists for is not "do the numbers look plausible".
 * It is:
 *
 *   1. Is the split EXHAUSTIVE? Every dollar the audit says crossed the edge has
 *      to be either domestic or foreign, and never both. A flow added to
 *      MoneyAudit and forgotten here would silently leave the balance of
 *      payments understating the city's trade, and nothing else in the game
 *      would notice.
 *
 *   2. Is the STOCK the sum of the FLOWS? The cumulative balance is an
 *      accumulation, and an accumulation that has drifted from what it
 *      accumulated is two sets of books wearing one name. (It was "the
 *      reserve" when this was written. The vault, split from it since, is
 *      bought and sold rather than accumulated: sections 5b and 9 to 13.)
 *
 *   3. Does it survive a reload?
 *
 *   4. And - the whole promise of phase one - does the city behave EXACTLY as it
 *      did before any of this went in?
 *
 * And since 2026-09-21, sections 9 to 12: is the vault kept in the money it
 * actually is? Dollars that stay dollars when the currency moves, a local
 * value that moves with it, a revaluation that is not a flow, a reform that
 * cannot reach them, and an older save whose vault comes back at the rate it
 * was saved at. Section 13: does the vault defend the currency without
 * holding it down - and, since XR1, does its sale lift the D$ at its real
 * size? Section 14 (0.7.6): is converting cash for land no intervention on
 * the rate, where buying the same dollars for the vault is one (XR1)?
 * And since 0.7.35, for the Trade tab: does the month's trade read good by
 * good off the businesses' books foot to the balance of payments, every
 * month of section 2's city; and section 15, do the six moves the tab
 * draws come to the move the reprice makes and do its readers change
 * nothing, does a loaded city say its month is not counted yet, and do the
 * verdicts and the cover a purchase buys stand where their constants say?
 *
 * And what causes each premise (FS10), where a played city was left to reach it: section 2 reads its trade in the months its
 * bakery, shops and drivers' fuel bill stand, and its payroll against the trade balance in every year its ordered town
 * stands; section 5's jam is the roadless build's, read in every month the shops sell, its restock bound the model's own
 * Retail.STORE_COVER_MONTHS; section 8's twins buy what the model's own quotes priced and sell the bakeries' food from the
 * month the first stands, and the border prices at the two rates are read on the goods markets at one month.
 */
public class ForeignCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** What the last devaluationCity() built from its own scrapped plant, in dollars at the landed price. */
    static double scrappedPlantBuiltWith;

    /** What the model quoted the last devaluationCity()'s orders to import from the world, each quoted as it was placed, in local money at the rate the city was pinned at: the programme it must buy. */
    static double programmeQuotedImports;

    /** The first month the last devaluationCity() began with an Industrial Bakery standing (-1 if none ever did), and whether food crossed the border outward in that month. */
    static int bakeryFirstMonth;
    static boolean bakerySoldFirstMonth;

    /** The months a fixture trades before its test month: 24, the currency's settling months until XR1, kept so the fixtures are the cities they always were. */
    static final int TRADED_BEFORE = 24;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-58s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            out.printf("%-58s OK%n", label);
        }
    }

    /* ===== THE FOUNDED TOWN WITH THE FOREIGN CREWS ON (REV-FC2, 2026-11-23) =====
       Every other section here runs with the builders' price and the foreign crews off (main's note). This one turns
       them on for section 2's town, ordered whole the day the city is founded - five hundred houses, the shops, four
       depots standing at once, the coal plant, the water works and two bakeries - and asserts what FC2 makes of it under
       REV-FC2's pricing. Each order's buildings past the threshold go to the foreign crews as it is billed, at what its
       quote charged a point for them (BuildingManager.abroadOfOrder(), Construction.handAbroad()); an order whose
       buildings stand within it stays at home, whatever the queue it leaves behind. Before REV-FC2 the month's offer
       handed the crews the whole queue at home past the threshold at the curve's price: the town stood whole at month 10,
       ahead of its people, and in its first three years the crews took 208,555 points and billed 46,753 where its orders
       had been quoted 54,170 points abroad for 7,958 - the builders paid the difference. */
    static void foundedTownAbroad() throws Exception {
        out.println("\n--- and with the foreign crews on, the founded town is built abroad at the price its payer was quoted ---");
        Path root = TempDirs.create("foreigncheck-crews");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        BuildingManager.buildersShortOn = true;
        try {
            Object[][] orders = {{"House", 500L, false}, {"Convenience Store", 8L, false}, {"Small Grocery Store", 3L, false},
                    {"Construction Depot", 4L, true}, {"Coal Power Plant", 1L, false}, {"Water Treatment Plant", 1L, false},
                    {"Industrial Bakery", 2L, false}};
            double quotedPoints = 0, quotedMoney = 0, coalHomeMonths = Double.NaN, coalThreshold = Double.NaN, coalPartsHome = Double.NaN;
            long coalAbroad = -1;
            boolean tradeOn = true, placedAll = true, thresholdHeld = true;
            StringBuilder lines = new StringBuilder();
            System.setOut(quiet);
            try {
                city.run();
                city.setCashForTest(Founding.WEALTHY_CASH);
                city.getLandManager().setOwnedSqFt(30_000_000);
                for (Object[] o : orders) {
                    BuildingsTemplate t = template(city, (String) o[0]);
                    long n = (Long) o[1];
                    boolean instant = (Boolean) o[2];
                    BuildingManager bm = city.getBuildingManager();
                    Game.BuildQuote q = city.quoteBuild(t, n);
                    BuildingManager.OrderAbroad with = city.abroadOfOrder(t, n);
                    tradeOn &= with != null;
                    double each = Fitout.of(city, t, 1).points();
                    if (!instant) {
                        quotedPoints += q.abroadPoints;
                        quotedMoney += q.abroadPoints * q.abroadPricePerPoint;
                    }
                    lines.append(String.format("   %s x%d%s: %d past the threshold, %,.0f points at +%.4f, %,.4f a point (its own base %,.4f)%n",
                            o[0], n, instant ? " (instant)" : "", with == null ? 0 : with.buildings(), q.abroadPoints, q.abroadShare,
                            q.abroadPricePerPoint, bm.nonMaterialCost(Fitout.of(city, t, 1)) / Math.max(1e-9, each)));
                    // ...each order placed: the town's cash topped up to its quote where the orders before it spent it.
                    if (city.getCash() < 2 * q.total) city.setCashForTest(city.getCash() + 2 * q.total);
                    Game.BuildResult placed = city.buildStack(t, n, instant);
                    placedAll &= placed == Game.BuildResult.SUCCESS;
                    // REV-FC2, the second review: the threshold the order was quoted on is the one read once it stands.
                    if (with != null && !instant) thresholdHeld &= Math.abs(bm.thresholdMonths() - with.thresholdMonths()) <= 1e-9;
                    if (o[0].equals("Coal Power Plant")) {
                        coalAbroad = with == null ? -1 : with.buildings();
                        coalHomeMonths = bm.monthsQueued();
                        coalThreshold = bm.thresholdMonths();
                        // ...its preparation, works, bridge and deep water at home in the share its building's points are.
                        double parts = q.prepPoints + q.worksPoints + q.bridgePoints + q.deepWaterPoints;
                        coalPartsHome = with == null || !(with.stepMonths() > 0) ? 0
                                : parts * (1 - q.abroadPoints / Math.max(1e-9, each + parts)) / Math.max(1e-9, each / with.stepMonths());
                    }
                }
            } finally {
                System.setOut(out);
            }
            out.print(lines);
            assertTrue("fixture: every order of the town was placed with the foreign crews on offer", tradeOn && placedAll);
            assertTrue("fixture: ...and some of its buildings stood past the threshold", quotedPoints > 0);

            Construction c = city.getSectors().construction();
            double handedFirst = Double.NaN, billed = 0, yearBilled = 0, yearOut = 0, yearTrade = 0, worstLedger = 0;
            int townMonth = -1, ledgerMonths = 0;
            long peopleThen = 0;
            boolean othersHanded = false;
            System.setOut(quiet);
            try {
                for (int m = 1; m <= 36; m++) {
                    city.simulateMonths(1);
                    MoneyAudit.Result r = city.getLastMoneyAudit();
                    if (m == 1) handedFirst = c.getHandedAbroadThisMonth();
                    else othersHanded |= c.getHandedAbroadThisMonth() > 0;
                    billed += c.getForeignBillThisMonth();
                    if (m <= 12) { yearBilled += c.getForeignBillThisMonth(); yearOut += r.domesticOut(); yearTrade += r.tradeBalance(); }
                    // What the crews billed and what their book holds at its price, against what the town's orders were quoted
                    // for the work abroad - while no later order has handed them any.
                    if (!othersHanded) {
                        worstLedger = Math.max(worstLedger, Math.abs(billed + c.getForeignBook() * c.getForeignBookPrice() - quotedMoney) / quotedMoney);
                        ledgerMonths = m;
                    }
                    if (townMonth < 0 && city.getBuildingManager().standingWhere(t -> t.getName().equals("House")) >= 500) {
                        townMonth = m;
                        peopleThen = city.getPopulationManager().getPopulation();
                    }
                }
            } finally {
                System.setOut(out);
            }
            out.printf("   the town's orders: %,.0f points past the threshold quoted abroad for %,.2f; the first offer counted %,.0f handed%n",
                    quotedPoints, quotedMoney, handedFirst);
            out.printf("   the coal plant: %d of 1 with work past the threshold, and %,.4f months queued at home after it against a threshold of %,.4f (its other parts' share at home %,.4f)%n",
                    coalAbroad, coalHomeMonths, coalThreshold, coalPartsHome);
            out.printf("   %d months before a later order handed the crews work: billed and on the book at its price within %.2e of the quote%n",
                    ledgerMonths, worstLedger);
            out.printf("   the town's 500 houses stood whole at month %d with %,d people; its first year the crews billed %,.2f, its households' flows at home %,.2f, the trade balance %,.2f%n",
                    townMonth, peopleThen, yearBilled, yearOut, yearTrade);
            close("the town's buildings past the threshold went to the foreign crews as each order was billed, no more: the first offer counts them",
                    handedFirst, quotedPoints, 1e-9);
            assertTrue("...and what the crews billed and their book still holds at its price is what the town's payers were quoted for that work,"
                    + " to a part in a million million, month by month: the builders' cash carries no gap", ledgerMonths >= 2 && worstLedger <= 1e-12);
            assertTrue("the threshold each order was quoted on is the threshold read once it stands", thresholdHeld);
            // REV-FC2, the second review: FC2 kept the plant whole at home, 70.40 months queued after it against 20.53.
            assertTrue("the coal plant the threshold fell in was split at it: its work past the threshold abroad, and the queue at home it left"
                    + " the threshold's months of the sites, within its other parts' share at home", coalAbroad == 1
                    && coalHomeMonths >= coalThreshold - 1e-9 && coalHomeMonths <= coalThreshold + coalPartsHome + 1e-9);
            assertTrue("the town's 500 houses stand whole within three years, built partly abroad, with people in them", townMonth > 0 && peopleThen > 0);
        } finally {
            BuildingManager.buildersShortOn = false;
        }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        /*
         * FC2: THE BUILDERS' PRICE AND THE FOREIGN CREWS ARE OFF IN THIS JVM (BuildingManager.buildersShortOn, as
         * HoldersCheck and MonetaryCheck have them). Every city here is ordered its town and its programme whole on the
         * first day, a queue of years for its four depots, so since FC2 the foreign crews build it abroad within the year,
         * and the fixtures stop being what they were written as. Measured with them on: the town of section 2 stood
         * finished at month 10 with nobody in it, its first two years' payroll $677k and $366k against trade deficits of
         * $20,859k and $12,689k (the crews billed $35,333k and $9,805k), so the swamp law below was a town being bought, not
         * one paying its people, and its bakery stood two months with nothing sold abroad; and the twins of section 6 bought
         * their programme partly as the crews' work at p/E + x a point, whose p/E falls with a weaker currency and whose
         * threshold rises with it (Construction's imports $99,022k at parity, $78,545k at 1.40), the premise reading 0.8040
         * - the hinge Manufacturing and Cement sit out of it for. What FC2 puts across the edge is ForeignCrewsCheck's:
         * its import and export booked once (section 7), and the Trade tab's sold abroad still the balance of payments'
         * exports with the builders' among them (section 5).
         */
        BuildingManager.buildersShortOn = false;

        /* ================= 1. the rate is pinned ================= */
        out.println("--- phase one: the rate exists and does nothing ---");

        ForeignAccounts fresh = new ForeignAccounts();
        close("the exchange rate opens at parity", fresh.getRate(), 1.0, 1e-12);
        close("...so converting to local money changes nothing", fresh.toLocal(1234.5), 1234.5, 1e-9);
        close("...and back again likewise", fresh.toUsd(1234.5), 1234.5, 1e-9);
        assertTrue("...and a city with no history owes the world nothing",
                fresh.getReserves() == 0 && fresh.getCumulativeBalance() == 0
                        && !fresh.inDeficit());

        /* ================= 2. a city that trades ================= */
        out.println("\n--- a city with something to sell ---");

        Path root = TempDirs.create("foreigncheck");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));

        double worstSplit = 0, worstStock = 0;
        double yearDomesticOut = 0, yearTrade = 0;
        int worstMonth = 0;
        // The Trade tab's goods against the balance of payments (0.7.35).
        double worstSold = 0, worstBought = 0;
        int monthsSold = 0, monthsBought = 0;
        // ...and the households' imported fuel: PETROL's since 0.7.76, FUEL's from 0.7.62, an import with no good from 0.7.49.
        double worstFuel = 0;
        /*
         * WHAT THE BUILD MAKES TRUE, READ IN THE MONTHS IT STANDS (FS10). The footings below are identities, true of any
         * month; they mean something only in a month with trade in it, so the premise is the build's, not a count of the
         * months a played city happened to trade. The city is ordered a bakery (a seller abroad: its surplus is the
         * world's to buy), shops (buyers abroad: the shelf's goods no city producer makes), and its people buy cars and
         * burn fuel (the forecourts' PETROL, which no refinery here makes, bought the month after the bill is struck); each month the cause stands at the start,
         * the effect is counted and asserted in that month: sellerMonths/sellerSold, shopMonths/shopBought,
         * drivingMonths/drivingBought. And the households' flows against the trade balance are read in every year the
         * ordered town stands (its five hundred houses on the ground), each twelve months of it whole.
         */
        int sellerMonths = 0, sellerSold = 0, shopMonths = 0, shopBought = 0, drivingMonths = 0, drivingBought = 0;
        double blockDomesticOut = 0, blockTrade = 0;
        int blockMonths = 0, townYears = 0, townYearsSwamped = 0;

        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(template(city, "House"), 500, false);
            city.buildStack(template(city, "Convenience Store"), 8, false);
            city.buildStack(template(city, "Small Grocery Store"), 3, false);
            /*
             * THE BUILDERS' DEPOTS STAND FROM THE START (0.7.17). Since every
             * building gets the crew it can use (BuildingManager, EVERY
             * BUILDING GETS THE CREW IT CAN USE) a depot of 400 points on site
             * beside a coal plant of 120,000 gets about a fiftieth of its crew,
             * and the depots that would have multiplied the builders never
             * opened: after fifteen years one was still on site, with the coal
             * plant, the water works, a bakery and a dozen houses, the city
             * was a thousand people and its last year's trade gap $3.1bn - a
             * city that never got built, not one with something to sell. The
             * depots stand; everything the city sells and buys is still built.
             */
            city.buildStack(template(city, "Construction Depot"), 4, true);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Water Treatment Plant"), 1, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);

            for (int m = 0; m < 180; m++) {
                boolean bakeryStands = city.getBuildingManager()
                        .standingWhere(t -> t.getName().equals("Industrial Bakery")) > 0;
                boolean shopStands = city.getBuildingManager().standingWhere(
                        t -> t.getName().equals("Convenience Store") || t.getName().equals("Small Grocery Store")) > 0;
                boolean townStands = city.getBuildingManager()
                        .standingWhere(t -> t.getName().equals("House")) >= 500;
                // The drivers' bill is struck at the month's close and the forecourts buy against it the month after.
                boolean driversBurned = city.getMotoring().getFuelBill() > 0;
                city.simulateMonths(1);
                MoneyAudit.Result r = city.getLastMoneyAudit();
                // The last year's households' flows and trade balance, for
                // the swamp assertion below (0.7.7).
                if (m >= 168) { yearDomesticOut += r.domesticOut(); yearTrade += r.tradeBalance(); }

                /*
                 * THE SPLIT IS EXHAUSTIVE AND DOES NOT OVERLAP.
                 *
                 * Every dollar the audit counted crossing the edge is either
                 * domestic or foreign. Asserted in both directions, because a
                 * flow tagged into two buckets and a flow tagged into none fail
                 * this the same way and both are bugs.
                 */
                double inSplit = (r.domesticIn() + r.foreignIn()) - r.inflows;
                double outSplit = (r.domesticOut() + r.foreignOut()) - r.outflows;
                if (Math.abs(inSplit) > Math.abs(worstSplit)) worstSplit = inSplit;
                if (Math.abs(outSplit) > Math.abs(worstSplit)) worstSplit = outSplit;

                // ...and the cumulative balance is the sum of what built it.
                ForeignAccounts f = city.getForeignAccounts();
                double drift = f.getCumulativeBalance() - f.balanceFromFlows();
                if (Math.abs(drift) > Math.abs(worstStock)) {
                    worstStock = drift;
                    worstMonth = city.getMonth();
                }

                /*
                 * ...AND THE GOODS FOOT TO IT (0.7.35). The Trade tab draws the
                 * month good by good off every sector's statement (Game
                 * .getTradeByGood()) and prints SOLD ABROAD and BOUGHT ABROAD
                 * off the balance of payments: the two must be the same money,
                 * the fuel (FUEL's since 0.7.62; the railway's an import with
                 * no good before) and the households' cars included. The
                 * markets' own tally does not
                 * foot (the Trade spec's B13), which is why the books are read.
                 */
                Sectors.TradeByGood goods = city.getTradeByGood();
                if (f.getExports() > 0) monthsSold++;
                if (f.tradeImports() > 0) monthsBought++;
                worstSold = Math.max(worstSold, Math.abs(goods.sold() - f.getExports()) / Math.max(1, f.getExports()));
                worstBought = Math.max(worstBought,
                        Math.abs(goods.bought() - f.tradeImports()) / Math.max(1, f.tradeImports()));
                // ...the households' fuel the world sold them: FUEL's since
                // 0.7.62, the households among its buyers (an import with no
                // good from 0.7.49 until fuel was a good) - PETROL's since 0.7.76.
                // ...and since 0.7.83 (batch O6) bought for them by the grocers'
                // forecourts, Retail among PETROL's buyers - the month the strike
                // banked - and the households' own import nothing.
                double fuel = city.getSectors().retail().statement().bought
                        .getOrDefault(Good.PETROL, new Sector.Split()).abroad;
                if (bakeryStands) { sellerMonths++; if (f.getExports() > 0) sellerSold++; }
                if (shopStands) { shopMonths++; if (f.tradeImports() > 0) shopBought++; }
                if (driversBurned) { drivingMonths++; if (fuel > 0) drivingBought++; }
                if (townStands) {
                    blockDomesticOut += r.domesticOut();
                    blockTrade += r.tradeBalance();
                    if (++blockMonths == 12) {
                        townYears++;
                        if (blockDomesticOut > Math.abs(blockTrade)) townYearsSwamped++;
                        blockDomesticOut = 0;
                        blockTrade = 0;
                        blockMonths = 0;
                    }
                }
                Sectors.GoodTrade fuelTrade = goods.goods().get(Good.PETROL);
                double fuelBooked = fuelTrade == null ? 0 : fuelTrade.buyers().getOrDefault(Sectors.RETAIL, 0.0);
                double theirs = fuelTrade == null ? 0 : fuelTrade.buyers().getOrDefault(Sectors.HOUSEHOLDS, 0.0);
                worstFuel = Math.max(worstFuel, (Math.abs(fuelBooked - fuel) + Math.abs(theirs)
                        + Math.abs(city.getHouseholdFuelImports())) / Math.max(1, fuel));
            }
        } finally {
            System.setOut(out);
        }

        ForeignAccounts fx = city.getForeignAccounts();
        out.printf("   over 15 years: sold $%,.0fk abroad, bought $%,.0fk,"
                + " paid $%,.0fk of foreign interest%n",
                fx.getLifetimeExports(), fx.getLifetimeImports(), fx.getLifetimeInterest());
        out.printf("   cumulative balance $%,.0fk, vault $%,.0fk (%s)%n",
                fx.getCumulativeBalance(), fx.getReserves(),
                fx.inDeficit() ? "a net liability" : "no net liability");

        /*
         * THE TWO ARE NOT THE SAME NUMBER, and this fixture is the proof.
         *
         * A city that has traded for fifteen years and never once intervened in
         * the currency market has a large cumulative balance and an EMPTY
         * vault, because export earnings land with the firms that earned them,
         * not in the treasury's foreign account. That is why a country running
         * a trade surplus can still have no reserves to defend itself with, and
         * it is the distinction the old single field could not express.
         *
         * SINCE 2026-09-21 THE FOUNDERS INTERVENE ONCE, on day one: a new city
         * opens with the founders' dollars - US$1B then, US$25M since 0.7.10 -
         * bought at the opening rate (Game's THE FOUNDING RESERVE), booked as
         * the purchase it is. So this city has intervened, exactly once, and
         * the property is asserted in the form that still means something:
         * the vault holds precisely the dollars the treasury bought and not
         * one cent of fifteen years of trade. Had the founding set the stock
         * without a purchase, a city that never bought anything would hold
         * them abroad and this would be false in both forms.
         *
         * AND SINCE 0.7.2 THE CENTRAL BANK SPENDS IT, which is what it is for
         * (ForeignAccounts, A DEFENCE THAT SPENDS): a month the currency is
         * pushed weaker on a deficit, the vault's dollars are sold against it.
         * This fixture's fifteen years spent most of the founders' billion, and
         * since 0.7.10 spend all of their US$25M - the measurement batch D was
         * asked for, printed here - so the two lines were restated, not
         * loosened: the vault is the founders' dollars less exactly what the
         * defence sold, and the intervention record is the day-one purchase
         * less exactly what those sales fetched. Still not one cent of
         * fifteen years of trade in either.
         */
        CentralBank books = city.getCentralBank();
        out.printf("   the defence sold US$%,.0fk of the founders' US$%,.0fk over the fifteen years%n",
                fx.getDefenceUsdLifetime(), Game.FOUNDING_RESERVE_USD);
        // XR4: the vault earns each bank's rate and keeps it (ForeignAccounts, THE VAULT EARNS): the interest is the one booked term more, in US$ and not a purchase.
        close("a city that never intervened holds its founders' dollars, less the defence's",
                fx.getReservesUsd(), Game.FOUNDING_RESERVE_USD + fx.getVaultInterestUsdLifetime() - fx.getDefenceUsdLifetime(), 1e-6);
        close("...and its record is the day-one purchase, less what the defence fetched",
                fx.getLifetimeIntervention(),
                Game.FOUNDING_RESERVE_USD * ForeignAccounts.OPENING_RATE - books.vaultSpent(), 1e-6);
        assertTrue("...however much it has traded",
                Math.abs(fx.getCumulativeBalance()) > 1);
        assertTrue("...so it has cover from the start, as they meant",
                fx.importCover() > 0);

        assertTrue("the fixture actually traded with anybody at all",
                fx.getLifetimeExports() > 0 || fx.getLifetimeImports() > 0);
        assertTrue("...and imported, which every city does",
                fx.getLifetimeImports() > 0);

        close("every dollar crossing the edge is domestic OR foreign, never both",
                worstSplit, 0, .005);
        close("...and the reserve is exactly the flows that built it",
                worstStock, 0, .005);
        out.printf("   worst split error $%.6fk; worst stock drift $%.6fk (month %d)%n",
                worstSplit, worstStock, worstMonth);

        out.printf("   the goods: sold abroad in %d of 180 months, bought in %d; worst footing %.2e sold, %.2e bought%n",
                monthsSold, monthsBought, worstSold, worstBought);
        out.printf("   the cause standing: a bakery for %d months, sold abroad in %d; a shop for %d, bought abroad in %d;"
                + " drivers' fuel struck for %d, the forecourts bought it abroad in %d%n",
                sellerMonths, sellerSold, shopMonths, shopBought, drivingMonths, drivingBought);
        assertTrue("fixture: the city sold abroad and bought abroad, month after month",
                sellerMonths > 0 && shopMonths > 0 && sellerSold == sellerMonths && shopBought == shopMonths);
        close("the goods the businesses sold abroad are the month's exports, every month",
                worstSold, 0, 1e-9);
        close("...and what they bought, with the fuel and the households' cars, its imports",
                worstBought, 0, 1e-9);
        assertTrue("fixture: the city's drivers' fuel was bought abroad, month after month",
                drivingMonths > 0 && drivingBought == drivingMonths);
        close("the drivers' imported fuel is PETROL's (FUEL's until 0.7.76), the forecourts among its buyers and the households"
                + " not (0.7.83; the households until then)", worstFuel, 0, 1e-9);

        /*
         * WAGES ARE NOT IMPORTS, which is the whole reason for the split.
         *
         * Before it, everything leaving the audited pools looked alike. A city's
         * payroll dwarfs its import bill, so a balance of payments drawn on the
         * old boundary would have reported every city on earth as catastrophically
         * in deficit, on the strength of paying its own people.
         */
        MoneyAudit.Result last = city.getLastMoneyAudit();
        assertTrue("household flows are counted, but not as trade",
                last.domesticOut() > 0);
        /*
         * ...AND LARGE ENOUGH THAT COUNTING THEM AS TRADE WOULD SWAMP THE
         * BALANCE, which is the claim the paragraph above actually makes and
         * the only form of it that is a law.
         *
         * This asserted "wages are bigger than the import bill", and that has
         * now been overtaken twice by things that are not wrong. First the
         * sectors' own money going abroad for the world's rate
         * (OutwardInvestment, 2026-09-10), which a small city with a large
         * treasury can move faster than it pays people, and is right to. Then
         * the ninth sector (2026-09-13), which buys steel - a city whose
         * largest industry imports its raw material can perfectly well import
         * more than it pays in wages, and half the industrial world does.
         *
         * What is a law is the thing the split exists for: the payroll is big
         * against the TRADE BALANCE, so a balance of payments drawn on the old
         * boundary would have been a number about wages wearing a trade
         * balance's name. Measured here it is two orders of magnitude bigger.
         */
        /*
         * ...OVER THE LAST YEAR, not the last month, since 0.7.7: the 0.7.7
         * city's final month carried a one-off shipment - $14,711k of
         * imports against $1,500-2,900k in each of the thirty months before
         * it - and a law about the size of a payroll against a trade balance
         * is not a claim about one delivery. Every one of those thirty months
         * held it on its own; the year holds it whole.
         */
        out.printf("   the last year: $%,.0fk left the pools for households against a trade balance of $%,.0fk%n",
                yearDomesticOut, yearTrade);
        // FS10: and in every year the ordered town stood, not the last year picked: each twelve months of it holds the law.
        out.printf("   %d years of the town standing, the payroll the larger against the trade balance in %d%n",
                townYears, townYearsSwamped);
        assertTrue("...and large enough that counting them as trade would swamp the balance",
                townYears > 0 && townYearsSwamped == townYears);

        /* ================= 3. across a reload ================= */
        out.println("\n--- and it survives a reload ---");

        /* Something in the vault too, so the reload check covers both halves. */
        fx.buyReserves(2_500);
        double balanceBefore = fx.getCumulativeBalance();
        double vaultBefore = fx.getReserves();
        double lifetimeBefore = fx.getLifetimeExports();
        double coverBefore = fx.monthlyImports();

        System.setOut(quiet);
        Game reloaded;
        try {
            city.saveGame(3, "the trading city");
            reloaded = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            reloaded.run();
            reloaded.loadGameSave(3);
        } finally {
            System.setOut(out);
        }

        ForeignAccounts back = reloaded.getForeignAccounts();
        assertTrue("the fixture's position is actually worth carrying",
                Math.abs(balanceBefore) > 1);
        close("the cumulative balance reloads exactly",
                back.getCumulativeBalance(), balanceBefore, .005);
        close("...and the vault, which is a different number",
                back.getReserves(), vaultBefore, .005);
        close("...in the dollars it is held in, exactly",
                back.getReservesUsd(), fx.getReservesUsd(), 1e-9);
        assertTrue("...and they really are different",
                Math.abs(balanceBefore - vaultBefore) > 1);
        close("...and the trade record with it", back.getLifetimeExports(), lifetimeBefore, .005);
        close("...and the import bill the cover is measured against",
                back.monthlyImports(), coverBefore, .005);
        close("...and the exchange rate", back.getRate(), fx.getRate(), 1e-12);

        /*
         * AND THE THREE THAT LOOK DERIVED.
         *
         * openness, the pressure and the absorption are all restruck at the end
         * of a month, so a city loaded on the FIRST of one has nothing to
         * restrike them from. Left out of the save, the trade panel opened at 0%
         * pressure on a city running a chronic deficit and said nothing at all
         * was pushing the rate that was about to move.
         *
         * Guarded by an assertion that the fixture's own figures are non-zero,
         * because three fields that reload as 0 from 0 prove nothing.
         */
        assertTrue("the fixture has an openness worth carrying", fx.getOpenness() > 0);
        close("openness survives the reload", back.getOpenness(), fx.getOpenness(), 1e-9);
        close("...and the absorption",
                back.getLastAbsorption(), fx.getLastAbsorption(), 1e-9);
        /*
         * THE FLOAT (XR1). (b) replaces "...and the pressure reading with it": section 5's
         * XR1 row retires "RATE_PULL's push" and with it the pressure, and slot 12 of the
         * save (written as 0, read by nobody). The new lines are new in XR1: the trend,
         * the real gap's level reached, the market's
         * swing, the month's move and the draws the market has taken are all carried.
         * The city is seeded at founding and has repriced every month since, so each of
         * these is something in the fixture first - three fields that reload as 0 from
         * 0 prove nothing.
         */
        assertTrue("the fixture's float has a trend, a gap reached, a market, a move and draws worth carrying",
                fx.getParityTrend() != 1 && fx.getGapReached() != 0 && fx.getMarket() != 0
                        && fx.getLastMove() != 0 && fx.getMarketDraws() > 0 && fx.isMarketSeeded());
        close("parity's trend survives the reload", back.getParityTrend(), fx.getParityTrend(), 1e-12);
        close("...and the real gap's level reached", back.getGapReached(), fx.getGapReached(), 1e-12);
        close("...and the market's swing", back.getMarket(), fx.getMarket(), 1e-12);
        close("...and the month's move", back.getLastMove(), fx.getLastMove(), 1e-12);
        close("...and the draws the market has taken, so the path goes on", back.getMarketDraws(), fx.getMarketDraws(), 0);

        /* ================= 4. nothing behaves differently ================= */
        out.println("\n--- and phase one changed nothing about the city ---");

        /*
         * The promise of an accounting-only pass is that it is accounting only.
         * Nothing reads the rate, nothing spends the reserve, and no decision
         * anywhere consults either - so a city run twice from the same seed with
         * the accounts watching must come out identical to one where they are
         * simply never asked.
         *
         * Asserted as DETERMINISM here rather than against the old build, which
         * no longer exists to compare with: if the foreign accounts had reached
         * into the simulation, they would have to have reached through some
         * state, and two runs would diverge.
         */
        Path twin = TempDirs.create("foreigncheck-twin");
        long popA, popB;
        double cashA, cashB;
        System.setOut(quiet);
        try {
            popA = run(twin.resolve("a"));
            cashA = lastCash;
            popB = run(twin.resolve("b"));
            cashB = lastCash;
        } finally {
            System.setOut(out);
        }
        out.printf("   two identical cities: %,d people and $%,.2fk against %,d and $%,.2fk%n",
                popA, cashA, popB, cashB);
        assertTrue("two runs of the same city agree on its population", popA == popB);
        close("...and on its treasury, to the cent", cashA, cashB, 1e-6);

        /* ============ 5. every unit that leaves the shelf is paid for ============ */
        out.println("\n--- and the shops are paid for what they hand over ---");

        /*
         * THE REGRESSION THIS FILE EXISTS FOR, after the balance of payments.
         *
         * The utilisation ratios - power, water, roads, sickness, staffing -
         * used to be applied to the shops' REVENUE and not to the UNITS they
         * sold:
         *
         *     productsSold  = min(demand, inventory);
         *     grossRevenue  = productsSold * price * energy * water * road
         *                     * health * fill;
         *
         * So a shop at 35% road throughput handed over every basket and was paid
         * for a third of them. The units were not lost to a leak - they were
         * bought, they left inventory, and the shops restocked to replace them.
         * The city imported food, gave most of it away, and imported more.
         *
         * Measured over 140 months before the fix: 419,779 units sold and
         * 117,706 paid for. SEVENTY-TWO PERCENT given away. It was invisible
         * while imports were cheap and constant, and became the largest item in
         * the balance of payments the moment the exchange rate started moving -
         * the reason a city of a quarter of a million could post a negative GDP.
         *
         * Run in a CONGESTED city on purpose. With every ratio at 1.0 the old
         * code and the new agree exactly, so a fixture that is not short of
         * something proves nothing at all.
         */
        Path shelfRoot = TempDirs.create("foreigncheck-shelf");
        Game jammed = new Game(new GameFiles(shelfRoot.resolve("data"), shelfRoot.resolve("no-legacy")));

        double soldUnits = 0, paidUnits = 0, boughtUnits = 0, soldKg = 0;
        double worstRatio = 1;
        /*
         * THE SHORTAGE IS THE BUILD'S, READ IN THE MONTHS IT BINDS (FS10). The town has no roads, so the road ratio the
         * shops' baskets move at (Sector.getRoadRatio(), 1 when nothing binds) falls below 1 as its people arrive:
         * each month the shops sell, the sale is asserted to have been made under the jam, sellingMonths against
         * jammedMonths, rather than a worst ratio over the run found below some figure. And the restock's bound is the
         * model's own: the shelf is topped up to STORE_COVER_MONTHS of what the month sold, so everything bought is
         * either sold or on that shelf - lastMonthKg and lastBasketKg (a whole basket is the grain it is filled in).
         */
        int sellingMonths = 0, jammedMonths = 0;
        double lastMonthKg = 0, lastBasketKg = 0;

        System.setOut(quiet);
        try {
            jammed.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            jammed.setCashForTest(Founding.WEALTHY_CASH);
            jammed.getForeignAccounts().pinRate(1.0);
            jammed.getLandManager().setOwnedSqFt(40_000_000);
            // Houses and shops, and deliberately NO roads - the whole point is a
            // city that cannot move its goods.
            jammed.buildStack(template(jammed, "House"), 600, false);
            jammed.buildStack(template(jammed, "Convenience Store"), 10, false);
            jammed.buildStack(template(jammed, "Construction Depot"), 4, false);
            jammed.buildStack(template(jammed, "Coal Power Plant"), 1, false);
            jammed.buildStack(template(jammed, "Water Treatment Plant"), 1, false);

            ham.citybuildersim.sectors.Retail shops = jammed.getSectors().retail();
            for (int m = 0; m < 120; m++) {
                jammed.simulateMonths(1);
                double sold = shops.getProductsSold();
                /*
                 * THE UNITS THE LEDGER HOLDS, not the takings divided by
                 * today's price. Since scarcity started lifting the shelf
                 * price, the live price is the one set AFTER this month's
                 * sale was booked, and dividing by it reported a hole in an
                 * identity that was still perfectly true. Since the sector
                 * template the sale is a Trade in the month's ledger, and
                 * the ledger carries the units it was paid for.
                 */
                double paid = shops.pending().unitsSold.getOrDefault(Good.GROCERIES, 0.0);
                soldUnits += sold;
                paidUnits += paid;
                /*
                  * TWO UNITS, AND THE RATIO BELOW NEEDS THEM TO BE ONE.
                  *
                  * What the shops BUY is kilograms of thirteen goods; what
                  * they SELL is person-months of groceries, and one of those
                  * is fifty of the other. Comparing them straight reported a
                  * bought/sold ratio of 60 and read as the shops importing
                  * wildly more than they sold - which was the shelf being
                  * weighed in kilos against a till counting customers, not a
                  * balance-of-payments problem. So the sale is converted to
                  * kilograms at the basket the shops were actually stocking
                  * that month.
                  */
                 double basketKg = 0;
                 for (Good fg : ham.citybuildersim.sectors.Retail.SHELF) {
                     Sector.Input food = shops.input(fg);
                     boughtUnits += food.boughtLocal + food.imported;
                     basketKg += shops.kgPerHead(fg);
                 }
                 soldKg += sold * basketKg;
                lastMonthKg = sold * basketKg;
                lastBasketKg = basketKg;
                if (sold > 0) {
                    sellingMonths++;
                    if (shops.getRoadRatio() < 1) jammedMonths++;
                }
                worstRatio = Math.min(worstRatio, shops.getRoadRatio());
            }
        } finally {
            System.setOut(out);
        }

        out.printf("   a city at %.0f%% road throughput over ten years, the jam on the roads in %d of the %d months the shops sold:%n",
                worstRatio * 100, jammedMonths, sellingMonths);
        out.printf("   bought %,.0f units, sold %,.0f, was paid for %,.0f%n",
                boughtUnits, soldUnits, paidUnits);

        assertTrue("the fixture is genuinely short of something",
                sellingMonths > 0 && jammedMonths == sellingMonths);
        assertTrue("...and the shops actually traded", soldUnits > 0);

        close("every unit that leaves the shelf is paid for",
                soldUnits - paidUnits, 0, Math.max(1, soldUnits * 1e-6));

        /*
         * ...and the consequence that matters for the balance of payments: the
         * shops cannot be buying wildly more than they sell, month after month.
         * Some accumulation is legitimate - a shelf is stock - but it is bounded
         * by the restock target, not proportional to everything sold.
         */
        out.printf("   bought/sold ratio %.3f, both in kilograms%n",
                boughtUnits / Math.max(1, soldKg));
        out.printf("   bought less sold %,.0f kg against the shelf's bound %,.0f kg (%.1f months of the last month's sale)%n",
                boughtUnits - soldKg, ham.citybuildersim.sectors.Retail.STORE_COVER_MONTHS * lastMonthKg + lastBasketKg,
                ham.citybuildersim.sectors.Retail.STORE_COVER_MONTHS);
        assertTrue("...so the shops are not importing to replace goods nobody bought",
                boughtUnits - soldKg <= ham.citybuildersim.sectors.Retail.STORE_COVER_MONTHS * lastMonthKg + lastBasketKg);
        assertTrue("...nor selling what they never bought", boughtUnits >= soldKg);

        /* ============ 5b. reserves you sell are reserves you no longer have ============ */
        out.println("\n--- and a reserve sold is a reserve gone ---");

        /*
         * THE BUG JERUS FOUND BY PLAYING: "i can go to the tab and sell my
         * reserves... and it builds back up?"
         *
         * It did. An intervention moved the stock in TWO places for the same
         * transaction - directly in buyReserves()/sellReserves(), and again in
         * takeMonth(), which adds the whole financial account to the stock. The
         * two cancelled for a purchase, so buying reserves cost real cash and
         * built nothing; and they COMPOUNDED for a sale, so selling raised cash
         * and left the stock untouched. A player could sell the same reserves
         * every month for ever, which is a money printer.
         *
         * The fix is the textbook treatment rather than a patch. A balance of
         * payments reads
         *
         *     current + capital + financial account = change in reserve assets
         *
         * so reserve transactions are the FINANCING item that settles the
         * balance, not a component of it. Scope.RESERVE keeps them foreign -
         * the money really does cross the edge, and the domestic/foreign split
         * has to stay exhaustive - and out of financialAccount(), so takeMonth()
         * leaves the stock alone and the direct effect stands by itself.
         */
        ForeignAccounts vault = new ForeignAccounts();

        vault.startMonth();
        vault.buyReserves(10_000);
        vault.takeMonth(intervention(0, vault.getBoughtThisMonth()), 50_000);
        close("buying reserves actually buys reserves", vault.getReserves(), 10_000, 1e-9);

        vault.startMonth();
        double soldNow = vault.sellReserves(4_000);
        vault.takeMonth(intervention(vault.getSoldThisMonth(), 0), 50_000);
        close("...and selling them spends them", vault.getReserves(), 6_000, 1e-9);
        close("...for exactly what was asked", soldNow, 4_000, 1e-9);

        /*
         * AND THE STOCK RUNS OUT, which is the half that makes the screen a
         * decision. Sell a thousand a month out of six thousand and the seventh
         * month sells nothing - the treasury has to find the money somewhere
         * that has it: taxes, a domestic bond, or borrowing abroad.
         */
        double raised = 0;
        int monthsItLasted = 0;
        for (int m = 0; m < 24; m++) {
            vault.startMonth();
            double got = vault.sellReserves(1_000);
            vault.takeMonth(intervention(vault.getSoldThisMonth(), 0), 50_000);
            raised += got;
            if (got > 0) monthsItLasted++;
        }
        out.printf("   $6,000 of reserves, sold $1,000 a month: raised $%,.0f over %d months%n",
                raised, monthsItLasted);
        close("a reserve stock cannot be sold twice", raised, 6_000, 1e-9);
        close("...and what is left is nothing", vault.getReserves(), 0, 1e-9);
        assertTrue("...and it ran out when it should have", monthsItLasted == 6);

        /* Asking for more than there is sells what there is, and no more. */
        vault.buyReserves(2_500);
        vault.startMonth();
        double greedy = vault.sellReserves(999_999);
        close("asking for more than the city holds sells what it holds",
                greedy, 2_500, 1e-9);
        close("...and never lends the difference into existence",
                vault.getReserves(), 0, 1e-9);
        close("...and a city with nothing sells nothing",
                vault.sellReserves(1_000), 0, 1e-9);
        assertTrue("...and the stock never goes negative through selling",
                vault.getReserves() >= 0);

        /*
         * AND THE BUFFER IS NOW A THING YOU HAVE TO BUILD.
         *
         * absorption() damps the pressure reaching the exchange rate in
         * proportion to import cover, and cover is measured against the vault.
         * While the vault and the cumulative balance were one number, every
         * trading city had thousands of months of cover for free - the mainline
         * playtest read 43,892 - so absorption was permanently maximal and the
         * whole mechanism did nothing anybody could influence.
         *
         * Split, a treasury that has never bought foreign money has none, and
         * absorbs nothing. That is not a nerf; it is what a reserve buffer IS.
         * Building one now competes with building a school out of the same
         * dollar, which is the decision the mechanic was always meant to be.
         */
        ForeignAccounts bare = new ForeignAccounts();
        for (int m = 0; m < 30; m++) bare.takeMonth(month(2_000, 4_000), 20_000);
        close("a treasury that never bought reserves absorbs nothing",
                bare.absorption(), 0, 1e-9);
        assertTrue("...however long it has been trading",
                Math.abs(bare.getCumulativeBalance()) > 1_000);

        bare.buyReserves(bare.monthlyImports() * ForeignAccounts.COMFORTABLE_COVER);
        assertTrue("...and buying a comfortable buffer is what earns the damping",
                bare.absorption() > .8 * ForeignAccounts.MAX_ABSORPTION);

        /* ============ 6. the rate is bounded, and moves the right way ============ */
        out.println("\n--- and the currency moves on the balance of payments ---");

        /*
         * DIRECTION FIRST, because it is the half a sign error hides in.
         *
         * The rate is quoted local-per-USD, so a WEAKER currency is a BIGGER
         * number. A city that keeps buying more than it sells has to bid more of
         * its own money for each foreign dollar, so a sustained deficit must push
         * the rate UP. A surplus pushes it down. Anyone reading the field name
         * alone gets this backwards half the time, which is exactly why it is
         * asserted rather than reasoned about.
         *
         * Driven straight at ForeignAccounts with synthetic months rather than
         * through a city, because a city has a hundred other reasons for its
         * rate to move and none of them are the thing under test.
         */
        // RESTATED FOR XR1 (spec 3.3): the instrument is the balance's level
        // (getBalanceReached(), positive weaker) in a quiet market, not the pressure. The
        // vault's cover is a force of its own now - an empty one costs the D$ RISK_PREMIUM,
        // more than a surplus of this size strengthens it - so each city holds a vault past
        // THIN_COVER, its purchase the fixture's set-up that the rate forgets (forgetDealing()),
        // and the balance is the only force under test.
        ForeignAccounts weak = new ForeignAccounts();
        weak.buyReserves(10_000);
        weak.forgetDealing();
        for (int m = 0; m < 240; m++) {
            weak.takeMonth(month(400, 1_000), 6_000);   // sells 400, buys 1,000
            weak.repriceCurrency();
        }
        out.printf("   240 months of deficit: rate %.4f (balance level %+.3f)%n",
                weak.getRate(), weak.getBalanceReached());
        assertTrue("a sustained deficit weakens the currency", weak.getRate() > 1.0);
        /*
         * AND THE SIGN, which is the half of this a reader gets wrong.
         *
         * The balance's level is positive when the currency should weaken - the
         * rate is local-per-USD, a bigger number a weaker currency - while the
         * current account it is built from is negative in a deficit. The minus
         * sign that turns one into the other lives inside balanceTarget(), and
         * this is the assertion that says it is still there. Written the other
         * way round first, and it failed.
         */
        // (a) measured the new way, the label as it was: the push that did it is the balance's level.
        assertTrue("...and the pressure that did it reads as depreciation pressure", weak.getBalanceReached() > 0);

        ForeignAccounts strong = new ForeignAccounts();
        strong.buyReserves(10_000);
        strong.forgetDealing();
        for (int m = 0; m < 240; m++) {
            strong.takeMonth(month(1_000, 400), 6_000);
            strong.repriceCurrency();
        }
        out.printf("   240 months of surplus: rate %.4f (balance level %+.3f)%n",
                strong.getRate(), strong.getBalanceReached());
        assertTrue("a sustained surplus strengthens it", strong.getRate() < 1.0);
        assertTrue("...and reads as appreciation pressure", strong.getBalanceReached() < 0);

        /*
         * AND IT CANNOT RUN AWAY. Two thousand months of the most lopsided trade
         * the model can express, in both directions, with the rate checked every
         * single month rather than only at the end - a rate that goes to
         * infinity and comes back would pass an end-state check.
         */
        ForeignAccounts runaway = new ForeignAccounts();
        boolean bounded = true, finite = true;
        for (int m = 0; m < 2_000; m++) {
            runaway.takeMonth(m % 400 < 200 ? month(10, 50_000) : month(50_000, 10), 60_000);
            runaway.repriceCurrency();
            double r = runaway.getRate();
            if (Double.isNaN(r) || Double.isInfinite(r)) finite = false;
            if (r < ForeignAccounts.MIN_RATE - 1e-9 || r > ForeignAccounts.MAX_RATE + 1e-9) {
                bounded = false;
            }
        }
        out.printf("   2,000 months of violent swings: rate %.4f%n", runaway.getRate());
        assertTrue("the rate stays a number", finite);
        assertTrue("...and inside its bounds, every month of the way", bounded);

        /* AND A PINNED RATE IS PINNED. */
        ForeignAccounts held = new ForeignAccounts();
        held.pinRate(1.00);
        for (int m = 0; m < 120; m++) {
            held.takeMonth(month(100, 9_000), 6_000);
            held.repriceCurrency();
        }
        assertTrue("a pinned rate says it is pinned", held.isPinned());
        close("...and does not move, however bad the deficit", held.getRate(), 1.00, 1e-12);

        /* ================= 7. and it comes home ================= */
        out.println("\n--- and a currency that has wandered comes back ---");

        /*
         * THE PARITY ANCHOR, and the bug it was written for.
         *
         * The pressure signal is a RATIO of two local-currency figures - the
         * current account over the trade volume - and both scale with the rate
         * identically. Moving the rate therefore does not move the number that
         * moves the rate. It only bites through volumes, and in a city whose
         * exports are mines selling whatever they dig at the world price, the
         * volumes barely answer. The first floating playtest ran the currency
         * 4x into its floor over 333 years and shut 8 of 34 mines on the way.
         *
         * So the same basket costing the same abroad pulls the rate home. Tested
         * by driving it away and then taking the pressure off: the deficit stops,
         * nothing else changes, and the rate has to return on its own.
         */
        ForeignAccounts wandered = new ForeignAccounts();
        for (int m = 0; m < 240; m++) {
            wandered.takeMonth(month(200, 4_000), 6_000);
            wandered.repriceCurrency();
        }
        double displaced = wandered.getRate();
        assertTrue("the fixture actually moved the rate somewhere", displaced > 1.05);
        // XR1: an empty vault costs the D$ RISK_PREMIUM for good, and the way home is
        // measured for a city that has rebuilt one - the premise, that a displaced rate
        // comes home when the pressure comes off, is the old one; its anchor is parity's
        // trend now (spec 3.2) - its purchase the fixture's set-up that the rate forgets.
        wandered.buyReserves(wandered.monthlyImports() * ForeignAccounts.COMFORTABLE_COVER * 2);
        wandered.forgetDealing();

        for (int m = 0; m < 600; m++) {
            wandered.takeMonth(month(2_000, 2_000), 6_000);   // trade in balance
            wandered.repriceCurrency();
        }
        out.printf("   %.4f displaced, %.4f after 50 years of balanced trade%n",
                displaced, wandered.getRate());
        assertTrue("balanced trade brings the rate back toward parity",
                wandered.getRate() < displaced);
        assertTrue("...and most of the way home",
                Math.abs(wandered.deviationFromParity()) < Math.abs(displaced - 1) * .25);

        /* ========== 8. a devaluation improves the current account ========== */
        out.println("\n--- and a cheaper currency sells more than it buys ---");

        /*
         * MARSHALL-LERNER, which is the whole reason a floating rate is worth
         * having: a devaluation only fixes a deficit if the two elasticities
         * together beat one. If they do not, the weaker currency makes the same
         * imports dearer without buying fewer of them and the deficit gets
         * WORSE - which is a real outcome, and one this model is allowed to
         * produce, but it must be measured rather than assumed.
         *
         * Two identical cities, one pinned at parity and one pinned 40% weaker,
         * played the same way. Pinned rather than floating so the rate is the
         * only difference between them; a floating pair would each find their
         * own rate and the comparison would measure nothing.
         */
        Path ml = TempDirs.create("foreigncheck-ml");
        double lifeCaPar, lifeCaWeak, lifeImpPar, lifeImpWeak, lifeExpPar, lifeExpWeak;
        double salvagePar, salvageWeak;
        double quotedPar, quotedWeak;
        int bakeryFirstPar, bakeryFirstWeak;
        boolean bakerySoldPar, bakerySoldWeak;
        double[] foodPar, foodWeak;
        System.setOut(quiet);
        try {
            foodPar = new double[2];
            ForeignAccounts par = devaluationCity(ml.resolve("par"), 1.00, foodPar).getForeignAccounts();
            lifeImpPar = par.getLifetimeImports();
            salvagePar = scrappedPlantBuiltWith;
            quotedPar = programmeQuotedImports;
            bakeryFirstPar = bakeryFirstMonth;
            bakerySoldPar = bakerySoldFirstMonth;
            lifeExpPar = par.getLifetimeExports();
            lifeCaPar = lifeExpPar - lifeImpPar - par.getLifetimeInterest();

            foodWeak = new double[2];
            ForeignAccounts dev = devaluationCity(ml.resolve("dev"), 1.40, foodWeak).getForeignAccounts();
            lifeImpWeak = dev.getLifetimeImports();
            salvageWeak = scrappedPlantBuiltWith;
            quotedWeak = programmeQuotedImports;
            bakeryFirstWeak = bakeryFirstMonth;
            bakerySoldWeak = bakerySoldFirstMonth;
            lifeExpWeak = dev.getLifetimeExports();
            lifeCaWeak = lifeExpWeak - lifeImpWeak - dev.getLifetimeInterest();
        } finally {
            System.setOut(out);
        }

        /*
         * MEASURED OVER THE RUN, NOT AT THE END OF IT.
         *
         * The trailing month is the wrong instrument here and it took a probe to
         * see why: this fixture peaks around 6,000 people and then declines, and
         * the two cities reach that peak in different years. Read at month 180
         * they are compared at different points on their own curves, and the
         * trailing import bill says more about which side of the peak each one
         * is on than about what its currency is worth.
         *
         * The cumulative current account has no such problem. It is every month
         * of the run added up, and it is the thing a devaluation is supposed to
         * fix.
         */
        out.printf("   at parity:  %,.0fk out, %,.0fk in, trade balance %,.0fk"
                + " (current account $%,.0fk)%n",
                lifeImpPar, lifeExpPar, lifeExpPar - lifeImpPar, lifeCaPar);
        out.printf("   40%% weaker: %,.0fk out, %,.0fk in, trade balance %,.0fk"
                + " (current account $%,.0fk)%n",
                lifeImpWeak, lifeExpWeak, lifeExpWeak - lifeImpWeak, lifeCaWeak);

        /*
         * ON THE TRADE BALANCE, AND NOT ON THE IMPORT BILL ALONE.
         *
         * Marshall-Lerner is a statement about the BALANCE: a devaluation helps
         * if the two elasticities together beat one, and the export side is
         * half of "together". This asserted the import half on its own, which
         * is a stronger claim than the condition makes and one this city stopped
         * satisfying on 2026-09-09.
         *
         * Measured, at 180 months: the weaker city imports 1,376k against
         * 1,344k - 2.4% MORE - and exports 5,545k against 3,813k, 45% more. The
         * balance goes from 2,469k to 4,169k, up 69%. The condition holds
         * comfortably; it just does not hold through the import line alone, and
         * it never had to.
         *
         * The import figure is also the wrong instrument in this fixture for a
         * second reason worth writing down: both cities stop importing entirely
         * around month 61, once import substitution takes hold, so the lifetime
         * import bill is a fact about the first five years of two cities that
         * grew at slightly different speeds rather than about what their money
         * is worth.
         *
         * AND NOT ON THE CURRENT ACCOUNT EITHER. That subtracts foreign
         * interest, and a foreign coupon is denominated abroad - so a 40%
         * weaker currency makes the same coupon 40% dearer in local money
         * whatever the trade does. On this pair the interest is roughly $80M
         * against a trade balance in the thousands, so the current account
         * measures the revaluation and nothing else. That is a real effect and
         * ForeignDebtCheck is where it belongs; it is not an elasticity.
         */
        /*
         * AND IN THE WORLD'S MONEY, NOT THE CITY'S (2026-09-10).
         *
         * This city is a price-taker at both ends - ore, steel, food and,
         * since the material unit was repriced, its building materials are
         * all priced abroad in dollars - so the only thing a devaluation can
         * change is VOLUMES, and volumes are what the balance in dollars
         * measures. The balance in local money measures volumes times the
         * rate, and this fixture's import side is a fixed public-works
         * programme: a power plant, a water plant and forty roads, about
         * $900M of material that gets bought whatever it costs. Forty percent
         * dearer, in local money, is forty percent more import bill, and no
         * elasticity in the world moves an order the fixture placed on
         * month one. Measured: 1,047,035k out at parity against 1,483,908k
         * weaker (x1.42), against 25,926k and 166,424k of exports.
         *
         * In dollars the same figures are $1,047M against $1,060M out - the
         * weaker city built a little more - and $26M against $119M in. The
         * balance improves by $80M, and it is the exports doing it, which is
         * the claim.
         */
        double usdBalancePar  = (lifeExpPar - lifeImpPar) / 1.00;
        double usdBalanceWeak = (lifeExpWeak - lifeImpWeak) / 1.40;
        out.printf("   in dollars: balance $%,.0fk at parity, $%,.0fk 40%% weaker%n",
                usdBalancePar, usdBalanceWeak);
        /*
         * MEASURED, NOT ASSERTED, since 2026-09-11 - the outcome this comment
         * always said the model was allowed to produce, it now produces.
         *
         * Since the crews draw material as they build, this fixture's order
         * - five hundred houses and the rest, nine years of work for its
         * builders - is a nine-year boom in building material, and the
         * seventh sector does what a materials industry does in a boom: it
         * builds plants against the order book, six of them, and when the
         * queue empties they export at the floor for the rest of the run.
         * That is nine tenths of both cities' exports now. The weaker city
         * pays forty percent more local money for the same programme, has
         * that much less for everything else, grows slower - 7,100 people
         * against 7,500 at the end - gets its plants up a year later, and
         * exports LESS in dollars: $630M against $663M, on the same $1,030M
         * of imports. Given twice the land it builds nine plants to the
         * parity city's ten and the gap is wider. A devaluation that makes
         * a fixed import programme dearer in a city whose export industry is
         * built by that city's own slower growth is the case the theorem
         * warns about, and the model finds it on its own.
         *
         * What the fixture can still assert: that the programme costs the
         * same in the world's money whatever the currency does, which is
         * the premise of the whole comparison, and that the mechanical half
         * below holds. The elasticity itself is printed, food separately -
         * the good the rate can move without a boom behind it - for whoever
         * next changes what this city grows.
         */
        /*
         * ...WHEREVER ITS MATERIAL CAME FROM (0.7.8). A failing sector's plant
         * is sold to the builders for its material now, and the crews build
         * from that stock before they buy - so part of the programme can come
         * out of the city's own scrapped shops and plants instead of from
         * abroad, and how much depends on how much each city happened to
         * scrap. That is the rule change reaching this premise, one step along
         * the chain from the three sectors held out below. Measured on the
         * build that introduced it: the parity city built 3,743 units from
         * scrapped plant and the weaker one 524, Construction imported
         * $815,886k against $848,928k, and the import bill alone read 1.0607.
         * The programme is the same programme; counted whole - its imports,
         * plus what it built from scrapped plant at what that material would
         * have cost to land - it reads 0.9945 (with the sale switched off in
         * a probe, 1.0034).
         */
        double usdImpPar = lifeImpPar / 1.00 + salvagePar, usdImpWeak = lifeImpWeak / 1.40 + salvageWeak;
        out.printf("   food, in dollars: out $%,.0fk in $%,.0fk at parity; out $%,.0fk in $%,.0fk weaker%n",
                foodPar[0], foodPar[1], foodWeak[0] / 1.40, foodWeak[1] / 1.40);
        /*
         * THE TWO PREMISES, CAUSED IN THE TWINS' BUILD (FS10), where they were Observations a played city happened to reach.
         * The town and the programme are ordered whole in both cities (the placed orders are asserted in the builder), and
         * the model's own quote for those orders - what the builders must buy from the world, quoted as each was placed -
         * is the floor of what the run imports, counted whole as the premise below counts it (imports and the plant it
         * built from): the question has a programme in it when the run bought what the quotes priced. And the bakeries the programme orders
         * are the food seller: the first month one stands at the month's start, the city sells food abroad.
         */
        assertTrue("fixture: the programme the model quoted was bought, so the fixture trades enough for the question to mean anything",
                quotedPar > 0 && quotedWeak > 0 && usdImpPar >= quotedPar / 1.00 && usdImpWeak >= quotedWeak / 1.40);
        assertTrue("fixture: the bakeries the programme ordered stand, and the month the first does the city sells food abroad",
                bakeryFirstPar >= 0 && bakerySoldPar && bakeryFirstWeak >= 0 && bakerySoldWeak && foodPar[0] > 0);
        out.printf("   the programme, in dollars: $%,.0fk at parity, $%,.0fk weaker (x%.4f); of it built from scrapped plant $%,.0fk and $%,.0fk%n",
                usdImpPar, usdImpWeak, usdImpPar > 0 ? usdImpWeak / usdImpPar : 0, salvagePar, salvageWeak);
        close("the same programme costs the same in the world's money",
                usdImpWeak / usdImpPar, 1.0, .05);

        /*
         * AND THE MECHANICAL HALF, tested straight rather than through a city.
         *
         * Whatever the volumes do, a devaluation must make a foreign good cost
         * more local money. If this ever stops being true the rate has been
         * wired past something.
         */
        double parPrice  = worldFoodPrice(1.00);
        double weakPrice = worldFoodPrice(1.40);
        out.printf("   imported food: $%.4f at parity, $%.4f at 1.40%n", parPrice, weakPrice);
        assertTrue("the fixture has a world price to move at all", parPrice > 0);
        close("a 40% devaluation is a 40% rise in what an import costs",
                weakPrice / parPrice, 1.40, .02);

        /*
         * ...AND THE ELASTICITY ON THE GOODS MARKETS, read at one month (FS10).
         *
         * The twins above are played; this is the same question caused. At the two pinned rates, one month on a fresh
         * seeded city, every shelf good the world will trade is priced at the border by its GoodsMarket: what an import
         * costs (importPrice()) and what the world pays for one (exportPrice()), in local money. A price taker's border
         * price moves with the rate one for one - an elasticity of exactly 1 to the rate, the same dollars at either rate -
         * so the volumes are the only place a devaluation can act, and the model's own constants for them are the
         * world's (WorldMarket.SUPPLY_ELASTICITY, DEMAND_ELASTICITY), printed beside. The elasticity is asserted from both
         * sides (the dearest and the cheapest good's, each against 1), the model's own 1e-9.
         */
        double[][] atPar = borderPrices(1.00), atWeak = borderPrices(1.40);
        double lowestExport = Double.MAX_VALUE, highestExport = -Double.MAX_VALUE;
        double lowestImport = Double.MAX_VALUE, highestImport = -Double.MAX_VALUE;
        int exportedGoods = 0, importedGoods = 0;
        for (int i = 0; i < atPar[0].length; i++) {
            if (atPar[0][i] > 0 && atWeak[0][i] > 0) {
                double e = Math.log(atWeak[0][i] / atPar[0][i]) / Math.log(1.40 / 1.00);
                lowestExport = Math.min(lowestExport, e);
                highestExport = Math.max(highestExport, e);
                exportedGoods++;
            }
            if (atPar[1][i] > 0 && atWeak[1][i] > 0) {
                double e = Math.log(atWeak[1][i] / atPar[1][i]) / Math.log(1.40 / 1.00);
                lowestImport = Math.min(lowestImport, e);
                highestImport = Math.max(highestImport, e);
                importedGoods++;
            }
        }
        out.printf("   the border on %d exported and %d imported shelf goods: the rate's elasticity %.9f to %.9f out, %.9f to %.9f in;"
                + " the world's own volume elasticities: supply %.2f, demand %.2f (together %.2f)%n",
                exportedGoods, importedGoods, lowestExport, highestExport, lowestImport, highestImport,
                WorldMarket.SUPPLY_ELASTICITY, WorldMarket.DEMAND_ELASTICITY,
                WorldMarket.SUPPLY_ELASTICITY + WorldMarket.DEMAND_ELASTICITY);
        assertTrue("fixture: the shelf's goods are priced at the border both ways, at both rates",
                exportedGoods > 0 && importedGoods > 0);
        close("what the world pays for an export moves one for one with the rate: the least elastic good's",
                lowestExport, 1.0, 1e-9);
        close("...and the most elastic good's", highestExport, 1.0, 1e-9);
        close("what an import costs moves one for one with the rate: the least elastic good's",
                lowestImport, 1.0, 1e-9);
        close("...and the most elastic good's", highestImport, 1.0, 1e-9);

        vaultInDollars();
        reserveDefends();
        landByConversion();
        whatTheTradeTabReads();
        foundedTownAbroad();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * Sections 9 to 12: the vault kept in dollars (2026-09-21).
     *
     * FOUND while checking Jerus's founding reserve, before building it. The
     * vault was a LOCAL figure at the price paid: buyReserves() added the local
     * cash spent and getReservesUsd() divided by today's rate, so when the
     * currency fell a hundredfold a US$1B vault read US$10M and import cover
     * shrank a hundredfold exactly when it was needed - while the dollar debt
     * on the same class was revalued every month. A reserve is the one thing
     * that is supposed to gain when your currency falls. In a method of its
     * own so its figures cannot collide with main's.
     */
    static void vaultInDollars() throws Exception {

        /* ============ 9. the vault is held in dollars ============ */
        out.println("\n--- and the vault is held in the money it is held in ---");

        /*
         * Buy US$X at a rate r for rX of local money, let the currency halve
         * to 2r, and the vault must still hold US$X - worth 2rX at home now,
         * with rX booked as what the currency did to it. Sell it all and it
         * raises 2rX: the treasury is rX ahead on its own currency's fall,
         * which is what a reserve is for.
         *
         * In the month's own order: the rate moves, then the vault is valued,
         * then the treasury trades. revalueVault() is struck right after the
         * reprice in Game.nextMonth, and nothing moves the rate in between.
         */
        final double r = 1.25;             // local per US dollar the day the treasury buys
        final double usd = 8_000;          // what it buys, in dollars
        final double usdImports = 2_000;   // a month's imports, in dollars, whatever the rate

        ForeignAccounts fx = new ForeignAccounts();
        fx.pinRate(r);
        fx.revalueVault();
        for (int m = 0; m < 24; m++) {
            fx.takeMonth(month(usdImports * 1.1 * r, usdImports * r), 50_000);
        }
        double balanceBefore = fx.getCumulativeBalance();
        double flowsBefore = fx.balanceFromFlows();

        fx.startMonth();
        fx.buyReserves(usd * r);
        close("rX of local money at rate r buys US$X, and US$X is held",
                fx.getReservesUsd(), usd, 1e-9);
        close("...worth rX at home the day it is bought", fx.getReserves(), usd * r, 1e-9);
        double coverBefore = fx.importCover();
        close("...X over the dollar import bill, in months of cover",
                coverBefore, usd / usdImports, 1e-9);

        fx.pinRate(2 * r);
        fx.revalueVault();
        close("the currency halves and the vault still holds US$X", fx.getReservesUsd(), usd, 1e-9);
        close("...now worth 2rX at home", fx.getReserves(), 2 * r * usd, 1e-9);
        close("...and sellable for 2rX", fx.sellableReserves(), 2 * r * usd, 1e-9);
        close("...and the move is booked as the vault's revaluation: rX",
                fx.getLastVaultRevaluation(), r * usd, 1e-9);
        assertTrue("...positive: a falling currency is a dollar vault's gain",
                fx.getLastVaultRevaluation() > 0);
        close("...not a flow: the cumulative balance did not move",
                fx.getCumulativeBalance(), balanceBefore, 1e-9);
        close("...nor the flows it is rebuilt from", fx.balanceFromFlows(), flowsBefore, 1e-9);

        /*
         * COVER DOES NOT MOVE WITH THE CURRENCY, once the import bill has been
         * struck at the new rate - the same dollar goods, twice the local
         * money. The old vault, at the price paid, would have read half.
         */
        for (int m = 0; m < 400; m++) {
            fx.takeMonth(month(usdImports * 1.1 * 2 * r, usdImports * 2 * r), 50_000);
        }
        out.printf("   cover %.4f months at r and %.4f at 2r; the vault at the price paid would read %.4f%n",
                coverBefore, fx.importCover(), usd * r / fx.monthlyImports());
        close("the bill struck at 2r, the cover is what it was at r",
                fx.importCover(), coverBefore, 1e-6);

        fx.startMonth();
        double raised = fx.sellReserves(Double.MAX_VALUE);
        close("sold at 2r, the whole vault raises 2rX of cash", raised, 2 * r * usd, 1e-6);
        close("...and leaves nothing, not even a division's rounding",
                fx.getReservesUsd(), 0, 0);
        close("...so the treasury is rX ahead: the revaluation it saw",
                raised - usd * r, fx.getLastVaultRevaluation(), 1e-6);
        close("...as the record says: bought for rX, sold for 2rX",
                fx.getLifetimeIntervention(), -usd * r, 1e-6);
        close("and the cumulative balance is still the sum of its flows",
                fx.getCumulativeBalance(), fx.balanceFromFlows(), 1e-6);

        /* ============ 10. and the move is not money anybody moved ============ */
        out.println("\n--- and what the currency does to the vault is not a flow ---");

        /*
         * The same, through a city's month. Nobody can spend a revaluation
         * until the dollars are sold, and a sale is the only thing that
         * crosses the audit's edge - so a month in which the currency falls
         * under a full vault must still reconcile to the cent, with the move
         * nowhere in it.
         */
        Path dir = TempDirs.create("foreigncheck-vault");
        Game city = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        double bought, dollarsBefore, rateBefore, rateAfter;
        System.setOut(quiet);
        try {
            city.run();
            city.buildStack(template(city, "House"), 40, false);
            city.buildStack(template(city, "Convenience Store"), 3, false);
            city.simulateMonths(3);
            bought = city.buyForeignCurrency(50_000);
            dollarsBefore = city.getForeignAccounts().getReservesUsd();
            rateBefore = city.getForeignAccounts().getRate();
            city.getForeignAccounts().pinRate(rateBefore * 1.6);
            rateAfter = city.getForeignAccounts().getRate();
            city.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        ForeignAccounts cfx = city.getForeignAccounts();
        assertTrue("fixture: the treasury bought dollars and the currency fell",
                bought > 0 && rateAfter > rateBefore);
        // XR4: the month's dollars are what they were and the interest the vault earned that month (booked in US$, not a flow the audit sees).
        double dollarsAfter = dollarsBefore + cfx.getVaultInterestUsd();
        close("a month the currency falls in leaves the dollars alone",
                cfx.getReservesUsd(), dollarsAfter, 1e-9);
        close("...and books dollars times the move as its revaluation",
                cfx.getLastVaultRevaluation(), dollarsAfter * (rateAfter - rateBefore), 1e-6);
        assertTrue("...and none of it appeared in the audit as money moving",
                Math.abs(city.getLastMoneyAudit().relative()) < 1e-9);

        /* ============ 11. a reform does not reach the dollars ============ */
        out.println("\n--- and a currency reform leaves the dollars alone ---");

        /*
         * Lopping two zeros off the local dollar divides the rate by a
         * hundred, and every local figure with it. The vault's local value is
         * its dollars at the rate, so it follows by itself; the dollars are
         * somebody else's money and no domestic reform can reach them. Scaling
         * them too would divide the vault twice.
         */
        ForeignAccounts reformed = new ForeignAccounts();
        reformed.pinRate(80);
        reformed.revalueVault();
        for (int m = 0; m < 24; m++) {
            reformed.takeMonth(month(usdImports * 80, usdImports * 80), 5_000_000);
        }
        reformed.buyReserves(usd * 80);
        double localBefore = reformed.getReserves();
        double coverPre = reformed.importCover();
        reformed.redenominate(.01);
        close("lopping two zeros leaves the vault's dollars alone",
                reformed.getReservesUsd(), usd, 1e-9);
        close("...and divides their worth at home by the same hundred",
                reformed.getReserves(), localBefore * .01, 1e-6);
        close("...so the cover does not move", reformed.importCover(), coverPre, 1e-9);
        reformed.revalueVault();
        close("...and the next valuation finds no move to book",
                reformed.getLastVaultRevaluation(), 0, 1e-9);

        /* ============ 12. an older save ============ */
        out.println("\n--- and an older save's vault comes back at the rate it was saved at ---");

        /*
         * Slot 19 keeps its meaning - the vault's local value at the moment of
         * saving - so an older build reading a new save sees what it always
         * saw. The dollars ride the end, slot 22. A 0.6.9 save (slots 0 to 21)
         * has no dollars, and its vault comes back from slot 19 at the rate in
         * slot 3: the only rate it has, and the one those dollars were worth
         * that day.
         */
        ForeignAccounts saver = new ForeignAccounts();
        saver.pinRate(1.6);
        saver.revalueVault();
        saver.buyReserves(usd * 1.6);
        saver.pinRate(2.4);
        saver.revalueVault();
        double[] now = saver.toSaveArray();
        close("slot 19 holds the local value, as an older build reads it",
                now[19], saver.getReserves(), 1e-9);
        close("...and slot 22 its dollars", now[22], usd, 1e-9);

        ForeignAccounts fromNew = new ForeignAccounts();
        fromNew.restore(now);
        close("a save of this shape reloads the dollars exactly",
                fromNew.getReservesUsd(), usd, 1e-12);
        close("...and what the currency did to them that month",
                fromNew.getLastVaultRevaluation(), saver.getLastVaultRevaluation(), 1e-9);
        fromNew.revalueVault();
        close("...and the first valuation after it books no phantom move",
                fromNew.getLastVaultRevaluation(), 0, 1e-9);

        double[] older = java.util.Arrays.copyOf(now, 22);
        ForeignAccounts fromOld = new ForeignAccounts();
        fromOld.restore(older);
        close("a 0.6.9 save's vault comes back at its saved rate",
                fromOld.getReservesUsd(), older[19] / older[3], 1e-12);
        close("...which is the same dollars it held that day", fromOld.getReservesUsd(), usd, 1e-9);
        close("...worth what the old build said they were worth",
                fromOld.getReserves(), older[19], 1e-9);

        /*
         * AND NOTHING THE CITY HELD BEFORE THE LOAD. The load path runs
         * buildWorld() first, which founds a new city's vault; a save that
         * never had one must not come back with the founders' dollars in it.
         */
        ForeignAccounts fromAncient = new ForeignAccounts();
        fromAncient.buyReserves(250_000);
        fromAncient.restore(java.util.Arrays.copyOf(now, 19));
        close("a save older than the vault's slot loads it empty",
                fromAncient.getReservesUsd(), 0, 0);
        ForeignAccounts fromNothing = new ForeignAccounts();
        fromNothing.buyReserves(250_000);
        fromNothing.restore(null);
        close("...and so does a save with no foreign accounts at all",
                fromNothing.getReservesUsd(), 0, 0);
        close("...with no purchase on its record either",
                fromNothing.getLifetimeIntervention(), 0, 0);
    }

    /** What a sale of what the defence fetched lifts the D$ by, in logs (ForeignAccounts, THE FLOAT, step 7): INTERVENTION_IMPACT x the local money over a year of the GDP the model weighs it against. */
    static double lift(ForeignAccounts fx) {
        return ForeignAccounts.INTERVENTION_IMPACT * fx.getDefenceLocal() / (12 * fx.getGdpTrailing());
    }

    /** A city that has traded its months, with a vault twice the cover that earns the most absorption - its purchase the fixture's set-up, not a purchase under test, so the rate forgets it (forgetDealing()) as it forgets a founding's. */
    static ForeignAccounts deepVaultCity(double exports, double imports, double gdp) {
        ForeignAccounts fx = new ForeignAccounts();
        for (int m = 0; m < TRADED_BEFORE + 12; m++) fx.takeMonth(month(exports, imports), gdp);
        fx.buyReserves(fx.monthlyImports() * ForeignAccounts.COMFORTABLE_COVER * 2);
        fx.forgetDealing();
        fx.startMonth();
        return fx;
    }

    /**
     * Section 13: the vault damps a fall and nothing else (2026-09-21).
     *
     * Jerus: "a reserve defends a currency; it does not hold one down." Damped
     * both ways, a deep vault muted the surplus and the policy rate - the two
     * forces that pull a currency back out of an inflation spiral - and the
     * founding reserve reproduced the year book in three seeds of eight. So:
     * a deep vault and a month that would weaken the currency, damped by the
     * cover's absorption; the same vault and a month that would strengthen
     * it, passed through in full; and the rate's support inside a weakening
     * month, which shortens the push before the vault damps what is left.
     *
     * RESTATED FOR XR1 (docs/studies/spec-exchange-rates.md 3.6's last point; the
     * lean smooths). Two kinds of line. (a) The same premise, measured the new way,
     * its label as it was. (b) A premise a decided call replaces, the call quoted
     * beside it: the vault no longer damps a push by the share of the deficit its
     * sale met - star 7, "Interventions move the rate, at the real size" (spec
     * section 6, Jerus: "Yes, real size"): its sale goes through INTERVENTION_IMPACT
     * and lifts the D$ (getMoveIntervention()); and star 8, "whatever real life does",
     * replaces the rate's support, a push by RATE_PULL, with the real gap's level. The
     * vault sells what takes back absorption() of the month's fall (getLastWouldBeMove()),
     * at most absorption() x the deficit, at most the vault: this fixture's fall is
     * large, so the deficit's cap binds and the old amounts hold; the support case
     * shortens the fall until the need binds. The old last paragraph - that the trade
     * page's preview leaves the month's record alone - is section 15's now.
     *
     * Since 0.7.2 the sale is what the central bank SELLS, as a share of the
     * month's own deficit (ForeignAccounts, A DEFENCE THAT SPENDS). What a vault
     * running short does is CurrencyCheck's section 3.
     */
    static void reserveDefends() {

        /* ============ 13. the vault defends, it does not hold down ============ */
        out.println("\n--- and the vault defends the currency, it does not hold it down ---");

        final double trade = 6_000;          // a month's goods, both ways together
        final double gdp = 40_000;           // so openness is a real fraction, not 1

        ForeignAccounts deficit = deepVaultCity(trade / 3, trade * 2 / 3, gdp);
        ForeignAccounts surplus = deepVaultCity(trade * 2 / 3, trade / 3, gdp);

        assertTrue("fixture: the deficit city is pushed weaker", deficit.balanceTarget() > 0);
        assertTrue("fixture: the surplus city is pushed stronger", surplus.balanceTarget() < 0);
        assertTrue("fixture: both trade a fraction of their output",
                deficit.getOpenness() > 0 && deficit.getOpenness() < 1);
        close("fixture: both vaults are deep enough for the most damping",
                Math.min(deficit.absorption(), surplus.absorption()),
                ForeignAccounts.MAX_ABSORPTION, 1e-12);

        double deficitUsd = deficit.monthDeficitUsd();
        double d0 = deficit.getRate(), dCapacity = deficit.absorption(), dGdp = deficit.getGdpTrailing();
        double dFall0 = CurrencyCheck.firstFall(deficit, 0);
        // New in XR1: the fall is large - the need to take back absorption() of it is more than
        // absorption() x the deficit, which the vault holds - so the deficit's cap binds.
        assertTrue("fixture: the fall is large: the need exceeds absorption() x the deficit, which the vault holds",
                deficit.getDealtSinceReprice() == 0 && dFall0 > 0
                        && CurrencyCheck.need(dCapacity, dFall0, dGdp, d0) > dCapacity * deficitUsd
                        && dCapacity * deficitUsd < deficit.getReservesUsd());
        deficit.repriceCurrency();
        // New in XR1: the month's move before the defence leans is a fall.
        assertTrue("fixture: the deficit city's month, before the defence, weakens the D$", deficit.getLastWouldBeMove() > 0);
        out.printf("   weaker: the month would fall by %.4f, the vault sold US$%,.2fk (%.0f%% of the deficit), the rate %.4f -> %.4f%n",
                deficit.getLastWouldBeMove(), deficit.getDefenceUsd(), deficit.getLastAbsorption() * 100, d0, deficit.getRate());
        // (b) replaces "a push weaker is damped by the vault's cover": star 7 (above) - the vault leans against a
        // weakening month by selling the cover's absorption of the deficit, and the sale lifts the D$.
        close("a month weaker is leaned against by the vault's cover: it sells absorption() x the deficit",
                deficit.getDefenceUsd(), ForeignAccounts.MAX_ABSORPTION * deficitUsd, 1e-9);
        close("...and the absorption it records is what was applied",
                deficit.getLastAbsorption(), ForeignAccounts.MAX_ABSORPTION, 1e-12);
        // New in XR1: the same sale, from the constants and the getters.
        close("...which is what the lean sells: the need, at most absorption() x the deficit, at most the vault",
                deficit.getDefenceUsd(),
                CurrencyCheck.expectedSale(dCapacity, deficit.getLastWouldBeMove(), dGdp, d0, deficitUsd, deficit.getReservesUsd() + deficit.getDefenceUsd()), 1e-9);
        // (b) star 7: the sale's lift is the intervention channel, INTERVENTION_IMPACT x what it fetched over a year's GDP.
        close("...and the sale lifted the D$ by INTERVENTION_IMPACT x what it fetched over a year's GDP",
                deficit.getMoveIntervention(), -lift(deficit), 1e-12);
        close("...so the move that reached the rate is the fall less the lift",
                Math.log(deficit.getRate() / d0), deficit.getLastWouldBeMove() - lift(deficit), 1e-12);

        double s0 = surplus.getRate();
        surplus.repriceCurrency();
        // New in XR1: the month's move before the defence leans is a rise.
        assertTrue("fixture: the surplus city's month would strengthen the D$", surplus.getLastWouldBeMove() < 0);
        out.printf("   stronger: the month would move %+.4f, the vault sold US$%,.2fk, the rate %.4f -> %.4f%n",
                surplus.getLastWouldBeMove(), surplus.getDefenceUsd(), s0, surplus.getRate());
        // (a) measured the new way: a rise is never defended, and reaches the rate in full.
        close("the same vault passes a push stronger in full", Math.log(surplus.getRate() / s0),
                surplus.getLastWouldBeMove(), 1e-12);
        close("...and records that it absorbed nothing", surplus.getLastAbsorption(), 0, 0);
        close("...though its cover could have absorbed the most there is",
                surplus.absorption(), ForeignAccounts.MAX_ABSORPTION, 1e-12);
        // New in XR1: it sold nothing, and felt nothing from the set-up.
        close("...it sold no dollars, and the rate felt nothing of the vault's set-up",
                surplus.getDefenceUsd() + Math.abs(surplus.getMoveIntervention()), 0, 0);

        /*
         * THE RATE'S SUPPORT INSIDE A WEAKENING MONTH. A real rate over the
         * world's (the real differential since 0.7.2) holds the D$ dearer: it
         * shortens the month's fall before the vault sees it, and the vault
         * leans against what is left - while a gap that outweighs the deficit
         * turns the month, and a rise is never defended.
         */
        // (b) star 8, "whatever real life does" (spec section 6): the support is the gap's level, gapLevelFor(),
        // reached 60% at once and the rest building (3.3), not a push of RATE_PULL per point (section 5's XR1 row
        // retires "RATE_PULL's push"): the fixture is a gap of half a point over the world's.
        ForeignAccounts supported = deepVaultCity(trade / 3, trade * 2 / 3, gdp);
        supported.setRealRateDifferential(.005);
        double pCapacity = supported.absorption(), p0 = supported.getRate(), pGdp = supported.getGdpTrailing();
        double pFall0 = CurrencyCheck.firstFall(supported, .005), pVault = supported.getReservesUsd();
        assertTrue("fixture: the support is a part of the trade term's level, unclipped: a real rate over the world's shortens the fall, which still weakens the D$",
                pFall0 > 0 && pFall0 < dFall0
                        && CurrencyCheck.need(pCapacity, pFall0, pGdp, p0) < pCapacity * deficitUsd);
        supported.repriceCurrency();
        assertTrue("fixture: the support is shown in the fall the vault sees", Math.abs(supported.getLastWouldBeMove() - pFall0) < 1e-12
                && supported.getLastWouldBeMove() < deficit.getLastWouldBeMove());
        assertTrue("the rate's support comes off before the vault sees it",
                supported.getDefenceUsd() > 0 && supported.getDefenceUsd() < deficit.getDefenceUsd());
        // (a) measured the new way: the vault leans against what is left of the fall.
        close("...and the vault damps what is left", supported.getDefenceUsd(),
                CurrencyCheck.expectedSale(pCapacity, supported.getLastWouldBeMove(), pGdp, p0, deficitUsd, pVault), 1e-9);
        close("...taking back absorption() of it, exactly: the lift", lift(supported), pCapacity * supported.getLastWouldBeMove(), 1e-12);
        close("...and the sale lifted the D$ by what it fetched", supported.getMoveIntervention(), -lift(supported), 1e-12);

        ForeignAccounts overtaken = deepVaultCity(trade / 3, trade * 2 / 3, gdp);
        overtaken.setRealRateDifferential(.04);
        double o0 = overtaken.getRate();
        overtaken.repriceCurrency();
        assertTrue("fixture: support larger than the trade term turns the push", overtaken.getLastWouldBeMove() < 0);
        close("support outweighing the deficit reaches the rate in full", Math.log(overtaken.getRate() / o0),
                overtaken.getLastWouldBeMove(), 1e-12);
        // New in XR1: and nothing is sold or absorbed.
        close("...nothing is sold and nothing absorbed", overtaken.getDefenceUsd() + overtaken.getLastAbsorption(), 0, 0);
    }

    /* ============ 14. land bought by conversion is no intervention ============
     *
     * The brief (0.7.6): "whatever pressure the exchange puts on the rate when
     * the treasury buys dollars applies here too". Read first, and it was none:
     * a treasury's purchase of dollars is the financing item (Scope.RESERVE),
     * so neither the balance nor monthDeficitUsd() reads it - boughtThisMonth
     * and lifetimeIntervention feed the audit's reserve line and the record,
     * not the push. The dollars bought for land are bought the same way and
     * spent at once, so the push was the reserve purchase's exactly, and the
     * only thing the reserve purchase did that this did not was leave the
     * dollars where absorption() can see them.
     *
     * RESTATED FOR XR1 (spec 3.1, star 7: interventions move the rate at the
     * real size). A reserve purchase is an intervention now: boughtThisMonth
     * lifts the rate by INTERVENTION_IMPACT x its local price over a year of GDP.
     * Converting for land nets to nothing in it - the dollars are bought and
     * spent in one breath - so it moves the rate as buying nothing does, and
     * that is the premise this section keeps. CAUSED: three accounts with one
     * history, a rate off parity, and the month repriced on a copy of each.
     */
    static void landByConversion() {
        out.println("\n--- and land bought by converting puts nothing on the rate, where the same dollars for the vault would ---");

        final double trade = 6_000, gdp = 40_000;
        ForeignAccounts control = new ForeignAccounts();
        ForeignAccounts reserves = new ForeignAccounts();
        ForeignAccounts land = new ForeignAccounts();
        for (ForeignAccounts fx : new ForeignAccounts[] { control, reserves, land }) {
            for (int m = 0; m < TRADED_BEFORE + 12; m++) {
                fx.takeMonth(month(trade / 3, trade * 2 / 3), gdp);
            }
            fx.buyReserves(fx.monthlyImports() * 2);   // a thin vault, so cover matters
            // any rate but the founding one, and not pinned: a pinned rate would not reprice
            double[] saved = fx.toSaveArray();
            saved[3] = 1.6;
            fx.restore(saved);
            // The thin vault is the fixture's set-up, not a purchase under test: the rate forgets it.
            fx.forgetDealing();
            fx.startMonth();
        }
        assertTrue("fixture: the city is pushed weaker", control.balanceTarget() > 0);

        double usd = 1_500;
        double vaultBefore = control.getReservesUsd();
        double interventionBefore = control.getLifetimeIntervention();
        // THE PURCHASE UNDER TEST, left pending: the rate feels what was dealt since its last reprice.
        reserves.buyReserves(usd * reserves.getRate());
        double paid = land.buyAndSpendDollarsForLand(usd);

        close("converting pays the parcel's dollars at today's rate", paid, usd * 1.6, 1e-9);
        // THE MONTH, repriced on a copy of each (the originals go on to the vault assertions below).
        ForeignAccounts c = copyOf(control), r = copyOf(reserves), l = copyOf(land);
        c.repriceCurrency();
        r.repriceCurrency();
        l.repriceCurrency();
        // New in XR1: only the reserve twin has dealt since its last reprice - the rate feels that purchase at the reprice.
        assertTrue("fixture: the reserve purchase is pending, the control's and the land's month are the same one",
                r.getDealtSinceReprice() == 0 && reserves.getDealtSinceReprice() == usd * 1.6
                        && control.getDealtSinceReprice() == 0 && land.getDealtSinceReprice() == 0);
        double lift = ForeignAccounts.INTERVENTION_IMPACT * reserves.getDealtSinceReprice() / (12 * r.getGdpTrailing());
        // (b) replaces "converting for land pushes the rate as buying the dollars for the vault does": star 7,
        // "Interventions move the rate, at the real size" (spec section 6, Jerus: "Yes, real size"; 3.6, "a
        // purchase cheapens it as much") - a reserve purchase is an intervention now, land conversion nets to nothing.
        close("buying the dollars for the vault lifts the rate by INTERVENTION_IMPACT x their price over a year's GDP, which the next reprice feels",
                r.getMoveIntervention(), lift, 1e-12);
        // (a) measured the new way: converting for land moves the rate as buying nothing does.
        close("...which is what buying nothing pushes: a treasury's dollars are the financing item",
                l.getLastMove(), c.getLastMove(), 0);
        // New in XR1: the land twin's intervention line is nothing.
        close("...its intervention's move is nothing", l.getMoveIntervention(), 0, 0);
        assertTrue("...and it leaves the vault where it began", land.getReservesUsd() == vaultBefore);
        close("...where the reserve purchase leaves it the parcel's dollars fuller",
                reserves.getReservesUsd() - vaultBefore, usd, 1e-9);
        close("...and nets to nothing in the intervention record",
                land.getLifetimeIntervention(), interventionBefore, 0);
        close("...and books no reserve purchase for the month",
                land.getBoughtThisMonth(), 0, 0);
        close("...while the seller was paid the parcel's dollars",
                land.getLandUsdPending(), usd, 0);
        out.printf("   the intervention's move: control %+.5f, reserves %+.5f, land %+.5f; the vault could absorb %.1f%% / %.1f%% / %.1f%%%n",
                c.getMoveIntervention(), r.getMoveIntervention(), l.getMoveIntervention(),
                control.absorption() * 100, reserves.absorption() * 100, land.absorption() * 100);
        assertTrue("...so what the vault would absorb is the control's, not the reserve buyer's",
                land.absorption() == control.absorption() && reserves.absorption() > control.absorption());

        /* From the vault: the dollars leave it, at the rate of the day, and nothing else. */
        double spent = land.spendReservesOnLand(usd);
        close("paid from the vault, the dollars leave it", land.getReservesUsd(), vaultBefore - usd, 1e-9);
        close("...and the record falls by their local price, as a sale's would",
                land.getLifetimeIntervention(), interventionBefore - usd * 1.6, 1e-9);
        close("...and a vault asked for more than it holds pays what it holds",
                land.spendReservesOnLand(1e12), vaultBefore - usd, 1e-9);
        close("...and is empty", land.getReservesUsd(), 0, 0);
        land.strikeLandMonth();
        close("the land's month, struck: every dollar paid for it",
                land.getLandUsdThisMonth(), usd + spent + (vaultBefore - spent), 1e-9);
        close("...of which out of the vault", land.getLandUsdFromVaultThisMonth(), vaultBefore, 1e-9);

        ForeignAccounts back = new ForeignAccounts();
        back.restore(land.toSaveArray());
        close("...and the struck month and the lifetime survive a save",
                back.getLandUsdThisMonth() + back.getLandUsdFromVaultThisMonth()
                        + back.getLandUsdLifetime() + back.getLandUsdFromVaultLifetime(),
                land.getLandUsdThisMonth() + land.getLandUsdFromVaultThisMonth()
                        + land.getLandUsdLifetime() + land.getLandUsdFromVaultLifetime(), 1e-9);
        land.redenominate(.01);
        close("...and a reform does not reach them: they are dollars",
                land.getLandUsdLifetime(), back.getLandUsdLifetime(), 0);
    }

    /** A copy of the accounts as they stand: a save and a restore, so a month can be tried without moving the original. */
    static ForeignAccounts copyOf(ForeignAccounts fx) {
        ForeignAccounts copy = new ForeignAccounts();
        copy.restore(fx.toSaveArray());
        return copy;
    }

    /** A month whose only foreign flow is the treasury working its own vault. */
    static MoneyAudit.Result intervention(double soldIn, double boughtOut) {
        double[] f = new double[10];
        f[8] = soldIn;
        f[9] = boughtOut;
        return new MoneyAudit.Result(0, 0, 0, soldIn, boughtOut, 0, "", f);
    }

    /**
     * A synthetic month, which is the only honest way to test the rate rule.
     *
     * Only the four trade and income fields matter to takeMonth; the rest of a
     * Result describes a city this fixture does not have.
     */
    static MoneyAudit.Result month(double exports, double imports) {
        double[] f = new double[8];
        f[0] = exports;
        f[1] = imports;
        return new MoneyAudit.Result(0, 0, 0, exports, imports, 0, "", f);
    }

    /**
     * The same city twice, differing only in what its currency is worth.
     *
     * @param food filled with the run's food trade in local money: [exports, imports]
     */
    static Game devaluationCity(Path dir, double rate, double[] food) throws Exception {
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        g.run();
        /*
         * THE FOUNDERS' DOLLARS BACK INTO THE TREASURY, at the opening rate
         * and before the pin (2026-09-21). A new city opened with D$2.5B and
         * US$1B in the vault then, where this fixture was written against
         * $3.5B of cash - and the fixed programme below is bought out of the
         * treasury. At 1.40 the weaker city could no longer pay for it: it
         * built two-thirds of the programme, Construction imported $591M
         * against the parity city's $896M, and the premise read 0.63. Nothing
         * about the currency had changed; the ruler had lost its endowment.
         * Sold here, both cities open exactly as they did before the split -
         * $3.5B in the treasury, an empty vault - and the question is the
         * rate again and nothing else.
         *
         * ...AND THE $3.5B ITSELF SINCE 0.7.10, when a city began founding on
         * D$100M and US$25M: selling the vault now fetches D$25M, not D$1B,
         * and the programme below - a $1.07B power plant among it - was not
         * bought at all. The fixture is handed the whole endowment it was
         * written against explicitly: the Wealthy preset's treasury and its
         * vault at the opening rate, in cash, the vault still sold empty.
         */
        g.sellForeignCurrency(g.getForeignAccounts().sellableReserves());
        g.setCashForTest(Founding.WEALTHY_CASH + Founding.WEALTHY_RESERVE_USD * ForeignAccounts.OPENING_RATE);
        g.getForeignAccounts().pinRate(rate);
        g.getEconomyManager().setExchangeRate(rate);
        g.getLandManager().setOwnedSqFt(30_000_000);
        /*
         * ...AND THE WORLD'S PRICES HELD STILL (WN4, 2026-10-31). The premise
         * below - the same programme costs the same in the world's money - is
         * a world whose prices do not move while the two cities buy it, and
         * the weaker city buys it later. The dollar's level was a walk pulled
         * to a flat trend, so a year's lag cost about nothing; since WN4 the
         * dollar is the US's, inflating about 2% a year on its path, and the
         * lag read 1.14. Pinned, the comparison is the rate's again.
         */
        g.getWorldEconomy().pin();
        /*
         * THE NINTH SECTOR SITS THIS ONE OUT (2026-09-13), because the whole
         * instrument below rests on the import side being a FIXED PROGRAMME -
         * a power plant, a water plant and forty roads, about $900M of
         * material that gets bought whatever it costs. That is what makes
         * "the same programme costs the same in the world's money" a premise
         * rather than a finding, and it is what lets the exports carry the
         * elasticity.
         *
         * Manufacturing buys steel from the world, in proportion to how big
         * its city got, and the two cities here deliberately grow at different
         * speeds. Left in, the import side stopped being a programme: the
         * weaker city bought 30% fewer dollars of imports than the parity one
         * and the premise read 0.69 against 1.00. Nothing was wrong with
         * either city; the ruler had grown a hinge. What a devaluation does to
         * a steel-importing exporter is a real question and it belongs in the
         * harness that owns that sector.
         *
         * AND THE TENTH SITS IT OUT TOO, the next morning, for exactly the same
         * reason one sentence further along the chain: the fields sell crops,
         * the mills buy them, and how much of either happens depends on how big
         * each city got. Measured with the fields in, the premise read 1.068
         * against a five percent band. Held out, the mills buy every tonne from
         * the world - which is a fixed programme per mill, and the two cities
         * run the same mills - and the ruler is straight again.
         */
        g.getBusinessInvestment().holdSector(Sectors.MANUFACTURING);
        g.getBusinessInvestment().holdSector(Sectors.AGRICULTURE);
        /*
         * AND THE LANDLORD SITS IT OUT, 2026-09-15, the third of these and the
         * one that was always the largest hole in the premise.
         *
         * Construction imports the material for what the city builds, and most
         * of what a city builds is HOUSES - which the landlord puts up against
         * the household count, not against the fixture's order. So the "fixed
         * programme" was never fixed: it was the fixture's plant and roads plus
         * however much private housing each city happened to want, and the two
         * cities deliberately grow at different speeds.
         *
         * It went unnoticed while the two counts happened to track each other.
         * The senior band splitting on 2026-09-15 pulled them apart - the
         * over-85s live alone far more than the under-85s, so the same people
         * are more households, so more doors - and the premise walked out in
         * two steps: 1.0063 on the shipped build, 1.0275 with the band split,
         * 1.0558 once the elders drew their pension and could keep paying for
         * a door. Measured at the third: the weaker city held 2,765 homes for
         * 2,765 households against the parity city's 2,068 for 2,436, having
         * built SEVEN HUNDRED more houses on two hundred fewer people, and
         * Construction imported $924,634k against $867,630k. The gap was the
         * whole discrepancy; no other sector moved.
         *
         * Held out, both cities keep the five hundred houses the fixture built
         * them, Construction imports the programme and nothing else, and the
         * premise reads 0.9805. The instrument is also SHARPER for it, which is
         * how you can tell it was the right hole to close: the elasticity had
         * been hiding inside the building, and with the building held still the
         * weaker city exports $46,791k of food against $14,418k and imports
         * $3,194k against $29,662k - a devaluation selling more and buying less,
         * stated plainly, where the same two cities used to differ by three per
         * cent on the export side and read as noise.
         *
         * The per-sector import line below is printed rather than asserted, so
         * that whoever next finds this premise drifting can see in one run which
         * sector grew the hinge instead of bisecting for it.
         */
        g.getBusinessInvestment().holdSector(Sectors.REAL_ESTATE);
        /* =================================================================
           ...AND THE SHOPS AND THE KITCHENS, HELD OUT FOR REAL ESTATE'S OWN
           REASON (2026-09-18)

           The premise of this whole comparison is that the import side is a
           FIXED PROGRAMME - a power plant, a water plant and forty roads that
           get bought whatever they cost - so that what a devaluation changes
           is the rate and nothing else. Real Estate walked out of that premise
           by building houses, and was held; these two walked out of it by
           importing watches.

           AND THE HINGE IS EXACTLY WHERE THE NOTE ABOVE SAID TO LOOK. The
           per-sector import line is printed rather than asserted so that the
           next person to find this drifting can see which sector grew it. It
           read Luxury Retail $138,850k at parity against $65,881k weaker - a
           $73M swing on a $1,149M programme, which is the whole of the 7.4%
           the premise was out by. A boutique buys fewer watches when watches
           get dearer, which is correct behaviour and is not a public works
           programme.

           Restaurants are held with them. They import almost nothing - $80k
           against $82k, and a kitchen buys its food at home - but the rule is
           about what the fixture is FOR, not about how big a sector's number
           happened to be this year.
           ================================================================= */
        g.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
        g.getBusinessInvestment().holdSector(Sectors.RESTAURANTS);
        /*
         * ...AND THE WOOD PRODUCTS (EM1, 2026-10-29), the same hinge again, found where the premise was read to a hair. The
         * weaker city founds a sawmill and the parity city does not, and what it imports for it - sawlogs and pulpwood from
         * the world - is no part of the programme: $62,103k of the weaker city's $1,136,768k, none of the parity city's. It
         * was there on main (HD1's tip) too: $61,382k, and the premise read 1.0490 against a band of .05. EM1 moved the
         * weaker city's shops and mills a hair (its retail imports $47,561k against $44,208k, its exports $1,588,277k
         * against $1,581,330k; the parity city's every figure is main's to the dollar) and the sawmill's import took the
         * premise to 1.0533. Held, the weaker city imports the programme and nothing that grows with its own size.
         */
        g.getBusinessInvestment().holdSector(Sectors.WOOD_PRODUCTS);
        // ...AND HEAVY INDUSTRY (LD1, 2026-10-31), the same hinge a fourth time, found where the premise read
        // 0.9438 against a band of .05.
        g.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        /*
         * ...AND CEMENT & CONCRETE (IC1, 2026-11-01), the same hinge a fifth time, found where the premise read 1.1266 against a band
         * of .05. An idle builder's laid-off crews are spare for the staffing gate since IC1, so the gate lets through a works it
         * refused: the weaker city founds one (its imports: Cement & Concrete $116,942k of its $1,202,230k) and the parity city
         * none. The kiln's material is no part of the programme, it grows with a city's own size, and which of the two cities has
         * the builders idle when its planner asks is the path's. Held, both import the programme and nothing that grows with their
         * own size, and the premise reads 0.9860.
         */
        g.getBusinessInvestment().holdSector(Sectors.CEMENT_CONCRETE);
        programmeQuotedImports = 0;
        programmeQuotedImports += g.quoteBuildOn(template(g, "House"), 500, Landmasses.CHOSEN).importCost;
        g.buildStack(template(g, "House"), 500, false);
        programmeQuotedImports += g.quoteBuildOn(template(g, "Convenience Store"), 8, Landmasses.CHOSEN).importCost;
        g.buildStack(template(g, "Convenience Store"), 8, false);
        programmeQuotedImports += g.quoteBuildOn(template(g, "Small Grocery Store"), 3, Landmasses.CHOSEN).importCost;
        g.buildStack(template(g, "Small Grocery Store"), 3, false);
        // The builders' depots stand, as in section 2 and for its reason
        // (0.7.17): on site beside the programme's coal plant they got a
        // fiftieth of its crew, and the programme was not finished in either
        // city by the end of the run. The programme - the plants, the roads,
        // the clinics - is still bought, and bought whole.
        g.buildStack(template(g, "Construction Depot"), 4, true);
        // FC1: the programme is bought whole in both cities, as the notes above have it. Its work carries the builders' scarcity
        // price (BuildersShort) now, which the treasury was never sized against, and at 1.40 the last order, the cemetery, was
        // refused for cash (NEEDS_FUNDING with D$15k left) - a city that built less than the parity city, the premise of the
        // comparison gone. So the treasury is made up by the model's own figure for the rest of the run, its invoice less
        // the cash (Game.buildFundingGap()), in the city that is short of it, and the orders are asserted placed.
        java.util.Map<BuildingsTemplate, Long> programme = new java.util.LinkedHashMap<>();
        programme.put(template(g, "Coal Power Plant"), 1L);
        programme.put(template(g, "Water Treatment Plant"), 1L);
        programme.put(template(g, "Industrial Bakery"), 2L);
        programme.put(template(g, "Paved Road"), 40L);
        programme.put(template(g, "Walk-in Clinic"), 4L);
        programme.put(template(g, "Municipal Cemetery"), 1L);
        g.setCashForTest(g.getCash() + g.buildFundingGap(programme));
        boolean programmeOrdered = true;
        for (java.util.Map.Entry<BuildingsTemplate, Long> order : programme.entrySet()) {
            programmeQuotedImports += g.quoteBuildOn(order.getKey(), order.getValue(), Landmasses.CHOSEN).importCost;
            programmeOrdered &= g.buildStack(order.getKey(), order.getValue(), false) == Game.BuildResult.SUCCESS;
        }
        assertTrue("fixture: every order of the programme is placed, at " + rate, programmeOrdered);
        double[] bySector = new double[Sectors.KEYS.length];
        scrappedPlantBuiltWith = 0;
        bakeryFirstMonth = -1;
        bakerySoldFirstMonth = false;
        for (int m = 0; m < 180; m++) {
            boolean bakeryStands = g.getBuildingManager().standingWhere(t -> t.getName().equals("Industrial Bakery")) > 0;
            double foodSoldBefore = food[0];
            g.simulateMonths(1);
            /*
             * THIRTEEN LINES WHERE THERE WAS ONE. This used to read Good.FOOD,
             * and FOOD stopped being traded on 2026-09-15 - so the fixture
             * measured a market nobody was in and reported that the city sold
             * no food abroad, which was true of FOOD and false of the city.
             * What it exports now is the bakeries' surplus; what it imports is
             * the other eleven.
             */
            for (Good fg : ham.citybuildersim.sectors.Retail.SHELF) {
                GoodsMarket f = g.getMarkets().get(fg);
                food[0] += f.getExported() * f.exportPrice();
                food[1] += f.getImported() * f.importPrice();
            }
            // THE SELLER STANDING: the first month the programme's bakery is on the ground at the month's start, its food is the city's to sell abroad.
            if (bakeryStands && bakeryFirstMonth < 0) {
                bakeryFirstMonth = m;
                bakerySoldFirstMonth = food[0] > foodSoldBefore;
            }
            for (int i = 0; i < Sectors.KEYS.length; i++) {
                bySector[i] += g.getSectors().byKey(Sectors.KEYS[i]).statement().imports;
            }
            // Material the crews took from scrapped plant rather than import:
            // valued at what it would have cost to land, in dollars.
            scrappedPlantBuiltWith += g.getSalvageUsedThisMonth()
                    * g.getMarkets().get(Good.MATERIALS).importPrice() / rate;
        }
        StringBuilder sb = new StringBuilder("   imports by sector, in dollars: ");
        for (int i = 0; i < Sectors.KEYS.length; i++) {
            if (bySector[i] > 1) sb.append(String.format("%s $%,.0fk  ", Sectors.KEYS[i], bySector[i] / rate));
        }
        out.printf("   at %.2f: pop %,d, %,d homes for %,.0f households%n", rate,
                g.getPopulationManager().getPopulation(),
                g.getBuildingManager().getTotalHomes(), g.getFamilies().totalHouseholds());
        out.println(sb);
        return g;
    }

    /** What a foreign basket costs in local money at a given rate. */
    static double worldFoodPrice(double rate) throws Exception {
        Path dir = TempDirs.create("foreigncheck-px" + (int) (rate * 100));
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            g.run();
            g.getForeignAccounts().pinRate(rate);
            g.getEconomyManager().setExchangeRate(rate);
        } finally {
            System.setOut(out);
        }
        /*
         * What a person-month of food costs to land, at this rate: the shelf
         * priced at the reference household's quantities. One good's price
         * would have done the same job while FOOD existed; thirteen goods need
         * a basket, and the reference one is the only basket that does not
         * depend on the city that is being measured.
         */
        double bill = 0;
        for (Good fg : ham.citybuildersim.sectors.Retail.SHELF) {
            Consumption.Item it = g.getConsumption().byKey(fg.name());
            double p = g.getMarkets().get(fg).importPrice();
            if (it != null && p > 0) bill += it.referenceKg() * p;
        }
        return bill;
    }

    /** The border prices of every shelf good at a pinned rate, read at the month the rate is struck: [0] what the world pays for one (exportPrice()), [1] what one costs landed (importPrice()), in local money, NaN where the world will not trade it. */
    static double[][] borderPrices(double rate) throws Exception {
        Path dir = TempDirs.create("foreigncheck-border" + (int) (rate * 100));
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            g.run();
            g.getForeignAccounts().pinRate(rate);
            g.getEconomyManager().setExchangeRate(rate);
        } finally {
            System.setOut(out);
        }
        double[][] prices = new double[2][ham.citybuildersim.sectors.Retail.SHELF.length];
        for (int i = 0; i < prices[0].length; i++) {
            GoodsMarket m = g.getMarkets().get(ham.citybuildersim.sectors.Retail.SHELF[i]);
            prices[0][i] = m.exportPrice();
            prices[1][i] = m.importPrice();
        }
        return prices;
    }

    static double lastCash;

    /** One deterministic city, played the same way twice. */
    static long run(Path dir) throws Exception {
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        g.run();
        // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
        // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
        // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
        g.setCashForTest(Founding.WEALTHY_CASH);
        g.getLandManager().setOwnedSqFt(20_000_000);
        g.buildStack(template(g, "House"), 300, false);
        g.buildStack(template(g, "Convenience Store"), 6, false);
        g.buildStack(template(g, "Construction Depot"), 4, false);
        g.buildStack(template(g, "Coal Power Plant"), 1, false);
        g.simulateMonths(90);
        lastCash = g.getCash();
        return g.getPopulationManager().getPopulation();
    }

    /* ============ 15. what the Trade tab reads (0.7.35) ============
     *
     * The tab's redesign drew several of its figures as its own arithmetic -
     * the month's move by force, the cover a purchase would buy, three parity
     * verdicts for one rate - and they are model reads now. CAUSED: section
     * 13's deficit city, its parity struck above its rate and its market
     * seeded, and a vault too thin for three months of imports.
     *
     * RESTATED FOR XR1. The push, the drift and the pull the tab drew were
     * previews of the next reprice; the float's readers are pure (gate(),
     * balanceTarget(), coverTarget(), getFairLevel(), deviationFromFair(),
     * getParityTrend()) and last month's six moves (getMove*()) are struck by
     * the reprice. The premise stays: what the tab draws is the move the reprice
     * made - the six add to it - and drawing it changes nothing.
     */
    static void whatTheTradeTabReads() {
        out.println("\n--- and the Trade tab's readings are the model's ---");

        final double trade = 6_000, gdp = 40_000;
        ForeignAccounts fx = new ForeignAccounts();
        assertTrue("a city just founded has no month counted yet", !fx.isMonthCounted());
        for (int m = 0; m < TRADED_BEFORE + 12; m++) fx.takeMonth(month(trade / 3, trade * 2 / 3), gdp);
        assertTrue("...and once a month is taken, it has", fx.isMonthCounted());
        fx.setMarketSeed(20_261_021L);
        fx.setParity(1.2, 1.0, 0, 0);
        fx.setRealRateDifferential(.01);
        fx.buyReserves(fx.monthlyImports() * ForeignAccounts.COMFORTABLE_COVER * 2);

        /*
         * THE MONTH'S MOVE IN ITS SIX PARTS. The reprice strikes parity's trend,
         * the real rate, the balance, the cover, the interventions and the market,
         * and the six add to the move it made - the rate's log move, through the
         * defence and whatever else the month did.
         */
        double before = fx.getRate();
        // New in XR1: the vault bought above is dealing under test here - the rate feels it at this reprice.
        assertTrue("fixture: the treasury has dealt since the last reprice", fx.getDealtSinceReprice() > 0);
        fx.repriceCurrency();
        assertTrue("the next reprice felt it: nothing is pending, and the interventions moved the rate",
                fx.getDealtSinceReprice() == 0 && fx.getMoveIntervention() != 0);
        // (b) replaces "the push and the pull the tab draws add to the move it draws" and the anchored-drift
        // fixture and sum after it ("fixture: an anchored drift handed to the currency...", "the push, the drift and
        // the pull the tab draws add to the move it draws", "...the drift in it"): section 5's XR1 row retires
        // "REVERSION's pull, the anchored drift, RATE_PULL's push"; spec 3.1 shows each piece "as a line of its own"
        // and board 1 "what moved it this month in five lines that sum to the month's move" (six here, the market
        // being the sixth). The preview block of section 13 ("previewing the push leaves the month's pressure as
        // recorded" and its four neighbours) is retired with previewPressure() on the same row; its premise, that a
        // screen's read does not rewrite the month, is carried by the readers line below.
        double[] six = { fx.getMoveTrend(), fx.getMoveGap(), fx.getMoveBalance(), fx.getMoveCover(),
                fx.getMoveIntervention(), fx.getMoveMarket() };
        assertTrue("fixture: the month moved parity's trend, the real rate, the balance, the interventions and the market",
                six[0] != 0 && six[1] != 0 && six[2] != 0 && six[4] != 0 && six[5] != 0);
        double sum = 0;
        for (double v : six) sum += v;
        out.printf("   trend %+.5f, gap %+.5f, balance %+.5f, cover %+.5f, interventions %+.5f, market %+.5f: the rate %.6f -> %.6f%n",
                six[0], six[1], six[2], six[3], six[4], six[5], before, fx.getRate());
        close("the six moves the tab draws add to the move it draws", sum, fx.getLastMove(), 1e-15);
        close("...and the month's reprice moves the rate by exactly that", Math.log(fx.getRate() / before), fx.getLastMove(), 1e-12);
        close("...and the rate sits off its fair level by the market and the interventions alone",
                Math.log(1 + fx.deviationFromFair()), fx.gate() * fx.getMarket() + fx.getInterventionFelt(), 1e-12);

        /*
         * ...AND DRAWING IT CHANGES NOTHING: every reader the tab calls, called, and
         * the rate, the vault, the moves and the market are as they were.
         */
        double rate = fx.getRate(), vault = fx.getReservesUsd(), market = fx.getMarket(), felt = fx.getInterventionFelt();
        long draws = fx.getMarketDraws();
        double[] moves = { fx.getMoveTrend(), fx.getMoveGap(), fx.getMoveBalance(), fx.getMoveCover(),
                fx.getMoveIntervention(), fx.getMoveMarket(), fx.getLastMove(), fx.getLastWouldBeMove() };
        fx.gate();
        fx.balanceTarget();
        fx.coverTarget();
        fx.getFairLevel();
        fx.deviationFromFair();
        fx.getParityTrend();
        fx.getTrendSlope();
        fx.getGapTarget();
        fx.getGapReached();
        fx.getBalanceReached();
        fx.getCoverReached();
        fx.getInterventionFelt();
        fx.getGdpTrailing();
        boolean same = fx.getRate() == rate && fx.getReservesUsd() == vault && fx.getMarket() == market
                && fx.getInterventionFelt() == felt && fx.getMarketDraws() == draws
                && fx.getMoveTrend() == moves[0] && fx.getMoveGap() == moves[1] && fx.getMoveBalance() == moves[2]
                && fx.getMoveCover() == moves[3] && fx.getMoveIntervention() == moves[4]
                && fx.getMoveMarket() == moves[5] && fx.getLastMove() == moves[6] && fx.getLastWouldBeMove() == moves[7];
        assertTrue("the readers the tab calls change nothing: the rate, the vault, the moves and the market are as they were", same);

        double before2 = fx.getRate();
        fx.repriceCurrency();
        close("a second month's six moves add to its move, too",
                fx.getMoveTrend() + fx.getMoveGap() + fx.getMoveBalance() + fx.getMoveCover()
                        + fx.getMoveIntervention() + fx.getMoveMarket(), Math.log(fx.getRate() / before2), 1e-12);
        fx.pinRate(fx.getRate());
        fx.repriceCurrency();
        // (a) measured the new way (the preview is retired, the last move is the nearest reading): a pinned rate's move is nothing.
        close("a pinned rate's previewed move is nothing", Math.abs(fx.getLastMove()), 0, 0);
        close("...and nothing is drawn from the market for it", fx.getMarketDraws(), draws + 1, 0);

        /*
         * ...AND A LOADED CITY READS THE MONTH IT WAS SAVED IN (0.7.46, A2;
         * the Trade spec's D4). The save carries the month's flows now, so
         * the month is counted after the load. Until 0.7.46 the two labels
         * here read "a city loaded from it has no month counted yet" and
         * "its month's exports read nothing until one is": the premise moved
         * with the fix, and it still holds for a save from before the flows.
         */
        ForeignAccounts loaded = new ForeignAccounts();
        loaded.restore(fx.toSaveArray());
        assertTrue("fixture: the city sold abroad the month it was saved", fx.getExports() > 0);
        assertTrue("fixture: ...and the treasury bought dollars in it", fx.getBoughtThisMonth() > 0);
        boolean sameMonth = Double.compare(loaded.getExports(), fx.getExports()) == 0
                && Double.compare(loaded.tradeImports(), fx.tradeImports()) == 0
                && Double.compare(loaded.getForeignInterest(), fx.getForeignInterest()) == 0
                && Double.compare(loaded.getFinancialIn(), fx.getFinancialIn()) == 0
                && Double.compare(loaded.getFinancialOut(), fx.getFinancialOut()) == 0
                && Double.compare(loaded.valuationChange(), fx.valuationChange()) == 0
                && Double.compare(loaded.getBoughtThisMonth(), fx.getBoughtThisMonth()) == 0
                && Double.compare(loaded.getSoldThisMonth(), fx.getSoldThisMonth()) == 0;
        assertTrue("a freshly loaded city reads the month's balance of payments the live one read", sameMonth);
        assertTrue("the month is counted after a load of a save that carried it", loaded.isMonthCounted());
        ForeignAccounts older = new ForeignAccounts();
        older.restore(java.util.Arrays.copyOf(fx.toSaveArray(), 37));
        assertTrue("a city loaded from a save before the month's flows has no month counted yet", !older.isMonthCounted());
        close("...and its month's exports read nothing until one is", older.getExports(), 0, 0);

        /* THE ONE PARITY RULE, either side, at its own constants. */
        double w = ForeignAccounts.PARITY_WATCH, f = ForeignAccounts.PARITY_FAR;
        assertTrue("short of the watch line either side is near",
                ForeignAccounts.parityLevel(w - 1e-9) == 0 && ForeignAccounts.parityLevel(-(w - 1e-9)) == 0);
        assertTrue("...at it, either side, a watch",
                ForeignAccounts.parityLevel(w) == 1 && ForeignAccounts.parityLevel(-w) == 1);
        assertTrue("...and at the far line, either side, far",
                ForeignAccounts.parityLevel(f) == 2 && ForeignAccounts.parityLevel(-f - 1) == 2);

        /* THE COVER: its verdict at its constants, and what a purchase buys. */
        assertTrue("under the thin line is the cover's red",
                ForeignAccounts.coverLevel(ForeignAccounts.THIN_COVER - 1e-9) == 2);
        assertTrue("...at it, amber, until the comfortable line",
                ForeignAccounts.coverLevel(ForeignAccounts.THIN_COVER) == 1
                        && ForeignAccounts.coverLevel(ForeignAccounts.COMFORTABLE_COVER - 1e-9) == 1);
        assertTrue("...and from there on, nothing to say",
                ForeignAccounts.coverLevel(ForeignAccounts.COMFORTABLE_COVER) == 0);
        ForeignAccounts thin = new ForeignAccounts();
        for (int m = 0; m < 24; m++) thin.takeMonth(month(trade / 3, trade * 2 / 3), gdp);
        thin.buyReserves(thin.monthlyImports() * .5);
        assertTrue("fixture: a vault of half a month of imports", Math.abs(thin.importCover() - .5) < 1e-9);
        double need = thin.toCover(ForeignAccounts.THIN_COVER);
        close("buying what the tab says three months need ...", thin.coverWith(need), ForeignAccounts.THIN_COVER, 1e-9);
        thin.buyReserves(need);
        close("...buys exactly that cover", thin.importCover(), ForeignAccounts.THIN_COVER, 1e-9);
        close("...after which it needs nothing more", thin.toCover(ForeignAccounts.THIN_COVER), 0, 1e-9);
        close("and selling it all leaves no cover", thin.coverWith(-thin.getReserves()), 0, 0);
    }
}
