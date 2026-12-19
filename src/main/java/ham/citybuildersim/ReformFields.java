package ham.citybuildersim;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * Reads denomination-sensitive fields from the live model for DenominationCheck.
 * Empty money slots get values so an omitted scaling operation can fail on its own.
 */
final class ReformFields {
    static final double FACTOR = 100;
    private static final double FIELD_TOLERANCE = 1e-5;

    enum Unit { MONEY, UNCHANGED, LOG_RATE, UNIT_FACTOR, INACTIVE }

    record Units(Unit common, int size, Map<Integer, Unit> slots) {
        Units(Unit common) { this(common, -1, Map.of()); }

        Unit at(int index) { return slots.getOrDefault(index, common); }
    }

    private static final Units MONEY = new Units(Unit.MONEY);
    private final List<Sample> samples = new ArrayList<>();
    private int sentinelCount;

    private record Sample(String name, DoubleSupplier after, double before, Unit unit) {}

    static void city(Game city) throws ReflectiveOperationException {
        DenominationCheck.out.println("\n--- every local money field divides by one hundred ---");
        ReformFields fields = new ReformFields();
        EconomyManager economy = city.getEconomyManager();
        ForeignAccounts foreign = city.getForeignAccounts();
        // Back the debt market's advances and overdraft with the live balances it republishes.
        city.getCentralBank().advanceToTreasury(25);
        city.setCashForTest(-50);
        if (!foreign.hasRate(ForeignAccounts.GOLD))
            foreign.setMoneyRates(GoldStandardCheck.rates(GoldPrice.PAR_1900));
        DenominationCheck.quietly(() -> city.setCurrencyRegime(ForeignAccounts.Regime.GOLD));
        foreign.setMoneyBase(200, 175);
        DenominationCheck.assertTrue("the populated city has a priced gold mint",
                foreign.getRegime() == ForeignAccounts.Regime.GOLD
                        && foreign.getMintPrice() > 0 && foreign.getMintRate() > 0);
        fields.inspect(city);
        fields.inspect(economy);
        fields.inspect(economy.getNationalAccounts());
        fields.inspect(city.getHouseholds());
        fields.inspect(foreign);
        fields.inspect(city.getDebtManager());
        fields.inspect(economy.getBusinessDebtManager());
        fields.salvage(city);
        // This city has finished its comparisons and is never advanced or saved again.
        fields.ledgers(city);
        fields.civicBooks(city);
        // The market republishes the same inputs after the reform. Strike
        // them once from the populated city before taking the measurements.
        city.publishDebtMarket();
        fields.samples.replaceAll(s -> new Sample(s.name(), s.after(), s.after().getAsDouble(), s.unit()));

        DenominationCheck.assertTrue("the populated city's 100-to-1 reform goes through",
                DenominationCheck.force(city, FACTOR));
        fields.verify();
    }

    private void ledgers(Game city) throws ReflectiveOperationException {
        HouseholdBalance homes = city.getHouseholdBalance();
        Household household = homes.cells().stream().filter(c -> c.households > 0).findFirst().orElseThrow();
        seedMoneyEntry(homes, "ownerBill", household.key());
        inspect(homes);
        List<CorporateBond> bonds = city.getBondMarket().getBonds();
        household(household, bonds.isEmpty() ? 1 : bonds.getFirst().id());
        inspect(city.getSectors().realEstate().homeMarket());
        inspect(city.getBank());
        inspect(city.getFund());
        auction(city.getDebtManager().getAuctionTally());
        inspect(city.getBuildingManager());
        UtilitiesHandler utilities = city.getServicesManager().getUtilitiesHandler();
        seedMoneyEntry(utilities, "fuelImportedByGood", Good.THERMAL_COAL.name());
        inspect(utilities);
        power(utilities);

        Sectors sectors = city.getSectors();
        Sector representative = sectors.retail();
        seedMoneyEntry(representative, Sector.class, "rForgoneValue", Good.MATERIALS);
        inspect(representative, Sector.class, "Sector", units(Sector.class));
        for (Object ledger : List.of(sectors.construction(), sectors.forestry(), sectors.goldMining(),
                sectors.restaurants(), sectors.luxuryRetail(), sectors.oil(), sectors.freight().haulage())) {
            inspect(ledger);
        }
    }

    private void civicBooks(Game city) throws ReflectiveOperationException {
        autoBuilder(city);
        inspect(city.getCentralBank());
        Rollover rollover = city.getRollover();
        if (rollover.ledgerToSave().length == 0) rollover.restoreLedger(new double[] { city.getMonth(), 83 });
        inspect(rollover);
        inspect(city.getReserve());
        TaxPolicy policy = city.getEconomyManager().getTaxPolicy();
        policy.setGrant(TaxPolicy.GrantBasis.FIXED, TaxPolicy.DEFAULT_FIXED_GRANT);
        inspect(policy);
        Equity equity = city.getEquity();
        inspect(equity);
        Equity.Listing[] listings = (Equity.Listing[]) read(declaredField(Equity.class, "listings"), equity);
        inspect(listings[Equity.indexOf(Sectors.RETAIL)]);
        inspect(city.getUnemployment());
        inspect(city.getHomeFuel());
        HomePower power = city.getHomePower();
        String cell = city.getHouseholdBalance().cells().getFirst().key();
        seedMoneyEntry(power, "pending", cell);
        seedMoneyEntry(power, "settled", cell);
        inspect(power);
        inspect(power.rateCase());
    }

