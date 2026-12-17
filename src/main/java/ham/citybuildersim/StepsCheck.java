package ham.citybuildersim;

import ham.citybuildersim.ui.BuildTiles;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.Ladder;
import javafx.application.Platform;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * Magnitude controls follow the figure and bond lots follow the month's money.
 *
 * WHAT THIS HAS TO PROVE (SZ1):
 * 1. Empty, small, large and billion-sized figures follow one leading-digit
 *    rule, with no duplicate step and no step below the caller's least.
 * 2. Every instrument's dial is priced at 1900, reference and hyperinflated
 *    levels, with positive round lots and the minimum-issue cap caused.
 * 3. The city's live lot API reads its price index, currency unit and minimum.
 * 4. Real presses on a large building card and a large fund transfer move
 *    large figures, and the card's next labels follow the new magnitude.
 * 5. (UX7) On Build's page a count typed on a tile that is folded or filtered
 *    away is an order of the page: the bar, its keys' caption, Enter and
 *    Backspace have it; what empties a page is said; a ring opened from
 *    another screen is on show whatever was filtered; a billion of three
 *    kinds is three billion.
 * Restoring the old fixed lots or fixed UI steps must fail this harness.
 */
public final class StepsCheck {
    static int fails;
    static PrintStream out;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-88s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected) {
        check(label + " (" + actual + " against " + expected + ")",
                Math.abs(actual - expected) <= Math.max(Math.abs(expected), 1) * 1e-12);
    }

    static void countSteps(String label, double value, double... expected) {
        check(label, Arrays.equals(MagnitudeSteps.count(value), expected));
    }

    static void moneySteps() {
        Denomination denomination = new Denomination();
        check("the money minimum replaces both small steps without a duplicate",
                Arrays.equals(MagnitudeSteps.money(7, 50, denomination), new double[] {50}));
        check("the fine money step respects a fractional minimum",
                Arrays.equals(MagnitudeSteps.money(7, .25, denomination), new double[] {1, .25}));
        double quantity = 23_000, foundingMinimum = 250;
        for (double factor : new double[] {1, 40, 1_000}) {
            denomination = new Denomination();
            if (factor > 1) denomination.lop(factor);
            check("the money minimum follows the unit at " + factor,
                    Arrays.equals(MagnitudeSteps.money(0, foundingMinimum, denomination),
                            new double[] {foundingMinimum / factor}));
            check("both money steps follow the unit at " + factor,
                    Arrays.equals(MagnitudeSteps.money(quantity / factor, foundingMinimum, denomination),
                            new double[] {10_000 / factor, 1_000 / factor}));
            double reach = foundingMinimum / factor / 2;
            check("a reach below the scaled minimum stays in today's money at " + factor,
                    Arrays.equals(MagnitudeSteps.money(0, foundingMinimum, denomination, reach), new double[] {reach}));
            countSteps("the count keeps the same steps at " + factor, quantity, 10_000, 1_000);
        }
    }

    /** The slider and button-only paths both require a grid with an explicit unit. */
    static void ladderGrids() throws ClassNotFoundException {
        check("closed Ladder and Grid constructors prevent raw numeric construction",
                Arrays.stream(Ladder.class.getDeclaredConstructors()).allMatch(c -> Modifier.isPrivate(c.getModifiers())
                        && Arrays.asList(c.getParameterTypes()).contains(Ladder.Grid.class))
                && Arrays.stream(Ladder.Grid.class.getDeclaredConstructors()).allMatch(c -> Modifier.isPrivate(c.getModifiers())));
        check("the only Ladder factories are the dimensionless and denomination-aware grids",
                Arrays.stream(Ladder.class.getDeclaredMethods())
                        .filter(m -> Modifier.isStatic(m.getModifiers()))
                        .filter(m -> m.getReturnType() == Ladder.class || m.getReturnType() == Ladder.Grid.class)
                        .allMatch(m -> m.getReturnType() == Ladder.Grid.class && switch (m.getName()) {
                            case "dimensionless" -> Arrays.equals(m.getParameterTypes(),
                                    new Class<?>[] {double.class, double.class, double.class});
                            case "money" -> Arrays.equals(m.getParameterTypes(),
                                    new Class<?>[] {double.class, double.class, double.class, Denomination.class});
                            default -> false;
                        }));
        String policy = "ham.citybuildersim.ui.PolicyScreen";
        ClassLoader loader = StepsCheck.class.getClassLoader();
        Class<?> lever = Class.forName(policy + "$Lever", false, loader);
        check("every policy lever, staged slider and currency stepper accepts a typed grid",
                Arrays.stream(lever.getDeclaredConstructors())
                        .allMatch(c -> Arrays.asList(c.getParameterTypes()).contains(Ladder.Grid.class))
                && Arrays.stream(Class.forName(policy, false, loader).getDeclaredMethods())
                        .filter(m -> Set.of("ownLadder", "stepper").contains(m.getName()))
                        .allMatch(m -> Arrays.asList(m.getParameterTypes()).contains(Ladder.Grid.class)));

        for (double unit : new double[] {1, 40, 1000, Denomination.MAX_UNIT}) {
            Denomination denomination = new Denomination();
            if (unit > 1) denomination.lop(unit);
            Ladder.Grid money = Ladder.money(5, 5000, 5, denomination);
            Ladder.Grid count = Ladder.dimensionless(5, 5000, 5);
            check("a money grid scales each bound and step once at " + unit,
                    money.min() == 5 / unit && money.max() == 5000 / unit && money.step() == 5 / unit);
            check("a dimensionless grid preserves its numbers at " + unit,
                    count.min() == 5 && count.max() == 5000 && count.step() == 5);
        }
    }

    static boolean round(double lot) {
        if (!(lot > 0) || !Double.isFinite(lot)) return false;
        double leading = lot / Math.pow(10, Math.floor(Math.log10(lot)));
        return Math.abs(leading - 1) < 1e-10 || Math.abs(leading - 2) < 1e-10 || Math.abs(leading - 5) < 1e-10;
    }

    static <T> T fx(java.util.concurrent.Callable<T> call) throws Exception {
        FutureTask<T> task = new FutureTask<>(call);
        Platform.runLater(task);
        return task.get(60, TimeUnit.SECONDS);
    }

    /** Every component changes equally, so the model's actual basket has this price ratio regardless of its weights. */
    static void uniformPrices(Game game, double level, int month) {
        double[] prices = new double[PriceIndex.COMPONENTS], spends = new double[PriceIndex.COMPONENTS];
        double[] fees = new double[PriceIndex.FEE_LINES], feeSpends = new double[PriceIndex.FEE_LINES];
        Arrays.fill(prices, level);
        Arrays.fill(fees, level);
        Arrays.fill(spends, 1);
        Arrays.fill(feeSpends, 1);
        game.getPriceIndex().takeMonth(prices, spends, fees, feeSpends, month);
    }

    static long site(Game g, String name) { return g.getBuildingManager().underConstructionByName(name); }

    /** Whether a run of five of a kind is placed at once: its ground, its licences and the cash are there. */
    static boolean goes(Game g, BuildTiles.Tile t) {
        BuildCard.VerdictKind v = BuildCard.verdict(g, t.template(), 5).kind();
        return v == BuildCard.VerdictKind.MONTHS && !t.template().isBridge() && !t.template().standsAtSea();
    }

    /** Section 5: Build's page in the panel, its families folded and its filters pressed as a player presses them. */
    static void hiddenOrders(Game game) throws Exception {
        out.println("--- 5. Build's page: a count on a tile not drawn is an order, what empties it is said, a ring opened is on show ---");
        fx(() -> {
            game.setCashForTest(Founding.WEALTHY_CASH * 100);
            game.getLandManager().setOwnedSqFt(game.getLandManager().getOwnedSqFt() + 1e9);
            KeptBench bench = new KeptBench(game);
            bench.narrow(true);
            BuildAdvice.Category industry = BuildAdvice.category(BuildAdvice.INDUSTRY);
            BuildTiles.Page tiles = BuildTiles.of(game, industry, CityNeeds.measure(game, CityNeeds.PLAIN));
            // Three kinds that go ahead, the first of one family and the others of two more.
            java.util.List<BuildTiles.Tile> pick = new java.util.ArrayList<>();
            java.util.List<String> families = new java.util.ArrayList<>();
            for (BuildTiles.Fold f : tiles.folds()) for (BuildTiles.Tile t : f.tiles()) {
                if (pick.size() == 3 || families.contains(f.family().label()) || t.onSite().all() > 0 || !goes(game, t)) continue;
                pick.add(t);
                families.add(f.family().label());
            }
            check("fixture: three of Industry's kinds go ahead, of three families " + families, pick.size() == 3);
            if (pick.size() < 3) return null;
            String x = pick.get(0).name(), y = pick.get(1).name(), z = pick.get(2).name();
            KeptBench.Page page = bench.build("UX7 hidden orders", BuildAdvice.INDUSTRY, Map.of());
            bench.home(page);
            bench.drawKept(page);
            check("fixture: " + y + "'s tile clicked is the foot's card", bench.buildClick(y) && y.equals(bench.buildPicked()));
            bench.drawKept(page);
            bench.buildType("2");
            bench.buildClick(x);
            bench.drawKept(page);
            check("fixture: " + families.get(0) + "'s header pressed folds it, " + x + "'s card still at the foot", bench.buildPressFamily(families.get(0)));
            bench.drawKept(page);
            check("...its tile not drawn", !bench.buildTileNames().contains(x) && bench.buildTileNames().contains(y) && x.equals(bench.buildPicked()) && bench.buildField() != null);
            bench.buildType("5");
            check("A COUNT TYPED ON A FOLDED TILE IS IN THE BAR with the other's", bench.buildBarSays("5 × " + x) && bench.buildBarSays("2 × " + y));
            check("...and on its family's header, the page not drawn again", bench.buildFamilySays(families.get(0), "×5") && !bench.buildFamilySays(families.get(1), "×2"));
            bench.buildClick(y);
            bench.drawKept(page);
            bench.buildType("");
            check("...and alone, the keys' caption on the page", bench.buildBarSays("5 × " + x) && bench.buildHint());
            check("...the header's count there after a draw", bench.buildFamilySays(families.get(0), "×5"));
            check("BACKSPACE CLEARS IT", bench.buildBackspace() && bench.buildOrdered(x) == 0 && !bench.buildHint());
            check("...on the header too", !bench.buildFamilySays(families.get(0), "×5") && !bench.buildFamilySays(families.get(0), "×0"));
            bench.buildType("2");
            bench.buildPick(x);
            bench.drawKept(page);
            bench.buildType("5");
            long wasX = site(game, x), wasY = site(game, y);
            boolean built = quiet(bench::buildEnter);
            check("ENTER PLACES IT, as the tip on Build says: 5 " + x + " and 2 " + y + " (" + (site(game, x) - wasX) + ", " + (site(game, y) - wasY) + ")",
                    built && site(game, x) == wasX + 5 && site(game, y) == wasY + 2 && bench.buildOrdered(x) == 0);
            bench.drawKept(page);

            bench.buildPressFamily(families.get(0));
            bench.drawKept(page);
            bench.buildClick(z);
            bench.drawKept(page);
            check("fixture: the city's own pressed, with none of " + z + " on its order", bench.buildPress("City orders"));
            bench.drawKept(page);
            check("...its tile is not drawn, the one the city ordered is, and its card is at the foot", !bench.buildTileNames().contains(z) && bench.buildTileNames().contains(x)
                    && z.equals(bench.buildPicked()) && bench.buildField() != null);
            bench.buildType("4");
            long wasZ = site(game, z);
            bench.buildPick(x);
            bench.drawKept(page);
            check("...and one filtered away is too", bench.buildBarSays("4 × " + z) && bench.buildHint());
            boolean four = quiet(bench::buildEnter);
            check("...and Enter places it (" + (site(game, z) - wasZ) + ")", four && site(game, z) == wasZ + 4);

            // What empties a page: a category with kinds needed now and none of the city's.
            String empty = null;
            for (BuildAdvice.Category c : BuildAdvice.categories()) {
                if (c.cityBuilds() || empty != null) continue;
                BuildTiles.Page p = BuildTiles.of(game, c, CityNeeds.measure(game, CityNeeds.PLAIN));
                if (p.count(BuildTiles.Show.NEEDED, false) > 0 && p.count(BuildTiles.Show.ALL, true) == 0) empty = c.name();
            }
            check("fixture: a market page with kinds needed now and none of the city's (" + empty + ")", empty != null);
            bench.buildOpen(empty == null ? BuildAdvice.INDUSTRY : empty);
            bench.drawKept(page);
            check("fixture: Needed now pressed, with the city's own on", bench.buildPress("Needed now"));
            bench.drawKept(page);
            check("...the page is empty", bench.buildTileNames().isEmpty());
            check("AN EMPTY PAGE DOES NOT SAY THE CITY IS SHORT OF NOTHING where it is the city's own that empties it", !bench.buildBarSays("short of nothing") && !bench.buildBarSays("No buildings in this category are listed under Needed now."));
            check("...it names what hides the rest", bench.buildBarSays("No buildings match these filters") && bench.buildBarSays("Needed now, City orders"));

            // A ring opened from another screen, the filters of another page still on.
            String city = null;
            int at = -1;
            String kind = null;
            for (BuildAdvice.Category c : BuildAdvice.categories()) {
                if (!c.cityBuilds() || at >= 0) continue;
                for (BuildTiles.Fold f : BuildTiles.of(game, c, CityNeeds.measure(game, CityNeeds.PLAIN)).folds()) for (BuildTiles.Cluster k : f.clusters()) {
                    if (at >= 0 || k.measure() == null || k.tiles().stream().anyMatch(BuildTiles.Tile::needed)) continue;
                    city = c.name();
                    at = BuildAdvice.measuresOf(city).indexOf(k.measure());
                    kind = k.tiles().get(0).name();
                }
            }
            check("fixture: a ring none of whose kinds is needed now (" + city + ", " + kind + ")", at >= 0);
            if (at < 0) return null;
            bench.buildOpen(city);
            bench.drawKept(page);
            check("...the filter still on hides its group whole", !bench.buildTileNames().contains(kind));
            bench.buildOpenOn(city, at);
            bench.drawKept(page);
            check("A RING OPENED FROM ANOTHER SCREEN IS ON SHOW, whatever was filtered", bench.buildTileNames().contains(kind));

            // The catalogue's own columns, pressed, and what the panel makes of them.
            bench.home(page);
            bench.drawKept(page);
            java.util.List<String> order = bench.buildTileNames();
            bench.narrow(false);
            bench.drawKept(page);
            check("fixture: wide, the column of names pressed", bench.buildPress("BUILDING"));
            bench.drawKept(page);
            java.util.List<String> byName = bench.buildTileNames();
            bench.narrow(true);
            bench.drawKept(page);
            check("a sort of the catalogue's own columns orders the catalogue", !byName.equals(order) && new java.util.HashSet<>(byName).equals(new java.util.HashSet<>(order)));
            check("...and leaves the panel, whose menu has none such, in the game's order", bench.buildTileNames().equals(order) && bench.buildBarShows("Sort ▾"));

            // A count as long as a field takes, of three kinds.
            bench.home(page);
            bench.drawKept(page);
            for (String n : new String[] { x, y, z }) {
                bench.buildPick(n);
                bench.drawKept(page);
                bench.buildType("1000000000");
            }
            check("fixture: a billion of each of three kinds is typed", bench.buildOrdered(x) == 1_000_000_000L && bench.buildOrdered(y) == 1_000_000_000L && bench.buildOrdered(z) == 1_000_000_000L);
            check("THEIR UNITS ARE THREE BILLION on the bar's button " + bench.buildPresses(), bench.buildPresses().stream().anyMatch(p -> p.startsWith("Build 3,000,000,000 ")));
            bench.buildType("999999999999999");
            check("...and no count is typed past a billion", bench.buildOrdered(z) == 1_000_000_000L);
            return null;
        });
    }

    static <T> T quiet(java.util.concurrent.Callable<T> call) throws Exception {
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            try { return call.call(); } finally { System.setOut(out); }
        }
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        out.println("--- 1. one magnitude rule, including the least step ---");
        countSteps("zero has just its least step", 0, 1);
        countSteps("seven steps by one", 7, 1);
        countSteps("3.4 billion steps by a billion and a tenth of one", 3.4e9, 1e9, 1e8);
        countSteps("just below a decade keeps the lower leading unit", Math.nextDown(1e15), 1e14, 1e13);
        moneySteps();
        ladderGrids();
        close("a count cannot wrap negative when increased", MagnitudeSteps.count(Long.MAX_VALUE, 1e18), Long.MAX_VALUE);
        close("a count cannot step below zero", MagnitudeSteps.count(7, -10), 0);

        out.println("--- 2. every lot dial, price levels and an active cap ---");
        String[] kinds = { "Note", "Term", "Serial", "Float", "Linked" };
        double[] dials = { BondMarket.BILL_LOT, BondMarket.BOND_LOT, BondMarket.AMORTIZING_LOT,
                           BondMarket.FLOATING_LOT, BondMarket.LINKED_LOT };
        for (int k = 0; k < kinds.length; k++) {
            String kind = kinds[k];
            close(kind + " selects its own dial", BondMarket.referenceLot(kind), dials[k]);
            for (double level : new double[] { PriceLevel.FACTOR, 1, 1e9 }) {
                double priced = dials[k] * level;
                close(kind + " model funding prices its dial exactly at level " + level,
                        BondMarket.fundingLot(kind, level, priced * 2), priced);
                double lot = BondMarket.issueLot(kind, level, priced * 2);
                check(kind + " at level " + level + " is positive and 1–2–5", round(lot));
                check(kind + " follows its dial at level " + level, lot <= priced && lot > priced / 2.5);
                double minimum = priced * .0037;
                close(kind + " model funding caps at the exact minimum",
                        BondMarket.fundingLot(kind, level, minimum), minimum);
                double capped = BondMarket.issueLot(kind, level, minimum);
                check(kind + " cap fixture is below the unconstrained lot", minimum < lot);
                check(kind + " capped lot is round and no larger than the minimum", round(capped) && capped <= minimum && capped > minimum / 2.5);
            }
            double minimumToday = dials[k] * .0037;
            close(kind + " model funding commutes with EP1's founding factor",
                    BondMarket.fundingLot(kind, PriceLevel.FACTOR, minimumToday * PriceLevel.FACTOR),
                    PriceLevel.FACTOR * BondMarket.fundingLot(kind, 1, minimumToday));
        }
        close("rounding just below a decade goes down", MagnitudeSteps.roundDown125(Math.nextDown(10.0)), 5);
        check("rounding just below five at a fractional decade keeps the two",
                MagnitudeSteps.roundDown125(Math.nextDown(5 * 1e-15)) == 2 * 1e-15);

        out.println("--- 3. the live city supplies its month's lot, with no saved lot ---");
        Game priceCity = new Game(GameFiles.scratch("steps-price-binding"));
        for (int month = 1; month <= PriceIndex.SETTLING_MONTHS; month++) uniformPrices(priceCity, 1, month);
        check("fixture: real shopping bases the basket after its own settling dial", priceCity.getPriceIndex().isBased());
        double largest = Arrays.stream(dials).max().orElseThrow();
        double level = priceCity.minimumIssueSize() / (largest * PriceLevel.FACTOR) / 100;
        uniformPrices(priceCity, level, PriceIndex.SETTLING_MONTHS + 1);
        close("fixture: the actual price index, rather than just a lot argument, moves", priceCity.getPriceIndex().getIndex(), level);
        double[] lowLots = Arrays.stream(kinds).mapToDouble(priceCity::issueLot).toArray();
        check("fixture: even the largest dial stays strictly below the cap after a tenfold price rise",
                largest * PriceLevel.FACTOR * level * 10 < priceCity.minimumIssueSize());
        uniformPrices(priceCity, level * 10, PriceIndex.SETTLING_MONTHS + 2);
        close("fixture: every price in the actual index rises tenfold", priceCity.getPriceIndex().getIndex(), level * 10);
        for (int k = 0; k < kinds.length; k++) {
            close(kinds[k] + " live lot follows the month's changed index", priceCity.issueLot(kinds[k]), lowLots[k] * 10);
        }

        Game game = new Game(GameFiles.scratch("steps-check"));
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            try { game.run(); } finally { System.setOut(out); }
        }
        for (String kind : kinds) {
            double priced = PriceLevel.FACTOR * game.getPriceIndex().getIndex() / game.getDenomination().getUnit();
            close(kind + " live local lot", game.issueLot(kind), BondMarket.issueLot(kind, priced, game.minimumIssueSize()));
            close(kind + " live model lot", game.fundingLot(kind), BondMarket.fundingLot(kind, priced, game.minimumIssueSize()));
            double usd = BondMarket.issueLot(game, kind, "USD");
            check(kind + " live dollar lot is round and within its own minimum", round(usd) && usd <= game.minimumIssueSizeIn("USD"));
            close(kind + " exact dollar funding converts back to local funding",
                    BondMarket.fundingLot(game, kind, "USD") * game.localPer("USD"), game.fundingLot(kind));
        }

        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            try {
                game.getAutoBuilder().setOn(false, null);
                game.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
                game.setRolloverCap(Auction.Cap.FILL);
                game.handleTBillLogic(game.minimumIssueSize() * 100, 1, game.issueLot("Note"), Auction.Cap.FILL);
                game.setCashForTest(0);
            } finally { System.setOut(out); }
        }
        Rollover.Plan plan = game.rolloverPlan();
        check("fixture: one month's paper really falls due and needs a rollover", plan.due() > 0 && plan.issues().size() == 1);
        if (plan.issues().size() == 1) {
            Rollover.Issue issue = plan.issues().get(0);
            DebtQuote expected = game.quoteTBill(issue.cash(), issue.term(), game.fundingLot("Note"), Auction.Cap.FILL);
            close("the real rollover plan uses the exact priced funding lot", issue.face(), expected.faceValue());
            int before = game.getDebtManager().getAuctionTally().auctionSales();
            try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
                System.setOut(quiet);
                try { game.toggleNextMonth(); } finally { System.setOut(out); }
            }
            int sales = game.getDebtManager().getAuctionTally().auctionSales() - before;
            check("the month's real rollover fires the auction (" + sales + " sales)", sales > 0 && game.getRollover().getLastIssued() > 0);
            close("the real sale books the plan's live-lot face", game.getRollover().getLastIssued(), expected.faceValue());
        }

        out.println("--- 4. actual building-card and fund-step presses at large figures ---");
        String down = KeptCheck.startJavaFx();
        if (down != null) {
            out.println("UI presses skipped: " + down);
        } else {
            try {
                fx(() -> {
                    KeptBench bench = new KeptBench(game);
                    bench.narrow(true);     // Build's page as the panel draws it
                    String building = "Walk-in Clinic";
                    KeptBench.Page page = bench.build("SZ1 large card", BuildAdvice.HEALTHCARE, Map.of(building, 23_000L));
                    bench.home(page);
                    bench.drawKept(page);
                    // UX7: the card's stepper is the count on the card at the foot, whose arrows step it by its leading unit.
                    bench.buildPick(building);
                    bench.drawKept(page);
                    int card = bench.buildTileNames().indexOf(building);
                    check("fixture has the large clinic order on its actual card", card >= 0 && bench.buildOrdered(building) == 23_000
                            && bench.buildField() != null && "23000".equals(bench.buildField().getText()));
                    if (card >= 0 && bench.buildField() != null) {
                        check("the large order's count takes the arrow up", bench.buildArrow(true));
                        close("that press adds 10,000 buildings", bench.buildOrdered(building), 33_000);
                        check("the tile's corner says it", "×33,000".equals(bench.buildMark(card)));
                        check("the arrow down takes them off", bench.buildArrow(false));
                        close("...back to 23,000", bench.buildOrdered(building), 23_000);
                        for (int i = 0; i < 8; i++) bench.buildArrow(true);
                        close("eight presses up cross the next decade", bench.buildOrdered(building), 103_000);
                        bench.buildArrow(true);
                        close("the same count's step is then 100,000", bench.buildOrdered(building), 203_000);
                        check("a count typed in short is its number", bench.buildType("1.5m") && bench.buildOrdered(building) == 1_500_000);
                        check("...and one typed with commas", bench.buildType("12,500") && bench.buildOrdered(building) == 12_500);
                        check("...and what is no count is none", bench.buildType("many") && bench.buildOrdered(building) == 0);
                    }
                    // UX22: in the panel the fund's rules, and with them PAY IN, DRAW OUT's steps, are docked beside it, which a bench without a frame cannot draw; wide they stand in the page's own column.
                    bench.narrow(false);
                    KeptBench.Page fund = bench.finances("SZ1 fund", "The city's fund", "Rules & cash");
                    bench.home(fund);
                    bench.fundAsk(3.4e9);
                    bench.drawKept(fund);
                    double[] by = MagnitudeSteps.money(bench.fundAsk(), KeptBench.fundMoneyStep(), game.getDenomination());
                    int presses = 0;
                    for (String label : bench.fundStepLabels()) {
                        double before = bench.fundAsk();
                        check("fund step label can be pressed: " + label, bench.pressChip(label));
                        double moved = bench.fundAsk() - before;
                        check("the fund press moves a leading unit or its tenth", moved == by[0] || moved == by[1]);
                        presses++;
                    }
                    check("the actual fund has exactly two positive magnitude steps", presses == by.length);
                    return null;
                });
                hiddenOrders(game);
            } finally { Platform.exit(); }
        }
        out.println("StepsCheck: " + fails + " failures");
        System.exit(fails);
    }
}
