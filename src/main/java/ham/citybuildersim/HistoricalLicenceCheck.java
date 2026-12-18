package ham.citybuildersim;

import com.google.gson.Gson;
import ham.citybuildersim.sectors.Refining;
import ham.citybuildersim.sectors.RefineryFlow;
import java.util.Map;
import java.util.function.DoubleConsumer;

/**
 * R2d's independent discoveries meet R2c's captured patent service.
 * WHY (R2d): a net fitting estimate could charge for a patent whose real
 * production bill stayed zero. Staffed works and rail invoices must pay,
 * preserve their captured bills, and close the same month's money audit.
 */
public final class HistoricalLicenceCheck {
    private static int checks, fails;
    static void check(String label, boolean ok, String detail) {
        checks++;
        if (!ok) fails++;
        System.out.println((ok ? "  PASS " : "  FAIL ") + label + (ok ? "" : ": " + detail));
    }
    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-8 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    /** Move the attached construction invoice without moving the works' crew, inputs, or the founding split. */
    static DoubleConsumer builderWageMultiple(Game game) {
        BuildingManager manager = game.getBuildingManager();
        double today = manager.buildersWagePerPoint();
        double founding = today / manager.buildersWageIndex();
        if (!(founding > 0)) throw new IllegalStateException("The fixture must have priced its builders");
        return multiple -> manager.setBuildersWages(new BuildingManager.BuildersWages() {
            public double perPointToday() { return today * multiple; }
            public double perPointAtFounding() { return founding; }
        });
    }

