package ham.citybuildersim;

import ham.citybuildersim.ui.SchoolingProbe;
import java.util.Arrays;
import java.util.List;

/**
 * Compares After school's actual qualification steps (Services > Education, UX20; they were Policy > Wages' bars) with the pure model (WG3/WS2).
 * WHY. Course costs may invert a ladder; a screen must preserve the figures,
 * the sign, the common scale, the no-posts state and the model's verdicts.
 */
public class SchoolingPageCheck {
    public static void main(String[] args) {
        int fails = 0;
        System.out.println("--- After school's qualification steps read the model, including inversions and no posts ---");
        LabourMarket market = SchoolingLadderCheck.wages();
        Education ed = new Education();
        TaxPolicy tax = new TaxPolicy();
        long[] posts = new long[JobType.values().length];
        Arrays.fill(posts, 10);
        double[] heads = new double[WageBand.values().length];
        Arrays.fill(heads, 100);
        // Four holders of every licence: a licensed job's posts are staffable only up to its holders (People > Work's open posts), which a ladder step's standing posts leave out.
        double[] licensed = new double[JobType.values().length];
        Arrays.fill(licensed, 4);
        PopulationManager people = LabourCheck.handFed(1_000, heads, posts, licensed);
        boolean differ = false;
        for (SchoolingLadder.Row row : SchoolingLadder.of(market, ed, tax, .06, AdultStage.YOUNG).rows()) {
            if (!row.qualification().isProfessional() && Math.round(people.staffablePostsByBand()[WageBand.of(row.job()).ordinal()]) != SchoolingLadder.posts(row, people)) differ = true;
        }
        System.out.println("fixture: a band's open posts (staffablePostsByBand) are not the ladder's standing posts" + (differ ? " OK" : " FAIL"));
        if (!differ) fails++;
        for (AdultStage stage : AdultStage.values()) {
            for (int scenario = 0; scenario < 4; scenario++) {
                if (scenario == 1) {
                    // A gross premium too small to cover time out of work, and one outright negative level.
                    Arrays.fill(market.getWages(), 2);
                    market.getWages()[JobType.UNIV_DOCTOR.ordinal()] = .01;
                    ed.setTuitionSubsidy(0);
                }
                if (scenario == 2) people.updateJobs(new long[JobType.values().length]);
                // Only licensed jobs have posts: a licensed job is no prospect of a degree, so a ladder step says no posts where People > Work still counts them open.
                if (scenario == 3) {
                    long[] licensedOnly = new long[JobType.values().length];
                    for (JobType job : JobType.values()) licensedOnly[job.ordinal()] = PopulationManager.isGated(job) ? 10 : 0;
                    people.updateJobs(licensedOnly);
                }
                SchoolingLadder.View view = SchoolingLadder.of(market, ed, tax, .06, stage);
                boolean premise = scenario != 1 || view.row(EducationType.MEDICAL).afterCost() < 0
                        && view.row(EducationType.COLLEGE).afterCost() < view.row(EducationType.HIGH).afterCost();
                if (scenario == 3) {
                    SchoolingLadder.Row univ = view.row(EducationType.UNIVERSITY);
                    premise = SchoolingLadder.posts(univ, people) == 0 && people.staffablePostsByBand()[WageBand.of(univ.job()).ordinal()] > 0
                            && view.verdict(EducationType.UNIVERSITY, 0) == SchoolingLadder.Verdict.NO_POSTS;
                }
                System.out.println("fixture: " + stage + " scenario " + scenario + (premise ? " OK" : " FAIL"));
                if (!premise) fails++;
                List<String> differences = SchoolingProbe.differences(view, people);
                System.out.println(stage + " scenario " + scenario + " steps, details and verdicts" + (differences.isEmpty() ? " OK" : " FAIL " + differences));
                if (!differences.isEmpty()) fails++;
                market = SchoolingLadderCheck.wages();
                people.updateJobs(posts);
            }
        }
        System.out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
