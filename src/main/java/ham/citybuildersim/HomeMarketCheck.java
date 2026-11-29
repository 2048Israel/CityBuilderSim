package ham.citybuildersim;

import ham.citybuildersim.HomeLoan.Buyer;
import ham.citybuildersim.HomeLoan.Carry;
import ham.citybuildersim.HomeLoan.Offer;
import ham.citybuildersim.HomeLoan.Region;
import ham.citybuildersim.HomeLoan.Request;
import ham.citybuildersim.HomeLoan.Tier;
import ham.citybuildersim.HouseholdBalance.HomeFlow;
import ham.citybuildersim.HouseholdBalance.HomeRow;
import ham.citybuildersim.HouseholdFlowCheck.Town;
import ham.citybuildersim.Household.HomeKey;
import ham.citybuildersim.Household.HomePosition;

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
 * WHAT THIS HAS TO PROVE (the first seven are slice 1's, 8 to 12 slice 2a's; the rest are named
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
 *   8. (slice 2a) POSITIONS FOLLOW HOUSEHOLDS: an ageing on or a moving up carries
 *      the cell's average of every field, the source keeps its own, the city's
 *      totals are conserved.
 *   9. DEATH: a household dying alone leaves its homes to the estate capture with
 *      their source cell and none reaches the heirs; a partner's death keeps them.
 *  10. LEAVING: leavers, bankrupt leavers, an emptied cell and what no cell claims
 *      go to the outbound capture; for every kind and field, cells + captures
 *      is what was held, in every flow at once.
 *  11. COUNT SCALING AND MERGE: a thousand times the households is the same
 *      positions, a thousand times the captures, no more records; two positions
 *      of one kind in one cell are one row.
 *  12. SAVE, RESTORE AND THE CENSUS COPY: the rows round-trip and a bad one is
 *      refused whole; the housing quote carries the owners and captures nothing;
 *      a purchase, a default and a sum of cash move exactly what they say.
 *  13. (slice 3) THE BANK'S HOME BOOK: the home mortgages sit inside the households' book,
 *      the uninsured weigh RISK_UNINSURED_MORTGAGE and the insured nothing; the rate, the
 *      room, the month's lending, repayment and loss each move cash, the counters, income
 *      and equity exactly once; the held books, the month's lines, a reset and a
 *      redenomination carry them.
 *  14. (slice 4a) REAL ESTATE'S SIDE: the carry told into its five parts to the bit; the homes
 *      it no longer owns taken off its roll, its tax and its books by exactly the share
 *      of that template's structure and land, and nowhere else; the principal it prepays
 *      off its mortgages and no other loan, pro rata, to the cash; the closed homes'
 *      share a sale with a prepayment leaves right; and no home retired for money.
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

        positionsFollowHouseholds();
        death();
        leaving();
        countScaling();
        saveRestoreAndCensus();
        bankHomeBook();
        realEstatesSide();

        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed.");
        System.exit(fails > 0 ? 1 : 0);
    }

    /* ======= 8 to 12: the homes households own, as positions that move with the people ======= */

    static final HomeKey HOUSE = new HomeKey(1, "house", true);
    static final HomeKey CONDO = new HomeKey(2, "condo", false);
    static final HomeKey[] KINDS = {HOUSE, CONDO};
    static final String[] FIELD = {"homes", "basis", "balance", "rate weight", "months weight", "behind",
            "owed loan", "owed fee", "owed tax", "owed cost"};
    /** How close an average times a count, and back, must come: far inside any figure a position holds. */
    static final double TOL = 1e-9;

    /**
     * A position per household: `homes` is the share owning, the arrears are a quarter of the homes, and every other
     * field is its own multiple of k, so a field read as another's cannot come out right.
     */
    static HomePosition holding(double homes, double k) {
        HomePosition p = new HomePosition();
        for (int f = 1; f < HomePosition.FIELDS; f++) p.field(f, f * k);
        p.homes = homes;
        p.behind = homes / 4;
        return p;
    }

    static double got(Household c, HomeKey key, int f) {
        HomePosition p = c.homePositions().get(key);
        return p == null ? 0 : p.field(f);
    }

    /** The city's total of one field of one kind: each cell's per household figure times its households. */
    static double heldOf(HouseholdBalance b, HomeKey key, int f) {
        double t = 0;
        for (Household c : b.cells()) t += got(c, key, f) * c.households();
        return t;
    }

    static double flowOf(List<HomeFlow> flows, HomeKey key, int f) {
        double t = 0;
        for (HomeFlow x : flows) if (x.key().equals(key)) t += x.total().field(f);
        return t;
    }

    static double[][] snapshot(HouseholdBalance b) {
        double[][] s = new double[KINDS.length][HomePosition.FIELDS];
        for (int k = 0; k < KINDS.length; k++) for (int f = 0; f < HomePosition.FIELDS; f++) s[k][f] = heldOf(b, KINDS[k], f);
        return s;
    }

    /** For every kind and every field: what the cells hold now, with what the estates and the leavers took, is what they held. */
    static void conserved(String what, double[][] before, HouseholdBalance b, List<HomeFlow> estate, List<HomeFlow> outbound) {
        double worst = 0;
        for (int k = 0; k < KINDS.length; k++) for (int f = 0; f < HomePosition.FIELDS; f++) {
            double after = heldOf(b, KINDS[k], f) + flowOf(estate, KINDS[k], f) + flowOf(outbound, KINDS[k], f);
            worst = Math.max(worst, Math.abs(after - before[k][f]) / Math.max(1, Math.abs(before[k][f])));
        }
        check(String.format("%s: cells + estate + outbound is what was held, every field (gap %.1e)", what, worst), worst <= TOL);
    }

    static boolean near(double a, double b) {
        return a == b || Math.abs(a - b) <= TOL * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    /** True when every field of `p` is `expect` times `n`, to the tolerance. */
    static boolean positionIs(HomePosition p, HomePosition expect, double n) {
        if (p == null) return false;
        for (int f = 0; f < HomePosition.FIELDS; f++) if (!near(p.field(f), expect.field(f) * n)) return false;
        return true;
    }

    static boolean sameExactly(HomePosition a, HomePosition b) {
        if (a == null || b == null) return a == b;
        for (int f = 0; f < HomePosition.FIELDS; f++) if (a.field(f) != b.field(f)) return false;
        return true;
    }

    /** What a cell's one kind of position was, to compare against later: a copy, or null for none. */
    static HomePosition copyOf(Household c, HomeKey key) {
        HomePosition p = c.homePositions().get(key);
        return p == null ? null : p.copy();
    }

    static HomeFlow flowFor(List<HomeFlow> flows, String cell, HomeKey key) {
        for (HomeFlow x : flows) if (cell.equals(x.cell()) && x.key().equals(key)) return x;
        return null;
    }

    static boolean refusedIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static boolean sameRows(List<HomeRow> a, List<HomeRow> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            HomeRow x = a.get(i), y = b.get(i);
            if (!x.cell.equals(y.cell) || x.recipe != y.recipe || !x.dwelling.equals(y.dwelling) || x.insured != y.insured) return false;
            if (x.homes != y.homes || x.basis != y.basis || x.balance != y.balance || x.rateWeight != y.rateWeight
                    || x.monthsWeight != y.monthsWeight || x.behind != y.behind || x.owedLoan != y.owedLoan
                    || x.owedFee != y.owedFee || x.owedTax != y.owedTax || x.owedCost != y.owedCost) return false;
        }
        return true;
    }

    static int records(HouseholdBalance b) {
        int n = 0;
        for (Household c : b.cells()) n += c.homePositions().size();
        return n;
    }

    static final double AGEING_SENIORS = 40, AGEING_ELDERS = 20, AGE_ON = .25;

    /** Seniors living alone, a quarter of whom age on into elders who already own a house: the destination holds a kind the source has and a kind it has not. */
    static Town ageingTown(double s, Household[] cellsOut) {
        Town t = new Town();
        Household seniors = t.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED, AGEING_SENIORS * s);
        seniors.homes.put(HOUSE, holding(.6, 1));
        seniors.homes.put(CONDO, holding(.2, 3));
        Household elders = t.cell(FamilyStructure.ELDER_ALONE, PayTier.SKILLED, AGEING_ELDERS * s);
        elders.homes.put(HOUSE, holding(.3, 7));
        double aged = AGE_ON * AGEING_SENIORS * s;
        t.expectRetired(FamilyStructure.SENIOR_ALONE, AGEING_SENIORS * s - aged).expectRetired(FamilyStructure.ELDER_ALONE, AGEING_ELDERS * s + aged);
        t.bal.setFlows(0, AGE_ON, 0, 0, 0, 0, 0);
        if (cellsOut != null) { cellsOut[0] = seniors; cellsOut[1] = elders; }
        return t;
    }

    /* ---- 8 ---- */
    static void positionsFollowHouseholds() {
        section("8. positions follow households: ageing on and moving up carry the cell's average");

        Household[] two = new Household[2];
        Town ageing = ageingTown(1, two);
        Household seniors = two[0], elders = two[1];
        double aged = AGE_ON * AGEING_SENIORS;
        HomePosition seniorHouse = copyOf(seniors, HOUSE), seniorCondo = copyOf(seniors, CONDO), elderHouse = copyOf(elders, HOUSE);
        double[][] before = snapshot(ageing.bal);
        ageing.run();
        List<HomeFlow> estate = ageing.bal.takeHomesToEstate(), outbound = ageing.bal.takeHomesOutbound();

        check("fixture: a quarter of the seniors aged on", near(ageing.bal.getFlowHouseholds(HouseholdBalance.AGEING_ON), aged)
                && near(elders.households(), AGEING_ELDERS + aged));
        boolean house = true;
        for (int f = 0; f < HomePosition.FIELDS; f++)
            house &= near(got(elders, HOUSE, f), (AGEING_ELDERS * elderHouse.field(f) + aged * seniorHouse.field(f)) / (AGEING_ELDERS + aged));
        check("the elders' house position is the elders' and the arrivals' weighted by households, every field", house);
        check("...so the share owning a house is read the same way", near(got(elders, HOUSE, 0),
                (AGEING_ELDERS * .3 + aged * .6) / (AGEING_ELDERS + aged)));
        boolean condo = true;
        for (int f = 0; f < HomePosition.FIELDS; f++) condo &= near(got(elders, CONDO, f), aged * seniorCondo.field(f) / (AGEING_ELDERS + aged));
        check("a kind the elders did not own arrives as the arrivals' share of it (a condo, every field)", condo);
        check("the seniors left keep their average (the same house)", sameExactly(copyOf(seniors, HOUSE), seniorHouse));
        check("...and their average condo", sameExactly(copyOf(seniors, CONDO), seniorCondo));
        check("...on the households who did not age on", near(seniors.households(), AGEING_SENIORS - aged));
        check("the merge made one record of the elders' house, not two", elders.homePositions().size() == 2);
        check("nothing was left to an estate or sent out of the city", estate.isEmpty() && outbound.isEmpty());
        conserved("ageing on", before, ageing.bal, estate, outbound);

        // The young move up to the established cell of their shape and tier (HS2).
        final double AGE_UP = .2, YOUNG = 30, ESTABLISHED = 70;
        Town moving = new Town();
        double moved = AGE_UP * YOUNG;
        Household young = moving.youngCell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, YOUNG - moved);   // the census's count after the move
        young.households = YOUNG;
        Household established = moving.cell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, ESTABLISHED);
        moving.expect(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, ESTABLISHED + moved);
        young.homes.put(HOUSE, holding(.1, 2));
        established.homes.put(HOUSE, holding(.5, 4));
        established.homes.put(CONDO, holding(.25, 6));
        HomePosition youngHouse = copyOf(young, HOUSE), establishedHouse = copyOf(established, HOUSE), establishedCondo = copyOf(established, CONDO);
        double[][] beforeUp = snapshot(moving.bal);
        moving.bal.setFlows(0, 0, 0, 0, 0, 0, 0, 0, AGE_UP);
        moving.run();
        List<HomeFlow> upEstate = moving.bal.takeHomesToEstate(), upOut = moving.bal.takeHomesOutbound();

        check("fixture: a fifth of the young moved up", near(moving.bal.getFlowHouseholds(HouseholdBalance.MOVING_UP), moved)
                && near(established.households(), ESTABLISHED + moved) && near(young.households(), YOUNG - moved));
        boolean up = true;
        for (int f = 0; f < HomePosition.FIELDS; f++)
            up &= near(got(established, HOUSE, f), (ESTABLISHED * establishedHouse.field(f) + moved * youngHouse.field(f)) / (ESTABLISHED + moved));
        check("the established cell's house is its own and the movers', weighted by households, every field", up);
        boolean kept = true;
        for (int f = 0; f < HomePosition.FIELDS; f++)
            kept &= near(got(established, CONDO, f), ESTABLISHED * establishedCondo.field(f) / (ESTABLISHED + moved));
        check("...a kind the movers did not own is diluted by them, every field", kept);
        check("the young cell keeps its average on the households who stayed", sameExactly(copyOf(young, HOUSE), youngHouse));
        check("...and nothing was captured", upEstate.isEmpty() && upOut.isEmpty());
        conserved("moving up", beforeUp, moving.bal, upEstate, upOut);
    }

    /* ---- 9 ---- */
    static void death() {
        section("9. death: an estate's homes are captured with their source, a partner's death keeps the home");

        final double ELDER_DIES = .2, ELDER_CELL = 50;
        Town estates = new Town();
        Household elders = HouseholdFlowCheck.holds(estates.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE, ELDER_CELL), 500, 100, 2, 0, 20, 0, 0);
        elders.homes.put(HOUSE, holding(.7, 5));
        elders.homes.put(CONDO, holding(.1, 2));
        Household couples = HouseholdFlowCheck.holds(estates.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, 30), 100, 0, 1, 0, 0, 0, 0);
        couples.homes.put(HOUSE, holding(.2, 9));
        Household singles = HouseholdFlowCheck.holds(estates.cell(FamilyStructure.SINGLE_ADULT, PayTier.COLLEGE, 40), 60, 0, 1, 0, 0, 0, 0);
        Household strangers = HouseholdFlowCheck.holds(estates.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 30), 70, 0, 1, 0, 0, 0, 0);
        double dead = ELDER_DIES * ELDER_CELL;
        estates.expectRetired(FamilyStructure.ELDER_ALONE, ELDER_CELL - dead);
        HomePosition elderHouse = copyOf(elders, HOUSE), elderCondo = copyOf(elders, CONDO), coupleHouse = copyOf(couples, HOUSE);
        double[][] before = snapshot(estates.bal);
        estates.bal.setFlows(0, 0, 0, 0, ELDER_DIES, 0, 0);
        estates.run();
        List<HomeFlow> estate = estates.bal.takeHomesToEstate(), outbound = estates.bal.takeHomesOutbound();

        check("fixture: a fifth of the elders living alone died", near(estates.bal.getFlowHouseholds(HouseholdBalance.DYING_ALONE), dead));
        check("the estate holds one row for each kind the dead owned, both from their cell",
                estate.size() == 2 && estate.stream().allMatch(x -> elders.key().equals(x.cell())));
        boolean houseTotal = true, condoTotal = true;
        for (int f = 0; f < HomePosition.FIELDS; f++) {
            houseTotal &= near(flowOf(estate, HOUSE, f), elderHouse.field(f) * dead);
            condoTotal &= near(flowOf(estate, CONDO, f), elderCondo.field(f) * dead);
        }
        check("...the house's total is the position times the dead, every field (a total, not an average)", houseTotal);
        check("...and the condo's", condoTotal);
        check("none of it left the city by the leavers' route", outbound.isEmpty());
        check("the cell keeps its average on the households who did not die", sameExactly(copyOf(elders, HOUSE), elderHouse)
                && sameExactly(copyOf(elders, CONDO), elderCondo) && near(elders.households(), ELDER_CELL - dead));
        check("the heirs' cells were handed no home: the couples' own house is as it was", sameExactly(copyOf(couples, HOUSE), coupleHouse)
                && couples.homePositions().size() == 1);
        check("...the singles and the strangers hold none", singles.homePositions().isEmpty() && strangers.homePositions().isEmpty());
        check("the card debt was settled from the savings as before: the mortgage is not drawn on them",
                near(estates.bal.getEstateRepaid(), dead * Math.min(500, 100)) && estates.bal.getEstateWrittenOff() == 0);
        check("taking the captures clears them", estates.bal.takeHomesToEstate().isEmpty() && estates.bal.takeHomesOutbound().isEmpty());
        conserved("an estate", before, estates.bal, estate, outbound);

        // The sale's net proceeds reach the heirs as an estate's cash does: the tier's heirs of the dead's stage first.
        double couplesSaved = couples.savings, singlesSaved = singles.savings, strangersSaved = strangers.savings;
        double cityBefore = couples.savings * 30 + singles.savings * 40 + strangers.savings * 30;
        estates.bal.receiveEstateCash(elders.key(), 700);
        double heirWeight = 30 * 2 + 40 * 1;
        check("the net proceeds go to the college heirs by grown-ups: a couple's household",
                near(couples.savings - couplesSaved, 700 * 2 / heirWeight));
        check("...a single's household", near(singles.savings - singlesSaved, 700 * 1 / heirWeight));
        check("...and the strangers' tier is paid none", strangers.savings == strangersSaved);
        check("...every thousand paid is somebody's", near(couples.savings * 30 + singles.savings * 40 + strangers.savings * 30, cityBefore + 700));
        double allWeight = heirWeight + 30 * 2;
        double couplesNow = couples.savings, singlesNow = singles.savings, strangersNow = strangers.savings;
        estates.bal.receiveEstateCash(estates.bal.cell(FamilyStructure.ELDER_ALONE, PayTier.SENIOR_PROFESSIONAL).key(), 700);
        check("a tier with no working households of its own is paid to the city's, by grown-ups (a couple's household)",
                near(couples.savings - couplesNow, 700 * 2 / allWeight) && near(strangers.savings - strangersNow, 700 * 2 / allWeight));
        check("...a single's", near(singles.savings - singlesNow, 700 * 1 / allWeight));
        check("proceeds are refused for an unknown cell, a negative or a non-finite sum",
                refusedIAE(() -> estates.bal.receiveEstateCash("no such cell", 1))
                        && refusedIAE(() -> estates.bal.receiveEstateCash(elders.key(), -1))
                        && refusedIAE(() -> estates.bal.receiveEstateCash(elders.key(), Double.NaN)));
        HouseholdBalance nobody = new HouseholdBalance();
        boolean noCustody = false;
        try {
            nobody.receiveEstateCash(nobody.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE).key(), 1);
        } catch (IllegalStateException e) {
            noCustody = true;
        }
        check("with no heir in the city and no custody to receive it, an estate's cash has nowhere to go", noCustody);

        // One of a couple dies: the survivor, whole, in the alone cell, and the home with them.
        final double DIES = .1, COUPLES = 100;
        Town widowing = new Town();
        Household pairs = widowing.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, COUPLES);
        pairs.homes.put(HOUSE, holding(.9, 3));
        pairs.homes.put(CONDO, holding(.05, 8));
        Household widows = widowing.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED, 0);
        double widowed = DIES * COUPLES * 2;
        widowing.expectRetired(FamilyStructure.SENIOR_COUPLE, COUPLES - widowed).expectRetired(FamilyStructure.SENIOR_ALONE, widowed);
        HomePosition pairHouse = copyOf(pairs, HOUSE), pairCondo = copyOf(pairs, CONDO);
        double[][] beforeWidow = snapshot(widowing.bal);
        widowing.bal.setFlows(0, 0, 0, DIES, 0, 0, 0);
        widowing.run();
        List<HomeFlow> widowEstate = widowing.bal.takeHomesToEstate(), widowOut = widowing.bal.takeHomesOutbound();

        check("fixture: a tenth of the senior couples lost a partner", near(widowing.bal.getFlowHouseholds(HouseholdBalance.PARTNER_DIES), widowed)
                && near(widows.households(), widowed));
        check("the survivors hold the couple's whole position, house and condo",
                sameExactly(copyOf(widows, HOUSE), pairHouse) && sameExactly(copyOf(widows, CONDO), pairCondo));
        check("...the couples left keep theirs", sameExactly(copyOf(pairs, HOUSE), pairHouse) && sameExactly(copyOf(pairs, CONDO), pairCondo));
        check("no estate was opened and nothing left the city", widowEstate.isEmpty() && widowOut.isEmpty());
        check("the owners, counted in households, are what they were",
                near(widowing.bal.ownerHouseholds(), COUPLES * (.9 + .05)));
        conserved("a partner's death", beforeWidow, widowing.bal, widowEstate, widowOut);
    }

    /** The mixed city of HouseholdFlowCheck's section 6, every count times s, with homes in most of its cells and a card bankruptcy in one. */
    static Town mixTown(double s) {
        Town mix = new Town();
        List<Household> owned = new ArrayList<>();
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, 100 * s), 1000, 50, 4, 30, 20, 1.5, 7));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100 * s), 300, 10, 1, 0, 0, 1, 2));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, 100 * s), 300, 20, 1, 0, 0, 1, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED, 100 * s), 200, 40, 1, 10, 5, 1, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, 30 * s), 100, 0, 1, 0, 0, 1, 1));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.SINGLE_ADULT, PayTier.COLLEGE, 40 * s), 60, 5, 1, 0, 0, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 50 * s), 400, 30, 2, 0, 0, 1, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 20 * s), 200, 0, 0, 0, 0, 1, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, 100 * s), 800, 0, 2, 0, 0, 1, 3));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED, 50 * s), 900, 0, 0, 0, 0, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE, 50 * s), 500, 100, 2, 0, 20, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.ELDER_ALONE, PayTier.SENIOR_PROFESSIONAL, 10 * s), 50, 200, 5, 0, 0, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.cell(FamilyStructure.ELDER_COUPLE, PayTier.UNSKILLED, 12 * s), 250, 20, 1, 5, 0, .5, 0));
        owned.add(HouseholdFlowCheck.holds(mix.outsideCell(mix.bal.unemployed(UnemployedHousehold.Status.ON_EI), 15 * s), 80, 5, 1, 0, 2, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.outsideCell(mix.bal.unemployed(UnemployedHousehold.Status.OFF_EI), 20 * s), 30, 0, 0, 0, 0, 0, 0));
        owned.add(HouseholdFlowCheck.holds(mix.youngCell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 30 * s), 150, 10, 1, 0, 0, 1, 0));
        HouseholdFlowCheck.holds(mix.outsideCell(mix.bal.students(), 12 * s), 40, 0, 0, 0, 8, 0, 0);
        HouseholdFlowCheck.holds(mix.outsideCell(mix.bal.orphans(AgeBand.CHILD), 10 * s), 5, 0, 3, 0, 0, 0, 0);
        for (int i = 0; i < owned.size(); i++) {
            if (i % 4 == 3) continue;                              // some cells own nothing
            owned.get(i).homes.put(HOUSE, holding(.5 - .02 * i, 1 + i));
            if (i % 2 == 0) owned.get(i).homes.put(CONDO, holding(.2, 3 + i));
        }
        // A tenth of one couples' cell is discharged: a bankrupt household leaves with its home too.
        owned.get(1).bankruptcyLeaving = .05;
        owned.get(1).bankruptcyCash = .5;
        mix.drift(.98);
        mix.expect(FamilyStructure.SINGLE_ADULT, PayTier.PROFESSIONAL, 20 * s)
                .expect(FamilyStructure.SINGLE_PARENT, PayTier.UNSKILLED, 20 * s)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 10 * s)
                .expect(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 40 * s)
                .expect(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 30 * s);
        mix.bal.setFlows(.1, .1, .1, .1, .2, .05, 4 * s, .1, .1);
        return mix;
    }

    /* ---- 10 ---- */
    static void leaving() {
        section("10. leaving: leavers' homes go out of the city, nothing is lost when a cell empties");

        final double LEAVE = .1, COUPLES = 100, SENIORS = 50;
        Town leavers = new Town();
        Household couples = leavers.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED, COUPLES);
        couples.homes.put(HOUSE, holding(.4, 6));
        Household seniors = leavers.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED, SENIORS);
        seniors.homes.put(CONDO, holding(.5, 2));
        Household newcomers = leavers.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 0);
        leavers.expect(FamilyStructure.COUPLE, PayTier.UNSKILLED, COUPLES * (1 - LEAVE))
                .expectRetired(FamilyStructure.SENIOR_ALONE, SENIORS * (1 - LEAVE))
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 10);
        HomePosition coupleHouse = copyOf(couples, HOUSE), seniorCondo = copyOf(seniors, CONDO);
        double[][] before = snapshot(leavers.bal);
        leavers.bal.setFlows(0, 0, 0, 0, 0, LEAVE, 0);
        leavers.run();
        List<HomeFlow> estate = leavers.bal.takeHomesToEstate(), outbound = leavers.bal.takeHomesOutbound();

        check("outbound holds one row for each kind that left, with no cell",
                outbound.size() == 2 && outbound.stream().allMatch(x -> x.cell() == null));
        boolean house = true, condo = true;
        for (int f = 0; f < HomePosition.FIELDS; f++) {
            house &= near(flowOf(outbound, HOUSE, f), coupleHouse.field(f) * LEAVE * COUPLES);
            condo &= near(flowOf(outbound, CONDO, f), seniorCondo.field(f) * LEAVE * SENIORS);
        }
        check("...the house's total is the couples' average times the leavers, every field", house);
        check("...and the condo's is the seniors'", condo);
        check("the cells keep their averages on the households who stayed",
                sameExactly(copyOf(couples, HOUSE), coupleHouse) && sameExactly(copyOf(seniors, CONDO), seniorCondo));
        check("the single adults the census added, who would claim the pool's leavings, were handed no home",
                newcomers.households() == 10 && newcomers.homePositions().isEmpty());
        check("no estate was opened", estate.isEmpty());
        conserved("leavers", before, leavers.bal, estate, outbound);

        // A card bankruptcy: the discharged households leave first, and take their home with them.
        final double DISCHARGED = .1;
        Town bankrupt = new Town();
        Household debtors = bankrupt.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED, COUPLES);
        debtors.savings = 200; debtors.debt = 40;
        debtors.homes.put(HOUSE, holding(.4, 6));
        debtors.bankruptcyLeaving = DISCHARGED;
        debtors.bankruptcyCash = 5;
        bankrupt.expect(FamilyStructure.COUPLE, PayTier.UNSKILLED, COUPLES * (1 - DISCHARGED));
        HomePosition debtorHouse = copyOf(debtors, HOUSE);
        double[][] beforeBust = snapshot(bankrupt.bal);
        bankrupt.run();
        List<HomeFlow> bustEstate = bankrupt.bal.takeHomesToEstate(), bustOut = bankrupt.bal.takeHomesOutbound();
        boolean bust = true;
        for (int f = 0; f < HomePosition.FIELDS; f++) bust &= near(flowOf(bustOut, HOUSE, f), debtorHouse.field(f) * DISCHARGED * COUPLES);
        check("a bankrupt leaver's home is outbound, the cell's average times the discharged, every field", bust && bustOut.size() == 1);
        check("...the cell keeps its average on the households who stayed", sameExactly(copyOf(debtors, HOUSE), debtorHouse)
                && near(debtors.households(), COUPLES * (1 - DISCHARGED)));
        conserved("a bankruptcy", beforeBust, bankrupt.bal, bustEstate, bustOut);

        // A cell the census empties, with nobody to claim it: its homes leave rather than vanish.
        final double EMPTIED = 20;
        Town emptied = new Town();
        Household gone = emptied.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, EMPTIED);
        gone.homes.put(HOUSE, holding(.5, 3));
        gone.homes.put(CONDO, holding(.1, 4));
        emptied.expect(FamilyStructure.COUPLE, PayTier.COLLEGE, 0);
        HomePosition goneHouse = copyOf(gone, HOUSE), goneCondo = copyOf(gone, CONDO);
        double[][] beforeEmpty = snapshot(emptied.bal);
        emptied.run();
        List<HomeFlow> emptyEstate = emptied.bal.takeHomesToEstate(), emptyOut = emptied.bal.takeHomesOutbound();
        boolean everyHome = true;
        for (int f = 0; f < HomePosition.FIELDS; f++)
            everyHome &= near(flowOf(emptyOut, HOUSE, f), goneHouse.field(f) * EMPTIED) && near(flowOf(emptyOut, CONDO, f), goneCondo.field(f) * EMPTIED);
        check("a cell emptied with no claimant loses no home: every field goes out", everyHome && emptyOut.size() == 2);
        check("...and the cell holds no position", gone.households() == 0 && gone.homePositions().isEmpty());
        conserved("an emptied cell", beforeEmpty, emptied.bal, emptyEstate, emptyOut);

        // ...and with a claimant, the pool carries them to it instead, whole.
        Town claimed = new Town();
        Household sold = claimed.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, EMPTIED);
        sold.homes.put(HOUSE, holding(.5, 3));
        Household claimant = claimed.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, 0);
        claimed.expect(FamilyStructure.COUPLE, PayTier.COLLEGE, 0).expect(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, EMPTIED);
        HomePosition soldHouse = copyOf(sold, HOUSE);
        double[][] beforeClaim = snapshot(claimed.bal);
        claimed.run();
        List<HomeFlow> claimEstate = claimed.bal.takeHomesToEstate(), claimOut = claimed.bal.takeHomesOutbound();
        check("a cell emptied while another grows by as many hands the homes to it, at the same average",
                positionIs(claimant.homePositions().get(HOUSE), soldHouse, 1) && claimOut.isEmpty() && claimEstate.isEmpty());
        conserved("an emptied cell with a claimant", beforeClaim, claimed.bal, claimEstate, claimOut);

        // An ownerless cell's stale position has no total behind it: folding it clears it and invents nothing.
        HouseholdBalance fold = new HouseholdBalance();
        Household stale = fold.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        Household live = fold.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
        live.households = 10;
        live.homes.put(HOUSE, holding(.5, 3));
        stale.homes.put(HOUSE, holding(.5, 3));
        double[][] beforeFold = snapshot(fold);
        fold.foldEmptyCells();
        check("an ownerless cell's position is folded away, and a cell with owners keeps its own",
                stale.homePositions().isEmpty() && sameExactly(copyOf(live, HOUSE), holding(.5, 3)));
        conserved("a fold", beforeFold, fold, fold.takeHomesToEstate(), fold.takeHomesOutbound());

        // Every flow at once, on the mixed city.
        Town mix = mixTown(1);
        double[][] beforeMix = snapshot(mix.bal);
        mix.run();
        List<HomeFlow> mixEstate = mix.bal.takeHomesToEstate(), mixOut = mix.bal.takeHomesOutbound();
        boolean everyFlowRan = true;
        for (int kind = 0; kind < HouseholdBalance.FLOW_KINDS; kind++) everyFlowRan &= mix.bal.getFlowHouseholds(kind) > 0;
        check("fixture: every kind of flow moved households, and homes were left to an estate and sent out",
                everyFlowRan && !mixEstate.isEmpty() && !mixOut.isEmpty());
        conserved("all the flows at once, a reshuffle no flow explains and a bankruptcy", beforeMix, mix.bal, mixEstate, mixOut);
        boolean fieldsHold = true;
        for (Household c : mix.bal.cells()) for (HomePosition p : c.homePositions().values())
            fieldsHold &= !p.isEmpty() && p.behind <= p.homes * (1 + TOL);
        check("...no position is empty, and none has more homes behind than homes", fieldsHold);
        boolean noMoreThanOne = true;
        for (Household c : mix.bal.cells()) noMoreThanOne &= c.owners() <= 1 + TOL;
        check("...and no cell has more homes than households", noMoreThanOne);
    }

    /* ---- 11 ---- */
    static void countScaling() {
        section("11. count scaling: a thousand times the households, a thousand times the totals, no more records");

        final double SCALE = 1000;
        Town one = mixTown(1), big = mixTown(SCALE);
        one.run();
        big.run();
        List<HomeFlow> estateOne = one.bal.takeHomesToEstate(), outOne = one.bal.takeHomesOutbound();
        List<HomeFlow> estateBig = big.bal.takeHomesToEstate(), outBig = big.bal.takeHomesOutbound();
        boolean perHousehold = true, sameRecords = true;
        for (int i = 0; i < one.bal.cells().size(); i++) {
            Household a = one.bal.cells().get(i), b = big.bal.cells().get(i);
            sameRecords &= a.homePositions().keySet().equals(b.homePositions().keySet());
            for (HomeKey k : a.homePositions().keySet()) {
                HomePosition pa = a.homePositions().get(k), pb = b.homePositions().get(k);
                if (pb == null) { perHousehold = false; continue; }
                for (int f = 0; f < HomePosition.FIELDS; f++) perHousehold &= near(pa.field(f), pb.field(f));
            }
        }
        check("fixture: both cities kept positions", records(one.bal) > 0);
        check("every cell's per household position is the same at a thousand times the households", perHousehold);
        check("...and the cells hold the same kinds of position, so the same number of records",
                sameRecords && records(one.bal) == records(big.bal));
        check("the saves have the same number of rows", one.bal.homePositionsForSave().size() == big.bal.homePositionsForSave().size());
        boolean captures = estateOne.size() == estateBig.size() && outOne.size() == outBig.size() && !estateOne.isEmpty() && !outOne.isEmpty();
        for (int i = 0; captures && i < estateOne.size(); i++) {
            HomeFlow a = estateOne.get(i), b = estateBig.get(i);
            captures &= a.cell().equals(b.cell()) && a.key().equals(b.key());
            for (int f = 0; f < HomePosition.FIELDS; f++) captures &= near(a.total().field(f) * SCALE, b.total().field(f));
        }
        for (int i = 0; captures && i < outOne.size(); i++) {
            HomeFlow a = outOne.get(i), b = outBig.get(i);
            captures &= a.key().equals(b.key());
            for (int f = 0; f < HomePosition.FIELDS; f++) captures &= near(a.total().field(f) * SCALE, b.total().field(f));
        }
        check("the estate and outbound captures are a thousand times as large, in the same rows, no more of them", captures);
        check("the owners, in households, are a thousand times as many",
                near(one.bal.ownerHouseholds() * SCALE, big.bal.ownerHouseholds()));

        // Split and merge: positions of one kind in one cell are one record, however they arrived.
        Household[] two = new Household[2];
        Town ageing = ageingTown(1, two);
        int recordsBefore = records(ageing.bal);
        ageing.run();
        check("an ageing on merges the arrivals' house into the elders' one: a record fewer than the two cells held and one more for the condo",
                records(ageing.bal) == recordsBefore + 1 && two[1].homePositions().size() == 2);

        HouseholdBalance bal = new HouseholdBalance();
        Household cell = bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        cell.households = 200;
        cell.savings = 500;
        HomePosition first = holding(30, 1000), second = holding(10, 2000);
        bal.addHomes(cell.key(), HOUSE, first, 0);
        bal.addHomes(cell.key(), HOUSE, second, 0);
        boolean sums = true;
        for (int f = 0; f < HomePosition.FIELDS; f++) sums &= near(got(cell, HOUSE, f), (first.field(f) + second.field(f)) / 200);
        check("two purchases of one kind in one cell are one position, the sum of both over the households", sums && cell.homePositions().size() == 1);
        check("...and one row in the save", bal.homePositionsForSave().size() == 1);

        HouseholdBalance twice = new HouseholdBalance();
        List<HomeRow> rows = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            HomeRow r = new HomeRow();
            r.cell = cell.key(); r.recipe = HOUSE.recipe(); r.dwelling = HOUSE.dwelling(); r.insured = HOUSE.insured();
            r.homes = .1; r.basis = 7; r.balance = 5; r.behind = .01; r.owedLoan = 2;
            rows.add(r);
        }
        twice.restoreHomePositions(rows);
        List<HomeRow> merged = twice.homePositionsForSave();
        check("two rows of one cell and kind in a save load as one position", merged.size() == 1 && near(merged.get(0).homes, .2)
                && near(merged.get(0).basis, 14) && near(merged.get(0).balance, 10) && near(merged.get(0).behind, .02) && near(merged.get(0).owedLoan, 4));
    }

    /* ---- 12 ---- */
    static void saveRestoreAndCensus() {
        section("12. save and restore, the census copy, and the purchase, the default and the cash");

        HouseholdBalance bal = new HouseholdBalance();
        Household couples = bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        couples.households = 200;
        couples.savings = 500;
        couples.homes.put(HOUSE, holding(.3, 1.0 / 3));
        couples.homes.put(CONDO, holding(.1, 7.7));
        Household singles = bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED);
        singles.households = 100;
        singles.homes.put(HOUSE, holding(.5, 2.5));
        Household elders = bal.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE);
        elders.households = 10;
        elders.homes.put(CONDO, holding(1, 1e-3));

        List<HomeRow> rows = bal.homePositionsForSave();
        check("a save has a row for every position, per household, cell by cell", rows.size() == 4 && rows.get(0).cell != null);
        HouseholdBalance back = new HouseholdBalance();
        back.restoreHomePositions(rows);
        check("restoring the rows into a fresh ledger gives the same rows, to the last bit", sameRows(rows, back.homePositionsForSave()));
        com.google.gson.Gson gson = new com.google.gson.Gson();
        List<HomeRow> viaJson = gson.fromJson(gson.toJson(rows), new com.google.gson.reflect.TypeToken<List<HomeRow>>() { }.getType());
        check("...and through Gson", sameRows(rows, viaJson));

        List<HomeRow> mark = bal.homePositionsForSave();
        HomeRow unknown = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        unknown.cell = "no such cell";
        HomeRow negative = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        negative.balance = -1e-9;
        HomeRow notFinite = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        notFinite.basis = Double.NaN;
        HomeRow crowded = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        crowded.homes = 1 + 2e-9;
        check("a restore refuses an unknown cell", refusedIAE(() -> bal.restoreHomePositions(List.of(unknown))));
        check("...a negative field", refusedIAE(() -> bal.restoreHomePositions(List.of(negative))));
        check("...a field that is not finite", refusedIAE(() -> bal.restoreHomePositions(List.of(notFinite))));
        check("...more homes in a cell than households", refusedIAE(() -> bal.restoreHomePositions(List.of(crowded))));
        check("...a bad row among good ones, and then nothing changed",
                refusedIAE(() -> bal.restoreHomePositions(List.of(rows.get(0), rows.get(1), negative))) && sameRows(mark, bal.homePositionsForSave()));
        HomeRow justFull = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        justFull.homes = 1 + 1e-10; justFull.behind = 0;
        HouseholdBalance full = new HouseholdBalance();
        full.restoreHomePositions(List.of(justFull));
        check("...but not a rounding past one home a household", full.homePositionsForSave().size() == 1);
        bal.restoreHomePositions(null);
        check("a null list clears every position", records(bal) == 0 && bal.homePositionsForSave().isEmpty());
        bal.restoreHomePositions(rows);
        check("fixture: the positions are back", sameRows(rows, bal.homePositionsForSave()));

        // Owners, per cell and in the city.
        check("a cell's owners are the homes of every kind per household", near(bal.owners(couples.key()), .4) && near(bal.owners(elders.key()), 1));
        check("the city's owner households are the cells' owners times their households",
                near(bal.ownerHouseholds(), .4 * 200 + .5 * 100 + 1 * 10));
        check("owners of an unknown cell are refused", refusedIAE(() -> bal.owners("no such cell")));

        // The currency reform: money moves, counts do not.
        HouseholdBalance reform = new HouseholdBalance();
        reform.restoreHomePositions(rows);
        reform.redenominate(.01);
        boolean money = true, counts = true;
        for (HomeRow r : rows) for (HomeRow x : reform.homePositionsForSave()) if (r.cell.equals(x.cell) && r.recipe == x.recipe) {
            money &= near(x.basis, r.basis * .01) && near(x.balance, r.balance * .01) && near(x.rateWeight, r.rateWeight * .01)
                    && near(x.monthsWeight, r.monthsWeight * .01) && near(x.owedLoan, r.owedLoan * .01) && near(x.owedFee, r.owedFee * .01)
                    && near(x.owedTax, r.owedTax * .01) && near(x.owedCost, r.owedCost * .01);
            counts &= x.homes == r.homes && x.behind == r.behind;
        }
        check("a currency reform scales the cost, the mortgage, its weights and what is owed", money);
        check("...and leaves the homes and the homes behind as counts", counts);

        // The purchase.
        HouseholdBalance shop = new HouseholdBalance();
        Household buyers = shop.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        buyers.households = 200;
        buyers.savings = 500;
        HomePosition bought = holding(60, 1000);
        shop.addHomes(buyers.key(), HOUSE, bought, 10_000);
        check("a purchase gives the cell the total over its households, every field", positionIs(buyers.homePositions().get(HOUSE), bought, 1.0 / 200));
        check("...takes the cash from the savings, per household", near(buyers.savings, 500 - 10_000.0 / 200));
        check("...so the share owning is the homes over the households", near(buyers.owners(), 60.0 / 200));
        String state = gson.toJson(shop.homePositionsForSave()) + buyers.savings;
        HomePosition negativeTotal = holding(1, 1);
        negativeTotal.basis = -1;
        HomePosition nanTotal = holding(1, 1);
        nanTotal.owedTax = Double.NaN;
        boolean refusals = refusedIAE(() -> shop.addHomes("no such cell", HOUSE, bought, 0))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, negativeTotal, 0))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, nanTotal, 0))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, bought, -1))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, bought, Double.NaN))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, bought, 500 * 200 * (1 + 1e-6)))
                && refusedIAE(() -> shop.addHomes(buyers.key(), HOUSE, holding(141, 1), 0))
                && refusedIAE(() -> shop.addHomes(shop.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL).key(), HOUSE, bought, 0))
                && refusedIAE(() -> shop.addHomes(buyers.key(), null, bought, 0));
        check("a purchase is refused for an unknown or empty cell, a figure negative or not finite, more cash than the savings, more homes than households", refusals);
        check("...and a refused purchase changed nothing", state.equals(gson.toJson(shop.homePositionsForSave()) + buyers.savings));
        shop.addHomes(buyers.key(), CONDO, holding(0, 0), 0);
        check("a purchase of nothing leaves no empty position", buyers.homePositions().size() == 1);
        shop.addHomes(buyers.key(), CONDO, holding(20, 500), 90_000);
        check("...and the cash a cell spends down to nothing is allowed", buyers.savings == 0 && buyers.homePositions().size() == 2);

        // The default.
        HouseholdBalance bank = new HouseholdBalance();
        Household behind = bank.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        behind.households = 200;
        behind.shutOut = .2;
        HomePosition p = holding(.4, 10);
        p.behind = .1;
        behind.homes.put(HOUSE, p.copy());
        behind.homes.put(CONDO, holding(.2, 3));
        behind.homes.get(CONDO).behind = 0;
        Household shut = bank.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED);
        shut.households = 100;
        shut.shutOut = .98;
        HomePosition q = holding(.5, 4);
        q.behind = .5;
        shut.homes.put(HOUSE, q.copy());
        double[][] beforeDefault = snapshot(bank);
        HomePosition paid = copyOf(behind, CONDO);
        final double DEFAULT_RATE = .5;
        List<HomeFlow> taken = bank.takeDefaults(DEFAULT_RATE);
        double g = DEFAULT_RATE * p.behind, share = g / p.homes;
        HomeFlow first = flowFor(taken, behind.key(), HOUSE), second = flowFor(taken, shut.key(), HOUSE);
        check("the defaults are the rate of the homes behind, one row for each position with some, none for the homes up to date",
                taken.size() == 2 && first != null && second != null);
        boolean moved = near(first.total().homes, g * 200) && near(first.total().behind, g * 200);
        for (int f = 1; f < 5; f++) moved &= near(first.total().field(f), p.field(f) * share * 200);
        for (int f = 6; f < HomePosition.FIELDS; f++) moved &= near(first.total().field(f), p.field(f) * DEFAULT_RATE * 200);
        check("...they take the share of the cost, the mortgage and its weights, and the rate of what is owed, in totals", moved);
        boolean left = near(got(behind, HOUSE, 0), p.homes - g) && near(got(behind, HOUSE, 5), p.behind - g);
        for (int f = 1; f < 5; f++) left &= near(got(behind, HOUSE, f), p.field(f) * (1 - share));
        for (int f = 6; f < HomePosition.FIELDS; f++) left &= near(got(behind, HOUSE, f), p.field(f) * (1 - DEFAULT_RATE));
        check("...the households still behind keep the rest", left);
        check("the homes that were not behind are not touched", sameExactly(copyOf(behind, CONDO), paid));
        check("the households that defaulted are shut out of credit: the cell's share rises by them", near(behind.shutOut, .2 + g));
        check("...capped at one", shut.shutOut == 1);
        check("a cell whose homes are all behind loses the rate of them", near(second.total().homes, DEFAULT_RATE * q.behind * 100)
                && near(got(shut, HOUSE, 0), q.homes * (1 - DEFAULT_RATE)));
        List<HomeFlow> rest = bank.takeDefaults(1);
        check("at a rate of one every home left behind defaults, and a position with nothing left is dropped",
                rest.size() == 2 && shut.homePositions().isEmpty() && got(behind, HOUSE, 5) == 0 && near(got(behind, HOUSE, 0), p.homes - g - (p.behind - g)));
        check("a rate of nothing takes nothing", bank.takeDefaults(0).isEmpty());
        check("a rate that is negative, over one or not finite is refused",
                refusedIAE(() -> bank.takeDefaults(-.1)) && refusedIAE(() -> bank.takeDefaults(1.1)) && refusedIAE(() -> bank.takeDefaults(Double.NaN)));
        double[][] afterDefault = snapshot(bank);
        double worst = 0;
        for (int k = 0; k < KINDS.length; k++) for (int f = 0; f < HomePosition.FIELDS; f++) {
            double sum = afterDefault[k][f] + flowOf(taken, KINDS[k], f) + flowOf(rest, KINDS[k], f);
            worst = Math.max(worst, Math.abs(sum - beforeDefault[k][f]) / Math.max(1, Math.abs(beforeDefault[k][f])));
        }
        check(String.format("what the cells hold after the defaults, with the defaults, is what they held, every field (gap %.1e)", worst), worst <= TOL);

        // The cash.
        HouseholdBalance cash = new HouseholdBalance();
        Household payee = cash.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        payee.households = 200;
        payee.savings = 450;
        cash.receiveCash(payee.key(), 4000);
        check("a defaulted seller's surplus is shared over the cell's households", near(payee.savings, 450 + 4000.0 / 200));
        check("...and refused for an unknown or empty cell, a negative sum or a sum not finite",
                refusedIAE(() -> cash.receiveCash("no such cell", 1)) && refusedIAE(() -> cash.receiveCash(payee.key(), -1))
                        && refusedIAE(() -> cash.receiveCash(payee.key(), Double.POSITIVE_INFINITY))
                        && refusedIAE(() -> cash.receiveCash(cash.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL).key(), 1)));

        // The census copy.
        HouseholdBalance balance = new HouseholdBalance();
        FamilyModel families = new FamilyModel();
        Household source = balance.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        Household on = balance.unemployed(UnemployedHousehold.Status.ON_EI);
        Household off = balance.unemployed(UnemployedHousehold.Status.OFF_EI);
        final double SOURCE = 10, LEAVES = .2;
        source.households = SOURCE;
        source.savings = 120;
        source.homes.put(HOUSE, holding(.5, 2));
        source.homes.put(CONDO, holding(.25, 5));
        balance.setOutsideCensus(c -> c == on ? SOURCE : 0);
        balance.setFlows(0, 0, 0, 0, 0, LEAVES, 0);
        double[] fresh = new double[balance.cells().size()];
        int oi = balance.cells().indexOf(on), fi = balance.cells().indexOf(off);
        fresh[oi] = SOURCE;
        String savedBefore = gson.toJson(balance.homePositionsForSave());
        Household projected = balance.housingCensusCells(families, fresh)[oi];
        double stayed = 1 - LEAVES;
        check("the census copy carries the positions to the unemployed who take the source's place, diluted by the arrivals the flows leave",
                positionIs(projected.homePositions().get(HOUSE), source.homePositions().get(HOUSE), stayed)
                        && positionIs(projected.homePositions().get(CONDO), source.homePositions().get(CONDO), stayed));
        check("the live cells still hold what they held", savedBefore.equals(gson.toJson(balance.homePositionsForSave())));
        check("a quote captures nothing, though a fifth of the households left in it",
                balance.takeHomesOutbound().isEmpty() && balance.takeHomesToEstate().isEmpty());
        double[] split = fresh.clone();
        split[fi] = SOURCE;
        Household[] tied = balance.housingCensusCells(families, split);
        check("two new cells share the owners pro rata, and make none",
                near(tied[oi].owners() * SOURCE + tied[fi].owners() * SOURCE, source.owners() * SOURCE * stayed)
                        && near(tied[oi].owners(), tied[fi].owners()));
        HouseholdBalance.HousingResources resources = balance.strikeHousingBudgets(families, new HouseholdAccounts(), 0, c -> 0, c -> 0, .03, 1).get(on.key());
        check("the quote's resources count the projected owner households: the projected owners times the projected households",
                near(resources.owners(), projected.owners() * projected.households()));
        check("...which are the source's owners, less the leavers", near(resources.owners(), source.owners() * SOURCE * stayed));
        check("a quote's resources with no owners say none, and the two-argument record has none",
                new HouseholdBalance.HousingResources(3, 4).owners() == 0 && new HouseholdBalance.HousingResources(3, 4).budget() == 4);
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

    /* ======= 13: the bank's home book ======= */

    /** What the fixtures' banks are owed: by the businesses, on the families' cards, and on home mortgages insured and not. */
    static final double BANK_SECTOR = 9_000_000, BANK_CARDS = 500_000, BANK_INSURED = 500_000, BANK_UNINSURED = 1_000_000;
    /** What the city has banked with a fixture's bank, so much that its funding does not bind unless a fixture says so. */
    static final double BANK_SAVINGS = 100_000_000;
    /** The month's loan, the owners' payment on principal and in interest, a loss, and the families' allowance the cards' loss draws on. */
    static final double HOME_LEND = 250_000, HOME_PRINCIPAL = 120_000, HOME_INTEREST = 7_000, HOME_LOSS = 40_000, CARD_ALLOWANCE = 100_000;

    /** Game.refreshBank()'s strike on a bank: its books, the families' weighed as it weighs them, and the home mortgages inside them. */
    static void strike(Bank bank, double sector, double cards, double insured, double uninsured, double savings) {
        bank.refresh(1, savings, 0, sector, 0, cards + insured + uninsured);
        bank.setWeightedBook(sector, 0, cards * Bank.RISK_HOUSEHOLD + uninsured * Bank.RISK_UNINSURED_MORTGAGE
                + insured * Bank.RISK_INSURED_MORTGAGE);
        bank.setHomeMortgageBook(insured, uninsured);
    }

    /** A bank of one branch with no cash, its book funded from abroad down to this equity: what it is owed less what it borrowed. */
    static Bank homeBank(double sector, double cards, double insured, double uninsured, double equity, double savings) {
        Bank bank = new Bank();
        strike(bank, sector, cards, insured, uninsured, savings);
        bank.setCash(0);
        bank.setForeignDeposits(bank.getBook() - equity);
        return bank;
    }

    /** ...at a risk-based capital ratio x of the way from the minimum to the target (past 1 over it, under 0 under the minimum). */
    static Bank homeBankAt(double x, double sector, double cards, double insured, double uninsured, double savings) {
        Bank probe = homeBank(sector, cards, insured, uninsured, 0, savings);
        double ratio = probe.capitalMinimum() + x * (probe.capitalTarget() - probe.capitalMinimum());
        return homeBank(sector, cards, insured, uninsured, ratio * probe.getWeightedBook(), savings);
    }

    static Bank midBank() {
        return homeBankAt(.5, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, BANK_SAVINGS);
    }

    /** The room Bank.homeLendingRoom() is the nearer of, for an uninsured loan: the funding, the capital at the loan's weight, the growth cap. */
    static double uninsuredRoom(Bank b) {
        double funding = Math.max(0, b.fundingLimit() - b.getBook());
        double capital = Math.max(0, b.capitalLimit() - b.getWeightedBook()) / Bank.RISK_UNINSURED_MORTGAGE;
        return Math.min(funding, Math.min(capital, b.settledProjectHeadroom()));
    }

    static void bankHomeBook() {
        section("13. the bank's home book: inside the households' book, at their own weights, and carried");

        // ---- the book and its weights
        Bank cardsOnly = homeBank(BANK_SECTOR, BANK_CARDS, 0, 0, 1, BANK_SAVINGS);
        Bank both = homeBank(BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, 1, BANK_SAVINGS);
        Bank uninsuredOnly = homeBank(BANK_SECTOR, BANK_CARDS, 0, BANK_UNINSURED, 1, BANK_SAVINGS);
        Bank insuredOnly = homeBank(BANK_SECTOR, BANK_CARDS, BANK_INSURED, 0, 1, BANK_SAVINGS);
        double homes = BANK_INSURED + BANK_UNINSURED;
        close("the home mortgages are inside the households' book: it is the cards and both kinds",
                both.getHouseholdBook(), BANK_CARDS + homes, 1e-12);
        close("...the home book is the insured and the uninsured", both.getHomeMortgageBook(), homes, 1e-12);
        close("...the insured part of it is the insured", both.getInsuredHomeMortgageBook(), BANK_INSURED, 1e-12);
        close("...and the cards are the households' book less the home book", both.getCardBook(), BANK_CARDS, 1e-12);
        close("getBook counts both kinds: what it is owed rises by the home mortgages", both.getBook() - cardsOnly.getBook(), homes, 1e-9);
        close("the weighted book rises by RISK_UNINSURED_MORTGAGE of the uninsured",
                uninsuredOnly.getWeightedBook() - cardsOnly.getWeightedBook(), Bank.RISK_UNINSURED_MORTGAGE * BANK_UNINSURED, 1e-9);
        close("...and by RISK_INSURED_MORTGAGE (nothing) of the insured",
                insuredOnly.getWeightedBook() - cardsOnly.getWeightedBook(), Bank.RISK_INSURED_MORTGAGE * BANK_INSURED, 1e-9);
        double footed = 0, familiesFace = 0;
        for (Bank.WeightRow row : both.weightTable()) {
            footed += row.weighted();
            if (row.book() == Bank.Book.FAMILIES) familiesFace = row.face();
        }
        close("the weight table still foots to the weighted book with them in", footed, both.getWeightedBook(), 1e-9);
        close("...and its FAMILIES row is the households' book, home mortgages and all", familiesFace, both.getHouseholdBook(), 1e-12);

        Bank clamp = homeBank(BANK_SECTOR, BANK_CARDS, 0, 0, 1, BANK_SAVINGS);
        double whole = clamp.getHouseholdBook();
        clamp.setHomeMortgageBook(-5, -7);
        check("a negative home book is none", clamp.getHomeMortgageBook() == 0 && clamp.getInsuredHomeMortgageBook() == 0);
        clamp.setHomeMortgageBook(whole * 2, whole * 2);
        check("a home book past the households' book is held to it, the insured first",
                clamp.getHomeMortgageBook() == whole && clamp.getInsuredHomeMortgageBook() == whole && clamp.getCardBook() == 0);
        clamp.setHomeMortgageBook(whole * .6, whole * .9);
        close("...and the uninsured take only what the insured leave", clamp.getHomeMortgageBook(), whole, 1e-12);
        close("...the insured at their own figure", clamp.getInsuredHomeMortgageBook(), whole * .6, 1e-12);
        both.refresh(1, BANK_SAVINGS, 0, BANK_SECTOR, 0, 123);
        check("a refresh clears the home book, as it clears the insured mortgages",
                both.getHomeMortgageBook() == 0 && both.getInsuredHomeMortgageBook() == 0 && both.getMortgageBook() == 0);

        // ---- the households' side of it: what they owe on homes, by whether the home is insured
        Household[] two = new Household[2];
        Town town = ageingTown(1, two);
        HomeKey sameHouseUninsured = new HomeKey(HOUSE.recipe(), HOUSE.dwelling(), false);
        two[1].homes.put(sameHouseUninsured, holding(.2, 5));
        double insuredOwed = heldOf(town.bal, HOUSE, 2);
        double uninsuredOwed = heldOf(town.bal, CONDO, 2) + heldOf(town.bal, sameHouseUninsured, 2);
        check("fixture: the households owe on an insured kind and on two uninsured ones", insuredOwed > 0 && uninsuredOwed > 0
                && HOUSE.insured() && !CONDO.insured() && !sameHouseUninsured.insured());
        close("homeMortgageBalance(true) is the insured kinds' balance times their households, over the cells",
                town.bal.homeMortgageBalance(true), insuredOwed, TOL);
        close("...(false) the uninsured kinds', the same recipe and dwelling uninsured among them: the flag decides",
                town.bal.homeMortgageBalance(false), uninsuredOwed, TOL);
        close("...so the two are every home mortgage the cells hold", town.bal.homeMortgageBalance(true) + town.bal.homeMortgageBalance(false),
                insuredOwed + uninsuredOwed, TOL);
        check("a city of no owners owes nothing on homes", new HouseholdBalance().homeMortgageBalance(true) == 0
                && new HouseholdBalance().homeMortgageBalance(false) == 0);

        // ---- the rate
        Bank priced = midBank();
        int term = HomeLoan.TERM_MONTHS;
        double insuredRate = priced.homeMortgageRate(RATE, true), uninsuredRate = priced.homeMortgageRate(RATE, false);
        double chargeGap = priced.capitalCharge(RATE, term, Bank.RISK_UNINSURED_MORTGAGE) - priced.capitalCharge(RATE, term, Bank.RISK_INSURED_MORTGAGE);
        System.out.printf("   insured %.6f, uninsured %.6f; the capital charge's own difference %.6f, the loss rate %.6f%n",
                insuredRate, uninsuredRate, chargeGap, Bank.HOME_LOSS_RATE);
        close("an insured home mortgage costs the money for its term, running the bank and its capital at no weight",
                insuredRate, priced.fundsTransferPrice(RATE, term) + priced.runningCostRate()
                        + priced.capitalCharge(RATE, term, Bank.RISK_INSURED_MORTGAGE), 1e-12);
        close("an uninsured one adds the charge at RISK_UNINSURED_MORTGAGE and HOME_LOSS_RATE",
                uninsuredRate, priced.fundsTransferPrice(RATE, term) + priced.runningCostRate()
                        + priced.capitalCharge(RATE, term, Bank.RISK_UNINSURED_MORTGAGE) + Bank.HOME_LOSS_RATE, 1e-12);
        check("the insured rate is under the uninsured", insuredRate < uninsuredRate);
        close("...by the capital charge's difference and HOME_LOSS_RATE", uninsuredRate - insuredRate, chargeGap + Bank.HOME_LOSS_RATE, 1e-9);
        check("...and a loan that is not insured pays the expected loss an insured one does not",
                chargeGap >= 0 && uninsuredRate - insuredRate >= Bank.HOME_LOSS_RATE - 1e-12);

        // ---- the room
        Bank band = midBank();
        double bandFunding = Math.max(0, band.fundingLimit() - band.getBook());
        double bandCapital = Math.max(0, band.capitalLimit() - band.getWeightedBook()) / Bank.RISK_UNINSURED_MORTGAGE;
        check("fixture: a bank inside its capital band, risk weights binding, lending, with plenty of funding",
                !band.leverageBinds() && !band.lendsOnlyToKeepBorrowersGoing() && !band.isInResolution()
                        && band.capitalRatio() > band.capitalMinimum() && band.capitalRatio() < band.capitalTarget()
                        && bandCapital < bandFunding && band.settledProjectHeadroom() > 0);
        close("the insured room is the funding room: it ties up no capital and the leverage requirement does not bind",
                band.homeLendingRoom(true), bandFunding, 1e-12);
        close("the uninsured room is the nearer of the funding, the capital at its weight and the growth cap",
                band.homeLendingRoom(false), uninsuredRoom(band), 1e-12);
        check("...it is the capital that binds it: under the funding room and the insured room",
                band.homeLendingRoom(false) < bandFunding && band.homeLendingRoom(false) < band.homeLendingRoom(true));
        check("...in the band the growth cap is the nearer of the capital's terms, the room the project desk reads",
                band.settledProjectHeadroom() < bandCapital && band.homeLendingRoom(false) == band.settledProjectHeadroom());

        Bank over = homeBankAt(4, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, BANK_SAVINGS);
        check("fixture: a bank well over its capital target, lending freely",
                over.capitalRatio() > over.capitalTarget() && Double.isInfinite(over.lendingGrowthLimit()) && over.settledProjectHeadroom() > 0);
        close("over its target the uninsured room is the room to the target the project desk reads, under the capital limit's",
                over.homeLendingRoom(false), uninsuredRoom(over), 1e-12);
        check("...which is nearer than what the capital limit alone allows, as the target is over the minimum", over.homeLendingRoom(false) < Math.max(0, over.capitalLimit() - over.getWeightedBook()) / Bank.RISK_UNINSURED_MORTGAGE);
        close("...and the insured room is still the funding room", over.homeLendingRoom(true),
                Math.max(0, over.fundingLimit() - over.getBook()), 1e-12);

        // Funding that binds: a bank whose capital is plentiful (nine tenths of its book) and whose savings are few, the funding room a thousand over what is lent.
        double bookTotal = BANK_SECTOR + BANK_CARDS + homes, richEquity = .9 * bookTotal;
        Bank probe = homeBank(BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, richEquity, 0);
        double reserve = probe.reserveRequired() / probe.depositsGathered();
        double wanted = 1_000;
        double savings = Math.max(0, (probe.getBook() + wanted) / (Bank.LEVERAGE * (1 - reserve)) - probe.getForeignDeposits());
        Bank funded = homeBank(BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, richEquity, savings);
        double fundedRoom = Math.max(0, funded.fundingLimit() - funded.getBook());
        close("fixture: a bank whose funding room is the thousand it was built to leave", fundedRoom, wanted, 1e-6);
        check("fixture: ...with the capital for much more, no leverage binding and room to lend", !funded.leverageBinds() && !funded.lendsOnlyToKeepBorrowersGoing()
                && Math.max(0, funded.capitalLimit() - funded.getWeightedBook()) / Bank.RISK_UNINSURED_MORTGAGE > 1000 * fundedRoom);
        close("funding binds the insured loan: its room is the funding room", funded.homeLendingRoom(true), fundedRoom, 1e-12);
        close("...and the uninsured loan's is the nearer of its three, never past the funding room", funded.homeLendingRoom(false), uninsuredRoom(funded), 1e-12);
        check("...so it is no more than the funding room", funded.homeLendingRoom(false) <= fundedRoom);

        // The leverage requirement binding on an all-insured book: the insured loan is rationed as a landlord's is.
        Bank levProbe = homeBank(0, 0, BANK_INSURED + BANK_UNINSURED, 0, 0, BANK_SAVINGS);
        double levRatio = levProbe.leverageMinimum() + .5 * (levProbe.leverageTarget() - levProbe.leverageMinimum());
        Bank lev = homeBank(0, 0, BANK_INSURED + BANK_UNINSURED, 0, levRatio * (BANK_INSURED + BANK_UNINSURED), BANK_SAVINGS);
        double levFunding = Math.max(0, lev.fundingLimit() - lev.getBook());
        check("fixture: a bank whose leverage requirement binds, in its band, the leverage room under its funding room",
                lev.leverageBinds() && !lev.lendsOnlyToKeepBorrowersGoing() && lev.leverageHeadroom() > 0 && lev.leverageHeadroom() < levFunding);
        close("while the leverage ratio binds an insured loan's room is the leverage room, as canFundMortgage() asks of a landlord's",
                lev.homeLendingRoom(true), Math.min(levFunding, lev.leverageHeadroom()), 1e-12);

        Bank thin = homeBankAt(-.5, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, BANK_SAVINGS);
        check("fixture: a bank under its minimum but standing, which lends only to keep its borrowers going",
                thin.lendsOnlyToKeepBorrowersGoing() && !thin.isInResolution() && thin.equity() > 0
                        && Math.max(0, thin.fundingLimit() - thin.getBook()) > 0);
        check("under its minimum it lends no home mortgage of either kind", thin.homeLendingRoom(true) == 0 && thin.homeLendingRoom(false) == 0);
        Bank failed = homeBank(BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, -1_000_000, BANK_SAVINGS);
        failed.resolveIfFailed();
        check("fixture: a failed bank, in resolution", failed.isInResolution() && failed.isInsolvent());
        check("in resolution it lends none of either kind", failed.homeLendingRoom(true) == 0 && failed.homeLendingRoom(false) == 0);

        // ---- a loan: the cash goes out to the seller, and the book takes it at the next refresh
        Bank lent = midBank();
        double lentCash = lent.getCash(), lentEquity = lent.equity();
        lent.lendHomeMortgage(HOME_LEND);
        lent.lendHomeMortgage(0);
        lent.lendHomeMortgage(-HOME_LEND);
        close("a home mortgage lent takes its principal out of the bank's cash", lent.getCash(), lentCash - HOME_LEND, 1e-12);
        close("...and is counted in getHomeLent(), whatever nothing or a negative sum did", lent.getHomeLent(), HOME_LEND, 1e-12);
        check("...and not in the cards' flows", lent.getLentToHouseholds() == 0 && lent.getRepaidByHouseholds() == 0
                && lent.getHomeRepaid() == 0 && lent.getHomeInterest() == 0 && lent.getHomeWrittenOff() == 0);
        strike(lent, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED + HOME_LEND, BANK_SAVINGS);
        close("...and the book takes it: cash out, loan in, so no income and no change in equity", lent.equity(), lentEquity, 1e-9);

        // ---- a payment: principal and interest in, the interest income counted once and by who paid it
        Bank paid = midBank();
        double paidCash = paid.getCash(), paidEquity = paid.equity(), paidInterest = paid.getInterestEarned();
        paid.takeHomeMortgage(HOME_PRINCIPAL, HOME_INTEREST);
        paid.takeHomeMortgage(-1, -1);
        close("a home mortgage's payment brings its principal and its interest in as cash", paid.getCash(), paidCash + HOME_PRINCIPAL + HOME_INTEREST, 1e-12);
        close("...the principal is counted in getHomeRepaid()", paid.getHomeRepaid(), HOME_PRINCIPAL, 1e-12);
        close("...the interest in getHomeInterest()", paid.getHomeInterest(), HOME_INTEREST, 1e-12);
        close("...and is income, as a card's interest is", paid.getInterestEarned(), paidInterest + HOME_INTEREST, 1e-12);
        close("...counted among what the families paid, so the interest by payer still sums to the whole",
                paid.getInterestFromHouseholds(), paid.interestIncome(), 1e-12);
        check("...and the principal is no part of the cards' repayments", paid.getRepaidByHouseholds() == 0 && paid.getLentToHouseholds() == 0);
        strike(paid, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED - HOME_PRINCIPAL, BANK_SAVINGS);
        close("once the book has lost the principal, equity has moved by the interest and by nothing else", paid.equity() - paidEquity, HOME_INTEREST, 1e-9);

        // ---- a loss: uninsured, it costs the book and the income once; the cards' allowance does not absorb it
        Bank lost = midBank();
        double lostCash = lost.getCash(), lostEquity = lost.equity(), lostProfit = lost.profitBeforeTax();
        double lostProvisions = lost.provisions(), lostWriteOffs = lost.getWriteOffs(), lostAllowance = lost.getAllowance();
        lost.writeOffHomeMortgages(HOME_LOSS);
        lost.writeOffHomeMortgages(0);
        lost.writeOffHomeMortgages(-HOME_LOSS);
        check("an uninsured home loss leaves the cash where it was", lost.getCash() == lostCash);
        close("...is the month's write-offs", lost.getWriteOffs(), lostWriteOffs + HOME_LOSS, 1e-12);
        close("...and getHomeWrittenOff()", lost.getHomeWrittenOff(), HOME_LOSS, 1e-12);
        close("...the provision charges it, the allowance unmoved", lost.provisions(), lostProvisions + HOME_LOSS, 1e-12);
        check("...so the allowance is as it was", lost.getAllowance() == lostAllowance);
        close("...the month's profit falls by it", lost.profitBeforeTax(), lostProfit - HOME_LOSS, 1e-12);
        close("...the book has not lost it yet, so equity has not moved", lost.equity(), lostEquity, 1e-12);
        strike(lost, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED - HOME_LOSS, BANK_SAVINGS);
        close("...and when the book has, equity has fallen by the loss once, as the profit has", lost.equity(), lostEquity - HOME_LOSS, 1e-9);
        close("...which is the profit's fall, not twice it", lost.equity() - lostEquity, lost.profitBeforeTax() - lostProfit, 1e-9);

        Bank card = midBank(), home = midBank();
        for (Bank k : new Bank[] {card, home}) {
            k.provide(new java.util.HashMap<>(), CARD_ALLOWANCE, 0);
            k.startMonth();   // the month opens holding the families' allowance
        }
        card.writeOffHouseholds(HOME_LOSS);
        home.writeOffHomeMortgages(HOME_LOSS);
        card.provide(new java.util.HashMap<>(), CARD_ALLOWANCE, 0);
        home.provide(new java.util.HashMap<>(), CARD_ALLOWANCE, 0);
        check("fixture: the families' allowance is set aside and larger than the loss", card.getOpeningAllowance() == CARD_ALLOWANCE
                && home.getOpeningAllowance() == CARD_ALLOWANCE && CARD_ALLOWANCE > HOME_LOSS);
        close("a card's loss is drawn on the families' allowance", card.getAllowanceUsed(), HOME_LOSS, 1e-12);
        check("...a home mortgage's is not: it draws none of it", home.getAllowanceUsed() == 0);
        close("...so it reaches the statement the month it is written off", home.getWriteOffsBeyondAllowance(), HOME_LOSS, 1e-12);

        // ---- an insured loss is the insurer's: its cash replaces the book
        Bank claimed = midBank();
        double claimCash = claimed.getCash(), claimEquity = claimed.equity(), claimProfit = claimed.profitBeforeTax();
        double claimProvisions = claimed.provisions();
        claimed.receiveInsuranceClaim(HOME_LOSS);
        close("an insured home loss is paid in cash by the city", claimed.getCash(), claimCash + HOME_LOSS, 1e-12);
        close("...counted as an insurance claim", claimed.getInsuranceClaims(), HOME_LOSS, 1e-12);
        check("...no write-off, no provision, no profit", claimed.getHomeWrittenOff() == 0 && claimed.provisions() == claimProvisions
                && claimed.profitBeforeTax() == claimProfit);
        strike(claimed, BANK_SECTOR, BANK_CARDS, BANK_INSURED - HOME_LOSS, BANK_UNINSURED, BANK_SAVINGS);
        close("...and the book it loses at the refresh is replaced by the cash: equity does not move", claimed.equity(), claimEquity, 1e-9);

        // ---- the month's lines: cleared with the month, saved with it, scaled with the money
        Bank month = midBank();
        month.lendHomeMortgage(HOME_LEND);
        month.takeHomeMortgage(HOME_PRINCIPAL, HOME_INTEREST);
        month.writeOffHomeMortgages(HOME_LOSS);
        double[] lines = month.monthLinesToSave();
        int n = lines.length;
        check("the month's lines carry the four on their end, in the order lent, repaid, interest, written off",
                lines[n - 4] == HOME_LEND && lines[n - 3] == HOME_PRINCIPAL && lines[n - 2] == HOME_INTEREST && lines[n - 1] == HOME_LOSS);
        Bank reloaded = new Bank();
        reloaded.restoreMonthLines(lines);
        check("...and a reloaded bank reads them back", reloaded.getHomeLent() == HOME_LEND && reloaded.getHomeRepaid() == HOME_PRINCIPAL
                && reloaded.getHomeInterest() == HOME_INTEREST && reloaded.getHomeWrittenOff() == HOME_LOSS);
        Bank older = new Bank();
        older.restoreMonthLines(java.util.Arrays.copyOf(lines, n - 4));
        check("...an older save's lines, without them, read none", older.getHomeLent() == 0 && older.getHomeRepaid() == 0
                && older.getHomeInterest() == 0 && older.getHomeWrittenOff() == 0 && older.getWriteOffs() == month.getWriteOffs());
        Bank scaled = midBank();
        scaled.lendHomeMortgage(HOME_LEND);
        scaled.takeHomeMortgage(HOME_PRINCIPAL, HOME_INTEREST);
        scaled.writeOffHomeMortgages(HOME_LOSS);
        double homeBook = scaled.getHomeMortgageBook(), insuredBook = scaled.getInsuredHomeMortgageBook();
        final double SCALE = 3;
        scaled.redenominate(SCALE);
        close("a redenomination scales the home book", scaled.getHomeMortgageBook(), SCALE * homeBook, 1e-12);
        close("...its insured part", scaled.getInsuredHomeMortgageBook(), SCALE * insuredBook, 1e-12);
        check("...and the month's four lines", scaled.getHomeLent() == SCALE * HOME_LEND && scaled.getHomeRepaid() == SCALE * HOME_PRINCIPAL
                && scaled.getHomeInterest() == SCALE * HOME_INTEREST && scaled.getHomeWrittenOff() == SCALE * HOME_LOSS);
        month.startMonth();
        check("the next month starts them from nothing", month.getHomeLent() == 0 && month.getHomeRepaid() == 0
                && month.getHomeInterest() == 0 && month.getHomeWrittenOff() == 0);
        Bank wiped = midBank();
        wiped.writeOffHomeMortgages(HOME_LOSS);
        wiped.reset();
        check("a reset clears the home book and the loss", wiped.getHomeMortgageBook() == 0 && wiped.getInsuredHomeMortgageBook() == 0
                && wiped.getHomeWrittenOff() == 0);

        // ---- the held books: carried by a save, and an old save's record reads none
        Bank holder = midBank();
        Bank.HeldBooks held = holder.heldBooksForSave();
        check("the held books carry both parts", held.homeMortgageBook() == holder.getHomeMortgageBook()
                && held.insuredHomeMortgageBook() == holder.getInsuredHomeMortgageBook() && held.homeMortgageBook() > 0
                && held.insuredHomeMortgageBook() > 0 && held.insuredHomeMortgageBook() < held.homeMortgageBook());
        Bank back = new Bank();
        back.refresh(1, 0, 0, 0, 0, 0);
        back.restoreHeldBooks(held);
        check("...and a bank they are restored over holds them again, and the households' book they are inside",
                back.getHomeMortgageBook() == holder.getHomeMortgageBook()
                        && back.getInsuredHomeMortgageBook() == holder.getInsuredHomeMortgageBook()
                        && back.getHouseholdBook() == holder.getHouseholdBook());
        com.google.gson.Gson gson = new com.google.gson.Gson();
        Bank.HeldBooks viaJson = gson.fromJson(gson.toJson(held), Bank.HeldBooks.class);
        check("...and through the save's JSON", viaJson.homeMortgageBook() == held.homeMortgageBook()
                && viaJson.insuredHomeMortgageBook() == held.insuredHomeMortgageBook() && viaJson.householdBook() == held.householdBook());
        Bank.HeldBooks before = new Bank.HeldBooks(held.deposits(), held.sectorBook(), held.cityBook(), held.householdBook(),
                held.mortgageBook(), held.interimBook(), held.bondBook(), held.loansBySector(), held.interimBySector());
        check("the constructor of the old components holds no home mortgage, and the same of the rest",
                before.homeMortgageBook() == 0 && before.insuredHomeMortgageBook() == 0 && before.householdBook() == held.householdBook()
                        && before.sectorBook() == held.sectorBook() && before.interimBook() == held.interimBook());
        com.google.gson.JsonObject oldRecord = gson.toJsonTree(held).getAsJsonObject();
        oldRecord.remove("homeMortgageBook");
        oldRecord.remove("insuredHomeMortgageBook");
        Bank.HeldBooks fromOldSave = gson.fromJson(oldRecord, Bank.HeldBooks.class);
        check("an old save's record, without the two, reads none and the rest as it was", fromOldSave != null
                && fromOldSave.homeMortgageBook() == 0 && fromOldSave.insuredHomeMortgageBook() == 0
                && fromOldSave.householdBook() == held.householdBook() && fromOldSave.mortgageBook() == held.mortgageBook());
        Bank oldRestored = midBank();
        oldRestored.restoreHeldBooks(fromOldSave);
        check("...and restoring it leaves the bank with none", oldRestored.getHomeMortgageBook() == 0 && oldRestored.getInsuredHomeMortgageBook() == 0);
    }

    /* ======= 14: Real Estate's side of an owned home (slice 4a) ======= */

    /** A founded city with the console quiet while it is built: the narrowest real fixture that has an economy, residential templates, a lender and a bank. */
    static Game reCity(String scratch) {
        java.io.PrintStream was = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            Game g = new Game(GameFiles.scratch(scratch));
            g.newGame();
            return g;
        } finally {
            System.setOut(was);
        }
    }

    static boolean sameBits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** housingCarry() as it was written before it was split into parts: the harness's own copy of the old expression, off the public readers. */
    static double carryAsItWas(Game g, BuildingsTemplate t) {
        EconomyManager em = g.getEconomyManager();
        BuildingManager bm = g.getBuildingManager();
        var re = g.getSectors().realEstate();
        double materials = t.getConstructionMaterials() * Math.max(0, bm.getConstructionMaterialPrice());
        double full = em.housingStructureValue(t) + em.housingLandValue(t);
        if (full <= 0) return 0;
        double[] wage = em.getWageRates();
        double repairBase = em.ownersRepairCost(t, re.key(), bm.nonMaterialCost(t) + materials);
        double payroll = 0;
        for (JobType job : JobType.values()) if (job.ordinal() < wage.length) payroll += t.getJobs(job) * wage[job.ordinal()];
        return repairBase * ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12
                + full * em.getTaxPolicy().effectiveMonthlyPropertyRate(re) + payroll
                + t.getElectricityConsumption() * em.getPowerPriceFor(t)
                + t.getWaterConsumption() * em.getPricePerWaterUnit();
    }

    /** What Real Estate's books and roll read, and what any other sector's do, as the sheets are pushed and the tax charged. */
    record Books(double assessed, double tax, double under, double billed, double expense, double land, double buildings,
                 double assets, double[] valued, double other) {
        boolean sameAs(Books b) {
            return sameBits(assessed, b.assessed) && sameBits(tax, b.tax) && sameBits(under, b.under) && sameBits(billed, b.billed)
                    && sameBits(expense, b.expense) && sameBits(land, b.land) && sameBits(buildings, b.buildings)
                    && sameBits(assets, b.assets) && java.util.Arrays.equals(valued, b.valued) && sameBits(other, b.other);
        }
    }

    static Books booksOf(Game g) {
        EconomyManager em = g.getEconomyManager();
        var re = g.getSectors().realEstate();
        var shop = g.getSectors().retail();
        em.pushBalanceSheetInputs();
        em.chargePropertyTax();
        return new Books(em.getAssessedValue(re), em.getPropertyTaxFor(re), em.propertyTaxUnder(re, em.getTaxPolicy()),
                em.getPropertyTaxCharged(re.key()), re.getPropertyTaxExpense(), re.getLandValue(), re.getBuildingsValue(),
                re.getBalanceSheet().getTotalAssets(), em.getValuedAt(re.key()).clone(),
                em.getAssessedValue(shop) + shop.getLandValue() + shop.getBuildingsValue() + em.getPropertyTaxCharged(shop.key()));
    }

    /** A landlord that counted `before` places and then `places` of them, its closed homes' share the difference. */
    static ham.citybuildersim.sectors.RealEstate landlordThatClosed(double before, double places) {
        var r = new ham.citybuildersim.sectors.RealEstate();
        r.setOwnedHousingCapacity(before);
        r.setOwnedHousingCapacity(places);
        return r;
    }

    static void realEstatesSide() {
        section("14. Real Estate's side: the carry in parts, the homes it no longer owns, the mortgages it prepays, the homes it never sells for money");
        Game g = reCity("home-market-re-side");
        EconomyManager em = g.getEconomyManager();
        BuildingManager bm = g.getBuildingManager();
        var re = g.getSectors().realEstate();
        BusinessDebtManager lender = em.getBusinessDebtManager();
        String RE = re.key();

        List<BuildingsTemplate> homes = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getHousingRecipe() != null && RE.equals(t.getSector())) homes.add(t);
        check("fixture: the catalogue has residential templates of Real Estate's (" + homes.size() + ")", homes.size() >= 4);
        if (homes.size() < 4) return;
        BuildingsTemplate A = homes.get(0), B = homes.get(1), C = homes.get(2);
        // ...a town of some of each: forty, twenty-five and ten buildings more than it was founded with.
        bm.addStack(A, 40, true);
        bm.addStack(B, 25, true);
        bm.addStack(C, 10, true);
        // ...a price for its ground of the order of its structure's (a founded city strikes none before its first month), so that neither half of a home's value hides the other.
        if (!(em.getLandPricePerSqFt() > 0)) em.setLandPricePerSqFt(.002);
        // ...and the prices a founded city has not struck before its first month: a wage for every post, a price for a watt and for a unit of water.
        double[] wage = em.getWageRates();
        if (java.util.Arrays.stream(wage).noneMatch(w -> w > 0)) {
            java.util.Arrays.fill(wage, 3_000);
            em.updateWages(wage, null);
        }
        if (!(em.getPricePerWatt() > 0)) em.setPricePerWatt(.02);
        if (!(em.getPricePerWaterUnit() > 0)) em.setPricePerWaterUnit(.5);
        check("fixture: its ground has a price and a tax rate, and no zone or slope prices it otherwise",
                em.getLandPricePerSqFt() > 0 && em.getTaxPolicy().effectiveMonthlyPropertyRate(re) > 0 && !em.valuesByRelief()
                        && sameBits(em.assessedLandValueOf(re), em.landValueOf(re)));

        /* ---- the carry, in parts ---- */
        int withRepairs = 0, withTax = 0, withPayroll = 0, withPower = 0, withWater = 0;
        boolean sameCarry = true, sameSum = true;
        for (BuildingsTemplate t : homes) {
            EconomyManager.CarryParts p = em.housingCarryParts(t);
            double was = carryAsItWas(g, t);
            sameCarry &= sameBits(em.housingCarry(t), was);
            sameSum &= sameBits(p.total(), was);
            if (p.repairs() > 0) withRepairs++;
            if (p.tax() > 0) withTax++;
            if (p.payroll() > 0) withPayroll++;
            if (p.power() > 0) withPower++;
            if (p.water() > 0) withWater++;
        }
        check("fixture: some template carries each part (repairs " + withRepairs + ", tax " + withTax + ", staff " + withPayroll
                + ", power " + withPower + ", water " + withWater + " of " + homes.size() + ")",
                withRepairs > 0 && withTax > 0 && withPayroll > 0 && withPower > 0 && withWater > 0);
        check("housingCarry() is the old expression to the bit, on every residential template", sameCarry);
        check("...and its five parts add to it to the bit, in its order", sameSum);
        EconomyManager.CarryParts one = em.housingCarryParts(A);
        close("the tax part is the property rate on the structure and its plot", one.tax(),
                (em.housingStructureValue(A) + em.housingLandValue(A)) * em.getTaxPolicy().effectiveMonthlyPropertyRate(re), 1e-12);
        check("a template that is nothing carries nothing", em.housingCarryParts(null).total() == 0 && em.housingCarry(null) == 0);

        /* ---- the homes it no longer owns ---- */
        Books none = booksOf(g);
        em.setHomesHeldElsewhere(t -> 0);
        check("a provider that holds nothing moves no figure, to the bit: the roll, the bill, the sheet, the statement's ground",
                none.sameAs(booksOf(g)) && em.homesHeldElsewhereValue() == 0 && em.propertyTaxOnHomesHeldElsewhere() == 0);
        em.setHomesHeldElsewhere(t -> t.getId() == A.getId() ? Double.NaN : -.5);
        check("...nor one that answers nonsense (NaN, a negative share)", none.sameAs(booksOf(g)));

        final double X = .25;
        em.setHomesHeldElsewhere(t -> t.getId() == A.getId() ? X : 0);
        Books some = booksOf(g);
        double price = bm.getConstructionMaterialPrice(), rate = em.getTaxPolicy().effectiveMonthlyPropertyRate(re);
        double qA = bm.getStack(A).getQuantity();
        double eachA = A.getCashCost() + A.getConstructionMaterials() * price;
        double heldBook = X * qA * eachA, heldSqFt = X * qA * A.getLandSqFt(), heldLand = heldSqFt * em.getLandPricePerSqFt();
        check("fixture: the share is of something (" + qA + " buildings, structure " + heldBook + ", ground " + heldLand + ")", heldBook > 0 && heldLand > 0);
        close("a quarter of one template's homes: the roll falls by that quarter's structure and ground", none.assessed() - some.assessed(), heldBook + heldLand, 1e-9);
        close("...the property tax falls by the rate on it", none.tax() - some.tax(), (heldBook + heldLand) * rate, 1e-9);
        close("...and propertyTaxOnHomesHeldElsewhere() is the tax that fell", em.propertyTaxOnHomesHeldElsewhere(), none.tax() - some.tax(), 1e-9);
        check("...the bill chargePropertyTax() handed Real Estate is the lower one, and the policy preview's roll agrees",
                sameBits(some.billed(), some.tax()) && sameBits(some.expense(), some.tax()) && sameBits(some.under(), some.tax()) && some.tax() < none.tax());
        close("...the sheet's buildings fall by the quarter's structure", none.buildings() - some.buildings(), heldBook, 1e-9);
        close("...its land by the quarter's ground", none.land() - some.land(), heldLand, 1e-9);
        close("...and the assets the lender reads by both", none.assets() - some.assets(), heldBook + heldLand, 1e-9);
        close("...homesHeldElsewhereValue() is both", em.homesHeldElsewhereValue(), heldBook + heldLand, 1e-9);
        close("...the statement's ground in square feet falls by the quarter's", none.valued()[0] - some.valued()[0], heldSqFt, 1e-9);
        close("...and its materials by the quarter's", none.valued()[2] - some.valued()[2], X * qA * A.getConstructionMaterials(), 1e-9);
        check("...the price it was valued at is as it was, and no other sector's figure moved", sameBits(none.valued()[1], some.valued()[1])
                && sameBits(none.valued()[3], some.valued()[3]) && sameBits(none.other(), some.other()));

        double qB = bm.getStack(B).getQuantity(), eachB = B.getCashCost() + B.getConstructionMaterials() * price;
        final double Y = .6;
        em.setHomesHeldElsewhere(t -> t.getId() == A.getId() ? X : t.getId() == B.getId() ? Y : 0);
        Books two = booksOf(g);
        double heldB = Y * qB * (eachB + B.getLandSqFt() * em.getLandPricePerSqFt());
        close("a second template's share adds its own figure and no more", some.assessed() - two.assessed(), heldB, 1e-9);
        close("...to the tax at the same rate", some.tax() - two.tax(), heldB * rate, 1e-9);
        em.setHomesHeldElsewhere(t -> t.getId() == A.getId() ? 7 : 0);
        Books all = booksOf(g);
        close("a share past one is the whole of the template's homes, no more", none.assessed() - all.assessed(), qA * (eachA + A.getLandSqFt() * em.getLandPricePerSqFt()), 1e-9);
        em.setHomesHeldElsewhere(null);
        check("with no provider again every figure is as it was, to the bit", none.sameAs(booksOf(g)) && em.homesHeldElsewhereValue() == 0);

        /* ---- the mortgages it prepays ---- */
        var shop = g.getSectors().retail();
        Mortgage m1 = lender.issueMortgage(RE, 100_000, g.getMonth());
        Mortgage m2 = lender.issueMortgage(RE, 300_000, g.getMonth());
        Mortgage stranger = lender.issueMortgage(shop.key(), 200_000, g.getMonth());
        BusinessLoan bullet = lender.issueLoan(RE, 80_000, g.getMonth());
        InterimLoan interim = new InterimLoan(RE, 60_000, BusinessDebtManager.LOAN_TERM_MONTHS, g.getMonth(), .06);
        lender.getLoans().add(interim);
        double owed1 = m1.getOutstandingPrincipal(), owed2 = m2.getOutstandingPrincipal(), owed = owed1 + owed2;
        check("fixture: two mortgages of different sizes, a bullet loan, an interim loan and another sector's mortgage",
                owed1 > 0 && owed2 > 2 * owed1 && bullet.getOutstandingPrincipal() > 0 && interim.getOutstandingPrincipal() > 0
                        && stranger.getOutstandingPrincipal() > 0 && lender.getMortgageCount(RE) == 2);
        double mortgagesBefore = lender.getMortgagePrincipal(RE), totalBefore = lender.getPrincipal(RE);
        close("fixture: the sector's mortgages are those two", mortgagesBefore, owed, 1e-12);
        for (double nonsense : new double[] { 0, -5, Double.NaN }) {
            double cash0 = em.getSectorCash(RE), repaid0 = lender.getRepaidThisMonth();
            check("an ask of " + nonsense + " pays nothing and moves nothing", em.prepayMortgagesFromCash(RE, nonsense) == 0
                    && sameBits(m1.getOutstandingPrincipal(), owed1) && sameBits(m2.getOutstandingPrincipal(), owed2)
                    && sameBits(em.getSectorCash(RE), cash0) && sameBits(lender.getRepaidThisMonth(), repaid0));
        }
        double ask = .4 * mortgagesBefore, keep = 1 - ask / mortgagesBefore;
        double rate1 = m1.getAnnualRate(), pay1 = m1.getMonthlyPayment();
        int left1 = m1.getAmortizationLeft(), term1 = m1.getRemainingMonths();
        double bulletBefore = bullet.getOutstandingPrincipal(), interimBefore = interim.getOutstandingPrincipal(), strangerBefore = stranger.getOutstandingPrincipal();
        double cashBefore = em.getSectorCash(RE), repaidBefore = lender.getRepaidThisMonth(), repaidSectorBefore = lender.getRepaidThisMonth(RE);
        double mortgageRepaidBefore = lender.getMortgageRepaidThisMonth(RE), movedBefore = lender.debtMovedByKind(RE)[BusinessDebtManager.REPAID][2];
        double paid = em.prepayMortgagesFromCash(RE, ask);
        close("a prepayment of two fifths pays what was asked", paid, ask, 1e-12);
        close("...pro rata: the small mortgage keeps three fifths", m1.getOutstandingPrincipal(), owed1 * keep, 1e-12);
        close("...and the large mortgage keeps three fifths", m2.getOutstandingPrincipal(), owed2 * keep, 1e-12);
        close("...the sector's mortgages fell by it", mortgagesBefore - lender.getMortgagePrincipal(RE), paid, 1e-9);
        close("...and its whole debt by it and no more", totalBefore - lender.getPrincipal(RE), paid, 1e-9);
        check("...the bullet loan, the interim loan and another sector's mortgage are as they were, to the bit",
                sameBits(bullet.getOutstandingPrincipal(), bulletBefore) && sameBits(interim.getOutstandingPrincipal(), interimBefore)
                        && sameBits(stranger.getOutstandingPrincipal(), strangerBefore));
        check("...each mortgage keeps its insurance, its rate, its amortization and its term",
                m1.isInsured() && m2.isInsured() && sameBits(m1.getAnnualRate(), rate1) && m1.getAmortizationLeft() == left1
                        && m1.getRemainingMonths() == term1 && lender.getMortgageCount(RE) == 2);
        close("...and its next payment is struck on what is left of it", m1.getMonthlyPayment(), pay1 * keep, 1e-12);
        close("the sector's cash fell by exactly what was paid", cashBefore - em.getSectorCash(RE), paid, 1e-9);
        close("the month's repayments, which the bank settles, rose by exactly it", lender.getRepaidThisMonth() - repaidBefore, paid, 1e-9);
        close("...and the sector's own", lender.getRepaidThisMonth(RE) - repaidSectorBefore, paid, 1e-9);
        close("...and the mortgage principal the month repaid", lender.getMortgageRepaidThisMonth(RE) - mortgageRepaidBefore, paid, 1e-9);
        close("...and the debt's kinds count it repaid as mortgage", lender.debtMovedByKind(RE)[BusinessDebtManager.REPAID][2] - movedBefore, paid, 1e-9);
        Bank bank = g.getBank();
        double bankBefore = bank.getCash();
        bank.takeRepayment(lender.getRepaidThisMonth() - repaidBefore);   // the settle: Game hands the bank getRepaidThisMonth()
        close("...so the bank's settle takes exactly it: its cash rose by the sector's fall", bank.getCash() - bankBefore, cashBefore - em.getSectorCash(RE), 1e-9);

        // ---- the sale that goes with it: homes leave the owned capacity, and the closed homes' share must not count the paid-off debt
        em.updateHousing();
        double capacity0 = re.getOwnedHousingCapacity(), debt0 = lender.getPrincipal(RE);
        check("fixture: the landlord counted its places and owes, and nothing of it is a closed home's", capacity0 > 0 && debt0 > 0 && re.strandedDebtShare() == 0);
        var inventory = bm.getHousingInventory();
        var door = new HousingInventory.Key(A.getId(), A.getHousingRecipe().mix().get(0).id());
        double sold = Math.min(5, inventory.vacant(door, HousingInventory.Owner.REAL_ESTATE));
        check("fixture: the landlord has homes of that class to sell (" + sold + ")", sold >= 1);
        inventory.transfer(door, HousingInventory.Owner.REAL_ESTATE, HousingInventory.Owner.HOUSEHOLD, sold, 0);
        double soldCapacity = capacity0 - inventory.ownedCapacity(HousingInventory.Owner.REAL_ESTATE, true);
        check("a sale takes the places out of the capacity the inventory counts for Real Estate (" + soldCapacity + " of " + capacity0 + ")", soldCapacity > 0);
        double attributed = debt0 * soldCapacity / capacity0;
        double prepaid = em.prepayMortgagesFromCash(RE, attributed);
        close("...and the sold homes' share of what it owes is paid off its mortgages", prepaid, attributed, 1e-9);
        re.homesSold(soldCapacity, debt0, lender.getPrincipal(RE));
        close("homesSold() moves the baseline the monthly count is made against by the places sold", re.getOwnedHousingCapacity(), capacity0 - soldCapacity, 1e-12);
        check("...and nothing is stranded by a debt that was paid", re.strandedDebtShare() == 0);
        em.updateHousing();
        check("the next monthly count finds nothing more to move: the share is still nothing", re.strandedDebtShare() == 0);
        close("...and its count is the inventory's", re.getOwnedHousingCapacity(), inventory.ownedCapacity(HousingInventory.Owner.REAL_ESTATE, true), 1e-12);

        // ---- the cap: more than is owed pays what is owed, and the loans that are not mortgages stay
        double mortgagesLeft = lender.getMortgagePrincipal(RE);
        double cashMid = em.getSectorCash(RE);
        double rest = em.prepayMortgagesFromCash(RE, 1e15);
        close("an ask past what the mortgages owe pays what they owe", rest, mortgagesLeft, 1e-12);
        check("...they are paid off and closed, and the bullet loan, the interim loan and the stranger's mortgage are still there untouched",
                lender.getMortgageCount(RE) == 0 && lender.getMortgagePrincipal(RE) == 0
                        && sameBits(bullet.getOutstandingPrincipal(), bulletBefore) && sameBits(interim.getOutstandingPrincipal(), interimBefore)
                        && sameBits(stranger.getOutstandingPrincipal(), strangerBefore) && lender.getLoans().contains(bullet) && lender.getLoans().contains(interim));
        close("...and the cash that left is that, no more", cashMid - em.getSectorCash(RE), rest, 1e-9);
        double cashNone = em.getSectorCash(RE), repaidNone = lender.getRepaidThisMonth();
        check("with no mortgage left, 0 and nothing moves", em.prepayMortgagesFromCash(RE, 5_000) == 0
                && sameBits(em.getSectorCash(RE), cashNone) && sameBits(lender.getRepaidThisMonth(), repaidNone));

        /* ---- the closed homes' share, from the arithmetic on its own: a fifth of a thousand owed is closed homes', then two fifths of the places are sold ---- */
        double D = 1000, before = 1000, places = 800, soldPlaces = 320;
        var withCall = landlordThatClosed(before, places);
        var withoutCall = landlordThatClosed(before, places);
        double stranded0 = withCall.strandedDebtShare();
        close("fixture: a fifth of the debt is the closed homes'", stranded0, (before - places) / before, 1e-12);
        double standing = (1 - stranded0) * D * (places - soldPlaces) / places;     // the standing homes' debt
        double paidOff = (1 - stranded0) * D * soldPlaces / places;                 // the sold homes' own debt
        withCall.homesSold(soldPlaces, D, D - paidOff);
        withCall.setOwnedHousingCapacity(places - soldPlaces);
        withoutCall.setOwnedHousingCapacity(places - soldPlaces);
        close("homes sold and their debt paid: what is stranded after is what was stranded before", withCall.strandedDebtShare() * (D - paidOff), stranded0 * D, 1e-12);
        close("...so the standing homes still carry their own debt", (1 - withCall.strandedDebtShare()) * (D - paidOff), standing, 1e-12);
        check("...where the count alone would have called the sold places closed, and stranded more than there was",
                withoutCall.strandedDebtShare() * (D - paidOff) > stranded0 * D * 1.5);
        var unpaid = landlordThatClosed(before, places);
        var counted = landlordThatClosed(before, places);
        unpaid.homesSold(soldPlaces, D, D);
        counted.setOwnedHousingCapacity(places - soldPlaces);
        close("a sale with nothing prepaid strands the sold homes' debt, as the monthly count does", unpaid.strandedDebtShare(), counted.strandedDebtShare(), 1e-12);
        var cleared = landlordThatClosed(before, places);
        cleared.homesSold(soldPlaces, D, 0);
        check("a sale that pays off everything it owed leaves nothing stranded", cleared.strandedDebtShare() == 0);
        var idle = landlordThatClosed(before, places);
        idle.homesSold(0, D, D / 2);
        close("no places sold, no change", idle.strandedDebtShare(), stranded0, 1e-12);

        /* ---- no home is retired for money ---- */
        // the fixture CAUSES the condition that sells one today: doors to spare, the losing months run, a lot more room than the people need
        re.setSegments(1_000_000, 1_000_000, 0, 0, 0, 0);
        BusinessInvestment plans = g.getBusinessInvestment();
        plans.restoreLossMonths(java.util.Map.of(RE, BusinessInvestment.DISTRESS_LOSS_MONTHS + 1));
        plans.restoreOperatingLossMonths(java.util.Map.of(RE, BusinessInvestment.DISTRESS_LOSS_MONTHS + 1));
        double demand = 100, capacity = 1e9;
        var spare = plans.planRetirement(re, demand, capacity, 0);
        var distress = plans.planDistressRetirement(re, -1_000_000, 0);
        check("fixture: with nothing wired, the landlord's spare-capacity rule would sell a home (" + spare.reason + ")",
                spare.build && spare.template != null && spare.template.getHousingRecipe() != null && spare.quantity > 0);
        check("...and its distress rule would too (" + distress.reason + ")",
                distress.build && distress.template != null && distress.template.getHousingRecipe() != null && distress.quantity > 0);
        boolean anyMay = false, allMayMoney = true;
        for (BuildingsTemplate t : homes) {
            anyMay |= re.mayRetire(t);
            allMayMoney &= em.mayRetireForMoney(t);
        }
        check("...every gate says so: a landlord may retire one, and the funnel lets a home be retired for money", anyMay && allMayMoney);
        em.setHomesHeldElsewhere(t -> 0);
        boolean noneMay = true, noneLimit = true, noneForMoney = true;
        for (BuildingsTemplate t : homes) {
            noneMay &= !re.mayRetire(t);
            noneLimit &= re.limitSpareRetirement(t, 5, 0) == 0;
            noneForMoney &= !em.mayRetireForMoney(t);
        }
        check("wired, no residential template may be retired by the landlord's rule", noneMay);
        check("...no quantity of one is left to a rule that asks to limit it", noneLimit);
        check("...and the funnel every rule's decision goes through (Game.retire()) refuses every one", noneForMoney);
        var spareAfter = plans.planRetirement(re, demand, capacity, 0);
        var distressAfter = plans.planDistressRetirement(re, -1_000_000, 0);
        check("...so the spare-capacity rule plans none (" + spareAfter.reason + ")", !spareAfter.build);
        check("...and the distress rule plans none (" + distressAfter.reason + ")", !distressAfter.build);
        BuildingsTemplate shopTemplate = null;
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getHousingRecipe() == null && shop.key().equals(t.getSector())) { shopTemplate = t; break; }
        check("...while a building that is not a home is as retirable as it was", shopTemplate != null && em.mayRetireForMoney(shopTemplate));
        em.setHomesHeldElsewhere(null);
        check("unwired again, the landlord may sell as before", re.mayRetire(spare.template) && em.mayRetireForMoney(spare.template));
    }
}
