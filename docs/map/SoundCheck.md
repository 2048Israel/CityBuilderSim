# SoundCheck.java - 795 lines · 22 methods · 4 constants · harnesses

`ham/citybuildersim/SoundCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> SND1's harness: the game's first sound - the effects tools.SoundEffects makes, the list that credits them, the volumes Settings keeps,
> and ui.Sound, which plays them through a speaker that here only writes down what it is asked (SoundBench's ear).
> 
> What it has to prove:
>   1. Every effect is in the build, a short, quiet 16-bit mono WAV at 44.1 kHz that starts and ends in silence, and the generator in
>      the repository makes the same bytes again.
>   2. Every audio file has its row in audio/credits.tsv with a licence, and every row its file; docs/notes/audio.md names each with its
>      licence; the Credits page has "The sounds", naming each effect.
>   3. The volumes: the defaults, kept to 0-100, written and read back on scratch (a file without them reads the defaults), and the gain
>      they make: 0 muted, the product squared, never above 1.
>   4. A file missing or unplayable is silence and one line, never thrown and never tried again; a track that cannot open or fails while
>      it plays gives way to the next, and when none can play the music stops with a line.
>   5. The shuffle: every track once before any plays again, never the same twice running; a track that ends is followed by the next.
>   6. The gaps: an effect again inside its gap is one sound, past it two; muted, nothing is asked of the speaker.
>   7. Never on the caller's thread: the speaker is asked on the sound thread, and a press while it is busy returns at once, a full queue
>      dropping what does not fit.
>   8. The month: a city's first month only listens; an alert new to red stings once, again only after QUIET_MONTHS months quiet; a new
>      milestone chimes, over a sting; once a month; another city forgets the last one's news.
>   9. Silent by default: a window made in a harness is silent, as is a player's game on Monocle or with -Dcbs.sound=off; no sound thread
>      runs in this JVM; only CityBuilderSim.main marks a player's game. -Dcbs.sound=check plays the click unpressed and says whether
>      it played: a smoke run's proof that the media natives load.
>  10. The window's hooks, heard through the ear: the window starts at the volumes kept with the game (written to the town's scratch
>      before it opens); a primary press on a button clicks, other presses do not; an order placed, a bond sold for a run, plots bought
>      on a bond, a letter's toast, Borrow pressed; the first month only listened to, and a month landed by the window's own clock heard
>      with exactly the reds the model has.
>  11. Settings: the mute and the three volumes at the kept values, a note while the build has no music, and a change written to the
>      city's scratch folder.
> 
> WHY THIS EXISTS. SND1 (Jerus, 2026-12-11: "i just realized the game has no sounds"). Every window a harness makes is silent, so
> nothing else in the suite would see a sound go missing, play on the screen's thread, or play at all where it must not.

**Uses:** [SoundBench](SoundBench.md) (128), [Sound](Sound.md) (44), [GamePrefs](GamePrefs.md) (44), [Credits](Credits.md) (15), [SoundEffects](SoundEffects.md) (8), [BorrowCheck](BorrowCheck.md) (7), [FollowBench](FollowBench.md) (6), [FundingBench](FundingBench.md) (5), [GapFundingCheck](GapFundingCheck.md) (4), [GameFiles](GameFiles.md) (2), [Game](Game.md) (2), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [FundingPageCheck](FundingPageCheck.md) (2), [Notice](Notice.md) (2), [BorrowBench](BorrowBench.md) (2), [FrameBench](FrameBench.md) (1), [Alerts](Alerts.md) (1), [Auction](Auction.md) (1)

## Sections

| line | section |
|---:|---|
| 101 | · 1 |
| 164 | · 2 |
| 221 | · 3 |
| 271 | · 4 |
| 326 | · 5 |
| 360 | · 6 |
| 399 | · 7 |
| 491 | · 8 |
| 531 | · 9 |
| 576 | · 10, 11 |
| 772 | · the hand |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `SoundCheck.out` | `System.out` |  |
| 73 | `SoundCheck.LONGEST_EFFECT_S` | `2.0` | The longest an effect may be (s): a sound longer than this is music, not an answer to a press. |
| 76 | `SoundCheck.EDGE_MOST` | `0.002` | The most the first and last samples may be, as a share of full scale: a fade, not a step the speaker ticks on. |
| 579 | `SoundCheck.LEFT_MASTER` | `50, LEFT_MUSIC = 20, LEFT_EFFECTS = 60` | The volumes the window's player left before it opens (section 10): none of them a default. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 66 | 730 | **type** `public class SoundCheck` | SND1's harness: the game's first sound - the effects tools.SoundEffects makes, the list that credits them, the volumes Settings keeps, and ui.Sound, which plays them through a speaker that here only writes down what i... |
| 78 | 22 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 101-163)

| line | len | member | says |
|---:|---:|---|---|
| 103 | 27 | `static void effects() throws Exception` |  |
| 132 | 31 | **type** `record Wav(boolean pcm, int channels, int rate, int bits, double[] samples)` | A WAV file's format and its samples in -1 to 1; null when it is not a RIFF WAVE. |
| 133 | 21 | `static Wav read(byte[] b)` _(in SoundCheck.Wav)_ |  |
| 155 | 5 | `double peak()` _(in SoundCheck.Wav)_ |  |
| 161 | 1 | `public String toString()` _(in SoundCheck.Wav)_ |  |

### 2 (lines 164-220)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 54 | `static void list() throws Exception` |  |

### 3 (lines 221-270)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 47 | `static void volumes() throws Exception` |  |

### 4 (lines 271-325)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 52 | `static void failures() throws Exception` |  |

### 5 (lines 326-359)

| line | len | member | says |
|---:|---:|---|---|
| 328 | 31 | `static void shuffle() throws Exception` |  |

### 6 (lines 360-398)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 36 | `static void gaps() throws Exception` |  |

### 7 (lines 399-490)

| line | len | member | says |
|---:|---:|---|---|
| 401 | 89 | `static void thread() throws Exception` |  |

### 8 (lines 491-530)

| line | len | member | says |
|---:|---:|---|---|
| 493 | 37 | `static void month() throws Exception` |  |

### 9 (lines 531-575)

| line | len | member | says |
|---:|---:|---|---|
| 533 | 35 | `static void silence() throws Exception` |  |
| 570 | 5 | `static void noSoundThread()` | No thread of the real Sound's name in this JVM: nothing here made a player's Sound. |

### 10, 11 (lines 576-771)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 156 | `static void window() throws Exception` |  |
| 738 | 33 | `static void settings(Game g, FundingBench b, SoundBench s) throws Exception` |  |

### the hand (lines 772-795)

| line | len | member | says |
|---:|---:|---|---|
| 774 | 1 | **type** `interface Work` |  |
| 774 | 1 | `void run() throws Exception` _(in SoundCheck.Work)_ |  |
| 775 | 1 | **type** `interface Get<T>` |  |
| 775 | 1 | `T get() throws Exception` _(in SoundCheck.Get)_ |  |
| 777 | 5 | `static void quietly(Work work) throws Exception` |  |
| 783 | 5 | `static<T> T quietlyGet(Get<T> work) throws Exception` |  |
| 789 | 1 | `static void check(String label, boolean ok)` |  |
| 791 | 4 | `static void check(String label, boolean ok, String detail)` |  |

