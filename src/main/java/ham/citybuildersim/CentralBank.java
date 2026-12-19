package ham.citybuildersim;

/**
 * The city's central bank: the balance sheet its money is made on, and the one
 * place money is made or destroyed.
 *
 * ==================== WHY THIS EXISTS (0.7.0) ====================
 *
 * The game had a central bank before this, and it was the rest of the world.
 * The commercial bank placed its spare cash ABROAD at the world's 2%
 * (Bank.PLACEMENT_RATE) and funded its shortfalls ABROAD at the city's own
 * paper rate plus two points plus a stretch (FUNDING_SPREAD,
 * FUNDING_STRETCH), so the marginal price of money in the city was not the
 * player's: the policy dial
 * only floored the lending rate on top, which is why it stopped mattering past
 * 17%. And the treasury's overdraft was an emergency note the commercial bank
 * bought - free until 0.6.11, and at 27-36% once the bank really paid for it,
 * which compounded a broke seed to $193 quadrillion (the-bank-that-never-paid.md
 * section 3). A free number had been holding a floor.
 *
 * Jerus: "the feds sheet would show how much debt it holds, like debt to
 * itself aka money printing."
 *
 * So the marginal role comes home. The commercial bank's spare cash sits here
 * earning the policy rate; its shortfalls are borrowed from the WINDOW at the
 * policy rate plus WINDOW_PENALTY; the treasury's overdraft is ADVANCED from
 * here at the policy rate, up to a ceiling in months of its revenue (the
 * player's dial since 0.7.2, DEFAULT_ADVANCES_MONTHS until it is moved); and the
 * profit on all of it goes back to the treasury as the remittance. Nothing
 * lends below what reserves earn, and nothing borrows above what the window
 * charges, so the dial is the price of money.
 *
 * ==================== WHAT IT IS IN THE AUDIT ====================
 *
 * A BOUNDARY PARTICIPANT, like the world and the households - not a pool.
 * Every operation below moves money across the edge of MoneyAudit's pools and
 * counts itself as ISSUED (central bank to a pool: an advance, interest on
 * reserves, the remittance) or RETIRED (a pool to the central bank: a
 * repayment, the window's interest, the advances' interest). The audit
 * declares both under Scope.MONEY, and the month's issued less retired is the
 * change in M0 to the cent (CentralBankCheck). The commercial bank's end of
 * each flow moves in Bank.fundToCover() and its pool; the treasury's in
 * Game.settleTreasury(). Each method here books both sides of THIS balance
 * sheet and returns what the caller moves, so the two ends are one figure.
 *
 * ==================== THE TWO SIDES ====================
 *
 * ASSETS: advances to the commercial bank (the window), advances to the
 * treasury (the overdraft - what "printed" means on the screens), the city's
 * paper it holds (its open-market book since 0.7.1, at amortised cost since
 * CBAC1: its face, and the premium it paid over it net of discounts, not yet
 * amortised - see THE HOLDINGS DIAL), and the vault. The vault is READ from
 * ForeignAccounts, not moved: foreign reserves are a central bank's asset and
 * the page lists them as this one's, but the treasury still buys and sells
 * them and the field stays where the currency's code can see it.
 *
 * LIABILITIES: reserves and currency, and together they are M0. Currency is
 * zero - nobody in this city holds cash outside the bank - and kept so that
 * the day somebody does, it has a line.
 *
 * RESERVES ARE A LEDGER OF WHAT THIS BANK HAS MADE, not a reading of the
 * commercial bank's till, and that is the one place this balance sheet reads
 * differently from a textbook's. In a city with one bank and no cash in hand
 * every dollar a central bank creates ends up in that bank's settlement
 * account, so the textbook's "reserves" and "what the central bank has made"
 * are the same number. They are not here, because money also reaches this
 * city's pools without passing through a central bank at all - exports,
 * capital from abroad, the founding endowment - and the commercial bank's
 * cash is a NET position that moves with every loan it writes. So the policy
 * rate is paid on the commercial bank's spare cash (Bank.cashReserves(), what
 * it has not lent), and this ledger moves only when this bank acts, which is
 * what "money is issued and retired only here" requires.
 *
 * EQUITY is assets less liabilities. Without the vault, and with what this
 * bank paid in new money for the vault's dollars added back, net of what the
 * gold it paid out under Gold retired (vaultInNewMoney(); FB14, THE GOLD'S OWN
 * DEFENCE), it is always the remittance not yet paid less
 * the loss carried (see lossCarried), which the harness asserts: a central
 * bank's profit is remitted, so it keeps none - between two presses, plus the
 * gain on a buyback that the top of the next month will take into profit (see
 * paperBoughtBack()). The vault is in it whole. The treasury bought its
 * dollars with its own cash, not with money made here - so since 0.7.2 a
 * dollar the defence sells takes its local price off equity with it, the
 * vault smaller and M0 where it was, and vaultSpent() is that line: spent
 * defending the currency since founding. The dollars this bank buys at the
 * strong edge (XR2, THE MIRROR OF THE DEFENCE) it pays for in money made here,
 * so they leave equity where it was, M0 up by their local price, and take
 * equity less the vault down by exactly what they cost: the term added back
 * (FX8, 2026-10-22; until then the sentence said the treasury bought all of
 * the vault, and the identity was false by that term under a peg or a band).
 * The gold the mint pays out under Gold retires the D$ it takes back (FB14),
 * so it too leaves equity where it was, M0 down with the vault: the term
 * taken off. The gold the mint buys from the city's own miners (GD4) it pays
 * for in new money, M0 up with the vault, so it is added back with the
 * dollars (GM1; until then the identity was false by it under Gold with a
 * gold mine).
 */
public final class CentralBank {

    /** Where the player's change to its holdings dial or its advances ceiling is written (DecisionLog, 0.7.23); null for one no city holds. Never saved: the city wires it. */
    private transient DecisionLog decisions;

    /** Wires this to its city's decision log (Game.buildWorld()). */
    public void recordTo(DecisionLog log) { decisions = log; holdingsRules.recordTo(log); }

    /**
     * Its rules for the holdings (CBK2): the pace, how the book shrinks, the
     * auction share and the law on direct purchases. Saved under their own
     * key (DataSave.holdingsRules), not in toSaveArray(), and so left alone by
     * reset() and restore(): the load path restores them after the balance
     * sheet, and a city founds a fresh bank with the defaults.
     */
    private final HoldingsRules holdingsRules = new HoldingsRules();

    /** The holdings' rules (CBK2). */
    public HoldingsRules holdingsRules() { return holdingsRules; }

    private void decided(String kind, String label) {
        if (decisions != null) decisions.record(kind, label);
    }

    /* ------------------------------------------------------------------ the dials */

    /** What the window charges over the policy rate: a quarter of a point since 0.7.7 (a point before), the Bank of Canada's own spread - its Bank Rate is the overnight target plus 25 basis points - so borrowing reserves always costs more than holding them earns, and a bank short of money is charged for it without being punished. */
    public static final double WINDOW_PENALTY = .0025;
    /** Past-due window obligations pay 500 basis points above the applicable loan rate (Federal Reserve OC10 4.2). */
    public static final double WINDOW_ARREARS_PENALTY = .05;

    /** The most the treasury may owe this bank, in months of its trailing revenue, until the player moves the dial (advancesCeilingMonths): the ceiling a new city opens with and an older save reads; past it the arrears rule decides who is paid. */
    public static final double DEFAULT_ADVANCES_MONTHS = 6;

    /** The highest the player may set that ceiling, in months of revenue - three years: a bound on the dial, not a policy. */
    public static final double MAX_ADVANCES_CEILING = 36;

    /** How many months of the treasury's revenue the ceiling is averaged over. */
    public static final int REVENUE_MONTHS = 12;

    /** The most of the city's term paper the holdings dial may aim at: all of it since 0.7.15, half before - Jerus: "central bank bond holding can ve 100% if one wants", a backstop for when the bank and investors will not hold the city's paper, or the bank is in trouble and should not be made to. */
    public static final double MAX_QE_SHARE = 1.0;

    /** The holding at which the term premium is wholly compressed: half the term paper, where it has been since 0.7.1 - MAX_QE_SHARE's value until the dial went past it (DebtManager.compression()). */
    public static final double FULL_COMPRESSION_SHARE = .5;

    /** The most it moves its book in a month: this share of the larger of the dial and the setting before it, of the term paper outstanding - a quarter, so a move from one setting to another, buying toward a new target or selling an old book, takes four months at most, and exactly four from nothing or to nothing; the Fed does not buy its whole target in a month. */
    public static final double QE_SPEED = .25;

    /** How much of the term premium a holding of FULL_COMPRESSION_SHARE takes away: all of it, at 1. */
    public static final double QE_COMPRESSION = 1.0;

    /* ------------------------------------------------------------------ the balance sheet */

    /** Advances to the commercial bank at the window: what its funding past its deposits owes here. */
    private double advancesToBank;

    /**
     * What the last settle asked the bank to repay and the reserves could not take (repayFromBank()): owed here past what its
     * funding needs, and priced at the window's rate in the next month (Bank.fundToCover()). WHY (RES3; REV-RES3b, 2026-11-27):
     * the repayment's cap left up to the whole advance owed after the bank's wholesale fell to nothing, and the month's charge
     * priced only the wholesale, so the advance still owed paid no interest; a discount window charges its unpaid balance.
     */
    private double windowDeferred;

    /** Accrued window interest not yet collected: a receivable, never an unsecured monetary advance. */
    private double windowInterestDue;
    /** The month's signed accrual less collection, saved separately from the closing receivable. */
    private double windowInterestDueChange;

    /** Advances to the treasury: its overdraft, funded by money this bank made. */
    private double advancesToTreasury;

    /** One founding unit in current money, for arithmetic tolerances. */
    private double moneyScale = 1;

    /**
     * The city's paper this bank holds, AT FACE - principal, the one
     * convention for every holder, and the figure the holdings dial is a
     * share of. What it carries the paper at is this less paperDiscount (CBAC1,
     * THE HOLDINGS DIAL). Zero until 0.7.1 filled it; an old save reads zero.
     */
    private double paperHeld;

    /**
     * ITS OWN DISCOUNT ON THAT PAPER (CBAC1): its face less what this bank
     * carries it at, signed - a premium it paid over face below nothing, a
     * discount above - every line's own (Debt.centralBankAccrete(), the
     * book's DebtManager.centralBankUnearnedDiscount()), moved by each
     * purchase at its cost, each sale and call by what leaves with the face,
     * and each month's step by the interest method (takeAccretion()). Appended
     * to the save; an older save reads nothing, its paper at face, the figure
     * it carried it at then, and its lines read nothing of their own either.
     */
    private double paperDiscount;

    /**
     * The holdings dial (0.7.1): the share of the city's outstanding domestic
     * TERM paper - serials and term loans, not notes - this bank aims to hold,
     * 0 to MAX_QE_SHARE (a half until 0.7.15, all of it since). The player's,
     * on the monetary page; saved under its own key (DataSave.qeTargetShare),
     * and an old save reads 0.
     */
    private double targetShare;

