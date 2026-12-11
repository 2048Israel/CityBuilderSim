# Feedback.java - 184 lines · 13 methods · 2 constants · model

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
> NO HARNESS REACHES THE SITE. A send happens only when the box's Send is pressed. LaunchNoteCheck, the
> one harness that presses it, first points the post at its own loopback server through sendTo(), which
> is package-private, read from no property or file, so a player cannot redirect their words by accident.

**Uses:** [LaunchNote](LaunchNote.md) (9), [GameVersion](GameVersion.md) (1)

**Used by (2):** [FeedbackScreen](FeedbackScreen.md), [LaunchNoteCheck](LaunchNoteCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 48 | `Feedback.GSON` | `new GsonBuilder().disableHtmlEscaping().create()` |  |
| 51 | `Feedback.SENDER` | `Executors.newCachedThreadPool(r -> { Thread t = new Thread(r, "feedback-send"...` | The thread a send is made on: never the caller's, so never the screen's. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `private static volatile URI to` | Where the post goes: the address, except in LaunchNoteCheck's run, which points it at its loopback server. |
| 61 | `static volatile String lastSender` | The thread the last request was made on, and where it went: LaunchNoteCheck reads both. |
| 62 | `static volatile URI lastTo` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 41 | 144 | **type** `public final class Feedback` | Send feedback's post (LN1): what the player typed, the contact they gave if any, the game's version and the Windows version, as one JSON body to LaunchNote.FEEDBACK_ADDRESS, on a thread of its own, and the answer in t... |
| 43 | 1 | `private Feedback()` |  |
| 46 | 1 | **type** `public record Answer(boolean sent, String words)` | One send's answer: whether it was stored, and the words the box shows for it. |
| 65 | 3 | `static void sendTo(URI fake)` | The post pointed at a harness's own server; null puts it back on the address. |
| 70 | 3 | `static URI to()` | Where a send goes now. |
| 75 | 8 | `public static String body(String text, String contact)` | The body, exactly its four fields: what was typed (to its limit), the contact (to its), the game's version, and Windows'. |
| 85 | 3 | `public static String os()` | The Windows version as Java reads it, "Windows 11 10.0". |
| 90 | 5 | `static String clip(String s, int max)` | At most so many characters, never ending on half a pair. |
| 97 | 3 | `public static boolean sendable(String text)` | Whether there is anything to send: words, not only spaces. |
| 105 | 6 | `public static void sendLater(String text, String contact, Consumer<Answer> then)` | Sent on the sender's own thread, the answer handed to then on a thread that is not the caller's (the box puts it on the screen's thread). |
| 113 | 32 | `static Answer send(String text, String contact)` | The post, made on the calling thread: sendLater's, and LaunchNoteCheck's for its answers. |
| 147 | 12 | `static HttpURLConnection open(URI where) throws IOException` | The connection as a send makes it: a POST, the dial's timeouts, no redirect followed, nothing cached, the two headers. |
| 161 | 10 | `static boolean stored(String answer)` | Whether the site's answer says it stored the words: {"ok": true}. |
| 172 | 3 | `private static Answer notSent(String why)` |  |
| 176 | 8 | `private static void drain(InputStream in)` |  |

