package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * The stock exchange: one order book per company, where every share that
 * changes hands meets its buyer, and the price is the quote: the middle of an uncrossed book (EM2, RS1).
 *
 * ==================== WHY ====================
 *
 * The register (Equity) made the city's companies owned. It left every share
 * where its first buyer put it: Industry, sold to the world in month 4 when
 * the households had six weeks of pay, was foreign-owned for ever; a family
 * that left the city took its shares and was paid abroad for 333 years;
 * households whose companies had bid up nothing could buy nothing. Jerus:
 * "we are to add the exchange now, that will solve the return."
 *
 * ==================== THE BANK WAS THE DEALER, UNTIL 0.7.12 ROUND 2 ====================
 *
 * The first exchange (0.7.2 to 0.7.12 round 1) made every trade a trade with
 * the bank's desk: it quoted a bid and an ask around fair value, took the
 * other side of whatever came, and moved its quote with its inventory -
 * mid = fair x (1 - PRESSURE x (inventory - unfilled demand) / limit). A
 * seller always found a buyer at the desk's bid, and the desk's limits were
 * the market's. Jerus, 2026-09-24: "Order book for both" - the bonds went
 * onto OrderBook in round 1, and the shares follow in round 2 (the brief:
 * the dealer's quote, PRESSURE and the desk's inventory limits are replaced
 * by the book; the desk becomes one participant; everything that trades
 * shares posts orders).
 *
 * ==================== THE BOOK ====================
 *
 * One OrderBook per company: price-time priority, a trade at the resting
 * order's price, nobody obliged to trade, no trade with oneself. A
 * company's PRICE is its quote since EM2 - the middle of an uncrossed book, or the
 * last trade held inside the side that stands (price()) - and its fair value - the register's
 * reckoning, Equity.fairValue(): book, or the dividend it actually pays
 * capitalised at what the world asks, whichever is more - is beside it,
 * not in it. Before its first trade a company is priced at its fair value.
 *
 * THE ORDERS ARE GOOD FOR A MONTH, as the bonds' are: at the exchange's step
 * (takeMonth(), after the dividends) every order still resting is
 * withdrawn - the sellers who waited are counted - and every participant
 * posts again from its view of the month. Between two steps the book
 * stands, and a household short of money in the next month's waterfall
 * sells into what rests there.
 *
 * ==================== WHO POSTS, AND WHAT ====================
 *
 * In this order at the step, every company in register order within each,
 * so an order that crosses what an earlier participant posted trades at
 * that resting price. Each rule is the one the participant followed with
 * the dealer, applied to a price on the book instead of a quote:
 *
 *   - THE DESK, the bank's trading desk, makes a market if it has capital:
 *     a bid at fair value less half SPREAD for what its capital carries
 *     (Bank.deskCanCarry(), the 0.7.8 limit, Basel's market-risk requirement
 *     and the leverage target, and under its two caps since round 3), an ask
 *     AT fair value for what it holds over those caps (round 4), and one at
 *     fair value plus half SPREAD for the rest of what it holds - never what
 *     it does not. The bank's own shares are its capital, not its trading:
 *     it bids for them only with what it holds over its target
 *     (Bank.buybackRoom(), "buybacks only from spare capital") and asks new
 *     ones only while under it (Bank.issuesOwnShares()), each at the buyback
 *     pace; bought, they are cancelled, and sold, issued.
 *   - THE HAND'S SHARE SALES (RS1) post after the desk and the fund's
 *     over-limit asks, before the world and households decide. Their buyers
 *     pay the resting ask, including for rescue shares; those shares transfer
 *     to the buyer. A hand sale pauses the rule's buying of that company.
 *   - EMIGRANTS sell on the way out: what the households' pool released and
 *     nobody claimed this month (HouseholdBalance.getSharesTakenAway()),
 *     asked at the price the dealer's bid at fair value used to pay them.
 *     What nobody bids for rests, and stays abroad with them when the month
 *     withdraws it - as it did when a dead bank quoted nothing.
 *   - THE WORLD buys when the dividend yield at the best ask beats its rate
 *     plus the premium by the tolerance - a bid up to the price that yields
 *     exactly that - and sells when the yield at the best bid is under it,
 *     into strength and never into a crash: its ask is never under fair value
 *     less the tolerance. FOREIGN_SPEED of the gap, as it always moved.
 *   - COMPANIES with more equity than their target and cash past a cushion
 *     bid for their own shares at fair value plus BUYBACK_TOLERANCE - an
 *     open-market programme, on the book - and cancel what they buy. What
 *     nobody sells them stays in the till (0.7.12 round 4, Jerus: "Keep it in
 *     the company"): the bid rests for the month at its limit, and no
 *     special dividend is paid by any path.
 *   - EVERY HOUSEHOLD CELL rebalances to its target by the bonds' rule
 *     (0.7.12 round 3, "Yes, same rule"): its target is what it holds and
 *     what is past its cushion together. A cell UNDER its cushion first
 *     offers HOME_SPEED of the shortfall at the market, pro rata over what it
 *     holds; then a cell PAST it buys OUT_SPEED of the excess into the best
 *     yield over the bank's deposit rate plus HOUSEHOLD_PREMIUM, best first,
 *     taking what is asked up to the price that still yields that, then the
 *     next best; what is left rests as a bid on the best (Jerus: demand
 *     chases yield). Each cell posts its own orders (0.7.12 round 2, "Each
 *     household type trades"): the household types are participants, not
 *     one pool.
 *   - THE CITY'S FUND (0.7.14, TreasuryFund), last, so it takes what the
 *     others left: by its rule, under FUND, a bid at the desk's ask for the
 *     gap to its mix (fair value plus TreasuryFund.RULE_PREMIUM, 0.7.48),
 *     never past TreasuryFund.OWNERSHIP_LIMIT of a company, and an ask at
 *     fair value for an excess or a withdrawal to pay (a holding past the
 *     limit is a tenth of its excess a month at the last trade held
 *     between the desk's bid and fair value, posted after the desk and
 *     before the emigrants, the world and the companies:
 *     postFundOverLimit(), RB1, RB3); then
 *     the player's buys (its sales posted early, RS1), at fair
 *     value or the price it names and no further than the limit, every buy
 *     of the fund's on the company counted as filled and the rule's making
 *     way for the hand's (0.7.39, fundRoom()), under FUND_HAND. It never
 *     buys the bank's new shares, and its two names never trade with each
 *     other (Settle.mayTrade()). See postFund().
 *
 * And out of order, in the middle of the month: a HOUSEHOLD CELL SHORT OF
 * MONEY sells in the waterfall (Household.settle(): savings, the city's
 * paper, the dollars abroad, the bonds, then the shares, then credit) -
 * asking, in each company it holds, the price at which the dividend it gives
 * up yields its own borrowing rate: selling is worth it only while it is
 * cheaper than the credit below. What rests at that price or better fills
 * now; the rest waits on the book until the step withdraws it, and the
 * household borrows. So the rich cells' resting bids are where a short
 * cell's shares go: they trade with each other, a transfer inside the
 * households that no audited pool sees.
 *
 * NEW SHARES ARE NOT ON THE BOOK: an offering is built the way a bond's is,
 * at one price - the last trade, or fair value before one - from every
 * cell's subscription and the world's (Equity.offer()). A company offers
 * shares in the month it builds, and the plan needs to know the month what
 * was raised: an ask resting on the book would fill later, or never, and
 * the building would be half-financed by a sale that had not happened.
 *
 * A SHARE THAT GETS TOO DEAR IS SPLIT, and one that gets too cheap is
 * consolidated, by powers of ten within a band of the average monthly wage
 * (SX1), so a share costs comparable hours of work over centuries.
 * Every holder's count, every resting order and the last trade
 * move by the factor; nothing anybody owns changes in value.
 */
public class Exchange {

    /* ------------------------------- the dials ------------------------------- */

    /** The desk's ask over its bid, as a share of fair value. What it earns for being there. */
    public static final double SPREAD = .02;

    /** A share's last trade marks the city's holding for a year; older, the register's own fair value, which the rule asks at and bids TreasuryFund.RULE_PREMIUM over (C4). */
    public static final int STALE_MARK_MONTHS = 12;

    /** What the world moves in a month per unit of yield over or under its hurdle, as a share of the float. */
    public static final double FOREIGN_SPEED = .10;

    /** ...and it holds still while the yield is within this of the hurdle. */
    public static final double FOREIGN_TOLERANCE = .10;

    /** ...into a return at least this far over the best of the deposit rate, the dollars abroad and the city's paper, annual. */
    public static final double HOUSEHOLD_PREMIUM = .01;

    /**
     * A holder trades on a share's value only past this either side of it
     * (EM1, 2026-10-29): it sells when the bid is over value by more, or its
     * expected return is under the best alternative by more, and it buys when
     * the ask and the return are the other side of the same band - so a quiet
     * market, every price within it, does not churn. Under BUYBACK_TOLERANCE,
     * so a company's bid for its own shares is past it and finds its sellers.
     */
    public static final double BAND = .05;

    /**
     * A company keeps this many months of its costs before it buys back:
     * operating cost and, since round 2 of 0.7.11, its debt service - the
     * interest and the principal it repaid (Companies.monthlyDebtService()).
     * Jerus: "The cash buffer counts the loan payments too."
     */
    public static final double BUYBACK_CUSHION_MONTHS = 6;

    /** Equity this far past target before a company buys back, as a share of assets. */
    public static final double OVER_TARGET = .10;

    /* =======================================================================
       AND A DEAD BAND ON THE LINE ITSELF (2026-09-13)

       "excess > 0" is a comparison of two large numbers whose difference is
       near zero, and there is a step function on the other side of it: a
       company that crosses the line by a hair does not buy back a hair's
       worth of shares, it calls BUYBACK_CUSHION_MONTHS of operating cost home
       from abroad (see the cashAvailable call below, which asks for the
       cushion whatever the programme is worth) and then spends nothing. Six
       months of payroll moves on a rounding error.

       RELATIVE, so it never needs seeding: a reform divides equity and assets
       together and leaves the ratio alone. A billionth of the balance sheet
       is six orders of magnitude above the arithmetic's own noise and far
       below anything a person could see.
       ======================================================================= */
    public static final double MIN_EXCESS = 1e-9;

    /* =======================================================================
       AND A DEAD BAND ON THE RANKING (2026-09-15)

       "best first" is not defined when the model prices everything to the
       same yield, and it can: a company valued on its dividends yields
       exactly the discount rate at fair value, the same number for every
       company in that state. The winner takes the cell's month, and a
       ranking decided by which of six copies of one number had lost its last
       bit made two twin cities different cities (DenominationCheck month 129
       on the dealer). Buyers who are indifferent are ordered by the shares on
       issue - the deepest name first - which is what a buyer with no reason
       to prefer one would do; within a billionth of a yield, relative.
       ======================================================================= */
    public static final double TIED_YIELD = 1e-9;

    /** The most a company retires in a year, as a share of what it is worth. */
    public static final double BUYBACK_PACE = .10;

    /** A company bids for its own shares up to this far over fair value, and rests its bid there; past it, it waits and the money stays in the till (round 4). */
    public static final double BUYBACK_TOLERANCE = .10;

    /* =======================================================================
       THE WORLD SELLS SHORT, AND THE CITY'S HOLDERS LEND (EM2, 2026-10-30)

       WHY. Jerus, 2026-10-29: "we need to implement short selling cause ive
       seen bubbles form in game, are that last traded is 448k but current
       bids are 4k". A share that traded once far over its value stayed there:
       every holder is a price-taker who rests its ask at the market, and the
       market was that trade; nobody could sell what they did not hold, so no
       seller with a price of his own came to the book. The world does now,
       as a participant of its own (WORLD_SHORT): where the quote stands more
       than SHORT_BAND over a share's fair value it sells shares it borrows
       from the city's long holders - the households' cells and the fund's
       market book, pro rata to what each holds - asking at that band, a limit
       order, and buys them back to cover, bidding fair value, once the quote
       is back within BAND of it.

       THE SHORT IS A POSITION AND A COLLATERAL. Sold, S shares more are short
       and INITIAL_MARGIN times the proceeds is held against them; covered, the
       collateral goes back pro rata. The register does not know: the buyer's
       holding rose as it does for any purchase, so the holdings add up to the
       shares in issue PLUS S, and a company's dividend is paid by the short on
       the S the holders were sold (Equity.payDividend()). The lent shares stay
       the lender's: kept, sellable, and paid every dividend on. The lender is
       paid a fee for them (the lending book, strikeLending()), by the world,
       a year's LENDING_FEE of what is lent at its value, more as the shares
       get hard to borrow. Nothing that moves is the world's own long.

       WHO SHORTS: the world alone, and never the bank's own shares; the
       households' cells, the fund and the desk lend or trade, they do not sell
       short. WHO LENDS: the cells and the fund's market book (never its rescue
       book), the desk and the world not.

       THE SQUEEZE AND THE RECALL. A short whose account is under
       MAINTENANCE_MARGIN of its market value covers all of it at the most it
       can pay (the break price, collateral over shares) - the margin call. A
       short that is more than the lenders hold has the difference recalled
       and covers it at the same price. Both rest as limit bids: a holder who
       sells into them is paid up to the break price.
       ======================================================================= */

    /** The world sells short only at this far over fair value; over BUYBACK_TOLERANCE, so a short never sells into a company's bid for its own shares, and past it a share's price is over what its business and money are worth by more than the fee, the dividend and the margin's risk. */
    public static final double SHORT_BAND = .20;

    /** The collateral held against a short at its sale, a multiple of the sale: the proceeds and half as much again (Regulation T). */
    public static final double INITIAL_MARGIN = 1.5;

    /** The account's equity under this share of the short's market value is a margin call (FINRA Rule 4210 for shorts): the short covers at the most it can pay. */
    public static final double MAINTENANCE_MARGIN = .30;

    /** The most of a company's outstanding shares that may be short at once. */
    public static final double MAX_SHORT_INTEREST = .20;

    /** The general fee a year on the shares lent, at their value: the market's rate is .3% to 1%. */
    public static final double LENDING_FEE = .005;

    /** The share of the lendable shares lent past which a share is hard to borrow... */
    public static final double HARD_TO_BORROW = .50;

    /** ...and the fee a year it adds at full utilisation, linearly from HARD_TO_BORROW. */
    public static final double HARD_TO_BORROW_FEE = .10;

    /* =======================================================================
       THE DESK'S OWN CAPS ON SHARES (0.7.12 round 3; Jerus: "Put them back")

       Round 1's dealer carried two, and round 2 took them out with the
       dealer's quote - the brief's mistake, which let the desk hold what its
       capital carries alone: 15.75% of capital a dollar of shares at the
       dials, so six times the bank's equity, and nothing at all for a share
       worth nothing (round 2 measured a median 131% of equity, up to 833%;
       HealthCheck's twin cities lost their bank to one company's 40% fall,
       and the held-at-25% city ran to $130B of rescue). They stand again
       BESIDE the capital limit (Bank.deskCanCarry()), and the tightest of the
       three binds the desk's bid.

       NO SOURCE BUT THE MODEL'S OWN. Round 1's javadoc gave POSITION_LIMIT
       none, and BOOK_LIMIT only the fixture it was measured on (below). They
       are a trading book's two ordinary risk limits: a SINGLE-NAME limit on
       what the desk holds of any one issuer, and an AGGREGATE limit on its
       whole book, both set as shares of the bank's capital. A bank's own
       risk committee sets those numbers; no regulator publishes them. The
       nearest published figure is Basel's large-exposures rule, at most 25%
       of Tier 1 capital in one counterparty (BCBS, 2014) - a coincidence of
       size with the single-name cap, not its source.

       ROUND 1 DIFFERED IN ONE WAY, stated so nobody reads this as a restore
       to the letter: its hard stop in one company was CAPACITY (2) times
       POSITION_LIMIT, 50% of equity, because POSITION_LIMIT was also the
       scale its quote's PRESSURE read. The quote is gone, so the cap is the
       limit itself - 25%, as Jerus's words give it.

       Both are measured at FAIR VALUE, as round 1's were: the holding, and
       the book, at what the register says a share is worth - so a share the
       market has marked to nothing is still counted at its worth, and a
       collapsed company cannot be bought whole for nothing.

       THEY STOP THE BID, and in round 3 that was all they did, as round 1's
       ("past it, it stops buying"): what the desk already held stayed when
       the bank's equity fell or the holding's fair value rose, asked at fair
       value plus half the spread like the rest of its inventory. Measured on
       the eight default runs, a run's median book was 42-94% of the bank's
       equity at fair value (51% the median of the eight) and its largest
       holding 25-83% (30%); on two of the eight held-at-25% runs, whose banks
       ran down under what they held, a median book of 961% and 224%.

       ...AND WHAT IS OVER THEM IS OFFERED AT FAIR VALUE (0.7.12 round 4;
       Jerus: "A desk over its caps lists the part over the cap for sale at
       fair value, and the listing rests until someone buys it. There is no
       forced sale at a loss and no new number.") At the step, before anybody
       else posts, the desk works out what it holds over each cap, both read
       at fair value on the bank's equity as it stands (deskExcess()): in one
       company, what is over POSITION_LIMIT; over the book, what is over
       BOOK_LIMIT, SPREAD PRO RATA over its holdings by their value at fair
       value - the smallest rule that names no company first. A holding over
       both offers the LARGER of its two excesses, never the two added. That
       part is asked AT FAIR VALUE, never under it, and the rest of what it
       holds at fair value plus half the spread as before; both good for the
       month, withdrawn at the next step and posted again from that month's
       view, as an unfilled sale is. A share the register has at or below
       the valuation floor adds nothing to the book at fair value, so it makes no excess;
       the desk posts nothing at all in such a company, as before, and holds
       it at its mark until its fair value comes back. A desk that is not
       posting (no capital to trade with) offers nothing, as before.
       ======================================================================= */

    /** The most of the bank's equity the desk holds in any one company's shares, at fair value: a trading book's single-name limit (see above). Round 1's, restored. */
    public static final double POSITION_LIMIT = .25;

    /**
     * ...and in all companies' together: the book's aggregate limit.
     * Round 1's, restored, with its measurement: seven companies at a quarter
     * each, twice over, is a trading book three and a half times the bank's
     * capital; the fixture bank in SaveFileCheck, with $62M of capital, took
     * $28M of mills off the world at a tenth a month, funded it wholesale at
     * 8%, earned no dividend on it and was dead by month 119. Half its
     * capital, marked down by half, is a quarter of it gone - survivable.
     */
    public static final double BOOK_LIMIT = .50;

    /** A share costing more than this share of the city's average monthly wage splits (SX1). */
    public static final double SPLIT_AT = .25;

    /** A share costing less than this fraction of the average monthly wage consolidates (SX1). */
    public static final double CONSOLIDATE_BELOW = .0025;

    /**
     * The least a share may be worth before the market treats the company as
     * worthless. A MONEY CONSTANT, seeded by a reform (seedConstants()): a
     * fair value pinned at an unseeded floor is wrong by the ratio of the two
     * units after a reform, and the desk's capacity with it - measured on
     * DenominationCheck's long section, a seven per cent gap on one month's
     * dealing, 2026-09-12.
     */
    public static final double MIN_FAIR = PriceLevel.atFounding(1e-9);

    /** The founding-money floor in the current unit. See MIN_FAIR. */
    private double minFair = MIN_FAIR;

    /* =======================================================================
       WHAT COUNTS AS A DEALER HAVING CAPITAL (2026-09-13)

       A bank wound down to zero equity does not report zero, it reports a
       few hundred picodollars either side of it, and a market that opened on
       the sign of that difference opened in one of two twin cities and not
       the other. A THOUSAND DOLLARS - one share at the founding price: "the
       desk has capital to take a position with". Seeded, because it is money.
       Since round 2 of 0.7.12 it decides only whether the DESK posts; the
       book is open to everybody else whatever the bank's state.
       ======================================================================= */

    /** The least equity a bank's desk needs to post a market, founding thousands: a thousand dollars, Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double MIN_DEALER_EQUITY = 1.0 * PriceLevel.FACTOR;

    /** The same floor in today's money. See MIN_DEALER_EQUITY. */
    private double minDealerEquity = MIN_DEALER_EQUITY;

    /** Household cash below this founding amount does not start or continue a trade. */
    private static final double HOUSEHOLD_CASH_DUST = 1e-12;
    private double householdCashDust = HOUSEHOLD_CASH_DUST;

    /** Restores the arithmetic floor in the denomination's current unit. */
    void seedMoneyTolerance(double unit) { householdCashDust = HOUSEHOLD_CASH_DUST / unit; }

    /** Re-seeds the floors at a given unit. See Denomination. */
    public void seedConstants(double unit) {
        double u = unit > 0 ? unit : 1;
        minFair = MIN_FAIR / u;
        minDealerEquity = MIN_DEALER_EQUITY / u;
    }

    /** Whether the bank has capital enough to make a market at all. */
    private boolean hasDealerCapital(Bank bank) {
        return bank != null && bank.getBranches() > 0 && !bank.isInsolvent() && bank.equity() > minDealerEquity;
    }

    /* ------------------------------- the participants, on the book ------------------------------- */

    /** The bank's trading desk. */
    public static final String DESK = "bank";
    /** The world's investors. */
    public static final String WORLD = "world";
    /** The world's short seller (EM2): a participant of its own, so a short and the world's long never trade with each other, and never a cell's name (no BondMarket.CELL prefix). */
    public static final String WORLD_SHORT = "world, short";
    /** The month's leavers, selling on the way out. */
    public static final String EMIGRANTS = "emigrants";
    /** One household cell: this, then its key (the bond market's prefix, deliberately). */
    public static final String CELL = BondMarket.CELL;
    /** The city's fund, by its rule (0.7.14; TreasuryFund) - the bond market's name, deliberately. */
    public static final String FUND = BondMarket.FUND;
    /** ...and by the player's hand: its own name, so the two never trade with each other and the hand's sale can reach the rescue book. */
    public static final String FUND_HAND = BondMarket.FUND_HAND;
    // A company buying its own shares back posts under its own name (Equity.COMPANIES[c]).

    /** True for either of the fund's names. */
    static boolean isFund(String who) { return FUND.equals(who) || FUND_HAND.equals(who); }

    /* ------------------------------- the state ------------------------------- */

    private final int n = Equity.COMPANIES.length;
    private OrderBook[] books = new OrderBook[n];
    private final double[] fair = new double[n];     // the register's reckoning, per share, struck at the step
    /**
     * What fair value was struck on, per company, at the step and saved (EM1):
     * its money past the cushion and investment reserve (total, never under nothing), its net income
     * over the last year (total) and what its money earns it a year (total).
     * They are the inputs the holders read their return from (expectedReturn()),
     * so a step is not a function of the state it ends in without them.
     */
    private final double[] spare = new double[n], earnings = new double[n], moneyIncome = new double[n];
    /* This month's leavers' shares still offered: held abroad by the register, sold by EMIGRANTS. */
    /** Persistent secured departures use a distinct fill identity, with the existing emigrant counter class (HT1). */
    public static final String TAX_EMIGRANTS = "tax-emigrants";
    private final double[] taxEmigrantsGross = new double[n], taxEmigrantsRetained = new double[n];
    public double getTaxEmigrantsGross(int c) { return taxEmigrantsGross[c]; }
    public double getTaxEmigrantsRetained(int c) { return taxEmigrantsRetained[c]; }
    public double getTaxEmigrantsNet(int c) { return taxEmigrantsGross[c] - taxEmigrantsRetained[c]; }
    private final double[] emigrantShares = new double[n];
    /** What each company's buyback bid may still spend, money; the rest of its month's programme. */
    private final double[] buybackBudget = new double[n];
    /**
     * Shares today per share at the founding, per company: the product of
     * every split and consolidation - what makes a price HISTORY possible
     * (pricePerFoundingShare()).
     */
    private final double[] splitFactor = new double[n];
    private boolean deskOpen;

    // this month, cash unless it says shares; cleared by startMonth()
    private final double[] soldToHouseholds = new double[n];      // desk -> cells
    private final double[] boughtFromHouseholds = new double[n];  // cells -> desk
    private final double[] soldAbroad = new double[n];            // desk -> the world
    private final double[] boughtFromAbroad = new double[n];      // the world or emigrants -> desk
    private final double[] emigrantsPaid = new double[n];         // emigrants, from anybody
    private final double[] buybackToHouseholds = new double[n];   // cells -> the company
    private final double[] buybackToDesk = new double[n];         // desk -> the company
    private final double[] buybackAbroad = new double[n];         // the world or emigrants -> the company
    private final double[] householdsBoughtAbroad = new double[n];// the world or emigrants -> cells
    private final double[] householdsSoldAbroad = new double[n];  // cells -> the world
    private final double[] betweenHouseholds = new double[n];     // cell -> cell
    // ...and the city's fund (0.7.14): a pool, so what crosses is with the cells and the world
    private final double[] fundBoughtFromHouseholds = new double[n]; // cells -> the fund
    private final double[] fundBoughtAbroad = new double[n];      // the world or emigrants -> the fund
    private final double[] fundSoldToHouseholds = new double[n];  // the fund -> cells
    private final double[] fundSoldAbroad = new double[n];        // the fund -> the world
    private final double[] volume = new double[n];                // shares
    private final double[] split = new double[n];                 // this month's split factor, 0 if none
    private final int[] betweenHouseholdsTrades = new int[n];
    private double ownBoughtThisMonth, ownSoldThisMonth;          // the bank's own shares, for the pace
    private double fundLimitAsked;                                // the shares the rule asked this month past its limit (RB1), a month's figure, not saved
    private final double[] fundLimitAskedOf = new double[n];      // ...and of each company (RB3), a month's figure, not saved

    /* ---- the shorts (EM2): the world's position in each company, the account behind it, and who lends it ---- */
    /** Whether the world sells short at all: on, the default; the checks and -Dplaytest.shorts=off switch it off to see the market without it. */
    private boolean shortSelling = true;
    /** Shares the world has sold short, per company: the S of the rule. Saved with the rest of the short (Exchange.State). */
    private final double[] shortShares = new double[n];
    /** The collateral held against them, money: INITIAL_MARGIN times each sale, released pro rata as they are covered. */
    private final double[] shortCollateral = new double[n];
    /** Of the shares short, those the cells lend and those the fund's market book lends: struck at the step and again at each fill of a short. */
    private final double[] lentCells = new double[n], lentFund = new double[n];
    /** The quote of the last step's books before it withdrew them (the fee is charged on it), per company with a short. */
    private final double[] quoteBefore = new double[n];
    /** The month's lending fee, money, by who was paid: this month's, cleared by startMonth(). */
    private final double[] feeToCells = new double[n], feeToFund = new double[n];
    /**
     * What a company with no shares in issue took away from the world this month (LF1c), money at the month-end quote, for MoneyAudit: the world's own
     * shares in it, wiped for nothing ("+ desk WorldSharesWiped", a valuation in the city's favour, as the bank resolution's owners wiped abroad),
     * and the short it had open there, closed for nothing, the world keeping what it was paid ("- desk ShortClosedForNothing", a valuation
     * against the city: its holders' claim on the world's short is gone). Cleared by startMonth(); not saved, as the resolution's figure is not:
     * the audit that reads it is struck in the month that made it.
     */
    private double worldSharesWiped, shortClosedForNothing;
    /** What a load read of the short's dividends over the city's life, per company, until attach() hands it to the register (EM2). Null when nothing waits. */
    private double[] restoredShortPays;
    /** Over the city's life: shares sold short and their value, covered and their value, company-months an ask was posted and a short was open, margin calls and recalls, fees paid. */
    private double lifeShortSold, lifeShortSoldValue, lifeShortCovered, lifeShortCoveredValue, lifeLendingFees;
    private int lifeShortAsks, lifeShortMonths, lifeMarginCalls, lifeRecalls;

    // the last step's books, all companies, and over the city's life - for the screens and the playtest
    private double lastPostedSellValue, lastFilledValue;
    private int lastSellsPosted, lastSellsWaited, lastTrades;
    private double lifetimeVolume, lifePostedSellValue, lifeFilledValue, lifeBetweenHouseholds, lifeTurnover;
    private double lifeEmigrantsOffered, lifeEmigrantsPaid;
    private int lifeSellsPosted, lifeSellsWaited, lifeTrades, lifeBetweenHouseholdsTrades;

    /** Who the book settles against, set at the step and read by every fill until the next. */
    private Equity register;
    private HouseholdBalance households;
    private Bank dealer;
    private Companies companies;
    private int month;
    /** The city's fund (0.7.14), attached at the founding and on the load path; null in a fixture with none. */
    private TreasuryFund fund;
    /** What the fund's bonds are worth at this step, for its 70/30 (BondMarket.valueHeld()). */
    private double fundBondsValue;

    /** The city's fund, which posts on the book by its rule and its hand (0.7.14). */
    public void attachFund(TreasuryFund fund) { this.fund = fund; }

    public Exchange() {
        for (int c = 0; c < n; c++) books[c] = new OrderBook(Equity.COMPANIES[c]);
        java.util.Arrays.fill(fair, Equity.FOUNDING_PRICE);
        java.util.Arrays.fill(splitFactor, 1);
    }

    /** Clears the month's flows, in this month. Before anything trades - the households' waterfall sells into the book before the step. */
    public void startMonth(int month) {
        this.month = month;
        startMonth();
    }

    /** Clears the month's flows. */
    public void startMonth() {
        for (int c = 0; c < n; c++) {
            soldToHouseholds[c] = 0; boughtFromHouseholds[c] = 0;
            soldAbroad[c] = 0; boughtFromAbroad[c] = 0; emigrantsPaid[c] = 0;
            taxEmigrantsGross[c] = taxEmigrantsRetained[c] = 0;
            buybackToHouseholds[c] = 0; buybackToDesk[c] = 0; buybackAbroad[c] = 0;
            householdsBoughtAbroad[c] = 0; householdsSoldAbroad[c] = 0; betweenHouseholds[c] = 0;
            fundBoughtFromHouseholds[c] = 0; fundBoughtAbroad[c] = 0; fundSoldToHouseholds[c] = 0; fundSoldAbroad[c] = 0;
            volume[c] = 0;
            split[c] = 0;
            betweenHouseholdsTrades[c] = 0;
            feeToCells[c] = 0; feeToFund[c] = 0;
        }
        worldSharesWiped = shortClosedForNothing = 0;
        ownBoughtThisMonth = 0;
        ownSoldThisMonth = 0;
    }

    /* =====================================================================
       THE PRICES
       ===================================================================== */

    /**
     * A SHARE'S PRICE IS ITS QUOTE (EM2, 2026-10-30): the middle of its book
     * while an uncrossed bid and ask both rest; a crossed book uses the last
     * trade, or fair value before its first (RS1), since no midpoint clears;
     * with one side empty, the last trade -
     * never over the ask that stands, nor under the bid; with neither, the
     * last trade; and fair value before the first trade, held the same way
     * inside a side that stands.
     *
     * WHY. It was the last trade, and one print far over the book stayed the
     * price for as long as nobody traded. Jerus, 2026-10-29: "share price
     * should reflect mid price, and if no ask or bid then last traded", over
     * a book where "last traded is 448k but current bids are 4k". On main's
     * default playtest Business Services stood 231 months with its last trade
     * over ten times its best bid, 167 of them in a row, at worst 18.80 over a
     * bid of .0104 with fair value .0103: the asks rested at the last trade,
     * because a seller who takes the market rests at the price, and the price
     * was that trade. The middle of such a book is still 900 times its value,
     * so the quote is held inside a side that stands, and a short seller's
     * ask near value (EM2's shorts) is what brings it down. Every reader of
     * the price reads the quote - trading, the households, the world, the
     * bank's strike, the marks; what is about trades (hasTraded(), the age of
     * the last trade) reads the book's last trade.
     */
    public double price(int c) {
        double bid = books[c].bestBid(), ask = books[c].bestAsk();
        boolean hasBid = bid > 0, hasAsk = ask > 0;
        double last = books[c].lastPrice();
        double base = last > 0 ? last : fair[c];
        // A self-trade restriction can leave crossing orders: their midpoint is no market (RS1).
        if (hasBid && hasAsk) return bid > ask ? base : (bid + ask) / 2;
        if (hasAsk) return Math.min(base, ask);
        if (hasBid) return Math.max(base, bid);
        return base;
    }

    /** True when the quote is the book's last trade as it stands: no side resting that sets or bounds it (EM2) - the one quote that can grow stale. */
    public boolean quoteIsLastTrade(int c) {
        if (!hasTraded(c)) return false;
        double bid = books[c].bestBid(), ask = books[c].bestAsk(), last = books[c].lastPrice();
        boolean hasBid = bid > 0, hasAsk = ask > 0;
        if (hasBid && hasAsk) return bid > ask;
        if (hasAsk) return last <= ask;
        if (hasBid) return last >= bid;
        return true;
    }

    /**
     * What a share's price is made of now, in words, for the caption beside it (EM2): "the middle of the bid and the ask" while both rest uncrossed;
     * a crossed book says so and uses the last trade or fair value (RS1);
     * with one side standing the last trade "held inside the ask" or "held over the bid"; with neither "the last trade"; and fair value,
     * the same way, before the first trade. The screens put "the quote: " in front of it; the rule is price()'s.
     */
    public String quoteWords(int c) {
        boolean hasBid = books[c].bestBid() > 0, hasAsk = books[c].bestAsk() > 0;
        String base = books[c].lastPrice() > 0 ? "the last trade" : "fair value";
        if (hasBid && hasAsk) return books[c].bestBid() > books[c].bestAsk()
                ? base + ": the book is crossed" : "the middle of the bid and the ask";
        if (hasAsk) return base + ", held inside the ask";
        if (hasBid) return base + ", held over the bid";
        return books[c].lastPrice() > 0 ? base : base + ": nothing has traded";
    }

    /** The book's last trade, or NaN before the first: what the screens show beside the quote (EM2). */
    public double lastTrade(int c) { return books[c].lastPrice(); }

    /** True once a share of this company has traded on the book. */
    public boolean hasTraded(int c) { return books[c].lastPrice() > 0; }

    /**
     * WHAT THE CITY'S HOLDING OF A SHARE IS MARKED AT (0.7.48, C4): its quote
     * while that is current, and fair value once the quote is a last trade
     * older than STALE_MARK_MONTHS - a price nobody has paid for a year says
     * nothing about what the fund holds (city2400 held nine companies at
     * trades 22 to 34 months old, Mining at 1.644 against a fair value of
     * .000592). The fund's worth, its transfer, the rescue book and the
     * warrants read it. A quote set by a bid and an ask that both rest, or
     * held inside one, is current however old the last trade (EM2's ★1):
     * somebody stands ready to trade there now.
     */
    public double cityMark(int c)   { return markedAtFair(c) ? fair[c] : price(c); }

    /** ...true when that is fair value: a quote that is the last trade, older than STALE_MARK_MONTHS. */
    public boolean markedAtFair(int c) {
        return quoteIsLastTrade(c) && month - books[c].lastTradeMonth() > STALE_MARK_MONTHS;
    }

    /** The register's reckoning of a share, struck at the step: its money past the cushion and reserve at face and its earnings capitalised (Equity.fairValue(), EM1). */
    public double fair(int c)        { return fair[c]; }

    /** ...true when that is the exchange's valuation floor, which a company whose book and record are gone sits at (BO1: the owner family's broke rule). */
    public boolean atFloor(int c)    { return fair[c] <= valuationFloor(); }

    /**
     * One floor for valuation and worthless-company classification (CBK3).
     * The register's real-price anchor can move above the venue's nominal
     * floor. A presentation epsilon must never trigger repeated consolidations.
     * Package-private for the checks (LP1: DenominationCheck sets a fair value a hair over it and asks whether it is still the floor).
     */
    double valuationFloor() {
        return register == null ? minFair : Math.max(minFair, register.noValue());
    }

    /** Sets a company's fair value as a step would have struck it, for the checks (LP1: DenominationCheck puts one a hair over the floor and asks whether it still trades). */
    void setFairForCheck(int c, double value) { fair[c] = value; }

    /** A company's money past its cushion and investment reserve at the last step, total: its till, its dollars abroad and its bonds, less six months of its costs and its committed investment, never under nothing (EM1, R3b-R). */
    public double spareOf(int c)       { return spare[c]; }
    /** ...its net income over the last year, total: what its business earned, after tax (EM1). */
    public double earningsOf(int c)    { return earnings[c]; }
    /** ...and what its money earned it over the last year, total: deposit interest, the coupon on its dollars abroad (after its tax) and its bonds' coupons, the month's twelve times (EM1, HD2). */
    public double moneyIncomeOf(int c) { return moneyIncome[c]; }

    /** The money past the cushion a share carries in its fair value: the spare over the shares in issue; none until the company is valued on its record (EM1). */
    public double fairSpare(int c) {
        if (register == null || !register.valuedOnRecord(c)) return 0;
        double shares = register.getShares(c);
        return shares > 0 ? spare[c] / shares : 0;
    }

    /**
     * A share's expected return at a price, annual: its earnings plus what its
     * money earns, over its price (EM1) - the yardstick every holder reads,
     * against the other shares, the deposit rate, the dollars abroad and the
     * city's paper. Nothing with no price or no shares.
     */
    public double expectedReturn(int c, double price) {
        if (register == null || !(price > 0)) return 0;
        double shares = register.getShares(c);
        return shares > 0 ? (earnings[c] + moneyIncome[c]) / (price * shares) : 0;
    }

    /** The best bid resting, or NaN with none. */
    public double bestBid(int c)     { return books[c].bestBid(); }
    /** The best ask resting, or NaN with none. */
    public double bestAsk(int c)     { return books[c].bestAsk(); }

    /** What the desk carries a share at: the last trade or fair value, whichever is lower - a dealer does not mark its own book up on a price nobody has paid. */
    public double mark(int c)        { return Math.min(price(c), fair[c]); }

    /** The book a company's shares trade on. */
    public OrderBook bookOf(int c)   { return books[c]; }

    /** True while the bank's desk has capital to post on the book (hasDealerCapital()); the book is open to everybody else regardless. */
    public boolean isOpen()          { return deskOpen; }

    /**
     * Whether a company would sell new shares at today's price: not while the
     * market has them under fair value by more than the tolerance. A company
     * priced at half what it is worth borrows for its plan instead of giving
     * half of it away (Real Estate, measured on the dealer: 54,000 shares to
     * thirty million and back).
     */
    public boolean quoteSupportsIssue(int c) {
        return price(c) >= fair[c] * (1 - BUYBACK_TOLERANCE);
    }

    /** Dividend yield, annual, at a price: the dividend the register says it actually pays (Equity.dividendPerShareAnnual(), since 0.7.12 round 2). */
    public double yieldAt(Equity register, int c, double price) {
        return price > 0 ? register.dividendPerShareAnnual(c) / price : 0;
    }

    /** What the desk holds, at its mark: the bank's securities line. */
    public double markToMarket(Equity register) {
        double total = 0;
        for (int c = 0; c < n; c++) total += Math.max(0, register.getDealerShares(c)) * mark(c);
        return total;
    }

    /** What the city's households hold, at the price. */
    public double marketValueOfHouseholds(Equity register, HouseholdBalance households) {
        double total = 0;
        for (int c = 0; c < n; c++) total += households.sharesHeld(c) * price(c);
        return total;
    }

    public double marketCap(Equity register, int c) { return register.getOutstanding(c) * price(c); }

    /** The desk's bid capacity in this company now, shares: what its capital carries (Bank.deskCanCarry()), and of its own shares what it holds over target at the pace. */
    public double deskCanBuy(Equity register, int c) {
        if (dealer == null || !hasDealerCapital(dealer) || register.getShares(c) <= 0 || atFloor(c)) return 0;
        double bid = fair[c] * (1 - SPREAD / 2);
        return deskCapacity(register, c, bid);
    }

    /* =====================================================================
       THE MONTH
       ===================================================================== */

    /** What the month's trading needs to know about a company that is not on the register. */
    public interface Companies {
        /** The city's average monthly wage, in the quote's money unit; no paid jobs means no wage band yet. */
        default double averageMonthlyWage() { return 0; }
        /** Cash in the company's till, after anything it can bring home for this. */
        double cashAvailable(int company, double wanted);
        /** ...and what is in its till now, bringing nothing home: what a resting buyback bid may still pay. */
        double till(int company);
        /** Debits the company's till for a buyback. */
        void payBuyback(int company, double cash);
        double assets(int company);
        double equity(int company);
        double monthlyOperatingCost(int company);
        /**
         * ...and what its debt costs it a month: the interest on its
         * statement and the principal it repaid (0.7.11, round 2). The
         * cushion counts it with the operating cost, because a payment is
         * money out of the till as surely as a wage.
         */
        double monthlyDebtService(int company);
        /** Money committed to investment still to pay for, beside the operating cushion (R3b-R). */
        default double reserved(int company) { return 0; }
        /**
         * ...and the money it holds, at face (EM1): its till, its dollars
         * abroad and the other sectors' bonds. A share's fair value counts
         * what is past the cushion of it as it is. Nothing in a fixture that
         * says nothing, so that fixture's companies hold no money to value.
         */
        default double money(int company) { return 0; }
        /** ...and what that money earns it a year at the month's rates: deposit interest, the coupon on its dollars abroad after its tax (on its statement since HD2, taken out of the earnings) and its bonds' coupons - so not in the earnings the business is valued on (EM1). */
        default double moneyIncome(int company) { return 0; }
    }

    /** What a company keeps in its till before it buys back or counts its money spare: BUYBACK_CUSHION_MONTHS of its operating cost and its debt service (0.7.11, round 2). */
    private double cushion(int c) {
        return BUYBACK_CUSHION_MONTHS * (Math.max(0, companies.monthlyOperatingCost(c))
                + Math.max(0, companies.monthlyDebtService(c)));
    }

    /**
     * The exchange's step: last month's orders withdrawn, every share valued,
     * and every participant's orders posted - the desk, the emigrants, the
     * world, the companies, the household cells - then the splits, and the
     * bank's mark.
     *
     * @param book        each company's book equity, register order
     * @param depositRate what the bank pays savers, annual
     */
    public void takeMonth(Equity register, HouseholdBalance households, Bank bank,
                          Companies companies, double[] book, double worldRate,
                          double depositRate, int month) {
        takeMonth(register, households, bank, companies, book, worldRate, depositRate, month, 0, 0);
    }

    /** ...with what the city's fund's bonds are worth this month (0.7.14); no yield on the city's paper (a fixture with none). */
    public void takeMonth(Equity register, HouseholdBalance households, Bank bank,
                          Companies companies, double[] book, double worldRate,
                          double depositRate, int month, double fundBondsValue) {
        takeMonth(register, households, bank, companies, book, worldRate, depositRate, month, fundBondsValue, 0);
    }

    /**
     * ...with what the city's fund's bonds are worth this month (0.7.14), for
     * its mix: the rule and then the hand's buys post last, after households
     * (postFund()); hand sales post early (RS1). Also what the city's paper the
     * households hold yields, annual (EM1), one of the alternatives a share's
     * expected return is read against.
     */
    public void takeMonth(Equity register, HouseholdBalance households, Bank bank,
                          Companies companies, double[] book, double worldRate,
                          double depositRate, int month, double fundBondsValue, double paperYield) {
        this.fundBondsValue = Math.max(0, fundBondsValue);
        attach(register, households, bank, companies, month);

        /* ---- the orders of last month go, and the sellers who waited are counted ---- */
        lastPostedSellValue = lastFilledValue = 0;
        java.util.Arrays.fill(lastDeskBound, 0);
        lastSellsPosted = lastSellsWaited = lastTrades = 0;
        // ...the player's among them, each closed with what it filled and what lapsed (0.7.39).
        if (fund != null) fund.closePosted(false);
        for (int c = 0; c < n; c++) {
            OrderBook b = books[c];
            quoteBefore[c] = shortShares[c] > 0 ? price(c) : 0;
            b.withdrawAll();
            noteBook(c, b);
            b.startMonth();
            buybackBudget[c] = 0;
        }

        /* ---- every share valued, on the inputs struck here and saved (EM1) ---- */
        for (int c = 0; c < n; c++) {
            if (register.getShares(c) <= 0) {
                fair[c] = register.foundingPrice(); emigrantShares[c] = 0;
                spare[c] = earnings[c] = moneyIncome[c] = 0;
                // ...a company with no shares left has nothing to be short of: the short is closed (EM2), keeping what it was paid, and
                // the shares it sold go with the company (LF1): they were never in issue, and a later listing held them on top of the founders'.
                if (shortShares[c] > OrderBook.DUST) cancelShortHeld(c);
                shortShares[c] = shortCollateral[c] = lentCells[c] = lentFund[c] = 0;
                continue;
            }
            // ...the bank's money is its business and a fixture with no companies holds none: nothing past a cushion.
            boolean holdsMoney = this.companies != null && c != Equity.BANK;
            spare[c] = holdsMoney ? Math.max(0, this.companies.money(c) - cushion(c) - this.companies.reserved(c)) : 0;
            earnings[c] = register.getTrailingIncome(c);
            moneyIncome[c] = holdsMoney ? this.companies.moneyIncome(c) : 0;
            fair[c] = Math.max(valuationFloor(), register.fairValue(c, book[c], spare[c], worldRate));
            emigrantShares[c] = households == null ? 0
                    : Math.max(0, Math.min(households.getSharesTakenAway(c) - households.departingTaxShares(c),
                            register.getForeignShares(c) - register.foreignTaxShares(c)));
        }
        deskOpen = hasDealerCapital(bank);
        // ...the lending book struck and its fee paid on the shares as the last step left them (EM2), before anybody posts.
        strikeLending();

        /* ---- and the orders, in the order they rest ---- */
        if (deskOpen) postDesk();
        postFundOverLimit();
        postFundHandSales();
        postEmigrants();
        postWorld(worldRate);
        postCompanies();
        postWorldPrice();
        postShorts();
        postOwners();
        postHouseholds(depositRate, worldRate, paperYield);
        postFund();

        splitWhatNeedsIt();
        if (bank != null) bank.markSecurities(markToMarket(register));
    }

    /**
     * Who the book settles against from now until the next step. Game wires
     * it at the founding and on the load path too, because a household short
     * of money sells into the saved book before the city's first step.
     */
    public void attach(Equity register, HouseholdBalance households, Bank bank, Companies companies, int month) {
        this.register = register;
        this.households = households;
        this.dealer = bank;
        if (companies != null) this.companies = companies;
        this.month = month;
        handShortPaysToRegister();
    }

    /**
     * What the short has paid at the dividends over the city's life is the register's (Equity.getLifetimeShortPays()) and is saved here with the
     * rest of the short (EM2): a load reads it into restoredShortPays, and the register - which restore() is not given - gets it at the first
     * attach() after, which Game's load path makes at once. Nothing waiting, nothing to hand.
     */
    private void handShortPaysToRegister() {
        if (restoredShortPays == null || register == null) return;
        for (int c = 0; c < n; c++) register.setLifetimeShortPays(c, restoredShortPays[c]);
        restoredShortPays = null;
    }

    /** Adds a book's month, as the step closed it, to the market's record. */
    private void noteBook(int c, OrderBook b) {
        double value = price(c);
        lastPostedSellValue += b.postedSell() * value;
        lastFilledValue += b.filledSell() * value;
        lastSellsPosted += b.sellsPosted();
        lastSellsWaited += b.sellsWaited();
        lastTrades += b.trades();
        lifePostedSellValue += b.postedSell() * value;
        lifeFilledValue += b.filledSell() * value;
        lifeSellsPosted += b.sellsPosted();
        lifeSellsWaited += b.sellsWaited();
        lifeTrades += b.trades();
        lifeTurnover += b.turnover();
    }

    /* ---------------------------------- the desk ---------------------------------- */

    /** The desk makes a market around fair value, within its capital; its own shares only by its capital policy. */
    private void postDesk() {
        double[] excess = deskExcess(register);
        java.util.Arrays.fill(lastExcessOffered, 0);
        for (int c = 0; c < n; c++) {
            if (register.getShares(c) <= 0 || atFloor(c)) continue;
            double bid = fair[c] * (1 - SPREAD / 2), ask = fair[c] * (1 + SPREAD / 2);
            double buy = deskCapacity(register, c, bid);
            // Which limit held the bid (round 3), counted for the playtest.
            if (c != Equity.BANK && dealer != null) {
                double[] limits = deskLimits(register, c, bid);
                int k = 0;
                for (int i = 1; i < limits.length; i++) if (limits[i] < limits[k]) k = i;
                lastDeskBound[k]++;
                lifeDeskBound[k]++;
            }
            if (buy > OrderBook.DUST) submit(c, DESK, OrderBook.Side.BUY, bid, buy);
            double sell = deskHolding(c);
            // What is over its caps at fair value first (round 4), the rest at the ask.
            double over = c == Equity.BANK ? 0 : Math.min(sell, excess[c]);
            if (over > OrderBook.DUST) {
                submit(c, DESK, OrderBook.Side.SELL, fair[c], over);
                lastExcessOffered[c] = over;
                lifeExcessOffered += over * fair[c];
            }
            if (sell - over > OrderBook.DUST) submit(c, DESK, OrderBook.Side.SELL, ask, sell - over);
        }
    }

    /**
     * What the desk holds over its caps, shares, company by company (round
     * 4): the larger of what is over POSITION_LIMIT in that company and its
     * pro-rata part, by value at fair value, of what the book is over
     * BOOK_LIMIT - both on the bank's equity as it stands. Never more than it
     * holds; nothing in its own shares or in a share at the valuation floor.
     */
    public double[] deskExcess(Equity register) {
        double[] out = new double[n];
        if (dealer == null || register == null) return out;
        double equity = Math.max(0, dealer.equity());
        double book = bookAtFair(register);
        // A book at its cap to the last digit is over it by none (DK1): held less cap, resolved as the room is.
        double madeOf = bankMadeOf();
        double bookOver = Math.max(0, resolvedRoom(book, BOOK_LIMIT * equity, BOOK_LIMIT * madeOf));
        for (int c = 0; c < n; c++) {
            double held = Math.max(0, register.getDealerShares(c));
            if (c == Equity.BANK || !(held > 0) || atFloor(c)) continue;
            double atFair = held * fair[c];
            double overPosition = Math.max(0, resolvedRoom(atFair, POSITION_LIMIT * equity, POSITION_LIMIT * madeOf)) / fair[c];
            double overBook = book > 0 ? held * bookOver / book : 0;
            out[c] = Math.min(held, Math.max(overPosition, overBook));
        }
        return out;
    }

    /** What the desk offered over its caps at the last step, shares (round 4). */
    private final double[] lastExcessOffered = new double[n];
    /** ...and over the city's life, at fair value when offered, and what of it sold, at the price paid. */
    private double lifeExcessOffered, lifeExcessSold;
    public double getLastExcessOffered(int c)   { return lastExcessOffered[c]; }
    public double getLifeExcessOffered()        { return lifeExcessOffered; }
    public double getLifeExcessSold()           { return lifeExcessSold; }

    /** What of the desk's excess still rests on the book, at fair value, in one company - its asks at fair value (round 4); the Bank tab's figure. */
    public double deskExcessOnOffer(int c) {
        double total = 0;
        for (OrderBook.Order o : books[c].asks()) if (DESK.equals(o.who()) && isExcessPrice(c, o.price())) total += o.quantity() * o.price();
        return total;
    }
    /** ...in every company. */
    public double deskExcessOnOffer() {
        double total = 0;
        for (int c = 0; c < n; c++) total += deskExcessOnOffer(c);
        return total;
    }
    /** An ask of the desk's at fair value, not at its ask half a spread over: the excess. */
    private boolean isExcessPrice(int c, double price) {
        return price <= fair[c] * (1 + SPREAD / 4);
    }

    /**
     * What the desk can buy at this price, shares: of another company, what
     * its bank's capital carries at the weight its book gives the desk
     * (Bank.deskCanCarry(), the inventory at the mark) and never more than
     * is not already its own; of the bank's own, what the bank holds over its
     * target (Bank.buybackRoom()) at the buyback pace, only while its record
     * is neither new nor bad and it buys back at all.
     *
     * AT THE MARK ITS OWN PURCHASE LEAVES (round 2): a share bought at this
     * price is the book's last trade, so the desk carries it at the lower of
     * that price and fair value - not at the mark before it traded. A desk
     * bidding under fair value on a book that had never traded would
     * otherwise count the gap as a gain its first fill takes back, and end
     * the month under its target (BankCheck 17).
     */
    private double deskCapacity(Equity register, int c, double price) {
        if (dealer == null || !(price > 0)) return 0;
        if (c == Equity.BANK) {
            if (!ownSharesTrade(register) || !dealer.buysBackOwnShares()) return 0;
            double pace = Math.max(0, BUYBACK_PACE / 12 * register.getShares(c) - ownBoughtThisMonth);
            // Own-share buybacks also subtract capital requirements from equity: no dust print at target (RS1).
            double room = resolvedSpare(markToMarket(register));
            if (!(room > 0)) return 0;
            // ...and never so many that the city's warrants pass Bank.WARRANT_MAX_SHARE of what is left (REV-FWR1 5): read at every fill.
            return Math.min(Math.min(pace, room / price), dealer.retireRoom(register.getShares(c)));
        }
        double[] limits = deskLimits(register, c, price);
        double most = limits[0];
        for (double v : limits) most = Math.min(most, v);
        return Math.max(0, most);
    }

    /** Which of the desk's limits binds its bid: capital, position, book, float or stable cash. */
    public static final int BOUND_CAPITAL = 0, BOUND_POSITION = 1, BOUND_BOOK = 2, BOUND_FLOAT = 3, BOUND_STABLE = 4;

    /**
     * The desk's five limits in another company's shares at this price,
     * shares, in BOUND_ order (round 3): what its capital carries (0.7.8), its
     * room under POSITION_LIMIT in this company and under BOOK_LIMIT over all
     * of them, both at fair value, what is not already its own, and stable
     * cash left after reserves and hot deposits. The last is separate from
     * capital so a posted bid can record when this cash rule actually bites.
     */
    private double[] deskLimits(Equity register, int c, double price) {
        double equity = Math.max(0, dealer.equity());
        double f = fair[c];
        double inventory = markToMarket(register);
        double carry = resolvedSpare(inventory) > 0 ? dealer.deskCapitalCanCarry(inventory, price, Math.min(price, f)) : 0;
        double madeOf = bankMadeOf();
        double position = f > 0 ? resolvedRoom(POSITION_LIMIT * equity, Math.max(0, register.getDealerShares(c)) * f, POSITION_LIMIT * madeOf) / f : 0;
        double book = f > 0 ? resolvedRoom(BOOK_LIMIT * equity, bookAtFair(register), BOOK_LIMIT * madeOf) / f : 0;
        double notMine = Math.max(0, register.getShares(c) - Math.max(0, register.getDealerShares(c)));
        return new double[] { carry, position, book, notMine, price > 0 ? dealer.stableDeskRoom() / price : 0 };
    }

    /**
     * Cap less holding, in money: a residue below the sums' resolution buys
     * nothing (RS1, DK1). Read the other way, holding less cap, the same
     * residue is no excess to sell (deskExcess(), DK1). The resolution is the
     * tolerance at the size of the figures the two sums are made of: the
     * larger sum, or `madeOf`, the size of what the cap is made of.
     */
    private static double resolvedRoom(double cap, double held, double madeOf) {
        double room = cap - held;
        double size = Math.max(Math.abs(madeOf), Math.max(Math.abs(cap), Math.abs(held)));
        return room > 0 && room <= MoneyAudit.tolerance(0, size) ? 0 : room;
    }

    /**
     * The size of the figures the bank's equity is made of: the larger of
     * its assets and its equity (DK1). Equity is totalAssets() less
     * totalLiabilities(), so it carries their rounding, at their size, and a
     * cap on equity carries it at the cap's share of them. WHY: RS1 resolved
     * a full desk's room at the cap's own size; on HN1's path the rooms left
     * when DenominationCheck's desk was full ran to 126-158 of a double's
     * steps at the cap, past the 64 (MoneyAudit.ULP_STEPS) allowed there, and
     * its twins took different dust lots from month 176, so the decade
     * parted - and further apart with RS1's resolution than without it.
     */
    private double bankMadeOf() {
        return Math.max(Math.abs(dealer.totalAssets()), Math.abs(dealer.equity()));
    }

    /**
     * The bank's spare capital over its targets with the desk's inventory at
     * this mark (Bank.spareCapital()), none when it is a residue below the
     * resolution of the two sums it is the difference of: its equity and
     * what its targets ask, at the size of the figures they are made of, the
     * balance sheet (bankMadeOf()) (DK1; RS1's own-share buyback first).
     * WHY: the capital carry (Bank.deskCapitalCanCarry()) divides the spare
     * by a per-share charge, at a bid on the mark only the leverage target's
     * part of it, so at a desk whose capital a fill spent to the last digit
     * one ulp of a $14.9M equity bought 4.7e-8 shares of Real Estate, past
     * OrderBook.DUST, and moved its closing price from 0.583 to 0.638
     * (LongPlaytest, month 1912, on 0.9.257's main). A residue is resolved on
     * the spare, not on the lot: the same month's Retail lot was the same
     * residue, about sixteen times over, and past the money tolerance.
     */
    private double resolvedSpare(double inventory) {
        double spare = dealer.spareCapital(inventory);
        double size = Math.max(bankMadeOf(), Math.abs(dealer.targetEquity()));
        return spare > 0 && spare <= MoneyAudit.tolerance(0, size) ? 0 : spare;
    }

    /** What the desk holds of every other company, at fair value: what BOOK_LIMIT reads. */
    private double bookAtFair(Equity register) {
        double total = 0;
        for (int c = 0; c < n; c++) if (c != Equity.BANK) total += Math.max(0, register.getDealerShares(c)) * fair[c];
        return total;
    }

    /** The desk's holding of one company at fair value over the bank's equity, and its whole book's - for the screens and the playtest. */
    public double deskPositionShare(Equity register, int c) {
        double eq = dealer == null ? 0 : dealer.equity();
        return eq > 0 ? Math.max(0, register.getDealerShares(c)) * fair[c] / eq : 0;
    }
    public double deskBookShare(Equity register) {
        double eq = dealer == null ? 0 : dealer.equity();
        return eq > 0 ? bookAtFair(register) / eq : 0;
    }

    /** What the desk can sell of this company: what it holds - and of the bank's own, new shares at the pace while the bank is under its target. */
    private double deskHolding(int c) {
        if (c == Equity.BANK) {
            if (dealer == null || !ownSharesTrade(register) || !dealer.issuesOwnShares()) return 0;
            return Math.max(0, BUYBACK_PACE / 12 * register.getShares(c) - ownSoldThisMonth);
        }
        return Math.max(0, register.getDealerShares(c));
    }

    /**
     * ...AND NEVER ON A RECORD THAT IS NEW OR BAD - the register's own reading
     * of the bank's last twelve months (Equity.getRegime()): a bank in its
     * first year, or losing money in half the months of one, neither buys its
     * own shares back nor sells new ones through its desk (0.7.8).
     */
    private static boolean ownSharesTrade(Equity register) {
        Equity.Regime regime = register.getRegime(Equity.BANK);
        return regime != Equity.Regime.NEW && regime != Equity.Regime.BAD;
    }

    /* ---------------------------------- the emigrants ---------------------------------- */

    /** The month's leavers ask what the dealer's bid at fair value used to pay them. */
    private void postEmigrants() {
        for (int c = 0; c < n; c++) {
            if (emigrantShares[c] <= OrderBook.DUST || atFloor(c)) continue;
            double ask = fair[c] * (1 - SPREAD / 2);
            lifeEmigrantsOffered += emigrantShares[c] * ask;
            post(c, EMIGRANTS, OrderBook.Side.SELL, ask, emigrantShares[c]);
        }
        for (int c = 0; c < n; c++) {
            double tagged = register.foreignTaxShares(c);
            if (!(tagged > 0) || atFloor(c)) continue;
            double ask = fair[c] * (1 - SPREAD / 2);
            lifeEmigrantsOffered += tagged * ask;
            post(c, TAX_EMIGRANTS, OrderBook.Side.SELL, ask, tagged);
        }
    }

    /* ---------------------------------- the world ---------------------------------- */

    /**
     * The world, on a share's expected return against its rate plus the
     * premium (EM1: it read the dividend's yield before): a bid up to the
     * price that returns the hurdle plus the tolerance - and never over fair
     * value plus half the spread - for FOREIGN_SPEED of the gap at the best
     * ask; an ask down to the price that returns the hurdle less the tolerance
     * and never under fair value less it, for FOREIGN_SPEED of the gap at the
     * best bid. A company with no record is held on prospects for its first
     * year. What the world asks of a share over a price that is too high is
     * postWorldPrice(), after the companies have posted.
     */
    private void postWorld(double worldRate) {
        double hurdle = Math.max(0, worldRate) + Equity.FOREIGN_PREMIUM;
        if (!(hurdle > 0)) return;
        for (int c = 0; c < n; c++) {
            if (register.getShares(c) <= 0 || atFloor(c)) continue;
            if (register.getMonthsRecorded(c) < Equity.RECORD_MONTHS) continue;
            // ...what a share's business and its money earn it a year (EM1), where the dividend was.
            double inc = (earnings[c] + moneyIncome[c]) / register.getShares(c);
            double askRef = Double.isNaN(bestAsk(c)) ? price(c) : bestAsk(c);
            double bidRef = Double.isNaN(bestBid(c)) ? price(c) : bestBid(c);
            double yAsk = expectedReturn(c, askRef), yBid = expectedReturn(c, bidRef);
            if (inc > 0 && yAsk > hurdle * (1 + FOREIGN_TOLERANCE)) {
                double want = FOREIGN_SPEED * (yAsk / hurdle - 1) * register.getOutstanding(c);
                post(c, WORLD, OrderBook.Side.BUY,
                        Math.min(inc / (hurdle * (1 + FOREIGN_TOLERANCE)), fair[c] * (1 + SPREAD / 2)), want);
            } else if (yBid < hurdle * (1 - FOREIGN_TOLERANCE) && bidRef >= fair[c] * (1 - FOREIGN_TOLERANCE)) {
                double held = worldHolding(c);
                double want = FOREIGN_SPEED * (1 - yBid / hurdle) * held;
                double floor = fair[c] * (1 - FOREIGN_TOLERANCE);
                double limit = inc > 0 ? Math.max(floor, inc / (hurdle * (1 - FOREIGN_TOLERANCE))) : floor;
                post(c, WORLD, OrderBook.Side.SELL, limit, want);
            }
        }
    }

    /**
     * THE WORLD SELLS INTO A BID OVER VALUE (EM1, 2026-10-29): where a bid
     * rests more than BAND over a share's fair value and the world holds
     * some, it sells OutwardInvestment.HOME_SPEED of what it holds at fair
     * value plus BAND, a price-taker, whoever bids. It runs after the
     * companies post because their bid for their own shares is the one that
     * stands that far over value, and the world posts before them: looked for
     * in postWorld() the bid is never there to be seen. Only a company valued
     * on its record, as the world's other rules.
     */
    private void postWorldPrice() {
        for (int c = 0; c < n; c++) {
            if (!register.valuedOnRecord(c) || atFloor(c)) continue;
            double held = worldHolding(c);
            if (held > OrderBook.DUST && bestBid(c) > fair[c] * (1 + BAND)) {
                post(c, WORLD, OrderBook.Side.SELL, fair[c] * (1 + BAND), OutwardInvestment.HOME_SPEED * held);
            }
        }
    }

    /** What the world holds that it can sell: what is held abroad less this month's leavers' shares, which are theirs to sell. */
    private double worldHolding(int c) {
        return Math.max(0, register.getForeignShares(c) - emigrantShares[c] - register.foreignTaxShares(c));
    }

    /* ---------------------------------- the shorts (EM2) ---------------------------------- */

    /** What the city's long holders can lend of a company now, shares: the cells' holding and the fund's market book (never its rescue book). The desk and the world lend nothing. */
    private double lendable(int c) {
        double cells = households == null ? 0 : households.sharesHeld(c);
        double fundBook = fund == null ? 0 : register.getCityMarketShares(c);
        return cells + fundBook;
    }

    /** What the world may still sell short of a company, shares: under MAX_SHORT_INTEREST of what is outstanding and under what the lenders have left to lend. Read at each fill, so concurrent fills keep both. */
    private double shortRoom(int c) {
        return Math.max(0, Math.min(MAX_SHORT_INTEREST * register.getOutstanding(c) - shortShares[c], lendable(c) - shortShares[c]));
    }

    /**
     * The fee a year on the shares lent, at a utilisation (the shares short
     * over the shares lendable): LENDING_FEE up to HARD_TO_BORROW, rising
     * linearly from there to LENDING_FEE + HARD_TO_BORROW_FEE when all of
     * them are lent - and no further beyond.
     */
    public static double lendingRate(double utilisation) {
        double u = Math.max(0, Math.min(1, utilisation));
        return LENDING_FEE + (u > HARD_TO_BORROW ? HARD_TO_BORROW_FEE * (u - HARD_TO_BORROW) / (1 - HARD_TO_BORROW) : 0);
    }

    /**
     * THE LENDING BOOK AND ITS FEE, at each step before anybody posts: what
     * is short is lent by the cells and the fund's market book pro rata to
     * what each holds, and the world pays them lendingRate() of it a year,
     * a twelfth a month, at the quote the last step's book stood at
     * (quoteBefore[], struck before the orders were withdrawn). The cells'
     * part goes into their savings pro rata to what each holds
     * (HouseholdBalance.creditLendingFee(), investment income and no
     * dividend); the fund's into its cash (TreasuryFund.receiveLendingFee(),
     * with its own income counters and a ledger row since LF1), which
     * MoneyAudit declares as income from the world. The world and the
     * households are outside the audited pools, so the cells' part is no
     * pool line there, but it is a pair of its own for the current account
     * ("+ households LendingFee" and "- households LendingFeeBanked", LF1).
     */
    private void strikeLending() {
        for (int c = 0; c < n; c++) {
            double s = shortShares[c];
            if (!(s > OrderBook.DUST)) { shortShares[c] = 0; shortCollateral[c] = 0; lentCells[c] = lentFund[c] = 0; continue; }
            lifeShortMonths++;
            double cells = households == null ? 0 : households.sharesHeld(c);
            double fundBook = fund == null ? 0 : register.getCityMarketShares(c);
            double lendable = cells + fundBook;
            if (!(lendable > 0)) { lentCells[c] = lentFund[c] = 0; continue; }
            // Only what the lenders hold is lent, and only that is paid for (LF1): between a lender selling or leaving and the recall at this
            // step, the short can be more than they hold, and the fee charged on all of it paid them for shares they no longer had.
            double lent = Math.min(s, lendable);
            lentCells[c] = lent * cells / lendable;
            lentFund[c] = lent * fundBook / lendable;
            double q0 = quoteBefore[c] > 0 ? quoteBefore[c] : price(c);
            double fee = lendingRate(lent / lendable) * lent * q0 / 12;
            if (!(fee > 0)) continue;
            double toCells = fee * cells / lendable, toFund = fee * fundBook / lendable;
            double paidCells = toCells > 0 && cells > 0 ? households.creditLendingFee(c, toCells / cells) : 0;
            double paidFund = 0;
            if (toFund > 0) { fund.receiveLendingFee(Equity.COMPANIES[c], toFund, month); paidFund = toFund; }
            feeToCells[c] += paidCells;
            feeToFund[c] += paidFund;
            lifeLendingFees += paidCells + paidFund;
        }
    }

    /**
     * A company with no shares in issue and a short open: every share still held is one the world sold short and nobody issued, so
     * the cells', the desk's, the world's and the fund's market book go for nothing (Equity.cancelHeld()), the fund's cost written
     * off in its ledger. No money moves: the buyers lose a valuation, and the world keeps what it was paid. Two valuations cross the border
     * and are declared to the audit (LF1c), at the quote the month ended at - quoteBefore, struck before the step withdrew the books, the one the
     * position carried the world's shares at, not the last trade the empty book falls back to: the world's own shares in it, which the position
     * counted as what the world holds here and are gone without a dollar, and the short the world had open there, closed for nothing - what it
     * owed the buyers, which the position never held.
     */
    private void cancelShortHeld(int c) {
        double q = quoteBefore[c] > 0 ? quoteBefore[c] : price(c);
        worldSharesWiped += register.getForeignShares(c) * q;
        shortClosedForNothing += shortShares[c] * q;
        if (households != null) households.surrenderShares(c);
        double fundHeld = register.cancelHeld(c);
        if (fund != null && fundHeld > OrderBook.DUST) fund.getLedger().sharesGone(Equity.COMPANIES[c], month);
    }

    /** The lending book as the shorts' fills leave it (EM2): what is short, up to what they hold (LF1), lent by the cells and the fund pro rata, none with nothing to lend. */
    private void restrikeLentBook(int c) {
        double s = shortShares[c];
        double cells = households == null ? 0 : households.sharesHeld(c);
        double fundBook = fund == null ? 0 : register.getCityMarketShares(c);
        double lendable = cells + fundBook;
        if (!(s > 0) || !(lendable > 0)) { lentCells[c] = lentFund[c] = 0; return; }
        double lent = Math.min(s, lendable);
        lentCells[c] = lent * cells / lendable;
        lentFund[c] = lent * fundBook / lendable;
    }

    /**
     * THE WORLD SELLS SHORT (EM2), in every company valued on its record and
     * worth something, the bank's own never: it reads the quote now, after
     * the others have posted, and the position S it is short, and does the
     * first of these that applies.
     *
     *   1. A MARGIN CALL (the squeeze). Its account's equity, the collateral
     *      less S at the quote, is under MAINTENANCE_MARGIN of that value: it
     *      covers all of S as a price-taker (post()), taking every ask up to
     *      the most it can pay before the account is under water (the
     *      collateral over S, the break price), cheapest first, and resting
     *      the rest at the market - a buy-in at the market, not at the break
     *      price, which a holder selling into a bid over value would be paid.
     *   2. A RECALL. S is more than the lenders hold: the loans over what
     *      they hold are called in, and it covers S less the lendable shares
     *      the same way.
     *   3. SHORT MORE. The quote is over fair value by more than SHORT_BAND:
     *      an ask at that band, a limit order (it names its price, it does
     *      not rest at the market), for FOREIGN_SPEED of the gap to fair value
     *      over the shares outstanding, no more than shortRoom().
     *   4. COVER. It is short and the quote is back within BAND of fair
     *      value: a bid for all of S at fair value.
     */
    private void postShorts() {
        if (!shortSelling) return;
        for (int c = 0; c < n; c++) {
            if (c == Equity.BANK || !register.valuedOnRecord(c)) continue;
            // ...a share worth nothing opens no new short, but one already open is still margin-called, recalled and covered (LF1):
            // it had been skipped here, and a short stood for ever at a company that had fallen to nothing.
            if (atFloor(c) && !(shortShares[c] > OrderBook.DUST)) continue;
            double s = shortShares[c];
            double q = price(c);
            double lendable = s > OrderBook.DUST ? lendable(c) : 0;
            double value = s * q;
            if (s > OrderBook.DUST && shortCollateral[c] - value < MAINTENANCE_MARGIN * value) {
                lifeMarginCalls++;
                post(c, WORLD_SHORT, OrderBook.Side.BUY, shortCollateral[c] / s, s);
            } else if (s > lendable + OrderBook.DUST) {
                lifeRecalls++;
                post(c, WORLD_SHORT, OrderBook.Side.BUY, shortCollateral[c] / s, s - lendable);
            } else if (!atFloor(c) && q > fair[c] * (1 + SHORT_BAND)) {
                double want = Math.min(shortRoom(c), FOREIGN_SPEED * (q / fair[c] - 1) * register.getOutstanding(c));
                if (want > OrderBook.DUST) {
                    lifeShortAsks++;
                    submit(c, WORLD_SHORT, OrderBook.Side.SELL, fair[c] * (1 + SHORT_BAND), want);
                }
            } else if (s > OrderBook.DUST && q <= fair[c] * (1 + BAND)) {
                submit(c, WORLD_SHORT, OrderBook.Side.BUY, fair[c], s);
            }
        }
    }

    /* ---------------------------------- the companies ---------------------------------- */

    /**
     * A company past its equity target by OVER_TARGET, with cash past a
     * cushion of its costs, bids for its own shares at fair value plus
     * BUYBACK_TOLERANCE - never more than BUYBACK_PACE of what it is worth a
     * year - and cancels what it buys. It takes what is asked up to that
     * limit, at the asks' prices, and the rest of the month's programme rests
     * as a bid AT THE LIMIT, good for the month like any order: a household
     * short of money in the waterfall, a leaver, the world or the desk may
     * sell into it until the step withdraws it. What it does not spend stays
     * in the till.
     *
     * KEEP IT IN THE COMPANY (0.7.12 round 4; Jerus: "When a company's buyback
     * finds nobody selling at a fair price, the unspent cash stays in the
     * company. It sits in the bank or buys bonds, as real open-market
     * buybacks do.") Round 2 paid a special dividend when an ask stood over
     * the limit, and round 3 also when nothing was asked at all; both doors
     * are gone, and no path in the model pays a special dividend now. The
     * cash sits in the till, where the bank pays it deposit interest, and
     * OutwardInvestment and the bond market's companies' rule move it
     * abroad or into other sectors' bonds by their own rules.
     *
     * WHY THAT IS WHAT A BUYBACK DOES. About 95% of repurchases are
     * open-market programmes and fewer than 5% tender offers (Wikipedia,
     * "Share repurchase", and its citation): a company announces a programme
     * and buys on the market over time, at prices it chooses. Firms complete
     * 74-82% of the shares they announce within three years, and buy more
     * after the price has fallen (Stephens and Weisbach, "Actual Share
     * Reacquisitions in Open-Market Repurchase Programs", Journal of Finance
     * 53(1), 1998). A programme that finds no seller at its price goes
     * unfinished, and the cash stays - nobody is paid a dividend for the
     * shares he would not sell.
     */
    private void postCompanies() {
        if (companies == null) return;
        for (int c = 0; c < n; c++) {
            if (c == Equity.BANK || register.getShares(c) <= 0 || atFloor(c)) continue;
            Equity.Regime regime = register.getRegime(c);
            if (regime == Equity.Regime.BAD || regime == Equity.Regime.NEW) continue;
            double assets = companies.assets(c);
            double equity = companies.equity(c);
            if (assets <= 0) continue;
            double excess = equity - (register.getTargetEquityShare(c) + OVER_TARGET) * assets;
            if (excess <= assets * MIN_EXCESS) continue;
            // Leave committed investment beside the same operating cushion used for spare money (R3b-R).
            double cushion = cushion(c) + companies.reserved(c);
            double worth = register.getOutstanding(c) * fair[c];
            double cap = Math.min(excess, BUYBACK_PACE / 12 * worth);
            double cash = companies.cashAvailable(c, cap + cushion) - cushion;
            double spend = Math.min(cap, cash);
            if (spend <= 0) continue;
            double limit = fair[c] * (1 + BUYBACK_TOLERANCE);
            double best = bestAsk(c);
            buybackBudget[c] = spend;
            // Sized at the cheapest it could pay; the book trims what rests
            // to what the budget left buys at the limit (Settle.capacity()).
            double q = spend / (Double.isNaN(best) ? Math.min(limit, price(c)) : Math.min(best, limit));
            submit(c, Equity.COMPANIES[c], OrderBook.Side.BUY, limit, q);
        }
    }

    /* ---------------------------------- the households ---------------------------------- */

    /**
     * Whether a cell's debt-free, unexcluded share may invest, while the cell can invest and is not going short. Debt is
     * read as the households' balance reads it (HouseholdBalance.owes()): one no larger than its rounding floor is the
     * arithmetic's dust and not a debt (BA1, 2026-11-04). Read as any debt above nothing, a hair of 1e-16 left in one cell
     * at today's prices, and exactly nothing at the factor, kept that cell out of a share offering at one price level and
     * not the other (PriceLevelCheck 9's town parted at month 26, as it had at month 56 before FC1).
     */
    boolean mayBuy(Household c) {
        return !c.isEmpty() && c.canInvest() && buyingShare(c) > 0 && !c.isGoingShort();
    }

    /** The eligible neighbours' cash, with the balance's existing rounding floor (HC1). */
    private double buyingShare(Household c) {
        if (households != null) return households.debtFreeShare(c);
        if (owes(c) && !(c.revolving > 0)) return 0;
        return Math.max(0, Math.min(1, 1 - (owes(c) ? c.revolving : 0) - c.shutOut));
    }

    /** Whether a cell owes anything (mayBuy()): past the households' rounding floor where the balance is attached, else anything above nothing. */
    private boolean owes(Household c) { return households != null ? households.owes(c) : c.debt > 0; }

    /** How far a cell's savings are under its cushion, every household of it: its excess over its share target (round 3). Any cell holding shares, whether or not it may buy. */
    static double shortOfCushion(Household c) {
        if (c.isEmpty()) return 0;
        double gap = HouseholdBalance.cushion(c) - c.savings;
        return gap > 0 ? gap * c.households : 0;
    }

    /** What the cells asked to rebalance over the city's life, at the price: for the playtest (round 3). */
    private double lifeRebalanceSold;
    public double getLifeRebalanceSold() { return lifeRebalanceSold; }

    /** What the cells asked to sell on a share's value over the city's life, at the price (EM1): a bid over value, or a return under the alternatives. For the playtest. */
    private double lifeValueSold;
    public double getLifeValueSold() { return lifeValueSold; }

    /** What a cell has past its cushion, in all: savings past HouseholdBalance.cushion(), every household of it. */
    double spareOf(Household c) {
        if (!mayBuy(c)) return 0;
        double excess = c.savings - HouseholdBalance.cushion(c);
        return excess > 0 ? excess * c.households * buyingShare(c) : 0;
    }

    /* ----- the owner families sell slowly (BO1) -----------------------------
       Jerus, 2026-11-02, on the households study: business owners are "few in
       nature and very rich", "No job, lives of dividends or sells or whatever".
       ----------------------------------------------------------------------- */

    /**
     * THE OWNER FAMILIES SELL SLOWLY. Each month the line offers
     * OwnerHousehold.OWNER_SELL_A_MONTH of each stake it holds - a twentieth
     * of it a year (OWNER_SELL_A_YEAR), compounded - at the market, a
     * price-taker as the cushion sale is, in each company that is valued above
     * the exchange's floor (what is at the floor is worth nothing to offer).
     * The sellers rest before the households' buyers, as postHouseholds' own
     * do. The line neither rebalances, sells on value nor buys: only this, and
     * the waterfall's sale when a cell is short of money.
     */
    private void postOwners() {
        if (households == null) return;
        Household cell = households.owners();
        if (cell == null || cell.isEmpty()) return;
        String who = CELL + cell.key();
        for (int c = 0; c < n; c++) {
            if (!(cell.shares[c] > 0) || register.getShares(c) <= 0 || atFloor(c)) continue;
            post(c, who, OrderBook.Side.SELL, price(c), OwnerHousehold.OWNER_SELL_A_MONTH * cell.shares[c] * cell.households());
        }
    }

    /**
     * THE CELLS REBALANCE THEIR SHARES BY THE BOND RULE (0.7.12 round 3;
     * Jerus: "Yes, same rule"): a cell over its target sells HOME_SPEED of the
     * excess, a cell under it buys OUT_SPEED of the gap, as they do with the
     * businesses' bonds and the city's paper (OutwardInvestment's speeds).
     *
     * THE TARGET IS THE ONE THE SHARE RULE ALREADY HAD, WRITTEN AS A STOCK.
     * Since the exchange a cell put a share of what is past its cushion
     * (savings over SHARE_CUSHION_MONTHS of its take-home) into the best
     * dividend yield over the deposit rate plus HOUSEHOLD_PREMIUM, every
     * month, and never sold except short of money in the waterfall. It named
     * no holding it was aiming at; the one it moves towards, month after
     * month, is every dollar past the cushion in shares. So a cell's target
     * is what it holds and what is past its cushion together. Past the
     * cushion, the gap is what is past it - bought at OUT_SPEED of it a month,
     * the best yield first (taking what is asked up to the price that still
     * yields the floor, company by company, then resting the rest on the best
     * at the market), ties within TIED_YIELD to the deepest name, as before.
     * UNDER the cushion, the excess is the cushion's shortfall, up to what it
     * holds: sold at HOME_SPEED of it a month, pro rata over what it holds at
     * the price, asked at the market - a price-taker rebalancing, not a seller
     * who names a price. No appetite number of its own: the cushion is the
     * paper's and the offering's, the speeds are the bonds'.
     *
     * THE SELLERS POST FIRST, then the buyers, so a cell under its cushion
     * offers into the step and a cell past it takes what the cheapest asks
     * are - its neighbours', where the desk asks over fair value. It replaced
     * MONTHLY_SHARE_OF_EXCESS (a twentieth of the excess a month) with
     * OUT_SPEED (a twenty-fifth), the bonds' speed.
     *
     * A CELL SELLS A SHARE ON ITS VALUE (EM1, 2026-10-29; Jerus: "why hold
     * something that is 1.5 book value, when it can get something else that is
     * 1.2 book value"). They bought on the best dividend yield and sold only
     * under the cushion or short of money, so a company's buyback, bid 10%
     * over value, filled almost nothing: 6.6M of the 3.2B resting at m2400. A
     * cell not under its cushion now sells OutwardInvestment.HOME_SPEED of a
     * holding a month when a bid rests more than BAND over its value (at value
     * plus BAND) or when its expected return at the bid is under the best
     * alternative by more than BAND (at value less BAND), and buys by the
     * same return, ranked at the ask: expectedReturn() is one yardstick for
     * every share and the deposit rate, the dollars abroad and the city's
     * paper. The alternatives include the other shares: a cell sells a
     * share whose return at the bid is a band under the best of the others
     * on offer to it now (an ask resting at or under the limit it would
     * buy at), so it switches from the dearer share to the cheaper; two
     * shares at the same return, within BAND, switch nothing.
     */
    private void postHouseholds(double depositRate, double worldRate, double paperYield) {
        if (households == null) return;
        /*
         * THE BEST OF THE ALTERNATIVES, AND A BAND EITHER SIDE (EM1): the
         * deposit, the dollars abroad and the city's paper, plus the premium.
         * A share is bought when what it earns at its ask is over the floor
         * and sold when what it earns at its bid is under the other side of the
         * band, so a cell does not trade a share it holds for another that is
         * within a band of it.
         */
        double alt = Math.max(Math.max(0, depositRate), Math.max(Math.max(0, worldRate), Math.max(0, paperYield)))
                + HOUSEHOLD_PREMIUM;
        double floor = alt * (1 + BAND);
        // ...what a share's business and its money earn it a year, where the dividend was; none until the company is valued on its record.
        double[] inc = new double[n];
        for (int c = 0; c < n; c++) {
            if (register.valuedOnRecord(c) && !atFloor(c)) inc[c] = (earnings[c] + moneyIncome[c]) / register.getShares(c);
        }

        /* ---- the cells over their target: HOME_SPEED of the cushion's shortfall, pro rata, at the market ---- */
        for (Household cell : households.cellsForMarket()) {
            // The owner line neither rebalances, sells on value nor buys (BO1): it sells by its own rule, postOwners(). Not by !tradesShares():
            // a prisoner's cell trades none by the households' rules either, and the city's numbers must not move with the line off.
            if (cell instanceof OwnerHousehold) continue;
            double excess = shortOfCushion(cell);
            if (!(excess > householdCashDust)) continue;
            double worth = 0;
            for (int c = 0; c < n; c++) {
                if (!(cell.shares[c] > 0) || register.getShares(c) <= 0 || atFloor(c)) continue;
                worth += cell.shares[c] * cell.households() * price(c);
            }
            if (!(worth > 0)) continue;
            double share = Math.min(1, OutwardInvestment.HOME_SPEED * Math.min(excess, worth) / worth);
            String who = CELL + cell.key();
            for (int c = 0; c < n; c++) {
                if (!(cell.shares[c] > 0) || register.getShares(c) <= 0 || atFloor(c)) continue;
                lifeRebalanceSold += cell.shares[c] * cell.households() * share * price(c);
                post(c, who, OrderBook.Side.SELL, price(c), cell.shares[c] * cell.households() * share);
            }
        }

        // ...the most a cell pays for each, and so what is on offer to it now (the buy loop below reads the same limits).
        double[] limits = new double[n];
        for (int c = 0; c < n; c++) limits[c] = inc[c] > 0 ? Math.min(inc[c] / floor, fair[c] * (1 + SPREAD / 2)) : 0;
        // ...the best return among the shares a cell could buy at their asks, and the second best, once for the step: a share is
        // compared with the best of the OTHERS, so when it is itself the best, with the second. Nothing on offer reads 0.
        int offerBest = -1;
        double offerFirst = 0, offerSecond = 0;
        for (int d = 0; d < n; d++) {
            if (!(inc[d] > 0) || register.getShares(d) <= 0) continue;
            double ask = bestAsk(d);
            if (!(ask > 0) || ask > limits[d]) continue;
            double r = expectedReturn(d, ask);
            if (r > offerFirst) {
                offerSecond = offerFirst;
                offerFirst = r;
                offerBest = d;
            } else if (r > offerSecond) {
                offerSecond = r;
            }
        }

        /* ---- the cells not under it sell a share on its value: a bid over it, or a return under the alternatives and the other shares (EM1) ---- */
        for (Household cell : households.cellsForMarket()) {
            if (cell instanceof OwnerHousehold) continue;
            if (shortOfCushion(cell) > householdCashDust) continue;
            String who = CELL + cell.key();
            for (int c = 0; c < n; c++) {
                if (!(cell.shares[c] > 0) || !register.valuedOnRecord(c) || atFloor(c)) continue;
                double bid = bestBid(c);
                double quantity = OutwardInvestment.HOME_SPEED * cell.shares[c] * cell.households();
                // The yardstick a share must beat is the best of the alternatives and of the other shares a cell could buy now.
                double yardstick = Math.max(alt, c == offerBest ? offerSecond : offerFirst);
                if (bid > fair[c] * (1 + BAND)) {
                    lifeValueSold += quantity * price(c);
                    post(c, who, OrderBook.Side.SELL, fair[c] * (1 + BAND), quantity);
                } else if (expectedReturn(c, Double.isNaN(bid) ? price(c) : bid) < yardstick * (1 - BAND)) {
                    lifeValueSold += quantity * price(c);
                    post(c, who, OrderBook.Side.SELL, fair[c] * (1 - BAND), quantity);
                }
            }
        }

        /* ---- ...and the cells under it: OUT_SPEED of what is past the cushion, the best return first ---- */
        for (Household cell : households.cellsForMarket()) {
            if (cell instanceof OwnerHousehold) continue;
            double budget = spareOf(cell) * OutwardInvestment.OUT_SPEED;
            if (!(budget > householdCashDust)) continue;
            String who = CELL + cell.key();
            buying = cell;
            buyingBudget = budget;
            try {
                // Take what is on offer, best first.
                boolean[] tried = new boolean[n];
                while (buyingBudget > householdCashDust) {
                    int best = bestBuy(inc, limits, floor, tried, true);
                    if (best < 0) break;
                    tried[best] = true;
                    double ask = bestAsk(best);
                    books[best].submit(who, OrderBook.Side.BUY, limits[best], buyingBudget / ask, month, clearing(best), false);
                }
                // ...and what is left waits on the best, at the market or its
                // limit, whichever is lower.
                if (buyingBudget > householdCashDust) {
                    int best = bestBuy(inc, limits, floor, new boolean[n], false);
                    if (best >= 0) {
                        double limit = Math.min(limits[best], price(best));
                        submit(best, who, OrderBook.Side.BUY, limit, buyingBudget / limit);
                    }
                }
            } finally {
                buying = null;
            }
        }
    }

    /** The cell buying at the step right now, and what it may still spend this month. */
    private Household buying;
    private double buyingBudget;

    /**
     * The company a buyer would put the next dollar in: the highest expected
     * return over the floor (EM1; the dividend's yield before), at the best
     * ask when `offered` (only a company with an ask it would take, under its
     * limit), at the price otherwise; ties, within TIED_YIELD, to the deepest
     * name. -1 with none.
     *
     * @param inc    what a share's business and money earn it a year; none for a company not valued on its record
     * @param limits the most a buyer pays a share of it
     */
    private int bestBuy(double[] inc, double[] limits, double floor, boolean[] tried, boolean offered) {
        int best = -1;
        double bestYield = 0;
        for (int c = 0; c < n; c++) {
            if (tried[c] || !(inc[c] > 0) || register.getShares(c) <= 0) continue;
            double p = offered ? bestAsk(c) : price(c);
            if (!(p > 0)) continue;
            if (offered && p > limits[c]) continue;
            double y = inc[c] / p;
            if (!(y > floor)) continue;
            if (best < 0 || y > bestYield * (1 + TIED_YIELD)) {
                best = c;
                bestYield = y;
            } else if (y >= bestYield * (1 - TIED_YIELD) && register.getShares(c) > register.getShares(best)) {
                // Tied: the deepest name.
                best = c;
                bestYield = Math.max(bestYield, y);
            }
        }
        return best;
    }

    /* ---------------------------------- the city's fund (0.7.14) ---------------------------------- */

    /**
     * THE FUND HOLDS TO ITS 10% (RB1). A company's buyback retires shares
     * under the fund and lifts its holding past TreasuryFund.OWNERSHIP_LIMIT,
     * and the rule offers a tenth of the excess (TreasuryFund.limitSale())
     * a month, at limitAsk(). It is posted here, after the desk and before
     * the emigrants, the world, the companies and the households, and not
     * with the rest of the fund's orders in postFund(): a buyback's bid takes
     * the cheapest ask first, and the earliest at a price, and the fund's ask
     * is the cheapest - under the desk's ask, and at or under the leavers'
     * and the households', which rest at the market (post()) - and the
     * first at its price. Posted last, as until RB1, the households had
     * filled the buyback before the ask arrived, and neither the world nor
     * the households ever saw it (asks are withdrawn at each month's top).
     * The probe on the old rule: by month 2,154 the fund held 100% of two
     * companies, and the only bid resting on their books was the desk's,
     * under fair value. A tenth a month (TreasuryFund.LIMIT_SALE_SHARE) is
     * fast enough that a buyback cannot outrun it and slow enough to stay
     * inside the book's band; postFund() reads what rests of this ask and
     * sizes the rebalancing, the withdrawal's and the price-driven sales
     * beside it.
     *
     * WHY NOT AT FAIR VALUE, AND NOT AFTER THE EMIGRANTS (RB3, 2026-11-20).
     * RB1 asked fair value after the leavers' asks. Where the book had
     * traded under fair value, the leavers rested under it (at the market,
     * the desk's bid at the least), and where the desk's bid stood they
     * rested at fair value, ahead of the fund's by time: a buyback took
     * theirs first, and with more of them than it had money for the fund's
     * ask rested while the buyback retired the shares around it. FundCheck
     * 9e's town on 60 months of founding: Construction's last trade 0.01039
     * against fair 0.01050, the leavers asking 270 to 400 shares a month at
     * the desk's bid, the buyback buying 200, the fund's ask unfilled 34
     * months running (68 to 83 shares), and its holding 11.17% of the
     * company against the fixed point of 10.92% (FS13, ★g).
     */
    private void postFundOverLimit() {
        fundLimitAsked = 0;
        java.util.Arrays.fill(fundLimitAskedOf, 0);
        if (fund == null || register == null) return;
        for (int c = 0; c < n; c++) {
            double mine = register.getCityMarketShares(c);
            double inIssue = register.getShares(c);
            if (!(mine > 0) || !(inIssue > 0) || atFloor(c)) continue;
            double q = Math.min(mine, TreasuryFund.limitSale(mine, inIssue));
            if (q > OrderBook.DUST) {
                submit(c, FUND, OrderBook.Side.SELL, limitAsk(c), q);
                fundLimitAsked += q;
                fundLimitAskedOf[c] = q;
            }
        }
    }

    /**
     * WHAT THE OVER-LIMIT SALE ASKS (RB3): the market's own price, the book's
     * last trade, held between the desk's bid - fair value less
     * TreasuryFund.RULE_PREMIUM, the price a forced sale meets (A21, the
     * withdrawal's sale in postFund()) and the least the leavers ask - and
     * fair value, RB1's ask while the book trades at or over it; fair value
     * before the first trade, and on a last trade older than
     * STALE_MARK_MONTHS, the age past which the fund marks the holding at
     * fair value (markedAtFair()): it does not sell under its own mark on a
     * price nobody has paid for a year. That month the leavers can rest
     * ahead of it, and their trade makes the next month's price current.
     * Read before the month's first trade, so it is last month's. Under it
     * nobody rests ahead of the fund but the world selling on its yield
     * (postWorld(), at no less than FOREIGN_TOLERANCE under fair value).
     */
    private double limitAsk(int c) {
        double last = books[c].lastPrice();
        if (!(last > 0) || month - books[c].lastTradeMonth() > STALE_MARK_MONTHS) return fair[c];
        return Math.max(fair[c] * (1 - TreasuryFund.RULE_PREMIUM), Math.min(fair[c], last));
    }

    /** The shares the rule asked this month past OWNERSHIP_LIMIT (postFundOverLimit(), RB1): 0 in a month no holding was over it. A month's figure, not saved. */
    public double getFundLimitAsked() { return fundLimitAsked; }

    /** ...of one company (RB3): what the rule asked of it this month past OWNERSHIP_LIMIT, 0 if it was not over. A month's figure, not saved. */
    public double getFundLimitAsked(int c) { return fundLimitAskedOf[c]; }

    /**
     * THE CITY'S FUND, BY ITS RULE AND THEN BY THE PLAYER'S HAND
     * (TreasuryFund). Posted last, so it takes what the others left on
     * offer. The rule's market book - everything but the rescue book - is
     * TreasuryFund.EQUITY_WEIGHT of the fund's market book and cash in shares,
     * spread over the companies by market value (marketCap()), never past
     * TreasuryFund.OWNERSHIP_LIMIT of a company's shares; it bids for the gap
     * at the desk's ask, fair value plus TreasuryFund.RULE_PREMIUM (0.7.48,
     * C3: at fair value it met nobody, the desk's ask being the cheapest in
     * every book), sized by the money over that bid, and takes what is asked
     * at or under it, and what rests waits at that bid for the month. Over TreasuryFund.REBALANCE_OVER it
     * asks fair value for the excess instead, the desk's rule for an excess
     * (postDesk()); and a holding a company's buyback has lifted past the
     * limit is offered a tenth of the excess a month at the market (RB3), whatever
     * the mix - not here but before the world's, the companies' and the
     * households' posts (postFundOverLimit(), RB1), so a buyback's bid meets it - and what rests of that ask counts
     * against the sales here. The hand's
     * orders go on after, at fair value too unless the player named a price
     * (below), under FUND_HAND. It never buys the bank's new shares: the desk's asks in them
     * are an issue, and the clearing refuses them to the fund (Settle.mayTrade()).
     *
     * THE WITHDRAWAL OVER THE DEFAULT (0.7.48, C1): what the month's cash
     * could not pay of the withdrawal (TreasuryFund.getToRaise()) is sold
     * from the market book pro rata - each company's part the shares' share
     * of the market book, held / (held + its bonds) - with the rebalancing
     * sale, whichever is larger; and while the dial is
     * over the default (TreasuryFund.sellsToPay()) the rule buys nothing.
     * Never the rescue book, the preferred or the warrants. Asked at fair
     * value until 0.7.102, where nobody bid (SaveFileCheck's town at 10%
     * asked D$467k and was paid D$52k); since, when the withdrawal's part is
     * the largest, at the desk's bid, fair value less
     * TreasuryFund.RULE_PREMIUM (Jerus's A21) - the mirror of the rule's buy
     * at the desk's ask (C3), and the price the emigrants ask at.
     *
     * THE HAND, SINCE 0.7.39 (the project's spec-fund-0739.md, D2 and B1): at
     * the price the player named, or fair value when it named none; a buy no
     * further than the room under OWNERSHIP_LIMIT that the fund's market book
     * and the hand's orders before it leave (fundRoom()) - since past the cap
     * the rule would ask the excess back at fair value from the next step;
     * and an order that cannot be posted is written down as lapsed, with why.
     * The rule's own bid, posted first, is sized by the same reckoning while
     * the hand's buys still wait in the queue, and fills between steps no
     * further than the room they leave, so it makes way for them: the hand
     * comes first for the room as it does for the cash (B9), and with no
     * order of the hand's the rule's room is what it always was. The rule
     * reads its mix on the whole of its cash, and settles its bids with what
     * the hand's buys leave of it (TreasuryFund.handReserve(), its
     * capacity in Settle).
     */
    private void postFund() {
        if (fund == null || register == null) return;
        double held = 0;
        for (int c = 0; c < n; c++) held += register.getCityMarketShares(c) * price(c);
        double cash = Math.max(0, fund.getCash());
        double value = held + fundBondsValue + cash;
        if (value > 0) {
            double excess = TreasuryFund.sharesOver(held, fundBondsValue, cash);
            double toRaise = fund.getToRaise();
            // OVER THE LIMIT without buying (0.7.14): a company's buyback, or the bank's,
            // retires shares under the fund and lifts its share past OWNERSHIP_LIMIT. Until
            // RB1 the rule asked the whole excess here, last of the month's posts, and the
            // households had filled the buyback's bid before the ask came; the sale is now
            // postFundOverLimit()'s, a tenth of the excess at the market (RB3), posted early. What is
            // left of that ask is `early` below, and the sales here come on top of it - the
            // rebalancing's, the withdrawal's and the price's, whichever is largest; and
            // while it rebalances it buys no shares.
            for (int c = 0; c < n; c++) {
                double mine = register.getCityMarketShares(c);
                if (!(mine > 0) || atFloor(c)) continue;
                double early = books[c].resting(FUND, OrderBook.Side.SELL);
                double rebalance = excess > 0 && held > 0 ? mine * excess / held : 0;
                // ...and its part of what the withdrawal must raise (C1): the market book pro rata.
                double raise = toRaise > 0 && held > 0 ? mine * toRaise * held / (held + fundBondsValue) / held : 0;
                // ...and, since EM1, a fourth: HOME_SPEED of what it holds when a bid rests more than BAND over the
                // share's value (a company's buyback is one), asked at value plus BAND, the households' rule.
                double priceSale = register.valuedOnRecord(c) && bestBid(c) > fair[c] * (1 + BAND)
                        ? OutwardInvestment.HOME_SPEED * mine : 0;
                double others = Math.max(rebalance, raise);
                double q = Math.min(mine - early, Math.max(others, priceSale));
                // ...asked at the desk's bid when the withdrawal is what sells it (0.7.102, Jerus's A21): at fair
                // value nobody bid, and a sale the dial forces has to meet the price somebody stands ready to pay
                // - C3's mirror, the rule buying at the desk's ask. Over its weight, fair value.
                double ask = priceSale > others ? fair[c] * (1 + BAND)
                        : raise > rebalance ? fair[c] * (1 - TreasuryFund.RULE_PREMIUM) : fair[c];
                if (q > OrderBook.DUST) submit(c, FUND, OrderBook.Side.SELL, ask, q);
            }
            if (!(excess > 0) && cash > 0 && !fund.sellsToPay()) {
                double target = TreasuryFund.EQUITY_WEIGHT * value;
                double caps = 0;
                for (int c = 0; c < n; c++) {
                    if (register.getShares(c) > 0 && !atFloor(c)) caps += marketCap(register, c);
                }
                for (int c = 0; c < n; c++) {
                    if (!(caps > 0) || register.getShares(c) <= 0 || atFloor(c) || fundHandSelling(c)) continue;
                    double want = target * marketCap(register, c) / caps;
                    double mine = register.getCityMarketShares(c);
                    // The room under the cap, less the hand's buys waiting for this step (0.7.39): none, the default.
                    double room = fundRoom(register, fund, c);
                    double bid = fair[c] * (1 + TreasuryFund.RULE_PREMIUM);
                    double q = Math.min((want - mine * price(c)) / bid, room);
                    if (q > OrderBook.DUST) submit(c, FUND, OrderBook.Side.BUY, bid, q);
                }
            }
        }
        for (TreasuryFund.HandOrder o : fund.takeHandOrders(false)) postFundHand(o);
    }

    /** The hand's asks must be visible when the world and households decide, before they are withdrawn next month (RS1). */
    private void postFundHandSales() {
        if (fund == null || register == null) return;
        for (TreasuryFund.HandOrder o : fund.takeShareSales()) postFundHand(o);
    }

    /** A hand sale pauses the rule's buying of that company for this step, even if the sale has filled (RS1). */
    private boolean fundHandSelling(int c) {
        for (TreasuryFund.HandOrder o : fund.getPosted()) {
            if (!o.bond() && !o.buy() && o.company() == c) return true;
        }
        return false;
    }

    /** Posts one hand order with its existing price, holding, cap and ledger rules. */
    private void postFundHand(TreasuryFund.HandOrder o) {
        int c = o.company();
        String key = c >= 0 && c < n ? FundLedger.shareKey(Equity.COMPANIES[c]) : null;
        if (c < 0 || c >= n || register.getShares(c) <= 0 || atFloor(c)) {
            fund.noteDropped(o, key, 0, o.limit(), c >= 0 && c < n && register.getShares(c) > 0
                    ? "the company was worth nothing" : "the company was not listed", month);
            return;
        }
        double price = o.limit() > 0 ? o.limit() : fair[c];
        if (o.buy()) {
            double q = o.amount() / price;
            // The share orders are out of the queue by now: the room is what the market book and the hand's bids leave.
            double room = fundRoom(register, fund, c);
            if (!(Math.min(q, room) > OrderBook.DUST)) {
                fund.noteDropped(o, key, q, price, "no room under the " + Math.round(TreasuryFund.OWNERSHIP_LIMIT * 100)
                        + "% cap", month);
                return;
            }
            fund.notePosted(o, key, Math.min(q, room), price, month);
            submit(c, FUND_HAND, OrderBook.Side.BUY, price, Math.min(q, room));
        } else {
            double q = Math.min(o.amount(), register.getCityShares(c));
            if (!(q > OrderBook.DUST)) {
                fund.noteDropped(o, key, o.amount(), price, "nothing held to sell", month);
                return;
            }
            fund.notePosted(o, key, q, price, month);
            submit(c, FUND_HAND, OrderBook.Side.SELL, price, q);
        }
    }

    /* ----- the cap and the hand's orders (0.7.39) -----
     *
     * THE GAP IN B1 ITS DOCS PASS FOUND. Everything the fund could hold of a
     * company on its market book, were every buy of its on the company to
     * fill, stays under TreasuryFund.OWNERSHIP_LIMIT: past it the rule asks
     * the excess back at fair value, a certain loss on a buy over fair.
     * Counted: what it holds there now, the hand's buys (handOnOrder(): on
     * the book, and waiting for the step), and the rule's bid on the book
     * (fundCouldHold()). The hand comes first, as it does for the cash (B9,
     * TreasuryFund.handReserve()): a buy of the hand's has the cap less what
     * the fund holds and the hand's other buys
     * (fundRoom()), and the rule's bid makes way for it - sized at the step
     * by the same reckoning while the hand's buys still wait in the queue,
     * and between steps filled no further than the room they leave
     * (ruleRoom(), its capacity in Settle). postFund() trims each hand buy to
     * fundRoom() as it posts, in the order they were placed; FundView.quote()
     * caps the ticket at it: one reckoning for both. With no buy of the
     * hand's on the company the rule's room is what it always was - the cap
     * less what it holds when it bids, its cash alone between steps - and a
     * company's buyback can still lift the fund past the cap, a tenth of
     * which excess the rule then offers back each month at the market,
     * before the buybacks bid (postFundOverLimit(), RB1, RB3).
     */

    /** The hand's buys on a company, in shares: those resting on its book, and the waiting orders' money over their price (the price named, or fair value as struck now). */
    public double handOnOrder(TreasuryFund fund, int c) {
        if (c < 0 || c >= n) return 0;
        double units = books[c].resting(FUND_HAND, OrderBook.Side.BUY);
        if (fund != null) {
            for (TreasuryFund.HandOrder o : fund.getHandOrders()) {
                if (o.bond() || !o.buy() || o.company() != c) continue;
                double price = o.limit() > 0 ? o.limit() : fair[c];
                if (price > 0) units += o.amount() / price;
            }
        }
        return units;
    }

    /** The room a buy of the hand's has under the cap, and the rule's bid at the step: the cap less what the fund holds of the company and the hand's buys on order, never under nothing. */
    public double fundRoom(Equity register, TreasuryFund fund, int c) {
        if (register == null || c < 0 || c >= n) return 0;
        return Math.max(0, TreasuryFund.OWNERSHIP_LIMIT * register.getShares(c)
                - (register.getCityMarketShares(c) + handOnOrder(fund, c)));
    }

    /** ...the most of the rule's bid that may still fill between steps: that room, or no limit with no buy of the hand's on the company. */
    private double ruleRoom(int c) {
        double hand = handOnOrder(fund, c);
        return hand > 0 ? fundRoom(register, fund, c) : Double.POSITIVE_INFINITY;
    }

    /** The money the rule's share bids could still take under the caps (RB1): the room fundRoom() leaves on every listed company at the bid the rule posts, unlimited when there is no register or fund to read, so nothing is found idle on a room it cannot see (TreasuryFund.idleCash()). */
    public double fundShareRoom() {
        if (register == null || fund == null) return Double.POSITIVE_INFINITY;
        double room = 0;
        for (int c = 0; c < n; c++) {
            if (register.getShares(c) > 0 && !atFloor(c)) {
                room += fundRoom(register, fund, c) * fair[c] * (1 + TreasuryFund.RULE_PREMIUM);
            }
        }
        return room;
    }

    /**
     * Everything the fund could hold of a company on its market book were
     * every buy of its on it to fill, with `more` units of a new buy of the
     * hand's among them: what it holds, the hand's buys, and the rule's bid on
     * the book as far as the room they leave lets it fill.
     */
    public double fundCouldHold(Equity register, TreasuryFund fund, int c, double more) {
        if (register == null || c < 0 || c >= n) return 0;
        double held = register.getCityMarketShares(c), hand = handOnOrder(fund, c) + Math.max(0, more);
        double rule = books[c].resting(FUND, OrderBook.Side.BUY);
        if (hand > 0) rule = Math.min(rule, Math.max(0, TreasuryFund.OWNERSHIP_LIMIT * register.getShares(c) - held - hand));
        return held + hand + rule;
    }

    /** What the city's fund holds of every company, both books, at the price: the fund's shares' mark. */
    public double cityValue(Equity register) {
        double total = 0;
        for (int c = 0; c < n; c++) total += register.getCityShares(c) * cityMark(c);
        return total;
    }

    /** ...its market book alone. */
    public double cityMarketValue(Equity register) {
        double total = 0;
        for (int c = 0; c < n; c++) total += register.getCityMarketShares(c) * cityMark(c);
        return total;
    }

    /* =====================================================================
       A HOUSEHOLD SHORT OF MONEY SELLS, mid-month, in the waterfall
       ===================================================================== */

    /**
     * A cell short of money asks, in each company it holds, the price at
     * which the dividend it gives up yields its own borrowing rate - pro rata
     * by what it holds at that price, for no more than it is short. What
     * rests at that price or better fills now at the resting price; the rest
     * waits on the book until the step withdraws it. A company that pays
     * nothing is asked at the dealer's old bid, fair value less half SPREAD:
     * selling it costs no dividend, so any fair price beats credit.
     *
     * @param needPer cash wanted, per household of the cell
     * @return cash raised now, per household
     */
    double sellForHousehold(Equity register, Bank bank, HouseholdBalance households, Household cell, double needPer) {
        if (register == null || cell == null || !(needPer > 0) || cell.households() <= 0) return 0;
        if (this.register == null) attach(register, households, bank, companies, month);
        if (this.households == null) this.households = households;
        double rate = Math.max(0, cell.rate);
        double[] limit = new double[n];
        double worth = 0;
        for (int c = 0; c < n; c++) {
            if (!(cell.shares[c] > 0) || register.getShares(c) <= 0 || atFloor(c)) continue;
            double d = register.dividendPerShareAnnual(c);
            limit[c] = d > 0 && rate > 0 ? d / rate : fair[c] * (1 - SPREAD / 2);
            worth += cell.shares[c] * cell.households() * limit[c];
        }
        if (!(worth > 0)) return 0;
        double need = needPer * cell.households();
        double share = Math.min(1, need / worth);
        String who = CELL + cell.key();
        selling = cell;
        raised = 0;
        try {
            for (int c = 0; c < n; c++) {
                if (!(limit[c] > 0)) continue;
                double q = cell.shares[c] * cell.households() * share;
                post(c, who, OrderBook.Side.SELL, limit[c], q);
            }
        } finally {
            selling = null;
        }
        // Sized at its own ask, filled at the bids' prices, which are higher:
        // what it raised past what it was short is banked, not spent.
        if (raised > need) {
            cell.savings += (raised - need) / cell.households();
            raised = need;
        }
        return raised / cell.households();
    }

    /** The cell selling in the waterfall right now, whose proceeds go back to its waterfall rather than into its savings. */
    private Household selling;
    private double raised;

    /* =========================== one order, settled =========================== */

    /**
     * ONE ORDER ON A COMPANY'S BOOK, SETTLED AGAINST THE CITY, between two
     * steps: for FundLedgerCheck (0.7.39), which causes a seller or a buyer at
     * a price it names and then the fund's order against it, and reads back
     * the fills the book reports; and for SaveFileCheck's fixture, a share
     * the fund buys from the world before its save. The month never calls it.
     */
    List<OrderBook.Fill> tradeForCheck(int c, String who, OrderBook.Side side, double price, double quantity) {
        return books[c].submit(who, side, price, quantity, month, clearing(c));
    }

    /**
     * A short's record set to figures a save has to carry back, none of them the same as another's, for SaveFileCheck's fixture (EM2): one
     * company's lending fees this month and the life counters - a margin call, a recall and the rest, which a fixture cannot cause on demand
     * beside the position itself. The month never calls it.
     */
    void stampShortRecordForCheck(int c) {
        feeToCells[c] = 1.25; feeToFund[c] = .75;
        lifeShortSold = 91.5; lifeShortSoldValue = 1_234.5; lifeShortCovered = 33.25; lifeShortCoveredValue = 456.75; lifeLendingFees = 7.125;
        lifeShortAsks = 17; lifeShortMonths = 41; lifeMarginCalls = 3; lifeRecalls = 2;
    }

    /** ...and the splits the step would make now: for FundLedgerCheck, after it has traded a share past SPLIT_AT. */
    void splitForCheck() { splitWhatNeedsIt(); }

    private void submit(int c, String who, OrderBook.Side side, double price, double quantity) {
        if (!(quantity > OrderBook.DUST) || !(price > 0) || !Double.isFinite(price)) return;
        if (side == OrderBook.Side.SELL) lifePostedSellBy[classOf(who)] += quantity * price(c);
        books[c].submit(who, side, price, quantity, month, clearing(c));
    }

    /**
     * A PRICE-TAKER'S ORDER: it takes what is on offer up to its
     * reservation - the most a buyer would pay for the yield it wants, the
     * least a seller would take - at the resting orders' prices, and rests
     * what is left AT THE MARKET: a buyer at the price or its reservation,
     * whichever is lower, a seller at whichever is higher.
     *
     * WHY NOT AT THE RESERVATION. Every rule here came from the dealer, where
     * it took a quote; none of them ever named the price it would wait at.
     * Rested at its reservation, a household bidding for the bank's shares at
     * a 1% yield sat on the book at five times their price, and the first
     * cell short of money that sold into it was paid five times what they
     * were worth - by the rule's arithmetic, not by anybody's choice. A
     * buyer who has taken everything offered below its reservation waits at
     * the price the market last cleared, which is what a limit order placed
     * "at the market" is.
     */
    private void post(int c, String who, OrderBook.Side side, double reservation, double quantity) {
        if (!(quantity > OrderBook.DUST) || !(reservation > 0) || !Double.isFinite(reservation)) return;
        if (side == OrderBook.Side.SELL) lifePostedSellBy[classOf(who)] += quantity * price(c);
        double took = 0;
        for (OrderBook.Fill f : books[c].submit(who, side, reservation, quantity, month, clearing(c), false)) took += f.quantity();
        double left = quantity - took;
        if (!(left > OrderBook.DUST)) return;
        double market = price(c);
        double limit = side == OrderBook.Side.BUY ? Math.min(reservation, market) : Math.max(reservation, market);
        if (!(limit > 0) || !Double.isFinite(limit)) return;
        books[c].submit(who, side, limit, left, month, clearing(c));
    }

    /**
     * Who sells, by class: the desk, the world, the leavers, a household cell, since 0.7.14 the city's fund, and since BO1 the
     * owner families (their own class: a cell that sells on a rule of its own and not the households') - for the fill rate by seller.
     */
    public static final int BY_DESK = 0, BY_WORLD = 1, BY_EMIGRANTS = 2, BY_HOUSEHOLDS = 3, BY_FUND = 4, BY_OWNERS = 5;
    private static int classOf(String who) {
        if (DESK.equals(who)) return BY_DESK;
        if (WORLD.equals(who) || WORLD_SHORT.equals(who)) return BY_WORLD;
        if (EMIGRANTS.equals(who) || TAX_EMIGRANTS.equals(who)) return BY_EMIGRANTS;
        if (isFund(who)) return BY_FUND;
        if ((CELL + OwnerHousehold.KEY).equals(who)) return BY_OWNERS;
        return BY_HOUSEHOLDS;
    }
    /**
     * Over the city's life, by seller class: what was offered for sale and
     * what of it sold, both in shares at the company's price when it
     * happened - so the ratio is a fill rate, as the book's own is, and not
     * a comparison of a seller's floor with the bid it was paid.
     */
    private final double[] lifePostedSellBy = new double[6], lifeFilledSellBy = new double[6];

    /** Company-months each of the desk's limits held its bid, in BOUND_ order: the last step's and the city's life (round 3). */
    private final int[] lastDeskBound = new int[5], lifeDeskBound = new int[5];
    public int getLastDeskBound(int which) { return lastDeskBound[which]; }
    public int getLifeDeskBound(int which) { return lifeDeskBound[which]; }
    public double getLifePostedSellBy(int who) { return lifePostedSellBy[who]; }
    public double getLifeFilledSellBy(int who) { return lifeFilledSellBy[who]; }

    private OrderBook.Clearing clearing(int c) {
        return new Settle(c);
    }

    /** Where each participant's money and shares are, for one company's book. */
    private final class Settle implements OrderBook.Clearing {
        final int c;
        Settle(int c) { this.c = c; }

        @Override public double capacity(String who, OrderBook.Side side, double price) {
            if (!(price > 0)) return 0;
            if (side == OrderBook.Side.BUY) {
                if (DESK.equals(who)) return deskCapacity(register, c, price);
                if (WORLD.equals(who)) return Double.POSITIVE_INFINITY;
                // ...the short only buys to cover what it is short (EM2).
                if (WORLD_SHORT.equals(who)) return shortShares[c];
                if (EMIGRANTS.equals(who) || TAX_EMIGRANTS.equals(who)) return 0;
                if (who.startsWith(CELL)) {
                    Household h = cellOf(who);
                    if (h == null) return 0;
                    double cash = h == buying ? Math.min(buyingBudget, spareOf(h)) : spareOf(h);
                    return Math.max(0, cash) / price;
                }
                // The city's fund, rule or hand (0.7.14): what its cash buys - the rule's,
                // less what the hand's buys hold of it (0.7.39, TreasuryFund.handReserve()),
                // and no further than the room under the cap they leave (ruleRoom()).
                if (FUND.equals(who)) return fund == null ? 0 : Math.min(fund.cashForTheRule() / price, ruleRoom(c));
                if (FUND_HAND.equals(who)) return fund == null ? 0 : Math.max(0, fund.getCash()) / price;
                if (companies == null || !who.equals(Equity.COMPANIES[c])) return 0;
                // A resting bid can fill before the next step: commitments and
                // spending since it was posted must still leave today's floor.
                double free = companies.till(c) - cushion(c) - companies.reserved(c);
                return Math.max(0, Math.min(buybackBudget[c], free)) / price;
            }
            if (DESK.equals(who)) return deskHolding(c);
            if (WORLD.equals(who)) return worldHolding(c);
            // ...and sells what the lenders still have to lend and the cap leaves, read now (EM2).
            if (WORLD_SHORT.equals(who)) return shortRoom(c);
            if (EMIGRANTS.equals(who)) return Math.max(0, Math.min(emigrantShares[c], register.getForeignShares(c) - register.foreignTaxShares(c)));
            if (TAX_EMIGRANTS.equals(who)) return register.foreignTaxShares(c);
            if (who.startsWith(CELL)) {
                Household h = cellOf(who);
                return h == null ? 0 : Math.max(0, h.shares[c] * h.households());
            }
            // ...its rule sells its market book only; its hand, anything it holds.
            if (FUND.equals(who)) return register.getCityMarketShares(c);
            if (FUND_HAND.equals(who)) return register.getCityShares(c);
            return 0;
        }

        /**
         * THE FUND NEVER BUYS A NEW ISSUE (0.7.14, Jerus's "new issues
         * only"): the desk's asks in the bank's own shares are new shares the
         * bank issues (deskHolding(), Bank.issuesOwnShares()), so they are
         * passed over for the fund, which keeps them for others - the city's
         * stake falls as the bank rebuilds. And the fund's rule and its hand
         * never trade with each other.
         */
        @Override public boolean mayTrade(String buyer, String seller) {
            if (isFund(buyer) && isFund(seller)) return false;
            // ...nor the world with itself: its long and its short never trade (EM2).
            if ((WORLD.equals(buyer) && WORLD_SHORT.equals(seller)) || (WORLD_SHORT.equals(buyer) && WORLD.equals(seller))) return false;
            return !(c == Equity.BANK && DESK.equals(seller) && isFund(buyer));
        }

        @Override public void settle(String buyer, String seller, double q, double price) {
            double cash = q * price;
            boolean cellSells = seller.startsWith(CELL), cellBuys = buyer.startsWith(CELL);
            // ...the world's short sells abroad and buys from the world, as its long does (EM2): what crosses the pools' edge is the same.
            boolean shortSells = WORLD_SHORT.equals(seller), shortBuys = WORLD_SHORT.equals(buyer);
            boolean worldBuys = WORLD.equals(buyer) || shortBuys;
            boolean abroadSells = WORLD.equals(seller) || EMIGRANTS.equals(seller) || TAX_EMIGRANTS.equals(seller) || shortSells;
            boolean deskSells = DESK.equals(seller), deskBuys = DESK.equals(buyer);
            boolean companyBuys = companies != null && buyer.equals(Equity.COMPANIES[c]) && c != Equity.BANK;
            boolean fundBuys = isFund(buyer) && fund != null, fundSells = isFund(seller) && fund != null;

            /* ---- the seller gives up the shares and is paid ---- */
            if (deskSells) {
                if (c == Equity.BANK) {
                    register.issueOwn(c, q);
                    dealer.issueOwnShares(cash);
                    ownSoldThisMonth += q;
                } else {
                    register.moveDesk(c, -q);
                    dealer.deskReceives(cash);
                    if (isExcessPrice(c, price)) lifeExcessSold += cash;
                }
            } else if (WORLD.equals(seller)) {
                register.moveForeign(c, -q);
            } else if (shortSells) {
                // ...the short sells shares it borrowed: it is short that many more and holds INITIAL_MARGIN times the sale against
                // them; the register moves nothing, the buyer's holding rising below as it does for any purchase (EM2).
                shortShares[c] += q;
                shortCollateral[c] += INITIAL_MARGIN * cash;
                lifeShortSold += q;
                lifeShortSoldValue += cash;
            } else if (TAX_EMIGRANTS.equals(seller)) {
                register.moveForeign(c, -q);
                double retained = register.sellForeignTaxShares(c, q, cash);
                taxEmigrantsGross[c] += cash; taxEmigrantsRetained[c] += retained;
                emigrantsPaid[c] += cash; lifeEmigrantsPaid += cash;
            } else if (EMIGRANTS.equals(seller)) {
                register.moveForeign(c, -q);
                emigrantShares[c] = Math.max(0, emigrantShares[c] - q);
                emigrantsPaid[c] += cash;
                lifeEmigrantsPaid += cash;
            } else if (cellSells) {
                Household h = cellOf(seller);
                double net = households.sellShares(h, c, q / h.households(), price) * h.households();
                if (h == selling) {
                    raised += net;
                } else {
                    h.savings += net / h.households();
                }
            } else if (FUND.equals(seller)) {
                double marketBefore = register.getCityMarketShares(c);
                register.moveCity(c, -q);
                fund.noteSold(cash, false);
                // ...and what it cost, out of the market lot (0.7.39, FundLedger).
                fund.getLedger().soldShare(Equity.COMPANIES[c], false, q, price, 0, marketBefore, 0, 0, month);
            } else if (FUND_HAND.equals(seller)) {
                double rescueBefore = register.getCityRescueShares(c);
                double marketBefore = register.getCityMarketShares(c);
                double rescueCostBefore = fund.getRescueCost();
                double fromRescue = register.sellCityByHand(c, q);
                fund.noteSold(cash, false);
                fund.noteRescueSold(fromRescue, rescueBefore, cash * fromRescue / q);
                fund.getLedger().soldShare(Equity.COMPANIES[c], true, q, price, fromRescue, marketBefore,
                        rescueBefore, rescueCostBefore, month);
                fund.handFilled(false, c, false, q, cash);
            }

            /* ---- the buyer pays and takes them ---- */
            if (deskBuys) {
                if (c == Equity.BANK) {
                    register.cancelOwn(c, q);
                    dealer.buyBackOwnShares(cash);
                    ownBoughtThisMonth += q;
                } else {
                    register.moveDesk(c, q);
                    dealer.deskPays(cash);
                }
            } else if (WORLD.equals(buyer)) {
                register.moveForeign(c, q);
            } else if (shortBuys) {
                // ...the short covers: the seller's holding already fell, the short falls by as much and the collateral goes back pro rata (EM2).
                double was = shortShares[c];
                double released = was > 0 ? shortCollateral[c] * Math.min(1, q / was) : 0;
                shortCollateral[c] = Math.max(0, shortCollateral[c] - released);
                shortShares[c] = Math.max(0, was - q);
                if (shortShares[c] <= OrderBook.DUST) { shortShares[c] = 0; shortCollateral[c] = 0; }
                lifeShortCovered += q;
                lifeShortCoveredValue += cash;
            } else if (cellBuys) {
                Household h = cellOf(buyer);
                h.shares[c] += q / h.households();
                h.basis[c] += cash / h.households();
                h.savings -= cash / h.households();
                if (h == buying) {
                    // What a fill leaves of the budget is a subtraction residue, measured against the budget it came from
                    // (MoneyAudit.RELATIVE_TOLERANCE): a remainder at its roundoff is spent, not a next order (CUR1: the 80's seed 12,
                    // m1808, 8e-10 shares left to buy in one twin and 1.6e-9 in the other, one under the book's dust and one over).
                    double was = buyingBudget;
                    buyingBudget -= cash;
                    if (buyingBudget <= MoneyAudit.RELATIVE_TOLERANCE * was) buyingBudget = 0;
                }
            } else if (companyBuys) {
                companies.payBuyback(c, cash);
                register.retire(c, q, cash);
                buybackBudget[c] = Math.max(0, buybackBudget[c] - cash);
            } else if (fundBuys) {
                register.moveCity(c, q);
                fund.noteBought(cash, false);
                // ...into the market lot, at what it paid (0.7.39, FundLedger).
                fund.getLedger().boughtShare(Equity.COMPANIES[c], FUND_HAND.equals(buyer), q, price, fair[c], month);
                if (FUND_HAND.equals(buyer)) fund.handFilled(false, c, true, q, cash);
            }

            /* ---- and what crossed the pools' edge, for the audit ---- */
            if (deskSells && cellBuys) soldToHouseholds[c] += cash;
            if (deskSells && worldBuys) soldAbroad[c] += cash;
            if (deskSells && companyBuys) buybackToDesk[c] += cash;
            if (cellSells && deskBuys) boughtFromHouseholds[c] += cash;
            if (abroadSells && deskBuys) boughtFromAbroad[c] += cash;
            if (cellSells && companyBuys) buybackToHouseholds[c] += cash;
            if (abroadSells && companyBuys) buybackAbroad[c] += cash;
            if (abroadSells && cellBuys) householdsBoughtAbroad[c] += cash;
            if (cellSells && worldBuys) householdsSoldAbroad[c] += cash;
            // ...and the city's fund, a pool (0.7.14): with a cell, or the world.
            if (cellSells && fundBuys) fundBoughtFromHouseholds[c] += cash;
            if (abroadSells && fundBuys) fundBoughtAbroad[c] += cash;
            if (fundSells && cellBuys) fundSoldToHouseholds[c] += cash;
            if (fundSells && worldBuys) fundSoldAbroad[c] += cash;
            if (cellSells && cellBuys) {
                betweenHouseholds[c] += cash;
                betweenHouseholdsTrades[c]++;
                lifeBetweenHouseholds += cash;
                lifeBetweenHouseholdsTrades++;
            }
            // ...and the lending book follows the short, the buyer's holding and the seller's having moved (EM2).
            if (shortSells || shortBuys) restrikeLentBook(c);
            volume[c] += q;
            lifetimeVolume += q;
            lifeFilledSellBy[classOf(seller)] += q * price(c);
        }
    }

    /** The cell a participant's name is, or null. */
    private Household cellOf(String who) {
        return households == null ? null : households.cellByKey(who.substring(CELL.length()));
    }

    /* =====================================================================
       SPLITS
       ===================================================================== */

    /**
     * A split or a consolidation, by a power of ten, outside the wage band.
     * Its geometric middle is the price yardstick. Every count on
     * the register, in every household, on the desk and on the book moves by
     * the factor; every price by its inverse. Value is untouched.
     */
    private void splitWhatNeedsIt() {
        double wage = companies == null ? 0 : companies.averageMonthlyWage();
        if (!(wage > 0) || !Double.isFinite(wage)) return;
        double target = wage * Math.sqrt(SPLIT_AT * CONSOLIDATE_BELOW);
        for (int c = 0; c < n; c++) {
            if (register.getShares(c) <= 0) continue;
            // A company worth nothing is not consolidated into nothing.
            if (atFloor(c)) continue;
            double quote = price(c);
            if (quote <= wage * SPLIT_AT && quote >= wage * CONSOLIDATE_BELOW) continue;
            double k = Math.pow(10, Math.floor(Math.log10(quote / target)));
            if (!(k > 0) || !Double.isFinite(k) || k == 1) continue;
            register.split(c, k);
            if (households != null) households.splitShares(c, k);
            books[c].split(k);
            fair[c] /= k;
            emigrantShares[c] *= k;
            // ...what is short and who lends it count shares, so move by the factor; the collateral is money and does not (EM2).
            shortShares[c] *= k; lentCells[c] *= k; lentFund[c] *= k;
            volume[c] *= k;
            split[c] = k;
            splitFactor[c] *= k;
            // ...the fund's cost stands; its average a share and the player's orders on the book move
            // with the count (0.7.39): a row on its record.
            if (fund != null) fund.noteSplit(c, k, month);
        }
    }

    /**
     * New shares issued for nothing in (REV-FWR1 3: the city's warrants
     * exercised cashless at their expiry): the company is worth what it was
     * across more shares, so its last trade and its fair value move by `f`,
     * the shares before over the shares after, and the register's last price
     * with them. The orders resting on its book stay as they were placed
     * (OrderBook.diluteLast(), REV-FWR1 delta 3): the quote, which they bound,
     * settles at the next trades. A split's price half without its counts:
     * nobody's holding moves. The next step strikes fair value afresh on the
     * new count, as this does.
     */
    void diluteFor(int c, double f) {
        if (!(f > 0) || f >= 1 || !Double.isFinite(f)) return;
        books[c].diluteLast(f);
        fair[c] *= f;
        register.reprice(c, f);
    }

    /* ------------------------------- reading ------------------------------- */

    public double getSoldToHouseholds(int c)     { return soldToHouseholds[c]; }
    public double getBoughtFromHouseholds(int c) { return boughtFromHouseholds[c]; }
    public double getSoldAbroad(int c)           { return soldAbroad[c]; }
    public double getBoughtFromAbroad(int c)     { return boughtFromAbroad[c]; }
    public double getEmigrantsPaid(int c)        { return emigrantsPaid[c]; }
    public double getBuybackToHouseholds(int c)  { return buybackToHouseholds[c]; }
    public double getBuybackToDesk(int c)        { return buybackToDesk[c]; }
    public double getBuybackAbroad(int c)        { return buybackAbroad[c]; }
    /** The households' cells bought from the world or from leavers this month (0.7.12 round 2): their savings out, a financial outflow (MoneyAudit's pair since LF1b). */
    public double getHouseholdsBoughtAbroad(int c) { return householdsBoughtAbroad[c]; }
    /** ...and sold to the world: a financial inflow into their savings. */
    public double getHouseholdsSoldAbroad(int c) { return householdsSoldAbroad[c]; }
    /** What one cell paid another for shares this month: a transfer inside the households. */
    public double getBetweenHouseholds(int c)    { return betweenHouseholds[c]; }
    public int getBetweenHouseholdsTrades(int c) { return betweenHouseholdsTrades[c]; }
    /** Shares that changed hands this month. */
    public double getVolume(int c)               { return volume[c]; }
    public double getLifetimeVolume()            { return lifetimeVolume; }
    /** This month's split factor: 100 for a hundred-for-one, .01 for a consolidation, 0 for none. */
    public double getSplit(int c)                { return split[c]; }
    /** Shares today for one share at the founding. */
    public double getSplitFactor(int c)          { return splitFactor[c]; }

    /**
     * A saved split factor as the load carries it (FC2): every positive factor as it was saved, however deep the
     * consolidations went; 1e-12 only for none, a negative or a NaN - the floor the load always put under a factor, which
     * until FC2 also rewrote a genuine one under it (a company consolidated past a trillion to one loaded at a trillion,
     * and the reloaded city priced its founding shares off it: SaveFileCheck's REV-HC1 P5).
     */
    static double carriedSplitFactor(double saved) {
        return saved > 0 ? saved : 1e-12;
    }
    /** The price per FOUNDING share: continuous through every split. The price history is this. */
    public double pricePerFoundingShare(int c)   { return price(c) * splitFactor[c]; }
    /** ...and the register's reckoning, the same way. */
    public double fairPerFoundingShare(int c)    { return fair[c] * splitFactor[c]; }
    /** This month's leavers' shares still offered. */
    public double getEmigrantShares(int c)       { return emigrantShares[c]; }
    /** What a company's buyback bid may still spend this month. */
    public double getBuybackBudget(int c)        { return buybackBudget[c]; }

    /** What the desk has resting, shares, on one side of one company's book. */
    public double deskResting(int c, OrderBook.Side side) { return books[c].resting(DESK, side); }

    /** The best price a participant has resting on a company's book, bid or ask - NaN with none. For the screens. */
    public double bestBidOf(int c, String who) {
        for (OrderBook.Order o : books[c].bids()) if (o.who().equals(who)) return o.price();
        return Double.NaN;
    }
    public double bestAskOf(int c, String who) {
        for (OrderBook.Order o : books[c].asks()) if (o.who().equals(who)) return o.price();
        return Double.NaN;
    }

    /* ---- the last step's books and the city's life, for the screens and the playtest ---- */

    /** At the last step, every book together: the value asked to sell (at the price), the value that filled, the sell orders posted and those that waited, and the trades. */
    public double getLastPostedSellValue() { return lastPostedSellValue; }
    public double getLastFilledValue()     { return lastFilledValue; }
    public int getLastSellsPosted()        { return lastSellsPosted; }
    public int getLastSellsWaited()        { return lastSellsWaited; }
    public int getLastTrades()             { return lastTrades; }
    /** ...and over the city's life. */
    public double getLifePostedSellValue() { return lifePostedSellValue; }
    public double getLifeFilledValue()     { return lifeFilledValue; }
    public int getLifeSellsPosted()        { return lifeSellsPosted; }
    public int getLifeSellsWaited()        { return lifeSellsWaited; }
    public int getLifeTrades()             { return lifeTrades; }
    public double getLifeTurnover()        { return lifeTurnover; }
    public double getLifeBetweenHouseholds() { return lifeBetweenHouseholds; }
    /** What leavers offered on the way out, at their ask, and what they were paid, over the city's life. */
    public double getLifeEmigrantsOffered() { return lifeEmigrantsOffered; }
    public double getLifeEmigrantsPaid()    { return lifeEmigrantsPaid; }
    public int getLifeBetweenHouseholdsTrades() { return lifeBetweenHouseholdsTrades; }

    private double sum(double[] a) { double s = 0; for (double v : a) s += v; return s; }
    public double getSoldToHouseholds()     { return sum(soldToHouseholds); }
    public double getBoughtFromHouseholds() { return sum(boughtFromHouseholds); }
    public double getSoldAbroad()           { return sum(soldAbroad); }
    public double getBoughtFromAbroad()     { return sum(boughtFromAbroad); }
    public double getEmigrantsPaid()        { return sum(emigrantsPaid); }
    public double getBuybackToHouseholds()  { return sum(buybackToHouseholds); }
    public double getBuybackToDesk()        { return sum(buybackToDesk); }
    public double getHouseholdsBoughtAbroad() { return sum(householdsBoughtAbroad); }
    public double getHouseholdsSoldAbroad() { return sum(householdsSoldAbroad); }
    public double getBetweenHouseholds()    { return sum(betweenHouseholds); }
    public int getBetweenHouseholdsTrades() { int s = 0; for (int v : betweenHouseholdsTrades) s += v; return s; }

    /**
     * The desk's trading in the city's shares, the bank's own left out
     * (0.7.9): each total less the bank's line, because its own shares are
     * capital since 0.7.8 (Bank.buyBackOwnShares()), not the desk's trading.
     */
    public double deskSoldToHouseholds()     { return getSoldToHouseholds() - getSoldToHouseholds(Equity.BANK); }
    /** ...sold abroad. */
    public double deskSoldAbroad()           { return getSoldAbroad() - getSoldAbroad(Equity.BANK); }
    /** ...bought from the households. */
    public double deskBoughtFromHouseholds() { return getBoughtFromHouseholds() - getBoughtFromHouseholds(Equity.BANK); }
    /** ...and bought from abroad. */
    public double deskBoughtFromAbroad()     { return getBoughtFromAbroad() - getBoughtFromAbroad(Equity.BANK); }
    public double getBuybackAbroad()        { return sum(buybackAbroad); }
    public double getVolume()               { return sum(volume); }

    /** The city's fund with the cells and the world this month (0.7.14): what it paid them and what they paid it - MoneyAudit's four lines. */
    public double getFundBoughtFromHouseholds() { return sum(fundBoughtFromHouseholds); }
    public double getFundBoughtAbroad()         { return sum(fundBoughtAbroad); }
    public double getFundSoldToHouseholds()     { return sum(fundSoldToHouseholds); }
    public double getFundSoldAbroad()           { return sum(fundSoldAbroad); }

    /* ---- the shorts (EM2) ---- */

    /** Whether the world sells short at all. */
    public boolean isShortSelling()                  { return shortSelling; }
    /** Switches the world's short selling on or off: for the checks, and -Dplaytest.shorts=off, to see the market without it. */
    void setShortSelling(boolean on)                 { shortSelling = on; }
    /** Shares the world is short of one company, and the collateral held against them. */
    public double shortShares(int c)                 { return shortShares[c]; }
    public double shortCollateral(int c)             { return shortCollateral[c]; }
    /** ...of those, the shares the households' cells lend and the fund's market book lends: they add to the shares short (lent by none, with none to lend). */
    public double lentByCells(int c)                 { return lentCells[c]; }
    public double lentByFund(int c)                  { return lentFund[c]; }
    /** The shares the world is short of one company as a share of those outstanding, for the sector screen (EM2): 0 with none short. */
    public double shortInterest(int c) {
        double outstanding = register == null ? 0 : register.getOutstanding(c);
        return outstanding > 0 ? shortShares[c] / outstanding : 0;
    }
    /** The fee a year the lenders are paid on a company now: lendingRate() at the shares short over those lendable. 0 with none short or none to lend. */
    public double lendingRateOf(int c) {
        double lendable = lendable(c);
        return shortShares[c] > OrderBook.DUST && lendable > 0 ? lendingRate(shortShares[c] / lendable) : 0;
    }
    /** What the world paid the cells and the fund this month for the shares lent, money. */
    public double lendingFeeToCells(int c)           { return feeToCells[c]; }
    public double lendingFeeToFund(int c)            { return feeToFund[c]; }
    public double lendingFeeThisMonth(int c)         { return feeToCells[c] + feeToFund[c]; }
    /** ...and in all companies, for MoneyAudit: the fund's part is cash in a pool, the cells' goes to their savings. */
    public double getLendingFeeToFund()              { return sum(feeToFund); }
    public double getLendingFeeToCells()             { return sum(feeToCells); }
    /** What a company with no shares in issue wiped of the world's shares this month, and the short it closed there for nothing, money at the quote: MoneyAudit's two valuation lines (LF1c). */
    public double getWorldSharesWiped()              { return worldSharesWiped; }
    public double getShortClosedForNothing()         { return shortClosedForNothing; }
    /** Over the city's life: shares sold short and what they fetched, shares covered and what that cost, company-months an ask was posted and a short stood open, margin calls and recalls, and the fees paid. */
    public double getLifeShortSold()                 { return lifeShortSold; }
    public double getLifeShortSoldValue()            { return lifeShortSoldValue; }
    public double getLifeShortCovered()              { return lifeShortCovered; }
    public double getLifeShortCoveredValue()         { return lifeShortCoveredValue; }
    public int getLifeShortAsks()                    { return lifeShortAsks; }
    public int getLifeShortMonths()                  { return lifeShortMonths; }
    public int getLifeMarginCalls()                  { return lifeMarginCalls; }
    public int getLifeRecalls()                      { return lifeRecalls; }
    public double getLifeLendingFees()               { return lifeLendingFees; }

    /* ------------------------------- saving ------------------------------- */

    /** Slots per company in the old dealer's array before the split factor joined (the exchange's first night): its quote, fair value and demand. */
    public static final int SLOTS_BEFORE_SPLITS = 3;
    /** ...and after: the quote, fair value, demand and split factor, four a company - what a save from before 0.7.12 round 2 carries (restore(String[], double[])). */
    public static final int SLOTS = SLOTS_BEFORE_SPLITS + 1;

    /**
     * The market in a save (0.7.12, round 2), carried by Gson as it stands:
     * every book with the orders resting on it - a cell's bid posted at the
     * step is what the next month's waterfall sells into - fair value and
     * the split factor, what the leavers and the companies' buybacks still
     * have on offer, and the record the screens read.
     */
    public static final class State implements Cloneable {
        String[] keys;
        List<OrderBook> books;
        double[] fair, splitFactor, emigrantShares, buybackBudget;
        double[] taxEmigrantsGross, taxEmigrantsRetained;
        /** What fair value was struck on (EM1): each company's spare money, its net income over the last year and what its money earns it, totals. Null in a save from before them: the next step strikes them. */
        double[] spare, earnings, moneyIncome;
        /**
         * The world's short and who lends it (EM2), per company in keys' order: the shares short, the collateral held against them (money), the shares
         * the cells and the fund lend, and the month's lending fee each was paid (money, a flow the screen reads the month after a load), and what the
         * short has paid at the dividends over the city's life (money; the register's, Equity.getLifetimeShortPays()). Null in a save from before them:
         * nothing is short, and an old save needs no conversion.
         */
        double[] shortShares, shortCollateral, lentCells, lentFund, feeToCells, feeToFund, shortPays;
        /** ...and over the city's life: shares sold short and their value, covered and their value, the fees paid, the company-months an ask was posted and a short stood open, the margin calls and the recalls. Zero in a save from before them. */
        double lifeShortSold, lifeShortSoldValue, lifeShortCovered, lifeShortCoveredValue, lifeLendingFees;
        int lifeShortAsks, lifeShortMonths, lifeMarginCalls, lifeRecalls;
        double[] life;
        double[] last;

        /**
         * A copy that shares nothing with this state (UP1, 2026-10-22):
         * toState() lists the exchange's own books, which the months go on
         * trading into while the autosave is written. A clone, so a field
         * added later is in it; each book with its resting orders and each
         * array are copied.
         */
        State copy() {
            try {
                State c = (State) super.clone();
                c.keys = keys == null ? null : keys.clone();
                c.books = SaveCopy.list(books, OrderBook::copy);
                c.fair = fair == null ? null : fair.clone();
                c.splitFactor = splitFactor == null ? null : splitFactor.clone();
                c.emigrantShares = emigrantShares == null ? null : emigrantShares.clone();
                c.taxEmigrantsGross = taxEmigrantsGross == null ? null : taxEmigrantsGross.clone();
                c.taxEmigrantsRetained = taxEmigrantsRetained == null ? null : taxEmigrantsRetained.clone();
                c.buybackBudget = buybackBudget == null ? null : buybackBudget.clone();
                c.spare = spare == null ? null : spare.clone();
                c.earnings = earnings == null ? null : earnings.clone();
                c.moneyIncome = moneyIncome == null ? null : moneyIncome.clone();
                c.shortShares = shortShares == null ? null : shortShares.clone();
                c.shortCollateral = shortCollateral == null ? null : shortCollateral.clone();
                c.lentCells = lentCells == null ? null : lentCells.clone();
                c.lentFund = lentFund == null ? null : lentFund.clone();
                c.feeToCells = feeToCells == null ? null : feeToCells.clone();
                c.feeToFund = feeToFund == null ? null : feeToFund.clone();
                c.shortPays = shortPays == null ? null : shortPays.clone();
                c.life = life == null ? null : life.clone();
                c.last = last == null ? null : last.clone();
                return c;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }
    }

    public State toState() {
        State s = new State();
        s.keys = Equity.COMPANIES.clone();
        s.books = new ArrayList<>(java.util.Arrays.asList(books));
        s.fair = fair.clone();
        s.splitFactor = splitFactor.clone();
        s.emigrantShares = emigrantShares.clone();
        s.taxEmigrantsGross = taxEmigrantsGross.clone(); s.taxEmigrantsRetained = taxEmigrantsRetained.clone();
        s.buybackBudget = buybackBudget.clone();
        s.spare = spare.clone();
        s.earnings = earnings.clone();
        s.moneyIncome = moneyIncome.clone();
        // ...the world's short, its lenders and its fees (EM2); what the short paid at the dividends is the register's, or what a load left waiting for it.
        s.shortShares = shortShares.clone();
        s.shortCollateral = shortCollateral.clone();
        s.lentCells = lentCells.clone();
        s.lentFund = lentFund.clone();
        s.feeToCells = feeToCells.clone();
        s.feeToFund = feeToFund.clone();
        s.shortPays = new double[n];
        for (int c = 0; c < n; c++) {
            s.shortPays[c] = restoredShortPays != null ? restoredShortPays[c] : register != null ? register.getLifetimeShortPays(c) : 0;
        }
        s.lifeShortSold = lifeShortSold; s.lifeShortSoldValue = lifeShortSoldValue;
        s.lifeShortCovered = lifeShortCovered; s.lifeShortCoveredValue = lifeShortCoveredValue; s.lifeLendingFees = lifeLendingFees;
        s.lifeShortAsks = lifeShortAsks; s.lifeShortMonths = lifeShortMonths;
        s.lifeMarginCalls = lifeMarginCalls; s.lifeRecalls = lifeRecalls;
        s.life = new double[] { lifetimeVolume, lifePostedSellValue, lifeFilledValue, lifeBetweenHouseholds, lifeTurnover,
                lifeSellsPosted, lifeSellsWaited, lifeTrades, lifeBetweenHouseholdsTrades,
                lifeEmigrantsOffered, lifeEmigrantsPaid,
                lifePostedSellBy[0], lifePostedSellBy[1], lifePostedSellBy[2], lifePostedSellBy[3],
                lifeFilledSellBy[0], lifeFilledSellBy[1], lifeFilledSellBy[2], lifeFilledSellBy[3],
                lifeDeskBound[0], lifeDeskBound[1], lifeDeskBound[2], lifeDeskBound[3], lifeRebalanceSold,
                lifeExcessOffered, lifeExcessSold,
                // ...and the city's fund as a seller (0.7.14).
                lifePostedSellBy[BY_FUND], lifeFilledSellBy[BY_FUND],
                // ...and what the cells sold on a share's value (EM1).
                lifeValueSold,
                // ...and the owner families as a seller (BO1).
                lifePostedSellBy[BY_OWNERS], lifeFilledSellBy[BY_OWNERS], lifeDeskBound[BOUND_STABLE] };
        s.last = new double[] { lastPostedSellValue, lastFilledValue, lastSellsPosted, lastSellsWaited, lastTrades,
                lastDeskBound[0], lastDeskBound[1], lastDeskBound[2], lastDeskBound[3], lastDeskBound[BOUND_STABLE] };
        return s;
    }

    /** @return false if the state is not one this build can read; nothing is changed */
    public boolean restore(State s) {
        if (s == null || s.keys == null || s.books == null || s.fair == null || s.splitFactor == null
                || s.books.size() != s.keys.length || s.fair.length != s.keys.length
                || s.splitFactor.length != s.keys.length) return false;
        reset();
        for (int i = 0; i < s.keys.length; i++) {
            int c = Equity.indexOf(s.keys[i]);
            if (c < 0) continue;
            OrderBook b = s.books.get(i);
            books[c] = b != null ? b : new OrderBook(Equity.COMPANIES[c]);
            fair[c] = s.fair[i];
            splitFactor[c] = carriedSplitFactor(s.splitFactor[i]);
            if (s.emigrantShares != null && i < s.emigrantShares.length) emigrantShares[c] = s.emigrantShares[i];
            if (s.taxEmigrantsGross != null && i < s.taxEmigrantsGross.length) taxEmigrantsGross[c] = s.taxEmigrantsGross[i];
            if (s.taxEmigrantsRetained != null && i < s.taxEmigrantsRetained.length) taxEmigrantsRetained[c] = s.taxEmigrantsRetained[i];
            if (s.buybackBudget != null && i < s.buybackBudget.length) buybackBudget[c] = s.buybackBudget[i];
            if (s.spare != null && i < s.spare.length) spare[c] = s.spare[i];
            if (s.earnings != null && i < s.earnings.length) earnings[c] = s.earnings[i];
            if (s.moneyIncome != null && i < s.moneyIncome.length) moneyIncome[c] = s.moneyIncome[i];
            // ...and the world's short (EM2): a save from before it has none, which is nothing short.
            if (s.shortShares != null && i < s.shortShares.length) shortShares[c] = s.shortShares[i];
            if (s.shortCollateral != null && i < s.shortCollateral.length) shortCollateral[c] = s.shortCollateral[i];
            if (s.lentCells != null && i < s.lentCells.length) lentCells[c] = s.lentCells[i];
            if (s.lentFund != null && i < s.lentFund.length) lentFund[c] = s.lentFund[i];
            if (s.feeToCells != null && i < s.feeToCells.length) feeToCells[c] = s.feeToCells[i];
            if (s.feeToFund != null && i < s.feeToFund.length) feeToFund[c] = s.feeToFund[i];
            if (s.shortPays != null && i < s.shortPays.length) {
                if (restoredShortPays == null) restoredShortPays = new double[n];
                restoredShortPays[c] = s.shortPays[i];
            }
        }
        lifeShortSold = s.lifeShortSold; lifeShortSoldValue = s.lifeShortSoldValue;
        lifeShortCovered = s.lifeShortCovered; lifeShortCoveredValue = s.lifeShortCoveredValue; lifeLendingFees = s.lifeLendingFees;
        lifeShortAsks = s.lifeShortAsks; lifeShortMonths = s.lifeShortMonths;
        lifeMarginCalls = s.lifeMarginCalls; lifeRecalls = s.lifeRecalls;
        handShortPaysToRegister();
        if (s.life != null && s.life.length >= 9) {
            lifetimeVolume = s.life[0]; lifePostedSellValue = s.life[1]; lifeFilledValue = s.life[2];
            lifeBetweenHouseholds = s.life[3]; lifeTurnover = s.life[4];
            lifeSellsPosted = (int) s.life[5]; lifeSellsWaited = (int) s.life[6];
            lifeTrades = (int) s.life[7]; lifeBetweenHouseholdsTrades = (int) s.life[8];
            if (s.life.length >= 11) { lifeEmigrantsOffered = s.life[9]; lifeEmigrantsPaid = s.life[10]; }
            if (s.life.length >= 19) {
                for (int k = 0; k < 4; k++) { lifePostedSellBy[k] = s.life[11 + k]; lifeFilledSellBy[k] = s.life[15 + k]; }
            }
            if (s.life.length >= 23) {
                for (int k = 0; k < 4; k++) lifeDeskBound[k] = (int) Math.round(s.life[19 + k]);
            }
            if (s.life.length >= 24) lifeRebalanceSold = s.life[23];
            if (s.life.length >= 26) { lifeExcessOffered = s.life[24]; lifeExcessSold = s.life[25]; }
            if (s.life.length >= 28) { lifePostedSellBy[BY_FUND] = s.life[26]; lifeFilledSellBy[BY_FUND] = s.life[27]; }
            if (s.life.length >= 29) lifeValueSold = s.life[28];
            if (s.life.length >= 31) { lifePostedSellBy[BY_OWNERS] = s.life[29]; lifeFilledSellBy[BY_OWNERS] = s.life[30]; }
            if (s.life.length >= 32) lifeDeskBound[BOUND_STABLE] = (int) Math.round(s.life[31]);
        }
        if (s.last != null && s.last.length >= 5) {
            lastPostedSellValue = s.last[0]; lastFilledValue = s.last[1];
            lastSellsPosted = (int) s.last[2]; lastSellsWaited = (int) s.last[3]; lastTrades = (int) s.last[4];
            if (s.last.length >= 9) for (int k = 0; k < 4; k++) lastDeskBound[k] = (int) Math.round(s.last[5 + k]);
            if (s.last.length >= 10) lastDeskBound[BOUND_STABLE] = (int) Math.round(s.last[9]);
        }
        return true;
    }

    /**
     * A save from before the book (0.7.12 round 1 and earlier): the dealer's
     * array, SLOTS a company - its quote, fair value, the demand it carried
     * and the split factor. Fair value and the split factor come back as they
     * were; the dealer's last quote becomes the book's last price, so the
     * price a player last saw is where the market opens; the demand has
     * nowhere to go - a buyer the dealer could not fill is not an order.
     */
    public boolean restore(String[] keys, double[] saved) {
        if (keys == null || saved == null) return false;
        int slots = keys.length > 0 ? (saved.length - 1) / keys.length : 0;
        if (saved.length != keys.length * slots + 1
                || (slots != SLOTS && slots != SLOTS_BEFORE_SPLITS)) return false;
        reset();
        int i = 0;
        for (String key : keys) {
            int c = Equity.indexOf(key);
            if (c < 0) { i += slots; continue; }
            double mid = saved[i++];
            fair[c] = saved[i++];
            i++;                                   // the dealer's unfilled demand
            splitFactor[c] = slots >= SLOTS ? carriedSplitFactor(saved[i++]) : 1;
            if (mid > 0) books[c].seedLastPrice(mid);
        }
        lifetimeVolume = saved[i];
        return true;
    }

    /** After a load: whether the desk posts is the bank's to say, read off the bank as the next step will. */
    public void reopen(Bank bank) {
        deskOpen = hasDealerCapital(bank);
        dealer = bank;
    }

    public void reset() {
        for (int c = 0; c < n; c++) books[c] = new OrderBook(Equity.COMPANIES[c]);
        java.util.Arrays.fill(fair, Equity.FOUNDING_PRICE);
        java.util.Arrays.fill(splitFactor, 1);
        java.util.Arrays.fill(emigrantShares, 0);
        java.util.Arrays.fill(taxEmigrantsGross, 0); java.util.Arrays.fill(taxEmigrantsRetained, 0);
        java.util.Arrays.fill(buybackBudget, 0);
        java.util.Arrays.fill(spare, 0);
        java.util.Arrays.fill(earnings, 0);
        java.util.Arrays.fill(moneyIncome, 0);
        java.util.Arrays.fill(shortShares, 0);
        java.util.Arrays.fill(shortCollateral, 0);
        java.util.Arrays.fill(lentCells, 0);
        java.util.Arrays.fill(lentFund, 0);
        java.util.Arrays.fill(quoteBefore, 0);
        lifeShortSold = lifeShortSoldValue = lifeShortCovered = lifeShortCoveredValue = lifeLendingFees = 0;
        lifeShortAsks = lifeShortMonths = lifeMarginCalls = lifeRecalls = 0;
        restoredShortPays = null;
        lifetimeVolume = lifePostedSellValue = lifeFilledValue = lifeBetweenHouseholds = lifeTurnover = 0;
        lifeEmigrantsOffered = lifeEmigrantsPaid = 0;
        java.util.Arrays.fill(lifePostedSellBy, 0);
        java.util.Arrays.fill(lifeFilledSellBy, 0);
        java.util.Arrays.fill(lastDeskBound, 0);
        java.util.Arrays.fill(lifeDeskBound, 0);
        lifeRebalanceSold = lifeValueSold = 0;
        lifeExcessOffered = lifeExcessSold = 0;
        java.util.Arrays.fill(lastExcessOffered, 0);
        lifeSellsPosted = lifeSellsWaited = lifeTrades = lifeBetweenHouseholdsTrades = 0;
        lastPostedSellValue = lastFilledValue = 0;
        lastSellsPosted = lastSellsWaited = lastTrades = 0;
        deskOpen = false;
        startMonth();
    }

    /** Prices and the month's cash in the new unit; share counts do not move. */
    public void redenominate(double scale) {
        minFair *= scale;
        minDealerEquity *= scale;
        householdCashDust *= scale;
        for (int c = 0; c < n; c++) {
            books[c].redenominate(scale, false);
            fair[c] *= scale;
            buybackBudget[c] *= scale;
            spare[c] *= scale; earnings[c] *= scale; moneyIncome[c] *= scale;
            soldToHouseholds[c] *= scale; boughtFromHouseholds[c] *= scale;
            soldAbroad[c] *= scale; boughtFromAbroad[c] *= scale; emigrantsPaid[c] *= scale;
            taxEmigrantsGross[c] *= scale; taxEmigrantsRetained[c] *= scale;
            buybackToHouseholds[c] *= scale; buybackToDesk[c] *= scale; buybackAbroad[c] *= scale;
            householdsBoughtAbroad[c] *= scale; householdsSoldAbroad[c] *= scale; betweenHouseholds[c] *= scale;
            fundBoughtFromHouseholds[c] *= scale; fundBoughtAbroad[c] *= scale;
            fundSoldToHouseholds[c] *= scale; fundSoldAbroad[c] *= scale;
            // ...the shorts' collateral and the month's fees are money; what is short and lent are shares and stay (EM2).
            shortCollateral[c] *= scale; quoteBefore[c] *= scale;
            feeToCells[c] *= scale; feeToFund[c] *= scale;
        }
        worldSharesWiped *= scale; shortClosedForNothing *= scale;
        fundBondsValue *= scale;
        lastPostedSellValue *= scale; lastFilledValue *= scale;
        lifePostedSellValue *= scale; lifeFilledValue *= scale; lifeBetweenHouseholds *= scale; lifeTurnover *= scale;
        lifeEmigrantsOffered *= scale; lifeEmigrantsPaid *= scale;
        for (int k = 0; k < lifePostedSellBy.length; k++) { lifePostedSellBy[k] *= scale; lifeFilledSellBy[k] *= scale; }
        lifeRebalanceSold *= scale; lifeValueSold *= scale;
        lifeShortSoldValue *= scale; lifeShortCoveredValue *= scale; lifeLendingFees *= scale;
        lifeExcessOffered *= scale; lifeExcessSold *= scale;
        if (buying != null) buyingBudget *= scale;
    }
}