    /**
     * ...and the setting before it: the pace is struck from the larger of
     * the two, so selling a book down to a dial of nothing goes at the pace
     * it was bought at rather than slowing for ever as it shrinks. Appended
     * to the save; an old save reads 0.
     */
    private double previousTarget;

    /**
     * What the treasury paid for this bank's share of a bond it bought back
     * between two presses, and the gain or loss on it against face, both
     * settled at the top of the next month - the money retired there, inside
     * the audit's window, and the gain into that month's profit. Appended to
     * the save; an old save owes nothing.
     */
    private double redemptionDue, redemptionGainDue;

    /** What this bank owes the banking system: every dollar it has made and not taken back. See the header. */
    private double reserves;

    /** Cash in circulation outside the bank. Zero: nobody here holds any. */
    private double currency;

    /**
     * A LOSS IS NOT REMITTED. It reduces this bank's equity, and it is
     * recovered from future profits before anything is remitted again - the
     * rule real central banks run when what they pay on reserves exceeds what
     * they earn (the Federal Reserve books it as a deferred asset). What it
     * pays on reserves with nothing lent out is exactly that loss, month after
     * month, and it is money made to pay interest: it is in M0 for that reason.
     * Zero on an old save, which is a bank that has lost nothing.
     */
    private double lossCarried;

    /** Last month's profit, owed to the treasury and paid at the top of this one. Zero on an old save. */
    private double remittanceDue;

    /**
     * THE CEILING AS A DIAL (0.7.2): the most the treasury may owe here, in
     * months of its trailing revenue, 0 to MAX_ADVANCES_CEILING. Batch B
     * found six months "binds within months of first drawing in a small
     * city", so it is the player's now, on the monetary page beside the rate,
     * the autopilot and the holdings dial. Saved under its own key
     * (DataSave.advancesCeilingMonths); an older save reads
     * DEFAULT_ADVANCES_MONTHS, the constant it was. Months, not money, so a
     * reform does not move it.
     */
    private double advancesCeilingMonths = DEFAULT_ADVANCES_MONTHS;

    /* ------------------------------------------------------------------ the month */

    private double issued, retired;
    private double advancedToBank, repaidByBank;
    private double advancedToTreasury, repaidByTreasury;
    /** The reserves the treasury's repayment met this month, the most it could take (NO MORE THAN IT MADE); a month's figure, not saved: read in the month it is made. */
    private double repaymentMet;
    private double interestOnReserves, windowInterest, advancesInterest;
    private double remitted;
    /** The holdings' month (0.7.1): paid for paper and received for it, the coupons and principal on it, what a buyback redeemed, and the gains and losses against face. */
    private double boughtPaper, soldPaper, paperCoupons, paperRedeemed, boughtBack, paperGains;
    /** ...and its premium amortised (below nothing) or discount accreted, by the interest method, every line's (CBAC1): not cash, in the profit. */
    private double paperAccreted;
    /** ...and of what it paid for paper, what it paid the households for theirs (0.7.15): money made and paid straight into their savings. */
    private double boughtFromHouseholds;
    /** ...and what it paid the world for the city's paper it holds (CD2, slice 5): money made and paid abroad. A month's, not saved. */
    private double boughtFromWorld;
    /** ...and what it paid the treasury at issue, and the par it took, rolling its own maturing paper (0.7.15, round 2): money made into the treasury's cash. */
    private double boughtAtIssue, parAtIssue;
    /** ...and what it paid the treasury for its auction share (CBK2): new paper past its own rollover, under the law on direct purchases, and its par. A month's. */
    private double boughtAtAuction, parAtAuction;
    /** The defence's month (0.7.2): the local price of the vault's dollars sold at this month's reprice - equity spent, not money destroyed. */
    private double defendedThisMonth;
    /** The mirror of the defence (XR2): the local price of the dollars it bought for the vault this month at the strong edge of a band or a peg, in money made and paid abroad for them. */
    private double dollarsBought;
    /** The gold's own defence (FB14): the local price of the gold the mint paid out at the last reprice under Gold, retired here this month - M0 falls with the gold (THE GOLD'S OWN DEFENCE). A month's, not saved. */
    private double goldRedeemed;

    /** New D$ paid for domestically mined gold this month (GD4). */
    private double goldMinted;

    /** New D$ paid for domestically mined gold since founding (GD4). */
    private double goldMintedLifetime;

    /* ------------------------------------------------------------------ the city's life */

    /** Advanced to the treasury since founding - "printed since founding". Zero on an old save. */
    private double printedLifetime;
    private double issuedLifetime, retiredLifetime, remittedLifetime;
    /** Paid for the city's paper and received for it since founding (0.7.1). Appended to the save; zero on an old one. */
    private double boughtPaperLifetime, soldPaperLifetime;
    /** ...and of what it paid, what it paid the households since founding (0.7.15). Appended to the save; zero on an old one. */
    private double boughtFromHouseholdsLifetime;
    /** ...and what it paid at issue for its own maturing paper rolled, and the par, since founding (0.7.15, round 2). Appended to the save; zero on an old one. */
    private double boughtAtIssueLifetime, parAtIssueLifetime;
    /** ...and what it paid for its auction share, and the par, since founding (CBK2). Appended to the save; zero on an old one. */
    private double boughtAtAuctionLifetime, parAtAuctionLifetime;
    /**
     * WHAT IT HAS LENT THE TREASURY AT AUCTION LATELY (CBK2): its auction
     * share's payments, each month's added and the whole falling a
     * FINANCING_MONTHS-th a month - about the last year's, the measure the
     * real cases are sized in (a share of a year's GDP). Expectations reads it
     * (financed()). Appended to the save; zero on an old one, which bought
     * nothing past its rollover.
     */
    private double financedLately;
    /** Spent defending the currency since founding (0.7.2): the vault's dollars at the rates they were sold at. Appended to the save; zero on an old one. */
    private double defendedLifetime;
    /** ...and what it paid, in money made, for the dollars it bought for the vault since founding (XR2). Appended to the save; zero on an old one. */
    private double dollarsBoughtLifetime;
    /** ...and the gold the mint paid out under Gold since founding, the D$ it took back retired (FB14). Appended to the save; zero on an old one. */
    private double goldRedeemedLifetime;
    /** The local price of the gold the mint paid out at the last reprice, owed here and retired at the top of the next month (FB14; settleGoldRedeemed()). Saved, because a save falls between the two; none on an old one. */
    private double goldRedeemDue;

    /** The treasury's revenue, the last REVENUE_MONTHS of it, for the ceiling. Empty on an old save, which has no ceiling until a month is struck. */
    private final double[] revenue = new double[REVENUE_MONTHS];
    private int revenueFilled, revenueNext;

    /** Where the vault is read from. Game hands it ForeignAccounts; a harness's bare bank reads none. */
    private final java.util.function.DoubleSupplier vault;

    public CentralBank() { this(() -> 0); }

    public CentralBank(java.util.function.DoubleSupplier vault) {
        this.vault = vault == null ? () -> 0 : vault;
    }

    /**
     * Clears the month's flows. Called at the top of a month, before anything moves. Since CBK1 it first files the month that
     * ended - its lines as last month's and its sheet in the year's ring - and notes M0 as this month opens (fileMonth(): reads only).
     */
    public void startMonth() {
        fileMonth();
        struckProfit = lossRecovered = toRemit = lossAdded = 0;
        issued = retired = 0;
        advancedToBank = repaidByBank = 0;
        advancedToTreasury = repaidByTreasury = repaymentMet = 0;
        interestOnReserves = windowInterest = advancesInterest = 0;
        windowInterestDueChange = 0;
        remitted = 0;
        boughtPaper = soldPaper = paperCoupons = paperRedeemed = boughtBack = paperGains = 0;
        paperAccreted = 0;
        boughtFromHouseholds = boughtFromWorld = 0;
        boughtAtIssue = parAtIssue = 0;
        boughtAtAuction = parAtAuction = 0;
        defendedThisMonth = 0;
        dollarsBought = 0;
        goldRedeemed = 0;
        goldMinted = 0;
    }

    private void issue(double x)  { reserves += x; issued += x;  issuedLifetime += x; }
    private void retire(double x) { reserves -= x; retired += x; retiredLifetime += x; }

    /* ============================ THE WINDOW ============================
     *
     * The commercial bank's funding past its deposits, borrowed here instead
     * of abroad. Its cash position already carries the loan - a negative cash
     * balance IS borrowing, see Bank's FUNDING SIDE - so what moves at the
     * settle is this ledger and the bank's POOL in the audit, which is its
     * cash plus what it owes the window (MoneyAudit.pools()). An advance is
     * money made; a repayment is money destroyed.
     * ==================================================================== */

    private java.util.function.DoubleSupplier windowCapacity = () -> 0;

    /** The borrower's lendable collateral, supplied by the bank; never reconstructed from M0. */
    public void setWindowCapacity(java.util.function.DoubleSupplier capacity) {
        windowCapacity = java.util.Objects.requireNonNull(capacity);
    }

    public double getWindowCapacity() { return Math.max(0, windowCapacity.getAsDouble()); }

    /** Money made and lent to the commercial bank, capped by its remaining eligible collateral. */
    public double advanceToBank(double x) {
        x = Math.min(x, Math.max(0, getWindowCapacity() - advancesToBank - windowInterestDue));
        return issueWindowAdvance(x);
    }

    /** Posts an amount already capped in this operation; no economic mutation intervenes. */
    private double issueWindowAdvance(double x) {
        if (!(x > 0)) return 0;
        advancesToBank += x;
        advancedToBank += x;
        issue(x);
        if (windowProbeForTest != null) windowProbeForTest.advanced(x);
        return x;
    }

    /**
     * ...and repaid, which destroys it: no more than this bank has made (its reserves), as settleGoldRedeemed() retires, and the rest
     * left owed here for the next settle. WHY (RES3, 2026-11-26): the repayment was capped only at what was owed, so a month whose
     * other retirements had spent the reserves took M0 below nothing - GoldStandardCheck's moving-down town at m140-154, reserves
     * -3.1 to -38.1 with no currency out, the cover over it infinite - and a bank pays back only out of reserves it holds.
     */
    public double repayFromBank(double x) {
        double paid = Math.min(Math.min(Math.max(0, x), advancesToBank), Math.max(0, reserves));
        if (paid <= 0) return 0;
        advancesToBank -= paid;
        repaidByBank += paid;
        retire(paid);
        return paid;
    }

    /**
     * Brings the window to what the bank owes past its deposits, once a month
     * at the settle: advances the difference or takes the repayment. The
     * repayment comes first out of anything spare, in the order the funding
     * side has always shed its wholesale tranche before its deposit one.
     */
    public void settleWindow(double owed) {
        if (windowProbeForTest != null) windowProbeForTest.settle(false);
        double target = Math.max(0, owed);
        if (target > 0) target = Math.min(target, Math.max(0, getWindowCapacity() - windowInterestDue));
        windowDeferred = 0;
        if (target > advancesToBank) issueWindowAdvance(target - advancesToBank);
        else if (target < advancesToBank) {
            double asked = advancesToBank - target;
            windowDeferred = asked - repayFromBank(asked);
        }
        if (windowProbeForTest != null) windowProbeForTest.settle(true);
    }

