package ham.citybuildersim;

/**
 * Who the city teaches, what it costs, and why anybody bothers.
 *
 * THE PROBLEM THIS SOLVES
 *
 * Before schools existed, every skilled worker in the game had arrived from
 * somewhere else. The labour market could make a doctor EXPENSIVE and it could
 * not make a doctor, so a city's whole skill mix was a function of how many
 * strangers it had persuaded to move in - and WageBand.arrivalCeiling() means
 * a graduate arrives only where the city is paying over the going rate, and
 * even then out of a world with few to spare. A city of eighty thousand cannot
 * import two hundred doctors at any price. At some size it has to make its own
 * or go without.
 *
 * WHAT MAKES A PERSON GET EDUCATED
 *
 * Three things, and they answer three different questions. Jerus picked all
 * three, and the interesting part is that each one fails differently:
 *
 *   CAN THEY GO?     Places. A school seats so many, and a course lasts so
 *                    long, so a university of 2,000 seats and a four-year
 *                    degree graduates forty a month. This is the cap.
 *
 *   WOULD THEY?      The return. Nobody spends four years to earn what they
 *                    already earn, so enrolment follows the gap between what
 *                    the next band pays and what this one does - which the
 *                    labour market is already computing every month for its
 *                    own reasons.
 *
 *   CAN THEY AFFORD IT?  Tuition against a wage. This is the one that bites,
 *                    and it is the reason the subsidy dial exists: at no
 *                    subsidy a university education costs a diploma-holder half
 *                    their monthly income and almost nobody goes, so a city of
 *                    poor unskilled workers CANNOT EDUCATE ITS WAY OUT. That is
 *                    a real trap with three different fixes - build schools,
 *                    raise wages, or pay the tuition - and it is the most
 *                    interesting thing on this page.
 *
 *                    That is the founding calibration, struck against the
 *                    wages before the rebalance; against today's the
 *                    founding price mostly lets them through. Since
 *                    2026-09-21 the price is the player's own dial
 *                    (TaxPolicy.getTuitionScale(), default 1, the founding
 *                    table), and around three times it the trap is back as
 *                    described - see foundingTuition().
 *
 * TWO KINDS OF OUTPUT
 *
 * The basic ladder and the colleges raise a person's BAND, which is a level.
 * The four professional schools raise nobody's level; they license a job. See
 * EducationType - a city with no medical school has graduates and no doctors.
 *
 * THE PIPELINE IS ONLY AS WIDE AS ITS NARROWEST STAGE
 *
 * Elementary and middle school serve CHILD, high school serves TEEN, and a
 * child who never went to middle school does not turn up at high school. So the
 * diploma rate is the MINIMUM of the three coverages and not their average: a
 * city with elementary places for everybody and one high school produces as
 * many diplomas as the high school can seat, and the People screen can say
 * which stage is the bottleneck.
 */
public class Education {

    /** Live city context, never saved: policy and stages already have their own owners (WG3). */
    private transient TaxPolicy studyTax;
    private transient java.util.function.DoubleSupplier studyPolicyRate;
    private transient PopulationCohorts studyStages;

    /** Game binds these live owners when it constructs Education, including on a load. */
    public void setStudyFinance(TaxPolicy tax, java.util.function.DoubleSupplier policyRate,
                                PopulationCohorts stages) {
        studyTax = tax;
        studyPolicyRate = policyRate;
        studyStages = stages;
    }

    /** Both HS2 adult stages may study; their remaining working lives differ. */
    public void setStudyStages(PopulationCohorts stages) { studyStages = stages; }

    /**
     * The share of a basic stage's age who would go this month (EDU3), live and never saved: Game binds it beside the study finance, to
     * SchoolAttendance.at() in a city founded the 1900 way and to one in every other. Unbound (a harness's schools) it is one.
     */
    private transient java.util.function.ToDoubleFunction<EducationType> attendanceOf;

    /** Game binds the year's attendance when it constructs Education (buildWorld(), which a load keeps). */
    public void setAttendance(java.util.function.ToDoubleFunction<EducationType> of) { attendanceOf = of; }

    /** The share of a basic stage's age who would take a seat this month, 0 to 1: one for an adult course, and one unbound. */
    public double attendance(EducationType type) {
        if (type == null || !type.isBasic() || attendanceOf == null) return 1;
        return clamp(attendanceOf.applyAsDouble(type));
    }

    /** The same pure comparison the ladder page draws, for one adult stage. */
    public SchoolingLadder.View schoolingLadder(LabourMarket market, AdultStage stage) {
        return SchoolingLadder.of(market, this, studyTax,
                studyPolicyRate == null ? 0 : studyPolicyRate.getAsDouble(), stage);
    }

    /** Where the player's change to the city's share of tuition is written (DecisionLog, 0.7.23); null for one no city holds. Never saved: the city wires it. */
    private transient DecisionLog decisions;

    /** Wires this to its city's decision log (Game.buildWorld()). */
    public void recordTo(DecisionLog log) { decisions = log; }

    private void decided(String kind, String label) {
        if (decisions != null) decisions.record(kind, label);
    }

    /* ===================================================================
       THE DIAL
       =================================================================== */

    /**
     * What share of tuition the city pays.
     *
     * Jerus's choice, and it is the whole policy in one number. At 0 the
     * household pays it all and only the top pay tiers can attend; at 1 it is
     * free at the point of use and the education line becomes one of the
     * largest on the budget. The default is most-of-the-way-public, which is
     * what makes a starting city able to educate anybody at all.
     */
    public static final double DEFAULT_SUBSIDY = .60;

    private double tuitionSubsidy = DEFAULT_SUBSIDY;

    /* =====================================================================
       WHAT A COURSE COSTS, IN TODAY'S MONEY

       The table below is in FOUNDING dollars and never moves. The instance
       array beside it is the same table in whatever the city currently calls
       its money, and it is what everything actually charges.

       This was one figure, static, read directly - and it was the thirteenth
       sighting of the redenomination family and the worst-behaved of them,
       because it does not merely misreport. feeFor() feeds affordability(),
       which decides who can go to school at all: after a 100:1 reform a
       university place still cost 1.20 in a city where a month's unskilled wage
       had become 0.05, so the whole pipeline stalled and the city stopped
       producing graduates for ever. The city's education FEE revenue was also
       a hundred times too large, which was 29% of the treasury's whole tax take
       on the DenominationCheck fixture.

       Seeded at construction and re-seeded on load like every other money
       constant, and scaled in redenominate() so a reform needs no re-seed.

       AND STRUCK AT THE EXPECTED PRICE LEVEL (0.7.42, the anchor). Game
       re-seeds the array at the top of every month at the unit over the
       level people expect prices to be at (Game.restrikeMoneyConstants()),
       so a seat's price keeps up with what prices are expected to be; the
       founding table still never moves.

       AND THE TABLE IS AT 1x (2026-09-21). Jerus: "make it so that you can
       tweak the price of tuition as well." What a seat is actually charged
       at is the table times the player's TaxPolicy.getTuitionScale(), 0 to
       5, default 1 - handed in by Game every month and after a load, as
       Healthcare takes its fee scale - and everything that reads a fee reads
       it through feeFor(): the bill in charge(), the burden in
       affordability(), the treasury's fee revenue and forgone subsidy, the
       Schools page's table and the TUITION_SHARE grant. The founding table
       below never moves; the dial is the player's.

       AND A SCALE PER SCHOOL KIND (0.7.6). Jerus: "raise the price for a
       specific university". The one multiplier is nine, one per kind -
       TaxPolicy.tuitionScaleOf(), handed in kind by kind the same way - and
       feeFor() reads the kind's own. setTuitionScale() is every kind at
       once; getTuitionScale() reads the first. At the default every kind is
       1, and a fee is the table times 1, bit for bit what it was.
       ===================================================================== */
    private final double[] tuition = new double[EducationType.values().length];

