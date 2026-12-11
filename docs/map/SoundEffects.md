# SoundEffects.java - 184 lines · 15 methods · 6 constants · tools

`ham/citybuildersim/tools/SoundEffects.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The game's sound effects, made in code and written as WAV files (SND1): a click, a building placed, a bond
> issued, a warning and a milestone, each short, soft and low, as suits a ledger. ui.Sound plays them from the
> jar's audio/effects folder; this writes that folder, and SoundCheck holds the files to what it makes, byte
> for byte.
> 
> WHY THIS EXISTS. Jerus, 2026-12-11: "i just realized the game has no sounds". Effects made from a few sine
> partials under an envelope need no licence and no download, and anyone can make them again from this file:
> "java -cp target/classes ham.citybuildersim.tools.SoundEffects" writes src/main/resources/audio/effects.
> 
> THE SAME BYTES ON EVERY MACHINE. Only StrictMath, Java's strict double arithmetic and a fixed generator for
> the one noise, so the laptop, the gate box and a player's PC make the same files; the harness compares them
> with the jar's copies.

**Used by (1):** [SoundCheck](SoundCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `SoundEffects.RATE` | `44_100` | The samples a second: CD's rate, which every sound card plays without converting. |
| 31 | `SoundEffects.NAMES` | `List.of("click", "placed", "bond", "warning", "milestone")` | The effects' names, each written as NAME.wav. |
| 34 | `SoundEffects.PEAK_MOST` | `0.5` | The loudest any effect is made, as a share of full scale: the volumes in Settings scale it down from there, never up. |
| 37 | `SoundEffects.FADE_IN` | `0.002` | How long the start rises from silence (s): no step at the first sample, which a speaker plays as a tick. |
| 40 | `SoundEffects.FADE_OUT` | `0.012` | How long the end falls to silence (s), for the same reason. |
| 43 | `SoundEffects.FOLDER` | `Path.of("src", "main", "resources", "audio", "effects")` | Where main() writes the files when it is given no folder. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 162 | **type** `public final class SoundEffects` | The game's sound effects, made in code and written as WAV files (SND1): a click, a building placed, a bond issued, a warning and a milestone, each short, soft and low, as suits a ledger. |
| 25 | 1 | `private SoundEffects()` |  |
| 46 | 9 | `public static void main(String[] args) throws IOException` | Writes every effect into the folder given, or src/main/resources/audio/effects. |
| 57 | 3 | `public static byte[] wav(String name)` | One effect as a WAV file's bytes. |
| 62 | 15 | `public static double[] samples(String name)` | One effect's samples, each in -1 to 1, its loudest at its own peak. |
| 79 | 6 | `static double[] shaped(double seconds, double peak, java.util.function.DoubleUnaryOperator at)` | The samples of a sound of this length, made by `at` at each sample's time, faded in and out and scaled to `peak`. |
| 87 | 15 | `static double[] finish(double[] s, double peak)` | Faded in and out, and scaled so its loudest sample is `peak`. |
| 104 | 5 | `static double partial(double t, double hz, double from, double tau, double amp)` | A sine at `hz` starting at `from` (s), falling away with time constant `tau` (s), at `amp`; nothing before it starts. |
| 111 | 3 | `static double mallet(double t, double hz, double from)` | A mallet note: the fundamental ringing, its octave and twelfth short. |
| 116 | 6 | `static double muted(double t, double hz, double from)` | A muted note: mostly fundamental, a little octave, a slow start so it is felt more than heard. |
| 124 | 3 | `static double bell(double t, double hz, double from)` | A small bell: the fundamental ringing longest, the octave and the twelfth fading sooner. |
| 129 | 17 | `static double[] placed()` | The building placed: a knock at about 120 Hz falling to 80, its octave, and a low-passed tick of noise at the hit. |
| 148 | 22 | `public static byte[] wav(double[] s)` | Samples as a 16-bit mono PCM WAV file at RATE: the RIFF header, then the samples little-endian. |
| 171 | 3 | `private static void ascii(ByteArrayOutputStream out, String s)` |  |
| 175 | 4 | `private static void le16(ByteArrayOutputStream out, int v)` |  |
| 180 | 4 | `private static void le32(ByteArrayOutputStream out, int v)` |  |