    /** Told of each settle of the window, false as it opens and true once it has closed, and of each advance as it is posted (WM1). */
    interface WindowProbe {
        void settle(boolean closed);
        void advanced(double x);
    }

    /** Where the playtest's audit reads what the window was struck under (LongPlaytest.WindowWatch). Null outside a harness, where nothing is read for it. */
    WindowProbe windowProbeForTest;

    /** What the last settle left owed past the bank's funding, the reserves short of it: the next month's charge prices what the tranche has not grown back into. */
    public double getWindowDeferred() { return windowDeferred; }

    /** Interest on reserves: the policy rate on the bank's spare cash, paid in money made for it. */
    public double payInterestOnReserves(double x) {
        if (!(x > 0)) return 0;
        interestOnReserves += x;
        issue(x);
        return x;
    }

    /**
     * Accrues the window's bill and collects what reserves can pay, including older unpaid interest. Any advance to fund the
     * payment still needs collateral. The rest remains a receivable and the bank's payable; only collection destroys money.
     * WHY (CBK3 merging RES3): issuing through an internal bypass broke the collateral ceiling, while retiring the full bill
     * after a refused advance made M0 negative. Neither an unpaid bill nor a missing reserve may be erased.
     */
    public double chargeWindow(double x) {
        double bill = x > 0 ? x : 0;
        windowInterest += bill;
        windowInterestDue += bill;
        double paid = Math.min(windowInterestDue, Math.max(0, reserves));
        windowInterestDue -= paid;
        if (paid > 0) retire(paid);
        if (windowInterestDue > 0) {
            // Reclassify an existing receivable as issued principal, immediately collected.
            // Principal still fits raw collateral; total exposure is unchanged, with no cash available for another purchase.
            double refinanced = Math.min(windowInterestDue, Math.max(0, getWindowCapacity() - advancesToBank));
            if (refinanced > 0) {
                windowInterestDue -= refinanced;
                issueWindowAdvance(refinanced);
                retire(refinanced);
                paid += refinanced;
            }
        }
        windowInterestDueChange += bill - paid;
        return paid;
    }

    /* ============================ THE TREASURY ============================ */

    /*
     * ----- NO MORE THAN IT MADE (GM1, 2026-12-13) -----
     *
     * A central bank takes back only its own money: what it has made and not
     * taken back, its reserves here. The window's repayment (RES3) and its
     * interest (CBK3) and the gold's retirement (FB14) already stopped there;
     * the treasury's repayment, its interest, the coupons and principal on the
     * paper held here and a buyback's settle did not, so a city whose gold had
     * taken nearly all of its money home went under nothing on the next of
     * them: a D$156k custom founding with the start-on-gold box and five years
     * of no taxes, M0 D$-19.9k in month 134, D$-56.6k at its lowest, as the
     * treasury repaid an overdraft whose money the gold had already retired,
     * and the cover read the bank as fully covered.
     *
     * What a real one does with a payment owed to it past its money: it cannot
     * be paid in money that does not exist. A treasury owing its central bank
     * more than that carries the rest on its overdraft there (the Bank of
     * England's Ways and Means advances); a bank short of reserves borrows
     * them at the window ("the market is in the Bank" of the 19th century's
     * gold drains); a maturing bond the central bank holds is rolled, not paid
     * (the Federal Reserve's add-ons at auction); and an open-market sale is
     * paid in reserves, so it drains no more than there are. So here: the
     * treasury repays its overdraft no further than the reserves, the rest
     * still owed; and a payment the treasury makes here past the reserves -
     * interest on the overdraft, a coupon, principal, a buyback - is taken
     * whole, its part past them lent back on the overdraft as it is paid,
     * made as an advance and taken back in the same step, so M0 falls by what
     * the reserves held and no further. Every dollar is on a line: the
     * payment's own and "+ centralbank AdvancedToTreasury" for what was lent
     * back, which the treasury is handed back (Game.centralBankLentBack()).
     * The open-market sale is sized to the reserves where it is planned
     * (Game.holdingsPlan()). A city never on gold did not reach it (M0 at
     * least D$2.07k in every preset founded off the box), and its month is
     * unchanged.
     */

    /** What of a payment this bank can take back in its own money: no more than it has made and not taken back (its reserves), never under nothing. */
    private double takable(double x) { return Math.min(Math.max(0, x), Math.max(0, reserves)); }

    /**
     * A treasury payment of x to this bank, booked on its own line by the caller first: retired whole, the part past the reserves lent
     * back on the overdraft as it is paid (NO MORE THAN IT MADE), so M0 falls by what the reserves held. Returns what the treasury paid
     * in money; it is handed the rest back, the advance.
     *
     * WHY the reserves are debited by what was paid and not by issue() then retire() (REV-GM1, 2026-12-13): issuing the lent part and
     * retiring the whole took 0.09 of reserves under a payment of 0.45 to (0.09 + 0.36) - 0.45, -2^-54, an M0 under nothing that the
     * cover reads as covered. The month's and the lifetime's issue and retirement still count both gross.
     */
    private double takeFromTreasury(double x) {
        double paid = takable(x);
        double lent = x - paid;
        if (lent > 0) {
            advancesToTreasury += lent;
            advancedToTreasury += lent;
            printedLifetime += lent;
            issued += lent;
            issuedLifetime += lent;
        }
        retired += x;
        retiredLifetime += x;
        reserves -= paid;
        return paid;
    }

    /** The treasury's shortfall, advanced in money made for it. What the screens call printing. */
    public double advanceToTreasury(double x) {
        if (!(x > 0)) return 0;
        advancesToTreasury += x;
        advancedToTreasury += x;
        printedLifetime += x;
        issue(x);
        return x;
    }

    /** ...and repaid out of cash above zero, which destroys it: no further than the reserves, the rest still owed (NO MORE THAN IT MADE). */
    public double repayFromTreasury(double x) {
        repaymentMet = Math.max(0, reserves);
        double paid = Math.min(takable(x), advancesToTreasury);
        if (paid <= 0) return 0;
        advancesToTreasury -= paid;
        repaidByTreasury += paid;
        retire(paid);
        return paid;
    }

    /** What a month on the advances outstanding costs at this policy rate. */
    public double advancesInterestDue(double policyAnnual) {
        return interestOn(advancesToTreasury, policyAnnual);
    }

    /** The rate a year the advances are charged at this policy rate: the rate itself, never below nothing. */
    public static double advanceRate(double policyAnnual) {
        return Math.max(0, policyAnnual);
    }

    /** What a month on this much of the advances costs at this policy rate - advancesInterestDue()'s sum, for an advance not yet drawn (UX16: the overdraft a build page quotes). */
    public static double interestOn(double advance, double policyAnnual) {
        return advance * advanceRate(policyAnnual) / 12;
    }

    /** The treasury's interest on its advances: income here, and money destroyed; past the reserves, lent back on the overdraft (NO MORE THAN IT MADE). Returns what it paid in money. */
    public double chargeAdvances(double x) {
        if (!(x > 0)) return 0;
        advancesInterest += x;
        return takeFromTreasury(x);
    }

    /**
     * The profit, to the treasury: last month's, struck at closeMonth() and
     * paid at the top of this one - a revenue line, "Central bank remittance".
     * Money made, because a central bank pays out of nothing but its own books.
     *
     * @return what the treasury receives
     */
    public double remit() {
        double x = remittanceDue;
        remittanceDue = 0;
        if (!(x > 0)) return 0;
        remitted += x;
        remittedLifetime += x;
        issue(x);
        return x;
    }

    /**
     * Strikes the month's profit and decides what is owed to the treasury.
     *
     * Interest on the window and on the advances, and since 0.7.1 the coupons
     * on the paper held and the gains and losses on what it sold and was
     * bought back from it - against what it carried the paper at since CBAC1,
     * with the month's premium amortised or discount accreted beside them, and
     * nothing for what it bought; less interest paid on reserves. A profit first makes good
     * any loss still carried and the rest is remitted next month; a loss is
     * carried. Called once, at the bottom of the month, after the commercial
     * bank has settled.
     */
    public void closeMonth() {
        double profit = monthProfit();
        // CBK1: what the strike did, written beside it for the income statement - the same figures, read by nothing in the month.
        struckProfit += profit;
        if (profit > 0) {
            double recovered = Math.min(lossCarried, profit);
            lossCarried -= recovered;
            remittanceDue += profit - recovered;
            lossRecovered += recovered;
            toRemit += profit - recovered;
        } else if (profit < 0) {
            lossCarried += -profit;
            lossAdded += -profit;
        }
    }

    /** This month's income less what reserves cost, so far. */
    public double monthProfit() {
        return windowInterest + advancesInterest + paperCoupons + paperAccreted + paperGains - interestOnReserves;
    }

    /* ======================== THE HOLDINGS DIAL (0.7.1) ========================
     *
     * Jerus: "the central bank would buy gbonds or sell gbonds from thin air
     * basically (the feds sheet would show how much debt it holds, like debt
     * to itself aka money printing, like QE and QT, just like USA does ... to
     * manipulate the rate accordingly?"
     *
     * QUANTITY, beside the price. The dial is a share of the city's term
     * paper to hold (targetShare); once a month, after the treasury has
     * settled with this bank and before the market is priced, Game moves the
     * holding toward it by at most stepFor() (Game's THE HOLDINGS DIAL, AT THE
     * TOP OF THE MONTH). BUYING is from the commercial bank,
     * at the curve's market value, in money made for it - reserves up, M0 up,
     * the commercial bank's book down by the face - and since 0.7.15, once the
     * bank has no more to sell, from the households, at the same value, the
     * money paid into their savings (buyPaperFromHouseholds()), so the dial's
     * whole range, MAX_QE_SHARE, can be reached. SELLING is to the commercial
     * bank only, the reverse, and destroys the money.
     *
     * AT ISSUE ONLY TO ROLL ITS OWN (0.7.15, round 2). Until 0.7.15 this read
     * "Never at issue: a central bank buying from its own treasury is
     * monetisation, which is the advances' line, not this one." It still never
     * lends the treasury new money at issue. But what it holds of a piece
     * falling due is replaced at issue, par for par, as the Federal Reserve
     * rolls its own - the Federal Reserve Bank of New York, "FAQs: Treasury
     * Rollovers": "the Desk rolls over the SOMA's maturing Treasury security
     * holdings by replacing maturing holdings with securities issued at
     * Treasury auctions ... by placing non-competitive bids at Treasury
     * auctions equal in par amount to the value of holdings maturing on the
     * issue date of the securities being auctioned, allocated proportionally
     * across those securities by announced offering amount"; the bids "are
     * treated as add-ons to announced auction sizes", and "Noncompetitive
     * bidders receive the stop-out rate, yield or discount margin determined
     * by the competitive auction process." Until then the treasury repaid its
     * maturing par, the rollover sold the replacement to the commercial bank,
     * and this bank bought it back from the bank over the months after - and
     * a bank whose paper it had bought held nothing else and funded the whole
     * issue at the window, and failed on it (0.7.15's round 1 ensembles). So
     * buyAtIssue(): the par of its maturing holding, at the issue's own price,
     * in money made for it, on top of what the market is sold - while its
     * dial is at or above what it holds; over its dial, as the Fed's QT let
     * it, the part it holds past the dial runs off; and less what the
     * treasury's surplus pays off once the market's part is paid
     * (Jerus: "Surplus pays everyone"; Game, THE CENTRAL BANK ROLLS ITS OWN,
     * AT ISSUE).
     *
     * AT AMORTISED COST (CBAC1, 2026-12-02). Until CBAC1 the paper was carried
     * at face and what it paid over face was a loss the month it paid it (under
     * face a gain), so a purchase at a premium took the whole premium out of
     * that month's profit and the remittance: BPM1's call 4 found it beside
     * the commercial bank's floor. A real central bank carries its bonds at
     * amortised cost: the Federal Reserve's balance sheet has "unamortized
     * premiums on securities held outright" and "unamortized discounts" beside
     * the face, amortised on an effective-interest basis over the life
     * (docs/queue/CBAC1-notes.md). So what it pays is its cost: the face goes
     * on the book at face, and the premium or discount past it is its own
     * discount on each line (paperDiscount, Debt.centralBankCostDiscount),
     * amortised into its profit by the interest method each month
     * (takeAccretion(), Debt.centralBankAccrete()) - over the paper's life the
     * profit is the coupons less the premium, or plus the discount, and the
     * remittance carries it to the treasury as it is earned. Nothing is booked
     * the day it buys. A sale or a call books the price less what it carried
     * the face at; at maturity it carries the face, to the cent. The coupons on
     * its share are paid it by the treasury and destroyed, and come back as the
     * remittance the month after: "debt to itself".
     * ==================================================================== */

