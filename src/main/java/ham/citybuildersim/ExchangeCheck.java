package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * Verifies the exchange on the order book (0.7.12 round 2): what the desk
 * posts and what it is not obliged to take, who trades with whom and at what
 * price, what a company does with its surplus, a split, and that a city with
 * a market in it still adds up and survives a save.
 *
 * WHAT THIS HAS TO PROVE (Jerus, 2026-09-24: "Order book for both"; the
 * round-2 brief: the dealer's quote is replaced by the book, the desk is one
 * participant, the price is the last trade):
 *
 *   1. THE PRICE IS THE QUOTE (EM2: the round-2 brief had the last trade,
 *      which one print far over a thin book kept for as long as nobody
 *      traded; ShortSellingCheck holds the quote's rule): before its first
 *      trade a company is priced at fair value; the desk bids and asks half a
 *      SPREAD round fair value, within its capital, and never asks what it
 *      does not hold; a trade is the book's last trade, fair value stays
 *      beside it, the price is the middle of a bid and an ask that both rest,
 *      and the desk carries its inventory at the lower of the two.
 *   2. NOBODY IS OBLIGED: a bank with no capital posts nothing, and a
 *      household short of money with no buyer waits - its ask rests, it
 *      borrows, and the step counts it; a live desk takes what its capital
 *      carries and not a share more, and the rest of the offer waits.
 *  2b. THE DESK'S CAPS (round 3, Jerus: "Put them back"): POSITION_LIMIT in
 *      one company and BOOK_LIMIT in all, at fair value, beside its capital;
 *      the tightest binds its bid.
 *  2c. ITS EXCESS (round 4, "Offer the excess at fair value"): what it holds
 *      over its caps it asks at fair value, never under, and the rest at its
 *      ask.
 *   3. THE LEAVERS sell into the desk's bid on the way out; with nobody
 *      bidding their shares rest unfilled and stay abroad with them.
 *   4. THE WORLD sells when the yield at the best bid is under its hurdle
 *      and bids when the yield at the price beats it; a household's sale into
 *      its bid is declared abroad; a company with no record it leaves alone.
 *   5. THE HOUSEHOLD CELLS each buy the best yield with their own money,
 *      taking what is asked best first and resting the rest at the market,
 *      not at their reservation; tied names go to the deepest, and a ulp
 *      does not decide it.
 *   6. CELL TO CELL: a rich cell's resting bid is where a short cell's
 *      shares go - a transfer inside the households, no pool line moved.
 *  6b. THE CELLS REBALANCE (round 3, "Yes, same rule"): a cell over its
 *      target sells HOME_SPEED of the excess to a cell under it, which buys
 *      OUT_SPEED of the gap.
 *   7. THE BUYBACK: a company over its target takes what is asked up to fair
 *      value plus the tolerance, and the rest of the month's money stays in
 *      its till while its bid rests at that limit, where a seller who comes
 *      later is met (round 4: no special dividend by any path); the cushion
 *      counts its debt service; a bad year or a company at target does nothing.
 *  7b. THE FUND PAST ITS CAP (RB1; Jerus, 2026-11-02, "Sell the excess"): a
 *      buyback retires shares under the city's fund and lifts it past
 *      TreasuryFund.OWNERSHIP_LIMIT; a tenth of the excess is asked at fair
 *      value ahead of the world, the buyback and the households, so the
 *      buyback meets it before the desk's higher ask; over a run of months the
 *      share goes past the limit and never past L x s / (s - b).
 *   8. THE SPLIT: counts, resting orders and the last trade move by the
 *      factor and nothing anybody owns changes in value.
 *   9. THE SAVE: the books with their resting orders, the last trade, fair
 *      value and the split factor round-trip; the dealer's old array loads
 *      with its quote as the last price.
 *  10. A LIVE CITY: every month of share trading closes the audit, the
 *      register and the cells agree, the bank carries the desk at the
 *      exchange's mark, every price read is the quote (EM2) the book as it
 *      stands gives, and it all comes back from a save. The city is the
 *      default founding in a TempDirs folder, 240 months: it asserts only
 *      those identities, and counts (FS14) what it happened to do - the
 *      months it traded, split, sold the desk's shares to a buyback - each
 *      of which a section above causes.
 *
 * Every claim is CAUSED: a register handed shares, a book and a bank; a
 * family that leaves; a world shown a yield; cells given money, or left
 * short; a company handed a surplus and a market that is cheap, then dear.
 */
public class ExchangeCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-72s FAIL  %,.9f != %,.9f%n", label, actual, expected);
        } else {
            out.printf("%-72s OK%n", label);
        }
    }

    static final double W = DebtManager.WORLD_BASE_RATE;
    static final int N = Equity.COMPANIES.length;

    /**
     * THE FIXTURES' DOLLAR IS TODAY'S (EP1). This harness builds a market on a table - a register, an exchange, a bank, households - out of
     * sums written in thousands of today's prices (a share on the books at 1, a bank of 100,000, a couple with 12 saved). The model's own money
     * constants (a founding share, the dealer's floor, the bank's capital a branch) are priced at the founding's level since 1900, a thirty-eighth
     * of that, so each object is seeded at the unit that brings them back to the fixtures' dollar: seedConstants(PriceLevel.FACTOR) divides a
     * founding figure by it. The premise is the sums as they were written; what is under test is the market's arithmetic, which has no price
     * level in it (PriceLevelCheck's twin proves the whole game has none).
     */
    static final double TODAYS_DOLLAR = PriceLevel.FACTOR;

    /** A register in the fixtures' dollar. */
    static Equity equity() { Equity e = new Equity(); e.seedConstants(TODAYS_DOLLAR); return e; }

    /** An exchange in the fixtures' dollar. */
    static Exchange exchange() { Exchange x = new Exchange(); x.seedConstants(TODAYS_DOLLAR); return x; }
    static final double HURDLE = W + Equity.FOREIGN_PREMIUM;
    /** A deposit rate at which a cell neither buys nor sells a share returning the required return (EM1): the best alternative plus the premium is that return, and it is inside the band either side. */
    static final double DEPOSIT_AT_HURDLE = HURDLE - Exchange.HOUSEHOLD_PREMIUM;

    /** A register with twelve months of this income on one company's record, and no dividend paid. */
    static Equity withRecord(int company, double... monthlyIncome) {
        Equity e = equity();
        for (double v : monthlyIncome) e.recordMonth(company, v, 0);
        return e;
    }

    /** A register with twelve months of this income and this ordinary dividend actually paid on one company's record - what the participants value a share on since round 2. */
    static Equity withPaid(int company, double monthlyIncome, double monthlyPaid) {
        Equity e = equity();
        addPaid(e, company, monthlyIncome, monthlyPaid);
        return e;
    }

    static void addPaid(Equity e, int company, double monthlyIncome, double monthlyPaid) {
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) {
            e.recordMonth(company, monthlyIncome, 0);
            e.noteDividendPaid(company, monthlyPaid);
            e.closeDividendMonth();
        }
    }

    /** ...for two companies over the same twelve months: the register closes every company's month together, so each is noted in it. */
    static Equity withPaid(int a, double incomeA, double paidA, int b, double incomeB, double paidB) {
        Equity e = equity();
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) {
            e.recordMonth(a, incomeA, 0);
            e.recordMonth(b, incomeB, 0);
            e.noteDividendPaid(a, paidA);
            e.noteDividendPaid(b, paidB);
            e.closeDividendMonth();
        }
        return e;
    }

    static double[] months(double v) { double[] r = new double[12]; java.util.Arrays.fill(r, v); return r; }

    /** A year of profit that is fading - the older six months twice the newer six, so a NORMAL regime - adding up to this much (EM1: a company's value is its earnings capitalised, so a fixture says what it earns a year). */
    static double[] fading(double yearly) {
        double[] r = new double[12];
        for (int m = 0; m < 12; m++) r[m] = m < 6 ? yearly / 9 : yearly / 18;
        return r;
    }

    /** A hundred debt-free savers at the exchange boundary, with the stated take-home and cash. */
    static HouseholdBalance savers(double savedEach, double takeHome) {
        HouseholdBalance hb = new HouseholdBalance();
        hb.seedConstants(TODAYS_DOLLAR);
        double[][] mix = new double[FamilyStructure.values().length][PayTier.values().length];
        mix[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 100;
        // Census the position without a preceding card/shock month: these
        // cases start from savers, rather than borrowers whose cash alone was reset.
        hb.censusOnly((shape, tier) -> mix[shape.ordinal()][tier.ordinal()]);
        Household c = hb.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        c.disposable = takeHome;
        c.savings = savedEach;
        return hb;
    }

    static Household couple(HouseholdBalance hb) { return hb.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED); }

    /** A bank with one branch and this much capital, its month open: a desk posts only for a bank that stands (0.7.12 round 2). */
    static Bank bankWith(double capital) {
        Bank b = new Bank();
        b.seedConstants(TODAYS_DOLLAR);
        if (capital > 0) b.injectCapital(capital);
        b.refresh(1, 0, 0, 0, 0, 0);
        b.startMonth();
        return b;
    }

    /** The companies, as the exchange sees them: a till, a balance sheet, a payroll. */
    static class Firms implements Exchange.Companies {
        double wage;
        @Override public double averageMonthlyWage() { return wage; }
        final double[] cash = new double[N], assets = new double[N], equity = new double[N], opex = new double[N];
        /** Interest and principal a month (0.7.11, round 2): nothing unless a fixture says so. */
        final double[] debt = new double[N];
        final double[] boughtBack = new double[N];
        @Override public double cashAvailable(int c, double wanted) { return cash[c]; }
        @Override public double till(int c) { return cash[c]; }
        @Override public void payBuyback(int c, double x) { cash[c] -= x; boughtBack[c] += x; }
        @Override public double assets(int c) { return assets[c]; }
        @Override public double equity(int c) { return equity[c]; }
        @Override public double monthlyOperatingCost(int c) { return opex[c]; }
        @Override public double monthlyDebtService(int c) { return debt[c]; }
        /** The money it holds, at face, and what that money earns it a year (EM1): nothing unless a fixture says so; worth() sets the first. */
        final double[] money = new double[N], moneyIncome = new double[N];
        @Override public double money(int c) { return money[c]; }
        @Override public double moneyIncome(int c) { return moneyIncome[c]; }

        /**
         * Gives the company money enough to be worth `value` on the register's
         * reckoning (EM1): its record's earnings capitalised at the required
         * return, and the rest spare money past its cushion. The fixtures priced a
         * company at its book or its dividends; a share is worth its money at face
         * and its business on what it earns now, so a fixture says how much of each.
         * Call it after the company's costs are set.
         */
        Firms worth(Equity reg, int c, double value, double worldRate) {
            double business = Math.max(0, reg.getTrailingIncome(c)) / Equity.requiredReturn(worldRate);
            money[c] = Math.max(0, value - business) + Exchange.BUYBACK_CUSHION_MONTHS * (opex[c] + debt[c]);
            return this;
        }
    }

    /** The exchange's step for month m, its flows opened first, as Game runs it. */
    static void step(Exchange ex, Equity reg, HouseholdBalance hb, Bank bank, Firms firms, double[] book,
                     double worldRate, double depositRate, int m) {
        ex.startMonth(m);
        ex.takeMonth(reg, hb, bank, firms, book, worldRate, depositRate, m);
    }

    /** What a desk holding nothing bids for at this price: the tightest of its capital, its two caps at fair value, and the float (round 3). */
    static double freshDeskLimit(Bank bank, double bid, double fair, double floatShares) {
        double carry = bank.deskCanCarry(0, bid, Math.min(bid, fair));
        double position = Exchange.POSITION_LIMIT * bank.equity() / fair;
        double book = Exchange.BOOK_LIMIT * bank.equity() / fair;
        return Math.min(Math.min(carry, floatShares), Math.min(position, book));
    }

    static double[] bookOf(int company, double equity) {
        double[] book = new double[N];
        book[company] = equity;
        return book;
    }

    /** A split-month audit must observe an adjustment before its residual can prove anything (REV-SX1-1). */
    static final class SplitAudit {
        int months;
        double worstRelative;

        void observe(Exchange exchange, double relative) {
            for (int c = 0; c < N; c++) {
                // Exchange.startMonth clears this to zero; a split or consolidation writes its factor.
                if (exchange.getSplit(c) != 0) {
                    months++;
                    worstRelative = Math.max(worstRelative, Math.abs(relative));
                    return;
                }
            }
        }

        boolean happened() { return months > 0; }
        boolean conserved() { return happened() && worstRelative < 1e-9; }
    }

    /** A perfectly closed audit without any split must fail the same law the played city uses. */
    static void splitOccurrenceControls(Exchange realSplit) {
        out.println("\n--- 8c. split-month audit rejects a no-split run and accepts an actual adjustment ---");
        int industry = Equity.indexOf(Sectors.INDUSTRY);
        Equity reg = equity();
        HouseholdBalance hb = savers(20, 4);
        reg.listIfUnlisted(industry, 10, hb);
        Exchange ex = exchange();
        Firms firms = new Firms();
        firms.wage = 1 / Math.sqrt(Exchange.SPLIT_AT * Exchange.CONSOLIDATE_BELOW);
        Bank bank = bankWith(100_000);
        SplitAudit noSplits = new SplitAudit();
        for (int m = 1; m <= 12; m++) {
            step(ex, reg, hb, bank, firms, bookOf(industry, 10), W, .10, m);
            noSplits.observe(ex, 0); // Even perfect closure cannot supply a missing split.
        }
        close("twelve actual exchange steps without a split count zero split months", noSplits.months, 0, 0);
        assertTrue("the played-city split-occurrence assertion rejects that no-split run", !noSplits.happened());
        assertTrue("the played-city split-month audit assertion rejects it too", !noSplits.conserved());
        SplitAudit withSplit = new SplitAudit();
        withSplit.observe(realSplit, 0);
        close("the fixture's real split counts exactly one split month", withSplit.months, 1, 0);
        assertTrue("the same occurrence and audit gates accept a real split with a closed audit",
                withSplit.happened() && withSplit.conserved());
        out.printf("   controls: no-split run %d months, split law %s, audit law %s; real-split run %d month, both laws %s%n",
                noSplits.months, noSplits.happened(), noSplits.conserved(), withSplit.months,
                withSplit.happened() && withSplit.conserved());
    }

    /** A century of rising and falling founding-share prices, with an independently growing wage. */
    static void wageBand() {
        int INDUSTRY = Equity.indexOf(Sectors.INDUSTRY);
        out.println("\n--- 8b. a century of quotes stays affordable without changing anybody's value ---");
        Equity reg = equity();
        HouseholdBalance hb = savers(20, 4);
        reg.listIfUnlisted(INDUSTRY, 10, hb);
        Exchange ex = exchange();
        Firms firms = new Firms();
        firms.wage = 100;
        step(ex, reg, hb, bankWith(100_000), firms, bookOf(INDUSTRY, 10), W, .10, 1);
        boolean band = true, value = true, history = true;
        int splits = 0, consolidations = 0;
        for (int m = 0; m < 1200; m++) {
            firms.wage = 10 * Math.pow(1.001, m);
            double foundingQuote = 1000 * Math.pow(1.015, m <= 600 ? m : 1200 - m);
            ex.bookOf(INDUSTRY).withdrawAll();
            ex.bookOf(INDUSTRY).seedLastPrice(foundingQuote / ex.getSplitFactor(INDUSTRY));
            double beforeFactor = ex.getSplitFactor(INDUSTRY);
            double before = hb.sharesHeld(INDUSTRY) * ex.price(INDUSTRY);
            ex.splitForCheck();
            double after = hb.sharesHeld(INDUSTRY) * ex.price(INDUSTRY);
            double ratio = ex.price(INDUSTRY) / firms.wage;
            band &= ratio >= Exchange.CONSOLIDATE_BELOW * (1 - 1e-12) && ratio <= Exchange.SPLIT_AT * (1 + 1e-12);
            value &= Math.abs(after - before) <= 1e-12 * Math.max(1, Math.abs(before));
            history &= Math.abs(ex.pricePerFoundingShare(INDUSTRY) - foundingQuote) <= 1e-12 * foundingQuote;
            if (ex.getSplitFactor(INDUSTRY) > beforeFactor) splits++;
            if (ex.getSplitFactor(INDUSTRY) < beforeFactor) consolidations++;
        }
        assertTrue("the century actually crosses both wage triggers", splits > 0 && consolidations > 0);
        assertTrue("every live quote stays in the dial's wage band throughout the century", band);
        assertTrue("every adjustment preserves the households' value", value);
        assertTrue("every founding-share chart point keeps its value across the adjustment", history);
        for (double boundary : new double[] {Exchange.CONSOLIDATE_BELOW, Exchange.SPLIT_AT}) {
            ex.bookOf(INDUSTRY).seedLastPrice(boundary * firms.wage);
            double before = ex.getSplitFactor(INDUSTRY);
            ex.splitForCheck();
            close("a quote exactly on the wage dial does not adjust", ex.getSplitFactor(INDUSTRY), before, 0);
        }
        ex.bookOf(INDUSTRY).seedLastPrice(firms.wage * Exchange.SPLIT_AT * 2);
        for (double absent : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            firms.wage = absent;
            double before = ex.getSplitFactor(INDUSTRY);
            ex.splitForCheck();
            close("with no usable paid wage the counts wait", ex.getSplitFactor(INDUSTRY), before, 0);
        }
    }

    /* ================= 7c. the last trade under fair value (RB3) ================= */

    /**
     * RB3'S TOWN: section 7b's company and its buyback over target; twenty of its hundred owners leaving with their 2,000 shares, held
     * abroad from then (section 3), so the month's leavers ask more than the buyback's money buys; and the city's fund holding `heldShare`
     * of the company on its market book, handed it by the owners who stayed (a fixture of a holding, as 7b's). The desk's bank has
     * `deskCapital`, and 0 closes the desk; an open desk holds 1,000 of the shares too, so it asks and the buyback's money is spent.
     */
    static final class LeaversTown {
        /** Section 7b's company, as main() names it. */
        static final int RETAIL = Equity.indexOf(Sectors.RETAIL);
        final Equity reg = withRecord(RETAIL, fading(10_000 * Equity.requiredReturn(W)));
        final HouseholdBalance owners = savers(20.0, 4.0);
        final Exchange ex = exchange();
        final TreasuryFund fund = new TreasuryFund();
        final Firms firms = new Firms();
        final Bank bank;
        final double held, inIssue, leavers;

        LeaversTown(double heldShare, double deskCapital) {
            reg.listIfUnlisted(RETAIL, 10_000, owners);
            double[][] stay = new double[FamilyStructure.values().length][PayTier.values().length];
            stay[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 80;
            double[] income = new double[HouseholdBalance.ROWS];
            income[PayTier.UNSKILLED.ordinal()] = 80 * 4.0;
            double[] none = new double[HouseholdBalance.ROWS];
            owners.advanceMonth((s, t) -> stay[s.ordinal()][t.ordinal()], income, 0, none, none, .25, .05, 1);
            reg.followEmigrants(owners);
            leavers = owners.getSharesTakenAway(RETAIL);
            Household cell = couple(owners);
            if (deskCapital > 0) {
                cell.shares[RETAIL] -= 1_000 / cell.households();
                reg.moveDesk(RETAIL, 1_000);
            }
            inIssue = reg.getShares(RETAIL);
            held = heldShare * inIssue;
            cell.shares[RETAIL] -= held / cell.households();
            reg.moveCity(RETAIL, held);
            fund.receive(1_500);                              // 7b's cash beside its shares: not so overweight that the band sells them too
            ex.attachFund(fund);
            firms.assets[RETAIL] = 10_000; firms.equity[RETAIL] = 10_000;
            firms.cash[RETAIL] = 5_000; firms.opex[RETAIL] = 100;
            bank = bankWith(deskCapital);
        }

        /** The month: the exchange's step, the book having last traded at `last` (NaN: never). */
        LeaversTown step(double last) {
            if (last > 0) ex.bookOf(RETAIL).seedLastPrice(last);
            ExchangeCheck.step(ex, reg, owners, bank, firms, bookOf(RETAIL, 10_000), W, DEPOSIT_AT_HURDLE, 1);
            return this;
        }

        int tradedIn = -1;
        double tradedAt = Double.NaN;

        /** ...the book having traded at `last` in month 1, a share between two who settle nothing, and the step `age` months on (RB3's stale trade). */
        LeaversTown stepAged(double last, int age) {
            OrderBook.Clearing anyone = new OrderBook.Clearing() {
                @Override public double capacity(String who, OrderBook.Side side, double price) { return Double.MAX_VALUE; }
                @Override public void settle(String buyer, String seller, double quantity, double price) { }
            };
            ex.bookOf(RETAIL).submit("a seller", OrderBook.Side.SELL, last, 1, 1, anyone);
            ex.bookOf(RETAIL).submit("a buyer", OrderBook.Side.BUY, last, 1, 1, anyone);
            tradedIn = ex.bookOf(RETAIL).lastTradeMonth();
            tradedAt = ex.bookOf(RETAIL).lastPrice();
            ExchangeCheck.step(ex, reg, owners, bank, firms, bookOf(RETAIL, 10_000), W, DEPOSIT_AT_HURDLE, 1 + age);
            return this;
        }

        /** The shares the fund sold in the month, out of its market book. */
        double sold() { return held - reg.getCityMarketShares(RETAIL); }

        /** The tenth of the excess the rule asks (TreasuryFund.limitSale()), on the holding and the issue the month began with. */
        double asked() { return TreasuryFund.limitSale(held, inIssue); }
    }

    /**
     * THE BOOK LAST TRADED UNDER FAIR VALUE, AND THE LEAVERS ASK UNDER THE FUND'S FAIR VALUE (RB3; FS13's ★g, FundCheck 9e's town on 60
     * and 84 months of founding). The over-limit sale asked fair value after the leavers, who rest at the market and at the desk's bid
     * at the least: a buyback took theirs first, and with more of them than it had money for the fund's ask rested while the buyback
     * retired the shares around it - so the fund's holding rose past L x s / (s - b). Here every condition is caused: the leavers, the
     * fund over its limit, the buyback, and the book's last trade, seeded (in (e) a real trade, aged). On the old rule every line below
     * fails but the fixtures, (d) - the other side of the threshold, fair value where the book last traded over it, as on the old
     * rule - and (e)'s last, fair value on a trade older than STALE_MARK_MONTHS, as the fund's mark reads the holding (REV-RB3).
     */
    static void theLastTradeUnderFair() {
        out.println("\n--- 7c. the book last traded under fair value and twenty owners leave: the fund's tenth is asked at the market, first, and sold (RB3) ---");
        final int RETAIL = LeaversTown.RETAIL;
        double s = TreasuryFund.LIMIT_SALE_SHARE;
        double fastest = Exchange.BUYBACK_PACE / 12 / (1 - Exchange.SPREAD / 2);
        double fixedPoint = TreasuryFund.OWNERSHIP_LIMIT * s / (s - fastest);
        // Fair value as the step strikes it, off a twin's step: struck before anybody posts, on nothing the book holds.
        double fair = new LeaversTown(fixedPoint, 0).step(Double.NaN).ex.fair(RETAIL);
        double bid = fair * (1 - TreasuryFund.RULE_PREMIUM);

        // (a) The desk closed, the last trade a spread under fair value - under the desk's bid - and the fund at the fixed point for the fastest buyback.
        LeaversTown a = new LeaversTown(fixedPoint, 0).step(fair * (1 - Exchange.SPREAD));
        double retiredA = a.reg.getBoughtBackThisMonth(RETAIL);
        double heldA = a.reg.getCityMarketShares(RETAIL) / a.reg.getShares(RETAIL);
        double leftA = a.ex.bookOf(RETAIL).resting(Exchange.EMIGRANTS, OrderBook.Side.SELL);
        boolean leaversAtBid = a.ex.bookOf(RETAIL).asks().stream()
                .filter(o -> o.who().equals(Exchange.EMIGRANTS)).allMatch(o -> Math.abs(o.price() - bid) < 1e-12);
        out.printf(java.util.Locale.ROOT, "   fair %.6f; the fund held %.4f%% (the fixed point), asked %.4f shares, sold %.4f for %.6f; the buyback retired %.4f of %,.0f the leavers asked, %.4f of theirs rest; the fund holds %.6f%%%n",
                fair, fixedPoint * 100, a.asked(), a.sold(), a.fund.getMonthSold(), retiredA, a.leavers, leftA, heldA * 100);
        assertTrue("fixture: the desk is closed, and the fund holds L x s / (s - b) of the company at the fastest buyback, over the limit",
                !a.ex.isOpen() && Math.abs(a.held / a.inIssue - fixedPoint) < 1e-12 && a.asked() > 0);
        assertTrue("fixture: the buyback fired, and the leavers asked more shares than its money bought", retiredA > 0 && a.leavers > retiredA);
        close("the fund sold the tenth of its excess over the limit that month", a.sold(), a.asked(), 1e-9);
        close("...at the desk's bid, fair value less RULE_PREMIUM, the last trade being under it: what it was paid",
                a.fund.getMonthSold(), a.asked() * bid, 1e-9);
        assertTrue("...while the leavers' asks at that price still rest: the fund's stood first at it",
                Math.abs(a.sold() - a.asked()) < 1e-9 && leftA > 0 && leaversAtBid);
        close("the fund's holding is the rule's: what the tenth left of it, over the shares the buyback left",
                heldA, (a.held - a.asked()) / a.reg.getShares(RETAIL), 1e-12);
        assertTrue("...no higher than the fixed point it started at", heldA <= fixedPoint * (1 + 1e-9));

        // (b) The last trade inside the half-spread under fair value: the fund asks at it, and the leavers rest there behind it.
        double lastB = fair * (1 - TreasuryFund.RULE_PREMIUM / 2);
        LeaversTown b = new LeaversTown(fixedPoint, 0).step(lastB);
        close("the book last traded between the desk's bid and fair value: the fund's tenth sold at that trade's price",
                b.fund.getMonthSold(), b.asked() * lastB, 1e-9);
        close("...all of it", b.sold(), b.asked(), 1e-9);

        // (c) The desk open, the last trade under its bid: the fund's ask meets the bid the desk stands ready to pay, as the withdrawal's sale does (A21).
        LeaversTown c = new LeaversTown(fixedPoint, 1_000_000).step(fair * (1 - Exchange.SPREAD));
        assertTrue("fixture: the desk is open", c.ex.isOpen());
        close("with the desk's bid standing, the fund's tenth sold at that bid, the price the desk stands ready to pay: what the fund was paid",
                c.fund.getMonthSold(), c.asked() * bid, 1e-9);

        // (d) The other side: the last trade over fair value, and the ask is fair value, RB1's.
        LeaversTown d = new LeaversTown(fixedPoint, 0).step(fair * (1 + Exchange.SPREAD));
        close("where the book last traded over fair value, the tenth is asked at fair value, as on the old rule: what it was paid",
                d.fund.getMonthSold(), d.asked() * fair, 1e-9);

        // (e) (a)'s month with the last trade a real one, STALE_MARK_MONTHS old and then a month older: past that age the fund marks the
        // holding at fair value (markedAtFair()), and it asks fair value, not the stale trade (REV-RB3).
        int stale = Exchange.STALE_MARK_MONTHS;
        LeaversTown e0 = new LeaversTown(fixedPoint, 0).stepAged(fair * (1 - Exchange.SPREAD), stale);
        LeaversTown e1 = new LeaversTown(fixedPoint, 0).stepAged(fair * (1 - Exchange.SPREAD), stale + 1);
        OrderBook.Order restsE1 = e1.ex.bookOf(RETAIL).asks().stream().filter(o -> o.who().equals(Exchange.FUND)).findFirst().orElse(null);
        out.printf(java.util.Locale.ROOT, "   (e) the trade %d months old: sold %.4f for %.6f; %d months old: sold %.4f, %.4f rest at %.6f%n",
                stale, e0.sold(), e0.fund.getMonthSold(), stale + 1, e1.sold(),
                restsE1 == null ? 0 : restsE1.quantity(), restsE1 == null ? Double.NaN : restsE1.price());
        assertTrue("fixture: before the step the book's last trade is a real one, a spread under fair value, made in month 1",
                e0.tradedIn == 1 && e1.tradedIn == 1 && Math.abs(e1.tradedAt - fair * (1 - Exchange.SPREAD)) < 1e-12);
        close("a last trade STALE_MARK_MONTHS old is still the market: the tenth sold at the desk's bid, as in (a)",
                e0.fund.getMonthSold(), e0.asked() * bid, 1e-9);
        assertTrue("a month older, the fund asked fair value, as its mark reads the holding: that ask rests, the price of none sold",
                restsE1 != null && Math.abs(restsE1.price() - fair) < 1e-12 && Math.abs(restsE1.quantity() - e1.asked()) < 1e-9
                        && e1.fund.getMonthSold() == 0);
    }

    /** RS1: cause the rescued bank's sale, its unavailable self-bid and both price faults through settlement. */
    static void rescueSaleChecks() {
        out.println("\n--- RS1. the city sells its rescued bank to real buyers ---");
        for (boolean local : new boolean[] { false, true }) {
            Equity reg = withPaid(Equity.BANK, 100, 40);
            reg.takeAllForCity(Equity.BANK, 1_000);
            TreasuryFund fund = new TreasuryFund();
            fund.notePaidInByHand(100_000);
            TreasuryFund.Resolution rescue = TreasuryFund.newResolution(1);
            rescue.paid = 12_000;
            fund.noteResolution(rescue);
            Exchange ex = exchange();
            ex.attachFund(fund);
            double fair = reg.fairValue(Equity.BANK, 24_000, 0, W);
            double ask = fair * (local ? .5 : .01);
            fund.queue(new TreasuryFund.HandOrder(false, Equity.BANK, -1, false, 1_000, 1, ask));
            HouseholdBalance buyers = local ? savers(10_000, 4) : null;
            double householdCash = local ? couple(buyers).savings * couple(buyers).households() : 0;
            double deposit = local ? HURDLE : 0;
            step(ex, reg, buyers, null, new Firms(), bookOf(Equity.BANK, 24_000), W, deposit, 2);
            double sold = 1_000 - reg.getCityShares(Equity.BANK);
            assertTrue("RS1-0: the world buys rescued shares without a bank buyback", reg.getForeignShares(Equity.BANK) > 0);
            close("RS1-0: a sale transfers shares rather than cancelling them", reg.getShares(Equity.BANK), 1_000, 1e-9);
            close("RS1-sale: the rescue book gives up exactly the buyers' shares", sold,
                    reg.getForeignShares(Equity.BANK) + (local ? buyers.sharesHeld(Equity.BANK) : 0), 1e-9);
            assertTrue("RS1-sale: the city actually relinquishes ownership", sold > 0);
            close("RS1-sale: the fund receives the price buyers paid", fund.getCash() - 100_000, sold * ask, 1e-8);
            close("RS1-sale: rescue cost falls pro rata", fund.getRescueCost(), 12_000 * (1 - sold / 1_000), 1e-8);
            close("RS1-1: its own rule leaves no bid behind its crossing hand sale",
                    ex.bookOf(Equity.BANK).resting(Exchange.FUND, OrderBook.Side.BUY), 0, 1e-9);
            if (local) {
                double floor = (deposit + Exchange.HOUSEHOLD_PREMIUM) * (1 + Exchange.BAND);
                assertTrue("RS1-star fixture: fair misses the household hurdle, the offered ask clears it",
                        ex.expectedReturn(Equity.BANK, fair) < floor && ex.expectedReturn(Equity.BANK, ask) > floor);
                assertTrue("RS1-star: households too can buy the rescue book", buyers.sharesHeld(Equity.BANK) > 0);
                close("RS1-star: households pay the fund from their savings",
                        householdCash - couple(buyers).savings * couple(buyers).households(),
                        ex.getFundSoldToHouseholds(), 1e-8);
            }
        }

        // A bid and an ask can legitimately cross when the clearing bars self-trade.
        Equity reg = equity();
        reg.takeAllForCity(Equity.BANK, 1_000);
        TreasuryFund fund = new TreasuryFund();
        fund.notePaidInByHand(100_000);
        Exchange ex = exchange();
        ex.attachFund(fund);
        step(ex, reg, null, null, new Firms(), bookOf(Equity.BANK, 14_140), W, 0, 1);
        double fair = ex.fair(Equity.BANK);
        ex.tradeForCheck(Equity.BANK, Exchange.FUND_HAND, OrderBook.Side.SELL, fair * .01, 1_000);
        assertTrue("RS1-2 fixture: an ask rests below the fund's own bid", ex.bestBid(Equity.BANK) > ex.bestAsk(Equity.BANK));
        close("RS1-2: a crossed book uses fair value before its first trade", ex.price(Equity.BANK), fair, 1e-12);
        assertTrue("RS1-2: the caption explains why there is no midpoint", ex.quoteWords(Equity.BANK).contains("crossed"));
        ex.tradeForCheck(Equity.BANK, Exchange.WORLD, OrderBook.Side.BUY, fair, 10);
        close("RS1-2: after a real trade the crossed book keeps the price paid", ex.price(Equity.BANK), ex.lastTrade(Equity.BANK), 1e-12);
        assertTrue("RS1-2: the crossed last-trade quote can age", ex.quoteIsLastTrade(Equity.BANK));

        out.println("\n--- RS1-3. a full desk cannot print a dust price (DK1's class) ---");
        for (double scale : new double[] { 1, 1e9 }) {
            int a = Equity.indexOf(Sectors.RETAIL), b = Equity.indexOf(Sectors.INDUSTRY);
            int target = Equity.indexOf(Sectors.MATERIALS);
            Equity r = equity();
            Bank bank = bankWith(1e12 * scale);
            double cap = Exchange.BOOK_LIMIT * bank.equity();
            double held = Math.nextDown(cap / 2);
            double[] book = new double[N];
            for (int c : new int[] { a, b, target }) {
                r.offer(c, 1e12, 0, null, W);
                book[c] = 1e12 * scale;
            }
            for (int c : new int[] { a, b }) {
                r.moveForeign(c, -held / scale);
                r.moveDesk(c, held / scale);
            }
            bank.deskPays(2 * held);
            bank.markSecurities(2 * held);
            Exchange x = exchange();
            step(x, r, null, null, new Firms(), book, W, 0, 1);
            x.attach(r, null, bank, null, 1);
            double residue = cap - 2 * held;
            assertTrue("RS1-3 fixture: positive book room is below the sums' resolution but above quantity dust",
                    residue / scale > OrderBook.DUST && residue <= MoneyAudit.tolerance(0, cap));
            double cheap = x.fair(target) * .000259 / 14.14;
            x.tradeForCheck(target, Exchange.WORLD, OrderBook.Side.SELL, cheap, 100);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, x.fair(target), 100);
            assertTrue("RS1-3: arithmetic residue cannot set the order card's last price", !x.hasTraded(target));
            bank.injectCapital(cap * 1e-5);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, x.fair(target), 100);
            assertTrue("RS1-3 control: resolved room permits a real cheap trade", x.hasTraded(target));
            close("RS1-3 control: a real trade records the actual buyer's price", x.lastTrade(target), cheap, 1e-12 * scale);

            // The screenshot is the bank's own book: its buyback uses spare capital,
            // not deskLimits(), but the same difference-of-money-sums can leave dust.
            Bank own = bankWith(0);
            double loans = 1e12 * scale;
            double required = own.capitalTarget() * loans;
            own.injectCapital(required + MoneyAudit.tolerance(0, required) / 2);
            own.lend(loans);
            own.refresh(1, 100 * loans, 0, loans, 0, 0);
            Equity rescued = withRecord(Equity.BANK, months(100 * scale));
            rescued.takeAllForCity(Equity.BANK, 1_000);
            Exchange bankBook = exchange();
            TreasuryFund city = new TreasuryFund();
            bankBook.attachFund(city);
            step(bankBook, rescued, null, null, new Firms(), bookOf(Equity.BANK, own.equity()), W, 0, 1);
            bankBook.attach(rescued, null, own, null, 1);
            double spare = own.buybackRoom(0);
            out.printf(java.util.Locale.ROOT, "   RS1 bank scale %.0e: spare %.12g, resolution %.12g, target %.12g%n",
                    scale, spare, MoneyAudit.tolerance(0, own.targetEquity()), own.targetEquity());
            assertTrue("RS1-3 bank fixture: spare is below money resolution but buys more than quantity dust",
                    spare / cheap > OrderBook.DUST && spare <= MoneyAudit.tolerance(0, own.targetEquity()));
            double realPrice = bankBook.fair(Equity.BANK);
            bankBook.tradeForCheck(Equity.BANK, Exchange.FUND_HAND, OrderBook.Side.SELL, realPrice, 10);
            bankBook.tradeForCheck(Equity.BANK, Exchange.WORLD, OrderBook.Side.BUY, realPrice, 10);
            close("RS1-3 bank fixture: a real sale has set the last price", bankBook.lastTrade(Equity.BANK), realPrice, 1e-12 * scale);
            bankBook.tradeForCheck(Equity.BANK, Exchange.FUND_HAND, OrderBook.Side.SELL, cheap, 100);
            bankBook.tradeForCheck(Equity.BANK, Exchange.DESK, OrderBook.Side.BUY, bankBook.fair(Equity.BANK), 100);
            close("RS1-3 bank: dust spare capital cannot replace a real last price", bankBook.lastTrade(Equity.BANK), realPrice, 1e-12 * scale);
        }
    }

    /**
     * DK1: the desk's two other rooms that are a difference of two money sums
     * - its bank's spare capital, which the capital carry divides, and its
     * book and position over their caps, which it sells - read as none when
     * the difference is a residue below the sums' resolution. RS1-3 above is
     * the book's and the position's room to buy. Both fixtures at today's
     * scale and with money a billion times larger, HN1's unit being 1e-9.
     */
    static void residueRooms() {
        out.println("\n--- DK1-1. a desk whose bank's capital a fill spent to the last digit takes no dust lot ---");
        for (double scale : new double[] { 1, 1e9 }) {
            int target = Equity.indexOf(Sectors.MATERIALS);
            Equity r = equity();
            double[] book = new double[N];
            r.offer(target, 1e12, 0, null, W);
            book[target] = 1e12 * scale;
            Bank bank = bankWith(0);
            double loans = 1e12 * scale;
            double required = bank.capitalTarget() * loans;
            bank.injectCapital(required + MoneyAudit.tolerance(0, required) / 2);
            bank.lend(loans);
            bank.refresh(1, 100 * loans, 0, loans, 0, 0);
            Exchange x = exchange();
            step(x, r, null, null, new Firms(), book, W, 0, 1);
            x.attach(r, null, bank, null, 1);
            double fair = x.fair(target);
            double spare = bank.spareCapital(0);
            double size = Math.max(Math.abs(bank.equity()), Math.abs(bank.targetEquity()));
            out.printf(java.util.Locale.ROOT, "   DK1 carry scale %.0e: spare %.12g, resolution %.12g, carries %.6g shares%n",
                    scale, spare, MoneyAudit.tolerance(0, size), bank.deskCanCarry(0, fair, fair));
            assertTrue("DK1-1 fixture: the bank's spare capital is a residue below the sums' resolution",
                    spare > 0 && spare <= MoneyAudit.tolerance(0, size));
            assertTrue("DK1-1 fixture: ...which its capital rule alone would carry as more than a dust lot",
                    bank.deskCapitalCanCarry(0, fair, fair) > OrderBook.DUST);
            assertTrue("DK1-1 fixture: ...and stable cash, the float and both caps would carry more",
                    bank.stableDeskRoom() / fair > bank.deskCapitalCanCarry(0, fair, fair)
                            && Exchange.POSITION_LIMIT * bank.equity() / fair > bank.deskCapitalCanCarry(0, fair, fair));
            double cheap = fair * .000259 / 14.14;
            x.tradeForCheck(target, Exchange.WORLD, OrderBook.Side.SELL, cheap, 100);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, fair, 100);
            assertTrue("DK1-1: a residue of the bank's capital buys nothing and sets no last price", !x.hasTraded(target));
            close("DK1-1: ...and the desk holds none of the company", r.getDealerShares(target), 0, 0);
            close("DK1-1: ...and the bank's room to buy it reads as none", x.deskCanBuy(r, target), 0, 0);
            bank.injectCapital(required * 1e-5);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, fair, 100);
            assertTrue("DK1-1 control: capital truly to spare buys the cheap lot", x.hasTraded(target));
            close("DK1-1 control: ...at the price the seller asked", x.lastTrade(target), cheap, 1e-12 * scale);
        }

        out.println("\n--- DK1-2. a book at its caps to the last digit has no excess to sell ---");
        for (double scale : new double[] { 1, 1e9 }) {
            int a = Equity.indexOf(Sectors.RETAIL), b = Equity.indexOf(Sectors.INDUSTRY);
            Equity r = equity();
            Bank bank = bankWith(1e12 * scale);
            double[] book = new double[N];
            for (int c : new int[] { a, b }) {
                r.offer(c, 1e12, 0, null, W);
                book[c] = 1e12 * scale;
            }
            Exchange x = exchange();
            step(x, r, null, null, new Firms(), book, W, 0, 1);
            double cap = Exchange.BOOK_LIMIT * bank.equity();
            // Each company a few ulps over half the book's cap, so a quarter of equity: both caps over by a residue.
            double held = cap / 2 / x.fair(a) * (1 + 8 * Math.ulp(1.0));
            for (int c : new int[] { a, b }) {
                r.moveForeign(c, -held);
                r.moveDesk(c, held);
            }
            x.attach(r, null, bank, null, 1);
            double atFair = r.getDealerShares(a) * x.fair(a) + r.getDealerShares(b) * x.fair(b);
            double over = atFair - cap;
            out.printf(java.util.Locale.ROOT, "   DK1 excess scale %.0e: book over its cap by %.6g, resolution %.6g, as shares %.6g%n",
                    scale, over, MoneyAudit.tolerance(0, atFair), r.getDealerShares(a) * over / atFair);
            assertTrue("DK1-2 fixture: the book is over its cap by a residue below the sums' resolution",
                    over > 0 && over <= MoneyAudit.tolerance(0, atFair));
            assertTrue("DK1-2 fixture: ...whose pro-rata part is more than a dust lot",
                    r.getDealerShares(a) * over / atFair > OrderBook.DUST);
            double[] excess = x.deskExcess(r);
            close("DK1-2: a residue over the caps is no excess in the first company", excess[a], 0, 0);
            close("DK1-2: ...nor in the second", excess[b], 0, 0);
            double more = held * 1e-5;
            r.moveForeign(a, -more);
            r.moveDesk(a, more);
            assertTrue("DK1-2 control: a real holding over the caps is excess to sell", x.deskExcess(r)[a] > more / 2);
        }

        /*
         * The bank's equity is its assets less its liabilities, so it carries
         * their rounding: a full desk's room is resolved at the size of the
         * balance sheet the cap is made of, not at the cap's own (HN1's path:
         * residues of 126-158 steps at the cap). Equity of a million and of a
         * hundred million - under and over the tolerance's cent - lent five
         * times over, so the balance sheet is ten times the cap: its
         * resolution 256 steps of the cap or more, the room left 150.
         */
        out.println("\n--- DK1-3. a leveraged bank's full desk: a residue past the cap's own steps, inside its balance sheet's, buys nothing ---");
        for (double capital : new double[] { 1e6, 1e8 }) {
            int a = Equity.indexOf(Sectors.RETAIL), b = Equity.indexOf(Sectors.INDUSTRY);
            int target = Equity.indexOf(Sectors.MATERIALS);
            Equity r = equity();
            double[] book = new double[N];
            for (int c : new int[] { a, b, target }) {
                r.offer(c, 1e12, 0, null, W);
                book[c] = 1e12;
            }
            Bank bank = bankWith(capital);
            bank.lend(5 * capital);
            bank.refresh(1, 10 * capital, 0, 5 * capital, 0, 0);
            Exchange x = exchange();
            step(x, r, null, null, new Firms(), book, W, 0, 1);
            double cap = Exchange.BOOK_LIMIT * bank.equity();
            double residue = 150 * Math.ulp(cap);
            double held = (cap - residue) / 2 / x.fair(a);
            for (int c : new int[] { a, b }) {
                r.moveForeign(c, -held);
                r.moveDesk(c, held);
            }
            bank.deskPays(2 * held * x.fair(a));
            bank.markSecurities(2 * held * x.fair(a));
            x.attach(r, null, bank, null, 1);
            cap = Exchange.BOOK_LIMIT * bank.equity();
            double atFair = 0;
            for (int c = 0; c < N; c++) if (c != Equity.BANK) atFair += Math.max(0, r.getDealerShares(c)) * x.fair(c);
            double room = cap - atFair;
            double madeOf = Exchange.BOOK_LIMIT * Math.max(bank.totalAssets(), bank.equity());
            out.printf(java.util.Locale.ROOT, "   DK1 balance sheet %.0e: room %.6g, %.0f steps at the cap; the cap's resolution %.6g, its balance sheet's %.6g%n",
                    capital, room, room / Math.ulp(cap), MoneyAudit.tolerance(0, Math.max(cap, atFair)), MoneyAudit.tolerance(0, madeOf));
            assertTrue("DK1-3 fixture: the balance sheet is four times the cap and more", madeOf >= 4 * cap);
            assertTrue("DK1-3 fixture: the room is past the resolution at the cap's own size",
                    room > MoneyAudit.tolerance(0, Math.max(cap, atFair)));
            assertTrue("DK1-3 fixture: ...inside the resolution at its balance sheet's",
                    room <= MoneyAudit.tolerance(0, madeOf));
            assertTrue("DK1-3 fixture: ...and more than a dust lot of the company it would buy", room / x.fair(target) > OrderBook.DUST);
            double ft = x.fair(target);
            assertTrue("DK1-3 fixture: ...the book's cap the limit that binds: stable cash and capital would carry more",
                    bank.stableDeskRoom() > room && bank.deskCapitalCanCarry(x.markToMarket(r), ft, ft) * ft > room);
            double cheap = x.fair(target) * .000259 / 14.14;
            x.tradeForCheck(target, Exchange.WORLD, OrderBook.Side.SELL, cheap, 100);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, x.fair(target), 100);
            assertTrue("DK1-3: the residue of a leveraged bank's equity buys nothing and sets no last price", !x.hasTraded(target));
            bank.injectCapital(cap * 1e-5);
            x.tradeForCheck(target, Exchange.DESK, OrderBook.Side.BUY, x.fair(target), 100);
            assertTrue("DK1-3 control: room truly left buys the cheap lot", x.hasTraded(target));
            close("DK1-3 control: ...at the price the seller asked", x.lastTrade(target), cheap, 1e-12);
        }
    }

    /**
     * CUR1: what a household cell's buy leaves of its budget after the fill is
     * a subtraction residue, and one at the budget's roundoff buys nothing
     * more. The moneys' own reform's twins (the 80's seed 12, m1808) parted
     * on it: the fill left 8e-10 shares' worth in one and 1.6e-9 in the other,
     * one under the book's dust and one over. Forty budgets each buy the best
     * of two rescue sales whole; those whose fill leaves a positive residue
     * would buy a dust lot of the second.
     */
    static void budgetResidue() {
        out.println("\n--- CUR1. a household's budget its fill spent to the roundoff buys no dust lot of the next share ---");
        int a = Equity.indexOf(Sectors.RETAIL), b = Equity.indexOf(Sectors.INDUSTRY);
        int residues = 0, dustLots = 0;
        for (int i = 0; i < 40; i++) {
            double saved = 10_000 + i * Math.PI * 13;
            Equity reg = withPaid(a, 10_000, 4_000, b, 10_000, 4_000);
            reg.takeAllForCity(a, 1e9);
            reg.takeAllForCity(b, 1e9);
            TreasuryFund fund = new TreasuryFund();
            fund.notePaidInByHand(100_000);
            Exchange x = exchange();
            x.attachFund(fund);
            double askA = reg.fairValue(a, 2_400_000, 0, W) * .4937, askB = reg.fairValue(b, 2_400_000, 0, W) * .7;
            fund.queue(new TreasuryFund.HandOrder(false, a, -1, false, 1e9, 1, askA));
            fund.queue(new TreasuryFund.HandOrder(false, b, -1, false, 1e9, 1, askB));
            HouseholdBalance buyers = savers(saved, 4);
            double budget = x.spareOf(couple(buyers)) * OutwardInvestment.OUT_SPEED;
            double residue = budget - budget / askA * askA;
            if (residue > 1e-12 && residue / askB > OrderBook.DUST) residues++;
            double[] book = new double[N];
            book[a] = book[b] = 2_400_000;
            step(x, reg, buyers, null, new Firms(), book, W, HURDLE, 2);
            if (i == 0) assertTrue("CUR1 fixture: the first sale returns more than the second, both clear the households' hurdle, and the budget buys the first whole",
                    x.expectedReturn(a, askA) > x.expectedReturn(b, askB) && buyers.sharesHeld(a) > 0 && buyers.sharesHeld(a) < 1e9);
            if (buyers.sharesHeld(b) > 0) dustLots++;
        }
        out.printf(java.util.Locale.ROOT, "   CUR1: %d of 40 fills leave a residue that is more than a dust lot of the second share%n", residues);
        assertTrue("CUR1 fixture: some fills leave the budget a positive residue worth more than a dust lot of the second share", residues > 0);
        assertTrue("CUR1: no household buys any of the second share with that residue", dustLots == 0);

        Equity reg = withPaid(a, 10_000, 4_000, b, 10_000, 4_000);
        reg.takeAllForCity(a, 1e9);
        reg.takeAllForCity(b, 1e9);
        TreasuryFund fund = new TreasuryFund();
        fund.notePaidInByHand(100_000);
        Exchange x = exchange();
        x.attachFund(fund);
        double askA = reg.fairValue(a, 2_400_000, 0, W) * .4937, askB = reg.fairValue(b, 2_400_000, 0, W) * .7;
        HouseholdBalance buyers = savers(10_000, 4);
        double half = x.spareOf(couple(buyers)) * OutwardInvestment.OUT_SPEED / 2 / askA;
        fund.queue(new TreasuryFund.HandOrder(false, a, -1, false, half, 1, askA));
        fund.queue(new TreasuryFund.HandOrder(false, b, -1, false, 1e9, 1, askB));
        double[] book = new double[N];
        book[a] = book[b] = 2_400_000;
        step(x, reg, buyers, null, new Firms(), book, W, HURDLE, 2);
        assertTrue("CUR1 control: a budget the first sale leaves half of buys the second share", buyers.sharesHeld(b) > 1);
    }

    /** A zero-value mature company stays untradeable when the real-price anchor raises its presentation floor. */
    static void anchoredFloorCannotTrade() {
        out.println("\n--- the anchored floor cannot attract orders for a worthless company ---");
        int company = Equity.indexOf(Sectors.INDUSTRY);
        HouseholdBalance holders = savers(12, 4);
        Equity reg = equity();
        reg.listIfUnlisted(company, 20_000, holders);
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) reg.recordMonth(company, 0, 0);
        // Expected prices rise while the venue's nominal money unit stays put.
        reg.seedConstants(TODAYS_DOLLAR / 2);
        Exchange ex = exchange();
        Bank bank = bankWith(100_000);
        Firms firms = new Firms();
        double[] book = new double[N];
        double held = holders.sharesHeld(company);
        assertTrue("fixture: a mature company has owners, zero earnings and a presentation floor above nominal money",
                reg.valuedOnRecord(company) && held > 0 && reg.getTrailingIncome(company) == 0
                        && reg.noValue() > Exchange.MIN_FAIR / TODAYS_DOLLAR);
        step(ex, reg, holders, bank, firms, book, W, 0, Equity.RECORD_MONTHS);
        assertTrue("fixture: a live desk sees no book value, spare money or earnings in the company",
                ex.isOpen() && book[company] == 0 && ex.spareOf(company) == 0 && ex.earningsOf(company) == 0);
        assertTrue("the worthless company attracts no buy or sell orders, trades or desk capacity",
                ex.bookOf(company).postedBuy() == 0 && ex.bookOf(company).postedSell() == 0
                        && !ex.hasTraded(company) && ex.deskCanBuy(reg, company) == 0);
        close("a household's real waterfall sale raises nothing from the worthless holding",
                ex.sellForHousehold(reg, bank, holders, couple(holders), 1), 0, 0);
        close("the household keeps every worthless share", holders.sharesHeld(company), held, 0);

        // A separate real market lot preserves the household fixture's never-traded premise above.
        Equity fallen = equity();
        fallen.offer(company, 1_000, 0, null, W);
        Exchange fundMarket = exchange();
        TreasuryFund fund = new TreasuryFund();
        fundMarket.attachFund(fund);
        Firms fallenFirms = new Firms();
        double[] fallenBook = bookOf(company, 1_000);
        step(fundMarket, fallen, null, null, fallenFirms, fallenBook, W, 0, 1);
        double lot = fallen.getShares(company) * TreasuryFund.OWNERSHIP_LIMIT / 2;
        double paidForLot = lot * fundMarket.fair(company);
        // An opening treasury budget pays in by hand; the actual fill transfers all of it to the world.
        fund.notePaidInByHand(paidForLot);
        fundMarket.tradeForCheck(company, Exchange.WORLD, OrderBook.Side.SELL, fundMarket.fair(company), lot);
        double bought = 0;
        for (OrderBook.Fill f : fundMarket.tradeForCheck(company, Exchange.FUND, OrderBook.Side.BUY, fundMarket.fair(company), lot))
            if (f.buyer().equals(Exchange.FUND) && f.seller().equals(Exchange.WORLD)) bought += f.quantity();
        close("fixture: the fund's real market lot was settled from the world", bought, lot, 1e-9);
        close("the fund's opening budget is conserved as its cash plus the actual payment abroad",
                fund.getCash() + fundMarket.getFundBoughtAbroad(), paidForLot, 1e-9);
        fund.setWithdrawal(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP);
        close("fixture: its fully invested fund pays nothing and must sell for its withdrawal",
                fund.payTransfer(fundMarket.cityValue(fallen), 1900), 0, 0);
        double owed = fund.getToRaise();
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) fallen.recordMonth(company, 0, 0);
        fallen.seedConstants(TODAYS_DOLLAR / 2);
        fallenBook[company] = 0;
        step(fundMarket, fallen, null, null, fallenFirms, fallenBook, W, 0, Equity.RECORD_MONTHS);
        assertTrue("fixture: the fund still holds its lot and owes a withdrawal when genuine mature value falls to the raised floor",
                owed > 0 && fallen.valuedOnRecord(company) && fallen.getTrailingIncome(company) == 0
                        && fundMarket.spareOf(company) == 0 && fallenBook[company] == 0 && fundMarket.atFloor(company)
                        && fallen.noValue() > Exchange.MIN_FAIR / TODAYS_DOLLAR && fallen.getCityMarketShares(company) == lot);
        close("the withdrawal cannot produce a FUND ask from a worthless market lot",
                fundMarket.bookOf(company).resting(Exchange.FUND, OrderBook.Side.SELL), 0, 0);
        assertTrue("even an arriving world buyer cannot fill that fund withdrawal",
                fundMarket.tradeForCheck(company, Exchange.WORLD, OrderBook.Side.BUY, paidForLot / lot, lot).isEmpty());
        close("the worthless fund lot raises no cash", fund.getCash(), 0, 0);
        close("the world pays no proceeds for that worthless fund lot", fundMarket.getFundSoldAbroad(), 0, 0);
        close("the refused withdrawal keeps its entire unpaid amount", fund.getToRaise(), owed, 0);
        close("the refused withdrawal keeps the fund's entire real market lot", fallen.getCityMarketShares(company), lot, 0);

        for (int m = 0; m < Equity.RECORD_MONTHS; m++) reg.recordMonth(company, 100, 0);
        step(ex, reg, holders, bank, firms, book, W, 0, 2 * Equity.RECORD_MONTHS);
        assertTrue("actual positive earnings restore the desk's bid and capacity above the floor",
                ex.fair(company) > reg.noValue() && ex.bestBid(company) > 0 && ex.deskCanBuy(reg, company) > 0);
        double grossShares = couple(holders).households() / ex.bestBid(company);
        assertTrue("fixture: the resting and live desk capacity cover the recovery sale's gross dollar",
                ex.bookOf(company).resting(Exchange.DESK, OrderBook.Side.BUY) > grossShares
                        && ex.deskCanBuy(reg, company) > grossShares);
        double taxBefore = holders.getCapitalGainsTax();
        double raised = ex.sellForHousehold(reg, bank, holders, couple(holders), 1);
        double withheld = holders.getCapitalGainsTax() - taxBefore;
        assertTrue("the recovered holding really raises net cash and withholds its capital-gains tax",
                raised > 0 && raised <= 1 && withheld > 0);
        close("the recovery sale's net cash plus actual tax equals the gross dollar requested",
                raised + withheld / couple(holders).households(), 1, 1e-9);
        assertTrue("recovery trades real shares from the household into the desk",
                ex.hasTraded(company) && holders.sharesHeld(company) < held && reg.getDealerShares(company) > 0);
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        rescueSaleChecks();
        anchoredFloorCannotTrade();
        residueRooms();
        budgetResidue();

        int RETAIL = Equity.indexOf(Sectors.RETAIL);
        int INDUSTRY = Equity.indexOf(Sectors.INDUSTRY);
        int MATERIALS = Equity.indexOf(Sectors.MATERIALS);
        String DESK = Exchange.DESK;

        /* ================= 1. the price is the quote ================= */
        out.println("--- 1. before its first trade a company is priced at fair value; after it, at its quote, the last trade beside it ---");

        HouseholdBalance town1 = savers(12.0, 4.0);          // at its cushion: it neither buys nor rebalances
        Equity reg1 = equity();
        reg1.listIfUnlisted(INDUSTRY, 20_000, town1);       // 200 shares each, $1 a share on the books
        Exchange ex1 = exchange();
        Bank bank1 = bankWith(100_000);
        double[] book1 = bookOf(INDUSTRY, 20_000);
        step(ex1, reg1, town1, bank1, new Firms(), book1, W, 0, 1);
        double fair1 = 1.0, bid1 = fair1 * (1 - Exchange.SPREAD / 2);
        assertTrue("a bank with capital posts on the book", ex1.isOpen());
        close("fair value is the register's reckoning: book over shares", ex1.fair(INDUSTRY), fair1, 1e-12);
        assertTrue("...and before any trade the price is it", !ex1.hasTraded(INDUSTRY) && ex1.price(INDUSTRY) == fair1);
        close("the desk bids half a spread under fair value", ex1.bestBid(INDUSTRY), bid1, 1e-12);
        close("...for the tightest of its limits: its capital (marked at the price it pays), its caps, the float",
                ex1.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.BUY), freshDeskLimit(bank1, bid1, fair1, reg1.getShares(INDUSTRY)), 1e-6);
        assertTrue("...and asks nothing: it holds nothing", Double.isNaN(ex1.bestAsk(INDUSTRY)));

        Household seller1 = couple(town1);
        double raised1 = ex1.sellForHousehold(reg1, bank1, town1, seller1, 50);
        double sold1 = 100 * 50 / bid1;
        close("a household short of money sells into the desk's bid for what it is short", raised1, 50, 1e-9);
        close("...at the bid: the shares it gave up", 200 - seller1.shares(INDUSTRY), 50 / bid1, 1e-9);
        close("THE LAST TRADE IS THE DESK'S BID, which the household sold into", ex1.lastTrade(INDUSTRY), bid1, 1e-12);
        close("...the book's own last price", ex1.bookOf(INDUSTRY).lastPrice(), bid1, 1e-12);
        assertTrue("...only the bid rests, so the price is the last trade held inside it: the more of the two",
                !Double.isNaN(ex1.bestBid(INDUSTRY)) && Double.isNaN(ex1.bestAsk(INDUSTRY))
                        && ex1.price(INDUSTRY) == Math.max(ex1.lastTrade(INDUSTRY), ex1.bestBid(INDUSTRY)));
        close("...with fair value beside it, unmoved", ex1.fair(INDUSTRY), fair1, 1e-12);
        close("the desk carries its inventory at the lower of the two", ex1.mark(INDUSTRY), bid1, 1e-12);
        close("...and holds what it bought", reg1.getDealerShares(INDUSTRY), sold1, 1e-9);
        close("the register still agrees with the households", reg1.getDomesticShares(INDUSTRY), town1.sharesHeld(INDUSTRY), 1e-9);

        step(ex1, reg1, town1, bank1, new Firms(), book1, W, 0, 2);
        close("a month on, with nothing traded, the last trade is still the desk's bid it was", ex1.lastTrade(INDUSTRY), bid1, 1e-12);
        close("...the desk asks half a spread over fair value", ex1.bestAsk(INDUSTRY), fair1 * (1 + Exchange.SPREAD / 2), 1e-12);
        close("...so a bid and an ask rest and the price is the middle of them", ex1.price(INDUSTRY),
                (ex1.bestBid(INDUSTRY) + ex1.bestAsk(INDUSTRY)) / 2, 1e-12);
        assertTrue("...which is not the last trade: the desk's quotes are a half spread either side of fair value", ex1.price(INDUSTRY) != ex1.lastTrade(INDUSTRY));
        close("...for exactly what it holds", ex1.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.SELL), sold1, 1e-9);

        /* ================= 2. nobody is obliged ================= */
        out.println("\n--- 2. nobody is obliged: a seller with no buyer waits, and the desk takes what its capital carries ---");

        HouseholdBalance broke = savers(0.0, 4.0);
        Equity reg2 = equity();
        reg2.listIfUnlisted(RETAIL, 5_000, broke);          // fifty shares each, $1 a share
        Exchange ex2 = exchange();
        Bank dead = bankWith(0);
        double[] book2 = bookOf(RETAIL, 5_000);
        step(ex2, reg2, broke, dead, new Firms(), book2, W, 0, 1);
        assertTrue("a bank with no capital posts nothing", !ex2.isOpen() && Double.isNaN(ex2.bestBid(RETAIL)));
        broke.setMarket(ex2, reg2, dead);
        double[][] hundred = new double[FamilyStructure.values().length][PayTier.values().length];
        hundred[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 100;
        double[] pay = new double[HouseholdBalance.ROWS];
        pay[PayTier.UNSKILLED.ordinal()] = 100 * 4.0;
        double[] none = new double[HouseholdBalance.ROWS];
        double[] shop = new double[HouseholdBalance.ROWS];
        shop[PayTier.UNSKILLED.ordinal()] = 100 * 6.0;       // spent $6k on $4k of pay: $2k short each
        broke.advanceMonth((s, t) -> hundred[s.ordinal()][t.ordinal()], pay, 0, none, shop, .25, .05, 1);
        String brokeName = Exchange.CELL + couple(broke).key();
        close("a household short of money with nobody bidding sells nothing", couple(broke).sold(), 0, 1e-12);
        close("...keeps its shares", couple(broke).shares(RETAIL), 50, 1e-12);
        assertTrue("...its ask waits on the book", ex2.bookOf(RETAIL).resting(brokeName, OrderBook.Side.SELL) > 0);
        assertTrue("...and it borrows what it was short", couple(broke).debt() > 0);
        close("the price did not move: nothing traded", ex2.price(RETAIL), 1.0, 1e-12);
        step(ex2, reg2, broke, dead, new Firms(), book2, W, 0, 2);
        boolean fromMonthOne = false;
        for (OrderBook.Order o : ex2.bookOf(RETAIL).asks()) if (o.who().equals(brokeName) && o.month() < 2) fromMonthOne = true;
        assertTrue("the step withdraws it and counts the seller who waited (what rests now is the step's own)",
                ex2.getLastSellsWaited() >= 1 && !fromMonthOne);

        HouseholdBalance many = savers(0.0, 4.0);
        Equity reg2b = equity();
        reg2b.listIfUnlisted(RETAIL, 10_000, many);         // a hundred shares each
        Exchange ex2b = exchange();
        Bank small = bankWith(100);
        step(ex2b, reg2b, many, small, new Firms(), bookOf(RETAIL, 10_000), W, 0, 1);
        double carries = ex2b.bookOf(RETAIL).resting(DESK, OrderBook.Side.BUY);
        close("fixture: a small bank's desk bids for the tightest of its limits",
                carries, freshDeskLimit(small, 1.0 * (1 - Exchange.SPREAD / 2), 1.0, 10_000), 1e-6);
        double wants = 100 * 90 / (1.0 * (1 - Exchange.SPREAD / 2));
        assertTrue("fixture: ...which is less than a hundred households short of $90k each offer", wants > carries);
        String manyName = Exchange.CELL + couple(many).key();
        double restingBefore2b = ex2b.bookOf(RETAIL).resting(manyName, OrderBook.Side.SELL);
        double raised2b = ex2b.sellForHousehold(reg2b, small, many, couple(many), 90) * 100;
        close("the desk takes what its limits allow and not a share more", reg2b.getDealerShares(RETAIL), carries, 1e-6);
        close("...the household raising what it paid", raised2b, carries * (1 - Exchange.SPREAD / 2), 1e-6);
        close("...and the rest of its offer waits on the book, unfilled: AN UNFILLED SALE RESTS",
                ex2b.bookOf(RETAIL).resting(manyName, OrderBook.Side.SELL) - restingBefore2b, wants - carries, 1e-6);

        /* ================= 2b. the desk's caps (round 3) ================= */
        out.println("\n--- 2b. the desk's caps: POSITION_LIMIT in one company and BOOK_LIMIT in all, beside its capital; the tightest binds ---");

        // A fresh bank with capital to spare: the single-name cap binds.
        HouseholdBalance capHolders = savers(12.0, 4.0);
        Equity regC = equity();
        regC.listIfUnlisted(RETAIL, 100_000, capHolders);    // a thousand shares a household, $1 each
        Exchange exC = exchange();
        Bank capBank = bankWith(10_000);
        step(exC, regC, capHolders, capBank, new Firms(), bookOf(RETAIL, 100_000), W, 0, 1);
        double bidC = 1.0 * (1 - Exchange.SPREAD / 2);
        double position = Exchange.POSITION_LIMIT * capBank.equity() / 1.0;
        assertTrue("fixture: its capital would carry more than a quarter of its equity in the company",
                capBank.deskCanCarry(0, bidC, bidC) > position);
        close("the desk bids for POSITION_LIMIT of the bank's equity in one company, at fair value",
                exC.bookOf(RETAIL).resting(DESK, OrderBook.Side.BUY), position, 1e-9);
        assertTrue("...counted as the cap that bound", exC.getLastDeskBound(Exchange.BOUND_POSITION) >= 1);
        double restingC = exC.bookOf(RETAIL).resting(Exchange.CELL + couple(capHolders).key(), OrderBook.Side.SELL);
        double raisedC = exC.sellForHousehold(regC, capBank, capHolders, couple(capHolders), 50) * 100;
        close("a household offering $5,000k sells only what the cap leaves", raisedC, position * bidC, 1e-6);
        close("...the desk holding a quarter of the equity it posted on, at fair value, no more", regC.getDealerShares(RETAIL) * 1.0,
                position, 1e-9);
        close("...and the rest of the sale rests on the book", exC.bookOf(RETAIL).resting(Exchange.CELL + couple(capHolders).key(),
                OrderBook.Side.SELL) - restingC, 100 * 50 / bidC - position, 1e-6);

        // CBK3: an insured loan book leaves equity but consumes all except
        // $100 of stable cash. Every other desk limit permits a larger bid.
        HouseholdBalance stableHolders = savers(12, 4);
        Equity stableReg = equity();
        stableReg.listIfUnlisted(RETAIL, 100_000, stableHolders);
        Bank stableBank = bankWith(10_000);
        stableBank.refresh(1, 0, 0, 10_000, 0, 0);
        stableBank.setWeightedBook(0, 0, 0);
        stableBank.setMortgageBook(10_000, 0);
        stableBank.setCash(100);
        Exchange stableEx = exchange();
        step(stableEx, stableReg, stableHolders, stableBank, new Firms(), bookOf(RETAIL, 100_000), W, 0, 1);
        close("stable cash limits the actual posted desk bid", stableEx.bookOf(RETAIL).resting(DESK, OrderBook.Side.BUY),
                100 / bidC, 1e-9);
        assertTrue("the stable cash limit is counted only at the real posting",
                stableEx.getLastDeskBound(Exchange.BOUND_STABLE) == 1
                        && stableEx.getLifeDeskBound(Exchange.BOUND_STABLE) == 1);
        stableEx.deskCanBuy(stableReg, RETAIL);
        stableBank.deskCanCarry(0, bidC, bidC);
        assertTrue("previewing capacity does not add a bound event",
                stableEx.getLastDeskBound(Exchange.BOUND_STABLE) == 1);
        step(stableEx, stableReg, stableHolders, stableBank, new Firms(), bookOf(RETAIL, 100_000), W, 0, 2);
        assertTrue("a new month resets the last count and carries its lifetime count",
                stableEx.getLastDeskBound(Exchange.BOUND_STABLE) == 1
                        && stableEx.getLifeDeskBound(Exchange.BOUND_STABLE) == 2);
        stableEx.reset();
        assertTrue("a new city clears both stable cash counts", stableEx.getLastDeskBound(Exchange.BOUND_STABLE) == 0
                && stableEx.getLifeDeskBound(Exchange.BOUND_STABLE) == 0);

        // The same bank already holding its aggregate cap's worth elsewhere: the book cap binds.
        HouseholdBalance bookHolders = savers(12.0, 4.0);
        Equity regB = equity();
        regB.listIfUnlisted(RETAIL, 100_000, bookHolders);
        regB.listIfUnlisted(INDUSTRY, 100_000, bookHolders);
        Bank bookBank = bankWith(10_000);
        couple(bookHolders).shares[INDUSTRY] -= 40;          // 4,000 of Industry on the desk: $4,000k at fair value
        regB.moveDesk(INDUSTRY, 4_000);
        Exchange exB = exchange();
        double[] bookBoth = new double[N];
        bookBoth[RETAIL] = 100_000;
        bookBoth[INDUSTRY] = 100_000;
        double eqB = bookBank.equity();                      // the equity the desk posts on
        step(exB, regB, bookHolders, bookBank, new Firms(), bookBoth, W, 0, 1);
        double bookRoom = (Exchange.BOOK_LIMIT * eqB - 4_000 * 1.0) / 1.0;
        assertTrue("fixture: what the book has left is under the single-name cap", bookRoom < Exchange.POSITION_LIMIT * eqB);
        close("with $4,000k of Industry held, the desk bids for Retail only what BOOK_LIMIT leaves",
                exB.bookOf(RETAIL).resting(DESK, OrderBook.Side.BUY), bookRoom, 1e-9);
        assertTrue("...counted as the cap that bound", exB.getLastDeskBound(Exchange.BOUND_BOOK) >= 1);
        close("...its Industry bid none: it is at the single-name cap there", exB.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.BUY),
                Math.max(0, Math.min(Exchange.POSITION_LIMIT * eqB - 4_000, bookRoom)), 1e-9);

        /* ================= 2c. what is over the caps, offered at fair value ================= */
        out.println("\n--- 2c. what the desk holds over its caps it offers at fair value, and the rest at its ask ---");

        // A $10,000k bank holding 4,000 of Retail at $1: 40% of its equity,
        // 1,500 shares over POSITION_LIMIT. Its holders at their cushion: no
        // household buys, and no company bids.
        HouseholdBalance xsHolders = savers(12.0, 4.0);
        Equity regX = equity();
        regX.listIfUnlisted(RETAIL, 100_000, xsHolders);
        couple(xsHolders).shares[RETAIL] -= 40;
        regX.moveDesk(RETAIL, 4_000);
        Bank xsBank = bankWith(10_000);
        Exchange exX = exchange();
        double eqX = xsBank.equity();
        step(exX, regX, xsHolders, xsBank, new Firms(), bookOf(RETAIL, 100_000), W, 0, 1);
        double fairX = exX.fair(RETAIL), overX = 4_000 - Exchange.POSITION_LIMIT * eqX / fairX;
        assertTrue("fixture: the desk holds more than POSITION_LIMIT of the bank's equity in one company, under BOOK_LIMIT in all",
                4_000 * fairX > Exchange.POSITION_LIMIT * eqX && 4_000 * fairX <= Exchange.BOOK_LIMIT * eqX);
        double atFair = 0, atAsk = 0, lowest = Double.POSITIVE_INFINITY;
        for (OrderBook.Order o : exX.bookOf(RETAIL).asks()) {
            if (!o.who().equals(DESK)) continue;
            lowest = Math.min(lowest, o.price());
            if (o.price() == fairX) atFair += o.quantity();
            else if (o.price() == fairX * (1 + Exchange.SPREAD / 2)) atAsk += o.quantity();
        }
        close("a desk over its position cap offers exactly the excess, at fair value", atFair, overX, 1e-9);
        close("...counted as the month's excess", exX.getLastExcessOffered(RETAIL), overX, 1e-9);
        close("...and the rest of what it holds at fair value plus half the spread", atAsk, 4_000 - overX, 1e-9);
        assertTrue("nothing is asked under fair value", lowest >= fairX);
        close("with no bid to meet it, the excess rests, on offer at fair value", exX.deskExcessOnOffer(RETAIL), overX * fairX, 1e-9);
        close("...and nothing of it sold", exX.getLifeExcessSold(), 0, 0);

        // The next month the company, far over its target, bids for its own
        // shares: the excess at fair value is the cheapest ask, and it sells.
        Equity regXs = withRecord(RETAIL, fading(100_000 * Equity.requiredReturn(W)));   // earning what makes it worth its $1 a share
        HouseholdBalance xsOwners = savers(12.0, 4.0);
        regXs.listIfUnlisted(RETAIL, 100_000, xsOwners);
        couple(xsOwners).shares[RETAIL] -= 40;
        regXs.moveDesk(RETAIL, 4_000);
        Bank xsBank2 = bankWith(10_000);
        Exchange exXs = exchange();
        Firms buyer = new Firms();
        buyer.assets[RETAIL] = 100_000; buyer.equity[RETAIL] = 100_000;
        buyer.cash[RETAIL] = 50_000; buyer.opex[RETAIL] = 100;
        double deskCash = xsBank2.getCash(), eqXs = xsBank2.equity();   // the equity the desk posts on
        step(exXs, regXs, xsOwners, xsBank2, buyer, bookOf(RETAIL, 100_000), W, DEPOSIT_AT_HURDLE, 1);
        double spentX = 50_000 - buyer.cash[RETAIL];
        double fairXs = exXs.fair(RETAIL), overXs = 4_000 - Exchange.POSITION_LIMIT * eqXs / fairXs;
        assertTrue("fixture: the company's month of buybacks is less than the desk's excess", spentX > 0 && spentX / fairXs < overXs);
        close("the excess sells when a bid meets it: the company's buyback took it", exXs.getLifeExcessSold(), spentX, 1e-9);
        close("...at fair value, not under it", exXs.price(RETAIL), fairXs, 1e-12);
        close("...out of the desk's holding", 4_000 - regXs.getDealerShares(RETAIL), spentX / fairXs, 1e-9);
        close("...into the bank's cash", xsBank2.getCash() - deskCash, spentX, 1e-9);
        close("...and the rest of the excess still rests at fair value", exXs.deskExcessOnOffer(RETAIL),
                (overXs - spentX / fairXs) * fairXs, 1e-9);

        // A desk under both caps: 1,000 of Retail on the same bank.
        HouseholdBalance underHolders = savers(12.0, 4.0);
        Equity regUc = equity();
        regUc.listIfUnlisted(RETAIL, 100_000, underHolders);
        couple(underHolders).shares[RETAIL] -= 10;
        regUc.moveDesk(RETAIL, 1_000);
        Exchange exUc = exchange();
        step(exUc, regUc, underHolders, bankWith(10_000), new Firms(), bookOf(RETAIL, 100_000), W, 0, 1);
        close("a desk under both caps offers no excess", exUc.getLastExcessOffered(RETAIL), 0, 0);
        close("...and asks what it holds at fair value plus half the spread", exUc.bestAskOf(RETAIL, DESK),
                exUc.fair(RETAIL) * (1 + Exchange.SPREAD / 2), 1e-12);

        // The book over BOOK_LIMIT: 4,000 of Retail, 1,000 each of Industry
        // and Materials - $6,000k at fair value against a $5,000k cap.
        HouseholdBalance bookX = savers(12.0, 4.0);
        Equity regBx = equity();
        for (int c : new int[] { RETAIL, INDUSTRY, MATERIALS }) regBx.listIfUnlisted(c, 100_000, bookX);
        couple(bookX).shares[RETAIL] -= 40;
        couple(bookX).shares[INDUSTRY] -= 10;
        couple(bookX).shares[MATERIALS] -= 10;
        regBx.moveDesk(RETAIL, 4_000);
        regBx.moveDesk(INDUSTRY, 1_000);
        regBx.moveDesk(MATERIALS, 1_000);
        Bank bookBankX = bankWith(10_000);
        double eqBx = bookBankX.equity();
        Exchange exBx = exchange();
        double[] three = new double[N];
        three[RETAIL] = three[INDUSTRY] = three[MATERIALS] = 100_000;
        step(exBx, regBx, bookX, bookBankX, new Firms(), three, W, 0, 1);
        double overBook = 6_000 - Exchange.BOOK_LIMIT * eqBx;
        assertTrue("fixture: the book is over BOOK_LIMIT, and only Retail over POSITION_LIMIT",
                overBook > 0 && 1_000 < Exchange.POSITION_LIMIT * eqBx && 4_000 > Exchange.POSITION_LIMIT * eqBx);
        close("the book's excess is spread pro rata by value at fair value: Industry its sixth",
                exBx.getLastExcessOffered(INDUSTRY), overBook * 1_000 / 6_000, 1e-9);
        close("...Materials the same", exBx.getLastExcessOffered(MATERIALS), overBook * 1_000 / 6_000, 1e-9);
        close("a holding over both caps offers the larger of its two excesses, not the two added",
                exBx.getLastExcessOffered(RETAIL), Math.max(4_000 - Exchange.POSITION_LIMIT * eqBx, overBook * 4_000 / 6_000), 1e-9);

        /* ================= 3. the leavers ================= */
        out.println("\n--- 3. a household that leaves sells its shares on the way out, or they rest unfilled ---");

        double[][] fewer = new double[FamilyStructure.values().length][PayTier.values().length];
        fewer[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 80;
        double[] income = new double[HouseholdBalance.ROWS];
        income[PayTier.UNSKILLED.ordinal()] = 80 * 4.0;

        HouseholdBalance town3 = savers(20.0, 4.0);
        Equity reg3 = equity();
        reg3.listIfUnlisted(RETAIL, 10_000, town3);
        town3.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, none, none, .25, .05, 1);
        close("fixture: twenty households leave with two thousand shares", town3.getSharesTakenAway(RETAIL), 2_000, 1e-9);
        reg3.followEmigrants(town3);
        close("...held abroad from the moment they go", reg3.getForeignShares(RETAIL), 2_000, 1e-9);
        Exchange ex3 = exchange();
        Bank bank3 = bankWith(10_000);
        step(ex3, reg3, town3, bank3, new Firms(), bookOf(RETAIL, 10_000), W, 0, 1);
        double bid3 = 1.0 * (1 - Exchange.SPREAD / 2);
        close("the leavers sell into the desk's bid, and the cash leaves with them",
                ex3.getEmigrantsPaid(RETAIL), 2_000 * bid3, 1e-9);
        close("...out of the bank's cash", bank3.getCash(), 10_000 - 2_000 * bid3, 1e-9);
        close("...onto the desk", reg3.getDealerShares(RETAIL), 2_000, 1e-9);
        close("...and nothing is held abroad any more", reg3.getForeignShares(RETAIL), 0, 1e-9);
        close("the register still agrees with the households", reg3.getDomesticShares(RETAIL), town3.sharesHeld(RETAIL), 1e-9);

        HouseholdBalance town3b = savers(20.0, 4.0);
        Equity reg3b = equity();
        reg3b.listIfUnlisted(RETAIL, 10_000, town3b);
        town3b.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, none, none, .25, .05, 1);
        reg3b.followEmigrants(town3b);
        Exchange ex3b = exchange();
        step(ex3b, reg3b, town3b, dead, new Firms(), bookOf(RETAIL, 10_000), W, 0, 1);
        close("with nobody bidding, an emigrant's shares rest unfilled on the book",
                ex3b.bookOf(RETAIL).resting(Exchange.EMIGRANTS, OrderBook.Side.SELL), 2_000, 1e-9);
        close("...nobody paid them", ex3b.getEmigrantsPaid(RETAIL), 0, 1e-12);
        town3b.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, none, none, .25, .05, 1);
        step(ex3b, reg3b, town3b, dead, new Firms(), bookOf(RETAIL, 10_000), W, 0, 2);
        assertTrue("the next step withdraws their ask and counts it waited",
                ex3b.getLastSellsWaited() >= 1 && ex3b.bookOf(RETAIL).resting(Exchange.EMIGRANTS, OrderBook.Side.SELL) == 0);
        close("...and their shares stay abroad with them", reg3b.getForeignShares(RETAIL), 2_000, 1e-9);

        /* ================= 4. the world ================= */
        out.println("\n--- 4. the world sells when the yield at the bid is under its hurdle, and bids when the price beats it ---");

        // The company earns what it pays out, $480 a year (EM1: it is valued on its earnings, and income and dividend were not the same number).
        Equity reg4 = withPaid(INDUSTRY, 40, 40);
        reg4.offer(INDUSTRY, 1_000, 0, null, W);            // 1,000 shares abroad
        close("fixture: the company is wholly foreign-owned", reg4.foreignShare(INDUSTRY), 1.0, 1e-12);
        Exchange ex4 = exchange();
        Bank bank4 = bankWith(100_000);
        double[] book4 = bookOf(INDUSTRY, 20_000);
        Firms firms4 = new Firms().worth(reg4, INDUSTRY, 20_000, W);   // worth $20 a share, money past its earnings: the $480 yields 2.4%
        step(ex4, reg4, new HouseholdBalance(), bank4, firms4, book4, W, .10, 1);
        double deskBid4 = 20.0 * (1 - Exchange.SPREAD / 2);
        double y4 = .48 / deskBid4;
        assertTrue("fixture: the yield at the desk's bid is under the world's hurdle", y4 < HURDLE * (1 - Exchange.FOREIGN_TOLERANCE));
        double wantSell = Exchange.FOREIGN_SPEED * (1 - y4 / HURDLE) * 1_000;
        close("the world sells a share of its holding in proportion to the shortfall",
                1_000 - reg4.getForeignShares(INDUSTRY), wantSell, 1e-9);
        close("...to the desk", reg4.getDealerShares(INDUSTRY), wantSell, 1e-9);
        close("...at the desk's bid, the resting price", ex4.getBoughtFromAbroad(INDUSTRY), wantSell * deskBid4, 1e-9);

        // The world bids when a distressed last trade leaves the yield at the
        // price past its hurdle - and rests AT the market, where a household
        // short of money finds it.
        HouseholdBalance town4 = savers(12.0, 4.0);         // at its cushion: nothing to rebalance at the step
        Equity reg4b = withPaid(INDUSTRY, 40, 40);           // earning what it pays, $480 a year
        reg4b.offer(INDUSTRY, 1_000, 0, null, W);
        reg4b.moveForeign(INDUSTRY, -500);                   // half of it held at home
        couple(town4).shares[INDUSTRY] += 5;
        double[] book4b = bookOf(INDUSTRY, 1_000);           // book $1; the earnings are worth $9.60 a share
        Exchange ex4b = exchange();
        double fair4b = .48 / HURDLE;
        double last4b = .8 * fair4b;
        ex4b.bookOf(INDUSTRY).seedLastPrice(last4b);         // it last traded at 80% of what it is worth
        step(ex4b, reg4b, town4, dead, new Firms(), book4b, W, .10, 1);
        close("fixture: fair value is the earnings (here the dividend) capitalised at the hurdle", ex4b.fair(INDUSTRY), fair4b, 1e-9);
        double yPrice = .48 / last4b;
        double wantBuy = Exchange.FOREIGN_SPEED * (yPrice / HURDLE - 1) * reg4b.getOutstanding(INDUSTRY);
        close("the world bids for a share of the float in proportion to the excess yield",
                ex4b.bookOf(INDUSTRY).resting(Exchange.WORLD, OrderBook.Side.BUY), wantBuy, 1e-9);
        close("...resting at the market, the last trade - not at its reservation",
                ex4b.bestBid(INDUSTRY), Math.min(last4b, .48 / (HURDLE * (1 + Exchange.FOREIGN_TOLERANCE))), 1e-12);
        couple(town4).rate = .10;                            // its credit costs 10%: it asks $4.80
        double raised4 = ex4b.sellForHousehold(reg4b, dead, town4, couple(town4), 1.0) * 100;
        double q4 = 500 * 1.0 * 100 / (500 * .48 / .10);    // sized at its own ask
        close("a household short of money sells into the world's bid", 500 - town4.sharesHeld(INDUSTRY), q4, 1e-9);
        close("...declared abroad, at the world's price", ex4b.getHouseholdsSoldAbroad(INDUSTRY), q4 * last4b, 1e-9);
        close("...raising what it was short and banking the rest", raised4, 100, 1e-9);
        close("...the shares abroad again", reg4b.getForeignShares(INDUSTRY), 500 + q4, 1e-9);

        Equity reg4c = equity();                         // no record: NEW
        reg4c.offer(INDUSTRY, 1_000, 0, null, W);
        Exchange ex4c = exchange();
        step(ex4c, reg4c, new HouseholdBalance(), bankWith(10_000), new Firms(), book4, W, .10, 1);
        close("a company with no record is not traded by the world: not sold", ex4c.getBoughtFromAbroad(INDUSTRY), 0, 1e-12);
        assertTrue("...and not bid for", ex4c.bookOf(INDUSTRY).resting(Exchange.WORLD, OrderBook.Side.BUY) == 0);

        /* ================= 5. the household cells ================= */
        out.println("\n--- 5. each cell buys the best yield with its own money, and rests the rest at the market ---");

        // Industry earns $1.20 a share a year on 1,000 and pays $0.48 of it...
        Equity reg5 = withPaid(INDUSTRY, 100, 40,
                RETAIL, 200, 80);                            // ...Retail $0.24 a share on 10,000 and pays $0.096
        reg5.offer(INDUSTRY, 1_000, 0, null, W);
        reg5.offer(RETAIL, 10_000, 0, null, W);
        reg5.moveForeign(INDUSTRY, -10); reg5.moveDesk(INDUSTRY, 10);         // the desk holds ten of Industry...
        reg5.moveForeign(RETAIL, -10_000); reg5.moveDesk(RETAIL, 10_000);     // ...and all of Retail
        Bank bank5 = bankWith(1_000_000);
        double[] book5 = new double[N];
        book5[INDUSTRY] = 1_000;                             // (a company with a year on its record is not valued on its book now)
        book5[RETAIL] = 30_000;
        // EM1: a share is its money at face and its earnings capitalised. Industry is worth its earnings, $24 a share, returning the required return;
        // Retail $6.30 a share, $2.40 of it earnings and the rest money past them: returning less.
        Firms firms5 = new Firms().worth(reg5, RETAIL, 63_000, W);
        HouseholdBalance buyers = savers(100.0, 4.0);        // $88k past the cushion each
        double wanted = 100 * (100.0 - HouseholdBalance.SHARE_CUSHION_MONTHS * 4.0) * OutwardInvestment.OUT_SPEED;
        Exchange ex5 = exchange();
        step(ex5, reg5, buyers, bank5, firms5, book5, W, 0, 1);
        double askInd = ex5.fair(INDUSTRY) * (1 + Exchange.SPREAD / 2), askRet = ex5.fair(RETAIL) * (1 + Exchange.SPREAD / 2);
        // ...both over the floor a cell buys on: the best of the deposit, the dollars abroad and the paper, plus the premium, and the band.
        double floor5 = (W + Exchange.HOUSEHOLD_PREMIUM) * (1 + Exchange.BAND);
        assertTrue("fixture: Industry returns more at the desk's ask than Retail, both over the best alternative plus the premium and the band",
                ex5.expectedReturn(INDUSTRY, askInd) > ex5.expectedReturn(RETAIL, askRet) && ex5.expectedReturn(RETAIL, askRet) > floor5);
        close("the cell takes everything asked of the best yield first", ex5.getSoldToHouseholds(INDUSTRY), 10 * askInd, 1e-9);
        close("...then the next best with the rest", ex5.getSoldToHouseholds(RETAIL), wanted - 10 * askInd, 1e-9);
        close("...its month's money, out of its own savings", couple(buyers).savings(), 100.0 - wanted / 100, 1e-9);
        close("...into shares of both", buyers.sharesHeld(INDUSTRY), 10, 1e-9);
        close("...the register agreeing on each", reg5.getDomesticShares(RETAIL), buyers.sharesHeld(RETAIL), 1e-9);
        close("the desk sold nothing it did not have", reg5.getDealerShares(INDUSTRY), 0, 1e-9);

        /*
         * EM1: a cell's reservation is the lesser of the price that returns the
         * floor and fair value plus half the spread - the desk's ask. A cell that
         * has just taken the ask would then rest at its reservation as well as at
         * the market, the claim empty; so nothing is asked here, the desk holds
         * none, and the company last traded under value. The cell rests at that
         * trade, under its reservation.
         */
        Equity reg5b = withPaid(INDUSTRY, 100, 40, RETAIL, 200, 80);
        reg5b.offer(INDUSTRY, 1_000, 0, null, W);
        reg5b.offer(RETAIL, 10_000, 0, null, W);             // Retail all abroad: nothing asked
        HouseholdBalance keen = savers(100.0, 4.0);
        Exchange ex5b = exchange();
        double last5b = .9 * ex5.fair(INDUSTRY);
        ex5b.bookOf(INDUSTRY).seedLastPrice(last5b);         // it last traded at 90% of what it is worth
        step(ex5b, reg5b, keen, dead, new Firms(), book5, W, 0, 1);   // Retail with no money past its earnings: it returns the required return, and the world, which holds it all, asks nothing
        String keenName = Exchange.CELL + couple(keen).key();
        close("with nothing asked, what the cell has rests as a bid on the best return",
                ex5b.bookOf(INDUSTRY).resting(keenName, OrderBook.Side.BUY), wanted / last5b, 1e-9);
        close("...AT THE MARKET, its last trade - not at the price that returns the floor",
                ex5b.bestBid(INDUSTRY), last5b, 1e-12);
        double reservation5 = Math.min(1.2 / floor5, ex5b.fair(INDUSTRY) * (1 + Exchange.SPREAD / 2));
        assertTrue("...which is higher: the reservation is the lesser of the price that returns the floor and the desk's ask",
                reservation5 > 1.05 * last5b);

        HouseholdBalance cautious = savers(100.0, 4.0);
        Exchange ex5c = exchange();
        step(ex5c, reg5, cautious, bank5, firms5, book5, W, .10, 1);   // the bank pays 10%
        close("with the deposit rate above every yield, nobody buys", ex5c.getSoldToHouseholds(), 0, 1e-12);
        close("...and nobody's savings moved", couple(cautious).savings(), 100.0, 1e-12);

        /*
         * AND WHEN THE MODEL PRICES TWO OF THEM THE SAME. A company valued on
         * its earnings alone returns exactly the required return at fair value, so two
         * such companies tie to the last bit; before TIED_YIELD the sort
         * decided between them on which copy had lost it (DenominationCheck,
         * month 129 on the dealer). A tie goes to the deepest name, and a ulp
         * does not move it.
         */
        Equity regT = withPaid(INDUSTRY, 300, 120, MATERIALS, 100, 40);
        regT.offer(INDUSTRY, 3_000, 0, null, W);            // three thousand shares...
        regT.offer(MATERIALS, 1_000, 0, null, W);           // ...against one
        double[] bookT = new double[N];
        bookT[INDUSTRY] = 1;
        bookT[MATERIALS] = 1;
        Exchange exT = exchange();
        HouseholdBalance keenT = savers(100.0, 4.0);
        step(exT, regT, keenT, dead, new Firms(), bookT, W, 0, 1);
        close("fixture: both are priced to the required return", exT.expectedReturn(INDUSTRY, exT.fair(INDUSTRY)), HURDLE, 1e-12);
        close("fixture: ...on different share counts", exT.expectedReturn(MATERIALS, exT.fair(MATERIALS)), HURDLE, 1e-12);
        String tName = Exchange.CELL + couple(keenT).key();
        assertTrue("tied names: the bid rests on the deepest", exT.bookOf(INDUSTRY).resting(tName, OrderBook.Side.BUY) > 0
                && exT.bookOf(MATERIALS).resting(tName, OrderBook.Side.BUY) == 0);
        Equity regU = withPaid(INDUSTRY, Math.nextUp(300.0), 120, MATERIALS, 100, 40);
        regU.offer(INDUSTRY, 3_000, 0, null, W);
        regU.offer(MATERIALS, 1_000, 0, null, W);
        Exchange exU = exchange();
        HouseholdBalance keenU = savers(100.0, 4.0);
        step(exU, regU, keenU, dead, new Firms(), bookT, W, 0, 1);
        close("earnings moved by one ulp do not move where the money goes",
                exU.bookOf(INDUSTRY).resting(tName, OrderBook.Side.BUY), exT.bookOf(INDUSTRY).resting(tName, OrderBook.Side.BUY), 1e-9);

        /* ================= 6. cell to cell ================= */
        out.println("\n--- 6. a short cell's shares go to a rich cell's resting bid: a transfer inside the households ---");

        HouseholdBalance two = new HouseholdBalance();
        double[][] mix6 = new double[FamilyStructure.values().length][PayTier.values().length];
        mix6[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 100;
        mix6[FamilyStructure.COUPLE.ordinal()][PayTier.SKILLED.ordinal()] = 100;
        double[] pay6 = new double[HouseholdBalance.ROWS];
        pay6[PayTier.UNSKILLED.ordinal()] = 100 * 4.0;
        pay6[PayTier.SKILLED.ordinal()] = 100 * 4.0;
        two.censusOnly((s, t) -> mix6[s.ordinal()][t.ordinal()]);
        for (Household c : two.cells()) if (c.households() > 0) c.disposable = 4;
        Household poor = two.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        Household rich = two.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        poor.savings = 12;                                   // at its cushion: nothing to rebalance at the step
        rich.savings = 1_000; // a bid deep enough at the current card-priced reservation
        // It earns what it pays out, $480 a year on 10,000 shares (4.8%), and is worth $1 a share: the rest of that is money past its cushion (EM1).
        Equity reg6 = withPaid(RETAIL, 40, 40);
        reg6.listIfUnlisted(RETAIL, 10_000, two);            // the founders: fifty shares a household
        Exchange ex6 = exchange();
        double[] book6 = bookOf(RETAIL, 10_000);
        step(ex6, reg6, two, dead, new Firms().worth(reg6, RETAIL, 10_000, W), book6, W, 0, 1);
        String richName = Exchange.CELL + rich.key(), poorName = Exchange.CELL + poor.key();
        double richBid = ex6.bookOf(RETAIL).resting(richName, OrderBook.Side.BUY);
        assertTrue("fixture: the rich cell's bid rests on the book; the short cell has nothing to bid with",
                richBid > 0 && ex6.bookOf(RETAIL).resting(poorName, OrderBook.Side.BUY) == 0);
        close("fixture: ...at the market, fair value", ex6.bestBid(RETAIL), 1.0, 1e-12);
        two.setMarket(ex6, reg6, dead);
        double[] shop6 = new double[HouseholdBalance.ROWS];
        // Cause a pure $2k ordinary shortfall through the month's inputs.
        // No cash and no income leave exactly that gap, without a separate
        // income-scaled emergency bill or a distributed buffer to draw first.
        poor.savings = 0;
        pay6[PayTier.UNSKILLED.ordinal()] = 0;
        shop6[PayTier.UNSKILLED.ordinal()] = 100 * 2.0;
        shop6[PayTier.SKILLED.ordinal()] = 100 * 1.0;
        double richShares = rich.shares(RETAIL), poorShares = poor.shares(RETAIL);
        two.advanceMonth((s, t) -> mix6[s.ordinal()][t.ordinal()], pay6, 0, none, shop6, .25, .05, 1);
        double moved = poorShares - poor.shares(RETAIL);
        out.printf("   the short cell sold %,.3f shares a household; the rich cell's bid took them at $%.4f%n", moved, ex6.price(RETAIL));
        assertTrue("the short cell sold into the rich cell's bid", moved > 0 && ex6.getBetweenHouseholdsTrades(RETAIL) > 0);
        close("...the rich cell holds what it sold", (rich.shares(RETAIL) - richShares) * 100, moved * 100, 1e-9);
        close("...at the rich cell's resting price, the last trade", ex6.price(RETAIL), 1.0, 1e-12);
        close("...sized at its own ask, the price its borrowing rate puts on the dividend",
                moved, 2.0 / (reg6.dividendPerShareAnnual(RETAIL) / poor.rate()), 1e-9);
        close("...the cash between them the transfer counted", ex6.getBetweenHouseholds(RETAIL), moved * 100 * 1.0, 1e-9);
        close("...the short cell raising what it was short", poor.sold(), 2.0, 1e-9);
        close("...and borrowing nothing", poor.debt(), 0, 1e-12);
        close("no pool line moved: nothing sold to or bought from the households by anybody else",
                ex6.getSoldToHouseholds() + ex6.getBoughtFromHouseholds() + ex6.getBuybackToHouseholds()
                        + ex6.getHouseholdsBoughtAbroad() + ex6.getHouseholdsSoldAbroad(), 0, 1e-12);
        close("the register still agrees with the cells", reg6.getDomesticShares(RETAIL), two.sharesHeld(RETAIL), 1e-9);

        /* ================= 6b. the cells rebalance by the bond rule (round 3) ================= */
        out.println("\n--- 6b. a cell over its target sells HOME_SPEED of the excess to a cell under it, which buys OUT_SPEED of the gap ---");

        HouseholdBalance two2 = new HouseholdBalance();
        two2.censusOnly((s, t) -> mix6[s.ordinal()][t.ordinal()]);
        for (Household c : two2.cells()) if (c.households() > 0) c.disposable = 4;
        Household under = two2.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        Household over = two2.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        Equity reg6b = withPaid(RETAIL, 40, 40);             // as above: $480 a year, worth $1 a share
        reg6b.listIfUnlisted(RETAIL, 10_000, two2);          // fifty shares a household in both
        under.savings = 0;                                   // $12k under its cushion: its target is $12k of shares less
        over.savings = 100;                                  // $88k past it: its target is $88k of shares more
        double underShares = under.shares(RETAIL), overShares = over.shares(RETAIL);
        double shortfall = 100 * (HouseholdBalance.SHARE_CUSHION_MONTHS * 4.0 - 0), excessOver = 100 * (100 - HouseholdBalance.SHARE_CUSHION_MONTHS * 4.0);
        assertTrue("fixture: the cell under its cushion holds more than its shortfall in shares", 100 * underShares * 1.0 > shortfall);
        Exchange ex6b = exchange();
        step(ex6b, reg6b, two2, dead, new Firms().worth(reg6b, RETAIL, 10_000, W), book6, W, 0, 1);
        double sold6b = (underShares - under.shares(RETAIL)) * 100;
        out.printf("   the cell under its cushion sold %,.1f shares; the cell past it bought %,.1f and bids for %,.1f more%n",
                sold6b, (over.shares(RETAIL) - overShares) * 100, ex6b.bookOf(RETAIL).resting(Exchange.CELL + over.key(), OrderBook.Side.BUY));
        close("the cell under its cushion offers HOME_SPEED of the shortfall, at the market", sold6b,
                OutwardInvestment.HOME_SPEED * shortfall / 1.0, 1e-9);
        close("...the cell past its cushion takes all of it", (over.shares(RETAIL) - overShares) * 100, sold6b, 1e-9);
        close("...cell to cell, the transfer counted", ex6b.getBetweenHouseholds(RETAIL), sold6b * 1.0, 1e-9);
        close("...at the market: the price is where it was", ex6b.price(RETAIL), 1.0, 1e-12);
        close("...the seller's savings up by what it was paid", under.savings() * 100, sold6b * 1.0, 1e-9);
        close("...and the buyer bids for the rest of OUT_SPEED of its excess",
                ex6b.bookOf(RETAIL).resting(Exchange.CELL + over.key(), OrderBook.Side.BUY) * 1.0,
                OutwardInvestment.OUT_SPEED * excessOver - sold6b * 1.0, 1e-9);
        close("no pool line moved", ex6b.getSoldToHouseholds() + ex6b.getBoughtFromHouseholds() + ex6b.getHouseholdsBoughtAbroad()
                + ex6b.getHouseholdsSoldAbroad(), 0, 1e-12);

        /* ================= 7. the buyback, and the money that stays ================= */
        out.println("\n--- 7. a company over its target buys back what is asked at its limit, and the rest of its money stays in the till ---");

        // Profitable but fading: NORMAL. It earns what makes it worth its $1 a share and no more (EM1: a share is its money at face and its earnings capitalised).
        double[] normal = fading(10_000 * Equity.requiredReturn(W));
        Equity reg7 = withRecord(RETAIL, normal);
        assertTrue("fixture: the company is in a normal year", reg7.getRegime(RETAIL) == Equity.Regime.NORMAL);
        HouseholdBalance owners = savers(20.0, 4.0);
        reg7.listIfUnlisted(RETAIL, 10_000, owners);        // 10,000 to the founders, a hundred each...
        couple(owners).shares[RETAIL] -= 10;
        reg7.moveDesk(RETAIL, 1_000);                        // ...of which the desk holds 1,000
        Exchange ex7 = exchange();
        Bank bank7 = bankWith(1_000_000);
        Firms firms7 = new Firms();
        firms7.assets[RETAIL] = 10_000; firms7.equity[RETAIL] = 10_000;   // all equity: far over target
        firms7.cash[RETAIL] = 5_000; firms7.opex[RETAIL] = 100;           // $600 of cushion
        double[] book7 = bookOf(RETAIL, 10_000);
        double cash7 = bank7.getCash();
        step(ex7, reg7, owners, bank7, firms7, book7, W, DEPOSIT_AT_HURDLE, 1);   // no household buys or sells a share returning the required return
        double ask7 = 1.0 * (1 + Exchange.SPREAD / 2);
        double pace7 = Exchange.BUYBACK_PACE / 12 * 9_000 * 1.0;           // on what was outstanding when it bid
        close("it retires a month of the pace, in shares, at the desk's ask",
                reg7.getBoughtBackThisMonth(RETAIL), pace7 / ask7, 1e-9);
        close("...paid from its till", 5_000 - firms7.cash[RETAIL], pace7, 1e-9);
        close("...to the desk, which was asking", ex7.getBuybackToDesk(RETAIL), pace7, 1e-9);
        close("...into the bank's cash", bank7.getCash() - cash7, pace7, 1e-9);
        close("...and the shares are gone", reg7.getShares(RETAIL), 10_000 - pace7 / ask7, 1e-9);
        close("...and nothing of its bid is left to rest: it spent the month's money",
                ex7.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY), 0, 1e-9);

        // ...AND THE CUSHION COUNTS THE LOAN PAYMENTS (0.7.11, round 2).
        Equity reg7d = withRecord(RETAIL, normal);
        HouseholdBalance owners7d = savers(20.0, 4.0);
        reg7d.listIfUnlisted(RETAIL, 10_000, owners7d);
        Exchange ex7d = exchange();
        Firms firms7d = new Firms();
        firms7d.assets[RETAIL] = 10_000; firms7d.equity[RETAIL] = 10_000;
        firms7d.cash[RETAIL] = 5_000; firms7d.opex[RETAIL] = 100; firms7d.debt[RETAIL] = 750;
        assertTrue("fixture: six months of its costs with the payments are more than its till, without them far less",
                Exchange.BUYBACK_CUSHION_MONTHS * (100 + 750) > 5_000
                        && 5_000 - Exchange.BUYBACK_CUSHION_MONTHS * 100 >= pace7);
        step(ex7d, reg7d, owners7d, bankWith(1_000_000), firms7d, book7, W, DEPOSIT_AT_HURDLE, 1);
        close("a company whose loan payments take its cushion past its till buys nothing back",
                reg7d.getBoughtBackThisMonth(RETAIL), 0, 1e-12);
        close("...bids for nothing either", ex7d.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY), 0, 0);
        close("...and its till is untouched", firms7d.cash[RETAIL], 5_000, 1e-12);

        // The shares dear: they last traded at half again fair value, and
        // what is asked rests there. Round 2 paid the money out as a special
        // dividend here; since round 4 (Jerus: "Keep it in the company") it
        // stays in the till, and the company's bid rests at its limit.
        Equity reg7s = withRecord(RETAIL, normal);
        // EM1: the holders here are under their cushion, so they sell at the market and nothing else. The world held 1,000 of them once and asked the
        // market, but it sells HOME_SPEED of its holding into a bid over value plus BAND (postWorldPrice()) and a cell over its cushion does the same;
        // either would meet the company's bid at its limit.
        HouseholdBalance owners7s = savers(10.0, 4.0);   // $2 under its $12 cushion: it offers HOME_SPEED of the shortfall, at the market
        reg7s.listIfUnlisted(RETAIL, 10_000, owners7s);
        Exchange ex7s = exchange();
        ex7s.bookOf(RETAIL).seedLastPrice(1.5);
        Firms firms7s = new Firms();
        firms7s.assets[RETAIL] = 10_000; firms7s.equity[RETAIL] = 10_000;
        firms7s.cash[RETAIL] = 5_000; firms7s.opex[RETAIL] = 100;
        double shares7s = reg7s.getShares(RETAIL);
        step(ex7s, reg7s, owners7s, dead, firms7s, book7, W, DEPOSIT_AT_HURDLE, 1);
        assertTrue("fixture: the only ask rests past fair value plus the tolerance",
                ex7s.bestAsk(RETAIL) > ex7s.fair(RETAIL) * (1 + Exchange.BUYBACK_TOLERANCE));
        double pace7s = Exchange.BUYBACK_PACE / 12 * reg7s.getOutstanding(RETAIL) * ex7s.fair(RETAIL);
        double limit7s = ex7s.fair(RETAIL) * (1 + Exchange.BUYBACK_TOLERANCE);
        close("so the money stays in the till", firms7s.cash[RETAIL], 5_000, 1e-9);
        close("...and the bid rests at its limit, fair value plus the tolerance",
                ex7s.bestBidOf(RETAIL, Equity.COMPANIES[RETAIL]), limit7s, 1e-12);
        close("...for what the month's money buys there",
                ex7s.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY), pace7s / limit7s, 1e-9);
        close("...no holder is paid a dividend for it", reg7s.getDividendHomeThisMonth(RETAIL) + reg7s.getDividendAbroadThisMonth(RETAIL), 0, 0);
        close("...not one share retired", reg7s.getShares(RETAIL), shares7s, 1e-12);

        // ...AND WHEN NOBODY OFFERS THE SHARES AT ALL: the owners hold none of
        // them through the step, no desk, nothing abroad. Round 3 paid the money
        // out as a special dividend here; since round 4 it stays in the till, the
        // bid rests at its limit, and a seller who comes later in the month is met
        // there. (EM1: it was every share at home with owners content, but an
        // owner past its cushion now sells into a bid over value plus BAND, and
        // the register has no holder that stays; so the cell's shares are put
        // aside for the step and handed back to it, short of money, after it.)
        Equity reg7n = withRecord(RETAIL, normal);
        HouseholdBalance owners7n = savers(20.0, 4.0);
        reg7n.listIfUnlisted(RETAIL, 10_000, owners7n);
        Household short7n = couple(owners7n);
        double held7n = short7n.shares(RETAIL);
        short7n.shares[RETAIL] = 0;
        Exchange ex7n = exchange();
        double[] taxCash7n = {0}; int[] taxCalls7n = {0};
        owners7n.setInvestmentTaxes(new TaxPolicy(), ex7n::price, (line, amount) -> {
            assertTrue("the waterfall credits its actual tax receiver by name", line.equals("Capital gains tax"));
            taxCash7n[0] += amount; taxCalls7n[0]++;
        });
        Firms firms7n = new Firms();
        firms7n.assets[RETAIL] = 10_000; firms7n.equity[RETAIL] = 10_000;
        firms7n.cash[RETAIL] = 5_000; firms7n.opex[RETAIL] = 100;
        double shares7n = reg7n.getShares(RETAIL);
        step(ex7n, reg7n, owners7n, dead, firms7n, book7, W, DEPOSIT_AT_HURDLE, 1);
        double pace7n = Exchange.BUYBACK_PACE / 12 * reg7n.getOutstanding(RETAIL) * ex7n.fair(RETAIL);
        assertTrue("fixture: nobody offers the company's shares at all", Double.isNaN(ex7n.bestAsk(RETAIL)));
        double limit7n = ex7n.fair(RETAIL) * (1 + Exchange.BUYBACK_TOLERANCE);
        close("with nobody offering its shares, the money stays in the till", firms7n.cash[RETAIL], 5_000, 1e-9);
        close("...and the bid rests at its limit", ex7n.bestBidOf(RETAIL, Equity.COMPANIES[RETAIL]), limit7n, 1e-12);
        close("...for what the month's money buys there",
                ex7n.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY), pace7n / limit7n, 1e-9);
        close("...not one share retired yet", reg7n.getShares(RETAIL), shares7n, 1e-12);
        short7n.shares[RETAIL] = held7n;                     // ...the shares come back to the cell, and it is short of money
        double people7n = short7n.households(), need7n = 20;
        assertTrue("fixture: the requested net cash exceeds the entire resting gross bid", need7n * people7n > pace7n);
        assertTrue("fixture: the seller holds enough shares to exhaust the resting bid", held7n * people7n > pace7n / limit7n);
        close("the waiting bid has not yet generated any tax receipt", taxCash7n[0], 0, 0);
        double taxBefore7n = owners7n.getCapitalGainsTax(); long callsBefore7n = owners7n.getGainAssessments();
        double raised7n = ex7n.sellForHousehold(reg7n, dead, owners7n, short7n, 20) * 100;
        assertTrue("fixture: a household short of money sells in the waterfall and the bid meets it", raised7n > 0);
        assertTrue("the filled waterfall really withholds positive capital-gains tax", taxCash7n[0] > 0);
        assertTrue("the single resting bid assesses and transfers its tax once", taxCalls7n[0] == 1 && owners7n.getGainAssessments() - callsBefore7n == 1);
        close("the actual named receipt matches the native tax cash flow", taxCash7n[0], owners7n.getCapitalGainsTax() - taxBefore7n, 1e-12);
        close("net seller cash plus the actual tax receipt exhausts the gross bid", raised7n + taxCash7n[0], pace7n, 1e-9);
        close("a household short of money sells into the resting bid, at the bid's price",
                (held7n - short7n.shares(RETAIL)) * 100 * limit7n, pace7n, 1e-9);
        close("...paid from the company's till", 5_000 - firms7n.cash[RETAIL], pace7n, 1e-9);
        close("...the shares retired", shares7n - reg7n.getShares(RETAIL), pace7n / limit7n, 1e-9);
        close("...counted as a buyback from the households", ex7n.getBuybackToHouseholds(RETAIL), pace7n, 1e-9);
        close("...and the rest of the bid still rests", ex7n.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY),
                0, 1e-9);

        Equity loser = withRecord(RETAIL, months(-10));
        HouseholdBalance owners7l = savers(20.0, 4.0);
        loser.listIfUnlisted(RETAIL, 10_000, owners7l);
        Exchange ex7l = exchange();
        Firms firms7l = new Firms();
        firms7l.assets[RETAIL] = 10_000; firms7l.equity[RETAIL] = 10_000; firms7l.cash[RETAIL] = 5_000;
        step(ex7l, loser, owners7l, bankWith(1_000_000), firms7l, book7, W, DEPOSIT_AT_HURDLE, 1);
        close("a company in a bad year buys nothing back", loser.getBoughtBackThisMonth(RETAIL), 0, 1e-12);
        close("...and bids for nothing", ex7l.bookOf(RETAIL).resting(Equity.COMPANIES[RETAIL], OrderBook.Side.BUY), 0, 0);
        Equity atTarget = withRecord(RETAIL, normal);
        HouseholdBalance owners7t = savers(20.0, 4.0);
        atTarget.listIfUnlisted(RETAIL, 10_000, owners7t);
        Firms firms7t = new Firms();
        firms7t.assets[RETAIL] = 10_000; firms7t.cash[RETAIL] = 5_000;
        firms7t.equity[RETAIL] = atTarget.getTargetEquityShare(RETAIL) * 10_000;   // at target
        Exchange ex7t = exchange();
        step(ex7t, atTarget, owners7t, bankWith(1_000_000), firms7t, book7, W, DEPOSIT_AT_HURDLE, 1);
        close("a company at its target buys nothing back", atTarget.getBoughtBackThisMonth(RETAIL), 0, 1e-12);

        /* ================= 7b. the fund past its cap (RB1) ================= */
        out.println("\n--- 7b. the fund past its cap: the buybacks lift it, a tenth of the excess is asked first, at fair value ---");

        // (a) ONE STEP. Section 7's company, its buyback over target and the desk holding 1,000 and asking over fair value, and the
        // city's fund holding 15% of it on its market book (taken from the owners' cells, as a fixture of a holding): the fund's tenth of
        // the excess is asked at fair value ahead of the world, the buyback and the households, so the buyback meets it before it meets
        // the desk's ask. The sale is read in the register (the fund's market shares before and after, the step's only sale of its) and
        // in the money the fund was paid (TreasuryFund.getMonthSold(), the fund's own count of what its sales brought).
        double heldShare7f = .15;
        Equity reg7f = withRecord(RETAIL, normal);
        HouseholdBalance owners7f = savers(20.0, 4.0);
        reg7f.listIfUnlisted(RETAIL, 10_000, owners7f);
        couple(owners7f).shares[RETAIL] -= 10;
        reg7f.moveDesk(RETAIL, 1_000);
        couple(owners7f).shares[RETAIL] -= heldShare7f * 10_000 / 100;
        reg7f.moveCity(RETAIL, heldShare7f * 10_000);
        TreasuryFund fund7f = new TreasuryFund();
        fund7f.receive(1_500);                               // cash beside its shares: not so overweight that the band sells them too
        Exchange ex7f = exchange();
        ex7f.attachFund(fund7f);
        Firms firms7f = new Firms();
        firms7f.assets[RETAIL] = 10_000; firms7f.equity[RETAIL] = 10_000;
        firms7f.cash[RETAIL] = 5_000; firms7f.opex[RETAIL] = 100;
        double held7f = reg7f.getCityMarketShares(RETAIL), issue7f = reg7f.getShares(RETAIL), outstanding7f = reg7f.getOutstanding(RETAIL);
        double asked7f = TreasuryFund.limitSale(held7f, issue7f);
        assertTrue("fixture: the fund holds 15% of the company, over the limit, so it has an excess to offer",
                Math.abs(held7f / issue7f - heldShare7f) < 1e-12 && held7f / issue7f > TreasuryFund.OWNERSHIP_LIMIT && asked7f > 0);
        step(ex7f, reg7f, owners7f, bankWith(1_000_000), firms7f, book7, W, DEPOSIT_AT_HURDLE, 1);
        double fair7f = ex7f.fair(RETAIL);
        double pace7f = Exchange.BUYBACK_PACE / 12 * outstanding7f * fair7f;   // the month's money, on what was outstanding when it bid
        assertTrue("fixture: the buyback fired, and its money buys at least what the fund asks, at fair value",
                reg7f.getBoughtBackThisMonth(RETAIL) > 0 && pace7f >= asked7f * fair7f);
        close("the fund sold the tenth of its excess over the limit that month, in shares",
                held7f - reg7f.getCityMarketShares(RETAIL), asked7f, 1e-9);
        close("...at fair value: what it was paid", fund7f.getMonthSold(), asked7f * fair7f, 1e-9);
        close("...ahead of the desk's ask: the desk was paid for the rest of the buyback's money alone",
                ex7f.getBuybackToDesk(RETAIL), pace7f - asked7f * fair7f, 1e-9);
        close("...the desk's ask still rests above fair value, by half a spread", ex7f.bestAsk(RETAIL), fair7f * (1 + Exchange.SPREAD / 2), 1e-12);
        assertTrue("...and the fund's share of the company is lower than the 15% it started at",
                reg7f.getCityMarketShares(RETAIL) / reg7f.getShares(RETAIL) < heldShare7f);

        // (b) A RUN. The fund at exactly the limit and the buyback firing every month (the till refilled, the desk restocked from the owners'
        // cells): the buyback retires shares under the fund and lifts it past the limit, and each month it offers a tenth of the excess,
        // which the buyback takes first. If a month retires the fraction b of the shares, the fund's share f goes to
        // (f - s(f - L)) / (1 - b), L the limit and s the tenth, and that settles at L s / (s - b) and no higher; the largest month's b
        // bounds every month's, the map rising with both f and b.
        int months7g = 120;
        double issue7g = 10_000;
        Equity reg7g = withRecord(RETAIL, normal);
        HouseholdBalance owners7g = savers(20.0, 4.0);
        reg7g.listIfUnlisted(RETAIL, (int) issue7g, owners7g);
        couple(owners7g).shares[RETAIL] -= 10;
        reg7g.moveDesk(RETAIL, 1_000);
        couple(owners7g).shares[RETAIL] -= TreasuryFund.OWNERSHIP_LIMIT * issue7g / 100;
        reg7g.moveCity(RETAIL, TreasuryFund.OWNERSHIP_LIMIT * issue7g);
        TreasuryFund fund7g = new TreasuryFund();
        fund7g.receive(1_500);
        Exchange ex7g = exchange();
        ex7g.attachFund(fund7g);
        Firms firms7g = new Firms();
        firms7g.assets[RETAIL] = 10_000; firms7g.equity[RETAIL] = 10_000; firms7g.opex[RETAIL] = 100;
        Bank bank7g = bankWith(1_000_000);
        double start7g = reg7g.getCityMarketShares(RETAIL) / reg7g.getShares(RETAIL);
        assertTrue("fixture: the fund starts at exactly the limit", Math.abs(start7g - TreasuryFund.OWNERSHIP_LIMIT) < 1e-12);
        double top7g = start7g, b7g = 0;
        int fired7g = 0;
        for (int m = 1; m <= months7g; m++) {
            reg7g.startMonth();
            firms7g.cash[RETAIL] = 5_000;
            double short7g = 1_000 - reg7g.getDealerShares(RETAIL);
            if (short7g > 0) {
                couple(owners7g).shares[RETAIL] -= short7g / 100;
                reg7g.moveDesk(RETAIL, short7g);
            }
            double before7g = reg7g.getShares(RETAIL);
            step(ex7g, reg7g, owners7g, bank7g, firms7g, book7, W, DEPOSIT_AT_HURDLE, m);
            double retired7g = reg7g.getBoughtBackThisMonth(RETAIL);
            if (retired7g > 0) fired7g++;
            b7g = Math.max(b7g, retired7g / before7g);
            top7g = Math.max(top7g, reg7g.getCityMarketShares(RETAIL) / reg7g.getShares(RETAIL));
        }
        double fixed7g = TreasuryFund.OWNERSHIP_LIMIT * TreasuryFund.LIMIT_SALE_SHARE / (TreasuryFund.LIMIT_SALE_SHARE - b7g);
        out.printf(java.util.Locale.ROOT, "   the buyback fired in %d of %d months, the most of the shares it retired in one month %.4f%%; the fund's share went from %.4f%% to at most %.4f%% against a fixed point of %.4f%%%n",
                fired7g, months7g, b7g * 100, start7g * 100, top7g * 100, fixed7g * 100);
        assertTrue("fixture: the buyback fired in every month of the run", fired7g == months7g);
        assertTrue("fixture: a month's buyback retires less than the tenth the fund offers, or there is no fixed point",
                b7g > 0 && b7g < TreasuryFund.LIMIT_SALE_SHARE);
        assertTrue("the buybacks lifted the fund's share past the limit", top7g > TreasuryFund.OWNERSHIP_LIMIT * (1 + 1e-9));
        assertTrue("...and never past L x s / (s - b), b the fastest month's buyback of the shares in issue", top7g <= fixed7g + 1e-12);

        theLastTradeUnderFair();

        /* ================= 8. the split ================= */
        out.println("\n--- 8. a share that gets too dear is split, and one too cheap consolidated ---");

        Equity reg8 = equity();
        HouseholdBalance few = savers(20.0, 4.0);
        reg8.listIfUnlisted(INDUSTRY, 10, few);              // ten shares in a hundred households
        double[] book8 = bookOf(INDUSTRY, 5_000);            // $500 a share
        Exchange ex8 = exchange();
        ex8.bookOf(INDUSTRY).seedLastPrice(520);             // last traded at $520
        Bank bank8 = bankWith(100_000);
        double valueBefore = few.sharesHeld(INDUSTRY) * 520;
        Firms splitFirms = new Firms();
        splitFirms.wage = 520 / (1.5 * Exchange.SPLIT_AT);
        double expectedSplit = Math.pow(10, Math.floor(Math.log10(
                520 / (splitFirms.wage * Math.sqrt(Exchange.SPLIT_AT * Exchange.CONSOLIDATE_BELOW)))));
        step(ex8, reg8, few, bank8, splitFirms, book8, W, .10, 1);
        close("a share past the wage dial splits by the derived power of ten", ex8.getSplit(INDUSTRY), expectedSplit, 1e-12);
        close("...the register's count by the factor", reg8.getShares(INDUSTRY), 10 * expectedSplit, 1e-9);
        close("...every household's count by the factor", couple(few).shares(INDUSTRY), .1 * expectedSplit, 1e-9);
        close("...the last trade by its inverse: the price", ex8.price(INDUSTRY), 520 / expectedSplit, 1e-9);
        close("...fair value with it", ex8.fair(INDUSTRY), 500 / expectedSplit, 1e-9);
        close("...and what the households hold is worth what it was", few.sharesHeld(INDUSTRY) * ex8.price(INDUSTRY), valueBefore, 1e-9);
        close("the desk's resting bid moves too: its price by the inverse", ex8.bestBid(INDUSTRY), 500 / expectedSplit * (1 - Exchange.SPREAD / 2), 1e-9);
        close("...its quantity by the factor: still the ten shares' worth it was", ex8.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.BUY), 10 * expectedSplit, 1e-9);
        close("the split factor remembers it", ex8.getSplitFactor(INDUSTRY), expectedSplit, 1e-12);
        close("...so the price per FOUNDING share is what it was: the history has no cliff",
                ex8.pricePerFoundingShare(INDUSTRY), 520.0, 1e-9);

        Equity reg8b = equity();
        HouseholdBalance lots = savers(20.0, 4.0);
        reg8b.listIfUnlisted(INDUSTRY, 1_000_000, lots);     // a million shares
        Exchange ex8b = exchange();
        Firms consolidateFirms = new Firms();
        consolidateFirms.wage = .0001 / (Exchange.CONSOLIDATE_BELOW / 2);
        double expectedConsolidation = Math.pow(10, Math.floor(Math.log10(
                .0001 / (consolidateFirms.wage * Math.sqrt(Exchange.SPLIT_AT * Exchange.CONSOLIDATE_BELOW)))));
        step(ex8b, reg8b, lots, bank8, consolidateFirms, bookOf(INDUSTRY, 100), W, .10, 1);
        close("a share below the wage dial consolidates by the derived power of ten", ex8b.getSplit(INDUSTRY), expectedConsolidation, 1e-15);
        close("...the register shrinks by that factor", reg8b.getShares(INDUSTRY), 1_000_000 * expectedConsolidation, 1e-9);
        close("...the price rises by its inverse", ex8b.price(INDUSTRY), .0001 / expectedConsolidation, 1e-9);
        close("...the households still agreeing with the register", lots.sharesHeld(INDUSTRY), reg8b.getDomesticShares(INDUSTRY), 1e-9);

        wageBand();
        splitOccurrenceControls(ex8);

        /* ================= 9. the save ================= */
        out.println("\n--- 9. the exchange survives a save: the books, their orders, the last trade ---");

        com.google.gson.Gson gson = new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create();
        Exchange back = exchange();
        Exchange.State s1 = gson.fromJson(gson.toJson(ex1.toState()), Exchange.State.class);
        assertTrue("it restores", back.restore(s1));
        close("...the last trade, so the price", back.price(INDUSTRY), ex1.price(INDUSTRY), 1e-12);
        close("...fair value", back.fair(INDUSTRY), ex1.fair(INDUSTRY), 1e-12);
        close("...the desk's resting ask", back.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.SELL),
                ex1.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.SELL), 1e-12);
        close("...and its bid", back.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.BUY),
                ex1.bookOf(INDUSTRY).resting(DESK, OrderBook.Side.BUY), 1e-12);
        Exchange backSplit = exchange();
        backSplit.restore(gson.fromJson(gson.toJson(ex8.toState()), Exchange.State.class));
        close("...and the split factor", backSplit.getSplitFactor(INDUSTRY), expectedSplit, 1e-12);
        assertTrue("...closed until the bank says otherwise", !back.isOpen());
        back.reopen(bank1);
        assertTrue("...open once a bank with capital is put back", back.isOpen());
        back.reopen(dead);
        assertTrue("...and not for a bank without", !back.isOpen());

        String[] keys = Equity.COMPANIES.clone();
        double[] dealer = new double[keys.length * Exchange.SLOTS + 1];
        int at = INDUSTRY * Exchange.SLOTS;
        dealer[at] = 2.5; dealer[at + 1] = 2.4; dealer[at + 2] = 7; dealer[at + 3] = 100;
        Exchange old = exchange();
        assertTrue("the dealer's save, four a company, still restores", old.restore(keys, dealer));
        close("...its last quote the book's last price, so where the market opens", old.price(INDUSTRY), 2.5, 1e-12);
        close("...fair value and the split factor as they were", old.fair(INDUSTRY) + old.getSplitFactor(INDUSTRY), 2.4 + 100, 1e-12);
        assertTrue("...and the demand it carried is no order", old.bookOf(INDUSTRY).bids().isEmpty());
        double[] firstNight = new double[keys.length * Exchange.SLOTS_BEFORE_SPLITS + 1];
        Exchange older = exchange();
        assertTrue("the exchange's first-night save, three a company, still restores", older.restore(keys, firstNight));
        close("...with one share then being one share now", older.getSplitFactor(INDUSTRY), 1, 1e-12);
        assertTrue("an array of the wrong length is refused whole", !exchange().restore(keys, new double[] {1, 2}));

        /* ================= 10. a live city ================= */
        out.println("\n--- 10. and a city with a market in it still adds up, prices at its quotes, and comes back from a save ---");

        Path root = TempDirs.create("exchangecheck");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game city = new Game(files);
        System.setOut(quiet);
        double worstResidual = 0;
        int monthsTraded = 0, quoteMisread = 0, tradedBooks = 0, quoteNotLastTrade = 0;
        double bought = 0, soldBack = 0, boughtBack = 0, between = 0, emigrants = 0;
        double worstMarkGap = 0;
        int excessMonths = 0, deskToCompanyMonths = 0, outsideWageBand = 0;
        SplitAudit splitAudit = new SplitAudit();
        double worstExcessResidual = 0, excessSoldBefore = 0, worstDeskSaleResidual = 0;
        try {
            city.run();
            for (int m = 0; m < 240; m++) {
                city.simulateMonths(1);
                worstResidual = Math.max(worstResidual, Math.abs(city.getLastMoneyAudit().relative()));
                Exchange x = city.getExchange();
                double wage = city.getPopulationManager().getAverageWage();
                for (int c = 0; c < N; c++) {
                    if (wage > 0 && city.getEquity().getShares(c) > 0 && !x.atFloor(c)) {
                        double ratio = x.price(c) / wage;
                        if (ratio > Exchange.SPLIT_AT * (1 + 1e-12)
                                || ratio < Exchange.CONSOLIDATE_BELOW * (1 - 1e-12)) outsideWageBand++;
                    }
                }
                splitAudit.observe(x, city.getLastMoneyAudit().relative());
                // The months the desk's excess over its caps sold (round 4).
                if (x.getLifeExcessSold() > excessSoldBefore + 1e-12) {
                    excessMonths++;
                    worstExcessResidual = Math.max(worstExcessResidual, Math.abs(city.getLastMoneyAudit().residual));
                }
                excessSoldBefore = x.getLifeExcessSold();
                // ...and, since EM1, the months the desk sold to a company's buyback at all: the same money, the desk's shares to the company's till.
                if (x.getBuybackToDesk() > 1e-12) {
                    deskToCompanyMonths++;
                    worstDeskSaleResidual = Math.max(worstDeskSaleResidual, Math.abs(city.getLastMoneyAudit().residual));
                }
                if (x.getVolume() > 0) monthsTraded++;
                bought += x.getSoldToHouseholds();
                soldBack += x.getBoughtFromHouseholds() + x.getBoughtFromAbroad();
                boughtBack += x.getBuybackToHouseholds() + x.getBuybackToDesk() + x.getBuybackAbroad();
                between += x.getBetweenHouseholds();
                emigrants += x.getEmigrantsPaid();
                double mark = x.markToMarket(city.getEquity());
                worstMarkGap = Math.max(worstMarkGap, Math.abs(city.getBank().getSecurities() - mark) / Math.max(1, Math.abs(mark)));
                for (int c = 0; c < N; c++) {
                    if (!x.hasTraded(c)) continue;
                    tradedBooks++;
                    // The quote (EM2), from the book as it stands and not from price(): the middle of a bid and an ask that both rest;
                    // with one side, the last trade held inside it; with neither, the last trade.
                    double bid = x.bestBid(c), ask = x.bestAsk(c), last = x.lastTrade(c);
                    boolean hasBid = !Double.isNaN(bid), hasAsk = !Double.isNaN(ask);
                    double quote = hasBid && hasAsk ? (bid > ask ? last : (bid + ask) / 2)
                            : hasAsk ? Math.min(last, ask) : hasBid ? Math.max(last, bid) : last;
                    if (Math.abs(x.price(c) - quote) > 1e-12 * Math.max(1, quote)) quoteMisread++;
                    if (x.price(c) != last) quoteNotLastTrade++;
                }
            }
        } finally {
            System.setOut(out);
        }
        Exchange x = city.getExchange();
        Equity register = city.getEquity();
        HouseholdBalance people = city.getHouseholdBalance();
        out.printf("   after 20 years: traded in %d months, %,.0f shares in %,d trades; the desk sold households $%,.0fk,"
                + " bought $%,.0fk; companies retired $%,.0fk; cell to cell $%,.0fk;"
                + " leavers paid $%,.0fk; the desk holds $%,.0fk%n",
                monthsTraded, x.getLifetimeVolume(), x.getLifeTrades(), bought, soldBack, boughtBack, between,
                emigrants, city.getBank().getSecurities());
        // FS14: what the played city happened to do is counted, not asserted (the months it traded, split, sold the desk's shares to a
        // buyback, and quoted other than its last trade are its path's: found). Each mechanic is caused above - the book's trades in 1-2c,
        // the desk's sale to a buyback in 7, the split in 8 and its audit in 8c, a quote off the last trade in ShortSellingCheck 1 - and the
        // identities that read them here hold on any path, and stay hard.
        out.printf("   counted: %d months traded, %d month(s) with splits, %d company-months quoted off the last trade of %d traded%n",
                monthsTraded, splitAudit.months, quoteNotLastTrade, tradedBooks);
        assertTrue("...and every month of it is conserved", worstResidual < 1e-9);
        assertTrue("MoneyAudit closes in every month with a split", splitAudit.conserved());
        assertTrue("the dearest and cheapest live quotes stay inside the wage band every month", outsideWageBand == 0);
        out.printf("   wage band: %d months with splits, %d quotes outside, worst split audit %.3g%n",
                splitAudit.months, outsideWageBand, splitAudit.worstRelative);
        out.printf("   the desk's excess over its caps sold in %d month(s), $%,.0fk offered and $%,.0fk sold over the 20 years%n",
                excessMonths, x.getLifeExcessOffered(), x.getLifeExcessSold());
        /*
         * EM1: the excess is asked at fair value, and a company's buyback takes the cheapest ask first, and in
         * the default city no company with a buyback was one the desk was over its cap in
         * was one the desk was over its cap in (197 company-months with an excess, none with a buyback bid),
         * so none of the excess sold in twenty years (50 of 240 months before). What the claim is for is
         * the money the desk's sale to a buyback moves, desk to the company's till, which the desk's ask
         * does as well: the audit through every month it sold to one.
         */
        out.printf("   the desk sold shares to a company's buyback in %d month(s)%n", deskToCompanyMonths);
        assertTrue("...and the audit closed through every month it did", worstDeskSaleResidual < MoneyAudit.CENT && worstExcessResidual < MoneyAudit.CENT);
        assertTrue("...with the bank carrying the desk at the exchange's mark all along", worstMarkGap < 1e-9);
        assertTrue("...and every price read, on a book that has traded, is its quote: the middle, or the last trade held inside the side that stands ("
                + tradedBooks + " company-months)", quoteMisread == 0);
        boolean agree = true, whole = true;
        for (int c = 0; c < N; c++) {
            double reg_ = register.getDomesticShares(c), held_ = people.sharesHeld(c);
            if (Math.abs(reg_ - held_) > 1e-9 * Math.max(1, register.getShares(c))) agree = false;
            if (register.getDealerShares(c) < -1e-9) whole = false;
        }
        assertTrue("...the register and the cells agreeing on every company", agree);
        assertTrue("...and the desk never short of anything", whole);

        assertTrue("the city saves", city.saveGame(1, "exchangecheck").ok);
        Game again = new Game(files);
        System.setOut(quiet);
        again.loadGameSave(1);
        System.setOut(out);
        assertTrue("...and loads", again.getLoadFailure() == null);
        boolean pricesBack = true, booksBack = true, deskBack = true, splitsBack = true, holdersBack = true;
        for (int c = 0; c < N; c++) {
            Exchange y = again.getExchange();
            if (y.getSplitFactor(c) != x.getSplitFactor(c)
                    || y.pricePerFoundingShare(c) != x.pricePerFoundingShare(c)) splitsBack = false;
            if (again.getEquity().getShares(c) != register.getShares(c)
                    || again.getEquity().getCityShares(c) != register.getCityShares(c)
                    || Math.abs(again.getHouseholdBalance().sharesHeld(c) - people.sharesHeld(c))
                       > 1e-9 * Math.max(1, people.sharesHeld(c))) holdersBack = false;
            if (Math.abs(y.price(c) - x.price(c)) > 1e-12 * Math.max(1, x.price(c))
                    || Math.abs(y.fair(c) - x.fair(c)) > 1e-12 * Math.max(1, x.fair(c))) pricesBack = false;
            // ...the last trade too, which the quote no longer says: NaN before the first, on both sides alike.
            if (Double.isNaN(x.lastTrade(c)) != Double.isNaN(y.lastTrade(c))
                    || Math.abs(y.lastTrade(c) - x.lastTrade(c)) > 1e-12 * Math.max(1, x.lastTrade(c))) pricesBack = false;
            if (y.bookOf(c).bids().size() != x.bookOf(c).bids().size() || y.bookOf(c).asks().size() != x.bookOf(c).asks().size()) booksBack = false;
            for (OrderBook.Side side : OrderBook.Side.values()) {
                if (Math.abs(y.bookOf(c).depth(side, side == OrderBook.Side.BUY ? 0 : Double.MAX_VALUE)
                        - x.bookOf(c).depth(side, side == OrderBook.Side.BUY ? 0 : Double.MAX_VALUE)) > 1e-9) booksBack = false;
            }
            if (Math.abs(again.getEquity().getDealerShares(c) - register.getDealerShares(c)) > 1e-9 * Math.max(1, Math.abs(register.getDealerShares(c)))) deskBack = false;
        }
        assertTrue("every quote, last trade and fair value comes back", pricesBack);
        assertTrue("...every book with the orders resting on it", booksBack);
        assertTrue("...and the desk's inventory", deskBack);
        assertTrue("a save across the played splits keeps the factors and founding-share charts", splitsBack);
        assertTrue("...and the register, fund and households keep the same split holdings", holdersBack);
        close("...at the same mark", again.getBank().getSecurities(), city.getBank().getSecurities(), 1e-6 * Math.max(1, Math.abs(city.getBank().getSecurities())));

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
