# SoundCheck.java - 681 lines · 22 methods · 3 constants · harnesses

`ham/citybuildersim/SoundCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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
>  10. The window's hooks, heard through the ear: a primary press on a button clicks, other presses do not; an order placed, a bond sold
>      for a run, Borrow pressed; the clock's month.
>  11. Settings: the mute and the three volumes at the kept values, a note while the build has no music, and a change written to the
>      city's scratch folder.
> 
> WHY THIS EXISTS. SND1 (Jerus, 2026-12-11: "i just realized the game has no sounds"). Every window a harness makes is silent, so
> nothing else in the suite would see a sound go missing, play on the screen's thread, or play at all where it must not.

**Uses:** [SoundBench](SoundBench.md) (108), [GamePrefs](GamePrefs.md) (40), [Sound](Sound.md) (36), [Credits](Credits.md) (15), [SoundEffects](SoundEffects.md) (8), [BorrowCheck](BorrowCheck.md) (7), [FundingBench](FundingBench.md) (4), [GapFundingCheck](GapFundingCheck.md) (4), [FollowBench](FollowBench.md) (3), [GameFiles](GameFiles.md) (2), [Game](Game.md) (2), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [FundingPageCheck](FundingPageCheck.md) (2), [BorrowBench](BorrowBench.md) (2), [FrameBench](FrameBench.md) (1), [Auction](Auction.md) (1)

## Sections

| line | section |
|---:|---|
| 99 | · 1 |
| 162 | · 2 |
| 219 | · 3 |
| 269 | · 4 |
| 319 | · 5 |
| 353 | · 6 |
| 392 | · 7 |
| 435 | · 8 |
| 475 | · 9 |
| 520 | · 10, 11 |
| 658 | · the hand |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 68 | `SoundCheck.out` | `System.out` |  |
| 71 | `SoundCheck.LONGEST_EFFECT_S` | `2.0` | The longest an effect may be (s): a sound longer than this is music, not an answer to a press. |
| 74 | `SoundCheck.EDGE_MOST` | `0.002` | The most the first and last samples may be, as a share of full scale: a fade, not a step the speaker ticks on. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 618 | **type** `public class SoundCheck` | SND1's harness: the game's first sound - the effects tools.SoundEffects makes, the list that credits them, the volumes Settings keeps, and ui.Sound, which plays them through a speaker that here only writes down what i... |
| 76 | 22 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 99-161)

| line | len | member | says |
|---:|---:|---|---|
| 101 | 27 | `static void effects() throws Exception` |  |
| 130 | 31 | **type** `record Wav(boolean pcm, int channels, int rate, int bits, double[] samples)` | A WAV file's format and its samples in -1 to 1; null when it is not a RIFF WAVE. |
| 131 | 21 | `static Wav read(byte[] b)` _(in SoundCheck.Wav)_ |  |
| 153 | 5 | `double peak()` _(in SoundCheck.Wav)_ |  |
| 159 | 1 | `public String toString()` _(in SoundCheck.Wav)_ |  |

### 2 (lines 162-218)

| line | len | member | says |
|---:|---:|---|---|
| 164 | 54 | `static void list() throws Exception` |  |

### 3 (lines 219-268)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 47 | `static void volumes() throws Exception` |  |

### 4 (lines 269-318)

| line | len | member | says |
|---:|---:|---|---|
| 271 | 47 | `static void failures() throws Exception` |  |

### 5 (lines 319-352)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 31 | `static void shuffle() throws Exception` |  |

### 6 (lines 353-391)

| line | len | member | says |
|---:|---:|---|---|
| 355 | 36 | `static void gaps() throws Exception` |  |

### 7 (lines 392-434)

| line | len | member | says |
|---:|---:|---|---|
| 394 | 40 | `static void thread() throws Exception` |  |

### 8 (lines 435-474)

| line | len | member | says |
|---:|---:|---|---|
| 437 | 37 | `static void month() throws Exception` |  |

### 9 (lines 475-519)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 35 | `static void silence() throws Exception` |  |
| 514 | 5 | `static void noSoundThread()` | No thread of the real Sound's name in this JVM: nothing here made a player's Sound. |

### 10, 11 (lines 520-657)

| line | len | member | says |
|---:|---:|---|---|
| 522 | 101 | `static void window() throws Exception` |  |
| 624 | 33 | `static void settings(Game g, FundingBench b, SoundBench s) throws Exception` |  |

### the hand (lines 658-681)

| line | len | member | says |
|---:|---:|---|---|
| 660 | 1 | **type** `interface Work` |  |
| 660 | 1 | `void run() throws Exception` _(in SoundCheck.Work)_ |  |
| 661 | 1 | **type** `interface Get<T>` |  |
| 661 | 1 | `T get() throws Exception` _(in SoundCheck.Get)_ |  |
| 663 | 5 | `static void quietly(Work work) throws Exception` |  |
| 669 | 5 | `static<T> T quietlyGet(Get<T> work) throws Exception` |  |
| 675 | 1 | `static void check(String label, boolean ok)` |  |
| 677 | 4 | `static void check(String label, boolean ok, String detail)` |  |

