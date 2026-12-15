package ham.citybuildersim;

/**
 * Every household of one shape at one pay tier, as one ledger.
 *
 * ==================== WHY A CLASS AND NOT A ROW ====================
 *
 * Jerus, 2026-09-10: "I need it per household and pay tier type... create an
 * object, being the basic, and then each extends... that way it's a lot easier
 * to sum everything up, or modify across all."
 *
 * Before this the households' money was seven rows - one per pay tier and one
 * for the retired - so an unskilled single adult and an unskilled large family
 * drew on the same savings and owed the same debt, and the screen admitted it by
 * giving every shape in a tier the tier's position. The two households whose
 * money differs most were the same number.
 *
 * This is one CELL of the family matrix with its own books: how many households
 * it holds, what each of them has saved and owes, whether the bank has stopped
 * lending to them, and what last month did to them. Ninety-nine of them - eleven
 * working shapes across six tiers, four retired shapes across the six tiers they
 * retired from (HS1), and the nine outside the families with the owners - and
 * HouseholdBalance is the thing that holds them all, sums them, and strikes them
 * every month.
 *
 * THE BASE CLASS IS THE LEDGER. Everything a household has or owes lives here,
 * so anything that has to be summed across the city, or changed for everybody at
 * once - a new stock, a redenomination, a stock that has to follow people when
 * they change shape - is written once and applies to every cell. The subclasses
 * say only what differs: where the income comes from, and who in the household
 * carries the money.
 *
 * ==================== PER HOUSEHOLD, NOT PER CELL ====================
 *
 * Every money figure here is PER HOUSEHOLD of the cell, in the game's
 * thousands, and the cell's total is that figure times `households`. The reason
 * is the same one HouseholdBalance has always given: a total would be diluted
 * every month the city grew, and a screen would show a city getting poorer for
 * growing. A newcomer arrives with what a household like theirs has.
 *
 * ==================== THE CELL SURVIVES THE REBUILD ====================
 *
 * FamilyModel re-allocates every household from scratch each month - "nobody
 * keeps the family they had last month" - which was the argument for keeping
 * the stocks per tier rather than per cell. It is answered by HouseholdBalance
 * .followThePeople(): when a cell loses households, their money goes into a
 * pool, and the cells that gain draw on it, so a child ageing into a teen moves
 * a family's savings from one cell to the next rather than losing them. Nothing
 * in this class needs to know that; it just carries the position.
 *
 * ==================== ADDING A STOCK ====================
 *
 * A future stock - savings held abroad, a pension pot - is a field here, a
 * line in redenominate(), a slot in HouseholdBalance's cell save array, and
 * an entry in followThePeople()'s list so it moves with the people. Four
 * places, all of them named, none of them in a screen. The shares in the
 * city's companies were the first to go in that way, the same evening.
 */
public abstract class Household {

    /** The row the retired sum into, after the six tiers. Same index as HouseholdAccounts.RETIRED. */
    public static final int RETIRED_ROW = PayTier.values().length;

    /*
     * THE ROWS OUTSIDE THE FAMILY MATRIX (2026-09-11). Jerus: "a new household
     * structure called unemployed... they will have their own cashflow and
     * stuff" - and the students and the orphans with them. Each is a row of
     * its own after the retired, and each is a subclass of this one, so the
     * city can still sum or change every household at once.
     */
    /** The out of work: on EI, off it, and those who have lost their home. */
    public static final int UNEMPLOYED_ROW = RETIRED_ROW + 1;
    /** Full-time students, living on a grant, their savings and a student loan. */
    public static final int STUDENT_ROW = RETIRED_ROW + 2;
    /** Children no family holds, by band. Jerus: "the orphan section". */
    public static final int ORPHAN_ROW = RETIRED_ROW + 3;
    /**
     * Adults serving a sentence (2026-09-11). Jerus: "yes that means another
     * population category, only adults can go to jail." Their money is held
     * in this row's ledger while they are inside. See PrisonerHousehold.
     */
    public static final int PRISON_ROW = RETIRED_ROW + 4;
    /**
     * The owner families (BO1): one two-adult household per company that has
     * listed and not gone broke. Jerus, 2026-11-02, on the households study:
     * business owners are "few in nature and very rich", "one per listed
     * company", "No job, lives of dividends or sells or whatever"; "the others
     * still have shares, they just dont get the initial ownership"; "if sector
     * goes broke he just joins the regular pop pool". See OwnerHousehold.
     */
    public static final int OWNER_ROW = RETIRED_ROW + 5;
    /** Every row: the six tiers, the retired, and the five above. */
    public static final int ROWS = RETIRED_ROW + 6;
    /** Every stock group (stockGroup()): the rows', then the retired by the tier they left, one a tier (HS1), then the young working households by their tier (HS2). */
    public static final int STOCK_GROUPS = ROWS + 2 * PayTier.values().length;
    /** The rows a save from before the prisons carries (pinned: ROWS has moved on). */
    public static final int ROWS_BEFORE_PRISON = RETIRED_ROW + 4;
    /** The rows a save from before the owner families carries. */
    public static final int ROWS_BEFORE_OWNER = RETIRED_ROW + 5;

    /**
     * How long a graduate takes to repay a student loan, in months: nine and
     * a half years, the Canada Student Loan standard term (Alberta Student
     * Aid's repayment page; the six-month grace is not modelled). Interest
     * free by default, as Canada loans have been since April 2023 - and at
     * whatever rate the player sets since 2026-09-21, see THE LOAN'S RATE.
     */
    public static final double STUDENT_LOAN_MONTHS = 114;

    /* =====================================================================
       THE LOAN'S RATE (2026-09-21)

       Jerus: "another slider which is the interest rate for the student
       loans, and idk if real life is like that but have it so that the
       money is withdrawn from the treasury and then later when they pay it
       back it's added back, and you get the interest if there is any."

       The money already went out and came back: a student's shortfall is
       lent by the treasury (StudentHousehold.fundShortfall) and a graduate
       repays a 114th of the balance a month out of wages
       (WorkingHousehold.studentRepayment). What was missing was the
       interest, and it is the Canadian shape: the government carries the
       interest while the student studies, and a GRADUATE is charged it
       during repayment. So a student's balance grows only by what they
       borrow, and a graduate's is charged the month's interest - the
       balance times TaxPolicy.getStudentLoanRate() over twelve - which the
       month's payment covers before a 114th of the balance comes off it.
       Interest is struck and paid in the same month, so the balance itself
       only ever carries principal and declines exactly as it did before the
       rate existed; what the household PAYS is the instalment plus the
       interest, and at a zero rate the arithmetic is bit for bit what it
       was.

       The interest is the treasury's, as its own revenue line
       (NationalAccounts.getStudentLoanInterest()), beside the health and EI
       premiums; the principal keeps arriving through the journal's "Lent to
       students, net of repayments". A prisoner's loan is frozen with the
       rest of their debts: no instalment and no interest while inside -
       PrisonerHousehold says so in its own two overrides. The rate is a
       city-wide policy told to every cell by HouseholdBalance before it
       settles, like the rent share.
       ===================================================================== */

    /** The family shape, or null for a household that is not one: the unemployed, a student, an orphan. */
    protected final FamilyStructure shape;

    /* ------------------------------ the position ------------------------------
     * Per household of the cell, in thousands. STOCKS: carried across months,
     * saved, pooled when households change shape.
     */

    /** What one of these households has in the bank. */
    double savings;

    /** ...and what it owes the bank on its revolving credit. */
    double debt;

    /** Shares of households carrying cards, late, and excluded; lateDebt is part of debt (HC1). */
    double revolving, lateDebt, lateShare, shutOut;
    /** The settled month's minimum principal, emergency bill, and net write-off, per household. */
    double minimumPaid, emergencyBill, cardWrittenOff, minimumDue, depositIncome;
    /** Next census's debt-free departing share, and its remaining cash per original household. */
    double bankruptcyLeaving, bankruptcyCash;

    public double revolving() { return revolving; }
    public double lateDebt() { return lateDebt; }
    public double lateShare() { return lateShare; }
    public double shutOut() { return shutOut; }
    public double minimumPaid() { return minimumPaid; }
    public double minimumDue() { return minimumDue; }
    public double emergencyBill() { return emergencyBill; }
    public double cardWrittenOff() { return cardWrittenOff; }

    /**
     * Harness-only lender input, not a borrower stock: a closed lender offers
     * no card room, even as an exclusion ages. The game leaves this true.
     * Like a fixture census/market, it is not part of a city's saved position.
     */
    transient boolean cardLenderOpenForHarness = true;

    /**
     * The card's cap and minimum under the city's rules (HO4, CreditRules): stamped by HouseholdBalance on each cell before it
     * settles, restrikes or is quoted, as the student loan's rate is. Not a stock and not saved; a fixture that stamps nothing
     * has the defaults the card was built on.
     */
    transient double cardRateCap = Bank.CARD_RATE_CAP, cardMinimum = Bank.CARD_MINIMUM;

    /**
     * What selling card loans does to the cards (LP1), stamped with the cap and the minimum: the share of the bank's new card credit it has sold over the
     * year (its approvals widen by it, Bank.cardAccess()) and the laxity of the card book (the arrears hazard rises by it). Not a stock and not saved;
     * nothing sold is none of either.
     */
    transient double cardSoldShare, cardLaxity;

    /** Available customers after the bank's income/access test, excluding children and prisoners. */
    double cardAccess(double income) {
        return cardLenderOpenForHarness && grownUps() > 0 && !debtFrozen()
                ? Bank.cardAccess(income, tier(), shutOut, cardSoldShare) : 0;
    }

    /** The rate is on holders' own balances, capped at the criminal-rate default. */
    private double cardRate(double base, double income) {
        double months = income > 0 && revolving > 0 ? debt / revolving / income : 0;
        return debtFrozen() ? 0 : Math.min(cardRateCap,
                Math.max(0, base) + Bank.CARD_SPREAD + HouseholdBalance.RISK_SLOPE * months);
    }

    /** Principal part of the fixed minimum, after its interest. */
    double minimumPrincipal() {
        return debtFrozen() ? 0 : Math.min(debt, Math.max(cardMinimum * debt,
                interest + Bank.CARD_MIN_PRINCIPAL * debt) - interest);
    }

    /** The opening balance's next contractual bill; a housing quote changes no settled card flow. */
    double cardMinimumAt(double fundingRate,double income) {
        if(debtFrozen())return 0;
        double owedInterest=debt*cardRate(fundingRate,income)/12;
        return Math.min(debt+owedInterest,Math.max(cardMinimum*debt,owedInterest+Bank.CARD_MIN_PRINCIPAL*debt));
    }

    /** Probability and balance tails move into arrears at an annual hazard. */
    private void cardArrears(double spare) {
        double currentShare = Math.max(0, revolving - lateShare);
        double currentDebt = Math.max(0, debt - lateDebt);
        if (!(currentShare > 0 && currentDebt > 0) || debtFrozen()) return;
        double line = Math.max(0, spare) / Bank.minimumShare(rate, cardMinimum);
        double mean = currentDebt / currentShare;
        double lax = 1 + LoanPackage.LAX_PD * cardLaxity;      // loans the bank passes on go bad more often (Keys et al. 2010)
        lateDebt += currentShare * CellSpread.aboveMean(line, mean, CellSpread.CARD_SIGMA) / 12 * lax;
        lateShare += currentShare * CellSpread.above(line, mean, CellSpread.CARD_SIGMA) / 12 * lax;
    }

    /** Reassert subset bounds after a census pools wallets from different shapes. */
    void boundCards() {
        revolving = Math.min(1, Math.max(0, revolving));
        shutOut = Math.min(1 - revolving, Math.max(0, shutOut));
        lateDebt = Math.min(debt, Math.max(0, lateDebt));
        lateShare = Math.min(revolving, Math.max(0, lateShare));
        if (!(debt > 0)) revolving = lateDebt = lateShare = 0;
    }


    /**
     * Dividends and foreign coupons received since this cell last planned a
     * month. A STOCK between strikes, and saved, which is why it is here and
     * not with the working below.
     *
     * WHAT IT IS FOR. Both of these used to be paid straight into savings and
     * seen by nothing else: creditDividend() did `c.savings += each` and the
     * coupon was rolled abroad. Neither ever touched `disposable`, so neither
     * ever touched afterFixed, so neither ever touched `want` - a household
     * owning half the city ate precisely what its wage bought. Measured over
     * four thousand months, cumulative coupons came to $2,649bn against $584bn
     * of every wage the city ever paid, and none of it was ever spent by
     * anybody. See plan().
     *
     * THE CASH IS ALREADY IN SAVINGS and this does not move it. This is the
     * household KNOWING it has the money, which is the part that was missing.
     */
    double investmentIncome;

