package ham.citybuildersim;

import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Labelled diagnostics on the verbatim original fixture's no-labour inputs. No model/source shim. */
public final class IsolateOriginalFloor {
    static boolean bits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }
    static int sign(double x, double band) { return x > band ? 1 : x < -band ? -1 : 0; }
    static String direction(double x) { return x > 0 ? "learn-up" : x < 0 ? "learn-down" : "hold"; }

    static final class ActualManager {
        final Object manager;
        final Method estimate, setEstimate, trend, gap, rate, dial, shadow, revised, ruleMonth;
        ActualManager(Object actual) throws Exception {
            manager = actual;
            Class<?> type = actual.getClass();
            type.getMethod("setInflationTarget", double.class).invoke(actual, NeutralRateCheck.TARGET);
            type.getMethod("setPolicyRate", double.class).invoke(actual, DebtManager.NEUTRAL_RATE);
            type.getMethod("setAutopilot", boolean.class).invoke(actual, true);
            estimate = type.getMethod("getNeutralEstimate");
            setEstimate = type.getMethod("setNeutralEstimate", double.class);
            trend = type.getMethod("getUnemploymentTrend");
            gap = type.getMethod("getLabourGap");
            rate = type.getMethod("ruleRate", double.class);
            dial = type.getMethod("getPolicyRate");
            shadow = type.getMethod("getRuleShadow");
            revised = type.getMethod("revisedNeutral", double.class);
            ruleMonth = type.getMethod("ruleMonth", double.class, double.class);
        }
        double value(Method method, Object... args) throws Exception { return (Double)method.invoke(manager, args); }
        void set(double value) throws Exception { setEstimate.invoke(manager, value); }
    }

    static void trace(Path folder, String name, boolean useCurrentManager, boolean holdForbidden,
                      NeutralRateCheck.Bank bank, String stableClasspath) throws Exception {
        NeutralRateCheck.Run reference = NeutralRateCheck.economy(bank,
                NeutralRateCheck.TRUE_REAL, NeutralRateCheck.FALLEN_REAL,
                NeutralRateCheck.FALL_AT, NeutralRateCheck.FALL_MONTHS);
        // Actual current manager is loaded in its own classloader; its actual neutralEvidence is also the veto oracle.
        try (CompareOldFloor.CurrentGate oracle = new CompareOldFloor.CurrentGate(stableClasspath);
             PrintWriter out = new PrintWriter(Files.newBufferedWriter(folder.resolve(name + ".csv")))) {
            ActualManager dm = new ActualManager(useCurrentManager ? oracle.manager : new DebtManager());
            System.out.println(name + " manager=" + dm.manager.getClass().getProtectionDomain().getCodeSource().getLocation()
                    + " NO readLabour calls, NO unemployment stock");
            out.println("run,bank,month,true_real,labour_reading,old_trend,new_trend,labour_gap,labour_sign,annual_inflation,core,annual_miss,annual_sign,annual_material_sign,answered_miss,old_gate_verdict,current_gate_evidence,current_gate_verdict,raw_rule,raw_rule_stop,raw_rule_floor,dial_before,shadow_before,shadow_after,dial,estimate_before,revised_candidate,estimate_after_rule,estimate_after,actual_verdict,forbidden_move,held_forbidden,counterfactual_floor_override,real_gap,next_core,original_core,original_dial,original_estimate,original_stop,original_bits_match");
            double core = NeutralRateCheck.TARGET, coreTail = 0, estimateTail = 0, minCore = Double.POSITIVE_INFINITY;
            double firstZeroCore = Double.NaN, lastCore = Double.NaN;
            int floor = 0, stops = 0, firstStop = -1, lastStop = -1, firstZero = -1, minMonth = -1;
            int held = 0, forbiddenMoves = 0, mismatches = 0;
            int firstEstimateDiff = -1, firstDialDiff = -1, firstCoreDiff = -1, firstGateDiff = -1;
            for (int m = 0; m < NeutralRateCheck.MONTHS; m++) {
                double oldTrend = dm.value(dm.trend), gap = dm.value(dm.gap);
                double before = dm.value(dm.estimate), raw = dm.value(dm.rate, core);
                boolean stop = !(raw > DebtManager.MIN_POLICY_RATE && raw < DebtManager.MAX_POLICY_RATE);
                double miss = DebtManager.answeredMiss(core, NeutralRateCheck.TARGET, NeutralRateCheck.STANDARD);
                boolean allowed = oracle.permits(miss, core);
                String oldGate = direction(miss), currentGate = allowed ? direction(miss) : "hold";
                double candidate = dm.value(dm.revised, core), dialBefore = dm.value(dm.dial), shadowBefore = dm.value(dm.shadow);
                double dial = dm.value(dm.ruleMonth, core, 0.0), afterRule = dm.value(dm.estimate);
                boolean override = stop && bank == NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR;
                // The original fixture's duration counterfactual adds its ordinary miss update at a raw stop.
                if (override) dm.set(before + DebtManager.NEUTRAL_LEARNING * miss);
                boolean forbidden = !bits(before, dm.value(dm.estimate)) && !allowed;
                boolean heldThis = holdForbidden && forbidden;
                if (heldThis) { dm.set(before); held++; }
                if (forbidden) forbiddenMoves++;
                double after = dm.value(dm.estimate);
                String verdict = !bits(before, after) ? direction(after - before)
                        : heldThis ? "diagnostic-hold-current-forbidden" : stop ? "hold-at-stop"
                        : useCurrentManager && !allowed ? "hold-evidence" : "hold-zero-or-bound";
                boolean match = bits(core, reference.core[m]) && bits(dial, reference.dial[m])
                        && bits(after, reference.estimate[m]) && stop == reference.atStop[m];
                if (!match) mismatches++;
                if (firstEstimateDiff < 0 && !bits(after, reference.estimate[m])) firstEstimateDiff = m;
                if (firstDialDiff < 0 && !bits(dial, reference.dial[m])) firstDialDiff = m;
                if (firstCoreDiff < 0 && !bits(core, reference.core[m])) firstCoreDiff = m;
                if (firstGateDiff < 0 && !oldGate.equals(currentGate)) firstGateDiff = m;
                if (stop) { stops++; lastStop = m; if (firstStop < 0) firstStop = m; }
                if (dial <= DebtManager.MIN_POLICY_RATE) { floor++; if (firstZero < 0) { firstZero = m; firstZeroCore = core; } }
                if (core < minCore) { minCore = core; minMonth = m; }
                if (m >= NeutralRateCheck.MONTHS - NeutralRateCheck.TAIL) { coreTail += core; estimateTail += after; }
                double real = m >= NeutralRateCheck.FALL_AT && m < NeutralRateCheck.FALL_AT + NeutralRateCheck.FALL_MONTHS
                        ? NeutralRateCheck.FALLEN_REAL : NeutralRateCheck.TRUE_REAL;
                double realGap = real - (dial - core);
                double nextCore = core + NeutralRateCheck.KAPPA * realGap;
                Object[] row = {name, bank, m, real, Double.NaN, oldTrend, dm.value(dm.trend), gap, sign(gap, 0),
                        core, core, core - NeutralRateCheck.TARGET, sign(core - NeutralRateCheck.TARGET, 0),
                        sign(core - NeutralRateCheck.TARGET, oracle.priceBand), miss, oldGate, allowed, currentGate,
                        raw, stop, raw <= DebtManager.MIN_POLICY_RATE, dialBefore, shadowBefore, dm.value(dm.shadow), dial,
                        before, candidate, afterRule, after, verdict, forbidden, heldThis, override, realGap, nextCore,
                        reference.core[m], reference.dial[m], reference.estimate[m], reference.atStop[m], match};
                for (int i = 0; i < row.length; i++) { if (i > 0) out.print(','); out.print(row[i]); }
                out.println();
                lastCore = core;
                core = nextCore;
            }
            System.out.printf(Locale.ROOT,
                    "%s floor=%d stops=%d firstStop=%d lastStop=%d firstZero=%d firstZeroCore=%.17g minMonth=%d minCore=%.17g tailCore=%.17g tailEstimate=%.17g coreAt1199=%.17g estimateAt1199=%.17g held=%d forbiddenMoves=%d originalRowMismatches=%d firstEstimateDiff=%d firstDialDiff=%d firstCoreDiff=%d firstGateDiff=%d%n",
                    name, floor, stops, firstStop, lastStop, firstZero, firstZeroCore, minMonth, minCore,
                    coreTail / NeutralRateCheck.TAIL, estimateTail / NeutralRateCheck.TAIL, lastCore, dm.value(dm.estimate),
                    held, forbiddenMoves, mismatches, firstEstimateDiff, firstDialDiff, firstCoreDiff, firstGateDiff);
            if (!useCurrentManager && !holdForbidden && (mismatches != 0 || floor != reference.floorMonths
                    || !bits(coreTail / NeutralRateCheck.TAIL, reference.tailMean(reference.core))
                    || !bits(estimateTail / NeutralRateCheck.TAIL, reference.tailMean(reference.estimate))))
                throw new IllegalStateException("Original fixture reproduction differs");
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args[0]);
        Files.createDirectories(folder);
        String stable = Files.readString(Path.of(args[1])).trim();
        // The untreated original control and its duration counterfactual retain bit validation.
        for (NeutralRateCheck.Bank bank : new NeutralRateCheck.Bank[] {NeutralRateCheck.Bank.OWN, NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR}) {
            trace(folder, "CONTROL_ORIGINAL_OLD_" + bank, false, false, bank, stable);
            trace(folder, "DIAGNOSTIC_ORIGINAL_CURRENT_" + bank, true, false, bank, stable);
            trace(folder, "DIAGNOSTIC_ORIGINAL_OLD_HOLD_CURRENT_FORBIDDEN_" + bank, false, true, bank, stable);
        }
    }
}
