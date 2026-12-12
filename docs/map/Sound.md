# Sound.java - 582 lines · 44 methods · 10 constants · interface

`ham/citybuildersim/ui/Sound.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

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
> the clips are made, the natives loaded and the tracks opened there. Its queue is short for effects, and
> an effect that finds QUEUE_MOST waiting is dropped: a sound late is worse than none. The music's own
> tasks (its start, the next track, its volume, the close) are never dropped (FRZ2): until then a burst of
> clicks could drop the next track, and the music stopped for good.
> 
> <p>A FAILURE IS SILENCE AND A LINE. A file missing from the build, or one the platform cannot play, says so
> once in the log ("Sound: ...") and is not tried again; nothing is thrown. A track that fails is taken out
> of the shuffle, and when none is left the music stops.

**Uses:** [Credits](Credits.md) (15), [GamePrefs](GamePrefs.md) (2)

**Used by (7):** [BorrowScreen](BorrowScreen.md), [BuildScreen](BuildScreen.md), [CityBuilderSim](CityBuilderSim.md), [LandScreen](LandScreen.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 59 | · the dials |
| 110 | · what plays |
| 133 | · whose game this is |
| 231 | · the state |
| 284 | · the volumes |
| 310 | · the effects |
| 384 | · the music |
| 469 | · the month's news |
| 522 | · JavaFX's speaker |

## Enum constants

| line | constant | says |
|---:|---|---|
| 88 | `Sound.Effect.CLICK` | A press on anything that can be pressed. |
| 90 | `Sound.Effect.PLACED` | An order placed: a building, or a run of them. |
| 92 | `Sound.Effect.BOND` | Paper issued: a bond or a bill sold for cash. |
| 94 | `Sound.Effect.WARNING` | A warning: an alert turned red, or a letter the clock stops for. |
| 96 | `Sound.Effect.MILESTONE` | A milestone: the city past 1,000, 10,000, 100,000 or a million people. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `Sound.CLICK_GAP_MS` | `60` | The least time between two clicks (ms): a press that bounces is one click. |
| 65 | `Sound.PLACED_GAP_MS` | `300` | The least time between two "placed" sounds (ms): a run of orders placed in one press is one sound. |
| 68 | `Sound.BOND_GAP_MS` | `600` | The least time between two "bond issued" sounds (ms). |
| 71 | `Sound.WARNING_GAP_MS` | `8_000` | The least time between two warnings (ms): at 50x a month passes in a tenth of a second, and the sting must not chatter. |
| 74 | `Sound.MILESTONE_GAP_MS` | `3_000` | The least time between two milestone chimes (ms). |
| 77 | `Sound.QUIET_MONTHS` | `12` | A red alert stings again only after this many months without being red: one that flickers about its line is heard once. |
| 80 | `Sound.QUEUE_MOST` | `16` | How many effects may wait for the sound thread; one more is dropped. |
| 83 | `Sound.EFFECTS` | `"/audio/effects/"` | Where the effects are in the jar. |
| 194 | `Sound.CHECK` | `"check"` | -Dcbs.sound=check: the window, once made, plays the click and says in the log whether it did. |
| 216 | `Sound.THREAD` | `"cbs-sound"` | The sound thread's name. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 98 | `final String file` |  |
| 99 | `final long gapMs` |  |
| 136 | `private static volatile boolean playersGame` | Whether this JVM is a player's game: set by CityBuilderSim.main alone. |
| 233 | `private final Speaker speaker` | null: silent |
| 234 | `private final Executor runner` | null: silent |
| 235 | `private final LongSupplier clockMs` |  |
| 236 | `private final Random shuffle` |  |
| 237 | `private final List<Credits.SoundFile> tracks` |  |
| 238 | `private final Function<String, URL> find` |  |
| 240 | `private volatile double effectGain, musicGain` |  |
| 241 | `private final long[] lastPlayed` |  |
| 242 | `private final Set<String> broken` |  |
| 245 | `private final AtomicInteger effectsWaiting` | Effects handed to the sound thread and not yet begun: one past QUEUE_MOST is dropped (FRZ2). |
| 248 | `private final AtomicBoolean gainWaiting` | Whether the playing track's gain waits on the sound thread already: one waits at most, and sets the latest (REV-FRZ2). |
| 251 | `private final Deque<Credits.SoundFile> bag` | The music: the shuffled tracks still to play, the one playing, and whether it has been started; the sound thread's alone. |
| 252 | `private volatile Credits.SoundFile playing` |  |
| 253 | `private Credits.SoundFile lastTrack` |  |
| 255 | `private long plays` | How many plays the speaker has been asked for: a play's end counts only while it is the last (FRZ2); the sound thread's alone. |
| 256 | `private volatile boolean musicStarted` |  |
| 257 | `private boolean musicGone` |  |
| 260 | `volatile String lastSaid` | The last line this said, for the harness. |
| 471 | `private int heardMonth` |  |
| 472 | `private boolean fresh` |  |
| 473 | `private final Map<Object, Integer> redSeen` |  |
| 474 | `private String milestoneHeard` |  |
| 477 | `private List<Object> redsHeard` | What the last month heard was handed as red, and its news (null for none): the harness's reading. |
| 478 | `private Effect newsHeard` |  |
| 530 | `private final Map<URL, javafx.scene.media.AudioClip> clips` |  |
| 531 | `private javafx.scene.media.MediaPlayer player` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 526 | **type** `public final class Sound` | The game's sound (SND1): the one class that plays anything. |

### the dials (lines 59-109)

| line | len | member | says |
|---:|---:|---|---|
| 86 | 23 | **type** `public enum Effect` | The effects: each a WAV file under EFFECTS, and the least time between two of it. |
| 101 | 4 | `Effect(String file, long gapMs)` _(in Sound.Effect)_ |  |
| 107 | 1 | `public String resource()` _(in Sound.Effect)_ | Its file in the jar. |

### what plays (lines 110-132)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 16 | **type** `interface Speaker` | What turns an effect or a track into sound: JavaFX's media in a player's game; a harness's own records what it was asked, and can fail as a missing device or a bad file would. |
| 118 | 1 | `void effect(URL file, double gain) throws Exception` _(in Sound.Speaker)_ | One effect, at a gain from 0 to 1; throws when it cannot. |
| 121 | 1 | `void prepare(URL file) throws Exception` _(in Sound.Speaker)_ | One effect loaded and not played, so the first press that wants it does not wait for it; throws when it cannot. |
| 124 | 1 | `void track(URL file, double gain, Runnable ended, Consumer<String> failed) throws Exception` _(in Sound.Speaker)_ | A track started at a gain, the last stopped; `ended` runs when it ends, `failed` with the reason when it cannot play, on any thread. |
| 127 | 1 | `void trackGain(double gain)` _(in Sound.Speaker)_ | The playing track's gain; 0 pauses it, more than 0 plays it on. |
| 130 | 1 | `void close()` _(in Sound.Speaker)_ | Everything stopped and let go. |

### whose game this is (lines 133-230)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 3 | `public static void playersGame()` | Marks this JVM a player's game, whose windows may make sound. |
| 144 | 5 | `static boolean audibleHere(boolean players, Properties p)` | Whether a window may make sound: a player's game, not on Monocle's headless glass, and not turned off by -Dcbs.sound=off. |
| 151 | 14 | `static Sound forWindow()` | A window's sound: JavaFX's in a player's game, silent everywhere else. |
| 171 | 18 | `void prepare()` | Every effect loaded on the sound thread as the window opens, none played (FRZ2). |
| 197 | 17 | `void hello()` | The click played without a press, and a line saying it played or why not: -Dcbs.sound=check's. |
| 223 | 7 | `static ThreadPoolExecutor thread(String name)` | The sound thread: one daemon, its queue unbounded so the music's own tasks always go in (FRZ2), each bounded by what asks: the start once, a next track per play's end, one gain waiting (REV-FRZ2), the close once. |

### the state (lines 231-283)

| line | len | member | says |
|---:|---:|---|---|
| 263 | 3 | `private Sound()` | A silent one: no speaker, no thread, nothing read. |
| 268 | 10 | `Sound(Speaker speaker, Executor runner, LongSupplier clockMs, Random shuffle, List<Credits.SoundFile> tracks, Function<String, ...` | One that plays through this speaker on this runner (SoundBench's with a recording speaker). |
| 280 | 3 | `public boolean audible()` | Whether this makes any sound at all: false in every harness, bench and probe. |

### the volumes (lines 284-309)

| line | len | member | says |
|---:|---:|---|---|
| 287 | 5 | `static double gain(boolean muted, int master, int part)` | A gain from 0 to 1 for a part's volume under the master, 0 when muted: the product squared, so the slider's middle sounds like the middle. |
| 297 | 9 | `void levels(GamePrefs p)` | The volumes Settings keeps, taken at once: the playing track's too, by one task on the sound thread however often a slider moves while the speaker is busy (REV-FRZ2: each move queued its own), which sets the gain as i... |
| 307 | 1 | `double effectGain()` |  |
| 308 | 1 | `double musicGain()` |  |

### the effects (lines 310-383)

| line | len | member | says |
|---:|---:|---|---|
| 313 | 25 | `public void play(Effect e)` | An effect played, on the sound thread, unless it is silent, muted, played within its gap, or broken. |
| 340 | 3 | `private void fail(String file, String why)` | A file that could not be played: said once, and never tried again. |
| 344 | 4 | `private void say(String line)` |  |
| 353 | 10 | `private void effect(Runnable task)` | An effect's task on the sound thread, dropped when QUEUE_MOST effects already wait for it: a late sound is worth nothing. |
| 368 | 15 | `private boolean run(Runnable task)` | A task on the sound thread, the music's own as they are (FRZ2): never dropped while the thread runs, its queue being unbounded; refused once it is shut down. |

### the music (lines 384-468)

| line | len | member | says |
|---:|---:|---|---|
| 387 | 5 | `void music()` | The music started, once, on shuffle: every track once before any plays again, never the same twice running. |
| 394 | 33 | `private void next()` | The next track played: the first of the bag that is not broken, the bag dealt again when it is empty; silence when every track is broken. |
| 429 | 7 | `private void deal()` | The tracks not broken, shuffled into the bag; the one just played never first, so none plays twice running. |
| 438 | 1 | `Credits.SoundFile playing()` | The track playing, or null. |
| 441 | 8 | `static boolean musicListed()` | Whether the build lists any music (Credits.SOUNDS): Settings says so under the Music volume when it does not. |
| 451 | 5 | `void close()` | Everything stopped, as the window closes. |
| 461 | 7 | `static boolean pressable(javafx.scene.Node n)` | Whether a press on this node is a press on something pressable, it or a parent: a button that is not disabled, or a node the game marks with the hand cursor (its chips, tiles and rows). |

### the month's news (lines 469-521)

| line | len | member | says |
|---:|---:|---|---|
| 481 | 1 | `int heardMonth()` | The month the window last heard, Integer.MIN_VALUE before the first. |
| 484 | 1 | `List<Object> redsHeard()` | The reds the last month heard was handed. |
| 487 | 1 | `Effect newsHeard()` | The last month heard's news: MILESTONE, WARNING, or null for none (a first month, or nothing new); muted, it is still decided, and not played. |
| 494 | 17 | `void month(int month, Supplier<Collection<?>> reds, Supplier<String> milestone)` | A month landed: a milestone not heard before chimes, else an alert red now that was not red in the last QUIET_MONTHS months stings. |
| 513 | 8 | `void forget()` | Another city is on screen: nothing of the last one's news is this one's. |

### JavaFX's speaker (lines 522-582)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 54 | **type** `private static final class Fx implements Speaker` | The real one, on the sound thread alone: AudioClips kept by file, one MediaPlayer at a time. |
| 534 | 3 | `public void effect(URL file, double gain)` _(in Sound.Fx)_ |  |
| 539 | 3 | `public void prepare(URL file)` _(in Sound.Fx)_ |  |
| 544 | 3 | `private javafx.scene.media.AudioClip clip(URL file)` _(in Sound.Fx)_ | The file's clip, made (and the natives loaded, the first time) when it is first wanted. |
| 549 | 9 | `public void track(URL file, double gain, Runnable ended, Consumer<String> failed)` _(in Sound.Fx)_ |  |
| 560 | 6 | `public void trackGain(double gain)` _(in Sound.Fx)_ |  |
| 568 | 5 | `public void close()` _(in Sound.Fx)_ |  |
| 574 | 7 | `private void stopTrack()` _(in Sound.Fx)_ |  |

