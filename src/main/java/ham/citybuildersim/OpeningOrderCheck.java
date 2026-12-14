package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.SpreadPlanner;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** R7. Quote the batch, deliver it through the building queue, and measure the crew the owner pays. */
public final class OpeningOrderCheck {
    private static final int HANDS = JobType.NO_DIPLOMA.ordinal();
    private static final int WATCH = JobType.DIPLOMA.ordinal();
    private static final String SCANNER = "barcode-scanner";
    private static final String MILKER = "milking-machine";
    private static final double BUYING_WAGE = .0109;
    private static final double MACHINERY_MARK = .55;
    private static int failed;

    private OpeningOrderCheck() { }

    public static void main(String[] args) throws Exception {
        Set<String> selected = Set.of(args);
        if (selected.isEmpty() || selected.contains("horses")) {
            horseOpening();
            tractorWatchOpening();
        }
        if (selected.isEmpty() || selected.contains("scanner")) groceryScanner();
        if (selected.isEmpty() || selected.contains("milker")) milkingMachine();
        if (selected.isEmpty() || selected.contains("floor")) farmFloorAndFinance();
        System.out.printf("%n%d FAILED%n", failed);
        if (failed > 0) System.exit(1);
    }

    private static void check(String label, boolean passed, String details) {
        if (!passed) failed++;
        System.out.printf("%s %s (%s)%n", passed ? "PASS" : "FAIL", label, details);
    }

    private static boolean near(double expected, double actual) {
        return Double.isFinite(actual) && Math.abs(expected - actual) <= 1e-8 * Math.max(1, Math.abs(expected));
    }

    private static Game town(String label, int month) throws Exception {
        Game city = new Game(GameFiles.scratch("opening-order-" + label));
        HistoricalRecipeCheck.silent(() -> city.newGame(Founding.defaults().withUnfitted(true)));
        city.getLandManager().setOwnedSqFt(200_000_000);
        city.setCashForTest(Founding.WEALTHY_CASH * 1000);
        if (month > 1) HistoricalRecipeCheck.allExcept(city, "");
        HistoricalRecipeCheck.at(city, month);
        MaterialsCheck.handWorkers(city);
        standing(city, "Construction Depot", 4, Set.of());
        ready(city);
        return city;
    }

    private static Set<String> pieces(BuildingsTemplate template) {
        Set<String> ids = new LinkedHashSet<>();
        for (Equipment piece : template.getEquipment()) ids.add(piece.getId());
        return ids;
    }

    private static BuildingsTemplate standing(Game city, String name, int count, Set<String> missing) {
        BuildingManager buildings = city.getBuildingManager();
        BuildingsTemplate template = buildings.getTemplateByName(name);
        BuildingsStacks stack = buildings.getStack(template);
        if (stack == null) {
            buildings.addStack(template, count, true);
            stack = buildings.getStack(template);
        } else {
            long current = stack.getQuantity();
            if (current > count) stack.removeQuantity(current - count);
            if (current < count) stack.increaseQuantity(count - current);
        }
        for (String id : pieces(template)) stack.setUnfitted(id, missing.contains(id) ? count : 0);
        ready(city);
        return template;
    }

    private static void ready(Game city) {
        HistoricalRecipeCheck.run(city);
        city.getEquipmentForms().apply(city);
    }

    private static void wages(Game city, double ordinary, double diploma) {
        double[] rates = city.getEconomyManager().getWageRates();
        Arrays.fill(rates, diploma);
        rates[HANDS] = ordinary;
        double[] peopleWages = city.getPopulationManager().getWagesPerType();
        System.arraycopy(rates, 0, peopleWages, 0, rates.length);
        double[] fill = city.getPopulationManager().getJobFillRate();
        Arrays.fill(fill, 1);
        city.getEconomyManager().updateWages(rates, new long[rates.length]);
        Sector builders = city.getSectors().construction();
        builders.updateJobFillRate(fill);
        builders.updateWages(rates, builders.postsPerTier());
    }

    private static long[] posts(Sector owner) { return owner.postsPerTier().clone(); }

    private static long[] difference(long[] before, long[] after) {
        long[] delta = new long[before.length];
        for (int i = 0; i < delta.length; i++) delta[i] = after[i] - before[i];
        return delta;
    }

    private static boolean matches(double[] quote, long[] staff) {
        for (int i = 0; i < staff.length; i++) if (!near(staff[i], quote[i])) return false;
        return true;
    }

