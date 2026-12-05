package ham.citybuildersim;

import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Scratch comparison only. Old DebtManager and original fixture are compiled verbatim. */
public final class CompareOldFloor {
    // These are the unchanged current fixture's stock parameters, absent in the original fixture.
    static final double LABOUR_RESPONSE = .05, LABOUR_RETURN = 1.0 / 24;
    static boolean bits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }
    static int sign(double x, double band) { return x > band ? 1 : x < -band ? -1 : 0; }
    static String direction(double x) { return x > 0 ? "learn-up" : x < 0 ? "learn-down" : "hold"; }

    /** Consult the actual stable current manager in a separate classloader, never shim the old one. */
    static final class CurrentGate implements AutoCloseable {
        final URLClassLoader loader;
        final Object manager;
        final Method read, evidence;
        final double labourBand, priceBand;
        CurrentGate(String classpath) throws Exception {
            String[] entries = classpath.split(";");
            URL[] urls = new URL[entries.length];
            for (int i = 0; i < urls.length; i++) urls[i] = Path.of(entries[i]).toUri().toURL();
            loader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader());
            Class<?> type = Class.forName("ham.citybuildersim.DebtManager", true, loader);
            manager = type.getConstructor().newInstance();
            type.getMethod("setInflationTarget", double.class).invoke(manager, NeutralRateCheck.TARGET);
            read = type.getMethod("readLabour", double.class);
            evidence = type.getMethod("neutralEvidence", double.class, double.class);
            labourBand = type.getField("LABOUR_GAP_BAND").getDouble(null);
            priceBand = type.getField("NEUTRAL_INFLATION_BAND").getDouble(null);
        }
        void read(double u) throws Exception { read.invoke(manager, u); }
        boolean permits(double miss, double year) throws Exception { return (Boolean)evidence.invoke(manager, miss, year); }
        public void close() throws Exception { loader.close(); }
    }

    static void trace(Path output, String name, boolean stock, boolean holdForbidden,
                      NeutralRateCheck.Bank bank, String stableClasspath) throws Exception {
        // A compiled reference exists only for the original no-labour fixture with this old manager.
        NeutralRateCheck.Run ref = stock ? null : NeutralRateCheck.economy(bank,
                NeutralRateCheck.TRUE_REAL, NeutralRateCheck.FALLEN_REAL, NeutralRateCheck.FALL_AT, NeutralRateCheck.FALL_MONTHS);
        DebtManager dm = new DebtManager();
        dm.setInflationTarget(NeutralRateCheck.TARGET);
        dm.setPolicyRate(DebtManager.NEUTRAL_RATE);
        dm.setAutopilot(true);
        double core = NeutralRateCheck.TARGET, u = NeutralRateCheck.NATURAL;
        int floor = 0, stops = 0, lastStop = -1, firstStop = -1, firstFloor = -1;
        int mismatches = 0, moves = 0, forbiddenMoves = 0, held = 0, relaxMoves = 0;
        double coreTail = 0, estimateTail = 0;
        try (CurrentGate current = new CurrentGate(stableClasspath);
             PrintWriter out = new PrintWriter(Files.newBufferedWriter(output.resolve(name + ".csv")))) {
            out.println("run,bank,month,true_real,labour_reading,old_trend,new_trend,labour_gap,labour_sign,old_labour_material_sign,current_labour_material_sign,annual_inflation,core,annual_miss,annual_sign,annual_material_sign,answered_miss,old_gate_verdict,current_gate_evidence,current_gate_verdict,raw_rule,raw_rule_stop,raw_rule_floor,dial_before,shadow_before,shadow_after,dial,estimate_before,revised_candidate,estimate_after_rule,estimate_after,actual_verdict,forbidden_move,held_forbidden,counterfactual_floor_override,real_gap,next_core,next_unemployment,reference_core,reference_dial,reference_estimate,reference_stop,fixture_bits_match");
            for (int m = 0; m < NeutralRateCheck.MONTHS; m++) {
                double oldTrend = dm.getUnemploymentTrend();
                if (stock) { dm.readLabour(u); current.read(u); }
                double trend = dm.getUnemploymentTrend(), gap = dm.getLabourGap();
                double before = dm.getNeutralEstimate(), raw = dm.ruleRate(core);
                boolean stop = !(raw > DebtManager.MIN_POLICY_RATE && raw < DebtManager.MAX_POLICY_RATE);
                double miss = DebtManager.answeredMiss(core, NeutralRateCheck.TARGET, NeutralRateCheck.STANDARD);
                boolean oldContra = DebtManager.labourContradicts(miss, gap);
                String oldGate = oldContra ? "relax-prior" : direction(miss);
                boolean allowed = current.permits(miss, core);
                String currentGate = allowed ? direction(miss) : "hold";
                double candidate = dm.revisedNeutral(core), dialBefore = dm.getPolicyRate(), shadowBefore = dm.getRuleShadow();
                double dial = dm.ruleMonth(core, 0), afterRule = dm.getNeutralEstimate();
                boolean override = stop && bank == NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR;
                if (override) dm.setNeutralEstimate(before + DebtManager.NEUTRAL_LEARNING * miss);
                boolean forbidden = !bits(dm.getNeutralEstimate(), before) && !allowed;
                boolean heldThis = holdForbidden && forbidden;
                if (heldThis) { dm.setNeutralEstimate(before); held++; }
                double after = dm.getNeutralEstimate();
                if (forbidden) forbiddenMoves++;
                if (!bits(after, before)) { moves++; if (oldContra) relaxMoves++; }
                String verdict = !bits(after, before) ? (oldContra && !override ? "relax-prior" : direction(after - before))
                        : heldThis ? "diagnostic-hold-forbidden" : stop ? "hold-at-stop" : "hold-zero-or-bound";
                if (stop) { stops++; lastStop = m; if (firstStop < 0) firstStop = m; }
                if (dial <= DebtManager.MIN_POLICY_RATE) { floor++; if (firstFloor < 0) firstFloor = m; }
                if (m >= NeutralRateCheck.MONTHS - NeutralRateCheck.TAIL) { coreTail += core; estimateTail += after; }
                double real = m >= NeutralRateCheck.FALL_AT && m < NeutralRateCheck.FALL_AT + NeutralRateCheck.FALL_MONTHS
                        ? NeutralRateCheck.FALLEN_REAL : NeutralRateCheck.TRUE_REAL;
                double realGap = real - (dial - core);
                double nextCore = core + NeutralRateCheck.KAPPA * realGap;
                double nextU = stock ? Math.max(0, Math.min(1, u - LABOUR_RESPONSE * realGap + LABOUR_RETURN * (NeutralRateCheck.NATURAL - u))) : Double.NaN;
                boolean match = ref == null || (bits(core, ref.core[m]) && bits(dial, ref.dial[m]) && bits(after, ref.estimate[m]) && stop == ref.atStop[m]);
                if (!match) mismatches++;
                Object[] row = {name, bank, m, real, stock ? u : Double.NaN, oldTrend, trend, gap,
                        sign(gap, 0), sign(gap, DebtManager.LABOUR_GAP_BAND), sign(gap, current.labourBand),
                        core, core, core - NeutralRateCheck.TARGET, sign(core - NeutralRateCheck.TARGET, 0), sign(core - NeutralRateCheck.TARGET, current.priceBand),
                        miss, oldGate, allowed, currentGate, raw, stop, raw <= DebtManager.MIN_POLICY_RATE,
                        dialBefore, shadowBefore, dm.getRuleShadow(), dial, before, candidate, afterRule, after,
                        verdict, forbidden, heldThis, override, realGap, nextCore, nextU,
                        ref == null ? "" : ref.core[m], ref == null ? "" : ref.dial[m], ref == null ? "" : ref.estimate[m],
                        ref == null ? "" : ref.atStop[m], ref == null ? "no-compatible-compiled-fixture" : match};
                for (int i = 0; i < row.length; i++) { if (i > 0) out.print(','); out.print(row[i]); }
                out.println();
                core = nextCore;
                if (stock) u = nextU;
            }
        }
        System.out.printf(Locale.ROOT,
                "%s reference=%s mismatches=%d floor=%d stops=%d firstStop=%d firstFloor=%d lastStop=%d moves=%d forbiddenMoves=%d held=%d relaxMoves=%d tail_core=%.17g tail_estimate=%.17g final_core=%.17g final_estimate=%.17g%n",
                name, ref == null ? "none" : "compiled-original", mismatches, floor, stops, firstStop, firstFloor, lastStop,
                moves, forbiddenMoves, held, relaxMoves, coreTail / NeutralRateCheck.TAIL, estimateTail / NeutralRateCheck.TAIL,
                core, dm.getNeutralEstimate());
        if (ref != null && (mismatches != 0 || floor != ref.floorMonths
                || !bits(coreTail / NeutralRateCheck.TAIL, ref.tailMean(ref.core))
                || !bits(estimateTail / NeutralRateCheck.TAIL, ref.tailMean(ref.estimate)))) throw new IllegalStateException("Original fixture mismatch");
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        String stable = Files.readString(Path.of(args[1])).trim();
        System.out.println("Old model=" + DebtManager.class.getProtectionDomain().getCodeSource().getLocation()
                + " original fixture=" + NeutralRateCheck.class.getProtectionDomain().getCodeSource().getLocation());
        trace(output, "ORIGINAL_OLD_OWN", false, false, NeutralRateCheck.Bank.OWN, stable);
        trace(output, "ORIGINAL_OLD_LEARNS_AT_THE_FLOOR", false, false, NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR, stable);
        trace(output, "COMMON_OLD_OWN", true, false, NeutralRateCheck.Bank.OWN, stable);
        // The sole added diagnostic intervention: HOLD only old estimate moves the actual current gate forbids.
        trace(output, "DIAGNOSTIC_COMMON_OLD_HOLD_CURRENT_FORBIDDEN", true, true, NeutralRateCheck.Bank.OWN, stable);
    }
}