    /**
     * ...and the same, smoothed over HouseholdBalance.MEANS_INCOME_MONTHS
     * (0.7.45): what the food assistance means test reads, so a coupon month
     * does not take a household out of assistance and the next month put it
     * back. A position, saved; struck once a month where the voucher is.
     */
    double meansIncome;


    /**
     * THE MOST THIS CELL MAY OWE THIS MONTH ON THE BANK'S CAPITAL (0.7.8),
     * per household: what it owed when the bank's rule was set at the top of
     * the month, grown by the month's limit - infinite while the bank lends
     * freely. Set by HouseholdBalance.setCapitalRule(); not saved, because it
     * is set again before the next month lends anything, and the plan never
     * reads it (a reloaded city plans exactly as the live one did).
     */
    double capitalCeiling = Double.POSITIVE_INFINITY;

    /**
     * What one of these households owes the treasury on student loans. A
     * STOCK on the header's terms: borrowed while studying, carried into a
     * family when they graduate, repaid out of wages there. Principal only:
     * the interest a graduate is charged is paid the month it is struck, see
     * THE LOAN'S RATE.
     */
    double studentDebt;

    /**
     * Shares held in each of the city's companies, per household of the cell,
     * indexed as Equity.COMPANIES. A STOCK like the savings - carried, saved,
     * pooled when households change shape - and the first one added on the
     * terms the class header sets out. Jerus: "each household needs a number
     * of shares owned per company."
     *
     * A count, not money: it does not move in a reform, and what it is worth
     * is the company's book divided by its shares, which Equity keeps.
     */
    final double[] shares = new double[Equity.COMPANIES.length];

    /** What the shares paid this month, per household. Credited to savings. */
    double dividends;

    /** Average acquisition cost in each company, per household (HT1); a split leaves it standing. */
    final double[] basis = new double[Equity.COMPANIES.length];
    /** Net capital losses available against later gains, per household. */
    double lossCarried;
    /** Encumbered subset of shares, and its limited, interest-free unpaid gains tax (HT1). */
    final double[] taxShares = new double[Equity.COMPANIES.length];
    final double[] taxClaim = new double[Equity.COMPANIES.length];
    /** Gains taxed in the current month, eligible for a same-month loss refund. Saved, not a stock. */
    double taxedGains;

    /**
     * DOLLARS held abroad by one of these households: the world's paper,
     * bought with savings past the cushion when the world pays more than the
     * bank, sold when the bank pays more or the household needs the money. A
     * STOCK, on the class header's terms - and the second added on them. The
     * same rule the sectors follow (OutwardInvestment), for the same reason:
     * the exchange returns the companies' hoard to the people who own them,
     * and a city whose surplus sits in a bank paying nothing appreciates
     * until its exporters are dead. See HouseholdBalance.investAbroad().
     *
     * In dollars, so a reform does not touch it; what it is worth at home is
     * the dollars at the month's rate.
     */
    double abroad;

    /**
     * THE CITY'S OWN PAPER, AT HOME (0.7.1): face held, per household of the
     * cell, in local money - the fourth asset beside the bank balance, the
     * shares and the dollars abroad. Jerus: "yes households should be able to
     * hold." Bought at the settle of an issue when the yield beats what the
     * bank pays savers, sold back to the bank's desk before the shares when
     * the household is short, and a little a month when the spread that
     * brought it in has gone; its coupons and its principal are paid into
     * savings. A STOCK on the class header's terms - carried, saved, and it
     * follows the people. What it is worth is its face at the households'
     * book ratio (HouseholdBalance.getPaperRatio()), one figure a month; the
     * sum over every cell is DebtManager.householdPrincipal() exactly.
     */
    double paper;

    /**
     * CORPORATE BONDS (0.7.12): the face this cell holds, per household of
     * it, in the businesses' bonds, all together - the fifth asset, beside
     * the bank balance, the shares, the dollars abroad and the city's paper.
     * The sum of bondFace, kept with it (recountBonds()).
     *
     * THE CELL'S OWN SINCE ROUND 2 (Jerus: "Each household type trades").
     * Round 1 held the households' bonds as one pool and this was a claim on
     * it; the holding is the cell's now, bond by bond (bondFace), and a
     * coupon, a principal, a default and a sale land on what the cell itself
     * holds. Bought on the order book and at issue out of savings past the
     * cushion when a bond's expected return beats what the bank pays savers
     * (BondMarket, THE PARTICIPANTS); sold in the waterfall after the paper
     * and the dollars abroad and before the shares, when somebody meets the
     * price (settle()). A STOCK on the class header's terms: carried, saved
     * by the cell's name, and it follows the people; a household that leaves
     * holds its bonds from abroad (BondMarket.householdLeft()).
     */
    double bonds;

    /** ...bond by bond: the face per household of the cell, by the bond's id (CorporateBond.id()). Ordered by id, so every walk over it is the same walk: two arrays since OBK1 (BondFaces), a TreeMap before. */
    final BondFaces bondFace = new BondFaces();

    /** The face per household this cell holds of one bond. */
    public double bondFace(int id) { return bondFace.face(id); }

    /**
     * ...set, per household, and the total with it; nothing held is not kept.
     * The total is RECOUNTED, not moved by the difference: a load recounts it
     * from the saved holdings (HouseholdBalance.restoreBondsByCell()), and a
     * total kept by differences parts from that sum in its last bits - which
     * the market's weights read, so a reloaded city would not replay.
     */
    void setBondFace(int id, double perHousehold) {
        putBondFace(id, perHousehold);
        recountBonds();
    }

    /** ...without the total, for a caller that sets many and recounts once (HouseholdBalance's coupons, principal and write-downs): the same sum, not the square of the bonds held. */
    void putBondFace(int id, double perHousehold) {
        if (perHousehold > 0) bondFace.putFace(id, perHousehold); else bondFace.removeFace(id);
    }

    /** The total, from the bonds themselves: after anything that moved many at once. */
    void recountBonds() {
        bonds = bondFace.total();
    }

    /**
     * WHAT KIND OF HOME A POSITION IS (HO1): the recipe it was built from, the dwelling's type, whether its loan is insured, and whether the
     * home is LOST: destroyed, with what was owed on it still owed (REV-HO1's second look, 3). A lost kind holds no home, only the debt of those
     * whose home it was. Ordered by recipe, then dwelling, then insured, the lost last, so every walk over the positions is the same walk.
     */
    public record HomeKey(int recipe, String dwelling, boolean insured, boolean lost) implements Comparable<HomeKey> {
        /** A home that stands. */
        public HomeKey(int recipe, String dwelling, boolean insured) { this(recipe, dwelling, insured, false); }
        /** The same kind of home, destroyed: what is still owed on it. */
        public HomeKey destroyed() { return new HomeKey(recipe, dwelling, insured, true); }
        /** Whether an insurer stands behind what is owed: it does not pay for a home's destruction, so a lost home's debt has none. */
        public boolean covered() { return insured && !lost; }
        @Override public int compareTo(HomeKey o) {
            int c = Integer.compare(recipe, o.recipe);
            if (c != 0) return c;
            if (dwelling == null || o.dwelling == null) {
                if (dwelling != o.dwelling) return dwelling == null ? -1 : 1;
            } else {
                c = dwelling == o.dwelling ? 0 : dwelling.compareTo(o.dwelling);
                if (c != 0) return c;
            }
            c = Boolean.compare(insured, o.insured);
            return c != 0 ? c : Boolean.compare(lost, o.lost);
        }
    }

    /**
     * HOMES OWNED, AS ONE POSITION (HO1): no home and no mortgage has an identity here, only the sums of one kind of
     * home in one cell. In a cell's own ledger every figure is PER HOUSEHOLD of the cell (the class header's rule), so
     * the homes are the share of households owning that kind (the cell's owners() sum these, and are at most 1); the
     * same class holds a TOTAL when a caller carries one (HouseholdBalance.HomeFlow, addHomes()), and says which.
     * `behind` is a count of homes, like `homes`.
     *
     * ITS LOANS ARE BY CONTRACT (HomeContracts): the dollars first lent on each contract of its kind that it still carries. The balance,
     * the rate weight (rate x balance) and the payment are their SUMS: struck from them once a month, when the contracts have moved
     * (restate()), and between two strikes taken in the shares the loans themselves are (a move, a default, a purchase), so that they are
     * the loans' without a pass over every contract for each (AP11); never averaged back into a loan.
     * What a month left unpaid of the principal due is owed beside the contracts (latePrincipal, at the rates it was due at: lateRate)
     * and is in the balance and the rate weight with them.
     */
    public static final class HomePosition {
        /** The fields in the order a walk takes them: the six that describe the homes, then the arrears, then the homes lost. */
        public static final int FIELDS = 13;
        /** Homes owned (a count); what they cost (basis); the mortgage balance; rate x balance; the loans' level payments a month; homes in arrears (a count). */
        public double homes, basis, balance, rateWeight, payment, behind;
        /** The arrears owed on the homes behind: the loan's interest, the common fees, the property tax and the upkeep. */
        public double owedLoan, owedFee, owedTax, owedCost;
        /** ...and the principal that fell due and was not paid, and its rate x balance: in the balance and the rate weight, on no contract's schedule. */
        public double latePrincipal, lateRate;
        /** Households whose home was lost and who still owe on it (a count, like homes: a lost kind's only). */
        public double lost;
        /** The dollars first lent on each contract: `unit` times lent[i] on the contract `from` + i of the kind, null when it carries none. */
        int from;
        double[] lent;
        /** What each of `lent` is times: a share of every loan alike that goes (a move out, a default) is taken of this, with no pass over the contracts (AP11). 1 when there is no list. */
        double unit = 1;
        /** A list cleared, kept to be filled again (clear()). */
        private double[] spare;

        /** Field k of FIELDS, in the order above. */
        public double field(int k) {
            switch (k) {
                case 0: return homes;
                case 1: return basis;
                case 2: return balance;
                case 3: return rateWeight;
                case 4: return payment;
                case 5: return behind;
                case 6: return owedLoan;
                case 7: return owedFee;
                case 8: return owedTax;
                case 9: return owedCost;
                case 10: return latePrincipal;
                case 11: return lateRate;
                case 12: return lost;
                default: throw new IllegalArgumentException("No home field " + k);
            }
        }

        /** Sets field k of FIELDS. */
        public void field(int k, double v) {
            switch (k) {
                case 0: homes = v; break;
                case 1: basis = v; break;
                case 2: balance = v; break;
                case 3: rateWeight = v; break;
                case 4: payment = v; break;
                case 5: behind = v; break;
                case 6: owedLoan = v; break;
                case 7: owedFee = v; break;
                case 8: owedTax = v; break;
                case 9: owedCost = v; break;
                case 10: latePrincipal = v; break;
                case 11: lateRate = v; break;
                case 12: lost = v; break;
                default: throw new IllegalArgumentException("No home field " + k);
            }
        }

        /** Whether field k is of the arrears, which belong to the homes behind. */
        static boolean arrears(int k) { return k >= 6 && k <= 11; }

        /** The households it is a position of: the owners of its homes, or those who still owe on one lost. */
        public double holders() { return homes + lost; }

        /** Everything owed on it: the balance and the arrears. */
        public double owed() { return balance + owedLoan + owedFee + owedTax + owedCost; }

        /** Lends on a contract of its kind: the dollars join what it carries on it, and the sums with them (a dollar lent on a new contract owes a dollar). */
        public void lend(HomeContracts.Contract c, double dollars) {
            if (!(dollars > 0)) return;
            reach(c.id, c.id + 1);
            lent[c.id - from] += dollars / unit;
            balance += dollars * c.owes;
            rateWeight += dollars * c.owes * c.rate;
            payment += dollars * c.pays;
        }

        /** The dollars first lent it carries on a contract. */
        public double lentOn(int id) { return lent == null || id < from || id >= from + lent.length ? 0 : lent[id - from] * unit; }

        /** The contracts it carries a loan on. */
        public int contracts() {
            int n = 0;
            if (lent != null) for (double v : lent) if (v != 0) n++;
            return n;
        }

