# SaveCompatibilityCheck.java - 378 lines · 20 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [SaveConversions](SaveConversions.md) (19), [GameFiles](GameFiles.md) (15), [Game](Game.md) (11), [GameVersion](GameVersion.md) (7), [Currency](Currency.md) (3), [SaveWriter](SaveWriter.md) (3), [LongPlaytest](LongPlaytest.md) (2), [SaveHeader](SaveHeader.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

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
| 28 | 351 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 35 | 1 | `private SaveCompatibilityCheck()` |  |
| 37 | 4 | `private static void check(String label, boolean passed)` |  |
| 42 | 7 | `public static void main(String[] args) throws Exception` |  |
| 51 | 14 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 66 | 165 | `private static void rawChainChecks() throws Exception` |  |
| 232 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 238 | 52 | `private static void nativeFixtures() throws Exception` |  |
| 291 | 6 | `private static boolean audited(Game city)` |  |
| 299 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 311 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 338 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 354 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 357 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 360 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 363 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 366 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 367 | 1 | **type** `private interface Action<T>` |  |
| 367 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 368 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 374 | 1 | **type** `private interface Run` |  |
| 374 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 375 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

