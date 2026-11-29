package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * What falls due next month, refinanced: the treasury's rollover setting and the ledger of the surplus it has netted (0.7.13).
 *
 * WHY. Until 0.7.13 every piece of the city's paper was paid off out of the
 * treasury's cash the month it fell due, and a treasury that could not meet
 * one went to the central bank's advances for it - a term bond's whole face
 * in a month. Jerus: "you should have an option, where it defualt toggles
 * on, so basically the game checks whats going to mature next month, and
 * issues what the treasury is lacking ... you can modify the toggle, so its
 * either manual, aka you do it yourself, or that it defualts to same
 * structure, or that it defualts to 12 month tbill. this doesnt take care of
 * the treasury short of cash, thats the central bank thing, this only takes
 * care of upcoming maturities."
 *
 * THE RULE, EACH MONTH (Game, ROLLING WHAT FALLS DUE, between two presses):
 *
 *   1. WHAT FALLS DUE: the principal every piece of the city's own paper
 *      repays in the month about to run (Debt.principalDueNextMonth()), at
 *      home and abroad, piece by piece.
 *   2. THE NETTING, Jerus's "net of last year's surplus": the operating surplus
 *      the city ran over the last NETTING_MONTHS (NationalAccounts
 *      .getBalance(), a month at a time, as HistorySave keeps it, less the
 *      exchange gain on the foreign debt, which is no cash: CD7,
 *      Game.surplusOverLastYear(); and since ASH3 with the city's capital
 *      spending added back, what it built being capital and not a deficit
 *      the rollover should refuse to net, Game.operatingSurplusOverLastYear())
 *      less what
 *      earlier rollovers netted in the same months - never below nothing,
 *      never more than the treasury holds, never more than falls due. That is
 *      S (netting()). An operating deficit year nets nothing. What each rollover netted
 *      is kept here (the ledger), so two months in a row cannot net the same
 *      surplus twice - and since 0.7.14 what the city's fund took of the
 *      year's surplus (noteFundTook()), which goes first: through the year
 *      the rollover also leaves the dial's share of the year so far alone
 *      (Game.fundReservation(), nothing at a dial of 0).
 *   3. THE ISSUE: what falls due less S, each piece its share pro rata,
 *      sized so the cash it brings covers that share - what the treasury is
 *      lacking. Since 0.7.15, what the central bank holds of it and rolls
 *      itself is not the treasury's to raise: it takes that par of the new
 *      paper at issue, on top (Game, THE CENTRAL BANK ROLLS ITS OWN, AT
 *      ISSUE), so the issue is sized for the market's part less S. S is
 *      still struck on all of what falls due, and (Jerus: "Surplus pays
 *      everyone") it pays the market's part first and then the central
 *      bank's par, which then rolls only what S left of it.
 *      SAME_STRUCTURE rolls each piece into its own instrument, term
 *      and currency (Jerus: "dollars into dollars"; with the window abroad
 *      shut, dollar paper rolls at home, and the log says so);
 *      TWELVE_MONTH_BILL rolls every piece into a local note of BILL_MONTHS.
 *      Pieces rolling into the same paper are one issue, and an issue under
 *      Game.minimumIssueSize() is not arranged: its share is paid out of cash.
 *   4. THE CAP AND A SHORT SALE (CD2, D28 and D29): each issue is an auction
 *      at the rollover's own cap (getCap()), fair plus a point unless the
 *      player moved it. Capped and short, it sells what was bid; the maturity
 *      is a promise and is paid in full all the same - the treasury's cash
 *      pays it, and past the cash the central bank's advances, as every
 *      promise is paid (TreasuryLine.PRINCIPAL) - and the inbox names what the
 *      advances paid. Filled, it pays the tail instead, and the inbox names
 *      the tail when it passes the default cap (Auction.MAX_TAIL).
 *
 * WHAT ROLLING FOR CASH DOES. Paper sells under its face - a note by its
 * discount, a bond by its coupon (since CD2 the clearing yield rounded down
 * to an eighth, so a new line sells just under 100; until then a term loan's
 * redemption premium, its coupon a third of its yield), any issue by the
 * fixed fee (and until CD2 the underwriting spread, Game.costOfIssuance()) -
 * so the face whose cash covers the maturity is more than the face falling
 * due. Rolling for cash capitalises the interest of the paper it replaces
 * into the new principal, at every roll, at whatever rate the city then
 * pays. Nothing in the model caps what a city may sell of its own paper at
 * home - the rate rises with the debt to its ceiling and the bank buys the
 * rest (0.7.13's notes) - so in a city that runs deficits the principal
 * compounds. Measured on a Lean founding (8 seeds, 4,005 months; 0.7.13's
 * notes, round 2): in seed 0, a city in deficit, every twenty-year loan
 * rolled into one of 1.7 to 2.9 times its face, the city's rate climbing to
 * its ceiling (a twenty-year yield of up to 26.8%), and the city owed $476.6
 * trillion of its own paper by month 3,948 - $760.6 trillion of face issued
 * for $284.1 trillion of cash. The central bank advanced $652.6 trillion
 * for the coupons, 3,633 months with its advances at their ceiling (a
 * coupon is a promise, paid past it), and the city ended at
 * 2,423 people (145,800 by hand). The other seven seeds rolled $1.68 billion
 * of face for $1.26 billion, and repaid all of it. Jerus chose this sizing
 * over rolling face for face (round 1), knowing it.
 *
 * WHAT IT IS NOT. It does not cover a treasury short of cash for its
 * spending - the central bank's advances do that, unchanged - and it only
 * refinances what falls due. The proceeds sit in the treasury for a month
 * before the maturity pays them out, which is what pre-funding a redemption
 * costs, and it is a real practice: Canada's Department of Finance holds
 * liquidity for at least one month of net projected cash flows, including
 * its debt refinancing needs (Debt Management Report 2017-18, Part 1).
 *
 * @author Jerus
 */
public final class Rollover {

    /** The three settings, saved by name. */
    public enum Mode {
        /** Nothing automatic: every maturity is paid out of cash, as before 0.7.13. */
        MANUAL,
        /** Each piece rolls into its own instrument, term and currency - dollar paper at home while the window abroad is shut. The default for a new game. */
        SAME_STRUCTURE,
        /** Every piece rolls into a local bill of BILL_MONTHS. */
        TWELVE_MONTH_BILL
    }

    /** How far back the surplus that nets a maturity is read, in months: Jerus's "net of last year's surplus" - a year. */
    public static final int NETTING_MONTHS = 12;

    /** The bill TWELVE_MONTH_BILL rolls into, in months: twelve, the longest bill the treasury sells (bills run 1 to 12 months, Auction.BILL_MONTHS). */
    public static final int BILL_MONTHS = 12;

    /**
     * One issue the rollover makes: the instrument by the quote functions'
     * names ("Note", "Serial", "Term": the bill, the amortizing bond and the
     * bond since CD2; "Float" and "Linked": the floating-rate note and the
     * inflation-linked bond since CD5), its term in their units (months for a bill, years for
     * the rest), whether it is sold abroad - and in which of the eight moneys (CD8; "USD" for the dollar
     * paper of before, null at home) - the
     * cash it must bring in local money, the face its quote gives for that
     * cash as the books stand (in local money at the day's rate, for dollar
     * paper), how many pieces falling due roll into it, and how many of those
     * were dollar paper rolled at home because the window abroad was shut.
     */
    public record Issue(String type, int term, boolean foreign, String money, double cash, double face,
                        int pieces, int atHomeForDollars) {

        /** The paper, in words: "a 20-year bond in dollars", "a 20-year bond in euros", "a 12-month bill". */
        public String paper() {
            String what = switch (type) {
                case "Note"   -> term + "-month bill";
                case "Serial" -> term + "-year amortizing bond";
                case "Float"  -> term + "-year floating-rate note";
                case "Linked" -> term + "-year inflation-linked bond";
                default       -> term + "-year bond";
            };
            int k = ForeignAccounts.moneyIndex(money);
            return "a " + what + (foreign ? " in " + (k <= 0 ? "dollars" : ForeignAccounts.MONEY_PLURAL[k]) : "");
        }

        /** Why it is this paper, in words. */
        public String why(Mode mode) {
            if (mode == Mode.TWELVE_MONTH_BILL) return "every piece into a bill at home";
            if (atHomeForDollars <= 0) return "as the paper falling due";
            return atHomeForDollars == pieces
                    ? "at home in place of dollars: the window abroad is shut"
                    : "as the paper falling due, and " + atHomeForDollars
                            + " dollar piece(s) at home: the window abroad is shut";
        }
    }

    /**
     * What the rollover does this month, worked out before it does it: the
     * setting; what falls due, and how much of it abroad; the surplus over
     * the last year and what is used of it - what earlier rollovers netted,
     * and since 0.7.14 what the city's fund took and the dial's share kept
     * for it; the treasury's cash; S, what is netted; and the issues. Every
     * figure in local money.
     *
     * ...AND THE CENTRAL BANK'S OWN (0.7.15, round 2): its par in what falls
     * due (centralBankDue), what of it last year's surplus pays off
     * (centralBankNetted), and what it rolls at issue
     * (centralBankPar). Past its dial, what it holds past the dial runs off
     * first (centralBankRunsOff()). S is struck on all of what falls due and
     * pays the market's part first - that part being what falls due less
     * what the central bank would roll - and only what is left of it pays
     * down the central bank's par (Jerus, round 3: "Surplus pays
     * everyone"); the issues are sized for the market's part less S (Game,
     * THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE). The eight-figure form is a
     * plan with nothing of the central bank's in it.
     */
    public record Plan(Mode mode, double due, double dueAbroad, double surplus, double used,
                       double cash, double netted, List<Issue> issues,
                       double centralBankDue, double centralBankPar, double centralBankNetted) {

        public Plan(Mode mode, double due, double dueAbroad, double surplus, double used,
                    double cash, double netted, List<Issue> issues) {
            this(mode, due, dueAbroad, surplus, used, cash, netted, issues, 0, 0, 0);
        }

        /** What falls due, less what the central bank rolls itself, less what is netted: the cash the issues must bring between them, before any too small to be worth arranging (Game.minimumIssueSize()). */
        public double toRoll() { return Math.max(0, due - centralBankPar - netted); }
        /** What falls due that the central bank holds past its dial: repaid it, and raised from the market or netted with the rest. */
        public double centralBankRunsOff() { return Math.max(0, centralBankDue - centralBankPar - centralBankNetted); }
        /** The cash the issues are sized to bring between them. */
        public double toRaise() {
            double sum = 0;
            for (Issue i : issues) sum += i.cash();
            return sum;
        }
        /** The face their quotes give for it, each quoted on the books as they stand: more than the cash, by the paper's discount, premium and costs. */
        public double issued() {
            double sum = 0;
            for (Issue i : issues) sum += i.face();
            return sum;
        }
        /**
         * What the treasury's cash pays of what falls due (0.7.32, the Finances
         * tab's NEXT MONTH bar): by hand, all of the market's part; rolling, what
         * no issue raises - a share under the smallest deal worth arranging, or
         * all of it when no issue is. So netted + the central bank's par + the
         * issues' cash + this is what falls due.
         */
        public double fromCash() {
            return mode == Mode.MANUAL ? toRoll() : Math.max(0, toRoll() - toRaise());
        }
    }

    /** The setting in words, for the log and the Finances tab: "by hand", "in the same structure", "into 12-month bills". */
    public static String words(Mode mode) {
        return switch (mode == null ? Mode.MANUAL : mode) {
            case MANUAL            -> "by hand";
            case SAME_STRUCTURE    -> "in the same structure";
            case TWELVE_MONTH_BILL -> "into " + BILL_MONTHS + "-month bills";
        };
    }

    private Mode mode = Mode.MANUAL;

    /** What each rollover netted, and since 0.7.14 what the city's fund took (noteFundTook()), and the month: {month, netted}, oldest first, only the last NETTING_MONTHS kept. */
    private final List<double[]> ledger = new ArrayList<>();

    /* The last rollover, and the run's: what the Finances page and the playtest read, saved (recordToSave()). */
    private int lastMonth = -1;
    private double lastDue, lastNetted, lastIssued, lastRaised;
    private double issuedLifetime, raisedLifetime, nettedLifetime;
    private int issuesLifetime, atHomeForDollarsLifetime;

    public Mode getMode()           { return mode; }
    public void setMode(Mode mode)  { this.mode = mode == null ? Mode.MANUAL : mode; }

    /**
     * THE CAP THE ROLLOVER SELLS AT (CD2, D28; Jerus, 2026-10-12: "each its
     * own"): the highest yield its auctions take, fair plus a point by default,
     * another tail or a yield, or Fill it. Nobody is at the button when it
     * sells, so the setting is the player's answer to how much he would pay
     * not to be asked, and it is its own: automatic building keeps one too.
     * Saved with the rollover (DataSave.rolloverCapMode and rolloverCapValue).
     */
    private Auction.Cap cap = Auction.Cap.DEFAULT;

    public Auction.Cap getCap()             { return cap; }
    public void setCap(Auction.Cap cap)     { this.cap = cap == null ? Auction.Cap.DEFAULT : cap; }

    /**
     * S: the operating surplus over the last year less what is already used of it -
     * what earlier rollovers netted in it, and since 0.7.14 the city's fund's
     * part (Game.rolloverPlan()) - never below nothing, never more than the
     * treasury's cash, never more than falls due. An operating deficit year nets nothing.
     */
    public static double netting(double surplusYear, double usedInYear, double cash, double due) {
        double unused = Math.max(0, surplusYear - Math.max(0, usedInYear));
        return Math.max(0, Math.min(unused, Math.min(Math.max(0, cash), Math.max(0, due))));
    }

    /** What the rollovers run in the NETTING_MONTHS ending with this month netted between them - and, since 0.7.14, what the city's fund took of the surplus in them (noteFundTook()). */
    public double usedInYear(int month) {
        double sum = 0;
        for (double[] entry : ledger) {
            if (entry[0] > month - NETTING_MONTHS && entry[0] <= month) sum += entry[1];
        }
        return sum;
    }

    /**
     * THE CITY'S FUND TOOK PART OF THE YEAR'S SURPLUS (0.7.14): its year-end
     * pay-in's share of the surplus, entered on this ledger in the month it
     * was taken, so the rollover nets only what the fund did not take - the
     * surplus is used once between them (TreasuryFund). The fund goes first:
     * its pay-in is booked before the rollover runs at the same press, and
     * through the year the rollover leaves the dial's share of the year so
     * far alone (Game.rolloverPlan(), TreasuryFund.reservedFor()). Nothing at
     * a dial of 0, which leaves this ledger 0.7.13's.
     */
    void noteFundTook(int month, double fromSurplus) {
        if (fromSurplus > 0) ledger.add(new double[] { month, fromSurplus });
        ledger.removeIf(e -> e[0] <= month - NETTING_MONTHS);
    }

    /** A rollover ran: what fell due, what it netted, the face its issues came to and the cash they raised, in the month it ran in. */
    void record(int month, double due, double netted, double issued, double raised, int issues, int atHomeForDollars) {
        if (netted > 0) ledger.add(new double[] { month, netted });
        ledger.removeIf(e -> e[0] <= month - NETTING_MONTHS);
        lastMonth = month;
        lastDue = due;
        lastNetted = netted;
        lastIssued = issued;
        lastRaised = raised;
        issuedLifetime += issued;
        raisedLifetime += raised;
        nettedLifetime += netted;
        issuesLifetime += issues;
        atHomeForDollarsLifetime += atHomeForDollars;
    }

    /** The month the last rollover ran in, or -1 if none has. */
    public int getLastMonth()          { return lastMonth; }
    /** ...what fell due then, in local money. */
    public double getLastDue()         { return lastDue; }
    /** ...what it netted from the year's surplus. */
    public double getLastNetted()      { return lastNetted; }
    /** ...the face its issues came to, in local money. */
    public double getLastIssued()      { return lastIssued; }
    /** ...and the cash they brought: less than their face by their discount and costs. */
    public double getLastRaised()      { return lastRaised; }
    /** The face the rollover has issued since the setting was first on, in local money. */
    public double getIssuedLifetime()  { return issuedLifetime; }
    /** ...and the cash it raised. */
    public double getRaisedLifetime()  { return raisedLifetime; }
    /** ...and netted from surplus. */
    public double getNettedLifetime()  { return nettedLifetime; }
    /** How many issues it has made. */
    public int getIssuesLifetime()     { return issuesLifetime; }
    /** How many of them rolled dollar paper at home because the window abroad was shut. */
    public int getAtHomeForDollarsLifetime() { return atHomeForDollarsLifetime; }

    /** The ledger, for the save: {month, netted} pairs, oldest first. */
    public double[] ledgerToSave() {
        double[] out = new double[ledger.size() * 2];
        for (int i = 0; i < ledger.size(); i++) {
            out[2 * i] = ledger.get(i)[0];
            out[2 * i + 1] = ledger.get(i)[1];
        }
        return out;
    }

    /** ...and back. Null or an odd length is an older save's, which netted nothing. */
    public void restoreLedger(double[] saved) {
        ledger.clear();
        if (saved == null || saved.length % 2 != 0) return;
        for (int i = 0; i < saved.length; i += 2) ledger.add(new double[] { saved[i], saved[i + 1] });
    }

    /** The last rollover and the run's, for the save. */
    public double[] recordToSave() {
        return new double[] { lastMonth, lastDue, lastNetted, lastIssued, lastRaised,
                issuedLifetime, raisedLifetime, nettedLifetime, issuesLifetime, atHomeForDollarsLifetime };
    }

    /** ...and back. Null or short is an older save's, which never rolled anything. */
    public void restoreRecord(double[] saved) {
        clearRecord();
        if (saved == null || saved.length < 10) return;
        lastMonth = (int) Math.round(saved[0]);
        lastDue = saved[1];
        lastNetted = saved[2];
        lastIssued = saved[3];
        lastRaised = saved[4];
        issuedLifetime = saved[5];
        raisedLifetime = saved[6];
        nettedLifetime = saved[7];
        issuesLifetime = (int) Math.round(saved[8]);
        atHomeForDollarsLifetime = (int) Math.round(saved[9]);
    }

    private void clearRecord() {
        lastMonth = -1;
        lastDue = lastNetted = lastIssued = lastRaised = 0;
        issuedLifetime = raisedLifetime = nettedLifetime = 0;
        issuesLifetime = atHomeForDollarsLifetime = 0;
    }

    /** A city founded from nothing: nothing automatic, nothing netted. Game.newGame() then turns it on. */
    public void reset() {
        mode = Mode.MANUAL;
        cap = Auction.Cap.DEFAULT;
        ledger.clear();
        clearRecord();
    }

    /** Every figure it keeps in money, in the new unit (Game, THE CURRENCY REFORM). */
    public void redenominate(double scale) {
        for (double[] entry : ledger) entry[1] *= scale;
        lastDue *= scale;
        lastNetted *= scale;
        lastIssued *= scale;
        lastRaised *= scale;
        issuedLifetime *= scale;
        raisedLifetime *= scale;
        nettedLifetime *= scale;
    }
}