    /** The founding-money floor for the wage that tuition is compared against. */
    private static final double MIN_AFFORDABILITY_WAGE = 1e-6;
    private double minAffordabilityWage = MIN_AFFORDABILITY_WAGE;
    private double fallbackWage = PayTier.UNSKILLED.getMonthlyWage();

    void seedMoneyTolerance(double unit) {
        minAffordabilityWage = MIN_AFFORDABILITY_WAGE / unit;
        fallbackWage = PayTier.UNSKILLED.getMonthlyWage() / unit;
    }

    { seedConstants(1); }

    public void seedConstants(double unit) {
        for (EducationType t : EducationType.values()) {
            tuition[t.ordinal()] = foundingTuition(t) / (unit > 0 ? unit : 1);
        }
    }

    /**
     * The player's multiplier on the tuition table, one per school kind by
     * EducationType ordinal (0.7.6), told to the schools by Game every month
     * from TaxPolicy and after a load - a policy, so it is saved there and
     * not here. 1 charges the founding table; 0 charges nobody.
     */
    private final double[] tuitionScales = new double[EducationType.values().length];
    { java.util.Arrays.fill(tuitionScales, TaxPolicy.DEFAULT_TUITION_SCALE); }

    /** Sets the multiplier every course fee is charged at this month, every kind at once. See TaxPolicy.setTuitionScale(). */
    public void setTuitionScale(double scale) {
        java.util.Arrays.fill(tuitionScales, Math.max(0, Math.min(TaxPolicy.MAX_TUITION_SCALE, scale)));
    }

    /** Sets one kind's multiplier (0.7.6). See TaxPolicy.tuitionScaleOf(). */
    public void setTuitionScaleOf(EducationType type, double scale) {
        if (type == null) return;
        tuitionScales[type.ordinal()] = Math.max(0, Math.min(TaxPolicy.MAX_TUITION_SCALE, scale));
    }

    /** The multiplier the tuition table is charged at: the first kind's, which is every kind's until they part (0.7.6). */
    public double getTuitionScale() { return tuitionScales[EducationType.ELEMENTARY.ordinal()]; }

    /** One kind's multiplier (0.7.6). */
    public double getTuitionScaleOf(EducationType type) {
        return type == null ? getTuitionScale() : tuitionScales[type.ordinal()];
    }

    /** What this city charges for the course today: the founding fee in today's money, at the player's scale for that kind. */
    public double feeFor(EducationType type) {
        return type == null ? 0 : tuition[type.ordinal()] * tuitionScales[type.ordinal()];
    }

    /** The same fee at a scale of 1 - the founding table in today's money - so a screen can re-strike it at a staged scale. */
    public double feeAtOne(EducationType type) {
        return type == null ? 0 : tuition[type.ordinal()];
    }

    /**
     * What the whole adult student body is charged a month at today's price,
     * before the subsidy: each course's students at its own fee. What a
     * TUITION_SHARE grant is a share of - see TaxPolicy.grantBill().
     */
    public double studentBodyTuition() {
        return studentBodyTuition(this::getTuitionScaleOf);
    }

    /** Prices the current student body at the given policy scales without changing the school's rates. */
    double studentBodyTuition(java.util.function.ToDoubleFunction<EducationType> scaleOf) {
        double total = 0;
        for (EducationType type : EducationType.values()) {
            if (type.isAdult()) total += studentBody(type) * (feeAtOne(type) * scaleOf.applyAsDouble(type));
        }
        return total;
    }

    /**
     * Tuition per student per month, before any subsidy.
     *
     * The same table in founding dollars, which is where the numbers live.
     *
     * A PRICE, not a cost recovery. What it costs the city to run a school is
     * the building's upkeep plus its payroll, which the treasury pays whether
     * anybody enrols or not; this is what a seat is sold for, and the gap
     * between the two is the point of a public education system.
     *
     * Calibrated against the wages of the people who would pay it. University
     * tuition is 1.20 against a diploma wage of 1.500 - eighty per cent of a
     * month's pay unsubsidised, which is past MAX_BURDEN and stops everybody,
     * and thirty-two per cent at the default subsidy, which lets about half of
     * them through. The dial has to move something or it is not a decision.
     *
     * THIS IS THE FOUNDING PRICE, AND THE DIAL IS THE PLAYER'S (2026-09-21).
     * The diploma wage the table was struck against, 1.500 above, has been
     * 4.500 since the rebalance, so at 1x the trap above is mostly quiet;
     * feeFor() is this times TaxPolicy.getTuitionScale(), and around x3 the
     * trap is back where this paragraph describes it. The table is not
     * re-tuned - a balance call is Jerus's, and the scale is what lets him
     * make it.
     */
    public static double foundingTuition(EducationType type) {
        return todaysTuition(type) * PriceLevel.FACTOR;
    }

    /** The table as it is written, founding thousands a month at today's (2025's) price level; foundingTuition() prices it at the founding's (times PriceLevel.FACTOR, EP1). */
    static double todaysTuition(EducationType type) {
        switch (type) {
            case ELEMENTARY:
            case MIDDLE:      return .10;
            case HIGH:        return .18;
            case COLLEGE:     return .55;
            case UNIVERSITY:  return 1.20;
            case MEDICAL:
            case LAW:
            case BUSINESS:
            case ENGINEERING: return 2.60;
            default:          return 0;
        }
    }

    /**
     * The share of a month's wage above which nobody enrols.
     *
     * Not a cliff: enrolment falls linearly from everyone at zero burden to
     * nobody at this one, and the ramp between is the difference between a
     * policy that is felt and a policy that is a switch.
     *
     * SIXTY PER CENT AND NOT THIRTY-FIVE, measured in. At thirty-five the
     * tuition that households could bear was so small it recovered about one
     * per cent of what the schools cost, and the subsidy dial changed
     * attendance enormously while changing the budget by a rounding error -
     * which is half a decision. Education is a thing families commit real money
     * to for years because it pays back for decades, and the number has to say
     * that or the trade is not a trade.
     */
    public static final double MAX_BURDEN = .60;