        /** Makes room for the contracts from `lo` to before `hi`. */
        private void reach(int lo, int hi) {
            if (lent == null) {
                from = lo; unit = 1;
                if (spare != null && spare.length == hi - lo) { lent = spare; java.util.Arrays.fill(lent, 0); }
                else lent = new double[hi - lo];
                spare = null;
                return;
            }
            int a = Math.min(from, lo), b = Math.max(from + lent.length, hi);
            if (a == from && b == from + lent.length) return;
            double[] grown = new double[b - a];
            System.arraycopy(lent, 0, grown, from - a, lent.length);
            from = a; lent = grown;
        }

        /**
         * The sums struck from the loans: what a kind's contracts stand at, over the dollars first lent it carries on each, and the
         * principal overdue with them. A contract repaid is dropped, and a position that carries none keeps no list.
         */
        void restate(HomeContracts contracts, boolean insured) {
            double b = 0, w = 0, p = 0;
            if (lent != null) {
                double[] owes = contracts.owes(insured), weighs = contracts.weighs(insured), pays = contracts.pays(insured);
                int first = contracts.first(insured), lo = Math.max(0, first - from), hi = Math.min(lent.length, first + owes.length - from), at = from - first;
                while (lo < hi && !(lent[lo] > 0 && owes[at + lo] > 0)) lo++;
                while (lo < hi && !(lent[hi - 1] > 0 && owes[at + hi - 1] > 0)) hi--;
                trim(lo, hi);
                if (lent != null && !(unit > 1e-9 && unit < 1e9)) {                     // what a long time of shares taken leaves of it: the list is struck in it
                    for (int i = 0; i < lent.length; i++) lent[i] *= unit;
                    unit = 1;
                }
                if (lent != null) {
                    // four sums side by side, none waiting for another (AP11: every cell's every loan, every month)
                    double[] of = lent;
                    int n = of.length, i = 0, j = from - first;
                    double b1 = 0, b2 = 0, b3 = 0, w1 = 0, w2 = 0, w3 = 0, p1 = 0, p2 = 0, p3 = 0;
                    for (; i + 3 < n; i += 4, j += 4) {
                        double v = of[i], v1 = of[i + 1], v2 = of[i + 2], v3 = of[i + 3];
                        b += v * owes[j]; b1 += v1 * owes[j + 1]; b2 += v2 * owes[j + 2]; b3 += v3 * owes[j + 3];
                        w += v * weighs[j]; w1 += v1 * weighs[j + 1]; w2 += v2 * weighs[j + 2]; w3 += v3 * weighs[j + 3];
                        p += v * pays[j]; p1 += v1 * pays[j + 1]; p2 += v2 * pays[j + 2]; p3 += v3 * pays[j + 3];
                    }
                    b += b1 + (b2 + b3); w += w1 + (w2 + w3); p += p1 + (p2 + p3);
                    for (; i < n; i++, j++) { b += of[i] * owes[j]; w += of[i] * weighs[j]; p += of[i] * pays[j]; }
                    b *= unit; w *= unit; p *= unit;
                }
            }
            balance = b + latePrincipal; rateWeight = w + lateRate; payment = p;
        }

        /** It carries no loan. */
        private void none() { lent = null; from = 0; unit = 1; }

        /** Nothing, its list kept to be filled again: one of the sums a month's moves are worked out in. */
        HomePosition clear() {
            homes = basis = balance = rateWeight = payment = behind = owedLoan = owedFee = owedTax = owedCost = latePrincipal = lateRate = lost = 0;
            if (lent != null) spare = lent;
            none();
            return this;
        }

        /** Keeps the contracts from place lo to before hi: the rest of the list is nothing. */
        private void trim(int lo, int hi) {
            if (lo >= hi) none();
            else if (lo > 0 || hi < lent.length) { lent = java.util.Arrays.copyOfRange(lent, lo, hi); from += lo; }
        }

        /**
         * Takes out the homes behind that default, `g` of them in the share given of the position, with the share `rate` of its arrears;
         * returns what went, its sums alone (its loans are not a cell's any more). The share is of every loan alike, so the sums over the
         * loans go in it too, and no pass over the contracts strikes them again (AP11: every cell has a few homes behind, every month).
         */
        HomePosition takeDefault(double g, double share, double rate, boolean lostKind) {
            HomePosition gone = new HomePosition();
            if (lostKind) gone.lost = g; else gone.homes = g;
            gone.behind = g;
            gone.basis = basis * share;
            gone.owedLoan = owedLoan * rate; gone.owedFee = owedFee * rate; gone.owedTax = owedTax * rate; gone.owedCost = owedCost * rate;
            gone.latePrincipal = latePrincipal * rate; gone.lateRate = lateRate * rate;
            double stay = 1 - share, owes = balance - latePrincipal, bears = rateWeight - lateRate;
            gone.balance = owes * share + gone.latePrincipal; gone.rateWeight = bears * share + gone.lateRate; gone.payment = payment * share;
            homes = Math.max(0, homes - gone.homes); basis = Math.max(0, basis - gone.basis); behind = Math.max(0, behind - gone.behind); lost = Math.max(0, lost - gone.lost);
            owedLoan = Math.max(0, owedLoan - gone.owedLoan); owedFee = Math.max(0, owedFee - gone.owedFee);
            owedTax = Math.max(0, owedTax - gone.owedTax); owedCost = Math.max(0, owedCost - gone.owedCost);
            latePrincipal = Math.max(0, latePrincipal - gone.latePrincipal); lateRate = Math.max(0, lateRate - gone.lateRate);
            balance = Math.max(0, owes * stay) + latePrincipal; rateWeight = Math.max(0, bears * stay) + lateRate; payment = Math.max(0, payment - gone.payment);
            if (lent != null) { if (stay > 0) unit *= stay; else none(); }
            return gone;
        }

        /**
         * The mean, the lowest and the highest of `tilt` (indexed from contracts.first(insured), as the contracts are) over the contracts of the kind it carries loans
         * on that owe, the mean weighed by the dollars first lent on each times what a dollar owes; all 1 where it carries none (LP1).
         */
        double[] tiltOf(HomeContracts contracts, boolean insured, double[] tilt) {
            double weight = 0, sum = 0, low = Double.POSITIVE_INFINITY, high = Double.NEGATIVE_INFINITY;
            if (lent != null) {
                double[] owes = contracts.owes(insured);
                int at = from - contracts.first(insured);
                for (int i = 0; i < lent.length; i++) {
                    int j = at + i;
                    if (j < 0 || j >= owes.length || !(lent[i] > 0)) continue;
                    double w = lent[i] * owes[j], t = j < tilt.length ? tilt[j] : 1;
                    if (!(w > 0)) continue;
                    weight += w; sum += w * t; low = Math.min(low, t); high = Math.max(high, t);
                }
            }
            return weight > 0 ? new double[] {sum / weight, low, high} : new double[] {1, 1, 1};
        }

        /**
         * takeDefault() with a share of each contract's loans of its own (LP1): shares[j] of what it carries on the contract of the kind with id contracts.first(insured) + j
         * (none where the list stops short), the homes behind that default g of them, `rate` of the arrears. What went has the contracts' part of its balance, rate weight and
         * payment summed from the shares taken and its basis at the share of what is owed on them that went; what is left has each loan scaled by what its share leaves and its
         * sums lowered by exactly what went, so that restate() finds no drift.
         */
        HomePosition takeDefaultByContract(double g, double rate, boolean lostKind, HomeContracts contracts, boolean insured, double[] shares) {
            HomePosition gone = new HomePosition();
            if (lostKind) gone.lost = g; else gone.homes = g;
            gone.behind = g;
            gone.owedLoan = owedLoan * rate; gone.owedFee = owedFee * rate; gone.owedTax = owedTax * rate; gone.owedCost = owedCost * rate;
            gone.latePrincipal = latePrincipal * rate; gone.lateRate = lateRate * rate;
            double b = 0, w = 0, p = 0, owed = 0;                                       // what went of the contracts' balance, rate weight and payment, and what is owed on them in all
            boolean kept = false;
            if (lent != null) {
                double[] owes = contracts.owes(insured), weighs = contracts.weighs(insured), pays = contracts.pays(insured);
                int at = from - contracts.first(insured);
                for (int i = 0; i < lent.length; i++) {
                    if (!(lent[i] > 0)) continue;
                    int j = at + i;
                    double v = lent[i] * unit, s = j >= 0 && j < shares.length ? Math.max(0, Math.min(1, shares[j])) : 0;
                    if (j >= 0 && j < owes.length) {
                        owed += v * owes[j];
                        b += v * s * owes[j]; w += v * s * weighs[j]; p += v * s * pays[j];
                    }
                    lent[i] *= 1 - s;
                    kept |= lent[i] > 0;
                }
            }
            gone.basis = owed > 0 ? basis * (b / owed) : 0;
            gone.balance = b + gone.latePrincipal; gone.rateWeight = w + gone.lateRate; gone.payment = p;
            double owes = balance - latePrincipal, bears = rateWeight - lateRate;
            homes = Math.max(0, homes - gone.homes); basis = Math.max(0, basis - gone.basis); behind = Math.max(0, behind - gone.behind); lost = Math.max(0, lost - gone.lost);
            owedLoan = Math.max(0, owedLoan - gone.owedLoan); owedFee = Math.max(0, owedFee - gone.owedFee);
            owedTax = Math.max(0, owedTax - gone.owedTax); owedCost = Math.max(0, owedCost - gone.owedCost);
            latePrincipal = Math.max(0, latePrincipal - gone.latePrincipal); lateRate = Math.max(0, lateRate - gone.lateRate);
            if (kept) { balance = Math.max(0, owes - b) + latePrincipal; rateWeight = Math.max(0, bears - w) + lateRate; payment = Math.max(0, payment - p); }
            else { balance = latePrincipal; rateWeight = lateRate; payment = 0; if (lent != null) none(); }          // every loan went: no rounding of the sums is left of them
            return gone;
        }

        /** This position times f (a share: not less than none) and another times g, in place: what addScaled() of the two into a new one comes to (g 0 or no other: this one alone). */
        HomePosition blend(double f, HomePosition o, double g) {
            homes *= f; basis *= f; balance *= f; rateWeight *= f; payment *= f; behind *= f;
            owedLoan *= f; owedFee *= f; owedTax *= f; owedCost *= f; latePrincipal *= f; lateRate *= f; lost *= f;
            if (lent != null) { if (f > 0) unit *= f; else none(); }
            return o == null ? this : addScaled(o, g);
        }

        /** Rate x principal of the month's payment, over its loans: what the principal it leaves unpaid bears. */
        double principalRate(HomeContracts contracts, boolean insured) {
            double r = 0;
            if (lent != null) {
                double[] repays = contracts.repays(insured);
                int at = from - contracts.first(insured);
                for (int i = Math.max(0, -at), hi = Math.min(lent.length, repays.length - at); i < hi; i++) r += lent[i] * repays[at + i];
            }
            return r * unit;
        }

        public HomePosition copy() { return scaled(1); }

        /** True when every field is zero: a position nobody holds is not kept. */
        public boolean isEmpty() {
            if (homes != 0 || basis != 0 || balance != 0 || rateWeight != 0 || payment != 0 || behind != 0 || owedLoan != 0 || owedFee != 0 || owedTax != 0
                    || owedCost != 0 || latePrincipal != 0 || lateRate != 0 || lost != 0) return false;
            if (lent != null) for (double v : lent) if (v != 0) return false;
            return true;
        }

        /** A new position, every field times f (a per-household position times its households is the total, and back). */
        public HomePosition scaled(double f) { return new HomePosition().addScaled(this, f); }

        /**
         * A new position of what is left once `paid` of its principal is paid, the late principal first (LP1: the bank's advance comes back before the contracts' loans): the contracts' loans, their
         * rate weight and payment are cut in the share of the contracts' part that is paid past the late principal, the late principal and its rate in the share paid of it; the arrears and
         * the homes are scaled with the contracts' loans, for the caller to set.
         */
        HomePosition afterPrincipal(double paid) {
            double late = Math.min(Math.max(0, paid), latePrincipal), contract = balance - latePrincipal, took = Math.min(Math.max(0, contract), Math.max(0, paid) - late);
            double stay = contract > 0 ? (contract - took) / contract : 0, lateStay = latePrincipal > 0 ? (latePrincipal - late) / latePrincipal : 0;
            HomePosition left = scaled(stay);
            left.latePrincipal = latePrincipal * lateStay; left.lateRate = lateRate * lateStay;
            left.balance = Math.max(0, contract) * stay + left.latePrincipal; left.rateWeight = Math.max(0, rateWeight - lateRate) * stay + left.lateRate;
            return left;
        }

