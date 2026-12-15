# ReformFields.java - 719 lines · 35 methods · 3 constants · model

`ham/citybuildersim/ReformFields.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Reads denomination-sensitive fields from the live model for DenominationCheck.
> Empty money slots get values so an omitted scaling operation can fail on its own.

**Uses:** [DenominationCheck](DenominationCheck.md) (24), [Game](Game.md) (20), [PowerDispatch](PowerDispatch.md) (7), [TaxPolicy](TaxPolicy.md) (6), [ForeignAccounts](ForeignAccounts.md) (5), [Household](Household.md) (5), [UtilitiesHandler](UtilitiesHandler.md) (5), [Equity](Equity.md) (5), [AutoBuilder](AutoBuilder.md) (5), [HomeMarket](HomeMarket.md) (5), [Sectors](Sectors.md) (4), [Sector](Sector.md) (4), [Good](Good.md) (3), [EconomyManager](EconomyManager.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [EducationType](EducationType.md) (2), [GoldStandardCheck](GoldStandardCheck.md) (1), [GoldPrice](GoldPrice.md) (1), [CorporateBond](CorporateBond.md) (1), [Rollover](Rollover.md) (1), [HomePower](HomePower.md) (1), [AuctionTally](AuctionTally.md) (1), [Auction](Auction.md) (1), [MoneyAudit](MoneyAudit.md) (1), [GameFiles](GameFiles.md) (1), [PriceLevel](PriceLevel.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [NationalAccounts](NationalAccounts.md) (1)... and 1 more

**Used by (1):** [DenominationCheck](DenominationCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 24 | `ReformFields.Unit.MONEY` |  |
| 24 | `ReformFields.Unit.UNCHANGED` |  |
| 24 | `ReformFields.Unit.LOG_RATE` |  |
| 24 | `ReformFields.Unit.UNIT_FACTOR` |  |
| 24 | `ReformFields.Unit.INACTIVE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `ReformFields.FACTOR` | `100` |  |
| 22 | `ReformFields.FIELD_TOLERANCE` | `1e-5` |  |
| 32 | `ReformFields.MONEY` | `new Units(Unit.MONEY)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private final List<Sample> samples` |  |
| 34 | `private int sentinelCount` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 700 | **type** `final class ReformFields` | Reads denomination-sensitive fields from the live model for DenominationCheck. |
| 24 | 1 | **type** `enum Unit` |  |
| 26 | 5 | **type** `record Units(Unit common, int size, Map<Integer, Unit> slots)` |  |
| 27 | 1 | `Units(Unit common)` _(in ReformFields.Units)_ |  |
| 29 | 1 | `Unit at(int index)` _(in ReformFields.Units)_ |  |
| 36 | 1 | **type** `private record Sample(String name, DoubleSupplier after, double before, Unit unit)` |  |
| 38 | 35 | `static void city(Game city) throws ReflectiveOperationException` |  |
| 74 | 26 | `private void ledgers(Game city) throws ReflectiveOperationException` |  |
| 101 | 23 | `private void civicBooks(Game city) throws ReflectiveOperationException` |  |
| 125 | 28 | `private void autoBuilder(Game city) throws ReflectiveOperationException` |  |
| 154 | 7 | `private void household(Household household, int bond) throws ReflectiveOperationException` |  |
| 162 | 18 | `private void auction(AuctionTally tally) throws ReflectiveOperationException` |  |
| 181 | 21 | `private void power(UtilitiesHandler utilities) throws ReflectiveOperationException` |  |
| 203 | 19 | `private void powerRow(UtilitiesHandler utilities, int index)` |  |
| 223 | 3 | `private void observe(String name, DoubleSupplier get, Unit unit)` |  |
| 227 | 3 | `private void seedMoneyEntry(Object owner, String name, Object key) throws ReflectiveOperationException` |  |
| 232 | 5 | `private static void seedMoneyEntry(Object owner, Class<?> type, String name, Object key) throws ReflectiveOperationException` |  |
| 238 | 5 | `private static Field declaredField(Class<?> type, String name) throws NoSuchFieldException` |  |
| 244 | 3 | `void inspect(Object owner) throws ReflectiveOperationException` |  |
| 248 | 37 | `void inspect(Object owner, Class<?> type, String name, Map<String, Units> exceptions) throws ReflectiveOperationException` |  |
| 286 | 8 | `private static Class<?> itemType(Field field)` |  |
| 296 | 33 | `private void inspectMap(Object owner, Field field, String path, Units units, Class<?> item)` |  |
| 330 | 4 | `private static Unit homeFlowUnit(String key)` |  |
| 336 | 16 | `private void inspectList(Object owner, Field field, String path, Units units, Class<?> item)` |  |
| 353 | 18 | `private void inspectArray(String name, Supplier<Object> get, Units units)` |  |
| 372 | 4 | `private static void assertSize(String name, int length, Units units)` |  |
| 377 | 6 | `void sample(String name, DoubleSupplier get, DoubleConsumer set, Unit unit)` |  |
| 384 | 4 | `double nonzero(double current, Unit unit)` |  |
| 389 | 17 | `void verify()` |  |
| 407 | 4 | `static void cents(String label, double actual, double plain)` |  |
| 412 | 4 | `private static void fail(String label, double actual, double expected)` |  |
| 417 | 175 | `private static Map<String, Units> units(Class<?> type)` |  |
| 593 | 3 | `private static void names(Map<String, Units> rules, Unit unit, String names)` |  |
| 597 | 82 | `static void nextBills(Game busTown)` |  |
| 680 | 4 | `private static boolean staffedStudents(Game city)` |  |
| 686 | 13 | `private void salvage(Game city) throws ReflectiveOperationException` |  |
| 700 | 3 | `private static double number(Object value)` |  |
| 704 | 7 | `private static Object read(Field field, Object owner)` |  |
| 712 | 7 | `private static void write(Field field, Object owner, Object value)` |  |

