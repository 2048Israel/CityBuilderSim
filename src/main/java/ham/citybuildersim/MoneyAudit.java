package ham.citybuildersim;

/**
 * Where the money went this month, and whether it all went somewhere.
 *
 * THE IDENTITY
 *
 * Every dollar in the game sits in one of a handful of pools, as pools()
 * reads them: the treasury (plus what a buyback between two presses has paid
 * its holders outside the pools and the next month has not yet declared,
 * since 0.7.1); every sector's cash, in Sectors.KEYS order; the
 * construction sector's order book (a build is paid for up front and earned
 * as the work is done, so the unearned part is money the builder holds and
 * has not yet booked); the bank's cash, plus what it owes the central
 * bank's window and less what it still owes the treasury for the city's paper
 * (sold between two presses, paid for at the next settle); and, since 0.7.14,
 * the city's fund's cash (TreasuryFund). Everything else -
 * households, other cities, the world and, since 0.7.0, the central bank - is
 * OUTSIDE, and money only ever crosses that boundary in a known set of ways:
 * wages out, shopping and rent in, imports out, exports in, loans in,
 * repayments and interest out, pensions and subsidies out, fees and wage tax
 * in, the city's paper bought by households in and its coupons, principal and
 * buybacks paid to them out (0.7.1) - and money the central bank makes in,
 * and money paid back to it, which it destroys, out (Scope.MONEY).
 *
 * So for one month tick:
 *
 *     pooled(after) - pooled(before)  ==  inflows - outflows
 *
 * and the difference between the two sides is the RESIDUAL. A residual is a
 * dollar that appeared from nowhere or vanished into nothing, and every one of
 * this codebase's money bugs - the quote that charged the city for a private
 * investor's materials, the tax collected on money the sector kept, the VAT
 * struck on sales nobody paid for - was a residual that nothing was measuring.
 *
 * WHAT IT IS NOT
 *
 * Not a second set of books. Every figure here is read off the statement the
 * sector already wrote for the month, so this cannot disagree with the screen.
 * What it CAN disagree with is the cash, and that is the point: a statement
 * that says one thing while the bank balance moves by another is exactly what
 * this catches. Internal flows - a shop paying a mill, a mill paying a mine,
 * the city collecting a tax - are deliberately not listed. They cancel if both
 * sides booked the same number, and show up as residual if they did not.
 *
 * THE HOUSEHOLDS' IDENTITY (HL1, 2026-11-11)
 *
 * The households are still outside the pools, but their savings are now
 * reconciled against the DOMESTIC lines each month, a second strike beside the
 * first (Households, householdsHeld()): the change in what they hold is what
 * the pools paid them, less what they paid the pools, and the residual is money
 * a household gained or lost that no line names. So a DOMESTIC line must be a
 * household's - a line with no counterparty is not one, and is Scope.BOOK, as
 * the write-offs' pools-side halves are - and a payment to a household, or from
 * one to the world, has a line on each side, a pair, as the bonds' have. It is
 * struck and kept (Game.getLastHouseholdsAudit()) and IS asserted now, by
 * LongPlaytest.audit() and LongPlaytest.MoneyFixtures, at the pools' own tolerance:
 *
 *     held(after) - held(before) == (toHouseholds - fromHouseholds) + own
 *
 * Two kinds of term close it besides the pools' DOMESTIC lines. (K) Money in
 * transit goes INTO householdsHeld(): the pools pay or are credited in one
 * press, the households are handed or charged the same money at their next
 * monthly sync, so the public wages, the pensions, the wage tax, the pension
 * contributions and the EI and health premiums off the same payslips, the fares, the
 * fuel duty and the clinic's and schools' fees, and the cars, boutiques and kitchens that are
 * paid out of the savings after the sectors' strike, are read live at the open
 * and at the strike (householdsInTransit()), and so are the households' old
 * steel and copper the yards have paid into their savings that the yards' books
 * strike a press later (oldMetalInTransit(), taken OFF what they hold), and the
 * sales the settlement found nobody paid, on the sellers' pending ledgers as a
 * credit note until their next bank() (unpaidSalesInTransit(), HL2). (O) The
 * households' OWN lines are money their own settling would make or lose with
 * no pool on the other side. HL1 named nine; HL2 (2026-12-10) mended five: a
 * bill nobody paid goes back to its own seller, a credit note on the sectors
 * ("- sectors SalesUnpaid") and the city's fees given back ("- treasury
 * FeesUnpaid"), the bank, the utility and the student loans booking the paid part,
 * the census's two are gone (every cell weighs in the savings), the public pay,
 * pensions and wage tax are handed on as the strike read them
 * (Game.keepHandOn()), and a bond's record follows its cells
 * (BondMarket.followCells()). Four stay as guards, which no measured city
 * strikes: the income, rent and fees handed to a row with no cell to settle,
 * and a bond's face no cell holds (BondMarket.getOrphanedToHouseholds()).
 * LongPlaytest holds their sum at nought every month; Households.detail prints
 * each and Households.figure() reads it. What a carrier revalued BETWEEN
 * presses would do (restrikeMoneyConstants re-strikes the constants before the
 * window opens) is held by the hand-on figures, which the restrike does not
 * move, and LongPlaytest asserts each month's open is the last month's close.
 *
 * The city's upkeep was one of those bills: the care, schools, research,
 * safety and transit upkeep and the bank's operating cost left a pool and
 * reached no household. Since HL1 they are bought of Business Services
 * (BusinessServices.sellUpkeep()), a pool paying a pool: noted, not declared,
 * and in transit in the seller's pool from the buyer's payment until its next
 * strike (pools(): its cash plus Ledger.upkeepSold), as the builders' order
 * book is. The transit bill's wages stay a DOMESTIC debit ("- transit Wages").
 *
 * Struck by Game.nextMonth() every month, always, because it costs a few
 * hundred getter reads; asserted by LongPlaytest and LongPlaytest.MoneyFixtures, and its
 * central bank lines by CentralBankCheck.
 */
public final class MoneyAudit {

    /** One month's strike. Immutable, so a harness can keep the worst one. */
    public static final class Result {
        public static final Result NONE = new Result(0, 0, 0, 0, 0, 0);

        public final int month;
        public final double before;
        public final double after;
        public final double inflows;
        public final double outflows;
        /** (after - before) - (inflows - outflows). Zero when money is conserved. */
        public final double residual;

        /** Every pool and flow by name, for chasing a residual. */
        public final String detail;

        /**
         * The figures behind detail's lines, as the model recorded them (EP2):
         * label to amount, in the order the lines were struck, a label struck
         * twice keeping its first amount, and nothing for an amount of zero
         * (detail prints none either). detail rounds each to two places, a step
         * of $10 at the factor; a harness that wants a figure reads it here.
         */
        public final java.util.Map<String, Double> figures;

        /**
         * The pools as this month's strike found them, and as it left them.
         *
         * Kept so that the bottom of the month can check the pools against
         * this month's close. The residual above reconciles within a month and
         * therefore cannot see money that moves in the GAP between two strikes:
         * such money is missing from the flows and already in the pools, the
         * two errors cancel, and the residual stays at $0.00. That is where
         * hot money sat for the whole life of the mechanic. See NOTHING AFTER
         * THE AUDIT MAY MOVE A POOL, the last thing Game.nextMonth() does, and
         * its assertions in LongPlaytest.audit() and LongPlaytest.MoneyFixtures.
         */
        public final double[] poolsAtOpen;
        public final double[] poolsAtClose;

        /* ---- the same month, seen as a balance of payments ---- */

        /** Goods and services sold abroad. */
        public final double tradeIn;
        /** ...and bought abroad. */
        public final double tradeOut;
        /** Interest received from foreign borrowers. */
        public final double incomeIn;
        /** ...and paid to foreign lenders. */
        public final double incomeOut;
        /** Capital arriving from abroad. */
        public final double financialIn;
        /** ...and leaving. */
        public final double financialOut;
        /** Foreign claims written off or settled, in the city's favour. */
        public final double valuationIn;
        /** ...and against it. */
        public final double valuationOut;
        /** Reserves sold for local money - the financing item, below the line. */
        public final double reserveIn;
        /** ...and bought with it. */
        public final double reserveOut;

        /* ---- and the part of it the central bank made or destroyed (0.7.0) ---- */

        /** Money the central bank made and paid into the pools: advances, interest on reserves, the remittance. */
        public final double moneyIn;
        /** ...and money paid back to it, which it destroyed: repayments, and the window's and the advances' interest. */
        public final double moneyOut;

        /* ---- and the part of it that crossed to or from a household (HL1, 2026-11-11) ---- */

        /** The sum of every DOMESTIC debit ("- ...") the strike recorded: what the pools paid households this month. */
        public final double toHouseholds;
        /** The sum of every DOMESTIC credit ("+ ...") the strike recorded: what households paid the pools this month. */
        public final double fromHouseholds;

        /** What the month did to M0, as the audit saw it cross the edge. CentralBankCheck holds it to the bank's own ledger. */
        public double moneyMade()        { return moneyIn - moneyOut; }

        /** Exports less imports. The visible balance. */
        public double tradeBalance()     { return tradeIn - tradeOut; }

        /** What the city earns on foreign assets, less what it pays on foreign debts. */
        public double incomeBalance()    { return incomeIn - incomeOut; }

        /** The two together. */
        public double currentAccount()   { return tradeBalance() + incomeBalance(); }

        /** Capital in less capital out. Real money, so it moves the reserve. */
        public double financialAccount() { return financialIn - financialOut; }

        /**
         * Claims forgiven or settled. Improves what the city owes the world; is
         * NOT a dollar earned, so it stays out of the reserve.
         */
        public double valuationChange() { return valuationIn - valuationOut; }

        /**
         * What the city's foreign position moved by this month.
         *
         * The two accounts together, which is the whole of the balance of
         * payments: every dollar that crossed the city's edge in either
         * direction, and nothing that merely crossed to a household.
         */
        public double foreignBalance()   { return currentAccount() + financialAccount(); }

        /** Everything crossing the edge that is foreign, in each direction. */
        public double foreignIn()  {
            return tradeIn + incomeIn + financialIn + valuationIn + reserveIn;
        }
        public double foreignOut() {
            return tradeOut + incomeOut + financialOut + valuationOut + reserveOut;
        }

        /** What the treasury did to its own reserve stock this month. */
        public double reserveChange() { return reserveOut - reserveIn; }

        /**
         * ...and everything crossing it that is not. Households, in other
         * words - and, since 0.7.0, the central bank, which is at home: its
         * flows are domestic, and moneyIn()/moneyOut() are the part of these
         * two it made or destroyed.
         */
        public double domesticIn()  { return inflows - foreignIn(); }
        public double domesticOut() { return outflows - foreignOut(); }

        Result(int month, double before, double after, double inflows, double outflows, double residual) {
            this(month, before, after, inflows, outflows, residual, "", new double[12], null, null);
        }

        Result(int month, double before, double after, double inflows, double outflows,
               double residual, String detail, double[] foreign) {
            this(month, before, after, inflows, outflows, residual, detail, foreign, null, null);
        }

        Result(int month, double before, double after, double inflows, double outflows,
               double residual, String detail, double[] foreign,
               double[] poolsAtOpen, double[] poolsAtClose) {
            this(month, before, after, inflows, outflows, residual, detail, foreign, poolsAtOpen, poolsAtClose, null);
        }

        Result(int month, double before, double after, double inflows, double outflows,
               double residual, String detail, double[] foreign,
               double[] poolsAtOpen, double[] poolsAtClose, java.util.Map<String, Double> figures) {
            this(month, before, after, inflows, outflows, residual, detail, foreign, poolsAtOpen, poolsAtClose, figures, 0, 0);
        }

        Result(int month, double before, double after, double inflows, double outflows,
               double residual, String detail, double[] foreign,
               double[] poolsAtOpen, double[] poolsAtClose, java.util.Map<String, Double> figures,
               double toHouseholds, double fromHouseholds) {
            this.toHouseholds = toHouseholds;
            this.fromHouseholds = fromHouseholds;
            this.figures = figures == null ? java.util.Map.of() : java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(figures));
            this.poolsAtOpen  = poolsAtOpen  == null ? null : poolsAtOpen.clone();
            this.poolsAtClose = poolsAtClose == null ? null : poolsAtClose.clone();
            this.month = month;
            this.before = before;
            this.after = after;
            this.inflows = inflows;
            this.outflows = outflows;
            this.residual = residual;
            this.detail = detail;
            this.tradeIn = foreign[0];
            this.tradeOut = foreign[1];
            this.incomeIn = foreign[2];
            this.incomeOut = foreign[3];
            this.financialIn = foreign[4];
            this.financialOut = foreign[5];
            this.reserveIn = foreign.length > 8 ? foreign[8] : 0;
            this.reserveOut = foreign.length > 9 ? foreign[9] : 0;
            this.valuationIn = foreign[6];
            this.valuationOut = foreign[7];
            this.moneyIn  = foreign.length > 10 ? foreign[10] : 0;
            this.moneyOut = foreign.length > 11 ? foreign[11] : 0;
        }

        /** The figure detail printed for this label, unrounded; 0 when no such line was struck (EP2). */
        public double figure(String label) {
            Double v = figures.get(label);
            return v == null ? 0 : v;
        }

        /** What crossed the edge this month, both ways: the size the residual is read against (MoneyAudit.tolerance(), 0.7.54). */
        public double moved() {
            return Math.abs(inflows) + Math.abs(outflows);
        }

