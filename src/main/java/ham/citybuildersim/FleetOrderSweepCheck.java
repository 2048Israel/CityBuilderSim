package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Whole-order card versus completed mixed fleet, through the labour market and employer wage books. */
public final class FleetOrderSweepCheck {
    private static final JobType[] GRADES = JobType.values();
    private static final PrintStream OUT = System.out;
    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());
    private static final int BASELINE = 9;

    private record Case(String name, String sector) {}
    private static final List<Case> CASES = List.of(
            new Case("Mixed Farm", "Agriculture"),
            new Case("Grain Farm", "Agriculture"),
            new Case("Vehicle Works", "Automotive"),
            new Case("Contact Centre", "Business Services"),
            new Case("Cement Plant", "Cement & Concrete"),
            new Case("Underground Coal Mine", "Coal Mining"),
            new Case("Copper Mine & Mill", "Copper Mining"),
            new Case("Meat Works", "Food Processing"),
            new Case("Logging Camp", "Forestry"),
            new Case("Truck Depot", "Freight"),
            new Case("Rail Terminal", "Freight"),
            new Case("Electric Arc Furnace", "Heavy Industry"),
            new Case("Steel Mini-Mill", "Heavy Industry"),
            new Case("Industrial Bakery", "Industry"),
            new Case("Fabrication Shop", "Manufacturing"),
            new Case("Construction Materials Plant", "Materials"),
            new Case("Iron Mine", "Mining"),
            new Case("Quarry", "Quarrying"),
            new Case("Convenience Store", "Retail"),
            new Case("Sawmill", "Wood Products"),
            new Case("Commercial Bank", "Bank"),
            new Case("Coal Power Plant", "Public electricity"),
            new Case("Water Treatment Plant", "Public water"),
            new Case("Desalination Plant", "Public water"),
            new Case("Bulk Terminal", "Public harbour"));

    private record Books(long[] offered, long[] cityOffered, double hires, double payroll, double fullPayroll) {}
    private record Quote(Game.BuildQuote invoice, long[] offered, double payroll, BuildCard.Figures card,
                         double marketableCrops) {}
    private record DrawStart(int trades, double requested) {}
    private record OrderReceipt(String door, double due, double debit, double land, double fitting, int goods,
                                long yard, double trucks) {}

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);

        FittingCheck.quiet = QUIET;
        int tried = 0, red = 0, blocked = 0;
        List<String> filter = Arrays.stream(args).filter(arg -> !arg.startsWith("-")).toList();
        boolean fixedOnly = List.of(args).contains("--fixed-forms");
        List<Boolean> modes = fixedOnly ? List.of(true) : filter.isEmpty() ? List.of(false, true) : List.of(false);
        for (boolean fixedForms : modes) {
            for (int n = 1; n <= 3; n++) {
                Game game = town(n);
                for (Case fixture : CASES) {
                    if (fixedForms && !Set.of("Mixed Farm", "Grain Farm", "Truck Depot").contains(fixture.name)) continue;
                    if (!filter.isEmpty() && !filter.contains(fixture.name.replace(' ', '_'))
                            && !filter.contains(fixture.sector.replace(' ', '_'))) continue;
                    tried++;
                    try {
                        if (!sweep(game, fixture, n, fixedForms)) red++;
                    } catch (RuntimeException e) {
                        blocked++;
                        OUT.printf("FAIL blocked\t%s\t%s\t%d\t%s%n", fixture.sector, fixture.name, n, e);
                        e.printStackTrace(OUT);
                    }
                }
                if (fixedForms && n == 3 && filter.isEmpty()) legacyFarmSite(game);
            }
        }
        if (filter.isEmpty() && !fixedOnly) red += OrderSettlementCases.run();
        OUT.printf("SUMMARY\tcases=%d\tred=%d\tblocked=%d%n", tried, red, blocked);
        if (tried == 0 || red != 0 || blocked != 0) System.exit(1);
    }

    private static Game town(int n) throws Exception {
        Game game = HistoricalLicenceCheck.town("SCH1-R7-sweep-" + n, true);
        HistoricalRecipeCheck.allExcept(game, "");
        ResearchCheck.atMonth(game, ResearchCatalog.knownFrom("FE8") + 24);
        game.setCashForTest(100_000_000);
        game.getLandManager().setOwnedSqFt(8_000_000_000L);
        game.getBuildingManager().setConstructionMaterials(50_000_000);
        PopulationManager people = game.getPopulationManager();
        people.restoreWorkforce(20_000_000);
        double[] heads = new double[WageBand.values().length];
        Arrays.fill(heads, 3_000_000);
        people.restoreSkilledHeads(heads);
        double[] licences = new double[GRADES.length];
        for (JobType grade : GRADES) if (WageBand.of(grade) == WageBand.UNIVERSITY) licences[grade.ordinal()] = 10_000;
        people.restoreLicensed(licences);
        people.setStudying(null);
        people.setImprisoned(0);
        people.setOwners(0);
        double[] wages = people.getWagesPerType();
        for (int i = 0; i < wages.length; i++) wages[i] = i == 0 ? 20 : 10 + i * 2;
        HistoricalRecipeCheck.priceForBothReaders(game, Good.MACHINERY, .001);
        game.getSectors().freight().setPantry(Good.TRUCKS, 450);
        return game;
    }

    private static boolean sweep(Game game, Case fixture, long n, boolean fixedForms) {
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate template = buildings.getTemplateByName(fixture.name);
        if (template == null || template.getEquipment().isEmpty()) throw new IllegalStateException("no such equipment template");
        seed(game, template);
        long standing = buildings.getQuantity(template.getId());
        BuildingsStacks stack = buildings.getStack(template);
        Map<String, Long> offBefore = new LinkedHashMap<>(stack.getUnfittedView());
        Sector owner = game.getSectors().byKey(template.getSector());
        boolean bank = fixture.sector.equals("Bank");

        Books before = books(game, template, owner, bank);
        String[] recipes = template.runningRecipeIds();
        double[] rates = game.getPopulationManager().getWagesPerType().clone();
        double[] fills = game.getPopulationManager().getJobFillRate().clone();
        double trucks = game.getSectors().freight().haulage().trucks();
        String beforeForms = forms(game, fixture);
        double cropsBefore = marketableCrops(game);
        Investor payer = owner == null ? null : game.getSectorInvestor(owner.key());
        if (!fixedForms && owner != null) owner.setCash(100_000_000);
        Quote quoted = quote(game, template, owner, n, fixedForms);
        Fitout fit = quoted.invoice.fitout();
        if (!fit.isChosen()) throw new IllegalStateException("order has no frozen equipment choice");
        Set<String> without = new TreeSet<>(fit.without());
        OrderReceipt receipt = place(game, template, n, quoted.invoice, payer, fixedForms);
        if (stack.getUnderConstruction() != n) throw new IllegalStateException("wrong site quantity");
        if (!FitoutCheck.lots(stack).equals(FitoutCheck.lot(n, without))) {
            throw new IllegalStateException("site held different fitted pieces " + FitoutCheck.lots(stack) + " versus " + without);
        }
        int workPasses = 0;
        while (stack.getUnderConstruction() > 0 && workPasses++ < 120) FitoutCheck.work(game, 100_000_000);
        if (stack.getQuantity() != standing + n || stack.getUnderConstruction() != 0) {
            throw new IllegalStateException("wrong completed quantity " + stack.getQuantity() + " after " + standing);
        }
        for (Equipment equipment : template.getEquipment()) {
            String id = equipment.getId();
            long expected = offBefore.getOrDefault(id, 0L) + (without.contains(id) ? n : 0);
            if (stack.getUnfitted(id) != expected) throw new IllegalStateException("completion changed the quote's fit for " + id);
        }

        Books after = books(game, template, owner, bank);
        String afterForms = forms(game, fixture);
        double crops = marketableCrops(game) - cropsBefore;
        if (!Arrays.equals(recipes, template.runningRecipeIds())
                || !Arrays.equals(rates, game.getPopulationManager().getWagesPerType())
                || !near(trucks + receipt.trucks, game.getSectors().freight().haulage().trucks())) {
            throw new IllegalStateException("opening changed the fixed recipe, wage schedule or paid truck delivery");
        }
        long[] offered = minus(after.offered, before.offered), cityOffered = minus(after.cityOffered, before.cityOffered);
        double hires = after.hires - before.hires;
        double pay = after.payroll - before.payroll;
        double fullPay = after.fullPayroll - before.fullPayroll;
        long wantHires = Arrays.stream(quoted.offered).sum();
        boolean fits = Arrays.equals(quoted.offered, offered) && near(wantHires, hires)
                && near(quoted.payroll, pay) && near(fullPay, pay);
        boolean harvest = Double.isNaN(quoted.marketableCrops) || near(crops, quoted.marketableCrops);
        boolean card = quoted.card == null || Arrays.equals(quoted.card.crew(), offered)
                && near(quoted.card.fullPayroll(game), pay)
                && near(quoted.card.running(), template.getUpkeep() + payrollAtFill(offered, rates, fills));
        if (fixedForms) fixedOracle(fixture, (int) n, offered, pay);
        OUT.printf("%s\t%s\t%s\t%d\t%s\tbaseline=%d,%s\tfrozenOff=%s\tprice=%.9f\tquote=%s\toffered=%s\tcity=%s"
                        + "\tquoteHires=%d\thires=%.9f\tquotePay=%.9f\tpaid=%.9f\tfullPay=%.9f%s\tmonth=%d\trecipes=%s\tworkPasses=%d\tbefore=%s\tafter=%s%s%n",
                fits && card && harvest ? "PASS" : "FAIL", fixture.sector, fixture.name, n, receipt.door,
                standing, offBefore, without, quoted.invoice.total, Arrays.toString(quoted.offered), Arrays.toString(offered),
                Arrays.toString(cityOffered), wantHires, hires, quoted.payroll, pay, fullPay,
                quoted.card == null ? "" : "\tsingleCard=" + Arrays.toString(quoted.card.crew())
                        + "\tsingleCardPay=" + quoted.card.fullPayroll(game) + "\tsingleCardRunning=" + quoted.card.running(),
                game.getMonth(), Arrays.toString(recipes), workPasses, beforeForms, afterForms,
                (Double.isNaN(quoted.marketableCrops) ? "" : "\tmarketableCrops=" + crops + "\tquotedCrops=" + quoted.marketableCrops)
                        + String.format("\torderDue=%.9f\torderDebit=%.9f\tlandCredit=%.9f\tfittingReceipt=%.9f\tdrawGoods=%d\tyard=%d\tdeliveredTrucks=%.3f",
                                receipt.due, receipt.debit, receipt.land, receipt.fitting, receipt.goods, receipt.yard, receipt.trucks));
        return fits && card && harvest;
    }

    private static double marketableCrops(Game game) {
        var farms = game.getSectors().agriculture();
        return farms.getCapacity(Good.CROPS) - farms.getHorseFeedAtCapacity();
    }

    private static void legacyFarmSite(Game game) {
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate mixed = buildings.getTemplateByName("Mixed Farm");
        BuildingsTemplate grain = buildings.getTemplateByName("Grain Farm");
        BuildingsStacks oldSite = buildings.getStack(mixed);
        Sector fields = game.getSectors().agriculture();
        mixed.setCashCost(1_000_000 * mixed.getCashCost());
        long[] before = fields.postsPerTier();
        Map<String, Long> absences = new LinkedHashMap<>(oldSite.getUnfittedView());
        buildings.addStack(mixed, 1, false);
        if (oldSite.getLooseOnSite() != 1) throw new IllegalStateException("legacy site was recorded as a priced lot");
        Set<String> oldFit = StackCrew.looseFit(game, oldSite);
        Set<String> grainFit = new TreeSet<>(), mixedFit = new TreeSet<>();
        for (Equipment piece : grain.getEquipment()) grainFit.add(piece.getId());
        for (Equipment piece : mixed.getEquipment()) mixedFit.add(piece.getId());
        if (oldFit.equals(mixedFit)) throw new IllegalStateException("legacy fixture must omit equipment");
        double[] legacyJobs = buildings.siteJobArray(fields.key(), grain);
        long[] grainWithSite = new StackCrew.Opening(game, grain, grainFit, grain.runningRecipeIds()).at(1);
        long[] mixedWithSite = new StackCrew.Opening(game, mixed, mixedFit, mixed.runningRecipeIds()).at(1);
        FitoutCheck.work(game, 100_000_000);
        if (oldSite.getLooseOnSite() != 0) throw new IllegalStateException("the legacy farm did not finish");
        long[] completed = minus(fields.postsPerTier(), before);
        for (Equipment piece : mixed.getEquipment()) {
            String id = piece.getId();
            if (oldSite.getUnfitted(id) != absences.getOrDefault(id, 0L) + (oldFit.contains(id) ? 0 : 1))
                throw new IllegalStateException("legacy finish changed the previewed fit for " + id);
        }
        for (int i = 0; i < completed.length; i++) {
            if (completed[i] != legacyJobs[i]) throw new IllegalStateException("legacy site offered different jobs at " + GRADES[i]);
        }
        long[] grainNow = new StackCrew.Opening(game, grain, grainFit, grain.runningRecipeIds()).at(1);
        long[] mixedNow = new StackCrew.Opening(game, mixed, mixedFit, mixed.runningRecipeIds()).at(1);
        if (!Arrays.equals(grainWithSite, grainNow) || !Arrays.equals(mixedWithSite, mixedNow))
            throw new IllegalStateException("the same offer changed when the loose farm actually opened");
        OUT.printf("PASS legacy Mixed Farm fit=%s offered=%s, next Mixed Farm=%s, next Grain Farm=%s%n",
                new TreeSet<>(oldFit), Arrays.toString(completed), Arrays.toString(mixedNow), Arrays.toString(grainNow));
    }

    private static void seed(Game game, BuildingsTemplate template) {
        BuildingManager buildings = game.getBuildingManager();
        long have = buildings.getQuantity(template.getId());
        if (have < BASELINE) buildings.addStack(template, BASELINE - have, true);
        BuildingsStacks stack = buildings.getStack(template);
        for (Equipment equipment : template.getEquipment()) stack.setUnfitted(equipment.getId(), 1);
        // Carry one real unfitted cohort, plus most of the fleet fitted. The native
        // form counters see the other farm stacks and the other freight forms too.
        game.getEquipmentForms().apply(game);
        HistoricalRecipeCheck.run(game);
    }

    private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n, boolean fixedForms) {
        if (fixedForms) {
            Set<String> fitted = new TreeSet<>();
            for (Equipment piece : template.getEquipment()) fitted.add(piece.getId());
            Fitout fit = Fitout.without(template, Set.of());
            Game.BuildQuote invoice = game.quoteBuildWithFitout(fit, n);
            StackCrew.Opening opening = new StackCrew.Opening(game, template, fitted, template.runningRecipeIds());
            FleetEconomics change = opening.economics(n, 0);
            long[] offered = change.crew();
            RecipeChanges.CrewRange[] bounds = opening.range(1, 4, false);
            for (int i = 0; i < offered.length; i++) {
                if (offered[i] < bounds[i].low() || offered[i] > bounds[i].high())
                    throw new IllegalStateException("staffing search excludes the actual offer for " + GRADES[i]);
            }
            return new Quote(invoice, offered,
                    FleetEconomics.payroll(offered, game.getPopulationManager().getWagesPerType(), null), null,
                    Sectors.AGRICULTURE.equals(template.getSector()) ? change.marketable(Good.CROPS) : Double.NaN);
        }
        Game.BuildQuote invoice = game.quoteBuild(template, n);
        double[] orderBar = BuildAdvice.needs(game, Map.of(template, n));
        long[] offered = new long[GRADES.length];
        double payroll = 0;
        double[] wages = game.getPopulationManager().getWagesPerType();
        for (int i = 0; i < offered.length; i++) {
            offered[i] = Math.round(orderBar[i]);
            if (offered[i] != orderBar[i]) throw new IllegalStateException("fractional offered posts at grade " + GRADES[i]);
            payroll += orderBar[i] * wages[i];
        }
        BuildCard.Figures card = n == 1 ? BuildCard.of(game, template, null) : null;
        double crops = Sectors.AGRICULTURE.equals(template.getSector())
                ? game.getBusinessInvestment().order(owner, invoice).marketable(Good.CROPS) : Double.NaN;
        return new Quote(invoice, offered, payroll, card, crops);
    }

    private static OrderReceipt place(Game game, BuildingsTemplate template, long n, Game.BuildQuote invoice,
                                      Investor payer, boolean fixedForms) {
        FleetPlan plan = invoice.plan();
        Map<Good, DrawStart> draws = new EnumMap<>(Good.class);
        for (Good good : plan.delivery().goods().keySet()) {
            GoodsMarket market = game.getMarkets().get(good);
            draws.put(good, new DrawStart(market.monthsDraws().size(), market.getDrawn()));
        }
        double treasury = game.getCash(), cash = payer == null ? treasury : payer.getCash();
        long yard = game.getBuildingManager().getConstructionMaterials();
        double fitting = game.getSectors().construction().getFittingThisMonth();
        double trucks = game.getSectors().freight().haulage().trucks();
        int month = game.getMonth();
        boolean paid = !fixedForms && placePaid(game, template, n, payer);
        if (!paid) game.getBuildingManager().addStack(template, n, false, invoice.fitout());
        if (game.getMonth() != month) throw new IllegalStateException("placing the order advanced the quote's month");

        double land = paid && payer != null ? plan.landCost() : 0;
        double due = paid ? invoice.total + land : 0;
        double debit = cash - (payer == null ? game.getCash() : payer.getCash());
        double cityCredit = game.getCash() - treasury;
        double fittingReceipts = game.getSectors().construction().getFittingThisMonth() - fitting;
        long handedOver = yard - game.getBuildingManager().getConstructionMaterials();
        double deliveredTrucks = game.getSectors().freight().haulage().trucks() - trucks;
        cents("payer debit", due, debit);
        if (payer != null) cents("land credited to the city", land, cityCredit);
        cents("fitting receipts", paid ? plan.equipmentCost() : 0, fittingReceipts);
        long yardDue = paid ? Math.min(yard, Math.round(invoice.materialsNeeded)) : 0;
        if (handedOver != yardDue) throw new IllegalStateException("yard gave " + handedOver + " of " + yardDue + " units");
        if (!near(deliveredTrucks, paid ? plan.deliveredTrucks() : 0))
            throw new IllegalStateException("different truck delivery at the build door");
        for (var entry : draws.entrySet()) {
            Good good = entry.getKey();
            checkDraw(game.getMarkets().get(good), entry.getValue(), plan.delivery().goods().get(good).quote(), paid);
        }
        String door = fixedForms ? "fixed-physical" : !paid ? "refused-door-physical" : payer == null ? "city-door" : "firm-door";
        return new OrderReceipt(door, due, debit, payer == null ? 0 : cityCredit, fittingReceipts,
                paid ? draws.size() : 0, handedOver, deliveredTrucks);
    }

    private static boolean placePaid(Game game, BuildingsTemplate template, long n, Investor payer) {
        if (payer == null) return FitoutCheck.cityOrder(game, template, n);
        boolean[] placed = { false };
        HistoricalRecipeCheck.silent(() -> placed[0] = game.buildFor(payer, template, n));
        return placed[0];
    }

    private static void checkDraw(GoodsMarket market, DrawStart start, Markets.Draw quote, boolean paid) {
        double local = 0, imported = 0, localCost = 0, importCost = 0;
        List<Trade> ledger = market.monthsDraws();
        for (Trade trade : ledger.subList(start.trades, ledger.size())) {
            if (!Sectors.CONSTRUCTION.equals(trade.buyer())) throw new IllegalStateException("wrong equipment buyer " + trade);
            if (trade.isImport()) {
                imported += trade.units();
                importCost += trade.value();
            } else {
                local += trade.units();
                localCost += trade.value();
            }
        }
        if (!near(market.getDrawn() - start.requested, paid ? quote.units() : 0)
                || !near(local, paid ? quote.local() : 0) || !near(imported, paid ? quote.imported() : 0))
            throw new IllegalStateException("different supplier units of " + market.good());
        cents("local " + market.good() + " receipts", paid ? quote.localCost() : 0, localCost);
        cents("imported " + market.good() + " receipts", paid ? quote.importCost() : 0, importCost);
    }

    private static void cents(String line, double expected, double actual) {
        if (!(Math.abs(expected - actual) <= .00001))
            throw new IllegalStateException(line + ": quoted " + expected + ", booked " + actual);
    }

    private static double payrollAtFill(long[] actualCrew, double[] wages, double[] fill) {
        double total = 0;
        for (int i = 0; i < actualCrew.length; i++) total += actualCrew[i] * wages[i] * fill[i];
        return total;
    }

    private static void fixedOracle(Case fixture, int n, long[] offered, double paid) {
        long[] expected = new long[GRADES.length];
        double pay;
        switch (fixture.name) {
            case "Mixed Farm" -> {
                expected[0] = n;
                expected[1] = n;
                pay = 32 * n;
            }
            case "Grain Farm" -> {
                expected[0] = 3 * n;
                expected[1] = Math.max(2, n);
                pay = new double[] {0, 84, 144, 216}[n];
            }
            case "Truck Depot" -> {
                expected[0] = -2 * n - 1;
                expected[1] = new long[] {0, 18, 36, 55}[n];
                expected[4] = 3 * n;
                pay = new double[] {0, 210, 440, 682}[n];
            }
            default -> throw new IllegalArgumentException(fixture.name);
        }
        if (!Arrays.equals(expected, offered) || !near(pay, paid)) {
            throw new IllegalStateException("native fixed-fit oracle changed " + Arrays.toString(offered) + " payroll " + paid);
        }
    }

    private static String forms(Game game, Case fixture) {
        if (fixture.sector.equals("Freight") || fixture.sector.equals("Public harbour")) {
            var freight = game.getSectors().freight();
            var haulage = freight.haulage();
            long diploma = game.getBuildingManager().getOwnedJobArrayBySector(freight.key())[JobType.DIPLOMA.ordinal()];
            return String.format(Locale.ROOT, "truck=%.3f room=%.3f driven=%.9f horse=%.9f carters=%d ownedDiploma=%d offeredShare=%.9f",
                    haulage.trucks(), haulage.depotRoom(), haulage.getDriverShare(), haulage.getHorseShare(),
                    haulage.getCarters(), diploma, haulage.offeredShare(JobType.DIPLOMA));
        }
        if (fixture.sector.equals("Agriculture")) {
            var farms = game.getSectors().agriculture();
            return String.format(Locale.ROOT, "horse=%.9f feed=%.9f autonomous=%.9f machines=%.3f",
                    farms.getHorseShare(), farms.getHorseFeedAtCapacity(), farms.autonomousMachines(), farms.machines());
        }
        return "-";
    }

    private static Books books(Game game, BuildingsTemplate template, Sector owner, boolean bank) {
        game.getEquipmentForms().apply(game);
        game.getRecipes().apply(game);
        game.getSectors().freight().haulage().strikeDrivers();
        BuildingManager buildings = game.getBuildingManager();
        PopulationManager people = game.getPopulationManager();
        long[] city = game.getJobs();
        people.updateJobs(city);
        double[] fill = people.getJobFillRate();
        double[] wages = people.getWagesPerType();
        for (int i = 0; i < city.length; i++) {
            if (city[i] != 0 && fill[i] != 1) throw new IllegalStateException("fixture is short of " + GRADES[i]);
        }
        people.UpdateTotalWagePerType();
        EconomyManager economy = game.getEconomyManager();
        economy.updateJobFillRate(fill);
        economy.updateWages(wages, buildings.getJobArrayByName("Commercial Bank"));
        if (owner != null && !bank) {
            return new Books(owner.postsOfferedPerTier(), city, owner.getWorkers(), owner.getPayroll(), owner.getPayrollAtFullStaffing());
        }
        if (bank) {
            Bank paying = game.getBank();
            double cash = paying.getCash();
            paying.payRunning(economy.getBankPayroll(), 0);
            double paid = cash - paying.getCash();
            paying.setCash(cash);
            long[] offered = buildings.getJobArrayByName(template.getName());
            return new Books(offered, city, hires(offered, fill), paid, economy.getBankPayroll());
        }
        if (template.berthCargo() != null) {
            long[] offered = buildings.getCrewArrayByCargo(template.berthCargo());
            double paid = game.getSectors().freight().portsPayroll();
            return new Books(offered, city, hires(offered, fill), paid, paid);
        }
        BuildingType type = template.getCategory();
        long[] offered = buildings.getJobArrayPerCategory(type);
        double actual = buildings.getCategoryPayroll(type, wages, fill);
        if (type == BuildingType.ELECTRICITY || type == BuildingType.WATER) {
            ServicesManager services = game.getServicesManager();
            services.updateJobFillRate(fill);
            services.updateServiceWages(wages);
            UtilitiesHandler utilities = services.getUtilitiesHandler();
            utilities.updateJobFillRate(fill);
            utilities.updateUtilitiyWages(wages, buildings.getJobArrayPerCategory(BuildingType.ELECTRICITY),
                    buildings.getJobArrayPerCategory(BuildingType.WATER));
            actual = type == BuildingType.ELECTRICITY ? utilities.getElectricityPayroll() : utilities.getWaterPayroll();
        }
        return new Books(offered, city, hires(offered, fill), actual, buildings.getCategoryPayroll(type, wages, fill));
    }

    private static double hires(long[] offered, double[] fill) {
        double hires = 0;
        for (int i = 0; i < offered.length; i++) hires += offered[i] * fill[i];
        return hires;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-7 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    private static long[] minus(long[] after, long[] before) {
        long[] change = new long[after.length];
        for (int i = 0; i < change.length; i++) change[i] = after[i] - before[i];
        return change;
    }
}





