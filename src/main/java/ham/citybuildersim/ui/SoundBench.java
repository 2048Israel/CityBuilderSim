package ham.citybuildersim.ui;

import ham.citybuildersim.Credits;
import ham.citybuildersim.GamePrefs;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * A Sound with an ear for a speaker (SND1): SoundCheck's way into ui.Sound, which plays nothing outside a player's game. The ear writes
 * down every effect and track it is asked for, the gain and the thread that asked, and fails as a missing device or a bad file would;
 * the clock is the bench's own, moved by hand, so a gap is crossed or not as the check says. It can stand in for a window's Sound too
 * (into()), so the window's own hooks - the press, the order placed, the bond sold, the month - are heard as they are made.
 *
 * <p>WHY THIS EXISTS. Sound's playing is package-private and its window's one is silent in every harness by design; this is the one
 * door to both, as the other benches are to their screens.
 */
public final class SoundBench {

    /** One thing the ear was asked: "effect", "track", "gain" or "close", the file under /audio/ (or ""), the gain, the asking thread. */
    public record Heard(String what, String file, double gain, String thread) { }

    /** A speaker that plays nothing and remembers everything; told which files fail, now or once started. */
    public static final class Ear implements Sound.Speaker {

        public final List<Heard> heard = new CopyOnWriteArrayList<>();
        /** Every ask it threw at, as heard: a file tried again shows twice (REV-FRZ2). */
        public final List<Heard> refused = new CopyOnWriteArrayList<>();
        private final Set<String> failing = ConcurrentHashMap.newKeySet();
        private volatile Runnable ended;
        private volatile Consumer<String> failed;
        /** Every play's end, in the order the plays were asked for: one told late (FRZ2). */
        private final List<Runnable> ends = new CopyOnWriteArrayList<>();
        private volatile CountDownLatch hold, held;

        /** Whether the held effect is waiting on the sound thread now. */
        public volatile boolean waiting;

        /** This file (its path under /audio/) throws when it is asked for, as a file the platform cannot open. */
        public void failOn(String file) { failing.add(file); }

        /** The next effect waits on the sound thread until let go: a busy speaker. */
        public void holdNext() { hold = new CountDownLatch(1); }

        /** The held effect let go. */
        public void letGo() {
            for (CountDownLatch h : new CountDownLatch[] {hold, held}) if (h != null) h.countDown();
            hold = null;
        }

        /** The playing track ends, as MediaPlayer tells it. */
        public void end() { Runnable r = ended; if (r != null) r.run(); }

        /** The end of the play asked for `k`th (from 0) told now, as a MediaPlayer's end already on its way when the music moved on (FRZ2). */
        public void endOf(int k) { ends.get(k).run(); }

        /** The playing track fails while it plays, as MediaPlayer's onError tells it. */
        public void breakTrack(String why) { Consumer<String> f = failed; if (f != null) f.accept(why); }

        /** The files asked for by this kind, in order. */
        public List<String> files(String what) {
            List<String> out = new ArrayList<>();
            for (Heard h : heard) if (h.what().equals(what)) out.add(h.file());
            return out;
        }

        @Override
        public void effect(URL file, double gain) throws Exception {
            CountDownLatch h = hold;
            if (h != null) {
                held = h;
                hold = null;
                waiting = true;
                try {
                    h.await(10, TimeUnit.SECONDS);
                } finally {
                    waiting = false;
                }
            }
            String f = name(file);
            refuse("effect", f, gain, "play");
            heard.add(new Heard("effect", f, gain, Thread.currentThread().getName()));
        }

        @Override
        public void prepare(URL file) throws Exception {
            String f = name(file);
            refuse("prepare", f, 0, "open");
            heard.add(new Heard("prepare", f, 0, Thread.currentThread().getName()));
        }

        @Override
        public void track(URL file, double gain, Runnable ended, Consumer<String> failed) throws Exception {
            String f = name(file);
            refuse("track", f, gain, "open");
            this.ended = ended;
            this.failed = failed;
            ends.add(ended);
            heard.add(new Heard("track", f, gain, Thread.currentThread().getName()));
        }

        @Override
        public void trackGain(double gain) { heard.add(new Heard("gain", "", gain, Thread.currentThread().getName())); }