    /* ===================================================================
       THE FOUNDING SCHOOLS (EDU2; FoundingSchools, the endowment)

       The places a city has before it builds a school, sized as the founding
       doctor is: what a town of Healthcare.FOUNDING_CITY people uses, so they
       stay right if the age bands or the endowment ever move. One dial a
       level for a town of today's and one for a town of 1900's, each a share
       read off the year's own figures (docs/queue/EDU2-notes.md has the
       sources). Jerus's "say 50 seats at each step" is about what today's
       come to: 43 on the mean.

       A STUDENT HERE STUDIES FULL TIME (getStudying(): out of the labour
       force), so the college's and the university's dials count the students
       who do and not all who are enrolled. A part-time student works, and
       the four-year institutions' postgraduates are the professional schools'.

       1900 HAS ITS HIGH SCHOOL SINCE EDU3, ONE IN TEN OF ITS TEENS HAVING GONE
       (10.2%, NCES Digest 2022, table 201.20). Until EDU3 the model filled a
       basic stage's seats with whoever was the age (cover()), so a handful of
       seats taught every teen of a village of two hundred, and 1900's town had
       none. A basic stage now teaches the share of its age the year sends
       (SchoolAttendance, read through attendance()), so the seats for 1900's
       10.2% teach a tenth of the teens and the rest learn their trade at work
       or not at all, which is what ArrivalMix.tradeShareAt()'s apprentices are
       (PopulationManager.apprentice() counts those the school taught first).

       NO PROFESSIONAL SCHOOL: a town of twelve hundred has none in either
       year; a doctor there arrived with the licence (worldLicenceShare()).
       =================================================================== */

    /** Of today's elementary children, the share at school: all of them. */
    public static final double FOUNDING_ELEMENTARY = 1;

    /** Of today's middle-school children, the share at school: all of them. */
    public static final double FOUNDING_MIDDLE = 1;

    /** Of today's teens, the share at high school: 95.8%, 16.7 million of the 17.4 million aged 14-17 (NCES Digest 2022, table 201.20, fall 2021). */
    public static final double FOUNDING_HIGH = .958;

    /** Of today's people, the share studying full time at a two-year college: .50%, 1,643,235 of 331.9 million (NCES Digest 2022, table 303.60, fall 2021; 4,682,596 are enrolled). */
    public static final double FOUNDING_COLLEGE = .0050;

    /** Of today's people, the share studying full time for a first degree at a four-year institution: 2.37%, 7,856,529 of 331.9 million (NCES Digest 2022, table 303.60, fall 2021; of 13,977,255 enrolled, 2,909,295 study part time and 3,211,431 are postgraduates). */
    public static final double FOUNDING_UNIVERSITY = .0237;

    /**
     * Of 1900's elementary children, the share at school, seated as today's town seats all of them (FOUNDING_ELEMENTARY): 71.9% of those
     * aged 5-17 were enrolled in the public schools in 1899-1900 (NCES Digest 2007, table 32, and 2022's 201.10), at 248,279 common schools
     * (table 83), over 2019-20's 94.9% (SchoolAttendance.COMMON_TODAY): .758. The series counts the public schools alone, so its ratio to
     * today's is the share at school, as SchoolAttendance reads it (EDU3, REV-EDU3: EDU2's 71.9% itself opened the common school at
     * .949 of those who would go, under the summary's .95, where today's opens at one).
     */
    public static final double FOUNDING_ELEMENTARY_1900 = .719 / SchoolAttendance.COMMON_TODAY * FOUNDING_ELEMENTARY;

    /** Of 1900's children of the middle grades, the share at school: the same, the common school's upper grades teaching them (a junior high of its own came in 1909). */
    public static final double FOUNDING_MIDDLE_1900 = .719 / SchoolAttendance.COMMON_TODAY * FOUNDING_MIDDLE;

    /** Of 1900's teens, the share at high school: 10.2%, 630 thousand of the 6,152 thousand aged 14-17 in 1899-1900 (NCES Digest 2022, table 201.20), taught since a stage teaches the year's share of its age (EDU3, SchoolAttendance). */
    public static final double FOUNDING_HIGH_1900 = .102;

    /** Of 1900's people, the share with a college place in their town: none; the country's 977 colleges were one for 78,000 people (NCES Digest 2007, table 178). */
    public static final double FOUNDING_COLLEGE_1900 = 0;

    /** Of 1900's people, the share with a university place in their town: none, as for a college. */
    public static final double FOUNDING_UNIVERSITY_1900 = 0;

    /** The scientists (UNIV_SCIENCE: engineering and medicine, a half each) of today's founding faculty: two, so that each field has one (a University's 44 for 2,000 places would give the founding's 28 less than one). */
    public static final double FOUNDING_SCIENCE = 2;

    /** The policy staff (UNIV_POLICY: business and law, a half each) of today's founding faculty: two, so that each field has one. */
    public static final double FOUNDING_POLICY = 2;

    /** The scientists of a 1900 town's faculty: two, an experimental farm's (the Dominion's at Indian Head stood by a town of 768 in 1901 under one superintendent; the second est.). */
    public static final double FOUNDING_SCIENCE_1900 = 2;

    /** The policy staff of a 1900 town's faculty: none; no small town then had a school of business or of law. */
    public static final double FOUNDING_POLICY_1900 = 0;

    /** One endowment's founding places at a level; BuildingManager reads it times the endowments the city holds (FW9). */
    static double foundingPlaces(FoundingSchools schools, EducationType type) {
        if (schools == null || type == null || schools == FoundingSchools.NONE) return 0;
        boolean now = schools == FoundingSchools.TODAY;
        double town = Healthcare.FOUNDING_CITY;
        switch (type) {
            case ELEMENTARY: return town * PopulationCohorts.equilibriumShare(AgeBand.CHILD) * ELEMENTARY_SHARE
                                  * (now ? FOUNDING_ELEMENTARY : FOUNDING_ELEMENTARY_1900);
            case MIDDLE:     return town * PopulationCohorts.equilibriumShare(AgeBand.CHILD) * (1 - ELEMENTARY_SHARE)
                                  * (now ? FOUNDING_MIDDLE : FOUNDING_MIDDLE_1900);
            case HIGH:       return town * PopulationCohorts.equilibriumShare(AgeBand.TEEN) * (now ? FOUNDING_HIGH : FOUNDING_HIGH_1900);
            case COLLEGE:    return town * (now ? FOUNDING_COLLEGE : FOUNDING_COLLEGE_1900);
            case UNIVERSITY: return town * (now ? FOUNDING_UNIVERSITY : FOUNDING_UNIVERSITY_1900);
            default:         return 0;   // no town of this size has a professional school
        }
    }

    /** One endowment's founding faculty of a university-band kind. */
    static double foundingStaff(FoundingSchools schools, JobType type) {
        if (schools == null || type == null || schools == FoundingSchools.NONE) return 0;
        boolean now = schools == FoundingSchools.TODAY;
        switch (type) {
            case UNIV_SCIENCE: return now ? FOUNDING_SCIENCE : FOUNDING_SCIENCE_1900;
            case UNIV_POLICY:  return now ? FOUNDING_POLICY : FOUNDING_POLICY_1900;
            default:           return 0;
        }
    }

    /* ===================================================================
       THE CURVE
       =================================================================== */

    /**
     * How hard the pay gap pulls people into a classroom.
     *
     * Above one, so a doubling of the return more than doubles enrolment.
     * Nobody studies for four years to earn what they already earn, and the
     * shape has to say that: at a return of 1.0 this contributes nothing at all.
     */
    public static final double RETURN_ELASTICITY = 1.3;

    /** However good the return, this share of the eligible is the most that go. */
    public static final double MAX_PARTICIPATION = .90;

