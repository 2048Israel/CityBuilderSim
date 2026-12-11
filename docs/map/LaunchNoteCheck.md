# LaunchNoteCheck.java - 459 lines · 23 methods · 3 constants · harnesses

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
>   6. The timeout is the dial: the connection's, and a site that never answers.
>   7. No harness reaches the site: the address is the brief's, the override package-private, and every
>      post this run made went to the loopback server.
>   8. The exe's runtime can make the post: its modules carry the handshake's curves.
>   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
> 
> WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.

**Uses:** [LaunchNote](LaunchNote.md) (31), [Feedback](Feedback.md) (30), [LaunchNoteBench](LaunchNoteBench.md) (17), [GameVersion](GameVersion.md) (4), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (2), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 109 | · 1 |
| 122 | · 2 |
| 164 | · 3 |
| 197 | · 4 |
| 258 | · 5 |
| 287 | · 6 |
| 303 | · 7 |
| 318 | · 8 |
| 335 | · 9 |
| 358 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `LaunchNoteCheck.out` | `System.out` |  |
| 65 | `LaunchNoteCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the note must fit (FinancesPanelCheck's). |
| 68 | `LaunchNoteCheck.HOLD_MS` | `1_500` | How long the faked site holds its answer while the harness reads the screen's thread (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 61 | `static volatile long answeredAt` | When 6's silent site's send was answered (System.nanoTime). |
| 360 | `static int used` |  |
| 394 | `final HttpServer server` |  |
| 395 | `final List<Request> got` |  |
| 396 | `final AtomicInteger elsewhereHits` |  |
| 397 | `volatile int code` |  |
| 398 | `volatile String answer` |  |
| 399 | `volatile long holdMs` |  |
| 400 | `volatile URI location` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 404 | **type** `public class LaunchNoteCheck` | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. |
| 70 | 38 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 109-121)

| line | len | member | says |
|---:|---:|---|---|
| 111 | 10 | `static void switchAndWho() throws Exception` |  |

### 2 (lines 122-163)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 39 | `static void noteAtLaunch() throws Exception` |  |

### 3 (lines 164-196)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 30 | `static void box() throws Exception` |  |

### 4 (lines 197-257)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 58 | `static void sends(Fake site) throws Exception` |  |

### 5 (lines 258-286)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 26 | `static void otherAnswers(Fake site) throws Exception` |  |

### 6 (lines 287-302)

| line | len | member | says |
|---:|---:|---|---|
| 289 | 13 | `static void timeout(CompletableFuture<Feedback.Answer> hung, long began, Fake silent) throws Exception` |  |

### 7 (lines 303-317)

| line | len | member | says |
|---:|---:|---|---|
| 305 | 12 | `static void nothingReachesTheSite(Fake site, Fake silent) throws Exception` |  |

### 8 (lines 318-334)

| line | len | member | says |
|---:|---:|---|---|
| 320 | 14 | `static void exeRuntime() throws Exception` |  |

### 9 (lines 335-357)

| line | len | member | says |
|---:|---:|---|---|
| 337 | 20 | `static void inACity() throws Exception` |  |

### the fixtures (lines 358-459)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 8 | `static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception` |  |
| 372 | 5 | `static URI closedPort() throws IOException` | A loopback port nothing listens on. |
| 378 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 385 | 67 | **type** `static final class Fake implements AutoCloseable` | The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. |
| 387 | 6 | **type** `record Request(String method, String path, Map<String, List<String>> headers, String body)` _(in LaunchNoteCheck.Fake)_ |  |
| 388 | 4 | `String header(String name)` _(in LaunchNoteCheck.Fake.Request)_ |  |
| 402 | 14 | `Fake() throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 417 | 1 | `URI uri()` _(in LaunchNoteCheck.Fake)_ |  |
| 419 | 1 | `URI elsewhere()` _(in LaunchNoteCheck.Fake)_ |  |
| 421 | 5 | `void answer(int code, String answer, long holdMs)` _(in LaunchNoteCheck.Fake)_ |  |
| 427 | 15 | `private void feedback(HttpExchange ex) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 443 | 6 | `private static void reply(HttpExchange ex, int code, String answer) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 450 | 1 | `public void close()` _(in LaunchNoteCheck.Fake)_ |  |
| 453 | 1 | `static void check(String label, boolean ok)` |  |
| 455 | 4 | `static void check(String label, boolean ok, String detail)` |  |