    private static double fullPayroll(Game city, Sector owner) {
        double[] wages = city.getEconomyManager().getWageRates();
        double[] full = new double[wages.length];
        Arrays.fill(full, 1);
        owner.updateJobFillRate(full);
        owner.updateWages(wages, posts(owner));
        return owner.getPayroll();
    }

    private static String grades(long[] posts) { return posts[HANDS] + "/" + posts[WATCH]; }

    private static void finish(Game city, BuildingsTemplate template) {
        BuildingManager buildings = city.getBuildingManager();
        BuildingsStacks stack = buildings.getStack(template);
        for (int month = 0; month < 24 && stack.getUnderConstruction() > 0; month++) {
            HistoricalRecipeCheck.silent(() -> city.fitWhatFinished(buildings.advanceConstruction(1_000_000)));
        }
        ready(city);
    }

    /** Observe a specified lot through normal completion without using the investment estimate being tested. */
    private static long[] deliveredFit(Game city, BuildingsTemplate template, long n, Set<String> missing, Sector owner) {
        BuildingManager buildings = city.getBuildingManager();
        BuildingsStacks stack = buildings.getStack(template);
        long existing = stack.getQuantity();
        Map<String, Long> original = new HashMap<>(stack.getUnfittedView());
        buildings.addStack(template, n, false, Fitout.without(template, missing));
        finish(city, template);
        if (stack.getQuantity() != existing + n || stack.getUnderConstruction() != 0) {
            throw new AssertionError(template.getName() + " fixture did not deliver " + n);
        }
        long[] arrived = posts(owner);
        stack.removeQuantity(n);
        for (String id : pieces(template)) stack.setUnfitted(id, original.getOrDefault(id, 0L));
        ready(city);
        return arrived;
    }

    private static double quotedHorsePayroll(Game city, BuildingsTemplate farm) {
        Map<BuildingsTemplate, Long> order = Map.of(farm, 2L);
        BuildAdvice.Ahead opening = BuildAdvice.opening(city, 0);
        double charged = BuildAdvice.runningChange(city, Map.of(), order, opening);
        double[] salaries = city.getPopulationManager().getWagesPerType();
        double[] saved = salaries.clone();
        Arrays.fill(salaries, 0);
        try {
            return charged - BuildAdvice.runningChange(city, Map.of(), order, opening);
        } finally {
            System.arraycopy(saved, 0, salaries, 0, saved.length);
        }
    }

    private static void horseOpening() throws Exception {
        System.out.println("\n--- two horse farms beside a standing horse farm ---");
        Game city = town("horses", 1);
        BuildingsTemplate farm = standing(city, "Mixed Farm", 1, Set.of("tractor", MILKER, "autonomy-kit"));
        wages(city, .5, 2);
        Agriculture owner = city.getSectors().agriculture();
        long[] before = posts(owner);
        double paidBefore = fullPayroll(city, owner);
        double[] quoted = BuildAdvice.needs(city, Map.of(farm, 2L));
        double bill = quotedHorsePayroll(city, farm);
        Game.BuildResult ordered = city.buildStack(farm, 2, false);
        finish(city, farm);
        long[] after = posts(owner), opened = difference(before, after);
        double actual = fullPayroll(city, owner) - paidBefore;
        check("fixture delivers two unfitted Mixed Farms and hires the horse crew",
                ordered == Game.BuildResult.SUCCESS && before[HANDS] == 10 && after[HANDS] == 29
                        && city.getBuildingManager().getStack(farm).getUnfitted("tractor") == 3,
                grades(before) + " to " + grades(after));
        check("the card quotes the crew the two delivered horse farms hire",
                matches(quoted, opened), quoted[HANDS] + "/" + quoted[WATCH] + " vs " + grades(opened));
        check("the card quotes the fully staffed horse payroll change", near(actual, bill), bill + " vs " + actual);
    }

