package ham.citybuildersim;

import java.util.Arrays;
import java.util.Set;

import ham.citybuildersim.sectors.Retail;

/** Compare whole-order estimates with the production and sale ledgers of delivered fleets. */
final class OrderSettlementCases {
    private static final double CENT = .00001; // The books keep thousands of dollars.
    private static final int HANDS = JobType.NO_DIPLOMA.ordinal();
    private static final double ORDINARY_WAGE = .347;
    private static final String MILKER = "milking-machine";
    private static int failures;

    private static void check(String label, boolean ok, String detail) {
        if (!ok) failures++;
        System.out.println((ok ? "PASS " : "FAIL ") + label + " (" + detail + ")");
    }

    private static void dollars(String label, double expected, double actual) {
        check(label, Math.abs(expected - actual) <= CENT,
                String.format("ledger %.9f, quote %.9f", expected, actual));
    }

    private static Game town(String label, String importedPatent) throws Exception {
        Game city = new Game(GameFiles.scratch("order-settlement-" + label));
        HistoricalRecipeCheck.silent(() -> city.newGame(Founding.defaults().withUnfitted(true)));
        HistoricalRecipeCheck.allExcept(city, importedPatent);
        HistoricalRecipeCheck.at(city, Math.max(ResearchCatalog.knownFrom("PE18"), ResearchCatalog.knownFrom("PB1")) + 1);
        city.setCashForTest(Founding.WEALTHY_CASH * 1000);
        city.getLandManager().setOwnedSqFt(200_000_000);
        city.getBuildingManager().setConstructionMaterials(200_000);
        MaterialsCheck.handWorkers(city);
        city.getBusinessInvestment().useLicenceCosts();
        Arrays.fill(city.getPopulationManager().getWagesPerType(), ORDINARY_WAGE);
        Arrays.fill(city.getPopulationManager().getJobFillRate(), 1);
        city.getEconomyManager().updateWages(city.getPopulationManager().getWagesPerType(), new long[JobType.values().length]);
        mark(city, Good.DIESEL, .000001);
        mark(city, Good.PETROL, .000001);
        mark(city, Good.MACHINERY, .00001);
        mark(city, Good.CROPS, 2);
        mark(city, Good.DAIRY_EGGS, .01);
        mark(city, Good.MEAT, .02);
        return city;
    }

    private static void mark(Game city, Good good, double price) {
        GoodsMarket market = city.getMarkets().get(good);
        market.setRailCharge(0);
        market.setWorldPrices(price / market.getExchangeRate(), price / market.getExchangeRate());
        market.setLocalPrice(price);
        // Traded receipts in this fixture have no rail charge or boundary spread.
        if (good.exportable() && Math.abs(market.exportPrice() - price) > city.getDenomination().money(CENT)) {
            throw new AssertionError("control mark " + good + " expected " + price + ", was " + market.exportPrice());
        }
    }

    private static BuildingsTemplate template(Game city, String name) {
        return city.getBuildingManager().getTemplateByName(name);
    }

    private static Fitout without(BuildingsTemplate t, String... ids) {
        return Fitout.without(t, Set.of(ids));
    }

    private static void deliver(Game city, Game.BuildQuote invoice) {
        Sector owner = city.getSectors().byKey(invoice.plan().template().getSector());
        deliver(city, city.getBusinessInvestment().order(owner, invoice));
    }

    private static void deliver(Game city, BusinessInvestment.OpeningOrder opening) {
        BuildingManager manager = city.getBuildingManager();
        BuildingsTemplate t = opening.template();
        long before = manager.getQuantity(t.getId());
        FleetOrderSweepCheck.deliver(city, opening, city.getSectors().byKey(t.getSector()));
        tune(city);
        check("construction delivered the " + t.getName() + " lot",
                manager.getQuantity(t.getId()) == before + opening.count(), Long.toString(manager.getQuantity(t.getId())));
    }

    private static void complete(Game city, Game.BuildQuote pending) {
        FleetOrderSweepCheck.finish(city, pending, city.getSectors().byKey(pending.plan().template().getSector()));
        tune(city);
    }

