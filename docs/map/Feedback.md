# Feedback.java - 297 lines · 23 methods · 5 constants · model

`ham/citybuildersim/Feedback.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Send feedback's post (LN1): what the player typed, the contact they gave if any, the game's version and
> the Windows version, as one JSON body to LaunchNote.FEEDBACK_ADDRESS, on a thread of its own, and the
> answer in the words the box shows. No JavaFX; ui.FeedbackScreen draws the box and puts the answer on
> the screen's thread.
> 
> WHY THIS EXISTS. Jerus, 2026-12-10: feedback should reach him from inside the game, "comments inside
> get sent to me directly". Nothing in the game had spoken to the network before.
> 
> WHAT IT SENDS, AND WHAT IT NEVER DOES. Four fields, text, contact, version and os, and the two headers
> the site reads (Content-Type, X-Civic-Ledger). No cookie (the game sets no CookieHandler), no save, no
> machine or user name; a redirect is not followed, so the words go to that address or nowhere. It
> uses HttpURLConnection, in java.base, because the exe's trimmed runtime has no java.net.http (Build
> EXE.bat's MODULES); that runtime carries jdk.crypto.ec for the https handshake.
> 
> ONE POST AT A TIME, AND ITS OWN ENDING TOLD (REV-LN1). The dial cuts a post that has not ended (its
> connection closed), and the box is told only when the post has ended, by whatever ended it, an Error
> too; so the box never says "could not send" while the words are still on their way, and with Send
> off while it waits, there is never a second post beside the first.
> 
> NO HARNESS REACHES THE SITE. A send happens only when the box's Send is pressed. LaunchNoteCheck, the
> one harness that presses it, first points the post at its own loopback server through sendTo(), which
> is package-private, read from no property or file, so a player cannot redirect their words by accident.
> And outside a player's game, which CityBuilderSim.main alone marks, a post goes to this machine or
> nowhere: a harness, bench or probe that forgot sendTo is refused before any connection (REV-LN1).

**Uses:** [LaunchNote](LaunchNote.md) (8), [GameVersion](GameVersion.md) (1)

**Used by (3):** [CityBuilderSim](CityBuilderSim.md), [FeedbackScreen](FeedbackScreen.md), [LaunchNoteCheck](LaunchNoteCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 60 | `Feedback.GSON` | `new GsonBuilder().disableHtmlEscaping().create()` |  |
| 63 | `Feedback.SENDER` | `Executors.newCachedThreadPool(r -> { Thread t = new Thread(r, "feedback-send"...` | The thread a send is made on: never the caller's, so never the screen's. |
| 70 | `Feedback.CUTTER` | `Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "f...` | The thread that cuts a post at the dial. |
| 83 | `Feedback.THIS_MACHINE` | `Set.of("127.0.0.1", "localhost", "[::1]", "::1")` | The hosts a post may go to outside a player's game: this machine's. |
| 89 | `Feedback.posted` | `new ConcurrentLinkedQueue<>()` | Where every post of this run went, a connection opened for each: LaunchNoteCheck counts them against its servers' receipts. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 77 | `private static volatile URI to` | Where the post goes: the address, except in LaunchNoteCheck's run, which points it at its loopback server. |
| 80 | `private static volatile boolean playersGame` | Whether this is a player's game: set by CityBuilderSim.main alone, never by a harness, bench or probe. |
| 86 | `static volatile String lastSender` | The thread the last request was made on: LaunchNoteCheck reads it. |
| 98 | `private volatile HttpURLConnection c` |  |
| 99 | `volatile boolean cut, ended` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 53 | 245 | **type** `public final class Feedback` | Send feedback's post (LN1): what the player typed, the contact they gave if any, the game's version and the Windows version, as one JSON body to LaunchNote.FEEDBACK_ADDRESS, on a thread of its own, and the answer in t... |
| 55 | 1 | `private Feedback()` |  |
| 58 | 1 | **type** `public record Answer(boolean sent, String words)` | One send's answer: whether it was stored, and the words the box shows for it. |
| 97 | 16 | **type** `static final class Post` | One post: its connection once open, whether the dial cut it, and whether it has ended. |
| 101 | 4 | `void opened(HttpURLConnection c)` _(in Feedback.Post)_ |  |
| 106 | 6 | `void cut()` _(in Feedback.Post)_ |  |
| 115 | 3 | `static void playersGame()` | Marks this JVM a player's game, whose posts may leave the machine. |
| 120 | 3 | `static boolean isPlayersGame()` | Whether this JVM is a player's game. |
| 125 | 3 | `static void sendTo(URI fake)` | The post pointed at a harness's own server; null puts it back on the address. |
| 130 | 3 | `static URI to()` | Where a send goes now. |
| 135 | 8 | `public static String body(String text, String contact)` | The body, exactly its four fields: what was typed (to its limit), the contact (to its), the game's version, and Windows'. |
| 145 | 3 | `public static String os()` | The Windows version as Java reads it, "Windows 11 10.0". |
| 150 | 5 | `static String clip(String s, int max)` | At most so many characters, never ending on half a pair. |
| 157 | 3 | `public static boolean sendable(String text)` | Whether there is anything to send: words, not only spaces. |
| 166 | 3 | `public static void sendLater(String text, String contact, Consumer<Answer> then)` | Sent on the sender's own thread, the answer handed to then on a thread that is not the caller's (the box puts it on the screen's thread), once the post has ended. |
| 171 | 11 | `static Post post(String text, String contact, Consumer<Answer> then)` | sendLater's post, handed back so LaunchNoteCheck can read whether the dial cut it and whether it had ended when told. |
| 184 | 5 | `static Answer ending(Answer a, Throwable failed)` | What the box is told of a post however it ended: its answer, or, for an exception or an Error that escaped it, could not send. |
| 191 | 3 | `static Answer send(String text, String contact)` | The post, made on the calling thread with no dial but the connection's: LaunchNoteCheck's for its answers. |
| 196 | 7 | `static Answer send(String text, String contact, Post p)` | The post, made on the calling thread: sendLater's (which the dial may cut), and LaunchNoteCheck's. |
| 204 | 38 | `private static Answer sent(String text, String contact, Post p)` |  |
| 244 | 12 | `static HttpURLConnection open(URI where) throws IOException` | The connection as a send makes it: a POST, the dial's timeouts, no redirect followed, nothing cached, the two headers. |
| 258 | 10 | `private static String answer(InputStream in, Post p) throws IOException` | The answer's body, up to 64 KB, read in pieces; null when the dial cut the post before it ended. |
| 270 | 10 | `static boolean stored(String answer)` | Whether the site's answer says it stored the words: {"ok": true}. |
| 281 | 3 | `private static Answer late()` |  |
| 285 | 3 | `private static Answer notSent(String why)` |  |
| 289 | 8 | `private static void drain(InputStream in)` |  |