    /**
     * What fraction of the willing eligible pool starts a course in any month.
     *
     * MEASURED IN, AFTER THE FIRST VERSION EMPTIED A BAND IN ONE MONTH. Without
     * it, enrolment was `eligible x willing` - ninety per cent of every
     * diploma-holder in the city walking into a lecture theatre the month the
     * college opened. The diploma band went from 1,390 people to 28 and stayed
     * there, because adult study was consuming a STOCK at the rate a FLOW
     * should be consumed.
     *
     * A person spends about five years of their working life in a position to
     * consider going back to study, so a sixtieth of them start in any given
     * month. That also makes the school's own capacity the binding constraint
     * in a city large enough to fill it, which is the whole point of building
     * one.
     */
    public static final double ENROLMENT_RATE = 1 / 60.0;

    /**
     * Ages 6-10 out of the CHILD band's 6-13.
     *
     * Elementary and middle school both serve CHILD, so the band has to be
     * split between them or one of the two is always trivially covered. The
     * split is the real one - four years then three.
     */
    public static final double ELEMENTARY_SHARE = 4 / 7.0;

    /* ===================================================================
       STATE
       =================================================================== */

    private final double[] graduates = new double[WageBand.values().length];
    private final double[] licences = new double[JobType.values().length];
    private final double[] coverage = new double[EducationType.values().length];
    private final double[] enrolled = new double[EducationType.values().length];
    /*
     * THE BASIC STAGES' AGES THIS MONTH (EDU3): each stage's heads of its age, and of them the ones who would go at the year's attendance;
     * enrolled[] is who was taught. A month's figures, never saved: NaN until a month has run since the founding or a load, as
     * getNewDiplomas() is. The taught, the unseated and those the year does not send are the age, to the person (getUnseated(),
     * getNotAttending()).
     */
    private final double[] ageHeads = nanOfEachType();
    private final double[] attending = nanOfEachType();

    private static double[] nanOfEachType() {
        double[] a = new double[EducationType.values().length];
        java.util.Arrays.fill(a, Double.NaN);
        return a;
    }

    private double tuitionCollected;
    private double citySubsidyPaid;
    private double payroll;
    private double upkeep;

    /**
     * THE MONTH BY SCHOOL KIND (0.7.6), for the Schools page's row per kind:
     * the tuition collected from each kind's students - tuitionCollected,
     * split by what was taught, added to by the same line in charge() - and
     * what each kind's standing buildings cost the treasury, staffed payroll
     * plus upkeep, which Game hands in after the month (setCostOf) from the
     * same wages and fill the total above was struck at. Flows, and saved
     * with the rest of the month for the reason those were: a freshly loaded
     * city should not show every school costing nothing.
     */
    private final double[] feesOf = new double[EducationType.values().length];
    private final double[] costOf = new double[EducationType.values().length];

    /**
     * Adults who came out of a course this month, every course counted once:
     * the gross flow out of the student body, where graduates[] is the net
     * movement between bands. HouseholdBalance needs the gross figure - a
     * college that takes in as many as it lets out has a student body that
     * never changes size, and the graduates still leave it with their loans.
     * Saved, because the families read it the month after it happens.
     */
    private double finished;

    /**
     * The diplomas the school leavers took this month, gross (0.7.28): the
     * first half of the DIPLOMA movement in graduates[], before the
     * diploma-holders who finished college or university are taken off it
     * (both take diploma-holders, EducationType.requires()) - which is why
     * that movement can read -18 in a month a high school handed out
     * diplomas. Not saved: a month's flow only the Services screen shows, so
     * it is NaN after a load, and before a new city's first month, until a
     * month runs.
     */
    private double diplomasThisMonth = Double.NaN;

    /**
     * Everyone the city has ever put through school, by band.
     *
     * A STOCK, and the only number here that a save has to carry for its own
     * sake - the rest is this month's flow and is rebuilt every month. It earns
     * its place by being the answer to "is the education system working", which
     * a monthly graduation count cannot give: forty a month is either
     * impressive or pitiful depending on how long it has been going.
     */
    private final double[] everGraduated = new double[WageBand.values().length];

    /*
     * THE PIPELINE (2026-09-06).
     *
     * Everybody part way through an adult course, by course and by months
     * left: inFlight[type][k] is the number of students who graduate in k+1
     * months. Until today there was no such thing - `taking` was computed
     * from the seats and the willing pool and handed straight to the band
     * flow, so a medical school licensed doctors THE MONTH IT OPENED and the
     * "twenty-year loop" this class was built for existed only in its
     * comments. The steady-state throughput was right, which is why
     * EducationCheck passed; what was missing was the wait.
     *
     * This is a STOCK, and it is the second thing in this class a save has to
     * carry: seven years of a medical student's life is not recoverable from
     * a closing balance. A format-17 city loads with nobody in flight and
     * the schools fill from empty, which is what they would have done had
     * they been built the month the save was made.
     */
    private final double[][] inFlight = new double[EducationType.values().length][];

    /** Adults currently studying full time, by the band they came FROM. Derived. */
    private final double[] studying = new double[WageBand.values().length];

    {
        for (EducationType type : EducationType.values()) {
            inFlight[type.ordinal()] = type.isAdult() ? new double[type.months()] : new double[0];
        }
    }

    /* ===================================================================
       THE MONTH
       =================================================================== */

    /**
     * Teaches everybody who can, will, and can afford to go.
     *
     * @param places        staffed capacity per EducationType - staffed, because
     *                      a school with no teachers teaches nobody, exactly as
     *                      a hospital with no doctors treats nobody
     * @param staffedPayroll what the city owes the schools' staff this month
     * @param schoolUpkeep   and their buildings' upkeep
     */
    public void advanceMonth(double[] places, PopulationCohorts pyramid,
                             PopulationManager people, LabourMarket market,
                             double staffedPayroll, double schoolUpkeep) {
        advanceMonth(places, pyramid, people, market, staffedPayroll, schoolUpkeep, 0);
    }

