package ham.citybuildersim;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The same kiln at unchanged prices and crew-fill, with only completed physical production different. */
public final class StandingThroughputCheck {
    private static final String PIECE = "long-kiln";
    private static final Good LIME = Good.LIME;
    private static final Good COAL = Good.THERMAL_COAL;
    private static final double NAMEPLATE = 18_000;
    private static final double OLD_COAL = 5_400;
    private static final double NEW_COAL = 3_600;
    private static final double COAL_AT_M45 = .002015240;
    private static int checks;
    private static int failures;
    private static int badPremises;

    private record Town(Game game, BuildingsTemplate kiln, Sector owner) {
        Equipment piece() { return kiln.getEquipment(PIECE); }
        BuildingsStacks stack() { return game.getBuildingManager().getStack(kiln); }
        EquipmentFit.Verdict verdict() { return EquipmentFit.verdict(game, stack(), piece()); }
    }

    private record Observed(double lime, double coal, double fuelBill, double licence, double payroll,
                            long ordinary, long diploma, double rate) { }

    private static void expect(String label, boolean ok, String actual, boolean premise) {
        checks++;
        if (!ok) {
            failures++;
            if (premise) badPremises++;
        }
        System.out.printf("CHECK %s %s%s%n", ok ? "PASS" : premise ? "INVALID" : "FAIL", label, ok ? "" : " " + actual);
    }

    private static void same(String label, double want, double got, boolean premise) {
        expect(label, Math.abs(want - got) < 1e-7 * Math.max(1, Math.abs(want)),
                String.format(Locale.ROOT, "wanted %.10f got %.10f", want, got), premise);
    }

    private static Town city(String label, boolean fitted, boolean fixedCrew, boolean mixed) throws Exception {
        Game g = RecipeCheck.town(label, true);
        HistoricalRecipeCheck.at(g, ResearchCatalog.knownFrom("PE4") + 1);
        HistoricalRecipeCheck.allExcept(g, "PE4");
        BuildingsTemplate kiln = HistoricalLicenceCheck.stand(g, "Lime Kiln", 1);
        if (mixed) HistoricalLicenceCheck.stand(g, "Cement Plant", 1);
        if (fixedCrew) {
            RecipeChange c = kiln.getRecipeChanges().stream().filter(x -> PIECE.equals(x.piece())).findFirst().orElseThrow();
            kiln.setRecipeChanges(List.of(new RecipeChange(c.code(), c.since(), c.piece(), c.after(), c.source(),
                    c.makes(), c.uses(), Map.of(JobType.NO_DIPLOMA, 2.0, JobType.DIPLOMA, -1.0), c.diplomaTransfer(), c.electricity(), c.gen(),
                    c.water(), c.consumables(), c.production(), c.land(), c.steamRail(), c.crackerPetrol(), c.dig())));
        }
        Sector owner = g.getSectors().cementConcrete();
        Town t = new Town(g, kiln, owner);
        t.stack().setUnfitted(PIECE, fitted ? 0 : 1);
        double[] wages = new double[JobType.values().length];
        Arrays.fill(wages, .10);
        wages[JobType.NO_DIPLOMA.ordinal()] = .15;
        g.getEconomyManager().updateWages(wages, new long[wages.length]);
        freezeCoal(g);
        HistoricalRecipeCheck.run(g);
        owner.setCash(100_000);
        return t;
    }

    private static void freezeCoal(Game g) {
        // One annual coal price from the played m45 quote, on both sides of the market; fresh and idle reads use it too.
        price(g, COAL, COAL_AT_M45);
    }

    private static void price(Game g, Good good, double city) {
        double world = city / g.getMarkets().getExchangeRate();
        GoodsMarket market = g.getMarkets().get(good);
        market.setWorldPrices(world, world);
        market.setLocalPrice(city);
    }

    private static void service(Town t, double road) {
        Sector s = t.owner();
        final double[] fill = new double[JobType.values().length];
        Arrays.fill(fill, 1);
        s.updateJobFillRate(fill);
        s.updateWages(t.game().getEconomyManager().getWageRates(), s.postsPerTier());
        s.setEnergyRatio(1);
        s.setWaterRatio(1);
        s.setHealthRatio(1);
        s.setRoadRatio(road);
    }

