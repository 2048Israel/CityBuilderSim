package ham.citybuildersim.ui;

import ham.citybuildersim.Bank;
import ham.citybuildersim.CapitalFlows;
import ham.citybuildersim.CentralBank;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.DebtManager;
import ham.citybuildersim.Expectations;
import ham.citybuildersim.ForeignAccounts;
import ham.citybuildersim.PriceIndex;

/**
 * What colour a figure of the two banks is drawn in when it is a danger (UX12): every line here asks the model where
 * its own minimum, floor or target stands (this year's inflation, the header), and none holds a number of its own.
 *
 * <p>WHY. UX1's audit 4, worst problem 5, on the big city: the central bank's equity of minus 214% of its assets was a
 * grey ratio at the foot of a list, inflation three points under its target was white, a leverage ratio under its
 * minimum was white beside its gauge, a profit was green beside a return of minus 405%, trust a point over its floor was
 * white, and money from abroad of 1% of the bank's funding was an amber card. A colour here means what the model means
 * by it: red is past a line the model itself acts on, amber is over the line and short of it, and the head's white is
 * neither. One figure is the header's too, this year's inflation, and has the header's colour.
 */
public final class Danger {

    private Danger() { }

    /** A figure in no danger. */
    public static final String NONE = Palette.TEXT_HEAD;

    /** The central bank's equity: red below nothing, which is every dollar it has made against assets worth less (CentralBank.equity()). */
    public static String equity(CentralBank cb) { return cb.equity() < 0 ? Palette.BAD : NONE; }

    /** A profit or a loss of the central bank's: red for a loss, and never green - what it earns is the treasury's. */
    public static String centralProfit(double profit) { return profit < 0 ? Palette.BAD : NONE; }

    /**
     * Inflation over the year against its target, in the header's own colour (UserInterface.inflationColour(): Jerus's 3 and 5 points and the
     * alarm on falling prices), since the header shows the same figure on every page. Plain before a year of prices (PriceIndex.hasRate()).
     */
    public static String inflation(PriceIndex prices, double target) {
        return prices.hasRate() ? UserInterface.inflationColour(prices.inflation(), target) : NONE;
    }

    /**
     * The inflation smoothed over a year that trust is judged on (Expectations.missFrom()), by the lines it is judged by: amber past
     * Expectations.TOLERANCE, where it stops counting as on target, and red past MISS_SCALE more, where a miss costs trust at its full
     * speed. Plain before the basket is fixed (PriceIndex.isBased()).
     */
    public static String smoothed(Expectations e, PriceIndex prices, double target) {
        return prices.isBased() ? off(Math.abs(e.missFrom(target))) : NONE;
    }

    /** ...the same two lines for any miss, a fraction a year. */
    public static String off(double miss) {
        return miss > Expectations.TOLERANCE + Expectations.MISS_SCALE ? Palette.BAD : miss > Expectations.TOLERANCE ? Palette.WARN : NONE;
    }

    /** Trust in the central bank: amber under CityNeeds.TRUST_RED, from which people expect what prices did rather than what the bank says - so near its floor too, Expectations.KMIN being under it. */
    public static String trust(Expectations e) { return e.getCredibility() < CityNeeds.TRUST_RED ? Palette.WARN : NONE; }

    /** The treasury's advances: red at their ceiling (CentralBank.ceilingBound()), where the next is refused. */
    public static String advances(CentralBank cb) { return cb.ceilingBound() ? Palette.BAD : NONE; }

    /** The gap between the rule and the dial that the dial's end leaves: amber when the rule asks for a rate past an end (DebtManager.MIN_POLICY_RATE, MAX_POLICY_RATE). */
    public static boolean pastTheDial(double ruleRate) { return ruleRate < DebtManager.MIN_POLICY_RATE || ruleRate > DebtManager.MAX_POLICY_RATE; }

    /** A ratio of the commercial bank's against the model's own minimum and target for it: red under the one, amber under the other. */
    public static String ratio(double ratio, double minimum, double target) {
        return ratio < minimum ? Palette.BAD : ratio < target ? Palette.WARN : NONE;
    }

    /** The bank's equity over its weighted book, against capitalMinimum() and capitalTarget(). */
    public static String capital(Bank bank) {
        return bank.getBranches() <= 0 ? NONE : ratio(bank.capitalRatio(), bank.capitalMinimum(), bank.capitalTarget());
    }

    /** The bank's equity over everything it holds, against leverageMinimum() and leverageTarget(). */
    public static String leverage(Bank bank) {
        return bank.getBranches() <= 0 ? NONE : ratio(bank.leverageRatio(), bank.leverageMinimum(), bank.leverageTarget());
    }

    /** A profit of the commercial bank's: red for a loss; green only where the bank is paying or returning (Bank.payoutStance()), so never beside a capital it is rebuilding, is under its minimum for, or has lost. */
    public static String profit(Bank bank, double profit) {
        if (profit < 0) return Palette.BAD;
        if (!(profit > 0)) return NONE;
        return switch (bank.payoutStance()) {
            case PAYING, RETURNING -> Palette.GOOD;
            default -> NONE;
        };
    }

    /**
     * The money from abroad in the bank's funding: red while it is leaving (CapitalFlows.isStopped()) or the vault holds less against it than
     * CapitalFlows.PANIC_BACKING, the two things the alert is raised for (Alerts.Kind.MONEY_LEAVING) and the line Trade's gauge is red under.
     */
    public static String foreignFunding(CapitalFlows hot, ForeignAccounts fx) {
        boolean thin = hot.getStock() > 0 && fx.getReserves() < hot.getStock() * CapitalFlows.PANIC_BACKING;
        return hot.isStopped() || thin ? Palette.BAD : NONE;
    }
}
