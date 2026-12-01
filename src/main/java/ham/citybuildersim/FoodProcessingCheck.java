package ham.citybuildersim;

import ham.citybuildersim.sectors.FoodProcessing;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * The third of the shelf that arrives already made.
 *
 * WHAT THIS HAS TO PROVE. Not that the eleventh sector makes money - whether it
 * does depends on the city, which is the point of it, and the run that shows
 * one is in claude/. What is checkable is the four things that cost this batch
 * its four calibration passes, each of which was a real fault that a green
 * suite did not catch:
 *
 *   1. ALL THREE PLANTS CAN BE BUILT. The generic planner sizes a sector by one
 *      good and skips every template that does not make it, so two of the three
 *      were invisible: not refused, not scored badly, never considered. The
 *      test is that the sector's own planner reaches each of them.
 *
 *   2. A PLANT'S OUTPUT IS PRICED AT WHAT IT WILL FETCH ONCE IT IS RUNNING,
 *      not at the ceiling a good with no domestic maker stands at. The first
 *      Meat Works was financed against $8.90 processed meat and opened into
 *      $7.70.
 *
 *   3. THE SALES TAX IS IN THE ESTIMATE. It is a VAT with no credit behind an
 *      import, so a plant on imported meat pays it on the whole ticket - $5k a
 *      month against $1k of operating income, five times the profit, invisible
 *      to the generic estimate.
 *
 *   4. THE PLANTS EARN A WAGE. Revenue per worker is the one ratio that decides
 *      whether a maker survives a city growing up, because the wage is the cost
 *      that follows the city and the price is not. The first calibration had
 *      these three at $6.0k-$10.7k a head against the bakeries' $13.5k-$17.8k,
 *      and every one of them died.
 *
 *   5. A PLANT IS COUNTED IN THE MONEY THE RETIREMENT MEASURE IS IN. The
 *      sector's spare capacity is a sum of dollars, and a plant was counted in
 *      kilograms, so the rule sold nothing at the founding's price level and
 *      something at today's (RT1).
 *
 * Every fixture CAUSES its condition: the meat price is set, not waited for.
 */