    private static Observed produce(Town t, double road) {
        service(t, road);
        Game g = t.game();
        double previousLicence = t.owner().pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        freezeCoal(g);
        HistoricalRecipeCheck.silent(() -> g.getMarkets().clearMonth(g.getSectors(), g));
        Sector.Output row = t.owner().output(LIME);
        List<Trade> fuel = g.getMarkets().get(COAL).getTrades().stream().filter(x -> t.owner().key().equals(x.buyer())).toList();
        double fuelUnits = fuel.stream().mapToDouble(Trade::units).sum();
        double fuelBill = fuel.stream().mapToDouble(Trade::value).sum();
        double licence = t.owner().pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - previousLicence;
        long[] posts = t.owner().postsPerTier();
        return new Observed(row.produced + row.exportBound + row.captive, fuelUnits, fuelBill, licence,
                t.owner().getPayroll(), posts[JobType.NO_DIPLOMA.ordinal()], posts[JobType.DIPLOMA.ordinal()], t.owner().getOperatingRate());
    }

    private static Town restored(Town t, String label) {
        var result = RecipeCheck.save10(t.game(), label);
        expect(label + " saves to private slot 10", result.ok, String.valueOf(result.error), true);
        Game g = RecipeCheck.load10(t.game());
        freezeCoal(g);
        Town load = new Town(g, g.getBuildingManager().getTemplate(t.kiln().getId()), g.getSectors().cementConcrete());
        expect(label + " reloads the same standing unfitted kiln", load.stack().getQuantity() == 1
                && load.stack().getUnfitted(PIECE) == 1, "slot contents differ", true);
        return load;
    }

    private static void quote(String label, Town t, double expected) {
        EquipmentFit.Verdict v = t.verdict();
        double invoice = t.game().quoteFitting(t.piece());
        System.out.printf(Locale.ROOT, "QUOTE %s gain=%.9f expected=%.9f actualInvoice=%.9f advisoryCost=%.9f expectedPV=%.9f verdictPV=%.9f%n",
                label, v.gain(), expected, invoice, v.cost(), expected * v.factor(), v.earnsBack());
        expect(label + " uses a real delivered invoice", Double.isFinite(invoice) && invoice > 0, "invoice=" + invoice, true);
        same(label + " verdict uses the payable refit invoice", invoice, v.cost(), false);
        same(label + " standing gain", expected, v.gain(), false);
    }

    private static void compareRuns(String label, boolean fixedCrew) throws Exception {
        Town bare = city(label + "-bare", false, fixedCrew, false);
        Town fitted = city(label + "-fitted", true, fixedCrew, false);
        double absentGain = bare.verdict().gain();
        double openingGain = openingGain(bare);
        if (!fixedCrew) same(label + " new works value the full design fuel saving", 1_800 * COAL_AT_M45, openingGain, true);
        if (!fixedCrew) quote("absent history after save", restored(bare, label + "-absent"), absentGain);
        double full = paired(label + "-full", bare, fitted, 1, fixedCrew, openingGain);
        same(label + " history, while absent, falls back to full production", full, absentGain, false);
        double partial = paired(label + "-partial", bare, fitted, .4, fixedCrew, openingGain);
        double idle = paired(label + "-idle", bare, fitted, 0, fixedCrew, openingGain);
        if (!fixedCrew) {
            same(label + " throughput scales the net fuel saving", full * .4, partial, true);
            same(label + " idle has no net fuel saving", 0, idle, true);
        }
    }

    private static double openingGain(Town t) {
        return RecipeChanges.gainForSet(t.game(), t.kiln(), t.piece(), Set.of(PIECE));
    }

