# SaveCompatibilityCheck.java - 931 lines · 40 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [Game](Game.md) (35), [GameFiles](GameFiles.md) (32), [SaveConversions](SaveConversions.md) (24), [Currency](Currency.md) (24), [GameVersion](GameVersion.md) (12), [SaveHeader](SaveHeader.md) (6), [HousingRecipe](HousingRecipe.md) (4), [SaveWriter](SaveWriter.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [LongPlaytest](LongPlaytest.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [HistorySave](HistorySave.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 37 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 900 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 39 | 1 | `private SaveCompatibilityCheck()` |  |
| 41 | 4 | `private static void check(String label, boolean passed)` |  |
| 46 | 7 | `public static void main(String[] args) throws Exception` |  |
| 55 | 15 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 71 | 165 | `private static void rawChainChecks() throws Exception` |  |
| 237 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 243 | 66 | `private static void nativeFixtures() throws Exception` |  |
| 311 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 366 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 374 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 431 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 439 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 444 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 445 | 12 | `private static JsonObject stackState(Game city)` |  |
| 459 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 502 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 511 | 108 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 621 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 681 | 25 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 707 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 711 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 719 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 724 | 7 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 733 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 770 | 45 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 817 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 834 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 839 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 844 | 6 | `private static boolean audited(Game city)` |  |
| 852 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 864 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 891 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 907 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 910 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 913 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 916 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 919 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 920 | 1 | **type** `private interface Action<T>` |  |
| 920 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 921 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 927 | 1 | **type** `private interface Run` |  |
| 927 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 928 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