        /** This position plus o times f, field by field and contract by contract; this one, for a chain. */
        public HomePosition addScaled(HomePosition o, double f) {
            addSums(o, f);
            if (o.lent != null && f != 0) {
                reach(o.from, o.from + o.lent.length);
                double[] to = lent, of = o.lent;
                int at = o.from - from;
                double by = f * o.unit / unit;
                if (at == 0) for (int i = 0; i < of.length; i++) to[i] += of[i] * by;
                else for (int i = 0; i < of.length; i++) to[at + i] += of[i] * by;
            }
            return this;
        }

        /** ...field by field alone. */
        HomePosition addSums(HomePosition o, double f) {
            homes += o.homes * f; basis += o.basis * f; balance += o.balance * f; rateWeight += o.rateWeight * f; payment += o.payment * f; behind += o.behind * f;
            owedLoan += o.owedLoan * f; owedFee += o.owedFee * f; owedTax += o.owedTax * f; owedCost += o.owedCost * f;
            latePrincipal += o.latePrincipal * f; lateRate += o.lateRate * f; lost += o.lost * f;
            return this;
        }

        /** Every figure in money in the new unit; the homes, the homes behind and the homes lost are counts. */
        void money(double scale) {
            basis *= scale; balance *= scale; rateWeight *= scale; payment *= scale;
            owedLoan *= scale; owedFee *= scale; owedTax *= scale; owedCost *= scale;
            latePrincipal *= scale; lateRate *= scale;
            if (lent != null) for (int i = 0; i < lent.length; i++) lent[i] *= scale;
        }

        /** No part of it less than nothing (a subtraction's residue). */
        HomePosition floor() {
            for (int k = 0; k < FIELDS; k++) if (field(k) < 0) field(k, 0);
            if (lent != null) for (int i = 0; i < lent.length; i++) if (lent[i] < 0) lent[i] = 0;
            return this;
        }
    }

    /**
     * ...the homes this cell's households own, by kind, PER HOUSEHOLD of the cell: a STOCK on the class header's terms,
     * carried, saved by the cell's name (HouseholdBalance.homePositionsForSave()) and moved with the people
     * (HouseholdBalance.moveHomes()). No home is taxed as a security is: the principal residence. A position with
     * nothing in it is not kept.
     */
    final java.util.TreeMap<HomeKey, HomePosition> homes = new java.util.TreeMap<>();

    /** The share of this cell's households that own their home (the homes of every kind, per household): 0 to 1. */
    public double owners() {
        double t = 0;
        for (HomePosition p : homes.values()) t += p.homes;
        return t;
    }

    /** The share of this cell's households whose home was lost and who still owe on it. */
    public double owingOnLost() {
        double t = 0;
        for (HomePosition p : homes.values()) t += p.lost;
        return t;
    }

    /** What they pay a month on it, per household of the cell: the loans' level payments, a debt payment to a lender (TDS). */
    public double lostHomePayment() {
        double t = 0;
        for (java.util.Map.Entry<HomeKey, HomePosition> e : homes.entrySet()) if (e.getKey().lost()) t += e.getValue().payment;
        return t;
    }

    /** The cell's positions, by kind, per household: read only. */
    public java.util.Map<HomeKey, HomePosition> homePositions() { return java.util.Collections.unmodifiableMap(homes); }

    /**
     * CARS THIS HOUSEHOLD OWNS, per household of the cell, 0 to 1 (2026-09-16).
     *
     * A STOCK LIKE THE OTHERS AND NOT LIKE THEM. It sits beside savings, debt,
     * shares and the dollars abroad because it moves the way they move - it
     * follows the people, it is saved, a household that leaves takes it - and
     * it is the first one that is not money. Two consequences, both deliberate:
     * redenominate() does not touch it (a currency reform does not halve a
     * car), and it is counted rather than valued, so nothing reads it as
     * wealth.
     *
     * WHY THE HOUSEHOLDS AND NOT THE CITY. A city-wide fleet would have been
     * one field and would have answered the road question just as well. It
     * would not have answered the one Jerus actually asked - "income decides
     * who can afford one" - because a city-wide count has no income. Here the
     * question is asked of the cell that has the savings, which is the same
     * cell the share offer is made to and for the same reason.
     *
     * ONE PER HOUSEHOLD IS SATURATION. A second car is a real thing and it is
     * not modelled: the number this feeds is commuter road load, a household
     * that owns two cars does not make two commutes, and the day somebody
     * wants garages and school runs the ceiling is one constant.
     */
    double cars;

    /**
     * What this household would spend on luxuries this month, per household.
     * Within-month working: struck by plan(), spent by LuxuryCounter.shop().
     */
    double luxuryWant;

    /**
     * ...and what it would spend eating out, per household. Same shape:
     * struck by plan(), spent by LuxuryCounter.dine().
     */
    double mealWant;

    /**
     * MEALS this household ate out last month, per household.
     *
     * A POSITION, NOT WORKING, AND THAT IS THE AWKWARD PART. It is written by
     * LuxuryCounter.dine(), which runs in the second half of the month, and read
     * by HouseholdBalance.advanceMonth() in the FIRST half of the next one -
     * where it is added to what the household ate before that is compared
     * against the baskets it needs (against subsistence, in money, until
     * 0.7.43). So it crosses a month boundary, which means it has
     * to survive a save, and it is cleared after the read rather than in
     * clearWorking().
     *
     * A MONTH LATE, AND HONEST FOR THE SAME REASON THE DIVIDEND IS: the line
     * it joins is already last month's - `ate` is the baskets the household
     * was handed at last month's sale (`planned * delivered`, the plan the
     * shops sold against, until 0.7.43). Both halves of what a
     * household ate therefore come from the same month, which is the property
     * that actually matters.
     *
     * IN MEALS, NOT IN MONEY. What it is worth as subsistence is the meals
     * times a person-month per meal times what a person-month of food costs,
     * and the price of a meal - which carries the kitchen's margin - has
     * nothing to do with how full anybody is. A reform does not divide it;
     * see redenominate().
     */
    double mealsEaten;

    public double mealsEaten() { return mealsEaten; }

    /* =====================================================================
       WHO CAN AFFORD THE CLINIC (2026-09-19)

       Jerus: "healthcare should be an adjustable price" - and his decision
       for the household that cannot pay it: it goes without care, not
       without food. The tuition trap in Education is the same shape
       (CAN THEY AFFORD IT?), and this deliberately is NOT its linear
       falloff, which would shave coverage off every household at any fee
       and change every city at the default. This is a cliff on the
       household's own solvency:

         A household pays its care bill out of what its plan says it will
         have next month AFTER rent, the other bills and a basket for
         everybody in it - its income, its savings, the city's paper it holds
         (0.7.1), its paper abroad and the credit still open to it, which is
         the waterfall's own order. What fits is paid; what would have to
         come out of the food budget is not, and that share of the
         household's people goes without care.

       So a household that can still cover its bills out of income, savings,
       shares or credit pays the whole fee and is served exactly as it was;
       only a household that has exhausted all of them and would otherwise
       eat less skips care instead, and eats that much more. The share is
       struck against the bill the household WOULD face at full service
       (see HouseholdBalance.setCareBills()) rather than the one it was
       handed, so a household that skipped last month's bill does not read
       an empty bill as a bill it can afford and swing between served and
       starving every other month.

       A POSITION, NOT WORKING, for the same reason mealsEaten is: it is
       struck at the top of the month and read in the middle of it by
       Game.careAffordability(), and again at the next month's top by the
       fee split, so it crosses a save. An old save reads 1: everybody paid,
       which is what that city did.
       ===================================================================== */

    /** Of this household's people, the share who paid for care at the last strike: 1 for all of them. */
    double carePaid = 1;

    /** What one of these households could fund next month: the plan's own figure, kept for the care test. */
    double spendable;

    /* =====================================================================
       GROCERIES AT A PRICE (0.7.43; the project's spec-inflation.md 2.6)

       The grocer used to read `want` - subsistence and most of what was left
       over, in money, divided by the shelf price - so the city "wanted"
       fourteen to seventeen times the baskets it could eat, and no price
       could clear it. A household now asks for what it eats: `need` baskets,
       one a head (baskets()), all of them up to the satiation price and a
       little fewer above it, and never more than `foodMoney` buys
       (HouseholdBalance.groceryDemandOf()). `want` and `planned` stay as the
       discretionary plan the counter, the table and isGoingShort() read;
       they no longer reach the grocer.

       The first three are struck by plan() (the voucher just before it, by
       HouseholdBalance.foodAssistanceFor()); the last four are POSITIONS,
       like mealsEaten: written at the sale, at the bottom of the month, and
       read at the next month's top by the hunger measure and the shop split,
       so they cross a save (HouseholdBalance.toCellSaveArray()).
       ===================================================================== */

    /** Baskets one of these households needs a month: baskets(), struck by plan(). */
    double need;

    /** The money one of these households could put to food at the till: the plan's spendable and its food assistance voucher. Struck by plan(). */
    double foodMoney;

    /** The food assistance voucher one of these households holds this month, in money: HouseholdBalance.foodAssistanceFor(), set before plan(). Nothing when the dial is at 0. */
    double voucher;

    /** Baskets one of these households got at the last sale - a position, read at the next month's top. */
    double groceriesGot;

    /** ...the baskets it asked for at the price the shelf charged, which it would have had at full shelves - the money half of the hunger. */
    double groceriesAsked;

    /** ...the baskets it needed at that sale: `need`, or nothing for a cell too empty to be struck - what the hunger is measured against. */
    double groceriesNeed;

    /** ...and what the treasury paid toward them, per household: the voucher, up to the baskets got at the price. */
    double assistance;

    /**
     * The last sale as one of these households lived it (PH1): its people who
     * went short, its people who would have at full shelves, and its people
     * the sale measured. Struck at the top of the month off the positions
     * above, carried with the people through the census
     * (HouseholdBalance.carryMeal()), counted and cleared there: a month's
     * working, never saved.
     */
    double wentShort, shortAtFullShelves, fedPeople;

    public double need()           { return need; }
    public double foodMoney()      { return foodMoney; }
    public double voucher()        { return voucher; }
    public double groceriesGot()   { return groceriesGot; }
    public double groceriesAsked() { return groceriesAsked; }
    public double groceriesNeed()  { return groceriesNeed; }
    public double assistance()     { return assistance; }

    /** The care bill this household skipped at the last strike, per household - what it ate instead. */
    double careSkipped;

    public double carePaid()    { return carePaid; }
    public double spendable()   { return spendable; }
    public double careSkipped() { return careSkipped; }

    /**
     * Decides how much of its care bill this household pays, after the month
     * is settled and the plan is struck - the rule in the banner above.
     *
     * @param fullBill what one of these households would be billed for care
     *                 at full service, per household
     * @param paidBill what one of them was actually billed this month, per
     *                 household - added back, because the plan's spendable is
     *                 net of it and the question is what is left with no bill
     * @return the share of the bill it can pay, 0 to 1, which is the share of
     *         its people who are served
     */
    double affordCare(double fullBill, double paidBill) {
        careSkipped = 0;
        if (fullBill <= 0) {
            carePaid = 1;
            return 1;
        }
        double room = spendable + Math.max(0, paidBill) - subsistence;
        carePaid = Math.max(0, Math.min(1, room / fullBill));
        careSkipped = (1 - carePaid) * fullBill;
        return carePaid;
    }

    /**
     * ...and the ones this cell sold into the second-hand market this month,
     * in total rather than per household. Within-month working, not a stock:
     * what it is FOR is the statement line that tells a player a family in
     * this cell had to give up the car. See HouseholdBalance.clearUsedCars().
     */
    double carsSold;

    /** This month's, per household, in local money: sent abroad, brought home, and earned there (rolled, not paid home). */
    double sentAbroad, broughtHome, foreignInterest;

    /**
     * Households this cell was last struck for - the multiplier on every
     * per-household figure, and the count the next month's census is compared
     * against to see who moved.
     */
    double households;

    /* --------------------- last month's working, per household ---------------------
     * FLOWS: recomputed every strike. The four the next month reads against
     * (want, planned, interest, subsistence) are saved, for the reasons
     * HouseholdBalance.toSaveArray() gives, and since 0.7.46 afterFixed, a
     * cell slot, because the food assistance's means test reads it between
     * presses (A4: a reload struck it again from the moment of loading); the
     * rest are for the screen.
     */

