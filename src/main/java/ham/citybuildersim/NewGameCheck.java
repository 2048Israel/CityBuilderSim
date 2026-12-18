package ham.citybuildersim;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Does "Start New Game" actually start a new game?
 *
 * Plays a city hard, calls newGame(), and compares the result field by field
 * against a Game that has never been played at all. Anything that differs is the
 * previous city's fingerprints on a fresh one.
 *
 * WHY THIS IS A LIST OF FIELDS AND NOT A LIST OF ASSERTIONS
 *
 * The bug this exists for was not that someone reset the wrong thing. It was
 * that resetGame() cleared the fields somebody had remembered to add to it, and
 * the list had fallen twenty-three fields behind - a new city inherited $81,777k
 * of construction cash, $15,402k of business debt, 1,868 units of the previous
 * city's food, and 122 months of someone else's graph history.
 *
 * A test that checks the same handful of things the reset already handled would
 * have passed throughout. So this sweeps everything it can reach and fails on
 * ANY difference, including fields that do not exist yet.
 *
 * AND WHAT A CITY IS FOUNDED WITH (0.7.10), sections 6-11: since Start New
 * Game founds a city from a record - its name, its money, a treasury, a vault
 * and a world (Founding) - the same question is asked of every door into a
 * city, and of the endowment's job against the catalogue's own costs. The
 * list is in the section's banner, FOUNDING A CITY.
 *
 * AND WHAT A PLAYER'S CITY FOUNDS WITH (0.7.13), section 12: the dial on the
 * autopilot and the treasury rolling what falls due - by both of the
 * founding screen's doors - while a city built bare keeps the hand on the
 * dial and rolls nothing, and a save keeps whatever it saved.
 *
 * AND THE GROUND IT STANDS ON (0.7.56), section 13: the world's seed is part
 * of the founding record - the defaults' and every preset's the default
 * world, a chosen one carried into the city and its World, kept by a save,
 * derived the same way every time for a save from before it, and left behind
 * by Start New Game; the founding screen's dice and typed seed.
 *
 * AND THE REAL EARTH (0.7.121), section 14: a founding's world may be the
 * Earth round a spot - its kind, latitude, longitude and data on the record,
 * carried into the city's World and land, kept by a save; a spot the founding
 * card refuses is a problem the game will not found; Start New Game after an
 * Earth city founds on the default generated world.
 *
 * AND A NEW CITY AFTER A REFORMED ONE (0.8.10, batch FX4), section 15: New
 * Game in the window of a city whose currency was reformed founds at unit 1,
 * and over two years reads the parity and the rate a city never reformed
 * reads.
 *
 * AND THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30), section 16: the
 * name field opens blank, a place searched fills it unless the player has
 * typed a name, and a blank name is the model's refusal.
 *
 * AND EVERY FIELD OF THE GAME (NGR1, 2026-11-30), sections 17-19: section 3
 * reads what its snapshot names, and 104 fields it does not name stood in the
 * next city. A founding after each kind of life - a press, five years, a load,
 * a failed bank, a month that threw, a reform, another standard, another money
 * and world - has every field of a fresh game's, its objects' too, and is it
 * for two months to the bit (17); a field new to the game is put back unless it
 * says it outlives the city, with its reason (18); and the window keeps of a
 * city what is named as the window's own (19).
 *
 * FS17 (the flaky-suite sweep): section 2's used city is made used by hand
 * where it used to be found used. Its landlords' insured mortgage and the
 * premium on it are written by BusinessDebtManager.issueMortgage rather than
 * read off whatever the 120 played months let them borrow, and the vault is
 * sold and spent on a parcel by hand; the 120 months stay, the identity's
 * breadth, and section 3's comparison of the reset against a fresh Game is
 * untouched.
 */
public class NewGameCheck {