    private static void tune(Game city) {
        city.getEquipmentForms().apply(city);
        HistoricalRecipeCheck.run(city);
        for (Sector sector : Set.of(city.getSectors().agriculture(), city.getSectors().retail())) {
            sector.setEnergyRatio(1);
            sector.setRoadRatio(1);
            sector.setWaterRatio(1);
            sector.setHealthRatio(1);
            double[] fill = city.getPopulationManager().getJobFillRate();
            sector.updateJobFillRate(fill);
            sector.updateWages(city.getPopulationManager().getWagesPerType(), sector.postsPerTier());
        }
    }

    private record Petrol(double pump, double margin) { }

    private static Petrol petrol(Game city, double litres) {
        Retail retail = city.getSectors().retail();
        double prior = retail.pending().salesToHouseholds;
        Retail.FuelSale sale = retail.sellFuel(litres, city);
        retail.strike();
        double settled = retail.statement().salesToHouseholds - prior;
        double salesRate = city.getEconomyManager().getTaxPolicy().effectiveSalesRate(retail);
        double litresAtPump = sale.litres() - sale.queued();
        double queue = sale.queued() * sale.wholesale() / sale.litres() * Retail.QUEUE_MARGIN;
        double stationMargin = settled * (1 - salesRate) - sale.wholesale() - queue;
        dollars("forecourt sale reaches the settled retail books", sale.bill() - sale.duty(), settled);
        return new Petrol(litresAtPump, stationMargin);
    }

    private static void stations() throws Exception {
        Game city = town("stations", "");
        mark(city, Good.PETROL, .00131);
        Retail retail = city.getSectors().retail();
        retail.setPopulation(0); // Flat demand, with no population horizon effect.
        BuildingsTemplate station = template(city, "Filling Station");
        Fitout plain = without(station, "barcode-scanner");
        deliver(city, city.quoteBuildWithFitout(plain, 1));
        Game.BuildQuote pending = city.quoteBuildWithFitout(plain, 1);
        FleetOrderSweepCheck.queue(city, pending, retail);
        BusinessInvestment plans = city.getBusinessInvestment();
        double gap = 400_000;
        double demand = 2 * station.pumpLitres() + gap;
        petrol(city, demand);
        check("one station stands and another is committed",
                retail.stationsStanding() == 1 && retail.stationsOnSite() == 1,
                retail.stationsStanding() + " standing, " + retail.stationsOnSite() + " pending");
        BusinessInvestment.Decision decision = retail.planStations(plans, city);
        check("the station planner counts the works already on site and proposes two", decision.build && decision.quantity == 2,
                decision.quantity + " " + decision.reason);
        BusinessInvestment.OpeningOrder two = plans.order(retail, city.quoteBuildWithFitout(plain, 2));
        double pairMargin = two.profit() + two.payroll();
        double capital = two.cashCost();

        // At the same unchanged demand, first deliver the already-committed station.
        complete(city, pending);
        Petrol before = petrol(city, demand);
        double payrollBeforePair = retail.getPayroll();
        deliver(city, two);
        Petrol after = petrol(city, demand);
        check("the delivered pair sells 400,000 additional pump litres", after.pump() - before.pump() == gap,
                before.pump() + " to " + after.pump());
        double earnedMargin = after.margin() - before.margin();
        dollars("two funded stations quote just their sale-backed incremental pump margin", earnedMargin, pairMargin);
        double clearedProfit = earnedMargin - (retail.getPayroll() - payrollBeforePair);
        double hurdle = clearedProfit + city.getDenomination().money(10);
        double annualRate = plans.getExpectedInflation() + 12 * hurdle / (capital * BusinessInvestment.PROFIT_OVER_INTEREST);
        check("the debt gate rejects the pair when real earnings fall below its hurdle",
                clearedProfit < plans.interestHurdle(capital, annualRate)
                && !plans.servicesItsOwnDebt(two.profit(), capital, annualRate),
                "cleared " + clearedProfit + ", quoted " + two.profit() + ", hurdle " + plans.interestHurdle(capital, annualRate));

        // Another order faces a partially filled final station after a pending site.
        pending = city.quoteBuildWithFitout(plain, 1);
        FleetOrderSweepCheck.queue(city, pending, retail);
        double partial = 50_000;
        demand = 5 * station.pumpLitres() + partial;
        petrol(city, demand);
        double quote = BuildCard.investors(city, station).estimate();
        Game.BuildQuote one = city.quoteBuild(station, 1);
        complete(city, pending);
        before = petrol(city, demand);
        double payroll = retail.getPayroll();
        deliver(city, one);
        after = petrol(city, demand);
        check("the one-station card faces just 50,000 unserved litres after its site",
                after.pump() - before.pump() == partial, before.pump() + " to " + after.pump());
        dollars("the Filling Station card shows the funded residual litres, net of its actual payroll",
                after.margin() - before.margin() - (retail.getPayroll() - payroll), quote);
    }