    /**
     * Buys this much face for this price, in money made for it. The commercial bank is paid the price. At its cost (CBAC1): the
     * face less the price joins its own discount (a premium below nothing), and nothing is booked to the month's profit.
     */
    public double buyPaper(double price, double face) {
        if (!(price > 0) || !(face > 0)) return 0;
        issue(price);
        paperHeld += face;
        paperDiscount += face - price;
        boughtPaper += price;
        boughtPaperLifetime += price;
        return price;
    }

    /**
     * Buys this much face from the households for this price, in money made
     * for them (0.7.15): the paper the bank could not sell it. The same
     * purchase as buyPaper() - the money made, the face on the book at its
     * cost (CBAC1) - and counted apart, so
     * MoneyAudit can declare the money made arriving (MONEY, with the rest of
     * boughtPaper) and leaving the pools for the households' savings
     * (DOMESTIC), as a sale of theirs to the desk leaves them.
     */
    public double buyPaperFromHouseholds(double price, double face) {
        double paid = buyPaper(price, face);
        boughtFromHouseholds += paid;
        boughtFromHouseholdsLifetime += paid;
        return paid;
    }

    /**
     * Buys this much face from the world for this price (CD2, slice 5), in
     * money made for it, the last the dial reaches: the same purchase as
     * buyPaper(), counted apart because the money made leaves the city for
     * the world - MoneyAudit declares it made (MONEY, with the rest of
     * boughtPaper) and leaving the pools abroad (FINANCIAL), a financial
     * outflow the currency sees.
     */
    public double buyPaperFromWorld(double price, double face) {
        double paid = buyPaper(price, face);
        boughtFromWorld += paid;
        return paid;
    }

    /**
     * Its auction share (CBK2): this much face of the city's new term paper,
     * past its own rollover, for this price - the auction's own on each unit
     * of face - paid to the treasury in money made for it, under the law on
     * direct purchases (HoldingsRules). The purchase buyAtIssue() makes, and
     * so MoneyAudit's: "+ centralbank BoughtPaper", money made (the money
     * statement's ISSUED), arriving in the treasury's pool and declared
     * nowhere else. Counted apart from the rollover, for the statements, the
     * screens and what it has lent the treasury lately (financedLately).
     */
    public double buyAtAuction(double price, double face) {
        double paid = buyPaper(price, face);
        if (paid > 0) {
            boughtAtAuction += paid;
            parAtAuction += face;
            boughtAtAuctionLifetime += paid;
            parAtAuctionLifetime += face;
        }
        return paid;
    }

    /**
     * Its add-on at issue (0.7.15, round 2): this much face of the city's new
     * paper for this price - the issue's own price on each unit of face -
     * paid to the treasury in money made for it. The same purchase as
     * buyPaper(): the money made, the face on the book at its cost, the
     * premium or discount earned off over the life into the month's profit
     * and so back to the treasury as the remittance (CBAC1). Counted apart,
     * for the playtest and the screens.
     * MoneyAudit's "+ centralbank BoughtPaper" carries it with the rest: the
     * money arrives in the treasury's pool, and nothing else is declared.
     */
    public double buyAtIssue(double price, double face) {
        double paid = buyPaper(price, face);
        if (paid > 0) {
            boughtAtIssue += paid;
            parAtIssue += face;
            boughtAtIssueLifetime += paid;
            parAtIssueLifetime += face;
        }
        return paid;
    }

    /**
     * This bank's part of what an open-market sale may fetch: the reserves it is paid in (NO MORE THAN IT MADE), never under nothing,
     * less what the top of the next month takes back of them first, in the month's own order and the settlements' own arithmetic: a buyback
     * of the paper it holds (settleRedemptions(), first), then the gold the mint paid out at the reprice (settleGoldRedeemed()). In the
     * month, at the sale, both are settled and it is the reserves. Game.pressRoom() takes the treasury's part off it, and that is the one
     * figure the Policy screen's quote and the sale read.
     * WHY in that order and that arithmetic (REV-GM1, delta 2): the gold taken off first quoted 2^-54 on reserves of 1 with 0.7 of gold and
     * 0.3 of buyback due, where the settlement leaves exactly nothing; and quoted on the reserves alone (delta 1), the screen promised paper
     * a pending gold retirement left no reserves to sell.
     */
    public double saleRoom() {
        double r = reserves;
        r -= Math.min(Math.max(0, redemptionDue), Math.max(0, r));
        r -= Math.min(Math.max(0, goldRedeemDue), Math.max(0, r));
        return Math.max(0, r);
    }

    /** ...and sells it back, which destroys the price; its own discount on the face leaves with it pro rata to the book (see the next). */
    public double sellPaper(double price, double face) {
        return sellPaper(price, face, ownOn(face));
    }

    /**
     * ...with `own`, its own discount on the face sold, the lines' (Debt.sell() returns it): the gain is the price less what it
     * carried the face at, the face less its own (CBAC1; against face until then).
     */
    public double sellPaper(double price, double face, double own) {
        if (!(price > 0) || !(face > 0)) return 0;
        retire(price);
        paperHeld = Math.max(0, paperHeld - face);
        paperDiscount -= own;
        soldPaper += price;
        soldPaperLifetime += price;
        paperGains += price - (face - own);
        return price;
    }

    /** Its own discount on this much of its face, pro rata to the book, and all of it on the whole book: for a caller with no lines. */
    private double ownOn(double face) {
        if (!(face > 0) || !(paperHeld > 0)) return 0;
        return face >= paperHeld ? paperDiscount : paperDiscount * face / paperHeld;
    }

    /**
     * ITS PREMIUM AMORTISED, ITS DISCOUNT ACCRETED (CBAC1): the month's step on its own discount by the interest method, every line's
     * (DebtManager.getAccretedForCentralBank(), struck in processAllDebts() before the month's payments), into the month's profit: a
     * discount accretes above nothing, a premium amortises below it. Not cash: the money follows as the remittance.
     */
    public void takeAccretion(double step) {
        if (!(step != 0) || !Double.isFinite(step)) return;
        paperDiscount -= step;
        paperAccreted += step;
    }

    /** The coupon on its share, from the treasury: income here, and money destroyed; past the reserves, lent back on the overdraft (NO MORE THAN IT MADE). Returns what it paid in money. */
    public double takeCoupon(double x) {
        if (!(x > 0)) return 0;
        paperCoupons += x;
        return takeFromTreasury(x);
    }

    /**
     * Principal repaid on its share: off the book at face, and destroyed; past the reserves, rolled into the overdraft (NO MORE THAN IT
     * MADE). Its own discount stays on what is left (the interest method's, to nothing by maturity). Returns what it paid in money.
     */
    public double takePrincipal(double x) {
        if (!(x > 0)) return 0;
        paperHeld = Math.max(0, paperHeld - x);
        paperRedeemed += x;
        return takeFromTreasury(x);
    }

    /**
     * The treasury buys back a bond this bank holds part of, between two
     * presses: the face comes off the book now, and the price and the gain
     * against face wait for the top of the next month (settleRedemptions()),
     * where the audit can see the money destroyed.
     */
    public void paperBoughtBack(double price, double face) {
        paperBoughtBack(price, face, ownOn(face));
    }

    /** ...with `own`, its own discount on the face bought back, the line's: the gain is the price less what it carried it at (CBAC1). */
    public void paperBoughtBack(double price, double face, double own) {
        if (face > 0) paperHeld = Math.max(0, paperHeld - face);
        paperDiscount -= own;
        if (price > 0) redemptionDue += price;
        redemptionGainDue += Math.max(0, price) - (Math.max(0, face) - own);
    }

    /**
     * ...and settled: the price destroyed, the gain into this month's profit; past the reserves, lent back on the overdraft (NO MORE THAN
     * IT MADE). Called at the top of the month, inside the audit's window. Returns what the treasury paid in money: the rest of
     * getRedemptionDue() as it was read before is handed back to it.
     */
    public double settleRedemptions() {
        double x = redemptionDue;
        redemptionDue = 0;
        paperGains += redemptionGainDue;
        redemptionGainDue = 0;
        if (!(x > 0)) return 0;
        boughtBack += x;
        return takeFromTreasury(x);
    }

    /** What the treasury has paid for this bank's share of a buyback and it has not yet settled: carried in the treasury's pool until it has. */
    public double getRedemptionDue() { return redemptionDue; }

    public double getTargetShare()   { return targetShare; }
    public double getPreviousTarget() { return previousTarget; }

    /** The dial, held to 0..MAX_QE_SHARE. Moving it remembers where it was, for the pace. */
    public void setTargetShare(double share) {
        double to = Double.isFinite(share) ? Math.max(0, Math.min(MAX_QE_SHARE, share)) : 0;
        if (to != targetShare) {
            previousTarget = targetShare;
            decided(DecisionLog.CENTRAL_BANK, "Central bank to hold " + DecisionLog.pct(to) + " of the city's paper");
        }
        targetShare = to;
    }

    /**
     * The dial as a save left it, WITHOUT moving the memory of where it was:
     * the load path's setter. Going through setTargetShare() from the empty
     * bank restore() founds would record "it was 0 before" for every reloaded
     * city, and a move saved half way through would resume at the slower
     * pace of its new setting alone (found by the 0.7.1 docs pass).
     */
    public void restoreTargetShare(double share) {
        targetShare = Double.isFinite(share) ? Math.max(0, Math.min(MAX_QE_SHARE, share)) : 0;
    }