    private void autoBuilder(Game city) throws ReflectiveOperationException {
        AutoBuilder builder = city.getAutoBuilder();
        // Restore an order that used a bond and bought land if the city has no past orders.
        if (builder.log().isEmpty()) {
            AutoBuilder.State state = builder.toState();
            AutoBuilder.Entry entry = new AutoBuilder.Entry(city.getMonth(), "Power", "Reform fixture",
                    1, 2, 81, 53, false, "");
            entry.landSqFt = 73;
            entry.landCost = 29;
            state.log.add(entry);
            builder.restore(state);
        }
        BuildingsTemplate template = city.getBuildingManager().getTemplateByName("Water Treatment Plant");
        seedMoneyEntry(builder, "runningNow", template);
        seedMoneyEntry(builder, "standingNow", template);
        inspect(builder);
        for (int n = 0; n < builder.log().size(); n++) {
            int index = n;
            Supplier<AutoBuilder.Entry> entry = () -> builder.log().get(index);
            String name = "AutoBuilder.log[" + n + "].";
            sample(name + "cost", () -> entry.get().cost, v -> entry.get().cost = v, Unit.MONEY);
            sample(name + "borrowed", () -> entry.get().borrowed, v -> entry.get().borrowed = v, Unit.MONEY);
            sample(name + "landCost", () -> entry.get().landCost, v -> entry.get().landCost = v, Unit.MONEY);
            sample(name + "landSqFt", () -> entry.get().landSqFt, v -> entry.get().landSqFt = v, Unit.UNCHANGED);
            observe(name + "count", () -> entry.get().count, Unit.UNCHANGED);
            observe(name + "wanted", () -> entry.get().wanted, Unit.UNCHANGED);
        }
    }

    private void household(Household household, int bond) throws ReflectiveOperationException {
        // Keep the total and its source in step. Reform recounts the total from the bond lots.
        household.setBondFace(bond, nonzero(household.bondFace(bond), Unit.MONEY));
        inspect(household, Household.class, "Household", units(Household.class));
        observe("Household.bondFace[" + bond + "]", () -> household.bondFace(bond), Unit.MONEY);
        for (Household.HomePosition position : household.homePositions().values()) inspect(position);
    }

    private void auction(AuctionTally tally) throws ReflectiveOperationException {
        if (tally.lastAuction() == null) {
            // Restore a booked, short sale through the same path as a saved city.
            tally.restore(new double[] {1, 83, 97, 0, 1, .002,
                    1, Auction.Kind.BOND.ordinal(), 60, .062, .002, .86, 83, 97});
        }
        inspect(tally);
        observe("AuctionTally.sales", tally::auctionSales, Unit.UNCHANGED);
        observe("AuctionTally.shortSales", tally::auctionShortSales, Unit.UNCHANGED);
        observe("AuctionTally.tailsOverPoint", tally::auctionTailsOverPoint, Unit.UNCHANGED);
        observe("AuctionTally.last.kind", () -> tally.lastAuction().kind().ordinal(), Unit.UNCHANGED);
        observe("AuctionTally.last.months", () -> tally.lastAuction().months(), Unit.UNCHANGED);
        observe("AuctionTally.last.stop", () -> tally.lastAuction().stop(), Unit.UNCHANGED);
        observe("AuctionTally.last.tail", () -> tally.lastAuction().tail(), Unit.UNCHANGED);
        observe("AuctionTally.last.cover", () -> tally.lastAuction().cover(), Unit.UNCHANGED);
        observe("AuctionTally.last.sold", () -> tally.lastAuction().sold(), Unit.MONEY);
        observe("AuctionTally.last.asked", () -> tally.lastAuction().asked(), Unit.MONEY);
    }

    private void power(UtilitiesHandler utilities) throws ReflectiveOperationException {
        Field latest = declaredField(UtilitiesHandler.class, "latest");
        inspect(read(latest, utilities));
        // Append to a copy. A recorded row can be replaced by the reform, so read the
        // row currently held by UtilitiesHandler for each assertion.
        Field latestRows = declaredField(UtilitiesHandler.class, "latestRows");
        List<PowerDispatch.Row> rows = new ArrayList<>(utilities.getLatestRows());
        int index = rows.size();
        PowerDispatch.Row fuelled = PowerDispatch.Row.fuelled("Reform fixture", 71, .031, Good.THERMAL_COAL, .07, .013);
        PowerDispatch.Row hydro = PowerDispatch.Row.hydro("Reform hydro fixture", 51, 89, .011);
        for (PowerDispatch.Row row : List.of(fuelled, hydro)) {
            row.kwh = 419;
            row.earned = 29;
            Arrays.fill(row.gen, 53);
            rows.add(row);
        }
        fuelled.fuelUnits = 37;
        write(latestRows, utilities, rows);
        powerRow(utilities, index);
        powerRow(utilities, index + 1);
    }

