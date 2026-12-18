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
    private static final double CENT = .00001;
    private static final double UNITS = .0000001;
    private static final int SITE_OUTPUT = 100_000_000;

    private record Case(String name, String sector) {}
    private static final List<Case> CASES = List.of(
            new Case("Mixed Farm", "Agriculture"),
            new Case("Grain Farm", "Agriculture"),
            new Case("Vehicle Works", "Automotive"),
            new Case("Contact Centre", "Business Services"),
            new Case("Cement Plant", "Cement & Concrete"),
            new Case("Meat Works", "Food Processing"),
            new Case("Logging Camp", "Forestry"),
            new Case("Truck Depot", "Freight"),
            new Case("Rail Terminal", "Freight"),
            new Case("Electric Arc Furnace", "Heavy Industry"),
            new Case("Steel Mini-Mill", "Heavy Industry"),
            new Case("Industrial Bakery", "Industry"),
            new Case("Fabrication Shop", "Manufacturing"),
            new Case("Construction Materials Plant", "Materials"),
            new Case("Convenience Store", "Retail"),
            new Case("Sawmill", "Wood Products"),
            new Case("Commercial Bank", "Bank"),
            new Case("Coal Power Plant", "Public electricity"),
            new Case("Water Treatment Plant", "Public water"),
            new Case("Desalination Plant", "Public water"),
            new Case("Bulk Terminal", "Public harbour"),
            new Case("Iron Mine", "Mining"),
            new Case("Quarry", "Quarrying"),
            new Case("Copper Mine & Mill", "Copper Mining"),
            new Case("Underground Coal Mine", "Coal Mining"));

    private record Books(long[] offered, long[] cityOffered, double[] cityWages, double hires, double payroll,
                         double fullPayroll) {}
    private record Quote(Game.BuildRun run, BusinessInvestment.OpeningOrder opening, Game.BuildQuote invoice,
                         long[] offered, double payroll, BuildCard.Figures card, double marketableCrops) {}
    private record DrawStart(int trades, double requested, Map<String, Double> inventory) {}
    private record OrderReceipt(String door, double due, double debit, double land, double fitting,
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
                if (!fixedForms) {
                    for (Case fixture : CASES) {
                        if (!selected(filter, fixture)) continue;
                        BuildingsTemplate template = game.getBuildingManager().getTemplateByName(fixture.name);
                        if (template.site() != null) refusal(game, template, n, game.getSectorInvestor(template.getSector()));
                    }
                }
                prepareMixedBaselines(game, filter, fixedForms);
                for (Case fixture : CASES) {
                    if (fixedForms && !Set.of("Mixed Farm", "Grain Farm", "Truck Depot").contains(fixture.name)) continue;
                    if (!selected(filter, fixture)) continue;
                    tried++;
                    try {
                        if (!sweep(game, fixture, n, fixedForms)) red++;
                    } catch (RuntimeException e) {
                        blocked++;
                        OUT.printf("FAIL blocked\t%s\t%s\t%d\t%s%n", fixture.sector, fixture.name, n, e);
                        e.printStackTrace(OUT);
                    }
                }
                if (!fixedForms && filter.isEmpty()) licenceControl(game, n);
                if (fixedForms && n == 3 && filter.isEmpty()) legacyFarmSite(game);
            }
        }
        if (filter.isEmpty() && !fixedOnly) red += OrderSettlementCases.run();
        OUT.printf("SUMMARY\tcases=%d\tred=%d\tblocked=%d%n", tried, red, blocked);
        if (tried == 0 || red != 0 || blocked != 0) System.exit(1);
    }

    private static boolean selected(List<String> filter, Case fixture) {
        return filter.isEmpty() || filter.contains(fixture.name.replace(' ', '_')) || filter.contains(fixture.sector.replace(' ', '_'));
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
        for (int pass = 0; pass < 120 && !game.getBuildingManager().getStacksUnderConstruction().isEmpty(); pass++) {
            work(game, SITE_OUTPUT);
        }
        if (!game.getBuildingManager().getStacksUnderConstruction().isEmpty())
            throw new IllegalStateException("the founding sites did not open");
        return game;
    }

    private static void prepareMixedBaselines(Game game, List<String> filter, boolean fixedForms) {
        List<String> early = fixedForms ? List.of("Mixed Farm", "Truck Depot")
                : List.of("Mixed Farm", "Truck Depot", "Industrial Bakery");
        List<Case> prepare = CASES.stream().filter(f -> early.contains(f.name) && selected(filter, f)).toList();
        if (prepare.isEmpty()) return;
        // Hire construction capacity before the mixed baseline's private refits fall behind the town's repairs.
        var buildings = game.getBuildingManager();
        var depot = buildings.getTemplateByName("Construction Depot");
        deliver(game, game.quoteBuild(depot, 16), game.getSectors().construction());
        var people = game.getPopulationManager();
        var builders = game.getSectors().construction();
        builders.strikeCrews(buildings.getTotalConstructionCapacity(), buildings.getTotalConstructionCapacity());
        people.updateJobs(game.getJobs());
        game.getEconomyManager().updateJobFillRate(people.getJobFillRate());
        for (Case fixture : prepare) {
            var template = buildings.getTemplateByName(fixture.name);
            seed(game, template, game.getSectors().byKey(template.getSector()));
        }
    }

    private static boolean sweep(Game game, Case fixture, long n, boolean fixedForms) {
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate template = buildings.getTemplateByName(fixture.name);
        if (template == null || template.getEquipment().isEmpty()) throw new IllegalStateException("no such equipment template");
        buildings.setConstructionMaterials(50_000_000);
        Sector owner = game.getSectors().byKey(template.getSector());
        Investor payer = owner == null ? null : game.getSectorInvestor(owner.key());
        if (template.site() != null) mineralGround(game, template.site(), BASELINE + n);
        seed(game, template, owner);
        long standing = buildings.getQuantity(template.getId());
        BuildingsStacks stack = buildings.getStack(template);
        Map<String, Long> offBefore = new LinkedHashMap<>(stack.getUnfittedView());
        boolean bank = fixture.sector.equals("Bank");

        Books before = books(game, template, owner, bank);
        String[] recipes = template.runningRecipeIds();
        double[] rates = game.getPopulationManager().getWagesPerType().clone();
        double[] fills = game.getPopulationManager().getJobFillRate().clone();
        double trucks = game.getSectors().freight().haulage().trucks();
        String beforeForms = forms(game, fixture);
        double cropsBefore = marketableCrops(game);
        boolean repriceMaterials = !fixedForms && fixture.name.equals("Cement Plant") && n == 2;
        if (repriceMaterials) prepareMaterials(game, template, n);
        Quote quoted = quote(game, template, owner, n, fixedForms);
        boolean financed = !fixedForms && fixture.name.equals("Coal Power Plant") && n == 1;
        if (financed) {
            quoted = staleCityOffer(game, template, quoted);
        }
        Fitout fit = quoted.invoice.fitout();
        if (!fit.isChosen()) throw new IllegalStateException("order has no frozen equipment choice");
        Set<String> without = new TreeSet<>(fit.without());
        OrderReceipt receipt = place(game, quoted.run, quoted.opening, payer, true, financed);
        if (stack.getUnderConstruction() != n) throw new IllegalStateException("wrong site quantity");
        if (!FitoutCheck.lots(stack).equals(FitoutCheck.lot(n, without))) {
            throw new IllegalStateException("site held different fitted pieces " + FitoutCheck.lots(stack) + " versus " + without);
        }
        if (repriceMaterials) HistoricalRecipeCheck.priceForBothReaders(game, Good.MATERIALS,
                2 * game.getMarkets().get(Good.MATERIALS).importPrice());
        int workPasses = complete(game, quoted.invoice, payer, true, repriceMaterials);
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
                || !sameUnits(trucks + receipt.trucks, game.getSectors().freight().haulage().trucks())) {
            throw new IllegalStateException("opening changed the fixed recipe, wage schedule or paid truck delivery");
        }
        long[] offered = minus(after.offered, before.offered), cityOffered = minus(after.cityOffered, before.cityOffered);
        double hires = after.hires - before.hires;
        double pay = after.payroll - before.payroll;
        double fullPay = after.fullPayroll - before.fullPayroll;
        long wantHires = Arrays.stream(quoted.offered).sum();
        boolean fits = Arrays.equals(quoted.offered, offered) && Arrays.equals(quoted.offered, cityOffered)
                && wantHires == hires && moneyMatches(quoted.payroll, pay) && moneyMatches(fullPay, pay);
        checkIncome(quoted.offered, rates, before, after);
        boolean harvest = Double.isNaN(quoted.marketableCrops) || sameUnits(crops, quoted.marketableCrops);
        boolean card = quoted.card == null || Arrays.equals(quoted.card.crew(), offered)
                && moneyMatches(quoted.card.fullPayroll(game), pay)
                && moneyMatches(quoted.card.running(), template.getUpkeep() + payrollAtFill(offered, rates, fills));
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
                                 receipt.due, receipt.debit, receipt.land, receipt.fitting,
                                 quoted.invoice.plan().delivery().goods().size(), receipt.yard, receipt.trucks));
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
        Game.BuildQuote invoice = game.quoteBuildWithFitout(Fitout.whole(mixed), 1);
        queue(game, invoice, fields);
        if (oldSite.getLooseOnSite() != 1) throw new IllegalStateException("legacy site was recorded as a priced lot");
        Set<String> oldFit = StackCrew.looseFit(game, oldSite);
        Set<String> grainFit = new TreeSet<>(), mixedFit = new TreeSet<>();
        for (Equipment piece : grain.getEquipment()) grainFit.add(piece.getId());
        for (Equipment piece : mixed.getEquipment()) mixedFit.add(piece.getId());
        if (oldFit.equals(mixedFit)) throw new IllegalStateException("legacy fixture must omit equipment");
        double[] legacyJobs = buildings.siteJobArray(fields.key(), grain);
        long[] grainWithSite = new StackCrew.Opening(game, grain, grainFit, grain.runningRecipeIds()).at(1);
        long[] mixedWithSite = new StackCrew.Opening(game, mixed, mixedFit, mixed.runningRecipeIds()).at(1);
        work(game, SITE_OUTPUT);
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

    private static void seed(Game game, BuildingsTemplate template, Sector owner) {
        BuildingManager buildings = game.getBuildingManager();
        long have = buildings.getQuantity(template.getId());
        double trucks = game.getSectors().freight().haulage().trucks();
        BuildingsStacks stack = buildings.getStack(template);
        Set<String> absent = new TreeSet<>();
        for (Equipment piece : template.getEquipment()) {
            if (stack == null || stack.getUnfitted(piece.getId()) == 0) absent.add(piece.getId());
        }
        if (have < BASELINE && !absent.isEmpty()) {
            prepareBaselineLot(game, Fitout.without(template, absent), 1, owner);
            have++;
        }
        if (have < BASELINE) {
            prepareBaselineLot(game, Fitout.without(template, Set.of()), BASELINE - have, owner);
        }
        stack = buildings.getStack(template);
        if (stack.getQuantity() < BASELINE || stack.getUnderConstruction() != 0)
            throw new IllegalStateException("the paid baseline did not open");
        Investor payer = owner == null ? game.getGovernmentInvestor() : game.getSectorInvestor(owner.key());
        for (Equipment piece : template.getEquipment()) {
            while (stack.getUnfitted(piece.getId()) > 1) {
                if (owner == null) game.setCashForTest(100_000_000);
                else owner.setCash(100_000_000);
                double before = payer.getCash();
                long unfitted = stack.getUnfitted(piece.getId());
                String refused = game.fit(payer, stack, piece);
                if (refused != null || !(payer.getCash() < before))
                    throw new IllegalStateException("baseline refit did not pay for " + piece.getId() + ": " + refused);
                HistoricalRecipeCheck.silent(() -> {
                    for (int pass = 0; pass < 120 && !game.getFittings().isEmpty(); pass++) game.workTheFittings();
                });
                if (!game.getFittings().isEmpty() || stack.getUnfitted(piece.getId()) != unfitted - 1)
                    throw new IllegalStateException("baseline refit did not complete " + piece.getId() + ": "
                            + game.getFittings().pointsOwed() + " points owed, " + game.getConstructionOutput()
                            + " crew output, " + game.getMaintenancePoints() + " needed for repairs");
            }
            if (stack.getUnfitted(piece.getId()) != 1 || stack.getQuantity() < 2)
                throw new IllegalStateException("the paid baseline has no mixed cohort for " + piece.getId());
        }
        // Keep the pre-existing freight control after the separately paid baseline. The measured
        // order's own delivery is accounted for in full and remains in the fleet.
        game.getSectors().freight().setPantry(Good.TRUCKS, trucks);
        game.getEquipmentForms().apply(game);
        HistoricalRecipeCheck.run(game);
    }

    private static void prepareBaselineLot(Game game, Fitout fit, long count, Sector owner) {
        if (owner != null) {
            deliver(game, game.quoteBuildWithFitout(fit, count), owner);
            return;
        }
        var template = fit.template();
        boolean staleSupplier = template.getName().equals("Coal Power Plant") && fit.comesWith("steam-turbine");
        long yard = game.getBuildingManager().getConstructionMaterials();
        if (staleSupplier) prepareMaterials(game, template, count);
        Game.BuildRun held = game.quoteBuildRun(fit, count);
        if (staleSupplier) {
            double local = held.rows().get(template).materialsFromPlant;
            Sector maker = game.getSectors().materials();
            maker.setStock(Good.MATERIALS, maker.getStock(Good.MATERIALS) + 1);
            Balance before = Balance.read(game, null);
            var draws = markets(game);
            var jobs = game.getJobs();
            var sites = sites(game);
            var stale = game.placeBuildRun(held);
            if (stale.placed() != 0 || stale.issued() || stale.replacement() == null)
                throw new IllegalStateException("the explicit city fit did not reject its stale supplier");
            var replacement = stale.replacement().rows().get(template);
            if (!fit.equals(replacement.fitout())) throw new IllegalStateException("validation substituted a different fit");
            units("replacement local materials", local + 1, replacement.materialsFromPlant);
            unchanged(game, null, before, draws, jobs, sites);
            OUT.println("PASS stale explicit city fit refused before accepting its replacement supplier");
            held = stale.replacement();
        }
        var opening = game.getBusinessInvestment().order(null, held.rows().get(template));
        place(game, held, opening, null, true, false);
        complete(game, opening.invoice(), null, false, false);
        if (staleSupplier) game.getBuildingManager().setConstructionMaterials(yard);
    }

    private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n, boolean fixedForms) {
        Game.BuildRun run = owner == null && !fixedForms ? game.quoteBuildRun(Map.of(template, n)) : null;
        return quote(game, template, owner, n, fixedForms, run);
    }

    private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n,
                               boolean fixedForms, Game.BuildRun run) {
        Game.BuildQuote invoice = run != null ? run.rows().get(template) : fixedForms
                ? game.quoteBuildWithFitout(Fitout.without(template, Set.of()), n) : game.quoteBuild(template, n);
        BusinessInvestment.OpeningOrder opening = game.getBusinessInvestment().order(owner, invoice);
        if (opening.invoice() != invoice) throw new IllegalStateException("the appraisal replaced the invoice");
        long[] offered = opening.crew();
        if (fixedForms) {
            StackCrew.Opening plan = invoice.plan().opening(opening.unit());
            RecipeChanges.CrewRange[] bounds = plan.range(1, 4);
            for (int i = 0; i < offered.length; i++) {
                if (offered[i] < bounds[i].low() || offered[i] > bounds[i].high())
                    throw new IllegalStateException("staffing search excludes the actual offer for " + GRADES[i]);
            }
        } else {
            double[] orderBar = run == null ? BuildAdvice.needs(game, Map.of(template, n)) : run.needs();
            for (int i = 0; i < offered.length; i++) {
                if (offered[i] != orderBar[i]) throw new IllegalStateException("different order bar posts at " + GRADES[i]);
            }
        }
        double payroll = FleetEconomics.payroll(offered, game.getPopulationManager().getWagesPerType(), null);
        BuildCard.Figures card = n == 1 && !fixedForms ? BuildCard.of(game, template, null) : null;
        double crops = Sectors.AGRICULTURE.equals(template.getSector())
                ? opening.marketable(Good.CROPS) : Double.NaN;
        return new Quote(run, opening, invoice, offered, payroll, card, crops);
    }

    private record Balance(double treasury, double payer, double landSales, double allocated, double unearned,
                           double fitting, long yard, double trucks, double publicDebt, double firmDebt,
                           int receipt, int month) {
        static Balance read(Game game, Investor payer) {
            var builders = game.getSectors().construction();
            var land = game.getLandManager();
            return new Balance(game.getCash(), payer == null ? game.getCash() : payer.getCash(),
                    land.getLandSalesThisMonth(), land.getAllocatedSqFt(), builders.getUnearnedRevenue(),
                    builders.getFittingThisMonth(), game.getBuildingManager().getConstructionMaterials(),
                    game.getSectors().freight().haulage().trucks(), game.getDebtManager().getAllPrincipal(),
                    payer == null ? 0 : game.getEconomyManager().getBusinessDebtManager().getPrincipal(payer.getName()),
                    game.getReceiptSerial(), game.getMonth());
        }
    }

    private static Map<Good, DrawStart> markets(Game game) {
        Map<Good, DrawStart> before = new EnumMap<>(Good.class);
        for (Good good : Good.values()) {
            GoodsMarket market = game.getMarkets().get(good);
            Map<String, Double> inventory = new LinkedHashMap<>();
            for (Sector sector : game.getSectors().all()) {
                if (sector.isMaker(good)) inventory.put(sector.key(), sector.getStock(good));
            }
            before.put(good, new DrawStart(market.monthsDraws().size(), market.getDrawn(), inventory));
        }
        return before;
    }

    private static void compareDraws(Game game, Map<Good, DrawStart> before, Map<Good, Markets.Draw> expected) {
        for (Good good : Good.values()) checkDraw(game, good, before.get(good), expected.get(good));
    }

    private static void unchanged(Game game, Investor payer, Balance balance, Map<Good, DrawStart> draws,
                                  long[] jobs, List<String> sites) {
        if (!balance.equals(Balance.read(game, payer)) || !Arrays.equals(jobs, game.getJobs())
                || !sites.equals(sites(game)))
            throw new IllegalStateException("the rejected order changed a balance, receipt, site or city posts");
        compareDraws(game, draws, Map.of());
    }

    private static List<String> sites(Game game) {
        return game.getBuildingManager().getStacksUnderConstruction().stream()
                .map(site -> site.getBuilding().getId() + " / " + site.getQuantity() + " / " + FitoutCheck.lots(site)
                        + " / " + site.getMaterialsOwed() + " / " + site.getConstructionProgress())
                .toList();
    }

    private static void refusal(Game game, BuildingsTemplate template, long n, Investor payer) {
        Balance before = Balance.read(game, payer);
        var goods = markets(game);
        var posts = game.getJobs();
        var sites = sites(game);
        boolean[] placed = { false };
        HistoricalRecipeCheck.silent(() -> placed[0] = game.buildFor(payer, template, n));
        if (placed[0] || game.blocker(template, n, Landmasses.CHOSEN) != Game.BuildResult.NO_DEPOSIT)
            throw new IllegalStateException("untreated " + template.getName() + " must be refused on deposit for " + n);
        unchanged(game, payer, before, goods, posts, sites);
        OUT.println("PASS untreated deposit refusal: " + n + " " + template.getName());
    }

    private static void licenceControl(Game game, int n) {
        var template = game.getBuildingManager().getTemplateByName("Engineering Services Office");
        var owner = game.getSectors().businessServices();
        var payer = game.getSectorInvestor(owner.key());
        var people = game.getPopulationManager();
        var licenses = people.getLicensedHeads().clone();
        var blocked = licenses.clone();
        blocked[template.getRequiresLicence().ordinal()] = 0;
        people.restoreLicensed(blocked);
        var opening = game.getBusinessInvestment().order(owner, game.quoteBuild(template, n));
        var balance = Balance.read(game, payer);
        var draws = markets(game);
        var jobs = game.getJobs();
        var sites = sites(game);
        if (game.hasLicencesFor(template, n) || game.buildFor(payer, template, n, opening))
            throw new IllegalStateException("unlicensed engineering opened works");
        unchanged(game, payer, balance, draws, jobs, sites);
        people.restoreLicensed(licenses);
        if (game.buildFor(game.getSectorInvestor(Sectors.FREIGHT), template, n, opening)
                || game.buildFor(payer, template, n + 1, opening))
            throw new IllegalStateException("a different payer or quantity used the engineering order");
        unchanged(game, payer, balance, draws, jobs, sites);
        Books before = books(game, template, owner, false);
        place(game, null, opening, payer, true, false);
        complete(game, opening.invoice(), payer, true, false);
        Books after = books(game, template, owner, false);
        long[] expected = new long[GRADES.length];
        expected[JobType.DIPLOMA.ordinal()] = 12L * n;
        expected[JobType.COLLEGE_ENGINEERING.ordinal()] = 30L * n;
        expected[JobType.UNIV_HIGHTECH_ENG.ordinal()] = 78L * n;
        if (!Arrays.equals(expected, minus(after.offered, before.offered))
                || !Arrays.equals(expected, minus(after.cityOffered, before.cityOffered)))
            throw new IllegalStateException("the licensed office did not hire its actual job grades");
        checkIncome(expected, people.getWagesPerType(), before, after);
        cents("licensed employer payroll", FleetEconomics.payroll(expected, people.getWagesPerType(), null),
                after.payroll - before.payroll);
        OUT.println("PASS " + n + " licensed offices refused unqualified work, then opened with their own paid posts");
    }

    private static void mineralGround(Game game, BuildingsTemplate.Site site, long sites) {
        LandManager land = game.getLandManager();
        CityLand owned = game.getCityLand();
        World world = World.of(owned.key());
        int cx = (int) (owned.siteX() / World.CELL), cy = (int) (owned.siteY() / World.CELL);
        Deposit chosen = null;
        for (int ring = 0; ring < World.CELLS && chosen == null; ring++) {
            for (int y = Math.max(0, cy - ring); y <= Math.min(World.CELLS - 1, cy + ring); y++) {
                for (int x = Math.max(0, cx - ring); x <= Math.min(World.CELLS - 1, cx + ring); x++) {
                    if (Math.max(Math.abs(x - cx), Math.abs(y - cy)) != ring) continue;
                    for (Deposit deposit : world.fieldsInCell(y * World.CELLS + x, site.resource())) {
                        if (deposit.sites() >= site.sites() * sites && (site.type() == null || site.type() == deposit.type())
                                && World.dry(world.terrainAt(deposit.x(), deposit.y())) && !owned.ownsPlot(deposit.x(), deposit.y())
                                && !owned.isPart(deposit) && world.landmassAt(deposit.x(), deposit.y()) == world.landmassAt(owned.siteX(), owned.siteY())) {
                            chosen = deposit;
                            break;
                        }
                    }
                }
            }
        }
        if (chosen == null) throw new IllegalStateException("no legal field for " + site);
        LandParcel holding = land.buyRectForTest(chosen.x(), chosen.y(), chosen.x() + 1, chosen.y() + 1, game.getMonth());
        if (land.getSites(site.resource(), site.type()) < site.sites() * sites
                || land.getRemaining(site.resource(), site.type()) <= 0)
            throw new IllegalStateException("the city did not acquire the required " + site + " field: "
                    + holding.getSites(site.resource()) + " acquired, " + land.getSites(site.resource(), site.type()) + " usable");
    }

    private static Quote staleCityOffer(Game game, BuildingsTemplate template, Quote previous) {
        game.setCashForTest(previous.invoice.total - 1);
        Auction.Cap cap = Auction.Cap.FILL;
        GapFunding.Quote paper = GapFunding.bill(game, previous.invoice.total - game.getCash(), Game.BUILD_NOTE_MONTHS, cap);
        if (!paper.covers()) throw new IllegalStateException("stale-offer paper could not fund the original price");
        game.getBuildingManager().setConstructionMaterials(1);
        Balance before = Balance.read(game, null);
        var goods = markets(game);
        var posts = game.getJobs();
        var sites = sites(game);
        Game.BuildRunResult stale = game.placeBuildRun(previous.run, paper, cap);
        if (stale.replacement() == null || stale.placed() != 0 || stale.issued()
                || moneyMatches(previous.invoice.total, stale.replacement().readyInvoice()))
            throw new IllegalStateException("the stale city offer did not return a differently priced replacement");
        unchanged(game, null, before, goods, posts, sites);
        OUT.println("PASS stale city offer refused before spending, queueing or issuing paper");
        return quote(game, template, null, 1, false, stale.replacement());
    }

    private static OrderReceipt place(Game game, Game.BuildRun run, BusinessInvestment.OpeningOrder opening,
                                      Investor payer, boolean measured, boolean financed) {
        Game.BuildQuote invoice = opening.invoice();
        FleetPlan plan = invoice.plan();
        BuildingsTemplate template = plan.template();
        double land = payer == null ? 0 : plan.landCost();
        double due = invoice.total + land;
        boolean fullCash = measured && template.getName().equals("Vehicle Works") && plan.count() == 3;
        if (payer == null) {
            game.setCashForTest(financed ? due - 1 : due + 10_000);
        } else {
            game.getSectors().byKey(payer.getName()).setCash(fullCash ? due : due + 10_000);
        }
        Balance before = Balance.read(game, payer);
        Map<Good, DrawStart> draws = measured ? markets(game) : Map.of();
        Auction.Cap cap = Auction.Cap.FILL;
        GapFunding.Quote paper = financed ? GapFunding.bill(game, due - before.treasury, Game.BUILD_NOTE_MONTHS, cap) : null;
        if (financed) {
            var posts = game.getJobs();
            var sites = sites(game);
            Game.BuildRunResult declined = game.placeBuildRun(run);
            if (declined.stop() != Game.BuildResult.NEEDS_FUNDING || declined.placed() != 0
                    || declined.issued() || declined.replacement() != null || !paper.covers())
                throw new IllegalStateException("the replacement was not available for explicit funding");
            unchanged(game, payer, before, draws, posts, sites);
        }
        HistoricalRecipeCheck.silent(() -> {
            if (run != null) {
                if (run.rows().get(template) != invoice) throw new IllegalStateException("the city lost its offered invoice");
                Game.BuildRunResult result = financed ? game.placeBuildRun(run, paper, cap) : game.placeBuildRun(run);
                if (result.placed() != 1 || result.replacement() != null || result.issued() != financed)
                    throw new IllegalStateException("the city did not accept its held order: " + result);
            } else {
                if (!game.buildFor(payer, template, plan.count(), opening))
                    throw new IllegalStateException("the firm did not accept its held order: " + template.getName());
            }
        });
        Balance after = Balance.read(game, payer);
        if (after.month != before.month) throw new IllegalStateException("placing the order advanced the quote's month");

        double proceeds = financed ? paper.paper().cashReceived() : 0;
        double debit = before.payer + proceeds - after.payer;
        double fittingReceipts = after.fitting - before.fitting;
        long handedOver = before.yard - after.yard;
        double deliveredTrucks = after.trucks - before.trucks;
        cents("payer debit", due, debit);
        cents("treasury movement", payer == null ? proceeds - due : land, after.treasury - before.treasury);
        cents("land sale book", land, after.landSales - before.landSales);
        cents("fitting receipts", plan.equipmentCost(), fittingReceipts);
        cents("construction contract billed", invoice.total - plan.equipmentCost(), after.unearned - before.unearned);
        cents("government debt issued", financed ? paper.paper().faceValue() : 0, after.publicDebt - before.publicDebt);
        cents("cash purchase issued no business debt", before.firmDebt, after.firmDebt);
        if (financed) OUT.println("PASS accepted replacement funded and placed at its held price");
        if (fullCash) cents("the firm spent all available cash", 0, after.payer);
        units("allocated square feet", invoice.landNeeded, after.allocated - before.allocated);
        if (after.receipt - before.receipt != (payer == null ? 1 : 0)) throw new IllegalStateException("wrong receipt count");
        long yardDue = Math.min(before.yard, Math.round(invoice.materialsNeeded));
        if (handedOver != yardDue) throw new IllegalStateException("yard gave " + handedOver + " of " + yardDue + " units");
        units("truck delivery", plan.deliveredTrucks(), deliveredTrucks);
        if (measured) {
            Map<Good, Markets.Draw> expected = new EnumMap<>(Good.class);
            plan.delivery().goods().forEach((good, purchase) -> expected.put(good, purchase.quote()));
            if (invoice.bitumenNeeded > 0) expected.put(Good.BITUMEN, new Markets.Draw(invoice.bitumenNeeded,
                    invoice.bitumenFromRefiners, invoice.bitumenImported, invoice.bitumenLocalCost, invoice.bitumenImportCost));
            compareDraws(game, draws, expected);
        }
        return new OrderReceipt(payer == null ? "city-door" : "firm-door", due, debit, land, fittingReceipts, handedOver, deliveredTrucks);
    }

    static void deliver(Game game, Game.BuildQuote invoice, Sector owner) {
        place(game, null, game.getBusinessInvestment().order(owner, invoice), game.getSectorInvestor(owner.key()), false, false);
        complete(game, invoice, game.getSectorInvestor(owner.key()), false, false);
    }

    static void deliver(Game game, BusinessInvestment.OpeningOrder opening, Sector owner) {
        place(game, null, opening, game.getSectorInvestor(owner.key()), true, false);
        finish(game, opening.invoice(), owner);
    }

    static void queue(Game game, Game.BuildQuote invoice, Sector owner) {
        Investor payer = owner == null ? null : game.getSectorInvestor(owner.key());
        place(game, null, game.getBusinessInvestment().order(owner, invoice), payer, true, false);
    }

    static void finish(Game game, Game.BuildQuote invoice, Sector owner) {
        Investor payer = owner == null ? null : game.getSectorInvestor(owner.key());
        complete(game, invoice, payer, true, false);
    }

    private static void prepareMaterials(Game game, BuildingsTemplate template, long count) {
        long units = template.constructionMaterials * count;
        game.getBuildingManager().setConstructionMaterials(units / 3);
        for (Sector sector : game.getSectors().all()) {
            if (sector.isMaker(Good.MATERIALS)) sector.setStock(Good.MATERIALS, 0);
        }
        game.getSectors().materials().setStock(Good.MATERIALS, units / 3.0);
    }

    private static int complete(Game game, Game.BuildQuote invoice, Investor payer, boolean measured, boolean changedMarks) {
        var buildings = game.getBuildingManager();
        var builders = game.getSectors().construction();
        var stack = buildings.getStack(invoice.plan().template());
        double construction = invoice.total - invoice.plan().equipmentCost();
        Balance before = Balance.read(game, payer);
        double owed = stack.getMaterialsOwed();
        units("material owed after yard delivery", Math.max(0, invoice.materialsNeeded - invoice.materialsInStock), owed);
        double charged = 0, escalation = 0, recognised = 0, localMaterials = 0, imports = 0, foreignPaid = 0;
        int passes = 0;
        long limit = 20 + invoice.plan().count() * Math.max(1, invoice.plan().template().buildMonths());
        while (stack.getUnderConstruction() > 0 && passes < limit) {
            var draws = measured ? markets(game) : Map.<Good, DrawStart>of();
            double salvage = builders.getSalvageCost();
            if (measured && salvage != 0) throw new IllegalStateException("unexpected salvage on the measured site");
            Work work = work(game, changedMarks && passes == 0 ? 0 : SITE_OUTPUT);
            passes++;
            charged += work.materials;
            escalation += work.escalation;
            recognised += builders.getRecognisedThisMonth();
            localMaterials += work.draw.local();
            imports += work.draw.imported();
            foreignPaid += builders.getForeignBillThisMonth();
            if (measured) compareDraws(game, draws, work.draw.units() > 0 ? Map.of(Good.MATERIALS, work.draw) : Map.of());
        }
        if (stack.getUnderConstruction() != 0 || !stack.getContracts().isEmpty() || !stack.getAbroadContracts().isEmpty())
            throw new IllegalStateException("construction or its payer's contract did not close after " + passes + " passes: "
                    + stack.getUnderConstruction() + " units, " + stack.getContracts().size() + " home and "
                    + stack.getAbroadContracts().size() + " foreign contracts, progress " + stack.getConstructionProgress()
                    + " of " + stack.pointsOnSite() + ", last applied " + stack.getLastApplied()
                    + ", materials " + stack.getMaterialsOwed() + ", foreign offer " + game.foreignCrewsOffer());
        if (measured) {
            Balance after = Balance.read(game, payer);
            units("all remaining site material used", owed, charged);
            cents("contract released by construction", construction, before.unearned - after.unearned);
            cents("construction receipts after material repricing", construction + escalation, recognised);
            cents("escrow payer's later materials", escalation, before.payer - after.payer);
            cents("no repeat equipment payment", before.fitting, after.fitting);
            units("the paid equipment stays in service", before.trucks, after.trucks);
            units("yard charged only at the order", before.yard, after.yard);
            if (changedMarks && (localMaterials <= 0 || imports <= 0 || moneyMatches(escalation, 0)))
                throw new IllegalStateException("repriced materials did not change the bill and use both suppliers");
            if (changedMarks && !(foreignPaid > 0)) throw new IllegalStateException("no foreign site crews were paid");
        }
        return passes;
    }

    private record Work(double materials, Markets.Draw draw, double escalation) {}

    /** The construction phase of SimulationEngine, with controlled domestic site output. */
    static Work work(Game game, int limit) {
        Work[] result = new Work[1];
        HistoricalRecipeCheck.silent(() -> {
            var buildings = game.getBuildingManager();
            var builders = game.getSectors().construction();
            var foreign = game.foreignCrewsOffer();
            double points = buildings.getStacksUnderConstruction().stream()
                    .mapToDouble(site -> Math.max(0, site.pointsOnSite() - site.getConstructionProgress())).sum();
            int domestic = (int) Math.min(limit, Math.max(1, Math.ceil(points)));
            game.getBusinessInvestment().beforeSitesAdvance();
            var opened = buildings.advanceConstruction(domestic + foreign.points(), foreign.points(), foreign.pricePerPoint());
            game.getBusinessInvestment().afterSitesAdvance();
            game.recordCompletions(opened);
            game.fitWhatFinished(opened);
            game.getRecipes().apply(game);
            game.getEquipmentForms().apply(game);
            double materials = buildings.takeMaterialsDue();
            var draw = game.getMarkets().quote(Good.MATERIALS, Math.round(materials), game.getSectors());
            double salvage = builders.getSalvageCost();
            game.drawSiteMaterials(materials);
            double totalHome = domestic + buildings.getOvertimePoints();
            double foreignWork = Math.max(0, Math.min(foreign.points(), buildings.getPointsBuilt() - Math.max(0, totalHome)));
            // ...the controlled month binds none of its crews abroad (GDV2, Game.crewsBoundAbroad()): every point of it is the sites'.
            game.settleForeignCrews(foreign, buildings.getPointsBuilt() - Math.max(0, totalHome), 0);
            cents("foreign crews duly paid", foreignWork * foreign.pricePerPoint(), builders.getForeignBillThisMonth());
            game.settleCrewsOnSites();
            game.recogniseSiteWork(buildings.takeRevenueDue(), buildings.getPointsBuilt(), totalHome + foreign.points());
            var contracts = buildings.takeContractsDue();
            double allowed = contracts.stream().mapToDouble(due -> due.allowance).sum();
            double plantRate = game.getEconomyManager().getTaxPolicy().effectiveSalesRate(game.getSectors().materials());
            double materialBill = (salvage - builders.getSalvageCost() + draw.localCost() * (1 - plantRate) + draw.importCost())
                    / (1 - game.buildersSalesRate());
            game.settleSiteContracts(contracts);
            game.settleConstructionControl(buildings.takeControlEvents());
            game.getServicesManager().updateInfrastructure();
            result[0] = new Work(materials, draw, contracts.isEmpty() ? 0 : materialBill - allowed);
        });
        return result[0];
    }

    private static void checkDraw(Game game, Good good, DrawStart start, Markets.Draw quote) {
        GoodsMarket market = game.getMarkets().get(good);
        double local = 0, imported = 0, localCost = 0, importCost = 0;
        Map<String, Double> deliveries = new LinkedHashMap<>();
        List<Trade> ledger = market.monthsDraws();
        if (quote == null && start.trades != ledger.size()) throw new IllegalStateException("unquoted " + market.good() + " trades");
        for (Trade trade : ledger.subList(start.trades, ledger.size())) {
            if (!Sectors.CONSTRUCTION.equals(trade.buyer()) || trade.good() != market.good() || !(trade.units() > 0))
                throw new IllegalStateException("wrong construction purchase " + trade);
            if (trade.isImport()) {
                imported += trade.units();
                importCost += trade.value();
            } else {
                if (!start.inventory.containsKey(trade.seller())) throw new IllegalStateException("unknown supplier " + trade);
                deliveries.merge(trade.seller(), trade.units(), Double::sum);
                local += trade.units();
                localCost += trade.value();
            }
        }
        start.inventory.forEach((supplier, stock) -> units(good + " warehouse draw at " + supplier,
                deliveries.getOrDefault(supplier, 0.0), stock - game.getSectors().byKey(supplier).getStock(good)));
        units(market.good() + " requested", quote == null ? 0 : quote.units(), market.getDrawn() - start.requested);
        units(market.good() + " locally supplied", quote == null ? 0 : quote.local(), local);
        units(market.good() + " imported", quote == null ? 0 : quote.imported(), imported);
        cents("local " + market.good() + " receipts", quote == null ? 0 : quote.localCost(), localCost);
        cents("imported " + market.good() + " receipts", quote == null ? 0 : quote.importCost(), importCost);
    }

    private static void cents(String line, double expected, double actual) {
        if (!moneyMatches(expected, actual))
            throw new IllegalStateException(line + ": quoted " + expected + ", booked " + actual);
    }

    private static boolean moneyMatches(double expected, double actual) {
        return Math.abs(expected - actual) <= CENT;
    }

    private static void units(String line, double expected, double actual) {
        if (!sameUnits(expected, actual))
            throw new IllegalStateException(line + ": expected " + expected + ", observed " + actual);
    }

    private static double payrollAtFill(long[] actualCrew, double[] wages, double[] fill) {
        double total = 0;
        for (int i = 0; i < actualCrew.length; i++) total += actualCrew[i] * wages[i] * fill[i];
        return total;
    }

    private static void checkIncome(long[] crew, double[] wages, Books before, Books after) {
        for (int i = 0; i < GRADES.length; i++) {
            cents(GRADES[i] + " household wages", crew[i] * wages[i], after.cityWages[i] - before.cityWages[i]);
        }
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
                expected[1] = new long[] {0, 37, 72, 107}[n];
                expected[4] = 3 * n;
                pay = new double[] {0, 438, 872, 1306}[n];
            }
            default -> throw new IllegalArgumentException(fixture.name);
        }
        if (!Arrays.equals(expected, offered) || !moneyMatches(pay, paid)) {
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
        game.getRecipes().apply(game);
        game.getEquipmentForms().apply(game);
        game.getSectors().freight().haulage().strikeDrivers();
        BuildingManager buildings = game.getBuildingManager();
        PopulationManager people = game.getPopulationManager();
        long[] city = game.getJobs();
        people.updateJobs(city);
        if (!Arrays.equals(city, people.getJobs())) throw new IllegalStateException("the labour market lost city posts");
        double[] fill = people.getJobFillRate();
        double[] wages = people.getWagesPerType();
        for (int i = 0; i < city.length; i++) {
            if (city[i] != 0 && fill[i] != 1) throw new IllegalStateException("fixture is short of " + GRADES[i]);
        }
        people.UpdateTotalWagePerType();
        double[] income = people.getStaffedWagePerType();
        EconomyManager economy = game.getEconomyManager();
        economy.updateJobFillRate(fill);
        economy.updateWages(wages, buildings.getJobArrayByName("Commercial Bank"));
        if (owner != null && !bank) {
            return new Books(owner.postsOfferedPerTier(), city, income, owner.getWorkers(), owner.getPayroll(), owner.getPayrollAtFullStaffing());
        }
        if (bank) {
            Bank paying = game.getBank();
            double cash = paying.getCash();
            paying.payRunning(economy.getBankPayroll(), 0);
            double paid = cash - paying.getCash();
            paying.setCash(cash);
            long[] offered = buildings.getJobArrayByName(template.getName());
            return new Books(offered, city, income, hires(offered, fill), paid, economy.getBankPayroll());
        }
        if (template.berthCargo() != null) {
            long[] offered = buildings.getCrewArrayByCargo(template.berthCargo());
            double paid = game.getSectors().freight().portsPayroll();
            return new Books(offered, city, income, hires(offered, fill), paid, paid);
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
        return new Books(offered, city, income, hires(offered, fill), actual, buildings.getCategoryPayroll(type, wages, fill));
    }

    private static double hires(long[] offered, double[] fill) {
        double hires = 0;
        for (int i = 0; i < offered.length; i++) hires += offered[i] * fill[i];
        return hires;
    }

    private static boolean sameUnits(double expected, double actual) {
        return Math.abs(expected - actual) <= UNITS;
    }

    private static long[] minus(long[] after, long[] before) {
        long[] change = new long[after.length];
        for (int i = 0; i < change.length; i++) change[i] = after[i] - before[i];
        return change;
    }
}