    /**
     * The most the book may move this month, at face, against this much term
     * paper outstanding: the pace dial's share of it (CBK2), or at Auto, the
     * pace before CBK2, QE_SPEED of the larger of the dial, the setting before
     * it and the share it actually holds. Both ways: what the open market buys
     * or sells, and under a set pace or runoff only, what runs off too
     * (runoffCap()).
     */
    public double stepFor(double termPrincipal) {
        if (!(termPrincipal > 0)) return 0;
        double pace = holdingsRules.pace();
        if (pace > 0) return pace * termPrincipal;
        double held = paperHeld / termPrincipal;
        return QE_SPEED * Math.max(Math.max(targetShare, previousTarget), held) * termPrincipal;
    }

    /**
     * THE RUNOFF'S CAP (CBK2): the most of its maturing paper past its dial it
     * lets run off in a month rather than roll, at face. The Fed's 2022 rule
     * (FOMC, "Plans for Reducing the Size of the Federal Reserve's Balance
     * Sheet", May 4, 2022): principal "reinvested to the extent that they
     * exceed monthly caps". Under runoff only, or a pace the player set, it is
     * the pace (stepFor()); at Auto with sales, the rule before CBK2, no cap:
     * all of what it holds past its dial runs off, and the sales do the rest.
     */
    public double runoffCap(double termPrincipal) {
        if (holdingsRules.runoffOnly() || holdingsRules.pace() > 0) return stepFor(termPrincipal);
        return Double.POSITIVE_INFINITY;
    }

    /* ========================= THE DEFENCE (0.7.2) =========================
     *
     * the-central-bank.md section 8: "a defence that spends: the central bank
     * sells dollars from the vault for local money, which destroys M0 - the
     * classic, and what the founding US$1B is for." Jerus had already decided
     * which way it runs: the vault is spent only when the currency would
     * fall (ForeignAccounts, A RESERVE DEFENDS A CURRENCY - when the push
     * would weaken it, until XR1 retired the push).
     *
     * A CAPITAL TRANSACTION AGAINST THE WORLD, NOT A RETIREMENT, and this is
     * where the model reads differently from the textbook it was briefed
     * from, the way RESERVES ARE A LEDGER above does. In a textbook the
     * importer buys the dollars from its bank, which buys them here: the
     * importer's deposit falls, the bank's reserves fall, M2 and M0 shrink
     * together. In this city the deficit's local money has ALREADY left the
     * pools - an import is paid in local money and the audit sees it cross
     * the edge to the world (Scope.TRADE), so the deposit half of the
     * textbook happened the day the goods were bought. What is left is the
     * world holding that money and selling it, which is the push, and the
     * defence is this bank buying the world's claim with the vault's dollars.
     * None of what it buys is money this bank made, and M0 is a ledger of
     * exactly that. The first build of this (2026-09-22) retired the price
     * anyway and took M0 below nothing - seed 0 ended at -$255M, a bank that
     * had destroyed more than it ever made. So: the vault falls by the
     * dollars, this bank's equity falls by their local price, and M0 does not
     * move. Nothing goes through issued or retired, and nothing through the
     * month's profit - it is capital spent, not a loss for the remittance to
     * recover (lossCarried).
     *
     * NO POOL MOVES, so the audit declares nothing, and nothing waits to
     * settle: it is booked where it happens, at the reprice, after the audit
     * (NOTHING AFTER THE AUDIT MAY MOVE A POOL, Game.nextMonth() - the vault
     * is not a pool). Charging the commercial bank's cash instead, as the
     * design first read, would have charged the city a second time for a
     * deficit it had already paid, and since deposits are not the commercial
     * bank's liabilities here (Bank, THE THREE STATEMENTS) it would have come
     * straight out of the bank's equity.
     *
     * THE MIRROR OF THE DEFENCE (XR2, ForeignAccounts, THE REGIMES): in the
     * purchases the hold makes (XR5: a band's strong edge, or a peg whose free
     * rate is under it), the vault BUYS dollars, and by default this bank pays
     * for them in new money (the SNB's 2011-2015, its balance sheet from CHF 250
     * billion to 640 billion). The vault is up by the dollars, M0 is up by
     * their local price, and equity is
     * where it was: the assets grew by what the liabilities grew by. The money
     * made goes abroad for the dollars, so MoneyAudit declares it twice - made
     * (MONEY, "+ centralbank IssuedForDollars") and paid abroad (RESERVE, "-
     * centralbank DollarsBoughtAbroad") - and no pool moves, so issued less
     * retired is still M0's move to the cent. Unlike the defence it is settled
     * at the top of the month after the reprice, inside the audit's window
     * (Game.settleTheEdge()), like the treasury's redemptions.
     * ======================================================================== */

    /**
     * The vault's dollars were sold at the reprice for this much local money.
     * The equity line and nothing more: the vault itself is ForeignAccounts',
     * and equity is lower by the sale already because it reads the vault.
     */
    public void dollarsSold(double local) {
        if (!(local > 0) || !Double.isFinite(local)) return;
        defendedThisMonth += local;
        defendedLifetime += local;
    }

    /** Spent defending the currency at this month's reprice, at the rate the dollars were sold at. */
    public double getDefendedThisMonth()  { return defendedThisMonth; }
    /** ...and since founding. */
    public double getDefendedLifetime()   { return defendedLifetime; }

    /**
     * Spent defending the currency since founding: the local price of every
     * dollar the defence has sold. The line under equity that says why equity
     * is lower - it is lower already, through the vault it reads.
     */
    public double vaultSpent() { return defendedLifetime; }

    /**
     * Pays this much local money, made for the purpose, for the dollars the
     * vault bought at the strong edge (the mirror of the defence; Game
     * .settleTheEdge()). The money is made - M0 rises, reserves are the ledger
     * of what this bank made - and leaves the city for the dollars.
     *
     * @return what was paid
     */
    public double buyDollarsForVault(double local) {
        if (!(local > 0) || !Double.isFinite(local)) return 0;
        issue(local);
        dollarsBought += local;
        dollarsBoughtLifetime += local;
        return local;
    }

    /*
     * ----- THE GOLD'S OWN DEFENCE (FB14; GD3's review, item 6) -----
     *
     * Under Gold the vault's gold sold at the weak point is the mint paying
     * out gold for the D$ presented to it, and a gold standard destroys what
     * it takes back: the notes come home and M0 falls with the gold. Until
     * FB14 it was booked as a peg's defence (dollarsSold(): equity spent, M0
     * where it was), so the cover - the gold at the mint price over M0 - fell
     * by the whole sale over an M0 that did not move, faster than under any
     * gold standard. Now the gold's local price is owed here at the reprice
     * (goldPaidOut(), Game's reprice) and retired at the top of the next
     * month (settleGoldRedeemed()), inside the audit's window, as the edge's
     * dollars are paid for (buyDollarsForVault()): MoneyAudit declares it
     * twice, retired (MONEY, "- centralbank RetiredForGold") and taken back
     * from abroad (RESERVE, "+ centralbank TakenBackForGold"), so no pool
     * moves and issued less retired is still M0's move. It retires no more
     * than this bank has made (its reserves): what a sale fetched past that
     * is spent from equity, as a peg's defence is. Equity is where it was
     * (the vault and M0 down together), so vaultInNewMoney() takes it off.
     * Only Gold's: a peg, Canada's gold among them, still spends equity.
     */

    /** The gold the mint paid out at this month's reprice under Gold fetched this much local money: owed here, and retired at the top of the next month. */
    public void goldPaidOut(double local) {
        if (!(local > 0) || !Double.isFinite(local)) return;
        goldRedeemDue += local;
    }

    /**
     * Retires what the gold paid out at the last reprice fetched (Game, at the top of the month, beside settleTheEdge()): M0 down by it,
     * up to what this bank has made, and the rest booked as a defence's (dollarsSold()). Returns what was retired.
     */
    public double settleGoldRedeemed() {
        double owed = goldRedeemDue;
        goldRedeemDue = 0;
        if (!(owed > 0)) return 0;
        double retiring = Math.min(owed, Math.max(0, reserves));
        if (retiring > 0) {
            retire(retiring);
            goldRedeemed += retiring;
            goldRedeemedLifetime += retiring;
        }
        if (owed > retiring) dollarsSold(owed - retiring);
        return retiring;
    }

    /** What the gold the mint paid out retired this month, M0 down by it (FB14). */
    public double getGoldRedeemed()         { return goldRedeemed; }
    /** ...and since founding. */
    public double getGoldRedeemedLifetime() { return goldRedeemedLifetime; }
    /** ...and what the last reprice's gold fetched, still to be retired at the top of the next month. */
    public double getGoldRedeemDue()        { return goldRedeemDue; }

    /**
     * What the vault holds in money this bank made, net: the dollars it bought at the strong edge in new money, and the gold the mint
     * bought from the city's own miners in new money (GD4; GM1), less what the gold it paid out retired (FB14). The term that takes the
     * vault out of equity's identity (the class's EQUITY paragraph): equity less the vault, plus this, is the remittance due less the
     * loss carried, to the cent. WHY (GM1): the mint's purchases were left out, so a Gold city with a gold mine read the bank as keeping
     * every D$ the mint had paid (GoldMiningCheck 5 and 7, red without the term).
     */
    public double vaultInNewMoney() { return dollarsBoughtLifetime + goldMintedLifetime - goldRedeemedLifetime; }

    /** Issues the mint's payment to a domestic miner, thousands of D$ (GD4): M0 up with the vault's gold, equity where it was (vaultInNewMoney()). */
    public void mintGold(double local) {
        if (!(local > 0) || !Double.isFinite(local)) return;
        issue(local);
        goldMinted += local;
        goldMintedLifetime += local;
    }

    /** The month's domestic mint payment, kept on save for the audit and the books. */
    public double getGoldMinted() { return goldMinted; }

    /** The domestic mint's new money since founding. */
    public double getGoldMintedLifetime() { return goldMintedLifetime; }

    /** What it paid, in new money, for the dollars it bought for the vault this month. */
    public double getDollarsBought()         { return dollarsBought; }
    /** ...and since founding. */
    public double getDollarsBoughtLifetime() { return dollarsBoughtLifetime; }

    /* ============================ THE CEILING ============================ */

    /** Files a month of the treasury's revenue, for the ceiling. Called where the government's books are struck. */
    public void noteRevenue(double monthRevenue) {
        if (!Double.isFinite(monthRevenue)) return;
        revenue[revenueNext] = Math.max(0, monthRevenue);
        revenueNext = (revenueNext + 1) % REVENUE_MONTHS;
        if (revenueFilled < REVENUE_MONTHS) revenueFilled++;
    }

    /** The treasury's revenue a month, averaged over what has been filed. */
    public double trailingRevenue() {
        if (revenueFilled == 0) return 0;
        double total = 0;
        for (int i = 0; i < revenueFilled; i++) total += revenue[i];
        return total / revenueFilled;
    }

