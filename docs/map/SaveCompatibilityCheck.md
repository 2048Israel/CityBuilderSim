# SaveCompatibilityCheck.java - 1,614 lines · 55 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (77), [Game](Game.md) (72), [SaveConversions](SaveConversions.md) (43), [Currency](Currency.md) (24), [GameVersion](GameVersion.md) (14), [SaveWriter](SaveWriter.md) (13), [CityMap](CityMap.md) (12), [SaveHeader](SaveHeader.md) (11), [HousingRecipe](HousingRecipe.md) (4), [LongPlaytest](LongPlaytest.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [HistorySave](HistorySave.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [Founding](Founding.md) (1), [LandParcel](LandParcel.md) (1), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 41 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private static int fails` |  |
| 37 | `private static boolean oldHeadersAvoidFullConversion` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 35 | 1580 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 43 | 1 | `private SaveCompatibilityCheck()` |  |
| 45 | 4 | `private static void check(String label, boolean passed)` |  |
| 50 | 7 | `public static void main(String[] args) throws Exception` |  |
| 59 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 76 | 166 | `private static void rawChainChecks() throws Exception` |  |
| 244 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 266 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 272 | 111 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 385 | 78 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 465 | 87 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 553 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 559 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 569 | 72 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 642 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 651 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 657 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 668 | 51 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 720 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 726 | 68 | `private static void nativeFixtures() throws Exception` |  |
| 796 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 851 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 859 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 916 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 924 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 929 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 930 | 12 | `private static JsonObject stackState(Game city)` |  |
| 944 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 987 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 996 | 108 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 1106 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 1166 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 1231 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 1235 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 1243 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 1248 | 7 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 1257 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 1294 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 1346 | 51 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 1399 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 1484 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 1500 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 1517 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 1522 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 1527 | 6 | `private static boolean audited(Game city)` |  |
| 1535 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 1547 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 1574 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 1590 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 1593 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 1596 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 1599 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 1602 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 1603 | 1 | **type** `private interface Action<T>` |  |
| 1603 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 1604 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 1610 | 1 | **type** `private interface Run` |  |
| 1610 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 1611 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

