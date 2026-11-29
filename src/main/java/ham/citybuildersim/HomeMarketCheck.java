package ham.citybuildersim;

import ham.citybuildersim.HomeLoan.Buyer;
import ham.citybuildersim.HomeLoan.Carry;
import ham.citybuildersim.HomeLoan.Offer;
import ham.citybuildersim.HomeLoan.Region;
import ham.citybuildersim.HomeLoan.Request;
import ham.citybuildersim.HomeLoan.Tier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * Owning a home: the underwriting of a household mortgage, and the sharing of a
 * market's homes among the households that can afford more than one (HO1).
 *
 * WHY: the old design priced one home per capacity and let each offer's own cap
 * count its buyers independently, so two offers could each find "one qualified
 * buyer" in the same wealthy tail and sell two homes to the same household. A
 * rule that is only right when the cap is looked at one offer at a time hides
 * that, so every threshold here is caused from BOTH sides (just under fails,
 * just over passes) and every expected value comes from HomeLoan's own
 * constants and functions, never a retyped number.
 *
 * WHAT THIS HAS TO PROVE (the first seven are this slice; the rest are named
 * here so that later slices add them to this file and not to a new one):
 *
 *   1. THE THRESHOLDS FROM BOTH SIDES: the annuity, the minimum down payment,
 *      the insured line, each premium band's edge, the amortization surcharge,
 *      GDS, TDS and the stress rate (the two points bind where the contract
 *      rate would pass).
 *   2. FULL-FEE CASH FAILURE DESPITE A HALF-FEE CREDIT PASS: GDS and TDS count
 *      half a condominium fee, the cash test all of it, and a house's heat
 *      counts in GDS while an apartment's does not, so nothing is counted twice.
 *   3. THE FINANCED PREMIUM: the loan is the base and its premium, and both
 *      payments are struck on that loan; the premium is never paid in cash.
 *   4. THE SHARED WEALTHY TAIL: when one household is the only one who can
 *      afford either of two homes, they sell ONE home, not two.
 *   5. SPLIT AND MERGE: a cell cut in two sells what the cell sells; regions
 *      with identical tiers merge, and identical offers share their buyers.
 *   6. 1000x SCALING: a thousand times the households and the homes is a
 *      thousand times the sales and no more records.
 *   7. NO LOOP-ORDER BIAS: the shares among askers do not depend on the order.
 *   (later) tenant purchase and refusal; no vacancy; partial and last real
 *   estate sale; common cash, arrears and zero owners; insufficient bank and
 *   seller funding; insured versus uninsured loss; no own-exit reacquisition;
 *   physical conservation; ageing, death and departure; live versus reload.
 *
 * Every fixture CAUSES its condition: a buyer is built so that its gross, take
 * home or savings sits a millionth under or over the line.
 */
public class HomeMarketCheck {

    static int fails = 0;
    static int checks = 0;