    /**
     * @param attrition the share of adults who left the city or died this
     *                  month, so the students in flight thin at the same rate
     *                  as the workforce they came from
     */
    public void advanceMonth(double[] places, PopulationCohorts pyramid,
                             PopulationManager people, LabourMarket market,
                             double staffedPayroll, double schoolUpkeep,
                             double attrition) {

        if (pyramid != null) setStudyStages(pyramid);

        java.util.Arrays.fill(graduates, 0);
        java.util.Arrays.fill(licences, 0);
        finished = 0;
        diplomasThisMonth = 0;
        java.util.Arrays.fill(enrolled, 0);
        java.util.Arrays.fill(ageHeads, Double.NaN);
        java.util.Arrays.fill(attending, Double.NaN);
        tuitionCollected = 0;
        citySubsidyPaid = 0;
        java.util.Arrays.fill(feesOf, 0);
        java.util.Arrays.fill(costOf, 0);
        payroll = Math.max(0, staffedPayroll);
        upkeep = Math.max(0, schoolUpkeep);

        /*
         * The pipeline moves before anything is measured: this month's
         * graduates leave it, everyone else is a month closer, and a share of
         * them died or moved away. Done even when there are no schools - a
         * city can demolish its university with four cohorts inside it, and
         * they still graduate; the building was the seats, not the students.
         */
        double keep = 1 - Math.max(0, Math.min(1, attrition));
        for (EducationType type : EducationType.values()) {
            if (!type.isAdult()) continue;
            double[] queue = inFlight[type.ordinal()];
            double finishing = queue.length > 0 ? queue[0] * keep : 0;
            for (int k = 0; k + 1 < queue.length; k++) queue[k] = queue[k + 1] * keep;
            if (queue.length > 0) queue[queue.length - 1] = 0;
            if (finishing <= 0) continue;
            // Counted by the rule refreshStudying() counts the body by.
            if (type.requires() != null) finished += finishing;
            if (type.isProfessional()) {
                licences[type.licenses().ordinal()] += finishing;
            } else if (type.produces() != null) {
                graduates[type.produces().ordinal()] += finishing;
                if (type.requires() != null) graduates[type.requires().ordinal()] -= finishing;
            }
        }

        if (places == null || pyramid == null || people == null) {
            refreshStudying();
            return;
        }

        /* ------------------------- the basic ladder ------------------------- */
        double children = pyramid.get(AgeBand.CHILD);
        double teens = pyramid.get(AgeBand.TEEN);

        /*
         * WHO WOULD GO (EDU3): each stage's age times the year's attendance, and the seats are struck on them. One in a city founded the
         * default way, so every figure below is the one it always was, to the bit (a figure times 1.0 is itself).
         */
        for (EducationType type : EducationType.values()) {
            if (!type.isBasic()) continue;
            ageHeads[type.ordinal()] = ageOfStage(type, children, teens);
            attending[type.ordinal()] = ageHeads[type.ordinal()] * attendance(type);
        }
        double attendHigh = attendance(EducationType.HIGH);

        coverage[EducationType.ELEMENTARY.ordinal()] =
                cover(places[EducationType.ELEMENTARY.ordinal()], attending[EducationType.ELEMENTARY.ordinal()]);
        coverage[EducationType.MIDDLE.ordinal()] =
                cover(places[EducationType.MIDDLE.ordinal()], attending[EducationType.MIDDLE.ordinal()]);
        coverage[EducationType.HIGH.ordinal()] =
                cover(places[EducationType.HIGH.ordinal()], attending[EducationType.HIGH.ordinal()]);

        /*
         * THE MINIMUM, not the average and not the product.
         *
         * The average would let a city paper over a missing high school with
         * spare primary places, which is the one thing a pipeline cannot do.
         * The product is arguably truer - each stage loses people - but three
         * coverages of 80% would then yield 51%, which reads as broken rather
         * than as attrition. The bottleneck is both the honest answer and the
         * one a player can act on, because it names a building.
         */
        double basic = Math.min(coverage[EducationType.ELEMENTARY.ordinal()],
                Math.min(coverage[EducationType.MIDDLE.ordinal()],
                         coverage[EducationType.HIGH.ordinal()]));

        /*
         * Teens age out at a steady rate, and the ones who were in school leave
         * with a diploma. No cohort tracking: the pyramid already knows how many
         * teens there are and how long they stay, and a second copy of that
         * clock in here is a second thing to keep in step with it.
         */
        double newDiplomas = diplomas(teens, attendHigh * basic, affordability(EducationType.HIGH, market, WageBand.NONE));
        diplomasThisMonth = newDiplomas;

        /*
         * A NET FLOW, not a count of graduates.
         *
         * Somebody who finishes a degree LEAVES the band they were in - the
         * city gains a graduate and loses a diploma-holder, it does not gain
         * both. Emitting the movement as +1 at the destination and -1 at the
         * source means PopulationManager can apply it without knowing anything
         * about who trains whom, and there is no second copy of the ladder to
         * keep in step with EducationType.requires().
         *
         * A school leaver's source is NONE, which PopulationManager does not
         * store at all - the unskilled band is whatever is left of the
         * workforce - so that entry is written and harmlessly ignored.
         */
        graduates[WageBand.DIPLOMA.ordinal()] += newDiplomas;
        graduates[WageBand.NONE.ordinal()] -= newDiplomas;
        /*
         * Recorded as well as charged. The first version billed the two junior
         * stages and never wrote down how many were in them, so the People
         * screen showed an elementary school with a hundred per cent coverage
         * and nobody in it - which reads as a bug in the schools rather than a
         * bug in the reporting, and is the harder of the two to find.
         */
        enrolled[EducationType.ELEMENTARY.ordinal()] = Math.min(
                places[EducationType.ELEMENTARY.ordinal()], attending[EducationType.ELEMENTARY.ordinal()]);
        enrolled[EducationType.MIDDLE.ordinal()] = Math.min(
                places[EducationType.MIDDLE.ordinal()], attending[EducationType.MIDDLE.ordinal()]);
        enrolled[EducationType.HIGH.ordinal()] =
                Math.min(places[EducationType.HIGH.ordinal()], attending[EducationType.HIGH.ordinal()] * basic);

        charge(EducationType.ELEMENTARY, enrolled[EducationType.ELEMENTARY.ordinal()]);
        charge(EducationType.MIDDLE, enrolled[EducationType.MIDDLE.ordinal()]);
        charge(EducationType.HIGH, enrolled[EducationType.HIGH.ordinal()]);

        /* ------------------------- adult study ------------------------- */
        double[] workforceByBand = people.workforceByBand();

        study(EducationType.COLLEGE, places, workforceByBand, market, people);
        study(EducationType.UNIVERSITY, places, workforceByBand, market, people);

        for (EducationType type : EducationType.values()) {
            if (type.isProfessional()) study(type, places, workforceByBand, market, people);
        }

        // The running total counts people GAINED at each level, so the negative
        // half of the flow is not a graduation and does not belong in it.
        for (int b = 0; b < graduates.length; b++) {
            if (graduates[b] > 0) everGraduated[b] += graduates[b];
        }

        refreshStudying();
    }

    /** The school leavers' diplomas a month: the teens ageing out, at the share of them the ladder taught (the year's attendance times its coverage since EDU3), who could afford the high school's fees. */
    static double diplomas(double teens, double basic, double afford) {
        double leavingSchool = teens / (double) AgeBand.TEEN.spanMonths();
        return leavingSchool * basic * afford;
    }

    /**
     * The diplomas a month the high schools hand out at the ladder's saved
     * coverage (0.7.51): advanceMonth()'s arithmetic (diplomas()) on these
     * teens and these wages - on saved state, where getNewDiplomas() is this
     * month's flow and NaN after a load. The build advice reads it as the
     * feeder of a college or a university (CityNeeds.feederOver()).
     */
    public double schoolLeavers(PopulationCohorts pyramid, LabourMarket market) {
        if (pyramid == null) return 0;
        return diplomas(pyramid.get(AgeBand.TEEN), attendance(EducationType.HIGH) * basicCoverage(), affordability(EducationType.HIGH, market, WageBand.NONE));
    }

    /** Recounts who is in a lecture theatre, by the band they came from. */
    private void refreshStudying() {
        java.util.Arrays.fill(studying, 0);
        for (EducationType type : EducationType.values()) {
            if (!type.isAdult() || type.requires() == null) continue;
            studying[type.requires().ordinal()] += studentBody(type);
        }
    }

    /** Everybody part way through this course. */
    public double studentBody(EducationType type) {
        double total = 0;
        for (double cohort : inFlight[type.ordinal()]) total += cohort;
        return total;
    }

    /**
     * Adults out of the labour supply this month because they are studying,
     * by the band they hold NOW (the one they enrolled from). Jerus's call:
     * full-time students do not work. PopulationManager subtracts these from
     * the band's supply, so a city that sends four hundred diploma-holders to
     * college is four hundred workers short for two years - a real cost, and
     * the reason the wait is felt rather than merely recorded.
     */
    public double[] getStudying() { return studying; }

