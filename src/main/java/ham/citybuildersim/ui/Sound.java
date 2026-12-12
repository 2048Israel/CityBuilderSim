package ham.citybuildersim.ui;

import ham.citybuildersim.Credits;
import ham.citybuildersim.GamePrefs;

import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * The game's sound (SND1): the one class that plays anything. The effects are AudioClips of the WAV files
 * tools.SoundEffects makes (a click, a building placed, a bond issued, a warning, a milestone), the music
 * MediaPlayers of the tracks Credits.SOUNDS lists, on shuffle, each at the volumes Settings keeps
 * (GamePrefs). The model never knows about it: the window and its screens call play() where the
 * player did something, and month() where a month landed.
 *
 * <p>WHY THIS EXISTS. Jerus, 2026-12-11: "i just realized the game has no sounds"; "yes queue it, shouldnt
 * be big right? just a single quick batch?". Before it the game had no audio code and no javafx-media.
 *
 * <p>SILENT UNLESS A PLAYER STARTED IT. Only CityBuilderSim.main calls {@link #playersGame()}, as it marks
 * Send feedback's, and no harness, bench or probe runs that main; so every window they make has a silent
 * Sound, which loads no media class, starts no thread and needs no audio device. Even a player's game is
 * silent on Monocle (the gate box's headless glass) or with -Dcbs.sound=off, which a session's smoke run of
 * the exe may pass.
 *
 * <p>NEVER ON THE SCREEN'S THREAD. A press hands its effect to this class's own daemon thread and returns:
 * the clips are made, the natives loaded and the tracks opened there. Its queue is short for effects, and
 * an effect that finds QUEUE_MOST waiting is dropped: a sound late is worse than none. The music's own
 * tasks (its start, the next track, its volume, the close) are never dropped (FRZ2): until then a burst of
 * clicks could drop the next track, and the music stopped for good.
 *
 * <p>A FAILURE IS SILENCE AND A LINE. A file missing from the build, or one the platform cannot play, says so
 * once in the log ("Sound: ...") and is not tried again; nothing is thrown. A track that fails is taken out
 * of the shuffle, and when none is left the music stops.
 */
public final class Sound {

    /* ----- the dials ----- */

    /** The least time between two clicks (ms): a press that bounces is one click. */
    static final long CLICK_GAP_MS = 60;

    /** The least time between two "placed" sounds (ms): a run of orders placed in one press is one sound. */
    static final long PLACED_GAP_MS = 300;

    /** The least time between two "bond issued" sounds (ms). */
    static final long BOND_GAP_MS = 600;

    /** The least time between two warnings (ms): at 50x a month passes in a tenth of a second, and the sting must not chatter. */
    static final long WARNING_GAP_MS = 8_000;

    /** The least time between two milestone chimes (ms). */
    static final long MILESTONE_GAP_MS = 3_000;

    /** A red alert stings again only after this many months without being red: one that flickers about its line is heard once. */
    static final int QUIET_MONTHS = 12;

    /** How many effects may wait for the sound thread; one more is dropped. The music's own tasks are not counted, and never dropped. */
    static final int QUEUE_MOST = 16;

    /** Where the effects are in the jar. */
    static final String EFFECTS = "/audio/effects/";

    /** The effects: each a WAV file under EFFECTS, and the least time between two of it. */
    public enum Effect {
        /** A press on anything that can be pressed. */
        CLICK("click", CLICK_GAP_MS),
        /** An order placed: a building, or a run of them. */
        PLACED("placed", PLACED_GAP_MS),
        /** Paper issued: a bond or a bill sold for cash. */
        BOND("bond", BOND_GAP_MS),
        /** A warning: an alert turned red, or a letter the clock stops for. */
        WARNING("warning", WARNING_GAP_MS),
        /** A milestone: the city past 1,000, 10,000, 100,000 or a million people. */
        MILESTONE("milestone", MILESTONE_GAP_MS);

        final String file;
        final long gapMs;

        Effect(String file, long gapMs) {
            this.file = file;
            this.gapMs = gapMs;
        }

        /** Its file in the jar. */
        public String resource() { return EFFECTS + file + ".wav"; }
    }

    /* ----- what plays ----- */

    /**
     * What turns an effect or a track into sound: JavaFX's media in a player's game; a harness's own records what it was asked, and can
     * fail as a missing device or a bad file would.
     */
    interface Speaker {
        /** One effect, at a gain from 0 to 1; throws when it cannot. */
        void effect(URL file, double gain) throws Exception;

        /** One effect loaded and not played, so the first press that wants it does not wait for it; throws when it cannot. */
        void prepare(URL file) throws Exception;

        /** A track started at a gain, the last stopped; `ended` runs when it ends, `failed` with the reason when it cannot play, on any thread. */
        void track(URL file, double gain, Runnable ended, Consumer<String> failed) throws Exception;

        /** The playing track's gain; 0 pauses it, more than 0 plays it on. */
        void trackGain(double gain);

        /** Everything stopped and let go. */
        void close();
    }

    /* ----- whose game this is ----- */

    /** Whether this JVM is a player's game: set by CityBuilderSim.main alone. */
    private static volatile boolean playersGame;

    /** Marks this JVM a player's game, whose windows may make sound. CityBuilderSim.main's alone. */
    public static void playersGame() {
        playersGame = true;
    }

    /** Whether a window may make sound: a player's game, not on Monocle's headless glass, and not turned off by -Dcbs.sound=off. */
    static boolean audibleHere(boolean players, Properties p) {
        return players
                && !"off".equalsIgnoreCase(p.getProperty("cbs.sound", ""))
                && !"Monocle".equalsIgnoreCase(p.getProperty("glass.platform", ""));
    }

    /** A window's sound: JavaFX's in a player's game, silent everywhere else. */
    static Sound forWindow() {
        if (!audibleHere(playersGame, System.getProperties())) return new Sound();
        ThreadPoolExecutor thread = thread(THREAD);
        List<Credits.SoundFile> music = new ArrayList<>();
        try {
            for (Credits.SoundFile f : Credits.sounds()) if (f.music()) music.add(f);
        } catch (RuntimeException e) {
            System.out.println("Sound: the sounds' list could not be read, so no music: " + e);
        }
        Sound s = new Sound(new Fx(), thread, () -> System.nanoTime() / 1_000_000, new Random(), music, Sound.class::getResource);
        s.prepare();
        if (CHECK.equalsIgnoreCase(System.getProperty("cbs.sound", ""))) s.hello();
        return s;
    }

    /**
     * Every effect loaded on the sound thread as the window opens, none played (FRZ2). The media natives and the files used to be read
     * at the first press, so the first click after a start came late: half a second after its press on an idle laptop, more than six
     * on a busy one, and in the main menu, where the first presses are.
     */
    void prepare() {
        if (speaker == null) return;
        run(() -> {
            for (Effect e : Effect.values()) {
                String file = e.resource();
                URL url = find.apply(file);
                if (url == null) {
                    fail(file, "it is not in this build");
                    continue;
                }
                try {
                    speaker.prepare(url);
                } catch (Throwable t) {
                    fail(file, String.valueOf(t));
                }
            }
        });
    }

    /**
     * -Dcbs.sound=check: the window, once made, plays the click and says in the log whether it did. A smoke run of the exe has no
     * hand to press anything, and the media natives load only with the first sound; this is its proof that they do.
     */
    static final String CHECK = "check";

    /** The click played without a press, and a line saying it played or why not: -Dcbs.sound=check's. */
    void hello() {
        if (speaker == null) return;
        String file = Effect.CLICK.resource();
        effect(() -> {
            URL url = find.apply(file);
            if (url == null) {
                fail(file, "it is not in this build");
                return;
            }
            try {
                speaker.effect(url, effectGain);
                say("the speaker is ready: " + file + " played at a gain of " + effectGain);
            } catch (Throwable t) {
                fail(file, String.valueOf(t));
            }
        });
    }

    /** The sound thread's name. */
    static final String THREAD = "cbs-sound";

    /**
     * The sound thread: one daemon, its queue unbounded so the music's own tasks always go in (FRZ2), each bounded by what asks:
     * the start once, a next track per play's end, one gain waiting (REV-FRZ2), the close once. The effects are kept to QUEUE_MOST
     * waiting by effect(), and once it is shut down a task is dropped.
     */
    static ThreadPoolExecutor thread(String name) {
        return new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, name);
            t.setDaemon(true);
            return t;
        });
    }

    /* ----- the state ----- */

    private final Speaker speaker;                       // null: silent
    private final Executor runner;
    private final LongSupplier clockMs;
    private final Random shuffle;
    private final List<Credits.SoundFile> tracks;
    private final Function<String, URL> find;

    private volatile double effectGain, musicGain;
    private final long[] lastPlayed = new long[Effect.values().length];
    private final Set<String> broken = ConcurrentHashMap.newKeySet();

    /** Effects handed to the sound thread and not yet begun: one past QUEUE_MOST is dropped (FRZ2). */
    private final AtomicInteger effectsWaiting = new AtomicInteger();

    /** Whether the playing track's gain waits on the sound thread already: one waits at most, and sets the latest (REV-FRZ2). */
    private final AtomicBoolean gainWaiting = new AtomicBoolean();

    /** The music: the shuffled tracks still to play, the one playing, and whether it has been started; the sound thread's alone. */
    private final Deque<Credits.SoundFile> bag = new ArrayDeque<>();
    private volatile Credits.SoundFile playing;
    private Credits.SoundFile lastTrack;
    /** How many plays the speaker has been asked for: a play's end counts only while it is the last (FRZ2); the sound thread's alone. */
    private long plays;
    private volatile boolean musicStarted;
    private boolean musicGone;

    /** The last line this said, for the harness. */
    volatile String lastSaid;

    /** A silent one: no speaker, no thread, nothing read. */
    private Sound() {
        this(null, Runnable::run, () -> 0, null, List.of(), s -> null);
    }

    /** One that plays through this speaker on this runner (SoundBench's with a recording speaker). */
    Sound(Speaker speaker, Executor runner, LongSupplier clockMs, Random shuffle, List<Credits.SoundFile> tracks, Function<String, URL> find) {
        this.speaker = speaker;
        this.runner = runner;
        this.clockMs = clockMs;
        this.shuffle = shuffle;
        this.tracks = List.copyOf(tracks);
        this.find = find;
        Arrays.fill(lastPlayed, Long.MIN_VALUE);
        levels(new GamePrefs());
    }

    /** Whether this makes any sound at all: false in every harness, bench and probe. */
    public boolean audible() {
        return speaker != null;
    }

    /* ----- the volumes ----- */

    /** A gain from 0 to 1 for a part's volume under the master, 0 when muted: the product squared, so the slider's middle sounds like the middle. */
    static double gain(boolean muted, int master, int part) {
        if (muted) return 0;
        double g = (Math.max(0, Math.min(100, master)) / 100.0) * (Math.max(0, Math.min(100, part)) / 100.0);
        return g * g;
    }

    /**
     * The volumes Settings keeps, taken at once: the playing track's too, by one task on the sound thread however often a slider
     * moves while the speaker is busy (REV-FRZ2: each move queued its own), which sets the gain as it is when the task begins.
     */
    void levels(GamePrefs p) {
        effectGain = gain(p.isSoundMuted(), p.getSoundMaster(), p.getSoundEffects());
        musicGain = gain(p.isSoundMuted(), p.getSoundMaster(), p.getSoundMusic());
        if (speaker == null || !musicStarted || !gainWaiting.compareAndSet(false, true)) return;
        if (!run(() -> {
            gainWaiting.set(false);
            speaker.trackGain(musicGain);
        })) gainWaiting.set(false);
    }

    double effectGain() { return effectGain; }
    double musicGain() { return musicGain; }

    /* ----- the effects ----- */

    /** An effect played, on the sound thread, unless it is silent, muted, played within its gap, or broken. Never throws, never waits. */
    public void play(Effect e) {
        if (speaker == null) return;
        double g = effectGain;
        if (g <= 0) return;
        String file = e.resource();
        if (broken.contains(file)) return;
        long now = clockMs.getAsLong();
        synchronized (lastPlayed) {
            long last = lastPlayed[e.ordinal()];
            if (last != Long.MIN_VALUE && now - last < e.gapMs) return;
            lastPlayed[e.ordinal()] = now;
        }
        effect(() -> {
            URL url = find.apply(file);
            if (url == null) {
                fail(file, "it is not in this build");
                return;
            }
            try {
                speaker.effect(url, g);
            } catch (Throwable t) {
                fail(file, String.valueOf(t));
            }
        });
    }

    /** A file that could not be played: said once, and never tried again. */
    private void fail(String file, String why) {
        if (broken.add(file)) say(file + " could not be played, so it stays silent: " + why);
    }

    private void say(String line) {
        lastSaid = "Sound: " + line;
        System.out.println(lastSaid);
    }

    /**
     * An effect's task on the sound thread, dropped when QUEUE_MOST effects already wait for it: a late sound is worth nothing. The
     * count is taken before the task goes in and given back as it begins, so a busy speaker holds QUEUE_MOST effects and no more.
     */
    private void effect(Runnable task) {
        if (effectsWaiting.incrementAndGet() > QUEUE_MOST) {
            effectsWaiting.decrementAndGet();
            return;
        }
        if (!run(() -> {
            effectsWaiting.decrementAndGet();
            task.run();
        })) effectsWaiting.decrementAndGet();
    }

    /**
     * A task on the sound thread, the music's own as they are (FRZ2): never dropped while the thread runs, its queue being unbounded;
     * refused once it is shut down. True if it went in.
     */
    private boolean run(Runnable task) {
        try {
            runner.execute(() -> {
                try {
                    task.run();
                } catch (Throwable t) {
                    say("a sound failed: " + t);
                }
            });
            return true;
        } catch (RuntimeException refused) {
            // Shut down, or a bench's runner that refuses: nothing more is played.
            return false;
        }
    }

    /* ----- the music ----- */

    /** The music started, once, on shuffle: every track once before any plays again, never the same twice running. Nothing without tracks. */
    void music() {
        if (speaker == null || tracks.isEmpty() || musicStarted) return;
        musicStarted = true;
        run(this::next);
    }

    /** The next track played: the first of the bag that is not broken, the bag dealt again when it is empty; silence when every track is broken. */
    private void next() {
        for (int tries = 0; tries <= tracks.size(); tries++) {
            if (bag.isEmpty()) deal();
            if (bag.isEmpty()) break;
            Credits.SoundFile t = bag.poll();
            URL url = find.apply(t.resource());
            if (url == null) {
                fail(t.resource(), "it is not in this build");
                continue;
            }
            playing = t;
            lastTrack = t;
            long play = ++plays;
            try {
                // A play's end or failure moves the music on only while that play is still the one playing (FRZ2): one told late,
                // after a failure has already moved it on, would cut the next track short.
                speaker.track(url, musicGain, () -> run(() -> {
                    if (plays == play) next();
                }), why -> run(() -> {
                    fail(t.resource(), why);
                    if (plays == play) next();
                }));
                return;
            } catch (Throwable e) {
                fail(t.resource(), String.valueOf(e));
            }
        }
        playing = null;
        if (!musicGone) {
            musicGone = true;
            say("no track can be played, so there is no music");
        }
    }

    /** The tracks not broken, shuffled into the bag; the one just played never first, so none plays twice running. */
    private void deal() {
        List<Credits.SoundFile> live = new ArrayList<>();
        for (Credits.SoundFile t : tracks) if (!broken.contains(t.resource())) live.add(t);
        Collections.shuffle(live, shuffle);
        if (live.size() > 1 && live.get(0).equals(lastTrack)) Collections.swap(live, 0, 1 + shuffle.nextInt(live.size() - 1));
        bag.addAll(live);
    }

    /** The track playing, or null. */
    Credits.SoundFile playing() { return playing; }

    /** Whether the build lists any music (Credits.SOUNDS): Settings says so under the Music volume when it does not. */
    static boolean musicListed() {
        try {
            for (Credits.SoundFile f : Credits.sounds()) if (f.music()) return true;
        } catch (RuntimeException e) {
            // An unreadable list is no music, as forWindow() finds it.
        }
        return false;
    }

    /** Everything stopped, as the window closes. */
    void close() {
        if (speaker == null) return;
        run(speaker::close);
        if (runner instanceof ThreadPoolExecutor t) t.shutdown();
    }

    /**
     * Whether a press on this node is a press on something pressable, it or a parent: a button that is not disabled, or a node the game
     * marks with the hand cursor (its chips, tiles and rows). The window's click (SND1) asks.
     */
    static boolean pressable(javafx.scene.Node n) {
        for (javafx.scene.Node at = n; at != null; at = at.getParent()) {
            if (at instanceof javafx.scene.control.ButtonBase b) return !b.isDisabled();
            if (at.getCursor() == javafx.scene.Cursor.HAND) return !at.isDisabled();
        }
        return false;
    }

    /* ----- the month's news ----- */

    private int heardMonth = Integer.MIN_VALUE;
    private boolean fresh = true;
    private final Map<Object, Integer> redSeen = new HashMap<>();
    private String milestoneHeard;

    /** What the last month heard was handed as red, and its news (null for none): the harness's reading. */
    private List<Object> redsHeard = List.of();
    private Effect newsHeard;

    /** The month the window last heard, Integer.MIN_VALUE before the first. */
    int heardMonth() { return heardMonth; }

    /** The reds the last month heard was handed. */
    List<Object> redsHeard() { return redsHeard; }

    /** The last month heard's news: MILESTONE, WARNING, or null for none (a first month, or nothing new); muted, it is still decided, and not played. */
    Effect newsHeard() { return newsHeard; }

    /**
     * A month landed: a milestone not heard before chimes, else an alert red now that was not red in the last QUIET_MONTHS months stings.
     * Once a month, however often the window redraws in it; the first month of a city (founded, or loaded) only listens, so opening one
     * plays nothing. The readings are asked for only when the month is new and the sound is audible: a silent window reads nothing.
     */
    void month(int month, Supplier<Collection<?>> reds, Supplier<String> milestone) {
        if (speaker == null || month == heardMonth) return;
        heardMonth = month;
        boolean sting = false;
        List<Object> handed = new ArrayList<>(reds.get());
        redsHeard = List.copyOf(handed);
        for (Object kind : handed) {
            Integer was = redSeen.put(kind, month);
            if (!fresh && (was == null || month - was > QUIET_MONTHS)) sting = true;
        }
        String m = milestone.get();
        boolean chime = !fresh && m != null && !m.equals(milestoneHeard);
        if (m != null) milestoneHeard = m;
        fresh = false;
        newsHeard = chime ? Effect.MILESTONE : sting ? Effect.WARNING : null;
        if (newsHeard != null) play(newsHeard);
    }

    /** Another city is on screen: nothing of the last one's news is this one's. */
    void forget() {
        heardMonth = Integer.MIN_VALUE;
        fresh = true;
        redSeen.clear();
        milestoneHeard = null;
        redsHeard = List.of();
        newsHeard = null;
    }

    /* ----- JavaFX's speaker ----- */

    /**
     * The real one, on the sound thread alone: AudioClips kept by file, one MediaPlayer at a time. Its classes are loaded only when a
     * player's game makes one, so no harness loads javafx.scene.media or its natives.
     */
    private static final class Fx implements Speaker {

        private final Map<URL, javafx.scene.media.AudioClip> clips = new HashMap<>();
        private javafx.scene.media.MediaPlayer player;

        @Override
        public void effect(URL file, double gain) {
            clip(file).play(gain);
        }

        @Override
        public void prepare(URL file) {
            clip(file);
        }

        /** The file's clip, made (and the natives loaded, the first time) when it is first wanted. */
        private javafx.scene.media.AudioClip clip(URL file) {
            return clips.computeIfAbsent(file, f -> new javafx.scene.media.AudioClip(f.toExternalForm()));
        }

        @Override
        public void track(URL file, double gain, Runnable ended, Consumer<String> failed) {
            stopTrack();
            javafx.scene.media.MediaPlayer p = new javafx.scene.media.MediaPlayer(new javafx.scene.media.Media(file.toExternalForm()));
            player = p;
            p.setVolume(gain);
            p.setOnEndOfMedia(ended);
            p.setOnError(() -> failed.accept(String.valueOf(p.getError())));
            if (gain > 0) p.play();
        }

        @Override
        public void trackGain(double gain) {
            if (player == null) return;
            player.setVolume(gain);
            if (gain <= 0) player.pause();
            else if (player.getStatus() != javafx.scene.media.MediaPlayer.Status.PLAYING) player.play();
        }

        @Override
        public void close() {
            stopTrack();
            for (javafx.scene.media.AudioClip c : clips.values()) c.stop();
            clips.clear();
        }

        private void stopTrack() {
            if (player == null) return;
            player.setOnEndOfMedia(null);
            player.setOnError(null);
            player.dispose();
            player = null;
        }
    }
}
