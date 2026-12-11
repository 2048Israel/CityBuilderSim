package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Send feedback's post (LN1): what the player typed, the contact they gave if any, the game's version and
 * the Windows version, as one JSON body to LaunchNote.FEEDBACK_ADDRESS, on a thread of its own, and the
 * answer in the words the box shows. No JavaFX; ui.FeedbackScreen draws the box and puts the answer on
 * the screen's thread.
 *
 * WHY THIS EXISTS. Jerus, 2026-12-10: feedback should reach him from inside the game, "comments inside
 * get sent to me directly". Nothing in the game had spoken to the network before.
 *
 * WHAT IT SENDS, AND WHAT IT NEVER DOES. Four fields, text, contact, version and os, and the two headers
 * the site reads (Content-Type, X-Civic-Ledger). No cookie (the game sets no CookieHandler), no save, no
 * machine or user name; a redirect is not followed, so the words go to that address or nowhere. It
 * uses HttpURLConnection, in java.base, because the exe's trimmed runtime has no java.net.http (Build
 * EXE.bat's MODULES); that runtime carries jdk.crypto.ec for the https handshake.
 *
 * NO HARNESS REACHES THE SITE. A send happens only when the box's Send is pressed. LaunchNoteCheck, the
 * one harness that presses it, first points the post at its own loopback server through sendTo(), which
 * is package-private, read from no property or file, so a player cannot redirect their words by accident.
 */
public final class Feedback {

    private Feedback() { }

    /** One send's answer: whether it was stored, and the words the box shows for it. */
    public record Answer(boolean sent, String words) { }

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    /** The thread a send is made on: never the caller's, so never the screen's. */
    private static final ExecutorService SENDER = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "feedback-send");
        t.setDaemon(true);
        return t;
    });

    /** Where the post goes: the address, except in LaunchNoteCheck's run, which points it at its loopback server. */
    private static volatile URI to = URI.create(LaunchNote.FEEDBACK_ADDRESS);

    /** The thread the last request was made on, and where it went: LaunchNoteCheck reads both. */
    static volatile String lastSender;
    static volatile URI lastTo;

    /** The post pointed at a harness's own server; null puts it back on the address. Package-private: the harness's alone. */
    static void sendTo(URI fake) {
        to = fake == null ? URI.create(LaunchNote.FEEDBACK_ADDRESS) : fake;
    }

    /** Where a send goes now. */
    static URI to() {
        return to;
    }

    /** The body, exactly its four fields: what was typed (to its limit), the contact (to its), the game's version, and Windows'. */
    public static String body(String text, String contact) {
        JsonObject o = new JsonObject();
        o.addProperty("text", clip(text == null ? "" : text, LaunchNote.FEEDBACK_TEXT_MAX));
        o.addProperty("contact", clip(contact == null ? "" : contact.strip(), LaunchNote.FEEDBACK_CONTACT_MAX));
        o.addProperty("version", GameVersion.VERSION);
        o.addProperty("os", os());
        return GSON.toJson(o);
    }

    /** The Windows version as Java reads it, "Windows 11 10.0". */
    public static String os() {
        return System.getProperty("os.name") + " " + System.getProperty("os.version");
    }

    /** At most so many characters, never ending on half a pair. */
    static String clip(String s, int max) {
        if (s.length() <= max) return s;
        int end = Character.isHighSurrogate(s.charAt(max - 1)) ? max - 1 : max;
        return s.substring(0, end);
    }

    /** Whether there is anything to send: words, not only spaces. */
    public static boolean sendable(String text) {
        return text != null && !text.isBlank();
    }

    /**
     * Sent on the sender's own thread, the answer handed to then on a thread that is not the caller's
     * (the box puts it on the screen's thread). No answer within the dial is "could not send".
     */
    public static void sendLater(String text, String contact, Consumer<Answer> then) {
        CompletableFuture.supplyAsync(() -> send(text, contact), SENDER)
                .completeOnTimeout(notSent("no answer in " + LaunchNote.FEEDBACK_TIMEOUT_MS / 1000 + " seconds"),
                        LaunchNote.FEEDBACK_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .thenAcceptAsync(then, SENDER);     // async: a send done before this line is reached still answers off the caller's thread
    }

    /** The post, made on the calling thread: sendLater's, and LaunchNoteCheck's for its answers. */
    static Answer send(String text, String contact) {
        if (!sendable(text)) return new Answer(false, "Write something first.");
        URI where = to;
        lastSender = Thread.currentThread().getName();
        lastTo = where;
        HttpURLConnection c = null;
        try {
            c = open(where);
            byte[] body = body(text, contact).getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = c.getOutputStream()) {
                out.write(body);
            }
            int code = c.getResponseCode();
            if (code != 200) {
                drain(c.getErrorStream());
                return notSent("the server answered " + code);
            }
            String answer;
            try (InputStream in = c.getInputStream()) {
                answer = new String(in.readNBytes(64 * 1024), StandardCharsets.UTF_8);
            }
            return stored(answer) ? new Answer(true, "Sent - thank you.") : notSent("the server did not say it was stored");
        } catch (SocketTimeoutException e) {
            return notSent("no answer in " + LaunchNote.FEEDBACK_TIMEOUT_MS / 1000 + " seconds");
        } catch (IOException | RuntimeException e) {
            System.out.println("Send feedback: could not reach " + where + ": " + e);     // the log has Java's words; the box, the player's
            return notSent("no connection");
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** The connection as a send makes it: a POST, the dial's timeouts, no redirect followed, nothing cached, the two headers. */
    static HttpURLConnection open(URI where) throws IOException {
        HttpURLConnection c = (HttpURLConnection) where.toURL().openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(LaunchNote.FEEDBACK_TIMEOUT_MS);
        c.setReadTimeout(LaunchNote.FEEDBACK_TIMEOUT_MS);
        c.setInstanceFollowRedirects(false);
        c.setUseCaches(false);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("X-Civic-Ledger", "1");
        return c;
    }

    /** Whether the site's answer says it stored the words: {"ok": true}. */
    static boolean stored(String answer) {
        try {
            JsonElement e = JsonParser.parseString(answer);
            if (!e.isJsonObject()) return false;
            JsonElement ok = e.getAsJsonObject().get("ok");
            return ok != null && ok.isJsonPrimitive() && ok.getAsJsonPrimitive().isBoolean() && ok.getAsBoolean();
        } catch (RuntimeException notJson) {
            return false;
        }
    }

    private static Answer notSent(String why) {
        return new Answer(false, "Could not send it (" + why + "). Your words are kept: try again later, or copy them.");
    }

    private static void drain(InputStream in) {
        if (in == null) return;
        try (in) {
            in.readNBytes(64 * 1024);
        } catch (IOException ignored) {
            // The answer was already a refusal; what it said after does not change that.
        }
    }
}
