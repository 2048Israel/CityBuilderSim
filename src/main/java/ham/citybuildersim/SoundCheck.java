package ham.citybuildersim;

import ham.citybuildersim.tools.SoundEffects;
import ham.citybuildersim.ui.BorrowBench;
import ham.citybuildersim.ui.BorrowBench.On;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.FundingBench;
import ham.citybuildersim.ui.Sound;
import ham.citybuildersim.ui.SoundBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;

/**
 * SND1's harness: the game's first sound - the effects tools.SoundEffects makes, the list that credits them, the volumes Settings keeps,
 * and ui.Sound, which plays them through a speaker that here only writes down what it is asked (SoundBench's ear).
 *
 * What it has to prove:
 *   1. Every effect is in the build, a short, quiet 16-bit mono WAV at 44.1 kHz that starts and ends in silence, and the generator in
 *      the repository makes the same bytes again.
 *   2. Every audio file has its row in audio/credits.tsv with a licence, and every row its file; docs/notes/audio.md names each with its
 *      licence; the Credits page has "The sounds", naming each effect.
 *   3. The volumes: the defaults, kept to 0-100, written and read back on scratch (a file without them reads the defaults), and the gain
 *      they make: 0 muted, the product squared, never above 1.
 *   4. A file missing or unplayable is silence and one line, never thrown and never tried again; a track that cannot open or fails while
 *      it plays gives way to the next, and when none can play the music stops with a line.
 *   5. The shuffle: every track once before any plays again, never the same twice running; a track that ends is followed by the next.
 *   6. The gaps: an effect again inside its gap is one sound, past it two; muted, nothing is asked of the speaker.
 *   7. Never on the caller's thread: the speaker is asked on the sound thread, and a press while it is busy returns at once, a full queue
 *      dropping effects that do not fit, never the music's own tasks, and a slider's moves meanwhile one volume task (FRZ2). Every
 *      effect loaded as the window opens; one that cannot load is tried once and said once.
 *   8. The month: a city's first month only listens; an alert new to red stings once, again only after QUIET_MONTHS months quiet; a new
 *      milestone chimes, over a sting; once a month; another city forgets the last one's news.
 *   9. Silent by default: a window made in a harness is silent, as is a player's game on Monocle or with -Dcbs.sound=off; no sound thread
 *      runs in this JVM; only CityBuilderSim.main marks a player's game. -Dcbs.sound=check plays the click unpressed and says whether
 *      it played: a smoke run's proof that the media natives load.
 *  10. The window's hooks, heard through the ear: the window starts at the volumes kept with the game (written to the town's scratch
 *      before it opens); a primary press on a button clicks, other presses do not; an order placed, a bond sold for a run, plots bought
 *      on a bond, a letter's toast, Borrow pressed; the first month only listened to, and a month landed by the window's own clock heard
 *      with exactly the reds the model has.
 *  11. Settings: the mute and the three volumes at the kept values, a note while the build has no music, and a change written to the
 *      city's scratch folder.
 *
 * WHY THIS EXISTS. SND1 (Jerus, 2026-12-11: "i just realized the game has no sounds"). Every window a harness makes is silent, so
 * nothing else in the suite would see a sound go missing, play on the screen's thread, or play at all where it must not.
 */
public class SoundCheck {

    static int fails = 0;

    private static final PrintStream out = System.out;

    /** The longest an effect may be (s): a sound longer than this is music, not an answer to a press. */
    static final double LONGEST_EFFECT_S = 2.0;

    /** The most the first and last samples may be, as a share of full scale: a fade, not a step the speaker ticks on. */
    static final double EDGE_MOST = 0.002;

