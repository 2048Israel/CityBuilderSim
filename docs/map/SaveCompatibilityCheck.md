# SaveCompatibilityCheck.java - 316 lines · 20 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> SaveFileCheck calls checks(); --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [SaveConversions](SaveConversions.md) (16), [GameFiles](GameFiles.md) (14), [Game](Game.md) (11), [GameVersion](GameVersion.md) (7), [SaveWriter](SaveWriter.md) (3), [LongPlaytest](LongPlaytest.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

**Used by (1):** [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 33 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `private static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 28 | 289 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 35 | 1 | `private SaveCompatibilityCheck()` |  |
| 37 | 4 | `private static void check(String label, boolean passed)` |  |
| 42 | 7 | `public static void main(String[] args) throws Exception` |  |
| 51 | 14 | `static boolean checks()` | Called by the existing save harness, so adding conversion checks adds no suite registry entry. |
| 66 | 103 | `private static void rawChainChecks() throws Exception` |  |
| 170 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 176 | 52 | `private static void nativeFixtures() throws Exception` |  |
| 229 | 6 | `private static boolean audited(Game city)` |  |
| 237 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 249 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 276 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 292 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 295 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 298 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 301 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 304 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 305 | 1 | **type** `private interface Action<T>` |  |
| 305 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 306 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 312 | 1 | **type** `private interface Run` |  |
| 312 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 313 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