    /** Take-home this month: wages or pension, after tax and contributions. */
    double disposable;
    double afterFixed;
    double interest;
    double drawn;
    double unfunded;
    double borrowed;
    double repaid;
    double banked;
    double want;
    double planned;
    /**
     * The month's outgoings, per household: its recurring bills (bills()) and its everyday spending - the basket and what
     * income adds to it, without the wealth term `want` carries for the grocer (a want the shops cannot fill: AND THE
     * FORTUNE ALSO ASKS FOR WATCHES), capped by what it can spend after the bills. Struck by plan(); what
     * HouseholdBalance.cushion() keeps three months of. WHY (ASH4): the cushion read `planned`, whose wealth term grows
     * with the fortune, so a rich household's cushion grew with what it held - three months of a grocery bill nobody pays
     * - and a city's take-off waited on it (REV-ASH4's third look); and the basket alone left out the rent, so a family
     * with no income kept three months of groceries and a bond could take next month's rent (its fourth look).
     */
    double everyday;
    double rate;
    double subsistence;

    /** Households of this cell discharged this month - a count, not money. */
    double bankrupt;

    /** Savings the month's bankrupt share repaid the bank with, per household of the cell (HL1): part of `repaid`, nothing in a month nobody discharges. */
    double seizedSavings;

    /** Shares sold this month to cover the shop, per household, in cash. */
    double sold;

    /** The city's paper sold this month - to cover the shop or because the spread went - and its coupons and principal received, per household, in cash (0.7.1). */
    double paperSold, paperIncome;

    /** Its bonds sold this month - in the waterfall or at the market's step - and their coupons and principal received, per household, in cash (0.7.12). */
    double bondsSold, bondIncome;

    /** Student loan drawn this month, and repaid (principal), per household. */
    double studentBorrowed, studentRepaid;

    /** Interest charged on the student loan this month, per household: paid with the instalment, and the treasury's. See THE LOAN'S RATE. */
    double studentInterest;

    /** The annual rate the treasury charges a graduate on the loan: the city's one policy, told to every cell by HouseholdBalance before it settles. */
    double studentLoanRate;

    /** Households of this cell that lost their home this month - a count, not money. */
    double evicted;

    /** The bank's account fee this household paid this month, with its other fixed bills (0.7.7); nothing without a home. */
    double accountFee;

    /** The bank's fee on what it borrowed this month, added to what it owes rather than paid (0.7.7): Bank.LOAN_FEE of the credit drawn and the cars financed. */
    double loanFee;

    /** What one of these households paid of a door's rent this month: 1 alone, a fifth sharing, 0 with no door. */
    double rentShare = 1;

    /** Somewhere a household short of money can sell shares before it borrows. See Exchange. */
    interface Liquidity {
        /** @return cash raised, per household of the cell */
        double sell(Household cell, double needPer);

        /**
         * ...and the city's paper, first (0.7.1): sold to the bank's desk at
         * the households' book ratio for exactly what is short, or everything
         * held if that is less. Nothing where there is no desk.
         *
         * @return cash raised, per household of the cell
         */
        default double sellPaper(Household cell, double needPer) { return 0; }

        /**
         * ...and the bonds (0.7.12), after the paper and the dollars abroad:
         * asked on each bond's order book at the price that makes the buyer's
         * yield this household's borrowing rate, and filled only by what rests
         * there at that price or better - nobody is obliged to buy. Nothing
         * where there is no market.
         *
         * @return cash raised now, per household of the cell
         */
        default double sellBonds(Household cell, double needPer) { return 0; }
    }

    protected Household(FamilyStructure shape) {
        this.shape = shape;
    }

    /* ------------------------------ what differs ------------------------------ */

    /** The pay tier, or null for a household with no earner. */
    public abstract PayTier tier();

    /** The row this cell sums into: the tier's index, or RETIRED_ROW. */
    public abstract int row();

    public abstract boolean isRetired();

    /**
     * Who in the household carries the money: the earners, or the pensioners.
     *
     * Two jobs. It is the weight a row's income is split across its cells by -
     * a couple takes home twice what a single adult does at the same tier, a
     * senior couple draws two pensions - and it is the weight the STOCK follows
     * when households change shape, so that five single adults becoming one
     * flatshare bring five wallets with them and a child arriving in a family
     * brings none.
     */
    public abstract int grownUps();

    /**
     * Who in the household the row's INCOME is split by. The grown-ups, for a
     * family or a pensioner; for the out of work, only those still on EI -
     * the EI bill is theirs, and nobody past the twelfth month shares it.
     */
    public double earningWeight() { return grownUps(); }

    /** True for a cell whose households lose their home when they cannot pay for it. */
    public boolean canBeEvicted() { return false; }

    /**
     * The row whose people this cell's people most often ARE, for the money to
     * follow them: its own row, for everybody but the out of work. See
     * HouseholdBalance.followThePeople().
     */
    public int stockGroup() { return row(); }

    /**
     * Baskets of food one of these households has to buy: one a head, for
     * everybody but a prisoner, whom the city feeds (the prisons' upkeep).
     * What going short is measured against - see subsistence.
     */
    protected double baskets() { return size(); }

    /**
     * True when the debt is frozen: no interest charged, nothing discharged,
     * nothing borrowed. A prisoner's - Jerus's call on the prisoners' ledger.
     */
    protected boolean debtFrozen() { return false; }

    /**
     * True when the household decides what to do with its savings - shares,
     * paper abroad, an offering. False for a prisoner, whose money is held in
     * the ledger until they come out.
     */
    public boolean canInvest() { return true; }

    /**
     * True when the household buys and sells shares by the households' rules:
     * at an offering and on the exchange. False for the owner families, whose
     * founding stakes are sold down by their own rule (BO1).
     */
    public boolean tradesShares() { return canInvest(); }

    /* ------------------------------ reading ------------------------------ */

    public FamilyStructure shape() { return shape; }

    /** People in one of these households, as its SHAPE declares them. */
    public int size() { return shape.size(); }

    /* =====================================================================
       A SHAPE IS NOT ALWAYS THE CENSUS (2026-09-15)

       Every family cell is a shape and a shape is a shopping list of people,
       so size() is the whole answer for them. The cells outside the families
       have no shape at all - they are one adult, and until now that was the
       whole answer for them too.

       It was wrong for the two of them whose adult still lives with somebody.
       A full-time student and an adult out of work go on being parents; the
       children who were in their household go with them, and those children
       eat, get ill, and are billed. FamilyModel works out how many (see the
       note there), and the figure is a fraction per household because a cell
       is an average of thousands - 0.4 children per student household is what
       "two in five students are parents" looks like from here.

       SO THE MOUTHS AND THE EARNERS PART COMPANY, and that is the point of
       having both. people() is who eats: hunger, the shopping plan, and the
       fees that follow heads. grownUps() stays ONE, because the money still
       follows the adult - a student with two children is one wallet, not
       three, and the row's income is split by wallets. Reading the wrong one
       of these is how an elder household came to draw no pension at all four
       days ago; they are named apart so the next person has to choose.
       ===================================================================== */

    /** Dependants who live in one of these households but are not its shape. */
    double dependants;

    /** People in one of these households, counting anybody who came with them. */
    public double headcount() { return size() + dependants; }

    /** ...of whom this many live here without being its shape's own. */
    public double getDependants() { return dependants; }

    public String label() {
        return isRetired() ? shape.getLabel()
                : shape.getLabel() + ", " + tier().getLabel();
    }

    /** "COUPLE_TEEN:SKILLED", or the shape alone for the retired. The save's key. */
    public String key() {
        return isRetired() ? shape.name() : shape.name() + ":" + tier().name();
    }

    private String bondParticipant;

    /** The order book's name for this cell. The save key's parts are fixed when the cell is built. */
    final String bondParticipant() {
        if (bondParticipant == null) bondParticipant = BondMarket.CELL + key();
        return bondParticipant;
    }

    public double households() { return households; }
    /** Under HouseholdBalance.EMPTY_CELL households: too few to strike, to hold anything or to be paid. */
    public boolean isEmpty()   { return households < HouseholdBalance.EMPTY_CELL; }
    /** People in the whole cell - its households times what each of them holds. */
    public double people()     { return households * headcount(); }

    public double studentDebt()     { return studentDebt; }
    public double studentBorrowed() { return studentBorrowed; }
    public double studentRepaid()   { return studentRepaid; }
    /** The month's interest on the student loan, per household - paid on top of studentRepaid(). */
    public double studentInterest() { return studentInterest; }
    public double totalStudentDebt(){ return studentDebt * households; }
    public double evicted()         { return evicted; }
    public double rentShare()       { return rentShare; }

    /** Per household. */
    public double savings()     { return savings; }
    public double debt()        { return debt; }
    public int    lockout()     { return shutOut > 0 ? HouseholdBalance.LOCKOUT_MONTHS : 0; }

    /** Shares held in this company, per household. */
    public double shares(int company) { return shares[company]; }
    public double totalShares(int company) { return shares[company] * households; }

    /** This month's dividends, per household. */
    public double dividends()   { return dividends; }

    /** Dollars held abroad, per household. */
    public double abroad()      { return abroad; }
    /** The city's paper held, per household, at face (0.7.1). */
    public double paper()       { return paper; }
    /** ...sold this month, and its coupons and principal received, per household, in cash. */
    public double paperSold()   { return paperSold; }
    public double paperIncome() { return paperIncome; }
    /** Its bonds, per household, at face, all together (0.7.12; the cell's own since round 2 - see bonds). */
    public double bonds()       { return bonds; }
    public double bondsSold()   { return bondsSold; }
    public double bondIncome()  { return bondIncome; }
    public double cars()        { return cars; }
    /** Every car this cell's households own between them. */
    public double totalCars()   { return cars * households; }
    /** ...worth this much at home, per household, at a rate. */
    public double abroadValue(double localPerUsd) { return abroad * localPerUsd; }
    public double sentAbroad()  { return sentAbroad; }
    public double broughtHome() { return broughtHome; }
    public double foreignInterest() { return foreignInterest; }

    /** Shares sold this month to cover the shop, per household, in cash. */
    public double sold()        { return sold; }
    public boolean isLockedOut(){ return shutOut > 0; }
    /** Details of the last settlement that the next census and lease book cannot reproduce.
     * Pay share is the fraction of the tier's payslip allocated to one household. The rest are money. */
    public record Allocation(double payShare, double ei, double rent, double sharedFees, double account,
                             double parking, double power, double ownership, double loanCharges) {
        Allocation scaled(double factor) {
            return new Allocation(payShare, ei * factor, rent * factor, sharedFees * factor, account * factor,
                    parking * factor, power * factor, ownership * factor, loanCharges * factor);
        }
    }
    Allocation allocation;

    public double disposable()  { return disposable; }
    public double afterFixed()  { return afterFixed; }
    /**
     * The month's recurring bills, per household: what settle() (or restrike()) took off its take-home before anything
     * was spent - the rent, the fees, the card's interest and the minimum paid on it, the student loan's interest and
     * instalment. The cushion keeps three months of them (everyday).
     */
    public double bills()       { return Math.max(0, disposable - afterFixed); }
    public double interest()    { return interest; }
    public double drawn()       { return drawn; }
    public double unfunded()    { return unfunded; }
    public double borrowed()    { return borrowed; }
    /** The bank's fee on this month's borrowing, added to the debt (0.7.7). */
    public double loanFee()     { return loanFee; }
    /** The bank's account fee this month (0.7.7). */
    public double accountFee()  { return accountFee; }
    public double repaid()      { return repaid; }
    public double banked()      { return banked; }
    public double want()        { return want; }
    public double planned()     { return planned; }
    public double rate()        { return rate; }
    public double subsistence() { return subsistence; }

    /** What this household would put over a luxury counter this month. */
    public double luxuryWant()  { return luxuryWant; }

    /** Cars this cell sold second-hand this month, in total. */
    public double carsSold()    { return carsSold; }
    public double bankrupt()    { return bankrupt; }
    public double seizedSavings() { return seizedSavings; }

    /** True when the bank has stopped lending to this cell - ceiling or lockout. */
    public boolean isCutOff()    { return unfunded > 0; }

