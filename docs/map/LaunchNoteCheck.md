# LaunchNoteCheck.java - 471 lines · 24 methods · 5 constants · harnesses

`ham/citybuildersim/LaunchNoteCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the
> site faked by a loopback server.
> 
> What it has to prove:
>   1. The switch is one static final, and the note shows only with it on, for a player's launch.
>   2. A window made as a player's launch makes it opens on the note, which says the five points in
>      their words and fits at 1536 x 864 and 1920 x 1080; OK goes to the main menu. A window made as
>      every bench makes it opens on the main menu, so the note holds no bench.
>   3. Send feedback's box: from the note and the menu, what goes said, the limits held, the words kept.
>   4. A send, through the box, to a faked site: a 200 that says stored clears the box and thanks; a 429,
>      a 500 and a refused connection keep the words and say so; the body is exactly its four fields and
>      the two headers; the screen's thread is free while it waits, and the post is never made on it.
>   5. The site's other answers: not live (404, 405), not stored, not JSON, a redirect (not followed).
>   6. The timeout is the dial: the connection's; a site that says stored a little inside it is heard, one past it is not.
>   7. No harness reaches the site: the address is the brief's, the override package-private, and every
>      post this run made went to the loopback server.
>   8. The exe's runtime can make the post: its modules carry the handshake's curves.
>   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
> 
> WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.

**Uses:** [Feedback](Feedback.md) (34), [LaunchNote](LaunchNote.md) (32), [LaunchNoteBench](LaunchNoteBench.md) (17), [GameVersion](GameVersion.md) (4), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (2), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 111 | · 1 |
| 124 | · 2 |
| 166 | · 3 |
| 199 | · 4 |
| 260 | · 5 |
| 289 | · 6 |
| 315 | · 7 |
| 330 | · 8 |
| 347 | · 9 |
| 370 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 60 | `LaunchNoteCheck.out` | `System.out` |  |
| 63 | `LaunchNoteCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the note must fit (FinancesPanelCheck's). |
| 66 | `LaunchNoteCheck.HOLD_MS` | `1_500` | How long the faked site holds its answer while the harness reads the screen's thread (ms). |
| 69 | `LaunchNoteCheck.INSIDE_DIAL` | `2_000` | How far inside the dial 6's slow site answers (ms): heard, so the wait is not shorter than the dial. |
| 72 | `LaunchNoteCheck.PAST_DIAL` | `5_000` | How far past the dial 6's silent site answers (ms): not heard, so the wait is not longer. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 372 | `static int used` |  |
| 406 | `final HttpServer server` |  |
| 407 | `final List<Request> got` |  |
| 408 | `final AtomicInteger elsewhereHits` |  |
| 409 | `volatile int code` |  |
| 410 | `volatile String answer` |  |
| 411 | `volatile long holdMs` |  |
| 412 | `volatile URI location` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 416 | **type** `public class LaunchNoteCheck` | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. |
| 74 | 36 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 111-123)

| line | len | member | says |
|---:|---:|---|---|
| 113 | 10 | `static void switchAndWho() throws Exception` |  |

### 2 (lines 124-165)

| line | len | member | says |
|---:|---:|---|---|
| 126 | 39 | `static void noteAtLaunch() throws Exception` |  |

### 3 (lines 166-198)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 30 | `static void box() throws Exception` |  |

### 4 (lines 199-259)

| line | len | member | says |
|---:|---:|---|---|
| 201 | 58 | `static void sends(Fake site) throws Exception` |  |

### 5 (lines 260-288)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 26 | `static void otherAnswers(Fake site) throws Exception` |  |

### 6 (lines 289-314)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 7 | `static CompletableFuture<Feedback.Answer> posted(Fake to, String words) throws InterruptedException` | A send to that site begun, its answer to come: the pointer stays on it until the site has the post. |
| 300 | 14 | `static void timeout(CompletableFuture<Feedback.Answer> past, CompletableFuture<Feedback.Answer> inside, Fake silent, Fake slow)...` |  |

### 7 (lines 315-329)

| line | len | member | says |
|---:|---:|---|---|
| 317 | 12 | `static void nothingReachesTheSite(Fake site, Fake silent, Fake slow) throws Exception` |  |

### 8 (lines 330-346)

| line | len | member | says |
|---:|---:|---|---|
| 332 | 14 | `static void exeRuntime() throws Exception` |  |

### 9 (lines 347-369)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 20 | `static void inACity() throws Exception` |  |

### the fixtures (lines 370-471)

| line | len | member | says |
|---:|---:|---|---|
| 374 | 8 | `static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception` |  |
| 384 | 5 | `static URI closedPort() throws IOException` | A loopback port nothing listens on. |
| 390 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 397 | 67 | **type** `static final class Fake implements AutoCloseable` | The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. |
| 399 | 6 | **type** `record Request(String method, String path, Map<String, List<String>> headers, String body)` _(in LaunchNoteCheck.Fake)_ |  |
| 400 | 4 | `String header(String name)` _(in LaunchNoteCheck.Fake.Request)_ |  |
| 414 | 14 | `Fake() throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 429 | 1 | `URI uri()` _(in LaunchNoteCheck.Fake)_ |  |
| 431 | 1 | `URI elsewhere()` _(in LaunchNoteCheck.Fake)_ |  |
| 433 | 5 | `void answer(int code, String answer, long holdMs)` _(in LaunchNoteCheck.Fake)_ |  |
| 439 | 15 | `private void feedback(HttpExchange ex) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 455 | 6 | `private static void reply(HttpExchange ex, int code, String answer) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 462 | 1 | `public void close()` _(in LaunchNoteCheck.Fake)_ |  |
| 465 | 1 | `static void check(String label, boolean ok)` |  |
| 467 | 4 | `static void check(String label, boolean ok, String detail)` |  |