    private void powerRow(UtilitiesHandler utilities, int index) {
        Supplier<PowerDispatch.Row> row = () -> utilities.getLatestRows().get(index);
        String name = "UtilitiesHandler.latestRows[" + row.get().name + "].";
        observe(name + "marginal", () -> row.get().marginal, Unit.MONEY);
        observe(name + "earned", () -> row.get().earned, Unit.MONEY);
        observe(name + "kw", () -> row.get().kw, Unit.UNCHANGED);
        observe(name + "waterKwh", () -> row.get().waterKwh, Unit.UNCHANGED);
        observe(name + "fuelPerKwh", () -> row.get().fuelPerKwh, Unit.UNCHANGED);
        // Variable upkeep is settled abroad in world money (PowerDispatch.Row).
        observe(name + "upkeepPerKwh", () -> row.get().upkeepPerKwh, Unit.UNCHANGED);
        observe(name + "kwh", () -> row.get().kwh, Unit.UNCHANGED);
        observe(name + "fuelUnits", () -> row.get().fuelUnits, Unit.UNCHANGED);
        observe(name + "kind", () -> row.get().kind.ordinal(), Unit.UNCHANGED);
        observe(name + "fuel", () -> row.get().fuel == null ? -1 : row.get().fuel.ordinal(), Unit.UNCHANGED);
        for (int half = 0; half < row.get().gen.length; half++) {
            int h = half;
            observe(name + "gen[" + h + "]", () -> row.get().gen[h], Unit.UNCHANGED);
        }
    }

    private void observe(String name, DoubleSupplier get, Unit unit) {
        samples.add(new Sample(name, get, get.getAsDouble(), unit));
    }

    private void seedMoneyEntry(Object owner, String name, Object key) throws ReflectiveOperationException {
        seedMoneyEntry(owner, owner.getClass(), name, key);
    }

    @SuppressWarnings("unchecked")
    private static void seedMoneyEntry(Object owner, Class<?> type, String name, Object key)
            throws ReflectiveOperationException {
        Map<Object, Double> entries = (Map<Object, Double>) read(declaredField(type, name), owner);
        if (entries.isEmpty()) entries.put(key, 0.0);
    }

    private static Field declaredField(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    void inspect(Object owner) throws ReflectiveOperationException {
        inspect(owner, owner.getClass(), owner.getClass().getSimpleName(), units(owner.getClass()));
    }

    void inspect(Object owner, Class<?> type, String name, Map<String, Units> exceptions)
            throws ReflectiveOperationException {
        Map<String, Units> remaining = new LinkedHashMap<>(exceptions);
        Field[] declared = type.getDeclaredFields();
        Arrays.sort(declared, Comparator.comparing(Field::getName));
        int count = samples.size();
        for (Field field : declared) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            Units units = remaining.remove(field.getName());
            if (units != null && units.common() == Unit.INACTIVE) continue;
            if (units == null) units = MONEY;
            Class<?> kind = field.getType();
            Class<?> item = itemType(field);
            if (kind != double.class && kind != Double.class && kind != double[].class
                    && kind != double[][].class && item == null) continue;
            field.setAccessible(true);
            String path = name + "." + field.getName();
            if (kind == double.class || kind == Double.class) {
                sample(path, () -> number(read(field, owner)), v -> write(field, owner, v),
                        units.common());
            } else if (Map.class.isAssignableFrom(kind)) {
                inspectMap(owner, field, path, units, item);
            } else if (List.class.isAssignableFrom(kind)) {
                inspectList(owner, field, path, units, item);
            } else {
                Supplier<Object> get = () -> read(field, owner);
                if (get.get() == null) {
                    int size = units.size() > 0 ? units.size() : 1;
                    write(field, owner, kind == double[].class ? new double[size] : new double[size][1]);
                }
                inspectArray(path, get, units);
            }
        }
        DenominationCheck.assertTrue(name + " denomination exceptions name declared fields " + remaining.keySet(),
                remaining.isEmpty());
        DenominationCheck.assertTrue(name + " has denomination samples", samples.size() > count);
    }

    private static Class<?> itemType(Field field) {
        boolean map = Map.class.isAssignableFrom(field.getType());
        if (!map && !List.class.isAssignableFrom(field.getType())) return null;
        if (field.getGenericType() instanceof ParameterizedType generic
                && generic.getActualTypeArguments()[map ? 1 : 0] instanceof Class<?> item
                && (item == Double.class || item == double[].class || item == double[][].class)) return item;
        return null;
    }

    @SuppressWarnings("unchecked")
    private void inspectMap(Object owner, Field field, String path, Units units, Class<?> item) {
        Supplier<Map<Object, Object>> get = () -> (Map<Object, Object>) read(field, owner);
        boolean homeFlows = owner instanceof HomeMarket && field.getName().equals("flows");
        if (homeFlows) {
            // Sample both units even if no trader bought or kept a home at the last close.
            get.get().putIfAbsent(HomeMarket.TRADERS_KEPT, 0.0);
            get.get().putIfAbsent(HomeMarket.TRADERS_BOUGHT, 0.0);
            get.get().putIfAbsent(HomeMarket.NET_TRADE, 0.0);
        } else if (field.getName().equals("licenceFees") && owner instanceof Game city) {
            // The live licence table is immutable and its keys are building ids.
            var id = city.getBuildingManager().getTemplateByName("House").getId();
            var fees = new LinkedHashMap<>(get.get());
            fees.putIfAbsent(id, 0.0);
            fees.replaceAll((key, value) -> nonzero(number(value), Unit.MONEY));
            write(field, owner, Map.copyOf(fees));
        } else if (get.get().isEmpty() && units.common() != Unit.UNCHANGED) {
            Object key = field.getName().equals("housingIncomes") && owner instanceof Game city
                    ? city.getHouseholdBalance().cells().getFirst().key() : Sectors.RETAIL;
            int size = units.size() > 0 ? units.size() : 1;
            Object value = item == Double.class ? 0.0
                    : item == double[].class ? new double[size] : new double[size][1];
            get.get().put(key, value);
        }
        for (Object key : new ArrayList<>(get.get().keySet())) {
            String entry = path + "[" + key + "]";
            if (item == Double.class) {
                Unit unit = homeFlows ? homeFlowUnit((String) key) : units.common();
                sample(entry, () -> number(get.get().get(key)), v -> get.get().put(key, v), unit);
            } else {
                inspectArray(entry, () -> get.get().get(key), units);
            }
        }
    }

