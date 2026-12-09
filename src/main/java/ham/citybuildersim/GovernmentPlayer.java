package ham.citybuildersim;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The test player's annual response to the government's wealth, shared by the playtest and its measuring drivers.
 *
 * WHY (GV1/GV2, spec-wealth.md 3.2). Scripted income and property tax changes ignored the government's accumulating wealth and fought the
 * study's policy rule. This is a player's move, called by LongPlaytest after a successful January; Game never calls it for a live city.
 * Every lever it moves is open from the founding (OP1), so its first move can come in the first eligible January, month 13, with a full
 * year's revenue history.
 *
 * WHY IT READS THE TREASURY'S OWN POSITION (YTR1, folded into PW8, 2026-12-09). It read GovernmentView's wealth, which counts the vault's
 * foreign reserves and the fund at its marks, and it gave the taxes away while the treasury's own cash was nil. In PW8's trace the
 * playtest city filled its vault from m326 (207, then 18,199, then 33,478) and read 9.8 to 22 years rich, so by m410 the profit and sales
 * taxes were 0 and the pensions and EI at their caps, with the treasury's cash at -17 to -145. Seed 10's fund marked its rescue
 * warrants at 3.8e11. With those taxes gone, the playtest's ground rule (a quarter of the tax income) refused every ground bond, the
 * land ran out, and the city held at 5,000 to 8,000 people for a hundred years. A finance ministry gives back only what it holds: this
 * player reads positionYears(), with the vault left out and the fund at book, and gives nothing back while the cash is under
 * CASH_MONTHS of spending.
 */
public final class GovernmentPlayer {

    /** The prototype's annual profit-tax move: five percentage points, small enough to give each year's response a chance to work. */
    public static final double PROFIT_STEP = .05;
    /** The prototype's annual sales-tax move: two percentage points, since it taxes turnover rather than profit. */
    public static final double SALES_STEP = .02;
    /** The annual pension and EI move: five percentage points, the prototype's transfer step extended to both promised benefits. */
    public static final double TRANSFER_STEP = .05;
    /** The prototype's estimated poor-side profit-tax ceiling, to rebuild the buffer without an ever-rising tax. */
    public static final double POOR_PROFIT_MAX = .30;
    /** The prototype's poor-side sales-tax ceiling: stop at the tax's founding rate rather than raising the whole turnover bill further. */
    public static final double POOR_SALES_MAX = TaxPolicy.DEFAULT_INCOME_TAX;
    /** The prototype's estimated pension floor: rebuilding the buffer can trim a promise, but does not remove it. */
    public static final double POOR_PENSION_MIN = .30;
    /** EI's poor-side floor is its existing default replacement, so the rule unwinds its increases rather than cutting the founding benefit. */
    public static final double POOR_EI_MIN = Unemployment.DEFAULT_BENEFIT_RATE;
    /** The treasury's own cash this player keeps before giving anything back, in months of its spending (Game.monthOfSpending()): one, the month of net cash flows Canada's Department of Finance holds (Debt Management Report 2017-18, Part 1; YTR1). */
    public static final double CASH_MONTHS = 1;

    /** The January already considered for each city; weak keys let finished scratch cities go, without sharing a player's year across cities. */
    private static final Map<Game, Integer> considered = new WeakHashMap<>();

    private GovernmentPlayer() { }