        @Override
        public void close() { heard.add(new Heard("close", "", 0, Thread.currentThread().getName())); }

        /** A failing file's ask, remembered and thrown at, as the platform does when it cannot use a file. */
        private void refuse(String what, String f, double gain, String verb) {
            if (!failing.contains(f)) return;
            refused.add(new Heard(what, f, gain, Thread.currentThread().getName()));
            throw new IllegalStateException("the bench's speaker cannot " + verb + " " + f);
        }

        private static String name(URL u) {
            String s = u.toExternalForm();
            int at = s.lastIndexOf("/audio/");
            return at < 0 ? s : s.substring(at + "/audio/".length());
        }
    }

    final Sound sound;
    public final Ear ear = new Ear();
    private final long[] now = {1_000_000};
    private final ThreadPoolExecutor thread;

    /**
     * A Sound with the ear: these tracks, the files of these names (under /audio/) missing from the build and every other found where
     * the jar keeps it (music the bench's own place), the shuffle seeded. On a thread of its own (named `threadName`) when one is given,
     * else every sound played on the caller's thread as it is asked, which a check reads at once.
     */
    public SoundBench(List<Credits.SoundFile> tracks, Set<String> missing, long seed, String threadName) {
        thread = threadName == null ? null : Sound.thread(threadName);
        Executor runner = thread == null ? Runnable::run : thread;
        Function<String, URL> find = r -> {
            String f = r.startsWith("/audio/") ? r.substring("/audio/".length()) : r;
            if (missing.contains(f)) return null;
            if (f.startsWith("effects/")) return Sound.class.getResource(r);
            try {
                return URI.create("file:/bench/audio/" + f).toURL();
            } catch (Exception e) {
                return null;
            }
        };
        sound = new Sound(ear, runner, () -> now[0], new Random(seed), tracks, find);
    }

    /** A bench with no music, nothing missing, on the caller's thread. */
    public SoundBench() { this(List.of(), Set.of(), 1, null); }

    /** A music row as Credits reads one: the file under /audio/, its title, the rest the bench's. */
    public static Credits.SoundFile track(String file, String title) {
        return new Credits.SoundFile(file, true, title, "the bench", "none", "nowhere");
    }

    /* ----- the hand on the Sound ----- */

    public void play(Sound.Effect e) { sound.play(e); }
    public void advance(long ms) { now[0] += ms; }
    public void levels(GamePrefs p) { sound.levels(p); }
    public double effectGain() { return sound.effectGain(); }
    public double musicGain() { return sound.musicGain(); }
    public void music() { sound.music(); }
    public String playing() { Credits.SoundFile f = sound.playing(); return f == null ? null : f.title(); }
    public void month(int month, Collection<?> reds, String milestone) { sound.month(month, () -> reds, () -> milestone); }
    public void forget() { sound.forget(); }
    public int heardMonth() { return sound.heardMonth(); }
    /** The reds the last month heard was handed, as their names. */
    public List<String> redsHeard() { List<String> out = new ArrayList<>(); for (Object k : sound.redsHeard()) out.add(String.valueOf(k)); return out; }
    /** The last month heard's news: "MILESTONE", "WARNING", or null for none. */
    public String newsHeard() { return sound.newsHeard() == null ? null : sound.newsHeard().name(); }
    public String lastSaid() { return sound.lastSaid; }
    public boolean audible() { return sound.audible(); }
    public void close() { sound.close(); }
    /** What -Dcbs.sound=check does as the window opens: the click, and a line. */
    public void hello() { sound.hello(); }
    /** What every audible window does as it opens (FRZ2): each effect loaded, none played. */
    public void prepare() { sound.prepare(); }

