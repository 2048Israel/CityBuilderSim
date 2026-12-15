package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * The six promises' last month as a flow (UX23, docs/queue/UX23.md 5 and 15; study UX19 mockup 19): where the money for each came
 * from (the treasury, care's fees, tuition, the premiums) and whom it reached (seniors, the out of work, the hungry, the sick,
 * the students, the sectors), every band a figure the Promises pages already print.
 *
 * <p>WHY. Six pages each carried one promise's cost and nothing added them: no page said what the promises cost together, how
 * much of it the treasury paid and how much was raised for them, and a premium at 0.00% was a dial on another page with no
 * word of what it was not raising (the young town, month 115: $40.4k paid out, $39.7k of it the treasury's). Drawn as one
 * flow it is the head the six sum to, and this class is that picture's figures, pure, held by PromisesFlowCheck rather than
 * worked out in the screen: every band is the getter its page prints (see {@link #of}), every promise the sum of its bands,
 * every source the sum of its bands, and a node at $0 is named in {@link #zeros()} and has no node in the Sankey (UX24's
 * drawer draws nothing for $0).
 *
 * <p>WHICH MONTH. The books the last month closed on: the getters read here are the ones the clock sets when it settles the
 * month, so before the first month has run every figure is $0 and the flow is empty.
 *
 * <p>NO FIGURE IS MADE HERE but where a figure has to be kept within what it pays for, and that is said at the line. A source
 * that raised more than the promise cost (a premium past the pensions, fees past the schools) pays the promise's cost and the
 * rest is {@link #pastCost()}: the treasury's revenue, not a promise's money, which is outside the flow as the tuition the
 * city waives is ({@link #tuitionWaived()}).
 *
 * <p>Pure: it reads the city and changes nothing.
 */
public final class PromisesFlow {

    /** The sources' keys, as the Sankey names them. */
    public static final String TREASURY = "treasury", FEES = "fees", TUITION = "tuition", PREMIUMS = "premiums";

    /** The promises' keys, as the Sankey names them. */
    public static final String SENIORS = "seniors", OUT_OF_WORK = "outOfWork", HUNGRY = "hungry", SICK = "sick",
            STUDENTS = "students", SECTORS = "sectors";

    /** The Policy page that sets each promise (Policy's Promises pages, PolicyScreen.POLICY_PROMISE_PAGES), the door a tap on its node opens. */
    public static final String PENSIONS_DOOR = "Pensions", OUT_OF_WORK_DOOR = "Out of work", FOOD_DOOR = "Food",
            HEALTH_DOOR = "Health", SCHOOLS_DOOR = "Schools", SUBSIDIES_DOOR = "Subsidies";

    /** The door of the treasury: the Finances screen that holds general revenue. */
    public static final String TREASURY_DOOR = "Finances";

    /** The heads over the Sankey's two columns. */
    public static final List<String> HEADS = List.of("WHERE IT COMES FROM", "WHOM IT REACHES");

    /**
     * A place the money came from.
     *
     * @param key    its key in the Sankey
     * @param label  what it is called
     * @param amount what it paid the promises last month, in thousands: its bands' sum
     * @param words  what it is, in a line ("general revenue", "pension 0.00%, EI 0.00%, health 0.00%")
     * @param door   the page that sets it
     * @param tone   its Palette area
     * @param icon   the picture beside its name
     */
    public record Source(String key, String label, double amount, String words, String door, String tone, Sankey.Icon icon) { }

    /**
     * A promise, by whom.
     *
     * @param key    its key in the Sankey
     * @param label  what it is called
     * @param amount what it cost last month, in thousands: the getter its page prints
     * @param whom   whom it reached, in a line ("236 seniors, $24 each")
     * @param door   the Policy page that sets it
     * @param tone   its Palette area
     * @param icon   the picture beside its name
     */
    public record Promise(String key, String label, double amount, String whom, String door, String tone, Sankey.Icon icon) { }

    /**
     * A band: one source's money to one promise. Two bands may join the same pair (care's treatment fees and its funeral fees
     * both go to the sick), each its own getter's.
     *
     * @param from   a source's key
     * @param to     a promise's key
     * @param amount in thousands, a getter's figure
     * @param reads  the figure it is, in words ("treatment fees")
     */
    public record Band(String from, String to, double amount, String reads) { }

    /**
     * A source or a promise at $0: named, never drawn.
     *
     * @param key    the key it would have in the Sankey
     * @param label  what it is called
     * @param words  why it is nothing ("none protected", "pension, EI and health at 0.00%")
     * @param door   the page that sets it, where the line under the flow opens
     * @param column 0 for a source, 1 for a promise
     */
    public record Zero(String key, String label, String words, String door, int column) { }

    private final List<Source> sources;
    private final List<Promise> promises;
    private final List<Band> bands;
    private final List<Zero> zeros;
    private final double pastCost, waived;
    private final Sankey sankey;

    private PromisesFlow(List<Source> sources, List<Promise> promises, List<Band> bands, List<Zero> zeros, double pastCost,
                         double waived, double moneyUnit) {
        this.sources = List.copyOf(sources);
        this.promises = List.copyOf(promises);
        this.bands = List.copyOf(bands);
        this.zeros = List.copyOf(zeros);
        this.pastCost = pastCost;
        this.waived = waived;
        this.sankey = build(this.sources, this.promises, this.bands, moneyUnit);
    }

    /**
     * Last month's books of the six promises. Each band is the getter the promise's page prints:
     * <ul>
     * <li>seniors: {@code EconomyManager.getPensionsPaid()} is the promise; the contribution pays it as far as {@code getContributions()} goes and
     *     {@code getPensionShortfall()} (the Pensions page's "From general revenue") is the treasury's;</li>
     * <li>out of work: {@code getEiBenefits()}; the premium as far as {@code getEiPremiums()} goes, the treasury's
     *     {@code PolicyPreview.promises().eiPastPremiums()} (the page's "EI past its premiums");</li>
     * <li>the hungry: {@code getFoodAssistance()} (what the treasury paid at the last sale, PolicyPreview.Promises' own figure),
     *     all the treasury's;</li>
     * <li>the sick: {@code Healthcare.getGrossCost()}; the health premium {@code getHealthPremiums()}, the fees
     *     {@code getTreatmentFees()} and {@code getFuneralFees()}, the treasury's {@code PolicyPreview.careTreasuryShare()} (the
     *     Health page's "The treasury's share", as its slice bar draws it, floored at 0);</li>
     * <li>the students: {@code Education.getGrossCost()} (staff and buildings) and the grants {@code getStudentGrants()}; the tuition
     *     {@code getFees()}, the treasury's {@code getNetCost()} (the Schools page's "Net cost to the city") and the grants;</li>
     * <li>the sectors: {@code Game.getTotalSubsidyPaid()}, all the treasury's.</li>
     * </ul>
     * The one subtraction made here is the cap: a source's band is the getter's figure or what is left of the promise's cost,
     * whichever is less, so a promise that was paid for twice over is still its cost; the rest is {@link #pastCost()}.
     */
    public static PromisesFlow of(Game g) {
        EconomyManager em = g.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        Healthcare care = g.getHealthcare();
        Education schools = g.getEducation();
        PolicyPreview.Promises owed = PolicyPreview.promises(g);
        Formats f = Formats.INSTANCE;

        List<Band> bands = new ArrayList<>();
        double pastPremiums = 0, pastFees = 0, pastTuition = 0;

        // Seniors: the pension paid; contributions as far as they go, the rest general revenue.
        double pensions = nz(em.getPensionsPaid()), contributions = nz(em.getContributions());
        bands.add(new Band(PREMIUMS, SENIORS, Math.min(contributions, pensions), "the pension contribution"));
        bands.add(new Band(TREASURY, SENIORS, nz(em.getPensionShortfall()), "pensions past the contributions"));
        pastPremiums += Math.max(0, contributions - pensions);

        // The out of work: EI paid; the premium as far as it goes, the rest general revenue.
        double ei = nz(em.getEiBenefits()), eiPremiums = nz(em.getEiPremiums());
        bands.add(new Band(PREMIUMS, OUT_OF_WORK, Math.min(eiPremiums, ei), "the EI premium"));
        bands.add(new Band(TREASURY, OUT_OF_WORK, nz(owed.eiPastPremiums()), "EI past its premiums"));
        pastPremiums += Math.max(0, eiPremiums - ei);

        // The hungry: the vouchers the treasury paid at the last sale.
        double food = nz(em.getFoodAssistance());
        bands.add(new Band(TREASURY, HUNGRY, food, "food assistance paid"));

        // The sick: care's cost; the health premium, then the treatment fees, then the funerals', each as far as the cost has room; the rest the treasury's.
        double cost = nz(care.getGrossCost());
        double premium = Math.min(nz(em.getHealthPremiums()), cost);
        double treatments = Math.min(nz(care.getTreatmentFees()), cost - premium);
        double funerals = Math.min(nz(care.getFuneralFees()), cost - premium - treatments);
        bands.add(new Band(PREMIUMS, SICK, premium, "the health premium"));
        bands.add(new Band(FEES, SICK, treatments, "treatment fees"));
        bands.add(new Band(FEES, SICK, funerals, "funeral fees"));
        bands.add(new Band(TREASURY, SICK, nz(PolicyPreview.careTreasuryShare(g)), "care past its fees and premium"));
        pastPremiums += Math.max(0, nz(em.getHealthPremiums()) - premium);
        pastFees += Math.max(0, nz(care.getTreatmentFees()) - treatments) + Math.max(0, nz(care.getFuneralFees()) - funerals);

        // The students: the schools' staff and buildings; the tuition households paid as far as it goes, the net cost the treasury's, and the grants besides.
        double schoolCost = nz(schools.getGrossCost()), tuition = nz(schools.getFees()), grants = nz(owed.grants());
        bands.add(new Band(TUITION, STUDENTS, Math.min(tuition, schoolCost), "tuition households paid"));
        bands.add(new Band(TREASURY, STUDENTS, nz(schools.getNetCost()), "the schools' net cost"));
        bands.add(new Band(TREASURY, STUDENTS, grants, "grants to students"));
        pastTuition += Math.max(0, tuition - schoolCost);

        // The sectors: the standing subsidies paid.
        double subsidies = nz(g.getTotalSubsidyPaid());
        bands.add(new Band(TREASURY, SECTORS, subsidies, "standing subsidies paid"));

        // Whom each reached, in words.
        int protectedSectors = g.getSubsidisedSectors().size(), paidSectors = 0;
        for (String key : g.getSubsidisedSectors()) if (g.getSubsidyPaid(key) > 0) paidSectors++;
        double enrolled = 0;
        for (EducationType kind : EducationType.values()) if (kind != EducationType.NONE) enrolled += schools.getEnrolled(kind);
        double students = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        double eligible = PolicyPreview.foodAssistanceHouseholds(g);
        double baskets = PolicyPreview.foodAssistanceBasketsAt(g, policy.getFoodAssistance());
        double seniors = nz(em.getSeniors());

        List<Promise> six = new ArrayList<>(List.of(
                new Promise(SENIORS, "Seniors", pensions, f.count(seniors) + " seniors, " + f.amount(policy.pensionPerSenior()) + " each",
                        PENSIONS_DOOR, "PEOPLE", Sankey.Icon.HOUSEHOLDS),
                new Promise(OUT_OF_WORK, "Out of work", ei, f.count(g.getUnemployment().onEi()) + " on EI",
                        OUT_OF_WORK_DOOR, "PEOPLE_LIGHT", Sankey.Icon.WORK),
                new Promise(HUNGRY, "The hungry", food, f.count(eligible) + " households, " + f.count(baskets) + " baskets",
                        FOOD_DOOR, "BUSINESS_LIGHT", Sankey.Icon.GOOD),
                new Promise(SICK, "The sick", cost, "the clinics, fees cover " + f.pct(care.getCostRecovery()),
                        HEALTH_DOOR, "BUILDING", Sankey.Icon.HOUSEHOLDS),
                new Promise(STUDENTS, "Students", schoolCost + grants,
                        f.count(enrolled) + " enrolled" + (grants > 0 ? ", grants to " + f.count(students) : ""),
                        SCHOOLS_DOOR, "BUILDING_LIGHT", Sankey.Icon.HOUSEHOLDS),
                new Promise(SECTORS, "Sectors", subsidies, f.count(protectedSectors) + " protected, " + f.count(paidSectors) + " paid",
                        SUBSIDIES_DOOR, "BUSINESS", Sankey.Icon.SECTOR)));
        // Largest first; the order above breaks a tie.
        six.sort((a, b) -> Double.compare(b.amount(), a.amount()));

        double fromTreasury = from(bands, TREASURY), fromFees = from(bands, FEES), fromPremiums = from(bands, PREMIUMS);
        double tuitionBand = from(bands, TUITION);
        String rates = "pension " + f.percentage(policy.getContributionRate(), "%.2f%%") + ", EI "
                + f.percentage(policy.getEiPremiumRate(), "%.2f%%") + ", health " + f.percentage(policy.getHealthPremiumRate(), "%.2f%%");
        double total = 0;
        for (Promise p : six) total += p.amount();
        List<Source> origins = List.of(
                new Source(TREASURY, "The treasury", fromTreasury,
                        "general revenue" + (total > 0 ? ", " + f.pct(fromTreasury / total) : ""), TREASURY_DOOR, "MONEY_DARK", Sankey.Icon.GOVERNMENT),
                new Source(FEES, "Care's fees", fromFees, "treatments, funerals", HEALTH_DOOR, "MONEY_LIGHT", Sankey.Icon.COIN),
                new Source(TUITION, "Tuition", tuitionBand, "what households paid", SCHOOLS_DOOR, "MONEY_LIGHT", Sankey.Icon.HOUSEHOLDS),
                new Source(PREMIUMS, "The premiums", fromPremiums, rates, PENSIONS_DOOR, "MONEY", Sankey.Icon.COIN));

        return new PromisesFlow(origins, six, bands, zeros(origins, six, policy, protectedSectors, rates, pastPremiums, pastFees, pastTuition),
                pastPremiums + pastFees + pastTuition, nz(schools.getSubsidy()), g.getDenomination().getUnit());
    }

    /** The sources and promises at $0, each named with why and the page that sets it. */
    private static List<Zero> zeros(List<Source> from, List<Promise> six, TaxPolicy policy, int protectedSectors, String rates,
                                    double pastPremiums, double pastFees, double pastTuition) {
        Formats f = Formats.INSTANCE;
        List<Zero> out = new ArrayList<>();
        for (Source s : from) {
            if (s.amount() > 0) continue;
            double over = switch (s.key()) {
                case FEES -> pastFees;
                case TUITION -> pastTuition;
                case PREMIUMS -> pastPremiums;
                default -> 0;
            };
            // A source that raised something and paid nothing raised it past what its promise cost: said, not hidden.
            String why = over > 0 ? "raised " + f.sum(over) + " past what its promises cost: the treasury's revenue" : switch (s.key()) {
                case TREASURY -> "nothing from general revenue";
                case FEES -> "no fees paid at the clinics";
                case TUITION -> "no tuition paid";
                default -> rates;
            };
            out.add(new Zero(s.key(), s.label(), why, s.door(), 0));
        }
        for (Promise p : six) {
            if (p.amount() > 0) continue;
            String why = switch (p.key()) {
                case SENIORS -> "no pension paid";
                case OUT_OF_WORK -> "nobody drew EI";
                case HUNGRY -> policy.getFoodAssistance() > 0 ? "no household held a voucher" : "no food assistance";
                case SICK -> "the service cost nothing";
                case STUDENTS -> "no school costs anything";
                default -> protectedSectors == 0 ? "none protected" : "protected, and none needed it";
            };
            out.add(new Zero(p.key(), p.label(), why, p.door(), 1));
        }
        return out;
    }

    /** The Sankey: a node for each source and promise above $0, a band for each band above $0, in the largest-first order. */
    private static Sankey build(List<Source> sources, List<Promise> promises, List<Band> bands, double moneyUnit) {
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.PANEL.withHeads(HEADS));
        for (Source s : sources) if (s.amount() > 0) b.node(s.key(), s.label(), 0, s.tone(), s.icon(), s.door(), false, s.words());
        for (Promise p : promises) if (p.amount() > 0) b.node(p.key(), p.label(), 1, p.tone(), p.icon(), p.door(), false, p.whom());
        for (Band band : bands) b.flow(band.from(), band.to(), band.amount());
        return b.build();
    }

    /** What the bands out of this source come to. */
    private static double from(List<Band> bands, String source) {
        double t = 0;
        for (Band b : bands) if (b.from().equals(source)) t += b.amount();
        return t;
    }

    /** A figure the books may leave as nothing or as not a number: nothing then, never a negative. */
    private static double nz(double v) {
        return v > 0 ? v : 0;
    }

    /* ------------------------- what it says ------------------------- */

    /** The places the money came from, treasury first: all four, those at $0 too (they are in {@link #zeros()}, and have no node). */
    public List<Source> sources() { return sources; }

    /** The six promises, largest first: all six, those at $0 too. */
    public List<Promise> promises() { return promises; }

    /** Every band, in thousands, last month's: a band at $0 is here and is not drawn. */
    public List<Band> bands() { return bands; }

    /** The sources and promises at $0: named under the flow, each a door to what sets it, and no node of theirs in {@link #sankey()}. */
    public List<Zero> zeros() { return zeros; }

    /** The head: what the six promises cost together, last month, in thousands. */
    public double total() {
        double t = 0;
        for (Promise p : promises) t += p.amount();
        return t;
    }

    /** What the treasury paid of it, in thousands: general revenue's bands. */
    public double treasuryShare() {
        for (Source s : sources) if (s.key().equals(TREASURY)) return s.amount();
        return 0;
    }

    /** What was raised for the promises, in thousands: the fees, the tuition and the premiums, whatever the treasury did not pay. */
    public double raised() {
        double t = 0;
        for (Source s : sources) if (!s.key().equals(TREASURY)) t += s.amount();
        return t;
    }

    /** What the fees, tuition and premiums raised past what their promise cost, in thousands: the treasury's revenue, outside the flow. 0 in a city whose sources stay inside the costs. */
    public double pastCost() { return pastCost; }

    /** The tuition the city waived, in thousands: forgone, not paid out, and so outside the flow (the Schools page's note, Education.getSubsidy()). */
    public double tuitionWaived() { return waived; }

    /** The source of this key, or null. */
    public Source source(String key) {
        for (Source s : sources) if (s.key().equals(key)) return s;
        return null;
    }

    /** The promise of this key, or null. */
    public Promise promise(String key) {
        for (Promise p : promises) if (p.key().equals(key)) return p;
        return null;
    }

    /** The flow as UX24's Sankey, in money: a node for each source and promise above $0 and a band for each band above $0. */
    public Sankey sankey() { return sankey; }
}