    /**
     * One course, for adults who already have what it asks for.
     *
     * The three gates in order: how many seats turn over, how many people are
     * eligible, and what share of those both want it and can pay. Whichever is
     * smallest is the answer, which is what makes a school in the wrong city
     * simply idle rather than broken.
     */
    private void study(EducationType type, double[] places, double[] workforceByBand,
                       LabourMarket market, PopulationManager people) {

        int i = type.ordinal();
        double seats = places[i];
        if (seats <= 0) return;

        WageBand needs = type.requires();
        double eligible = needs == null ? 0 : workforceByBand[needs.ordinal()];

        /*
         * ALREADY LICENSED PEOPLE DO NOT GO BACK. A professional school's pool
         * is graduates who do not already hold that licence - otherwise a city
         * with a medical school would keep re-teaching the same doctors and the
         * count would run away from the workforce that contains them.
         */
        if (type.isProfessional()) {
            eligible = Math.max(0, eligible - people.getLicensed(type.licenses()));
        }

        double willing = participation(type, market, needs);

        /*
         * TWO DIFFERENT NUMBERS, and conflating them was the first version's
         * bug. `taking` is a FLOW - people finishing this month - and it is
         * capped by how fast the seats turn over. `studentBody` is a STOCK -
         * everybody currently part way through - and it is what tuition is
         * charged on and what the seats are actually occupied by.
         *
         * They differ by the length of the course, which is exactly the lag
         * this whole mechanic is about: a four-year degree means four cohorts
         * are in the building for every one that leaves it.
         */
        /*
         * The intake: whoever wants to and can, up to the seats the school has
         * FREE. The seats are occupied by the students already in flight, so a
         * full school admits only as many as graduate this month - which is
         * places over course length, the steady-state throughput the first
         * version computed directly and handed out the same month.
         *
         * Nobody graduates here. They join the back of the queue and come out
         * of the front of it type.months() from now, in advanceMonth().
         */
        double[] queue = inFlight[i];
        double occupied = studentBody(type);
        double free = Math.max(0, seats - occupied);
        double intake = Math.min(free, eligible * willing * ENROLMENT_RATE);
        if (intake > 0 && queue.length > 0) {
            queue[queue.length - 1] += intake;
        }

        double body = studentBody(type);
        enrolled[i] = body;
        coverage[i] = cover(seats, Math.max(eligible, 1));
        charge(type, body);
    }

    /**
     * What share of the eligible actually enrol: the return, times the money.
     *
     * Multiplied rather than averaged, because either one being zero is a
     * complete answer on its own. A degree that pays no more than the job you
     * have is not worth doing at any price, and a degree you cannot pay for is
     * not worth doing at any salary.
     */
    private double participation(EducationType type, LabourMarket market, WageBand from) {
        return MAX_PARTICIPATION
                * returnOn(type, market, from)
                * affordability(type, market, from);
    }

    /**
     * How much better off somebody is for having done it.
     *
     * Read off LIVE wages after the course's cost, so a city short of engineers is a city whose
     * people are choosing engineering - the labour market's scarcity signal
     * arriving in the classroom without anything having to connect them
     * deliberately. At parity it returns zero: nobody studies for four years to
     * stand still.
     */
    private double returnOn(EducationType type, LabourMarket market, WageBand from) {
        if (market == null || from == null) return .5;
        if (!type.isAdult()) return .5; // The basic ladder's coverage/affordability rule is unchanged.
        if (studyStages == null) return studyReturn(type, market, AdultStage.YOUNG);
        double adults = studyStages.get(AgeBand.ADULT);
        if (adults <= 0) return 0;
        double willing = 0;
        // HS2 has no skill-by-stage inventory: FamilyModel also splits bands pro rata.
        // Average the decisions, not the wages: the participation curve is nonlinear.
        for (AdultStage stage : AdultStage.values()) {
            willing += studyStages.get(stage) / adults * studyReturn(type, market, stage);
        }
        return willing;
    }

    /** The best-paid job in a band, which is what a student is aiming at. */
    private double bandWage(LabourMarket market, WageBand band) {
        if (band == null) return 0;
        double best = 0;
        for (JobType job : JobType.values()) {
            if (WageBand.of(job) == band) best = Math.max(best, market.getWage(job));
        }
        return best;
    }

    /**
     * What share of people could pay the un-subsidised part out of a month's pay.
     *
     * Falls linearly from everybody at no burden to nobody at MAX_BURDEN. This
     * is the poverty trap, stated: an unskilled worker earning the minimum wage
     * cannot fund a university place out of it, so a city whose workforce is all
     * unskilled produces no graduates however many universities it builds - and
     * the way out is the subsidy dial, or higher wages, or both.
     */
    private double affordability(EducationType type, LabourMarket market, WageBand from) {
        double outOfPocket = feeFor(type) * (1 - tuitionSubsidy);
        if (outOfPocket <= 0) return 1;

        double wage = market == null || from == null
                ? fallbackWage
                : Math.max(bandWage(market, from), minAffordabilityWage);

        double burden = outOfPocket / wage;
        return clamp(1 - burden / MAX_BURDEN);
    }

    /** Bills the month's tuition, split between the household and the treasury. */
    private void charge(EducationType type, double students) {
        double fee = feeFor(type) * Math.max(0, students);
        citySubsidyPaid += fee * tuitionSubsidy;
        tuitionCollected += fee * (1 - tuitionSubsidy);
        feesOf[type.ordinal()] += fee * (1 - tuitionSubsidy);
    }

    private static double cover(double have, double need) {
        if (need <= 0) return have > 0 ? 1 : 0;
        return clamp(have / need);
    }

