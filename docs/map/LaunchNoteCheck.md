# LaunchNoteCheck.java - 655 lines · 28 methods · 7 constants · harnesses

`ham/citybuildersim/LaunchNoteCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the
> site faked by a loopback server.
> 
> What it has to prove:
>   1. The switch is one static final, and the note shows only with it on, for a player's launch.
>   2. A window made as a player's launch makes it opens on the note, which says the six points in
>      their words (LN2: the paid release in late January 2027, the demo stopping at 1950 after it, and
>      "Until then" straight after them; no paragraph says March) and fits at 1536 x 864 and 1920 x 1080; OK goes to the main menu. A window made as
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
>      CityBuilderSim.main marks, and no source runs in-process) a send aimed off this machine is refused before any
>      connection: aimed at feedback.invalid, which never resolves, so a broken rule fails and nothing leaves.
>   8. The exe's runtime can make the post: its modules carry the handshake's curves.
>   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
>  10. A recorded city's input log keeps no key pressed in the box, and keeps the menu's.
> 
> WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.

**Uses:** [Feedback](Feedback.md) (48), [LaunchNote](LaunchNote.md) (34), [LaunchNoteBench](LaunchNoteBench.md) (21), [GameVersion](GameVersion.md) (4), [Notice](Notice.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (2), [FirstHour](FirstHour.md) (1), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 130 | · 1 |
| 143 | · 2 |
| 193 | · 3 |
| 226 | · 4 |
| 315 | · 5 |
| 344 | · 6 |
| 389 | · 7 |
| 428 | · 8 |
| 445 | · 9 |
| 512 | · 10 |
| 533 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 69 | `LaunchNoteCheck.out` | `System.out` |  |
| 72 | `LaunchNoteCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the note must fit (FinancesPanelCheck's). |
| 75 | `LaunchNoteCheck.HOLD_MS` | `1_500` | How long the faked site holds its answer while the harness reads the screen's thread (ms). |
| 78 | `LaunchNoteCheck.INSIDE_DIAL` | `2_000` | How far inside the dial 6's slow site answers (ms): heard, so the wait is not shorter than the dial. |
| 81 | `LaunchNoteCheck.PAST_DIAL` | `5_000` | How far past the dial 6's silent site answers (ms): not heard, so the wait is not longer. |
| 88 | `LaunchNoteCheck.NOWHERE` | `URI.create("http://feedback.invalid/api/feedback")` | Where 4's and 7's proofs of the machine rule aim: off this machine, and a name that never resolves (RFC 2606), so a broken rule fails there on DNS and nothing leaves (REV-LN1 r2: aimed at the live address, a broken ru... |
| 515 | `LaunchNoteCheck.IN_THE_BOX` | `"fury", BEFORE = "hjk", AFTER = "gnm"` | The letters the box gets, none of them the window's keys, and the menu's before and after it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `static int fails` |  |
| 535 | `static int used` |  |
| 569 | `final HttpServer server` |  |
| 570 | `final List<Request> got` |  |
| 571 | `final AtomicInteger elsewhereHits` |  |
| 572 | `volatile int code` |  |
| 573 | `volatile String answer` |  |
| 574 | `volatile long holdMs` |  |
| 576 | `volatile long trickleMs` | When over 0, the answer is written a byte at a time across so many ms after the hold, each byte flushed. |
| 577 | `volatile URI location` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 591 | **type** `public class LaunchNoteCheck` | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. |
| 90 | 39 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 130-142)

| line | len | member | says |
|---:|---:|---|---|
| 132 | 10 | `static void switchAndWho() throws Exception` |  |

### 2 (lines 143-192)

| line | len | member | says |
|---:|---:|---|---|
| 145 | 47 | `static void noteAtLaunch() throws Exception` |  |

### 3 (lines 193-225)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 30 | `static void box() throws Exception` |  |

### 4 (lines 226-314)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 86 | `static void sends(Fake site) throws Exception` |  |

### 5 (lines 315-343)

| line | len | member | says |
|---:|---:|---|---|
| 317 | 26 | `static void otherAnswers(Fake site) throws Exception` |  |

### 6 (lines 344-388)

| line | len | member | says |
|---:|---:|---|---|
| 347 | 4 | **type** `record Sent(Feedback.Post post, CompletableFuture<Feedback.Answer> answer, CompletableFuture<Boolean> ended...` | A post begun through sendLater's own path, its answer to come, and whether the post had ended when the answer was told. |
| 348 | 1 | `Feedback.Answer get() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 349 | 1 | `boolean ended() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 353 | 12 | `static Sent posted(Fake to, String words) throws InterruptedException` | A send to that site begun, its answer to come: the pointer stays on it until the site has the post. |
| 366 | 22 | `static void timeout(Sent past, Sent inside, Sent slowly, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 7 (lines 389-427)

| line | len | member | says |
|---:|---:|---|---|
| 391 | 36 | `static void nothingReachesTheSite(Fake site, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 8 (lines 428-444)

| line | len | member | says |
|---:|---:|---|---|
| 430 | 14 | `static void exeRuntime() throws Exception` |  |

### 9 (lines 445-511)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 64 | `static void inACity() throws Exception` |  |

### 10 (lines 512-532)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 15 | `static void inputLog(LaunchNoteBench b) throws Exception` |  |

### the fixtures (lines 533-655)

| line | len | member | says |
|---:|---:|---|---|
| 537 | 8 | `static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception` |  |
| 547 | 5 | `static URI closedPort() throws IOException` | A loopback port nothing listens on. |
| 553 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 560 | 88 | **type** `static final class Fake implements AutoCloseable` | The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. |
| 562 | 6 | **type** `record Request(String method, String path, Map<String, List<String>> headers, String body)` _(in LaunchNoteCheck.Fake)_ |  |
| 563 | 4 | `String header(String name)` _(in LaunchNoteCheck.Fake.Request)_ |  |
| 579 | 14 | `Fake() throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 594 | 1 | `URI uri()` _(in LaunchNoteCheck.Fake)_ |  |
| 596 | 1 | `URI elsewhere()` _(in LaunchNoteCheck.Fake)_ |  |
| 598 | 5 | `void answer(int code, String answer, long holdMs)` _(in LaunchNoteCheck.Fake)_ |  |
| 604 | 16 | `private void feedback(HttpExchange ex) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 621 | 17 | `private static void trickled(HttpExchange ex, int code, String answer, long overMs) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 639 | 6 | `private static void reply(HttpExchange ex, int code, String answer) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 646 | 1 | `public void close()` _(in LaunchNoteCheck.Fake)_ |  |
| 649 | 1 | `static void check(String label, boolean ok)` |  |
| 651 | 4 | `static void check(String label, boolean ok, String detail)` |  |