        /** Residual as a share of what moved, so a $3 leak in a $3B city reads as 0. */
        public double relative() {
            double moved = Math.max(1, Math.abs(inflows) + Math.abs(outflows));
            return Math.abs(residual) / moved;
        }

        @Override public String toString() {
            return String.format("m%d pooled %,.2f -> %,.2f  in %,.2f  out %,.2f  residual %,.2f (%.4f%%)",
                    month, before, after, inflows, outflows, residual, relative() * 100);
        }
    }

    /**
     * One month's strike of the HOUSEHOLDS' identity (HL1, 2026-11-11), the second
     * the audit makes, beside the pools':
     *
     *     held(after) - held(before)  ==  (toHouseholds - fromHouseholds) + own
     *
     * where held is householdsHeld(), the two sums are the pools' own DOMESTIC
     * lines, as Result recorded them, and own is the households' OWN lines: what
     * their settling made or lost with no pool on the other side (see own). The
     * residual is money a household gained or lost that NO line names, the pools'
     * or its own. Immutable, like Result.
     */
    public static final class Households {
        public static final Households NONE = new Households(0, 0, 0, 0, 0, 0, "", null);

        public final int month;
        /** The households' savings as householdsHeld() read them at the top of the month. */
        public final double before;
        /** ...and at the strike. */
        public final double after;
        /** What the pools paid households this month: Result.toHouseholds. */
        public final double toHouseholds;
        /** What households paid the pools this month: Result.fromHouseholds. */
        public final double fromHouseholds;
        /**
         * The households' own lines, signed: money their own settling made or lost
         * with no pool on the other side. Each is a fault in the model that this
         * identity NAMES and measures and the next batch (HL2) mends; see detail.
         */
        public final double own;
        /** The own lines by name, one to a line that is not zero, as Result.detail prints the pools'. */
        public final String detail;
        /** The figures behind detail's lines, unrounded, label to amount, as Result.figures are (the label's sign is its direction; PublicWagesRestruck's amount is signed). */
        public final java.util.Map<String, Double> figures;
        /** (after - before) - (toHouseholds - fromHouseholds) - own. Zero when no household gained or lost a dollar no line names. */
        public final double residual;

        Households(int month, double before, double after, double toHouseholds, double fromHouseholds,
                   double own, String detail, java.util.Map<String, Double> figures) {
            this.month = month;
            this.before = before;
            this.after = after;
            this.toHouseholds = toHouseholds;
            this.fromHouseholds = fromHouseholds;
            this.own = own;
            this.detail = detail == null ? "" : detail;
            this.figures = figures == null ? java.util.Map.of()
                    : java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(figures));
            this.residual = (after - before) - (toHouseholds - fromHouseholds) - own;
        }

        /** The figure detail printed for this own line, unrounded; 0 when no such line was struck. */
        public double figure(String label) {
            Double v = figures.get(label);
            return v == null ? 0 : v;
        }

        /** What crossed between the pools and the households this month, both ways: the size the residual is read against. */
        public double moved() {
            return toHouseholds + fromHouseholds;
        }

        /** Residual as a share of what moved, as Result.relative() reads the pools' (what moved is held to at least 1, so a month nothing moved in reads 0, not noise). */
        public double relative() {
            return Math.abs(residual) / Math.max(1, moved());
        }

        @Override public String toString() {
            return String.format("m%d households %,.2f -> %,.2f  to %,.2f  from %,.2f  own %,.2f  residual %,.2f (%.4f%%)",
                    month, before, after, toHouseholds, fromHouseholds, own, residual, relative() * 100);
        }
    }

    /**
     * The households' savings, as the identity above reads them (HL1, 2026-11-11):
     * HouseholdBalance's total LESS what a buyback between two presses has already
     * paid them and the next month has not yet declared - the same timing difference
     * pools() carries on the treasury's side (getBuybackUnsettled()), seen from the
     * other: the press credits their savings at once (Game.repurchaseDebt()), the
     * window declares it leaving the pools at the next month's strike, so without
     * this the opening figure would already hold money the month is about to count -
     * PLUS what is in transit to them, householdsInTransit().
     */
    public static double householdsHeld(Game g) {
        return g.getHouseholdBalance().totalSavings() - g.getBuybackToHouseholdsUnsettled() + householdsInTransit(g);
    }

    /**
     * What the pools have paid, or been paid, that the households' savings have not
     * yet felt (HL1, 2026-11-11), signed as it adds to what they hold: the pools pay
     * or are credited in ONE press, and the households are handed or charged the same
     * money at their next monthly sync (Game.syncHouseholdAccounts(), from
     * updateHouseholdAccounts() in startOfMonthUpdate). Read live, the same
     * expression at the window's open and at the strike, so the money in transit at
     * the close is the money in transit at the next open and the window counts each
     * dollar once.
     */
    static double householdsInTransit(Game g) {
        PopulationManager p = g.getPopulationManager();
        EconomyManager e = g.getEconomyManager();
        Sectors sectors = g.getSectors();
        return
                // The public payrolls (bank, utilities, care, schools, research, safety, transit): the payers have paid them, the
                // households are handed them at the sync, as the strike read them (HL2, item 4: Game.keepHandOn(); live before
                // any strike, as the sync then hands them).
                handOn(g.getHandOnPublicPay(), publicWagesLive(g))
                // ...the pensions the treasury pays, which the pensioners are handed at the sync, the same way.
                + handOn(g.getHandOnPensions(), e.getPensionsPaid())
                // ...the wage tax the treasury struck, which the households are charged at the sync, the same way (before HL2 the
                // sync struck it again from the live wages, at the bands the restrike had moved).
                - handOn(g.getHandOnWageTax(), e.getTaxPolicy().wageTaxOn(p.getStaffedWagePerType(), null))
                // ...the fares the transit system has taken, which the riders are charged at the sync.
                - e.getTransitFares()
                // ...and the clinic's and the schools' fees, the same: the city has them, the households are charged next.
                - g.getHealthcare().getFees() - g.getEducation().getFees()
                // ...and what else comes off the payslips: the pension contributions and the EI and health premiums, which the
                // treasury banks at the strike and the sync charges at those stored figures a press later (HL1, 2026-11-11;
                // found in BondCheck's town, the one harness city with every lever open: its households' books missed by the
                // month's change in the three, 0.01 to 0.5 a month, in 40 months of 40).
                - e.getContributions() - e.getEiPremiums() - e.getHealthPremiums()
                // ...and the fuel duty (0.7.103): struck at the pump at 6d (Motoring.drawFuel(), Retail.sellFuel()) and banked by the
                // treasury at the strike, it is charged to the households with the fuel bill it is in at the next sync (setCommute(),
                // last month's bill). HL2's caused month found it (item 6; nothing at the default dial, so no measured city had it):
                // the households' books missed by the month's change in the duty, the payslips' signature.
                - e.getFuelDuty()
                // ...and the three counters paid out of the savings AFTER the sectors' strike (Game.startOfMonthUpdate():
                // motoring.month() sells the cars on Automotive, luxuryCounter.shop() the boutiques' pieces on Luxury Retail,
                // luxuryCounter.dine() the meals on Restaurants): the savings are down already, the sale is on the sector's pending
                // ledger and the audit counts it at the next strike. Retail's and Real Estate's sales are charged to the households
                // at the sync, in the statement's own month, so they are not in transit.
                + sectors.automotive().pending().salesToHouseholds
                + sectors.luxuryRetail().pending().salesToHouseholds
                + sectors.restaurants().pending().salesToHouseholds
                + sectors.businessServices().pending().salesToHouseholds
                // ...and the households' old steel and copper the yards have bought and paid into their savings at once
                // (HouseholdBalance.creditScrappedCars()), which the buyer's books strike a press later, where the line
                // "- sectors OldMetalToHouseholds" reads it: in the savings, not yet out of the pools, so it comes OFF what
                // they hold (HL1, 2026-11-11; the ensemble found it: no measuring city had a yard).
                - oldMetalInTransit(sectors)
                // ...and the sales the settlement found nobody paid (HL2, call 1): the strike counted them paid by the households,
                // whose savings never held them, and the credit note on the seller's pending ledger takes the cash back at its next
                // bank(), where "- sectors SalesUnpaid" reads it. Until then the till holds it and the households do not.
                - unpaidSalesInTransit(sectors);
    }

    /** A figure the strike kept for the next sync to hand on (HL2), or the live one before any strike kept it. */
    private static double handOn(double kept, double live) {
        return Double.isFinite(kept) ? kept : live;
    }

    /** The public wages live: everyone's wages less the sectors' own payrolls, what is left being the bank's, utilities', care's, schools', research's, safety's and transit's. What the sync handed until HL2, and still hands before any strike. */
    static double publicWagesLive(Game g) {
        double sectorPay = 0;
        for (Sector s : g.getSectors().all()) sectorPay += s.getPayroll();
        return g.getPopulationManager().getTotalWage() - sectorPay;
    }

    /** The pensions' line and the wage tax's, whose struck figures the next sync hands on (HL2; Game.keepHandOn()). */
    static final String PENSIONS_PAID = "- e PensionsPaid", WAGE_TAX = "+ e WageTax";

    /** The public payrolls the strike debited (HL2): what the next sync hands the households, Game.keepHandOn(). */
    static double publicPayrollsStruck(Result struck) {
        double t = 0;
        for (String label : PUBLIC_PAYROLLS) t += struck.figure(label);
        return t;
    }

    /** The strike's own labels for the public payrolls, whose sum the next sync hands on (publicPayrollsStruck()). */
    private static final String[] PUBLIC_PAYROLLS = {
            "- bank Payroll", "- utilities UtilityPayroll", "- care Payroll", "- schools Payroll",
            "- research Payroll", "- safety Payroll", "- transit Wages" };

    /** The households' own lines (HL1's nine; HL2 mended five and keeps these four as guards, held at nought) by the label households() notes them under, in the order it adds them; the first character is the sign each enters the own sum with. */
    public static final String[] OWN_LINES = {
            "- households UnsettledIncome", "+ households UnsettledRent", "+ households UnsettledFees",
            "- households BondFaceOrphaned" };

    /**
     * Strikes the households' identity for the month: householdsHeld() now, against the opening figure, the sums the pools' strike
     * recorded, and the households' OWN lines (HL1): faults of the model's, named here; HL2 mended five and keeps four as guards, held
     * at nought by LongPlaytest.
     */
    static Households households(Game g, double before, Result pools) {
        HouseholdBalance hb = g.getHouseholdBalance();
        StringBuilder detail = new StringBuilder();
        java.util.Map<String, Double> figures = new java.util.LinkedHashMap<>();
        double own = 0;
        // HL2: the bills a household could not fund and the shopping no settled cell paid are a credit note on the sellers since
        // HL2 (householdsInTransit(), "- sectors SalesUnpaid"), no longer own lines; the census's two are gone, every cell weighing.
        // Income the rows were handed that went to a cell too small to settle: the pools paid it, no household was given it.
        own += ownLine(detail, figures, "- households UnsettledIncome", hb.getUnsettledIncome(), -1);
        // The rent of the cells too small to settle: the landlords booked it, no household was charged.
        own += ownLine(detail, figures, "+ households UnsettledRent", hb.getUnsettledRent(), 1);
        // The treatment and tuition fees no settled cell was charged.
        own += ownLine(detail, figures, "+ households UnsettledFees", hb.getUnsettledFees(), 1);
        // Principal and coupons the issuers paid on the households' face that no cell holds, the bond's record less the cells' own
        // (BondMarket.getOrphanedToHouseholds()): the pools paid it, no household was given it. Signed. Since HL2 the record follows
        // the cells at every census and at the record date (BondMarket.followCells()), so this is a guard: a coupon paid on a cell
        // emptied between the record date and the payment.
        own += ownLine(detail, figures, "- households BondFaceOrphaned", g.getBondMarket().getOrphanedToHouseholds(), -1);
        // HL2 (item 4): the public wages are handed on as the strike read them (Game.keepHandOn()), no longer struck again live, so
        // HL1's PublicWagesRestruck is gone.
        return new Households(g.getMonth(), before, householdsHeld(g), pools.toHouseholds, pools.fromHouseholds,
                own, detail.toString(), figures);
    }

    /** One own line: noted as Result.detail's lines are when it is not zero, and its share of the own sum returned (sign 1 adds the amount, -1 takes it off). */
    private static double ownLine(StringBuilder detail, java.util.Map<String, Double> figures, String label, double amount, int sign) {
        if (amount != 0) {
            detail.append(String.format("      %-36s %,14.2f%n", label, amount));
            figures.putIfAbsent(label, amount);
        }
        return sign * amount;
    }

    private MoneyAudit() {}

    /**
     * WHICH SIDE OF WHICH BOUNDARY A FLOW CROSSES.
     *
     * "Outside the pools" has always meant two completely different things, and
     * until 2026-09-07 nothing here told them apart:
     *
     *   DOMESTIC  - households. They are outside the audited pools because they
     *               are not modelled as one, not because they are abroad. Wages,
     *               rent, shopping, the tax taken at the door, what the bank
     *               lends a family and what it gets back.
     *
     *   TRADE     - the rest of the world, goods and services: sold abroad,
     *               bought abroad.
     *
     *   INCOME     - the rest of the world, PRIMARY INCOME: interest paid to
     *               foreign creditors, and one day received from them. Kept
     *               apart from TRADE because "imports" ought to mean goods -
     *               and because a city whose current account is in deficit
     *               entirely on its interest bill is in a different kind of
     *               trouble from one that simply buys more than it sells.
     *
     *   FINANCIAL - the rest of the world, on the FINANCIAL ACCOUNT: capital
     *               actually moving. Shareholders putting money into the bank
     *               today; foreign borrowing and the carry trade later.
     *
     *   VALUATION - the rest of the world, but NOT money moving: the shortfall a
     *               failed bank's foreign creditors absorb, and the settlement
     *               when a city's first branch takes over from the lenders it
     *               replaces. These improve what the city owes the world without
     *               a single dollar being earned, so they belong in the audit -
     *               the pools really do move - and NOT in the reserve. One
     *               goes the other way (LF1c): a short closed for nothing at a
     *               company with no shares in issue, which the world is let off
     *               and its buyers lose - valuationOut, against the city.
     *
     *               Measured before this was split out: a city's reserve swung
     *               from -$88M to +$50M and back on bank resolutions alone,
     *               which told the player nothing whatever about whether they
     *               were selling more than they were buying.
     *
     * Splitting them turns this class into a BALANCE OF PAYMENTS at no extra
     * cost. The foreign subset of a list that already reconciles to the cent IS
     * the balance of payments, and the running total of it is the city's
     * reserve position - see ForeignAccounts.
     *
     * The tag is on the flow itself rather than in a second list somewhere,
     * which is the whole point: a line added here cannot be forgotten there,
     * and ForeignCheck asserts that domestic and foreign together come to
     * exactly what this class already said crossed the edge.
     *
     * Which line of the balance of payments a flow belongs on.
     *
     * RESERVE is the odd one, and it is odd for the reason the textbooks make
     * it odd. A balance of payments reads:
     *
     *     current account + capital account + financial account
     *                                            = change in reserve assets
     *
     * Reserve transactions are the FINANCING item - the thing that settles the
     * balance - not part of the balance being settled. Putting them inside the
     * financial account makes an intervention finance itself, and it did:
     * ForeignAccounts moved the stock directly AND takeMonth() moved it again
     * off the financial account, so buying reserves cost cash and built
     * nothing, and SELLING them raised cash and left the stock where it was.
     * A player could sell $1,000 of reserves every month for ever. Jerus found
     * it by playing: "i can go to the tab and sell my reserves... and it builds
     * back up?"
     *
     * Still FOREIGN - the money genuinely crosses the city's edge and the
     * domestic/foreign split has to stay exhaustive - just not financial.
     *
     *   MONEY     - the central bank (0.7.0): money MADE and paid into the
     *               pools - an advance, interest on reserves, the remittance -
     *               and money paid back to it and DESTROYED - a repayment, the
     *               window's interest, the advances'. A boundary participant
     *               like the households, and at home like them, so it is
     *               domestic on the balance of payments; it has a scope of its
     *               own because the month's MONEY in less out is the change in
     *               M0, and CentralBankCheck holds the audit to that. See
     *               CentralBank.
     *
     *   BOOK      - (HL1, 2026-11-11) a line with no cash behind it and nobody on
     *               its other side: the pools' half of a write-off whose other
     *               half is VALUATION, listed so the identity sums. It was
     *               DOMESTIC until the households' identity (see the class
     *               comment) began to read every DOMESTIC line as a household's,
     *               and a write-off is nobody's. It is recorded exactly as
     *               DOMESTIC is for the balance of payments, so domesticIn()
     *               and domesticOut() do not move.
     */
    public enum Scope { DOMESTIC, TRADE, INCOME, FINANCIAL, VALUATION, RESERVE, MONEY, BOOK }

    /** Label, amount and scope, for one line of the month. */
    private interface Tagged {
        double apply(String label, double amount, Scope scope);
    }

    /**
     * The pools, by name: the city, every sector in the registry's order, the
     * builders' order book, the bank, and since 0.7.14 the city's fund (on
     * the end, so every other pool keeps its place). SINCE THE SECTOR TEMPLATE (2026-09-11)
     * the sectors come from Sectors.KEYS rather than a literal, and the
     * "cheque in the post" pool is gone with the lag that needed it - a
     * trade is booked on both sides in the same strike now.
     */
    static final String[] POOL_NAMES = poolNames();

    private static String[] poolNames() {
        String[] names = new String[Sectors.KEYS.length + 5];
        names[0] = "city";
        for (int i = 0; i < Sectors.KEYS.length; i++) names[1 + i] = Sectors.KEYS[i].toLowerCase();
        names[Sectors.KEYS.length + 1] = "order book";
        names[Sectors.KEYS.length + 2] = "bank";
        names[Sectors.KEYS.length + 3] = "fund";
        names[Sectors.KEYS.length + 4] = "bond coupon clearing";
        return names;
    }

    /** The pools, in POOL_NAMES order. */
    public static double[] pools(Game g) {
        Sectors sectors = g.getSectors();
        double[] pools = new double[POOL_NAMES.length];
        int i = 0;
        /*
         * THE TREASURY, PLUS WHAT A BUYBACK HAS PAID OUT OF THE POOLS AND THE
         * MONTH HAS NOT YET DECLARED (0.7.1): the households' share, the
         * world's and the dollar holders', paid between two presses and seen
         * leaving in the next month's window - the treasury's end of the
         * shape the bank's unsettled paper has below. (The central bank's was
         * here too, as its redemption, until CD4: a buyback pays it nothing,
         * D18. A call does pay it, through CentralBank.paperBoughtBack(), and
         * the redemption is carried here again, by getBuybackUnsettled().)
         * See Game.buyBack() and Game.callLine().
         */
        pools[i++] = g.getCash() + g.getBuybackUnsettled();
        /*
         * ...AND THE UPKEEP BOUGHT OF BUSINESS SERVICES (HL1): the city's services
         * and the bank pay it between two presses and the seller banks it at its
         * next strike, so until then it is in transit, counted with the seller's
         * pool as the builders' order book is below (Ledger.upkeepSold). Every
         * sector's is read, though only Business Services is ever sold any.
         */
        for (Sector s : sectors.all()) {
            pools[i++] = s.getCash() + s.pending().upkeepSold
                    // RES4 (spec section 9): the parking pools' common accounts, counted with the manager that holds them
                    // in trust - no new pool, the pool layout is asserted by sector checks.
                    + (s == sectors.realEstate() ? sectors.realEstate().parking().commonCash() : 0)
                    // HO1: ...and the common accounts of the homes' owners, held the same way (HomeMarket.accountCash())
                    + (s == sectors.realEstate() ? sectors.realEstate().homeMarket().accountCash() : 0);
        }
        pools[i++] = sectors.construction().getOrderBookForAudit();
        /*
         * THE BANK, since 2026-09-07. It holds the city's lending, so a loan
         * to a sector or to the treasury is an internal transfer that cancels
         * rather than money arriving from outside. Households are still
         * OUTSIDE, so what the bank lends a family is a real outflow.
         *
         * LESS WHAT IT OWES FOR THE CITY'S PAPER, since 2026-09-21, when it
         * started paying for it. The city sells its bonds between two
         * presses and the treasury has the cash at once; the bank pays at the
         * settle at the bottom of the next month. In between, the money is
         * the treasury's and the bank owes it - so its pool is its cash less
         * getCityPaperUnsettled(), the same timing difference the builders'
         * order book is carried for above. Counted this way an issue moves
         * nothing between the pools and the settle moves nothing either;
         * counted as bare cash, the settle would read as the bank's money
         * vanishing inside a month whose window opened after the treasury
         * had already been paid.
         */
        /*
         * ...AND PLUS WHAT IT OWES THE CENTRAL BANK'S WINDOW, since 0.7.0. The
         * bank's cash is its NET position - a negative balance is borrowing,
         * see Bank's FUNDING SIDE - so the window's loan is already inside it
         * the day the bank lends past its deposits. The central bank books
         * the advance once a month at the settle, and it is money made: the
         * pool is the cash the bank would hold had the advance been paid in,
         * so the advance moves the pool by exactly what the audit declares as
         * "+ centralbank AdvancedToBank", and a repayment the other way.
         */
        pools[i++] = g.getBank().getCash() + g.getCentralBank().getAdvancesToBank()
                + g.getBank().getForeignWholesale()
                - g.getCityPaperUnsettled();
        /*
         * THE CITY'S FUND (0.7.14), its cash: the government's, inside the
         * city, and a pool of its own so the treasury's pool still reads the
         * treasury. Money between the two - the dial's pay-in, the hand's pay
         * in and draw out, the withdrawal to the budget - is a pool paying a pool and
         * cancels, as the resolution the treasury pays the bank does, and as a
         * dividend, a coupon or a principal a company or the bank pays the
         * fund does. What crosses the edge is what it trades with the
         * households and the world, declared below. See TreasuryFund.
         */
        pools[i++] = g.getFund().getCash();
        pools[i++] = g.getBondMarket().couponClearingCash();
        return pools;
    }

    /* =======================================================================
       HOW CLOSE IS CLOSE ENOUGH, AT ANY SIZE (0.7.54)

       Money is a double in thousands. A harness's "cent" is 0.01 of a unit,
       $10, and a double holds that only below 2^46 units, 7.0e13; a 10
       billion city's treasury is 2.6e13, its lifetime exports 2.3e14, and
       there a double's own step is 0.03 of a unit (the project's
       spec-scale.md, section 3). An absolute cent then fails on the
       rounding of the sum itself. The audit was always relative (Result.
       relative()), and its worst at every size measured was 1.1e-12 of what
       moved.

       So a comparison of money allows a cent, or a part in RELATIVE_TOLERANCE
       of the figures it is made of, whichever is more - the study's star 6,
       as TreasuryCheck.nearOf() already did with a part in a billion. Below
       CENT / RELATIVE_TOLERANCE, ten billion units at today's prices and 260
       million at 1900's (EP1: CENT is 0.01 times PriceLevel.FACTOR), that is
       the cent exactly.
       A comparison held tighter than a cent passes its own floor
       (tolerance(floor, scale)), and keeps it exactly below the same ten
       billion units, where a part in a trillion is still under a cent: the
       relative part takes over only where the cent's own rule would. Every
       harness city but ScaleCheck's copies is far under that size
       (TreasuryCheck's bus town is 2.5 million units), and nothing at
       today's sizes is let through that was not before.

       ...AND A FLOOR NEVER UNDER THE FIGURES' OWN STEP (0.7.63 at 8 steps,
       0.7.64 at 64; batch L).
       Below ten billion units a floor of its own stood alone, and a floor of
       1e-6 is a few of a double's steps or fewer from 2^30 units (1.07e9,
       where the step is 2.4e-7, the floor four of them) to ten billion (the
       step 1.9e-6, the floor half of one): batch K's ScaleCheck copy at month
       430 failed a Retail cash-flow statement that missed by 1.3e-6 on
       figures of 4.7e9 - 1.4 steps, rounding and nothing else. So a floor
       is at least ULP_STEPS of a double's steps at the size (Math.ulp()).
       What the floors under a cent read in the suite, measured (batch L's
       scratch, tol/): at most 2.5e6 units (TreasuryCheck's bus town),
       1.5e5 (MortgageCheck), 1.1e5 (BankCheck), 9.0e3 (CentralBankCheck)
       and 1.2e3 (HistoryCheck's .005) - where ULP_STEPS steps are 3.0e-8
       and under, so every one of them is held to its floor exactly, as
       before; ULP_STEPS steps pass 1e-6 only from 2^27 units (1.3e8), which
       only ScaleCheck's copies reach. A cent never moves: ULP_STEPS steps
       pass a cent only from 2^40 units (1.1e12), where the relative part is
       already 1.1 units (EP1: from 2^35, 3.4e10, at 1900's cent, where it
       is already 0.034). The build Jerus was given as 0.7.63 held the floor
       at 8 steps (the most a cash-flow statement missed by at months 410 and
       430, 6 steps); batch L's copies at 410 to 570 measured the bank's
       equity at 57.7 steps and a statement at 10.75, both past 8, so 0.7.64
       holds it at 64.
       ======================================================================= */

    /**
     * A harness's cent: 0.01 of a unit of a thousand dollars at today's prices, times PriceLevel.FACTOR - the least a money comparison has
     * allowed, priced at the founding's level (EP1, the ship gate's review: the cent stayed .01 while every anchor fell to 1900's price level,
     * and at FACTOR 0.02588 a cent of thousands is $10 of 1900, $386 of today, so every conservation check through tolerance() passed a leak
     * 38.6 times the size main's let by). A twin founded at today's prices (-Dcbs.priceLevel=1) has the old cent exactly.
     */
    public static final double CENT = .01 * PriceLevel.FACTOR;

    /** ...and the share of the figures compared that their own rounding is allowed past it: a part in a trillion. */
    public static final double RELATIVE_TOLERANCE = 1e-12;

    /**
     * ...and the least a floor allows, in a double's steps at the size of the
     * figures compared (0.7.64; 8 in 0.7.63): the most an identity held to a floor under a
     * cent was measured to miss by, in steps of the figures it is made of -
     * the bank's equity movement in ScaleCheck's copies, 57.7 steps, and a
     * sector's cash-flow statement 10.75 steps on 9.9e9 units, where the
     * relative part does not reach (batch L's scratch, scale/: the copies of
     * the playtest's city at months 410 to 570) - to the next power of two.
     * An identity is a signed sum of its figures, and each of them carries
     * its own rounding in: a floor under this fails on rounding alone.
     */
    public static final double ULP_STEPS = 64;

    /** How far two money figures of about this size may miss and still agree: CENT, or RELATIVE_TOLERANCE of the size, whichever is more. */
    public static double tolerance(double scale) {
        return tolerance(CENT, scale);
    }

    /**
     * ...for a comparison held to a floor of its own: the floor while
     * RELATIVE_TOLERANCE of the size is under a cent, and past that the
     * larger of the two - and since 0.7.63 the floor never under ULP_STEPS of
     * a double's steps at the size (a size that is not a number keeps the
     * floor alone, as it always did).
     */
    public static double tolerance(double floor, double scale) {
        double size = Math.abs(scale);
        double least = Double.isFinite(size) ? Math.max(floor, ULP_STEPS * Math.ulp(size)) : floor;
        double relative = RELATIVE_TOLERANCE * size;
        return Double.isFinite(relative) && relative > CENT ? Math.max(least, relative) : least;
    }

    /**
     * Every dollar in the pools: the city's, its businesses', the builders'
     * order book, and the bank's - plus what it owes the window, less what it
     * owes for the city's paper - and the city's fund's (0.7.14).
     */
    public static double pooled(Game g) {
        double total = 0;
        for (double p : pools(g)) total += p;
        return total;
    }

    /**
     * Strikes the month. Called at the bottom of nextMonth(), after every
     * statement has run and every payment has moved.
     *
     * @param before      pooled() as it stood at the top of the month
     * @param interestDue the city's interest accrued going in, which is what
     *                    finalUpdateEconomy() pays this month and then clears
     */
    static Result strike(Game g, double before, double interestDue) {
        return strike(g, before, null, interestDue);
    }

    /** As above, and with the opening pools the result can say which pool moved unexplained. */
    static Result strike(Game g, double before, double[] poolsBefore, double interestDue) {
        StringBuilder detail = new StringBuilder();
        java.util.Map<String, Double> figures = new java.util.LinkedHashMap<>();
        java.util.function.BiConsumer<String, Double> note = (label, amount) -> {
            if (amount != 0) {
                detail.append(String.format("      %-36s %,14.2f%n", label, amount));
                figures.putIfAbsent(label, amount);
            }
        };
        /*
         * Two recorders rather than one, so the DIRECTION is stated at the call
         * site instead of inferred. `in += credit.apply(...)` cannot quietly
         * become an outflow the way a single tagged helper could.
         */
        double[] foreign = new double[12];
        // HL1 (2026-11-11): what the DOMESTIC lines paid households and took of them, for Households' identity.
        double[] household = new double[2];
        Tagged credit = (label, amount, scope) -> {
            note.accept(label, amount);
            switch (scope) {
                case DOMESTIC  -> household[1] += amount;
                case TRADE     -> foreign[0] += amount;
                case INCOME    -> foreign[2] += amount;
                case FINANCIAL -> foreign[4] += amount;
                case VALUATION -> foreign[6] += amount;
                case RESERVE   -> foreign[8] += amount;
                case MONEY     -> foreign[10] += amount;
                default        -> { }
            }
            return amount;
        };
        Tagged debit = (label, amount, scope) -> {
            note.accept(label, amount);
            switch (scope) {
                case DOMESTIC  -> household[0] += amount;
                case TRADE     -> foreign[1] += amount;
                case INCOME    -> foreign[3] += amount;
                case FINANCIAL -> foreign[5] += amount;
                case VALUATION -> foreign[7] += amount;
                case RESERVE   -> foreign[9] += amount;
                case MONEY     -> foreign[11] += amount;
                default        -> { }
            }
            return amount;
        };
        EconomyManager e = g.getEconomyManager();
        Sectors sectors = g.getSectors();
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        Healthcare care = g.getHealthcare();
        Education schools = g.getEducation();

        double in = 0;
        // Households: what they spend in the shops and on rent, and what the
        // city takes off their pay and charges them at the door. Every
        // sector's sales to households, as its statement booked them.
        for (Sector s : sectors.all()) {
            in += credit.apply("+ " + s.key() + " SalesToHouseholds", s.statement().salesToHouseholds, Scope.DOMESTIC);
        }
        // RES4: ...and what households paid into the parking pools' common accounts at the settlement (held in Real Estate's
        // pool as trustee, pools() above): the share of the bays let that is not Real Estate's revenue.
        in += credit.apply("+ " + sectors.realEstate().key() + " ParkingCommon", g.getLastParkingCommonReceived(), Scope.DOMESTIC);
        /*
         * HO1: WHAT THE OWNERS OF HOMES PAID (HouseholdBalance's owner bills, the paid part only: what a cell could not fund is arrears, taken
         * off the Unfunded line, and no recipient was paid it): the mortgage's principal to the bank (its interest is in InterestEarned
         * below, with the cards'), the property tax to the treasury, the common fees into the accounts (held in Real Estate's pool, pools()
         * above) and the private costs to Real Estate (upkeep sold, in transit like the parking's recovery).
         */
        in += credit.apply("+ bank HomeMortgagePrincipal", g.getHouseholdBalance().homeBillsPrincipal(), Scope.DOMESTIC);
        in += credit.apply("+ treasury HomePropertyTax", g.getHouseholdBalance().homeBillsTax(), Scope.DOMESTIC);
        // PW8: ...and the power of the homes the households live in, paid to the utility (HomePower), which books it with the sectors' bills;
        // since REV-HL2 the paid part, the share a cell could not fund the utility's own write-off (HouseholdBalance.getLastPowerPaid()).
        in += credit.apply("+ utilities HomePower", g.getHouseholdBalance().getLastPowerPaid(), Scope.DOMESTIC);
        in += credit.apply("+ " + sectors.realEstate().key() + " HomeFees", g.getHouseholdBalance().homeBillsFeesTotal(), Scope.DOMESTIC);
        in += credit.apply("+ " + sectors.realEstate().key() + " HomeCosts", g.getHouseholdBalance().homeBillsCosts(), Scope.DOMESTIC);
        /*
         * ...AND WHAT THE BUYERS PAID AT THE CLOSINGS (HO1): the down payments and the land transfer tax, from their savings. The loan the bank
         * advances (homeLent: no part of LentToHouseholds), the premium it passes to the treasury, the proceeds a seller is paid and what Real Estate
         * prepays on its mortgages, and a forced sale's claims on the proceeds, are pool to pool: no line.
         */
        in += credit.apply("+ households HomeDownPayments", g.getSectors().realEstate().homeMarket().flow(HomeMarket.DOWN_PAYMENTS), Scope.DOMESTIC);
        in += credit.apply("+ treasury HomeClosingTax", g.getSectors().realEstate().homeMarket().flow(HomeMarket.CLOSING_TAX_PAID), Scope.DOMESTIC);
        // ...and what the estates paid on homes their people had lost (a personal debt, out of the savings before the heirs have them): to who was owed, pool by pool.
        in += credit.apply("+ estates HomeDebt", g.getSectors().realEstate().homeMarket().flow(HomeMarket.ESTATES_PAID_ON_LOST), Scope.DOMESTIC);
        // ...and what the sellers of a spare home, or of one traded at a stage change (HO2), paid of what its price did not reach.
        in += credit.apply("+ households HomeSoldShort", g.getSectors().realEstate().homeMarket().flow(HomeMarket.SPARE_FROM_SAVINGS), Scope.DOMESTIC);
        in += credit.apply(WAGE_TAX, e.getWageTax(), Scope.DOMESTIC);
        in += credit.apply("+ e Contributions", e.getContributions(), Scope.DOMESTIC);
        // The EI premium, off the same payslips, and the student loans the
        // graduates repaid - households are outside the pools (2026-09-11).
        in += credit.apply("+ e EiPremiums", e.getEiPremiums(), Scope.DOMESTIC);
        // ...and the health premium off the same payslips (2026-09-19): a
        // household -> treasury transfer, like the EI premium beside it.
        in += credit.apply("+ e HealthPremiums", e.getHealthPremiums(), Scope.DOMESTIC);
        in += credit.apply("+ treasury StudentLoansRepaid", g.getStudentLoansRepaid(), Scope.DOMESTIC);
        // ...and the interest the graduates paid on them (2026-09-21): a
        // household -> treasury flow like the principal beside it, and a
        // budget line where the principal is not.
        in += credit.apply("+ treasury StudentLoanInterest", g.getStudentLoanInterest(), Scope.DOMESTIC);
        in += credit.apply("+ care Fees", care.getFees(), Scope.DOMESTIC);
        in += credit.apply("+ schools Fees", schools.getFees(), Scope.DOMESTIC);
        /*
         * ...AND THE FARE (2026-09-16), which belongs beside those two and was
         * missing from this list since the day transit was built. The city
         * banked it inside getTotalIncome() and no household was ever debited
         * for it, so the pools gained money the flows could not explain - and
         * nothing caught it for the plainest possible reason: until the advisor
         * learned to buy a bus, no city in any harness ever had a rider. See
         * HouseholdAccounts.fares.
         */
        in += credit.apply("+ e TransitFares",
                e.getTransitFares(), Scope.DOMESTIC);
        // ...and the fuel duty the drivers paid at the pump (0.7.103), into the treasury with the tax take
        // as the fares are: a household -> treasury flow, beside the grocers' sale it came with.
        in += credit.apply("+ e FuelDuty", e.getFuelDuty(), Scope.DOMESTIC);
        // The world: every sector's exports, at the price the statement sold them for.
        for (Sector s : sectors.all()) {
            in += credit.apply("+ " + s.key() + " Exports", s.statement().exports, Scope.TRADE);
        }
        // ...and the strategic reserve's crude shipped (0.7.85), settled at the strike beside the
        // sectors' month; what the refiners bought of it is a pool paying a pool, not listed. Since
        // 0.7.103 (A8) a release the refiners do not take stays in the tanks, so this is only a
        // save's month in flight from before.
        in += credit.apply("+ city ReserveSales", g.getReserve().getSettledExports(), Scope.TRADE);
        /*
         * THE LENDER IS INSIDE THE CITY NOW.
         *
         * A business loan and a city bond used to arrive from outside and their
         * interest used to leave, so the audit saw money created at one end and
         * destroyed at the other and balanced only because both were declared.
         * The bank funds them out of its own cash, so all four of those lines -
         * lent, repaid, interest, principal - are transfers between two pools
         * and cancel. What is left is what actually crosses the city's edge.
         *
         * SO DO THE LANDLORDS' INSURED MORTGAGES (0.7.11), all four of their
         * flows, and so none has a line here: the funding (the bank lends the
         * principal at the settle, beside every loan), the premium (out of
         * that principal to the treasury as the mortgage is written), the
         * principal each payment takes (from the landlord's till to the bank
         * with every repayment), and a claim (the treasury to the bank, when
         * a write-down takes an insured balance - pool to pool, as a rescue
         * is). Every one leaves one pool and arrives in another the same
         * month; the residual is what says so.
         */
        in += credit.apply("+ bank RepaidByHouseholds", g.getBank().getRepaidByHouseholds(), Scope.DOMESTIC);
        /*
         * ...AND THE ACCOUNT FEES THEY PAID IT (0.7.7), from outside the pools
         * like the repayments beside them. The loan fees need no line: a
         * business's is handed from its pool to the bank's and cancels, and a
         * household's is added to what it owes and moves no cash until it is
         * repaid, through the line above. See Bank, FEES.
         */
        in += credit.apply("+ bank AccountFees", g.getBank().getAccountFees(), Scope.DOMESTIC);
        /*
         * THE HOUSEHOLDS BUY THE CITY'S PAPER (0.7.1), at the settle of an
         * issue: their cash is what the bank did not have to pay the treasury
         * for, so it arrives in the bank's pool from outside the pools, like a
         * repayment. See Game's THE HOUSEHOLDS TAKE THEIR SHARE.
         */
        in += credit.apply("+ households BoughtCityPaper", g.getHouseholdsBoughtPaper(), Scope.DOMESTIC);
        /*
         * ...AND SO DOES THE WORLD (CD2, slice 5, D7): what it paid for its
         * allotment at the same settle arrives from abroad the same way - the
         * bank did not have to pay the treasury for it - so it is a financial
         * inflow, declared and seen by the currency as hot money arriving is.
         * Its coupon, principal and sales are the debits below.
         */
        in += credit.apply("+ world PaperBoughtByWorld", g.getWorldBoughtPaper(), Scope.FINANCIAL);
        /*
         * THE BUSINESSES' BONDS (0.7.12). An issuer, the bank and a company
         * that holds a bond are all pools; the households and the world are
         * not. So a bond changing hands between two pools, a coupon or the
         * principal paid to the bank or a company, an issue's costs to the
         * bank as underwriter, and the bank's own purchases cancel, and have
         * no line. What crosses the edge is declared: the households' money
         * into the pools for bonds - at issue, and from the bank and the
         * companies on the book - and the world's, a financial inflow the
         * currency sees. The two trades that pass between the households and
         * the world are both outside the pools and are declared as pairs, as
         * their dollars abroad are; so is what a default takes off the
         * world's bonds, a valuation with no cash in it. See BondMarket.
         */
        BondMarket bm = g.getBondMarket();
        in += credit.apply("+ bonds BoughtByHouseholds", bm.getHouseholdsBought(), Scope.DOMESTIC);
        in += credit.apply("+ bonds BoughtAbroad", bm.getWorldBought(), Scope.FINANCIAL);
        in += credit.apply("+ bonds HouseholdsSoldAbroad", bm.getHouseholdsSoldAbroad(), Scope.FINANCIAL);
        in += credit.apply("+ bonds HouseholdsBoughtAbroad (from their savings)", bm.getHouseholdsBoughtAbroad(), Scope.DOMESTIC);
        in += credit.apply("+ bonds WrittenOffAbroad", bm.getWorldWrittenOff(), Scope.VALUATION);
        /*
         * THE BANK'S LOAN PACKAGES SOLD ABROAD (LP1): what a buyer abroad pays for one is money into the bank, a financial inflow; the loans'
         * interest net of servicing and their principal go back out (below), and what its defaults cost its holder is a valuation with no
         * cash in it, as the bonds' is. The fund's own purchases and receipts are inside the pools and need no line.
         */
        ForeignAccounts packagesAbroad = g.getForeignAccounts();
        in += credit.apply("+ bank PackagesSoldAbroad", packagesAbroad.getPackagesBought(), Scope.FINANCIAL);
        in += credit.apply("+ bank PackageLossesAbroad", packagesAbroad.getPackageLosses(), Scope.VALUATION);
        /*
         * The shareholders' capital when a branch opens - money from outside the
         * city, and the only reason a bank can begin lending at all. A bailout
         * paid by the treasury is NOT here: that is the city's own money moving
         * to the bank's pool, and it cancels.
         */
        in += credit.apply("+ bank CapitalInjected", g.getBank().getCapitalInjected(), Scope.FINANCIAL);
        /*
         * ...and the half of it the city's own savers put up, which is money
         * arriving from outside the audited POOLS but not from outside the
         * COUNTRY. See Bank.injectCapital(): this line is why the balance of
         * payments is no longer dominated by a number nobody chose.
         */
        in += credit.apply("+ bank CapitalFromHome",
                g.getBank().getCapitalFromHome(), Scope.DOMESTIC);

        /*
         * HOT MONEY, arriving to chase the city's rate. A financial inflow with
         * no maturity and nothing owed - which is exactly what makes it
         * dangerous, and why the outflow line below is the one that ends
         * credit booms. See CapitalFlows.
         */
        in += credit.apply("+ bank HotMoneyIn", g.getBank().getHotMoneyIn(), Scope.FINANCIAL);

        /*
         * THE CARRY TRADE COMING HOME. A foreigner who borrowed local and took
         * it abroad has bought the currency back to repay - money arriving, and
         * the squeeze that makes an unwind hurt. Financial, like hot money: it
         * is a claim being settled, not a good being sold.
         */
        in += credit.apply("+ bank CarryRepaid", g.getBank().getCarryRepaid(), Scope.FINANCIAL);

        /*
         * ...and what they pay for the privilege, which is earned abroad and so
         * is INCOME rather than domestic interest. It is inside interestEarned
         * as well, because it is interest - so the domestic interest line below
         * nets it out, exactly as it already nets out the bank's interest on
         * reserves (placed abroad, and netted out the same way, before 0.7.0).
         */
        in += credit.apply("+ bank CarryInterest", g.getBank().getCarryInterest(), Scope.INCOME);
        /*
         * THE SECTORS' OWN MONEY, ABROAD AND BACK. The outflow is a financial
         * debit like a stranger's money leaving; the coupon it earns is
         * income, like the coupon the city pays. Both move inside this
         * window, which hot money does not - see OutwardInvestment.takeMonth()
         * and payCoupons().
         */
        in += credit.apply("+ sectors BroughtHome", g.getOutwardInvestment().getBroughtHomeThisMonth(), Scope.FINANCIAL);
        // Earned abroad and kept there (HD2, 2026-10-30): an income credit and a financial
        // debit of the same size, "sectors ForeignInterestReinvested", and no cash in any pool.
        // Declared both ways so the balance of payments reads what a reinvested coupon is. It
        // is a line of each sector's profit (HD1), so the profit tax and the dividend struck on
        // it move a sector's till to the city and to the owners like any other, audited.
        in += credit.apply("+ sectors ForeignInterest", g.getOutwardInvestment().getInterestThisMonth(), Scope.INCOME);
        /*
         * WHAT THE GROCERS' SUPPLIERS ABROAD WAITED FOR (0.7.44; SupplierCredit).
         * The statement's imports line is the whole bill, debited as trade
         * above; the strike paid the world all of it but what the world let
         * the shops have on credit, which stayed in their till - a financial
         * inflow, a claim the world holds on the city - and repaid what the
         * strike before left owed, a financial outflow. The local suppliers'
         * share moves pool to pool and is not declared.
         */
        for (Sector s : sectors.all()) {
            SupplierCredit trade = s.supplierCredit();
            if (trade == null) continue;
            in += credit.apply("+ " + s.key() + " SupplierCreditAbroad", trade.owedTo(Trade.WORLD), Scope.FINANCIAL);
        }
        /*
         * THE HOUSEHOLDS' PAPER ABROAD, since 2026-09-11. The households are
         * outside the pools, so every one of their foreign flows is a pair
         * that cancels here and reads on the balance of payments: what came
         * home is a financial inflow into their savings (domestic, out of
         * nobody's pool); what went abroad is a financial outflow out of
         * their savings; the coupon is income paid home, unlike the
         * sectors', which is kept abroad (HD2). See HouseholdBalance.investAbroad().
         */
        in += credit.apply("+ households BroughtHome", g.getHouseholdBalance().getBroughtHome(), Scope.FINANCIAL);
        in += credit.apply("+ households SavedFromAbroad", g.getHouseholdBalance().getSentAbroad(), Scope.DOMESTIC);
        /*
         * MIGRATION'S MONEY (HL1, 2026-11-11), two more pairs of the same kind. What the month's
         * newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS) is money from abroad into
         * their savings: FINANCIAL in here, DOMESTIC out ("- households ArrivedWith (into their
         * savings)") below. What the leavers took with them is the other way: out of their savings,
         * DOMESTIC in ("+ households LeftWith (from their savings)"), FINANCIAL out below. The
         * pools see neither pair; the households' identity does, and the balance of payments now
         * carries migrants' transfers, as a real one does (spec-wealth 3.4, item 4).
         */
        in += credit.apply("+ households ArrivedWith", g.getHouseholdBalance().getArrivedWith(), Scope.FINANCIAL);
        in += credit.apply("+ unclaimed HouseholdCash", g.getEstateCustody().cashFromHouseholds(), Scope.DOMESTIC);
        in += credit.apply("+ unclaimed ForeignCoupon", g.getEstateCustody().foreignCoupon(), Scope.INCOME);
        in += credit.apply("+ households CapitalGainsTax", g.getHouseholdBalance().getDomesticCapitalGainsTax(), Scope.DOMESTIC);
        in += credit.apply("+ foreign SecuredCapitalTaxCollected", g.getHouseholdBalance().getForeignCapitalGainsTax(), Scope.FINANCIAL);
        in += credit.apply("+ households DividendTax", g.getHouseholdBalance().getDividendTax(), Scope.DOMESTIC);
        in += credit.apply("+ households LeftWith (from their savings)", g.getHouseholdBalance().getTakenAway(), Scope.DOMESTIC);
        /*
         * THE CARS THE HOUSEHOLDS BOUGHT FROM ABROAD (2026-09-16).
         *
         * The first thing a household has ever imported. The domestic half of
         * the same purchase needs no line here - it is already in some
         * sector's SalesToHouseholds above - but this half crosses the
         * country's edge and is booked against no sector's statement, because
         * Markets.draw() has nobody to book it to when the buyer is not a
         * sector.
         *
         * THE PAIR IS THE ONE `SavedFromAbroad` USES, two lines up, and for
         * the identical reason: households are outside the audited POOLS, so
         * money going from a household to the world moves nothing the pool
         * identity can see and has to be declared on both sides to keep it. Of
         * the two only the debit carries a scope the balance of payments
         * reads, and TRADE is the right one - it is a good, arriving on a
         * ship. See getHouseholdCarImports().
         */
        in += credit.apply("+ households CarImportsFunded",
                g.getHouseholdCarImports(), Scope.DOMESTIC);
        // ...and their fuel (0.7.49): paid out of the households' savings, outside the audited system, to the world.
        // The IMPORTED part only since 0.7.62: what the refiners' shelf sold them is Refining's SalesToHouseholds above,
        // like the domestic half of a car.
        // (PetrolFunded since 0.7.76, batch O1: what they burn is petrol; FuelFunded until then.)
        in += credit.apply("+ households PetrolFunded", g.getHouseholdFuelImports(), Scope.DOMESTIC);
        in += credit.apply("+ households ForeignInterest", g.getHouseholdBalance().getForeignInterest(), Scope.INCOME);
        /*
         * THE OWNERS' MONEY, COMING IN. Shares sold to the city's households
         * are money arriving from outside the audited pools but inside the
         * country - like the shop's takings, and declared the same way; shares
         * sold to the world are a financial inflow with nothing owed on them
         * but a dividend, which is what equity is. See Equity.offer(). The
         * bank's own capital is on the two lines above it; these are the
         * sectors'.
         */
        in += credit.apply("+ equity SubscribedByHouseholds", g.getEquity().getRaisedHomeThisMonth() - g.getEquity().getRaisedHomeThisMonth(Equity.BANK), Scope.DOMESTIC);
        in += credit.apply("+ equity SubscribedAbroad", g.getEquity().getRaisedAbroadThisMonth() - g.getEquity().getRaisedAbroadThisMonth(Equity.BANK), Scope.FINANCIAL);
        /*
         * THE TRADING DESK. Every trade on the exchange is with the bank, so
         * every one is cash into or out of the bank's pool: a household
         * buying is money arriving from outside the pools, the world buying
         * is a financial inflow. See Exchange.
         */
        in += credit.apply("+ desk SharesSoldToHouseholds", g.getExchange().getSoldToHouseholds(), Scope.DOMESTIC);
        in += credit.apply("+ desk SharesSoldAbroad", g.getExchange().getSoldAbroad(), Scope.FINANCIAL);
        // ...and the city's fund selling (0.7.14): a household's money into
        // its pool, or the world's, a financial inflow like the desk's.
        in += credit.apply("+ fund SharesSoldToHouseholds", g.getExchange().getFundSoldToHouseholds(), Scope.DOMESTIC);
        in += credit.apply("+ fund SharesSoldAbroad", g.getExchange().getFundSoldAbroad(), Scope.FINANCIAL);
        /*
         * ...AND THE HOUSEHOLDS' CELLS TRADING SHARES WITH THE WORLD (LF1b),
         * as they trade bonds with it (+ bonds HouseholdsSoldAbroad): the cells
         * and the world are both outside the pools, so a cell selling to the
         * world, or buying from it (its long, its short or the month's
         * leavers), moves no pool and needs no line to foot. But the dollars
         * cross the border all the same, so each is a pair the cash identity
         * cancels and the balance of payments reads: a sale abroad a financial
         * inflow into the cells' savings, a purchase a financial outflow out
         * of them. Until LF1b the financial account held the cells' bonds and
         * left out their shares. See Exchange.getHouseholdsSoldAbroad().
         */
        in += credit.apply("+ shares HouseholdsSoldAbroad", g.getExchange().getHouseholdsSoldAbroad(), Scope.FINANCIAL);
        in += credit.apply("+ shares HouseholdsBoughtAbroad (from their savings)", g.getExchange().getHouseholdsBoughtAbroad(), Scope.DOMESTIC);
        /*
         * THE WORLD'S SHORT (EM2). Two payments it makes that no pool's cash
         * shows, each income from outside, and both owed to the city's holders
         * for shares the world is short of. The dividend on them: the holders
         * were paid on every share they hold, and the company's till was
         * debited for the shares in issue only - "- equity DividendsAbroad"
         * below counts what the world was paid as a holder, the dividend the
         * company paid and the short's together (Equity.payDividend()), so the
         * short's part is declared here, the other way, and the two net to
         * what the company really sent abroad. The lending fee: the world pays
         * the shares' lenders, and the fund's part is cash in a pool (the
         * cells' goes to their savings, outside the pools, and the world is
         * outside: no line for the pools, but a pair for the current account,
         * below - LF1). The trades themselves are the lines above and
         * below they always were: the short sells and covers abroad.
         */
        in += credit.apply("+ equity DividendsPaidByShorts", g.getEquity().getShortPaysThisMonth(), Scope.INCOME);
        in += credit.apply("+ fund LendingFee", g.getExchange().getLendingFeeToFund(), Scope.INCOME);
        // ...and the cells' part, from the world into their savings: both outside the pools, so a pair like ForeignInterest's - INCOME in
        // (the current account's receipt) and DOMESTIC out ("- households LendingFeeBanked") - and the pool identity sees nothing (LF1).
        in += credit.apply("+ households LendingFee", g.getExchange().getLendingFeeToCells(), Scope.INCOME);
        /*
         * The treasury selling reserves. Foreign money out, local money in - the
         * cash arrives in the city's pool from outside it, so it is declared.
         *
         * SCOPE.RESERVE, NOT FINANCIAL, and the difference is the whole of a
         * bug Jerus found by playing. See the Scope enum: this is the financing
         * item that settles the balance of payments, not part of the balance.
         * Tagged FINANCIAL, ForeignAccounts.takeMonth() added it straight back
         * to the stock the sale had just taken it out of, and a player could
         * sell the same reserves every month for ever.
         */
        in += credit.apply("+ treasury SoldReserves",
                g.getForeignAccounts().getSoldThisMonth(), Scope.RESERVE);
        // The first branch settling with the lenders it replaces - see
        // Bank.openBranches(). Signed, because it goes either way.
        in += credit.apply("+ bank FoundingSettlement", g.getBank().getFoundingSettlement(), Scope.VALUATION);
        /*
         * A failed bank's creditors absorbing the shortfall - the line until
         * 0.7.14, when "the creditors" were the central bank's window and the
         * hole arrived here from outside. Nothing absorbs a hole now: the
         * city resolves the bank for its shares and pays it, a pool paying a
         * pool (Game.resolveBank(), Bank.resolveIfFailed()), so this reads
         * nothing in this build - an older save's city included: its month's
         * lines bring the figure back on load (Bank.restoreMonthLines(), the
         * "absorbed" cause on that month's Capital & owners page), but
         * Bank.startMonth() clears it before the next strike. What an older
         * save keeps of it is the lifetime figure (Bank.getResolutionLoss()),
         * which the Bank tab shows only when it is not nothing.
         * It stays, reading nothing, until Jerus says whether it goes (todo.md,
         * found by 0.7.14).
         */
        in += credit.apply("+ bank ResolutionLoss", g.getBank().getResolutionLossThisMonth(), Scope.VALUATION);
        /*
         * ...AND THE OLD OWNERS WIPED OUT AT A RESOLUTION (0.7.14), abroad: the
         * world's shares in the bank pass to the city for nothing, so what the
         * city owed the world on them - at their last price - is gone without
         * a dollar moving. A valuation, as a write-off of the world's bonds is,
         * declared as a pair that moves no pool: the credit is what the balance
         * of payments reads (ForeignAccounts' "forgiven"), the debit keeps the
         * cash identity whole. The households' shares go to the city the same
         * way, but households are inside the country and outside the pools, so
         * their loss is nobody's crossing and has no line.
         */
        in += credit.apply("+ bank OwnersWipedAbroad", g.getOwnersWipedAbroadThisMonth(), Scope.VALUATION);
        /*
         * ...AND A COMPANY WITH NO SHARES IN ISSUE AND A SHORT OPEN (LF1c): the
         * exchange cancels what the short sold with the company (Exchange.
         * cancelShortHeld()), and two claims cross the border without a
         * dollar. The world's own shares in it go for nothing, as a resolution's
         * do: the city owes the world less at the quote - the same pair, the
         * credit for the balance of payments ("forgiven"), the debit keeping the
         * cash identity whole. And the short is closed for nothing, the world
         * keeping what it was paid: what it owed the buyers is gone, a valuation
         * AGAINST the city (valuationOut), the debit for the balance of payments
         * and the credit the other half. Neither moves a pool. Only the wipe moves
         * the position figure (what the world holds here carried its shares, and
         * the short was never on it); the close is a valuation the balance of
         * payments counts against the city and the position never held.
         */
        in += credit.apply("+ desk WorldSharesWiped", g.getExchange().getWorldSharesWiped(), Scope.VALUATION);
        in += credit.apply("+ desk ShortClosedForNothing (no cash)", g.getExchange().getShortClosedForNothing(), Scope.BOOK);
        /*
         * A bankrupt sector's creditors absorbing its overdraft, the same
         * way. The bills were paid with money the sector did not have; the
         * restructure admits it and somebody outside eats it. See
         * EconomyManager.settleInsolvency().
         */
        in += credit.apply("+ sectors OverdraftForgiven", g.getEconomyManager().getOverdraftForgiven(), Scope.VALUATION);

        // What the households paid it: everything earned less the internal
        // transfers and less its interest on reserves, which is declared on
        // its own line below as money the central bank made.
        in += credit.apply("+ bank InterestEarned", g.getBank().getInterestEarned()
                - g.getBank().getInternalInterest() - g.getBank().getPlacementIncome()
                - g.getBank().getCarryInterest(), Scope.DOMESTIC);

        /*
         * DOLLARS BORROWED ABROAD, which is the one kind of city borrowing that
         * crosses this boundary.
         *
         * The city's own bonds do not appear here at all, and should not: the
         * bank buys them, so what the treasury raised goes to bank.lend() at
         * the next settle - carried against the bank's pool until then, see
         * pools() - and the money never leaves the audited pools. Foreign
         * paper is bought by somebody the city has no other relationship
         * with, so the cash really does arrive from outside - and it is a
         * FINANCIAL flow, not a trade one, because nothing was sold to earn it.
         */
        in += credit.apply("+ city ForeignDebtRaised",
                g.getForeignDebtRaisedThisMonth(), Scope.FINANCIAL);

        /*
         * THE CENTRAL BANK, since 0.7.0: every dollar it made this month and
         * paid into a pool. Read off its own counters, which move only in its
         * own methods, so this list and its ledger are one set of figures and
         * the audit is what holds the other end - the bank's pool and the
         * treasury's cash - to them.
         */
        CentralBank cb = g.getCentralBank();
        in += credit.apply("+ centralbank AdvancedToBank", cb.getAdvancedToBank(), Scope.MONEY);
        in += credit.apply("+ bank WholesaleBorrowedAbroad", g.getBank().getForeignWholesaleIn(), Scope.FINANCIAL);
        in += credit.apply("+ centralbank AdvancedToTreasury", cb.getAdvancedToTreasury(), Scope.MONEY);
        in += credit.apply("+ centralbank Remittance", cb.getRemitted(), Scope.MONEY);
        // ...and what it paid the bank for the city's paper it bought, in
        // money made for it: the holdings dial (0.7.1). Since 0.7.15 this is
        // also what it paid the households for theirs, once the bank had none
        // left to sell it: money made all the same, declared here as made and
        // below as paid out to the households (- centralbank BoughtFromHouseholds).
        // And, also since 0.7.15, what it paid the treasury at issue for its
        // add-on, rolling its own maturing paper par for par (Game, THE CENTRAL
        // BANK ROLLS ITS OWN, AT ISSUE; CentralBank.buyAtIssue()): money made
        // into the treasury's pool inside the window, and nothing more to
        // declare - the maturing par it is repaid leaves by "- centralbank
        // PaperRedeemed", as it always has.
        in += credit.apply("+ centralbank BoughtPaper", cb.getBoughtPaper(), Scope.MONEY);
        // ...and what it made to pay for the dollars the vault bought at the
        // strong edge of a band or a peg (XR2; Game.settleTheEdge()): money
        // made, declared here as made and below as paid abroad (- centralbank
        // DollarsBoughtAbroad, RESERVE), so no pool moves and the month's MONEY
        // in less out is still M0's move.
        in += credit.apply("+ centralbank IssuedForDollars", cb.getDollarsBought(), Scope.MONEY);
        in += credit.apply("+ centralbank GoldMinted", cb.getGoldMinted(), Scope.MONEY);
        // ...and, the other way, the D$ the world presented for the gold the
        // mint paid out under Gold at the last reprice, taken back from abroad
        // here (FB14; Game: centralBank.settleGoldRedeemed()) and declared below
        // as retired (- centralbank RetiredForGold, MONEY): no pool moves.
        in += credit.apply("+ centralbank TakenBackForGold", cb.getGoldRedeemed(), Scope.RESERVE);

        double out = 0;
        out += debit.apply("- bank WholesaleRepaidAbroad", g.getBank().getForeignWholesaleOut(), Scope.FINANCIAL);
        out += debit.apply("- bank WholesaleInterestAbroad", g.getBank().getForeignFundingCost(), Scope.INCOME);
        // Payrolls, as each statement charged them.
        for (Sector s : sectors.all()) {
            out += debit.apply("- " + s.key() + " Payroll", s.statement().payroll, Scope.DOMESTIC);
        }
        /*
         * The bank's tellers. Wages leave the audited system whoever pays
         * them; declared separately so the two can be read apart.
         */
        out += debit.apply("- bank Payroll", g.getBank().getPayroll(), Scope.DOMESTIC);
        /*
         * ...and its branches' operating cost (0.7.19): the template's upkeep,
         * inside the bank's upkeep beside its repairs. The repairs reach the
         * builders, a pool; this is bought of Business Services since HL1, as
         * the city's own services' upkeep is ("chk - care Upkeep" below): a pool
         * paying a pool, noted and not declared. Until then it left the audited
         * system to nobody.
         */
        note.accept("chk - bank Operating", g.getBank().getOperatingCost());
        /*
         * Interest paid to SAVERS, since the bank started paying for its
         * deposits, and it goes to three different places.
         *
         *   HOUSEHOLDS leave the audited system, because households have always
         *   been outside it.
         *
         *   THE SECTORS do not: that money moves from the bank's pool to theirs
         *   and cancels, so it is not declared here at all.
         *
         *   THE HOT MONEY leaves the COUNTRY, so it is an income outflow on the
         *   balance of payments, where the wholesale funding the bank raised
         *   abroad also sat until the central bank's window replaced it in
         *   0.7.0. Declared here since 2026-09-07; before that it was folded
         *   into the sectors' share, which paid foreign savers' interest to
         *   domestic businesses and - in any month where no business had a
         *   positive balance - paid it to nobody at all and destroyed it. See
         *   Bank.fundToCover().
         */
        out += debit.apply("- bank DepositInterest (households)", g.getBank().getDepositInterestToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- bank DepositInterest (abroad)", g.getBank().getDepositInterestToForeign(), Scope.INCOME);
        out += debit.apply("- utilities UtilityPayroll", utilities.getUtilityPayroll(), Scope.DOMESTIC);
        out += debit.apply("- care Payroll", care.getPayroll(), Scope.DOMESTIC);
        out += debit.apply("- schools Payroll", schools.getPayroll(), Scope.DOMESTIC);
        // ...and the research posts' (R3): jobs the households are paid for, and the treasury pays the bill as it pays the schools'.
        out += debit.apply("- research Payroll", e.getResearchPayroll(), Scope.DOMESTIC);
        out += debit.apply("- safety Payroll", g.getCrime().getPayroll(), Scope.DOMESTIC);
        /*
         * ...and transit's wages and upkeep (0.7.49, B9), which the treasury
         * pays at the month's end: the wages leave the pools to the households,
         * like the schools' and the police's. Unpaid until then - the crews'
         * wages reached the households and left no pool. The upkeep part of the
         * bill (the infrastructure's and the ports') is bought of Business
         * Services since HL1, a pool paying a pool: noted, as "chk - transit
         * Bill" with the whole bill, and only the wages declared.
         */
        note.accept("chk - transit Bill", e.getTransitBill());
        out += debit.apply("- transit Wages", e.getTransitWages(), Scope.DOMESTIC);
        // Imports: every sector's purchases from the world, as its statement booked them - with the services
        // bought from the world that have no good behind them: the shuttle tankers' freight (0.7.91) and the
        // works' consumables (0.7.112, Sector.buyConsumables()), each in TRADE with the goods.
        for (Sector s : sectors.all()) {
            double ip = s.statement().otherInputs.getOrDefault(LicenceFees.IP_CHARGES, 0.0);
            out += debit.apply("- " + s.key() + " Imports", ip != 0 ? s.statement().imports - ip : s.statement().imports, Scope.TRADE);
            if (ip != 0) out += debit.apply("- " + s.key() + " IP charges", ip, Scope.TRADE);
        }
        // ...and the strategic reserve's crude bought from the world (0.7.85), settled at the strike
        // beside the sectors' month; what it bought of the wells is a pool paying a pool, not listed.
        out += debit.apply("- city ReserveFill", g.getReserve().getSettledImports(), Scope.TRADE);
        // ...and the utility's fuel (PW1; Game.buyPowerFuel()): the coal it bought from the world and the plants' variable
        // upkeep, a service bought abroad like the works' consumables, each in TRADE with the goods; the coal it bought of the
        // mines is a pool paying a pool (the treasury to Coal Mining's till), not listed.
        out += debit.apply("- utilities FuelImports", utilities.getFuelImported(), Scope.TRADE);
        out += debit.apply("- utilities PlantUpkeep", utilities.getUpkeepPaid(), Scope.TRADE);
        // ...and the haul of the plants' fuel (PFR1): the utility's freight, billed by Freight.haul() on its fuel row, a pool paying a pool (the
        // treasury, through the utility's income, to Freight's till, banked at the strike): noted, not summed, as the coal bought of the mines is not listed.
        note.accept("chk - utilities Freight", utilities.getFuelFreight() - utilities.getFuelFreightAbroad());
        // ...but the plants' legs past the city's trucks (REV-PFR1 P2), hired from outside carriers, are a service bought abroad like the upkeep: TRADE.
        out += debit.apply("- utilities OutsideHaulage", utilities.getFuelFreightAbroad(), Scope.TRADE);
        // ...and the licences the city's own patented works paid abroad (R2c-P), at the strike: TRADE, so ForeignAccounts takes it the same month.
        if (g.getPublicIpPaid() != 0) out += debit.apply("- city IP charges", g.getPublicIpPaid(), Scope.TRADE);
        /*
         * ...and the steel in the households' scrapped cars, bought by the
         * Scrap Yards (0.7.123, batch I4; OldMetal): paid into their savings
         * as the yards bought, and out of the yards' cash at the strike that
         * banks it - the households' part of the yards' input line, billed by
         * Trade.HOUSEHOLDS, out of the pools like a wage. What the yards
         * bought of a sector's old steel is a pool paying a pool (below).
         */
        out += debit.apply("- sectors OldMetalToHouseholds", oldMetalBoughtOfHouseholds(sectors), Scope.DOMESTIC);
        // HL2 (call 1): ...and the credit notes for the sales nobody paid, which the strike just took off the sellers' revenue: the
        // till gives back to the households' side what their savings never paid (householdsInTransit() carried it until now).
        out += debit.apply("- sectors SalesUnpaid", unpaidSalesStruck(sectors), Scope.DOMESTIC);
        // ...and the city's (REV-HL2): the clinic's and the schools' fees, the fares and the fuel duty it banked at its strike that no
        // household could fund, given back out of its cash at the settlement (Game.routeUnpaid()), in the window, so nothing carries it.
        out += debit.apply("- treasury FeesUnpaid", g.getFeesUnpaidToCity(), Scope.DOMESTIC);
        // Lending to a family crosses the city's edge; lending to a sector or
        // to the treasury no longer does - see the pools above.
        out += debit.apply("- bank LentToHouseholds", g.getBank().getLentToHouseholds(), Scope.DOMESTIC);
        /*
         * HO1: WHAT A FORCED SALE LEAVES THE SELLER, after the claims on the proceeds: to an estate's heirs, to a defaulted cell and to one
         * that sold a spare home (into their savings), and what an outbound owner's leaves the city. The claims themselves are pool to pool, except the interest: the bank
         * books it through takeHomeMortgage() as it books a card's, so InterestEarned above counts it as the households' payment, and it was paid
         * out of the proceeds: taken back here, on both identities (the households' too: it is in neither's payment).
         */
        HomeMarket homeMarket = g.getSectors().realEstate().homeMarket();
        out += debit.apply("- households HomeSaleProceeds", homeMarket.flow(HomeMarket.NET_HEIRS) + homeMarket.flow(HomeMarket.NET_DEFAULTED) + homeMarket.flow(HomeMarket.NET_SPARE)
                + homeMarket.flow(HomeMarket.NET_TRADE), Scope.DOMESTIC);
        out += debit.apply("- households HomeProceedsLeft", homeMarket.leftTheCity(), Scope.FINANCIAL);
        out += debit.apply("- bank HomeSaleInterest (paid out of the proceeds)", homeMarket.flow(HomeMarket.CLAIM_INTEREST), Scope.DOMESTIC);
        /*
         * WHAT THE HOUSEHOLDS WERE PAID FOR AND ON THE CITY'S PAPER (0.7.1).
         * Every one of these leaves the pools for a household: the desk
         * buying their paper (the waterfall, the spread gone, a household
         * leaving the city), the coupon and the principal on their share, and
         * their share of a bond bought back between the presses, declared the
         * month after the button was pressed. See Game's THE HOLDERS ARE PAID.
         */
        out += debit.apply("- desk PaperBoughtFromHouseholds", g.getBank().getPaperBoughtFromHouseholds(), Scope.DOMESTIC);
        /*
         * ...AND THE CENTRAL BANK BUYING THEIR TERM PAPER (0.7.15), once the
         * bank has none left to sell it: money it made for them, declared made
         * with the rest of its purchases (+ centralbank BoughtPaper, MONEY) and
         * leaving here for their savings, as the desk's purchase does - so the
         * month's money made is still M0's change to the cent, and no pool
         * moves. See Game.buyPaperFromHouseholds().
         */
        out += debit.apply("- centralbank BoughtFromHouseholds", g.getCentralBank().getBoughtFromHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- city CouponsToHouseholds", g.getCouponsToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- city PrincipalToHouseholds", g.getPrincipalToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- city BuybackToHouseholds", g.getBuybackToHouseholds(), Scope.DOMESTIC);
        /*
         * THE BUSINESSES HOLD THE CITY'S PAPER TOO (CD2, slice 4, D33), and
         * have no line here, on purpose. A sector's till is a pool, like the
         * bank and the treasury: what the businesses pay at the settle leaves
         * their pool for the bank's (the bank's settle shrinks by it), the
         * coupon, the principal and a buyback's price arrive in their pools
         * from the treasury's, what the desk pays them for paper they sell is
         * the bank's pool paying theirs - and the central bank's purchase from
         * them arrives in "+ centralbank BoughtPaper" with its other money
         * made. A pool paying a pool cancels, as a bond changing hands between
         * two companies does (the businesses' bonds, above); what would show
         * is a leak, as a residual, which is the audit doing its work.
         * Game.getFirmsBoughtPaper(), getCouponsToFirms() and
         * getPrincipalToFirms() are the month's figures for the harness and
         * the playtest; HoldersCheck asserts the audit closes on each.
         */
        /*
         * THE WORLD HOLDS THE CITY'S PAPER TOO (CD2, slice 5, D7), and unlike a
         * till it is outside the pools AND outside the city, so every crossing
         * is declared, and the currency sees them as it sees the businesses'
         * bonds held abroad: the coupon is income paid abroad, the principal
         * (and a bond bought back) goes home as a financial outflow, and what
         * the desk pays it for the paper it sells with the hot money is one
         * too. What it pays at the settle is the inflow (credited above:
         * '+ world PaperBoughtByWorld'). The discount it earns is inside the
         * principal, a simplification: paying a bond back at face for a price
         * under it lands whole on the financial account, not part on income.
         */
        out += debit.apply("- city CouponsToWorld", g.getCouponsToWorld(), Scope.INCOME);
        out += debit.apply("- city PrincipalToWorld", g.getPrincipalToWorld(), Scope.FINANCIAL);
        out += debit.apply("- desk PaperBoughtFromWorld", g.getPaperBoughtFromWorld(), Scope.FINANCIAL);
        // ...and the central bank buying from it, in money made for it (+ centralbank BoughtPaper, MONEY) that goes abroad.
        out += debit.apply("- centralbank BoughtFromWorld", g.getCentralBank().getBoughtFromWorld(), Scope.FINANCIAL);
        /*
         * ...AND OUT FOR THE BONDS (0.7.12): the pools paying the households
         * for bonds they sold the bank and the companies, and their coupons
         * and principal; paying the world for bonds it sold them, a financial
         * outflow, its coupons - income paid abroad, which the currency
         * feels - and its principal. The pairs' other legs, and the world's
         * write-off's. See the credits.
         */
        out += debit.apply("- bonds SoldByHouseholds", bm.getHouseholdsSold(), Scope.DOMESTIC);
        out += debit.apply("- bonds CouponsToHouseholds", bm.getCouponsToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- bonds PrincipalToHouseholds", bm.getPrincipalToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- bonds SoldAbroad", bm.getWorldSold(), Scope.FINANCIAL);
        out += debit.apply("- bonds CouponsAbroad", bm.getCouponsAbroad(), Scope.INCOME);
        out += debit.apply("- bonds PrincipalAbroad", bm.getPrincipalAbroad(), Scope.FINANCIAL);
        out += debit.apply("- bonds HouseholdsSoldAbroad (into their savings)", bm.getHouseholdsSoldAbroad(), Scope.DOMESTIC);
        out += debit.apply("- bonds HouseholdsBoughtAbroad", bm.getHouseholdsBoughtAbroad(), Scope.FINANCIAL);
        // BOOK, not DOMESTIC (HL1, 2026-11-11): no household is paid, so the households' identity must not read it as one's.
        out += debit.apply("- bonds WrittenOffAbroad (no cash)", bm.getWorldWrittenOff(), Scope.BOOK);
        // ...and the bank's packages held abroad (LP1): the interest and principal passed to their holders, and the losses they bore (no cash).
        ForeignAccounts packagesPaidAbroad = g.getForeignAccounts();
        out += debit.apply("- bank PackageInterestAbroad", packagesPaidAbroad.getPackageInterest(), Scope.INCOME);
        out += debit.apply("- bank PackagePrincipalAbroad", packagesPaidAbroad.getPackagePrincipal(), Scope.FINANCIAL);
        out += debit.apply("- bank PackageLossesAbroad (no cash)", packagesPaidAbroad.getPackageLosses(), Scope.BOOK);
        /*
         * WHAT THE BANK PAYS FOR MONEY IT DID NOT HAVE, since 2026-09-07.
         *
         * A negative cash position IS borrowing, and the part of it the city's
         * own deposits do not cover was funded abroad until 0.7.0 - declared
         * as foreign income paid, and from 2026-09-07 split by whose money it
         * was, because at a book of $156B that one line was $592,109 a month
         * against $234,348 of exports and ran the currency to its ceiling.
         *
         * IT IS THE CENTRAL BANK'S WINDOW NOW, so the coupon goes to the
         * central bank and is money destroyed; the advance itself moves the
         * bank's pool (see pools()) and is declared with the central bank's
         * other lines above. Read off the central bank's counter, which Game
         * books from the bank's own figure in the same breath.
         */
        // Uncollected accrued interest is a receivable/payable, not destroyed money.
        out += debit.apply("- centralbank WindowInterest",
                cb.getWindowInterestCollected(), Scope.MONEY);
        // ...and the mirror: what its reserves earned at the central bank, at
        // the policy rate, in money made to pay it. See Bank.placementIncome.
        // Placed abroad at the world's rate, and declared as foreign income,
        // until 0.7.0.
        in += credit.apply("+ centralbank InterestOnReserves",
                cb.getInterestOnReserves(), Scope.MONEY);

        /*
         * ...AND WHAT IT COSTS TO OWE THEM.
         *
         * The coupon is INCOME - a payment to a foreign factor of production,
         * which is what the current account's income line is for - and the
         * principal is FINANCIAL, because repaying a debt is not consumption of
         * anything. That distinction is not decoration: interest is part of the
         * current account and therefore drives the exchange rate, while
         * principal is not and does not. Getting them the same way round would
         * make a city that merely rolls its debt over look like one running a
         * permanent deficit.
         *
         * The REVALUATION is deliberately absent. See
         * ForeignAccounts.takeForeignDebt(): a currency move makes the debt
         * dearer without a cent changing hands, so putting it here would break
         * the identity this whole class exists to prove.
         */
        out += debit.apply("- city ForeignInterestPaid",
                g.getForeignInterestPaidThisMonth(), Scope.INCOME);
        out += debit.apply("- city ForeignPrincipalRepaid",
                g.getForeignPrincipalRepaidThisMonth(), Scope.FINANCIAL);
        // ...and a dollar bond bought back between the presses (0.7.1): the
        // price leaves the country, a financial outflow like the principal.
        // It used to leave the treasury for nowhere.
        out += debit.apply("- city BuybackAbroad", g.getBuybackAbroad(), Scope.FINANCIAL);
        // ...and buying them, which is local money leaving to pay for foreign.
        // RESERVE for the same reason: it built nothing, because takeMonth()
        // took it off the stock again the moment the month closed.
        out += debit.apply("- bank HotMoneyOut",
                g.getBank().getHotMoneyOut(), Scope.FINANCIAL);

        /*
         * ...and the carry trade going out. The bank hands over local currency
         * and the borrower sells it for dollars, so the money genuinely leaves.
         * This is the door the surplus has never had.
         */
        out += debit.apply("- bank CarryLent",
                g.getBank().getCarryLent(), Scope.FINANCIAL);
        out += debit.apply("- sectors InvestedAbroad", g.getOutwardInvestment().getInvestedAbroadThisMonth(), Scope.FINANCIAL);
        out += debit.apply("- sectors ForeignInterestReinvested", g.getOutwardInvestment().getInterestThisMonth(), Scope.FINANCIAL);
        // ...and the world's supplier credit repaid (0.7.44). See the credit's note.
        for (Sector s : sectors.all()) {
            SupplierCredit trade = s.supplierCredit();
            if (trade == null) continue;
            out += debit.apply("- " + s.key() + " SupplierCreditRepaidAbroad", trade.repaidTo(Trade.WORLD), Scope.FINANCIAL);
        }
        // The households' three, the other way round. See the credits.
        out += debit.apply("- households InvestedAbroad", g.getHouseholdBalance().getSentAbroad(), Scope.FINANCIAL);
        // ...and migration's two (HL1, 2026-11-11): the newcomers' buffer into their savings, the leavers' savings abroad. See the credits.
        out += debit.apply("- households ArrivedWith (into their savings)", g.getHouseholdBalance().getArrivedWith(), Scope.DOMESTIC);
        out += debit.apply("- households LeftWith", g.getHouseholdBalance().getTakenAway(), Scope.FINANCIAL);
        // ...and the cars they bought from the world. See the credit's note.
        out += debit.apply("- households CarImports",
                g.getHouseholdCarImports(), Scope.TRADE);
        // ...and the fuel they burned getting to work (0.7.49) that the world sold them (0.7.62). See the credit's note.
        // (PetrolImports since 0.7.76; FuelImports until then.)
        out += debit.apply("- households PetrolImports", g.getHouseholdFuelImports(), Scope.TRADE);
        out += debit.apply("- households BroughtHomeSaved", g.getHouseholdBalance().getBroughtHome(), Scope.DOMESTIC);
        /*
         * THE COUPON IS BANKED AT HOME NOW, AND STILL NEEDS ITS OTHER LEG
         * (2026-09-17). It used to be reinvested abroad; it is paid home - see
         * HouseholdBalance.investAbroad() - and the first attempt at this
         * DELETED the debit, on the reasoning that the money no longer leaves.
         * Thirteen harnesses went red, five of them on the conservation
         * identity itself.
         *
         * WHY THAT WAS WRONG, and it is the thing to remember about this file:
         * HOUSEHOLD SAVINGS ARE NOT ONE OF THE AUDITED POOLS. Money moving
         * from abroad into a household's bank balance moves nothing the pool
         * identity can see, so it has to be declared on BOTH sides or the
         * credit stands alone and the audit reports money appearing. Every
         * household foreign flow above is a pair for exactly this reason.
         *
         * WHAT CHANGED IS THE SCOPE, not the existence. The balance of payments
         * reads one side of each pair: the credit is INCOME, because a coupon
         * earned abroad is a current-account receipt either way. The debit used
         * to be FINANCIAL - money earned abroad and left there is an outward
         * investment - and is DOMESTIC now, which is the same treatment
         * "- households BroughtHomeSaved" gets two lines up, and for the same
         * reason: the money is at home.
         *
         * The SECTORS' coupon is not paid home, though it is a line of their
         * profit since HD1 (2026-10-29): it is earned abroad and kept there
         * (HD2, 2026-10-30), so it is a pair, FINANCIAL against INCOME, and no cash
         * in any pool: "+ sectors ForeignInterest" above and "- sectors
         * ForeignInterestReinvested" in the debits, the same size. The profit tax and the
         * dividend struck on it move a sector's till (audited) to the city and the
         * owners like any other.
         */
        out += debit.apply("- households ForeignInterestBanked",
                g.getHouseholdBalance().getForeignInterest(), Scope.DOMESTIC);
        out += debit.apply("- households LendingFeeBanked", g.getExchange().getLendingFeeToCells(), Scope.DOMESTIC);
        /*
         * ...AND GOING OUT. A dividend to a household leaves the pools the
         * way a wage does; a dividend to a shareholder abroad is income paid
         * to the world, like the coupon on a foreign bond, and lands on the
         * income account where the currency can feel it. Both companies'
         * kinds - the sectors' and the bank's - because both tills are pools.
         */
        out += debit.apply("- equity DividendsToHouseholds", g.getEquity().getDividendHomeThisMonth(), Scope.DOMESTIC);
        out += debit.apply("- equity DividendsAbroad", g.getEquity().getDividendAbroadThisMonth(), Scope.INCOME);
        // ...and the desk buying: from a household, cash out of the pools;
        // from the world (an emigrant on the way out included), a financial
        // outflow. A company's tender pays its holders the same two ways; the
        // desk's own tendered shares are a pool paying a pool.
        out += debit.apply("- desk SharesBoughtFromHouseholds", g.getExchange().getBoughtFromHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- desk SharesBoughtFromAbroad", g.getExchange().getBoughtFromAbroad(), Scope.FINANCIAL);
        // ...and the city's fund buying (0.7.14), the same two ways.
        out += debit.apply("- fund SharesBoughtFromHouseholds", g.getExchange().getFundBoughtFromHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- fund SharesBoughtFromAbroad", g.getExchange().getFundBoughtAbroad(), Scope.FINANCIAL);
        // ...and the cells' trades with the world (LF1b), the other halves of the pair above.
        out += debit.apply("- shares HouseholdsSoldAbroad (into their savings)", g.getExchange().getHouseholdsSoldAbroad(), Scope.DOMESTIC);
        out += debit.apply("- shares HouseholdsBoughtAbroad", g.getExchange().getHouseholdsBoughtAbroad(), Scope.FINANCIAL);
        // ...and the world's shares wiped out at a resolution (0.7.14): the
        // other half of the pair above, no cash.
        out += debit.apply("- bank OwnersWipedAbroad (no cash)", g.getOwnersWipedAbroadThisMonth(), Scope.BOOK);
        // ...and a short company's wipe and close for nothing (LF1c), the other halves of the two lines above: no cash.
        out += debit.apply("- desk WorldSharesWiped (no cash)", g.getExchange().getWorldSharesWiped(), Scope.BOOK);
        out += debit.apply("- desk ShortClosedForNothing", g.getExchange().getShortClosedForNothing(), Scope.VALUATION);
        out += debit.apply("- equity BuybackToHouseholds", g.getExchange().getBuybackToHouseholds(), Scope.DOMESTIC);
        out += debit.apply("- equity BuybackAbroad", g.getExchange().getBuybackAbroad(), Scope.FINANCIAL);
        out += debit.apply("- treasury BoughtReserves",
                g.getForeignAccounts().getBoughtThisMonth(), Scope.RESERVE);
        // ...and the central bank's, in the money it made for the vault's dollars
        // (XR2, the other leg of "+ centralbank IssuedForDollars"): a reserve
        // transaction, the financing item, as the treasury's purchase is.
        out += debit.apply("- centralbank DollarsBoughtAbroad",
                g.getCentralBank().getDollarsBought(), Scope.RESERVE);
        // What the city pays the outside world: pensions, and the upkeep of its
        // own services.
        //
        // The schools' tuition subsidy WAS a line here, described as "paid to
        // households". It is not paid to anybody: households are billed tuition
        // net of it and credited nothing, so the debit was the treasury losing
        // money to no counterparty. This audit could not catch it - households
        // are outside the pool, so an outflow to a household and an outflow to
        // nowhere look identical from in here - and it balanced only because
        // Education.getGrossCost() was charging the same phantom on the other
        // side. Both are gone. See Education.getGrossCost() for the whole of it.
        out += debit.apply(PENSIONS_PAID, e.getPensionsPaid(), Scope.DOMESTIC);
        // ...EI to the out of work, grants and loans to the students.
        out += debit.apply("- e EiBenefits", e.getEiBenefits(), Scope.DOMESTIC);
        out += debit.apply("- e StudentGrants", e.getStudentGrants(), Scope.DOMESTIC);
        // ...and the food vouchers (0.7.43): the treasury paid them after the
        // month's sale, into the households' savings at the till - out of the
        // pools like EI. See HouseholdBalance.allocateGroceries().
        out += debit.apply("- treasury FoodAssistance", e.getFoodAssistance(), Scope.DOMESTIC);
        out += debit.apply("- treasury StudentLoansLent", g.getStudentLoansLent(), Scope.DOMESTIC);
        // The services' upkeep (HL1): bought of Business Services, which holds it in transit until its next strike (pools()). A pool paying a
        // pool, noted: it was a DOMESTIC debit, to a household that was never paid, before.
        note.accept("chk - care Upkeep", care.getUpkeep());
        note.accept("chk - schools Upkeep", schools.getUpkeep());
        // ...and the research laboratories' other costs (R3), bought as the schools' upkeep is.
        note.accept("chk - research Costs", e.getResearchCosts());
        note.accept("chk - safety Upkeep", g.getCrime().getUpkeep());
        // What thieves took from the tills, to the offenders' households -
        // out of the pools like a wage. What they took from households never
        // entered them. See Crime.
        out += debit.apply("- crime StolenFromBusinesses", g.getCrime().getStolenFromBusinesses(), Scope.DOMESTIC);

        // ...and what went back to the central bank this month, which it
        // destroyed. See the credits.
        out += debit.apply("- centralbank RepaidByBank", cb.getRepaidByBank(), Scope.MONEY);
        out += debit.apply("- centralbank RepaidByTreasury", cb.getRepaidByTreasury(), Scope.MONEY);
        out += debit.apply("- centralbank AdvancesInterest", cb.getAdvancesInterest(), Scope.MONEY);
        // The holdings (0.7.1): paper it sold the bank, the coupons and
        // principal the treasury paid it on its share, and its share of a
        // buyback, settled this month - all destroyed.
        out += debit.apply("- centralbank SoldPaper", cb.getSoldPaper(), Scope.MONEY);
        out += debit.apply("- centralbank PaperCoupons", cb.getPaperCoupons(), Scope.MONEY);
        out += debit.apply("- centralbank PaperRedeemed", cb.getPaperRedeemed(), Scope.MONEY);
        out += debit.apply("- centralbank BoughtBack", cb.getBoughtBack(), Scope.MONEY);
        // ...and the D$ the gold the mint paid out took back, destroyed (FB14; "+ centralbank TakenBackForGold" is the other leg).
        out += debit.apply("- centralbank RetiredForGold", cb.getGoldRedeemed(), Scope.MONEY);

        // Suspect internal pairs, for the detail only. A flow that should
        // cancel and does not is where a residual lives.
        note.accept("chk profit tax collected (city)", e.getBusinessTax() + e.getIndustrialTax());
        note.accept("chk VAT collected (city)", e.getSalesTax());
        note.accept("chk property tax collected", e.getTotalPropertyTax());
        double localSales = 0, localPurchases = 0, bills = 0;
        for (Sector s : sectors.all()) {
            localSales += s.statement().localSales - s.statement().salesToHouseholds
                    + s.statement().otherParts.getOrDefault(Sector.HOUSEHOLD_SERVICES, 0.0)
                    // RES4: the bays let are otherRevenue inside salesToHouseholds, as the household services are.
                    + s.statement().otherParts.getOrDefault(Sector.PARKING_LET, 0.0);
            localPurchases += s.statement().localPurchases;
            bills += s.statement().electricity + s.statement().water;
        }
        note.accept("chk sectors sold to sectors", localSales);
        note.accept("chk sectors bought from sectors", localPurchases);
        note.accept("chk utility revenue", utilities.getUtilityRevenue());
        // PW8: the utility's revenue is the sectors' bills and the households' power for their homes (HomePower).
        note.accept("chk sector utility bills", bills + g.getHouseholdBalance().getLastPowerPaid());
        /*
         * ...AND THE POWER THE WORKS SELL THE GRID (0.7.112, batch I2; spec-
         * materials 2.8): what the sectors' statements booked as sold, and what
         * the city's utility paid for it - the treasury's pool to the sectors',
         * in the month's window, as their power bills go the other way. ★ A
         * pair noted here, not declared: listed as a flow in and a flow out it
         * would cancel in the identity whatever each side booked, and a works
         * paid more than the utility gave would be money from nowhere that the
         * residual no longer saw. Noted, each read off its own book, a
         * mismatch is the residual's. Nothing while no works that makes power
         * stands (since 0.7.123 three can: the Coke Ovens, the Blast Furnace
         * and the Oxygen Steel Shop).
         */
        double powerSold = 0;
        for (Sector s : sectors.all()) powerSold += s.statement().powerSold;
        note.accept("chk + sectors PowerSold", powerSold);
        note.accept("chk - utilities PowerBought", utilities.getPowerBought());
        /*
         * ...AND THE OLD STEEL (0.7.123, batch I4; OldMetal): what the Scrap
         * Yards' statements booked as bought (their OldMetal.LINE inputs), what
         * the households sold them - the one part that left the pools, declared
         * above as "- sectors OldMetalToHouseholds" - and what the sectors'
         * statements booked as sold (OldMetal.SOLD in their other revenue): a
         * pool paying a pool in the strike's window, noted, not declared, as the
         * power is. Bought = the households' + the sectors' to the cent; a
         * mismatch is the residual's.
         */
        double oldMetalBought = 0, oldMetalSold = 0;
        for (Sector s : sectors.all()) {
            Double b = s.statement().otherInputs.get(OldMetal.LINE);
            if (b != null) oldMetalBought += b;
            Double v = s.statement().otherParts.get(OldMetal.SOLD);
            if (v != null) oldMetalSold += v;
        }
        note.accept("chk + households OldMetalSold", oldMetalBoughtOfHouseholds(sectors));
        note.accept("chk + sectors OldMetalSold", oldMetalSold);
        note.accept("chk - sectors OldMetalBought", oldMetalBought);
        note.accept("chk construction revenue banked", sectors.construction().statement().revenue);
        note.accept("chk land sold to sectors", g.getLandManager().getLandSalesThisMonth());

        double[] poolsAfter = pools(g);
        double after = 0;
        for (double p : poolsAfter) after += p;
        if (poolsBefore != null) {
            for (int i = 0; i < POOL_NAMES.length; i++) {
                note.accept("pool " + POOL_NAMES[i] + " moved", poolsAfter[i] - poolsBefore[i]);
            }
        }
        double residual = (after - before) - (in - out);
        return new Result(g.getMonth(), before, after, in, out, residual, detail.toString(), foreign,
                poolsBefore, poolsAfter, figures, household[0], household[1]);
    }

    /** What the Scrap Yards' struck statements bought of the households' old steel (0.7.123; OldMetal): their input billed by Trade.HOUSEHOLDS, which nothing else is. */
    static double oldMetalBoughtOfHouseholds(Sectors sectors) {
        double t = 0;
        for (Sector s : sectors.all()) {
            Double v = s.statement().purchasesBySupplier.get(Trade.HOUSEHOLDS);
            if (v != null) t += v;
        }
        return t;
    }

    /** The sales nobody paid that the sellers' struck statements took off their revenue (HL2; Sector.UNPAID_SALES, a negative part), as a positive amount. */
    static double unpaidSalesStruck(Sectors sectors) {
        double t = 0;
        for (Sector s : sectors.all()) t -= s.statement().otherParts.getOrDefault(Sector.UNPAID_SALES, 0.0);
        return t;
    }

    /** ...and those booked on the sellers' pending ledgers that no strike has taken yet (HL2): in their tills, never in the savings. */
    static double unpaidSalesInTransit(Sectors sectors) {
        double t = 0;
        for (Sector s : sectors.all()) t += s.pending().unpaidSales;
        return t;
    }

    /** What the yards have bought of the households and paid into their savings (HouseholdBalance.creditScrappedCars()) that their books have not struck yet: in the savings, not yet out of the pools. */
    static double oldMetalInTransit(Sectors sectors) {
        double t = 0;
        for (Sector s : sectors.all()) t += s.pending().purchasesBySupplier.getOrDefault(Trade.HOUSEHOLDS, 0.0);
        return t;
    }
}
