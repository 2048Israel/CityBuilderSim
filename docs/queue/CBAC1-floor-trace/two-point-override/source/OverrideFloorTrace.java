package ham.citybuildersim;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Scratch-only observation of the compiled fixture; never starts a Game or save. */
public final class OverrideFloorTrace {
    private static boolean bits(double a, double b) {
        return Double.doubleToLongBits(a) == Double.doubleToLongBits(b);
    }

    private static int sign(double value, double band) {
        return value > band ? 1 : value < -band ? -1 : 0;
    }

    private static String direction(double miss) {
        return miss > 0 ? "learn-up" : miss < 0 ? "learn-down" : "hold";
    }

    private static void trace(Path folder, NeutralRateCheck.Bank bank) throws Exception {
        // The actual compiled fixture is the reference. Only its bare economy method is called.
        NeutralRateCheck.Run reference = NeutralRateCheck.economy(bank,
                NeutralRateCheck.TRUE_REAL, NeutralRateCheck.FALLEN_REAL,
                NeutralRateCheck.FALL_AT, NeutralRateCheck.FALL_MONTHS);
        DebtManager dm = new DebtManager();
        dm.setInflationTarget(NeutralRateCheck.TARGET);
        dm.setPolicyRate(DebtManager.NEUTRAL_RATE);
        dm.setAutopilot(true);
        double core = NeutralRateCheck.TARGET, unemployment = NeutralRateCheck.NATURAL;
        int mismatches = 0, floorMonths = 0, stops = 0, lastStop = -1;
        int learning = 0, corroborating = 0, contradicting = 0, unconfirmed = 0;
        int firstFloor = -1, firstStop = -1, lastMove = -1;
        double coreTail = 0, estimateTail = 0;
        int runMismatches = 0, overrideMonths = 0, overrideMoves = 0;
        java.lang.reflect.Method nextRun = DebtManager.class.getDeclaredMethod("nextNeutralInflationRun", double.class);
        nextRun.setAccessible(true); // Observe the actual pure projection; no substituted counter formula.
        Path csv = folder.resolve(bank + ".csv");
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(csv))) {
            out.println("bank,month,true_real,labour_reading,old_trend,new_trend,labour_gap,labour_gap_sign,labour_material_sign,annual_inflation,core,annual_miss,annual_sign,annual_material_sign,answered_miss,answered_sign,counter_before,next_projected_run,counter_after,large_annual,override_margin,opposing_labour,override_used,counter_transition,gate_evidence,raw_gate_verdict,raw_rule,raw_rule_stop,raw_rule_floor,dial_floor,dial_before,shadow_before,shadow_after,dial,estimate_before,revised_candidate,estimate_after_rule,estimate_after,actual_verdict,counterfactual_override,real_gap,next_core,next_unemployment,reference_core,reference_dial,reference_estimate,reference_stop,fixture_bits_match");
            for (int m = 0; m < NeutralRateCheck.MONTHS; m++) {
                if (bank == NeutralRateCheck.Bank.FIXED) dm.setNeutralEstimate(DebtManager.NEUTRAL_RATE);
                double oldTrend = dm.getUnemploymentTrend();
                dm.readLabour(unemployment);
                double newTrend = dm.getUnemploymentTrend(), gap = dm.getLabourGap();
                double before = dm.getNeutralEstimate(), rule = dm.ruleRate(core);
                boolean stop = !(rule > DebtManager.MIN_POLICY_RATE && rule < DebtManager.MAX_POLICY_RATE);
                double miss = DebtManager.answeredMiss(core, NeutralRateCheck.TARGET, NeutralRateCheck.STANDARD);
                int counterBefore = dm.getNeutralInflationRun();
                int projectedRun = (Integer)nextRun.invoke(dm, core);
                boolean opposing = DebtManager.labourContradicts(miss, gap);
                double margin = Math.abs(core - NeutralRateCheck.TARGET) - DebtManager.NEUTRAL_OVERRIDE_GAP;
                boolean large = margin > 0;
                boolean evidence = dm.neutralEvidence(miss, core);
                boolean overrideUsed = opposing && evidence;
                if (overrideUsed) overrideMonths++;
                if (evidence) corroborating++;
                else if (DebtManager.labourContradicts(miss, gap)) contradicting++;
                else unconfirmed++;
                String gate = evidence ? direction(miss) : "hold";
                double dialBefore = dm.getPolicyRate(), shadowBefore = dm.getRuleShadow();
                double candidate = dm.revisedNeutral(core);
                double dial = dm.ruleMonth(core, 0);
                int counterAfter = dm.getNeutralInflationRun();
                if (counterAfter != projectedRun) runMismatches++;
                double afterRule = dm.getNeutralEstimate();
                if (bank == NeutralRateCheck.Bank.FIXED) dm.setNeutralEstimate(DebtManager.NEUTRAL_RATE);
                boolean override = stop && evidence && bank == NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR;
                if (override) dm.setNeutralEstimate(before + DebtManager.NEUTRAL_LEARNING * miss);
                double after = dm.getNeutralEstimate();
                boolean moved = !bits(before, after);
                if (moved) { learning++; lastMove = m; }
                if (overrideUsed && moved) overrideMoves++;
                String verdict = moved ? (after > before ? "learn-up" : "learn-down")
                        : stop ? "hold-at-stop" : !Double.isFinite(miss) ? "hold-nonfinite"
                        : !evidence ? "hold-evidence" : "hold-at-bound-or-zero";
                if (stop) {
                    if (firstStop < 0) firstStop = m;
                    if (m > 0) { stops++; lastStop = m; }
                }
                boolean floor = dial <= DebtManager.MIN_POLICY_RATE;
                if (floor) { floorMonths++; if (firstFloor < 0) firstFloor = m; }
                if (m >= NeutralRateCheck.MONTHS - NeutralRateCheck.TAIL) {
                    coreTail += core;
                    estimateTail += after;
                }
                double real = m >= NeutralRateCheck.FALL_AT && m < NeutralRateCheck.FALL_AT + NeutralRateCheck.FALL_MONTHS
                        ? NeutralRateCheck.FALLEN_REAL : NeutralRateCheck.TRUE_REAL;
                double realGap = real - (dial - core);
                double nextCore = core + NeutralRateCheck.KAPPA * realGap;
                double nextU = Math.max(0, Math.min(1, unemployment - NeutralRateCheck.LABOUR_RESPONSE * realGap
                        + NeutralRateCheck.LABOUR_RETURN * (NeutralRateCheck.NATURAL - unemployment)));
                boolean match = bits(core, reference.core[m]) && bits(dial, reference.dial[m])
                        && bits(after, reference.estimate[m]) && stop == reference.atStop[m];
                if (!match) mismatches++;
                Object[] row = {bank, m, real, unemployment, oldTrend, newTrend, gap,
                        sign(gap, 0), sign(gap, DebtManager.LABOUR_GAP_BAND), core, core,
                        core - NeutralRateCheck.TARGET, sign(core - NeutralRateCheck.TARGET, 0),
                        sign(core - NeutralRateCheck.TARGET, DebtManager.NEUTRAL_INFLATION_BAND),
                        miss, sign(miss, 0), counterBefore, projectedRun, counterAfter, large, margin, opposing,
                        overrideUsed, projectedRun == 0 && counterBefore != 0 ? "weak-reset"
                                : projectedRun * counterBefore < 0 ? "reversal" : projectedRun == counterBefore ? "held-or-capped" : "advance",
                        evidence, gate, rule, stop, rule <= DebtManager.MIN_POLICY_RATE,
                        floor, dialBefore, shadowBefore, dm.getRuleShadow(), dial, before, candidate,
                        afterRule, after, verdict, override, realGap, nextCore, nextU,
                        reference.core[m], reference.dial[m], reference.estimate[m], reference.atStop[m], match};
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) out.print(',');
                    out.print(row[i]);
                }
                out.println();
                core = nextCore;
                unemployment = nextU;
            }
        }
        System.out.printf(Locale.ROOT,
                "%s bits_mismatches=%d floor=%d reference_floor=%d stops=%d firstStop=%d firstFloor=%d lastStop=%d lastMove=%d learning=%d evidence=%d contradictions=%d unconfirmed=%d%n",
                bank, mismatches, floorMonths, reference.floorMonths, stops, firstStop, firstFloor, lastStop,
                lastMove, learning, corroborating, contradicting, unconfirmed);
        System.out.printf(Locale.ROOT,
                "%s core_tail=%.17g reference_core_tail=%.17g estimate_tail=%.17g reference_estimate_tail=%.17g final_estimate=%.17g final_core=%.17g csv=%s%n",
                bank, coreTail / NeutralRateCheck.TAIL, reference.tailMean(reference.core),
                estimateTail / NeutralRateCheck.TAIL, reference.tailMean(reference.estimate),
                dm.getNeutralEstimate(), reference.core[NeutralRateCheck.MONTHS - 1], csv);
        System.out.printf(Locale.ROOT, "%s counter_projection_mismatches=%d opposing_labour_overridden_months=%d override_estimate_moves=%d%n",
                bank, runMismatches, overrideMonths, overrideMoves);
        if (mismatches != 0 || floorMonths != reference.floorMonths
                || runMismatches != 0
                || !bits(coreTail / NeutralRateCheck.TAIL, reference.tailMean(reference.core))
                || !bits(estimateTail / NeutralRateCheck.TAIL, reference.tailMean(reference.estimate))) {
            throw new IllegalStateException("Trace differs from the actual compiled fixture: " + bank);
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args[0]);
        Files.createDirectories(folder);
        System.out.println("Fixture constants: KAPPA=" + NeutralRateCheck.KAPPA
                + " LABOUR_RESPONSE=" + NeutralRateCheck.LABOUR_RESPONSE
                + " LABOUR_RETURN=" + NeutralRateCheck.LABOUR_RETURN
                + " labourBand=" + DebtManager.LABOUR_GAP_BAND
                + " priceBand=" + DebtManager.NEUTRAL_INFLATION_BAND
                + " overrideGap=" + DebtManager.NEUTRAL_OVERRIDE_GAP
                + " overrideMonths=" + DebtManager.NEUTRAL_OVERRIDE_MONTHS
                + " learning=" + DebtManager.NEUTRAL_LEARNING);
        trace(folder, NeutralRateCheck.Bank.OWN);
        trace(folder, NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR);
    }
}