    private static Unit homeFlowUnit(String key) {
        // These are counts of doors, including the cohorts' homes times months and the traders' kept homes.
        return key.startsWith("homes ") || key.equals(HomeMarket.TRADERS_KEPT) ? Unit.UNCHANGED : Unit.MONEY;
    }

    @SuppressWarnings("unchecked")
    private void inspectList(Object owner, Field field, String path, Units units, Class<?> item) {
        Supplier<List<Object>> get = () -> (List<Object>) read(field, owner);
        if (get.get().isEmpty()) {
            int size = units.size() > 0 ? units.size() : 1;
            get.get().add(item == Double.class ? 0.0 : new double[size]);
        }
        for (int n = 0; n < get.get().size(); n++) {
            int index = n;
            String entry = path + "[" + index + "]";
            if (item == Double.class) {
                sample(entry, () -> number(get.get().get(index)), v -> get.get().set(index, v), units.common());
            } else {
                inspectArray(entry, () -> get.get().get(index), units);
            }
        }
    }

    private void inspectArray(String name, Supplier<Object> get, Units units) {
        if (get.get() instanceof double[][] matrix) {
            assertSize(name, matrix.length, units);
            for (int n = 0; n < matrix.length; n++) {
                int index = n;
                inspectArray(name + "[" + index + "]", () -> ((double[][]) get.get())[index],
                        new Units(units.at(index)));
            }
        } else {
            int length = ((double[]) get.get()).length;
            assertSize(name, length, units);
            for (int n = 0; n < length; n++) {
                int index = n;
                sample(name + "[" + index + "]", () -> ((double[]) get.get())[index],
                        v -> ((double[]) get.get())[index] = v, units.at(index));
            }
        }
    }

    private static void assertSize(String name, int length, Units units) {
        if (units.size() >= 0 && units.size() != length)
            DenominationCheck.assertTrue(name + " still has " + units.size() + " classified slots", false);
    }

    void sample(String name, DoubleSupplier get, DoubleConsumer set, Unit unit) {
        double current = get.getAsDouble();
        double before = nonzero(current, unit);
        if (Double.compare(current, before) != 0) set.accept(before);
        samples.add(new Sample(name, get, before, unit));
    }

    double nonzero(double current, Unit unit) {
        if (current != 0 && (unit == Unit.UNCHANGED || Double.isFinite(current))) return current;
        return 1 + ++sentinelCount / 16.0;
    }

    void verify() {
        for (Sample sample : samples) {
            double expected = switch (sample.unit()) {
                case MONEY -> sample.before() / FACTOR;
                case LOG_RATE -> sample.before() - Math.log(FACTOR);
                case UNIT_FACTOR -> sample.before() * FACTOR;
                case UNCHANGED, INACTIVE -> sample.before();
            };
            double actual = sample.after().getAsDouble();
            double error = sample.unit() == Unit.UNCHANGED ? 0
                    : Math.min(FIELD_TOLERANCE, 4 * Math.max(Math.ulp(expected), Math.ulp(sample.before())));
            if (Double.compare(actual, expected) != 0 && !(Math.abs(actual - expected) <= error))
                fail("reform " + sample.name(), actual, expected);
        }
        DenominationCheck.out.printf("   %d live values checked; %d zero or unset slots populated%n",
                samples.size(), sentinelCount);
    }

    static void cents(String label, double actual, double plain) {
        double expected = plain / FACTOR;
        if (!(Math.abs(actual - expected) < MoneyAudit.CENT / 2)) fail(label, actual, expected);
    }

    private static void fail(String label, double actual, double expected) {
        DenominationCheck.fails++;
        DenominationCheck.out.printf("%-62s FAIL  %,.9g != %,.9g%n", label, actual, expected);
    }