    private static double capturedPatent(Game city, BuildingsTemplate mixed) {
        Sector farms = city.getSectors().agriculture();
        double before = farms.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        LicenceFees.Production production = new LicenceFees.Production(city);
        for (Good good : farms.goodsMade()) {
            farms.setStock(good, 0);
            farms.produceStock(good, city.getMarkets().get(good));
        }
        production.made(farms, true);
        production.finish();
        farms.strike();
        double accrued = farms.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - before;
        dollars("the milker's per-title patent agrees with accrued/settled production",
                city.getLicenceFee(mixed.getId()), accrued);
        return accrued;
    }

    private static long posts(Game city) {
        return city.getSectors().agriculture().postsPerTier()[HANDS];
    }

    private static void royalty() throws Exception {
        Game city = town("patent", "PE18");
        Game withoutMilker = town("patent-unfitted", "PE18");
        BuildingsTemplate mixed = template(city, "Mixed Farm");
        BuildingsTemplate bareMixed = template(withoutMilker, "Mixed Farm");
        BuildingsTemplate grain = template(city, "Grain Farm");
        deliver(city, city.quoteBuildWithFitout(without(mixed, "tractor", "autonomy-kit"), 1));
        deliver(withoutMilker, withoutMilker.quoteBuildWithFitout(without(bareMixed, "tractor", "autonomy-kit", MILKER), 1));
        Sector farms = city.getSectors().agriculture();

        long unfitted = posts(withoutMilker);
        long fitted = posts(city);
        double billBefore = capturedPatent(city, mixed);
        Fitout tractor = without(grain, "autonomy-kit");
        BusinessInvestment.OpeningOrder order = city.getBusinessInvestment().order(farms, city.quoteBuildWithFitout(tractor, 1));
        double quote = LicenceFees.forNew(city, order.unit());
        deliver(city, order);
        BuildingsTemplate bareGrain = template(withoutMilker, "Grain Farm");
        deliver(withoutMilker, withoutMilker.quoteBuildWithFitout(without(bareGrain, "autonomy-kit"), 1));
        long afterUnfitted = posts(withoutMilker);
        long afterFitted = posts(city);
        double billAfter = capturedPatent(city, mixed);
        check("adding the mechanised Grain Farm reduces incumbent milker savings from six posts to five",
                unfitted - fitted == 6 && afterUnfitted - afterFitted == 5,
                (unfitted - fitted) + " to " + (afterUnfitted - afterFitted));
        dollars("native production charges for the six saved jobs before opening the Grain Farm",
                6 * ORDINARY_WAGE * LicenceFees.SHARE, billBefore);
        dollars("native production charges for the five saved jobs after opening the Grain Farm",
                5 * ORDINARY_WAGE * LicenceFees.SHARE, billAfter);
        dollars("the quoted Grain Farm operating bill credits the existing Mixed Farm's patent reduction",
                billAfter - billBefore, quote);
    }

    private record Crops(double feed, double units, double revenue) { }

