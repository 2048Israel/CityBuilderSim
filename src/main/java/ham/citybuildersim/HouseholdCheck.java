package ham.citybuildersim;

/**
 * Verifies the residents' books and the demolition log.
 *
 * The household statement is the last missing side of this economy's ledger, so
 * what matters most here is that it is the OTHER SIDE of figures that already
 * exist rather than a second, differently-computed version of them. If the
 * people can be shown paying a different rent from the one landlords are shown
 * receiving, the statement is worse than useless.
 *
 * Three sections CAUSE their conditions (FS16) where they once read them off a
 * played town: the flatshare section on a one-tier town's family model and
 * hand-struck books (flatshareTown(), flatshareBooks()), the real deposit
 * rate on a founding handed the rate savers are paid (handSavingAReturn()),
 * and the commute on a bus town whose homes are handed cars (Household.cars).
 */
public class HouseholdCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) < 1e-6;
        if (!ok) fails++;
        System.out.printf("%-54s %13.4f  expected %13.4f  %s%n",
                label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-54s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** One stock across every cell: per household times households. */
    static double across(HouseholdBalance b, java.util.function.ToDoubleFunction<Household> perHousehold) {
        double total = 0;
        for (Household c : b.cells()) total += perHousehold.applyAsDouble(c) * c.households();
        return total;
    }

    /**
     * The shops' month for a fixture (0.7.43): every basket the households
     * ask for at this price, or this share of them, handed over at it
     * (HouseholdBalance.allocateGroceries(), the call Retail makes) - and
     * what they paid, the row's shopping for the next settle. No satiation
     * price is set, so a household asks for a basket a head or what its
     * money buys.
     */
    static double shop(HouseholdBalance b, double price, double delivered) {
        double sold = Math.floor(b.groceriesWanted(price) * delivered);
        b.allocateGroceries(sold, price, price);
        return sold * price;
    }

    /** Undo the settled cash flows to read the position just after the census. */
    static double openingSavings(Household c) {
        return c.savings() + c.drawn() + c.seizedSavings() - c.banked();
    }

    /** Undo lending, fees, repayment and the charge-off to read the census's debt. */
    static double openingDebt(Household c) {
        return c.debt() - c.borrowed() - c.loanFee() + c.repaid() + c.cardWrittenOff();
    }

    /** Census/estate losses apart from the card's independently tested late pipeline. */
    static double censusWriteOff(HouseholdBalance b) {
        return b.getWrittenOff() - across(b, Household::cardWrittenOff);
    }

    /** Adults in the flatshare fixture's town, all in the unskilled tier: enough that its singles divide into fives. */
    static final double FLATSHARE_ADULTS = 600;

    /** The rent a door pays in the flatshare fixture's books, in the game's thousands. */
    static final double FLATSHARE_RENT = 400;

    /** ...and the basket a head buys: living alone costs FLATSHARE_RENT + FLATSHARE_BASKET. */
    static final double FLATSHARE_BASKET = 300;

    /** The income tax of the flatshare fixture, 60% as the town this replaced had it. */
    static final double FLATSHARE_TAX = .60;

    /** What one earner takes home in the flatshare fixture: a basket paid and not a home, so a single adult is priced out of living alone and five of them are not. */
    static final double FLATSHARE_TAKE_HOME = 500;

    /** A town whose adults all work unskilled jobs: its households as the family model builds them, before any is priced out. */
    static FamilyModel flatshareTown() {
        FamilyModel town = new FamilyModel();
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.UNSKILLED.ordinal()] = FLATSHARE_ADULTS;
        town.rebuild(HouseholdMemoryCheck.staged(0, 0, 0, FLATSHARE_ADULTS, 0), jobs);
        return town;
    }

    /** That town's books struck by hand: the rent a door and the basket a head set, and a wage that takes an earner home takeHomeEach after FLATSHARE_TAX. */
    static HouseholdAccounts flatshareBooks(FamilyModel town, double takeHomeEach) {
        int un = PayTier.UNSKILLED.ordinal();
        int rows = HouseholdAccounts.RETIRED + 1;
        double earners = 0, households = 0, people = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (s.isRetired()) continue;
            double n = town.get(s, PayTier.UNSKILLED);
            earners += n * s.earners();
            households += n;
            people += n * s.size();
        }
        double gross = earners * takeHomeEach / (1 - FLATSHARE_TAX);
        double[] wages = new double[PayTier.values().length], tax = new double[PayTier.values().length];
        wages[un] = gross;
        tax[un] = gross * FLATSHARE_TAX;
        double[] peopleRow = new double[rows], homesRow = new double[rows];
        peopleRow[un] = people;
        homesRow[un] = households;
        HouseholdAccounts books = new HouseholdAccounts();
        books.refresh(gross, tax[un], FLATSHARE_RENT * households, FLATSHARE_BASKET * people, 0, 0, 0, 0, 0,
                (long) people, (long) earners, (long) earners);
        books.updateByTier(wages, tax, peopleRow, homesRow);
        return books;
    }

    public static void main(String[] args) {

        /* ==================== 1. the statement ==================== */
        System.out.println("--- the month ---");

        HouseholdAccounts hh = new HouseholdAccounts();

        // 1,000 of wages, 15% tax, 300 of rent, 400 in the shops.
        hh.update(1000, 150, 300, 400, 500, 250, 240);

        check("wages", hh.getWages(), 1000);
        check("wage tax", hh.getWageTax(), 150);
        check("take-home", hh.getDisposableIncome(), 850);
        check("rent", hh.getRent(), 300);
        check("shopping", hh.getShopping(), 400);
        check("total spending", hh.getSpending(), 700);
        check("saved", hh.getNetSaving(), 150);

        // Take-home less spending, not gross less spending: the tax is gone
        // before the people ever see it.
        check("saving rate is on take-home", hh.getSavingRate(), 150.0 / 850);
        check("effective tax rate", hh.getEffectiveTaxRate(), .15);
        check("rent burden", hh.getRentBurden(), 300.0 / 850);

        /* ============ 2. spending more than they earn ============ */
        System.out.println("\n--- living beyond it ---");

        // The case worth catching. Retail spending is driven by how many people
        // there are, not by what they earn, so nothing in the model prevents
        // this - and if it happens, money is arriving from nowhere.
        HouseholdAccounts squeezed = new HouseholdAccounts();
        squeezed.update(1000, 150, 600, 400, 500, 250, 240);

        assertTrue("spending over take-home is flagged", squeezed.isLivingBeyondIncome());
        check("...as a negative", squeezed.getNetSaving(), -150);
        assertTrue("...and a negative saving rate", squeezed.getSavingRate() < 0);
        assertTrue("rent over a third of income", squeezed.getRentBurden() > .35);
        System.out.printf("   short $%.0f a month, rent at %.0f%% of take-home%n",
                -squeezed.getNetSaving(), squeezed.getRentBurden() * 100);

        // Exactly breaking even is not living beyond it.
        HouseholdAccounts breakeven = new HouseholdAccounts();
        breakeven.update(1000, 150, 450, 400, 500, 250, 240);
        check("nothing left", breakeven.getNetSaving(), 0);
        assertTrue("...but not a shortfall", !breakeven.isLivingBeyondIncome());

        /* ==================== 3. accumulating ==================== */
        System.out.println("\n--- over time ---");

        HouseholdAccounts saver = new HouseholdAccounts();
        for (int i = 0; i < 12; i++) {
            saver.update(1000, 150, 300, 400, 500, 250, 240);
        }
        check("a year of saving 150", saver.getCumulativeSaving(), 1800);
        check("the month itself is still just one month", saver.getNetSaving(), 150);

        // A bad year eats into it, and the total can go negative - which is the
        // honest reading of a city whose people have been underpaid for years.
        for (int i = 0; i < 24; i++) {
            saver.update(1000, 150, 700, 400, 500, 250, 240);
        }
        check("two years of losing 250", saver.getCumulativeSaving(), 1800 - 24 * 250);
        assertTrue("cumulative can go negative", saver.getCumulativeSaving() < 0);

        /* ==================== 4. per head ==================== */
        System.out.println("\n--- per head ---");

        check("income per resident", hh.getIncomePerResident(), 1000.0 / 500);
        check("spending per resident", hh.getSpendingPerResident(), 700.0 / 500);
        check("average filled job pays", hh.getAverageWage(), 1000.0 / 240);
        check("people per worker", hh.getDependencyRatio(), 500.0 / 250);

        // An empty city divides by nothing and must not produce infinity.
        HouseholdAccounts empty = new HouseholdAccounts();
        empty.update(0, 0, 0, 0, 0, 0, 0);
        check("no people -> no income per head", empty.getIncomePerResident(), 0);
        check("no workers -> no average wage", empty.getAverageWage(), 0);
        check("no dependency ratio either", empty.getDependencyRatio(), 0);
        check("no income -> no saving rate", empty.getSavingRate(), 0);
        check("...nor a rent burden", empty.getRentBurden(), 0);
        check("no wages -> no tax rate", empty.getEffectiveTaxRate(), 0);

        HouseholdAccounts reset = new HouseholdAccounts();
        reset.update(1000, 150, 300, 400, 500, 250, 240);
        reset.reset();
        check("reset clears the running total", reset.getCumulativeSaving(), 0);
        check("...and the month", reset.getWages(), 0);

        /* ============ 5. it is the other side of consumption ============ */
        System.out.println("\n--- the same money, from the other end ---");

        // What households pay out IS consumption in the national accounts. If
        // these two ever diverge, one of them is wrong.
        NationalAccounts na = new NationalAccounts();
        na.update(400, 300, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0); // 400 retail, 300 rent

        HouseholdAccounts paired = new HouseholdAccounts();
        paired.update(1000, 150,
                na.getConsumptionHousing(), na.getConsumptionGoods(),
                500, 250, 240);

        check("what the people paid in rent", paired.getRent(), na.getConsumptionHousing());
        check("what they spent in shops", paired.getShopping(), na.getConsumptionGoods());
        check("household spending IS consumption",
                paired.getSpending(), na.getConsumption());

        /* ==================== 6. the demolition log ==================== */
        System.out.println("\n--- what the city lost ---");

        DemolitionLog log = new DemolitionLog();
        check("nothing lost yet", log.size(), 0);
        assertTrue("...and nothing to show", log.recent(1).isEmpty());

        log.record("Construction Depot", 3, "Construction", 10, 180);
        check("recorded", log.size(), 1);

        DemolitionLog.Entry entry = log.recent(10).get(0);
        check("quantity", entry.quantity, 3);
        assertTrue("building", "Construction Depot".equals(entry.building));
        assertTrue("sector", "Construction".equals(entry.sector));
        assertTrue("the city paid for the plot", entry.wasPaidFor());

        assertTrue("this month", "this month".equals(entry.when(10)));
        assertTrue("last month", "last month".equals(entry.when(11)));
        assertTrue("three months ago", "3 months ago".equals(entry.when(13)));
        check("months ago", entry.monthsAgo(13), 3);

        // A clock that somehow went backwards must not produce negative ages.
        check("never negative", entry.monthsAgo(5), 0);

        // Abandoned plots read differently from ones the city bought back.
        log.record("Electric Arc Furnace", 1, "Heavy Industry", 11, 0);
        assertTrue("abandoned plot", !log.recent(11).get(0).wasPaidFor());

        /* ==================== 7. it fades out ==================== */
        System.out.println("\n--- and stops showing eventually ---");

        assertTrue("still visible after a year", log.recent(10 + 12).size() == 2);
        assertTrue("still there at the limit",
                !log.recent(10 + DemolitionLog.KEEP_MONTHS).isEmpty());
        assertTrue("gone a month later",
                log.recent(11 + DemolitionLog.KEEP_MONTHS + 1).isEmpty());
        assertTrue("...but not forgotten by all()", log.all().size() == 2);

        // Newest first, so the eye lands on what just happened.
        assertTrue("newest first", "Electric Arc Furnace".equals(log.recent(11).get(0).building));

        // Nonsense is refused rather than stored.
        DemolitionLog strict = new DemolitionLog();
        strict.record(null, 3, "Retail", 5, 0);
        strict.record("House", 0, "Real Estate", 5, 0);
        strict.record("House", -2, "Real Estate", 5, 0);
        check("nothing nonsensical stored", strict.size(), 0);

        // Bounded, so a city demolishing every month cannot grow this forever.
        DemolitionLog busy = new DemolitionLog();
        for (int m = 1; m <= 200; m++) {
            busy.record("House", 1, "Real Estate", m, 8);
        }
        assertTrue("the log is capped", busy.size() <= 40);
        assertTrue("and keeps the newest",
                busy.all().get(0).month == 200);

        log.clear();
        check("cleared", log.size(), 0);

        /* ==================== 8. the same books, per tier ==================== */
        System.out.println("\n--- split seven ways ---");

        /*
         * THE ROWS MUST ADD UP TO THE TOTAL. That is the only claim worth making
         * about a breakdown: if the parts and the whole disagree, one of them is
         * a second, differently-computed version of the other, which is the
         * failure this whole file exists to prevent.
         */
        HouseholdAccounts split = new HouseholdAccounts();
        split.update(1000, 150, 300, 400, 500, 250, 240);

        int rows = HouseholdAccounts.RETIRED + 1;
        double[] wagesByTier = new double[PayTier.values().length];
        double[] taxByTier   = new double[PayTier.values().length];
        wagesByTier[PayTier.UNSKILLED.ordinal()] = 600;
        wagesByTier[PayTier.SKILLED.ordinal()]   = 400;
        taxByTier[PayTier.UNSKILLED.ordinal()]   = 60;
        taxByTier[PayTier.SKILLED.ordinal()]     = 90;

        double[] people = new double[rows];
        double[] houses = new double[rows];
        people[PayTier.UNSKILLED.ordinal()] = 300;
        people[PayTier.SKILLED.ordinal()]   = 150;
        people[HouseholdAccounts.RETIRED]   = 50;
        houses[PayTier.UNSKILLED.ordinal()] = 150;
        houses[PayTier.SKILLED.ordinal()]   = 70;
        houses[HouseholdAccounts.RETIRED]   = 40;

        split.updateByTier(wagesByTier, taxByTier, people, houses);

        double sumWages = 0, sumTax = 0, sumRent = 0, sumShop = 0, sumPeople = 0;
        for (int r = 0; r < rows; r++) {
            sumWages += split.getRowWages(r);
            sumTax   += split.getRowTax(r);
            sumRent  += split.getRowRent(r);
            sumShop  += split.getRowShopping(r);
            sumPeople += split.getRowPeople(r);
        }
        check("the tiers' wages add up to the city's", sumWages, split.getWages());
        check("...and their tax", sumTax, split.getWageTax());
        check("...and their rent", sumRent, split.getRent());
        check("...and their shopping", sumShop, split.getShopping());
        check("everybody is in exactly one row", sumPeople, 500);

        /*
         * RENT FOLLOWS FRONT DOORS, THE SHOP FOLLOWS HEADS, and the two must not
         * be the same rule - which they were until 2026-09-07.
         *
         * ham.citybuildersim.sectors.RealEstate.getRentIncome() charges every let home the same
         * figure whoever is in it, because that is what a landlord charges for:
         * the flat. Splitting it by headcount instead billed a family of five
         * five times what it billed a single adult in the identical flat, so
         * every large household read as unable to afford to live here. The shop
         * genuinely is a headcount - retail demand is min(coverage, population)
         * - so it keeps the old rule.
         *
         * 150 of 260 homes carry 57.7% of the rent; 300 of 500 people carry 60%
         * of the shopping. That the two figures now DIFFER is the point of the
         * assertion: identical numbers here is what the bug looked like.
         */
        check("rent follows front doors", split.getRowRent(PayTier.UNSKILLED.ordinal()),
                300 * (150 / 260.0));
        check("the shop follows heads",
                split.getRowShopping(PayTier.UNSKILLED.ordinal()), 240);
        assertTrue("...and the two are not the same split",
                Math.abs(split.getRowRent(PayTier.UNSKILLED.ordinal()) / split.getRent()
                        - split.getRowShopping(PayTier.UNSKILLED.ordinal()) / split.getShopping())
                        > .01);

        /*
         * ONE HOUSEHOLD, AND THE SHAPES INSIDE A TIER.
         *
         * The tier row averages across every shape in it, which is the one
         * household nobody lives in. statementFor() splits it: same rent per
         * door for all of them, shopping by size, wages by earners. These
         * assert the three rules rather than the numbers, because the numbers
         * are the fixture's and the rules are the model's.
         */
        assertTrue("rent per door is the city's rent over its households",
                Math.abs(split.rentPerHousehold() - 300 / 260.0) < 1e-9);
        assertTrue("the shop per head is its shopping over its people",
                Math.abs(split.shoppingPerHead() - 400 / 500.0) < 1e-9);

        /*
         * THE RETIRED ROW EARNS NOTHING. There is no pension in this game, so a
         * pensioner household is pure outgoing - and it must not be quietly
         * folded into the unskilled row, which is where FamilyModel stores it by
         * convention. If this ever reads non-zero, somebody has summed a tier
         * column instead of asking for the working households in it.
         */
        check("pensioners earn nothing",
                split.getRowWages(HouseholdAccounts.RETIRED), 0);
        assertTrue("...so their row is a deficit",
                split.getRowSaving(HouseholdAccounts.RETIRED) < 0);
        assertTrue("...and it is labelled as theirs",
                split.getRowLabel(HouseholdAccounts.RETIRED).contains("Retired"));

        // A malformed split is refused whole rather than half-applied.
        split.updateByTier(wagesByTier, taxByTier, new double[]{1, 2}, houses);
        check("a malformed split is refused",
                split.getRowPeople(PayTier.UNSKILLED.ordinal()), 0);

        /* ---- and the tax split is the tax the city actually charges ---- */
        TaxPolicy policy = new TaxPolicy();
        policy.setIncomeTaxRate(.20);
        policy.setWageOffset(WageBand.values()[0], -.10);
        policy.setWageOffset(WageBand.values()[WageBand.values().length - 1], .10);

        double[] perType = new double[JobType.values().length];
        for (int i = 0; i < perType.length; i++) perType[i] = 100 * (i + 1);

        double[] perTier = policy.wageTaxPerTier(perType, null);
        double tierSum = 0;
        for (double t : perTier) tierSum += t;

        /*
         * The bug this replaced: Game computed the residents' tax as
         * `wages * incomeTaxRate` while the city collected the banded figure.
         * They agreed exactly whenever every offset was zero, which is why it
         * survived - so this check deliberately sets two offsets first, and
         * measures a 23% gap on a played city when it is not applied.
         */
        check("the tier split IS the wage tax", tierSum,
                policy.wageTaxOn(perType, null));

        double flatWay = 0;
        for (double w : perType) flatWay += w;
        flatWay *= policy.getIncomeTaxRate();
        assertTrue("...and a flat rate on the total is NOT the same number",
                Math.abs(flatWay - tierSum) > 1);

        /* ==================== 9. rent is per home, not per head ==================== */
        System.out.println("\n--- what a home costs ---");

        /*
         * THE COMPLAINT THIS ANSWERS. Jerus, reading the per-tier statement:
         * "not only is there no room for rent to increase... but already people
         * are broke." Rent was $350 a month PER RESIDENT, so a family of six
         * paid $2,099 on two unskilled wages of $1,600 - 131% - while a childless
         * couple on the same two wages paid 44%. Children cost rent and earned
         * nothing.
         *
         * The claim now is that a household pays for its HOME and nothing else,
         * so every shape with the same earners pays the same share whatever its
         * size. That is the whole fix, in one assertion.
         */
        BuildingManager rentBm = new BuildingManager();
        rentBm.initializeTemplates();
        BuildingsTemplate house = rentBm.getTemplateByName("House");

        /*
         * THE YARDSTICK AND THE HOUSE ARE DIFFERENT NUMBERS NOW.
         *
         * This asserted that the House held exactly REFERENCE_HOME_CAPACITY, on
         * the reasoning that the rent price was derived from it. It is not: the
         * reference is the four-person home the affordability target is struck
         * against, and the House grew to six so that a large family and a
         * five-adult flatshare have somewhere to live. What survives is the
         * relationship - a House is at least the reference home, in one
         * dwelling, and therefore costs at least the reference rent.
         */
        assertTrue("a House is at least the home the rent target is struck against",
                house.getCapacity() >= ham.citybuildersim.sectors.RealEstate.REFERENCE_HOME_CAPACITY);
        assertTrue("...and it is the biggest home in the game",
                house.homeSize() >= rentBm.getTemplateByName("Low-Rise Apartments").homeSize()
                        && house.homeSize() >= rentBm.getTemplateByName("Studio Apartments").homeSize());
        assertTrue("...so it costs more than the reference home does",
                house.getCapacity() * 1.0 / ham.citybuildersim.sectors.RealEstate.REFERENCE_HOME_CAPACITY > 1);
        check("...in a single dwelling", house.getDwellings(), 1);

        ham.citybuildersim.sectors.RealEstate rentCh = new ham.citybuildersim.sectors.RealEstate();
        rentCh.setHousehold(1600);      // 400 houses of four
        rentCh.setHomes(400);
        rentCh.setPopulation(1218);
        rentCh.setOccupiedHomes(400);

        check("a home is charged for its size, not its occupants",
                rentCh.getRentIncome(), 1600 * rentCh.getRentPrice());
        check("the average home here holds four", rentCh.averageHomeSize(), 4);

        double homeRent = rentCh.averageHomeSize() * rentCh.getRentPrice();
        double coupleIncome = 2 * PayTier.UNSKILLED.getMonthlyWage();
        System.out.printf("   one home costs $%.0f; two unskilled wages are $%.0f%n",
                homeRent * 1000, coupleIncome * 1000);
        check("a working couple pays the burden the price was set for",
                homeRent / coupleIncome, ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN);
        assertTrue("...and a family of six pays exactly the same, not three times it",
                Math.abs(homeRent / coupleIncome - ham.citybuildersim.sectors.RealEstate.TARGET_RENT_BURDEN) < 1e-9);

        /*
         * EMPTY HOMES EARN NOTHING, and this is the assertion that caught a
         * regression. The first version charged for every home the city had
         * built rather than every home somebody lived in, which meant a city
         * that overbuilt housing raised its own rent bill without gaining a
         * single tenant - worse than the per-head version it replaced, which at
         * least capped rent at the population.
         */
        rentCh.setOccupiedHomes(200);
        check("half let, half the rent", rentCh.getRentIncome(),
                200 * 4 * rentCh.getRentPrice());
        rentCh.setOccupiedHomes(0);
        check("nobody home, no rent", rentCh.getRentIncome(), 0);

        // More households than front doors: everybody crowds into what exists,
        // and nobody pays twice for the same roof.
        rentCh.setOccupiedHomes(900);
        check("a crowded city still only has 400 rents to pay",
                rentCh.getRentIncome(), 1600 * rentCh.getRentPrice());

        /* ==================== 10. pensions ==================== */
        System.out.println("\n--- contributions and pensions ---");

        /*
         * THE ROW THIS EXISTS FOR. Splitting the books by tier put
         * "Retired (no earner)  earned $0  -$95.8k" on screen: a seventh of the
         * city's households with NO income of any kind, paying rent out of money
         * that did not exist. Jerus: "add cpp to everyones pay, aka they pay a
         * tad, and make it so that the government pays for the seniors."
         */
        check("the pension follows the wage table, not a typed-in figure",
                SocialSecurity.pensionPerSenior(),
                SocialSecurity.PENSION_REPLACEMENT * PayTier.UNSKILLED.getMonthlyWage());
        check("contributions are a slice of the wage bill",
                SocialSecurity.contributionsOn(1000 * PriceLevel.FACTOR),
                1000 * PriceLevel.FACTOR * SocialSecurity.CONTRIBUTION_RATE);
        assertTrue("...and it really is only a tad",
                SocialSecurity.CONTRIBUTION_RATE < .10);

        /*
         * THE TWO HALVES DO NOT BALANCE, ON PURPOSE. Contributions scale with
         * workers and pensions with pensioners, so coverage is a pure function
         * of the dependency ratio - a city that ages buys a structural deficit
         * without changing a single policy. Asserted as a DIRECTION rather than
         * a level, since the level depends on the city.
         */
        double youngCoverage = SocialSecurity.coverage(1000 * PriceLevel.FACTOR, 50);
        double oldCoverage   = SocialSecurity.coverage(1000 * PriceLevel.FACTOR, 200);
        System.out.printf("   same wage bill, 50 pensioners: %.0f%% covered;"
                + " 200 pensioners: %.0f%%%n", youngCoverage * 100, oldCoverage * 100);
        assertTrue("an ageing city covers less of its own pension bill",
                oldCoverage < youngCoverage);
        check("a city with no pensioners owes nothing",
                SocialSecurity.pensionsFor(0), 0);
        check("...and is fully covered by definition",
                SocialSecurity.coverage(1000 * PriceLevel.FACTOR, 0), 1);
        check("the shortfall is what contributions do not reach",
                SocialSecurity.shortfall(1000 * PriceLevel.FACTOR, 200),
                SocialSecurity.pensionsFor(200) - SocialSecurity.contributionsOn(1000 * PriceLevel.FACTOR));


        /* ---- and a household outside the families can have mouths in it ----

           A STUDENT AND A LAID-OFF PARENT GO ON BEING PARENTS. Since 2026-09-15
           the children of an adult who leaves work go with them rather than
           into the orphan section, so these two cells hold dependants - a
           fraction per household, because a cell is an average of thousands.

           THE MOUTHS AND THE EARNERS ARE DIFFERENT NUMBERS AND BOTH ARE USED.
           A student with children shops and is billed for all of them, out of a
           grant and a loan; the income split is by GROWN-UPS, and a student
           with two children is still one wallet. Reading the wrong one of those
           is how the over-85s came to draw no pension three days earlier, so
           both are asserted here against one household rather than left to a
           row total that would hide either.
           ------------------------------------------------------------------ */
        HouseholdBalance kin = new HouseholdBalance();
        kin.setOutsideCensus(c -> c instanceof StudentHousehold ? 100 : 0);
        kin.setOutsideDependants(c -> c instanceof StudentHousehold ? 0.6 : 0);
        double[] kinIncome = new double[HouseholdBalance.ROWS];
        kinIncome[Household.STUDENT_ROW] = 100 * 2.0;      // two apiece
        double[] kinNone = new double[HouseholdBalance.ROWS];
        kin.advanceMonth((s, t) -> 0, kinIncome, 0, kinNone, kinNone, 0, .05, 1);

        Household student = kin.students();
        check("fixture: a hundred student households", student.households(), 100);
        check("one of them is an adult and their dependants", student.headcount(), 1.6);
        check("...so the cell is a hundred and sixty people", student.people(), 160);
        check("a student with children is still ONE wallet", student.grownUps(), 1);
        check("...so the row's income is split by wallets and they take home a whole one",
                student.disposable(), 2.0);

        HouseholdBalance kinSolo = new HouseholdBalance();
        kinSolo.setOutsideCensus(c -> c instanceof StudentHousehold ? 100 : 0);
        kinSolo.advanceMonth((s, t) -> 0, kinIncome, 0, kinNone, kinNone, 0, .05, 1);
        check("a student with nobody is one person, as they always were",
                kinSolo.students().headcount(), 1);

        /*
         * AND THE FEES FOLLOW THE MOUTHS, asserted in the one row that can tell
         * the difference. A fee kinSplit is PRO RATA within a row, so a row with a
         * single cell in it hands that cell the whole total whatever its
         * headcount - the students' row would have passed this reading size()
         * or headcount() or anything else. The out-of-work row has three cells,
         * so giving two of them different numbers of children is a fixture that
         * can actually fail: the one with a child in it must carry twice the
         * share of the city's doctors' bill.
         */
        HouseholdBalance kinSplit = new HouseholdBalance();
        kinSplit.setOutsideCensus(c -> c instanceof UnemployedHousehold u
                && u.status() != UnemployedHousehold.Status.UNHOUSED ? 100 : 0);
        kinSplit.setOutsideDependants(c -> c instanceof UnemployedHousehold u
                && u.status() == UnemployedHousehold.Status.ON_EI ? 1 : 0);
        double[] outIncome = new double[HouseholdBalance.ROWS];
        outIncome[Household.UNEMPLOYED_ROW] = 200 * 8.0;
        double[] outFees = new double[HouseholdBalance.ROWS];
        outFees[Household.UNEMPLOYED_ROW] = 300;            // 300 over 300 people
        kinSplit.advanceMonth((s, t) -> 0, outIncome, 0, outFees, kinNone, 0, .05, 1);

        Household kinParent = kinSplit.unemployed(UnemployedHousehold.Status.ON_EI);
        Household kinAlone   = kinSplit.unemployed(UnemployedHousehold.Status.OFF_EI);
        check("fixture: two out-of-work cells, one of them with a child in it",
                kinParent.headcount() - kinAlone.headcount(), 1);
        check("the claimant with a child is billed for two heads",
                kinParent.disposable() - kinParent.afterFixed(), 2);
        check("...and the one without a child for one",
                kinAlone.disposable() - kinAlone.afterFixed(), 1);
        check("...so the row's bill is still all of it and no more",
                100 * (kinParent.disposable() - kinParent.afterFixed())
                        + 100 * (kinAlone.disposable() - kinAlone.afterFixed()), 300);
        /*
         * AND A CHILD DRAWS NO EI, which is the other half of the same point
         * and it corrected this fixture on its first run. The income split is
         * by earningWeight(), and UnemployedHousehold overrides that to ONE
         * while the claim is live and ZERO after it runs out - so the whole
         * benefit goes to the hundred households still on EI, whatever anybody
         * is feeding. The first draft asserted the two cells drew the same and
         * was wrong about the model, not about the change.
         */
        check("the benefit goes to the claimants, and a child does not draw one",
                kinParent.disposable(), outIncome[Household.UNEMPLOYED_ROW] / 100);
        check("...so a household whose EI has run out draws nothing, child or no child",
                kinAlone.disposable(), 0);

        /* ---- and a pensioner is a pensioner in whichever band ----

           THE BUG THIS EXISTS FOR, found 2026-09-15 the day the senior band
           split. RetiredHousehold.grownUps() answered "members of SENIOR", and
           HouseholdBalance splits each row's income across its cells BY THAT
           WEIGHT - so the moment the over-85s got their own shapes, an elder
           household weighed nothing in the split and drew no pension at all.
           Nobody noticed for a batch: the pension BILL was right, the money
           audit balanced (the same total went out, just to the wrong cells),
           and every harness passed. What it did was quiet and slow - an elder
           paid rent out of savings until there were none, the landlord's
           revenue fell, and it shed plant under the rule that a firm which
           cannot pay must. Measured on DenominationCheck's founding: 7,955
           homes and 18,400 people down to 2,881 and 4,200 over fifteen years,
           where the same city on the shipped build never lost one home.

           Asserted against the SHAPE'S OWN CENSUS rather than a list of band
           names, so a third retired band cannot reintroduce it.
           ------------------------------------------------------------------ */
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            check("every one of a " + shape.getLabel().toLowerCase() + " is a pensioner",
                    RetiredHousehold.pensionersIn(shape), shape.size());
            check("...and the row split weighs them all",
                    new RetiredHousehold(shape, PayTier.UNSKILLED).grownUps(), shape.size());
        }

        /*
         * AND IN A LIVE BOOK, which is where the weight is actually used: one
         * senior alone and one elder alone, the row handed two pensions, and
         * each must come away with one. The census CAUSES the condition - two
         * retired cells in different bands - and the assertion is against the
         * model's own pension, not a number typed here.
         */
        HouseholdBalance retired = new HouseholdBalance();
        double pensionEach = SocialSecurity.pensionPerSenior();
        double[] retIncome = new double[HouseholdBalance.ROWS];
        retIncome[Household.RETIRED_ROW] = 2 * pensionEach;
        double[] retNone = new double[HouseholdBalance.ROWS];
        double[] retSpent = new double[HouseholdBalance.ROWS];
        retired.advanceMonth((s, t) -> s == FamilyStructure.SENIOR_ALONE
                        || s == FamilyStructure.ELDER_ALONE ? 1 : 0,
                retIncome, 0, retNone, retSpent, 0, .05, 1);
        // A city with nobody working retires everybody from the bottom tier (HS1: HouseholdBalance.retiredMix()).
        Household senior = retired.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED);
        Household elder  = retired.cell(FamilyStructure.ELDER_ALONE, PayTier.UNSKILLED);
        check("a senior living alone draws one pension", senior.disposable(), pensionEach);
        check("...and an elder living alone draws the same one",
                elder.disposable(), pensionEach);


        /* ============ THE BUDGET CONSTRAINT ============

           Until 2026-09-07 the shops sold `min(coverage, population)` - one
           basket a person, at no price anybody had to be able to pay. So a
           household could be shown spending more than it earned every month for
           three hundred months and the money came from nowhere, which is the
           one failure this whole file exists to catch.

           HouseholdBalance is the constraint. These assert the waterfall Jerus
           specified - savings, then credit, then hunger - at the level of the
           rule rather than of any city's numbers.
           ========================================================= */
        System.out.println("\n--- a household short of money spends its savings, then borrows ---");

        /*
         * PER CELL, since 2026-09-10. The balance is handed a CENSUS - who
         * lives in each shape at each tier - and the row's money, and splits
         * the money across the cells itself. So a fixture says which
         * households it has: a hundred unskilled couples, two people each,
         * with the whole of the row's take-home between them.
         */
        HouseholdBalance bal = new HouseholdBalance();
        int R = HouseholdBalance.ROWS;
        int U = PayTier.UNSKILLED.ordinal();

        double[][] fixtureMix = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> census =
                (s, t) -> fixtureMix[s.ordinal()][t.ordinal()];

        double[] income = new double[R];
        double[] fees = new double[R];
        double[] spent = new double[R];
        fixtureMix[FamilyStructure.COUPLE.ordinal()][U] = 100;   // two people a household
        income[U] = 100 * 1.0;   // $1.00 a household, in the game's thousands
        double rentEach = .60;   // more than half of it, so the shop cannot be covered
        double basket = .25;     // per head, so a household of two needs .50
        // Follow this poor cohort's survivors. Holding its census at 100
        // would silently replace each bankruptcy departure with a newcomer
        // carrying the opening cash buffer, changing the poverty premise.
        Runnable poorMonth = () -> {
            fixtureMix[FamilyStructure.COUPLE.ordinal()][U] = Math.max(0,
                    fixtureMix[FamilyStructure.COUPLE.ordinal()][U] - bal.getLeavingCity());
            bal.censusOnly(census);
            income[U] = fixtureMix[FamilyStructure.COUPLE.ordinal()][U];
            spent[U] = shop(bal, basket, 1);
            bal.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 1);
        };

        /*
         * THE SPEND FOLLOWS WHAT THE SHOPS HANDED OVER, as it does in the
         * game: the households ask for baskets at the price and the shops hand
         * them over (shop() below - since 0.7.43; until then the shops sold
         * the plan, in money, and the fixture charged households x planned).
         * A fixture that charged a fixed amount every month would be testing
         * a household nobody has, and its debt would grow without a ceiling
         * because nothing was telling it to stop.
         */
        bal.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 1);
        double opening = bal.getSavings(U);
        double rateWhenClear = bal.getRate(U);
        assertTrue("a founding household is not destitute on day one", opening > 0);
        assertTrue("...by about the buffer the dial names",
                opening >= 1.0 * HouseholdBalance.OPENING_BUFFER_MONTHS - 1e-9);

        double savingsBefore = bal.getSavings(U);
        poorMonth.run();
        assertTrue("SAVINGS GO FIRST", bal.getSavings(U) < savingsBefore);
        assertTrue("...while the thin-buffered share borrows and its neighbours retain savings",
                bal.getDebt(U) > 0 && bal.getSavings(U) > 0);
        check("the opening card rate is the bank household rate plus the agreed card spread",
                rateWhenClear, Math.min(Bank.CARD_RATE_CAP, .05 + Bank.CARD_SPREAD));

        // Run it until the savings are gone.
        for (int m = 0; m < 40; m++) {
            poorMonth.run();
        }
        assertTrue("the savings run out", bal.getSavings(U) < 1e-9);
        assertTrue("...THEN THEY BORROW", bal.getDebt(U) > 0);
        assertTrue("...at a rate over the risk-free one",
                bal.getRate(U) > .05 + 1e-9);
        assertTrue("...which climbs with what they already owe",
                bal.getRate(U) > rateWhenClear + HouseholdBalance.RISK_SLOPE * 1e-3);
        assertTrue("...and never past the cap",
                bal.getRate(U) <= HouseholdBalance.MAX_RATE + 1e-9);

        /*
         * And keep going until the credit runs out too.
         *
         * MEASURED OVER THE CYCLE, NOT IN THE MONTH THE LOOP STOPS ON, and
         * that is a correction rather than a flourish. A household that has
         * been discharged is locked out for a year and then gets its credit
         * line back, so it eats short for eleven months and buys a full basket
         * in the twelfth. The first version of this assertion read whichever
         * month the loop happened to end in, and once bankruptcy went in it
         * landed on that twelfth month and failed - a fixture reading the
         * phase of an oscillation rather than its level.
         */
        double shortMonths = 0, fullMonths = 0, plannedTotal = 0, subsistenceTotal = 0;
        for (int m = 0; m < 400; m++) {
            poorMonth.run();
            if (m >= 100) {   // past the savings and the first slide into debt
                plannedTotal += bal.getPlanned(U);
                subsistenceTotal += bal.getSubsistence(U);
                if (bal.getPlanned(U) < bal.getSubsistence(U) - 1e-9) shortMonths++;
                else fullMonths++;
            }
        }
        assertTrue("the debt stops at the ceiling, it does not run away",
                bal.getDebt(U) <= HouseholdBalance.CREDIT_LIMIT_MONTHS * 1.0 + .5);
        System.out.printf("   short in %.0f months of %.0f; planned $%.3fk against $%.3fk of subsistence%n",
                shortMonths, shortMonths + fullMonths,
                plannedTotal / (shortMonths + fullMonths),
                subsistenceTotal / (shortMonths + fullMonths));
        assertTrue("...AND THEN THEY EAT LESS", plannedTotal < subsistenceTotal - 1e-9);
        assertTrue("...in most months, not just on average", shortMonths > fullMonths);
        assertTrue("...which the health service can see", bal.getHungerRate() > 0);

        System.out.println("\n--- and a household with money to spare pays it down, then banks it ---");

        HouseholdBalance rich = new HouseholdBalance();
        fixtureMix[FamilyStructure.COUPLE.ordinal()][U] = 100; // this separate fixture is a fresh hundred households
        income[U] = 100 * 4.0;
        spent[U] = 0;
        for (int m = 0; m < 6; m++) {
            rich.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 1);
            spent[U] = shop(rich, basket, 1);
        }
        assertTrue("a household with a surplus banks it", rich.getSavings(U) > 0);
        assertTrue("...and retains a debt-free share instead of everybody revolving",
                rich.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED).revolving() < 1);
        assertTrue("...and is not hungry", rich.getHungerRate() == 0);

        /*
         * SPENDING FOLLOWS INCOME UPWARD TOO, which is the half that is easy to
         * forget. Without it the rich bank everything - measured at $715,012 a
         * household after three hundred months - and the constraint only ever
         * bites downward.
         */
        assertTrue("a rich household WANTS more than a basket",
                rich.getWant(U) > rich.getSubsistence(U));
        assertTrue("...but a poor one wants exactly a basket, not less",
                Math.abs(bal.getWant(U) - bal.getSubsistence(U)) < 1e-9);

        System.out.println("\n--- the supply side starves people who had the money ---");

        HouseholdBalance shelves = new HouseholdBalance();
        income[U] = 100 * 4.0;
        spent[U] = 0;
        shelves.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 1);
        spent[U] = shop(shelves, basket, 0);
        shelves.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 0);
        assertTrue("empty shelves are hunger even in a rich city",
                shelves.getHungerRate() > 0);

        /* ============ SIXTY-EIGHT CELLS, AND THE MONEY FOLLOWS THE PEOPLE ============

           Jerus, 2026-09-10: "I need it per household and pay tier type...
           an object, being the basic, and then each extends... that way it's
           a lot easier to sum everything up, or modify across all."

           Every cell of the family matrix is a Household with its own books.
           FamilyModel still re-allocates every household each month, so the
           thing that makes a per-cell stock mean anything is the rule that
           moves the money with the people when the cells change - and every
           claim below is CAUSED: a census is changed and the money is read.
           ======================================================================== */
        System.out.println("\n--- every cell has its own books, and they sum to the rows ---");

        HouseholdBalance cellsBal = new HouseholdBalance();
        int S = PayTier.SKILLED.ordinal();
        double[][] city = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> who =
                (s, t) -> city[s.ordinal()][t.ordinal()];
        int single = FamilyStructure.SINGLE_ADULT.ordinal();
        int couple = FamilyStructure.COUPLE.ordinal();
        int large  = FamilyStructure.LARGE_FAMILY.ordinal();
        int shared = FamilyStructure.SHARED_ADULTS.ordinal();
        int withChild = FamilyStructure.COUPLE_CHILD.ordinal();
        int withTeen  = FamilyStructure.COUPLE_TEEN.ordinal();
        int seniorAlone  = FamilyStructure.SENIOR_ALONE.ordinal();

        city[single][U] = 100;      // 100 earners
        city[couple][U] = 100;      // 200 earners
        city[large][U]  = 50;       // 100 earners: 400 in the row
        city[seniorAlone][0]  = 40;       // pensioners, no tier
        double[] pay = new double[R];
        pay[U] = 400 * 2.0;         // $2.00 an earner
        pay[HouseholdAccounts.RETIRED] = 40 * 1.0;
        double[] noFees = new double[R];
        double[] bought = new double[R];
        cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);

        // Since 2026-09-11: and eight outside the families - the out of work in
        // three situations, the students, the orphans of three bands, and
        // (that night) the prisoners' ledger.
        // Four retired rows since the seniors split at 85 (2026-09-15): the two
        // senior shapes and the two elder ones, one cell each; six each since
        // HS1, one a tier the retired left.
        // And the owner families' ledger since BO1 (2026-11-10), one cell after the prisoners'.
        // And the young's since HS2: seven working shapes by six tiers, after the established's eleven.
        assertTrue("a hundred and forty-one cells: eleven established working shapes and seven young by six tiers, four retired by six former tiers, nine outside the families",
                cellsBal.cellCount() == 11 * 6 + 7 * 6 + 4 * 6 + 3 + 1 + 3 + 1 + 1);
        Household one = cellsBal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household two = cellsBal.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        Household six = cellsBal.cell(FamilyStructure.LARGE_FAMILY, PayTier.UNSKILLED);
        // ...retired from the tier the working census holds, the unskilled here (HS1).
        Household old = cellsBal.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED);
        check("a single adult takes home one wage", one.disposable(), 2.0);
        check("a couple takes home two", two.disposable(), 4.0);
        check("a large family, two earners, takes home two", six.disposable(), 4.0);
        check("a pensioner draws the pension", old.disposable(), 1.0);
        assertTrue("a working cell is a WorkingHousehold", one instanceof WorkingHousehold);
        assertTrue("a retired cell is a RetiredHousehold, with no tier",
                old instanceof RetiredHousehold && old.tier() == null);
        check("the cells' take-home sums to the row's",
                cellsBal.sumRow(U, c -> c.disposable() * c.households()), pay[U]);
        // What they opened with is what they hold less what the month banked.
        check("the buffer is per household of the CELL, not of the tier",
                openingSavings(two), 4.0 * HouseholdBalance.OPENING_BUFFER_MONTHS);
        check("...so a single adult opens with half a couple's",
                openingSavings(one), 2.0 * HouseholdBalance.OPENING_BUFFER_MONTHS);
        check("the row's per-household figure is the cells' weighted average",
                cellsBal.getSavings(U),
                (one.totalSavings() + two.totalSavings() + six.totalSavings()) / 250);
        check("sum() adds up every cell",
                cellsBal.sum(Household::totalSavings), cellsBal.totalSavings());
        check("...and the households in every cell are the city's",
                cellsBal.sum(Household::households), 290);

        // Modify across all: forEach reaches every cell.
        cellsBal.forEach(c -> c.redenominate(1));
        check("forEach touches every cell and changes nothing at scale one",
                cellsBal.totalSavings(),
                one.totalSavings() + two.totalSavings() + six.totalSavings() + old.totalSavings());

        System.out.println("\n--- the money follows the people ---");

        // Let them all save something first, so there is money to follow.
        for (int m = 0; m < 3; m++) {
            for (int r = 0; r < R; r++) bought[r] = 0;
            cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);
        }
        double cityBefore = cellsBal.totalSavings();
        double coupleEach = two.savings();

        /*
         * A CHILD AGES INTO A TEEN. Fifty couples with a child become fifty
         * couples with a teen: the same families, the same money, a different
         * cell. Set up as a fresh cell so the move is unmistakable.
         */
        city[withChild][U] = 50;
        cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);
        Household child = cellsBal.cell(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED);
        Household teen  = cellsBal.cell(FamilyStructure.COUPLE_TEEN, PayTier.UNSKILLED);
        cellsBal.censusOnly(who); // settle the prior month's queued departures before this separate birthday case
        double familyEach = child.savings();
        assertTrue("fifty new families arrived with the buffer", familyEach > 0);
        double before = cellsBal.totalSavings();
        double writtenBefore = cellsBal.getWrittenOff();

        city[withChild][U] = 0;
        city[withTeen][U] = 50;
        bought[U] = cellsBal.getHouseholds(U) * cellsBal.getPlanned(U) * 0;   // nothing bought: the stock is what moves
        cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);
        check("the child's cell is empty", child.households(), 0);
        check("...the teen's cell holds them", teen.households(), 50);
        check("...WITH THEIR MONEY: the teen's family opened with what the child's had",
                openingSavings(teen), familyEach);
        check("nothing was written off by the census for a birthday", censusWriteOff(cellsBal), 0);
        check("...and nothing left the city", cellsBal.getTakenAway(), 0);

        /*
         * FIVE SINGLES TAKE A FLATSHARE. Five households become one; weighed
         * by households, four of them would have "left" and the flatshare
         * would inherit a fifth of their money. Weighed by the adults in them
         * it is five for five.
         */
        cellsBal.censusOnly(who);
        double singleEach = one.savings();
        double singlesTotal = one.totalSavings();
        city[single][U] = 50;
        city[shared][U] = 10;
        cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);
        Household flatshare = cellsBal.cell(FamilyStructure.SHARED_ADULTS, PayTier.UNSKILLED);
        double flatMonth = flatshare.banked();   // what the flatshare put by this month
        assertTrue("five singles sharing carry FIVE wallets into the flatshare",
                Math.abs(openingSavings(flatshare) - 5 * singleEach) < 1e-6);
        assertTrue("...and the singles who stayed have what they had",
                one.savings() >= singleEach - 1e-9);
        check("nothing was written off by the census for a lease", censusWriteOff(cellsBal), 0);
        check("...and nothing left the city", cellsBal.getTakenAway(), 0);

        /*
         * A JOB CHANGE CROSSES A TIER. Forty unskilled couples become forty
         * skilled couples: the money crosses the row boundary with them,
         * because the pool runs within the tier first and then across the
         * city.
         */
        cellsBal.censusOnly(who);
        double coupleNow = two.savings();
        city[couple][U] = 60;
        city[couple][S] = 40;
        pay[S] = 80 * 3.0;
        pay[U] = 420 * 2.0;   // 50 + 120 + 100 + 100 + 50 earners still in the row
        cellsBal.advanceMonth(who, pay, .50, noFees, bought, .20, .05, 1);
        Household skilledCouple = cellsBal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        check("a couple promoted to skilled brings its savings up the ladder",
                openingSavings(skilledCouple), coupleNow);
        check("...and nothing left the city", cellsBal.getTakenAway(), 0);

        /*
         * DEPARTURES TAKE THEIR SAVINGS AND LEAVE THEIR DEBT ON THE BANK.
         * Nobody gains, so the loss is real: the savings are gone with them,
         * and the debt is the bank's loss - which is what the old per-row rule
         * did and the only part of it that was ever about leaving.
         */
        HouseholdBalance leaving = new HouseholdBalance();
        double[][] town = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> townCensus =
                (s, t) -> town[s.ordinal()][t.ordinal()];
        Household broke = leaving.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        double[] thin = new double[R];
        double[] eat = new double[R];

        // Comfortable first, so there are savings to take.
        town[couple][U] = 100;
        for (int m = 0; m < 3; m++) {
            thin[U] = 100 * 3.0;
            eat[U] = 100 * 2 * .25;
            leaving.advanceMonth(townCensus, thin, 1.0, noFees, eat, .25, .05, 1);
        }
        leaving.censusOnly(townCensus);
        double savingsEach = broke.savings();
        double comfortableDebtEach = broke.debt();
        assertTrue("the fixture saved something - or the next line proves nothing", savingsEach > 0);
        town[couple][U] = 80;
        thin[U] = 80 * 3.0;
        eat[U] = 80 * 2 * .25;
        leaving.advanceMonth(townCensus, thin, 1.0, noFees, eat, .25, .05, 1);
        check("twenty households leaving take twenty households' savings with them",
                leaving.getTakenAway(), 20 * savingsEach);
        check("...and their actual card debt is the census's loss, separately from arrears",
                censusWriteOff(leaving), 20 * comfortableDebtEach);
        check("...and the ones who stayed opened the month with what they had",
                openingSavings(broke), savingsEach);

        // Then a wage that does not cover the rent, until they owe.
        int months = 0;
        while (broke.debt() < 3.0 && months++ < 200) {
            thin[U] = 80 * 1.2;
            eat[U] = 80 * 2 * .25;
            leaving.advanceMonth(townCensus, thin, 1.0, noFees, eat, .25, .05, 1);
        }
        assertTrue("the fixture reached a debt - or the next line proves nothing", broke.debt() >= 3.0);
        leaving.censusOnly(townCensus);
        double debtEach = broke.debt();
        town[couple][U] = 60;
        thin[U] = 60 * 1.2;
        eat[U] = 60 * 2 * .25;
        leaving.advanceMonth(townCensus, thin, 1.0, noFees, eat, .25, .05, 1);
        check("twenty households leaving in debt write it off against the bank",
                censusWriteOff(leaving), 20 * debtEach);
        // ...plus the month: what they drew, and since 0.7.7 the bank's fee on
        // it, which is added to what they owe.
        check("...and the ones who stayed still owe what they owed, plus the month",
                openingDebt(broke), debtEach);

        /*
         * ARRIVALS NOBODY RELEASED BRING THE BUFFER, NOT THE NEIGHBOURS' MONEY.
         * The couples' cell grows by fifty with nothing lost anywhere: the
         * newcomers arrive with the opening buffer and no debt, so the
         * per-household debt is diluted and the savings are the old total plus
         * what they brought.
         */
        leaving.censusOnly(townCensus);
        double owedTotal = broke.totalDebt();
        double savedTotal = broke.totalSavings();
        double buffer = 1.2 * HouseholdBalance.OPENING_BUFFER_MONTHS;
        town[couple][U] = 110;
        thin[U] = 110 * 1.2;
        eat[U] = 0;
        leaving.advanceMonth(townCensus, thin, 1.0, noFees, eat, .25, .05, 1);
        check("fifty arrivals bring no debt: undoing the settled lending, fees, repayment and charge-off leaves the old total",
                openingDebt(broke) * broke.households(), owedTotal);
        check("...and the per-household debt is diluted by them",
                openingDebt(broke), owedTotal / 110);
        check("...and they brought the buffer: the old savings plus fifty buffers",
                openingSavings(broke) * broke.households(),
                savedTotal + 50 * buffer);

        /*
         * AND THE BANKRUPTCY IS PER CELL. In one tier, a large family that
         * cannot cover its rent discharges while the single adult next door,
         * who can, keeps its line of credit - where a tier-wide lockout used
         * to punish the solvent for their neighbours.
         */
        HouseholdBalance street = new HouseholdBalance();
        double[][] block = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> blockCensus =
                (s, t) -> block[s.ordinal()][t.ordinal()];
        block[single][U] = 100;      // 100 earners
        block[large][U]  = 100;      // 200 earners, six mouths
        double[] wage = new double[R];
        wage[U] = 300 * 1.0;         // $1.00 an earner: the single has $1, the family $2
        double[] shop = new double[R];
        Household solo = street.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household big  = street.cell(FamilyStructure.LARGE_FAMILY, PayTier.UNSKILLED);
        boolean familyDischarged = false;
        boolean lockedWhenItDid = false;
        for (int m = 0; m < 120; m++) {
            // Rent .70: the single keeps .30 and needs .25 to eat; the family
            // keeps 1.30 and needs 1.50 for six. One of them is fine.
            shop[U] = solo.totalPlanned() + big.totalPlanned();
            street.advanceMonth(blockCensus, wage, .70, noFees, shop, .25, .05, 1);
            if (big.bankrupt() > 0) {
                familyDischarged = true;
                lockedWhenItDid = big.isLockedOut();
            }
        }
        assertTrue("the large family, short every month, discharges", familyDischarged);
        assertTrue("...and is locked out when it does", lockedWhenItDid);
        assertTrue("the single adult next door has less card debt", solo.debt() < big.debt());
        assertTrue("...and less of its share is shut out", solo.shutOut() < big.shutOut());
        assertTrue("the row reads the lockout because ONE cell has it",
                street.isLockedOut(U) == big.isLockedOut());

        /*
         * THE SAVE CARRIES THE CELLS, BY NAME, and a row-only save from the
         * build before them seeds every cell of the row.
         */
        /*
         * AND THE SHARES FOLLOW THE PEOPLE TOO - the same pool, the same
         * weights, since the register went in the same evening. Fifty large
         * families hold ten shares of Retail each and become fifty couples
         * with a teen: the shares move with them.
         */
        int retail = Equity.indexOf(Sectors.RETAIL);
        street.censusOnly(blockCensus);
        big.shares[retail] = 10;
        big.abroad = 3;   // ...and US$3k of the world's paper each, since the next day
        double sharesBefore = street.sharesHeld(retail);
        double abroadBefore = street.totalAbroadUsd();
        block[large][U] = 0;
        block[FamilyStructure.COUPLE_TEEN.ordinal()][U] = 100;
        shop[U] = 0;
        street.advanceMonth(blockCensus, wage, .70, noFees, shop, .25, .05, 1);
        check("the shares move with the people, like the savings",
                street.cell(FamilyStructure.COUPLE_TEEN, PayTier.UNSKILLED).shares(retail), 10);
        check("...and none left the city", street.sharesHeld(retail), sharesBefore);
        check("...nor were taken away", street.getSharesTakenAway(retail), 0);
        check("the dollars abroad move with them too",
                street.cell(FamilyStructure.COUPLE_TEEN, PayTier.UNSKILLED).abroad(), 3);
        check("...all of them", street.totalAbroadUsd(), abroadBefore);
        check("...and none left with anybody", street.getAbroadTakenAway(), 0);

        HouseholdBalance copy = new HouseholdBalance();
        assertTrue("the cells restore by name",
                copy.restoreCells(street.cellKeys(), street.toCellSaveArray(), Equity.COMPANIES));
        boolean everyCell = true;
        for (int i = 0; i < street.cellCount(); i++) {
            Household a = street.cells().get(i), b = copy.cells().get(i);
            if (Math.abs(a.savings() - b.savings()) > 1e-12 || Math.abs(a.debt() - b.debt()) > 1e-12
                    || a.lockout() != b.lockout() || Math.abs(a.households() - b.households()) > 1e-12
                    || Math.abs(a.planned() - b.planned()) > 1e-12
                    || Math.abs(a.shares(retail) - b.shares(retail)) > 1e-12
                    || Math.abs(a.abroad() - b.abroad()) > 1e-12) everyCell = false;
        }
        assertTrue("...every cell, to the cent, shares and dollars included", everyCell);
        // The evening's save, the eight and the shares but no dollars, restores too.
        double[] evening = new double[street.cellCount() * HouseholdBalance.CELL_SLOTS_BEFORE_ABROAD + 3];
        double[] whole = street.toCellSaveArray();
        for (int i = 0, j = 0; i < street.cellCount(); i++) {
            for (int k = 0; k < HouseholdBalance.CELL_SLOTS_BEFORE_ABROAD; k++) evening[j++] = whole[i * HouseholdBalance.CELL_SLOTS + k];
        }
        System.arraycopy(whole, whole.length - 3, evening, evening.length - 3, 3);
        HouseholdBalance lastNight = new HouseholdBalance();
        assertTrue("a save from before the dollars abroad restores", lastNight.restoreCells(street.cellKeys(), evening, Equity.COMPANIES));
        check("...with the shares", lastNight.sharesHeld(retail), street.sharesHeld(retail));
        check("...and no dollars", lastNight.totalAbroadUsd(), 0);
        // The morning's save, eight a cell and no shares, still restores.
        double[] morning = new double[street.cellCount() * HouseholdBalance.CELL_SLOTS_BEFORE_SHARES + 3];
        double[] full = street.toCellSaveArray();
        for (int i = 0, j = 0; i < street.cellCount(); i++) {
            for (int k = 0; k < HouseholdBalance.CELL_SLOTS_BEFORE_SHARES; k++) morning[j++] = full[i * HouseholdBalance.CELL_SLOTS + k];
        }
        System.arraycopy(full, full.length - 3, morning, morning.length - 3, 3);
        HouseholdBalance older = new HouseholdBalance();
        assertTrue("a save from before the shares restores", older.restoreCells(street.cellKeys(), morning, Equity.COMPANIES));
        check("...with the savings", older.totalSavings(), street.totalSavings());
        check("...and no shares", older.sharesHeld(retail), 0);
        check("...and the city's stock with them", copy.totalSavings(), street.totalSavings());
        assertTrue("a save with a key this build does not know is refused whole",
                !copy.restoreCells(new String[] {"NOBODY"}, new double[] {1, 2}, Equity.COMPANIES));

        HouseholdBalance seeded = new HouseholdBalance();
        seeded.restore(street.toSaveArray(), blockCensus);
        check("a row-only save seeds the row's cells with the row's position",
                seeded.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).savings(),
                street.getSavings(U));
        check("...and the row totals survive the seeding", seeded.totalSavings(), street.totalSavings());

        /* ============ POSITIVE FRACTIONAL HOUSEHOLDS OWN THEIR POSITIONS ============

           RES3: weighted fractional households are actual owners and recipients.
           Their stocks survive both a direct fold and a shrinking census, with
           the original aggregate conservation checks kept below. EMPTY_CELL
           still bounds optional cell-weighted credits, whose old dust guard
           remains separately caused at the end. Exact zero has no owner.
           ======================================================================== */
        System.out.println("\n--- positive fractional owners retain their positions, and every stock stays ---");

        HouseholdBalance folding = new HouseholdBalance();
        Household ghost  = folding.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household poorer = folding.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        Household richer = folding.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        ghost.households = .3;
        ghost.savings = 10; ghost.debt = 2; ghost.shares[retail] = 10; ghost.abroad = 3;
        ghost.paper = 5; ghost.cars = 1; ghost.studentDebt = 4;
        poorer.households = 100;
        poorer.savings = 4; poorer.debt = 1; poorer.shares[retail] = 2; poorer.paper = 1;
        richer.households = 50;
        richer.savings = 6; richer.paper = 2;
        String[] stockNames = {"savings", "debt", "shares", "dollars abroad", "paper", "cars", "student loans"};
        java.util.List<java.util.function.ToDoubleFunction<Household>> stockOf = java.util.List.of(
                c -> c.savings, c -> c.debt, c -> c.shares[retail], c -> c.abroad,
                c -> c.paper, c -> c.cars, c -> c.studentDebt);
        double[] heldBefore = new double[stockNames.length];
        for (int k = 0; k < stockNames.length; k++) heldBefore[k] = across(folding, stockOf.get(k));
        assertTrue("fixture: a cell of .3 households holds a position",
                ghost.isEmpty() && folding.holdsAnything(ghost));
        int foldedCells = folding.foldEmptyCells();
        assertTrue("the positive fractional household retains its position", folding.holdsAnything(ghost));
        check("...and its count stands: the census's, not ours to round", ghost.households(), .3);
        check("no positive owner is folded", foldedCells, 0);
        for (int k = 0; k < stockNames.length; k++) {
            check("...and the households hold all their " + stockNames[k],
                    across(folding, stockOf.get(k)), heldBefore[k]);
        }
        check("the fractional single keeps its own savings", ghost.savings, 10);
        check("the couples receive none of another positive owner's savings", poorer.savings, 4);
        check("...and the skilled couples, a row away, none of it", richer.savings, 6);
        check("the fractional single keeps its own foreign holdings", ghost.abroad, 3);
        check("a neighbour receives none of those foreign holdings", poorer.abroad, 0);
        check("...and none of it across the row's edge", richer.abroad, 0);
        /*
         * A senior professional at .2 still owns its savings, alone in its row.
         */
        Household lone = folding.cell(FamilyStructure.SINGLE_ADULT, PayTier.SENIOR_PROFESSIONAL);
        lone.households = .2;
        lone.savings = 5;
        double savedBefore = across(folding, c -> c.savings);
        double poorerHad = poorer.savings;
        folding.foldEmptyCells();
        assertTrue("a positive owner alone in its row retains its position", folding.holdsAnything(lone));
        check("...and the skilled couples receive none of it", richer.savings, 6);
        check("...the unskilled couples receive none either", poorer.savings, poorerHad);
        check("...and the households hold all their savings", across(folding, c -> c.savings), savedBefore);

        /*
         * ...AND THROUGH A MONTH, where it happens: a census that drops a cell
         * holding shares and dollars from a hundred households to .3. The 99.7
         * who went took their positions with them - nobody grew, so nobody
         * claimed them - and the .3 keeps what it still held.
         */
        HouseholdBalance monthly = new HouseholdBalance();
        double[][] folk = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> folkCensus =
                (s, t) -> folk[s.ordinal()][t.ordinal()];
        folk[single][U] = 100;
        folk[couple][U] = 100;
        double[] wages = new double[R];
        wages[U] = 300 * 3.0;
        double[] noShopping = new double[R];
        for (int m = 0; m < 3; m++) monthly.advanceMonth(folkCensus, wages, .50, noFees, noShopping, .20, .05, 1);
        Household thinning = monthly.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household couples  = monthly.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        monthly.censusOnly(folkCensus);
        thinning.shares[retail] = 10;
        thinning.abroad = 3;
        double sharesIn = monthly.sharesHeld(retail);
        double abroadIn = monthly.totalAbroadUsd();
        folk[single][U] = .3;
        wages[U] = 200.3 * 3.0;
        monthly.advanceMonth(folkCensus, wages, .50, noFees, noShopping, .20, .05, 1);
        assertTrue("a cell the census leaves at .3 retains its own position after settlement",
                monthly.holdsAnything(thinning) && thinning.disposable() > 0);
        check("...and no positive owner was folded", monthly.getCellsFolded(), 0);
        check("the shares: the households' now, plus what left with the 99.7",
                monthly.sharesHeld(retail) + monthly.getSharesTakenAway(retail), sharesIn);
        check("...and the .3 still holds its own shares", thinning.shares(retail) * .3, .3 * 10);
        check("...and the couples receive none of them", couples.shares(retail) * 100, 0);
        check("the dollars abroad the same way",
                monthly.totalAbroadUsd() + monthly.getAbroadTakenAway(), abroadIn);

        /*
         * ...AND NOTHING PAYS ONE, which is the half that went wrong. The
         * theft's proceeds are split by a weight per cell and divided by the
         * count: handed to a cell of 1e-15, a whole share became savings of a
         * quadrillion times that a household. Weighted to the ghost and the
         * couples alike, all of it now goes to the couples.
         */
        thinning.households = 1e-15;
        double thinningHad = thinning.totalSavings();
        double[] offenders = new double[monthly.cellCount()];
        offenders[monthly.cells().indexOf(thinning)] = 1;
        offenders[monthly.cells().indexOf(couples)] = 1;
        double couplesHad = couples.totalSavings();
        check("the proceeds are all credited", monthly.creditByWeight(10, offenders), 10);
        check("...all of them to the households who are there",
                couples.totalSavings() - couplesHad, 10);
        check("...and no optional proceeds are credited to the 1e-15 cell", thinning.totalSavings(), thinningHad);

        Household zero = folding.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED);
        zero.households = 0;zero.savings = 10;zero.debt = 2;zero.studentDebt = 4;
        double zeroBefore = across(folding, c -> c.savings);
        folding.foldEmptyCells();
        assertTrue("an exact-zero cell holds no position", !folding.holdsAnything(zero));
        check("clearing exact zero changes no aggregate cash", across(folding, c -> c.savings), zeroBefore);

        /* ============ AND WHEN THEY CANNOT AFFORD A HOME, THEY SHARE ============

           Jerus, 2026-09-07: "perhaps poor families start living together."
           FamilyModel already knew how - it only ever did it when the city ran
           out of HOMES. This is the other reason, and the commoner one.
           ==================================================================== */
        System.out.println("\n--- a tier priced out of living alone shares instead ---");

        FamilyModel homes2 = new FamilyModel();
        double[] noPressure = new double[PayTier.values().length];
        homes2.shareByAffordability(noPressure);
        check("nobody shares when everybody can afford a home",
                homes2.getPricedOutShares(), 0);

        double[] priced = new double[PayTier.values().length];
        priced[PayTier.UNSKILLED.ordinal()] = 1;   // cannot cover any of it
        homes2.shareByAffordability(priced);
        check("...and a model with no households still forms none",
                homes2.getPricedOutShares(), 0);

        assertTrue("somebody always holds out, however dear the rent",
                FamilyModel.MAX_SHARING < 1);

        /*
         * THE PRESSURE ITSELF, which is the number the whole mechanic turns on.
         * Asserted as a shape rather than a figure: zero when one wage covers a
         * home and a basket comfortably, one when it covers none of it, and in
         * between when it is in between.
         */
        int hhRows = HouseholdAccounts.RETIRED + 1;
        HouseholdAccounts priceTest = new HouseholdAccounts();
        double[] wagesRich = new double[PayTier.values().length];
        double[] taxNone   = new double[PayTier.values().length];
        double[] peopleRow = new double[hhRows];
        double[] homesRow  = new double[hhRows];
        peopleRow[PayTier.UNSKILLED.ordinal()] = 100;
        homesRow[PayTier.UNSKILLED.ordinal()]  = 100;

        // rent 100 over 100 homes, shopping 100 over 100 people: $2 to live alone.
        priceTest.refresh(1000, 0, 100, 100, 0, 0, 0, 0, 0, 100, 100, 100);
        priceTest.updateByTier(wagesRich, taxNone, peopleRow, homesRow);
        double[] flat = priceTest.livingAlonePressure(null);
        check("no household model, no pressure", flat[PayTier.UNSKILLED.ordinal()], 0);

        /*
         * AND THE WHOLE THING, ON A TOWN'S BOOKS. The unit checks above say the
         * valve opens; this says it is worth opening - a flatshare has to leave
         * its members BETTER OFF than living alone, or the mechanic is a
         * costume. CAUSED (FS16): the town this was struck on was built with
         * the income tax at its ceiling and played 120 months for an unskilled
         * adult to be unable to afford a home, and the note it carried records
         * the city that stopped being poor on 2026-09-09 (a full-time wage on
         * real Job Bank medians left a single adult $366 clear) and the
         * flatshares asserted "however they got there". The family model is
         * built for one tier of adults and its books struck by hand
         * (flatshareBooks()): a rent a door and a basket a head set, and a
         * wage that takes an earner home FLATSHARE_TAKE_HOME after the tax - a
         * basket paid, a home not. The priced-out state is the fixture's, and
         * the rule's threshold is tried from both sides.
         */
        int un = PayTier.UNSKILLED.ordinal();
        assertTrue("fixture: the take-home pays a basket but not a home and a basket",
                FLATSHARE_BASKET < FLATSHARE_TAKE_HOME
                        && FLATSHARE_TAKE_HOME < FLATSHARE_RENT + FLATSHARE_BASKET);
        FamilyModel mix = flatshareTown();
        assertTrue("fixture: the town holds single adults in the unskilled tier",
                mix.get(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED) > 0);
        HouseholdAccounts books = flatshareBooks(mix, FLATSHARE_TAKE_HOME);
        check("fixture: living alone costs a home and a basket", books.costOfLivingAlone(),
                FLATSHARE_RENT + FLATSHARE_BASKET);
        double[] pressure = books.livingAlonePressure(mix);
        check("fixture: the unskilled are priced out by the share of the cost the wage leaves short", pressure[un],
                (FLATSHARE_RENT + FLATSHARE_BASKET - FLATSHARE_TAKE_HOME) / (FLATSHARE_RENT + FLATSHARE_BASKET));
        mix.shareByAffordability(pressure);
        assertTrue("fixture: the valve opened, flatshares formed because a wage could not cover a home",
                mix.getPricedOutShares() > 0);

        HouseholdAccounts.Statement alone =
                books.statementFor(mix, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        HouseholdAccounts.Statement sharing =
                books.statementFor(mix, FamilyStructure.SHARED_ADULTS, PayTier.UNSKILLED);

        System.out.printf("   unskilled pressure %.0f%%, %,.0f flatshares priced out;"
                + " alone leaves %.3f a month, sharing %.3f%n",
                pressure[un] * 100, mix.getPricedOutShares(), alone.left(), sharing.left());

        assertTrue("...so some of them are sharing",
                mix.totalOf(FamilyStructure.SHARED_ADULTS) > 0);
        assertTrue("A FLATSHARE IS BETTER OFF THAN LIVING ALONE",
                sharing.left() > alone.left());
        assertTrue("...because five of them pay one rent, not five",
                sharing.rent() < alone.rent() * 5 - 1e-9);
        assertTrue("...and still five baskets",
                Math.abs(sharing.shopping() - alone.shopping() * 5) < 1e-6);

        /*
         * THE THRESHOLD FROM BOTH SIDES: a wage a dollar short of a home and a
         * basket opens the valve a little, and one that covers it opens none.
         */
        double costAlone = books.costOfLivingAlone();
        FamilyModel justShort = flatshareTown();
        justShort.shareByAffordability(flatshareBooks(justShort, costAlone - 1).livingAlonePressure(justShort));
        assertTrue("a wage a dollar short of a home and a basket still prices some out",
                justShort.getPricedOutShares() > 0);
        FamilyModel covered = flatshareTown();
        covered.shareByAffordability(flatshareBooks(covered, costAlone).livingAlonePressure(covered));
        check("...and a wage that covers it prices none out", covered.getPricedOutShares(), 0);
        check("...so nobody in that town is sharing", covered.totalOf(FamilyStructure.SHARED_ADULTS), 0);

        /* ============ A HOME IS A SIZE, AND A HOUSEHOLD HAS TO FIT ============

           Jerus, 2026-09-07: "studio apartments... only single adults can
           occupy them, or well two people, so any other structure is not
           allowed." Homes were a pooled count before this, so a family of six
           could live in a studio as long as the city had eighty spare doors
           somewhere - which is most of why Studio Apartments were a building
           with no niche and lost to a House on price at every land price
           (backlog I1).
           ==================================================================== */
        System.out.println("\n--- a home is a size, and a household has to fit ---");

        BuildingsTemplate studio = new BuildingsTemplate("s", BuildingType.RESIDENTIAL);
        studio.setCapacity(160);
        studio.setDwellings(80);
        BuildingsTemplate houseT = new BuildingsTemplate("h", BuildingType.RESIDENTIAL);
        houseT.setCapacity(4);
        houseT.setDwellings(1);
        BuildingsTemplate lowRise = new BuildingsTemplate("l", BuildingType.RESIDENTIAL);
        lowRise.setCapacity(250);
        lowRise.setDwellings(100);

        check("a studio flat takes two", studio.homeSize(), 2);
        check("a house takes four", houseT.homeSize(), 4);
        check("a low-rise flat takes three", lowRise.homeSize(), 3);
        assertTrue("...and only the studio refuses children", studio.adultsOnly()
                && !houseT.adultsOnly() && !lowRise.adultsOnly());

        /*
         * A CITY OF NOTHING BUT STUDIOS CANNOT HOUSE A FAMILY, which is the one
         * hard no in the model. Everything else crowds.
         */
        FamilyModel onlyStudios = new FamilyModel();
        long[] studiosOnly = new long[]{0, 0, 500};      // 500 two-person flats
        double nowhere = onlyStudios.house(studiosOnly);
        check("an empty city needs no homes", nowhere, 0);

        /*
         * THE FLAT SETS THE PRICE, and the household in it does not come into
         * it. Jerus: "the building earns its rent regardless - if a couple is
         * living in a mansion it is paying a mansion's price." The first
         * version weighted the two together, which is a market story rather
         * than a lease and put a household's own size back into its rent.
         */
        check("a two-person flat bills two", FamilyModel.rentWeightOf(2), 2);
        check("a six-person house bills six", FamilyModel.rentWeightOf(6), 6);
        assertTrue("...so a bigger home is a dearer one",
                FamilyModel.rentWeightOf(6) > FamilyModel.rentWeightOf(2));

        FamilyModel priceTestModel = new FamilyModel();
        check("and a flat nobody in the city could live in bills nothing",
                priceTestModel.marginalRentWeight(2), 0);

        System.out.println("\n--- and the two pension dials are the player's ---");
        TaxPolicy pol = new TaxPolicy();
        check("the contribution starts at the real CPP rate",
                pol.getContributionRate(), SocialSecurity.DEFAULT_CONTRIBUTION_RATE);
        pol.setContributionRate(.09);
        check("...and moves", pol.getContributionRate(), .09);
        pol.setContributionRate(9);
        check("...but not past the ceiling", pol.getContributionRate(),
                TaxPolicy.MAX_CONTRIBUTION);
        pol.setPensionReplacement(.60);
        check("a richer pension is a bigger cheque", pol.pensionPerSenior(),
                .60 * PayTier.UNSKILLED.getMonthlyWage());
        double[] state = pol.getPolicyState();
        TaxPolicy back2 = new TaxPolicy();
        assertTrue("the dials survive a save", back2.restorePolicyState(state));
        check("...the contribution", back2.getContributionRate(), TaxPolicy.MAX_CONTRIBUTION);
        check("...and the pension", back2.getPensionReplacement(), .60);
        check("and never negative when contributions overshoot",
                SocialSecurity.shortfall(100_000, 1), 0);

        /* ---- and in the books ---- */
        HouseholdAccounts pens = new HouseholdAccounts();
        pens.update(1000, 150, 300, 400, 60, 200, 500, 250, 240);

        check("contributions come off take-home", pens.getDisposableIncome(),
                1000 - 150 - 60 + 200);
        check("...and the pension goes on", pens.getPensions(), 200);

        double[] pw = new double[PayTier.values().length];
        double[] pt = new double[PayTier.values().length];
        pw[PayTier.UNSKILLED.ordinal()] = 1000;
        pt[PayTier.UNSKILLED.ordinal()] = 150;
        double[] pp = new double[rows];
        double[] ph = new double[rows];
        pp[PayTier.UNSKILLED.ordinal()] = 400;
        pp[HouseholdAccounts.RETIRED]   = 100;
        ph[PayTier.UNSKILLED.ordinal()] = 200;
        ph[HouseholdAccounts.RETIRED]   = 80;
        pens.updateByTier(pw, pt, pp, ph);

        /*
         * Contributions follow WAGES and the pension goes entirely to the
         * retired row. Allocating contributions by headcount instead would
         * charge pensioners for their own pension, which is the one thing this
         * split must never do.
         */
        check("the workers pay all the contributions",
                pens.getRowContributions(PayTier.UNSKILLED.ordinal()), 60);
        check("...and the pensioners pay none",
                pens.getRowContributions(HouseholdAccounts.RETIRED), 0);
        check("the pension goes entirely to the retired",
                pens.getRowPensions(HouseholdAccounts.RETIRED), 200);
        check("...and nowhere else",
                pens.getRowPensions(PayTier.UNSKILLED.ordinal()), 0);
        assertTrue("the retired row now has an income at all",
                pens.getRowDisposable(HouseholdAccounts.RETIRED) > 0);

        whatItSpendsAnswersTheRealRate();
        theCommuteByRow();
        theFeesByPart();
        monthsOfCover();
        voucherBooks();
        everyLedger();

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3)

       Jerus's design, the-central-bank.md section 9: for the rate to bite at
       home, a household's saving must answer the real return. What is
       proved, every figure against the dials rather than a number:

         - at no real return the plan is the plan as it was, term by term;
         - at ten points of real return the part above subsistence is exactly
           1 - SAVING_RESPONSE x .10 of it and subsistence does not move; at
           ten points negative, exactly 1 + SAVING_RESPONSE x .10;
         - at eighty points either way the floor and the ceiling bind;
         - a household that can afford a basket and no more plans the same
           at any rate;
         - the counter and the table move with the surplus they spend out
           of, by the same factor;
         - the factor handed to the balance reaches every cell's plan, on the
           month's path and on the load path's re-strike;
         - and the monetary page's figure, read between presses, is the one
           the next month's plan is struck at.
       ===================================================================== */
    /** The real return the rate fixture hands savers: three points above nought, so the factor is one less SAVING_RESPONSE of it, well inside the floor and the ceiling. */
    static final double HAND_REAL_RETURN = .03;

    /** Months the rate fixture's city is stepped with savers handed their return before the month it is read at: the audit's months. */
    static final int RATE_MONTHS = 3;

    /** The bank is handed what it pays savers: the inflation they expect and HAND_REAL_RETURN over it. */
    static void handSavingAReturn(Game city) {
        city.getBank().setDepositRate(city.getExpectations().getExpectedInflation() + HAND_REAL_RETURN);
    }

    static void whatItSpendsAnswersTheRealRate() {
        System.out.println("\n--- what a household spends above subsistence answers the real deposit rate ---");

        int R = HouseholdBalance.ROWS;
        int U = PayTier.UNSKILLED.ordinal();
        double[][] mix = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> census =
                (s, t) -> mix[s.ordinal()][t.ordinal()];
        mix[FamilyStructure.COUPLE.ordinal()][U] = 100;
        double[] income = new double[R], fees = new double[R], spent = new double[R];
        income[U] = 100 * 4.0;   // well past the rent and the basket: a surplus to spend
        double rentEach = .60, basket = .25;

        /*
         * A household with both terms: income past subsistence, and a net
         * worth - the opening buffer, and six months of banking the half of
         * its plan the shops did not sell it.
         */
        HouseholdBalance saver = new HouseholdBalance();
        for (int m = 0; m < 6; m++) {
            saver.advanceMonth(census, income, rentEach, fees, spent, basket, .05, 1);
            spent[U] = saver.getHouseholds(U) * saver.getPlanned(U) * .5;
        }
        Household c = saver.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        double subsistence = c.subsistence();
        double earned = c.afterFixed + Math.max(0, c.investmentIncome);
        double worth = Math.max(0, c.savings + c.abroad + c.paper - c.debt);
        // The plan as it was before 0.7.3, written out from the dials.
        double wantThen = subsistence + HouseholdBalance.MARGINAL_PROPENSITY
                * Math.max(0, earned - subsistence) + HouseholdBalance.WEALTH_SPENT_A_MONTH * worth;
        double surplusThen = Math.max(0, earned - wantThen);
        double luxuryThen = HouseholdBalance.WEALTH_SPENT_A_MONTH * worth
                + HouseholdBalance.LUXURY_SHARE_OF_SURPLUS * surplusThen;
        double mealsThen = HouseholdBalance.MEAL_SHARE_OF_SURPLUS * surplusThen
                + HouseholdBalance.MEAL_SHARE_OF_WEALTH * HouseholdBalance.WEALTH_SPENT_A_MONTH * worth;
        assertTrue("fixture: income past the basket, a net worth, and a surplus left over",
                earned > subsistence && worth > 0 && surplusThen > 0);

        double atZero = HouseholdBalance.spendFactor(0);
        check("at no real return the factor is one", atZero, 1);
        c.plan(1, 1, atZero);
        check("...and the plan is what it was: the grocer's", c.want(), wantThen);
        check("...the counter's", c.luxuryWant(), luxuryThen);
        check("...and the table's", c.mealWant, mealsThen);

        for (double real : new double[] { .10, -.10 }) {
            double f = HouseholdBalance.spendFactor(real);
            check(String.format("at %+.0f points real the factor is 1 %s SAVING_RESPONSE x .10",
                    real * 100, real > 0 ? "-" : "+"), f, 1 - HouseholdBalance.SAVING_RESPONSE * real);
            c.plan(1, 1, f);
            check("...the part above subsistence is exactly that share of it",
                    c.want() - c.subsistence(), f * (wantThen - subsistence));
            check("...and subsistence does not move", c.subsistence(), subsistence);
            check("...the counter moves with the surplus, by the same share", c.luxuryWant(), f * luxuryThen);
            check("...and so does the table", c.mealWant, f * mealsThen);
        }

        assertTrue("fixture: eighty points either way is past the floor and the ceiling",
                1 - HouseholdBalance.SAVING_RESPONSE * .80 < HouseholdBalance.SPEND_FLOOR
                        && 1 + HouseholdBalance.SAVING_RESPONSE * .80 > HouseholdBalance.SPEND_CEILING);
        check("at +80 points the floor binds", HouseholdBalance.spendFactor(.80), HouseholdBalance.SPEND_FLOOR);
        c.plan(1, 1, HouseholdBalance.spendFactor(.80));
        check("...and the plan keeps SPEND_FLOOR of what is above subsistence",
                c.want() - c.subsistence(), HouseholdBalance.SPEND_FLOOR * (wantThen - subsistence));
        check("at -80 points the ceiling binds", HouseholdBalance.spendFactor(-.80), HouseholdBalance.SPEND_CEILING);
        c.plan(1, 1, HouseholdBalance.spendFactor(-.80));
        check("...and the plan asks SPEND_CEILING of it",
                c.want() - c.subsistence(), HouseholdBalance.SPEND_CEILING * (wantThen - subsistence));
        check("a rate that is not a number is no return at all", HouseholdBalance.spendFactor(Double.NaN), 1);

        /*
         * A HOUSEHOLD AT SUBSISTENCE: the first section's couple on $1.00, whose
         * income after the rent is short of a basket, run until its savings
         * are gone. Nothing above a basket, so nothing for any rate to move.
         */
        HouseholdBalance poorBal = new HouseholdBalance();
        double[] low = new double[R], spentLow = new double[R];
        low[U] = 100 * 1.0;
        for (int m = 0; m < 80; m++) {
            poorBal.advanceMonth(census, low, rentEach, fees, spentLow, basket, .05, 1);
            spentLow[U] = poorBal.getHouseholds(U) * poorBal.getPlanned(U);
        }
        Household p = poorBal.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        assertTrue("fixture: short of a basket after the rent, with nothing saved",
                p.afterFixed() < p.subsistence() && p.netWorth() <= 0);
        p.plan(1, 1, HouseholdBalance.SPEND_FLOOR);
        double wantAtFloor = p.want(), plannedAtFloor = p.planned();
        p.plan(1, 1, HouseholdBalance.SPEND_CEILING);
        check("a household at subsistence plans the same at any rate", p.want(), wantAtFloor);
        check("...a basket and no more", p.want(), p.subsistence());
        check("...and can fund the same", p.planned(), plannedAtFloor);

        /*
         * THROUGH THE BALANCE: two of them in lockstep, one handed a factor.
         * The month they part settles the same shop - both planned the same
         * the month before - so everything that differs is the plan.
         */
        HouseholdBalance plain = new HouseholdBalance(), handed = new HouseholdBalance();
        double[] spentPlain = new double[R], spentHanded = new double[R];
        for (int m = 0; m < 6; m++) {
            plain.advanceMonth(census, income, rentEach, fees, spentPlain, basket, .05, 1);
            handed.advanceMonth(census, income, rentEach, fees, spentHanded, basket, .05, 1);
            spentPlain[U] = plain.getHouseholds(U) * plain.getPlanned(U) * .5;
            spentHanded[U] = handed.getHouseholds(U) * handed.getPlanned(U) * .5;
        }
        check("fixture: two balances in lockstep", handed.getWant(U), plain.getWant(U));
        double f = HouseholdBalance.spendFactor(.10);
        handed.setSpendFactor(f);
        plain.advanceMonth(census, income, rentEach, fees, spentPlain, basket, .05, 1);
        handed.advanceMonth(census, income, rentEach, fees, spentHanded, basket, .05, 1);
        check("a balance nobody hands a factor plans at one", plain.getSpendFactor(), 1);
        check("the one handed a factor plans at it", handed.getSpendFactor(), f);
        check("...every cell asking that share of what is above subsistence",
                handed.getWant(U) - handed.getSubsistence(U), f * (plain.getWant(U) - plain.getSubsistence(U)));
        assertTrue("...so the shops are told of less to sell",
                handed.getSpendingCapacity() < plain.getSpendingCapacity());
        plain.planOnly(census, income, rentEach, fees, basket, .05);
        handed.planOnly(census, income, rentEach, fees, basket, .05);
        check("...and the load path's re-strike plans at the same factor",
                handed.getWant(U) - handed.getSubsistence(U), f * (plain.getWant(U) - plain.getSubsistence(U)));

        /*
         * AND IN A CITY: the monetary page's figure, read between presses, is
         * the factor the next month's plan is struck at. The playtest's
         * founding with the dial held at 40%, and CAUSED (FS16): the bank is
         * handed the rate it pays savers and the page's real rate is set
         * above nought by it, month by month, where a year at the dial was
         * played for saving to pay - and on the founding's own path the
         * bank paid savers 0.00% where on another it paid 2.9% (the comment
         * this replaces: a plant on a bank loan the bank could not carry).
         * The rule's threshold from both sides, on the city's page: a real
         * rate of nought is a factor of one, and a real rate above it is a
         * factor under one.
         */
        java.io.PrintStream loud = System.out;
        java.io.PrintStream hushed = new java.io.PrintStream(new java.io.OutputStream() {
            @Override public void write(int b) { }
        });
        Game city;
        double worstAudit = 0;
        try {
            java.nio.file.Path root = TempDirs.create("householdcheck-rate");
            System.setOut(hushed);
            city = MonetaryCheck.founding(root, "saving-pays", false, Sectors.CEMENT_CONCRETE);
            for (int m = 0; m < RATE_MONTHS; m++) {
                handSavingAReturn(city);
                MonetaryCheck.step(city, .40, 0);
                worstAudit = Math.max(worstAudit, city.getLastMoneyAudit().relative());
            }
        } catch (java.io.IOException ex) {
            System.setOut(loud);
            assertTrue("a temporary directory for the city: " + ex.getMessage(), false);
            return;
        } finally {
            System.setOut(loud);
        }
        assertTrue("fixture: savers expect no fall in prices, so a bank can be handed a real return of nought",
                city.getExpectations().getExpectedInflation() >= 0);
        city.getBank().setDepositRate(city.getExpectations().getExpectedInflation());
        check("a bank that pays savers what they expect prices to rise is a real rate of nought",
                city.realDepositRate(), 0);
        check("...and the page's factor is one", city.spendFactor(), 1);
        handSavingAReturn(city);
        double pageReal = city.realDepositRate(), pageFactor = city.spendFactor();
        System.out.printf("   savers handed %.2f%% against expected inflation %+.2f%%,"
                        + " so %+.2f%% real and a factor of %.4f%n",
                city.getBank().depositRate() * 100, city.getExpectations().getExpectedInflation() * 100,
                pageReal * 100, pageFactor);
        check("fixture: the bank was handed a real return of HAND_REAL_RETURN", pageReal, HAND_REAL_RETURN);
        // EX ANTE SINCE 0.7.42 (the anchor, spec-inflation.md 2.4): less the
        // inflation savers EXPECT (Expectations), where it was the year's.
        check("the page's real deposit rate is the deposit rate less expected inflation",
                pageReal, city.getBank().depositRate() - city.getExpectations().getExpectedInflation());
        check("...and its factor is the rule's on it", pageFactor, HouseholdBalance.spendFactor(pageReal));
        assertTrue("fixture: saving pays, so the factor is under one", pageFactor < 1 - 1e-6);
        System.setOut(hushed);
        try {
            MonetaryCheck.step(city, .40, 0);
        } finally {
            System.setOut(loud);
        }
        worstAudit = Math.max(worstAudit, city.getLastMoneyAudit().relative());
        check("...and it is the factor the next month's plan was struck at",
                city.getHouseholdBalance().getSpendFactor(), pageFactor);
        assertTrue("every month of it passed the money audit", worstAudit < 1e-6);
    }

    /** Cars the commute fixture hands every home: one, the ceiling of ownership a month's buyers meet (Motoring.getOwnershipCeiling() starts at 1). */
    static final double HAND_CARS_PER_HOME = 1;

    /** Months the commute town is played before its homes are handed cars: enough for the households to exist and the buses to be riding (fares read from the second month). */
    static final int COMMUTE_MONTHS_BEFORE_CARS = 2;

    /** ...and the months after, before it is read: the first strikes the drivers' fuel and the second reaches the books, which carry the month before's. */
    static final int COMMUTE_MONTHS_AFTER_CARS = 2;

    /**
     * THE COMMUTE, BY ROW (0.7.49). The fare followed people, so the retired,
     * the out of work and the students paid for buses they never rode - and
     * a car cost nothing to run. A bus town whose households have motorised:
     * the fares fall on the rows that ride and the fuel on the rows that
     * drive, each adding up to its bill, and both reach the waterfall with
     * the clinic's fee (Game.getRowFeesSettled()).
     *
     * CAUSED (FS16). The town was played sixty months for the cars to come
     * and the fuel bill read $0.02k at the end of them: a premise that rode
     * on how fast a played town motorises. The cars are handed to the homes
     * now (Household.cars, one in every home), and the fares and the fuel
     * are read two months after - the books carry the month before's fuel.
     */
    static void theCommuteByRow() {
        System.out.println("\n--- the fares fall on the riders and the fuel on the drivers ---");
        Game town = new Game(GameFiles.scratch("householdcheck-commute"));
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            town.newGame();
            town.setCashForTest(Founding.WEALTHY_CASH);
            town.getLandManager().setOwnedSqFt(town.getLandManager().getOwnedSqFt() + 200_000_000L);
            BuildingManager b = town.getBuildingManager();
            town.buildStack(b.getTemplateByName("House"), 600, true);
            town.buildStack(b.getTemplateByName("Convenience Store"), 12, true);
            town.buildStack(b.getTemplateByName("Small Grocery Store"), 4, true);
            town.buildStack(b.getTemplateByName("Paved Road"), 30, true);
            town.buildStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            town.buildStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            town.buildStack(b.getTemplateByName("Construction Depot"), 3, true);
            town.buildStack(b.getTemplateByName("Bus Network"), 2, true);
            town.simulateMonths(COMMUTE_MONTHS_BEFORE_CARS);
            for (Household home : town.getHouseholdBalance().cells()) home.cars = HAND_CARS_PER_HOME;
            town.simulateMonths(COMMUTE_MONTHS_AFTER_CARS);
        } finally {
            System.setOut(out);
        }
        HouseholdAccounts books = town.getHouseholds();
        double fares = books.getFares(), fuel = books.getFuel();
        System.out.printf("   %d months after every home was handed a car: fares $%,.2fk and fuel $%,.2fk a month%n",
                COMMUTE_MONTHS_AFTER_CARS, fares, fuel);
        assertTrue("fixture: the town's buses carry people and its drivers burn fuel", fares > 0 && fuel > 0);
        double faresByRow = 0, fuelByRow = 0;
        boolean commutersOnly = true;
        for (int r = 0; r < books.getRowCount(); r++) {
            faresByRow += books.getRowFares(r);
            fuelByRow += books.getRowFuel(r);
            if (r >= HouseholdAccounts.RETIRED) commutersOnly &= books.getRowFares(r) == 0 && books.getRowFuel(r) == 0;
        }
        assertTrue("the fares fall on the rows that ride and the fuel on the rows that drive",
                commutersOnly && Math.abs(faresByRow - fares) <= 1e-9 * fares && Math.abs(fuelByRow - fuel) <= 1e-9 * fuel);
        boolean waterfall = true;
        double fuelSettled = 0;
        for (int r = 0; r < books.getRowCount(); r++) {
            waterfall &= town.getRowFeesSettled(r) == books.getRowHealthcare(r) + books.getRowTuition(r)
                    + books.getRowFares(r) + books.getRowFuel(r);
            if (town.getRowFeesSettled(r) > 0) fuelSettled += books.getRowFuel(r);
        }
        assertTrue("the commute is paid out of the waterfall like the clinic's fee", waterfall && fuelSettled > 0);
    }

    /* ===== THE FEES BY PART (UX20, docs/queue/UX20.md 7) =====
       statementFor() charges seven parts inside its fees and the opened statement printed five, so its lines did not
       foot (UX19A's CHECK: $142.4k of lines over a printed $139k left, the big city's unskilled single adult). The
       fixture is a town that pays every part - care and school fees, the fares, the drivers' fuel, the interest, the
       bank's fee, the homes' lamp oil and coal (R0c) and the parking bays (RES4) - so the two parts the page left out
       are there to be missed. */

    /** The fee fixture's bills for the unskilled row, in the game's thousands: each part's whole, split by the accounts' own rules. */
    static final double FEE_CARE = 30, FEE_TUITION = 12, FEE_FARES = 25, FEE_FUEL = 40, FEE_INTEREST = 18, FEE_BANK = 6,
            FEE_HOME_FUEL = 21, FEE_PARKING = 15;

    /** The flatshare town's books with every fee part charged to its unskilled row. */
    static HouseholdAccounts feeBooks(FamilyModel town) {
        int un = PayTier.UNSKILLED.ordinal();
        int rows = HouseholdAccounts.RETIRED + 1;
        double earners = 0, households = 0, people = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (s.isRetired()) continue;
            double n = town.get(s, PayTier.UNSKILLED);
            earners += n * s.earners();
            households += n;
            people += n * s.size();
        }
        double gross = earners * FLATSHARE_TAKE_HOME / (1 - FLATSHARE_TAX);
        double[] wages = new double[PayTier.values().length], tax = new double[PayTier.values().length];
        wages[un] = gross;
        tax[un] = gross * FLATSHARE_TAX;
        double[] peopleRow = new double[rows], homesRow = new double[rows], interestRow = new double[rows], doorsRow = new double[rows];
        peopleRow[un] = people;
        homesRow[un] = households;
        interestRow[un] = FEE_INTEREST;
        doorsRow[un] = households;
        double[] riders = new double[Household.ROWS], drivers = new double[Household.ROWS], bank = new double[Household.ROWS];
        riders[un] = people;
        drivers[un] = earners;
        bank[un] = FEE_BANK;
        HouseholdAccounts books = new HouseholdAccounts();
        books.setTransitFares(FEE_FARES);
        books.setCommute(FEE_FUEL, riders, drivers);
        books.setHomeFuel(FEE_HOME_FUEL, 0);
        books.setTypedParking(r -> r == un ? FEE_PARKING : 0);
        books.refresh(gross, tax[un], FLATSHARE_RENT * households, FLATSHARE_BASKET * people, 0, 0, FEE_CARE,
                FEE_TUITION, FEE_INTEREST, (long) people, (long) earners, (long) earners);
        books.updateByTier(wages, tax, peopleRow, homesRow, null, interestRow, doorsRow);
        books.setAccountFees(bank);
        return books;
    }

    static void theFeesByPart() {
        System.out.println("\n--- the fees by part: every part statementFor() charges, printed, and the statement foots (UX20) ---");
        FamilyModel town = flatshareTown();
        HouseholdAccounts books = feeBooks(town);
        int un = PayTier.UNSKILLED.ordinal();
        for (FamilyStructure shape : new FamilyStructure[] { FamilyStructure.SINGLE_ADULT, FamilyStructure.SHARED_ADULTS }) {
            if (town.get(shape, PayTier.UNSKILLED) <= 0) continue;
            HouseholdAccounts.Statement s = books.statementFor(town, shape, PayTier.UNSKILLED);
            HouseholdAccounts.FeeParts f = books.feePartsFor(shape, PayTier.UNSKILLED);
            String who = shape.getLabel().toLowerCase();
            assertTrue("fixture (" + who + "): every one of the seven parts is charged",
                    f.careAndSchool() > 0 && f.fares() > 0 && f.fuel() > 0 && f.interest() > 0 && f.bankFees() > 0
                            && f.homeFuel() > 0 && f.parking() > 0);
            close("the seven parts come to the fees statementFor() charges (" + who + ")", f.total(), s.fees(), 1e-5);
            close("...so the statement's printed lines foot to its left over", s.income() - s.tax() - s.rent() - s.shopping()
                    - f.careAndSchool() - f.fares() - f.fuel() - f.interest() - f.bankFees() - f.homeFuel() - f.parking(), s.left(), 1e-5);
            double fivePrinted = f.careAndSchool() + f.fares() + f.fuel() + f.interest() + f.bankFees();
            assertTrue("...where the five the page printed before UX20 left the homes' fuel and the bays out (" + who + ")",
                    s.fees() - fivePrinted > f.homeFuel() + f.parking() - 1e-5 && f.homeFuel() + f.parking() > 1e-5);
            close("each part is its rate: the homes' fuel one door's share of the row's", f.homeFuel(), books.rowHomeFuelPerDoor(un), 1e-9);
            close("...the bays one household's share of the row's", f.parking(), FEE_PARKING / books.getRowHouseholds(un), 1e-9);
            close("...the fares a head of the row's, times the household's heads", f.fares(), shape.size() * books.rowFaresPerHead(un), 1e-9);
            close("...the fuel the same", f.fuel(), shape.size() * books.rowFuelPerHead(un), 1e-9);
            close("...care and school the city's a head", f.careAndSchool(), shape.size() * books.careAndSchoolPerHead(), 1e-9);
            close("...the interest the row's a household", f.interest(), books.interestPerHousehold(PayTier.UNSKILLED), 1e-9);
            close("...and the bank's fee the row's a household", f.bankFees(), books.accountFeePerHousehold(PayTier.UNSKILLED), 1e-9);

            Sankey flow = HouseholdFlow.of(books, town, shape, PayTier.UNSKILLED);
            assertTrue("the household's flow foots at every node and refuses nothing (" + who + ")", flow.foot().isEmpty() && flow.refused().isEmpty());
            close("...its closing band is the statement's left over", HouseholdFlow.left(flow), s.left(), 1e-5);
            close("...its fees node splits into the seven parts", flow.out(HouseholdFlow.FEES), s.fees(), 1e-5);
            close("...the homes' fuel a band of its own", flow.in(HouseholdFlow.HOME_FUEL), f.homeFuel(), 1e-9);
            close("...and the bays", flow.in(HouseholdFlow.PARKING), f.parking(), 1e-9);
        }
        // Without the two bills the parts are the five, and the fees as they were (the old sum, to the cent).
        HouseholdAccounts plain = flatshareBooks(town, FLATSHARE_TAKE_HOME);
        HouseholdAccounts.FeeParts none = plain.feePartsFor(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        assertTrue("a town that pays no home fuel and leases no bay has neither part", none.homeFuel() == 0 && none.parking() == 0);
        close("...and its parts still come to its fees", none.total(),
                plain.statementFor(town, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).fees(), 1e-5);

        // A tier's flow, every household of it, from the accounts' rows: foots, and its fees are the row's seven parts.
        Sankey tier = HouseholdFlow.ofTier(books, un);
        assertTrue("the tier's flow foots and refuses nothing", tier.foot().isEmpty() && tier.refused().isEmpty());
        close("...its wages are the row's", tier.out(HouseholdFlow.WAGES), books.getRowWages(un), 1e-5);
        close("...and its fees the row's parts together", tier.in(HouseholdFlow.FEES), books.getRowFuel(un) + books.getRowFares(un)
                + books.getRowHealthcare(un) + books.getRowTuition(un) + books.getRowAccountFees(un) + books.getRowInterest(un)
                + books.getRowHomeFuel(un) + books.getRowParking(un), 1e-5);
        close("...the bays' part is the row's bill", books.getRowParking(un), FEE_PARKING, 1e-9);
        // PW8 2026-12-08: the homes' power is a charge on the row's statement: getRowLeftOver() subtracts getRowPower() too (0 in this bare fixture, which wires none).
        double five = books.getRowFuel(un) + books.getRowFares(un) + books.getRowHomeFuel(un) + books.getRowParking(un) + books.getRowPower(un);
        assertTrue("fixture: the row pays fuel, fares, home fuel and bays, the four getRowSpending() leaves out", books.getRowFuel(un) > 0
                && books.getRowFares(un) > 0 && books.getRowHomeFuel(un) > 0 && books.getRowParking(un) > 0);
        close("the row's left over is its saving less those five: the fuel, fares, home fuel, bays and power (getRowLeftOver(), the matrix's \"every household\" row)",
                books.getRowLeftOver(un), books.getRowSaving(un) - five, 1e-9);
        close("...and the tier's flow ends in it", HouseholdFlow.left(tier), books.getRowLeftOver(un), 1e-5);
        // REV-UX20 (P3): one household's share is the model's getter, the screen's division no longer.
        assertTrue("fixture: the row has households", books.getRowHouseholds(un) > 0);
        close("one household's left over is the row's over its households (getRowLeftOverPerHousehold(), the \"every household\" row's cell)",
                books.getRowLeftOverPerHousehold(un), books.getRowLeftOver(un) / books.getRowHouseholds(un), 1e-9);
        int empty = -1;
        for (int r = 0; r < books.getRowCount() && empty < 0; r++) if (books.getRowHouseholds(r) == 0) empty = r;
        assertTrue("fixture: a row with no household", empty >= 0);
        close("...and a row with no household has none, not NaN", books.getRowLeftOverPerHousehold(empty), 0, 0);

        // A household short in the month: the closing band comes in from "short", and is the statement's left below nothing.
        FamilyModel poor = flatshareTown();
        HouseholdAccounts tight = feeBooks(poor);
        tight.updateByTier(new double[PayTier.values().length], new double[PayTier.values().length],
                rowOf(un, poorPeople(poor)), rowOf(un, poorHomes(poor)), null, null, rowOf(un, poorHomes(poor)));
        HouseholdAccounts.Statement shortS = tight.statementFor(poor, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        assertTrue("fixture: a household with no wage ends the month short", shortS.left() < 0);
        Sankey shortFlow = HouseholdFlow.of(tight, poor, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        assertTrue("...its flow draws the shortfall as a closing band in, and no left over",
                shortFlow.node(HouseholdFlow.SHORT) != null && shortFlow.node(HouseholdFlow.LEFT) == null);
        close("...whose figure is the statement's left over", HouseholdFlow.left(shortFlow), shortS.left(), 1e-5);
    }

    static double[] rowOf(int row, double v) { double[] a = new double[HouseholdAccounts.RETIRED + 1]; a[row] = v; return a; }
    static double poorPeople(FamilyModel t) { double p = 0; for (FamilyStructure s : FamilyStructure.values()) if (!s.isRetired()) p += t.get(s, PayTier.UNSKILLED) * s.size(); return p; }
    static double poorHomes(FamilyModel t) { double h = 0; for (FamilyStructure s : FamilyStructure.values()) if (!s.isRetired()) h += t.get(s, PayTier.UNSKILLED); return h; }

    static void close(String label, double actual, double expected, double within) {
        boolean ok = Math.abs(actual - expected) <= within;
        if (!ok) fails++;
        System.out.printf("%-54s %13.6f  expected %13.6f  %s%n", label, actual, expected, ok ? "OK" : "FAIL");
    }

    /* ===== MONTHS OF COVER (UX20, docs/queue/UX20.md 7) =====
       What a matrix cell's households have put by over the month's shortfall: HouseholdBalance.monthsOfCover() against
       the division it replaces, from both sides of nothing left. */
    static void monthsOfCover() {
        System.out.println("\n--- months of cover: what a cell has put by, over what its month is short (UX20) ---");
        FamilyModel town = flatshareTown();
        HouseholdAccounts covered = flatshareBooks(town, FLATSHARE_TAKE_HOME);
        HouseholdBalance bal = new HouseholdBalance();
        Household c = bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        c.households = 100; c.savings = 3;
        double left = covered.statementFor(town, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).left();
        assertTrue("fixture: a basket paid and a home not, the single adult is short", left < 0);
        close("a short cell's cover is its savings a household over the shortfall",
                bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED), 3 / -left, 1e-9);
        Household young = bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, AdultStage.YOUNG);
        assertTrue("fixture: the single adult has a young adults' cell of its own", young != null && young != c);
        young.households = 50; young.savings = 1;
        close("a band's cell is its own stage's savings over the same shortfall (the young adults' row)",
                bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, AdultStage.YOUNG), 1 / -left, 1e-9);
        close("...the established's row its own",
                bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, AdultStage.ESTABLISHED), 3 / -left, 1e-9);
        close("...and the shape's cell the two stages together, a household's share",
                bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED), (100 * 3 + 50 * 1) / 150.0 / -left, 1e-9);
        young.households = 0;
        c.savings = 0;
        close("...nothing put by is no month", bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED), 0, 0);
        HouseholdAccounts rich = flatshareBooks(town, FLATSHARE_RENT + FLATSHARE_BASKET + 1);
        assertTrue("fixture: a wage a dollar over a home and a basket leaves something",
                rich.statementFor(town, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).left() > 0);
        assertTrue("...and a cell never short is infinite cover, \"never short\"",
                bal.monthsOfCover(town, rich, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED) == Double.POSITIVE_INFINITY);
        c.households = 0;
        assertTrue("...and a cell nobody lives in has no figure",
                Double.isNaN(bal.monthsOfCover(town, covered, FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED)));

        // REV-UX20 (P1): a retired cell's two views read one statement. Its left over prints the retired slot's
        // (PayTier.values()[0], one pension a head); a former tier's statement charges that working tier's fares, fuel,
        // interest and bank fee a household. The pension is set between the two, so the two statements disagree in sign.
        FamilyModel feeTown = flatshareTown();
        HouseholdAccounts fees = feeBooks(feeTown);
        FamilyStructure senior = FamilyStructure.SENIOR_ALONE;
        PayTier slot = PayTier.values()[0], former = PayTier.SKILLED;
        double atSlot = fees.statementFor(feeTown, senior, slot).left(), atFormer = fees.statementFor(feeTown, senior, former).left();
        assertTrue("fixture: the slot's row pays fees a former skilled tier's does not, so it leaves less", atFormer > atSlot && slot != former);
        fees.setPensionPerSenior(fees.getPensionPerSenior() - (atSlot + atFormer) / 2 / senior.size());
        double slotLeft = fees.statementFor(feeTown, senior, slot).left();
        assertTrue("fixture: the pension between them: the slot's month short, the former tier's not",
                slotLeft < 0 && fees.statementFor(feeTown, senior, former).left() >= 0);
        HouseholdBalance retiredBal = new HouseholdBalance();
        Household retired = retiredBal.cell(senior, former);
        retired.households = 10; retired.savings = 2;
        assertTrue("a retired cell reads the slot's statement (cellStatement(), the left over the page prints)",
                fees.cellStatement(feeTown, senior, former).equals(fees.statementFor(feeTown, senior, slot)));
        close("...and its months of cover divide by it: short, not never short",
                retiredBal.monthsOfCover(feeTown, fees, senior, former), 2 / -slotLeft, 1e-9);
        close("...the band's row the same",
                retiredBal.monthsOfCover(feeTown, fees, senior, former, AdultStage.ESTABLISHED), 2 / -slotLeft, 1e-9);
        assertTrue("...while a working shape's cell reads its own tier's statement",
                fees.cellStatement(feeTown, FamilyStructure.SINGLE_ADULT, former).equals(fees.statementFor(feeTown, FamilyStructure.SINGLE_ADULT, former)));
    }

    /** HHS2. One stage gets a voucher and the other none. The till pays less than the amount offered. */
    static void voucherBooks() {
        System.out.println("\n--- food help in one cell's books, through zero and through the pension slot ---");
        FamilyModel town = flatshareTown();
        HouseholdBalance bal = new HouseholdBalance();
        FamilyStructure shape = FamilyStructure.SINGLE_ADULT;
        PayTier tier = PayTier.UNSKILLED;
        Household old = bal.cell(shape, tier), young = bal.cell(shape, tier, AdultStage.YOUNG);
        Household retired = bal.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED);
        double price = .064, gap = .022; // $32 of a $64 basket paid, $22 short before help
        bal.setFoodAssistance(1);
        bal.setSatiationPrice(price);
        old.households = 100;
        old.savings = 1;
        young.households = 50;
        retired.households = 10;
        retired.savings = 1;
        for (Household c : new Household[]{young, retired}) {
            c.need = c.baskets();
            c.voucher = bal.foodAssistanceFor(c, price);
            c.foodMoney = c.voucher;
        }
        shop(bal, price, .5);
        double paid = young.assistance();
        assertTrue("a sale pays half the offered voucher, only in the young and retired cells",
                paid > gap && paid == price / 2 && paid < young.voucher() && old.assistance() == 0 && retired.assistance() == paid);
        HouseholdAccounts hh = flatshareBooks(town, FLATSHARE_RENT + FLATSHARE_BASKET - gap);
        hh.setStatementLedgers(bal);
        // Strike the same $22 gap on the two actual ledgers. The pensioners have no income here.
        for (Household c : new Household[]{young, old}) {
            c.disposable = FLATSHARE_RENT + FLATSHARE_BASKET - gap;
            c.afterFixed = c.disposable - FLATSHARE_RENT;
            c.allocation = new Household.Allocation(1 / hh.getRowHouseholds(tier.ordinal()), 0, FLATSHARE_RENT, 0, 0, 0, 0, 0, 0);
        }
        retired.afterFixed = -FLATSHARE_RENT;
        retired.allocation = new Household.Allocation(0, 0, FLATSHARE_RENT, 0, 0, 0, 0, 0, 0);
        Household unaided = bal.cell(retired.shape(), tier);
        unaided.households = retired.households;
        unaided.afterFixed = retired.afterFixed;
        unaided.allocation = retired.allocation;
        double base = hh.statementFor(town, shape, tier, AdultStage.ESTABLISHED).left();
        close("the established adult stays short by the full gap", base, -gap, 1e-9);
        HouseholdAccounts.Statement s = hh.statementFor(town, shape, tier, AdultStage.YOUNG);
        close("the young adult has the voucher less the gap left", s.left(), paid - gap, 1e-9);
        close("the statement's receipts less all costs foot to its left", s.comesIn() - s.goesOut(), s.left(), 1e-9);
        Sankey flow = HouseholdFlow.of(hh, town, shape, tier, AdultStage.YOUNG);
        close("Food help is the amount paid at the till", flow.out(HouseholdFlow.FOOD_AID), paid, 1e-12);
        close("...and is absent from EI", flow.out(HouseholdFlow.BENEFITS), 0, 0);
        close("...and takes the flow across zero", HouseholdFlow.left(flow), paid - gap, 1e-9);
        Sankey month = HouseholdFlow.month(flow);
        close("the compact flow still shows the help", month.out(HouseholdFlow.FOOD_AID), paid, 1e-12);
        close("...and still closes after all the costs", HouseholdFlow.left(month), paid - gap, 1e-9);
        assertTrue("only the aided stage is never short",
                bal.monthsOfCover(town, hh, shape, tier, AdultStage.YOUNG) == Double.POSITIVE_INFINITY);
        close("the unaided stage has finite cover", bal.monthsOfCover(town, hh, shape, tier, AdultStage.ESTABLISHED),
                old.savings() / gap, 1e-6);
        double mean = paid * young.households() / (old.households() + young.households());
        close("the unstaged shape counts the voucher by households", hh.statementFor(town, shape, tier).left(), mean - gap, 1e-9);
        close("a tier reads the same sale, including a voucher paid since the last settlement",
                HouseholdFlow.ofTier(hh, tier.ordinal()).out(HouseholdFlow.FOOD_AID), paid * young.households(), 1e-9);
        int row = tier.ordinal();
        double expected = old.households() * old.afterFixed() + young.households() * (young.afterFixed() + paid)
                - hh.getRowShopping(row);
        assertTrue("the latest sale differs from the settled voucher and the footer has households",
                hh.getRowFoodAssistance(row) == 0 && paid * young.households() > 0 && hh.getRowHouseholds(row) > 0);
        close("the row reads the aided sale before settlement", hh.getRowLeftOver(row), expected, 1e-9);
        close("the footer divides that balance by the tier's households", hh.getRowLeftOverPerHousehold(row),
                expected / (young.households() + old.households()), 1e-9);
        close("the retired read their former tier's voucher on the pension slot's costs",
                hh.cellStatement(town, retired.shape(), PayTier.SKILLED).left(),
                hh.cellStatement(town, retired.shape(), tier).left() + retired.assistance(), 1e-9);
        close("the retired cell's cover uses it too", bal.monthsOfCover(town, hh, retired.shape(), PayTier.SKILLED),
                retired.savings() / -hh.cellStatement(town, retired.shape(), PayTier.SKILLED).left(), 1e-12);

        old.savings = 0;
        old.debt = 2;
        young.savings = 1;
        retired.savings = 100;
        assertTrue("the two working cells stand on opposite sides of zero",
                HouseholdBooks.worthOf(bal, old) < 0 && HouseholdBooks.worthOf(bal, young) > 0);
        close("Every household weights the two stages by homes, with the retired outside the working tier",
                HouseholdBooks.meanWorth(bal, tier), (young.households() - 2 * old.households()) / (young.households() + old.households()), 1e-12);
        assertTrue("an empty working tier has no worth figure", Double.isNaN(HouseholdBooks.meanWorth(bal, PayTier.SKILLED)));
    }

    /** Every ledger is represented, even kinds that can be empty for the whole year of GroceryCheck.
     * Force receipts at the boundary between the ledger and its readers. GroceryCheck causes the real sales. */
    static void everyLedger() {
        FamilyModel town = flatshareTown();
        HouseholdBalance bal = new HouseholdBalance();
        // Give every tier $100 per earner and both payroll premiums. Strike each cell's actual
        // budget through settle(), independently of the statement and its fallback row projection.
        HouseholdAccounts hh = new HouseholdAccounts();
        double[] gross = new double[PayTier.values().length], tax = gross.clone();
        double[] people = new double[Household.ROWS], homes = people.clone();
        double wagesAll = 0, heads = 0;
        for (Household c : bal.cells()) {
            people[c.row()] += c.size();
            heads += c.size();
            homes[c.row()]++;
            if (c instanceof WorkingHousehold) {
                gross[c.row()] += .1 * c.earningWeight();
                wagesAll += .1 * c.earningWeight();
            }
        }
        hh.refresh(wagesAll, 0, 0, heads * .008, 0, 0, 0, 0, 0, (long) heads, 0, 0);
        hh.setOutsideMoney(.02 * wagesAll, 0, 0, .05 * wagesAll);
        hh.updateByTier(gross, tax, people, homes);
        hh.setStatementLedgers(bal);
        Household host = bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household student = bal.students();
        HouseholdBalance.BoardStrike board = new HouseholdBalance.BoardStrike(java.util.Map.of(student.key(), .009),
                java.util.Map.of(host.key(), .009), 0);
        bal.setBoard(b -> board, () -> board);
        int counted = 0;
        boolean wages = false, pension = false, ei = false, grant = false, transfer = false, ranOut = false;
        for (Household c : bal.cells()) {
            c.households = 1;
            c.savings = .5;
            boolean onEi = c instanceof UnemployedHousehold u && u.status() == UnemployedHousehold.Status.ON_EI;
            boolean offEi = c instanceof UnemployedHousehold u && u.status() == UnemployedHousehold.Status.OFF_EI;
            boolean worker = c instanceof WorkingHousehold, retired = c instanceof RetiredHousehold;
            double share = worker ? .1 * c.earningWeight() / gross[c.row()] : 0;
            double net = worker ? hh.getRowDisposable(c.row()) * share : retired ? .035 * c.earningWeight()
                    : onEi ? .021 : c == student ? .015 : c instanceof OwnerHousehold ? .006 : 0;
            double rent = .004 + board.out(c);
            c.settle(net + board.in(c), rent, .001, 0, .008, 0);
            c.allocation = new Household.Allocation(share, 0, rent, 0, .001, 0, 0, 0, 0);
            c.assistance = c.baskets() > 0 ? .004 : 0;
            c.investmentIncome = .002;
            c.depositIncome = .001;
            HouseholdAccounts.Statement s = hh.statementFor(town, c);
            Sankey flow = HouseholdFlow.of(s, c.shape(), c.tier());
            Sankey month = HouseholdFlow.month(flow);
            double shop = worker || retired ? c.size() * hh.shoppingPerHead() : c.subsistence();
            double want = c.afterFixed() + c.assistance() + c.investmentIncome + c.depositIncome - shop;
            double pay = worker ? .1 * c.earningWeight() : 0;
            double cash = (worker ? pay : net) + board.in(c) + c.investmentIncome + c.depositIncome;
            double spending = c.bills() + shop + pay * .07;
            wages |= worker && flow.out(HouseholdFlow.WAGES) > 0;
            pension |= retired && flow.out(HouseholdFlow.PENSION) > 0;
            double actualCover = c instanceof WorkingHousehold w
                    ? bal.monthsOfCover(town, hh, c.shape(), c.tier(), w.stage()) : HouseholdBooks.outside(bal, hh, town, c).cover();
            double wantCover = want < 0 ? c.savings() / -want : Double.POSITIVE_INFINITY;
            if (Math.abs(s.comesIn() - cash - c.assistance()) < 1e-10 && Math.abs(s.goesOut() - spending) < 1e-10
                    && Math.abs(s.takeHome() - net) < 1e-10 && Math.abs(s.fixed() - c.bills()) < 1e-10
                    && Math.abs(s.deductions().health() - .05 * pay) < 1e-12
                    && Math.abs(s.deductions().ei() - .02 * pay) < 1e-12
                    && Math.abs(s.left() - want) < 1e-10 && Math.abs(HouseholdFlow.left(flow) - want) <= Sankey.Unit.MONEY.tolerance
                    && Math.abs(HouseholdFlow.left(month) - want) <= Sankey.Unit.MONEY.tolerance
                    && Math.abs(month.out(HouseholdFlow.INVESTMENTS) - .002) < 1e-12
                    && Math.abs(month.out(HouseholdFlow.DEPOSITS) - .001) < 1e-12
                    && Math.abs(month.out(HouseholdFlow.FOOD_AID) - c.assistance()) < 1e-10
                    && (actualCover == wantCover || Math.abs(actualCover - wantCover) < 1e-7)
                    && flow.refused().isEmpty() && month.refused().isEmpty() && flow.foot().isEmpty() && month.foot().isEmpty()) counted++;
            else System.out.println("  " + c.key() + " expected " + want + " got " + s.left() + ", cover " + actualCover + " vs " + wantCover);
            ei |= onEi && flow.out(HouseholdFlow.BENEFITS) == .021;
            ranOut |= offEi && flow.out(HouseholdFlow.BENEFITS) == 0 && Math.abs(want + .006) < 1e-12;
            grant |= c == student && month.node(HouseholdFlow.BENEFITS).label().equals("Student grant") && month.out(HouseholdFlow.BENEFITS) == .015;
            transfer |= month.out(HouseholdFlow.OTHER) == .006;
        }
        assertTrue("every cell's statement, two flows and cover use all receipts less model costs (" + counted + "/" + bal.cells().size() + ")",
                counted == bal.cells().size() && wages && pension && ei && grant && transfer && ranOut);
        // Isolate the paid voucher on the review's after-EI budget before adding any income on the savings.
        Household off = bal.unemployed(UnemployedHousehold.Status.OFF_EI);
        off.investmentIncome = off.depositIncome = 0;
        off.savings = .5;
        off.afterFixed = -.0048027;
        off.subsistence = .0080356;
        off.assistance = .0040178;
        HouseholdBooks aided = HouseholdBooks.outside(bal, hh, town, off);
        close("after EI, just the voucher reduces the shortfall to $8.82", aided.shortfall(), .0088205, 1e-10);
        close("that $500 covers 57 months", aided.cover(), .5 / .0088205, 1e-8);
        close("the host receives board in the statement", hh.statementFor(town, host).comesIn(),
                .1 + .009 + .002 + .001 + host.assistance(), 1e-12);
        close("5% health and 2% EI on $100 leave $93 of pay", hh.statementFor(town, host).takeHome(), .093, 1e-12);
        var detail = hh.journal(town);
        hh.restoreJournal(null);
        close("a save without detail still reads the paid bills and net credits", hh.statementFor(town, host).left(),
                host.afterFixed() + .003 + host.assistance() - hh.shoppingPerHead(), 1e-12);
        var old = hh.statementFor(town, host);
        var oldMonth = HouseholdFlow.month(HouseholdFlow.of(old, host.shape(), host.tier()));
        assertTrue("a surplus on a net-only payslip still names net income", old.left() > 0
                && oldMonth.node(HouseholdFlow.TAKE_HOME).note().startsWith("Net income"));
        hh.restoreJournal(detail);
        // A billed instalment is still a charge if the household cannot clear the principal.
        host.studentDebt = .12;
        host.settle(.093 + .009, .004, .001, 0, .008, 0);
        double due = host.studentRepaid();
        double charges = due + host.studentInterest() + host.minimumPaid();
        host.allocation = new Household.Allocation(host.allocation.payShare(), 0, .004, 0, .001, 0, 0, 0, charges);
        host.keepOwed(0, due);
        HouseholdAccounts.Statement arrears = hh.statementFor(town, host);
        assertTrue("the loan kept the unpaid principal", due > 0 && host.studentRepaid() == 0);
        close("the statement keeps the instalment billed", arrears.payments(), charges, 1e-12);
        close("the fee band still closes", HouseholdFlow.of(arrears, host.shape(), host.tier()).out(HouseholdFlow.FEES),
                host.bills() - .004, 1e-12);
        double total = -hh.getRowShopping(host.row());
        for (Household c : bal.cells()) if (c.row() == host.row())
            total += c.households() * (c.afterFixed() + c.assistance() + c.investmentIncome + c.depositIncome);
        close("the tier includes premiums, board and each family's own bills", hh.getRowLeftOver(host.row()), total, 1e-10);
        close("the tier's flow includes the same board", HouseholdFlow.ofTier(hh, host.row()).out(HouseholdFlow.BOARD), .009, 1e-12);
    }
}
