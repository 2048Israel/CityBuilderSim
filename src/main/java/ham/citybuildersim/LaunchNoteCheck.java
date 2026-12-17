package ham.citybuildersim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ham.citybuildersim.ui.LaunchNoteBench;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the
 * site faked by a loopback server.
 *
 * What it has to prove:
 *   1. The switch is one static final, and the note shows only with it on, for a player's launch.
 *   2. A window made as a player's launch makes it opens on the note, which says the six points in
 *      their words (LN2: the paid release in late January 2027, the demo stopping at 1950 after it, and
 *      "Until then" straight after them; no paragraph says March) and fits at 1536 x 864 and 1920 x 1080; OK goes to the main menu. A window made as
 *      every bench makes it opens on the main menu, so the note holds no bench.
 *   3. Send feedback's box: from the note and the menu, what goes said, the limits held, the words kept.
 *   4. A send, through the box, to a faked site: a 200 that says stored clears the box and thanks; a 429,
 *      a 500 and a refused connection keep the words and say so; the body is exactly its four fields and
 *      the two headers; the screen's thread is free while it waits, and the post is never made on it;
 *      while it sends the words cannot be changed, and a stored answer clears only what was sent.
 *   5. The site's other answers: not live (404, 405), not stored, not JSON, a redirect (not followed).
 *   6. The timeout is the dial: the connection's; a site that says stored a little inside it is heard, one past it is
 *      not, nor one still answering at it (the dial cuts the post); the box is told only once its post has ended,
 *      and every ending, an Error too, is told.
 *   7. No harness reaches the site: the address is the brief's, the override package-private, every post this run
 *      made went to this machine and was had by the loopback servers, and outside a player's game (which only
 *      CityBuilderSim.main marks, and no source runs in-process) a send aimed off this machine is refused before any
 *      connection: aimed at feedback.invalid, which never resolves, so a broken rule fails and nothing leaves.
 *   8. The exe's runtime can make the post: its modules carry the handshake's curves.
 *   9. In a city: the main menu's Send feedback opens the box in the middle column, and both fit.
 *  10. A recorded city's input log keeps no key pressed in the box, and keeps the menu's.
 *
 * WHY THIS EXISTS. LN1 (Jerus, 2026-12-10): a note at every launch, and feedback that reaches him.
 */
public class LaunchNoteCheck {

    static int fails = 0;

    private static final PrintStream out = System.out;

    /** The two windows the note must fit (FinancesPanelCheck's). */
    static final double[][] WINDOWS = {{1536, 864}, {1920, 1080}};

    /** How long the faked site holds its answer while the harness reads the screen's thread (ms). */
    static final long HOLD_MS = 1_500;

    /** How far inside the dial 6's slow site answers (ms): heard, so the wait is not shorter than the dial. */
    static final long INSIDE_DIAL = 2_000;

    /** How far past the dial 6's silent site answers (ms): not heard, so the wait is not longer. */
    static final long PAST_DIAL = 5_000;

    /**
     * Where 4's and 7's proofs of the machine rule aim: off this machine, and a name that never resolves
     * (RFC 2606), so a broken rule fails there on DNS and nothing leaves (REV-LN1 r2: aimed at the live
     * address, a broken rule would have sent every run's words to the site).
     */
    static final URI NOWHERE = URI.create("http://feedback.invalid/api/feedback");