    public static void main(String[] args) throws Exception {
        try {
            effects();
            list();
            volumes();
            failures();
            shuffle();
            gaps();
            thread();
            month();
            silence();
            String cannot = FrameBench.startJavaFx();
            if (cannot != null) out.println("--- 10, 11: skipped, JavaFX cannot start here (" + cannot + ") ---");
            else window();
            noSoundThread();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "SoundCheck: all OK" : "SoundCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1 ----- */

    static void effects() throws Exception {
        out.println("--- 1. every effect is in the build, short, quiet and the generator's own ---");
        check("the generator makes exactly the window's effects, by the same names",
                SoundEffects.NAMES.equals(Arrays.stream(Sound.Effect.values()).map(e -> SoundBench.file(e).replace("effects/", "").replace(".wav", "")).toList()));
        for (Sound.Effect e : Sound.Effect.values()) {
            String on = e + " (" + e.resource() + "): ";
            byte[] wav;
            try (var in = Sound.class.getResourceAsStream(e.resource())) {
                wav = in == null ? null : in.readAllBytes();
            }
            check(on + "it is in the build", wav != null);
            if (wav == null) continue;
            Wav w = Wav.read(wav);
            check(on + "a PCM WAV, 16-bit, mono, at " + SoundEffects.RATE + " Hz", w != null && w.pcm && w.bits == 16 && w.channels == 1 && w.rate == SoundEffects.RATE,
                    String.valueOf(w));
            if (w == null) continue;
            double seconds = w.samples.length / (double) w.rate;
            check(on + String.format("short: %.3f s, at most %.1f", seconds, LONGEST_EFFECT_S), seconds > 0 && seconds <= LONGEST_EFFECT_S);
            check(on + String.format("quiet: its loudest at %.3f of full scale, at most the generator's %.2f", w.peak(), SoundEffects.PEAK_MOST),
                    w.peak() > 0 && w.peak() <= SoundEffects.PEAK_MOST + 1.0 / 32_767);
            check(on + "it starts and ends in silence (a fade, no step to tick on)",
                    Math.abs(w.samples[0]) <= EDGE_MOST && Math.abs(w.samples[w.samples.length - 1]) <= EDGE_MOST);
            check(on + "tools.SoundEffects makes it again byte for byte", Arrays.equals(wav, SoundEffects.wav(e.toString().toLowerCase())));
        }
        byte[] one = SoundEffects.wav("bond"), two = SoundEffects.wav("bond");
        check("the generator is the same twice running (no clock, no unseeded noise)", Arrays.equals(one, two));
    }

    /** A WAV file's format and its samples in -1 to 1; null when it is not a RIFF WAVE. */
    record Wav(boolean pcm, int channels, int rate, int bits, double[] samples) {
        static Wav read(byte[] b) {
            ByteBuffer in = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
            if (b.length < 44 || !new String(b, 0, 4).equals("RIFF") || !new String(b, 8, 4).equals("WAVE")) return null;
            int at = 12, format = 0, channels = 0, rate = 0, bits = 0;
            double[] samples = null;
            while (at + 8 <= b.length) {
                String id = new String(b, at, 4);
                int size = in.getInt(at + 4);
                if (id.equals("fmt ")) {
                    format = in.getShort(at + 8);
                    channels = in.getShort(at + 10);
                    rate = in.getInt(at + 12);
                    bits = in.getShort(at + 22);
                } else if (id.equals("data") && bits == 16) {
                    samples = new double[size / 2];
                    for (int i = 0; i < samples.length; i++) samples[i] = in.getShort(at + 8 + 2 * i) / 32_767.0;
                }
                at += 8 + size + (size & 1);
            }
            return samples == null ? null : new Wav(format == 1, channels, rate, bits, samples);
        }

        double peak() {
            double most = 0;
            for (double s : samples) most = Math.max(most, Math.abs(s));
            return most;
        }

        @Override public String toString() { return "format " + (pcm ? "PCM" : "not PCM") + ", " + channels + " channels, " + rate + " Hz, " + bits + " bits"; }
    }

    /* ----- 2 ----- */

    static void list() throws Exception {
        out.println("--- 2. every sound is listed with its licence, and credited ---");
        List<Credits.SoundFile> rows = Credits.sounds();
        Set<String> listed = new TreeSet<>();
        for (Credits.SoundFile f : rows) listed.add(f.file());
        check("the list has one row a file, no file twice (" + rows.size() + " rows)", listed.size() == rows.size() && !rows.isEmpty());
        Set<String> inTree = new TreeSet<>();
        Path audio = Path.of("src", "main", "resources", "audio");
        try (Stream<Path> all = Files.walk(audio)) {
            for (Path p : all.filter(Files::isRegularFile).toList()) {
                String f = audio.relativize(p).toString().replace('\\', '/');
                if (!f.equals("credits.tsv")) inTree.add(f);
            }
        }
        check("every file under audio/ has its row, and every row its file", inTree.equals(listed), "in the tree " + inTree + ", listed " + listed);
        List<String> unplayable = new ArrayList<>(), bare = new ArrayList<>();
        for (Credits.SoundFile f : rows) {
            if (Sound.class.getResource(f.resource()) == null) unplayable.add(f.file());
            if (f.title().isBlank() || f.author().isBlank() || f.licence().isBlank() || f.source().isBlank()) bare.add(f.file());
        }
        check("every row's file is in the build at the place its row names", unplayable.isEmpty(), unplayable.toString());
        check("every row says its title, who made it, its licence and where it came from", bare.isEmpty(), bare.toString());
        Set<String> effects = new TreeSet<>();
        for (Sound.Effect e : Sound.Effect.values()) effects.add(SoundBench.file(e));
        Set<String> listedEffects = new TreeSet<>();
        for (Credits.SoundFile f : rows) if (!f.music()) listedEffects.add(f.file());
        check("the effect rows are the window's effects, every one", listedEffects.equals(effects), listedEffects + " against " + effects);
        check("the build lists no music yet (Jerus, 12-11: the music waits on its source), and Settings knows it",
                rows.stream().noneMatch(Credits.SoundFile::music) && !SoundBench.musicListed());

        String notes = Files.readString(Path.of("docs", "notes", "audio.md"));
        List<String> unnamed = new ArrayList<>();
        for (Credits.SoundFile f : rows) {
            boolean named = notes.lines().anyMatch(l -> l.contains(f.file()) && l.contains(f.licence()));
            if (!named) unnamed.add(f.file());
        }
        check("docs/notes/audio.md names every file with its licence on its line", unnamed.isEmpty(), unnamed.toString());

        Credits.Section sounds = Credits.sections().stream().filter(s -> s.title().equals("The sounds")).findFirst().orElse(null);
        check("the Credits page has \"The sounds\", from the list", sounds != null && Credits.SOUNDS.equals(sounds.resource()) && sounds.text() != null);
        if (sounds != null && sounds.text() != null) {
            List<String> missing = new ArrayList<>();
            for (Credits.SoundFile f : rows) if (!sounds.text().contains(f.title())) missing.add(f.title());
            check("...naming every sound by its title, and whose it is", missing.isEmpty() && sounds.text().contains(rows.get(0).author()), missing.toString());
        }
        boolean refused;
        try {
            Credits.sounds("effects/a.wav\teffect\tA\tsomeone\n");
            refused = false;
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check("a row without its six columns is refused, never read as a sound without a licence", refused);
    }

    /* ----- 3 ----- */

    static void volumes() throws Exception {
        out.println("--- 3. the volumes are kept, and make the gain ---");
        GamePrefs fresh = new GamePrefs();
        check("a new player's sound is on, at the defaults: volume " + GamePrefs.DEFAULT_SOUND_MASTER + ", music " + GamePrefs.DEFAULT_SOUND_MUSIC
                        + ", effects " + GamePrefs.DEFAULT_SOUND_EFFECTS,
                !fresh.isSoundMuted() && fresh.getSoundMaster() == GamePrefs.DEFAULT_SOUND_MASTER && fresh.getSoundMusic() == GamePrefs.DEFAULT_SOUND_MUSIC
                        && fresh.getSoundEffects() == GamePrefs.DEFAULT_SOUND_EFFECTS);
        check("the music sits below the effects by default, the volume above both", GamePrefs.DEFAULT_SOUND_MUSIC < GamePrefs.DEFAULT_SOUND_EFFECTS
                && GamePrefs.DEFAULT_SOUND_EFFECTS <= GamePrefs.DEFAULT_SOUND_MASTER);
        GamePrefs p = new GamePrefs();
        p.setSoundMaster(140);
        p.setSoundMusic(-5);
        p.setSoundEffects(55);
        check("a volume is kept to 0-100", p.getSoundMaster() == 100 && p.getSoundMusic() == 0 && p.getSoundEffects() == 55);

        GameFiles files = GameFiles.scratch("soundcheck-prefs");
        GamePrefs none = GamePrefs.load(files);
        check("a folder with no prefs reads the defaults", !none.isSoundMuted() && none.getSoundMaster() == GamePrefs.DEFAULT_SOUND_MASTER);
        p.setSoundMuted(true);
        p.setSoundMaster(35);
        p.save(files);
        GamePrefs back = GamePrefs.load(files);
        check("the mute and the three volumes are written and read back (scratch)", back.isSoundMuted() && back.getSoundMaster() == 35
                && back.getSoundMusic() == 0 && back.getSoundEffects() == 55);
        Path file = files.getDirectory().resolve(GamePrefs.FILE);
        String json = Files.readString(file);
        Files.writeString(file, json.replaceAll(",?\\s*\"sound[A-Za-z]+\"\\s*:\\s*[^,}]+", ""));
        GamePrefs older = GamePrefs.load(files);
        check("a prefs file written before SND1 reads the defaults for the sound", !Files.readString(file).contains("sound")
                && !older.isSoundMuted() && older.getSoundMaster() == GamePrefs.DEFAULT_SOUND_MASTER && older.getSoundEffects() == GamePrefs.DEFAULT_SOUND_EFFECTS);

        check("muted, every gain is 0", SoundBench.gain(true, 100, 100) == 0 && SoundBench.gain(true, 50, 80) == 0);
        check("at 100 and 100 the gain is 1, the file as made", SoundBench.gain(false, 100, 100) == 1);
        check("the gain is the volumes' product squared: 50 and 100 give a quarter", Math.abs(SoundBench.gain(false, 50, 100) - 0.25) < 1e-12
                && Math.abs(SoundBench.gain(false, 100, 50) - 0.25) < 1e-12);
        boolean rises = true;
        for (int v = 5; v <= 100; v += 5) rises &= SoundBench.gain(false, v, 70) > SoundBench.gain(false, v - 5, 70);
        check("...rising with every step of the slider, 0 at 0", rises && SoundBench.gain(false, 0, 70) == 0 && SoundBench.gain(false, 70, 0) == 0);
        check("...and never above 1, whatever a file says", SoundBench.gain(false, 900, 900) == 1 && SoundBench.gain(false, -10, 50) == 0);

        SoundBench s = new SoundBench();
        s.levels(back);
        check("a Sound takes the prefs' gains at once: muted, both 0", s.effectGain() == 0 && s.musicGain() == 0);
        back.setSoundMuted(false);
        s.levels(back);
        check("...unmuted, the gains the formula gives", s.effectGain() == SoundBench.gain(false, 35, 55) && s.musicGain() == SoundBench.gain(false, 35, 0));
    }

    /* ----- 4 ----- */

    static void failures() throws Exception {
        out.println("--- 4. a missing or unplayable file is silence and a line ---");
        String placed = SoundBench.file(Sound.Effect.PLACED), bond = SoundBench.file(Sound.Effect.BOND);
        SoundBench s = new SoundBench(List.of(), Set.of(placed), 1, null);
        String[] said = new String[1];
        quietly(() -> s.play(Sound.Effect.PLACED));
        said[0] = s.lastSaid();
        check("a file missing from the build is not played, and says so: " + said[0], s.ear.heard.isEmpty() && said[0] != null
                && said[0].startsWith("Sound: ") && said[0].contains(placed) && said[0].contains("not in this build"));
        s.advance(10_000);
        String before = s.lastSaid();
        quietly(() -> s.play(Sound.Effect.PLACED));
        check("...and is not tried again, nor said twice", s.ear.heard.isEmpty() && before.equals(s.lastSaid()));
        s.ear.failOn(bond);
        quietly(() -> s.play(Sound.Effect.BOND));
        check("a file the speaker cannot play is silent and says so, never thrown: " + s.lastSaid(), s.ear.heard.isEmpty()
                && s.lastSaid().contains(bond) && s.lastSaid().contains("cannot play"));
        quietly(() -> s.play(Sound.Effect.CLICK));
        check("...and the other effects still play", s.ear.files("effect").equals(List.of(SoundBench.file(Sound.Effect.CLICK))));

        List<Credits.SoundFile> three = List.of(SoundBench.track("music/a.ogg", "A"), SoundBench.track("music/b.ogg", "B"), SoundBench.track("music/c.ogg", "C"));
        SoundBench m = new SoundBench(three, Set.of("music/b.ogg"), 7, null);
        m.ear.failOn("music/c.ogg");
        quietly(m::music);
        check("music with one track missing and one unopenable plays the one that can: " + m.playing(), "A".equals(m.playing())
                && m.ear.files("track").equals(List.of("music/a.ogg")));
        quietly(() -> m.ear.end());
        check("...that one ended, it plays again, the only one left", m.ear.files("track").equals(List.of("music/a.ogg", "music/a.ogg")));
        quietly(() -> m.ear.breakTrack("a decoder error"));
        check("...and failing while it plays, the music stops with a line: " + m.lastSaid(), m.playing() == null
                && m.lastSaid() != null && m.lastSaid().contains("no music"));
        int asked = m.ear.files("track").size();
        quietly(() -> m.ear.end());
        check("...and nothing more is asked of the speaker", m.ear.files("track").size() == asked);

        SoundBench n = new SoundBench(three, Set.of(), 7, null);
        quietly(n::music);
        String first = n.playing();
        quietly(() -> n.ear.breakTrack("unplayable"));
        check("a track that fails while it plays gives way to another (" + first + ", then " + n.playing() + ")", n.playing() != null && !n.playing().equals(first)
                && n.ear.files("track").size() == 2);
        String second = n.playing();
        quietly(() -> n.ear.endOf(0));
        check("...and the failed one's end, told late, does not cut the other short (FRZ2)", second.equals(n.playing()) && n.ear.files("track").size() == 2);
        quietly(() -> n.ear.endOf(1));
        check("...while the other's own end moves the music on", n.ear.files("track").size() == 3);
        quietly(n::music);
        check("the music starts once, however often it is asked", n.ear.files("track").size() == 3);
        SoundBench none = new SoundBench();
        quietly(none::music);
        check("a build without music asks the speaker for nothing, and says nothing", none.ear.heard.isEmpty() && none.lastSaid() == null);
    }

    /* ----- 5 ----- */

    static void shuffle() throws Exception {
        out.println("--- 5. the shuffle: every track once a round, never one twice running ---");
        List<Credits.SoundFile> five = new ArrayList<>();
        for (String t : List.of("A", "B", "C", "D", "E")) five.add(SoundBench.track("music/" + t + ".ogg", t));
        int rounds = 40, wrongRound = 0, twice = 0, orders = 0;
        Set<String> seen = new HashSet<>();
        for (long seed = 1; seed <= 25; seed++) {
            SoundBench s = new SoundBench(five, Set.of(), seed, null);
            quietly(s::music);
            for (int i = 1; i < rounds * five.size(); i++) s.ear.end();
            List<String> played = s.ear.files("track");
            for (int r = 0; r < rounds; r++) {
                List<String> round = played.subList(r * five.size(), (r + 1) * five.size());
                if (new HashSet<>(round).size() != five.size()) wrongRound++;
                seen.add(String.join(",", round));
            }
            for (int i = 1; i < played.size(); i++) if (played.get(i).equals(played.get(i - 1))) twice++;
            orders++;
        }
        check("over " + orders + " seeds of " + rounds + " rounds, every round plays all five once", wrongRound == 0, wrongRound + " rounds wrong");
        check("...and no track ever plays twice running, a round's end to the next's start included", twice == 0, twice + " repeats");
        check("...and the order is shuffled: " + seen.size() + " different rounds", seen.size() > 50);
        List<Credits.SoundFile> two = five.subList(0, 2);
        SoundBench s = new SoundBench(two, Set.of(), 3, null);
        quietly(s::music);
        for (int i = 0; i < 9; i++) s.ear.end();
        List<String> played = s.ear.files("track");
        boolean alternates = true;
        for (int i = 1; i < played.size(); i++) alternates &= !played.get(i).equals(played.get(i - 1));
        check("two tracks alternate, ten plays running", alternates && played.size() == 10);
    }

    /* ----- 6 ----- */

    static void gaps() throws Exception {
        out.println("--- 6. the gaps: a burst is one sound ---");
        for (Sound.Effect e : Sound.Effect.values()) {
            SoundBench s = new SoundBench();
            long gap = SoundBench.gapMs(e);
            s.play(e);
            s.advance(gap - 1);
            s.play(e);
            int inside = s.ear.heard.size();
            s.advance(1);
            s.play(e);
            check(e + ": again " + (gap - 1) + " ms after is one sound, " + gap + " ms after is two", inside == 1 && s.ear.heard.size() == 2);
        }
        check("the warning's gap is the longest: at 50x a month passes in a tenth of a second, and it must not chatter",
                Arrays.stream(Sound.Effect.values()).allMatch(e -> SoundBench.gapMs(e) <= SoundBench.gapMs(Sound.Effect.WARNING)));
        SoundBench s = new SoundBench();
        s.play(Sound.Effect.CLICK);
        s.play(Sound.Effect.BOND);
        s.play(Sound.Effect.PLACED);
        check("different effects at the same moment each play: a gap is its own effect's", s.ear.heard.size() == 3);
        GamePrefs muted = new GamePrefs();
        muted.setSoundMuted(true);
        SoundBench q = new SoundBench();
        q.levels(muted);
        for (Sound.Effect e : Sound.Effect.values()) q.play(e);
        check("muted, no effect asks the speaker for anything", q.ear.heard.isEmpty());
        GamePrefs zero = new GamePrefs();
        zero.setSoundEffects(0);
        q.levels(zero);
        q.play(Sound.Effect.CLICK);
        check("...nor at an effects volume of 0", q.ear.heard.isEmpty());
        GamePrefs half = new GamePrefs();
        q.levels(half);
        q.play(Sound.Effect.CLICK);
        check("an effect plays at the effects' gain", q.ear.heard.size() == 1 && q.ear.heard.get(0).gain() == q.effectGain() && q.effectGain() > 0);
    }

    /* ----- 7 ----- */

    static void thread() throws Exception {
        out.println("--- 7. never on the caller's thread ---");
        String name = "soundcheck-sound";
        SoundBench s = new SoundBench(List.of(SoundBench.track("music/a.ogg", "A")), Set.of(), 1, name);
        try {
            s.play(Sound.Effect.CLICK);
            s.music();
            check("the sound thread has done it", s.drained(5_000));
            String caller = Thread.currentThread().getName();
            check("the speaker is asked on the sound thread, not the caller's (" + caller + "): " + s.ear.heard.stream().map(SoundBench.Heard::thread).distinct().toList(),
                    s.ear.heard.size() == 2 && s.ear.heard.stream().allMatch(h -> h.thread().equals(name)));
            GamePrefs quieter = new GamePrefs();
            quieter.setSoundMusic(10);
            s.levels(quieter);
            check("the volumes moved, the playing track's gain is set there too", s.drained(5_000)
                    && s.ear.heard.stream().anyMatch(h -> h.what().equals("gain") && h.thread().equals(name) && h.gain() == s.musicGain()));
            int before = s.ear.files("effect").size();
            s.ear.holdNext();
            s.advance(10_000);
            s.play(Sound.Effect.CLICK);
            for (int i = 0; i < 500 && !s.ear.waiting; i++) Thread.sleep(5);
            check("fixture: the speaker is busy, an effect held on the sound thread", s.ear.waiting);
            int pressed = 0;
            for (int i = 0; i < 3 * SoundBench.queueMost(); i++) {
                s.advance(10_000);
                s.play(Sound.Effect.CLICK);
                pressed++;
            }
            check(pressed + " presses while the speaker is busy have all returned, and it is busy still: a press never waits for it", s.ear.waiting);
            // FRZ2: behind the full queue, the music's own tasks: its volume, its next track, the window's close.
            int tracks = s.ear.files("track").size(), gains = s.ear.files("gain").size(), dragged = 0;
            for (int v = 60; v >= 5; v--) {    // REV-FRZ2: the Music slider dragged down meanwhile, a move for each step
                GamePrefs at = new GamePrefs();
                at.setSoundMusic(v);
                s.levels(at);
                dragged++;
            }
            s.ear.end();
            s.close();
            s.ear.letGo();
            check("...and once it is free", s.drained(5_000));
            int played = s.ear.files("effect").size() - before;
            check("...the one held and the " + SoundBench.queueMost() + " the queue holds play, the other " + (pressed - SoundBench.queueMost())
                    + " are dropped: " + played + " played", played == 1 + SoundBench.queueMost());
            List<SoundBench.Heard> last = s.ear.heard.stream().filter(h -> !h.what().equals("effect")).toList();
            check("...but the music's own tasks asked behind them are never dropped (FRZ2): its volume moved, its next track, the close",
                    last.size() >= 3 && last.get(last.size() - 1).what().equals("close") && s.ear.files("track").size() == tracks + 1
                    && last.stream().anyMatch(h -> h.what().equals("gain") && h.gain() == s.musicGain()));
            List<SoundBench.Heard> moved = s.ear.heard.stream().filter(h -> h.what().equals("gain")).skip(gains).toList();
            check("...and the slider's " + dragged + " moves meanwhile are one volume task, set where it stopped (REV-FRZ2): " + moved.size(),
                    moved.size() == 1 && moved.get(0).gain() == s.musicGain());
        } finally {
            s.ear.letGo();
            s.close();
        }
        check("closed, the speaker is let go on the sound thread, once however often the window closes", s.drained(5_000)
                && s.ear.files("close").size() == 1 && s.ear.heard.stream().filter(h -> h.what().equals("close")).allMatch(h -> h.thread().equals(name)));

        // FRZ2: the music asked to start while the queue is full of effects.
        SoundBench late = new SoundBench(List.of(SoundBench.track("music/a.ogg", "A")), Set.of(), 1, name + "-late");
        try {
            late.ear.holdNext();
            late.play(Sound.Effect.CLICK);
            for (int i = 0; i < 500 && !late.ear.waiting; i++) Thread.sleep(5);
            for (int i = 0; i <= SoundBench.queueMost(); i++) {
                late.advance(10_000);
                late.play(Sound.Effect.CLICK);
            }
            late.music();
            late.ear.letGo();
            check("fixture: the queue was full, one press past it dropped", late.drained(5_000) && late.ear.files("effect").size() == 1 + SoundBench.queueMost());
            check("the music asked to start while the queue is full of effects starts once the speaker is free (FRZ2)",
                    late.ear.files("track").equals(List.of("music/a.ogg")));
        } finally {
            late.ear.letGo();
            late.close();
        }

        // FRZ2: as an audible window opens, every effect is loaded, so its first click does not wait for the media natives.
        String readyName = name + "-ready";
        SoundBench ready = new SoundBench(List.of(), Set.of(), 1, readyName);
        try {
            ready.prepare();
            List<String> all = Arrays.stream(Sound.Effect.values()).map(SoundBench::file).toList();
            check("as the window opens, every effect is loaded on the sound thread, and none is played (FRZ2)", ready.drained(5_000)
                    && ready.ear.files("prepare").equals(all) && ready.ear.heard.stream().allMatch(h -> h.what().equals("prepare") && h.thread().equals(readyName)));
        } finally {
            ready.close();
        }
        // REV-FRZ2: a file in the build that the speaker cannot load, its tries and its notices counted.
        String bond = SoundBench.file(Sound.Effect.BOND);
        SoundBench unready = new SoundBench(List.of(), Set.of(), 1, null);
        unready.ear.failOn(bond);
        String said = printed(() -> {
            unready.prepare();
            unready.play(Sound.Effect.BOND);
            unready.advance(10_000);
            unready.play(Sound.Effect.BOND);
        });
        long notices = said.lines().filter(l -> l.contains(bond)).count();
        List<String> tried = unready.ear.refused.stream().map(h -> h.what() + " " + h.file()).toList();
        check("...and one in the build the speaker cannot load is tried once, as the window opens, said once, and stays silent at its presses"
                + " with no second try: " + tried + ", " + notices + " notice(s)", tried.equals(List.of("prepare " + bond)) && notices == 1
                && unready.ear.files("effect").isEmpty() && unready.ear.files("prepare").size() == Sound.Effect.values().length - 1);
    }

    /* ----- 8 ----- */

    static void month() throws Exception {
        out.println("--- 8. the month: a red alert stings, a milestone chimes ---");
        String warning = SoundBench.file(Sound.Effect.WARNING), milestone = SoundBench.file(Sound.Effect.MILESTONE);
        SoundBench s = new SoundBench();
        s.month(100, List.of("HOUSING"), "1,000 people");
        check("a city's first month only listens: its red and its milestone are not news", s.ear.heard.isEmpty() && s.heardMonth() == 100);
        s.advance(60_000);
        s.month(101, List.of("HOUSING"), "1,000 people");
        check("a red that was red last month is quiet", s.ear.heard.isEmpty());
        s.month(102, List.of("HOUSING", "DEBT"), "1,000 people");
        check("an alert new to red stings", s.ear.files("effect").equals(List.of(warning)));
        s.advance(60_000);
        s.month(102, List.of("HOUSING", "DEBT", "JOBS"), "1,000 people");
        check("a month heard is heard once, however often the window redraws in it", s.ear.heard.size() == 1);
        s.month(103, List.of(), "1,000 people");
        s.month(102 + SoundBench.quietMonths(), List.of("DEBT"), "1,000 people");
        check("red again " + SoundBench.quietMonths() + " months after its last red is quiet: a flicker is heard once", s.ear.heard.size() == 1);
        s.advance(60_000);
        s.month(103 + 3 * SoundBench.quietMonths(), List.of("HOUSING"), "1,000 people");
        check("red again after " + SoundBench.quietMonths() + " quiet months stings again", s.ear.files("effect").equals(List.of(warning, warning)));
        s.advance(60_000);
        s.month(200, List.of("FOOD"), "10,000 people");
        check("a new milestone chimes, over a sting in the same month", s.ear.files("effect").equals(List.of(warning, warning, milestone)));
        s.advance(60_000);
        s.month(201, List.of(), "10,000 people");
        check("...and once: the same milestone next month is quiet", s.ear.heard.size() == 3);
        s.forget();
        s.advance(60_000);
        s.month(5, List.of("FOOD", "TAXES"), "100,000 people");
        check("another city's first month only listens, whatever the last one heard", s.ear.heard.size() == 3 && s.heardMonth() == 5);
        GamePrefs muted = new GamePrefs();
        muted.setSoundMuted(true);
        s.levels(muted);
        s.advance(60_000);
        s.month(6, List.of("FOOD", "JOBS"), "1,000,000 people");
        check("muted, the news is heard and nothing is played", s.ear.heard.size() == 3 && s.heardMonth() == 6);
    }

    /* ----- 9 ----- */

    static void silence() throws Exception {
        out.println("--- 9. silent by default ---");
        check("a window made in this JVM, a harness's, is silent", !SoundBench.windowAudible());
        Properties none = new Properties();
        check("a player's game, nothing set, may sound", SoundBench.audibleHere(true, none));
        check("...nothing that is not a player's game may", !SoundBench.audibleHere(false, none));
        Properties monocle = new Properties();
        monocle.setProperty("glass.platform", "Monocle");
        check("...a player's game on Monocle's headless glass (the gate box) is silent", !SoundBench.audibleHere(true, monocle));
        Properties off = new Properties();
        off.setProperty("cbs.sound", "off");
        check("...and with -Dcbs.sound=off, as a smoke run may start it", !SoundBench.audibleHere(true, off));
        Properties smoke = new Properties();
        smoke.setProperty("cbs.sound", SoundBench.checkWord());
        check("-Dcbs.sound=" + SoundBench.checkWord() + " leaves a player's game audible", SoundBench.audibleHere(true, smoke));
        SoundBench hello = new SoundBench();
        quietly(hello::hello);
        check("...and its window plays the click unpressed and says so in the log: " + hello.lastSaid(),
                hello.ear.files("effect").equals(List.of(SoundBench.file(Sound.Effect.CLICK))) && hello.lastSaid() != null && hello.lastSaid().contains("ready"));
        SoundBench deaf = new SoundBench();
        deaf.ear.failOn(SoundBench.file(Sound.Effect.CLICK));
        quietly(deaf::hello);
        check("...or, the natives failing, says why: " + deaf.lastSaid(), deaf.ear.heard.isEmpty() && deaf.lastSaid() != null && deaf.lastSaid().contains("could not be played"));
        List<String> markers = new ArrayList<>();
        String marks = "Sound." + "playersGame()";   // in two, so this file is not one of them
        try (Stream<Path> all = Files.walk(Path.of("src", "main", "java"))) {
            for (Path f : all.filter(q -> q.toString().endsWith(".java")).toList()) {
                if (Files.readString(f).contains(marks)) markers.add(f.getFileName().toString());
            }
        }
        check("only CityBuilderSim.main, a player's launch, marks a game as a player's", markers.equals(List.of("CityBuilderSim.java")), markers.toString());
        String launcher = Files.readString(Path.of("src", "main", "java", "ham", "citybuildersim", "CityBuilderSim.java"));
        int main = launcher.indexOf("public static void main("), mark = launcher.indexOf(marks);
        check("...inside its main()", main >= 0 && mark > main);
    }

    /** No thread of the real Sound's name in this JVM: nothing here made a player's Sound. */
    static void noSoundThread() {
        out.println("--- 9. (at the end) no sound thread ran ---");
        List<String> named = Thread.getAllStackTraces().keySet().stream().map(Thread::getName).filter(n -> n.equals(SoundBench.threadName())).toList();
        check("after every bench and window here, no thread called " + SoundBench.threadName() + " runs", named.isEmpty(), named.toString());
    }

    /* ----- 10, 11 ----- */

    /** The volumes the window's player left before it opens (section 10): none of them a default. */
    static final int LEFT_MASTER = 50, LEFT_MUSIC = 20, LEFT_EFFECTS = 60;

    static void window() throws Exception {
        Game g;
        FundingBench b;
        BorrowCheck.out = out;      // the town's fixture says through these, as BorrowScreenCheck sets them
        BorrowCheck.quiet = new PrintStream(OutputStream.nullOutputStream());
        DebtMoneysCheck.out = out;
        DebtMoneysCheck.quiet = BorrowCheck.quiet;
        PrintStream was = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            g = FollowBench.fx(() -> BorrowCheck.town("sound-window"));
            // The volumes a player left, on the town's scratch before its window opens: none of them the defaults, so only the window's
            // own reading at start can give these gains (a Sound starts at the defaults' gains, its constructor's levels(new GamePrefs())).
            GamePrefs left = GamePrefs.load(g.getGameFiles());
            left.setSoundMuted(false);
            left.setSoundMaster(LEFT_MASTER);
            left.setSoundMusic(LEFT_MUSIC);
            left.setSoundEffects(LEFT_EFFECTS);
            left.save(g.getGameFiles());
            b = new FundingBench(g);
        } finally {
            System.setOut(was);
        }
        out.println("--- 10. the window's hooks, heard ---");
        check("the window a harness makes has a silent Sound of its own", !SoundBench.windowsOwnAudible(b.frame));
        double[] own = SoundBench.windowsOwnGains(b.frame);
        check("...set at its start to the volumes kept with the game (" + LEFT_MASTER + ", music " + LEFT_MUSIC + ", effects " + LEFT_EFFECTS
                        + "), so a player's volumes and mute outlive a launch",
                own[0] == SoundBench.gain(false, LEFT_MASTER, LEFT_EFFECTS) && own[1] == SoundBench.gain(false, LEFT_MASTER, LEFT_MUSIC)
                        && own[0] > 0, Arrays.toString(own));
        SoundBench s = new SoundBench().into(b.frame);
        String click = SoundBench.file(Sound.Effect.CLICK), placed = SoundBench.file(Sound.Effect.PLACED), bond = SoundBench.file(Sound.Effect.BOND);
        try {
            String said = SoundBench.pressButton(b.frame, MouseButton.PRIMARY);
            check("a primary press on a button (" + (said == null || said.isBlank() ? "an icon's" : said) + ") clicks", said != null && s.ear.files("effect").equals(List.of(click)));
            s.advance(10_000);
            SoundBench.pressButton(b.frame, MouseButton.SECONDARY);
            SoundBench.pressGround(b.frame);
            check("a secondary press, and a press where nothing can be pressed, are quiet", s.ear.heard.size() == 1);
            boolean[] rules = FollowBench.fx(() -> {
                Button off = new Button("Off");
                off.setDisable(true);
                Label hand = new Label("A chip");
                hand.setCursor(Cursor.HAND);
                Label bare = new Label("Words");
                Label inside = new Label("Inside");
                Button holder = new Button("Holder", inside);
                new javafx.scene.Scene(new javafx.scene.Group(holder));
                holder.applyCss();      // its skin made, so the graphic stands on the button
                HBox handRow = new HBox(new Label("In a row"));
                handRow.setCursor(Cursor.HAND);
                return new boolean[] {SoundBench.pressable(off), SoundBench.pressable(hand), SoundBench.pressable(bare), SoundBench.pressable(inside),
                        SoundBench.pressable(handRow.getChildren().get(0))};
            });
            check("the click's rule: a disabled button no, a hand yes, bare words no, words on a button or in a hand's row yes",
                    !rules[0] && rules[1] && !rules[2] && rules[3] && rules[4]);

            BuildingsTemplate house = GapFundingCheck.house(g);
            LinkedHashMap<BuildingsTemplate, Long> run = GapFundingCheck.run(house, FundingPageCheck.ORDER);
            b.on(() -> GapFundingCheck.shortOf(g, run, 3));
            s.ear.heard.clear();
            s.advance(10_000);
            boolean placedAll = quietlyGet(() -> b.place(run, house, true));
            check("a run of " + FundingPageCheck.ORDER + " houses placed from the cards, the cash covering it, is one \"placed\"", placedAll
                    && s.ear.files("effect").equals(List.of(placed)));
            b.on(() -> GapFundingCheck.shortOf(g, run, .5));
            s.ear.heard.clear();
            s.advance(10_000);
            boolean opened = !quietlyGet(() -> b.place(run, house, true)) && "showBuildFunding".equals(b.screen());
            check("short of cash, the run opens the funding page and places nothing, so nothing is heard", opened && s.ear.heard.isEmpty(), b.screen());
            if (opened) {
                quietly(() -> b.press(FundingBench.Press.BOND));
                check("the bond pressed for the run: the click, the bond sold, then the run placed",
                        s.ear.files("effect").equals(List.of(click, bond, placed)), s.ear.files("effect").toString());
            }

            List<Integer> plots = FollowBench.fx(() -> g.nextLandParcels(5));
            b.change(() -> g.setCashForTest(g.landPriceLocal(plots) * .5));
            b.openLand(plots);
            boolean landOpen = "showLandMenu".equals(b.screen()) && plots.equals(b.landFunding());
            check("five plots bought short of cash open their funding in the land office", landOpen, b.screen());
            if (landOpen) {
                s.ear.heard.clear();
                s.advance(10_000);
                quietly(() -> b.press(FundingBench.Press.BOND));
                check("the bond pressed for the plots: the click, then the bond sold", s.ear.files("effect").equals(List.of(click, bond)),
                        s.ear.files("effect").toString());
            }

            s.ear.heard.clear();
            s.advance(60_000);
            FollowBench.fx(() -> { s.forget(); return null; });     // as another city opening: the next month laid is a first
            b.redraw();
            int month = FollowBench.fx(g::getMonth);
            List<String> listened = SoundBench.modelReds(b.frame);
            String paused = String.valueOf(Alerts.Kind.AUTOSAVE);
            check("the month on show is heard as the frame is laid (month " + month + "), a city's first only listened to",
                    s.heardMonth() == month && s.ear.heard.isEmpty() && new TreeSet<>(s.redsHeard()).equals(new TreeSet<>(listened)),
                    "heard " + s.heardMonth() + ", " + s.redsHeard() + " against " + listened);
            b.change(() -> g.getInbox().autosavesPaused(month, true, "The disk is full."));    // an alert red from the next measure on
            List<String> within = SoundBench.modelReds(b.frame);
            check("...and heard once: the autosave's alert turned red within the month is no news until the next",
                    s.heardMonth() == month && s.ear.heard.isEmpty() && !listened.contains(paused) && within.contains(paused), within.toString());
            s.advance(60_000);
            int landed = SoundBench.clockOneMonth(b.frame, 20_000);
            boolean heard = s.hears(landed, 10_000);
            List<String> reds = SoundBench.modelReds(b.frame);
            check("a month landed by the window's own clock (" + month + " to " + landed + ") is heard when its frame is laid", landed > month && heard,
                    "heard " + s.heardMonth());
            check("...handed exactly the alerts the model has red, the autosave's among them",
                    reds.contains(paused) && new TreeSet<>(s.redsHeard()).equals(new TreeSet<>(reds)), s.redsHeard() + " against " + reds);
            check("...and the autosave's alert newly red, it stings", "WARNING".equals(s.newsHeard())
                            && s.ear.files("effect").contains(SoundBench.file(Sound.Effect.WARNING)), s.newsHeard() + " " + s.ear.files("effect"));
            b.change(() -> g.getInbox().autosavesPaused(landed, false, ""));

            Notice letter = new Notice("found:sound", "A letter", List.of("A letter the clock stops for."), FollowBench.fx(g::getMonth));
            s.ear.heard.clear();
            s.advance(60_000);
            b.change(() -> g.getInbox().all().add(letter));
            check("an urgent letter toasted stings once", s.ear.files("effect").equals(List.of(SoundBench.file(Sound.Effect.WARNING))),
                    s.ear.files("effect").toString());
            s.advance(60_000);
            b.redraw();
            check("...and once only: drawn again, it is not toasted again", s.ear.files("effect").size() == 1);
            b.change(() -> g.getInbox().all().remove(letter));

            settings(g, b, s);
        } finally {
            quietly(b::shut);
        }

        BorrowBench w;
        PrintStream before = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            w = new BorrowBench(g);
        } finally {
            System.setOut(before);
        }
        SoundBench t = new SoundBench().into(w.frame);
        try {
            BorrowCheck.open(g);
            BorrowCheck.rich(g);
            w.open(On.WIDE);
            w.set(BorrowCheck.home(g, "Term", 10, Auction.Cap.DEFAULT, false));
            t.ear.heard.clear();
            t.advance(10_000);
            double owed = g.getDebtManager().getAllPrincipal();
            boolean[] pressed = {false};
            quietly(() -> pressed[0] = w.borrow(On.WIDE));
            check("Borrow pressed on Finances: the bond is sold, and heard", pressed[0] && g.getDebtManager().getAllPrincipal() > owed
                    && t.ear.files("effect").equals(List.of(bond)), t.ear.files("effect").toString());
        } finally {
            quietly(w.frame::shut);
        }
    }

    static void settings(Game g, FundingBench b, SoundBench s) throws Exception {
        out.println("--- 11. Settings: the mute and the volumes ---");
        GamePrefs p = SoundBench.prefs(b.frame);
        p.setSoundMaster(60);
        p.setSoundMusic(30);
        p.setSoundEffects(90);
        p.setSoundMuted(false);
        SoundBench.openSettings(b.frame);
        List<String> words = SoundBench.words(b.frame);
        int head = words.indexOf("Sound");
        check("Settings has the sound's block: its head, its switch on", words.contains("SOUND") && head >= 0 && words.subList(head, words.size()).contains("ON"), words.toString());
        check("...the three volumes by name", words.containsAll(List.of("Volume", "Music", "Effects")));
        check("...each at the kept value", SoundBench.sliders(b.frame).equals(List.of(60.0, 30.0, 90.0)), SoundBench.sliders(b.frame).toString());
        check("...and, the build having no music, the Music volume says it comes later",
                words.stream().anyMatch(w -> w.contains("has none yet")));
        Path file = g.getGameFiles().getDirectory().resolve(GamePrefs.FILE);
        check("the city's folder is the fixture's scratch, never a player's (" + g.getGameFiles().getDirectory() + ")",
                g.getGameFiles().getDirectory().toString().contains("sound-window"));
        s.ear.heard.clear();
        s.advance(10_000);
        SoundBench.slide(b.frame, 2, 45);
        GamePrefs kept = GamePrefs.load(g.getGameFiles());
        check("the Effects volume moved to 45 and let go: kept on disk, the gain taken, and a click at the new level",
                kept.getSoundEffects() == 45 && s.effectGain() == SoundBench.gain(false, 60, 45)
                        && s.ear.files("effect").equals(List.of(SoundBench.file(Sound.Effect.CLICK))) && s.ear.heard.get(0).gain() == s.effectGain());
        boolean flipped = SoundBench.toggle(b.frame, "Sound");
        kept = GamePrefs.load(g.getGameFiles());
        check("the switch turned off: the mute kept on disk, the gains 0", flipped && kept.isSoundMuted() && s.effectGain() == 0 && s.musicGain() == 0
                && Files.isRegularFile(file));
        check("...and the page drawn again says OFF", SoundBench.words(b.frame).contains("OFF"));
        SoundBench.toggle(b.frame, "Sound");
        check("turned on again, kept so", !GamePrefs.load(g.getGameFiles()).isSoundMuted() && s.effectGain() > 0);
    }

    /* ----- the hand ----- */

    interface Work { void run() throws Exception; }
    interface Get<T> { T get() throws Exception; }

    static void quietly(Work work) throws Exception {
        PrintStream was = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(was); }
    }

    /** What the work prints, kept rather than shown: a notice counted (REV-FRZ2). */
    static String printed(Work work) throws Exception {
        PrintStream was = System.out;
        java.io.ByteArrayOutputStream said = new java.io.ByteArrayOutputStream();
        System.setOut(new PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { work.run(); } finally { System.setOut(was); }
        return said.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    static <T> T quietlyGet(Get<T> work) throws Exception {
        PrintStream was = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { return work.get(); } finally { System.setOut(was); }
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail == null || detail.isEmpty() ? "" : "  " + detail);
    }
}
