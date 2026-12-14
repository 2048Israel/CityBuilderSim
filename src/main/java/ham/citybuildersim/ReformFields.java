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

    enum Unit { MONEY, UNCHANGED, LOG_RATE, INACTIVE }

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
        // The market republishes the same inputs after the reform. Strike
        // them once from the populated city before taking the measurements.
        city.publishDebtMarket();
        fields.samples.replaceAll(s -> new Sample(s.name(), s.after(), s.after().getAsDouble(), s.unit()));

        DenominationCheck.assertTrue("the populated city's 100-to-1 reform goes through",
                DenominationCheck.force(city, FACTOR));
        fields.verify();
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
        if (field.getName().equals("licenceFees") && owner instanceof Game city) {
            // The live licence table is immutable and its keys are building ids.
            var id = city.getBuildingManager().getTemplateByName("House").getId();
            var fees = new LinkedHashMap<>(get.get());
            fees.putIfAbsent(id, 0.0);
            fees.replaceAll((key, value) -> nonzero(number(value), Unit.MONEY));
            write(field, owner, Map.copyOf(fees));
        } else if (get.get().isEmpty()) {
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
                sample(entry, () -> number(get.get().get(key)), v -> get.get().put(key, v), units.common());
            } else {
                inspectArray(entry, () -> get.get().get(key), units);
            }
        }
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
                // Material units, hours of work, tonnes, water rights, mortality and commute/head counts.
                names(result, Unit.UNCHANGED, "receiptMaterials constructionShedPoints salvageUsedThisMonth "
                        + "bankedClearedAtLoad preparationPointsBilled runWorksPointsBilled bitumenTonnes freshRights "
                        + "lastOrphanDeaths lastUnhousedDeaths lastAdultMortality monthlyMaterialImports "
                        + "carriedCarOwnership carriedCaptiveShare carriedOccupiedHomes "
                        + "carriedRentWeight carriedStudioWeight carriedFamilyWeight");
                // Fill fractions, changes measured against the US dollar, and foreign land ledgers.
                names(result, Unit.UNCHANGED, "researchFill worldRiskOffMoves landBoughtKm2 landBoughtUsd");
                // Working values confined to an order, the load/rebuild, or the audit of an already closed press.
                names(result, Unit.INACTIVE, "proceedsUnder siteDrawBillable loadedGovernmentMonth "
                        + "carriedTransitBill carriedTransitFares carriedTransitFareDial carriedFuel carriedFuelMonth "
                        + "carriedHomeFuelSale postAuditDrift postAuditDriftWorst");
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
                        + "atTableByTier riderWeight driverWeight carePaid");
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