    private static double clamp(double v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    /* ===================================================================
       READING
       =================================================================== */

    /**
     * The month's movement between bands: positive where people arrived,
     * negative where they left. See advanceMonth - it is a flow, not a count.
     */
    public double[] getGraduates() { return graduates; }

    /**
     * People who gained a qualification this month, at every level (A6,
     * 0.7.46): the positive half of getGraduates(), the sum everGraduated
     * accrues. The movement itself nets to nothing - every +1 at a band has
     * its -1 at the band left - so History, which recorded its sum, recorded
     * nothing but rounding. Pure.
     */
    public double gainedThisMonth() {
        double gained = 0;
        for (double moved : graduates) gained += Math.max(0, moved);
        return gained;
    }

    /** People who became able to hold a gated job this month. */
    public double[] getLicences() { return licences; }

    /** The school leavers' diplomas this month, gross (0.7.28) - see diplomasThisMonth; NaN until a month has run since the founding or a load. */
    public double getNewDiplomas() { return diplomasThisMonth; }

    public double getCoverage(EducationType type) { return coverage[type.ordinal()]; }
    public double getEnrolled(EducationType type) { return enrolled[type.ordinal()]; }

    /** Everyone enrolled, every course together (UX23: Policy › Promises' students row reads it, so no screen sums the courses itself). Read-only. */
    public double getTotalEnrolled() {
        double n = 0;
        for (EducationType type : EducationType.values()) if (type != EducationType.NONE) n += enrolled[type.ordinal()];
        return n;
    }

    /* ----- the basic stages' ages (EDU3): this month's, NaN until a month has run since the founding or a load ----- */

    /** A basic stage's heads of its age this month: the elementary years' share of the children, the middle years', or the teens. */
    public double getAgeHeads(EducationType type) { return type.isBasic() ? ageHeads[type.ordinal()] : 0; }

    /** ...of them, the ones the year sends: the age times attendance(). */
    public double getAttending(EducationType type) { return type.isBasic() ? attending[type.ordinal()] : 0; }

    /** ...of the ones the year sends, those with no seat (the high school's include those an earlier stage's seats held back). */
    public double getUnseated(EducationType type) { return type.isBasic() ? attending[type.ordinal()] - enrolled[type.ordinal()] : 0; }

    /** ...and those the year does not send: the age less the ones who would go. Taught, unseated and these are the age. */
    public double getNotAttending(EducationType type) { return type.isBasic() ? ageHeads[type.ordinal()] - attending[type.ordinal()] : 0; }

    /** The heads of a basic stage's age in this pyramid, as advanceMonth() splits the children: the one split, so BuildAdvice and the month cannot disagree. */
    static double ageOfStage(EducationType type, double children, double teens) {
        return switch (type) {
            case ELEMENTARY -> children * ELEMENTARY_SHARE;
            case MIDDLE -> children * (1 - ELEMENTARY_SHARE);
            case HIGH -> teens;
            default -> 0;
        };
    }

    /** The heads a basic stage would seat in this pyramid at this month's attendance (EDU3): what the build advice sizes a school for. */
    public double basicNeed(EducationType type, PopulationCohorts pyramid) {
        if (pyramid == null || type == null || !type.isBasic()) return 0;
        return ageOfStage(type, pyramid.get(AgeBand.CHILD), pyramid.get(AgeBand.TEEN)) * attendance(type);
    }
    public double getTuitionSubsidy() { return tuitionSubsidy; }

    public void setTuitionSubsidy(double value) {
        double was = tuitionSubsidy;
        tuitionSubsidy = value < 0 ? 0 : (value > 1 ? 1 : value);
        if (DecisionLog.moved(was, tuitionSubsidy)) {
            decided(DecisionLog.PROMISE, "City's share of tuition to " + DecisionLog.pct(tuitionSubsidy));
        }
    }

    /**
     * What leaves the treasury: staff and buildings. Nothing else.
     *
     * THE SUBSIDY IS NOT A COST. It used to be added here, and that was two
     * mistakes wearing one line. The schools ARE the city, so the "subsidy" is
     * the city declining to bill itself - forgone revenue, not a second cheque
     * - and adding it made getNetCost() read
     *
     *     payroll + upkeep + s*fee - (1-s)*fee
     *
     * where the honest reading is payroll + upkeep - (1-s)*fee. On Jerus's slot
     * 7 that was $17.4M against a true $14.2M, every month, growing with the
     * dial. Healthcare next door has always had the right shape
     * (Healthcare.getGrossCost() is payroll + upkeep) and the two are meant to
     * be read side by side.
     *
     * The second mistake was that the money MOVED. getExpenses() debits this
     * figure from the treasury and nobody was ever credited the subsidy -
     * households pay tuition net of it and are handed nothing back. MoneyAudit
     * could not see it because households sit outside its pool, so a dollar a
     * month left the city and landed nowhere for as long as the line existed.
     * That is the same shape as the deposit-interest leak: conservation and
     * correct attribution are different questions, and only one of them had a
     * harness.
     *
     * The dial still does its work - a higher subsidy means less tuition
     * collected, so the city recovers less of the same cost - and
     * citySubsidyPaid is still measured and still on screen, as what the city
     * forgave rather than what it spent.
     */
    public double getGrossCost() { return payroll + upkeep; }
    public double getPayroll()   { return payroll; }
    public double getUpkeep()    { return upkeep; }

    /** Fees the city waived. Reported, not charged - see getGrossCost(). */
    public double getSubsidy()   { return citySubsidyPaid; }

    /** ...and what comes back from the households. */
    public double getFees()      { return tuitionCollected; }
    public double getNetCost()   { return getGrossCost() - tuitionCollected; }

    public double getCostRecovery() {
        double gross = getGrossCost();
        return gross > 0 ? tuitionCollected / gross : 0;
    }

    /**
     * What one kind's standing buildings cost the treasury this month:
     * staffed payroll plus upkeep (0.7.6). Across the nine kinds it adds up
     * to getGrossCost(), which is struck by category rather than by kind -
     * so to the cent, not to the bit. See setCostOf().
     */
    public double getCostOf(EducationType type) { return type == null ? 0 : costOf[type.ordinal()]; }

    /** The tuition households paid for one kind this month (0.7.6); across the kinds, getFees(). */
    public double getFeesOf(EducationType type) { return type == null ? 0 : feesOf[type.ordinal()]; }

    /**
     * Hands in one kind's cost for the month: its staffed payroll plus its
     * upkeep, off BuildingManager.getSchoolPayroll() and getSchoolUpkeep().
     * Game calls it after advanceMonth(), which clears the nine, with the
     * wages and fill the month's total was struck at. The screen reads it;
     * nothing is charged from it - the treasury pays getGrossCost().
     */
    public void setCostOf(EducationType type, double payroll, double upkeep) {
        if (type == null) return;
        costOf[type.ordinal()] = Math.max(0, payroll) + Math.max(0, upkeep);
    }

    /**
     * What this month's students would be billed at another set of scales,
     * before the subsidy (0.7.6): each kind's enrolled at the founding fee in
     * today's money times the scale asked for it. At today's scales it is
     * what was billed - getSubsidy() plus getFees() - so the Schools page can
     * re-strike the month at a staged price, kind by kind, from the model's
     * own counts.
     */
    public double billedAt(java.util.function.ToDoubleFunction<EducationType> scaleOf) {
        double total = 0;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            total += tuition[type.ordinal()] * scaleOf.applyAsDouble(type) * Math.max(0, enrolled[type.ordinal()]);
        }
        return total;
    }

    public double[] getEverGraduated() { return everGraduated; }

    /** Adults who finished a course this month - the gross flow out of getStudying(). */
    public double getFinished() { return finished; }

    /* ===================================================================
       WHAT THE SCREEN NEEDS TO EXPLAIN AN EMPTY SCHOOL

       READ-ONLY, AND NOTHING BELOW CHANGES A THING. Every one of these is a
       pure function of state this class already holds, exposed because the
       Services screen has to answer "the university is built and empty - why",
       and the answer is one of three gates: no seats, nobody eligible, or
       nobody willing. Recomputing them in the UI would be a second copy of the
       enrolment rule that could quietly disagree with this one.
       =================================================================== */

    /** Everybody part way through this course, cohort by cohort, nearest first. */
    public double[] cohortsInFlight(EducationType type) {
        return inFlight[type.ordinal()].clone();
    }

    /** What a household actually pays for a seat, after the subsidy. */
    public double outOfPocket(EducationType type) {
        return feeFor(type) * (1 - tuitionSubsidy);
    }

    /** How much better off somebody is for doing it - 0 means not worth it. */
    public double studyReturn(EducationType type, LabourMarket market) {
        return returnOn(type, market, type.requires());
    }