    public static void main(String[] args) throws Exception {
        // Drawn in software, as the other window harnesses are.
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        String cannot = LaunchNoteBench.startJavaFx();
        if (cannot != null) {
            out.println("LaunchNoteCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try (Fake site = new Fake(); Fake silent = new Fake(); Fake slow = new Fake(); Fake trickle = new Fake()) {
            // 6's three sites, posted to first and read last: their ten seconds run beside the rest. All say
            // stored: one a little inside the dial, one past it, and one that begins inside it and ends past it.
            silent.answer(200, "{\"ok\": true}", LaunchNote.FEEDBACK_TIMEOUT_MS + PAST_DIAL);
            slow.answer(200, "{\"ok\": true}", LaunchNote.FEEDBACK_TIMEOUT_MS - INSIDE_DIAL);
            trickle.answer(200, "{\"ok\": true}", LaunchNote.FEEDBACK_TIMEOUT_MS - INSIDE_DIAL);
            trickle.trickleMs = INSIDE_DIAL + PAST_DIAL;
            Sent past = posted(silent, "Nobody answers this one in time.");
            Sent inside = posted(slow, "This one is answered just inside the dial.");
            Sent slowly = posted(trickle, "This one is answered a byte at a time, across the dial.");
            Feedback.sendTo(site.uri());

            switchAndWho();
            noteAtLaunch();
            box();
            sends(site);
            otherAnswers(site);
            timeout(past, inside, slowly, silent, slow, trickle);
            nothingReachesTheSite(site, silent, slow, trickle);
            exeRuntime();
            inACity();
        } catch (Throwable t) {
            t.printStackTrace(out);
            out.println("FAIL: " + t);
            fails++;
        } finally {
            Feedback.sendTo(null);
        }
        out.println(fails == 0 ? "LaunchNoteCheck: all OK" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1 ----- */

    static void switchAndWho() throws Exception {
        out.println("--- 1. the switch is one static final, and the note shows only with it on, for a player's launch ---");
        var f = LaunchNote.class.getField("SHOWN");
        check("LaunchNote.SHOWN is a static final boolean", f.getType() == boolean.class && Modifier.isStatic(f.getModifiers()) && Modifier.isFinal(f.getModifiers()));
        check("with the switch on, a player's launch shows the note", LaunchNote.shows(true, true));
        check("with the switch off, a player's launch never shows it", !LaunchNote.shows(false, true));
        check("a bench's window never shows it, the switch on or off", !LaunchNote.shows(true, false) && !LaunchNote.shows(false, false));
        check("the note and the box are game menus: no clock, no city chrome, Esc to the menu",
                LaunchNoteBench.gameMenus().containsAll(List.of(LaunchNoteBench.noteScreen(), LaunchNoteBench.feedbackScreen())));
    }

    /* ----- 2 ----- */

    static void noteAtLaunch() throws Exception {
        out.println("--- 2. a player's launch opens on the note, which says the six points and fits; a bench's opens on the menu ---");
        List<String> paragraphs = LaunchNote.paragraphs();
        check("LN2: no paragraph of the note says March", paragraphs.stream().noneMatch(p -> p.contains("March")), paragraphs.toString());
        check("LN2: \"Until then\" is the paragraph straight after the one that names the late-January release",
                paragraphs.get(0).contains("late January 2027") && paragraphs.get(1).startsWith("Until then,"), paragraphs.toString());
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            LaunchNoteBench b = bench("launched", true, size);
            check(at + ": a player's launch opens on the note, as the switch says", b.screen().equals(LaunchNoteBench.noteScreen()) == LaunchNote.SHOWN, b.screen());
            String said = String.join(" ", b.words());
            check(at + ": its heading thanks the player for playing " + GameVersion.NAME, said.contains("Thanks for playing " + GameVersion.NAME));
            check(at + ": 1, the demo is the whole game, free until the paid release in late January 2027",
                    said.contains("The full game is free until the paid release in late January 2027."));
            check(at + ": 2, after that the free demo stops at 1950", said.contains("After that, the free demo ends in 1950."));
            check(at + ": 3, the saves carry over to the full game if they buy it", said.contains("Your saves transfer if you buy the game."));
            check(at + ": 4, until then a new version may not load old saves, and bugs may show",
                    said.contains("Until then, you may encounter bugs. Updates may prevent older saves from loading."));
            check(at + ": no word of the note says March", !said.contains("March"));
            check(at + ": 5, the start screen has a short tutorial, and the menu opens it again in any city (TOUR2)",
                    said.contains("The start screen offers a tutorial.") && said.contains("Replay it in any city from Menu > " + FirstHour.MENU + "."));
            check(at + ": 6, Send feedback delivers comments to the developer",
                    said.contains("Use Menu > Send feedback to contact me directly."));
            check(at + ": it is drawn over the title's backdrop", b.overBackdrop());
            List<String> faults = b.faults();
            check(at + ": it fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": OK is the button Enter presses, and Send feedback is beside it", b.isDefault("OK") && b.hasButton("Send feedback"));
            b.press("OK");
            check(at + ": OK goes to the main menu", b.screen().equals("showMainMenu"), b.screen());
            check(at + ": the main menu has Send feedback", b.hasButton("Send feedback"));
            check(at + ": Send feedback stands inside the window, over no other button and no word", b.over("Send feedback").isEmpty(), b.over("Send feedback").toString());
            faults = b.faults();
            check(at + ": the main menu fits with it: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            b.opening(false);
            check(at + ": with the switch off, the same launch opens on the main menu", b.screen().equals("showMainMenu")
                    && String.join(" ", b.words()).indexOf("The start screen offers a tutorial.") < 0, b.screen());
            b.opening(true);
            check(at + ": ...and with it on, on the note again", b.screen().equals(LaunchNoteBench.noteScreen()), b.screen());
            b.close();

            LaunchNoteBench bench = bench("bench", false, size);
            check(at + ": a window made as every bench makes it opens on the main menu, never the note", bench.screen().equals("showMainMenu"), bench.screen());
            bench.opening(true);
            check(at + ": ...even with the switch on", bench.screen().equals("showMainMenu"), bench.screen());
            bench.close();
        }
    }

    /* ----- 3 ----- */

    static void box() throws Exception {
        out.println("--- 3. Send feedback's box: from the note and the menu, what goes said, the limits held, the words kept ---");
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            LaunchNoteBench b = bench("box", true, size);
            b.press("Send feedback");
            check(at + ": the note's Send feedback opens the box", b.screen().equals(LaunchNoteBench.feedbackScreen()), b.screen());
            List<String> words = b.words();
            check(at + ": the box says what goes: \"" + LaunchNote.whatGoes() + "\"", words.contains("Sends only what you type, the game version and your Windows version."));
            check(at + ": ...and asks for a contact only if they want a reply", words.contains("Contact (optional, if you want a reply)"));
            check(at + ": Send cannot be pressed with nothing written", !b.enabled("Send"));
            List<String> faults = b.faults();
            check(at + ": the box fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            b.type("x".repeat(LaunchNote.FEEDBACK_TEXT_MAX + 100));
            check(at + ": a paste past the limit keeps " + LaunchNote.FEEDBACK_TEXT_MAX + " characters", b.typed().length() == LaunchNote.FEEDBACK_TEXT_MAX, b.typed().length() + "");
            b.typeContact("y".repeat(LaunchNote.FEEDBACK_CONTACT_MAX + 50));
            check(at + ": the contact keeps " + LaunchNote.FEEDBACK_CONTACT_MAX, b.contactTyped().length() == LaunchNote.FEEDBACK_CONTACT_MAX, b.contactTyped().length() + "");
            b.type("   ");
            check(at + ": spaces alone are nothing to send", !b.enabled("Send"));
            b.type("The bank's page is hard to read.");
            check(at + ": with words written, Send can be pressed", b.enabled("Send"));
            b.menu();
            b.press("Send feedback");
            check(at + ": the menu's Send feedback opens the box, and Esc's trip to the menu kept the words",
                    b.screen().equals(LaunchNoteBench.feedbackScreen()) && b.typed().equals("The bank's page is hard to read."), b.typed());
            b.press("Back");
            check(at + ": Back goes to the main menu", b.screen().equals("showMainMenu"), b.screen());
            b.close();
        }
    }

    /* ----- 4 ----- */

    static void sends(Fake site) throws Exception {
        out.println("--- 4. a send through the box to a faked site ---");
        LaunchNoteBench b = bench("sends", true, WINDOWS[0]);
        String fx = LaunchNoteBench.fxThread();
        b.press("Send feedback");
        String text = "The bridge card's cost \"jumps\" — and é 中.\nSecond line.";
        b.type(text);
        b.typeContact("  player@example.com ");
        site.answer(200, "{\"ok\": true}", HOLD_MS);
        int before = site.got.size();
        b.pressLater("Send");
        Thread.sleep(HOLD_MS / 5);
        boolean free = b.fxFree(HOLD_MS / 5);
        boolean waiting = b.sending() && "Sending...".equals(b.status());
        check("while the site holds its answer, the screen's thread is free", free);
        check("...and the box says it is sending, Send not to be pressed twice", waiting && !b.enabled("Send"), b.status());
        boolean came = b.waitAnswer(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
        check("the answer comes", came);
        check("a 200 that says stored thanks the player", b.status() != null && b.status().contains("thank you"), b.status());
        check("...and clears the box, words and contact", b.typed().isEmpty() && b.contactTyped().isEmpty(), b.typed() + " | " + b.contactTyped());
        check("the site got one post", site.got.size() == before + 1, (site.got.size() - before) + "");
        Fake.Request r = site.got.get(site.got.size() - 1);
        check("it is a POST to /api/feedback", r.method().equals("POST") && r.path().equals("/api/feedback"), r.method() + " " + r.path());
        check("Content-Type is application/json", "application/json".equals(r.header("Content-Type")), r.header("Content-Type"));
        check("X-Civic-Ledger is 1", "1".equals(r.header("X-Civic-Ledger")), r.header("X-Civic-Ledger"));
        check("no cookie goes with it", r.header("Cookie") == null);
        JsonObject body = JsonParser.parseString(r.body()).getAsJsonObject();
        check("the body is exactly four fields: text, contact, version, os", body.keySet().equals(Set.of("text", "contact", "version", "os")), body.keySet().toString());
        check("text is what was typed, as typed", text.equals(body.get("text").getAsString()), body.get("text").getAsString());
        check("contact is what was given, trimmed", "player@example.com".equals(body.get("contact").getAsString()), body.get("contact").getAsString());
        check("version is the game's, " + GameVersion.VERSION, GameVersion.VERSION.equals(body.get("version").getAsString()));
        String os = System.getProperty("os.name") + " " + System.getProperty("os.version");
        check("os is the system's name and version, " + os, os.equals(body.get("os").getAsString()), body.get("os").getAsString());
        check("the post was made on Feedback's own thread, not the screen's (" + fx + ")",
                Feedback.lastSender != null && !Feedback.lastSender.equals(fx) && Feedback.lastSender.equals("feedback-send"), Feedback.lastSender);

        // REV-LN1: words written while it sends were cleared with the sent ones.
        b.type("Sent words.");
        b.typeContact("me");
        site.answer(200, "{\"ok\": true}", 3 * HOLD_MS);
        b.pressLater("Send");
        Thread.sleep(HOLD_MS / 5);
        boolean locked = !b.editable();
        b.keys("fury");
        String afterKeys = b.typed();
        b.type("Sent words. And more, written while it sent.");
        b.waitAnswer(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
        check("while it sends, the words and the contact cannot be changed: keys typed change nothing", locked && afterKeys.equals("Sent words."), afterKeys);
        check("a stored answer clears only what still holds what was sent: words changed after Send are kept, the contact sent is cleared",
                b.typed().equals("Sent words. And more, written while it sent.") && b.contactTyped().isEmpty() && b.status() != null && b.status().contains("thank you"),
                b.typed() + " | " + b.contactTyped() + " | " + b.status());
        b.keys("fury");
        check("...and the box takes keys again once it is answered", b.editable() && b.typed().contains("fury"), b.typed());

        for (int code : new int[] {429, 500}) {
            site.answer(code, "{\"error\": \"no\"}", 0);
            b.type("Answered " + code + ".");
            b.sendAndWait(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
            check("a " + code + " says it could not send", b.status() != null && b.status().startsWith("Could not send") && b.status().contains(String.valueOf(code)), b.status());
            check("...and keeps the words, to send again or copy", b.typed().equals("Answered " + code + "."), b.typed());
        }
        URI refused = closedPort();
        Feedback.sendTo(refused);
        b.type("Nobody is there.");
        b.sendAndWait(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
        Feedback.sendTo(site.uri());
        check("a refused connection says it could not send, for want of a connection, in the player's words, not Java's",
                b.status() != null && b.status().startsWith("Could not send it (no connection)"), b.status());
        check("...and keeps the words", b.typed().equals("Nobody is there."), b.typed());
        b.type("Again.");
        check("writing again takes the failed send's words away", b.status() == null, b.status());
        site.answer(200, "{\"ok\": true}", 0);
        b.sendAndWait(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
        check("...and the words kept send when the site answers", b.status() != null && b.status().contains("thank you") && b.typed().isEmpty(), b.status());

        // REV-LN1: outside a player's game, Send aimed off this machine reaches nothing (7 holds the rest).
        Feedback.sendTo(NOWHERE);
        int made = Feedback.posted.size();
        b.type("A check aimed off this machine.");
        b.sendAndWait(LaunchNote.FEEDBACK_TIMEOUT_MS + 2_000);
        Feedback.sendTo(site.uri());
        check("outside a player's game, Send aimed off this machine (" + NOWHERE.getHost() + ") is refused, no connection opened, the words kept",
                Feedback.posted.size() == made && b.status() != null && b.status().contains("only a player's game") && b.typed().equals("A check aimed off this machine."),
                (Feedback.posted.size() - made) + " posts, " + b.status());
        b.close();
    }

    /* ----- 5 ----- */

    static void otherAnswers(Fake site) throws Exception {
        out.println("--- 5. the site's other answers: not live, not stored, not JSON, a redirect ---");
        for (int code : new int[] {404, 405}) {
            site.answer(code, "", 0);
            Feedback.Answer a = Feedback.send("While the site is not live.", "");
            check("a " + code + " (the site not live yet) is could not send", !a.sent() && a.words().startsWith("Could not send"), a.words());
        }
        site.answer(200, "{\"ok\": false}", 0);
        check("a 200 that says not stored is could not send", !Feedback.send("Not stored.", "").sent());
        site.answer(200, "<html>a page</html>", 0);
        check("a 200 that is not JSON is could not send", !Feedback.send("A page.", "").sent());
        site.answer(301, "", 0);
        site.location = site.elsewhere();
        int elsewhere = site.elsewhereHits.get();
        Feedback.Answer moved = Feedback.send("Moved.", "");
        site.location = null;
        check("a redirect is could not send", !moved.sent(), moved.words());
        check("...and is not followed: nothing reaches where it points", site.elsewhereHits.get() == elsewhere, (site.elsewhereHits.get() - elsewhere) + " posts");
        int got = site.got.size();
        Feedback.Answer blank = Feedback.send("  \n ", "me");
        check("nothing written is not sent at all", !blank.sent() && site.got.size() == got);
        String body = Feedback.body("z".repeat(LaunchNote.FEEDBACK_TEXT_MAX + 9), "c".repeat(LaunchNote.FEEDBACK_CONTACT_MAX + 9));
        JsonObject o = JsonParser.parseString(body).getAsJsonObject();
        check("the body holds the text and contact to their limits, whatever is handed it",
                o.get("text").getAsString().length() == LaunchNote.FEEDBACK_TEXT_MAX && o.get("contact").getAsString().length() == LaunchNote.FEEDBACK_CONTACT_MAX);
    }

    /* ----- 6 ----- */

    /** A post begun through sendLater's own path, its answer to come, and whether the post had ended when the answer was told. */
    record Sent(Feedback.Post post, CompletableFuture<Feedback.Answer> answer, CompletableFuture<Boolean> endedWhenTold) {
        Feedback.Answer get() throws Exception { return answer.get(LaunchNote.FEEDBACK_TIMEOUT_MS + PAST_DIAL + 5_000L, TimeUnit.MILLISECONDS); }
        boolean ended() throws Exception { return endedWhenTold.get(1, TimeUnit.SECONDS); }
    }

    /** A send to that site begun, its answer to come: the pointer stays on it until the site has the post. */
    static Sent posted(Fake to, String words) throws InterruptedException {
        Feedback.sendTo(to.uri());
        CompletableFuture<Feedback.Answer> answer = new CompletableFuture<>();
        CompletableFuture<Boolean> ended = new CompletableFuture<>();
        java.util.concurrent.atomic.AtomicReference<Feedback.Post> post = new java.util.concurrent.atomic.AtomicReference<>();
        post.set(Feedback.post(words, "", a -> {
            ended.complete(post.get() != null && post.get().ended);
            answer.complete(a);
        }));
        for (int i = 0; i < 500 && to.got.isEmpty(); i++) Thread.sleep(10);
        return new Sent(post.get(), answer, ended);
    }

    static void timeout(Sent past, Sent inside, Sent slowly, Fake silent, Fake slow, Fake trickle) throws Exception {
        out.println("--- 6. the timeout is the dial ---");
        HttpURLConnection c = Feedback.open(silent.uri());
        check("the connection waits " + LaunchNote.FEEDBACK_TIMEOUT_MS + " ms to connect and as long to be answered, the dial",
                c.getConnectTimeout() == LaunchNote.FEEDBACK_TIMEOUT_MS && c.getReadTimeout() == LaunchNote.FEEDBACK_TIMEOUT_MS,
                c.getConnectTimeout() + " and " + c.getReadTimeout());
        check("...is a POST that follows no redirect", c.getRequestMethod().equals("POST") && !c.getInstanceFollowRedirects());
        String late = "no answer in " + LaunchNote.FEEDBACK_TIMEOUT_MS / 1000 + " seconds";
        Feedback.Answer a = past.get();
        check("a site that says stored " + PAST_DIAL / 1000 + " s past the dial is not heard: could not send, " + late, !a.sent() && a.words().contains(late), a.words());
        check("...and the box is told only once the post has ended: never could not send while the words are on their way", past.ended());
        Feedback.Answer b = inside.get();
        check("a site that says stored " + INSIDE_DIAL / 1000 + " s inside the dial is heard: the wait is not shorter than the dial", b.sent() && !inside.post().cut, b.words());
        Feedback.Answer t = slowly.get();
        check("a site still answering at the dial, a byte at a time until " + PAST_DIAL / 1000 + " s past it, is cut there: could not send, " + late,
                !t.sent() && t.words().contains(late) && slowly.post().cut, t.words() + (slowly.post().cut ? "" : ", not cut"));
        check("...and its post had ended when the box was told: one post at a time", slowly.ended());
        check("...and each site had its one post", silent.got.size() == 1 && slow.got.size() == 1 && trickle.got.size() == 1,
                silent.got.size() + ", " + slow.got.size() + " and " + trickle.got.size());
        Feedback.Answer broke = Feedback.ending(null, new java.util.concurrent.CompletionException(new NoClassDefFoundError("javax/net/ssl/SSLContext")));
        check("a post that ended in an Error is told as could not send, the words kept, never left at Sending...", !broke.sent() && broke.words().startsWith("Could not send"), broke.words());
    }

    /* ----- 7 ----- */

    static void nothingReachesTheSite(Fake site, Fake silent, Fake slow, Fake trickle) throws Exception {
        out.println("--- 7. no harness reaches the site ---");
        check("the address is the brief's, over https", LaunchNote.FEEDBACK_ADDRESS.equals("https://beyond-compounding.com/api/feedback"));
        var sendTo = Feedback.class.getDeclaredMethod("sendTo", URI.class);
        int m = sendTo.getModifiers();
        check("the override is package-private: no player, property or file reaches it", !Modifier.isPublic(m) && !Modifier.isProtected(m) && !Modifier.isPrivate(m));
        List<URI> made = List.copyOf(Feedback.posted);
        List<URI> elsewhere = made.stream().filter(u -> !"127.0.0.1".equals(u.getHost())).toList();
        check("every post this run made went to this machine (" + made.size() + " posts)", made.size() >= 10 && elsewhere.isEmpty(), elsewhere.toString());
        Set<URI> fakes = Set.of(site.uri(), silent.uri(), slow.uri(), trickle.uri());
        long toFakes = made.stream().filter(fakes::contains).count();
        int had = site.got.size() + silent.got.size() + slow.got.size() + trickle.got.size();
        check("...and the loopback servers had every one made to them: " + toFakes + " made, " + had + " had", toFakes == had && had > 0);
        check("this run is no player's game", !Feedback.isPlayersGame());
        List<String> markers = new ArrayList<>(), launchers = new ArrayList<>();
        String marks = "Feedback." + "playersGame()", launches = "CityBuilderSim." + "main(", refers = "CityBuilderSim::" + "main";   // in two, so this file is not one of them
        try (Stream<Path> all = Files.walk(Path.of("src", "main", "java"))) {
            for (Path f : all.filter(q -> q.toString().endsWith(".java")).toList()) {
                String src = Files.readString(f);
                if (src.contains(marks)) markers.add(f.getFileName().toString());
                if (src.contains(launches) || src.contains(refers)) launchers.add(f.getFileName().toString());
            }
        }
        check("...for only CityBuilderSim.main, a player's launch, marks one", markers.equals(List.of("CityBuilderSim.java")), markers.toString());
        check("...and no source runs that main in its own JVM: no harness, bench or probe launches the game in-process", launchers.isEmpty(), launchers.toString());
        var mark = Feedback.class.getDeclaredMethod("playersGame");
        check("...and the mark is package-private, read from no property or file", !Modifier.isPublic(mark.getModifiers()) && !Modifier.isProtected(mark.getModifiers()));
        Feedback.sendTo(null);
        check("put back, the post goes to the address (nothing sent)", Feedback.to().toString().equals(LaunchNote.FEEDBACK_ADDRESS));
        Feedback.sendTo(NOWHERE);
        int before = Feedback.posted.size();
        Feedback.Answer refused = Feedback.send("A check aimed off this machine.", "");
        Feedback.sendTo(site.uri());
        check("outside a player's game a send aimed off this machine (" + NOWHERE.getHost() + ", as the address is) is refused and opens no connection",
                !refused.sent() && Feedback.posted.size() == before && refused.words().contains("only a player's game"), refused.words());
    }

    /* ----- 8 ----- */

    static void exeRuntime() throws Exception {
        out.println("--- 8. the exe's runtime can make the post ---");
        String bat = Files.readString(Path.of("Build EXE.bat"));
        Matcher modules = Pattern.compile("set \"MODULES=([^\"]+)\"").matcher(bat);
        Set<String> listed = new TreeSet<>(modules.find() ? List.of(modules.group(1).split(",")) : List.of());
        Properties pins = new Properties();
        try (var in = Files.newBufferedReader(Path.of("tools", "credits", "source-archives.properties"))) { pins.load(in); }
        check("the runtime is Java 21, where the https handshake's curves are jdk.crypto.ec's, not java.base's", pins.getProperty("runtime.javaVersion", "").startsWith("21"),
                pins.getProperty("runtime.javaVersion"));
        check("the exe's modules carry java.base (HttpURLConnection, TLS) and jdk.crypto.ec", listed.contains("java.base") && listed.contains("jdk.crypto.ec"), listed.toString());
        check("...and so does the jlink line the source README gives", pins.getProperty("runtime.jlink", "").contains(",jdk.crypto.ec"));
        check("the post needs no module the exe lacks: it is HttpURLConnection's, in java.base",
                HttpURLConnection.class.getModule().getName().equals("java.base") && !listed.contains("java.net.http"));
    }

    /* ----- 9 ----- */

    static void inACity() throws Exception {
        out.println("--- 9. in a city: the main menu's Send feedback opens the box in the middle column ---");
        LaunchNoteBench b = bench("city", true, WINDOWS[0]);
        b.press("OK");
        // A player's window raises the tutorial's offer at the founding; openCity skips it as a player would. FirstHourCheck 4 holds the offer itself.
        quietly(() -> b.openCity(Founding.defaults()));
        check("a city is open", b.cityOpen());
        b.menu();
        check("the pause box goes to the main menu and keeps Quit to desktop inside the window",
                b.hasButton("Main menu") && b.hasButton("Quit to desktop") && b.over("Quit to desktop").isEmpty());
        b.press("Main menu");
        check("the globe has Send feedback", b.hasButton("Send feedback"));
        check("Send feedback stands inside the window, over no other button and no word, beside the city's longest column",
                b.over("Send feedback").isEmpty(), b.over("Send feedback").toString());
        // SCW1 (MFT1): the version line under the city's column - Quit, its last button, stood over it at 1536 x 864 until then.
        long sizing = System.nanoTime();
        List<String> quitOver = b.over("Quit");
        check("at 1536 x 864 Quit, the city's column's last button, stands inside the window over no button and no word: the version line clears it",
                quitOver.isEmpty(), quitOver.toString());
        // TOUR2: the city's column is a row longer (the tutorial's), so at 1536 x 864 its gaps close as far as it needs, no further.
        check("at 1536 x 864 the version sits below the column, whose gaps close no further than the column needs: under the mockups', at least the least",
                b.versionBelowMenu() && b.menuGap() <= LaunchNoteBench.menuGapWide() && b.menuGap() >= LaunchNoteBench.menuGapLeast() && b.over("Quit").isEmpty(), "gap " + b.menuGap());
        // WIN1: 1366 x 690 and 625 went with 960 x 540: a window here is let be no smaller than 1280 x 720 where its screen holds that, as the bench's does.
        for (double[] small : new double[][] {{1366, 768}, {1366, 720}, {1280, 720}}) {
            b.size(small[0], small[1]);
            quitOver = b.over("Quit");
            check(String.format("...and at %.0f x %.0f Quit and the version fit without overlap", small[0], small[1]),
                    quitOver.isEmpty() && b.versionBelowMenu() && b.over("Send feedback").isEmpty(), quitOver + ", gap " + b.menuGap());
        }
        b.size(WINDOWS[1][0], WINDOWS[1][1]);
        check("...while at 1920 x 1080, with room, the column keeps the mockups' gap and Quit is clear",
                b.menuGap() == LaunchNoteBench.menuGapWide() && b.over("Quit").isEmpty() && b.versionBelowMenu(),
                b.menuGap() + " " + b.over("Quit"));
        b.size(WINDOWS[0][0], WINDOWS[0][1]);
        check("...and back at 1536 x 864 it is placed as before: Quit clear of the version line", b.over("Quit").isEmpty(), b.over("Quit").toString());
        out.printf("   The menu size cases took %.3f s%n", (System.nanoTime() - sizing) / 1e9);
        List<String> faults = b.faults();
        check("it fits in the footer beside Credits and the version: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
        b.press("Send feedback");
        check("it opens the box, in the middle column", b.screen().equals(LaunchNoteBench.feedbackScreen()) && !b.overBackdrop(), b.screen());
        faults = b.faults();
        check("the box fits there", faults.isEmpty(), faults.toString());
        b.press("Back");
        check("Back goes to the main menu", b.screen().equals("showMainMenu"), b.screen());
        inputLog(b);

        long desk = System.nanoTime();
        b.confirmFrom("Settings");
        check("the confirmation starts on Cancel", "Cancel".equals(b.focusedButton()), b.focusedButton());
        b.dialogKey(javafx.scene.input.KeyCode.TAB, true);
        check("Shift+Tab from Cancel stays in the confirmation, where Space can only act on its own buttons",
                "Confirm".equals(b.focusedButton()), b.focusedButton());
        b.dialogKey(javafx.scene.input.KeyCode.TAB, false);
        check("Tab from the last confirmation button returns to Cancel", "Cancel".equals(b.focusedButton()), b.focusedButton());
        b.dialogKey(javafx.scene.input.KeyCode.ESCAPE, false);
        check("closing the confirmation returns keyboard focus to the button underneath", "Settings".equals(b.focusedButton()), b.focusedButton());

        b.openLetter(new Notice("found:tool-steel", "From abroad: High-speed tool steel", List.of("The work is known abroad."), 6));
        check("a technology letter with no destination offers no Deal with this button", !b.hasButton("Deal with this →"));
        b.openLetter(new Notice("autobuild-land", "Automatic building bought a plot", List.of("You can see it in the Land office."), 7));
        check("a land purchase letter offers its Land office destination", b.hasButton("See the land office →"));
        out.printf("   Confirmation and letter cases took %.3f s%n", (System.nanoTime() - desk) / 1e9);
        b.close();
    }

    /* ----- 10 ----- */

    /** The letters the box gets, none of them the window's keys, and the menu's before and after it. */
    static final String IN_THE_BOX = "fury", BEFORE = "hjk", AFTER = "gnm";

    static void inputLog(LaunchNoteBench b) throws Exception {
        out.println("--- 10. a recorded city's input log keeps no key pressed in the box (REV-LN1) ---");
        check("fixture: the city is recorded, its input log open", b.record(5_000));
        b.keys(BEFORE);
        b.press("Send feedback");
        b.keys(IN_THE_BOX);
        check("fixture: the keys reached the box", b.typed().contains(IN_THE_BOX), b.typed());
        b.press("Back");
        b.keys(AFTER);
        List<String> keys = b.loggedKeys();
        check("the menu's keys are logged, before the box and after it, pressed and released",
                keys.stream().filter(k -> !k.isEmpty() && (BEFORE + AFTER).contains(k)).count() == 2L * (BEFORE + AFTER).length(), keys.toString());
        check("no key pressed in the box is: none of its letters, pressed or released",
                keys.stream().noneMatch(k -> !k.isEmpty() && IN_THE_BOX.contains(k)), keys.toString());
    }

    /* ----- the fixtures ----- */

    static int used = 0;

    static LaunchNoteBench bench(String label, boolean launched, double[] size) throws Exception {
        GameFiles files = GameFiles.scratch("launch-note-" + label + "-" + used++);
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        Game g = new Game(files);
        return quietly(() -> new LaunchNoteBench(g, launched, size[0], size[1]));
    }

    /** A loopback port nothing listens on. */
    static URI closedPort() throws IOException {
        int port;
        try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) { port = s.getLocalPort(); }
        return URI.create("http://127.0.0.1:" + port + "/api/feedback");
    }

    static <T> T quietly(java.util.concurrent.Callable<T> c) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { return c.call(); } finally { System.setOut(real); }
    }

    /** The site, faked on a loopback port: answers as told, after a hold, and keeps every post it had. */
    static final class Fake implements AutoCloseable {

        record Request(String method, String path, Map<String, List<String>> headers, String body) {
            String header(String name) {
                for (var e : headers.entrySet()) if (e.getKey() != null && e.getKey().equalsIgnoreCase(name)) return e.getValue().get(0);
                return null;
            }
        }

        final HttpServer server;
        final List<Request> got = new CopyOnWriteArrayList<>();
        final AtomicInteger elsewhereHits = new AtomicInteger();
        volatile int code = 200;
        volatile String answer = "{\"ok\": true}";
        volatile long holdMs = 0;
        /** When over 0, the answer is written a byte at a time across so many ms after the hold, each byte flushed. */
        volatile long trickleMs = 0;
        volatile URI location;

        Fake() throws IOException {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.setExecutor(Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "fake-site");
                t.setDaemon(true);
                return t;
            }));
            server.createContext("/api/feedback", this::feedback);
            server.createContext("/elsewhere", ex -> {
                elsewhereHits.incrementAndGet();
                reply(ex, 200, "{\"ok\": true}");
            });
            server.start();
        }

        URI uri() { return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/feedback"); }

        URI elsewhere() { return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/elsewhere"); }

        void answer(int code, String answer, long holdMs) {
            this.code = code;
            this.answer = answer;
            this.holdMs = holdMs;
        }

        private void feedback(HttpExchange ex) throws IOException {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            got.add(new Request(ex.getRequestMethod(), ex.getRequestURI().getPath(), Map.copyOf(ex.getRequestHeaders()), body));
            try {
                Thread.sleep(holdMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (location != null) ex.getResponseHeaders().add("Location", location.toString());
            try {
                if (trickleMs > 0) trickled(ex, code, answer, trickleMs);
                else reply(ex, code, answer);
            } catch (IOException gone) {
                // The client gave up first (6's silent and trickling sites): nothing to answer.
            }
        }

        private static void trickled(HttpExchange ex, int code, String answer, long overMs) throws IOException {
            byte[] b = answer.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(code, b.length);
            try (OutputStream o = ex.getResponseBody()) {
                for (byte x : b) {
                    o.write(x);
                    o.flush();
                    try {
                        Thread.sleep(overMs / b.length);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            ex.close();
        }

        private static void reply(HttpExchange ex, int code, String answer) throws IOException {
            byte[] b = answer.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(code, b.length == 0 ? -1 : b.length);
            if (b.length > 0) try (OutputStream o = ex.getResponseBody()) { o.write(b); }
            ex.close();
        }

        @Override public void close() { server.stop(0); }
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail == null || detail.isEmpty() ? "" : "  " + detail);
    }
}