    /** The most the treasury may owe here before the arrears rule decides who is paid: the dial's months of its trailing revenue. */
    public double ceiling() { return advancesCeilingMonths * trailingRevenue(); }

    /** ...at a ceiling of the caller's, in months (0.7.36): what the dial would allow at that setting, held to its range - the Policy tab's ceiling preview. Pure. */
    public double ceilingAt(double months) {
        double m = Double.isFinite(months) ? Math.max(0, Math.min(MAX_ADVANCES_CEILING, months)) : DEFAULT_ADVANCES_MONTHS;
        return m * trailingRevenue();
    }

    /** The ceiling dial, in months of revenue. */
    public double getAdvancesCeilingMonths() { return advancesCeilingMonths; }

    /** Sets the ceiling dial, held to 0..MAX_ADVANCES_CEILING; a number that is not one reads the default. */
    public void setAdvancesCeilingMonths(double months) {
        double was = advancesCeilingMonths;
        advancesCeilingMonths = Double.isFinite(months)
                ? Math.max(0, Math.min(MAX_ADVANCES_CEILING, months)) : DEFAULT_ADVANCES_MONTHS;
        if (DecisionLog.moved(was, advancesCeilingMonths)) {
            decided(DecisionLog.CENTRAL_BANK, String.format(java.util.Locale.ROOT,
                    "Advances to the treasury capped at %s months of revenue",
                    DecisionLog.times(advancesCeilingMonths).substring(1)));
        }
    }

    /** What the treasury may still draw for anything that is not a promise. */
    public double headroom() { return Math.max(0, ceiling() - advancesToTreasury); }

    /** True once the treasury owes the ceiling or more. */
    public boolean ceilingBound() { return advancesToTreasury >= ceiling() - 1e-9 * moneyScale && advancesToTreasury > 0; }

    /* ============================ READING ============================ */

    public double getAdvancesToBank()     { return advancesToBank; }
    public double getAdvancesToTreasury() { return advancesToTreasury; }
    public double getPaperHeld()          { return paperHeld; }
    /** CBAC1: its own discount on its paper, signed (a premium below nothing): the face less what it carries it at. */
    public double getPaperDiscount()      { return paperDiscount; }
    /** ...and what it carries the paper at: amortised cost, the face less its own discount. */
    public double getPaperCarried()       { return paperHeld - paperDiscount; }
    /** The vault, at today's rate, read from ForeignAccounts. */
    public double getVault()              { return vault.getAsDouble(); }
    public double getReserves()           { return reserves; }
    public double getCurrency()           { return currency; }

    public double totalAssets() {
        return advancesToBank + advancesToTreasury + paperHeld - paperDiscount + redemptionDue + getVault() + windowInterestDue;
    }

    /** M0: everything this bank owes, which is every dollar it has made and not taken back. */
    public double m0() { return reserves + currency; }

    /**
     * M0 as the gold's cover reads it (FB14; REV-FB14): m0() less what the gold paid out at the last reprice will retire at the top of the next
     * month (settleGoldRedeemed(), up to the reserves), so the cover shown between the reprice and that top is the one the next reprice reads.
     * m0() itself once the due is settled, and always outside Gold.
     */
    public double m0AfterGoldDue() { return m0() - Math.min(Math.max(0, goldRedeemDue), Math.max(0, reserves)); }

    /** ...and what a further sale of gold could still retire, M0 down by it: the reserves past the due, never under nothing (settleGoldRedeemed()'s cap). */
    public double goldRetirable() { return Math.max(0, Math.max(0, reserves) - Math.max(0, goldRedeemDue)); }

    public double totalLiabilities() { return m0(); }

    public double equity() { return totalAssets() - totalLiabilities(); }

    public double getLossCarried()     { return lossCarried; }
    public double getRemittanceDue()   { return remittanceDue; }

    public double getIssued()          { return issued; }
    public double getRetired()         { return retired; }

    /** What M0 moved by this month: the money made less the money destroyed (0.7.32, the Finances tab's THIS MONTH, which subtracted them itself). */
    public double getM0Moved()         { return issued - retired; }
    public double getAdvancedToBank()  { return advancedToBank; }
    public double getRepaidByBank()    { return repaidByBank; }
    /** Printed this month: what was advanced to the treasury. */
    public double getAdvancedToTreasury() { return advancedToTreasury; }
    public double getRepaidByTreasury()   { return repaidByTreasury; }
    /** The reserves the month's repayment of the overdraft met, the most it could take back (NO MORE THAN IT MADE; REV-GM1). */
    public double getRepaymentMet()       { return repaymentMet; }
    public double getInterestOnReserves() { return interestOnReserves; }
    public double getWindowInterest()     { return windowInterest; }
    public double getWindowInterestDue()  { return windowInterestDue; }
    /** Cash received this month: the accrued bill less the saved change in what remains uncollected. */
    public double getWindowInterestCollected() { return Math.max(0, windowInterest - windowInterestDueChange); }
    public double getAdvancesInterest()   { return advancesInterest; }
    /** The remittance paid to the treasury this month. */
    public double getRemitted()           { return remitted; }
    /** The holdings' month (0.7.1). */
    public double getBoughtPaper()        { return boughtPaper; }
    public double getSoldPaper()          { return soldPaper; }
    public double getPaperCoupons()       { return paperCoupons; }
    public double getPaperRedeemed()      { return paperRedeemed; }
    /** What a buyback redeemed of its paper, settled this month. */
    public double getBoughtBack()         { return boughtBack; }
    /** CBAC1: the month's premium amortised (below nothing) or discount accreted on its paper, in its profit. */
    public double getPaperAccreted()      { return paperAccreted; }
    public double getPaperGains()         { return paperGains; }
    public double getBoughtPaperLifetime() { return boughtPaperLifetime; }
    public double getSoldPaperLifetime()   { return soldPaperLifetime; }
    /** Of what it paid for paper this month, what it paid the households (0.7.15); the treasury at issue, getBoughtAtIssue() (round 2); the rest it paid the bank. */
    public double getBoughtFromHouseholds()         { return boughtFromHouseholds; }
    /** ...and the world (CD2, slice 5). */
    public double getBoughtFromWorld()              { return boughtFromWorld; }
    /** ...and since founding. */
    public double getBoughtFromHouseholdsLifetime() { return boughtFromHouseholdsLifetime; }
    /** What it paid the treasury this month for its add-ons at issue, rolling its own maturing paper (0.7.15, round 2). */
    public double getBoughtAtIssue()                { return boughtAtIssue; }
    /** ...their par: what of its maturing paper it rolled this month. */
    public double getParAtIssue()                   { return parAtIssue; }
    /** ...and since founding, what it paid. */
    public double getBoughtAtIssueLifetime()        { return boughtAtIssueLifetime; }
    /** ...and the par. */
    public double getParAtIssueLifetime()           { return parAtIssueLifetime; }
    /** What it paid the treasury this month for its auction share (CBK2): new paper past its rollover, money made. */
    public double getBoughtAtAuction()              { return boughtAtAuction; }
    /** ...its par. */
    public double getParAtAuction()                 { return parAtAuction; }
    /** ...and since founding, what it paid. */
    public double getBoughtAtAuctionLifetime()      { return boughtAtAuctionLifetime; }
    /** ...and the par. */
    public double getParAtAuctionLifetime()         { return parAtAuctionLifetime; }
    /** What it has lent the treasury at auction lately: see financedLately. */
    public double getFinancedLately()               { return financedLately; }
    /** A check's own lending lately (GdpOverYearCheck, section 9): the month turns it as it turns what it lent. */
    void setFinancedLatelyForTest(double lately)    { financedLately = lately; }

    /** How many months financedLately is read over: its payments fall a twelfth a month, about a year's. */
    public static final int FINANCING_MONTHS = 12;

    /**
     * The month's turn of what it lent the treasury at auction lately (CBK2): the
     * whole falls a FINANCING_MONTHS-th and this month's auction share joins it;
     * read against a year's GDP (financedShare()), the share Expectations.financed()
     * is told. Once a month, after the window (Game, beside the anchor). Nothing
     * lent, and nothing ever lent, leaves it at exactly zero.
     */
    public void turnFinancing() {
        if (financedLately != 0 || boughtAtAuction != 0)
            financedLately = financedLately * (1 - 1.0 / FINANCING_MONTHS) + boughtAtAuction;
        // Decayed to the arithmetic's dust, a cent's millionth: forgotten, so a city that stopped long ago reads none.
        if (financedLately < MoneyAudit.CENT * 1e-6 * moneyScale) financedLately = 0;
    }

    /** What it has lent the treasury at auction lately over a year's GDP: 0 with nothing lent, unbounded with no GDP. Game.financedShareOfGdp() hands it the year the strip shows. */
    public double financedShare(double yearGdp) {
        if (!(financedLately > 0)) return 0;
        return yearGdp > 0 ? financedLately / yearGdp : Double.POSITIVE_INFINITY;
    }

    public double getPrintedLifetime()    { return printedLifetime; }
    public double getIssuedLifetime()     { return issuedLifetime; }
    public double getRetiredLifetime()    { return retiredLifetime; }
    public double getRemittedLifetime()   { return remittedLifetime; }

    /* ================== ITS OWN STATEMENTS (CBK1, 2026-11-26) ==================
     *
     * Jerus, 2026-11-26: "give both the banks proper statements, aka ability
     * to not only view summary but also the statements same way the other
     * sectors, but make sure to really include alot of stuff into the
     * central bank area". Until CBK1 this bank was a card on Finances and a
     * smaller one on Government, its month a list of getters a card read
     * once and forgot: no last month to set it against, no sheet a year ago,
     * and nothing that said what the strike at closeMonth() did with the
     * profit - how much made good a loss and how much was owed the treasury.
     *
     * READ, NEVER READ BACK. Every figure here is one this bank already
     * books, written beside it as it is booked (closeMonth()'s split) or
     * copied as the month that booked it ends (fileMonth(), at the top of the
     * next): nothing in the month reads any of it, so no month's arithmetic
     * moves (the playtest's trace is the same to the byte). CentralBankStatements
     * sets these as statements; CentralBankStatementCheck holds them to the
     * figures they copy.
     *
     * SAVED, because a flow cannot be read back from the state a month ended
     * in: the month's lines, last month's and the year of sheets go in the
     * array after FB14's slots (THE SAVE), so a city opened shows the month
     * it was saved in and the next month's "last month" is that month; an
     * older save reads none of them, a bank whose last month and year ago
     * are not known yet.
     * ===================================================================== */