    /**
     * Whether this household planned to spend less than it wanted to.
     *
     * THE TOLERANCE IS RELATIVE, AND IT IS THE TWENTY-FIFTH MONEY CONSTANT
     * (2026-09-17). It was `planned < want - 1e-9`: an absolute amount of
     * money, written as a rounding guard, in a codebase where a currency
     * reform divides every amount by a hundred. A household short by a
     * billionth of a dollar was "not short" in the plain city and short in the
     * reformed one - or the other way about, depending which side of the
     * constant the difference happened to sit.
     *
     * IT HAD BEEN HARMLESS AND STOPPED BEING SO. This flag gates the share
     * offer, where it fires rarely; since 2026-09-17 it also gates buying a
     * car, and cars are bought by nearly every household nearly every month.
     * DenominationCheck went red on nine assertions within a year of the
     * reform - bit-identical the month after it, 9% apart on output a year
     * later, which is the signature of a discrete decision taken differently
     * once rather than of an arithmetic that drifts.
     *
     * A share of what was wanted is the same statement at any denomination, so
     * there is nothing left to seed: "short by a billionth of what it asked
     * for" means the same thing in dollars and in hundredths of them. That is
     * the better answer than the seeded field the other four of this family
     * got, and it is available here because this constant was always a
     * tolerance rather than a threshold.
     */
    public boolean isGoingShort() { return want > 0 && planned < want * (1 - 1e-9); }

    /** The cell's totals: the per-household figure times the households. */
    public double totalSavings()  { return savings * households; }
    public double totalAbroad()   { return abroad * households; }
    public double totalPaper()    { return paper * households; }
    public double totalBonds()    { return bonds * households; }
    public double totalDebt()     { return debt * households; }
    public double totalInterest() { return interest * households; }
    public double totalBorrowed() { return borrowed * households; }
    public double totalAccountFees() { return accountFee * households; }
    public double totalLoanFees() { return loanFee * households; }
    public double totalRepaid()   { return repaid * households; }
    public double totalPlanned()  { return planned * households; }
    public double totalWant()     { return want * households; }

    /**
     * Net worth of one of these households: what it has less what it owes.
     * The first figure a future stock joins.
     */
    public double netWorth() { return savings - debt; }

    /* ------------------------------ the month ------------------------------
     * The waterfall, for ONE household of the cell. HouseholdBalance decides
     * what each cell is handed; this is what the household does with it.
     */

    /**
     * Settles a month: the bills in order, the shop against what was actually
     * spent, and savings, then credit, then going without.
     *
     * @param disposablePer   take-home per household
     * @param rentPerHome     what one let home pays
     * @param feesPer         healthcare and tuition per household, and the
     *                        bank's account fee since 0.7.7
     * @param spentPer        what one of these households actually spent in the shops
     * @param foodPricePerHead one basket
     * @param riskFreeAnnual  the rate the lender's household line starts from -
     *                        Bank.householdRate() since 0.7.7, the city's rate
     *                        before it
     */
    void settle(double disposablePer, double rentPerHome, double feesPer,
                double spentPer, double foodPricePerHead, double riskFreeAnnual) {
        settle(disposablePer, rentPerHome, feesPer, spentPer, foodPricePerHead, riskFreeAnnual, null, 0);
    }

    /**
     * @param market      where shares can be sold before credit is drawn, or null for nowhere
     * @param localPerUsd the month's exchange rate, for the paper held abroad; zero when there is no world
     */
    void settle(double disposablePer, double rentPerHome, double feesPer,
                double spentPer, double foodPricePerHead, double riskFreeAnnual,
                Liquidity market, double localPerUsd) {

        disposable = disposablePer;
        boundCards();

        /* ---------------- what the lender charges this one ----------------
         * The bank's household rate - its four costs at RISK_HOUSEHOLD (Bank,
         * WHAT A LOAN COSTS) - plus RISK_SLOPE for every month of income
         * owed, capped. Until 0.7.7 it was the city's own rate plus
         * BASE_SPREAD, three points.
         */
        rate = cardRate(riskFreeAnnual, disposablePer);
        interest = debt * rate / 12;
        minimumDue = debtFrozen() ? 0 : Math.min(debt + interest,
                Math.max(cardMinimum * debt, interest + Bank.CARD_MIN_PRINCIPAL * debt));

        /* ---------------- the bills, in order ---------------- */
        // The student loan: the month's interest on the balance, then the
        // instalment - see THE LOAN'S RATE. Both are nothing except in a
        // working family, and the interest is nothing at a zero rate.
        studentInterest = studentInterestDue();
        studentRepaid = Math.min(studentDebt, studentRepayment());
        afterFixed = disposablePer - rentPerHome - feesPer - interest - studentRepaid - studentInterest;
        afterFixed -= minimumPrincipal();
        subsistence = baskets() * foodPricePerHead;

        /* ---------------- settle what they actually spent ---------------- */
        emergencyBill = minimumPaid = cardWrittenOff = 0;
        double duePrincipal = minimumPrincipal();
        double beforeMinimum = afterFixed + duePrincipal;
        // The risk line is income after non-card fixed bills and a full food basket.
        cardArrears(afterFixed + duePrincipal + interest - subsistence);
        minimumPaid = Math.min(duePrincipal, Math.max(0, beforeMinimum + Math.max(0, savings)));
        afterFixed += duePrincipal - minimumPaid;
        double gap = spentPer - afterFixed;

        drawn = 0; borrowed = 0; repaid = minimumPaid; banked = 0; unfunded = 0; sold = 0;
        double beforePayment = debt;
        debt = Math.max(0, debt - minimumPaid);
        if (beforePayment > 0) lateDebt *= debt / beforePayment;
        loanFee = 0;
        paperSold = 0; paperIncome = 0;
        bondsSold = 0; bondIncome = 0;
        sentAbroad = 0; broughtHome = 0; foreignInterest = 0;
        studentBorrowed = 0; evicted = 0;
        // Principal only comes off the balance: the interest was charged on
        // it and paid above, so what is owed never carries it.
        studentDebt -= studentRepaid;
        if (gap > 0) {
            // Minimum principal is reserved from the cell's cash; the remaining
            // shopping gap uses the buffer spread, so some borrow while others save.
            double fixedDraw = Math.min(gap, Math.max(0, minimumPaid - Math.max(0, beforeMinimum)));
            fixedDraw = Math.min(fixedDraw, Math.max(0, savings));
            double otherGap = Math.max(0, gap - fixedDraw);
            double buffer = Math.max(0, savings - fixedDraw);
            double borrowerShare = CellSpread.below(otherGap, buffer, CellSpread.SAVINGS_SIGMA);
            drawn = fixedDraw + otherGap - CellSpread.shortfall(otherGap, buffer, CellSpread.SAVINGS_SIGMA);
            drawn = Math.min(Math.max(0, savings), Math.max(0, drawn));
            savings -= drawn;
            double still = gap - drawn;

            /*
             * THEN THE CITY'S PAPER (0.7.1), before the dollars abroad and
             * the shares: it is the nearer thing to cash - written in the
             * city's own money, bought back by the bank's desk at the
             * month's market value, no currency to cross and no mark to
             * wait for. Sold for exactly what is still short, or all of it.
             * A crossing out of the pools, declared through the desk's own
             * counter - see HouseholdBalance.setPaperDesk().
             */
            if (still > 0 && paper > 0 && market != null) {
                double raised = market.sellPaper(this, still);
                paperSold += raised;
                still -= raised;
            }

            /*
             * THEN THE PAPER ABROAD, which is liquid: sold at the month's rate
             * for exactly what is still short. A financial inflow, declared
             * through HouseholdBalance.getBroughtHome().
             */
            if (still > 0 && abroad > 0 && localPerUsd > 0) {
                double home = Math.min(still, abroad * localPerUsd);
                abroad -= home / localPerUsd;
                if (abroad < 1e-15) abroad = 0;
                broughtHome = home;
                still -= home;
            }

            /*
             * THEN THE BONDS (0.7.12), after the two that always find a
             * buyer at a known price and before the shares: a bond sells only
             * when somebody on its book meets the price that makes the buyer's
             * yield this household's own borrowing rate - selling is worth it
             * only while it is cheaper than the credit below - and what nobody
             * meets waits there while the household borrows. A crossing out
             * of the pools where the buyer is the bank or a company, declared
             * through the market's own counter.
             */
            if (still > 0 && bonds > 0 && market != null) {
                double raised = market.sellBonds(this, still);
                still -= raised;
            }

            /*
             * THEN THE SHARES, since the exchange (2026-09-10, night): savings,
             * then shares, then credit, then going without. Sold at the bid
             * to the bank's desk for exactly what is still short, or for
             * everything held if that is less.
             */
            if (still > 0 && market != null) {
                sold = market.sell(this, still);
                still -= sold;
            }

            /*
             * THE LIMIT BINDS HERE TOO, NOT ONLY IN THE PLAN. What is refused
             * is simply not funded: not a debt, not a loss to anybody - the
             * household went without, which is what next month's plan already
             * says and what the hunger measure already reads.
             *
             * ...AND A HAIR STILL SHORT IS NONE (BA1, 2026-11-04): the
             * waterfall's tail can end a hair above zero as well as below it
             * (fundShortfall(), AND NOBODY BORROWS A NEGATIVE AMOUNT), when the
             * last sale falls short of `still` by a rounding. Borrowed, the hair
             * is a debt of 3e-21, and a debt is read by its sign (Exchange.mayBuy,
             * the migration pools): at today's prices exactly one cell in
             * PriceLevelCheck 9's town borrowed it in month 29 and at the factor
             * none did, and the town parted. So a remainder within
             * SHORT_ROUNDING of the month's gap is covered.
             */
            if (still <= SHORT_ROUNDING * gap) still = 0;
            double holdersBefore = revolving;
            double acceptedNeed = still * Math.max(holdersBefore, cardAccess(disposablePer));
            double raised = fundShortfall(still, disposablePer);
            if (borrowed > 0) revolving = holdersBefore + Math.max(0, cardAccess(disposablePer) - holdersBefore)
                    * borrowerShare * Math.min(1, raised / Math.max(acceptedNeed, Double.MIN_NORMAL));
            unfunded = still - raised;
        } else {
            double surplus = -gap;
            double currentShare = Math.max(0, revolving - lateShare);
            double currentDebt = Math.max(0, debt - lateDebt);
            double payment = currentShare > 0 ? Bank.CARD_PAYDOWN * surplus : 0;
            double extra = currentShare > 0 ? currentShare * CellSpread.cappedMean(payment,
                    currentDebt / currentShare, CellSpread.CARD_SIGMA) : 0;
            extra = Math.min(surplus, Math.min(currentDebt, extra));
            if (currentShare > 0 && currentDebt > 0) revolving = lateShare + currentShare
                    * CellSpread.above(payment, currentDebt / currentShare, CellSpread.CARD_SIGMA);
            repaid += extra;
            /*
             * CLAMPED, LIKE EVERY OTHER WRITE TO A POSITION (2026-09-16).
             *
             * A household cannot owe minus a dollar. This subtraction is exact
             * when the minimum picks `debt` - x minus x is zero for every
             * finite x - so it is not where the dust comes from, and that is
             * precisely why the clamp is here anyway: the invariant is
             * enforced at the boundary rather than at whichever arithmetic is
             * currently suspected. See HouseholdBalance.moveStock() for the
             * 158-month divergence the SIGN of one of these cost.
             */
            debt = Math.max(0, debt - extra);
            banked = surplus - extra;
            savings += banked;
        }
        // A new bill is paid from buffers first and then the same card line.
        // Its paid amount is sold once by Business Services in the game's sync.
        double free = Math.max(0, cardAccess(disposablePer) - revolving);
        double hits = Bank.CARD_SHOCK_CHANCE * Math.max(0, 1 - revolving);
        double bill = Bank.CARD_SHOCK_MONTHS * Math.max(0, disposablePer);
        double hitShare = Bank.CARD_SHOCK_CHANCE * free * CellSpread.below(bill, savings, CellSpread.SAVINGS_SIGMA);
        double borrowNeed = hits * CellSpread.shortfall(bill, savings, CellSpread.SAVINGS_SIGMA);
        double allowedCredit = Bank.CARD_SHOCK_CHANCE * free * CellSpread.shortfall(bill, savings, CellSpread.SAVINGS_SIGMA);
        double fromSavings = Math.min(savings, Math.max(0, hits * bill - borrowNeed));
        savings -= fromSavings;
        drawn += fromSavings;
        double borrowedBefore = borrowed, feesBefore = loanFee;
        double holdersBefore = revolving;
        double financed = allowedCredit > 0 ? fundCardShortfall(allowedCredit, disposablePer) : 0;
        // fundShortfall is also used by cars and the main waterfall: keep all draws.
        if (allowedCredit > 0) { borrowed += borrowedBefore; loanFee += feesBefore; }
        if (allowedCredit > 0) revolving = holdersBefore + hitShare * financed / allowedCredit;
        emergencyBill = fromSavings + financed;
        boundCards();
    }