    static EquipmentFit.Verdict rejectAttached(Game game, BuildingsTemplate template, Equipment piece, DoubleConsumer wages) {
        EquipmentFit.Verdict verdict = EquipmentFit.verdictForNew(game, template, piece, 1);
        for (int step = 0; step < 24; step++) {
            if (verdict.kind() == EquipmentFit.Kind.NOT_YET && verdict.gain() > 0
                    && EquipmentCheck.gainNeeded(verdict) >= 2 * verdict.gain()) return verdict;
            wages.accept(Math.scalb(1.0, step + 1));
            verdict = EquipmentFit.verdictForNew(game, template, piece, 1);
        }
        return verdict;
    }
    static Game town(String label, boolean historical) {
        return town(label, historical, false);
    }
    /** A licence-value fixture with an explicitly owned district, so even a town below the free founding carry has a real wires price. */
    static Game pricedTown(String label, boolean historical) {
        return town(label, historical, true);
    }
    private static Game town(String label, boolean historical, boolean priced) {
        Game g = RecipeCheck.town(label, historical);
        SubstationCheck.peakWires(g);
        if (priced) SubstationCheck.wiresFor(g, Substations.SUBSTATION_MW * 1000);
        MaterialsCheck.handWorkers(g);
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(3));
        return g;
    }
    static BuildingsTemplate stand(Game g, String name, int count) {
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(name);
        HistoricalRecipeCheck.silent(() -> {
            g.setCashForTest(Founding.WEALTHY_CASH * 100);
            RecipeCheck.stand(g, t, count, new int[1]);
            SubstationCheck.peakWires(g);
            MaterialsCheck.handWorkers(g);
        });
        HistoricalRecipeCheck.fitted(t, g.getBuildingManager().getStack(t));
        return t;
    }
    static void tools() throws Exception {
        System.out.println("--- independent cutting equipment: gross and net ---");
        Game g = town("R2d-tool-licence", true);
        HistoricalRecipeCheck.allExcept(g, "PE22");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE22"));
        BuildingsTemplate t = stand(g, "Machine Works", 1);
        Equipment piece = t.getEquipment().stream().filter(e -> e.getId().equals("carbide-tools")).findFirst().orElseThrow();
        double raw = RecipeChanges.gainOf(g, t, piece);
        double gross = EquipmentFit.grossGainOf(g, t, piece);
        double net = EquipmentFit.verdictForNew(g, t, piece, 1).gain();
        check("fixture: a standing machine works has a positive independent carbide gain in its patent term",
                g.getBuildingManager().getStack(t).getQuantity() == 1 && raw > 0
                && LicenceFees.payable("PE22", g.getMonth(), g.getResearch()), "raw " + raw);
        check("the equipment's gross gain is its own undo, beside its process", near(gross, raw), gross + " vs " + raw);
        check("the fitting verdict loses exactly the imported patent share", near(net, raw * (1 - LicenceFees.SHARE)), net + " vs " + raw);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.MACHINERY, 10_000);
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(2));
        var firm = g.getSectors().manufacturing();
        double paid = firm.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        check("the fitted independent carbide piece pays on real machine-works production",
                firm.output(Good.MACHINERY).produced > 0 && paid > 0, "paid " + paid);
        HistoricalRecipeCheck.allExcept(g, "");
        check("a local carbide find keeps the whole gain", near(EquipmentFit.verdictForNew(g, t, piece, 1).gain(), RecipeChanges.gainOf(g, t, piece)), "");
        HistoricalRecipeCheck.allExcept(g, "PE22");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE22") + LicenceFees.TERM_MONTHS);
        check("expiry restores the whole equipment gain", near(EquipmentFit.verdictForNew(g, t, piece, 1).gain(), RecipeChanges.gainOf(g, t, piece)), "");
    }

    static void casterOpenings() throws Exception {
        System.out.println("--- the continuous caster's licence and financing at opening ---");
        Game g = town("sch1-caster-licence", true);
        HistoricalRecipeCheck.allExcept(g, "E9");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("E9"));
        BuildingsTemplate furnace = stand(g, "Electric Arc Furnace", 1);
        BuildingsStacks fleet = g.getBuildingManager().getStack(furnace);
        Equipment caster = furnace.getEquipment("continuous-caster");
        Sector mills = g.getSectors().heavyIndustry();
        EconomyManager economy = g.getEconomyManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        double[] wages = economy.getWageRates();
        wages[JobType.NO_DIPLOMA.ordinal()] = 1;
        wages[JobType.DIPLOMA.ordinal()] = 3;
        economy.updateWages(wages, new long[wages.length]);
        mills.setEnergyRatio(1);
        mills.setWaterRatio(1);
        mills.setRoadRatio(1);
        mills.setHealthRatio(1);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.MACHINERY, .001);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.STEEL, .5);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.FUEL_OIL, .002);
        Recipes.Prices prices = Recipes.pricesOf(g, furnace);

        double isolated = casterValue(g, fleet, prices, 0) - casterValue(g, fleet, prices, 1);
        fleet.addQuantity(1);
        double without = casterValue(g, fleet, prices, 2);
        long hands = fleet.getTotalJobs(JobType.NO_DIPLOMA), diplomas = fleet.getTotalJobs(JobType.DIPLOMA);
        double gain = casterValue(g, fleet, prices, 1) - without;
        check("two native furnace states hire 75 ordinary and 3 diploma posts without the caster and 58 and 14 with it",
                hands == 75 && diplomas == 3 && fleet.getTotalJobs(JobType.NO_DIPLOMA) == 58
                        && fleet.getTotalJobs(JobType.DIPLOMA) == 14, "");
        check("the installed cohort values its existing caster against the same fleet without it",
                near(RecipeChanges.gainForStanding(g, furnace, caster), gain), "");
        check("the actual furnace mix values two more ordinary wages and one more diploma wage than the shell by itself",
                gain > 0 && near(gain - isolated, 2 * wages[JobType.NO_DIPLOMA.ordinal()] - wages[JobType.DIPLOMA.ordinal()]),
                gain + " vs " + isolated);
        fleet.addQuantity(1);
        double noCasters = casterValue(g, fleet, prices, 3);
        double bothGain = casterValue(g, fleet, prices, 1) - noCasters;
        fleet.removeQuantity(2);
        casterValue(g, fleet, prices, 1);

        double rate = Math.max(0, Math.min(1, mills.getOperatingRate()));
        double levy = LicenceFees.onGain("E9", g.getMonth(), g.getResearch(), gain);
        double twoLevies = LicenceFees.onGain("E9", g.getMonth(), g.getResearch(), bothGain) * rate;
        EquipmentFit.Verdict verdict = EquipmentFit.verdictForNew(g, furnace, caster, 1);
        NewUnit opening = plans.newUnit(furnace, 1);
        check("a new furnace chooses the caster during its payable patent term at a positive run rate",
                rate > 0 && levy > 0 && verdict.kind() == EquipmentFit.Kind.PAYS
                        && opening.fitted().contains(caster.getId()), "rate " + rate + ", " + verdict);
        check("the fitting verdict nets the patent from the paired openings",
                near(verdict.gain(), gain - levy), verdict.gain() + " vs " + (gain - levy));
        double quotedFee = LicenceFees.forNew(g, opening);
        check("the quoted E9 royalty values the exact one-furnace opening",
                near(quotedFee, levy * rate), quotedFee + " vs " + levy * rate);
        double oneImported = plans.order(mills, opening, 1).profit();
        var pair = plans.order(mills, opening, 2);
        double twoImported = pair.profit();
        double quotedPairFee = 2 * LicenceFees.forNew(g, pair.unit());
        double selectedPairFee = 2 * LicenceFees.forNew(g, plans.newUnit(furnace, 2));
        check("an existing two-furnace quote shares its E9 royalty between the two furnaces",
                pair.fit().comesWith(caster.getId()) && !near(twoLevies, 2 * quotedFee)
                        && near(quotedPairFee, twoLevies) && near(selectedPairFee, twoLevies),
                quotedPairFee + " / " + selectedPairFee + " vs " + twoLevies + ", twice one furnace is " + 2 * quotedFee);
        HistoricalRecipeCheck.allExcept(g, "");
        double oneLocal = plans.order(mills, opening, 1).profit();
        double twoLocal = plans.order(mills, opening, 2).profit();
        HistoricalRecipeCheck.allExcept(g, "E9");
        check("the financed earnings charge the E9 levy at the requested quantity",
                !near(twoLevies, 2 * levy * rate) && near(twoLocal - twoImported, twoLevies),
                (twoLocal - twoImported) + " vs " + twoLevies + ", twice one is " + 2 * levy * rate);

        // A saved fitout on site gives an identical comparison before its builders finish.
        fleet.removeQuantity(1);
        fleet.startConstruction(1, Fitout.without(furnace, java.util.Set.of(caster.getId())));
        HistoricalRecipeCheck.run(g);
        double pendingFee = LicenceFees.forNew(g, furnace);
        check("the projected E9 royalty includes the older casterless lot at the site",
                fleet.getQuantity() == 0 && fleet.getUnderConstruction() == 1 && near(pendingFee, levy * rate),
                pendingFee + " vs " + levy * rate);

        HistoricalRecipeCheck.silent(() -> g.fitWhatFinished(g.getBuildingManager().advanceConstruction(1_000_000)));
        casterValue(g, fleet, prices, 1);
        plans.setOrderWaitOutput(null);
        double cost = plans.getCostOf(furnace, 1);
        economy.setSectorCash(mills.key(), 10 * cost);
        g.getLandManager().setOwnedSqFt(50_000_000);
        MaterialsCheck.handWorkers(g);
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        plans.setExpectedInflation(0);
        double isolatedFee = LicenceFees.onGain("E9", g.getMonth(), g.getResearch(), isolated) * rate;
        double actualNet = oneLocal - levy * rate;
        double isolatedNet = oneLocal - isolatedFee;
        double targetRate = (actualNet + isolatedNet) / 2 * 12 / (cost * BusinessInvestment.PROFIT_OVER_INTEREST);
        credit.setPrimeRate(targetRate);
        credit.setPrimeRate(targetRate - (credit.projectRate(mills.key(), 0) - targetRate));
        double hurdle = plans.interestHurdle(cost, credit.projectRate(mills.key(), 0));
        check("the lender's actual bar falls between the paired and isolated E9 forecasts",
                near(oneImported, actualNet) && isolatedNet < hurdle && hurdle < actualNet,
                isolatedNet + " < " + hurdle + " < " + actualNet);
        OrderDoorCheck.consider(g, new BusinessInvestment.Decision(mills.key(), furnace, 1, "caster licence", true));
        check("the actual debt test accepts the furnace at the lower paired royalty",
                fleet.getUnderConstruction() == 1, "now on site " + fleet.getUnderConstruction());

        HistoricalRecipeCheck.silent(() -> g.fitWhatFinished(g.getBuildingManager().advanceConstruction(1_000_000)));
        fleet.removeQuantity(fleet.getQuantity());
        fleet.startConstruction(1);
        HistoricalRecipeCheck.run(g);
        DoubleConsumer builderWages = builderWageMultiple(g);
        EquipmentFit.Verdict loose = rejectAttached(g, furnace, caster, builderWages);
        check("both proposed alternatives use the unfitted crew that the older loose site would open with",
                fleet.getLooseOnSite() == 1 && loose.kind() == EquipmentFit.Kind.NOT_YET && near(loose.gain(), gain - levy),
                loose.toString());
        HistoricalRecipeCheck.silent(() -> g.fitWhatFinished(g.getBuildingManager().advanceConstruction(1_000_000)));
        check("the loose furnace eventually opens without its caster at that price",
                fleet.getQuantity() == 1 && fleet.getUnfitted(caster.getId()) == 1, "");

        builderWages.accept(1);
        casterValue(g, fleet, prices, 0);
        double firstBill = captureCasterBill(g, fleet, mills, rate);
        NewUnit second = plans.newUnit(furnace, 1);
        double secondFee = LicenceFees.forNew(g, second);
        double imported = plans.order(mills, second, 1).profit();
        HistoricalRecipeCheck.allExcept(g, "");
        double local = plans.order(mills, second, 1).profit();
        HistoricalRecipeCheck.allExcept(g, "E9");
        fleet.addQuantity(1);
        casterValue(g, fleet, prices, 0);
        double bothBills = captureCasterBill(g, fleet, mills, rate);
        double addedBill = bothBills - firstBill;
        check("fixture: both fitted fleets actually accrue positive E9 bills at the same run rate",
                second.fitted().contains(caster.getId()) && firstBill > 0 && addedBill > 0,
                firstBill + " to " + bothBills + " at " + rate + ", fitted " + second.fitted());
        check("a second fitted furnace quotes the difference between the two accrued E9 bills",
                near(secondFee, addedBill), secondFee + " vs " + addedBill);
        check("the second fitted furnace's financed earnings deduct the accrued E9 difference",
                near(local - imported, addedBill), (local - imported) + " vs " + addedBill);

        fleet.removeQuantity(1);
        HistoricalRecipeCheck.allExcept(g, "PE1");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE1"));
        HistoricalRecipeCheck.priceForBothReaders(g, Good.STEEL, 500);
        wages[JobType.NO_DIPLOMA.ordinal()] = 10;
        wages[JobType.DIPLOMA.ordinal()] = 20;
        economy.updateWages(wages, new long[wages.length]);
        casterValue(g, fleet, prices, 1);
        EquipmentFit.Verdict earlyCaster = rejectAttached(g, furnace, caster, builderWages);
        NewUnit early = plans.newUnit(furnace, 1);
        long[] crew = StackCrew.opening(g, early, 1);
        double forecastPayroll = FleetEconomics.payroll(crew, economy.getWageRates(), null);
        double standingPayroll = plans.standingWageBill(furnace);
        double card = LicenceFees.rentOnNew(g, furnace).perMonth();
        double forecast = plans.order(mills, early, 1).profit();
        HistoricalRecipeCheck.allExcept(g, "");
        double beforeRent = plans.order(mills, early, 1).profit();
        HistoricalRecipeCheck.allExcept(g, "PE1");
        double expected = LicenceFees.onGain("PE1", g.getMonth(), g.getResearch(), beforeRent);
        double rentOnStandingCrew = LicenceFees.onGain("PE1", g.getMonth(), g.getResearch(),
                beforeRent + forecastPayroll - standingPayroll);
        check("fixture: the second early furnace is casterless and its added crew changes the PE1 rent",
                earlyCaster.kind() == EquipmentFit.Kind.NOT_YET && !early.fitted().contains(caster.getId())
                        && expected > 0 && !near(expected, rentOnStandingCrew),
                earlyCaster + ", " + java.util.Arrays.toString(crew) + ", fee " + expected + " vs " + rentOnStandingCrew);
        check("the PE1 card and financed forecast strike the same rent on the actual opening crew",
                near(card, expected) && near(beforeRent - forecast, expected), card + "/" + (beforeRent - forecast) + " vs " + expected);
    }

    private static double captureCasterBill(Game g, BuildingsStacks fleet, Sector mills, double rate) {
        Sector.Output steel = mills.output(Good.STEEL);
        steel.capacity = fleet.getQuantity() * fleet.getBuilding().makes(Good.STEEL);
        steel.produced = steel.capacity * rate;
        steel.exportBound = steel.captive = 0;
        double before = LicenceFees.accrued(g);
        LicenceFees.Production production = new LicenceFees.Production(g);
        production.made(mills, false);
        production.finish();
        return LicenceFees.accrued(g) - before;
    }

    private static double casterValue(Game g, BuildingsStacks fleet, Recipes.Prices prices, long without) {
        fleet.setUnfitted("continuous-caster", without);
        HistoricalRecipeCheck.run(g);
        return fleet.getQuantity() * PostwarRecipeCheck.actualValue(fleet.getBuilding(), prices);
    }
    static void copper() throws Exception {
        System.out.println("--- independent flotation recipe: real production and settlement ---");
        Game g = town("R2d-flotation-licence", true);
        HistoricalRecipeCheck.allExcept(g, "PE7");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE7"));
        BuildingsTemplate t = stand(g, "Copper Mine & Mill", 1);
        LandManager land = g.getLandManager();
        land.restoreSites(Resource.COPPER, land.getSites(Resource.COPPER) + 100,
                land.getOwnedAmount(Resource.COPPER) + 100 * Resource.COPPER.amountPerSite());
        HistoricalRecipeCheck.priceForBothReaders(g, Good.COPPER_CONC, 10_000);
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(2));
        var firm = g.getSectors().copperMining();
        double paid = firm.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        check("fixture: a standing flotation mill really produces concentrate during PE7's patent",
                firm.output(Good.COPPER_CONC).produced > 0 && t.makes(Good.COPPER_CONC) == t.defaultRecipe().makes().get(Good.COPPER_CONC)
                && LicenceFees.payable("PE7", g.getMonth(), g.getResearch()), "made " + firm.output(Good.COPPER_CONC).produced);
        check("the independent flotation recipe pays a positive captured service", paid > 0, "paid " + paid);
        check("that payment is in the same month's named audit and current account, which close",
                paid > 0 && LicenceFeesCheck.near(paid, audit.figure("- " + firm.key() + " IP charges"))
                && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved())
                && LicenceFeesCheck.near(g.getForeignAccounts().currentAccount(), audit.currentAccount()), "residual " + audit.residual);
        check("history records the same positive paid flow",
                paid > 0 && LicenceFeesCheck.near(g.getHistorySave().recentTotal("ipCharges", 1), Math.round(paid * 100) / 100.0), "");
        check("the same independent recipe contributes a positive new-building licence estimate",
                LicenceFees.forNew(g, t) > 0, "new fee " + LicenceFees.forNew(g, t));
        System.out.printf("   made %.9f, paid %.9f, pending %.9f, residual %.12f%n",
                firm.output(Good.COPPER_CONC).produced, paid, LicenceFees.accrued(g), audit.residual);
        HistoricalRecipeCheck.allExcept(g, "");
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(2));
        check("a local flotation find stops new accrual and pays no fee after the old bill settles",
                LicenceFees.accrued(g) == 0 && LicenceFees.paid(g) == 0, "");
        HistoricalRecipeCheck.allExcept(g, "PE7");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE7") + LicenceFees.TERM_MONTHS);
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(2));
        check("the same real flotation production is exempt after its patent expires",
                firm.output(Good.COPPER_CONC).produced > 0 && LicenceFees.accrued(g) == 0 && LicenceFees.paid(g) == 0, "");
    }
    static void cracker(boolean catalytic, boolean reject) throws Exception {
        Game g = town(reject ? "R2d-unused-catalytic" : catalytic ? "R2d-catalytic-licence" : "R2d-thermal-licence", true);
        String target = catalytic ? "PE24" : "PE11";
        HistoricalRecipeCheck.allExcept(g, target);
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom(target));
        BuildingsTemplate t = stand(g, "Small Cracking Unit", catalytic ? 6 : 2);
        stand(g, "Oil Refinery", 1);
        if (!catalytic) {
            Map<String, Integer> found = new java.util.HashMap<>();
            for (ResearchCatalog.Entry e : ResearchCatalog.get().entries())
                if (!e.code().equals("PE11") && !e.code().equals("PE24")) found.put(e.code(), 1);
            g.getResearch().restore(null, null, null, found);
        }
        HistoricalRecipeCheck.priceForBothReaders(g, Good.PETROL, reject ? 1 : 100);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.FUEL_OIL, reject ? 10 : .001);
        if (reject) HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, 100);
        HistoricalRecipeCheck.run(g);
        Refining ref = g.getSectors().refining();
        ref.setRunShareForTest(1);
        // Keep enough real input inventory for this isolated production pass.
        ref.setPantry(Good.CRUDE, 1e12);
        MaterialsCheck.handWorkers(g);
        var flow = ref.flow();
        double capacity = ref.unitFeed(false)[RefineryFlow.Kind.CRACKER.ordinal()];
        double used = flow.run(RefineryFlow.Kind.CRACKER);
        double spread = flow.process().spread(RefineryFlow.Kind.CRACKER, ref.cityValues());
        double oldSpread = RefineryFlow.spread(RefineryFlow.Kind.CRACKER, ref.cityValues());
        double rate = ref.getOperatingRate();
        var plans = g.getBusinessInvestment();
        double gross = used / capacity * t.feedPerMonth() * spread * rate
                - plans.standingRunningCostOf(t) - plans.standingCostOf(ref, t);
        double expected = reject ? 0 : catalytic
                ? LicenceFees.SHARE * .31 * used * (ref.cityValues()[Good.PETROL.ordinal()] - ref.cityValues()[Good.FUEL_OIL.ordinal()]) * rate
                : LicenceFees.SHARE * Math.max(0, gross) * g.getBuildingManager().getStack(t).getQuantity();
        LicenceFees.Production capture = new LicenceFees.Production(g);
        for (Good good : Good.values()) if (good.stockable() && ref.outputRow(good) != null)
            ref.produceStock(good, g.getMarkets().get(good));
        capture.made(ref, true);
        capture.finish();
        double bill = ref.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        check("fixture: " + target + " has positive real cracker feed below installed nameplate",
                used > 0 && used < capacity && rate > 0 && LicenceFees.payable(target, g.getMonth(), g.getResearch())
                && ref.output(Good.PETROL).produced > 0, "used " + used + " cap " + capacity + " rate " + rate);
        if (reject) check("fixture: known catalytic cracking is rejected while thermal cracking still produces",
                Math.abs(t.crackerPetrol() - .24) < 1e-12 && t.runningRecipeIds()[0].contains("~PE24")
                && ref.output(Good.DIESEL).produced > 0, "diesel " + ref.output(Good.DIESEL).produced);
        check(reject ? "the imported but unused catalytic entry accrues no fee"
                : catalytic ? "PE24's fee uses only the catalytic gain on the feed actually dispatched"
                : "PE11's building fee values its actual thermal process on dispatched feed",
                (reject || expected > 0) && near(bill, expected), bill + " vs " + expected + " spread " + spread + " modern " + oldSpread);
        System.out.printf("   %s used %.9f of %.9f, rate %.9f, bill %.9f expected %.9f%n", target, used, capacity, rate, bill, expected);

    }
    static void publicPieces() throws Exception {
        System.out.println("--- public patent estimates net the city's own licence and carry no firm royalty (R2c-P) ---");
        for (String code : new String[] { "PE5", "PE6", "PE16" }) {
            Game g = code.equals("PE6") || code.equals("PE16")
                    ? pricedTown("R2d-public-" + code, true) : town("R2d-public-" + code, true);
            HistoricalRecipeCheck.allExcept(g, code);
            ResearchCheck.atMonth(g, ResearchCatalog.knownFrom(code));
            BuildingsTemplate t = stand(g, code.equals("PE5") ? "Water Treatment Plant" : "Coal Power Plant", 1);
            Equipment piece = t.getEquipment().stream().filter(e -> e.getSince().equals(code)).findFirst().orElseThrow();
            double gross = RecipeChanges.gainOf(g, t, piece);
            check("fixture: " + code + " is a municipal upgrade with positive gain during its patent term",
                    !t.isOwnedBySector() && gross > 0 && LicenceFees.payable(code, g.getMonth(), g.getResearch()), "gross " + gross);
            // REV-R2c-P-1: the verdict nets exactly the bill the capture would strike on the new building's piece, in the state this town is in.
            java.util.Set<String> chosen = EquipmentFit.fittedForNew(g, t, 1);
            java.util.Set<String> with = new java.util.HashSet<>(chosen), without = new java.util.HashSet<>(chosen);
            with.add(piece.getId());
            without.remove(piece.getId());
            String[] ids = RecipeChanges.newChoices(g, t, Recipes.pricesOf(g));
            double raw = BuildAdvice.rawRunningCostAt(g, t, 0);
            double fee = LicenceFees.billOf(g, t, LicenceFees.Fitting.added(RecipeChanges.counts(t, with), 1, ids), raw, g.getMonth(), false)
                    - LicenceFees.billOf(g, t, LicenceFees.Fitting.added(RecipeChanges.counts(t, without), 1, ids), raw, g.getMonth(), false);
            UtilitiesHandler grid = g.getServicesManager().getUtilitiesHandler();
            boolean surplus = t.getCategory() == BuildingType.ELECTRICITY ? grid.getConsumption() <= grid.getProduction() : grid.getWaterConsumption() <= grid.getWaterProduction();
            System.out.printf("   %s: the town is %s, the new building's fee with and without the piece %.9f, gross %.9f%n", code, surplus ? "in surplus" : "short", fee, gross);
            check("the public fitting estimate nets exactly the bill the capture would strike on the new building's piece for " + code,
                    near(EquipmentFit.verdictForNew(g, t, piece, 1).gain(), gross - fee),
                    "net " + EquipmentFit.verdictForNew(g, t, piece, 1).gain() + " gross " + gross + " fee " + fee);
            HistoricalRecipeCheck.silent(() -> g.simulateMonths(2));
            check("the public " + code + " upgrade creates no firm bill or new-building royalty",
                    LicenceFees.forNew(g, t) == 0 && LicenceFees.paid(g) == 0 && LicenceFees.accrued(g) == 0, "");
        }
    }

    static void demolishedRail() throws Exception {
        System.out.println("--- demolition preserves the invoice's cached engine share (REV-R2d-4) ---");
        // A private buy-out needs real builders to time its replacement.
        Game g = FittingCheck.builtVillage("R2d-demolished-rail", Founding.defaults().withUnfitted(true));
        HistoricalRecipeCheck.allExcept(g, "PE21");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE21"));
        BuildingsTemplate depot = stand(g, "Rail Depot", 2);
        var rail = g.getSectors().freight();
        HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
        HistoricalRecipeCheck.run(g);
        rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
        Equipment piece = depot.getEquipment("diesel-locomotive");
        double gross = RecipeChanges.gainOf(g, depot, piece);
        check("the private PE21 fitting still nets exactly the patent share of its own positive estimate",
                depot.isOwnedBySector() && gross > 0 && LicenceFees.payable("PE21", g.getMonth(), g.getResearch())
                && near(EquipmentFit.verdictForNew(g, depot, piece, 1).gain(), gross * (1 - LicenceFees.SHARE)), "");

        BuildingsStacks stack = g.getBuildingManager().getStack(depot);
        stack.setUnfitted("diesel-locomotive", 1);
        HistoricalRecipeCheck.run(g);
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(1)); // This mix serves the goods later invoiced.
        boolean[] ordered = { false };
        HistoricalRecipeCheck.silent(() -> ordered[0] = g.buyOutAndDemolish(depot, 1));
        // Game's real order: apply recipes, close demolitions, then invoice
        // Freight before another recipe apply. Invoke that same close here.
        var close = Game.class.getDeclaredMethod("closeDemolished");
        close.setAccessible(true);
        close.invoke(g);
        check("fixture: a real ordered demolition closes the unfitted one of two depots while the invoice retains its half-steam cache",
                ordered[0] && stack.getQuantity() == 1 && stack.getUnfitted("diesel-locomotive") == 0
                && Math.abs(depot.steamRailShare() - .5) < 1e-12, g.getLastHandRefusal());
        Recipes.Prices prices = Recipes.pricesOf(g);
        double saving = RecipeChanges.RAIL_COAL_TONNES_PER_DIESEL_LITRE * prices.good().applyAsDouble(Good.THERMAL_COAL)
                - prices.good().applyAsDouble(Good.DIESEL);
        double before = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        HistoricalRecipeCheck.silent(() -> rail.haul(g.getSectors()));
        double equivalent = rail.getHauledTonnes() * ham.citybuildersim.sectors.Freight.FUEL_LITRES_PER_TONNE
                + (rail.getHomeRailed() + rail.getQuayRailed()) * ham.citybuildersim.sectors.Freight.CITY_LITRES_A_TONNE;
        double expected = LicenceFees.SHARE * rail.getFuelLitres() * saving;
        double bill = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - before;
        check("the demolition fixture's real haul draws exactly half diesel at its cached share",
                equivalent > 0 && rail.getHauledTonnes() > 0 && near(rail.getFuelLitres(), .5 * equivalent), "");
        check("its royalty uses that same drawn diesel share, rather than the new all-fitted count",
                expected > 0 && near(bill, expected), bill + " vs " + expected);
        new LicenceFees.Production(g).finish();
        check("later goods capture retains the demolition invoice's exact standing bill",
                expected > 0 && near(railMemo(g), expected), railMemo(g) + " vs " + expected);
    }

    static void lastRailClosed() throws Exception {
        System.out.println("--- the last depot closes before its final real invoice ---");
        Game g = FittingCheck.builtVillage("R2d-last-rail-closed", Founding.defaults().withUnfitted(true));
        HistoricalRecipeCheck.allExcept(g, "PE21");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE21"));
        BuildingsTemplate depot = stand(g, "Rail Depot", 1);
        var rail = g.getSectors().freight();
        HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
        HistoricalRecipeCheck.run(g);
        rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
        check("the fitted service period saves a valid zero steam snapshot",
                rail.toState().extras.containsKey("railSteamForInvoice")
                && rail.toState().extras.get("railSteamForInvoice") == 0
                && rail.toState().extras.getOrDefault("railPatentForInvoice", 0.0) == 1, "");
        boolean[] ordered = { false };
        HistoricalRecipeCheck.silent(() -> ordered[0] = g.buyOutAndDemolish(depot, 1));
        var close = Game.class.getDeclaredMethod("closeDemolished");
        close.setAccessible(true);
        close.invoke(g);
        Recipes.Prices prices = Recipes.pricesOf(g);
        double saving = RecipeChanges.RAIL_COAL_TONNES_PER_DIESEL_LITRE * prices.good().applyAsDouble(Good.THERMAL_COAL)
                - prices.good().applyAsDouble(Good.DIESEL);
        double before = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
        HistoricalRecipeCheck.silent(() -> rail.haul(g.getSectors()));
        double expected = LicenceFees.SHARE * rail.getFuelLitres() * saving;
        double bill = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - before;
        check("fixture: the last real depot closes, but Freight still invoices its positive prior-month haul",
                ordered[0] && g.getBuildingManager().getQuantity(depot.getId()) == 0
                && rail.getHauledTonnes() > 0 && rail.getFuelLitres() > 0 && expected > 0, g.getLastHandRefusal());
        check("that final real service still owes its exact positive patent bill",
                expected > 0 && near(bill, expected), bill + " vs " + expected);
        new LicenceFees.Production(g).finish();
        check("goods capture preserves that pending final bill without assigning cost to an absent depot",
                expected > 0 && railMemo(g) == 0
                && near(rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - before, expected), "");
    }

    static void lastUnfittedRailClosed() throws Exception {
        System.out.println("--- the final unfitted depot's service stays steam across closure and load (REV-R2d-5) ---");
        for (boolean reload : new boolean[] { false, true }) {
            Game g = FittingCheck.builtVillage("R2d-last-unfitted-" + reload, Founding.defaults().withUnfitted(true));
            HistoricalRecipeCheck.allExcept(g, "PE21");
            ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE21"));
            BuildingsTemplate depot = stand(g, "Rail Depot", 1);
            BuildingsStacks stack = g.getBuildingManager().getStack(depot);
            stack.setUnfitted("diesel-locomotive", 1);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
            HistoricalRecipeCheck.run(g);
            var rail = g.getSectors().freight();
            rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
            HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
            SectorState saved = rail.toState();
            check("fixture: the unfitted depot really serves a period with a captured all-steam mix, load " + reload,
                    stack.getQuantity() == 1 && stack.getUnfitted("diesel-locomotive") == 1
                    && LicenceFees.payable("PE21", g.getMonth(), g.getResearch())
                    && RecipeChanges.gainOf(g, depot, depot.getEquipment("diesel-locomotive")) > 0
                    && saved.extras.getOrDefault("railSteamForInvoice", Double.NaN) == 1
                    && saved.extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1,
                    "saved mix " + saved.extras.get("railSteamForInvoice"));
            if (reload) {
                Gson gson = new Gson();
                SectorState loaded = gson.fromJson(gson.toJson(saved), SectorState.class);
                SectorState legacy = gson.fromJson(gson.toJson(saved), SectorState.class);
                legacy.extras.remove("railSteamForInvoice");
                legacy.extras.remove("railPatentForInvoice");
                rail.restore(legacy);
                boolean modernLegacy = rail.toState().extras.getOrDefault("railSteamForInvoice", Double.NaN) == 0
                        && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 0;
                rail.restore(loaded);
                check("legacy absence keeps the old modern rail meaning, while JSON restores the captured steam period",
                        modernLegacy && rail.toState().extras.getOrDefault("railSteamForInvoice", Double.NaN) == 1
                        && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1, "");
            }
            boolean[] ordered = { false };
            HistoricalRecipeCheck.silent(() -> ordered[0] = g.buyOutAndDemolish(depot, 1));
            if (reload) HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
            else FittingCheck.step(g, 1);
            double paid = rail.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            check("fixture: normal month closure removes the unfitted final depot before its positive haul invoice, load " + reload,
                    ordered[0] && g.getBuildingManager().getQuantity(depot.getId()) == 0
                    && rail.getHauledTonnes() > 0 && rail.getFuelBill() > 0, g.getLastHandRefusal());
            check("the unfitted final depot's real invoice burns coal and no diesel, load " + reload,
                    rail.getFuelBill() > 0 && rail.getFuelLitres() == 0, "diesel " + rail.getFuelLitres());
            check("equipment never fitted creates no PE21 royalty after final demolition, load " + reload,
                    paid == 0 && LicenceFees.paid(g) == 0, "paid " + paid);
            check("that actual steam-service month closes its audit and current account, load " + reload,
                    Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved())
                    && LicenceFeesCheck.near(g.getForeignAccounts().currentAccount(), audit.currentAccount()), "residual " + audit.residual);
        }
    }

    static void railEligibility() throws Exception {
        System.out.println("--- PE21 liability belongs to its production month, not its later invoice ---");
        for (boolean lateFind : new boolean[] { false, true }) {
            Game g = FittingCheck.builtVillage("R2d-rail-eligibility-" + lateFind, Founding.defaults().withUnfitted(true));
            HistoricalRecipeCheck.allExcept(g, "PE21");
            int end = ResearchCatalog.knownFrom("PE21") + LicenceFees.TERM_MONTHS;
            ResearchCheck.atMonth(g, lateFind ? ResearchCatalog.knownFrom("PE21") : end - 2);
            BuildingsTemplate depot = stand(g, "Rail Depot", 1);
            var rail = g.getSectors().freight();
            HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
            HistoricalRecipeCheck.run(g);
            rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
            Game production = g;
            HistoricalRecipeCheck.silent(() -> production.simulateMonths(1));
            if (lateFind) {
                Map<String, Integer> found = new java.util.HashMap<>();
                for (ResearchCatalog.Entry entry : ResearchCatalog.get().entries())
                    found.put(entry.code(), entry.code().equals("PE21") ? g.getMonth() : 1);
                g.getResearch().restore(null, null, null, found); // The local find is AFTER this period's production.
                check("fixture: a local find after production leaves the imported period's frozen eligibility",
                        !LicenceFees.payable("PE21", g.getMonth(), g.getResearch())
                        && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1, "");
                g = loadSteamInvoice(g); // Exercise the full saved eligibility path too.
                rail = g.getSectors().freight();
                check("actual disk load keeps earned eligibility despite the now-local patent",
                        !LicenceFees.payable("PE21", g.getMonth(), g.getResearch()) && savedSteam(g) == 0
                        && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1, "");
            } else {
                check("fixture: the last patent month really produces a fitted diesel period with eligibility",
                        g.getMonth() == end - 1 && savedSteam(g) == 0
                        && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1, "");
            }
            Game invoice = g;
            HistoricalRecipeCheck.silent(() -> invoice.simulateMonths(1));
            double paid = rail.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
            double audited = g.getLastMoneyAudit().figure("- " + rail.key() + " IP charges");
            if (!lateFind) check("the last period's real haul is invoiced after patent expiry",
                    g.getMonth() == end && !LicenceFees.payable("PE21", g.getMonth(), g.getResearch())
                    && rail.getHauledTonnes() > 0 && rail.getFuelLitres() > 0, "");
            check("the already-produced " + (lateFind ? "pre-find" : "last-patent-month") + " service still pays its earned bill",
                    paid > 0 && LicenceFeesCheck.near(paid, audited), "paid " + paid + ", audited " + audited);
            HistoricalRecipeCheck.silent(() -> invoice.simulateMonths(1));
            double nextFees = rail.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
            check("the following " + (lateFind ? "locally known" : "post-expiry") + " service has no new royalty",
                    rail.getHauledTonnes() > 0 && nextFees == 0, "hauled " + rail.getHauledTonnes() + ", fee " + nextFees);
        }
    }

    static double railMemo(Game g) {
        double total = 0;
        for (BuildingsStacks stack : g.getBuildingManager().getStacksView())
            if (stack.getBuilding().getRailCapacity() > 0)
                total += stack.getQuantity() * g.getLicenceFee(stack.getBuilding().getId());
        return total;
    }

    static void rail() throws Exception {
        System.out.println("--- the PE21 private rail service, on both month routes ---");
        for (boolean button : new boolean[] { false, true }) {
            Game g = town("R2d-rail-licence-" + button, true);
            HistoricalRecipeCheck.allExcept(g, "PE21");
            ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE21"));
            stand(g, "Freight Line", 2);
            stand(g, "Rail Spur", 1);
            stand(g, "Rail Terminal", 1);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
            HistoricalRecipeCheck.run(g);
            var rail = g.getSectors().freight();
            rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
            for (int n = 0; n < 3; n++) {
                if (button) FittingCheck.step(g, 1);
                else HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
                if (n == 0) continue; // The first haul deals the new network's next shares.
                double paid = rail.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
                double memo = railMemo(g);
                MoneyAudit.Result audit = g.getLastMoneyAudit();
                check("fixture: real diesel rail service earns haul revenue, route " + button + ", month " + n,
                        rail.getHauledTonnes() > 0 && rail.getFuelLitres() > 0 && rail.getFuelBill() > 0
                        && rail.statement().otherRevenue > 0 && LicenceFees.payable("PE21", g.getMonth(), g.getResearch()),
                        "hauled " + rail.getHauledTonnes() + " revenue " + rail.statement().otherRevenue);
                check("PE21's captured bill is positive and paid exactly once, route " + button + ", month " + n,
                        paid > 0 && near(paid, memo), "paid " + paid + " captured " + memo);
                check("the rail IP service is in the same closed audit and current account, route " + button + ", month " + n,
                        paid > 0 && LicenceFeesCheck.near(paid, audit.figure("- " + rail.key() + " IP charges"))
                        && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved())
                        && LicenceFeesCheck.near(g.getForeignAccounts().currentAccount(), audit.currentAccount()),
                        "paid " + paid + " residual " + audit.residual);
                check("goods production retains the rail service's saved standing memo, route " + button + ", month " + n,
                        memo > 0 && near(memo, paid) && LicenceFees.accrued(g) == 0, "memo " + memo + " accrued " + LicenceFees.accrued(g));
                System.out.printf("   rail route %s month %d: tonnes %.9f, paid %.9f, memo %.9f, residual %.12f%n",
                        button, n, rail.getHauledTonnes(), paid, memo, audit.residual);
            }
            double before = railMemo(g);
            HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100_000);
            new LicenceFees.Production(g).finish();
            check("a new goods capture cannot revalue or erase the last rail invoice, route " + button,
                    before > 0 && railMemo(g) == before, "before " + before + " after " + railMemo(g));
            if (!button) {
                HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
                BuildingsTemplate line = g.getBuildingManager().getTemplateByName("Freight Line");
                BuildingsStacks stack = g.getBuildingManager().getStack(line);
                stack.setUnfitted("diesel-locomotive", 1);
                HistoricalRecipeCheck.run(g);
                HistoricalRecipeCheck.silent(() -> g.simulateMonths(1)); // Produce the mixed fleet's service period.
                // Stage a declared domestic crop transaction and its in-force
                // city share. Bakery retirement cannot erase this invoice condition.
                SectorState carrying = rail.toState();
                carrying.extras.put("homeShare", 1.0);
                rail.restore(carrying);
                Sector seller = g.getSectors().agriculture(), buyer = g.getSectors().byKey(g.getBuildingManager().getTemplateByName("Industrial Bakery").getSector());
                Trade crop = new Trade(Good.CROPS, seller.key(), buyer.key(), 100, 1);
                seller.bookSale(crop);
                buyer.bookPurchase(crop);
                double steam = RecipeChanges.railSteamShare(g);
                Recipes.Prices prices = Recipes.pricesOf(g);
                double saving = RecipeChanges.RAIL_COAL_TONNES_PER_DIESEL_LITRE * prices.good().applyAsDouble(Good.THERMAL_COAL)
                        - prices.good().applyAsDouble(Good.DIESEL);
                double pending = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
                HistoricalRecipeCheck.silent(() -> rail.haul(g.getSectors()));
                double cityEquivalent = (rail.getHomeRailed() + rail.getQuayRailed())
                        * ham.citybuildersim.sectors.Freight.CITY_LITRES_A_TONNE;
                double equivalent = rail.getHauledTonnes() * ham.citybuildersim.sectors.Freight.FUEL_LITRES_PER_TONNE + cityEquivalent;
                double expected = LicenceFees.SHARE * equivalent * (1 - steam) * saving;
                double captured = rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0) - pending;
                double capacity = 0;
                for (BuildingsStacks row : g.getBuildingManager().getStacksView())
                    capacity += row.getQuantity() * row.getBuilding().getRailCapacity();
                double perLine = LicenceFees.SHARE * equivalent * line.getRailCapacity()
                        * (stack.getQuantity() - 1) / capacity * saving / stack.getQuantity();
                check("fixture: the no-port haul overload invoices both boundary and city tonnes with a genuinely mixed fleet",
                        rail.getHauledTonnes() > 0 && cityEquivalent > 0 && steam > 0 && steam < 1 && saving > 0,
                        "boundary " + rail.getHauledTonnes() + " city litres " + cityEquivalent + " steam " + steam);
                check("actual diesel and its city component exclude the steam share",
                        near(rail.getFuelLitres(), equivalent * (1 - steam))
                        && near(rail.getCityLitres(), cityEquivalent * (1 - steam)), "diesel " + rail.getFuelLitres() + " city " + rail.getCityLitres());
                check("PE21 bills exactly a quarter of the fitted share's actual boundary and city fuel saving",
                        expected > 0 && near(captured, expected) && near(railMemo(g), expected), captured + " vs " + expected);
                check("the partial line's saved bill divides its fitted capacity share across the whole stack",
                        perLine > 0 && near(g.getLicenceFee(line.getId()), perLine), g.getLicenceFee(line.getId()) + " vs " + perLine);

                Gson gson = new Gson();
                SectorState sector = gson.fromJson(gson.toJson(rail.toState()), SectorState.class);
                DataSave data = new DataSave();
                data.setLicenceFees(g.licenceFeesForSave());
                data = gson.fromJson(gson.toJson(data), DataSave.class);
                rail.pending().otherInputs.clear();
                g.restoreLicenceFees(Map.of());
                rail.restore(sector);
                g.restoreLicenceFees(data.getLicenceFees());
                check("the actual rail pending bill and standing memo survive the normal sector and DataSave JSON fields",
                        near(rail.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0), pending + expected)
                        && near(railMemo(g), expected), "");
            }
        }
    }

    /** A real steam-service period, then its last depot closed before the invoice. */
    static Game closedSteamInvoice(String label) throws Exception {
        RecipeCheck.out = System.out; RecipeCheck.quiet = HistoricalRecipeCheck.quiet;
        FittingCheck.out = System.out; FittingCheck.quiet = HistoricalRecipeCheck.quiet;
        EquipmentCheck.out = System.out; EquipmentCheck.quiet = HistoricalRecipeCheck.quiet;
        Forms1900Check.out = System.out; Forms1900Check.quiet = HistoricalRecipeCheck.quiet;
        Game g = FittingCheck.builtVillage(label, Founding.defaults().withUnfitted(true));
        HistoricalRecipeCheck.allExcept(g, "PE21");
        ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("PE21"));
        BuildingsTemplate depot = stand(g, "Rail Depot", 1);
        g.getBuildingManager().getStack(depot).setUnfitted("diesel-locomotive", 1);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.THERMAL_COAL, 100);
        HistoricalRecipeCheck.priceForBothReaders(g, Good.DIESEL, .001);
        HistoricalRecipeCheck.run(g);
        var rail = g.getSectors().freight();
        rail.setPantry(Good.ROLLING_STOCK, rail.setsNeeded());
        HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
        boolean[] ordered = { false };
        HistoricalRecipeCheck.silent(() -> ordered[0] = g.buyOutAndDemolish(depot, 1));
        if (!ordered[0]) throw new IllegalStateException(g.getLastHandRefusal());
        var close = Game.class.getDeclaredMethod("closeDemolished");
        close.setAccessible(true);
        close.invoke(g);
        return g;
    }

    static double savedSteam(Game g) {
        return g.getSectors().freight().toState().extras.getOrDefault("railSteamForInvoice", Double.NaN);
    }

    static Game loadSteamInvoice(Game from) {
        if (!from.saveGame(10, "R2d rail service snapshot").ok) throw new IllegalStateException("scratch save failed");
        Game loaded = new Game(from.getGameFiles());
        HistoricalRecipeCheck.silent(() -> loaded.loadGameSave(10));
        // Keep the prospective diesel gain positive after the normal loader
        // restores world prices, so no phantom royalty can hide behind a loss.
        loaded.playOnLiterals();
        HistoricalRecipeCheck.priceForBothReaders(loaded, Good.THERMAL_COAL, 100);
        HistoricalRecipeCheck.priceForBothReaders(loaded, Good.DIESEL, .001);
        return loaded;
    }

    /** SaveFileCheck: the full writer/loader retains a steam period after its asset is gone. */
    static boolean saveChecks() throws Exception {
        Game live = closedSteamInvoice("R2d-snapshot-disk");
        Game loaded = loadSteamInvoice(live);
        BuildingsTemplate depot = loaded.getBuildingManager().getTemplateByName("Rail Depot");
        boolean frozen = savedSteam(live) == 1 && savedSteam(loaded) == 1
                && live.getSectors().freight().toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1
                && loaded.getSectors().freight().toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1
                && loaded.getBuildingManager().getQuantity(depot.getId()) == 0
                && RecipeChanges.railSteamShare(loaded) == 0;
        HistoricalRecipeCheck.silent(() -> loaded.simulateMonths(1));
        var rail = loaded.getSectors().freight();
        boolean invoiced = rail.getHauledTonnes() > 0 && rail.getFuelBill() > 0 && rail.getFuelLitres() == 0
                && LicenceFees.paid(loaded) == 0;
        if (!(frozen && invoiced))
            System.out.printf("   rail disk: frozen %s, haul %.9f, diesel %.9f, IP %.9f%n",
                    frozen, rail.getHauledTonnes(), rail.getFuelLitres(), LicenceFees.paid(loaded));
        return frozen && invoiced;
    }

    /** ReadPathCheck: live and loaded reads cannot reconstruct the saved period from no remaining assets. */
    static boolean readChecks() throws Exception {
        Game live = closedSteamInvoice("R2d-snapshot-reads");
        Game loaded = loadSteamInvoice(live);
        boolean kept = true;
        for (Game g : new Game[] { live, loaded }) {
            var rail = g.getSectors().freight();
            BuildingsTemplate depot = g.getBuildingManager().getTemplateByName("Rail Depot");
            Map<String, Double> money = NewGameCheck.snapshot(g);
            Map<String, Double> extras = new java.util.TreeMap<>(rail.toState().extras);
            kept &= savedSteam(g) == 1 && rail.toState().extras.getOrDefault("railPatentForInvoice", Double.NaN) == 1
                    && RecipeChanges.railSteamShare(g) == 0
                    && g.getBuildingManager().getQuantity(depot.getId()) == 0;
            for (int n = 0; n < 10; n++) {
                FreightView.of(g);
                rail.getFuelBill(); rail.getFuelImported(); rail.getAllowedRevenue();
                g.getBusinessInvestment().standingRunningCostOf(depot);
                LicenceFees.forStanding(g, depot);
                g.getForeignAccounts().currentAccount();
                rail.toState();
            }
            kept &= savedSteam(g) == 1 && money.equals(NewGameCheck.snapshot(g))
                    && extras.equals(rail.toState().extras);
        }
        if (!kept) System.out.printf("   rail reads: live mix %.3f, loaded mix %.3f%n", savedSteam(live), savedSteam(loaded));
        return kept;
    }

    static void truckService() throws Exception {
        System.out.println("--- FE1 city haulage earns a service royalty only while fitted trucks carry cargo ---");
        for (String condition : new String[] { "active", "unfitted", "idle" }) {
            Game g = RecipeCheck.town("sch1-truck-royalty-" + condition, true);
            HistoricalRecipeCheck.allExcept(g, "FE1");
            ResearchCheck.atMonth(g, ResearchCatalog.knownFrom("FE1"));
            BuildingsTemplate depot = stand(g, "Truck Depot", 1);
            BuildingsStacks stack = g.getBuildingManager().getStack(depot);
            long depots = stack.getQuantity();
            if (condition.equals("unfitted")) stack.setUnfitted("driverless-kit", depots);
            var freight = g.getSectors().freight();
            var haul = freight.haulage();
            freight.setPantry(Good.TRUCKS, depot.getTruckRoom());
            HistoricalRecipeCheck.run(g);
            double[] wages = g.getEconomyManager().getWageRates();
            wages[JobType.DIPLOMA.ordinal()] = 2;
            g.getEconomyManager().updateWages(wages, new long[wages.length]);
            g.getEquipmentForms().apply(g);
            haul.strikeDrivers();
            double capacity = haul.trucks() * haul.tonnesATruck();
            double fullFee = LicenceFees.SHARE * RecipeChanges.gainForStanding(g, depot, depot.getEquipment("driverless-kit"));
            new LicenceFees.Production(g).finish();
            if (!condition.equals("idle")) {
                Sector seller = g.getSectors().agriculture(), buyer = g.getSectors().byKey(Sectors.FOOD_PROCESSING);
                Trade crop = new Trade(Good.CROPS, seller.key(), buyer.key(), capacity / (2 * Good.CROPS.tonnesPerUnit()), 1);
                seller.bookSale(crop);
                buyer.bookPurchase(crop);
            }
            if (condition.equals("active")) {
                Gson gson = new Gson();
                freight.restore(gson.fromJson(gson.toJson(freight.toState()), SectorState.class));
                HistoricalRecipeCheck.silent(() -> g.simulateMonths(1));
                double paid = freight.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
                double expected = fullFee * Math.min(1, haul.getTruckTonnes() / capacity);
                MoneyAudit.Result audit = g.getLastMoneyAudit();
                check("FE1 charges the goods month's fitted fleet on its actual truck tonnes, through save and strike",
                        fullFee > 0 && expected > 0 && near(paid, expected) && near(paid, depots * g.getLicenceFee(depot.getId())),
                        "tonnes " + haul.getTruckTonnes() + "/" + capacity + ", full fee " + fullFee + ", paid " + paid + "/" + expected
                                + ", saved memo " + g.getLicenceFee(depot.getId()) + " per depot");
                check("the FE1 payment is in imported royalties, the current account and the closed audit",
                        paid > 0 && near(paid, audit.figure("- " + freight.key() + " IP charges"))
                                && near(g.getForeignAccounts().currentAccount(), audit.currentAccount())
                                && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()) && LicenceFees.accrued(g) == 0,
                        "royalty " + paid + ", audit " + audit.figure("- " + freight.key() + " IP charges") + ", residual " + audit.residual);
            } else {
                HistoricalRecipeCheck.silent(() -> freight.haul(g.getSectors()));
                double accrued = freight.pending().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
                check("FE1 charges no royalty to an " + condition + " held fleet",
                        capacity > 0 && (condition.equals("idle") ? fullFee > 0 && haul.getTruckTonnes() == 0
                                : haul.getTruckTonnes() > 0) && accrued == 0 && g.getLicenceFee(depot.getId()) == 0,
                        "tonnes " + haul.getTruckTonnes() + "/" + capacity + ", full fee " + fullFee + ", accrued " + accrued);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        RecipeCheck.out = System.out; RecipeCheck.quiet = HistoricalRecipeCheck.quiet;
        FittingCheck.out = System.out; FittingCheck.quiet = HistoricalRecipeCheck.quiet;
        EquipmentCheck.out = System.out; EquipmentCheck.quiet = HistoricalRecipeCheck.quiet;
        Forms1900Check.out = System.out; Forms1900Check.quiet = HistoricalRecipeCheck.quiet;
        if (args.length != 1 || !args[0].equals("fe1")) {
            tools(); casterOpenings(); copper(); cracker(false, false); cracker(true, false); cracker(true, true);
            rail(); publicPieces(); demolishedRail(); lastRailClosed(); lastUnfittedRailClosed(); railEligibility();
        }
        truckService();
        System.out.println("HistoricalLicenceCheck: " + (fails == 0 ? "all " + checks + " passed" : fails + " FAILED of " + checks));
        if (fails != 0) System.exit(1);
    }
}
