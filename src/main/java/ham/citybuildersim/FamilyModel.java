package ham.citybuildersim;

/**
 * How the city's people are arranged into households, and what each earns.
 *
 * ==================== THIS IS A PLACEHOLDER ====================
 *
 * It rebuilds every month, it is saved, and it is displayed. It changes NOTHING.
 * `PopulationCheck` asserts a city with it running is identical to one without.
 * See the note in PopulationCohorts about why that assertion exists.
 *
 * ==============================================================
 *
 * WHAT IT DOES
 *
 * Two inputs: the age pyramid (how many babies, children, teens, adults,
 * seniors) and the employed job mix (how many adults are in each pay tier). Out
 * of those it assembles households - a count for every FamilyStructure crossed
 * with every PayTier.
 *
 * ALLOCATION, NOT SIMULATION. Nobody is tracked. The model takes the totals and
 * arranges them into the shapes that fit, in a fixed order, drawing people down
 * until it runs out. Run it twice on the same inputs and you get the same
 * answer, which is what makes it safe to rebuild from scratch every month
 * instead of carrying households across the tick - and carrying them would be a
 * far larger change than this is meant to be.
 *
 * THE ORDER IS THE MODEL, and it is worth being honest that it is a choice
 * rather than a derivation:
 *
 *   1. Seniors first, into their own households, because they cannot be in any
 *      other shape and so cannot compete for anything.
 *   2. Then the shapes with dependants, largest first, so children actually end
 *      up in families rather than being left over after every adult has been
 *      packed into a childless couple.
 *   3. Then couples, then single adults, to soak up whoever is left.
 *
 * Doing it in any other order changes the answer. Largest-first is the version
 * that leaves no orphans, which is the property worth having.
 *
 * WHAT IT DOES NOT DO, so this list is on the record rather than discovered:
 *
 *   - No multi-generational households. Seniors live alone or as couples.
 *   - No mixed-tier couples, per the design: one tier per household.
 *   - Unemployed adults are given a tier by proportion rather than left out,
 *     because a household with no tier has nowhere to sit in the matrix.
 *   - Households do not persist. Nobody has a family they keep.
 */
public class FamilyModel implements HouseholdBalance.Census {

    /**
     * How many households of each shape, at each pay tier.
     *
     * Retired shapes carry no tier, so their whole row sits at index 0 by
     * convention and the other tiers stay empty. Stated because a screen reading
     * a senior row across all six tiers would otherwise look broken.
     */
    private final double[][] households =
            new double[FamilyStructure.values().length][PayTier.values().length];

    /** Adults left over with no household, which should be zero. */
    private double unhoused;

    /* =====================================================================
       THE TWO ADULT STAGES FORM THEIR OWN HOUSEHOLDS (HS2, 2026-11-19)

       The pyramid holds its adults in two stages (AdultStage: the young,
       18-34, and the established, 35-69), and each forms households out of
       its own people. The young take the shapes a young life has - alone, a
       couple, a baby, a child, a baby and a child, a single parent, the
       flatshare - and the established all of them; Jerus's "large family
       would be older adults", and the study's 3.4.

       THE MATRIX ABOVE STAYS THE WHOLE CITY. households[shape][tier] is both
       stages together, so every reader of a shape or a tier - the doors, the
       rent, the screens - reads what it read before; young[shape][tier] is
       the young part of each cell, and the established are the rest. Only
       the households' books ask for a stage (get(shape, tier, stage)).

       THE PEOPLE SPLIT BY STAGE BEFORE THE BUILDER. The families' adults
       pro rata to the pyramid's own two stages (the adults outside the
       families - the out of work, the students, the prisoners, the owners -
       were taken from both alike); their children by the shares a young
       parent has, below. Each stage then keeps its own households, brings
       its own adults home with their children, builds out of what it has
       left in its own order, and is refitted to the jobs on its own. The
       young build first, and the children their builder leaves are offered
       to the established's before the orphan section (offerChildren(), and
       its WHY); what the established's leaves of them is the orphans', and
       the adults left over the unhoused, as they were the one builder's.
       ===================================================================== */

    /** Of the babies in the families, the share with a young parent (under 35): half. A first birth comes at 31 in Canada, and two in five mothers are under 30 at a birth (the study's [S1]); a baby is under six, so half its parents are under 35. */
    public static final double YOUNG_SHARE_OF_BABIES = .5;
    /** Of the children (6-12), the share with a young parent: a quarter, the parents being six to twelve years older than at the birth. */
    public static final double YOUNG_SHARE_OF_CHILDREN = .25;
    /** Of the teens (13-17), the share with a young parent: none, so the young form no shape with a teen in it (AdultStage.forms). */
    public static final double YOUNG_SHARE_OF_TEENS = 0;

    /** The young part of each cell of the matrix: households[shape][tier] less this is the established. Zero for the retired shapes. */
    private final double[][] young =
            new double[FamilyStructure.values().length][PayTier.values().length];

    /** Of the dependants of a band, the share living with a young parent; the adults split by the pyramid, not by this. */
    public static double youngShareOf(AgeBand band) {
        return switch (band) {
            case BABY  -> YOUNG_SHARE_OF_BABIES;
            case CHILD -> YOUNG_SHARE_OF_CHILDREN;
            case TEEN  -> YOUNG_SHARE_OF_TEENS;
            default    -> 0;
        };
    }

    /** ...and of a stage: the young's share, or the rest for the established. */
    private static double shareOfStage(AgeBand band, AdultStage stage) {
        double y = youngShareOf(band);
        return stage == AdultStage.YOUNG ? y : 1 - y;
    }

    /* =====================================================================
       THE HOUSEHOLDS REMEMBER (2026-09-11)

       Jerus: "that way when the model rebuilds it has a reference to try and
       keep but still allow change." Until this, rebuild() built every
       household from nothing every month: the same pyramid and the same jobs
       gave the same families, but nothing a family had been last month
       counted, and the money pool moved wallets between shapes that nobody
       had left.

       Now the builder keeps what still fits. Last month's formed households
       - by shape and pay tier, BEFORE the housing valves turned singles into
       flatshares and doubled families up, because those are answers to this
       month's doors and payslips - are re-placed first, less the share that
       re-forms on its own; any shape the pyramid no longer has the people
       for shrinks by the shortfall; and only the people left over are built
       by the old rule. The pay tiers are then refitted to the jobs, which the
       books require. Jerus's calls: keep what still fits, 1% a month, every
       cell. See claude/the-households-remember.md.

       OFF IN A BARE MODEL. Game switches it on. A FamilyModel a harness builds
       rebuilds from nothing, exactly as the population and housing fixtures
       were written against.
       ===================================================================== */

    /** The share of households that re-form on their own each month. Jerus: 1%. */
    public static final double REFORMING_EACH_MONTH = .01;

    private boolean remembers;
    private final double[][] formed =
            new double[FamilyStructure.values().length][PayTier.values().length];
    private boolean haveFormed;
    private double lastKept, lastReformed, lastNoLongerFit, lastNew;

    /** Switches the memory on; Game does, a bare model does not. */
    public void rememberHouseholds(boolean on) { remembers = on; }
    public boolean remembersHouseholds()       { return remembers; }

    /** Whether there is a record to keep from - false in a new city and a save from before. */
    public boolean hasRecord() { return haveFormed; }

    /** What the builder formed last month, before the valves. The reference. */
    public double getFormed(FamilyStructure shape, PayTier tier) {
        return formed[shape.ordinal()][tier.ordinal()];
    }

    /** ...the young part of it (HS2): the established are getFormed less this. */
    private final double[][] formedYoung =
            new double[FamilyStructure.values().length][PayTier.values().length];

    /** What one stage formed last month (HS2). */
    public double getFormed(FamilyStructure shape, PayTier tier, AdultStage stage) {
        double all = formed[shape.ordinal()][tier.ordinal()];
        double y = Math.max(0, Math.min(all, formedYoung[shape.ordinal()][tier.ordinal()]));
        return stage == AdultStage.YOUNG ? y : all - y;
    }