    /**
     * Plans the next month, without settling one. What one of these can afford.
     *
     * @return the plan per household
     */
    double plan(double localPerUsd) {
        return plan(localPerUsd, 1, 1);
    }

    /**
     * @param paperRatio what a dollar of the city's paper is worth this month
     *                   (0.7.1): the households' book at the curve over its face
     */
    double plan(double localPerUsd, double paperRatio) {
        return plan(localPerUsd, paperRatio, 1);
    }

    /**
     * @param spendFactor the share of its spending above subsistence this
     *                    household plans (0.7.3): HouseholdBalance
     *                    .spendFactor() on the month's real deposit rate, 1
     *                    at no real return - see AND WHAT IT SPENDS ANSWERS
     *                    THE REAL RATE below
     */
    double plan(double localPerUsd, double paperRatio, double spendFactor) {
        return plan(localPerUsd, paperRatio, spendFactor, 1);
    }

    /**
     * @param bondRatio what a dollar of face of the households' bonds is worth
     *                  this month (0.7.12): every cell's holdings together at
     *                  the bonds' value over their face - in the net worth the
     *                  wealth term reads, and not in what can be spent,
     *                  because a bond sells only when somebody buys it
     */
    double plan(double localPerUsd, double paperRatio, double spendFactor, double bondRatio) {
        /*
         * INVESTMENT INCOME IS INCOME (2026-09-17).
         *
         * Jerus, on being shown the household sector's books: dividends and the
         * coupon go "into income". They already arrived - creditDividend() and
         * investAbroad() both put the cash in savings - and what was missing is
         * that nothing downstream knew. `want` read afterFixed and afterFixed
         * is wages less the fixed bills; a family living off a portfolio
         * planned its month as though it had no portfolio.
         *
         * A MONTH LATE, AND THAT IS HONEST. Both are credited after the strike,
         * so what is spent this month is what was received last month - which
         * is how a dividend actually reaches a household's spending, and how
         * anybody's budget works.
         *
         * AND spendable BELOW NEEDS NO CHANGE, which is the whole reason this
         * is two lines rather than a rework. The money is in `savings` and
         * savings are already in the sum: raising want is the household
         * deciding to draw on what it has. If it draws, settle() sees a gap
         * and takes it out of savings the way it takes out anything else.
         */
        /*
         * ...AND OUT OF WHAT IT HAS. See HouseholdBalance.WEALTH_SPENT_A_MONTH
         * for why a term that reads the STOCK is the only thing that can bound
         * one, and for the two changes that were measured failing to.
         *
         * NET WORTH, WHICH INCLUDES THE MONEY ABROAD. Four fifths of these
         * households' wealth is the world's paper, so a term that only read the
         * bank balance would be reading a fifth of the fortune and would be
         * beaten by the compounding. A household owes the debt against it for
         * the same reason: somebody at their credit ceiling is not wealthy.
         */
        double netWorth = Math.max(0,
                savings + abroad * Math.max(0, localPerUsd)
                        + paper * Math.max(0, paperRatio)
                        + bonds * Math.max(0, bondRatio) - debt);
        /* =================================================================
           AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3)

           Jerus's design (the-central-bank.md section 9): for the rate to
           bite at home, a household's saving must answer the real return.
           The two terms above subsistence are what a household at NO real
           return would spend; `spendFactor` is the share of them it plans
           this month - less when saving pays, more when it costs. The dial
           and the WHY are HouseholdBalance's, under the same title.

           THE WHOLE DISCRETIONARY BUDGET, NOT ONLY THE GROCER'S. The
           counter and the table below spend out of the SURPLUS, which is
           income less `want`; scaling `want` alone would have handed what
           the grocer lost straight to the counter and the table, three
           quarters of it - and since the grocer's discretionary share is
           mostly refused past appetite anyway (see
           LUXURY_SHARE_OF_SURPLUS), a hike would have RAISED what the city
           spends. So the surplus is struck at no real return and scaled by
           the same factor, and so is the wealth term wherever it is spent:
           every dollar above a basket a head answers the one rate, and
           what is left of the month is saved. At a factor of 1 every line
           below is the plan as it was, to the bit.
           ================================================================= */
        double fromIncome = HouseholdBalance.MARGINAL_PROPENSITY
                * Math.max(0, afterFixed + Math.max(0, investmentIncome) - subsistence);
        double fromWealth = HouseholdBalance.WEALTH_SPENT_A_MONTH * netWorth;
        double wantAtNoReturn = subsistence + fromIncome + fromWealth;
        want = subsistence + spendFactor * fromIncome + spendFactor * fromWealth;
        /* =================================================================
           AND THE FORTUNE ALSO ASKS FOR WATCHES (2026-09-17)

           WHERE THIS OUGHT TO LIVE, AND WHY IT DOES NOT YET. `want` above is
           the GROCERY bill, and the wealth term has no business in it: a
           household with a hundred million banked asks its grocer for a
           hundred and twenty-two months of food in one month, which the shops
           rightly refuse because a basket is one person-month and nobody eats
           twice. The term belongs here and nowhere else.

           MOVING IT OUT OF `want` BROKE DenominationCheck, AND NOT FOR ITS OWN
           SAKE. A city and its reformed twin held the same population to the
           PERSON a decade later and 6e-05 apart on every money figure - a
           small persistent arithmetic difference, not a decision taken
           differently. Isolated by putting the term back: green. The mechanism
           is that a huge `want` had made every household permanently
           `isGoingShort()`, which switches OFF the share offer and the car
           purchase entirely; a smaller `want` switches them back ON, and
           something in one of those paths is reform-sensitive in a fixture
           that had never once exercised them.

           That is a real bug and it is NOT this one. So this batch adds
           without subtracting: the grocer keeps a want it cannot fill, which
           is the fiction already written up in `who-is-playing.md`, and the
           fortune asks the counter as well. It costs nothing - grocery
           spending is capped by what the shops SELL, not by what is wanted, so
           no household pays twice - and the day the share-path divergence is
           found, the term comes out of `want` and this comment goes with it.
           ================================================================= */
        // ...struck at no real return and scaled like the rest (0.7.3):
        // see AND WHAT IT SPENDS ANSWERS THE REAL RATE above.
        double surplus = spendFactor
                * Math.max(0, afterFixed + Math.max(0, investmentIncome) - wantAtNoReturn);
        luxuryWant = spendFactor * fromWealth
                + HouseholdBalance.LUXURY_SHARE_OF_SURPLUS * surplus;
        /* =================================================================
           AND WHAT IT WOULD SPEND EATING OUT (2026-09-18)

           OUT OF THE SAME SURPLUS THE COUNTER IS, AND A SMALLER SHARE OF IT.
           A household eats out with money it did not need for anything else,
           which is what the surplus is; it does not eat out with its rent.
           The two shares together are three quarters of it, so a household
           that got everything it asked for still banks a quarter.

           AND A WEALTH TERM, WHICH THE FIRST DRAFT LEFT OUT AND SHOULD NOT
           HAVE. The reasoning for leaving it out was sound - a fortune can
           absorb an unbounded number of watches and cannot absorb an
           unbounded number of dinners, because a person eats ninety meals a
           month whatever they are worth - and the consequence was that the
           sector had NO DEMAND AT ALL.

           WHY: `want` above already carries the wealth term, so in any city
           where a household's fortune is large its grocery plan exceeds its
           income and `surplus` is exactly zero, every month, for everybody. A
           budget written on the surplus alone is a budget of nothing. Measured
           over 4,000 months of the default playtest: 0 meals asked for, 0
           served, the sector written down seventeen times and finishing with
           $3k to its name, while the boutiques beside it - which have the
           wealth term - finished on $2.03bn of assets.

           THE CEILING BELONGS WHERE THE PRICE IS KNOWN, not here. The right
           statement is not "a rich household wants no more dinners", it is "a
           rich household cannot eat more than a certain number of them", and
           that is a bound in MEALS - see HouseholdBalance.MOST_MEALS_EATEN_OUT,
           which applies it at the counter where a meal has a price. Same
           shape as Consumption's APPETITE on the grocery basket, and for the
           same reason.
           ================================================================= */
        mealWant = HouseholdBalance.MEAL_SHARE_OF_SURPLUS * surplus
                + HouseholdBalance.MEAL_SHARE_OF_WEALTH
                        * HouseholdBalance.WEALTH_SPENT_A_MONTH * netWorth * spendFactor;
        /*
         * AND THE PAPER ABROAD IS SPENDABLE, which it always was and the plan
         * never knew. settle()'s waterfall sells it at the month's rate the
         * moment a household is short - savings, then the paper, then the
         * shares, then credit - so leaving it out here made the plan cap itself
         * below what the household could actually pay for, and the wealth term
         * above would have been a wish rather than a purchase.
         */
        spendable = Math.max(0, afterFixed) + savings
                + abroad * Math.max(0, localPerUsd) + paper * Math.max(0, paperRatio)
                + planningRoom();
        planned = Math.min(want, spendable);
        everyday = bills() + Math.min(subsistence + spendFactor * fromIncome, spendable);
        /*
         * ...AND WHAT IT TAKES TO THE GROCER (0.7.43): the baskets it eats and
         * the money it could put to them - everything the plan can fund, and
         * the treasury's voucher on top. See GROCERIES AT A PRICE.
         */
        need = baskets();
        foodMoney = spendable + voucher;
        return planned;
    }

    /** Re-strikes the fixed part of the month for the plan alone: the load path. */
    void restrike(double disposablePer, double rentPerHome, double feesPer,
                  double foodPricePerHead, double riskFreeAnnual) {
        disposable = disposablePer;
        rate = cardRate(riskFreeAnnual, disposablePer);
        interest = debt * rate / 12;
        studentInterest = studentInterestDue();
        studentRepaid = Math.min(studentDebt, studentRepayment());
        afterFixed = disposablePer - rentPerHome - feesPer - interest - studentRepaid - studentInterest;
        afterFixed -= minimumPrincipal();
        subsistence = baskets() * foodPricePerHead;
    }

    /** The share of a month's gap under which what is still short after savings, the paper, the money abroad, the bonds and the shares is the subtractions' rounding, and nothing is borrowed for it (settle(), A HAIR STILL SHORT IS NONE). */
    static final double SHORT_ROUNDING = 1e-12;

    /**
     * What is still short after savings, the city's paper, the paper abroad
     * and the shares:
     * the revolving credit line, up to its ceiling. A student's is a student
     * loan instead, which never runs out - see StudentHousehold.
     *
     * @return what was funded
     */
    protected double fundShortfall(double still, double disposablePer) {
        // The residual bill belongs to all households. Only the accepted share
        // can draw it; rejected neighbours go unfunded even when the total
        // balance would fit the cell's aggregate credit ceiling.
        return fundCardShortfall(still * Math.max(revolving, cardAccess(disposablePer)), disposablePer);
    }

    /** The bank's card draw, distinct from the student's tuition/living loan. */
    private double fundCardShortfall(double still, double disposablePer) {
        double room = creditRoom(disposablePer);
        /*
         * AND NOBODY BORROWS A NEGATIVE AMOUNT (2026-09-16).
         *
         * `still` is the tail of a subtraction waterfall - what is short after
         * savings, the paper abroad and the shares have each been taken off it
         * - so it can come out a HAIR BELOW ZERO when the last sale overshoots
         * by a rounding. Without this, min(still, room) is that hair, and
         * `debt += borrowed` hands a household a debt of minus 4.6e-19.
         *
         * WHICH IS NOT MONEY, AND SOMETHING READS ITS SIGN. investAbroad() asks
         * `c.debt <= 0` to decide whether a household may hold money abroad, so
         * a negative dust reads debt-free where a zero reads the same and a
         * positive one does not - and once one cell has it, every cell it
         * shares a migration pool with inherits a slice. Seed 2 of the
         * eight-seed ensemble carried it for THREE THOUSAND MONTHS.
         *
         * The three sibling clamps - moveStock's write, the repayment, the
         * restore - were put in first and cut it from 35,199 flagged months to
         * 157. This is the one that makes it none: the others stop the dust
         * spreading, this stops it being created.
         */
        /*
         * ...AND THE BANK'S FEE ON IT, ADDED TO WHAT IS OWED (0.7.7), the way
         * a credit line's fee is: a household borrowing because it is short
         * of cash cannot pay a fee in cash. So the most it can draw is the
         * room less the fee on it, and the debt stays inside the limit.
         */
        /*
         * ...AND NO MORE THAN THE BANK'S CAPITAL LETS IT LEND (0.7.8) - except
         * this month's interest, which keeps an existing borrower going and
         * is outside the rule, as a business's interest reserve is (Bank,
         * WHAT IT LENDS). Under the minimum a family may draw its interest
         * and nothing else; the ceiling above still binds either way.
         */
        if (!Double.isInfinite(capitalCeiling)) {
            room = Math.min(room, Math.max(0, capitalCeiling + Math.max(0, interest) - debt));
        }
        borrowed = Math.max(0, Math.min(still, room / (1 + Bank.LOAN_FEE)));
        loanFee = borrowed * Bank.LOAN_FEE;
        double free = Math.max(0, cardAccess(disposablePer) - revolving);
        if (borrowed > 0) revolving += free * CellSpread.below(still,
                Math.max(0, savings), CellSpread.SAVINGS_SIGMA);
        debt += borrowed + loanFee;
        return borrowed;
    }