    /** Whether the bench's own thread has done all it was given, within `ms`. */
    public boolean drained(long ms) throws InterruptedException {
        if (thread == null) return true;
        long until = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ms);
        CountDownLatch done = new CountDownLatch(1);
        try {
            thread.execute(done::countDown);
        } catch (java.util.concurrent.RejectedExecutionException stopped) {
            return thread.awaitTermination(Math.max(0, until - System.nanoTime()), TimeUnit.NANOSECONDS);
        }
        return done.await(Math.max(0, until - System.nanoTime()), TimeUnit.NANOSECONDS);
    }

    /* ----- Sound's dials and rules, for the check to assert against ----- */

    public static double gain(boolean muted, int master, int part) { return Sound.gain(muted, master, part); }
    public static boolean audibleHere(boolean players, Properties p) { return Sound.audibleHere(players, p); }
    /** Whether a window made in this JVM would make sound. */
    public static boolean windowAudible() { return Sound.forWindow().audible(); }
    public static boolean musicListed() { return Sound.musicListed(); }
    public static String threadName() { return Sound.THREAD; }
    public static String checkWord() { return Sound.CHECK; }
    public static long gapMs(Sound.Effect e) { return e.gapMs; }
    public static int quietMonths() { return Sound.QUIET_MONTHS; }
    public static int queueMost() { return Sound.QUEUE_MOST; }
    /** The effect's file under /audio/. */
    public static String file(Sound.Effect e) { return e.resource().substring("/audio/".length()); }

    /* ----- a window's Sound ----- */

    /** A window's own Sound, before a bench swaps it: whether it would make sound. */
    public static boolean windowsOwnAudible(FrameBench f) throws Exception { return FollowBench.fx(() -> f.ui.sound.audible()); }

    /** A window's own Sound's gains, effects then music: what the prefs it started with set (UserInterface.start()). */
    public static double[] windowsOwnGains(FrameBench f) throws Exception {
        return FollowBench.fx(() -> new double[] {f.ui.sound.effectGain(), f.ui.sound.musicGain()});
    }

    /** This bench's Sound put in the window's place, on the FX thread, so its hooks are heard. */
    public SoundBench into(FrameBench f) throws Exception {
        FollowBench.fx(() -> { f.ui.sound = sound; return null; });
        return this;
    }

    /** The clock's speed a month is landed at: a month a second, so the clock is stopped inside the next. */
    static final double CLOCK_SPEED = 5;

    /**
     * One month landed by the window's own clock, as the play button runs it, and the clock stopped once it has: the redraw the landing
     * asks for is the clock's own. The month landed, or the one it stood at when none did within `ms`.
     */
    public static int clockOneMonth(FrameBench f, long ms) throws Exception {
        int from = FollowBench.fx(() -> f.ui.game.getMonth());
        FollowBench.fx(() -> {
            for (int i = 0; i < UserInterface.SPEEDS.length; i++) if (UserInterface.SPEEDS[i] == CLOCK_SPEED) f.ui.speedIndex = i;
            f.ui.clockRunning = true;
            return null;
        });
        long until = System.currentTimeMillis() + ms;
        int now = from;
        while (now == from && System.currentTimeMillis() < until) {
            Thread.sleep(5);
            now = FollowBench.fx(() -> f.ui.game.getMonth());
        }
        FollowBench.fx(() -> { f.ui.clockRunning = false; return null; });
        return FollowBench.fx(() -> f.ui.game.getMonth());
    }

    /** Whether this Sound has heard `month` within `ms`: the clock's frame draws a landed month once the clock stops. */
    public boolean hears(int month, long ms) throws InterruptedException {
        long until = System.currentTimeMillis() + ms;
        while (sound.heardMonth() != month && System.currentTimeMillis() < until) Thread.sleep(10);
        return sound.heardMonth() == month;
    }

    /** The alert kinds the model has red now, measured afresh: what the window's row should hand the sound. */
    public static List<String> modelReds(FrameBench f) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.Alerts.Alert a : f.ui.game.getAlerts().view(f.ui.game).row()) if (a.isBad()) out.add(String.valueOf(a.kind()));
            return out;
        });
    }

    /** A press of this mouse button on the first shown, enabled button on the window, through the scene's filters; its words, or null. */
    public static String pressButton(FrameBench f, MouseButton which) throws Exception {
        return FollowBench.fx(() -> {
            Button[] at = {null};
            FrameBench.walk(f.ui.frame.ground.getScene().getRoot(), k -> {
                if (at[0] == null && k instanceof Button b && PagePictures.shown(b) && !b.isDisabled()) at[0] = b;
            });
            if (at[0] == null) return null;
            Event.fireEvent(at[0], press(at[0], which));
            at[0].disarm();     // pressed, never released: nothing fires
            letGo(f);
            return at[0].getText();
        });
    }

    /** A primary press on the window's ground, where nothing can be pressed. */
    public static void pressGround(FrameBench f) throws Exception {
        FollowBench.fx(() -> { Event.fireEvent(f.ui.frame.ground, press(f.ui.frame.ground, MouseButton.PRIMARY)); letGo(f); return null; });
    }

    /**
     * The pointer moved with no button down, as the window lets a press go that it never saw released (UserInterface.letAllGo()): else
     * the press would hold the clock's redraw for ever.
     */
    private static void letGo(FrameBench f) {
        Node at = f.ui.frame.ground;
        Event.fireEvent(at, new MouseEvent(MouseEvent.MOUSE_MOVED, 0, 0, 0, 0, MouseButton.NONE, 0,
                false, false, false, false, false, false, false, true, false, true, null));
    }

    /** Whether the window's click rule takes a press on a fresh node like this: a disabled button, a hand, a bare label. */
    public static boolean pressable(Node n) { return Sound.pressable(n); }

    private static MouseEvent press(Node n, MouseButton which) {
        javafx.geometry.Bounds b = n.getLayoutBounds();
        return new MouseEvent(MouseEvent.MOUSE_PRESSED, b.getCenterX(), b.getCenterY(), 0, 0, which, 1,
                false, false, false, false, which == MouseButton.PRIMARY, false, which == MouseButton.SECONDARY, true, false, true, null);
    }

    /* ----- Settings ----- */

    /** Settings opened as its menu opens it. */
    public static void openSettings(FrameBench f) throws Exception { FollowBench.fx(() -> { f.ui.showSettingsMenu(); return null; }); }

    /** The window's prefs, as it holds them now. */
    public static GamePrefs prefs(FrameBench f) throws Exception { return FollowBench.fx(() -> f.ui.prefs); }

    /** The volumes' sliders on show, their values top to bottom. */
    public static List<Double> sliders(FrameBench f) throws Exception {
        return FollowBench.fx(() -> {
            List<Double> out = new ArrayList<>();
            FrameBench.walk(root(f), k -> { if (k instanceof Slider s && volume(s)) out.add(s.getValue()); });
            return out;
        });
    }

    /** The volume slider at this index (VOLUMES') moved to `value`, let go as a hand lets go of it. */
    public static void slide(FrameBench f, int index, double value) throws Exception {
        FollowBench.fx(() -> {
            List<Slider> all = new ArrayList<>();
            FrameBench.walk(root(f), k -> { if (k instanceof Slider s && volume(s)) all.add(s); });
            Slider s = all.get(index);
            s.setValueChanging(true);
            s.setValue(value);
            s.setValueChanging(false);
            return null;
        });
    }

    /** The words shown on the window, labels and buttons, top to bottom. */
    public static List<String> words(FrameBench f) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(root(f), k -> {
                if (k instanceof Label l && PagePictures.shown(l) && l.getText() != null) out.add(l.getText());
                else if (k instanceof Button b && PagePictures.shown(b) && b.getText() != null) out.add(b.getText());
            });
            return out;
        });
    }

    /** The toggle after the label saying `name` fired, as a click fires it; false when there is none. */
    public static boolean toggle(FrameBench f, String name) throws Exception {
        return FollowBench.fx(() -> {
            Button[] at = {null};
            boolean[] seen = {false};
            FrameBench.walk(root(f), k -> {
                if (at[0] != null || !PagePictures.shown(k)) return;
                if (k instanceof Label l && name.equals(l.getText())) seen[0] = true;
                else if (seen[0] && k instanceof Button b && ("ON".equals(b.getText()) || "OFF".equals(b.getText()))) at[0] = b;
            });
            if (at[0] == null) return false;
            at[0].fire();
            return true;
        });
    }

    /** The volumes' names in Settings, as their rows say them. */
    public static final List<String> VOLUMES = List.of("Volume", "Music", "Effects");

    /** Whether a slider is one of Settings' volumes on show: its row's first words name one. */
    private static boolean volume(Slider s) {
        return PagePictures.shown(s) && s.getParent() instanceof javafx.scene.layout.HBox row && !row.getChildren().isEmpty()
                && row.getChildren().get(0) instanceof Label l && VOLUMES.contains(l.getText());
    }

    private static Parent root(FrameBench f) { return f.ui.frame.ground.getScene().getRoot(); }
}
