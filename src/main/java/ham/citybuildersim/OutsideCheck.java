package ham.citybuildersim;

import java.util.Locale;

/**
 * The people outside the families: the out of work, the students, the
 * unhoused and the orphans (2026-09-11).
 *
 * Jerus: "we are to add a new household structure called unemployed... these
 * will just sum up by age the unemployed, or unhoused... and they will have
 * their own cashflow and stuff." Twenty questions answered; this is every one
 * of the answers that can be caused and measured, each with the cause set
 * by the fixture rather than stood next to. See
 * claude/the-people-the-books-left-out.md.
 *
 * The two city sections CAUSE their conditions (FS16) where they once read
 * them off a town played for sixty and a hundred and eighty months: the EI
 * city is handed adults over its posts (OVERSUPPLY) and has a closing done by
 * hand, and the college town is put through a university with its students
 * seeded (EducationCheck.seeded()) for a few months.
 */
public class OutsideCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) fails++;
        System.out.printf("%-72s %12.4f  expected %12.4f  %s%n", label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void quietly(Runnable work) {
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    static BuildingsTemplate t(Game g, String name) {
        for (BuildingsTemplate b : g.getBuildingManager().getTemplates()) {
            if (b.getName().equals(name)) return b;
        }
        throw new IllegalArgumentException("no template " + name);
    }

    /** The university students put into the college town with their whole course before them (FS16): the ones who stay in the students' cell and borrow at the dial's shortfall. */
    static final double COLLEGE_STAYERS = EducationCheck.LOAN_STAYING_STUDENTS;

    /** The university students put into the college town in their last month (FS16): more than the hundred graduates the section asks for, who finish in its first month and carry their loans to the working families in its second. */
    static final double COLLEGE_FIRST_FINISHERS = 2 * EducationCheck.LOAN_FINISHING_STUDENTS;

    /** The university students put into the college town to finish in the last month it is read at (FS16), so somebody finished that month. */
    static final double COLLEGE_LAST_FINISHERS = EducationCheck.LOAN_FINISHING_STUDENTS;

    /** Months the college town is read over once its students are put in (FS16): the first finishers graduate in the first, are carried to the working families in the second and repay from the third, and the last finish in the fifth. */
    static final int COLLEGE_MONTHS = 5;

    /** Months the EI city is lived before its adults are handed over (FS16): enough for the buildings put up at once to be crewed, where it was played fifty-nine. */
    static final int CITY_MONTHS = 6;

    /** The adults the EI city is handed, as a multiple of the posts it offers (FS16): half as many again, so every post is filled and a pool is left over. */
    static final double OVERSUPPLY = 1.5;

    /** Posts of the town the residues are read in (PH1), and how many seeded towns: hundreds of months, of which some are a last digit off their flows. */
    static final double RESIDUE_POSTS = 2_000;
    static final int RESIDUE_TOWNS = 40;
    static final long RESIDUE_SEED = 11;

    public static void main(String[] args) {
        Locale.setDefault(Locale.CANADA);
        int tiers = PayTier.values().length;
        int unskilled = PayTier.UNSKILLED.ordinal();
        int skilled = PayTier.SKILLED.ordinal();

        /* ============ 1. a student is not unemployed ============ */
        System.out.println("--- the students come out of the count ---");
        {
            PopulationManager pm = new PopulationManager();
            pm.setWagesPerType();
            long[] posts = new long[JobType.values().length];
            posts[JobType.NO_DIPLOMA.ordinal()] = 50;
            pm.updateJobs(posts);
            pm.applyPopulation(200, 100);
            double[] studying = new double[WageBand.values().length];
            studying[WageBand.NONE.ordinal()] = 10;
            pm.setStudying(studying);
            // The cause: a hundred adults, ten of them in a lecture theatre, fifty posts.
            check("the labour force is the workforce less the students", pm.getLabourForce(), 90, 1e-9);
            check("...and the unemployed are the labour force less the filled posts",
                    pm.getUnemployed(), 40, 0);
            check("...at a rate over the labour force, not the workforce",
                    pm.getUnemploymentRate(), 40.0 / 90, 1e-9);
        }

        /* ============ 2. the families are the people who work ============ */
        System.out.println("\n--- families from working adults, and the children nobody took ---");
        {
            PopulationCohorts c = new PopulationCohorts();
            double[] pyr = new double[AgeBand.values().length + 3];
            for (AgeBand b : AgeBand.values()) pyr[b.ordinal()] = 18_000 * PopulationCohorts.equilibriumShare(b);
            // Named, because this array is as wide as THIS build's band list and
            // the nameless path is five bands for ever - see LEGACY_BANDS.
            c.restore(PopulationCohorts.saveBands(), pyr);
            double[] jobs = new double[tiers];
            jobs[unskilled] = 700; jobs[skilled] = 300;

            FamilyModel all = new FamilyModel();
            all.rebuild(c, jobs);
            FamilyModel workers = new FamilyModel();
            double outside = 1_500;
            workers.rebuild(c, jobs, outside);

            double adults = 0;
            for (FamilyStructure s : FamilyStructure.values()) adults += workers.totalOf(s) * s.membersOf(AgeBand.ADULT);
            check("the families hold every adult but the ones outside them",
                    adults, c.get(AgeBand.ADULT) - outside, 1e-6);
            check("...and the builder records who it left out", workers.getOutsideAdults(), outside, 1e-9);

            double placedBabies = 0, placedTeens = 0;
            for (FamilyStructure s : FamilyStructure.values()) {
                placedBabies += all.totalOf(s) * s.membersOf(AgeBand.BABY);
                placedTeens += all.totalOf(s) * s.membersOf(AgeBand.TEEN);
            }
            check("the orphans are exactly the babies no family took",
                    all.getOrphans(AgeBand.BABY), c.get(AgeBand.BABY) - placedBabies, 1e-6);
            check("...and the teens", all.getOrphans(AgeBand.TEEN), c.get(AgeBand.TEEN) - placedTeens, 1e-6);
            assertTrue("in an equilibrium city at full employment, there are some (Jerus: \"they're the orphans\")",
                    all.getOrphansTotal() > 100);
            check("no adult is ever an orphan", all.getOrphans(AgeBand.ADULT), 0, 0);
        }

        /* ============ 3. the out of work share doors with their own kind ============ */
        System.out.println("\n--- each with its own kind ---");
        {
            PopulationCohorts c = new PopulationCohorts();
            double[] pyr = new double[AgeBand.values().length + 3];
            pyr[AgeBand.ADULT.ordinal()] = 1_000;
            c.restore(PopulationCohorts.saveBands(), pyr);
            double[] jobs = new double[tiers];
            jobs[unskilled] = 800;
            FamilyModel f = new FamilyModel();
            f.rebuild(c, jobs, 200);
            f.setSeekers(200, 0);
            double workingSingles = f.totalOf(FamilyStructure.SINGLE_ADULT);

            // The cause: enough one-person doors for the families and nobody else.
            long[] doors = new long[3];
            doors[1] = (long) Math.floor(f.totalHouseholds());
            double left = f.house(doors);
            f.squeezeUnplaced(left);
            f.noteUnplaced(f.house(doors));
            f.shareSeekersByAffordability(new double[] { 0, 0 });

            /*
             * The families here are two hundred couples and four hundred single
             * adults; the couples crowd into two hundred one-person doors, and
             * the singles and the out of work queue for the other four hundred
             * together, pro rata - a landlord lets the flat, not the payslip -
             * so two hundred are left over, two thirds of them working singles
             * and a third of them out of work.
             */
            check("fixture: two hundred could not be housed alone", left, 200, 1e-6);
            double singlesLeft = left * workingSingles / (workingSingles + 200);
            double seekersLeft = left * 200 / (workingSingles + 200);
            check("the working singles share only for their own unplaced (a common valve would leave 150)",
                    f.totalOf(FamilyStructure.SINGLE_ADULT),
                    workingSingles - 5 * Math.min(singlesLeft / 4, workingSingles / 5), 1e-6);
            check("...and the out of work share only for theirs",
                    f.getSeekersSharing(FamilyModel.Seeker.UNEMPLOYED),
                    5 * Math.min(seekersLeft / 4, 200.0 / 5), 1e-6);
            double share = f.seekerDoorShare(FamilyModel.Seeker.UNEMPLOYED);
            assertTrue("one of them pays less than a whole door", share < 1);
            check("every household that wants a door is housed, doubled up, or outside",
                    f.homesNeeded() + f.getDoubledUpHouseholds(), f.householdsSeekingDoors(), 1e-6);
        }


        /* ============ 3b. the children go where their parent goes ============

           EVERY CHILD IS SOMEWHERE, and before 2026-09-15 that was true only by
           accident. The families are built from the adults who WORK, so an
           adult who enrolled or lost a job was subtracted from the pool and the
           children who lived with them were left over as orphans. On Jerus's
           slot-3 city, read at 272 years, that put 35,000 children in the orphan
           section and killed five to seven thousand of them a decade - 83 to 91
           per cent of every child death in the city since the universities went
           up. A player caused it by building a university.

           An orphan is fed by nobody and dies at the no-care rates, so this is
           a conservation law worth stating outright rather than a report: the
           children in the families, plus the children who went out of work with
           a parent, plus the orphans, are every child in the pyramid. If any
           future change subtracts an adult from the families without saying
           where their dependants went, this fails on the month it happens.

           AND THE PRISONER IS THE EXCEPTION THAT PROVES IT. A prisoner is
           genuinely not at home; their children are orphaned, deliberately, and
           the second fixture below asserts that rather than leaving it to be
           assumed from the first one's silence.
           ===================================================================== */
        System.out.println("\n--- every child is in a household, or in the orphan section ---");
        {
            PopulationCohorts c = new PopulationCohorts();
            double[] pyr = new double[AgeBand.values().length + 3];
            pyr[AgeBand.BABY.ordinal()]  = 300;
            pyr[AgeBand.CHILD.ordinal()] = 600;
            pyr[AgeBand.TEEN.ordinal()]  = 300;
            pyr[AgeBand.ADULT.ordinal()] = 2_000;
            c.restore(PopulationCohorts.saveBands(), pyr);
            double[] jobs = new double[tiers];
            jobs[unskilled] = 1_600;

            // The cause: a fifth of the adults are out of work or studying.
            FamilyModel atHome = new FamilyModel();
            atHome.rebuild(c, jobs, 0, 400);

            check("fixture: four hundred adults left work and none went away",
                    atHome.getAtHomeAdults(), 400, 1e-9);
            check("...so a fifth of the children went with them",
                    atHome.getOutsideDependantsTotal(), 1_200 * 400.0 / 2_000, 1e-9);
            for (AgeBand band : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN }) {
                double inFamilies = 0;
                for (FamilyStructure s : FamilyStructure.values()) {
                    inFamilies += atHome.totalOf(s) * s.membersOf(band);
                }
                check("the " + band.getLabel().toLowerCase() + " are all in a family, outside with a parent, or orphans",
                        inFamilies + atHome.getOutsideDependants(band) + atHome.getOrphans(band),
                        c.get(band), 1e-6);
            }
            check("one outside adult is one household, so this is what each of them holds",
                    atHome.dependantsPerOutsideHousehold(), 1_200 * 400.0 / 2_000 / 400, 1e-9);

            /*
             * THE SAME CITY WITH THE SAME ADULTS IN PRISON. Identical pyramid,
             * identical jobs, identical number missing from the families - and
             * the children have nowhere to go, because a prisoner has no
             * household for them to be in. The difference between the two
             * lines below is the whole of what this change decides.
             */
            FamilyModel away = new FamilyModel();
            away.rebuild(c, jobs, 400, 0);
            check("fixture: the same four hundred adults, in prison instead",
                    away.getOutsideAdults(), atHome.getOutsideAdults(), 1e-9);
            check("a prisoner takes nobody with them", away.getOutsideDependantsTotal(), 0, 1e-12);
            assertTrue("...so their children are orphans, which is the honest answer for them",
                    away.getOrphansTotal() > atHome.getOrphansTotal());
            for (AgeBand band : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN }) {
                double inFamilies = 0;
                for (FamilyStructure s : FamilyStructure.values()) {
                    inFamilies += away.totalOf(s) * s.membersOf(band);
                }
                check("...and the count still holds for " + band.getLabel().toLowerCase(),
                        inFamilies + away.getOutsideDependants(band) + away.getOrphans(band),
                        c.get(band), 1e-6);
            }

            // Nobody outside at all is the city the model had before this.
            FamilyModel none = new FamilyModel();
            none.rebuild(c, jobs, 0, 0);
            check("a city with nobody outside the families holds nobody's children either",
                    none.getOutsideDependantsTotal(), 0, 1e-12);
            check("...and asks for none per household", none.dependantsPerOutsideHousehold(), 0, 1e-12);
        }

        /* ============ 4. EI, on the inflow ============ */
        System.out.println("\n--- EI: jobs lost, the ring, pro rata, the arrivals ---");
        {
            Unemployment u = new Unemployment();
            double wage = 3.460 * PriceLevel.FACTOR;
            double[] wages = new double[tiers];
            wages[unskilled] = wage; wages[skilled] = 4.500 * PriceLevel.FACTOR;
            double[] filled = new double[tiers];
            double[] posts = new double[tiers];
            filled[unskilled] = 900; filled[skilled] = 100;
            posts[unskilled] = 900; posts[skilled] = 100;

            // Month one: nobody's history is known.
            u.advanceMonth(0, filled, posts, wages, wage, 0, .55);
            check("a founding city with nobody out of work draws nothing", u.getBenefitsPaid(), 0, 1e-12);

            // The cause: a hundred skilled posts close, and the people in them are out.
            double[] filled2 = filled.clone(), posts2 = posts.clone();
            filled2[skilled] = 0; posts2[skilled] = 0;
            double pool = 100 * (1 - AgeBand.ADULT.monthlyOutflowRate() * 0);   // nobody else moves
            u.advanceMonth(pool, filled2, posts2, wages, wage, 0, .55);
            check("the posts that disappeared are the jobs lost", u.getJobsLost(), 100, 1e-9);
            check("...and every one of them is on EI", u.onEi(), 100, 1e-9);
            check("...at 55% of the wage they lost", u.getBenefitsPaid(), 100 * .55 * 4.500 * PriceLevel.FACTOR, 1e-9);

            // Posts that stay while their workers leave the city lose nobody a job.
            double[] filled3 = filled2.clone();
            filled3[unskilled] = 850;
            Unemployment v = new Unemployment();
            v.advanceMonth(0, filled, posts, wages, wage, 0, .55);
            v.advanceMonth(0, filled3, posts, wages, wage, 0, .55);
            check("a post left empty by somebody leaving the city loses nobody a job", v.getJobsLost(), 0, 0);

            // Twelve months later, with nothing else moving, the claim ends.
            for (int m = 0; m < 11; m++) {
                double left = u.getPool() * (1 - AgeBand.ADULT.monthlyOutflowRate());
                u.advanceMonth(left, filled2, posts2, wages, wage, 0, .55);
            }
            assertTrue("eleven months on, the claim is still being paid", u.onEi() > 90);
            double before = u.onEi();
            u.advanceMonth(u.getPool() * (1 - AgeBand.ADULT.monthlyOutflowRate()), filled2, posts2, wages, wage, 0, .55);
            check("...and in the thirteenth month it drops off", u.onEi(), 0, 1e-9);
            check("...into the off-EI group, whole", u.getDroppedOffEi(), before * (1 - AgeBand.ADULT.monthlyOutflowRate()), 1e-6);
            check("nobody past the twelfth month is paid", u.getBenefitsPaid(), 0, 1e-12);

            // Pro rata: a hundred in the pool, a hundred arrivals, fifty openings.
            Unemployment w = new Unemployment();
            double[] f0 = new double[tiers]; f0[unskilled] = 500;
            double[] p0 = new double[tiers]; p0[unskilled] = 600;
            w.advanceMonth(100, f0, p0, wages, wage, 0, .55);
            w.noteArrivals(100);
            double[] f1 = f0.clone(); f1[unskilled] = 550;
            double expectedPool = 100 - 25 + 75 - 100 * AgeBand.ADULT.monthlyOutflowRate();
            w.advanceMonth(expectedPool, f1, p0, wages, wage, 0, .55);
            check("fifty openings go half to the pool...", w.getLocalHires(), 25, 1e-9);
            check("...and half to the arrivals", w.getArrivalHires(), 25, 1e-9);
            check("the arrivals who did not get one are on EI (Jerus: \"same as locals\")",
                    w.getCohort(0), 75, 1e-9);
            check("...at the unskilled rate", w.getBenefitsPaid() - w.getCohort(1) * .55 * wage,
                    75 * .55 * wage, 1e-6);
            check("...and nobody entered the pool by a door the flows do not name", w.getEntrants(), 0, 1e-6);

            // The cap: an elite wage is insured at 1.66 unskilled wages, no more.
            Unemployment x = new Unemployment();
            double[] wx = new double[tiers]; wx[PayTier.ELITE.ordinal()] = 15.600 * PriceLevel.FACTOR; wx[unskilled] = wage;
            double[] fx = new double[tiers]; fx[PayTier.ELITE.ordinal()] = 10;
            x.advanceMonth(0, fx, fx.clone(), wx, wage, 0, .55);
            x.advanceMonth(10, new double[tiers], new double[tiers], wx, wage, 0, .55);
            check("an elite claim is capped at the maximum insurable earnings",
                    x.getBenefitsPaid(), 10 * .55 * wage * Unemployment.MAX_INSURABLE_MULTIPLE, 1e-9);

            // Evictions: forty could not pay, a quarter leave, the rest have no home.
            Unemployment e = new Unemployment();
            e.advanceMonth(100, f0, p0, wages, wage, 0, .55);
            for (int m = 0; m < 12; m++) e.advanceMonth(100, f0, p0, wages, wage, 0, .55);
            assertTrue("fixture: the pool is off EI", e.getOffEi() > 99);
            e.noteEvicted(40);
            double leaving = e.takeEvicted();
            check("a quarter of the evicted leave the city", leaving, 10, 1e-9);
            check("...and the rest have no home", e.getUnhoused(), 30, 1e-9);
            check("...and are no longer looking for a door", e.getHoused(), e.getPool() - 30, 1e-9);
        }

        /* ============ 4b. a residue is nobody (PH1) ============ */
        System.out.println("\n--- a pool's last digit is nobody off EI (PH1) ---");
        {
            double wage = 3.460 * PriceLevel.FACTOR;
            double[] wages = new double[tiers];
            wages[unskilled] = wage; wages[skilled] = 4.500 * PriceLevel.FACTOR;
            double out = AgeBand.ADULT.monthlyOutflowRate();

            // Everybody's claim is young: nobody can be off EI, whatever a rounding leaves.
            Unemployment u = new Unemployment();
            double[] filled = new double[tiers], posts = new double[tiers];
            filled[skilled] = posts[skilled] = RESIDUE_POSTS;
            u.advanceMonth(0, filled, posts, wages, wage, 0, .55);
            double[] fewer = filled.clone(), fewerPosts = posts.clone();
            fewer[skilled] -= RESIDUE_POSTS / 2; fewerPosts[skilled] -= RESIDUE_POSTS / 2;
            u.advanceMonth(RESIDUE_POSTS / 2, fewer, fewerPosts, wages, wage, 0, .55);
            double up = Math.nextUp(u.getPool() - u.getPool() * out);
            u.advanceMonth(up, fewer, fewerPosts, wages, wage, 0, .55);
            assertTrue("fixture: the pool is a last digit over what the flows leave, and no door brought it",
                    u.getEntrants() > 0 && u.getEntrants() <= 2 * Math.ulp(up));
            assertTrue("a pool one last digit up puts nobody off EI", u.getOffEi() == 0);
            check("...and the groups are the pool", u.getPool(), up, Math.ulp(up));
            check("...every one of them on EI", u.onEi(), up, Math.ulp(up));
            double down = Math.nextDown(u.onEi() - u.onEi() * out);
            u.advanceMonth(down, fewer, fewerPosts, wages, wage, 0, .55);
            assertTrue("...nor one last digit down", u.getOffEi() == 0 && Math.abs(u.getPool() - down) <= Math.ulp(down));

            // Seeded towns that lose posts every month of their first year: no claim has ended, so nobody is off EI.
            java.util.Random random = new java.util.Random(RESIDUE_SEED);
            int months = 0, offEi = 0, apart = 0, inexact = 0;
            for (int town = 0; town < RESIDUE_TOWNS; town++) {
                Unemployment t = new Unemployment();
                double[] f = new double[tiers];
                f[skilled] = RESIDUE_POSTS * (1 + random.nextDouble());
                t.advanceMonth(0, f, f.clone(), wages, wage, 0, .55);
                for (int m = 1; m < Unemployment.EI_MONTHS; m++) {
                    double lost = f[skilled] * .02 * random.nextDouble();
                    double death = .001 * random.nextDouble();
                    double existing = t.getPool();
                    f = f.clone();
                    f[skilled] -= lost;
                    // The flows in another order than the pool's own: a last digit either way.
                    double pool = (existing + lost) - existing * (death + out);
                    t.advanceMonth(pool, f, f.clone(), wages, wage, death, .55);
                    months++;
                    if (t.getOffEi() != 0) offEi++;
                    if (t.getEntrants() != 0 || t.getOtherExits() != 0) inexact++;
                    if (Math.abs(t.getPool() - pool) > 4 * Math.ulp(pool)) apart++;
                }
            }
            assertTrue("fixture: in " + inexact + " of " + months + " seeded months the pool is a digit off the flows", inexact > 0);
            assertTrue("no group is made from one in any of them (" + offEi + ")", offEi == 0);
            assertTrue("...and the groups sum to the pool in all of them (" + apart + ")", apart == 0);

            // A residue a save holds is nobody from its next month; it went on from month to month.
            Unemployment held = new Unemployment();
            double[] state = u.toSaveArray();
            state[2 * Unemployment.EI_MONTHS] = 0x1p-43;   // offEi, after the cohorts' people and wages
            held.restore(state);
            assertTrue("fixture: a save with PH1's 2^-43 of an adult off EI", held.getOffEi() == 0x1p-43);
            held.advanceMonth(held.getPool() * (1 - out), fewer, fewerPosts, wages, wage, 0, .55);
            assertTrue("...holds nobody off EI a month later", held.getOffEi() == 0);

            // Real people are not a residue, however few: a ten-thousandth of one, in a pool of a thousand.
            Unemployment few = new Unemployment();
            state = u.toSaveArray();
            state[2 * Unemployment.EI_MONTHS] = 1e-4;
            few.restore(state);
            few.advanceMonth(few.getPool() * (1 - out), fewer, fewerPosts, wages, wage, 0, .55);
            check("a ten-thousandth of an adult off EI ages out as everybody does, and stays", few.getOffEi() / 1e-4, 1 - out, 1e-9);

            // People who come into the pool by no door the flows name are off EI, as they were.
            Unemployment more = new Unemployment();
            more.restore(u.toSaveArray());
            more.advanceMonth(more.getPool() * (1 - out) + 7, fewer, fewerPosts, wages, wage, 0, .55);
            check("seven who enter the pool are off EI, as they were", more.getOffEi(), 7, 1e-9);
            check("...counted as entrants", more.getEntrants(), 7, 1e-9);
            Unemployment empty = new Unemployment();
            empty.advanceMonth(0, filled, posts, wages, wage, 0, .55);
            empty.advanceMonth(3, filled, posts, wages, wage, 0, .55);
            check("...and a pool that held nobody holds the three who came", empty.getOffEi(), 3, 1e-12);
        }

        /* ============ 5. the books ============ */
        System.out.println("\n--- the ledgers outside the families ---");
        {
            HouseholdBalance bal = new HouseholdBalance();
            double[] count = new double[1];
            bal.setOutsideCensus(c -> {
                if (c instanceof UnemployedHousehold u) {
                    return switch (u.status()) { case ON_EI -> 50; case OFF_EI -> count[0]; case UNHOUSED -> 0; };
                }
                if (c instanceof StudentHousehold) return 20;
                if (c instanceof OrphanHousehold o) return o.band() == AgeBand.BABY ? 10 : 0;
                return 0;
            });
            bal.setRentShares(c -> c instanceof OrphanHousehold ? 0 : c instanceof StudentHousehold ? 2 : 1);
            int R = HouseholdBalance.ROWS;
            double[] pay = new double[R];
            pay[HouseholdAccounts.UNEMPLOYED] = 50 * 1.9;      // the EI bill
            pay[HouseholdAccounts.STUDENTS] = 20 * .5;          // the grants
            double[] fees = new double[R];
            double[] bought = new double[R];

            // The cause: forty off EI with nothing saved and a rent of one.
            count[0] = 40;
            bal.advanceMonth((s, tier) -> 0, pay, 1.0, fees, bought, .3, .05, 1);
            UnemployedHousehold on = bal.unemployed(UnemployedHousehold.Status.ON_EI);
            UnemployedHousehold off = bal.unemployed(UnemployedHousehold.Status.OFF_EI);
            check("the EI bill goes to those on EI", on.disposable(), 1.9, 1e-9);
            check("...and nobody past it shares it", off.disposable(), 0, 1e-12);
            check("an off-EI household that cannot pay its rent is evicted by the share unpaid",
                    bal.getEvicted(), 40, 1e-9);

            // A student's rent is two, the grant a half, and a new student arrives
            // with a month and a half of the grant saved.
            StudentHousehold st = bal.students();
            double livingGap = 2 - .5;
            double shortAfterSavings = CellSpread.shortfall(livingGap,
                    .5 * HouseholdBalance.OPENING_BUFFER_MONTHS, CellSpread.SAVINGS_SIGMA);
            check("a student is paid the grant", st.disposable(), .5, 1e-9);
            assertTrue("...cannot run out: nothing unfunded (Jerus: \"can't run out, for now\")", st.unfunded() == 0);
            check("...because the student loan covered what the savings could not", st.studentBorrowed(),
                    shortAfterSavings, 1e-9);
            double openingSavings = .5 * HouseholdBalance.OPENING_BUFFER_MONTHS;
            double livingSavingsDraw = livingGap - shortAfterSavings;
            double savingsAfterLiving = openingSavings - livingSavingsDraw;
            double unexpectedBill = Bank.CARD_SHOCK_MONTHS * .5;
            double unexpectedTail = CellSpread.shortfall(unexpectedBill,
                    savingsAfterLiving, CellSpread.SAVINGS_SIGMA);
            double expectedCardDraw = Bank.CARD_SHOCK_CHANCE
                    * Bank.cardAccess(.5, st.tier(), 0) * unexpectedTail;
            check("...the bank lends only the unexpected bill, not the living gap",
                    st.borrowed(), expectedCardDraw, 1e-9);
            check("...the savings draw is the living draw plus the shock's closed-form saving share",
                    st.drawn(), livingSavingsDraw + Bank.CARD_SHOCK_CHANCE
                            * (unexpectedBill - unexpectedTail), 1e-9);
            check("...its card balance is that emergency draw and its fee",
                    st.debt(), expectedCardDraw * (1 + Bank.LOAN_FEE), 1e-9);
            check("the treasury lent it", bal.totalStudentBorrowed(), 20 * shortAfterSavings, 1e-9);

            OrphanHousehold baby = bal.orphans(AgeBand.BABY);
            check("an orphan has no income", baby.disposable(), 0, 0);
            assertTrue("...and goes without", baby.planned() == 0 && baby.subsistence() > 0);

            // A graduate carries the loan into a family and repays a 114th of it.
            HouseholdBalance grad = new HouseholdBalance();
            double[] students = { 10 };
            double[] singles = { 0 };
            grad.setOutsideCensus(c -> c instanceof StudentHousehold ? students[0] : 0);
            double[] payG = new double[R];
            payG[HouseholdAccounts.STUDENTS] = 0;
            grad.advanceMonth((s, tier) -> 0, payG, .1, new double[R], new double[R], .3, .05, 1);
            double owed = grad.students().studentDebt();
            assertTrue("fixture: the students owe something", owed > 0);
            students[0] = 0;
            singles[0] = 10;
            double[] payW = new double[R];
            payW[unskilled] = 10 * 3.460 * PriceLevel.FACTOR;
            // ...in a home its take-home covers (REV-HL2's dry run): at the students' .1 the rent was past the pay (0.0896), and since
            // HL2 a graduate short of its fixed bills keeps part of its instalment owed (BankCheck 6b), which is not this fixture's subject.
            double paidRent = .05;
            grad.advanceMonth((s, tier) -> s == FamilyStructure.SINGLE_ADULT && tier == PayTier.UNSKILLED ? singles[0] : 0,
                    payW, paidRent, new double[R], new double[R], .3, .05, 1);
            Household family = grad.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
            assertTrue("fixture: the graduates' take-home covers their rent and their instalment", family.unfunded() == 0);
            check("the graduates repay a 114th of what they brought", family.studentRepaid(), owed / 114, 1e-9);
            check("...and owe the rest", family.studentDebt(), owed - owed / 114, 1e-9);

            // A college that never changes size: ten students, ten working singles,
            // and five of the students finish. On the net rule nothing moved.
            HouseholdBalance college = new HouseholdBalance();
            college.setOutsideCensus(c -> c instanceof StudentHousehold ? 10 : 0);
            java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> ten =
                    (s, tier) -> s == FamilyStructure.SINGLE_ADULT && tier == PayTier.UNSKILLED ? 10 : 0;
            college.advanceMonth(ten, payW, paidRent, new double[R], new double[R], .3, .05, 1);
            double each = college.students().studentDebt();
            assertTrue("fixture: the students owe something", each > 0);
            Household worker = college.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
            assertTrue("fixture: the workers owe nothing", worker.studentDebt() == 0);
            college.setGraduates(5);
            college.advanceMonth(ten, payW, paidRent, new double[R], new double[R], .3, .05, 1);
            assertTrue("fixture: the workers' take-home covers their rent and the instalments they took on", worker.unfunded() == 0);
            check("five graduates leave a student body that did not change size", college.getLastGraduated(), 5, 0);
            check("...with their loans, to the working households", worker.studentDebt() + worker.studentRepaid(),
                    each * 5 / 10, 1e-9);
            check("...who start repaying them", worker.studentRepaid(), each * 5 / 10 / 114, 1e-9);
            check("the freshers in their places owe nothing yet: the students' loan is halved, plus this month's",
                    college.students().studentDebt(), each / 2 + college.students().studentBorrowed(), 1e-9);
            check("nothing written off: a graduate is not a leaver", college.getStudentDebtTakenAway(), 0, 0);
            college.advanceMonth(ten, payW, .1, new double[R], new double[R], .3, .05, 1);
            check("...and it happens once", college.getLastGraduated(), 0, 0);
        }

        /*
         * ----- the typed market's tenant past EI is evicted as main's (RES3, 2026-11-25) -----
         * The typed market bills only a door a household funds, so a household past EI with nothing saved
         * owes no rent at all; main's test read rentDue > 0 as "holds a home" and never struck it. The cause:
         * forty past EI with nothing saved, a bill of a half each they cannot pay, and no door they fund.
         */
        {
            HouseholdBalance typed = new HouseholdBalance();
            typed.setOutsideCensus(c -> c instanceof UnemployedHousehold u
                    ? switch (u.status()) { case ON_EI -> 50; case OFF_EI -> 40; case UNHOUSED -> 0; } : 0);
            typed.setRentShares(c -> 1);
            typed.setRentBills(c -> 0);
            int R = HouseholdBalance.ROWS;
            double[] pay = new double[R], fees = new double[R];
            pay[HouseholdAccounts.UNEMPLOYED] = 50 * 1.9;
            fees[HouseholdAccounts.UNEMPLOYED] = 90 * .5;
            typed.advanceMonth((s, tier) -> 0, pay, 1.0, fees, new double[R], .3, .05, 1);
            UnemployedHousehold off = typed.unemployed(UnemployedHousehold.Status.OFF_EI);
            assertTrue("fixture: the household past EI owes no rent on the typed market and cannot pay its other bills",
                    off.unfunded() > 0);
            check("...and is evicted all the same, every one of the forty (RES3)", typed.getEvicted(), 40, 1e-9);
        }

        /* ============ 6. health ============ */
        System.out.println("\n--- the unhoused and the orphans ---");
        {
            Health h = new Health();
            h.advanceMonth(1_000, 1_000, 7, 0, 0, 0);
            double housed = h.getSickRate();
            Health hu = new Health();
            hu.advanceMonth(1_000, 1_000, 7, 0, 0, .10);
            check("a tenth of the city unhoused adds their extra sickness over the baseline",
                    hu.getSickRate() - housed, .10 * hu.getBaselineRate() * (Unemployment.UNHOUSED_SICKNESS - 1), 1e-12);

            double[] factors = { 1, 1, 1, 1, 1 };
            double[] uncared = Healthcare.mortalityFactors(0, 0, 0);
            double[] inBand = { 100, 100, 100, 100, 100 };
            double[] unhoused = { 0, 0, 0, 10, 0 };
            double[] orphans = { 20, 0, 0, 0, 0 };
            double[] out = Unemployment.blendMortality(factors, uncared, inBand, unhoused, orphans);
            check("a tenth of the adults unhoused die 3.7 times as fast",
                    out[AgeBand.ADULT.ordinal()], .9 + .1 * Unemployment.UNHOUSED_MORTALITY, 1e-12);
            check("a fifth of the babies orphaned die at the rate of a baby nobody cares for",
                    out[AgeBand.BABY.ordinal()], .8 + .2 * uncared[AgeBand.BABY.ordinal()], 1e-12);
            assertTrue("...which is faster than any cared-for baby", uncared[AgeBand.BABY.ordinal()] > 1);
            check("a band with nobody outside is untouched", out[AgeBand.CHILD.ordinal()], 1, 0);
        }

        /* ============ 7. a real city: the treasury and the books agree ============ */
        System.out.println("\n--- a city: EI, the premium and the books ---");
        {
            Game g = new Game(GameFiles.scratch("outsidecheck"));
            quietly(() -> {
                g.run();
                // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): EI, the premium and the books are this section's subject, and until OP1 on
                // history's dates they were shut until 1940. Since OP1 every lever is open from the founding, and the defaults are put back
                // before a month has run.
                g.getEconomyManager().getTaxPolicy().reset();
                // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
                // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
                // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
                g.setCashForTest(Founding.WEALTHY_CASH);
                g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 100_000_000L);
                // More homes than posts, so the city has people out of work,
                // and one mill whose closing takes posts that are filled.
                g.buildStack(t(g, "House"), 400, true);
                g.buildStack(t(g, "Small Grocery Store"), 2, true);
                /*
                 * THE MILLS STAND FROM THE START (0.7.17). The closing below is
                 * of the business with the most filled posts, meant to be a
                 * mill. Since every building gets the crew it can use
                 * (BuildingManager, EVERY BUILDING GETS THE CREW IT CAN USE) the
                 * bakeries on site beside the coal plant and the water works
                 * had not opened by month sixty; the biggest employer was the
                 * bank's branch, and closing it moved no bill a month's lag
                 * would show. Standing, the mills are the closing the premise
                 * describes; the houses, the shops and the works are still built.
                 */
                g.buildStack(t(g, "Industrial Bakery"), 2, true);
                g.buildStack(t(g, "Coal Power Plant"), 1, true);
                g.buildStack(t(g, "Water Treatment Plant"), 1, true);
                g.buildStack(t(g, "Paved Road"), 4, true);
                g.buildStack(t(g, "Walk-in Clinic"), 1, true);
                g.simulateMonths(CITY_MONTHS);
            });
            EconomyManager e = g.getEconomyManager();
            Unemployment u = g.getUnemployment();
            // The ring's bill on the pool the sixtieth month opens with: what
            // the month pays and credits at its top since 0.7.3.
            double opensWith = u.getBenefitsPaid();
            quietly(() -> g.simulateMonths(1));
            check("the treasury pays the EI the ring struck on the pool the month opened with",
                    e.getEiBenefits(), opensWith, 1e-9);
            check("the premium is the dial times the staffed wage bill",
                    e.getEiPremiums(), e.getTaxPolicy().getEiPremiumRate()
                            * g.getPopulationManager().getTotalWage(), 1e-6);
            // ...at the month's strike, before its classes (EDU2; REV-EDU2 P1-3): the students enrolled after it were in the pool and are out of
            // the labour force at the month's end. The families hold the students as the strike had them (setSeekers()).
            FamilyModel f = g.getFamilies();
            PopulationManager people = g.getPopulationManager();
            double enrolled = people.getStudyingTotal() - f.getSeekers(FamilyModel.Seeker.STUDENT);
            assertTrue("fixture: the town has students, and the month's classes moved the pool by whole people", people.getStudyingTotal() > 0
                    && Math.round(people.getLabourForce() + enrolled - people.getJobsFilled()) != Math.round(people.getLabourForce() - people.getJobsFilled()));
            check("the pool is the labour market's: the unemployed as the month's end has them, and the students enrolled since the strike",
                    u.getPool(), Math.round(people.getLabourForce() + enrolled - people.getJobsFilled()), 1e-6);

            double adults = 0;
            for (FamilyStructure s : FamilyStructure.values()) adults += f.totalOf(s) * s.membersOf(AgeBand.ADULT);
            check("the families hold the adults who are not outside them",
                    adults + f.getOutsideAdults(), g.getCohorts().get(AgeBand.ADULT), 1e-6);

            /*
             * THE CAUSE, in two steps, and CAUSED (FS16). A founding city has
             * more posts than people, so nobody is out of work and no closing
             * can put anybody on EI. So: the adults are set at OVERSUPPLY times
             * the posts the city offers, which fills every post and leaves a
             * pool; then the business with the most filled posts closes, and its
             * posts go with it. The adults were once added half as many again
             * "as many times as it takes, up to four" to a city played for sixty
             * months (0.7.7: once was barely enough, and a 0.7.7 city of 2,051
             * posts had nobody over): the pool was found on the sixtieth month's
             * town, and is set now. The pyramid is handed back named:
             * this array is as wide as THIS build's band list, and the nameless
             * path is five bands for ever - handed over unnamed it was refused
             * whole and the adults never arrived.
             */
            double[] pyramid = g.getCohorts().toSaveArray();
            pyramid[AgeBand.ADULT.ordinal()] = OVERSUPPLY * g.getPopulationManager().getTotalJobs();
            g.getCohorts().restore(PopulationCohorts.saveBands(), pyramid);
            quietly(() -> g.simulateMonths(2));
            BuildingsTemplate biggest = null;
            long biggestJobs = 0;
            for (BuildingsTemplate b : g.getBuildingManager().getTemplates()) {
                if (b.getSector() == null || b.getTotalJobs() <= 0) continue;
                // Not the builders (HS1): a depot's posts are offered only while it has work
                // (BuildingManager.getTotalJobs(), THE POSTS A SECTOR OFFERS), so closing idle
                // depots cost no filled post - HS1's city had twelve, its biggest employer on paper.
                if (Sectors.CONSTRUCTION.equals(b.getSector())) continue;
                long jobs = b.getTotalJobs() * g.getBuildingManager().getQuantity(b.getId());
                if (jobs > biggestJobs) { biggestJobs = jobs; biggest = b; }
            }
            final BuildingsTemplate closing = biggest;
            double filledBefore = g.getPopulationManager().getJobsFilled();
            System.out.printf("   before: %,d posts, %,d filled, %,.0f out of work; closing every %s (%,d posts)%n",
                    g.getPopulationManager().getTotalJobs(), g.getPopulationManager().getJobsFilled(), u.getPool(),
                    closing == null ? "-" : closing.getName(), biggestJobs);
            assertTrue("fixture: the city has more workers than posts", u.getPool() > 0 && closing != null);
            double beforeClosing = u.getBenefitsPaid();
            /*
             * EVERY STACK OF IT, AND THE DEPOTS WITH IT (HS1). BuildingManager.retire()
             * scraps from the first stack of the template it finds and returns, even an
             * empty one, so a template built in several stacks would be only partly
             * closed: the fixture closes every stack of it by hand. And the depots go
             * too: their posts are withheld while they have no work, and offered the
             * month a building wave gives them some - on HS1's city 344 more posts in
             * the closing month than before it, which no closing of one works outran.
             */
            long[] scrappedAll = new long[1];
            quietly(() -> {
                if (closing != null) {
                    for (BuildingsStacks stack : g.getBuildingManager().getStacksView()) {
                        boolean depot = Sectors.CONSTRUCTION.equals(stack.getBuilding().getSector());
                        if ((stack.getBuilding().getId() != closing.getId() && !depot) || stack.getQuantity() <= 0) continue;
                        if (!depot) scrappedAll[0] += stack.getQuantity();
                        stack.removeQuantity(stack.getQuantity());
                    }
                }
                g.simulateMonths(1);
            });
            System.out.printf("   closed %,d of them%n", scrappedAll[0]);
            System.out.printf("   after: %,d posts, %,d filled, %,.0f out of work, %,.0f jobs lost, %,.0f on EI%n",
                    g.getPopulationManager().getTotalJobs(), g.getPopulationManager().getJobsFilled(), u.getPool(),
                    u.getJobsLost(), u.onEi());
            assertTrue("fixture: the closing cost filled posts",
                    g.getPopulationManager().getJobsFilled() < filledBefore);
            assertTrue("...and put people on EI", u.getJobsLost() > 0 && u.onEi() > 0);
            /*
             * EI IS PAID AND CREDITED IN THE SAME MONTH (0.7.3). Until then the
             * out of work were credited at the top of a month the bill the
             * treasury had paid at the bottom of the one before: the same
             * figure a month apart, invisible to the audit because households
             * are outside its pools. The closing is what makes it visible - it
             * moves the bill in the month it happens - so the closing month
             * and the month after are both read: in each, what the out of
             * work were credited is what the treasury paid, and what it paid
             * is the ring's bill on the pool that month opened with.
             */
            HouseholdAccounts books = g.getHouseholds();
            check("the closing month pays the EI of the pool it opened with",
                    e.getEiBenefits(), beforeClosing, 1e-9);
            check("...and the out of work are credited that figure, the same month (on their own row and at their families' tables)",
                    outOfWorkCredited(books), e.getEiBenefits(), 1e-9);
            double struck = u.getBenefitsPaid();
            assertTrue("fixture: the closing moved the bill, so a month's lag would show",
                    struck > beforeClosing + 1e-6);
            assertTrue("fixture: there is EI to pay", struck > 0);
            MoneyAudit.Result closed = g.getLastMoneyAudit();
            quietly(() -> g.simulateMonths(1));
            check("the month after pays the bill the closing struck",
                    e.getEiBenefits(), struck, 1e-9);
            check("...and the out of work are credited it in the month it is paid",
                    outOfWorkCredited(books), struck, 1e-9);
            /*
             * THE FAMILIES BID FOR A HOME ON WHAT THEY ARE PAID (HF1, REV-HF1 P1). Since HF1 the out of work at a family's table are in
             * its working cell, and the housing clearing priced every grown-up of a working cell at a full net wage (Game
             * .clearTypedHousing()'s currentIncome): the families bid on a wage nobody was paid, and a layoff did not lower what they
             * could pay for a home. In the month after the closing, every working cell with grown-ups at its table out of work is
             * priced at its earners' net wages and their EI: the tier's net wage, as the clearing has always averaged it over the
             * tier's jobs, on the cell's earners, and on each of those at the table the EI the tier's row is paid by the out of work
             * at its tables (HouseholdAccounts' rows).
             */
            double[] net = new double[PayTier.values().length];
            int[] kinds = new int[net.length];
            double[] wageOf = people.getWagesPerType();
            for (JobType job : JobType.values()) {
                int tier = PayTier.of(job).ordinal();
                net[tier] += wageOf[job.ordinal()] * Math.max(0, 1 - e.getTaxPolicy().payslipShare(WageBand.of(job)));
                kinds[tier]++;
            }
            for (int t = 0; t < net.length; t++) if (kinds[t] > 0) net[t] /= kinds[t];
            double worstBid = 0, cellsAtTable = 0, wageBid = 0, paidBid = 0;
            for (Household c : g.getHouseholdBalance().cells()) {
                if (!(c instanceof WorkingHousehold) || c.shape() == null) continue;
                double share = f.outOfWorkAtTable(c.shape()), struckBid = g.getStruckHousingIncome(c.key());
                if (share <= 0 || !Double.isFinite(struckBid)) continue;
                int t = c.tier().ordinal();
                double at = books.getOutOfWorkAtTable(c.tier()), each = at > 0 ? books.getRowBenefits(t) / at : 0;
                double expected = net[t] * c.earningWeight() * (1 - share) + c.grownUps() * share * each;
                worstBid = Math.max(worstBid, Math.abs(struckBid - expected) / Math.max(1, expected));
                cellsAtTable++;
                wageBid += c.households() * net[t] * c.earningWeight();
                paidBid += c.households() * struckBid;
            }
            System.out.printf("   %,.0f working cells with the out of work at their tables (%.2f%% of their grown-ups): their households bid on %,.2f"
                    + " a month in all, not the %,.2f of a full wage for every grown-up%n", cellsAtTable, 100 * f.outOfWorkAtTableShare(), paidBid, wageBid);
            double tablesPaid = 0;
            for (PayTier t : PayTier.values()) tablesPaid += books.getRowBenefits(t.ordinal());
            assertTrue("fixture: after the closing some of the out of work are at a family's table, and the tables are paid EI",
                    cellsAtTable > 0 && f.getOutOfWorkAtTable() > 0 && tablesPaid > 0);
            assertTrue("...so the families at those tables bid less than a full wage for every grown-up", paidBid < wageBid);
            check("a working cell bids for a home on its earners' net wages and its table's EI, not a wage for every grown-up (relative, the worst cell)",
                    worstBid, 0, 1e-9);
            /*
             * ...AND HOUSEHOLD MONEY DRAWS WHAT THEY ARE PAID (HF1, 2026-12-05). HouseholdFlow.of drew a household's wages as a wage
             * for every earner and its pension band as the income less that, so a family with an adult out of work at its table drew
             * a negative pension, refused, and a flow that missed its left over (SankeyCheck, HF1's second dry run: COUPLE at
             * UNSKILLED, -8.06e-4). Compare the three lines with the payslips of the households actually settled.
             * The new census used to quote a bid above has already moved some of those adults (HHS2).
             */
            double worstFlow = 0, worstLeft = 0, eiDrawn = 0, cellsWithEi = 0, worstSum = 0;
            int refused = 0;
            for (FamilyStructure shape : FamilyStructure.values()) {
                for (PayTier tier : PayTier.values()) {
                    if (shape.isRetired()) continue;
                    double homes = 0, pay = 0, ei = 0;
                    for (Household c : g.getHouseholdBalance().stagesOf(shape, tier)) if (c.households() > 0) {
                        homes += c.households();
                        pay += c.households() * c.allocation.payShare() * books.getRowWages(tier.ordinal());
                        ei += c.households() * c.allocation.ei();
                    }
                    if (ei <= 0) continue;
                    HouseholdAccounts.Statement s = books.statementFor(f, shape, tier);
                    double wages = 0, benefit = 0, pension = 0;
                    for (HouseholdAccounts.Receipt receipt : s.receipts()) {
                        if (receipt.key().equals(HouseholdFlow.WAGES)) wages = receipt.amount();
                        if (receipt.key().equals(HouseholdFlow.BENEFITS)) benefit = receipt.amount();
                        if (receipt.key().equals(HouseholdFlow.PENSION)) pension = receipt.amount();
                    }
                    HouseholdAccounts.IncomeParts in = new HouseholdAccounts.IncomeParts(wages, benefit, pension);
                    worstFlow = Math.max(worstFlow, Math.max(Math.abs(wages - pay / homes),
                            Math.max(Math.abs(benefit - ei / homes), Math.abs(pension))));
                    cellsWithEi++;
                    Sankey flow = HouseholdFlow.of(books, f, shape, tier);
                    refused += flow.refused().size() + flow.foot().size();
                    worstFlow = Math.max(worstFlow, Math.max(Math.abs(flow.out(HouseholdFlow.BENEFITS) - in.benefit()),
                            Math.max(Math.abs(flow.out(HouseholdFlow.WAGES) - in.wages()), Math.abs(flow.out(HouseholdFlow.PENSION) - in.pension()))));
                    worstLeft = Math.max(worstLeft, Math.abs(HouseholdFlow.left(flow) - s.left()));
                    worstSum = Math.max(worstSum, Math.abs(in.total() - s.income()));
                    eiDrawn += homes * flow.out(HouseholdFlow.BENEFITS);
                }
            }
            System.out.printf("   %,.0f shape-and-tier cells with EI at their tables; their flows draw %,.4f of it a month in all%n", cellsWithEi, eiDrawn);
            assertTrue("fixture: some families with an adult out of work at their table are paid EI in their statement", cellsWithEi > 0);
            check("the settled households draw the tier rows' entire EI at their tables", eiDrawn, tablesPaid, 1e-9);
            check("a family's statement takes in its earners' wages, its table's EI and its pensions, no more (the worst cell)", worstSum, 0, 0);
            assertTrue("Household money's flow of each refuses no band and foots at every node (" + refused + " refused or not footing)", refused == 0);
            check("...draws its wages, its table's EI and its pensions as the statement's three, each a band of its own (the worst cell)",
                    worstFlow, 0, 1e-9);
            check("...and ends in the statement's left over (the worst cell)", worstLeft, 0, 1e-5);
            MoneyAudit.Result r = g.getLastMoneyAudit();
            assertTrue("and both months pass the money audit",
                    closed.relative() < 1e-6 && r.relative() < 1e-6);
        }

        /* ============ 8. a city with a college: the students' money, and a save ============ */
        System.out.println("\n--- a city with a college: grants, loans, tuition, and a save ---");
        try {
            java.nio.file.Path root = TempDirs.create("outsidecheck");
            GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
            Game g = new Game(files);
            double[] worstAudit = new double[1];
            double[] lentEver = new double[1];
            double[] repaidEver = new double[1];
            double[] graduatedEver = new double[1];
            double[] graduatesMissed = new double[1];
            double[] finishedBefore = new double[1];
            // The students and the wage each month OPENS with: the grant is
            // struck on them and paid at the top of the month (0.7.1).
            double[] grantStudents = new double[1], grantWage = new double[1], grantIndex = new double[1];
            quietly(() -> {
                g.newGame();
                // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): the students' grant and loans are this section's subject, and until OP1 they
                // were shut until 1939 on history's dates. Since OP1 every lever is open from the founding, and the defaults are put back before
                // a month has run.
                g.getEconomyManager().getTaxPolicy().reset();
                g.getGovernmentInvestor().spend(-900_000_000 * PriceLevel.FACTOR);
                g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
                String[][] plan = {
                    {"Low-Rise Apartments", "120"}, {"General Hospital", "3"}, {"Small Grocery Store", "14"},
                    {"Coal Power Plant", "4"}, {"Water Treatment Plant", "4"}, {"Paved Road", "60"},
                    {"Construction Depot", "6"}, {"Elementary School", "14"}, {"Middle School", "14"},
                    {"High School", "10"}, {"Community College", "6"}, {"University", "3"},
                    // Policed since the prisons (2026-09-11): with none, the
                    // thefts hand the students enough to never need a loan,
                    // and this fixture is about the loans.
                    {"Police Station", "1"}};
                for (String[] b : plan) g.buildStack(t(g, b[0]), Integer.parseInt(b[1]), true);
                /* THE THIRTY-NINTH SIGHTING of "a fixture has to cause the
                   condition under test, not stand next to it" - and this
                   fixture has now been caught twice, which is its own lesson.

                   At a subsidy of .8 the students were short because the TOWN
                   was poor, and both times something made the town richer the
                   loans stopped: first the thefts (before there were police),
                   now Business Services, which opens in a college town by
                   design because a college town is where it belongs - 3,213
                   students instead of 1,635, and every one of them self-funded.

                   So the shortfall comes from the fixture's own dial now. At
                   .15 the students carry eighty-five percent of a university
                   course, which no plausible savings cover, and the loan path
                   is exercised whatever the town is worth. The grant and
                   tuition assertions below compare against figures computed
                   from the dial, so they move with it and keep their meaning. */
                g.getEducation().setTuitionSubsidy(.15);
                /*
                 * ...AND THE STUDENTS PUT IN (FS16, caused). The town was played
                 * 180 months until the college had students, people had graduated
                 * and the loans had been lent and repaid: three conditions found
                 * on how a played town's schools filled. It is lived for
                 * EducationCheck.TOWN_MONTHS now, which staffs its schools, and
                 * three cohorts are put into the university with EducationCheck.
                 * seeded(): the stayers with their whole course before them,
                 * who borrow at the dial's shortfall; the first finishers, in
                 * their last month, who graduate in the first and carry their
                 * share of the students' loans to the working families in the
                 * second; and the last finishers, who finish in the last month
                 * the section reads.
                 */
                g.simulateMonths(EducationCheck.TOWN_MONTHS);
                assertTrue("fixture: the stayers, the first finishers and the last finishers went into the university's courses",
                        EducationCheck.seeded(g, EducationType.UNIVERSITY, COLLEGE_STAYERS, EducationType.UNIVERSITY.months())
                                && EducationCheck.seeded(g, EducationType.UNIVERSITY, COLLEGE_FIRST_FINISHERS, 1)
                                && EducationCheck.seeded(g, EducationType.UNIVERSITY, COLLEGE_LAST_FINISHERS, COLLEGE_MONTHS));
                for (int m = 0; m < COLLEGE_MONTHS; m++) {
                    // The households are struck at the top of the month and the
                    // schools run in the middle of it, so the census carries out
                    // the ones who finished the month before last: the count the
                    // families were built on last month is the one they left.
                    double finished = finishedBefore[0];
                    finishedBefore[0] = g.getEducation().getFinished();
                    double studentsBefore = g.getHouseholdBalance().students().households();
                    grantStudents[0] = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
                    grantWage[0] = g.getPopulationManager().getWagesPerType()[JobType.NO_DIPLOMA.ordinal()];
                    // The expected price level since 0.7.42 (the anchor), the
                    // price index from 0.7.19: what a FIXED grant is struck at.
                    grantIndex[0] = g.getExpectations().getExpectedLevel();
                    g.simulateMonths(1);
                    double carried = g.getHouseholdBalance().getLastGraduated();
                    graduatedEver[0] += carried;
                    if (m > 0) graduatesMissed[0] = Math.max(graduatesMissed[0],
                            Math.abs(carried - Math.min(finished, studentsBefore)));
                    MoneyAudit.Result r = g.getLastMoneyAudit();
                    worstAudit[0] = Math.max(worstAudit[0], r.relative());
                    lentEver[0] += g.getStudentLoansLent();
                    repaidEver[0] += g.getStudentLoansRepaid();
                }
            });
            FamilyModel f = g.getFamilies();
            EconomyManager e = g.getEconomyManager();
            HouseholdAccounts books = g.getHouseholds();
            double students = f.getSeekers(FamilyModel.Seeker.STUDENT);
            HouseholdBalance hb = g.getHouseholdBalance();
            double onStudents = hb.students().studentDebt() * hb.students().households();
            System.out.printf("   %,.0f students, %,.0f graduated; lent %,.0f, repaid %,.0f over %d months;"
                            + " %,.0f owed now, %,.0f of it by the working families%n",
                    students, graduatedEver[0], lentEver[0], repaidEver[0], COLLEGE_MONTHS, hb.totalStudentDebt(),
                    hb.totalStudentDebt() - onStudents);
            assertTrue("fixture: the college has students", students > 10);
            // ...every student the month opened with, at the wage it opened on:
            // the grant is struck and paid at the top of the month, where the
            // students are credited it (0.7.1).
            // REWRITTEN FOR 0.7.19: the grant's default basis is a fixed amount
            // in founding money at the month's prices (Jerus, "Grant follows
            // prices"; TaxPolicy.DEFAULT_GRANT_BASIS). It was the dial times the
            // unskilled wage, the basis before.
            assertTrue("fixture: the grant is on its default basis, a fixed amount at today's prices",
                    e.getTaxPolicy().getGrantBasis() == TaxPolicy.GrantBasis.FIXED
                            && e.getTaxPolicy().getGrantAmount() == TaxPolicy.DEFAULT_FIXED_GRANT);
            check("the grant is the fixed amount at the month's expected price level, for every student",
                    e.getStudentGrants(), grantStudents[0] * e.getTaxPolicy().getGrantAmount()
                            * grantIndex[0], 1e-6);
            check("the students pay the tuition (Jerus: \"students pay it\")",
                    books.getRowTuition(HouseholdAccounts.STUDENTS), books.getTuition(), 1e-9);
            check("...and no family does", books.getRowTuition(PayTier.UNSKILLED.ordinal()), 0, 0);
            assertTrue("the treasury lent student loans", lentEver[0] > 0);
            check("every month, the students the census saw finish left with their loans",
                    graduatesMissed[0], 0, 1e-9);
            assertTrue("fixture: people graduated", graduatedEver[0] > 100);
            assertTrue("...so the working families carry student loans", hb.totalStudentDebt() - onStudents > 0);
            assertTrue("...and graduates have repaid some of them", repaidEver[0] > 0);
            check("a student is never cut off", g.getHouseholdBalance().students().unfunded(), 0, 0);
            assertTrue("every month passed the money audit", worstAudit[0] < 1e-6);

            double owed = g.getHouseholdBalance().totalStudentDebt();
            double pool = g.getUnemployment().getPool();
            double onEi = g.getUnemployment().onEi();
            double eiRate = e.getTaxPolicy().getEiBenefitRate();
            assertTrue("the city saved", g.saveGame(1, "outside").ok);
            Game back = new Game(files);
            quietly(() -> back.loadGameSave(1));
            check("the student loans came back", back.getHouseholdBalance().totalStudentDebt(), owed, 1e-6);
            check("...and the pool", back.getUnemployment().getPool(), pool, 1e-9);
            check("...and who was on EI", back.getUnemployment().onEi(), onEi, 1e-9);
            check("...and the EI dial", back.getEconomyManager().getTaxPolicy().getEiBenefitRate(), eiRate, 0);
            check("...and the orphans", back.getFamilies().getOrphansTotal(), f.getOrphansTotal(), 1e-9);
            check("...and who finished a course, which the families read next",
                    back.getEducation().getFinished(), g.getEducation().getFinished(), 0);
            assertTrue("fixture: somebody finished that month", g.getEducation().getFinished() > 0);
        } catch (java.io.IOException ex) {
            assertTrue("a temporary directory for the save: " + ex.getMessage(), false);
        }

        System.out.println();
        System.out.println(fails == 0 ? "The people outside the families are on the books." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * What the out of work were credited in the month: the out-of-work row's EI, and since HF1 the EI of those at a family's table, on
     * their family's tier row (HouseholdAccounts: every tier row's benefit is that EI and nothing else).
     */
    static double outOfWorkCredited(HouseholdAccounts books) {
        double credited = books.getRowBenefits(HouseholdAccounts.UNEMPLOYED);
        for (PayTier tier : PayTier.values()) credited += books.getRowBenefits(tier.ordinal());
        return credited;
    }
}
