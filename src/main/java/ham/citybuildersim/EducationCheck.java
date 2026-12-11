package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Verifies the schools: who gets taught, who is allowed to practise, and what
 * it costs. Not part of the game.
 *
 * WHY THIS EXISTS
 *
 * Education is the longest feedback loop in the game - a medical school built
 * today is doctors in the 2040s - and a loop that long is one nobody can debug
 * by playing. Every failure mode here looks like patience:
 *
 * 1. A SCHOOL THAT TEACHES NOBODY looks exactly like a school whose graduates
 *    have not arrived yet. The first version of this feature had a medical
 *    school that enrolled zero students for three hundred and sixty months
 *    while costing $78M, because the return on the course was computed against
 *    the doctor's own wage and therefore came out at exactly 1.00.
 *
 * 2. A SCHOOL THAT TEACHES TOO FAST empties the band it draws from. The first
 *    version took ninety per cent of every diploma-holder in the city the month
 *    the college opened; the diploma band went from 1,390 people to 28 and
 *    never recovered, because a STOCK was being consumed at the rate a FLOW
 *    should be.
 *
 * 3. A LICENCE THAT LEAKS staffs posts out of nothing, which is the
 *    220-doctors bug in a new hat.
 *
 * 4. A GRANT STRUCK ON THE WRONG THING looks like a grant (2026-09-21). Four
 *    bases share one rule, and the default one - a fixed amount kept up with
 *    the price index since 0.7.19, a share of the unskilled wage until then -
 *    has to be its own bill to the bit and, at founding prices, the old
 *    default's; a share of the surplus has to read the surplus the bridge
 *    shows and nothing in a deficit, and a share of tuition has to follow
 *    the price - each of them a number that would look plausible wrong.
 *
 * 5. INTEREST THAT LANDS NOWHERE, OR TWICE. The loan's rate is money out of
 *    a graduate's wages and into the treasury; it has to be a revenue line
 *    once, the principal has to stay the journal's, a student and a prisoner
 *    have to be charged nothing, and at a zero rate the arithmetic has to be
 *    bit for bit the interest-free loan it was.
 *
 * 6. A PRICE THAT ONE READER MISSES. The tuition scale reaches the fee, the
 *    household's share, the burden, the treasury's revenue and what it
 *    forgave; a reader that took the founding fee would charge one price
 *    and record another, and the identity between them is the check.
 *
 * 7. A PRICE PER SCHOOL THAT A LOAD PUTS BACK TOGETHER (0.7.6). The scale is
 *    nine, one per kind; one kind's move has to reach that kind's fee and no
 *    other's, the every-school setter has to move all nine, an old array has
 *    to read nine equal scales, and the load path must tell the schools the
 *    nine and not the one - the income rate did that to the three bases
 *    until 0.7.4. And the Schools page's row per kind has to add up to the
 *    totals it sits under.
 *
 * FS16: the first sections cause their premises. Their towns (townBuilt()) are six months old with their bands set (skillsSet()) and
 * their students seeded part way through a course (finishing()); the sections on a lived city (a licence belongs to a person, through a save, the
 * city's books) are identities whose breadth is the played state. The price, the wait, the report card, the grant, the loan and the price of a place do the same: one
 * town fed the one lever (subsidy, a pool set wide, students seeded with seeded(), the basket based and the level set, a hand-fed poor town)
 * and the month or the course stepped by hand, where they were cities played hundreds of months. HT1-H causes the qualification queue on
 * two hand-fed markets with the same posts and college holders, moving only the surplus workers from below college to above it.
 */
public class EducationCheck {

    static int fails = 0;
    static final PrintStream OUT = System.out;
    static final PrintStream QUIET = new PrintStream(new OutputStream() {
        @Override public void write(int b) { }
    });

    static void quietly(Runnable work) {
        System.setOut(QUIET);
        try { work.run(); } finally { System.setOut(OUT); }
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-64s %s%n", label, ok ? "OK" : "FAIL");
    }

    static BuildingsTemplate t(Game g, String name) {
        for (BuildingsTemplate b : g.getBuildingManager().getTemplates()) {
            if (b.getName().equals(name)) return b;
        }
        throw new IllegalStateException("no template " + name);
    }

    static void build(Game g, String name, int n) { g.buildStack(t(g, name), n, true); }

    /** A funded city with room, so the thing under test is never money or land. */
    static Game city(GameFiles files) {
        Game g = new Game(files == null ? GameFiles.scratch("educheck") : files);
        g.newGame();
        // THE SCHOOLS ARE THE ONES IT BUILDS (EDU2): what a town without one is like, and what each adds to it. The founding's are FoundingSchoolsCheck's.
        g.getBuildingManager().setFoundingSchools(FoundingSchools.NONE);
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): this harness is about the grant, the loans and the fees, and until OP1 on history's
        // dates the grant was shut and the treasury lent nothing until student aid opened (1939). Since OP1 every lever is open from the
        // founding, and the defaults are put back before a month.
        g.getEconomyManager().getTaxPolicy().reset();
        g.getGovernmentInvestor().spend(-900_000_000 * PriceLevel.FACTOR);
        /*
         * FOUR HUNDRED MILLION, NOT FOUR BILLION, since 2026-09-07.
         *
         * This line meant "give it so much land that land never blocks
         * anything", and four billion square feet certainly does that. What
         * nobody checked is that LandMarket prices the ground off how much the
         * city has ANNEXED - 0.8% dearer per hundred-thousand-square-foot block
         * owned - so this grant alone multiplied the city's land price by 321
         * and left it there for three hundred months.
         *
         * That was invisible while nothing downstream cared, and stopped being
         * invisible the day rent got a cost floor: the marginal home was
         * suddenly 70% land, rent came out at $0.77 against a $0.91 wage, and
         * households in a city with a SURPLUS of homes were paying 182% of
         * take-home in rent. None of that was the rent model. All of it was
         * this line.
         *
         * Every other fixture in the suite grants between 12 and 400 million.
         * This is 400 million, which is still fifty times what the fixture
         * builds on, and it is now in the same world as everything else.
         *
         * (The underlying quirk is real and is NOT fixed here: annexing land
         * raises its price without bound, so a player who buys the map makes
         * their own housing unaffordable. That is arguably correct and is
         * certainly unbounded. Filed, not fixed.)
         */
        g.getLandManager().setOwnedSqFt(
                g.getLandManager().getOwnedSqFt() + 400_000_000L);
        build(g, "Low-Rise Apartments", 120);
        build(g, "General Hospital", 3);
        build(g, "Small Grocery Store", 14);
        build(g, "Coal Power Plant", 4);
        build(g, "Water Treatment Plant", 4);
        build(g, "Paved Road", 60);
        build(g, "Construction Depot", 6);
        return g;
    }

    /**
     * GW1: the businesses hold, in sections 1 and 2's cities, whose subject is who can practise medicine and not what the
     * businesses build. The staffing gate counts the workers migration would bring (Migration.drawFor()), so the businesses order
     * sooner and the bare city grew to 87,053 people at month 360 (the merge base's 40,781), its doctors arriving with the
     * arrivals at the world's share: at the month its graduates were most plentiful (171.1, month 294) 118.1 were licensed, 1.449
     * of the graduates' 1.5 (the merge base's 176.7 and 102.0, 1.733). Held, the city is the one the fixture places (the hospitals
     * and the rest, city()): its graduates are most plentiful at month 16 (154.7, 27.8 licensed, 5.57 times) and stand at 111.0
     * with 93.4 licensed and 42 posts unfilled at month 360; with the school and the medical school it licenses 794.9 and
     * leaves no post empty.
     */
    static void held(Game g) {
        for (String sector : Sectors.KEYS) g.getBusinessInvestment().holdSector(sector);
    }

    static void schools(Game g) {
        build(g, "Elementary School", 14);
        build(g, "Middle School", 14);
        build(g, "High School", 10);
        build(g, "Community College", 6);
        build(g, "University", 3);
    }

    /** Months a school town is lived before its section reads it (FS16): the first has no workforce and the second no staffed school, so by the sixth the schools teach and every band has people. */
    static final int TOWN_MONTHS = 6;

    /** The diploma band a school town is set to, as a share of its workforce (FS16): the pool the colleges and the universities draw on, kept small enough that a drained band shows. */
    static final double DIPLOMA_SHARE = .15;

    /** The college band a school town is set to, as a share of its workforce (FS16): the people the universities' graduates join and the professional schools draw on. */
    static final double COLLEGE_SHARE = .15;

    /** The university band a school town is set to, as a share of its workforce (FS16): the pool the medical school draws its doctors from, wider than the doctor posts. */
    static final double UNIVERSITY_SHARE = .20;

    /** The medical students finishing in the town that has enough doctors, as a multiple of its doctor posts (FS16): just over what the hospitals can seat. */
    static final double DOCTORS_OVER_POSTS = 1.1;

    /** The medical students finishing in the town that is short of doctors, as a multiple of its doctor posts (FS16): just under what the hospitals can seat. */
    static final double DOCTORS_UNDER_POSTS = .9;

    /** The college and university students seeded to finish in each of the town's first two months, as a share of its workforce (FS16): enough to move the bands, few enough to leave the diploma band standing. */
    static final double FINISHING_SHARE = .01;

    /** The share of the children's need the primary seats must clear to be plenty (FS16): the pinched town's "plenty of primary places" law is coverage over this. */
    static final double PLENTY_OF_PLACES = .9;

    /** How far either side of PLENTY_OF_PLACES the seats of the coverage threshold are put, as a share of the need (FS16): just over and just under. */
    static final double SEATS_MARGIN = .05;

    /** A town of the schools sections (FS16): city(), held, optionally every school and a medical school, lived TOWN_MONTHS - 1 months so the schools are staffed and the arrivals are in. */
    static Game townBuilt(boolean withSchools, boolean withMedical) {
        Game g = city(null);
        held(g);
        quietly(() -> {
            if (withSchools) schools(g);
            if (withMedical) build(g, "Medical School", 1);
            g.simulateMonths(TOWN_MONTHS - 1);
        });
        return g;
    }

    /** The town's skilled bands set to their shares of its workforce (FS16): the applicants each school draws on, caused and not grown. */
    static void skillsSet(Game g) {
        double w = g.getPopulationManager().getWorkforce();
        double[] heads = new double[WageBand.values().length];
        heads[WageBand.DIPLOMA.ordinal()] = DIPLOMA_SHARE * w;
        heads[WageBand.COLLEGE.ordinal()] = COLLEGE_SHARE * w;
        heads[WageBand.UNIVERSITY.ordinal()] = UNIVERSITY_SHARE * w;
        g.getPopulationManager().restoreSkilledHeads(heads);
    }

    /**
     * Students put part way through a course (FS16), who graduate in monthsLeft months: the course's queue in the education state
     * (Education.getState(): the dial, the totals, then every course's queue in enum order), written back through restore().
     * True if the cohort now holds what it held and the students.
     */
    static boolean finishing(Education ed, EducationType type, double students, int monthsLeft) {
        double[] state = ed.getState();
        int at = 1 + WageBand.values().length;
        for (EducationType t : EducationType.values()) {
            if (t == type) break;
            at += t.isAdult() ? t.months() : 0;
        }
        double before = ed.cohortsInFlight(type)[monthsLeft - 1];
        state[at + monthsLeft - 1] += students;
        ed.restore(state);
        return Math.abs(ed.cohortsInFlight(type)[monthsLeft - 1] - before - students) < 1e-9;
    }

    /** The diploma band the price section's towns are set to, as a share of the first town's workforce (FS16): the same pool in all three, small enough that three universities never fill on it. */
    static final double PRICE_POOL_SHARE = .15;

    /** The students the grant's towns are put through a university with (FS16): enough that the bill is a sum of people and not a rounding. */
    static final double GRANT_STUDENTS = 400;

    /** The expected price level the grant's town is put at (FS16): off founding by a quarter, so the bill's level is a factor and not a one. */
    static final double GRANT_EXPECTED_LEVEL = 1.25;

    /** The university students put into the lender town with their whole course before them (FS16): the ones who stay in the students' cell and keep borrowing. */
    static final double LOAN_STAYING_STUDENTS = 300;

    /** The university students put into the lender town in their last month (FS16): the ones who graduate in its first month and carry their loans to the working families in its second. */
    static final double LOAN_FINISHING_STUDENTS = 100;

    /** The pension contribution rate the grant's town is put at to show a surplus (FS16): with the income tax at .5 and the property tax at its ceiling, enough that a town six months old closes its bridge. */
    static final double SURPLUS_CONTRIBUTION_RATE = .3;

    /** The health premium rate the grant's town is put at to show a surplus (FS16): with the contributions above, the last of what a town six months old needs to close its bridge. */
    static final double SURPLUS_HEALTH_PREMIUM = .1;

    /**
     * Students put into a course and into the town's books (FS16): finishing()'s cohort, and then the population manager told who is out of
     * the supply (Education.getStudying()) and the families who the students are (setSeekers(), told the housed out of work as the month
     * tells it, since HF1 keeps only the alone of them), as the month before would have left them.
     * True if the cohort now holds the students.
     */
    static boolean seeded(Game g, EducationType type, double students, int monthsLeft) {
        Education ed = g.getEducation();
        boolean held = finishing(ed, type, students, monthsLeft);
        g.getPopulationManager().setStudying(ed.getStudying());
        g.getFamilies().setSeekers(g.getUnemployment().getHoused(), g.getPopulationManager().getStudyingTotal());
        return held;
    }

    /** The workforce of the hand-fed town whose labourers outnumber its labouring posts (FS16): over the 3,300 posts the section puts up, so the unskilled wage cannot rise over the going rate. */
    static final long PLENTY_OF_LABOURERS = 6_000;

    /** The workforce of the hand-fed town whose labouring posts outnumber its labourers (FS16): under the 3,300 posts less its skilled heads, so the unskilled wage climbs over the going rate. */
    static final long SCARCE_OF_LABOURERS = 2_400;

    /** The diploma band the wait's town is set to, as a share of its workforce (FS16): a university's pool wide enough that its first month's intake is well over the ten students the section asks for. */
    static final double WAIT_POOL_SHARE = .5;

    /* The hand-fed population, its market and a month of arrivals into it are LabourCheck.handFed(), pricedOn() and arrivalsOnce() (FS16). */

    /** The workforce of the hand-fed poor town the price section reads (FS16): large enough that its pool of diploma-holders is hundreds. */
    static final long PRICE_TOWN_WORKFORCE = 4_000;

    /** The diploma-holders of the hand-fed poor town (FS16): three times its 500 diploma posts, so the diploma wage is a surplus's and sits near the table the fees were struck against. */
    static final double PRICE_TOWN_DIPLOMAS = 1_500;

    /** The skilled heads of the hand-fed poor town (FS16): PRICE_TOWN_DIPLOMAS diploma-holders and a few above them. */
    static double[] priceTownHeads() {
        double[] heads = new double[WageBand.values().length];
        heads[WageBand.DIPLOMA.ordinal()] = PRICE_TOWN_DIPLOMAS;
        heads[WageBand.COLLEGE.ordinal()] = 100;
        heads[WageBand.UNIVERSITY.ordinal()] = 40;
        return heads;
    }

    /** The posts of the hand-fed poor town (FS16): 500 for the diploma-holders, and a few labouring and graduate ones. */
    static long[] priceTownPosts() {
        long[] posts = new long[JobType.values().length];
        posts[JobType.NO_DIPLOMA.ordinal()] = 1_500;
        posts[JobType.DIPLOMA.ordinal()] = 500;
        posts[JobType.COLLEGE_HEALTH.ordinal()] = 40;
        posts[JobType.COLLEGE_BUSINESS.ordinal()] = 30;
        posts[JobType.COLLEGE_ENGINEERING.ordinal()] = 30;
        posts[JobType.UNIV_SCIENCE.ordinal()] = 20;
        posts[JobType.UNIV_POLICY.ordinal()] = 20;
        return posts;
    }

    /** The months TG1's town is played for its college's first intake: its first student is counted within two years of the college's opening. */
    static final int FIRST_INTAKE_MONTHS = 36;

    /** TG1's grant on tuition: the ceiling, twice what the student body is charged, so the first intake's few cents paid to nobody stand clear of a cent. */
    static final double FIRST_INTAKE_SHARE = TaxPolicy.MAX_TUITION_GRANT_SHARE;

    /*
     * 13b. A GRANT ON TUITION WITH NO STUDENT COUNTED PAYS NOTHING (TG1, 2026-12-02; found by RES3 and REV-RES3b on LongPlaytest's
     * industrial city, m137, 0.48 booked as UnsettledIncome). The bill is struck at step 65 of the month (Game.payStudentGrants), from
     * last month's census (the families, rebuilt at step 87) and last month's student body (the education step, 99): in the month after
     * a college's first intake the body is charged and the census, struck before that intake, has no student. The students' row was
     * paid with nobody in it, and HouseholdBalance books what no cell took as UnsettledIncome. SURPLUS_SHARE had the students > 0
     * guard; TUITION_SHARE has it since TG1. The town is the schools sections' (city()), with no school but one Community College and
     * no student before it: the first intake is caused, not seeded.
     */
    static void tuitionGrantWithNobody() {
        System.out.println("\n--- a grant on tuition with no student counted pays nothing (TG1) ---");
        Game g = city(null);
        held(g);
        g.getEconomyManager().getTaxPolicy().setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, FIRST_INTAKE_SHARE);
        build(g, "Community College", 1);
        int intakeMonth = -1, paidMonth = -1, unsettledMonths = 0, auditMonths = 0;
        double intakeGrant = Double.NaN, intakeBody = 0, worstUnsettled = 0, worstResidual = 0, grantsPaid = 0, grantsReceived = 0;
        for (int m = 0; m < FIRST_INTAKE_MONTHS; m++) {
            double bodyAtOpen = g.getEducation().studentBodyTuition();
            double countedAtOpen = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
            quietly(() -> g.simulateMonths(1));
            double grant = g.getEconomyManager().getStudentGrants();
            grantsPaid += grant;
            grantsReceived += g.getHouseholds().getStudentGrants();
            double unsettled = g.getHouseholdBalance().getUnsettledIncome();
            worstUnsettled = Math.max(worstUnsettled, Math.abs(unsettled));
            if (Math.abs(unsettled) > MoneyAudit.CENT) unsettledMonths++;
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            if (audit != null && audit != MoneyAudit.Result.NONE) {
                auditMonths++;
                double scale = audit.inflows + audit.outflows;
                worstResidual = Math.max(worstResidual, Math.abs(audit.residual) / MoneyAudit.tolerance(scale));
            }
            if (intakeMonth < 0 && bodyAtOpen > 0 && countedAtOpen == 0) {
                intakeMonth = g.getMonth();
                intakeGrant = grant;
                intakeBody = bodyAtOpen;
            } else if (intakeMonth > 0 && paidMonth < 0 && countedAtOpen > 0 && grant > 0) {
                paidMonth = g.getMonth();
            }
        }
        System.out.printf("   the first intake's month %d: tuition $%,.2f charged at the open, no student counted, the grant $%,.2f;"
                + " first paid at month %d; the worst unsettled income $%,.4f (%d month(s) past a cent)%n",
                intakeMonth, intakeBody, intakeGrant, paidMonth, worstUnsettled, unsettledMonths);
        assertTrue("fixture: a month opened with the college's first students charged and none yet counted by the census",
                intakeMonth > 0 && intakeBody > 0);
        assertTrue("in that month the grant on tuition paid nothing, as the surplus's pool pays nothing with nobody to split it over",
                intakeGrant == 0);
        assertTrue("...and once the census counts the students it pays them (the guard is the census's count, not a shut grant)",
                paidMonth > intakeMonth);
        assertTrue("no month handed the households' rows income that no household took (UnsettledIncome under a cent every month)",
                unsettledMonths == 0);
        assertTrue("the grant's money conserves to the cent: what the treasury paid is what the households received, over the run",
                Math.abs(grantsPaid - grantsReceived) <= MoneyAudit.CENT && grantsPaid > 0);
        assertTrue("...and every month's money audit closed (" + auditMonths + " months, the worst residual "
                        + String.format("%.3f", worstResidual) + " of its tolerance)",
                auditMonths > 0 && worstResidual <= 1);
        assertTrue("the rule itself: a tuition share with no students is nothing, whatever the body is charged",
                TaxPolicy.grantBill(TaxPolicy.GrantBasis.TUITION_SHARE, FIRST_INTAKE_SHARE, 0, 1, 1, 0, 50) == 0
                        && TaxPolicy.grantBill(TaxPolicy.GrantBasis.TUITION_SHARE, FIRST_INTAKE_SHARE, 1, 1, 1, 0, 50)
                                == FIRST_INTAKE_SHARE * 50);
    }

    /*
     * 13c. WAGES PAID ON A POST FILLED AFTER THE CENSUS GO TO A ROW THE CENSUS COUNTS (TG2, EDU3, 2026-12-02; REV-EDU3; LongPlaytest's 1900
     * city on EDU3's course, m414: 0.35 booked as UnsettledIncome). The households' rows are paid at the top of a month on the live fill
     * and built by the census before it (step 87), and the graduates re-clear the labour market after the census (step 101). So a tier the
     * census left with no household can be paid the next month: the worker is a household the census counted in another row, and the
     * wages went to a row with no cell. Since TG2 they go to the tiers that hold households (HouseholdAccounts.strayWages()). The town is
     * the schools sections' with every school (three Universities: UNIV_SCIENCE and UNIV_POLICY, the PROFESSIONAL tier), no university
     * head and none let in, so the census builds no professional household; university students seeded to finish fill posts after the
     * next census.
     */
    static void wagesToAnEmptyRow() {
        System.out.println("\n--- wages paid on a post filled after the census go to a row the census counts (TG2) ---");
        Game g = townBuilt(true, false);
        g.getMigration().holdArrivals(WageBand.UNIVERSITY);
        int prof = PayTier.PROFESSIONAL.ordinal();
        double w = g.getPopulationManager().getWorkforce();
        double[] heads = new double[WageBand.values().length];
        heads[WageBand.DIPLOMA.ordinal()] = DIPLOMA_SHARE * w;
        heads[WageBand.COLLEGE.ordinal()] = COLLEGE_SHARE * w;
        g.getPopulationManager().restoreSkilledHeads(heads);
        quietly(() -> g.simulateMonths(1));
        double emptyBefore = g.getFamilies().workingHouseholdsIn(PayTier.PROFESSIONAL), paidBefore = g.getPopulationManager().getStaffedWagePerTier()[prof];
        boolean seeded = seeded(g, EducationType.UNIVERSITY, FINISHING_SHARE * w, 1);
        quietly(() -> g.simulateMonths(1));
        int lagMonth = g.getMonth() + 1;
        double counted = g.getFamilies().workingHouseholdsIn(PayTier.PROFESSIONAL);
        double[] owed = g.getPopulationManager().getStaffedWagePerTier();
        double owedAll = 0;
        for (double x : owed) owedAll += x;
        // HL2 (item 4): the public posts are paid as the last strike paid them (Game.keepHandOn()), not struck again on the live fill, so
        // what the payers paid is the live fill with the public part as the strike read it: a public post filled after the strike is paid
        // at the next one, as a payroll paid in arrears is.
        double paidByPayers = owedAll + (Double.isFinite(g.getHandOnPublicPay()) ? g.getHandOnPublicPay() - MoneyAudit.publicWagesLive(g) : 0);
        quietly(() -> g.simulateMonths(1));
        HouseholdAccounts rows = g.getHouseholds();
        double paidAll = 0;
        for (int r = 0; r < PayTier.values().length; r++) paidAll += rows.getRowWages(r);
        double unsettled = g.getHouseholdBalance().getUnsettledIncome();
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        MoneyAudit.Households books = g.getLastHouseholdsAudit();
        System.out.printf("   month %d opens with %.2f professional household(s) counted and the professional tier owed $%,.4f on the live fill"
                        + " (the month before: %.2f households, $%,.4f); its row paid $%,.4f; the tiers' wages $%,.4f owed, $%,.4f paid;"
                        + " unsettled income $%,.4f; the payers paid $%,.4f (the public posts as the last strike paid them)%n",
                lagMonth, counted, owed[prof], emptyBefore, paidBefore, rows.getRowWages(prof), owedAll, paidAll, unsettled, paidByPayers);
        assertTrue("fixture: with no university head and none let in, the census builds no professional household and the tier is paid nothing",
                emptyBefore == 0 && paidBefore == 0 && seeded);
        assertTrue("fixture: the graduates fill professional posts after the next census, so a month opens owing the tier wages with none of its households counted",
                g.getMonth() == lagMonth && counted == 0 && owed[prof] > MoneyAudit.CENT);
        assertTrue("that month the professional row is handed nothing", rows.getRowWages(prof) == 0 && rows.getRowTax(prof) == 0);
        assertTrue("...the tiers' wages go to the rows that hold households, every cent of what the payers paid them", Math.abs(paidAll - paidByPayers) <= MoneyAudit.CENT);
        assertTrue("...so no income goes unsettled (HouseholdBalance's UnsettledIncome under a cent)", Math.abs(unsettled) <= MoneyAudit.CENT);
        assertTrue("...and the month's money audit and the households' books close",
                audit != null && audit != MoneyAudit.Result.NONE && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.inflows + audit.outflows)
                        && books != null && LongPlaytest.MoneyFixtures.householdsClose(books));
    }

    /** 13d's grant owed in arrears: a whole number of dollars, clear of a cent and of the town's cash. */
    static final double BACK_PAY = 100;

    /*
     * 13d. THE GRANT'S BACK PAY WAITS FOR A STUDENT THE CENSUS COUNTS (TG2, EDU3, 2026-12-02). The grant a short treasury refused is owed
     * as arrears and paid first in a later month (Game.payStudentGrants()), to the students' row; with no student counted that row has
     * no cell, and what it was handed went unsettled, as TG1's bill did. Since TG2 the back pay waits, owed, as the bill does. The town
     * is 13b's with no college yet, so no student is counted; the arrears are made through the treasury's own door
     * (Game.treasuryPays(), the room paid and BACK_PAY refused), the cash then put back. Then (REV-EDU3) it builds the college, is
     * saved and loaded in a month still owing, and plays to its first counted student: the month the back pay is paid, all of it.
     */
    static void backPayWithNobody() {
        System.out.println("\n--- the grant's back pay waits for a student the census counts (TG2) ---");
        GameFiles files = GameFiles.scratch("educheck-backpay");
        Game g = city(files);
        held(g);
        g.getEconomyManager().getTaxPolicy().setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, FIRST_INTAKE_SHARE);
        quietly(() -> g.simulateMonths(1));
        double cash = g.getCash();
        g.treasuryPays(TreasuryLine.STUDENT_GRANTS, g.discretionaryRoom() + BACK_PAY);
        g.setCashForTest(cash);
        double owedBefore = g.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
        double counted = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        quietly(() -> g.simulateMonths(1));
        double owedAfter = g.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
        double paid = g.getEconomyManager().getStudentGrants(), received = g.getHouseholds().getStudentGrants();
        double unsettled = g.getHouseholdBalance().getUnsettledIncome();
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        System.out.printf("   month %d: $%,.2f of grant owed with %.2f students counted; paid $%,.2f, received $%,.2f, still owed $%,.2f;"
                + " unsettled income $%,.4f%n", g.getMonth(), owedBefore, counted, paid, received, owedAfter, unsettled);
        assertTrue("fixture: the grant is owed in arrears with no student counted",
                Math.abs(owedBefore - BACK_PAY) <= MoneyAudit.CENT && counted == 0);
        assertTrue("that month the back pay waits: nothing is paid to the students' row", paid == 0 && received == 0);
        assertTrue("...the arrears stay owed, every cent", Math.abs(owedAfter - owedBefore) <= MoneyAudit.CENT);
        assertTrue("...so no income goes unsettled (HouseholdBalance's UnsettledIncome under a cent)", Math.abs(unsettled) <= MoneyAudit.CENT);
        assertTrue("...and the month's money audit closes",
                audit != null && audit != MoneyAudit.Result.NONE && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.inflows + audit.outflows));

        // ...AND IS PAID, ALL OF IT, ONCE A STUDENT IS COUNTED - ACROSS A SAVE AND A LOAD.
        build(g, "Community College", 1);
        quietly(() -> g.simulateMonths(1));
        double owedSaved = g.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
        double countedSaved = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        boolean saved = g.saveGame(4, "back pay").ok;
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(4));
        boolean loaded = back.getLoadFailure() == null;
        double owedLoaded = back.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
        assertTrue("fixture: the town with its college saved, still owing the grant with no student counted, and loaded",
                saved && loaded && countedSaved == 0 && Math.abs(owedSaved - BACK_PAY) <= MoneyAudit.CENT);
        assertTrue("the arrears come back from the save, every cent", Math.abs(owedLoaded - owedSaved) <= MoneyAudit.CENT);
        int payMonth = -1, waitMonths = 0, keptMonths = 0, unsettledMonths = 0;
        double backPaid = Double.NaN, arrearsPaid = Double.NaN, owedAfterPay = Double.NaN, payPaid = Double.NaN, payReceived = Double.NaN;
        MoneyAudit.Result payAudit = null;
        for (int m = 0; m < FIRST_INTAKE_MONTHS && payMonth < 0 && loaded; m++) {
            double countedAtOpen = back.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
            double owedAtOpen = back.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
            quietly(() -> back.simulateMonths(1));
            double owedNow = back.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
            if (Math.abs(back.getHouseholdBalance().getUnsettledIncome()) > MoneyAudit.CENT) unsettledMonths++;
            if (countedAtOpen > 0) {
                payMonth = back.getMonth();
                backPaid = owedAtOpen - owedNow;
                arrearsPaid = back.getArrearsPaidThisMonth();
                owedAfterPay = owedNow;
                payPaid = back.getEconomyManager().getStudentGrants();
                payReceived = back.getHouseholds().getStudentGrants();
                payAudit = back.getLastMoneyAudit();
            } else {
                waitMonths++;
                if (Math.abs(owedNow - owedAtOpen) <= MoneyAudit.CENT) keptMonths++;
            }
        }
        System.out.printf("   saved at month %d owing $%,.2f, loaded owing $%,.2f; %d month(s) waited with no student counted (%d kept every cent);"
                        + " month %d, the first with a student counted: back pay $%,.2f (arrears paid that month $%,.2f), still owed $%,.2f,"
                        + " the grant paid $%,.2f and received $%,.2f; %d month(s) with income unsettled%n",
                g.getMonth(), owedSaved, owedLoaded, waitMonths, keptMonths, payMonth, backPaid, arrearsPaid, owedAfterPay, payPaid,
                payReceived, unsettledMonths);
        assertTrue("fixture: the college's first student is counted within " + FIRST_INTAKE_MONTHS + " months of the load", payMonth > 0);
        assertTrue("until then the back pay waits: every month before keeps the arrears, every cent", keptMonths == waitMonths);
        assertTrue("that month the back pay is paid, all of it: BACK_PAY off the arrears, and nothing still owed",
                Math.abs(backPaid - BACK_PAY) <= MoneyAudit.CENT && owedAfterPay == 0 && Math.abs(arrearsPaid - BACK_PAY) <= MoneyAudit.CENT);
        assertTrue("...to the students: the month's grant, the back pay and the bill, is what the households received",
                payPaid >= BACK_PAY - MoneyAudit.CENT && Math.abs(payPaid - payReceived) <= MoneyAudit.CENT);
        assertTrue("...no month after the load handed income to nobody (UnsettledIncome under a cent)", unsettledMonths == 0);
        assertTrue("...and that month's money audit closes", payAudit != null && payAudit != MoneyAudit.Result.NONE
                && Math.abs(payAudit.residual) <= MoneyAudit.tolerance(payAudit.inflows + payAudit.outflows));
    }

    public static void main(String[] args) throws Exception {

        afterCostReturns();
        afterCostBinding();
        if (java.util.Arrays.asList(args).contains("--wg3")) {
            System.out.println(fails == 0 ? "All WG3 checks passed." : fails + " FAILED");
            System.exit(fails == 0 ? 0 : 1);
        }

        /* ============ 1. THE PROFESSION IS GATED ============

           The headline. A city can IMPORT some doctors - a share of the
           graduates who move in already hold the licence, which is what stops
           this being a wall - but it cannot make one, and it cannot import
           enough for a hospital-building city.
           ================================================================= */
        System.out.println("--- without a medical school, a city cannot make a doctor ---");

        /*
         * SIX MONTHS, NOT THIRTY YEARS (FS16). This city has no schools, and the graduates it has are whoever moved in; at the sixth
         * month some of the arrivals are doctors and its university band is many times them (whatever a lived city grows to become),
         * and the posts the hospitals make stand empty.
         */
        Game bare = townBuilt(false, false);
        quietly(() -> bare.simulateMonths(1));

        PopulationManager bp = bare.getPopulationManager();
        long doctorPosts = bp.getJobs()[JobType.UNIV_DOCTOR.ordinal()];
        double licensed = bp.getLicensed(JobType.UNIV_DOCTOR);
        long unfilled = bp.getJobVacancy()[JobType.UNIV_DOCTOR.ordinal()];
        double graduates = bp.workforceByBand()[WageBand.UNIVERSITY.ordinal()];

        System.out.printf("   %,d doctor posts, %,.0f licensed, %,d unfilled, %,.0f graduates in town%n",
                doctorPosts, licensed, unfilled, graduates);

        assertTrue("the fixture built hospitals, or this proves nothing", doctorPosts > 0);
        assertTrue("there ARE graduates - they simply cannot practise medicine",
                graduates > licensed * 1.5 && graduates > licensed);
        assertTrue("so doctor posts stand empty", unfilled > 0);

        /*
         * NOT ZERO EITHER. A wall would be worse than a cost: the world has
         * doctors in it and some of them move. The point is that it is not
         * enough, which is what makes the school worth $78M.
         */
        assertTrue("...but some doctors moved in anyway", licensed > 0);
        assertTrue("...and never more than the graduates who contain them",
                licensed <= graduates + 1);

        /* ============ 2. AND WITH ONE, IT CAN ============ */
        System.out.println("\n--- build the school and it staffs itself ---");
        /*
         * CAUSED, NOT GROWN (FS16). Two towns of the same six months with every school and the medical school, their bands set (skillsSet())
         * and the medical students of one finishing in the month just over its doctor posts, the other's just under; the college and
         * university students of the first finish too, in its first month and its second, for the sections below. One month, and what
         * the school made is what the hospitals' posts are staffed from, read on the model's own count (getJobVacancy()).
         */
        Game town = townBuilt(true, true);
        Game shortTown = townBuilt(true, true);
        skillsSet(town);
        skillsSet(shortTown);
        int doctor = JobType.UNIV_DOCTOR.ordinal();
        double townWorkforce = town.getPopulationManager().getWorkforce();
        boolean seeded = finishing(town.getEducation(), EducationType.MEDICAL,
                DOCTORS_OVER_POSTS * town.getPopulationManager().getJobs()[doctor], 1);
        seeded &= finishing(shortTown.getEducation(), EducationType.MEDICAL,
                DOCTORS_UNDER_POSTS * shortTown.getPopulationManager().getJobs()[doctor], 1);
        for (int left = 1; left <= 2; left++) {
            seeded &= finishing(town.getEducation(), EducationType.COLLEGE, FINISHING_SHARE * townWorkforce, left);
            seeded &= finishing(town.getEducation(), EducationType.UNIVERSITY, FINISHING_SHARE * townWorkforce, left);
        }
        assertTrue("fixture: the students are part way through their courses", seeded);
        quietly(() -> {
            town.simulateMonths(1);
            shortTown.simulateMonths(1);
        });

        PopulationManager townPm = town.getPopulationManager();
        PopulationManager shortPm = shortTown.getPopulationManager();
        long townPosts = townPm.getJobs()[doctor];
        long shortPosts = shortPm.getJobs()[doctor];
        double taughtLicensed = townPm.getLicensed(JobType.UNIV_DOCTOR);
        double shortLicensed = shortPm.getLicensed(JobType.UNIV_DOCTOR);
        long taughtUnfilled = townPm.getJobVacancy()[doctor];
        long shortUnfilled = shortPm.getJobVacancy()[doctor];

        System.out.printf("   %,.0f licensed for %,d posts, %,d unfilled; short: %,.0f licensed for %,d posts, %,d unfilled%n",
                taughtLicensed, townPosts, taughtUnfilled, shortLicensed, shortPosts, shortUnfilled);

        assertTrue("fixture: the school's graduates are over the hospitals' doctor posts", taughtLicensed > townPosts);
        assertTrue("fixture: the short town's graduates are under its doctor posts", shortLicensed < shortPosts);
        assertTrue("the school produced doctors", taughtLicensed > licensed * 2);
        assertTrue("...enough to staff the hospitals", taughtUnfilled == 0);
        assertTrue("...and short of the posts, the shortfall is what stands empty",
                shortUnfilled > 0 && shortUnfilled == shortPosts - Math.round(shortLicensed));

        /* ============ 3. NO SCHOOL TEACHES NOBODY ============

           Failure mode 1, nailed down. A school that enrols zero looks exactly
           like one whose first cohort has not graduated yet, so it is asserted
           rather than watched for.
           ================================================================= */
        System.out.println("\n--- every school actually enrols somebody ---");

        /*
         * THE TOWN OF SECTION 2, one month on (FS16): each adult school has a pool set for it (the diploma band for the colleges and the
         * universities, the university band for the medical school) and the basic schools have the town's children and teens.
         */
        Education ed = town.getEducation();
        boolean pools = town.getCohorts().get(AgeBand.CHILD) > 0 && town.getCohorts().get(AgeBand.TEEN) > 0;
        for (EducationType type : EducationType.values()) {
            if (type.isAdult() && type != EducationType.NONE
                    && (type == EducationType.MEDICAL || !type.isProfessional())) {
                pools &= ed.eligibleFor(type, townPm) > 0;
            }
        }
        assertTrue("fixture: every school has children, teens or adults to draw on", pools);
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            boolean built = type == EducationType.MEDICAL || !type.isProfessional();
            if (!built) continue;
            System.out.printf("   %-24s enrolled %,10.0f%n",
                    type.getLabel(), ed.getEnrolled(type));
            assertTrue("  " + type.getLabel() + " has students in it",
                    ed.getEnrolled(type) > 0);
            // FS16: the college and university students seeded to finish next month are in these bodies too, so an adult school is also asked
            // for the newest cohort in its queue: the people it took on this month, which no seed is.
            if (type.isAdult()) {
                assertTrue("  " + type.getLabel() + " took somebody on this month",
                        ed.cohortsInFlight(type)[type.months() - 1] > 0);
            }
        }

        /* ============ 4. AND DOES NOT EMPTY THE BAND IT DRAWS FROM ============

           Failure mode 2. Colleges and universities both take diploma-holders,
           and between them they can seat far more people than the high schools
           produce - so without a rate limit they consume the entire stock in
           one month and the band never recovers.
           ================================================================= */
        System.out.println("\n--- and does not drain the band beneath it ---");

        /*
         * THE SCHOOLLESS TWIN (FS16): the same six months, the same bands set, one month, and no school built, so what separates the two
         * is the schooling and nothing else. The diploma band is a small share of the town (DIPLOMA_SHARE), so one drained to a tenth
         * of it in the month would be under the .02 of the workforce the law asks for.
         */
        Game twin = townBuilt(false, false);
        skillsSet(twin);
        quietly(() -> twin.simulateMonths(1));
        double[] twinBands = twin.getPopulationManager().workforceByBand();

        double[] townBands = townPm.workforceByBand();
        for (WageBand band : WageBand.values()) {
            System.out.printf("   %-12s %,9.0f%n", band.label(), townBands[band.ordinal()]);
        }
        assertTrue("the diploma band survives having colleges above it",
                townBands[WageBand.DIPLOMA.ordinal()] > townPm.getWorkforce() * .02);
        assertTrue("...and the city is genuinely better educated than the bare one",
                townBands[WageBand.COLLEGE.ordinal()] + townBands[WageBand.UNIVERSITY.ordinal()]
                        > twinBands[WageBand.COLLEGE.ordinal()]
                        + twinBands[WageBand.UNIVERSITY.ordinal()]);

        /* ============ 5. A DEGREE IS A MOVE, NOT AN APPEARANCE ============

           Somebody who finishes a degree LEAVES the band they were in. If the
           flow only ever added, the city would end up with more people in its
           bands than it has workers, and the allocator would staff posts out of
           the difference.
           ================================================================= */
        System.out.println("\n--- a graduate stops being a diploma-holder ---");

        double[] flow = ed.getGraduates();
        double net = 0;
        double moved = 0;
        for (double f : flow) { net += f; moved += Math.abs(f); }
        assertTrue("fixture: the month moved people between the bands", moved > 1);
        System.out.printf("   this month's band flow sums to %+.4f%n", net);
        assertTrue("the month's schooling moves people rather than making them",
                Math.abs(net) < 1e-6);

        double bandTotal = 0;
        for (double b : townBands) bandTotal += b;
        // Plus the students: since the pipeline exists (2026-09-06) the people
        // in a lecture theatre are out of the supply, and the supply plus the
        // students is the workforce. ...and the prisoners (2026-09-11) and the
        // owner families' adults (BO1, on in a city since BO1-S) are out of the
        // supply too (PopulationManager.workforceByBand), so they are added back.
        double studying = townPm.getStudyingTotal();
        double outOfSupply = townPm.getImprisoned() + townPm.getOwners();
        System.out.printf("   supply %,.0f + studying %,.0f + in prison or owning %,.0f = workforce %,d%n",
                bandTotal, studying, outOfSupply, townPm.getWorkforce());
        assertTrue("the bands plus the students, the prisoners and the owner families still add up to the workforce",
                Math.abs(bandTotal + studying + outOfSupply - townPm.getWorkforce()) < 2);
        assertTrue("fixture: somebody is actually studying", studying > 1);

        /* ============ 6. LICENCES CANNOT OUTNUMBER GRADUATES ============

           A licence holder is a graduate first. When graduates die or leave,
           the licences have to go with them - otherwise the city slowly
           accumulates doctors who are not people, and the allocator will
           happily staff hospitals out of them.
           ================================================================= */
        System.out.println("\n--- and a licence belongs to a person ---");

        // FS16: the one section left on a lived city, because an identity over a played state is its breadth (the city of section 2 as it
        // was before: every school and the medical school, held, thirty years).
        Game taught = city(null);
        held(taught);
        quietly(() -> {
            schools(taught);
            build(taught, "Medical School", 1);
            taught.simulateMonths(360);
        });
        PopulationManager tp = taught.getPopulationManager();
        double[] bands = tp.workforceByBand();

        for (WageBand band : WageBand.values()) {
            double held = 0;
            for (JobType job : JobType.values()) {
                if (WageBand.of(job) == band) held += tp.getLicensed(job);
            }
            if (held <= 0) continue;
            System.out.printf("   %-12s %,8.0f licensed of %,8.0f workers%n",
                    band.label(), held, bands[band.ordinal()]);
            assertTrue("  no more " + band.label() + " licences than there are people",
                    held <= bands[band.ordinal()] + 1);
        }

        /* ============ 6b. THE MONTH'S GRADUATES ARE THE GAINS (A6, 0.7.46) ============

           Section 5's movement nets to nothing by design, and History recorded
           its sum - so the Graduates series read zero in every city, however
           many it taught. It records the gains now, the sum everGraduated
           accrues: the people who gained a qualification this month, at every
           level. One more month of section 2's town (FS16), whose college and
           university students were seeded to finish in this one too.
           ================================================================= */
        System.out.println("\n--- the month's graduates, gross ---");
        double[] everAtTop = ed.getEverGraduated().clone();
        quietly(() -> town.simulateMonths(1));
        double[] everAfter = ed.getEverGraduated();
        double accrued = 0;
        for (int b = 0; b < everAfter.length; b++) accrued += everAfter[b] - everAtTop[b];
        double[] recorded = town.getHistorySave().aligned("graduates");
        System.out.printf("   gained %.4f, everGraduated gained %.4f, History recorded %.2f%n",
                ed.gainedThisMonth(), accrued, recorded[recorded.length - 1]);
        assertTrue("fixture: somebody gained a qualification this month", accrued > 1);
        assertTrue("the month's graduates are what everGraduated gained",
                Math.abs(ed.gainedThisMonth() - accrued) <= 1e-9 * accrued
                        && Math.abs(recorded[recorded.length - 1] - accrued) <= .005 + 1e-9 * accrued);

        /* ============ 7. THE PIPELINE IS ITS NARROWEST STAGE ============ */
        System.out.println("\n--- the basic ladder is only as wide as its bottleneck ---");

        Game pinched = city(null);
        quietly(() -> {
            /*
             * NO HIGH SCHOOL AT ALL, and the first version built one.
             *
             * One high school seats 900, which in a city this size covers every
             * teenager in it - so the "bottleneck" was at a hundred per cent
             * and the test was measuring a city with no bottleneck. A fixture
             * has to CAUSE the condition it is testing, and a missing stage is
             * both the clearest way to cause it and the case a player will
             * actually hit.
             */
            build(pinched, "Elementary School", 20);
            build(pinched, "Middle School", 20);
            pinched.simulateMonths(TOWN_MONTHS);   // FS16: the sixth month, the first with staffed schools to count, not the hundred and eightieth
        });

        Education pe = pinched.getEducation();
        System.out.printf("   elementary %.0f%%  middle %.0f%%  high %.0f%%  ->  basic %.0f%%"
                + "  (bottleneck %s)%n",
                pe.getCoverage(EducationType.ELEMENTARY) * 100,
                pe.getCoverage(EducationType.MIDDLE) * 100,
                pe.getCoverage(EducationType.HIGH) * 100,
                pe.basicCoverage() * 100, pe.basicBottleneck().getLabel());

        assertTrue("plenty of primary places", pe.getCoverage(EducationType.ELEMENTARY) > .9);
        assertTrue("...and no high school at all", pe.getCoverage(EducationType.HIGH) <= 0);
        assertTrue("the pipeline reports the SMALLEST, not the average",
                Math.abs(pe.basicCoverage() - pe.getCoverage(EducationType.HIGH)) < 1e-9);
        assertTrue("...and names the building to fix",
                pe.basicBottleneck() == EducationType.HIGH);
        assertTrue("so the city produces no diplomas of its own at all",
                pe.basicCoverage() <= 0);

        /*
         * THE .9, FROM BOTH SIDES (FS16). "Plenty" is a coverage over PLENTY_OF_PLACES, and coverage is the seats over the need
         * (Education.advanceMonth()): this town's children handed to a fresh Education with exactly the seats for just over that share of
         * the primary stage's need, and then for just under it. The first reads as plenty and the second does not.
         */
        double primaryNeed = pinched.getCohorts().get(AgeBand.CHILD) * Education.ELEMENTARY_SHARE;
        double[] seatsOver = new double[EducationType.values().length];
        double[] seatsUnder = new double[EducationType.values().length];
        seatsOver[EducationType.ELEMENTARY.ordinal()] = primaryNeed * (PLENTY_OF_PLACES + SEATS_MARGIN);
        seatsUnder[EducationType.ELEMENTARY.ordinal()] = primaryNeed * (PLENTY_OF_PLACES - SEATS_MARGIN);
        Education seatedOver = new Education();
        Education seatedUnder = new Education();
        seatedOver.advanceMonth(seatsOver, pinched.getCohorts(), pinched.getPopulationManager(), pinched.getLabourMarket(), 0, 0);
        seatedUnder.advanceMonth(seatsUnder, pinched.getCohorts(), pinched.getPopulationManager(), pinched.getLabourMarket(), 0, 0);
        assertTrue("fixture: the town has children to seat", primaryNeed > 0);
        assertTrue("seats for just over the plenty line of the children are plenty of primary places",
                seatedOver.getCoverage(EducationType.ELEMENTARY) > PLENTY_OF_PLACES);
        assertTrue("...and seats for just under it are not",
                seatedUnder.getCoverage(EducationType.ELEMENTARY) <= PLENTY_OF_PLACES);

        /*
         * ...AND THE DIPLOMAS THEMSELVES, GROSS (0.7.28). The DIPLOMA entry in
         * getGraduates() is a net movement - the school leavers in, the
         * diploma-holders who finished college or university out - so the
         * Services screen reads the leavers from getNewDiplomas(). In a city
         * with neither the two are the same figure; with no high school both
         * are nothing; and a city read back from its state has not struck
         * the month yet.
         */
        System.out.println("\n--- the school leavers' diplomas, gross ---");
        assertTrue("no high school: no school leaver takes a diploma", pe.getNewDiplomas() == 0);
        quietly(() -> {
            build(pinched, "High School", 2);
            pinched.simulateMonths(1);   // FS16: a school is staffed the month it stands, so its first leavers are this month's (not twelve on)
        });
        double leavers = pe.getNewDiplomas();
        System.out.printf("   with a high school: %.3f diplomas, the DIPLOMA movement %.3f%n",
                leavers, pe.getGraduates()[WageBand.DIPLOMA.ordinal()]);
        assertTrue("fixture: a high school, and its leavers take diplomas", leavers > 0);
        assertTrue("with no college to leave for, the net movement is the leavers' diplomas",
                Math.abs(pe.getGraduates()[WageBand.DIPLOMA.ordinal()] - leavers) < 1e-9);
        Education readBack = new Education();
        readBack.restore(pe.getState());
        assertTrue("not saved: a city read back from its state has no month's diplomas yet",
                Double.isNaN(readBack.getNewDiplomas()));
        /*
         * ...SO THE BUILD ADVICE READS THEM OFF SAVED STATE (0.7.51):
         * schoolLeavers() is advanceMonth()'s arithmetic (diplomas()) on the
         * teens, the ladder's coverage and the wages the city ended the
         * month on - the month's own figure, to the bit, without the month.
         */
        double offState = pe.schoolLeavers(pinched.getCohorts(), pinched.getLabourMarket());
        System.out.printf("   schoolLeavers() %s, getNewDiplomas() %s%n", offState, leavers);
        assertTrue("the leavers off saved state, schoolLeavers(), are the month's diplomas, getNewDiplomas(), to the bit",
                Double.doubleToLongBits(offState) == Double.doubleToLongBits(leavers));

        /* ============ 8. THE SUBSIDY IS A REAL DIAL ============

           The poverty trap, stated as a test. At no subsidy a university place
           costs a diploma-holder more than half a month's pay, and almost
           nobody goes - so a city can own the buildings, want the graduates,
           and produce none of them.
           ================================================================= */
        System.out.println("\n--- and tuition decides who can actually go ---");

        /*
         * ONE TOWN, ONE MONTH, THE SUBSIDY THE ONE LEVER (FS16). It was two cities played 240 months, free and at full price, their
         * graduates and their bills compared, on 120 buildings of homes the fixture put up and held (revised 0.7.19, Jerus: "Both
         * rebates", so that a housing crash in one and not the other did not decide the comparison). The two differ by the one lever
         * and so does this: a town of the schools sections (townBuilt()) with its diploma band set (skillsSet()), its own Education fed
         * a month by hand with the town's children, people and wages and seats for its whole pool, once at a subsidy of 1.0 and once at
         * 0.0, the state put back between (Education.getState(), restore()). What is read is the model's own willing share at the two
         * prices, the month's intake, who it left out, and what the month cost the city.
         */
        Game fee = townBuilt(true, false);
        quietly(() -> skillsSet(fee));
        Education fed = fee.getEducation();
        PopulationManager feePeople = fee.getPopulationManager();
        LabourMarket feeWages = fee.getLabourMarket();
        EducationType degree = EducationType.UNIVERSITY;
        double feePool = fed.eligibleFor(degree, feePeople);
        double[] feeSeats = new double[EducationType.values().length];
        feeSeats[degree.ordinal()] = fed.studentBody(degree) + feePool;
        double[] feeOpening = fed.getState();
        double[][] feeTwins = new double[2][];   // free, then paid: the willing share, who can afford, the intake, what the city forwent, what households paid
        for (int t = 0; t < 2; t++) {
            fed.restore(feeOpening);
            fed.setTuitionSubsidy(t == 0 ? 1.0 : 0.0);
            double willingNow = fed.willingShare(degree, feeWages);
            double affordNow = fed.studyAffordability(degree, feeWages);
            fed.advanceMonth(feeSeats, fee.getCohorts(), feePeople, feeWages, 0, 0);
            feeTwins[t] = new double[] { willingNow, affordNow, fed.cohortsInFlight(degree)[degree.months() - 1], fed.getSubsidy(), fed.getFees() };
        }
        fed.restore(feeOpening);

        System.out.printf("   free tuition: %,.1f enrol (willing %.2f)    full price: %,.1f (willing %.2f), of a pool of %,.0f%n",
                feeTwins[0][2], feeTwins[0][0], feeTwins[1][2], feeTwins[1][0], feePool);
        System.out.printf("   and the bill:  $%,.1fk forgone     $%,.1fk forgone, $%,.1fk paid at the door%n",
                feeTwins[0][3], feeTwins[1][3], feeTwins[1][4]);

        assertTrue("fixture: seats stand for the whole pool, so they cannot bind the intake, and the pool is there",
                feePool > 0 && feeSeats[degree.ordinal()] - fed.studentBody(degree) >= feePool * Education.ENROLMENT_RATE);
        assertTrue("fixture: the free place is worth going for and is affordable, and the paid one is dearer",
                feeTwins[0][0] > 0 && feeTwins[0][1] == 1 && feeTwins[1][1] < feeTwins[0][1] && feeTwins[0][2] > 0);
        assertTrue("paying for it yourself keeps people out", feeTwins[0][2] > feeTwins[1][2] && feeTwins[0][0] > feeTwins[1][0]);
        assertTrue("...and free education costs the city more",
                feeTwins[0][3] > feeTwins[1][3]);

        /* ============ 9. IT SURVIVES A SAVE ============

           A licence took seven years to acquire and nothing in a closing
           balance reproduces it.
           ================================================================= */
        System.out.println("\n--- through a save ---");

        Path root = TempDirs.create("education");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));

        Game lived = city(files);
        quietly(() -> {
            schools(lived);
            build(lived, "Medical School", 1);
            lived.getEducation().setTuitionSubsidy(.8);
            lived.simulateMonths(180);
        });

        double[] licencesBefore = lived.getPopulationManager().getLicensedHeads().clone();
        double[] taughtBefore = lived.getEducation().getEverGraduated().clone();
        double subsidyBefore = lived.getEducation().getTuitionSubsidy();

        assertTrue("the city saved", lived.saveGame(1, "education").ok);

        Game back = new Game(files);
        quietly(() -> back.loadGameSave(1));

        double[] licencesAfter = back.getPopulationManager().getLicensedHeads();
        double[] taughtAfter = back.getEducation().getEverGraduated();

        boolean sameLicences = true;
        for (int i = 0; i < licencesBefore.length; i++) {
            if (Math.abs(licencesBefore[i] - licencesAfter[i]) > 1e-9) sameLicences = false;
        }
        boolean sameTaught = true;
        for (int i = 0; i < taughtBefore.length; i++) {
            if (Math.abs(taughtBefore[i] - taughtAfter[i]) > 1e-9) sameTaught = false;
        }

        System.out.printf("   %,.0f doctors before, %,.0f after%n",
                licencesBefore[JobType.UNIV_DOCTOR.ordinal()],
                licencesAfter[JobType.UNIV_DOCTOR.ordinal()]);

        assertTrue("the fixture actually licensed somebody",
                licencesBefore[JobType.UNIV_DOCTOR.ordinal()] > 0);
        assertTrue("every licence came back", sameLicences);
        assertTrue("...and the running totals with them", sameTaught);
        assertTrue("...and the tuition policy the player chose",
                Math.abs(back.getEducation().getTuitionSubsidy() - subsidyBefore) < 1e-9);

        // And the students part way through, who are the pipeline itself.
        boolean sameStudents = true;
        double inFlight = 0;
        for (EducationType type : EducationType.values()) {
            if (!type.isAdult()) continue;
            inFlight += lived.getEducation().studentBody(type);
            if (Math.abs(lived.getEducation().studentBody(type)
                    - back.getEducation().studentBody(type)) > 1e-6) sameStudents = false;
        }
        System.out.printf("   %,.0f students in flight before the save%n", inFlight);
        assertTrue("fixture: somebody is part way through a course", inFlight > 10);
        assertTrue("...and every student came back", sameStudents);
        assertTrue("...and they are out of the supply on both sides",
                Math.abs(lived.getPopulationManager().getStudyingTotal()
                        - back.getPopulationManager().getStudyingTotal()) < 1e-6
                && back.getPopulationManager().getStudyingTotal() > 10);

        /* ============ 9b. THE WAIT IS REAL ============

           A university built today is graduates in four years, not this
           month. The steady-state throughput was always right; the lag was
           missing until 2026-09-06, and a mechanic whose whole character is
           the wait has to be measured on the wait.
           ================================================================= */
        System.out.println("\n--- the wait is real ---");

        /*
         * THE COURSE'S MONTHS, STEPPED (FS16). A town six months old with its diploma band set wide (WAIT_POOL_SHARE) and no school
         * (townBuilt()), a university built, and ONE month lived: that month's intake is the only cohort in the building, at the back of
         * the queue, and the wait is the course's own length (EducationType.months()) stepped by hand, the pipeline's own month
         * (Education.advanceMonth() with no places moves the queue and graduates the front). It was a city played 120 months with
         * schools for the diploma-holders it waited on, and then the course and twelve more months.
         */
        Game waits = townBuilt(false, false);
        quietly(() -> {
            double[] waitHeads = waits.getPopulationManager().getSkilledHeads().clone();
            waitHeads[WageBand.DIPLOMA.ordinal()] = WAIT_POOL_SHARE * waits.getPopulationManager().getWorkforce();
            waits.getPopulationManager().restoreSkilledHeads(waitHeads);
            build(waits, "University", 1);
            waits.simulateMonths(1);
        });
        Education we = waits.getEducation();
        int course = EducationType.UNIVERSITY.months();
        double peakStudents = we.studentBody(EducationType.UNIVERSITY);
        double[] taken = we.cohortsInFlight(EducationType.UNIVERSITY);
        double supplyOut = waits.getPopulationManager().getStudyingTotal();
        int firstGraduation = -1;
        double graduated = 0;
        for (int m = 1; m <= course; m++) {
            we.advanceMonth(null, null, null, null, 0, 0);
            double leaving = we.getGraduates()[WageBand.UNIVERSITY.ordinal()];
            if (firstGraduation < 0 && leaving > 0) {
                firstGraduation = m;
                graduated = leaving;
            }
        }
        System.out.printf("   course %d months; first graduates in month %d; peak %,.0f students%n",
                course, firstGraduation, peakStudents);
        assertTrue("fixture: people enrolled", peakStudents > 10 && taken[course - 1] == peakStudents);
        assertTrue("nobody graduates before the course is over",
                firstGraduation < 0 || firstGraduation >= course);
        assertTrue("...and somebody graduates once it is",
                firstGraduation == course && Math.abs(graduated - peakStudents) < 1e-9);
        assertTrue("...while the students were out of the supply",
                supplyOut > 10 && Math.abs(supplyOut - peakStudents) < 1e-9);

        /* ============ 10. AND THE TREASURY PAYS FOR IT ============ */
        System.out.println("\n--- and it is on the city's books ---");

        Education le = lived.getEducation();
        EconomyManager lm = lived.getEconomyManager();
        System.out.printf("   bill $%,.1fk (%,.0f wages + %,.0f upkeep + %,.0f tuition),"
                + " fees $%,.1fk%n",
                le.getGrossCost(), le.getPayroll(), le.getUpkeep(), le.getSubsidy(),
                le.getFees());

        assertTrue("the schools cost something", le.getGrossCost() > 0);
        assertTrue("...charged to the treasury",
                Math.abs(lm.getEducationBill() - le.getGrossCost()) < 1e-9);
        assertTrue("...and on the national accounts' expenditure",
                Math.abs(lm.getNationalAccounts().getEducationSpending()
                        - le.getGrossCost()) < 1e-9);
        assertTrue("it never pays for itself, which is the point",
                le.getNetCost() > 0);

        /* ---- and the subsidy is forgone revenue, not a second cheque ----

           getGrossCost() used to be payroll + upkeep + citySubsidyPaid, so the
           city paid the teachers and was then billed again for the fees it had
           waived. It read $17.4M on slot 7 where wages and buildings less what
           households actually paid gives $14.2M. Worse, the money moved: the
           treasury was debited a subsidy that reached nobody, and MoneyAudit
           could not see it because households sit outside its pool.

           Pinned two ways - the identity, and the dial. Moving the subsidy
           must change what the city RECOVERS and leave what it SPENDS alone. */
        assertTrue("the bill is wages and buildings, and nothing else",
                Math.abs(le.getGrossCost() - (le.getPayroll() + le.getUpkeep())) < 1e-9);
        assertTrue("...so net cost is that, less the fees households paid",
                Math.abs(le.getNetCost()
                        - (le.getPayroll() + le.getUpkeep() - le.getFees())) < 1e-9);

        Game cheap = city(null);
        Game dear  = city(null);
        quietly(() -> {
            schools(cheap); cheap.getEducation().setTuitionSubsidy(0.9);
            cheap.simulateMonths(120);
            schools(dear);  dear.getEducation().setTuitionSubsidy(0.1);
            dear.simulateMonths(120);
        });
        Education ce = cheap.getEducation(), de = dear.getEducation();
        System.out.printf("   subsidy 90%%: spends $%,.0f, recovers $%,.0f"
                + "   |   subsidy 10%%: spends $%,.0f, recovers $%,.0f%n",
                ce.getGrossCost(), ce.getFees(), de.getGrossCost(), de.getFees());
        assertTrue("a generous dial collects less at the door",
                ce.getFees() < de.getFees());
        assertTrue("...and the subsidy it forgave is the larger one",
                ce.getSubsidy() > de.getSubsidy());

        /* ============ 11. THE UNSKILLED BAND IS A REPORT CARD ============

           The other half of the 2026-09-07 migration change, and the half that
           belongs here rather than in LabourCheck. Nobody moves to this city
           without a high school diploma - the world has universal high school
           (WageBand.arrivalCeiling). So the only adults in the NONE band are
           the ones this city failed to put through school: children who aged
           out of the teen band while the high schools were full or missing.

           Which makes the unskilled share a direct read on the schools, and
           this asserts exactly that: the same city, same jobs, same everything,
           schooled and unschooled.

           SINCE 0.7.18 SOME DO ARRIVE WITHOUT A DIPLOMA, FOR THE WAGE (Jerus:
           "allow arrivals without a diploma when the unskilled wage is high";
           WageBand.arrivalCeiling()), and a schooled city short of labourers
           buys some. The claim here is about the schools, not the migrants, so
           the pair are played with unskilled arrivals held closed
           (Migration.holdArrivals(), harnesses only) and every assertion below
           keeps its premise and its factor. The new rule is asserted apart, on
           the same two cities played again with arrivals open: nobody arrives
           unskilled while the city pays the going rate for them, and a city
           paying over it buys some.
           ================================================================= */
        System.out.println("\n--- the unskilled band is a report card on the schools ---");

        /*
         * THE TWO TOWNS, ONE MONTH, AND THE FLOW (FS16). The report card was read off two cities played 300 months, as a stock: the
         * unskilled band's share of the workforce and its headcount, which growth diluted (the history of this line is above). Nobody
         * arrives without a diploma, so the only unskilled adults a city makes are the school leavers it did not teach; the stock was that
         * flow's sum. Caused: two towns six months old, one with no school and one with the ladder (townBuilt()), the unskilled arrivals
         * held in both (Migration.holdArrivals()), lived one more month, and the flow read off it: the month's school leavers (the teens
         * over the months they stay, Education.diplomas() at a coverage and a share who can pay of one), the ones the high schools handed a
         * diploma (getNewDiplomas()), and the rest, who enter the workforce unskilled.
         */
        Game bareTown = townBuilt(false, false);
        Game taughtTown = townBuilt(true, false);
        quietly(() -> {
            bareTown.getMigration().holdArrivals(WageBand.NONE);
            taughtTown.getMigration().holdArrivals(WageBand.NONE);
            bareTown.simulateMonths(1);
            taughtTown.simulateMonths(1);
        });

        double bareLeavers = Education.diplomas(bareTown.getCohorts().get(AgeBand.TEEN), 1, 1);
        double taughtLeavers = Education.diplomas(taughtTown.getCohorts().get(AgeBand.TEEN), 1, 1);
        double bareEntering = bareLeavers - bareTown.getEducation().getNewDiplomas();
        double taughtEntering = taughtLeavers - taughtTown.getEducation().getNewDiplomas();
        double bareNone = bareEntering / bareLeavers;
        double taughtNone = taughtEntering / taughtLeavers;
        System.out.printf("   no diploma: %.1f%% of the month's school leavers with no schools, %.1f%% with them"
                + "  (%,.2f people a month against %,.2f of %,.1f and %,.1f; basic coverage %.0f%% vs %.0f%%)%n",
                bareNone * 100, taughtNone * 100, bareEntering, taughtEntering, bareLeavers, taughtLeavers,
                bareTown.getEducation().basicCoverage() * 100,
                taughtTown.getEducation().basicCoverage() * 100);

        assertTrue("fixture: the unschooled city really has no basic coverage",
                bareTown.getEducation().basicCoverage() < .05);
        assertTrue("fixture: the schooled one really has some",
                taughtTown.getEducation().basicCoverage() > .5);
        assertTrue("fixture: both towns have school leavers to teach or not", bareLeavers > 0 && taughtLeavers > 0);
        assertTrue("a city with no schools makes its own unskilled adults",
                bareNone > .15 && bareEntering == bareLeavers);
        assertTrue("...and against a city with them it is a factor, not a margin",
                bareEntering > 20 * taughtEntering);
        assertTrue("...and schools are what stop it",
                taughtNone < bareNone * .6);
        assertTrue("nobody arrived unskilled - not one, in either city",
                bareTown.getMigration().getLastArrivalMix()[WageBand.NONE.ordinal()] == 0
                        && taughtTown.getMigration().getLastArrivalMix()[WageBand.NONE.ordinal()] == 0);

        /*
         * ...AND THE NEW RULE, WITH ARRIVALS OPEN (0.7.18), caused (FS16). Two populations fed by hand with the same posts and the same
         * skilled heads, one month of arrivals drawn into each (arrivalsOnce(), as LabourCheck's "who moves in" does): the first has
         * more labourers than labouring posts, the shape of the city the schools have not stopped, so the unskilled wage sits at the going
         * rate; the second has fewer, the shape of the city they have, so its wage is over it. At the going rate nobody arrives without a
         * diploma; over it, some do. It was the two cities of the pair played again for 300 months with arrivals open, read month by month.
         */
        long[] labouringPosts = new long[JobType.values().length];
        labouringPosts[JobType.NO_DIPLOMA.ordinal()] = 3_300;
        labouringPosts[JobType.DIPLOMA.ordinal()] = 500;
        labouringPosts[JobType.COLLEGE_HEALTH.ordinal()] = 40;
        labouringPosts[JobType.COLLEGE_BUSINESS.ordinal()] = 30;
        labouringPosts[JobType.COLLEGE_ENGINEERING.ordinal()] = 30;
        labouringPosts[JobType.UNIV_SCIENCE.ordinal()] = 20;
        labouringPosts[JobType.UNIV_POLICY.ordinal()] = 20;
        double[] skilledHeads = new double[WageBand.values().length];
        skilledHeads[WageBand.DIPLOMA.ordinal()] = 600;
        skilledHeads[WageBand.COLLEGE.ordinal()] = 100;
        skilledHeads[WageBand.UNIVERSITY.ordinal()] = 40;
        PopulationManager plentyPeople = LabourCheck.handFed(PLENTY_OF_LABOURERS, skilledHeads, labouringPosts, new double[JobType.values().length]);
        PopulationManager scarcePeople = LabourCheck.handFed(SCARCE_OF_LABOURERS, skilledHeads, labouringPosts, new double[JobType.values().length]);
        LabourMarket plentyWages = LabourCheck.pricedOn(plentyPeople);
        LabourMarket scarceWages = LabourCheck.pricedOn(scarcePeople);
        Migration plentyArrivals = LabourCheck.arrivalsOnce(plentyWages, plentyPeople);
        Migration scarceArrivals = LabourCheck.arrivalsOnce(scarceWages, scarcePeople);
        double plentyNone = plentyArrivals.getLastArrivalMix()[WageBand.NONE.ordinal()];
        double scarceNone = scarceArrivals.getLastArrivalMix()[WageBand.NONE.ordinal()];
        System.out.printf("   arrivals open: unskilled premium %.2f with %,.0f labourers for %,d posts, %.2f of %.1f arrivals without a diploma;"
                + " premium %.2f with %,.0f labourers, %.2f of %.1f arrivals without one%n",
                plentyWages.bandPremium(WageBand.NONE), plentyPeople.workforceByBand()[WageBand.NONE.ordinal()],
                labouringPosts[JobType.NO_DIPLOMA.ordinal()], plentyNone, plentyArrivals.getLastArrivals(),
                scarceWages.bandPremium(WageBand.NONE), scarcePeople.workforceByBand()[WageBand.NONE.ordinal()],
                scarceNone, scarceArrivals.getLastArrivals());
        assertTrue("fixture: the first town pays its labourers no more than the going rate, and the second over it",
                plentyWages.bandPremium(WageBand.NONE) <= 1 && Migration.reach(plentyWages.bandPremium(WageBand.NONE)) == 0
                        && scarceWages.bandPremium(WageBand.NONE) > 1 && Migration.reach(scarceWages.bandPremium(WageBand.NONE)) > 0);
        assertTrue("fixture: the open pair spent months at the going rate and months over it, with somebody arriving in both",
                plentyArrivals.getLastArrivals() > 0 && scarceArrivals.getLastArrivals() > 0);
        assertTrue("nobody arrives unskilled into a city paying the going rate", plentyNone == 0);
        assertTrue("...and a city paying over it for them buys some", scarceNone > 0);

        /* ============ 12. THE QUEUE FOR A JOB INCLUDES THE OVERQUALIFIED ============

           Jerus, 2026-09-07: "demand isn't just those who don't have a diploma
           but also those left over from above tiers." Right, and it was half
           true: LabourMarket had always priced a band's tightness against
           supplyByBand(), cascade included, but Migration's opportunity term
           read the band's OWN workers - so a city whose colleges had flooded
           the diploma jobs with graduates showed an incoming diploma-holder a
           wide-open market, because the people already holding those jobs were
           filed one band up. The price said full and the opportunity said
           empty, out of the same city in the same month.

           ==================================================================== */
        qualificationQueue();

        /* ============ 13. THE GRANT IS A MENU ============

           Jerus, 2026-09-21: "grants its just a menu where you can choose
           between a fixed amount, or a percentage of last month's surplus, or
           a % as it is now of living costs, or a % of tuition." Four bases,
           one rule (TaxPolicy.grantBill), and the default basis at the
           default share has to be the bill it always was to the bit - the
           seed-0 playtest is byte-identical on it, and this is the same fact
           asserted where it can name itself.

           REWRITTEN FOR 0.7.19, because Jerus replaced the rule the first two
           assertions encoded ("Grant follows prices": "The student grant
           follows the cost of living ... instead of the unskilled wage"). Old:
           "a new city grants a share of the unskilled wage, the founding rule"
           and "...at that basis and share the bill is bit for bit the founding
           expression" (students x DEFAULT_STUDENT_GRANT_SHARE x the unskilled
           wage). New: a new city grants a FIXED real amount, and the bill is
           students x DEFAULT_FIXED_GRANT x the price index, to the bit; and in
           a city at founding - the index at one, the wage PayTier's - it is
           the old default's bill, which is the brief's "set so that at
           founding it equals today's default", asserted on a real city rather
           than on the constant. A FIXED grant pays the amount at the price
           index, where it paid the amount.
           ================================================================= */
        System.out.println("\n--- the grant, on four bases ---");

        /*
         * THE TOWN, SIX MONTHS OLD WITH ITS STUDENTS PUT IN (FS16). Not a city played to month 150, whose students and whose price level were
         * whatever it had grown to: a town of the schools sections (townBuilt()) into whose university GRANT_STUDENTS are put (seeded()),
         * and the expected price level set to GRANT_EXPECTED_LEVEL (Expectations.restore() with the level's slot written, on a basket PriceIndex.restore() says is based), the two
         * premises the bill below reads. The first month is the one the opening bill is struck on.
         */
        Game menu = townBuilt(true, false);
        quietly(() -> {
            seeded(menu, EducationType.UNIVERSITY, GRANT_STUDENTS, EducationType.UNIVERSITY.months());
            double[] expectations = menu.getExpectations().toSaveArray();
            expectations[3] = GRANT_EXPECTED_LEVEL;   // the level's slot: credibility, smoothed, expected, level, seeded, lean, struck, step
            menu.getExpectations().restore(expectations);
            double[] basket = menu.getPriceIndex().toSaveArray();
            basket[0] = 1;   // the slot that says the basket is based: until it is, every month puts the level back to one (Expectations.takeMonth())
            menu.getPriceIndex().restore(basket);
        });
        assertTrue("fixture: the students are in the books, the basket is based and the level is the one set",
                menu.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT) >= GRANT_STUDENTS && menu.getPriceIndex().isBased()
                        && menu.getExpectations().getExpectedLevel() == GRANT_EXPECTED_LEVEL);
        // The bill the month will strike, on the students it opens with: it is
        // struck and paid at the top of the month since 0.7.1, where the
        // students are credited it, so it is read before the month runs.
        double openingBill = menu.studentGrantBill();
        quietly(() -> menu.simulateMonths(1));
        TaxPolicy dials = menu.getEconomyManager().getTaxPolicy();
        EconomyManager mm = menu.getEconomyManager();
        double students = menu.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        double wage = menu.getUnskilledWage();
        assertTrue("fixture: somebody is studying, and the wage is a wage", students > 10 && wage > 0);

        // REWRITTEN FOR 0.7.42 (the anchor, spec-inflation.md 2.3): a FIXED
        // grant is real against the EXPECTED price level, like every money
        // constant, where it was real against the price index.
        double index = menu.getExpectations().getExpectedLevel();
        assertTrue("a new city grants a fixed real amount, the grant that follows prices (0.7.19)",
                dials.getGrantBasis() == TaxPolicy.GrantBasis.FIXED
                        && dials.getGrantAmount() == TaxPolicy.DEFAULT_FIXED_GRANT
                        && dials.getStudentGrantShare() == 0);
        assertTrue("...and the bill is the students, the amount and the expected price level, bit for bit",
                menu.studentGrantBill() == students * TaxPolicy.DEFAULT_FIXED_GRANT * index);
        assertTrue("fixture: prices here are expected off founding, so the level is a factor and not a one",
                Math.abs(index - 1) > 1e-6);
        // ...and at founding prices it is the old default's bill at the
        // founding wage: a young city whose basket is not based yet (the
        // index is one) grants its first students what the wage share did of
        // PayTier's unskilled wage. (FS16: caused. The city is the founding's own, no month
        // played, with its students put in (seeded()), where it was played a month at a time,
        // bounded, until somebody was studying.)
        Game founded = city(GameFiles.scratch("educheck-grant-founded"));
        quietly(() -> seeded(founded, EducationType.UNIVERSITY, GRANT_STUDENTS, EducationType.UNIVERSITY.months()));
        double foundedStudents = founded.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        assertTrue("fixture: a young city with students, its prices still at founding (an index of one)",
                foundedStudents >= 1 && founded.getPriceIndex().getIndex() == 1);
        double foundedFixed = founded.studentGrantBill();
        double foundedShare = foundedStudents * TaxPolicy.DEFAULT_STUDENT_GRANT_SHARE * PayTier.UNSKILLED.getMonthlyWage();
        System.out.printf("   at founding prices: %,.1f students, the fixed grant's bill $%,.4fk against the old wage share's at the founding wage $%,.4fk%n",
                foundedStudents, foundedFixed, foundedShare);
        assertTrue("...where the fixed grant's bill is the old wage-share default's at the founding wage, to a part in a billion",
                Math.abs(foundedFixed - foundedShare) <= 1e-9 * foundedShare);
        assertTrue("...which is the bill the month struck and the treasury carries",
                mm.getStudentGrants() == openingBill);
        assertTrue("...and what the students' row was handed, the same month (0.7.1: it was the"
                + " month before)", menu.getHouseholds().getStudentGrants() == mm.getStudentGrants());

        // FIXED: an amount a student a month, whoever the wage is paid to - to
        // the students the month opens with (0.7.1) - at the price index the
        // month opens on (0.7.19): the grant is struck before the month's own
        // prices are.
        dials.setGrant(TaxPolicy.GrantBasis.FIXED, .4 * PriceLevel.FACTOR);
        double fixedStudents = menu.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        // ...at the expected level the month opens on (0.7.42; the price index from 0.7.19).
        double fixedIndex = menu.getExpectations().getExpectedLevel();
        quietly(() -> menu.simulateMonths(1));
        assertTrue("a fixed grant pays the amount at the expected price level per student",
                PriceLevelCheck.sameMoney(mm.getStudentGrants(), fixedStudents * (.4 * PriceLevel.FACTOR) * fixedIndex)
                        && Math.abs(menu.grantPerStudentUnder(TaxPolicy.GrantBasis.FIXED, .4 * PriceLevel.FACTOR)
                                - .4 * PriceLevel.FACTOR * menu.getExpectations().getExpectedLevel()) < 1e-12);
        StudentHousehold paidStudents = menu.getHouseholdBalance().students();
        assertTrue("...and it reaches the students as their income",
                paidStudents.households() > 0
                        && Math.abs(paidStudents.disposable() * paidStudents.households()
                                - fixedStudents * .4 * PriceLevel.FACTOR * fixedIndex) < 1e-6);
        TaxPolicy reformed = new TaxPolicy();
        reformed.setGrant(TaxPolicy.GrantBasis.FIXED, .4 * PriceLevel.FACTOR);
        reformed.setStudentLoanRate(.05);
        reformed.setTuitionScale(2.5);
        reformed.redenominate(.01);
        assertTrue("...and a currency reform scales it, because it is money",
                Math.abs(reformed.getGrantAmount() - .004 * PriceLevel.FACTOR) < 1e-15);
        assertTrue("...while the loan rate and the tuition scale, being ratios, stay",
                reformed.getStudentLoanRate() == .05 && reformed.getTuitionScale() == 2.5);
        TaxPolicy shares = new TaxPolicy();
        shares.setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, .5);
        shares.redenominate(.01);
        assertTrue("...and a share of tuition does not move either",
                shares.getGrantAmount() == .5);
        assertTrue("the fixed ceiling is an unskilled wage at founding prices",
                new TaxPolicy().maxGrantAmount(TaxPolicy.GrantBasis.FIXED)
                        == TaxPolicy.MAX_FIXED_GRANT_WAGES * PayTier.UNSKILLED.getMonthlyWage());

        // SURPLUS_SHARE: a share of LAST month's surplus as one pool, split
        // over this month's students, and read from where the bridge reads it.
        // The fixture city runs a deficit on three hospitals and forty-seven
        // schools, so the income tax goes up until the bridge shows a surplus
        // - the condition has to be caused, not stood next to.
        // WN3: on the world's band (the Random path) the city is a smaller one - 16,400 people at month 150 against 20,700 on the
        // literals - and the 50% tax's surplus is a first month's: business tax falls with the households' demand, $5.2k at the
        // first month, $1.8k at the third, and by the third month of this run (after the grants above) a deficit. The condition is
        // caused by stepping to it, a month at a time and bounded, as the grant section's students are (above).
        dials.setIncomeTaxRate(.5);
        // FS16: and the rest of the bridge's revenue at its ceiling or near it, because a town six months old runs a deficit of $0.3M to $0.5M a month that the income
        // tax alone does not close: the property tax at its ceiling, the pension contributions and the health premium raised.
        dials.setPropertyTaxRate(TaxPolicy.MAX_PROPERTY_TAX);
        dials.setContributionRate(SURPLUS_CONTRIBUTION_RATE);
        dials.setHealthPremiumRate(SURPLUS_HEALTH_PREMIUM);
        for (int m = 0; m < 3; m++) {
            quietly(() -> menu.simulateMonths(1));
            if (menu.getTreasurySurplus() > 0) break;
        }
        double surplusBefore = menu.getTreasurySurplus();
        assertTrue("fixture: last month ran a surplus, on the bridge", surplusBefore > 0);
        dials.setGrant(TaxPolicy.GrantBasis.SURPLUS_SHARE, .10);
        quietly(() -> menu.simulateMonths(1));
        double poolStudents = menu.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        System.out.printf("   last month's surplus $%,.1fk, a tenth of it $%,.1fk over %,.0f students%n",
                surplusBefore, .10 * Math.max(0, surplusBefore), poolStudents);
        assertTrue("a surplus share pays a tenth of the surplus the bridge showed, as one pool",
                mm.getStudentGrants() == .10 * Math.max(0, surplusBefore));
        assertTrue("...split evenly over this month's students",
                poolStudents > 0 && Math.abs(menu.grantPerStudentUnder(TaxPolicy.GrantBasis.SURPLUS_SHARE, .10)
                        - .10 * Math.max(0, menu.getTreasurySurplus()) / poolStudents) < 1e-9);
        assertTrue("a deficit month pays nothing",
                TaxPolicy.grantBill(TaxPolicy.GrantBasis.SURPLUS_SHARE, .5, 100, wage, 1, -1_000, 50) == 0);
        assertTrue("...and so does a surplus with nobody to split it over",
                TaxPolicy.grantBill(TaxPolicy.GrantBasis.SURPLUS_SHARE, .5, 0, wage, 1, 1_000, 0) == 0);

        // TUITION_SHARE: a share of each student's OWN course fee, at today's price.
        dials.setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, .5);
        Education me = menu.getEducation();
        double bodyAtOne = me.studentBodyTuition();
        double halfOfTuition = menu.studentGrantBillUnder(TaxPolicy.GrantBasis.TUITION_SHARE, .5);
        assertTrue("a tuition share is half of what the student body is charged",
                bodyAtOne > 0 && halfOfTuition == .5 * bodyAtOne);
        double perCourse = 0;
        for (EducationType type : EducationType.values()) {
            if (type.isAdult()) perCourse += me.studentBody(type) * me.feeFor(type);
        }
        assertTrue("...each student at their own course's fee",
                Math.abs(bodyAtOne - perCourse) < 1e-9);
        // The scale, told to the schools as Game tells it, doubles the body's
        // tuition before anybody new enrols...
        dials.setTuitionScale(2);
        me.setTuitionScale(2);
        double bodyAtTwo = me.studentBodyTuition();
        assertTrue("...and it follows the tuition scale: at x2 the body's tuition is double",
                Math.abs(bodyAtTwo - 2 * bodyAtOne) < 1e-9);
        // ...and the month strikes its bill from exactly that figure, before
        // the education step moves the body on.
        // REWRITTEN FOR 0.7.42 (the anchor): the tuition table is a money
        // constant, struck at the expected price level at the TOP of every
        // month (Game.restrikeMoneyConstants()), so the press re-strikes it
        // from the level the figure above was read at to the level the last
        // month ended on before it strikes the bill - the figure times the
        // level's step, to the rounding of the two strikes. It was the figure.
        double levelBefore = menu.getExpectations().getExpectedLevel();
        double struckBefore = menu.getExpectations().getStruckLevel();
        quietly(() -> menu.simulateMonths(1));
        assertTrue("fixture: the expected level stood a step past the table's, so the press re-struck it",
                levelBefore > struckBefore);
        double restruck = .5 * bodyAtTwo * levelBefore / struckBefore;
        assertTrue("...so the bill the month struck was half of the scaled tuition, re-struck at the month's level",
                Math.abs(mm.getStudentGrants() - restruck) <= 1e-12 * restruck);
        dials.setTuitionScale(TaxPolicy.DEFAULT_TUITION_SCALE);
        dials.setStudentGrantShare(TaxPolicy.DEFAULT_STUDENT_GRANT_SHARE);
        assertTrue("the wage share puts the old founding basis back",
                dials.getGrantBasis() == TaxPolicy.GrantBasis.WAGE_SHARE
                        && dials.getStudentGrantShare() == TaxPolicy.DEFAULT_STUDENT_GRANT_SHARE);

        tuitionGrantWithNobody();
        wagesToAnEmptyRow();
        backPayWithNobody();

        /* ============ 14. THE LOAN'S RATE ============

           Jerus: "the money is withdrawn from the treasury and then later
           when they pay it back it's added back, and you get the interest if
           there is any." The Canadian shape: nothing while they study,
           interest on a graduate's balance during repayment, the instalment
           unchanged, the interest the treasury's as revenue and the principal
           the journal's. And a prisoner's loan frozen with the rest of their
           debts - the 2026-09-14 finding, fixed in its own two overrides.
           ================================================================= */
        System.out.println("\n--- the loan, at a rate ---");

        int R = HouseholdBalance.ROWS;
        int unskilled = PayTier.UNSKILLED.ordinal();
        HouseholdBalance[] twins = new HouseholdBalance[3];   // never told a rate, told 0, told 5%
        Household[] families = new Household[3];
        double[] owedEach = new double[3];
        boolean studentsBorrowedFree = true, graduatesPaid = true;
        for (int t = 0; t < 3; t++) {
            HouseholdBalance grad = new HouseholdBalance();
            if (t == 1) grad.setStudentLoanRate(0);
            if (t == 2) grad.setStudentLoanRate(.05);
            double[] studentsIn = { 10 };
            double[] singlesIn = { 0 };
            grad.setOutsideCensus(c -> c instanceof StudentHousehold ? studentsIn[0] : 0);
            double[] payG = new double[R];
            grad.advanceMonth((s, tier) -> 0, payG, .1, new double[R], new double[R], .3, .05, 1);
            owedEach[t] = grad.students().studentDebt();
            if (!(owedEach[t] > 0) || grad.students().studentInterest() != 0) studentsBorrowedFree = false;
            studentsIn[0] = 0;
            singlesIn[0] = 10;
            double[] payW = new double[R];
            payW[unskilled] = 10 * 3.460 * PriceLevel.FACTOR;
            // ...in a home their take-home covers with the interest at 5% (REV-HL2's dry run): at the students' .1 the rent was past the
            // pay (0.0896), and since HL2 a graduate short of its fixed bills keeps part of its instalment owed (BankCheck 6b).
            grad.advanceMonth((s, tier) -> s == FamilyStructure.SINGLE_ADULT && tier == PayTier.UNSKILLED
                    ? singlesIn[0] : 0, payW, .05, new double[R], new double[R], .3, .05, 1);
            if (grad.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).unfunded() != 0) graduatesPaid = false;
            twins[t] = grad;
            families[t] = grad.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        }
        assertTrue("fixture: the students borrowed, and were charged nothing for it while they studied - at any rate",
                studentsBorrowedFree);
        assertTrue("fixture: the graduates' take-home covers their rent, their instalment and, at 5%, its interest", graduatesPaid);
        assertTrue("a balance never told a rate is interest free, as it always was",
                families[0].studentInterest() == 0
                        && families[0].studentRepaid() == owedEach[0] / Household.STUDENT_LOAN_MONTHS);
        assertTrue("at 0% the repayment, the balance and the month are bit for bit what they were",
                families[1].studentRepaid() == families[0].studentRepaid()
                        && families[1].studentDebt() == families[0].studentDebt()
                        && families[1].afterFixed() == families[0].afterFixed()
                        && families[1].studentInterest() == 0);
        double interestDue = owedEach[2] * .05 / 12;
        assertTrue("at 5% a graduate is charged the month's interest on the balance",
                Math.abs(families[2].studentInterest() - interestDue) < 1e-12);
        assertTrue("...on top of the same principal as before",
                families[2].studentRepaid() == families[0].studentRepaid());
        assertTrue("...so the balance falls exactly as it did",
                families[2].studentDebt() == families[0].studentDebt());
        assertTrue("...and the month is poorer by exactly the interest",
                Math.abs((families[0].afterFixed() - families[2].afterFixed()) - interestDue) < 1e-12);
        assertTrue("the city's interest is every graduate's, summed",
                Math.abs(twins[2].totalStudentInterest() - 10 * interestDue) < 1e-9
                        && twins[0].totalStudentInterest() == 0);
        assertTrue("...and the principal repaid is what it was",
                twins[2].totalStudentRepaid() == twins[0].totalStudentRepaid());
        assertTrue("a screen asking what 5% would bring in gets the graduates' balances at the rate over twelve",
                twins[0].studentInterestAt(.05) > 0
                        && Math.abs(twins[0].studentInterestAt(.05) - twins[0].totalGraduateDebt() * .05 / 12) < 1e-9
                        && twins[0].totalGraduateDebt() == twins[0].totalStudentDebt());

        // A prisoner's loan is frozen: no instalment and no interest, and the
        // balance is carried, not forgiven.
        HouseholdBalance inside = twins[2];
        double[] singlesNow = { 5 };
        double[] prisonersNow = { 5 };
        inside.setOutsideCensus(c -> c instanceof PrisonerHousehold ? prisonersNow[0] : 0);
        double[] payHalf = new double[R];
        payHalf[unskilled] = 5 * 3.460 * PriceLevel.FACTOR;
        inside.advanceMonth((s, tier) -> s == FamilyStructure.SINGLE_ADULT && tier == PayTier.UNSKILLED
                ? singlesNow[0] : 0, payHalf, .1, new double[R], new double[R], .3, .05, 1);
        PrisonerHousehold jailed = inside.prisoners();
        double carriedIn = jailed.studentDebt();
        assertTrue("fixture: five graduates went to prison and their loans went with them",
                jailed.households() == 5 && carriedIn > 0);
        assertTrue("a prisoner's student loan is frozen: nothing comes off it inside",
                jailed.studentRepaid() == 0);
        assertTrue("...and nothing is charged on it, whatever the rate",
                jailed.studentInterest() == 0 && jailed.studentInterestAt(.15) == 0);
        inside.advanceMonth((s, tier) -> s == FamilyStructure.SINGLE_ADULT && tier == PayTier.UNSKILLED
                ? singlesNow[0] : 0, payHalf, .1, new double[R], new double[R], .3, .05, 1);
        assertTrue("...so a month later they owe exactly what they came in with",
                jailed.studentDebt() == carriedIn);
        assertTrue("...while the graduates still outside kept paying, interest and all",
                families[2].studentInterest() > 0 && families[2].studentRepaid() > 0);

        // And in a city: the interest lands in the treasury as revenue, to the
        // penny, on the revenue list, and the journal's line keeps the principal.
        //
        // AT A GRANT THAT DOES NOT COVER LIVING. At the founding share of the
        // wage this fixture's students' grant and savings cover their rent,
        // their fees and their food, and in its first draft nobody drew the
        // loan. (The seed-0 playtest's "student loans owed $0k" says nothing
        // either way: it never builds a school. With schools, some seeds do
        // borrow at the founding grant.) A fixture must cause the condition:
        // fifty dollars a month does, and the graduates carry the difference.
        GameFiles loanFiles = GameFiles.scratch("educheck-loan");
        Game lender = city(loanFiles);
        lender.getEconomyManager().getTaxPolicy().setGrant(TaxPolicy.GrantBasis.FIXED, .05 * PriceLevel.FACTOR);
        held(lender);
        quietly(() -> { schools(lender); lender.simulateMonths(TOWN_MONTHS - 1); });
        /*
         * ...AND THE STUDENTS PUT IN, THREE MONTHS TO THE GRADUATES' LOANS (FS16, caused). Not a city played on to a month that happens to
         * lend (revised 0.7.19, which played it on a month at a time, bounded at two years, because month 150 of the fixture lent nothing
         * though its graduates owed $28M). The town is six months old, its schools staffed, and two cohorts are put into the university
         * (seeded()): LOAN_STAYING_STUDENTS with the course before them and LOAN_FINISHING_STUDENTS in their last month. The first month
         * the students borrow at the $50 grant and the finishers finish; the Game reads who finished at the top of the next month and the census
         * carries their share of the students' loans to the working families (HouseholdBalance.setGraduates()) the month after, so in the third
         * the graduates owe the treasury, and the students who stayed borrow again.
         */
        quietly(() -> {
            seeded(lender, EducationType.UNIVERSITY, LOAN_STAYING_STUDENTS, EducationType.UNIVERSITY.months());
            seeded(lender, EducationType.UNIVERSITY, LOAN_FINISHING_STUDENTS, 1);
            lender.simulateMonths(3);
        });
        assertTrue("fixture: at a $50 grant the students borrowed, and the graduates owe the treasury",
                lender.getHouseholdBalance().totalGraduateDebt() > 0
                        && lender.getStudentLoansLent() > 0);
        lender.getEconomyManager().getTaxPolicy().setStudentLoanRate(.05);
        quietly(() -> lender.simulateMonths(1));
        HouseholdBalance lb = lender.getHouseholdBalance();
        NationalAccounts ln = lender.getEconomyManager().getNationalAccounts();
        double interestPaid = lb.totalStudentInterest();
        System.out.printf("   graduates owe $%,.1fk; a month at 5%% brought in $%,.3fk of interest, $%,.1fk of principal%n",
                lb.totalGraduateDebt(), interestPaid, lender.getStudentLoansRepaid());
        assertTrue("the graduates paid interest this month", interestPaid > 0);
        assertTrue("...which is the treasury's, to the penny", lender.getStudentLoanInterest() == interestPaid
                && lender.getEconomyManager().getStudentLoanInterest() == interestPaid);
        assertTrue("...as its own revenue line on the national accounts", ln.getStudentLoanInterest() == interestPaid);
        System.out.printf("   the month's capital gains tax $%,.6fk, dividend tax $%,.6fk, unclaimed receipts $%,.6fk%n",
                ln.getCapitalGainsTax(), ln.getDividendTax(), ln.getUnclaimedReceipts());
        assertTrue("...counted in the revenue total",
                Math.abs(ln.getTotalRevenue() - (ln.getTaxBusiness() + ln.getTaxIndustrial() + ln.getTaxSales()
                        + ln.getTaxWage() + ln.getUtilityIncome() + ln.getLandSales() + ln.getPropertyTax()
                        + ln.getContributions() + ln.getEiPremiums() + ln.getHealthFees()
                        + ln.getEducationFees() + ln.getHealthPremiums() + interestPaid
                        // ...and the central bank's profit, a revenue line since 0.7.0 that
                        // this sum left out while the fixture's month happened to remit none
                        // (0.7.8's bank moved the city's month onto one that does).
                        + ln.getCentralBankRemittance()
                        // WN3 (after EM1): ...and the rest of getTotalRevenue()'s lines, which this sum left out while the fixture's month
                        // happened to have none of them - the same mend as the remittance above. On the merged model the city rescues its
                        // bank in month 125 ($42.6M for 3,200 shares, the rescue book) and, by month 150, the stake is worth $738.5M at
                        // EM1's fair value of a bank (its earnings capitalised); the fund pays its transfer on it, a twelfth of
                        // TreasuryFund.TRANSFER_RATE of all it is worth, $1,862k in the month read here, which the total counts (a revenue
                        // line since 0.7.14) and this sum did not. The difference was that line to 13 digits and nothing else.
                        + ln.getFundTransfer() + ln.getMortgagePremiums() + ln.getTransitFares() + ln.getReserveCrudeSold()
                        + ln.getFuelDuty() + ln.getPortDues()
                        // HF1: ...and the last three of getTotalRevenue()'s lines, the same mend again: on HF1's path the month read
                        // here has a capital gains tax (about $44, printed above), which main's month happened to have none of.
                        + ln.getCapitalGainsTax() + ln.getDividendTax() + ln.getUnclaimedReceipts())) < 1e-9);
        assertTrue("...while the journal's line is principal, net of what was lent",
                lender.getStudentLoansRepaid() == lb.totalStudentRepaid()
                        && journalLine(lender, "Lent to students, net of repayments")
                           == lender.getStudentLoansRepaid() - lender.getStudentLoansLent());
        assertTrue("...and the month passed the audit with the interest in it",
                lender.getLastMoneyAudit() != null && Math.abs(lender.getLastMoneyAudit().residual)
                        < MoneyAudit.tolerance(lender.getLastMoneyAudit().moved()));
        assertTrue("...and the ledger was told the city's rate", lb.getStudentLoanRate() == .05);

        /* ============ 15. THE PRICE OF A PLACE ============

           Jerus: "make it so that you can tweak the price of tuition as
           well." The founding table stays; what a seat is charged at is the
           table times the scale, and everything that reads a fee reads the
           scaled one - the household's share, the burden, the treasury's
           revenue and what it forgave, the identity between them - so that a
           poor city at x3 is back in the trap the class header describes and
           at x0 everybody who would go, goes.
           ================================================================= */
        System.out.println("\n--- the price of a place ---");

        Education priced = new Education();
        priced.setTuitionScale(3);
        boolean feesScale = true, pocketScales = true;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            if (priced.feeFor(type) != 3 * Education.foundingTuition(type)) feesScale = false;
            if (Math.abs(priced.outOfPocket(type) - 3 * Education.foundingTuition(type) * (1 - Education.DEFAULT_SUBSIDY)) > 1e-12) pocketScales = false;
            if (priced.feeAtOne(type) != Education.foundingTuition(type)) feesScale = false;
        }
        assertTrue("at x3 every fee is three times the founding table, and the table itself has not moved", feesScale);
        assertTrue("...and so is what a household pays out of pocket", pocketScales);
        assertTrue("at x1 the fee is the founding fee, bit for bit",
                new Education().feeFor(EducationType.UNIVERSITY) == Education.foundingTuition(EducationType.UNIVERSITY));
        priced.setTuitionScale(99);
        assertTrue("the schools clamp the scale to the policy's ceiling",
                priced.getTuitionScale() == TaxPolicy.MAX_TUITION_SCALE);

        /*
         * A POOR CITY WITH THREE UNIVERSITIES AND NO COLLEGE, at five years (EDU1; FS16 causes it below, with the same reasoning).
         * The fixture the rest of this harness uses has six colleges and
         * three universities for a city of twenty thousand, so its seats
         * bind: the price moved the willing share from .76 to .29 and the
         * student body by nobody, because a full school admits as many as
         * graduate whatever the price. Without the colleges the pool is the
         * diploma band, and five years in, the wages are still near the ones
         * the table was struck against - which is what "poor" means here.
         *
         * THREE, NOT ONE, since EDU1 (2026-11-20). One university was
         * willingness-bound at x3 only while the city stayed small; at x1
         * and x0 it was already full at five years. On the chained world
         * prices (CU2, 0.9.130) the city is a sixth larger at month 60
         * (23,011 people at x3, DQ1's merge 19,779) and the diploma band with
         * it (10,482 eligible, 8,857), so x3's intake, still 55% of x1's
         * a month, filled the same seats by month 60: 1,632 enrolled at x3
         * to 1,652 at x1, though the willing share fell from .72 to .35. The
         * trap was all there and the seats hid it. Three universities never
         * fill (the fixture line below, which a single one fails), so the
         * student body is what the willing make of the pool, and the price
         * reaches it.
         */
        /*
         * THE PRICE ON A POOR CITY, FED BY HAND AND LIVED A MONTH (FS16, after EDU1). Not three cities played sixty months to a pool and
         * wages that growth set: the trap is the price over the wage of the people who would pay it (affordability()), and a young
         * town's diploma wage is a scarce town's, a third dearer to the fee than the table was struck against, so a Game town six months
         * old is not poor (its x3 keeps .73 of the willing share it has at x1, not under .6). So the poor city is caused. A population
         * fed by hand with more diploma-holders than diploma posts (handFed(), PRICE_TOWN_DIPLOMAS of PRICE_TOWN_WORKFORCE), its
         * market priced on it (pricedOn()), and three Educations at x1, x3 and x0 fed the same pool, the same seats for all of it and
         * the same wages, each stepped ONE month (advanceMonth()): what is read is the model's own willing share at the three prices
         * and the month's intake, which is the pool times the willing share times the rate, the price's whole work.
         */
        PopulationManager poorPeople = LabourCheck.handFed(PRICE_TOWN_WORKFORCE, priceTownHeads(), priceTownPosts(), new double[JobType.values().length]);
        LabourMarket poorWages = LabourCheck.pricedOn(poorPeople);
        PopulationCohorts poorPyramid = new PopulationCohorts();
        poorPyramid.migrate(LabourCheck.ROOM_TOWN);
        double[] scales = { 1, 3, 0 };
        Education[] poor = { new Education(), new Education(), new Education() };
        double[] enrolled = new double[3];
        double[] willing = new double[3];
        double[] poolHere = new double[3];
        double[] fullest = new double[3];
        for (int k = 0; k < 3; k++) {
            poor[k].setTuitionScale(scales[k]);
            poolHere[k] = poor[k].eligibleFor(EducationType.UNIVERSITY, poorPeople);
            double[] poorSeats = new double[EducationType.values().length];
            poorSeats[EducationType.UNIVERSITY.ordinal()] = poolHere[k];
            willing[k] = poor[k].willingShare(EducationType.UNIVERSITY, poorWages);
            poor[k].advanceMonth(poorSeats, poorPyramid, poorPeople, poorWages, 0, 0);
            enrolled[k] = poor[k].studentBody(EducationType.UNIVERSITY);
            fullest[k] = enrolled[k] / poorSeats[EducationType.UNIVERSITY.ordinal()];
        }
        Education atOne = poor[0], atThree = poor[1], atNone = poor[2];
        System.out.printf("   at university: %,.1f at x1, %,.1f at x3, %,.1f at x0 (willing %.2f / %.2f / %.2f) of a pool of %,.0f;"
                + " fullest %.3f / %.3f / %.3f of the seats%n",
                enrolled[0], enrolled[1], enrolled[2], willing[0], willing[1], willing[2], poolHere[0],
                fullest[0], fullest[1], fullest[2]);
        assertTrue("fixture: the same pool of diploma-holders stands in all three, and it is somebody",
                poolHere[0] > 0 && poolHere[1] == poolHere[0] && poolHere[2] == poolHere[0]);
        assertTrue("the schools charge at the city's scale", atThree.getTuitionScale() == 3 && atNone.getTuitionScale() == 0);
        assertTrue("fixture: the price is what decides here - x3 cuts the willing share, not the seats",
                willing[1] < willing[0] * .6);
        assertTrue("fixture: at x1 and x3 no university filled in the month, so the willing, not the seats, set every intake",
                fullest[0] < 1 && fullest[1] < 1);
        assertTrue("fixture: the month's intake at x1 is somebody", enrolled[0] > 0);
        assertTrue("a poor city at x3 enrols fewer than at x1: the trap is back", enrolled[1] < enrolled[0] * .9);
        boolean everybodyCan = true;
        for (EducationType type : EducationType.values()) {
            if (type.isAdult() && atNone.studyAffordability(type, poorWages) != 1) everybodyCan = false;
        }
        assertTrue("at x0 everybody who would go can afford to", everybodyCan);
        assertTrue("...so everybody the cap lets go, goes",
                willing[2] == Education.MAX_PARTICIPATION && willing[2] > willing[0]);
        assertTrue("...and more than at x3", enrolled[2] > enrolled[1]);
        assertTrue("a free place bills nothing and forgoes nothing", atNone.getFees() == 0 && atNone.getSubsidy() == 0);

        /*
         * ...AND THE WIRING, ON THREE TOWNS OF THE GAME (FS16). What the Game does with the price, read on three towns each six months old
         * with the ladder and three universities built (townBuilt()), the same diploma pool set on each (PRICE_POOL_SHARE of the first
         * town's workforce, restoreSkilledHeads()), the scale told to the city's policy and lived the one month: the schools charge at it,
         * the treasury's fee revenue is the fees the households paid, and forgiven over billed is the subsidy share.
         */
        Game[] priceCities = new Game[3];
        double[] priceCityPools = new double[3];
        quietly(() -> {
            for (int k = 0; k < 3; k++) {
                priceCities[k] = townBuilt(false, false);
                build(priceCities[k], "Elementary School", 14);
                build(priceCities[k], "Middle School", 14);
                build(priceCities[k], "High School", 10);
                build(priceCities[k], "University", 3);
                priceCities[k].getEconomyManager().getTaxPolicy().setTuitionScale(scales[k]);
            }
            double[] heads = priceCities[0].getPopulationManager().getSkilledHeads().clone();
            heads[WageBand.DIPLOMA.ordinal()] = PRICE_POOL_SHARE * priceCities[0].getPopulationManager().getWorkforce();
            for (int k = 0; k < 3; k++) {
                priceCities[k].getPopulationManager().restoreSkilledHeads(heads);
                priceCityPools[k] = priceCities[k].getEducation().eligibleFor(EducationType.UNIVERSITY, priceCities[k].getPopulationManager());
                priceCities[k].simulateMonths(1);
            }
        });
        double[] cityEnrolled = new double[3];
        for (int k = 0; k < 3; k++) cityEnrolled[k] = priceCities[k].getEducation().studentBody(EducationType.UNIVERSITY);
        Education cityOne = priceCities[0].getEducation(), cityThree = priceCities[1].getEducation(),
                cityNone = priceCities[2].getEducation();
        System.out.printf("   in the game: %,.1f at x1, %,.1f at x3, %,.1f at x0 of a pool of %,.0f;"
                + " fees $%,.1fk / $%,.1fk / $%,.1fk, forgiven $%,.1fk / $%,.1fk / $%,.1fk%n",
                cityEnrolled[0], cityEnrolled[1], cityEnrolled[2], priceCityPools[0],
                cityOne.getFees(), cityThree.getFees(), cityNone.getFees(),
                cityOne.getSubsidy(), cityThree.getSubsidy(), cityNone.getSubsidy());
        assertTrue("fixture: the same pool stands in all three towns of the game, and the month enrolled somebody in each",
                priceCityPools[0] > 0 && Math.abs(priceCityPools[1] - priceCityPools[0]) <= 1e-9 * priceCityPools[0]
                        && Math.abs(priceCityPools[2] - priceCityPools[0]) <= 1e-9 * priceCityPools[0]
                        && cityEnrolled[0] > 0 && cityEnrolled[1] > 0 && cityEnrolled[2] > 0);
        assertTrue("...and the town's schools charge at its policy's scale",
                cityThree.getTuitionScale() == 3 && cityNone.getTuitionScale() == 0);
        assertTrue("...so a free place in the game bills nothing and forgoes nothing", cityNone.getFees() == 0 && cityNone.getSubsidy() == 0);
        assertTrue("the treasury's fee revenue is the scaled fees households paid",
                cityThree.getFees() > 0
                        && priceCities[1].getEconomyManager().getEducationFees() == cityThree.getFees()
                        && priceCities[1].getEconomyManager().getNationalAccounts().getEducationFees() == cityThree.getFees());
        for (int k = 0; k < 2; k++) {
            Education e = priceCities[k].getEducation();
            double billed = e.getSubsidy() + e.getFees();
            assertTrue(String.format("the identity holds at x%.0f: forgiven over billed is the subsidy share", scales[k]),
                    billed > 0 && Math.abs(e.getSubsidy() / billed - e.getTuitionSubsidy()) < 1e-9);
            assertTrue(String.format("...and at x%.0f the bill is wages and buildings, whatever the price", scales[k]),
                    Math.abs(e.getGrossCost() - (e.getPayroll() + e.getUpkeep())) < 1e-9);
        }
        assertTrue("...and it collects more at the door at x3, from the students it kept",
                cityThree.getFees() / Math.max(1e-9, cityEnrolled[1]) > cityOne.getFees() / Math.max(1e-9, cityEnrolled[0]));

        /* ============ 16. ALL THREE SURVIVE A SAVE ============ */
        System.out.println("\n--- and the three dials survive a save ---");

        // The lender city, whose graduates owe: a tuition-share grant, the
        // rate and a price, two months, a save, a load.
        Game kept = lender;
        TaxPolicy kp = kept.getEconomyManager().getTaxPolicy();
        kp.setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, .5);
        kp.setStudentLoanRate(.05);
        kp.setTuitionScale(2.5);
        quietly(() -> kept.simulateMonths(2));
        double billBefore = kept.getEconomyManager().getStudentGrants();
        double interestBefore = kept.getEconomyManager().getNationalAccounts().getStudentLoanInterest();
        assertTrue("fixture: a tuition-share grant was struck and interest was charged",
                billBefore > 0 && interestBefore > 0);
        assertTrue("the city saved", kept.saveGame(2, "dials").ok);
        Game reloaded = new Game(loanFiles);
        quietly(() -> reloaded.loadGameSave(2));
        assertTrue("...and loaded", reloaded.getLoadFailure() == null);
        TaxPolicy rp = reloaded.getEconomyManager().getTaxPolicy();
        assertTrue("the grant's basis and amount came back",
                rp.getGrantBasis() == TaxPolicy.GrantBasis.TUITION_SHARE && rp.getGrantAmount() == .5);
        assertTrue("...and the loan rate", rp.getStudentLoanRate() == .05);
        assertTrue("...and the tuition scale", rp.getTuitionScale() == 2.5);
        assertTrue("...and the schools charge at it from the first read",
                reloaded.getEducation().getTuitionScale() == 2.5);
        assertTrue("...and the ledger knows the rate", reloaded.getHouseholdBalance().getStudentLoanRate() == .05);
        assertTrue("fixture: the rule re-struck from the reloaded city would not reproduce it - the body moved on",
                reloaded.studentGrantBill() != billBefore);
        assertTrue("the bill the month struck came back as the save struck it, not re-derived",
                reloaded.getEconomyManager().getStudentGrants() == billBefore);
        assertTrue("...and so did the interest line",
                reloaded.getEconomyManager().getNationalAccounts().getStudentLoanInterest() == interestBefore);
        double[] older = java.util.Arrays.copyOf(kp.getPolicyState(), TaxPolicy.STATE_BEFORE_EDUCATION);
        TaxPolicy fromBefore = new TaxPolicy();
        assertTrue("a policy array from before the dials is still read", fromBefore.restorePolicyState(older));
        assertTrue("...as the old founding basis at the share its own slot carried, no interest, the founding price",
                fromBefore.getGrantBasis() == TaxPolicy.GrantBasis.WAGE_SHARE
                        && fromBefore.getGrantAmount() == older[TaxPolicy.STATE_BEFORE_EI + 2]
                        && fromBefore.getStudentLoanRate() == TaxPolicy.DEFAULT_STUDENT_LOAN_RATE
                        && fromBefore.getTuitionScale() == TaxPolicy.DEFAULT_TUITION_SCALE);
        TaxPolicy wageShared = new TaxPolicy();
        wageShared.setStudentGrantShare(.25);
        double[] olderStill = java.util.Arrays.copyOf(wageShared.getPolicyState(), TaxPolicy.STATE_BEFORE_EDUCATION);
        TaxPolicy readsShare = new TaxPolicy();
        readsShare.restorePolicyState(olderStill);
        assertTrue("...and an old save's own wage share is the grant it had",
                readsShare.getGrantAmount() == .25 && readsShare.getStudentGrantShare() == .25);
        assertTrue("a wrong shape is still refused whole",
                !new TaxPolicy().restorePolicyState(new double[TaxPolicy.STATE_SLOTS + 1]));
        // THE REAL FIXED GRANT ON A LOAD (0.7.19): a FIXED amount in a save
        // from before it was nominal, and is read as the real amount that pays
        // the same at the load month's index; one from 0.7.19 on is real already.
        TaxPolicy fixedThen = new TaxPolicy();
        fixedThen.setGrant(TaxPolicy.GrantBasis.FIXED, .4 * PriceLevel.FACTOR);
        double[] beforeReal = java.util.Arrays.copyOf(fixedThen.getPolicyState(), TaxPolicy.STATE_BEFORE_REAL_GRANT);
        TaxPolicy readsOld = new TaxPolicy();
        assertTrue("an array from before the real grant is still read", readsOld.restorePolicyState(beforeReal));
        readsOld.realiseFixedGrant(2.5);
        assertTrue("...and its fixed grant, nominal then, pays at the load month's index what it paid",
                readsOld.getGrantBasis() == TaxPolicy.GrantBasis.FIXED
                        && Math.abs(readsOld.getGrantAmount() * 2.5 - .4 * PriceLevel.FACTOR) < 1e-15);
        readsOld.realiseFixedGrant(2.5);
        assertTrue("...once", Math.abs(readsOld.getGrantAmount() * 2.5 - .4 * PriceLevel.FACTOR) < 1e-15);
        TaxPolicy readsNew = new TaxPolicy();
        readsNew.restorePolicyState(fixedThen.getPolicyState());
        readsNew.realiseFixedGrant(2.5);
        assertTrue("...while a save from 0.7.19 on carries a real amount, and it is left alone",
                readsNew.getGrantBasis() == TaxPolicy.GrantBasis.FIXED && readsNew.getGrantAmount() == .4 * PriceLevel.FACTOR);

        /* ============ 17. A PRICE PER SCHOOL (0.7.6) ============

           Jerus: "have it so that not only can you raise prices but also
           raise the price for a specific university, and beside the dial it
           shows the current space, the current students, and the current
           cost and revenue." The scale is one per kind, the every-school
           setter is all nine at once, and the save carries the nine on the
           end - the shape the income taxes were given in 0.7.4.
           ================================================================= */
        System.out.println("\n--- a price per school ---");

        TaxPolicy perKind = new TaxPolicy();
        perKind.setTuitionScaleOf(EducationType.UNIVERSITY, 2.5);
        Education byKind = new Education();
        for (EducationType type : EducationType.values()) byKind.setTuitionScaleOf(type, perKind.tuitionScaleOf(type));
        boolean onlyThatOne = true;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            double want = (type == EducationType.UNIVERSITY ? 2.5 : TaxPolicy.DEFAULT_TUITION_SCALE)
                    * Education.foundingTuition(type);
            if (byKind.feeFor(type) != want) onlyThatOne = false;
        }
        assertTrue("raising the university's price moves its fee and no other kind's", onlyThatOne);
        assertTrue("...so the nine have parted", perKind.tuitionScalesSplit());
        assertTrue("...and the every-school reading is the first kind's, unmoved",
                perKind.getTuitionScale() == TaxPolicy.DEFAULT_TUITION_SCALE
                        && perKind.tuitionScaleOf(EducationType.ELEMENTARY) == TaxPolicy.DEFAULT_TUITION_SCALE);
        perKind.setTuitionScaleOf(EducationType.MEDICAL, 99);
        assertTrue("one kind is held to the policy's ceiling",
                perKind.tuitionScaleOf(EducationType.MEDICAL) == TaxPolicy.MAX_TUITION_SCALE);
        perKind.setTuitionScale(3);
        boolean allNine = true;
        for (EducationType type : EducationType.values()) {
            if (type != EducationType.NONE && perKind.tuitionScaleOf(type) != 3) allNine = false;
        }
        assertTrue("the every-school setter moves all nine", allNine && !perKind.tuitionScalesSplit());

        int kindIndex = 0;
        for (EducationType type : EducationType.values()) {
            if (type != EducationType.NONE) perKind.setTuitionScaleOf(type, .5 + .25 * kindIndex++);
        }
        double[] nine = perKind.getPolicyState();
        TaxPolicy nineBack = new TaxPolicy();
        assertTrue("the array carries the nine on the end", nine.length == TaxPolicy.STATE_SLOTS
                && nineBack.restorePolicyState(nine));
        boolean roundTrip = true;
        for (EducationType type : EducationType.values()) {
            if (type != EducationType.NONE && nineBack.tuitionScaleOf(type) != perKind.tuitionScaleOf(type)) roundTrip = false;
        }
        assertTrue("...and each kind's scale comes back as it went", roundTrip);
        double[] beforeSchools = java.util.Arrays.copyOf(nine, TaxPolicy.STATE_BEFORE_SCHOOLS);
        TaxPolicy oneScale = new TaxPolicy();
        assertTrue("an array of the old length is still read", oneScale.restorePolicyState(beforeSchools));
        boolean nineEqual = true;
        for (EducationType type : EducationType.values()) {
            if (type != EducationType.NONE
                    && oneScale.tuitionScaleOf(type) != beforeSchools[TaxPolicy.STATE_BEFORE_SPLIT - 1]) nineEqual = false;
        }
        assertTrue("...as nine equal scales, the one its slot carried", nineEqual && !oneScale.tuitionScalesSplit()
                && oneScale.getTuitionScale() == perKind.getTuitionScale());

        /*
         * THE ROW PER KIND ADDS UP. The x3 price city above, sixty months
         * in: what each kind's buildings cost and what each kind's students
         * paid, against the two totals the page already shows.
         */
        Education rows = priceCities[1].getEducation();
        double costs = 0, fees = 0;
        for (EducationType type : EducationType.values()) {
            costs += rows.getCostOf(type);
            fees += rows.getFeesOf(type);
        }
        System.out.printf("   by kind: cost $%,.3fk against $%,.3fk, fees $%,.3fk against $%,.3fk%n",
                costs, rows.getPayroll() + rows.getUpkeep(), fees, rows.getFees());
        assertTrue("fixture: the schools cost something and collected something", costs > 0 && fees > 0);
        assertTrue("the kinds' costs add up to the staff and buildings the page shows, to the cent",
                Math.abs(costs - (rows.getPayroll() + rows.getUpkeep())) <= 1e-5);
        assertTrue("...and their fees to the tuition households paid, to the cent",
                Math.abs(fees - rows.getFees()) <= 1e-5);
        assertTrue("a kind with no school costs nothing and collects nothing",
                rows.getCostOf(EducationType.MEDICAL) == 0 && rows.getFeesOf(EducationType.MEDICAL) == 0);
        assertTrue("...and the university, standing, costs something",
                rows.getCostOf(EducationType.UNIVERSITY) > 0);
        assertTrue("the month re-struck at today's scales is what was billed",
                Math.abs(rows.billedAt(rows::getTuitionScaleOf) - (rows.getSubsidy() + rows.getFees())) <= 1e-5);

        /*
         * AND THE LOAD PATH TELLS THE SCHOOLS THE NINE. The reloaded lender
         * city from section 16 charges every school at x2.5; its university
         * goes to x4, a month is played, and it is saved and loaded again.
         */
        TaxPolicy lp = reloaded.getEconomyManager().getTaxPolicy();
        lp.setTuitionScaleOf(EducationType.UNIVERSITY, 4);
        quietly(() -> reloaded.simulateMonths(1));
        Education charged = reloaded.getEducation();
        assertTrue("the month charges the university at its own price and the college at the city's",
                charged.feeFor(EducationType.UNIVERSITY) == charged.feeAtOne(EducationType.UNIVERSITY) * 4
                        && charged.feeFor(EducationType.COLLEGE) == charged.feeAtOne(EducationType.COLLEGE) * 2.5);
        double uniCost = charged.getCostOf(EducationType.UNIVERSITY), uniFees = charged.getFeesOf(EducationType.UNIVERSITY);
        assertTrue("the city saved again", reloaded.saveGame(3, "kinds").ok);
        Game again = new Game(loanFiles);
        quietly(() -> again.loadGameSave(3));
        assertTrue("...and loaded", again.getLoadFailure() == null);
        TaxPolicy ap = again.getEconomyManager().getTaxPolicy();
        assertTrue("the nine came back parted",
                ap.tuitionScaleOf(EducationType.UNIVERSITY) == 4 && ap.tuitionScaleOf(EducationType.COLLEGE) == 2.5
                        && ap.tuitionScalesSplit());
        assertTrue("...and the load path told the schools the nine, not the one",
                again.getEducation().getTuitionScaleOf(EducationType.UNIVERSITY) == 4
                        && again.getEducation().feeFor(EducationType.UNIVERSITY)
                           == again.getEducation().feeAtOne(EducationType.UNIVERSITY) * 4
                        && again.getEducation().getTuitionScaleOf(EducationType.COLLEGE) == 2.5);
        assertTrue("...and the month by kind came back with the save, not zero",
                uniCost > 0 && again.getEducation().getCostOf(EducationType.UNIVERSITY) == uniCost
                        && again.getEducation().getFeesOf(EducationType.UNIVERSITY) == uniFees);

        cleanUp(root);
        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The workforce of the qualification-queue markets (HT1-H), held fixed while surplus unskilled workers become university graduates. */
    static final long QUEUE_WORKFORCE = 4_000;

    /** The college holders in both qualification-queue markets (HT1-H), fewer than the college posts so their own-band reading is open. */
    static final double QUEUE_COLLEGE_HEADS = 500;

    /** The ungated college posts in both qualification-queue markets (HT1-H), well below the queue once surplus graduates compete for them. */
    static final long QUEUE_COLLEGE_POSTS = 1_000;

    /** The ungated university posts in both qualification-queue markets (HT1-H), few enough to leave most of the surplus graduates competing below. */
    static final long QUEUE_UNIVERSITY_POSTS = 100;

    /** The university graduates in the surplus qualification market (HT1-H), leaving enough below their level to separate the two readings by over .15. */
    static final double QUEUE_UNIVERSITY_HEADS = 2_000;

    /** HT1-H: a queue caused by qualified surplus workers, with the less-qualified surplus beside it as a control. */
    static void qualificationQueue() {
        System.out.println("\n--- the queue for a job includes the overqualified ---");
        double[] controlHeads = new double[WageBand.values().length];
        controlHeads[WageBand.COLLEGE.ordinal()] = QUEUE_COLLEGE_HEADS;
        double[] graduateHeads = controlHeads.clone();
        graduateHeads[WageBand.UNIVERSITY.ordinal()] = QUEUE_UNIVERSITY_HEADS;
        long[] posts = new long[JobType.values().length];
        posts[JobType.COLLEGE_BUSINESS.ordinal()] = QUEUE_COLLEGE_POSTS;
        posts[JobType.UNIV_SCIENCE.ordinal()] = QUEUE_UNIVERSITY_POSTS;
        PopulationManager control = LabourCheck.handFed(QUEUE_WORKFORCE, controlHeads, posts, new double[JobType.values().length]);
        PopulationManager graduates = LabourCheck.handFed(QUEUE_WORKFORCE, graduateHeads, posts, new double[JobType.values().length]);
        Migration controlArrivals = LabourCheck.arrivalsOnce(LabourCheck.pricedOn(control), control);
        Migration graduateArrivals = LabourCheck.arrivalsOnce(LabourCheck.pricedOn(graduates), graduates);

        // No arrivals are applied to either population manager: these arrays and the actual draw read the same native fill.
        // Ungated posts preserve the real qualification ladder; surplus unskilled workers cannot take college work.
        double[] queue = graduates.supplyByBand();
        double[] ownHeads = graduates.workforceByBand();
        double[] open = graduates.staffablePostsByBand();
        double[] chance = graduateArrivals.getLastOpportunity();
        int dip = WageBand.COLLEGE.ordinal();
        System.out.printf("   college jobs %,.0f - %,.0f college-holders; queue %,.0f with surplus below, %,.0f with surplus above. opportunity %.6f / %.6f%n",
                open[dip], ownHeads[dip], control.supplyByBand()[dip], queue[dip],
                controlArrivals.getLastOpportunity()[dip], chance[dip]);
        assertTrue("a surplus below college does not join its qualification queue",
                control.supplyByBand()[dip] == control.workforceByBand()[dip]
                        && controlArrivals.getLastOpportunity()[dip] == Migration.opportunity(open[dip], ownHeads[dip]));
        assertTrue("fixture: graduates really have come down into college work",
                queue[dip] > ownHeads[dip] * 1.2);
        assertTrue("fixture: the two readings of this market really do differ",
                queue[dip] > ownHeads[dip] * 1.5
                        && Migration.opportunity(open[dip], ownHeads[dip])
                           > Migration.opportunity(open[dip], queue[dip]) + .15);
        assertTrue("...and it is not: the queue is what counts",
                chance[dip] < Migration.opportunity(open[dip], ownHeads[dip]) - .05);
        // Keep the original nearer-of-two law; its former city read these arrays after the mid-month draw.
        double fromQueue = Migration.opportunity(open[dip], queue[dip]);
        double fromOwn   = Migration.opportunity(open[dip], ownHeads[dip]);
        assertTrue("the opportunity read is the queue's, not the band's own",
                Math.abs(chance[dip] - fromQueue) < Math.abs(chance[dip] - fromOwn));
        assertTrue("nobody is ever written off entirely - the floor holds",
                Migration.opportunity(0, 1_000_000) == Migration.OPPORTUNITY_FLOOR);
    }

    /** WG3: fee and stage changes must reach actual intake through the original curve. */
    static void afterCostReturns() {
        System.out.println("--- after-cost returns cause adult intake, high school unchanged ---");
        LabourMarket market = SchoolingLadderCheck.wages();
        Education ed = new Education();
        TaxPolicy tax = new TaxPolicy();
        double[] policyRate = {0};
        PopulationCohorts pyramid = SchoolingLadderCheck.stages(300, 100);
        ed.setStudyFinance(tax, () -> policyRate[0], pyramid);
        ed.setTuitionSubsidy(1);
        double young = ed.studyReturn(EducationType.COLLEGE, market, AdultStage.YOUNG);
        double older = ed.studyReturn(EducationType.COLLEGE, market, AdultStage.ESTABLISHED);
        double youngPay = SchoolingLadderCheck.handSum(AdultStage.YOUNG.spanMonths() + AdultStage.ESTABLISHED.spanMonths(),
                EducationType.COLLEGE.months(), 3, 0, SchoolingLadder.FLOOR_RATE);
        double olderPay = SchoolingLadderCheck.handSum(AdultStage.ESTABLISHED.spanMonths(),
                EducationType.COLLEGE.months(), 3, 0, SchoolingLadder.FLOOR_RATE);
        assertTrue("each stage uses after-cost(next)/after-cost(current)-1 through the original curve",
                Math.abs(young - Math.pow(youngPay / 2 - 1, Education.RETURN_ELASTICITY)) < 1e-12
                && Math.abs(older - Math.pow(olderPay / 2 - 1, Education.RETURN_ELASTICITY)) < 1e-12);
        assertTrue("fixture: both adult stages want this course, with less return when established",
                young > older && older > 0 && young < 1);
        assertTrue("the mixed pool averages stage decisions through the same curve",
                Math.abs(ed.studyReturn(EducationType.COLLEGE, market) - (.75 * young + .25 * older)) < 1e-12);
        PopulationCohorts allOlder = SchoolingLadderCheck.stages(0, 400);
        ed.setStudyStages(allOlder);
        assertTrue("no young adults means the established decision alone",
                Math.abs(ed.studyReturn(EducationType.COLLEGE, market) - older) < 1e-12);
        ed.setStudyStages(SchoolingLadderCheck.stages(0, 0));
        assertTrue("no eligible adult stage means no willingness", ed.studyReturn(EducationType.COLLEGE, market) == 0);
        ed.setStudyStages(pyramid);

        // Find a narrow positive return by summing the free and fee-paying ledgers independently.
        // This causes fees alone to move the SAME gross wage across parity.
        ed.setTuitionScaleOf(EducationType.HIGH, 0); // Hold the prerequisite's after-cost wage fixed at 2.
        double low = market.getWage(JobType.DIPLOMA), high = low * 2;
        int life = AdultStage.YOUNG.spanMonths() + AdultStage.ESTABLISHED.spanMonths();
        double fee = ed.feeFor(EducationType.COLLEGE);
        for (int i = 0; i < 70; i++) {
            double trial = (low + high) / 2;
            double free = SchoolingLadderCheck.handSum(life, EducationType.COLLEGE.months(), trial, 0,
                    SchoolingLadder.FLOOR_RATE);
            double paid = SchoolingLadderCheck.handSum(life, EducationType.COLLEGE.months(), trial, fee,
                    SchoolingLadder.FLOOR_RATE);
            if ((free + paid) / 2 < 2) low = trial; else high = trial;
        }
        for (JobType job : JobType.values()) if (WageBand.of(job) == WageBand.COLLEGE)
            market.getWages()[job.ordinal()] = (low + high) / 2;
        ed.setStudyStages(SchoolingLadderCheck.stages(400, 0));
        double freeReturn = ed.studyReturn(EducationType.COLLEGE, market);
        ed.setTuitionSubsidy(0);
        assertTrue("fixture: fees alone cross after-cost parity at this gross wage",
                freeReturn > 0 && ed.studyReturn(EducationType.COLLEGE, market) == 0);
        double[] heads = new double[WageBand.values().length];
        heads[WageBand.DIPLOMA.ordinal()] = 200;
        PopulationManager people = LabourCheck.handFed(400, heads, new long[JobType.values().length], new double[JobType.values().length]);
        double[] seats = new double[EducationType.values().length];
        seats[EducationType.COLLEGE.ordinal()] = 100;
        PopulationCohorts onlyYoung = SchoolingLadderCheck.stages(400, 0);
        ed.advanceMonth(seats, onlyYoung, people, market, 0, 0);
        assertTrue("the costly course actually admits nobody", ed.studentBody(EducationType.COLLEGE) == 0);
        ed.setTuitionSubsidy(1);
        double expected = 200 * Education.MAX_PARTICIPATION * freeReturn * Education.ENROLMENT_RATE;
        ed.advanceMonth(seats, onlyYoung, people, market, 0, 0);
        assertTrue("the subsidized course actually admits the curve's flow",
                ed.studentBody(EducationType.COLLEGE) > 0 && Math.abs(ed.studentBody(EducationType.COLLEGE) - expected) < 1e-12);
        market = SchoolingLadderCheck.wages();
        double floor = ed.studyReturn(EducationType.UNIVERSITY, market);
        policyRate[0] = .09;
        double dearPolicy = ed.studyReturn(EducationType.UNIVERSITY, market);
        tax.setStudentLoanRate(.12);
        assertTrue("live policy and loan changes each lower the return", floor > dearPolicy
                && dearPolicy > ed.studyReturn(EducationType.UNIVERSITY, market));
        java.util.Arrays.fill(market.getWages(), 2);
        assertTrue("gross parity is now a loss after time out of work", ed.studyReturn(EducationType.COLLEGE, market) == 0);
        market.getWages()[JobType.COLLEGE_BUSINESS.ordinal()] = 200;
        assertTrue("the original curve still caps at one", ed.studyReturn(EducationType.COLLEGE, market) == 1);

        double[] state = onlyYoung.toSaveArray();
        state[AgeBand.TEEN.ordinal()] = 100;
        onlyYoung.restore(PopulationCohorts.saveBands(), state);
        for (EducationType type : EducationType.values()) if (type.isBasic()) seats[type.ordinal()] = 1_000;
        policyRate[0] = 0;
        ed.advanceMonth(seats, onlyYoung, people, market, 0, 0);
        double diplomas = ed.getNewDiplomas();
        policyRate[0] = .2;
        ed.advanceMonth(seats, onlyYoung, people, market, 0, 0);
        assertTrue("high school still graduates from coverage and affordability, at either rate",
                diplomas > 0 && ed.getNewDiplomas() == diplomas);
    }

    /** WG3's actual Game binding, through construction, a month and a load, using scratch saves only. */
    static void afterCostBinding() throws Exception {
        System.out.println("--- live school finance and stages survive the Game paths ---");
        Path root = TempDirs.create("wg3-binding");
        try {
            GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
            Game game = new Game(files);
            assertStudyBinding(game, "bare construction");
            quietly(game::newGame);
            assertStudyBinding(game, "construction");
            game.getEconomyManager().getTaxPolicy().setStudentLoanRate(.12);
            assertStudyBinding(game, "live loan change");
            game.getEconomyManager().getTaxPolicy().setStudentLoanRate(0);
            game.getDebtManager().setPolicyRate(.09);
            assertStudyBinding(game, "live policy change");
            quietly(() -> game.simulateMonths(1));
            assertStudyBinding(game, "month");
            assertTrue("the binding fixture saves only to its scratch folder", game.saveGame(1, "wg3-binding").ok);
            Game loaded = new Game(files);
            quietly(() -> loaded.loadGameSave(1));
            assertTrue("the binding fixture loads", loaded.getLoadFailure() == null);
            assertStudyBinding(loaded, "load before first month");
            PopulationCohorts old = SchoolingLadderCheck.stages(0, 400);
            loaded.getCohorts().restore(PopulationCohorts.saveBands(), old.toSaveArray());
            assertStudyBinding(loaded, "live pyramid change after load");
            loaded.getEconomyManager().getTaxPolicy().setStudentLoanRate(.12);
            assertStudyBinding(loaded, "live loan change after load");
            loaded.getEconomyManager().getTaxPolicy().setStudentLoanRate(0);
            loaded.getDebtManager().setPolicyRate(.09);
            assertStudyBinding(loaded, "live policy change after load");
            quietly(loaded::newGame);
            assertStudyBinding(loaded, "newGame reset after load");
            loaded.getCohorts().restore(PopulationCohorts.saveBands(), old.toSaveArray());
            assertStudyBinding(loaded, "live cohort reference after reset");
            loaded.getEconomyManager().getTaxPolicy().setStudentLoanRate(.12);
            assertStudyBinding(loaded, "live loan change after reset");
            loaded.getEconomyManager().getTaxPolicy().setStudentLoanRate(0);
            loaded.getDebtManager().setPolicyRate(.09);
            assertStudyBinding(loaded, "live policy change after reset");
        } finally { cleanUp(root); }
    }

    static void assertStudyBinding(Game game, String path) {
        TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
        double rate = game.getDebtManager().getPolicyRate();
        Education ed = game.getEducation();
        LabourMarket market = game.getLabourMarket();
        // A partial return at every tested rate makes a stale stage binding observable.
        System.arraycopy(SchoolingLadderCheck.wages().getWages(), 0, market.getWages(), 0, JobType.values().length);
        market.getWages()[JobType.COLLEGE_BUSINESS.ordinal()] = 4;
        double young = ed.studyReturn(EducationType.COLLEGE, market, AdultStage.YOUNG);
        double older = ed.studyReturn(EducationType.COLLEGE, market, AdultStage.ESTABLISHED);
        assertTrue(path + " fixture: stage decisions differ and neither is zero or capped", young > older && older > 0 && young < 1);
        double expectedRate = Math.max(SchoolingLadder.FLOOR_RATE, Math.max(tax.getStudentLoanRate(), rate));
        assertTrue(path + " reads the live borrowing/waiting rate", ed.schoolingLadder(market, AdultStage.YOUNG).annualRate() == expectedRate);
        double adults = game.getCohorts().get(AgeBand.ADULT), expected = 0;
        for (AdultStage stage : AdultStage.values()) {
            double gain = SchoolingLadder.of(market, ed, tax, rate, stage).gain(EducationType.COLLEGE);
            double curve = gain <= 0 ? 0 : Math.min(1, Math.pow(gain, Education.RETURN_ELASTICITY));
            if (adults > 0) expected += game.getCohorts().get(stage) / adults * curve;
        }
        assertTrue(path + " reads the current adult-stage decisions", Math.abs(ed.studyReturn(EducationType.COLLEGE, market) - expected) < 1e-12);
    }

    /** Last month's journal line by its label, or NaN for none. See section 14. */
    static double journalLine(Game g, String label) {
        for (TreasuryJournal.Entry e : g.getTreasuryJournal()) {
            if (label.equals(e.label())) return e.amount();
        }
        return Double.NaN;
    }

    static void cleanUp(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
            });
        } catch (java.io.IOException ignored) { }
    }
}
