# LaunchNoteCheck.java - 603 lines · 28 methods · 7 constants · harnesses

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
>      CityBuilderSim.main marks, and no source runs in-process) a send aimed off this machine is refused before any
>      connection: aimed at feedback.invalid, which never resolves, so a broken rule fails and nothing leaves.
>   8. The exe's runtime can make the post: its modules carry the handshake's curves.
>   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
>  10. A recorded city's input log keeps no key pressed in the box, and keeps the menu's.
> 
> WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.

**Uses:** [Feedback](Feedback.md) (48), [LaunchNote](LaunchNote.md) (33), [LaunchNoteBench](LaunchNoteBench.md) (18), [GameVersion](GameVersion.md) (4), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (2), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 129 | · 1 |
| 142 | · 2 |
| 184 | · 3 |
| 217 | · 4 |
| 306 | · 5 |
| 335 | · 6 |
| 380 | · 7 |
| 419 | · 8 |
| 436 | · 9 |
| 460 | · 10 |
| 481 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 68 | `LaunchNoteCheck.out` | `System.out` |  |
| 71 | `LaunchNoteCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the note must fit (FinancesPanelCheck's). |
| 74 | `LaunchNoteCheck.HOLD_MS` | `1_500` | How long the faked site holds its answer while the harness reads the screen's thread (ms). |
| 77 | `LaunchNoteCheck.INSIDE_DIAL` | `2_000` | How far inside the dial 6's slow site answers (ms): heard, so the wait is not shorter than the dial. |
| 80 | `LaunchNoteCheck.PAST_DIAL` | `5_000` | How far past the dial 6's silent site answers (ms): not heard, so the wait is not longer. |
| 87 | `LaunchNoteCheck.NOWHERE` | `URI.create("http://feedback.invalid/api/feedback")` | Where 4's and 7's proofs of the machine rule aim: off this machine, and a name that never resolves (RFC 2606), so a broken rule fails there on DNS and nothing leaves (REV-LN1 r2: aimed at the live address, a broken ru... |
| 463 | `LaunchNoteCheck.IN_THE_BOX` | `"fury", BEFORE = "hjk", AFTER = "gnm"` | The letters the box gets, none of them the window's keys, and the menu's before and after it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `static int fails` |  |
| 483 | `static int used` |  |
| 517 | `final HttpServer server` |  |
| 518 | `final List<Request> got` |  |
| 519 | `final AtomicInteger elsewhereHits` |  |
| 520 | `volatile int code` |  |
| 521 | `volatile String answer` |  |
| 522 | `volatile long holdMs` |  |
| 524 | `volatile long trickleMs` | When over 0, the answer is written a byte at a time across so many ms after the hold, each byte flushed. |
| 525 | `volatile URI location` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 540 | **type** `public class LaunchNoteCheck` | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. |
| 89 | 39 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 129-141)

| line | len | member | says |
|---:|---:|---|---|
| 131 | 10 | `static void switchAndWho() throws Exception` |  |

### 2 (lines 142-183)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 39 | `static void noteAtLaunch() throws Exception` |  |

### 3 (lines 184-216)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 30 | `static void box() throws Exception` |  |

### 4 (lines 217-305)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 86 | `static void sends(Fake site) throws Exception` |  |

### 5 (lines 306-334)

| line | len | member | says |
|---:|---:|---|---|
| 308 | 26 | `static void otherAnswers(Fake site) throws Exception` |  |

### 6 (lines 335-379)

| line | len | member | says |
|---:|---:|---|---|
| 338 | 4 | **type** `record Sent(Feedback.Post post, CompletableFuture<Feedback.Answer> answer, CompletableFuture<Boolean> ended...` | A post begun through sendLater's own path, its answer to come, and whether the post had ended when the answer was told. |
| 339 | 1 | `Feedback.Answer get() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 340 | 1 | `boolean ended() throws Exception` _(in LaunchNoteCheck.Sent)_ |  |
| 344 | 12 | `static Sent posted(Fake to, String words) throws InterruptedException` | A send to that site begun, its answer to come: the pointer stays on it until the site has the post. |
| 357 | 22 | `static void timeout(Sent past, Sent inside, Sent slowly, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 7 (lines 380-418)

| line | len | member | says |
|---:|---:|---|---|
| 382 | 36 | `static void nothingReachesTheSite(Fake site, Fake silent, Fake slow, Fake trickle) throws Exception` |  |

### 8 (lines 419-435)

| line | len | member | says |
|---:|---:|---|---|
| 421 | 14 | `static void exeRuntime() throws Exception` |  |

### 9 (lines 436-459)

| line | len | member | says |
|---:|---:|---|---|
| 438 | 21 | `static void inACity() throws Exception` |  |

### 10 (lines 460-480)

| line | len | member | says |
|---:|---:|---|---|
| 465 | 15 | `static void inputLog(LaunchNoteBench b) throws Exception` |  |

### the fixtures (lines 481-603)

| line | len | member | says |
|---:|---:|---|---|
| 485 | 8 | `static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception` |  |
| 495 | 5 | `static URI closedPort() throws IOException` | A loopback port nothing listens on. |
| 501 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 508 | 88 | **type** `static final class Fake implements AutoCloseable` | The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. |
| 510 | 6 | **type** `record Request(String method, String path, Map<String, List<String>> headers, String body)` _(in LaunchNoteCheck.Fake)_ |  |
| 511 | 4 | `String header(String name)` _(in LaunchNoteCheck.Fake.Request)_ |  |
| 527 | 14 | `Fake() throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 542 | 1 | `URI uri()` _(in LaunchNoteCheck.Fake)_ |  |
| 544 | 1 | `URI elsewhere()` _(in LaunchNoteCheck.Fake)_ |  |
| 546 | 5 | `void answer(int code, String answer, long holdMs)` _(in LaunchNoteCheck.Fake)_ |  |
| 552 | 16 | `private void feedback(HttpExchange ex) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 569 | 17 | `private static void trickled(HttpExchange ex, int code, String answer, long overMs) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 587 | 6 | `private static void reply(HttpExchange ex, int code, String answer) throws IOException` _(in LaunchNoteCheck.Fake)_ |  |
| 594 | 1 | `public void close()` _(in LaunchNoteCheck.Fake)_ |  |
| 597 | 1 | `static void check(String label, boolean ok)` |  |
| 599 | 4 | `static void check(String label, boolean ok, String detail)` |  |