    /** One stage's after-cost gain through the original return curve, with the original cap. */
    public double studyReturn(EducationType type, LabourMarket market, AdultStage stage) {
        double gain = schoolingLadder(market, stage).gain(type);
        return gain <= 0 ? 0 : Math.min(1, Math.pow(gain, RETURN_ELASTICITY));
    }

    /** What share of the eligible could pay the un-subsidised part. */
    public double studyAffordability(EducationType type, LabourMarket market) {
        return affordability(type, market, type.requires());
    }

    /** The two above, multiplied and capped: who actually enrols. */
    public double willingShare(EducationType type, LabourMarket market) {
        return participation(type, market, type.requires());
    }

    /**
     * The pool this course draws on, before anything else is applied.
     *
     * The same subtraction study() makes: a professional school does not
     * re-teach people who already hold its licence.
     */
    public double eligibleFor(EducationType type, PopulationManager people) {
        WageBand needs = type.requires();
        if (needs == null || people == null) return 0;
        double eligible = people.workforceByBand()[needs.ordinal()];
        if (type.isProfessional()) {
            eligible = Math.max(0, eligible - people.getLicensed(type.licenses()));
        }
        return eligible;
    }

    /**
     * Which stage of the basic ladder is holding the rest up.
     *
     * The whole reason coverage is a minimum rather than an average: the answer
     * to "why is my diploma rate low" is a building, and this names it.
     */
    public EducationType basicBottleneck() {
        EducationType worst = EducationType.ELEMENTARY;
        for (EducationType type : EducationType.values()) {
            if (!type.isBasic()) continue;
            if (coverage[type.ordinal()] < coverage[worst.ordinal()]) worst = type;
        }
        return worst;
    }

    public double basicCoverage() {
        return coverage[basicBottleneck().ordinal()];
    }

    /* ===================================================================
       SAVE AND RESTORE

       Only the running total and the dial. Everything else here is this
       month's flow and is rebuilt from the buildings and the pyramid on the
       first month back - which is the test for what belongs in a save, and
       most of this class fails it.
       =================================================================== */

    public double[] getState() {
        int size = everGraduated.length + 1;
        for (double[] queue : inFlight) size += queue.length;
        size += MONTH_FIELDS + coverage.length + enrolled.length + 1;
        size += costOf.length + feesOf.length;
        double[] out = new double[size];
        int i = 0;
        out[i++] = tuitionSubsidy;
        for (double v : everGraduated) out[i++] = v;
        // Then every cohort in flight, course by course in enum order, each
        // course's queue in full - so a change to any course length changes
        // the array's length and the restore below refuses it whole.
        for (double[] queue : inFlight) for (double v : queue) out[i++] = v;
        /*
         * ...AND THE MONTH ITSELF, appended 2026-09-09.
         *
         * The class comment above says this is all flow and is rebuilt on the
         * first month back, and that is true - but "the first month back" is one
         * press of Next Month away, and until then a freshly loaded city showed
         * a fully staffed elementary school with nobody in it, 0% covered and a
         * bill of nothing. Finding #13 in claude/simulation-findings.md, filed
         * as "defensible design, bad first impression". Six doubles and two
         * short arrays is a cheap way to stop the screen lying, and it is the
         * same call the sector statements and the residents' statement both
         * made after being caught the same way.
         */
        out[i++] = payroll;
        out[i++] = upkeep;
        out[i++] = citySubsidyPaid;
        out[i++] = tuitionCollected;
        for (double v : coverage) out[i++] = v;
        for (double v : enrolled) out[i++] = v;
        // ...and who finished, appended 2026-09-11: the students' loans leave
        // with them the month after. See HouseholdBalance.setGraduates().
        out[i++] = finished;
        // ...and the month by school kind, appended 0.7.6: what each kind
        // cost and what its students paid, for the Schools page's rows.
        for (double v : costOf) out[i++] = v;
        for (double v : feesOf) out[i++] = v;
        return out;
    }

    /** Scalars appended to the state array on 2026-09-09. See getState(). */
    private static final int MONTH_FIELDS = 4;

    /**
     * Refused whole on a length mismatch, never padded. The usual rule - with
     * one exception: the format-17 shape (the dial and the totals, nobody in
     * flight) is accepted and the schools start empty, because that is what
     * those cities looked like before the pipeline existed.
     */
    public void restore(double[] saved) {
        for (double[] queue : inFlight) java.util.Arrays.fill(queue, 0);
        java.util.Arrays.fill(studying, 0);

        payroll = 0; upkeep = 0; citySubsidyPaid = 0; tuitionCollected = 0;
        finished = 0;
        diplomasThisMonth = Double.NaN;
        java.util.Arrays.fill(ageHeads, Double.NaN);
        java.util.Arrays.fill(attending, Double.NaN);
        java.util.Arrays.fill(coverage, 0);
        java.util.Arrays.fill(enrolled, 0);
        java.util.Arrays.fill(costOf, 0);
        java.util.Arrays.fill(feesOf, 0);

        int shortForm = everGraduated.length + 1;
        int fullForm = shortForm;
        for (double[] queue : inFlight) fullForm += queue.length;
        int withMonth = fullForm + MONTH_FIELDS + coverage.length + enrolled.length;
        int withFinished = withMonth + 1;
        int withKinds = withFinished + costOf.length + feesOf.length;

        if (saved == null || (saved.length != shortForm && saved.length != fullForm
                && saved.length != withMonth && saved.length != withFinished
                && saved.length != withKinds)) {
            tuitionSubsidy = DEFAULT_SUBSIDY;
            java.util.Arrays.fill(everGraduated, 0);
            return;
        }
        int i = 0;
        setTuitionSubsidy(saved[i++]);
        for (int b = 0; b < everGraduated.length; b++) everGraduated[b] = saved[i++];
        if (saved.length >= fullForm) {
            for (double[] queue : inFlight) for (int k = 0; k < queue.length; k++) queue[k] = saved[i++];
        }
        if (saved.length >= withMonth) {
            payroll = saved[i++];
            upkeep = saved[i++];
            citySubsidyPaid = saved[i++];
            tuitionCollected = saved[i++];
            for (int k = 0; k < coverage.length; k++) coverage[k] = saved[i++];
            for (int k = 0; k < enrolled.length; k++) enrolled[k] = saved[i++];
        }
        if (saved.length >= withFinished) finished = Math.max(0, saved[i++]);
        // A save from before 0.7.6 has no month by kind, and the rows read
        // nothing until a month has been played - the totals above are whole.
        if (saved.length == withKinds) {
            for (int k = 0; k < costOf.length; k++) costOf[k] = saved[i++];
            for (int k = 0; k < feesOf.length; k++) feesOf[k] = saved[i++];
        }
        refreshStudying();
    }

    /** Tuition and this month's bill, in the new unit. The subsidy is a share. */
    public void redenominate(double scale) {
        minAffordabilityWage *= scale;
        fallbackWage *= scale;
        tuitionCollected *= scale;
        citySubsidyPaid  *= scale;
        payroll *= scale;
        upkeep  *= scale;
        for (int k = 0; k < costOf.length; k++) costOf[k] *= scale;
        for (int k = 0; k < feesOf.length; k++) feesOf[k] *= scale;
        // ...and the price list itself. See the note on the tuition table.
        for (int i = 0; i < tuition.length; i++) tuition[i] *= scale;
    }

}
