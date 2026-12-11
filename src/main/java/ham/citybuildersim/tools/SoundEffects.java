package ham.citybuildersim.tools;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The game's sound effects, made in code and written as WAV files (SND1): a click, a building placed, a bond
 * issued, a warning and a milestone, each short, soft and low, as suits a ledger. ui.Sound plays them from the
 * jar's audio/effects folder; this writes that folder, and SoundCheck holds the files to what it makes, byte
 * for byte.
 *
 * WHY THIS EXISTS. Jerus, 2026-12-11: "i just realized the game has no sounds". Effects made from a few sine
 * partials under an envelope need no licence and no download, and anyone can make them again from this file:
 * "java -cp target/classes ham.citybuildersim.tools.SoundEffects" writes src/main/resources/audio/effects.
 *
 * THE SAME BYTES ON EVERY MACHINE. Only StrictMath, Java's strict double arithmetic and a fixed generator for
 * the one noise, so the laptop, the gate box and a player's PC make the same files; the harness compares them
 * with the jar's copies.
 */
public final class SoundEffects {

    private SoundEffects() { }

    /** The samples a second: CD's rate, which every sound card plays without converting. */
    public static final int RATE = 44_100;

    /** The effects' names, each written as NAME.wav. */
    public static final List<String> NAMES = List.of("click", "placed", "bond", "warning", "milestone");

    /** The loudest any effect is made, as a share of full scale: the volumes in Settings scale it down from there, never up. */
    public static final double PEAK_MOST = 0.5;

    /** How long the start rises from silence (s): no step at the first sample, which a speaker plays as a tick. */
    static final double FADE_IN = 0.002;

    /** How long the end falls to silence (s), for the same reason. */
    static final double FADE_OUT = 0.012;

    /** Where main() writes the files when it is given no folder. */
    static final Path FOLDER = Path.of("src", "main", "resources", "audio", "effects");

    /** Writes every effect into the folder given, or src/main/resources/audio/effects. */
    public static void main(String[] args) throws IOException {
        Path to = args.length > 0 ? Path.of(args[0]) : FOLDER;
        Files.createDirectories(to);
        for (String name : NAMES) {
            byte[] wav = wav(name);
            Files.write(to.resolve(name + ".wav"), wav);
            System.out.println(String.format("%-10s %6d bytes  %.3f s", name, wav.length, samples(name).length / (double) RATE));
        }
    }

    /** One effect as a WAV file's bytes. */
    public static byte[] wav(String name) {
        return wav(samples(name));
    }

    /** One effect's samples, each in -1 to 1, its loudest at its own peak. */
    public static double[] samples(String name) {
        return switch (name) {
            // A soft tick: a short high partial and its octave, gone in a few milliseconds.
            case "click" -> shaped(0.045, 0.30, t -> partial(t, 1_760, 0, 0.006, 1) + partial(t, 3_100, 0, 0.003, 0.4));
            // A building placed: a low wooden knock, falling a little in pitch, with a breath of noise at the hit.
            case "placed" -> placed();
            // A bond issued: two mallet notes a fifth apart, A4 then E5.
            case "bond" -> shaped(0.65, 0.42, t -> mallet(t, 440.00, 0) + mallet(t, 659.26, 0.11));
            // A warning: two low, muted notes falling a major third, E4 then C4.
            case "warning" -> shaped(0.95, 0.46, t -> muted(t, 329.63, 0) + muted(t, 261.63, 0.22));
            // A milestone: a bell arpeggio up the C major chord, C5 E5 G5 C6.
            case "milestone" -> shaped(1.9, 0.40, t -> bell(t, 523.25, 0) + bell(t, 659.26, 0.12) + bell(t, 783.99, 0.24) + 0.8 * bell(t, 1_046.50, 0.36));
            default -> throw new IllegalArgumentException("no effect called " + name);
        };
    }