    /** One stage's part of last month's record, a matrix of its own. */
    private double[][] formedOf(AdultStage stage) {
        double[][] out = new double[FamilyStructure.values().length][PayTier.values().length];
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (PayTier tier : PayTier.values()) out[shape.ordinal()][tier.ordinal()] = getFormed(shape, tier, stage);
        }
        return out;
    }

    /** Households kept from last month's record this month. */
    public double getLastKept()        { return lastKept; }
    /** Households that re-formed on their own, at REFORMING_EACH_MONTH. */
    public double getLastReformed()    { return lastReformed; }
    /** Households the pyramid no longer had the people for: a death, a child grown, a lost job. */
    public double getLastNoLongerFit() { return lastNoLongerFit; }
    /** Households the builder formed from the people left over. */
    public double getLastNew()         { return lastNew; }

    /* =====================================================================
       THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11)

       Jerus: "we are to add a new household structure called unemployed...
       these will just sum up by age." Every adult used to be put in a family
       at the tier mix of the filled jobs, so the out-of-work shared a
       tier's wages. Now the families are built from the adults who WORK, and
       the rest - the unemployed and the full-time students - are handed to
       the balance as households of their own (UnemployedHousehold,
       StudentHousehold). This class still decides where they LIVE: they are
       one-adult households looking for a door, they share five to a home
       with their own kind when priced out or when doors run short, and what
       no valve can place has no home.

       AND THE CHILDREN THE BUILDER LEAVES OUT. The half-of-what's-possible
       throttle takes a half share of each shape in turn, and only three
       shapes hold a baby and three a teen, so about one child in seven is in
       no household in every city - at full employment, at the equilibrium
       pyramid. Jerus, shown it: "they're the orphans." They are counted
       here, by band, and handed to the balance as OrphanHousehold.
       ===================================================================== */

    /** Adults this month's families were NOT built from: the out of work and the students. */
    private double outsideAdults;

    /** Children no family holds, by band. Babies, children and teens; the adult slots stay zero. */
    private final double[] orphans = new double[AgeBand.values().length];

    /** The groups of one-adult households the matrix does not hold but the housing match does. */
    public enum Seeker {
        UNEMPLOYED("Out of work"), STUDENT("Students");
        private final String label;
        Seeker(String label) { this.label = label; }
        public String label() { return label; }
    }

    private static final int SEEKERS = Seeker.values().length;

    /** One-adult households of each group looking for a door this month. */
    private final double[] seekers = new double[SEEKERS];

    /** ...of whom this many live five to a home, with their own kind only. People, not homes. */
    private final double[] seekersSharing = new double[SEEKERS];

    /** ...and this many doubled up two to a door, with their own kind only. People. */
    private final double[] seekersDoubled = new double[SEEKERS];

    /** ...and this many with no door at all after both valves. People. */
    private final double[] seekersUnhoused = new double[SEEKERS];

    /** What the last match left unplaced, by group, before the valves. People. */
    private final double[] seekersUnplaced = new double[SEEKERS];

    /** ...the same, in the households the match counts - a flatshare is one. */
    private final double[] seekersUnplacedHomes = new double[SEEKERS];

    /** Households of each shape the final match and the doubling valve could not place. */
    private final double[] unhousedByShape = new double[FamilyStructure.values().length];

    /** Households of each shape the last match left unplaced. */
    private final double[] unplacedByShape = new double[FamilyStructure.values().length];

    /** Adults outside the families this month. */
    public double getOutsideAdults() { return outsideAdults; }

    /** Children of this band in no household. Zero for adults and seniors. */
    public double getOrphans(AgeBand band) { return orphans[band.ordinal()]; }

    public double getOrphansTotal() {
        double sum = 0;
        for (double v : orphans) sum += v;
        return sum;
    }

    /**
     * Tells the match who else wants a door this month, before house().
     *
     * @param unemployedHoused out-of-work adults who still have a home to keep
     *                         - the evicted are not looking, they cannot pay
     * @param students         full-time students
     */
    public void setSeekers(double unemployedHoused, double students) {
        // Of the housed out of work only those who live alone want a door of their own (HF1, outOfWorkAloneShare()).
        seekers[Seeker.UNEMPLOYED.ordinal()] = Math.max(0, unemployedHoused) * outOfWorkAloneShare();
        seekers[Seeker.STUDENT.ordinal()] = Math.max(0, students);
        java.util.Arrays.fill(seekersSharing, 0);
        java.util.Arrays.fill(seekersDoubled, 0);
        java.util.Arrays.fill(seekersUnhoused, 0);
        java.util.Arrays.fill(seekersUnplaced, 0);
    }

    public double getSeekers(Seeker g)         { return seekers[g.ordinal()]; }
    public double getSeekersSharing(Seeker g)  { return seekersSharing[g.ordinal()]; }
    public double getSeekersDoubled(Seeker g)  { return seekersDoubled[g.ordinal()]; }
    public double getSeekersUnhoused(Seeker g) { return seekersUnhoused[g.ordinal()]; }

    /** A group's households as doors see them: one each alone, a fifth each sharing. */
    private double seekerHouseholds(int g) {
        double sharing = Math.min(seekers[g], seekersSharing[g]);
        return (seekers[g] - sharing) + sharing / 5;
    }

    /**
     * What one household of the group pays of a door's rent: all of it alone,
     * a fifth sharing, half doubled up, none with no door. The rent the
     * landlords are paid does not move - this only says who pays it.
     */
    public double seekerDoorShare(Seeker g) {
        int i = g.ordinal();
        if (seekers[i] <= 0) return 1;
        // The doors the group is actually behind, over the group: a door each
        // alone (a host and the one doubled up with them split it), a fifth
        // sharing, none outside. The cell is an average, so is this.
        return seekerDoors(i) / seekers[i];
    }

    /** Doors a group is behind: alone, and a fifth of one for each sharer. */
    private double seekerDoors(int g) {
        double sharing = Math.min(seekers[g], seekersSharing[g]);
        double alone = Math.max(0, seekers[g] - sharing - seekersDoubled[g] - seekersUnhoused[g]);
        return alone + sharing / 5;
    }

    /** Every household that wants a door: the family matrix, and the seekers outside it. */
    public double householdsSeekingDoors() {
        double total = totalHouseholds();
        for (int g = 0; g < SEEKERS; g++) total += seekerHouseholds(g);
        return total;
    }

    /** The share of a group with no door. */
    public double seekerUnhousedShare(Seeker g) {
        int i = g.ordinal();
        return seekers[i] > 0 ? Math.min(1, seekersUnhoused[i] / seekers[i]) : 0;
    }

    /** Households of this shape with no door after both valves. */
    public double getUnhoused(FamilyStructure shape) { return unhousedByShape[shape.ordinal()]; }

    /** The share of a shape's households with no door; they pay no rent. */
    public double unhousedShareOf(FamilyStructure shape) {
        double n = totalOf(shape);
        return n > 0 ? Math.min(1, unhousedByShape[shape.ordinal()] / n) : 0;
    }

    /**
     * People with no door, by band: the families both valves failed, and the
     * seekers their own kind's valves failed. The evicted are not here - they
     * are not looking for a door; see Unemployment.
     */
    public double[] unhousedPeopleByBand() {
        double[] out = new double[AgeBand.values().length];
        for (FamilyStructure shape : FamilyStructure.values()) {
            double n = unhousedByShape[shape.ordinal()];
            if (n <= 0) continue;
            for (AgeBand b : AgeBand.values()) out[b.ordinal()] += n * shape.membersOf(b);
        }
        for (int g = 0; g < SEEKERS; g++) out[AgeBand.ADULT.ordinal()] += seekersUnhoused[g];
        return out;
    }

    /* ----------------------------- reading ----------------------------- */

    public double get(FamilyStructure shape, PayTier tier) {
        return households[shape.ordinal()][tier.ordinal()];
    }

    /** The households of one adult stage in a cell (HS2): the two add to get(shape, tier). The retired shapes are all established's, being nobody's. */
    public double get(FamilyStructure shape, PayTier tier, AdultStage stage) {
        double all = households[shape.ordinal()][tier.ordinal()];
        double y = Math.max(0, Math.min(all, young[shape.ordinal()][tier.ordinal()]));
        return stage == AdultStage.YOUNG ? y : all - y;
    }

    /** The census the households' books are struck by, a stage at a time (HS2): get(shape, tier, stage). */
    @Override public double households(FamilyStructure shape, PayTier tier, AdultStage stage) {
        return get(shape, tier, stage);
    }

    /** The working households of one adult stage, every shape and tier (HS2). */
    public double workingHouseholdsOf(AdultStage stage) {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (PayTier tier : PayTier.values()) sum += get(shape, tier, stage);
        }
        return sum;
    }

    public double totalOf(FamilyStructure shape) {
        double sum = 0;
        for (double v : households[shape.ordinal()]) sum += v;
        return sum;
    }

    public double totalOf(PayTier tier) {
        double sum = 0;
        for (double[] row : households) sum += row[tier.ordinal()];
        return sum;
    }

    /* =====================================================================
       READING THE TIER COLUMN HONESTLY

       totalOf(PayTier) sums a whole column, and the column includes the SENIOR
       rows - they carry no tier, so by convention their entire count sits under
       index 0. Harmless for a display that shows the matrix, and badly wrong for
       anything that treats a column as "the households that earn at this tier":
       every pensioner in the city would be counted as an unskilled earner with
       no wages, which would drag the unskilled cash-flow statement into a
       deficit that belongs to somebody else.

       So anything doing arithmetic on a tier uses these instead.
       ===================================================================== */

    /** Households with an earner at this tier. Excludes the retired rows. */
    public double workingHouseholdsIn(PayTier tier) {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            sum += households[shape.ordinal()][tier.ordinal()];
        }
        return sum;
    }

    /** Everybody living in those households - earners, partners and children. */
    public double peopleIn(PayTier tier) {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            sum += households[shape.ordinal()][tier.ordinal()] * shape.size();
        }
        return sum;
    }

    /** Households with nobody of working age in them. */
    public double retiredHouseholds() {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) sum += totalOf(shape);
        }
        return sum;
    }

    public double retiredPeople() {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) sum += totalOf(shape) * shape.size();
        }
        return sum;
    }

    public double totalHouseholds() {
        double sum = 0;
        for (double[] row : households) for (double v : row) sum += v;
        return sum;
    }

    public double getUnhousedAdults() {
        return unhoused;
    }

    /** People per household, the figure a housing model would eventually want. */
    public double averageHouseholdSize() {
        double people = 0;
        double count = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            double n = totalOf(shape);
            people += n * shape.size();
            count += n;
        }
        return count > 0 ? people / count : 0;
    }

    /* ----------------------------- building ----------------------------- */

    /**
     * Rebuilds every household from the current pyramid and job mix.
     *
     * @param cohorts   the age pyramid
     * @param jobsByTier how many filled jobs sit in each pay tier
     */
    public void rebuild(PopulationCohorts cohorts, double[] jobsByTier) {
        rebuild(cohorts, jobsByTier, 0);
    }

    /**
     * @param outsideAdults adults the families are NOT built from, ALL OF THEM
     *                      counted as away: nobody takes a child with them.
     *                      This is what the method did before 2026-09-15 and it
     *                      is kept for fixtures whose subject is something else.
     *                      Live play calls the four-argument form below.
     */
    public void rebuild(PopulationCohorts cohorts, double[] jobsByTier, double outsideAdults) {
        rebuild(cohorts, jobsByTier, outsideAdults, 0);
    }

    /* =======================================================================
       THE ADULTS WHO LEFT WORK ARE STILL AT THE KITCHEN TABLE (2026-09-15)

       Jerus, on the decade book of a city at a million people: universities
       went up around month 2,300, the students went 27,000 -> 96,000, and the
       orphans went 7,600 -> 35,000 with them. FIVE TO SEVEN THOUSAND CHILDREN
       A DECADE DIED AS ORPHANS - 83 to 91 per cent of every child death in the
       city since decade 22, against a quarter before the universities. A player
       caused it by doing the right thing.

       The mechanism is one subtraction. The families are built from the adults
       who WORK, so an adult who enrols is taken out of the pool, and the
       children who were in that household have nobody to be placed with. The
       same door is open three other ways: a layoff, EI running out, and prison.
       Measured on a probe city while the senior band was being split, a jobs
       event alone - no universities anywhere near it - took the orphan count
       from 12 to 2,094 in two years.

       SO THE QUESTION IS NOT WHERE THE ADULT WENT, IT IS WHETHER THEY WENT
       HOME. A student and a laid-off parent both sleep in the same bed as
       their children; a prisoner does not. That is the whole distinction, and
       it is why this takes two numbers where it took one.

       CHILDREN FOLLOW ADULTS AT THE CITY'S OWN RATE, which is the only honest
       rule available to a model that has no individual people in it: if a
       fifth of the adults are out of work or studying, a fifth of the children
       go with them. It is exactly right in aggregate and says nothing about any
       one household, which is what every other rate in this class already does.

       They are taken out BEFORE the builder runs, so they are neither offered
       to the families nor left over at the end. What remains in the orphan
       section afterwards is the throttle's own residue - about one child in
       seven, which the note at the top of this class has always described -
       plus the children of whoever is genuinely away.

       WHAT THE CHILDREN LIVE ON is the household they went to: a student's
       grant, loan and savings, or a claimant's EI. They eat and are billed
       through HouseholdBalance like anybody, because the outside cells carry
       them as mouths now (Household.headcount()). A student supporting two
       children borrows more, and a laid-off parent with two children goes
       broke faster and is evicted sooner. Both of those are the point.
       ======================================================================= */

    /** Children of the adults who left work but not the house, by band. */
    private final double[] outsideDependants = new double[AgeBand.values().length];

    /** Adults outside the families who still live with their dependants. */
    private double atHomeAdults;

    /** Children of this band living with an adult outside the families. */
    public double getOutsideDependants(AgeBand band) { return outsideDependants[band.ordinal()]; }

    public double getOutsideDependantsTotal() {
        double sum = 0;
        for (double v : outsideDependants) sum += v;
        return sum;
    }

    /** Adults outside the families who took their children with them. */
    public double getAtHomeAdults() { return atHomeAdults; }

    /** Adults of the owner families (BO1): outside the families, no dependants. NOT in the housing match yet: squeeze splits the unplaced between the matrix and the seekers, and a third bucket is not built. */
    private double ownerAdults;

    public double getOwnerAdults() { return ownerAdults; }

    /** The owner families this month: two adults each. */
    public double getOwnerFamilies() { return ownerAdults / 2; }

    /**
     * On a load: the owner adults the save's census counted (DataSave's, zero on
     * a save from before BO1). The families array does not carry them as a
     * number of their own, and the line at the save may have gained or lost a
     * family since the census, so they are saved apart and read back as they were.
     */
    public void restoreOwnerAdults(double adults) {
        ownerAdults = Math.max(0, adults);
    }

    /**
     * Dependants per outside household, for the cells that carry them.
     *
     * One adult is one household, so this is the whole of what went out over
     * the adults it went out with. Zero when nobody is outside, which is what
     * a city at full employment with no college looks like.
     */
    public double dependantsPerOutsideHousehold() {
        double households = atHomeAdults + aloneOutOfWork;
        return households > 0 ? getOutsideDependantsTotal() / households : 0;
    }

    /* =======================================================================
       THE OUT OF WORK STAY WHERE THEY LIVE (HF1, 2026-12-02)

       ASH4's finding 16 (docs/queue/ASH4-notes.md): the families were built
       from the adults who WORK (2026-09-11), so an adult who lost a job left
       the family in the month it went, took the city's share of the children
       with him (2026-09-15), and became a one-adult household looking for a
       door. On AshbourneCheck 4's town 16% of the jobs gone took the families
       -7.75% and the households looking for a door +4.3% in the one month;
       Ashbourne lost 176 households for 445 builders laid off.

       A LOST JOB DOES NOT DISSOLVE A HOUSEHOLD. Household formation falls with
       unemployment over years, mostly through the young forming fewer
       households of their own, while the households already there stay as
       they are (Cleveland Fed, Economic Commentary 2012-12; FRBSF Economic
       Letter 2016-05); a family whose earner is laid off keeps its home, its
       children and its other earners, and lives on what is left and the
       benefit.

       SO THE HOUSED OUT OF WORK ARE BUILT INTO THE FAMILIES with everybody
       else (rebuild()'s `housedOutOfWork`), at the families' own rate, the
       aggregate having no other: if a tenth of the families' adults are out
       of work, a tenth of every shape's adults are. Those of them who LIVE
       ALONE - a single adult, a single parent - are their own household
       either way, and it is that household which lives on EI, runs out of
       savings and is evicted (UnemployedHousehold, Unemployment.takeEvicted()):
       after the build, that share of the one-adult households is taken out,
       household by household, its children with it (takeOutAlone()). They
       keep the door they had. The rest are at their family's table: no
       household moves, nobody looks for a door, and the family's EI is on its
       own ledger (HouseholdAccounts.setOutsideMoney()).

       THE RECORD IS STRUCK BEFORE THE SPLIT (rebuild()'s end), so next month
       keeps the same households, the alone out of work's among them, and only
       a change in who is out of work moves anybody - a job found brings
       nobody "home" (OX1's bringHome() is the students' and the unhoused's).

       The unhoused out of work (evicted, stayed) and the students are outside
       before the builder, at the city's rate, as they were: they have no
       family door, or a course of their own (not this batch's).
       ======================================================================= */

    /** The out of work who live alone, taken out of the one-adult households this month: the out of work's own households. */
    private double aloneOutOfWork;

    /** ...the children of those households, by band (single parents'). */
    private final double[] aloneDependants = new double[AgeBand.values().length];

    /** The housed out of work this month's families were built with. */
    private double housedOutOfWorkIn;

    /** The out of work who live alone this month: their own households, outside the families. */
    public double getAloneOutOfWork() { return aloneOutOfWork; }

    /** The housed out of work the families were built with this month (HF1). */
    public double getHousedOutOfWork() { return housedOutOfWorkIn; }

    /** Children of this band in the alone out of work's households. */
    public double getAloneDependants(AgeBand band) { return aloneDependants[band.ordinal()]; }

    /**
     * Of the housed out of work, the share who live alone: their own households, the rest at their
     * family's table. One when the families were built without them (a caller that hands every out of
     * work in as `atHomeAdults`, the rule before HF1), so each is a household of their own as then.
     */
    public double outOfWorkAloneShare() {
        return housedOutOfWorkIn > 0 ? Math.min(1, aloneOutOfWork / housedOutOfWorkIn) : 1;
    }

    /** Dependants per alone out-of-work household (HF1): the single parents' children over those households. */
    public double dependantsPerAloneHousehold() {
        double sum = 0;
        for (double v : aloneDependants) sum += v;
        return aloneOutOfWork > 0 ? sum / aloneOutOfWork : 0;
    }

    /** Dependants per household of the adults at home outside the families (the students, the unhoused): the city's rate. */
    public double dependantsPerAtHomeHousehold() {
        double sum = 0;
        for (int b = 0; b < outsideDependants.length; b++) sum += Math.max(0, outsideDependants[b] - aloneDependants[b]);
        return atHomeAdults > 0 ? sum / atHomeAdults : 0;
    }

    /**
     * The children who go with this many alone out-of-work households, by band: their own, at the
     * households' rate (DRC1: the evicted who leave the city take them). Zero for a band they do not hold.
     */
    public double[] childrenOfAlone(double households) {
        double[] out = new double[AgeBand.values().length];
        if (!(households > 0) || aloneOutOfWork <= 0) return out;
        double f = Math.min(1, households / aloneOutOfWork);
        for (int b = 0; b < out.length; b++) out[b] = aloneDependants[b] * f;
        return out;
    }

    /** Every household the city counts (HF1): the families' and the alone out of work's, who keep the door they had. */
    public double countedHouseholds() {
        return totalHouseholds() + aloneOutOfWork;
    }

    /** The adults of the households with more than one (HF1): where the out of work at a family's table live. */
    private double sharedTableAdults(PayTier only) {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            int a = shape.membersOf(AgeBand.ADULT);
            if (shape.isRetired() || a < 2 || shape == FamilyStructure.SHARED_ADULTS) continue;   // a flatshare is single adults at work (squeeze())
            int s = shape.ordinal();
            for (PayTier tier : PayTier.values()) {
                if (only == null || only == tier) sum += households[s][tier.ordinal()] * a;
            }
        }
        return sum;
    }

    /** The housed out of work at a family's table this month (HF1): the housed less those alone. */
    public double getOutOfWorkAtTable() {
        return Math.max(0, housedOutOfWorkIn - aloneOutOfWork);
    }

    /**
     * The share of the adults of a household with more than one who are out of work at its table (HF1):
     * the housed out of work's share of the families' adults, the same in every such shape and tier, and
     * none in a single adult's or single parent's, whose out of work are their own households.
     */
    public double outOfWorkAtTableShare() {
        double adults = sharedTableAdults(null);
        return adults > 0 ? Math.min(1, getOutOfWorkAtTable() / adults) : 0;
    }

    /** ...of one cell's grown-ups: the share above in a shape of two adults or more, none otherwise. */
    public double outOfWorkAtTable(FamilyStructure shape) {
        return !shape.isRetired() && shape.membersOf(AgeBand.ADULT) > 1 && shape != FamilyStructure.SHARED_ADULTS
                ? outOfWorkAtTableShare() : 0;
    }

    /** The out of work at the tables of one tier's households (HF1): what that tier's row is paid their EI by. */
    public double outOfWorkAtTableIn(PayTier tier) {
        return sharedTableAdults(tier) * outOfWorkAtTableShare();
    }

    /**
     * Takes the alone out of work's households out of the one-adult cells (HF1, the banner above):
     * the housed out of work's share of the families' adults, of every single adult's and single
     * parent's household, tier by tier and stage by stage alike, with their children.
     */
    private void takeOutAlone() {
        if (housedOutOfWorkIn <= 0) return;
        double familyAdults = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            int a = shape.membersOf(AgeBand.ADULT);
            for (double v : households[shape.ordinal()]) familyAdults += v * a;
        }
        if (familyAdults <= 0) return;
        double share = Math.min(1, housedOutOfWorkIn / familyAdults);
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired() || shape.membersOf(AgeBand.ADULT) != 1) continue;
            int s = shape.ordinal();
            for (int t = 0; t < PayTier.values().length; t++) {
                double take = households[s][t] * share;
                if (take <= 0) continue;
                households[s][t] -= take;
                young[s][t] -= young[s][t] * share;
                aloneOutOfWork += take;
                for (AgeBand band : AgeBand.values()) {
                    if (band == AgeBand.ADULT) continue;
                    aloneDependants[band.ordinal()] += take * shape.membersOf(band);
                }
            }
        }
        for (int b = 0; b < aloneDependants.length; b++) outsideDependants[b] += aloneDependants[b];
        outsideAdults += aloneOutOfWork;
    }

    /* =======================================================================
       THE POOL'S CHILDREN ARE PLACED WHILE ITS ADULTS LAST (ORB1, 2026-12-02)

       The builder's one pass - every shape half of what it can take, the
       singles last - leaves part of the pool's children over, and they stood
       in the orphan section: about one child in seven at the bare model's
       equilibrium (the class's note), and in a played city 2.5-3% of all its
       people at every size (OX2's notes), the children of the month's
       newcomers among them. DeathRecordCheck's town that hired carried up to
       1.5 more of them than its twin for the months it did.

       A REAL CITY HAS NEXT TO NONE. Children in Canada live with a parent or
       another relative but for the few in care (the notes give the census's
       figures); a child of a household that formed this month is in it.

       SO THE POOL IS PLACED AS THE ARRIVALS AND THOSE BACK ARE (OX1, OX2):
       placeTogether(), the builder's own order and its half a shape, pass
       after pass, into the shapes that hold a child, until every child is in
       a household or no shape can be formed of the adults left; the builder
       then forms the couples and single adults of the rest. What is still
       over is a child with no adult in its stage to take it: the orphan
       section, as Jerus named it, at the size the city's own adults leave.

       WITH THE MEMORY ON ONLY, as OX1's and OX2's: a bare model rebuilds
       everybody from nothing, and its residue is the section the population
       and housing fixtures were written against (OutsideCheck: "they're the
       orphans").
       ======================================================================= */

    private double lastPoolChildren, lastPoolChildrenHome;

    /** A bare build that places the pool's children first, as the memory's builder does (ORB1); package-private, and Game never sets it. */
    private boolean poolFirst;

    /**
     * Builds the people as the memory's builder builds the people left over, the pool's children first (ORB1): HouseholdMemoryCheck's
     * replica of the builder's answer, which a bare build gave until ORB1.
     */
    void placePoolFirst(boolean on) { poolFirst = on; }

    /** The children in the builder's pool this month, both stages (after the arrivals, those back and the kept households). */
    public double getLastPoolChildren() { return lastPoolChildren; }
    /** ...of whom this many the builder placed in a household. */
    public double getLastPoolChildrenHome() { return lastPoolChildrenHome; }

    /** One stage's pool, its children first (ORB1, the banner above). */
    private static void placePool(FamilyStructure[] order, double[] tierShare, double[] rem, double[][] m) {
        if (childrenIn(rem) <= 0) return;
        placeTogether(rem.clone(), order, tierShare, rem, m);
    }

    /*
     * ---- ORB1: A CHILD LEFT OVER TAKES AN ADULT FROM A HOUSEHOLD OF ADULTS ALONE ----
     *
     * In a month short of adults (a layoff, the leavers) the kept households with children shrink by their bands'
     * shortfall and free children, and the households of adults alone, kept from what the families leave (OX2,
     * keepFormed()), took every adult there was: the pool's children had no adult to go to and stood in the orphan
     * section. DeathRecordCheck pinned it as unexplained (section 5, +1.14 orphans in a layoff month with arrivals),
     * and section 6's owner-family layoff left 4.09 against a twin with none once ORB1 placed the pool. A child is
     * not left alone while an adult keeps a household alone: the established's kept households of adults alone are
     * let go, single adults first and then couples, as far as the children waiting need their adults (placeTogether()
     * with adults to spare says how many), and the children are placed with them while they last. The children the
     * month leaves waiting only: last month's orphans (a bare fresh build's, ORB1's call) wait for the builder's
     * spare adults as before, so a month that changes nobody lets nobody go (HouseholdMemoryCheck's second month).
     * Returns the households let go.
     */
    private double takeInLeftOver(FamilyStructure[] order, double[] tierShare, double[] rem, double[][] m,
                                  PopulationCohorts cohorts, double hadOrphans) {
        int adult = AgeBand.ADULT.ordinal();
        FamilyStructure[] alone = java.util.Arrays.stream(order)
                .filter(s -> s.dependants() <= 0 && !s.isRetired() && s.membersOf(AgeBand.ADULT) > 0)
                .sorted(java.util.Comparator.comparingInt(s -> s.membersOf(AgeBand.ADULT)))
                .toArray(FamilyStructure[]::new);
        double letGo = 0;
        double rounding = packingRounding(cohorts.get(AgeBand.BABY) + cohorts.get(AgeBand.CHILD) + cohorts.get(AgeBand.TEEN));
        for (int round = 0; round < TAKE_IN_ROUNDS; round++) {
            double waiting = childrenIn(rem), fresh = waiting - hadOrphans;
            if (fresh <= rounding) break;
            double[] trial = rem.clone();
            for (int b = 0; b < adult; b++) trial[b] = Math.max(0, trial[b]) * fresh / waiting;   // the month's own, band by band alike
            double plenty = 4 * fresh + 1;   // no shape holds a child with more than two adults
            trial[adult] = plenty;
            placeTogether(trial.clone(), order, tierShare, trial, new double[FamilyStructure.values().length][PayTier.values().length]);
            double wanted = plenty - trial[adult] - Math.max(0, rem[adult]), freed = 0;
            double[][] taken = new double[FamilyStructure.values().length][];
            for (FamilyStructure shape : alone) {
                if (wanted - freed <= 0) break;
                int a = shape.membersOf(AgeBand.ADULT);
                double h = 0;
                for (double v : m[shape.ordinal()]) h += v;
                if (h <= 0) continue;
                double take = Math.min(h, (wanted - freed) / a);
                taken[shape.ordinal()] = new double[PayTier.values().length];
                for (int t = 0; t < PayTier.values().length; t++) {
                    taken[shape.ordinal()][t] = m[shape.ordinal()][t] * take / h;
                    m[shape.ordinal()][t] -= taken[shape.ordinal()][t];
                }
                freed += take * a;
                letGo += take;
            }
            if (freed <= 0) break;
            rem[adult] += freed;
            double[] theirs = rem.clone();   // ...and the month's own children placed with them, last month's orphans left as they were
            for (int b = 0; b < adult; b++) theirs[b] = Math.max(0, theirs[b]) * fresh / waiting;
            placeTogether(theirs, order, tierShare, rem, m);
            /*
             * ...and the adults freed that the children did not take go back to the households they were (REV-HF1 P2, 2026-12-03): the
             * trial placed the children with adults to spare, and each shape takes half of what it can (SHAPE_TAKE), so with the adults
             * counted out the placing can use fewer than the trial said, and the rest went to build() (up to .0054 of an adult in a
             * month of the later starts on the old housing bid). A household of adults alone is let go only as far as the children
             * take its adults: the last let go come back first.
             */
            double back = Math.min(freed, Math.max(0, rem[adult]));
            for (int i = alone.length - 1; i >= 0 && back > 0; i--) {
                double[] byTier = taken[alone[i].ordinal()];
                if (byTier == null) continue;
                int a = alone[i].membersOf(AgeBand.ADULT);
                double was = 0;
                for (double v : byTier) was += v;
                double home = Math.min(was, back / a);
                if (!(home > 0)) continue;
                for (int t = 0; t < PayTier.values().length; t++) m[alone[i].ordinal()][t] += byTier[t] * home / was;
                back -= home * a;
                rem[adult] -= home * a;
                freed -= home * a;
                letGo -= home;
            }
            lastAloneAdultsTakingIn += freed;
            if (freed <= 0) break;   // the children took none of them: another round would free the same again
        }
        lastKept -= letGo;
        lastNoLongerFit += letGo;
        lastAloneLetGo += letGo;
        lastAloneAdultsKept -= lastAloneAdultsTakingIn;
        return letGo;
    }

    /** The rounds takeInLeftOver() lets households of adults alone go in: each places what the adults freed can hold, the last the dust. */
    static final int TAKE_IN_ROUNDS = 8;

    /** The households of adults alone in a stage's matrix: the shapes takeInLeftOver() lets go. */
    private static double aloneHouseholdsIn(double[][] m) {
        double sum = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (s.dependants() > 0 || s.isRetired() || s.membersOf(AgeBand.ADULT) <= 0) continue;
            for (double v : m[s.ordinal()]) sum += v;
        }
        return sum;
    }

    /** The adults of a stage's matrix in households with children. */
    private static double adultsWithChildrenIn(double[][] m) {
        double sum = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (s.dependants() <= 0) continue;
            for (double v : m[s.ordinal()]) sum += v * s.membersOf(AgeBand.ADULT);
        }
        return sum;
    }

    /*
     * ...AND WHAT IT DID, READ OFF THE HOUSEHOLDS (REV-HF1 P2): around each take-in that freed anyone, the households of adults
     * alone the matrix lost, the adults its households with children gained, the pool's own adults it used, and the adults
     * left in the pool for build(). The law (DeathRecordCheck): the first is getLastAloneLetGo(), the second the adults let go
     * and the pool's used, and the last none, so every adult let go is placed with a child the month it is let go.
     */
    private double lastTakeInAloneFell, lastTakeInWithChildrenRose, lastTakeInPoolUsed, lastTakeInLeftToBuild;
    double getLastTakeInAloneFell() { return lastTakeInAloneFell; }
    double getLastTakeInWithChildrenRose() { return lastTakeInWithChildrenRose; }
    double getLastTakeInPoolUsed() { return lastTakeInPoolUsed; }
    double getLastTakeInLeftToBuild() { return lastTakeInLeftToBuild; }

    /**
     * @param awayAdults   adults the families are not built from AND who are
     *                     not at home either - the prisoners. Their children
     *                     are orphaned, which is the honest answer for them.
     * @param atHomeAdults adults the families are not built from but who still
     *                     live with their dependants - the out of work and the
     *                     full-time students. See the note above.
     */
    public void rebuild(PopulationCohorts cohorts, double[] jobsByTier,
                        double awayAdults, double atHomeAdults) {
        rebuild(cohorts, jobsByTier, awayAdults, atHomeAdults, 0);
    }

    /**
     * @param ownerAdults adults the families are not built from because they
     *                    are the owner families' (two a company; BO1): no job
     *                    and no dependants, so they take none with them. Taken
     *                    after the two above, from what is left of the adults.
     */
    public void rebuild(PopulationCohorts cohorts, double[] jobsByTier,
                        double awayAdults, double atHomeAdults, double ownerAdults) {
        rebuild(cohorts, jobsByTier, awayAdults, atHomeAdults, ownerAdults, 0);
    }

    /**
     * @param housedOutOfWork the out of work who still have their home (HF1): built into the families with
     *                        everybody else, and those of them who live alone then taken out of the one-adult
     *                        households, household by household (the banner on the out of work, below). Not in
     *                        `atHomeAdults`. Taken after the owners, from what is left of the adults.
     */
    public void rebuild(PopulationCohorts cohorts, double[] jobsByTier,
                        double awayAdults, double atHomeAdults, double ownerAdults, double housedOutOfWork) {

        // Last month's adults at home and the children with them, before they are rebuilt: who comes back this month (OX1).
        // The alone out of work's children are not among them (HF1): their households are kept, not brought home.
        double hadAtHome = this.atHomeAdults;
        double[] hadWithThem = outsideDependants.clone();
        for (int b = 0; b < hadWithThem.length; b++) hadWithThem[b] = Math.max(0, hadWithThem[b] - aloneDependants[b]);
        double hadInFamilies = adultsFormed();

        for (double[] row : households) java.util.Arrays.fill(row, 0);
        for (double[] row : young) java.util.Arrays.fill(row, 0);
        unhoused = 0;
        doubledUp = 0;
        pricedOutShares = 0;
        stillUnplaced = 0;
        double hadOrphans = 0;   // last month's orphans: the children this month did not leave waiting (takeInLeftOver())
        for (double v : orphans) hadOrphans += v;
        java.util.Arrays.fill(orphans, 0);
        java.util.Arrays.fill(outsideDependants, 0);
        java.util.Arrays.fill(aloneDependants, 0);
        aloneOutOfWork = 0;
        housedOutOfWorkIn = 0;
        lastPoolChildren = 0;
        lastPoolChildrenHome = 0;
        java.util.Arrays.fill(unhousedByShape, 0);
        java.util.Arrays.fill(unplacedByShape, 0);

        double babies   = cohorts.get(AgeBand.BABY);
        double children = cohorts.get(AgeBand.CHILD);
        double teens    = cohorts.get(AgeBand.TEEN);
        double allAdults = cohorts.get(AgeBand.ADULT);

        /*
         * BOTH KINDS ARE OUTSIDE THE FAMILIES; only one kind is out of the
         * house. Clamped together and in that order, so a caller who hands in
         * more than the pyramid holds loses the at-home share first rather than
         * ending up with prisoners the city does not have.
         */
        double away = Math.max(0, Math.min(allAdults, awayAdults));
        this.atHomeAdults = Math.max(0, Math.min(allAdults - away, atHomeAdults));
        // ...and the owner families' adults last (BO1): outside the families, with the outside adults.
        this.ownerAdults = Math.max(0, Math.min(allAdults - away - this.atHomeAdults, ownerAdults));
        this.outsideAdults = away + this.atHomeAdults + this.ownerAdults;

        /*
         * The children who went with them, at the city's own rate. Taken out
         * here, before the builder, so they are not offered to the families and
         * not left in the orphan section at the end. See the note above.
         */
        double followed = allAdults > 0 ? this.atHomeAdults / allAdults : 0;
        outsideDependants[AgeBand.BABY.ordinal()]  = Math.max(0, babies)   * followed;
        outsideDependants[AgeBand.CHILD.ordinal()] = Math.max(0, children) * followed;
        outsideDependants[AgeBand.TEEN.ordinal()]  = Math.max(0, teens)    * followed;
        babies   -= outsideDependants[AgeBand.BABY.ordinal()];
        children -= outsideDependants[AgeBand.CHILD.ordinal()];
        teens    -= outsideDependants[AgeBand.TEEN.ordinal()];

        // THE FAMILIES ARE THE PEOPLE WHO WORK, and their dependants. See the
        // note on the people outside the families, above.
        double adults   = allAdults - this.outsideAdults;
        // ...and the housed out of work among them (HF1): at the table, split out below only where they live alone.
        housedOutOfWorkIn = Math.max(0, Math.min(Math.max(0, adults), housedOutOfWork));
        double seniors  = cohorts.get(AgeBand.SENIOR);
        double elders   = cohorts.get(AgeBand.ELDER);

        boolean keep = remembers && haveFormed;
        lastKept = 0; lastReformed = 0; lastNoLongerFit = 0; lastNew = 0;
        lastBackAdults = 0; lastBackChildren = 0; lastBackChildrenHome = 0;
        lastArrivedAdults = 0; lastArrivedChildren = 0; lastArrivedChildrenHome = 0;
        lastAloneAdultsNeeded = 0; lastAloneAdultsLeft = 0; lastAloneAdultsKept = 0; lastAloneAdultsTakingIn = 0; lastAloneLetGo = 0;
        lastTakeInAloneFell = 0; lastTakeInWithChildrenRose = 0; lastTakeInPoolUsed = 0; lastTakeInLeftToBuild = 0;

        if (adults <= 0 && seniors <= 0 && elders <= 0) {
            orphans[AgeBand.BABY.ordinal()]  = Math.max(0, babies);
            orphans[AgeBand.CHILD.ordinal()] = Math.max(0, children);
            orphans[AgeBand.TEEN.ordinal()]  = Math.max(0, teens);
            if (keep) {
                double had = 0;
                for (double[] row : formed) for (double v : row) had += v;
                lastReformed = had * REFORMING_EACH_MONTH;
                lastNoLongerFit = had - lastReformed;
            }
            recordFormed();
            return;
        }

        /* ---- 1. the retired, who compete for nothing ---- *
         *
         * Once per retired band since 2026-09-15, into that band's own pair of
         * shapes. It was one block for seniors; the elders need exactly the same
         * treatment out of a different bucket, and writing it twice is how the
         * two quietly drift apart.
         */
        placeRetired(AgeBand.SENIOR, FamilyStructure.SENIOR_COUPLE,
                FamilyStructure.SENIOR_ALONE, seniors, keep, COUPLED_SENIORS);
        placeRetired(AgeBand.ELDER, FamilyStructure.ELDER_COUPLE,
                FamilyStructure.ELDER_ALONE, elders, keep, COUPLED_ELDERS);

        /*
         * ---- 2. what share of adults sits in each tier ----
         *
         * Adults outnumber filled jobs - some are not working, and one household
         * in two has only one earner even when it has two adults. Rather than
         * inventing an employment model here, the TIER MIX is taken from the
         * jobs and applied to all adults: if 70% of filled jobs are unskilled,
         * 70% of households are unskilled households. Crude, and honest about
         * being crude; it is a placeholder for something that will eventually
         * know who actually works.
         */
        double[] tierShare = new double[PayTier.values().length];
        double totalJobs = 0;
        for (double j : jobsByTier) totalJobs += j;

        if (totalJobs > 0) {
            for (int i = 0; i < tierShare.length; i++) {
                tierShare[i] = jobsByTier[i] / totalJobs;
            }
        } else {
            tierShare[PayTier.UNSKILLED.ordinal()] = 1;   // a city with no jobs yet
        }

        /*
         * ---- 3. households with dependants, largest first, stage by stage ----
         *
         * Each adult stage out of its own people (HS2; the banner on the
         * stages, above): the families' adults at the pyramid's own split,
         * their children by youngShareOf. The stages share nothing but the
         * jobs' tier mix, so each is the whole builder run on its own pool.
         */
        AdultStage[] stages = AdultStage.values();
        double youngShare = allAdults > 0
                ? Math.max(0, Math.min(1, cohorts.get(AdultStage.YOUNG) / allAdults)) : 0;
        double[][] rem = new double[stages.length][];
        double[][][] built = new double[stages.length][][];
        FamilyStructure[][] orders = new FamilyStructure[stages.length][];
        double[] keptBefore = new double[stages.length];
        for (AdultStage g : stages) {
            int k = g.ordinal();
            rem[k] = new double[] {
                    babies   * shareOfStage(AgeBand.BABY, g),
                    children * shareOfStage(AgeBand.CHILD, g),
                    teens    * shareOfStage(AgeBand.TEEN, g),
                    adults   * (g == AdultStage.YOUNG ? youngShare : 1 - youngShare) };
            built[k] = new double[FamilyStructure.values().length][PayTier.values().length];
            orders[k] = formableShapes(g);
        }

        /*
         * ---- 2a. the newcomers first, each with their children (OX2; OX1) ----
         *
         * The month's arrivals, then the adults back in the families from the
         * kitchen table, each placed with their own children before last
         * month's households are kept, so a kept household never takes the
         * adult a newcomer's child came with. See the banners below.
         */
        if (keep) {
            double arrived = arrive(cohorts, orders, tierShare, rem, built);
            bringHome(hadAtHome, hadWithThem, adults - hadInFamilies - arrived, youngShare,
                    orders, tierShare, rem, built);
        }

        for (AdultStage g : stages) {
            int k = g.ordinal();
            /*
             * ---- 2b. last month's working households, kept ----
             *
             * Every cell less the share that re-forms. Then the people check: a
             * band the kept households need more of than the pyramid has - the
             * babies who turned six, the adults who lost their jobs and left the
             * families - shrinks every shape that needs it by the shortfall, and a
             * shape short of two bands shrinks by the worse; the established's households with
             * children are kept first, from the people the newcomers left, and the
             * households of adults alone from what those leave (OX2, keepFormed()).
             * That is always enough: each band's need falls to at most what exists.
             * What it frees goes back to the pool below. Stage by stage since HS2: the
             * young who turned 35 left the young's people, and the established's
             * kept households have them back only as the pool's.
             */
            if (keep) {
                keptBefore[k] = g == AdultStage.YOUNG
                        ? keepFormed(formedOf(g), orders[k], built[k], rem[k], false)
                        : keepDrawing(formedOf(g), orders[k], built[k], rem[k], rem[AdultStage.YOUNG.ordinal()]);
            }
        }

        double poolChildren = 0;
        for (double[] r : rem) poolChildren += childrenIn(r);
        for (AdultStage g : stages) {
            int k = g.ordinal();
            // The pool's children first, pass after pass, while its adults last (ORB1; the banner on the pool, below).
            if (keep || poolFirst) placePool(orders[k], tierShare, rem[k], built[k]);
            // ...and the established's children still waiting take an adult from a household of adults alone (ORB1, takeInLeftOver()).
            if (keep && g.next() == null) {
                // ...read off the households built, not the take-in's own sums (REV-HF1 P2): what it let go, and where their adults went.
                int adult = AgeBand.ADULT.ordinal();
                double aloneBefore = aloneHouseholdsIn(built[k]), withChildrenBefore = adultsWithChildrenIn(built[k]);
                double poolBefore = Math.max(0, rem[k][adult]), freedBefore = lastAloneAdultsTakingIn;
                keptBefore[k] -= takeInLeftOver(orders[k], tierShare, rem[k], built[k], cohorts, hadOrphans);
                if (lastAloneAdultsTakingIn > freedBefore) {
                    lastTakeInAloneFell += aloneBefore - aloneHouseholdsIn(built[k]);
                    lastTakeInWithChildrenRose += adultsWithChildrenIn(built[k]) - withChildrenBefore;
                    lastTakeInPoolUsed += poolBefore - Math.max(0, rem[k][adult]);
                    lastTakeInLeftToBuild += Math.max(0, rem[k][adult]);
                }
            }
            build(orders[k], tierShare, rem[k], built[k]);
            // ...and what the young's builder leaves of the children is the established's before the orphan section's (below).
            if (g.next() != null) offerChildren(rem[k], rem[g.next().ordinal()]);
            if (keep) {
                double working = 0;
                for (FamilyStructure shape : orders[k]) for (double v : built[k][shape.ordinal()]) working += v;
                lastNew += Math.max(0, working - keptBefore[k]);
                fitTiers(orders[k], tierShare, built[k]);
            } else {
                // The seniors were counted where they were formed.
                for (FamilyStructure shape : orders[k]) for (double v : built[k][shape.ordinal()]) lastNew += v;
            }
        }

        // The two stages together are the families' matrix, and the young part is kept beside it.
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            int s = shape.ordinal();
            for (int t = 0; t < PayTier.values().length; t++) {
                double y = built[AdultStage.YOUNG.ordinal()][s][t];
                households[s][t] = y + built[AdultStage.ESTABLISHED.ordinal()][s][t];
                young[s][t] = y;
            }
        }

        double poolLeft = 0;
        for (double[] r : rem) poolLeft += childrenIn(r);
        lastPoolChildren = poolChildren;
        lastPoolChildrenHome = Math.max(0, poolChildren - poolLeft);

        /* ---- 4. whoever is left over ---- */
        unhoused = 0;
        for (double[] r : rem) unhoused += Math.max(0, r[AgeBand.ADULT.ordinal()]);

        /*
         * ---- 5. and the children nobody took: the orphan section ----
         *
         * Jerus: "they dont even get ei, and its named the orphan section,
         * yes they get sick and die for now." The builder is left as it is;
         * what it leaves is who they are - the established's builder's, the
         * young's leftovers offered to it first, and nothing the young's left
         * (offerChildren()), with the unplaced of a stage with no adults.
         */
        for (double[] r : rem) {
            for (AgeBand band : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN }) {
                // What the subtractions leave of a band placed whole is no child (PH1; packingRounding()): it was a cell
                // of 2^-47 households, which a month's dividends paid made one of 1e10 a household (docs/queue/MKR2-notes.md E).
                double left = r[band.ordinal()];
                if (left > packingRounding(cohorts.get(band))) orphans[band.ordinal()] += left;
            }
        }

        // The record is the households as formed, the alone out of work's among them (HF1): next month keeps them.
        recordFormed();
        takeOutAlone();
    }

    /* ----- the children one stage cannot place (HS2, 2026-11-19) -----

       WHY. Each stage's builder is the one builder's greedy pass - every
       shape half of what it can take, the singles last - and a pass leaves
       some children over, which are the orphan section. Two passes left two
       remainders, and the young's, seven shapes with fewer to take a baby,
       the larger: DeathRecordCheck's mill town had 7.79 orphans before its
       closing against main's 2.61, children with adults in the city to take
       them. So the young build first and the children their builder leaves
       are offered to the established's, which forms every shape, before any
       is an orphan; and next month the established keep the households they
       formed with them out of what the young's kept households leave,
       rather than dissolving them for the share the dial gives the
       established. The dial's shares are where a child is placed first. */

    /** The bands of the children in a stage's pool, in its order (babies, children, teens). */
    private static final int CHILD_BANDS = 3;

    /** Moves the children a stage's builder left (`from`) into the next stage's pool (`to`), before the orphan section. */
    private static void offerChildren(double[] from, double[] to) {
        for (int b = 0; b < CHILD_BANDS; b++) {
            double left = Math.max(0, from[b]);
            to[b] += left;
            from[b] -= left;
        }
    }

    /**
     * The established's kept households (2b), out of their own people and, for
     * the children, what the young's kept households left of theirs (`young`).
     * Their own first, then the young's, so they find room as before HS2's
     * offer. The newcomers' children are placed before either (2a, OX2), so
     * none is left in a pool to be reserved for them.
     */
    private double keepDrawing(double[][] had, FamilyStructure[] order, double[][] m, double[] own, double[] young) {
        double[] spare = new double[CHILD_BANDS], pool = own.clone();
        for (int b = 0; b < CHILD_BANDS; b++) {
            spare[b] = Math.max(0, young[b]);
            pool[b] = Math.max(0, own[b]) + spare[b];
        }
        double kept = keepFormed(had, order, m, pool, true);
        for (int b = 0; b < own.length; b++) {
            if (b >= CHILD_BANDS) { own[b] = pool[b]; continue; }
            double o = Math.max(0, own[b]), used = Math.max(0, o + spare[b] - pool[b]);
            double fromOwn = Math.min(used, o);
            double fromSpare = Math.min(spare[b], used - fromOwn);
            young[b] -= fromSpare;
            own[b] = Math.max(0, o - (used - fromSpare));
        }
        return kept;
    }

    /** One stage's kept households (2b): last month's record of the stage less the share that re-forms, shrunk to the people the stage has, the households with children first when `childrenFirst` (the established's, OX2); returns the households kept, and takes their people out of the stage's pool. */
    private double keepFormed(double[][] had, FamilyStructure[] order, double[][] m, double[] remaining,
                              boolean childrenFirst) {
        double keptBefore = 0;
        double[][] kept = new double[FamilyStructure.values().length][PayTier.values().length];
        for (FamilyStructure shape : order) {
            for (PayTier tier : PayTier.values()) {
                double h = had[shape.ordinal()][tier.ordinal()];
                lastReformed += h * REFORMING_EACH_MONTH;
                kept[shape.ordinal()][tier.ordinal()] = h * (1 - REFORMING_EACH_MONTH);
                keptBefore += kept[shape.ordinal()][tier.ordinal()];
            }
        }
        /*
         * THE ESTABLISHED'S HOUSEHOLDS WITH CHILDREN ARE KEPT FIRST, then
         * their households without (OX2), the builder's own order (the class's
         * note: the shapes with dependants first, "so children actually end up
         * in families rather than being left over after every adult has been
         * packed into a childless couple"). Each group shrinks by its own
         * bands' shortfall, the worse of two for a shape short of both. Every
         * shape alike, as it was, a month short of adults (a layoff, the
         * leavers) shrank the families with children as far as the couples,
         * though their children were more than the adults gone took with them,
         * and every adult had gone to a kept household, so the rest waited in
         * the orphan section (DeathRecordCheck's closed town, OX2's notes).
         *
         * THE YOUNG'S STILL SHRINK ALIKE: the stage the children end in is the
         * established's (HS2: what the young's households do not hold, theirs
         * do), and the young's pool holds babies the established's families
         * held last month. Kept first, the young's families took them back and
         * the established's large families, short of their baby, left their
         * other children over (OX2's notes: 32 of section 4's 6-12s in one
         * month). A month short of nobody keeps every shape whole either way.
         *
         * ...AND THE HOUSEHOLDS OF ADULTS ALONE ARE KEPT WHILE THEY STILL FIT:
         * from what the families leave, each shrunk only by its own bands'
         * shortfall. A household that still has its people is not let go so
         * that another can form. That is this model's inference: the out of
         * work move in with others (SIPP) and movers join households already
         * there (the Census), which is co-residence, not a household kept or
         * let go (OX2's notes, "Reality"). DeathRecordCheck's section 5 pins
         * one month's unexplained residual of it (+1.14 orphans). OX2 shipped no
         * share-alike cap on the couples: it held that section to 0.67 but
         * parted the later starts from their twins, section 7 (OX2's notes,
         * REV-OX2).
         */
        int adult = AgeBand.ADULT.ordinal();
        double keptAfter = 0;
        for (boolean withChildren : childrenFirst ? new boolean[] { true, false } : new boolean[] { true }) {
            double[] need = new double[remaining.length];
            for (FamilyStructure shape : order) {
                if (childrenFirst && (shape.dependants() > 0) != withChildren) continue;
                double count = 0;
                for (double v : kept[shape.ordinal()]) count += v;
                for (int b = 0; b < remaining.length; b++) need[b] += count * shape.membersOf(AgeBand.values()[b]);
            }
            double[] fits = new double[remaining.length];
            for (int b = 0; b < remaining.length; b++) {
                fits[b] = need[b] > remaining[b] && need[b] > 0 ? Math.max(0, remaining[b]) / need[b] : 1;
            }
            if (childrenFirst && !withChildren) {
                lastAloneAdultsNeeded += need[adult];
                lastAloneAdultsLeft += Math.max(0, remaining[adult]);
            }
            for (FamilyStructure shape : order) {
                if (childrenFirst && (shape.dependants() > 0) != withChildren) continue;
                double f = 1;
                for (int b = 0; b < remaining.length; b++) {
                    if (shape.membersOf(AgeBand.values()[b]) > 0) f = Math.min(f, fits[b]);
                }
                double count = 0;
                for (PayTier tier : PayTier.values()) {
                    double v = kept[shape.ordinal()][tier.ordinal()] * f;
                    m[shape.ordinal()][tier.ordinal()] += v;
                    count += v;
                }
                keptAfter += count;
                if (childrenFirst && !withChildren) {
                    lastAloneAdultsKept += count * shape.membersOf(AgeBand.ADULT);
                }
                for (int b = 0; b < remaining.length; b++) {
                    remaining[b] -= count * shape.membersOf(AgeBand.values()[b]);
                }
            }
        }
        for (int b = 0; b < remaining.length; b++) remaining[b] = Math.max(0, remaining[b]);
        lastNoLongerFit += keptBefore - keptAfter;
        lastKept += keptAfter;
        return keptAfter;
    }

    /** The builder proper (3): every shape in the order takes half of what is still possible, and the last takes the rest. */
    private static void build(FamilyStructure[] order, double[] tierShare, double[] remaining, double[][] m) {
        for (int i = 0; i < order.length; i++) {
            FamilyStructure shape = order[i];

            double possible = capacityFor(shape, remaining);
            if (possible <= 0) continue;

            /*
             * HALF OF WHAT IS POSSIBLE, for every shape but the last.
             *
             * The throttle used to apply only to shapes with dependants, on the
             * reasoning that the danger was a large family eating every child.
             * That was half the danger. COUPLE has no dependants and two earners,
             * so it sorted ahead of SINGLE_ADULT and took every remaining adult -
             * leaving a city with essentially no single adults at all, which is
             * both wrong on its face and quietly disabled the flatshare valve in
             * squeeze(), since it has nothing to convert.
             *
             * So: every shape takes half, and the LAST one in the order mops up
             * whatever is left. That is what the order was always meant to mean.
             * Single adults sort last - fewest dependants, fewest earners - which
             * is the right place for the mop-up shape, because one adult is the
             * only household that can absorb an odd number of people.
             */
            boolean last = (i == order.length - 1);
            double take = last ? possible : possible * SHAPE_TAKE;

            place(shape, take, tierShare, remaining, m);
        }
    }

    /** What this month's builder formed, before the valves: next month's reference. */
    private void recordFormed() {
        for (int s = 0; s < households.length; s++) {
            System.arraycopy(households[s], 0, formed[s], 0, households[s].length);
            System.arraycopy(young[s], 0, formedYoung[s], 0, young[s].length);
        }
        haveFormed = true;
    }

    /** The share of what is still possible a shape takes in one pass of the builder, every shape but the last: half, so a large family does not eat every child and the couples leave single adults behind. */
    public static final double SHAPE_TAKE = .5;

    /* =======================================================================
       THE CHILDREN COME HOME WITH THEIR PARENTS (OX1, 2026-11-17)

       An adult who leaves work takes their children with them (the banner on
       the kitchen table, above), and until this the way back was not the same
       door. When the adults went back into work, their children came back to
       the builder as loose children, in the pool with everybody else; the
       half a shape (SHAPE_TAKE) left about one in seven of them over, and the
       memory, which had already kept 99% of last month's households and with
       them every adult, gave the leftover children an adult free to take them
       only as fast as REFORMING_EACH_MONTH freed one. Measured on a bare model
       with the memory on: a fifth of 6,000 adults out of work for six months,
       then all of them back in one month - 470 children came back, 67.7 were
       left in the orphan section that month against a twin's 6.6, and it took
       nine months to fall back. On DeathRecordCheck's played town (0.9.131)
       a month that took 234 back into work took the orphans from 12.6 to
       28.2, and its open twin's from 11.6 to 27.1 a month later, behind a
       wave of its own.

       NOW THE ADULTS BACK IN THE FAMILIES BRING THEIR CHILDREN WITH THEM.
       They are last month's adults at home less this month's - the net, which
       is all an aggregate model has, and the same for a job found and a
       course finished - and never more than the families' own adults grew
       by since last month's builder: the at-home count also falls when
       nobody comes home (the out of work who leave the city, go to prison,
       are set aside as owners, die or turn 65), and then the families did
       not grow by them (REV-OX1-1: without this a month of jobless leaving
       placed the pool's children with the pool's adults as if they had come
       home). Their children are last month's children at home,
       band by band, at that household's own rate to an adult. They are placed
       before the kept households since OX2, with the month's arrivals (the
       banner below), and before the city's pool, by the builder's
       own order and its own half a shape, pass after pass, into the shapes
       that hold a child, until every child who came back is in a household
       with the adults who came back. Passes rather than every shape taking
       all it could: the full take puts nearly all of them in large families
       (the first shape eats every baby), and the passes keep the builder's
       own mix. Their adults left over, the second earners and those with no
       child, join the pool, where the couples and the single adults take them
       as before. A month in which the adults at home rose brings nobody back.

       WITH THE MEMORY ON ONLY. A bare model rebuilds everybody every month,
       and nobody in it has a household to come home to.

       NOTHING NEW IS SAVED: last month's adults at home and the children with
       them are already in the save (toSaveArray(), the kin slots), so a loaded
       city's next month brings the same children home as the live one's.
       ======================================================================= */

    /** The most passes the children who came back are placed in: each places at least SHAPE_TAKE of every band while the adults last, so this leaves under a child in 10^19. */
    static final int HOME_PASSES = 64;

    private double lastBackAdults, lastBackChildren, lastBackChildrenHome;

    /** Adults back in the families this month: last month's adults at home less this month's, when that fell, and no more than the families' adults grew by beyond the arrivals' (OX2). */
    public double getLastBackAdults() { return lastBackAdults; }
    /** The children who came back with them, at last month's rate to an adult at home. */
    public double getLastBackChildren() { return lastBackChildren; }
    /** ...of whom this many were placed in a household with them: all, while their adults last. */
    public double getLastBackChildrenHome() { return lastBackChildrenHome; }

    /**
     * Places the adults back in the families with their children, after the
     * arrivals and before the kept households and the pool (OX2); see the
     * banner above; `familiesGrew` is the families' adult gain less the
     * arrivals' adults. Stage by
     * stage since HS2: the adults back split as the adults at home did, pro
     * rata to the pyramid's stages, and their children by youngShareOf, each
     * stage's group placed in its own shapes.
     */
    private void bringHome(double hadAtHome, double[] hadWithThem, double familiesGrew, double youngShare,
                           FamilyStructure[][] orders, double[] tierShare, double[][] rem, double[][][] built) {
        int adult = AgeBand.ADULT.ordinal();
        double free = 0;
        for (double[] r : rem) free += Math.max(0, r[adult]);
        double back = Math.min(Math.min(hadAtHome - atHomeAdults, familiesGrew), free);
        if (back <= 0 || hadAtHome <= 0) return;
        double adultsBack = 0, children = 0, home = 0;
        for (AdultStage g : AdultStage.values()) {
            int k = g.ordinal();
            double[] group = new double[rem[k].length];
            group[adult] = Math.max(0, Math.min(rem[k][adult],
                    back * (g == AdultStage.YOUNG ? youngShare : 1 - youngShare)));
            for (int b = 0; b < adult; b++) {
                group[b] = Math.max(0, Math.min(rem[k][b],
                        hadWithThem[b] * back / hadAtHome * shareOfStage(AgeBand.values()[b], g)));
                children += group[b];
            }
            adultsBack += group[adult];
            home += placeTogether(group, orders[k], tierShare, rem[k], built[k]);
        }
        lastBackAdults = adultsBack;
        lastBackChildren = children;
        lastBackChildrenHome = home;
    }

    /** Forms a group's households by the builder's order and half a shape, pass after pass, until its children are placed; returns the children placed and takes the group's placed people out of the pool. */
    private static double placeTogether(double[] group, FamilyStructure[] order, double[] tierShare, double[] remaining,
                                        double[][] m) {
        double[] came = group.clone();
        for (int pass = 0; pass < HOME_PASSES && childrenIn(group) > 0; pass++) {
            double formed = 0;
            for (FamilyStructure shape : order) {
                if (shape.dependants() <= 0) continue;
                double take = capacityFor(shape, group) * SHAPE_TAKE;
                if (take <= 0) continue;
                place(shape, take, tierShare, group, m);
                formed += take;
            }
            if (formed <= 0) break;
        }
        for (int b = 0; b < group.length; b++) remaining[b] -= came[b] - group[b];
        return childrenIn(came) - childrenIn(group);
    }

    /** The adults in last month's formed households: the families' adults when the builder last ran, since the single adults take every adult the other shapes leave. */
    private double adultsFormed() {
        double sum = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            int a = shape.membersOf(AgeBand.ADULT);
            if (a > 0) for (double v : formed[shape.ordinal()]) sum += v * a;
        }
        return sum;
    }

    private static double childrenIn(double[] group) {
        double sum = 0;
        for (int b = 0; b < AgeBand.ADULT.ordinal(); b++) sum += Math.max(0, group[b]);
        return sum;
    }

    /* =======================================================================
       THE ARRIVALS' CHILDREN COME WITH THEIR ADULTS (OX2, 2026-11-29)

       A city's newcomers arrive in its own proportions (PopulationCohorts.
       migrate), the children among them, and until this the children went
       to the builder as loose children in the pool, where the half a shape
       (SHAPE_TAKE) left part of them over: the orphan section of a growing
       city was mostly its arrivals' children, a share of every month's
       arrivals. DeathRecordCheck's twin towns parted by it: behind the
       closed town's wave the arrivals rose (9 to 114 a month on 0.9.131's
       model) two months before its twin's, and its orphans filled two months
       sooner (OX1's notes, "The m60 line is not OX1's own").

       NOW THE ARRIVALS COME AS FAMILIES. Children do not move to a city on
       their own: a child who moves moves with a parent, and a parent who goes
       first leaves the children where they were until the household follows
       (OX2's notes, "Reality"). The month's net arrivals, when they rose, are
       the same share of the families' people as of the city's, band by band
       and stage by stage (the arrivals' adults at the city's own rate of
       work, the aggregate having no other), and they are placed together by
       placeTogether(), the re-employed's way (OX1): the builder's order and
       its half a shape, pass after pass, until every child who came is in a
       household with the adults who came. Their adults left over, the second
       earners and those with no child, join the pool. A month the city
       shrank brings nobody: the leavers are taken from every household alike.

       BEFORE THE KEPT HOUSEHOLDS, with the adults back (2a in rebuild()), so
       last month's households never take an adult a newcomer's child came
       with. The adults back are then capped by the families' growth less the
       arrivals' adults, so an arrival is never also counted as coming home.

       WITH THE MEMORY ON ONLY, as OX1's: a bare model rebuilds everybody, and
       its builder's residue is still the orphan section (OutsideCheck: "they're
       the orphans"). Nothing new is saved: the share is this month's flow,
       read off the pyramid the month it moved.
       ======================================================================= */

    private double lastArrivedAdults, lastArrivedChildren, lastArrivedChildrenHome;
    private double lastAloneAdultsNeeded, lastAloneAdultsLeft, lastAloneAdultsKept, lastAloneAdultsTakingIn, lastAloneLetGo;

    /** The arrivals' adults in the families this month: the families' adults at the month's net arrivals' share of the city, when it rose. */
    public double getLastArrivedAdults() { return lastArrivedAdults; }
    /** The children who came with them, band by band at the same share of the families' children. */
    public double getLastArrivedChildren() { return lastArrivedChildren; }
    /** ...of whom this many were placed in a household with them: all, while their adults last. */
    public double getLastArrivedChildrenHome() { return lastArrivedChildrenHome; }
    /** The adults those households need, and the adults the families with children left for them. */
    public double getLastAloneAdultsNeeded() { return lastAloneAdultsNeeded; }
    public double getLastAloneAdultsLeft() { return lastAloneAdultsLeft; }
    /** ...and the adults in the households of adults alone kept: every adult left them, up to what they need. */
    public double getLastAloneAdultsKept() { return lastAloneAdultsKept; }
    /** ...less these: the adults of kept households of adults alone let go to take in the children left over (ORB1, takeInLeftOver()). */
    public double getLastAloneAdultsTakingIn() { return lastAloneAdultsTakingIn; }
    /** ...and those households, let go: in getLastNoLongerFit() beside the households short of their own bands. */
    public double getLastAloneLetGo() { return lastAloneLetGo; }

    /** Places the month's arrivals in the families with their children, before the kept households; returns the arrivals' adults. See the banner above. */
    private double arrive(PopulationCohorts cohorts, FamilyStructure[][] orders, double[] tierShare, double[][] rem,
                          double[][][] built) {
        double total = cohorts.total();
        double share = total > 0 ? Math.max(0, Math.min(1, cohorts.getLastMigration() / total)) : 0;
        if (share <= 0) return 0;
        int adult = AgeBand.ADULT.ordinal();
        for (AdultStage g : AdultStage.values()) {
            int k = g.ordinal();
            double[] group = new double[rem[k].length];
            for (int b = 0; b < group.length; b++) group[b] = Math.max(0, rem[k][b]) * share;
            lastArrivedAdults += group[adult];
            lastArrivedChildren += childrenIn(group);
            lastArrivedChildrenHome += placeTogether(group, orders[k], tierShare, rem[k], built[k]);
        }
        return lastArrivedAdults;
    }

    /**
     * THE PAY TIERS FOLLOW THE JOBS, and each shape keeps its total.
     *
     * The books split each tier's wage bill over that tier's households, so
     * the households in a tier have to be the jobs' mix of all of them -
     * today's builder does that by construction, splitting every shape by the
     * same mix. A kept household cannot stay in a tier whose jobs went, so the
     * matrix is refitted: iterative proportional fitting, the columns to the
     * jobs' mix and the rows back to each shape's total, seeded by the kept
     * pattern - which is what decides WHICH shapes move when the jobs do.
     *
     * A tier with jobs and nobody in it is seeded with the city's shape mix;
     * a shape that finds every one of its tiers emptied is seeded with the
     * jobs' mix. Both are the fresh builder's answer for a cell with no past.
     * One stage's matrix at a time since HS2, so each stage is at the jobs'
     * mix and the two together are too.
     */
    private static void fitTiers(FamilyStructure[] shapes, double[] tierShare, double[][] households) {
        int tiers = PayTier.values().length;
        double[] row = new double[shapes.length];
        double total = 0;
        for (int s = 0; s < shapes.length; s++) {
            for (double v : households[shapes[s].ordinal()]) row[s] += v;
            total += row[s];
        }
        if (total <= 0) return;
        double[] target = new double[tiers];
        for (int t = 0; t < tiers; t++) target[t] = total * tierShare[t];

        for (int t = 0; t < tiers; t++) {
            double col = 0;
            for (FamilyStructure shape : shapes) col += households[shape.ordinal()][t];
            if (col <= 0 && target[t] > 0) {
                for (int s = 0; s < shapes.length; s++) {
                    households[shapes[s].ordinal()][t] = row[s] / total * target[t];
                }
            }
        }

        for (int pass = 0; pass < 500; pass++) {
            for (int t = 0; t < tiers; t++) {
                double col = 0;
                for (FamilyStructure shape : shapes) col += households[shape.ordinal()][t];
                double f = col > 0 ? target[t] / col : 0;
                for (FamilyStructure shape : shapes) households[shape.ordinal()][t] *= f;
            }
            double worst = 0;
            for (int s = 0; s < shapes.length; s++) {
                double[] cells = households[shapes[s].ordinal()];
                double sum = 0;
                for (double v : cells) sum += v;
                if (sum <= 0) {
                    for (int t = 0; t < tiers; t++) cells[t] = row[s] * tierShare[t];
                } else {
                    double f = row[s] / sum;
                    for (int t = 0; t < tiers; t++) cells[t] *= f;
                }
            }
            for (int t = 0; t < tiers; t++) {
                double col = 0;
                for (FamilyStructure shape : shapes) col += households[shape.ordinal()][t];
                worst = Math.max(worst, Math.abs(col - target[t]));
            }
            if (worst <= 1e-9 * Math.max(1, total)) break;
        }
        // ...and a cell the fit drove to nothing holds none (HF1, 2026-12-05): FIT_ZERO's residue, not a household.
        for (FamilyStructure shape : shapes) {
            double[] cells = households[shape.ordinal()];
            for (int t = 0; t < tiers; t++) if (cells[t] > 0 && cells[t] < total * FIT_ZERO) cells[t] = 0;
        }
    }

    /**
     * A cell fitTiers() leaves under this share of its stage's households holds none: where the jobs' mix and the shapes'
     * totals cannot both be met with it, the fit's limit is zero, and 500 passes leave a residue that divides every
     * per-household stock the cell carries into infinity (the city of millions on HF1's path, 2026-12-05: 33,517 couples
     * with a teen at the skilled tier fitted to 5.9e-315, their savings and debt NaN, and the city's people NaN a month on).
     */
    static final double FIT_ZERO = 1e-200;

    /* =====================================================================
       WHEN THERE ARE NOT ENOUGH HOMES

       One household, one home. If the households the city has formed outnumber
       its front doors, somebody has to double up - and Jerus's rule is that
       NOBODY IS HOMELESS, so the model crowds instead of counting casualties.

       Two valves, in order, because they are different degrees of bad:

         1. SINGLE ADULTS SHARE, five to a home. What actually happens first
            when housing is tight, and the cheapest to bear - people who would
            rather live alone take a flatshare. Five singles who needed five
            homes now need one, so each share saves four.

         2. FAMILIES DOUBLE UP, two households to a home. The last resort, and
            it needs to exist: a city with few single adults has nothing to give
            under valve one, and without a second valve the model would have to
            invent homelessness at exactly the moment it was told not to.

       Both are visible. `getSharedHouseholds()` and `getDoubledUpHouseholds()`
       are the housing shortage, expressed as the two things a city does about
       it rather than as a number of people sleeping outside.
       ===================================================================== */

    private double doubledUp;

    /** Households with no door of their own, living in somebody else's: the families', and the seekers' with their own kind. */
    public double getDoubledUpHouseholds() {
        double total = doubledUp;
        for (double v : seekersDoubled) total += v;
        return total;
    }

    public double getSharedHouseholds() {
        return totalOf(FamilyStructure.SHARED_ADULTS);
    }

    /** The families' own doubled-up households - guests in somebody else's home - without the seekers'. */
    public double getDoubledUpFamilies() { return doubledUp; }

    /**
     * The share of the families' households living crowded because of
     * doubling up: every guest and the host they moved in with. Two to a
     * door, so twice the guests over every household, at most all of them.
     * For Crime, which counts the crowded (2026-09-11).
     */
    public double doubledUpShare() {
        double homes = totalHouseholds();
        return homes > 0 ? Math.min(1, 2 * doubledUp / homes) : 0;
    }

    /**
     * The share of a seeker group WITH a door who are crowded: five to a home
     * with their own kind, or two to a door - guest and host alike.
     */
    public double seekerCrowdedShare(Seeker g) {
        int i = g.ordinal();
        double housed = seekers[i] - seekersUnhoused[i];
        if (!(housed > 0)) return 0;
        double sharing = Math.min(seekers[i], seekersSharing[i]);
        return Math.min(1, (sharing + 2 * seekersDoubled[i]) / housed);
    }

    /** Homes actually occupied, counting doubled-up households as one home. */
    public double homesNeeded() {
        double seekerHomes = 0;
        for (int g = 0; g < SEEKERS; g++) {
            seekerHomes += seekerHouseholds(g) - seekersDoubled[g];
        }
        return Math.max(0, totalHouseholds() + seekerHomes - doubledUp);
    }

    /**
     * The fewest homes this household mix could crowd into before somebody would
     * genuinely have nowhere to go.
     *
     * DERIVED FROM THE TWO VALVES rather than typed in, which matters: it is the
     * number migration stops at, so a made-up constant here would be a made-up
     * population ceiling. Run both valves to exhaustion - every single adult into
     * a flatshare, then the maximum doubling squeeze() permits - and this is what
     * is left:
     *
     *   after flatshares:  households - singles * 4/5
     *   after doubling:    half of that, since squeeze() caps doubling at half
     *
     * Below this figure the model would have to invent homelessness, which it has
     * been told not to do. So migration is damped to zero as the city approaches
     * it, and PopulationCheck asserts the two agree - the crowding floor and the
     * point arrivals stop are the same line, or the guarantee is a fiction.
     *
     * Safe to call before or after squeeze(): singles already converted are no
     * longer counted as convertible, and the households they became are already
     * out of the total, so the answer is the same either way.
     */
    public double minimumHomesTolerable() {
        // The seekers crowd the same way the singles do - with their own kind.
        double seekerHomes = 0, seekerAlone = 0;
        for (int g = 0; g < SEEKERS; g++) {
            seekerHomes += seekerHouseholds(g);
            seekerAlone += seekers[g] - Math.min(seekers[g], seekersSharing[g]);
        }
        double singles = totalOf(FamilyStructure.SINGLE_ADULT) + seekerAlone;
        double afterSharing = totalHouseholds() + seekerHomes - singles * .8;
        double floor = Math.max(0, afterSharing / 2);
        return floor + doorsThatCannotHelp();
    }

    /**
     * Doors the city has that the households who need one cannot enter.
     *
     * THE VALVE ARITHMETIC ABOVE COUNTS HOUSEHOLDS AND THE CITY COUNTS DOORS,
     * and those were the same question until 2026-09-07, when a home got a
     * SIZE and a studio got the one hard no in the model: a household with a
     * dependant cannot go in it, however empty it is. The floor was never told.
     *
     * So a city with eighty studio doors and sixty family doors reported a
     * floor as though all hundred and forty could take anybody, migration
     * damped against that figure, and families kept arriving to a city whose
     * only spare rooms were ones they were not allowed in. Measured: 10.552
     * households with nowhere at all across months 25-35, in a city that the
     * floor said had room.
     *
     * IT WAS INVISIBLE UNTIL SOMETHING BUILT A STUDIO. No city ever did -
     * CommercialHandler.targetFor() explains why - so for three days every run
     * had studioDoors = 0, this term was identically zero, and the bug sat
     * behind a branch nothing opened. The fix to the rent opened it on the
     * first run.
     *
     * What this adds is the shortfall in FAMILY doors specifically: households
     * that need one, crowded as far as squeeze() allows, against the doors
     * that will take them. Every unit of that shortfall is a door the city
     * owns and cannot use, so the floor rises by it and arrivals stop at the
     * point somebody would actually be sleeping outside - which is what the
     * floor is for. Studio households are not counted the same way, because a
     * single adult CAN take a family door when the studios run out and
     * house() really does let them; the no runs one way only.
     *
     * Zero before a housing pass has supplied a door census, the old behaviour and
     * the right one: with no door census there is nothing to say.
     */
    private double doorsThatCannotHelp() {
        if (lastHomesBySize == null) return 0;

        double needFamilyDoor = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (needsFamilyDoor(shape)) needFamilyDoor += totalOf(shape);
        }
        // Doubling is the only valve open to them - a household with a child
        // cannot be dissolved into a flatshare.
        double after = needFamilyDoor / 2;

        double familyDoors = 0;
        for (int size = STUDIO_MAX_SIZE + 1; size < lastHomesBySize.length; size++) {
            familyDoors += lastHomesBySize[size];
        }
        return Math.max(0, after - familyDoors);
    }

    /**
     * The latest door census from house() or the typed clearing/load projection.
     * Kept only so the crowding floor
     * can tell a studio from a family door - see doorsThatCannotHelp().
     */
    private long[] lastHomesBySize;

    /* =====================================================================
       PUTTING HOUSEHOLDS BEHIND DOORS THAT FIT

       squeeze() counted doors. It did not care what was behind them, so a
       family of six could live in a studio as long as the city had eighty
       spare studios somewhere - which is how Studio Apartments came to be a
       building with no niche at all: they housed anybody, badly, and lost to a
       House on price every time.

       A home now has a SIZE (BuildingsTemplate.homeSize) and a household has
       to fit it:

         - a household no bigger than its unit lives there comfortably;
         - a bigger one CROWDS, which is what "nobody is homeless" has always
           meant here and what the crowding pressure already measures;
         - and a one- or two-person flat REFUSES a dependant outright. Jerus's
           rule, and the one hard no in the model: you cannot crowd a child
           into a studio, so a city that builds only studios cannot house
           families at all.

       Largest households first, into the smallest unit that fits. Largest
       first because otherwise a city's singles take every House before a
       family gets one; smallest that fits because a family in a four-person
       home while couples queue for it is a waste the market would not make.
       ===================================================================== */

    /** What the landlords can bill for, in person-equivalents. See rentWeight(). */
    private double rentWeight;

    /* =====================================================================
       TWO SEGMENTS, BECAUSE A STUDIO AND A THREE-BED ARE NOT THE SAME GOOD

       A door that cannot take a child is a different product from one that
       can, and pooling them into one rent hid the only fact that mattered:
       measured on slot 7, the city needed 15,270 doors of size three or more,
       owned 5,107, and was sitting on about 25,000 spare studios. One blended
       price said the housing market was roughly balanced. It was not balanced;
       it was two markets, one in famine and one in glut.

       THE LINE IS THE STUDIO RULE, which already exists and is the one hard no
       in the model: a household with a dependant cannot take a unit of size
       two or less. So the split is

           STUDIO segment  units of size 1-2,  adults-only households of 1-2
           FAMILY segment  units of size 3+,   everybody else

       and every household falls in exactly one of them - a single parent is a
       two-person household in the FAMILY segment, because a child is what puts
       it there.

       SUBSTITUTION IS NOT IN THE PRICE, DELIBERATELY. A single adult really
       can take a house when the studios run out, and house() below really does
       let them - but that shows up as OCCUPANCY, not as a blended price. If a
       spare house quietly softened the studio price, a city short of family
       doors and long on studios would read as balanced again, which is the
       exact reading this split exists to break.
       ===================================================================== */

    /** The part of rentWeight billed on units of size 1-2. */
    private double studioRentWeight;

    /** ...and on units of size 3 and up. The two always sum to rentWeight. */
    private double familyRentWeight;

    public double studioRentWeight() { return studioRentWeight; }
    public double familyRentWeight() { return familyRentWeight; }

    /** Whether a household of this shape needs a door a child is allowed in. */
    public static boolean needsFamilyDoor(FamilyStructure shape) {
        return shape.dependants() > 0 || shape.size() > STUDIO_MAX_SIZE;
    }

    /** The largest unit that counts as a studio. The studio rule's own number. */
    public static final int STUDIO_MAX_SIZE = 2;

    /** Households that could live in a studio: adults only, one or two of them - the seekers outside the families among them. */
    public double studioSeekers() {
        double total = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!needsFamilyDoor(shape)) total += totalOf(shape);
        }
        for (int g = 0; g < SEEKERS; g++) total += seekerHouseholds(g);
        return total;
    }

    /** Households that need a door of size three or more. */
    public double familySeekers() {
        double total = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (needsFamilyDoor(shape)) total += totalOf(shape);
        }
        return total;
    }

    /**
     * The PEOPLE in each segment, as opposed to the households.
     *
     * What turns a head count into a door count, and the advisor needs it: a
     * hundred more residents is fifty more doors if they are couples and
     * twenty-eight if they are families, and building for the wrong one of
     * those is how a city ends up with three studios for every family door.
     */
    public double studioSeekerHeads() { return seekerHeads(false); }

    public double familySeekerHeads() { return seekerHeads(true); }

    private double seekerHeads(boolean family) {
        double total = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (needsFamilyDoor(shape) == family) total += totalOf(shape) * shape.size();
        }
        if (!family) for (double v : seekers) total += v;
        return total;
    }

    /** Households living somewhere too small for them. */
    private double crowdedHouseholds;

    /** Households a studio turned away because they have a child. */
    private double refusedByStudio;

    /**
     * The rent base: what the let homes add up to, in people of capacity.
     *
     * THE FLAT SETS THE PRICE, FULL STOP. Jerus: "the building earns its rent
     * regardless - if a couple is living in a mansion it is paying a mansion's
     * price." Which is what a lease is. The first version weighted the charge
     * half toward the household in it, on the theory that a big flat with a
     * small tenant would discount - and that is a market story, not a lease. It
     * also quietly made a household's rent depend on its own size again, which
     * is the exact thing the per-door fix had just removed.
     *
     * So a home's rent is its size and nothing else. What an oversized building
     * loses is not price, it is OCCUPANCY: an empty flat earns nothing at all,
     * because house() only counts a unit somebody is actually in.
     */
    public double rentWeight()          { return rentWeight; }

    /**
     * Puts back the weight the month was actually billed on.
     *
     * FOR THE LOAD PATH, and it is the seventh sighting of the same bug class.
     * house() runs during updateWorkforce, part way through a month, against
     * the homes that existed THEN; buildings finish later in the same month, so
     * by the time the save is written the stock has moved on. Re-running the
     * match on the load path therefore produces a different answer from the one
     * the landlords were paid - a stale figure recomputed from the state the
     * month ended in, which is the thing this codebase keeps being caught by.
     * Carried instead. SaveFileCheck measures the difference at eight cents on
     * $482,860 and refuses it, which is what that assertion is for.
     */
    public void setRentWeight(double weight) { this.rentWeight = weight; }

    /**
     * Puts back BOTH weights the month was billed on. Same reason as above.
     *
     * The one-argument version survives for the older save that carries only
     * the total: it leaves the split where the reloaded match put it, which is
     * the best available answer when the save does not carry one.
     */
    public void setRentWeight(double studio, double family) {
        this.studioRentWeight = Math.max(0, studio);
        this.familyRentWeight = Math.max(0, family);
        this.rentWeight = this.studioRentWeight + this.familyRentWeight;
    }

    /** Restore the three saved aggregates without changing their accumulation rounding. */
    void restoreRentWeight(double total, double studio, double family) {
        rentWeight = Math.max(0, total);
        studioRentWeight = Math.max(0, studio);
        familyRentWeight = Math.max(0, family);
    }
    public double getCrowdedHouseholds(){ return crowdedHouseholds; }
    public double getRefusedByStudio()  { return refusedByStudio; }

    /** What one let home of this size bills, whoever is in it. */
    public static double rentWeightOf(int unitSize) {
        return Math.max(0, unitSize);
    }

    /**
     * What one more home of this size would earn, in person-equivalents.
     *
     * WHAT MAKES A STUDIO WORTH BUILDING, OR NOT. The investment advisor used
     * to value a residential building at capacity x rentPrice - the rent it
     * would collect if it were full - which is a number about the building and
     * not about the city. So a city of families kept being offered studios,
     * and the studios kept losing on price, and backlog I1 ("strictly
     * dominated at every land price") was really this: the advisor was pricing
     * a flat nobody in that city could live in.
     *
     * Priced on the biggest household that is currently crowded or homeless and
     * COULD take this unit. An empty flat nobody needs earns nothing, and a
     * flat that gets a family out of a crowded one earns what a family pays.
     */
    public double marginalRentWeight(int unitSize) {
        if (unitSize <= 0) return 0;

        for (FamilyStructure shape : FamilyStructure.values()) {
            if (totalOf(shape) <= 0) continue;
            if (unitSize <= 2 && shape.dependants() > 0) continue;   // the studio rule
            return rentWeightOf(unitSize);   // somebody fits: it bills its size
        }
        return 0;                            // nobody fits: it bills nothing
    }

    /**
     * Matches households to homes by size, and reports what would not fit.
     *
     * @param homesBySize count of finished homes, indexed by unit size
     * @return households with nowhere at all, which squeeze() then crowds
     */
    public double house(long[] homesBySize) {
        occupiedBySize = new double[homesBySize == null ? 0 : homesBySize.length];
        rentWeight = 0;
        studioRentWeight = 0;
        familyRentWeight = 0;
        crowdedHouseholds = 0;
        refusedByStudio = 0;

        if (homesBySize == null || homesBySize.length < 2) return totalHouseholds();
        lastHomesBySize = homesBySize.clone();

        java.util.Arrays.fill(unplacedByShape, 0);
        java.util.Arrays.fill(seekersUnplaced, 0);
        java.util.Arrays.fill(seekersUnplacedHomes, 0);
        return match(homesBySize, new double[homesBySize.length], true)[0];
    }

    /**
     * What the packing's own arithmetic may leave of households it placed
     * exactly, at a size of `households` (OE1): MoneyAudit's rule in
     * households for dollars, RELATIVE_TOLERANCE of the size and never under
     * ULP_STEPS of a double's steps at it. A city that migration parks on its
     * doors sums its households to the door count and a few steps over, and
     * the match booked the steps as households with nowhere: a doubled-up
     * 7.1e-15 that kept one twin's landlords from selling and not the
     * other's (DenominationCheck; HousingCheck, the dust of an exact packing).
     */
    static double packingRounding(double households) {
        double size = Math.abs(households);
        return Math.max(MoneyAudit.ULP_STEPS * Math.ulp(size), MoneyAudit.RELATIVE_TOLERANCE * size);
    }

    /**
     * The match itself: house() when it records, and the room the placement
     * has left when it does not (roomLeft(), 0.7.17) - one loop, so the two
     * cannot come to disagree about who fits where.
     *
     * @param free   filled in with the doors of each size nobody is behind
     * @param record whether to book the lets, the crowding and who went
     *               without; false touches nothing
     * @return households with nowhere at all, then the part of them that
     *         were the matrix's, then the seekers' (as doors count them)
     */
    private double[] match(long[] homesBySize, double[] free, boolean record) {
        double doors = 0;
        for (int s = 1; s < homesBySize.length; s++) { free[s] = homesBySize[s]; doors += homesBySize[s]; }
        int widest = homesBySize.length - 1;

        // Largest households first.
        FamilyStructure[] order = FamilyStructure.values().clone();
        java.util.Arrays.sort(order, (x, y) -> Integer.compare(y.size(), x.size()));

        double unplaced = 0, unplacedOwn = 0;

        for (FamilyStructure shape : order) {
            double own = totalOf(shape);

            /*
             * THE SEEKERS QUEUE WITH THE SHAPE THEY LOOK LIKE. An out-of-work
             * adult or a student living alone is a one-adult household, the
             * same door as a single adult who works, so they are matched in
             * the same pass, pro rata - a landlord lets the flat, not the
             * payslip. Five of them sharing are matched with the working
             * flatshares, one door between five.
             */
            double[] extra = new double[SEEKERS];
            double extraTotal = 0;
            for (int g = 0; g < SEEKERS; g++) {
                double sharing = Math.min(seekers[g], seekersSharing[g]);
                if (shape == FamilyStructure.SINGLE_ADULT) extra[g] = seekers[g] - sharing;
                else if (shape == FamilyStructure.SHARED_ADULTS) extra[g] = sharing / 5;
                extraTotal += extra[g];
            }

            double need = own + extraTotal;
            if (need <= 0) continue;
            double asked = need;

            boolean hasDependants = shape.dependants() > 0;

            /*
             * 1. the smallest unit that actually fits.
             *
             * THE STUDIO RULE APPLIES HERE TOO, and for two weeks it did not.
             * The guard sat only on step 2, the crowding pass, on the reading
             * that a studio refuses a child because a child would be CROWDED
             * into it. But a single parent and one child is a two-person
             * household, so step 2 was never reached: the pair fitted a
             * two-person flat exactly and walked straight in, through a door
             * buildings.json marks adultsOnly.
             *
             * Found by HousingCheck's studio-only fixture, which handed the
             * match 235 studios and 225 households and got 104 refusals where
             * 180 households had a child in them. The missing 76 were the
             * single parents.
             */
            int smallest = hasDependants
                    ? Math.max(shape.size(), STUDIO_MAX_SIZE + 1)
                    : shape.size();

            for (int s = smallest; s <= widest && need > 0; s++) {
                double take = Math.min(need, free[s]);
                if (take <= 0) continue;
                free[s] -= take;
                need -= take;
                if (record) bill(s, take);
            }

            // 2. crowd into whatever is left, biggest first - but never a child
            //    into a studio.
            for (int s = widest; s >= 1 && need > 0; s--) {
                if (hasDependants && s <= 2) continue;
                double take = Math.min(need, free[s]);
                if (take <= 0) continue;
                free[s] -= take;
                need -= take;
                if (!record) continue;
                crowdedHouseholds += take;
                bill(s, take);
            }

            // ...and what the takes leave of a pass the doors held whole is their rounding, not a household (OE1): under
            // packingRounding() at the doors' size or the pass's it is nobody, so nobody doubles up for it and no landlord
            // is kept from selling by it (getDoubledUpHouseholds(), RealEstate.mayRetire(); DenominationCheck's twins
            // parted on 7.1e-15 of one).
            if (need <= packingRounding(Math.max(asked, doors))) need = 0;

            if (need > 0 && !record) {
                unplaced += need;
                unplacedOwn += need * own / asked;
            } else if (need > 0) {
                // What is left could not be housed at all. If the only empty
                // doors are studios and this household has a child, say so:
                // that is a different problem from a city with no doors, and
                // the player fixes it with a different building.
                double studiosFree = 0;
                for (int s = 1; s <= Math.min(2, widest); s++) studiosFree += free[s];
                if (hasDependants && studiosFree > 0) {
                    refusedByStudio += Math.min(need, studiosFree);
                }
                unplaced += need;

                // Who it was that went without, pro rata over the pass.
                unplacedByShape[shape.ordinal()] = need * own / asked;
                for (int g = 0; g < SEEKERS; g++) {
                    if (extra[g] <= 0) continue;
                    double households = need * extra[g] / asked;
                    seekersUnplacedHomes[g] += households;
                    seekersUnplaced[g] += shape == FamilyStructure.SHARED_ADULTS
                            ? households * 5 : households;
                }
                unplacedOwn += need * own / asked;
            }
        }
        return new double[] { unplaced, unplacedOwn, unplaced - unplacedOwn };
    }

    /**
     * Books a let: its weight to the whole, and to the segment the DOOR is in.
     *
     * The door, not the tenant. A single adult who ends up in a three-bed
     * because the studios were full is renting a family unit and pays the
     * family price - which is also what makes the family segment's price the
     * thing that stops that happening, rather than a discount that hides it.
     */
    private double[] occupiedBySize = new double[0];

    /** Actual lets by door size; BO1-H's owner-family seekers belong in the match. */
    public double[] occupiedBySize() { return occupiedBySize.clone(); }

    /** Starts the single typed housing pass; the existing bare-model valves remain available to their fixtures. */
    public void beginTypedHousing(long[] homes){lastHomesBySize=homes.clone();pricedOutShares=0;}

    /** Only unplaced singles enter a newly funded sharing group; financial stocks move by the existing census path. */
    public double shareForTypedHousing(Household source,double groups){
        double moving=5*groups;
        if(source instanceof WorkingHousehold w&&w.shape()==FamilyStructure.SINGLE_ADULT){
            double available=get(w.shape(),w.tier(),w.stage());
            if(moving>available+packingRounding(available))throw new IllegalArgumentException("Housing sharing exceeds singles");
            moving=Math.min(moving,available);int t=w.tier().ordinal(),s=FamilyStructure.SINGLE_ADULT.ordinal(),h=FamilyStructure.SHARED_ADULTS.ordinal();
            households[s][t]-=moving;households[h][t]+=moving/5;
            if(w.stage()==AdultStage.YOUNG){young[s][t]-=moving;young[h][t]+=moving/5;}
            pricedOutShares+=moving/5;return moving/5;
        }
        Seeker seeker=source instanceof StudentHousehold?Seeker.STUDENT:source instanceof UnemployedHousehold?Seeker.UNEMPLOYED:null;
        if(seeker==null)return 0;int g=seeker.ordinal();double available=Math.max(0,seekers[g]-seekersSharing[g]);
        if(moving>available+packingRounding(available))throw new IllegalArgumentException("Housing sharing exceeds seekers");
        moving=Math.min(moving,available);seekersSharing[g]+=moving;return moving/5;
    }

    /** RES3 projects the single typed clearing into the existing crowding and rent readers. */
    public void acceptTypedHousing(java.util.List<HousingChoice.Demand> demand,HousingChoice.Result result,
                                   java.util.List<Household> cells,HousingInventory inventory) {
        // The load rebuild comes here without beginTypedHousing: migration
        // must read this city's physical door census, including on an in-place load.
        lastHomesBySize=inventory.homesBySize();
        java.util.Map<String,Household> byKey=new java.util.HashMap<>();
        for(Household c:cells)byKey.put(c.key(),c);
        java.util.Arrays.fill(unplacedByShape,0);java.util.Arrays.fill(seekersUnplaced,0);
        java.util.Arrays.fill(seekersUnplacedHomes,0);
        doubledUp=0;java.util.Arrays.fill(seekersDoubled,0);
        for(var d:demand){
            double placed=result.leases().stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            double left=result.unplaced()>0?Math.max(0,d.count()-placed):0;boolean sharing=d.key().endsWith("#sharing");
            Household c=byKey.get(sharing?d.key().substring(0,d.key().length()-8):d.key());
            if(c==null)continue;
            double guests=result.leases().stream().filter(l->l.cell().equals(d.key())).mapToDouble(l->l.households()-l.count()).sum();
            if(c instanceof StudentHousehold)seekersDoubled[Seeker.STUDENT.ordinal()]+=guests*(sharing?5:1);
            else if(c instanceof UnemployedHousehold)seekersDoubled[Seeker.UNEMPLOYED.ordinal()]+=guests*(sharing?5:1);
            else doubledUp+=guests;
            if(c instanceof StudentHousehold){seekersUnplaced[Seeker.STUDENT.ordinal()]+=left*(sharing?5:1);seekersUnplacedHomes[Seeker.STUDENT.ordinal()]+=left;}
            else if(c instanceof UnemployedHousehold){seekersUnplaced[Seeker.UNEMPLOYED.ordinal()]+=left*(sharing?5:1);seekersUnplacedHomes[Seeker.UNEMPLOYED.ordinal()]+=left;}
            else if(c.shape()!=null)unplacedByShape[c.shape().ordinal()]+=left;
        }
        occupiedBySize=new double[lastHomesBySize.length];rentWeight=studioRentWeight=familyRentWeight=0;
        for(var stock:inventory.stock()){
            double homes=result.leases().stream().filter(l->l.home().equals(stock.key())).mapToDouble(HousingChoice.Lease::count).sum();
            bill(stock.dwelling().capacity(),homes);
        }
        crowdedHouseholds=result.crowded();
        refusedByStudio=0;
        double compactFree=0;
        for(var stock:inventory.stock())if(stock.dwelling().capacity()<=STUDIO_MAX_SIZE)
            compactFree+=inventory.vacant(stock.key(),HousingInventory.Owner.REAL_ESTATE);
        for(var d:demand)if(result.unplaced()>0&&d.children()>0){
            double placed=result.leases().stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            refusedByStudio+=Math.min(compactFree,Math.max(0,d.count()-placed));
        }
        // These guests already have actual doors and divided bills. The legacy
        // noteUnplaced valve would infer another, unfunded round of doubling.
        stillUnplaced=result.unplaced();
        System.arraycopy(unplacedByShape,0,unhousedByShape,0,unplacedByShape.length);
        System.arraycopy(seekersUnplaced,0,seekersUnhoused,0,seekersUnplaced.length);
    }

    private void bill(int unitSize, double homes) {
        occupiedBySize[unitSize] += homes;
        double weight = homes * rentWeightOf(unitSize);
        rentWeight += weight;
        if (unitSize <= STUDIO_MAX_SIZE) studioRentWeight += weight;
        else                             familyRentWeight += weight;
    }

    /**
     * Crowds households until they fit the homes available.
     *
     * @param homesAvailable front doors the city has
     */
    public void squeeze(long homesAvailable) {
        doubledUp = 0;
        if (homesAvailable <= 0) return;
        double excess = totalHouseholds() - homesAvailable;
        squeezeUnplaced(excess);
        noteUnplaced(Math.max(0, totalHouseholds() - homesAvailable));
    }

    /**
     * The same two valves, on households house() could not place.
     *
     * Split out because "how many households have nowhere" is a different
     * question once homes have sizes: a city can have a thousand empty studios
     * and still not house a family, and a count of spare doors cannot say that.
     */
    public void squeezeUnplaced(double excess) {

        doubledUp = 0;
        stillUnplaced = 0;
        java.util.Arrays.fill(seekersDoubled, 0);
        java.util.Arrays.fill(seekersUnhoused, 0);
        if (excess <= 0) return;

        /*
         * EACH WITH ITS OWN KIND. Jerus: "only employed can double up with
         * employed, unemployed can double up with unemployed." So the excess
         * is split by who it was, and each group's valve works on its own.
         * The families' excess is what the match left of the matrix; the
         * seekers' is theirs.
         */
        double seekersExcess = 0;
        for (int g = 0; g < SEEKERS; g++) {
            if (seekersUnplaced[g] <= 0) continue;
            double alone = Math.max(0, seekers[g] - Math.min(seekers[g], seekersSharing[g]));
            double shares = Math.min(seekersUnplaced[g] / 4, alone / 5);
            if (shares > 0) seekersSharing[g] += shares * 5;
            seekersExcess += seekersUnplacedHomes[g];
        }
        excess = Math.max(0, excess - seekersExcess);
        if (excess <= 0) return;

        /* ---- valve one: singles move in together, five to a home ---- */
        int singles = FamilyStructure.SINGLE_ADULT.ordinal();
        int shared  = FamilyStructure.SHARED_ADULTS.ordinal();

        double singleCount = totalOf(FamilyStructure.SINGLE_ADULT);
        if (singleCount > 0) {

            // Each share turns five households into one, so it absorbs four.
            double sharesNeeded = excess / 4;
            double sharesPossible = singleCount / 5;
            double shares = Math.min(sharesNeeded, sharesPossible);

            if (shares > 0) {
                // Move the tier mix across with them rather than inventing one.
                for (PayTier tier : PayTier.values()) {
                    double fromTier = households[singles][tier.ordinal()];
                    double portion = singleCount > 0 ? fromTier / singleCount : 0;
                    double moved = shares * 5 * portion;
                    shareSingles(tier.ordinal(), moved);
                }
                excess -= shares * 4;
            }
        }

        /*
         * VALVE TWO IS NOT RUN HERE. It used to be, and it double-counted:
         * this method is handed what the FIRST match could not place, then
         * valve one turns five singles into one flatshare and frees four doors,
         * and the match is run again - so most of that first figure gets housed
         * after all. Doubling every one of them up as well pinned doubledUp at
         * its ceiling from month forty-two onward and left the genuine leftover
         * with nowhere to go, which LongPlaytest reported as twelve households
         * sleeping outside in a city with spare homes.
         *
         * noteUnplaced() runs valve two, once, against the final match.
         */
    }

    /**
     * Households both valves failed to place. Zero in a city that works.
     *
     * THE HONEST VERSION OF "SOMEBODY IS SLEEPING OUTSIDE". LongPlaytest used
     * to ask whether households outnumbered homes, which was the right question
     * while a home was a home - and stopped being one on 2026-09-07, when homes
     * grew sizes. A city can have five hundred spare studios and still not
     * house a family, and it can equally have one household more than it has
     * doors and place every one of them, because five singles went into one
     * flatshare. Counting doors answers neither. This does.
     */
    private double stillUnplaced;
    public double getStillUnplaced() { return stillUnplaced; }

    /**
     * Records what the FINAL match left over, after both valves have run.
     *
     * The valves change the household shapes - five singles become one
     * flatshare - so the match has to be run again afterwards, and it is that
     * second answer that says whether anybody is actually without a home.
     * Doubling up needs no door of its own, so it absorbs whatever is left.
     */
    public void noteUnplaced(double left) {
        /*
         * THE SCALAR IS CLEARED WITH THE THREE ARRAYS (2026-09-15), and used
         * not to be. That asymmetry was a real bug hiding behind a zero.
         *
         * This method ADDS to doubledUp. On the live path that is harmless,
         * because squeezeUnplaced() has just zeroed it - the sequence is
         * house, squeeze, house, note. The LOAD path deliberately runs only
         * one pass, house then note, on a matrix that came out of the save
         * already squeezed, and never zeroes anything: so it added a second
         * helping of doubling on top of the figure it had just restored.
         *
         * It was invisible for as long as that second pass absorbed nobody.
         * The households came back already crowded, `left` was zero, and zero
         * added to the restored value is the restored value. Splitting the
         * senior band at 85 gave the same people more households - the
         * over-85s couple at 25% where the seniors couple at 55% - which made
         * `left` non-zero on the reload pass and turned a latent bug into a
         * reloaded city with twice the crowding it was saved with. Caught by
         * SaveFileCheck, which compares a played city against a reloaded one
         * and is the only thing that could have caught it.
         *
         * Clearing here is safe on both paths: reset-then-add and
         * add-to-zero are the same arithmetic, and nothing between
         * squeezeUnplaced() and here writes the field.
         */
        doubledUp = 0;
        java.util.Arrays.fill(unhousedByShape, 0);
        java.util.Arrays.fill(seekersDoubled, 0);
        java.util.Arrays.fill(seekersUnhoused, 0);

        /*
         * THE SEEKERS FIRST, EACH WITH ITS OWN KIND: two to a door, up to half
         * the group - the families' ceiling - and whoever is past that has no
         * door. What they were is taken off what the matrix has to absorb.
         */
        double seekersLeft = 0, seekersStill = 0;
        for (int g = 0; g < SEEKERS; g++) {
            double unplacedPeople = seekersUnplaced[g];
            if (unplacedPeople <= 0) continue;
            seekersLeft += seekersUnplacedHomes[g];
            double ceiling = seekers[g] / 2;
            double absorbed = Math.min(unplacedPeople, ceiling);
            seekersDoubled[g] = absorbed;
            seekersUnhoused[g] = Math.max(0, unplacedPeople - absorbed);
            seekersStill += seekersUnhoused[g];
        }
        left = Math.max(0, left - seekersLeft);
        // ...the seekers' part of the same passes taken off their whole: their rounding is no family (OE1).
        if (left <= packingRounding(left + seekersLeft)) left = 0;

        if (left <= 0) { stillUnplaced = seekersStill; return; }

        /*
         * DOUBLING UP NEEDS NO DOOR OF ITS OWN, which is what makes it the last
         * resort: a household with nowhere moves in with one that has
         * somewhere. So whatever the final match could not place is absorbed
         * here, up to the same half-the-city ceiling squeeze() has always used,
         * and only what is past THAT is somebody sleeping outside.
         *
         * This matters more since homes got sizes. A city can have five hundred
         * spare studios and a queue of families, and the families are not
         * homeless - they are crammed in with each other, which is a different
         * and much commoner failure, and the one the player fixes by building
         * the right building rather than more buildings.
         */
        /*
         * Half the households, PLUS ONE for rounding.
         *
         * The pyramid holds fractions of people and the homes are integers, so
         * a city sitting exactly on its crowding floor - every home doubled,
         * which is where migration damping parks it - comes out a tenth of a
         * household over the ceiling and reads as somebody sleeping outside.
         * Measured at 509.261 against a ceiling of 509.131 in a city of 1,018
         * households. The allowance is the same one LongPlaytest's own audit
         * already made for the same reason; it belongs here, where the number
         * is decided, rather than in the harness reading it.
         */
        double ceiling = totalHouseholds() / 2 + 1;
        double room = Math.max(0, ceiling - doubledUp);
        double absorbed = Math.min(left, room);
        doubledUp += absorbed;
        double matrixStill = Math.max(0, left - absorbed);
        stillUnplaced = matrixStill + seekersStill;

        // Who has no door, by shape, pro rata over what the last match left.
        double unplacedTotal = 0;
        for (double v : unplacedByShape) unplacedTotal += v;
        if (matrixStill > 0 && unplacedTotal > 0) {
            for (int s = 0; s < unhousedByShape.length; s++) {
                unhousedByShape[s] = matrixStill * unplacedByShape[s] / unplacedTotal;
            }
        }
    }

    /* =====================================================================
       THE ROOM THE PLACEMENT HAS LEFT (0.7.17)

       Jerus: "Each month's arrivals are capped at the households the city
       can actually place, instead of stopping completely whenever one
       household went unhoused. Doubled-up households count as crowding."

       Migration used to ask this class one yes-or-no question - was anybody
       left with nowhere last month? - and stopped arrivals dead on a yes.
       In Jerus's year-149 city that made a relay: the month the last
       household was placed, 30,000 people arrived at once, could not be
       placed, and the wall shut again for nine to twenty-three months. It
       asks for a figure now, and the figure is the placement's own: the
       match run again, touching nothing, on the households this class holds
       against the doors standing today - which counts the doors finished
       since the month's placement and is the same answer on a reloaded city,
       because both are saved.

         free doors   the doors of each size nobody would be behind, split
                      into the two the studio rule cares about - a door a
                      child may enter, and a studio, which takes a
                      household with no dependant and nobody else;
         doubling     what the families' valve still has: its ceiling (half
                      the households, and one for rounding - noteUnplaced())
                      less the households the match leaves to it;
         with a door  the households, and the seekers as doors count them,
                      that have a door of their own - the crowding
                      migration's damper reads.

       And the arrivals' mix, because the doors have sizes: arrivals are the
       pyramid in miniature (PopulationCohorts.migrate() adds to every band
       in proportion), and this month they are formed into the family matrix
       by the same builder - they look for work next month - so they come as
       the matrix's households do: this share with a dependant, this many
       people to a household, the orphans the builder leaves counted in with
       the people.
       ===================================================================== */

    /** What the placement could still take, and the arithmetic it was struck from. */
    public static final class Room {
        /** Doors of size three and up, and studios, that nobody would be behind. */
        public final double familyDoorsFree, studiosFree;
        /** Households the families' doubling valve could still take. */
        public final double doublingRoom;
        /** Households that want a door (householdsSeekingDoors()), and those that would have one of their own. */
        public final double seeking, withADoor;
        /** The arrivals' mix: the share of their households with a dependant, and people to a household. */
        public final double withDependants, peoplePerHousehold;

        Room(double familyDoorsFree, double studiosFree, double doublingRoom, double seeking,
             double withADoor, double withDependants, double peoplePerHousehold) {
            this.familyDoorsFree = familyDoorsFree;
            this.studiosFree = studiosFree;
            this.doublingRoom = doublingRoom;
            this.seeking = seeking;
            this.withADoor = withADoor;
            this.withDependants = withDependants;
            this.peoplePerHousehold = peoplePerHousehold;
        }

        /**
         * Households of the arrivals' mix the placement could still take.
         * A household with a dependant needs a family door or the valve; one
         * without takes a studio, a family door or the valve. Filling in
         * that order, k households fit exactly when both
         *
         *     k            <= family doors + studios + doubling room
         *     share x k    <= family doors + doubling room
         *
         * hold (the first is every door and the valve; the second is the
         * households a studio refuses), so the room is the smaller of the
         * two bounds.
         */
        public double households() {
            double all = familyDoorsFree + studiosFree + doublingRoom;
            double families = withDependants > 0 ? (familyDoorsFree + doublingRoom) / withDependants
                    : Double.MAX_VALUE;
            return Math.max(0, Math.min(all, families));
        }

        /** ...and as people, at the arrivals' own people to a household. */
        public double people() {
            return households() * peoplePerHousehold;
        }
    }

    /**
     * The room the placement has left against a door census, asked of the
     * match rather than worked out from totals (see the banner above).
     * Touches nothing. Null before the model has any households, or with no
     * census to match against.
     */
    private java.util.function.Function<Room,Room> typedRoom;
    /** Derived city context; bare fixtures keep the size-only projection. No prices or assignments are struck here. */
    public void setTypedRoom(java.util.function.Function<Room,Room> projection){typedRoom=projection;}
    public Room roomLeft(long[] homesBySize) {
        double households = totalHouseholds();
        if (homesBySize == null || homesBySize.length < 2 || households <= 0) return null;

        double[] free = new double[homesBySize.length];
        double[] left = match(homesBySize, free, false);
        double studios = 0, familyDoors = 0;
        for (int s = 1; s < free.length; s++) {
            if (s <= STUDIO_MAX_SIZE) studios += free[s];
            else familyDoors += free[s];
        }

        double ceiling = households / 2 + 1;
        double doubling = Math.max(0, ceiling - left[1]);
        double seeking = householdsSeekingDoors();

        double withChild = 0, people = 0;
        for (FamilyStructure shape : FamilyStructure.values()) {
            double n = totalOf(shape);
            if (shape.dependants() > 0) withChild += n;
            people += n * shape.size();
        }
        people += getOrphansTotal();

        Room legacy=new Room(familyDoors, studios, doubling, seeking, Math.max(0, seeking - left[0]),
                withChild / households, people / households);
        Room actual=typedRoom==null?null:typedRoom.apply(legacy);
        return actual==null?legacy:actual;
    }

    /* =====================================================================
       AND WHEN THEY CANNOT AFFORD ONE

       squeeze() forms flatshares because the city has run out of front doors.
       This forms them because a wage has run out of rent, which is the commoner
       reason and the one the model had no answer to at all: before this, an
       unskilled single adult who could not cover a home and a basket went on
       not covering them, month after month, until the credit ran out and they
       started going hungry. In life they get a flatmate.

       A LEVEL, NOT A RATE. rebuild() wipes every household each month, so
       nothing here can accumulate: the share of a tier's singles who are
       sharing has to be a function of how badly that tier is priced out, every
       month, from scratch. A tier a fifth short of a home puts a fifth of its
       singles in flatshares; one that cannot cover any of it puts nearly all of
       them there.

       Kept apart from the shortage valve deliberately. `getSharedHouseholds()`
       was the housing shortage expressed as a behaviour, and mixing a second
       cause into the same number would have destroyed the one reading it had.
       getPricedOutShares() is the poverty half, counted separately.
       ===================================================================== */

    /** Not everybody doubles up, however dear the rent. Somebody always holds out. */
    public static final double MAX_SHARING = .85;

    private double pricedOutShares;

    /** Flatshares formed because a wage could not cover a home, not because there was none. */
    public double getPricedOutShares() { return pricedOutShares; }

    /**
     * @param pressure per tier, 0-1, from HouseholdAccounts.livingAlonePressure()
     */
    public void shareByAffordability(double[] pressure) {
        pricedOutShares = 0;
        if (pressure == null || pressure.length != PayTier.values().length) return;

        int singles = FamilyStructure.SINGLE_ADULT.ordinal();
        int shared  = FamilyStructure.SHARED_ADULTS.ordinal();

        for (PayTier tier : PayTier.values()) {
            int t = tier.ordinal();
            double share = Math.max(0, Math.min(MAX_SHARING, pressure[t]));
            if (share <= 0) continue;

            double alone = households[singles][t];
            if (alone <= 0) continue;

            // Five to a home, so five singles become one household.
            double moving = alone * share;
            shareSingles(t, moving);
            pricedOutShares += moving / 5;
        }
    }

    /** Five singles at a tier into one flatshare, the young among them in the share they hold of the tier's singles, so each stage's flatshares are its own singles' (HS2). */
    private void shareSingles(int t, double moving) {
        int singles = FamilyStructure.SINGLE_ADULT.ordinal();
        int shared  = FamilyStructure.SHARED_ADULTS.ordinal();
        double alone = households[singles][t];
        double y = alone > 0 ? young[singles][t] * Math.max(0, Math.min(1, moving / alone)) : 0;
        households[singles][t] -= moving;
        households[shared][t]  += moving / 5;
        young[singles][t] -= y;
        young[shared][t]  += y / 5;
    }

    /**
     * The seekers' own affordability valve: the share of each group living
     * alone who share five to a home rather than go short. The same level,
     * the same ceiling, as shareByAffordability() - and with their own kind.
     *
     * @param pressure by Seeker, 0-1: how badly one of them cannot afford a
     *                 door and a basket on what they live on
     */
    public void shareSeekersByAffordability(double[] pressure) {
        if (pressure == null || pressure.length != SEEKERS) return;
        for (int g = 0; g < SEEKERS; g++) {
            double share = Math.max(0, Math.min(MAX_SHARING, pressure[g]));
            double housed = Math.max(0, seekers[g] - seekersUnhoused[g] - seekersDoubled[g]);
            seekersSharing[g] = Math.max(Math.min(seekersSharing[g], housed), housed * share);
        }
    }

    /**
     * What share of a retired band lives as a couple rather than alone.
     *
     * FEWER AT EIGHTY-FIVE THAN AT SEVENTY, and by a lot: the odds that both of
     * a couple are still alive fall away exactly as this band's mortality says
     * they do, which is why a majority of the over-85s live alone or in care
     * and a majority of the newly retired do not. 55% coupled was the single
     * band's figure and it stays with the seniors; the elders get 25%, which is
     * the same shape the census shows without pretending to be a measurement of
     * it. A dial to turn if the household screen looks wrong.
     */
    private static final double COUPLED_SENIORS = .55;
    private static final double COUPLED_ELDERS  = .25;

    /**
     * One retired band into its own two shapes.
     *
     * KEPT FIRST, when there is a record: last month's couples and singles, less
     * the share that re-forms, as far as there are people of that band left for
     * them. A death leaves too few, and both shrink by the shortfall; the
     * survivors go back with everybody else who is left over.
     */
    private void placeRetired(AgeBand band, FamilyStructure coupleShape,
                              FamilyStructure aloneShape, double people,
                              boolean keep, double coupledShare) {
        double keptCouples = 0, keptAlone = 0;
        if (keep) {
            double hadCouples = formed[coupleShape.ordinal()][0];
            double hadAlone   = formed[aloneShape.ordinal()][0];
            keptCouples = hadCouples * (1 - REFORMING_EACH_MONTH);
            keptAlone   = hadAlone * (1 - REFORMING_EACH_MONTH);
            double need = 2 * keptCouples + keptAlone;
            double fits = need > people && need > 0 ? Math.max(0, people) / need : 1;
            lastReformed += (hadCouples + hadAlone) * REFORMING_EACH_MONTH;
            lastNoLongerFit += (keptCouples + keptAlone) * (1 - fits);
            keptCouples *= fits;
            keptAlone *= fits;
            lastKept += keptCouples + keptAlone;
        }
        double left = Math.max(0, people - 2 * keptCouples - keptAlone);
        double couples = left * coupledShare / 2;
        double singles = left - couples * 2;
        lastNew += couples + Math.max(0, singles);
        households[coupleShape.ordinal()][0] = keptCouples + couples;
        households[aloneShape.ordinal()][0]  = keptAlone + Math.max(0, singles);
    }

    /** How many of this shape the remaining people could fill. */
    private static double capacityFor(FamilyStructure shape, double[] remaining) {
        double limit = Double.MAX_VALUE;
        for (AgeBand b : AgeBand.values()) {
            if (b.isRetirementAge()) continue;
            int need = shape.membersOf(b);
            if (need <= 0) continue;
            limit = Math.min(limit, remaining[b.ordinal()] / need);
        }
        return limit == Double.MAX_VALUE ? 0 : Math.max(0, limit);
    }

    /** Commits a number of households of one shape, split across the tiers, to one stage's matrix. */
    private static void place(FamilyStructure shape, double count,
                              double[] tierShare, double[] remaining, double[][] m) {

        if (count <= 0) return;

        for (PayTier tier : PayTier.values()) {
            m[shape.ordinal()][tier.ordinal()] += count * tierShare[tier.ordinal()];
        }

        for (AgeBand b : AgeBand.values()) {
            if (b.isRetirementAge()) continue;
            remaining[b.ordinal()] -= count * shape.membersOf(b);
        }
    }

    /**
     * Working-age shapes, most dependants first, then most adults.
     *
     * Sorted rather than relying on the enum's declaration order, because the
     * order IS the model - see the class comment - and leaving it implicit in
     * how somebody happened to type the enum is exactly the kind of thing that
     * changes behaviour when a new shape is added in the middle.
     */
    private static FamilyStructure[] byDependantsDescending() {
        FamilyStructure[] all = FamilyStructure.values().clone();
        java.util.Arrays.sort(all, (x, y) -> {
            int byDeps = Integer.compare(y.dependants(), x.dependants());
            return byDeps != 0 ? byDeps : Integer.compare(y.earners(), x.earners());
        });
        return all;
    }

    /**
     * The shapes rebuild() may actually form, in the order it forms them.
     *
     * Two are excluded, for different reasons:
     *
     *   - SENIOR_ALONE and SENIOR_COUPLE are placed by hand in step one, out of
     *     a band nothing else draws from.
     *   - SHARED_ADULTS is never formed by choice. Single adults prefer to live
     *     alone; a flatshare only appears in squeeze(), when there are not enough
     *     homes, which is what makes its existence a signal rather than a shape.
     *
     * Returned as a list rather than filtered inside the loop because the LAST
     * entry is now load-bearing - it is the shape that takes the remainder - and
     * "last after the skips" is not something a loop with continues can say.
     */
    private static FamilyStructure[] formableShapes() {
        return formableShapes(AdultStage.ESTABLISHED);
    }

    /** ...the shapes one adult stage forms, in the same order (HS2): the young form none with a teen and no two-child family, and SINGLE_ADULT stays last in both. */
    private static FamilyStructure[] formableShapes(AdultStage stage) {
        java.util.List<FamilyStructure> out = new java.util.ArrayList<>();
        for (FamilyStructure shape : byDependantsDescending()) {
            if (shape.isRetired()) continue;
            if (shape == FamilyStructure.SHARED_ADULTS) continue;
            if (!stage.forms(shape)) continue;
            out.add(shape);
        }
        return out.toArray(new FamilyStructure[0]);
    }

    /* ----------------------------- saving ----------------------------- */

    /**
     * The shapes a save written before the names travelled must be read with.
     *
     * A LITERAL LIST, for the same reason PopulationCohorts.LEGACY_BANDS is one:
     * it describes a file already on somebody's disk, so it must not move when
     * this enum moves. The matrix is shapes by tiers and everything else in the
     * array sits behind it, so one extra shape shifts twelve slots and the whole
     * save is refused - the city comes back with no households at all.
     */
    public static final String[] LEGACY_SHAPES = {
        "SENIOR_ALONE", "SENIOR_COUPLE", "SINGLE_ADULT", "COUPLE", "SINGLE_PARENT",
        "COUPLE_BABY", "COUPLE_CHILD", "COUPLE_TEEN", "COUPLE_BABY_CHILD",
        "COUPLE_CHILD_TEEN", "COUPLE_TWO_CHILDREN", "LARGE_FAMILY", "SHARED_ADULTS"
    };

    /** The shape names this build would write beside the matrix. */
    public static String[] saveShapes() {
        FamilyStructure[] all = FamilyStructure.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].name();
        return names;
    }

    /** The shape of that name, or null if this build has no such shape. */
    private static FamilyStructure shapeNamed(String name) {
        if (name == null) return null;
        for (FamilyStructure s : FamilyStructure.values()) if (s.name().equals(name)) return s;
        return null;
    }

    /** What the people outside the families add to the save: see toSaveArray(). */
    private static final int OUTSIDE_SLOTS = outsideSlots(AgeBand.values().length);

    /**
     * The same block measured against a SAVE's band count, not this build's.
     *
     * The orphans sit in the middle of this array with the seekers and the
     * unhoused-by-shape behind them, so one extra band moves every offset
     * after it. Before 2026-09-15 the accepted lengths were all derived from
     * AgeBand.values().length, which means the day a sixth band is added every
     * save on disk is one slot short of all five accepted lengths - and
     * restore() returns at the guard having restored NOTHING: not the orphans,
     * not the household matrix, not the formed-household memory. No exception
     * and no notice, just a city that came back wrong.
     *
     * It fails safe rather than misreading, because no two accepted lengths
     * collide. It still fails silently, which is enough.
     */
    private static int outsideSlots(int bands) {
        return outsideSlots(bands, FamilyStructure.values().length);
    }

    private static int outsideSlots(int bands, int shapes) {
        return 1 + bands + 4 * Seeker.values().length + shapes;
    }

    /** The formed-household memory, measured against a SAVE's shape count. */
    private static int memorySlots(int shapes) {
        return shapes * PayTier.values().length + 1 + 4;
    }

    /**
     * The children who went out of work with their parent, appended 2026-09-15
     * as a TAIL rather than widened into the outside block.
     *
     * Everything in the outside block sits in front of the seekers and the
     * memory, so growing it moves every offset behind it and every save on disk
     * is read at the wrong place. Appending costs one comparison in the guard
     * and nothing else: an older file is simply short, and the fields it does
     * not carry start at zero. A band added still moves this, which is why it
     * is measured against the SAVE's band count like everything else here.
     */
    private static int kinSlots(int bands) {
        return 1 + bands;
    }

    private static final int KIN_SLOTS = kinSlots(AgeBand.values().length);

    /**
     * Slots a save carries before the formed-household memory.
     *
     * For the harness that truncates one, and it exists because the harness
     * used to work the boundary out by SUBTRACTING the memory block from
     * today's total length - which is right until the array grows a tail, and
     * then silently produces a length no reader accepts. The layout is this
     * class's business; asking it is cheaper than re-deriving it correctly in
     * two places.
     */
    public static int slotsBeforeMemory() {
        return FamilyStructure.values().length * PayTier.values().length + 5 + OUTSIDE_SLOTS;
    }

    /** ...and what the households remember: the formed matrix, whether there is one, the month's four counts. */
    private static final int MEMORY_SLOTS =
            FamilyStructure.values().length * PayTier.values().length + 1 + 4;

    /**
     * Flattened row by row.
     *
     * Rebuilt from scratch every month from the pyramid and the jobs, so strictly
     * this is derived state and need not be saved at all. It is saved anyway for
     * one reason: a reloaded city should look identical to the one that was
     * saved on the very first frame, not after the next tick has run. This
     * codebase has been caught by that gap before - a reloaded save took several
     * months to settle back to its real numbers.
     */
    public double[] toSaveArray() {
        double[] out = new double[households.length * PayTier.values().length + 5 + OUTSIDE_SLOTS
                + MEMORY_SLOTS + KIN_SLOTS + STAGE_SLOTS + ALONE_SLOTS];
        int i = 0;
        for (double[] row : households) {
            for (double v : row) out[i++] = v;
        }
        out[i++] = unhoused;
        out[i++] = doubledUp;
        /*
         * The two placement counters, appended 2026-09-09. They are what
         * separates "this city has no doors" from "this city built the wrong
         * shape of door", and nothing could tell the difference on a freshly
         * loaded save because both came back as zero. refusedByStudio in
         * particular is the whole answer to why a city can hold fifteen
         * thousand empty flats and ten thousand doubled-up families at once.
         */
        out[i++] = crowdedHouseholds;
        out[i++] = refusedByStudio;
        /*
         * ...and the residual, appended 2026-09-10, because it stopped being a
         * report and became an input.
         *
         * stillUnplaced is what BOTH VALVES failed to place, which is a
         * two-pass figure: match by size, run the valves on what would not go,
         * match again. The load path deliberately runs ONE pass on the
         * already-squeezed matrix, and for as long as nothing read the number
         * back that was fine - it is a screen figure and the two passes agree
         * to within a household.
         *
         * Since Migration.crowdingFactor() asks it whether the city is full,
         * "to within a household" is a live city and a reloaded one taking
         * different numbers of arrivals, and SaveFileCheck measured it: $5.26
         * apart after a single month. A flow cannot be reconstructed from the
         * state a month ended in - eighth sighting - so it is carried.
         */
        out[i++] = stillUnplaced;
        /*
         * ...AND THE PEOPLE OUTSIDE THE FAMILIES, appended 2026-09-11. Derived
         * every month like the matrix, and carried for the matrix's reason:
         * the first frame of a reloaded city shows the orphans and the
         * seekers the save was struck against, and the seekers' door shares
         * are what the next month's rent is split by.
         */
        out[i++] = outsideAdults;
        for (double v : orphans) out[i++] = v;
        for (int g = 0; g < SEEKERS; g++) {
            out[i++] = seekers[g];
            out[i++] = seekersSharing[g];
            out[i++] = seekersDoubled[g];
            out[i++] = seekersUnhoused[g];
        }
        for (double v : unhousedByShape) out[i++] = v;
        /*
         * ...AND WHAT THE HOUSEHOLDS REMEMBER, appended 2026-09-11. Not
         * derived: last month's formed households are the reference the next
         * rebuild keeps from, and a city that forgot them on a load would be
         * rebuilt from nothing the month after.
         */
        for (double[] cells : formed) for (double v : cells) out[i++] = v;
        out[i++] = haveFormed ? 1 : 0;
        out[i++] = lastKept;
        out[i++] = lastReformed;
        out[i++] = lastNoLongerFit;
        out[i++] = lastNew;
        /*
         * ...AND THE CHILDREN WHO LEFT WORK WITH THEIR PARENT, appended
         * 2026-09-15. Derived every month like the orphans beside them, and
         * carried for the same reason: the first frame of a reloaded city is
         * read before any rebuild has run, and a frame where these children
         * are not in the outside households is a frame where they are missing
         * from the city's own count of its children.
         */
        out[i++] = atHomeAdults;
        for (double v : outsideDependants) out[i++] = v;
        /*
         * ...AND THE YOUNG PART OF BOTH MATRICES, appended by HS2 (SAVE_FORMAT
         * 58): the households of the young and last month's record of them,
         * shapes by tiers each. The established are the matrices less them.
         */
        for (double[] cells : young) for (double v : cells) out[i++] = v;
        for (double[] cells : formedYoung) for (double v : cells) out[i++] = v;
        /*
         * ...AND THE OUT OF WORK'S OWN HOUSEHOLDS, appended by HF1 (SAVE_FORMAT 68): the housed out of
         * work the families were built with, those of them alone, and their children by band. Derived
         * every month, and carried for the kin slots' reason: the first frame of a reloaded city, and the
         * census taken before any rebuild, read the out-of-work cells and their children by them.
         */
        out[i++] = housedOutOfWorkIn;
        out[i++] = aloneOutOfWork;
        for (double v : aloneDependants) out[i++] = v;
        return out;
    }

    /** ...and the young part of the matrix and of the record (HS2): shapes by tiers, twice. */
    private static final int STAGE_SLOTS = 2 * FamilyStructure.values().length * PayTier.values().length;

    /** The out of work's own households (HF1), at a save's own band count: the housed, the alone, their children by band. */
    static int aloneSlots(int bands) {
        return 2 + bands;
    }

    private static final int ALONE_SLOTS = aloneSlots(AgeBand.values().length);

    /** The stages' block, at a save's own shape count. */
    static int stageSlots(int shapes) {
        return 2 * shapes * PayTier.values().length;
    }

    /**
     * Puts the households back.
     *
     * SEVEN LENGTHS ACCEPTED, deliberately. The array has grown six times, and
     * refusing every older save whole would have thrown away the entire
     * household mix of every city written before each of those dates to gain
     * the counters those cities never had. A short array restores what it
     * carries and leaves the rest at zero, which is exactly the state those
     * saves loaded in anyway. Anything that is none of the seven is still
     * refused whole. (Since HS2 the save floor is format 58, so a save the
     * game opens is always the longest; the shorter lengths stay for the
     * tools that read an old file, and cost nothing.)
     *
     * Shortest first, each one the length before it plus a block, and every
     * width measured against the SAVE's own band and shape counts:
     *
     *   shapes x tiers + 2        the household matrix, the unhoused and the
     *                             doubled-up
     *   + 2                       ...and the two placement counters, the
     *                             crowded and the refused by studio (2026-09-09)
     *   + 3                       ...and the unplaced residual (2026-09-10)
     *   + outsideSlots()          ...and the people outside the families: the
     *                             outside adults, the orphans by band, four
     *                             counts per seeker, the unhoused by shape
     *                             (2026-09-11)
     *   + memorySlots()           ...and what the households remember: the
     *                             formed matrix, whether there is one, the
     *                             month's four counts (2026-09-11)
     *   + kinSlots()              ...and the children who left work with their
     *                             parent: the at-home adults and the dependants
     *                             by band (2026-09-15)
     *   + stageSlots()            ...and the young part of the matrix and of
     *                             the formed memory, shapes by tiers each (HS2,
     *                             2026-11-19)
     *
     * Families saved before the names travelled with them. Read as five bands, thirteen shapes.
     */
    public void restore(double[] saved) {
        restore(null, null, saved);
    }

    public void restore(String[] bands, double[] saved) {
        restore(bands, null, saved);
    }

    /**
     * @param bands  the band names the save was written with, or null for LEGACY_BANDS
     * @param shapes the household shapes it was written with, or null for LEGACY_SHAPES
     *
     * BOTH AXES COME FROM THE SAVE. The matrix is shapes by tiers with the
     * outside block and the formed memory behind it, and the orphans sit inside
     * that block with the seekers behind THEM - so a band added or a shape added
     * moves every offset after it. Taking either width from this build is the
     * bug that would have thrown away every household in every save.
     */
    public void restore(String[] bands, String[] shapes, double[] saved) {
        String[] bandNames = (bands == null || bands.length == 0)
                ? PopulationCohorts.LEGACY_BANDS : bands;
        String[] shapeNames = (shapes == null || shapes.length == 0)
                ? LEGACY_SHAPES : shapes;

        final int outside = outsideSlots(bandNames.length, shapeNames.length);
        final int memory  = memorySlots(shapeNames.length);
        final int kin     = kinSlots(bandNames.length);
        final int tiers   = PayTier.values().length;

        int base = shapeNames.length * tiers + 2;
        if (saved == null || (saved.length != base && saved.length != base + 2
                && saved.length != base + 3 && saved.length != base + 3 + outside
                && saved.length != base + 3 + outside + memory
                && saved.length != base + 3 + outside + memory + kin
                && saved.length != base + 3 + outside + memory + kin + stageSlots(shapeNames.length)
                && saved.length != base + 3 + outside + memory + kin + stageSlots(shapeNames.length)
                        + aloneSlots(bandNames.length))) {
            return;   // refused whole, per the standing rule on state arrays
        }
        carriedUnplaced = -1;
        int i = 0;
        for (double[] row : households) java.util.Arrays.fill(row, 0);
        for (double[] row : young) java.util.Arrays.fill(row, 0);
        for (double[] row : formedYoung) java.util.Arrays.fill(row, 0);
        for (int s = 0; s < shapeNames.length; s++) {
            FamilyStructure target = shapeNamed(shapeNames[s]);
            for (int t = 0; t < tiers; t++) {
                double v = saved[i++];
                if (target != null) households[target.ordinal()][t] = v;
            }
        }
        unhoused = saved[i++];
        doubledUp = saved[i++];
        carriedDoubledUp = doubledUp;
        carriedSeekersDoubled = null;
        if (saved.length >= base + 2) {
            crowdedHouseholds = saved[i++];
            refusedByStudio   = saved[i++];
        }
        if (saved.length >= base + 3) {
            carriedUnplaced = Math.max(0, saved[i++]);
        }
        outsideAdults = 0;
        atHomeAdults = 0;
        ownerAdults = 0;
        java.util.Arrays.fill(outsideDependants, 0);
        java.util.Arrays.fill(orphans, 0);
        java.util.Arrays.fill(seekers, 0);
        java.util.Arrays.fill(seekersSharing, 0);
        java.util.Arrays.fill(seekersDoubled, 0);
        java.util.Arrays.fill(seekersUnhoused, 0);
        java.util.Arrays.fill(unhousedByShape, 0);
        for (double[] cells : formed) java.util.Arrays.fill(cells, 0);
        haveFormed = false;
        lastKept = 0; lastReformed = 0; lastNoLongerFit = 0; lastNew = 0;
        lastBackAdults = 0; lastBackChildren = 0; lastBackChildrenHome = 0;
        lastArrivedAdults = 0; lastArrivedChildren = 0; lastArrivedChildrenHome = 0;
        lastAloneAdultsNeeded = 0; lastAloneAdultsLeft = 0; lastAloneAdultsKept = 0; lastAloneAdultsTakingIn = 0; lastAloneLetGo = 0;
        lastTakeInAloneFell = 0; lastTakeInWithChildrenRose = 0; lastTakeInPoolUsed = 0; lastTakeInLeftToBuild = 0;
        housedOutOfWorkIn = 0; aloneOutOfWork = 0;
        java.util.Arrays.fill(aloneDependants, 0);
        lastPoolChildren = 0; lastPoolChildrenHome = 0;
        if (saved.length >= base + 3 + outside) {
            outsideAdults = saved[i++];
            for (int b = 0; b < bandNames.length; b++) {
                double v = saved[i++];
                AgeBand target = bandNamed(bandNames[b]);
                if (target != null) orphans[target.ordinal()] = v;
            }
            for (int g = 0; g < SEEKERS; g++) {
                seekers[g] = saved[i++];
                seekersSharing[g] = saved[i++];
                seekersDoubled[g] = saved[i++];
                seekersUnhoused[g] = saved[i++];
            }
            carriedSeekersDoubled = seekersDoubled.clone();
            for (int s = 0; s < shapeNames.length; s++) {
                double v = saved[i++];
                FamilyStructure target = shapeNamed(shapeNames[s]);
                if (target != null) unhousedByShape[target.ordinal()] = v;
            }
        }
        if (saved.length >= base + 3 + outside + memory) {
            for (int s = 0; s < shapeNames.length; s++) {
                FamilyStructure target = shapeNamed(shapeNames[s]);
                for (int t = 0; t < tiers; t++) {
                    double v = Math.max(0, saved[i++]);
                    if (target != null) formed[target.ordinal()][t] = v;
                }
            }
            haveFormed = saved[i++] > .5;
            lastKept = saved[i++];
            lastReformed = saved[i++];
            lastNoLongerFit = saved[i++];
            lastNew = saved[i++];
        }
        /*
         * ...and the children who went with their parent, BY NAME like the
         * orphans, so a band this build does not have is dropped rather than
         * shifted and a band the file does not have starts empty.
         */
        if (saved.length >= base + 3 + outside + memory + kin) {
            atHomeAdults = Math.max(0, saved[i++]);
            for (int b = 0; b < bandNames.length; b++) {
                double v = saved[i++];
                AgeBand target = bandNamed(bandNames[b]);
                if (target != null) outsideDependants[target.ordinal()] = Math.max(0, v);
            }
        }
        /*
         * ...and the young part of the two matrices (HS2), by name like the
         * matrices, each cell no more than the whole and none in a retired
         * shape. A save without them is all established: the floor refuses
         * any such save from the game (GameVersion's OLDEST_LOADABLE_FORMAT
         * 58), so only a harness's array reads it.
         */
        if (saved.length >= base + 3 + outside + memory + kin + stageSlots(shapeNames.length)) {
            for (int which = 0; which < 2; which++) {
                double[][] into  = which == 0 ? young : formedYoung;
                double[][] whole = which == 0 ? households : formed;
                for (int s = 0; s < shapeNames.length; s++) {
                    FamilyStructure target = shapeNamed(shapeNames[s]);
                    for (int t = 0; t < tiers; t++) {
                        double v = saved[i++];
                        if (target != null && !target.isRetired()) {
                            into[target.ordinal()][t] = Math.max(0, Math.min(whole[target.ordinal()][t], v));
                        }
                    }
                }
            }
        }
        /* ...and the out of work's own households (HF1), the children by name like the kin slots'. */
        if (saved.length >= base + 3 + outside + memory + kin + stageSlots(shapeNames.length) + aloneSlots(bandNames.length)) {
            housedOutOfWorkIn = Math.max(0, saved[i++]);
            aloneOutOfWork = Math.max(0, saved[i++]);
            for (int b = 0; b < bandNames.length; b++) {
                double v = saved[i++];
                AgeBand target = bandNamed(bandNames[b]);
                if (target != null) aloneDependants[target.ordinal()] = Math.max(0, v);
            }
        }
    }

    /** The band of that name, or null if this build has no such band. */
    private static AgeBand bandNamed(String name) {
        if (name == null) return null;
        for (AgeBand b : AgeBand.values()) if (b.name().equals(name)) return b;
        return null;
    }

    /**
     * What the save said was left with nowhere, or -1 on a save from before it
     * was carried. See adoptCarriedUnplaced().
     */
    private double carriedUnplaced = -1;

    /**
     * ...and what it said was crowded. Same argument, same shape, found the
     * same way - see adoptCarriedDoubling().
     */
    private double carriedDoubledUp = -1;
    private double[] carriedSeekersDoubled;

    /**
     * The saved residual wins over the load path's one-pass re-derivation.
     *
     * Game re-runs house() after a restore so rentWeight and the two segment
     * weights are live - that pass has to happen and it sets stillUnplaced as
     * a side effect, from ONE pass where the live figure came from two. This
     * puts the carried figure back over the top of it. A save written before
     * 2026-09-10 carries nothing and keeps the re-derived value, which is the
     * behaviour those saves already had.
     */
    public void adoptCarriedUnplaced() {
        if (carriedUnplaced >= 0) stillUnplaced = carriedUnplaced;
    }

    /**
     * The saved crowding wins over the load path's one-pass re-derivation.
     *
     * EXACTLY THE SAME ARGUMENT AS adoptCarriedUnplaced(), and it should have
     * been written at the same time. The live path houses, runs the valves,
     * and houses AGAIN - the flatshares the valves form change what fits where,
     * so the second pass is the true one. The load path deliberately runs one
     * pass over an already-squeezed matrix, which leaves more households
     * looking unplaced than really are, and noteUnplaced() then crowds them a
     * second time.
     *
     * For a long time that cost nothing: the reloaded pass absorbed nobody and
     * a recomputation that lands on zero is indistinguishable from not
     * recomputing. Splitting the senior band at 85 changed the household count
     * for the same people - the over-85s couple at 25% against the seniors' 55%
     * - and the second helping became real: a city saved with 17.9 crowded
     * households came back with 36.5 and twenty-five crowded seekers it never
     * had. SaveFileCheck is what caught it, by comparing a played city against
     * a reloaded one.
     *
     * So the figure the save carried is put back over the one-pass estimate,
     * both for the families and for the seekers. A save from before either was
     * carried has -1 and keeps whatever the load path derived, which is the
     * behaviour those saves already had.
     */
    public void adoptCarriedDoubling() {
        if (carriedDoubledUp >= 0) doubledUp = carriedDoubledUp;
        if (carriedSeekersDoubled != null
                && carriedSeekersDoubled.length == seekersDoubled.length) {
            System.arraycopy(carriedSeekersDoubled, 0, seekersDoubled, 0, seekersDoubled.length);
        }
    }

    public void reset() {
        for (double[] row : households) java.util.Arrays.fill(row, 0);
        unhoused = 0;
        doubledUp = 0;
        outsideAdults = 0;
        atHomeAdults = 0;
        ownerAdults = 0;
        java.util.Arrays.fill(outsideDependants, 0);
        java.util.Arrays.fill(orphans, 0);
        java.util.Arrays.fill(seekers, 0);
        java.util.Arrays.fill(seekersSharing, 0);
        java.util.Arrays.fill(seekersDoubled, 0);
        java.util.Arrays.fill(seekersUnhoused, 0);
        java.util.Arrays.fill(seekersUnplaced, 0);
        java.util.Arrays.fill(seekersUnplacedHomes, 0);
        java.util.Arrays.fill(unhousedByShape, 0);
        java.util.Arrays.fill(unplacedByShape, 0);
        for (double[] cells : formed) java.util.Arrays.fill(cells, 0);
        for (double[] cells : young) java.util.Arrays.fill(cells, 0);
        for (double[] cells : formedYoung) java.util.Arrays.fill(cells, 0);
        haveFormed = false;
        lastKept = 0; lastReformed = 0; lastNoLongerFit = 0; lastNew = 0;
        lastBackAdults = 0; lastBackChildren = 0; lastBackChildrenHome = 0;
        lastArrivedAdults = 0; lastArrivedChildren = 0; lastArrivedChildrenHome = 0;
        lastAloneAdultsNeeded = 0; lastAloneAdultsLeft = 0; lastAloneAdultsKept = 0; lastAloneAdultsTakingIn = 0; lastAloneLetGo = 0;
        lastTakeInAloneFell = 0; lastTakeInWithChildrenRose = 0; lastTakeInPoolUsed = 0; lastTakeInLeftToBuild = 0;
        aloneOutOfWork = 0; housedOutOfWorkIn = 0;
        java.util.Arrays.fill(aloneDependants, 0);
        lastPoolChildren = 0; lastPoolChildrenHome = 0;
    }
}
