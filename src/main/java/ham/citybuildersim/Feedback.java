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
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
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
 * ONE POST AT A TIME, AND ITS OWN ENDING TOLD (REV-LN1). The dial cuts a post that has not ended (its
 * connection closed), and the box is told only when the post has ended, by whatever ended it, an Error
 * too; so the box never says "could not send" while the words are still on their way, and with Send
 * off while it waits, there is never a second post beside the first.
 *
 * NO HARNESS REACHES THE SITE. A send happens only when the box's Send is pressed. LaunchNoteCheck, the
 * one harness that presses it, first points the post at its own loopback server through sendTo(), which
 * is package-private, read from no property or file, so a player cannot redirect their words by accident.
 * And outside a player's game, which CityBuilderSim.main alone marks, a post goes to this machine or
 * nowhere: a harness, bench or probe that forgot sendTo is refused before any connection (REV-LN1).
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

    /** The thread that cuts a post at the dial. */
    private static final ScheduledExecutorService CUTTER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "feedback-cut");
        t.setDaemon(true);
        return t;
    });

    /** Where the post goes: the address, except in LaunchNoteCheck's run, which points it at its loopback server. */
    private static volatile URI to = URI.create(LaunchNote.FEEDBACK_ADDRESS);

    /** Whether this is a player's game: set by CityBuilderSim.main alone, never by a harness, bench or probe. */
    private static volatile boolean playersGame;

    /** The hosts a post may go to outside a player's game: this machine's. */
    private static final Set<String> THIS_MACHINE = Set.of("127.0.0.1", "localhost", "[::1]", "::1");

    /** The thread the last request was made on: LaunchNoteCheck reads it. */
    static volatile String lastSender;

    /** Where every post of this run went, a connection opened for each: LaunchNoteCheck counts them against its servers' receipts. */
    static final Queue<URI> posted = new ConcurrentLinkedQueue<>();

    /**
     * One post: its connection once open, whether the dial cut it, and whether it has ended. A cut closes
     * the connection, which ends a wait for the answer's first line; an answer already coming is read in
     * pieces, and the reading stops at the first piece after the cut (a close from here would wait on the
     * stream's lock until the site had finished). The close runs on a sender thread, never the cutter's.
     */
    static final class Post {
        private volatile HttpURLConnection c;
        volatile boolean cut, ended;

        void opened(HttpURLConnection c) {
            this.c = c;
            if (cut) SENDER.execute(c::disconnect);
        }

        void cut() {
            if (ended) return;
            cut = true;
            HttpURLConnection on = c;
            if (on != null) SENDER.execute(on::disconnect);
        }
    }

    /** Marks this JVM a player's game, whose posts may leave the machine. CityBuilderSim.main's alone. */
    static void playersGame() {
        playersGame = true;
    }

    /** Whether this JVM is a player's game. */
    static boolean isPlayersGame() {
        return playersGame;
    }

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
     * (the box puts it on the screen's thread), once the post has ended. A post not ended at the dial is
     * cut, and is "could not send".
     */
    public static void sendLater(String text, String contact, Consumer<Answer> then) {
        post(text, contact, then);
    }

    /** sendLater's post, handed back so LaunchNoteCheck can read whether the dial cut it and whether it had ended when told. */
    static Post post(String text, String contact, Consumer<Answer> then) {
        Post p = new Post();
        ScheduledFuture<?> cut = CUTTER.schedule(p::cut, LaunchNote.FEEDBACK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        CompletableFuture.supplyAsync(() -> send(text, contact, p), SENDER)
                .handle((a, failed) -> {
                    cut.cancel(false);
                    return ending(a, failed);
                })
                .thenAcceptAsync(then, SENDER);     // async: a send done before this line is reached still answers off the caller's thread
        return p;
    }

    /** What the box is told of a post however it ended: its answer, or, for an exception or an Error that escaped it, could not send. */
    static Answer ending(Answer a, Throwable failed) {
        if (failed == null && a != null) return a;
        System.out.println("Send feedback: the post ended in " + failed);
        return notSent("something went wrong");
    }

    /** The post, made on the calling thread with no dial but the connection's: LaunchNoteCheck's for its answers. */
    static Answer send(String text, String contact) {
        return send(text, contact, new Post());
    }

    /** The post, made on the calling thread: sendLater's (which the dial may cut), and LaunchNoteCheck's. */
    static Answer send(String text, String contact, Post p) {
        try {
            return sent(text, contact, p);
        } finally {
            p.ended = true;
        }
    }

    private static Answer sent(String text, String contact, Post p) {
        if (!sendable(text)) return new Answer(false, "Write something first.");
        URI where = to;
        if (!playersGame && !THIS_MACHINE.contains(String.valueOf(where.getHost())))
            return notSent("only a player's game sends beyond this machine");
        lastSender = Thread.currentThread().getName();
        HttpURLConnection c = null;
        try {
            posted.add(where);
            c = open(where);
            p.opened(c);
            byte[] body = body(text, contact).getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = c.getOutputStream()) {
                if (p.cut) return late();          // connected only past the dial: the words are not sent at all
                out.write(body);
            }
            int code = c.getResponseCode();
            if (code != 200) {
                drain(c.getErrorStream());
                return notSent("the server answered " + code);
            }
            String answer;
            try (InputStream in = c.getInputStream()) {
                answer = answer(in, p);
            }
            if (answer == null) return late();      // the dial cut it while the answer was coming
            return stored(answer) ? new Answer(true, "Sent - thank you.") : notSent("the server did not say it was stored");
        } catch (SocketTimeoutException e) {
            return late();
        } catch (IOException | RuntimeException e) {
            if (p.cut) return late();               // the dial closed the connection under it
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

    /** The answer's body, up to 64 KB, read in pieces; null when the dial cut the post before it ended. */
    private static String answer(InputStream in, Post p) throws IOException {
        java.io.ByteArrayOutputStream got = new java.io.ByteArrayOutputStream();
        byte[] piece = new byte[4096];
        for (int n; (n = in.read(piece)) != -1; ) {
            if (p.cut) return null;
            got.write(piece, 0, Math.min(n, 64 * 1024 - got.size()));
            if (got.size() >= 64 * 1024) break;
        }
        return got.toString(StandardCharsets.UTF_8);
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

    private static Answer late() {
        return notSent("no answer in " + LaunchNote.FEEDBACK_TIMEOUT_MS / 1000 + " seconds");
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
