# SoundBench.java - 368 lines · 60 methods · 2 constants · interface

`ham/citybuildersim/ui/SoundBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A Sound with an ear for a speaker (SND1): SoundCheck's way into ui.Sound, which plays nothing outside a player's game. The ear writes
> down every effect and track it is asked for, the gain and the thread that asked, and fails as a missing device or a bad file would;
> the clock is the bench's own, moved by hand, so a gap is crossed or not as the check says. It can stand in for a window's Sound too
> (into()), so the window's own hooks - the press, the order placed, the bond sold, the month - are heard as they are made.
> 
> <p>WHY THIS EXISTS. Sound's playing is package-private and its window's one is silent in every harness by design; this is the one
> door to both, as the other benches are to their screens.

**Uses:** [FrameBench](FrameBench.md) (20), [Sound](Sound.md) (17), [FollowBench](FollowBench.md) (17), [PagePictures](PagePictures.md) (5), [Credits](Credits.md) (4), [GamePrefs](GamePrefs.md) (2), [UserInterface](UserInterface.md) (2), [Alerts](Alerts.md) (1)

**Used by (1):** [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 157 | · the hand on the Sound |
| 190 | · Sound's dials and rules, for the check to assert against |
| 205 | · a window's Sound |
| 300 | · Settings |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 222 | `SoundBench.CLOCK_SPEED` | `5` | The clock's speed a month is landed at: a month a second, so the clock is stopped inside the next. |
| 359 | `SoundBench.VOLUMES` | `List.of("Volume", "Music", "Effects")` | The volumes' names in Settings, as their rows say them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `public final List<Heard> heard` |  |
| 50 | `private final Set<String> failing` |  |
| 51 | `private volatile Runnable ended` |  |
| 52 | `private volatile Consumer<String> failed` |  |
| 53 | `private volatile CountDownLatch hold, held` |  |
| 56 | `public volatile boolean waiting` | Whether the held effect is waiting on the sound thread now. |
| 123 | `final Sound sound` |  |
| 124 | `public final Ear ear` |  |
| 125 | `private final long[] now` |  |
| 126 | `private final ThreadPoolExecutor thread` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 41 | 328 | **type** `public final class SoundBench` | A Sound with an ear for a speaker (SND1): SoundCheck's way into ui.Sound, which plays nothing outside a player's game. |
| 44 | 1 | **type** `public record Heard(String what, String file, double gain, String thread)` | One thing the ear was asked: "effect", "track", "gain" or "close", the file under /audio/ (or ""), the gain, the asking thread. |
| 47 | 75 | **type** `public static final class Ear implements Sound.Speaker` | A speaker that plays nothing and remembers everything; told which files fail, now or once started. |
| 59 | 1 | `public void failOn(String file)` _(in SoundBench.Ear)_ | This file (its path under /audio/) throws when it is asked for, as a file the platform cannot open. |
| 62 | 1 | `public void holdNext()` _(in SoundBench.Ear)_ | The next effect waits on the sound thread until let go: a busy speaker. |
| 65 | 4 | `public void letGo()` _(in SoundBench.Ear)_ | The held effect let go. |
| 71 | 1 | `public void end()` _(in SoundBench.Ear)_ | The playing track ends, as MediaPlayer tells it. |
| 74 | 1 | `public void breakTrack(String why)` _(in SoundBench.Ear)_ | The playing track fails while it plays, as MediaPlayer's onError tells it. |
| 77 | 5 | `public List<String> files(String what)` _(in SoundBench.Ear)_ | The files asked for by this kind, in order. |
| 84 | 16 | `public void effect(URL file, double gain) throws Exception` _(in SoundBench.Ear)_ |  |
| 102 | 7 | `public void track(URL file, double gain, Runnable ended, Consumer<String> failed) throws Exception` _(in SoundBench.Ear)_ |  |
| 111 | 1 | `public void trackGain(double gain)` _(in SoundBench.Ear)_ |  |
| 114 | 1 | `public void close()` _(in SoundBench.Ear)_ |  |
| 116 | 5 | `private static String name(URL u)` _(in SoundBench.Ear)_ |  |
| 133 | 15 | `public SoundBench(List<Credits.SoundFile> tracks, Set<String> missing, long seed, String threadName)` | A Sound with the ear: these tracks, the files of these names (under /audio/) missing from the build and every other found where the jar keeps it (music the bench's own place), the shuffle seeded. |
| 150 | 1 | `public SoundBench()` | A bench with no music, nothing missing, on the caller's thread. |
| 153 | 3 | `public static Credits.SoundFile track(String file, String title)` | A music row as Credits reads one: the file under /audio/, its title, the rest the bench's. |

### the hand on the Sound (lines 157-189)

| line | len | member | says |
|---:|---:|---|---|
| 159 | 1 | `public void play(Sound.Effect e)` |  |
| 160 | 1 | `public void advance(long ms)` |  |
| 161 | 1 | `public void levels(GamePrefs p)` |  |
| 162 | 1 | `public double effectGain()` |  |
| 163 | 1 | `public double musicGain()` |  |
| 164 | 1 | `public void music()` |  |
| 165 | 1 | `public String playing()` |  |
| 166 | 1 | `public void month(int month, Collection<?> reds, String milestone)` |  |
| 167 | 1 | `public void forget()` |  |
| 168 | 1 | `public int heardMonth()` |  |
| 170 | 1 | `public List<String> redsHeard()` | The reds the last month heard was handed, as their names. |
| 172 | 1 | `public String newsHeard()` | The last month heard's news: "MILESTONE", "WARNING", or null for none. |
| 173 | 1 | `public String lastSaid()` |  |
| 174 | 1 | `public boolean audible()` |  |
| 175 | 1 | `public void close()` |  |
| 177 | 1 | `public void hello()` | What -Dcbs.sound=check does as the window opens: the click, and a line. |
| 180 | 9 | `public boolean drained(long ms) throws InterruptedException` | Whether the bench's own thread has done all it was given, within `ms`. |

### Sound's dials and rules, for the check to assert against (lines 190-204)

| line | len | member | says |
|---:|---:|---|---|
| 192 | 1 | `public static double gain(boolean muted, int master, int part)` |  |
| 193 | 1 | `public static boolean audibleHere(boolean players, Properties p)` |  |
| 195 | 1 | `public static boolean windowAudible()` | Whether a window made in this JVM would make sound. |
| 196 | 1 | `public static boolean musicListed()` |  |
| 197 | 1 | `public static String threadName()` |  |
| 198 | 1 | `public static String checkWord()` |  |
| 199 | 1 | `public static long gapMs(Sound.Effect e)` |  |
| 200 | 1 | `public static int quietMonths()` |  |
| 201 | 1 | `public static int queueMost()` |  |
| 203 | 1 | `public static String file(Sound.Effect e)` | The effect's file under /audio/. |

### a window's Sound (lines 205-299)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 1 | `public static boolean windowsOwnAudible(FrameBench f) throws Exception` | A window's own Sound, before a bench swaps it: whether it would make sound. |
| 211 | 3 | `public static double[] windowsOwnGains(FrameBench f) throws Exception` | A window's own Sound's gains, effects then music: what the prefs it started with set (UserInterface.start()). |
| 216 | 4 | `public SoundBench into(FrameBench f) throws Exception` | This bench's Sound put in the window's place, on the FX thread, so its hooks are heard. |
| 228 | 16 | `public static int clockOneMonth(FrameBench f, long ms) throws Exception` | One month landed by the window's own clock, as the play button runs it, and the clock stopped once it has: the redraw the landing asks for is the clock's own. |
| 246 | 5 | `public boolean hears(int month, long ms) throws InterruptedException` | Whether this Sound has heard `month` within `ms`: the clock's frame draws a landed month once the clock stops. |
| 253 | 7 | `public static List<String> modelReds(FrameBench f) throws Exception` | The alert kinds the model has red now, measured afresh: what the window's row should hand the sound. |
| 262 | 13 | `public static String pressButton(FrameBench f, MouseButton which) throws Exception` | A press of this mouse button on the first shown, enabled button on the window, through the scene's filters; its words, or null. |
| 277 | 3 | `public static void pressGround(FrameBench f) throws Exception` | A primary press on the window's ground, where nothing can be pressed. |
| 285 | 5 | `private static void letGo(FrameBench f)` | The pointer moved with no button down, as the window lets a press go that it never saw released (UserInterface.letAllGo()): else the press would hold the clock's redraw for ever. |
| 292 | 1 | `public static boolean pressable(Node n)` | Whether the window's click rule takes a press on a fresh node like this: a disabled button, a hand, a bare label. |
| 294 | 5 | `private static MouseEvent press(Node n, MouseButton which)` |  |

### Settings (lines 300-368)

| line | len | member | says |
|---:|---:|---|---|
| 303 | 1 | `public static void openSettings(FrameBench f) throws Exception` | Settings opened as its menu opens it. |
| 306 | 1 | `public static GamePrefs prefs(FrameBench f) throws Exception` | The window's prefs, as it holds them now. |
| 309 | 7 | `public static List<Double> sliders(FrameBench f) throws Exception` | The volumes' sliders on show, their values top to bottom. |
| 318 | 11 | `public static void slide(FrameBench f, int index, double value) throws Exception` | The volume slider at this index (VOLUMES') moved to `value`, let go as a hand lets go of it. |
| 331 | 10 | `public static List<String> words(FrameBench f) throws Exception` | The words shown on the window, labels and buttons, top to bottom. |
| 343 | 14 | `public static boolean toggle(FrameBench f, String name) throws Exception` | The toggle after the label saying `name` fired, as a click fires it; false when there is none. |
| 362 | 4 | `private static boolean volume(Slider s)` | Whether a slider is one of Settings' volumes on show: its row's first words name one. |
| 367 | 1 | `private static Parent root(FrameBench f)` |  |

