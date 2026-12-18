package ham.citybuildersim;

import ham.citybuildersim.sectors.Mining;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Verifies the private investment engine: forecasting, the demand tests, and
 * the brake. Not part of the game.
 *
 * REWRITTEN FOR THE SECTOR TEMPLATE (2026-09-11). The planners used to be
 * four methods on BusinessInvestment that took the city's figures as
 * arguments - planRealEstate(jobs, homes, burden, output, orders) - so the
 * fixture fed them numbers. Each sector plans for itself now, off its own
 * buildings and the city it is attached to (Sector.plan), and the numbers
 * come from a real Game. So the fixture is a city put into a stated shape
 * with instant builds, asked what it would do. The arithmetic the old
 * fixture pinned - the trend, the lead time, the order size, the brake, the
 * costing, the land cap - is still asked of BusinessInvestment directly.
 *
 * FIXTURES (FS9). Each section stands its own town or city, put into its stated shape by the model's own doors. The builders' price (0.7.19)
 * is read once the town has stood twelve months, with the wage schedule set by EconomyManager.updateWages() - the founding ladder over
 * what it was by a stated rise - so the builders' index is the rise that was set, not the labour market's draw. The run of the
 * playtest's city (section h, AHEAD_MONTHS) is PLAYED and COUNTED: how often a business built ahead in it is printed, and what is
 * asserted is the identities over the run (the tally is consistent; no order clears for more than was asked), because that a
 * business may build ahead is caused in its own section. WHY: the played city moved under both - its wages at month twelve, and the
 * orders it judged in 360 months.
 */
public class InvestCheck {

    static int fails = 0;
    static PrintStream out, quiet;