    static int fails = 0;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException(name);
    }

    /** Everything a previous city could possibly leave behind. */
    static Map<String, Double> snapshot(Game g) {

        Map<String, Double> m = new LinkedHashMap<>();
        EconomyManager e = g.getEconomyManager();
        PopulationManager p = g.getPopulationManager();
        ham.citybuildersim.sectors.Retail c = g.getSectors().retail();
        ham.citybuildersim.sectors.RealEstate re = g.getSectors().realEstate();
        ServicesManager s = g.getServicesManager();
        ham.citybuildersim.sectors.Construction build = g.getSectors().construction();
        BuildingManager b = g.getBuildingManager();
        NationalAccounts na = e.getNationalAccounts();

        m.put("month", (double) g.getMonth());
        m.put("cash", g.getCash());
        /*
         * HOW IT WAS FOUNDED (0.7.10): the record - its name and its money as
         * one fingerprint, the treasury and the vault it opened with - and the
         * world's mean, which newGame() after a load kept from the loaded city
         * until 0.7.10 made it a founding choice. Section 9 founds cities that
         * differ in every one of them; here they are swept with the rest.
         */
        m.put("founding.cash", g.getFoundingCash());
        m.put("founding.reserveUsd", g.getFoundingReserveUsd());
        m.put("founding.names", (double) (g.getCityName() + "|" + g.getCurrency().describe()
                + "|" + g.getCurrency().plural() + "|" + g.getCurrency().symbol()).hashCode());
        m.put("world.mean", g.getWorldEconomy().getMeanInflation());
        // ...and the ground it stands on (0.7.56): section 13 founds a city on another world.
        m.put("founding.worldSeed", (double) g.getWorldSeed());
        // ...and whether it is the real Earth, and where (0.7.121): section 14 founds one; 0 for none, so NaN never reads as moved.
        m.put("founding.earth", g.getFounding().isOnEarth() ? (double) g.getFounding().getWorldKey().hashCode() : 0);
        /*
         * THE OTHER HALF OF THE ENDOWMENT (2026-09-21): the founders' dollars
         * in the vault. Founded in buildWorld() beside the cash, so every door
         * into a new city has to found both - the health rebuild of 2026-09-19
         * was a manager this list did not reach, and this is the same class of
         * miss waiting to happen.
         */
        ForeignAccounts fx = g.getForeignAccounts();
        m.put("fx.reservesUsd", fx.getReservesUsd());
        m.put("fx.reserves", fx.getReserves());
        m.put("fx.rate", fx.getRate());
        m.put("fx.lifetimeIntervention", fx.getLifetimeIntervention());
        m.put("fx.boughtThisMonth", fx.getBoughtThisMonth());
        m.put("fx.lastVaultRevaluation", fx.getLastVaultRevaluation());
        m.put("income", g.getIncome());
        m.put("materialsUsed", g.getMaterialsUsed());

        m.put("population", (double) p.getPopulation());
        m.put("workforce", (double) p.getWorkforce());
        m.put("totalJobs", (double) p.getTotalJobs());
        m.put("totalWage", p.getTotalWage());

        m.put("taxIncome", e.getTaxIncome());
        m.put("businessTax", e.getBusinessTax());
        m.put("wageTax", e.getWageTax());
        m.put("salesTax", e.getSalesTax());
        m.put("propertyTax", e.getTotalPropertyTax());
        m.put("monthGdp", e.getMonthGdp());
        // Every sector, whole: its cash, its stocks, its pantry, its statement.
        for (Sector sec : g.getSectors().all()) {
            String k = sec.key() + ".";
            m.put(k + "cash", sec.getCash());
            for (Good good : Good.values()) {
                if (sec.getStock(good) != 0)  m.put(k + "stock." + good.name(), sec.getStock(good));
                if (sec.getPantry(good) != 0) m.put(k + "pantry." + good.name(), sec.getPantry(good));
            }
            Sector.Statement st = sec.statement();
            m.put(k + "revenue", st.revenue);
            m.put(k + "inputs", st.inputs);
            m.put(k + "netIncome", st.netIncome);
            m.put(k + "tax", st.profitTax);
            m.put(k + "salesTax", st.salesTax);
            m.put(k + "propertyTax", st.propertyTax);
            m.put(k + "interest", st.interest);
            m.put(k + "pendingRevenue", sec.pending().revenue());
            m.put(k + "pendingPurchases", sec.pending().purchases());
        }
        for (GoodsMarket mk : g.getMarkets().all()) {
            m.put("market." + mk.good().name() + ".price", mk.getLocalPrice());
            m.put("market." + mk.good().name() + ".demand", mk.getDemand());
        }

        m.put("retail.capacity", (double) c.getStoreCapacity());
        m.put("retail.coverage", (double) c.getStoreCoverage());
        m.put("retail.inventory", (double) c.getStoreInventory());
        m.put("retail.productsSold", (double) c.getProductsSold());
        m.put("retail.lastMonthSales", (double) c.getLastMonthSales());
        m.put("retail.shelfPrice", c.getStoreSellPrice());
        m.put("realEstate.rent", re.getRentIncome());
        m.put("realEstate.rentPrice", re.getRentPrice());
        m.put("realEstate.studioRentPrice", re.getStudioRentPrice());

        m.put("build.cash", build.getCash());
        m.put("build.backlog", build.getBacklogPoints());
        m.put("build.unearned", build.getUnearnedRevenue());
        m.put("build.fill", build.getAverageFill());

        // Fields that live on Game itself rather than on a manager, which is
        // exactly why buildWorld() was not clearing them: it rebuilds the
        // managers. A new game was inheriting the previous city's construction
        // retainer and paying it every month - a field removed in 0.7.1, when
        // it had long stopped being paid - and its shedding warning.
        m.put("build.shedMonth", (double) g.getConstructionShedMonth());
        m.put("build.shedPoints", g.getConstructionShedPoints());

        m.put("services.energy", s.getEnergyRatio());
        m.put("services.water", s.getWaterRatio());
        m.put("services.road", s.getRoadRatio());
        m.put("road.capacity", s.getInfrastructureManager().getCapacity());
        m.put("road.load", s.getInfrastructureManager().getLoad());
        m.put("services.netIncome", s.getServiceNetIncome());

        m.put("na.gdp", na.getGdp());
        m.put("na.consumptionGoods", na.getConsumptionGoods());
        m.put("na.consumptionHousing", na.getConsumptionHousing());
        m.put("na.investmentConstruction", na.getInvestmentConstruction());
        m.put("na.investmentInventories", na.getInvestmentInventories());
        m.put("na.government", na.getGovernment());
        m.put("na.lastFoodVolume", na.getLastFoodVolume());

        m.put("credit.principal", e.getBusinessDebtManager().getTotalPrincipal());
        m.put("credit.writtenOff", e.getBusinessDebtManager().getTotalWrittenOff());
        m.put("credit.loans", (double) e.getBusinessDebtManager().getLoans().size());
        // ...and the landlords' insured mortgages and the city's insurance book (0.7.11).
        m.put("credit.mortgages", e.getBusinessDebtManager().getMortgagePrincipal());
        m.put("credit.mortgageRepaid", e.getBusinessDebtManager().getMortgageRepaidThisMonth());
        m.put("credit.premiumsEver", e.getBusinessDebtManager().getPremiumsTotal());
        m.put("credit.claimsEver", e.getBusinessDebtManager().getInsuredWrittenOffTotal());
        m.put("bank.mortgageBook", g.getBank().getMortgageBook());
        m.put("cityDebts", (double) g.getDebtManager().getDebt().size());

        m.put("land.owned", g.getLandManager().getOwnedSqFt());
        m.put("land.allocated", g.getLandManager().getAllocatedSqFt());
        m.put("land.blocks", (double) g.getLandManager().getBlocksPurchased());
        m.put("land.price", g.getLandManager().getPricePerSqFt());
        // ...and the land on the world (0.7.57): the centre, every purchase,
        // the offers, what was taken out and the next id; since 0.7.67 the
        // centre's blocks and the holdings' rectangles (the lanes until then).
        CityLand ground = g.getCityLand();
        double[] centre = ground.centreState();
        for (int i = 0; i < centre.length; i++) m.put("land.centre" + i, centre[i]);
        double[][] blocks = ground.centreRectsState();
        m.put("land.centreBlocks", (double) blocks.length);
        for (int i = 0; i < blocks.length; i++) m.put("land.centreBlock" + i, java.util.Arrays.hashCode(blocks[i]) * 1.0);
        double[][] holdings = ground.holdingsState();
        for (int i = 0; i < holdings.length; i++) m.put("land.holding" + i, java.util.Arrays.hashCode(holdings[i]) * 1.0);
        m.put("land.purchases", (double) ground.purchases().size());
        m.put("land.stamp", (double) ground.stamp());
        double[][] offers = g.getLandManager().getMarket().getOffersState();
        m.put("land.offers", (double) offers.length);
        for (int i = 0; i < offers.length; i++) m.put("land.offer" + i, java.util.Arrays.hashCode(offers[i]) * 1.0);
        m.put("land.nextOffer", (double) g.getLandManager().getMarket().getNextOfferId());
        // ...and the ground by landmass (ET5): what the books say of each landmass, the linked set, and where the terminals stand.
        Landmasses lms = g.getLandManager().getLandmasses();
        m.put("land.landmasses", (double) lms.rows().size());
        m.put("land.landmassLinked", (double) lms.version() + 31.0 * lms.unlinkedIds().hashCode());
        m.put("land.landmassUnlinkedDry", lms.unlinkedDrySqFt());
        m.put("land.landmassUnlinkedPorts", lms.unlinkedPortsSqFt());
        m.put("land.landmassPlaced", (double) new com.google.gson.Gson().toJson(g.getLandManager().landmassState()).hashCode());
        double[] taken = g.getLandManager().getDepletionState();
        for (int i = 0; i < taken.length; i++) m.put("land.extracted" + i, taken[i]);
        // How the land office pays, and the dollars it has paid (0.7.6).
        m.put("land.paidFromVault", g.isLandPaidFromVault() ? 1.0 : 0.0);
        m.put("fx.landUsdLifetime", g.getForeignAccounts().getLandUsdLifetime());
        m.put("fx.landUsdFromVaultLifetime", g.getForeignAccounts().getLandUsdFromVaultLifetime());

        m.put("tax.income", e.getTaxPolicy().getIncomeTaxRate());
        m.put("tax.property", e.getTaxPolicy().getPropertyTaxRate());
        // The clinic's price and premium, and what they did (2026-09-19).
        m.put("tax.healthFeeScale", e.getTaxPolicy().getHealthFeeScale());
        m.put("tax.healthPremium", e.getTaxPolicy().getHealthPremiumRate());
        m.put("care.premiums", e.getHealthPremiums());
        m.put("care.pricedOut", g.getHealthcare().getPricedOutTotal());
        m.put("care.fullBill", g.getHealthcare().fullTreatmentFees());
        m.put("households.carePaid", g.getHouseholdBalance().carePaidShare(0));

        m.put("buildings.stacks", (double) b.getStackCount());
        m.put("buildings.footprint", b.getTotalLandFootprint());
        m.put("buildings.houseCapacity", (double) b.getTotalHouseCapacity());
        m.put("buildings.materials", (double) b.getConstructionMaterials());

        m.put("history.months", (double) g.getHistorySave().getMonth().size());
        m.put("demolitions", (double) g.getDemolitionLog().size());
        m.put("households.saving", g.getHouseholds().getCumulativeSaving());
        m.put("skip.complete", g.getSkipReport().isComplete() ? 1.0 : 0.0);
        m.put("monthsToAutosave", (double) g.getMonthsUntilAutosave());

        return m;
    }

    /** The Houses the used city is founded with (0.7.113; 200 until then): fewer than its people need, so its landlords build and borrow. */
    static final int USED_HOUSES = 120;

    public static void main(String[] args) throws Exception {

        Path root = TempDirs.create("newgamecheck");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));

        /* ============ 1. what a city that never existed looks like ============ */
        System.out.println("--- the standard: a game that has never been played ---");

        Game pristine = new Game(files);
        pristine.run();
        Map<String, Double> expected = snapshot(pristine);

        System.out.printf("%d fields captured%n", expected.size());
        assertTrue("it has no people", expected.get("population") == 0);
        assertTrue("it has its starting cash", expected.get("cash") == Game.FOUNDING_CASH);
        assertTrue("...and the founders' dollars in the vault",
                expected.get("fx.reservesUsd") == Game.FOUNDING_RESERVE_USD);
        assertTrue("...bought on day one, at the opening rate",
                expected.get("fx.lifetimeIntervention")
                        == Game.FOUNDING_RESERVE_USD * ForeignAccounts.OPENING_RATE);
        assertTrue("it is at month 1", expected.get("month") == 1);

        /* ==================== 2. live in one, hard ==================== */
        System.out.println("\n--- and one that has been lived in ---");

        Game used = new Game(files);
        used.run();
        // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
        // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
        // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
        used.setCashForTest(Founding.WEALTHY_CASH);
        /*
         * ...AND ITS BUILDERS CHARGE NO SALES TAX, RE-CAUSED (0.7.19). The
         * builders' tax is in their quote since 0.7.19, and a landlord, whose
         * rent is exempt, cannot claim it back on a House (the rebates on a
         * new rental home need four homes, or are gone at a House's founding
         * value - revised 0.7.19): a House costs 17.6% more at the founding,
         * and in this city's 123 months its landlords, housed
         * ahead by the city's two hundred, never met the lender's test and
         * never borrowed - so the sweep below of the lender's and the
         * insurance's records proved 0 == 0. The tax is dialled to nothing
         * here (TaxPolicy's sector offset, a player's lever, which the new
         * game must sweep too), so the landlords borrow as they did.
         */
        used.getEconomyManager().getTaxPolicy().setSalesOffset(used.getSectors().construction(), -TaxPolicy.DEFAULT_INCOME_TAX);
        /*
         * ...AND FEWER HOUSES THAN ITS PEOPLE, RE-CAUSED (0.7.113). Two hundred
         * housed this city ahead of its jobs, and its landlords still built
         * and borrowed while its restaurants and luxury shops put up Diners
         * and Boutiques losing $2-37k a month out of their tills - 1,072
         * people at month 123. Since the investors are asked the interest on
         * an order's whole cost (Game, ON ITS WHOLE COST) those are not built,
         * the city stood at 756 inside its two hundred, and the landlords
         * never borrowed. USED_HOUSES leaves its people short of homes, so
         * they build on mortgages again.
         */
        used.buildStack(template(used, "House"), USED_HOUSES, false);
        used.buildStack(template(used, "Convenience Store"), 5, false);
        used.buildStack(template(used, "Industrial Bakery"), 2, false);
        used.buildStack(template(used, "Bakery"), 1, false);
        used.buildStack(template(used, "Construction Depot"), 4, false);
        used.buildStack(template(used, "Coal Power Plant"), 1, false);
        used.simulateMonths(120);

        // Something still on site, and a rate the player changed.
        used.buildStack(template(used, "House"), 30, false);
        used.getEconomyManager().getTaxPolicy().setIncomeTaxRate(.32);

        /*
         * And a standing warning.
         *
         * Without this line the two fields it sets are zero in the lived-in
         * city as well as the fresh one, so the comparison passes by proving
         * 0 == 0 - which is how the old retainer leaked in the first place
         * while this check was green. A field only counts as swept if the city
         * being swept actually had something in it.
         */
        used.restoreConstructionShedding(used.getMonth(), 1200);
        // ...and a vault the treasury has worked, for the same reason: a
        // founders' vault that nobody touched is swept by proving 1B == 1B.
        used.sellForeignCurrency(used.getForeignAccounts().sellableReserves() * .4);
        // ...and land paid for out of it, with the toggle left on (0.7.6).
        used.setLandPaidFromVault(true);
        assertTrue("fixture: the land office sold the parcel, paid out of the vault",
                used.buyLandParcel(used.getLandManager().getMarket().bestValue().getId()));
        /*
         * FS17: this section read, on the played city, whether its landlords
         * happened to owe insured mortgages and to have paid the city
         * premiums on them after 120 months - a history (the lender's test
         * met or not, a landlord building or not), and a comment in this
         * check called it path-dependent. It is caused now, as ReadPathCheck
         * causes its own: the lender's insured rate set and a mortgage
         * written by hand, a claim and its premium (the model's own call,
         * BusinessDebtManager.issueMortgage), so the two months run below take
         * it through a payment whatever the 120 played months did. The vault
         * is spent by hand just above (sold at 40%, a parcel bought out of
         * it); the 120 months stay, for the identity's breadth.
         */
        BusinessDebtManager lender = used.getEconomyManager().getBusinessDebtManager();
        lender.setInsuredMortgageRate(used.getBank().insuredMortgageRate(used.getDebtManager().getPolicyRate()));
        lender.issueMortgage(Sectors.REAL_ESTATE, 50_000 * PriceLevel.FACTOR, used.getMonth());

        used.simulateMonths(2);

        System.out.printf("   month %d, %d people, $%,.0fk, %d stacks%n",
                used.getMonth(),
                used.getPopulationManager().getPopulation(),
                used.getCash(),
                used.getBuildingManager().getStackCount());

        assertTrue("the used city really is used",
                used.getPopulationManager().getPopulation() > 0
                        && used.getBuildingManager().getStackCount() > 3);
        assertTrue("...and its vault is not the founders' any more",
                Math.abs(used.getForeignAccounts().getReservesUsd() - Game.FOUNDING_RESERVE_USD) > 1);
        assertTrue("...and it paid for land out of it, and pays that way still",
                used.isLandPaidFromVault() && used.getForeignAccounts().getLandUsdFromVaultLifetime() > 0);
        // ...and its landlords owe insured mortgages the city has taken premiums on (0.7.11),
        // so the sweep of the lender's and the insurance's records is not 0 == 0 (FS17: written by hand above).
        assertTrue("...and its landlords owe insured mortgages, and have paid the city premiums on them",
                used.getEconomyManager().getBusinessDebtManager().getMortgagePrincipal() > 0
                        && used.getEconomyManager().getBusinessDebtManager().getPremiumsTotal() > 0);

        /* ==================== 3. start a new one ==================== */
        System.out.println("\n--- Start New Game ---");

        used.newGame();
        Map<String, Double> actual = snapshot(used);

        int leaked = 0;
        for (String key : expected.keySet()) {
            double want = expected.get(key);
            double got = actual.get(key);
            if (Math.abs(want - got) > 1e-6) {
                leaked++;
                System.out.printf("  LEAKED %-28s %14.4f  should be %14.4f%n",
                        key, got, want);
            }
        }
        if (leaked > 0) fails++;
        System.out.printf("%-58s %s%n",
                "nothing carried over from the old city",
                leaked == 0 ? "OK" : leaked + " FIELDS LEAKED");

        /* ============ 4. and it is actually playable ============ */
        System.out.println("\n--- the new city works ---");

        // A reset that leaves the game unplayable would pass every check above.
        assertTrue("the building catalogue is loaded",
                used.getBuildingManager().getTemplates().size() > 10);

        Game.BuildResult built = used.buildStack(template(used, "House"), 20, false);
        assertTrue("houses can be ordered", built == Game.BuildResult.SUCCESS);

        // A shop as well, and not for variety: population is
        // min(housing, jobs x 2.25), so twenty houses and no employer is a
        // correctly empty city. The first draft asserted people would move into
        // one and failed - the model was right and the test was wrong.
        assertTrue("and so can shops",
                used.buildStack(template(used, "Convenience Store"), 2, false)
                        == Game.BuildResult.SUCCESS);

        used.simulateMonths(30);
        assertTrue("months pass", used.getMonth() > 30);
        assertTrue("and people move in",
                used.getPopulationManager().getPopulation() > 0);

        assertTrue("its history starts from this city, not the last one",
                used.getHistorySave().getMonth().size() <= 31);

        /* ============ 5. a new game after a LOAD, too ============ */
        System.out.println("\n--- and after loading someone else's city ---");

        // The other way in. A player loads a save, decides against it, and starts
        // fresh - the load path has just filled every one of these fields.
        Game loader = new Game(files);
        loader.run();
        loader.buildStack(template(loader, "House"), 60, false);
        loader.simulateMonths(40);
        loader.buyForeignCurrency(75_000);   // a vault that is not the founders'
        assertTrue("saved", loader.saveGame(3, "to be abandoned").ok);

        Game reopened = new Game(files);
        reopened.loadGameSave(3);
        assertTrue("loaded", reopened.getPopulationManager().getPopulation() > 0);
        /*
         * The load path runs buildWorld() - which founds a vault - before it
         * restores the save's own. The save's must be what comes back.
         */
        assertTrue("...with the vault it was saved with, not a new city's",
                Math.abs(reopened.getForeignAccounts().getReservesUsd()
                        - loader.getForeignAccounts().getReservesUsd()) < 1e-6
                && Math.abs(reopened.getForeignAccounts().getReservesUsd()
                        - Game.FOUNDING_RESERVE_USD) > 1);

        reopened.newGame();
        Map<String, Double> afterLoadThenNew = snapshot(reopened);

        int leakedAfterLoad = 0;
        for (String key : expected.keySet()) {
            if (Math.abs(expected.get(key) - afterLoadThenNew.get(key)) > 1e-6) {
                leakedAfterLoad++;
                System.out.printf("  LEAKED %-28s %14.4f  should be %14.4f%n",
                        key, afterLoadThenNew.get(key), expected.get(key));
            }
        }
        if (leakedAfterLoad > 0) fails++;
        System.out.printf("%-58s %s%n",
                "a new game after a load is just as clean",
                leakedAfterLoad == 0 ? "OK" : leakedAfterLoad + " FIELDS LEAKED");

        // And the save it abandoned is still on disk, untouched.
        assertTrue("starting a new game does not delete the save it left",
                !files.slotIsEmpty(3));

        /* ============ 6-11. FOUNDING A CITY (0.7.10) ============ */
        founding(files);

        /* ============ 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) ============ */
        theDialAndTheRollover(files);

        /* ============ 13. THE GROUND IT STANDS ON (0.7.56) ============ */
        theWorldsSeed(files);

        /* ============ 14. THE REAL EARTH (0.7.121) ============ */
        theRealEarth(files);

        /* ============ 15. A NEW CITY AFTER A REFORMED ONE (FX4) ============ */
        aNewCityAfterAReform(files);
        foundingRates(files);

        /* ============ 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1) ============ */
        theNameOnThePage();

        /* ============ 17-19. A FOUNDING FINDS NO OTHER CITY (NGR1) ============ */
        aFoundingFindsNoOtherCity(root);
        everyFieldIsPutBack(root);
        theWindowKeepsItsOwn(root);

        cleanUp(root);

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       6-11. FOUNDING A CITY (0.7.10)

       Start New Game founds a city from a record now - its name, its money, a
       treasury, a vault and a world (Founding) - and every door into a city
       founds from one. What that has to prove:

          6. the defaults are exactly the constants and the Standard preset IS
             them; every preset and a custom founding opens with exactly its
             figures, the vault bought at the opening rate, and lives its
             first month with the audit closed; a city at either end of the
             custom bounds runs; a founding outside them is refused - but
             for Insane (0.7.14), D$0 and US$0, the one founding under them,
             which lives its first month without borrowing, overdrawn for the
             central bank's advance (0.7.15, Jerus's "Play runs on advances";
             0.7.14 held its clock until it borrowed), places nothing until it
             borrows, and, borrowing the village's invoice, runs two years
             audited;
          7. the name, the money and the founding survive a save and a load,
             and a save from before 0.7.10 loads as Danzik, the Danzik dollar,
             D$2.5B and US$1B;
          8. the money named after the city - Arden gives the Arden dollar,
             A$, ARD - and by hand, with the edges; the world's code is never
             derived and never accepted;
          9. a second city founded in the same process carries nothing of the
             first, and the first is still itself;
         10. the world is chosen at founding, at each of the screen's values;
         11. the endowment's job, against the catalogue's own costs - and the
             rest borrowed on the build screen's bond (0.7.10): quoted for the
             gap, its cash covering it with the smallest face that does (one
             granule down does not), landing exactly that, on the books at
             BUILD_BOND_YEARS, the plant built; the page's note still quoted
             beside it.
       ===================================================================== */
    static void founding(GameFiles files) throws Exception {

        /* ---------------------------------------------------------------- 6 */
        System.out.println("\n--- 6. founding: the defaults, the presets and a custom city ---");

        Founding d = Founding.defaults();
        assertTrue("the defaults are the two constants",
                d.getCash() == Game.FOUNDING_CASH && d.getReserveUsd() == Game.FOUNDING_RESERVE_USD);
        assertTrue("...in the default world, Danzik, its money named after it",
                d.getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION
                        && d.getCityName().equals(Founding.DEFAULT_CITY_NAME)
                        && d.getCurrency().equals(Currency.fromCityName(Founding.DEFAULT_CITY_NAME)));
        assertTrue("the Standard preset is the constants",
                Founding.Preset.STANDARD.cash() == Game.FOUNDING_CASH
                        && Founding.Preset.STANDARD.reserveUsd() == Game.FOUNDING_RESERVE_USD
                        && Founding.Preset.of(Game.FOUNDING_CASH, Game.FOUNDING_RESERVE_USD) == Founding.Preset.STANDARD);
        assertTrue("...and Lean and Wealthy are their own constants",
                Founding.Preset.LEAN.cash() == Founding.LEAN_CASH
                        && Founding.Preset.LEAN.reserveUsd() == Founding.LEAN_RESERVE_USD
                        && Founding.Preset.WEALTHY.cash() == Founding.WEALTHY_CASH
                        && Founding.Preset.WEALTHY.reserveUsd() == Founding.WEALTHY_RESERVE_USD);

        Game plain = quietly(() -> { Game g = new Game(files); g.run(); return g; });
        assertTrue("a city founded on the defaults opens with exactly them",
                plain.getCash() == Game.FOUNDING_CASH
                        && plain.getForeignAccounts().getReservesUsd() == Game.FOUNDING_RESERVE_USD
                        && plain.getFoundingCash() == Game.FOUNDING_CASH
                        && plain.getFoundingReserveUsd() == Game.FOUNDING_RESERVE_USD);
        assertTrue("...named Danzik, in money named after it",
                plain.getCityName().equals(Founding.DEFAULT_CITY_NAME)
                        && plain.getCurrency().equals(Currency.fromCityName(Founding.DEFAULT_CITY_NAME)));

        java.util.List<Founding> cities = new java.util.ArrayList<>();
        for (Founding.Preset p : Founding.Preset.values()) {
            if (p != Founding.Preset.CUSTOM) {
                cities.add(Founding.named(Founding.DEFAULT_CITY_NAME, p, WorldEconomy.DEFAULT_MEAN_INFLATION));
            }
        }
        cities.add(Founding.custom("Arden", 37_500, 5_000, WorldEconomy.DEFAULT_MEAN_INFLATION));
        cities.add(Founding.custom("Arden", Founding.MIN_CASH, Founding.MIN_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION));
        cities.add(Founding.custom("Arden", Founding.MAX_CASH, Founding.MAX_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION));
        boolean opened = true, atTheRate = true, lived = true, onAdvances = true;
        for (Founding f : cities) {
            assertTrue("   fixture: " + f.getPreset().label() + " is a founding", f.problem() == null);
            Game g = quietly(() -> { Game c = new Game(files, f); c.run(); return c; });
            ForeignAccounts fx = g.getForeignAccounts();
            boolean exact = g.getCash() == f.getCash() && fx.getReservesUsd() == f.getReserveUsd()
                    && g.getFoundingCash() == f.getCash() && g.getFoundingReserveUsd() == f.getReserveUsd();
            boolean rate = fx.getRate() == ForeignAccounts.OPENING_RATE
                    && fx.getLifetimeIntervention() == f.getReserveUsd() * ForeignAccounts.OPENING_RATE;
            quietly(() -> g.simulateMonths(1));
            boolean month = g.getMonth() == 2 && audited(g);
            if (f.getPreset() == Founding.Preset.INSANE) {
                // Jerus's "Play runs on advances" (0.7.15): an Insane city lives its first month
                // without borrowing, its promises taking the treasury under nothing for the
                // central bank to advance at the next settle. (0.7.14's "Borrow first" held the
                // clock until it borrowed the village's invoice.)
                onAdvances &= g.getDebtManager().getDebt().size() == 1 && g.getCash() < 0;
            }
            System.out.printf("   %-8s $%,12.0fk and US$%,10.0fk: opened %s, month one %s%n",
                    f.getPreset().label(), f.getCash(), f.getReserveUsd(), exact && rate ? "exact" : "WRONG",
                    month ? "audited" : "NOT CLOSED");
            opened &= exact;
            atTheRate &= rate;
            lived &= month;
        }
        assertTrue("each preset and a custom founding opens with exactly its treasury and vault", opened);
        assertTrue("...the vault bought at the opening rate, booked as the purchase it is", atTheRate);
        assertTrue("...an Insane one lives it without borrowing, overdrawn for the central bank's advance", onAdvances);
        assertTrue("...and lives its first month with the audit closed", lived);

        // The ends of the bounds, played: every figure inside them founds a city that runs.
        for (Founding f : new Founding[] {
                Founding.custom("Arden", Founding.MIN_CASH, Founding.MIN_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION),
                Founding.custom("Arden", Founding.MAX_CASH, Founding.MAX_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION) }) {
            Game g = quietly(() -> { Game c = new Game(files, f); c.run(); return c; });
            boolean placed = g.buildStack(template(g, "House"), 10, false) == Game.BuildResult.SUCCESS
                    && g.buildStack(template(g, "Convenience Store"), 1, false) == Game.BuildResult.SUCCESS;
            boolean everyMonth = true;
            for (int m = 0; m < 24; m++) {
                quietly(() -> g.simulateMonths(1));
                everyMonth &= audited(g);
            }
            System.out.printf("   at $%,.0fk and US$%,.0fk: ten houses and a shop %s; month %d, %d people, $%,.0fk left%n",
                    f.getCash(), f.getReserveUsd(), placed ? "placed" : "REFUSED", g.getMonth(),
                    g.getPopulationManager().getPopulation(), g.getCash());
            assertTrue("a city at the " + (f.getCash() == Founding.MIN_CASH ? "floor" : "ceiling")
                    + " of the bounds places ten houses and a shop", placed);
            assertTrue("...and runs two years, every month audited", g.getMonth() == 25 && everyMonth);
        }

        // ...and Insane, the one founding under them (0.7.14): nothing to place a house with until it
        // borrows - the build screen's bond for the village's invoice, as a player would - then the same
        // ten houses and a shop, and the same two years.
        {
            Founding f = Founding.named(Founding.DEFAULT_CITY_NAME, Founding.Preset.INSANE, WorldEconomy.DEFAULT_MEAN_INFLATION);
            Game g = quietly(() -> { Game c = new Game(files, f); c.run(); return c; });
            boolean refused = g.buildStack(template(g, "House"), 10, false) != Game.BuildResult.SUCCESS;
            double invoice = Founding.whatItBuys(g.getBuildingManager().getTemplates(), 0, 0).village();
            quietly(() -> g.handleLongBondForCash(invoice, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
            boolean placed = g.buildStack(template(g, "House"), 10, false) == Game.BuildResult.SUCCESS
                    && g.buildStack(template(g, "Convenience Store"), 1, false) == Game.BuildResult.SUCCESS;
            boolean everyMonth = true;
            for (int m = 0; m < 24; m++) {
                quietly(() -> g.simulateMonths(1));
                everyMonth &= audited(g);
            }
            System.out.printf("   Insane: borrowed $%,.0fk for the village's invoice; ten houses and a shop %s; month %d,"
                            + " %d people, $%,.0fk left, owing $%,.0fk%n", invoice, placed ? "placed" : "REFUSED",
                    g.getMonth(), g.getPopulationManager().getPopulation(), g.getCash(),
                    g.getDebtManager().getAllPrincipal());
            assertTrue("an Insane city places nothing before it borrows", refused);
            assertTrue("...borrows the village's invoice on the build screen's bond and places ten houses and a shop",
                    placed);
            assertTrue("...and runs two years, every month audited", g.getMonth() == 25 && everyMonth);
        }

        Game again = quietly(() -> { Game g = new Game(files); g.run(); g.newGame(cities.get(0)); return g; });
        assertTrue("newGame() with a founding - the menu's door - founds exactly it",
                again.getCash() == cities.get(0).getCash()
                        && again.getForeignAccounts().getReservesUsd() == cities.get(0).getReserveUsd());

        boolean refused;
        try {
            new Game(files, Founding.custom("Arden", 0, Founding.LEAN_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION));
            refused = false;
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        assertTrue("an empty treasury is not a custom city: refused at the door", refused);
        Founding nothing = Founding.custom("Arden", 0, 0, WorldEconomy.DEFAULT_MEAN_INFLATION);
        assertTrue("...but nothing at all is the Insane preset, the one founding under the bounds",
                nothing.getPreset() == Founding.Preset.INSANE && nothing.problem() == null);
        assertTrue("...as is one under the floor or over the ceiling",
                Founding.custom("Arden", Founding.MIN_CASH * .99, 0, WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null
                        && Founding.custom("Arden", Founding.MAX_CASH * 1.01, 0, WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null);
        assertTrue("...and a vault below nothing or over its ceiling",
                Founding.custom("Arden", Game.FOUNDING_CASH, -1, WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null
                        && Founding.custom("Arden", Game.FOUNDING_CASH, Founding.MAX_RESERVE_USD * 1.01,
                                WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null);
        assertTrue("...and a city with no name, or a name too long for the title",
                Founding.custom("  ", Game.FOUNDING_CASH, 0, WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null
                        && Founding.custom("A".repeat(Founding.MAX_CITY_NAME_LENGTH + 1), Game.FOUNDING_CASH, 0,
                                WorldEconomy.DEFAULT_MEAN_INFLATION).problem() != null);

        /* ---------------------------------------------------------------- 7 */
        System.out.println("\n--- 7. the name, the money and the founding survive a save and a load ---");

        Founding arden = Founding.custom("Arden", 62_500, 12_500, .02)
                .withCurrency(Currency.typed("Arden crown", "arc"));
        Game saved = quietly(() -> {
            Game g = new Game(files, arden);
            g.run();
            g.buildStack(template(g, "House"), 20, false);
            g.buildStack(template(g, "Convenience Store"), 2, false);
            g.simulateMonths(14);
            return g;
        });
        assertTrue("fixture: Arden, in its crown, founded and lived in", saved.getMonth() == 15
                && saved.getCityName().equals("Arden") && saved.getCurrency().code().equals("ARC"));
        assertTrue("saved", quietly(() -> saved.saveGame(5, "Arden")).ok);
        Game back = quietly(() -> { Game g = new Game(files); g.loadGameSave(5); return g; });
        assertTrue("the city's name comes back", back.getCityName().equals("Arden"));
        assertTrue("...and its money, whole: name, plural, code and both symbols",
                back.getCurrency().equals(saved.getCurrency()));
        assertTrue("...and the treasury and vault it was founded with, not what it has now",
                back.getFoundingCash() == 62_500 && back.getFoundingReserveUsd() == 12_500
                        && back.getCash() != back.getFoundingCash());
        assertTrue("...and the world it was founded into, which the world's own save carries",
                back.getFounding().getMeanInflation() == .02 && back.getWorldEconomy().getMeanInflation() == .02);
        assertTrue("the slot list names the city", "Arden".equals(files.readHeader(5).getCityName()));

        String[] foundingKeys = { "cityName", "currencyName", "currencyPlural", "currencyCode",
                "currencySymbol", "currencyQualified", "foundingCash", "foundingReserveUsd" };
        com.google.gson.JsonObject json = com.google.gson.JsonParser
                .parseString(Files.readString(files.saveFile(5))).getAsJsonObject();
        boolean carried = true;
        for (String key : foundingKeys) {
            carried &= json.has(key);
            json.remove(key);
        }
        assertTrue("fixture: the save carried all eight of the founding's keys", carried);
        Files.writeString(files.saveFile(6), json.toString());
        Files.copy(files.historyFile(5), files.historyFile(6), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Game old = quietly(() -> { Game g = new Game(files); g.loadGameSave(6); return g; });
        assertTrue("fixture: the stripped save loads", old.getLoadFailure() == null && old.getMonth() == saved.getMonth());
        assertTrue("a save from before 0.7.10 loads as Danzik", old.getCityName().equals(Founding.DEFAULT_CITY_NAME));
        assertTrue("...in the Danzik dollar, every city's before: Danzik dollars, DZD, $ and D$",
                old.getCurrency().equals(Currency.DANZIK) && Currency.DANZIK.plural().equals("Danzik dollars")
                        && Currency.DANZIK.code().equals("DZD") && Currency.DANZIK.symbol().equals("$")
                        && Currency.DANZIK.qualifiedSymbol().equals("D$"));
        assertTrue("...founded with D$2.5B and US$1B, the Wealthy preset's",
                old.getFoundingCash() == Founding.WEALTHY_CASH && old.getFoundingReserveUsd() == Founding.WEALTHY_RESERVE_USD);
        assertTrue("...and otherwise the city it was: its own cash and vault",
                old.getCash() == back.getCash()
                        && old.getForeignAccounts().getReservesUsd() == back.getForeignAccounts().getReservesUsd());
        assertTrue("...and the slot list says Danzik too", Founding.DEFAULT_CITY_NAME.equals(files.readHeader(6).getCityName()));

        /* ---------------------------------------------------------------- 8 */
        System.out.println("\n--- 8. a currency named after its city, and one named by hand ---");

        Currency ard = Currency.fromCityName("Arden");
        assertTrue("Arden gives the Arden dollar, the Arden dollars", ard.name().equals("Arden dollar")
                && ard.plural().equals("Arden dollars"));
        assertTrue("...A$ beside a US dollar and $ alone, ARD", ard.qualifiedSymbol().equals("A$")
                && ard.symbol().equals(Currency.SYMBOL) && ard.code().equals("ARD"));
        String[][] edges = {
                { "Zürich", "ZUR", "Z$" },     // an accent folds to its letter
                { "Ørsted", "RST", "Ø$" },     // a letter with no A-Z under it is skipped for the code, kept as the initial
                { "St. Ives", "STI", "S$" },   // spaces and stops are not letters
                { "Ur", "URX", "U$" },         // short: padded with ISO's X
                { "Москва", "XXX", "М$" },     // no A-Z at all: XXX, ISO's "no currency"
                { "Usdane", "USA", "U$" },     // the world's code is skipped for the next letter
                { "U.S.D.", "USX", "U$" },     // ...or padded when there is none
                { "  arden  ", "ARD", "A$" },  // trimmed, and upper-cased
        };
        boolean edgesHold = true;
        for (String[] e : edges) {
            Currency c = Currency.fromCityName(e[0]);
            boolean ok = c.code().equals(e[1]) && c.qualifiedSymbol().equals(e[2]);
            System.out.printf("   %-10s -> %s, %s  %s%n", e[0], c.code(), c.qualifiedSymbol(), ok ? "" : "(expected " + e[1] + ", " + e[2] + ")");
            edgesHold &= ok;
        }
        assertTrue("the edges: accents, other scripts, stops, short names and the world's code", edgesHold);
        boolean neverUsd = true;
        for (String name : new String[] { "USD", "usd", "U S D", "Usdington", "Usd", "U-s-d", "Ü.S.D" }) {
            neverUsd &= !Currency.fromCityName(name).code().equals(Currency.FOREIGN_CODE);
        }
        assertTrue("the world's code is never derived", neverUsd);

        assertTrue("a derived and a typed code both skip national codes",
                Currency.codeProblem("cop") != null && Currency.cityCode("Bogota", "cop").equals("BOG")
                        && Currency.fromCityName("Eurville").code().equals("EUV")
                        && Currency.cityCode("Bogota", "br").equals("BR"));
        assertTrue("all vault codes including gold are reserved",
                ForeignAccounts.CODES.stream().allMatch(code -> Currency.codeProblem(code) != null)
                        && !Currency.deriveCode("Xauville").equals("XAU")
                        && Currency.cityCode("Bogota", "xau").equals("BOG"));
        try (WorldData data = WorldData.open(WorldData.locate())) {
            Nations n = new Nations(data, Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
            assertTrue("every nation's quote is the last historical year's and its code is reserved",
                    FoundingMoney.countries().size() == n.count() && FoundingMoney.countries().stream().allMatch(q -> {
                        Nations.Year y = n.year(n.index(q.iso3()), Nations.HISTORY_LAST_YEAR);
                        return q.code().equals(y.money()) && q.rate() == y.rateToUsd() && Currency.codeProblem(q.code()) != null;
                    }));
            assertTrue("a click on Bogota without a place name reaches Colombia",
                    FoundingMoney.at(null, 4.5984, -74.0853).iso3().equals("COL"));
        }

        Currency crown = Currency.typed("crown", "arc");
        assertTrue("typed by hand: its name, an s for the plural, and the code upper-cased",
                crown != null && crown.name().equals("crown") && crown.plural().equals("crowns") && crown.code().equals("ARC"));
        assertTrue("...written $ alone and its initial and $ beside a US dollar",
                crown.symbol().equals(Currency.SYMBOL) && crown.qualifiedSymbol().equals("C$"));
        Currency pesos = Currency.typed("pesos", "PES");
        assertTrue("...a name that ends in s is its own plural", pesos != null && pesos.plural().equals("pesos"));
        assertTrue("the world's code is never accepted, in any case",
                Currency.codeProblem(Currency.FOREIGN_CODE) != null && Currency.codeProblem("usd") != null
                        && Currency.typed("crown", Currency.FOREIGN_CODE) == null);
        assertTrue("...nor a code that is not exactly three letters A to Z",
                Currency.codeProblem("AR") != null && Currency.codeProblem("ARDE") != null
                        && Currency.codeProblem("AR1") != null && Currency.codeProblem("ÅRD") != null
                        && Currency.codeProblem("ARD") == null);
        assertTrue("...nor a name with no letter in it", Currency.nameProblem("") != null
                && Currency.nameProblem("123") != null && Currency.nameProblem("crown") == null);
        assertTrue("a founding in the world's money is no founding",
                Founding.custom("Arden", Game.FOUNDING_CASH, 0, WorldEconomy.DEFAULT_MEAN_INFLATION)
                        .withCurrency(new Currency("dollar", "dollars", Currency.FOREIGN_CODE, "$", "U$")).problem() != null);
        assertTrue("the foreign money stays the US dollar, US$, USD",
                Currency.FOREIGN_NAME.equals("US dollar") && Currency.FOREIGN_SYMBOL.equals("US$")
                        && Currency.FOREIGN_CODE.equals("USD"));

        /* ---------------------------------------------------------------- 9 */
        System.out.println("\n--- 9. a second city carries nothing of the first ---");

        Game first = quietly(() -> { Game g = new Game(files, arden); g.run(); g.simulateMonths(3); return g; });
        Game second = quietly(() -> { Game g = new Game(files); g.run(); return g; });
        assertTrue("a city founded on the defaults beside Arden is Danzik, in its own money",
                isDefault(second));
        assertTrue("...and Arden is still Arden, in its crown, with its own founding",
                first.getCityName().equals("Arden") && first.getCurrency().equals(arden.getCurrency())
                        && first.getFoundingCash() == 62_500 && first.getWorldEconomy().getMeanInflation() == .02);
        quietly(() -> first.newGame());
        assertTrue("Start New Game on Arden's own object founds Danzik on the defaults, nothing of Arden's",
                isDefault(first));
        Game reloaded = quietly(() -> { Game g = new Game(files); g.loadGameSave(5); g.newGame(); return g; });
        assertTrue("...and after loading Arden: its name, its money and its world all left behind",
                isDefault(reloaded));

        /* --------------------------------------------------------------- 10 */
        System.out.println("\n--- 10. the world is chosen at founding ---");

        // The founding screen's five chips went in WN4 (D29: the in-game US$ inflates on the US's path), but a Founding keeps its mean and the
        // walk, which a city with no world file meets, takes it: the means the chips offered still found and still save.
        final double[] means = { 0, WorldEconomy.DEFAULT_MEAN_INFLATION, .02, .0333, .05 };
        boolean everyChip = true, backcast = true, defaultOffered = false;
        for (double m : means) {
            Game w = quietly(() -> { Game g = new Game(files,
                    Founding.named(Founding.DEFAULT_CITY_NAME, Founding.Preset.STANDARD, m)); g.run(); return g; });
            everyChip &= w.getWorldEconomy().getMeanInflation() == m && w.getFounding().getMeanInflation() == m;
            backcast &= Math.abs(w.getWorldEconomy().realisedInflation() - m) < 1e-12;
            defaultOffered |= m == WorldEconomy.DEFAULT_MEAN_INFLATION;
        }
        assertTrue("founding at each of the means the screen once offered sets the world's mean", everyChip);
        assertTrue("...and back-casts its first year at that mean", backcast);
        assertTrue("...and the default is among them", defaultOffered);
        assertTrue("...and the founding with nothing chosen, which is every new city's now, is at the default mean",
                Founding.defaults().getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION);
        double far = means[means.length - 1];
        Game switched = quietly(() -> {
            Game g = new Game(files, Founding.named(Founding.DEFAULT_CITY_NAME, Founding.Preset.STANDARD, far));
            g.run();
            g.simulateMonths(2);
            g.newGame(Founding.named(Founding.DEFAULT_CITY_NAME, Founding.Preset.STANDARD, 0));
            return g;
        });
        assertTrue("a new city after a " + far * 100 + "% one is back-cast at its own world, not the last city's",
                switched.getWorldEconomy().getMeanInflation() == 0
                        && Math.abs(switched.getWorldEconomy().realisedInflation()) < 1e-12);

        /* --------------------------------------------------------------- 11 */
        System.out.println("\n--- 11. the endowment's job, against the catalogue ---");

        Founding.Buys buys = plain.whatItBuys(Game.FOUNDING_CASH, Game.FOUNDING_RESERVE_USD);
        System.out.printf("   Standard: $%,.0fk; the village $%,.0fk, leaving $%,.0fk%n",
                Game.FOUNDING_CASH, buys.village(), buys.leftAfterVillage());
        for (Founding.Work w : buys.works()) {
            System.out.printf("   %-24s $%,10.0fk  %s%n", w.name(), w.cost(),
                    w.fitsInCash() ? "in cash" : String.format("a bond for $%,.0fk", w.bondNeeded()));
        }

        StringBuilder fit = new StringBuilder();
        for (Founding.Work w : buys.inCash()) fit.append(fit.length() == 0 ? "" : ", ").append(w.name());
        System.out.println("   in cash after the village, each on its own: " + (fit.length() == 0 ? "none" : fit));
        assertTrue("(a) the Standard treasury pays for the village and at least one of the first works",
                !buys.inCash().isEmpty());
        // The brief's two examples, measured and printed rather than asserted - see the project's founding-a-city.md.
        double water = cost(buys, "Water Treatment Plant"), school = cost(buys, "Elementary School"),
               police = cost(buys, "Police Station");
        System.out.printf("   ...the water plant alone: $%,.0fk against $%,.0fk left - %s%n",
                water, buys.leftAfterVillage(), water <= buys.leftAfterVillage() ? "fits" : "does NOT fit");
        System.out.printf("   ...a school and a police station: $%,.0fk against $%,.0fk left - %s%n",
                school + police, buys.leftAfterVillage(),
                school + police <= buys.leftAfterVillage() ? "fits" : "does NOT fit");

        boolean restNeedABond = !buys.inCash().isEmpty();
        for (Founding.Work w : buys.inCash()) {
            double others = 0;
            for (Founding.Work o : buys.works()) if (o != w) others += o.cost();
            restNeedABond &= others > buys.leftAfterVillage() - w.cost();
        }
        assertTrue("(b) ...and not the others as well: after any one of them, the rest need a bond", restNeedABond);

        /*
         * EP2: the village and (c) run on both paths, Random (the default, Nations.DEFAULT_PATH) and Historical. EP1 had pinned them to
         * Historical because on Random the water-plant bond overshot the gap by $1,109k against a single-gap bound of $112k: the gap is the
         * city's after a year, the auction's coupon steps an eighth in a sawtooth of the face (the XR1 note and the sawtooth below), so whether
         * the quote lands within a granule of it depends on where the gap falls on the tooth, and on Random that is a draw of the world's
         * prices, keyed by calendar year, which the calendar's move to 1900 moved. The assertion no longer rests on that bound: BA1 (2026-11-04)
         * rests it on the auction's smallest-face promise (the face one granule down does not cover the gap), which holds wherever the gap
         * falls on the tooth, and the overshoot is printed, not asserted. So a path can run it; each assertion's label ends with the path.
         */
        for (Nations.Path path : new Nations.Path[] { Nations.Path.RANDOM, Nations.Path.HISTORICAL }) {
            endowmentBuysAndBorrows(files, buys, path);
        }
    }

    /**
     * Section 11's village and (c), the water plant's bond, on one path of the founding (EP2: Random and Historical, both at Nations.DEFAULT_SEED).
     * Each assertion's label ends with the path's name.
     */
    static void endowmentBuysAndBorrows(GameFiles files, Founding.Buys buys, Nations.Path path) throws Exception {
        String on = path == Nations.Path.RANDOM ? "Random" : "Historical";
        String tag = " (" + on + ")";
        System.out.println("   on the " + on + " path:");

        // The getter is the invoice: a new city is charged exactly this for the village.
        Game v = quietly(() -> { Game g = new Game(files, Founding.defaults().withPath(path, Nations.DEFAULT_SEED)); g.run(); return g; });
        // XR1 (2026-10-21): this section measures what the founding endowment buys and a bond sized to a gap,
        // not the currency. Under THE FLOAT the D$ falls from 1.00 to 0.77 in the year the fixture waits, which
        // moves the gap to a face where the auction's coupon steps an eighth (an $800k tooth in the proceeds,
        // see the sawtooth below) and the quote overshot by $682k, so the rate is held where the founding leaves it.
        v.getForeignAccounts().pinRate(v.getForeignAccounts().getRate());
        v.getLandManager().setOwnedSqFt(30_000_000);
        double before = v.getCash();
        boolean villagePlaced = true;
        for (String[] order : Founding.VILLAGE) {
            villagePlaced &= v.buildStack(template(v, order[0]), Integer.parseInt(order[1]), false)
                    == Game.BuildResult.SUCCESS;
        }
        assertTrue("fixture: a new city places the founding village" + tag, villagePlaced);
        close("...and is charged for it exactly what whatItBuys() says" + tag, before - v.getCash(), buys.village(), 1e-6);
        double worstWork = 0;
        for (Founding.Work w : buys.works()) {
            worstWork = Math.max(worstWork, Math.abs(v.quoteBuild(template(v, w.name()), 1).total - w.cost()));
        }
        close("...and quoted for each first work exactly what it says, the yard spent" + tag, worstWork, 0, 1e-6);

        /*
         * (c) the city borrows for the rest, from the build screen, and gets
         * it - on the page's bond (0.7.10), as its button books it:
         * quoteLongBondForCash() for Game.buildFundingGap(), at
         * BUILD_BOND_YEARS in BUILD_BOND_GRANULE. This used to ask
         * quoteLongBond() for the gap and five per cent, a guess: its cash
         * passed the gap by D$1.0M. The bond is sized now, so what is asserted
         * below is the model's own promise: the smallest face, a granule at a
         * time, that covers the gap - one granule down does not.
         */
        quietly(() -> v.simulateMonths(12));
        BuildingsTemplate plant = template(v, "Water Treatment Plant");
        Game.BuildResult asked = v.buildStack(plant, 1, false);
        assertTrue("(c) fixture: a year on, the water plant is more than its treasury holds" + tag,
                asked == Game.BuildResult.NEEDS_FUNDING);
        double gap = v.buildFundingGap(plant, 1);
        close("(c) the page's gap is the plant's invoice less the treasury" + tag,
                gap, v.calculateTotalCost(plant, 1) - v.getCash(), 0);
        assertTrue("(c) the page's bond is at one of the five maturities" + tag,
                LongTermBond.isIssuable(Game.BUILD_BOND_YEARS));

        // The page's other offer, quoted only - a quote books nothing - so the
        // note is held to the very gap the bond is. Its own path, borrowing
        // for roads and getting them, is CreditCheck's, and unchanged.
        DebtQuote note = v.quoteTBill(gap, Game.BUILD_NOTE_MONTHS, 1000.0);
        assertTrue("(c) the page's note is still quoted: six months, covering the gap" + tag,
                "Note".equals(note.instrument()) && note.duration() == Game.BUILD_NOTE_MONTHS
                        && note.cashReceived() >= gap);

        DebtQuote quote = v.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE);
        double over = quote.cashReceived() - gap;
        double bound = Game.BUILD_BOND_GRANULE + v.costOfIssuance(quote.faceValue());
        System.out.printf("   month %d: short $%,.0fk%n", v.getMonth(), gap);
        System.out.printf("   the note: $%,.0fk of face at %.2f%%, brings $%,.0fk, all due in %d months%n",
                note.faceValue(), note.marketRate() * 100, note.cashReceived(), note.duration());
        System.out.printf("   the %d-year bond: $%,.0fk of face at %.2f%% (coupon %.2f%%), brings $%,.0fk,"
                        + " $%,.2fk over the gap (bound $%,.2fk), $%,.0fk a month%n",
                quote.duration(), quote.faceValue(), quote.marketRate() * 100, quote.couponRate() * 100,
                quote.cashReceived(), over, bound, quote.monthlyInterest());
        assertTrue("(c) a Standard city short of the water plant is quoted the bond" + tag,
                !quote.isEmpty() && "Term".equals(quote.instrument())
                        && quote.duration() == Game.BUILD_BOND_YEARS);
        assertTrue("...whose cash covers the gap" + tag, over >= 0);
        /*
         * ...WITH THE SMALLEST FACE THAT DOES (BA1, 2026-11-04; the orchestrator's call on BA1's notes): the face one granule
         * down does not cover the gap. This was "by no more than one issue granule plus the fees", which holds only where
         * the gap falls between the jumps of the proceeds' sawtooth: a new line's coupon is the stop rounded down to an eighth
         * (D2, below), so proceeds can jump by more than a granule between two faces a granule apart. BA1's gap a year on
         * landed on a jump - one granule down 9.67k short, the face that covers 52.43k over against a bound of 2.90k - and
         * the overshoot there, up to about 1.4% of the borrowing, is a known property of the solver: printed, not asserted.
         */
        DebtQuote downOne = v.quoteLongBond(quote.faceValue() - 1.5 * Game.BUILD_BOND_GRANULE, Game.BUILD_BOND_YEARS,
                Game.BUILD_BOND_GRANULE);
        System.out.printf("   one granule down: $%,.2fk of face brings $%,.2fk, $%,.2fk short of the gap; the bond's overshoot,"
                        + " $%,.2fk, is %.2f%% of the gap (one granule and the fees: $%,.2fk)%n",
                downOne.faceValue(), downOne.cashReceived(), gap - downOne.cashReceived(), over, 100 * over / gap, bound);
        assertTrue("...with the smallest face that does: the face one granule down does not cover it" + tag, downOne.cashReceived() < gap);
        // ...and not by the luck of one size: the cent the note's proceeds
        // were rounded short by (CreditCheck section 9) is met here too.
        // CD2: a quote can be short - the bids at the cap do not reach it (the 5,000,000 asks are over the bank's
        // capital room) - and is asserted as such; and a new line's coupon is the stop rounded down to an eighth
        // (D2), so proceeds are a sawtooth in face and "within a granule" gives way to what the solver promises:
        // the smallest face that covers the ask.
        int missed = 0, shortOnes = 0, sized = 0;
        for (int years : LongTermBond.MATURITIES) {
            for (double ask : new double[]{50, 1_000, 20_000, gap, 205_000, 5_000_000}) {
                DebtQuote q = v.quoteLongBondForCash(ask, years, Game.BUILD_BOND_GRANULE);
                if (q.isShort()) {
                    shortOnes++;
                    Auction.Result r = q.auction();
                    if (!(r.sold() < r.ask().face() && r.shortSale() && q.faceValue() == r.sold()
                            && q.cashReceived() < ask)) missed++;
                    continue;
                }
                sized++;
                // FC1: the face one granule down is asked for by a granule and a half, so that the model's own rounding up
                // (ceil(amount / granule) * granule) lands on that face and never back on q's: with the granule not exactly
                // representable (2.588...), q.faceValue() - granule can be a hair above the grid point below it and round up
                // to q's own face - which "smaller" then is, and covers the ask alike (the gap a year on moved with FC1's premium
                // on the plant, onto two maturities where it did). Same face as before, the floating point out of it.
                DebtQuote smaller = v.quoteLongBond(q.faceValue() - 1.5 * Game.BUILD_BOND_GRANULE, years, Game.BUILD_BOND_GRANULE);
                if (q.cashReceived() < ask || smaller.cashReceived() >= ask) missed++;
            }
        }
        System.out.printf("   %d of the quotes sized to their cash (each the smallest face that covers it), %d short at the cap%n",
                sized, shortOnes);
        assertTrue("...and so at every maturity and size, not this one alone: a short quote is asserted short, and any other covers its"
                + " ask with the smallest face that does" + tag, missed == 0 && shortOnes > 0 && sized > 0);

        int paperBefore = v.getDebtManager().getDebt().size();
        double cashBefore = v.getCash();
        quietly(() -> v.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
        assertTrue("(c) a new city borrowing for it gets it: the bond issues" + tag,
                v.getDebtManager().getDebt().size() == paperBefore + 1);
        close("...and lands exactly the cash it was quoted" + tag, v.getCash() - cashBefore, quote.cashReceived(), 1e-6);
        Debt paper = v.getDebtManager().getDebt().get(v.getDebtManager().getDebt().size() - 1);
        assertTrue("...on the books as a term bond of BUILD_BOND_YEARS, at the face quoted" + tag,
                paper instanceof LongTermBond && paper.getDuration() == Game.BUILD_BOND_YEARS * 12
                        && paper.getFaceValue() == quote.faceValue());
        assertTrue("...and the plant is ordered" + tag, v.buildStack(plant, 1, false) == Game.BuildResult.SUCCESS);
        boolean closedEveryMonth = true;
        int waited = 0;
        while (v.getBuildingManager().countByName("Water Treatment Plant") < 1 && waited < 600) {
            quietly(() -> v.simulateMonths(1));
            closedEveryMonth &= audited(v);
            waited++;
        }
        System.out.printf("   built in %d months, the audit closed every one: %s%n", waited, closedEveryMonth);
        assertTrue("...and built" + tag, v.getBuildingManager().countByName("Water Treatment Plant") == 1);
        assertTrue("...and every month of it the audit closed" + tag, closedEveryMonth);
    }

    /** A first work's invoice, by name. */
    static double cost(Founding.Buys buys, String name) {
        for (Founding.Work w : buys.works()) if (w.name().equals(name)) return w.cost();
        throw new IllegalStateException(name);
    }

    /** Everything a founding on the defaults is, and nothing a previous city was. */
    static boolean isDefault(Game g) {
        return g.getCityName().equals(Founding.DEFAULT_CITY_NAME)
                && g.getCurrency().equals(Currency.fromCityName(Founding.DEFAULT_CITY_NAME))
                && g.getFoundingCash() == Game.FOUNDING_CASH && g.getFoundingReserveUsd() == Game.FOUNDING_RESERVE_USD
                && g.getCash() == Game.FOUNDING_CASH
                && g.getForeignAccounts().getReservesUsd() == Game.FOUNDING_RESERVE_USD
                && g.getWorldEconomy().getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION;
    }

    /** The month's money audit closed, and nothing moved after it struck - LongPlaytest's two tests. */
    static boolean audited(Game g) {
        MoneyAudit.Result money = g.getLastMoneyAudit();
        boolean conserved = Math.abs(money.residual) <= MoneyAudit.CENT || money.relative() <= 1e-7;
        return conserved && Math.abs(g.getPostAuditDrift()) <= MoneyAudit.CENT;
    }

    /* =====================================================================
       12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13)

       Jerus: "the dial should default when you start a game on the
       automatic, aka not your hand", and the treasury's rollover "default
       toggles on" (Rollover). What has to hold:
         - both ways Game.newGame() founds - on the defaults, which was
           "Found with defaults" until 0.7.21, and on the founding screen's
           own choices - found on the autopilot, rolling in the same structure;
         - a city built bare, through the constructor, as the harnesses and
           the playtest build theirs, keeps the hand on the dial and rolls
           nothing: they state their own settings over it;
         - a save keeps what it saved: a player's hand on the dial comes back
           a hand, the autopilot comes back the autopilot, and a save from
           before either key - no autopilot, no rollover - loads with the
           hand on the dial and rolling nothing, as it was played.

       A city founded the 1900 way - the founding screen's "1900" chip since R1d -
       has its central bank open from the founding since OP1, as every lever
       is, so the rule has the dial from the first month, a save reloads with
       it there, and the player's hand can take it in that month (from R0f to
       OP1 the rule waited for the bank, March 1935).
       ===================================================================== */
    static void theDialAndTheRollover(GameFiles files) throws Exception {
        System.out.println("\n--- 12. the dial and the rollover a player founds with ---");

        Game defaults = new Game(files);
        quietly(() -> defaults.newGame());
        assertTrue("\"Found with defaults\": the dial is the autopilot's", defaults.getDebtManager().isAutopilot());
        assertTrue("...and the treasury rolls what falls due in the same structure",
                defaults.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE);
        Game chosen = new Game(files);
        quietly(() -> chosen.newGame(Founding.named("Arden", Founding.Preset.LEAN,
                WorldEconomy.DEFAULT_MEAN_INFLATION)));
        assertTrue("the founding screen's own city, likewise",
                chosen.getDebtManager().isAutopilot() && chosen.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE);
        Game bare = new Game(files);
        quietly(bare::run);
        assertTrue("a city built bare keeps the hand on the dial and rolls nothing, for its builder to state",
                !bare.getDebtManager().isAutopilot() && bare.getRolloverMode() == Rollover.Mode.MANUAL);

        quietly(defaults::toggleNextMonth);
        assertTrue("fixture: a month played on the autopilot", defaults.getDebtManager().isAutopilot());
        defaults.getDebtManager().takeTheDial(.04);
        assertTrue("fixture: the player's hand takes the dial", !defaults.getDebtManager().isAutopilot());
        assertTrue("saved", defaults.saveGame(10, "a hand on the dial").ok);
        Game[] back = new Game[1];
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(10); });
        assertTrue("a save with the hand on the dial reloads with the hand on it",
                !back[0].getDebtManager().isAutopilot()
                        && Math.abs(back[0].getDebtManager().getPolicyRate() - .04) < 1e-12);

        Game onIt = new Game(files);
        quietly(() -> onIt.newGame());
        onIt.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL);
        assertTrue("saved", onIt.saveGame(10, "the autopilot").ok);
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(10); });
        assertTrue("...one on the autopilot reloads on it", back[0].getDebtManager().isAutopilot());
        assertTrue("...and its rollover as it was set", back[0].getRolloverMode() == Rollover.Mode.TWELVE_MONTH_BILL);

        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(10))).getAsJsonObject();
        assertTrue("fixture: the save carried both keys", json.has("policyAutopilot") && json.has("rolloverMode"));
        for (String key : new String[] { "policyAutopilot", "rolloverMode", "rolloverLedger", "rolloverRecord" }) {
            json.remove(key);
        }
        Files.writeString(files.saveFile(10), new com.google.gson.Gson().toJson(json));
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(10); });
        assertTrue("fixture: the older save loads", back[0].getLoadFailure() == null);
        assertTrue("a save from before either key loads with the hand on the dial",
                !back[0].getDebtManager().isAutopilot());
        assertTrue("...and rolls nothing, as it was played", back[0].getRolloverMode() == Rollover.Mode.MANUAL);

        // R1d: the founding screen's own city on its "1900" chip. Since OP1 its bank is open from the founding, as every lever is, so the rule
        // has the dial from the first month, as in a city founded the default way (from R0f to OP1 it waited for March 1935).
        Founding opened = Founding.named("Arden", Founding.Preset.LEAN, WorldEconomy.DEFAULT_MEAN_INFLATION).withUnfitted(true);
        Game old = new Game(files);
        quietly(() -> old.newGame(opened));
        assertTrue("fixture: the founding screen's city founded the 1900 way, on its \"1900\" chip", old.foundedUnfitted());
        assertTrue("a 1900 city: the bank is open from the founding, so the rule has the dial from the first month",
                old.getDebtManager().isAutopilot());
        assertTrue("...and it rolls in the same structure", old.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE);
        assertTrue("saved", old.saveGame(10, "a 1900 city's rule").ok);
        quietly(() -> { back[0] = new Game(files); back[0].loadGameSave(10); });
        assertTrue("...and its save reloads with the rule on the dial", back[0].getLoadFailure() == null && back[0].getDebtManager().isAutopilot());
        old.getDebtManager().takeTheDial(.04);
        assertTrue("the player's hand takes the dial from the rule in the first month, at 4%",
                Math.abs(old.getDebtManager().getPolicyRate() - .04) < 1e-12 && !old.getDebtManager().isAutopilot());
    }

    /* =====================================================================
       13. THE GROUND IT STANDS ON (0.7.56, batch J1a)

       The founding record carries the seed of the city's World (the
       project's spec-land.md). What has to hold:
         - the defaults, every preset and a custom founding stand on
           Founding.DEFAULT_WORLD_SEED, so every harness and the playtest
           found on one world;
         - a founding on another world founds a city on it, and its World is
           that seed's, shared; a typed currency keeps the seed;
         - a save keeps it; a save from before 0.7.56 reads the seed derived
           from its name, founding treasury, ground and month, the same on
           every load, and its next save keeps it;
         - Start New Game leaves it behind (the snapshot sweeps it too);
         - the founding screen's dice rolls 1 to ROLLED_SEED_MAX, and a typed
           seed is read as a whole number or not at all.
       ===================================================================== */
    static void theWorldsSeed(GameFiles files) throws Exception {
        System.out.println("\n--- 13. the ground a city stands on ---");

        boolean presets = Founding.defaults().getWorldSeed() == Founding.DEFAULT_WORLD_SEED;
        for (Founding.Preset p : Founding.Preset.values()) {
            if (p != Founding.Preset.CUSTOM) {
                presets &= Founding.named("Arden", p, WorldEconomy.DEFAULT_MEAN_INFLATION).getWorldSeed()
                        == Founding.DEFAULT_WORLD_SEED;
            }
        }
        presets &= Founding.custom("Arden", Game.FOUNDING_CASH, 0, WorldEconomy.DEFAULT_MEAN_INFLATION).getWorldSeed()
                == Founding.DEFAULT_WORLD_SEED;
        assertTrue("the defaults, every preset and a custom city: the default world", presets);
        Game plain = quietly(() -> { Game g = new Game(files); g.run(); return g; });
        assertTrue("...and a city founded on the defaults stands on it", plain.getWorldSeed() == Founding.DEFAULT_WORLD_SEED
                && plain.getFounding().getWorldSeed() == Founding.DEFAULT_WORLD_SEED);

        long seed = 77;
        Founding elsewhere = Founding.custom("Arden", 62_500, 12_500, .02).withWorldSeed(seed)
                .withCurrency(Currency.typed("Arden crown", "ARC"));
        assertTrue("fixture: a founding on world " + seed + ", its money named by hand",
                elsewhere.problem() == null && elsewhere.getWorldSeed() == seed);
        Game g77 = quietly(() -> { Game g = new Game(files, elsewhere); g.run(); return g; });
        assertTrue("a city founded on another world stands on it", g77.getWorldSeed() == seed
                && g77.getFounding().getWorldSeed() == seed);
        assertTrue("...and its World is that seed's, the one every asker shares",
                g77.getWorld().seed() == seed && g77.getWorld() == World.of(seed));
        World w77 = World.of(seed);
        assertTrue("...and its land is on it: a centre round that world's founding site (0.7.57)",
                g77.getCityLand().seed() == seed && g77.getCityLand().siteX() == w77.foundingX()
                        && g77.getCityLand().siteY() == w77.foundingY());
        assertTrue("...while the founding's other choices are as they were",
                g77.getCityName().equals("Arden") && g77.getCurrency().code().equals("ARC") && g77.getFoundingCash() == 62_500);

        quietly(() -> g77.simulateMonths(2));
        assertTrue("saved", quietly(() -> g77.saveGame(7, "on world 77")).ok);
        com.google.gson.JsonObject json = com.google.gson.JsonParser
                .parseString(Files.readString(files.saveFile(7))).getAsJsonObject();
        assertTrue("the save carries the seed", json.has("worldSeed") && json.get("worldSeed").getAsLong() == seed);
        Game back = quietly(() -> { Game g = new Game(files); g.loadGameSave(7); return g; });
        assertTrue("...and the city it loads stands on the same world", back.getWorldSeed() == seed
                && back.getWorld() == World.of(seed));

        json.remove("worldSeed");
        Files.writeString(files.saveFile(8), json.toString());
        Files.copy(files.historyFile(7), files.historyFile(8), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        long derived = Founding.derivedWorldSeed(json.get("cityName").getAsString(), json.get("foundingCash").getAsDouble(),
                json.get("landOwned").getAsDouble(), json.get("month").getAsInt());
        Game old = quietly(() -> { Game g = new Game(files); g.loadGameSave(8); return g; });
        Game oldAgain = quietly(() -> { Game g = new Game(files); g.loadGameSave(8); return g; });
        assertTrue("fixture: the save without the seed loads", old.getLoadFailure() == null && old.getMonth() == g77.getMonth());
        assertTrue("a save from before 0.7.56 reads the seed its name, treasury, ground and month make",
                old.getWorldSeed() == derived && derived != seed && derived != Founding.DEFAULT_WORLD_SEED);
        assertTrue("...the same one on every load", oldAgain.getWorldSeed() == derived);
        assertTrue("saved", quietly(() -> old.saveGame(8, "derived")).ok);
        assertTrue("...and its next save keeps it", com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(8)))
                .getAsJsonObject().get("worldSeed").getAsLong() == derived);
        assertTrue("a save one month on derives another: the month is in it",
                Founding.derivedWorldSeed("Arden", 62_500, json.get("landOwned").getAsDouble(), json.get("month").getAsInt() + 1)
                        != derived);

        quietly(() -> back.newGame());
        assertTrue("Start New Game after a city on world " + seed + " founds on the default world",
                back.getWorldSeed() == Founding.DEFAULT_WORLD_SEED && isDefault(back));

        boolean inRange = true;
        java.util.Set<Long> rolled = new java.util.HashSet<>();
        for (int i = 0; i < 1000; i++) {
            long r = Founding.rollWorldSeed();
            inRange &= r >= 1 && r <= Founding.ROLLED_SEED_MAX;
            rolled.add(r);
        }
        assertTrue("the dice rolls 1 to ROLLED_SEED_MAX (" + rolled.size() + " different of 1,000)", inRange && rolled.size() > 990);
        assertTrue("a typed seed is a whole number: 4127, 1,234, -5",
                Long.valueOf(4127).equals(Founding.parseWorldSeed("4127"))
                        && Long.valueOf(1234).equals(Founding.parseWorldSeed(" 1,234 "))
                        && Long.valueOf(-5).equals(Founding.parseWorldSeed("-5")));
        assertTrue("...and nothing else: a word, a fraction, nothing, past a long",
                Founding.parseWorldSeed("Arden") == null && Founding.parseWorldSeed("1.5") == null
                        && Founding.parseWorldSeed("") == null && Founding.parseWorldSeed(null) == null
                        && Founding.parseWorldSeed("99999999999999999999") == null);
    }

    /* =====================================================================
       14. THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2
       and 6)

       A founding's world is its key, and the founding screen offers the real
       Earth round a spot. What has to hold:
         - the defaults and every preset stand on a generated world: no kind
           but GENERATED, no spot (NaN), no data;
         - onEarth() puts a founding on the Earth round a spot, its data the
           game's (EarthData.EARTH_2), its seed and every other choice kept;
         - a city founded on the Earth - Rotterdam's window of EarthCheck's
           fixture - stands on that world: its World the key's, its land the
           snap's site, its record the spot; a save keeps the four fields and
           a load reads the same key;
         - a spot in the sea is a problem() in the founding card's words, and
           the game will not found it, the city on screen left as it was;
         - Start New Game after an Earth city founds on the default generated
           world, the snapshot sweeping the kind with the rest.
       ===================================================================== */
    static void theRealEarth(GameFiles files) throws Exception {
        System.out.println("\n--- 14. the real Earth ---");
        boolean generated = true;
        for (Founding.Preset p : Founding.Preset.values()) {
            if (p == Founding.Preset.CUSTOM) continue;
            Founding f = Founding.named("Arden", p, WorldEconomy.DEFAULT_MEAN_INFLATION);
            generated &= !f.isOnEarth() && f.getWorldKind() == World.Kind.GENERATED && Double.isNaN(f.getEarthLat())
                    && Double.isNaN(f.getEarthLon()) && f.getEarthData() == null;
        }
        assertTrue("the defaults and every preset stand on a generated world: no spot, no data", generated
                && !Founding.defaults().isOnEarth());
        Founding there = Founding.custom("Arden", 62_500, 12_500, .02).withWorldSeed(77).onEarth(51.9, 4.5);
        assertTrue("onEarth() puts a founding on the Earth round a spot, the game's data, its seed and choices kept",
                there.isOnEarth() && there.getWorldKind() == World.Kind.EARTH && there.getEarthLat() == 51.9 && there.getEarthLon() == 4.5
                        && EarthData.EARTH_2.equals(there.getEarthData()) && there.getWorldSeed() == 77
                        && there.getCityName().equals("Arden") && there.getCash() == 62_500);

        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
        assertTrue("fixture: EarthCheck's fixture is beside the classes", fixture != null);
        if (fixture == null) return;
        String id = EarthTerrain.use(EarthData.of(fixture));
        double lat = 51.90625, lon = 4.48125;
        World.Key key = World.Key.earth(Founding.DEFAULT_WORLD_SEED, lat, lon, id);
        Founding rotterdam = Founding.named("Rotterdam", Founding.Preset.STANDARD, WorldEconomy.DEFAULT_MEAN_INFLATION).withWorldKey(key);
        assertTrue("fixture: Rotterdam's spot on the fixture has no problem", rotterdam.problem() == null);
        Game g = quietly(() -> { Game x = new Game(files, rotterdam); x.run(); return x; });
        World w = World.of(key);
        assertTrue("a city founded on the Earth stands on it: its World the key's, its land the snap's site",
                g.getWorld() == w && w.isEarth() && g.getCityLand().key().equals(key)
                        && g.getCityLand().siteX() == w.foundingX() && g.getCityLand().siteY() == w.foundingY());
        assertTrue("...its record the spot and the data", g.getFounding().isOnEarth() && g.getFounding().getEarthLat() == lat
                && g.getFounding().getEarthLon() == lon && id.equals(g.getFounding().getEarthData()));
        quietly(() -> g.simulateMonths(2));
        assertTrue("saved", quietly(() -> g.saveGame(9, "on Earth")).ok);
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(9))).getAsJsonObject();
        assertTrue("the save carries the kind, the spot and the data", json.get("worldKind").getAsString().equals(World.Kind.EARTH.name())
                && json.get("earthLat").getAsDouble() == lat && json.get("earthLon").getAsDouble() == lon
                && json.get("earthData").getAsString().equals(id));
        Game back = quietly(() -> { Game x = new Game(files); x.loadGameSave(9); return x; });
        assertTrue("...and the city it loads stands on the same Earth", back.getLoadFailure() == null
                && back.getFounding().getWorldKey().equals(key) && back.getWorld() == w);

        World.Key sea = World.Key.earth(Founding.DEFAULT_WORLD_SEED, lat + 0.25, lon - 1.2, id);
        Founding wet = rotterdam.withWorldKey(sea);
        assertTrue("a spot in the sea is a problem, in the founding card's words", EarthSite.NO_SITE_WORDS.equals(wet.problem()));
        int month = back.getMonth();
        boolean refused = false;
        try {
            quietly(() -> back.newGame(wet));
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        assertTrue("...which the game will not found, the city on screen left as it was", refused && back.getMonth() == month
                && back.getWorld() == w);

        quietly(() -> back.newGame());
        assertTrue("Start New Game after an Earth city founds on the default generated world", !back.getFounding().isOnEarth()
                && back.getWorldSeed() == Founding.DEFAULT_WORLD_SEED && !back.getWorld().isEarth() && isDefault(back));
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) fails++;
        System.out.printf("%-58s %s%s%n", label, ok ? "OK" : "FAIL",
                ok ? "" : String.format("  %,.6f != %,.6f", actual, expected));
    }

    static final java.io.PrintStream REAL_OUT = System.out;
    static final java.io.PrintStream QUIET = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());

    /** Runs a piece of the city with the game's own narration off. */
    static <T> T quietly(java.util.function.Supplier<T> work) {
        System.setOut(QUIET);
        try { return work.get(); } finally { System.setOut(REAL_OUT); }
    }

    static void quietly(Runnable work) {
        System.setOut(QUIET);
        try { work.run(); } finally { System.setOut(REAL_OUT); }
    }

    /* =====================================================================
       15. A NEW CITY AFTER A REFORMED ONE (FX4, 2026-10-19)

       Jerus loaded his thrice-reformed city (unit 10,000,000) and founded a
       new one in the same window, on 0.8.8. The new city kept the old unit
       and the money constants the load had seeded at it, ForeignAccounts'
       parityBase among them: parity read 0.0000 from its first month and
       the rate fell from 1.00 to 0.04 in 200 months, pulled toward it.

       The fixture causes it: a city reformed a hundredfold, then New Game
       in the same Game, run two years beside a city never reformed. The
       new city has to found at unit 1 and read the same parity and rate.
       ===================================================================== */
    static final int AFTER_REFORM_MONTHS = 24;
    /** How far apart, as a ratio, the two cities' parity and rate may sit: the runaway put them a hundredfold apart. */
    static final double AFTER_REFORM_BAND = 0.05;

    static void aNewCityAfterAReform(GameFiles files) {
        System.out.println("\n--- 15. a new city after a reformed one founds at the founding unit (FX4) ---");
        Game plain = quietly(() -> { Game g = new Game(files); g.run(); g.simulateMonths(AFTER_REFORM_MONTHS); return g; });
        Game g = quietly(() -> { Game c = new Game(files); c.run(); c.simulateMonths(3); return c; });
        boolean[] lopped = { false };
        quietly(() -> lopped[0] = g.reformCurrencyForTest(Denomination.FACTORS[1]));
        assertTrue("the fixture: the first city is reformed, its unit no longer 1",
                lopped[0] && g.getDenomination().getUnit() == Denomination.FACTORS[1]);
        quietly(() -> { g.newGame(); g.simulateMonths(AFTER_REFORM_MONTHS); });
        assertTrue("the new city founds at the founding unit",
                g.getDenomination().getUnit() == 1 && g.getDenomination().toSaveArray()[1] == 0);
        double parity = g.getForeignAccounts().getParity(), plainParity = plain.getForeignAccounts().getParity();
        double rate = g.getForeignAccounts().getRate(), plainRate = plain.getForeignAccounts().getRate();
        System.out.printf("  after %d months: parity %.4f against %.4f, rate %.4f against %.4f%n",
                AFTER_REFORM_MONTHS, parity, plainParity, rate, plainRate);
        assertTrue("...and reads the parity a city never reformed reads",
                Math.abs(parity / plainParity - 1) < AFTER_REFORM_BAND);
        assertTrue("...and its rate is not pulled away from that city's",
                Math.abs(rate / plainRate - 1) < AFTER_REFORM_BAND);
    }

    /** CUR2. The same ground, purchases and people. Only local prices and balances take the quote. */
    static void foundingRates(GameFiles files) throws Exception {
        Denomination edge = new Denomination();
        edge.foundAt(.5);
        for (int factor : new int[] { 1000, 1000, 1000, 100 }) edge.lop(factor);
        assertTrue("below the unit limit but no offered reform fits", edge.getUnit() < Denomination.MAX_UNIT
                && java.util.Arrays.stream(Denomination.FACTORS).noneMatch(edge::canLop)
                && !edge.unlocked(Denomination.UNLOCK_AT));
        System.out.println("\n--- the currency at founding, before the first month plays ---");
        Founding f = Founding.defaults();
        for (double bad : new double[] { 0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Math.nextDown(Founding.MIN_RATE), Math.nextUp(Founding.MAX_RATE) })
            assertTrue("refuse the rate " + bad, f.withRate(bad).problem() != null);

        Game plain = quietly(() -> { Game g = new Game(files, f); g.run(); return g; });
        Map<String, Double> before = openingFigures(plain);
        Game twin = quietly(() -> new Game(files));
        for (double rate : new double[] { 60, .5, Founding.MAX_RATE, Founding.MIN_RATE, ForeignAccounts.OPENING_RATE }) {
            String at = "at " + rate + " per US dollar";
            quietly(() -> twin.newGame(f.withRate(rate)));
            assertTrue(at + " founding changes no epoch and issues no reform notice", twin.moneyEpoch() == 0
                    && twin.getDecisions().size() == 0 && twin.getMoneyReform().getLast() == null
                    && twin.getInbox().latest("moneys-reformed") == null && twin.getInbox().latest(Inbox.MONEY_REFUSED) == null);
            Denomination d = twin.getDenomination();
            assertTrue(at + " before play, no reform or price rise", twin.getMonth() == Game.FOUNDING_MONTH
                    && d.getUnit() == 1 / rate && d.getReforms() == 0 && !twin.canReformCurrency()
                    && d.reformFactor() == 1 && !d.unlocked(Math.nextDown(Denomination.UNLOCK_AT))
                    && d.unlocked(Denomination.UNLOCK_AT));
            Map<String, Double> after = openingFigures(twin);
            var off = new java.util.ArrayList<String>();
            before.forEach((key, v) -> {
                double want = openingMoney(key) ? v * rate : v;
                double got = after.getOrDefault(key, Double.NaN);
                if (Double.compare(want, got) != 0 && !(Math.abs(got - want) <= 1e-12 * Math.abs(want)))
                    off.add(key + " " + got + " expected " + want);
            });
            System.out.println("  " + at + " month " + twin.getMonth() + " cash " + twin.getCash()
                    + " wage " + twin.getUnskilledWage() + " reserve US$ " + twin.getForeignAccounts().getReservesUsd());
            assertTrue(at + " all " + before.size() + " opening figures in their units " + off.stream().limit(10).toList(),
                    before.keySet().equals(after.keySet()) && off.isEmpty());
            if (rate == 60) {
                double fare = twin.getInfrastructureManager().getFareDial();
                assertTrue("the opening fare is local and saves", fare == TaxPolicy.DEFAULT_TRANSIT_FARE * rate
                        && quietly(() -> twin.saveGame(USED_SLOT, "before the first month")).ok);
                quietly(() -> twin.loadGame(USED_SLOT));
                assertTrue("a direct reload of the opening fare does not convert it twice",
                        twin.getLoadFailure() == null && twin.getInfrastructureManager().getFareDial() == fare);
            }
            quietly(() -> twin.simulateMonths(1));
            assertTrue(at + " the first month settles and conserves money", twin.getMonth() == Game.FOUNDING_MONTH + 1 && audited(twin));
            // The branch stands at founding. Its shareholders pay in on the first press.
            close(at + " the first branch receives its capital", twin.getBank().paidInCapital(),
                    Bank.PAID_IN_PER_BRANCH * rate, Bank.PAID_IN_PER_BRANCH * rate * 1e-12);
            if (rate == 60) {
                TaxPolicy policy = twin.getEconomyManager().getTaxPolicy();
                policy.setTransitFare(policy.maxTransitFare() * .75);
                policy.setFuelDuty(policy.maxFuelDuty() * .75);
                policy.setGrantBasis(TaxPolicy.GrantBasis.FIXED);
                policy.setGrantAmount(policy.maxGrantAmount(TaxPolicy.GrantBasis.FIXED) * .75);
                double factor = Denomination.FACTORS[0];
                assertTrue("a later reform is counted from this founding", quietly(() -> twin.reformCurrencyForTest(factor))
                        && d.getReforms() == 1 && d.reformFactor() == factor && twin.moneyEpoch() == 1);
                assertTrue("all three saved dials exceed the original dollar caps",
                        policy.getTransitFare() > TaxPolicy.MAX_TRANSIT_FARE && policy.getFuelDuty() > TaxPolicy.MAX_FUEL_DUTY
                                && policy.getGrantAmount() > TaxPolicy.MAX_FIXED_GRANT_WAGES * WageLadder.of(f).anchor());
                assertTrue("the reformed city saves", quietly(() -> twin.saveGame(USED_SLOT, "opening quote")).ok);
                Game back = quietly(() -> { Game g = new Game(files); g.loadGameSave(USED_SLOT); return g; });
                TaxPolicy restored = back.getEconomyManager().getTaxPolicy();
                assertTrue("reload caps the fare, fixed grant and fuel duty in the saved unit",
                        restored.getTransitFare() == policy.getTransitFare() && restored.getFuelDuty() == policy.getFuelDuty()
                                && restored.getGrantAmount() == policy.getGrantAmount());
                assertTrue("reload keeps both the opening rate and the later reform", back.getLoadFailure() == null
                        && back.getFounding().getRate() == rate && back.getDenomination().reformFactor() == factor
                        && back.getDenomination().getUnit() == d.getUnit() && back.getCash() == twin.getCash());
            }
        }
        Game direct = quietly(() -> { Game g = new Game(files, f.withRate(60)); g.run(); return g; });
        assertTrue("the constructor and run also convert once", direct.getCash() == plain.getCash() * 60
                && direct.getForeignAccounts().getRate() == 60);
        // At a real shared date a large opening quote alone never drops a zero.
        automaticDate(direct, 1, 0);
        quietly(() -> twin.newGame(f.withRate(.5)));
        automaticDate(twin, MoneyReform.DATE_AT, 1);

        // Standard has no land bond. Insane has no vault. Exercise both on the original seed.
        for (Founding start : new Founding[] { f.withGold(true),
                Founding.named(f.getCityName(), Founding.Preset.INSANE, WorldEconomy.DEFAULT_MEAN_INFLATION) }) {
            quietly(() -> plain.newGame(start));
            for (double rate : new double[] { 60, .5 }) {
                quietly(() -> twin.newGame(start.withRate(rate)));
                openingBooks(plain, twin, rate, start.getPreset() == Founding.Preset.INSANE);
            }
        }
    }

    static void automaticDate(Game g, double level, int zeros) throws Exception {
        int date = MoneyReform.nextDate(g.getMonth());
        ResearchCheck.atMonth(g, date - 1);
        PriceIndex prices = g.getPriceIndex();
        double[] state = prices.toSaveArray();
        state[4] = 1;
        state[5] = level;
        prices.restore(state);
        int epoch = g.moneyEpoch();
        String at = "automatic date " + date + " at " + g.getFounding().getRate() + " and CPI " + level;
        assertTrue(at + " opens on the intended index", prices.getIndex() == level && g.getMoneyReform().isOn());
        quietly(() -> g.simulateMonths(1));
        MoneyReform.Reform last = g.getMoneyReform().getLast();
        Notice notice = g.getInbox().latest("moneys-reformed");
        assertTrue(at + " drops " + zeros + " city zeros", g.getMonth() == date
                && g.getDenomination().getReforms() == zeros && g.getDenomination().reformFactor() == Math.pow(10, zeros)
                && (last == null ? zeros == 0 : last.date() && last.month() == date && last.cityZeros() == zeros)
                && (zeros == 0 || g.moneyEpoch() == epoch + 1 && notice != null && notice.getRaised() == date));
    }

    static void openingBooks(Game base, Game local, double rate, boolean insane) {
        String at = (insane ? "Insane" : "Gold") + " at " + rate;
        assertTrue(at + " opening capital per branch is local", base.getBank().getPaidInPerBranch() > 0
                && Math.abs(local.getBank().getPaidInPerBranch() / base.getBank().getPaidInPerBranch() - rate) < 1e-12);
        DebtManager debt = local.getDebtManager();
        close(at + " published rate agrees with par", debt.getRate(), base.getDebtManager().getRate(), 1e-12);
        close(at + " published rate prices the debt now", debt.getRate(), debt.rateOwing(local.getCityDebt(), 0), 1e-12);
        if (insane) {
            double usd = Founding.landBondUsd(base.getLandManager().getCityLand());
            assertTrue(at + " land bond has a dollar principal", usd > 0 && base.getDebtManager().getForeignPrincipalUsd() == usd);
            close(at + " bond dollars unchanged", debt.getForeignPrincipalUsd(), usd, usd * 1e-12);
            close(at + " local principal", debt.getAllPrincipal(), usd * rate, usd * rate * 1e-12);
        } else {
            ForeignAccounts a = base.getForeignAccounts(), b = local.getForeignAccounts();
            double cover = a.goldCover(base.getFoundingCash());
            assertTrue(at + " positive opening gold and cover", a.getHolding(ForeignAccounts.GOLD) > 0
                    && b.getRegime() == ForeignAccounts.Regime.GOLD && cover > 0 && Double.isFinite(cover)
                    && b.getHolding(ForeignAccounts.GOLD) == a.getHolding(ForeignAccounts.GOLD)
                    && b.getHoldingUsd(ForeignAccounts.GOLD) == a.getHoldingUsd(ForeignAccounts.GOLD));
            close(at + " mint price", b.getMintPrice(), a.getMintPrice() * rate, 1e-12);
            close(at + " treasury cover", b.goldCover(local.getFoundingCash() * rate), cover, 1e-12);
        }
    }

    static Map<String, Double> openingFigures(Game g) {
        Map<String, Double> figures = snapshot(g);
        figures.put("wage", g.getUnskilledWage());
        figures.put("deposits", g.getBank().getDeposits());
        figures.put("debt", g.getDebtManager().getAllPrincipal());
        figures.put("cpi", g.getPriceIndex().getIndex());
        figures.put("parity", g.getForeignAccounts().getParity());
        return figures;
    }

    /** The founding record itself is in base dollars. Each sector's stock and pantry are physical. */
    static boolean openingMoney(String key) {
        return switch (key) {
            case "cash", "wage", "deposits", "debt", "parity", "fx.rate", "fx.reserves", "fx.lifetimeIntervention",
                    "fx.boughtThisMonth", "fx.lastVaultRevaluation", "income", "materialsUsed", "totalWage",
                    "taxIncome", "businessTax", "wageTax", "salesTax", "propertyTax", "monthGdp", "retail.shelfPrice",
                    "realEstate.rent", "realEstate.rentPrice", "realEstate.studioRentPrice", "build.unearned",
                    "bank.mortgageBook", "land.price", "care.premiums", "care.fullBill", "households.saving" -> true;
            default -> key.startsWith("na.") && !key.equals("na.lastFoodVolume")
                    || key.startsWith("credit.") && !key.equals("credit.loans")
                    || key.startsWith("market.") && key.endsWith(".price")
                    || key.matches("[^.]+\\.(cash|revenue|inputs|netIncome|tax|salesTax|propertyTax|interest|pendingRevenue|pendingPurchases)")
                        && !key.equals("founding.cash");
        };
    }

    /* =====================================================================
       16. THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30). Jerus: "remove
       the default name of danzik, have it just blank, or if you search for a
       city, its that city name (unless someone already typed something, then
       it doesnt change the city name)". FoundingName is the page's rule, the
       screen only tells it each change; Founding is still the model's: it
       refuses a blank name, so the start button waits for one.
       ===================================================================== */
    static void theNameOnThePage() throws Exception {
        System.out.println("\n--- 16. the name on the Found-a-city page: blank, a place searched, or the player's own (FN1) ---");
        FoundingName n = new FoundingName();
        assertTrue("the page opens blank, not on " + Founding.DEFAULT_CITY_NAME + ", and nobody's",
                n.text().isEmpty() && !n.isTyped() && !n.text().equals(Founding.DEFAULT_CITY_NAME));
        assertTrue("...and a blank name is the model's refusal, so the start button waits with its hint",
                "Name the city.".equals(Founding.cityNameProblem(n.text()))
                        && Founding.custom(n.text(), 62_500, 12_500, .02).problem() != null);

        assertTrue("a place picked from the search names the blank city", n.placePicked("Perth") && n.text().equals("Perth") && !n.isTyped());
        Founding perth = Founding.custom(n.text(), 62_500, 12_500, .02);
        assertTrue("...and the city then founds, its money named after the place",
                perth.problem() == null && perth.getCurrency().equals(Currency.fromCityName("Perth")));
        n.edited("Perth");
        assertTrue("the field echoing the name the search set is not the player's edit", !n.isTyped() && n.text().equals("Perth"));
        assertTrue("the next place searched replaces a name the search filled", n.placePicked("Rotterdam") && n.text().equals("Rotterdam"));

        n.edited("Rotterdam Nova");
        assertTrue("a player who changes the name the search filled owns it", n.isTyped() && n.text().equals("Rotterdam Nova"));
        assertTrue("...and a place searched afterwards leaves it alone", !n.placePicked("Perth") && n.text().equals("Rotterdam Nova"));

        FoundingName own = new FoundingName();
        own.edited("Arden");
        assertTrue("a name typed before any search is the player's", own.isTyped() && own.text().equals("Arden"));
        assertTrue("...and a place searched leaves it, however many are", !own.placePicked("Perth") && !own.placePicked("Lima") && own.text().equals("Arden"));
        own.edited("");
        assertTrue("the player clearing the field leaves it nobody's", own.text().isEmpty() && !own.isTyped());
        assertTrue("...so the next place searched fills it again", own.placePicked("Lima") && own.text().equals("Lima"));
        own.edited("   ");
        assertTrue("spaces alone are not a name the player wrote", !own.isTyped() && own.placePicked("Quito") && own.text().equals("Quito"));

        own.edited("Arden");
        own.reset();
        assertTrue("the page opening afresh blanks a typed name too, and the next place fills it",
                own.text().isEmpty() && !own.isTyped() && own.placePicked("Oslo") && own.text().equals("Oslo"));

        String longName = "Villa Real de Santo Antonio de Something Very Long";
        String cut = FoundingName.fromPlace("  " + longName + "  ");
        assertTrue("a place's name longer than a city may have is cut to fit, and passes the model's check",
                cut.length() <= Founding.MAX_CITY_NAME_LENGTH && longName.startsWith(cut) && Founding.cityNameProblem(cut) == null);
        FoundingName odd = new FoundingName();
        assertTrue("a place with no name that will do leaves the city blank",
                !odd.placePicked("1234") && !odd.placePicked("  ") && !odd.placePicked(null) && odd.text().isEmpty());

        // ...and the names of real places, as the page's search finds them, are cities the model accepts.
        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
        if (fixture == null) {
            assertTrue("fixture: EarthCheck's fixture is beside the classes", false);
            return;
        }
        EarthData data = EarthData.of(fixture);
        java.util.List<EarthData.Place> hits = EarthSite.search(data, "Rotterdam", EarthSite.SEARCH_HITS);
        assertTrue("fixture: the search finds Rotterdam", !hits.isEmpty());
        if (hits.isEmpty()) return;
        FoundingName searched = new FoundingName();
        assertTrue("a place the Earth search found names the city with its own name, trimmed",
                searched.placePicked(hits.get(0).name()) && searched.text().equals(hits.get(0).name().trim())
                        && Founding.cityNameProblem(searched.text()) == null);
        int sampled = 0;
        java.util.List<String> refused = new java.util.ArrayList<>();
        java.util.List<EarthData.Place> all = data.places();
        for (int i = 0; i < all.size(); i += 53) {
            sampled++;
            String made = FoundingName.fromPlace(all.get(i).name());
            if (made.isEmpty()) refused.add(all.get(i).name());
        }
        if (!refused.isEmpty()) System.out.println("  refused: " + refused);
        assertTrue("...and every place's name in a sample of " + sampled + " of the data's makes one", sampled > 100 && refused.isEmpty());
    }

    /* =====================================================================
       17. A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30)

       Found in a game that had played a year, main's city stood 829.30 off its
       cash at the second month and 9 people off at the third: 104 fields of the
       game outlived a founding, the bank's customers and its equity among them,
       so its founders' issue was never made. Section 3 compares what its
       snapshot reads; this compares every field the two games have, those of
       their objects too, whatever was lived in the game before. Then both
       cities are pressed twice, and their cash, their people, every pool of
       money and every figure of their own saves are the same to the bit.

       Each life is caused: a press, five years, a save loaded into the game, a
       bank which failed under an overdrawn treasury, a month which threw
       halfway, a reform, another standard, another money and world. What the
       game may keep is the fields that say so (OutlivesTheCity), whole.
       ===================================================================== */
    static final int USED_SLOT = 10;
    /** How long section 17's longest life is, months; and the short ones, which is past a year's close. */
    static final int FIVE_YEARS = 60, A_YEAR_ON = 13;

    /** The fields a founding leaves standing, whole: each says why at its declaration. */
    static java.util.Set<String> kept() {
        java.util.Set<String> kept = new java.util.TreeSet<>();
        for (java.lang.reflect.Field f : Game.class.getDeclaredFields())
            if (f.isAnnotationPresent(OutlivesTheCity.class)) kept.add(f.getName());
        return kept;
    }

    /** A town of three hundred homes: its shops sell, its plants burn, its bank lends. */
    static void town(Game g) {
        SaveFileCheck.groundForAPlant(g);
        SaveFileCheck.order(g, "House", 300, true);
        SaveFileCheck.order(g, "Convenience Store", 8, true);
        SaveFileCheck.order(g, "Bakery", 3, true);
        SaveFileCheck.order(g, "Coal Power Plant", 2, true);
        SaveFileCheck.order(g, "Water Treatment Plant", 1, true);
    }

    static void aFoundingFindsNoOtherCity(Path root) throws Exception {
        System.out.println("\n--- 17. a founding finds no other city in the game (NGR1) ---");
        Founding plain = Founding.defaults(), gold = plain.withUnfitted(true).withGold(true);
        after(root, "nothing played", plain, plain, g -> { }, g -> g.getMonth() == Game.FOUNDING_MONTH);
        after(root, "one press", plain, plain, g -> { town(g); g.simulateMonths(1); },
                g -> g.getMonth() == Game.FOUNDING_MONTH + 1 && g.getBuildingManager().countByName("House") >= 300);
        after(root, "five years", plain, plain, g -> { town(g); g.simulateMonths(FIVE_YEARS); },
                g -> g.getMonth() == Game.FOUNDING_MONTH + FIVE_YEARS && g.getPopulationManager().getPopulation() > 0 && g.getBank().getCarryBook() > 0);
        Game saved = quietly(() -> {
            Game s = SaveFileCheck.handFounded(root, "used-saved", gold);
            town(s);
            s.simulateMonths(A_YEAR_ON);
            s.saveGame(USED_SLOT, "used");
            s.awaitSaves();
            return s;
        });
        after(root, "a load", plain, plain, g -> {
            town(g);
            g.simulateMonths(3);
            g.awaitSaves(); // The skip's autosave must finish before we copy into its directory.
            try {
                Path from = saved.getGameFiles().saveFile(USED_SLOT).getParent(), to = g.getGameFiles().saveFile(USED_SLOT).getParent();
                Files.createDirectories(to);
                try (var held = Files.list(from)) {
                    for (Path p : held.filter(Files::isRegularFile).toList())
                        Files.copy(p, to.resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (java.io.IOException no) {
                throw new java.io.UncheckedIOException(no);
            }
            g.loadGameSave(USED_SLOT);
            g.simulateMonths(2);
        }, g -> g.getLoadFailure() == null && g.getMonth() == Game.FOUNDING_MONTH + A_YEAR_ON + 2);
        after(root, "a bank which failed under an overdrawn treasury", plain, plain, g -> {
            town(g);
            g.simulateMonths(3);
            g.getBank().setCash(-Founding.WEALTHY_CASH);
            g.simulateMonths(1);
            g.setCashForTest(-Founding.WEALTHY_CASH);
            g.simulateMonths(3);
        }, g -> g.getBank().getFailures() > 0 && g.getCash() < 0);
        after(root, "a month which threw halfway", plain, plain, g -> {
            town(g);
            g.simulateMonths(3);
            put(g, "luxuryCounter", null);
            g.simulateMonths(2);
        }, g -> Boolean.FALSE.equals(read(g, "ranThrough")) && g.takeSkipFailure() != null);
        after(root, "a reform", plain, plain, g -> {
            town(g);
            g.simulateMonths(3);
            g.reformCurrencyForTest(Denomination.FACTORS[1]);
            g.simulateMonths(3);
        }, g -> g.getDenomination().getUnit() == Denomination.FACTORS[1]);
        after(root, "1900 on gold", gold, plain, g -> { town(g); g.simulateMonths(A_YEAR_ON); },
                g -> g.getHomeFuel().getBill() > 0 && g.getFounding().isUnfitted());
        // Its drivers are handed their cars a month before the year is out (SaveFileCheck.handCars(), HF1): on HF1's path the town bought none.
        after(root, "today's city, and the next in 1900 on gold", plain, gold,
                g -> { town(g); g.simulateMonths(A_YEAR_ON - 1); SaveFileCheck.handCars(g); g.simulateMonths(1); },
                g -> g.getMotoring().getFuelBill() > 0 && !g.getFounding().isUnfitted());
        after(root, "another money, ground and world", Founding.custom("Arden", 62_500, 12_500, .05)
                        .withCurrency(Currency.typed("Arden crown", "ARC")).withWorldSeed(77).withPath(Nations.Path.RANDOM, 7), plain,
                g -> { town(g); g.simulateMonths(A_YEAR_ON); }, g -> "Arden".equals(g.getCityName()));
    }

    /** One life lived in a game, and the founding after it beside the same founding in a game of its own. */
    static void after(Path root, String said, Founding lived, Founding next, java.util.function.Consumer<Game> life,
                      java.util.function.Predicate<Game> caused) throws Exception {
        String name = said.replaceAll("[^a-z0-9]", "");
        Game used = quietly(() -> SaveFileCheck.handFounded(root, "used-" + name, lived));
        FoundingIdentity first = foundingIdentity(used);
        quietly(() -> life.accept(used));
        assertTrue("the fixture: " + said, caused.test(used));
        FoundingIdentity previous = foundingIdentity(used);
        quietly(() -> used.newGame(next));
        FoundingIdentity nextIdentity = foundingIdentity(used);
        assertTrue("after " + said + ": refounding replaces both prior identities and clears their pair, origin and write session",
                nextIdentity.unwritten() && nextIdentity.replaces(first) && nextIdentity.replaces(previous));
        Game fresh = quietly(() -> SaveFileCheck.handFounded(root, "fresh-" + name, next));
        standsAsFresh("after " + said, fresh, used);
    }

    /** Every field of the two games but the kept, then two months of each. */
    static void standsAsFresh(String said, Game fresh, Game used) throws Exception {
        FoundingIdentity freshIdentity = foundingIdentity(fresh), usedIdentity = foundingIdentity(used);
        assertTrue(said + ": independent foundings have distinct valid root identities shared by their city and history, with no prior write metadata",
                freshIdentity.unwritten() && usedIdentity.unwritten() && freshIdentity.replaces(usedIdentity));
        java.util.Set<String> independent = new java.util.TreeSet<>(kept());
        // Separate founded identities were proved above; every other field remains compared.
        independent.add("dataSave.cityId");
        independent.add("historySave.cityId");
        independent.add("dataSave.timelineId");
        independent.add("historySave.timelineId");
        none(said + ": every field of the game is a fresh one's", SaveFileCheck.WholeState.off(fresh, used, independent));
        for (int m = 1; m <= 2; m++) {
            quietly(fresh::toggleNextMonth);
            quietly(used::toggleNextMonth);
            String at = said + ", " + m + " on: ";
            assertTrue(at + "the cash, to the bit", Double.compare(used.getCash(), fresh.getCash()) == 0);
            assertTrue(at + "the people", used.getPopulationManager().getPopulation() == fresh.getPopulationManager().getPopulation());
            double[] a = MoneyAudit.pools(fresh), b = MoneyAudit.pools(used);
            java.util.List<String> off = new java.util.ArrayList<>();
            for (int i = 0; i < a.length; i++) if (Double.compare(a[i], b[i]) != 0) off.add(MoneyAudit.POOL_NAMES[i] + " " + b[i] + " for " + a[i]);
            none(at + "every pool of money, to the bit", off);
            java.util.List<String> leaves = new java.util.ArrayList<>();
            SaveFileCheck.leavesOff("", saveOf(fresh), saveOf(used), leaves);
            none(at + "every figure of its save", leaves);
        }
        fresh.awaitSaves();
        used.awaitSaves();
    }

    /** Independent foundings' saves, apart from their distinct founded-city identities. */
    static com.google.gson.JsonElement saveOf(Game g) throws Exception {
        FoundingIdentity identity = foundingIdentity(g);
        String previousToken = writtenToken(g, USED_SLOT);
        quietly(() -> g.saveGame(USED_SLOT, "used"));
        g.awaitSaves();
        com.google.gson.JsonObject saved = com.google.gson.JsonParser.parseString(Files.readString(g.getGameFiles().saveFile(USED_SLOT))).getAsJsonObject();
        assertTrue("the independent founding's actual month " + g.getMonth() + " save owns a fresh matching native pair on its proved root timeline",
                nativeFoundingPair(g, USED_SLOT, identity, previousToken, saved));
        saved.remove("cityId");
        return saved;
    }

    /** Captured without asking writeSession(), whose getter would create the session being checked. */
    record FoundingIdentity(String cityId, String timelineId, String pairToken, DataSave city,
                            HistorySave history, SavedTimeline.Session session, boolean root, boolean unwritten) {
        boolean replaces(FoundingIdentity previous) {
            return !java.util.Objects.equals(cityId, previous.cityId)
                    && !java.util.Objects.equals(timelineId, previous.timelineId)
                    && city != previous.city && history != previous.history
                    && (session == null || session != previous.session);
        }
    }

    static FoundingIdentity foundingIdentity(Game g) {
        DataSave city = (DataSave) read(g, "dataSave");
        SavedTimeline.Session session = (SavedTimeline.Session) read(city, "writeSession");
        HistorySave history = g.getHistorySave();
        String id = city.getCityId(), timeline = city.getTimelineId(), token = city.getSavePairToken();
        SavedTimeline.Context initial = session == null ? null : (SavedTimeline.Context) read(session, "initial");
        boolean root = uuid(id) && id.equals(timeline) && id.equals(history.getCityId())
                && timeline.equals(history.getTimelineId()) && city.getTimelineAncestors().isEmpty()
                && history.getTimelineAncestors().isEmpty() && city.getHistoryOrigin() == null
                && (session == null || session.loaded == null && session.sourceOrigin() == null
                        && id.equals(initial.cityId()) && timeline.equals(initial.timelineId()) && initial.ancestors().isEmpty());
        return new FoundingIdentity(id, timeline, token, city, history, session, root,
                root && token == null && history.getSavePairToken() == null && session == null);
    }

    static boolean uuid(String value) {
        if (value == null) return false;
        try { return java.util.UUID.fromString(value).toString().equals(value); }
        catch (IllegalArgumentException invalid) { return false; }
    }

    static String writtenToken(Game g, int slot) throws java.io.IOException {
        Path city = g.getGameFiles().saveFile(slot);
        return Files.isRegularFile(city) ? SavedHistory.read(city, false).pairToken : null;
    }

    /** The existing real write must prove the identity metadata omitted by the figure comparison. */
    static boolean nativeFoundingPair(Game g, int slot, FoundingIdentity identity, String previousToken,
                                     com.google.gson.JsonObject saved) throws java.io.IOException {
        GameFiles files = g.getGameFiles();
        SavedHistory.Metadata city = SavedHistory.read(files.saveFile(slot), false);
        SavedHistory.Metadata history = SavedHistory.read(files.historyFile(slot), true);
        FoundingIdentity live = foundingIdentity(g);
        return identity.root && live.root && identity.city == live.city && identity.history == live.history
                && identity.cityId.equals(live.cityId) && identity.timelineId.equals(live.timelineId)
                && identity.cityId.equals(city.cityId) && identity.timelineId.equals(city.timelineId)
                && identity.cityId.equals(history.cityId) && identity.timelineId.equals(history.timelineId)
                && uuid(city.pairToken) && !city.pairToken.equals(previousToken)
                && city.timelineAncestors.isEmpty() && history.timelineAncestors.isEmpty()
                && city.originSourceHash == null && city.originSnapshotHash == null
                && (!saved.has("historyOrigin") || saved.get("historyOrigin").isJsonNull())
                && live.session != null && live.session.loaded == null && live.session.sourceOrigin() == null
                && SavedHistory.verifiesWrittenPair(files, slot, g.getMonth(), identity.cityId, city.pairToken);
    }

    static void none(String label, java.util.List<String> off) {
        assertTrue(label, off.isEmpty());
        if (!off.isEmpty()) System.out.println("     " + SaveFileCheck.firstOff(off));
    }

    static Object read(Object o, String field) {
        try {
            java.lang.reflect.Field f = o.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.get(o);
        } catch (ReflectiveOperationException no) {
            throw new IllegalStateException(no);
        }
    }

    static void put(Object o, String field, Object value) {
        try {
            java.lang.reflect.Field f = o.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(o, value);
        } catch (ReflectiveOperationException no) {
            throw new IllegalStateException(no);
        }
    }

    /* =====================================================================
       18. A FIELD THAT DOES NOT SAY IT OUTLIVES THE CITY IS PUT BACK (NGR1)

       The founding has no list of what it clears, so what could go wrong is a
       field it cannot put back, or one kept without a reason. And the field
       nobody's life above happens to move: every number, flag and word of a
       played game set to what no city has, every object another city's, then a
       founding.
       ===================================================================== */
    static void everyFieldIsPutBack(Path root) throws Exception {
        System.out.println("\n--- 18. a field that does not say it outlives the city is put back (NGR1) ---");
        java.util.List<String> cannot = new java.util.ArrayList<>(), noReason = new java.util.ArrayList<>();
        int citys = 0;
        for (java.lang.reflect.Field f : Game.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
            OutlivesTheCity says = f.getAnnotation(OutlivesTheCity.class);
            if (says == null) {
                citys++;
                if (java.lang.reflect.Modifier.isFinal(f.getModifiers())) cannot.add(f.getName());
            } else if (says.value().isBlank()) noReason.add(f.getName());
        }
        System.out.println("  " + citys + " fields are the city's; the game keeps " + kept());
        none("no field of the city's is final, for a founding could not put it back", cannot);
        none("every field the game keeps says why", noReason);

        Game other = quietly(() -> {
            Game g = SaveFileCheck.handFounded(root, "poison-other", Founding.defaults().withUnfitted(true).withGold(true));
            town(g);
            g.simulateMonths(3);
            return g;
        });
        Game used = quietly(() -> SaveFileCheck.handFounded(root, "poison-used", Founding.defaults()));
        FoundingIdentity first = foundingIdentity(used), borrowed = foundingIdentity(other);
        int set = 0;
        for (java.lang.reflect.Field f : Game.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.isSynthetic() || f.isAnnotationPresent(OutlivesTheCity.class)) continue;
            f.setAccessible(true);
            Object poison = poison(f.getType(), f.get(used));
            f.set(used, poison != null ? poison : f.get(other));
            set++;
        }
        assertTrue("the fixture: all " + citys + " are another city's or nobody's", set == citys && used.getMonth() == POISON);
        quietly(() -> used.newGame(Founding.defaults()));
        FoundingIdentity nextIdentity = foundingIdentity(used);
        assertTrue("after a game of nobody's fields: refounding replaces both real prior identities and clears their pair, origin and write session",
                nextIdentity.unwritten() && nextIdentity.replaces(first) && nextIdentity.replaces(borrowed));
        standsAsFresh("after a game of nobody's fields", quietly(() -> SaveFileCheck.handFounded(root, "poison-fresh", Founding.defaults())), used);
    }

    static final int POISON = 77;

    /** A value no city has, for a number, a flag, a word or a choice; null for an object. */
    static Object poison(Class<?> type, Object was) {
        if (type == int.class || type == Integer.class) return POISON;
        if (type == long.class || type == Long.class) return (long) POISON;
        if (type == double.class || type == Double.class) return POISON + .5;
        if (type == boolean.class || type == Boolean.class) return !Boolean.TRUE.equals(was);
        if (type == String.class) return "poison";
        if (type.isEnum()) {
            Object[] all = type.getEnumConstants();
            return all[all.length - 1] == was ? all[0] : all[all.length - 1];
        }
        return null;
    }

    /* =====================================================================
       19. WHAT THE WINDOW KEEPS OF A CITY (NGR1)

       The interface's own state is the same question: a window's settings are
       the player's and stay (UserInterface, WHAT THE WINDOW MAY KEEP OF A
       CITY), and what was half made of the last city or read off it goes. So
       every number, flag, word, choice and collection the window and its tabs
       hold is set, another city opened as Found and Load open one, and what is
       still set has to be named here as the window's. A field new to a screen
       is red until it is put back in its leaveCity(), or forget(), or named.
       ===================================================================== */
    /** The window's own, each by who holds it and its name; the first word says which kind. */
    static final Map<String, String> WINDOWS = new LinkedHashMap<>();
    static void windows(String kind, String... names) { for (String n : names) WINDOWS.put(n, kind); }
    static {
        windows("the page a tab was left on, as the rail returns to it", "UserInterface.currentScreen", "BankScreen.bankArea", "BankScreen.bankPage", "BankScreen.side",
                "CentralBankScreen.page", "BuildScreen.pageTitle", "ConstructionScreen.tab", "FinancesScreen.financeArea", "FinancesScreen.financePage",
                "GovernmentScreen.govPage", "InfrastructureScreen.infraPage", "PolicyScreen.policyArea", "PolicyScreen.policyPage", "PolicyScreen.whoTax", "SectorScreen.sectorPage",
                "ServicesScreen.serviceArea", "ServicesScreen.servicePage", "TradeScreen.tradeArea", "TradeScreen.tradePage", "SummaryScreen.needsView");
        // UX22: the jump chip last landed on in the Bank's and the central bank's books and in the central bank's dials, and the order Lending's rows are in, are the player's own choices of a view.
        windows("what a view shows, folds or sorts by, as the player set it", "BankScreen.booksPart", "BankScreen.lendingBy", "BankScreen.profitYear", "CentralBankScreen.booksPart", "CentralDials.lit",
                "FinancesScreen.borrowMore", "FundScreen.activityMonths", "FundScreen.filter", "FundScreen.group",
                "FundScreen.query", "FundScreen.resultsFilter", "FundScreen.resultsQuery", "FundScreen.searchRows", "HistoryScreen.gdpLayers",
                "HistoryScreen.historyLog", "HistoryScreen.historySeeded", "InfrastructureScreen.freightDivision", "LandScreen.detailsOpen", "HouseholdDebtPanel.adult",
                "HouseholdDebtPanel.annual", "HouseholdDebtPanel.stage", "HouseholdDebtPanel.tier", "PeopleScreen.householdPerFamily", "PeopleScreen.yearView",
                "PeopleScreen.matrixView", "PeopleScreen.statementView", "PolicyScreen.promisesView", "AlertsScreen.order",
                "ServicesScreen.schoolingStage", "RankingsScreen.aroundYou", "RankingsScreen.atAge", "RankingsScreen.browseAll", "RankingsScreen.drawer",
                "RankingsScreen.filter", "RankingsScreen.measure", "SectorScreen.freightDivision", "SectorScreen.showChange",
                "SectorScreen.showShare", "SectorScreen.statementView", "TradeScreen.byBusiness", "PartnersPage.good", "PartnersPage.span", "TradeScreen.showRiver");
        windows("the window itself: its speed, its boxes, its frame and the pointer", "UserInterface.speedIndex", "UserInterface.chartFullOwner",
                "UserInterface.chartFullTop", "UserInterface.cinematic", "UserInterface.cinematicKeepsChrome", "UserInterface.cityOpen", "UserInterface.clockHeld", "UserInterface.correcting",
                "UserInterface.lastFrame", "UserInterface.lastWheelNanos", "UserInterface.letGo", "UserInterface.pageScrollAt", "UserInterface.pressHeld",
                "UserInterface.railJump", "UserInterface.rebuiltInPlace", "UserInterface.redrawPending", "UserInterface.settlingScroll", "UserInterface.speedWidth",
                "UserInterface.tearingDown", "HistoryScreen.chartFull", "HistoryScreen.pageWidth", "PeopleScreen.booksHooked", "RankingsScreen.pageWidth");
        // UX23: whether a card of the page docked beside the panel is being drawn, true only inside that card's draw.
        windows("said and spent within one draw", "BankScreen.scrollTarget", "BuildScreen.barFills", "BuildScreen.landOn", "BuildScreen.orderMarket", "ConstructionScreen.docking", "PolicyScreen.docking",
                "GovernmentScreen.scrollTarget", "HistoryScreen.scrollTarget", "InfrastructureScreen.toTop", "ServicesScreen.atTop", "TradeScreen.scrollTarget");
        windows("the clock's pace, struck a frame at a time", "ClockPace.afterRedraw", "ClockPace.dropped", "ClockPace.redrawBegan", "ClockPace.redrawCost", "ClockPace.redrawGap",
                "ClockPace.redrawing", "ClockPace.secondsPerMonth", "ClockPace.sinceRedraw");
        windows("set for the length of one call", "UserInterface.replayMonth");
        windows("the form a bench's window, which has no frame, draws its pages in (KeptBench, UX10)", "UserInterface.benchNarrow");
        windows("the Save of a city the player has left is still his news", "UserInterface.savesAsked");
        // LN1: Send feedback's box is reached with a city open or none; what the player is writing to the developer is theirs, not the city's.
        windows("the words being written in Send feedback, and its last send's, kept until a send is stored (LN1)", "FeedbackScreen.contact", "FeedbackScreen.draft",
                "FeedbackScreen.said", "FeedbackScreen.saidSent", "FeedbackScreen.sending");
        // SND1: the volumes are the game's, not a city's (GamePrefs); the music plays on from city to city; a line said once is not said again. A city's news is forget()'s.
        // FRZ2: the count of plays a track's end is matched to plays on with the music.
        windows("the window's sound, kept with the game: its volumes, its music playing on, its last line said (SND1)", "Sound.effectGain", "Sound.musicGain",
                "Sound.musicStarted", "Sound.musicGone", "Sound.lastSaid", "Sound.plays");
        // TOUR2: the fence over the window's input; a key or the mouse held down is the player's hand on the window, not the city's.
        windows("the window's input fence: its count of presses held back, whether a held key's character goes with it, and its count of releases (TOUR2)",
                "InputFence.heldBack", "InputFence.typedHeld", "InputFence.releases");
        windows("the saved cities' board, made again for the city in play", "RankingsScreen.leftOut", "RankingsScreen.notAtAge", "RankingsScreen.onBoardAtAge",
                "RankingsScreen.onBoardMonth", "RankingsScreen.overKey", "RankingsScreen.readAgain", "RankingsScreen.reading", "RankingsScreen.savedReadable");
        // SVS1: the saves the window hands the writer are its own, whichever city handed them over; a switch's save is still out as the next city opens.
        windows("the window's saves in the writer: their numbers, which only rise, and the pulse that takes their reports while any is out (SVS1)",
                "UserInterface.savesWaited", "UserInterface.reportKeys", "AnimationTimer.active");
        windows("the saving card's: whether it waits for an exit, and the slot of a numbered Save that failed meanwhile, held for that exit (SVS1)",
                "UserInterface.savingForExit", "UserInterface.failedSlot");
        windows("set as the window closes with its city saved, for stop() as the game goes (SVS1)", "UserInterface.exitSaveTried");
    }

    /** The same of the parts only a window shown has - its frame, the alerts' row, the needs, the map, its card and lit set (UX2-UX5, MWT1) - which MapHooksCheck 10 reads in one. */
    static final Map<String, String> SHOWN = new LinkedHashMap<>();
    static void shown(String kind, String... names) { for (String n : names) SHOWN.put(n, kind); }
    static {
        shown("the window itself, its layers and how it is laid, set at each place or redraw", "Frame.mode", "Frame.cinematic", "Frame.layersOpen", "BorrowTicket.onMap", "BorrowTicket.over", "BorrowTicket.underToasts", "AlertRow.small", "AlertRow.compact", "MapCards.left", "MapView.besideLeft", "MapView.besideRight",
                "MapView.cinematic", "MapView.covered", "MapView.groundWatched", "MapView.landTools", "MapView.legendOut", "MapView.plainStyle", "MapView.running");
        shown("the window's count-keyed font widths: the same count has the same glyph width in any city",
                "AlertRow.measuredAmbers", "AlertRow.watchMinimum");
        shown("put back, to what the check sets it to", "MapView.bigOpen", "Near.have");
        shown("the pointer, the press and the keys held", "MapView.boxX", "MapView.boxY", "MapView.boxing", "MapView.camNanos", "MapView.hitTol", "MapView.hitX", "MapView.hitY",
                "MapView.hoverShift", "MapView.hoveredBlock", "MapView.hoveredShapeKey", "MapView.hoveredShapesFor", "MapView.keyA", "MapView.keyD", "MapView.keyNanos", "MapView.keyS", "MapView.keyW", "MapView.lastX", "MapView.lastY", "MapView.moved",
                "MapView.nationX", "MapView.nationY", "MapView.pressButton", "MapView.pressX", "MapView.pressY", "MapView.pressed", "MapView.quoteUsed");
        shown("a stamp beside the city's own map, shore or book it is of, compared with it", "MapView.craneVersion", "MapView.marksYear", "MapView.tintsAt", "MapView.tintsKey",
                "MapView.yardBerthsMonth", "MapView.yardBerthsVersion", "Near.key", "Search.key", "Search.scale", "Search.x0", "Search.x1", "Search.y0", "Search.y1", "MapLit.rowsAt");
        shown("read, counted or drawn again at a frame or a redraw", "NeedsBar.lit", "MapLit.districtsTinted", "MapLit.tilesTinted", "MapView.chartWholeDisc",
                "MapView.dirty", "MapView.drawnClock", "MapView.farRecoloured", "MapView.framesDrawn", "MapView.globeInputs", "MapView.inputs", "MapView.labelScore",
                "MapView.labelX", "MapView.labelY", "MapView.labelsAtScale", "MapView.legendRelief", "MapView.legendTier", "MapView.legendZones", "MapView.nationsWaiting", "MapView.panelSyncFor",
                "MapView.tallyEvicted", "MapView.tallyTasks", "MapView.tallyThisFrame", "MapView.worldLabelBothW", "MapView.worldLabelH", "MapView.worldLabelW",
                "MapTiles.paints", "MapTiles.stamps", "Search.searches");
        shown("a replay's and a check's holds", "MapView.keepPictures", "Reads.pinned", "MapLit.most");
    }

    static void theWindowKeepsItsOwn(Path root) throws Exception {
        System.out.println("\n--- 19. what the window keeps of a city (NGR1) ---");
        Game g = quietly(() -> SaveFileCheck.handFounded(root, "window", Founding.defaults()));
        ham.citybuildersim.ui.UserInterface ui = new ham.citybuildersim.ui.UserInterface(g);
        java.util.IdentityHashMap<Object, Object> held = new java.util.IdentityHashMap<>();
        java.util.ArrayDeque<Object> todo = new java.util.ArrayDeque<>(java.util.List.of(ui));
        record Set_(Object on, java.lang.reflect.Field f, String name, Object put) { }
        java.util.List<Set_> all = new java.util.ArrayList<>();
        java.util.List<Object> bags = new java.util.ArrayList<>();
        java.util.Set<String> names = new java.util.TreeSet<>();
        while (!todo.isEmpty()) {
            Object o = todo.poll();
            if (held.put(o, o) != null) continue;
            for (Class<?> k = o.getClass(); k != null && k != Object.class; k = k.getSuperclass())
                for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                    f.setAccessible(true);
                    Object was = f.get(o);
                    if (aScreens(was)) todo.add(was);
                    if (java.lang.reflect.Modifier.isFinal(f.getModifiers())) continue;
                    Object put = poison(f.getType(), was);
                    if (put == null) continue;
                    String name = k.getSimpleName() + "." + f.getName();
                    names.add(name);
                    all.add(new Set_(o, f, name, put));
                }
        }
        assertTrue("the fixture: the window, its tabs and their parts are found (" + held.size() + "), and what they hold (" + all.size() + ")",
                held.containsKey(read(ui, "tradeScreen")) && held.containsKey(read(read(ui, "financesScreen"), "fundScreen")) && all.size() > 100);
        for (Set_ s : all) s.f.set(s.on, s.put);

        // ...and a collection's part, a cap that is not the default, and the books of one of the last city's businesses.
        Object build = read(ui, "buildScreen"), sector = read(ui, "sectorScreen"), finances = read(ui, "financesScreen");
        @SuppressWarnings("unchecked") Map<String, Object> dialled = (Map<String, Object>) read(build, "orderQty");
        @SuppressWarnings("unchecked") Map<String, Object> staged = (Map<String, Object>) read(read(ui, "policyScreen"), "policyStaged");
        @SuppressWarnings("unchecked") java.util.Set<String> news = (java.util.Set<String>) read(read(ui, "servicesScreen"), "seen");
        dialled.put("House", 9L);
        staged.put("sales", .5);
        news.add("news");
        put(build, "fundCap", Auction.Cap.FILL);
        put(finances, "borrowCap", Auction.Cap.FILL);
        Sector lastCitys = g.getSectors().construction();
        put(sector, "openSector", lastCitys);

        quietly(() -> g.newGame(Founding.defaults()));
        for (String step : new String[] { "leaveTheLastCity", "anotherCity" }) {   // what foundCity() and loadSlot() do before they open it
            java.lang.reflect.Method m = ham.citybuildersim.ui.UserInterface.class.getDeclaredMethod(step);
            m.setAccessible(true);
            m.invoke(ui);
        }
        java.util.Set<String> still = new java.util.TreeSet<>();
        for (Set_ s : all) if (s.put.equals(s.f.get(s.on))) still.add(s.name);
        java.util.List<String> last = still.stream().filter(n -> !WINDOWS.containsKey(n)).toList();
        none("every figure, flag and word of the last city's is put back, or is named as the window's", last);
        none("...and every one so named is there to be", WINDOWS.keySet().stream().filter(n -> !names.contains(n)).toList());
        assertTrue("nothing is dialled up, staged or read of the new city", dialled.isEmpty() && staged.isEmpty() && news.isEmpty());
        assertTrue("the caps are the defaults", read(build, "fundCap") == null && read(finances, "borrowCap") == Auction.Cap.DEFAULT);
        assertTrue("the business open is the new city's, of the same trade", read(sector, "openSector") == g.getSectors().construction()
                && g.getSectors().construction() != lastCitys);
        assertTrue("the clock is paused, on the city's first day", Boolean.FALSE.equals(read(ui, "clockRunning"))
                && ((ClockPace) read(ui, "pace")).progress() == 0);
    }

    /** A part of the window that holds something of its own: a tab, a page of one, its chips, the clock's pace. Not the founding page, set afresh as it opens (FoundingScreen.show()), and not the kept nodes. */
    static boolean aScreens(Object o) {
        if (o == null || o.getClass().isHidden() || o.getClass().isEnum() || o.getClass().isRecord() || o instanceof javafx.scene.Node) return false;
        if (o instanceof ClockPace) return true;
        String name = o.getClass().getName();
        return name.startsWith("ham.citybuildersim.ui.") && !name.startsWith("ham.citybuildersim.ui.Kept") && !name.endsWith(".FoundingScreen");
    }

    static void cleanUp(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
            });
        } catch (java.io.IOException ignored) { }
    }
}