    private static Crops settleCrops(Game city) {
        Sector farms = city.getSectors().agriculture();
        GoodsMarket crops = city.getMarkets().get(Good.CROPS);
        double prior = farms.pending().sold.getOrDefault(Good.CROPS, new Sector.Split()).total();
        farms.setStock(Good.CROPS, 0);
        farms.produceStock(Good.CROPS, crops);
        Sector.Output harvest = farms.output(Good.CROPS);
        if (farms.getStock(Good.CROPS) > 0) {
            city.getMarkets().draw(Good.CROPS, null, Trade.CITY, farms.getStock(Good.CROPS), city.getSectors());
        }
        farms.strike();
        double receipt = farms.statement().sold.getOrDefault(Good.CROPS, new Sector.Split()).total() - prior;
        return new Crops(harvest.captive, harvest.exportBound + harvest.produced, receipt);
    }

    private record CropOrders(double profit, double floor, double investor, double valueAdded) { }

    private static CropOrders quoteCrops(Game city, BuildingsTemplate livestock, BusinessInvestment.OpeningOrder opening) {
        boolean catalogue = opening.count() == 1;
        return new CropOrders(opening.profit(), opening.monthlyAtFarmFloor(),
                catalogue ? BuildCard.investors(city, livestock).estimate() : Double.NaN,
                catalogue ? BuildCard.of(city, livestock, null).valueAdded() : BuildCard.valueAdded(city, opening));
    }

    private static void releasedFeed(int count) throws Exception {
        Game city = town("crops-" + count, "");
        BuildingsTemplate mixed = template(city, "Mixed Farm");
        BuildingsTemplate livestock = template(city, "Livestock Farm");
        deliver(city, city.quoteBuildWithFitout(without(mixed, "tractor", "autonomy-kit"), 1));
        Sector farms = city.getSectors().agriculture();
        double low = 2, high = 3;
        mark(city, Good.CROPS, low);
        Crops lowBefore = settleCrops(city);
        Game.BuildQuote invoice = city.quoteBuild(livestock, count);
        Fitout fit = invoice.fitout();
        check("fixture buys a tractor-equipped Livestock Farm with no direct crop output",
                !fit.without().contains("tractor") && livestock.makes(Good.CROPS) == 0, fit.without().toString());
        BusinessInvestment plans = city.getBusinessInvestment();
        BusinessInvestment.OpeningOrder opening = plans.order(farms, invoice);
        CropOrders lowQuote = quoteCrops(city, livestock, opening);
        double quotedCrops = opening.marketable(Good.CROPS);

        mark(city, Good.CROPS, high);
        Crops highBefore = settleCrops(city);
        BusinessInvestment.OpeningOrder held = plans.order(farms, invoice);
        CropOrders highQuote = quoteCrops(city, livestock, held);
        deliver(city, held);
        Crops highAfter = settleCrops(city);
        mark(city, Good.CROPS, low);
        Crops lowAfter = settleCrops(city);
        double release = lowBefore.feed() - lowAfter.feed();
        check("the native harvest releases captive feed into sales at both crop marks",
                release > 0 && Math.abs(lowAfter.units() - lowBefore.units() - release) < 1e-9
                        && Math.abs(highAfter.units() - highBefore.units() - release) < 1e-9
                        && Math.abs(quotedCrops - release) < 1e-9,
                "sold " + release + " t, quoted " + quotedCrops + " t");

        double lowReceipts = lowAfter.revenue() - lowBefore.revenue();
        double highReceipts = highAfter.revenue() - highBefore.revenue();
        dollars("native crop receipts contain the released feed at the low mark", low * release, lowReceipts);
        dollars("native crop receipts contain the released feed at the high mark", high * release, highReceipts);
        double receipts = highReceipts - lowReceipts;
        dollars("farm-floor underwriting changes by the crop receipt line", receipts, highQuote.floor() - lowQuote.floor());
        dollars("order earnings change by the native released crop receipts", receipts, highQuote.profit() - lowQuote.profit());
        if (count == 1) {
            dollars("BuildCard investor earnings include the released crop receipts", receipts, highQuote.investor() - lowQuote.investor());
        }
        dollars("BuildCard lot value for " + count + " includes the released crop receipts",
                receipts, highQuote.valueAdded() - lowQuote.valueAdded());
    }

    static int run() throws Exception {
        failures = 0;
        System.out.println("\n--- Forecourt, patent and crop settlements ---");
        stations();
        royalty();
        for (int count = 1; count <= 3; count++) releasedFeed(count);
        return failures;
    }
}
