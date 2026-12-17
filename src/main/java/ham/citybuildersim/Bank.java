package ham.citybuildersim;

/**
 * The city's commercial bank: every loan in it, and every default.
 *
 * ==================== WHY THIS EXISTS ====================
 *
 * There were three lenders in this game and none of them was anybody. A sector
 * short of cash borrowed from `BusinessDebtManager`, the city sold bonds to a
 * market, and - since the household balance sheet went in - a family short of
 * the shop borrowed from nobody at all. Money arrived from outside the city and
 * interest disappeared out of it, and when a sector was written down in a
 * restructure the loss was written off against nothing.
 *
 * Jerus: "we need to add a commercial bank, which will be the one everyone,
 * everyone lends money from, the one earning all the interest, and the one
 * getting billed the horrible bankruptcies."
 *
 * So there is one now, and it is a building. What changes is not the arithmetic
 * of any single loan - the rates and schedules are the same - but that the
 * money has somewhere to come from and somewhere to go, and that somewhere can
 * run out and can be bankrupted.
 *
 * ==================== WHAT SETS THE PRICE ====================
 *
 * Two limits, and the tighter one binds - Jerus's answer, and it is the right
 * one because the two fail differently:
 *
 *   DEPOSITS. A bank lends a multiple of what the city has banked with it -
 *   households' savings and the sectors' cash. A city with no savings is a city
 *   with nothing to lend, whatever it has built.
 *
 *   BRANCHES were the second limit until 0.7.19: one branch reached
 *   DEPOSITS_PER_BRANCH of the city's savings, a founding-money constant, so
 *   a city with deep savings and one branch was a city queueing at one
 *   counter. Savings reach the bank wherever its branches are since then
 *   (online banking, Jerus's choice) - the limit is what the city has banked
 *   with it - and a branch is a counter for its CUSTOMERS, each one past
 *   the first, the city's charter, paying for itself from their fees (THE
 *   BRANCHES, BY THEIR CUSTOMERS). The second limit now is its CAPITAL, the
 *   book its equity carries (capitalLimit(); WHAT ACTUALLY CONSTRAINS A
 *   BANK, below).
 *
 * Past the tighter of the two the bank does not refuse - it funds the rest
 * at the central bank's window (abroad, until 0.7.0) and prices what that
 * money costs it into what it charges. Until 0.7.7 it also charged a STRAIN
 * PREMIUM, up to eighteen points on every rate in the city once the book
 * passed 80% of capacity and the full eighteen with no branch at all - the
 * "credit at a punitive rate" a city with no bank was asked to pay. It is
 * gone: a loan is priced from what it costs to make (WHAT A LOAN COSTS,
 * below), a city with no branch is priced the same way with the window as
 * its marginal money, and strain() survives only as a measure.
 *
 * ==================== WHAT IS AND IS NOT INSIDE ====================
 *
 * The bank holds cash and it is one of MoneyAudit's pools, so lending to a
 * SECTOR or to the CITY is now an internal transfer that cancels - the money
 * moves from the bank's account to theirs and back with interest, and none of
 * it enters or leaves the city any more. That is a strictly better identity
 * than the one it replaces, where both ends were the outside world.
 *
 * HOUSEHOLDS ARE STILL OUTSIDE IT, as they have always been - wages leave the
 * audited system and rent and shopping come back into it - so lending to a
 * family is a real outflow and its repayments are real inflows. Their savings
 * are counted as deposits for the capacity above WITHOUT being held as the
 * bank's cash, which is the one deliberate fudge here and is stated rather than
 * hidden: the alternative is to make every household a pool, which is a
 * different and much larger model.
 *
 * A write-off costs the bank its BOOK, not its cash. Writing off a loan is the
 * loss of a receivable; the money went out the door months ago.
 */
public class Bank {

    private final BankRules rules = new BankRules();
    public BankRules rules() { return rules; }
    /** Its borrowers and connected groups, and the large-exposure limit held against its Tier 1 capital, its equity with the city's preferred (LE1). */
    private final LargeExposures largeExposures = new LargeExposures(this::equity, () -> rules.get(BankRules.Dial.LARGE_EXPOSURE),
            () -> this.branches > 0);
    public LargeExposures largeExposures() { return largeExposures; }
    /** The city's rules for lending to households (HO4): the card's cap and minimum, the home loan's stress test, GDS, TDS, down payment and amortization. Saved beside the rules. */
    private final CreditRules credit = new CreditRules();
    public CreditRules credit() { return credit; }
    public double windowSpread() { return rules.get(BankRules.Dial.WINDOW_SPREAD); }
    public double mortgageLoanToCost() { return rules.get(BankRules.Dial.MORTGAGE_LTC); }
    public double businessLoanToAssets() { return rules.get(BankRules.Dial.BUSINESS_LTA); }
    public double capitalMinimum() { return rules.get(BankRules.Dial.CAPITAL_MINIMUM); }
    public double leverageMinimum() { return rules.get(BankRules.Dial.LEVERAGE_MINIMUM); }
    public double reserveRequired() { return depositsGathered() * rules.get(BankRules.Dial.RESERVE_REQUIREMENT); }
    public double usableDeposits() { return Math.max(0, depositsGathered() - reserveRequired()); }

    /* ------------------------------- the dials ------------------------------- */

    /**
     * How many times its deposits the bank will lend.
     *
     * Six is a plain, conservative commercial multiple - deep enough that a
     * young city is not gated on its own savings before it has any, and tight
     * enough that a city which lends against nothing pays for it.
     */
    public static final double LEVERAGE = 6;

    /*
     * ================= WHAT ACTUALLY CONSTRAINS A BANK =================
     *
     * Jerus: "i just want it to be what banks do."
     *
     * What used to be here was BOOK_PER_BRANCH - an invented ceiling saying one
     * building could carry $400M of loans and no more. It was legible and it was
     * not a thing. A real bank is held back by two entirely different limits,
     * and both of them are now numbers this class already had lying around:
     *
     *   CAPITAL. It must hold equity against its risk-weighted assets. This is
     *   the binding one, it is the reason a bank that loses money must lend
     *   less, and it is what makes a run of write-offs into a credit crunch
     *   rather than a bad month. Basel says eight percent; so does this.
     *
     *   FUNDING. It can only lend money it has, and what it has is what the city
     *   has banked with it, levered. Branches were what let it reach that money
     *   until 0.7.19 - which was what branches were FOR, rather than being a cap
     *   on the book; since then a bank with one branch reaches all of it (THE
     *   DEPOSITS ARE NOT CAPPED BY BRANCHES).
     *
     * The pleasing part is that this makes the bank's own profitability the
     * thing that lets the city borrow more. Nothing had to be invented to get
     * there; the equity was already on the balance sheet.
     */

    /** Equity a bank must hold against its risk-weighted book. */
    public static final double CAPITAL_RATIO = .08;

    /**
     * Equity a bank must hold against everything it has lent, whatever that
     * weighs: 3%, Basel III's leverage ratio (0.7.11, round 2). The rule is
     * Tier 1 capital of at least 3% of the exposure measure, which is the
     * on-balance-sheet assets at their accounting value with no risk weight
     * at all (BCBS, "Basel III leverage ratio framework and disclosure
     * requirements", January 2014; LEV20 and LEV30 in the consolidated
     * framework). OSFI applies it in Canada at 3%, and 3.5% for the six
     * domestic systemically important banks; this is Basel's 3%.
     *
     * THE BACKSTOP TO THE RISK WEIGHTS, and built for the case round 1 of
     * this batch found. Jerus: "Basel leverage ratio." The landlords'
     * insured mortgages weigh nothing (RISK_INSURED_MORTGAGE). So a bank
     * whose book was mostly mortgages held its capital against almost
     * nothing and paid itself down to that. Measured, its equity at year
     * 100 was half the 0.7.10 bank's and at year 200 a sixth, and it failed
     * 219 times against 42 over the eight default seeds.
     *
     * Every requirement the bank compares its capital to is now the larger
     * of the two, minimumEquity(). Its own target and band scale with it in
     * the proportion it chose on the risk side (leverageTarget()).
     *
     * A FLOOR WEIGHT, IN EFFECT: LEVERAGE_RATIO_MIN / CAPITAL_RATIO is 37.5%.
     * A dollar lent never ties up less capital than a dollar weighing that,
     * which is how the insured mortgage's price carries capital
     * (capitalPerDollar()). Every other loan here weighs 100% and is
     * unchanged.
     */
    public static final double LEVERAGE_RATIO_MIN = .03;

    /*
     * THE DEPOSITS ARE NOT CAPPED BY BRANCHES (0.7.19). Jerus, on "Bank deposit
     * cap rises with prices", chose "Drop it: online banking": "Savings reach
     * the bank wherever its branches are, so it funds its loans from deposits
     * rather than the central bank's window. Real deposits aren't capped by
     * branch count."
     *
     * WHAT IT REPLACED. DEPOSITS_PER_BRANCH, $250M a branch (US deposits over
     * US branches, about $18tn across roughly 71,000), capped what the bank
     * could gather at branches x that - a founding-money constant that moved
     * only with a currency reform. In Jerus's 0.7.14 city $1.24 trillion was
     * banked and 24 branches gathered $6.0B of it; the bank's capacity sat at
     * $36B from year ninety and its $86.5B book was funded at the central
     * bank's window, $72.95B of advances, while the savings earned the
     * deposit rate on money the bank could not lend (the trace's Q6).
     *
     * WHAT LIMITS DEPOSITS NOW is what the city has banked: every household's
     * savings and every business's cash (depositsGathered()), the same figure
     * the savers are paid on. The funding limit is that, levered
     * (fundingLimit()), and it almost never binds past the first years:
     * CAPITAL does (capitalLimit()), and the window funds only what the
     * city's own deposits do not.
     */

    /**
     * What the shareholders put up when a branch opens.
     *
     * A bank cannot start without capital - with none it has no capacity, and
     * with no capacity it can never earn any, which is a bank that can never
     * exist. So opening a branch is an equity injection as well as a building,
     * which is what incorporating a bank actually is. Deliberately more than the
     * premises cost: capital is not the same thing as a building.
     *
     * At the ratio above, one branch's capital supports about $400M of
     * risk-weighted lending - the figure the old invented cap used, arrived at
     * this time rather than asserted.
     *
     * CHECKED AGAINST THE WORLD 2026-09-10 and left alone, which is worth
     * recording because the two constants either side of it both moved: US
     * banks hold about $2.2tn of equity across roughly 71,000 branches, which
     * is $31M each. This says $32M. It was already right.
     *
     * Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1).
     */
    public static final double PAID_IN_PER_BRANCH = 32_000 * PriceLevel.FACTOR;

    /** The same, in today's money - struck at the expected price level since 0.7.42 (seedConstants(), from Game.restrikeMoneyConstants()). */
    private double paidInPerBranch = PAID_IN_PER_BRANCH;

    /** One founding unit in current money, for arithmetic tolerances. */
    private double moneyScale = 1;

    /* ---------------------- what a dollar of book WEIGHS ---------------------- */

    /*
     * Jerus: "its not just cash, it can use short term debt as lending
     * instruments no? such as the tbills i issue?"
     *
     * It always could - a city bond has been on this bank's book since the day
     * it was written, because the bank is what buys the paper. What was wrong
     * was that the book was a FLAT SUM: a three-month treasury bill consumed
     * exactly as much of the bank's capacity as a twenty-year mortgage on a
     * steel foundry.
     *
     * That is wrong on both of the axes a banker actually cares about. Sovereign
     * paper does not default, and short paper repays itself before you have
     * finished worrying about it. A bank holds bills INSTEAD of cash, which is
     * the opposite of treating them as risk assets.
     *
     * So capacity is now measured against a WEIGHTED book, while the balance
     * sheet still shows what is actually owed. Two different questions, two
     * different numbers, and the getters say which is which.
     */

    /** The city cannot default on its own paper. */
    public static final double RISK_CITY = .20;

    /** A business can be restructured, and in this game regularly is. */
    public static final double RISK_BUSINESS = 1.00;

    /** ...and a family can be discharged. Revolving, so it never runs off. */
    public static final double RISK_HOUSEHOLD = 1.00;

    /**
     * A foreign carry borrower, against the risk weights above.
     *
     * A hundred percent, the same as a business or a household, and NOT the
     * city's twenty. They are a good credit - a bank or a fund, borrowing a
     * currency rather than a project - but they are not a sovereign, they are
     * not here, and the money is gone the moment it is lent. Weighting them
     * lower would let the book grow on capital that is not really behind it,
     * which is the shape of every banking crisis in the record.
     *
     * Jerus's call is that they never default, so this weight does no
     * loss-absorbing work today. It does capacity work: it is what stops the
     * carry book from being free.
     */
    public static final double RISK_CARRY = 1.00;

    /**
     * An insured mortgage (0.7.11): 0%. The city insures it as the Government
     * of Canada backs CMHC, and under the Basel III final standard (CRE20) an
     * exposure guaranteed by the sovereign in its own currency takes the
     * sovereign's weight, which is nothing - the reason a CMHC-insured
     * mortgage weighs nothing at a Canadian bank. For comparison, the same
     * loan uninsured - income-producing residential real estate at 80-90% of
     * its value - would weigh 60% there. So under the risk weights it ties
     * up no capital. Since round 2 of 0.7.11 the leverage ratio still asks
     * equity of it, as of every dollar lent: its price carries the capital
     * that ties up at the bank's leverage target (capitalPerDollar(),
     * insuredMortgageRate()), and the capital rule rations it while the
     * leverage requirement is the larger (BusinessDebtManager, THE
     * LANDLORDS' MORTGAGES).
     */
    public static final double RISK_INSURED_MORTGAGE = 0.0;

    /** An uninsured home mortgage (HO1): 35%, OSFI's Capital Adequacy Requirements (2027) chapter 4, Table 10, the weight of a residential mortgage in the 70-80% loan-to-value band that a buyer putting 20% down starts in. */
    public static final double RISK_UNINSURED_MORTGAGE = 0.35;

    /** What a loan repaying tomorrow weighs against one repaying never. */
    public static final double SHORTEST_WEIGHT = .40;

    /** Months of remaining term at which a loan weighs its full amount. */
    public static final double LONG_TERM_MONTHS = 60;

    /**
     * How much of its face a loan with this long left to run counts for.
     *
     * Straight-line rather than anything cleverer, because the shape of this
     * curve is not knowledge anybody has - what matters is that it slopes, and
     * that a bill maturing in a quarter is cheap to hold.
     */
    public static double maturityWeight(double remainingMonths) {
        double travelled = Math.max(0, Math.min(1, remainingMonths / LONG_TERM_MONTHS));
        return SHORTEST_WEIGHT + (1 - SHORTEST_WEIGHT) * travelled;
    }

    /** How much of its capacity the bank lends before it counts itself full: the carry trade is lent only the room below it. It set where the strain premium began until 0.7.7, and what a branch was worth until 0.7.19. */
    public static final double EASY_STRAIN = .80;

    /*
     * BUILD_AT_STRAIN, 0.70, was where the private sector started building a
     * branch, ahead of the bank filling its capacity, until 0.7.19: a branch
     * reached savings then, so a strained bank needed one. It reaches
     * customers now (THE BRANCHES, BY THEIR CUSTOMERS), and strain() is a
     * measure the Bank tab reads.
     */

    /* ------------------------------ the position ------------------------------ */

    private double cash;
    private double branches;
    private double deposits;

    /** The two halves of that, because they are paid separately. */
    private double householdDeposits;
    private double sectorDeposits;

    /** What is lent out, by whom it is owed. The BALANCE SHEET figure. */
    private double sectorBook;
    private double cityBook;
    private double householdBook;

    /**
     * The insured mortgages inside sectorBook (0.7.11): part of what the
     * businesses owe, weighed at RISK_INSURED_MORTGAGE rather than
     * RISK_BUSINESS, so the weight table shows them as their own row. Set
     * by Game.refreshBank() beside the book, off the loans themselves.
     */
    private double mortgageBook;
    private double mortgageWeighted;

    /**
     * The households' home mortgages inside householdBook (HO1), the insured
     * ones apart: the whole of them and the insured part of that, so what the
     * cards and lines hold is householdBook less the first (getCardBook()).
     * Set by Game.refreshBank() beside the book, off the households' own
     * positions (HouseholdBalance.homeMortgageBalance()); a Bank built by
     * hand holds none. Like mortgageBook they are PART of their book, so
     * getBook(), the window's collateral and the stable funding it needs read
     * them as lent to families.
     */
    private double homeMortgageBook;
    private double insuredHomeMortgageBook;

    /**
     * ...and what the businesses owe it sector by sector, in Sectors.KEYS
     * order, with the interim financing (InterimLoan) apart (0.7.13): the
     * Balance sheet page's detail, set by Game.refreshBank() from the same
     * loans sectorBook was summed from. A Bank built by hand holds none.
     */
    private final double[] loansBySector = new double[Sectors.KEYS.length];
    private final double[] interimBySector = new double[Sectors.KEYS.length];
    private double interimBook;

    /** What the treasury paid it this month on insured mortgages the month's defaults wrote down (0.7.11): cash for a claim on its book, so no income and no loss. */
    private double insuranceClaims;

    /** The same three, weighted for risk and remaining term. What CAPACITY sees. */
    private double sectorWeighted;
    private double cityWeighted;
    private double householdWeighted;

    /* --------------------------- the month's working --------------------------- */

    private double interestEarned;
    private double writeOffs;
    private double payroll;
    private double upkeep;
    private double lentToHouseholds;
    private double repaidByHouseholds;
    private double fundingCost;

    /** The part on the actual advance still held past the active tranche, saved with the month's statement lines. */
    private double windowOwedCost;
    /** BWP1: the past-due increment on the window principal owed past its tranche, inside windowFundingCost. */
    private double windowPastDueCost;

    /**
     * WHAT ITS SPARE CASH EARNS: THE POLICY RATE, AT THE CENTRAL BANK (0.7.0).
     *
     * Its spare cash - cashReserves(), what it has not lent - is its reserves
     * at the central bank, and it is paid the POLICY RATE on them by the
     * central bank, in money made for the purpose (CentralBank
     * .payInterestOnReserves()). That is the floor under every rate in the
     * city: no bank lends below what it earns by doing nothing, so the dial
     * is the price of money rather than a suggestion on top of it. And what
     * savers are paid is a share of the dial itself since 0.7.7, never more
     * than the interest margin this line is part of can pay (WHAT TO PAY
     * SAVERS); until then it was a share of what the bank earned, and the
     * deposit rate rose with the dial through this line.
     *
     * IT WAS PLACED ABROAD, AT THE WORLD'S RATE, until 0.7.0 - PLACEMENT_RATE,
     * which was DebtManager.WORLD_BASE_RATE, declared to the audit as income
     * from abroad. The rest of this note is how it came to be placed at all,
     * and stands as history.
     *
     * A bank with money it has not lent does not keep it in a drawer; it
     * places it - overnight, in bills, abroad - at the risk-free rate, and
     * that is most of what a bank in a town with nothing to finance lives
     * on. This one kept it in a drawer. Its cash position is symmetric by
     * design - negative is borrowing, deposits first and the market for the
     * rest, and the market tranche is charged for (fundToCover) - but the
     * positive side earned nothing, so a bank whose borrowers had all repaid
     * paid its tellers out of its capital until there was none.
     *
     * Measured on the playtest's first city once the landlords stopped
     * over-borrowing (the sector template): the book fell to nothing for
     * nineteen centuries, the bank drained from $330M of equity to $195M on
     * payroll alone, and the first sector that then borrowed and defaulted
     * - the mines, $420M written down - took it under, twice, and it never
     * fully stood up again. Before the template the same bank had been
     * carried by a landlord borrowing a billion; that was fortune, not a
     * rule, and the rule is this: idle reserves are placed at the world's
     * base rate. The mirror of the wholesale funding line, and declared to
     * the audit the same way - income from abroad, the way a foreign
     * coupon is income to it. (Both lines are the central bank's now, and
     * declared as money it made and destroyed: Scope.MONEY.)
     */
    private double placementIncome;
    private double openingEquity;

    /* ------------------------------- the month ------------------------------- */

    /**
     * The fourth book: what foreigners have borrowed to take abroad.
     *
     * It has to be a book rather than a hole in the cash, and that is not a
     * bookkeeping nicety. lend() is three lines - cash -= amount - and equity
     * is cash plus book less liabilities, so lending through it would have
     * dropped the bank's equity by the whole principal and walked it into
     * resolveIfFailed() on the first loan. The money is gone; the CLAIM is the
     * asset. See CapitalFlows.carryTakeMonth().
     */
    private double carryBook;
    private double carryLent, carryRepaid, carryInterest;

    /**
     * Re-reads the city and re-prices credit.
     *
     * @param branches      finished bank buildings
     * @param householdSavings what the families have banked
     * @param sectorCash    what the businesses are holding
     */
    public void refresh(double branches, double householdSavings, double sectorCash,
                        double sectorBook, double cityBook, double householdBook) {
        this.branches = Math.max(0, branches);
        this.householdDeposits = Math.max(0, householdSavings);
        this.sectorDeposits = Math.max(0, sectorCash);
        this.deposits = this.householdDeposits + this.sectorDeposits + this.foreignDeposits;
        this.sectorBook = Math.max(0, sectorBook);
        this.cityBook = Math.max(0, cityBook);
        this.householdBook = Math.max(0, householdBook);
        /*
         * Unweighted until told otherwise, so a Bank built by hand behaves the
         * way it reads. Game walks the actual loan lists and calls
         * setWeightedBook() a line later; nothing else knows the terms.
         */
        this.sectorWeighted = this.sectorBook;
        this.cityWeighted = this.cityBook;
        this.householdWeighted = this.householdBook;
        this.mortgageBook = 0;
        this.mortgageWeighted = 0;
        this.homeMortgageBook = 0;
        this.insuredHomeMortgageBook = 0;
        // ...and its loans by sector and the interim financing among them (0.7.13).
        java.util.Arrays.fill(this.loansBySector, 0);
        java.util.Arrays.fill(this.interimBySector, 0);
        this.interimBook = 0;
        // ...and its bonds (0.7.12), which Game sets beside the rest.
        this.bondBook = 0;
        this.bondWeighted = 0;
        this.bondFace = 0;
    }

    /**
     * The same book, weighed by what each loan actually is.
     *
     * Called immediately after refresh() by whoever can see the individual
     * loans - the bank cannot, and should not have to. Passing figures that do
     * not correspond to the gross book above is a way to make capacity lie, so
     * there is exactly one caller: Game.refreshBank().
     */
    public void setWeightedBook(double sector, double city, double household) {
        this.sectorWeighted = Math.max(0, sector);
        this.cityWeighted = Math.max(0, city);
        this.householdWeighted = Math.max(0, household);
    }

    /**
     * ...and the insured mortgages inside the businesses' book (0.7.11), which
     * the weight table shows at RISK_INSURED_MORTGAGE. Game.refreshBank()
     * sets it with the weighted book; a Bank built by hand holds none.
     */
    public void setMortgageBook(double insured, double weighted) {
        this.mortgageBook = Math.max(0, Math.min(insured, sectorBook));
        this.mortgageWeighted = Math.max(0, Math.min(weighted, sectorWeighted));
    }

    /** The insured mortgages it holds, part of getSectorBook(). */
    public double getMortgageBook() { return mortgageBook; }

    /**
     * ...and the households' home mortgages inside THEIR book (HO1): the
     * insured and the uninsured, which the weight table's FAMILIES row
     * carries at the weights Game.refreshBank() sets with them
     * (RISK_INSURED_MORTGAGE, RISK_UNINSURED_MORTGAGE). Each is clamped at
     * nothing and the two together at householdBook, as setMortgageBook()
     * clamps its part of the businesses'. Set after refresh(); a Bank built
     * by hand holds none.
     */
    public void setHomeMortgageBook(double insured, double uninsured) {
        double i = Math.max(0, Math.min(insured, householdBook));
        double u = Math.max(0, Math.min(uninsured, householdBook - i));
        this.insuredHomeMortgageBook = i;
        this.homeMortgageBook = i + u;
        homeLentInsured = homeLentUninsured = 0;              // the book is struck: what was lent is in it
    }

    /** The home mortgages it holds, insured and not, part of getHouseholdBook(). */
    public double getHomeMortgageBook() { return homeMortgageBook; }

    /** ...the insured part of them, part of getHomeMortgageBook(). */
    public double getInsuredHomeMortgageBook() { return insuredHomeMortgageBook; }

    /** What the families owe it on their cards and lines: the households' book less the home mortgages. */
    public double getCardBook() { return householdBook - homeMortgageBook; }

    /**
     * ...and the rest of the businesses' book by sector, with the interim
     * financing apart (0.7.13): for each sector in Sectors.KEYS order, its
     * loans that are neither an insured mortgage nor interim financing, and
     * its interim financing. Game.refreshBank() sets them beside the
     * mortgages, off the same loans.
     */
    public void setSectorLoans(double[] loans, double[] interim) {
        interimBook = 0;
        for (int i = 0; i < loansBySector.length; i++) {
            loansBySector[i] = loans != null && i < loans.length ? Math.max(0, loans[i]) : 0;
            interimBySector[i] = interim != null && i < interim.length ? Math.max(0, interim[i]) : 0;
            interimBook += interimBySector[i];
        }
    }

    /** The held local-money book amounts read by the next startMonth's sheet and opening equity.
     * The deposit components already have their own save; their held sum also needs carrying.
     * Since LE1, the city book's weight as well (cityWeighted, null in an older save's record):
     * the desk's trades since the month's last refresh reweigh it in proportion
     * (addToCityBook(), sellPaperBack()), and the load's refresh re-derives it paper by paper
     * at each piece's months left, which is not the same figure. */
    public record HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook,
                            double mortgageBook, double interimBook, double bondBook,
                            double[] loansBySector, double[] interimBySector,
                            double homeMortgageBook, double insuredHomeMortgageBook, Double cityWeighted) {
        public HeldBooks {
            loansBySector = loansBySector == null ? null : loansBySector.clone();
            interimBySector = interimBySector == null ? null : interimBySector.clone();
        }
        /** The components before HO1's home mortgages, which are none. */
        public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook,
                         double mortgageBook, double interimBook, double bondBook,
                         double[] loansBySector, double[] interimBySector) {
            this(deposits, sectorBook, cityBook, householdBook, mortgageBook, interimBook, bondBook,
                    loansBySector, interimBySector, 0, 0);
        }
        /** ...and before LE1's weighted city book, which the load's refresh then re-derives. */
        public HeldBooks(double deposits, double sectorBook, double cityBook, double householdBook,
                         double mortgageBook, double interimBook, double bondBook,
                         double[] loansBySector, double[] interimBySector,
                         double homeMortgageBook, double insuredHomeMortgageBook) {
            this(deposits, sectorBook, cityBook, householdBook, mortgageBook, interimBook, bondBook,
                    loansBySector, interimBySector, homeMortgageBook, insuredHomeMortgageBook, null);
        }
        @Override public double[] loansBySector() { return loansBySector == null ? null : loansBySector.clone(); }
        @Override public double[] interimBySector() { return interimBySector == null ? null : interimBySector.clone(); }
    }

    public HeldBooks heldBooksForSave() {
        return new HeldBooks(deposits, sectorBook, cityBook, householdBook, mortgageBook,
                interimBook, bondBook, loansBySector, interimBySector,
                homeMortgageBook, insuredHomeMortgageBook, cityWeighted);
    }

    /** Put the held books over the load's final refresh and deposit reconstruction, without settling anything. */
    public void restoreHeldBooks(HeldBooks saved) {
        if (saved == null) return;
        double[] loans = saved.loansBySector(), interim = saved.interimBySector();
        if (loans == null || loans.length != loansBySector.length
                || interim == null || interim.length != interimBySector.length) return;
        deposits = saved.deposits();
        sectorBook = saved.sectorBook();
        cityBook = saved.cityBook();
        householdBook = saved.householdBook();
        mortgageBook = saved.mortgageBook();
        homeMortgageBook = saved.homeMortgageBook();
        insuredHomeMortgageBook = saved.insuredHomeMortgageBook();
        interimBook = saved.interimBook();
        bondBook = saved.bondBook();
        System.arraycopy(loans, 0, loansBySector, 0, loansBySector.length);
        System.arraycopy(interim, 0, interimBySector, 0, interimBySector.length);
        // LE1: the city book at the weight the month left it, over the refresh's paper-by-paper one, so the capital rule
        // the next month reads at its top (Game.startOfMonthUpdate(), before its first refreshBank()) is the running
        // city's. A save from before LE1 keeps the re-derived weight, as every load did: the book's own weight at each
        // piece's months left, the one that refresh strikes anyway. The bond book needs no such carry:
        // strikeBankBonds() runs after the market's step, the last thing in the month to move it.
        Double weight = saved.cityWeighted();
        if (weight != null && Double.isFinite(weight)) cityWeighted = Math.max(0, weight);
    }

    /** What the sector at this index of Sectors.KEYS owes it outside its insured mortgages and its interim financing. */
    public double getLoansToSector(int sector)   { return loansBySector[sector]; }
    /** ...and its interim financing. */
    public double getInterimToSector(int sector) { return interimBySector[sector]; }
    /** The interim financing it holds, every sector's: part of getSectorBook(). */
    public double getInterimBook()               { return interimBook; }
    /** What the businesses owe it outside the insured mortgages and the interim financing: the sector book less both. */
    public double getBusinessLoans()             { return sectorBook - mortgageBook - interimBook; }

    /**
     * THE CITY PAYS AN INSURED LOSS (0.7.11): cash from the treasury for the
     * part of a borrower's write-down that came off an insured mortgage. Its
     * book loses that balance at the next refresh; the cash replaces it, so
     * neither its income nor its equity moves - the loss is the insurer's.
     * A transfer between two pools, which the money audit sees cancel.
     */
    public void receiveInsuranceClaim(double amount) {
        if (!(amount > 0)) return;
        cash += amount;
        insuranceClaims += amount;
    }

    /** What the treasury paid it on insured mortgages this month. */
    public double getInsuranceClaims() { return insuranceClaims; }

    /* =====================================================================
       THE CORPORATE BONDS IT HOLDS (0.7.12)

       Jerus: "banks also buy them as, only if it wants." The bank buys a
       business's bond only when the bond earns what an equal loan to that
       business would (BondMarket, THE PARTICIPANTS), and holds it as it
       holds a loan: on its book at what it paid for it (its cost - held to
       collect, not marked), weighed in its capital at the weight a loan to
       the issuer carries (RISK_BUSINESS, for the months left; Game
       .refreshBank()), counted in the book's concentration, and set aside
       for in the issuer's allowance at the bonds' loss given default
       (provide()). The coupons are interest from a business, inside the
       pools; a bond sold or repaid for more or less than it cost is a gain
       or a loss on the month's statement (BOND_GAINS); what a default takes
       off it is a write-off like its loans'. And it is the underwriter: an
       issue's costs are its fee (UNDERWRITING), as the city's cost of
       issuance has always been its.
       ===================================================================== */

    /** What its bonds cost it, less what defaults took: their carrying value, on its book. */
    private double bondBook;
    /** ...weighed as loans to their issuers. */
    private double bondWeighted;
    /** ...and their face. */
    private double bondFace;
    /** The month's gain on bonds sold or repaid over what they cost it, its underwriting fees, and its coupons. */
    private double bondGains, underwritingFees, interestFromBonds;

    /**
     * The bonds on its book as the market holds them - what they cost it,
     * weighed, and their face - set by Game.refreshBank() beside the other
     * books. A Bank built by hand holds none.
     */
    public void setBondBook(double carrying, double weighted, double face) {
        this.bondBook = Math.max(0, carrying);
        this.bondWeighted = Math.max(0, weighted);
        this.bondFace = Math.max(0, face);
    }

    /** It buys a bond: cash out, the bond on its book at what it paid, and what that weighs (RISK_BUSINESS for the months left, as Game.refreshBank() weighs it). Equity does not move. */
    public void buyBond(double cost, double weighted) {
        if (!(cost > 0)) return;
        cash -= cost;
        bondBook += cost;
        bondWeighted += Math.max(0, weighted);
    }

    /** It sells one: cash in, what it cost off its book, the difference a gain or a loss this month. */
    public void sellBond(double proceeds, double cost) {
        double off = Math.max(0, Math.min(cost, bondBook));
        cash += Math.max(0, proceeds);
        if (bondBook > 0) bondWeighted *= (bondBook - off) / bondBook;
        bondBook -= off;
        bondGains += Math.max(0, proceeds) - off;
    }

    /** ...or its issuer repays it at maturity: the face in, what it cost off its book. */
    public void redeemBond(double face, double cost) { sellBond(face, cost); }

    /** A default took this much of what its bonds cost it off its book: the write-off is booked with the issuer's loans' (writeOffSector()). */
    public void bondsWrittenDown(double cost) {
        double off = Math.max(0, Math.min(cost, bondBook));
        if (bondBook > 0) bondWeighted *= (bondBook - off) / bondBook;
        bondBook -= off;
    }

    /** The coupons on its bonds this month: interest from a business, inside the pools. */
    public void takeBondCoupons(double amount) {
        if (!(amount > 0)) return;
        cash += amount;
        interestEarned += amount;
        internalInterest += amount;
        interestFromBonds += amount;
    }

    /** Its fee for bringing an issue - the issue's costs, out of the proceeds: a transfer between two pools. */
    public void takeUnderwriting(double fee) {
        if (!(fee > 0)) return;
        cash += fee;
        underwritingFees += fee;
    }

    /** What its bonds cost it, on its book; their face; what they weigh. */
    public double getBondBook()      { return bondBook; }
    public double getBondFace()      { return bondFace; }
    public double getBondWeighted()  { return bondWeighted; }
    /** The month's gain on bonds sold or repaid, its underwriting fees, and its coupons. */
    public double getBondGains()     { return bondGains; }
    public double getUnderwritingFees() { return underwritingFees; }
    public double getInterestFromBonds() { return interestFromBonds; }

    /* ---------------------------------------------------------------- loans sold (LP1) */

    /** The loans it has sold as packages, and what the buyers and the market's pool still owe on them (LoanPackage.Book). */
    private final LoanPackage.Book packages = new LoanPackage.Book();
    /** The month's gain on loans sold over their balance, the interest it passed to the buyers of its packages, the servicing it kept of it, and the losses the buyers bore. */
    private double packageGains, passedInterest, servicingFees, passedLosses;

    /** The sold packages' book: live packages, the buyers' memory and the month's tallies. */
    public LoanPackage.Book packages() { return packages; }

    /**
     * It sells a package of one kind of home mortgage: the balance leaves its household book at once, with its weight (insured loans weigh
     * RISK_INSURED_MORTGAGE, uninsured RISK_UNINSURED_MORTGAGE, as Game.refreshBank() weighs them), the buyer's money comes in, and the
     * difference is a gain or a loss this month. Equity moves by that alone.
     */
    public void sellPackage(LoanPackage.Kind kind, double balance, double proceeds) {
        if (!(balance > 0)) return;
        double weight = switch (kind) {
            case INSURED -> RISK_INSURED_MORTGAGE;
            case UNINSURED -> RISK_UNINSURED_MORTGAGE;
            case CARDS -> RISK_HOUSEHOLD;                  // the card book weighs what the cards do
        };
        cash += Math.max(0, proceeds);
        if (kind == LoanPackage.Kind.INSURED) insuredHomeMortgageBook = Math.max(0, insuredHomeMortgageBook - balance);
        if (kind != LoanPackage.Kind.CARDS) homeMortgageBook = Math.max(0, homeMortgageBook - balance);
        householdWeighted = Math.max(0, householdWeighted - balance * weight);
        householdBook = Math.max(0, householdBook - balance);   // the book is struck again at the next refresh: the gain is the whole price less the whole balance, whatever it stood at
        packageGains += Math.max(0, proceeds) - balance;
    }

    /**
     * The month's pass-through to the holders of its packages: the loans' interest less its servicing fee, and the principal they were
     * repaid, go out of its cash; the interest is an expense and the servicing an income, and the losses the holders bore lower its provision
     * (the whole write-off was booked, and part of it was theirs).
     */
    public void passToHolders(double interest, double servicing, double principal, double losses) {
        cash -= interest - servicing + principal;
        passedInterest += interest;
        servicingFees += servicing;
        passedLosses += losses;
    }

    /** The month's gain on packages sold over the balance they took off its book. */
    public double getPackageGains()   { return packageGains; }
    /** The loans' interest passed on to the buyers of its packages this month, before its servicing fee. */
    public double getPassedInterest() { return passedInterest; }
    /** The servicing fee it kept of that interest this month. */
    public double getServicingFees()  { return servicingFees; }
    /** The losses the buyers of its packages bore this month, which lower its provision. */
    public double getPassedLosses()   { return passedLosses; }

    /* ---------------------------------------------------------------- carry */

    /**
     * Lend to a foreigner who is about to take it abroad.
     *
     * Cash out, book up: the claim replaces the money, so equity does not move
     * on the loan itself. What DOES move is the strain - the book is bigger
     * against the same capital - and that is the feedback that closes the
     * trade's own window, because the carry trade is lent only headroom(),
     * the room below EASY_STRAIN (until 0.7.7 the strain premium also raised
     * the rate the carry spread is measured against).
     */
    public void lendCarry(double amount) {
        if (amount <= 0) return;
        cash -= amount;
        carryBook += amount;
        carryLent += amount;
    }

    /** ...and they bring it home. Book down, cash back. */
    public void repayCarry(double amount) {
        if (amount <= 0) return;
        double paid = Math.min(amount, carryBook);
        cash += paid;
        carryBook -= paid;
        carryRepaid += paid;
    }

    /**
     * The coupon, which arrives from abroad.
     *
     * Counted in interestEarned like any other, and ALSO in its own counter,
     * because MoneyAudit's "+ bank InterestEarned" line is DOMESTIC and this
     * money crossed a border. The audit subtracts it there and books it as
     * income, exactly as it did for the bank's placements abroad until they
     * came home to the central bank in 0.7.0.
     */
    public void takeCarryInterest(double amount) {
        if (amount <= 0) return;
        cash += amount;
        interestEarned += amount;
        carryInterest += amount;
    }

    /**
     * The carry book, set from the stock that owns it.
     *
     * NOT saved, and it does not need to be: the bank's other three books are
     * rebuilt every month from the debts themselves, and this one is rebuilt
     * the same way from CapitalFlows' carry stock, which IS saved. One source
     * of truth, and a reload cannot disagree with a played month. Exactly the
     * pattern setForeignDeposits() already uses for hot money.
     */
    public void setCarryBook(double amount) { this.carryBook = Math.max(0, amount); }

    public double getCarryBook()     { return carryBook; }
    public double getCarryLent()     { return carryLent; }
    public double getCarryRepaid()   { return carryRepaid; }
    public double getCarryInterest() { return carryInterest; }

    /* =====================================================================
       WHAT A LOAN COSTS, AND SO WHAT IT IS PRICED AT (0.7.7)

       Jerus: "lets make banks realistic, and remember, its a business, it
       wants to make money."

       Until 0.7.7 a loan here was the city's own rate, floored on this
       bank's blended cost of funds plus MIN_MARGIN, plus ratePremium(): up to
       eighteen points on every rate in the city once the book passed 80% of
       capacity, and the full eighteen with no branch, no equity or a failed
       bank. A strained bank raising every rate caused the defaults, the
       write-offs and the lost equity that strained it further - a 90-year
       played city (0.7.5) failed its bank twice that way, $450M and $1.3B
       written off - and no bank anywhere prices like that. A real one adds
       up four costs:

         THE FUNDS-TRANSFER PRICE - what the next dollar costs it for the
         loan's term: the policy rate while it holds spare reserves (the
         dollar would otherwise earn the policy rate at the central bank),
         the window's rate while it borrows there, blended by how it is
         funded, plus the city's term premium for the loan's maturity. NOT
         what its deposits cost it: the profit on cheap deposits is the
         deposit side's margin, not a gift to its borrowers.
         THE RUNNING COSTS - payroll and upkeep per dollar lent, over a year.
         THE EXPECTED LOSS - what a sound book loses through the cycle,
         BASE_LOSS_RATE; what a particular borrower adds to it is that
         borrower's own spread, not the bank's last write-off
         (expectedLossRate() says why).
         THE CAPITAL CHARGE - the equity the loan ties up, at the return the
         market prices the bank's shares on, over what that money would have
         cost as debt.

       Each is a public getter, so the Bank tab can print the build-up. PRIME
       is the four for a sound business borrowing for a business loan's term
       at RISK_BUSINESS; a business pays prime plus its own expected loss
       off the curve, its record and since 0.7.12 the book's concentration
       on it (BusinessDebtManager.priceSector(), PRICING FROM THE CURVE,
       since 0.7.8; the three kept as quoteParts() since 0.7.33), a
       household the four at RISK_HOUSEHOLD plus its months of income owed
       (Household.settle()),
       the carry trade the three without the expected loss, at RISK_CARRY
       and short (carryRate()), and since 0.7.11 a landlord's insured
       mortgage the funds-transfer price at ten years and the running costs,
       insured so no loss, and - weighing nothing - only the capital the
       leverage ratio asks of every dollar lent (round 2; capitalPerDollar(),
       insuredMortgageRate()). The city's own paper is NOT
       priced here: it keeps its market price, the dial plus its own credit
       spreads (DebtManager.priceAt()).

       STRUCK AT THE CLOSE AND CARRIED IN THE SAVE. The running costs and
       the funding blend read flows, so closeMonth() strikes
       them once and the save carries them (lastMonthToSave(),
       pricingHistoryToSave()): a price that was quoted is not a figure a
       reload can recompute. Only the policy rate is read live, because the
       dial moves at the top of the month, before anything is priced.
       ===================================================================== */

    /*
     * THE CAPITAL A LOAN IS PRICED TO CARRY was CAPITAL_RATIO plus a fixed
     * three-point CAPITAL_BUFFER in 0.7.7 - TARGET_CAPITAL_RATIO, 11% - one
     * number standing in until the bank chose its own. Since 0.7.8 it is the
     * bank's own target, capitalTarget(): the minimum plus a buffer sized on
     * the worst year of losses it has lived through (WHAT IT HOLDS, below).
     */

    /** What a sound loan is expected to lose a year through the cycle, as a share of the book: 0.4%, about what Canada's big banks provision for credit losses in a normal year (RBC, 2025). */
    public static final double BASE_LOSS_RATE = .004;

    /** What an uninsured home mortgage is expected to lose a year (HO1): a probability of default near 0.5% times a loss given default near 20%, so 0.1%, where an insured loan's loss is the insurer's. */
    public static final double HOME_LOSS_RATE = .001;

    /** How many times BASE_LOSS_RATE a year of provisions runs at before the Bank tab's CREDIT LOSSES is a warning: twice what a sound book loses (0.7.33; the screen's own literal until then). */
    public static final double LOSS_WATCH = 2;

    /** Months of payroll and upkeep the running costs are measured over: a year, so one month's building bill is not a price. */
    public static final int COST_WINDOW_MONTHS = 12;

    /** The term prime is struck at: a business loan's, BusinessDebtManager.LOAN_TERM_MONTHS, which takes the short end's term premium. */
    public static final int PRIME_TERM_MONTHS = BusinessDebtManager.LOAN_TERM_MONTHS;

    /**
     * The least a lender takes for writing the loan at all.
     *
     * SINCE 0.7.7 NOT THE BANK'S MARGIN: a loan here is priced from its costs
     * (the running costs are what this point used to stand for), and this
     * survives only in the floor under the city's own paper -
     * DebtManager.floorRate(), the city never borrowing under what the bank's
     * money costs it plus this. It was the operating margin under every
     * loan: the point that pays for reading the file, keeping the ledger and
     * being wrong occasionally.
     */
    public static final double MIN_MARGIN = .01;

    /* ----------------------------- the four parts ----------------------------- */

    /**
     * The share of the bank's marginal money that comes from the window, 0 to
     * 1: struck at the close from how the month ended funded - what it owed
     * the window over everything it had borrowed, 0 while it holds reserves -
     * and 1 with no branch, the bankless pricing convention. A failure does
     * not turn deposits or term funding into overnight money. Until the first
     * close the historical bankless window convention supplies the quote.
     *
     * STRUCK, NOT READ LIVE, even for the branch count: the load path prices
     * before the bank has been refreshed off the city, and a live read would
     * see no branches there and quote a reloaded city a different prime.
     */
    public double windowShare() {
        return lastWindowShare;
    }

    /**
     * THE FUNDS-TRANSFER PRICE: what a dollar lent for this many months costs
     * the bank - the policy rate, plus the window's penalty on the share of
     * its money that is the window's, plus the city's term premium for the
     * term (DebtManager.termPremium(), the table the city's own curve is
     * built on; nothing inside a year).
     */
    public double fundsTransferPrice(double policyAnnual, int months) {
        return Math.max(0, policyAnnual) + rules.get(BankRules.Dial.WINDOW_SPREAD) * windowShare()
                + (wholesaleOffer() - DebtManager.termPremium(WHOLESALE_TERM_MONTHS)
                    - Math.max(0, policyAnnual)) * lastForeignShare
                + DebtManager.termPremium(months);
    }

    /**
     * THE RUNNING COSTS: the last year's payroll and upkeep over the book they
     * served, a year - or over what the bank's capital could carry at its
     * own target (capitalTarget(); a fixed 11% until 0.7.8), whichever is
     * larger. The second is the founding
     * guard: a book of almost nothing would put a whole branch's wages on
     * every dollar of it, so a bank is priced at its standard cost at
     * capacity until its book is the bigger number. Struck at the close.
     *
     * ...AND ITS CAPITAL IS NEVER COUNTED AT LESS THAN ITS BRANCHES WERE
     * FOUNDED WITH (paidInPerBranch each). Measured without that floor: a bank
     * that had lost its equity and its book together priced its wages at
     * 115% a year on every loan (seed 0, month 200) - the running costs
     * doing what the strain premium did, a bank in trouble raising every
     * rate. What a counter is built to carry does not fall when the bank
     * loses money.
     */
    public double runningCostRate() { return lastRunningCost; }

    /**
     * THE EXPECTED LOSS: BASE_LOSS_RATE, what a sound book loses a year
     * through the cycle. The borrower's own risk is priced where it belongs,
     * in its spread - for a business its own expected loss off the curve
     * over this base, and its restructure surcharge (BusinessDebtManager,
     * PRICING FROM THE CURVE, since 0.7.8), RISK_SLOPE on its months owed for a
     * household - and not by this bank's record.
     *
     * WHY NOT THE BANK'S OWN WRITE-OFFS, which is what this was first built
     * from. A real bank prices expected loss from the borrower's risk and
     * long-run default statistics, not from its own last write-off; and here,
     * until 0.7.8's partial defaults, a whole sector was one borrower, so the
     * bank's own record was lumpy by construction - a restructure wrote a
     * sector down to 60% of its assets - and one sector can still be half the
     * book. Two versions were measured:
     *   - a five-year window (the first brief): seed 0 priced prime at 77.9%
     *     in month 12 and went to a dial of 87.6% and a price level of 9.43 -
     *     the loop this pricing exists to remove, back through its fourth part;
     *   - a record fading over twenty years and opened on five years of this
     *     rate: a young city's first sector default (month 8 of a new game,
     *     $4.8M of a $17M book) put it at 11.1%, and after every crisis it
     *     held prime three to five points over the dial for decades. Over the
     *     default run's eight seeds the city ended at 122,287 people on
     *     average against 148,668, and at 17,123 against 33,350 by month
     *     1,300; one seed stalled at 32,000.
     * The orchestrator's call (2026-09-23) was this one: the through-the-cycle
     * base in prime, the borrower's risk in its spread. What the bank has
     * actually lost is still in the history (bankWriteOffs against bankLent),
     * and since 0.7.8 its allowance sets aside for each borrower's own risk,
     * off the curve (THE BANK AS A BUSINESS WITH ITS CAPITAL).
     */
    public double expectedLossRate() { return BASE_LOSS_RATE; }

    /** The return the bank's owners are priced to want: Equity.requiredYield() at the world's rate, 12.5% at the defaults. */
    public static double requiredReturn() {
        return Equity.requiredYield(DebtManager.WORLD_BASE_RATE);
    }

    /**
     * THE CAPITAL CHARGE: the equity a loan of this risk ties up at the
     * bank's own capital target (capitalPerDollar(); the target is
     * capitalTarget() since 0.7.8, and before that the minimum plus a fixed
     * three points), times what that equity costs over what the same money
     * would have cost as debt - requiredReturn() less the funds-transfer
     * price. Never below zero: past a policy rate of 12.5% the owners' money
     * would be the cheaper money, and a bank does not lend under the cost of
     * its borrowing because of it.
     */
    public double capitalCharge(double policyAnnual, int months, double riskWeight) {
        return capitalPerDollar(riskWeight)
                * Math.max(0, requiredReturn() - fundsTransferPrice(policyAnnual, months));
    }

    /**
     * THE EQUITY A DOLLAR LENT TIES UP at the bank's own target: its risk
     * weight times capitalTarget(), and never less than the leverage
     * requirement on the same dollar, leverageTarget() (0.7.11, round 2).
     * The leverage requirement counts a dollar whatever it weighs, so a
     * loan that weighs nothing still needs the owners' money behind it.
     * Jerus: "The bank keeps equity against its mortgages and prices that
     * capital into the mortgage rate."
     *
     * Only the insured mortgage reaches the floor: every other loan weighs
     * 100%, and 100% of the target is more than leverageTarget(), which is
     * 37.5% of it (LEVERAGE_RATIO_MIN / CAPITAL_RATIO). This is the one
     * formula, not a second one - the weight times the ratio, floored at the
     * leverage requirement per dollar.
     */
    public double capitalPerDollar(double riskWeight) {
        return Math.max(Math.max(0, riskWeight) * capitalTarget(), leverageTarget());
    }

    /**
     * ...A DOLLAR LENT TO THIS SECTOR (0.7.12): the same formula with the
     * capital its concentration adds - concentrationPerDollar(), the
     * marginal add-on at the minimum, carried at the bank's own target in
     * the proportion its target bears to the minimum, as leverageTarget()
     * carries the leverage minimum. A sector that diversifies the book
     * adds less than nothing. Still never less than the leverage floor.
     */
    public double capitalPerDollar(double riskWeight, String sector) {
        double conc = concentrationPerDollar(sector) * capitalTarget() / capitalMinimum();
        return Math.max(Math.max(0, riskWeight) * capitalTarget() + conc, leverageTarget());
    }

    /** THE CAPITAL CHARGE ON A LOAN TO THIS SECTOR (0.7.12): capitalPerDollar() with its concentration, at the owners' return over the money. */
    public double capitalCharge(double policyAnnual, int months, double riskWeight, String sector) {
        return capitalPerDollar(riskWeight, sector)
                * Math.max(0, requiredReturn() - fundsTransferPrice(policyAnnual, months));
    }

    /**
     * WHAT THE BOOK'S CONCENTRATION ADDS TO A LOAN TO THIS SECTOR, a year:
     * its capital charge with the concentration less its capital charge
     * without - the one formula, read twice. Game pushes it for every
     * sector beside prime (BusinessDebtManager.setConcentrationCharges()),
     * and a bond's loan-equivalent reads it (BondMarket.bankYield()).
     */
    public double concentrationCharge(double policyAnnual, int months, String sector) {
        return capitalCharge(policyAnnual, months, RISK_BUSINESS, sector)
                - capitalCharge(policyAnnual, months, RISK_BUSINESS);
    }

    /* =====================================================================
       THE BANK PRICES CONCENTRATION (0.7.12)

       Jerus, 2026-09-24: "No limit, just price it." The bank has no cap on
       one industry. It charges more as an industry grows in its book, and a
       bond wins when it is cheaper. 0.7.8's stress-target charge, and its
       large-exposure limit before that, were measured and withdrawn (see
       MAX_BUFFER, and NO LARGE-EXPOSURE LIMIT below).

       THE METHOD is Basel's asymptotic single-risk-factor capital - the IRB
       formula, BCBS (2006), "International Convergence of Capital
       Measurement and Capital Standards", paragraph 272 - with an effective
       asset correlation that rises with the book's sector concentration, the
       approach of Duellmann & Masschelein (2007), "A tractable model to
       measure sector concentration risk in credit portfolios", and Cespedes,
       Herrero, Kreinin & Rosen (2006), "A simple multifactor 'factor
       adjustment' for the treatment of credit capital diversification":

         K(PD, LGD, rho) = LGD x [N((G(PD) + sqrt(rho) G(0.999)) / sqrt(1 - rho))
                                  - PD] x MA(PD),

       N the normal distribution, G its inverse, MA the maturity adjustment
       at the foundation approach's 2.5 years. The IRB's own correlation R(PD)
       - 24% for the soundest firms, 12% for the riskiest - assumes a book
       spread across every industry: one systematic factor. In a book of
       sectors, a firm's assets load on its industry's factor, and the
       industries on one another; a book spread thinly over many industries
       feels only what they share, one in a single industry all of its own.
       With H the Herfindahl index of the book's sector shares, the book's
       effective correlation runs from R at H = 0 to SECTOR_CORRELATION_
       MULTIPLIER x R at H = 1:

         rho(PD, H) = R(PD) x (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) x H)

       (with a firm's loading on its industry r and the industries' on one
       another beta, a book's first-order correlation is r x (beta + (1 -
       beta) H); r x beta is Basel's R, and r / R the multiplier). The
       add-on is the book's capital at rho less its capital at R, and it is
       ALLOCATED BY THE EULER RULE: each sector's marginal contribution,
       d(capital)/d(exposure), which adds back up to the add-on because the
       book's capital is homogeneous in its exposures -

         a_j = K_j(rho_j) - K_j(R_j)
               + 2 (SECTOR_CORRELATION_MULTIPLIER - 1) (w_j - H)
                 x sum_k w_k R_k dK_k/drho

       - so a dollar lent to an industry already large in the book (w_j > H)
       carries more capital than the industry's average, and one lent to a
       small one less, even less than none: it diversifies the book.

       WHERE IT GOES, one formula each:
         - the requirement: the add-on is weight on the book, add-on /
           capitalMinimum() (concentrationWeighted), inside getWeightedBook() -
           so the minimum, the target, the capital ratio, capacity and the
           capital rule all read it;
         - the price: a_j at the bank's target, inside the capital charge
           (capitalPerDollar(riskWeight, sector)), which Game pushes into
           every sector's rate (concentrationCharge());
         - the Bank tab's weight table, as its own row.

       THE EXPOSURE is what the bank itself stands to lose on a sector: its
       loans that nobody insures, at a loan's loss given default, and the
       sector's bonds it holds, at a bond's (BusinessDebtManager, RECOVERIES
       BY INSTRUMENT, since 0.7.12 round 2) - the insured mortgages weigh
       nothing and carry none. The default rate is
       the sector's curve at its quarter's leverage, never below
       BondMarket.DEFAULT_RATE_FLOOR, the rate a sound loan is priced for -
       and the floor for a sector owing nothing (Game.bankExposures()).
       ===================================================================== */

    /** The confidence the IRB capital is struck at: 99.9% of years, BCBS (2006) paragraph 272. */
    public static final double IRB_CONFIDENCE = .999;

    /** The IRB corporate correlation for the soundest firms: 24%, BCBS (2006) paragraph 272. */
    public static final double IRB_CORRELATION_HIGH = .24;

    /** ...and for the riskiest: 12%, the same paragraph. */
    public static final double IRB_CORRELATION_LOW = .12;

    /** How fast the correlation falls from the one to the other as the default rate rises: the 50 in exp(-50 x PD), the same paragraph. */
    public static final double IRB_CORRELATION_DECAY = 50;

    /** The effective maturity of a corporate exposure under the foundation IRB approach: 2.5 years, BCBS (2006) paragraph 318 - where the maturity adjustment reads 1 / (1 - 1.5 b). */
    public static final double IRB_MATURITY_YEARS = 2.5;

    /** The maturity adjustment's slope, b(PD) = (0.11852 - 0.05478 ln PD)^2: its constant, BCBS (2006) paragraph 272. */
    public static final double IRB_MATURITY_A = .11852;

    /** ...and its log coefficient, the same paragraph. */
    public static final double IRB_MATURITY_B = .05478;

    /**
     * HOW MUCH MORE CORRELATED THE FIRMS OF ONE INDUSTRY ARE than the IRB's
     * corporate correlation, which is struck for a book spread across every
     * industry: 1.25, the asset value correlation multiplier Basel III
     * applies to exposures to large financial institutions (BCBS, "Basel
     * III: A global regulatory framework for more resilient banks and
     * banking systems", December 2010, paragraph 102) - the one figure the
     * regulator has set for firms in one industry moving together more than
     * its corporate curve assumes. It is set for the financial industry;
     * reading it for every industry is this model's, and Jerus's to confirm
     * or to replace with an estimated inter-sector correlation (Duellmann &
     * Masschelein estimate theirs from equity indices).
     */
    public static final double SECTOR_CORRELATION_MULTIPLIER = 1.25;

    /** The IRB corporate asset correlation at this default rate, R(PD): 24% for the soundest, 12% for the riskiest, blended by exp(-50 PD). */
    public static double irbCorrelation(double pd) {
        double p = Math.max(0, Math.min(1, pd));
        double w = -Math.expm1(-IRB_CORRELATION_DECAY * p) / -Math.expm1(-IRB_CORRELATION_DECAY);
        return IRB_CORRELATION_LOW * w + IRB_CORRELATION_HIGH * (1 - w);
    }

    /** ...and the book's, at its sector Herfindahl index: R(PD) x (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) x H). */
    public static double effectiveCorrelation(double pd, double herfindahl) {
        double h = Math.max(0, Math.min(1, herfindahl));
        return Math.min(.999, irbCorrelation(pd) * (1 + (SECTOR_CORRELATION_MULTIPLIER - 1) * h));
    }

    /** The inverse of the standard normal distribution, by bisection on BusinessDebtManager.normalCdf() - the game's one N - to the last bit. */
    public static double inverseNormal(double p) {
        if (!(p > 0)) return Double.NEGATIVE_INFINITY;
        if (!(p < 1)) return Double.POSITIVE_INFINITY;
        double lo = -40, hi = 40;
        for (int i = 0; i < 200 && hi - lo > 1e-15; i++) {
            double mid = (lo + hi) / 2;
            if (BusinessDebtManager.normalCdf(mid) < p) lo = mid; else hi = mid;
        }
        return (lo + hi) / 2;
    }

    /** The standard normal quantile at IRB_CONFIDENCE, G(0.999) in the IRB formula: struck once. */
    private static final double IRB_QUANTILE = inverseNormal(IRB_CONFIDENCE);

    /** The maturity adjustment at IRB_MATURITY_YEARS: (1 + (M - 2.5) b) / (1 - 1.5 b), b = (IRB_MATURITY_A - IRB_MATURITY_B ln PD)^2. */
    public static double maturityAdjustment(double pd) {
        double p = Math.max(1e-12, Math.min(1, pd));
        double b = Math.pow(IRB_MATURITY_A - IRB_MATURITY_B * Math.log(p), 2);
        return (1 + (IRB_MATURITY_YEARS - 2.5) * b) / (1 - 1.5 * b);
    }

    /** THE IRB CAPITAL a dollar needs at the minimum, K(PD, LGD, rho): the loss at the 99.9th percentile year less the expected loss, times the maturity adjustment. */
    public static double irbCapital(double pd, double lgd, double rho) {
        double p = Math.max(0, Math.min(1, pd));
        if (!(p > 0) || !(lgd > 0)) return 0;
        if (p >= 1) return 0;
        double r = Math.max(0, Math.min(.999, rho));
        double z = (inverseNormal(p) + Math.sqrt(r) * IRB_QUANTILE) / Math.sqrt(1 - r);
        return Math.max(0, lgd * (BusinessDebtManager.normalCdf(z) - p) * maturityAdjustment(p));
    }

    /** ...its slope in the correlation, dK/drho: what the Euler rule's second term reads. */
    public static double irbCapitalSlope(double pd, double lgd, double rho) {
        double p = Math.max(0, Math.min(1, pd));
        if (!(p > 0) || p >= 1 || !(lgd > 0)) return 0;
        double r = Math.max(1e-12, Math.min(.999, rho));
        double g = inverseNormal(p);
        double z = (g + Math.sqrt(r) * IRB_QUANTILE) / Math.sqrt(1 - r);
        double dz = IRB_QUANTILE / (2 * Math.sqrt(r) * Math.sqrt(1 - r))
                + (g + Math.sqrt(r) * IRB_QUANTILE) / (2 * Math.pow(1 - r, 1.5));
        double density = Math.exp(-z * z / 2) / Math.sqrt(2 * Math.PI);
        return lgd * density * dz * maturityAdjustment(p);
    }

    /** One sector's exposure as the concentration reads it: what the bank stands to lose on it, its default rate, and the loss given default of what it holds. */
    public record Exposure(double amount, double pd, double lgd) { }

    private final java.util.Map<String, Exposure> exposures = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Double> concentrationMarginal = new java.util.LinkedHashMap<>();
    private double concentrationHerfindahl, concentrationAddOn, concentrationExposure;

    /**
     * THE BOOK'S CONCENTRATION, struck from every sector's exposure: its
     * Herfindahl index, the add-on at the minimum and the weight it adds,
     * and each sector's marginal add-on by the Euler rule. Game calls it
     * with the book, at every refresh; a Bank built by hand has none.
     */
    public void setConcentration(java.util.Map<String, Exposure> bySector) {
        exposures.clear();
        concentrationMarginal.clear();
        concentrationHerfindahl = concentrationAddOn = concentrationExposure = 0;
        if (bySector == null) return;
        double total = 0;
        for (java.util.Map.Entry<String, Exposure> e : bySector.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            exposures.put(e.getKey(), e.getValue());
            total += Math.max(0, e.getValue().amount());
        }
        concentrationExposure = total;
        if (!(total > 0)) {
            // Nothing lent: a first dollar anywhere is the whole book, and
            // its marginal add-on is its capital at a single industry's
            // correlation over its capital at R.
            for (java.util.Map.Entry<String, Exposure> e : exposures.entrySet()) {
                Exposure x = e.getValue();
                concentrationMarginal.put(e.getKey(), irbCapital(x.pd(), x.lgd(), effectiveCorrelation(x.pd(), 1))
                        - irbCapital(x.pd(), x.lgd(), irbCorrelation(x.pd())));
            }
            return;
        }
        double h = 0;
        for (Exposure x : exposures.values()) { double w = Math.max(0, x.amount()) / total; h += w * w; }
        concentrationHerfindahl = h;
        double addOn = 0, slope = 0;
        for (Exposure x : exposures.values()) {
            double w = Math.max(0, x.amount()) / total;
            double rho = effectiveCorrelation(x.pd(), h);
            addOn += Math.max(0, x.amount()) * (irbCapital(x.pd(), x.lgd(), rho) - irbCapital(x.pd(), x.lgd(), irbCorrelation(x.pd())));
            slope += w * irbCorrelation(x.pd()) * irbCapitalSlope(x.pd(), x.lgd(), rho);
        }
        concentrationAddOn = Math.max(0, addOn);
        for (java.util.Map.Entry<String, Exposure> e : exposures.entrySet()) {
            Exposure x = e.getValue();
            double w = Math.max(0, x.amount()) / total;
            double own = irbCapital(x.pd(), x.lgd(), effectiveCorrelation(x.pd(), h))
                    - irbCapital(x.pd(), x.lgd(), irbCorrelation(x.pd()));
            concentrationMarginal.put(e.getKey(),
                    own + 2 * (SECTOR_CORRELATION_MULTIPLIER - 1) * (w - h) * slope);
        }
    }

    /** A dollar lent to this sector: the capital its concentration adds at the minimum, the Euler rule's marginal add-on. Nothing for a sector the book has not been told of. */
    public double concentrationPerDollar(String sector) {
        return sector == null ? 0 : concentrationMarginal.getOrDefault(sector, 0.0);
    }

    /** The book's sector Herfindahl index, the add-on at the minimum, the weight it adds and the exposure it was struck on. */
    public double getConcentrationHerfindahl() { return concentrationHerfindahl; }
    public double getConcentrationAddOn()      { return concentrationAddOn; }
    public double getConcentrationWeighted()   { return concentrationAddOn / capitalMinimum(); }
    public double getConcentrationExposure()   { return concentrationExposure; }
    /** One sector's exposure as the book was struck, or null. */
    public Exposure getExposure(String sector) { return exposures.get(sector); }

    /** A loan of this term and risk weight: the four parts, added up. */
    public double loanRate(double policyAnnual, int months, double riskWeight) {
        return fundsTransferPrice(policyAnnual, months) + runningCostRate()
                + expectedLossRate() + capitalCharge(policyAnnual, months, riskWeight);
    }

    /** PRIME: what a sound business pays - the four parts at RISK_BUSINESS, for a business loan's term. */
    public double prime(double policyAnnual) {
        return loanRate(policyAnnual, PRIME_TERM_MONTHS, RISK_BUSINESS);
    }

    /**
     * AN INSURED MORTGAGE (0.7.11): what the money costs for its term -
     * the funds-transfer price at Mortgage.MORTGAGE_TERM_MONTHS, the curve's
     * ten-year point - running the bank, and the capital it ties up; no
     * expected loss, because the loan is insured. The same parts prime is
     * built of, as the carry trade's price is (carryRate()); no second
     * formula. What the landlord's own risk is worth does not enter it - its
     * leverage, its curve, its record - because the lender does not carry
     * it; the landlord's defaults are still its own
     * (BusinessDebtManager.defaultSlice()).
     *
     * THE CAPITAL PART SINCE ROUND 2 of 0.7.11. It weighs
     * RISK_INSURED_MORTGAGE, nothing, so under the risk weights alone the
     * charge was nothing. Under the leverage ratio a dollar of it still
     * needs leverageTarget() of equity (capitalPerDollar()), at the owners'
     * return over the money's cost: a few tenths of a point.
     */
    public double insuredMortgageRate(double policyAnnual) {
        int term = Mortgage.MORTGAGE_TERM_MONTHS;
        return fundsTransferPrice(policyAnnual, term) + runningCostRate()
                + capitalCharge(policyAnnual, term, RISK_INSURED_MORTGAGE);
    }

    /**
     * A HOME MORTGAGE (HO1): what the money costs for HomeLoan.TERM_MONTHS -
     * the funds-transfer price at the curve's five-year point - running the
     * bank, and the capital it ties up at its weight: RISK_INSURED_MORTGAGE,
     * nothing, for a CMHC-insured loan (the leverage floor still asks its
     * equity, as insuredMortgageRate()'s does), RISK_UNINSURED_MORTGAGE for
     * one nobody insures. The uninsured loan also pays HOME_LOSS_RATE, the
     * year's loss the bank expects to carry itself; an insured loan's loss
     * is the insurer's, so it pays none. The borrower's own risk does not
     * enter it, as a landlord's does not enter insuredMortgageRate().
     */
    public double homeMortgageRate(double policyAnnual, boolean insured) {
        int term = HomeLoan.TERM_MONTHS;
        return fundsTransferPrice(policyAnnual, term) + runningCostRate()
                + capitalCharge(policyAnnual, term, insured ? RISK_INSURED_MORTGAGE : RISK_UNINSURED_MORTGAGE)
                + (insured ? 0 : HOME_LOSS_RATE);
    }

    /** What a household's credit line starts from: the four parts at RISK_HOUSEHOLD, revolving, so no term premium. Household.settle() adds its months of income owed. */
    public double householdRate(double policyAnnual) {
        return loanRate(policyAnnual, 0, RISK_HOUSEHOLD);
    }

    /** Bank of Canada card APR at a neutral policy rate (S2, spec-credit-housing); source, transformations and free-at-source notice: tools/world/ATTRIBUTION.txt, Credit-card rate (CRL2). */
    public static final double CARD_NEUTRAL_RATE = .2135;
    /** Spread over a sound bank's neutral household line, before borrower risk. */
    public static final double CARD_SPREAD = CARD_NEUTRAL_RATE - DebtManager.NEUTRAL_RATE
            - BASE_LOSS_RATE - (CAPITAL_RATIO + Bank.CONSERVATION_BUFFER) * (requiredReturn() - DebtManager.NEUTRAL_RATE);
    /** Canada's criminal APR ceiling, effective January 2025 (S29). */
    public static final double CARD_RATE_CAP = .35;
    /** Issuers' common Canadian minimum (FCAC, S5). */
    public static final double CARD_MINIMUM = .03;
    /** Principal paid alongside the interest when that exceeds the percentage minimum. */
    public static final double CARD_MIN_PRINCIPAL = .01;
    /** Estimated unexpected expenses: two in a year. */
    public static final double CARD_SHOCK_CHANCE = 1.0 / 6;
    /** Estimated unexpected bill in months of take-home. */
    public static final double CARD_SHOCK_MONTHS = .75;
    /** Estimated spare income used for additional repayment. */
    public static final double CARD_PAYDOWN = .12;
    /** Estimated share of late balances catching up each month. */
    public static final double CARD_CURE = .15;
    /** Stock/hazard equivalent of Fed 3.82% charge-offs / 2.85% delinquency (S3). */
    public static final double CARD_CHARGE_OFF_MONTHS = 12 * 2.85 / 3.82;
    /** Estimated lender acceptance in the bottom tier. */
    public static final double CARD_BOTTOM_ACCESS = .60;
    /** Estimated lender acceptance above the bottom tier. */
    public static final double CARD_OTHER_ACCESS = .95;

    /** The card's base price; Household adds its holders' own risk and enforces the cap (the city's, CreditRules.cardRateCap()). */
    public double cardRate(double policyAnnual) {
        return cardRate(policyAnnual, credit);
    }

    /** ...under a set of rules: what a preview of a moved cap reads (PolicyPreview.creditAt()). */
    public double cardRate(double policyAnnual, CreditRules r) {
        return Math.min(r.cardRateCap(), householdRate(policyAnnual) + CARD_SPREAD);
    }

    /**
     * The share of a card balance due in a month at an annual rate: the minimum's share, or the month's interest and
     * CARD_MIN_PRINCIPAL if that is more (Household's arrears line divides what is spare by it). HO4: the minimum is the city's.
     */
    public static double minimumShare(double annualRate, double minimum) {
        return Math.max(minimum, annualRate / 12 + CARD_MIN_PRINCIPAL);
    }

    /** No card without positive income; a charge-off excludes its share, not its neighbours. */
    public static double cardAccess(double income, PayTier tier, double shutOut) {
        return cardAccess(income, tier, shutOut, 0);
    }

    /**
     * ...with the bank's approvals widened by LAX_VOLUME for every unit of the card loans it sells on (LP1, LoanPackage.Book.lambda()), never past
     * everyone: exactly the three-argument access where it sells none.
     */
    public static double cardAccess(double income, PayTier tier, double shutOut, double soldShare) {
        if (!(income > 0)) return 0;
        double accepted = tier == PayTier.UNSKILLED ? CARD_BOTTOM_ACCESS : CARD_OTHER_ACCESS;
        double access = accepted * Math.max(0, 1 - Math.min(1, shutOut));
        return soldShare > 0 ? Math.min(1, access * (1 + LoanPackage.LAX_VOLUME * soldShare)) : access;
    }

    /** Performing balances' annual loss plus late balances' charge-off before cure. */
    public static double cardAllowance(double debt, double late) {
        late = Math.min(Math.max(0, debt), Math.max(0, late));
        double lossShare = 1 / (1 + CARD_CURE * CARD_CHARGE_OFF_MONTHS);
        return Math.max(0, debt - late) * BASE_LOSS_RATE + late * lossShare;
    }

    /**
     * What a good credit pays to borrow here: prime, since 0.7.7. One
     * definition, so the carry trade and the screens cannot drift. It was
     * the policy rate floored on the bank's cost of funds plus MIN_MARGIN,
     * plus ratePremium().
     */
    public double lendingRate(double policyAnnual) {
        return prime(policyAnnual);
    }

    /**
     * What the carry trade pays to borrow here: the same costs, at RISK_CARRY
     * and short, since the money is taken abroad and wanted back on demand -
     * with NO expected loss, because Jerus's call is that a carry borrower
     * never defaults (see RISK_CARRY: its weight does capacity work, which
     * is the capital charge, and no loss-absorbing work). Priced off prime,
     * the carry trade had nothing left to earn at any dial the world's 2%
     * could beat - a 4,000-month run lent it $242bn where 0.7.6 lent $21tn -
     * and it is the currency's one outflow that answers the rate. Until 0.7.7
     * it paid lendingRate(): the dial floored on the cost of funds plus
     * MIN_MARGIN, plus the strain premium.
     */
    public double carryRate(double policyAnnual) {
        return fundsTransferPrice(policyAnnual, 0) + runningCostRate()
                + capitalCharge(policyAnnual, 0, RISK_CARRY);
    }

    /* ---------------------- what the four parts remember ---------------------- */

    /** The funding blend and the running-cost rate, struck at the last close. */
    private double lastWindowShare = 1;
    private double lastRunningCost;

    /**
     * The record the running costs are struck from: a year of payroll and
     * upkeep beside the book they served, in rings indexed by closed months.
     */
    private final double[] costRing = new double[COST_WINDOW_MONTHS];
    private final double[] costBookRing = new double[COST_WINDOW_MONTHS];
    private int pricedMonths;

    /** Adds the month that has just closed to the rings and strikes the two parts that read flows. Called by closeMonth() only. */
    private void strikePrices() {
        costRing[pricedMonths % COST_WINDOW_MONTHS] = payroll + upkeep;
        costBookRing[pricedMonths % COST_WINDOW_MONTHS] = getBook();
        pricedMonths++;

        int costFilled = Math.min(pricedMonths, COST_WINDOW_MONTHS);
        double costs = 0, served = 0;
        for (int i = 0; i < costFilled; i++) { costs += costRing[i]; served += costBookRing[i]; }
        double capital = Math.max(Math.max(0, equity()), branches * paidInPerBranch);
        double carried = Math.max(served / costFilled, capital / capitalTarget());
        lastRunningCost = carried > 0 ? costs / costFilled * 12 / carried : 0;

        double owed = borrowings();
        double window = branches > 0 && owed > 0 ? Math.min(wholesaleFunding(), Math.max(0, getWindowOutstanding())) : 0;
        lastWindowShare = branches <= 0 ? 1
                : owed > 0 ? Math.min(1, window / owed) : 0;
        lastForeignShare = branches > 0 && owed > 0
                ? Math.min(1 - lastWindowShare, Math.min(Math.max(0, wholesaleFunding() - window), foreignWholesale) / owed) : 0;
    }

    /** The record, for the save: the count, then the two cost rings. */
    public double[] pricingHistoryToSave() {
        double[] out = new double[1 + 2 * COST_WINDOW_MONTHS];
        int i = 0;
        out[i++] = pricedMonths;
        for (double[] ring : new double[][] { costRing, costBookRing }) {
            System.arraycopy(ring, 0, out, i, ring.length);
            i += ring.length;
        }
        return out;
    }

    /** ...and back. A save from before 0.7.7 carries none, and the record starts empty: the struck parts come back with lastMonthToSave() and the rings refill a month at a time. */
    public void restorePricingHistory(double[] in) {
        if (in == null || in.length != 1 + 2 * COST_WINDOW_MONTHS) return;
        int i = 0;
        pricedMonths = (int) Math.round(in[i++]);
        for (double[] ring : new double[][] { costRing, costBookRing }) {
            System.arraycopy(in, i, ring, 0, ring.length);
            i += ring.length;
        }
    }

    /**
     * WHAT THE NEXT DOLLAR OF LENDING COSTS THIS BANK TO FUND.
     *
     * The number the whole credit system was missing, and the reason it could
     * not make money. Until 2026-09-13 every rate in the city was struck off
     * the RISK-FREE rate - lendingRate() was literally `riskFree +
     * ratePremium()`, and ratePremium() was zero whenever strain was under
     * EASY_STRAIN. Meanwhile this bank funded itself at riskFree +
     * FUNDING_SPREAD + FUNDING_STRETCH x reach (the market's price, until
     * 0.7.0). So a comfortable bank lent at
     * two points BELOW what the money cost it, by construction, on every
     * dollar its deposits did not cover.
     *
     * Nothing ever compared the two. fundingRate() was read in exactly one
     * place outside this class, and that place was the screen that prints it.
     *
     * MEASURED over two 4,000-month runs with no city debt in them at all:
     * a net interest margin of 1.70% and 0.71% a year against a real bank's
     * three to four, 44% and 58% of all months at a loss, and of those losses
     * 86% and 78% would have been profits with the funding line removed.
     * Payroll caused 4% and 15% of them; write-offs caused under one.
     *
     * TWO TRANCHES, CHEAPEST FIRST, the same two fundToCover() charges for.
     * Inside what its branches have gathered the next dollar is a saver's and
     * costs whatever savers are being paid. Past them it is the central bank's
     * window, at the rate it charged this bank last month (wholesale paper at
     * the market's price, until 0.7.0).
     *
     * LAST MONTH'S PRICE, deliberately. fundingRate is struck at the bottom of
     * the month, after every loan has moved; a rate quoted this morning cannot
     * know it. A real bank prices off yesterday's funding curve for the same
     * reason, and the standing rule applies - a flow cannot be read from the
     * state a month started in.
     *
     * ZERO WITH NO BANK: a city with no branch has no deposits and no window
     * account of its own to blend. Its loans are priced by fundsTransferPrice()
     * like everyone's since 0.7.7, with the window as the marginal money.
     *
     * SINCE 0.7.7 THIS PRICES NO LOAN. A loan's rate is built from
     * fundsTransferPrice() and the three costs beside it; this blended cost is
     * what the city's own paper is floored on (DebtManager.floorRate()) and
     * what the Bank tab reports.
     */
    public double marginalCostOfFunds() { return lastCostOfFunds; }

    /** What money cost this bank over the month that just closed. */
    private double lastCostOfFunds;

    /**
     * The two tranches, blended at the weights the bank actually used them.
     *
     * BLENDED RATHER THAN MARGINAL, and the first version was marginal: "inside
     * the gathered deposits the next dollar is a saver's, past them it is
     * wholesale paper". Theoretically the better question, and a step function
     * in practice. A bank sitting near its deposit ceiling crosses it both ways
     * most months, so the floor under every rate in the city flipped between
     * the deposit rate and the wholesale rate - measured across twelve
     * consecutive months of BankCheck's fixture at 4.9%, 8.0%, 11.0%, 1.9%,
     * 4.9%, 5.4%, 9.2%, 12.9%, 13.6%. A cost of credit that moves eleven points
     * month to month is not a signal a player can act on, it is noise.
     *
     * The average cost of the money it is using has no such cliff, moves
     * continuously as the bank reaches further past its deposits, and is what a
     * bank's own income statement means by the phrase.
     */
    private double blendedCostOfFunds() {
        if (branches <= 0 || inResolution) return 0;
        double owed = borrowings();
        if (owed <= 0) return 0;
        double wholesale = Math.min(1, Math.max(0, wholesaleFunding() / owed));
        return Math.max(0, depositRate) * (1 - wholesale)
                + Math.max(0, fundingRate) * wholesale;
    }

    /** Clears the month's flows. Called at the top of a month, before anything moves. */
    public void startMonth() {
        /*
         * THE MONTH THAT ENDED GOES ON FILE FIRST (0.7.9), whole: everything
         * booked after its close is in it by now, and nothing below has
         * cleared it yet. Only a month's lines - not a new bank's, nor an
         * older save's that carried none (isMonthKnown()).
         */
        if (monthKnown) fileStatement();
        /*
         * ...AND THE BALANCE SHEET AS IT STOOD (0.7.13), every month: a stock
         * rather than a month's lines, so a new bank's and an older save's
         * are sheets too. The oldest of a year of them is the page's year-ago
         * column.
         */
        fileSheet();
        /*
         * ...AND ITS EQUITY'S TWO PARTS (0.7.13, round 2): the month that
         * ended, cause by cause, into the counters before the causes are
         * cleared below. Their sum does not move - it is the equity the month
         * closed on, which is the equity this one opens on.
         */
        if (splitKnown) {
            paidInOpening += paidInThisMonth();
            retainedOpening += retainedThisMonth();
        }
        /*
         * WHAT LANDED AFTER LAST MONTH'S CLOSE, carried into this month's
         * profit before the flows it is read from are cleared - see
         * lateProfit(). On the load path the flows are gone and the save
         * carried the figure (restoreLateProfit()).
         */
        carriedLate = closedThisMonth ? profitBeforeTax() - struckProfit : restoredLate;
        restoredLate = 0;
        closedThisMonth = false;
        taxPaid = 0;
        interestEarned = 0;
        internalInterest = 0;
        writeOffs = 0;
        payroll = 0;
        upkeep = 0;
        lentToHouseholds = 0;
        repaidByHouseholds = 0;
        homeLent = homeRepaid = homeInterest = 0;
        fundingCost = 0;
        windowOwedCost = windowPastDueCost = 0;
        placementIncome = 0;
        insuranceClaims = 0;
        depositInterestToHouseholds = 0;
        depositInterestToSectors = 0;
        depositInterestToForeign = 0;
        capitalInjected = 0;
        capitalFromHome = 0;
        dividendsPaid = 0;
        tradingIncome = 0;
        markChange = 0;
        paperGains = 0;
        discountRestruck = 0;
        foreignWholesaleIn = foreignWholesaleOut = foreignFundingCost = windowFundingCost = wholesaleRefused = 0;
        foreignMaturing = foreignWholesale / WHOLESALE_TERM_MONTHS;   // BFW1: the twelfth of the ladder falling due this month
        paperBoughtFromHouseholds = 0;
        paperBoughtFromFirms = 0;
        paperSoldToCentralBank = paperBoughtFromCentralBank = 0;
        accountFees = loanFeesPaid = loanFeesOwed = 0;
        operatingCost = 0;
        upkeepPerLater = 0;
        charterExempt = false;
        // ...and its bonds' month (0.7.12).
        bondGains = underwritingFees = interestFromBonds = 0;
        packageGains = servicingFees = passedInterest = passedLosses = 0;   // LP1: its loans sold, the month's
        packages.startMonth();
        hotMoneyIn = 0;
        carryLent = carryRepaid = carryInterest = 0;
        hotMoneyOut = 0;
        bailoutReceived = 0;
        foundingSettlement = 0;
        resolutionLossThisMonth = 0;
        // ...and 0.7.14's: the hole it failed with, and the city's preferred.
        shortfallThisMonth = 0;
        preferredIn = preferredOut = preferredDividendsThisMonth = preferredAccruedThisMonth = 0;
        warrantsBoughtBackThisMonth = ownersWiped = preferredCancelled = 0;
        repaymentRaisedThisMonth = 0;
        /*
         * ...AND 0.7.8'S: the allowance each book opens the month holding,
         * which the month's write-offs are drawn against first; what each
         * book is written off by; the provision's two halves; and the owners'
         * month - its slot in the year's record opened at nothing, the
         * shares bought back and issued cleared.
         */
        openingAllowance = getAllowance();
        openingSectorAllowance.clear();
        openingSectorAllowance.putAll(sectorAllowance);
        openingHouseholdAllowance = householdAllowance;
        writtenOffBySector.clear();
        householdWrittenOff = 0;
        homeWrittenOff = 0;
        allowanceUsed = 0;
        sharesBoughtBack = 0;
        sharesIssued = 0;
        payoutProfit = payoutExcess = payoutOverTarget = 0;
        // ...and 0.7.9's: the interest by who paid it, the treasury's
        // buybacks between two presses, an older save's opened allowance.
        interestFromBusinesses = interestFromCity = interestFromHouseholds = discountAccreted = 0;
        treasuryBuybackGain = 0;
        allowanceOpened = 0;
        payoutMonths++;
        dividendRing[payoutMonths % YEAR_MONTHS] = 0;
        buybackRing[payoutMonths % YEAR_MONTHS] = 0;
        // What the shareholders had before the month happened, so the statement
        // can show the movement rather than only the closing figure.
        openingEquity = equity();
        monthKnown = true;
    }

    /* ------------------------------ the arithmetic ------------------------------ */

    /**
     * Everything lent, carry included.
     *
     * The carry book HAS to be in here, and it is the difference between a
     * working mechanic and a bank that dies on its first foreign loan.
     * totalAssets() is cashReserves() + getBook() + securities, so a loan that
     * took cash out and put nothing in would cut equity by the whole principal
     * and walk the bank into resolveIfFailed(). The money is gone; the claim on
     * the borrower is the asset that replaces it.
     */
    public double getBook() { return sectorBook + cityBook + householdBook + carryBook + bondBook; }

    /**
     * The book as CAPACITY sees it: risk- and maturity-weighted.
     *
     * Deliberately a different name from getBook() rather than a flag on it.
     * The two answer different questions and a city stuffed with treasury bills
     * has them a long way apart - which is the entire point of the change.
     */
    public double getWeightedBook() {
        return sectorWeighted + cityWeighted + householdWeighted
                + carryBook * RISK_CARRY
                + Math.abs(securities) * RISK_EQUITY
                // ...and its corporate bonds, as loans to their issuers, and
                // the book's concentration as the weight it adds (0.7.12).
                + bondWeighted + getConcentrationWeighted();
    }

    /* =====================================================================
       THE TRADING DESK

       Jerus, 2026-09-10 (night): "liquidity, that's going to be an issue, we
       need to solve it realistically via bank something, right?" Right. The
       bank made the market in the city's shares until 0.7.12; since round 2
       its desk is one participant on the exchange's order books - see
       Exchange - and what that leaves on its balance sheet is here: an
       inventory of shares at the exchange's mark (the lower of the last trade
       and fair value), an asset like the loan book and a riskier one, and a
       trading result that is income like the interest. A bank that holds
       the city's shares through a crash loses money the way a bank does;
       that is the business it was asked for.
       ===================================================================== */

    /** What a dollar of shares on the desk weighs against capital. Dearer than a loan. */
    public static final double RISK_EQUITY = 1.50;

    /** The desk's inventory, at the exchange's mark. Signed: negative when short. */
    private double securities;

    /**
     * The trading result so far this month: cash from what it sold less cash
     * for what it bought, plus the change in what it holds at the mark, plus
     * the dividends its inventory was paid. Exactly the amount its equity
     * moved by on the desk's account, so the articulation holds.
     */
    private double tradingIncome;

    /**
     * The part of the trading result that is the re-mark: every change in
     * what the inventory is carried at this month, summed. Usually the
     * largest term in tradingIncome and the one the statement could not
     * show, so the desk's opened lines did not add up to the figure above
     * them. Jerus: "the bank, just explain to me the trading desk, cause a
     * bunch of times it's losing billions of dollars due to the trading
     * desk." Cleared with tradingIncome; the identity is
     * tradingIncome = cash sold - cash bought + dividends + buybacks + this.
     */
    private double markChange;

    /** The exchange re-marks the inventory. The change is income; the level is an asset. */
    public void markSecurities(double value) {
        tradingIncome += value - securities;
        markChange += value - securities;
        securities = value;
    }

    /** The desk paid cash for shares. The shares are on the mark; the cash has gone. */
    public void deskPays(double cash) {
        if (cash <= 0) return;
        this.cash -= cash;
        tradingIncome -= cash;
    }

    /** ...and was paid for shares it sold. */
    public void deskReceives(double cash) {
        if (cash <= 0) return;
        this.cash += cash;
        tradingIncome += cash;
    }

    /** Dividends on the inventory: income, and cash. Negative when the desk is short and owes them. */
    public void receiveDividend(double amount) {
        if (amount == 0) return;
        this.cash += amount;
        tradingIncome += amount;
    }

    /** The load path puts the mark back without calling it income. */
    public void restoreSecurities(double value) { securities = value; }

    public double getSecurities()    { return securities; }
    public double getTradingIncome() { return tradingIncome; }

    /** What re-marking the inventory did to this month's trading result. See markChange. */
    public double getMarkChange()    { return markChange; }

    /* ------------------ the desk held to its capital (0.7.8) ------------------ */

    /**
     * HOW MANY OF A COMPANY'S SHARES THE DESK MAY STILL BUY ON THE CAPITAL IT
     * HAS: as many as leave the bank at or over its target (targetEquity())
     * with them on its books - the shares carried at the weight the weighted
     * book already gives the desk, RISK_EQUITY, and nothing new. Its selling
     * is not limited; a desk with no capital to spare stops bidding and goes
     * on selling what it holds. Jerus, 2026-09-24: "Trading desk held to its
     * capital."
     *
     * THE REAL-WORLD VERSION is a bank's trading book held against capital -
     * the Basel market-risk requirement (BCBS, "Minimum capital requirements
     * for market risk", 2019): a position a desk holds for dealing needs
     * capital behind it like a loan, and a desk whose bank has none to spare
     * is not allowed the position. Here the charge is the weighted book's own
     * RISK_EQUITY, so the rule adds no new weight; what it adds is that the
     * desk may not buy past it.
     *
     * A purchase of x shares at `price` carried at `mark` moves equity by
     * x(mark - price) - the cash is gone, the shares are on the books at the
     * mark - and the weighted book by x mark RISK_EQUITY, so it keeps the bank
     * at its target while
     *
     *     x <= spare / (price - mark + capitalTarget() x RISK_EQUITY x mark)
     *
     * where spare is its spare capital on the weighted book
     * (spareOnRisk(inventory)). The divisor is positive
     * whenever the target's weight on a share, capitalTarget() x RISK_EQUITY
     * (at least 15.75% at the game's dials), is more than half the spread:
     * the bid is never under the mark by more than that. Since 0.7.12 round
     * 2 the desk reads the mark its own purchase leaves - the lower of the
     * price it pays and fair value, the book's last trade being that price
     * (Exchange.deskCapacity(), mark()) - so the divisor is the target's
     * weight alone.
     *
     * ...AND ON THE LEVERAGE TARGET since round 2 of 0.7.11: the same
     * inequality with the exposure in place of the weighted book and
     * leverageTarget() in place of capitalTarget() x RISK_EQUITY, on
     * spareOnLeverage(inventory). The tighter of the two holds.
     *
     * Until 0.7.8's round 4 the desk's inventory was weighted against capital
     * but not limited by it: its limits were shares of the bank's equity at
     * fair value (Exchange.POSITION_LIMIT, BOOK_LIMIT), which a bank at its
     * target meets out of capital it has already lent against. Measured in
     * round 3, a month's re-mark of that inventory was a median 121-148% of
     * the equity the bank opened with in the months it failed on it - 28 of
     * the default run's 101 failures, 47 of the autopilot's 97 and 124 of the
     * 136 held at a 10% dial. Those caps stayed beside this limit until
     * 0.7.12 round 2 took them out with the dealer's quote, and round 3 put
     * them back: the tightest of the three binds the desk's bid (Exchange,
     * THE DESK'S OWN CAPS ON SHARES).
     *
     * @param inventory the desk's whole inventory at the mark now - the
     *                  securities line lags the month's deals until the
     *                  exchange re-marks it (Exchange.markToMarket())
     * @param price     what the desk pays a share: the bid
     * @param mark      what it will carry the share at (Exchange.mark())
     * @return shares; none when it has no capital to spare
     */
    public double deskCanCarry(double inventory, double price, double mark) {
        double funded = price > 0 ? stableDeskRoom() / price : 0;
        return Math.min(funded, deskCapitalCanCarry(inventory, price, mark));
    }

    /** Capital-only share room, kept separate so an actual posting can name the cash limit that binds it. */
    double deskCapitalCanCarry(double inventory, double price, double mark) {
        double spare = spareOnRisk(inventory);
        if (!(spare > 0)) return 0;
        double perShare = price - mark + capitalTarget() * RISK_EQUITY * Math.max(0, mark);
        double onRisk = perShare > 0 ? spare / perShare : Double.POSITIVE_INFINITY;
        /*
         * ...AND ON THE LEVERAGE TARGET (0.7.11, round 2): the same
         * inequality with the exposure in place of the weighted book. A
         * share adds its mark to the exposure unweighted, so
         *     x <= spareL / (price - mark + leverageTarget() x mark).
         * The tighter of the two holds.
         */
        double spareL = spareOnLeverage(inventory);
        if (!(spareL > 0)) return 0;
        double perShareL = price - mark + leverageTarget() * Math.max(0, mark);
        double onLeverage = perShareL > 0 ? spareL / perShareL : Double.POSITIVE_INFINITY;
        return Math.min(onRisk, onLeverage);
    }

    /** Cash plus core deposits left for customer market-making after hot money leaves. */
    public double stableDeskRoom() {
        return Math.max(0, cash + localDeposits() - reserveRequired() - Math.max(0, foreignDeposits));
    }

    /** How much lighter the weighting makes the book. 0 when nothing is lent. */
    public double weightingRelief() {
        double gross = getBook();
        return gross > 0 ? 1 - getWeightedBook() / gross : 0;
    }

    /**
     * The most the bank can lend before it is funding itself at the central
     * bank's window (abroad, until 0.7.0).
     *
     * The TIGHTER of the two limits above. They fail differently and the player
     * fixes them with different things: a bank short of CAPITAL needs to stop
     * losing money (or be recapitalised), and a bank short of FUNDING needs
     * a city with more savings in it (or, until 0.7.19, branches to reach
     * them).
     */
    public double capacity() {
        // Frozen until recapitalised. The whole consequence of failing.
        if (inResolution) return 0;
        /*
         * The capital it HAS, not the capital it would have. capacityWith()
         * answers the forward-looking question and credits a branch with the
         * equity opening it would bring; asking it about the branches already
         * standing would credit those a second time, and a bank with fifty
         * branches and no money would report itself well capitalised.
         */
        return Math.min(capitalLimit(), fundingLimit());
    }

    /**
     * What the bank has gathered: everything the city has banked with it -
     * the households' savings and the businesses' cash - PLUS whatever the
     * world has parked here. Not capped by its branches since 0.7.19 (THE
     * DEPOSITS ARE NOT CAPPED BY BRANCHES): a saver reaches the bank online
     * wherever its counters are. With no branch there is no bank, and it has
     * gathered nothing.
     *
     * FOREIGN MONEY ARRIVES WHOLESALE, as it always did: it is why foreign
     * funding can lift a bank's capacity past what the city's own savings
     * support, and why the capacity vanishes when the money does. The bank
     * cannot build its way out of a sudden stop.
     */
    public double depositsGathered() {
        if (branches <= 0) return Math.max(0, foreignDeposits);
        return Math.max(0, deposits - foreignDeposits) + Math.max(0, foreignDeposits);
    }

    private double foreignDeposits;

    /** Hot money currently funding this bank, in local money. */
    public double getForeignDeposits() { return foreignDeposits; }

    /** Told by Game each month, from CapitalFlows. */
    public void setForeignDeposits(double amount) {
        this.foreignDeposits = Math.max(0, amount);
        this.deposits = this.householdDeposits + this.sectorDeposits + this.foreignDeposits;
    }

    /**
     * Hot money arriving, as cash.
     *
     * A deposit is a liability the bank funds itself with, so the money is
     * genuinely here and genuinely someone else's. Counted for the month so
     * MoneyAudit can declare it crossing the city's edge - which it did.
     */
    public void receiveHotMoney(double amount) {
        if (amount <= 0) return;
        cash += amount;
        hotMoneyIn += amount;
    }

    /**
     * ...and leaving, which is the whole danger.
     *
     * The bank must find the cash. If it does not have it the withdrawal still
     * happens and the cash goes negative, which is what a bank run IS - the
     * money was lent out and cannot be recalled on demand. Whether that leaves
     * the bank insolvent is decided where insolvency is decided, not here.
     */
    public void returnHotMoney(double amount) {
        if (amount <= 0) return;
        cash -= amount;
        hotMoneyOut += amount;
    }

    private double hotMoneyIn, hotMoneyOut;

    public double getHotMoneyIn()  { return hotMoneyIn; }
    public double getHotMoneyOut() { return hotMoneyOut; }

    /*
     * THE WHOLESALE FUNDING COST WAS SPLIT BY WHOSE MONEY IT WAS until 0.7.0 -
     * fundingCostAbroad and fundingCostAtHome, on the curve that decides
     * how much of the bank's capital the city's own savers own
     * (domesticCapitalShare()). Declaring all of it foreign had put $592,109
     * a month of interest on the current account against $234,348 of
     * exports and run the exchange rate to its ceiling; the split fixed that.
     * The question is gone with the market: the window's interest is paid to
     * the central bank, all of it at home, and declared as money destroyed.
     */

    /** The share of the bank's funding that could leave at any time. */
    public double hotFundingShare() {
        double all = depositsGathered();
        return all > 0 ? Math.min(1, Math.max(0, foreignDeposits) / all) : 0;
    }

    /** What its capital supports, on the risk-weighted book - at the book's present mix, under the larger of the two requirements since round 2 of 0.7.11 (weightedBookSupportedBy()). */
    public double capitalLimit() {
        return weightedBookSupportedBy(equity());
    }

    /**
     * THE WEIGHTED BOOK THIS MUCH EQUITY SUPPORTS: equity over CAPITAL_RATIO
     * while the risk-based minimum is the larger. When the leverage
     * requirement is the larger (0.7.11, round 2), the book grows at the mix
     * it has, so the weighted book the equity supports is the one at which
     * the leverage minimum would be met:
     *     weighted x equity / minimumEquity().
     * Capacity and strain read it, and so does the value of another branch
     * (capacityWith()). With nothing weighted there is no mix to hold, and
     * it is equity over CAPITAL_RATIO as it was.
     */
    private double weightedBookSupportedBy(double equity) {
        double weighted = getWeightedBook();
        if (leverageBinds() && weighted > 0) return Math.max(0, equity) * weighted / minimumEquity();
        return Math.max(0, equity) / capitalMinimum();
    }

    /** True when it is the capital that binds rather than the funding. */
    public boolean capitalBound() {
        return capitalLimit() <= fundingLimit();
    }

    /**
     * Equity against the risk-weighted book - the ratio a regulator reads.
     *
     * Infinite with nothing lent, which is correct and is why the callers ask
     * about isInsolvent() rather than reading this when the book is empty.
     */
    public double capitalRatio() {
        double weighted = getWeightedBook();
        return weighted > 0 ? equity() / weighted : Double.MAX_VALUE;
    }

    /**
     * Failed, and not yet put back on its feet.
     *
     * A STATE rather than a reading of today's equity: until 0.7.14 the
     * moment a bank failed its creditors absorbed the shortfall and its
     * equity was zero again, and zero equity supports no lending, so a
     * resolved bank was still frozen. Since 0.7.14 nobody absorbs it: the
     * bank carries its hole at the central bank's window until the city
     * resolves it (Game.resolveBank()) - the month it fails when the
     * treasury's setting is automatic, at the button otherwise - and this is
     * the flag that says it is waiting.
     */
    private boolean inResolution;
    private int failures;

    /**
     * THE HOLE WHEN IT FAILED (0.7.14): its equity below nothing the month it
     * went under, this month's and over its life - what the city's
     * resolution then pays, with the capital to reopen. The failure's own
     * record, now that nothing absorbs it (resolutionLossThisMonth stays for
     * what creditors absorbed before 0.7.14).
     */
    private double shortfallThisMonth, shortfallLifetime;

    /** The hole it failed with this month; nothing in a month it did not fail. */
    public double getShortfallThisMonth() { return shortfallThisMonth; }
    /** ...and over its life. */
    public double getShortfallLifetime()  { return shortfallLifetime; }
    /** True while it waits for the city: failed, frozen, not yet resolved. */
    public boolean isInResolution()       { return inResolution; }

    /*
     * ONE FIELD WAS BEING ASKED TO BE A FLOW AND A STOCK. resolutionLoss was
     * zeroed in startMonth() because MoneyAudit needs this month's boundary
     * crossing, and it was saved, displayed and documented as "the money its
     * creditors ate" across the city's life. So the Bank tab printed "Times it
     * has failed: 308" beside "Its creditors absorbed: $0" in 3,693 of 4,001
     * months, and the save carried whatever the save month happened to hold.
     * The true lifetime figure was $22.65bn - six times the $3.76bn of city
     * capital the summary did report. Two fields now, one per question.
     */
    private double resolutionLossThisMonth;
    private double resolutionLossLifetime;

    public boolean isInsolvent()      { return inResolution || equity() < 0; }
    /** Over the city's life. What the panel and the save want. */
    public double getResolutionLoss() { return resolutionLossLifetime; }
    /** This month only. What the audit wants. */
    public double getResolutionLossThisMonth() { return resolutionLossThisMonth; }
    public int getFailures()          { return failures; }

    /**
     * How far above the required ratio a rescued bank comes out.
     *
     * A bank lifted out of resolution at EXACTLY the required ratio has no
     * buffer at all, and re-fails on the next dollar of payroll - and each of
     * those months was counted as a fresh failure. The log showed unbroken
     * runs of monthly "failures" with no write-off in any of them, eighteen in
     * a row at one point; of 308 events in a 4,000-month run only 79 were not
     * preceded by a failing month. A real resolution puts a bank back above
     * the line, not on it. Recapitalising to this multiple of the minimum
     * took failures 308 -> 26 and months starting frozen 326 -> 0.
     */
    public static final double RESOLUTION_EXIT_BUFFER = 1.5;

    /**
     * The solvency record, for the save.
     *
     * CARRIED RATHER THAN REBUILT, and the reason is the whole of a bug this
     * class was hiding. `failures` counts the times this bank went under across
     * the city's life; `resolutionLoss` is the money its creditors ate doing so,
     * and MoneyAudit already credits that figure as a real crossing of the audit
     * boundary. Neither can be recomputed from the balance sheet a month ended
     * with, because resolveIfFailed() deliberately leaves that sheet at zero -
     * a bank that has failed six times and a bank that has never failed look
     * identical the instant the loss is absorbed.
     *
     * So every save was reading a clean bank. The count reset to 0, the loss to
     * $0, and `inResolution` to false - which un-froze a frozen bank's lending
     * on load and made the audit's boundary figure disagree with itself by the
     * whole of the loss. Found when a 1,124-month city was asked how often its
     * bank had gone under and answered "never" while running a negative profit.
     *
     * SINCE 0.7.14 NOTHING IS ABSORBED: resolveIfFailed() leaves the hole on
     * the sheet and the city's resolution pays it (Game.resolveBank()), so
     * `resolutionLoss` is what creditors ate before 0.7.14 and the holes
     * themselves are `shortfallLifetime`, carried on the end. The reason
     * stands: a resolved bank's sheet says nothing of how often it failed.
     *
     * Null on an older save, which restores as no-op - those cities had no
     * record to lose, which is exactly what they will now report.
     */
    public double[] solvencyToSave() {
        // ...and what the city has put in over its life (0.7.9), on the end,
        // and the holes it failed with (0.7.14) after it.
        return new double[]{ failures, resolutionLossLifetime, inResolution ? 1 : 0, bailoutsLifetime,
                shortfallLifetime };
    }

    public void restoreSolvency(double[] state) {
        if (state == null || state.length < 3) return;
        failures               = (int) state[0];
        resolutionLossLifetime = state[1];
        inResolution           = state[2] != 0;
        // A save from before 0.7.9 counts the city's rescues from its load.
        bailoutsLifetime       = state.length > 3 ? state[3] : 0;
        // ...and one from before 0.7.14, the holes: its creditors absorbed them.
        shortfallLifetime      = state.length > 4 ? state[4] : 0;
    }

    /**
     * The bank fails: it is frozen, and it waits for the city.
     *
     * WHY THIS HAS TO EXIST. Without it an insolvent bank goes on lending and
     * being charged for wholesale funding it can neither repay nor shed, and
     * the charge is a share of a balance that the charge itself is growing.
     * It compounds: measured over four thousand months before 0.7.0, a failed
     * bank reached NEGATIVE 1.9 x 10^52 of equity, which is not a number about
     * a city, it is a geometric series with a bad sign. Frozen, it lends only
     * to keep its borrowers going (lendsOnlyToKeepBorrowersGoing()).
     *
     * WHO EATS THE HOLE: THE CITY, FOR ITS SHARES (0.7.14). Until 0.7.14 the
     * hole was "absorbed from outside" here - cash += shortfall, declared to
     * MoneyAudit as "+ bank ResolutionLoss" - by creditors who were in fact
     * the central bank's window, and who never lent the city anything. Jerus
     * answered the question this javadoc had carried since 0.7.0: "City takes
     * the shares". Nothing is absorbed here any more. The bank carries its
     * hole - its cash further under nothing, which is borrowing at the
     * window (borrowings()), advanced by the central bank at the next settle
     * like any other - and Game.resolveBank() pays the hole and the capital
     * to reopen, takes every common share for the city, and wipes the old
     * owners out, as a real resolution does (CDIC, "How bail-in works").
     * Automatic, that is the month it fails; on the button, whenever the
     * player presses, and a bank left frozen carries its hole at the window's
     * rate meanwhile. No money arrives from outside the city.
     */
    public void resolveIfFailed() {
        double shortfall = -equity();
        if (shortfall > 0) {
            if (!inResolution) {
                failures++;
                shortfallThisMonth += shortfall;
                shortfallLifetime  += shortfall;
            }
            inResolution = true;
            // A failure is past any capital plan: what reopens is the resolution's bank (BKH1).
            restoring = false;
            adequateCapitalMonths = 0;
            return;
        }
        /*
         * ...OR EARNS ITS WAY BACK OUT.
         *
         * A frozen bank still collects on the book it already has, and retained
         * profit is capital like any other. Requiring a bailout to lift the
         * freeze meant a bank that had rebuilt its capital stayed shut anyway -
         * measured over four thousand months, one sat on $38M of equity, lent
         * nothing, and ordered 2,190 branches trying to fix a problem it had
         * already fixed. The city's capital - a resolution for its shares
         * since 0.7.14 - is the fast way out, not the only one.
         */
        if (inResolution && equity() >= resolutionExitEquity() - exitTolerance(0)) {
            inResolution = false;
        }
    }

    /**
     * How near its exit level a frozen bank's equity must be to count as
     * there: a hair of the largest figure that struck it - its balance sheet,
     * or the capital just paid in - what those sums round by. A fixed 1e-9
     * was under the rounding of a hole in the trillions, so a resolution paid
     * to exactly the exit level could leave the bank a hair short, still
     * frozen - and resolved, and paid for, again in the same month (0.7.14,
     * the Insane and held-25% ensembles). A numerical guard, not a policy.
     */
    private double exitTolerance(double moved) {
        double scale = Math.max(Math.abs(moved), Math.max(Math.abs(resolutionExitEquity()), Math.abs(totalAssets())));
        return Math.max(1e-9 * moneyScale, 1e-12 * scale);
    }

    /**
     * The equity at which the freeze lifts, however the bank gets there.
     *
     * The required ratio times RESOLUTION_EXIT_BUFFER, and the SAME number
     * recapitalisationNeeded() asks the city to bring a failed bank's equity
     * up to - since 0.7.14 over the hole it carries, which nobody absorbs -
     * so a resolution sized by the one is exactly enough for the other. The
     * first version lifted the freeze at the bare ratio and asked the city
     * for the bare ratio, which is a bank with zero buffer - see
     * RESOLUTION_EXIT_BUFFER.
     */
    public double resolutionExitEquity() {
        // The larger of the two minimums since round 2 of 0.7.11.
        double byBook = minimumEquity() * RESOLUTION_EXIT_BUFFER;
        /*
         * ...AND NEVER LESS THAN ONE BRANCH'S CAPITAL. The ratio is struck on
         * the book, so a bank that has lost its book along with its equity
         * needs, by the ratio, nothing at all - and a bank with nothing lends
         * nothing, so it never gets a book, so it never needs anything. A
         * deadlock, and it was the end state of every long run that had ever
         * been recorded: "equity $0k against a book of $0k", two branches,
         * $66bn of deposits, not a dollar lent, and a treasury holding $45bn
         * that was never asked. The floor is what one branch is capitalised
         * with when it opens, because an institution with less than that is
         * not one.
         */
        // In today's money - the constant is the founding unit's, and a
        // reformed city's bank read the unreformed floor here, a hundred
        // times what one of its branches is capitalised with, and never left
        // resolution. Found by DenominationCheck on 2026-09-11, the day the
        // bank first earned its way back (see placementIncome).
        double floor = branches > 0 ? paidInPerBranch : 0;
        return Math.max(byBook, floor);
    }

    /**
     * What it would take to put the bank back on its feet.
     *
     * A FAILED bank is asked for resolutionExitEquity() - the minimum with
     * RESOLUTION_EXIT_BUFFER over it, never less than one branch's capital -
     * which is what lifts the freeze, and since 0.7.14 for the hole it
     * carries under that, which nobody absorbs any more (resolveIfFailed()).
     * Game.resolveBank() pays the two together.
     *
     * A STANDING bank is asked for nothing while it holds the city's minimum,
     * CAPITAL_RATIO of its weighted book - between the minimum and its own
     * target it rebuilds out of the profit its payout policy keeps - and,
     * once it is under the minimum, for what takes it back to its own target
     * (0.7.8). The trigger is the city's rule; the amount is the bank's,
     * because at the minimum the bank's own rule lets it lend nothing new
     * (lendingGrowthLimit()). Asked for the bare minimum, a bank the city
     * topped up sat on the line with its lending shut: held at a 10% dial,
     * seed 0's was put back at exactly 8.00% month after month and spent 538
     * months lending only to keep its borrowers going. A regulator's capital
     * plan restores a bank to its buffers, not to the edge of them. Until
     * 0.7.8 a standing bank was asked for 12% - the minimum times the exit
     * buffer - whenever it was under that, which the Bank tab read as "under
     * its required ratio".
     */
    public double recapitalisationNeeded() {
        if (!inResolution && equity() > 0) {
            // The larger of the two minimums and the larger of the two
            // targets since round 2 of 0.7.11 (minimumEquity()).
            if (equity() >= minimumEquity()) return 0;
            return Math.max(0, targetEquity() - equity());
        }
        double held = equity();
        double need = Math.max(0, resolutionExitEquity() - held);
        // MA2: cash paid in first clears an overdraft, then adds zero-weighted exposure.
        // Solve held + payment >= exitRatio * (exposure + max(0, payment - borrowings))
        // as well as the unchanged risk-weighted requirement and one-branch floor above.
        double exitRatio = leverageMinimum() * RESOLUTION_EXIT_BUFFER;
        double withCash = (exitRatio * (exposure() - borrowings()) - held) / (1 - exitRatio);
        return Math.max(need, withCash);
    }

    /**
     * Deposits at which half of new bank capital is found at home.
     *
     * FINANCIAL DEEPENING, which is the honest name for what this models and
     * the reason it is a curve rather than a constant. A poor country's banks
     * are owned by foreigners because nobody at home has the savings to own
     * them; a rich country's are owned by its own savers and pension funds. The
     * city crosses from one to the other as it accumulates deposits, and it
     * does so gradually.
     *
     * Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1).
     */
    public static final double DOMESTIC_CAPITAL_SCALE = 400_000 * PriceLevel.FACTOR;

    /**
     * The same, in today's money.
     *
     * A SCALE is a money quantity even though it never leaves anybody's
     * pocket: it is the size of savings at which half a bank's capital can be
     * raised at home, and after a hundred-to-one reform an unreformed $400,000
     * would mean forty million founding dollars of savings - so a mature city
     * would suddenly be raising all its bank capital abroad. Which is exactly
     * the class of bug that pinned the currency at its ceiling in phase 4.
     */
    private double domesticCapitalScale = DOMESTIC_CAPITAL_SCALE;

    /** The share of new paid-in capital the city's own savers can find. */
    public double domesticCapitalShare() {
        double savings = getDeposits();
        if (savings <= 0) return 0;
        return savings / (savings + domesticCapitalScale);
    }

    /**
     * Shareholders' money, put in as capital - and WHOSE shareholders.
     *
     * THE BALANCE OF PAYMENTS WAS BEING DECIDED BY THIS METHOD, and nobody
     * chose that. Every branch takes PAID_IN_PER_BRANCH of capital, all of it
     * declared as arriving from abroad, and the playtest opened 1,081 branches:
     * $34.6B of foreign capital over a run, unbounded, uncosted, and larger
     * than every other item on the city's foreign account put together. Jerus
     * flagged it twice; the second time was after being told phase 4 would make
     * it worse, which it would - capital flows land in this same bank.
     *
     * The fix is not a cap, because a cap would be a number somebody invented.
     * It is asking WHO the shareholders are. A city with no savings has no
     * domestic investors and its bank is foreign-owned by necessity; a city
     * with $160B on deposit owns its own banks, and the money for the next
     * branch comes from savers down the road. Nothing is capped. The foreign
     * share simply stops being 100% as soon as the city has anything of its own.
     *
     * The money is identical either way and so is the audit's cash identity -
     * households sit outside the audited pools whichever country they are in.
     * What changes is which line of the balance of payments it lands on, which
     * is the entire question.
     */
    public void injectCapital(double amount) {
        /*
         * ALL OF IT FROM ABROAD, since 2026-09-10 (evening). The curve above
         * used to split this by how much the city had on deposit, and the
         * "home" half was money no household ever paid - a declaration, not a
         * transaction. The register sells the shares now (Equity, through
         * Game.capitaliseBank()): what the households buy arrives by the
         * two-argument form below out of their own savings, and what they do
         * not buy is the world's. This form is for a fixture standing up a
         * bank with no city round it.
         */
        injectCapital(0, amount);
    }

    /**
     * Shareholders' money, put in as capital, and whose: the households'
     * part came out of their savings through the register, the rest from
     * the world. Both land in equity; the balance of payments reads only the
     * second.
     *
     * Cash in with no loan attached, so it lands squarely in equity - which is
     * the whole point of the exercise and the only thing that lifts a bank out
     * of a credit crunch.
     */
    public void injectCapital(double fromHome, double fromAbroad) {
        double amount = Math.max(0, fromHome) + Math.max(0, fromAbroad);
        if (amount <= 0) return;
        cash += amount;
        capitalFromHome += Math.max(0, fromHome);
        capitalInjected += Math.max(0, fromAbroad);
    }

    /**
     * Pays the owners. Cash out, equity down by the same, and its own line on
     * the statement so the equity movement still articulates - see
     * BankCheck's "equity moves by the month's profit and by nothing else".
     *
     * @param amount decided by the register and the till; nothing is checked here
     */
    public void payDividend(double amount) {
        if (amount <= 0) return;
        cash -= amount;
        dividendsPaid += amount;
        dividendRing[payoutMonths % YEAR_MONTHS] += amount;
    }

    private double dividendsPaid;

    /** What it paid its shareholders this month. */
    public double getDividendsPaid() { return dividendsPaid; }

    /**
     * The city's capital in a resolution (0.7.14): the treasury's money, for
     * every common share (Game.resolveBank()).
     *
     * Kept apart from injectCapital() for one reason and it is not bookkeeping
     * fussiness: shareholders' capital arrives from outside the city and the
     * money audit has to see it arrive, while the city's does not - it moves
     * from one pool inside the city to another and cancels. Declaring both the
     * same way would have the treasury printing money every time it did this.
     *
     * It was a gift until 0.7.14 - a bailout, capital for no shares,
     * the owners keeping theirs - and it is the price of the shares now: the
     * register passes every one to the city in the same resolution
     * (Game.resolveBank(), Equity.takeAllForCity()), and the old owners'
     * paid-in capital is written off against the losses first (wipeOwners()).
     *
     * ===================== THE KNOWN HOLE, CLOSED FOR A RESOLUTION =====================
     *
     * Jerus, on being shown the gift: "i just realized something, bail out but
     * city requires bank to lend... so for now yes thats bad, but dont worry we
     * will add foreign debt or money printing next prompt."
     *
     * He was right. The city funds itself by selling paper, and the buyer of
     * that paper is this bank - so a treasury with no cash that borrowed to
     * recapitalise its bank had the bank lend it the money the bank was about
     * to be given, and the bank capitalised itself with its own credit
     * (circular capital: no money created, but capital, which is what the
     * ratio constrains). Since 0.7.14 A RESOLUTION IS PAID AS A PROMISE
     * (TreasuryLine.BANK_RESOLUTION; Jerus: "Central bank advances it"): the
     * treasury's cash first, and what it lacks the central bank advances at
     * the next settle, past its ceiling if it must - money the central bank
     * makes, not this bank's credit. The hole stays open for the PREFERRED
     * (issuePreferred()): a purchase, and a treasury short of it is offered
     * the funding page's local paper, which this bank may be the buyer of.
     */
    public void takeResolutionCapital(double amount) {
        if (amount <= 0) return;
        cash += amount;
        bailoutReceived += amount;
        bailoutsLifetime += amount;
        // Back in business the moment it holds what it is required to hold -
        // to within what the payment itself rounds by (exitTolerance()).
        resolveIfFailed();
        if (inResolution && equity() >= resolutionExitEquity() - exitTolerance(amount)) inResolution = false;
    }

    /* =====================================================================
       THE CITY'S CAPITAL (0.7.14): A RESOLUTION, AND THE PREFERRED

       Two ways the city puts capital into its bank, and neither is a gift.

       A FAILED BANK IS RESOLVED FOR ITS SHARES (Game.resolveBank()): the
       preferred and its warrants, if the city holds any, are cancelled - they
       were capital, and the hole took them (cancelPreferred()); the old
       owners' paid-in capital is written off against the losses
       (wipeOwners()) - losses fall on common shareholders first, and they
       lose everything (CDIC, "How bail-in works"); and the city pays the hole
       and the capital to reopen (takeResolutionCapital()) for every common
       share. The UK's own, for scale: Northern Rock was taken into public
       ownership in 2008 by transferring its shares to the Treasury, and RBS
       took GBP 45.5bn (2008-09), the stake peaking at 84.4%, fully sold by 30
       May 2025 for about GBP 35bn back (HM Treasury, "Government completes
       exit from NatWest", 2025).

       A STANDING BANK UNDER ITS MINIMUM ASKS FOR PREFERRED (Jerus:
       "Preferred shares ... and its a popup message saying bank wants to
       issue you shares"), on the TARP Capital Purchase Program's term sheet
       (home.treasury.gov/system/files/136/termsheet.pdf):

         SIZE        what takes it back to its target (recapitalisationNeeded()),
                     held between PREFERRED_MIN_SHARE and PREFERRED_MAX_SHARE
                     of its risk-weighted assets (getWeightedBook()) - "not less
                     than 1% of its risk-weighted assets and not more than the
                     lesser of (i) $25 billion and (ii) 3%". The $25 billion is
                     a 2008 dollar figure for the largest US banks and is not
                     carried; past 3% it asks for 3% and says so.
         DIVIDENDS   cumulative, PREFERRED_RATE a year until the fifth
                     anniversary, PREFERRED_STEP_RATE after, accrued monthly on
                     each block and paid to the city's fund when the bank can -
                     only from what it holds over its target, the line under
                     which it pays its common owners nothing either
                     (dividendDue()); what it cannot pay accrues on the block.
                     No common dividend while any is unpaid.
         CONSENT     for PREFERRED_CONSENT_MONTHS: no buyback of its own shares
                     and no rise in the common dividend a share, the city
                     consenting to neither - the bank simply does neither.
         REDEMPTION  each block whole at its third anniversary
                     (PREFERRED_REDEEM_MONTHS; Jerus, round 2: "Sell new shares
                     to repay"), at the term sheet's price: "All redemptions of
                     the Senior Preferred shall be at 100% of its issue price,
                     plus (i) in the case of cumulative Senior Preferred, any
                     accrued and unpaid dividends". Paid from what the bank
                     holds over its target first; the rest by an offering of
                     new common to the public, the branch openings' path
                     (Game.capitaliseBank(), Equity.offer()) - the households
                     past their cushion, the world for the rest - as many US
                     banks sold shares to repay TARP in 2009. The city never
                     subscribes, so whatever common it holds is diluted
                     (redeemDuePreferred()).
         WARRANTS    on common shares worth WARRANT_SHARE of the preferred at
                     last month's price, struck at it (TARP's 20-trading-day
                     average is about a month), for WARRANT_TERM_MONTHS, every
                     block together on no more than WARRANT_MAX_SHARE of the
                     shares in issue (FWR1). Once no
                     preferred is left, the bank buys back every warrant the
                     city holds at its fair value (TreasuryFund.callValue(),
                     Black-Scholes, diluted: warrantValue()) - "Following the redemption in whole of the
                     Senior Preferred held by the UST, the QFI shall have the
                     right to repurchase any other equity security of the QFI
                     held by the UST at fair market value" - paid the same way,
                     spare capital first, then an offering
                     (repurchaseWarrants()). Unrepurchased at expiry, they are
                     exercised if in the money, cashless - the city takes the
                     new shares a cash exercise at the strike nets, every block
                     due together (exerciseExpiredWarrants(), REV-FWR1).
         CAPITAL     it counts in equity for every ratio (TARP's counted as
                     Tier 1) and ranks ahead of common: its dividend first, its
                     loss at a failure first with the owners'.
       ===================================================================== */

    /** The least preferred the bank asks for, of its risk-weighted assets: 1%, TARP's "not less than 1% of its risk-weighted assets". */
    public static final double PREFERRED_MIN_SHARE = .01;

    /** ...and the most: 3%, TARP's "not more than ... 3% of its risk-weighted assets". */
    public static final double PREFERRED_MAX_SHARE = .03;

    /** The preferred's dividend, a year, until its fifth anniversary: 5%, TARP's "cumulative dividends at a rate of 5% per annum until the fifth anniversary". */
    public static final double PREFERRED_RATE = .05;

    /** ...and after it: 9%, TARP's "thereafter at a rate of 9% per annum". */
    public static final double PREFERRED_STEP_RATE = .09;

    /** The months to the step: the fifth anniversary. */
    public static final int PREFERRED_STEP_MONTHS = 60;

    /** The months the city's consent binds - no buyback, no rise in the common dividend a share: three years, TARP's "until the third anniversary". */
    public static final int PREFERRED_CONSENT_MONTHS = 36;

    /** When a block is redeemed whole: its third anniversary, the first TARP's term sheet allows it from anything but new common ("may not be redeemed for a period of three years ... except with the proceeds from a Qualified Equity Offering") - Jerus: "Sell new shares to repay". */
    public static final int PREFERRED_REDEEM_MONTHS = 36;

    /** The warrants' reach, of the preferred's amount: 15%, TARP's "aggregate market price equal to 15% of the Senior Preferred amount". */
    public static final double WARRANT_SHARE = .15;

    /** The warrants' term, in months: ten years, TARP's. */
    public static final int WARRANT_TERM_MONTHS = 120;

    /**
     * The most of the bank's shares in issue the city's warrants may reach, every block together (FWR1): a fifth, kept through every
     * issue, split, retirement and exercise. TARP's 15% (WARRANT_SHARE) bounds the warrants in money at the strike, not the share of
     * the bank they take once the price recovers: struck at the exchange's floor it wrote warrants on 2.04 trillion shares of a bank
     * with thousands in issue in Jerus's city (2026-12-14). A fifth is the exchanges' line for an issue below market (NYSE Listed
     * Company Manual 312.03(c), Nasdaq Rule 5635(d)), where they ask the shareholders' vote at 20% or more; TARP's term sheet asked a
     * bank past it to call that meeting, and this city's bank has none. The fifth itself is allowed: a game choice a hair over the rule.
     */
    public static final double WARRANT_MAX_SHARE = .20;

    /**
     * One block of the city's senior preferred, as it was bought: what is
     * outstanding at par, the dividends accrued on it and unpaid, the month
     * it was issued, the common dividend a share a month it may not rise past
     * while the consent binds, and its warrants - how many shares, at what
     * strike, when they expire, and whether they are still out. A block
     * redeemed with its warrants still out stays, at a par of nothing, until
     * they are bought back or exercised. Saved by Gson as it stands.
     */
    public static final class Preferred implements Cloneable {
        double par;
        double arrears;
        int issued;
        double capPerShare;
        double warrantShares;
        double strike;
        int warrantsExpire;
        boolean warrantsOut;

        Preferred() { }

        /** A copy that shares nothing with this block (UP1, 2026-10-22): the autosave's, while the live block's arrears and par go on changing. A clone, so a field added later is in it. */
        Preferred copy() {
            try {
                return (Preferred) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        public double par()           { return par; }
        public double arrears()       { return arrears; }
        public int issued()           { return issued; }
        public double capPerShare()   { return capPerShare; }
        public double warrantShares() { return warrantShares; }
        public double strike()        { return strike; }
        public int warrantsExpire()   { return warrantsExpire; }
        public boolean warrantsOut()  { return warrantsOut; }

        /** Its dividend rate this month: PREFERRED_RATE, PREFERRED_STEP_RATE from the fifth anniversary. */
        public double rate(int month) { return month - issued < PREFERRED_STEP_MONTHS ? PREFERRED_RATE : PREFERRED_STEP_RATE; }

        /** True while the city's consent binds: outstanding, and under three years old. */
        public boolean inConsent(int month) { return par > 0 && month - issued < PREFERRED_CONSENT_MONTHS; }

        /** True once it is due to be redeemed: outstanding, at or past its third anniversary. */
        public boolean due(int month) { return par > 0 && month - issued >= PREFERRED_REDEEM_MONTHS; }
    }

    private final java.util.List<Preferred> preferred = new java.util.ArrayList<>();


    /** The city's month, for the preferred's anniversaries: set by Game at the top of each month and on load. */
    private int month;

    // The month's causes (0.7.14), cleared at startMonth(), saved with the month's lines.
    private double preferredIn, preferredOut, preferredDividendsThisMonth, preferredAccruedThisMonth;
    private double warrantsBoughtBackThisMonth, ownersWiped, preferredCancelled;
    // ...and over its life.
    private double preferredDividendsLifetime, preferredRedeemedLifetime, warrantsBoughtBackLifetime;
    // What its offerings of new common raised to repay the city, this month and over its life, and
    // the months a repayment - a due block, or the warrants - was left part-paid because the public did not take the whole.
    private double repaymentRaisedThisMonth, repaymentRaisedLifetime;
    private int repaymentShortLifetime;

    /** The city's month, for the preferred's anniversaries. */
    public void setMonth(int month) { this.month = month; }
    public int getMonth()           { return month; }

    /** The city's preferred outstanding at par, every block: an equity line of its own ("Preferred shares (the city)"). */
    public double preferredOutstanding() {
        double t = 0;
        for (Preferred p : preferred) t += p.par;
        return t;
    }

    /** Every block, oldest first. */
    public java.util.List<Preferred> getPreferred() { return java.util.Collections.unmodifiableList(preferred); }

    /** The preferred dividends owed and unpaid, every block together: not a liability on the sheet until paid, as preferred arrears are not. */
    public double getPreferredArrears() {
        double t = 0;
        for (Preferred p : preferred) t += p.arrears;
        return t;
    }

    /** True while any block's consent binds: no buyback, no rise in the common dividend a share. */
    public boolean inConsentPeriod() {
        for (Preferred p : preferred) if (p.inConsent(month)) return true;
        return false;
    }

    /** True when a standing bank is under its minimum, or on the capital plan that began there (BKH1), and would ask the city for preferred. */
    public boolean wantsPreferred() { return payoutStance() == Payout.UNDER_MINIMUM; }

    /**
     * What it takes back to its target: recapitalisationNeeded() for a
     * standing bank under its minimum, and, while its capital plan holds over
     * it (BKH1), what it is still short of that same target - which is the one
     * reading the hold adds to the offer: the size is main's rule on it.
     */
    private double preferredNeed() {
        if (!wantsPreferred()) return 0;
        return isUnderMinimum() ? recapitalisationNeeded() : Math.max(0, targetEquity() - equity());
    }

    /**
     * WHAT IT ASKS THE CITY FOR: what takes it back to its target, held
     * between PREFERRED_MIN_SHARE and PREFERRED_MAX_SHARE of its
     * risk-weighted assets (getWeightedBook()). Nothing when it is not
     * asking, nor in a month its plan holds it at or over its target.
     */
    public double preferredOfferSize() {
        double need = preferredNeed();
        if (!(need > 0)) return 0;
        double rwa = Math.max(0, getWeightedBook());
        return Math.max(PREFERRED_MIN_SHARE * rwa, Math.min(PREFERRED_MAX_SHARE * rwa, need));
    }

    /** True when 3% of its risk-weighted assets does not reach its target: it asks for 3%, and the rest is left to its own share issues. */
    public boolean preferredOfferCapped() {
        return preferredNeed() > PREFERRED_MAX_SHARE * Math.max(0, getWeightedBook());
    }

    /** ...and what the 3% leaves short of the target. */
    public double preferredOfferShortOfTarget() {
        return Math.max(0, preferredNeed() - preferredOfferSize());
    }

    /**
     * THE CITY BUYS ITS PREFERRED: cash in at par, an equity line of its own,
     * warrants on WARRANT_SHARE of the par at `price` - last month's price of
     * a share, which is their strike - for WARRANT_TERM_MONTHS - and never on
     * more than the room left under WARRANT_MAX_SHARE of the shares in issue
     * (warrantRoom(); FWR1: a quote at the floor wrote them on trillions).
     *
     * @param capPerShare the common dividend a share a month it may not rise
     *                    past while the consent binds: the year before this
     *                    month's, a month's worth (Game)
     * @param shares      the bank's shares in issue (Equity.getShares())
     * @return the number of shares its warrants are on
     */
    public double issuePreferred(double par, double price, double capPerShare, double shares) {
        if (!(par > 0)) return 0;
        Preferred p = new Preferred();
        p.par = par;
        p.issued = month;
        p.capPerShare = Math.max(0, capPerShare);
        p.strike = price > 0 ? price : 0;
        // ...on no more than the room WARRANT_MAX_SHARE of the shares in issue leaves past the warrants already out (FWR1).
        p.warrantShares = price > 0 ? Math.min(WARRANT_SHARE * par / price, warrantRoom(shares)) : 0;
        p.warrantsExpire = month + WARRANT_TERM_MONTHS;
        p.warrantsOut = p.warrantShares > 0;
        preferred.add(p);
        cash += par;
        preferredIn += par;
        resolveIfFailed();
        return p.warrantShares;
    }

    /**
     * THE MONTH'S PREFERRED DIVIDEND: every block accrues a twelfth of its
     * rate on its par, into its own arrears, and the bank pays what it can of
     * them, oldest block first - standing, and only from what it holds over
     * its target, the line under which it pays its common owners nothing
     * (dividendDue(): "under its target it keeps everything"). The bank's own
     * rule for a distribution, applied to this one; ranking first, the
     * preferred is paid from that room before any common dividend, which
     * waits until the arrears are cleared. What it cannot pay stays owed on
     * the block - cumulative, as TARP's is - and is paid with its par when
     * the block is redeemed.
     *
     * WHY THE TARGET AND NOT THE MINIMUM (0.7.14). The first build paid it
     * down to the minimum: a bank that had just asked for capital paid its
     * preferred straight back out of it, sat on its minimum, and the next loss
     * took it under - 22 failures in the default ensemble (8 seeds) against 8
     * at the target, in the same build before the repayment at three years
     * was added (6 with it).
     *
     * @return what it paid, to the city's fund
     */
    public double payPreferredDividends() {
        double accrued = 0;
        for (Preferred p : preferred) {
            double a = p.par * p.rate(month) / 12;
            p.arrears += a;
            accrued += a;
        }
        preferredAccruedThisMonth += accrued;
        double room = branches > 0 && !isInsolvent() && !onCapitalPlan() ? Math.max(0, equity() - targetEquity()) : 0;
        double paid = 0;
        for (Preferred p : preferred) {
            double pay = Math.max(0, Math.min(p.arrears, room - paid));
            if (!(pay > 0)) continue;
            p.arrears -= pay;
            if (p.arrears < 1e-12 * moneyScale) p.arrears = 0;
            paid += pay;
        }
        if (paid > 0) {
            cash -= paid;
            preferredDividendsThisMonth += paid;
            preferredDividendsLifetime += paid;
        }
        return paid;
    }

    /**
     * THE BLOCKS AT THEIR THIRD ANNIVERSARY ARE REDEEMED WHOLE (0.7.14;
     * Jerus: "Sell new shares to repay"), oldest first, at the term sheet's
     * price - "All redemptions of the Senior Preferred shall be at 100% of its
     * issue price, plus (i) in the case of cumulative Senior Preferred, any
     * accrued and unpaid dividends": the block's par and its own arrears.
     *
     * HOW IT IS PAID. From what the bank holds over its target first; what
     * that does not cover, `offering` raises - new common sold to the public
     * (Game.capitaliseBank(), the branch openings' path: the households past
     * their cushion, the world for the rest if the bank's record passes its
     * test), which comes into this bank's capital and goes straight out to
     * the city. So the repayment spends the capital over the target and no
     * more: a bank under its target at the anniversary pays the whole from
     * the offering and ends where it was, the offering not a recapitalisation.
     * What the offering does not raise is not paid, and the block, part-paid,
     * is due again the next month - the arrears first, then the par.
     *
     * WHAT IT MOVES. The arrears paid are a distribution, out of retained
     * (preferredDividendsThisMonth, as the monthly dividend is); the par comes
     * off the preferred's own line (preferredOut); the new common is paid in
     * (injectCapital(), capitalFromHome and capitalInjected).
     *
     * A BANK THAT IS NOT STANDING REDEEMS NOTHING: in resolution, or with no
     * branch, the due blocks wait - and a resolution cancels them - so no
     * offering is ever made for a failed bank or for none. Nor does one on its
     * capital plan (BKH1): the blocks due wait, accruing, until it is released.
     *
     * @param offering what an offering of new common raises for a sum asked:
     *                 raised and put into this bank's capital, returned
     * @return {the arrears paid, the par redeemed}, both to the city's fund
     */
    public double[] redeemDuePreferred(java.util.function.DoubleUnaryOperator offering) {
        double arrearsPaid = 0, parPaid = 0;
        if (branches <= 0 || isInsolvent() || onCapitalPlan()) return new double[] { 0, 0 };
        for (Preferred p : preferred) {
            if (!p.due(month)) continue;
            double due = p.arrears + p.par;
            double spare = Math.max(0, equity() - targetEquity());
            double raised = 0;
            if (due > spare && offering != null) {
                raised = Math.max(0, offering.applyAsDouble(due - spare));
                repaymentRaisedThisMonth += raised;
                repaymentRaisedLifetime += raised;
            }
            double pay = Math.min(due, spare + raised);
            if (!(pay > 0)) continue;
            double toArrears = Math.min(p.arrears, pay);
            double toPar = Math.min(p.par, pay - toArrears);
            cash -= toArrears + toPar;
            p.arrears -= toArrears;
            p.par -= toPar;
            if (p.arrears < 1e-9 * moneyScale) p.arrears = 0;
            if (p.par < 1e-9 * moneyScale) p.par = 0;
            preferredDividendsThisMonth += toArrears;
            preferredDividendsLifetime += toArrears;
            preferredOut += toPar;
            preferredRedeemedLifetime += toPar;
            arrearsPaid += toArrears;
            parPaid += toPar;
            if (p.par > 0) repaymentShortLifetime++;
        }
        preferred.removeIf(p -> !(p.par > 0) && !p.warrantsOut);
        return new double[] { arrearsPaid, parPaid };
    }

    /**
     * THE CITY'S WARRANTS BOUGHT BACK, once no preferred is left: every
     * warrant still out, at its fair value (warrantValue(), Black-Scholes) -
     * the term sheet's "Following the redemption in whole of the Senior
     * Preferred held by the UST, the QFI shall have the right to repurchase
     * any other equity security of the QFI held by the UST at fair market
     * value". Paid as the preferred is, spare capital over the target first,
     * then `offering`, and like the preferred's, everything raised is paid
     * out: an offering that falls short buys back the share of the warrants
     * it pays for - every block's cut by the same fraction, so their value
     * falls by exactly what was paid - and the rest stay out, to be bought
     * the next month. The offering is never left in the bank as capital. A
     * buyback of an equity instrument, so off paid-in at all it cost, as the bank's own
     * shares' is (warrantsBoughtBackThisMonth). Nothing while any preferred is
     * outstanding, or while the bank is not standing.
     *
     * THE REGISTER AS IT STANDS (REV-FWR1 1, 4): `price` is the city's
     * mark on a share (Exchange.cityMark(), fair value once the last trade is
     * a year old, never a stale quote), and the shares in issue are read
     * live, so the value is the fund's own mark after any offering the
     * month's redemption made, and a short buyback's cut is struck on the
     * register after its own offering.
     *
     * @param shares the bank's shares in issue, and `held` the city's, as warrantValue() reads them, read when used
     * @return what it paid, to the city's fund: never more than warrantValue() at `price` on the register it found
     */
    public double repurchaseWarrants(double price, double sigma, double riskFree, java.util.function.DoubleSupplier shares,
                                     java.util.function.DoubleSupplier held, java.util.function.DoubleUnaryOperator offering) {
        if (branches <= 0 || isInsolvent() || onCapitalPlan() || preferredOutstanding() > 0) return 0;
        boolean any = false;
        for (Preferred p : preferred) any |= p.warrantsOut;
        if (!any) return 0;
        double value = Math.max(0, warrantValue(price, sigma, riskFree, shares.getAsDouble(), held.getAsDouble()));
        double spare = Math.max(0, equity() - targetEquity());
        double raised = 0;
        if (value > spare && offering != null) {
            raised = Math.max(0, offering.applyAsDouble(value - spare));
            repaymentRaisedThisMonth += raised;
            repaymentRaisedLifetime += raised;
        }
        double pay = Math.min(value, spare + raised);
        if (pay + 1e-9 * moneyScale < value) {
            // Short: every block cut by the same fraction, the one that leaves them worth exactly what was not paid, on the register
            // after the offering (REV-FWR1 4). Diluted, a fraction k of them is worth k C (N - H) / (N + k M) (warrantValue(), C the
            // undiluted calls), so with R = V - pay left, k = R N / ((N - H) C - R M); on an unmoved register R N / (V N + M pay),
            // and with no dilution to speak of 1 - pay / V, as before FWR1.
            if (!(pay > 0)) return 0;
            double n = shares.getAsDouble(), h = Math.max(0, held.getAsDouble()), calls = 0, rest = value - pay;
            for (Preferred p : preferred) calls += calls(p, price, sigma, riskFree);
            double room = (n - h) * calls - rest * warrantSharesOut();
            double keep = room > 0 ? Math.max(0, Math.min(1, rest * n / room)) : 0;
            for (Preferred p : preferred) if (p.warrantsOut) p.warrantShares *= keep;
            repaymentShortLifetime++;
        } else {
            pay = value;
            for (Preferred p : preferred) p.warrantsOut = false;
            preferred.removeIf(p -> !(p.par > 0));
        }
        cash -= pay;
        warrantsBoughtBackThisMonth += pay;
        warrantsBoughtBackLifetime += pay;
        return pay;
    }

    /** What the offerings to repay the city raised this month, and over the bank's life. */
    public double getRepaymentRaisedThisMonth() { return repaymentRaisedThisMonth; }
    public double getRepaymentRaisedLifetime()  { return repaymentRaisedLifetime; }
    /** How often a repayment was left part-paid, the public not taking the whole offering: once a month for each due block short, and once for the warrants. */
    public int getRepaymentShortLifetime()      { return repaymentShortLifetime; }

    /**
     * WARRANTS AT THEIR EXPIRY, still out: exercised if in the money,
     * cashless - and gone if not. No cash moves, so equity does not; the
     * register issues the shares (Equity.issueToCityRescue()) and the
     * exchange moves the price for them (Exchange.diluteFor()).
     *
     * THE SHARES A CASH EXERCISE NETS (REV-FWR1 delta 3): every block due
     * this month solved together against the register as it stands. Paid at
     * its strike, a block of m warrants would bring the bank m K and take m
     * new shares; the bank is then worth N S + sum m K across N + sum m
     * shares, a share S' = (N S + sum m K) / (N + sum m), and handing back
     * shares worth what was paid at S' nets the city q = sum m - sum m K / S'
     * new shares - the same register, so the same value, as the cash route.
     * A block whose strike is at or over S' is let lapse, as nobody pays more
     * for a share than it is worth, and S' is struck again on the blocks
     * left. The survivors, warrants not yet due, stay out and are marked on
     * the register after it. The first reading of delta 2 discounted the
     * blocks due by every warrant out, the survivors too: 100 shares, two
     * blocks of 10 at a strike of 1 and a price of 2, only the first due,
     * took 100/23 shares where a cash exercise nets 100/21. One block alone
     * is delta 2's q = W N / (S (N - H) - W) exactly, H cancelling.
     *
     * @param price  the city's mark on a share (Exchange.cityMark())
     * @param shares the bank's shares in issue before the exercise
     * @return the new shares the city takes
     */
    public double exerciseExpiredWarrants(double price, double shares) {
        java.util.List<Preferred> due = new java.util.ArrayList<>();
        for (Preferred p : preferred) if (p.warrantsOut && month >= p.warrantsExpire) due.add(p);
        double q = 0;
        if (price > 0 && shares > 0 && Double.isFinite(price)) {
            java.util.List<Preferred> in = new java.util.ArrayList<>();
            for (Preferred p : due) if (p.warrantShares > 0 && p.strike < price) in.add(p);
            while (!in.isEmpty()) {
                double m = 0, paid = 0;
                for (Preferred p : in) { m += p.warrantShares; paid += p.warrantShares * p.strike; }
                double after = (shares * price + paid) / (shares + m);
                if (in.removeIf(p -> !(p.strike < after))) continue;
                q = m - paid / after;
                break;
            }
        }
        for (Preferred p : due) p.warrantsOut = false;
        preferred.removeIf(p -> !(p.par > 0) && !p.warrantsOut);
        return Math.max(0, q);
    }

    /** One block's warrants as plain calls, undiluted: Black-Scholes on the shares they reach for the term they have left, no call worth more than the share. Never a value on its own (warrantValue()). */
    private double calls(Preferred p, double price, double sigma, double riskFree) {
        if (!p.warrantsOut || !(p.warrantShares > 0) || !(price > 0)) return 0;
        double years = Math.max(0, p.warrantsExpire - month) / 12.0;
        return p.warrantShares * Math.min(price, TreasuryFund.callValue(price, p.strike, riskFree, sigma, years));
    }

    /** What each call is worth to the city once every warrant out is exercised (FWR1): the other owners' shares over the shares in issue after it. */
    private double dilution(double shares, double held) {
        double others = shares - Math.max(0, held), after = shares + warrantSharesOut();
        return others > 0 && after > 0 ? others / after : 0;
    }

    /**
     * WHAT THE CITY'S WARRANTS ARE WORTH TO IT (FWR1): the fund's mark on
     * them and the buyback's price. Black-Scholes on the shares they reach,
     * diluted: exercised, warrants on M shares of a bank with N in issue make
     * M new shares, so each is worth N/(N+M) of a call on a share (Hull,
     * Options, Futures, and Other Derivatives, "Warrants, employee stock
     * options, and convertibles"; Galai and Schneller, Journal of Finance,
     * 1978). The N on top counts only the shares the city does not hold: what
     * it gains by exercising comes from the bank's other owners, and it gains
     * nothing by diluting itself. So they are never worth more than M/(N+M)
     * of the other owners' shares at the price - a sixth of them at most,
     * under WARRANT_MAX_SHARE - and all the city holds in its bank, its shares
     * at the price, its preferred at par and these, never more than every
     * share at the price and the preferred. Undiluted, five blocks struck at
     * the floor on trillions of shares read $220 trillion in Jerus's city.
     *
     * @param shares the bank's shares in issue (Equity.getShares())
     * @param held   the city's, both books (Equity.getCityShares())
     */
    public double warrantValue(double price, double sigma, double riskFree, double shares, double held) {
        double d = dilution(shares, held);
        if (!(d > 0)) return 0;
        double t = 0;
        for (Preferred p : preferred) t += calls(p, price, sigma, riskFree);
        return d * t;
    }

    /**
     * The warrant shares a new block may still reach (FWR1): WARRANT_MAX_SHARE of the shares in issue, less the warrants already out;
     * none when what is left is 1e-9 of that line or less, the rounding of a count cut to it (repairWarrants()), not room for a block
     * (REV-FWR1 delta 3 6: room of that size would offer warrants on nothing worth naming, and not say the cap).
     */
    public double warrantRoom(double shares) {
        double line = WARRANT_MAX_SHARE * Math.max(0, shares), room = line - warrantSharesOut();
        return room > 1e-9 * line ? room : 0;
    }

    /**
     * The most of its own shares the bank may buy back and cancel (REV-FWR1 5): what leaves the warrants out on no more than
     * WARRANT_MAX_SHARE of what remains in issue. The cap is kept, not checked at the issue alone: once the consent lapses the
     * desk retires common (Exchange.deskCapacity()), and half a share of 100 retired took warrants on 20 past the fifth.
     */
    public double retireRoom(double shares) {
        return Math.max(0, Math.max(0, shares) - warrantSharesOut() / WARRANT_MAX_SHARE);
    }

    /**
     * A SAVE'S WARRANTS PUT RIGHT AT ITS LOAD (FWR1): a block written before
     * WARRANT_MAX_SHARE - at a quote on the exchange's floor the rule put
     * warrants on WARRANT_SHARE x par / price shares, 2.04 trillion on a bank
     * with thousands in issue in Jerus's city - is held to the room the rule
     * leaves, oldest block first, as issuePreferred() fills it. Every count
     * past the fifth (REV-FWR1 6: warrants on 50 of 100 shares too, not only
     * those past every share); a count within it is untouched, and the rule
     * keeps every count within it (warrantRoom(), retireRoom(), splitShares()
     * moving count and shares alike), so a city saved under the rule loads
     * exactly as it was saved. The fund's transfer struck on the old count,
     * the government's wealth letter and its alert are the load's to strike
     * again (Game's load path).
     *
     * @param shares the bank's shares in issue, as loaded
     * @return the warrant shares cancelled
     */
    public double repairWarrants(double shares) {
        double out = warrantSharesOut(), room = WARRANT_MAX_SHARE * Math.max(0, shares);
        // ...a hair over it is the floating point of splits and fills, not a block to cut.
        if (!(out > room * (1 + 1e-9))) return 0;
        for (Preferred p : preferred) {
            if (!p.warrantsOut) continue;
            p.warrantShares = Math.min(p.warrantShares, room);
            p.warrantsOut = p.warrantShares > 0;
            room -= p.warrantShares;
        }
        preferred.removeIf(p -> !(p.par > 0) && !p.warrantsOut);
        return out - warrantSharesOut();
    }

    /** How many shares the warrants still out reach. */
    public double warrantSharesOut() {
        double t = 0;
        for (Preferred p : preferred) if (p.warrantsOut) t += p.warrantShares;
        return t;
    }

    /**
     * THE HOLE TOOK THEM: every block of preferred and its warrants cancelled
     * at a failure - they were capital. Equity does not move (the preferred
     * was inside it); its line goes to retained, the loss that took it.
     *
     * @return {the par cancelled, the warrants' shares cancelled}
     */
    public double[] cancelPreferred() {
        double par = preferredOutstanding(), warrants = warrantSharesOut();
        if (par > 0) preferredCancelled += par;
        preferred.clear();
        return new double[] { par, warrants };
    }

    /**
     * THE OLD OWNERS ARE WIPED OUT: their paid-in capital is written off
     * against the losses, before the city's capital goes in - losses fall on
     * common shareholders first (CDIC). Equity does not move; paid in goes
     * to nothing and retained takes it. Nothing on a bank that does not keep
     * the split (an older save's).
     */
    public void wipeOwners() {
        if (!splitKnown) return;
        double paidIn = paidInCapital();
        if (paidIn != 0) ownersWiped += paidIn;
    }

    /** A split or consolidation of its shares: the dividend cap a share and the warrants' strike by the inverse, their count by the factor. */
    public void splitShares(double k) {
        if (!(k > 0) || k == 1) return;
        for (Preferred p : preferred) {
            p.capPerShare /= k;
            p.warrantShares *= k;
            p.strike /= k;
        }
    }

    public double getPreferredIn()                   { return preferredIn; }
    public double getPreferredRedeemedThisMonth()    { return preferredOut; }
    public double getPreferredDividendsThisMonth()   { return preferredDividendsThisMonth; }
    public double getPreferredAccruedThisMonth()     { return preferredAccruedThisMonth; }
    public double getWarrantsBoughtBackThisMonth()   { return warrantsBoughtBackThisMonth; }
    public double getOwnersWipedThisMonth()          { return ownersWiped; }
    public double getPreferredCancelledThisMonth()   { return preferredCancelled; }
    public double getPreferredDividendsLifetime()    { return preferredDividendsLifetime; }
    public double getPreferredRedeemedLifetime()     { return preferredRedeemedLifetime; }
    public double getWarrantsBoughtBackLifetime()    { return warrantsBoughtBackLifetime; }

    /** The preferred's record, for the save: the arrears (the blocks carry their own; this is their sum, for reading), the three lifetime figures and what its offerings to repay raised. */
    public double[] preferredRecordToSave() {
        return new double[] { getPreferredArrears(), preferredDividendsLifetime, preferredRedeemedLifetime,
                warrantsBoughtBackLifetime, repaymentRaisedLifetime, repaymentShortLifetime };
    }

    /** ...and back, with the blocks. A save from before 0.7.14 holds none. */
    public void restorePreferred(java.util.List<Preferred> blocks, double[] record) {
        preferred.clear();
        if (blocks != null) for (Preferred p : blocks) if (p != null) preferred.add(p);
        preferredDividendsLifetime = preferredRedeemedLifetime = warrantsBoughtBackLifetime = 0;
        repaymentRaisedLifetime = 0;
        repaymentShortLifetime = 0;
        if (record != null && record.length >= 4) {
            preferredDividendsLifetime = record[1];
            preferredRedeemedLifetime = record[2];
            warrantsBoughtBackLifetime = record[3];
            if (record.length >= 5) repaymentRaisedLifetime = record[4];
            if (record.length >= 6) repaymentShortLifetime = (int) Math.round(record[5]);
        }
    }

    private double capitalInjected;
    private double capitalFromHome;
    private double bailoutReceived;
    private double foundingSettlement;

    /**
     * The one-off jump in the bank's cash when the city's first branch opens and
     * it takes over the standing loan book. Crosses the city's edge; declared.
     */
    public double getFoundingSettlement() { return foundingSettlement; }

    /** Shareholders' money from OUTSIDE the city. Declared as a financial inflow. */
    public double getCapitalInjected() { return capitalInjected; }

    /**
     * ...and from the city's own savers. Declared, but not as foreign.
     *
     * Still an inflow to the audited pools - households are outside them - so
     * the cash identity is untouched by the split. It is the balance of
     * payments that stops claiming it.
     */
    public double getCapitalFromHome() { return capitalFromHome; }

    /** The treasury's money - a resolution's since 0.7.14, a gift before - from inside it. Internal, and deliberately not declared. */
    public double getBailoutReceived() { return bailoutReceived; }

    /**
     * Opens whatever branches have been built since last month, and says what
     * capital they need.
     *
     * Counted rather than watched for, so a city that builds three at once is
     * capitalised for three. The capital itself is NOT taken here since
     * 2026-09-10 (evening): it is sold as shares by the register, to the
     * city's households first and the world for the rest, and arrives by
     * injectCapital(home, abroad). See Game.capitaliseBank().
     *
     * @return the paid-in capital the new branches want, zero if none opened
     */
    public double openBranches(double nowStanding) {
        double opened = Math.max(0, nowStanding - branchesCapitalised);
        boolean founding = branchesCapitalised <= 0 && opened > 0;
        branchesCapitalised = Math.max(branchesCapitalised, nowStanding);
        if (opened <= 0) return 0;

        /*
         * THE CITY'S FIRST BANK STARTS WITH A CLEAN SET OF BOOKS.
         *
         * Everything lent before it existed was lent by somebody else - by the
         * outside world, at the punitive rate a city with no bank paid until
         * 0.7.7 (and as the window's money since). So the new bank does not
         * inherit that history; it buys the standing loan book
         * at par, funded by its shareholders' capital and by whatever it can
         * gather, and opens with exactly the equity they put in.
         *
         * Without this, a founding bank inherited every phantom cost the
         * bookkeeping had accrued while there was no bank to bear them, and
         * opened insolvent.
         */
        if (founding) {
            double opening = -getBook();
            /*
             * DECLARED, because the bank's cash is one of MoneyAudit's pools and
             * this moves it without any loan or payment behind it. What it
             * represents is real: the outside lenders who had been funding this
             * city are settled with, and the new bank takes their place. Money
             * genuinely crosses the city's edge to do that, in whichever
             * direction the position happened to be sitting.
             */
            foundingSettlement = opening - cash;
            cash = opening;
        }

        return opened * paidInPerBranch;
    }

    private double branchesCapitalised;
    public double getBranchesCapitalised() { return branchesCapitalised; }
    public void setBranchesCapitalised(double n) { this.branchesCapitalised = Math.max(0, n); }

    /**
     * Book over capacity. Infinite in a city with no bank. A MEASURE since
     * 0.7.7, not a price: the branch decisions read it until 0.7.19
     * (wantsBranch(); they read the customers and their fees since) and
     * the Bank tab shows it - 0.7.8's capital rule does not read it; until
     * 0.7.7 ratePremium() turned it into up to
     * eighteen points on every rate in the city, the loop WHAT A LOAN COSTS
     * describes.
     */
    public double strain() {
        double room = capacity();
        if (room <= 0) return getWeightedBook() > 0 ? Double.MAX_VALUE : 0;
        return getWeightedBook() / room;
    }

    /* ------------------------------- the flows ------------------------------- */

    /**
     * Interest arriving from a SECTOR or the CITY - both inside the audit, so
     * this is a transfer between pools and declares nothing.
     */
    public void takeInterest(double amount) {
        if (amount <= 0) return;
        cash += amount;
        interestEarned += amount;
        internalInterest += amount;
    }

    private double internalInterest;

    /** The part of the month's interest that came from inside the city's pools. */
    public double getInternalInterest() { return internalInterest; }

    /**
     * Paper bought below par: income the bank earns without any cash moving - and since BPM1 paper bought above it, signed: the
     * month's premium amortised comes off the interest it earned, a yield adjustment over the paper's life by the interest method
     * (Debt.bankStep(); the OCC's Bank Accounting Advisory Series, 1A question 16), not a loss the month it bought.
     *
     * The book already carries the bond at face value, so this is the other side
     * of that entry rather than a second one. Counted as internal, because the
     * city is the one paying it and the city is inside the audit.
     */
    public void takeDiscount(double amount) {
        if (!Double.isFinite(amount) || amount == 0) return;
        interestEarned += amount;
        internalInterest += amount;
        discountAccreted += amount;
    }

    /**
     * THE TREASURY BUYS ITS PAPER BACK FROM THE BANK (0.7.0), which is who
     * holds it: the price arrives as cash, the book drops by the principal at
     * once rather than at the next refresh, and the difference is the bank's
     * gain or loss on the sale - a gain when the city pays over face, a loss
     * when rates have risen and the paper is worth less than the book carries
     * it at. Until 0.7.0 a buyback paid nobody: the treasury's cash left, the
     * bond came off the list, and the bank's book fell by the principal at the
     * next refresh with nothing arriving - a $20,000k buyback cost the bank
     * $20,067k of equity (the-bank-that-never-paid.md section 5).
     *
     * Happens between two presses, like the player's other decisions, so it
     * is in no month's income statement: it moves equity where it happens, and
     * the next month opens on it (openingEquity). The weighted book loses the
     * same share of itself, so capacity is right before the next refresh.
     *
     * @return the gain (negative: the loss) on the sale
     */
    public double sellPaperBack(double price, double principal) {
        return sellPaperBack(price, principal, 0);
    }

    /**
     * ...and since 0.7.1 at amortised cost: the unearned discount riding on
     * the face that leaves goes with it, so the gain is the price less what
     * the book carried the paper at - face less the discount not yet earned.
     * Only the bank's share of a bond reaches here; the households and the
     * central bank are paid theirs by Game.repurchaseDebt().
     */
    public double sellPaperBack(double price, double principal, double unearned) {
        double before = cityBook;
        double off = Math.min(Math.max(0, principal), before);
        double u = unearnedLeaving(unearned);
        double gain = paperSaleGain(price, principal, unearned);
        cash += Math.max(0, price);
        cityBook = before - off;
        unearnedDiscount -= u;
        if (before > 0) cityWeighted *= cityBook / before;
        buybackGains += gain;
        treasuryBuybackGain += gain;
        return gain;
    }

    /**
     * What this sale would book, struck before it happens (ASH3, Jerus's Ashbourne finding 13: the player cannot see what a buyback or the
     * holdings dial costs the bank): the price less what the book carries the paper at - the face less the discount not yet earned on it,
     * each as sellPaperBack() takes it (the face no more than the book, the slice's own discount signed). Negative: the loss.
     * Held to maturity as ever: nothing here marks the rest of the book to the market.
     */
    public double paperSaleGain(double price, double face, double unearned) {
        double off = Math.min(Math.max(0, face), cityBook);
        double u = unearnedLeaving(unearned);
        return Math.max(0, price) - (off - u);
    }

    /**
     * BPM1: the unearned discount a sale of this paper takes off the book with its face: the slice's own, signed, so a premium the book
     * carries leaves with it, and a discount whole. Not capped at the book's own, as main's was: with a premium on one line and a
     * discount on another the book's figure is their net, and a cap there took off only the net (REV-BPM1, 2026-11-29: lines of +100 and
     * -80, the +100 line sold, 20 taken off, the gain short by 80 and the next refresh's re-derivation adding 80 that nothing explained).
     * The carried figure is the lines' sum at every writer (BondPremiumCheck section 10), so the slice's own is what the book holds of it.
     */
    private double unearnedLeaving(double unearned) {
        return Double.isFinite(unearned) ? unearned : 0;
    }

    /** What a face of the city's paper weighs against capital with this long left: the weight the refresh gives it (Game.refreshBank()), and so the weight that leaves the book with it. */
    public static double cityPaperWeight(double face, double remainingMonths) {
        return face * RISK_CITY * maturityWeight(remainingMonths);
    }

    /**
     * The ratio the Bank tab shows (bindingRatio(): the leverage ratio when that binds, the risk-based one otherwise) as it would stand when
     * the bank has sold this face of this piece at this price, with this much unearned discount riding on it, and the book has been
     * re-weighed (the next press): equity plus the gain over the book less that paper's own weight. The cash the sale raises weighs nothing
     * in the risk-based book, as it does not now; it counts in the exposure the leverage ratio reads.
     */
    public double ratioAfterPaperSale(Debt d, double price, double face, double unearned) {
        double off = Math.min(Math.max(0, face), cityBook);
        // This piece's own weight, as the refresh gives it; with no piece to name, the share of the city's weight the sale itself takes.
        double weight = d != null ? cityPaperWeight(Math.min(off, d.bankPrincipalPaid()), d.getRemainingMonths())
                : cityBook > 0 ? cityWeighted * off / cityBook : 0;
        return ratioAfterPaperTrade(Math.max(0, price), -off, -unearnedLeaving(unearned), -weight);
    }

    /**
     * ...and as it would stand after a trade of the city's paper of any direction (the holdings dial's): the cash, the face on the book, the
     * unearned discount and the weight each change by what is given, signed - a sale's cash positive and its face, discount and weight negative;
     * a purchase's the other way round. The book does not go under nothing, as the trade's own clamp keeps it; the discount is signed
     * since BPM1 (a premium carried).
     */
    public double ratioAfterPaperTrade(double cashChange, double faceChange, double unearnedChange, double weightChange) {
        double bookAfter = Math.max(0, cityBook + faceChange);
        double unearnedAfter = unearnedDiscount + unearnedChange;
        double weightAfter = getWeightedBook() + Math.max(weightChange, -cityWeighted);
        double cashAfter = cash + cashChange;
        double assetsAfter = Math.max(0, cashAfter) + (getBook() + (bookAfter - cityBook)) - getAllowance() + Math.max(0, securities);
        double equityAfter = assetsAfter - (totalLiabilities() - borrowings() + Math.max(0, -cashAfter) - unearnedDiscount + unearnedAfter);
        return bindingRatioOf(equityAfter, Math.max(0, assetsAfter), weightAfter);
    }

    /** The binding ratio of an equity over an exposure and a risk-weighted book: bindingRatio()'s own reading, given the three. */
    private double bindingRatioOf(double equity, double exposure, double weighted) {
        boolean leverage = leverageMinimum() * exposure > capitalMinimum() * weighted;
        if (leverage) return exposure > 0 ? equity / exposure : Double.MAX_VALUE;
        return weighted > 0 ? equity / weighted : Double.MAX_VALUE;
    }

    /* =================== THE CITY'S PAPER CHANGES HANDS (0.7.1) ===================
     *
     * Jerus, on the holders: "yes households should be able to hold." The bank
     * is the desk for the city's paper as it is for the shares: a household
     * that sells before maturity sells to it, and the central bank's holdings
     * dial buys from it and sells to it. Each trade moves cash, the book by the
     * face, and the unearned discount riding on that face at once rather than
     * at the next refresh; the difference between the price and what the book
     * carried the paper at - face less the discount not yet earned - is the
     * month's gain or loss on the city's paper, a line of the income statement
     * (afterTrading()), because these happen inside the month and the
     * statement's articulation - equity moves by net income - must see them.
     * ============================================================================ */

    /** The gain or loss on the city's paper that changed hands this month. */
    private double paperGains;

    /** What the desk paid households for their paper this month: money leaving the pools for a household, which MoneyAudit declares. */
    private double paperBoughtFromHouseholds;

    /**
     * ...and what it paid the businesses for theirs (EM1): a company asks its till for the cushion and the buyback it bids for, and what its dollars
     * abroad cannot cover it raises by selling the city's paper to the desk (OutwardInvestment.recall()). Cash from the bank's pool to a sector's
     * till, so MoneyAudit declares nothing; a month's figure, not saved, for BankCheck's reckoning of the bank's cash.
     */
    private double paperBoughtFromFirms;

    /** What the central bank paid it for paper this month, and what it paid the central bank. */
    private double paperSoldToCentralBank, paperBoughtFromCentralBank;

    public double getPaperSoldToCentralBank()     { return paperSoldToCentralBank; }
    public double getPaperBoughtFromCentralBank() { return paperBoughtFromCentralBank; }

    /**
     * THE UNEARNED DISCOUNT (0.7.1): the part of what the bank paid under face
     * for the city's paper it has not yet accreted into income, carried as a
     * liability against the book - so equity does not jump by the discount
     * the month the paper settles, and it reaches interest income a month at
     * a time. Re-derived with the book at every refresh (Game.refreshBank(),
     * DebtManager.bankUnearnedDiscount()), which is why the save needs no slot
     * for it: the paper carries its own remainder.
     */
    private double unearnedDiscount;

    public void setUnearnedDiscount(double amount) { unearnedDiscount = Double.isFinite(amount) ? amount : 0; }   // BPM1: signed, a premium carried
    public double getUnearnedDiscount()            { return unearnedDiscount; }
    public double getPaperGains()                  { return paperGains; }
    public double getPaperBoughtFromHouseholds()   { return paperBoughtFromHouseholds; }
    public double getPaperBoughtFromFirms()        { return paperBoughtFromFirms; }

    private void addToCityBook(double face) {
        double before = cityBook;
        cityBook = Math.max(0, before + face);
        if (before > 0) cityWeighted *= cityBook / before;
        else cityWeighted = cityBook * RISK_CITY;
    }

    /** A household sells this face to the desk for this price. */
    public double buyPaperFromHouseholds(double price, double face, double unearned) {
        if (!(price > 0) || !(face > 0)) return 0;
        paperBoughtFromHouseholds += price;
        return takePaperOntoTheBook(price, face, unearned);
    }

    /**
     * A business sells this face to the desk for this price (CD2, slice 4):
     * the households' trade, and the same book entry. The cash goes from the
     * bank's pool to a sector's till, both inside the audit's pools, so
     * unlike the households' it is counted by nothing (MoneyAudit has no line
     * for it); the gain against what the book carried is the month's, as theirs.
     */
    public double buyPaperFromFirms(double price, double face, double unearned) {
        if (!(price > 0) || !(face > 0)) return 0;
        paperBoughtFromFirms += price;
        return takePaperOntoTheBook(price, face, unearned);
    }

    /**
     * The world sells this face to the desk for this price (CD2, slice 5): the
     * households' trade, whatever the bank's room (as it buys theirs), and the
     * same book entry. Unlike a till's, the cash leaves the pools for abroad,
     * so Game declares it to the audit as a financial outflow (Game.getPaperBoughtFromWorld()
     * - "- desk PaperBoughtFromWorld"); the gain against what the book carried is
     * the month's, as theirs.
     */
    public double buyPaperFromWorld(double price, double face, double unearned) {
        if (!(price > 0) || !(face > 0)) return 0;
        return takePaperOntoTheBook(price, face, unearned);
    }

    /**
     * The desk pays this price and the face joins its book with the unearned discount riding on it: the month's gain or loss is the
     * difference. Since BPM1 the caller hands in the bank's own discount at cost (Debt.sell(): face less what it paid, line by line,
     * signed), so a purchase books nothing beyond the rounding of the lines' sum: a premium is carried and amortised, a bargain earned
     * over the life, neither a gain or a loss the day it buys (the OCC's Bank Accounting Advisory Series, 1A question 16).
     */
    private double takePaperOntoTheBook(double price, double face, double unearned) {
        cash -= price;
        addToCityBook(face);
        unearnedDiscount += unearned;
        double gain = (face - unearned) - price;
        paperGains += gain;
        return gain;
    }

    /** The central bank buys this face from the bank's book, in money it made. */
    public double sellPaperToCentralBank(double price, double face, double unearned) {
        if (!(price > 0) || !(face > 0)) return 0;
        double u = unearnedLeaving(unearned);
        double gain = paperSaleToCentralBankGain(price, face, unearned);
        cash += price;
        paperSoldToCentralBank += price;
        addToCityBook(-face);
        unearnedDiscount -= u;
        paperGains += gain;
        return gain;
    }

    /** What selling the central bank this face at this price would book, struck before it happens (ASH3): the price less the face less the discount not yet earned on it. */
    public double paperSaleToCentralBankGain(double price, double face, double unearned) {
        double u = unearnedLeaving(unearned);
        return price - (face - u);
    }

    /** ...and what buying it back from the central bank would book: the face less its discount, less the price; nothing since BPM1, the discount handed in being the purchase's own (face less the price: Game.holdingsPlan()). */
    public double paperPurchaseFromCentralBankGain(double price, double face, double unearned) {
        return (face - unearned) - price;
    }

    /** ...and sells it back: the bank pays, and the face returns to its book. */
    public double buyPaperFromCentralBank(double price, double face, double unearned) {
        if (!(price > 0) || !(face > 0)) return 0;
        cash -= price;
        paperBoughtFromCentralBank += price;
        addToCityBook(face);
        unearnedDiscount += unearned;
        double gain = paperPurchaseFromCentralBankGain(price, face, unearned);
        paperGains += gain;
        return gain;
    }

    /**
     * THE DISCOUNT RE-STRUCK (BK1): the part of the month's gains on the city's
     * paper that is the pooled discount re-blending at a reopening, not a
     * trade. A line keeps one pool of unaccreted discount for all its face,
     * and every holder's share of it is pro rata by face; when the line is
     * reopened at another price per face while someone other than the bank
     * holds part of it (the households' share at a settle, the central bank's
     * add-on), the pool's blended discount per face changes for every holder's
     * face, and the bank's share of it moves by more or less than the discount
     * on what the bank itself bought. WHY: until BK1 that moved the bank's
     * liability (the unearned discount) with no cash and no income behind it,
     * so equity moved by something no cause named, the movement's residual
     * opened, and the equity's two parts drifted from the equity for good
     * ($212.5M in Jerus's San Francisco city, issue #5). It is a named cause of
     * the equity's movement, routed to retained earnings (retainedThisMonth(),
     * equityMovement()) and NOT to income: booked as a gain in paperGains it
     * moved the bank's profit, so its tax and its dividend, and over 600 months
     * AutoBuildCheck's city diverged (the gate, 2026-10-29). It is an artifact
     * of the pooled discount, not an economic gain, so it moves neither profit
     * nor tax nor dividends. Since BK2 each holder's own discount moves with
     * its face, so this books nothing at a reopening at a discount; what is
     * left is a premium the bank pays beyond its own discount on the line (the
     * floor), as on main. Saved with the month's lines. A non-finite or nil gain books
     * nothing. (Where an issue or a trade releases the discount outside the
     * settle, restrikeCarriedDiscount() is the cause, since BD1.)
     */
    public void restrikeDiscount(double gain) {
        if (!Double.isFinite(gain) || gain == 0) return;
        discountRestruck += gain;
    }

    /**
     * THE DISCOUNT RE-STRUCK WHERE IT HAPPENS (BD1): the gain or loss from the
     * pooled discount moving the book's figure for the bank
     * (DebtManager.bankUnearnedDiscount()) by more or less than the trade that
     * moved it carried, booked as restrikeDiscount() books it - a named cause
     * routed to retained earnings and not to income - and the carried unearned
     * discount moved by the same at once, onto the book's figure. WHY: two
     * moves of the book's figure happened outside the settle and nothing
     * booked them. A line reopened at a premium (Game.issueLongBond()) lets the
     * proceeds over face eat the line's discount left, the settled part's
     * included, and the bank's share of it with it; and the desk handed the
     * bank the whole line's discount pro rata over the whole face
     * (Debt.unaccretedOn()) while the book counts the settled part's over the
     * settled face, which differ whenever a sale is unsettled (the treasury's
     * buyback and the call are not causes: see Game.restrikeBankDiscountCarried()).
     * Either way the book's figure moved and the carried one did not
     * follow, and the next refresh moved the bank's liability, so its equity,
     * with no cause in equityMovement(): in SectorStatementCheck on FC1's path
     * month 135's unearned discount fell 7.06 with no named cause, and "its
     * equity's parts are its equity" was off by 7.05 in 226 of 479
     * bank-months. It moves the carried figure here where restrikeDiscount()
     * does not: BK1's settle is realised by the same month's refresh, with the
     * settle's paper, but an issue between the presses, or a trade, is realised
     * by nothing until the next month's refresh, after the month has opened on
     * the old equity - so it moves equity where it happens, as the treasury's
     * buyback between two presses does (sellPaperBack()). Not clamped at
     * nothing: the gain is measured against the book, so the carried figure
     * lands on the book's, and a clamp would open the identity it closes. A
     * non-finite or nil gain books nothing. Since BK2 each holder's own
     * discount moves with its face, so this books nothing at a reopening at a
     * discount either; what is left is a premium the bank pays beyond its own
     * discount on the line (the floor), as on main. Saved with the month's
     * lines (discountRestruck).
     */
    public void restrikeCarriedDiscount(double gain) {
        if (!Double.isFinite(gain) || gain == 0) return;
        discountRestruck += gain;
        unearnedDiscount -= gain;
    }

    /** The month's gain or loss from the pooled discount being re-struck: a cause of the equity's movement, routed to retained earnings and outside getPaperGains(). Saved with the month's lines. */
    private double discountRestruck;
    public double getDiscountRestruck() { return discountRestruck; }

    /** Gains less losses on paper the treasury bought back, over the city's life. Not saved: a count for the run. */
    private double buybackGains;
    public double getBuybackGains() { return buybackGains; }

    /** Principal coming back. Cash, and the book shrinks with it. */
    public void takeRepayment(double amount) {
        if (amount <= 0) return;
        cash += amount;
    }

    /** Money out the door. */
    public void lend(double amount) {
        if (amount <= 0) return;
        cash -= amount;
    }

    /** Lending to a family, which crosses the audit's boundary and is counted. */
    public void lendToHouseholds(double amount) {
        if (amount <= 0) return;
        cash -= amount;
        lentToHouseholds += amount;
    }

    /** ...and from a household, which is outside, so both halves are declared. */
    public void takeFromHouseholds(double principal, double interest) {
        if (principal > 0) { cash += principal; repaidByHouseholds += principal; }
        if (interest > 0) { cash += interest; interestEarned += interest; interestFromHouseholds += interest; }
    }

    /**
     * A loan that will not be repaid.
     *
     * COSTS THE BOOK, NOT THE CASH. The money left the building when the loan
     * was made; what is lost now is the promise to get it back. Booking it
     * against cash would be charging the bank twice and would show up in the
     * money audit as a pool that moved for no reason.
     */
    public void writeOff(double amount) {
        if (amount <= 0) return;
        writeOffs += amount;
    }

    /**
     * ...on a business's book, by name (0.7.8), so the month's provide() can
     * draw it against the allowance that sector's book opened the month
     * holding. writeOff() above is the same loss on no book in particular -
     * a fixture's - which no allowance covers.
     */
    public void writeOffSector(String sector, double amount) {
        if (amount <= 0) return;
        writeOffs += amount;
        writtenOffBySector.merge(sector, amount, Double::sum);
    }

    /** ...and on the families' book, the debts of those discharged this month. */
    public void writeOffHouseholds(double amount) {
        if (amount <= 0) return;
        writeOffs += amount;
        householdWrittenOff += amount;
    }

    /*
     * THE HOME MORTGAGES' MONTH (HO1): the families' home loans have their own
     * counters beside the cards', because the money audit and the Bank tab
     * read the cards' flows as the cards (getLentToHouseholds() and
     * getRepaidByHouseholds() are no part of these). Month lines, cleared at
     * the top of the month and saved with its lines.
     */
    private double homeLent, homeRepaid, homeInterest, homeWrittenOff;

    /**
     * A home mortgage lent: the cash goes out to the seller (HO1), for the buyer, who owes it. Counted in getHomeLent(); the book takes it at
     * the next refresh, and until then the room it took is gone for every later loan of either kind (homeRoom()).
     */
    public void lendHomeMortgage(double amount, boolean insured) {
        if (amount <= 0) return;
        cash -= amount;
        homeLent += amount;
        if (insured) homeLentInsured += amount; else homeLentUninsured += amount;
    }

    /**
     * ...and what the owners paid on their home mortgages: the principal and the interest, both cash in. The interest is
     * income, as a card's is (interestEarned), and counted by who paid it among the families' (interestFromHouseholds,
     * so the interest by payer still sums to the whole), and apart in getHomeInterest().
     */
    public void takeHomeMortgage(double principal, double interest) {
        if (principal > 0) { cash += principal; homeRepaid += principal; }
        if (interest > 0) {
            cash += interest;
            interestEarned += interest;
            interestFromHouseholds += interest;
            homeInterest += interest;
        }
    }

    /**
     * ...and an UNINSURED home mortgage that will not be repaid, the loss recognised (HO1). Like writeOff() it COSTS THE
     * BOOK, NOT THE CASH: the loan's money left the building when it was lent, and the book loses the balance at the next
     * refresh. It is the month's write-offs, so the provision charges it once (provisions()); it is NOT householdWrittenOff,
     * which is the cards' loss and which the families' allowance absorbs - no allowance is held against a home mortgage,
     * its expected loss is in its price (HOME_LOSS_RATE). An INSURED loan's loss is the insurer's: receiveInsuranceClaim().
     */
    public void writeOffHomeMortgages(double amount) {
        if (amount <= 0) return;
        writeOffs += amount;
        homeWrittenOff += amount;
    }

    /** What it lent on home mortgages this month. */
    public double getHomeLent()       { return homeLent; }
    /** ...the principal the owners repaid on them. */
    public double getHomeRepaid()     { return homeRepaid; }
    /** ...the interest they paid, inside getInterestFromHouseholds(). */
    public double getHomeInterest()   { return homeInterest; }
    /** ...and the uninsured loss it recognised on them, inside getWriteOffs(). */
    public double getHomeWrittenOff() { return homeWrittenOff; }

    /** Wages and running costs, which are real money leaving. The upkeep is all of the buildings' costs; see the three-part form. */
    public void payRunning(double payroll, double upkeep) {
        payRunning(payroll, upkeep, 0);
    }

    /**
     * ...and with the operating cost one LATER branch carries (0.7.19,
     * revised: the charter is exempt from it - see THE BRANCHES, BY THEIR
     * CUSTOMERS). The game pays this way; the three-part form is a bank whose
     * branches all paid alike, as a hand-built one's do.
     */
    public void payRunning(double payroll, double repairs, double operating, double operatingPerLaterBranch) {
        payRunning(payroll, repairs, operating);
        this.upkeepPerLater = Math.max(0, operatingPerLaterBranch);
        this.charterExempt = true;
    }

    /** This month's operating cost a later branch carries, and whether the month's operating cost left the charter out. See closeMonth(). */
    private double upkeepPerLater;
    private boolean charterExempt;

    /**
     * Wages, the branches' repairs and their operating costs (0.7.19):
     * upkeep is the repairs and the running costs together, which is what
     * every reader of it - the profit, the running-cost rate a loan is
     * priced on, the branch rule - means by what the buildings cost.
     *
     * THE OPERATING COST WAS CHARGED TO NOBODY until 0.7.19. The Commercial
     * Bank's template has always carried upkeep - 190 a month in founding
     * thousands, its rent, systems and supplies - and nothing read it, so a
     * branch cost its payroll and its repairs and no more. Jerus's branch
     * rule is "maintenance and operating costs", so it is paid now, here,
     * as the city's own services pay their templates' upkeep: a real
     * outflow of the bank's cash, bought of Business Services since HL1
     * (Game.nextMonth(); BusinessServices.sellBankUpkeep()) and noted to the
     * audit as "chk - bank Operating", a pool paying a pool.
     *
     * @param repairs   the branches' repair bill, paid to the builders
     * @param operating their templates' operating cost, paid out of the city
     */
    public void payRunning(double payroll, double repairs, double operating) {
        this.payroll = Math.max(0, payroll);
        this.operatingCost = Math.max(0, operating);
        this.upkeep = Math.max(0, repairs) + this.operatingCost;
        cash -= this.payroll + this.upkeep;
    }

    /** The branches' operating cost this month, inside getUpkeep(): what leaves the audited pools rather than reaching the builders. */
    private double operatingCost;
    public double getOperatingCost() { return operatingCost; }

    /* =====================================================================
       FEES (0.7.7)

       Jerus: "yes both" - account fees and loan fees. A real bank's revenue
       is about three-fifths net interest and two-fifths fees (Canada's big
       banks); this one's was all interest, so every cost it had was priced
       into its borrowers' rates or not covered at all.

       THE ACCOUNT FEE is a month's charge on every housed household - the
       working families, the retired, the out of work and the students, not
       the orphans, the prisoners or anybody without a home - real, so
       neither inflation nor a reform erases it: its base is ACCOUNT_FEE
       struck at the expected price level in today's unit since 0.7.42
       (seedConstants(), from Game.restrikeMoneyConstants()), and Game reads
       accountFee(1) - it was the base at the month's price index. It comes out of the
       households' money with their other fixed bills (HouseholdBalance) and
       arrives here as cash from outside the audit's pools, declared the way
       the interest they pay is ("+ bank AccountFees").

       THE LOAN FEE is LOAN_FEE of new lending. A business pays it out of the
       loan's proceeds - its cash to this bank's cash, both pools, so an
       internal transfer that cancels in the audit (BusinessDebtManager). A
       household's is added to what it owes, the way a credit line's fee is,
       so no cash moves and nothing is declared: it is income the day it is
       charged and cash the day it is repaid, through the repayments the
       audit already reads.
       ===================================================================== */

    /** A month's account fee on every housed household, in founding thousands: $12, the middle of what an everyday chequing account costs a month at Canada's big banks ($10-15, 2025). Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double ACCOUNT_FEE = .012 * PriceLevel.FACTOR;

    /** The fee on new lending, a share of the principal: one per cent, a typical arrangement fee on a commercial loan. */
    public static final double LOAN_FEE = .01;

    /** ACCOUNT_FEE in today's unit - reseeded and reformed with the other money constants, and struck at the expected price level since 0.7.42. */
    private double accountFeeBase = ACCOUNT_FEE;

    /** A month's account fee per housed household, the base times this factor (Game passes 1 since 0.7.42: the base is struck at the expected price level; it passed the price index), in today's money - nothing in a city with no branch, which has no bank to hold an account at. */
    public double accountFee(double priceIndex) {
        if (branches <= 0) return 0;
        return accountFeeBase * Math.max(0, priceIndex);
    }

    /** The month's fees: accounts, loans paid in cash (a business's), and loans added to what is owed (a household's). */
    private double accountFees, loanFeesPaid, loanFeesOwed;

    /** The households' account fees, in cash from outside the pools. Declared. */
    public void takeAccountFees(double amount) {
        if (!(amount > 0)) return;
        cash += amount;
        accountFees += amount;
    }

    /** The households paying this month's account fee (0.7.19): the bank's customers, whom its branches share. Set by Game with the fees; a count, so a reform leaves it. */
    private double customers;
    public void setCustomers(double households) { this.customers = Math.max(0, households); }
    public double getCustomers() { return customers; }

    /** Loan fees a business paid out of its proceeds: cash from another pool. Internal. */
    public void takeLoanFees(double amount) {
        if (!(amount > 0)) return;
        cash += amount;
        loanFeesPaid += amount;
    }

    /** Loan fees added to what the households owe: income now, no cash until they repay, and the book carries them from the next refresh. */
    public void bookLoanFees(double amount) {
        if (!(amount > 0)) return;
        loanFeesOwed += amount;
    }

    public double getAccountFees()   { return accountFees; }
    public double getLoanFeesPaid()  { return loanFeesPaid; }
    public double getLoanFeesOwed()  { return loanFeesOwed; }

    /* ============================ THE FUNDING SIDE ============================
     * CBK3: cash is the net funding position, not a gross reserve account.
     * Borrowings mirror negative cash. Deposits are memorandum funding: the
     * household and sector pools already contain them, so crediting them here
     * would count their money twice. Required reserves withhold a share.
     *
     * The collateralised window covers only the residual that may be overnight:
     * eligible domestic loans net of allowances and government paper at market,
     * after haircuts. Equity, carry and unrated corporate bonds are ineligible.
     * The NSFR approximation also excludes the stable-funding requirement of
     * long assets, and the whole equity desk, from the overnight tranche.
     *
     * The rest is term wholesale debt to foreign lenders in local money.
     * The net cash position already includes its liability. Principal enters
     * the gross audit pool through the separate settled stock; it is never
     * credited to net cash a second time. Draws/repayments are financial flows,
     * interest an income flow. Only window transactions make/retire M0.
     *
     * Savers are paid by their own bases: households, sectors and hot money.
     * Paying sectors the remainder would wrongly give them foreign interest
     * or lose it when every domestic till is empty (MoneyCheck, 2026-09-07).
     */

    private double depositRate;
    private double depositInterestToHouseholds;
    private double depositInterestToSectors;

    /**
     * ...and what the hot money is paid for parking here.
     *
     * A third tranche because there is a third kind of depositor and it lives
     * abroad. Used to be folded into the sectors' share, which sent foreign
     * savers' interest to domestic businesses and lost it entirely in a month
     * when no business had a positive balance. See fundToCover().
     */
    private double depositInterestToForeign;

    /** The rate savers are being paid, a year: the month's payout over the deposits - the rate the bank chose, unless its interest margin could not pay it (isDepositPayoutHeld()). */
    public double depositRate() { return depositRate; }

    /** True when rule 2 of WHAT TO PAY SAVERS held the savers under the rate the bank chose - its margin, after its running costs or at the savers' share, could not pay it. A flow of the month, not saved. Until 0.7.7 the question was the opposite one - isDepositRateCapped(), a payout over the lending rate - which a chosen rate under the window's can no longer be. */
    public boolean isDepositPayoutHeld() { return depositPayoutHeld; }

    private boolean depositPayoutHeld;

    public double getDepositInterestToHouseholds() { return depositInterestToHouseholds; }
    public double getDepositInterestToSectors()    { return depositInterestToSectors; }
    public double getDepositInterestToForeign()    { return depositInterestToForeign; }
    public double depositInterest() {
        return depositInterestToHouseholds + depositInterestToSectors
                + depositInterestToForeign;
    }

    /**
     * Everything that earns it interest, as it stands: its loans, the bonds
     * and the city's paper it holds, the carry and the families' credit
     * lines (getBook()), and its reserves at the central bank, which earn the
     * policy rate (cashReserves()). The desk's shares earn it no interest and
     * the allowance is not netted - interest is earned on the gross book.
     * These are the sheet's lines RESERVES, BUSINESS_LOANS, INTERIM,
     * MORTGAGES, FAMILIES, CARRY, CITY_PAPER and BONDS. Reserves count
     * whatever the policy rate, so the margin read against it does not jump
     * when the rate touches zero.
     *
     * WHY: the interest margin was read against the loan book alone
     * (getBook()), while net interest also holds what the reserves earn
     * (placementIncome), and in a city whose reserves were 700 times its
     * loans it read 9,972.71% (GitHub issue #5, BK1).
     */
    public double earningAssets() { return getBook() + cashReserves(); }

    /**
     * What it charges borrowers and earns on its reserves, less what it pays
     * savers, the window and foreign wholesale creditors, at a yearly rate on the assets that earn it
     * interest (earningAssets()): a bank's whole business, as this month
     * stands. Nothing with nothing earning.
     */
    public double netInterestMargin() {
        double earning = earningAssets();
        return earning > 0 ? netInterestIncome() * 12 / earning : 0;
    }

    /*
     * THE PRICE OF WHOLESALE MONEY WAS TWO DIALS until 0.7.0: FUNDING_SPREAD,
     * two points over the risk-free rate "for being a bank rather than a
     * treasury", and FUNDING_STRETCH, six points more at a reach of one
     * deposit book, capped at three - the market charging more the further
     * past its deposits the bank reached, and the reason the premium it
     * charged its own borrowers was a bill it was actually sent. Both retired
     * with the market itself: the window charges the policy rate plus
     * CentralBank.WINDOW_PENALTY, flat, and until 0.7.7 the strain premium
     * was what still rose with reach.
     */
    private double fundingRate;

    /** Everything it owes: the mirror of a negative cash position. */
    public double borrowings() { return Math.max(0, -cash); }

    /**
     * The cheap tranche - the city's own money, lent back out.
     *
     * Measured against what its branches can GATHER, not against everything the
     * city happens to have. A bank cannot fund itself with savings held in
     * somebody's mattress. A bank with no branches has gathered nothing;
     * the bankless city's borrowing is outside this institution.
     */
    public double depositFunding() { return Math.min(borrowings(), usableDeposits()); }

    /** Funding past deposits, split between the collateralised window and foreign wholesale. */
    public double wholesaleFunding() { return borrowings() - depositFunding(); }

    /** Secured business/mortgage loan haircut: BoC SLF secured business loans; ELA mortgages (CBK3 notes). */
    public static final double BUSINESS_COLLATERAL_HAIRCUT = .30;
    /** Unsecured household loan haircut: BoC SLF's unsecured consumer portfolio. */
    public static final double HOUSEHOLD_COLLATERAL_HAIRCUT = .85;
    /** Government paper haircut: the Fed's conservative long-duration Treasury margin. */
    public static final double GOVERNMENT_COLLATERAL_HAIRCUT = .05;
    /** The window's maximum share of collateral after haircuts. */
    public static final double WINDOW_COLLATERAL_SHARE = 1;
    /** Replacement wholesale funding has a one-year term, qualifying as stable funding under NSFR. */
    public static final int WHOLESALE_TERM_MONTHS = 12;
    /** What foreign lenders add to the bank's term quote for each point its capital ratio stands under its target: 1.05 points a point, the IMF's measure of how much a bank's funding cost falls per point of regulatory capital (Schmitz, Sigmund and Valderrama, WP/17/116). */
    public static final double WHOLESALE_CAPITAL_SPREAD = 1.05;

    /** Basel NSFR required stable funding for ordinary performing long loans. */
    public static final double LOAN_STABLE_SHARE = .85;
    /** Basel NSFR required stable funding for low-risk residential mortgages. */
    public static final double MORTGAGE_STABLE_SHARE = .65;
    /** Basel NSFR required stable funding for Level 1 government paper. */
    public static final double GOVERNMENT_STABLE_SHARE = .05;
    /** Basel NSFR available stable funding from stable retail deposits. */
    public static final double HOUSEHOLD_STABLE_SHARE = .95;
    /** Basel NSFR available stable funding from short non-financial corporate deposits. */
    public static final double BUSINESS_STABLE_SHARE = .50;

    private java.util.function.DoubleSupplier settledWindow;
    /** The central bank's actual claim, including the inherited claim of a newly loaded city. */
    public void setSettledWindow(java.util.function.DoubleSupplier outstanding) { settledWindow = outstanding; }
    public double getWindowOutstanding() { return settledWindow == null ? windowFunding() : settledWindow.getAsDouble(); }

    private java.util.function.DoubleSupplier windowInterestDue;
    public void setWindowInterestDue(java.util.function.DoubleSupplier due) { windowInterestDue = due; }
    public double getWindowInterestDue() { return windowInterestDue == null ? 0 : Math.max(0, windowInterestDue.getAsDouble()); }

    /** Cash collected by the window; its expense was already accrued by fundToCover(). */
    public void payWindowInterest(double paid) { if (paid > 0) cash -= paid; }

    private double foreignWholesale, foreignWholesaleIn, foreignWholesaleOut;
    private double foreignFundingCost, windowFundingCost;
    /** BFW1: the rate the stock is locked at, its tranches' average, and the market's quote for new term money before the bank's own spread. */
    private double foreignFundingRate = DebtManager.WORLD_BASE_RATE, foreignQuote = DebtManager.WORLD_BASE_RATE;
    /** BFW1: the twelfth of the stock falling due this month, set at its start and rolled or repaid at its first settle; never saved, as no month ends with it owed. */
    private double foreignMaturing;
    /** BFW1: the new money a closed market refused this month. */
    private double wholesaleRefused;
    private double lastForeignShare;

    private java.util.function.DoubleSupplier governmentCollateral;
    public void setGovernmentCollateral(java.util.function.DoubleSupplier value) { governmentCollateral = value; }

    /** Eligible domestic loans net of allowances and government paper at market, after haircuts; no equity or carry. */
    public double windowCollateral() {
        double businesses = Math.max(0, sectorBook - Math.max(0, getAllowance() - householdAllowance));
        double families = Math.max(0, householdBook - householdAllowance);
        // BPM1: the fallback (no market wired) at most at face, as the floored discount always held it: no collateral from a premium.
        double government = governmentCollateral == null ? Math.max(0, cityBook - Math.max(0, unearnedDiscount))
                : Math.max(0, governmentCollateral.getAsDouble());
        return businesses * (1 - BUSINESS_COLLATERAL_HAIRCUT)
                + families * (1 - HOUSEHOLD_COLLATERAL_HAIRCUT)
                + government * (1 - GOVERNMENT_COLLATERAL_HAIRCUT);
    }

    /** Window tranche: collateralised and with every dollar of equity inventory kept out of it. */
    public double windowFunding() {
        if (!(branches > 0)) return 0;
        double need = wholesaleFunding();
        // BFW1: a closed market's term funding is the stock it already holds, so the window, against its collateral, is asked for the rest.
        double termRequired = wholesaleMarketOpen() ? Math.max(0, requiredStableFunding() - coreStableFunding()) : foreignWholesale;
        double requested = Math.max(0, need - Math.max(Math.max(0, securities), termRequired));
        // A zero request needs no collateral price; do not walk the government's
        // whole book for a cash-rich bank. NaN requests still reach the original minimum.
        if (requested == 0) return 0;
        return Math.min(windowCollateral() * rules.get(BankRules.Dial.WINDOW_LIMIT), requested);
    }

    /** The ceiling on total issued principal, separate from the current funding request. */
    public double windowCreditLimit() { return windowCollateral() * rules.get(BankRules.Dial.WINDOW_LIMIT); }

    /** NSFR approximation by book: the equity desk is wholly stable-funded, with no overnight allowance. */
    public double requiredStableFunding() {
        double ordinary = Math.max(0, sectorBook - mortgageBook) + Math.max(0, householdBook)
                + Math.max(0, carryBook) + Math.max(0, bondBook);
        return Math.max(0, ordinary - getAllowance()) * LOAN_STABLE_SHARE
                + Math.max(0, mortgageBook) * MORTGAGE_STABLE_SHARE
                + Math.max(0, cityBook - unearnedDiscount) * GOVERNMENT_STABLE_SHARE
                + Math.max(0, securities);
    }

    /** Own capital and core deposits; hot money and overnight advances have no stable value. */
    public double coreStableFunding() {
        return Math.max(0, Math.max(0, equity()) + Math.max(0, householdDeposits) * HOUSEHOLD_STABLE_SHARE
                + Math.max(0, sectorDeposits) * BUSINESS_STABLE_SHARE - reserveRequired());
    }

    /** The foreign wholesale liability actually settled, distinct from hot deposits. */
    public double getForeignWholesale() { return foreignWholesale; }
    public double getForeignWholesaleIn() { return foreignWholesaleIn; }
    public double getForeignWholesaleOut() { return foreignWholesaleOut; }
    public double getForeignFundingCost() { return foreignFundingCost; }
    /** The rate the foreign stock is locked at: its tranches' average, each struck at the offer of the month it was lent or rolled (BFW1). */
    public double getForeignFundingRate() { return foreignFundingRate; }
    /** The foreign lenders' quote for new term money before the bank's own spread: the sovereign's local-money term rate (BFW1). */
    public double getForeignQuote() { return foreignQuote; }
    /** The new money a closed market refused this month: what the bank asked of it while insolvent or in resolution (BFW1). */
    public double getWholesaleRefused() { return wholesaleRefused; }
    public double foreignShare() { return lastForeignShare; }
    public double getWindowFundingCost() { return Math.max(0, fundingCost - foreignFundingCost); }

    /*
     * THE BANK'S OWN CREDIT, AND A MARKET THAT CLOSES (BFW1, 2026-12-02).
     *
     * Foreign lenders quote the sovereign's term rate in local money and add the bank's own spread, which widens as its capital
     * thins under its target: WHOLESALE_CAPITAL_SPREAD a point, none at or over target, the whole target's worth at no capital.
     * Measured on main (LE1's notes): a bank at 0.4% capital against a 10.5% target paid the sovereign's 7.00%, exactly as one over it.
     *
     * TERM, NOT MONTHLY REPRICING. The money is lent for WHOLESALE_TERM_MONTHS in a ladder: a twelfth falls due each month (set at
     * startMonth()) and is rolled at the month's offer, new money is lent at it, and a repayment takes the falling tranche first and
     * the rest pro rata, leaving the locked average where it was. Real banks' wholesale funding runs three to five years on average
     * (Bank of England); the model keeps the one-year term its NSFR reading already assumes.
     *
     * CLOSED WHILE INSOLVENT OR IN RESOLUTION (isInsolvent()). No lender adds money to a bank that owes more than it owns: the stock
     * may fall as the bank repays it and never rises, and the falling tranche is held over at its own rate, the stay a resolution
     * authority imposes (FSB Key Attributes 4.3). Nothing owed is erased and its interest is still charged. The window is asked for
     * what the market refuses (windowFunding()), against its collateral and no further; past that the bank has no lender, and the
     * part stays in its net position, the sheet's net funding line, until the resolution's capital or its book's run-off repays it.
     * WHY: on main the market lent a bank in resolution whatever it asked, 50 more to a bank 126 short in LE1's probe.
     */

    /** True while foreign lenders will add money: a bank with branches that is neither insolvent nor in resolution. */
    public boolean wholesaleMarketOpen() { return branches > 0 && !isInsolvent(); }

    /** What foreign lenders add to the sovereign's term quote for this bank's own credit: none at or over its capital target. */
    public double wholesaleSpread() {
        double weighted = getWeightedBook(), target = capitalTarget();
        if (!(branches > 0) || !(weighted > 0) || !(target > 0)) return 0;
        return WHOLESALE_CAPITAL_SPREAD * Math.min(target, Math.max(0, target - equity() / weighted));
    }

    /** The annual rate new term money costs it this month: the quote and its own spread. */
    public double wholesaleOffer() { return foreignQuote + wholesaleSpread(); }

    /** Refinance the residual abroad; net cash already carries the borrowing, so only its gross pool moves. */
    public void settleForeignFunding(double window) {
        double old = foreignWholesale;
        double target = branches > 0 ? Math.max(0, wholesaleFunding() - Math.max(0, window)) : 0;
        boolean open = wholesaleMarketOpen();
        if (!open && target > old) {
            wholesaleRefused += target - old;
            target = old;
        }
        double maturing = Math.min(Math.max(0, foreignMaturing), old);
        foreignMaturing = 0;
        // The tranches kept at their locked rate; whatever is new or rolled is struck at the month's offer.
        double kept = open ? Math.min(old - maturing, target) : Math.min(old, target);
        double fresh = target - kept;
        if (fresh > 0) foreignFundingRate = kept > 0 ? (kept * foreignFundingRate + fresh * wholesaleOffer()) / target : wholesaleOffer();
        else if (target == 0 && open) foreignFundingRate = wholesaleOffer();
        double moved = target - old;
        foreignWholesaleIn += Math.max(0, moved);
        foreignWholesaleOut += Math.max(0, -moved);
        foreignWholesale = target;
    }

    /** Stocks and flows kept together so loading cannot reconstruct a month's financing. */
    public double[] fundingToSave() {
        return new double[]{foreignWholesale, foreignWholesaleIn, foreignWholesaleOut,
                foreignFundingCost, windowFundingCost, foreignFundingRate, lastForeignShare, foreignQuote, wholesaleRefused};
    }

    /** ...and read back. A save before BFW1 repriced the whole stock at each month's quote, so its saved rate is both the stock's and the quote. */
    public void restoreFunding(double[] saved) {
        foreignWholesale = foreignWholesaleIn = foreignWholesaleOut = 0;
        foreignFundingCost = windowFundingCost = lastForeignShare = 0;
        foreignMaturing = wholesaleRefused = 0;
        foreignFundingRate = foreignQuote = DebtManager.WORLD_BASE_RATE;
        if (saved == null) return;
        if (saved.length > 0) foreignWholesale = Math.max(0, saved[0]);
        if (saved.length > 1) foreignWholesaleIn = Math.max(0, saved[1]);
        if (saved.length > 2) foreignWholesaleOut = Math.max(0, saved[2]);
        if (saved.length > 3) foreignFundingCost = Math.max(0, saved[3]);
        if (saved.length > 4) windowFundingCost = Math.max(0, saved[4]);
        if (saved.length > 5) foreignFundingRate = foreignQuote = Math.max(0, saved[5]);
        if (saved.length > 6) lastForeignShare = Math.max(0, Math.min(1, saved[6]));
        if (saved.length > 7) foreignQuote = Math.max(0, saved[7]);
        if (saved.length > 8) wholesaleRefused = Math.max(0, saved[8]);
    }

    /** Foreign lenders' term quote in local money, including the city's credit spread; the bank's own is added at the settle (wholesaleOffer()). */
    public void setForeignFundingRate(double annual) { foreignQuote = Math.max(0, annual); }

    /**
     * The weighted annual price of its external funding: the collateralised
     * window at policy plus its saved spread and foreign term money at its
     * local-money quote. The bills are kept separately as well.
     */
    public double fundingRate() { return fundingRate; }

    /**
     * Settles the funding for the month: charge for what was borrowed, then
     * borrow what is short or repay what is spare.
     *
     * ORDER MATTERS AND IS DELIBERATE. Interest is charged on the balance the
     * bank owed for the whole month, BEFORE this month's raise, because that is
     * the money it actually had the use of. Charging on the closing balance
     * would bill it for a loan it took out this afternoon.
     *
     * Called once, at the end of the month, after every loan has moved.
     */
    public void fundToCover(double policyAnnual) {
        fundToCover(policyAnnual, 0, getWindowOutstanding());
        // Immediate-payment form for a bank used without a central-bank collection ledger.
        // Game uses the explicit overload and pays only what the central bank actually collects.
        payWindowInterest(getWindowFundingCost());
    }

    /**
     * ...and the advance the window holds past that tranche, which the last settle asked back and the central bank's reserves could
     * not take (CentralBank.getWindowDeferred()): owed all the same, and priced at the window's rate with it (RES3; REV-RES3b) -
     * each dollar once. The part the tranche has grown back into is in the wholesale already: what is priced past it is the
     * deferred balance no more than the window holds (windowHeld, CentralBank.getAdvancesToBank()) above the tranche. WHY (REV-RES3b's
     * fourth look, 2026-11-27): the whole deferred balance was added to the tranche, so 80 deferred that new lending took up again
     * was charged as 160. Nothing is owed past the tranche wherever the reserves took the repayment, and the charge is what it was.
     */
    public void fundToCover(double policyAnnual, double windowDeferred, double windowHeld) {
        windowOwedCost = windowPastDueCost = 0;

        /*
         * WITH NO BRANCHES THERE IS NO BANK, and nothing to charge.
         *
         * The lending in a city with no bank is coming from outside it - from
         * strangers, which is what the eighteen-point premium on every borrower
         * WAS until 0.7.7 (priced since as the window's money) - so there is no
         * institution here paying depositors or rolling paper. Charging one anyway compounded a cost onto an entity that did
         * not exist: measured over 180 months, a bankless city's phantom bank
         * ran up NEGATIVE $48,000 of equity, and because a bank needs capital to
         * lend, that hole then made it impossible for the city ever to found a
         * real one. A trap with no way out, built entirely out of bookkeeping.
         */
        if (branches <= 0 || inResolution) {
            windowFundingCost = 0;
            foreignFundingCost = branches > 0 ? foreignWholesale * foreignFundingRate / 12 : 0;
            fundingCost = foreignFundingCost;
            double wholesaleNow = wholesaleFunding();
            fundingRate = wholesaleNow > 0 ? fundingCost * 12 / wholesaleNow : 0;
            cash -= foreignFundingCost;
            // The existing window standstill remains; foreign creditors retain
            // their interest claim. A bankless city has no institutional bill.
            //
            // NOR THE WINDOW, and that is decided rather than forgotten
            // (0.7.1): the central bank retains its collateralised tranche
            // (CentralBank.settleWindow(), from the month's settle), and
            // charges no window interest while the bank is in
            // resolution. The resolution has just set
            // its equity to zero; a charge on the window's tranche would put
            // it straight back under the next month, and that month's
            // failure would charge it again - the same runaway, with the
            // central bank as the creditor. The advance is a standstill until
            // the bank earns or is given its way out, which is what a lender
            // of last resort does for a bank it has resolved.
            depositRate = 0;
            depositPayoutHeld = false;
            return;
        }

        /*
         * THE MARKET TRANCHE IS PRICED FIRST NOW, because the deposit decision
         * below needs to know what the month already costs before it can work
         * out what it can afford. Neither the wholesale amount nor its rate
         * depends on what savers are paid - wholesaleFunding() is borrowings
         * less the deposit-funded part, and both are fixed by the time this
         * runs - so moving it above the depositors changes no arithmetic.
         */
        // CBK3: the window's actual secured tranche pays policy plus its
        // spread; foreign term funding pays the rate its ladder is locked at (BFW1).
        double policy = Math.max(0, policyAnnual);
        double wholesaleNow = wholesaleFunding();
        double held = Math.max(0, windowHeld), foreign = Math.max(0, foreignWholesale);
        double windowRate = policy + rules.get(BankRules.Dial.WINDOW_SPREAD);
        double activeWindow = Math.min(wholesaleNow, held);
        double owedPast = Math.min(Math.max(0, windowDeferred), Math.max(0, held - activeWindow));
        windowOwedCost = owedPast * windowRate / 12;
        // BWP1: that principal is past due, and OC10 4.2's 500bp over the applicable rate falls on any unpaid repayment amount,
        // principal included (2.1). The increment alone is added here: `held` below already bears each principal dollar's base rate once.
        windowPastDueCost = owedPast * CentralBank.WINDOW_ARREARS_PENALTY / 12;
        // Only the opening unpaid receivable bears the past-due rate; today's new invoice is not charged twice.
        // OC10 4.2 prices unpaid repayment amounts (including interest) at the applicable loan rate plus 500bp.
        windowFundingCost = held * windowRate / 12 + windowPastDueCost
                + getWindowInterestDue() * (windowRate + CentralBank.WINDOW_ARREARS_PENALTY) / 12;
        foreignFundingCost = foreign * foreignFundingRate / 12;
        fundingCost = windowFundingCost + foreignFundingCost;
        double actualExternal = held + foreign;
        fundingRate = actualExternal > 0
                ? (held * windowRate + foreign * foreignFundingRate) / actualExternal : windowRate;

        // ...and the other side of the same position: what is not lent is
        // its reserves, and earns the policy rate at the central bank. Struck
        // here, banked with the funding below, and counted as interest
        // income - which the savers' payout is bounded by (rule 2 below).
        placementIncome = cashReserves() * policy / 12;
        interestEarned += placementIncome;

        /*
         * ...AND THEN THE DEPOSITORS, at the rate the bank chooses - see
         * chooseDepositRate() - and never more than its interest margin can
         * pay.
         *
         * THE RATE REPORTED IS WHAT WAS PAID, over the deposits. It was capped
         * at the lending rate from 0.7.3, because a payout struck as a share
         * of the whole income over a deposit base that had barely opened read
         * as thousands of per cent (7,567% on $5.7k, seed 0's founding). A
         * rate chosen as a share of the policy rate, and never above the
         * window's, is under prime by construction, so the cap had nothing
         * left to do and went with DEPOSIT_PASS_THROUGH.
         */
        double onDeposits = chooseDepositRate(policy);
        depositRate = deposits > 0 ? onDeposits / deposits * 12 : 0;

        /* -------------------------------------------------------------------
           SPLIT THREE WAYS, NOT TWO, AND IT USED TO LOSE MONEY.

           This was `households get their share, SECTORS GET THE REST`, and the
           rest is not the sectors. Deposits come from three places - families,
           the city's own companies, and hot money from abroad - and lumping the
           last two together did two wrong things at once:

             - the foreign depositors' interest was handed to domestic
               businesses. It is money leaving the country, it belongs on the
               income line of the balance of payments beside the bank's
               wholesale funding cost (abroad, as it then was), and instead it
               was an internal transfer
               to whoever happened to be holding cash.

             - and when NOBODY was holding cash, it simply vanished. Game pays
               this out by splitting it across the sectors in proportion to
               what each has in the till; the loop is guarded by
               `if (totalSectorCash > 0)`, so in a month where every sector is
               at or below zero the bank's cash went down and nobody's went up.
               Money destroyed, silently, by a defensive guard.

           Found on 2026-09-07 by MoneyCheck, in a stressed city three months
           into a slump: retail 0.00, real estate 0.00, construction 0.00,
           heavy industry 0.00, mining 0.00, industry -6,881. Every till empty
           or overdrawn, $16.05 paid to nobody, and $30.84 the month after. It
           had been reachable since foreign deposits existed and no run had
           ever been unlucky enough to land on it.

           Now each tranche is charged on its OWN base, so the three add back to
           the total by construction and the "rest" has nowhere to hide. And
           sectorDeposits is the sum of what the sectors are actually IN CREDIT
           for - see Game.refreshBank() - which is the same weighting the payout
           loop uses, so a month with no sector deposits computes no sector
           interest and there is nothing left over to lose.
           ------------------------------------------------------------------- */
        double base = deposits > 0 ? deposits : 0;
        depositInterestToHouseholds = base > 0 ? onDeposits * householdDeposits / base : 0;
        depositInterestToSectors    = base > 0 ? onDeposits * sectorDeposits    / base : 0;
        depositInterestToForeign    = onDeposits - depositInterestToHouseholds
                                                 - depositInterestToSectors;
        cash -= onDeposits;

        // Foreign interest is paid abroad. Game settles the accrued window
        // bill against actual reserves, with any unpaid part still a payable.
        cash -= foreignFundingCost;
        cash += placementIncome;
    }

    /* =====================================================================
       WHAT TO PAY SAVERS: A DECISION, NOT A CONSTANT.

       Jerus, 2026-09-23: "the bank chooses, but it can pass on less or more
       if it wants." Two rules, in the order they bind.

       1. THE RATE IS A SHARE OF THE POLICY RATE, AND THE SHARE IS WHAT THE
          BANK'S FUNDING SAYS A DEPOSIT IS WORTH. A bank flush with reserves
          only earns the policy rate at the central bank on its next deposit,
          less the cost of keeping the account, so it passes on little
          (DEPOSIT_SHARE_FLUSH); a bank borrowing at the window saves the
          window's rate on every deposit it can find, so it passes on nearly
          all of it (DEPOSIT_SHARE_AT_WINDOW); in between, by how much of what
          its branches gathered it has lent (fundingPosition()). Never below
          zero, never above the window's rate, and moved DEPOSIT_RATE_SPEED of
          the way there a month, because depositors do not see a new rate
          every month. Over a cycle real banks pass on about 0.4 of a policy
          move (the "deposit beta", NY Fed); what this one averages is
          measured, not forced.

       2. NEVER PAST NET ZERO, AND NEVER MORE THAN THE SAVERS' SHARE OF WHAT
          IT EARNED - Jerus, 2026-09-09: "the bank will not give out more than
          it needs to stay net 0". The payout is bounded twice:
            - by the margin LESS THE RUNNING COSTS: interest earned, less what
              it paid the window, less the month's payroll and upkeep. "Net 0"
              is the bank's net, and its staff and buildings are in it;
            - by depositShare() OF THE MARGIN. The city's savings are counted
              as deposits without being held as this bank's cash (the
              header's one stated fudge), so a rate on all of them is paid on
              money the bank earns nothing on. When what it did earn cannot
              pay the rate rule 1 chose, the savers get the same share of
              what it earned that rule 1 gives them of the policy rate, and
              the bank keeps the rest - the shape DEPOSIT_PASS_THROUGH had
              (45% of the income), with the share its funding sets.
          Without a bound at the margin at all, a flat payout went on while a
          bank's margin was being eaten, and measured over 4,002 months that
          took the city into a housing famine - a bank that cannot hold
          capital cannot lend. Both bounds as they stand came from the gate's
          stress run (2026-09-23): with the margin alone as the bound, a
          one-branch bank on $405M of deposits and a $9M book at a held 10%
          dial paid its savers every dollar it earned in 3,796 of 4,000 months
          and lost its payroll every one of them, and the eight held-10% seeds
          failed the bank 184 times against 0.7.6's 78. isDepositPayoutHeld()
          says when either bound held.

       THE BID FOR HOT MONEY IS GONE (0.7.7). Rule 3 was "and higher, if the
       money is worth buying": a forecast off CapitalFlows of what a better
       rate would draw in, bid only when the bank was in profit, lent out and
       short of deposits rather than capital. Its own counter asked for it to
       be taken out if it never fired, and BankCheck's note recorded a
       600-month probe firing it zero times - the bank is almost always
       either capital-bound or under-lent. Rule 1 is its successor: a bank
       short of money pays more for it, every month, not only when a grid
       search finds a profit.
       ===================================================================== */

    /** The share of the policy rate a bank flush with reserves passes to its savers: about a third, because its next deposit only earns the policy rate at the central bank less the cost of the account - set so that this bank, which is flush nearly all its life, averages near the ~0.4 of a policy move real banks pass on over a cycle (NY Fed). A quarter was measured first: it averaged 0.28 on seed 0, and the savers' weaker answer to the dial let one inflation run to a 14% dial. */
    public static final double DEPOSIT_SHARE_FLUSH = .35;

    /** ...and the share a bank funding at the window passes on: nine-tenths, because every deposit it finds saves it the window's rate, so it pays close to the policy rate for one - the way banks short of funding bid for it with online and term deposits. */
    public static final double DEPOSIT_SHARE_AT_WINDOW = .90;

    /** How far from last month's rate toward the one its funding asks for the bank moves in a month: a sixth, so most of a move reaches savers inside a year and none of it in a single step. */
    public static final double DEPOSIT_RATE_SPEED = 1.0 / 6;

    /**
     * How the bank is funded, 0 to 1: 0 while it holds reserves (its cash is
     * positive), 1 once it is borrowing at the window, and in between the
     * share of what its branches gathered that it has lent out. What the
     * deposit share is read from; 1 with no branch or a failed bank.
     */
    public double fundingPosition() {
        if (branches <= 0 || inResolution) return 1;
        double owed = borrowings();
        if (owed <= 0) return 0;
        double gathered = usableDeposits();
        return gathered > 0 ? Math.min(1, owed / gathered) : 1;
    }

    /** The share of the policy rate the bank's funding asks it to pass on: between DEPOSIT_SHARE_FLUSH and DEPOSIT_SHARE_AT_WINDOW, by fundingPosition(). */
    public double depositShare() {
        return DEPOSIT_SHARE_FLUSH
                + (DEPOSIT_SHARE_AT_WINDOW - DEPOSIT_SHARE_FLUSH) * fundingPosition();
    }

    /** The rate the bank chose this month, before rule 2 asked whether its margin could pay it. A flow, not saved. */
    private double chosenDepositRate;
    public double getChosenDepositRate() { return chosenDepositRate; }

    /**
     * The month's deposit interest, in money. Sets the rate chosen and whether
     * rule 2 held it.
     *
     * FROM LAST MONTH'S RATE, the one the savers were paid: depositRate is
     * what fundToCover() reported a month ago (setDepositRate() on the load
     * path), so a reload moves from the same place the live city does.
     *
     * @return what to pay savers this month, already capped at net zero
     */
    private double chooseDepositRate(double policyAnnual) {
        depositPayoutHeld = false;

        /* ---- rule 1: the rate its funding asks for, moved toward a sixth at a time ---- */
        chosenDepositRate = depositRateAt(policyAnnual);
        if (deposits <= 0) return 0;

        /* ---- rule 2: never past net zero, and never more than the savers' share of the margin ---- */
        double wanted = chosenDepositRate * deposits / 12;
        double margin = Math.max(0, Math.max(0, interestEarned) - fundingCost);
        double ceilingCash = Math.max(0, Math.min(depositShare() * margin,
                                                  margin - payroll - upkeep));
        if (wanted > ceilingCash) {
            depositPayoutHeld = true;
            monthsPayoutHeld++;
            return ceilingCash;
        }
        return wanted;
    }

    /**
     * RULE 1 ON ITS OWN, at a policy rate of the caller's (0.7.36): the rate
     * the bank would choose for its savers next month - the rate its funding
     * asks for (depositShare() of the dial, under the window's), moved a
     * sixth of the way from what it paid last. Pure; chooseDepositRate()
     * strikes the month's choice with it, so the Policy tab's "savers, next
     * month" at any dial is the month's own rule (it showed the share times
     * the dial, a jump at an unchanged dial: the Policy spec's B12). Rule 2,
     * the margin's cap, is the month's and is not here.
     */
    public double depositRateAt(double policyAnnual) {
        double policy = Math.max(0, policyAnnual);
        double window = policy + windowSpread();
        double target = Math.max(0, Math.min(window, depositShare() * policy));
        double moved = depositRate + (target - depositRate) * DEPOSIT_RATE_SPEED;
        return Math.max(0, Math.min(window, moved));
    }

    /* HOW OFTEN RULE 2 HELD THE SAVERS UNDER THE CHOSEN RATE - counted for the run, not saved, for the reason the bid-up's counter was: a rule that never binds looks exactly like one that does not exist. */
    private int monthsPayoutHeld;
    public int getMonthsPayoutHeld() { return monthsPayoutHeld; }

    /** What the window charged this month, paid to the central bank. */
    public double getFundingCost() { return fundingCost; }
    /** ...of which on the advance the last settle left owed past the tranche, the central bank's reserves short of its repayment. */
    public double getWindowOwedCost() { return windowOwedCost; }
    /** The month's past-due increment on that principal, OC10 4.2's 500bp, billed with the window's interest (BWP1). */
    public double getWindowPastDueCost() { return windowPastDueCost; }
    /** What its reserves earned at the central bank this month, at the policy rate. See placementIncome. */
    public double getPlacementIncome() { return placementIncome; }

    /* =========================== THE THREE STATEMENTS ===========================
     *
     * Jerus: "can you make the bank have financial statements?" - which is a
     * fair question to ask of the one participant in this economy that is
     * ENTIRELY a balance sheet. Every other sector is a business that happens to
     * borrow; this is a business whose product IS the borrowing.
     *
     * ASSETS = LIABILITIES + EQUITY, and it is an identity here rather than a
     * presentation: equity() is the residual, and the harness asserts that it
     * moves by exactly the month's net income and by nothing else. A plug that
     * nobody checks is how a set of books lies.
     *
     * WHERE THE DEPOSITS ARE. They are NOT a liability on this balance sheet,
     * and that is the one deliberate departure from how a real bank's books
     * look. The families' savings and the sectors' cash are counted as deposits
     * for the lending capacity without being HELD as the bank's cash - the
     * sectors' cash is already its own pool in MoneyAudit, and putting it here
     * too would count the same dollar twice. So it appears as a memorandum
     * figure, which is what it honestly is: a measure of how much the city has
     * to lend against, not money this bank is sitting on.
     */

    /** Cash it is actually sitting on. Zero while it is net borrowed. */
    public double cashReserves() { return Math.max(0, cash); }

    /**
     * Total assets: the loan book net of what it has set aside against it
     * (netLoans(), since 0.7.8), whatever cash it has not lent, and what the
     * desk holds.
     */
    public double totalAssets() { return cashReserves() + netLoans() + Math.max(0, securities); }

    /** The loans as the balance sheet carries them (0.7.8): what is owed, less the allowance for what will not come back. */
    public double netLoans() { return getBook() - getAllowance(); }

    /** ...and a desk that is short owes the shares: a liability at the mark. */
    public double shortSecurities() { return Math.max(0, -securities); }

    /**
     * What the bank owes: what it borrowed to fund its book (past its
     * deposits, at the central bank's window since 0.7.0), and the hot money.
     *
     * WHY FOREIGN DEPOSITS ARE HERE AND HOUSEHOLD ONES ARE NOT, which looks
     * inconsistent and is the opposite:
     *
     * A family's savings are already counted, in the household pool. They are
     * the city's own money sitting in an account, and refresh() reads them as a
     * capacity input without ever moving them onto this balance sheet - putting
     * them here as both an asset and a liability would count the same dollars
     * twice.
     *
     * Hot money is different in exactly the way that matters. It is money that
     * was not in the city at all until it arrived, so the cash is genuinely new
     * here - and it is owed to somebody who can ask for it back on no notice.
     * An asset with no matching liability is equity, and without this line the
     * bank's capital rose every time a foreign fund wired it money. Caught by
     * BankCheck's "equity moves by net income and capital and nothing else",
     * which is the third distinct bug that assertion has found.
     *
     * AND THE DISCOUNT IT HAS NOT YET EARNED (0.7.1), against the book: the
     * city's paper is on the book at face, and what the bank paid under face
     * is interest it earns over the paper's life, not the day it settles.
     */
    public double totalLiabilities() {
        return borrowings() + Math.max(0, foreignDeposits) + shortSecurities() + unearnedDiscount + getWindowInterestDue();
    }

    /**
     * The residual - and, once the two above are written out, simply the book
     * plus the cash position. A bank that has lent exactly what it borrowed owns
     * nothing; everything it earns accumulates here.
     *
     * The harness asserts this moves by exactly the month's net income, which is
     * how a restructure that forgot to bill the bank was found.
     */
    public double equity() { return totalAssets() - totalLiabilities(); }

    /** Equity as it stood at the top of the month. */
    public double getOpeningEquity() { return openingEquity; }

    /* ---- the income statement, in the order a bank's actually runs ---- */

    /** What every borrower paid it this month. */
    public double interestIncome()  { return interestEarned; }

    /** ...less what it paid savers and what it paid the window. */
    public double netInterestIncome() {
        return interestEarned - depositInterest() - fundingCost - passedInterest;
    }

    /** ...plus its fees, since 0.7.7: the accounts, and the loans written. See FEES. */
    public double feeIncome() { return accountFees + loanFeesPaid + loanFeesOwed + underwritingFees + servicingFees; }

    /**
     * ...less the provision for the loans that will not come back (0.7.8):
     * what the allowance rose by, and whatever the month wrote off that it
     * had not already set aside - provisions(). It was the month's
     * write-offs until 0.7.8, which is the same money over a cycle and at a
     * different time: the loss is recognised as the borrower weakens, not
     * the month it is written down.
     */
    public double afterLosses()     { return netInterestIncome() + feeIncome() - provisions(); }

    /** ...less the tellers and the lights. */
    public double operatingExpenses() { return payroll + upkeep; }

    /** ...plus what the desk made or lost. */
    public double afterTrading()    { return afterLosses() + tradingIncome + paperGains + bondGains + packageGains; }

    /** What it made before the city took its share. */
    public double profitBeforeTax() { return afterTrading() - operatingExpenses(); }

    /* --------------------------------- tax --------------------------------- */

    /*
     * Jerus: "quick question banks are taxed right?"
     *
     * Half of it was. Its STAFF have always been taxed - the wage tax is struck
     * from the city's staffed wage bill on the population side, so moving the
     * tellers onto the bank's own books changed nothing there. Its PROFITS were
     * not, by anybody: the bank's income statement lives in this class and
     * EconomyManager.getTaxIncome() had never heard of it. The one business in
     * the city with a full set of financial statements was the one paying no
     * profit tax at all.
     *
     * CHARGED IN ARREARS, on last month's profit, and that is an ordering
     * constraint rather than a flourish. The city's tax is struck inside
     * finalUpdateEconomy(), and the bank does not settle its month until after
     * that - it cannot, because its interest income is read off statements
     * finalUpdateEconomy() is in the middle of producing. So this month's profit
     * simply is not known when this month's tax is collected.
     *
     * Paying on the prior period is what companies actually do, it keeps the
     * money in ONE channel (the bank's pool to the city's, in a single tick,
     * cancelling in the audit), and it needs no eleventh pool to hold tax in
     * transit. The alternative - collecting mid-month on a figure that does not
     * exist yet - is how this codebase produces money from nowhere.
     */

    private double taxPaid;
    private double profitLastMonth;

    /**
     * Profit the tax is charged on: the month that has just finished - and,
     * since 0.7.7, what the month before it earned after its own close
     * (getCarriedLate(); see PROFIT THAT LANDS AFTER THE CLOSE).
     *
     * A CARRIED FIGURE, set once at the end of the month by closeMonth() and
     * written into the save. The first version derived it at the top of the next
     * month from the flow fields, which still held the old month's numbers on
     * the live path and held zero on the load path - so a reloaded city quietly
     * collected no bank tax, and SaveFileCheck caught the two cities' next-month
     * income $19 apart. A flow cannot be reconstructed from the state a month
     * ended in; this is the ninth time that has been true in this codebase.
     */
    public double getProfitLastMonth() { return profitLastMonth; }

    /** Called at the end of the month, once the profit is final. */
    public void closeMonth() {
        /*
         * STRUCK HERE, ONCE, AND THEN CARRIED - which is not a flourish, it is
         * the only way the same number survives a save.
         *
         * The first version had Game ask the bank for this in the middle of the
         * month, off whatever the balance sheet happened to look like at that
         * moment. The live path asks during nextMonth(); the load path asks
         * after every pool is back. Those are different moments, so they gave
         * different answers, and a city reloaded from its own autosave quoted
         * 1.35% for a loan it had quoted 1.33% for a second earlier. BankCheck
         * caught it on the first run - the assertion is "...and so does what
         * the bank is charging for money", and it exists for exactly this.
         *
         * A price that was quoted is not a figure that can be recomputed. This
         * is the month's, final, and it is what next month prices off - the
         * same one-month lag a real bank's funding curve has.
         */
        lastCostOfFunds = blendedCostOfFunds();
        /*
         * ...AND WHAT LANDED AFTER LAST MONTH'S CLOSE (0.7.7). The desk's
         * re-mark, the dividends on what it holds and the paper it buys from
         * the households all move this bank's equity AFTER this line - the
         * owners are paid and the shares trade below it in the month
         * (Game.nextMonth()) - so they were never taxed and never paid out:
         * startMonth() cleared them. They are carried into the next month's
         * taxed profit instead, which keeps the month's order and moves no
         * cash, so MoneyAudit is untouched; the month's own statement still
         * shows them where they happened.
         */
        struckProfit = profitBeforeTax();
        profitLastMonth = struckProfit + carriedLate;
        closedThisMonth = true;
        lastPayroll  = payroll;
        lastUpkeep   = upkeep;
        lastInterest = interestEarned;
        lastBook     = getBook();
        lastKept     = netInterestIncome() + feeIncome();
        // A month the fees did not cover its branches past the first, on this
        // month's figures (0.7.19; the book not keeping their staff until
        // then): a count for the Bank tab, carried in the save. The rule
        // itself does not wait on it - branchesToClose().
        uncoveredMonths = branches <= 1 || accountFees >= payroll + upkeep ? 0 : uncoveredMonths + 1;
        // ...and what the charter was exempt from (revised 0.7.19): the month's
        // operating cost, which the charter's left out, and what a later
        // branch carried - the cost the branch rule reads next month
        // (laterBranchCost()). A month paid the three-part way left nobody out.
        lastOperating      = charterExempt ? operatingCost : 0;
        lastUpkeepPerLater = charterExempt ? upkeepPerLater : 0;
        // The year of losses the capital target is sized on (0.7.8), before
        // the prices, whose capital charge reads the target.
        recordLosses();
        strikePrices();
    }

    /*
     * PROFIT THAT LANDS AFTER THE CLOSE (0.7.7). struckProfit is the month's
     * profit as closeMonth() found it; carriedLate is what the month before
     * earned after its own close, taken into this month's taxed profit.
     * restoredLate is the save's copy of lateProfit(), for the first
     * startMonth() after a load.
     */
    private double struckProfit, carriedLate, restoredLate;
    private boolean closedThisMonth;

    /** What this month earned after its close: the part of its profit next month's tax and dividend will carry. Zero before the close. */
    public double lateProfit() {
        return closedThisMonth ? profitBeforeTax() - struckProfit : restoredLate;
    }

    /** What last month earned after its close, inside getProfitLastMonth(). */
    public double getCarriedLate() { return carriedLate; }

    /** The load path: what the saved month earned after its close. */
    public void restoreLateProfit(double value) {
        restoredLate = Double.isFinite(value) ? value : 0;
        closedThisMonth = false;
    }

    /* ---------------------- LAST MONTH, KEPT ON PURPOSE ----------------------
     *
     * startMonth() zeroes every flow above, and the investment advisor asks its
     * questions BETWEEN the two - after the month has opened and before anything
     * has moved through it. So a branch decision reading `payroll` or
     * `interestEarned` reads zero, every time, in every month.
     *
     * That is the standing rule of this codebase turned on its own author: a
     * flow cannot be read from the state a month STARTED in either. The first
     * two versions of branchWouldPayForItself() were written against the live
     * fields and were silently inert - four thousand months of a playtest came
     * back byte-identical twice, which is what a test that never fires looks
     * like.
     *
     * These four are last month's, struck when the month closed and therefore
     * final. Carried in the save for the same reason profitLastMonth is: the
     * advisor's answer would otherwise differ between a live city and a
     * reloaded one for a month.
     * ------------------------------------------------------------------------ */
    private double lastPayroll, lastUpkeep, lastInterest, lastBook;

    /** Last month's operating cost and what one later branch carried of it (revised 0.7.19): see laterBranchCost(). */
    private double lastOperating, lastUpkeepPerLater;

    /** Last month's interest margin and fees - what its book KEPT, which the branch test asked of a counter from 0.7.7 to 0.7.18; still struck and saved, and read by no rule since. */
    private double lastKept;

    public double[] lastMonthToSave() {
        return new double[]{ lastPayroll, lastUpkeep, lastInterest, lastBook,
                             fundingRate, lastCostOfFunds,
                             // ...and 0.7.7's: what the book kept, and the
                             // two struck parts of every loan's price.
                             lastKept, lastWindowShare, lastRunningCost,
                             // ...and round 2 of 0.7.11's: how long the book
                             // has not kept its branches' staff (since 0.7.19,
                             // how long the fees have not covered them).
                             uncoveredMonths,
                             // ...and 0.7.19's (revised): what the charter was
                             // exempt from last month, and what a later branch
                             // carried - the cost the branch rule reads.
                             lastOperating, lastUpkeepPerLater };
    }

    /*
     * ...AND THE TWO PRICES THE MONTH CLOSED AT, added 2026-09-13 with the
     * cost-of-funds floor.
     *
     * Every rate in the city was then floored on marginalCostOfFunds() - the
     * city's own paper still is, since 0.7.7 - so a save that did not carry
     * it reloaded into a bank whose money was free. The
     * funding rate goes with it because the Bank tab prints it and a reloaded
     * screen should not read zero.
     *
     * CARRIED RATHER THAN DERIVED, which is the opposite of what the premium
     * beside it did (until 0.7.7), and the reason is a circle. fundToCover() strikes
     * fundingRate FROM the city's rate; the city's rate is now floored on
     * fundingRate. In the live path a month separates the two and there is no
     * circle - this month's rate is priced off last month's funding. On a load
     * there is no last month to read, so re-deriving it would need the rate it
     * is an input to. It is a price that was quoted, not a figure that can be
     * recomputed, and it belongs in the save for the same reason lastPayroll
     * does.
     *
     * An older save simply has no fifth element: the bank loads with free money
     * for one month and corrects itself at the first closeMonth().
     */
    public void restoreLastMonth(double[] state) {
        if (state == null || state.length < 4) return;
        lastPayroll  = state[0];
        lastUpkeep   = state[1];
        lastInterest = state[2];
        lastBook     = state[3];
        if (state.length < 6) return;
        fundingRate     = state[4];
        lastCostOfFunds = state[5];
        // A save from before 0.7.7 has none of these: the book is taken to
        // have kept its interest, and the parts are this bank's defaults
        // until its first close strikes them.
        lastKept = state.length < 9 ? lastInterest : state[6];
        if (state.length < 9) return;
        lastWindowShare = state[7];
        lastRunningCost = state[8];
        // A save from before round 2 of 0.7.11 starts the count again. (Its
        // bank waited the fuse out from the load until 0.7.19; the count is
        // the Bank tab's since, and the rule does not wait on it.)
        uncoveredMonths = state.length < 10 ? 0 : (int) state[9];
        // A save from before the charter's exemption: its last month paid no
        // operating cost anywhere, which is the month the rule reads.
        lastOperating      = state.length < 12 ? 0 : state[10];
        lastUpkeepPerLater = state.length < 12 ? 0 : state[11];
    }

    /** Restored from the save, so next month taxes the right figure. */
    public void setProfitLastMonth(double value) { this.profitLastMonth = value; }

    /**
     * What savers were paid in the month this save was taken in.
     *
     * A FLOW struck inside fundToCover(), which only a month tick runs - so a
     * reloaded city read 0.00% for savers beside a live policy rate of 5.16% on
     * the Policies landing, and the Bank tab said the same thing in its own
     * words. Carried rather than re-derived because re-deriving it means
     * re-reading the deposit book, and the deposit book is every sector's till
     * as it stands NOW rather than as it stood when the rate was set.
     */
    public void setDepositRate(double rate) { this.depositRate = Math.max(0, rate); }

    /** What the city took this month. */
    public double getTaxPaid() { return taxPaid; }

    /**
     * Hands the city its share of last month's profit.
     *
     * Only on a PROFIT - there is no refund for a bad month, which is how every
     * other sector in this game is treated. A loss-making bank simply pays
     * nothing, which also means tax can never be the thing that pushes one into
     * failure: what is left after paying is always a fraction of something
     * positive.
     *
     * @return what was taken, for the treasury to receive in the same tick
     */
    public double chargeTax(double annualProfitRate) {
        taxPaid = taxOn(profitLastMonth, annualProfitRate);
        cash -= taxPaid;
        return taxPaid;
    }

    /** The city's share of a month's profit at this rate: nothing on a loss. One definition, for the bill and for the dividend. */
    private static double taxOn(double profit, double profitTaxRate) {
        return Math.max(0, profit) * Math.max(0, profitTaxRate);
    }

    /**
     * What chargeTax() would take at the top of next month at this rate
     * (0.7.36): the profit the month just closed on, taxed at it. In arrears
     * by design (Game.nextMonth()), so this is NEXT month's bill, not the one
     * getTaxPaid() reports; the Policy tab's Profit page previews the bank's
     * line with it at the staged rate. Pure.
     */
    public double taxAt(double annualProfitRate) {
        return taxOn(profitLastMonth, annualProfitRate);
    }

    /**
     * Last month's profit AFTER the tax it will be charged at this rate: what
     * the owners are paid a share of (Game.payDividends()) and what the
     * register records (Equity.recordMonth()), as every sector's own net
     * income is. Until 0.7.7 both were handed the profit before tax.
     */
    public double getProfitAfterTaxLastMonth(double profitTaxRate) {
        return profitLastMonth - taxOn(profitLastMonth, profitTaxRate);
    }

    /* =====================================================================
       THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8)

       Jerus: "lets make banks realistic, and remember, its a business, it
       wants to make money" - and of its capital, "the bank chooses". 0.7.7
       made it price like one. It still did not behave like one with what it
       earned: it set nothing aside for losses, so a sector's write-down hit
       its equity the month it happened; it paid 40% of every positive month
       (Equity.PAYOUT), capped at whatever cash it held that month, and kept
       the rest - seed 0 of the 0.7.7 playtest ended with $23.7bn of equity
       against a $3.2bn book, 877% where 8% is required, and a return on its
       equity under one per cent; and its lending did not tighten as its
       capital ran down, it stopped dead when it failed. Four rules now, each
       one a banker would recognise, and the regulator's minimum,
       capitalMinimum(), is the only number in them that is the city's:

         THE ALLOWANCE (simplified IFRS 9). Every book it lends from - each
         sector's business debt, and the families' - holds an allowance: a
         sound book its year's expected loss ("stage 1"); a book whose
         borrower is in trouble its lifetime loss ("stage 2"). For a sector
         both are read off the curve its firms default on
         (BusinessDebtManager.defaultProbability(), since 0.7.8 - one PD, two
         uses): a year of it, never under BASE_LOSS_RATE, and the loan's whole
         term of it on the share of its firms past the watch line, staged
         firm by firm (stageTwoShare()). For the families a year's
         BASE_LOSS_RATE, and past their watch line their debt scaled by how
         close they are to discharge. A write-off is drawn
         against the allowance first. The PROVISION on the income statement
         is what the allowance rose by plus whatever was written off that it
         had not set aside: over a cycle the same money as the write-offs,
         recognised as the borrower weakens rather than the month it is
         written down - which is why the old rule was abandoned after 2008.
         The city's paper and the carry book carry none: the city is the
         sovereign, and a carry borrower never defaults, by Jerus's call.

         THE TARGET, the bank's own: the minimum plus a buffer that would
         take the worst year of provisions it has lived through and still
         leave it at the minimum - never less than the Basel conservation
         buffer, and never more than the whole Basel buffer stack
         (MAX_BUFFER, which says what went wrong without it). A young bank
         holds the standard buffer; one that has been through a crisis holds
         more. The TOP of its band is the target plus a management cushion.

         WHAT IT DOES WITH ITS PROFIT. Under its target it keeps all of it.
         Inside its band it pays PAYOUT_IN_BAND of its profit after tax, never
         so much that it would fall under the target. Over the top it also
         returns the excess, a twelfth of it a month. Its desk buys its own
         shares back while it is at or over its target, never past what it
         holds over it (buybackRoom()), and issues new ones only while it is
         under it (buysBackOwnShares(), issuesOwnShares()); those trades are
         capital, not income. Its desk holds other companies' shares only on
         the capital it has over its target (deskCanCarry()).
         Not capped at
         its cash since 0.7.8: a bank's dividend is bounded by its capital,
         and one whose book is funded by deposits pays from them like any
         other bank.

         WHAT IT LENDS. At or over its target, as it always has. Under the
         minimum, only what keeps its existing borrowers going - a business's
         working-capital line (the cover of a short month up to the ceiling,
         its interest reserve, the refinancing of what matures: since 0.7.12
         round 5 not rationed at all - BusinessDebtManager, CREDIT LINES STAY
         OPEN), a family's month of interest. In between, a borrower's debt
         may grow at most lendingGrowthLimit() a month through new lending - a
         building, a new mortgage - from nothing at the minimum to no limit
         at the target. Existing loans run on at their rates. Game reads it
         once, at the top of the month, and hands it to the desks that lend:
         BusinessDebtManager.setCapitalRule(), HouseholdBalance
         .setCapitalRule(), and the carry trade through headroom().

       TWO MINIMUMS SINCE ROUND 2 OF 0.7.11. capitalMinimum() is no longer the
       only number in them that is the city's: leverageMinimum() asks for
       equity against everything the bank has lent, whatever it weighs.
       Every minimum and target above is the larger of the risk-based one
       and the leverage one (minimumEquity(), targetEquity(); the leverage
       ratio, below), and the lending that tightens between them reads the
       measure that binds.
       ===================================================================== */

    /* ---------------------------- the allowance ---------------------------- */

    /** Risk-staging reference at the original 90% business loan/assets ceiling. The player's new-credit ceiling does not itself change an existing borrower's risk. Since 0.7.8's staging reads each FIRM, a sector at this reference has half its book in stage 2 (stageTwoShare()), and past it most (getStage()). */
    public static final double SECTOR_WATCH_LEVERAGE = BusinessDebtManager.MAX_LOAN_TO_ASSETS;


    /** The key the families' book is saved and shown under, beside the sectors' names. */
    public static final String HOUSEHOLD_BOOK = "Households";

    /** What the BACKSTOP would cost the bank on a business owing this against these assets (BusinessDebtManager.restructure()): everything owed past BusinessDebtManager.RESTRUCTURE_TARGET of its assets - all of it, for a sector with nothing left, which is the only one the backstop takes since 0.7.8. The allowance holds it for such a sector. */
    public static double lossIfDefaulted(double principal, double assets) {
        return Math.max(0, principal - Math.max(0, assets) * BusinessDebtManager.RESTRUCTURE_TARGET);
    }

    /** A business borrower in trouble: owing past SECTOR_WATCH_LEVERAGE of its assets, or anything at all against none. */
    public static boolean sectorWatched(double principal, double assets) {
        if (!(principal > 0)) return false;
        return assets <= 0 || principal > assets * SECTOR_WATCH_LEVERAGE;
    }

    /**
     * The share of a sector's firms, by what they owe, past the watch line:
     * the curve's spread of fortunes (BusinessDebtManager.ASSET_VOLATILITY)
     * read at SECTOR_WATCH_LEVERAGE instead of the default point,
     * N(ln(L / SECTOR_WATCH_LEVERAGE) / ASSET_VOLATILITY) - half at the watch
     * line itself, 90% at 1.24, all of it against no assets at all. The share
     * of the sector's book in stage 2 (0.7.8).
     */
    public static double stageTwoShare(double principal, double assets) {
        if (!(principal > 0)) return 0;
        if (!(assets > 0)) return 1;
        return BusinessDebtManager.normalCdf(Math.log(principal / assets / SECTOR_WATCH_LEVERAGE)
                / BusinessDebtManager.ASSET_VOLATILITY);
    }

    /**
     * The allowance a business's book holds, read off the curve its firms
     * default on (0.7.8) - the same PD(L) that writes the month's slice off
     * (BusinessDebtManager.defaultProbability()), so the allowance is what
     * the slices will cost - AND STAGED FIRM BY FIRM, as IFRS 9 stages loans
     * one by one (Jerus, 2026-09-23: "Smooth the loss reserve"):
     *
     *   EL12   = max(BASE_LOSS_RATE, LGD x PD(L, 12 months)),
     *            a year's expected loss, never less than prime is priced for;
     *   ELlife = max(EL12, LGD x PD(L, LOAN_TERM_MONTHS)),
     *            the lifetime expected loss over a loan's term;
     *
     * at a loan's loss given default, BusinessDebtManager
     * .LOAN_LOSS_GIVEN_DEFAULT, since 0.7.12 round 2 (the uniform 60% before;
     * RECOVERIES BY INSTRUMENT);
     *   s2     = stageTwoShare(): the share of its firms past the watch line;
     *
     *   allowance = principal x ((1 - s2) x EL12 + s2 x ELlife)
     *
     * and a sector with nothing left, which the backstop writes off whole:
     * lossIfDefaulted(), all of it.
     *
     * CONTINUOUS IN LEVERAGE. The first cut of the curve (0.7.8, round 1)
     * moved the whole sector to stage 2 the month it passed the watch line,
     * and its lifetime loss landed in one month's provision: 58 of the
     * default run's 84 failures were that month, on a borrower that was a
     * median 62% of the book. Before the curve - 0.7.8 as first built -
     * stage 2 was lossIfDefaulted() scaled from nothing at the watch line to
     * all of it at INSOLVENCY_TRIGGER, where the whole sector was written
     * down at once.
     */
    public static double sectorAllowance(double principal, double assets) {
        return sectorAllowance(principal, principal, assets);
    }

    /**
     * ...ON WHAT IT OWES NOW, READ AT ITS QUARTER (0.7.8): the curve read at
     * principal over assets - the averages of its last quarter's readings
     * (BusinessDebtManager.quarterPrincipal(), quarterAssets()) - and the
     * loss struck on what the sector owes this month, owed: the rate is the
     * borrower's standing over the quarter, the debt is today's. For a
     * sector with nothing left, lossIfDefaulted() on the quarter, in the same
     * proportion. The two-argument form when the two debts are the same.
     */
    public static double sectorAllowance(double owed, double principal, double assets) {
        return sectorAllowance(owed, principal, assets, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT);
    }

    /**
     * ...AT A LOSS GIVEN DEFAULT OF ITS OWN (0.7.12): a loan's for what the
     * sector owes the bank, a bond's for the sector's bonds it holds
     * (BusinessDebtManager, RECOVERIES BY INSTRUMENT, since round 2; round 1
     * read the two sides of absolute priority) - the same a bondholder values
     * the bond on, so the allowance and the bond's price cannot disagree about
     * what each loses. A sector with nothing left loses everything on either,
     * as the backstop writes it.
     */
    public static double sectorAllowance(double owed, double principal, double assets, double lossGivenDefault) {
        if (!(owed > 0)) return 0;
        if (!(principal > 0)) principal = owed;
        if (!(assets > 0)) return lossIfDefaulted(principal, assets) * (owed / principal);
        double leverage = principal / assets;
        double lgd = Math.max(0, lossGivenDefault);
        double year = Math.max(floorAt(lgd), lgd * BusinessDebtManager.defaultProbability(
                leverage, BusinessDebtManager.DEFAULT_HORIZON_MONTHS));
        double lifetime = Math.max(year, lgd * BusinessDebtManager.defaultProbability(
                leverage, BusinessDebtManager.LOAN_TERM_MONTHS));
        double s2 = stageTwoShare(principal, assets);
        return owed * ((1 - s2) * year + s2 * lifetime);
    }

    /**
     * THE FLOOR IS THE SOUND BOOK'S LOSS, at this loss given default (0.7.12):
     * BASE_LOSS_RATE is a sound LOAN's loss, so at a loan's loss given
     * default it is BASE_LOSS_RATE, and a dollar that loses more when it
     * defaults - a bond, since round 2 - is floored at its multiple of it:
     * the same default rate, BondMarket.DEFAULT_RATE_FLOOR, at its own loss.
     */
    private static double floorAt(double lgd) {
        return BASE_LOSS_RATE * (Math.max(0, lgd) / BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT);
    }

    /** Each sector's allowance by name, what each held when the month opened, and what each was written off by this month. */
    private final java.util.Map<String, Double> sectorAllowance = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Double> openingSectorAllowance = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Double> writtenOffBySector = new java.util.LinkedHashMap<>();
    /** The sectors whose books are in stage 2, as the last provide() found them. */
    private final java.util.Set<String> sectorsWatched = new java.util.LinkedHashSet<>();
    /** ...and the share of each sector's book in stage 2, firm by firm (0.7.8). */
    private final java.util.Map<String, Double> stageTwoShares = new java.util.LinkedHashMap<>();

    /** The families' allowance, the same three, and how much of their debt is in cells in trouble. */
    private double householdAllowance, openingHouseholdAllowance, householdWrittenOff, householdWatchedDebt;

    /** The whole allowance as the month opened, and how much of the month's write-offs it covered. */
    private double openingAllowance, allowanceUsed;

    /**
     * THE MONTH'S PROVISION: sets every book's allowance from its borrowers
     * as they stand now, and draws the month's write-offs against what each
     * book held when the month opened. Called once a month by Game, after
     * the refresh that has taken every loan and write-off of the month onto
     * the books - never on the load path, which restores what was struck.
     *
     * @param sectors     each sector's name to {what it owed over its last
     *                    quarter, what it owned over it, what it owes now} -
     *                    BusinessDebtManager.quarterPrincipal(),
     *                    quarterAssets() and getPrincipal(): the allowance
     *                    and the stage read the quarter's leverage, the
     *                    readings a new loan is priced on, and the loss is
     *                    struck on today's debt
     * @param households  the families' allowance, summed cell by cell with
     *                    cardAllowance() (HouseholdBalance.lossAllowance())
     * @param householdsWatched the debt of the cells in trouble
     */
    public void provide(java.util.Map<String, double[]> sectors, double households, double householdsWatched) {
        /*
         * WITH NO BRANCH THERE IS NO BANK to set anything aside: the city is
         * lent to from outside and a write-off is the outside lender's, as it
         * always was (fundToCover()). The first branch takes the standing
         * book over at par (openBranches()) and provides for it from its
         * first month.
         */
        if (branches <= 0) { allowanceUsed = 0; return; }
        strikeAllowance(sectors, households, householdsWatched);
        double used = 0;
        for (java.util.Map.Entry<String, Double> e : writtenOffBySector.entrySet()) {
            used += Math.min(e.getValue(), openingSectorAllowance.getOrDefault(e.getKey(), 0.0));
        }
        used += Math.min(householdWrittenOff, openingHouseholdAllowance);
        allowanceUsed = used;
    }

    /**
     * ...and a bank that has never held one: the allowance its borrowers call
     * for, set up WITHOUT a provision - the month it opens on holds it from
     * its start. The load path's, for a save from before 0.7.8: its equity
     * falls by the allowance between two presses, the way a buyback's gain
     * does (sellPaperBack()), and no month's income statement carries it.
     */
    public void openAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched) {
        if (branches <= 0) return;   // no bank, nothing set aside - see provide()
        double before = getAllowance();
        strikeAllowance(sectors, households, householdsWatched);
        allowanceOpened += getAllowance() - before;
        openingSectorAllowance.clear();
        openingSectorAllowance.putAll(sectorAllowance);
        openingHouseholdAllowance = householdAllowance;
        openingAllowance = getAllowance();
        allowanceUsed = 0;
    }

    private void strikeAllowance(java.util.Map<String, double[]> sectors, double households, double householdsWatched) {
        sectorAllowance.clear();
        allowanceReadings.clear();
        sectorsWatched.clear();
        stageTwoShares.clear();
        if (sectors != null) {
            for (java.util.Map.Entry<String, double[]> e : sectors.entrySet()) {
                double[] v = e.getValue();
                if (v == null || v.length < 2) continue;
                // {the quarter's principal, its assets, what it owes now}
                // since 0.7.8's quarter; the month's own with two; and since
                // 0.7.12 {..., the loans' loss given default, the sector's
                // bonds the bank holds at what they cost it, the bonds'}.
                double held = v.length >= 6
                        ? sectorAllowance(v[2], v[0], v[1], v[3]) + sectorAllowance(v[4], v[0], v[1], v[5])
                        : v.length >= 3 ? sectorAllowance(v[2], v[0], v[1])
                        : sectorAllowance(v[0], v[1]);
                if (held > 0) sectorAllowance.put(e.getKey(), held);
                allowanceReadings.put(e.getKey(), v.clone());
                if (sectorWatched(v[0], v[1])) sectorsWatched.add(e.getKey());
                double share = stageTwoShare(v[0], v[1]);
                if (share > 0) stageTwoShares.put(e.getKey(), share);
            }
        }
        householdAllowance = Math.max(0, households);
        householdWatchedDebt = Math.max(0, householdsWatched);
    }

    /** Everything set aside against the book. */
    public double getAllowance() {
        double total = householdAllowance;
        for (double v : sectorAllowance.values()) total += v;
        return total;
    }

    /** ...against the businesses' book, all of it. */
    public double getSectorAllowance() { return getAllowance() - householdAllowance; }
    /** ...against one sector's. */
    public double getSectorAllowance(String sector) { return sectorAllowance.getOrDefault(sector, 0.0); }

    /**
     * What the allowance on a sector was struck on, as Game.bankReadings()
     * handed it over at the month's provision: {the quarter's principal, its
     * assets, what it owes that nobody insures, the loans' loss given default,
     * the sector's bonds the bank held at what they cost it, the bonds' loss
     * given default} (0.7.12 round 2). The bond holding is the one at the
     * provision, which the market's step later in the month can move - so a
     * check of the allowance reads it here. Null for a sector not read, and
     * after a load until the next provision (the save keeps the allowance,
     * not its inputs).
     */
    public double[] getAllowanceReading(String sector) {
        double[] v = allowanceReadings.get(sector);
        return v == null ? null : v.clone();
    }
    private final java.util.Map<String, double[]> allowanceReadings = new java.util.LinkedHashMap<>();
    /** What this month wrote off one sector's book - its defaulted firms' slice, or the backstop (0.7.8: the Bank tab's "this month", beside the allowance). Saved with the allowance, so it reads the same after a load. */
    public double getWrittenOff(String sector) { return writtenOffBySector.getOrDefault(sector, 0.0); }
    /** ...against the families'. */
    public double getHouseholdAllowance() { return householdAllowance; }
    /** 2 when that sector's book is in trouble - most of its firms past the watch line - 1 when most are sound. Since 0.7.8 the allowance stages it firm by firm (getStageTwoShare()); this is which side of half it is on. */
    public int getStage(String sector) { return sectorsWatched.contains(sector) ? 2 : 1; }
    /** The share of that sector's book in stage 2, as the last provide() struck it (stageTwoShare()). Saved with the allowance. */
    public double getStageTwoShare(String sector) { return stageTwoShares.getOrDefault(sector, 0.0); }
    /** 2 when any family's line is in trouble, 1 when none is. */
    public int getHouseholdStage() { return householdWatchedDebt > 0 ? 2 : 1; }
    /** The families' debt in the cells that are in trouble. */
    public double getHouseholdWatchedDebt() { return householdWatchedDebt; }
    /** The sectors whose books are in stage 2. */
    public java.util.Set<String> getSectorsWatched() { return java.util.Collections.unmodifiableSet(sectorsWatched); }
    /** How many of its books are in stage 2: each sector's, and the families' as one (0.7.9, the Bank tab's count of borrowers in trouble). */
    public int getBooksWatched() { return sectorsWatched.size() + (householdWatchedDebt > 0 ? 1 : 0); }
    /** The allowance the month opened with. */
    public double getOpeningAllowance() { return openingAllowance; }

    /**
     * THE PROVISION, the income statement's line: what the allowance rose by
     * this month and whatever was written off that it had not set aside -
     * which is the allowance's move plus every write-off. Negative when a
     * borrower recovered and its allowance is released.
     */
    public double provisions() { return getAllowance() - openingAllowance + writeOffs - passedLosses; }

    /** The month's write-offs that the allowance had already set aside. */
    public double getAllowanceUsed() { return allowanceUsed; }

    /** ...and the part it had not, which reached the statement the month it was written off. */
    public double getWriteOffsBeyondAllowance() { return writeOffs - allowanceUsed; }

    /** The part of the provision that went into the allowance: its rise less what the write-offs drew out of it. */
    public double getProvisionCharge() { return provisions() - getWriteOffsBeyondAllowance(); }

    /* -------------------------- what it holds -------------------------- */

    /** The least buffer a bank holds over the minimum: the Basel III capital conservation buffer, 2.5% of risk-weighted assets (BCBS, December 2010). */
    public static final double CONSERVATION_BUFFER = .025;

    /*
     * BASEL III IS A DATE (R6f, L8): the conservation buffer is Basel III's,
     * in force in Canada from 1 Jan 2013 (OSFI's capital guideline). The 8%
     * minimum, CAPITAL_RATIO, is the total-capital one, the 1988 Accord's,
     * which Basel III left "at the existing level of 8.0%" (BIS, 12 Sep
     * 2010); this bank's capital is all common equity, so the common-equity
     * and Tier 1 minimums under it (2% and 4% before, 4.5% and 6% after)
     * never bind. So before L8 a bank holds over the minimum only what its
     * own worst year asks. Game tells it which rule stands at the founding,
     * at the top of every month and on a load (Game.policyHearsTheMonth()):
     * today's in a city founded the default way, which knows every row, and
     * in a 1900 city from the month L8 is known there. Not saved: the month
     * and the city's research say it again.
     */

    /** The least buffer a bank holds over the minimum before Basel III (L8): none was required, so its buffer is its worst year alone (BIS, 12 Sep 2010: the conservation buffer is Basel III's). */
    public static final double BUFFER_BEFORE_L8 = 0;

    /** Whether the Basel III conservation buffer is the city's rule this month: true until Game says otherwise, as in every city that knows L8. */
    private boolean conservationBufferRequired = true;

    /** Hears which capital rule stands this month: true from the month L8 is known (always, in a city founded the default way). */
    public void hearCapitalRule(boolean basel3) { conservationBufferRequired = basel3; }

    /** Whether the Basel III conservation buffer is the rule this month (L8). */
    public boolean conservationBufferRequired() { return conservationBufferRequired; }

    /** The least buffer the rule asks over the minimum this month: CONSERVATION_BUFFER once L8 is known, BUFFER_BEFORE_L8 before. */
    public double bufferFloor() { return (conservationBufferRequired ? CONSERVATION_BUFFER : BUFFER_BEFORE_L8)
                + rules.get(BankRules.Dial.COUNTERCYCLICAL); }

    /** How far over its target a bank runs before it calls its capital surplus: 2.5 points, the gap between the ~13.5% Canada's big banks held and the 11% OSFI expected of them (June 2026). */
    public static final double MANAGEMENT_CUSHION = .025;

    /** A year, in months: the loss record's window, the dividends' and buybacks' "over the year", and how long an excess takes to return. */
    public static final int YEAR_MONTHS = 12;

    /** The last year's provisions and weighted book, a ring of the months the bank had a branch. */
    private final double[] lossRing = new double[YEAR_MONTHS];
    private final double[] riskRing = new double[YEAR_MONTHS];
    private int lossMonths;
    /** The worst year's provisions over its average weighted book it has recorded: the loss the buffer is sized to take. */
    private double worstLossRate;

    /** Files the month that has just closed into the loss record. closeMonth() only; a month with no branch is not the bank's. */
    private void recordLosses() {
        if (branches <= 0) return;
        int slot = lossMonths % YEAR_MONTHS;
        lossRing[slot] = provisions();
        riskRing[slot] = getWeightedBook();
        lossMonths++;
        if (lossMonths < YEAR_MONTHS) return;
        double rate = trailingLossRate();
        if (rate > worstLossRate) worstLossRate = rate;
    }

    /**
     * The last twelve recorded months' provisions over their average weighted
     * book - or over what its branches' founding capital is built to carry at
     * the minimum (branches x paidInPerBranch / CAPITAL_RATIO), whichever is
     * larger; over what there is, for a younger bank; 0 with nothing lent.
     *
     * THE FOUNDING GUARD, for the reason the running costs have one
     * (strikePrices()): a loss on a book of almost nothing is not a loss
     * rate. Measured without it, on BankCheck's played city: a two-branch
     * bank with $35M of equity and a $9M book wrote a sector down and read a
     * year of 141% - so it chose a capital target of 149% and then 254%, and
     * since its loans are priced on its target (capitalCharge()) quoted the
     * carry trade 45%. A young bank's small book is covered by the capital
     * its branches were founded with, which it never pays out (topEquity());
     * the rate the buffer is sized on is the one it would lose at scale.
     */
    public double trailingLossRate() {
        int n = Math.min(lossMonths, YEAR_MONTHS);
        if (n <= 0) return 0;
        double lost = 0, weighed = 0;
        for (int i = 0; i < n; i++) { lost += lossRing[i]; weighed += riskRing[i]; }
        double average = Math.max(weighed / n, branches * paidInPerBranch / capitalMinimum());
        return average > 0 ? lost * YEAR_MONTHS / n / average : 0;
    }

    /** The worst year it has lived through, as the capital target reads it. */
    public double getWorstLossRate() { return worstLossRate; }

    /**
     * The most buffer a bank holds over the minimum, however bad a year it
     * has seen: 8.5 points, the whole Basel III stack - the 2.5-point
     * conservation buffer, a countercyclical buffer at its 2.5-point ceiling
     * and the 3.5-point top G-SIB surcharge (BCBS, 2010 and 2013) - so a
     * target of 16.5% at most, where Canada's big banks hold about 13.5%.
     *
     * MEASURED BEFORE IT WAS HERE, and it is the difference between a bank
     * and a lock on the city's credit. A whole sector was one borrower in
     * this game until 0.7.8's partial defaults, so a single restructure was a
     * year of 20-100% of the book (0.7.7's own finding,
     * Bank.expectedLossRate()): seed 0 of the default
     * playtest wrote $113M off a $300M book in month 171 and $215M off a
     * $490M one in month 1,386, so the bank chose a target of 48% and then
     * 108%. Every loan is priced on the target (capitalCharge()), so prime
     * went to 10-19% on dials of 1-4% for the rest of the run, lending was
     * rationed for 1,694 months, and the city ended at 8,348 people against
     * 126,656; seed 3 failed its bank 27 times. A real bank does not size a
     * buffer for losing its whole book in a year - it keeps any one
     * borrower from being that much of it - and no regulator asks for more
     * buffer than the whole stack.
     *
     * A PRICE IN ITS PLACE WAS MEASURED AND WAS WORSE (the gate's second
     * version of 0.7.8). The target was the bank's stress test on its
     * largest borrower - that sector's loss at the restructure rule, 60% of
     * what it owed, over the weighted book - with no cap; loans were priced
     * and rationed at the minimum and the conservation buffer; and a sector
     * owed more than a quarter of the bank's capital (Basel's large-exposure
     * line) paid the capital its lending needed, 60% of it, at the owners'
     * return over funding: 5.2-6.1 points over its rate at the default
     * dials. Sectors paid it in 8,200-10,400 sector-months a seed, most of
     * them Real Estate, Manufacturing and Automotive, typically owing 0.6-1.6
     * times the bank's capital and at the most 9-19 times.
     * Over the eight default seeds the bank failed 68 times rather than 85,
     * but unemployment ended at 21.5% against 11.8%, $233bn was written off
     * against $167bn and GDP was 11% lower; held at a 10% dial it failed 195
     * times against 176, and on the autopilot 114 against 74. A whole sector
     * was one borrower, so the bank's largest default averaged 48-62% of its
     * weighted book and its target 51-65%; it lent freely at the ordinary
     * target while short of that, and the concentration price broke the
     * borrowers it was meant to slow. The batch's notes have the rest.
     */
    public static final double MAX_BUFFER = .085;

    /** Its buffer over the minimum: the worst year it has recorded, never less than the rule's floor (bufferFloor(): CONSERVATION_BUFFER from L8) nor more than MAX_BUFFER. */
    public double capitalBuffer() { return Math.min(MAX_BUFFER, Math.max(bufferFloor(), worstLossRate)); }

    /** THE TARGET it chooses: the city's minimum and its own buffer. */
    public double capitalTarget() { return capitalMinimum() + capitalBuffer(); }

    /** ...and the top of its band. */
    public double capitalTop() { return capitalTarget() + MANAGEMENT_CUSHION; }

    /* --------------------- the leverage ratio (0.7.11, round 2) --------------------- */

    /**
     * THE EXPOSURE MEASURE the leverage ratio is struck on: everything on
     * its balance sheet at the value the sheet carries it at, whatever it
     * weighs - totalAssets(). That is:
     *   - the loans, net of the allowance (netLoans()), insured mortgages
     *     and the city's paper included;
     *   - the carry book;
     *   - the desk's shares;
     *   - its cash, which is its reserves at the central bank.
     * Basel counts every one of those. Loans go in net of specific
     * provisions (LEV30), and central-bank reserves go in too, apart from
     * the temporary exemptions some jurisdictions granted. The families'
     * savings are not on this sheet (THE THREE STATEMENTS says why), so they
     * are not here either.
     *
     * One simplification, on the safe side: the city's paper is at face,
     * with the discount not yet earned carried as a liability
     * (totalLiabilities()) rather than netted against it. So the exposure is
     * that discount larger than an accountant's.
     */
    public double exposure() { return Math.max(0, totalAssets()); }

    /** Equity over the exposure measure: the leverage ratio a regulator reads. Infinite with nothing on the sheet. */
    public double leverageRatio() {
        double e = exposure();
        return e > 0 ? equity() / e : Double.MAX_VALUE;
    }

    /**
     * ITS OWN LEVERAGE TARGET: scale the leverage minimum by the risk
     * target over the original CAPITAL_RATIO. Loosening the risk minimum
     * cannot loosen the independent leverage floor or its loss buffer:
     * retain CAPITAL_RATIO plus that buffer as the scaling baseline. The
     * final max also keeps floating-point rounding from slipping below it.
     */
    public double leverageTarget() {
        return Math.max(leverageMinimum(),
                leverageMinimum() * Math.max(capitalTarget(), CAPITAL_RATIO + capitalBuffer()) / CAPITAL_RATIO);
    }

    /** ...and the top of its band, retaining its management cushion over that independent baseline. */
    public double leverageTop() {
        return Math.max(leverageMinimum(),
                leverageMinimum() * Math.max(capitalTop(), CAPITAL_RATIO + capitalBuffer() + MANAGEMENT_CUSHION) / CAPITAL_RATIO);
    }

    /**
     * THE MINIMUM THE CITY REQUIRES, IN MONEY: the larger of the risk-based
     * one, CAPITAL_RATIO of the weighted book, and the leverage one,
     * LEVERAGE_RATIO_MIN of the exposure. It - and the target and band
     * struck on the same two measures (targetEquity(), topEquity()) - is
     * what every comparison the bank makes with a requirement reads:
     *   - failure and the under-minimum regime (payoutStance(),
     *     lendsOnlyToKeepBorrowersGoing(), recapitalisationNeeded(),
     *     resolutionExitEquity());
     *   - its target and band (targetEquity(), topEquity());
     *   - the payout and the two spare-capital limits (dividendDue(),
     *     buybackRoom(), deskCanCarry());
     *   - the lending that tightens under target (lendingGrowthLimit());
     *   - what its capital supports (capitalLimit()).
     */
    public double minimumEquity() {
        return Math.max(capitalMinimum() * getWeightedBook(), leverageMinimum() * exposure());
    }

    /** True when the leverage requirement is the larger - when a bank's zero-weighted assets are what its capital is short against. */
    public boolean leverageBinds() {
        return leverageMinimum() * exposure() > capitalMinimum() * getWeightedBook();
    }

    /** Its capital as a ratio on the measure that binds: the leverage ratio when leverageBinds(), the risk-based capitalRatio() otherwise - the figure the Bank tab's bar and status read. */
    public double bindingRatio() { return bindingRatioOf(equity(), exposure(), getWeightedBook()); }

    /** The minimum on the binding measure: LEVERAGE_RATIO_MIN or CAPITAL_RATIO. */
    public double bindingMinimum() { return leverageBinds() ? leverageMinimum() : capitalMinimum(); }

    /** Its target on the binding measure: leverageTarget() or capitalTarget(). */
    public double bindingTarget() { return leverageBinds() ? leverageTarget() : capitalTarget(); }

    /** ...and the top of its band on it: leverageTop() or capitalTop(). */
    public double bindingTop() { return leverageBinds() ? leverageTop() : capitalTop(); }

    /* ------------------------ what it does with profit ------------------------ */

    /** The share of its profit after tax a bank inside its band pays its owners: 45%, inside the 40-50% payout range Canada's big banks target; RBC paid 43% of its 2025 earnings. */
    public static final double PAYOUT_IN_BAND = .45;

    /** How many months a bank over the top of its band takes to return the excess: a year, the term of a normal-course issuer bid on the TSX. */
    public static final double EXCESS_PAYOUT_MONTHS = YEAR_MONTHS;

    /** What the bank does with its profit, as its capital stands. */
    public enum Payout { NO_BANK, FAILED, UNDER_MINIMUM, REBUILDING, PAYING, RETURNING }

    /**
     * The equity its target calls for on the book it has: the larger of its
     * target on the weighted book and its leverage target on the exposure
     * (0.7.11, round 2 - minimumEquity() says why).
     */
    public double targetEquity() {
        return Math.max(capitalTarget() * getWeightedBook(), leverageTarget() * exposure());
    }

    /**
     * The equity at the top of its band - and NEVER LESS THAN WHAT ITS
     * STANDING BRANCHES WERE FOUNDED WITH, paidInPerBranch each: the capital
     * a counter is opened with is what the running costs are already priced
     * on (strikePrices()) and what one is worth to the city, and a young bank
     * whose book is still small does not hand its founders their money back
     * the year it opens.
     */
    public double topEquity() {
        return Math.max(Math.max(capitalTop() * getWeightedBook(), leverageTop() * exposure()),
                branches * paidInPerBranch);
    }

    /** What it holds past the top of its band: what it returns, a twelfth a month. Nothing for a failed bank or no bank. */
    public double excessCapital() {
        if (branches <= 0 || isInsolvent()) return 0;
        return Math.max(0, equity() - topEquity());
    }

    /* ----- the capital plan (BKH1) -----
     *
     * A BANK THAT CLOSES A MONTH UNDER ITS MINIMUM IS ON A CAPITAL PLAN UNTIL
     * IT HAS CLOSED A YEAR OF MONTHS IN A ROW AT OR OVER IT. On the plan it
     * makes no distribution - no dividend, common or preferred, no buyback, no
     * redemption - and its offer to the city stands. Its lending does not read
     * the plan: the growth its capital allows (lendingGrowthLimit()) and what
     * keeps its borrowers going are the live curve's, as they were.
     *
     * WHY. payoutStance() was struck fresh at every read from that month's
     * equity, so a bank whose equity crossed its minimum month by month swung
     * UNDER_MINIMUM <-> REBUILDING with it, paying nothing in one month and
     * free to in the next, and its offer and its alert came and went with the
     * line (ASH2's second dry run: Danzik's m2255-m2260). A bank's capital is
     * not supervised like that. An undercapitalized bank files a capital
     * restoration plan and works to it (12 USC 1831o(e)(2)), and the plan is
     * kept to, guaranteed by the bank's owners, until it has been adequately
     * capitalized "on average during each of 4 consecutive calendar quarters"
     * ((e)(2)(C)): the four quarters are the year here. While a supervisor's
     * enforcement order on its capital stands (12 USC 1818(b)) it declares no
     * dividend and repays no capital without leave. The plan here gives no leave,
     * and starts its year again at one close under, which is stricter than the law:
     * a regulator may permit a payment by a bank well over its minimum, or a
     * redemption matched by a new issue (1831o(d)(1)(B)), main's "Sell new shares
     * to repay". Both are kept choices: one rule, read one way.
     *
     * ONE WAY. The hold only keeps a bank on its plan: a fall is read at once,
     * wherever it is read, and no bank and a failed one always read as they are.
     */

    /** The monthly closes in a row at or over its minimum that end a bank's capital plan: a year, the four quarters a restoration plan is guaranteed over (12 USC 1831o(e)(2)(C)). */
    public static final int RESTORATION_MONTHS = 12;

    /** True from the first close under its minimum to the close that ends the plan; struck once a month (strikePayoutStance()), saved. */
    private boolean restoring;
    /** The closes in a row at or over its minimum so far, on the plan. */
    private int adequateCapitalMonths;
    /** The last month struck: a month's close counts once. */
    private int payoutStanceMonth = Integer.MIN_VALUE;
    /** Between restoreCapitalRecord() and the end of the load: the save carried no plan. */
    private transient boolean payoutStanceMissing;

    /**
     * THE MONTH'S CLOSE, read for the capital plan: once a month, when the
     * last thing that moves its equity or its minimum has (Game.nextMonth(),
     * before the audit). Under its minimum the plan starts, or its count
     * starts again; on it and at or over its minimum, a month more.
     */
    public void strikePayoutStance() {
        if (payoutStanceMonth == month) return;
        payoutStanceMonth = month;
        switch (capitalStanceNow()) {
            case NO_BANK, FAILED -> { restoring = false; adequateCapitalMonths = 0; }
            case UNDER_MINIMUM   -> { restoring = true;  adequateCapitalMonths = 0; }
            default -> {
                if (restoring && ++adequateCapitalMonths >= RESTORATION_MONTHS) { restoring = false; adequateCapitalMonths = 0; }
            }
        }
    }

    /** An older save carries no plan: one is on it if its own restored books are under the minimum, its count at nothing. The end of the load's, when every book is back. */
    public void initializePayoutStance() {
        if (!payoutStanceMissing) return;
        payoutStanceMissing = false;
        restoring = isUnderMinimum();
        adequateCapitalMonths = 0;
        payoutStanceMonth = month;
    }

    /** True while a standing bank is on its capital plan: the last close struck was under its minimum, or within RESTORATION_MONTHS after one that was. */
    public boolean onCapitalPlan() { return restoring && branches > 0 && !isInsolvent(); }

    /** The closes in a row at or over its minimum so far, on its plan; nothing off it. */
    public int adequateCapitalMonths() { return adequateCapitalMonths; }

    /** True when a standing bank's capital is under its minimum as its books are now, whatever the plan. */
    public boolean isUnderMinimum() { return capitalStanceNow() == Payout.UNDER_MINIMUM; }

    /** Where its capital puts it, for the words and the rules: its books as they are, held under its minimum while its capital plan is (BKH1). */
    public Payout payoutStance() { return onCapitalPlan() ? Payout.UNDER_MINIMUM : capitalStanceNow(); }

    /** ...and with no plan: what its equity says now. The rule until BKH1. */
    Payout capitalStanceNow() {
        if (branches <= 0) return Payout.NO_BANK;
        if (isInsolvent()) return Payout.FAILED;
        // Under the larger of the two minimums since round 2 of 0.7.11.
        double minimum = minimumEquity();
        if (minimum > 0 && equity() < minimum) return Payout.UNDER_MINIMUM;
        if (equity() < targetEquity()) return Payout.REBUILDING;
        return excessCapital() > 0 ? Payout.RETURNING : Payout.PAYING;
    }

    /** ...in words, for the Bank tab. */
    public String payoutDecision() {
        return switch (payoutStance()) {
            case NO_BANK       -> "no bank yet";
            case FAILED        -> "failed - pays nothing";
            case UNDER_MINIMUM -> isUnderMinimum() ? "under its minimum - pays nothing" : "on its capital plan - pays nothing";
            case REBUILDING    -> "rebuilding capital - pays nothing";
            case PAYING        -> String.format("paying out %.0f%% of its profit", PAYOUT_IN_BAND * 100);
            case RETURNING     -> "returning excess capital";
        };
    }

    /**
     * WHAT IT PAYS ITS OWNERS this month, on last month's profit after tax.
     * Nothing under its target; inside its band PAYOUT_IN_BAND of a profit,
     * never so much that it would fall under the target; over the top that
     * and a twelfth of the excess. Replaces Equity.PAYOUT for the bank only
     * - the sectors keep theirs, and Equity.requiredYield() still values the
     * shares on it, which is the market's convention and not this bank's
     * decision.
     */
    public double dividendDue(double profitAfterTax) {
        // ...nothing on its capital plan, as its last close struck it (BKH1); the room over the target is as it stands now.
        if (branches <= 0 || isInsolvent() || onCapitalPlan()) return 0;
        // ...and nothing while the city's preferred is owed a dividend
        // (0.7.14): TARP's "no common dividend ... while preferred dividends
        // are unpaid". The preferred's dividend ranks first.
        if (getPreferredArrears() > 0) return 0;
        double overTarget = equity() - targetEquity();
        if (overTarget <= 0) return 0;
        double ordinary = profitAfterTax > 0 ? PAYOUT_IN_BAND * profitAfterTax : 0;
        return Math.min(overTarget, ordinary + excessCapital() / EXCESS_PAYOUT_MONTHS);
    }

    /**
     * Pays its owners what dividendDue() says, and keeps what the rule read -
     * the profit it was paid on, the excess over the top and the room over
     * the target - so the month's decision can be read back. Game's one call.
     *
     * @return what it paid
     */
    public double payOwners(double profitAfterTax) {
        return payOwners(profitAfterTax, Double.NaN);
    }

    /**
     * ...and with the shares in issue, for the city's consent (0.7.14): while
     * a block of its preferred is under three years old the common dividend
     * a share does not rise past what it was the year before the city bought
     * it (Preferred.capPerShare - TARP's consent "for any increase in common
     * dividends per share"; the city does not consent). NaN shares, no cap:
     * a fixture's bank with no register.
     */
    public double payOwners(double profitAfterTax, double sharesInIssue) {
        payoutProfit = profitAfterTax;
        payoutExcess = excessCapital();
        payoutOverTarget = branches <= 0 || isInsolvent() ? 0 : Math.max(0, equity() - targetEquity());
        double due = dividendDue(profitAfterTax);
        if (due > 0 && sharesInIssue >= 0 && inConsentPeriod()) {
            double cap = Double.POSITIVE_INFINITY;
            for (Preferred p : preferred) if (p.inConsent(month)) cap = Math.min(cap, p.capPerShare);
            due = Math.min(due, cap * sharesInIssue);
        }
        payDividend(due);
        return due;
    }

    /** What the month's payout read: the profit after tax it was paid on, what the bank held over the top of its band, and over its target. Flows of the month. */
    private double payoutProfit, payoutExcess, payoutOverTarget;
    public double getPayoutProfit()     { return payoutProfit; }
    public double getPayoutExcess()     { return payoutExcess; }
    public double getPayoutOverTarget() { return payoutOverTarget; }

    /* --------------------------- its own shares --------------------------- */

    /*
     * THE DESK DEALS IN THE BANK'S OWN SHARES BY ITS CAPITAL RULE (0.7.8):
     * it buys them back from whoever sells while the bank is at or over its
     * own target (buysBackOwnShares()) and only with what it holds over it
     * (buybackRoom(), round 4), and issues new ones to whoever buys
     * while it is under it (issuesOwnShares()) - raising what it is short of,
     * never what it would hand back - at the pace of a buyback, and never on
     * a record the register reads as new or bad (Exchange). What the bank
     * returns on purpose it returns as dividends (dividendDue()).
     *
     * TWO RULES WERE MEASURED FIRST AND BOTH WERE WORSE. Buying back only
     * over the top of the band, up to the excess, and issuing only while
     * rebuilding: whether a family short of money could sell its bank shares
     * turned on a few dollars of a young bank's excess, and holding
     * MonetaryCheck's dial a month later moved its 40% row by 0.073 points
     * against an allowance of 0.05. Buying back over the top on the ratio
     * alone, never issuing: the desk bought a young bank's founding capital
     * back from its sellers at $100-200k a month with nobody buying new
     * shares, and held at a 10% dial the eight seeds failed the bank 252
     * times against 0.7.7's 40. Until 0.7.8 it did both
     * whenever the bank held twice the
     * minimum - issuing into the very surplus a bank returns - and booked
     * them as trading income: seed 0 of the 0.7.7 playtest sold $12.97bn of
     * the bank's own shares to the households and bought $4.74bn back, and
     * the net $8.2bn was nearly all of its $8.65bn of "trading income" over
     * the run, taxed and paid out as profit. A share issued or bought back
     * moves equity, not income, like a dividend: its own lines,
     * getSharesIssued() and getSharesBoughtBack().
     */
    private double sharesBoughtBack, sharesIssued;

    /** The desk bought the bank's own shares back and cancelled them: cash out, equity down, no income. */
    public void buyBackOwnShares(double paid) {
        if (!(paid > 0)) return;
        cash -= paid;
        sharesBoughtBack += paid;
        buybackRing[payoutMonths % YEAR_MONTHS] += paid;
    }

    /** ...and issued new ones: cash in, equity up, no income. The crossing is the exchange's to declare. */
    public void issueOwnShares(double received) {
        if (!(received > 0)) return;
        cash += received;
        sharesIssued += received;
    }

    /**
     * True when the desk buys the bank's own shares back from whoever sells:
     * standing, off its capital plan (BKH1), and at or over its own capital
     * target. Read at every deal, so a buyback that takes it under its target
     * is the last one.
     *
     * AT IT TO THE LAST BIT (CUR1, 2026-12-15): at its target is what
     * issuesOwnShares() reads it as, within OWN_ISSUE_DEAD_BAND under it, so
     * the two are each other's opposite and a bank ON its target buys back.
     * The bare comparison read the sign of a residue there: the played city's
     * twins across the moneys' own reform (LongPlaytest, the box, m1801) had
     * the bank at its target to the last digit, its equity 3.7e-9 under it in
     * one unit and over it in the other, and only the reformed bank bought.
     */
    public boolean buysBackOwnShares() {
        if (branches <= 0 || isInsolvent() || onCapitalPlan()) return false;
        // ...and never while the city's consent binds (0.7.14): TARP's three
        // years without its consent for "any share repurchase".
        if (inConsentPeriod()) return false;
        return targetEquity() <= 0 || equity() >= targetEquity() * (1 - OWN_ISSUE_DEAD_BAND);
    }

    /**
     * ...and when it issues new ones to whoever buys: standing, lending, and
     * UNDER its own target - raising the capital its rule says it is short
     * of, and never while it holds what it wants. The first reading of 0.7.8
     * issued at or over the target too, and the eight default seeds sold
     * $28-86bn of new bank shares each to households, created an excess with
     * them and paid it straight back as dividends - 131-183% of the bank's
     * profit over the growth years. A board does not raise equity to hand it
     * back. Read at every deal, like the buyback.
     *
     * UNDER IT BY MORE THAN ROUNDING (0.7.11): a desk that has bought its
     * shares back spends exactly what it holds over its target
     * (buybackRoom()), which leaves its equity ON the target, and whether it
     * then issued to the next buyer was decided by the last bit of a
     * subtraction. OWN_ISSUE_DEAD_BAND is that bit. Found by
     * DenominationCheck's twins, which parted on it the month their bank
     * first sat at its target - the landlords' insured mortgages weigh
     * nothing, so the weighted book it is measured against shrank to where
     * its equity was.
     */
    public boolean issuesOwnShares() {
        if (branches <= 0 || isInsolvent()) return false;
        return targetEquity() > 0 && equity() < targetEquity() * (1 - OWN_ISSUE_DEAD_BAND);
    }

    /** How far under its target, as a share of it, the bank must be before it issues its own shares: a billionth - rounding, not a rule - so a buyback that stopped exactly on the target does not turn into an issue on the last bit (issuesOwnShares()). */
    public static final double OWN_ISSUE_DEAD_BAND = 1e-9;

    /**
     * WHAT IT HOLDS OVER ITS TARGET: its equity less targetEquity(), with the
     * desk's inventory carried at `inventory` rather than at the securities
     * line's last mark - the line lags the desk's deals within a month until
     * the exchange re-marks it (Exchange.markToMarket()), so the cash a deal
     * paid is gone from equity and the shares it bought are not yet on it.
     * The capital the desk may spend on the bank's own shares
     * (buybackRoom()) and carry other companies' with (deskCanCarry()).
     * Negative when it is under its target.
     */
    public double spareCapital(double inventory) {
        return Math.min(spareOnRisk(inventory), spareOnLeverage(inventory));
    }

    /** Its spare capital against its target on the weighted book, the inventory carried at `inventory`. */
    private double spareOnRisk(double inventory) {
        double inv = Math.max(0, inventory);
        double equityNow = equity() - Math.max(0, securities) + inv;
        double weightedNow = getWeightedBook() - Math.abs(securities) * RISK_EQUITY + Math.abs(inventory) * RISK_EQUITY;
        return equityNow - capitalTarget() * weightedNow;
    }

    /**
     * ...and against its leverage target on the exposure (0.7.11, round 2).
     * A share it holds is an asset at the mark, so the inventory moves the
     * exposure one for one, and it moves equity the same way.
     */
    private double spareOnLeverage(double inventory) {
        double inv = Math.max(0, inventory);
        double equityNow = equity() - Math.max(0, securities) + inv;
        double exposureNow = Math.max(0, exposure() - Math.max(0, securities) + inv);
        return equityNow - leverageTarget() * exposureNow;
    }

    /** ...on the books as they stand: equity() less targetEquity(). */
    public double spareCapital() { return spareCapital(securities); }

    /**
     * THE MOST IT MAY SPEND BUYING ITS OWN SHARES BACK NOW: what it holds over
     * its target, spareCapital(inventory), so that no purchase takes it under
     * the target - a month's buybacks never exceed the capital over target at
     * the time. A share bought back is cancelled, so the purchase moves its
     * equity by what it paid and its weighted book not at all. The desk also
     * keeps to the buyback pace and the record guard (Exchange), and to
     * buysBackOwnShares(); the tightest holds. Jerus, 2026-09-24: "Buybacks
     * only from spare capital" - what his batch-2 rule meant.
     *
     * Until 0.7.8's round 4 nothing bounded a deal by the excess:
     * buysBackOwnShares() was read before each one, "so a buyback that takes
     * it under its target is the last one", and the last one could be the
     * whole of a month's selling. Measured in round 3, 68 of the default
     * run's 101 failures were months the desk bought back a median 131% of
     * the equity the bank opened with.
     */
    public double buybackRoom(double inventory) {
        return Math.max(0, spareCapital(inventory));
    }

    public double getSharesBoughtBack() { return sharesBoughtBack; }
    public double getSharesIssued()     { return sharesIssued; }

    /** The owners' year: dividends and buybacks, a ring of months with this one in it. */
    private final double[] dividendRing = new double[YEAR_MONTHS];
    private final double[] buybackRing = new double[YEAR_MONTHS];
    private int payoutMonths;

    /** Dividends over the last twelve months, this one included. */
    public double dividendsOverYear() { double s = 0; for (double v : dividendRing) s += v; return s; }
    /** ...and its own shares bought back. */
    public double buybacksOverYear()  { double s = 0; for (double v : buybackRing) s += v; return s; }

    /** This month's net income over the equity it opened with, a year: the return a bank is read by. Nothing on no equity. */
    public double returnOnEquity() {
        return openingEquity > 0 ? getNetIncome() * 12 / openingEquity : 0;
    }

    /* ------------------------------ what it lends ------------------------------ */

    /** A borrower's debt may grow this much a month halfway between the minimum and the target: 1%, the top of the 0-1% a month Jerus's brief gave a bank short of capital; nothing at the minimum, no limit at the target (lendingGrowthLimit()). */
    public static final double RATIONED_GROWTH = .01;

    /**
     * HOW FAST THE BANK LETS A BORROWER'S DEBT GROW THIS MONTH, on the capital
     * it has: no limit at or over its target (and with no branch - a city
     * with no bank is lent to from outside); none under the minimum or
     * failed; in between RATIONED_GROWTH x x/(1-x), where x is how far from
     * the minimum to the target the ratio stands - nothing at the minimum,
     * RATIONED_GROWTH halfway, rising without bound toward the target, so
     * the limit loosens smoothly into none.
     */
    public double lendingGrowthLimit() {
        if (branches <= 0) return Double.POSITIVE_INFINITY;
        if (isInsolvent()) return 0;
        return growthLimitOn(equity());
    }

    /** lendingGrowthLimit()'s curve on this much equity and the book as it stands: equity() for the month's rule, less the month's known losses for the band's share (MC2, bandShare()). */
    private double growthLimitOn(double equity) {
        /*
         * ON THE MEASURE THAT BINDS (0.7.11, round 2): the leverage ratio
         * between LEVERAGE_RATIO_MIN and leverageTarget() when the leverage
         * requirement is the larger, the risk-based ratio between the two it
         * always read otherwise. The two keep the same proportion
         * (leverageTarget()), so x means the same thing on either.
         */
        if (leverageBinds()) {
            double e = exposure();
            double ratio = e > 0 ? equity / e : Double.MAX_VALUE, target = leverageTarget();
            if (ratio >= target) return Double.POSITIVE_INFINITY;
            if (ratio <= leverageMinimum()) return 0;
            double x = (ratio - leverageMinimum()) / (target - leverageMinimum());
            return RATIONED_GROWTH * x / (1 - x);
        }
        double weighted = getWeightedBook();
        if (weighted <= 0) return Double.POSITIVE_INFINITY;
        double ratio = equity / weighted;
        double target = capitalTarget();
        if (ratio >= target) return Double.POSITIVE_INFINITY;
        if (ratio <= capitalMinimum()) return 0;
        double x = (ratio - capitalMinimum()) / (target - capitalMinimum());
        return RATIONED_GROWTH * x / (1 - x);
    }

    /** True when it lends only what keeps its existing borrowers going: under the minimum, or failed. */
    public boolean lendsOnlyToKeepBorrowersGoing() {
        if (branches <= 0) return false;
        if (isInsolvent()) return true;
        // Under the larger of the two minimums (0.7.11, round 2).
        double minimum = minimumEquity();
        return minimum > 0 && equity() < minimum;
    }

    /**
     * WHAT IT WILL LEND ON HOME MORTGAGES, in principal, on the book as the last refresh left it (HO1; the caller
     * lending several in a month takes what it has lent, getHomeLent(), off it). None failed, and none when it lends
     * only to keep its borrowers going - a house is no existing borrower's going concern. Otherwise the funding it has
     * over what it lends, fundingLimit() less getBook(); and for an uninsured loan also the capital it has over what the
     * weighted book ties up, at the loan's own weight (RISK_UNINSURED_MORTGAGE), as capacity() reads capitalLimit().
     *
     * AND THE GROWTH CAP EVERY OTHER NEW LOAN MEETS, because the bank rations all of them by it
     * (lendingGrowthLimit(): the debt of a borrower may grow so much a month between its minimum and its target):
     *   - an uninsured loan ties up capital under the risk weights as a building's loan does, so it is asked the
     *     project desk's room (settledProjectHeadroom()): the room to the target, the band's share under it. That
     *     counts the loan at a full weight, where it weighs RISK_UNINSURED_MORTGAGE, so it is the cautious side; and,
     *     while the risk weights bind, it is the nearer of the two capital terms, as the target is over the minimum
     *     (it also holds back the strain headroom() keeps, so funding is seldom what binds an uninsured loan);
     *   - an insured loan ties up none, so, as BusinessDebtManager.canFundMortgage() asks of a landlord's, it is asked
     *     the leverage room (leverageHeadroom()) only while the leverage requirement binds (leverageBinds()).
     * The cap's other face is a rate on one borrower's own debt (BusinessDebtManager.capitalRoom(),
     * HouseholdBalance.setCapitalRule()): there is no borrower here, so that one is the caller's, a buyer at a time.
     */
    public double homeLendingRoom(boolean insured) { return homeRoom().left(insured, 0, 0); }

    /**
     * The bank's limits on the month's home loans TOGETHER (REV-HO1 2), read once for a month's closings: the funding is one pool
     * both kinds draw on, an insured dollar and an uninsured one alike (fundingLimit() reads the deposits, not who insures what
     * they are lent on), the leverage requirement counts both alike, and the capital and the growth cap weigh the uninsured alone.
     * What was lent since the book was last struck is off them already (homeLentInsured, homeLentUninsured).
     *
     * @param funding  the funding over what it lends
     * @param capital  the capital over the weighted book, at an uninsured loan's weight
     * @param growth   the uninsured loans' growth cap (settledProjectHeadroom(), at a full weight)
     * @param exposure what the leverage side of that cap leaves both kinds, where an uninsured loan asks it
     * @param leverage the leverage room of an insured loan; no limit while the leverage requirement does not bind
     */
    public record HomeRoom(double funding, double capital, double growth, double exposure, double leverage) {
        /** The most a loan of this kind may be, with so much already accepted of each kind. */
        public double left(boolean insured, double insuredLent, double uninsuredLent) {
            double lent = insuredLent + uninsuredLent;
            double room = insured ? Math.min(funding, leverage) - lent
                    : Math.min(Math.min(funding, exposure) - lent, Math.min(capital, growth) - uninsuredLent);
            return Math.max(0, room);
        }
        /** What the two kinds may come to together. */
        public double shared() { return Math.max(0, Math.min(funding, leverage)); }
        /** Whether a loan is past the room its kind has left: by more than the rounding of the sums accepted before it. */
        public boolean refuses(boolean insured, double loan, double insuredLent, double uninsuredLent) {
            return loan > left(insured, insuredLent, uninsuredLent) + 1e-9 * (loan + insuredLent + uninsuredLent);
        }
    }

    /** ...as they stand now; none of either kind in resolution, or while it lends only to keep its borrowers going. */
    public HomeRoom homeRoom() {
        if (inResolution || lendsOnlyToKeepBorrowersGoing()) return new HomeRoom(0, 0, 0, 0, 0);
        double lent = homeLentInsured + homeLentUninsured, growth = settledProjectHeadroom(), leverage = leverageHeadroom();
        return new HomeRoom(Math.max(0, fundingLimit() - getBook()) - lent,
                Math.max(0, capitalLimit() - getWeightedBook()) / RISK_UNINSURED_MORTGAGE - homeLentUninsured,
                growth - homeLentUninsured, Math.max(growth, leverage) - lent,
                leverageBinds() ? leverage - lent : Double.POSITIVE_INFINITY);
    }

    /** What the bank has lent on home mortgages, insured and not, since its book was last struck with them (setHomeMortgageBook()): the room those loans took, until the book shows them. */
    private double homeLentInsured, homeLentUninsured;

    /** ...the insured, and the uninsured. */
    public double getHomeLentUnbooked(boolean insured) { return insured ? homeLentInsured : homeLentUninsured; }

    /** The growth of the book the capital rule allows this month, in money: infinite when it lends freely. */
    public double lendingLimit() {
        double g = lendingGrowthLimit();
        // ...on the book the binding measure counts (0.7.11, round 2).
        return Double.isInfinite(g) ? Double.POSITIVE_INFINITY
                : g * (leverageBinds() ? exposure() : getWeightedBook());
    }

    /** ...in words. */
    public String lendingStance() {
        if (branches <= 0) return "no bank - the city is lent to from outside";
        if (inResolution) return "failed - lends nothing until it is recapitalised";
        if (lendsOnlyToKeepBorrowersGoing()) return "under its minimum - lends only to keep its borrowers going";
        double g = lendingGrowthLimit();
        if (Double.isInfinite(g)) return "lends freely";
        return String.format("rebuilding capital - new lending may grow a borrower's debt %.2f%% this month", g * 100);
    }

    /*
     * NO LARGE-EXPOSURE LIMIT, AND THAT IS DECIDED (0.7.8, round 4). Tried
     * 2026-09-23 on Basel's large-exposures rule - at most 25% of Tier 1
     * capital in one counterparty (BCBS, "Supervisory framework for measuring
     * and controlling large exposures", 2014) - with the rest of a loan past
     * it syndicated abroad at the loan's own rate, and a sector counted as one
     * connected borrower. Over the eight default seeds it sent 99% of the
     * businesses' borrowing abroad, put the interest paid abroad at 9-14% of
     * GDP a year and prices at up to 3.9 times their founding level, and left
     * the bank an arranger with $16-120M of equity; it failed 101 times.
     * Removed (Jerus, 2026-09-24: "Drop syndication, keep quarterly") because
     * a sector is many firms - the premise its partial defaults are built on
     * (BusinessDebtManager.defaultProbability()) - and Basel's rule is for a
     * firm or a group tied by control, not an industry.
     * It stays the default. LE1 (2026-12-02) offers the limit as a dial,
     * BankRules.Dial.LARGE_EXPOSURE, held against firms and the groups that
     * control them rather than an industry: LargeExposures, an industry's
     * debt owed by its firms as the Census measures their sizes.
     */

    /* ------------------------------- the save ------------------------------- */

    /**
     * The allowance, book by book (0.7.8): each sector's name, and
     * HOUSEHOLD_BOOK for the families, to {the allowance, what it held when
     * the month opened, what the month wrote off, and whether it is in
     * trouble - 1 or 0 for a sector, the debt in trouble for the families -
     * and, for a sector since 0.7.8, the share of its book in stage 2}.
     * A stock and four things about the month, none of which the end of a
     * month can give back.
     */
    public java.util.Map<String, double[]> allowanceToSave() {
        java.util.Map<String, double[]> out = new java.util.LinkedHashMap<>();
        java.util.Set<String> keys = new java.util.LinkedHashSet<>(sectorAllowance.keySet());
        keys.addAll(openingSectorAllowance.keySet());
        keys.addAll(writtenOffBySector.keySet());
        keys.addAll(sectorsWatched);
        keys.addAll(stageTwoShares.keySet());
        for (String k : keys) {
            out.put(k, new double[]{ sectorAllowance.getOrDefault(k, 0.0),
                    openingSectorAllowance.getOrDefault(k, 0.0),
                    writtenOffBySector.getOrDefault(k, 0.0),
                    sectorsWatched.contains(k) ? 1 : 0,
                    stageTwoShares.getOrDefault(k, 0.0) });
        }
        out.put(HOUSEHOLD_BOOK, new double[]{ householdAllowance, openingHouseholdAllowance,
                householdWrittenOff, householdWatchedDebt });
        return out;
    }

    /** ...and back. @return false for a save from before 0.7.8, which carries none - Game sets one up (openAllowance()). */
    public boolean restoreAllowance(java.util.Map<String, double[]> saved) {
        if (saved == null) return false;
        sectorAllowance.clear();
        openingSectorAllowance.clear();
        writtenOffBySector.clear();
        sectorsWatched.clear();
        stageTwoShares.clear();
        householdAllowance = openingHouseholdAllowance = householdWrittenOff = householdWatchedDebt = 0;
        for (java.util.Map.Entry<String, double[]> e : saved.entrySet()) {
            double[] v = e.getValue();
            if (e.getKey() == null || v == null || v.length < 4) continue;
            if (HOUSEHOLD_BOOK.equals(e.getKey())) {
                householdAllowance = v[0];
                openingHouseholdAllowance = v[1];
                householdWrittenOff = v[2];
                householdWatchedDebt = v[3];
                continue;
            }
            if (v[0] != 0) sectorAllowance.put(e.getKey(), v[0]);
            if (v[1] != 0) openingSectorAllowance.put(e.getKey(), v[1]);
            if (v[2] != 0) writtenOffBySector.put(e.getKey(), v[2]);
            if (v[3] != 0) sectorsWatched.add(e.getKey());
            // An older 0.7.8 save carried the flag alone: the whole book, or none of it.
            double share = v.length >= 5 ? v[4] : (v[3] != 0 ? 1 : 0);
            if (share != 0) stageTwoShares.put(e.getKey(), share);
        }
        openingAllowance = sum(openingSectorAllowance) + openingHouseholdAllowance;
        return true;
    }

    private static double sum(java.util.Map<String, Double> m) {
        double s = 0;
        for (double v : m.values()) s += v;
        return s;
    }

    /**
     * The record the target and the owners' year are struck from (0.7.8):
     * the months recorded, the worst year, the rings of provisions and of
     * the weighted book, the owners' month count and the rings of dividends
     * and buybacks; and the capital plan's three since BKH1 - on it or not,
     * its adequate closes, the month last struck. An older save carries none:
     * a bank with no record, which holds the standard buffer until it has
     * lived a year, and a plan its own books say (initializePayoutStance()).
     */
    public double[] capitalRecordToSave() {
        double[] out = new double[CAPITAL_RECORD + 3];
        int i = 0;
        out[i++] = lossMonths;
        out[i++] = worstLossRate;
        out[i++] = payoutMonths;
        for (double[] ring : new double[][] { lossRing, riskRing, dividendRing, buybackRing }) {
            System.arraycopy(ring, 0, out, i, ring.length);
            i += ring.length;
        }
        out[i++] = restoring ? 1 : 0;
        out[i++] = adequateCapitalMonths;
        out[i] = payoutStanceMonth;
        return out;
    }

    /** The capital record's length before the capital plan's three (BKH1). */
    static final int CAPITAL_RECORD = 3 + 4 * YEAR_MONTHS;

    public void restoreCapitalRecord(double[] in) {
        restoring = false;
        adequateCapitalMonths = 0;
        payoutStanceMonth = Integer.MIN_VALUE;
        payoutStanceMissing = in == null || in.length == CAPITAL_RECORD;
        if (in == null || (in.length != CAPITAL_RECORD && in.length != CAPITAL_RECORD + 3)) return;
        int i = 0;
        lossMonths = (int) Math.round(in[i++]);
        worstLossRate = in[i++];
        payoutMonths = (int) Math.round(in[i++]);
        for (double[] ring : new double[][] { lossRing, riskRing, dividendRing, buybackRing }) {
            System.arraycopy(in, i, ring, 0, ring.length);
            i += ring.length;
        }
        if (in.length == CAPITAL_RECORD) return;
        restoring = in[i++] != 0;
        adequateCapitalMonths = (int) in[i++];
        payoutStanceMonth = (int) in[i];
    }

    /**
     * THE MONTH'S STATEMENT LINES (0.7.8), for the save. Every flow startMonth()
     * clears, in a fixed order the reader keeps: a reloaded city's Income
     * page read nothing but zeroes until a month was played, because a flow
     * cannot be reconstructed from the state a month ended in. Restoring
     * them moves nothing - the next startMonth() clears them as it clears the
     * live city's, and what next month's tax and dividend read is carried
     * separately (profitLastMonth, lateProfit()). New lines go on the end.
     */
    public double[] monthLinesToSave() {
        return new double[]{
                interestEarned, internalInterest, writeOffs, payroll, upkeep,
                lentToHouseholds, repaidByHouseholds, fundingCost, placementIncome,
                depositInterestToHouseholds, depositInterestToSectors, depositInterestToForeign,
                capitalInjected, capitalFromHome, dividendsPaid, tradingIncome, markChange,
                paperGains, paperBoughtFromHouseholds, paperSoldToCentralBank, paperBoughtFromCentralBank,
                accountFees, loanFeesPaid, loanFeesOwed,
                hotMoneyIn, hotMoneyOut, carryLent, carryRepaid, carryInterest,
                bailoutReceived, foundingSettlement, resolutionLossThisMonth, taxPaid,
                openingEquity, carriedLate, chosenDepositRate, depositPayoutHeld ? 1 : 0,
                allowanceUsed, sharesBoughtBack, sharesIssued, openingAllowance,
                payoutProfit, payoutExcess, payoutOverTarget,
                // 0.7.9's: the interest by who paid it, the treasury's
                // buybacks, and whether these are a month's at all.
                interestFromBusinesses, interestFromCity, interestFromHouseholds, discountAccreted,
                treasuryBuybackGain, monthKnown ? 1 : 0,
                // 0.7.12's: its bonds' month.
                bondGains, underwritingFees, interestFromBonds,
                // 0.7.14's: the hole it failed with, and the city's capital.
                shortfallThisMonth, preferredIn, preferredOut, preferredDividendsThisMonth,
                preferredAccruedThisMonth, warrantsBoughtBackThisMonth, ownersWiped, preferredCancelled,
                repaymentRaisedThisMonth,
                // 0.7.19's: the branches' operating cost inside upkeep, and the customers.
                operatingCost, customers,
                // BK1's: the bank's share of a reopened line's discount, re-struck.
                discountRestruck, windowOwedCost,
                // HO1's: the home mortgages' month.
                homeLent, homeRepaid, homeInterest, homeWrittenOff,
                // BWP1's: the past-due increment on the window's principal.
                windowPastDueCost,
                // LP1's: the loans it sold, the month's.
                packageGains, servicingFees, passedInterest, passedLosses };
    }

    /** ...and back. Nothing on an older save, whose Profit page reads zero for a month as it always did. */
    public void restoreMonthLines(double[] v) {
        windowOwedCost = windowPastDueCost = 0;
        homeLent = homeRepaid = homeInterest = homeWrittenOff = 0;
        packageGains = servicingFees = passedInterest = passedLosses = 0;
        if (v == null || v.length < 44) return;
        int i = 0;
        interestEarned = v[i++]; internalInterest = v[i++]; writeOffs = v[i++]; payroll = v[i++]; upkeep = v[i++];
        lentToHouseholds = v[i++]; repaidByHouseholds = v[i++]; fundingCost = v[i++]; placementIncome = v[i++];
        depositInterestToHouseholds = v[i++]; depositInterestToSectors = v[i++]; depositInterestToForeign = v[i++];
        capitalInjected = v[i++]; capitalFromHome = v[i++]; dividendsPaid = v[i++]; tradingIncome = v[i++]; markChange = v[i++];
        paperGains = v[i++]; paperBoughtFromHouseholds = v[i++]; paperSoldToCentralBank = v[i++]; paperBoughtFromCentralBank = v[i++];
        accountFees = v[i++]; loanFeesPaid = v[i++]; loanFeesOwed = v[i++];
        hotMoneyIn = v[i++]; hotMoneyOut = v[i++]; carryLent = v[i++]; carryRepaid = v[i++]; carryInterest = v[i++];
        bailoutReceived = v[i++]; foundingSettlement = v[i++]; resolutionLossThisMonth = v[i++]; taxPaid = v[i++];
        openingEquity = v[i++]; carriedLate = v[i++]; chosenDepositRate = v[i++]; depositPayoutHeld = v[i++] != 0;
        allowanceUsed = v[i++]; sharesBoughtBack = v[i++]; sharesIssued = v[i++];
        openingAllowance = v[i++];
        payoutProfit = v[i++]; payoutExcess = v[i++]; payoutOverTarget = v[i++];
        // A 0.7.8 save's lines are a month's; its interest by who paid it
        // reads nothing until the next month is played.
        monthKnown = true;
        if (v.length < 50) return;
        interestFromBusinesses = v[i++]; interestFromCity = v[i++]; interestFromHouseholds = v[i++];
        discountAccreted = v[i++]; treasuryBuybackGain = v[i++];
        monthKnown = v[i++] != 0;
        // ...and 0.7.12's; an older save's bonds' month is nothing.
        if (v.length < 53) return;
        bondGains = v[i++]; underwritingFees = v[i++]; interestFromBonds = v[i++];
        // ...and 0.7.14's; an older save's city put nothing in this way.
        if (v.length < 61) return;
        shortfallThisMonth = v[i++]; preferredIn = v[i++]; preferredOut = v[i++];
        preferredDividendsThisMonth = v[i++]; preferredAccruedThisMonth = v[i++];
        warrantsBoughtBackThisMonth = v[i++]; ownersWiped = v[i++]; preferredCancelled = v[i++];
        repaymentRaisedThisMonth = v.length > i ? v[i++] : 0;
        // ...and 0.7.19's; an older save's upkeep was its repairs alone, and
        // its customers are counted again with the next month's fees.
        operatingCost = v.length > i ? v[i++] : 0;
        customers = v.length > i ? v[i++] : 0;
        // ...and BK1's; an older save's month re-struck nothing.
        discountRestruck = v.length > i ? v[i++] : 0;
        windowOwedCost = v.length > i ? v[i++] : 0;
        // ...and HO1's; an older save's city lent on no home mortgage.
        homeLent = v.length > i ? v[i++] : 0;
        homeRepaid = v.length > i ? v[i++] : 0;
        homeInterest = v.length > i ? v[i++] : 0;
        homeWrittenOff = v.length > i ? v[i++] : 0;
        // ...and BWP1's; an older save's window charged no increment on its principal.
        windowPastDueCost = v.length > i ? v[i++] : 0;
        // ...and LP1's; an older save's bank had sold no loans.
        packageGains = v.length > i ? v[i++] : 0;
        servicingFees = v.length > i ? v[i++] : 0;
        passedInterest = v.length > i ? v[i++] : 0;
        passedLosses = v.length > i ? v[i] : 0;
    }

    /* ------------------------------- reading ------------------------------- */

    public double getCash()               { return cash; }
    public double getDeposits()           { return deposits; }
    public double getBranches()           { return branches; }
    public double getSectorBook()         { return sectorBook; }
    public double getCityBook()           { return cityBook; }
    public double getHouseholdBook()      { return householdBook; }
    public double getInterestEarned()     { return interestEarned; }
    public double getWriteOffs()          { return writeOffs; }
    public double getPayroll()            { return payroll; }
    public double getUpkeep()             { return upkeep; }
    public double getLentToHouseholds()   { return lentToHouseholds; }
    public double getRepaidByHouseholds() { return repaidByHouseholds; }

    /**
     * The month's profit: interest earned, less the cost of the money, less the
     * loans that died, less the cost of running the place.
     *
     * The funding cost is new and is the line that makes this a business rather
     * than a machine that prints interest. Before it, a bank could lend without
     * limit and every dollar of it was pure margin.
     */
    public double getNetIncome() {
        return profitBeforeTax() - taxPaid;
    }

    /* =====================================================================
       THE BRANCHES, BY THEIR CUSTOMERS (0.7.19)

       Jerus: "bank branch i think should be customers perhaps, but make it be
       sustainable even if just account fees, aka one branch maintence and
       operating costs should be less than the revenue it makes of fees for
       that specific branch, that should always be true." And on the founding
       branch, "First branch exempt": "The founding branch is the city's
       charter and stays open. Every later branch opens only while its
       customers' fees would cover it, and closes when they don't."

       WHAT IT REPLACED. A branch opened past BUILD_AT_STRAIN, when the book it
       would carry paid its staff (branchWouldPayForItself()), and closed when
       the book had not kept its branches' staff for BRANCH_CLOSE_MONTHS
       (0.7.11). Branches followed the LENDING, because a branch reached
       DEPOSITS_PER_BRANCH of the savings; with savings reaching the bank
       online they follow the CUSTOMERS.

       THE RULE, every branch but the first:
         customers  the households paying the month's account fee (Game sets
                    them with the fees: HouseholdBalance.totalAccountFees()
                    over the fee), shared evenly over the branches;
         its fees   the month's account fees over the branches - the only fee
                    the model charges a customer as such (a household's
                    LOAN_FEE is a fee on a loan, and came to nothing in the
                    measured cities; a business's is on a business);
         its cost   what a LATER branch cost last month - its share of the
                    payroll and the repairs, and its template's operating
                    cost (laterBranchCost()); the charter's is the same less
                    the operating cost it is exempt from (below).
         OPENING    another branch only while there are customers for it -
                    more than CUSTOMERS_PER_BRANCH for each branch standing -
                    and the month's fees would still cover every branch with
                    it at what each carries: fees >= the charter's cost +
                    branches x a later branch's (wantsBranch()).
         CLOSING    whenever the month's fees do not cover the branches
                    standing, as many close at once as it takes: down to the
                    most the fees cover, the charter at its cost and the rest
                    at a later branch's, never the first (branchesToClose()).
       Both read the month's own fees - struck before the planner runs - and
       the cost the month before struck, which is the latest there is before
       this month's wages are set; and both count the branches STANDING, as
       the city's buildings count them (Game passes the count), not the
       count the bank last refreshed - so a branch that opened last month is
       a branch, and one placed by hand is closed before its staff are paid.

       DECIDED ON LAST MONTH'S COST, CLOSED THE NEXT MONTH. Jerus, 2026-09-30,
       "Accept the lag": the rule keeps a branch on last month's cost, and the
       payroll this month pays is struck on this month's wages, after the rule
       has run. So a month whose wages rise can find the fees short of the
       branches it kept - in the schools ensemble, 11 of the 13,646 months its
       eight seeds stood more than one branch, the least at 0.958 of their
       cost (measured on the round's second revision, the build as it
       ships) - and the next month's rule closes the branch that no longer
       pays. No margin is added for the month's wage move: none could be
       sourced. So the fees cover the branches as the rule last read them,
       not in every month without exception.

       THE FIRST BRANCH IS THE CITY'S CHARTER. A founding village of 59
       fee-paying households pays $708 a month for a branch that costs
       $180,800 (the round's notes, measured on 0.7.18), and a default city
       needs 150 years to reach the 13,000 a branch needs, so no rule that
       held the first branch to its fees could have a bank in it. The first
       stands however few customers it has - as the last branch never closed
       under the 0.7.11 rule - and every branch after it answers to its
       customers' fees, on last month's cost.

       ...AND PAYS NO OPERATING COST. Jerus, 2026-09-30, "Exempt first branch":
       the charter pays its staff and its repairs, not its template's upkeep,
       as it is exempt from the fee rule; every later branch pays all three.
       The upkeep - 190 a month in founding thousands - was what failed the
       young bank: with it, a village's charter lost $287k a month against
       $80k and ran through its founding capital by month 119-128 in six of
       the default ensemble's eight seeds (the round's notes). Branches are a
       COUNT on the Commercial Bank's stack, not buildings with names, so the
       exempt one is not a particular building: of the branches standing, one
       is the charter, and the bank pays the operating cost of the rest
       (EconomyManager.bankOperatingCost()). A save carries the count, so a
       loaded city exempts the same one; the rule never closes below it.
       ===================================================================== */

    /**
     * The customers one branch serves: 16,000, TD's clients per branch - "approximately 16 million clients in Canadian Personal and Business banking" through "more than 1,000 branches" (TD, corporate information, as of April 30 2026).
     *
     * A bank's clients per branch rather than Canada's households per branch
     * (14,978,941 private households in the 2021 Census over the CBA's 5,460
     * branches of the eight major banks in October 2024: 2,743), because
     * this city has one bank: every household is one of its customers, and
     * what one of its counters serves is what one of a real bank's does. At
     * 2,743 a branch no branch's fees would cover its cost at any account fee
     * a Canadian bank charges (the cost-recovery fee would be $56-58 a month,
     * against RBC's $4-30 - the round's notes).
     */
    public static final double CUSTOMERS_PER_BRANCH = 16_000;

    /**
     * True when the city should be opening another counter: a city with
     * loans and no bank at all always wants its first, the charter; after
     * that, only while there are customers for another and their fees would
     * cover it - see THE BRANCHES, BY THEIR CUSTOMERS.
     */
    public boolean wantsBranch() { return wantsBranch(branches); }

    /** ...counting these branches standing - see THE BRANCHES, BY THEIR CUSTOMERS. */
    public boolean wantsBranch(double standing) {
        /*
         * A COUNTER CANNOT FIX A SHORTAGE OF SAVINGS.
         *
         * Capacity is the tighter of two limits, and only one of them is a
         * building. When it is the DEPOSITS that bind, another branch buys the
         * city nothing at all - capacity stays exactly where it was - and an
         * advisor that built one anyway would be putting up bank branches
         * because the city is poor. Which is what it did: a young city's
         * deposits are small, so its capacity was small, so its strain was
         * enormous, and MiningCheck's control city quietly grew a second bank
         * whose five hundred jobs came out of the foundry's shift.
         *
         * bookAnotherBranchWouldCarry() was zero in exactly that case, so it was
         * one question rather than two - until 0.7.19, when a branch stopped
         * reaching savings at all and the test became its customers' fees (THE
         * BRANCHES, BY THEIR CUSTOMERS).
         */
        /*
         * A FAILED BANK NEEDS CAPITAL, NOT COUNTERS.
         *
         * While it is frozen its capacity is zero, so its strain is infinite,
         * so every strain test of the time said "build another branch" - and
         * it did, 2,190 of them, none of which could help, each of which took
         * capital from shareholders and jobs from the city. Branches were for
         * gathering deposits then, and are for customers since 0.7.19; a bank
         * that may not lend has no use for more of them either way.
         */
        if (inResolution) return false;
        /*
         * ...AND A BANK UNDER ITS MINIMUM NEEDS CAPITAL, NOT COUNTERS EITHER
         * (0.7.11, round 2). The trap branchWouldPayForItself() described (the
         * 0.7.7 test, gone since 0.7.19) was still open. A bank under its
         * minimum is bound by its capital, so its strain is past 1 and every
         * branch it opens is worth the PAID_IN_PER_BRANCH the opening brings
         * (capacityWith()). The book test of the time then passed whenever
         * the book it had kept its staff: the owners were recapitalising a
         * bank one building at a time. A bank
         * under its minimum is put back by its owners (issuesOwnShares())
         * or the city (recapitalisationNeeded()), not by building branches.
         * The minimum is the larger of the two, the leverage one included.
         */
        if (lendsOnlyToKeepBorrowersGoing()) return false;
        if (standing <= 0) return getWeightedBook() > 0;
        return customersForAnother(standing) && feesWouldCoverAnother(standing);
    }

    /** Whether there are customers for another branch: more than CUSTOMERS_PER_BRANCH for every branch standing. */
    public boolean customersForAnother() { return customersForAnother(branches); }
    public boolean customersForAnother(double standing) {
        return customers > standing * CUSTOMERS_PER_BRANCH;
    }

    /**
     * Whether the month's fees would still cover every branch with one more,
     * at what each carries (revised 0.7.19): the charter's cost and a later
     * branch's for each of the rest - fees >= (branches + 1) x a later
     * branch's cost, less the operating cost the charter is exempt from.
     * False with nothing known to cost yet.
     */
    public boolean feesWouldCoverAnother() { return feesWouldCoverAnother(branches); }
    public boolean feesWouldCoverAnother(double standing) {
        double cost = laterBranchCost();
        return cost > 0 && accountFees + lastUpkeepPerLater >= (standing + 1) * cost + newBranchExtra();
    }

    /**
     * What a LATER branch cost last month (revised 0.7.19): a branch's share
     * of the payroll and the repairs, and the operating cost each branch but
     * the charter carries. The charter's cost is this less that operating
     * cost. The same as runningCostPerBranch() for a bank whose branches all
     * paid alike.
     */
    /*
     * THE NEW BRANCH'S OWN CREW (QN1, 2026-11-19; docs/queue/QN1.md, REV-R2e-6 finding 4). A later branch's cost C is
     * what the standing branches paid last month; a branch opened now may open on another recipe (a city founded the
     * 1900 way rejects a machine the standing branches have, and hires the clerks it replaced), costing C_new. With N
     * branches standing and the charter's exemption E the opening gate asks fees >= N x C + C_new - E: the new crew once,
     * on the one branch that would have it. The branches standing, their closures (branchesTheFeesCover()) and the
     * book's costs keep C. R2e's first repair multiplied the difference by N + 1.
     */
    private transient java.util.function.DoubleSupplier newBranchExtra;

    /** The investors hand in C_new - C for the branch they would open (BusinessInvestment.newBranchExtra()); null for none. */
    public void setNewBranchExtra(java.util.function.DoubleSupplier extra) { newBranchExtra = extra; }

    /** C_new - C: what a new branch's own crew costs over a later branch's cached cost; 0 with none handed in. */
    double newBranchExtra() { return newBranchExtra == null ? 0 : newBranchExtra.getAsDouble(); }

    /** C_new: what the branch opened next would cost a month, a later branch's cost and its own crew's difference; 0 with nothing known to cost. */
    public double newBranchCost() {
        double cost = laterBranchCost();
        return cost > 0 ? cost + newBranchExtra() : cost;
    }

    public double laterBranchCost() {
        return branches > 0 ? (lastPayroll + lastUpkeep - lastOperating) / branches + lastUpkeepPerLater : 0;
    }

    /** What one branch takes in fees this month: the month's account fees over the branches standing. Nothing with none. */
    public double feesPerBranch() { return branches > 0 ? accountFees / branches : 0; }

    /** ...and another branch would, with it standing: the fees over one more. */
    public double feesPerBranchWithAnother() { return feesPerBranchWithAnother(branches); }
    public double feesPerBranchWithAnother(double standing) { return accountFees / (Math.max(0, standing) + 1); }

    /** The share of the actual account-fee pool a lot of new branches would have to cover its operation. */
    double feesForNewBranches(long standing, long added) {
        return added * (accountFees / (Math.max(0, standing) + (double) added));
    }

    /** The customers one branch serves this month: the customers over the branches standing. */
    public double customersPerBranch() { return branches > 0 ? customers / branches : 0; }

    /**
     * The most branches the month's fees cover at what each cost last month:
     * the charter at its cost, the rest at a later branch's (revised 0.7.19) -
     * n of them cost n later branches less the charter's exempt operating
     * cost - whole. The first branch is the charter, so never under one;
     * unbounded with nothing known to cost.
     */
    public double branchesTheFeesCover() {
        double cost = laterBranchCost();
        if (!(cost > 0)) return Double.MAX_VALUE;
        return Math.max(1, Math.floor((accountFees + lastUpkeepPerLater) / cost));
    }

    /**
     * How many branches close this month (0.7.19): every one past what the
     * month's fees cover, at once, and never the first. The branch rule's
     * closing half - see THE BRANCHES, BY THEIR CUSTOMERS.
     */
    public int branchesToClose() { return branchesToClose(branches); }

    /** ...counting these branches standing. */
    public int branchesToClose(double standing) {
        if (standing <= 1 || inResolution) return 0;
        return (int) Math.max(0, standing - branchesTheFeesCover());
    }

    /**
     * Why no branch is opening, in the investment advisor's words (0.7.19),
     * or null when one would.
     */
    public String branchHoldReason() { return branchHoldReason(branches); }
    public String branchHoldReason(double standing) {
        MoneyText reason = branchHoldText(standing);
        return reason == null ? null : reason.render();
    }

    MoneyText branchHoldText(double standing) {
        if (inResolution) return MoneyText.text("the bank has failed - it needs capital, not counters");
        if (lendsOnlyToKeepBorrowersGoing()) return MoneyText.text("the bank is under its minimum - it needs capital, not counters");
        if (standing <= 0) return getWeightedBook() > 0 ? null : MoneyText.text("nobody is borrowing yet");
        if (!customersForAnother(standing)) {
            return MoneyText.text(String.format("%,.0f customers at %,.0f branch%s - a branch serves %,.0f, so there are none for another",
                    customers, standing, standing == 1 ? "" : "es", CUSTOMERS_PER_BRANCH));
        }
        if (!feesWouldCoverAnother(standing)) {
            MoneyText.Writer w = new MoneyText.Writer();
            return w.keep(String.format("another branch's customers would pay %s a month in fees against the %s a branch costs",
                    w.tenthThousands(feesPerBranchWithAnother(standing)), w.tenthThousands(newBranchCost())));
        }
        return null;
    }

    /** ...and the case for one that would: its customers and its fees against its cost. */
    public String branchOpenReason(double standing) { return branchOpenText(standing).render(); }

    MoneyText branchOpenText(double standing) {
        if (standing <= 0) return MoneyText.text("nowhere in the city to bank - its credit comes from outside, at the window's price");
        MoneyText.Writer w = new MoneyText.Writer();
        return w.keep(String.format("%,.0f customers - another branch's fees of %s a month would cover the %s it costs",
                customers, w.tenthThousands(feesPerBranchWithAnother(standing)), w.tenthThousands(newBranchCost())));
    }

    /* ----------------- a branch whose fees do not cover it is closed (0.7.19) -----------------

       The 0.7.11 rule closed a branch after BRANCH_CLOSE_MONTHS (two years)
       of closed months in which the BOOK had not kept its branches' staff -
       its interest margin and fees against their payroll and upkeep - one a
       month, never the last. It is reconciled into Jerus's rule rather than
       kept beside it: a branch past the first answers to its customers'
       fees alone (branchesToClose()), so a branch the fees cover is not
       closed for a thin month of lending, and one they do not is closed
       that month, not two years on. What it kept stays kept: the last - the
       first, the charter - never closes, and nothing moves on the capital
       (openBranches() counts past branchesCapitalised, so a branch opened
       later where one closed brings no new capital; returning it is the
       payout rule's business, dividendDue()).
       ------------------------------------------------------------------------------------------ */

    /** Closed months in a row the fees have not covered the branches past the first; struck at closeMonth(), carried in lastMonthToSave(). A count for the Bank tab since 0.7.19 - the rule does not wait on it. */
    private int uncoveredMonths;

    /** Whether any branch closes this month: see branchesToClose(). */
    public boolean closesBranch() { return branchesToClose() > 0; }
    public boolean closesBranch(double standing) { return branchesToClose(standing) > 0; }

    /** Closed months in a row the fees have not covered the branches past the first. */
    public int getUncoveredMonths() { return uncoveredMonths; }

    /**
     * Capacity this bank would have with a given number of branches.
     *
     * COUNTING THE CAPITAL THOSE BRANCHES WOULD BRING, which is the difference
     * between a bank that can be founded and one that cannot. A bank with no
     * branches has no capital, and with no capital it can lend nothing, and if
     * this asked what it could lend on the capital it has TODAY then the first
     * branch would always be worth exactly nothing and no city would ever build
     * one. Opening a branch is an equity injection. The funding side does not
     * depend on the count since 0.7.19 - every deposit reaches the bank - so
     * with a branch at all it is everything banked, levered.
     */
    public double capacityWith(double branchCount) {
        double newBranches = Math.max(0, branchCount - branchesCapitalised);
        double equityThen = equity() + newBranches * paidInPerBranch;
        double capital = weightedBookSupportedBy(equityThen);
        double funding = branchCount > 0 ? Math.max(0, deposits)
                * (1 - rules.get(BankRules.Dial.RESERVE_REQUIREMENT)) * LEVERAGE : 0;
        return Math.min(capital, funding);
    }

    /**
     * How much more it could lend before it counts itself full (EASY_STRAIN):
     * what the carry trade may take - and, since 0.7.8, no more than keeps
     * the bank at its own capital target. The carry trade is its capital
     * rule's third desk (WHAT IT LENDS), and the one it rations first:
     * foreigners borrowing to take the money abroad get what the bank can
     * lend and stay at its target, and nothing while it is under it - which
     * is Jerus's "domestic first" read against capital as well as against
     * the book. Measured on capacity alone, a bank sitting in its band could
     * lend the carry trade down to 10% of its weighted book (8% over
     * EASY_STRAIN), under the target it had just paid its owners down to.
     */
    public double headroom() {
        double room = Math.max(0, capacity() * EASY_STRAIN - getWeightedBook());
        if (branches > 0) {
            room = Math.min(room, Math.max(0, Math.max(0, equity()) / capitalTarget() - getWeightedBook()));
            // ...and on the leverage target (0.7.11, round 2): a dollar lent
            // abroad is a dollar of exposure, weighing RISK_CARRY or not.
            room = Math.min(room, Math.max(0, Math.max(0, equity()) / leverageTarget() - exposure()));
        }
        return room;
    }

    /**
     * Growth commitments fit the target even above it (BF1). Defaults are
     * known before the month's loan book settles: remove the losses not
     * covered by that borrower's existing allowance from the capital room.
     * Working-capital lines remain commitments already made.
     *
     * UNDER THE TARGET, THE BAND'S SHARE (MC2, 2026-11-20). Between its
     * minimum and its target the room to the target is none, and BF1's bound
     * read there refused every building's loan and, while the leverage ratio
     * binds, every new mortgage: a bank a loss put in its band lent no growth
     * at all, though its growth limit (lendingGrowthLimit()) allows each
     * borrower a share. BF1's own note has the leverage rule ration insured
     * mortgages "through capitalRoom as before", and "even above it" says the
     * bound was added over the target. So the room has two sides:
     *   - at or over the target, the room to it (BF1, as before), within
     *     headroom();
     *   - under it, the band's share (bandShare()): what the growth limit lets
     *     the book grow this month, on the equity the month's known losses
     *     leave, and never past the growth that takes the bank to its minimum
     *     (REV-MC2 P2: near the target the curve rises without bound, and a
     *     bank lent its whole share there would fall under its minimum, to
     *     lend only to keep borrowers going the next month). Each borrower's
     *     own share (BusinessDebtManager.capitalRoom()) still binds beside it,
     *     and this is the allowance they share; at or under the minimum it is
     *     none, as the growth limit is.
     * A bank over its target on its books - its growth limit none, as the
     * month's rule was struck - that a default not yet on them takes under the
     * target reads BF1's room, none (REV-MC2 P1: the band's share there would
     * grow as the loss did, beside a rule struck unlimited). Its bond bid (BondMarket) reads
     * the same room.
     * Not headroom()'s strain cap under the target: that is the carry trade's
     * room (EASY_STRAIN), which a bank in its band lends nothing.
     */
    public double projectHeadroom() { return growthHeadroom(unsettledCreditLoss()); }

    /** ...once the month's loan book has settled and its losses are on it: headroom() at or over the target, the band's share under it (MC2). */
    public double settledProjectHeadroom() { return growthHeadroom(0); }

    private double growthHeadroom(double loss) {
        if (branches <= 0) return Double.POSITIVE_INFINITY;
        double equityLeft = equity() - loss;
        double toTarget = Math.min(equityLeft / capitalTarget() - getWeightedBook(),
                equityLeft / leverageTarget() - exposure());
        if (toTarget >= 0) return Math.min(headroom(), toTarget);
        return bandShare(equityLeft, Math.min(equityLeft / capitalMinimum() - getWeightedBook(),
                equityLeft / leverageMinimum() - exposure()));
    }

    /** Insured growth consumes exposure, with no risk weight or assumed business-loan mix: the room to the leverage target over it, the band's share under it (MC2, projectHeadroom()). */
    public double leverageHeadroom() { return insuredHeadroom(0); }

    /** The same leverage room before the month's known losses have reached the loan book. */
    public double projectLeverageHeadroom() { return insuredHeadroom(unsettledCreditLoss()); }

    private double insuredHeadroom(double loss) {
        if (branches <= 0) return Double.POSITIVE_INFINITY;
        double equityLeft = equity() - loss;
        double toTarget = equityLeft / leverageTarget() - exposure();
        if (toTarget >= 0) return toTarget;
        return bandShare(equityLeft, equityLeft / leverageMinimum() - exposure());
    }

    /**
     * THE BAND'S SHARE IN MONEY (MC2): the growth limit's share of the book the
     * binding measure counts, as lendingLimit() takes it, on this much equity -
     * RATIONED_GROWTH x x/(1-x) of the exposure while the leverage ratio binds,
     * of the weighted book otherwise - and no more than toMinimum, the room to
     * the minimum on the same measures (BF1's room to the target, at the
     * minimum's ratios). None failed or at the minimum; none while the bank is over
     * its target on its books, its growth limit none, and under it only by
     * the known losses (projectHeadroom()); none if the curve reads the bank at
     * its target, where the room to it is what is left.
     */
    private double bandShare(double equityLeft, double toMinimum) {
        if (isInsolvent() || Double.isInfinite(lendingGrowthLimit())) return 0;
        double g = growthLimitOn(equityLeft);
        if (!(g > 0) || Double.isInfinite(g)) return 0;
        return Math.max(0, Math.min(toMinimum, g * (leverageBinds() ? exposure() : getWeightedBook())));
    }

    private double unsettledCreditLoss() {
        double loss = Math.max(0, householdWrittenOff - householdAllowance);
        for (java.util.Map.Entry<String, Double> e : writtenOffBySector.entrySet()) {
            loss += Math.max(0, e.getValue() - getSectorAllowance(e.getKey()));
        }
        return loss;
    }

    public void setCash(double value) { this.cash = value; }

    public void reset() {
        moneyScale = 1;
        settledWindow = governmentCollateral = windowInterestDue = null;
        largeExposures.reset();
        rules.reset();
        credit.reset();
        restoreFunding(null);
        foreignFundingRate = DebtManager.WORLD_BASE_RATE;
        cash = 0;
        branches = 0;
        uncoveredMonths = 0;
        deposits = 0;
        foreignDeposits = 0;
        sectorBook = 0;
        mortgageBook = 0;
        mortgageWeighted = 0;
        homeMortgageBook = insuredHomeMortgageBook = 0;
        homeLentInsured = homeLentUninsured = 0;
        packages.reset();
        packageGains = servicingFees = passedInterest = passedLosses = 0;
        insuranceClaims = 0;
        bondBook = bondWeighted = bondFace = 0;
        carryBook = 0;   // HBS1: the last city's carry lending stood in the new one's opening capital, till its first month re-read the book
        exposures.clear();
        concentrationMarginal.clear();
        concentrationHerfindahl = concentrationAddOn = concentrationExposure = 0;
        cityBook = 0;
        unearnedDiscount = 0;
        householdBook = 0;
        homeWrittenOff = 0;
        sectorWeighted = 0;
        cityWeighted = 0;
        householdWeighted = 0;
        householdDeposits = 0;
        sectorDeposits = 0;
        fundingRate = 0;
        depositRate = 0;
        depositPayoutHeld = false;
        chosenDepositRate = 0;
        lastWindowShare = 1;
        lastRunningCost = 0;
        lastKept = 0;
        pricedMonths = 0;
        java.util.Arrays.fill(costRing, 0);
        java.util.Arrays.fill(costBookRing, 0);
        struckProfit = carriedLate = restoredLate = 0;
        closedThisMonth = false;
        branchesCapitalised = 0;
        inResolution = false;
        restoring = false;
        adequateCapitalMonths = 0;
        payoutStanceMonth = Integer.MIN_VALUE;
        payoutStanceMissing = false;
        failures = 0;
        taxPaid = 0;
        profitLastMonth = 0;
        internalInterest = 0;
        // 0.7.8's: no allowance, no record, no owners' year.
        sectorAllowance.clear();
        openingSectorAllowance.clear();
        writtenOffBySector.clear();
        sectorsWatched.clear();
        stageTwoShares.clear();
        householdAllowance = openingHouseholdAllowance = householdWrittenOff = householdWatchedDebt = 0;
        openingAllowance = allowanceUsed = 0;
        lossMonths = 0;
        worstLossRate = 0;
        payoutMonths = 0;
        for (double[] ring : new double[][] { lossRing, riskRing, dividendRing, buybackRing }) {
            java.util.Arrays.fill(ring, 0);
        }
        // 0.7.9's: no year of statements, no rescues, and - once the month
        // is opened below - lines that are nobody's month.
        for (double[] month : statementRing) java.util.Arrays.fill(month, 0);
        statementsFiled = 0;
        java.util.Arrays.fill(loansBySector, 0);
        java.util.Arrays.fill(interimBySector, 0);
        interimBook = 0;
        bailoutsLifetime = 0;
        monthKnown = false;
        startMonth();
        monthKnown = false;
        // ...and 0.7.13's year of balance sheets, emptied AFTER the month is
        // opened: opening it filed a sheet of nothing, and a year ago starts
        // with the first month the city plays.
        for (double[] month : sheetRing) java.util.Arrays.fill(month, 0);
        sheetsFiled = 0;
        // ...and its equity's two parts (round 2), from nothing: nobody has
        // put anything in, so whatever it holds is not paid in.
        paidInOpening = 0;
        retainedOpening = equity();
        splitKnown = true;
        // ...and 0.7.14's: no preferred, no holes.
        preferred.clear();
        preferredDividendsLifetime = preferredRedeemedLifetime = warrantsBoughtBackLifetime = 0;
        repaymentRaisedThisMonth = repaymentRaisedLifetime = 0;
        repaymentShortLifetime = 0;
        shortfallLifetime = 0;
        month = 0;
    }

    /*
     * NOTE: there is no funding field to carry in a save. Everything on the
     * liability side is derived from the cash position, which already is
     * carried - so the two halves of this balance sheet cannot come back out of
     * step with each other, because there is only one number.
     */

    /**
     * Every figure on the bank's balance sheet, in the new unit.
     *
     * The books are RE-DERIVED each month by Game.refreshBank() from household
     * savings, sector tills and the loan ledgers, so scaling them here is
     * belt-and-braces for the month between the reform and the next refresh -
     * but the cash, the branch scales, the lifetime capital counters and
     * last month's profit are carried, not derived, and would be wrong for ever
     * without this.
     *
     * branches is a COUNT and does not move. Nor do the rates.
     */
    public void redenominate(double scale) {
        moneyScale *= scale;
        packages.redenominate(scale);                    // LP1: the loans it sold, and the buyers' sums on them
        paidInPerBranch      *= scale;
        domesticCapitalScale *= scale;

        foreignWholesale *= scale;
        foreignWholesaleIn *= scale;
        foreignWholesaleOut *= scale;
        foreignMaturing *= scale;
        wholesaleRefused *= scale;
        foreignFundingCost *= scale;
        windowFundingCost *= scale;
        cash              *= scale;
        deposits          *= scale;
        householdDeposits *= scale;
        sectorDeposits    *= scale;
        foreignDeposits   *= scale;
        sectorBook        *= scale;
        mortgageBook      *= scale;
        mortgageWeighted  *= scale;
        homeMortgageBook  *= scale;
        insuredHomeMortgageBook *= scale;
        insuranceClaims   *= scale;
        // ...and its bonds and the book's concentration (0.7.12): money,
        // all but the index and the per-dollar add-ons.
        bondBook          *= scale;
        bondWeighted      *= scale;
        bondFace          *= scale;
        bondGains         *= scale;
        underwritingFees  *= scale;
        packageGains      *= scale;
        servicingFees     *= scale;
        passedInterest    *= scale;
        passedLosses      *= scale;
        // ...and its equity's two parts (0.7.13, round 2), carried not derived.
        paidInOpening     *= scale;
        retainedOpening   *= scale;
        interestFromBonds *= scale;
        concentrationAddOn *= scale;
        concentrationExposure *= scale;
        exposures.replaceAll((k, x) -> new Exposure(x.amount() * scale, x.pd(), x.lgd()));
        cityBook          *= scale;
        householdBook     *= scale;
        sectorWeighted    *= scale;
        cityWeighted       *= scale;
        householdWeighted  *= scale;
        unearnedDiscount   *= scale;
        paperGains         *= scale;
        discountRestruck   *= scale;
        paperBoughtFromHouseholds *= scale; paperBoughtFromFirms *= scale;
        paperSoldToCentralBank *= scale;
        paperBoughtFromCentralBank *= scale;
        // The carry book is re-derived from the stock by refreshBank(), so this
        // looks redundant - and is not. DenominationCheck asserts the reform
        // INSTANT is bit-exact, and at that instant no refresh has run yet: an
        // unscaled book here makes equity() wrong for one moment, which is
        // enough to move the currency and everything downstream of it.
        carryBook          *= scale;
        carryLent          *= scale;
        carryRepaid        *= scale;
        carryInterest      *= scale;

        interestEarned    *= scale;
        internalInterest  *= scale;
        writeOffs         *= scale;
        payroll           *= scale;
        upkeep            *= scale;
        operatingCost     *= scale;
        upkeepPerLater    *= scale;
        lastOperating     *= scale;
        lastUpkeepPerLater *= scale;
        lentToHouseholds  *= scale;
        repaidByHouseholds *= scale;
        homeLent          *= scale;
        homeLentInsured   *= scale;
        homeLentUninsured *= scale;
        homeRepaid        *= scale;
        fundingCost       *= scale;
        windowOwedCost    *= scale;
        windowPastDueCost *= scale;
        placementIncome   *= scale;
        openingEquity     *= scale;
        hotMoneyIn        *= scale;
        hotMoneyOut       *= scale;
        resolutionLossThisMonth *= scale;
        resolutionLossLifetime  *= scale;
        capitalInjected   *= scale;
        capitalFromHome   *= scale;
        dividendsPaid     *= scale;
        securities        *= scale;
        tradingIncome     *= scale;
        markChange        *= scale;
        bailoutReceived   *= scale;
        foundingSettlement *= scale;
        depositInterestToHouseholds *= scale;
        depositInterestToSectors    *= scale;
        depositInterestToForeign    *= scale;
        taxPaid           *= scale;
        profitLastMonth   *= scale;
        // 0.7.7's: the fees, the account fee in today's unit, what landed
        // after the close and the two rings - money, all of them; the
        // struck rates are rates and do not move.
        accountFees       *= scale;
        loanFeesPaid      *= scale;
        loanFeesOwed      *= scale;
        accountFeeBase    *= scale;
        struckProfit      *= scale;
        carriedLate       *= scale;
        restoredLate      *= scale;
        for (double[] ring : new double[][] { costRing, costBookRing }) {
            for (int i = 0; i < ring.length; i++) ring[i] *= scale;
        }
        /*
         * ...AND LAST MONTH'S FIGURES, since 0.7.8. They were left in the old
         * unit on the argument that the branch test only ever divides them by
         * each other (branchWouldPayForItself()), which it did until 0.7.19
         * - so scaling them moves no decision - but any absolute comparison
         * with this month's was a hundredfold out for the month after a
         * reform.
         */
        lastPayroll       *= scale;
        lastUpkeep        *= scale;
        lastInterest      *= scale;
        lastBook          *= scale;
        lastKept          *= scale;
        buybackGains      *= scale;
        // ...and 0.7.8's own: the allowance, book by book, as it stands, as
        // the month opened it and as it was written off; what it covered;
        // the shares bought back and issued; and the rings of provisions,
        // weighted book, dividends and buybacks. The worst year is a rate.
        sectorAllowance.replaceAll((k, v) -> v * scale);
        openingSectorAllowance.replaceAll((k, v) -> v * scale);
        writtenOffBySector.replaceAll((k, v) -> v * scale);
        // The recorded principal, assets and book values sit beside the loss-given-default ratios.
        for (double[] reading : allowanceReadings.values()) {
            reading[0] *= scale;
            reading[1] *= scale;
            if (reading.length >= 3) reading[2] *= scale;
            if (reading.length >= 6) reading[4] *= scale;
        }
        householdAllowance        *= scale;
        openingHouseholdAllowance *= scale;
        householdWrittenOff       *= scale;
        homeWrittenOff            *= scale;
        householdWatchedDebt      *= scale;
        payoutProfit              *= scale;
        payoutExcess              *= scale;
        payoutOverTarget          *= scale;
        openingAllowance          *= scale;
        allowanceUsed             *= scale;
        sharesBoughtBack          *= scale;
        sharesIssued              *= scale;
        for (double[] ring : new double[][] { lossRing, riskRing, dividendRing, buybackRing }) {
            for (int i = 0; i < ring.length; i++) ring[i] *= scale;
        }
        // ...and 0.7.9's: the interest by who paid it, the treasury's
        // buybacks, an older save's opened allowance, the city's rescues,
        // and the year of statements - every line of it money.
        interestFromBusinesses    *= scale;
        interestFromCity          *= scale;
        interestFromHouseholds    *= scale;
        homeInterest              *= scale;
        discountAccreted          *= scale;
        treasuryBuybackGain       *= scale;
        allowanceOpened           *= scale;
        bailoutsLifetime          *= scale;
        for (double[] month : statementRing) {
            for (int i = 0; i < month.length; i++) month[i] *= scale;
        }
        // ...and 0.7.13's: the year of balance sheets, every line of which is
        // money, and the loans by sector the last refresh set.
        for (double[] month : sheetRing) {
            for (int i = 0; i < month.length; i++) month[i] *= scale;
        }
        for (int i = 0; i < loansBySector.length; i++) {
            loansBySector[i] *= scale;
            interimBySector[i] *= scale;
        }
        interimBook *= scale;
        // ...and 0.7.14's: the hole, the city's preferred - its par, the
        // dividend cap a share and the warrants' strike - and its record.
        shortfallThisMonth *= scale;
        shortfallLifetime *= scale;
        for (Preferred p : preferred) {
            p.par *= scale;
            p.arrears *= scale;
            p.capPerShare *= scale;
            p.strike *= scale;
        }
        repaymentRaisedThisMonth *= scale;
        repaymentRaisedLifetime *= scale;
        preferredIn *= scale; preferredOut *= scale;
        preferredDividendsThisMonth *= scale; preferredAccruedThisMonth *= scale;
        warrantsBoughtBackThisMonth *= scale; ownersWiped *= scale; preferredCancelled *= scale;
        preferredDividendsLifetime *= scale; preferredRedeemedLifetime *= scale; warrantsBoughtBackLifetime *= scale;
    }


    /** Restores the currency scale used by arithmetic tolerances. */
    void seedMoneyTolerance(double unit) { moneyScale = 1 / unit; }

    /** Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit over the expected price level they are struck at, every month (Game.restrikeMoneyConstants()). See Denomination. */
    public void seedConstants(double unit) {
        paidInPerBranch      = PAID_IN_PER_BRANCH / unit;
        domesticCapitalScale = DOMESTIC_CAPITAL_SCALE / unit;
        accountFeeBase       = ACCOUNT_FEE / unit;
    }

    /* =====================================================================
       WHAT THE BANK TAB READS (0.7.9)

       Jerus: "a redesign of the bank UI info, cause when you click on bank
       you dont even see all the relevant stuff, lets make banks realistic."
       The tab opens on whether the bank is healthy and why - a sentence, a
       scorecard, and the ladder of its rates from the policy rate to what
       each borrower pays - with its profit, its lending, its funding and its
       capital behind it.

       EVERY FIGURE IT PRINTS IS A GETTER, here or above, because the
       interface is a separate package and a figure a screen works out for
       itself is a figure nothing checks. The old tab worked these out for
       itself: the funding limit; how much of the city's savings its
       branches reach, from the founding-dollar constants - a hundred times
       out after a currency reform; what another branch adds, and the book
       spilling past comfortable; a weight table with no term and no desk,
       which did not foot; the equity's movement without the founding
       settlement; and, elsewhere, each company's share on the desk
       (Equity.deskShare()), the history's statistics (HistorySave) and the
       rescue's guard (Game.canResolveBank() since 0.7.14, which asks no cash).
       What it needed that nothing kept - last month's statement, the last
       twelve months', the interest by who paid it - is kept here and saved.

       BankCheck (13) asserts the three that carry arithmetic: the ladder's
       parts add up to prime, the weight table foots to getWeightedBook(),
       and the equity's movement leaves nothing unexplained. Since 0.7.13
       it asserts the Balance sheet page's too: its lines foot this month
       and a year ago, and paid in and retained add up to its equity (the
       sub-sections "its balance sheet" and "its equity, in two parts").
       ===================================================================== */

    /* ---------------------- the interest, by who paid it ---------------------- */

    /**
     * The month's interest by who paid it: the businesses, the city's coupons,
     * the families' credit lines, and the discount on the city's paper as it
     * is earned. With the carry trade's (getCarryInterest()) and its
     * reserves' at the central bank (getPlacementIncome()) they are the whole
     * of interestIncome() in a played city; a fixture's takeInterest() is on
     * no book in particular. Flows, cleared at the top of the month and saved
     * with its lines.
     */
    private double interestFromBusinesses, interestFromCity, interestFromHouseholds, discountAccreted;

    /**
     * The businesses' interest and the city's coupons, settled together: the
     * same cash and income as takeInterest() on their sum, to the bit, and
     * each kept by who paid it. Game's one call.
     */
    public void takeInterest(double fromCity, double fromBusinesses) {
        double amount = fromCity + fromBusinesses;
        if (amount <= 0) return;
        cash += amount;
        interestEarned += amount;
        internalInterest += amount;
        interestFromCity += fromCity;
        interestFromBusinesses += fromBusinesses;
    }

    /** What the businesses paid it in interest this month. */
    public double getInterestFromBusinesses() { return interestFromBusinesses; }
    /** ...the city, in coupons on the paper the bank holds. */
    public double getInterestFromCity()       { return interestFromCity; }
    /** ...the families, on their credit lines. */
    public double getInterestFromHouseholds() { return interestFromHouseholds; }
    /** ...and the discount on the city's paper it earned this month, which no cash carries. */
    public double getDiscountAccreted()       { return discountAccreted; }

    /* --------------------- what moved it between two presses --------------------- */

    /**
     * What the treasury buying its paper back gained the bank (negative: lost
     * it) since the month opened. It happens between two presses, so it is in
     * no month's income statement (sellPaperBack()), and the equity's
     * movement names it. A flow, saved with the month's lines.
     */
    private double treasuryBuybackGain;
    public double getTreasuryBuybackGain() { return treasuryBuybackGain; }

    /**
     * The allowance a save from before 0.7.8 was given on load
     * (openAllowance()): its equity fell by it between two presses. Cleared
     * with the month and not saved - a save taken after it carries the
     * allowance itself.
     */
    private double allowanceOpened;
    public double getAllowanceOpened() { return allowanceOpened; }

    /**
     * What the city has put into it in rescues over its life - resolutions
     * since 0.7.14 (takeResolutionCapital()), gifts before - carried in the
     * solvency record since 0.7.9; a save from before counts from its load.
     */
    private double bailoutsLifetime;
    public double getBailoutsLifetime() { return bailoutsLifetime; }

    /**
     * True once the month's lines are a month's: one played, or lines a save
     * carried. A new bank, or a save from before 0.7.8, opens on lines that
     * are nobody's month - the tab says so rather than articulating them,
     * and the year of statements does not file them.
     */
    private boolean monthKnown;
    public boolean isMonthKnown() { return monthKnown; }

    /* --------------------------- its year of statements --------------------------- */

    /**
     * The lines of a month's statement the Bank tab sets beside last month's
     * and adds up over a year, every one money: the interest and who paid
     * it; what savers and the window were paid; fees and their three kinds;
     * provisions and write-offs; the desk and the city's paper; what it
     * earned before provisions and costs (revenue()); its costs; profit,
     * tax and what it kept; what it paid out, raised and retained - and two
     * stocks as the month ended, the book and the equity, which the year's
     * ratios average rather than add. New lines go on the end.
     */
    public enum Line {
        INTEREST, FROM_BUSINESSES, FROM_HOUSEHOLDS, FROM_CITY, FROM_CARRY, FROM_RESERVES, DISCOUNT,
        SAVERS, WINDOW, NET_INTEREST,
        FEES, ACCOUNT_FEES, LOAN_FEES_PAID, LOAN_FEES_OWED,
        PROVISIONS, WRITE_OFFS, TRADING, PAPER_GAINS, REVENUE,
        COSTS, PAYROLL, UPKEEP, PRE_TAX, TAX, NET,
        DIVIDENDS, BUYBACKS, ISSUED, RETAINED,
        BOOK, EQUITY,
        // 0.7.12's: the coupons on its bonds, its underwriting fees and its gains on bonds.
        FROM_BONDS, UNDERWRITING, BOND_GAINS,
        WHOLESALE_ABROAD,
        // LP1's: the gain on loans sold, the servicing it keeps of them, the interest it passes on and the losses their buyers bore.
        PACKAGE_GAINS, SERVICING, PASSED_INTEREST, PASSED_LOSSES
    }

    /** What it earned before provisions and costs: net interest, fees, the desk and the city's paper - what its costs are read against. */
    public double revenue() { return netInterestIncome() + feeIncome() + tradingIncome + paperGains + bondGains + packageGains; }

    /**
     * What it kept of the month's profit once its owners were paid: net
     * income less the dividend and its own shares bought back. Negative when
     * it paid out more than the month earned - a dividend is paid on LAST
     * month's profit (payOwners()). A payout measure, and not the balance
     * sheet's retained earnings (retainedThisMonth(), retainedEarnings()),
     * which a buyback does not touch: since 0.7.13's round 2 the split takes
     * a buyback off paid-in capital, as Jerus defined it.
     */
    public double getRetained() { return getNetIncome() - dividendsPaid - sharesBoughtBack; }

    /** A line as this month stands. */
    public double thisMonth(Line line) {
        return switch (line) {
            case INTEREST        -> interestEarned;
            case FROM_BUSINESSES -> interestFromBusinesses;
            case FROM_HOUSEHOLDS -> interestFromHouseholds;
            case FROM_CITY       -> interestFromCity;
            case FROM_CARRY      -> carryInterest;
            case FROM_RESERVES   -> placementIncome;
            case DISCOUNT        -> discountAccreted;
            case SAVERS          -> depositInterest();
            case WINDOW          -> getWindowFundingCost();
            case WHOLESALE_ABROAD -> foreignFundingCost;
            case NET_INTEREST    -> netInterestIncome();
            case FEES            -> feeIncome();
            case ACCOUNT_FEES    -> accountFees;
            case LOAN_FEES_PAID  -> loanFeesPaid;
            case LOAN_FEES_OWED  -> loanFeesOwed;
            case PROVISIONS      -> provisions();
            case WRITE_OFFS      -> writeOffs;
            case TRADING         -> tradingIncome;
            case PAPER_GAINS     -> paperGains;
            case REVENUE         -> revenue();
            case COSTS           -> operatingExpenses();
            case PAYROLL         -> payroll;
            case UPKEEP          -> upkeep;
            case PRE_TAX         -> profitBeforeTax();
            case TAX             -> taxPaid;
            case NET             -> getNetIncome();
            case DIVIDENDS       -> dividendsPaid;
            case BUYBACKS        -> sharesBoughtBack;
            case ISSUED          -> sharesIssued;
            case RETAINED        -> getRetained();
            case BOOK            -> getBook();
            case EQUITY          -> equity();
            case FROM_BONDS      -> interestFromBonds;
            case UNDERWRITING    -> underwritingFees;
            case BOND_GAINS      -> bondGains;
            case PACKAGE_GAINS   -> packageGains;
            case SERVICING       -> servicingFees;
            case PASSED_INTEREST -> passedInterest;
            case PASSED_LOSSES   -> passedLosses;
        };
    }

    /**
     * The months before this one, a year of them less this one: each filed
     * whole at the top of the month after (startMonth()), when everything
     * booked after its close is in it. statementsFiled counts them; the next
     * goes in its slot modulo the ring.
     */
    private final double[][] statementRing = new double[YEAR_MONTHS - 1][Line.values().length];
    private int statementsFiled;

    private void fileStatement() {
        double[] month = statementRing[statementsFiled % statementRing.length];
        for (Line line : Line.values()) month[line.ordinal()] = thisMonth(line);
        statementsFiled++;
    }

    /** True when last month is on file: a month was played before this one, or a save carried it. */
    public boolean knowsLastMonth() { return statementsFiled > 0; }

    /** A line as last month ended, everything booked after its close included. Nothing when none is on file. */
    public double lastMonth(Line line) {
        if (statementsFiled <= 0) return 0;
        return statementRing[(statementsFiled - 1) % statementRing.length][line.ordinal()];
    }

    /** How many months the year's figures cover: this one and those on file, YEAR_MONTHS at most. */
    public int monthsInYear() { return 1 + Math.min(statementsFiled, statementRing.length); }

    /** A line added up over monthsInYear(), this month included - for the flows; the two stocks want averageOverYear(). */
    public double overYear(Line line) {
        double sum = thisMonth(line);
        int filed = Math.min(statementsFiled, statementRing.length);
        for (int k = 1; k <= filed; k++) {
            sum += statementRing[(statementsFiled - k) % statementRing.length][line.ordinal()];
        }
        return sum;
    }

    /** ...and averaged over them: a month's worth. */
    public double averageOverYear(Line line) { return overYear(line) / monthsInYear(); }

    /**
     * What it earned over the year, at a yearly rate, on the equity it held
     * on average: the return a bank is read by, and steadier than a month's
     * (returnOnEquity()). Nothing on no equity.
     */
    public double returnOnEquityOverYear() {
        double equity = averageOverYear(Line.EQUITY);
        return equity > 0 ? averageOverYear(Line.NET) * 12 / equity : 0;
    }

    /**
     * Provisions over the year, at a yearly rate, as a share of the book it
     * held on average: its credit losses as a bank reports them - a sound
     * book's is BASE_LOSS_RATE. Nothing with nothing lent.
     */
    public double provisionRateOverYear() {
        double book = averageOverYear(Line.BOOK);
        return book > 0 ? averageOverYear(Line.PROVISIONS) * 12 / book : 0;
    }

    /**
     * Net interest income over the year, at a yearly rate, on the assets that
     * earned it interest on average (averageEarningAssetsOverYear()): its net
     * interest margin, steadier than a month's (netInterestMargin()). Nothing
     * with nothing earning.
     */
    public double netInterestMarginOverYear() {
        double earning = averageEarningAssetsOverYear();
        return earning > 0 ? averageOverYear(Line.NET_INTEREST) * 12 / earning : 0;
    }

    /**
     * Its earning assets (earningAssets()) averaged over the months the
     * year's flows cover (monthsInYear()): this month's, and those of the
     * sheets filed at the close of the months before it, read from the year
     * of balance sheets it keeps rather than from a line of the statement.
     * An older save carries the year of sheets since 0.7.13, so the average
     * is right from the first month after a load; a new statement line would
     * have carried zeros for the months filed before it.
     */
    public double averageEarningAssetsOverYear() {
        int filed = Math.min(monthsInYear() - 1, sheetsFiled);
        double sum = earningAssets();
        for (int k = 1; k <= filed; k++) {
            sum += earningLines(sheetRing[(sheetsFiled - k) % sheetRing.length]);
        }
        return sum / (1 + filed);
    }

    /** The eight lines of one filed sheet that earn interest, added: what earningAssets() was when it was filed. */
    private static double earningLines(double[] filedSheet) {
        return filedSheet[Sheet.RESERVES.ordinal()] + filedSheet[Sheet.BUSINESS_LOANS.ordinal()]
                + filedSheet[Sheet.INTERIM.ordinal()] + filedSheet[Sheet.MORTGAGES.ordinal()]
                + filedSheet[Sheet.FAMILIES.ordinal()] + filedSheet[Sheet.CARRY.ordinal()]
                + filedSheet[Sheet.CITY_PAPER.ordinal()] + filedSheet[Sheet.BONDS.ordinal()];
    }

    /**
     * Its staff and branches over the year as a share of what it earned
     * before them (revenue()): the efficiency ratio, about 50-60% at a real
     * bank. NaN when it earned nothing, which has no share.
     */
    public double costShareOverYear() {
        double earned = overYear(Line.REVENUE);
        return earned > 0 ? overYear(Line.COSTS) / earned : Double.NaN;
    }

    /** The year of statements, for the save: how many are filed, how many lines each, then the ring's months in slot order. */
    public double[] statementYearToSave() {
        int lines = Line.values().length;
        double[] out = new double[2 + statementRing.length * lines];
        out[0] = statementsFiled;
        out[1] = lines;
        for (int m = 0; m < statementRing.length; m++) {
            System.arraycopy(statementRing[m], 0, out, 2 + m * lines, lines);
        }
        return out;
    }

    /**
     * ...and back. A save from before 0.7.9 carries none, and the year starts
     * with the month it was saved in (its lines are filed at the next
     * startMonth()); a record with fewer lines than today's reads the new
     * ones as nothing, and one that does not add up is not read at all.
     */
    public void restoreStatementYear(double[] in) {
        if (in == null || in.length < 2) return;
        int saved = (int) Math.round(in[1]);
        if (saved <= 0 || in.length != 2 + statementRing.length * saved) return;
        int keep = Math.min(saved, Line.values().length);
        statementsFiled = Math.max(0, (int) Math.round(in[0]));
        for (int m = 0; m < statementRing.length; m++) {
            java.util.Arrays.fill(statementRing[m], 0);
            System.arraycopy(in, 2 + m * saved, statementRing[m], 0, keep);
        }
    }

    /* --------------------------- its balance sheet (0.7.13) --------------------------- */

    /**
     * THE LINES OF ITS BALANCE SHEET, as the model books it (THE THREE
     * STATEMENTS): what totalAssets() and totalLiabilities() sum, line by
     * line, the allowance negative, and equity() the residual; then the two
     * deposits it counts for what it can lend and does not hold as a
     * liability, a memorandum; then, since round 2, equity's two parts,
     * paid in and retained (ITS EQUITY, IN TWO PARTS) - RETAINED here is the
     * balance sheet's retained earnings, not Line.RETAINED, the month's
     * payout measure (getRetained()). What the Bank tab's Balance sheet page
     * prints, this month and a year ago (Jerus: "in the bank section, i
     * should be able to see a proper balance sheet, detailed"). New lines go
     * on the end.
     */
    public enum Sheet {
        RESERVES, BUSINESS_LOANS, INTERIM, MORTGAGES, FAMILIES, CARRY, CITY_PAPER, BONDS, ALLOWANCE, DESK,
        ASSETS,
        DEPOSIT_FUNDING, WINDOW, FOREIGN_DEPOSITS, DESK_SHORT, UNEARNED_DISCOUNT,
        LIABILITIES,
        EQUITY,
        HOUSEHOLD_DEPOSITS, SECTOR_DEPOSITS,
        PAID_IN, RETAINED,
        /** The city's preferred at par (0.7.14): equity's third part, beside paid in and retained. */
        PREFERRED,
        WHOLESALE_ABROAD, WINDOW_INTEREST_DUE
    }

    /** The asset lines, in the page's order: they sum to totalAssets(). */
    public static final Sheet[] SHEET_ASSETS = { Sheet.RESERVES, Sheet.BUSINESS_LOANS, Sheet.INTERIM,
            Sheet.MORTGAGES, Sheet.FAMILIES, Sheet.CARRY, Sheet.CITY_PAPER, Sheet.BONDS, Sheet.ALLOWANCE, Sheet.DESK };

    /** ...and the liability lines: they sum to totalLiabilities(). */
    public static final Sheet[] SHEET_LIABILITIES = { Sheet.DEPOSIT_FUNDING, Sheet.WINDOW, Sheet.FOREIGN_DEPOSITS,
            Sheet.DESK_SHORT, Sheet.UNEARNED_DISCOUNT, Sheet.WHOLESALE_ABROAD, Sheet.WINDOW_INTEREST_DUE };

    /**
     * A line of its balance sheet as it stands: its reserves at the central
     * bank (the cash it is not borrowing; its placements abroad came home to
     * the central bank in 0.7.0); what the businesses owe it outside the
     * insured mortgages and the interim financing, then those two; the
     * families' credit lines; the carry trade; its share of the city's paper,
     * at face; the businesses' bonds, at what they cost it; the allowance,
     * negative; the desk's shares at their mark; what it has lent past its
     * own cash (borrowings()), in its two tranches - the part the deposits
     * its branches gather fund (depositFunding()) and the rest, borrowed at
     * the central bank's window (wholesaleFunding()); the world's deposits;
     * the shares the desk owes; the discount on the city's paper not yet
     * earned; the two deposits it counts for its capacity (THE THREE
     * STATEMENTS says why they are not held as liabilities in full); and
     * since round 2 its equity in two parts, paid in and retained (ITS
     * EQUITY, IN TWO PARTS) - nothing on a bank that did not keep them.
     */
    public double sheet(Sheet line) {
        return switch (line) {
            case RESERVES           -> cashReserves();
            case BUSINESS_LOANS     -> getBusinessLoans();
            case INTERIM            -> interimBook;
            case MORTGAGES          -> mortgageBook;
            case FAMILIES           -> householdBook;
            case CARRY              -> carryBook;
            case CITY_PAPER         -> cityBook;
            case BONDS              -> bondBook;
            case ALLOWANCE          -> -getAllowance();
            case DESK               -> Math.max(0, securities);
            case ASSETS             -> totalAssets();
            case DEPOSIT_FUNDING    -> settledWindow == null ? depositFunding()
                    : borrowings() - getWindowOutstanding() - foreignWholesale;
            case WINDOW             -> getWindowOutstanding();
            case WHOLESALE_ABROAD    -> settledWindow == null ? wholesaleFunding() - windowFunding() : foreignWholesale;
            case FOREIGN_DEPOSITS   -> Math.max(0, foreignDeposits);
            case DESK_SHORT         -> shortSecurities();
            case UNEARNED_DISCOUNT  -> unearnedDiscount;
            case WINDOW_INTEREST_DUE -> getWindowInterestDue();
            case LIABILITIES        -> totalLiabilities();
            case EQUITY             -> equity();
            case HOUSEHOLD_DEPOSITS -> householdDeposits;
            case SECTOR_DEPOSITS    -> sectorDeposits;
            case PAID_IN            -> paidInCapital();
            case RETAINED           -> retainedEarnings();
            case PREFERRED          -> preferredOutstanding();
        };
    }

    /**
     * What its lines leave unexplained: the asset lines, less the liability
     * lines, less equity. Nothing when every figure totalAssets() and
     * totalLiabilities() sum is on the page once - the page's "Not accounted
     * for", which it prints only when this is not nothing.
     */
    public double sheetResidual() { return residual(this::sheet); }

    /** ...and the same of the sheet a year ago; nothing when none is on file. */
    public double yearAgoResidual() { return knowsYearAgo() ? residual(this::yearAgo) : 0; }

    /* ----- when the lines do not add up (BI1, 2026-11-20) -----
     * The Bank page raised "Its lines do not add up" and "Its two parts do not add up to its equity" on an
     * absolute $5 (.005 of a thousand), and a double's own step at 1e13 is .002 to .008: KeptCheck's city of
     * 4,820 months lit both on float dust alone, each sum of a dozen figures carrying its rounding in. The
     * audit's own rule for comparing money is MoneyAudit.tolerance(size): a cent, or a part in a trillion of
     * the figures' size, and never under 64 steps of a double at that size. The page's test is that one, here
     * in the model, so the screen reads one verdict and recomputes none (not LongPlaytest.audit()'s part in
     * ten million of what moved, which is a flow's rule: on a 5.8e13 sheet it would leave a $5.8 billion line
     * dark).
     */

    /** Whether a residual is within what MoneyAudit.tolerance() allows a book of this size; a residual or a size that is not a finite number is not, so the page says so rather than hiding it. */
    public static boolean addsUp(double residual, double size) {
        return Double.isFinite(residual) && Double.isFinite(size) && Math.abs(residual) <= MoneyAudit.tolerance(size);
    }

    /** The size of the sheet the lines are read against: every line's magnitude, each carrying its own rounding into the sum (the allowance is negative on the page). */
    public double sheetSize() { return sizeOf(this::sheet); }

    /** ...the sheet a year ago; nothing when none is on file. */
    public double yearAgoSheetSize() { return knowsYearAgo() ? sizeOf(this::yearAgo) : 0; }

    /** True when its lines add up within MoneyAudit.tolerance() of the sheet's size: the page's "Its lines do not add up" is its opposite. */
    public boolean sheetAddsUp() { return addsUp(sheetResidual(), sheetSize()); }

    /** ...and the sheet a year ago; true when none is on file, which the page has nothing to say of. */
    public boolean yearAgoSheetAddsUp() { return !knowsYearAgo() || addsUp(yearAgoResidual(), yearAgoSheetSize()); }

    private static double sizeOf(java.util.function.ToDoubleFunction<Sheet> at) {
        double size = Math.abs(at.applyAsDouble(Sheet.EQUITY));
        for (Sheet s : SHEET_ASSETS) size += Math.abs(at.applyAsDouble(s));
        for (Sheet s : SHEET_LIABILITIES) size += Math.abs(at.applyAsDouble(s));
        return size;
    }

    /** The other side of the sheet: its liabilities and its equity together. */
    public double liabilitiesAndEquity() { return sheet(Sheet.LIABILITIES) + sheet(Sheet.EQUITY); }

    /** ...and a year ago; nothing when none is on file. */
    public double yearAgoLiabilitiesAndEquity() { return yearAgo(Sheet.LIABILITIES) + yearAgo(Sheet.EQUITY); }

    private static double residual(java.util.function.ToDoubleFunction<Sheet> at) {
        double sum = 0;
        for (Sheet s : SHEET_ASSETS) sum += at.applyAsDouble(s);
        for (Sheet s : SHEET_LIABILITIES) sum -= at.applyAsDouble(s);
        return sum - at.applyAsDouble(Sheet.EQUITY);
    }

    /**
     * The sheet at the top of each of the last YEAR_MONTHS months - every
     * line, then the loans and the interim financing by sector - filed at
     * startMonth() before anything moves, so the oldest is the sheet exactly
     * a year before the one the player is reading. sheetsFiled counts them;
     * the next goes in its slot modulo the ring.
     */
    private final double[][] sheetRing = new double[YEAR_MONTHS][Sheet.values().length + 2 * Sectors.KEYS.length];
    private int sheetsFiled;

    private void fileSheet() {
        double[] month = sheetRing[sheetsFiled % sheetRing.length];
        int lines = Sheet.values().length, n = Sectors.KEYS.length;
        for (Sheet line : Sheet.values()) month[line.ordinal()] = sheet(line);
        for (int i = 0; i < n; i++) {
            month[lines + i] = loansBySector[i];
            month[lines + n + i] = interimBySector[i];
        }
        sheetsFiled++;
    }

    /** True when the sheet a year before this one is on file: a year played in this build, or a save that carried one. */
    public boolean knowsYearAgo() { return sheetsFiled >= sheetRing.length; }

    /** A line of the sheet a year before this one; nothing when none is on file. */
    public double yearAgo(Sheet line) {
        return knowsYearAgo() ? sheetRing[sheetsFiled % sheetRing.length][line.ordinal()] : 0;
    }

    /** What the sector at this index of Sectors.KEYS owed it a year ago, outside its insured mortgages and interim financing. */
    public double yearAgoLoansToSector(int sector) {
        return knowsYearAgo() ? sheetRing[sheetsFiled % sheetRing.length][Sheet.values().length + sector] : 0;
    }

    /** ...and its interim financing then. */
    public double yearAgoInterimToSector(int sector) {
        return knowsYearAgo()
                ? sheetRing[sheetsFiled % sheetRing.length][Sheet.values().length + Sectors.KEYS.length + sector] : 0;
    }

    /** The year of sheets, for the save: how many are filed, the lines and the sectors each holds, then the ring's months in slot order. */
    public double[] sheetYearToSave() {
        int width = sheetRing[0].length;
        double[] out = new double[3 + sheetRing.length * width];
        out[0] = sheetsFiled;
        out[1] = Sheet.values().length;
        out[2] = Sectors.KEYS.length;
        for (int m = 0; m < sheetRing.length; m++) {
            System.arraycopy(sheetRing[m], 0, out, 3 + m * width, width);
        }
        return out;
    }

    /**
     * ...and back. A save from before 0.7.13 carries none, and the year-ago
     * column reads nothing until a year is filed; a record with fewer lines
     * or sectors than today's reads the new ones as nothing, and one that
     * does not add up is not read at all.
     */
    public void restoreSheetYear(double[] in) {
        sheetsFiled = 0;
        for (double[] month : sheetRing) java.util.Arrays.fill(month, 0);
        if (in == null || in.length < 3) return;
        int lines = (int) Math.round(in[1]), sectors = (int) Math.round(in[2]);
        int width = lines + 2 * sectors;
        if (lines <= 0 || sectors < 0 || in.length != 3 + sheetRing.length * width) return;
        int ours = Sheet.values().length, n = Sectors.KEYS.length;
        int keepLines = Math.min(lines, ours), keepSectors = Math.min(sectors, n);
        for (int m = 0; m < sheetRing.length; m++) {
            int from = 3 + m * width;
            System.arraycopy(in, from, sheetRing[m], 0, keepLines);
            System.arraycopy(in, from + lines, sheetRing[m], ours, keepSectors);
            System.arraycopy(in, from + lines + sectors, sheetRing[m], ours + n, keepSectors);
        }
        sheetsFiled = Math.max(0, (int) Math.round(in[0]));
    }

    /* ------------------------------ its rates, in a ladder ------------------------------ */

    /**
     * THE LADDER OF ITS RATES at one policy rate, read at one moment: the
     * policy rate; what savers were paid, the rate the bank chose, the share
     * of the policy rate its funding asks it to pass on and the funding
     * position that sets the share (fundingPosition()), and whether its
     * margin held the savers under the rate it chose; what a prime loan's
     * money costs it (the funds-transfer price) and the three costs over it;
     * prime; what a household's credit line starts from; what the carry
     * trade pays; the window's rate; and (0.7.11) what an insured mortgage's
     * money costs it for its ten years and the rate it is written at - the
     * same running costs over it, no loss, and since round 2 the capital
     * its leverage requirement ties up (mortgageCapital). The Bank tab's
     * centrepiece.
     */
    public record Ladder(double policy, double savers, double saversChose, double saversShare,
                         double fundingPosition, boolean saversHeld,
                         double transfer, double running, double loss, double capital, double prime,
                         double household, double carry, double window,
                         double mortgageTransfer, double mortgage, double mortgageCapital) {
        /** Savers' rate less the policy rate: under it by the bank's margin on a deposit. */
        public double saversOverPolicy()   { return savers - policy; }
        /** The funds-transfer price over the policy rate: the window's penalty on its share, and the term premium. */
        public double transferOverPolicy() { return transfer - policy; }
        /** Prime over the funds-transfer price: the running costs, the expected loss and the capital charge. */
        public double primeOverTransfer()  { return prime - transfer; }
        /** The four parts added up in prime's own order - which is prime. */
        public double parts()              { return transfer + running + loss + capital; }
        /** A borrower's rate over prime: the step each borrower's rung is labelled with - its own risk, or for the carry trade the costs it does not carry. */
        public double overPrime(double rate) { return rate - prime; }
        /** An insured mortgage's money over the policy rate: the window's penalty on its share, and the ten-year term premium. */
        public double mortgageTransferOverPolicy() { return mortgageTransfer - policy; }
        /** An insured mortgage's rate over its money: running the bank, and the capital its leverage requirement ties up (round 2). */
        public double mortgageOverTransfer() { return mortgage - mortgageTransfer; }
        /** ...the first of those two: what running the bank adds to an insured mortgage (0.7.33; the Bank tab worked it out until then), so its money, this and mortgageCapital add up to mortgage. */
        public double mortgageRunning() { return mortgageOverTransfer() - mortgageCapital; }
    }

    /** The ladder at this policy rate. */
    public Ladder ladder(double policyAnnual) {
        int term = PRIME_TERM_MONTHS;
        return new Ladder(Math.max(0, policyAnnual), depositRate, chosenDepositRate, depositShare(),
                fundingPosition(), depositPayoutHeld,
                fundsTransferPrice(policyAnnual, term), runningCostRate(), expectedLossRate(),
                capitalCharge(policyAnnual, term, RISK_BUSINESS), prime(policyAnnual),
                cardRate(policyAnnual), carryRate(policyAnnual),
                Math.max(0, policyAnnual) + windowSpread(),
                fundsTransferPrice(policyAnnual, Mortgage.MORTGAGE_TERM_MONTHS),
                insuredMortgageRate(policyAnnual),
                capitalCharge(policyAnnual, Mortgage.MORTGAGE_TERM_MONTHS, RISK_INSURED_MORTGAGE));
    }

    /* ------------------------------ in words ------------------------------ */

    /**
     * THE BANK'S STATE IN ONE SENTENCE, with the figure that decides it: the
     * first thing the Bank tab says. Healthy and lending freely at or over
     * its own target; rebuilding and lending carefully between the minimum
     * and the target, at the growth its rule allows this month; under the
     * minimum and lending only to keep its borrowers going; failed; or no
     * bank at all. payoutStance() is the classification, because the same
     * capital decides what it pays out and what it lends.
     *
     * Express equity as a share of total assets when leverage requires
     * more capital, or of risk-weighted assets otherwise (leverageBinds()).
     */
    public String status() {
        boolean onLeverage = leverageBinds();
        String measure = onLeverage ? "total assets" : "risk-weighted assets";
        double ratio = onLeverage ? leverageRatio() : getWeightedBook() > 0 ? capitalRatio() : Double.NaN;
        return switch (payoutStance()) {
            case NO_BANK -> "There is no bank. Build a Commercial Bank to open a branch.";
            case FAILED -> String.format("Failed banks suspend new lending. Reopening requires equity of at least "
                    + "%.1f%% of %s and at least one branch's capital.", bindingMinimum() * RESOLUTION_EXIT_BUFFER * 100, measure);
            case UNDER_MINIMUM -> {
                if (isUnderMinimum()) yield String.format("Under the minimum of %.1f%%, equity is %.1f%% of %s. "
                        + "The bank suspends new home mortgages and project loans. Working capital and refinancing remain eligible.",
                        bindingMinimum() * 100, ratio * 100, measure)
                        + (onLeverage ? " This suspension includes insured rental mortgages."
                                      : " Insured rental mortgages remain eligible.");
                String capital = Double.isNaN(ratio) ? "The bank has no " + measure + "."
                        : String.format("Equity is %.1f%% of %s.", ratio * 100, measure);
                yield String.format("%s Minimum · %.1f%%. Payouts require %d consecutive months at or above the minimum. "
                        + "Months completed · %d. %s", capital, bindingMinimum() * 100, RESTORATION_MONTHS, adequateCapitalMonths, groupLimitWords());
            }
            case REBUILDING -> String.format("Rebuilding capital. Equity is %.1f%% of %s against a %.1f%% target. "
                    + "Working capital and refinancing remain eligible. %s",
                    ratio * 100, measure, bindingTarget() * 100, groupLimitWords())
                    + (ratio >= bindingTarget() ? " The bank is below its other capital target." : "");
            case PAYING, RETURNING -> Double.isNaN(ratio)
                    ? "Healthy capital position. The bank has no risk-weighted assets."
                    : String.format("Healthy capital position. Equity is %.1f%% of %s against a %.1f%% target. "
                            + "Capital does not restrict loan growth.%s", ratio * 100, measure, bindingTarget() * 100,
                            payoutStance() == Payout.RETURNING
                                    ? String.format(" Upper threshold for this ratio · %.1f%%. Equity exceeds both upper capital requirements "
                                    + "and the initial capital for all branches.", bindingTop() * 100)
                                    : "");
        };
    }

    /** BusinessDebtManager.capitalRoom and HouseholdBalance.setCapitalRule, separate from the bank's project limit. */
    private String groupLimitWords() {
        double growth = lendingGrowthLimit();
        if (Double.isInfinite(growth)) return "No monthly loan growth limit applies by sector or household group.";
        return String.format("Monthly loan growth limit per business sector or household group · %.2f%%. "
                + "Working capital loans are exempt. Interest can exceed this limit.", growth * 100)
                + (leverageBinds() ? " The limit includes insured rental mortgages." : " The limit excludes insured rental mortgages.");
    }

    /** Why its capital target is what it is, in words: the cap, its worst year, or the standard buffer and why. */
    public String targetReason() {
        if (worstLossRate >= MAX_BUFFER) {
            return String.format("the minimum and the whole Basel buffer stack, %.1f points - its worst year"
                    + " cost %.1f%% of its risk-weighted book, and no regulator asks for more",
                    MAX_BUFFER * 100, worstLossRate * 100);
        }
        if (worstLossRate > bufferFloor()) {
            return String.format("the minimum and its worst year of losses, %.1f%% of its risk-weighted"
                    + " book - so a year like that one would still leave it at the minimum", worstLossRate * 100);
        }
        if (!conservationBufferRequired) {
            return lossMonths < YEAR_MONTHS
                    ? "the minimum alone - no buffer over it is required before Basel III (2013), and it has not lived a year to judge its losses by"
                    : "the minimum alone - no buffer over it is required before Basel III (2013), and it has lost nothing in a year";
        }
        if (lossMonths < YEAR_MONTHS) {
            return String.format("the minimum and the standard %.1f-point buffer - it has not lived a year"
                    + " to judge its losses by", CONSERVATION_BUFFER * 100);
        }
        return String.format("the minimum and the standard %.1f-point buffer - its worst year cost %.1f%%"
                + " of its risk-weighted book, less than that", CONSERVATION_BUFFER * 100, worstLossRate * 100);
    }

    /* ---------------------------- what its book weighs ---------------------------- */

    /** The eight things on its books that capacity weighs: the four it lends on, the insured mortgages inside the businesses' (0.7.11), the desk's shares, and since 0.7.12 the businesses' bonds it holds and the weight the book's concentration adds. */
    public enum Book { BUSINESSES, CITY, FAMILIES, CARRY, DESK, MORTGAGES, BONDS, CONCENTRATION }

    /**
     * One row of what the book weighs: its face; the share of it its
     * remaining term counts for (maturityWeight(), on average over its loans
     * - 1 where nothing runs off); its risk weight; and what it weighs, face
     * x term x risk.
     */
    public record WeightRow(Book book, double face, double term, double risk, double weighted) { }

    /**
     * Every row, the desk's shares included: the weighted column foots to
     * getWeightedBook(). The businesses' row is what they owe that nobody
     * insures; the insured mortgages are their own row since 0.7.11, at
     * RISK_INSURED_MORTGAGE - weighed at nothing, inside the businesses'
     * weighted book, which Game.refreshBank() walks loan by loan.
     */
    public java.util.List<WeightRow> weightTable() {
        return java.util.List.of(
                weightRow(Book.BUSINESSES, sectorBook - mortgageBook, RISK_BUSINESS,
                        sectorWeighted - mortgageWeighted),
                weightRow(Book.MORTGAGES, mortgageBook, RISK_INSURED_MORTGAGE, mortgageWeighted),
                weightRow(Book.CITY, cityBook, RISK_CITY, cityWeighted),
                weightRow(Book.FAMILIES, householdBook, RISK_HOUSEHOLD, householdWeighted),
                weightRow(Book.CARRY, carryBook, RISK_CARRY, carryBook * RISK_CARRY),
                weightRow(Book.DESK, Math.abs(securities), RISK_EQUITY, Math.abs(securities) * RISK_EQUITY),
                // ...and its corporate bonds, at what they cost it, weighed as
                // loans to their issuers; and the concentration add-on as the
                // weight it adds on the exposure it was struck on (0.7.12).
                weightRow(Book.BONDS, bondBook, RISK_BUSINESS, bondWeighted),
                new WeightRow(Book.CONCENTRATION, concentrationExposure, 1,
                        concentrationExposure > 0 ? getConcentrationWeighted() / concentrationExposure : 0,
                        getConcentrationWeighted()));
    }

    private static WeightRow weightRow(Book book, double face, double risk, double weighted) {
        double atRisk = face * risk;
        return new WeightRow(book, face, atRisk > 0 ? weighted / atRisk : 1, risk, weighted);
    }

    /* ------------------------------ its funding ------------------------------ */

    /** What the families have banked with it. */
    public double getHouseholdDeposits() { return householdDeposits; }
    /** ...and what the businesses hold in credit. getDeposits() is these two and getForeignDeposits(). */
    public double getSectorDeposits()    { return sectorDeposits; }

    /**
     * The deposit book as the month last set it, put back by the load path
     * (FW2, 2026-10-24; F-S1-1). The load ends with Game.refreshBank(), which
     * re-reads the families' savings and the businesses' tills as they stand
     * after the month, not as they stood when the month last set the book: in
     * the test player's city at month 364 the families' deposits read $344.5M
     * before the save and $358.1M after, and the borrowings' split between
     * the deposits and the window moved $131.9M with them. The two figures are
     * saved, and put back over the re-read; the next month sets its own.
     */
    public void restoreDeposits(double household, double sector) {
        this.householdDeposits = Math.max(0, household);
        this.sectorDeposits = Math.max(0, sector);
        this.deposits = this.householdDeposits + this.sectorDeposits + this.foreignDeposits;
    }

    /** What its owners put up when a branch opens, in today's money: PAID_IN_PER_BRANCH, reformed, and struck at the expected price level since 0.7.42 (seedConstants()). */
    public double getPaidInPerBranch()   { return paidInPerBranch; }

    /** The city's own savings with it: everything banked, less the world's - all of it gathered since 0.7.19 (depositsGathered()). */
    public double localDeposits() { return Math.max(0, deposits - foreignDeposits); }

    /** What its funding would carry: what it gathered, lent LEVERAGE times over - the second of capacity()'s two limits. */
    public double fundingLimit() { return usableDeposits() * LEVERAGE; }

    /* ---------------------------- another branch ---------------------------- */

    /** The capacity one more branch would add: the capital it would open with, since 0.7.19 - it brings no deposits the bank does not already reach. */
    public double capacityAnotherBranchWouldAdd() { return Math.max(0, capacityWith(branches + 1) - capacity()); }

    /** What a branch cost to run last month on average: the payroll, the repairs and (since 0.7.19) the operating cost the branches past the charter paid, over the branches standing. Nothing with none. The branch rule reads laterBranchCost(). */
    public double runningCostPerBranch() { return branches > 0 ? (lastPayroll + lastUpkeep) / branches : 0; }

    /** This month's fees against this month's running costs, over every branch: what each branch past the first is held to (0.7.19). Infinite with nothing to cost. */
    public double feeCover() {
        double cost = payroll + upkeep;
        return cost > 0 ? accountFees / cost : Double.POSITIVE_INFINITY;
    }

    /* --------------------------- how its equity moved --------------------------- */

    /**
     * HOW ITS EQUITY MOVED since the month opened, every cause named: what it
     * kept (net income); capital put in by its shareholders at home and
     * abroad, and by the city in a rescue; the founding settlement, the month
     * the city's first branch took the standing book over; its owners paid;
     * its own shares bought back and issued; the shortfall absorbed when it
     * failed; the gain on paper the treasury bought back between two
     * presses; the bank's share of a reopened line's discount, re-struck
     * (BK1, and since BD1 where an issue or a trade releases it; routed to
     * retained and not income); and the allowance an older
     * save was given on load.
     * residual() is what none of them explains, and must be nothing.
     *
     * THE SCREEN WORKED THIS OUT UNTIL 0.7.9, without the founding
     * settlement, the treasury's buybacks or the older save's allowance - so
     * the month the first branch opened, or a buyback between two presses,
     * printed a "Not accounted for" line and an alarm under it.
     */
    public record EquityMovement(double opening, double kept, double fromShareholders, double fromCity,
                                 double founding, double dividends, double boughtBack, double issued,
                                 double absorbed, double treasuryBuyback, double allowanceOpened,
                                 double preferredIn, double preferredOut, double preferredDividends,
                                 double warrantsBoughtBack, double discountRestruck, double closing) {
        /** What none of the causes explains. */
        public double residual() {
            return closing - opening - kept - fromShareholders - fromCity - founding
                    + dividends + boughtBack - issued - absorbed - treasuryBuyback + allowanceOpened
                    - preferredIn + preferredOut + preferredDividends + warrantsBoughtBack
                    - discountRestruck;
        }

        /** The size of the figures residual() is made of, each as a magnitude: what MoneyAudit.tolerance() reads it against (0.7.54). */
        public double scale() {
            double[] terms = { closing, opening, kept, fromShareholders, fromCity, founding, dividends, boughtBack,
                    issued, absorbed, treasuryBuyback, allowanceOpened, preferredIn, preferredOut,
                    preferredDividends, warrantsBoughtBack, discountRestruck };
            double size = 0;
            for (double t : terms) size += Math.abs(t);
            return size;
        }

        /**
         * True when the causes explain the month's change in equity within MoneyAudit.tolerance() of scale() - the
         * rule of the sheet and its split (addsUp(), BI1) - and the page's "Something moved its equity without
         * telling it", its waterfall's red "Not accounted for" and the statement's are this one's opposite (BI2,
         * 2026-11-20). WHY: they were an absolute $5 against a residual that is a signed sum of seventeen figures,
         * whose rounding is a few steps of a double at their size: float dust past $5 on a bank of 1e13 and more,
         * and the same $5 let a small bank's miss of a few dollars by. A residual or a scale that is not a finite
         * number does not add up: that is the screen's red line, not its silence.
         */
        public boolean addsUp() { return Bank.addsUp(residual(), scale()); }
    }

    /**
     * The month's movement, as it stands. Meaningful when isMonthKnown().
     * FROM THE CITY is its capital in a resolution since 0.7.14 (it was the
     * gift before); the city's preferred bought, redeemed and paid, and the
     * warrants bought back, are their own four causes.
     */
    public EquityMovement equityMovement() {
        return new EquityMovement(openingEquity, getNetIncome(), capitalInjected + capitalFromHome,
                bailoutReceived, foundingSettlement, dividendsPaid, sharesBoughtBack, sharesIssued,
                resolutionLossThisMonth, treasuryBuybackGain, allowanceOpened,
                preferredIn, preferredOut, preferredDividendsThisMonth, warrantsBoughtBackThisMonth,
                discountRestruck, equity());
    }

    /* ------------------------- its equity, in two parts ------------------------- */

    /*
     * ITS EQUITY, IN TWO PARTS (0.7.13, round 2). Jerus: "yes, add the split."
     *
     * PAID IN is what its owners and the city put in: the capital its
     * shareholders paid at its offerings, at home and abroad (injectCapital();
     * a branch's paid-in capital is sold that way, Game.capitaliseBank()),
     * the new shares it issued (issueOwnShares()), less its own shares bought
     * back (buyBackOwnShares() - Jerus's "less shares bought back", all of
     * what it paid for them), and what the city paid resolving it
     * (takeResolutionCapital(): cash into its equity for every share, so paid
     * in) - less, at a resolution, the old owners' paid-in, written off
     * against the losses (wipeOwners()), and the warrants it bought back
     * from the city. The city's preferred is a third line of its own
     * (preferredOutstanding()).
     *
     * RETAINED is everything else that moves its equity: what it kept (its
     * net income), less what it paid its owners, the city's preferred
     * dividends among it; the old owners' paid-in and the city's preferred,
     * which a resolution writes off against the hole; the founding settlement,
     * which clears what a city with no bank accrued on its books so that its
     * first branch opens on its owners' capital; the shortfall its creditors
     * absorbed when it failed before 0.7.14, which lifted a negative equity
     * back to nothing against the losses that took it there - the owners kept
     * their shares then, so what they paid in stayed paid in and the losses
     * stayed retained; the gain or loss on paper the treasury
     * bought back from it between two presses; the bank's share of a reopened
     * line's discount, re-struck (BK1, and since BD1 where an issue or a trade
     * releases it); and the allowance an older
     * save was given on load.
     *
     * Those are equityMovement()'s causes, every one, each routed to one of
     * the two or to the preferred - so the three add up to equity() exactly whenever
     * the movement leaves nothing unexplained, which BankCheck asserts every
     * month. Two counters, carried at the top of the month
     * (paidInOpening(), retainedOpening()) and saved by name; the month's own
     * causes are its statement lines, saved with the month
     * (monthLinesToSave()). A bank founded in this build keeps them from
     * nothing (reset()). A save from before it kept neither, and they cannot
     * be rebuilt: what its offerings raised is kept lifetime, but not what
     * its buybacks paid - the register counts those in shares - so it shows
     * its equity whole (knowsEquitySplit() false).
     */
    private double paidInOpening, retainedOpening;
    private boolean splitKnown = true;

    /** True when this bank has kept its equity in two parts since it was founded; false on a save from before 0.7.13's round 2. */
    public boolean knowsEquitySplit() { return splitKnown; }

    /**
     * What its owners and the city put in this month: its offerings at home
     * and abroad, new shares, less shares bought back, and the city's capital
     * in a resolution - and since 0.7.14, less the old owners' paid-in
     * written off at a resolution (wipeOwners()) and less the warrants
     * bought back, which is a buyback of what would have been shares.
     */
    public double paidInThisMonth() {
        return capitalFromHome + capitalInjected + sharesIssued - sharesBoughtBack + bailoutReceived
                - ownersWiped - warrantsBoughtBackThisMonth;
    }

    /**
     * ...and everything else that moved its equity this month: its net
     * income, less its dividend, the founding settlement, what its creditors
     * absorbed (before 0.7.14), the treasury's buybacks, an older save's
     * allowance - and since 0.7.14 the old owners' paid-in written off
     * against the losses, the preferred the hole took, less the preferred's
     * dividend. The preferred itself is its own line (preferredOutstanding()),
     * so buying or redeeming it moves neither of these. And since BK1 the
     * bank's share of a reopened line's discount, re-struck (discountRestruck;
     * since BD1 also where an issue or a trade releases it): a cause of the
     * movement that is not income.
     */
    public double retainedThisMonth() {
        return getNetIncome() - dividendsPaid + foundingSettlement + resolutionLossThisMonth
                + treasuryBuybackGain - allowanceOpened
                + ownersWiped + preferredCancelled - preferredDividendsThisMonth
                + discountRestruck;
    }

    /** Its paid-in capital as it stands. Nothing when !knowsEquitySplit(). */
    public double paidInCapital() { return splitKnown ? paidInOpening + paidInThisMonth() : 0; }

    /** Its retained earnings as they stand - the Balance sheet page's, not getRetained()'s month's payout. Nothing when !knowsEquitySplit(). */
    public double retainedEarnings() { return splitKnown ? retainedOpening + retainedThisMonth() : 0; }

    /** What the parts leave unexplained against equity() - paid in, retained and, since 0.7.14, the city's preferred: nothing when every cause is routed, and nothing when !knowsEquitySplit(). */
    public double equitySplitResidual() {
        return splitKnown ? paidInCapital() + retainedEarnings() + preferredOutstanding() - equity() : 0;
    }

    /** The size of what the split is read against: the magnitudes of its three parts and of equity, each carrying its own rounding into the sum; nothing when !knowsEquitySplit(). */
    public double equitySplitSize() {
        return splitKnown ? Math.abs(paidInCapital()) + Math.abs(retainedEarnings()) + Math.abs(preferredOutstanding()) + Math.abs(equity()) : 0;
    }

    /** True when the parts add up to equity within MoneyAudit.tolerance() of the split's size (see sheetAddsUp()); true when !knowsEquitySplit(), which the page has nothing to say of. */
    public boolean equitySplitAddsUp() { return !splitKnown || addsUp(equitySplitResidual(), equitySplitSize()); }

    /** Its paid-in capital at the top of the month, for the save; nothing when !knowsEquitySplit(). */
    public double paidInOpening()   { return splitKnown ? paidInOpening : 0; }

    /** ...and its retained earnings. */
    public double retainedOpening() { return splitKnown ? retainedOpening : 0; }

    /**
     * The load path: the two counters at the top of the saved month, after
     * the month's lines are restored (restoreMonthLines()). Either missing is
     * a save from before round 2, and the bank shows its equity whole.
     */
    public void restoreEquitySplit(Double paidIn, Double retained) {
        splitKnown = paidIn != null && retained != null
                && Double.isFinite(paidIn) && Double.isFinite(retained);
        paidInOpening = splitKnown ? paidIn : 0;
        retainedOpening = splitKnown ? retained : 0;
    }

}
