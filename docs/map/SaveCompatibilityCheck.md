# SaveCompatibilityCheck.java - 448 lines · 24 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [SaveConversions](SaveConversions.md) (20), [GameFiles](GameFiles.md) (16), [Game](Game.md) (14), [GameVersion](GameVersion.md) (9), [Currency](Currency.md) (6), [SaveWriter](SaveWriter.md) (3), [LongPlaytest](LongPlaytest.md) (2), [SaveHeader](SaveHeader.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 36 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `private static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 31 | 418 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 38 | 1 | `private SaveCompatibilityCheck()` |  |
| 40 | 4 | `private static void check(String label, boolean passed)` |  |
| 45 | 7 | `public static void main(String[] args) throws Exception` |  |
| 54 | 14 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 69 | 165 | `private static void rawChainChecks() throws Exception` |  |
| 235 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 241 | 54 | `private static void nativeFixtures() throws Exception` |  |
| 297 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 334 | 16 | `private static void withUnreadableMap(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 351 | 4 | `private static void requireMapReadFailure(Path path) throws IOException` |  |
| 356 | 4 | `private static boolean mapReadFails(Path path)` |  |
| 361 | 6 | `private static boolean audited(Game city)` |  |
| 369 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 381 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 408 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 424 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 427 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 430 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 433 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 436 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 437 | 1 | **type** `private interface Action<T>` |  |
| 437 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 438 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 444 | 1 | **type** `private interface Run` |  |
| 444 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 445 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