    /** A millionth: how far under or over a line a fixture puts itself. */
    static final double EPS = 1e-6;
    /** The contract rate of the fixtures. */
    static final double RATE = .05;
    static final int AM = HomeLoan.AMORTIZATION_MONTHS;
    static final int TOP = HomeLoan.DOWN_TIERS.length - 1;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-84s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = actual == expected
                || Math.abs(actual - expected) <= tol * Math.max(Math.abs(actual), Math.abs(expected));
        checks++;
        if (!ok) fails++;
        System.out.printf("%-84s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    static boolean refused(double down) {
        try {
            HomeLoan.premiumRate(down, AM);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /** A cell's mean household with the savings mean the fixture chooses. */
    static Buyer buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean) {
        return new Buyer(gross, takeHome, essentials, otherDebt, savingsMean,
                CellSpread.SAVINGS_SIGMA, HomeLoan.INCOME_SIGMA);
    }

    /** A cell whose income tests, not its savings, decide (savings are far beyond any price). */
    static Buyer rich(double gross, double takeHome, double essentials, double otherDebt) {
        return buyer(gross, takeHome, essentials, otherDebt, 1e12);
    }

    static final Buyer CELL = buyer(12_000, 8_500, 2_000, 300, 100_000);

    static double total(List<Region> rs) {
        double s = 0;
        for (Region r : rs) s += r.mass;
        return s;
    }

    /** The share of the cell that can afford offer k, summed over the regions that hold it. */
    static double marginal(List<Region> rs, int k) {
        double s = 0;
        for (Region r : rs) if (r.tier[k] >= 0) s += r.mass;
        return s;
    }

    /* The staircase closed forms below are the harness's own: they cut the cell by tiers pair by pair
       and never by the bands regions() cuts, so the two agree only if the partition is right. */

    static double savingsShare(Buyer b, double lo, double hi) {
        if (hi == Double.POSITIVE_INFINITY) return CellSpread.above(lo, b.savingsMean(), b.savingsSigma());
        return CellSpread.below(hi, b.savingsMean(), b.savingsSigma())
                - CellSpread.below(lo, b.savingsMean(), b.savingsSigma());
    }

    static double incomeShareAbove(Buyer b, double u) {
        return CellSpread.above(u, 1, b.incomeSigma());
    }

    static double nextSavings(Tier[] t, int i) {
        return i + 1 < t.length ? t[i + 1].savings() : Double.POSITIVE_INFINITY;
    }

    /** P(offer affordable): per tier, the savings band it owns times the incomes at or above its threshold. */
    static double single(Buyer b, Tier[] t) {
        double p = 0;
        for (int j = 0; j < t.length; j++) {
            p += savingsShare(b, t[j].savings(), nextSavings(t, j)) * incomeShareAbove(b, t[j].income());
        }
        return p;
    }

    /** P(both offers affordable): per pair of tiers, the savings where both tiers hold times the incomes both need. */
    static double both(Buyer b, Tier[] a, Tier[] c) {
        double p = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < c.length; j++) {
                double lo = Math.max(a[i].savings(), c[j].savings());
                double hi = Math.min(nextSavings(a, i), nextSavings(c, j));
                if (hi > lo) p += savingsShare(b, lo, hi) * incomeShareAbove(b, Math.max(a[i].income(), c[j].income()));
            }
        }
        return p;
    }

    /** One request per region: its households, asking every offer its tier reaches, lowest index first. */
    static List<Request> requestsOf(List<Region> rs, double households) {
        List<Request> reqs = new ArrayList<>();
        for (Region r : rs) {
            int n = 0;
            for (int t : r.tier) if (t >= 0) n++;
            int[] choices = new int[n];
            int c = 0;
            for (int k = 0; k < r.tier.length; k++) if (r.tier[k] >= 0) choices[c++] = k;
            reqs.add(new Request(r.mass * households, choices));
        }
        return reqs;
    }

    static double[] listingTotals(double[][] got, int listings) {
        double[] t = new double[listings];
        for (double[] row : got) for (int l = 0; l < listings; l++) t[l] += row[l];
        return t;
    }

    static double sum(double[] a) {
        double s = 0;
        for (double x : a) s += x;
        return s;
    }

    public static void main(String[] args) {

        /* ============== 1. the annuity ============== */
        section("1. payment(): the annuity, and its edges");
        double balance = 400_000;
        double pay = HomeLoan.payment(balance, RATE, AM);
        double monthly = RATE / 12;
        double pv = 0;
        double owed = balance;
        for (int k = 1; k <= AM; k++) {
            pv += pay / Math.pow(1 + monthly, k);
            owed = owed * (1 + monthly) - pay;
        }
        close("the balance is the present value of its payments at the monthly rate", pv, balance, 1e-9);
        check("...and paying them leaves nothing owed", Math.abs(owed) < 1e-6);
        check("a payment is more than the interest alone", pay > balance * monthly);
        check("a higher rate costs more a month", HomeLoan.payment(balance, RATE + .01, AM) > pay);
        check("a longer amortization costs less a month", HomeLoan.payment(balance, RATE, AM + 12) < pay);
        close("a zero rate spreads the balance evenly", HomeLoan.payment(balance, 0, AM), balance / AM, 1e-12);
        close("...and so does a negative rate", HomeLoan.payment(balance, -.01, AM), balance / AM, 1e-12);
        close("one month repays the balance and a month's interest",
                HomeLoan.payment(balance, RATE, 1), balance * (1 + monthly), 1e-12);
        close("...less than one month the same", HomeLoan.payment(balance, RATE, .5), balance * (1 + monthly), 1e-12);
        close("...at a zero rate the balance alone", HomeLoan.payment(balance, 0, 1), balance, 1e-12);
        close("just past one month is continuous with it",
                HomeLoan.payment(balance, RATE, 1 + EPS), HomeLoan.payment(balance, RATE, 1), 1e-4);
        check("nothing owed costs nothing", HomeLoan.payment(0, RATE, AM) == 0);
        check("...and a negative balance costs nothing", HomeLoan.payment(-5, RATE, AM) == 0);

        /* ============== 2. the down payment and the insurance ============== */
        section("2. the down payment and the insurance");
        int last = HomeLoan.PREMIUM_LTV.length - 1;
        boolean ascending = true;
        for (int i = 1; i < HomeLoan.DOWN_TIERS.length; i++) {
            ascending &= HomeLoan.DOWN_TIERS[i] > HomeLoan.DOWN_TIERS[i - 1];
        }
        check("the steps run from the minimum to the insured line, rising",
                ascending && HomeLoan.DOWN_TIERS[0] == HomeLoan.MIN_DOWN && HomeLoan.DOWN_TIERS[TOP] == HomeLoan.INSURED_BELOW);
        check("a down payment just under MIN_DOWN is refused", refused(HomeLoan.MIN_DOWN - EPS));
        check("...and MIN_DOWN itself is accepted", !refused(HomeLoan.MIN_DOWN));
        check("...and a tier built under it is refused too", tierRefused(HomeLoan.MIN_DOWN - EPS));
        check("a down payment just under INSURED_BELOW is insured", HomeLoan.insured(HomeLoan.INSURED_BELOW - EPS));
        check("...INSURED_BELOW itself is not", !HomeLoan.insured(HomeLoan.INSURED_BELOW));
        check("...and over it is not", !HomeLoan.insured(HomeLoan.INSURED_BELOW + EPS));
        check("the share 1 - .8 counts as the line it means", !HomeLoan.insured(1 - HomeLoan.PREMIUM_LTV[2]));
        double sur = HomeLoan.AMORTIZATION_SURCHARGE;
        check("every HO1 loan is past the surcharge line", AM > HomeLoan.SURCHARGE_PAST_MONTHS);
        close("the amortization at the surcharge line carries none",
                HomeLoan.premiumRate(HomeLoan.MIN_DOWN, HomeLoan.SURCHARGE_PAST_MONTHS), HomeLoan.PREMIUM_RATE[last], 1e-12);
        close("...a month past it carries the surcharge",
                HomeLoan.premiumRate(HomeLoan.MIN_DOWN, HomeLoan.SURCHARGE_PAST_MONTHS + 1),
                HomeLoan.PREMIUM_RATE[last] + sur, 1e-12);
        close("...and the HO1 amortization too", HomeLoan.premiumRate(HomeLoan.MIN_DOWN, AM),
                HomeLoan.PREMIUM_RATE[last] + sur, 1e-12);
        check("an uninsured loan carries no surcharge either",
                HomeLoan.premiumRate(HomeLoan.INSURED_BELOW, HomeLoan.SURCHARGE_PAST_MONTHS + 1) == 0);
        check("...nor a bigger down payment", HomeLoan.premiumRate(.5, AM) == 0);
        boolean nonIncreasing = true;
        for (int i = 1; i < HomeLoan.DOWN_TIERS.length; i++) {
            nonIncreasing &= HomeLoan.premiumRate(HomeLoan.DOWN_TIERS[i], AM) <= HomeLoan.premiumRate(HomeLoan.DOWN_TIERS[i - 1], AM);
        }
        check("a bigger down payment never costs a bigger premium", nonIncreasing);
        for (int i = 0; i <= last; i++) {
            double ltv = HomeLoan.PREMIUM_LTV[i];
            double atEdge = 1 - ltv;
            double expectAt = HomeLoan.insured(atEdge) ? HomeLoan.PREMIUM_RATE[i] + sur : 0;
            close("loan-to-value at the " + ltv + " edge takes that band (none when uninsured)",
                    HomeLoan.premiumRate(atEdge, AM), expectAt, 1e-12);
            double past = 1 - (ltv + EPS);
            if (i == last) {
                check("...and just past the top band is under MIN_DOWN, refused", refused(past));
            } else {
                double expectPast = HomeLoan.insured(past) ? HomeLoan.PREMIUM_RATE[i + 1] + sur : 0;
                close("...and just past " + ltv + " takes the next band (none when uninsured)",
                        HomeLoan.premiumRate(past, AM), expectPast, 1e-12);
            }
        }

        /* ============== 3. GDS, TDS and the stress test ============== */
        section("3. GDS, TDS and the stress test");
        Offer house = new Offer(500_000, new Carry(350, 0, 200, 180, 0));
        Carry hc = house.carry();
        double top = HomeLoan.DOWN_TIERS[TOP];
        Tier ref = HomeLoan.tier(buyer(1, 1, 0, 0, 1), house, RATE, top);
        check("the stress payment is above the contract payment", ref.stressPayment() > ref.contractPayment());
        close("the stress rate is the contract rate and STRESS_ADD, with no floor",
                ref.stressPayment(), HomeLoan.payment(ref.loan(), RATE + HomeLoan.STRESS_ADD, AM), 1e-12);
        Tier lowRate = HomeLoan.tier(buyer(1, 1, 0, 0, 1), house, 0, top);
        close("...even from a zero contract rate", lowRate.stressPayment(),
                HomeLoan.payment(lowRate.loan(), HomeLoan.STRESS_ADD, AM), 1e-12);
        double gdsNeed = ref.stressPayment() + hc.tax() + hc.heat() + HomeLoan.FEE_IN_GDS * hc.fee();
        double grossAtGds = gdsNeed / HomeLoan.GDS;
        for (int side = 0; side < 2; side++) {
            boolean over = side == 0;
            double gross = grossAtGds * (over ? 1 + EPS : 1 - EPS);
            Tier t = HomeLoan.tier(buyer(gross, gross, 500, 0, 1), house, RATE, top);
            double ratioStress = gdsNeed / gross;
            double ratioContract = (t.contractPayment() + hc.tax() + hc.heat() + HomeLoan.FEE_IN_GDS * hc.fee()) / gross;
            String who = over ? "a gross just over the GDS line" : "a gross just under the GDS line";
            check(who + (over ? " meets GDS at the stress rate" : " fails GDS at the stress rate"),
                    over ? ratioStress <= HomeLoan.GDS : ratioStress > HomeLoan.GDS);
            check("...the tier's GDS multiple says the same", over ? t.gdsIncome() <= 1 : t.gdsIncome() > 1);
            check("...GDS binds (TDS has no other debt, cash has room)",
                    t.income() == t.gdsIncome() && t.tdsIncome() < t.gdsIncome() && t.cashIncome() < t.gdsIncome());
            check("...so the household " + (over ? "is eligible" : "is not"), over ? t.income() <= 1 : t.income() > 1);
            if (!over) check("...though the contract rate alone would have passed: the two points bind",
                    ratioContract <= HomeLoan.GDS);
        }
        double debt = ref.stressPayment();
        double tdsNeed = gdsNeed + debt;
        double grossAtTds = tdsNeed / HomeLoan.TDS;
        for (int side = 0; side < 2; side++) {
            boolean over = side == 0;
            double gross = grossAtTds * (over ? 1 + EPS : 1 - EPS);
            Tier t = HomeLoan.tier(buyer(gross, gross, 500, debt, 1), house, RATE, top);
            double ratioTds = tdsNeed / gross;
            String who = over ? "a gross just over the TDS line" : "a gross just under the TDS line";
            check(who + (over ? " meets TDS with its other debt" : " fails TDS with its other debt"),
                    over ? ratioTds <= HomeLoan.TDS : ratioTds > HomeLoan.TDS);
            check("...the tier's TDS multiple says the same", over ? t.tdsIncome() <= 1 : t.tdsIncome() > 1);
            check("...while GDS passes either way", gdsNeed / gross <= HomeLoan.GDS && t.gdsIncome() < 1);
            check("...TDS binds", t.income() == t.tdsIncome() && t.tdsIncome() > t.gdsIncome());
            check("...so the household " + (over ? "is eligible" : "is not"), over ? t.income() <= 1 : t.income() > 1);
        }
        Tier noDebt = HomeLoan.tier(buyer(grossAtTds * (1 - EPS), grossAtTds, 500, 0, 1), house, RATE, top);
        check("the same gross with no other debt passes TDS, so the debt did it", noDebt.tdsIncome() < 1);

        /* ============== 4. the cash test counts the whole fee ============== */
        section("4. full-fee cash failure despite a half-fee credit pass");
        Offer condo = new Offer(300_000, new Carry(250, 1_100, 120, 0, 0));
        Carry cc = condo.carry();
        Tier cref = HomeLoan.tier(buyer(1, 1, 0, 0, 1), condo, RATE, top);
        double essentials = 1_500;
        double condoGross = (cref.stressPayment() + cc.tax() + HomeLoan.FEE_IN_GDS * cc.fee()) / HomeLoan.GDS * (1 + EPS);
        double cashNeed = essentials + cref.contractPayment() + cc.tax() + cc.fee() + cc.ownerCost();
        double halfNeed = cashNeed - (1 - HomeLoan.FEE_IN_GDS) * cc.fee();
        for (int side = 0; side < 2; side++) {
            boolean over = side == 0;
            double takeHome = cashNeed * (over ? 1 + EPS : 1 - EPS);
            Tier t = HomeLoan.tier(buyer(condoGross, takeHome, essentials, 0, 1), condo, RATE, top);
            check(over ? "take-home just over the full-fee cost passes the cash test"
                    : "take-home just under the full-fee cost fails the cash test",
                    over ? t.cashIncome() <= 1 : t.cashIncome() > 1);
            check("...while GDS and TDS pass on the half fee", t.gdsIncome() <= 1 && t.tdsIncome() <= 1);
            if (!over) {
                check("...and half the fee in the cash test would have passed", halfNeed / takeHome <= 1);
                check("...so the cash test binds and the household is not eligible",
                        t.income() == t.cashIncome() && t.income() > 1);
            } else {
                check("...so the household is eligible", t.income() <= 1);
            }
        }
        Offer withParking = new Offer(condo.price(), new Carry(cc.tax(), cc.fee(), cc.ownerCost(), cc.heat(), 150));
        Buyer fits = buyer(condoGross, cashNeed * (1 + EPS), essentials, 0, 1);
        Tier without = HomeLoan.tier(fits, condo, RATE, top);
        Tier with = HomeLoan.tier(fits, withParking, RATE, top);
        check("a buyer who fits the condo is over the line once it adds parking", without.income() <= 1 && with.cashIncome() > 1);
        close("...parking is in the cash test, over take-home", with.cashIncome() - without.cashIncome(),
                withParking.carry().parking() / fits.takeHome(), 1e-9);
        check("...and in neither GDS nor TDS", with.gdsIncome() == without.gdsIncome() && with.tdsIncome() == without.tdsIncome());
        /* a house counts its heat in GDS; an apartment's heat is inside its fee and counts as 0 */
        Offer cold = new Offer(house.price(), new Carry(hc.tax(), hc.fee(), hc.ownerCost(), 0, 0));
        Buyer any = buyer(9_000, 7_000, 1_500, 400, 1);
        Tier warm = HomeLoan.tier(any, house, RATE, top);
        Tier unheated = HomeLoan.tier(any, cold, RATE, top);
        close("a house's heat is in GDS, over the GDS income", warm.gdsIncome() - unheated.gdsIncome(),
                hc.heat() / (HomeLoan.GDS * any.gross()), 1e-9);
        close("...and in TDS", warm.tdsIncome() - unheated.tdsIncome(), hc.heat() / (HomeLoan.TDS * any.gross()), 1e-9);
        check("...and not in the cash test, where it is already in the essentials", warm.cashIncome() == unheated.cashIncome());
        double heatInFee = hc.heat();
        Offer flat = new Offer(house.price(), new Carry(hc.tax(), heatInFee, hc.ownerCost(), 0, 0));
        Tier flatTier = HomeLoan.tier(any, flat, RATE, top);
        close("an apartment counts its fee at FEE_IN_GDS in GDS, and no heat besides", flatTier.gdsIncome(),
                (flatTier.stressPayment() + hc.tax() + HomeLoan.FEE_IN_GDS * heatInFee) / (HomeLoan.GDS * any.gross()), 1e-12);
        check("...so the fee with its heat inside weighs less in GDS than the house's separate heat",
                flatTier.gdsIncome() < warm.gdsIncome());
        close("...and all of the fee in the cash test", (flatTier.cashIncome() - unheated.cashIncome()) * any.takeHome(),
                heatInFee, 1e-9);

        /* ============== 5. the financed premium ============== */
        section("5. the financed premium");
        Offer plain = new Offer(450_000, new Carry(280, 0, 120, 160, 0));
        Buyer mean = buyer(10_000, 7_500, 1_800, 200, 1);
        for (int j = 0; j < HomeLoan.DOWN_TIERS.length; j++) {
            double down = HomeLoan.DOWN_TIERS[j];
            Tier t = HomeLoan.tier(mean, plain, RATE, down);
            double base = plain.price() * (1 - down);
            double rate = HomeLoan.premiumRate(down, AM);
            String at = "at " + down + " down: ";
            close(at + "the premium is its rate on the base loan", t.premium(), rate * base, 1e-12);
            close(at + "the loan is the base and the premium", t.loan(), base + t.premium(), 1e-12);
            close(at + "the contract payment is struck on the loan with the premium", t.contractPayment(),
                    HomeLoan.payment(base + t.premium(), RATE, AM), 1e-12);
            close(at + "the stress payment too", t.stressPayment(),
                    HomeLoan.payment(base + t.premium(), RATE + HomeLoan.STRESS_ADD, AM), 1e-12);
            close(at + "the savings needed are the down payment and the closing tax, not the premium", t.savings(),
                    (down + HomeLoan.CLOSING_TAX) * plain.price(), 1e-12);
            check(at + "insured exactly when the premium is charged", t.insured() == (t.premium() > 0));
        }
        Tier minimum = HomeLoan.tier(mean, plain, RATE, HomeLoan.MIN_DOWN);
        Tier twenty = HomeLoan.tier(mean, plain, RATE, HomeLoan.INSURED_BELOW);
        check("an uninsured tier has no premium and borrows the base", twenty.premium() == 0 && !twenty.insured()
                && twenty.loan() == plain.price() * (1 - HomeLoan.INSURED_BELOW));
        check("an insured tier borrows more than the base", minimum.insured() && minimum.loan() > plain.price() * (1 - HomeLoan.MIN_DOWN));
        close("the minimum down pays the top band and the surcharge", minimum.premium() / (plain.price() * (1 - HomeLoan.MIN_DOWN)),
                HomeLoan.PREMIUM_RATE[last] + sur, 1e-12);
        check("the payment on the premium loan is above that on the base alone",
                minimum.contractPayment() > HomeLoan.payment(plain.price() * (1 - HomeLoan.MIN_DOWN), RATE, AM));
        Tier broke = HomeLoan.tier(buyer(0, 0, 100, 0, 1), plain, RATE, top);
        check("a cell with no gross and no take-home can afford nothing",
                broke.gdsIncome() == Double.POSITIVE_INFINITY && broke.tdsIncome() == Double.POSITIVE_INFINITY
                        && broke.cashIncome() == Double.POSITIVE_INFINITY && broke.income() == Double.POSITIVE_INFINITY);

        /* ============== 6. the regions of a cell ============== */
        section("6a. regions: disjoint, with the exact masses of the union");
        Offer a = new Offer(600_000, new Carry(300, 0, 100, 150, 0));   // dear: much savings, little income
        Offer b = new Offer(300_000, new Carry(250, 4_000, 150, 0, 0)); // cheap but a heavy fee: little savings, much income
        Tier[] ta = HomeLoan.tiers(CELL, a, RATE);
        Tier[] tb = HomeLoan.tiers(CELL, b, RATE);
        check("the fixture crosses: A needs more savings and less income than B",
                ta[TOP].savings() > tb[TOP].savings() && ta[TOP].income() < tb[TOP].income());
        List<Region> two = HomeLoan.regions(CELL, List.of(a, b), RATE);
        double pa = single(CELL, ta);
        double pb = single(CELL, tb);
        double pab = both(CELL, ta, tb);
        close("the regions holding A are the share that can afford A", marginal(two, 0), pa, 1e-9);
        close("...and those holding B the share that can afford B", marginal(two, 1), pb, 1e-9);
        check("some households can afford both", pab > 0);
        close("the regions sum to the union: P(A) + P(B) - P(A and B)", total(two), pa + pb - pab, 1e-9);
        check("...which is strictly less than the independent caps' sum", total(two) < pa + pb && marginal(two, 0) + marginal(two, 1) > total(two));
        check("...and at least the larger of the two", total(two) >= Math.max(pa, pb));
        check("no region is empty, and none has no mass", allHold(two));
        check("no two regions share a tier vector (they are disjoint)", new HashSet<>(two).size() == two.size());
        check("each region's mask is its tier vector's bits", masksAgree(two));
        check("regions are equal on the tier vector, not the mass",
                new Region(.1, new int[]{1, -1}).equals(new Region(.9, new int[]{1, -1}))
                        && new Region(.1, new int[]{1, -1}).hashCode() == new Region(.9, new int[]{1, -1}).hashCode()
                        && !new Region(.1, new int[]{1, -1}).equals(new Region(.1, new int[]{1, 0})));
        check("a cell with no savings has no region", HomeLoan.regions(buyer(12_000, 8_500, 2_000, 300, 0), List.of(a, b), RATE).isEmpty());
        check("no offers, no regions", HomeLoan.regions(CELL, List.of(), RATE).isEmpty());

        section("6b. the shared wealthy tail: one household, two homes");
        double households = 100;
        Offer twin = new Offer(450_000, new Carry(280, 0, 120, 160, 0));
        List<Offer> twins = List.of(twin, twin);
        double lo = 1e2;
        double hi = 1e12;
        for (int it = 0; it < 300; it++) {
            double mid = Math.sqrt(lo * hi);
            double m = total(HomeLoan.regions(buyer(12_000, 8_500, 2_000, 300, mid), twins, RATE));
            if (m < 1 / households) lo = mid; else hi = mid;
        }
        Buyer tail = buyer(12_000, 8_500, 2_000, 300, Math.sqrt(lo * hi));
        List<Region> tailRegions = HomeLoan.regions(tail, twins, RATE);
        close("the fixture's savings are set so that one household in 100 can afford a home", total(tailRegions) * households, 1, 1e-9);
        double countA = marginal(tailRegions, 0) * households;
        double countB = marginal(tailRegions, 1) * households;
        close("offer A seems to have one qualified buyer", countA, 1, 1e-9);
        close("offer B seems to have one qualified buyer", countB, 1, 1e-9);
        double[] oneEach = {1, 1};
        double independent = Math.min(countA, oneEach[0]) + Math.min(countB, oneEach[1]);
        double[][] shared = HomeLoan.allocate(requestsOf(tailRegions, households), oneEach);
        double sold = sum(listingTotals(shared, 2));
        check("independent per-offer caps sell two homes to the one household", independent > 1.99);
        close("sharing the regions sells ONE home", sold, 1, 1e-9);
        check("...fewer than the caps said, and never more than the one household", sold < independent - .5 && sold <= total(tailRegions) * households + 1e-9);
        check("...and each home sold is within its supply", withinSupply(shared, oneEach));

        section("6c. identical offers merge");
        List<Region> alone = HomeLoan.regions(CELL, List.of(twin), RATE);
        List<Region> doubled = HomeLoan.regions(CELL, twins, RATE);
        check("two identical offers have as many regions as one", alone.size() == doubled.size() && !alone.isEmpty());
        boolean pairs = true;
        for (Region r : doubled) pairs &= r.mask() == 3L && r.tier[0] == r.tier[1];
        check("...each holds both homes (the mask has both bits), none holds one", pairs);
        boolean sameMass = true;
        for (Region r : alone) {
            double m = 0;
            for (Region d : doubled) if (d.tier[0] == r.tier[0]) m += d.mass;
            sameMass &= Math.abs(m - r.mass) <= 1e-12 * r.mass;
        }
        check("...with the one offer's masses, merged and not doubled", sameMass);
        close("...and the same share of the cell", total(doubled), total(alone), 1e-12);
        Offer other = new Offer(280_000, new Carry(200, 0, 100, 140, 0));
        boolean bound = true;
        for (Region r : HomeLoan.regions(CELL, List.of(twin, twin, other), RATE)) {
            bound &= (r.mask() & 1L) == ((r.mask() >> 1) & 1L) && r.tier[0] == r.tier[1];
        }
        check("beside a third offer the identical two still go together", bound);

        /* ============== 7. split, merge, scale and order ============== */
        section("7. split, merge, scale and order");
        double N = 10_000;
        List<Region> cell = two;
        List<Request> base = requestsOf(cell, N);
        double demandA = marginal(cell, 0) * N;
        double demandB = marginal(cell, 1) * N;
        double[] supply = {.3 * demandA, .4 * demandB};
        double[][] one = HomeLoan.allocate(base, supply);
        double[] oneTotals = listingTotals(one, 2);
        check("both listings are short of buyers, so the shares are pro rata and a request moves on",
                supply[0] < demandA && supply[1] < demandB && oneTotals[0] > 0 && oneTotals[1] > 0);
        check("no listing sells more than its supply and no request more than it asks", withinSupply(one, supply) && withinQuantity(one, base));
        List<Request> halves = new ArrayList<>();
        for (Request r : base) halves.add(new Request(r.quantity() / 2, r.choices()));
        for (Request r : base) halves.add(new Request(r.quantity() / 2, r.choices()));
        double[] splitTotals = listingTotals(HomeLoan.allocate(halves, supply), 2);
        close("one cell cut in two half-quantity requests sells the same of the first listing", splitTotals[0], oneTotals[0], 1e-9);
        close("...and of the second", splitTotals[1], oneTotals[1], 1e-9);
        List<Request> reversed = new ArrayList<>(base);
        Collections.reverse(reversed);
        double[][] back = HomeLoan.allocate(reversed, supply);
        double[] backTotals = listingTotals(back, 2);
        close("the order of the requests changes no listing's sales (first)", backTotals[0], oneTotals[0], 1e-9);
        close("...nor the second's", backTotals[1], oneTotals[1], 1e-9);
        boolean eachSame = true;
        for (int i = 0; i < base.size(); i++) {
            double[] x = one[i];
            double[] y = back[base.size() - 1 - i];
            for (int l = 0; l < 2; l++) eachSame &= Math.abs(x[l] - y[l]) <= 1e-9 * Math.max(1, Math.abs(x[l]));
        }
        check("...nor any one request's share (no loop-order bias)", eachSame);

        double scale = 1000;
        List<Region> bigRegions = HomeLoan.regions(CELL, List.of(a, b), RATE);
        List<Request> big = requestsOf(bigRegions, N * scale);
        double[] bigSupply = {supply[0] * scale, supply[1] * scale};
        double[][] bigGot = HomeLoan.allocate(big, bigSupply);
        check("a thousand times the households makes no more regions and no more requests",
                bigRegions.size() == cell.size() && big.size() == base.size());
        boolean scaled = true;
        for (int i = 0; i < base.size(); i++) {
            for (int l = 0; l < 2; l++) scaled &= Math.abs(bigGot[i][l] - scale * one[i][l]) <= 1e-9 * Math.max(1, Math.abs(bigGot[i][l]));
        }
        check("...and every request takes a thousand times what it took", scaled);
        double[] bigTotals = listingTotals(bigGot, 2);
        close("...so each listing sells a thousand times (first)", bigTotals[0], scale * oneTotals[0], 1e-9);
        close("...(second)", bigTotals[1], scale * oneTotals[1], 1e-9);

        /* hand-checked cases of the rounds */
        double[][] pro = HomeLoan.allocate(List.of(new Request(6, new int[]{0}), new Request(2, new int[]{0})), new double[]{4});
        close("two asks of 6 and 2 for 4 get 3 and 1: pro rata (first)", pro[0][0], 3, 1e-12);
        close("...(second)", pro[1][0], 1, 1e-12);
        double[][] fill = HomeLoan.allocate(List.of(new Request(6, new int[]{0}), new Request(2, new int[]{0})), new double[]{8});
        check("asks of 6 and 2 for 8 are both filled", fill[0][0] == 6 && fill[1][0] == 2);
        double[][] move = HomeLoan.allocate(List.of(new Request(10, new int[]{0, 1})), new double[]{4, 100});
        check("a request whose first choice ran out moves on to its next", move[0][0] == 4 && move[0][1] == 6);
        double[][] bare = HomeLoan.allocate(List.of(new Request(10, new int[]{0})), new double[]{4});
        check("a request with nothing left to choose takes only what there was", bare[0][0] == 4);
        double[][] small = HomeLoan.allocate(List.of(new Request(3, new int[]{0})), new double[]{100});
        check("a request never takes more than it asked", small[0][0] == 3);
        List<Request> five = new ArrayList<>();
        for (int i = 0; i < 5; i++) five.add(new Request(1, new int[]{0, 1, 2, 3, 4}));
        double[][] chain = HomeLoan.allocate(five, new double[]{1, 1, 1, 1, 1});
        boolean evenly = true;
        for (double[] row : chain) evenly &= Math.abs(sum(row) - 1) <= 1e-9;
        check("five asks for five homes in five rounds sell every home, one to each", evenly
                && Math.abs(sum(listingTotals(chain, 5)) - 5) <= 1e-9 && withinSupply(chain, new double[]{1, 1, 1, 1, 1}));
        double[][] nothing = HomeLoan.allocate(List.of(new Request(5, new int[]{7, -1})), new double[]{3});
        check("a choice that is no listing is skipped", nothing[0][0] == 0);

        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed.");
        System.exit(fails > 0 ? 1 : 0);
    }

    static boolean tierRefused(double down) {
        try {
            HomeLoan.tier(buyer(1, 1, 0, 0, 1), new Offer(100_000, new Carry(0, 0, 0, 0, 0)), RATE, down);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static boolean allHold(List<Region> rs) {
        for (Region r : rs) {
            if (!(r.mass > 0) || r.mask() == 0) return false;
        }
        return !rs.isEmpty();
    }

    static boolean masksAgree(List<Region> rs) {
        for (Region r : rs) {
            for (int k = 0; k < r.tier.length; k++) {
                if (((r.mask() >> k) & 1L) != (r.tier[k] >= 0 ? 1L : 0L)) return false;
            }
        }
        return true;
    }

    static boolean withinSupply(double[][] got, double[] supply) {
        double[] t = listingTotals(got, supply.length);
        for (int l = 0; l < supply.length; l++) if (t[l] > supply[l] + 1e-9 * Math.max(1, supply[l])) return false;
        return true;
    }

    static boolean withinQuantity(double[][] got, List<Request> requests) {
        for (int i = 0; i < got.length; i++) {
            if (sum(got[i]) > requests.get(i).quantity() + 1e-9 * Math.max(1, requests.get(i).quantity())) return false;
        }
        return true;
    }
}
