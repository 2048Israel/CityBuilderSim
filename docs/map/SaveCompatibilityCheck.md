# SaveCompatibilityCheck.java - 1,313 lines · 50 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (54), [Game](Game.md) (52), [SaveConversions](SaveConversions.md) (38), [Currency](Currency.md) (24), [GameVersion](GameVersion.md) (13), [SaveHeader](SaveHeader.md) (11), [CityMap](CityMap.md) (7), [SaveWriter](SaveWriter.md) (6), [HousingRecipe](HousingRecipe.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (3), [LongPlaytest](LongPlaytest.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [HistorySave](HistorySave.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 38 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private static int fails` |  |
| 34 | `private static boolean oldHeadersAvoidFullConversion` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 1282 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 40 | 1 | `private SaveCompatibilityCheck()` |  |
| 42 | 4 | `private static void check(String label, boolean passed)` |  |
| 47 | 7 | `public static void main(String[] args) throws Exception` |  |
| 56 | 15 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 72 | 164 | `private static void rawChainChecks() throws Exception` |  |
| 238 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 260 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 266 | 94 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 361 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 370 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 376 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 387 | 51 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 439 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 445 | 68 | `private static void nativeFixtures() throws Exception` |  |
| 515 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 570 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 578 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 635 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 643 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 648 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 649 | 12 | `private static JsonObject stackState(Game city)` |  |
| 663 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 706 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 715 | 108 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 825 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 885 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 950 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 954 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 962 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 967 | 7 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 976 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 1013 | 45 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 1060 | 51 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 1113 | 69 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 1183 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 1199 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 1216 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 1221 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 1226 | 6 | `private static boolean audited(Game city)` |  |
| 1234 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 1246 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 1273 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 1289 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 1292 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 1295 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 1298 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 1301 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 1302 | 1 | **type** `private interface Action<T>` |  |
| 1302 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 1303 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 1309 | 1 | **type** `private interface Run` |  |
| 1309 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 1310 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

