package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * The city's home-loan contracts (HO1): one for the loans of a month, a kind (insured or not), a posted rate and an amortization, and what a
 * dollar first lent on it owes and pays now. A cell's position holds, for each, the dollars first lent it still carries
 * (Household.HomePosition); what it owes and pays on them is those dollars times the contract's, so a loan joining a pool changes no
 * other's payment, rate or last month.
 *
 * WHY: a kind's loans were one balance, one average rate and one payment sum, then five-year vintages of them (REV-HO1 1). Either pools
 * loans of two rates and two remaining lives, and the months an average balance takes at an average rate to be repaid by a summed payment
 * are no contract's: a renewal moved what each owed (a balance 0.6% off after a term, a loan repaid thirteen months early). The loans of
 * one month, rate and amortization ARE one obligation; nothing else is merged (the brief's item 12). Each is a level payment over the
 * months it has left, meets the day's rate every TERM_MONTHS (its payment struck again over what is left), and is repaid by its last
 * payment: whole, and not before.
 *
 * A month not paid does not change a contract (it is owed beside it: HomePosition.latePrincipal), so one row says where every cell's loans
 * of it stand: there are at most AMORTIZATION_MONTHS of them to a kind, however many homes or cells there are.
 */
public final class HomeContracts {
    /** One contract, what a dollar first lent on it stands at (Gson-friendly: public fields). */
    public static final class Contract {
        /** Its place among its kind's, rising with the month it was made in; that month; and the amortization it was struck over. */
        public int id, month, amortization;
        /** The payments left to make, and those until the term ends and it meets the day's rate. */
        public int left, term;
        public boolean insured;
        /** The rate it was made at, and its rate in this term. */
        public double posted, rate;
        /** What a dollar first lent still owes, and the level payment a month on it. */
        public double owes, pays;

        /** The interest in the month's payment on a dollar first lent. */
        double interest() { return owes * rate / 12; }
        /** ...and the principal in it: the rest, and all that is owed in the last. */
        double principal() { return left <= 1 ? owes : Math.max(0, Math.min(owes, pays - interest())); }
        Contract copy() {
            Contract c = new Contract();
            c.id = id; c.month = month; c.amortization = amortization; c.left = left; c.term = term; c.insured = insured;
            c.posted = posted; c.rate = rate; c.owes = owes; c.pays = pays;
            return c;
        }
        /** The last payment is what is owed and its month's interest. */
        private void lastIsWhole() { if (left == 1) pays = owes + interest(); }
    }

    /** Each kind's contracts still owing, in order of their ids: uninsured, insured; and the id the first of them has. */
    @SuppressWarnings("unchecked")
    private final List<Contract>[] live = new List[] {new ArrayList<Contract>(), new ArrayList<Contract>()};
    private final int[] first = new int[2];
    /** What a dollar first lent on each of a kind's contracts owes, what that owes times its rate, what it pays, and the principal in it times its rate, in their order: struck by whatever changes a contract (strike()), so a pass over every cell's loans reads arrays (AP11). */
    private final double[][] owes = {new double[0], new double[0]}, weighs = {new double[0], new double[0]}, pays = {new double[0], new double[0]}, repays = {new double[0], new double[0]};

    private void strike(int k) {
        int n = live[k].size();
        if (owes[k].length != n) { owes[k] = new double[n]; weighs[k] = new double[n]; pays[k] = new double[n]; repays[k] = new double[n]; }
        for (int i = 0; i < n; i++) {
            Contract c = live[k].get(i);
            owes[k][i] = c.owes; weighs[k][i] = c.owes * c.rate; pays[k][i] = c.pays; repays[k][i] = c.principal() * c.rate;
        }
    }

    /** What a dollar first lent on the kind's contracts owes, from the first(): read only. */
    double[] owes(boolean insured) { return owes[kind(insured)]; }
    /** ...that times the rate it bears. */
    double[] weighs(boolean insured) { return weighs[kind(insured)]; }
    /** ...the payment on it. */
    double[] pays(boolean insured) { return pays[kind(insured)]; }
    /** ...and the principal in that, times the rate. */
    double[] repays(boolean insured) { return repays[kind(insured)]; }

    private static int kind(boolean insured) { return insured ? 1 : 0; }

    /** A contract free() dropped while it still owed (LP1): its kind, id and month, and what a dollar first lent on it owed then. */
    private record Freed(boolean insured, int id, int month, double owes) { }
    /** The month's contracts free() dropped that still owed, for the packages sold on them (LP1): cleared by the next advance(), never saved (free() and the bank's packages run in one month). */
    private final List<Freed> freed = new ArrayList<>();

    /**
     * What a dollar first lent owed on the contract of a kind, id and month when free() dropped it this month while it still owed (LP1), NaN when
     * it was not freed this month: a contract freed is not a contract repaid, its loans went to the home market's pool (LoanPackage.Book.passThrough()).
     */
    double freedOwes(boolean insured, int id, int month) {
        for (Freed f : freed) if (f.insured == insured && f.id == id && f.month == month) return f.owes;
        return Double.NaN;
    }

    /** The id a new contract of the kind would take: every live one's is below it. */
    public int next(boolean insured) { return first[kind(insured)] + live[kind(insured)].size(); }

    /** The first id of the kind that may still owe: what a position holds below it is repaid. */
    public int first(boolean insured) { return first[kind(insured)]; }

    /** The contract of the kind with an id, null once repaid (or for no contract). */
    public Contract get(boolean insured, int id) {
        int at = id - first[kind(insured)];
        List<Contract> of = live[kind(insured)];
        return at < 0 || at >= of.size() ? null : of.get(at);
    }

    /** The contracts of the kind still owing, oldest first. */
    public List<Contract> of(boolean insured) { return java.util.Collections.unmodifiableList(live[kind(insured)]); }

    /**
     * The contract of the loans made in a month at a posted rate over an amortization, made if it is the first of them: a month's
     * closings of a kind are one. A contract that has had a payment is no new loan's to join.
     */
    public int open(int month, boolean insured, double posted, int amortization) {
        if (!Double.isFinite(posted) || posted < 0 || amortization < 1) throw new IllegalArgumentException("No home loan at " + posted + " over " + amortization);
        List<Contract> of = live[kind(insured)];
        for (int i = of.size() - 1; i >= 0; i--) {
            Contract c = of.get(i);
            if (c.month != month) break;
            if (c.posted == posted && c.amortization == amortization && c.left == amortization) return c.id;
        }
        Contract c = new Contract();
        c.id = next(insured); c.month = month; c.insured = insured; c.posted = c.rate = posted; c.amortization = c.left = amortization;
        c.term = Math.min(HomeLoan.TERM_MONTHS, amortization);
        c.owes = 1;
        c.pays = HomeLoan.payment(1, posted, amortization);
        c.lastIsWhole();
        of.add(c);
        strike(kind(insured));
        return c.id;
    }

    /**
     * A month's payments are made on every contract: each owes its principal less, the last of them nothing, and one whose term has ended
     * meets the day's rate (by kind; none keeps its own), its payment struck again over the months it has left. The repaid are dropped.
     */
    public void advance(ToDoubleFunction<Boolean> rateToday) {
        freed.clear();                                   // LP1: the record of the contracts freed is each month's
        for (int k = 0; k < 2; k++) {
            List<Contract> of = live[k];
            for (Contract c : of) {
                if (c.left <= 0) continue;
                c.owes = Math.max(0, c.owes - c.principal());
                c.left--; c.term--;
                if (c.left == 0) { c.owes = c.pays = 0; continue; }
                if (c.term <= 0) {
                    double now = rateToday == null ? c.rate : rateToday.applyAsDouble(c.insured);
                    if (Double.isFinite(now)) c.rate = Math.max(0, now);
                    c.term = Math.min(HomeLoan.TERM_MONTHS, c.left);
                    c.pays = HomeLoan.payment(c.owes, c.rate, c.left);
                }
                c.lastIsWhole();
            }
            while (!of.isEmpty() && of.get(0).left <= 0) { of.remove(0); first[k]++; }
            if (of.isEmpty()) first[k] = 0;              // nobody owes on one: the ids begin again, as they do on a load of none
            strike(k);
        }
    }

    /** Frees the kind's contracts below an id that nobody owes on (all of them, when nobody carries a loan of the kind): the lowest a position carries. */
    void free(boolean insured, int lowest) {
        int k = kind(insured);
        if (live[k].isEmpty() || first[k] >= lowest) return;
        while (!live[k].isEmpty() && first[k] < lowest) {
            Contract c = live[k].remove(0);
            first[k]++;
            if (c.owes > 0) freed.add(new Freed(insured, c.id, c.month, c.owes));   // LP1: dropped while it owed: its loans are the market's pool's now, not repaid
        }
        if (live[k].isEmpty()) first[k] = 0;
        strike(k);
    }

    /** Every contract still owing, for the save: the uninsured then the insured, each oldest first. */
    public List<Contract> forSave() {
        List<Contract> out = new ArrayList<>();
        for (List<Contract> of : live) for (Contract c : of) out.add(c.copy());
        return out;
    }

    /**
     * Loads the contracts a save held, replacing these; null or none clears them. Checked whole first, and nothing changes if one is
     * refused: the ids of a kind run on without a gap, no figure is negative or not a number, and what is owed has payments left to be
     * paid in (a contract with none is freed by the next month, whatever it owed), and payments left have something to pay.
     */
    public void restore(List<Contract> saved) {
        List<Contract> none = saved == null ? List.of() : saved;
        int[] next = {-1, -1}, from = {0, 0};
        for (Contract c : none) {
            if (c == null) throw new IllegalArgumentException("A home loan contract is missing");
            int k = kind(c.insured);
            if (c.id < 0 || next[k] >= 0 && c.id != next[k]) throw new IllegalArgumentException("Home loan contract " + c.id + " is out of its order");
            if (next[k] < 0) from[k] = c.id;
            next[k] = c.id + 1;
            for (double v : new double[] {c.posted, c.rate, c.owes, c.pays})
                if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException("Home loan contract " + c.id + " has " + v);
            if (c.left < 0 || c.term < 0 || c.amortization < 1 || c.left > c.amortization) throw new IllegalArgumentException("Home loan contract " + c.id + " has " + c.left + " payments left of " + c.amortization);
            if (c.left == 0 ? c.owes > 0 || c.pays > 0 : !(c.owes > 0)) throw new IllegalArgumentException("Home loan contract " + c.id + " owes " + c.owes + " and has " + c.left + " payments left");
        }
        freed.clear();
        for (int k = 0; k < 2; k++) { live[k].clear(); first[k] = from[k]; }
        for (Contract c : none) live[kind(c.insured)].add(c.copy());
        for (int k = 0; k < 2; k++) strike(k);
    }
}