    private static Map<String, Units> units(Class<?> type) {
        Map<String, Units> result = new LinkedHashMap<>();
        switch (type.getSimpleName()) {
            case "Game" -> {
                // Material units, hours of work, tonnes, water rights, mortality, and counts of people and shares.
                names(result, Unit.UNCHANGED, "receiptMaterials constructionShedPoints salvageUsedThisMonth "
                        + "bankedClearedAtLoad preparationPointsBilled runWorksPointsBilled bitumenTonnes freshRights "
                        + "lastOrphanDeaths lastUnhousedDeaths lastAdultMortality monthlyMaterialImports "
                        + "carriedCarOwnership carriedCaptiveShare carriedOccupiedHomes "
                        + "carriedRentWeight carriedStudioWeight carriedFamilyWeight warrantsCutAtLoad");
                // Fill fractions, changes measured against the US dollar, and foreign land ledgers.
                names(result, Unit.UNCHANGED, "researchFill worldRiskOffMoves landBoughtKm2 landBoughtUsd");
                // Working values confined to an order, the load/rebuild, or the audit of an already closed press.
                names(result, Unit.INACTIVE, "proceedsUnder siteDrawBillable loadedGovernmentMonth "
                        + "carriedTransitBill carriedTransitFares carriedFare carriedFuel carriedFuelMonth "
                        + "carriedHomeFuelSale postAuditDrift postAuditDriftWorst");
                // A test override for the foreign price ratios at a future automatic reform.
                names(result, Unit.INACTIVE, "levelsForTest");
            }
            case "NationalAccounts" -> {
                names(result, Unit.UNCHANGED, "lastFoodVolume lastMaterialUnits lastLuxuryUnits "
                        + "lastHeldUnits heldWrittenOffUnits foodWrittenOffVolume materialsWrittenOffUnits luxuriesWrittenOffUnits");
                // USD holding and cars, between local-money receipts and book values.
                result.put("custody", new Units(Unit.MONEY, 8, Map.of(4, Unit.UNCHANGED, 5, Unit.UNCHANGED)));
            }
            case "EconomyManager" -> {
                // Labour fill, pass-through proportions, head and door counts, materials and work units.
                names(result, Unit.UNCHANGED, "fillRate passThroughSpeed householdCount occupiedHomes "
                        + "studioSeekers familySeekers studioSeekerHeads familySeekerHeads seniors "
                        + "cityCrudeTonnes maintenanceMaterialsTotal maintenancePointsTotal");
                result.put("valuedAt", new Units(Unit.MONEY, 4, Map.of(0, Unit.UNCHANGED, 2, Unit.UNCHANGED)));
                result.put("valuedByClass", new Units(Unit.MONEY, 6,
                        Map.of(0, Unit.UNCHANGED, 1, Unit.UNCHANGED, 2, Unit.UNCHANGED)));
                result.put("debtByKind", new Units(Unit.MONEY, 5,
                        Map.of(BusinessDebtManager.RATE, Unit.UNCHANGED, BusinessDebtManager.RUNS_TO, Unit.UNCHANGED)));
            }
            case "HouseholdAccounts" -> {
                // Number of people, households and doors, and shares used to apportion bills.
                names(result, Unit.UNCHANGED, "rowPeople rowHouseholds rowDoors eiAtTableShare "
                        + "atTableByTier riderWeight driverWeight carePaid onEiPayers");
            }
            case "ForeignAccounts" -> {
                // USD, units of other currencies, and all prices quoted in those units.
                names(result, Unit.UNCHANGED, "vault usdPer defenceUsd defenceUsdLifetime edgeBoughtUsd "
                        + "edgeBoughtUsdLifetime crossUsd crossDriverUsd interestUsd interestUsdLifetime interestDriverUsd "
                        + "interestBaseUsd foreignDebtUsd landUsdOpen landVaultUsdOpen landUsd landVaultUsd "
                        + "landUsdLifetime landVaultUsdLifetime");
                // Shares and relative moves, including every log difference.
                names(result, Unit.UNCHANGED, "localInflation worldInflation lastAbsorption realRateDifferential "
                        + "trendSlope gapTarget gapReached balanceReached coverReached market interventionFelt moves "
                        + "lastWouldBeMove worldCycle worldRiskOff totReached totStep worldReached lastWorldContrib "
                        + "moveWorld worldLoading bandSlope bandWidth breakFelt holdFelt doubtShare lastHazard "
                        + "lastPegGap lastBreakJump chosen tradeShares crossDriverMove openness");
                names(result, Unit.LOG_RATE, "trendLevel lastShadowLog");
                result.put("lastContrib", new Units(Unit.UNCHANGED, 5, Map.of(0, Unit.LOG_RATE)));
            }
            case "DebtManager" -> {
                // Yields, shares and months of import cover. moneyUsd is USD per unit of foreign currency.
                names(result, Unit.UNCHANGED, "baseRate ruleShadow pegSpread inflationTarget worldRate importCover "
                        + "defaultScar costOfFunds struckInflation struckExpected moneyRate moneyUsd curveBook");
                // updateInterest republishes the yield from the seeded market inputs.
                names(result, Unit.INACTIVE, "currentRate");
            }
            case "BusinessDebtManager" -> {
                // Annual interest and concentration charges, growth limit and shares in default.
                names(result, Unit.UNCHANGED, "primeRate insuredMortgageRate rates concentrationCharges "
                        + "capitalGrowth cannotPayShareThisMonth defaultShareThisMonth");
            }
            case "HouseholdBalance" -> {
                names(result, Unit.UNCHANGED, "departingTaxShares studentLoanRate lastLeaving lastEvicted "
                        + "graduating lastGraduated lastDelivered hungryPeople totalPeople measuredPeople hungryAtFullShelves "
                        + "flows lastFlowHouseholds lastSharesTakenAway carsToReplace lastCarsTakenAway foodAssistance "
                        + "lastFedByAssistance lastMealsBought lastMealsEaten lastLuxuriesBought lastUsedOffered "
                        + "lastUsedTraded lastCarsBought lastAbroadTakenAway paperRatio spendFactor bondRatio");
                // Assessments count calls, between the money entries in the saved tax record.
                Units tax = new Units(Unit.MONEY, HouseholdBalance.TAX_FLOW_SLOTS,
                        Map.of(2, Unit.UNCHANGED, 3, Unit.UNCHANGED));
                result.put("taxFlows", tax);
                result.put("pendingTaxFlows", tax);
                // Settlement drains the pending care bills and spread() overwrites its scratch array.
                names(result, Unit.INACTIVE, "careBillByRow careBillFullByRow spreadHad");
            }
            case "Bank" -> {
                names(result, Unit.UNCHANGED, "branches branchesCapitalised customers concentrationMarginal "
                        + "concentrationHerfindahl lastWindowShare lastRunningCost lastCostOfFunds depositRate "
                        + "fundingRate foreignFundingRate foreignQuote lastForeignShare chosenDepositRate "
                        + "stageTwoShares worstLossRate");
                // Provisioning takes loan and bond loss-given-default ratios beside local book values.
                result.put("allowanceReadings", new Units(Unit.MONEY, 6,
                        Map.of(3, Unit.UNCHANGED, 5, Unit.UNCHANGED)));
            }
            case "TreasuryFund" -> names(result, Unit.UNCHANGED, "dial warrantSharesTaken");
            case "AutoBuilder" -> {
                // Budget ratios, dry square feet, promised completion months and carrying kW.
                names(result, Unit.UNCHANGED, "slack debtLimit landSqFt pendingUntil wiresDue");
            }
            case "CentralBank" -> names(result, Unit.UNCHANGED, "targetShare previousTarget advancesCeilingMonths");
            case "Rollover" -> result.put("ledger", new Units(Unit.MONEY, 2, Map.of(0, Unit.UNCHANGED)));
            case "StrategicReserve" -> names(result, Unit.UNCHANGED,
                    "tonnes release fill boughtHomeTonnes boughtAbroadTonnes soldHomeTonnes soldAbroadTonnes roomNow");
            case "TaxPolicy" -> {
                // The fixture chooses a fixed money grant; the other grant bases are shares.
                names(result, Unit.UNCHANGED, "profitTaxRate salesTaxRate wageTaxRate propertyTaxRate farmlandRelief "
                        + "contributionRate pensionReplacement eiPremiumRate eiBenefitRate foodAssistance studentLoanRate "
                        + "tuitionScales healthFeeScale healthPremiumRate expectedLevel capitalGainsInclusion portDues "
                        + "wageOffset profitOffset salesOffset propertyOffset wageAnchor");
                names(result, Unit.UNIT_FACTOR, "moneyUnit");
            }
            case "Equity" -> names(result, Unit.UNCHANGED, "foreignTaxShares");
            case "Listing" -> names(result, Unit.UNCHANGED, "shares foreignShares dealerShares cityShares cityRescue "
                    + "custodyShares boughtBackThisMonth lifetimeBoughtBack targetShare");
            case "HomeMarket" -> {
                names(result, Unit.UNCHANGED, "markdown");
                // The packages consume the tallies before the close; the next HomeMarket.month clears them.
                names(result, Unit.INACTIVE, "pkgIntake pkgDefaults pkgInterest pkgWrittenOff");
            }
            case "Household" -> {
                // Shares, rates, people, baskets, dinners and cars, plus dollar assets held abroad.
                names(result, Unit.UNCHANGED, "revolving lateShare shutOut bankruptcyLeaving cardRateCap cardMinimum "
                        + "cardSoldShare cardLaxity shares taxShares abroad cars mealsEaten carePaid need groceriesGot "
                        + "groceriesAsked groceriesNeed wentShort shortAtFullShelves fedPeople carsSold households rate "
                        + "bankrupt studentLoanRate evicted rentShare dependants");
            }
            case "HomePosition" -> {
                names(result, Unit.UNCHANGED, "homes behind lost unit");
                // Reusable buffer filled by reach() before it becomes part of the contracts.
                names(result, Unit.INACTIVE, "spare");
            }
            case "Unemployment" -> names(result, Unit.UNCHANGED, "cohortPeople offEi unhoused lastPool lastFilled lastPosts "
                    + "arrivalsLooking pendingEvicted jobsLost openings localHires arrivalHires arrivalsUnhired entrants "
                    + "otherExits dropped leftWhenBroke evictedMoved deaths agedOut retiringShare lastImprisoned");
            case "HomeFuel" -> names(result, Unit.UNCHANGED, "lampShare coalShare homes litres tonnes");
            case "HomePower" -> names(result, Unit.UNCHANGED, "measured measuredKw electrified");
            case "RateCase" -> names(result, Unit.UNCHANGED, "kwh");
            case "AuctionTally" -> names(result, Unit.UNCHANGED, "largestTail");
            case "BuildingManager" -> {
                names(result, Unit.UNCHANGED, "expectedLevel pointsBuilt abroadPointsBuilt");
                // Move/settlement accumulators reset at the start of the building pass.
                names(result, Unit.INACTIVE, "materialsDue revenueDue homeEarned homeAllowance foreignEarned foreignMaterial");
            }
            case "UtilitiesHandler" -> names(result, Unit.UNCHANGED, "production baseProduction consumption "
                    + "plannedConsumption energyRatio waterProduction baseWaterProduction freshNameplate desalNameplate "
                    + "freshCap freshDrawn desalOutput buildingWaterDraw residentWaterDraw billedWaterDraw waterConsumption "
                    + "waterRatio fillRate averageUtilityFill worksPower billedElectricityDraw homesElectricityDraw "
                    + "homesWaterDraw freshWorksDraw seaWorksDraw wiresShare");
            case "Month" -> names(result, Unit.UNCHANGED,
                    "load unserved askedKwh servedKwh curtailedKwh ratio season");
            case "Sector" -> {
                names(result, Unit.UNCHANGED, "pantryMonths fill averageFill energyRatio waterRatio roadRatio healthRatio "
                        + "electricity water electricityAtRun electricityAtRunBeforeSteam highVoltageShare powerSeason "
                        + "powerSurplus steamShare electricityBeforeSteam powerActivity powerPlanned powerRun flowShares "
                        + "wholeFlowShares fleetDieselLitres taxRate stock pantry carriedExports carriedImports "
                        + "carriedBoughtLocal carriedWrittenOff struckWrittenOff purchaseShare coveredShare rForgoneUnits "
                        + "wholePurchaseShare rShelfShort pantryUsedLastMonth orderShares wholeShares flowCut");
                // Purses constrain a single shopping pass. Its published book is rPurchaseBudget, etc.
                names(result, Unit.INACTIVE, "purchasesLeft wholePurse");
            }
            case "Construction" -> names(result, Unit.UNCHANGED, "backlogPoints billedPoints utilisation "
                    + "postsOfferedShare crewsNeeded fillStruckOn rDrawnLocal rDrawnImported foreignBook foreignBookShare "
                    + "handedAbroadThisMonth handedSinceOffer exportPointsThisMonth foreignPointsThisMonth "
                    + "sitesAbroadPointsThisMonth salvageCutThisMonth loadedWorkFill");
            case "Forestry" -> names(result, Unit.UNCHANGED, "due asked cutThisMonth salvageThisMonth");
            case "GoldMining" -> names(result, Unit.UNCHANGED, "mintOunces");
            case "Restaurants" -> names(result, Unit.UNCHANGED,
                    "basket rMargin rTargetMargin rWanted rServed rSeats chargedMargin");
            case "LuxuryRetail" -> names(result, Unit.UNCHANGED,
                    "rMargin rTargetMargin rWanted rServed rCoverage chargedMargin");
            case "Oil" -> names(result, Unit.UNCHANGED,
                    "liftedOnGround liftedAtSea liftCached liftAtSeaCached shuttleTonnes");
            case "Haulage" -> names(result, Unit.UNCHANGED, "capacityInForce share need needOnSite plantsNeed sectorShare "
                    + "standing newestShare standingShare diplomaOffered tonnes carried dieselLitres dieselLitresImported "
                    + "worn tightness outsideTonnes exportShares importShares driverShare horseShare truckTonnes teamTonnes "
                    + "teams teamCapacity feedTonnes feedTonnesImported");
            default -> {}
        }
        return result;
    }