    /** The samples of a sound of this length, made by `at` at each sample's time, faded in and out and scaled to `peak`. */
    static double[] shaped(double seconds, double peak, java.util.function.DoubleUnaryOperator at) {
        int n = (int) StrictMath.round(seconds * RATE);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) s[i] = at.applyAsDouble(i / (double) RATE);
        return finish(s, peak);
    }

    /** Faded in and out, and scaled so its loudest sample is `peak`. */
    static double[] finish(double[] s, double peak) {
        int in = (int) (FADE_IN * RATE), out = (int) (FADE_OUT * RATE);
        for (int i = 0; i < s.length; i++) {
            double g = 1;
            if (i < in) g = i / (double) in;
            int left = s.length - 1 - i;
            if (left < out) g = StrictMath.min(g, left / (double) out);
            s[i] *= g;
        }
        double most = 0;
        for (double v : s) most = StrictMath.max(most, StrictMath.abs(v));
        double scale = most == 0 ? 0 : StrictMath.min(peak, PEAK_MOST) / most;
        for (int i = 0; i < s.length; i++) s[i] *= scale;
        return s;
    }

    /** A sine at `hz` starting at `from` (s), falling away with time constant `tau` (s), at `amp`; nothing before it starts. */
    static double partial(double t, double hz, double from, double tau, double amp) {
        double u = t - from;
        if (u < 0) return 0;
        return amp * StrictMath.sin(2 * StrictMath.PI * hz * u) * StrictMath.exp(-u / tau);
    }

    /** A mallet note: the fundamental ringing, its octave and twelfth short. */
    static double mallet(double t, double hz, double from) {
        return partial(t, hz, from, 0.18, 1) + partial(t, 2 * hz, from, 0.07, 0.30) + partial(t, 3 * hz, from, 0.03, 0.10);
    }

    /** A muted note: mostly fundamental, a little octave, a slow start so it is felt more than heard. */
    static double muted(double t, double hz, double from) {
        double u = t - from;
        if (u < 0) return 0;
        double rise = StrictMath.min(1, u / 0.010);
        return rise * (partial(t, hz, from, 0.26, 1) + partial(t, 2 * hz, from, 0.09, 0.22));
    }

    /** A small bell: the fundamental ringing longest, the octave and the twelfth fading sooner. */
    static double bell(double t, double hz, double from) {
        return partial(t, hz, from, 0.55, 1) + partial(t, 2 * hz, from, 0.28, 0.35) + partial(t, 3 * hz, from, 0.12, 0.12);
    }

    /** The building placed: a knock at about 120 Hz falling to 80, its octave, and a low-passed tick of noise at the hit. */
    static double[] placed() {
        int n = (int) StrictMath.round(0.34 * RATE);
        double[] s = new double[n];
        double phase = 0, noise = 0;
        long seed = 0x5EED_5D1L;
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double hz = 80 + 40 * StrictMath.exp(-t / 0.05);
            phase += 2 * StrictMath.PI * hz / RATE;
            double knock = StrictMath.sin(phase) * StrictMath.exp(-t / 0.075) + 0.35 * StrictMath.sin(2 * phase) * StrictMath.exp(-t / 0.035);
            seed = seed * 6364136223846793005L + 1442695040888963407L;          // Knuth's MMIX generator: the same noise everywhere
            double white = ((seed >>> 11) / (double) (1L << 53)) * 2 - 1;
            noise += 0.12 * (white - noise);                                       // one pole, about 900 Hz
            s[i] = knock + 0.9 * noise * StrictMath.exp(-t / 0.012);
        }
        return finish(s, 0.48);
    }

    /** Samples as a 16-bit mono PCM WAV file at RATE: the RIFF header, then the samples little-endian. */
    public static byte[] wav(double[] s) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(44 + 2 * s.length);
        int data = 2 * s.length;
        ascii(out, "RIFF");
        le32(out, 36 + data);
        ascii(out, "WAVE");
        ascii(out, "fmt ");
        le32(out, 16);          // the format chunk's size
        le16(out, 1);           // PCM
        le16(out, 1);           // mono
        le32(out, RATE);
        le32(out, RATE * 2);    // bytes a second
        le16(out, 2);           // bytes a sample
        le16(out, 16);          // bits a sample
        ascii(out, "data");
        le32(out, data);
        for (double v : s) {
            long q = StrictMath.round(StrictMath.max(-1, StrictMath.min(1, v)) * 32_767);
            le16(out, (int) q);
        }
        return out.toByteArray();
    }

    private static void ascii(ByteArrayOutputStream out, String s) {
        for (char c : s.toCharArray()) out.write(c);
    }

    private static void le16(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
    }

    private static void le32(ByteArrayOutputStream out, int v) {
        le16(out, v & 0xFFFF);
        le16(out, (v >>> 16) & 0xFFFF);
    }
}
