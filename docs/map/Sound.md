# Sound.java - 496 lines · 39 methods · 10 constants · interface

`ham/citybuildersim/ui/Sound.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The game's sound (SND1): the one class that plays anything. The effects are AudioClips of the WAV files
> tools.SoundEffects makes (a click, a building placed, a bond issued, a warning, a milestone), the music
> MediaPlayers of the tracks Credits.SOUNDS lists, on shuffle, each at the volumes Settings keeps
> (GamePrefs). The model never knows about it: the window and its screens call play() where the
> player did something, and month() where a month landed.
> 
> <p>WHY THIS EXISTS. Jerus, 2026-12-11: "i just realized the game has no sounds"; "yes queue it, shouldnt
> be big right? just a single quick batch?". Before it the game had no audio code and no javafx-media.
> 
> <p>SILENT UNLESS A PLAYER STARTED IT. Only CityBuilderSim.main calls {@link #playersGame()}, as it marks
> Send feedback's, and no harness, bench or probe runs that main; so every window they make has a silent
> Sound, which loads no media class, starts no thread and needs no audio device. Even a player's game is
> silent on Monocle (the gate box's headless glass) or with -Dcbs.sound=off, which a session's smoke run of
> the exe may pass.
> 
> <p>NEVER ON THE SCREEN'S THREAD. A press hands its effect to this class's own daemon thread and returns:
> the clips are made, the natives loaded and the tracks opened there. Its queue is short, and an effect
> that finds it full is dropped: a sound late is worse than none.
> 
> <p>A FAILURE IS SILENCE AND A LINE. A file missing from the build, or one the platform cannot play, says so
> once in the log ("Sound: ...") and is not tried again; nothing is thrown. A track that fails is taken out
> of the shuffle, and when none is left the music stops.

**Uses:** [Credits](Credits.md) (15), [GamePrefs](GamePrefs.md) (2)

**Used by (7):** [BorrowScreen](BorrowScreen.md), [BuildScreen](BuildScreen.md), [CityBuilderSim](CityBuilderSim.md), [LandScreen](LandScreen.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 55 | · the dials |
| 106 | · what plays |
| 126 | · whose game this is |
| 195 | · the state |
| 240 | · the volumes |
| 259 | · the effects |
| 313 | · the music |
| 393 | · the month's news |
| 446 | · JavaFX's speaker |

## Enum constants

| line | constant | says |
|---:|---|---|
| 84 | `Sound.Effect.CLICK` | A press on anything that can be pressed. |
| 86 | `Sound.Effect.PLACED` | An order placed: a building, or a run of them. |
| 88 | `Sound.Effect.BOND` | Paper issued: a bond or a bill sold for cash. |
| 90 | `Sound.Effect.WARNING` | A warning: an alert turned red, or a letter the clock stops for. |
| 92 | `Sound.Effect.MILESTONE` | A milestone: the city past 1,000, 10,000, 100,000 or a million people. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 58 | `Sound.CLICK_GAP_MS` | `60` | The least time between two clicks (ms): a press that bounces is one click. |
| 61 | `Sound.PLACED_GAP_MS` | `300` | The least time between two "placed" sounds (ms): a run of orders placed in one press is one sound. |
| 64 | `Sound.BOND_GAP_MS` | `600` | The least time between two "bond issued" sounds (ms). |
| 67 | `Sound.WARNING_GAP_MS` | `8_000` | The least time between two warnings (ms): at 50x a month passes in a tenth of a second, and the sting must not chatter. |
| 70 | `Sound.MILESTONE_GAP_MS` | `3_000` | The least time between two milestone chimes (ms). |
| 73 | `Sound.QUIET_MONTHS` | `12` | A red alert stings again only after this many months without being red: one that flickers about its line is heard once. |
| 76 | `Sound.QUEUE_MOST` | `16` | How many sounds may wait for the sound thread; one more is dropped. |
| 79 | `Sound.EFFECTS` | `"/audio/effects/"` | Where the effects are in the jar. |
| 162 | `Sound.CHECK` | `"check"` | -Dcbs.sound=check: the window, once made, plays the click and says in the log whether it did. |
| 184 | `Sound.THREAD` | `"cbs-sound"` | The sound thread's name. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 94 | `final String file` |  |
| 95 | `final long gapMs` |  |
| 129 | `private static volatile boolean playersGame` | Whether this JVM is a player's game: set by CityBuilderSim.main alone. |
| 197 | `private final Speaker speaker` | null: silent |
| 198 | `private final Executor runner` | null: silent |
| 199 | `private final LongSupplier clockMs` |  |
| 200 | `private final Random shuffle` |  |
| 201 | `private final List<Credits.SoundFile> tracks` |  |
| 202 | `private final Function<String, URL> find` |  |
| 204 | `private volatile double effectGain, musicGain` |  |
| 205 | `private final long[] lastPlayed` |  |
| 206 | `private final Set<String> broken` |  |
| 209 | `private final Deque<Credits.SoundFile> bag` | The music: the shuffled tracks still to play, the one playing, and whether it has been started; the sound thread's alone. |
| 210 | `private volatile Credits.SoundFile playing` |  |
| 211 | `private Credits.SoundFile lastTrack` |  |
| 212 | `private volatile boolean musicStarted` |  |
| 213 | `private boolean musicGone` |  |
| 216 | `volatile String lastSaid` | The last line this said, for the harness. |
| 395 | `private int heardMonth` |  |
| 396 | `private boolean fresh` |  |
| 397 | `private final Map<Object, Integer> redSeen` |  |
| 398 | `private String milestoneHeard` |  |
| 401 | `private List<Object> redsHeard` | What the last month heard was handed as red, and its news (null for none): the harness's reading. |
| 402 | `private Effect newsHeard` |  |
| 454 | `private final Map<URL, javafx.scene.media.AudioClip> clips` |  |
| 455 | `private javafx.scene.media.MediaPlayer player` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 444 | **type** `public final class Sound` | The game's sound (SND1): the one class that plays anything. |

### the dials (lines 55-105)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 23 | **type** `public enum Effect` | The effects: each a WAV file under EFFECTS, and the least time between two of it. |
| 97 | 4 | `Effect(String file, long gapMs)` _(in Sound.Effect)_ |  |
| 103 | 1 | `public String resource()` _(in Sound.Effect)_ | Its file in the jar. |

### what plays (lines 106-125)

| line | len | member | says |
|---:|---:|---|---|
| 112 | 13 | **type** `interface Speaker` | What turns an effect or a track into sound: JavaFX's media in a player's game; a harness's own records what it was asked, and can fail as a missing device or a bad file would. |
| 114 | 1 | `void effect(URL file, double gain) throws Exception` _(in Sound.Speaker)_ | One effect, at a gain from 0 to 1; throws when it cannot. |
| 117 | 1 | `void track(URL file, double gain, Runnable ended, Consumer<String> failed) throws Exception` _(in Sound.Speaker)_ | A track started at a gain, the last stopped; `ended` runs when it ends, `failed` with the reason when it cannot play, on any thread. |
| 120 | 1 | `void trackGain(double gain)` _(in Sound.Speaker)_ | The playing track's gain; 0 pauses it, more than 0 plays it on. |
| 123 | 1 | `void close()` _(in Sound.Speaker)_ | Everything stopped and let go. |

### whose game this is (lines 126-194)

| line | len | member | says |
|---:|---:|---|---|
| 132 | 3 | `public static void playersGame()` | Marks this JVM a player's game, whose windows may make sound. |
| 137 | 5 | `static boolean audibleHere(boolean players, Properties p)` | Whether a window may make sound: a player's game, not on Monocle's headless glass, and not turned off by -Dcbs.sound=off. |
| 144 | 13 | `static Sound forWindow()` | A window's sound: JavaFX's in a player's game, silent everywhere else. |
| 165 | 17 | `void hello()` | The click played without a press, and a line saying it played or why not: -Dcbs.sound=check's. |
| 187 | 7 | `static ThreadPoolExecutor thread(String name)` | The sound thread: one daemon, QUEUE_MOST tasks waiting at most, one more dropped rather than waited for. |

### the state (lines 195-239)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 3 | `private Sound()` | A silent one: no speaker, no thread, nothing read. |
| 224 | 10 | `Sound(Speaker speaker, Executor runner, LongSupplier clockMs, Random shuffle, List<Credits.SoundFile> tracks, Function<String, ...` | One that plays through this speaker on this runner (SoundBench's with a recording speaker). |
| 236 | 3 | `public boolean audible()` | Whether this makes any sound at all: false in every harness, bench and probe. |

### the volumes (lines 240-258)

| line | len | member | says |
|---:|---:|---|---|
| 243 | 5 | `static double gain(boolean muted, int master, int part)` | A gain from 0 to 1 for a part's volume under the master, 0 when muted: the product squared, so the slider's middle sounds like the middle. |
| 250 | 5 | `void levels(GamePrefs p)` | The volumes Settings keeps, taken at once: the playing track's too. |
| 256 | 1 | `double effectGain()` |  |
| 257 | 1 | `double musicGain()` |  |

### the effects (lines 259-312)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 25 | `public void play(Effect e)` | An effect played, on the sound thread, unless it is silent, muted, played within its gap, or broken. |
| 289 | 3 | `private void fail(String file, String why)` | A file that could not be played: said once, and never tried again. |
| 293 | 4 | `private void say(String line)` |  |
| 299 | 13 | `private void run(Runnable task)` | A task on the sound thread; one it refuses (shut down, or its queue full) is dropped. |

### the music (lines 313-392)

| line | len | member | says |
|---:|---:|---|---|
| 316 | 5 | `void music()` | The music started, once, on shuffle: every track once before any plays again, never the same twice running. |
| 323 | 28 | `private void next()` | The next track played: the first of the bag that is not broken, the bag dealt again when it is empty; silence when every track is broken. |
| 353 | 7 | `private void deal()` | The tracks not broken, shuffled into the bag; the one just played never first, so none plays twice running. |
| 362 | 1 | `Credits.SoundFile playing()` | The track playing, or null. |
| 365 | 8 | `static boolean musicListed()` | Whether the build lists any music (Credits.SOUNDS): Settings says so under the Music volume when it does not. |
| 375 | 5 | `void close()` | Everything stopped, as the window closes. |
| 385 | 7 | `static boolean pressable(javafx.scene.Node n)` | Whether a press on this node is a press on something pressable, it or a parent: a button that is not disabled, or a node the game marks with the hand cursor (its chips, tiles and rows). |

### the month's news (lines 393-445)

| line | len | member | says |
|---:|---:|---|---|
| 405 | 1 | `int heardMonth()` | The month the window last heard, Integer.MIN_VALUE before the first. |
| 408 | 1 | `List<Object> redsHeard()` | The reds the last month heard was handed. |
| 411 | 1 | `Effect newsHeard()` | The last month heard's news: MILESTONE, WARNING, or null for none (a first month, or nothing new); muted, it is still decided, and not played. |
| 418 | 17 | `void month(int month, Supplier<Collection<?>> reds, Supplier<String> milestone)` | A month landed: a milestone not heard before chimes, else an alert red now that was not red in the last QUIET_MONTHS months stings. |
| 437 | 8 | `void forget()` | Another city is on screen: nothing of the last one's news is this one's. |

### JavaFX's speaker (lines 446-496)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 44 | **type** `private static final class Fx implements Speaker` | The real one, on the sound thread alone: AudioClips kept by file, one MediaPlayer at a time. |
| 458 | 3 | `public void effect(URL file, double gain)` _(in Sound.Fx)_ |  |
| 463 | 9 | `public void track(URL file, double gain, Runnable ended, Consumer<String> failed)` _(in Sound.Fx)_ |  |
| 474 | 6 | `public void trackGain(double gain)` _(in Sound.Fx)_ |  |
| 482 | 5 | `public void close()` _(in Sound.Fx)_ |  |
| 488 | 7 | `private void stopTrack()` _(in Sound.Fx)_ |  |