    private static void names(Map<String, Units> rules, Unit unit, String names) {
        for (String name : names.split(" ")) rules.put(name, new Units(unit));
    }

    static void nextBills(Game busTown) {
        DenominationCheck.out.println("\n--- the month after a 100-to-1 reform bills the same amounts ---");
        // Use the unreformed bus town after the thousand-to-one case has read it.
        // Both twins open the same played save, then run the native month from there.
        GameFiles files = busTown.getGameFiles();
        DenominationCheck.quietly(() -> {
            BuildingsTemplate university = busTown.getBuildingManager().getTemplateByName("University");
            busTown.setCashForTest(busTown.getCash() + university.getCashCost());
            busTown.buildStack(university, 1, true);
            busTown.getEconomyManager().getTaxPolicy().setTuitionScaleOf(EducationType.UNIVERSITY, 0);
            for (int month = 0; month < 6 && !staffedStudents(busTown); month++) busTown.simulateMonths(1);
            busTown.saveGame(10);
        });
        Game plain = new Game(files);
        Game reformed = new Game(files);
        DenominationCheck.quietly(() -> {
            plain.loadGameSave(10);
            reformed.loadGameSave(10);
        });
        DenominationCheck.assertTrue("next bills start with identical bus cities and staffed adult students",
                DenominationCheck.same(plain, reformed) && staffedStudents(plain) && staffedStudents(reformed)
                        && plain.getEconomyManager().getTransitFares() > 0);
        for (Game twin : List.of(plain, reformed)) {
            ForeignAccounts foreign = twin.getForeignAccounts();
            foreign.pinRate(foreign.getRate());
            // A closed cash surplus on the bridge funds the following month's grants.
            if (!(twin.getTreasuryCashSurplus() > 0) || twin.getTreasuryNotCash() != 0) {
                double surplus = 250_000 * PriceLevel.FACTOR;
                twin.restoreTreasuryMonth(new double[]{twin.getCash() - surplus, twin.getCash(), 0, 0, surplus, 1, 0});
            }
            twin.getEconomyManager().getTaxPolicy().setGrant(TaxPolicy.GrantBasis.SURPLUS_SHARE, .10);
        }
        double grant = plain.studentGrantBill();
        DenominationCheck.assertTrue("the grant fixture has a positive opening cash surplus and grant",
                plain.getTreasuryCashSurplus() > 0 && plain.getTreasuryNotCash() == 0
                        && grant > 0 && grant == reformed.studentGrantBill());
        DenominationCheck.assertTrue("the bus towns' 100-to-1 reform goes through",
                DenominationCheck.force(reformed, FACTOR));
        cents("surplus-share grant projection after reform", reformed.studentGrantBill(), grant);
        cents("per-student surplus-share projection after reform",
                reformed.grantPerStudentUnder(TaxPolicy.GrantBasis.SURPLUS_SHARE, .10),
                plain.grantPerStudentUnder(TaxPolicy.GrantBasis.SURPLUS_SHARE, .10));

        DenominationCheck.stepBoth(plain, reformed, 1);
        EconomyManager left = plain.getEconomyManager(), right = reformed.getEconomyManager();
        HouseholdAccounts leftHomes = plain.getHouseholds(), rightHomes = reformed.getHouseholds();
        NationalAccounts leftBudget = left.getNationalAccounts(), rightBudget = right.getNationalAccounts();
        DenominationCheck.assertTrue("the next month pays fares, fuel and the surplus-share grant",
                left.getTransitBill() > 0 && left.getTransitFares() > 0 && leftHomes.getFares() > 0
                        && leftHomes.getFuel() > 0 && left.getStudentGrants() > 0);
        int failuresBefore = DenominationCheck.fails;
        cents("next transit payroll", right.getTransitWages(), left.getTransitWages());
        cents("next transit upkeep", right.getTransitUpkeep(), left.getTransitUpkeep());
        cents("next transit fares", right.getTransitFares(), left.getTransitFares());
        cents("next budget transit spending", rightBudget.getTransitSpending(), leftBudget.getTransitSpending());
        cents("next budget transit fares", rightBudget.getTransitFares(), leftBudget.getTransitFares());
        cents("next surplus-share grant paid", right.getStudentGrants(), left.getStudentGrants());
        cents("next budget revenue", rightBudget.getTotalRevenue(), leftBudget.getTotalRevenue());
        cents("next budget expenses", rightBudget.getTotalExpenses(), leftBudget.getTotalExpenses());
        cents("next budget balance", rightBudget.getBalance(), leftBudget.getBalance());
        cents("next treasury closing cash", reformed.getTreasuryClosing(), plain.getTreasuryClosing());
        cents("next household spending", rightHomes.getSpending(), leftHomes.getSpending());
        for (int row = 0; row < leftHomes.getRowCount(); row++) {
            String name = "next household row " + row + " ";
            cents(name + "rent", rightHomes.getRowRent(row), leftHomes.getRowRent(row));
            cents(name + "shopping", rightHomes.getRowShopping(row), leftHomes.getRowShopping(row));
            cents(name + "fares", rightHomes.getRowFares(row), leftHomes.getRowFares(row));
            cents(name + "fuel", rightHomes.getRowFuel(row), leftHomes.getRowFuel(row));
            cents(name + "home fuel", rightHomes.getRowHomeFuel(row), leftHomes.getRowHomeFuel(row));
            cents(name + "parking", rightHomes.getRowParking(row), leftHomes.getRowParking(row));
            cents(name + "power", rightHomes.getRowPower(row), leftHomes.getRowPower(row));
            cents(name + "contributions", rightHomes.getRowContributions(row), leftHomes.getRowContributions(row));
            cents(name + "health premium", rightHomes.getRowHealthPremiums(row), leftHomes.getRowHealthPremiums(row));
            cents(name + "EI premium", rightHomes.getRowEiPremiums(row), leftHomes.getRowEiPremiums(row));
            cents(name + "healthcare", rightHomes.getRowHealthcare(row), leftHomes.getRowHealthcare(row));
            cents(name + "tuition", rightHomes.getRowTuition(row), leftHomes.getRowTuition(row));
            cents(name + "interest", rightHomes.getRowInterest(row), leftHomes.getRowInterest(row));
            cents(name + "account fees", rightHomes.getRowAccountFees(row), leftHomes.getRowAccountFees(row));
        }
        if (DenominationCheck.fails == failuresBefore)
            DenominationCheck.out.println("   next transit, treasury and every household bill agree to the cent");
    }