    /** A line of its month, as its own pages read it: what this month booked, and last month's beside it (lastMonth()). */
    public enum Line {
        WINDOW_INTEREST, ADVANCES_INTEREST, PAPER_COUPONS, PAPER_GAINS, RESERVES_INTEREST,
        PROFIT, LOSS_RECOVERED, TO_REMIT, LOSS_ADDED, REMITTED,
        ADVANCED_TO_BANK, ADVANCED_TO_TREASURY, BOUGHT_PAPER, BOUGHT_FROM_BANK, BOUGHT_FROM_HOUSEHOLDS, BOUGHT_FROM_WORLD,
        BOUGHT_AT_ISSUE, PAR_AT_ISSUE, DOLLARS_BOUGHT, GOLD_MINTED,
        REPAID_BY_BANK, REPAID_BY_TREASURY, SOLD_PAPER, PAPER_REDEEMED, BOUGHT_BACK, GOLD_REDEEMED,
        DEFENDED, ISSUED, RETIRED, M0_AT_START,
        WINDOW_INTEREST_DUE_CHANGE,
        // CBK2: the auction share, after every line before it (a save keeps its lines in this order, led by their count).
        BOUGHT_AT_AUCTION, PAR_AT_AUCTION,
        // CBAC1: its premium amortised or discount accreted, in the profit, after every line before it.
        PAPER_ACCRETED
    }

    /** ...and a line of its balance sheet, as they read it: this month's and a year ago's (yearAgo()). */
    public enum Sheet {
        WINDOW, TREASURY, PAPER, REDEMPTION_DUE, VAULT, ASSETS, RESERVES, CURRENCY, LIABILITIES, EQUITY,
        LOSS_CARRIED, REMITTANCE_DUE, WINDOW_INTEREST_DUE,
        // CBAC1: the premium on its paper not yet amortised, net of discounts (its own discount, the sign turned), an asset beside PAPER's face.
        PAPER_PREMIUM
    }

    private static final Line[] LINES = Line.values();
    private static final Sheet[] SHEETS = Sheet.values();

    /** How many months of its sheet it keeps, for the balance sheet's year-ago column: a year, the commercial bank's. */
    public static final int SHEET_MONTHS = 12;

    /** What closeMonth() struck this month: the profit, and of it what made good a loss carried and what is owed the treasury; or the loss it carried. */
    private double struckProfit, lossRecovered, toRemit, lossAdded;
    /** M0 as this month opened, before anything moved (fileMonth()). */
    private double m0AtStart;
    /** Last month's lines, in Line's order, and how many months have been filed since founding (or since an older save was opened). */
    private final double[] lastLines = new double[LINES.length];
    private int monthsFiled;
    /** The sheet at the end of each of the last SHEET_MONTHS months, a ring, and how many have been filed. */
    private final double[][] sheetRing = new double[SHEET_MONTHS][SHEETS.length];
    private int sheetsFiled;

    /** Last month's lines and its sheet filed, and M0 noted as this month opens: startMonth()'s first step. Reads only. */
    private void fileMonth() {
        for (Line l : LINES) lastLines[l.ordinal()] = thisMonth(l);
        monthsFiled++;
        double[] row = sheetRing[sheetsFiled % SHEET_MONTHS];
        for (Sheet s : SHEETS) row[s.ordinal()] = sheet(s);
        sheetsFiled++;
        m0AtStart = m0();
    }

    /** Nothing filed: a bank whose last month and year ago are not known (reset()). */
    private void forgetFiled() {
        java.util.Arrays.fill(lastLines, 0);
        for (double[] row : sheetRing) java.util.Arrays.fill(row, 0);
        monthsFiled = sheetsFiled = 0;
    }

    /** One line of this month, as booked so far. BOUGHT_FROM_BANK is the rest of what it paid for paper: neither the households, the world nor the treasury at issue. */
    public double thisMonth(Line line) {
        return switch (line) {
            case WINDOW_INTEREST        -> windowInterest;
            case ADVANCES_INTEREST      -> advancesInterest;
            case PAPER_COUPONS          -> paperCoupons;
            case PAPER_GAINS            -> paperGains;
            case RESERVES_INTEREST      -> interestOnReserves;
            case PROFIT                 -> struckProfit;
            case LOSS_RECOVERED         -> lossRecovered;
            case TO_REMIT               -> toRemit;
            case LOSS_ADDED             -> lossAdded;
            case REMITTED               -> remitted;
            case ADVANCED_TO_BANK       -> advancedToBank;
            case ADVANCED_TO_TREASURY   -> advancedToTreasury;
            case BOUGHT_PAPER           -> boughtPaper;
            case BOUGHT_FROM_BANK       -> getBoughtFromBank();
            case BOUGHT_FROM_HOUSEHOLDS -> boughtFromHouseholds;
            case BOUGHT_FROM_WORLD      -> boughtFromWorld;
            case BOUGHT_AT_ISSUE        -> boughtAtIssue;
            case PAR_AT_ISSUE           -> parAtIssue;
            case DOLLARS_BOUGHT         -> dollarsBought;
            case GOLD_MINTED            -> goldMinted;
            case REPAID_BY_BANK         -> repaidByBank;
            case REPAID_BY_TREASURY     -> repaidByTreasury;
            case SOLD_PAPER             -> soldPaper;
            case PAPER_REDEEMED         -> paperRedeemed;
            case BOUGHT_BACK            -> boughtBack;
            case GOLD_REDEEMED          -> goldRedeemed;
            case DEFENDED               -> defendedThisMonth;
            case ISSUED                 -> issued;
            case RETIRED                -> retired;
            case M0_AT_START            -> m0AtStart;
            case WINDOW_INTEREST_DUE_CHANGE -> windowInterestDueChange;
            case BOUGHT_AT_AUCTION      -> boughtAtAuction;
            case PAR_AT_AUCTION         -> parAtAuction;
            case PAPER_ACCRETED         -> paperAccreted;
        };
    }

    /** ...the save's way back in, for every line but the one worked out from the others (BOUGHT_FROM_BANK). */
    private void restoreLine(Line line, double v) {
        switch (line) {
            case WINDOW_INTEREST        -> windowInterest = v;
            case ADVANCES_INTEREST      -> advancesInterest = v;
            case PAPER_COUPONS          -> paperCoupons = v;
            case PAPER_GAINS            -> paperGains = v;
            case RESERVES_INTEREST      -> interestOnReserves = v;
            case PROFIT                 -> struckProfit = v;
            case LOSS_RECOVERED         -> lossRecovered = v;
            case TO_REMIT               -> toRemit = v;
            case LOSS_ADDED             -> lossAdded = v;
            case REMITTED               -> remitted = v;
            case ADVANCED_TO_BANK       -> advancedToBank = v;
            case ADVANCED_TO_TREASURY   -> advancedToTreasury = v;
            case BOUGHT_PAPER           -> boughtPaper = v;
            case BOUGHT_FROM_BANK       -> { }
            case BOUGHT_FROM_HOUSEHOLDS -> boughtFromHouseholds = v;
            case BOUGHT_FROM_WORLD      -> boughtFromWorld = v;
            case BOUGHT_AT_ISSUE        -> boughtAtIssue = v;
            case PAR_AT_ISSUE           -> parAtIssue = v;
            case DOLLARS_BOUGHT         -> dollarsBought = v;
            case GOLD_MINTED            -> goldMinted = v;
            case REPAID_BY_BANK         -> repaidByBank = v;
            case REPAID_BY_TREASURY     -> repaidByTreasury = v;
            case SOLD_PAPER             -> soldPaper = v;
            case PAPER_REDEEMED         -> paperRedeemed = v;
            case BOUGHT_BACK            -> boughtBack = v;
            case GOLD_REDEEMED          -> goldRedeemed = v;
            case DEFENDED               -> defendedThisMonth = v;
            case ISSUED                 -> issued = v;
            case RETIRED                -> retired = v;
            case M0_AT_START            -> m0AtStart = v;
            case WINDOW_INTEREST_DUE_CHANGE -> windowInterestDueChange = v;
            case BOUGHT_AT_AUCTION      -> boughtAtAuction = v;
            case PAR_AT_AUCTION         -> parAtAuction = v;
            case PAPER_ACCRETED         -> paperAccreted = v;
        }
    }

    /**
     * Whether last month is known: two months filed, since the first filing is of a month nobody played here - the one before
     * a city's first, or the month an older save was opened in, whose lines that save did not keep.
     */
    public boolean knowsLastMonth() { return monthsFiled > 1; }

    /** One line of last month; 0 until it is known. */
    public double lastMonth(Line line) { return knowsLastMonth() ? lastLines[line.ordinal()] : 0; }

    /** What it paid the commercial bank for paper this month: the rest of getBoughtPaper() once the households, the world and the treasury at issue are out. */
    public double getBoughtFromBank() { return boughtPaper - boughtFromHouseholds - boughtFromWorld - boughtAtIssue - boughtAtAuction; }

    /** What closeMonth() struck as this month's profit (a loss negative): monthProfit() at the strike. */
    public double getStruckProfit()  { return struckProfit; }
    /** ...of a profit, what made good a loss carried from before. */
    public double getLossRecovered() { return lossRecovered; }
    /** ...and the rest, owed to the treasury and paid at the top of the next month (remit()). */
    public double getToRemit()       { return toRemit; }
    /** ...or a loss, carried to be made good from future profit and not remitted. */
    public double getLossAdded()     { return lossAdded; }
    /** M0 as this month opened, before anything moved: M0 now less it is getM0Moved() in a month with no reform in it. */
    public double getM0AtStart()     { return m0AtStart; }

    /** One line of the sheet now. ASSETS, LIABILITIES and EQUITY are totalAssets(), totalLiabilities() and equity(). */
    public double sheet(Sheet line) {
        return switch (line) {
            case WINDOW         -> advancesToBank;
            case WINDOW_INTEREST_DUE -> windowInterestDue;
            case TREASURY       -> advancesToTreasury;
            case PAPER          -> paperHeld;
            case REDEMPTION_DUE -> redemptionDue;
            case VAULT          -> getVault();
            case ASSETS         -> totalAssets();
            case RESERVES       -> reserves;
            case CURRENCY       -> currency;
            case LIABILITIES    -> totalLiabilities();
            case EQUITY         -> equity();
            case LOSS_CARRIED   -> lossCarried;
            case REMITTANCE_DUE -> remittanceDue;
            case PAPER_PREMIUM  -> -paperDiscount;
        };
    }

    /** Whether a year of sheets is filed, so a year ago is known. */
    public boolean knowsYearAgo() { return sheetsFiled >= SHEET_MONTHS; }

    /** One line of the sheet as it stood a year ago, at the end of the month twelve before this one; 0 until a year is filed. */
    public double yearAgo(Sheet line) {
        return knowsYearAgo() ? sheetRing[sheetsFiled % SHEET_MONTHS][line.ordinal()] : 0;
    }

    /* ============================ THE SAVE ============================ */

