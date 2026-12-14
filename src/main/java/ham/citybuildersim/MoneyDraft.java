package ham.citybuildersim;

/**
 * A sum of money the player can release - typed, or put there by a preset, a step, a quote, a shortfall or a funding gap - with the
 * money's epoch (Game.moneyEpoch()) of the figures it was worked out from.
 *
 * WHY THIS EXISTS. REV-CUR1 delta 4, 2026-12-14: guarding each money-taking action against a reform missed every place a sum was
 * worked out before the reform and put back after it. A preset chip held down while the month reformed the money wrote its old sum
 * into the draft the reform had just cleared, the next draw took it for today's, and Borrow sent a hundred times the cash meant; a
 * funding bond's quote, struck before, raised the old gap and the order built on it. The epoch now travels with the sum, never with
 * the draw that shows it, and the model refuses a sum from another epoch (Game.current()).
 *
 * A sum worked out in a draw takes that draw's epoch; one read off the model at the moment it is set, or typed into a box on show,
 * today's. Two sums put together keep the older epoch, so a step drawn before a reform poisons the total it is added to.
 */
public record MoneyDraft(double amount, int epoch) {

    /** Nothing: a draft cleared. Nothing is nothing in every money, so its epoch is never asked (Game.current()). */
    public static final MoneyDraft NONE = new MoneyDraft(0, 0);

    /** The same sum's epoch with another amount: a draft cleared or replaced by what its own figures say. */
    public MoneyDraft with(double to) { return new MoneyDraft(to, epoch); }

    /** This plus a step worked out in `stepEpoch`: the older epoch of the two, so a stale part makes the whole stale; nothing has no epoch to give. */
    public MoneyDraft plus(double by, int stepEpoch) {
        return new MoneyDraft(amount + by, amount == 0 ? stepEpoch : by == 0 ? epoch : Math.min(epoch, stepEpoch));
    }

    /** This less a step worked out in `stepEpoch`, never below nothing. */
    public MoneyDraft less(double by, int stepEpoch) {
        MoneyDraft s = plus(-by, stepEpoch);
        return s.amount() > 0 ? s : NONE;
    }

    /** This sum as a press lets it go: the older of its own epoch and the press's (REV-CUR1 delta 5), so a press taken before a reform is refused. */
    public MoneyDraft pressedIn(int press) { return press >= epoch ? this : new MoneyDraft(amount, press); }
}