public class FoodProcessingCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-72s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static final String MEAT_WORKS = "Meat Works";
    static final String SNACKS     = "Snack & Oils Plant";
    static final String BOTTLING   = "Bottling Plant";

    static double jobsOf(BuildingsTemplate t) {
        double n = 0;
        for (JobType job : JobType.values()) n += t.getJobs(job);
        return n;
    }

    static double payrollOf(BuildingsTemplate t) {
        double n = 0;
        for (JobType job : JobType.values()) n += t.getJobs(job) * PayTier.of(job).getMonthlyWage();
        return n;
    }

    /** A template's nameplate valued at the middle of each good's world band, in thousands. */
    static double midBandRevenue(BuildingsTemplate t) {
        double worth = 0;
        for (Good g : Good.values()) {
            double made = t.makes(g);
            if (made <= 0 || !g.traded()) continue;
            worth += made * (g.worldImportPrice() + g.worldExportPrice()) / 2;
        }
        return worth;
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ================= 1. the five goods it exists for ================= */
        out.println("--- the third of the shelf ---");

        Good[] made = { Good.PROCESSED_MEAT, Good.READY_MEALS, Good.SNACKS, Good.FATS, Good.DRINKS };
        for (Good g : made) {
            assertTrue(g.label() + " clears on a band with a real ceiling",
                    g.traded() && g.importable() && g.exportable()
                            && g.worldImportPrice() > g.worldExportPrice());
        }

        Path root = TempDirs.create("fpcheck");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game game = new Game(files);
        quietly(game::run);
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): "twenty points on the sales tax" is a dial that did not exist before 1920 on history's
        // dates (until OP1). Since OP1 every lever is open from the founding, and the defaults are put back before a month has run.
        game.getEconomyManager().getTaxPolicy().reset();

        FoodProcessing fp = game.getSectors().foodProcessing();
        BuildingManager bm = game.getBuildingManager();
        Markets markets = game.getEconomyManager().getMarkets();

        assertTrue("the sector is registered under its saved name",
                game.getSectors().byKey("Food Processing") == fp);
        for (Good g : made) {
            assertTrue("...and claims " + g.label() + ", so the market brings it to clearing",
                    fp.goodsMade().contains(g));
        }
        /*
         * IT DOES NOT USE WHAT IT MAKES. Crisps are fried in the oil this
         * sector presses, and putting FATS on the input list would hand the
         * other four outputs a share of that line's bill through the joint-cost
         * split. See the sector's header and Sector.costShareOf().
         */
        for (Good g : made) {
            assertTrue("...and does not buy back its own " + g.label(),
                    !fp.goodsUsed().contains(g));
        }

        /* ============ 2. three plants, and all three reachable ============ */
        out.println("\n--- three plants, five goods, and a planner that can see all of them ---");

        BuildingsTemplate meat   = bm.getTemplateByName(MEAT_WORKS);
        BuildingsTemplate snack  = bm.getTemplateByName(SNACKS);
        BuildingsTemplate bottle = bm.getTemplateByName(BOTTLING);
        assertTrue("the catalogue has all three", meat != null && snack != null && bottle != null);

        /*
         * THE FAULT THIS TEST IS FOR. BusinessInvestment.planMaker() skips
         * every template that does not make Sector.planningGood(), which here
         * is processed meat - so on the generic path the Snack & Oils Plant and
         * the Bottling Plant could never be ordered by anybody at all. Measured
         * over four hundred months: one Meat Works, zero of the other two.
         *
         * The sector's own planner iterates its whole catalogue, which is what
         * this asserts - by the plainest route available, that each template
         * belongs to the sector and the planner's own loop is over that list.
         */
        for (BuildingsTemplate t : new BuildingsTemplate[] { meat, snack, bottle }) {
            assertTrue(t.getName() + " is the sector's, so its own planner reaches it",
                    bm.getTemplatesBySector("Food Processing").contains(t));
        }
        assertTrue("the generic planner would only ever have seen one of them",
                fp.planningGood() != null && meat.makes(fp.planningGood()) > 0
                        && snack.makes(fp.planningGood()) <= 0
                        && bottle.makes(fp.planningGood()) <= 0);

        /* ============ 3. what a plant earns per person who runs it ============ */
        out.println("\n--- revenue per worker, against the bakeries next door ---");

        /*
         * THE RATIO THAT DECIDES WHETHER A MAKER SURVIVES THE CITY GROWING UP.
         * Wages follow the city; the world price does not. A plant whose payroll
         * is most of its revenue at founding wages is underwater at grown ones,
         * and the first calibration of these three was exactly that: $6.0k,
         * $6.3k and $10.7k a head, payroll 35-61% of revenue, all three dead
         * inside thirty months of opening.
         *
         * The bar is the game's own food industry, which survives: the Bakery
         * at $17.8k a head and 22% payroll, the Industrial Bakery at $13.5k and
         * 28%. Anything in that family is calibrated; anything under $12k a
         * head is the mistake this batch made once.
         */
        BuildingsTemplate bakery = bm.getTemplateByName("Bakery");
        double bakeryPerHead = midBandRevenue(bakery) / jobsOf(bakery);
        for (BuildingsTemplate t : new BuildingsTemplate[] { meat, snack, bottle }) {
            double perHead = midBandRevenue(t) / jobsOf(t);
            double payShare = payrollOf(t) / midBandRevenue(t);
            report(t.getName() + ": revenue a worker against the Bakery's",
                    perHead >= 12.0 * PriceLevel.FACTOR,   // $12k a head: today's figure, priced at the founding's level (EP1)
                    String.format("$%.1fk a head (Bakery $%.1fk), payroll %.0f%% of revenue",
                            perHead, bakeryPerHead, payShare * 100));
            report("...and its payroll is a maker's share of what it sells",
                    payShare <= .35,
                    String.format("%.0f%%", payShare * 100));
        }

        /*
         * AND THE INPUT BILL IS THE OTHER HALF OF THE STORY. The Meat Works is
         * meat; the other two are barely their crops. That is the design - a
         * city priced out of one rung can still build another - so it is
         * asserted rather than left to be noticed.
         */
        double meatShare = meat.uses(Good.MEAT)
                * (Good.MEAT.worldImportPrice() + Good.MEAT.worldExportPrice()) / 2
                / midBandRevenue(meat);
        report("the Meat Works is meat: the input bill is most of what it sells",
                meatShare > .30, String.format("%.0f%% of revenue", meatShare * 100));
        double bottleShare = bottle.uses(Good.CROPS)
                * (Good.CROPS.worldImportPrice() + Good.CROPS.worldExportPrice()) / 2
                / midBandRevenue(bottle);
        report("the Bottling Plant is wages and water: its crop bill is a rounding error",
                bottleShare < .10, String.format("%.0f%% of revenue", bottleShare * 100));
        assertTrue("...and its water bill is not - it is the heaviest per dollar in the game",
                bottle.getWaterConsumption() / midBandRevenue(bottle)
                        > bakery.getWaterConsumption() / midBandRevenue(bakery));

        /* ====== 4. the estimate: the price it leaves behind, and the tax ====== */
        out.println("\n--- what the planner thinks a plant would earn ---");

        /*
         * AND FOR THIS HALF THE FIXTURE HAS TO HAVE BEEN LIVED IN. The first
         * draft asked these questions of a city at month zero and all three
         * were meaningless there: no month had cleared, so every market read
         * zero demand and priced every plant's whole nameplate at the export
         * floor, and the wage schedule the running cost is read off was still
         * empty - a Meat Works came out earning $15.8k a month with no payroll
         * in it at all. A planning rule about prices and wages cannot be tested
         * in a city that has neither.
         *
         * AND IT RUNS UNTIL THE SECTOR IS ABOUT TO BUILD, not for a fixed
         * number of months, which is the second thing this fixture got wrong.
         * A fixed count is a bet on what the investor will have done by then,
         * and at a hundred and sixty months it had already put up three
         * Bottling Plants - so "a first plant is not valued at the ceiling it
         * will destroy" was being asked of a FOURTH plant, in a city whose
         * drinks were already covered, where the generic estimate and this
         * sector's agree exactly and correctly. The test passed nothing and
         * failed for the right reason.
         *
         * plan() is a pure reading, so asking it each month costs nothing and
         * stops the city at the largest it can be while this sector still owns
         * NOTHING - no plant standing, none in the pipeline, every one of its
         * five goods still arriving by ship. That is the state the two rules
         * below are about, and it is reached by construction rather than by
         * counting on the calendar.
         */
        /*
         * AND THE SECTOR IS HELD WHILE THE CITY GROWS (2026-09-17), which is
         * what the paragraph above was reaching for and did not quite get.
         *
         * The loop below grows the city until this sector SAYS it wants a
         * plant, and then asserts that it still owns nothing. Nothing stopped
         * the investment loop building one first: plan() is only asked at the
         * top of each iteration, so a month in which the sector both became
         * willing and was funded left the fixture asking its question of a
         * sector that already had a pipeline. It survived on timing, and the
         * day households started spending their dividends the timing moved and
         * it went red - on a change that has nothing to do with food.
         *
         * holdSector() takes the investment loop out of it. plan() is a pure
         * reading and still answers, so the loop below is unaffected; what
         * cannot happen any more is the sector acting on the answer. "Reached
         * by construction rather than by counting on the calendar" - now true.
         */
        game.getBusinessInvestment().holdSector(fp.key());

        // ...and the playtest's own lines go where its months do: the loop below may reach a month it prints at (LongPlaytest.MARKET_MONTHS, 600).
        LongPlaytest.out = quiet;
        quietly(() -> {
            LongPlaytest.build(game, "House", 40);
            LongPlaytest.build(game, "Convenience Store", 3);
            LongPlaytest.build(game, "Mixed Farm", 2);
            LongPlaytest.run(game, 3);
            LongPlaytest.build(game, "House", 20);
            LongPlaytest.run(game, 4);
            LongPlaytest.build(game, "Convenience Store", 2);
            LongPlaytest.build(game, "Construction Depot", 1);
            LongPlaytest.run(game, 5);
            // 600, not 400, since 0.7.42: under the anchor this city grows
            // more slowly (its price level holds after the founding's step
            // instead of falling back to the floor), and the sector first
            // wants a plant at month 419 - it was month 171. The bound only
            // stops a city that never gets there; the condition is unchanged.
            for (int i = 0; i < 600; i++) {
                if (fp.plan(game.getBusinessInvestment(), game).build) break;
                LongPlaytest.advise(game);
                LongPlaytest.run(game, 1);
            }
        });
        BusinessInvestment.Decision first = fp.plan(game.getBusinessInvestment(), game);
        report("the fixture is a city that has been lived in",
                markets.get(Good.DRINKS).getDemandTrend() > 0
                        && game.getEconomyManager().getWageRates()[JobType.NO_DIPLOMA.ordinal()] > 0,
                String.format("month %d, %d people, drinks trend %,.0f kg/mo, unskilled wage %s",
                        game.getMonth(), game.getPopulationManager().getPopulation(),
                        markets.get(Good.DRINKS).getDemandTrend(),
                        Formats.INSTANCE.cash(
                                game.getEconomyManager().getWageRates()[JobType.NO_DIPLOMA.ordinal()])));
        boolean empty = true;
        for (Good g : made) empty &= fp.getCapacity(g) <= 0 && fp.getPipeline(g) <= 0;
        report("...and the sector still owns nothing in it, which is what these two rules are about",
                empty && first.build,
                first.build ? "it wants its first " + first.template.getName() : "it wants nothing: " + first.reason);

        /*
         * THE FIRST OF THE TWO THINGS THE GENERIC ESTIMATE GETS WRONG HERE. A
         * good nobody in the city makes stands at its import ceiling, correctly
         * - every kilo came off a ship. The first plant is then valued at the
         * ceiling it is about to destroy. This city has drunk imported bottles
         * for a hundred and sixty months and has no plant of its own, so the
         * generic estimate is at its most wrong, and the sector's own has to
         * come out lower.
         */
        BuildingsTemplate wanted = first.build ? first.template : bottle;
        double generic = game.getBusinessInvestment().estimatedMakerProfit(fp, wanted);
        double own     = fp.estimatedMonthlyProfit(wanted, game.getBusinessInvestment());
        report("a first " + wanted.getName() + " is not valued at the ceiling it will destroy",
                own < generic,
                String.format("sector %s a month against the generic %s",
                        Formats.INSTANCE.cash(own), Formats.INSTANCE.cash(generic)));

        /*
         * AND THE SECOND. The sales tax is a VAT: charged on what you sell,
         * credited for what your SUPPLIERS remitted. An import carries no such
         * credit - SalesTaxLedger.chargeImport() puts the same figure on both
         * sides of the row and it nets to nothing - so a plant on imported meat
         * pays the tax on its whole ticket. Measured on a real run: $5k a month
         * against $1k of operating income.
         *
         * Raising the rate has to move the estimate. If it does not, the tax is
         * not in there.
         */
        TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
        double before = fp.estimatedMonthlyProfit(wanted, game.getBusinessInvestment());
        double wasRate = tax.getIncomeTaxRate();
        tax.setIncomeTaxRate(wasRate + .20);
        double after = fp.estimatedMonthlyProfit(wanted, game.getBusinessInvestment());
        tax.setIncomeTaxRate(wasRate);
        report("twenty points on the sales tax moves what a plant is thought to earn",
                after < before - 1e-9,
                String.format("%s a month becomes %s",
                        Formats.INSTANCE.cash(before), Formats.INSTANCE.cash(after)));
        report("...and putting the rate back puts the estimate back",
                Math.abs(fp.estimatedMonthlyProfit(wanted, game.getBusinessInvestment()) - before) < 1e-9,
                "");

        /* ============ 5. the meat price is the bet, and it is real ============ */
        out.println("\n--- the Meat Works is a bet on the meat price ---");

        /*
         * THE WHOLE SECTOR IN ONE MEASUREMENT. Raw meat lands at $7.00 and
         * processed meat ships at $5.60; a plant that buys at the world's
         * ceiling and sells at the world's floor clears about twenty-seven
         * cents a tonne before a wage. On a city's own herd the same building
         * is an ordinary business.
         *
         * The fixture CAUSES both - the meat price is set here rather than
         * waited for - and what has to be true is that the planner can tell
         * them apart.
         *
         * IN THE CITY'S MONEY (0.7.47): off a ship is the meat market's own
         * ceiling, the world's price landed at the city's rate with its
         * freight, and a farm's floor its own floor - the same money the
         * processed meat it sells is priced in. It was the world's two
         * figures as they stand, which is a city at par with no freight: in
         * the lived-in city meat landed 18% over the world's figure at 0.7.46,
         * and 29% once its Diploma glut left as LabourMarket.isPinned() reads
         * the indexed floor (B8) - so the meat the plant was said to pay fell
         * behind the meat it sold, the dear case earned half the cheap one,
         * and the claim below measured the currency, not the meat.
         *
         * WN3: AT THE WORLD'S TWO FIGURES, which are this section's premise
         * ($7.00 and $5.60 above are the goods' literals). On the world's band
         * of the Random path - prices of January 2000 - the meat and the
         * processed meat sit at .73 (the floors) to .83 (the ceilings) of them
         * while the Works' wages and upkeep do not, so what the plant clears
         * before them is smaller and a herd earns it 1.9 times what a ship
         * does where the claim below wants more than 2 (5.6 on the literals):
         * the goods it buys and sells are handed their literal band, as
         * CopperRefiningCheck hands copper its.
         */
        for (java.util.Set<Good> goods : java.util.List.of(meat.goodsUsed().keySet(), meat.goodsMade().keySet())) {
            for (Good g : goods) markets.get(g).setWorldPrices(g.worldImportPrice(), g.worldExportPrice());
        }
        GoodsMarket meatMarket = markets.get(Good.MEAT);

        /*
         * FPK1: THE REST OF THE SUM IS THE FIXTURE'S TOO. The estimate is what
         * the plant sells less what it buys, at the rate it runs at, less a
         * wage, less its upkeep, less a sales tax - and every term but the meat
         * price is the lived-in city's own path: its wages, its exchange rate
         * and freight, what the city takes of the processed meat and the
         * ready meals (which prices them between the floor and the ceiling and
         * puts the tax on them), the rate its sector happens to run at, and
         * what it pays for the crops. Left as the city had them, the same two
         * figures read -$244 against -$595 here, +$261 against -$156 on another
         * path and +$1,255 against +$679 on a third: red or green by where the
         * city stood, and green on the first only because -$244 is more than
         * twice -$595, a plant that loses money on a herd.
         *
         * So the section sets them, each from the model's own figure, and puts
         * the city's back before it reads it again:
         *   - the band is the goods' literals at par on the lorries' freight
         *     (exchange rate and freight factor of the five goods' markets);
         *   - the Works is paid the founding's ladder (PayTier), the price level
         *     the literals are struck at and section 3 measures payroll in;
         *   - it runs at nameplate (the sector's four ratios, one), and since
         *     OE1 weighs a first plant at the rate the city would run it at
         *     (Sector.firstPlantRate()), with every post filled, the roads
         *     clear and its legs carried whole (the fill rates all one, the
         *     road load nil, every city leg on the hired teams, which carry
         *     theirs whole): left as the city had them, the Works read 0.44
         *     of nameplate here, its posts 0.84 filled, its roads 0.86 and
         *     its vans 0.61, and $-207 a month on the herd;
         *   - the city takes none of what the plant makes, so all of it goes
         *     abroad at the world's floor and pays no sales tax at home, which is
         *     the "sells at the world's floor" of the header (the demand trend);
         *   - the vegetables and grains come off a ship in both cases, so the
         *     meat is the only price that moves.
         * What is left of the city in the sum is the Works' upkeep (repairs and
         * the property tax) and its power and water, small beside its wage.
         */
        EconomyManager economy = game.getEconomyManager();
        java.util.List<Good> inPlay = new java.util.ArrayList<>(meat.goodsUsed().keySet());
        inPlay.addAll(meat.goodsMade().keySet());
        double[] cityWages = economy.getWageRates();
        long[] bankPosts = bm.getJobArrayByName("Commercial Bank");
        double[] cityRatios = { fp.getEnergyRatio(), fp.getWaterRatio(), fp.getRoadRatio(), fp.getHealthRatio() };
        java.util.Map<Good, double[]> cityMarket = new java.util.EnumMap<>(Good.class);   // exchange rate, freight factor, local price
        java.util.Map<Good, double[]> cityTaken = new java.util.EnumMap<>(Good.class);
        for (Good g : inPlay) {
            GoodsMarket m = markets.get(g);
            cityMarket.put(g, new double[] { m.getExchangeRate(), m.getFreightFactor(), m.getLocalPrice() });
            cityTaken.put(g, m.getTakenHistory());
        }

        for (Good g : inPlay) {
            markets.get(g).setExchangeRate(1);
            markets.get(g).setFreightFactor(1);
        }
        double[] ladder = new double[cityWages.length];
        for (JobType job : JobType.values()) if (job.ordinal() < ladder.length) ladder[job.ordinal()] = PayTier.wageOf(job);
        economy.updateWages(ladder, bankPosts);
        fp.setEnergyRatio(1);
        fp.setWaterRatio(1);
        fp.setRoadRatio(1);
        fp.setHealthRatio(1);
        double[] cityFill = fp.fill.clone(), allFilled = new double[cityFill.length];
        java.util.Arrays.fill(allFilled, 1);
        fp.updateJobFillRate(allFilled);
        InfrastructureManager roads = game.getInfrastructureManager();
        double cityLoad = roads.getLoad();
        roads.setLoad(0);
        ham.citybuildersim.sectors.Haulage haulage = game.getSectors().freight().haulage();
        double cityTeams = haulage.getHorseShare();
        haulage.setHorseShare(1);
        for (Good g : meat.goodsMade().keySet()) markets.get(g).restoreTakenHistory(new double[0]);
        for (Good g : meat.goodsUsed().keySet()) {
            if (g != Good.MEAT) markets.get(g).setLocalPrice(markets.get(g).ceiling());
        }

        boolean atPar = true, onTheLadder = true, takesNone = true;
        for (Good g : inPlay) {
            atPar &= Math.abs(markets.get(g).ceiling() - g.worldImportPrice()) < 1e-12
                    && Math.abs(markets.get(g).floor() - g.worldExportPrice()) < 1e-12;
        }
        for (JobType job : JobType.values()) {
            if (meat.getJobs(job) > 0) onTheLadder &= economy.getWageRates()[job.ordinal()] == PayTier.wageOf(job);
        }
        for (Good g : meat.goodsMade().keySet()) takesNone &= markets.get(g).getDemandTrend() == 0;
        // ...the rate the estimate weighs it at: with nothing running, its first plant's (OE1; Sector.plannedRate()).
        double nameplate = fp.plannedRate(game.getBusinessInvestment().newUnit(meat));

        meatMarket.setLocalPrice(meatMarket.ceiling());
        double imported = fp.estimatedMonthlyProfit(meat, game.getBusinessInvestment());
        meatMarket.setLocalPrice(meatMarket.floor());
        double homegrown = fp.estimatedMonthlyProfit(meat, game.getBusinessInvestment());

        economy.updateWages(cityWages, bankPosts);
        fp.setEnergyRatio(cityRatios[0]);
        fp.setWaterRatio(cityRatios[1]);
        fp.setRoadRatio(cityRatios[2]);
        fp.setHealthRatio(cityRatios[3]);
        fp.updateJobFillRate(cityFill);
        roads.setLoad(cityLoad);
        haulage.setHorseShare(cityTeams);
        for (Good g : inPlay) {
            GoodsMarket m = markets.get(g);
            double[] city = cityMarket.get(g);
            m.setExchangeRate(city[0]);
            m.setFreightFactor(city[1]);
            m.setLocalPrice(city[2]);
            m.restoreTakenHistory(cityTaken.get(g));
        }

        report("fixture: the goods' band is the world's literal, at par",
                atPar, "meat " + Formats.INSTANCE.cash(Good.MEAT.worldExportPrice()) + " to "
                        + Formats.INSTANCE.cash(Good.MEAT.worldImportPrice()) + " a kilo");
        report("fixture: the Works is paid the founding's ladder and runs at nameplate",
                onTheLadder && nameplate == 1, String.format("unskilled %s, rate %.2f",
                        Formats.INSTANCE.cash(PayTier.wageOf(JobType.NO_DIPLOMA)), nameplate));
        report("fixture: the city takes none of what the plant makes",
                takesNone, "so all of it goes abroad at the floor");
        /*
         * THE HEADER'S "ORDINARY BUSINESS", CAUSED AND NOT ASSUMED: on a herd
         * the Works earns, at the founding's ladder. (At the lived-in city's
         * own wages, $163 an unskilled hand against the ladder's $90, it does
         * not, even on a herd: that is a city whose wages have outrun the
         * band, which is what the line above sets aside.) Without it
         * "more than twice a ship's" below would pass on a herd that loses
         * money, as it did when both figures were negative.
         */
        report("fixture: a Meat Works on a farm's floor is an ordinary business",
                homegrown > 0, Formats.INSTANCE.cash(homegrown) + " a month");

        report("meat at a farm's floor is worth more to a Meat Works than meat off a ship",
                homegrown > imported,
                String.format("%s a month against %s",
                        Formats.INSTANCE.cash(homegrown), Formats.INSTANCE.cash(imported)));
        /*
         * AND THE GAP IS MOST OF WHAT THE PLANT EARNS, which is the claim the
         * sector's header makes and the only form of it that survives a city
         * whose processed meat is ALSO at the ceiling because nobody here makes
         * any. In that city even dear meat leaves a little - the plant is
         * selling into a shortage - and an absolute "there is nothing left in
         * it" would be measuring the shortage, not the meat. What is true in
         * every city is that the same building is worth more than twice as much
         * on a herd as on a ship - and on the founding's ladder a ship's meat
         * does not even pay its wage, which is what "twenty-seven cents a tonne
         * before a wage" says, so there is no ratio to print then.
         */
        report("...and the difference is most of what a Meat Works is worth",
                homegrown > imported * 2,
                imported > 0 ? String.format("%.1fx", homegrown / imported)
                        : "a ship's meat does not pay its wage: " + Formats.INSTANCE.cash(imported) + " a month");

        /*
         * AND THE PLANNER ACTS ON IT. Not "refuses to build anything" - the
         * other two rungs do not touch meat and a city that wants crisps should
         * still get a snack plant while the herds are being raised, which is
         * the whole reason this sector has three buildings. What has to be true
         * is that nobody finances a MEAT WORKS when meat is priced out of it.
         */
        meatMarket.setLocalPrice(Good.MEAT.worldImportPrice() * 4);
        BusinessInvestment.Decision dear = fp.plan(game.getBusinessInvestment(), game);
        report("nobody finances a Meat Works on meat nothing could pay for",
                !(dear.build && dear.template == meat),
                dear.build ? "it would build a " + dear.template.getName() : "it says: " + dear.reason);

        /*
         * AND IT SAYS SO IN WORDS, because a refusal a player cannot read is a
         * sector that mysteriously does nothing. Every path out of plan() that
         * does not build has to name what stopped it.
         */
        BusinessInvestment.Decision no = fp.plan(game.getBusinessInvestment(), game);
        assertTrue("and every decision comes with a reason",
                no.reason != null && !no.reason.isBlank());
        out.printf("    it says: \"%s\"%n", no.reason);
        meatMarket.setLocalPrice(Good.MEAT.worldImportPrice());

        /* ============ 6. it survives a save, by name ============ */
        out.println("\n--- and it survives a save ---");

        /*
         * ELEVEN SECTORS INTO A TEN-SECTOR SAVE. Nothing in the save is keyed
         * by a sector's INDEX - SectorState by name, equityKeys by name,
         * household cells by name - which is why appending to Sectors.KEYS was
         * safe and SAVE_FORMAT did not move. Proven end to end elsewhere
         * against the previous build; what is provable here is the round trip.
         */
        fp.addCash(1234.5);
        quietly(() -> game.saveGame(1, "fpcheck"));
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(1));
        assertTrue("the save loaded at all", back.getLoadFailure() == null);
        FoodProcessing again = back.getSectors().foodProcessing();
        report("the sector's till survives the round trip",
                Math.abs(again.getCash() - fp.getCash()) < 1e-9,
                String.format("%.4f vs %.4f", again.getCash(), fp.getCash()));
        assertTrue("...and it is still the eleventh name in the equity register",
                Equity.indexOf("Food Processing") >= 0
                        && Equity.COMPANIES[Equity.COMPANIES.length - 1].equals("Bank"));

        /* ============ 7. a plant is counted in the money the measure counts in (RT1) ============ */
        out.println("\n--- a plant is counted in the money its sector's retirement measure counts spare capacity in ---");

        /*
         * THE QUOTIENT WAS DOLLARS OVER KILOGRAMS. The measure is in money (five goods, kilograms of each, weighed by their export floors) but a
         * plant was counted by Sector.unitsOf(): kilograms of processed meat. planRetirement() divides the one by the other, and dollars scale
         * with PriceLevel.FACTOR where kilograms do not, so at the founding's level (this harness runs at it) the rule could never sell a
         * plant. The fixture CAUSES the condition: two kinds of plant, more of one than the other, in a city whose goods the sector makes all
         * stand above their export floors, and the rule's own constants give the share it may sell. The city is the one the save above
         * used, which holds the sector and has run no month since.
         */
        int heldMeat = (int) Math.ceil(2 / BusinessInvestment.MAX_RETIREMENT_FRACTION);
        int heldSnack = heldMeat / 2;
        bm.addStack(meat, heldMeat, true);
        bm.addStack(snack, heldSnack, true);
        boolean floorsPositive = true;
        for (Good g : fp.goodsMade()) floorsPositive &= markets.get(g).netExportPrice() > 0;
        double[] measure = fp.retirementDemandAndCapacity(game);
        assertTrue("fixture: every good the plants make has an export floor above nothing, so each is in the measure",
                floorsPositive && measure != null && measure[1] > 0);
        assertTrue("...and the sector holds two kinds of plant, the Meat Works the more, so it is the one the rule would thin",
                bm.getQuantity(meat.getId()) == heldMeat && bm.getQuantity(snack.getId()) == heldSnack && heldMeat > heldSnack
                        && heldSnack > 1);

        double counted = 0, inKilos = 0;
        for (BuildingsTemplate t : bm.getTemplatesBySector(fp.key())) {
            counted += bm.getQuantity(t.getId()) * fp.unitsOf(t);
            inKilos += bm.getQuantity(t.getId()) * t.makes(fp.planningGood());
        }
        out.printf("   the plants add up to %,.6f counted one by one, %,.6f in kilograms of processed meat; the measure is %,.6f%n",
                counted, inKilos, measure[1]);
        report("a plant is counted in the measure's own unit: what the plants add up to is the capacity the measure reports",
                Math.abs(counted - measure[1]) <= 1e-12 * measure[1], String.format("%,.6f against %,.6f", counted, measure[1]));

        BusinessInvestment plans = game.getBusinessInvestment();
        plans.recordSectorResult(fp.key(), 1);   // a profitable month clears whatever count the lived-in city left
        for (int i = 0; i < BusinessInvestment.RETIREMENT_LOSS_MONTHS; i++) plans.recordSectorResult(fp.key(), -1);
        BusinessInvestment.Decision shed = plans.planRetirement(fp, 0, measure[1], 0);
        int fits = (int) Math.floor(measure[1] / fp.unitsOf(meat));
        int allowed = Math.min(fits, Math.min((int) Math.ceil(heldMeat * BusinessInvestment.MAX_RETIREMENT_FRACTION), heldMeat));
        report("...so, losing money RETIREMENT_LOSS_MONTHS months with nothing used, the rule sells the most-held kind of plant"
                + " and the share its constants allow",
                shed.build && shed.template == meat && allowed > 0 && shed.quantity == allowed,
                String.format("%d of %d Meat Works (%s)", shed.quantity, heldMeat, shed.reason));
        assertTrue("...at the founding's price level, where a money-per-kilogram quotient sold nothing (PriceLevel.FACTOR below 1)",
                PriceLevel.FACTOR < 1);

        out.println();
        if (fails == 0) {
            out.println("Food Processing works: three plants the planner can all see, each "
                    + "earning a maker's wage, priced at what it will get rather than what "
                    + "it is about to destroy - and the meat price decides the meat works.");
        } else {
            out.println(fails + " check(s) failed.");
        }
        System.exit(fails);
    }
}