    private static void tractorWatchOpening() throws Exception {
        System.out.println("\n--- the sixth autonomous farm adds a paid diploma watch ---");
        Game city = town("tractor-watch", ResearchCatalog.knownFrom("FE8") + 300);
        BuildingsTemplate farm = standing(city, "Mixed Farm", 4, Set.of());
        Agriculture owner = city.getSectors().agriculture();
        wages(city, 2, 3);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .01);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.DIESEL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.PETROL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.CROPS, 2);
        city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
        city.setOrderGate(SpreadPlanner.ON_ITS_BORROWING);
        long[] before = posts(owner);
        double[] quote = BuildAdvice.needs(city, Map.of(farm, 2L));
        Game.BuildResult ordered = city.buildStack(farm, 2, false);
        finish(city, farm);
        long[] after = posts(owner), added = difference(before, after);
        BuildingsStacks stack = city.getBuildingManager().getStack(farm);
        boolean delivered = ordered == Game.BuildResult.SUCCESS && stack.getQuantity() == 6
                && stack.getUnfitted("autonomy-kit") == 0 && stack.getUnfitted("tractor") == 0;
        check("fixture finishes six autonomous tractors with one extra diploma watch",
                delivered && added[HANDS] == 2 && added[WATCH] == 3,
                grades(before) + " to " + grades(after) + ", " + stack.getUnfittedView());
        check("the card quotes the delivered operator and watch changes in the actual farm fleet",
                matches(quote, added), quote[HANDS] + "/" + quote[WATCH] + " vs " + grades(added));
    }

    private static void groceryScanner() throws Exception {
        System.out.println("\n--- the catalogue scanner invoice has distinct one- and two-store paybacks ---");
        Game city = scannerTown("scanner-pair");
        BuildingsTemplate shop = city.getBuildingManager().getTemplateByName("Small Grocery Store");
        Sector owner = city.getSectors().retail();
        long[] oneSaving = scannerSaving(city, shop, 1, owner);
        long[] pairSaving = scannerSaving(city, shop, 2, owner);
        check("whole posts substituted by one and two scanner openings",
                oneSaving[HANDS] == -9 && oneSaving[WATCH] == 9 && pairSaving[HANDS] == -22 && pairSaving[WATCH] == 19,
                grades(oneSaving) + " / " + grades(pairSaving));

        scanAt("low wages", city, shop, oneSaving, pairSaving, .005, false, false);
        scanAt("high wages", city, shop, oneSaving, pairSaving, .020, true, true);
        Scan crossing = scanAt("crossing", city, shop, oneSaving, pairSaving, BUYING_WAGE, false, true);
        double refitBefore = city.quoteFitting(shop.getEquipment(SCANNER));
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, 50);
        Scan stressed = scanAt("dear loose machinery", city, shop, oneSaving, pairSaving, BUYING_WAGE, false, true);
        double refitAfter = city.quoteFitting(shop.getEquipment(SCANNER));
        check("a large loose-machinery price move changes a refit, but not either attached opening invoice",
                refitAfter > refitBefore * 10 && near(crossing.one().attached(), stressed.one().attached())
                        && near(crossing.pair().attached(), stressed.pair().attached())
                        && near(crossing.one().total(), stressed.one().total()) && near(crossing.pair().total(), stressed.pair().total()),
                "refit " + refitBefore + " to " + refitAfter + ", quoted totals "
                        + crossing.one().total() + "/" + crossing.pair().total() + " to "
                        + stressed.one().total() + "/" + stressed.pair().total());

        buyScannerLot(city, shop, 2, 0);
        Game single = scannerTown("scanner-single");
        wages(single, 2 * BUYING_WAGE, BUYING_WAGE);
        buyScannerLot(single, single.getBuildingManager().getTemplateByName("Small Grocery Store"), 1, 1);
    }

    private static Game scannerTown(String label) throws Exception {
        Game city = town(label, ResearchCatalog.knownFrom("B5") + 300);
        standing(city, "Small Grocery Store", 1, Set.of());
        Sector owner = city.getSectors().retail();
        city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
        city.setOrderGate(SpreadPlanner.ON_ITS_BORROWING);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, MACHINERY_MARK);
        return city;
    }

    private static long[] scannerSaving(Game city, BuildingsTemplate shop, long n, Sector owner) {
        return difference(deliveredFit(city, shop, n, Set.of(SCANNER), owner), deliveredFit(city, shop, n, Set.of(), owner));
    }

    private record Lot(double attached, double total) { }
    private record Scan(Lot one, Lot pair) { }

    private static Scan scanAt(String label, Game city, BuildingsTemplate shop, long[] oneSaving, long[] pairSaving,
                               double wage, boolean onePays, boolean pairPays) {
        wages(city, 2 * wage, wage);
        return new Scan(scannerLot(label, city, shop, 1, oneSaving, wage, onePays),
                scannerLot(label, city, shop, 2, pairSaving, wage, pairPays));
    }

    private static Lot scannerLot(String label, Game city, BuildingsTemplate shop, long n, long[] jobs,
                                  double wage, boolean shouldPay) {
        Game.BuildQuote quote = city.quoteBuild(shop, n);
        double full = scannerSticker(city, shop, Set.of(), n);
        double bare = scannerSticker(city, shop, Set.of(SCANNER), n);
        double attached = (full - bare) / (1 - city.getEconomyManager().buildersSalesRate());
        double earnings = saving(jobs, 2 * wage, wage) * shop.getEquipment(SCANNER).getLifeMonths();
        boolean quotedFit = quote.fitout().comesWith(SCANNER);
        String lot = label + ", " + n + " stores";
        check(lot + ": physical payroll crosses the catalogue invoice as expected",
                attached > 0 && (earnings > attached) == shouldPay,
                "life earnings " + earnings + ", attached " + attached);
        check(lot + ": the tile is flat and both physical shell prices check against the quoted work",
                quote.prepCost == 0 && quote.worksCost == 0 && quote.bridgeCost == 0 && quote.deepWaterCost == 0
                        && near(quote.sticker, quotedFit ? full : bare),
                "quoted " + quote.sticker + ", fitted " + full + ", bare " + bare);
        check(lot + ": the opening quote buys scanners exactly when that lot pays",
                quotedFit == shouldPay, "scanner " + quotedFit + ", pays " + shouldPay);
        return new Lot(attached, quote.total);
    }

    /** Independently strike the catalogue shell as the builders bill it, at this same wage and queue. */
    private static double scannerSticker(Game city, BuildingsTemplate shop, Set<String> missing, long n) {
        double[] shell = FitoutCheck.shell(shop, missing);
        double scarce = city.getBuildingManager().orderPriceMultiplier(0, shell[1], n, shop);
        return FitoutCheck.nonMaterial(city, shell[0], shell[1]) * n * scarce;
    }

    private static void buyScannerLot(Game city, BuildingsTemplate shop, long n, long missing) {
        Game.BuildResult bought = city.buildStack(shop, n, false);
        finish(city, shop);
        BuildingsStacks stack = city.getBuildingManager().getStack(shop);
        check(n + " stores: the purchase delivers the quoted scanner decision",
                bought == Game.BuildResult.SUCCESS && stack.getQuantity() == 1 + n && stack.getUnfitted(SCANNER) == missing,
                bought + ", standing " + stack.getQuantity() + ", missing " + stack.getUnfitted(SCANNER));
    }
    private static double saving(long[] delta, double ordinary, double diploma) {
        return -ordinary * delta[HANDS] - diploma * delta[WATCH];
    }

    private static void milkingMachine() throws Exception {
        System.out.println("\n--- two farm openings must be ranked at their whole return ---");
        Game city = town("milkers", ResearchCatalog.knownFrom("PE18") + 300);
        HistoricalRecipeCheck.allExcept(city, "FE8");
        Set<String> equipped = Set.of("autonomy-kit");
        BuildingsTemplate farm = standing(city, "Mixed Farm", 1, Set.of(MILKER, "autonomy-kit"));
        Agriculture owner = city.getSectors().agriculture();
        BusinessInvestment plans = city.getBusinessInvestment();
        wages(city, 2, 1);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .01);
        city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
        city.setOrderGate(SpreadPlanner.ON_ITS_BORROWING);
        long[] before = posts(owner);
        long[] one = difference(before, deliveredFit(city, farm, 1, equipped, owner));
        long[] two = difference(before, deliveredFit(city, farm, 2, equipped, owner));
        double onePay = -saving(one, 2, 1), twoPay = -saving(two, 2, 1);
        check("fixture measures the delivered posts beside a tractor farm missing its milker",
                one[HANDS] == 2 && one[WATCH] == 1 && two[HANDS] == 3 && two[WATCH] == 2
                        && city.quoteBuild(farm, 2).fitout().without().equals(equipped),
                grades(one) + " / " + grades(two) + ", fit leaves " + city.quoteBuild(farm, 2).fitout().without());
        fillCropDemand(city, farm, 1.5);
        // Shift both estimates by the same per-farm charge. The one paid wage saved by the pair leaves an interval.
        GoodsMarket crops = city.getMarkets().get(Good.CROPS);
        crops.setWorldPrices(1, 0);
        double freight = -crops.netExportPrice();
        crops.setWorldPrices(1, (.25 + freight) / city.getMarkets().getExchangeRate());
        for (Good good : owner.goodsMade()) {
            GoodsMarket market = city.getMarkets().get(good);
            market.setLocalPrice(Math.max(0, market.netExportPrice()));
        }
        plans.setLicenceCost(candidate -> 0);
        double nativeBeforeCharge = plans.order(owner, farm, 1).profit();
        double charge = nativeBeforeCharge + (2 * onePay - twoPay) / 4;
        plans.setLicenceCost(candidate -> candidate.template() == farm ? charge - (2 * onePay - twoPay) / 2 : 0);
        BusinessInvestment.Decision control = plans.planMaker(owner, city);
        check("with the lower fee the same demand and labour support exactly two farm openings",
                control.build && control.template == farm && control.quantity == 2, control.quantity + " " + control.reason);
        plans.setLicenceCost(candidate -> candidate.template() == farm ? charge : 0);
        double exactOne = plans.order(owner, farm, 1).profit();
        double exactPair = plans.order(owner, farm, 2).profit();
        check("fixture puts one loss and two profit on the native order cash flows", charge > 0 && exactOne < 0 && exactPair > 0,
                exactOne + " / " + exactPair + ", charged " + charge);
        BusinessInvestment.Decision picked = plans.planMaker(owner, city);
        check("the farm maker selects the profitable pair even when the first opening alone loses",
                picked.build && picked.template == farm && picked.quantity == 2,
                picked.quantity + " " + picked.reason + ", builders " + city.getBuildingOutputAtEveryPost());
    }

    private static void fillCropDemand(Game city, BuildingsTemplate farm, double added) {
        Agriculture owner = city.getSectors().agriculture();
        Good crop = owner.planningGood();
        NewUnit unit = city.getBusinessInvestment().newUnit(farm, 1);
        GoodsMarket market = city.getMarkets().get(crop);
        double total = owner.getCapacity(crop) + owner.getPipeline(crop) + added * unit.makes(crop);
        double[] history = market.getTakenHistory();
        Arrays.fill(history, total);
        market.restoreTakenHistory(history);
        market.restoreStrike(0, 0, total);
        city.getBuildingManager().setTemplateKnown(t -> t == farm);
        city.getBusinessInvestment().setLandAvailable(city.getLandManager().getAvailableSqFt(), 0);
    }

    private static void farmFloorAndFinance() throws Exception {
        System.out.println("\n--- the export floor applies to the order left after financing ---");
        Game city = town("floor", 1);
        BuildingsTemplate farm = standing(city, "Mixed Farm", 1, Set.of("tractor", MILKER, "autonomy-kit"));
        Agriculture owner = city.getSectors().agriculture();
        BusinessInvestment plans = city.getBusinessInvestment();
        wages(city, .5, 2);
        fillCropDemand(city, farm, 1.8);
        NewUnit unit = plans.newUnit(farm, 1);
        double gross = 0;
        for (Good good : owner.goodsMade()) gross += unit.makes(good) * Math.max(0, city.getMarkets().get(good).netExportPrice());
        double feed = unit.makes(Good.CROPS) * Agriculture.HORSE_FEED_SHARE * city.getMarkets().get(Good.CROPS).netExportPrice();
        long[] base = posts(owner);
        long[] two = difference(base, deliveredFit(city, farm, 2, pieces(farm), owner));
        BusinessInvestment.OpeningOrder order = plans.order(owner, farm, 2);
        double nativeFloor = order.monthlyAtFarmFloor();
        double payroll = -saving(two, .5, 2);
        double runningWithoutPay = order.runningCosts() - order.payroll();
        double measured = 2 * (gross - feed - plans.standingCostOf(owner, farm)) - payroll - runningWithoutPay;
        check("the export floor values marketable harvest and the fully staffed horse payroll", near(measured, nativeFloor),
                nativeFloor + " vs " + measured + ", crop feed " + 2 * feed + ", payroll " + payroll);
        financeTrim();
    }

    private static void financeTrim() throws Exception {
        // This stage keeps local sales lucrative and sets an export-floor crossing for the exact orders.
        Game city = town("finance", ResearchCatalog.knownFrom("PE18") + 300);
        HistoricalRecipeCheck.allExcept(city, "FE8");
        Set<String> equipped = Set.of("autonomy-kit");
        BuildingsTemplate farm = standing(city, "Mixed Farm", 1, Set.of(MILKER, "autonomy-kit"));
        Agriculture owner = city.getSectors().agriculture();
        BusinessInvestment plans = city.getBusinessInvestment();
        EconomyManager economy = city.getEconomyManager();
        wages(city, 2, 1);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .01);
        fillCropDemand(city, farm, 1.8);
        plans.setOrderWaitOutput(null);
        var credit = economy.getBusinessDebtManager();
        credit.setPrimeRate(.08);
        credit.updateRates();
        double firstPrice = plans.order(owner, farm, 1).cashCost(), pairPrice = plans.order(owner, farm, 2).cashCost();
        double rate = credit.getRate(owner.key());
        double firstBar = plans.interestHurdle(firstPrice, rate), pairBar = plans.interestHurdle(pairPrice, rate);
        Good key = owner.planningGood();
        GoodsMarket crop = city.getMarkets().get(key);
        NewUnit unit = plans.newUnit(farm, 1);
        double cropOutput = unit.makes(key);
        BusinessInvestment.OpeningOrder opening = plans.order(owner, unit, 1);
        double upkeep = opening.runningCosts() - opening.payroll() + plans.standingCostOf(owner, farm);
        double harvest = 0;
        for (Good good : owner.goodsMade()) {
            if (good != key) harvest += unit.makes(good) * Math.max(0, city.getMarkets().get(good).netExportPrice());
        }
        long[] before = posts(owner);
        double singlePayroll = -saving(difference(before, deliveredFit(city, farm, 1, equipped, owner)), 2, 1);
        double pairPayroll = -saving(difference(before, deliveredFit(city, farm, 2, equipped, owner)), 2, 1);
        double singleFloorPrice = (firstBar + singlePayroll + upkeep - harvest) / cropOutput;
        double pairFloorPrice = (pairBar + pairPayroll + 2 * (upkeep - harvest)) / (2 * cropOutput);
        crop.setWorldPrices(100 * key.worldImportPrice(), 0);
        double transport = -crop.netExportPrice();
        double export = ((singleFloorPrice + pairFloorPrice) / 2 + transport) / city.getMarkets().getExchangeRate();
        crop.setWorldPrices(100 * key.worldImportPrice(), export);
        crop.setLocalPrice(100 * Math.max(1, crop.netExportPrice()));
        double sale = harvest + cropOutput * crop.netExportPrice();
        double firstAtFloor = sale - upkeep - singlePayroll;
        double pairAtFloor = 2 * (sale - upkeep) - pairPayroll;
        double cash = (firstPrice + pairPrice) / 2;
        double raise = OrderDoorCheck.raise(city, owner.key(), pairPrice);
        economy.setSectorCash(owner.key(), cash - raise - economy.getForeignAssets(owner.key()));
        credit.setCapitalRule(0, false);
        BusinessInvestment.Decision decision = owner.plan(plans, city);
        check("fixture prices rising demand and staffed builders for a farm pair",
                city.getBuildingOutputAtEveryPost() > 0 && city.getHouseholdsWantingAHome() == 0,
                "building points " + city.getBuildingOutputAtEveryPost()
                        + ", depot capacity " + city.getBuildingManager().getTotalConstructionCapacity()
                        + ", depot fill " + city.getSectors().construction().getAverageFill()
                        + ", households wanting homes " + city.getHouseholdsWantingAHome());
        check("fixture requests two, can finance one, and has an export floor crossing", decision.build && decision.quantity == 2
                        && !plans.servicesItsOwnDebt(firstAtFloor, firstPrice, rate)
                        && plans.servicesItsOwnDebt(pairAtFloor, pairPrice, rate),
                "cost " + firstPrice + "/" + pairPrice + ", cash " + cash + ", floor "
                        + firstAtFloor + "/" + pairAtFloor + ", bars " + firstBar + "/" + pairBar + ", " + decision.reason);
        BuildingsStacks stack = city.getBuildingManager().getStack(farm);
        long beforeSite = stack.getUnderConstruction();
        double[] actualTill = { Double.NaN };
        city.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision asked, double till, double perUnitProfit, Game.Afford found) {
                actualTill[0] = till;
            }
        });
        if (decision.build) OrderDoorCheck.consider(city, decision);
        check("the bank sees cash for one, but insufficient cash and capital room for two",
                actualTill[0] >= firstPrice && actualTill[0] < pairPrice
                        && credit.capitalRoom(owner.key()) < pairPrice - actualTill[0],
                "cash " + actualTill[0] + ", prices " + firstPrice + "/" + pairPrice);
        check("the investor refuses the financed slice whose export floor fails",
                stack.getUnderConstruction() == beforeSite && credit.wasProjectRefusedForCapital(owner.key()),
                (stack.getUnderConstruction() - beforeSite) + " placed on site, " + city.getLastInvestment(owner.key()));
    }
}
