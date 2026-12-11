# LaunchNoteCheck.java - 590 lines · 28 methods · 6 constants · harnesses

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
>      the two headers; the screen's thread is free while it waits, and the post is never made on it;
>      while it sends the words cannot be changed, and a stored answer clears only what was sent.
>   5. The site's other answers: not live (404, 405), not stored, not JSON, a redirect (not followed).
>   6. The timeout is the dial: the connection's; a site that says stored a little inside it is heard, one past it is
>      not, nor one still answering at it (the dial cuts the post); the box is told only once its post has ended,
>      and every ending, an Error too, is told.
>   7. No harness reaches the site: the address is the brief's, the override package-private, every post this run
>      made went to this machine and was had by the loopback servers, and outside a player's game (which only
>      CityBuilderSim.main marks) a send with the override cleared is refused before any connection.
>   8. The exe's runtime can make the post: its modules carry the handshake's curves.
>   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
>  10. A recorded city's input log keeps no key pressed in the box, and keeps the menu's.
> 
> WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.

**Uses:** [Feedback](Feedback.md) (47), [LaunchNote](LaunchNote.md) (33), [LaunchNoteBench](LaunchNoteBench.md) (18), [GameVersion](GameVersion.md) (4), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (2), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 121 | · 1 |
| 134 | · 2 |
| 176 | · 3 |
| 209 | · 4 |
| 298 | · 5 |
| 327 | · 6 |
| 372 | · 7 |
| 406 | · 8 |
| 423 | · 9 |
| 447 | · 10 |
| 468 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `LaunchNoteCheck.out` | `System.out` |  |
| 70 | `LaunchNoteCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the note must fit (FinancesPanelCheck's). |
| 73 | `LaunchNoteCheck.HOLD_MS` | `1_500` | How long the faked site holds its answer while the harness reads the screen's thread (ms). |
| 76 | `LaunchNoteCheck.INSIDE_DIAL` | `2_000` | How far inside the dial 6's slow site answers (ms): heard, so the wait is not shorter than the dial. |
| 79 | `LaunchNoteCheck.PAST_DIAL` | `5_000` | How far past the dial 6's silent site answers (ms): not heard, so the wait is not longer. |
| 450 | `LaunchNoteCheck.IN_THE_BOX` | `"fury", BEFORE = "hjk", AFTER = "gnm"` | The letters the box gets, none of them the window's keys, and the menu's before and after it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `static int fails` |  |
| 470 | `static int used` |  |
| 504 | `final HttpServer server` |  |
| 505 | `final List<Request> got` |  |
| 506 | `final AtomicInteger elsewhereHits` |  |
| 507 | `volatile int code` |  |
| 508 | `volatile String answer` |  |
| 509 | `volatile long holdMs` |  |
| 511 | `volatile long trickleMs` | When over 0, the answer is written a byte at a time across so many ms after the hold, each byte flushed. |
| 512 | `volatile URI location` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 528 | **type** `public class LaunchNoteCheck` | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. |
| 81 | 39 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 121-133)

| line | len | member | says |
|---:|---:|---|---|
| 123 | 10 | `static void switchAndWho() throws Exception` |  |

### 2 (lines 134-175)

| line | len | member | says |
|---:|---:|---|---|
| 136 | 39 | `static void noteAtLaunch() throws Exception` |  |

### 3 (lines 176-208)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 30 | `static void box() throws Exception` |  |

### 4 (lines 209-297)

| line | len | member | says |
|---:|---:|---|---|
| 211 | 86 | `static void sends(Fake site) throws Exception` |  |

### 5 (lines 298-326)

| line | len | member | says |
|---:|---:|---|---|
| 300 | 26 | `static void otherAnswers(Fake site) throws Exception` |  |

### 6 (lines 327-371)

| line | len | member | says |
|---:|---:|---|---|
| 330 | 4 | **type** `record Sent(Feedback.Post post, CompletableFuture<Feedback.Answer> answer, CompletableFuture<Boolean> ended...` | A post begun through sendLater's own path, its answer to come, and whether the post had ended when the answer was told. |
| 331 | 1 | `Feedback.Answer get() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 332 | 1 | `boolean ended() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 336 | 12 | `static Sent posted(Fake to, String words) throws InterruptedException` | A send to that site begun, its answer to come: the pointer stays on it until the site has the post. |
| 349 | 22 | `static void timeout(Sent past, Sent inside, Sent slowly, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 7 (lines 372-405)

| line | len | member | says |
|---:|---:|---|---|
| 374 | 31 | `static void nothingReachesTheSite(Fake site, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 8 (lines 406-422)

| line | len | member | says |
|---:|---:|---|---|
| 408 | 14 | `static void exeRuntime() throws Exception` |  |

### 9 (lines 423-446)

| line | len | member | says |
|---:|---:|---|---|
| 425 | 21 | `static void inACity() throws Exception` |  |

### 10 (lines 447-467)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 15 | `static void inputLog(LaunchNoteBench b) throws Exception` |  |

### the fixtures (lines 468-590)

| line | len | member | says |
|---:|---:|---|---|
| 472 | 8 | `static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception` |  |
| 482 | 5 | `static URI closedPort() throws IOException` | A loopback port nothing listens on. |
| 488 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 495 | 88 | **type** `static final class Fake implements AutoCloseable` | The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. |
| 497 | 6 | **type** `record Request(String method, String path, Map<String, List<String>> headers, String body)` _(in LaunchNoteCheck.Fake)_ |  |
| 498 | 4 | `String header(String name)` _(in LaunchNoteCheck.Fake.Request)_ |  |
| 514 | 14 | `Fake() throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 529 | 1 | `URI uri()` _(in LaunchNoteCheck.Fake)_ |  |
| 531 | 1 | `URI elsewhere()` _(in LaunchNoteCheck.Fake)_ |  |
| 533 | 5 | `void answer(int code, String answer, long holdMs)` _(in LaunchNoteCheck.Fake)_ |  |
| 539 | 16 | `private void feedback(HttpExchange ex) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 556 | 17 | `private static void trickled(HttpExchange ex, int code, String answer, long overMs) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 574 | 6 | `private static void reply(HttpExchange ex, int code, String answer) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 581 | 1 | `public void close()` _(in LaunchNoteCheck.Fake)_ |  |
| 584 | 1 | `static void check(String label, boolean ok)` |  |
| 586 | 4 | `static void check(String label, boolean ok, String detail)` |  |