    /**
     * What the plan may count on borrowing: the credit room, less the fee
     * drawing it would add (0.7.7), for everyone but a student. The bank's
     * capital rule is not in it (lendableRoom()): the plan is struck at the
     * end of a month for the next, before the bank has said what it will
     * lend - and a reloaded city strikes it again at the load.
     */
    protected double planningRoom() { return creditRoom(disposable) / (1 + Bank.LOAN_FEE); }

    /** What the bank's capital lets this cell draw this month, per household: up to its capitalCeiling. */
    public double capitalRoom() {
        return Double.isInfinite(capitalCeiling) ? Double.POSITIVE_INFINITY
                : Math.max(0, capitalCeiling - debt);
    }

    /** What the bank will actually lend one of these this month: its credit room, and no more than its capital allows (0.7.8). */
    public double lendableRoom(double disposablePer) {
        return Math.min(creditRoom(disposablePer), capitalRoom());
    }

    /** Months of income this household owes - and with a debt and no income at all, past any credit ceiling. */
    public double monthsOwed() {
        return disposable > 0 ? debt / disposable : debt > 0 ? Double.POSITIVE_INFINITY : 0;
    }

    /** What the bank sets aside against this cell's debt, in total (0.7.8): Bank.cardAllowance() on its late balances - a year's loss on a frozen debt, which nothing discharges while it is frozen. */
    public double lossAllowance() {
        return debtFrozen() ? totalDebt() * Bank.BASE_LOSS_RATE
                : Bank.cardAllowance(totalDebt(), lateDebt * households);
    }

    /** This cell's debt, in total, behind on its card minimums; nothing when it is not. */
    public double debtInTrouble() { return debtFrozen() ? 0 : lateDebt * households; }

    /** The month's student-loan instalment (principal), per household. Nothing, except in a working family. */
    protected double studentRepayment() { return 0; }

    /** The month's interest on the student loan at the city's rate, per household. Nothing, except in a working family. */
    protected double studentInterestDue() { return studentInterestAt(studentLoanRate); }

    /**
     * What a month's interest on the loan would be at an annual rate - the
     * same figure studentInterestDue() charges, for a screen previewing a
     * rate the city has not set. Nothing, except in a working family.
     */
    public double studentInterestAt(double annualRate) { return 0; }

    /** What the bank will still lend one of these: the ceiling less what is owed, or nothing. */
    public double creditRoom(double disposablePer) {
        if (!cardLenderOpenForHarness) return 0;
        double access = cardAccess(disposablePer);
        return Math.max(0, HouseholdBalance.CREDIT_LIMIT_MONTHS * Math.max(0, disposablePer)
                * Math.max(access, revolving) - debt);
    }

    /**
     * A share of late balances charges off after allowing for monthly cures.
     * Its savings repay the creditor first and the remaining loan-book loss
     * belongs to the bank. No performing neighbour is shut out.
     *
     * @return debt written off, in total money
     */
    double chargeOff() {
        bankrupt = seizedSavings = cardWrittenOff = 0;
        shutOut -= shutOut / HouseholdBalance.LOCKOUT_MONTHS;
        if (debtFrozen()) return 0;
        double offShare = lateShare / Bank.CARD_CHARGE_OFF_MONTHS;
        double ended = lateDebt / Bank.CARD_CHARGE_OFF_MONTHS;
        double cured = lateDebt * Bank.CARD_CURE;
        double curedShare = lateShare * Bank.CARD_CURE;
        lateDebt = Math.max(0, lateDebt - ended - cured);
        lateShare = Math.max(0, lateShare - offShare - curedShare);
        revolving = Math.max(0, revolving - offShare);
        double cashBefore = Math.max(0, savings);
        double seized = Math.min(ended, cashBefore * offShare);
        seizedSavings = seized; savings -= seized; repaid += seized;
        debt = Math.max(0, debt - ended);
        /*
         * A SHARE THAT CAN PAY IS NOT BANKRUPT (HL2, call 2, 2026-12-10). The share
         * holds the cell's savings (the seizure above says so), and when they
         * cover the balance that ends it has just repaid it in full: nothing is
         * written off, so nobody is discharged, shut out or leaving. Until HL2
         * it was marked bankrupt all the same, a third of the 1900 city's
         * bankrupt household-months (seeds 0 and 1, months 240-900) and as
         * many of those who left over a bankruptcy. A share whose savings fall
         * short is discharged as before, its savings to the bank first (HL1).
         */
        if (cashBefore * offShare < ended) {
            bankrupt = offShare * households;
            shutOut += offShare;
            bankruptcyLeaving += offShare * HouseholdBalance.LEAVE_ON_BANKRUPTCY;
            bankruptcyCash += Math.max(0, cashBefore * offShare - seized) * HouseholdBalance.LEAVE_ON_BANKRUPTCY;
        }
        cardWrittenOff = Math.max(0, ended - seized);
        boundCards();
        return cardWrittenOff * households;
    }

    /**
     * What this cell could not fund of its card's interest and its student instalment stays owed, per household (HL2, REV-HL2 r2): a
     * lender does not forgive a missed payment. The interest goes on the card's balance, lent by the bank with the month's borrowing
     * (borrowed, so Game's lendToHouseholds() moves it and the bank books the interest in full), and late on it (REV-HL2 r3): a payment
     * missed at the ceiling is arrears, which chargeOff() ends or cures as any late balance. The instalment settle() took off the loan
     * goes back on it as arrears, the treasury booking only what was paid.
     */
    void keepOwed(double cardInterest, double instalment) {
        double onCard = Math.max(0, cardInterest), onLoan = Math.min(Math.max(0, instalment), studentRepaid);
        debt += onCard;
        lateDebt += onCard;
        borrowed += onCard;
        studentDebt += onLoan;
        studentRepaid -= onLoan;
    }

    /** Nothing to strike: the working is blank, the position stands. */
    void clearWorking() {
        minimumPaid = emergencyBill = cardWrittenOff = minimumDue = depositIncome = 0;
        allocation = null;
        disposable = 0; afterFixed = 0; interest = 0; drawn = 0; unfunded = 0;
        borrowed = 0; repaid = 0; banked = 0; want = 0; planned = 0; everyday = 0; rate = 0;
        subsistence = 0; bankrupt = 0; seizedSavings = 0; dividends = 0; sold = 0; carsSold = 0;
        luxuryWant = 0; mealWant = 0; spendable = 0; careSkipped = 0;
        paperSold = 0; paperIncome = 0;
        bondsSold = 0; bondIncome = 0;
        sentAbroad = 0; broughtHome = 0; foreignInterest = 0;
        studentBorrowed = 0; studentRepaid = 0; studentInterest = 0; evicted = 0;
        accountFee = 0; loanFee = 0;
        need = 0; foodMoney = 0; voucher = 0;
    }

    /** The cell is empty: no position either. */
    void clearAll() {
        savings = 0; debt = 0; households = 0; abroad = 0; studentDebt = 0;
        revolving = lateDebt = lateShare = shutOut = 0;
        bankruptcyLeaving = bankruptcyCash = 0;
        paper = 0; bonds = 0; bondFace.clear();
        homes.clear();
        cars = 0; mealsEaten = 0; carePaid = 1;
        groceriesGot = 0; groceriesAsked = 0; groceriesNeed = 0; assistance = 0;
        meansIncome = 0;
        java.util.Arrays.fill(shares, 0);
        java.util.Arrays.fill(basis, 0);
        lossCarried = 0; taxedGains = 0;
        java.util.Arrays.fill(taxShares, 0); java.util.Arrays.fill(taxClaim, 0);
        clearWorking();
    }

    /** Everything in money, in the new unit. Rates, counts, months, SHARES and DOLLARS do not move. */
    void redenominate(double scale) {
        savings *= scale;  debt *= scale;  dividends *= scale;  sold *= scale;
        lateDebt *= scale; minimumPaid *= scale; emergencyBill *= scale; cardWrittenOff *= scale; minimumDue *= scale; depositIncome *= scale;
        bankruptcyCash *= scale;
        for (int k = 0; k < basis.length; k++) basis[k] *= scale;
        lossCarried *= scale; taxedGains *= scale;
        for (int k = 0; k < taxClaim.length; k++) taxClaim[k] *= scale;
        // The bank's ceiling on it this month is money too (0.7.8); an
        // infinite one - lending freely - stays infinite.
        capitalCeiling *= scale;
        // The city's paper is in the city's money: it moves (0.7.1).
        paper *= scale;  paperSold *= scale;  paperIncome *= scale;
        // ...and so are its bonds (0.7.12).
        bondsSold *= scale;  bondIncome *= scale;
        bondFace.replaceAll((id, v) -> v * scale);
        recountBonds();
        // ...and the homes' money (HO1): the cost, the mortgage and what is owed; the homes and the homes behind are counts, and a contract is of a dollar first lent.
        for (HomePosition p : homes.values()) p.money(scale);
        /*
         * AND THE MONTH'S INVESTMENT INCOME, which is money like the rest of
         * this line and was left off it on the first try (2026-09-17).
         *
         * DenominationCheck went red on fourteen assertions, all of them a
         * tenth of a percent or less apart - the signature of a small
         * persistent difference rather than a threshold taken differently. A
         * reform divides every amount in the city by a hundred; this field was
         * left at its old size, so every household in the reformed city planned
         * its month believing it had a hundred times the dividend it had, and
         * the two cities parted immediately and gently.
         *
         * THE TEST FOR THIS LINE is simply: is the field money? Every new field
         * that is belongs here the day it is written. That is a cheaper rule
         * than the twenty-five constants of the other family, and this is its
         * first sighting.
         */
        investmentIncome *= scale;  meansIncome *= scale;
        if (allocation != null) allocation = allocation.scaled(scale);
        disposable *= scale;  afterFixed *= scale;  interest *= scale;
        drawn *= scale;  unfunded *= scale;  borrowed *= scale;  repaid *= scale;  seizedSavings *= scale;
        accountFee *= scale;  loanFee *= scale;
        banked *= scale;  want *= scale;  planned *= scale;  everyday *= scale;  subsistence *= scale;
        // Money, so it belongs on this line the day it is written. See the
        // note on investmentIncome above.
        luxuryWant *= scale;  mealWant *= scale;
        // ...and the plan's spendable and the care bill skipped are money
        // too; the share who paid (carePaid) is a share and stays.
        spendable *= scale;  careSkipped *= scale;
        // ...and the grocer's money (0.7.43); the baskets are baskets.
        foodMoney *= scale;  voucher *= scale;  assistance *= scale;
        /*
         * `mealsEaten` IS NOT HERE, and for `cars`' reason one paragraph down:
         * it is a COUNT OF DINNERS. A reform divides every amount of money in
         * the city by a hundred and it does not divide a plate of food.
         */
        sentAbroad *= scale;  broughtHome *= scale;  foreignInterest *= scale;
        studentDebt *= scale;  studentBorrowed *= scale;  studentRepaid *= scale;
        // Money, so on this line the day it was written; the rate it was
        // struck at is a ratio and stays.
        studentInterest *= scale;
        /*
         * `cars` IS NOT HERE AND THAT IS THE POINT. A reform divides every
         * amount of money by a hundred; it does not divide a car park. The
         * same sentence the note on `abroad` makes about dollars - a stock
         * denominated in something other than this city's money does not move
         * when this city's money does - and cars are denominated in cars.
         */
    }

    @Override
    public String toString() {
        Currency w = Currency.writing();
        return String.format("%s x%.1f: %s saved, %s owed", label(), households,
                w.write(String.format("%.3fk", savings)), w.write(String.format("%.3fk", debt)));
    }
}
