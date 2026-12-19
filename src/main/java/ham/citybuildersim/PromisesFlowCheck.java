package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The six promises' money as a flow (UX23, docs/queue/UX23.md 5, 15 and The guard): PromisesFlow's bands held to the
 * getters the Promises pages print, on the playtest's young town month by month and on its city of millions, with the
 * premiums and the subsidies caused rather than left to chance.
 *
 * WHY (UX23, 2026-12-04). The Promises page gets a second view, its money as one flow from where it comes from (the treasury,
 * care's fees, tuition, the premiums) to whom it reaches (seniors, the out of work, the hungry, the sick, the students, the
 * sectors), and no page has ever added the six together. A flow whose bands were worked out in the screen is a flow nobody
 * holds to the books (the river's bands were floored and summed by nobody, UX24), so PromisesFlow is pure and reads the
 * getters, and this holds it to them.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. EVERY BAND IS THE GETTER IT READS, called here and not copied from the flow: the pension from getContributions() and
 *      getPensionShortfall(), EI from getEiPremiums() and PolicyPreview.promises(), the vouchers getFoodAssistance(), care from
 *      getHealthPremiums(), getTreatmentFees(), getFuneralFees() and PolicyPreview.careTreasuryShare(), the schools from
 *      Education.getFees(), getNetCost() and getStudentGrants(), the subsidies getTotalSubsidyPaid(); a source that raised more
 *      than its promise cost pays the cost, and pastCost() is the rest; each promise is the getter its page prints.
 *
 *   2. THE FLOW FOOTS, within a cent: each promise is the sum of its bands, each source the sum of its bands, the Sankey's ins
 *      and outs are the same, and foot() and refused() are empty, laid out at the panel's size.
 *
 *   3. THE HEAD IS THE SUM: total() is the six together, treasuryShare() and raised() make it, and the Sankey's bands make it.
 *
 *   4. A ZERO IS NAMED, NOT DRAWN: a source or promise at $0 is in zeros() and has no node in the Sankey, and one above $0 has a
 *      node and is not in zeros(); caused, the premiums at 0.00% (the default) and set above 0 (below the costs, and at their
 *      maximum, past them), the subsidies with none protected and with a sector paid.
 *
 *   5. HOW OFTEN each band was above $0, printed for each city: a band no month ever drew is a band this proved nothing on.
 *
 * Run beside SankeyCheck, which holds the drawer: this holds the figures it is handed.
 */
public class PromisesFlowCheck {

    static int fails = 0;
    static PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** Money is in thousands, so this is a cent. */
    static final double CENT = Sankey.Unit.MONEY.tolerance;

    /** The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months on the dials it came with, half of them with a sector protected. */
    static final int MONTHS = 24;

    /** ...then the promises are set (promisesOn) and the town is played this many months more, with no premium. */
    static final int ON_MONTHS = 6;

    /** The pension's share of the wage, the share of the wage lost that EI replaces, the share of a basket the vouchers pay and the grant's share of the unskilled wage, as a player might set them. */
    static final double REPLACEMENT = SocialSecurity.DEFAULT_PENSION_REPLACEMENT, BENEFIT = .5, FOOD = .5, GRANT = .15;

    /** The elementary schools put on the map when the promises are set. */
    static final int SCHOOLS = 3;

    /** The town is then played this many months with every premium at half a percent and a sector protected, and this many with every premium at its maximum. */
    static final int PREMIUM_MONTHS = 6, MAX_MONTHS = 3;

    /** The city of millions (MoneyPagesCheck's) is played this many months on the promises set and no premium, and this many with the premiums and a subsidy on. */
    static final int BIG_MONTHS = 3, BIG_PREMIUM_MONTHS = 3;

    /** The loss a protected sector is stated to have made in a fixture month, in thousands: the subsidy it is paid. */
    static final double LOSS = 5;

    /** Every door a line under the flow may open: the six Promises pages and the Finances screen. */
    static final List<String> DOORS = List.of(PromisesFlow.PENSIONS_DOOR, PromisesFlow.OUT_OF_WORK_DOOR, PromisesFlow.FOOD_DOOR,
            PromisesFlow.HEALTH_DOOR, PromisesFlow.SCHOOLS_DOOR, PromisesFlow.SUBSIDIES_DOOR, PromisesFlow.TREASURY_DOOR);

    static void check(String label, boolean ok) {
        check(label, ok, "");
    }

    static void check(String label, boolean ok, Object detail) {
        if (!ok) fails++;
        String d = detail == null ? "" : detail.toString();
        out.printf("%-118s %s%s%n", label, ok ? "OK" : "FAIL", ok || d.isEmpty() ? "" : "  (" + (d.length() > 400 ? d.substring(0, 400) + "..." : d) + ")");
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "PromisesFlowCheck: all OK" : "PromisesFlowCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** What the laws found on one run of months, law by law. */
    static final class Tally {
        final String name;
        int months, premiumsZero, premiumsLive, sectorsZero, sectorsLive, sectorsNone, sectorsIdle, sectorsPlayer, pastMonths, expected;
        final Map<String, Integer> active = new LinkedHashMap<>();
        final List<String> bands = new ArrayList<>(), promises = new ArrayList<>(), foot = new ArrayList<>(), head = new ArrayList<>(),
                zeros = new ArrayList<>(), layout = new ArrayList<>();

        Tally(String name) {
            this.name = name;
        }

        void note(List<String> list, String what) {
            if (list.size() < 6) list.add(what);
        }
    }

    static final List<Tally> TALLIES = new ArrayList<>();

    /** What unprotect() took off after the month just played: the playtest's own protection, read by the subsidies' law (WRS1). */
    static List<String> takenOff = List.of();

    /** Takes every standing subsidy off: what a player does on the Subsidies page. */
    static void unprotect(Game g) {
        takenOff = List.copyOf(g.getSubsidisedSectors());
        for (String key : g.getSubsidisedSectors()) g.setAutoSubsidised(key, false);
    }

    static void play(Game g) {
        takenOff = List.of();
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            LongPlaytest.probePlay(g, g.getMonth() + 1);
        } finally {
            System.setOut(real);
        }
    }

    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("promisesflowcheck");
        PrintStream real = System.out;
        System.setOut(QUIET);
        Game g;
        try {
            g = LongPlaytest.probeTodayCity(files, null);
        } finally {
            System.setOut(real);
        }
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        out.println("--- the fixtures: the young town played, the promises set, the premiums and a subsidy caused, then the city of millions ---");
        out.printf("the young town at month %d: pension %.2f%%, EI %.2f%%, health %.2f%%, protected %s%n", g.getMonth(),
                policy.getContributionRate() * 100, policy.getEiPremiumRate() * 100, policy.getHealthPremiumRate() * 100, g.getSubsidisedSectors());

        // The dials as the playtest's town has them: care only is promised, the premiums are 0.00%, and the one protected sector (Construction) needs nothing...
        Tally young = new Tally("the young town on its own dials");
        TALLIES.add(young);
        for (int i = 0; i < MONTHS; i++) {
            play(g);
            // ...and from the half, no sector is protected at all (the playtest protects Construction afresh each pass, so it is taken off after the month, before the books are read).
            if (i >= MONTHS / 2) unprotect(g);
            law(g, young);
        }

        boolean claimants = promisesOn(g);
        out.printf("the promises on: pension %.2f%% of the wage, EI %.0f%%, food %.0f%%, three elementary schools, a layoff that %s%n",
                REPLACEMENT * 100, BENEFIT * 100, FOOD * 100, claimants ? "left claimants" : "left none");
        Tally on = new Tally("the young town with the promises on and no premium");
        TALLIES.add(on);
        for (int i = 0; i < ON_MONTHS; i++) {
            play(g);
            unprotect(g);
            law(g, on);
        }

        Tally mild = new Tally("the young town, every premium at 0.5% and a sector paid");
        TALLIES.add(mild);
        // GDV2: the first layoff's claimants were all hired again before the premiums were set (BR: 934 on EI at m146, none from m158;
        // main's left 0.004 of a benefit in one of the six months): a second layoff, so that EI has claimants while every premium is 0.5%.
        System.setOut(QUIET);
        try {
            layOff(g);
        } finally {
            System.setOut(real);
        }
        withPremiums(g, .005, mild, PREMIUM_MONTHS);

        Tally past = new Tally("the young town, every premium at its maximum");
        TALLIES.add(past);
        withPremiums(g, Double.NaN, past, MAX_MONTHS);

        // The city of millions (MoneyPagesCheck's): every stack MoneyPagesCheck.TIMES as many, and a month.
        System.setOut(QUIET);
        try {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        } finally {
            System.setOut(real);
        }
        Tally big = new Tally("the city of millions with the promises on and no premium");
        TALLIES.add(big);
        for (int i = 0; i < BIG_MONTHS; i++) {
            play(g);
            unprotect(g);
            law(g, big);
        }
        out.printf("the city of millions at month %d: %,d people%n", g.getMonth(), (long) g.getCohorts().total());
        Tally bigPremiums = new Tally("the city of millions, every premium at 0.5% and a sector paid");
        TALLIES.add(bigPremiums);
        withPremiums(g, .005, bigPremiums, BIG_PREMIUM_MONTHS);

        section1();
        section2();
        section3();
        section4();
        section5();
    }

    /**
     * PolicyPreviewCheck.layOff's (FS17): retires half of the largest employer, and of the next largest after it, until the posts retired are more than
     * twice the city's vacancies, and plays a month with probePlay (layOff's own simulateMonths does not run on the playtest's town): the workers laid off
     * then outnumber the vacancies the rest of the city has to hire them into. False when no employer is left to retire.
     */
    static boolean layOff(Game g) {
        PopulationManager pm = g.getPopulationManager();
        BuildingManager bm = g.getBuildingManager();
        long posts = 0;
        for (long j : pm.getJobs()) posts += j;
        long toRetire = 2 * Math.max(0, posts - pm.getJobsFilled()) + 1, retired = 0;
        while (retired < toRetire) {
            BuildingsTemplate closing = PolicyPreviewCheck.largestEmployer(g);
            if (closing == null) break;
            long n = Math.max(1, bm.getQuantity(closing.getId()) / 2);
            bm.retire(closing, n);
            retired += closing.getTotalJobs() * n;
        }
        if (retired > 0) play(g);
        return retired > 0;
    }

    /**
     * The promises the playtest's town leaves off, set the way a player would: the pension at its default share of the wage, EI and the
     * vouchers at half, a grant, three elementary schools on the map, and a layoff (layOff) so that EI has claimants.
     * Returns whether anyone was left on EI.
     */
    static boolean promisesOn(Game g) {
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        policy.setPensionReplacement(REPLACEMENT);
        policy.setEiBenefitRate(BENEFIT);
        policy.setFoodAssistance(FOOD);
        policy.setStudentGrantShare(GRANT);
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            BuildingManager bm = g.getBuildingManager();
            bm.addStack(bm.getTemplateByName("Elementary School"), SCHOOLS, true);
            layOff(g);
        } finally {
            System.setOut(real);
        }
        return g.getUnemployment().onEi() > 0;
    }

    /**
     * Plays months with every premium at this rate (NaN: at its maximum) and the retail sector protected and stated to have lost
     * LOSS (Game.subsidiseForTest: the real payment, its loss stated), the treasury given the room for it where it has none, each
     * month held to the laws; the dials go back after.
     */
    static void withPremiums(Game g, double rate, Tally t, int months) {
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        double pension = policy.getContributionRate(), ei = policy.getEiPremiumRate(), health = policy.getHealthPremiumRate();
        boolean protectedBefore = g.isAutoSubsidised(g.getSectors().retail());
        policy.setContributionRate(Double.isNaN(rate) ? TaxPolicy.MAX_CONTRIBUTION : rate);
        policy.setEiPremiumRate(Double.isNaN(rate) ? TaxPolicy.MAX_EI_PREMIUM : rate);
        policy.setHealthPremiumRate(Double.isNaN(rate) ? TaxPolicy.MAX_HEALTH_PREMIUM : rate);
        g.setAutoSubsidised(g.getSectors().retail(), true);
        for (int i = 0; i < months; i++) {
            play(g);
            // LP1: the subsidy is a discretionary line, paid from the treasury's room (Game.discretionaryRoom(): its cash alone once the
            // ceiling binds or it owes arrears), so "paid" is CAUSED, as setCashForTest's fixtures are: a month without the room has the
            // cash for the loss put in. Waited for, it was the path's: on LP1's young town (box and laptop alike) the six months at 0.5%
            // found the ceiling bound and $325-510 of arrears on $27-65 overdrawn, and refused all six; main's own city of millions,
            // played without the world, refused two of three.
            if (g.discretionaryRoom() < LOSS) g.setCashForTest(Math.max(g.getCash(), 0) + LOSS);
            g.subsidiseForTest(g.getSectors().retail().key(), -LOSS);
            law(g, t);
        }
        policy.setContributionRate(pension);
        policy.setEiPremiumRate(ei);
        policy.setHealthPremiumRate(health);
        g.setAutoSubsidised(g.getSectors().retail(), protectedBefore);
    }

    /* =====================================================================
       THE LAWS, on one month's flow
       ===================================================================== */

    /** One band's figure against the getter it reads, and counted in the months it was above $0. */
    static void band(Tally t, PromisesFlow pf, String at, String from, String to, String reads, double expected) {
        t.expected++;
        double got = 0;
        int n = 0;
        for (PromisesFlow.Band b : pf.bands()) {
            if (b.from().equals(from) && b.to().equals(to) && b.reads().equals(reads)) {
                got += b.amount();
                n++;
            }
        }
        if (n != 1 || Math.abs(got - expected) > CENT) t.note(t.bands, at + " " + from + " -> " + to + " (" + reads + "): " + got + " against " + expected + " (" + n + " bands)");
        t.active.merge(from + " -> " + to + " (" + reads + ")", got > 0 ? 1 : 0, Integer::sum);
    }

    static void law(Game g, Tally t) {
        PromisesFlow pf = PromisesFlow.of(g);
        Sankey s = pf.sankey();
        String at = "month " + g.getMonth();
        t.months++;
        EconomyManager em = g.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        Healthcare care = g.getHealthcare();
        Education schools = g.getEducation();
        PolicyPreview.Promises owed = PolicyPreview.promises(g);

        // 1. every band the getter it reads, a source that raised more than its promise cost paying the cost
        int before = t.expected;
        double past = 0;
        double pensions = em.getPensionsPaid(), contributions = em.getContributions();
        band(t, pf, at, PromisesFlow.PREMIUMS, PromisesFlow.SENIORS, "the pension contribution", Math.min(contributions, pensions));
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.SENIORS, "pensions past the contributions", em.getPensionShortfall());
        past += contributions - Math.min(contributions, pensions);

        double ei = em.getEiBenefits(), eiPremiums = em.getEiPremiums();
        band(t, pf, at, PromisesFlow.PREMIUMS, PromisesFlow.OUT_OF_WORK, "the EI premium", Math.min(eiPremiums, ei));
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.OUT_OF_WORK, "EI past its premiums", owed.eiPastPremiums());
        past += eiPremiums - Math.min(eiPremiums, ei);

        double food = em.getFoodAssistance();
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.HUNGRY, "food assistance paid", food);

        double cost = care.getGrossCost(), health = em.getHealthPremiums(), treatments = care.getTreatmentFees(), funerals = care.getFuneralFees();
        double healthBand = Math.min(health, cost), treatmentBand = Math.min(treatments, cost - healthBand);
        double funeralBand = Math.min(funerals, cost - healthBand - treatmentBand);
        band(t, pf, at, PromisesFlow.PREMIUMS, PromisesFlow.SICK, "the health premium", healthBand);
        band(t, pf, at, PromisesFlow.FEES, PromisesFlow.SICK, "treatment fees", treatmentBand);
        band(t, pf, at, PromisesFlow.FEES, PromisesFlow.SICK, "funeral fees", funeralBand);
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.SICK, "care past its fees and premium", Math.max(0, PolicyPreview.careTreasuryShare(g)));
        past += (health - healthBand) + (treatments - treatmentBand) + (funerals - funeralBand);

        double schoolCost = schools.getGrossCost(), tuition = schools.getFees(), grants = em.getStudentGrants();
        band(t, pf, at, PromisesFlow.TUITION, PromisesFlow.STUDENTS, "tuition households paid", Math.min(tuition, schoolCost));
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.STUDENTS, "the schools' net cost", Math.max(0, schools.getNetCost()));
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.STUDENTS, "grants to students", grants);
        past += tuition - Math.min(tuition, schoolCost);

        double subsidies = g.getTotalSubsidyPaid();
        band(t, pf, at, PromisesFlow.TREASURY, PromisesFlow.SECTORS, "standing subsidies paid", subsidies);

        if (pf.bands().size() != t.expected - before) t.note(t.bands, at + " the flow has " + pf.bands().size() + " bands, " + (t.expected - before) + " are the getters'");
        if (Math.abs(pf.pastCost() - past) > CENT) t.note(t.bands, at + " pastCost() " + pf.pastCost() + " against " + past);
        if (past > CENT) t.pastMonths++;
        // the page's own figure for the vouchers: the dial's share paid at the last sale (the Food page's "Paid a month, at the last sale")
        double page = PolicyPreview.foodAssistanceAt(g, policy.getFoodAssistance());
        if (Math.abs(page - food) > CENT) t.note(t.bands, at + " the Food page prints " + page + " paid at the last sale, the books " + food);
        if (Math.abs(pf.tuitionWaived() - schools.getSubsidy()) > CENT) t.note(t.bands, at + " tuitionWaived() " + pf.tuitionWaived() + " against getSubsidy() " + schools.getSubsidy());

        // 2. each promise the sum of its bands and the getter its page prints; each source the sum of its bands; the Sankey the same
        double[] costs = {pensions, ei, food, cost, schoolCost + grants, subsidies};
        String[] keys = {PromisesFlow.SENIORS, PromisesFlow.OUT_OF_WORK, PromisesFlow.HUNGRY, PromisesFlow.SICK, PromisesFlow.STUDENTS, PromisesFlow.SECTORS};
        if (pf.promises().size() != 6 || pf.sources().size() != 4) t.note(t.promises, at + " " + pf.promises().size() + " promises, " + pf.sources().size() + " sources");
        double last = Double.POSITIVE_INFINITY, together = 0;
        for (PromisesFlow.Promise p : pf.promises()) {
            double in = 0;
            for (PromisesFlow.Band b : pf.bands()) if (b.to().equals(p.key())) in += b.amount();
            if (Math.abs(in - p.amount()) > CENT) t.note(t.promises, at + " " + p.key() + " is " + p.amount() + ", its bands " + in);
            if (Math.abs(s.in(p.key()) - p.amount()) > CENT) t.note(t.promises, at + " " + p.key() + " is " + p.amount() + ", the Sankey's ins " + s.in(p.key()));
            for (int i = 0; i < keys.length; i++) {
                if (keys[i].equals(p.key()) && Math.abs(p.amount() - costs[i]) > CENT) t.note(t.promises, at + " " + p.key() + " is " + p.amount() + ", its getter " + costs[i]);
            }
            if (p.amount() > last) t.note(t.promises, at + " " + p.key() + " stands after a smaller promise");
            last = p.amount();
            together += p.amount();
        }
        double treasury = 0, raised = 0;
        for (PromisesFlow.Source src : pf.sources()) {
            double outs = 0;
            for (PromisesFlow.Band b : pf.bands()) if (b.from().equals(src.key())) outs += b.amount();
            if (Math.abs(outs - src.amount()) > CENT) t.note(t.promises, at + " " + src.key() + " is " + src.amount() + ", its bands " + outs);
            if (Math.abs(s.out(src.key()) - src.amount()) > CENT) t.note(t.promises, at + " " + src.key() + " is " + src.amount() + ", the Sankey's outs " + s.out(src.key()));
            if (src.key().equals(PromisesFlow.TREASURY)) treasury += src.amount();
            else raised += src.amount();
        }
        if (!s.foot().isEmpty()) t.note(t.foot, at + " foot() " + s.foot());
        if (!s.refused().isEmpty()) t.note(t.foot, at + " refused() " + s.refused());
        if (!s.empty()) {
            Sankey.Layout lay = s.layout(530, Math.max(440, s.tallFor(120)));
            if (lay.ribbons().size() != s.links().size()) t.note(t.layout, at + " " + lay.ribbons().size() + " ribbons for " + s.links().size() + " bands");
        }

        // 3. the head: the six together, the treasury's and what was raised, the Sankey's bands
        double getters = 0;
        for (double c : costs) getters += c;
        if (Math.abs(pf.total() - getters) > CENT) t.note(t.head, at + " total() " + pf.total() + " against the six getters " + getters);
        if (Math.abs(pf.total() - together) > CENT) t.note(t.head, at + " total() " + pf.total() + " against the six promises " + together);
        if (Math.abs(pf.treasuryShare() - treasury) > CENT || Math.abs(pf.raised() - raised) > CENT) t.note(t.head, at + " treasuryShare() " + pf.treasuryShare() + " raised() " + pf.raised());
        if (Math.abs(pf.treasuryShare() + pf.raised() - pf.total()) > CENT) t.note(t.head, at + " treasuryShare() " + pf.treasuryShare() + " + raised() " + pf.raised() + " against total() " + pf.total());
        if (Math.abs(s.sum(Sankey.Kind.FLOW) - pf.total()) > CENT) t.note(t.head, at + " the Sankey's bands " + s.sum(Sankey.Kind.FLOW) + " against total() " + pf.total());
        if (pf.treasuryShare() < 0 || pf.raised() < 0) t.note(t.head, at + " a share below 0: " + pf.treasuryShare() + ", " + pf.raised());

        // 4. a zero is named and not drawn; one above $0 is drawn and not named
        List<String> named = new ArrayList<>();
        for (PromisesFlow.Zero z : pf.zeros()) {
            named.add(z.key());
            if (z.words().isEmpty() || z.label().isEmpty() || !DOORS.contains(z.door())) t.note(t.zeros, at + " " + z.key() + " is named without its words or its door: " + z);
        }
        int drawn = 0;
        for (PromisesFlow.Source src : pf.sources()) drawn += zeroLaw(t, at, s, named, src.key(), src.amount());
        for (PromisesFlow.Promise p : pf.promises()) drawn += zeroLaw(t, at, s, named, p.key(), p.amount());
        if (drawn + pf.zeros().size() != 10 || named.size() != pf.zeros().size() || named.stream().distinct().count() != named.size()) {
            t.note(t.zeros, at + " " + drawn + " drawn and " + named + " named for ten");
        }
        boolean premiumsOff = policy.getContributionRate() == 0 && policy.getEiPremiumRate() == 0 && policy.getHealthPremiumRate() == 0;
        double premiums = pf.source(PromisesFlow.PREMIUMS).amount();
        if (premiumsOff && premiums == 0 && named.contains(PromisesFlow.PREMIUMS)) t.premiumsZero++;
        if (!premiumsOff && premiums > 0 && !named.contains(PromisesFlow.PREMIUMS) && s.node(PromisesFlow.PREMIUMS) != null) t.premiumsLive++;
        double sectors = pf.promise(PromisesFlow.SECTORS).amount();
        boolean none = g.getSubsidisedSectors().isEmpty();
        if (sectors == 0 && named.contains(PromisesFlow.SECTORS) && s.node(PromisesFlow.SECTORS) == null) {
            t.sectorsZero++;
            String words = "";
            for (PromisesFlow.Zero z : pf.zeros()) if (z.key().equals(PromisesFlow.SECTORS)) words = z.words();
            if (none && words.equals("none protected")) t.sectorsNone++;
            else if (!none && words.equals("protected, and none needed it")) t.sectorsIdle++;
            else t.note(t.zeros, at + " the sectors' zero says '" + words + "' with " + g.getSubsidisedSectors() + " protected");
        }
        if (!none && sectors > 0 && !named.contains(PromisesFlow.SECTORS) && s.node(PromisesFlow.SECTORS) != null) t.sectorsLive++;
        // ...or the playtest's own: it protects Construction afresh each pass, so a month Construction lost money it was paid before unprotect() took that off, a protected
        // month and drawn (WRS1: the city of millions' first month, the town's stacks ten times over at once, paid Construction $46,215; the two after it, nothing).
        if (none && sectors > 0 && takenOff.equals(List.of(Sectors.CONSTRUCTION)) && Math.abs(g.getSubsidyPaid(Sectors.CONSTRUCTION) - sectors) <= CENT
                && !named.contains(PromisesFlow.SECTORS) && s.node(PromisesFlow.SECTORS) != null) t.sectorsPlayer++;
    }

    /** A source or promise at $0 is in the zeros and has no node; one above has a node, a band, and is not in the zeros. Returns 1 for one drawn. */
    static int zeroLaw(Tally t, String at, Sankey s, List<String> named, String key, double amount) {
        boolean zero = amount == 0;
        if (zero != named.contains(key)) t.note(t.zeros, at + " " + key + " at " + amount + (named.contains(key) ? " is named" : " is not named"));
        if (zero != (s.node(key) == null)) t.note(t.zeros, at + " " + key + " at " + amount + (s.node(key) == null ? " has no node" : " has a node"));
        if (!zero && !s.drawn(key)) t.note(t.zeros, at + " " + key + " at " + amount + " has a node and no band");
        return zero ? 0 : 1;
    }

    /* =====================================================================
       THE SECTIONS, what the laws found on each run of months
       ===================================================================== */

    /** The tallies, by the order the run makes them in. */
    static final int YOUNG = 0, ON = 1, MILD = 2, MAX = 3, BIG = 4, BIG_MILD = 5;

    static void section1() {
        out.println("--- 1. every band is the getter it reads, and each promise is the getter its page prints ---");
        for (Tally t : TALLIES) {
            check(t.name + ": every band is its getter, within a cent (" + t.months + " months, " + t.expected + " bands read)", t.bands.isEmpty(), t.bands);
            check(t.name + ": ...the six promises are pensions paid, EI paid, the vouchers paid, care's cost, the schools' staff and buildings and the grants, the subsidies",
                    t.promises.isEmpty(), t.promises);
        }
        Tally max = TALLIES.get(MAX);
        check("the premiums at their maximum raised past what the promises cost, and pastCost() said so, in every month (" + max.pastMonths + " of " + max.months + ")",
                max.pastMonths == max.months);
    }

    static void section2() {
        out.println("--- 2. the flow foots: promises and sources are the sums of their bands, foot() and refused() are empty, laid out to the bands ---");
        for (Tally t : TALLIES) {
            check(t.name + ": foot() and refused() are empty in every month, and every Sankey lays out one ribbon a band", t.foot.isEmpty() && t.layout.isEmpty(),
                    t.foot.isEmpty() ? t.layout : t.foot);
        }
    }

    static void section3() {
        out.println("--- 3. the head is the sum: total() the six together, treasuryShare() + raised() the same, the Sankey's bands the same ---");
        for (Tally t : TALLIES) {
            check(t.name + ": total() is the six, treasuryShare() + raised() is total(), and the bands sum to it", t.head.isEmpty(), t.head);
        }
    }

    static void section4() {
        out.println("--- 4. a zero is named and not drawn, caused: the premiums at 0.00% and above it, the subsidies none protected, none needed and paid ---");
        for (Tally t : TALLIES) {
            check(t.name + ": every source and promise at $0 is in zeros() with its words and its door and has no node; every one above has a node and is not", t.zeros.isEmpty(), t.zeros);
        }
        Tally young = TALLIES.get(YOUNG), on = TALLIES.get(ON), mild = TALLIES.get(MILD), max = TALLIES.get(MAX), big = TALLIES.get(BIG), bigMild = TALLIES.get(BIG_MILD);
        check("the premiums at 0.00% raised nothing and were named, not drawn (" + young.premiumsZero + " of " + young.months + " young months, " + on.premiumsZero + " of "
                + on.months + " with the promises on, " + big.premiumsZero + " of " + big.months + " in the city of millions)",
                young.premiumsZero == young.months && on.premiumsZero == on.months && big.premiumsZero == big.months);
        check("...set above 0 they raised something and were drawn, not named (" + mild.premiumsLive + " of " + mild.months + ", " + max.premiumsLive + " of "
                + max.months + ", " + bigMild.premiumsLive + " of " + bigMild.months + ")",
                mild.premiumsLive == mild.months && max.premiumsLive == max.months && bigMild.premiumsLive == bigMild.months);
        check("the subsidies paid nothing and were named, not drawn: none protected (" + young.sectorsNone + " months) and one protected that needed none ("
                + young.sectorsIdle + " months) of " + young.months + ", and with none protected " + on.sectorsNone + " of " + on.months + " and " + big.sectorsNone + " of " + big.months
                + "; the rest the playtest's own Construction, protected in the month and paid its loss, drawn (" + young.sectorsPlayer + ", " + on.sectorsPlayer + ", " + big.sectorsPlayer + ")",
                young.sectorsNone > 0 && young.sectorsNone + young.sectorsPlayer == MONTHS / 2 && young.sectorsIdle == MONTHS - MONTHS / 2
                && on.sectorsNone > 0 && on.sectorsNone + on.sectorsPlayer == on.months && big.sectorsNone > 0 && big.sectorsNone + big.sectorsPlayer == big.months);
        check("...with a sector protected and paid they were drawn and not named (" + mild.sectorsLive + " of " + mild.months + ", " + max.sectorsLive + " of " + max.months
                + ", " + bigMild.sectorsLive + " of " + bigMild.months + ")",
                mild.sectorsLive == mild.months && max.sectorsLive == max.months && bigMild.sectorsLive == bigMild.months);
    }

    static void section5() {
        out.println("--- 5. how many months each band was above $0 ---");
        for (Tally t : TALLIES) {
            out.println(t.name + " (" + t.months + " months):");
            for (Map.Entry<String, Integer> e : t.active.entrySet()) out.printf("    %-70s %3d%n", e.getKey(), e.getValue());
        }
        Tally on = TALLIES.get(ON), mild = TALLIES.get(MILD);
        for (String band : List.of("treasury -> seniors (pensions past the contributions)", "treasury -> outOfWork (EI past its premiums)", "treasury -> hungry (food assistance paid)",
                "treasury -> sick (care past its fees and premium)", "treasury -> students (the schools' net cost)")) {
            check("with the promises on and no premium, " + band + " was drawn (" + on.active.get(band) + " of " + on.months + " months)", on.active.get(band) > 0);
        }
        for (String band : List.of("premiums -> seniors (the pension contribution)", "premiums -> outOfWork (the EI premium)", "premiums -> sick (the health premium)")) {
            check("with every premium at 0.5%, " + band + " was drawn (" + mild.active.get(band) + " of " + mild.months + " months)", mild.active.get(band) > 0);
        }
    }
}