    private static boolean staffedStudents(Game city) {
        return city.getEducation().getEnrolled(EducationType.UNIVERSITY) > 0
                && city.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT) > 0;
    }

    @SuppressWarnings("unchecked")
    private void salvage(Game city) throws ReflectiveOperationException {
        Field field = Game.class.getDeclaredField("salvageThisMonth");
        field.setAccessible(true);
        Supplier<List<Game.Salvage>> entries = () -> (List<Game.Salvage>) read(field, city);
        Game.Salvage sale = new Game.Salvage(Sectors.RETAIL, "House", 3, 19, 29, 31, 7, false);
        int index = entries.get().size();
        entries.get().add(sale);
        Supplier<Game.Salvage> after = () -> entries.get().get(index);
        samples.add(new Sample("Game.salvageThisMonth.price", () -> after.get().price(), sale.price(), Unit.MONEY));
        samples.add(new Sample("Game.salvageThisMonth.paid", () -> after.get().paid(), sale.paid(), Unit.MONEY));
        samples.add(new Sample("Game.salvageThisMonth.units", () -> after.get().units(), sale.units(), Unit.UNCHANGED));
        samples.add(new Sample("Game.salvageThisMonth.unitsBought", () -> after.get().unitsBought(), sale.unitsBought(), Unit.UNCHANGED));
    }

    private static double number(Object value) {
        return value instanceof Double number ? number : Double.NaN;
    }

    private static Object read(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(field.toString(), e);
        }
    }

    private static void write(Field field, Object owner, Object value) {
        try {
            field.set(owner, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(field.toString(), e);
        }
    }
}