    static void check(String label, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) < 1e-6;
        if (!ok) fails++;
        System.out.printf("%-52s %12.3f  expected %12.3f  %s%n",
                label, actual, expected, ok ? "OK" : "FAIL");
    }

    /** The same, within a stated tolerance - for sums of shares, whose rounding scales with the output. */
    static void check(String label, double actual, double expected, double tolerance) {
        boolean ok = Math.abs(actual - expected) <= tolerance;
        if (!ok) fails++;
        System.out.printf("%-52s %12.3f  expected %12.3f  %s%n",
                label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-52s %s%n", label, ok ? "OK" : "FAIL");
    }

    static BuildingsTemplate template(Game g, String name) {
        return g.getBuildingManager().getTemplateByName(name);
    }

    /** A fresh city, currency and world pinned, land by fiat. */
    static Game city(Path root, String name) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve("no-legacy"));
        Game g = new Game(files);
        System.setOut(quiet);
        try {
            g.run();
            g.getForeignAccounts().pinRate(1.0);
            g.getWorldEconomy().pin();
            g.getLandManager().setOwnedSqFt(50_000_000);
        } finally {
            System.setOut(out);
        }
        return g;
    }

    /** One month, quietly. */
    static void month(Game g) {
        System.setOut(quiet);
        try { g.simulateMonths(1); } finally { System.setOut(out); }
    }

    /** Full occupancy decides eligibility; sparse current rent only ranks the legacy alternatives. */
    static void legacyPartialFill(Path root) {
        System.out.println("\n--- legacy housing keeps positive-gross partial-fill projects eligible ---");
        Game g = city(root, "legacy-partial-fill");
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        var re = g.getSectors().realEstate();
        var house = template(g, "House");
        bm.addStack(house, 100, true);
        re.housingMarket().reset();
        var plans = new BusinessInvestment(bm, em);
        plans.setFamilies(g.getFamilies());
        plans.setLandAvailable(house.getLandSqFt(), 0);
        assertTrue("fixture: legacy housing market is inactive", !re.housingMarket().active());
        assertTrue("fixture: standing housing covers latent job demand", re.latentHeadShortfall() <= 0);
        assertTrue("fixture: House is the only known family form that fits",
                bm.getTemplatesBySector(re.key()).stream()
                        .filter(t -> t.getCapacity() > 0 && t.homeSize() > FamilyModel.STUDIO_MAX_SIZE
                                && plans.plotsAvailableFor(t) > 0)
                        .toList().equals(java.util.List.of(house)));

        double carry = em.housingCarry(house);
        double hurdle = em.housingBuildHurdle(house);
        double rent = hurdle / house.getCapacity() * (1 + ham.citybuildersim.sectors.RealEstate.BUILD_MARGIN);
        re.setRentPrice(rent);
        // Half the doors needed to cover this project's actual operating carry.
        double partialDoors = carry / (FamilyModel.rentWeightOf(house.homeSize()) * rent) / 2;
        long familyHomes = bm.getHousingInventory().stock().stream()
                .filter(s -> s.dwelling().capacity() > FamilyModel.STUDIO_MAX_SIZE)
                .mapToLong(s -> s.structures() * s.dwelling().count()).sum();
        re.setSegments(0, familyHomes, 0, familyHomes + partialDoors,
                0, (familyHomes + partialDoors) * house.homeSize());
        double gross = plans.order(re, NewUnit.standing(house), 1).profit();
        assertTrue("fixture: sparse fill is positive and below a whole House", partialDoors > 0 && partialDoors < house.getDwellings());
        assertTrue("fixture: House has a positive actual project quote and carry", plans.getCostOf(house, 1) > 0 && carry > 0);
        assertTrue("fixture: full House rent clears its actual build hurdle", house.getCapacity() * re.priceForSegment(house) >= hurdle);
        assertTrue("fixture: currently fillable House rent is positive with negative NOI", gross > 0 && gross - carry < 0);
        var choice = re.plan(plans, g);
        assertTrue("legacy full-hurdle eligibility survives negative partial-fill NOI", choice.build && choice.template == house);

        plans.setLandAvailable(0, 0);
        var noLand = re.plan(plans, g);
        assertTrue("legacy positive-gross project still requires land", !noLand.build && noLand.reason.startsWith("no land"));
        plans.setLandAvailable(house.getLandSqFt(), 0);
        re.setRentPrice(hurdle / house.getCapacity() / 2);
        assertTrue("legacy project below its full-occupancy hurdle still refuses", !re.plan(plans, g).build);
        re.setRentPrice(rent);
        re.setSegments(0, familyHomes, 0, familyHomes, 0, familyHomes * (double) house.homeSize());
        assertTrue("legacy zero fillable doors still produce no order", !re.plan(plans, g).build);
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("invest");

        BuildingManager bm = new BuildingManager();
        bm.initializeTemplates();
        EconomyManager em = new EconomyManager(bm);
        BusinessInvestment bi = new BusinessInvestment(bm, em);

        // Land defaults to zero, which is the right default in the game - an
        // engine nobody has told about land cannot build - but it would cap
        // every order here to nothing. Section 12 is where land is the subject;
        // everywhere else it is deliberately not the constraint. Price zero so
        // the costing checks measure cash and materials only.
        bi.setLandAvailable(1e12, 0);

        /* ==================== 1. the trend ==================== */
        System.out.println("--- population trend ---");
        check("no history -> no growth", bi.getPopulationGrowth(), 0);

        for (int p = 1000; p <= 1500; p += 100) {
            bi.recordMonth(p);
        }
        check("100/month over 5 readings", bi.getPopulationGrowth(), 100);

        // A flat population reads as flat - which is exactly the trap real
        // estate must not fall into, since housing being full is what flattens it.
        BusinessInvestment flat = new BusinessInvestment(bm, em);
        flat.setLandAvailable(1e12, 0);
        for (int i = 0; i < 6; i++) flat.recordMonth(3000);
        check("capped population reads as no growth", flat.getPopulationGrowth(), 0);

        /* ==================== 2. lead time ==================== */
        System.out.println("\n--- lead time ---");
        BuildingsTemplate house = bm.getTemplateByName("House");
        BuildingsTemplate plant = bm.getTemplateByName("Bakery");

        /*
         * ASKED OF THE TEMPLATE, not typed. This read `.30` with a comment
         * saying "House: 30 points at 100/month" - true, and it stopped being
         * true the day residential construction points were cut to a third to
         * make housing worth building again. The mechanics were fine; the
         * literal was a second copy of a number that lives in BuildingManager.
         */
        double housePoints = house.getConstructionPoints();
        check("house at 100 pts/mo", bi.leadTime(house, 1, 100), housePoints / 100.0);
        double plantPoints = plant.getConstructionPoints();
        check("food plant at 100 pts/mo", bi.leadTime(plant, 1, 100), plantPoints / 100.0);
        check("food plant at 1300 pts/mo", bi.leadTime(plant, 1, 1300), plantPoints / 1300.0);
        assertTrue("no construction capacity -> unbuildable",
                bi.leadTime(plant, 1, 0) == Double.MAX_VALUE);

        /* ==================== 3. real estate reads JOBS ==================== */
        System.out.println("\n--- real estate: latent demand, not population ---");

        /*
         * A city with 100 houses - 600 beds - and a couple of shops for
         * jobs. Housing is far ahead of what the jobs could carry, so the
         * landlords hold. Then thirty food plants go up, and ten depots to
         * build with: the jobs could now carry far more people than the
         * city has beds for. The population has barely moved - the housing
         * shortage is why - and a company watching population would see no
         * demand at all.
         */
        Game housed = city(root, "housed");
        BuildingManager hb = housed.getBuildingManager();
        hb.addStack(template(housed, "House"), 100, true);
        hb.addStack(template(housed, "Convenience Store"), 2, true);
        month(housed);

        BusinessInvestment plansFlat = new BusinessInvestment(hb, housed.getEconomyManager());
        plansFlat.setLandAvailable(1e12, 0);
        for (int i = 0; i < 6; i++) plansFlat.recordMonth(housed.getPopulationManager().getPopulation());

        Sector landlords = housed.getSectors().realEstate();
        BusinessInvestment.Decision d = landlords.plan(plansFlat, housed);
        System.out.println("   " + d.reason);
        assertTrue("housing ahead of jobs -> hold", !d.build);

        hb.addStack(template(housed, "Bakery"), 30, true);
        hb.addStack(template(housed, "Construction Depot"), 10, true);
        month(housed);
        long jobs = housed.getPopulationManager().getTotalJobs();
        long beds = housed.getHouseholdCapacity();
        System.out.printf("   %,d jobs could carry %,.0f people; %,d beds%n", jobs, jobs * 2.25, beds);
        assertTrue("fixture: the jobs now outrun the beds", jobs * 2.25 > beds * 1.05);

        /*
         * ...AND THE BUILDERS HAVE CREWS (0.7.17). The landlords held their
         * orders to the months of work their sites could do (BusinessInvestment
         * .withinMonthsOfWork(), until BA1 took the months out), and this city of sixty-odd people staffs its
         * ten depots at under one percent: the repairs take all of it and the
         * sites are left nothing, so a shortage with nobody to build it held
         * rather than ordering one anyway. The question here is whether
         * the landlords read jobs, so the builders are given their crews the
         * way section 5 gives the mills theirs - a pin, before each question
         * the landlords are asked in this city (kept since BA1: the sites' output still sets the lead time the planners read).
         */
        double[] everyPost = new double[11];
        java.util.Arrays.fill(everyPost, 1.0);
        Sector housedBuilders = housed.getSectors().construction();
        housedBuilders.updateJobFillRate(everyPost);
        housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
        assertTrue("fixture: the landlords' sites would be left work after the repairs", housed.getBuildingOutput() > 0);

        d = landlords.plan(plansFlat, housed);
        assertTrue("jobs ahead of housing -> build", d.build);
        assertTrue("...picked a residential building",
                d.template != null && d.template.getCategory() == BuildingType.RESIDENTIAL);
        System.out.println("   " + d.reason + " -> " + (d.template == null ? "none" : d.template.getName()));

        /*
         * ...AND THE HOLD'S WORD GROUPS ITS THOUSANDS (B4, 0.7.47): a city of
         * its own with the same jobs and beds for far more people, so the
         * landlords hold over more than a thousand posts. Until 0.7.47 it read
         * "(1785 now, 0 coming)" beside "homes for 1,234".
         */
        Game held = city(root, "held");
        BuildingManager heldBuildings = held.getBuildingManager();
        heldBuildings.addStack(template(held, "House"), 10_000, true);
        heldBuildings.addStack(template(held, "Bakery"), 30, true);
        heldBuildings.addStack(template(held, "Construction Depot"), 10, true);
        month(held);
        // RES3: the formatting fixture is ahead in affordable doors as well as
        // beds. A vacant premium portfolio is no longer sufficient to cause a hold.
        BuildingsTemplate heldHouse=template(held,"House");
        held.getSectors().realEstate().housingMarket().setAsk(new HousingInventory.Key(heldHouse.getId(),
                heldHouse.getHousingRecipe().mix().getFirst().id()),0);
        BusinessInvestment plansHeld = new BusinessInvestment(heldBuildings, held.getEconomyManager());
        plansHeld.setLandAvailable(1e12, 0);
        long heldJobs = held.getPopulationManager().getTotalJobs() + heldBuildings.getPostsWithheld();
        BusinessInvestment.Decision hold = held.getSectors().realEstate().plan(plansHeld, held);
        System.out.println("   " + hold.reason);
        assertTrue("fixture: the landlords hold with a thousand posts or more", !hold.build && heldJobs >= 1_000
                && hold.reason.startsWith("housing ahead of jobs"));
        assertTrue("the hold's word groups its thousands", hold.reason.contains(String.format("(%,d now, ", heldJobs)));

        legacyPartialFill(root);

        /* ==================== 4. retail ==================== */
        System.out.println("\n--- retail: baskets wanted against what the shops hand over ---");

        ham.citybuildersim.sectors.Retail shops = housed.getSectors().retail();
        BusinessInvestment plansHoused = new BusinessInvestment(hb, housed.getEconomyManager());
        plansHoused.setLandAvailable(1e12, 0);

        /*
         * ...AND PEOPLE TO STAFF A SHOP (0.7.18, re-caused). Every planner
         * that builds posts asks the city for the workers first now
         * (Sector.staffing(): Jerus, "Retail, Restaurants, Luxury and the
         * makers check whether they can staff a building before building
         * it"), and this city of sixty-odd people has thirty bakeries' and ten
         * depots' posts to fill - no spare hands at all. The question in this
         * section is customers against coverage, so the city is handed
         * workers as section 9 hands the builders theirs: five thousand, two
         * thousand of them with a diploma, against its 2,100 unskilled and
         * diploma posts. They stand until the next month is played, which
         * this city never is again, so section 12 asks against them too.
         */
        PopulationManager shopHands = housed.getPopulationManager();
        shopHands.restoreWorkforce(5_000);
        shopHands.restoreSkilledHeads(new double[] { 0, 2_000, 0, 0 });
        assertTrue("fixture: the city could staff a convenience store",
                shops.staffing(template(housed, "Convenience Store"), 1).passes());

        /*
         * BASKETS AGAINST WHAT THE SHOPS CAN HAND OVER (0.7.43; spec-inflation
         * .md 4.3, a premise the design changes). The planner forecast PEOPLE
         * against coverage until 0.7.43 and was told the people
         * (setPopulation()); it forecasts the households' baskets wanted at
         * the shelf's floor against coverage times the operating rate now. So
         * the fixture causes both: the shops staffed and their throttles open,
         * so two stores hand over their 960, and fifteen hundred households
         * who want a basket each and could pay for a hundred - one cell, held
         * by hand, as RestaurantsCheck's bench holds its couple. This city is
         * never played again, so nothing but the planners reads them.
         */
        double[] shopPosts = new double[11];
        java.util.Arrays.fill(shopPosts, 1.0);
        shops.updateJobFillRate(shopPosts);
        shops.updateWages(housed.getEconomyManager().getWageRates(), shops.postsPerTier());
        shops.setEnergyRatio(1);
        shops.setWaterRatio(1);
        shops.setRoadRatio(1);
        shops.setHealthRatio(1);
        Household queue = housed.getHouseholdBalance().cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        queue.households = 1500;
        queue.need = 1;
        queue.foodMoney = 100 * shops.getFloorPrice();
        System.out.printf("   the shops hand over %.0f a store at a rate of %.3f; %.0f baskets wanted at the floor%n",
                template(housed, "Convenience Store").getCoverage() * shops.getOperatingRate(),
                shops.getOperatingRate(), housed.getHouseholdBalance().groceriesWanted(shops.getFloorPrice()));

        // Two convenience stores hand over 960 baskets. Fifteen hundred wanted...
        shops.setPopulation(1500);
        d = shops.plan(plansHoused, housed);
        assertTrue("baskets wanted ahead of what the shops hand over -> build", d.build);
        assertTrue("...picked a commercial building",
                d.template != null && d.template.getCategory() == BuildingType.COMMERCIAL);
        System.out.println("   " + d.reason + " -> " + (d.template == null ? "none" : d.template.getName()));

        /*
         * THE INVESTMENT TEST COUNTS THE STAFF (0.7.106, batch P5; Jerus's
         * A18, "all rec"). What a shop would clear, the figure the interest
         * test reads (BusinessInvestment.estimatedMonthlyProfit(), through
         * Game.consider()), is its margin less its posts at today's wages; it
         * was the margin alone, and the grocers at their floor borrowed for
         * shops that did not pay their staff. The test only: plan() still
         * ranks a shop by its margin over its cost.
         */
        BuildingsTemplate store = template(housed, "Convenience Store");
        double rateNow = shops.getOperatingRate() > 0 ? shops.getOperatingRate() : 1;
        double margin = store.getCoverage() * rateNow * (shops.getStoreSellPrice() - shops.getFoodPrice());
        double staff = plansHoused.order(store, 1).payroll();
        System.out.printf("   a convenience store: margin $%,.2fk a month, its staff $%,.2fk, the test reads $%,.2fk%n",
                margin, staff, plansHoused.order(Sectors.RETAIL, store, 1).profit());
        assertTrue("fixture: a shop's staff cost something, and its margin more", staff > 0 && margin > staff);
        check("A SHOP'S TEST FIGURE IS ITS MARGIN LESS ITS STAFF AT TODAY'S WAGES (wageBillFor())",
                plansHoused.order(Sectors.RETAIL, store, 1).profit(), margin - staff, 1e-9);
        // A loan whose interest, with the margin over it, the margin alone would carry and the margin less the staff not.
        double between = (margin + (margin - staff)) / 2;
        double lent = between / BusinessInvestment.PROFIT_OVER_INTEREST * 12 / .09;
        assertTrue("fixture: the margin alone would carry a loan of $" + Math.round(lent) + "k at 9%",
                plansHoused.servicesItsOwnDebt(margin, lent, .09));
        assertTrue("...so the grocers' test refuses it: the staff are paid before the interest",
                !plansHoused.servicesItsOwnDebt(plansHoused.order(Sectors.RETAIL, store, 1).profit(), lent, .09));
        BuildingsTemplate station = template(housed, "Filling Station");
        check("...and a filling station's is its margin on the litres less its staff too",
                plansHoused.order(shops, station, 1).profit(), shops.stationEarns(station, plansHoused)
                        - plansHoused.order(station, 1).payroll(), 1e-9);

        // ...and with thirty more stores, nobody is short of a shop.
        hb.addStack(template(housed, "Convenience Store"), 30, true);
        d = shops.plan(plansHoused, housed);
        assertTrue("what the shops hand over ahead of what is wanted -> hold", !d.build);
        hb.retire(template(housed, "Convenience Store"), 30);

        /* ==================== 5. industry ==================== */
        System.out.println("\n--- industry: only worth it above cost ---");

        Game milling = city(root, "milling");
        BuildingManager mb = milling.getBuildingManager();
        mb.addStack(template(milling, "Bakery"), 1, true);
        BusinessInvestment plansMill = new BusinessInvestment(mb, milling.getEconomyManager());
        plansMill.setLandAvailable(1e12, 0);

        Sector mills = milling.getSectors().industry();
        double[] fullFill = new double[11];
        java.util.Arrays.fill(fullFill, 1.0);
        mills.updateJobFillRate(fullFill);
        mills.updateWages(milling.getEconomyManager().getWageRates(), mills.postsPerTier());
        mills.setPricePerWatt(.01);
        /*
         * ...AND HANDS FOR THE PLANT (0.7.18, re-caused): the makers ask the
         * city for the workers before they order (Sector.staffing()), and a
         * city founded a moment ago has none. The question here is price
         * against cost, so the city is handed two hundred, a hundred with a
         * diploma, as section 9 hands the builders theirs.
         */
        PopulationManager millHands = milling.getPopulationManager();
        millHands.restoreWorkforce(200);
        millHands.restoreSkilledHeads(new double[] { 0, 100, 0, 0 });
        assertTrue("fixture: the city could staff an industrial bakery",
                mills.staffing(template(milling, "Industrial Bakery"), 1).passes());

        // The market has wanted far more than the one plant makes, all year -
        // the planner reads the year's average, not one month's burst.
        /*
         * THE PREMISE IS "FAR MORE THAN ONE PLANT MAKES", SO IT IS WRITTEN
         * THAT WAY. It used to be 40,000 typed against a plant making 5,500
         * units of FOOD - seven times its output, and a magic number that only
         * meant anything while both figures stayed still. They did not: the
         * ovens make BREAD by the kilogram now and 40,000 became a rounding
         * error on one plant's month, so the planner saw a glut and held.
         * Struck off the template's own output instead, so it says what it
         * means whatever the oven is re-balanced to.
         */
        GoodsMarket food = milling.getMarkets().get(Good.BREAD);
        double wanted = Math.max(1, mills.getCapacity(Good.BREAD)) * 7;
        food.strike(0, 0, wanted);
        double[] year = new double[GoodsMarket.TREND_MONTHS];
        java.util.Arrays.fill(year, wanted);
        food.restoreTakenHistory(year);

        // ...but a plant that burns a fortune in power sells below cost, and
        // adding capacity to sell at a loss is not an investment.
        mills.setElectricityConsumption(1_000_000);
        d = mills.plan(plansMill, milling);
        System.out.println("   " + d.reason);
        assertTrue("price below cost -> hold", !d.build);

        // Now cheap to run and demand well ahead of output.
        mills.setElectricityConsumption(0);
        d = mills.plan(plansMill, milling);
        assertTrue("demand ahead of output -> build", d.build);
        assertTrue("...picked an industrial building",
                d.template != null && d.template.getCategory() == BuildingType.INDUSTRIAL);
        System.out.println("   " + d.reason + " -> " + (d.template == null ? "none" : d.template.getName()));

        /*
         * THE FORECAST IS THE DEMAND GROWN BY growthFactor() (0.7.51): one
         * line, which the city's build advice reads too (BuildAdvice.opening()).
         * A planner whose city has grown by a twentieth of its homes a month
         * for half a year, with room for more, forecasts the demand times
         * growthFactor() over its plant's wait and PLANNING_HORIZON - the
         * figure its reason prints.
         */
        BusinessInvestment grows = new BusinessInvestment(mb, milling.getEconomyManager());
        grows.setLandAvailable(1e12, 0);
        double homes = grows.reachablePopulation();
        for (int i = 0; i < 6; i++) grows.recordMonth((int) Math.round(homes * (.5 + .05 * i)));
        BusinessInvestment.Decision ahead = mills.plan(grows, milling);
        double wait = ahead.template == null ? 0
                : grows.leadTime(ahead.template, 1, milling.getBuildingOutputAtEveryPost());
        double factor = grows.growthFactor(wait + BusinessInvestment.PLANNING_HORIZON);
        String forecast = String.format("%,.0f ", grows.forecast(mills, food) * factor);
        System.out.printf("   homes for %,.0f, a trend of %,.1f a month: growthFactor(%.1f + %.0f) = %.4f%n", homes,
                grows.getPopulationGrowth(), wait, BusinessInvestment.PLANNING_HORIZON, factor);
        assertTrue("fixture: a rising city with room to grow builds, its factor over 1", ahead.build && factor > 1);
        assertTrue("...its forecast is the demand times growthFactor(the wait + PLANNING_HORIZON): " + ahead.reason,
                ahead.reason.startsWith(forecast));

        /* ==================== 6. THE BRAKE ==================== */
        System.out.println("\n--- a project must service its own debt ---");

        // Nothing to service: a test struck on nothing passes. Until 0.7.113 that was every cash purchase
        // (Game.consider() asked it of what an order borrowed); since then it is asked of the whole cost - 6b.
        assertTrue("a test struck on nothing passes (a cash purchase's, until 0.7.113)",
                bi.servicesItsOwnDebt(0, 0, .09));

        // $100,000 at 9% is $750/month of interest.
        assertTrue("profit well over interest passes",
                bi.servicesItsOwnDebt(2000, 100000, .09));
        assertTrue("profit under interest is declined",
                !bi.servicesItsOwnDebt(500, 100000, .09));

        // The 1.25x margin: exactly covering interest is not enough.
        assertTrue("merely breaking even is declined",
                !bi.servicesItsOwnDebt(750, 100000, .09));
        assertTrue("1.25x clears it",
                bi.servicesItsOwnDebt(750 * 1.25, 100000, .09));

        // A worse credit rating makes the same project fail.
        assertTrue("same project at 2% passes",
                bi.servicesItsOwnDebt(300, 100000, .02));
        assertTrue("...but not at 9%",
                !bi.servicesItsOwnDebt(300, 100000, .09));

        /* ==================== 6b. ON ITS WHOLE COST (0.7.113) ==================== */
        wholeCost(root);
        groceryOrderDebt();
        groceryOrderAgainstRefit();
        groceryOrderSearch();
        groceryOrderRetry();
        signedOrderRate(root);
        overtimeOrderWait(root);

        /* ==================== 7. costing matches the build path ==================== */
        System.out.println("\n--- quoted cost matches what the build charges ---");

        // No materials in stock: the whole requirement is bought in at market.
        // REWRITTEN FOR 0.7.19: with the builders' sales tax passed on in
        // their price (Game, THE BUILDERS' PRICE) - the work and the material
        // over one less the builders' rate. It was the work and the material
        // alone. This manager has no builders' wages to read, so the work is
        // its cash cost, as it was.
        double quoted = bi.getCostOf(house, 1);
        double rB = em.buildersSalesRate();
        assertTrue("fixture: the builders charge the default sales tax", rB == TaxPolicy.DEFAULT_INCOME_TAX && rB > 0);
        double expected = (house.getCashCost()
                + house.getConstructionMaterials() * bm.getConstructionMaterialPrice()) / (1 - rB);
        check("house, empty materials yard", quoted, expected);
        /* ==================== 8. order sizing ==================== */
        System.out.println("\n--- orders size to the gap and the plots, whatever the wait (BA1) ---");

        /*
         * The gap in people, divided by what the CHOSEN building holds, rounded up - and nothing else (BA1). It was
         * capped at what would open inside twelve months at the output it was handed (0.7.17: the wait,
         * BuildingManager.waitFor()), and halved by that wait before; with no cap on orders a sector that is short orders
         * what it is short of, and what rations the queue is the price of a point and the interest on the wait (EVERY
         * BUSINESS MAY BUILD AHEAD, below). REWRITTEN: this asserted the cap, "capped at twelve months of output" and
         * "more builders, bigger order", at the output orderSize() was handed; it is handed none now. Asked of orderSize()
         * directly, on the template the landlords picked above, so the arithmetic is the test's and nothing else is. Land,
         * the one thing that can still cut an order, is section 12's.
         */
        BuildingsTemplate picked = d.template == null ? house : hb.getTemplateByName("Low-Rise Apartments");
        d = landlords.plan(plansFlat, housed);
        if (d.template != null) picked = d.template;
        System.out.println("   the planner's choice: " + picked.getName() + ", "
                + picked.getCapacity() + " people at " + picked.getConstructionPoints() + " points");

        double pickedPoints = picked.getConstructionPoints();
        int wantedForGap = (int) Math.ceil(2500.0 / picked.getCapacity());
        int plotsOfPicked = plansFlat.plotsAvailableFor(picked);
        assertTrue("fixture: there is ground for the whole gap's order and for a great deal more",
                plotsOfPicked > 1_000 * wantedForGap);

        int q = plansFlat.orderSize(2500, picked.getCapacity(), picked);
        assertTrue("ordered more than one", q > 1);
        check("the whole gap: the gap over what the chosen building holds, rounded up", q, wantedForGap);

        // The builders do not come into it: the order that was cut to twelve months of their output is the gap now.
        double buildersSites = housed.getBuildingOutputAtEveryPost();
        int years = (int) Math.ceil(10 * 12 * buildersSites / pickedPoints);
        q = plansFlat.orderSize(years * (double) picked.getCapacity(), picked.getCapacity(), picked);
        check("a gap ten years of the builders' work big is ordered whole too", q, years);
        assertTrue("...an order owing more than the months the city's own orders are still cut to (AutoBuilder.ORDER_MONTHS) of the sites' output",
                q * pickedPoints > AutoBuilder.ORDER_MONTHS * buildersSites);

        // A small gap orders small.
        q = plansFlat.orderSize(275, picked.getCapacity(), picked);
        check("small gap -> small order", q, (int) Math.ceil(275.0 / picked.getCapacity()));

        // Floored at one: a sector that has decided it is short places an order. Only land can zero one.
        check("a gap of nothing still orders one", plansFlat.orderSize(0, picked.getCapacity(), picked), 1);
        check("...a gap under one building, one", plansFlat.orderSize(picked.getCapacity() / 2.0, picked.getCapacity(), picked), 1);
        check("...a building that holds nothing to count, one", plansFlat.orderSize(2500, 0, picked), 1);

        // ...and cut by the plots: the ground for four is four, however big the gap.
        BusinessInvestment fourPlots = new BusinessInvestment(hb, housed.getEconomyManager());
        fourPlots.setLandAvailable(picked.getLandSqFt() * 4, 0);
        double moreThanFour = 5.0 * picked.getCapacity();
        assertTrue("fixture: the gap needs more than four of the chosen building",moreThanFour>4.0*picked.getCapacity());
        check("the ground for four plots -> four, however big the gap", fourPlots.orderSize(moreThanFour, picked.getCapacity(), picked), 4);
        check("...and the gap's own when it is under the plots", fourPlots.orderSize(picked.getCapacity() * 2.0, picked.getCapacity(), picked), 2);
        fourPlots.setLandAvailable(0, 0);
        check("...and none where there is no ground at all", fourPlots.orderSize(2500, picked.getCapacity(), picked), 0);

        /* ==================== 9. construction expands itself ==================== */
        System.out.println("\n--- construction watches its own backlog ---");

        Game building = city(root, "building");
        BuildingManager bb = building.getBuildingManager();
        BusinessInvestment plansBuild = new BusinessInvestment(bb, building.getEconomyManager());
        plansBuild.setLandAvailable(1e12, 0);
        Sector crews = building.getSectors().construction();

        // A short queue: a few houses against the works yard.
        bb.addStack(template(building, "House"), 20, false);
        d = crews.plan(plansBuild, building);
        System.out.println("   " + d.reason);
        assertTrue("a short queue -> hold", !d.build);

        // A long one: two hundred low-rises is decades of work.
        bb.addStack(template(building, "Low-Rise Apartments"), 200, false);

        /*
         * ...AND PEOPLE TO STAFF A DEPOT (0.7.17). The builders ask the city
         * for the crews before they order one now, as the four sectors that
         * already asked do (Sector.staffableShare() at MIN_STAFFABLE_TO_ORDER),
         * and a city founded a moment ago has nobody. The question in this
         * section is the queue, so the city is handed workers: a hundred with
         * no diploma and a hundred with one, against a depot's posts.
         */
        BuildingsTemplate depot = template(building, "Construction Depot");
        PopulationManager hands = building.getPopulationManager();
        hands.restoreWorkforce(200);
        hands.restoreSkilledHeads(new double[] { 0, 100, 0, 0 });
        assertTrue("fixture: the city could staff a depot",
                crews.staffing(depot, 1).share >= Sector.MIN_STAFFABLE_TO_ORDER);

        d = crews.plan(plansBuild, building);
        BusinessInvestment.Decision longQueue = d;
        assertTrue("a long queue -> build", d.build);
        assertTrue("...picked a construction building",
                d.template != null && d.template.getCategory() == BuildingType.CONSTRUCTION);
        assertTrue("...one that actually adds output",
                d.template != null && d.template.makes(Good.BUILDING_WORK) > 0);
        System.out.println("   " + d.reason + " -> " + (d.template == null ? "none" : d.template.getName()));

        // ...unless there is no ground to put a depot on, which is the trap:
        // no land, no builders.
        BusinessInvestment tightBuild = new BusinessInvestment(bb, building.getEconomyManager());
        tightBuild.setLandAvailable(0, 0);
        d = crews.plan(tightBuild, building);
        assertTrue("construction refuses without land", !d.build);
        assertTrue("...which is the trap: no land, no builders",
                d.reason.startsWith("no land"));

        /*
         * THE MONTHS ARE THE SITES', AND A DEPOT IS ONE IT COULD STAFF (0.7.17;
         * Jerus: "Construction's own planner counts repairs and how well it
         * can staff a depot"). The queue is read against what the sites are
         * left after the repairs, not the builders' whole output...
         */
        double forSites = building.getBuildingOutput();
        double queued = bb.getRemainingConstructionPoints();
        check("the queue is months of what the sites are left after the repairs",
                Double.parseDouble(longQueue.reason.substring(0, longQueue.reason.indexOf(' ')).replace(",", "")),
                Math.round(queued / forSites * 10) / 10.0);
        assertTrue("...which is less than the builders' whole output when there are repairs",
                forSites < building.getConstructionOutput());
        // ...and with nobody to staff one, the longest queue orders nothing.
        hands.restoreWorkforce(0);
        hands.restoreSkilledHeads(new double[] { 0, 0, 0, 0 });
        d = crews.plan(plansBuild, building);
        System.out.println("   " + d.reason);
        assertTrue("a long queue the city cannot staff a depot for -> hold", !d.build);
        assertTrue("...and it says why, in people rather than money", d.reason.contains("staff"));
        hands.restoreWorkforce(200);
        hands.restoreSkilledHeads(new double[] { 0, 100, 0, 0 });

        // One depot on site at a time: the builders' own rule, which BA1 left them when it took the one order off every
        // other sector (sectors.Construction, ONE DEPOT AT A TIME, BUILT FIRST; WHY IT OUTLIVED THE CAP ON ORDERS).
        bb.addStack(template(building, "Construction Depot"), 1, false);
        d = crews.plan(plansBuild, building);
        System.out.println("   " + d.reason);
        assertTrue("already expanding -> hold, saying its depot is on site", !d.build
                && ham.citybuildersim.sectors.Construction.ONE_DEPOT_ON_SITE.equals(d.reason));

        /* ============ 10. construction earns as it builds ============ */
        System.out.println("\n--- construction: revenue follows the work ---");

        ham.citybuildersim.sectors.Construction chh = new ham.citybuildersim.sectors.Construction();
        chh.updateWages(new double[11], new long[11]);   // no payroll, isolate revenue

        // A $3,600 job worth 1,200 points, delivered 300 points a month. The
        // revenue lands in the month's ledger and is struck from there. What
        // each month earns is the sites' own reckoning (BuildingsStacks
        // .contractValue), handed in; the book here holds the totals.
        chh.bill(3600, 1200);
        check("nothing earned on the order month", chh.pending().revenue(), 0);
        check("all of it unearned", chh.getUnearnedRevenue(), 3600);

        chh.recogniseWork(900, 300);
        check("a quarter delivered, a quarter earned", chh.pending().revenue(), 900);
        check("three quarters still owed", chh.getUnearnedRevenue(), 2700);
        check("fully utilised", chh.getUtilisation(), 1);

        chh.recogniseWork(900, 300);
        chh.recogniseWork(900, 300);
        chh.recogniseWork(900, 300);
        check("job finished, all earned", chh.pending().revenue(), 3600);
        check("nothing left unearned", chh.getUnearnedRevenue(), 0);
        check("backlog cleared", chh.getBacklogPoints(), 0);

        // Half a month's work only utilises half the crew.
        chh.bill(1000, 150);
        chh.recogniseWork(1000, 300);
        check("half a month of work -> half utilised", chh.getUtilisation(), .5);

        // Nothing on site at all.
        chh.recogniseWork(0, 300);
        check("idle", chh.getUtilisation(), 0);

        /*
         * THE MATERIAL IS DRAWN AS THE WORK IS DONE, since 2026-09-11 - not
         * the day the order is placed. The sites owe it, and each month's
         * advance releases the share of it the month's points earned, all
         * of the remainder when the site empties. See BuildingsStacks.
         */
        System.out.println("\n--- material is drawn in step with the work ---");
        BuildingsTemplate site = template(building, "House");
        double perHouse = site.getConstructionMaterials();
        double points = site.getConstructionPoints();
        BuildingsStacks stack = new BuildingsStacks(site, 0);
        stack.startConstruction(2);
        check("two houses owe two houses' material", stack.getMaterialsOwed(), 2 * perHouse);
        stack.advanceConstruction(points / 2);
        check("a quarter of the work draws a quarter of the material", stack.getMaterialsDue(), perHouse / 2);
        check("...and the rest is still owed", stack.getMaterialsOwed(), 1.5 * perHouse);
        stack.advanceConstruction(points / 2);
        check("the first house finished: half drawn in all",
                stack.getMaterialsDue(), perHouse / 2);
        stack.advanceConstruction(points);
        check("the site empties: everything left is drawn", stack.getMaterialsDue(), perHouse);
        check("nothing owed on a finished building", stack.getMaterialsOwed(), 0);
        check("two houses standing", stack.getQuantity(), 2);
        stack.advanceConstruction(points);
        check("an empty site draws nothing", stack.getMaterialsDue(), 0);

        /* ============ 11. an idle builder keeps a core crew, not full crews ============ */
        System.out.println("\n--- an idle firm does not pay full crews ---");

        ham.citybuildersim.sectors.Construction busy = new ham.citybuildersim.sectors.Construction();
        double[] w = new double[11]; w[0] = .800;
        long[] j = new long[11];       j[0] = 100;
        double[] filled = new double[11];
        java.util.Arrays.fill(filled, 1.0);

        /*
         * LAID OFF, NOT PAID A QUARTER (0.7.17, revised to Jerus's answer:
         * "Lay off idle crews"). REWRITTEN: this asserted "idle: floored at
         * 25%" - every post still filled and a quarter of the wages paid, the
         * rule Jerus replaced. An idle builder now keeps the core crew,
         * IDLE_PAYROLL_FLOOR of its posts, lays the rest off, and pays the
         * crew it keeps in full; the work ahead is struck before the wages
         * (Construction.strikeCrews(), THE CREWS THE WORK NEEDS).
         */
        busy.updateJobFillRate(filled);
        busy.strikeCrews(2_000, 1_000);   // more work than every crew can do
        busy.updateWages(w, j);
        busy.bill(10000, 10000);
        busy.recogniseWork(1000, 1000);  // plenty of work
        double fullPayroll = busy.getPayroll();
        check("busy: full payroll", fullPayroll, 100 * .800);

        ham.citybuildersim.sectors.Construction idle = new ham.citybuildersim.sectors.Construction();
        idle.updateJobFillRate(filled);
        idle.strikeCrews(0, 1_000);       // nothing ahead
        idle.updateWages(w, j);
        idle.recogniseWork(0, 1000);     // nothing on site
        check("idle: the core crew kept on, IDLE_PAYROLL_FLOOR of the posts", idle.getPostsOffered(),
                100 * ham.citybuildersim.sectors.Construction.IDLE_PAYROLL_FLOOR);
        check("...and paid in full, so a quarter of the wage bill", idle.getPayroll(),
                100 * .800 * ham.citybuildersim.sectors.Construction.IDLE_PAYROLL_FLOOR);
        assertTrue("idle costs less than busy", idle.getPayroll() < fullPayroll);
        ham.citybuildersim.sectors.Construction half = new ham.citybuildersim.sectors.Construction();
        half.updateJobFillRate(filled);
        half.strikeCrews(500, 1_000);        // half the work
        half.updateWages(w, j);
        check("half the work, half the crews", half.getPostsOffered(), 50);

        /*
         * ...OVER THE FILL (0.7.17, fourth revision): a builder whose posts
         * fill four in five keeps the need over that, so the crews that come
         * are the crews the work needs - the need alone brought four fifths
         * of them. The fill is its own, as last month's wages left it.
         */
        ham.citybuildersim.sectors.Construction fourInFive = new ham.citybuildersim.sectors.Construction();
        double[] fourFifths = new double[11];
        java.util.Arrays.fill(fourFifths, .8);
        fourInFive.updateJobFillRate(fourFifths);
        fourInFive.updateWages(w, j);                            // last month: four posts in five filled
        fourInFive.strikeCrews(500, 1_000);
        check("fixture: last month's wages left the builders four posts in five filled", fourInFive.getFillStruckOn(), .8, 1e-12);
        check("...so they keep the need over the fill: half the work, five eighths of the posts",
                fourInFive.getPostsOfferedShare(), .5 / .8, 1e-12);
        fourInFive.updateWages(w, j);
        check("...and the crews that come are the half the work needs", fourInFive.getPostsOffered() * fourInFive.getAverageFill(), 50, .5);

        /* ============ 12. land is the one thing that can say no ============ */
        System.out.println("\n--- land caps the order, and can refuse it ---");

        // The same shortage as section 3, and the same rule about where the
        // figures come from: five buildings' worth of ground is five buildings,
        // and the footprint is the CHOSEN template's.
        BusinessInvestment tight = new BusinessInvestment(hb, housed.getEconomyManager());
        for (int i = 0; i < 6; i++) tight.recordMonth(housed.getPopulationManager().getPopulation());

        double footprint = picked.getLandSqFt();

        tight.setLandAvailable(footprint * 5, 0);
        d = landlords.plan(tight, housed);
        assertTrue("land short of the gap -> still builds", d.build);
        check("...but only what there are plots for", d.quantity, 5);

        // Not quite the smallest known housing plot is no plot. A preferred
        // form's plot can still leave room for a legitimate smaller alternative.
        double smallestHousingPlot = hb.getTemplatesBySector(landlords.key()).stream()
                .filter(t -> t.getCapacity() > 0 && t.getLandSqFt() > 0)
                .mapToDouble(BuildingsTemplate::getLandSqFt).min().orElseThrow();
        tight.setLandAvailable(smallestHousingPlot - 1, 0);
        assertTrue("fixture: no known housing form fits this ground",
                hb.getTemplatesBySector(landlords.key()).stream().filter(t -> t.getCapacity() > 0)
                        .noneMatch(t -> tight.plotsAvailableFor(t) > 0));
        d = landlords.plan(tight, housed);
        assertTrue("under one plot -> refuses", !d.build);
        assertTrue("...and says land is why", d.reason.startsWith("no land"));
        System.out.println("   " + d.reason);

        tight.setLandAvailable(0, 0);
        d = landlords.plan(tight, housed);
        assertTrue("no land at all -> refuses", !d.build);

        // Every sector, not just housing.
        shops.setPopulation(1500);
        d = shops.plan(tight, housed);
        assertTrue("retail refuses without land", !d.build);
        assertTrue("...saying so", d.reason.startsWith("no land"));

        BusinessInvestment tightMill = new BusinessInvestment(mb, milling.getEconomyManager());
        tightMill.setLandAvailable(0, 0);
        d = mills.plan(tightMill, milling);
        assertTrue("industry refuses without land", !d.build);

        // Plenty of land puts the landlords' order back.
        tight.setLandAvailable(1e12, 0);
        d = landlords.plan(tight, housed);
        assertTrue("land no longer binding -> the order is back", d.build && d.quantity > 5);
        var quantityMarket = housed.getSectors().realEstate().housingMarket();
        assertTrue("fixture: the land-order quantity uses actual funded housing demand", quantityMarket.active());
        /*
         * RES3c, 2026-11-25. Since the ask is struck on the home's market value (RES3's mend 1) the landlords' best home
         * here is a Duplex, two doors of one kind, and a form of one kind has its need at its income's knee: every door of
         * the need lets at its class's ask and none past it, so the order is the need and the hurdle never cuts inside it
         * (641 Duplexes, each 0.0776 a month against a hurdle of 0.0486). The hurdle cuts inside the need of a form of
         * several kinds, whose need is the most-wanted kind's and leaves the other kinds' doors empty. So each best home
         * the need cuts is priced out of first place, as section 2 prices out the House (its materials a millionfold),
         * until the best is one the hurdle cuts, and all are put back after.
         */
        java.util.Map<BuildingsTemplate, Integer> pricedOut = new java.util.LinkedHashMap<>();
        while (d.build && d.template != null && pricedOut.size() < 20
                && d.quantity >= quantityMarket.forecast(housed).quantityNeeded(d.template)) {
            pricedOut.put(d.template, d.template.getConstructionMaterials());
            d.template.setConstructionMaterials(d.template.getConstructionMaterials() * 1_000_000 + 1_000_000);
            d = landlords.plan(tight, housed);
        }
        System.out.printf("   priced out of first place: %s; the best is then %s%n",
                pricedOut.keySet().stream().map(BuildingsTemplate::getName).collect(java.util.stream.Collectors.joining(", ")),
                d.template == null ? "none" : d.template.getName());
        if (d.build && d.template != null) {
            var quantityForecast = quantityMarket.forecast(housed);
            double hurdle = housed.getEconomyManager().housingBuildHurdle(d.template);
            // the forecast's take: the rent and the tenants' power bill, the whole cost the hurdle is cleared with (PW8)
            assertTrue("the returned order clears its actual forecast-income hurdle, the rent with its tenants' bill",
                    quantityForecast.take(d.template, d.quantity).gross() >= hurdle * d.quantity);
            boolean nextRequested = d.quantity < quantityForecast.quantityNeeded(d.template)
                    && d.quantity < tight.plotsAvailableFor(d.template);
            assertTrue("fixture: the next quantity is inside both funded demand and the land cap", nextRequested);
            if (nextRequested) {
                long next = d.quantity + 1;
                assertTrue("the next requested quantity is blocked by its actual forecast-income hurdle",
                        quantityForecast.take(d.template, next).gross() < hurdle * next);
            }
        }
        pricedOut.forEach(BuildingsTemplate::setConstructionMaterials);

        /*
         * THE LANDLORDS ORDER THE GAP, NOT MONTHS OF WORK (BA1). REWRITTEN: this asserted that sites owing more than
         * MAX_ORDER_MONTHS of the builders' site output held the landlords, that an order was sized to keep what they owe
         * inside it, and that a home that would not fit was swapped for the next smaller one - 0.7.17, Jerus: "Landlords may
         * hold orders worth a number of months of building work, instead of one order at a time" and "They order the next
         * smaller home type that does fit, instead of waiting". Jerus, 2026-11-01: "why bounded? why not let contracts
         * flow? ... too much and contracts get expensive thus business stop trying to place orders until contracts arent so
         * expensive". The months went with the one-order cap: the order is the shortage and the land (RealEstate.plan()), and
         * what rations the landlords is what rations everyone - the price of a point, each home priced on the queue the ones
         * before it leave, and the lender's test on the loan grown over the wait (EVERY BUSINESS MAY BUILD AHEAD, below). The
         * three fixtures that caused the old holds are kept, and now cause the absence of them.
         */
        BuildingsTemplate aHouse = template(housed, "House");
        hb.addStack(aHouse, 1, false);
        housedBuilders.updateJobFillRate(everyPost);
        housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
        d = landlords.plan(tight, housed);
        assertTrue("one house on site does not hold the landlords", d.build);
        // At every post (0.7.17, revised): builders who have laid crews off hire them back for an order, so the pace an
        // order is weighed at is the builders' with every post offered.
        double sitesGet = housed.getBuildingOutputAtEveryPost();
        String re = landlords.key();
        assertTrue("...and the order says nothing of the builders' months of work", d.build
                && !d.reason.contains("months of work on site") && !d.reason.contains("would not fit in"));

        /*
         * THE BEST HOME NO LONGER HAS TO FIT. The room is a year (AutoBuilder.ORDER_MONTHS, the months the city's own
         * orders are still cut to) of the builders' site output less what the landlords owe on site, with the crews
         * thinned until it is just under the landlords' best home and above the smallest they build: less than one of the
         * best, more than a smaller one - the condition that made them order the smaller. This city's best home is the
         * House, the smallest there is, so a House is priced out of first place for the question (its materials a millionfold,
         * which the market's price for them charges) and put back after, with the crews: the landlords' best is then a bigger one.
         *
         * FC2, 2026-11-23: the House was priced out through its cash cost a thousandfold, and the House is the one building on
         * site, so the base the foreign crews' excess is struck on (BuildingManager.basePricePerPoint(), averaged over the points
         * owed on site) read D$688 a point against the world's D$0.69: the excess share 0.00015 and the threshold 9.3 months,
         * the knee. The crews were halfway (1,214 points of room, 102 points a month), a Low-Rise Apartments 23.5 months of that
         * and 1,285 of its points past the threshold (11.0 months, with its own points in the base), at the foreign crews' share
         * 0.49 (its multiple 1.26), and the Studio Apartments below it won on the score, 28 of them. The materials are the price-out that leaves the base where the town's prices put it (D$0.70
         * against the world's D$0.69: the share 0.148, the threshold 20.5 months), and the crews are just under the best home
         * (95% of it, 191 points a month): it is 12.6 months of their work, within any threshold above the knee's 9 that a town with
         * a base within a tenth of the world's has, so the foreign crews' price adds nothing to the best home's quote - the
         * premise the claim needs, asserted below.
         */
        int houseMaterials = aHouse.getConstructionMaterials();
        aHouse.setConstructionMaterials(houseMaterials * 1_000_000 + 1_000_000);
        d = landlords.plan(tight, housed);
        BuildingsTemplate bestHome = d.template;
        BuildingsTemplate smallest = bestHome;
        for (BuildingsTemplate t : hb.getTemplatesBySector(re)) {
            if (t.getCapacity() > 0 && t.getConstructionPoints() < smallest.getConstructionPoints()) smallest = t;
        }
        assertTrue("fixture: the landlords' best home has a smaller one below it, by points",
                smallest.getConstructionPoints() < bestHome.getConstructionPoints());
        double repairsNow = housed.getMaintenancePoints();
        double staffedAtFull = sitesGet + repairsNow;                 // the sites' output plus the repairs, every post filled
        double owedRe = hb.pointsOwedBySector(re);
        double wantRoom = bestHome.getConstructionPoints() * 0.95;
        double wantOutput = (owedRe + wantRoom) / AutoBuilder.ORDER_MONTHS;
        double thin = (wantOutput + repairsNow) / staffedAtFull;
        double[] thinned = new double[11];
        java.util.Arrays.fill(thinned, thin);
        housedBuilders.updateJobFillRate(thinned);
        housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
        double roomLeft = AutoBuilder.ORDER_MONTHS * housed.getBuildingOutputAtEveryPost() - owedRe;
        // RES3c, 2026-11-25: a month's output is whole points (Game.getBuildingOutputAtEveryPost()), so a year's room moves
        // in steps of ORDER_MONTHS; with a Duplex of 86 points the best home, 95% of it came out a step high, at 86. The
        // crews are thinned on until the room is under it.
        for (int i = 0; i < 60 && roomLeft >= bestHome.getConstructionPoints(); i++) {
            thin *= 0.98;
            java.util.Arrays.fill(thinned, thin);
            housedBuilders.updateJobFillRate(thinned);
            housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
            roomLeft = AutoBuilder.ORDER_MONTHS * housed.getBuildingOutputAtEveryPost() - owedRe;
        }
        System.out.printf("   crews at %.3f of their posts: %,.0f points of a year's room, a %s is %,d and a %s %,d%n", thin, roomLeft,
                bestHome.getName(), bestHome.getConstructionPoints(), smallest.getName(), smallest.getConstructionPoints());
        assertTrue("fixture: a year's room is less than one of the best home, and more than the smallest",
                roomLeft < bestHome.getConstructionPoints() && roomLeft >= smallest.getConstructionPoints());
        // FC2, 2026-11-23: and none of the best home's work is handed to the foreign crews, so its price is the home price
        // that the smaller one's is struck on too, and what steers the choice is the rent and the cost, as it did.
        BuildingManager.OrderAbroad bestAbroad = hb.abroadOfOrder(0, 0, bestHome.getConstructionPoints(), 1, bestHome);
        assertTrue("fixture: none of the best home's work is past the threshold of months queued at home, so it is not priced at the foreign crews'",
                bestAbroad == null || bestAbroad.points() == 0);
        d = landlords.plan(tight, housed);
        System.out.println("   " + d.reason);
        assertTrue("the best home does not fit in a year of the builders' work: they order it all the same, not the next smaller",
                d.build && d.template == bestHome);
        if (d.build) {
            assertTrue("...an order that owes more than the year's room, which the rule it replaces cut to what fitted", d.quantity
                    * (double) d.template.getConstructionPoints() > roomLeft);
            assertTrue("...and it does not say it would not fit in months of work", !d.reason.contains("would not fit in")
                    && !d.reason.contains("months of work on site"));
        }
        aHouse.setConstructionMaterials(houseMaterials);
        housedBuilders.updateJobFillRate(everyPost);
        housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
        /*
         * SITES OWING MORE THAN A YEAR OF THEIR WORK DO NOT HOLD THEM. Caused without the homes on them covering the jobs -
         * which would hold the landlords for the other reason (plan(): the homes on site are supply). So the crews are
         * thinned to a tenth of their posts, which leaves the sites a few hundred points a month, and three blocks of
         * flats are owed: more than twelve months of that, and homes for far fewer people than the jobs could carry.
         */
        double[] aTenth = new double[11];
        java.util.Arrays.fill(aTenth, .1);
        housedBuilders.updateJobFillRate(aTenth);
        housedBuilders.updateWages(housed.getEconomyManager().getWageRates(), housedBuilders.postsPerTier());
        BuildingsTemplate block = template(housed, "Low-Rise Apartments");
        hb.addStack(block, 3, false);
        assertTrue("fixture: the landlords' sites owe more than a year of what they are left, and are left something",
                housed.getBuildingOutputAtEveryPost() > 0 && hb.pointsOwedBySector(re)
                        > AutoBuilder.ORDER_MONTHS * housed.getBuildingOutputAtEveryPost());
        double monthsOwed = hb.pointsOwedBySector(re) / housed.getBuildingOutputAtEveryPost();
        d = landlords.plan(tight, housed);
        System.out.println("   " + d.reason + " (" + String.format("%.0f", monthsOwed) + " months owed)");
        assertTrue("sites owing more than a year of their work do not hold the landlords: the homes on them do not cover the jobs, so they order", d.build);
        assertTrue("...a home, on the ground there is", d.template != null && d.template.getCategory() == BuildingType.RESIDENTIAL
                && d.quantity >= 1 && d.quantity <= tight.plotsAvailableFor(d.template));
        assertTrue("...and it does not say anything of months of work on site", !d.reason.contains("months of work on site"));
        shops.setPopulation(1_000_000);
        queue.households = 1_000_000;          // ...a million households who each want a basket: far more than the two stores and the one on site hand over
        hb.addStack(template(housed, "Convenience Store"), 1, false);
        d = shops.plan(tight, housed);
        System.out.println("   " + d.reason);
        assertTrue("every other sector orders with one of its orders on site too: the shops, a store under construction", d.build
                && hb.getUnderConstructionBySector(shops.key()) >= 1 && !"already building".equals(d.reason));

        /* ============ 13. land is part of what a building costs ============ */
        System.out.println("\n--- priced land shows up in the quote ---");

        BusinessInvestment priced = new BusinessInvestment(bm, em);
        priced.setLandAvailable(1e12, .003);          // $3/sq ft

        double free = bi.getCostOf(house, 1);
        double withLand = priced.getCostOf(house, 1);
        check("house plus its plot at $3", withLand, free + house.getLandSqFt() * .003);
        assertTrue("dearer land makes a house dearer", withLand > free);

        // REWRITTEN FOR 0.7.19: the building with the builders' tax on it, as
        // in section 7; the plot is the city's, and carries none.
        check("four houses, four plots", priced.getCostOf(house, 4),
                (house.getCashCost() * 4
                        + house.getConstructionMaterials() * 4 * bm.getConstructionMaterialPrice())
                        / (1 - em.buildersSalesRate())
                        + house.getLandSqFt() * 4 * .003);

        /* ==================== 14. distress ==================== */
        System.out.println("\n--- distress: a firm that cannot pay sheds plant it is using ---");

        /*
         * planRetirement() sells capacity a sector is not USING, and has
         * nothing to say to one using all of it and losing money on every
         * unit. Heavy Industry and Mining had no retirement call at all and
         * ended every long run at -$8bn and -$13bn of cash, paying wages for
         * 1,400 months after the ore ran out. The distress rule is the other
         * half: overdrawn after the credit desk's turn, two years of operating and net losses,
         * and the biggest holding goes at the gradual rate whatever is spare.
         */
        BuildingManager dbm = new BuildingManager();
        dbm.initializeTemplates();
        EconomyManager dem = new EconomyManager(dbm);
        BusinessInvestment distressed = new BusinessInvestment(dbm, dem);
        BuildingsTemplate mine = dbm.getTemplate(Mining.IRON_MINE);
        BuildingsTemplate bankBranch = dbm.getTemplateByName("Commercial Bank");
        BuildingsTemplate shop = dbm.getTemplateByName("Convenience Store");
        dbm.addStack(mine, 8, true);
        dbm.addStack(bankBranch, 20, true);
        dbm.addStack(shop, 4, true);
        Sector mining = dem.getSectors().mining();
        Sector retail = dem.getSectors().retail();
        // Cause the running losses this fixture describes; interest-only losses keep paying plant (QR1).
        mining.statement().operatingIncome = -1;
        retail.statement().operatingIncome = -1;

        assertTrue("a solvent sector is left alone however long it has lost",
                !distressed.planDistressRetirement(mining, 1_000, 0).build);
        for (int i = 0; i < BusinessInvestment.DISTRESS_LOSS_MONTHS - 1; i++) {
            distressed.recordSectorResult(mining.key(), -1);
            distressed.recordOperatingResult(mining);
        }
        assertTrue("...and an overdrawn one gets its two years first",
                !distressed.planDistressRetirement(mining, -1_000, 0).build);
        distressed.recordSectorResult(mining.key(), -1);
        distressed.recordOperatingResult(mining);
        assertTrue("fixture: the mine has lost on its running costs for the distress runway",
                distressed.getOperatingLossMonths(mining.key()) == BusinessInvestment.DISTRESS_LOSS_MONTHS);
        BusinessInvestment.Decision dd = distressed.planDistressRetirement(mining, -1_000, 0);
        assertTrue("after two years overdrawn it sheds, with nothing spare at all", dd.build);
        assertTrue("...its biggest holding", dd.build && dd.template == mine);
        check("...at the gradual rate, not all at once", dd.build ? dd.quantity : -1,
                (int) Math.ceil(8 * BusinessInvestment.MAX_RETIREMENT_FRACTION));
        assertTrue("...and not while it is still building",
                !distressed.planDistressRetirement(mining, -1_000, 1).build);

        // The Commercial Bank is a COMMERCIAL building with no sector. The
        // first run of this rule had a distressed Retail sector scrap all
        // twenty branches, being the biggest holding in the category.
        for (int i = 0; i < BusinessInvestment.DISTRESS_LOSS_MONTHS; i++) {
            distressed.recordSectorResult(retail.key(), -1);
            distressed.recordOperatingResult(retail);
        }
        BusinessInvestment.Decision r = distressed.planDistressRetirement(retail, -1_000, 0);
        assertTrue("a distressed retailer sells shops", r.build && r.template == shop);
        assertTrue("...and never the city's bank", !(r.build && r.template == bankBranch));

        /* ============ 15. every building gets the crew it can use ============ */
        System.out.println("\n--- every building gets the crew it can use, and no site takes more than it owes (0.7.17) ---");

        /*
         * REWRITTEN (0.7.17, third revision). This section asserted Jerus's
         * first answer, one crew a building; then crews by what each site
         * still owed, whose last building never finished while anything else
         * was on site; then a crew in proportion to the building's points,
         * which starved a founding's shops behind its coal plant. Now the
         * crew is what the building can use, its points to
         * BuildingManager.CREW_SCALE_EXPONENT (1 - Bromilow's B): "a
         * university gets a bigger crew than a house", but less than its
         * points alone would give, and it does not shrink as the building
         * nears completion. Jerus's year-149 city's four sites, in
         * miniature: one depot, two hundred and nineteen blocks, seven
         * universities.
         */
        BuildingManager sites = new BuildingManager();
        sites.initializeTemplates();
        BuildingsTemplate dep = sites.getTemplateByName("Construction Depot");
        BuildingsTemplate blocks = sites.getTemplateByName("Low-Rise Apartments");
        BuildingsTemplate uni = sites.getTemplateByName("University");
        sites.addStack(dep, 1, false);
        sites.addStack(blocks, 219, false);
        sites.addStack(uni, 7, false);
        double depSize = dep.getConstructionPoints(), blocksSize = 219.0 * blocks.getConstructionPoints(),
                unisSize = 7.0 * uni.getConstructionPoints();
        double sizeAll = depSize + blocksSize + unisSize;
        double x = BuildingManager.CREW_SCALE_EXPONENT;
        double depCrew = Math.pow(dep.getConstructionPoints(), x), blocksCrew = 219.0 * Math.pow(blocks.getConstructionPoints(), x),
                unisCrew = 7.0 * Math.pow(uni.getConstructionPoints(), x);
        double crewAll = depCrew + blocksCrew + unisCrew;

        double lean = sizeAll / 2;                                        // half of what is on site
        double[] share = sites.siteShares(lean);
        assertTrue("fixture: no site is owed less than its share, so no cap binds",
                share[0] < depSize && share[1] < blocksSize && share[2] < unisSize);
        check("a site's crew is its buildings times the crew one can use, its points to CREW_SCALE_EXPONENT: the depot",
                share[0], lean * depCrew / crewAll, 1e-9 * lean);
        check("...the blocks", share[1], lean * blocksCrew / crewAll, 1e-9 * lean);
        check("...the universities", share[2], lean * unisCrew / crewAll, 1e-9 * lean);
        double perUni = (share[2] / 7) / (share[1] / 219), pointsRatio = uni.getConstructionPoints() / (double) blocks.getConstructionPoints();
        check("...so a university gets a bigger crew than a block, by its points to CREW_SCALE_EXPONENT",
                perUni, Math.pow(pointsRatio, x), 1e-9);
        assertTrue("...more than one block's crew, and less than its points alone would give", perUni > 1 && perUni < pointsRatio);
        check("...and the shares spend the whole output", share[0] + share[1] + share[2], lean, 1e-9 * lean);

        BuildingsStacks depStack = sites.getStack(dep);
        BuildingsStacks uniStack = sites.getStack(uni);
        depStack.setConstructionProgress(depSize - 100);                 // the depot a hundred points from done
        uniStack.setConstructionProgress(uni.getConstructionPoints() - 1);  // a university one point from done
        share = sites.siteShares(lean);
        check("no site takes more than it owes: a depot a hundred points from done gets its hundred", share[0], 100, 1e-9);
        check("...and what it did not take goes to the others by the same rule",
                share[1], (lean - 100) * blocksCrew / (crewAll - depCrew), 1e-9 * lean);
        check("a crew does not shrink as its building nears completion: the universities' share is their buildings' crews'",
                share[2], (lean - 100) * unisCrew / (crewAll - depCrew), 1e-9 * lean);

        double owedAll = sites.getRemainingConstructionPoints();
        double flood = owedAll * 2;
        share = sites.siteShares(flood);
        check("output past everything owed is not handed out", share[0] + share[1] + share[2], owedAll, 1e-9 * owedAll);

        sites.advanceConstruction((int) lean);
        check("the month built what the sites took", sites.getPointsBuilt(), (int) lean, 1e-6 * lean);
        check("the depot opened", depStack.getQuantity(), 1);
        check("...and nothing is parked on its empty stack", depStack.getConstructionProgress(), 0);
        check("the university a point from done opened too", uniStack.getQuantity() >= 1 ? 1 : 0, 1);
        boolean withinOwed = true;
        for (BuildingsStacks s : sites.getStacksUnderConstruction()) {
            if (s.getConstructionProgress() >= s.getUnderConstruction() * (double) s.getBuilding().getConstructionPoints()) withinOwed = false;
        }
        assertTrue("no stack carries progress past what it owes", withinOwed);

        double left = sites.getRemainingConstructionPoints();
        sites.advanceConstruction((int) Math.ceil(flood));
        check("a month with more than every site owes finishes every site", sites.getRemainingConstructionPoints(), 0);
        check("...builds only what was owed, and the rest is idle",
                sites.getPointsBuilt(), left, 1e-6 * owedAll);
        double parked = 0;
        for (BuildingsTemplate t : new BuildingsTemplate[] { dep, blocks, uni }) parked += sites.getStack(t).getConstructionProgress();
        check("...and none of it is banked", parked, 0);

        // A save from before: progress parked on stacks, cleared on load.
        uniStack.setConstructionProgress(10_000);                              // nothing on site
        sites.addStack(dep, 1, false);
        depStack.setConstructionProgress(dep.getConstructionPoints() + 600);  // one on site, 600 past it
        check("load: what a stack carries past what it owes is cleared, and counted",
                sites.clearBankedProgress(), 10_000 + 600);
        check("...all of it on a stack with nothing on site", uniStack.getConstructionProgress(), 0);
        check("...and down to what it owes on one with work on it", depStack.getConstructionProgress(), dep.getConstructionPoints());

        /* ============ 16. the landlords' order is the gap, whatever is on site (BA1) ============ */
        System.out.println("\n--- the landlords order the gap, not months of work: nothing on site cuts the order (0.7.17, BA1) ---");

        /*
         * REWRITTEN (BA1). This asserted withinMonthsOfWork(): as many homes as the sites would build in MAX_ORDER_MONTHS of
         * the builders' site output, less the landlords' own homes on site, and nothing for the other sectors' sites (0.7.17,
         * "Landlords may hold orders worth a number of months of building work, instead of one order at a time"). It is gone
         * with the cap it served (EVERY BUSINESS MAY BUILD AHEAD): a landlord orders the shortage and the plots. What stays of
         * the premise is that what is on site - ten universities, fifty of their own houses - does not change the order, and
         * the landlords' months of work are still counted for the screens (monthsOfWorkOnSite()).
         */
        BuildingManager lots = new BuildingManager();
        lots.initializeTemplates();
        EconomyManager lotsEm = new EconomyManager(lots);
        BusinessInvestment landlordsPlan = new BusinessInvestment(lots, lotsEm);
        landlordsPlan.setLandAvailable(1e12, 0);                 // land is not the question here
        String RE = Sectors.REAL_ESTATE;
        BuildingsTemplate h = lots.getTemplateByName("House");
        double hp = h.getConstructionPoints();
        double S = 1_000;
        double million = 1_000_000.0 * h.getCapacity();
        assertTrue("fixture: the ground holds a million houses and more", landlordsPlan.plotsAvailableFor(h) > 2_000_000);
        check("nothing on site: the gap, a million houses of it", landlordsPlan.orderSize(million, h.getCapacity(), h), 1_000_000);
        BuildingsTemplate u = lots.getTemplateByName("University");
        lots.addStack(u, 10, false);
        check("ten universities on site: the same order, the city's queue is not the landlords' to wait out",
                landlordsPlan.orderSize(million, h.getCapacity(), h), 1_000_000);
        lots.addStack(h, 50, false);
        check("fifty of their own houses on site: the same order, a million", landlordsPlan.orderSize(million, h.getCapacity(), h), 1_000_000);
        double months = landlordsPlan.monthsOfWorkOnSite(RE, S);
        check("months of work on site, for the screens: what their sites owe over the builders' site output", months, 50 * hp / S, 1e-9 * months);

        /*
         * AN ORDER'S REAL WAIT (0.7.17). Every other sector's lead time reads the wait an order would have at this month's
         * shares (BuildingManager.waitFor()): its points over the share its crews would get of the site output, beside
         * everything on site - here ten universities and fifty houses ahead of a bakery. With nothing on site it is the
         * order's points over the output, as it always was (section 2). REWRITTEN for the crews it can use (third
         * revision): it was everything on site plus it, by size, over the output. The size of the order it waits is the
         * gap and the plots (BA1; it was held to what opens in MAX_ORDER_MONTHS of that wait).
         */
        BuildingsTemplate bakery = lots.getTemplateByName("Industrial Bakery");
        double bp = bakery.getConstructionPoints(), bw = Math.pow(bp, BuildingManager.CREW_SCALE_EXPONENT);
        double crewsAhead = 10.0 * Math.pow(u.getConstructionPoints(), BuildingManager.CREW_SCALE_EXPONENT)
                + 50 * Math.pow(hp, BuildingManager.CREW_SCALE_EXPONENT);
        double S3 = 30_000;
        check("a plant's wait: its points over its crew's share of the site output, beside everything on site",
                landlordsPlan.leadTime(bakery, 1, S3), bp / (S3 * bw / (crewsAhead + bw)), 1e-9);
        int bakeries = landlordsPlan.orderSize(1e9, 1, bakery);
        check("...and an order is the gap and the plots, whatever that wait: a gap of a billion is the ground for it",
                bakeries, Math.min(1_000_000_000, landlordsPlan.plotsAvailableFor(bakery)));
        assertTrue("fixture: that order waits far past a year at those crews (the months the old cap held it to)",
                landlordsPlan.leadTime(bakery, bakeries, S3) > AutoBuilder.ORDER_MONTHS);
        check("...never below one, as before", landlordsPlan.orderSize(0, 1, bakery), 1);

        /* ============ 17. the builders keep what their repairs and queue need ============ */
        System.out.println("\n--- the builders keep the capacity repairs and the queue need, staffed (0.7.17) ---");

        Game keeping = city(root, "keeping");
        BuildingManager kb = keeping.getBuildingManager();
        kb.addStack(template(keeping, "House"), 400, true);
        kb.addStack(template(keeping, "Construction Depot"), 8, true);
        // ...and a standing city big enough that its repairs alone need more
        // than the core crew (0.7.17, revised): forty universities.
        kb.addStack(template(keeping, "University"), 40, true);
        month(keeping);
        ham.citybuildersim.sectors.Construction keepers = keeping.getSectors().construction();
        keepers.updateJobFillRate(everyPost);
        keepers.updateWages(keeping.getEconomyManager().getWageRates(), keepers.postsPerTier());
        // Read at every post (0.7.17, revised): laid-off crews are what is spare.
        double staffedOut = keeping.getConstructionOutputAtEveryPost(), repairs = keeping.getMaintenancePoints();
        double nameplate = kb.getTotalConstructionCapacity();
        assertTrue("fixture: the builders are staffed, have repairs to do and nothing queued",
                staffedOut > 0 && repairs > 0 && kb.getRemainingConstructionPoints() == 0);
        double[] measure = keepers.retirementDemandAndCapacity(keeping);
        check("with nothing queued the need is the repairs, read in staffed output",
                measure[0] * staffedOut / measure[1], repairs, 1e-9 * repairs);
        check("...against the nameplate the depots are sold in", measure[1], nameplate);

        /*
         * THE REPAIRS COUNT IN THE CREWS KEPT ON (0.7.17, revised: "Lay off
         * idle crews"). With nothing on site a builder whose repairs fill
         * part of its month is not idle: it keeps the crews the repairs need,
         * over its depots' output at full staffing - and never fewer than the
         * core crew.
         */
        keeping.strikeBuildersCrews();
        double atFull = keeping.getServicesManager().getRoadRatio() * keeping.getHealth().getWorkRatio();
        double depotsFull = nameplate * atFull;
        double repairCrews = repairs / depotsFull;
        System.out.printf("   repairs %,.0f a month; the depots at full staffing %,.0f: %.0f%% of the crews%n",
                repairs, depotsFull, repairCrews * 100);
        assertTrue("fixture: nothing on site, and the repairs need more than the core crew",
                kb.getRemainingConstructionPoints() == 0
                        && repairCrews > ham.citybuildersim.sectors.Construction.IDLE_PAYROLL_FLOOR && repairCrews < 1);
        check("a builder busy with repairs keeps the crews doing them", keepers.getPostsOfferedShare(), repairCrews, 1e-9);
        kb.addStack(template(keeping, "Low-Rise Apartments"), 200, false);
        measure = keepers.retirementDemandAndCapacity(keeping);
        assertTrue("a queue longer than the sites are left keeps every depot", measure[0] >= measure[1] - 1e-9);
        BusinessInvestment keepingPlans = new BusinessInvestment(kb, keeping.getEconomyManager());
        for (int i = 0; i < BusinessInvestment.RETIREMENT_LOSS_MONTHS; i++) keepingPlans.recordSectorResult(keepers.key(), -1);
        assertTrue("...so a builder losing money with that queue sells nothing",
                !keepingPlans.planRetirement(keepers, measure[0], measure[1], 0).build);

        /* ============ 18. a band nobody can fill (0.7.18) ============

           Jerus, "Truly unfillable only": "A band counts as 'nobody can fill'
           only when it has no spare workers, nobody above who can step down
           into it, and no migrants who come for it... The rule stays in the
           code for any band that ever has no way in." Every band has migrants
           who come for it in play, so the condition is CAUSED here: the top
           band, which has nobody above it by construction, in a city with no
           university workers and university arrivals held closed
           (Migration.holdArrivals(), harnesses only). The building asked about
           is a coal plant - 40 unskilled, 20 diploma, 6 college and 2
           university posts - so its share passes on the other bands and only
           the band rule can refuse it. Then a default city is played, and the
           rule never binds in it.
           ============================================================ */
        System.out.println("\n--- a band nobody can fill ---");
        Game noWayIn = city(root, "no-way-in");
        PopulationManager noWayHands = noWayIn.getPopulationManager();
        noWayHands.restoreWorkforce(400);
        noWayHands.restoreSkilledHeads(new double[] { 0, 150, 50, 0 });
        Sector asker = noWayIn.getSectors().manufacturing();
        BuildingsTemplate coal = template(noWayIn, "Coal Power Plant");
        Sector.Staffing open = asker.staffing(coal, 1);
        System.out.printf("   a coal plant, university arrivals open: %.0f%% staffable, nobody can fill: %s%n",
                open.share * 100, open.unfillable);
        assertTrue("fixture: the city has no university workers and nobody above them",
                noWayHands.workforceByBand()[WageBand.UNIVERSITY.ordinal()] == 0);
        assertTrue("fixture: the plant's other posts pass the share on their own", open.share >= Sector.MIN_STAFFABLE_TO_ORDER);
        assertTrue("with migrants who come for the band, its empty posts are friction - it passes",
                open.passes() && open.unfillable == null);
        noWayIn.getMigration().holdArrivals(WageBand.UNIVERSITY);
        Sector.Staffing shut = asker.staffing(coal, 1);
        System.out.printf("   ...and held closed: %.0f%% staffable, nobody can fill: %s - \"%s\"%n",
                shut.share * 100, shut.unfillable, shut.why(coal.getName()));
        assertTrue("with no spare, nobody above and no migrants, nobody can fill the band",
                shut.unfillable == WageBand.UNIVERSITY);
        assertTrue("...and the plant fails, whatever its share", !shut.passes() && shut.share >= Sector.MIN_STAFFABLE_TO_ORDER);
        assertTrue("...and the advisor says which posts", shut.why(coal.getName()).contains("university posts"));
        // The three legs, each alone short of it (Sector.Staffing.nobodyCanFill()).
        assertTrue("spare workers alone make a band fillable", !Sector.Staffing.nobodyCanFill(1, 0, false));
        assertTrue("somebody above who can step down alone makes it fillable", !Sector.Staffing.nobodyCanFill(0, 1, false));
        assertTrue("migrants who come for it alone make it fillable", !Sector.Staffing.nobodyCanFill(0, 0, true));
        assertTrue("...and with none of the three, nobody can fill it", Sector.Staffing.nobodyCanFill(0, 0, false));

        // ...and in a default city it never binds: every band has migrants who come for it.
        Game played = city(root, "no-way-in-default");
        boolean everyBandOpen = true;
        for (WageBand band : WageBand.values()) everyBandOpen &= played.getMigration().admits(band);
        assertTrue("in a default city every band has migrants who come for it", everyBandOpen);
        int askedAbout = 0, noWay = 0;
        for (int m = 0; m < 60; m++) {
            month(played);
            for (Sector s : played.getSectors().all()) {
                for (BuildingsTemplate t : played.getBuildingManager().getTemplatesBySector(s.key())) {
                    askedAbout++;
                    if (s.staffing(t, 1).unfillable != null) noWay++;
                }
            }
        }
        System.out.printf("   a default city, 60 months: %,d staffing questions, %d with a band nobody can fill%n", askedAbout, noWay);
        assertTrue("...so over five years of it no planner is refused for a band nobody can fill",
                askedAbout > 0 && noWay == 0);

        /* ============ 19. the builders' price (0.7.19) ============
           Jerus chose "Builders' prices keep up": "The labour part of building
           and repair prices rises with wages, materials are paid at the price
           when they're used, and sales tax is in the builder's quote." Game,
           THE BUILDERS' PRICE and MATERIAL AT THE PRICE WHEN IT IS USED;
           BuildingManager, THE LABOUR IN A PRICE KEEPS UP WITH WAGES. A town
           put up by hand and played a year, so its builders' wages are the
           labour market's, not the founding ladder's; then, between presses,
           a quote, the escalation clause on the city and on two businesses,
           the credit a business claims, a repair bill, a depot's estimate, a
           reform, and a save with and without the payers in it. And (revised,
           Jerus: "Both rebates") the rebates on a new rental home: which of
           the landlords' homes get the purpose-built rental rebate and which
           the smaller one, its arithmetic in its three bands, what a home and
           its repairs cost a landlord, the rebate recorded on the work and
           struck at the next strike, and an order booked with it. */
        System.out.println("\n--- the builders' price: labour at today's wages, the tax passed on, material at the price it is drawn (0.7.19) ---");
        Game priced19 = city(root, "builders-price");
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): this section's premise is the sales tax the builders quote and the rebates that tax
        // pays the landlords, and until OP1 a city founded in 1900 charged no sales tax until 1920 (and no wage floor, no profit or wage tax,
        // before 1916-1918), so its builders quoted none and the rebate was nothing. Since OP1 every lever is open from the founding, and the
        // defaults are put back before a month.
        priced19.getEconomyManager().getTaxPolicy().reset();
        // WN3: this town (and its two reloads below) stand on the goods' literals: the rule an older save's contract is read by has a
        // House's value (structure and land over its dwellings) falling to nothing at 450 founding dollars (NRRP_NONE_FROM), and on the
        // world's band the town's materials come cheap enough (1.8 a unit) that a House stands at 44.6 against the line's 45.0:
        // the contract read at the load (builders' wages not yet struck, so labour at the founding ladder, 26.600) and the rule read after
        // it (26.673) then fall either side of the line - 0.000019 and nothing - where on the literals both are nothing, as they were.
        priced19.playOnLiterals();
        BuildingManager pb = priced19.getBuildingManager();
        EconomyManager pe = priced19.getEconomyManager();
        BuildingsTemplate house19 = template(priced19, "House");
        BuildingsTemplate depot19 = template(priced19, "Construction Depot");
        assertTrue("before the labour market has priced anybody, the work is its cash cost",
                pb.buildersWageIndex() == 1 && pb.nonMaterialCost(house19) == house19.getCashCost());
        System.setOut(quiet);
        try {
            priced19.setCashForTest(Founding.WEALTHY_CASH);
            priced19.buildStack(house19, 300, true);
            priced19.buildStack(template(priced19, "Convenience Store"), 6, true);
            priced19.buildStack(template(priced19, "Industrial Bakery"), 2, true);
            priced19.buildStack(depot19, 3, true);
            priced19.buildStack(template(priced19, "Coal Power Plant"), 1, true);
            priced19.buildStack(template(priced19, "Water Treatment Plant"), 1, true);
            priced19.simulateMonths(12);
        } finally {
            System.setOut(out);
        }

        // (a) The labour index: a depot's posts at today's wages over the same posts at the founding ladder.
        double unit19 = priced19.getDenomination().getUnit();
        // FS9: THE WAGES ARE SET, NOT WAITED FOR. The twelve months above stand the town (the builders and their depots, the shops and the
        // plant), and the labour market's wages at the end of them were whatever the played city's market had drawn - the premise that the
        // builders' wages had "moved off the founding ladder" was read off that. The wage schedule is handed in as the monthly path hands it
        // (EconomyManager.updateWages(), the call Game makes with the labour market's wages): the founding ladder, every post, over what
        // it was by the rise set here, so the builders' index is the rise and no market need have moved it. The next month played hands the
        // market's own wages back in, and every reading below that follows a month is read fresh.
        double wageRise19 = 1.25;
        double[] set19 = new double[pe.getWageRates().length];
        for (JobType post19 : JobType.values()) {
            if (post19.ordinal() < set19.length) set19[post19.ordinal()] = PayTier.wageOf(post19) / unit19 * wageRise19;
        }
        pe.updateWages(set19, pb.getJobArrayByName("Commercial Bank"));
        double[] rates19 = pe.getWageRates();
        double today19 = 0, then19 = 0;
        for (JobType post19 : JobType.values()) {
            today19 += depot19.getJobs(post19) * rates19[post19.ordinal()];
            then19 += depot19.getJobs(post19) * PayTier.wageOf(post19) / unit19;
        }
        double index19 = today19 / then19;
        double labourThen19 = Math.min(house19.getCashCost(),
                house19.getConstructionPoints() * then19 / depot19.makes(Good.BUILDING_WORK));
        System.out.printf("   month %d: the builders' wage bill a point %.4f against %.4f at founding - an index of %.4f;"
                        + " a House's labour %.1f of its %.1f at founding%n", priced19.getMonth(),
                today19 / depot19.makes(Good.BUILDING_WORK), then19 / depot19.makes(Good.BUILDING_WORK), index19,
                labourThen19, house19.getCashCost());
        assertTrue("fixture: the builders' wages have moved off the founding ladder", Math.abs(index19 - 1) > 1e-3);
        check("...by the rise that was set", index19, wageRise19, 1e-9);
        check("the builders' index is their depot's wage bill today over at the founding ladder",
                pb.buildersWageIndex(), index19, 1e-12);
        check("...and a House's work is its cash cost with only its labour moved by it",
                pb.nonMaterialCost(house19), house19.getCashCost() - labourThen19 + labourThen19 * index19, 1e-9);

        // (b) The quote: the work and the material, with the builders' tax passed on and the plant's credit passed back.
        double rB19 = pe.buildersSalesRate();
        double rM19 = pe.getTaxPolicy().effectiveSalesRate(priced19.getSectors().materials());
        assertTrue("fixture: the builders charge a sales tax", rB19 > 0);
        // Quote before a first month, on genuinely empty sites, at the same
        // explicit wage ladder. No order premium is read back from the pricer.
        Game quoteCity19 = city(root, "builders-price-empty-queue");
        quoteCity19.playOnLiterals();
        BuildingManager quoteBuildings19 = quoteCity19.getBuildingManager();
        EconomyManager quoteEconomy19 = quoteCity19.getEconomyManager();
        quoteEconomy19.getTaxPolicy().reset();
        quoteEconomy19.updateWages(set19, quoteBuildings19.getJobArrayByName("Commercial Bank"));
        assertTrue("fixture: the quote has no queued site or priority work", quoteBuildings19.pointsOwedOnSite() == 0);
        double sites19 = quoteCity19.getBuildingOutputAtEveryPost();
        double output19 = quoteCity19.getConstructionOutputAtEveryPost();
        assertTrue("fixture: ten Houses stay below the premium knee at the local sites' pace",
                output19 == 0 || (sites19 > 0
                        && 9 * house19.getConstructionPoints() <= BuildersShort.KNEE_MONTHS * sites19));
        assertTrue("fixture: the empty-queue quote has the same wages and tax rates",
                quoteBuildings19.nonMaterialCost(template(quoteCity19, "House")) == pb.nonMaterialCost(house19)
                        && quoteEconomy19.buildersSalesRate() == rB19
                        && quoteEconomy19.getTaxPolicy().effectiveSalesRate(quoteCity19.getSectors().materials()) == rM19);
        Game.BuildQuote q19 = quoteCity19.quoteBuild(template(quoteCity19, "House"), 10);
        double plantNet19 = q19.plantCost * (1 - rM19);
        check("the empty-queue quote's work is ten Houses' work at today's wages, with premium exactly one",
                q19.sticker, 10 * pb.nonMaterialCost(house19), 1e-9);
        check("the quote is the work and the material over one less the builders' rate",
                q19.total, (q19.sticker + q19.importCost + plantNet19) / (1 - rB19), 1e-9);
        check("...its allowance the material in it, on the same terms",
                q19.allowance, (q19.importCost + plantNet19) / (1 - rB19), 1e-9);
        check("...and its sales tax what the total carries past the work and the material",
                q19.salesTax, q19.total - q19.sticker - q19.plantCost - q19.importCost, 1e-9);
        check("so what the builders keep of it, once they remit and buy, is the work",
                q19.total * (1 - rB19) - q19.importCost - plantNet19, q19.sticker, 1e-6);

        // (c) The escalation clause, on the city: a draw the builders pay for, billed to the payer less its allowance -
        // the salvage they hold at what they paid for it, then the plant's net of its credit, then the world's.
        ham.citybuildersim.sectors.Construction builders19 = priced19.getSectors().construction();
        double units19 = 40;
        java.util.function.DoubleUnaryOperator billableFor19 = drawn19 -> {
            double have = builders19.getSalvage(), fromSalvage = Math.min(drawn19, have);
            double salvageCost = have > 0 ? builders19.getSalvageCost() * fromSalvage / have : 0;
            Markets.Draw rest = priced19.getMarkets().quote(Good.MATERIALS, drawn19 - fromSalvage, priced19.getSectors());
            return (salvageCost + rest.localCost() * (1 - rM19) + rest.importCost()) / (1 - rB19);
        };
        double billable19 = billableFor19.applyAsDouble(units19);
        assertTrue("fixture: the draw costs the builders something", billable19 > 0);
        double cash19 = priced19.getCash(), escalated19 = builders19.getEscalationThisMonth();
        double recognised19 = builders19.getRecognisedThisMonth();
        priced19.drawSiteMaterials(units19);
        BuildingsStacks.Contract city19 = new BuildingsStacks.Contract("City", false);
        priced19.settleSiteContracts(java.util.List.of(new BuildingsStacks.Due(city19, 0, units19, .8 * billable19)));
        check("the city pays what the material cost the builders, grossed up, less its allowance",
                cash19 - priced19.getCash(), .2 * billable19, 1e-9);
        check("...and the builders earn it, beside the work", builders19.getEscalationThisMonth() - escalated19,
                .2 * billable19, 1e-9);
        check("...on the investment line, as the work is", builders19.getRecognisedThisMonth() - recognised19,
                .2 * billable19, 1e-9);
        cash19 = priced19.getCash();
        escalated19 = builders19.getEscalationThisMonth();
        billable19 = billableFor19.applyAsDouble(units19);
        priced19.drawSiteMaterials(units19);
        priced19.settleSiteContracts(java.util.List.of(new BuildingsStacks.Due(city19, 0, units19, 1.25 * billable19)));
        check("a quote that allowed more than the draw cost is refunded the difference",
                priced19.getCash() - cash19, .25 * billable19, 1e-9);
        check("...out of what the builders earn", escalated19 - builders19.getEscalationThisMonth(), .25 * billable19, 1e-9);

        // (d) ...on a business that makes taxable supplies, and one that does not: who claims the tax back.
        String shops19 = priced19.getSectors().retail().key(), landlords19 = priced19.getSectors().realEstate().key();
        assertTrue("fixture: the shops claim the tax on their buildings, the landlords and the bank's branch do not",
                pe.claimsTaxOnBuildings(shops19, template(priced19, "Convenience Store"))
                        && !pe.claimsTaxOnBuildings(landlords19, house19)
                        && !pe.claimsTaxOnBuildings(shops19, template(priced19, "Commercial Bank"))
                        && !pe.claimsTaxOnBuildings("City", house19));
        Sector shopSector19 = priced19.getSectors().retail(), landSector19 = priced19.getSectors().realEstate();
        double shopCash19 = shopSector19.getCash(), landCash19 = landSector19.getCash();
        double shopCapital19 = shopSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0);
        double landCapital19 = landSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0);
        billable19 = billableFor19.applyAsDouble(2 * units19);
        priced19.drawSiteMaterials(2 * units19);
        priced19.settleSiteContracts(java.util.List.of(
                new BuildingsStacks.Due(new BuildingsStacks.Contract(shops19, true), 500, units19, .3 * billable19),
                new BuildingsStacks.Due(new BuildingsStacks.Contract(landlords19, false), 700, units19, .3 * billable19)));
        check("each payer pays its units' share of the draw less its allowance: the shops",
                shopCash19 - shopSector19.getCash(), .2 * billable19, 1e-9);
        check("...and the landlords", landCash19 - landSector19.getCash(), .2 * billable19, 1e-9);
        check("the shops are recorded as having bought the month's work on their premises and its escalation",
                shopSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0) - shopCapital19,
                500 + .2 * billable19, 1e-9);
        check("...the landlords, who cannot claim, are not",
                landSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0) - landCapital19, 0, 0);
        double shopCredit19 = 0;
        for (java.util.Map.Entry<String, Double> e : shopSector19.pending().capitalBySupplier.entrySet()) {
            Sector supplier = priced19.getSectors().byKey(e.getKey());
            shopCredit19 += e.getValue() * (supplier == null ? 0 : pe.getTaxPolicy().effectiveSalesRate(supplier));
        }
        double shopTaxRepairs19 = shopSector19.getMaintenanceExpense() * rB19;
        month(priced19);
        check("the next strike credits the shops the builders' rate on it, as a capital credit",
                shopSector19.statement().capitalTaxCredit, shopCredit19, 1e-9);
        MoneyAudit.Result audit19 = priced19.getLastMoneyAudit();
        assertTrue("...and the month closes the audit, the escalation and the credits in it",
                Math.abs(audit19.residual) <= MoneyAudit.CENT || audit19.relative() <= 1e-7);
        System.out.printf("   the shops' capital credit $%,.2fk; their repairs' credit $%,.2fk at %.0f%%%n",
                shopSector19.statement().capitalTaxCredit, shopTaxRepairs19, rB19 * 100);

        // (e) The repair bill, the bank's branches for one: the labour at today's wages and the tax passed on.
        BuildingsTemplate branch19 = template(priced19, "Commercial Bank");
        long branches19 = pb.getQuantity(branch19.getId());
        double price19 = pb.getConstructionMaterialPrice();
        double branchLabour19 = Math.min(branch19.getCashCost(), branch19.getConstructionPoints() * then19
                / depot19.makes(Good.BUILDING_WORK));
        double idxNow19 = pb.buildersWageIndex();
        pe.chargeMaintenance(price19);
        check("the bank's repair bill is its branches' work at today's wages and their material, a year's 1%, with the tax",
                pe.getBankMaintenanceBill(), branches19 * (branch19.getCashCost() - branchLabour19 + branchLabour19 * idxNow19
                        + branch19.getConstructionMaterials() * price19)
                        * ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12 / (1 - rB19), 1e-9);

        // (f) A depot's estimate counts the posts it would fill at today's wages.
        BusinessInvestment plans19 = priced19.getBusinessInvestment();
        double share19 = Math.max(0, Math.min(1, builders19.staffing(depot19, 1).share));
        double wages19 = plans19.order(depot19, 1).payroll();
        assertTrue("fixture: a depot's posts cost something", wages19 > 0 && share19 > 0);
        check("a depot's estimate is its points at the work's price, less its posts at today's wages and its standing costs",
                plans19.order(builders19, depot19, 1).profit(),
                depot19.makes(Good.BUILDING_WORK) * share19 * pb.nonMaterialPricePerPoint()
                        - wages19 * share19 - (plans19.order(depot19, 1).runningCosts() - wages19)
                        - plans19.standingCostOf(builders19, depot19), 1e-9);

        // (g) A reform is a change of units: the index stays, the work scales.
        double workBefore19 = pb.nonMaterialCost(house19), indexBefore19 = pb.buildersWageIndex();
        assertTrue("fixture: the city reforms its currency", priced19.reformCurrencyForTest(10));
        check("a reform leaves the builders' index where it was", pb.buildersWageIndex(), indexBefore19, 1e-9);
        check("...and the work in today's money a tenth of what it was", pb.nonMaterialCost(house19), workBefore19 / 10, 1e-9);

        // (h) Through a save: every payer's contract on site; and an older save's, inferred.
        System.setOut(quiet);
        try {
            priced19.setCashForTest(priced19.getCash() + 1_000_000);
            priced19.buildStack(house19, 200, false);
            priced19.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        // HT1-H / RT2-L: the months since the quote above have handed the market's wages back in. Pin this save's own wage state,
        // not that earlier quote: restore the market, then hand its wages to the population and the payers, as the load rebuild does.
        double[] legacyLadder19 = new double[JobType.values().length];
        double[] legacyWages19 = new double[legacyLadder19.length];
        double[] legacyLabour19 = priced19.getLabourMarket().state();
        assertTrue("fixture: every job has a native wage slot and a slot in the saved labour state",
                pe.getWageRates().length == legacyLadder19.length && legacyLabour19.length >= 1 + legacyLadder19.length);
        for (JobType post19 : JobType.values()) {
            int job19 = post19.ordinal();
            legacyLadder19[job19] = WageLadder.of(priced19.getFounding()).monthlyWage(PayTier.of(post19))
                    / priced19.getDenomination().getUnit();
            legacyWages19[job19] = legacyLadder19[job19] * wageRise19;
            legacyLabour19[1 + job19] = legacyWages19[job19];
        }
        priced19.getLabourMarket().restore(legacyLabour19);
        priced19.getPopulationManager().takeWagesFrom(priced19.getLabourMarket());
        // Both labour costs come from the model. Put the saved land quote between their rebate thresholds; no played price is searched.
        double legacyMaterial19 = house19.getConstructionMaterials() * Math.max(0, pb.getConstructionMaterialPrice());
        pe.updateWages(legacyLadder19, pb.getJobArrayByName("Commercial Bank"));
        double legacyFoundingCost19 = pb.nonMaterialCost(house19) + legacyMaterial19;
        pe.updateWages(legacyWages19, pb.getJobArrayByName("Commercial Bank"));
        double legacyCurrentCost19 = pb.nonMaterialCost(house19) + legacyMaterial19;
        double legacyCutoff19 = EconomyManager.NRRP_NONE_FROM * priced19.getPriceIndex().getIndex()
                / priced19.getDenomination().getUnit() * house19.getDwellings();
        double legacyLand19 = (legacyCutoff19 - (legacyFoundingCost19 + legacyCurrentCost19) / 2) / house19.getLandSqFt();
        assertTrue("fixture: a positive native land quote puts the rebate cutoff strictly between the two labour costs",
                legacyLand19 > 0 && Double.isFinite(legacyLand19) && legacyCurrentCost19 > legacyFoundingCost19
                        && legacyFoundingCost19 + house19.getLandSqFt() * legacyLand19 < legacyCutoff19
                        && legacyCurrentCost19 + house19.getLandSqFt() * legacyLand19 > legacyCutoff19);
        priced19.getLandManager().setPricePerSqFt(legacyLand19);
        pe.setLandPricePerSqFt(legacyLand19);
        System.out.printf("   legacy save m%d: wage index %.16f; land %.16g a square foot; founding/current structure %.16g / %.16g; cutoff %.16g%n",
                priced19.getMonth(), pb.buildersWageIndex(), legacyLand19, legacyFoundingCost19, legacyCurrentCost19, legacyCutoff19);
        java.util.List<BuildingManager.ContractRecord> held19 = pb.getContractRecords();
        BuildingManager.ContractRecord cityHouses19 = null;
        for (BuildingManager.ContractRecord rec19 : held19) if (rec19.templateId == house19.getId() && "City".equals(rec19.payer)) cityHouses19 = rec19;
        assertTrue("fixture: the city's Houses are on site under its own contract, material still to draw",
                cityHouses19 != null && cityHouses19.units > 0 && cityHouses19.allowance > 0 && cityHouses19.value > 0);
        GameFiles files19 = new GameFiles(root.resolve("builders-price"), root.resolve("no-legacy"));
        System.setOut(quiet);
        try { priced19.saveGame(3); } finally { System.setOut(out); }
        Game back19 = new Game(files19);
        back19.playOnLiterals();   // WN3, as priced19 (above)
        System.setOut(quiet);
        try { back19.loadGameSave(3); } finally { System.setOut(out); }
        java.util.Map<String, BuildingManager.ContractRecord> reloaded19 = new java.util.HashMap<>();
        for (BuildingManager.ContractRecord rec19 : back19.getBuildingManager().getContractRecords()) reloaded19.put(rec19.templateId + "|" + rec19.payer, rec19);
        boolean same19 = reloaded19.size() == held19.size();
        for (BuildingManager.ContractRecord a : held19) {
            BuildingManager.ContractRecord b = reloaded19.get(a.templateId + "|" + a.payer);
            same19 &= b != null && a.creditable == b.creditable
                    && a.value == b.value && a.units == b.units && a.allowance == b.allowance;
        }
        assertTrue("a save carries every payer's contract on site, field for field", same19);
        com.google.gson.JsonObject json19 = com.google.gson.JsonParser.parseString(
                Files.readString(files19.saveFile(3))).getAsJsonObject();
        json19.remove("contractRecords");
        Files.writeString(files19.saveFile(3), new com.google.gson.Gson().toJson(json19));
        Game older19 = new Game(files19);
        older19.playOnLiterals();   // WN3, as priced19 (above)
        System.setOut(quiet);
        try { older19.loadGameSave(3); } finally { System.setOut(out); }
        BuildingsStacks site19 = older19.getBuildingManager().getStack(template(older19, "House"));
        BuildingsStacks.Contract inferred19 = site19.getContracts().isEmpty() ? null : site19.getContracts().iterator().next();
        double owed19 = site19.getUnderConstruction() * (double) house19.getConstructionPoints() - site19.getConstructionProgress();
        // REWRITTEN (revised 0.7.19, Jerus: "Both rebates"): it asserted the
        // landlords claim nothing on a House. They claim the smaller rental
        // rebate on a House, where its value allows (section (i)).
        double olderBefore19 = older19.getBuildingManager().nonMaterialCost(template(older19, "House"))
                + template(older19, "House").getConstructionMaterials()
                * Math.max(0, older19.getBuildingManager().getConstructionMaterialPrice());
        double olderShare19 = older19.getEconomyManager().taxRecoveredShare(landlords19, template(older19, "House"),
                older19.getEconomyManager().withBuildersTax(olderBefore19) - olderBefore19);
        System.out.printf("   an older save's House contract: the landlords get back %.6f of its tax (the rule, at today's price: %.6f)%n",
                inferred19 == null ? Double.NaN : inferred19.getRecovered(), olderShare19);
        assertTrue("an older save's contract on site is read as its template's owner's - the landlords', for Houses,"
                        + " with the share of the tax a House of theirs gets back, which is not all of it",
                site19.getContracts().size() == 1 && inferred19 != null && landlords19.equals(inferred19.payer)
                        && inferred19.getRecovered() == olderShare19 && olderShare19 < 1);
        check("...the whole contract left, and the material the sites still owe",
                inferred19.getValue() + inferred19.getUnits(), site19.getContractValue() + site19.getMaterialsOwed(), 1e-9);
        check("...with an allowance of what is left past the work still owed at its cash cost",
                inferred19.getAllowance(), Math.max(0, site19.getContractValue()
                        - template(older19, "House").getCashCost() * owed19 / house19.getConstructionPoints()), 1e-9);
        // FB3 (RT2-L): THE REBATE'S LINE BETWEEN THE TWO LABOURS. A load read this contract before its rebuild struck the builders'
        // wages, so at the founding ladder's labour (the index 1), and the loaded city's rule reads it at today's. The native saved
        // wages and land quote above cause the contrast (main 0.9.134 happened to read .0000625068 against nothing by the rule). The
        // founding ladder put on the reloaded city last, through the model's own rule (nothing below reads older19).
        BuildingManager ob19 = older19.getBuildingManager();
        BuildingsTemplate houseOlder19 = template(older19, "House");
        double olderIndex19 = ob19.buildersWageIndex(), atFounding19 = ob19.buildersWagePerPoint() / olderIndex19;
        ob19.setBuildersWages(new BuildingManager.BuildersWages() {
            @Override public double perPointToday()      { return atFounding19; }
            @Override public double perPointAtFounding() { return atFounding19; }
        });
        double ladderBefore19 = ob19.nonMaterialCost(houseOlder19)
                + houseOlder19.getConstructionMaterials() * Math.max(0, ob19.getConstructionMaterialPrice());
        double ladderShare19 = older19.getEconomyManager().taxRecoveredShare(landlords19, houseOlder19,
                older19.getEconomyManager().withBuildersTax(ladderBefore19) - ladderBefore19);
        System.out.printf("   ...at the founding ladder's labour (index %.6f today): %.16f%n", olderIndex19, ladderShare19);
        check("...the legacy save keeps the wage rise that was set", olderIndex19, wageRise19, 1e-12);
        assertTrue("fixture: the saved land quote gives a rebate at founding labour and exactly zero at today's labour",
                ladderShare19 > 0 && olderShare19 == 0);
        assertTrue("fixture: the builders' wages have moved since founding, and at the founding ladder's labour, which a load read an older"
                        + " save's contract at before its wages were struck, the House's rebate is not today's - the line lies between them",
                olderIndex19 != 1 && ob19.buildersWageIndex() == 1 && ladderShare19 != olderShare19);

        // (i) The rebates on a new rental home (revised; EconomyManager, THE REBATES ON A NEW HOME, AND THE CITY'S).
        System.out.println("\n--- the rebates on a new rental home (0.7.19, revised) ---");
        BuildingsTemplate lowRise19 = template(priced19, "Low-Rise Apartments"), studio19 = template(priced19, "Studio Apartments");
        assertTrue("the landlords' apartment buildings are purpose-built rental and get all the tax back; a House does not qualify",
                pe.taxRecoveredShare(landlords19, lowRise19, 100) == 1 && pe.taxRecoveredShare(landlords19, studio19, 100) == 1
                        && !EconomyManager.isPurposeBuiltRental(house19));
        assertTrue("...and the city and the bank's branch get none of it back: the city's rebate is the tax coming home",
                pe.taxRecoveredShare("City", lowRise19, 100) == 0 && pe.taxRecoveredShare("City", house19, 100) == 0
                        && pe.taxRecoveredShare(shops19, template(priced19, "Commercial Bank"), 100) == 0);
        // the rebate's amounts are founding thousands, today's figures priced at the founding's level (EP1): the scale carries the factor
        double scale19 = priced19.getPriceIndex().getIndex() / priced19.getDenomination().getUnit() * PriceLevel.FACTOR;
        double landSqFt19 = pe.getLandPricePerSqFt();
        java.util.function.DoubleSupplier houseValue19 = () -> pb.nonMaterialCost(house19)
                + house19.getConstructionMaterials() * Math.max(0, pb.getConstructionMaterialPrice())
                + house19.getLandSqFt() * Math.max(0, landSqFt19);
        java.util.function.DoubleUnaryOperator nrrp19 = tax -> {
            double a = Math.min(6.3 * scale19, .36 * tax);
            double b = Math.max(350 * scale19, houseValue19.getAsDouble());
            return Math.max(0, a * (450 * scale19 - b) / (100 * scale19));
        };
        double cashCost19 = house19.getCashCost();
        double[] bandValue19 = new double[3], bandRebate19 = new double[3];
        double[] targets19 = {300, 400, 500};     // today's thousands, priced at the founding's level by scale19: in full, phased, gone
        for (int k = 0; k < 3; k++) {
            // the House's cash cost struck so that it is worth the band's figure (its value rises with it)
            double lo = 1e-6, hi = 100 * cashCost19;
            for (int step = 0; step < 100; step++) {
                double mid = (lo + hi) / 2;
                house19.setCashCost(mid);
                if (houseValue19.getAsDouble() / scale19 < targets19[k]) lo = mid; else hi = mid;
            }
            house19.setCashCost((lo + hi) / 2);
            bandValue19[k] = houseValue19.getAsDouble() / scale19;
            double tax19 = 40 * scale19;
            bandRebate19[k] = pe.rentalPropertyRebate(house19, tax19);
            check(String.format("a House worth $%,.0fk at founding prices: the rental property rebate, A x ($450,000 - B) / $100,000",
                    bandValue19[k]), bandRebate19[k], nrrp19.applyAsDouble(tax19), 1e-9);
        }
        house19.setCashCost(cashCost19);
        assertTrue("fixture: the three Houses fall under $350,000, between, and past $450,000",
                bandValue19[0] < 350 && bandValue19[1] > 350 && bandValue19[1] < 450 && bandValue19[2] > 450);
        assertTrue("...so the rebate is the whole of A, part of it, and nothing",
                Math.abs(bandRebate19[0] - Math.min(6.3 * scale19, .36 * 40 * scale19)) < 1e-9
                        && bandRebate19[1] > 0 && bandRebate19[1] < bandRebate19[0] && bandRebate19[2] == 0);
        double lrBefore19 = pb.nonMaterialCost(lowRise19) + lowRise19.getConstructionMaterials() * pb.getConstructionMaterialPrice();
        double houseBefore19 = pb.nonMaterialCost(house19) + house19.getConstructionMaterials() * pb.getConstructionMaterialPrice();
        double houseTax19 = pe.withBuildersTax(houseBefore19) - houseBefore19;
        check("a landlord's apartment building costs it its price before the tax", pe.ownersBuildCost(lowRise19, landlords19, lrBefore19), lrBefore19, 1e-9);
        check("...a House its price and the tax less the rebate on it",
                pe.ownersBuildCost(house19, landlords19, houseBefore19), houseBefore19 + houseTax19 - pe.rentalPropertyRebate(house19, houseTax19), 1e-6);
        check("...and the repairs on either the bill with all its tax: no rebate reaches a repair",
                pe.ownersRepairCost(lowRise19, landlords19, lrBefore19), pe.withBuildersTax(lrBefore19), 1e-9);
        // The rebate recorded on the work and its escalation, and struck at the next strike.
        double landCapitalBefore19 = landSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0);
        billable19 = billableFor19.applyAsDouble(units19);
        priced19.drawSiteMaterials(units19);
        priced19.settleSiteContracts(java.util.List.of(new BuildingsStacks.Due(
                new BuildingsStacks.Contract(landlords19, pe.taxRecoveredShare(landlords19, lowRise19, 100)), 900, units19, .3 * billable19)));
        double landCapitalAfter19 = landSector19.pending().capitalBySupplier.getOrDefault(builders19.key(), 0.0);
        check("the landlords' new apartments are recorded as bought from the builders, the work and its escalation, for the rebate",
                landCapitalAfter19 - landCapitalBefore19, 900 + .7 * billable19, 1e-9);
        double landRebate19 = 0;
        for (java.util.Map.Entry<String, Double> e : landSector19.pending().capitalBySupplier.entrySet()) {
            Sector supplier = priced19.getSectors().byKey(e.getKey());
            landRebate19 += e.getValue() * (supplier == null ? 0 : pe.getTaxPolicy().effectiveSalesRate(supplier));
        }
        assertTrue("fixture: the landlords have a rebate coming", landRebate19 > 0);
        month(priced19);
        check("the next strike pays the landlords the builders' rate on it, handed to them apart",
                landSector19.statement().capitalTaxCredit, landRebate19, 1e-9);
        check("...and their sales tax, on an exempt rent, is nothing: the rebate is not a tax on them",
                landSector19.statement().salesTax, 0, 1e-9);
        MoneyAudit.Result auditRebate19 = priced19.getLastMoneyAudit();
        assertTrue("...and the month closes the audit with the rebate in it",
                Math.abs(auditRebate19.residual) <= MoneyAudit.CENT || auditRebate19.relative() <= 1e-7);
        // An order booked with it.
        System.setOut(quiet);
        boolean orderedLow19, orderedHouse19;
        double houseShareAtOrder19;
        try {
            priced19.setCashForTest(priced19.getCash() + 1_000_000);
            orderedLow19 = priced19.buildFor(priced19.getSectorInvestor(landlords19), lowRise19, 1);
            Game.BuildQuote hq19 = priced19.quoteBuild(house19, 5);
            houseShareAtOrder19 = pe.taxRecoveredShare(landlords19, house19, hq19.total * pe.buildersSalesRate() / 5);
            orderedHouse19 = priced19.buildFor(priced19.getSectorInvestor(landlords19), house19, 5);
        } finally {
            System.setOut(out);
        }
        BuildingsStacks.Contract lowContract19 = null, houseContract19 = null;
        for (BuildingsStacks.Contract c : pb.getStack(lowRise19).getContracts()) if (landlords19.equals(c.payer)) lowContract19 = c;
        for (BuildingsStacks.Contract c : pb.getStack(house19).getContracts()) if (landlords19.equals(c.payer)) houseContract19 = c;
        assertTrue("fixture: the landlords ordered an apartment building and five Houses", orderedLow19 && orderedHouse19
                && lowContract19 != null && houseContract19 != null);
        System.out.printf("   a House's share of its tax back at the order: %.4f%n", houseShareAtOrder19);
        assertTrue("an apartment building's contract is booked to get all its tax back, the Houses' the share the rule gives them",
                lowContract19.getRecovered() == 1 && Math.abs(houseContract19.getRecovered() - houseShareAtOrder19) < 1e-12);

        // EVERY BUSINESS MAY BUILD AHEAD (BA1), below.
        buildAhead(root);

        // THE INVESTORS' COUNT OF BUILDING MATERIALS (MTI1), below.
        investorsCount(root);

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static Game groceryOrderCity() throws Exception {
        Game g = new Game(GameFiles.scratch("invest-grocery-crew"));
        HistoricalRecipeCheck.silent(() -> g.newGame(Founding.defaults().withUnfitted(true)));
        g.getLandManager().setOwnedSqFt(50_000_000);
        g.setCashForTest(Founding.WEALTHY_CASH);
        MaterialsCheck.handWorkers(g);
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate grocery = template(g, "Small Grocery Store");
        if (buildings.getStack(grocery) == null) buildings.addStack(grocery, 1, true);
        BuildingsStacks stack = buildings.getStack(grocery);
        stack.removeQuantity(stack.getQuantity());
        HistoricalRecipeCheck.allExcept(g, "B5");
        HistoricalRecipeCheck.at(g, ResearchCatalog.knownFrom("B5") - 1);
        HistoricalRecipeCheck.run(g);
        return g;
    }

    static void groceryOrderDebt() throws Exception {
        out.println("\n--- the debt test prices the crew of the grocery order (SCH1) ---");
        Game g = groceryOrderCity();
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate grocery = template(g, "Small Grocery Store");
        BuildingsStacks stack = buildings.getStack(grocery);
        EconomyManager economy = g.getEconomyManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        var retail = g.getSectors().retail();
        credit.setPrimeRate(.05);
        double[] wages = economy.getWageRates();
        int ordinary = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        wages[ordinary] = .50;
        wages[diploma] = 12;
        economy.updateWages(wages, new long[wages.length]);
        double eachWage = plans.order(grocery, 1).payroll();
        double oneMoreOrdinary = wages[diploma] - wages[ordinary];
        double payrollBetween = 2 * eachWage - oneMoreOrdinary / 2;
        buildings.setConstructionMaterials(10 * grocery.getConstructionMaterials());
        plans.setOrderWaitOutput(null);
        double cost = OrderSearchCheck.doorCost(g, grocery, 2);
        economy.setSectorCash(retail.key(), 10 * cost);
        double normal = credit.projectRate(retail.key(), 0);
        double prime = credit.getPrimeRate() + credit.getRecordSurcharge(retail.key());
        double primeBar = plans.interestHurdle(cost, prime);
        double normalBar = plans.interestHurdle(cost, normal);
        double coverage = retail.unitsOf(grocery);
        NewUnit unit = plans.newUnit(grocery, 1);
        long[] crew = StackCrew.opening(g, unit, 1);
        assertTrue("fixture: only scanners are absent, and a lone store asks for 26 ordinary and one diploma post",
                stack.getQuantity() == 0 && stack.getUnderConstruction() == 0 && unit.proposed() && unit.fitted().isEmpty()
                        && crew[ordinary] == 26 && crew[diploma] == 1);
        assertTrue("fixture: the till pays the entire order, and its rate gives a higher bar than prime",
                cost > 0 && primeBar > 0 && normalBar > primeBar + oneMoreOrdinary / 2);
        out.printf("  two stores cost %.3f, estimated separate crews %.3f, prime bar %.3f, till bar %.3f%n",
                cost, 2 * eachWage, primeBar, normalBar);

        BusinessInvestment.Decision decision = new BusinessInvestment.Decision(retail.key(), grocery, 2, "grocery crew", true);
        Game.Afford[] quote = new Game.Afford[1];
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision d, double cash, double each, Game.Afford found) {
                quote[0] = found;
            }
        });
        retail.setStoreSellPrice(retail.getFoodPrice() + (primeBar + payrollBetween) / (2 * coverage));
        double primeMargin = 2 * coverage * (retail.getStoreSellPrice() - retail.getFoodPrice());
        assertTrue("fixture: the quoted prime price leaves the isolated stores short at both counts",
                !plans.servicesItsOwnDebt(primeMargin / 2 - eachWage, OrderSearchCheck.doorCost(g, grocery, 1), prime)
                        && !plans.servicesItsOwnDebt(primeMargin - 2 * eachWage, cost, prime));
        OrderDoorCheck.consider(g, decision);
        assertTrue("the native refusal says the two stores would have carried their crew at prime",
                quote[0] != null && quote[0].quantity() == 0 && quote[0].atPrime());

        retail.setStoreSellPrice(retail.getFoodPrice() + (normalBar + payrollBetween) / (2 * coverage));
        double normalMargin = 2 * coverage * (retail.getStoreSellPrice() - retail.getFoodPrice());
        OrderDoorCheck.consider(g, decision);
        long bought = stack.getUnderConstruction();
        assertTrue("the native debt search and build recheck both pass the two stores at the till's rate",
                quote[0] != null && quote[0].quantity() == 2 && bought == 2);

        // Complete an actual order even if the debt gate refused it, to measure the crew independently of its quote.
        if (bought < 2) g.buildStack(grocery, 2 - bought, false);
        for (int month = 0; month < 24 && stack.getUnderConstruction() > 0; month++)
            HistoricalRecipeCheck.silent(() -> g.fitWhatFinished(buildings.advanceConstruction(1_000_000)));
        HistoricalRecipeCheck.run(g);
        long hands = stack.getTotalJobs(JobType.NO_DIPLOMA), graduates = stack.getTotalJobs(JobType.DIPLOMA);
        double payroll = 0;
        for (JobType job : JobType.values()) payroll += wages[job.ordinal()] * stack.getTotalJobs(job);
        assertTrue("two actual openings without scanners hire 53 ordinary and one diploma post",
                stack.getQuantity() == 2 && stack.getUnfitted("barcode-scanner") == 2 && hands == 53 && graduates == 1);
        check("the actual opening payroll replaces one diploma wage with one ordinary wage",
                payroll, 2 * eachWage - oneMoreOrdinary, 1e-9);
        assertTrue("the actual payroll clears both bars where two isolated crews fail",
                plans.servicesItsOwnDebt(primeMargin - payroll, cost, prime)
                        && plans.servicesItsOwnDebt(normalMargin - payroll, cost, normal)
                        && !plans.servicesItsOwnDebt(normalMargin - 2 * eachWage, cost, normal));
    }

    static void groceryOrderAgainstRefit() throws Exception {
        out.println("\n--- a grocery expansion competes with a refit on its whole quote (SCH1) ---");
        Game g = groceryOrderCity();
        HistoricalRecipeCheck.allExcept(g, "");
        HistoricalRecipeCheck.at(g, ResearchCatalog.knownFrom("B5"));
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate grocery = template(g, "Small Grocery Store");
        BuildingsTemplate convenience = template(g, "Convenience Store");
        BuildingsStacks store = buildings.getStack(grocery);
        BuildingsStacks refit = buildings.getStack(convenience);
        if (refit == null) {
            buildings.addStack(convenience, 1, true);
            refit = buildings.getStack(convenience);
        }
        Equipment scanner = convenience.getEquipment("barcode-scanner");
        refit.setUnfitted(scanner.getId(), 1);
        HistoricalRecipeCheck.run(g);
        var retail = g.getSectors().retail();
        EconomyManager economy = g.getEconomyManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        var credit = economy.getBusinessDebtManager();
        credit.setPrimeRate(.05);
        double[] wages = economy.getWageRates();
        java.util.Arrays.fill(wages, 0);
        int ordinary = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        EquipmentFit.Verdict best = null;
        for (double ordinaryWage = .04; ordinaryWage > .0001; ordinaryWage /= 2) {
            wages[ordinary] = ordinaryWage;
            wages[diploma] = ordinaryWage / 4;
            economy.updateWages(wages, new long[wages.length]);
            if (plans.newUnit(grocery, 1).fitted().contains(scanner.getId())
                    || plans.newUnit(grocery, 2).fitted().contains(scanner.getId())) continue;
            for (double price = .01; price < 1_000; price *= 1.1) {
                HistoricalRecipeCheck.priceForBothReaders(g, Good.MACHINERY, price);
                var verdict = EquipmentFit.verdict(g, refit, scanner);
                if (verdict.kind() == EquipmentFit.Kind.PAYS && verdict.equals(EquipmentFit.rank(g, retail).get(0))) {
                    best = verdict;
                    break;
                }
            }
            if (best != null) break;
        }
        boolean competes = best != null && best.kind() == EquipmentFit.Kind.PAYS
                && !plans.newUnit(grocery, 1).fitted().contains(scanner.getId())
                && !plans.newUnit(grocery, 2).fitted().contains(scanner.getId()) && best.equals(EquipmentFit.rank(g, retail).get(0));
        assertTrue("fixture: a convenience-store refit pays while both grocery openings leave off their scanners", competes);
        if (!competes) return;

        buildings.setConstructionMaterials(grocery.getConstructionMaterials());
        double costOne = OrderSearchCheck.doorCost(g, grocery, 1), costBoth = OrderSearchCheck.doorCost(g, grocery, 2);
        double refitScore = best.earningsOnCost();
        double onePayroll = plans.order(grocery, 1).payroll();
        double openingDifference = wages[ordinary] - wages[diploma];
        double threshold = refitScore * costBoth / 2 + onePayroll;
        double marginPerStore = threshold + openingDifference / 4;
        double coverage = retail.unitsOf(grocery);
        retail.setStoreSellPrice(retail.getFoodPrice() + marginPerStore / coverage);
        BusinessInvestment.Decision expansion = new BusinessInvestment.Decision(retail.key(), grocery, 2, "two groceries", true);
        double whole = plans.order(retail.key(), grocery, 2).profit();
        assertTrue("fixture: material shortfall makes the second store dearer and the refit lies between the exact and isolated returns",
                costBoth > 2 * costOne && (marginPerStore - onePayroll) / costOne > refitScore
                        && 2 * (marginPerStore - onePayroll) / costBoth > refitScore && whole / costBoth < refitScore);
        var choice = EquipmentFit.choose(g, retail, expansion);
        assertTrue("the real investment comparison chooses the refit when two groceries earn less on their whole cost",
                choice.template == convenience && choice.piece == scanner);
        retail.setStoreSellPrice(retail.getFoodPrice() + (threshold + openingDifference) / coverage);
        assertTrue("the same two-store decision wins once its full return passes the refit's return",
                EquipmentFit.choose(g, retail, expansion) == expansion);

        HistoricalRecipeCheck.silent(() -> g.buildStack(grocery, 2, false));
        for (int month = 0; month < 24 && store.getUnderConstruction() > 0; month++)
            HistoricalRecipeCheck.silent(() -> g.fitWhatFinished(buildings.advanceConstruction(1_000_000)));
        HistoricalRecipeCheck.run(g);
        long hands = store.getTotalJobs(JobType.NO_DIPLOMA), diplomas = store.getTotalJobs(JobType.DIPLOMA);
        assertTrue("the opened stores hire 53 ordinary and one diploma worker and reproduce the expansion's tested earnings",
                store.getQuantity() == 2 && store.getUnfitted(scanner.getId()) == 2 && hands == 53 && diplomas == 1
                        && Math.abs(whole - (2 * marginPerStore - hands * wages[ordinary] - diplomas * wages[diploma])) < 1e-9);
    }

    static void groceryOrderSearch() throws Exception {
        out.println("\n--- rounded grocery payroll can pass, fail, and pass again (SCH1) ---");
        Game g = groceryOrderCity();
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate grocery = template(g, "Small Grocery Store");
        BuildingsStacks stack = buildings.getStack(grocery);
        EconomyManager economy = g.getEconomyManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        var retail = g.getSectors().retail();
        int asked = 23;
        int ordinary = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        double[] wages = economy.getWageRates();
        java.util.Arrays.fill(wages, .50);
        wages[diploma] = 12;
        economy.updateWages(wages, new long[wages.length]);
        credit.setPrimeRate(.05);
        buildings.setConstructionMaterials(2 * asked * grocery.getConstructionMaterials());
        plans.setOrderWaitOutput(null);
        double unitCost = OrderSearchCheck.doorCost(g, grocery, 1);
        double cash = (asked + .5) * unitCost;
        economy.setSectorCash(retail.key(), cash);
        double rate = credit.projectRate(retail.key(), 0);
        double interest = plans.interestHurdle(unitCost, rate);
        NewUnit unit = plans.newUnit(grocery, 1);
        long[] oneCrew = RecipeChanges.crewAt(g, grocery, java.util.Map.of("barcode-scanner", 1L), 1, unit.recipeIds());
        double baseWages = java.util.Arrays.stream(oneCrew).sum() * wages[ordinary];
        double premium = wages[diploma] - wages[ordinary];
        double coverage = retail.unitsOf(grocery);
        retail.setStoreSellPrice(retail.getFoodPrice() + (interest + baseWages + .52 * premium) / coverage);
        double margin = coverage * (retail.getStoreSellPrice() - retail.getFoodPrice());

        java.util.List<Integer> passing = new java.util.ArrayList<>();
        boolean flat = unitCost > 0;
        for (int n = 1; n <= asked; n++) {
            long[] crew = RecipeChanges.crewAt(g, grocery, java.util.Map.of("barcode-scanner", (long) n), n, unit.recipeIds());
            double payroll = 0;
            for (JobType job : JobType.values()) payroll += crew[job.ordinal()] * wages[job.ordinal()];
            double cost = OrderSearchCheck.doorCost(g, grocery, n);
            flat &= Math.abs(cost / n - unitCost) < 1e-8 && cost <= cash;
            if (plans.servicesItsOwnDebt(n * margin - payroll, cost, rate)) passing.add(n);
        }
        assertTrue("fixture: all 23 stores are cash-funded at the same unit cost, with only scanners absent",
                flat && interest > 0 && unit.proposed() && unit.fitted().isEmpty() && grocery.getEquipment().size() == 1);
        assertTrue("the exhaustive payroll and interest calculation passes exactly 2, 4 and 6 stores",
                passing.equals(java.util.List.of(2, 4, 6)));
        BusinessInvestment.Decision decision = new BusinessInvestment.Decision(retail.key(), grocery, asked, "grocery crew", true);
        Game.Afford[] quote = new Game.Afford[1];
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision d, double till, double each, Game.Afford found) {
                quote[0] = found;
            }
        });
        double prime = credit.getPrimeRate() + credit.getRecordSurcharge(retail.key());
        double primeMargin = plans.interestHurdle(unitCost, prime) + baseWages + .52 * premium;
        long largeOrder = 4_097;
        credit.restoreCreditRecord(java.util.Map.of(), java.util.Map.of(retail.key(), 1));
        retail.setStoreSellPrice(retail.getFoodPrice() + primeMargin / coverage);
        OrderDoorCheck.consider(g, new BusinessInvestment.Decision(retail.key(), grocery, largeOrder, "grocery crew at prime", true));
        out.printf("  borrowing ban, %d requested, %d cash-funded, quote %s%n", largeOrder, asked, quote[0]);
        assertTrue("the refusal finds the intervening counts that carry at prime on a large banned order",
                quote[0] != null && quote[0].quantity() == 0 && quote[0].atPrime()
                        && quote[0].firstRate() == rate && stack.getUnderConstruction() == 0);
        credit.restoreCreditRecord(java.util.Map.of(), java.util.Map.of());
        retail.setStoreSellPrice(retail.getFoodPrice() + margin / coverage);
        double principal = credit.getPrincipal(retail.key());
        OrderDoorCheck.consider(g, decision);
        out.printf("  exhaustive passing counts %s, quote %s, ordered %d%n", passing, quote[0], stack.getUnderConstruction());
        int largest = passing.isEmpty() ? 0 : passing.get(passing.size() - 1);
        assertTrue("the native debt search and purchase take the largest passing count",
                quote[0] != null && quote[0].quantity() == largest && stack.getUnderConstruction() == largest);
        assertTrue("the accepted grocery order uses cash and never visits the bond desk",
                quote[0] != null && quote[0].deskCalls() == 0 && credit.getPrincipal(retail.key()) == principal);
    }

    static void groceryOrderRetry() throws Exception {
        Game g = groceryOrderCity();
        BuildingsTemplate grocery = template(g, "Small Grocery Store");
        EconomyManager economy = g.getEconomyManager();
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        var retail = g.getSectors().retail();
        String sector = retail.key();
        credit.setCapitalRule(0, false);
        g.getBuildingManager().setConstructionMaterials(12 * grocery.getConstructionMaterials());
        double two = g.doorPriceOf(grocery, 2), three = g.doorPriceOf(grocery, 3);
        economy.setSectorCash(sector, (two + three) / 2 - OrderDoorCheck.shopBrings(g, grocery));
        double principal = credit.getPrincipal(sector);
        retail.setStoreSellPrice(retail.getFoodPrice() + g.doorPriceOf(grocery, 6) / retail.unitsOf(grocery));
        Game.Afford[] quote = new Game.Afford[1];
        double[] till = new double[1];
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision d, double cash, double each, Game.Afford found) {
                quote[0] = found;
                till[0] = cash;
            }
        });
        OrderDoorCheck.consider(g, new BusinessInvestment.Decision(sector, grocery, 6, "grocery door retry", true));
        out.printf("  capital limit, till %.3f, two cost %.3f, three cost %.3f, %s%n", till[0], two, three, g.getLastInvestment(sector));
        assertTrue("fixture: six carry their interest, the till covers two but falls short of three, and loan room is zero",
                quote[0] != null && quote[0].quantity() == 6 && till[0] >= two && till[0] < three
                        && credit.capitalRoom(sector) == 0);
        assertTrue("the lender's refusal retries down to two stores and buys both from the till",
                g.getBuildingManager().getStack(grocery).getUnderConstruction() == 2
                        && Math.abs(till[0] - economy.getSectorCash(sector) - two) < 1e-9
                        && credit.getPrincipal(sector) == principal && !credit.wasProjectRefusedForCapital(sector));
    }

    /** The actual quote can fall below prime when lending relieves a concentrated book. */
    static void signedOrderRate(Path root) throws Exception {
        out.println("\n--- a project's signed concentration charge (SCH1) ---");
        Game g = orderBoundCity(root, "signed-order-rate");
        BuildingsTemplate store = template(g, "Small Grocery Store");
        String sector = store.getSector();
        Bank bank = g.getBank();
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int asked = Game.COUNTDOWN_SLICES + 4, last = asked - 1;
        g.getBuildingManager().addStack(store, 0, true);
        double cost = plans.getCostOf(store, asked);
        double exposure = 1_000 * cost;
        bank.setConcentration(java.util.Map.of(
                sector, new Bank.Exposure(exposure / 100, .004, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT),
                Sectors.RESTAURANTS, new Bank.Exposure(exposure, .004, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT),
                Sectors.CONSTRUCTION, new Bank.Exposure(exposure, .004, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT)));
        double policy = g.getDebtManager().getPolicyRate();
        double discount = bank.concentrationCharge(policy, Bank.PRIME_TERM_MONTHS, sector);
        credit.setConcentrationCharges(java.util.Map.of(sector, discount));
        credit.recordStatement(sector, 0, exposure);
        credit.setAssets(sector, exposure);
        credit.setProjectBudget(cost * 2);
        double bondFloor = g.getBondMarket().projectCouponFloor(sector);
        double prime = Math.min(bank.prime(policy), -discount + bondFloor / 2);
        credit.setPrimeRate(prime);
        double cash = cost * .5;
        g.getEconomyManager().setSectorCash(sector, cash - OrderDoorCheck.raise(g, sector, cost));
        plans.setOrderWaitOutput(() -> asked * (double) store.getConstructionPoints());

        double borrowed = plans.getCostOf(store, last) - cash;
        double rate = credit.projectRate(sector, borrowed);
        double lastBar = orderInterest(g, store, last, rate);
        double requestedBar = orderInterest(g, store, asked, credit.projectRate(sector, cost - cash));
        double primeBar = orderInterest(g, store, last, prime);
        double profit = (lastBar + Math.min(requestedBar, primeBar)) / 2;
        out.printf("  concentration %+.9f, prime %.9f, bond floor %.9f, last loan %.9f, profit %.9f, last/asked/prime hurdles %.9f / %.9f / %.9f%n",
                discount, prime, bondFloor, rate, profit, lastBar, requestedBar, primeBar);
        assertTrue("fixture: concentration prices a fundable zero-risk-spread order below its prime and above zero",
                discount < 0 && rate > 0 && rate < prime && credit.projectLoanRoom(sector, borrowed) >= borrowed
                        && BusinessDebtManager.expectedLossSpread(credit.leverageAfterProject(sector, borrowed)) == 0);
        assertTrue("fixture: the smaller order carries at its quote, and fails at prime while the requested order fails",
                lastBar < profit && profit < primeBar && profit < requestedBar);
        compareOrderBound(g, store, asked, last, profit, "signed-rate search");
    }

    /** Adding private orders to a rushed city site reads its actual overtime wait. */
    static void overtimeOrderWait(Path root) throws Exception {
        out.println("\n--- a private order joins a rushed city site (SCH1) ---");
        Game g = orderBoundCity(root, "overtime-order-wait");
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate store = template(g, "Small Grocery Store");
        BuildingsTemplate depot = template(g, "Construction Depot");
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int asked = Game.COUNTDOWN_SLICES + 4, last = asked - 1;
        double output = (asked + 2.0) * store.getConstructionPoints();
        plans.setOrderWaitOutput(() -> output);
        buildings.setSitesAtEveryPost(() -> .001);
        buildings.setBuildersCouldStaff((t, n) -> true);
        buildings.addStack(depot, 1, false);
        BuildingsStacks first = buildings.getStack(depot);
        first.setConstructionProgress(first.pointsOnSite() - 1);
        g.setCashForTest(Founding.WEALTHY_CASH);
        HistoricalRecipeCheck.silent(() -> g.buildStack(store, 1, false));
        String key = ConstructionControl.keyOf(store);
        boolean rushed = g.rushSite(key, true);
        BuildingsStacks site = buildings.getStack(store);
        site.setConstructionProgress(site.pointsOnSite() - 1);
        String sector = store.getSector();
        credit.recordStatement(sector, 0, 10 * plans.getCostOf(store, asked));
        credit.setPrimeRate(.20);
        credit.restoreCreditRecord(java.util.Map.of(), java.util.Map.of(sector, 1));
        double rate = credit.projectRate(sector, 0);
        g.getEconomyManager().setSectorCash(sector, 2 * plans.getCostOf(store, asked));

        double wait = plans.leadTime(store, last, output);
        double ordinary = last * (double) store.getConstructionPoints() / output;
        double lastBar = orderInterest(g, store, last, rate);
        double requestedBar = orderInterest(g, store, asked, rate);
        double formerBar = plans.interestHurdle(plans.getCostOf(store, last) * plans.waitCarry(rate, ordinary), rate) / last;
        double profit = (lastBar + Math.min(formerBar, requestedBar)) / 2;
        out.printf("  builders first %s, city site %s, rushed %s, %d stores wait %.9f months vs %.9f at all normal crews, profit %.9f, last/asked/old-floor hurdles %.9f / %.9f / %.9f%n",
                buildings.buildersOwnOnSite(), site.isCitysOwn(), rushed, last, wait, ordinary, profit, lastBar, requestedBar, formerBar);
        assertTrue("fixture: the builders go first and the rushed city site quotes less than all normal crews would need",
                rushed && site.isCitysOwn() && buildings.buildersOwnOnSite().contains(ConstructionControl.keyOf(depot))
                        && wait < ordinary);
        assertTrue("fixture: the smaller rushed order carries below the former wait floor, and the requested order fails",
                lastBar < profit && profit < formerBar && profit < requestedBar);
        compareOrderBound(g, store, asked, last, profit, "overtime search");
    }

    private static Game orderBoundCity(Path root, String name) {
        Game g = city(root, name);
        MaterialsCheck.handWorkers(g);
        BuildingManager buildings = g.getBuildingManager();
        buildings.setOutputAtEveryPost(() -> 0);
        buildings.setPriorityWork(() -> 0);
        buildings.setConstructionMaterials(1_000_000);
        return g;
    }

    private static double orderInterest(Game game, BuildingsTemplate template, int n, double rate) {
        BusinessInvestment plans = game.getBusinessInvestment();
        return plans.interestHurdle(OrderSearchCheck.doorCost(game, template, n) * plans.carryOf(template, n, rate), rate) / n;
    }

    private static void compareOrderBound(Game g, BuildingsTemplate store, int asked, int last,
                                          double profit, String label) throws Exception {
        BusinessInvestment plans = g.getBusinessInvestment();
        var retail = g.getSectors().retail();
        double payroll = plans.order(store, 1).payroll();
        double coverage = retail.unitsOf(store);
        retail.setStoreSellPrice(retail.getFoodPrice() + (profit + payroll) / coverage);
        double net = (retail.getStoreSellPrice() - retail.getFoodPrice()) * coverage - payroll;
        BusinessInvestment.Decision d = new BusinessInvestment.Decision(store.getSector(), store, asked, label, true);
        Game.Afford[] actual = new Game.Afford[1], countdown = new Game.Afford[1];
        double[] cash = new double[1];
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision decision, double till, double each, Game.Afford found) {
                cash[0] = till;
                actual[0] = found;
                countdown[0] = OrderSearchCheck.investedByCountNative(g, decision, till, n -> n * net);
            }
        });
        BuildingsStacks site = g.getBuildingManager().getStack(store);
        long before = site.getUnderConstruction();
        OrderDoorCheck.consider(g, d);
        long ordered = site.getUnderConstruction() - before;
        out.printf("  %s, till %.9f, countdown %s, exact %s, bought %d%n", label, cash[0], countdown[0], actual[0], ordered);
        assertTrue("fixture: fitted stores have fixed income and the independent countdown takes " + last,
                !g.foundedUnfitted() && Math.abs(plans.order(d.sector, store, last).profit() - last * net) < 1e-8
                        && countdown[0] != null && countdown[0].quantity() == last && !countdown[0].atPrime());
        assertTrue(label + " takes the exhaustive count, original rate and prime verdict",
                actual[0] != null && countdown[0] != null && actual[0].quantity() == countdown[0].quantity()
                        && actual[0].firstRate() == countdown[0].firstRate() && actual[0].atPrime() == countdown[0].atPrime()
                        && ordered == last);
    }

    /*
     * ON ITS WHOLE COST (0.7.113, batch I2b; Jerus's decisions A and A13,
     * "test every order on its whole cost, whoever pays"). Game.consider()
     * asked PROFIT_OVER_INTEREST times the interest on what an order would
     * borrow, so one its till paid for was asked nothing: on the playtest's
     * city a Diner losing $7k a month was built from the till at month 9.
     * The fixture is one Diner for the restaurants, its earnings set by the
     * check against the bar the model draws - PROFIT_OVER_INTEREST times a
     * month's interest at the real rate on its whole cost, at the rate the
     * order is judged at: the restaurants' own where the till pays
     * (BusinessDebtManager.projectRate() of nothing), the loan's on all of it
     * or a bond's blended with the bank's where one is cheaper and raises it
     * all (BondMarket.plan(), as Game.financeProject() asks it) - and asked
     * of consider()'s own search (Game.sliceFor()). Since BA1 the cost each bar
     * is struck on is grown over the order's wait, by the carry the model reads
     * (BusinessInvestment.carryOf(), at the rate the order is tested at): the
     * Diner opens after the builders reach it, and the interest is on the whole
     * of that. Every bar below is that bar, to the bit.
     */
    static void wholeCost(Path root) {
        System.out.println("\n--- an order is tested on its whole cost, whoever pays (0.7.113) ---");
        Game g = city(root, "wholecost");
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        String eat = Sectors.RESTAURANTS;
        BuildingsTemplate diner = template(g, "Diner");
        // A month played, the restaurants held out of it with two Diners' worth in their till: prime struck, and their
        // books read by the lender, so the till's rate is a sector's that owns something (a sector with nothing is
        // priced on the whole curve - BusinessDebtManager.pricingLeverage()).
        plans.holdSector(eat);
        g.getEconomyManager().setSectorCash(eat, 2 * plans.getCostOf(diner, 1));
        month(g);
        double cost = plans.getCostOf(diner, 1);
        BusinessInvestment.Decision one = new BusinessInvestment.Decision(eat, diner, 1, "the fixture's", true);
        // The wait (BA1): a fresh city has no builders' month to read, so every wait is endless and every carry infinite. The
        // sites are given a month a Diner takes a year of (leadTime() = points over output, nothing else on site), so the
        // carry is a finite one over 1 and every bar below is struck on it.
        plans.setOrderWaitOutput(() -> diner.getConstructionPoints() / 12.0);

        // The rate each way it could be paid for, as Slices.passes() reads it.
        double tillRate = credit.projectRate(eat, 0);
        double loanRate = credit.projectRate(eat, cost);
        BusinessDebtManager.Plan plan = g.getBondMarket().plan(eat, cost, loanRate, credit.projectLoanRoom(eat, cost),
                credit.projectBondRoom(eat, cost), cost, g.getMonth());
        double loanTested = plan != null && plan.hasBond() && plan.covers() ? plan.blendedRate() : loanRate;
        // ...on the cost grown over the order's wait since BA1 (THE INTEREST ON THE WAIT): the carry at the rate each is tested at, read as the model reads it.
        double tillCarry = plans.carryOf(diner, 1, tillRate), loanCarry = plans.carryOf(diner, 1, loanTested);
        double tillBar = cost * tillCarry * plans.realTestRate(tillRate) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST;
        double loanBar = cost * loanCarry * plans.realTestRate(loanTested) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST;
        System.out.printf("   a Diner: $%,.1fk; the till's rate %.4f%%, the loan's %.4f%% (tested %.4f%%); the bar $%,.4fk"
                + " a month from the till (carry %.6f), $%,.4fk on a loan (carry %.6f)%n", cost, tillRate * 100, loanRate * 100,
                loanTested * 100, tillBar, tillCarry, loanBar, loanCarry);
        assertTrue("fixture: prime is struck, the restaurants own their till, a Diner costs something, and both bars are above nothing",
                credit.getPrimeRate() > 0 && credit.quarterAssets(eat) > 0 && cost > 0 && tillBar > 0 && loanBar > 0);
        assertTrue("fixture: the wait is counted (BA1) - a Diner opens after a wait, so each bar is struck on a cost grown over it (carry over 1)",
                tillCarry > 1 && loanCarry > 1 && Double.isFinite(tillCarry) && Double.isFinite(loanCarry));
        assertTrue("fixture: the city is not under a borrowing ban for the restaurants", !credit.isBorrowingBlocked(eat));

        // Earning half the lower bar: something, but less than its interest on its whole cost either way.
        double thin = Math.min(tillBar, loanBar) / 2;
        double rich = 2 * cost;
        assertTrue("fixture: the rule until 0.7.112 asked nothing of it from a till holding twice its cost",
                plans.servicesItsOwnDebt(thin, Math.max(0, cost - rich), tillRate));
        Game.Afford fromTill = g.sliceFor(one, rich, thin);
        assertTrue("A CASH-RICH SECTOR'S ORDER THAT EARNS LESS THAN ITS INTEREST ON ITS WHOLE COST IS REFUSED",
                fromTill.quantity() == 0);
        Game.Afford onLoan = g.sliceFor(one, 0, thin);
        assertTrue("...and the same order on a loan is refused alike", onLoan.quantity() == 0);
        Game.Afford halfTill = g.sliceFor(one, cost / 2, thin);
        assertTrue("...and half from the till and half borrowed, alike", halfTill.quantity() == 0);

        // The bar itself, to the bit: at it the order is built, a hair under it not - the till's rate from the till...
        assertTrue("from the till, earning PROFIT_OVER_INTEREST times a month's interest at the real rate on its whole cost"
                + " builds it", g.sliceFor(one, rich, tillBar).quantity() == 1);
        assertTrue("...and a hair under that is refused", g.sliceFor(one, rich, Math.nextDown(tillBar)).quantity() == 0);
        // ...and the loan's - or the bond's - on a loan.
        assertTrue("on a loan, the same bar at the rate the loan is judged at builds it",
                g.sliceFor(one, 0, loanBar).quantity() == 1);
        assertTrue("...and a hair under that is refused", g.sliceFor(one, 0, Math.nextDown(loanBar)).quantity() == 0);
        // The rate at the whole order is what the refusal quotes.
        assertTrue("the refusal's rate is the one the whole order is judged at: the till's, then the loan's",
                fromTill.firstRate() == tillRate && onLoan.firstRate() == loanRate);

        // "At prime" reads the same whole cost: an order whose earnings would carry the interest at prime on half its
        // cost - what it would borrow - but not on all of it, would not have carried it at prime.
        double prime = credit.getPrimeRate() + credit.getRecordSurcharge(eat);
        double primeCarry = plans.carryOf(diner, 1, prime);
        double primeOnAll = cost * primeCarry * plans.realTestRate(prime) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST;
        double primeOnHalf = (cost / 2) * primeCarry * plans.realTestRate(prime) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST;
        double between = (primeOnHalf + primeOnAll) / 2;
        Game.Afford half = g.sliceFor(one, cost / 2, between);
        assertTrue("fixture: those earnings fail the order's own bar (half from the till)", half.quantity() == 0
                && between < Math.min(tillBar, loanBar));
        assertTrue("\"AT PRIME\" FOLLOWS THE WHOLE COST: earnings that would carry prime's interest on what it borrows,"
                + " but not on all it costs, are not refused at prime", !half.atPrime());
        // ...and refused at prime where they would carry it on the whole cost at prime but not at the sector's own rate:
        // a sector that owns nothing yet, whose loan of a Boutique's cost is priced past prime (leverage one).
        String lux = Sectors.LUXURY_RETAIL;
        BuildingsTemplate boutique = template(g, "Boutique");
        double bCost = plans.getCostOf(boutique, 1), bRate = credit.projectRate(lux, bCost);
        double bPrime = credit.getPrimeRate() + credit.getRecordSurcharge(lux);
        double bOverPrime = (bCost * plans.carryOf(boutique, 1, bPrime) * plans.realTestRate(bPrime) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST
                + bCost * plans.carryOf(boutique, 1, bRate) * plans.realTestRate(bRate) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST) / 2;
        Game.Afford priced = g.sliceFor(new BusinessInvestment.Decision(lux, boutique, 1, "the fixture's", true), 0, bOverPrime);
        System.out.printf("   a Boutique: $%,.1fk on a loan at %.4f%%, prime and the record %.4f%%%n", bCost, bRate * 100, bPrime * 100);
        assertTrue("fixture: the luxury shops own nothing, so their loan is priced past prime", credit.quarterAssets(lux) <= 0
                && bRate > bPrime);
        assertTrue("...and earnings over prime's bar on the whole cost, under the order's, are refused at prime",
                priced.quantity() == 0 && priced.atPrime());

        // An order of three with the till paying for one: each slice on its whole cost, the largest that carries it kept.
        BusinessInvestment.Decision three = new BusinessInvestment.Decision(eat, diner, 3, "the fixture's", true);
        double cost3 = plans.getCostOf(diner, 3);
        double rate3 = credit.projectRate(eat, cost3 - cost);
        BusinessDebtManager.Plan plan3 = g.getBondMarket().plan(eat, cost3 - cost, rate3, credit.projectLoanRoom(eat, cost3 - cost),
                credit.projectBondRoom(eat, cost3 - cost), cost3 - cost, g.getMonth());
        double tested3 = plan3 != null && plan3.hasBond() && plan3.covers() ? plan3.blendedRate() : rate3;
        // ...a part in a billion over, so three of them are not a hair under it in a double.
        double bar3 = cost3 * plans.carryOf(diner, 3, tested3) * plans.realTestRate(tested3) / 12 * BusinessInvestment.PROFIT_OVER_INTEREST / 3 * (1 + 1e-9);
        assertTrue("an order of three, the till paying for one, earning each its share of the bar on all three's cost is"
                + " built whole", g.sliceFor(three, cost, bar3).quantity() == 3);
        Game.Afford thinThree = g.sliceFor(three, cost, thin);
        assertTrue("...and earning half the lower bar, none of it - the slice the till pays for included",
                thinThree.quantity() == 0);
    }

    /* =====================================================================
       EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02)

       Jerus, 2026-11-01: "why bounded? why not let contracts flow? market
       after is efficient, too much and contracts get expensive thus business
       stop trying to place orders until contracts arent so expensive". The
       one-order-on-site cap (MAX_CONCURRENT_ORDERS), the twelve months an
       order could take (MAX_ORDER_MONTHS) and the landlords' months of work
       are gone; what rations the queue is the price of a point (FC1, each
       building of an order priced on the queue the ones before it leave) and
       the interest on the wait (a cost grown over the months until the order
       opens). Each planner counts its own buildings on site as supply, so a
       shortage an order on site answers is not ordered again.

       Every fixture below causes its condition: the shortage is set by the
       check, the order on site is added by the check, and the figures asked
       are the model's constants and the model's own functions.
       ===================================================================== */

    static void buildAhead(Path root) {
        shopsOnSite(root);
        sizeAndHorizon(root);
        waitCarries();
        theWaitCounts(root);
        postsOnSite(root);
        howOftenInARun(root);
    }

    /** A fixture's site taken off the queue: its buildings under construction and their progress both nothing (the order is gone, as if cancelled). */
    static void clearSite(BuildingManager bm, BuildingsTemplate t) {
        BuildingsStacks s = bm.getStack(t);
        if (s == null) return;
        s.setUnderConstruction(0);
        s.setConstructionProgress(0);
    }

    /* ----- (a) a sector with its own order on site orders again, and counts it as supply ----- */

    static void shopsOnSite(Path root) {
        System.out.println("\n--- every business may build ahead: an order on site does not stop the next, and counts as supply (BA1) ---");
        Game g = city(root, "ahead-shops");
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate store = template(g, "Convenience Store");
        bm.addStack(store, 2, true);
        month(g);
        BusinessInvestment plans = new BusinessInvestment(bm, g.getEconomyManager());
        plans.setLandAvailable(1e12, 0);
        ham.citybuildersim.sectors.Retail shops = g.getSectors().retail();
        // The city staffs a shop and the builders have their crews (as section 4 gives them), the shelf's households want 3,000 baskets.
        PopulationManager hands = g.getPopulationManager();
        hands.restoreWorkforce(5_000);
        hands.restoreSkilledHeads(new double[] { 0, 2_000, 0, 0 });
        double[] full = new double[11];
        java.util.Arrays.fill(full, 1.0);
        Sector builders = g.getSectors().construction();
        builders.updateJobFillRate(full);
        builders.updateWages(g.getEconomyManager().getWageRates(), builders.postsPerTier());
        shops.updateJobFillRate(full);
        shops.updateWages(g.getEconomyManager().getWageRates(), shops.postsPerTier());
        shops.setEnergyRatio(1);
        shops.setWaterRatio(1);
        shops.setRoadRatio(1);
        shops.setHealthRatio(1);
        Household cell = g.getHouseholdBalance().cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        cell.households = 3000;
        cell.need = 1;
        cell.foodMoney = 100 * shops.getFloorPrice();
        shops.setPopulation(3000);
        assertTrue("fixture: the builders have a month for the sites, and the city could staff a store", g.getBuildingOutputAtEveryPost() > 0
                && shops.staffing(store, 1).passes());

        BusinessInvestment.Decision empty = shops.plan(plans, g);
        System.out.println("   " + empty.reason + " -> " + empty.quantity + " x " + (empty.template == null ? "none" : empty.template.getName()));
        assertTrue("fixture: the shops are short by several stores, with nothing of theirs on site: they order", empty.build
                && empty.quantity >= 3 && bm.getUnderConstructionBySector(shops.key()) == 0);
        BuildingsTemplate ordered = empty.template;
        long wanted = empty.quantity;

        // Two short of what the shortage needs are on site (one short is covered by the margin the plan sizes with): the next order
        // is the ones that are missing.
        bm.addStack(ordered, wanted - 2, false);
        BusinessInvestment.Decision more = shops.plan(plans, g);
        System.out.println("   " + (wanted - 2) + " on site: " + more.reason + " -> " + more.quantity);
        assertTrue("A SECTOR SHORT OF CAPACITY WITH ITS OWN ORDER ON SITE ORDERS AGAIN (the cap held it to one: \"already building\")",
                more.build && bm.getUnderConstructionBySector(shops.key()) >= 1 && !"already building".equals(more.reason));
        assertTrue("...the stores on site counted as baskets to come: only what is still missing is ordered, not the whole shortage again",
                more.quantity >= 1 && more.quantity < wanted);

        // The whole shortage is on site: nothing more to order.
        bm.addStack(ordered, 2, false);
        BusinessInvestment.Decision covered = shops.plan(plans, g);
        System.out.println("   " + wanted + " on site: " + covered.reason);
        assertTrue("A SECTOR WHOSE ORDER ON SITE COVERS THE SHORTAGE DOES NOT ORDER AGAIN, with the order on site",
                !covered.build && bm.getUnderConstructionBySector(shops.key()) >= 1);
        assertTrue("...the shops' own coverage on site is what holds it (Retail.storeCoverageOnSite())",
                shops.storeCoverageOnSite() == wanted * (double) ordered.getCoverage());

        // The kitchens count the tables on site the same way (Restaurants.seatsOnSite()); seats() itself stays what stands.
        ham.citybuildersim.sectors.Restaurants kitchens = g.getSectors().restaurants();
        BuildingsTemplate diner = template(g, "Diner");
        long standing = kitchens.seats();
        assertTrue("fixture: no kitchen on site", kitchens.seatsOnSite() == 0);
        bm.addStack(diner, 3, false);
        assertTrue("the kitchens' seats on site are the Diners' under construction: three Diners' tables, and the seats standing unchanged",
                kitchens.seatsOnSite() == Math.round(3 * (double) diner.getCoverage()) && kitchens.seats() == standing
                        && kitchens.seatsOnSite() > 0);
    }

    /* ----- (b) the order's size and (c) the horizon ----- */

    static void sizeAndHorizon(Path root) {
        System.out.println("\n--- an order is the gap and the plots; the horizon grows with the lead (BA1) ---");
        BuildingManager lots = new BuildingManager();
        lots.initializeTemplates();
        EconomyManager lotsEm = new EconomyManager(lots);
        BusinessInvestment bi = new BusinessInvestment(lots, lotsEm);
        bi.setLandAvailable(1e12, 0);
        BuildingsTemplate store = lots.getTemplateByName("Convenience Store");
        double cap = store.getCoverage();

        // b. a shortfall that needs 600 stores is 600, not what a wait would have cut it to; one under it is 599; floored at one; cut by the plots.
        assertTrue("fixture: the ground holds a thousand stores", bi.plotsAvailableFor(store) >= 1_000);
        check("a shortfall that needs 600 stores is 600", bi.orderSize(600 * cap, cap, store), 600);
        check("...one baskets under 600 stores' is still 600 (rounded up)", bi.orderSize(599 * cap + 1, cap, store), 600);
        check("...and 599 stores' exactly is 599", bi.orderSize(599 * cap, cap, store), 599);
        bi.setOrderWaitOutput(() -> 1.0);
        assertTrue("fixture: at a point of site output a store waits for years", bi.leadTime(store, 600, 1.0) > 10 * AutoBuilder.ORDER_MONTHS);
        check("...whatever the wait: 600 stores' shortfall, its wait years long, is 600 (the cut that read the wait is gone)",
                bi.orderSize(600 * cap, cap, store), 600);
        bi.setOrderWaitOutput(null);
        check("a gap of nothing orders one: floored at one", bi.orderSize(0, cap, store), 1);
        check("...a negative gap, one", bi.orderSize(-1_000, cap, store), 1);
        check("...a building that holds nothing to count, one", bi.orderSize(600 * cap, 0, store), 1);
        bi.setLandAvailable(store.getLandSqFt() * 7, 0);
        check("the ground for seven stores caps the order at seven", bi.orderSize(600 * cap, cap, store), 7);
        check("...and the gap's own when it is under the plots", bi.orderSize(3 * cap, cap, store), 3);
        bi.setLandAvailable(0, 0);
        check("...and no ground, no order", bi.orderSize(600 * cap, cap, store), 0);

        // c. the horizon.
        double more = BusinessInvestment.HORIZON_MOST, least = BusinessInvestment.PLANNING_HORIZON;
        assertTrue("fixture: the horizon starts at six months and goes no further than twelve", least == 6 && more == 12);
        check("horizonFor(0) is the least, PLANNING_HORIZON", BusinessInvestment.horizonFor(0), least);
        check("...(3), the least too", BusinessInvestment.horizonFor(3), least);
        check("...(6), the least where it ends", BusinessInvestment.horizonFor(6), least);
        check("...(9), the lead itself", BusinessInvestment.horizonFor(9), 9);
        check("...(12), the lead itself and the most", BusinessInvestment.horizonFor(12), more);
        check("...(20), never past HORIZON_MOST", BusinessInvestment.horizonFor(20), more);
        check("...a lead that is not a number, HORIZON_MOST", BusinessInvestment.horizonFor(Double.NaN), more);
        check("...an endless lead, HORIZON_MOST", BusinessInvestment.horizonFor(Double.POSITIVE_INFINITY), more);
        check("...the longest wait Double.MAX_VALUE reads (no builders at all), HORIZON_MOST", BusinessInvestment.horizonFor(Double.MAX_VALUE), more);
        check("...a lead under nothing, the least", BusinessInvestment.horizonFor(-5), least);
        double worst = 0, last = -1;
        boolean rises = true;
        for (int i = 0; i <= 400; i++) {
            double lead = i * .25;
            double back = BusinessInvestment.leadFor(lead + BusinessInvestment.horizonFor(lead));
            worst = Math.max(worst, Math.abs(back - lead));
            rises &= lead + BusinessInvestment.horizonFor(lead) > last;
            last = lead + BusinessInvestment.horizonFor(lead);
        }
        assertTrue("leadFor(lead + horizonFor(lead)) is the lead, within 1e-9, for leads from 0 to 100 by a quarter month (worst " + worst + ")", worst <= 1e-9);
        assertTrue("...because lead + horizonFor(lead) rises strictly with the lead, so the sum says its lead", rises);
        check("leadFor() of the least, six months, is no lead", BusinessInvestment.leadFor(least), 0);
        check("...of anything under it, none", BusinessInvestment.leadFor(2), 0);

        // BuildAdvice.opening(): the months are the lead and the horizon for that lead, the lead not clamped to twelve (it was).
        Game g = city(root, "ahead-opening");
        BusinessInvestment gb = g.getBusinessInvestment();
        BuildAdvice.Ahead thirty = BuildAdvice.opening(g, 30);
        check("a building that opens in 30 months is sized to 30 + HORIZON_MOST months (the lead was clamped to twelve until BA1)",
                thirty.months(), 30 + more);
        check("...its growth the businesses' growthFactor() over them", thirty.k(), gb.growthFactor(30 + more), 1e-12);
        check("one that opens in 9: 9 + 9", BuildAdvice.opening(g, 9).months(), 18);
        check("...in 3: 3 + the least", BuildAdvice.opening(g, 3).months(), 3 + least);
        check("...in 0: the least", BuildAdvice.opening(g, 0).months(), least);
        check("...a stalled one (NaN) counts as none: the least", BuildAdvice.opening(g, Double.NaN).months(), least);
        check("...the order that opens in a year and a half is sized for the demand a year after it opens, not six months",
                BuildAdvice.opening(g, 18).months(), 18 + more);
    }

    /* ----- (d) the interest on the wait ----- */

    static void waitCarries() {
        System.out.println("\n--- the interest on the wait: a cost grown over the months until the order opens (BA1) ---");
        BuildingManager lots = new BuildingManager();
        lots.initializeTemplates();
        EconomyManager lotsEm = new EconomyManager(lots);
        BusinessInvestment bi = new BusinessInvestment(lots, lotsEm);
        bi.setLandAvailable(1e12, 0);
        BuildingsTemplate store = lots.getTemplateByName("Convenience Store");

        // waitCarry(): exactly 1 for no wait, for a wait that is no number, and for a real rate at or under nothing.
        double rate = .09;
        assertTrue("exactly 1 at no wait", Double.doubleToLongBits(bi.waitCarry(rate, 0)) == Double.doubleToLongBits(1.0));
        assertTrue("...for a wait under nothing", Double.doubleToLongBits(bi.waitCarry(rate, -3)) == Double.doubleToLongBits(1.0));
        assertTrue("...for a wait that is not a number", Double.doubleToLongBits(bi.waitCarry(rate, Double.NaN)) == Double.doubleToLongBits(1.0));
        assertTrue("...for a rate of nothing, however long the wait", Double.doubleToLongBits(bi.waitCarry(0, 40)) == Double.doubleToLongBits(1.0));
        assertTrue("...for a rate under nothing", Double.doubleToLongBits(bi.waitCarry(-.02, 40)) == Double.doubleToLongBits(1.0));
        // (1 + i)^W otherwise, i the real test rate over twelve.
        check("a year's wait at 9% with no inflation expected: (1 + .09 / 12)^12", bi.waitCarry(rate, 12), Math.pow(1 + .09 / 12, 12), 1e-12);
        check("...a wait of 30 months", bi.waitCarry(rate, 30), Math.pow(1 + .09 / 12, 30), 1e-12);
        check("...half a month, a fraction of a month's interest", bi.waitCarry(rate, .5), Math.pow(1 + .09 / 12, .5), 1e-12);
        bi.setExpectedInflation(.05);
        check("with 5% inflation expected the rate it grows at is the real one, 4%: (1 + .04 / 12)^12", bi.waitCarry(rate, 12),
                Math.pow(1 + (.09 - .05) / 12, 12), 1e-12);
        bi.setExpectedInflation(.2);
        check("...and never under REAL_HURDLE_FLOOR of the rate, however much is expected: (1 + .09 x .25 / 12)^12", bi.waitCarry(rate, 12),
                Math.pow(1 + .09 * BusinessInvestment.REAL_HURDLE_FLOOR / 12, 12), 1e-12);
        bi.setExpectedInflation(0);
        assertTrue("infinite for a wait that never ends: Double.MAX_VALUE, which leadTime() reads for no builders", bi.waitCarry(rate, Double.MAX_VALUE)
                == Double.POSITIVE_INFINITY);
        assertTrue("...and for an infinite one", bi.waitCarry(rate, Double.POSITIVE_INFINITY) == Double.POSITIVE_INFINITY);
        boolean rising = true;
        double before = 1;
        for (int w = 1; w <= 120; w++) {
            double c = bi.waitCarry(rate, w);
            rising &= c > before;
            before = c;
        }
        assertTrue("it rises with every month of wait, from 1", rising);

        // carryOf(): 1 with no output handed in, for no template and for fewer than one; the carry of the whole wait otherwise.
        check("with no output supplier a bare fixture's carry is exactly 1", bi.carryOf(store, 5, rate), 1);
        bi.setOrderWaitOutput(() -> 100.0);
        check("with one, 5 stores' carry is waitCarry() over leadTime() at that output", bi.carryOf(store, 5, rate),
                bi.waitCarry(rate, bi.leadTime(store, 5, 100.0)), 0);
        assertTrue("...above 1, a store waiting for the builders", bi.carryOf(store, 5, rate) > 1);
        check("...1 for no template", bi.carryOf(null, 5, rate), 1);
        check("...1 for fewer than one", bi.carryOf(store, 0, rate), 1);
        bi.setOrderWaitOutput(() -> 0.0);
        assertTrue("with the builders giving the sites nothing the wait never ends and the carry is infinite",
                bi.carryOf(store, 1, rate) == Double.POSITIVE_INFINITY);
        bi.setOrderWaitOutput(null);
        check("...and 1 again once no output is handed in", bi.carryOf(store, 1, rate), 1);

        // ...and rises with the order on a city with a queue: the proof of THE WAIT GROWS WITH THE ORDER, asked.
        BuildingsTemplate university = lots.getTemplateByName("University");
        lots.addStack(university, 25, false);
        lots.addStack(lots.getTemplateByName("House"), 300, false);
        bi.setOrderWaitOutput(() -> 5_000.0);
        double prev = 1, first = bi.carryOf(store, 1, rate), lastC = first;
        boolean nonDecreasing = true, atLeastOne = true, someRise = false;
        for (int n = 1; n <= 200; n++) {
            double c = bi.carryOf(store, n, rate);
            nonDecreasing &= c >= prev;
            atLeastOne &= c >= 1;
            someRise |= c > prev && n > 1;
            prev = c;
            lastC = c;
        }
        System.out.printf("   with 25 universities and 300 Houses on site, 5,000 points a month: 1 store carries %.6f, 200 stores %.6f%n", first, lastC);
        assertTrue("fixture: the carry is a finite one over 1 for a single store behind a queue", first > 1 && Double.isFinite(first));
        assertTrue("carryOf() is never under 1 and never falls as the order grows, from 1 to 200 stores", atLeastOne && nonDecreasing);
        assertTrue("...and does rise: 200 stores wait longer than one", someRise && lastC > first);
    }

    /* ----- (e) the wait counts ----- */

    static void theWaitCounts(Path root) {
        System.out.println("\n--- the wait counts: an order that carries its interest as though it opened tomorrow does not when the queue is long (BA1) ---");
        Game g = city(root, "ahead-wait");
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        BuildingManager bm = g.getBuildingManager();
        String eat = Sectors.RESTAURANTS;
        BuildingsTemplate diner = template(g, "Diner");
        plans.holdSector(eat);
        double price = plans.getCostOf(diner, 1);
        g.getEconomyManager().setSectorCash(eat, 2 * price);
        month(g);
        double cost = plans.getCostOf(diner, 1);
        double rich = 2 * cost;
        BusinessInvestment.Decision one = new BusinessInvestment.Decision(eat, diner, 1, "the fixture's", true);
        double rate = credit.projectRate(eat, 0);
        // The sites get a month of 1,000 points; nothing on site, a Diner opens when its own points are done; behind forty
        // universities it opens when the builders reach it.
        double sites = 1_000;
        plans.setOrderWaitOutput(() -> sites);
        double shortWait = plans.leadTime(diner, 1, sites);
        double shortCarry = plans.carryOf(diner, 1, rate);
        BuildingsTemplate university = template(g, "University");
        bm.addStack(university, 40, false);
        double longWait = plans.leadTime(diner, 1, sites);
        double longCarry = plans.carryOf(diner, 1, rate);
        double costQueued = plans.getCostOf(diner, 1);
        System.out.printf("   a Diner waits %.2f months with nothing on site (carry %.6f) and %.1f behind 40 universities (carry %.6f)%n",
                shortWait, shortCarry, longWait, longCarry);
        assertTrue("fixture: the queue lengthens the Diner's wait, and so its carry, and a Diner costs the same on it",
                longWait > shortWait && longCarry > shortCarry && shortCarry >= 1 && Double.isFinite(longCarry) && costQueued == cost);
        double noWait = plans.interestHurdle(cost, rate);
        double barShort = plans.interestHurdle(cost * shortCarry, rate), barLong = plans.interestHurdle(cost * longCarry, rate);
        double earns = (barShort + barLong) / 2;
        assertTrue("fixture: it earns more than the interest on its cost as though it opened tomorrow (the test before the wait counted), under the interest on the cost grown over the long wait",
                earns > noWait && earns < barLong && earns >= barShort);
        assertTrue("it passes servicesItsOwnDebt() on its whole cost at carry 1", plans.servicesItsOwnDebt(earns, cost, rate));
        Game.InterestTest queued = g.interestTest(eat, diner, 1, earns, cost);
        assertTrue("fixture: the till pays it all and the restaurants are not under a ban", queued.on() == cost && !queued.banned());
        assertTrue("...but behind the queue its interest test does not carry: the carry is the long wait's and the cost is grown by it",
                queued.carry() == longCarry && !queued.carries() && queued.needs() > earns);
        assertTrue("...and consider()'s own search refuses the same order", g.sliceFor(one, rich, earns).quantity() == 0);
        // The queue gone: the same order, the same earnings.
        clearSite(bm, university);
        assertTrue("fixture: the universities' site is cleared", bm.getStack(university).getUnderConstruction() == 0);
        Game.InterestTest cleared = g.interestTest(eat, diner, 1, earns, cost);
        assertTrue("with the queue gone the wait is the Diner's own and the same order carries its interest",
                cleared.carry() == shortCarry && cleared.carries() && cleared.needs() <= earns);
        assertTrue("...and consider()'s search builds it", g.sliceFor(one, rich, earns).quantity() == 1);
    }

    /* ----- (f) the sector's own posts on site are spoken for ----- */

    static void postsOnSite(Path root) {
        System.out.println("\n--- the posts of a sector's own buildings on site are spoken for: staffing counts them (BA1) ---");
        Game g = city(root, "ahead-posts");
        BuildingManager bm = g.getBuildingManager();
        ham.citybuildersim.sectors.Retail shops = g.getSectors().retail();
        BuildingsTemplate store = template(g, "Convenience Store");
        PopulationManager people = g.getPopulationManager();
        month(g);
        // GW1: the gate counts a year's draw (Sector.GATE_DRAW_MONTHS), which would pass a second store on the arrivals a year brings; a city
        // with no room draws nobody, so what a store on site changes, who is spare, is the whole of the test. Months are played until the
        // city reads no room (WantedPostsCheck.noRoom()'s loop, which is on that harness's own print streams).
        for (int months = 0; months < 6 && g.getMigration().getLastCrowding() > 0; months++) month(g);
        assertTrue("fixture: the city has no room (crowding 0), so migration brings nobody for the gate's year and the draw is nothing",
                g.getMigration().getLastCrowding() == 0);
        // Workers for one store and not two: three spare unskilled hands against a store's two posts, four with a diploma against its three.
        long none = (long) Math.ceil(people.staffablePostsByBand()[WageBand.NONE.ordinal()]);
        long diploma = (long) Math.ceil(people.staffablePostsByBand()[WageBand.DIPLOMA.ordinal()]);
        people.restoreSkilledHeads(new double[] { 0, diploma + 4, 0, 0 });
        people.restoreWorkforce(none + diploma + 3 + 4 + 100);
        double[] spare = shops.staffing(store, 1).spare();
        for (int pass = 0; pass < 3; pass++) {
            long adjust = Math.round(3 - spare[WageBand.NONE.ordinal()]);
            people.restoreWorkforce(people.getWorkforce() + adjust);
            spare = shops.staffing(store, 1).spare();
        }
        System.out.printf("   spare unskilled %.1f (a store's posts: %.0f), with a diploma %.1f (%.0f)%n", spare[WageBand.NONE.ordinal()],
                (double) store.getJobs(JobType.NO_DIPLOMA), spare[WageBand.DIPLOMA.ordinal()], (double) store.getJobs(JobType.DIPLOMA));
        assertTrue("fixture: the city's spare workers are enough for one store's posts and not for two's, in both bands it uses",
                spare[WageBand.NONE.ordinal()] >= store.getJobs(JobType.NO_DIPLOMA)
                        && spare[WageBand.NONE.ordinal()] < 2 * store.getJobs(JobType.NO_DIPLOMA)
                        && spare[WageBand.DIPLOMA.ordinal()] >= store.getJobs(JobType.DIPLOMA)
                        && spare[WageBand.DIPLOMA.ordinal()] < 2 * store.getJobs(JobType.DIPLOMA));
        assertTrue("fixture: nothing of the shops' is on site", bm.getUnderConstructionBySector(shops.key()) == 0);
        assertTrue("with nothing of its own on site, a store passes the staffing test", shops.staffing(store, 1).passes());
        // Another sector's building on site is not the shops' to staff.
        bm.addStack(template(g, "Diner"), 1, false);
        assertTrue("...a Diner on site (another sector's) does not touch the shops' test", shops.staffing(store, 1).passes());
        // One store on site: its posts are spoken for, and the second fails.
        bm.addStack(store, 1, false);
        Sector.Staffing second = shops.staffing(store, 1);
        double[] afterOne = second.spare();
        assertTrue("with a store of its own on site, the workers it will need are not spare: the second store fails the test", !second.passes());
        // The diploma band's spare falls by the store's diploma posts; the unskilled band's by its own posts and by the diploma
        // posts too, since the workers a diploma post takes are the ones that would have come down the ladder to fill an unskilled one.
        assertTrue("...by the posts on site, band by band: the diploma band's spare falls by a store's diploma posts, the unskilled band's by its own and what came down to it",
                Math.abs(spare[WageBand.DIPLOMA.ordinal()] - afterOne[WageBand.DIPLOMA.ordinal()] - store.getJobs(JobType.DIPLOMA)) < 1e-9
                        && Math.abs(spare[WageBand.NONE.ordinal()] - afterOne[WageBand.NONE.ordinal()]
                        - store.getJobs(JobType.NO_DIPLOMA) - store.getJobs(JobType.DIPLOMA)) < 1e-9);
        assertTrue("...the posts the sector has on site, BuildingManager.postsOnSite(), are the store's, job by job",
                bm.postsOnSite(shops.key(), JobType.NO_DIPLOMA) == store.getJobs(JobType.NO_DIPLOMA)
                        && bm.postsOnSite(shops.key(), JobType.DIPLOMA) == store.getJobs(JobType.DIPLOMA));
        // Cancelled, it is spare again.
        clearSite(bm, store);
        assertTrue("fixture: the store's site is cleared", bm.getUnderConstructionBySector(shops.key()) == 0);
        assertTrue("with the order gone the posts are not spoken for and the store passes again", shops.staffing(store, 1).passes());
    }

    /* ----- (h) how often it happens in a real run ----- */

    /** Months the playtest's city is played with every order watched. */
    static final int AHEAD_MONTHS = 360;

    static final class AheadWatch implements BusinessInvestment.OrderWatch {
        final Game g;
        int judged, cleared, clearedAhead, overAsked;
        long largestCleared;
        String largestSector = "";
        final java.util.Set<Integer> monthsJudged = new java.util.TreeSet<>(), monthsDear = new java.util.TreeSet<>();
        final java.util.Map<String, Integer> aheadBySector = new java.util.TreeMap<>();

        AheadWatch(Game g) { this.g = g; }

        void saw(String sector, long quantity, long built, boolean mortgage) {
            judged++;
            int month = g.getMonth();
            monthsJudged.add(month);
            if (g.getBuildingManager().scarcityPremium() > 0) monthsDear.add(month);
            if (built > quantity) overAsked++;
            if (built < 1) return;
            cleared++;
            if (built > largestCleared) {
                largestCleared = built;
                largestSector = sector + (mortgage ? " (mortgage)" : "");
            }
            if (g.getBuildingManager().getUnderConstructionBySector(sector) >= 1) {
                clearedAhead++;
                aheadBySector.merge(sector, 1, Integer::sum);
            }
        }

        @Override
        public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford found) {
            saw(d.sector, d.quantity, found.quantity(), false);
        }

        @Override
        public void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, double cash, double noiPerUnit,
                              double annualRate, Mortgage.Decision found) {
            saw(Sectors.REAL_ESTATE, asked, found.quantity(), true);
        }
    }

    static void howOftenInARun(Path root) {
        System.out.println("\n--- how often a business builds ahead in a real run: " + AHEAD_MONTHS + " months of the playtest's city, every order watched (BA1) ---");
        GameFiles files = new GameFiles(root.resolve("ahead-run"), root.resolve("ahead-run-no-legacy"));
        Game g = new Game(files, LongPlaytest.founding());
        AheadWatch w = new AheadWatch(g);
        g.watchOrders(w);
        OrderSearchCheck.playtestCity(g, AHEAD_MONTHS, quiet);
        System.out.printf("   month %d, %,d people: %,d orders judged in %d months; %,d cleared (the largest %,d, %s); %,d cleared while the same sector already had"
                        + " one on site%n", g.getMonth(), g.getPopulationManager().getPopulation(), w.judged, w.monthsJudged.size(), w.cleared,
                w.largestCleared, w.largestSector, w.clearedAhead);
        System.out.printf("   by sector: %s%n", w.aheadBySector);
        System.out.printf("   the builders' premium was above nothing in %d of the %d months an order was judged%n", w.monthsDear.size(), w.monthsJudged.size());
        // FS9: THE RUN IS COUNTED, NOT ASKED. That a business builds ahead of its own order on site, and the size an order is given, are
        // caused above ("every business may build ahead", the order sizes); how often the playtest's city did either in these
        // months is the line printed above and asserted of nothing. What is asserted is what holds of any run: the tally is consistent,
        // and the search never clears an order for more than the business asked.
        assertTrue("the run's tally is consistent: no more orders cleared than judged, none cleared ahead that was not cleared",
                w.cleared <= w.judged && w.clearedAhead <= w.cleared && w.monthsDear.size() <= w.monthsJudged.size()
                        && w.aheadBySector.values().stream().mapToInt(Integer::intValue).sum() == w.clearedAhead);
        assertTrue("...and no order is cleared for more than the business asked", w.overAsked == 0);
    }

    /*
     * THE INVESTORS' COUNT OF BUILDING MATERIALS AGAINST CONSTRUCTION'S IMPORTS (MTI1, 2026-12-02; UX19B's young town of 1,888 at
     * month 115). The month's plan runs at the month's start, before the sites draw (Game.startOfMonthUpdate -> runPrivateInvestment;
     * SimulationEngine's drawSiteMaterials later in the month). At the plan the builders' book owed 57.262 units and the repairs
     * 10.427, and the Materials investors' word said "12 units/mo is not enough for a first Construction Materials Plant"
     * (57.262 / 36 + 10.427 = 12.02); later that month Construction drew the same 57 units, all from the world (no plant, an
     * empty yard), and the market's take that month counted them (GoodsMarket.closeMonth folds the larger of the ask and the
     * fills, and a builder's draw reaches the ask at the strike). The read counts every unit bought abroad; the book, a stock
     * spread over 36 months, is what held the figure, and the word now says so.
     *
     * THE TOWN IS CAUSED, NOT FOUND: a founded town with homes and builders stood by fiat, whose materials are drawn from the world
     * (no plant, a yard its repairs take from), that has played months with orders drawn (the market's take is the draws'), and
     * whose builders then owe material on a few houses on site. The figures asked are the model's: forecastTerms(), the first
     * plant's gate (the template's make times Materials.FIRST_PLANT_UTILISATION), visibleDemandWords() and planningMonths().
     */
    /** The young town's shape: the homes and the builders' depots stood by fiat, the months played before the order, and the houses then on site (the book). */
    static final int BOOK_HOUSES_STOOD = 100, BOOK_DEPOTS_STOOD = 2, BOOK_MONTHS_PLAYED = 3, BOOK_HOUSES_ON_SITE = 5;

    /** What the town bought abroad of a good in the month just played: the Partners page's snapshot where there is one, the market's own import fills and draws where there is not. */
    static double boughtAbroad(Game g, GoodsMarket m) {
        PartnerTrade.Snapshot snap = g.getPartnerTrade();
        if (snap != null) return snap.monthImportUnits(m.good());
        double units = 0;
        for (Trade t : m.getTrades()) if (t.isImport()) units += t.units();
        return units;
    }

    /** What the sites' work drew on in the month just played, over every stack: the builders' purchase for the month (BuildingManager.takeMaterialsDue() takes the same sum). */
    static double sitesDrew(BuildingManager bm) {
        double units = 0;
        for (BuildingsStacks s : bm.getStacksView()) units += s.getMaterialsDue();
        return units;
    }

    static void investorsCount(Path root) {
        System.out.println("\n--- 20. the investors' count of building materials against Construction's imports (MTI1): the book is a rate, the month's draw is the month's ---");
        Game g = city(root, "materials-book");
        BuildingManager bm = g.getBuildingManager();
        EconomyManager em = g.getEconomyManager();
        ham.citybuildersim.sectors.Materials mat = g.getSectors().materials();
        GoodsMarket market = g.getMarkets().get(Good.MATERIALS);
        BusinessInvestment plans = g.getBusinessInvestment();
        BuildingsTemplate house = template(g, "House"), depot = template(g, "Construction Depot");
        String words = "(" + mat.visibleDemandWords(Good.MATERIALS.planningMonths()) + ")";
        String refusal = "not enough for a first";
        // The first plant's gate, as planMaker() reads it: the first of the sector's buildings that makes the good, its own recipe's nameplate, over the share of it a city must be taking.
        BuildingsTemplate plant = null;
        for (BuildingsTemplate t : bm.getTemplatesBySector(mat.key())) {
            if (plans.newUnit(t, 1).makes(Good.MATERIALS) > 0) { plant = t; break; }
        }
        assertTrue("fixture: the materials sector has a plant to build", plant != null);
        double gate = plans.newUnit(plant, 1).makes(Good.MATERIALS) * ham.citybuildersim.sectors.Materials.FIRST_PLANT_UTILISATION;

        // The town: homes and depots stood by fiat and months played, so the builders have hands; the yard emptied, so the sites' material comes from the world; then houses on site, the book.
        System.setOut(quiet);
        Game.BuildResult ordered;
        try {
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.buildStack(house, BOOK_HOUSES_STOOD, true);
            g.buildStack(depot, BOOK_DEPOTS_STOOD, true);
            g.simulateMonths(BOOK_MONTHS_PLAYED);
            g.setCashForTest(Founding.WEALTHY_CASH);
            bm.setConstructionMaterials(0);
            ordered = g.buildStack(house, BOOK_HOUSES_ON_SITE, false);
        } finally {
            System.setOut(out);
        }
        System.out.printf("   month %d, %,d people; the builders' output %,d a month, the sites' %,d; the first plant's gate %,.1f a month (%s)%n", g.getMonth(),
                g.getPopulationManager().getPopulation(), g.getConstructionOutputAtEveryPost(), g.getBuildingOutputAtEveryPost(), gate, plant.getName());
        assertTrue("fixture: the houses are on site, the builders' book owed in material", ordered == Game.BuildResult.SUCCESS && bm.getMaterialsOwed() > 0);
        assertTrue("fixture: no materials plant stands or is on site, and the makers hold no stock: the sites' material is the world's",
                mat.getCapacity(Good.MATERIALS) + mat.getPipeline(Good.MATERIALS) == 0 && mat.getStock(Good.MATERIALS) == 0);

        // (f) THE CONVERSE, before any draw: no month has drawn on the sites, so the market has no take and the book is not what holds the forecast.
        BusinessInvestment.Forecast noTake = plans.forecastTerms(mat, market);
        String noTakeWord = mat.plan(plans, g).reason;
        System.out.printf("   before any draw: trend %,.3f, month %,.3f, book %,.3f -> %,.3f; the word: %s%n", noTake.trend(), noTake.month(), noTake.visible(), noTake.value(), noTakeWord);
        assertTrue("fixture: the sites owe and nothing has been drawn: the market has no take, so the book does not hold the forecast",
                bm.getMaterialsOwed() > 0 && noTake.trend() == 0 && noTake.month() == 0 && !noTake.book());
        assertTrue("with no take for the book to hold down, the word is the plain first-plant refusal and names no book",
                noTakeWord.contains(refusal) && !noTakeWord.contains(words));

        // A month played: the sites draw, all from the world, and the market's take is the draws'.
        month(g);
        double abroad1 = boughtAbroad(g, market);
        assertTrue("fixture: the first month's sites drew material abroad", abroad1 > 0 && sitesDrew(bm) > 0);
        // (f) ...and with a take whose trend is a thirty-sixth of one month's draw, under the book's rate: the take holds the forecast, not the book.
        BusinessInvestment.Forecast young = plans.forecastTerms(mat, market);
        String youngWord = mat.plan(plans, g).reason;
        System.out.printf("   one month's draw (%,.3f abroad): trend %,.3f, month %,.3f, book %,.3f -> %,.3f; the word: %s%n", abroad1, young.trend(), young.month(),
                young.visible(), young.value(), youngWord);
        assertTrue("fixture: the take's trend is under the book's rate, so the take and not the book holds the forecast", young.trend() > 0 && !young.book());
        assertTrue("...and the word is the plain first-plant refusal again", youngWord.contains(refusal) && !youngWord.contains(words));

        // THE TOWN THAT HAS BOUGHT THIS ABROAD ALL ALONG: the market's year is the month's draw, every month, by the door a load puts it back by.
        double[] past = new double[GoodsMarket.TREND_MONTHS];
        java.util.Arrays.fill(past, abroad1);
        market.restoreTakenHistory(past);
        double owed = bm.getMaterialsOwed(), repairs = em.getMaintenanceMaterialsTotal();
        BusinessInvestment.Forecast terms = plans.forecastTerms(mat, market);
        BusinessInvestment.Decision d = mat.plan(plans, g);
        System.out.printf("   at the plan: trend %,.3f, month %,.3f, book %,.3f (%,.3f owed over %d months, and %,.3f of repairs) -> %,.3f against the gate %,.1f%n",
                terms.trend(), terms.month(), terms.visible(), owed, Good.MATERIALS.planningMonths(), repairs, terms.value(), gate);
        System.out.println("   the word: " + d.reason);

        // (a) The fixture caused it.
        assertTrue("fixture: still no plant stands or is on site, and the builders owe material on sites",
                mat.getCapacity(Good.MATERIALS) + mat.getPipeline(Good.MATERIALS) == 0 && owed > 0);
        assertTrue("fixture: the customers' book is what holds the forecast: below the take's trend and below this month's take", terms.book());
        assertTrue("fixture: the forecast is under the first plant's gate (the plant's make times Materials.FIRST_PLANT_UTILISATION)", terms.value() < gate);

        // (b) The word names the book. Red on main, which printed the figure and left the book out.
        assertTrue("the plan's word is a first-plant refusal: " + d.reason, !d.build && d.reason.contains(refusal));
        assertTrue("...its figure is the forecast, in units a month", d.reason.startsWith(String.format("%,.0f ", terms.value())));
        assertTrue("...and it says the book held it: " + words, d.reason.contains(words));
        assertTrue("...ending in the plant it refused: " + plant.getName(), d.reason.endsWith(refusal + " " + plant.getName()));

        // (c) The book reading is the book.
        check("the book's reading is the material owed over the months planned on, and the repairs",
                terms.visible(), owed / Good.MATERIALS.planningMonths() + repairs, 1e-9);

        // (d) The month's draw is the month's: the builders bought abroad, in the month, what the book's rate did not show.
        month(g);
        double abroad = boughtAbroad(g, market), drew = sitesDrew(bm), atHome = 0;
        for (Trade t : market.getTrades()) if (t.isLocalSale()) atHome += t.units();
        System.out.printf("   the month played: the sites drew %,.3f, %,.3f of it bought abroad and %,.3f at home; the word counted %,.3f a month (%,.1f times as many)%n",
                drew, abroad, atHome, terms.value(), abroad / Math.max(1e-9, terms.value()));
        assertTrue("the month's draw: the builders bought more material abroad than the word counted a month", abroad > terms.value());
        check("...every unit the sites drew was bought abroad: nothing came from a plant", abroad, drew, 1.0);
        check("...and none was bought at home", atHome, 0, 1e-9);

        // (e) The read leaves nothing bought abroad out: the market's take that month is at least the month's imports.
        double[] taken = market.getTakenHistory();
        System.out.printf("   the market's take that month %,.3f against %,.3f bought abroad%n", taken[taken.length - 1], abroad);
        assertTrue("the market's take that month counts every unit bought abroad: its newest entry is at least the month's imports", taken[taken.length - 1] >= abroad - 1e-9);
    }
}

