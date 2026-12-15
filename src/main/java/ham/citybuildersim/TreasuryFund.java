package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * The city's fund: the government's holding of its own city's companies and their bonds, bought on the order book by a rule and by the player's hand, and the bank it took over in a rescue (0.7.14).
 *
 * WHY. Until 0.7.14 the treasury could buy nothing but land, buildings, the
 * vault's dollars and its own paper back, and a failed bank was put back on
 * its feet with a gift - capital from the treasury for no shares, the owners
 * keeping theirs, the hole "absorbed from outside" by creditors who were in
 * fact the central bank's window. It had been on the list since 0.7.12
 * (the-firms-sell-bonds.md: "the treasury as a buyer, with rescue-for-shares,
 * comes in the next batch"). Jerus's answers, 2026-09-27:
 *
 *   who absorbs a failed bank's hole  "City takes the shares ... but later
 *                                      bank can dilute by issuing shares...
 *                                      we dont want commercial to be owned by
 *                                      government fully in the long run"
 *   when the rescue happens           "Treasury setting, auto"
 *   a standing bank under its minimum "Preferred shares ... and its a popup
 *                                      message saying bank wants to issue you
 *                                      shares or something"
 *   the fund                          "Rule plus your hand"
 *   how the city's stake comes down   "New issues only"
 *   when the treasury can't pay       "Central bank advances it"
 *   what goes into the fund           "dial, default 0, max 300%" - of "the
 *                                      year's surplus"
 *   where it invests                  "Home only"
 *
 * WHAT IT HOLDS, and where each holding is kept - where the others' are:
 *
 *   THE MARKET BOOK. Company shares, the bank's among them, on the register
 *   (Equity's city holding, cityShares less the rescue book), and the
 *   businesses' bonds (CorporateBond.city). Bought on the book by the rule
 *   below and by the player's hand; never at an issue - not an offering
 *   (Equity.offer()), not the bank's own new shares
 *   (Bank.issuesOwnShares(), refused on the book by Exchange's clearing),
 *   not a bond's bookbuild. That is Jerus's "new issues only": the city's
 *   stake in anything falls as the company sells new shares to others.
 *
 *   THE RESCUE BOOK. The bank's shares taken in a resolution
 *   (Equity.takeAllForCity(); the register's cityRescue), and the senior
 *   preferred and its warrants bought when a standing bank asked
 *   (Bank.Preferred, TARP's terms). A separate book: outside the rule's
 *   70/30 mix and outside its 10% limit, and the rule never sells it. The
 *   hand may.
 *
 *   ITS CASH, here. It earns nothing: the treasury's cash earns nothing in
 *   this model (the bank pays deposit interest to households and sectors,
 *   never to the city), and the fund's is the government's too.
 *
 * WHAT IT IS WORTH is each holding at the mark every other holder uses -
 * but for a share whose last trade is over a year old (0.7.48, C4): a
 * share at the exchange's price (Exchange.price(), the last trade or fair
 * value before one - what the households' shares are valued at) while that
 * trade is no older than Exchange.STALE_MARK_MONTHS, and the register's fair
 * value after (Exchange.cityMark()), a bond at
 * the market's valuation (BondMarket.modelPrice(), what every participant
 * bids around), the preferred at par, the price it is redeemed at, and the
 * warrants at Black-Scholes (callValue()) - plus its cash. Game.fundValue()
 * adds them up.
 *
 * THE RULE (Norway's Government Pension Fund Global, where Jerus's numbers
 * come from):
 *
 *   MONEY IN: the dial, a share of the year's budget surplus, paid once a
 *   year at the calendar's year end (Game.fundYearEnd() says why that
 *   cadence) - before the rollover nets, and the surplus used once between
 *   them through the rollover's ledger (Rollover.noteFundTook()). Above
 *   100% the extra comes from the treasury's cash, never below one month of
 *   its own spending (Canada's prudential liquidity, the rollover's source),
 *   so the fund is never what the central bank then advances. A deficit
 *   year saves nothing.
 *
 *   THE MIX: EQUITY_WEIGHT in shares, the rest in bonds (nbim.no: 70/30),
 *   shares across companies by market value, bonds across bonds by market
 *   value, never more than OWNERSHIP_LIMIT of a company (the GPFG mandate,
 *   14 May 2018). Each month it bids for the gap - a share at the desk's
 *   ask, fair value plus RULE_PREMIUM (0.7.48, C3), a bond at its value -
 *   and takes only what is offered; what does not fit waits as cash, and
 *   what its caps leave no room for at all is idle, withdrawn at
 *   IDLE_TRANSFER_SHARE (MONEY OUT, RB1). Outside the band
 *   (REBALANCE_OVER, REBALANCE_UNDER) it sells the overweight side at fair
 *   value, the desk's own rule for an excess. The limit is read on the
 *   holding too: the companies' buybacks retire shares under the fund and
 *   lift it past the limit, and past it a tenth of the excess
 *   (LIMIT_SALE_SHARE) is offered a month at the market, posted before the
 *   buybacks bid (RB1, RB3: Exchange.postFundOverLimit()) so one cannot outrun it.
 *
 *   MONEY OUT: the withdrawal dial's share of its value a month, to the
 *   budget as a revenue line - by default TRANSFER_RATE a year, a twelfth a
 *   month, Norway's fiscal rule - taken on what is invested; the idle cash,
 *   what its caps leave no room for (idleCash()), is
 *   taken at the larger of the dial and IDLE_TRANSFER_SHARE, so a fund that
 *   cannot spend its cash does not pile it up (RB1); at a dial of nothing
 *   nothing is paid. At or under the default from
 *   its cash only; what the cash cannot cover is not paid that month. Over the default the dial
 *   spends the fund: what its cash cannot cover is sold from its market book
 *   and paid at the next month's top, and the rule buys nothing meanwhile
 *   (0.7.48, C1 - Jerus: "the city fund, you should be able to click how
 *   much to withdraw automatically, even 0 or 10% a month"). Its dividends
 *   and coupons stay in it.
 *
 * THE HAND (the order ticket on a security's page among the Finances tab's
 * fund pages, ui/FundScreen since 0.7.39): buy and sell on the book at fair
 * value - the price the rule asks at, and a bond's bid; since 0.7.48 it bids
 * a share RULE_PREMIUM over it - or at a price the player names (0.7.39),
 * good for a month (HandOrder); pay in and draw out, transfers between the
 * treasury and the fund, journalled, never revenue or spending. An order
 * waiting for the step can be cancelled, and a buy's money is the hand's
 * from the moment it is placed until the step that withdraws it: the rule
 * bids with the rest (handReserve(), 0.7.39). So is its room under
 * OWNERSHIP_LIMIT: every buy of the fund's on a company counts against the
 * cap as if it filled, and the rule's bid makes way for the hand's, at the
 * step and between steps (Exchange.fundRoom()).
 *
 * WHAT EACH HOLDING COST (0.7.39): FundLedger, kept here and saved with the
 * fund - average cost, what sales and maturities realized, the income, and
 * every trade and event - written by hooks where the holdings move and read
 * by nothing the month does.
 *
 * @author Jerus
 */
public final class TreasuryFund {

    /* ============================== the dials ============================== */

    /** The most the dial takes: three times the year's surplus - Jerus's "max 300%"; past 100% the extra comes from the treasury's cash. */
    public static final double MAX_DIAL = 3.0;

    /** The share of the market book in company shares: 70%, the Government Pension Fund Global's strategic equity weight (nbim.no/en/investments); the rest is the businesses' bonds. */
    public static final double EQUITY_WEIGHT = .70;

    /** Rebalanced when its equity share passes this: 74%, the GPFG mandate's "If the equity share ... exceeds 74 percent ... rebalancing shall take place" (management mandate, 14 May 2018). */
    public static final double REBALANCE_OVER = .74;

    /** ...or falls this far under EQUITY_WEIGHT: four points, the same mandate's "more than four percentage points lower than the weight in the strategic benchmark index". */
    public static final double REBALANCE_UNDER = .04;

    /** The rule bids at the desk's ask: the cheapest price anybody stands ready to sell at; at fair value it met nobody (C3). Since 0.7.102 the withdrawal's forced sale asks at the desk's bid, this under fair value - the mirror (A21; Exchange.postFund()). */
    public static final double RULE_PREMIUM = Exchange.SPREAD / 2;

    /** The most of any one company's shares the rule holds: 10%, the GPFG mandate's "may not be invested in more than 10 per cent of the voting shares in an individual company" (14 May 2018). The bank's shares bought on the market count; the rescue book does not. */
    public static final double OWNERSHIP_LIMIT = .10;

    /** The share of a market-book holding's excess over OWNERSHIP_LIMIT the rule offers a month, ahead of the companies' buybacks (RB1): a tenth (★est., spec-wealth 3.3), fast enough that a buyback cannot outrun it and slow enough to stay inside the book's band. */
    public static final double LIMIT_SALE_SHARE = .10;

    /** The share of the fund's idle cash - the cash its caps leave no room for - transferred to the budget a month (RB1): a 24th, two years (★est., spec-wealth 3.3), so it is never a jolt. */
    public static final double IDLE_TRANSFER_SHARE = 1.0 / 24;

    /** Norway's fiscal rule, a year of the fund's whole value: 3% - transfers follow the fund's expected real return, 3% since 2017 (regjeringen.no). What it pays the budget at the default withdrawal, and the withdrawal dial's step a twelfth of it, since 0.7.48 (C1). */
    public static final double TRANSFER_RATE = .03;

    /** A year, in months: the transfer's twelfth and the surplus's year. */
    public static final int YEAR_MONTHS = 12;

    /** The withdrawal dial's step, a share of the fund's whole value a month: a twelfth of TRANSFER_RATE, so Norway's rule is one step (Jerus, 2026-10-05: "even 0 or 10% a month"). */
    public static final double WITHDRAWAL_STEP = TRANSFER_RATE / YEAR_MONTHS;

    /** A new city's and an older save's withdrawal: Norway's rule, the transfer paid since 0.7.14 to the bit. */
    public static final int DEFAULT_WITHDRAWAL_STEPS = 1;

    /** The most it withdraws: 10% of its value a month. */
    public static final int MAX_WITHDRAWAL_STEPS = 40;

    /** The months of the bank share's price history its volatility is read over, for the warrants' value: a year of the monthly prices the history keeps (HistorySave's share prices). */
    public static final int VOLATILITY_MONTHS = 12;

    /** A declined offer comes back after this many months while the bank's capital plan holds (under its minimum until BKH1): a quarter (Jerus, round 2: "Quarter") - and the bank asks no sooner after an accepted one either, whose size was what it asked for (the rest, past 3% of its risk-weighted assets, is left to its own share issues). */
    public static final int OFFER_AGAIN_MONTHS = 3;

    /* ============================== the settings ============================== */

    /** When the bank fails: resolved the month it fails, or frozen until the player presses the button. */
    public enum RescueMode {
        /** The city steps in the month the bank fails - a new game's setting. */
        AUTOMATIC,
        /** The bank waits frozen, carrying its hole at the central bank's window, until the player presses the Bank tab's button - an old save's, and the bare constructor city's. */
        BUTTON
    }

    /**
     * What the fund pays the treasury each month (UX22, docs/queue/UX22.md, "Two model changes"; mockup 6).
     * WHY: the one rule was a share of its worth (Norway's), which in a city whose fund earns less than that
     * share draws the fund down; the second pays what it earned, so it never does.
     */
    public enum WithdrawalRule {
        /** A share of all it is worth a month, the withdrawal dial's steps (0.7.48, C1): Norway's rule by default - a new city's and an older save's. */
        SHARE_OF_WORTH,
        /**
         * The month's dividends and coupons, paid at the next month's transfer (and, LP1, the net interest of its loan packages) and kept back from the rule's
         * bids until then (cashForTheRule()), so the fund never draws down: not the idle cash, not its holdings.
         */
        WHAT_IT_EARNS
    }

    private double cash;
    private double dial;
    /** The withdrawal dial, in whole steps of WITHDRAWAL_STEP (0.7.48, C1). */
    private int withdrawalSteps = DEFAULT_WITHDRAWAL_STEPS;
    /** Which rule the transfer is struck by (UX22): the share of worth by default. */
    private WithdrawalRule withdrawalRule = WithdrawalRule.SHARE_OF_WORTH;
    /**
     * Under WHAT_IT_EARNS, the closed month's dividends and coupons, taken at the top of the month (startMonth())
     * and paid at its transfer (payTransfer()), which clears it: between the two it is owed, and outside them
     * nothing, so it crosses no save (the closed month's two figures do, State.month).
     */
    private double earnedDue;
    private RescueMode rescue = RescueMode.BUTTON;

    /* ============================== the preferred offer ============================== */

    private boolean offerPending;
    private int offerMonth = -1;
    private int declinedMonth = -1;
    private int acceptedMonth = -1;
    private int offersMade, offersAccepted, offersDeclined;

    /* ============================== the rescues ============================== */

    /** What the city paid for the rescue book's shares it still holds: their cost, reduced in proportion when the hand sells some. */
    private double rescueCost;

    /**
     * One resolution, as it happened: the month; what the city paid and how -
     * from its cash, and what the central bank will advance; the hole and the
     * capital to reopen; the shares it took, and from whom, at the price
     * they last traded; the preferred and the warrants the hole took.
     */
    public static final class Resolution implements Cloneable {
        int month;
        double paid, fromCash, advanced, shortfall, exitCapital;
        double shares, householdsShares, householdsValue, worldShares, worldValue, fundShares, fundValue;
        double preferredCancelled, warrantsCancelled;

        Resolution() { }

        /** A copy that shares nothing with this one: the autosave's (UP1). A clone, so a field added later is in it. */
        Resolution copy() {
            try {
                return (Resolution) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        public int month()                 { return month; }
        public double paid()               { return paid; }
        public double fromCash()           { return fromCash; }
        public double advanced()           { return advanced; }
        public double shortfall()          { return shortfall; }
        public double exitCapital()        { return exitCapital; }
        public double shares()             { return shares; }
        public double householdsShares()   { return householdsShares; }
        public double householdsValue()    { return householdsValue; }
        public double worldShares()        { return worldShares; }
        public double worldValue()         { return worldValue; }
        public double fundShares()         { return fundShares; }
        public double fundValue()          { return fundValue; }
        public double preferredCancelled() { return preferredCancelled; }
        public double warrantsCancelled()  { return warrantsCancelled; }
        /** What the old owners lost, at the last price: the households', the world's and the fund's own market book. */
        public double ownersLost()         { return householdsValue + worldValue + fundValue; }
    }

    private final List<Resolution> resolutions = new ArrayList<>();

    /* ============================== the hand ============================== */

    /**
     * One of the player's orders, waiting for the month's step: a company's
     * shares (company, Equity's index) or a bond (bondId), to buy with this
     * much money or to sell this many shares or this much face. Posted at
     * the step beside the rule's, at fair value - or at `limit` when the
     * player named a price (0.7.39; 0 is fair value, what the rule asks) - and
     * good for the month like every order (Exchange, BondMarket). Once
     * posted it carries what it asked for at what price, and what of it has
     * filled, until the step after withdraws it (getPosted()).
     */
    public static final class HandOrder implements Cloneable {
        boolean bond;
        int company = -1;
        int bondId = -1;
        boolean buy;
        double amount;
        int month;
        /** The price a unit it is to post at: money a share, or a price a unit of face; 0 for the rule's (0.7.39). */
        double limit;
        /** Once posted: the month, the units it asked for, the price it rested at, and what of it filled for how much. */
        int postedMonth = -1;
        double units, price, filled, spent;

        HandOrder() { }

        /** A copy that shares nothing with this one: the autosave's (UP1) - `filled` and `spent` grow as the order fills. A clone, so a field added later is in it. */
        HandOrder copy() {
            try {
                return (HandOrder) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        HandOrder(boolean bond, int company, int bondId, boolean buy, double amount, int month) {
            this(bond, company, bondId, buy, amount, month, 0);
        }

        HandOrder(boolean bond, int company, int bondId, boolean buy, double amount, int month, double limit) {
            this.bond = bond;
            this.company = company;
            this.bondId = bondId;
            this.buy = buy;
            this.amount = amount;
            this.month = month;
            this.limit = Double.isFinite(limit) && limit > 0 ? limit : 0;
        }

        public boolean bond()     { return bond; }
        public int company()      { return company; }
        public int bondId()       { return bondId; }
        public boolean buy()      { return buy; }
        /** Money to spend on a buy; shares or face to sell. */
        public double amount()    { return amount; }
        /** The month it was placed in. */
        public int month()        { return month; }
        /** The price it posts at, a unit: 0 for fair value (a bond's: its value) - what the rule asks at; it bids a share RULE_PREMIUM over (0.7.48). */
        public double limit()     { return limit; }
        /** The month it was posted at the step, or -1 while it waits. */
        public int postedMonth()  { return postedMonth; }
        /** Posted: the units it asked for (shares, or face). */
        public double units()     { return units; }
        /** ...the price it rested at, a unit. */
        public double price()     { return price; }
        /** ...what of it has filled, and what that cost or brought in. */
        public double filled()    { return filled; }
        public double spent()     { return spent; }
        /** What a buy still holds of the fund's cash: its amount while it waits; posted, the units still to fill at its price. */
        public double reserved() {
            if (!buy) return 0;
            return postedMonth < 0 ? Math.max(0, amount) : Math.max(0, units - filled) * price;
        }
    }

    private final List<HandOrder> hand = new ArrayList<>();

    /** The player's orders on the books: posted at the last step, resting until the next (0.7.39). */
    private final List<HandOrder> posted = new ArrayList<>();

    /* ============================== the cost basis (0.7.39) ============================== */

    /** What each holding cost, and everything the fund did: FundLedger. */
    private FundLedger ledger = new FundLedger();

    /** True after a save from before the ledger: Game seeds it once the city is back (Game.seedFundLedger()). */
    private boolean ledgerToSeed;

    /** The fund's cost basis and record. */
    public FundLedger getLedger()   { return ledger; }

    /** True while a save from before 0.7.39 waits for its ledger to be seeded. */
    public boolean needsLedgerSeed() { return ledgerToSeed; }

    /** The seed, done (Game.seedFundLedger()). */
    void ledgerSeeded()              { ledgerToSeed = false; }

    /* ============================== the record ============================== */

    // The last year-end pay-in, and the year's transfers so far (the Finances page's "this year").
    private int lastPayInMonth = -1;
    private double lastPayInYearSurplus, lastPayInFromSurplus, lastPayInFromCash;
    private int transferYear = -1;
    private double transfersThisYear, transferShortThisYear;

    // Over the fund's life, for the page and the playtest.
    private double paidInFromSurplus, paidInFromCash, handPaidIn, handDrawnOut;
    private double transfersPaid, transfersShort;
    // ...and how much of the transfers paid was struck on the idle cash (RB1; RB1-R: paid, not due).
    private double transfersFromIdle;
    private double dividendsMarket, dividendsRescue, coupons, principal, bondFaceLost;
    // The lending fee the world paid it for the shares its market book lent a short (EM2; LF1: a counter of its own, and a row).
    private double lendingFees;
    private double preferredBought, preferredDividends, preferredRedeemed, warrantsBoughtBack, warrantSharesTaken;
    private double sharesBought, sharesSold, bondsBought, bondsSold, rescueSold;

    // This month's working, cleared at the top of the month: the transfer
    // (a budget line too - NationalAccounts carries it) and what came in and
    // went out, which the Fund page reads after the month has closed - and so
    // saved with it (State.month), since a reloaded city cannot rebuild a flow.
    private double transferDue, transferPaid;
    // ...and the part of what was paid that was struck on the idle cash (RB1, idlePartAt(); RB1-R: paid, not due).
    private double transferFromIdle;
    private double monthDividends, monthCoupons, monthPrincipal, monthBought, monthSold, monthLendingFees;
    // LP1: the loan packages it bought, and what they paid it, over its life and in the month (saved: the life's and the order at the end of State.life, the month's at the end of State.month; an older save reads 0).
    private double packagesBought, packageInterest, packagePrincipal, packageLosses;
    private double monthPackagesBought, monthPackageInterest, monthPackagePrincipal, monthPackageLosses;
    /** The player's order for packages, in money, waiting for the month's packages (orderPackages()). */
    private double packageOrder;
    /** LP4: the player's orders for packages of one kind, in money, by LoanPackage.Kind (insured, uninsured, cards), waiting for the month's packages of that kind (orderPackages(Kind, double)). */
    private final double[] packageOrderBy = new double[LoanPackage.Kind.values().length];
    // Over the default withdrawal (C1): what the month's cash could not cover,
    // sold from the market book at the step and paid at the next month's top -
    // carried, so not cleared with the month - and what that payment was.
    private double toRaise, transferPaidLate;
    /**
     * The value the month's due was struck on: payTransfer()'s, after last month's toRaise is reserved (REV-FWR1 delta 3). Saved,
     * so a load reads the flow as it happened and never reconstructs it from the state the month ended in. NaN as an older
     * save is read, which did not record it, until the load's one assessment records the base it took (capPendingTransfer()).
     */
    private double transferBase;

    /* ============================== the money ============================== */

    /** Its cash: what waits for the book, and what the transfer is paid from. */
    public double getCash()       { return cash; }

    /** Cash in: a dividend, a coupon, a sale, a pay-in. */
    void receive(double amount)   { if (amount > 0) cash += amount; }

    /** Cash out: a purchase, the transfer, a draw-out. The caller has checked it holds it. */
    void pay(double amount)       { if (amount > 0) cash -= amount; }

    /** The dial: a share of the year's budget surplus, 0 to MAX_DIAL. */
    public double getDial()       { return dial; }

    /** ...set by the player (the Finances tab), clamped to 0-MAX_DIAL. */
    public void setDial(double d) { dial = Double.isFinite(d) ? Math.max(0, Math.min(MAX_DIAL, d)) : 0; }

    public RescueMode getRescueMode()          { return rescue; }
    public void setRescueMode(RescueMode mode) { rescue = mode == null ? RescueMode.BUTTON : mode; }

    /* ============================== money in: the dial ============================== */

    /**
     * WHAT THE DIAL TAKES AT A YEAR END, from the year's budget surplus and
     * from the treasury's cash: {from the surplus, from cash}.
     *
     * The surplus's share is min(dial, 1) of the year's surplus, never more
     * than the part of it nothing has used (the rollover's netting during
     * the year, off the same ledger); past 100% the extra, (dial - 1) of the
     * year's surplus, comes from cash. Both together never take the treasury
     * below `floor` - one month of its own spending - and the surplus's part
     * goes first. A deficit year, or no year at all, takes nothing.
     */
    public static double[] payIn(double dial, double yearSurplus, double unused, double cash, double floor) {
        if (!(dial > 0) || !(yearSurplus > 0)) return new double[] { 0, 0 };
        double room = Math.max(0, cash - Math.max(0, floor));
        double fromSurplus = Math.min(Math.min(1, dial) * yearSurplus, Math.max(0, unused));
        fromSurplus = Math.max(0, Math.min(fromSurplus, room));
        double fromCash = Math.max(0, dial - 1) * yearSurplus;
        fromCash = Math.max(0, Math.min(fromCash, room - fromSurplus));
        return new double[] { fromSurplus, fromCash };
    }

    /**
     * WHAT THE ROLLOVER MUST LEAVE FOR THE FUND during a year: the dial's
     * share of this calendar year's surplus so far, which the year-end
     * pay-in will claim - so the dial's share is taken before the rollover
     * nets (Jerus's explicit choice before the automatic netting). Nothing at
     * a dial of 0, which is 0.7.13's rollover to the byte.
     */
    public static double reservedFor(double dial, double surplusThisYearSoFar) {
        if (!(dial > 0)) return 0;
        return Math.min(1, dial) * Math.max(0, surplusThisYearSoFar);
    }

    /** A year-end pay-in, booked: the surplus's part and the cash's, off the treasury into the fund (the caller moves the treasury's cash). */
    void notePayIn(int month, double yearSurplus, double fromSurplus, double fromCash) {
        cash += fromSurplus + fromCash;
        lastPayInMonth = month;
        lastPayInYearSurplus = yearSurplus;
        lastPayInFromSurplus = fromSurplus;
        lastPayInFromCash = fromCash;
        paidInFromSurplus += fromSurplus;
        paidInFromCash += fromCash;
    }

    /** The player pays in by hand: the caller moves the treasury's cash. */
    void notePaidInByHand(double amount)  { cash += amount; handPaidIn += amount; }

    /** ...and draws out. */
    void noteDrawnOutByHand(double amount) { cash -= amount; handDrawnOut += amount; }

    /* ============================== the mix ============================== */

    /**
     * WHAT THE RULE SELLS OF ITS SHARES to rebalance, in money at its marks:
     * the excess over EQUITY_WEIGHT of its market book and cash when its
     * shares are more than REBALANCE_OVER of them; nothing otherwise. The
     * GPFG mandate's upper trigger, and rebalanced to the strategic weight.
     */
    public static double sharesOver(double shares, double bonds, double cash) {
        double v = Math.max(0, shares) + Math.max(0, bonds) + Math.max(0, cash);
        if (!(v > 0) || shares / v <= REBALANCE_OVER) return 0;
        return shares - EQUITY_WEIGHT * v;
    }

    /**
     * ...AND OF ITS BONDS: the excess over the rest of the weight when its
     * shares are more than REBALANCE_UNDER under EQUITY_WEIGHT and its bonds
     * over theirs - the mandate's lower trigger. A fund short of shares only
     * because its cash has not found a seller has no overweight side, and
     * sells nothing.
     */
    public static double bondsOver(double shares, double bonds, double cash) {
        double v = Math.max(0, shares) + Math.max(0, bonds) + Math.max(0, cash);
        if (!(v > 0) || shares / v >= EQUITY_WEIGHT - REBALANCE_UNDER) return 0;
        return Math.max(0, bonds - (1 - EQUITY_WEIGHT) * v);
    }

    /* ============================== money out: the transfer ============================== */

    /** A month's transfer on a fund of this value at Norway's rule, the default withdrawal: a twelfth of TRANSFER_RATE of it. */
    public static double transferOn(double value) {
        return value > 0 ? TRANSFER_RATE / YEAR_MONTHS * value : 0;
    }

    /* ----- the withdrawal dial (0.7.48, C1) ----- */

    /** The withdrawal, a share of the fund's whole value a month: whole steps of WITHDRAWAL_STEP, 0 to MAX_WITHDRAWAL_STEPS of them; at the default the very double transferOn() multiplies by. */
    public double getWithdrawal()          { return withdrawalSteps * WITHDRAWAL_STEP; }

    /** ...in its steps. */
    public int getWithdrawalSteps()        { return withdrawalSteps; }

    /** ...set by the player (Finances > The city's fund > Rules & cash): rounded to whole steps and held at 0-MAX_WITHDRAWAL_STEPS (stepsFor()); a share that is not a number leaves Norway's rule. */
    public void setWithdrawal(double share)  { withdrawalSteps = stepsFor(share); }

    /** The rule the transfer is struck by (UX22): the share of worth, the dial's steps, or what it earns. */
    public WithdrawalRule getWithdrawalRule()  { return withdrawalRule; }

    /** ...set by the player (Finances > The city's fund, its docked rules); null leaves the share of worth. The dial's steps are kept for the day it goes back. */
    public void setWithdrawalRule(WithdrawalRule rule) { withdrawalRule = rule == null ? WithdrawalRule.SHARE_OF_WORTH : rule; }

    /** True under What it earns. */
    public boolean paysWhatItEarns()           { return withdrawalRule == WithdrawalRule.WHAT_IT_EARNS; }

    /**
     * What the treasury is owed of the fund's income and not yet paid (UX22), under What it earns: the closed
     * month's dividends and coupons until the month's transfer pays them, and this month's as they come in, which
     * the next month's pays. Kept back from the rule's bids (cashForTheRule()). Nothing under the share of worth.
     * LP1: the interest its loan packages paid it, net of the bank's servicing, counts with the dividends and coupons.
     */
    public double earnedOwed() {
        return paysWhatItEarns() ? earnedDue + monthDividends + monthCoupons + monthPackageInterest : 0;
    }

    /** The whole steps a share a month comes to, as the dial takes it: rounded, and held at 0-MAX_WITHDRAWAL_STEPS; a share that is not a number, the default. */
    public static int stepsFor(double share) {
        return Double.isFinite(share)
                ? (int) Math.max(0, Math.min(MAX_WITHDRAWAL_STEPS, Math.round(share / WITHDRAWAL_STEP)))
                : DEFAULT_WITHDRAWAL_STEPS;
    }

    /** A month's withdrawal on a fund of this value at the dial in force: transferOn() at the default, to the bit. */
    public double withdrawalOn(double value) {
        return value > 0 ? getWithdrawal() * value : 0;
    }

    /** ...and at a share of the caller's, as the dial would take it (stepsFor()): withdrawalOn() at the dial in force, to the bit - the preview's (PolicyPreview.fundWithdrawalAt()). */
    public static double withdrawalAt(double share, double value) {
        return value > 0 ? stepsFor(share) * WITHDRAWAL_STEP * value : 0;
    }

    /* ----- the limit on the holding (RB1) ----- */

    /**
     * What the rule offers of a market-book holding a month (RB1): a tenth
     * (LIMIT_SALE_SHARE) of what `held` is over OWNERSHIP_LIMIT of the
     * `inIssue` shares - the companies' buybacks retire shares under the
     * fund and lift it past the limit - and nothing from a holding or a
     * company that is nothing, or one inside the limit.
     */
    public static double limitSale(double held, double inIssue) {
        return held > 0 && inIssue > 0 ? LIMIT_SALE_SHARE * Math.max(0, held - OWNERSHIP_LIMIT * inIssue) : 0;
    }

    /* ----- the idle cash (RB1) ----- */

    /** A figure that is a positive number, else 0: a NaN or a negative is nothing here. */
    private static double plus(double x) {
        return x > 0 ? x : 0;
    }

    /**
     * The fund's idle cash (RB1): the cash its caps leave no room for, which
     * would otherwise pile up (the probe: past the 10% limit on every company
     * the rule had nowhere to put it). `cash` less the hand's reserve is what
     * is free; the room is the money the rule's bids could still take under
     * OWNERSHIP_LIMIT (Exchange.fundShareRoom()) and the bonds on the books
     * it does not hold (BondMarket.fundBondRoom()); the free cash past both
     * is idle. The mix is not read: the cash its 70/30 keeps for bonds a
     * city has not issued waits, as before. Read on the mix, that cash was
     * idle and went to the budget, and the rebalance (sharesOver()) then sold
     * shares back to the weight for bonds that were not there, idle again the
     * next month: in a city with no bonds the fund sold out at about a
     * percent a month, without end. Read on the caps alone, a fund at its
     * caps settles at what they hold. A room that is not a number reads as
     * unlimited, so a fund that cannot tell is never found idle on it.
     */
    public static double idleCash(double cash, double reserve, double shareRoom, double bondRoom) {
        double free = cash - plus(reserve);
        if (!(free > 0) || Double.isNaN(shareRoom) || Double.isNaN(bondRoom)) return 0;
        return Math.max(0, free - plus(shareRoom) - plus(bondRoom));
    }

    /** The idle cash as the due reads it: held to 0 and the fund's value, a figure that is not a number nothing. */
    private static double idleIn(double value, double idle) {
        return idle > 0 ? Math.min(idle, value) : 0;
    }

    /**
     * A month's transfer on a fund of this value and this much idle cash at
     * `steps` of the dial (RB1): the dial's share of what is invested, and
     * the larger of the dial and IDLE_TRANSFER_SHARE of the idle cash. At a
     * dial of nothing, or on a fund of nothing, nothing - the player's dial
     * at nothing withdraws nothing, idle or not. With no idle cash it is
     * `(steps * WITHDRAWAL_STEP) * value`, withdrawalOn() and withdrawalAt()
     * to the bit.
     */
    public static double dueAt(int steps, double value, double idle) {
        if (!(value > 0) || steps <= 0) return 0;
        double w = steps * WITHDRAWAL_STEP;
        double i = idleIn(value, idle);
        if (!(i > 0)) return w * value;
        return w * (value - i) + Math.max(w, IDLE_TRANSFER_SHARE) * i;
    }

    /** ...and the part of that due struck on the idle cash: 0 at a dial of nothing, or with none idle. */
    public static double idlePartAt(int steps, double value, double idle) {
        if (!(value > 0) || steps <= 0) return 0;
        double i = idleIn(value, idle);
        return i > 0 ? Math.max(steps * WITHDRAWAL_STEP, IDLE_TRANSFER_SHARE) * i : 0;
    }

    /**
     * A month's transfer on a fund of this value and idle cash at the dial in force: dueAt(). Under What it earns
     * (UX22) the income owed (earnedOwed()): between months, the month just played's dividends and coupons, which
     * the next month's transfer pays - neither the value nor the idle cash.
     */
    public double dueOn(double value, double idle) {
        if (paysWhatItEarns()) return earnedOwed();
        return dueAt(withdrawalSteps, value, idle);
    }

    /** The value left for a new withdrawal after reserving last month's positive toRaise (RB2): callers read gross value before that cash leaves. */
    public double valueAfterToRaise(double value) {
        return value - Math.max(0, toRaise);
    }

    /** True while the dial is over Norway's rule: what its cash cannot cover is sold from the market book to pay, and the rule buys nothing (a fund drawn past its expected return is being spent). Never under What it earns, which pays from its income, kept back. */
    public boolean sellsToPay()            { return !paysWhatItEarns() && withdrawalSteps > DEFAULT_WITHDRAWAL_STEPS; }

    /** What the month's cash could not cover over the default, which the step sells the market book for and the next month's top pays: 0 at or under the default. */
    public double getToRaise()             { return toRaise; }

    /** What this month's top paid of last month's toRaise, from what it sold: 0 at or under the default. */
    public double getTransferPaidLate()    { return transferPaidLate; }

    /**
     * Pays the month's transfer on a fund worth `value`, `idle` of it cash its
     * rule cannot invest (idleCash()), and returns what was paid. The due is
     * the dial's share of what is invested and the larger of the dial and
     * IDLE_TRANSFER_SHARE of the idle cash (dueOn(), RB1), and at a dial of
     * nothing nothing; the part of what was paid that is struck on the idle
     * cash is noted (getTransferFromIdle(), RB1-R: paid, not due). At or under the default withdrawal from its
     * cash only - "the rule never sells to pay it" - and what the cash could
     * not cover is simply not paid, and counted (getTransferShort()).
     *
     * OVER THE DEFAULT (0.7.48, C1) the dial spends the fund: last month's
     * toRaise is paid first, from its cash - what the step sold came in as
     * cash - and comes off the shorts it was counted in and into the paid
     * totals; then the month's due at the dial; and what the cash could not
     * cover is this month's toRaise, which the step sells the market book for
     * (Exchange's and BondMarket's postFund()). What toRaise cannot pay next
     * month is dropped: it was counted short already, so nothing owed piles
     * up. At or under the default toRaise is always 0 and the first branch
     * never runs, so the arithmetic is 0.7.47's to the bit.
     */
    double payTransfer(double value, double idle, int year) {
        // Reserve the carried withdrawal before paying it and clearing toRaise; the preview uses the same base (RB2).
        value = valueAfterToRaise(value);
        transferBase = Math.max(0, value);
        if (year != transferYear) {
            transferYear = year;
            transfersThisYear = 0;
            transferShortThisYear = 0;
        }
        double late = 0;
        if (toRaise > 0) {
            late = Math.max(0, Math.min(toRaise, cash));
            cash -= late;
            transfersShort -= late;
            // ...a year's short that began with this month has none of it: the short was the year before's.
            transferShortThisYear = Math.max(0, transferShortThisYear - late);
            transfersThisYear += late;
            transfersPaid += late;
            toRaise = 0;
        }
        transferPaidLate = late;
        if (paysWhatItEarns()) {
            // WHAT IT EARNS (UX22): the closed month's dividends and coupons, taken at the top (startMonth()) and
            // kept back from the rule's bids since they came in; none of it struck on the idle cash.
            transferDue = earnedDue;
            transferPaid = Math.max(0, Math.min(transferDue, cash));
            earnedDue = 0;
            transferFromIdle = 0;
            cash -= transferPaid;
            transfersThisYear += transferPaid;
            transferShortThisYear += transferDue - transferPaid;
            transfersPaid += transferPaid;
            transfersShort += transferDue - transferPaid;
            return late > 0 ? transferPaid + late : transferPaid;
        }
        transferDue = dueOn(value, idle);
        transferPaid = Math.max(0, Math.min(transferDue, cash));
        // ...the idle part counts what was paid of it (RB1-R), not the due: what the cash could not cover is short, not drawn from idle.
        transferFromIdle = Math.min(idlePartAt(withdrawalSteps, value, idle), transferPaid);
        transfersFromIdle += transferFromIdle;
        cash -= transferPaid;
        transfersThisYear += transferPaid;
        transferShortThisYear += transferDue - transferPaid;
        transfersPaid += transferPaid;
        transfersShort += transferDue - transferPaid;
        if (sellsToPay()) toRaise = transferDue - transferPaid;
        return late > 0 ? transferPaid + late : transferPaid;
    }

    /**
     * AN OLDER SAVE'S PENDING TRANSFER, AT ITS LOAD (REV-FWR1 delta 3): the pending
     * demand - the month's due and the toRaise it left, which the next month
     * pays first, whatever the dial then - held to the most any setting of
     * the dial could strike on what the fund holds, dueAt() at
     * MAX_WITHDRAWAL_STEPS with all of it idle, never under what the month
     * paid: money that moved stays moved. What comes off the due comes off
     * the shorts it was counted in.
     *
     * The value is the one the due was struck on (transferBase), saved since
     * this rule. An older save did not record it, and a flow cannot be read
     * back from the state a month ended in: its demand may have been struck
     * on warrants valued at trillions, then the warrants bought back or the
     * dial turned before the save, and nothing left in the save tells which.
     * For it the value is the fund at the corrected mark, `value`, plus what
     * the month paid (the value its top read, as near as a load can know).
     * Real arrears under that line cannot be told from false ones and are
     * kept. Over it a demand may still have been real, struck on a fund
     * worth more at the month's top than at the save (a quote that fell
     * between), but an older save cannot tell it from main's inflated one,
     * and the costs are not alike: a real demand cut leaves the city's money
     * in its fund, where an inflated one paid sells its holdings for a figure
     * that never existed. So the line holds whatever the dial and whatever
     * the warrants. A save that records its base was struck on
     * the city's one mark, at the dial or on What it earns, and its demand
     * stands as saved: SaveFileCheck crosses the legitimate case a load's
     * value would cut, earnings that fell between the transfer and the sale,
     * the due past the whole of what the fund then held; and under What it
     * earns a fund holding little but last month's income owes most of it.
     *
     * The assessment is made once (REV-FWR1 delta 4 1): the base it took is
     * recorded as the one the due was struck on, so the city carries it from
     * then on, and a draw or a sale before the next month, then a save, never
     * cuts the demand again: the next month pays late what this line left.
     *
     * @return the due and the toRaise before and after, the line, the base and what the month paid,
     *         {due, due', toRaise, toRaise', most, base, paid}, or null when nothing came off
     */
    double[] capPendingTransfer(double value) {
        if (Double.isFinite(transferBase)) return null;
        double base = Math.max(0, value) + Math.max(0, transferPaid);
        transferBase = base;
        double most = dueAt(MAX_WITHDRAWAL_STEPS, base, base);
        double due = Math.min(transferDue, Math.max(transferPaid, most));
        double raise = Math.max(0, Math.min(toRaise, due - transferPaid));
        double off = transferDue - due;
        // ...1e-9 of the line over it is the arithmetic's rounding, not a demand (a due at the top step is that line, summed in parts).
        double slack = 1e-9 * Math.max(most, Double.MIN_NORMAL);
        if (!(off > slack) && !(toRaise - raise > slack)) return null;
        double[] cut = { transferDue, due, toRaise, raise, most, base, Math.max(0, transferPaid) };
        transferDue = due;
        toRaise = raise;
        transferShortThisYear = Math.max(0, transferShortThisYear - off);
        transfersShort = Math.max(0, transfersShort - off);
        return cut;
    }

    /** The value the month's due was struck on (transferBase), or the one an older save's load assessed it on: NaN only between that load's read and its assessment. */
    public double getTransferBase()         { return transferBase; }

    /** ...forgotten, as a save from before the rule wrote none (FundCheck's old cities, REV-FWR1 delta 3). */
    void forgetTransferBaseForCheck()       { transferBase = Double.NaN; }

    /** The same with no idle cash: the dial's share of the whole value (fixtures; the city's step passes the idle cash). */
    double payTransfer(double value, int year) {
        return payTransfer(value, 0, year);
    }

    /** The part of what this month paid that is struck on the idle cash (RB1, RB1-R: paid, not due): 0 with none idle, or at a dial of nothing. */
    public double getTransferFromIdle()     { return transferFromIdle; }

    /** ...and the part of what was paid, over the fund's life. */
    public double getTransfersFromIdle()    { return transfersFromIdle; }

    /** This month's transfer as due, and as paid. */
    public double getTransferDue()          { return transferDue; }
    public double getTransferPaid()         { return transferPaid; }
    /** ...and what the cash could not cover of it this month. */
    public double getTransferShort()        { return Math.max(0, transferDue - transferPaid); }
    /** This calendar year's transfers, paid and unpaid. */
    public double getTransfersThisYear()    { return transfersThisYear; }
    public double getTransferShortThisYear(){ return transferShortThisYear; }

    /* ============================== what it receives ============================== */

    /** A dividend on its shares, split between its books by what each holds. */
    void receiveDividend(double amount, double rescueShare) {
        if (!(amount > 0)) return;
        cash += amount;
        monthDividends += amount;
        double rescue = amount * Math.max(0, Math.min(1, rescueShare));
        dividendsRescue += rescue;
        dividendsMarket += amount - rescue;
    }

    /**
     * The lending fee the world pays the fund for the shares its market book lends (EM2, Exchange.strikeLending()): cash in, income from the
     * world - and, since LF1, the fund's own income counters (the month's and the life's, FundView's income and its "Company shares" kind) and a
     * LENDING_FEE row in the ledger, the company's market lot's income. It had touched the cash alone, so the fund's statements left it out.
     */
    void receiveLendingFee(String company, double amount, int month) {
        if (!(amount > 0)) return;
        cash += amount;
        lendingFees += amount;
        monthLendingFees += amount;
        ledger.lendingFee(company, amount, month);
    }

    /** A coupon on its bonds. */
    void receiveCoupon(double amount)     { if (amount > 0) { cash += amount; coupons += amount; monthCoupons += amount; } }

    /** A bond's principal at its maturity. */
    void receivePrincipal(double amount)  { if (amount > 0) { cash += amount; principal += amount; monthPrincipal += amount; } }

    /** Face a default took off its bonds: a loss, no cash. */
    void noteBondLoss(double face)        { if (face > 0) bondFaceLost += face; }

    /* ---- loan packages (LP1) ---- */

    /** The fund bought a package of the bank's loans: the cost out of its cash, in the month's and the life's tally. */
    void buyPackages(double cost) {
        if (!(cost > 0)) return;
        cash -= cost;
        monthPackagesBought += cost;
        packagesBought += cost;
    }

    /** What its packages paid it this month: the interest net of the bank's servicing and the principal repaid in cash, and the losses they bore, which are no cash. */
    void receivePackages(double interest, double principal, double losses) {
        cash += interest + principal;
        packageInterest += interest; monthPackageInterest += interest;
        packagePrincipal += principal; monthPackagePrincipal += principal;
        if (losses > 0) { packageLosses += losses; monthPackageLosses += losses; }
    }

    /** The player's order for packages, in money: held back from the rule's cash, spent on the next month's packages of any kind, and dropped with that month. */
    void orderPackages(double money) { if (money > 0) packageOrder += money; }

    /**
     * LP4: the player's order for packages of one kind, in money: held back from the rule's cash as the order of any kind is, spent on the next
     * month's packages of that kind alone, and dropped with that month.
     */
    void orderPackages(LoanPackage.Kind kind, double money) { if (money > 0) packageOrderBy[kind.ordinal()] += money; }

    /** LP4: the player's order for packages of one kind withdrawn before the month's packages take it: its cash is the rule's again. @return what it was */
    double cancelPackageOrder(LoanPackage.Kind kind) {
        double was = packageOrderBy[kind.ordinal()];
        packageOrderBy[kind.ordinal()] = 0;
        return was;
    }

    /**
     * The hand takes up to this much for a package of a kind, never more than the cash it has: the kind's own order first (LP4), then the order of
     * any kind; what it may spend, each order less what it gave. With no order of the kind this is LP1's take to the bit (0.9.309's purchases).
     */
    double takePackageOrder(LoanPackage.Kind kind, double money) {
        int k = kind.ordinal();
        double own = Math.max(0, Math.min(money, Math.min(packageOrderBy[k], cash)));
        packageOrderBy[k] -= own;
        double any = Math.max(0, Math.min(money - own, Math.min(packageOrder, cash - own)));
        packageOrder -= any;
        return own + any;
    }

    /** The month's end for an order: what the packages did not take is dropped, of any kind and of each (LP4), and the cash they held is the rule's again. */
    void dropPackageOrder() {
        packageOrder = 0;
        java.util.Arrays.fill(packageOrderBy, 0);
    }

    /** A preferred dividend the bank paid it. */
    void receivePreferredDividend(double amount) {
        if (amount > 0) { cash += amount; preferredDividends += amount; monthDividends += amount; }
    }

    /** The bank redeemed preferred at par, and bought warrants back at their value. */
    void receiveRedemption(double par, double warrants) {
        if (par > 0) { cash += par; preferredRedeemed += par; }
        if (warrants > 0) { cash += warrants; warrantsBoughtBack += warrants; }
    }

    /** The treasury bought preferred for the rescue book: its cost, for the record (the treasury paid). */
    void notePreferredBought(double par)  { if (par > 0) preferredBought += par; }

    /** Warrants exercised at their expiry: new shares into the rescue book, for nothing. */
    void noteWarrantShares(double n)      { if (n > 0) warrantSharesTaken += n; }

    /** A trade on the book: shares or a bond bought or sold, and how much of a sale came out of the rescue book. */
    void noteBought(double money, boolean bond) {
        if (!(money > 0)) return;
        cash -= money;
        monthBought += money;
        if (bond) bondsBought += money; else sharesBought += money;
    }
    void noteSold(double money, boolean bond) {
        if (!(money > 0)) return;
        cash += money;
        monthSold += money;
        if (bond) bondsSold += money; else sharesSold += money;
    }

    /** The hand sold rescue-book shares: their cost comes off the book's cost in proportion, and the sale is counted. */
    void noteRescueSold(double sharesSoldFromRescue, double rescueHeldBefore, double money) {
        if (!(sharesSoldFromRescue > 0) || !(rescueHeldBefore > 0)) return;
        rescueCost *= Math.max(0, 1 - sharesSoldFromRescue / rescueHeldBefore);
        rescueSold += money;
    }

    /** Clears the month's working. The top of the month. */
    void startMonth() {
        transferDue = transferPaid = transferPaidLate = transferFromIdle = 0;
        // ...and under What it earns (UX22) the closed month's income is what this month's transfer owes.
        // LP1: ...and the interest its packages paid it, net of the bank's servicing, is income too.
        earnedDue = paysWhatItEarns() ? monthDividends + monthCoupons + monthPackageInterest : 0;
        monthDividends = monthCoupons = monthPrincipal = monthBought = monthSold = monthLendingFees = 0;
        monthPackagesBought = monthPackageInterest = monthPackagePrincipal = monthPackageLosses = 0;
    }

    /* ============================== the rescue ============================== */

    /** A resolution happened: the shares are the rescue book's, at what the city paid. */
    void noteResolution(Resolution r) {
        resolutions.add(r);
        rescueCost += r.paid;
    }

    /** Builds a resolution's record; Game fills it. */
    static Resolution newResolution(int month) {
        Resolution r = new Resolution();
        r.month = month;
        return r;
    }

    /** Every resolution the city has made, oldest first. */
    public List<Resolution> getResolutions()   { return java.util.Collections.unmodifiableList(resolutions); }

    /** What the city paid for the rescue book's shares it still holds. */
    public double getRescueCost()              { return rescueCost; }

    /* ============================== the preferred offer ============================== */

    /** True while the bank's offer waits for the player's answer. Survives a save. */
    public boolean isOfferPending()  { return offerPending; }
    /** The month it was made, or -1. */
    public int getOfferMonth()       { return offerMonth; }
    /** The month it was last declined, or -1. */
    public int getDeclinedMonth()    { return declinedMonth; }
    /** The month one was last accepted, or -1. */
    public int getAcceptedMonth()    { return acceptedMonth; }

    /** Whether the bank may ask again this month: nothing pending, and a quarter since the city last answered, either way. */
    public boolean mayOffer(int month) {
        int answered = Math.max(declinedMonth, acceptedMonth);
        return !offerPending && (answered < 0 || month - answered >= OFFER_AGAIN_MONTHS);
    }

    void noteOffered(int month)   { offerPending = true; offerMonth = month; offersMade++; }
    void noteAccepted(int month, double par) {
        offerPending = false; acceptedMonth = month; offersAccepted++; notePreferredBought(par);
    }
    void noteDeclined(int month)  { offerPending = false; declinedMonth = month; offersDeclined++; }
    /** The bank's capital plan is over: the offer lapses, answered by nobody. */
    void noteLapsed()             { offerPending = false; }

    public int getOffersMade()     { return offersMade; }
    public int getOffersAccepted() { return offersAccepted; }
    public int getOffersDeclined() { return offersDeclined; }

    /* ============================== the hand ============================== */

    /** Queues one of the player's orders for the next step. */
    void queue(HandOrder order) { if (order != null && order.amount > 0) hand.add(order); }

    /** The orders waiting for the next step, oldest first. */
    public List<HandOrder> getHandOrders() { return java.util.Collections.unmodifiableList(hand); }

    /** The orders posted at the last step and resting until the next, oldest first (0.7.39). */
    public List<HandOrder> getPosted() { return java.util.Collections.unmodifiableList(posted); }

    /** Cancels the order waiting at this place, before the step posts it (0.7.39). @return it, or null */
    HandOrder cancel(int i) {
        if (i < 0 || i >= hand.size()) return null;
        return hand.remove(i);
    }

    /**
     * WHAT THE HAND'S BUYS HOLD OF THE FUND'S CASH (0.7.39; the spec's B9): a
     * waiting order's whole amount, and a posted one's units still to fill at
     * its price. The rule settles its bids with what is left (the capacity
     * Exchange's and BondMarket's settles give it), so an order the player
     * placed is not starved by the rule, which posts first; the rule still
     * reads its mix on the whole of the cash. Nothing with no order.
     */
    public double handReserve() {
        double t = 0;
        for (HandOrder o : hand) t += o.reserved();
        for (HandOrder o : posted) t += o.reserved();
        t += packageOrder;                                        // LP1: and the order for packages
        for (double o : packageOrderBy) t += o;                   // LP4: and the orders by kind
        return t;
    }

    /** The fund's cash the rule may spend: its cash less the hand's reserve, never under nothing. */
    double cashForTheRule() {
        // ...and under What it earns (UX22) the income owed the treasury is not the rule's to spend.
        if (paysWhatItEarns()) return Math.max(0, Math.max(0, cash) - handReserve() - earnedOwed());
        double reserve = handReserve();
        double cash = Math.max(0, this.cash);
        return reserve > 0 ? Math.max(0, cash - reserve) : cash;
    }

    /** A hand order posted at the step, `units` at `price` a unit: it rests until the next step, and the ledger opens its row. */
    void notePosted(HandOrder o, String key, double units, double price, int month) {
        o.postedMonth = month;
        o.units = Math.max(0, units);
        o.price = price;
        o.filled = 0;
        o.spent = 0;
        if (o.units > ledger.quantityDust(o.bond)) posted.add(o);
        ledger.handPosted(key, o.buy, o.units, price, month);
    }

    /** A hand order that could not be posted, and why: the ledger's row. */
    void noteDropped(HandOrder o, String key, double units, double price, String why, int month) {
        ledger.handDropped(key, o.buy, units, price, why, month);
    }

    /** One of the hand's fills, on a company's book or a bond's: the posted orders on it, oldest first, take it. */
    void handFilled(boolean bond, int which, boolean buy, double q, double cash) {
        double left = q;
        HandOrder last = null;
        for (HandOrder o : posted) {
            if (o.bond != bond || o.buy != buy || (bond ? o.bondId : o.company) != which) continue;
            last = o;
            double room = Math.max(0, o.units - o.filled);
            if (!(room > 0) || !(left > 0)) continue;
            double take = Math.min(room, left);
            o.filled += take;
            o.spent += cash * take / q;
            left -= take;
        }
        if (left > ledger.quantityDust(bond) && last != null) { last.filled += left; last.spent += cash * left / q; }
    }

    /** A company's shares split by k (a consolidation under one): the player's orders in them, waiting or on the book, count in the new shares and price in them; the ledger's row (0.7.39). */
    void noteSplit(int company, double k, int month) {
        if (!(k > 0) || k == 1) return;
        for (HandOrder o : hand) {
            if (o.bond || o.company != company) continue;
            if (!o.buy) o.amount *= k;
            if (o.limit > 0) o.limit /= k;
        }
        for (HandOrder o : posted) {
            if (o.bond || o.company != company) continue;
            if (!o.buy) o.amount *= k;
            if (o.limit > 0) o.limit /= k;
            o.units *= k;
            o.filled *= k;
            o.price /= k;
        }
        ledger.split(Equity.COMPANIES[company], k, month);
    }

    /** The step withdrew every order on one market: the hand's posted there close, and what they did not fill lapses. */
    void closePosted(boolean bond) {
        java.util.Iterator<HandOrder> it = posted.iterator();
        while (it.hasNext()) {
            HandOrder o = it.next();
            if (o.bond != bond) continue;
            it.remove();
            ledger.handClosed(o.bond ? FundLedger.bondKey(o.bondId)
                    : FundLedger.shareKey(Equity.COMPANIES[Math.max(0, Math.min(Equity.COMPANIES.length - 1, o.company))]), o.buy);
        }
    }

    /** ...taken by the market that posts them: the share orders, or the bond orders. */
    List<HandOrder> takeHandOrders(boolean bonds) {
        return takeHandOrders(bonds, false);
    }

    /** Share sales post before their potential buyers decide (RS1); buys keep their place after the rule. */
    List<HandOrder> takeShareSales() { return takeHandOrders(false, true); }

    /** Removes just the requested orders, preserving the queue and reservations of the rest. */
    private List<HandOrder> takeHandOrders(boolean bonds, boolean salesOnly) {
        List<HandOrder> out = new ArrayList<>();
        java.util.Iterator<HandOrder> it = hand.iterator();
        while (it.hasNext()) {
            HandOrder o = it.next();
            if (o.bond == bonds && (!salesOnly || !o.buy)) { out.add(o); it.remove(); }
        }
        return out;
    }

    /* ============================== reading ============================== */

    public int getLastPayInMonth()            { return lastPayInMonth; }
    public double getLastPayInYearSurplus()   { return lastPayInYearSurplus; }
    public double getLastPayInFromSurplus()   { return lastPayInFromSurplus; }
    public double getLastPayInFromCash()      { return lastPayInFromCash; }
    public double getPaidInFromSurplus()      { return paidInFromSurplus; }
    public double getPaidInFromCash()         { return paidInFromCash; }
    public double getHandPaidIn()             { return handPaidIn; }
    public double getHandDrawnOut()           { return handDrawnOut; }
    public double getTransfersPaid()          { return transfersPaid; }
    public double getTransfersShort()         { return transfersShort; }
    public double getDividendsMarket()        { return dividendsMarket; }
    public double getDividendsRescue()        { return dividendsRescue; }
    public double getCoupons()                { return coupons; }
    public double getPrincipal()              { return principal; }
    public double getBondFaceLost()           { return bondFaceLost; }
    public double getPreferredBought()        { return preferredBought; }
    public double getPreferredDividends()     { return preferredDividends; }
    public double getPreferredRedeemed()      { return preferredRedeemed; }
    public double getWarrantsBoughtBack()     { return warrantsBoughtBack; }
    public double getWarrantSharesTaken()     { return warrantSharesTaken; }
    public double getSharesBought()           { return sharesBought; }
    public double getSharesSold()             { return sharesSold; }
    public double getBondsBought()            { return bondsBought; }
    public double getBondsSold()              { return bondsSold; }
    public double getRescueSold()             { return rescueSold; }
    public double getMonthDividends()         { return monthDividends; }
    public double getMonthCoupons()           { return monthCoupons; }
    public double getMonthLendingFees()       { return monthLendingFees; }
    public double getLendingFees()            { return lendingFees; }
    public double getMonthPrincipal()         { return monthPrincipal; }
    public double getMonthBought()            { return monthBought; }
    public double getMonthSold()              { return monthSold; }
    /** What it has paid for loan packages, over its life. */
    public double getPackagesBought()         { return packagesBought; }
    /** The interest, net of the bank's servicing, its packages have paid it, over its life. */
    public double getPackageInterest()        { return packageInterest; }
    /** The principal its packages have repaid it, over its life. */
    public double getPackagePrincipal()       { return packagePrincipal; }
    /** The losses its packages' loans have cost it, over its life. */
    public double getPackageLosses()          { return packageLosses; }
    /** What it paid for loan packages this month. */
    public double getMonthPackagesBought()    { return monthPackagesBought; }
    /** The interest, net of servicing, its packages paid it this month. */
    public double getMonthPackageInterest()   { return monthPackageInterest; }
    /** The principal its packages repaid it this month. */
    public double getMonthPackagePrincipal()  { return monthPackagePrincipal; }
    /** The losses its packages' loans cost it this month. */
    public double getMonthPackageLosses()     { return monthPackageLosses; }
    /** The money of the player's order for packages that is still to be spent. */
    public double getPackageOrder()           { return packageOrder; }
    /** LP4: the money of the player's order for packages of one kind that is still to be spent. */
    public double getPackageOrder(LoanPackage.Kind kind) { return packageOrderBy[kind.ordinal()]; }

    /** What every resolution paid for the rescue book, over the fund's life (0.7.39). */
    public double getRescuesPaid() {
        double t = 0;
        for (Resolution r : resolutions) t += r.paid;
        return t;
    }

    /**
     * WHAT THE CITY HAS PUT INTO ITS FUND, over its life (0.7.39): the dial's
     * pay-ins and the hand's, what the rescues paid, and the preferred the
     * treasury bought - each money the city's own that became the fund's.
     */
    public double getPutIn() {
        return paidInFromSurplus + paidInFromCash + handPaidIn + getRescuesPaid() + preferredBought;
    }

    /** ...AND WHAT IT HAS TAKEN OUT: the transfers paid to the budget and the hand's draw-outs. The fund's gain since it began is its value plus this less what was put in - exact on any save, from these counters. */
    public double getTakenOut() {
        return transfersPaid + handDrawnOut;
    }

    /** True when it holds nothing and has never been asked for anything: a fund that has not begun. */
    public boolean isEmpty() {
        return cash == 0 && resolutions.isEmpty() && hand.isEmpty() && posted.isEmpty() && preferredBought == 0
                && paidInFromSurplus == 0 && paidInFromCash == 0 && handPaidIn == 0;
    }

    /* ============================== the warrants' value ============================== */

    /**
     * WHAT A CALL IS WORTH, Black and Scholes (1973): S N(d1) - K e^(-rT)
     * N(d2), d1 = (ln(S/K) + (r + sigma^2/2) T) / (sigma sqrt T), d2 = d1 -
     * sigma sqrt T. With no time or no volatility, its limit: what it would
     * be worth exercised against the strike discounted to today, never
     * below nothing.
     *
     * @param price the share today
     * @param strike the exercise price
     * @param rate the risk-free rate, a year: the policy rate
     * @param sigma the share's volatility, a year
     * @param years the term left
     */
    public static double callValue(double price, double strike, double rate, double sigma, double years) {
        if (!(price > 0)) return 0;
        if (!(strike > 0)) return price;
        double discount = Math.exp(-Math.max(-1, rate) * Math.max(0, years));
        if (!(years > 0) || !(sigma > 0)) return Math.max(0, price - strike * discount);
        double root = sigma * Math.sqrt(years);
        double d1 = (Math.log(price / strike) + (rate + sigma * sigma / 2) * years) / root;
        double d2 = d1 - root;
        return Math.max(0, price * normalCdf(d1) - strike * discount * normalCdf(d2));
    }

    /**
     * The standard normal distribution function: Zelen and Severo's
     * approximation, Abramowitz and Stegun (1964) 26.2.17, to within 7.5e-8.
     */
    public static double normalCdf(double x) {
        if (Double.isNaN(x)) return .5;
        if (x > 8) return 1;
        if (x < -8) return 0;
        double t = 1 / (1 + .2316419 * Math.abs(x));
        double poly = t * (.319381530 + t * (-.356563782 + t * (1.781477937 + t * (-1.821255978 + t * 1.330274429))));
        double upper = Math.exp(-x * x / 2) / Math.sqrt(2 * Math.PI) * poly;
        return x >= 0 ? 1 - upper : upper;
    }

    /**
     * A share's volatility, a year, from its monthly prices: the standard
     * deviation of the last VOLATILITY_MONTHS monthly log returns, times the
     * square root of twelve. NaN readings and months with no price are
     * skipped; fewer than two returns is no reading, and nothing.
     */
    public static double annualVolatility(double[] prices) {
        if (prices == null) return 0;
        List<Double> returns = new ArrayList<>();
        int from = Math.max(1, prices.length - VOLATILITY_MONTHS);
        for (int i = from; i < prices.length; i++) {
            double a = prices[i - 1], b = prices[i];
            if (a > 0 && b > 0 && Double.isFinite(a) && Double.isFinite(b)) returns.add(Math.log(b / a));
        }
        if (returns.size() < 2) return 0;
        double mean = 0;
        for (double r : returns) mean += r;
        mean /= returns.size();
        double var = 0;
        for (double r : returns) var += (r - mean) * (r - mean);
        var /= returns.size() - 1;
        return Math.sqrt(var) * Math.sqrt(YEAR_MONTHS);
    }

    /* ============================== save and load ============================== */

    /** Everything the fund carries from one month to the next, by name. */
    public static final class State implements Cloneable {
        double cash, dial;
        /** The withdrawal dial's steps (0.7.48, C1): null in an older save, which reads Norway's rule. */
        Integer withdrawalSteps;
        /** The withdrawal's rule by name (UX22): null in an older save (format 68 before it), which reads the share of worth. */
        String withdrawalRule;
        String rescue;
        boolean offerPending;
        int offerMonth, declinedMonth, acceptedMonth, offersMade, offersAccepted, offersDeclined;
        double rescueCost;
        List<Resolution> resolutions;
        List<HandOrder> hand;
        /** The hand's orders resting on the books (0.7.39). */
        List<HandOrder> posted;
        /** What each holding cost, and the record (0.7.39): absent from an older save, which Game seeds. */
        FundLedger ledger;
        int lastPayInMonth, transferYear;
        double lastPayInYearSurplus, lastPayInFromSurplus, lastPayInFromCash, transfersThisYear, transferShortThisYear;
        double[] life;
        /** The month just closed: its transfer due and paid, and what came in and went out; slots 7 and 8 (0.7.48) what it sells for to pay next month, and what this month paid late; slot 9 the lending fees (LF1); slot 10 the part of the due struck on the idle cash (RB1). The life counters end with the transfers due on the idle cash (RB1). */
        double[] month;

        /**
         * A copy that shares nothing with this state (UP1, 2026-10-22):
         * toState() lists the fund's own resolutions and orders and holds a
         * copy of its ledger. A clone, so a field added later is in it; each
         * list with what it holds, the ledger and the arrays are copied.
         */
        State copy() {
            try {
                State c = (State) super.clone();
                c.resolutions = SaveCopy.list(resolutions, Resolution::copy);
                c.hand = SaveCopy.list(hand, HandOrder::copy);
                c.posted = SaveCopy.list(posted, HandOrder::copy);
                c.ledger = ledger == null ? null : ledger.copy();
                c.life = life == null ? null : life.clone();
                c.month = month == null ? null : month.clone();
                return c;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }
    }

    public State toState() {
        State s = new State();
        s.cash = cash;
        s.dial = dial;
        s.withdrawalSteps = withdrawalSteps;
        s.withdrawalRule = withdrawalRule.name();
        s.rescue = rescue.name();
        s.offerPending = offerPending;
        s.offerMonth = offerMonth;
        s.declinedMonth = declinedMonth;
        s.acceptedMonth = acceptedMonth;
        s.offersMade = offersMade;
        s.offersAccepted = offersAccepted;
        s.offersDeclined = offersDeclined;
        s.rescueCost = rescueCost;
        s.resolutions = new ArrayList<>(resolutions);
        s.hand = new ArrayList<>(hand);
        s.posted = new ArrayList<>(posted);
        s.ledger = ledger.copy();
        s.lastPayInMonth = lastPayInMonth;
        s.lastPayInYearSurplus = lastPayInYearSurplus;
        s.lastPayInFromSurplus = lastPayInFromSurplus;
        s.lastPayInFromCash = lastPayInFromCash;
        s.transferYear = transferYear;
        s.transfersThisYear = transfersThisYear;
        s.transferShortThisYear = transferShortThisYear;
        s.life = new double[] { paidInFromSurplus, paidInFromCash, handPaidIn, handDrawnOut,
                transfersPaid, transfersShort, dividendsMarket, dividendsRescue, coupons, principal, bondFaceLost,
                preferredBought, preferredDividends, preferredRedeemed, warrantsBoughtBack, warrantSharesTaken,
                sharesBought, sharesSold, bondsBought, bondsSold, rescueSold, lendingFees, transfersFromIdle,
                packagesBought, packageInterest, packagePrincipal, packageLosses, packageOrder,   // LP1: the packages' four sums, then the order
                packageOrderBy[0], packageOrderBy[1], packageOrderBy[2] };   // LP4: then the orders by kind, insured, uninsured and cards
        s.month = new double[] { transferDue, transferPaid, monthDividends, monthCoupons, monthPrincipal,
                monthBought, monthSold, toRaise, transferPaidLate, monthLendingFees, transferFromIdle,
                monthPackagesBought, monthPackageInterest, monthPackagePrincipal, monthPackageLosses };   // LP1
        // ...and the value the due was struck on (REV-FWR1 delta 3): slot 15, written only when known, as the save writes no NaN.
        if (Double.isFinite(transferBase)) {
            s.month = java.util.Arrays.copyOf(s.month, 16);
            s.month[15] = transferBase;
        }
        return s;
    }

    /**
     * Puts a saved fund back. A save from before 0.7.14 has none, and loads
     * as a fund that has not begun: empty, the dial at 0, the rescue on the
     * button - how that city was played.
     */
    public void restore(State s) {
        reset();
        // ...and with it no ledger: seeded at the end of the load, from nothing held (0.7.39).
        if (s == null) { ledgerToSeed = true; return; }
        cash = Double.isFinite(s.cash) ? s.cash : 0;
        setDial(s.dial);
        withdrawalSteps = s.withdrawalSteps == null ? DEFAULT_WITHDRAWAL_STEPS
                : Math.max(0, Math.min(MAX_WITHDRAWAL_STEPS, s.withdrawalSteps));
        withdrawalRule = WithdrawalRule.SHARE_OF_WORTH;
        if (s.withdrawalRule != null) for (WithdrawalRule r : WithdrawalRule.values()) if (r.name().equals(s.withdrawalRule)) withdrawalRule = r;
        RescueMode mode = RescueMode.BUTTON;
        if (s.rescue != null) for (RescueMode m : RescueMode.values()) if (m.name().equals(s.rescue)) mode = m;
        rescue = mode;
        offerPending = s.offerPending;
        offerMonth = s.offerMonth;
        declinedMonth = s.declinedMonth;
        acceptedMonth = s.acceptedMonth;
        offersMade = s.offersMade;
        offersAccepted = s.offersAccepted;
        offersDeclined = s.offersDeclined;
        rescueCost = s.rescueCost;
        if (s.resolutions != null) for (Resolution r : s.resolutions) if (r != null) resolutions.add(r);
        if (s.hand != null) for (HandOrder o : s.hand) if (o != null) hand.add(o);
        if (s.posted != null) for (HandOrder o : s.posted) if (o != null) posted.add(o);
        // An older save has no ledger: Game seeds it at the end of the load, when every price is back.
        if (s.ledger != null) ledger = s.ledger.copy();
        else ledgerToSeed = true;
        lastPayInMonth = s.lastPayInMonth;
        lastPayInYearSurplus = s.lastPayInYearSurplus;
        lastPayInFromSurplus = s.lastPayInFromSurplus;
        lastPayInFromCash = s.lastPayInFromCash;
        transferYear = s.transferYear;
        transfersThisYear = s.transfersThisYear;
        transferShortThisYear = s.transferShortThisYear;
        double[] l = s.life;
        if (l != null && l.length >= 21) {
            int i = 0;
            paidInFromSurplus = l[i++]; paidInFromCash = l[i++]; handPaidIn = l[i++]; handDrawnOut = l[i++];
            transfersPaid = l[i++]; transfersShort = l[i++]; dividendsMarket = l[i++]; dividendsRescue = l[i++];
            coupons = l[i++]; principal = l[i++]; bondFaceLost = l[i++];
            preferredBought = l[i++]; preferredDividends = l[i++]; preferredRedeemed = l[i++];
            warrantsBoughtBack = l[i++]; warrantSharesTaken = l[i++];
            sharesBought = l[i++]; sharesSold = l[i++]; bondsBought = l[i++]; bondsSold = l[i++]; rescueSold = l[i++];
            // ...the lending fees (LF1): a longer array than an older save's has one more, and an older one reads none.
            if (l.length >= 22) lendingFees = l[i];
            // ...the transfers due on the idle cash (RB1): one more at the end, and an older save reads none.
            if (l.length >= 23 && Double.isFinite(l[22])) transfersFromIdle = l[22];
            // ...the loan packages' sums over its life, and the player's order for them (LP1): five more at the end, and an older save reads none.
            if (l.length >= 27) {
                packagesBought = savedSum(l[23]); packageInterest = savedSum(l[24]); packagePrincipal = savedSum(l[25]); packageLosses = savedSum(l[26]);
            }
            if (l.length >= 28) packageOrder = savedSum(l[27]);
            // ...and the player's orders by kind (LP4): three more at the end, in LoanPackage.Kind's order, and an older save reads none.
            for (int k = 0; k < packageOrderBy.length; k++) packageOrderBy[k] = l.length >= 29 + k ? savedSum(l[28 + k]) : 0;
        }
        double[] m = s.month;
        if (m != null && m.length >= 7) {
            transferDue = m[0]; transferPaid = m[1]; monthDividends = m[2]; monthCoupons = m[3];
            monthPrincipal = m[4]; monthBought = m[5]; monthSold = m[6];
        }
        // ...what it sells for to pay next month, and what this month paid late (0.7.48): 0 in an older save.
        if (m != null && m.length >= 9) {
            toRaise = Double.isFinite(m[7]) ? Math.max(0, m[7]) : 0;
            transferPaidLate = Double.isFinite(m[8]) ? m[8] : 0;
            if (m.length >= 10 && Double.isFinite(m[9])) monthLendingFees = m[9];
            // ...and the part of the month's due struck on the idle cash (RB1): slot 10, 0 in an older save.
            if (m.length >= 11 && Double.isFinite(m[10])) transferFromIdle = m[10];
            // ...and what its packages bought and paid in the month (LP1): slots 11 to 14, 0 in an older save.
            if (m.length >= 15) {
                monthPackagesBought = savedSum(m[11]); monthPackageInterest = savedSum(m[12]);
                monthPackagePrincipal = savedSum(m[13]); monthPackageLosses = savedSum(m[14]);
            }
        }
        // ...and the value the due was struck on (REV-FWR1 delta 3): slot 15; unknown in an older save, whose load caps the demand.
        transferBase = m != null && m.length >= 16 && Double.isFinite(m[15]) && m[15] >= 0 ? m[15] : Double.NaN;
    }

    /** A saved sum of money: itself, or 0 if it is not a number or is below zero. */
    private static double savedSum(double v) { return Double.isFinite(v) && v >= 0 ? v : 0; }

    /** A fund that has not begun: nothing held, the dial at 0, the withdrawal at Norway's rule, the rescue on the button. Game.newGame() then sets the rescue automatic. */
    public void reset() {
        cash = 0;
        dial = 0;
        withdrawalSteps = DEFAULT_WITHDRAWAL_STEPS;
        withdrawalRule = WithdrawalRule.SHARE_OF_WORTH;
        earnedDue = 0;
        toRaise = 0;
        transferBase = 0;
        rescue = RescueMode.BUTTON;
        offerPending = false;
        offerMonth = declinedMonth = acceptedMonth = -1;
        offersMade = offersAccepted = offersDeclined = 0;
        rescueCost = 0;
        resolutions.clear();
        hand.clear();
        posted.clear();
        ledger = new FundLedger();
        ledgerToSeed = false;
        lastPayInMonth = -1;
        lastPayInYearSurplus = lastPayInFromSurplus = lastPayInFromCash = 0;
        transferYear = -1;
        transfersThisYear = transferShortThisYear = 0;
        paidInFromSurplus = paidInFromCash = handPaidIn = handDrawnOut = 0;
        transfersPaid = transfersShort = transfersFromIdle = 0;
        dividendsMarket = dividendsRescue = coupons = principal = bondFaceLost = 0;
        preferredBought = preferredDividends = preferredRedeemed = warrantsBoughtBack = warrantSharesTaken = 0;
        sharesBought = sharesSold = bondsBought = bondsSold = rescueSold = lendingFees = 0;
        packagesBought = packageInterest = packagePrincipal = packageLosses = packageOrder = 0;   // LP1
        java.util.Arrays.fill(packageOrderBy, 0);                                                // LP4
        startMonth();
    }

    /** Every figure it keeps in money, in the new unit (Game, THE CURRENCY REFORM); share counts and the two dials do not move. */
    public void redenominate(double scale) {
        cash *= scale;
        rescueCost *= scale;
        for (Resolution r : resolutions) {
            r.paid *= scale; r.fromCash *= scale; r.advanced *= scale; r.shortfall *= scale; r.exitCapital *= scale;
            r.householdsValue *= scale; r.worldValue *= scale; r.fundValue *= scale;
            r.preferredCancelled *= scale; r.warrantsCancelled *= scale;
        }
        for (HandOrder o : hand) {
            if (o.buy || o.bond) o.amount *= scale;
            // A share's limit is money a share; a bond's is a price a unit of face (0.7.39).
            if (!o.bond) o.limit *= scale;
        }
        for (HandOrder o : posted) {
            if (o.buy || o.bond) o.amount *= scale;
            if (o.bond) { o.units *= scale; o.filled *= scale; } else { o.limit *= scale; o.price *= scale; }
            o.spent *= scale;
        }
        ledger.redenominate(scale);
        lastPayInYearSurplus *= scale; lastPayInFromSurplus *= scale; lastPayInFromCash *= scale;
        transfersThisYear *= scale; transferShortThisYear *= scale;
        paidInFromSurplus *= scale; paidInFromCash *= scale; handPaidIn *= scale; handDrawnOut *= scale;
        transfersPaid *= scale; transfersShort *= scale; transfersFromIdle *= scale;
        dividendsMarket *= scale; dividendsRescue *= scale; coupons *= scale; principal *= scale; bondFaceLost *= scale;
        preferredBought *= scale; preferredDividends *= scale; preferredRedeemed *= scale; warrantsBoughtBack *= scale;
        sharesBought *= scale; sharesSold *= scale; bondsBought *= scale; bondsSold *= scale; rescueSold *= scale;
        transferDue *= scale; transferPaid *= scale; toRaise *= scale; transferPaidLate *= scale; transferFromIdle *= scale; transferBase *= scale;
        monthDividends *= scale; monthCoupons *= scale; monthPrincipal *= scale; monthBought *= scale; monthSold *= scale; monthLendingFees *= scale;
        lendingFees *= scale;
        earnedDue *= scale;
        // LP1: the packages' sums and the order, each scaled once (the review's P1-6: they were scaled here and again at the top, a reform by the square).
        packagesBought *= scale; packageInterest *= scale; packagePrincipal *= scale; packageLosses *= scale; packageOrder *= scale;
        for (int k = 0; k < packageOrderBy.length; k++) packageOrderBy[k] *= scale;   // LP4: the orders by kind, once
        monthPackagesBought *= scale; monthPackageInterest *= scale; monthPackagePrincipal *= scale; monthPackageLosses *= scale;
    }
}