    private static double paired(String label, Town bare, Town fitted, double road, boolean fixedCrew, double openingGain) {
        Observed b = produce(bare, road);
        Observed f = produce(fitted, road);
        double payrollSaved = b.payroll() - f.payroll();
        double royaltyPaid = f.licence() - b.licence();
        double expected = b.fuelBill() - f.fuelBill() + payrollSaved - royaltyPaid;
        System.out.printf(Locale.ROOT,
                "RUN %s bare=%s fitted=%s coalSaved=%.9f fixedPayrollSaved=%.9f royaltyPaid=%.9f expected=%.9f%n",
                label, b, f, b.coal() - f.coal(), payrollSaved, royaltyPaid, expected);
        same(label + " roads yield actual physical production", NAMEPLATE * road, b.lime(), true);
        same(label + " fitted and unfitted make the same lime", b.lime(), f.lime(), true);
        same(label + " unfitted burnt its measured fuel", OLD_COAL * b.lime() / NAMEPLATE, b.coal(), true);
        same(label + " fitted burnt its measured fuel", NEW_COAL * f.lime() / NAMEPLATE, f.coal(), true);
        same(label + " fuel saving uses actual trades at the fixed annual coal mark",
                (b.coal() - f.coal()) * COAL_AT_M45, b.fuelBill() - f.fuelBill(), true);
        double[] wages = bare.game().getEconomyManager().getWageRates();
        expect(label + " pays a nonzero staff wage", f.payroll() > 0, "payroll=" + f.payroll(), true);
        same(label + " payroll keeps the signed differences in both bands", fixedCrew ? 2 : 0, b.ordinary() - f.ordinary(), true);
        same(label + " payroll keeps the extra fitter's post", fixedCrew ? -1 : 0, b.diploma() - f.diploma(), true);
        double fixedSaving = fixedCrew ? 2 * wages[JobType.NO_DIPLOMA.ordinal()] - wages[JobType.DIPLOMA.ordinal()] : 0;
        same(label + " payroll remains independently fixed", fixedSaving, payrollSaved, true);
        same(label + " bills PE4 only on actual production", .25 * (1800 * COAL_AT_M45 + payrollSaved) * road, royaltyPaid, true);
        // Open the road for the next plan. The decision must still see the completed month's actual output.
        service(bare, 1);
        quote(label, bare, expected);
        same(label + " a new order does not inherit the standing works' throughput", openingGain, openingGain(bare), false);
        if (road < 1 && !fixedCrew) {
            Town loaded = restored(bare, label);
            service(loaded, 1);
            quote(label + " after save", loaded, expected);
        }
        return expected;
    }

    private static void noLimeMarket(Town t) {
        price(t.game(), LIME, .000001);
        price(t.game(), Good.CEMENT, .020);
        double filled = t.owner().getStockCapacity(LIME);
        if (filled > 0) t.owner().setStock(LIME, filled);
    }

    private static void mixed() throws Exception {
        Town bare = city("mixed-lime-cement-bare", false, false, true);
        Town fitted = city("mixed-lime-cement-fitted", true, false, true);
        noLimeMarket(bare);
        noLimeMarket(fitted);
        Observed b = produce(bare, 1);
        Observed f = produce(fitted, 1);
        Sector.Output cement = bare.owner().output(Good.CEMENT);
        double cementMade = cement.produced + cement.exportBound + cement.captive;
        System.out.printf(Locale.ROOT, "RUN mixed lime=%.9f cement=%.9f sectorRate=%.9f coal=%.9f/%.9f royalties=%.9f/%.9f%n",
                b.lime(), cementMade, b.rate(), b.coal(), f.coal(), b.licence(), f.licence());
        expect("mixed has a working cement producer and a closed lime market", cementMade > 0 && b.lime() == 0 && f.lime() == 0,
                "cement/lime=" + cementMade + "/" + b.lime(), true);
        same("mixed works use the same total coal when lime never ran", b.coal(), f.coal(), true);
        same("mixed works accrue the same royalties with idle lime", b.licence(), f.licence(), true);
        quote("mixed idle lime with active cement", bare, 0);
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        RecipeCheck.out = System.out; RecipeCheck.quiet = HistoricalRecipeCheck.quiet;
        FittingCheck.out = System.out; FittingCheck.quiet = HistoricalRecipeCheck.quiet;
        EquipmentCheck.out = System.out; EquipmentCheck.quiet = HistoricalRecipeCheck.quiet;
        compareRuns("authored", false);
        compareRuns("fixed-crew", true);
        mixed();
        System.out.printf("TOTAL %d/%d pass, %d invalid premises, %d product failures%n",
                checks - failures, checks, badPremises, failures - badPremises);
        if (badPremises != 0) System.exit(2);
        if (failures != 0) System.exit(1);
    }
}