    /**
     * Consider this completed January once, returning true only if at least one dial actually moved. Call only after a successful month:
     * a long skip reaches every January, a refused month never moves a dial, and loading a January does not replay a move already made.
     * An in-band or unmeasurable January also counts as considered: retrying it after another move cannot trigger a second annual review.
     * State survives separate run() calls on this Game; a newly loaded Game is a new player session and starts with its next completed month.
     */
    public static synchronized boolean step(Game g) {
        int month = g.getMonth();
        if (month <= 1 || CityCalendar.monthOfYear(month) != 1
                || considered.getOrDefault(g, -1) >= month) return false;
        considered.put(g, month);
        double years = positionYears(g);
        if (!Double.isFinite(years)) return false;

        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        TreasuryFund fund = g.getFund();
        double profit = tax.getProfitTaxRate(), sales = tax.getSalesTaxRate();
        double pension = tax.getPensionReplacement(), ei = tax.getEiBenefitRate();
        int withdrawal = fund.getWithdrawalSteps();
        // Rich, and holding its month of cash: a treasury short of it cuts no tax and raises no promise, whatever its position.
        if (years > GovernmentView.RICH_MIN && g.getCash() >= CASH_MONTHS * g.monthOfSpending()) {
            tax.setProfitTaxRate(Math.max(0, profit - PROFIT_STEP));
            tax.setSalesTaxRate(Math.max(0, sales - SALES_STEP));
            tax.setPensionReplacement(Math.min(TaxPolicy.MAX_REPLACEMENT, pension + TRANSFER_STEP));
            tax.setEiBenefitRate(Math.min(TaxPolicy.MAX_EI_BENEFIT, ei + TRANSFER_STEP));
            g.setFundWithdrawal(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP);
        } else if (years < GovernmentView.SOUND_MIN) {
            // A promise can still be at the founding's zero, or a manually set tax already above this player's ceiling. Never reverse the move.
            tax.setProfitTaxRate(Math.max(profit, Math.min(POOR_PROFIT_MAX, profit + PROFIT_STEP)));
            tax.setSalesTaxRate(Math.max(sales, Math.min(POOR_SALES_MAX, sales + SALES_STEP)));
            tax.setPensionReplacement(Math.min(pension, Math.max(POOR_PENSION_MIN, pension - TRANSFER_STEP)));
            tax.setEiBenefitRate(Math.min(ei, Math.max(POOR_EI_MIN, ei - TRANSFER_STEP)));
            g.setFundWithdrawal(Math.max(0, withdrawal - 1) * TreasuryFund.WITHDRAWAL_STEP);
        }
        return tax.getProfitTaxRate() != profit || tax.getSalesTaxRate() != sales
                || tax.getPensionReplacement() != pension || tax.getEiBenefitRate() != ei
                || fund.getWithdrawalSteps() != withdrawal;
    }

    /**
     * The treasury's own position in years of revenue, as this player reads it (YTR1): the treasury's cash, plus the fund's cash and its
     * holdings at book (fundHoldingsAtBook()), less the debt GovernmentView counts, over the year's revenue. The vault's foreign reserves are
     * left out: they are the reserves, not money the treasury can spend. NaN when the year's revenue is not yet measured or is none.
     */
    public static double positionYears(Game g) {
        GovernmentView v = GovernmentView.of(g);
        double revenue = v.annualRevenue();
        double position = v.treasury() + v.fundCash() + fundHoldingsAtBook(g) - v.debt();
        return revenue > 0 && Double.isFinite(revenue) && Double.isFinite(position) ? position / revenue : Double.NaN;
    }

    /**
     * The fund's holdings past its cash, at a value that cannot spike (YTR1): each company's shares at the lower of the register's fair
     * value and the fund's mark, its bonds as held, its preferred at par, and the bank's warrants at what they cost, nothing.
     *
     * WHY. The fund keeps no cost for its shares. The register's fair value (Exchange.fair(): a company's money past its cushion at face,
     * and its earnings capitalised) is the nearest it has to a book, and the lower of book and market is the prudent count. The warrants
     * came free with the preferred, and their mark is what spiked: Game.fundWarrantsValue() read 2.4e9 to 2.2e11 in seed 10 over
     * m270-m414, while its shares were worth 1,000 to 10,000. A rescue puts its warrants on WARRANT_SHARE x par / last month's price
     * shares (Bank.issuePreferred()), marked undiluted at the quote, so a rescue bought at a price near the bank's floor carries a count
     * out of all proportion to the bank's shares.
     */
    public static double fundHoldingsAtBook(Game g) {
        Exchange x = g.getExchange();
        Equity e = g.getEquity();
        double shares = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            double held = e.getCityShares(c);
            if (!(held > 0)) continue;
            double fair = x.fair(c), mark = x.cityMark(c);
            shares += held * (Double.isFinite(fair) ? Math.min(fair, mark) : mark);
        }
        return shares + g.fundBondsValue() + g.fundPreferredValue();
    }
}
