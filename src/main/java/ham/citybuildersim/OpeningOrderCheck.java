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
            horseBasket();
            tractorWatchOpening();
        }
        if (selected.isEmpty() || selected.contains("scanner")) groceryScanner();
        if (selected.isEmpty() || selected.contains("milker")) {
            milkingMachine();
            milkerBasket();
        }
        if (selected.isEmpty() || selected.contains("materials")) materialsBasket();
        if (selected.isEmpty() || selected.contains("floor")) farmFloorAndFinance();
        if (selected.isEmpty() || selected.contains("delivery")) {
            pendingCaster();
            legacyScanner();
            openingDrive();
            carriedMachinery();
            carriedTrucks();
            mixedDeliveryRun();
        }
        if (selected.isEmpty() || selected.contains("fe1")) driverlessOpening();
        if (selected.isEmpty() || selected.contains("refit")) {
            pendingDepotRefit();
            selectedRefit();
            cityRefitConsent();
        }
        if (selected.isEmpty() || selected.contains("committed")) {
            casterReservation();
            neighboringTractors();
        }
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

    private static void pendingCaster() throws Exception {
        pendingCaster(false);
        pendingCaster(true);
    }

    private static void pendingCaster(boolean fitted) throws Exception {
        Game city = town("pending-caster", ResearchCatalog.knownFrom("B5") + 300);
        BuildingsTemplate furnace = standing(city, "Electric Arc Furnace", 1, Set.of("continuous-caster"));
        Sector owner = city.getSectors().byKey(furnace.getSector());
        Fitout fit = Fitout.without(furnace, fitted ? Set.of() : Set.of("continuous-caster"));
        String refusal = city.fitForCity(furnace, "continuous-caster");
        long[] forecast = city.getBusinessInvestment().order(owner, 1, fit).crew();
        BuildingsStacks stack = city.getBuildingManager().getStack(furnace);
        city.workTheFittings();
        ready(city);
        long[] before = posts(owner);
        city.getBuildingManager().addStack(furnace, 1, false, fit);
        finish(city, furnace);
        long[] actual = difference(before, posts(owner));
        check((fitted ? "a fitted" : "an unfitted") + " opening is measured after its already-paid caster is fitted",
                refusal == null && city.getFittings().isEmpty() && stack.getQuantity() == 2 && Arrays.equals(forecast, actual),
                grades(forecast) + " vs " + grades(actual));
    }

    private static void casterReservation() throws Exception {
        Game city = town("caster-reservation", ResearchCatalog.knownFrom("B5") + 300);
        BuildingsTemplate furnace = standing(city, "Electric Arc Furnace", 1, Set.of("continuous-caster"));
        BuildingManager buildings = city.getBuildingManager();
        Sector owner = city.getSectors().byKey(furnace.getSector());
        PopulationManager people = city.getPopulationManager();
        people.updateJobs(city.getJobs());
        int diploma = WageBand.of(JobType.DIPLOMA).ordinal();
        people.restoreSkilledHeads(new double[] {0, people.staffablePostsByBand()[diploma] + furnace.getJobs(JobType.DIPLOMA), 0, 0});
        wages(city, .5, 2);
        long[] installed = posts(owner);
        Fitout equipped = Fitout.without(furnace, Set.of());
        double spareBefore = city.getBusinessInvestment().order(owner, 1, equipped).staffing().spare()[diploma];
        double expenseBefore = city.getSectors().construction().getFittingThisMonth();
        String refusal = city.fitForCity(furnace, "continuous-caster");
        double[] reserved = buildings.siteJobArray(owner.key(), furnace);
        double spareBooked = city.getBusinessInvestment().order(owner, 1, equipped).staffing().spare()[diploma];
        boolean booked = refusal == null && buildings.getUnderConstructionBySector(owner.key()) == 0
                && city.getFittings().onSite(furnace.getId(), "continuous-caster") == 1
                && city.getSectors().construction().getFittingThisMonth() > expenseBefore;
        city.workTheFittings();
        ready(city);
        people.updateJobs(city.getJobs());
        double spareHired = city.getBusinessInvestment().order(owner, 1, equipped).staffing().spare()[diploma];
        long[] hired = difference(installed, posts(owner));
        check("a paid caster reserves the same new diploma posts it hires before another furnace is staffed",
                booked && city.getFittings().isEmpty() && hired[WATCH] == 10 && matches(reserved, hired)
                        && near(hired[WATCH], spareBefore - spareBooked) && near(spareBooked, spareHired),
                reserved[WATCH] + " reserved, " + grades(hired) + " added, " + spareBefore + " to " + spareBooked + " to " + spareHired + " spare");
        check("the completed caster releases its staffing reservation", buildings.postsOnSite(owner.key(), JobType.DIPLOMA) == 0,
                buildings.postsOnSite(owner.key(), JobType.DIPLOMA) + " still reserved");
    }

    private static void neighboringTractors() throws Exception {
        Game city = town("neighboring-tractors", ResearchCatalog.knownFrom("PE14"));
        BuildingsTemplate mixed = standing(city, "Mixed Farm", 1, Set.of("tractor"));
        BuildingsTemplate grain = standing(city, "Grain Farm", 1, Set.of("tractor"));
        Agriculture fields = city.getSectors().agriculture();
        double firstShare = fields.getHorseShare();
        String first = city.fitForCity(mixed, "tractor");
        Equipment tractor = grain.getEquipment("tractor");
        FleetEconomics projected = FleetPlan.refit(city, grain, tractor).economics(null);
        long[] quoted = projected.crew();
        double feedQuoted = projected.horseFeedBefore();
        city.workTheFittings();
        ready(city);
        long[] before = posts(fields);
        double feedBefore = fields.getHorseFeedAtCapacity(), horseShare = fields.getHorseShare();
        String second = city.fitForCity(grain, "tractor");
        city.workTheFittings();
        ready(city);
        long[] signed = difference(before, posts(fields));
        double remaining = grain.getLandSqFt() / (mixed.getLandSqFt() + grain.getLandSqFt());
        check("paid tractors run the two-farm share through 100%, 80%, and 0%, drawing captive feed only while needed",
                first == null && second == null && firstShare == 1 && near(remaining, horseShare) && feedBefore > 0
                        && fields.getHorseShare() == 0 && fields.getHorseFeedAtCapacity() == 0,
                firstShare + " to " + horseShare + " to " + fields.getHorseShare() + ", " + feedBefore + " t feed");
        check("the Grain refit credits only the remaining horse feed and the live signed crew change",
                near(feedBefore, feedQuoted) && Arrays.equals(quoted, signed),
                feedQuoted + " vs " + feedBefore + " t, grades " + grades(quoted) + " vs " + grades(signed));
    }

    private static void legacyScanner() throws Exception {
        Game city = scannerTown("legacy-scanner");
        BuildingsTemplate shop = standing(city, "Small Grocery Store", 1, Set.of(SCANNER));
        Sector owner = city.getSectors().retail();
        wages(city, .010, .005);
        city.getBuildingManager().addStack(shop, 1, false);
        Fitout pair = Fitout.without(shop, Set.of());
        long[] forecast = city.getBusinessInvestment().order(owner, 2, pair).crew();
        finish(city, shop);
        BuildingsStacks stack = city.getBuildingManager().getStack(shop);
        long missing = stack.getUnfitted(SCANNER);
        long[] before = posts(owner);
        city.getBuildingManager().addStack(shop, 2, false, pair);
        finish(city, shop);
        long[] actual = difference(before, posts(owner));
        check("the new scanned pair opens after the legacy shop's own choice",
                missing == 2 && stack.getUnfitted(SCANNER) == 2 && stack.getQuantity() == 4 && Arrays.equals(forecast, actual),
                missing + " legacy scanners absent, " + grades(forecast) + " vs " + grades(actual));
    }

    private static void openingDrive() throws Exception {
        var build = Game.class.getDeclaredMethod("buildFor", Investor.class, BuildingsTemplate.class, long.class,
                BusinessInvestment.OpeningOrder.class);
        build.setAccessible(true);
        for (String name : new String[] { "Meat Works", "Bottling Plant" }) {
            Game city = town("opening-drive-" + name, 1);
            city.getEconomyManager().setPricePerWatt(10);
            HistoricalRecipeCheck.priceForBothReaders(city, Good.THERMAL_COAL, .000001);
            Sector owner = city.getSectors().byKey(Sectors.FOOD_PROCESSING);
            city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
            BuildingsTemplate works = standing(city, name, 0, Set.of());
            Game.BuildQuote quote = city.quoteBuild(works, 1);
            BusinessInvestment.OpeningOrder order = city.getBusinessInvestment().order(works, 1);
            BuildCard.Figures card = BuildCard.of(city, works, null);
            double energyCost = order.runningCosts() - order.payroll() - LicenceFees.forNew(city, order.unit())
                    - order.unit().getWaterConsumption() * city.getEconomyManager().getPricePerWaterUnit();
            double oldCoal = owner.getSteamCoalAtCapacity();
            Investor payer = city.getSectorInvestor(owner.key());
            boolean built = (boolean) build.invoke(city, payer, works, 1L, order);
            BuildingsStacks stack = city.getBuildingManager().getStack(works);
            double points = stack.pointsOfFirst(1);
            finish(city, works);
            check(name + " uses the same drive choice for the paid order, site and opening",
                    built && !quote.fitout().comesWith("electric-drive") && quote.fitout().points() < works.getConstructionPoints()
                            && near(points, quote.fitout().points()) && stack.getUnfitted("electric-drive") == 1,
                    "chosen " + quote.fitout() + ", site points " + points + ", absent " + stack.getUnfitted("electric-drive"));
            fullRun(city, owner);
            city.getEconomyManager().setElectricityConsumption();
            double coal = owner.getSteamCoalAtCapacity() - oldCoal;
            double coalPrice = Recipes.pricesOf(city, works).good().applyAsDouble(Good.THERMAL_COAL);
            check(name + " offers the same steam coal and grid draw on the build card, loan and works",
                    coal > 0 && coalPrice > 0 && near(coal, card.steamCoal()) && near(owner.getGridDraw(), card.drawWhenOpen())
                            && near(energyCost, coal * coalPrice + owner.getElectricityCost()),
                    "grid " + card.drawWhenOpen() + "/" + owner.getGridDraw() + ", coal " + card.steamCoal() + "/" + coal
                            + " t, energy bill " + energyCost + " vs " + coal * coalPrice);
            HistoricalRecipeCheck.silent(() -> city.getMarkets().clearMonth(city.getSectors(), city));
            Sector.Input coalTaken = owner.inputRow(Good.THERMAL_COAL);
            check(name + " draws thermal coal during native market production",
                    coalTaken != null && coalTaken.needed > 0 && coalTaken.needed <= coal + 1e-9
                            && coalTaken.imported + coalTaken.boughtLocal > 0,
                    coalTaken == null ? "no coal row" : "needed " + coalTaken.needed + ", bought " + (coalTaken.imported + coalTaken.boughtLocal));
        }
    }

    private static void fullRun(Game city, Sector owner) {
        owner.setEnergyRatio(1);
        owner.setWaterRatio(1);
        owner.setRoadRatio(1);
        owner.setHealthRatio(1);
        owner.updateJobFillRate(city.getPopulationManager().getJobFillRate());
        owner.updateWages(city.getEconomyManager().getWageRates(), owner.postsPerTier());
    }

    private static void carriedMachinery() throws Exception {
        Game city = town("carried-machinery", ResearchCatalog.knownFrom("FE8") - 1);
        BuildingsTemplate farm = standing(city, "Mixed Farm", 4, Set.of());
        Sector owner = city.getSectors().agriculture();
        wages(city, 2, 3);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .01);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.DIESEL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.PETROL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.CROPS, 2);
        city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
        Fitout paid = city.quoteBuild(farm, 2).fitout();
        Equipment tractor = farm.getEquipment("tractor");
        Set<String> off = new java.util.HashSet<>(paid.without());
        off.add(tractor.getId());
        double bare = city.quoteBuildWithFitout(Fitout.without(farm, off), 2).total;
        double cost = city.quoteFitting(tractor, 2);
        BusinessInvestment plans = city.getBusinessInvestment();
        BusinessInvestment.OpeningOrder single = plans.order(farm, 1);
        BusinessInvestment.OpeningOrder pair = plans.order(farm, 2);
        long[] resized = plans.order(single.unit(), 2).crew();
        long[] resizedHelper = plans.openedUnit(city, single.unit(), 2).quote().crew();
        check("changing the order quantity rebuilds the whole crew",
                Arrays.equals(resized, pair.crew()) && Arrays.equals(resizedHelper, pair.crew()),
                grades(resized) + " / " + grades(resizedHelper) + " vs " + grades(pair.crew()));
        double cash = city.getCash();
        Game.BuildResult built = city.buildStack(farm, 2, false);
        finish(city, farm);
        check("the selected opening tractors are delivered and paid outside the shell",
                built == Game.BuildResult.SUCCESS && paid.comesWith(tractor.getId()) && cost > 0
                        && near(bare + cost, cash - city.getCash())
                        && city.getBuildingManager().getStack(farm).getUnfitted(tractor.getId()) == 0,
                "bare " + bare + ", machinery " + cost + ", paid " + (cash - city.getCash()));
    }

    private static void carriedTrucks() throws Exception {
        Game city = town("carried-trucks", 1);
        String motor = "motor-truck";
        BuildingsTemplate depot = standing(city, "Truck Depot", 1, Set.of(motor, "driverless-kit"));
        BuildingsStacks stack = city.getBuildingManager().getStack(depot);
        var freight = city.getSectors().freight();
        var haulage = freight.haulage();
        freight.setPantry(Good.TRUCKS, 0);
        haulage.strikeDrivers();
        Equipment motorTruck = depot.getEquipment(motor);
        double trucks = motorTruck.getBuys().get(Good.TRUCKS);
        long[] before = freightPosts(city);
        long[] forecast = FleetPlan.refit(city, depot, motorTruck).economics(null).crew();
        String refused = city.fitForCity(depot, motor);
        city.workTheFittings();
        ready(city);
        haulage.strikeDrivers();
        long[] after = freightPosts(city);
        check("a depot retrofit prices the drivers of the trucks the purchase delivers",
                refused == null && near(trucks, haulage.trucks()) && stack.getUnfitted(motor) == 0
                        && Arrays.equals(forecast, difference(before, after))
                        && before[WATCH] == depot.getJobs(JobType.DIPLOMA) - trucks && after[WATCH] == depot.getJobs(JobType.DIPLOMA),
                "trucks " + haulage.trucks() + ", staff " + grades(before) + " to " + grades(after) + ", quoted change " + grades(forecast));

        Fitout fit = Fitout.without(depot, Set.of("driverless-kit"));
        var opening = city.getBusinessInvestment().order(freight, 1, fit);
        long[] quoted = opening.crew();
        var build = Game.class.getDeclaredMethod("buildFor", Investor.class, BuildingsTemplate.class, long.class,
                BusinessInvestment.OpeningOrder.class);
        build.setAccessible(true);
        city.getEconomyManager().setSectorCash(freight.key(), 10_000_000);
        double cash = freight.getCash();
        boolean built = (boolean) build.invoke(city, city.getSectorInvestor(freight.key()), depot, 1L, opening);
        finish(city, depot);
        haulage.strikeDrivers();
        long[] hired = difference(after, freightPosts(city));
        check("the private opening order pays for the second fleet and adds its drivers",
                built && near(2 * trucks, haulage.trucks()) && near(cash - freight.getCash(), opening.cashCost())
                        && Arrays.equals(quoted, hired),
                "trucks " + haulage.trucks() + ", paid " + (cash - freight.getCash()) + ", billed " + opening.cashCost()
                        + ", crew " + grades(quoted) + " vs " + grades(hired));
    }

    private static void driverlessOpening() throws Exception {
        Game city = town("driverless-opening", ResearchCatalog.knownFrom("FE1"));
        HistoricalRecipeCheck.allExcept(city, "FE1");
        var freight = city.getSectors().freight();
        var haul = freight.haulage();
        BuildingsTemplate depot = standing(city, "Truck Depot", 0, Set.of());
        freight.setPantry(Good.TRUCKS, 0);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.TRUCKS, .001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.CROPS, 10);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.DIESEL, .001);
        SectorState previousHaul = freight.toState();
        previousHaul.extras.put("haul.need", depot.getTruckRoom() * ham.citybuildersim.sectors.Haulage.TONNES_A_TRUCK_MONTH / 2);
        previousHaul.extras.put("haul.quote", 1.0);
        previousHaul.extras.put("haul.quoteKnown", 1.0);
        freight.restore(previousHaul);
        wages(city, 1, 2);
        fullRun(city, freight);
        city.getEconomyManager().setSectorCash(freight.key(), 10_000_000);

        var order = city.getBusinessInvestment().order(depot, 1);
        double rate = freight.getOperatingRate();
        double quote = LicenceFees.forNew(city, order.unit());
        double card = LicenceFees.rentOnNew(city, depot).perMonth();
        var build = Game.class.getDeclaredMethod("buildFor", Investor.class, BuildingsTemplate.class, long.class,
                BusinessInvestment.OpeningOrder.class);
        build.setAccessible(true);
        double cash = freight.getCash();
        boolean paid = (boolean) build.invoke(city, city.getSectorInvestor(freight.key()), depot, 1L, order);
        finish(city, depot);
        double delivered = haul.trucks();
        BuildingsStacks stack = city.getBuildingManager().getStack(depot);
        haul.strikeDrivers();
        long withoutDrivers = freightPosts(city)[WATCH];
        stack.setUnfitted("driverless-kit", 1);
        ready(city);
        haul.strikeDrivers();
        long withDrivers = freightPosts(city)[WATCH];
        stack.setUnfitted("driverless-kit", 0);
        ready(city);
        double expected = LicenceFees.SHARE * (withDrivers - withoutDrivers) * 2 * rate;
        check("the paid depot's 100 arriving trucks earn the FE1 royalty in both opening quotes",
                paid && order.fit().comesWith("motor-truck") && order.fit().comesWith("driverless-kit")
                        && near(delivered, depot.getTruckRoom()) && near(order.cashCost(), cash - freight.getCash())
                        && expected > 0 && near(expected, quote) && near(expected, card),
                "fit " + order.fit() + ", paid " + (cash - freight.getCash()) + ", trucks " + delivered + ", drivers " + withDrivers + "/" + withoutDrivers
                        + ", rate " + rate + ", royalty " + quote + "/" + card + " vs " + expected);
    }

    private static long[] freightPosts(Game city) {
        var freight = city.getSectors().freight();
        freight.updateWages(city.getEconomyManager().getWageRates(), freight.postsPerTier());
        return freight.postsOfferedPerTier();
    }

    private static void pendingDepotRefit() throws Exception {
        Game city = town("pending-depot-refit", 1);
        String motor = "motor-truck";
        BuildingsTemplate depot = standing(city, "Truck Depot", 2, Set.of(motor, "driverless-kit"));
        var haulage = city.getSectors().freight().haulage();
        Equipment piece = depot.getEquipment(motor);
        double delivery = piece.getBuys().get(Good.TRUCKS);
        String first = city.fitForCity(depot, motor);
        long pending = city.getFittings().onSite(depot.getId(), motor);
        FleetEconomics next = FleetPlan.refit(city, depot, piece).economics(null);
        String second = city.fitForCity(depot, motor);
        city.workTheFittings();
        long missing = city.getBuildingManager().getStack(depot).getUnfitted(motor);
        check("the next refit starts after the earlier paid refit and its truck delivery",
                first == null && second == null && pending == 1 && missing == 0
                        && next.before().missing(motor) == 1 && next.after().missing(motor) == missing
                        && near(delivery, next.beforeTrucks()) && near(2 * delivery, next.afterTrucks())
                        && near(next.afterTrucks(), haulage.trucks()),
                "forecast missing " + next.before().missing(motor) + " to " + next.after().missing(motor)
                        + ", actual missing " + missing + ", trucks " + next.beforeTrucks() + " to " + next.afterTrucks());
    }

    private static void selectedRefit() throws Exception {
        Game city = town("selected-refit", ResearchCatalog.knownFrom("FE8") - 1);
        String tractor = "tractor";
        BuildingsTemplate farm = standing(city, "Mixed Farm", 4, Set.of(tractor));
        Sector owner = city.getSectors().agriculture();
        Equipment piece = farm.getEquipment(tractor);
        wages(city, 20, 2);
        for (Sector sector : city.getSectors().all())
            if (sector.isMaker(Good.MACHINERY)) sector.setStock(Good.MACHINERY, 0);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .01);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.CROPS, 2);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.DIESEL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.PETROL, .000001);
        city.getEconomyManager().setSectorCash(owner.key(), 10_000_000);
        double accepted = EquipmentFit.verdict(city, city.getBuildingManager().getStack(farm), piece).cost();
        var decision = EquipmentFit.choose(city, owner, BusinessInvestment.Decision.no(owner.key(), "refit fixture"));
        // Keep stock unchanged and distinguish the chosen quote from a new door quote.
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, 10);
        double repriced = city.quoteFitting(piece, 1);
        double cash = owner.getCash();
        OrderDoorCheck.consider(city, decision);
        double paid = cash - owner.getCash();
        check("the winning refit is paid at its selected plan's price through the private door",
                decision.piece == piece && city.getFittings().onSite(farm.getId(), tractor) == 1
                        && repriced > accepted && near(accepted, paid),
                "chosen " + decision.reason + ", selected " + accepted + ", fresh " + repriced + ", paid " + paid);
    }

    private static void cityRefitConsent() throws Exception {
        Game city = town("city-refit-consent", ResearchCatalog.knownFrom("FE8") - 1);
        String tractor = "tractor";
        BuildingsTemplate farm = standing(city, "Mixed Farm", 4, Set.of(tractor));
        Sector maker = city.getSectors().byKey(Sectors.MANUFACTURING);
        for (Sector sector : city.getSectors().all()) if (sector.isMaker(Good.MACHINERY)) sector.setStock(Good.MACHINERY, 0);
        GoodsMarket machinery = city.getMarkets().get(Good.MACHINERY);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .5);
        double needed = farm.getEquipment(tractor).getBuys().get(Good.MACHINERY);
        maker.setStock(Good.MACHINERY, needed);
        machinery.setLocalPrice(machinery.importPrice() / (1 - city.fittingSupplierRate(Good.MACHINERY)));
        Game.CityRefit offer = city.quoteCityRefit(farm, tractor);
        double cash = city.getCash();
        maker.setStock(Good.MACHINERY, 0);
        Game.CityRefitResult stale = city.placeCityRefit(offer);
        Game.CityRefit replacement = stale.replacement();
        check("the same gross fitting price with a changed source still needs a second consent",
                replacement != null && near(offer.cost(), replacement.cost()) && near(needed, offer.purchases().get(Good.MACHINERY).local())
                        && replacement.purchases().get(Good.MACHINERY).local() == 0 && cash == city.getCash()
                        && city.getFittings().onSite(farm.getId(), tractor) == 0,
                offer.cost() + " vs " + (replacement == null ? "no replacement" : replacement.cost()));
        if (replacement != null) {
            Game.CityRefitResult accepted = city.placeCityRefit(replacement);
            check("renewed fitting consent pays the replacement once and adds the job",
                    accepted.refusal() == null && accepted.replacement() == null && near(replacement.cost(), cash - city.getCash())
                            && city.getFittings().onSite(farm.getId(), tractor) == 1,
                    "paid " + (cash - city.getCash()) + ", " + accepted.refusal());
        }
    }

    private static void mixedDeliveryRun() throws Exception {
        Game city = town("machinery-run", ResearchCatalog.knownFrom("FE8") - 1);
        BuildingsTemplate mixed = standing(city, "Mixed Farm", 4, Set.of());
        BuildingsTemplate grain = standing(city, "Grain Farm", 4, Set.of());
        wages(city, 20, 2);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.DIESEL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.PETROL, .000001);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.CROPS, 2);
        var machinery = city.getMarkets().get(Good.MACHINERY);
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, .5);
        machinery.setLocalPrice(.05);
        double stock = mixed.getEquipment("tractor").getBuys().get(Good.MACHINERY);
        Sector maker = city.getSectors().byKey(Sectors.MANUFACTURING);
        for (Sector sector : city.getSectors().all()) if (sector.isMaker(Good.MACHINERY)) sector.setStock(Good.MACHINERY, 0);
        maker.setStock(Good.MACHINERY, stock);
        Map<BuildingsTemplate, Long> run = new java.util.LinkedHashMap<>();
        run.put(mixed, 1L);
        run.put(grain, 1L);
        Fitout mixedFit = city.quoteBuild(mixed, 1).fitout(), grainFit = city.quoteBuild(grain, 1).fitout();
        boolean fitted = mixedFit.comesWith("tractor") && grainFit.comesWith("tractor");
        Game.BuildRun offer = city.quoteBuildRun(run);
        double debt = city.getDebtManager().getAllPrincipal();
        city.setCashForTest(offer.total() - 1);
        double cash = city.getCash();
        Game.BuildRunResult declined = city.placeBuildRun(offer);
        check("the cash-only door leaves the whole short basket unplaced",
                declined.placed() == 0 && declined.stop() == Game.BuildResult.NEEDS_FUNDING
                        && city.getCash() == cash && city.getDebtManager().getAllPrincipal() == debt,
                declined.stop() + ", cash " + city.getCash());
        Auction.Cap cap = Auction.Cap.FILL;
        GapFunding.Quote paper = GapFunding.bill(city, 1, Game.BUILD_NOTE_MONTHS, cap);
        maker.setStock(Good.MACHINERY, 0);
        Game.BuildRunResult stale = city.placeBuildRun(offer, paper, cap);
        check("a changed supplier cannot debit or issue the paper for a basket",
                paper.covers() && stale.replacement() != null && stale.placed() == 0 && !stale.issued()
                        && city.getDebtManager().getAllPrincipal() == debt && city.getCash() == cash,
                stale.stop() + ", covered paper " + paper.covers());
        maker.setStock(Good.MACHINERY, stock);
        Game.BuildRunResult funded = city.placeBuildRun(offer, paper, cap);
        double paid = cash + paper.paper().cashReceived() - city.getCash();
        check("successive funded farm orders draw the same limited local machine stock once",
                fitted && funded.placed() == 2 && funded.stop() == Game.BuildResult.SUCCESS && funded.issued()
                        && maker.getStock(Good.MACHINERY) == 0 && city.getDebtManager().getAllPrincipal() > debt
                        && near(paid, offer.total()),
                funded.stop() + ", " + mixedFit + "/" + grainFit + ", stock " + maker.getStock(Good.MACHINERY)
                        + ", quoted " + offer.total() + " vs " + paid);
    }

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

    private static void horseBasket() throws Exception {
        Game city = town("horse-basket", 1);
        BuildingManager buildings = city.getBuildingManager();
        BuildingsTemplate mixed = buildings.getTemplateByName("Mixed Farm");
        BuildingsTemplate livestock = buildings.getTemplateByName("Livestock Farm");
        java.util.LinkedHashMap<BuildingsTemplate, Long> basket = new java.util.LinkedHashMap<>();
        basket.put(mixed, 1L);
        basket.put(livestock, 2L);
        Agriculture agriculture = city.getSectors().agriculture();
        long[] before = posts(agriculture);
        double[] quoted = BuildAdvice.needs(city, basket);
        boolean placed = city.buildStack(mixed, 1, false) == Game.BuildResult.SUCCESS
                && city.buildStack(livestock, 2, false) == Game.BuildResult.SUCCESS;
        finish(city, mixed);
        finish(city, livestock);
        long[] opened = difference(before, posts(agriculture));
        check("basket quotes the posts its combined horse farms hire",
                placed && opened[HANDS] == 92 && matches(quoted, opened),
                quoted[HANDS] + " quoted, " + opened[HANDS] + " hired");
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
        scannerInvoices(city, shop);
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

        BusinessInvestment plans = city.getBusinessInvestment();
        NewUnit rawSingle = plans.newUnit(shop, 1);
        var reordered = plans.order(rawSingle, 2);
        NewUnit reopened = plans.openedUnit(city, rawSingle, 2);
        double singleRunning = plans.openingRunningCostPerUnit(rawSingle);
        double pairRunning = plans.openingRunningCostPerUnit(plans.newUnit(shop, 2));
        double reorderedRunning = reordered.runningCosts() / 2;
        NewUnit bare = NewUnit.withFit(city, Fitout.without(shop, Set.of(SCANNER)));
        var fixed = plans.order(plans.order(bare, 1).unit(), 2);
        long[] before = posts(owner);
        buyScannerLot(city, shop, 2, 0);
        long[] actual = difference(before, posts(owner));
        check("resizing the raw one-store proposal gives the two-scanner lot's fit and staff",
                !rawSingle.fitted().contains(SCANNER) && reordered.fit().comesWith(SCANNER)
                        && reopened.fitted().contains(SCANNER) && Arrays.equals(reordered.crew(), actual)
                        && Arrays.equals(reopened.quote().crew(), actual),
                "selected " + reordered.unit().fitted() + ", staff " + grades(reordered.crew()) + " vs " + grades(actual));
        check("resizing an explicit scannerless alternative keeps its fixed fit",
                !fixed.fit().comesWith(SCANNER), fixed.unit().fitted().toString());
        check("a raw two-store proposal quotes its share of the two-store bill",
                !near(singleRunning, reorderedRunning) && near(pairRunning, reorderedRunning),
                pairRunning + " vs " + reorderedRunning + ", one store " + singleRunning);
        Game single = scannerTown("scanner-single");
        wages(single, 2 * BUYING_WAGE, BUYING_WAGE);
        buyScannerLot(single, single.getBuildingManager().getTemplateByName("Small Grocery Store"), 1, 1);
    }

    private static void scannerInvoices(Game city, BuildingsTemplate shop) {
        NewUnit.heldWhile(city, () -> {
            for (long n : new long[] {1, 2, 3}) {
                Map<Fitout, Game.BuildQuote> priced = new HashMap<>();
                int[] calls = {0};
                Game.BuildQuote chosen = EquipmentFit.openingQuote(city, shop, n, true, fit -> {
                    calls[0]++;
                    Game.BuildQuote quote = city.quoteBuildWithFitout(fit, n);
                    priced.put(fit, quote);
                    return quote;
                }, FleetPlan.ProjectedCity.EMPTY);
                Game.BuildQuote held = city.quoteBuild(shop, n);
                Game.BuildQuote fresh = city.quoteBuildWithFitout(chosen.fitout(), n);
                check("the " + n + "-store order uses one full invoice per alternative and keeps all terms",
                        calls[0] == 2 && priced.size() == 2 && chosen == priced.get(chosen.fitout())
                                && chosen.sameTerms(held) && chosen.sameTerms(fresh)
                                && chosen.fitout().comesWith(SCANNER) == (n > 1),
                        calls[0] + " full quotes, " + chosen.total + ", scanner=" + chosen.fitout().comesWith(SCANNER));
            }
            return null;
        });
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

    private static void milkerBasket() throws Exception {
        System.out.println("\n--- an earlier farm changes the next farm's opening fit ---");
        Game city = town("milker-basket", ResearchCatalog.knownFrom("PE18") + 300);
        HistoricalRecipeCheck.allExcept(city, "FE8");
        HistoricalRecipeCheck.priceForBothReaders(city, Good.MACHINERY, 1);
        // At this wage the rounded sector payroll makes a milker pay after the two grain farms.
        wages(city, .108038482645, 1);
        BuildingManager buildings = city.getBuildingManager();
        BuildingsTemplate grain = buildings.getTemplateByName("Grain Farm");
        BuildingsTemplate livestock = buildings.getTemplateByName("Livestock Farm");
        var basket = new java.util.LinkedHashMap<BuildingsTemplate, Long>();
        basket.put(grain, 2L);
        basket.put(livestock, 1L);
        Game.BuildRun offer = city.quoteBuildRun(basket);
        boolean alone = city.quoteBuild(livestock, 1).fitout().comesWith(MILKER);
        boolean together = offer.rows().get(livestock).fitout().comesWith(MILKER);
        check("two preceding Grain Farms change the Livestock Farm's quoted milker choice",
                !alone && together, "single " + alone + ", basket " + together);
        BuildingsStacks before = buildings.getStack(livestock);
        long standing = before == null ? 0 : before.getQuantity();
        long missing = before == null ? 0 : before.getUnfitted(MILKER);
        Game.BuildRunResult ordered = city.placeBuildRun(offer);
        finish(city, grain);
        finish(city, livestock);
        BuildingsStacks after = buildings.getStack(livestock);
        check("the two paid rows deliver the basket's mounted milker",
                ordered.placed() == 2 && after.getQuantity() == standing + 1 && after.getUnfitted(MILKER) == missing,
                ordered.placed() + " placed, " + after.getUnfitted(MILKER) + " missing");
    }

    private static void materialsBasket() throws Exception {
        System.out.println("\n--- two allowance estimates share the plant's stock, then settle at use ---");
        Game city = town("materials-basket", 1);
        BuildingManager buildings = city.getBuildingManager();
        BuildingsTemplate first = buildings.getTemplateByName("Grain Farm");
        BuildingsTemplate second = buildings.getTemplateByName("Mixed Farm");
        double firstUnits = first.getConstructionMaterials();
        double secondUnits = second.getConstructionMaterials();
        double available = Math.max(firstUnits, secondUnits);
        buildings.setConstructionMaterials(0);
        var plant = city.getSectors().materials();
        plant.setStock(Good.MATERIALS, available);
        GoodsMarket market = city.getMarkets().get(Good.MATERIALS);
        market.setLocalPrice(.1);
        market.setWorldPrices(2, 0);
        var basket = new java.util.LinkedHashMap<BuildingsTemplate, Long>();
        basket.put(first, 1L);
        basket.put(second, 1L);
        Game.BuildRun offer = city.quoteBuildRun(basket);
        Game.BuildQuote a = offer.rows().get(first), b = offer.rows().get(second);
        check("the second allowance estimates imports after the first allowance uses its share of local stock",
                near(firstUnits, a.materialsFromPlant) && near(available - firstUnits, b.materialsFromPlant)
                        && near(firstUnits + secondUnits - available, b.materialsImported),
                a.materialsFromPlant + " then " + b.materialsFromPlant + " local, " + b.materialsImported + " imports");
        double cash = city.getCash();
        Game.BuildRunResult paid = city.placeBuildRun(offer);
        double booked = 0;
        for (BuildingsTemplate template : basket.keySet())
            for (var contract : buildings.getStack(template).getContracts()) booked += contract.getAllowance();
        check("placement charges the offered allowances into the sites' contracts and leaves plant stock on hand",
                paid.placed() == 2 && near(cash - city.getCash(), offer.total()) && near(booked, a.allowance + b.allowance)
                        && near(available, plant.getStock(Good.MATERIALS)),
                paid.placed() + " placed, allowance " + booked + ", stock " + plant.getStock(Good.MATERIALS));

        plant.setStock(Good.MATERIALS, 0);
        cash = city.getCash();
        HistoricalRecipeCheck.silent(() -> city.fitWhatFinished(buildings.advanceConstruction(1_000_000)));
        double due = buildings.takeMaterialsDue();
        city.drawSiteMaterials(due);
        city.settleSiteContracts(buildings.takeContractsDue());
        double importedAtUse = (firstUnits + secondUnits) * market.importPrice() / (1 - city.buildersSalesRate());
        check("completion pays the actual import bill less the allowances already paid",
                near(due, firstUnits + secondUnits) && near(importedAtUse - booked, cash - city.getCash()),
                due + " units used, adjustment " + (cash - city.getCash()) + " vs " + (importedAtUse - booked));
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