    /**
     * Everything above that is state rather than this month's flow, as one
     * array under its own key (DataSave.centralBank). Slots, in order: the
     * two advances, the paper held, reserves, currency, the loss carried, the
     * remittance due, printed / issued / retired / remitted since founding,
     * the revenue ring's position and fill, then the ring itself; and since
     * 0.7.1, appended after the ring, the redemption and its gain still due,
     * paper bought and sold since founding, and the dial's previous setting;
     * since 0.7.2 what the defence has spent since founding; and since
     * 0.7.15 what it has paid the households for their paper, and (round 2)
     * what it has paid at issue rolling its own paper, and that paper's par;
     * and since XR2 what it has paid in new money for the vault's dollars;
     * and since CBK1 the month's own lines after all - this month's, last
     * month's and the year of sheets, for its own pages (ITS OWN
     * STATEMENTS); and since CBK2 its auction share since founding and what it
     * has lent the treasury at auction lately. A slot appended later reads zero from an older save, which
     * is a bank that has not done that yet. A save without the key founds an empty bank. The
     * two dials, the holdings and the ceiling, are under keys of their own.
     */
    public double[] toSaveArray() {
        double[] out = new double[13 + REVENUE_MONTHS + 15 + 3 + 2 * LINES.length + SHEET_MONTHS * SHEETS.length + 2 + 3 + 1];
        int i = 0;
        out[i++] = advancesToBank;
        out[i++] = advancesToTreasury;
        out[i++] = paperHeld;
        out[i++] = reserves;
        out[i++] = currency;
        out[i++] = lossCarried;
        out[i++] = remittanceDue;
        out[i++] = printedLifetime;
        out[i++] = issuedLifetime;
        out[i++] = retiredLifetime;
        out[i++] = remittedLifetime;
        out[i++] = revenueNext;
        out[i++] = revenueFilled;
        for (double r : revenue) out[i++] = r;
        out[i++] = redemptionDue;
        out[i++] = redemptionGainDue;
        out[i++] = boughtPaperLifetime;
        out[i++] = soldPaperLifetime;
        out[i++] = previousTarget;
        out[i++] = defendedLifetime;
        out[i++] = boughtFromHouseholdsLifetime;
        out[i++] = boughtAtIssueLifetime;
        out[i++] = parAtIssueLifetime;
        out[i++] = dollarsBoughtLifetime;
        out[i++] = goldMinted;
        out[i++] = goldMintedLifetime;
        out[i++] = goldRedeemDue;
        out[i++] = goldRedeemedLifetime;
        // CBK1's (ITS OWN STATEMENTS): the month's lines, last month's and how many are filed, each block led by its length, so a
        // build with more lines reads an older array's and skips nothing of its own; then the year of sheets the same way.
        out[i++] = LINES.length;
        for (Line l : LINES) out[i++] = thisMonth(l);
        for (Line l : LINES) out[i++] = lastLines[l.ordinal()];
        out[i++] = monthsFiled;
        out[i++] = SHEETS.length;
        for (double[] row : sheetRing) for (Sheet s : SHEETS) out[i++] = row[s.ordinal()];
        out[i++] = sheetsFiled;
        out[i++] = windowDeferred;
        out[i++] = windowInterestDue;
        // CBK2's: the auction share since founding, and what it has lent the treasury at auction lately.
        out[i++] = boughtAtAuctionLifetime;
        out[i++] = parAtAuctionLifetime;
        out[i++] = financedLately;
        // CBAC1's: its own discount on its paper, what it carries it at against face.
        out[i++] = paperDiscount;
        return out;
    }

    public void restore(double[] saved) {
        reset();
        if (saved == null || saved.length < 13) return;
        int i = 0;
        advancesToBank     = saved[i++];
        advancesToTreasury = saved[i++];
        paperHeld          = saved[i++];
        reserves           = saved[i++];
        currency           = saved[i++];
        lossCarried        = saved[i++];
        remittanceDue      = saved[i++];
        printedLifetime    = saved[i++];
        issuedLifetime     = saved[i++];
        retiredLifetime    = saved[i++];
        remittedLifetime   = saved[i++];
        revenueNext   = Math.floorMod((int) saved[i++], REVENUE_MONTHS);
        revenueFilled = Math.max(0, Math.min(REVENUE_MONTHS, (int) saved[i++]));
        for (int r = 0; r < REVENUE_MONTHS && i < saved.length; r++) revenue[r] = saved[i++];
        // 0.7.1's five, after the ring: an older save has none, and owes nothing.
        if (i < saved.length) redemptionDue       = saved[i++];
        if (i < saved.length) redemptionGainDue   = saved[i++];
        if (i < saved.length) boughtPaperLifetime = saved[i++];
        if (i < saved.length) soldPaperLifetime   = saved[i++];
        if (i < saved.length) previousTarget      = saved[i++];
        // 0.7.2's: an older save has spent nothing in a defence.
        if (i < saved.length) defendedLifetime    = Math.max(0, saved[i++]);
        // 0.7.15's: an older save has bought nothing from the households.
        if (i < saved.length) boughtFromHouseholdsLifetime = Math.max(0, saved[i++]);
        // ...and round 2's: an older save has rolled nothing at issue.
        if (i < saved.length) boughtAtIssueLifetime = Math.max(0, saved[i++]);
        if (i < saved.length) parAtIssueLifetime    = Math.max(0, saved[i++]);
        // ...and XR2's: an older save has bought no dollars for the vault in new money.
        if (i < saved.length) dollarsBoughtLifetime = Math.max(0, saved[i++]);
        if (i < saved.length) goldMinted = Math.max(0, saved[i++]);
        if (i < saved.length) goldMintedLifetime = Math.max(0, saved[i++]);
        // ...and FB14's: an older save owes the mint nothing and has retired nothing for gold.
        if (i < saved.length) goldRedeemDue = Math.max(0, saved[i++]);
        if (i < saved.length) goldRedeemedLifetime = Math.max(0, saved[i++]);
        // ...and CBK1's: an older save has filed nothing, a bank whose last month and year ago are not known yet.
        if (i < saved.length) {
            int n = Math.max(0, (int) saved[i++]);
            for (int k = 0; k < n && i < saved.length; k++, i++) if (k < LINES.length) restoreLine(LINES[k], saved[i]);
            for (int k = 0; k < n && i < saved.length; k++, i++) if (k < LINES.length) lastLines[k] = saved[i];
            if (i < saved.length) monthsFiled = Math.max(0, (int) saved[i++]);
        }
        if (i < saved.length) {
            int n = Math.max(0, (int) saved[i++]);
            for (int r = 0; r < SHEET_MONTHS; r++)
                for (int k = 0; k < n && i < saved.length; k++, i++) if (k < SHEETS.length) sheetRing[r][k] = saved[i];
            if (i < saved.length) sheetsFiled = Math.max(0, (int) saved[i++]);
        }
        // ...and RES3's: an older save left nothing owed past the bank's funding (its repayment had no cap).
        if (i < saved.length) windowDeferred = Math.max(0, saved[i++]);
        if (i < saved.length) windowInterestDue = Math.max(0, saved[i++]);
        // ...and CBK2's: an older save bought nothing past its rollover at auction, and has lent the treasury nothing there.
        if (i < saved.length) boughtAtAuctionLifetime = Math.max(0, saved[i++]);
        if (i < saved.length) parAtAuctionLifetime = Math.max(0, saved[i++]);
        if (i < saved.length) financedLately = Math.max(0, saved[i++]);
        // ...and CBAC1's: an older save carried its paper at face, and reads nothing of its own discount (nor do its lines).
        if (i < saved.length) paperDiscount = saved[i++];
    }

    /** An empty bank: nothing lent, nothing made. */
    public void reset() {
        moneyScale = 1;
        advancesToBank = advancesToTreasury = paperHeld = 0;
        paperDiscount = 0;
        windowDeferred = 0;
        windowInterestDue = 0;
        reserves = currency = 0;
        lossCarried = remittanceDue = 0;
        printedLifetime = issuedLifetime = retiredLifetime = remittedLifetime = 0;
        redemptionDue = redemptionGainDue = 0;
        boughtPaperLifetime = soldPaperLifetime = 0;
        boughtFromHouseholdsLifetime = 0;
        boughtAtIssueLifetime = parAtIssueLifetime = 0;
        boughtAtAuctionLifetime = parAtAuctionLifetime = financedLately = 0;
        defendedLifetime = 0;
        dollarsBoughtLifetime = goldMinted = goldMintedLifetime = 0;
        goldRedeemDue = goldRedeemedLifetime = 0;
        targetShare = previousTarget = 0;
        advancesCeilingMonths = DEFAULT_ADVANCES_MONTHS;
        java.util.Arrays.fill(revenue, 0);
        revenueFilled = revenueNext = 0;
        startMonth();
        forgetFiled();
    }

    /** Restores the currency scale used by arithmetic tolerances. */
    void seedMoneyTolerance(double unit) { moneyScale = 1 / unit; }

    /**
     * Every figure on this balance sheet, in the new unit. Money is scaled;
     * the two dials are not - a share and a number of months. The vault is
     * ForeignAccounts' and reforms with it.
     */
    public void redenominate(double scale) {
        moneyScale *= scale;
        advancesToBank *= scale;  advancesToTreasury *= scale;  paperHeld *= scale;  paperDiscount *= scale;  paperAccreted *= scale;
        windowDeferred *= scale;
        windowInterestDue *= scale;
        windowInterestDueChange *= scale;
        reserves *= scale;  currency *= scale;
        lossCarried *= scale;  remittanceDue *= scale;
        printedLifetime *= scale;  issuedLifetime *= scale;
        retiredLifetime *= scale;  remittedLifetime *= scale;
        issued *= scale;  retired *= scale;
        advancedToBank *= scale;  repaidByBank *= scale;
        advancedToTreasury *= scale;  repaidByTreasury *= scale;  repaymentMet *= scale;
        interestOnReserves *= scale;  windowInterest *= scale;  advancesInterest *= scale;
        remitted *= scale;
        redemptionDue *= scale;  redemptionGainDue *= scale;
        boughtPaperLifetime *= scale;  soldPaperLifetime *= scale;
        boughtPaper *= scale;  soldPaper *= scale;  paperCoupons *= scale;
        boughtFromHouseholds *= scale;  boughtFromHouseholdsLifetime *= scale;
        boughtFromWorld *= scale;
        boughtAtIssue *= scale;  parAtIssue *= scale;
        boughtAtIssueLifetime *= scale;  parAtIssueLifetime *= scale;
        boughtAtAuction *= scale;  parAtAuction *= scale;
        boughtAtAuctionLifetime *= scale;  parAtAuctionLifetime *= scale;  financedLately *= scale;
        paperRedeemed *= scale;  boughtBack *= scale;  paperGains *= scale;
        defendedThisMonth *= scale;  defendedLifetime *= scale;
        goldMinted *= scale; goldMintedLifetime *= scale;
        dollarsBought *= scale;  dollarsBoughtLifetime *= scale;
        goldRedeemed *= scale;  goldRedeemedLifetime *= scale;  goldRedeemDue *= scale;
        for (int r = 0; r < REVENUE_MONTHS; r++) revenue[r] *= scale;
        // ...and CBK1's: every line and every sheet it has filed is money too.
        struckProfit *= scale;  lossRecovered *= scale;  toRemit *= scale;  lossAdded *= scale;  m0AtStart *= scale;
        for (int k = 0; k < lastLines.length; k++) lastLines[k] *= scale;
        for (double[] row : sheetRing) for (int k = 0; k < row.length; k++) row[k] *= scale;
    }
}
