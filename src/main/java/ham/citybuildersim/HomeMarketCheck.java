package ham.citybuildersim;

import ham.citybuildersim.CreditRules.Dial;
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
import ham.citybuildersim.HousingInventory.Key;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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
 *  15. (slice 4b1) UNIT CHARGES: each part of a structure's carry (tax, repairs, staff, power, water) is charged once, to a home, a title,
 *      Real Estate or the facility; the tax is the per-home part of what Real Estate's roll no longer carries.
 *  16. V_L AND THE QUOTE: V_L is the capital at the anchor, full occupancy and the neutral rate and moves with the ask, the occupancy and
 *      the policy rate; the quote steps stickily; Real Estate lists only above its reserve (its value let, or what another costs while no more
 *      than the natural share stands empty over the year: HO1-G), at the pace, never past its stock.
 *  17. ONE CLOSING: titles once, cash conserved to the cent, the premium financed and paid once, Real Estate's debt prepaid first, the
 *      position's fields; a partial sale, the last home of a class, a refusal that changes nothing, a seller that cannot fund its sale.
 *  18. COHORTS: an estate's, an outbound's and a default's intake, accrual, a sale with the claims in priority, the insured shortfall
 *      claimed and the uninsured written off, the nets; Real Estate buys under V_L with spare cash only and never bids on its own.
 *  19. THE COMMON ACCOUNT: s from the first sale up and down, the parking surplus drawn first, an unpaid fee the call, no owner no bill.
 *  20. THE SAVE: an exact round trip and its refusals, redenominate, count scaling, a month with no trade.
 *  21. (slice 4b2) A TENANT GROUP BUYS THE HOME IT RENTS: its own occupied listing, titles occupied by the household and no vacancy consumed; a group the
 *      cash test refuses at the full fee, though GDS passes at half of it, keeps renting.
 *  22. OUTSIDE BUYERS, NO SECOND HOME, SHUT OUT: an unhoused or other-class buyer consumes a vacant listing and not a tenant's; a cell at its wanted
 *      share seeks none and owners never pass it; a shut-out share seeks nothing; only working and retired cells search.
 *  23. THE QUALIFYING THRESHOLDS FROM BOTH SIDES: savings by down payment tier, GDS, TDS and the cash test each a hair under and over, and a live
 *      cell's masses at the line.
 *  24. ROOM, FUNDING AND THE QUOTE: the bank's room 0 stops its closings and only those, Real Estate's funding caps its sales; the quote rises on
 *      unmet funded demand and falls with unsold asks; a month with no trade keeps the last price.
 *  25. EQUIVALENCE AND SCALING: two identical cells buy what one of their sum does, in any order; a thousand times the households is a thousand
 *      times the purchases in the same rows.
 *  26. (slice 4c) THE MONTH, LIVE: the owners' bills at the settlement and their arrears, the books and the audit in balance every month of a
 *      live city, a starved cell's defaults.
 *  27. OWNERS AND THE RENTERS' CLEARING: a buyer's rent ends and its lease shrinks, the titles hold, owners are housed and park on their rights.
 *  28. SAVE AND LOAD, LIVE: the same city reloaded plays the next month and the next bill identically, the first allocation after a load included.
 *  29. (slice 4d) THE MARKET'S COST: cohorts sell in LOTS (a class lists at most kinds x steps of the asking age), the month's closings are applied in aggregate
 *      (counted: positions, title moves, one settlement a cohort) and agree to the cent with closing the asks one by one, refusals included.
 *  30. (slice 4e) THE QUOTE WAITS AT THE LENDER'S VALUE: a class nobody can afford does not decay to nothing, a class Real Estate does not list still
 *      registers funded demand and comes to market, and shadows and lots take no place from a home for sale.
 *  31. REAL ESTATE'S CASH FLOW: the lines that explain a home sold and a home bought leave nothing unaccounted for over sixty-six live months.
 *  32. A HOME WAITING FOR A BUYER STILL OWES ITS LOAN: the bank's book carries it and no month leaves its equity unexplained; the bills Real
 *      Estate paid for the owners pay no sales tax again.
 *  33. A HOME A FAMILY OWNS IS NOT THE LANDLORDS' TO SELL TO THE CITY: a buy-out reaches the structures Real Estate holds whole, is refused past them in
 *      its words, and no title goes with a building.
 *  34. A MONTH IS CHARGED ONCE: a home newly in default was billed its month and claims what it could not pay, an opening cohort accrues a month, and
 *      a home whose owner left before the bills accrues its month in its cohort.
 *  35. ONE ROOM: the insured and the uninsured draw on the bank's one funding and one leverage room, rationed together and consumed as they close.
 *  36. THE FACILITY'S OWNERS PAY FOR IT: the owners' fees are the shared budget and the management less the bays' receipts, the pool's unpaid call is
 *      billed and paid, and nothing gathers that nobody can be billed for.
 *  37. A TITLE IS ITS HOME AND ITS WEIGHT OF THE FACILITY: the titles of a project are its whole capital, a project sold out leaves Real Estate
 *      nothing of it, and the mortgages its titles secured are repaid with it.
 *  38. WHAT A MANAGER DOES IS ITS SALE, WHAT IT PAYS ON FOR AN OWNER IS NOT: the sales tax on the one, none on the other.
 *  39. WHAT EACH LOAN PAYS: the loans of one month, kind, posted rate and amortization are one contract and no others are merged; held with any others
 *      each keeps its own schedule, renewal and last payment to the bit, and the sum of them is the exact debt; what is unpaid stands beside it, at its rate.
 *  40. A HOME DESTROYED: the titles of a structure lost go with it, whoever held them; the lot and what the owner has saved pay the loan, and it owes the
 *      rest as it did, on no home: the same contract, paid, left behind, or defaulted on as the loan of a home is, the bank's loss only then.
 *  41. WHAT IS COMMON IS SHARED OVER WHAT STANDS: a project's account and its facility hold the titles' share the moment a structure is completed, taken
 *      down or lost or a remnant changes hands; the bill, and the city that loads, have it with nobody buying.
 *  42. THE CHEAP SEARCH IS THE SEARCH (AP11): the regions, the reach, the sharing among tenancies, a default, a month's move and the contracts' arrays
 *      are what the slow forms give, on cells drawn at random; a cell asks once whatever the tenancies it lives in.
 *  43. A HOUSEHOLD LIVES IN ONE HOME: what a cell has over a home a household once its people have moved is sold for it, every kind in its share, and no
 *      cell the market or a save meets owns more; a flatshare is made of renters, so nobody's home moves with it or is sold for it, and a spare home
 *      sold for less than is owed is its sellers' to pay, then to owe. And the budget has what the owners pay: its lines are the journal's, each a month's cash and no other.
 *  44. THE CITY'S LENDING RULES (HO4): the stress test, GDS, TDS, the minimum down payment and the amortization each move the underwriting by their own constant and
 *      no other's, with every rule at its default the underwriting is what the constants gave to the bit, and a city played under them all moved keeps its books, makes
 *      its loans over the amortization it was given and puts down no less than its minimum.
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
        return buyer(gross, takeHome, essentials, otherDebt, 1e10);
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
        /* a house counts its heat in GDS; a fee that holds the heat counts it at FEE_IN_GDS and no heat besides (HomeLoan's arithmetic:
           since PW8 the game's fees hold no power, so HomeMarket gives an apartment its heat as a house's, section 15's "every home's heat") */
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
        double hi = 1e10;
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
        double[][] shared = HomeLoan.allocateDense(requestsOf(tailRegions, households), oneEach);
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
        double[][] one = HomeLoan.allocateDense(base, supply);
        double[] oneTotals = listingTotals(one, 2);
        check("both listings are short of buyers, so the shares are pro rata and a request moves on",
                supply[0] < demandA && supply[1] < demandB && oneTotals[0] > 0 && oneTotals[1] > 0);
        check("no listing sells more than its supply and no request more than it asks", withinSupply(one, supply) && withinQuantity(one, base));
        List<Request> halves = new ArrayList<>();
        for (Request r : base) halves.add(new Request(r.quantity() / 2, r.choices()));
        for (Request r : base) halves.add(new Request(r.quantity() / 2, r.choices()));
        double[] splitTotals = listingTotals(HomeLoan.allocateDense(halves, supply), 2);
        close("one cell cut in two half-quantity requests sells the same of the first listing", splitTotals[0], oneTotals[0], 1e-9);
        close("...and of the second", splitTotals[1], oneTotals[1], 1e-9);
        List<Request> reversed = new ArrayList<>(base);
        Collections.reverse(reversed);
        double[][] back = HomeLoan.allocateDense(reversed, supply);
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
        double[][] bigGot = HomeLoan.allocateDense(big, bigSupply);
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
        double[][] pro = HomeLoan.allocateDense(List.of(new Request(6, new int[]{0}), new Request(2, new int[]{0})), new double[]{4});
        close("two asks of 6 and 2 for 4 get 3 and 1: pro rata (first)", pro[0][0], 3, 1e-12);
        close("...(second)", pro[1][0], 1, 1e-12);
        double[][] fill = HomeLoan.allocateDense(List.of(new Request(6, new int[]{0}), new Request(2, new int[]{0})), new double[]{8});
        check("asks of 6 and 2 for 8 are both filled", fill[0][0] == 6 && fill[1][0] == 2);
        double[][] move = HomeLoan.allocateDense(List.of(new Request(10, new int[]{0, 1})), new double[]{4, 100});
        check("a request whose first choice ran out moves on to its next", move[0][0] == 4 && move[0][1] == 6);
        double[][] bare = HomeLoan.allocateDense(List.of(new Request(10, new int[]{0})), new double[]{4});
        check("a request with nothing left to choose takes only what there was", bare[0][0] == 4);
        double[][] small = HomeLoan.allocateDense(List.of(new Request(3, new int[]{0})), new double[]{100});
        check("a request never takes more than it asked", small[0][0] == 3);
        List<Request> five = new ArrayList<>();
        for (int i = 0; i < 5; i++) five.add(new Request(1, new int[]{0, 1, 2, 3, 4}));
        double[][] chain = HomeLoan.allocateDense(five, new double[]{1, 1, 1, 1, 1});
        boolean evenly = true;
        for (double[] row : chain) evenly &= Math.abs(sum(row) - 1) <= 1e-9;
        check("five asks for five homes in five rounds sell every home, one to each", evenly
                && Math.abs(sum(listingTotals(chain, 5)) - 5) <= 1e-9 && withinSupply(chain, new double[]{1, 1, 1, 1, 1}));
        double[][] nothing = HomeLoan.allocateDense(List.of(new Request(5, new int[]{7, -1})), new double[]{3});
        check("a choice that is no listing is skipped", nothing[0][0] == 0);
        double[][] sparse = HomeLoan.allocate(base, supply);
        boolean aligned = sparse.length == base.size(), sameFigures = true;
        for (int i = 0; aligned && i < sparse.length; i++) {
            aligned &= sparse[i].length == base.get(i).choices().length;
            for (int j = 0; aligned && j < sparse[i].length; j++) sameFigures &= sparse[i][j] == one[i][base.get(i).choices()[j]];
        }
        check("allocate gives each request one figure per choice of its own (not a requests x listings matrix), the same to the bit as the matrix it is read into", aligned && sameFigures);

        positionsFollowHouseholds();
        death();
        leaving();
        countScaling();
        saveRestoreAndCensus();
        bankHomeBook();
        realEstatesSide();
        unitCharges();
        lenderValue();
        closing();
        cohorts();
        commonAccount();
        saveAndScale();
        tenants();
        outsiders();
        thresholds();
        marketMoves();
        equivalence();
        liveMonths();
        ownersAndTheClearing();
        saveAndLoadLive();
        marketCost();
        quoteWaits();
        homesInTheBooks();
        loansWaitingForABuyer();
        notTheLandlordsToSell();
        aMonthOnce();
        oneRoom();
        theFacilitysOwners();
        aTitlesCapital();
        theManagersService();
        whatEachLoanPays();
        homesBurn();
        theSharesFollowTheStructures();
        theCheapSearch();
        oneHomeAHousehold();
        flatshares();
        theCitysLendingRules();
        ownersThroughLife();

        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed.");
        System.exit(fails > 0 ? 1 : 0);
    }

    /* ======= 45: owners through life (HO2) ======= */

    /** The share of the established who retire, and of the young who turn 35, in the months section 45 moves a stage: half, so the homes that move are plain to count. */
    static final double STAGE_SHARE = .5;
    /** The factor section 45 lifts a door's quote by to put it past what anyone can pay. */
    static final double LIFT = 1e3;
    /** The share of the least owed on a home of a class that section 45 sets the class's quote to, so every owner of the class is under water. */
    static final double UNDER = .5;
    /** ...and the share it sets it to for a home just under water (REV-HO2 3): the equity lost is a sliver of the savings, so the buyer's test alone would still pass and the guard alone keeps them. */
    static final double EDGE = .99;
    /** The factors section 45 tries, of a door's quote, for the price it lists the traders' door at alone (REV-HO2 1): the first that some but not all of those who passed at the quote can pay. */
    static final double[] DEAR = {1.25, 1.5, 2, 3, 4, 6};
    /** ...and how far past one home a household a filler position takes the cell of the first traders' group reckoned (REV-HO2's delta), so the books cannot hold what it bought. */
    static final double BOOKS_OVER = 1e-3;

    static String f5(double v) { return String.format("%.5f", v); }

    /**
     * What a month of stage movers showed the market, captured as it ran by hooks on two lists the model clears as it takes them (the balance's
     * stage moves, the market's trader searches: private to the model, so set by reflection, and the model's own code runs untouched).
     */
    static final class LifeLog {
        /** The homes the movers brought, by the cell and the class (HouseholdBalance.takeStageMoves()), of the cells the market weighs (a take-home and a door to choose). */
        final Map<String, java.util.TreeMap<HomeKey, Double>> moved = new java.util.LinkedHashMap<>();
        /** The door each of those cells would choose as the market read it. */
        final Map<String, Key> door = new java.util.LinkedHashMap<>();
        /** The trader searches the market built from them. */
        final List<HomeMarket.Search> searches = new ArrayList<>();
        /** The homes brought in all; of them in classes of more bedrooms than their cell's door, of fewer, in the door's own class, and under water (the class's quote not over what is owed on a home). */
        double brought, above, below, inDoor, under;
        /** REV-HO2 3: what each cell's own search sought (searches(): its first buyers) as the trades began, and, of the cells that traded, as their last trader search was put up. */
        final Map<String, Double> ownBefore = new java.util.LinkedHashMap<>(), ownAfter = new java.util.LinkedHashMap<>();

        static double seekers(List<HomeMarket.Search> searches, String cell) {
            double t = 0;
            for (HomeMarket.Search s : searches) if (s.cell().equals(cell)) for (HomeMarket.Group gr : s.groups()) t += gr.seekers();
            return t;
        }

        void take(Game g, Map<String, java.util.TreeMap<HomeKey, Double>> in) {
            HomeMarket hm = marketOf(g);
            HouseholdBalance b = g.getHouseholdBalance();
            Map<Key, HomeMarket.Info> infos = hm.infos(g);
            Map<Key, Double> quote = new java.util.HashMap<>();
            for (HomeMarket.ClassRow r : hm.snapshot().classes) quote.put(new Key(r.recipe, r.dwelling), r.quote);
            for (Map.Entry<String, java.util.TreeMap<HomeKey, Double>> e : in.entrySet()) {
                Household c = b.cellByKey(e.getKey());
                if (c == null || c.isEmpty() || !(c.disposable() > 0)) continue;
                HomeMarket.Info best = hm.chosen(g, infos, c);
                if (best == null) continue;
                moved.put(e.getKey(), new java.util.TreeMap<>(e.getValue()));
                door.put(e.getKey(), best.key);
                int wants = best.stock.dwelling().bedrooms();
                for (Map.Entry<HomeKey, Double> k : e.getValue().entrySet()) {
                    double homes = k.getValue();
                    brought += homes;
                    HomeMarket.Info own = infos.get(new Key(k.getKey().recipe(), k.getKey().dwelling()));
                    if (own == null) continue;
                    int has = own.stock.dwelling().bedrooms();
                    if (own.key.equals(best.key)) inDoor += homes;
                    if (has > wants) above += homes;
                    else if (has < wants) below += homes;
                    HomePosition p = c.homes.get(k.getKey());
                    Double q = quote.get(own.key);
                    if (p != null && p.homes > 0 && q != null && !(q > p.owed() / p.homes)) under += homes;
                }
            }
        }

        /** The homes a cell's traders sought: the seekers of its trader searches. */
        double sought(String cell) {
            double t = 0;
            for (HomeMarket.Search s : searches) if (s.cell().equals(cell)) for (HomeMarket.Group gr : s.groups()) t += gr.seekers();
            return t;
        }

        double inClass(String cell, Key key) {
            double t = 0;
            java.util.TreeMap<HomeKey, Double> m = moved.get(cell);
            if (m != null) for (Map.Entry<HomeKey, Double> e : m.entrySet()) if (e.getKey().recipe() == key.recipe() && e.getKey().dwelling().equals(key.dwelling())) t += e.getValue();
            return t;
        }
    }

    static void hookField(Object o, String name, Object value) {
        try {
            java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(o, value);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    static LifeLog watch(Game g) {
        LifeLog log = new LifeLog();
        HomeMarket hm = marketOf(g);
        hookField(g.getHouseholdBalance(), "stageMoved", new java.util.LinkedHashMap<String, java.util.TreeMap<HomeKey, Double>>() {
            @Override public void clear() {
                if (!isEmpty()) {
                    for (HomeMarket.Search s : hm.searches(g)) log.ownBefore.merge(s.cell(), LifeLog.seekers(List.of(s), s.cell()), Double::sum);
                    log.take(g, this);
                }
                super.clear();
            }
        });
        hookField(hm, "traderSearches", new ArrayList<HomeMarket.Search>() {
            @Override public void clear() { log.searches.addAll(this); super.clear(); }
            @Override public boolean add(HomeMarket.Search s) { boolean r = super.add(s); log.ownAfter.put(s.cell(), LifeLog.seekers(hm.searches(g), s.cell())); return r; }
        });
        return log;
    }

    /** One month played and its money audited: every month section 45 plays is held to the audit. */
    static void lifeMonth(Game g, String why) {
        ParkingCheck.play(g, 0);
        audited(g, why);
    }

    /** One month of the stage flows asked, set right before it (the month's own demographics strike the next month's after the market). */
    static LifeLog stageMonth(Game g, double retire, double ageUp, String why) {
        LifeLog log = watch(g);
        g.getHouseholdBalance().setFlows(0, 0, 0, 0, 0, 0, 0, retire, ageUp);
        lifeMonth(g, why);
        return log;
    }

    /**
     * The live village at the start of section 45: buying on, a pension paid (the founding opens it at zero, OP1, so its retired would have no
     * take-home, and a cell without one neither buys nor trades as the market reads it), its working cells given the cash to buy what the village
     * has vacant, and months played until its owners are in the cells' positions.
     */
    static Game lifeVillage(String label) {
        Game g = ownerVillage(label, VACANT_BLOCKS);
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(true);
        g.getEconomyManager().getTaxPolicy().setPensionReplacement(SocialSecurity.DEFAULT_PENSION_REPLACEMENT);
        for (int m = 0; m < 3; m++) lifeMonth(g, "the village, month " + (m + 1));
        HouseholdBalance b = g.getHouseholdBalance();
        for (Household c : b.cells()) if (c instanceof WorkingHousehold && c.households() > 3) b.receiveCash(c.key(), c.households() * 6 * cheapestQuote);
        bankRoom(g, 20e3 * cheapestQuote);
        for (int m = 3; m < 7; m++) lifeMonth(g, "the village, month " + (m + 1));
        // REV-HO2 2: the village's own stage movers traded as they bought, their old homes listed from the next month; each case starts with
        // none of them for sale, so what it puts up is its own: sold here to the rich cell through the market's own close
        for (int k = 0; k < 50 && tradeLeft(hm) > 0; k++)
            for (HomeMarket.Listing l : hm.list(g, hm.infos(g))) if (l.cohort != null && l.cohort.kind == HomeMarket.Kind.TRADE && l.left > 0) { hm.close(g, l, l.left, richCell, 0); break; }
        return g;
    }

    static int bedroomsOf(Map<Key, HomeMarket.Info> infos, HomeKey k) {
        HomeMarket.Info i = infos.get(new Key(k.recipe(), k.dwelling()));
        return i == null ? -1 : i.stock.dwelling().bedrooms();
    }

    /** A cell holding homes, the cell its movers go to, one class held (its bedrooms and homes) and the bedrooms the new cell's door has. */
    record Premise(Household from, Household to, HomeKey held, int has, int wants, double homes) { }

    /**
     * The village's own premise of a stage move, found and not made: of the established cells (down: they retire to the retired cells of their
     * tier, every one of which must choose fewer bedrooms than the class) or of the young (up: they move to the established cell of their
     * shape and tier, which chooses more), the class held in the most homes whose bedrooms the door of the cell it moves to differs from the right way.
     */
    static Premise premiseOf(Game g, boolean up) {
        HomeMarket hm = marketOf(g);
        Map<Key, HomeMarket.Info> infos = hm.infos(g);
        HouseholdBalance b = g.getHouseholdBalance();
        Premise best = null;
        for (Household from : b.cells()) {
            if (!(from instanceof WorkingHousehold w) || !(from.households() > 0) || (w.stage() == AdultStage.YOUNG) != up) continue;
            Household to = null;
            int wants = Integer.MIN_VALUE;
            for (Household t : b.cells()) {
                boolean counterpart = up ? t instanceof WorkingHousehold e && e.stage() == AdultStage.ESTABLISHED && e.shape() == w.shape() && e.tier() == w.tier()
                        : t instanceof RetiredHousehold r && r.formerTier() == w.tier();
                if (!counterpart || !(t.households() > 0)) continue;
                HomeMarket.Info door = hm.chosen(g, infos, t);
                if (door == null) continue;
                int br = door.stock.dwelling().bedrooms();
                if (to == null || br > wants) { to = t; wants = br; }
            }
            if (to == null) continue;
            for (Map.Entry<HomeKey, HomePosition> e : from.homes.entrySet()) {
                if (e.getKey().lost() || !(e.getValue().homes > 0)) continue;
                int has = bedroomsOf(infos, e.getKey());
                double homes = e.getValue().homes * from.households();
                if (has < 0 || (up ? !(wants > has) : !(wants < has))) continue;
                if (best == null || homes > best.homes) best = new Premise(from, to, e.getKey(), has, wants, homes);
            }
        }
        return best;
    }

    /** What the traders' searches of a month would buy of the market as it stands after it: how many asks, their homes, and how many are outside the bedrooms the search was built to look at, and how many searches stand on a class their cell brought. */
    record Asked(int searches, int asks, double homes, int outside, int tied, int downAsks, int upAsks) { }

    static Asked tradersAsk(Game g, LifeLog log) {
        HomeMarket hm = marketOf(g);
        HomeMarket.MonthContext mc = new HomeMarket.MonthContext(g, hm.infos(g));
        List<HomeMarket.Listing> ls = hm.list(mc);
        int asks = 0, outside = 0, tied = 0, downAsks = 0, upAsks = 0;
        double homes = 0;
        for (HomeMarket.Search s : log.searches) {
            for (HomeMarket.Purchase p : hm.search(mc, ls, List.of(s))) {
                int br = mc.infos.get(ls.get(p.listing()).key).stock.dwelling().bedrooms();
                asks++; homes += p.quantity();
                if (s.most() < Integer.MAX_VALUE) downAsks++; else upAsks++;
                if (br < s.fewest() || br > s.most()) outside++;
            }
            boolean any = s.fewest() == 0 && s.most() == Integer.MAX_VALUE;     // a home that does not suit looks at every door
            int own = s.most() == Integer.MAX_VALUE ? s.fewest() - 1 : s.most() + 1;
            boolean on = any;
            java.util.TreeMap<HomeKey, Double> m = log.moved.get(s.cell());
            if (m != null) for (HomeKey k : m.keySet()) on |= bedroomsOf(mc.infos, k) == own;
            if (on) tied++;
        }
        return new Asked(log.searches.size(), asks, homes, outside, tied, downAsks, upAsks);
    }

    /** Homes of the TRADE kind still for sale, of every cell and class. */
    static double tradeLeft(HomeMarket hm) {
        double t = 0;
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.TRADE) t += c.homes;
        return t;
    }

    static void ownersThroughLife() {
        section("45. owners through life (HO2): the home a stage's movers bring is weighed against the door the new stage would choose");
        Game base = lifeVillage("ho2-life");
        check("fixture: the village has owners in its cells' positions after the buying months (" + f5(base.getHouseholdBalance().ownerHouseholds()) + " households), and none of its own trades for sale",
                base.getHouseholdBalance().ownerHouseholds() > 0 && tradeLeft(marketOf(base)) == 0);
        tradingDown(base);
        tradingUp(base);
        staying(base);
        pastTheirDoor(base);
        slivers(base);
        refusedBooks(base);
        theSale(base);
        theSave(base);
    }

    /**
     * What a month of stage movers left, held to the model's own account of it: its counts against what the movers brought into the cells that
     * buy, each cell's traders against the homes it brought that were not at its door, the sellers' homes sold or still listed, and the
     * traders' searches against the market as it stands (every ask inside the bedrooms its search was built for).
     */
    static Asked tradeMonth(Game g, LifeLog l, String what) {
        HomeMarket hm = marketOf(g);
        double stage = hm.flow(HomeMarket.STAGE_HOMES), up = hm.flow(HomeMarket.TRADED_UP), down = hm.flow(HomeMarket.TRADED_DOWN), seek = hm.flow(HomeMarket.TRADERS_SEEKING);
        double closed = hm.closedHomes(5), left = tradeLeft(hm);
        check(what + ": the cells that buy took in " + f5(stage) + " homes, and the market counted each as they saw it (" + f5(l.brought) + " of " + l.moved.size() + " cells)",
                stage > 0 && near(stage, l.brought));
        double bought = hm.flow(HomeMarket.TRADERS_BOUGHT), kept = hm.flow(HomeMarket.TRADERS_KEPT);
        check("...its traders sought " + f5(seek) + " doors, no more than the movers brought: " + f5(bought) + " bought one and " + f5(kept) + " found none and kept their homes (REV-HO2 2)",
                seek > 0 && seek <= stage * (1 + TOL) && bought >= 0 && kept >= 0 && near(bought + kept, seek));
        check("...those who bought put their old homes up as they bought, and they alone: traded up " + f5(up) + " and down " + f5(down) + ", the two together the doors bought",
                near(up + down, bought));
        check("...and no more down than the homes it brought of more bedrooms than the door its cell would choose (" + f5(l.above) + ")", down <= l.above * (1 + TOL));
        double sought = 0;
        boolean cells = true;
        for (String cell : l.moved.keySet()) {
            double traded = l.sought(cell), brought = 0;
            for (double v : l.moved.get(cell).values()) brought += v;
            cells &= traded <= (brought - l.inClass(cell, l.door.get(cell))) * (1 + TOL) + TOL;
            sought += traded;
        }
        check("...no cell put up homes of the class its stage would choose: each cell's traders are within its movers' homes at other doors (" + f5(l.inDoor) + " stayed at the door, "
                + f5(stage - seek) + " kept in all)", cells && l.inDoor > 0 && stage > seek && near(sought, seek));
        boolean ofMovers = true;
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.TRADE) ofMovers &= l.inClass(c.cell, c.key()) > 0;
        check("...their sales: " + f5(closed) + " homes closed by the traders' sellers and " + f5(left) + " still listed, together the homes put up, a listed one of a cell and class the movers brought",
                near(closed + left, up + down) && closed + left > 0 && ofMovers);
        check("...the traders' money: " + f5(hm.flow(HomeMarket.NET_TRADE)) + " came back to the cells for the homes traded, the loans paid first", hm.flow(HomeMarket.NET_TRADE) > 0 || closed == 0);
        // REV-HO2 2 and 3: the traders own their homes until they have bought, so their cell's own search (searches()) seeks no first home for them
        double before = 0, after = 0;
        boolean same = true;
        for (Map.Entry<String, Double> e : l.ownAfter.entrySet()) {
            double was = l.ownBefore.getOrDefault(e.getKey(), 0.0);
            before += was; after += e.getValue();
            same &= near(e.getValue(), was);
        }
        check("...the " + l.ownAfter.size() + " cells whose traders sought seek no more first homes in their own searches for it (" + f5(before) + " as the trades began, " + f5(after)
                + " after): the traders seek in their own", !l.ownAfter.isEmpty() && before > 0 && same);
        Asked a = tradersAsk(g, l);
        check("...its " + a.searches + " trader searches ask " + f5(a.homes) + " homes in " + a.asks + " asks, each at a door inside the bedrooms its search was built for ("
                + a.downAsks + " down, " + a.upAsks + " up), every search standing on a class its cell brought", a.asks > 0 && a.outside == 0 && a.tied == a.searches
                && a.searches > 0);
        return a;
    }

    static void tradingDown(Game base) {
        Game g = reloaded(base, "the established retiring");
        HomeMarket hm = marketOf(g);
        Premise p = premiseOf(g, false);
        check("fixture: an established cell owns homes with more bedrooms than the door its retired cells would choose" + (p == null ? "" : " (" + p.from.key() + ": "
                + f5(p.homes) + " homes of " + p.has + " bedrooms, the door " + p.wants + ")"), p != null);
        LifeLog l = stageMonth(g, STAGE_SHARE, 0, "the month the established retire");
        Asked a = tradeMonth(g, l, "retiring");
        double down = hm.flow(HomeMarket.TRADED_DOWN);
        check("retiring: homes were put up to trade down (" + f5(down) + "), and what those sellers seek is fewer bedrooms than the home they sold (" + a.downAsks + " asks, none outside)",
                down > 0 && a.downAsks > 0 && a.outside == 0);
        double upBack = hm.flow(HomeMarket.TRADED_UP);
        check("...and " + f5(upBack) + " were put up to trade up, only because the village's movers hold a mix of classes: the retirees also brought " + f5(l.below) + " homes of fewer bedrooms than the door", upBack <= 0 || l.below > 0);
    }

    static double tradedUpWhenMoving;

    static void tradingUp(Game base) {
        Game g = reloaded(base, "the young moving up");
        HomeMarket hm = marketOf(g);
        Premise p = premiseOf(g, true);
        check("fixture: a young cell owns homes with fewer bedrooms than the door its established cell would choose" + (p == null ? "" : " (" + p.from.key() + ": "
                + f5(p.homes) + " homes of " + p.has + " bedrooms, the door " + p.wants + ")"), p != null);
        LifeLog l = stageMonth(g, 0, STAGE_SHARE, "the month the young move up");
        Asked a = tradeMonth(g, l, "moving up");
        double up = hm.flow(HomeMarket.TRADED_UP);
        tradedUpWhenMoving = up;
        check("moving up: homes were put up to trade up (" + f5(up) + "), and what those sellers seek is more bedrooms than the home they sold (" + a.upAsks + " asks, none outside)",
                up > 0 && a.upAsks > 0 && a.outside == 0);
    }

    /** The class rows of a market's snapshot, a class's quote set by `to` of its present one. */
    static HomeMarket.Snapshot requoted(HomeMarket hm, java.util.function.ToDoubleFunction<HomeMarket.ClassRow> to) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) r.quote = to.applyAsDouble(r);
        return s;
    }

    static void staying(Game base) {
        // ---- the door past what anyone can pay: the doors the established would choose, lifted, in the month the young move up
        Game g = reloaded(base, "doors lifted");
        HomeMarket hm = marketOf(g);
        HouseholdBalance b = g.getHouseholdBalance();
        Map<Key, HomeMarket.Info> infos = hm.infos(g);
        java.util.Set<Key> doors = new HashSet<>();
        for (Household c : b.cells()) if (c instanceof WorkingHousehold w && w.stage() == AdultStage.ESTABLISHED && c.households() > 0) {
            HomeMarket.Info d = hm.chosen(g, infos, c);
            if (d != null) doors.add(d.key);
        }
        double[] was = {0};
        hm.snapshot().classes.forEach(r -> { if (doors.contains(new Key(r.recipe, r.dwelling))) was[0] += r.quote; });
        hm.restore(requoted(hm, r -> doors.contains(new Key(r.recipe, r.dwelling)) ? r.quote * LIFT : r.quote));
        double lifted = 0;
        for (HomeMarket.ClassRow r : hm.snapshot().classes) if (doors.contains(new Key(r.recipe, r.dwelling))) lifted += r.quote;
        check("fixture: the " + doors.size() + " doors the established would choose are lifted " + LIFT + " times (their quotes " + f5(was[0]) + " to " + f5(lifted)
                + "), where unlifted the same young trade up (" + f5(tradedUpWhenMoving) + ")", doors.size() > 0 && lifted > LIFT * was[0] * (1 - TOL) && tradedUpWhenMoving > 0);
        LifeLog l = stageMonth(g, 0, STAGE_SHARE, "the month the young move up to doors past what anyone can pay");
        double stage = hm.flow(HomeMarket.STAGE_HOMES), up = hm.flow(HomeMarket.TRADED_UP), seek = hm.flow(HomeMarket.TRADERS_SEEKING);
        check("a door past what anyone can pay: the movers' " + f5(stage) + " homes come in and none is put up to trade (" + String.format("%.1e", seek) + " homes against " + f5(tradedUpWhenMoving)
                + " up unlifted): the share of them that can buy a lifted door is nothing, and the homes are kept (" + f5(hm.closedHomes(5)) + " sold, " + f5(tradeLeft(hm)) + " listed)",
                stage > 0 && near(stage, l.brought) && up <= TOL * tradedUpWhenMoving && seek <= TOL * stage && hm.closedHomes(5) <= TOL * stage && tradeLeft(hm) <= TOL * stage);

        // ---- a home worth less than is owed on it: no owner sells to move
        Game w = reloaded(base, "homes under water");
        HomeMarket wm = marketOf(w);
        Map<Key, Double> leastOwed = new java.util.HashMap<>();
        for (Household c : w.getHouseholdBalance().cells())
            for (Map.Entry<HomeKey, HomePosition> e : c.homes.entrySet())
                if (!e.getKey().lost() && e.getValue().homes > 0) leastOwed.merge(new Key(e.getKey().recipe(), e.getKey().dwelling()), e.getValue().owed() / e.getValue().homes, Math::min);
        wm.restore(requoted(wm, r -> leastOwed.containsKey(new Key(r.recipe, r.dwelling)) ? UNDER * leastOwed.get(new Key(r.recipe, r.dwelling)) : r.quote));
        LifeLog u = stageMonth(w, STAGE_SHARE, STAGE_SHARE, "the month the established retire and the young move up, every home worth less than is owed on it");
        check("an owned class's quote under what is owed on it (" + f5(u.under) + " of the " + f5(u.brought) + " homes brought are under water): no home is put up to trade, "
                + f5(wm.flow(HomeMarket.STAGE_HOMES)) + " are kept", u.brought > 0 && near(u.under, u.brought) && near(wm.flow(HomeMarket.STAGE_HOMES), u.brought)
                && wm.flow(HomeMarket.TRADERS_SEEKING) == 0 && wm.flow(HomeMarket.TRADED_UP) == 0 && wm.flow(HomeMarket.TRADED_DOWN) == 0 && wm.closedHomes(5) == 0 && tradeLeft(wm) == 0
                && u.searches.isEmpty());

        // ---- REV-HO2 3: a home just under water, the equity lost a sliver of the savings: the guard alone keeps the owner (at UNDER the test also fails)
        Game e = reloaded(base, "homes just under water");
        HomeMarket em = marketOf(e);
        Map<Key, Double> least = new java.util.HashMap<>();
        for (Household c : e.getHouseholdBalance().cells())
            for (Map.Entry<HomeKey, HomePosition> x : c.homes.entrySet())
                if (!x.getKey().lost() && x.getValue().homes > 0) least.merge(new Key(x.getKey().recipe(), x.getKey().dwelling()), x.getValue().owed() / x.getValue().homes, Math::min);
        em.restore(requoted(em, r -> least.containsKey(new Key(r.recipe, r.dwelling)) ? EDGE * least.get(new Key(r.recipe, r.dwelling)) : r.quote));
        // the savings that would still be left a mover's household of the least-owed cells were the home sold short: the test would not stop them
        double left = Double.NEGATIVE_INFINITY;
        for (Household c : e.getHouseholdBalance().cells())
            for (Map.Entry<HomeKey, HomePosition> x : c.homes.entrySet()) {
                Double lo = least.get(new Key(x.getKey().recipe(), x.getKey().dwelling()));
                if (x.getKey().lost() || !(x.getValue().homes > 0) || lo == null || x.getValue().owed() / x.getValue().homes > lo * (1 + TOL)) continue;
                left = Math.max(left, c.savings() - (1 - EDGE) * lo);
            }
        LifeLog j = stageMonth(e, STAGE_SHARE, STAGE_SHARE, "the month the established retire and the young move up, every home just under water");
        check("a home just under water (its quote " + EDGE + " of the least owed on its class; " + f5(j.under) + " of the " + f5(j.brought) + " homes brought), the shortfall a sliver of savings (as much as "
                + f5(left) + " a household would keep): the guard alone keeps them, none put up and " + f5(em.flow(HomeMarket.STAGE_HOMES)) + " kept",
                j.brought > 0 && near(j.under, j.brought) && left > 0 && near(em.flow(HomeMarket.STAGE_HOMES), j.brought) && em.flow(HomeMarket.TRADERS_SEEKING) == 0
                && em.closedHomes(5) == 0 && tradeLeft(em) == 0 && j.searches.isEmpty());
    }

    /**
     * REV-HO2 1: the door the traders passed at is not listed at its quote, only dear, every other class out of reach: those of them who can pay
     * the dear door buy it, and the rest find no door. Divided by those who can pay alone, every trader was pushed into the dear door at the
     * down tiers of the few who can, and the closing, which checks only the cash, let them borrow past the tests.
     */
    static void pastTheirDoor(Game base) {
        Game g = reloaded(base, "the traders' door listed dear");
        HomeMarket hm = marketOf(g);
        LifeLog l = stageMonth(g, 0, STAGE_SHARE, "the month the young move up, their doors to be listed dear");
        HomeMarket.Search s = null;
        for (HomeMarket.Search x : l.searches) if (x.traders() && l.door.get(x.cell()) != null && (s == null || l.sought(x.cell()) > l.sought(s.cell()))) s = x;
        check("fixture: a trader search of the month, its share that passed at its door carried (" + (s == null ? "none" : s.cell() + ", pass " + f5(s.pass())) + ")", s != null && s.pass() > 0 && s.pass() <= 1);
        if (s == null) return;
        Key door = l.door.get(s.cell());
        double seekers = LifeLog.seekers(List.of(s), s.cell()), quote = 0;
        for (HomeMarket.ClassRow r : hm.snapshot().classes) if (door.equals(new Key(r.recipe, r.dwelling))) quote = r.quote;
        final double atQuote = quote;
        hm.restore(requoted(hm, r -> door.equals(new Key(r.recipe, r.dwelling)) ? r.quote : r.quote * LIFT));      // every other class out of reach, as listed or as Real Estate would take
        HomeMarket.MonthContext mc = new HomeMarket.MonthContext(g, hm.infos(g));
        double rate = mc.rate(false), factor = 0, share = 0, bought = 0;
        for (double d : DEAR) {
            // the share of the traders' buyer that can pay the dear door with nothing to carry: no fewer than the share the search finds can
            double can = 0;
            for (HomeLoan.Region r : HomeLoan.regions(s.buyer(), List.of(new HomeLoan.Offer(d * atQuote, new HomeLoan.Carry(0, 0, 0, 0, 0))), rate, mc.rules)) if ((r.mask() & 1L) != 0) can += r.mass;
            if (!(can < .9 * s.pass())) continue;
            double got = 0;
            for (HomeMarket.Purchase p : hm.search(mc, List.of(new HomeMarket.Listing(null, door, false, 10 * seekers, d * atQuote)), List.of(s))) got += p.quantity();
            if (!(got > 0)) continue;
            factor = d; share = can; bought = got;
            break;
        }
        check("fixture: the door listed alone at " + factor + " times its quote (" + f5(factor * atQuote) + "), ten times the traders' homes for sale: of the buyer that passed at the quote ("
                + f5(s.pass()) + "), as much as " + f5(share) + " can pay it, and some do", factor > 0);
        if (!(factor > 0)) return;
        check("the door listed dear: of " + f5(seekers) + " traders, " + f5(bought) + " buy it, no more than those who can pay it of those who passed (" + f5(seekers * share / s.pass())
                + "); the other " + f5(seekers - bought) + " find no door", bought <= seekers * share / s.pass() * (1 + TOL) && bought < seekers * (1 - 1e-6));
    }

    /**
     * REV-HO2: a month of slivers. The stage share cut until the month's traders, all of them together, seek less than a trade's least
     * (HomeMarket.TRADE_LEAST): no trade closes, their traders keep their homes and nothing of theirs is put up. The same month at the stage
     * share trades, so the refusal is the floor's.
     */
    static void slivers(Game base) {
        Game a = reloaded(base, "a month of trades, to size the slivers"), b = reloaded(base, "a month of slivers");
        stageMonth(a, 0, STAGE_SHARE, "the month the young move up, to size the slivers");
        HomeMarket ha = marketOf(a), hb = marketOf(b);
        double seekA = ha.flow(HomeMarket.TRADERS_SEEKING), boughtA = ha.flow(HomeMarket.TRADERS_BOUGHT);
        check("fixture: at the stage share (" + STAGE_SHARE + ") the traders seek " + f5(seekA) + " doors and buy " + f5(boughtA), seekA > HomeMarket.TRADE_LEAST && boughtA > 0);
        if (!(seekA > HomeMarket.TRADE_LEAST)) return;
        double share = STAGE_SHARE * HomeMarket.TRADE_LEAST / (4 * seekA);
        stageMonth(b, 0, share, "the month a sliver of the young move up");
        double seek = hb.flow(HomeMarket.TRADERS_SEEKING), bought = hb.flow(HomeMarket.TRADERS_BOUGHT), kept = hb.flow(HomeMarket.TRADERS_KEPT);
        double up = hb.flow(HomeMarket.TRADED_UP), down = hb.flow(HomeMarket.TRADED_DOWN);
        check("fixture: at a share of " + share + " the month's traders together seek " + seek + " doors, more than none and less than a trade's least (" + HomeMarket.TRADE_LEAST + ")",
                seek > 0 && seek < HomeMarket.TRADE_LEAST);
        check("a month of slivers: no trade closes (" + bought + " bought), every trader keeps its home (" + kept + " of " + seek + "), and none is put up (" + (up + down) + ", "
                + f5(tradeLeft(hb)) + " for sale)", bought == 0 && kept == seek && up + down == 0 && tradeLeft(hb) == 0);
    }

    /**
     * REV-HO2's delta: the books refuse a group of traders' doors. closeBatch() books a group with its traders' old homes counted as leaving
     * and sells them only once the books took it; in play only a rounding can cause the refusal. Here, as the first traders' group is
     * reckoned (tradersLeaving()), its cell is given a filler position of no money, homes enough that its households own past one each
     * (BOOKS_OVER), so the books cannot hold what it bought; the filler goes as the month's trades are cleared. The refused traders keep
     * their homes, as one that finds no door does, none of theirs is put up, and the homes put up are the doors bought.
     */
    static void refusedBooks(Game base) {
        Game g = reloaded(base, "the books refuse the traders' doors");
        HomeMarket hm = marketOf(g);
        HouseholdBalance b = g.getHouseholdBalance();
        String[] cell = {null};
        HomeKey[] key = {null, null};                                  // the class the traders leave; the filler's
        double[] at = {-1, -1};                                        // the class's homes a household as the group was reckoned, and as the trades cleared
        hookField(hm, "pending", new ArrayList<Object>() {
            @Override public Object get(int t) {
                Object tr = super.get(t);
                if (cell[0] == null && "tradersLeaving".equals(StackWalker.getInstance().walk(s -> s.skip(1).findFirst().map(StackWalker.StackFrame::getMethodName).orElse("")))) {
                    cell[0] = (String) component(tr, "cell");
                    key[0] = (HomeKey) component(tr, "key");
                    Household c = b.cellByKey(cell[0]);
                    Household.HomePosition p = c.homes.get(key[0]);
                    at[0] = p == null ? 0 : p.homes;
                    for (HomeKey f : List.of(key[0].destroyed(), new HomeKey(key[0].recipe(), key[0].dwelling(), !key[0].insured()),
                            new HomeKey(key[0].recipe(), key[0].dwelling(), !key[0].insured()).destroyed()))
                        if (key[1] == null && !c.homes.containsKey(f)) key[1] = f;
                    Household.HomePosition filler = new Household.HomePosition();
                    filler.homes = Math.max(0, 1 + BOOKS_OVER - c.owners());
                    if (key[1] != null) c.homes.put(key[1], filler);
                }
                return tr;
            }
            @Override public void clear() {
                if (cell[0] != null && key[1] != null) {
                    Household c = b.cellByKey(cell[0]);
                    c.homes.remove(key[1]);
                    Household.HomePosition p = c.homes.get(key[0]);
                    at[1] = p == null ? 0 : p.homes;
                    key[1] = null;
                }
                super.clear();
            }
        });
        stageMonth(g, 0, STAGE_SHARE, "the month the young move up, the books refusing the first traders' doors");
        check("fixture: a traders' group was booked, its cell's (" + cell[0] + ") traders leaving " + key[0] + ", of which it held " + f5(at[0]) + " homes a household",
                cell[0] != null && at[0] > 0 && at[1] >= 0);
        if (cell[0] == null) return;
        boolean put = false;
        for (HomeMarket.Cohort c : hm.cohorts()) put |= c.kind == HomeMarket.Kind.TRADE && cell[0].equals(c.cell);
        double up = hm.flow(HomeMarket.TRADED_UP), down = hm.flow(HomeMarket.TRADED_DOWN), bought = hm.flow(HomeMarket.TRADERS_BOUGHT);
        check("the books refused its traders' doors: they keep their homes (" + f5(at[1]) + " a household of " + f5(at[0]) + "), none of theirs is put up, and the homes put up are the doors"
                + " bought (" + f5(up + down) + " against " + f5(bought) + ")", near(at[1], at[0]) && !put && near(up + down, bought));
    }

    /** A record's component by name (the market's private trades, read as section 45 watches its private lists). */
    static Object component(Object rec, String name) {
        try {
            java.lang.reflect.Method m = rec.getClass().getDeclaredMethod(name);
            m.setAccessible(true);
            return m.invoke(rec);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    static void theSale(Game base) {
        Game g = reloaded(base, "a trade for sale");
        HomeMarket hm = marketOf(g);
        Bank bank = g.getBank();
        HouseholdBalance b = g.getHouseholdBalance();
        Household buyer = b.cellByKey(richCell);
        Household source = null;
        for (Household c : b.cells()) if (source == null && c instanceof WorkingHousehold && c.households() > 1 && c != buyer) source = c;
        HousingInventory.Stock s = pickClass(g, true, 6, -1);
        check("fixture: a seller's cell, a rich buyer and a class with vacant homes to put a trade up on", source != null && buyer != null && s != null);
        if (source == null || buyer == null || s == null) return;
        Key key = s.key();
        HomeKey home = new HomeKey(key.recipe(), key.dwelling(), false);
        double price = classCapital(g, key), rate = hm.rate(g, true);
        HomeMarket.Snapshot start = hm.snapshot();
        for (int w = 0; w < 3; w++) {
            String how = w == 0 ? "sold for what clears it" : w == 1 ? "sold for less than it owes, the sellers' savings cover it" : "sold for less than it owes, their savings pay half of it";
            final double cut = w == 0 ? 1 : .2;
            hm.restore(requoted(hm, r -> r.recipe == key.recipe() && r.dwelling.equals(key.dwelling()) ? cut * r.quote : r.quote));
            giveTitles(g, key, 1);
            hm.takeIn(g, List.of(new HomeFlow(source.key(), home, totalPosition(1, price, .5 * price, rate, .05 * price, .01 * price, .02 * price, .005 * price))), HomeMarket.Kind.TRADE);
            HomeMarket.Cohort c = cohortOf(hm, HomeMarket.Kind.TRADE, source.key(), key);
            HomeMarket.Listing l = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.TRADE, key);
            if (c == null || l == null) { check("fixture: a TRADE cohort of the seller's cell is put up and listed (" + how + ")", false); continue; }
            double q = c.homes, gross = l.price * q, owed = c.balance + c.owedLoan + c.owedTax + c.owedFee + c.owedCost, missing = owed - gross;
            double tax = c.owedTax, interest = c.owedLoan, principal = c.balance, fees = c.owedFee, costs = c.owedCost;
            check("fixture: a trade put up and listed at the class's quote, " + how + " (price " + f5(gross) + " against " + f5(owed) + " owed)", w == 0 ? gross > owed : missing > 0);
            source.savings = w == 0 ? source.savings() : w == 1 ? missing / q * 3 : missing / q / 2;
            double saved = source.savings() * source.households(), own = w == 0 ? 0 : w == 1 ? missing : missing / 2;
            AshbourneMendsCheck.refreshBank(g);
            double repaid = bank.getHomeRepaid(), book = bank.getHomeMortgageBook(), written = bank.getHomeWrittenOff(), claimed = bank.getInsuranceClaims();
            double net = hm.flow(HomeMarket.NET_TRADE), spare = hm.flow(HomeMarket.NET_SPARE), other = hm.flow(HomeMarket.LOSS_OTHER), sold = hm.closedHomes(5);
            double cTax = hm.flow(HomeMarket.CLAIM_TAX), cInterest = hm.flow(HomeMarket.CLAIM_INTEREST), cPrincipal = hm.flow(HomeMarket.CLAIM_PRINCIPAL),
                    cFees = hm.flow(HomeMarket.CLAIM_FEES), cCosts = hm.flow(HomeMarket.CLAIM_COSTS), fromSavings = hm.flow(HomeMarket.SPARE_FROM_SAVINGS), still = hm.flow(HomeMarket.OWED_ON_SPARE);
            HomeMarket.Closed cl = hm.close(g, l, q, buyer.key(), 0);
            check("...closed whole by the buyer (" + f5(cl.homes()) + " of " + f5(q) + ")", near(cl.homes(), q));
            // the waterfall of the price and what the sellers' savings add to it: tax, interest, principal, fees, costs, each paid in full before the next is touched
            double[] claim = {tax, interest, principal, fees, costs}, paidNow = new double[5];
            double avail = gross + own;
            for (int k = 0; k < 5; k++) { paidNow[k] = Math.min(claim[k], avail); avail -= paidNow[k]; }
            check("...the claims paid in their order, tax then interest then principal then fees then costs (" + f5(paidNow[0]) + ", " + f5(paidNow[1]) + ", " + f5(paidNow[2]) + ", " + f5(paidNow[3]) + ", "
                    + f5(paidNow[4]) + ")", near(hm.flow(HomeMarket.CLAIM_TAX) - cTax, paidNow[0]) && near(hm.flow(HomeMarket.CLAIM_INTEREST) - cInterest, paidNow[1])
                    && near(hm.flow(HomeMarket.CLAIM_PRINCIPAL) - cPrincipal, paidNow[2]) && near(hm.flow(HomeMarket.CLAIM_FEES) - cFees, paidNow[3])
                    && near(hm.flow(HomeMarket.CLAIM_COSTS) - cCosts, paidNow[4]));
            if (w == 0) {
                close("the loan is paid first: the bank's repaid rises by its balance", bank.getHomeRepaid() - repaid, principal, 1e-9);
                AshbourneMendsCheck.refreshBank(g);
                close("...and the bank's household mortgage book falls by it, the buyer's new loan (" + f5(cl.loan()) + ") added", book - bank.getHomeMortgageBook() + cl.loan(), principal, 1e-9);
                close("the net for a home traded is the price less every claim (" + f5(gross - owed) + ")", hm.flow(HomeMarket.NET_TRADE) - net, gross - owed, 1e-9);
                close("...and the seller's cell has it in its savings", source.savings() * source.households() - saved, gross - owed, 1e-9);
                check("...on its own line, no spare home's, and the homes counted under trade (" + f5(hm.closedHomes(5) - sold) + ")", hm.flow(HomeMarket.NET_SPARE) == spare
                        && near(hm.closedHomes(5) - sold, q) && cohortOf(hm, HomeMarket.Kind.TRADE, source.key(), key) == null);
            } else {
                close("a sale short of what is owed: the sellers' savings pay " + f5(own) + " of the " + f5(missing) + " missing", hm.flow(HomeMarket.SPARE_FROM_SAVINGS) - fromSavings, own, 1e-9);
                close("...taken from the cell's savings", saved - source.savings() * source.households(), own, 1e-9);
                close("...the rest (" + f5(missing - own) + ") is owed still, by as many as sold", hm.flow(HomeMarket.OWED_ON_SPARE) - still, missing - own, 1e-9);
                check("...nothing written off, no claim on the treasury, no net, no loss of anyone's", bank.getHomeWrittenOff() == written && bank.getInsuranceClaims() == claimed
                        && hm.flow(HomeMarket.NET_TRADE) == net && hm.flow(HomeMarket.LOSS_OTHER) == other && cohortOf(hm, HomeMarket.Kind.TRADE, source.key(), key) == null);
            }
        }
        hm.restore(start);
    }

    static void theSave(Game base) {
        Game g = reloaded(base, "a trade to save");
        HomeMarket hm = marketOf(g);
        HouseholdBalance b = g.getHouseholdBalance();
        Household source = null;
        for (Household c : b.cells()) if (source == null && c instanceof WorkingHousehold && c.households() > 1 && !c.key().equals(richCell)) source = c;
        HousingInventory.Stock s = pickClass(g, true, 3, -1);
        check("fixture: a seller's cell and a class with vacant homes to put a trade up on", source != null && s != null);
        if (source == null || s == null) return;
        Key key = s.key();
        double price = classCapital(g, key);
        giveTitles(g, key, 1);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), new HomeKey(key.recipe(), key.dwelling(), false), totalPosition(1, price, .5 * price, hm.rate(g, true), .05 * price, .01 * price, .02 * price, .005 * price))),
                HomeMarket.Kind.TRADE);
        hm.list(g, hm.infos(g));
        HomeMarket.Cohort c = cohortOf(hm, HomeMarket.Kind.TRADE, source.key(), key);
        check("fixture: the city holds a trade for sale, listed at its ask (" + (c == null ? "none" : f5(c.homes) + " homes at " + f5(c.ask)) + ")", c != null && c.ask > 0);
        if (c == null) return;
        Game back = reloaded(g, "a trade for sale");
        HomeMarket bm = marketOf(back);
        HomeMarket.Cohort r = cohortOf(bm, HomeMarket.Kind.TRADE, source.key(), key);
        check("the trade is kept by the save: its kind, its homes and its ask the same to the bit", r != null && r.kind == HomeMarket.Kind.TRADE && sameBits(r.homes, c.homes) && sameBits(r.ask, c.ask)
                && jsonOf(hm.snapshot()).equals(jsonOf(bm.snapshot())));
        lifeMonth(g, "the city that saved a trade, next month");
        lifeMonth(back, "the city that loaded it, next month");
        check("the next month plays as the original does: the trade sold or listed the same (" + f5(hm.closedHomes(5)) + " closed, " + f5(tradeLeft(hm)) + " listed; net " + f5(hm.flow(HomeMarket.NET_TRADE)) + ")",
                sameBits(hm.closedHomes(5), bm.closedHomes(5)) && sameBits(tradeLeft(hm), tradeLeft(bm)) && sameBits(hm.flow(HomeMarket.NET_TRADE), bm.flow(HomeMarket.NET_TRADE))
                && hm.closedHomes(5) + tradeLeft(hm) > 0);
        check("...and its market, its positions and its titles stand the same in every figure", identical(hm.snapshot(), bm.snapshot())
                && identical(g.getHouseholdBalance().homePositionsForSave(), back.getHouseholdBalance().homePositionsForSave()) && identical(invOf(g).forSave(), invOf(back).forSave()));
    }

    /* ======= 39: what each loan pays (REV-HO1 1, and its second look) ======= */

    /** A town of one cell that owns one kind of home, its loans nothing but loans: no charges, the day's rate `now` (none: each keeps its own). */
    static HouseholdBalance loansTown(java.util.function.ToDoubleFunction<Boolean> now) {
        HouseholdBalance b = new HouseholdBalance();
        Household c = b.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        c.households = 1000;
        b.setHomeTerms(null, now);
        return b;
    }

    static final HomeKey LOANS = new HomeKey(1, "house", false);

    static Household loansCell(HouseholdBalance b) { return b.cell(FamilyStructure.COUPLE, PayTier.SKILLED); }

    /** Lends as a month's closing does: homes of the town's kind, their loan on the month's contract of the kind, rate and life. */
    static void lend(HouseholdBalance b, int month, boolean insured, double homes, double loan, double rate, int life) {
        HomeContracts on = b.homeContracts();
        HomePosition p = new HomePosition();
        p.homes = homes; p.basis = loan;
        p.lend(on.get(insured, on.open(month, insured, rate, life)), loan);
        b.addHomes(loansCell(b).key(), new HomeKey(1, "house", insured), p, 0);
    }

    /** The contract of a kind made in a month, null when none of it is owing. */
    static HomeContracts.Contract madeIn(HouseholdBalance b, boolean insured, int month) {
        for (HomeContracts.Contract c : b.homeContracts().of(insured)) if (c.month == month) return c;
        return null;
    }

    static double balanceOf(HouseholdBalance b) {
        double t = 0;
        for (HomePosition p : loansCell(b).homePositions().values()) t += p.balance;
        return t * 1000;
    }

    static double paymentOf(HouseholdBalance b) {
        double t = 0;
        for (HomePosition p : loansCell(b).homePositions().values()) t += p.payment;
        return t * 1000;
    }

    /** A town's bill for the month, all of it paid but `hole` a household. */
    static double loansMonth(HouseholdBalance b, double hole) { return b.settleOwners(loansCell(b), hole) * 1000; }

    static boolean sameContracts(List<HomeContracts.Contract> a, List<HomeContracts.Contract> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!sameContract(a.get(i), b.get(i)) || a.get(i).id != b.get(i).id) return false;
        return true;
    }

    /** ...to the bit, wherever it stands among its kind's. */
    static boolean sameContract(HomeContracts.Contract x, HomeContracts.Contract y) {
        return x != null && y != null && x.month == y.month && x.amortization == y.amortization && x.left == y.left && x.term == y.term && x.insured == y.insured
                && x.posted == y.posted && x.rate == y.rate && x.owes == y.owes && x.pays == y.pays;
    }

    static void whatEachLoanPays() {
        section("39. what each loan pays: the loans of one month, kind, rate and life are one contract and no others are; each keeps its own schedule, renewal and last payment, whatever it is held with");
        // one loan alone, the rate of the day its own: the schedule it was made with, to the end
        double loan = 300_000, rate = .05, pay = HomeLoan.payment(loan, rate, AM), r = rate / 12;
        HouseholdBalance one = loansTown(x -> rate);
        lend(one, 0, false, 1, loan, rate, AM);
        double paid = 0, gap = 0, beforeLast = 0, lastBill = 0, after = -1;
        for (int m = 1; m <= AM + 1; m++) {
            if (m == AM) beforeLast = balanceOf(one);
            double bill = loansMonth(one, 0);
            paid += bill;
            if (m == AM) { lastBill = bill; after = balanceOf(one); }
            double closed = loan * Math.pow(1 + r, m) - pay * (Math.pow(1 + r, m) - 1) / r;
            if (m < AM) gap = Math.max(gap, Math.abs(balanceOf(one) - closed));
        }
        check(String.format("one loan at its own rate runs its schedule, renewals at that rate and all (worst gap $%.1e of $300,000)", gap), gap < 1e-4);
        check("...is repaid in its " + AM + " payments and not a cent more (" + (paid - AM * pay) + ")", Math.abs(paid - AM * pay) < 1e-4);
        check("...with its last, which is what it owed and the month's interest on it: before it something, after it nothing (" + beforeLast + ")", beforeLast > .9 * pay && near(lastBill, beforeLast * (1 + r)) && after == 0);
        HomePosition left = loansCell(one).homePositions().get(new HomeKey(1, "house", false));
        check("...and its home is then one with nothing to pay, on no contract", loansCell(one).homePositions().size() == 1 && left != null && near(left.homes, .001)
                && left.balance == 0 && left.rateWeight == 0 && left.payment == 0 && left.contracts() == 0 && one.homeContracts().of(false).isEmpty());

        // sixty loans, a month apart, of two kinds, at the rate of the day each was made, which moves from 2% to 9% and renews them: held by one cell, and each in a town alone
        final int LOANS = 60;
        java.util.function.IntToDoubleFunction day = m -> .055 + .035 * Math.sin(m / 17.0);
        int[] at = {0};
        java.util.function.ToDoubleFunction<Boolean> today = ins -> day.applyAsDouble(at[0]) - (ins ? .004 : 0);
        HouseholdBalance pool = loansTown(today);
        HouseholdBalance[] alone = new HouseholdBalance[LOANS];
        double worstBill = 0, worstOwed = 0, worstRate = 0;
        boolean contracts = true, counts = true, dates = true, joined = true;
        double averaged = 0, struck = 0;
        for (int m = 0; m < LOANS + AM + 1; m++) {
            at[0] = m;
            if (m < LOANS) {
                boolean ins = m % 3 == 0;
                double dollars = 100_000 + 3_000 * m, posted = today.applyAsDouble(ins), before = paymentOf(pool);
                lend(pool, m, ins, 1, dollars, posted, AM);
                joined &= Math.abs(paymentOf(pool) - before - HomeLoan.payment(dollars, posted, AM)) < 1e-9 * paymentOf(pool);
                alone[m] = loansTown(today);
                lend(alone[m], m, ins, 1, dollars, posted, AM);
            }
            double bill = loansMonth(pool, 0), bills = 0, owed = 0, weight = 0, weights = 0;
            for (int i = 0; i <= Math.min(m, LOANS - 1); i++) {
                bills += loansMonth(alone[i], 0);
                owed += balanceOf(alone[i]);
                for (HomePosition p : loansCell(alone[i]).homePositions().values()) weights += p.rateWeight * 1000;
                dates &= balanceOf(alone[i]) > 0 == m - i + 1 < AM;                            // the first payment in the month it was made
                HomeContracts.Contract mine = madeIn(pool, i % 3 == 0, i), its = madeIn(alone[i], i % 3 == 0, i);
                contracts &= m - i + 1 < AM ? sameContract(mine, its) : mine == null && its == null;
            }
            for (HomePosition p : loansCell(pool).homePositions().values()) weight += p.rateWeight * 1000;
            worstBill = Math.max(worstBill, Math.abs(bill - bills) / Math.max(1, bills));
            worstOwed = Math.max(worstOwed, Math.abs(balanceOf(pool) - owed) / Math.max(1, owed));
            worstRate = Math.max(worstRate, Math.abs(weight - weights) / Math.max(1, weights));
            int live = 0;
            for (int i = 0; i <= Math.min(m, LOANS - 1); i++) if (m - i + 1 < AM) live++;
            counts &= pool.homeContracts().of(false).size() + pool.homeContracts().of(true).size() == live;
            if (m == LOANS - 1) {
                struck = paymentOf(pool);
                double balance = balanceOf(pool), months = 0;
                for (int i = 0; i < LOANS; i++) months += balanceOf(alone[i]) * (AM - (m - i + 1));
                averaged = HomeLoan.payment(balance, weight / balance, months / balance);
            }
        }
        check("a loan joining the others adds its own level payment, to the cent", joined);
        check(String.format("sixty loans of as many months and rates, held together and renewed at the day's rate: in every month of their lives the bill is the sixty bills (worst %.1e)", worstBill), worstBill < 1e-12);
        check(String.format("...the debt is the sixty debts, exactly (worst %.1e), and its rate theirs (%.1e)", worstOwed, worstRate), worstOwed < 1e-12 && worstRate < 1e-12);
        check("...each contract stands to the bit where it does alone: its rate, its payment, what it owes, the payments and the term left", contracts);
        check("...each is repaid by the payment of its last month, not a month before or after", dates);
        check("...and sixty are kept, none merged with another, each freed when it is repaid", counts && pool.homeContracts().of(true).isEmpty() && balanceOf(pool) == 0);
        check(String.format("fixture: a payment struck from their averages would be another's (%,.2f against %,.2f)", averaged, struck), Math.abs(averaged - struck) > 1e-4 * struck);

        // what is one contract: the loans of one month, kind, rate and life, before its first payment
        HomeContracts on = new HomeContracts();
        int a = on.open(10, false, .05, AM);
        check("loans of one month, kind, rate and life are one contract", on.open(10, false, .05, AM) == a && on.of(false).size() == 1);
        check("...another month, rate, life or kind is another", on.open(10, false, .0501, AM) != a && on.open(10, false, .05, AM / 2) != a && on.open(11, false, .05, AM) != a
                && on.open(11, true, .05, AM) == on.of(true).get(0).id && on.of(false).size() == 4 && on.of(true).size() == 1);
        HomeContracts begun = new HomeContracts();
        int first = begun.open(10, false, .05, AM);
        begun.advance(null);
        check("...and one that has had a payment takes no new loan", begun.open(10, false, .05, AM) != first && begun.of(false).size() == 2);
        // two loans of lives of one year and the whole amortization, the old one's end: nothing of the new one's moves
        HouseholdBalance two = loansTown(null), b = loansTown(null);
        lend(two, 0, false, 1, 10_000, .05, 12);
        lend(two, 0, false, 1, 300_000, .05, AM);
        lend(b, 0, false, 1, 300_000, .05, AM);
        double own = HomeLoan.payment(10_000, .05, 12) + pay, bill = loansMonth(two, 0);
        loansMonth(b, 0);
        close(String.format("a loan with a year to run and a new one: the month's payment is the two payments (the averages would strike %,.2f)",
                HomeLoan.payment(310_000, .05, (10_000 * 12 + 300_000.0 * AM) / 310_000)), bill, own, 1e-12 * own);
        for (int m = 2; m <= 11; m++) { loansMonth(two, 0); loansMonth(b, 0); }
        boolean eleven = two.homeContracts().of(false).size() == 2 && balanceOf(two) > balanceOf(b) + 800;
        loansMonth(two, 0);
        loansMonth(b, 0);
        check("...the old one is repaid with its twelfth and stops paying, and what is left is the new one alone, to the cent", eleven && two.homeContracts().of(false).size() == 1
                && Math.abs(balanceOf(two) - balanceOf(b)) < 1e-6 && Math.abs(paymentOf(two) - pay) < 1e-9 * pay);

        // a renewal: at the end of its own five years, at the day's rate, over the months it has left
        double dear = .08;
        HouseholdBalance moved = loansTown(x -> dear);
        lend(moved, 0, false, 1, loan, rate, AM);
        boolean fixed = true;
        for (int m = 1; m < HomeLoan.TERM_MONTHS; m++) fixed &= Math.abs(loansMonth(moved, 0) - pay) < 1e-9 * pay && Math.abs(paymentOf(moved) - pay) < 1e-9 * pay;
        lend(moved, 59, false, 1, 100_000, .03, AM);                                           // ...and one made in its last month
        close("a loan's payment is its own for every month of its term, whatever the day's rate", loansMonth(moved, 0), pay + HomeLoan.payment(100_000, .03, AM), 1e-9);
        double owes = loan * Math.pow(1 + r, 60) - pay * (Math.pow(1 + r, 60) - 1) / r, again = HomeLoan.payment(owes, dear, AM - 60);
        check("fixture: the day's rate is not its own, and its payments were", fixed && again > 1.2 * pay);
        close("...after its sixtieth it pays the day's rate over the " + (AM - 60) + " months left, and the loan made last month pays what it did", paymentOf(moved),
                again + HomeLoan.payment(100_000, .03, AM), 1e-9);
        close("...billed so from the next month", loansMonth(moved, 0), again + HomeLoan.payment(100_000, .03, AM), 1e-9);
        HomeContracts.Contract old = madeIn(moved, false, 0), young = madeIn(moved, false, 59);
        check("...one at the day's rate with 59 payments of its term to run, the other at its own with 58", old.rate == dear && old.posted == rate && old.term == 59 && young.rate == .03 && young.term == 58);

        // what a household could not pay is owed beside the contract, which stands
        HouseholdBalance broke = loansTown(x -> rate);
        lend(broke, 0, false, 1, loan, rate, AM);
        loansMonth(broke, pay / 2);                                                            // a household's hole, shared by its owners: half the owners' bill
        HomePosition p = loansCell(broke).homePositions().get(new HomeKey(1, "house", false));
        double principal = pay - loan * r;
        close("a half-funded month: half the scheduled principal is still owed", p.balance * 1000, loan - principal / 2, 1e-9);
        close("...overdue, at the rate it was due at", p.latePrincipal * 1000 + p.lateRate * 1000 / rate, principal, 1e-9);
        close("...half the interest is owed, and the payment is what it was", p.owedLoan * 1000 + p.payment * 1000, loan * r / 2 + pay, 1e-9);
        close("...the contract's next bill is its own, with the interest on what is overdue and the cure of both", loansMonth(broke, 0), pay + principal / 2 * r + HomeMarket.CURE * (principal / 2 + loan * r / 2), 1e-9);
        for (int m = 3; m < AM; m++) loansMonth(broke, 0);
        boolean stillOwing = broke.homeContracts().of(false).size() == 1;
        loansMonth(broke, 0);
        check("...and it is repaid in its last month, as if nothing had been missed", stillOwing && broke.homeContracts().of(false).isEmpty() && p.payment == 0);

        // the records are bounded: a purchase a month for a century, some months unpaid, and the save
        HouseholdBalance century = loansTown(x -> day.applyAsDouble(at[0]));
        int most = 0, widest = 0;
        for (int m = 0; m < 1200; m++) {
            at[0] = m;
            lend(century, m, m % 2 == 0, .4, 1000, day.applyAsDouble(m), AM);
            if (m % 7 == 3) loansMonth(century, 4); else loansMonth(century, 0);
            most = Math.max(most, Math.max(century.homeContracts().of(false).size(), century.homeContracts().of(true).size()));
            for (HomePosition q : loansCell(century).homePositions().values()) widest = Math.max(widest, q.contracts());
        }
        check("a purchase a month for a century is at most the contracts of one amortization a kind (" + most + "), in two positions", most <= AM && widest <= AM && loansCell(century).homePositions().size() == 2
                && century.homeContracts().of(false).size() > 100);
        double sum = 0, pays = 0;
        for (java.util.Map.Entry<HomeKey, HomePosition> e : loansCell(century).homePositions().entrySet()) {
            for (HomeContracts.Contract c : century.homeContracts().of(e.getKey().insured())) { sum += e.getValue().lentOn(c.id) * c.owes; pays += e.getValue().lentOn(c.id) * c.pays; }
            sum += e.getValue().latePrincipal;
        }
        check("...and the cell owes and pays the sum of them", near(sum * 1000, balanceOf(century)) && near(pays * 1000, paymentOf(century)));
        com.google.gson.Gson gson = new com.google.gson.Gson();
        List<HomeRow> rows = century.homePositionsForSave();
        List<HomeContracts.Contract> saved = century.homeContracts().forSave();
        HouseholdBalance back = loansTown(x -> day.applyAsDouble(at[0]));
        back.restoreHomePositions(gson.fromJson(gson.toJson(rows), new com.google.gson.reflect.TypeToken<List<HomeRow>>() { }.getType()),
                gson.fromJson(gson.toJson(saved), new com.google.gson.reflect.TypeToken<List<HomeContracts.Contract>>() { }.getType()));
        check("the loans and their contracts are saved and read back, to the last bit", rows.size() == 2 && sameRows(rows, back.homePositionsForSave()) && sameContracts(saved, back.homeContracts().forSave()));
        com.google.gson.JsonObject written = gson.toJsonTree(rows.get(0)).getAsJsonObject();
        check("...a row's loans as one string of eight bytes a contract, however many there are", written.get("lent").isJsonPrimitive() && written.get("lent").getAsString().length() == 4 * ((rows.get(0).lent.length * Double.BYTES + 2) / 3));
        written.addProperty("lent", "AAAA");
        boolean cut = false;
        try { gson.fromJson(written, HomeRow.class); } catch (com.google.gson.JsonParseException e) { cut = true; }
        written.add("lent", com.google.gson.JsonNull.INSTANCE);
        check("...refused when it is cut short, and none when there is none", cut && gson.fromJson(written, HomeRow.class).lent == null);
        boolean onward = true;
        for (int m = 1200; m < 1200 + 100; m++) {
            at[0] = m;
            for (HouseholdBalance x : List.of(century, back)) lend(x, m, m % 2 == 0, .4, 1000, day.applyAsDouble(m), AM);
            onward &= loansMonth(century, 0) == loansMonth(back, 0) && balanceOf(century) == balanceOf(back);
        }
        check("...and what was read back is billed and repaid as what was saved, for a hundred months, to the bit", onward && sameContracts(century.homeContracts().forSave(), back.homeContracts().forSave()));
        // ...refused whole, and nothing changed, when it is not a list of contracts or a loan is on none of them
        List<HomeRow> mark = back.homePositionsForSave();
        List<HomeContracts.Contract> good = back.homeContracts().forSave();
        java.util.function.Function<java.util.function.Consumer<List<HomeContracts.Contract>>, Boolean> refuses = change -> {
            List<HomeContracts.Contract> bad = new ArrayList<>(back.homeContracts().forSave());
            change.accept(bad);
            return refusedIAE(() -> back.restoreHomePositions(mark, bad));
        };
        check("a restore refuses a contract out of its order", refuses.apply(l -> l.remove(3)) && refuses.apply(l -> java.util.Collections.swap(l, 3, 4)));
        check("...one that owes less than nothing or no number", refuses.apply(l -> l.get(3).owes = -1) && refuses.apply(l -> l.get(3).rate = Double.NaN) && refuses.apply(l -> l.get(3).pays = Double.POSITIVE_INFINITY));
        check("...one with more payments left than its life, or with none of it", refuses.apply(l -> l.get(3).left = AM + 1) && refuses.apply(l -> l.get(3).amortization = 0));
        check("...one that owes and has no payment left to pay it in, or has payments left and owes nothing", refuses.apply(l -> l.get(3).left = 0) && refuses.apply(l -> l.get(3).owes = 0));
        check("...a loan on a contract it has not", refuses.apply(l -> l.remove(l.size() - 1)));
        check("...and nothing changed", sameRows(mark, back.homePositionsForSave()) && sameContracts(good, back.homeContracts().forSave()));
        check("no loan is made at a rate that is no number or less than nothing, nor over no months", refusedIAE(() -> new HomeContracts().open(0, true, Double.NaN, AM)) && refusedIAE(() -> new HomeContracts().open(0, true, -.01, AM))
                && refusedIAE(() -> new HomeContracts().open(0, true, .05, 0)));
        HomePosition unbacked = new HomePosition();
        unbacked.homes = 1; unbacked.balance = 1000;
        check("a home is not bought on a debt with no contract", refusedIAE(() -> back.addHomes(loansCell(back).key(), new HomeKey(1, "house", false), unbacked, 0)));
        // a currency reform scales the dollars lent, and no contract
        double owedBefore = balanceOf(back), payBefore = paymentOf(back);
        List<HomeContracts.Contract> unscaled = back.homeContracts().forSave();
        back.redenominate(.01);
        check("a currency reform scales what is owed and paid, and the contracts of a dollar are what they were", near(balanceOf(back), .01 * owedBefore) && near(paymentOf(back), .01 * payBefore)
                && sameContracts(unscaled, back.homeContracts().forSave()));
        close("...and bills the month after in the new money what it would have in the old", loansMonth(back, 0), .01 * loansMonth(century, 0), 1e-9);
        // and a contract nobody owes on any more is freed, not run to its end
        back.loseHomes(1, 1);
        loansMonth(back, 0);
        check("a kind nobody owes on keeps no contract", back.homeContracts().of(false).isEmpty() && back.homeContracts().of(true).isEmpty() && loansCell(back).homePositions().isEmpty());
        back.homeContracts().open(5000, false, .05, AM);
        check("...and its ids begin again", back.homeContracts().first(false) == 0 && back.homeContracts().next(false) == 1);
    }

    /* ======= 40: a home destroyed (REV-HO1 8, and its second look, 3) ======= */

    static double titlesOf(Game g, BuildingsTemplate t, HousingInventory.Owner o) {
        double n = 0;
        for (HousingRecipe.Dwelling d : t.getHousingRecipe().mix()) n += invOf(g).owned(new Key(t.getId(), d.id()), o);
        return n;
    }

    static double owedOnHomes(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) for (HomePosition p : c.homePositions().values()) t += p.balance * c.households();
        return t + marketOf(g).cohortLoans(true) + marketOf(g).cohortLoans(false);
    }

    /** How far a class's household titles are from the positions, the most over the classes. */
    static double titlesOff(Game g) {
        double off = 0;
        for (HousingInventory.Stock st : invOf(g).stock()) off = Math.max(off, Math.abs(invOf(g).owned(st.key(), HH_OWNER) - positionHomes(g, st.key())));
        return off;
    }

    static void homesBurn() {
        section("40. a home destroyed: every holder's titles go with the structures, the lot and the owner's savings pay the loan, what is left of it is owed still, and no dollar is lost with the house");
        Game g = homeCity("ho1-fire", 40);
        lean(g);
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(false);
        HouseholdBalance hb = g.getHouseholdBalance();
        BuildingManager bm = g.getBuildingManager();
        EconomyManager em = g.getEconomyManager();
        String re = g.getSectors().realEstate().key();
        HousingInventory.Stock s = pickClass(g, false, 30, -1);
        check("fixture: a freehold class stands", s != null);
        if (s == null) return;
        Key key = s.key();
        BuildingsTemplate t = bm.getTemplate(key.recipe());
        double price = classCapital(g, key), rate = .05;
        Household rich = workingCell(g, 0, 1000, 5 * price), poor = workingCell(g, 1, 1000, .05 * price), covered = workingCell(g, 2, 1000, 0), able = workingCell(g, 3, 1000, price);
        giveTitles(g, key, 27);
        hm.strikeCharges(g);
        HomeKey kind = new HomeKey(key.recipe(), key.dwelling(), false);
        // 4 homes with nothing owed on them; 10 at 80% with arrears and little saved; 6 insured at 90% with nothing saved; 4 at 50% whose owners have the money; an estate's 2 and a leaver's 1
        rich.homes.put(kind, totalPosition(4, price, 0, 0, 0, 0, 0, 0).scaled(1.0 / 1000));
        HomePosition poors = heldPosition(g, false, 10, price, .8 * price, rate, .03 * price, .01 * price, .02 * price, .015 * price);
        poors.behind = 4;
        poor.homes.put(kind, poors.scaled(1.0 / 1000));
        HomeKey insuredKind = new HomeKey(key.recipe(), key.dwelling(), true);
        covered.homes.put(insuredKind, heldPosition(g, true, 6, price, .9 * price, rate, 0, 0, 0, 0).scaled(1.0 / 1000));
        able.homes.put(kind, heldPosition(g, false, 4, price, .5 * price, rate, 0, 0, 0, 0).scaled(1.0 / 1000));
        hm.takeIn(g, List.of(new HomeFlow(rich.key(), kind, totalPosition(2, price, 0, 0, 0, 0, .001 * price, 0))), HomeMarket.Kind.ESTATE);
        hm.takeIn(g, List.of(new HomeFlow(null, new HomeKey(key.recipe(), key.dwelling(), true), totalPosition(1, price, .9 * price, rate, 0, 0, 0, 0))), HomeMarket.Kind.OUTBOUND);
        check("fixture: the households own 24 homes, an estate 2, a leaver 1, and the positions are the titles", inv.owned(key, HH_OWNER) == 24 && inv.owned(key, HousingInventory.Owner.ESTATE) == 2
                && inv.owned(key, HousingInventory.Owner.OUTBOUND) == 1 && near(positionHomes(g, key), 24));
        g.setCashForTest(1e6 * price);
        long standing = bm.getQuantity(t.getId()), n = standing / 2;
        double x = (double) n / standing, land = g.getLandManager().buybackPriceFor(n * t.getLandSqFt(), t.getSector(), Game.groundUse(t));
        double plot = land / n * hm.infos(g).get(key).share;
        check("fixture: half the structures (" + n + " of " + standing + "), their ground worth " + land + " and a home's lot " + plot + ", less than what is owed on the mortgaged homes", n > 0 && x < 1 && plot > 0 && plot < .4 * price);
        Cash before = cashOf(g);
        double accounts = hm.accountCash(), owed = owedOnHomes(g), written = g.getBank().getHomeWrittenOff(), repaid = g.getBank().getHomeRepaid(), treasury = g.getCash();
        double reTitles = inv.owned(key, RE_OWNER), freeGround = g.getLandManager().getAvailableSqFt();
        double[] save0 = {rich.savings() * 1000, poor.savings() * 1000, covered.savings() * 1000, able.savings() * 1000}, shut0 = {rich.shutOut(), poor.shutOut(), covered.shutOut(), able.shutOut()};
        HomePosition poor0 = poor.homePositions().get(kind).copy();
        int contract = poor0.contracts() == 1 ? hb.homeContracts().of(false).get(hb.homeContracts().of(false).size() - 1).id : -1;
        check("fixture: their loans are on one contract of the month", contract >= 0 && poor0.lentOn(contract) > 0);
        check("no order of the player's or the landlords' reaches a home a family owns, before and after", bm.removable(t) < standing && g.demolishable(t) == bm.removable(t));
        long gone = g.homesDestroyed(t, n);
        Cash after = cashOf(g);
        check("the structures are gone, and their ground is the city's to sell again", gone == n && bm.getQuantity(t.getId()) == standing - n && g.getLandManager().getAvailableSqFt() > freeGround);
        check("every holder's titles fell in the share that went: a household's 24 to " + inv.owned(key, HH_OWNER) + ", an estate's and a leaver's, and Real Estate's", near(inv.owned(key, HH_OWNER), 24 * (1 - x))
                && near(inv.owned(key, HousingInventory.Owner.ESTATE), 2 * (1 - x)) && near(inv.owned(key, HousingInventory.Owner.OUTBOUND), 1 - x) && near(inv.owned(key, RE_OWNER), reTitles * (1 - x)));
        check("...the positions are the titles still, and those who lived in the rest are out of them", near(positionHomes(g, key), 24 * (1 - x)) && near(inv.occupied(key, HH_OWNER), 24 * (1 - x)));
        check("the homes that stand owe, pay and are behind what they were", positionIs(poor.homePositions().get(kind), poor0, 1 - x));
        // the owners: the lot is theirs
        double lostPoor = 10 * x, claims = x * poors.owedTax + x * poors.owedLoan + lostPoor * .8 * price + x * poors.owedFee + x * poors.owedCost;
        double lots = lostPoor * plot, theirs = lostPoor * .05 * price;
        check("fixture: the lots and the savings of those who lost their homes reach part of what is owed (" + lots + " and " + theirs + " of " + claims + ")", lots + theirs < claims);
        close("an owner who owes more than the lot pays all it has saved, and nobody else's", save0[1] - poor.savings() * 1000, theirs, 1e-9 * price);
        double ablePays = 4 * x * (.5 * price - plot);
        close("an owner with the money pays the loan out of the lot and its savings", save0[3] - able.savings() * 1000, ablePays, 1e-9 * price);
        check("...and owes no more, as the one who owed nothing does not", !able.homePositions().containsKey(kind.destroyed()) && !rich.homePositions().containsKey(kind.destroyed()));
        check("an owner with nothing saved pays nothing", covered.savings() == 0);
        check("a fire shuts nobody out of credit", able.shutOut() == shut0[3] && rich.shutOut() == shut0[0] && poor.shutOut() == shut0[1] && covered.shutOut() == shut0[2]);
        double principalPoor = Math.min(lostPoor * .8 * price, lots + theirs - x * (poors.owedTax + poors.owedLoan)), owesPoor = lostPoor * .8 * price - principalPoor, owesCovered = 6 * x * (.9 * price - plot);
        HomePosition still = poor.homePositions().get(kind.destroyed()), stillCovered = covered.homePositions().get(insuredKind.destroyed());
        check("what they did not reach is owed still, by the households whose homes they were, on no home", still != null && stillCovered != null && still.homes == 0 && still.basis == 0
                && near(still.lost * 1000, lostPoor) && near(stillCovered.lost * 1000, 6 * x) && poor.owingOnLost() == still.lost);
        if (still == null || stillCovered == null) return;
        close("...the principal the money did not reach", still.balance * 1000, owesPoor, 1e-9);
        close("...the insured owner's too: the insurance is against its default, and it owes as it did", stillCovered.balance * 1000, owesCovered, 1e-9);
        close("...and the fees and the costs after it, the tax and the interest paid first", still.owedFee * 1000 + still.owedCost * 1000 + still.owedTax + still.owedLoan, x * (poors.owedFee + poors.owedCost), 1e-9);
        close("...the same loan, on the same contract: the dollars of it that are left", still.lentOn(contract) * 1000, x * poors.lentOn(contract) * owesPoor / (lostPoor * .8 * price), 1e-9);
        close("...at its rate", still.rateWeight, rate * still.balance, 1e-9);
        close("...paid as before over the months it has left", still.payment * 1000, HomeLoan.payment(owesPoor, rate, AM), 1e-9);
        close("...as many of them behind as were", still.behind * 1000, 4 * x, 1e-9);
        // the bank: what the lot and the owner reached is repaid, the rest owed, and nothing claimed of a default insurer
        double paid = principalPoor + 4 * x * .5 * price + 6 * x * plot + x * plot;
        double short1 = x * (.9 * price - plot);
        close("the bank is repaid the principal the lots and the savings reached", g.getBank().getHomeRepaid() - repaid, paid, 1e-9 * paid);
        close("...and writes off only a leaver's, who is gone: the owners who are here owe theirs", g.getBank().getHomeWrittenOff() - written, short1, 1e-9);
        close("...the fire's flows say so", hm.flow(HomeMarket.OWED_ON_LOST), owesPoor + x * (poors.owedFee + poors.owedCost) + owesCovered, 1e-9);
        check("...the treasury, whose insurance is against a default and not a fire, pays no claim", hm.flow(HomeMarket.LOSS_INSURED) == 0);
        close("...so what is owed on homes fell by what was repaid and what was lost", owed - owedOnHomes(g), paid + short1, 1e-9 * owed);
        // the estate and the leaver
        close("an owner who owed nothing has the lot's money and nothing for the house", hm.flow(HomeMarket.NET_DEFAULTED), 4 * x * plot, 1e-9 * price);
        close("an estate's lots are its heirs', less what it owed", hm.flow(HomeMarket.NET_HEIRS), 2 * x * plot - x * .001 * price, 1e-9 * price);
        close("...and the city's savings moved by those and by what the owners paid", after.savings() - before.savings(), 4 * x * plot + 2 * x * plot - x * .001 * price - theirs - ablePays, 1e-9 * price);
        check("a leaver's lot is the bank's, its loan being more", hm.flow(HomeMarket.NET_OUTBOUND) == 0);
        // the treasury and Real Estate
        double claimedTax = x * poors.owedTax + x * .001 * price;
        close("the treasury paid for the ground and was paid the taxes owed on the homes", treasury - g.getCash(), land - claimedTax, 1e-9 * land);
        close("Real Estate's part of the ground's price is what is not the owners'", hm.flow(HomeMarket.LAND_OF_DESTROYED), 27 * x * plot, 1e-9 * land);
        double costs = hm.flow(HomeMarket.CLAIM_COSTS), fees = hm.flow(HomeMarket.CLAIM_FEES);
        close("...and is in its till, or repaid on its loans, with the costs its owners were billed", after.realEstate() + after.pending() - before.realEstate() - before.pending(), land - 27 * x * plot + costs, 1e-9 * land);
        close("and every dollar is somebody's: the pools hold what they held", after.total() + hm.accountCash() + hm.flow(HomeMarket.NET_OUTBOUND), before.total() + accounts, 1e-9 * before.total());
        check("...a home's loss counted once: " + hm.flow(HomeMarket.HOMES_DESTROYED) + " homes", near(hm.flow(HomeMarket.HOMES_DESTROYED), 27 * x) && fees >= 0);
        check("the homes that stand are no order's to take down", g.demolishable(t) == bm.removable(t) && bm.removable(t) < bm.getQuantity(t.getId()));
        check("none wanted, and a building with no homes, lose nothing", g.homesDestroyed(t, 0) == 0 && g.homesDestroyed(bm.getTemplates().stream().filter(b -> b != null && b.getHousingRecipe() == null).findFirst().orElse(null), 5) == 0);
        // the bank's capital: what is owed on a home that is gone has no property behind it, and weighs as a card does
        AshbourneMendsCheck.refreshBank(g);
        double cardsOwed = 0, secured = 0, unsecured = 0;
        for (Household c : hb.cells()) {
            cardsOwed += c.debt() * c.households();
            for (Map.Entry<HomeKey, HomePosition> e : c.homePositions().entrySet()) {
                if (e.getKey().lost()) unsecured += e.getValue().balance * c.households();
                else if (!e.getKey().insured()) secured += e.getValue().balance * c.households();
            }
        }
        double families = 0;
        for (Bank.WeightRow row : g.getBank().weightTable()) if (row.book() == Bank.Book.FAMILIES) families = row.weighted();
        check("fixture: a loan is owed on homes that stand, and on homes that are gone, an insured one's too", secured > 0 && unsecured > owesPoor && stillCovered.balance > 0);
        close("what is owed on a home that is gone, insured or not, weighs RISK_HOUSEHOLD and not a mortgage's weight: no property secures it", families,
                cardsOwed * Bank.RISK_HOUSEHOLD + unsecured * Bank.RISK_HOUSEHOLD + (secured + hm.cohortLoans(false)) * Bank.RISK_UNINSURED_MORTGAGE, 1e-9 * families);
        double owedThen = owedOnHomes(g), repaidThen = g.getBank().getHomeRepaid(), writtenThen = g.getBank().getHomeWrittenOff();
        check("more than stand takes every one, and no title is left of it", g.homesDestroyed(t, 1_000_000) == standing - n && bm.getQuantity(t.getId()) == 0 && conveyed(inv, t) == 0 && positionHomes(g, key) == 0
                && hm.cohorts().isEmpty());
        boolean onlyLost = true;
        for (Household c : hb.cells()) for (Map.Entry<HomeKey, HomePosition> e : c.homePositions().entrySet()) if (e.getKey().recipe() == t.getId()) onlyLost &= e.getKey().lost() && e.getValue().homes == 0;
        check("...but what is still owed on them: " + owedOnHomes(g), onlyLost && owedOnHomes(g) > owesPoor + owesCovered && poor.homePositions().size() == 1 && covered.homePositions().size() == 1);
        close("...which, with what was repaid and written off of it, is what was owed", owedThen - owedOnHomes(g), g.getBank().getHomeRepaid() - repaidThen + g.getBank().getHomeWrittenOff() - writtenThen, 1e-9);

        // what is still owed: the households behind on it default as an owner's do, and then it is the lender's loss, that month
        HomePosition debt = poor.homePositions().get(kind.destroyed()).copy();
        double writtenDef = g.getBank().getHomeWrittenOff(), shutDef = poor.shutOut(), owedDef = owedOnHomes(g), lossOther = hm.flow(HomeMarket.LOSS_OTHER);
        check("fixture: some of them are behind, and of the insured none", debt.behind > 0 && covered.homePositions().get(insuredKind.destroyed()).behind == 0);
        Cash def0 = cashOf(g);
        hm.intakeDefaults(g, hb);
        double g1 = HomeMarket.DEFAULT_RATE * debt.behind, part = g1 / debt.lost;
        close("the share of the debt of those who default (DEFAULT_RATE of the ones behind) is written off that month", g.getBank().getHomeWrittenOff() - writtenDef, part * debt.balance * 1000, 1e-9);
        close("...with what they owed the city and the building", hm.flow(HomeMarket.LOSS_OTHER) - lossOther, HomeMarket.DEFAULT_RATE * (debt.owedFee + debt.owedCost + debt.owedTax + debt.owedLoan) * 1000, 1e-9);
        close("...and they are shut out of credit, by the default and not the fire", poor.shutOut() - shutDef, g1, 1e-9);
        HomePosition rest = poor.homePositions().get(kind.destroyed());
        close("...the others owe the rest", rest.balance, (1 - part) * debt.balance, 1e-9);
        check("...fewer of them, and as many fewer behind", near(rest.lost, debt.lost - g1) && near(rest.behind, debt.behind - g1));
        check("...no home is sold for it, no claim is made of the insurer and no cash moves", hm.cohorts().isEmpty() && hm.flow(HomeMarket.LOSS_INSURED) == 0 && cashOf(g).total() == def0.total());
        // ...an insured one's as the others': the insurer's cover ends with the home
        covered.homes.get(insuredKind.destroyed()).behind = covered.homes.get(insuredKind.destroyed()).lost;
        double claimsDef = g.getBank().getInsuranceClaims(), coveredOwes = covered.homePositions().get(insuredKind.destroyed()).balance * 1000, writtenCov = g.getBank().getHomeWrittenOff(), restOwes = rest.balance * 1000 * HomeMarket.DEFAULT_RATE * rest.behind / rest.lost;
        hm.intakeDefaults(g, hb);
        close("an insured owner's default on it is the bank's loss as another's is", g.getBank().getHomeWrittenOff() - writtenCov, HomeMarket.DEFAULT_RATE * coveredOwes + restOwes, 1e-9);
        check("...no claim", g.getBank().getInsuranceClaims() == claimsDef);
        // ...an estate pays what it had left to pay it with, a leaver nothing
        HomePosition dead = poor.homePositions().get(kind.destroyed()).scaled(100);
        double paidOn = .25 * (dead.owedTax + dead.owedLoan + dead.balance), repaidDead = g.getBank().getHomeRepaid(), writtenDead = g.getBank().getHomeWrittenOff(), bankCash = g.getBank().getCash();
        hm.takeIn(g, List.of(new HomeFlow(poor.key(), kind.destroyed(), dead, paidOn)), HomeMarket.Kind.ESTATE);
        close("an estate's cash repays what it owed on a lost home, as far as it goes", g.getBank().getCash() - bankCash + (dead.owedTax > 0 ? Math.min(paidOn, dead.owedTax) : 0), paidOn, 1e-9);
        close("...the rest of the principal is the bank's loss", g.getBank().getHomeWrittenOff() - writtenDead + g.getBank().getHomeRepaid() - repaidDead, dead.balance, 1e-9);
        close("...and the flow is the estates'", hm.flow(HomeMarket.ESTATES_PAID_ON_LOST), paidOn, 1e-12);
        writtenDead = g.getBank().getHomeWrittenOff();
        bankCash = g.getBank().getCash();
        hm.takeIn(g, List.of(new HomeFlow(null, kind.destroyed(), dead)), HomeMarket.Kind.OUTBOUND);
        check("a leaver's is a loss whole: no cash, no cohort", near(g.getBank().getHomeWrittenOff() - writtenDead, dead.balance) && g.getBank().getCash() == bankCash && hm.cohorts().isEmpty());
        lostDebtAlone();

        // a city that cannot pay: the ground is abandoned, and the owner owes the whole loan
        HousingInventory.Stock s2 = pickClass(g, false, 10, key.recipe());
        check("fixture: another freehold class stands", s2 != null);
        if (s2 == null) return;
        BuildingsTemplate t2 = bm.getTemplate(s2.key().recipe());
        double price2 = classCapital(g, s2.key());
        poor.homes.clear();
        poor.savings = 0;
        giveTitles(g, s2.key(), 4);
        HomeKey kind2 = new HomeKey(s2.key().recipe(), s2.key().dwelling(), false);
        poor.homes.put(kind2, heldPosition(g, false, 4, price2, .5 * price2, rate, 0, 0, 0, 0).scaled(1.0 / 1000));
        g.setCashForTest(0);
        double wrote = g.getBank().getHomeWrittenOff(), loans2 = owedOnHomes(g), landPaid = hm.flow(HomeMarket.LAND_OF_DESTROYED);
        long half = bm.getQuantity(t2.getId()) / 2;
        double x2 = (double) half / bm.getQuantity(t2.getId());
        Cash b2 = cashOf(g);
        g.homesDestroyed(t2, half);
        check("a city with no cash pays nothing for the ground, and nothing is written off", hm.flow(HomeMarket.LAND_OF_DESTROYED) == landPaid && g.getBank().getHomeWrittenOff() == wrote);
        close("...the whole loan on the homes lost is owed still", poor.homePositions().get(kind2.destroyed()).balance * 1000, x2 * 4 * .5 * price2, 1e-9);
        close("...and with the homes that stand, all that was", owedOnHomes(g), loans2, 1e-9);
        close("...no dollar made or lost", cashOf(g).total(), b2.total(), 1e-9 * Math.max(1, Math.abs(b2.total())));

        // a common project: the facility's owners, the account and the pool
        HousingInventory.Stock cs = pickFacility(g, 10);
        check("fixture: a common class with a facility stands", cs != null);
        if (cs == null) return;
        BuildingsTemplate ct = bm.getTemplate(cs.key().recipe());
        double cprice = classCapital(g, cs.key());
        giveTitles(g, cs.key(), 8);
        rich.homes.clear();
        rich.homes.put(new HomeKey(cs.key().recipe(), cs.key().dwelling(), false), totalPosition(8, cprice, 0, 0, 0, 0, 0, 0).scaled(1.0 / 1000));
        hm.refreshShare(g, ct.getId());
        hm.strikeCharges(g);
        hm.settleCommon(g, Map.of(ct.getId(), .01 * cprice));
        double share = hm.commonShare(g, ct.getId()), held = hm.heldElsewhere(g, ct), kept = hm.account(ct.getId()).cash;
        g.setCashForTest(1e6 * price);
        long all = bm.getQuantity(ct.getId()), third = all / 3;
        double cland = g.getLandManager().buybackPriceFor(third * ct.getLandSqFt(), ct.getSector(), Game.groundUse(ct)), lands = hm.flow(HomeMarket.LAND_OF_DESTROYED);
        g.homesDestroyed(ct, third);
        check("...the account and the facility hold it written the moment the structures are gone, for the next bill and the save", near(hm.account(ct.getId()).share, share) && near(commonOf(g, ct.getId()), share));
        close("a common project's owners have their titles' share of its ground, the facility's in it", hm.flow(HomeMarket.LAND_OF_DESTROYED) - lands, cland * held, 1e-9 * cland);
        close("...hold the share of what stands they held", hm.heldElsewhere(g, ct), held, 1e-12);
        close("...and of the account, whose cash is theirs still", hm.commonShare(g, ct.getId()), share, 1e-12);
        check("...to the cent", hm.account(ct.getId()).cash == kept && near(titlesOf(g, ct, HH_OWNER), 8.0 * (all - third) / all));
        g.homesDestroyed(ct, all);
        check("...and nothing, when none stands", hm.account(ct.getId()).share == 0 && commonOf(g, ct.getId()) == 0);
        hm.settleCommon(g, Map.of());
        check("a project all lost leaves no title, no share and no call", conveyed(inv, ct) == 0 && hm.commonShare(g, ct.getId()) == 0 && hm.account(ct.getId()).callDue == 0);

        // live: a village whose families own homes, three in four of every class burnt, and the months after
        Game v = ownerVillage("ho1-fire-live");
        HomeMarket vm = marketOf(v);
        vm.setHouseholdBuying(true);
        for (int m = 1; m <= 8; m++) {
            if (m % 6 == 1) { setQuotes(v, vm, 1.3); v.getHouseholdBalance().receiveCash(richCell, v.getHouseholdBalance().cellByKey(richCell).households() * 6 * cheapestQuote); }
            ParkingCheck.play(v, 0);
        }
        double owned = positionHomes(v, null), loans = owedOnHomes(v);
        check("fixture: families own homes in the village, on loans (" + owned + " homes, " + loans + " owed)", owned > 1 && loans > 0);
        // ...one of them bought out by the city and ordered down the same month: it is the order's, not the fire's
        BuildingManager vb = v.getBuildingManager();
        BuildingsTemplate ordered = null;
        for (BuildingsTemplate b : vb.getTemplates()) if (b.getHousingRecipe() != null && vb.removable(b) >= 3 && vb.removable(b) < vb.getQuantity(b.getId())) { ordered = b; break; }
        v.setCashForTest(1e9);
        check("fixture: a kind of building families own some of, of which the city buys out and orders down a third", ordered != null && v.buyOutAndDemolish(ordered, vb.removable(ordered) / 3));
        long burnt = 0;
        double expect = 0;
        for (BuildingsTemplate b : v.getBuildingManager().getTemplates()) {
            if (b.getHousingRecipe() == null || v.getBuildingManager().getQuantity(b.getId()) < 1) continue;
            long q = vb.getQuantity(b.getId()), exposed = q - vb.getControl().closingOf(b.getId()), take = exposed * 3 / 4;
            expect += exposed > 0 ? titlesOf(v, b, HH_OWNER) * (exposed - take) / exposed : 0;
            burnt += v.homesDestroyed(b, take);
        }
        close("three in four of every class with four standing are gone (" + burnt + "), and the families' homes in them", positionHomes(v, null), expect, 1e-9);
        long orderedLeft = ordered == null ? 0 : vb.getQuantity(ordered.getId()) - vb.getControl().closingOf(ordered.getId());
        double owedLost = lostOwed(v), owers = lostOwers(v);
        check("the owners the lot and the savings did not clear owe what is left (" + owers + " households, " + owedLost + ")", owedLost > 0 && owers > 0);
        double lastOwed = owedLost, allOwed = owedOnHomes(v), rolled = 0;
        boolean fell = true, booked = true;
        for (int m = 1; m <= 24; m++) {
            ParkingCheck.play(v, 0);
            double owedNow = lostOwed(v), owedAll = owedOnHomes(v);
            Bank vb1 = v.getBank();
            fell &= owedNow < lastOwed;
            booked &= Math.abs(vb1.getHomeMortgageBook() - owedAll) <= 1e-6 * Math.max(1, owedAll);
            rolled = Math.max(rolled, Math.abs(owedAll - (allOwed + vb1.getHomeLent() - vb1.getHomeRepaid() - vb1.getHomeWrittenOff() - vb1.getInsuranceClaims())) / Math.max(1, owedAll));
            allOwed = owedAll;
            lastOwed = owedNow;
            if (m > 3) { String bad = unexplained(v); if (bad != null) check("the books of month " + m + " after the fire: " + bad, false); continue; }
            if (m == 1 && ordered != null) check("the order closes as it would have, and what the fire and the order left stands (" + orderedLeft + " " + ordered.getName() + ")", vb.getQuantity(ordered.getId()) == orderedLeft);
            audited(v, "the month " + m + " after the fire");
            check("...the titles are the positions", titlesOff(v) < 1e-9);
        }
        check("...and the city's families still own homes and pay for them", positionHomes(v, null) > 0 && v.getHouseholdBalance().homeBillsPaid() > 0);
        check("what is owed on the lost homes falls in every month of two years, by what is paid and what defaults (" + owedLost + " to " + lastOwed + ")", fell && lastOwed > 0);
        check(String.format("...the bank's book being what is owed on every home, lost or standing, and what it was the month before with what was lent, repaid and lost since (worst %.1e)", rolled), booked && rolled < 1e-9);
    }

    /** What the households owe on homes they lost, and how many of them do. */
    static double lostOwed(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) for (Map.Entry<HomeKey, HomePosition> e : c.homePositions().entrySet()) if (e.getKey().lost()) t += e.getValue().balance * c.households();
        return t;
    }

    static double lostOwers(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) t += c.owingOnLost() * c.households();
        return t;
    }

    /** The share of a recipe's facility its common account holds, as the pool has it written. */
    static double commonOf(Game g, int recipe) {
        for (Parking.PoolState p : g.getSectors().realEstate().parking().forSave().pools) if (p.recipe == recipe) return p.commonShare;
        return -1;
    }

    /** What is left of a loan on a home that was lost, alone: its own contract's payments to its last month, its arrears after them. */
    static void lostDebtAlone() {
        double loan = 300_000, rate = .05;
        HouseholdBalance b = loansTown(x -> rate), whole = loansTown(x -> rate);
        lend(b, 0, false, 200, 200 * loan, rate, AM);
        lend(whole, 0, false, 200, 200 * loan, rate, AM);
        for (int m = 0; m < 24; m++) { loansMonth(b, 0); loansMonth(whole, 0); }
        HomePosition lost = b.loseHomes(1, 1).get(0).total().scaled(.4);
        lost.homes = lost.basis = 0;
        lost.lost = 200;
        HomeKey owed = LOANS.destroyed();
        Household cell = loansCell(b);
        check("a debt on a home that stands is not one on a lost home", refusedIAE(() -> b.oweOnLost(cell.key(), LOANS, lost)));
        b.oweOnLost(cell.key(), owed, lost);
        check("no home, no owner, and a fifth of the households owing on one", cell.owners() == 0 && near(cell.owingOnLost(), .2) && near(cell.lostHomePayment() * 1000, .4 * paymentOf(whole)));
        double worst = 0;
        for (int m = 24; m < AM; m++) {
            double bill = loansMonth(b, 0), of = loansMonth(whole, 0);
            worst = Math.max(worst, Math.max(Math.abs(bill - .4 * of) / of, Math.abs(balanceOf(b) - .4 * balanceOf(whole)) / Math.max(1, balanceOf(whole))));
            if (m == AM - 2) check("...owed until its contract's last month", balanceOf(b) > 0 && cell.homePositions().containsKey(owed));
        }
        check(String.format("four tenths of a loan left is billed and owed as four tenths of the loan, in every month of its life (worst %.1e)", worst), worst < 1e-9);
        check("...repaid with its last payment, and nothing is kept of it", cell.homePositions().isEmpty() && b.homeContracts().of(false).isEmpty());

        // unfunded: the share of the households that owe bears its part of the cell's hole, and goes behind
        HouseholdBalance u = loansTown(x -> rate);
        lend(u, 0, false, 200, 200 * loan, rate, AM);
        HomePosition all = u.loseHomes(1, 1).get(0).total();
        all.homes = all.basis = 0;
        all.lost = 200;
        Household uc = loansCell(u);
        u.oweOnLost(uc.key(), owed, all);
        double bill = u.settleOwners(uc, .5 * HomeLoan.payment(loan, rate, AM));           // half a payment for each household: a fifth of them bear a tenth of one
        HomePosition q = uc.homePositions().get(owed);
        close("a hole is borne by the households that owe, in their share of it", uc.unfunded, .5 * HomeLoan.payment(loan, rate, AM) * .8, 1e-9);
        close("...half of their bill unpaid is owed beside the contract", q.owedLoan + q.latePrincipal, bill / 2, 1e-9);
        close("...and they go behind toward that share of them, over ARREARS_MONTHS", q.behind, .2 * .5 / HomeMarket.ARREARS_MONTHS, 1e-9);
        // ...and what is behind once the loan is done is due whole
        for (int m = 1; m < AM; m++) u.settleOwners(uc, .25 * HomeLoan.payment(loan, rate, AM));
        double left = uc.homePositions().get(owed).owed();
        check("fixture: the loan done, something is behind (" + left + ")", u.homeContracts().of(false).isEmpty() && left > 0);
        double month = uc.homePositions().get(owed).rateWeight / 12;
        close("the loan done, what is behind is billed whole, with the month's interest on it", u.settleOwners(uc, 0), left + month, 1e-9);
        check("...and paid, it is gone", uc.homePositions().isEmpty());

        // REV-HL2 r3: an owner's hole falls on its shopping first, as a renter's does; the mortgage is the first of the priority debts
        HouseholdBalance w = loansTown(x -> rate);
        lend(w, 0, false, 200, 200 * loan, rate, AM);
        HomePosition wAll = w.loseHomes(1, 1).get(0).total();
        wAll.homes = wAll.basis = 0;
        wAll.lost = 200;
        Household wc = loansCell(w);
        w.oweOnLost(wc.key(), owed, wAll);
        double pay = HomeLoan.payment(loan, rate, AM), shop = 2 * pay;
        double wBill = w.settleOwners(wc, shop, shop);                                  // a hole as deep as the month's shopping, no deeper
        HomePosition wq = wc.homePositions().get(owed);
        check("fixture: the households that owe were billed (" + wBill + ")", wBill > 0);
        check("a hole within the shopping leaves the home's bill paid: nothing owed beside the contract, nobody behind ("
                + (wq.owedLoan + wq.latePrincipal) + ", " + wq.behind + ")", wq.owedLoan + wq.latePrincipal == 0 && wq.behind == 0);
        close("...and the whole hole is still the cell's, the shops' to take back", wc.unfunded, shop, 1e-12);
        wBill = w.settleOwners(wc, shop + .5 * pay, shop);                              // half a payment past it, for each household
        wq = wc.homePositions().get(owed);
        close("past the shopping the households that owe bear their share of the rest: half of their bill unpaid", wq.owedLoan + wq.latePrincipal, wBill / 2, 1e-9);
        close("...and they go behind toward that share of them", wq.behind, .2 * .5 / HomeMarket.ARREARS_MONTHS, 1e-9);
    }


    /* ======= 41: what is common is shared over what stands (REV-HO1's second look, 2) ======= */

    /** How far what a recipe's account and its facility hold written is from the share its titles hold of what stands now. */
    static double shareOff(Game g, int recipe) {
        HomeMarket hm = marketOf(g);
        double live = hm.commonShare(g, recipe);
        return Math.max(Math.abs(hm.account(recipe).share - live), Math.abs(commonOf(g, recipe) - live));
    }

    static double billedOf(Game g, int recipe) {
        for (Parking.PoolState p : g.getSectors().realEstate().parking().forSave().pools) if (p.recipe == recipe) return p.billedShare;
        return -1;
    }

    /** A month, the households' buying off: the bays are billed at the share the titles hold of what stands, and the month after Real Estate and the account have the receipts at it. */
    static void nextBill(Game g, int recipe, String what) {
        Game back = reloaded(g, "after " + what);
        marketOf(back).setHouseholdBuying(false);                                          // a switch of the harness, not of the save
        check("the city that loads holds the shares written, to the bit", marketOf(back).account(recipe).share == marketOf(g).account(recipe).share && commonOf(back, recipe) == commonOf(g, recipe)
                && shareOff(back, recipe) < 1e-12);
        ParkingCheck.play(g, 0);
        double live = marketOf(g).commonShare(g, recipe), billed = billedOf(g, recipe), receipts = g.getSectors().realEstate().parking().receipts(recipe);
        check("the month after " + what + ": the bays are billed at the titles' share, and the account and the facility hold it written (" + billed + ")", near(billed, live) && live > 0 && receipts > 0 && shareOff(g, recipe) < 1e-12);
        ParkingCheck.play(back, 0);
        check("...as the city that loaded bills them", near(billedOf(back, recipe), billed) && Math.abs(back.getSectors().realEstate().parking().receipts(recipe) - receipts) <= 1e-6 * receipts
                && near(marketOf(back).account(recipe).share, marketOf(g).account(recipe).share));
        ParkingCheck.play(g, 0);
        double received = -1;
        for (Parking.PoolState p : g.getSectors().realEstate().parking().forSave().pools) if (p.recipe == recipe) received = p.commonReceived;
        close("...and the account is paid that share of the receipts", received, billed * receipts, 1e-9);
    }

    static void theSharesFollowTheStructures() {
        section("41. what is common is shared over what stands: the account's and the facility's shares are the titles' of it the moment a structure is completed, taken down or lost, and the bill and the save have them, nobody buying");
        Game g = ownerVillage("ho1-shares");
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        BuildingManager bm = g.getBuildingManager();
        hm.setHouseholdBuying(true);
        int recipe = -1;
        for (int m = 1; m <= 24 && recipe < 0; m++) {
            if (m % 6 == 1) { setQuotes(g, hm, 1.3); g.getHouseholdBalance().receiveCash(richCell, g.getHouseholdBalance().cellByKey(richCell).households() * 6 * cheapestQuote); }
            ParkingCheck.play(g, 0);
            for (HousingInventory.Stock s : inv.stock()) if (commonStock(s) && s.structures() >= 2 && hm.account(s.key().recipe()) != null && hm.commonShare(g, s.key().recipe()) > .02
                    && commonOf(g, s.key().recipe()) > 0 && g.getSectors().realEstate().parking().receipts(s.key().recipe()) > 0) recipe = s.key().recipe();
        }
        hm.setHouseholdBuying(false);
        check("fixture: families own homes of a project with a facility that bays are let in", recipe >= 0);
        if (recipe < 0) return;
        BuildingsTemplate t = bm.getTemplate(recipe);
        BuildingsStacks stack = bm.getStack(t);
        int r = recipe;
        double share0 = hm.commonShare(g, r);
        long n0 = stack.getQuantity();
        check("fixture: " + n0 + " " + t.getName() + ", " + share0 + " of them the families', written so", shareOff(g, r) < 1e-12);

        // completed: some that stand at once, and some through the gates
        check("fixture: one more is ordered, standing", ParkingCheck.build(g, HousingForms.of(r).code(), 1, true) && stack.getQuantity() == n0 + 1);
        close("a structure that is built stands among those the titles are a share of: written at once", hm.account(r).share, share0 * n0 / (n0 + 1), 1e-12);
        check("...in the facility too", shareOff(g, r) < 1e-12);
        check("fixture: two more are ordered, to be built", ParkingCheck.build(g, HousingForms.of(r).code(), 2, false) && stack.getUnderConstruction() == 2 && hm.account(r).share == share0 * n0 / (n0 + 1));
        check("...a site is no structure: nothing moved", shareOff(g, r) < 1e-12);
        stack.advanceConstruction(1e12);
        check("...and they are finished", stack.getQuantity() == n0 + 3 && stack.getUnderConstruction() == 0);
        close("a structure that is finished: written at once", hm.account(r).share, share0 * n0 / (n0 + 3), 1e-12);
        check("...in the facility too", shareOff(g, r) < 1e-12);
        nextBill(g, r, "a completion");

        // taken down: Real Estate's own
        double before = hm.commonShare(g, r);
        long n1 = stack.getQuantity(), gone = Math.min(2, bm.removable(t));
        check("fixture: Real Estate owns whole structures it can take down (" + gone + " of " + n1 + ")", gone > 0);
        check("fixture: they are taken down", bm.retire(t, gone) == gone);
        g.getLandManager().release(gone * t.getLandSqFt(), t.getSector(), Game.groundUse(t));
        close("a structure that is taken down: what is left is shared by the same titles, written at once", hm.account(r).share, before * n1 / (n1 - gone), 1e-9);
        check("...in the facility too", shareOff(g, r) < 1e-12 && hm.account(r).share > before);
        nextBill(g, r, "a demolition");

        // lost: titles and structures go together
        before = hm.commonShare(g, r);
        long n2 = stack.getQuantity(), lost = n2 / 2;
        double cash = hm.account(r).cash, claimed = hm.flow(HomeMarket.CLAIM_FEES);
        check("fixture: half of them burn (" + lost + " of " + n2 + ")", lost > 0 && g.homesDestroyed(t, lost) == lost);
        close("half the structures burnt, the titles in them gone with them: the share is what it was, and written so", hm.account(r).share, before, 1e-9);
        claimed = hm.flow(HomeMarket.CLAIM_FEES) - claimed;                                // what its owners were behind with and their plots paid
        check("...in the facility too, and the account's cash is its owners' still, with the fees their plots paid it (" + claimed + ")",
                shareOff(g, r) < 1e-12 && claimed >= 0 && near(hm.account(r).cash, cash + claimed));
        nextBill(g, r, "a fire");

        // too little of a seller's row to sell: Real Estate takes the title, and the owners' share is without it
        HousingInventory.Stock s = null;
        for (HousingInventory.Stock x : inv.stock()) if (x.key().recipe() == r && inv.owned(x.key(), HH_OWNER) > .01) s = x;
        check("fixture: families own homes of it yet", s != null);
        if (s == null) return;
        double price = classCapital(g, s.key());
        Household source = null;
        for (Household c : g.getHouseholdBalance().cells()) if (c.households() > 0 && cohortOf(hm, HomeMarket.Kind.DEFAULT, c.key(), s.key()) == null) source = c;
        String cell = source.key();
        double share1 = hm.commonShare(g, r), own1 = inv.owned(s.key(), RE_OWNER);
        hm.takeIn(g, List.of(new HomeFlow(cell, new HomeKey(r, s.key().dwelling(), false), totalPosition(5e-10, price, .2 * price, .05, 0, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        check("fixture: a remnant too little to list stands in a seller's row, the titles' share what it was", cohortOf(hm, HomeMarket.Kind.DEFAULT, cell, s.key()) != null && near(hm.commonShare(g, r), share1));
        hm.closeMonth(new HomeMarket.MonthContext(g, hm.infos(g)), hm.list(g, hm.infos(g)), List.of());
        check("a remnant Real Estate takes leaves the titles' share, written so to the bit", cohortOf(hm, HomeMarket.Kind.DEFAULT, cell, s.key()) == null && inv.owned(s.key(), RE_OWNER) > own1 && hm.commonShare(g, r) < share1
                && hm.account(r).share == hm.commonShare(g, r) && commonOf(g, r) == hm.commonShare(g, r));

        // a recipe nobody but Real Estate holds keeps no account
        for (HousingInventory.Stock x : inv.stock()) if (commonStock(x) && hm.account(x.key().recipe()) == null) {
            BuildingsTemplate o = bm.getTemplate(x.key().recipe());
            check("a structure of a project only Real Estate owns opens no account (" + o.getName() + ")", ParkingCheck.build(g, HousingForms.of(o.getId()).code(), 1, true) && hm.account(o.getId()) == null);
            break;
        }
    }

    /* ======= 8 to 12: the homes households own, as positions that move with the people ======= */

    static final HomeKey HOUSE = new HomeKey(1, "house", true);
    static final HomeKey CONDO = new HomeKey(2, "condo", false);
    /** A house that was destroyed, what was owed on it still owed. */
    static final HomeKey LOST = HOUSE.destroyed();
    static final HomeKey[] KINDS = {HOUSE, CONDO, LOST};
    /** The contracts these positions' loans are on, in every ledger that holds them: two of each kind, of two rates and two lives. */
    static final HomeContracts FIX = contracted(new HomeContracts());

    static HomeContracts contracted(HomeContracts c) {
        for (boolean insured : new boolean[]{false, true}) { c.open(0, insured, .06, 360); c.open(1, insured, .04, 300); }
        return c;
    }

    /** A ledger with those contracts. */
    static HouseholdBalance homeLedger() {
        HouseholdBalance b = new HouseholdBalance();
        contracted(b.homeContracts());
        return b;
    }

    /** ...and a town. */
    static Town homeTown() {
        Town t = new Town();
        contracted(t.bal.homeContracts());
        return t;
    }
    static final String[] FIELD = {"homes", "basis", "balance", "rate weight", "payment", "behind",
            "owed loan", "owed fee", "owed tax", "owed cost", "late principal", "late rate", "lost"};
    /** How close an average times a count, and back, must come: far inside any figure a position holds. */
    static final double TOL = 1e-9;

    /**
     * A position per household: `homes` is the share owning, the arrears are a quarter of the homes, every other
     * field is its own multiple of k, so a field read as another's cannot come out right, and it carries two loans.
     */
    static HomePosition holding(double homes, double k) {
        HomePosition p = new HomePosition();
        for (int f = 1; f < HomePosition.FIELDS; f++) p.field(f, f * k);
        p.homes = homes;
        p.behind = homes / 4;
        p.lost = 0;
        p.lend(FIX.get(true, 0), 2 * k);
        p.lend(FIX.get(true, 1), 3 * k + homes);
        p.restate(FIX, true);
        return p;
    }

    /** The same of a home that was lost: no home and no cost of one, and the households that owe on it. */
    static HomePosition owing(double lost, double k) {
        HomePosition p = holding(lost, k);
        p.homes = p.basis = 0;
        p.lost = lost;
        return p;
    }

    /** A share of a position, with another share of its arrears: its sums struck again. */
    static HomePosition part(HomePosition p, double share, double arrears) {
        HomePosition q = p.scaled(share);
        for (int f = 0; f < HomePosition.FIELDS; f++) if (HomePosition.arrears(f)) q.field(f, p.field(f) * arrears);
        q.restate(FIX, true);
        return q;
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
            if (!x.cell.equals(y.cell) || x.recipe != y.recipe || !x.dwelling.equals(y.dwelling) || x.insured != y.insured || x.lost != y.lost) return false;
            if (x.homes != y.homes || x.basis != y.basis || x.behind != y.behind || x.owedLoan != y.owedLoan || x.owedFee != y.owedFee || x.owedTax != y.owedTax || x.owedCost != y.owedCost
                    || x.latePrincipal != y.latePrincipal || x.lateRate != y.lateRate || x.lostHomes != y.lostHomes || x.from != y.from || !java.util.Arrays.equals(x.lent, y.lent)
                    || x.unit != y.unit || x.balance != y.balance || x.rateWeight != y.rateWeight || x.payment != y.payment) return false;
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
        Town t = homeTown();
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
        Town moving = homeTown();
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
        Town estates = homeTown();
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

        // What an elder owes on a house that was lost is a personal debt: paid from what is left of the savings once the card is, to the lender of it (HomeMarket.takeIn()).
        for (double owed : new double[]{300, 4000}) {
            Town owers = homeTown();
            Household ower = HouseholdFlowCheck.holds(owers.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE, ELDER_CELL), 500, 100, 2, 0, 20, 0, 0);
            HomePosition debt = owing(.3, 1);
            ower.homes.put(LOST, debt = part(debt, owed / debt.owed(), owed / debt.owed()));
            ower.homes.get(LOST).lost = .3;
            Household heirs = HouseholdFlowCheck.holds(owers.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, 30), 100, 0, 1, 0, 0, 0, 0);
            owers.expectRetired(FamilyStructure.ELDER_ALONE, ELDER_CELL - dead);
            double[][] beforeOwer = snapshot(owers.bal);
            HomePosition held = copyOf(ower, LOST);
            owers.bal.setFlows(0, 0, 0, 0, ELDER_DIES, 0, 0);
            owers.run();
            List<HomeFlow> owerEstate = owers.bal.takeHomesToEstate(), owerOut = owers.bal.takeHomesOutbound();
            HomeFlow f = flowFor(owerEstate, ower.key(), LOST);
            check("fixture: an elder who owes " + owed + " on a lost house, has 500 saved and owes 100 on a card", near(held.owed(), owed) && owerEstate.size() == 1 && f != null);
            if (f == null) continue;
            close("...its estate is the debt, in full", f.total().owed(), owed * dead, 1e-9);
            close("...and what is left of the savings to pay it, no more than it", f.cash(), Math.min(400, owed) * dead, 1e-12);
            close("...the heirs have the rest of the savings", heirs.savings * 30 - 100 * 30, Math.max(0, 400 - owed) * dead, 1e-9);
            check("...the card was paid as before, and the ones alive owe what they did", near(owers.bal.getEstateRepaid(), dead * 100) && sameExactly(copyOf(ower, LOST), held));
            conserved("an estate that owes on a lost house", beforeOwer, owers.bal, owerEstate, owerOut);
        }

        // One of a couple dies: the survivor, whole, in the alone cell, and the home with them.
        final double DIES = .1, COUPLES = 100;
        Town widowing = homeTown();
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
                sameClose(copyOf(widows, HOUSE), pairHouse, true) && sameClose(copyOf(widows, CONDO), pairCondo, true));
        check("...the couples left keep theirs", sameExactly(copyOf(pairs, HOUSE), pairHouse) && sameExactly(copyOf(pairs, CONDO), pairCondo));
        check("no estate was opened and nothing left the city", widowEstate.isEmpty() && widowOut.isEmpty());
        check("the owners, counted in households, are what they were",
                near(widowing.bal.ownerHouseholds(), COUPLES * (.9 + .05)));
        conserved("a partner's death", beforeWidow, widowing.bal, widowEstate, widowOut);
    }

    /** The mixed city of HouseholdFlowCheck's section 6, every count times s, with homes in most of its cells and a card bankruptcy in one. */
    static Town mixTown(double s) {
        Town mix = homeTown();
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
            else owned.get(i).homes.put(LOST, owing(.1, 2 + i));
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
        Town leavers = homeTown();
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
        Town bankrupt = homeTown();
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
        Town emptied = homeTown();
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
        Town claimed = homeTown();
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
        HouseholdBalance fold = homeLedger();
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
            fieldsHold &= !p.isEmpty() && p.behind <= p.holders() * (1 + TOL);
        check("...no position is empty, and none has more households behind than hold it", fieldsHold);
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

        HouseholdBalance bal = homeLedger();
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
            r.homes = .1; r.basis = 7; r.behind = .01; r.owedLoan = 2; r.latePrincipal = 1; r.from = i; r.lent = i == 0 ? new double[]{5, 4} : new double[]{3};
            rows.add(r);
        }
        twice.restoreHomePositions(rows, FIX.forSave());
        List<HomeRow> merged = twice.homePositionsForSave();
        check("two rows of one cell and kind in a save load as one position", merged.size() == 1 && near(merged.get(0).homes, .2)
                && near(merged.get(0).basis, 14) && near(merged.get(0).behind, .02) && near(merged.get(0).owedLoan, 4));
        check("...owing, loan by loan, what both owed", merged.get(0).from == 0 && java.util.Arrays.equals(merged.get(0).lent, new double[]{5, 7}) && near(merged.get(0).latePrincipal, 2)
                && near(got(twice.cellByKey(cell.key()), HOUSE, 2), 14) && near(got(twice.cellByKey(cell.key()), HOUSE, 3), 5 * .06 + 7 * .04));
    }

    /* ---- 12 ---- */
    static void saveRestoreAndCensus() {
        section("12. save and restore, the census copy, and the purchase, the default and the cash");

        HouseholdBalance bal = homeLedger();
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
        back.restoreHomePositions(rows, bal.homeContracts().forSave());
        check("restoring the rows into a fresh ledger gives the same rows, to the last bit", sameRows(rows, back.homePositionsForSave()));
        com.google.gson.Gson gson = new com.google.gson.Gson();
        List<HomeRow> viaJson = gson.fromJson(gson.toJson(rows), new com.google.gson.reflect.TypeToken<List<HomeRow>>() { }.getType());
        check("...and through Gson", sameRows(rows, viaJson));

        List<HomeRow> mark = bal.homePositionsForSave();
        HomeRow unknown = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        unknown.cell = "no such cell";
        HomeRow negative = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        negative.latePrincipal = -1e-6;
        HomeRow hair = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        hair.owedFee = -4e-19;
        HomeRow notFinite = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        notFinite.basis = Double.NaN;
        HomeRow crowded = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        crowded.homes = 1 + 2e-9;
        check("a restore refuses an unknown cell", refusedIAE(() -> bal.restoreHomePositions(List.of(unknown), FIX.forSave())));
        check("...a negative field", refusedIAE(() -> bal.restoreHomePositions(List.of(negative), FIX.forSave())));
        check("...but not a hair under nothing, what a subtraction of two equal sums leaves: a city is not lost to a rounding (BankCheck found -4e-19 a fee)",
                !refusedIAE(() -> new HouseholdBalance().restoreHomePositions(List.of(hair), FIX.forSave())));
        check("...a field that is not finite", refusedIAE(() -> bal.restoreHomePositions(List.of(notFinite), FIX.forSave())));
        check("...more homes in a cell than households", refusedIAE(() -> bal.restoreHomePositions(List.of(crowded), FIX.forSave())));
        check("...a bad row among good ones, and then nothing changed",
                refusedIAE(() -> bal.restoreHomePositions(List.of(rows.get(0), rows.get(1), negative), FIX.forSave())) && sameRows(mark, bal.homePositionsForSave()));
        HomeRow justFull = gson.fromJson(gson.toJson(rows.get(0)), HomeRow.class);
        justFull.homes = 1 + 1e-10; justFull.behind = 0;
        HouseholdBalance full = new HouseholdBalance();
        full.restoreHomePositions(List.of(justFull), FIX.forSave());
        check("...but not a rounding past one home a household", full.homePositionsForSave().size() == 1);
        bal.restoreHomePositions(null, null);
        check("a null list clears every position", records(bal) == 0 && bal.homePositionsForSave().isEmpty());
        bal.restoreHomePositions(rows, FIX.forSave());
        check("fixture: the positions are back", sameRows(rows, bal.homePositionsForSave()));

        // Owners, per cell and in the city.
        check("a cell's owners are the homes of every kind per household", near(bal.owners(couples.key()), .4) && near(bal.owners(elders.key()), 1));
        check("the city's owner households are the cells' owners times their households",
                near(bal.ownerHouseholds(), .4 * 200 + .5 * 100 + 1 * 10));
        check("owners of an unknown cell are refused", refusedIAE(() -> bal.owners("no such cell")));

        // The currency reform: money moves, counts do not.
        HouseholdBalance reform = new HouseholdBalance();
        reform.restoreHomePositions(rows, FIX.forSave());
        reform.redenominate(.01);
        boolean money = true, counts = true;
        for (HomeRow r : rows) for (HomeRow x : reform.homePositionsForSave()) if (r.cell.equals(x.cell) && r.recipe == x.recipe) {
            money &= near(x.basis, r.basis * .01) && near(x.lent[0], r.lent[0] * .01) && near(x.lent[1], r.lent[1] * .01) && near(x.latePrincipal, r.latePrincipal * .01)
                    && near(x.lateRate, r.lateRate * .01) && near(x.owedLoan, r.owedLoan * .01) && near(x.owedFee, r.owedFee * .01)
                    && near(x.owedTax, r.owedTax * .01) && near(x.owedCost, r.owedCost * .01);
            counts &= x.homes == r.homes && x.behind == r.behind;
        }
        check("a currency reform scales the cost, the mortgage, its weights and what is owed", money);
        check("...and leaves the homes and the homes behind as counts", counts);

        // The purchase.
        HouseholdBalance shop = homeLedger();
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
        HouseholdBalance bank = homeLedger();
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
        HomePosition taking = part(p, share, DEFAULT_RATE), keeping = part(p, 1 - share, 1 - DEFAULT_RATE);
        taking.behind = g;
        keeping.behind = p.behind - g;
        check("...they take the share of the cost and of every loan, and the rate of what is owed, in totals", positionIs(first.total(), taking, 200) && near(taking.homes, g));
        check("...the households still behind keep the rest", positionIs(behind.homePositions().get(HOUSE), keeping, 1) && near(keeping.homes, p.homes - g));
        check("...loan by loan (what went is owed, on no cell's contracts)", first.total().contracts() == 0
                && near(behind.homePositions().get(HOUSE).lentOn(0), p.lentOn(0) * (1 - share)) && near(behind.homePositions().get(HOUSE).lentOn(1), p.lentOn(1) * (1 - share)));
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
        HomePosition both = source.homePositions().get(HOUSE).copy().addScaled(source.homePositions().get(CONDO), 1);
        check("the census copy carries the positions, as the one sum a quote reads of them (no kind, no loan of them), to the unemployed who take the source's place, diluted by the arrivals the flows leave",
                projected.homePositions().size() == 1 && positionIs(projected.homePositions().values().iterator().next(), both, stayed) && near(projected.owners(), .75 * stayed));
        HomePosition lostOnes = new HomePosition();
        lostOnes.lost = .1;
        source.homes.put(LOST, lostOnes);
        Household owing = balance.housingCensusCells(families, fresh)[oi];
        check("...and what is owed on homes lost as another: its households own none", owing.homePositions().size() == 2 && near(owing.owners(), projected.owners())
                && near(owing.homePositions().values().stream().mapToDouble(of -> of.lost).sum(), .1 * stayed));
        source.homes.remove(LOST);
        check("the live cells still hold what they held", savedBefore.equals(gson.toJson(balance.homePositionsForSave())));
        check("a quote captures nothing, though a fifth of the households left in it",
                balance.takeHomesOutbound().isEmpty() && balance.takeHomesToEstate().isEmpty() && balance.takeHomesSpare().isEmpty());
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
    /** The bank's month lines appended after HO1's four: BWP1's window past-due increment, then LP1's four on the loans it sold. */
    static final int LINES_AFTER_HOME = 5;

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
        lent.lendHomeMortgage(HOME_LEND, true);
        lent.lendHomeMortgage(0, true);
        lent.lendHomeMortgage(-HOME_LEND, true);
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
        month.lendHomeMortgage(HOME_LEND, true);
        month.takeHomeMortgage(HOME_PRINCIPAL, HOME_INTEREST);
        month.writeOffHomeMortgages(HOME_LOSS);
        double[] lines = month.monthLinesToSave();
        // The vector is append-only: HO1's four were its end until BWP1 appended the window's past-due increment after them, and LP1 its
        // four on the loans it sold (the gain on a sale, the servicing, the interest passed on, the losses the buyers bore) after that.
        int n = lines.length - LINES_AFTER_HOME;
        check("the month's lines carry the four after the earlier lines, in the order lent, repaid, interest, written off, with BWP1's increment and LP1's four after them",
                lines[n - 4] == HOME_LEND && lines[n - 3] == HOME_PRINCIPAL && lines[n - 2] == HOME_INTEREST && lines[n - 1] == HOME_LOSS
                        && lines[n] == month.getWindowPastDueCost()
                        && lines[n + 1] == month.getPackageGains() && lines[n + 2] == month.getServicingFees()
                        && lines[n + 3] == month.getPassedInterest() && lines[n + 4] == month.getPassedLosses());
        Bank reloaded = new Bank();
        reloaded.restoreMonthLines(lines);
        check("...and a reloaded bank reads them back", reloaded.getHomeLent() == HOME_LEND && reloaded.getHomeRepaid() == HOME_PRINCIPAL
                && reloaded.getHomeInterest() == HOME_INTEREST && reloaded.getHomeWrittenOff() == HOME_LOSS);
        Bank older = new Bank();
        older.restoreMonthLines(java.util.Arrays.copyOf(lines, n - 4));
        check("...an older save's lines, without them (nor BWP1's after them), read none", older.getHomeLent() == 0 && older.getHomeRepaid() == 0
                && older.getHomeInterest() == 0 && older.getHomeWrittenOff() == 0 && older.getWriteOffs() == month.getWriteOffs());
        Bank scaled = midBank();
        scaled.lendHomeMortgage(HOME_LEND, true);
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

    /**
     * housingCarry() as it was written before it was split into parts: the harness's own copy of the old expression, off the public readers,
     * less the home's power since PW8 (the household pays its home's power to the utility itself, HomePower, so it is no part of what the home
     * costs its landlord to hold). The other terms keep their old order, so the sum is still the old one's to the bit.
     */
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
            java.util.Arrays.fill(wage, .01);
            em.updateWages(wage, null);
        }
        if (!(em.getPricePerWatt() > 0)) em.setPricePerWatt(.02);
        if (!(em.getPricePerWaterUnit() > 0)) em.setPricePerWaterUnit(.5);
        // ...and a tariff for the homes' power, which no rate case has heard before a month is recorded (PW8): a month at a watt's price a kWh.
        RateCase homesCase = g.getHomePower().rateCase();
        if (!(homesCase.tariff() > 0)) homesCase.record(.02 / PowerDispatch.MONTH_HOURS * 1000, 1000);
        check("fixture: its ground has a price and a tax rate, and no zone or slope prices it otherwise",
                em.getLandPricePerSqFt() > 0 && em.getTaxPolicy().effectiveMonthlyPropertyRate(re) > 0 && !em.valuesByRelief()
                        && sameBits(em.assessedLandValueOf(re), em.landValueOf(re)));
        check("fixture: the homes' rate case holds a tariff above nothing (" + homesCase.tariff() + ")", homesCase.tariff() > 0);

        /* ---- the carry, in parts ---- */
        int withRepairs = 0, withTax = 0, withPayroll = 0, withPower = 0, withWater = 0;
        boolean sameCarry = true, sameSum = true, powerKept = true;
        for (BuildingsTemplate t : homes) {
            EconomyManager.CarryParts p = em.housingCarryParts(t);
            double was = carryAsItWas(g, t);
            sameCarry &= sameBits(em.housingCarry(t), was);
            sameSum &= sameBits(p.total(), was);
            powerKept &= sameBits(p.power(), t.getElectricityConsumption() * homesCase.tariff() * PowerDispatch.MONTH_HOURS);
            if (p.repairs() > 0) withRepairs++;
            if (p.tax() > 0) withTax++;
            if (p.payroll() > 0) withPayroll++;
            if (p.power() > 0) withPower++;
            if (p.water() > 0) withWater++;
        }
        check("fixture: some template carries each part (repairs " + withRepairs + ", tax " + withTax + ", staff " + withPayroll
                + ", power " + withPower + ", water " + withWater + " of " + homes.size() + ")",
                withRepairs > 0 && withTax > 0 && withPayroll > 0 && withPower > 0 && withWater > 0);
        check("housingCarry() is the old expression less the home's power, to the bit, on every residential template (PW8: the household pays its home's power itself)", sameCarry);
        check("...and its parts but the power add to it to the bit, in its order", sameSum);
        check("...while its power part is the home's draw at the homes' tariff, the rate case's, over the month's hours, to the bit, kept for the heat the lender counts", powerKept);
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

        /* ---- no home is retired for money: HO1's law, no switch (4c1 restated this block: before it, an unwired landlord could still sell one) ---- */
        // the fixture CAUSES the condition that sells one today: doors to spare, the losing months run, a lot more room than the people need
        re.setSegments(1_000_000, 1_000_000, 0, 0, 0, 0);
        BusinessInvestment plans = g.getBusinessInvestment();
        plans.restoreLossMonths(java.util.Map.of(RE, BusinessInvestment.DISTRESS_LOSS_MONTHS + 1));
        plans.restoreOperatingLossMonths(java.util.Map.of(RE, BusinessInvestment.DISTRESS_LOSS_MONTHS + 1));
        double demand = 100, capacity = 1e9;
        var spare = plans.planRetirement(re, demand, capacity, 0);
        var distress = plans.planDistressRetirement(re, -1_000_000, 0);
        check("HO1 changed this: the fixture that made the landlord's spare-capacity rule sell a home plans none (" + spare.reason + ")", !spare.build);
        check("...nor its distress rule (" + distress.reason + ")", !distress.build);
        BuildingsTemplate someHome = homes.get(0);
        check("...at once, unwired: no gate lets a home go (the landlord's rule, and the funnel Game.retire() asks)", !re.mayRetire(someHome) && !em.mayRetireForMoney(someHome));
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
        check("...so the spare-capacity rule plans none still (" + spareAfter.reason + ")", !spareAfter.build);
        check("...and the distress rule plans none (" + distressAfter.reason + ")", !distressAfter.build);
        BuildingsTemplate shopTemplate = null;
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getHousingRecipe() == null && shop.key().equals(t.getSector())) { shopTemplate = t; break; }
        check("...while a building that is not a home is as retirable as it was", shopTemplate != null && em.mayRetireForMoney(shopTemplate));
        em.setHomesHeldElsewhere(null);
        check("unwired again, the law holds: the landlord may sell no home", !re.mayRetire(someHome) && !em.mayRetireForMoney(someHome));
    }

    /* ======= 15 to 20: the market for the homes households own (slice 4b1) ======= */

    static final HousingInventory.Owner RE_OWNER = HousingInventory.Owner.REAL_ESTATE, HH_OWNER = HousingInventory.Owner.HOUSEHOLD;
    static final double LANDLORD_YIELD = ham.citybuildersim.sectors.RealEstate.LANDLORD_YIELD;

    /** A city with every housing form built (n structures of each), priced, quoted and pooled as ParkingCheck's allocated() strikes it, on a scratch directory. */
    static Game homeCity(String label, int structures) {
        return homeCity(label, structures, g -> List.of(new HousingChoice.Demand("planner-adults", 80, 2, 0, true, 0, false, 1000)));
    }

    /** ...its one clearing made on the demand the caller builds from the city (the cells it wants leases for). */
    static Game homeCity(String label, int structures, java.util.function.Function<Game, List<HousingChoice.Demand>> demand) {
        java.io.PrintStream was = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            Game g = new Game(GameFiles.scratch(label));
            g.run();
            BuildingManager bm = g.getBuildingManager();
            EconomyManager em = g.getEconomyManager();
            var re = g.getSectors().realEstate();
            for (HousingForms.Form f : HousingForms.ALL) bm.addStack(bm.getTemplate(f.id()), structures, true);
            if (!(em.getLandPricePerSqFt() > 0)) em.setLandPricePerSqFt(.002);
            double[] wage = em.getWageRates();
            if (java.util.Arrays.stream(wage).noneMatch(w -> w > 0)) {
                java.util.Arrays.fill(wage, .01);
                em.updateWages(wage, null);
            }
            if (!(em.getPricePerWatt() > 0)) em.setPricePerWatt(.02);
            if (!(em.getPricePerWaterUnit() > 0)) em.setPricePerWaterUnit(.5);
            re.housingMarket().clear(g, demand.apply(g));
            re.parking().month(g, HouseholdBalance.HousingRoute.NONE);
            em.updateHousing();
            return g;
        } finally {
            System.setOut(was);
        }
    }

    /** Real Estate's homes all let: its listings cleared first, since a listing cannot stand on a home that is no longer vacant. */
    static void fullOccupancy(HousingInventory inv, HousingInventory.Key key) {
        inv.list(key, RE_OWNER, 0, 0);
        inv.occupy(key, RE_OWNER, inv.owned(key, RE_OWNER));
    }

    /** Utilities and wages at nothing, so that a home's operating carry is its repairs and its tax and the lender's value is a figure: the anchor rent asks 5.8% a year and no more. */
    static void lean(Game g) {
        EconomyManager em = g.getEconomyManager();
        em.setPricePerWatt(0);
        em.setPricePerWaterUnit(0);
        double[] wage = em.getWageRates();
        java.util.Arrays.fill(wage, 0);
        em.updateWages(wage, null);
    }

    static HomeMarket marketOf(Game g) { return g.getSectors().realEstate().homeMarket(); }
    static HousingInventory invOf(Game g) { return g.getBuildingManager().getHousingInventory(); }
    static boolean commonStock(HousingInventory.Stock s) { return s.recipe().mix().stream().mapToInt(HousingRecipe.Dwelling::count).sum() > 1; }

    /** A standing class of a common (or freehold) recipe with at least `homes` vacant homes of Real Estate's, not of recipe `skip`. */
    static HousingInventory.Stock pickClass(Game g, boolean common, double homes, int skip) {
        HousingInventory inv = invOf(g);
        for (HousingInventory.Stock s : inv.stock())
            if (commonStock(s) == common && s.structures() > 0 && s.key().recipe() != skip && inv.vacant(s.key(), RE_OWNER) >= homes) return s;
        return null;
    }

    /** The index-th working cell, made n households with this saving each. */
    static Household workingCell(Game g, int index, double households, double savingsEach) {
        int seen = 0;
        for (Household c : g.getHouseholdBalance().cells()) if (c instanceof WorkingHousehold) {
            if (seen++ == index) { c.households = households; c.savings = savingsEach; return c; }
        }
        return null;
    }

    static double classCapital(Game g, HousingInventory.Key key) {
        for (HousingMarket.ClassState c : g.getSectors().realEstate().housingMarket().classes()) if (c.key().equals(key)) return c.capital;
        return 0;
    }

    static double classAsk(Game g, HousingInventory.Key key) {
        for (HousingMarket.ClassState c : g.getSectors().realEstate().housingMarket().classes()) if (c.key().equals(key)) return c.ask;
        return 0;
    }

    /** phi of a standing recipe as the housing market strikes it, and the home's operating carry (1 - phi) w P, without any debt. */
    static double phiOf(Game g, HousingInventory.Stock s) {
        EconomyManager em = g.getEconomyManager();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(s.key().recipe());
        HousingForms.Form f = HousingForms.of(s.key().recipe());
        return f == null || s.structures() <= 0 ? 0
                : Parking.capital(f, Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t))).phi();
    }

    static double weightOf(HousingInventory.Stock s) { return s.dwelling().costWeight() / s.recipe().costWeight(); }

    /** One project of a standing class's form as built: its homes' capital, its optional facility's (structure and land) and the whole, at today's market value. */
    static Parking.Capital projectOf(Game g, HousingInventory.Stock s) {
        EconomyManager em = g.getEconomyManager();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(s.key().recipe());
        return Parking.capital(HousingForms.of(s.key().recipe()), Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t)));
    }

    /** What one home of a class was built for: its dwelling's own share of the structure and the land, and its weight of the facility where the project is held in common. */
    static double builtFor(Game g, HousingInventory.Stock s) {
        Parking.Capital c = projectOf(g, s);
        return HousingForms.of(s.key().recipe()).homeCapital(s.dwelling().id(), c.structure(), c.land()) + (commonStock(s) ? weightOf(s) * c.optional() : 0);
    }

    static double wholeOf(Game g, HousingInventory.Stock s) { Parking.Capital c = projectOf(g, s); return c.structure() + c.land(); }

    /** The capital Real Estate's housing debt is secured on: its own titles' and its projects' under construction. */
    static double collateralOf(Game g) {
        double k = 0;
        for (HousingInventory.Stock s : invOf(g).stock())
            if (invOf(g).owned(s.key(), RE_OWNER) + s.pipeline() > 0) k += (invOf(g).owned(s.key(), RE_OWNER) + s.pipeline()) * builtFor(g, s);
        return k;
    }

    /** What a home's weight of one structure's facility makes a month let in full at its anchor, after its carry. */
    static double facilityNormalOf(Game g, HousingInventory.Stock s) {
        if (!commonStock(s)) return 0;
        return weightOf(s) * (projectOf(g, s).optional() * LANDLORD_YIELD / 12
                - phiOf(g, s) * g.getEconomyManager().housingCarryParts(g.getBuildingManager().getTemplate(s.key().recipe())).total());
    }

    /** The manager's own people on one structure, billed as a taxable service: the pay, with the sector's sales tax passed on. */
    static double serviceOf(Game g, EconomyManager.CarryParts p) {
        double rate = g.getEconomyManager().getTaxPolicy().effectiveSalesRate(g.getSectors().realEstate());
        return p.payroll() / (1 - rate);
    }

    /** One structure's common budget (no facility): the roof's share of the repairs, the staff as billed and the water; no power since PW8, which the households pay the utility themselves. */
    static double budgetOf(Game g, HousingInventory.Stock s) {
        EconomyManager.CarryParts p = g.getEconomyManager().housingCarryParts(g.getBuildingManager().getTemplate(s.key().recipe()));
        return (1 - phiOf(g, s)) * (HomeMarket.COMMON_REPAIR * p.repairs() + serviceOf(g, p) + p.water());
    }

    /** Sets what a recipe's bays took in last (all structures'), as the parking clearing left it: its leases' bills, the whole of it on one of them. */
    static void seedReceipts(Game g, int recipe, double receipts) {
        Parking par = g.getSectors().realEstate().parking();
        Parking.State st = par.forSave();
        List<Parking.Lease> leases = new ArrayList<>();
        boolean billed = false;
        for (Parking.Lease l : st.leases) {
            if (l.home().recipe() != recipe) { leases.add(l); continue; }
            leases.add(new Parking.Lease(l.cell(), l.home(), l.optional(), l.extra(), billed ? 0 : receipts));
            billed = true;
        }
        if (!billed) for (HousingInventory.Stock s : invOf(g).stock()) if (s.key().recipe() == recipe) {
            leases.add(new Parking.Lease("seeded", s.key(), 0, 0, receipts));
            break;
        }
        st.leases = leases;
        for (Parking.PoolState p : st.pools) if (p.recipe == recipe) p.receipts = receipts;
        par.restore(st);
    }

    static double opCarryOf(Game g, HousingInventory.Stock s) {
        return (1 - phiOf(g, s)) * weightOf(s) * g.getEconomyManager().housingCarryParts(g.getBuildingManager().getTemplate(s.key().recipe())).total();
    }

    /** A class's NORMAL ask: the landlords' yield on its capital, or what carries it and the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). */
    static double normalAskOf(double capital, double op) {
        return Math.max(capital * LANDLORD_YIELD / 12, op * (1 + ham.citybuildersim.sectors.RealEstate.BUILD_MARGIN));
    }

    /** The cap rate of the restated V_L: the yield the normal net income (rent and facility) makes on the title's capital (not under MIN_CAP), plus PASS of the rate move, not under MIN_CAP in all. */
    static double capOf(double normal, double op, double facility, double title, double move) {
        return Math.max(HomeMarket.MIN_CAP, Math.max(HomeMarket.MIN_CAP, 12 * (normal - op + facility) / title) + HomeMarket.PASS * move);
    }

    /** V_L of a home with no facility: a freehold's, whose title is its rental capital. */
    static double lenderValue(double ask, double occupancy, double op, double capital, double move) {
        double noi = ask * occupancy - op;
        return noi > 0 ? 12 * noi / capOf(normalAskOf(capital, op), op, 0, capital, move) : 0;
    }

    /**
     * V_L at each standing class's NORMAL ask, full occupancy, its facility let in full at its anchor and the neutral rate is the title's
     * whole capital (the home's and its weight of the facility), whatever the carry: the cap rate is struck on the normal net income, so a
     * carry over the gross yield (a class that asks more than its anchor to carry itself) does not clamp it. Where even the normal net
     * income yields under MIN_CAP, the clamp holds and V_L is 12 NOI / MIN_CAP.
     */
    static void capitalAtTheNormalAsk(Game g, String which) {
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        g.getDebtManager().setPolicyRate(g.getDebtManager().neutralRate());
        for (HousingInventory.Stock s : inv.stock()) if (s.structures() > 0) fullOccupancy(inv, s.key());
        int counted = 0, unclamped = 0, heavy = 0, facilities = 0;
        boolean atCapital = true, capsHold = true;
        double heaviest = 0;
        for (HousingInventory.Stock s : inv.stock()) if (s.structures() > 0 && classCapital(g, s.key()) > 0) {
            double cap = classCapital(g, s.key()), op = opCarryOf(g, s), normal = normalAskOf(cap, op), was = classAsk(g, s.key());
            double fac = facilityNormalOf(g, s), title = cap + (commonStock(s) ? weightOf(s) * projectOf(g, s).optional() : 0);
            boolean clamped = 12 * (normal - op + fac) / title < HomeMarket.MIN_CAP;
            market.setAsk(s.key(), normal);
            Parking.Pool pool = g.getSectors().realEstate().parking().pool(s.key().recipe());
            if (pool != null && fac != 0) { facilities++; seedReceipts(g, s.key().recipe(), Math.max(0, pool.carry() + s.structures() * fac / weightOf(s))); }
            double v = hm.vL(g, s.key()), want = clamped ? Math.max(0, 12 * (normal - op + fac) / HomeMarket.MIN_CAP) : title;
            counted++;
            if (!clamped) unclamped++;
            if (12 * op / cap > LANDLORD_YIELD) heavy++;
            heaviest = Math.max(heaviest, 12 * op / cap);
            boolean fine = Math.abs(v - want) <= 1e-9 * Math.max(1, want);
            atCapital &= fine;
            capsHold &= hm.capRate(g, s.key()) >= HomeMarket.MIN_CAP;
            if (!fine) System.out.printf("   %s: V_L %.9g against %.9g, capital %.9g, normal ask %.9g, op %.9g%n", s.key(), v, want, cap, normal, op);
            market.setAsk(s.key(), was);
        }
        check(which + " fixture: classes stand (" + counted + "), some with a normal net rent that clears MIN_CAP (" + unclamped + "; the dearest to run: "
                + heaviest + " of its capital a year, " + heavy + " of them over the gross yield)", counted > 0 && unclamped > 0);
        check(which + " fixture: titles with a weight of a facility are among them (" + facilities + ")", facilities > 0);
        check(which + ": V_L is the title's capital, its weight of the facility's in it, at the normal ask, full occupancy, a facility let at its anchor and the neutral rate, where that clears MIN_CAP (and 12 NOI / MIN_CAP where it does not)", atCapital);
        check("...and no cap rate is under MIN_CAP", capsHold);
    }

    /** The bank is given the funding to lend `need` as insured home mortgages and then some: its deposits from abroad raised. */
    static void bankRoom(Game g, double need) {
        Bank b = g.getBank();
        if (b.homeLendingRoom(true) < 3 * need) b.setForeignDeposits(b.getForeignDeposits() + 30 * need);
    }

    static double citySavings(Game g) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells()) t += c.savings() * c.households();
        return t;
    }

    /** Where the cash is: households' savings, Real Estate's till, the bank's cash and what is repaid to it at the settle, the treasury. */
    record Cash(double savings, double realEstate, double bank, double pending, double treasury) {
        double total() { return savings + realEstate + bank + pending + treasury; }
    }

    static Cash cashOf(Game g) {
        EconomyManager em = g.getEconomyManager();
        // Real Estate's money: its cash and the upkeep sold that awaits its strike (4c1: the costs a cohort's sale pays it are booked so, and the audit counts them with its pool)
        return new Cash(citySavings(g), em.getSectorCash(g.getSectors().realEstate().key()) + g.getSectors().realEstate().pending().upkeepSold, g.getBank().getCash(),
                em.getBusinessDebtManager().getRepaidThisMonth(), g.getCash());
    }

    static HomePosition totalPosition(double homes, double price, double loanPerHome, double rate, double owedLoan, double owedFee, double owedTax, double owedCost) {
        HomePosition p = new HomePosition();
        p.homes = homes; p.basis = homes * price; p.balance = homes * loanPerHome; p.rateWeight = rate * p.balance;
        p.payment = HomeLoan.payment(p.balance, .04, 300); p.owedLoan = owedLoan; p.owedFee = owedFee; p.owedTax = owedTax; p.owedCost = owedCost;
        return p;
    }

    /** ...a cell's own to hold: its loan lent on the month's contract of its kind. */
    static HomePosition heldPosition(Game g, boolean insured, double homes, double price, double loanPerHome, double rate, double owedLoan, double owedFee, double owedTax, double owedCost) {
        HomePosition p = totalPosition(homes, price, 0, 0, owedLoan, owedFee, owedTax, owedCost);
        HomeContracts on = g.getHouseholdBalance().homeContracts();
        p.lend(on.get(insured, on.open(g.getMonth(), insured, rate, AM)), homes * loanPerHome);
        return p;
    }

    static HomeMarket.Cohort cohortOf(HomeMarket hm, HomeMarket.Kind kind, String cell, HousingInventory.Key key) {
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == kind && java.util.Objects.equals(c.cell, cell) && c.key().equals(key)) return c;
        return null;
    }

    static HomeMarket.Listing listingOf(List<HomeMarket.Listing> ls, HomeMarket.Kind kind, HousingInventory.Key key) {
        for (HomeMarket.Listing l : ls) if (l.cohort != null && l.cohort.kind == kind && l.key.equals(key)) return l;
        return null;
    }

    static HomeMarket.Listing realEstateListing(List<HomeMarket.Listing> ls, HousingInventory.Key key, boolean occupied) {
        for (HomeMarket.Listing l : ls) if (l.cohort == null && l.key.equals(key) && l.occupied == occupied) return l;
        return null;
    }

    /** Every recipe of the stock, once: its first class's stock row. */
    static List<HousingInventory.Stock> recipes(Game g) {
        List<HousingInventory.Stock> out = new ArrayList<>();
        HashSet<Integer> seen = new HashSet<>();
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.structures() > 0 && seen.add(s.key().recipe())) out.add(s);
        return out;
    }

    /* ---- 15 ---- */

    static void unitCharges() {
        section("15. unit charges: each part of a structure's carry is charged once, to a home, a title, Real Estate or the bays that pay for it");
        Game g = homeCity("home-market-charges", 20);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        Parking par = g.getSectors().realEstate().parking();
        // ...some of every class held by households and by an estate, so that no part is trivially Real Estate's
        for (HousingInventory.Stock s : inv.stock()) if (s.structures() > 0) {
            inv.transfer(s.key(), RE_OWNER, HH_OWNER, .3 * inv.vacant(s.key(), RE_OWNER), 0);
            inv.transfer(s.key(), RE_OWNER, HousingInventory.Owner.ESTATE, .1 * inv.vacant(s.key(), RE_OWNER), 0);
        }
        java.util.Map<HousingInventory.Key, HomeMarket.Charge> charges = hm.unitCharges(g);
        int common = 0, freehold = 0;
        boolean allTax = true, allParts = true, allWhole = true, allHeat = true, nonnegative = true;
        double owners = 0, deficits = 0, surpluses = 0, taxed = 0;
        for (HousingInventory.Stock s0 : recipes(g)) {
            int id = s0.key().recipe();
            BuildingsTemplate t = g.getBuildingManager().getTemplate(id);
            EconomyManager.CarryParts p = em.housingCarryParts(t);
            double phi = phiOf(g, s0), structures = s0.structures();
            double tax = 0, fee = 0, cost = 0, heat = 0, whole = 0, wholeOwners = 0, wholeEstate = 0, reOwn = 0;
            for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == id) {
                HomeMarket.Charge c = charges.get(s.key());
                double homes = s.homes();
                tax += homes * c.tax(); fee += homes * c.fee(); cost += homes * c.ownerCost(); heat += homes * c.heat();
                double each = c.tax() + c.fee() + c.ownerCost();
                whole += homes * each;
                wholeOwners += inv.owned(s.key(), HH_OWNER) * each;
                wholeEstate += inv.owned(s.key(), HousingInventory.Owner.ESTATE) * each;
                reOwn += inv.owned(s.key(), RE_OWNER) * each;
                owners += inv.owned(s.key(), HH_OWNER) + inv.owned(s.key(), HousingInventory.Owner.ESTATE);
                nonnegative &= c.tax() >= 0 && c.fee() >= 0 && c.ownerCost() >= 0 && c.heat() >= 0;
            }
            boolean isCommon = commonStock(s0);
            if (isCommon) common++; else freehold++;
            // PW8: no power in what the owners pay Real Estate, the facility's with it: the households pay their homes' power to the utility themselves
            double service = serviceOf(g, p), plain = p.repairs() + service + p.water();
            taxed += service - p.payroll();
            Parking.Pool pool = par.pool(id);
            // the facility's owners' due over what its bays took in: the whole facility's carry (no property tax, which the titles pay), less its receipts
            double receipts = isCommon && pool != null ? pool.receipts() : 0, facility = isCommon && pool != null ? structures * phi * plain : 0;
            if (facility > receipts) deficits++; else if (facility < receipts) surpluses++;
            allTax &= Math.abs(tax - structures * p.tax()) <= 1e-9 * Math.max(1, tax);
            double feeWant = isCommon ? Math.max(0, structures * (1 - phi) * (HomeMarket.COMMON_REPAIR * p.repairs() + service + p.water()) + facility - receipts) : 0;
            double costWant = isCommon ? structures * (1 - phi) * (1 - HomeMarket.COMMON_REPAIR) * p.repairs() : structures * (1 - phi) * plain;
            allParts &= Math.abs(fee - feeWant) <= 1e-9 * Math.max(1, feeWant) && Math.abs(cost - costWant) <= 1e-9 * Math.max(1, costWant);
            double heatWant = structures * (1 - phi) * p.power();   // PW8: an apartment's too, its fee holding no power
            allHeat &= Math.abs(heat - heatWant) <= 1e-9 * Math.max(1, heatWant);
            allWhole &= Math.abs(whole + receipts - structures * (p.total() + service - p.payroll())) <= 1e-9 * Math.max(1, whole);
            allWhole &= Math.abs(wholeOwners + wholeEstate + reOwn - whole) <= 1e-9 * Math.max(1, whole);
        }
        check("fixture: both kinds of recipe stand (" + common + " common, " + freehold + " freehold) and others hold homes (" + owners + ")",
                common > 0 && freehold > 0 && owners > 0);
        check("every charge is a figure at or over nothing", nonnegative);
        check("fixture: facilities stand that take in less than they cost (" + deficits + "; " + surpluses + " that take in more), and the manager's service is taxed (" + taxed + ")", deficits > 0 && taxed > 0);
        check("the tax of every home of a recipe adds to its structures' whole property tax: a title is assessed with its interest in the facility", allTax);
        check("the fees and the owner costs add to the recipe's repairs, the manager's service with its sales tax and the water, and the facility's carry over its receipts; the roof's share of the repairs through the fee; no power (PW8: the household pays its home's power itself)", allParts);
        check("every home's heat is its power, a house's and an apartment's: the lender counts it beside the fee, which holds no power (PW8: the owner pays its home's power itself)", allHeat);
        check("the homes' charges and the bays' receipts add to the whole template's carry with the tax on the service, once: owners' + estate's + Real Estate's own = every home's", allWhole);

        // ---- the tax is the per-home part of what Real Estate's roll no longer carries
        em.setHomesHeldElsewhere(t -> {
            double structures = 0, held = 0;
            for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == t.getId() && s.structures() > 0) {
                structures = s.structures();
                for (HousingInventory.Owner o : HousingInventory.Owner.values()) if (o != RE_OWNER) held += inv.owned(s.key(), o) * builtFor(g, s) / wholeOf(g, s);
            }
            return structures > 0 ? held / structures : 0;
        });
        double expected = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            double held = 0;
            for (HousingInventory.Owner o : HousingInventory.Owner.values()) if (o != RE_OWNER) held += inv.owned(s.key(), o);
            expected += held * charges.get(s.key()).tax();
        }
        check("fixture: the roll's tax on the homes held elsewhere is a figure (" + em.propertyTaxOnHomesHeldElsewhere() + ")", em.propertyTaxOnHomesHeldElsewhere() > 0);
        close("the owners' tax, home by home, is what Real Estate's roll no longer pays", expected, em.propertyTaxOnHomesHeldElsewhere(), 1e-9);
        em.setHomesHeldElsewhere(null);
    }

    /* ---- 16 ---- */

    static void lenderValue() {
        section("16. V_L, the quote's step, and Real Estate's listing pace");
        Game g = homeCity("home-market-lender-value", 40);
        lean(g);
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        DebtManager debt = g.getDebtManager();
        Bank bank = g.getBank();
        double neutral = debt.neutralRate();
        debt.setPolicyRate(neutral);
        HousingInventory.Stock pick = pickClass(g, false, 20, -1);
        for (HousingInventory.Stock s : inv.stock()) if (s.structures() > 0) fullOccupancy(inv, s.key());
        // ---- at the NORMAL ask, full occupancy and the neutral rate V_L is the home's capital: with the lean carry and with live wages and utilities
        capitalAtTheNormalAsk(g, "lean");
        Game live = homeCity("home-market-lender-live", 40);
        capitalAtTheNormalAsk(live, "live wages and utilities");

        HousingInventory.Stock s = pick;
        check("fixture: a freehold class to move", s != null);
        if (s == null) return;
        HousingInventory.Key key = s.key();
        double capital = classCapital(g, key), ask = classAsk(g, key), op = opCarryOf(g, s), owned = inv.owned(key, RE_OWNER);
        // ---- the way each input moves it
        market.setAsk(key, ask * 1.2);
        double up = hm.vL(g, key);
        close("a dearer ask raises V_L as the formula says", up, lenderValue(ask * 1.2, 1, op, capital, 0), 1e-9);
        check("...and above the capital", up > capital);
        market.setAsk(key, ask);
        inv.occupy(key, RE_OWNER, .5 * owned);
        double half = hm.vL(g, key);
        close("half the homes let: V_L is struck on half the rent", half, lenderValue(ask, .5, op, capital, 0), 1e-9);
        check("...and falls", half < capital);
        fullOccupancy(inv, key);
        debt.setPolicyRate(neutral + .02);
        double move = bank.homeMortgageRate(neutral + .02, true) - bank.homeMortgageRate(neutral, true);
        double dear = hm.vL(g, key);
        check("fixture: a dearer policy rate moves the lender's rate up (" + move + ")", move > 0);
        close("a policy rate two points above neutral: the cap rate passes PASS of the lender's rate move", dear, lenderValue(ask, 1, op, capital, move), 1e-9);
        check("...and V_L falls", dear < capital);
        double cheap = Math.max(0, neutral - .01);
        debt.setPolicyRate(cheap);
        double cheapMove = bank.homeMortgageRate(cheap, true) - bank.homeMortgageRate(neutral, true);
        close("a cheaper policy rate moves V_L the same way", hm.vL(g, key), lenderValue(ask, 1, op, capital, cheapMove), 1e-9);
        check("...up, as the lender's rate falls", cheapMove < 0 && hm.vL(g, key) > capital);
        debt.setPolicyRate(neutral);

        // ---- the listing pace: none at or under the reserve, SELL_PACE x stock x the gap's share over it, never past what Real Estate holds
        hm.list(g, hm.infos(g));
        HomeMarket.ClassRow row = hm.classRow(key);
        close("the quote opens at the class's capital", row.quote, capital, 1e-12);
        check("at the anchor (quote = V_L = cost) Real Estate lists nothing", row.listedVacant + row.listedOccupied < 1e-6 * owned);
        close("...the reserve is the home's value let, which is its cost", hm.reserve(g, key), capital, 1e-9);
        // a slump: the rents are at half, so the home is worth less let than another costs; the quote stands at the cost
        market.setAsk(key, ask * .5);
        double slump = hm.vL(g, key);
        check("fixture: rents at half, the home is worth less let than it costs (" + slump + " of " + capital + "), and the quote is over V_L by more than SELL_GAP",
                slump < .9 * capital && row.quote > slump * (1 + HomeMarket.SELL_GAP));
        hm.list(g, hm.infos(g));
        row = hm.classRow(key);
        close("a class with none empty over the year: the reserve is what another home costs", hm.reserve(g, key), capital, 1e-12);
        check("...so at a quote over V_L and no more than its cost Real Estate lists nothing (it does not sell under the cost of the home it would put up after)",
                row.quote > slump && row.listedVacant + row.listedOccupied == 0);
        setQuote(hm, key, .9 * capital);
        hm.list(g, hm.infos(g));
        check("...nor at nine tenths of its cost", hm.classRow(key).listedVacant + hm.classRow(key).listedOccupied == 0 && .9 * capital > slump);
        setQuote(hm, key, capital * (1 + .4 * HomeMarket.SELL_GAP));
        hm.list(g, hm.infos(g));
        row = hm.classRow(key);
        close("over its cost by .4 of SELL_GAP: it lists SELL_PACE x its stock x .4, tenants' homes", row.listedOccupied, HomeMarket.SELL_PACE * owned * .4, 1e-9);
        check("...none vacant (every home is let)", row.listedVacant == 0);
        // where the homes stand empty for good nobody would put another up: the reserve comes down to the home's value let at the year's mean
        double natural = HomeMarket.NATURAL_VACANCY;
        setEmpty(hm, key, natural);
        close("a class as empty as NATURAL_VACANCY over the year: the reserve is still the cost", hm.reserve(g, key), capital, 1e-12);
        for (double share : new double[] {.25, .5, .75}) {
            double e = natural * (1 + share), let = lenderValue(ask * .5, 1 - e, op, capital, 0);
            setEmpty(hm, key, e);
            close("...emptier than that by " + share + " of it: that share of the difference less, to the value let at the year's mean", hm.reserve(g, key), capital - share * (capital - let), 1e-9);
        }
        for (double e : new double[] {2 * natural, .3}) {
            setEmpty(hm, key, e);
            close("...twice as empty and over (" + e + "): the value let at the year's mean, and no more", hm.reserve(g, key), lenderValue(ask * .5, 1 - e, op, capital, 0), 1e-9);
        }
        double letThird = hm.reserve(g, key);
        check("fixture: nine tenths of the cost is over that by more than SELL_GAP (" + letThird + ")", .9 * capital > letThird * (1 + HomeMarket.SELL_GAP));
        setQuote(hm, key, .9 * capital);
        hm.list(g, hm.infos(g));
        close("...so there, at nine tenths of its cost, it lists the full pace (a city with a lasting surplus sells under what a home costs to build)",
                hm.classRow(key).listedOccupied, HomeMarket.SELL_PACE * owned, 1e-9);
        // the year's mean: one month's empty homes are a twelfth of it, and it is the mean and not the month the reserve reads
        setEmpty(hm, key, 0);
        market.setAsk(key, ask);
        inv.occupy(key, RE_OWNER, .5 * owned);
        check("fixture: half the homes empty this month, V_L is under the cost (" + hm.vL(g, key) + ")", hm.vL(g, key) < .9 * capital);
        close("half the homes empty this month and none before: the reserve has not moved", hm.reserve(g, key), capital, 1e-9);
        hm.list(g, hm.infos(g));
        hm.strikeTrades(g, hm.infos(g));
        close("...the month's end puts a VACANCY_LAG-th of it in the year's mean", hm.classRow(key).empty, .5 / HomeMarket.VACANCY_LAG, 1e-12);
        hm.list(g, hm.infos(g));
        hm.strikeTrades(g, hm.infos(g));
        close("...and the next month's end a VACANCY_LAG-th of what is left", hm.classRow(key).empty, .5 - .5 * Math.pow(1 - 1.0 / HomeMarket.VACANCY_LAG, 2), 1e-12);
        fullOccupancy(inv, key);
        setEmpty(hm, key, 0);
        // a home worth more let than it costs: V_L is the reserve
        market.setAsk(key, ask * 1.2);
        double v1 = hm.vL(g, key);
        check("fixture: rents up by a fifth, the home is worth more let than it costs (" + v1 + ")", v1 > 1.05 * capital);
        close("...and its value let is the reserve", hm.reserve(g, key), v1, 1e-9);
        setQuote(hm, key, (capital + v1) / 2);
        hm.list(g, hm.infos(g));
        check("a quote over its cost and under its value let: Real Estate lists nothing", hm.classRow(key).listedVacant + hm.classRow(key).listedOccupied == 0);
        setQuote(hm, key, v1 * (1 + .25 * HomeMarket.SELL_GAP));
        hm.list(g, hm.infos(g));
        close("...over its value let by a quarter of SELL_GAP: a quarter of the pace", hm.classRow(key).listedOccupied, HomeMarket.SELL_PACE * owned * .25, 1e-9);
        market.setAsk(key, ask);
        setQuote(hm, key, capital * (1 + 2 * HomeMarket.SELL_GAP));
        hm.list(g, hm.infos(g));
        row = hm.classRow(key);
        close("a gap past SELL_GAP: the full pace", row.listedOccupied, HomeMarket.SELL_PACE * owned, 1e-9);
        inv.occupy(key, RE_OWNER, owned - 1e-3);
        hm.list(g, hm.infos(g));
        row = hm.classRow(key);
        close("never past its stock: of 0.001 homes vacant it lists the 0.001, not the pace", row.listedVacant, 1e-3, 1e-6);
        check("...and what it lists is in the inventory's listings", Math.abs(inv.listed(key, RE_OWNER, false) - row.listedVacant) < 1e-12
                && Math.abs(inv.listed(key, RE_OWNER, true) - row.listedOccupied) < 1e-12);
        fullOccupancy(inv, key);

        // ---- the quote's step: sticky, toward the funded matches against the homes offered
        double q0 = hm.classRow(key).quote;
        hm.list(g, hm.infos(g));
        hm.strikeTrades(g, hm.infos(g));
        close("homes offered and none sought: the quote steps EPS / QUOTE_LAG down", hm.classRow(key).quote, q0 * (1 - HomeMarket.EPS / HomeMarket.QUOTE_LAG), 1e-12);
        double q1 = hm.classRow(key).quote;
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        double offered = 0;
        for (HomeMarket.Listing l : ls) if (l.key.equals(key)) offered += l.left;
        double wanted = 4 * offered;
        HomeMarket.Listing tenants = realEstateListing(ls, key, true);
        check("fixture: Real Estate lists tenants' homes of the class (" + offered + ")", tenants != null && offered > 0);
        if (tenants == null) return;
        hm.closePurchases(g, ls, hm.infos(g), List.of(new HomeMarket.Purchase(ls.indexOf(tenants), "nobody", 0, wanted)));
        hm.strikeTrades(g, hm.infos(g));
        double x = (wanted - offered) / wanted;
        close("four times as many sought as offered: the quote steps up by that share of EPS / QUOTE_LAG", hm.classRow(key).quote, q1 * (1 + HomeMarket.EPS * x / HomeMarket.QUOTE_LAG), 1e-9);
        check("...no closing is a stale month, and the month's trade is none", hm.classRow(key).stale >= 2 && hm.classRow(key).tradeQuantity == 0);
        // ---- a class that lists nothing, at a quote under V_L, with nothing sought: the quote leans to V_L (a landlord who could buy it for less than its rent does not ask less)
        market.setAsk(key, ask * 1.5);
        hm.list(g, hm.infos(g));
        double q2 = hm.classRow(key).quote, vL2 = hm.vL(g, key);
        check("fixture: nothing is listed at a quote under V_L", hm.classRow(key).listedVacant + hm.classRow(key).listedOccupied == 0 && q2 < vL2);
        hm.strikeTrades(g, hm.infos(g));
        close("nothing offered and nothing sought, the quote under V_L: it leans to V_L by 1/QUOTE_LAG of the gap (it does not step down)", hm.classRow(key).quote, q2 + (vL2 - q2) / HomeMarket.QUOTE_LAG, 1e-12);
        check("...so it rose, and is still under V_L", hm.classRow(key).quote > q2 && hm.classRow(key).quote < vL2);
        market.setAsk(key, ask);
    }

    /* ---- 17 ---- */

    static void closing() {
        section("17. one closing, Real Estate to a household cell: titles once, cash once, the premium financed, its debt prepaid first");
        Game g = homeCity("home-market-closing", 40);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        String RE = re.key();
        Bank bank = g.getBank();
        BusinessDebtManager lender = em.getBusinessDebtManager();
        HousingInventory.Stock s = pickClass(g, false, 20, -1);
        check("fixture: a freehold class stands with homes to sell", s != null);
        if (s == null) return;
        HousingInventory.Key key = s.key();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(key.recipe());
        double price = classCapital(g, key);
        check("fixture: it has a price (" + price + ")", price > 0);
        double q = 3, down = HomeLoan.DOWN_TIERS[0];
        double gross = price * q, base = gross * (1 - down), premium = HomeLoan.premiumRate(down, AM) * base, loan = base + premium;
        double tax = HomeLoan.CLOSING_TAX * gross, cash = down * gross + tax;
        Household cell = workingCell(g, 0, 20_000, 50 * price);
        check("fixture: a working cell of households with savings", cell != null);
        if (cell == null) return;
        bankRoom(g, loan * 100);
        lender.issueMortgage(RE, 1_000_000, g.getMonth());
        em.setSectorCash(RE, 1e8);
        em.updateHousing();
        check("fixture: the bank has room for the loan (" + bank.homeLendingRoom(true) + ")", bank.homeLendingRoom(true) > 100 * loan);
        double capPerHome = s.dwelling().capacity() * (double) t.getCapacity() / s.recipe().capacity();
        double cap0 = re.getOwnedHousingCapacity(), debt0 = lender.getPrincipal(RE), mortgages0 = lender.getMortgagePrincipal(RE);
        check("fixture: Real Estate counted its places and owes on mortgages (" + cap0 + ", " + debt0 + ")", cap0 > 0 && mortgages0 > 0);
        double released = Math.min(mortgages0, debt0 * Math.min(1, q * builtFor(g, s) / collateralOf(g)));
        double left0 = inv.vacant(key, RE_OWNER);
        HomeMarket.Listing l = new HomeMarket.Listing(null, key, false, left0, price);
        double reOwned = inv.owned(key, RE_OWNER), hhOwned = inv.owned(key, HH_OWNER), hhOccupied = inv.occupied(key, HH_OWNER);
        double rate = hm.rate(g, true), lent0 = bank.getHomeLent();
        Cash before = cashOf(g);
        HomeMarket.Closed c = hm.close(g, l, q, cell.key(), 0);
        Cash after = cashOf(g);
        check("the closing closed the homes asked", c.homes() == q);
        close("titles: Real Estate holds them no more", reOwned - inv.owned(key, RE_OWNER), q, 1e-12);
        close("...the households hold them", inv.owned(key, HH_OWNER) - hhOwned, q, 1e-12);
        close("...and live in them: the occupancy followed the title, once", inv.occupied(key, HH_OWNER) - hhOccupied, q, 1e-12);
        close("the listing is left what was not sold", l.left, left0 - q, 1e-12);
        close("the buyers paid the down payment and the closing tax from their savings, nothing of the premium", before.savings() - after.savings(), cash, 1e-6);
        close("the bank lent the loan, the base and the premium financed", bank.getHomeLent() - lent0, loan, 1e-9);
        close("...its cash fell by exactly that", before.bank() - after.bank(), loan, 1e-9);
        close("the treasury was paid the premium and the tax, once", after.treasury() - before.treasury(), premium + tax, 1e-9);
        close("...the month's flows say the same", hm.paidToTreasury(), premium + tax, 1e-9);
        close("Real Estate was paid the price and prepaid the debt its sale released", after.realEstate() - before.realEstate(), gross - released, 1e-9);
        close("...which is the sold titles' share of the capital its debt is secured on, of what it owed, from its mortgages", c.prepaid(), released, 1e-9);
        close("...the bank is repaid that at the settle: it is in the month's repayments", after.pending() - before.pending(), released, 1e-9);
        close("...and the mortgages fell by it", mortgages0 - lender.getMortgagePrincipal(RE), released, 1e-9);
        close("homesSold() took the places out of the count the monthly count is made against", cap0 - re.getOwnedHousingCapacity(), q * capPerHome, 1e-9);
        check("...and the debt that was paid strands nothing", Math.abs(re.strandedDebtShare()) < 1e-9);
        close("cash is conserved across savings, Real Estate, the bank, what the bank is owed back and the treasury, to the cent", after.total(), before.total(), 1e-12);
        check("...to the cent in the absolute", Math.abs(after.total() - before.total()) < .005);
        HomePosition pos = cell.homePositions().get(new HomeKey(key.recipe(), key.dwelling(), true));
        check("the position is on the cell as an insured loan's", pos != null);
        if (pos != null) {
            double h = cell.households();
            close("...homes", pos.homes * h, q, 1e-9);
            close("...basis is the price paid", pos.basis * h, gross, 1e-9);
            close("...balance is the loan", pos.balance * h, loan, 1e-9);
            close("...rate weight is the rate x the loan, at the bank's rate", pos.rateWeight * h, rate * loan, 1e-9);
            close("...the payment is the level one over the amortization", pos.payment * h, HomeLoan.payment(loan, rate, AM), 1e-9);
            check("...nothing behind, nothing owed", pos.behind == 0 && pos.owedLoan == 0 && pos.owedFee == 0 && pos.owedTax == 0 && pos.owedCost == 0);
        }
        close("the month's closings: Real Estate's, three homes at the price", hm.closedHomes(0), q, 1e-12);
        close("...at their value", hm.closedValue(0), gross, 1e-12);
        close("...Real Estate's proceeds and what it prepaid", hm.flow(HomeMarket.PROCEEDS_REAL_ESTATE) - hm.flow(HomeMarket.DEBT_PREPAID), gross - released, 1e-9);
        close("...its gain is the price less the sold homes' book value, recorded and not revenue", hm.flow(HomeMarket.GAIN_REAL_ESTATE) + q * builtFor(g, s), gross, 1e-9);

        // ---- refusals leave nothing changed
        Cash c0 = cashOf(g);
        double owned0 = inv.owned(key, HH_OWNER), left1 = l.left;
        check("a buyer that is no cell is refused", hm.close(g, l, 1, "nobody", 0).homes() == 0);
        check("...a down payment tier that is no tier", hm.close(g, l, 1, cell.key(), 9).homes() == 0 && hm.close(g, l, 1, cell.key(), -1).homes() == 0);
        check("...no homes, and not a number of them", hm.close(g, l, 0, cell.key(), 0).homes() == 0 && hm.close(g, l, Double.NaN, cell.key(), 0).homes() == 0);
        check("...more than the listing has left", hm.close(g, l, left1 + 1, cell.key(), 0).homes() == 0);
        check("...Real Estate's bid on its own listing", hm.close(g, l, 1, null, 0).homes() == 0);
        Household poor = workingCell(g, 1, 1000, 0);
        check("...a cell that cannot pay the down payment", poor != null && hm.close(g, l, 1, poor.key(), 0).homes() == 0);
        check("...and none of it moved a title or a thousandth of cash", inv.owned(key, HH_OWNER) == owned0 && l.left == left1
                && Math.abs(cashOf(g).total() - c0.total()) < 1e-6 && cashOf(g).savings() == c0.savings());

        // ---- a partial sale left the rest listed; the last home of the class goes, and then there is nothing to sell
        double rest = inv.vacant(key, RE_OWNER);
        HomeMarket.Listing all = new HomeMarket.Listing(null, key, false, rest, price);
        Cash b2 = cashOf(g);
        HomeMarket.Closed last = hm.close(g, all, rest, cell.key(), 0);
        check("the last homes of the class close (" + rest + ")", last.homes() == rest && inv.owned(key, RE_OWNER) < 1e-9 && all.left < 1e-9);
        check("...and a home more is refused, with nothing of Real Estate's left", hm.close(g, all, 1e-3, cell.key(), 0).homes() == 0 && inv.owned(key, RE_OWNER) < 1e-9);
        close("...cash is conserved through it too", cashOf(g).total(), b2.total(), 1e-12);
        close("...every closing of the month is in the totals", hm.closedHomes(0), q + rest, 1e-9);

        // ---- the seller's funding: a sale must repay the debt it releases, from its proceeds and its spare cash
        HousingInventory.Stock s2 = pickClass(g, false, 20, key.recipe());
        check("fixture: another freehold class to sell from", s2 != null);
        if (s2 == null) return;
        HousingInventory.Key key2 = s2.key();
        double price2 = classCapital(g, key2);
        lender.issueMortgage(RE, 5e9, g.getMonth());
        em.setSectorCash(RE, 1e10);
        em.updateHousing();
        var infos = hm.infos(g);
        double out3 = 1e10 - hm.spareCash(g, infos);
        double gapPerHome = Math.min(lender.getMortgagePrincipal(RE), lender.getPrincipal(RE) * builtFor(g, s2) / collateralOf(g)) - price2;
        check("fixture: a home releases more debt than it fetches (" + gapPerHome + " a home)", gapPerHome > 0);
        if (!(gapPerHome > 0)) return;
        em.setSectorCash(RE, out3);
        // ...to the reserve exactly: 1e10 less the spare is rounded at 1e10's ulp (1.9e-6), so it can land a few ten-millionths of a
        // dollar over the reserve (5.8e-7 once PW8 took the power out of the carry), which the ration sells as a trillionth of a home;
        // take what is left over off the cash until none is
        for (int k = 0; k < 4; k++) {
            double over = hm.spareCash(g, hm.infos(g));
            if (!(over > 0)) break;
            out3 -= over;
            em.setSectorCash(RE, out3);
        }
        check("fixture: Real Estate's cash is its reserve to the last bit, no spare cash at all (" + hm.spareCash(g, hm.infos(g)) + ")",
                hm.spareCash(g, hm.infos(g)) == 0);
        HomeMarket.Listing tight = new HomeMarket.Listing(null, key2, false, inv.vacant(key2, RE_OWNER), price2);
        double soldNone = hm.closedHomes(0);
        hm.closePurchases(g, List.of(tight), hm.infos(g), List.of(new HomeMarket.Purchase(0, cell.key(), 0, 5)));
        check("with no spare cash it can sell none: an ask of five is rationed to nothing", hm.closedHomes(0) == soldNone);
        Cash b3 = cashOf(g);
        check("...and a sale is refused, with nothing moved", hm.close(g, tight, 1, cell.key(), 0).homes() == 0 && Math.abs(cashOf(g).total() - b3.total()) < 1e-6);
        em.setSectorCash(RE, out3 + 2.5 * gapPerHome);
        check("with spare cash for two and a half homes' gap three are refused", hm.close(g, tight, 3, cell.key(), 0).homes() == 0);
        double sold0 = hm.closedHomes(0);
        hm.closePurchases(g, List.of(tight), hm.infos(g), List.of(new HomeMarket.Purchase(0, cell.key(), 0, 5)));
        close("...and an ask of five is rationed to the two and a half and closed", hm.closedHomes(0) - sold0, 2.5, 1e-9);
        check("...Real Estate's cash is still at or over its three months' outgoings", em.getSectorCash(RE) >= out3 - 1e-3 * Math.max(1, out3));
    }

    /* ---- 18 ---- */

    /** Gives the households n of a class's homes as Real Estate's sold, vacant and then lived in: the titles a position stands on. */
    static void giveTitles(Game g, HousingInventory.Key key, double n) {
        HousingInventory inv = invOf(g);
        inv.transfer(key, RE_OWNER, HH_OWNER, n, 0);
        inv.occupy(key, HH_OWNER, inv.occupied(key, HH_OWNER) + n);
    }

    static void cohorts() {
        section("18. cohorts: an estate's, an outbound's and a default's homes, their claims in priority, and Real Estate buying them below V_L");
        Game g = homeCity("home-market-cohorts", 40);
        lean(g);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        String RE = re.key();
        Bank bank = g.getBank();
        g.getDebtManager().setPolicyRate(g.getDebtManager().neutralRate());
        HousingInventory.Stock s = pickClass(g, false, 40, -1);
        check("fixture: a freehold class stands", s != null);
        if (s == null) return;
        HousingInventory.Key key = s.key();
        double price = classCapital(g, key);
        Household buyer = workingCell(g, 0, 20_000, 50 * price);
        Household source = workingCell(g, 1, 1000, 10 * price);
        check("fixture: two working cells", buyer != null && source != null && !buyer.key().equals(source.key()));
        if (buyer == null || source == null) return;
        bankRoom(g, price * 1000);
        giveTitles(g, key, 30);
        HomeKey insuredKey = new HomeKey(key.recipe(), key.dwelling(), true), uninsuredKey = new HomeKey(key.recipe(), key.dwelling(), false);
        double rate = hm.rate(g, true);

        // ---- the intake: an estate's, an outbound's and a default's homes leave the households' titles, vacated
        double hh0 = inv.owned(key, HH_OWNER), occ0 = inv.occupied(key, HH_OWNER);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), insuredKey, totalPosition(5, price, .5 * price, rate, .5 * price, 0, .2 * price, .1 * price))), HomeMarket.Kind.ESTATE);
        close("an estate's homes: the households' titles fall by them", hh0 - inv.owned(key, HH_OWNER), 5, 1e-12);
        close("...the estate's titles rise by them", inv.owned(key, HousingInventory.Owner.ESTATE), 5, 1e-12);
        close("...and the households live in five fewer: the homes are vacated", occ0 - inv.occupied(key, HH_OWNER), 5, 1e-12);
        check("...vacant", inv.occupied(key, HousingInventory.Owner.ESTATE) == 0 && inv.vacant(key, HousingInventory.Owner.ESTATE) == 5);
        HomeMarket.Cohort estate = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key);
        check("the estate cohort is one row of its source cell", estate != null && estate.insured && estate.age == 0 && hm.cohorts().size() == 1);
        if (estate == null) return;
        close("...with the position's own totals: homes, balance, interest owed, tax owed", estate.homes + estate.balance + estate.owedLoan + estate.owedTax,
                5 + 2.5 * price + .5 * price + .2 * price, 1e-12);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), insuredKey, totalPosition(2, price, .5 * price, rate, .1 * price, 0, .05 * price, .03 * price))), HomeMarket.Kind.ESTATE);
        check("a second estate of the same cell and class is the same row, summed", hm.cohorts().size() == 1
                && Math.abs(cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key).homes - 7) < 1e-12);
        hm.takeIn(g, List.of(new HomeFlow(null, insuredKey, totalPosition(3, price, 40 * price, rate, .1 * price, 0, 0, 0))), HomeMarket.Kind.OUTBOUND);
        check("an outbound's homes go to the outbound title, with no cell, vacated", inv.owned(key, HousingInventory.Owner.OUTBOUND) == 3
                && cohortOf(hm, HomeMarket.Kind.OUTBOUND, null, key) != null && hm.cohorts().size() == 2);
        // a default, through the cell's own arrears: a position of ten homes of which nine are behind, a ninth default in the month
        HomePosition per = new HomePosition();
        per.addScaled(heldPosition(g, false, 10, price, .8 * price, rate, 90, 0, 45, 0), 1.0 / 1000);
        per.behind = 9.0 / 1000;
        source.homes.put(uninsuredKey, per);
        double shutOut0 = source.shutOut, occ1 = inv.occupied(key, HH_OWNER);
        hm.intakeFlows(g, g.getHouseholdBalance());
        hm.intakeDefaults(g, g.getHouseholdBalance());
        HomeMarket.Cohort def = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        check("a default: a ninth of the nine homes behind (DEFAULT_RATE) become a cohort of their cell, uninsured", def != null && !def.insured);
        if (def == null) return;
        close("...one home, its share of the loan and of the arrears", def.homes + def.balance + def.owedLoan + def.owedTax, 1 + .8 * price + 10 + 5, 1e-9);
        check("...vacated, on the outbound title, and the cell is shut out of credit", inv.owned(key, HousingInventory.Owner.OUTBOUND) == 4
                && occ1 - inv.occupied(key, HH_OWNER) > .999 && source.shutOut > shutOut0);

        // ---- accrual: a month more owed on every row
        hm.strikeCharges(g);
        HomeMarket.Charge ch = hm.charge(key);
        HomeMarket.Cohort e0 = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key);
        hm.accrue();
        HomeMarket.Cohort e1 = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key);
        close("accrual: the interest on the balance, a month of it, into what is owed on the loan", e1.owedLoan - e0.owedLoan, e0.rateWeight / 12, 1e-9);
        close("...the tax on every home", e1.owedTax - e0.owedTax, ch.tax() * e0.homes, 1e-9);
        close("...the owner costs on every home", e1.owedCost - e0.owedCost, ch.ownerCost() * e0.homes, 1e-9);
        // (REV-RES5 3: a row's months are its months listed, counted as the month marks it down, as an exit's; accrual leaves them)
        check("...nothing else moved, its months listed the same, and no row made", e1.age == e0.age && e1.homes == e0.homes && e1.balance == e0.balance && hm.cohorts().size() == 3);

        // ---- a sale pays its claims in priority and the net goes to the heirs
        var infos = hm.infos(g);
        List<HomeMarket.Listing> ls = hm.list(g, infos);
        HomeMarket.Listing lst = listingOf(ls, HomeMarket.Kind.ESTATE, key);
        // restated in RES5: a cohort asks its own money, struck from the quote when it came in (here at its first listing: it came in before
        // the class had a quote) and marked down only after a month offered it unsold
        HomeMarket.Cohort listed = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key);
        System.out.printf("   the estate's row asks %.9f (%.9f before its listing), the quote %.9f, its lot %.9f for %.3f homes%n",
                listed.ask, e1.ask, hm.quote(key), lst == null ? 0 : lst.price, lst == null ? 0 : lst.left);
        // (RES5's second delta look: the quote read down to the ask grid, HomeMarket.gridFloor(), a step under it at the most)
        check("the estate lists everything it holds at its own ask, the quote it came in at read down to the ask grid, nothing offered yet to mark down",
                lst != null && Math.abs(lst.left - 7) < 1e-12 && Math.abs(lst.price - listed.ask) < 1e-9 * price
                && Math.abs(listed.ask - hm.gridFloor(hm.quote(key))) < 1e-9 * price);
        if (lst == null) return;
        double q = .6 * lst.left, f = q / e1.homes, gross = lst.price * q, down = HomeLoan.DOWN_TIERS[0];
        double base = gross * (1 - down), premium = HomeLoan.premiumRate(down, AM) * base, loan = base + premium, tax = HomeLoan.CLOSING_TAX * gross;
        double cTax = e1.owedTax * f, cInt = e1.owedLoan * f, cPri = e1.balance * f, cCost = e1.owedCost * f;
        double net = gross - cTax - cInt - cPri - cCost;
        check("fixture: the proceeds cover every claim (net " + net + ")", net > 0);
        Cash before = cashOf(g);
        double reCash = before.realEstate();
        HomeMarket.Closed closed = hm.close(g, lst, q, buyer.key(), 0);
        Cash after = cashOf(g);
        check("the estate's homes sold to the buyers' cell", closed.homes() == q);
        close("the treasury was paid the property tax owed, the closing tax and the premium", after.treasury() - before.treasury(), cTax + tax + premium, 1e-9);
        close("the bank was lent the loan and repaid the principal and the interest owed", before.bank() - after.bank(), loan - cPri - cInt, 1e-9);
        close("Real Estate was paid the costs owed, and no more (booked as upkeep sold: 4c1)", after.realEstate() - reCash, cCost, 1e-9);
        close("the heirs were paid what was left", hm.flow(HomeMarket.NET_HEIRS), net, 1e-9);
        close("...the claims and the net add to the price", hm.flow(HomeMarket.CLAIM_TAX) + hm.flow(HomeMarket.CLAIM_INTEREST) + hm.flow(HomeMarket.CLAIM_PRINCIPAL)
                + hm.flow(HomeMarket.CLAIM_FEES) + hm.flow(HomeMarket.CLAIM_COSTS) + hm.flow(HomeMarket.NET_HEIRS), gross, 1e-9);
        check("...no loss, none claimed from the treasury", hm.flow(HomeMarket.LOSS_INSURED) == 0 && hm.flow(HomeMarket.LOSS_UNINSURED) == 0 && hm.flow(HomeMarket.LOSS_OTHER) == 0);
        HomeMarket.Cohort e2 = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key);
        close("the row kept what the buyers did not take: homes", e2.homes, e1.homes * (1 - f), 1e-9);
        close("...the owed tax", e2.owedTax, e1.owedTax * (1 - f), 1e-9);
        close("...and the balance", e2.balance, e1.balance * (1 - f), 1e-9);
        close("the estate's titles fell by the sale", inv.owned(key, HousingInventory.Owner.ESTATE), e2.homes, 1e-9);

        // ---- a shortfall: an insured loan above the price is the treasury's claim, an uninsured one the bank's write-off
        double claims0 = bank.getInsuranceClaims(), written0 = bank.getHomeWrittenOff(), treasury0 = g.getCash();
        HomeMarket.Cohort out = cohortOf(hm, HomeMarket.Kind.OUTBOUND, null, key);
        HomeMarket.Listing outL = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.OUTBOUND, key);
        double outGross = outL.price * out.homes, outShort = out.balance - (outGross - out.owedLoan - out.owedTax), outTax = out.owedTax;
        check("fixture: the outbound's loan is over its price (shortfall " + outShort + ")", outShort > 0);
        double outTreasury = g.getCash();
        hm.close(g, outL, out.homes, buyer.key(), 0);
        close("an insured shortfall: the treasury paid the bank's claim", bank.getInsuranceClaims() - claims0, outShort, 1e-9);
        close("...and the treasury's cash fell by it, net of the closing tax, the premium and the property tax it was paid", outTreasury - g.getCash() + HomeLoan.CLOSING_TAX * outGross
                + HomeLoan.premiumRate(down, AM) * outGross * (1 - down) + outTax, outShort, 1e-9);
        check("...the bank wrote nothing off", bank.getHomeWrittenOff() == written0);
        close("...recorded as insured, and nothing leaves the city of a sale that paid nothing over", hm.flow(HomeMarket.LOSS_INSURED), outShort, 1e-9);
        check("...no net", hm.leftTheCity() == 0 && cohortOf(hm, HomeMarket.Kind.OUTBOUND, null, key) == null);
        // an uninsured default whose loan is over the price
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, 40 * price, rate, .05 * price, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort d1 = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing dl = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        double dGross = dl.price * d1.homes;
        double claimsA = bank.getInsuranceClaims(), writtenA = bank.getHomeWrittenOff();
        hm.close(g, dl, d1.homes, buyer.key(), 0);
        check("an uninsured shortfall: written off by the bank, no claim on the treasury", bank.getHomeWrittenOff() - writtenA > 0 && bank.getInsuranceClaims() == claimsA);
        close("...the bank's write-off is the principal unpaid", bank.getHomeWrittenOff() - writtenA, d1.balance - Math.max(0, dGross - d1.owedLoan - d1.owedTax), 1e-9);
        // what a sale leaves is less than a listing can hold: its loan is settled with the sale, or the bank's book would be short of what it lent
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, 40 * price, rate, .05 * price, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort dd = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing ddl = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        double leftOver = 5e-10, writtenD = bank.getHomeWrittenOff(), repaidD = bank.getHomeRepaid(), outboundTitles = inv.owned(key, HousingInventory.Owner.OUTBOUND);
        HomeMarket.Closed ddc = hm.close(g, ddl, dd.homes - leftOver, buyer.key(), 0);
        check("fixture: all but " + leftOver + " of a default's homes sold", Math.abs(ddc.homes() - (dd.homes - leftOver)) <= 1e-12);
        close("a remnant too little to sell is settled with the sale that left it: the loan is repaid or written off whole, to the bit of it", bank.getHomeWrittenOff() - writtenD
                + bank.getHomeRepaid() - repaidD, dd.balance, 1e-13);
        check("...the row is gone, and no title of the seller's stays without one", cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key) == null
                && Math.abs(outboundTitles - inv.owned(key, HousingInventory.Owner.OUTBOUND) - dd.homes) <= 1e-12);
        // a default's surplus goes to the defaulting cell's own savings, an outbound's out of the city
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, .02 * price, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort d2 = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing dl2 = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        double dNet = dl2.price * d2.homes - d2.balance - d2.owedLoan - d2.owedTax, saved0 = source.savings() * source.households();
        check("fixture: a default that clears its loan has a surplus (" + dNet + ")", dNet > 0);
        hm.close(g, dl2, d2.homes, buyer.key(), 0);
        close("the defaulting cell was paid its surplus into its savings", source.savings() * source.households() - saved0, dNet, 1e-9);
        hm.takeIn(g, List.of(new HomeFlow(null, uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, .02 * price, 0))), HomeMarket.Kind.OUTBOUND);
        HomeMarket.Cohort o2 = cohortOf(hm, HomeMarket.Kind.OUTBOUND, null, key);
        HomeMarket.Listing ol2 = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.OUTBOUND, key);
        double oNet = ol2.price * o2.homes - o2.balance - o2.owedLoan - o2.owedTax, city0 = citySavings(g);
        hm.close(g, ol2, o2.homes, buyer.key(), 0);
        close("an outbound's net leaves the city, a declared line", hm.leftTheCity(), oNet, 1e-9);
        close("...and reaches no household's savings but the buyers' payment's: the city's savings fell by the buyers' cash", city0 - citySavings(g),
                HomeLoan.DOWN_TIERS[0] * ol2.price * o2.homes + HomeLoan.CLOSING_TAX * ol2.price * o2.homes, 1e-9);
        // ...and a spare home's to the cell whose households became one: an outbound title while it is for sale, a line of its own
        double spareTitles = inv.owned(key, HousingInventory.Owner.OUTBOUND), netD = hm.flow(HomeMarket.NET_DEFAULTED);
        spareOf(g.getHouseholdBalance(), source, uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, .02 * price, 0), 1);
        hm.intakeFlows(g, g.getHouseholdBalance());
        HomeMarket.Cohort sp = cohortOf(hm, HomeMarket.Kind.SPARE, source.key(), key);
        HomeMarket.Listing spl = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.SPARE, key);
        close("a spare home is a row of its cell's own, on the outbound title", inv.owned(key, HousingInventory.Owner.OUTBOUND) - spareTitles, sp.homes, 1e-9);
        double spNet = spl.price * sp.homes - sp.balance - sp.owedLoan - sp.owedTax, savedSp = source.savings() * source.households(), soldSp = hm.closedHomes(4);
        check("fixture: it clears its loan (" + spNet + ")", spNet > 0);
        hm.close(g, spl, sp.homes, buyer.key(), 0);
        close("...its sale pays what is left into that cell's savings", source.savings() * source.households() - savedSp, spNet, 1e-9);
        check("...on its own line, and no defaulter's (" + hm.flow(HomeMarket.NET_SPARE) + ")", near(hm.flow(HomeMarket.NET_SPARE), spNet) && hm.flow(HomeMarket.NET_DEFAULTED) == netD
                && near(hm.closedHomes(4) - soldSp, sp.homes) && cohortOf(hm, HomeMarket.Kind.SPARE, source.key(), key) == null);

        soldShort(g, hm, source, buyer, key, uninsuredKey, insuredKey, price);

        // a remnant again: where the price pays the claims the remnant's are paid too: Real Estate takes it at the sale's price, the last buyer's share bears none of it
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort dr = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing drl = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        hm.close(g, drl, dr.homes - 1e-6, buyer.key(), 0);
        HomeMarket.Cohort few = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing fewL = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        double fewLoan = few.balance, writtenR = bank.getHomeWrittenOff(), repaidR = bank.getHomeRepaid(), boughtR = hm.flow(HomeMarket.BOUGHT_VALUE), titlesR = hm.flow(HomeMarket.BOUGHT_HOMES),
                cashR = g.getEconomyManager().getSectorCash(g.getSectors().realEstate().key());
        hm.close(g, fewL, few.homes - 9.9e-10, buyer.key(), 0);
        close("a millionth of a home sold but for less than a listing holds: Real Estate pays that remnant's price", hm.flow(HomeMarket.BOUGHT_VALUE) - boughtR, fewL.price * 9.9e-10, 1e-4);
        check("...out of its own cash, the title with it", Math.abs(cashR - g.getEconomyManager().getSectorCash(g.getSectors().realEstate().key()) - fewL.price * 9.9e-10) <= 1e-10
                && Math.abs(hm.flow(HomeMarket.BOUGHT_HOMES) - titlesR - 9.9e-10) <= 1e-13);
        check("...the loan of the whole row is repaid and nothing written off", bank.getHomeWrittenOff() == writtenR && Math.abs(bank.getHomeRepaid() - repaidR - fewLoan) <= 1e-12 && hm.cohorts().stream().noneMatch(c -> c == few));

        // ...and all of a row but a rounding is all of it
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort dw = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        HomeMarket.Listing dwl = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key);
        double dwLoan = dw.balance, repaidW = bank.getHomeRepaid(), titlesW = hm.flow(HomeMarket.BOUGHT_HOMES), dwHomes = dw.homes;
        double outW = inv.owned(key, HousingInventory.Owner.OUTBOUND), heldW = inv.owned(key, HousingInventory.Owner.HOUSEHOLD);
        HomeMarket.Closed whole = hm.close(g, dwl, dw.homes * (1 - 5e-13), buyer.key(), 0);
        check("a whole row's title goes whole (" + (outW - inv.owned(key, HousingInventory.Owner.OUTBOUND)) + " of " + dwHomes + "): the buyer's what it bought, Real Estate's the rounding",
                Math.abs(outW - inv.owned(key, HousingInventory.Owner.OUTBOUND) - dwHomes) <= 2e-14 && Math.abs(inv.owned(key, HousingInventory.Owner.HOUSEHOLD) - heldW - whole.homes()) <= 2e-14);
        check("all of a row's homes sold but a rounding (" + (dw.homes + whole.homes()) + " of 2) is the row sold: its loan repaid whole, no remnant for Real Estate to buy", whole.homes() > 1.99
                && Math.abs(bank.getHomeRepaid() - repaidW - dwLoan) <= 1e-12 * dwLoan && cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key) == null && hm.flow(HomeMarket.BOUGHT_HOMES) == titlesW);

        // ...and in a month's closings
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(2, price, .5 * price, rate, .05 * price, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        HomeMarket.Cohort db = cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key);
        List<HomeMarket.Listing> dbl = List.of(listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.DEFAULT, key));
        double dbHomes = db.homes, outB = inv.owned(key, HousingInventory.Owner.OUTBOUND), heldB = inv.owned(key, HousingInventory.Owner.HOUSEHOLD);
        hm.closePurchases(g, dbl, hm.infos(g), List.of(new HomeMarket.Purchase(0, buyer.key(), 0, dbHomes * (1 - 5e-13))));
        check("...and in a month's closings (" + (outB - inv.owned(key, HousingInventory.Owner.OUTBOUND)) + " of " + dbHomes + ")", cohortOf(hm, HomeMarket.Kind.DEFAULT, source.key(), key) == null
                && Math.abs(outB - inv.owned(key, HousingInventory.Owner.OUTBOUND) - dbHomes) <= 2e-14 && Math.abs(inv.owned(key, HousingInventory.Owner.HOUSEHOLD) - heldB - dbHomes * (1 - 5e-13)) <= 2e-14);

        // ---- Real Estate buys what is listed below V_L, with spare cash only, and never its own
        hm.takeIn(g, List.of(new HomeFlow(source.key(), insuredKey, totalPosition(6, price, .5 * price, rate, 0, 0, 0, 0))), HomeMarket.Kind.ESTATE);
        HomeMarket.Snapshot sn = hm.snapshot();
        // restated in RES5: forty months listed unsold are forty markdowns on the row's own ask (main: the quote x COHORT_FLOOR at that age)
        for (HomeMarket.Cohort c : sn.cohorts) {
            c.age = 40;
            c.ask = Math.max(hm.tick(), (c.ask > 0 ? c.ask : hm.quote(new Key(c.recipe, c.dwelling))) * Math.pow(1 - HomeMarket.MARKDOWN, 40));
        }
        hm.restore(sn);
        for (HousingInventory.Stock x : inv.stock()) if (x.structures() > 0) fullOccupancy(inv, x.key());
        var infos2 = hm.infos(g);
        List<HomeMarket.Listing> ls2 = hm.list(g, infos2);
        HomeMarket.Listing cheap = listingOf(ls2, HomeMarket.Kind.ESTATE, key);
        double vL = hm.vL(g, key);
        check("fixture: an old cohort asks under V_L (" + cheap.price + " against " + vL + ")", cheap != null && cheap.price < vL);
        em.setSectorCash(RE, 1e7);
        double out3 = 1e7 - hm.spareCash(g, infos2);
        em.setSectorCash(RE, out3 - 1);
        double owned0 = inv.owned(key, RE_OWNER), boughtHomes = hm.flow(HomeMarket.BOUGHT_HOMES);
        hm.realEstateBuys(g, ls2, hm.infos(g));
        check("with no cash above three months of its outgoings it buys nothing", hm.flow(HomeMarket.BOUGHT_HOMES) == boughtHomes && inv.owned(key, RE_OWNER) == owned0);
        em.setSectorCash(RE, out3 + 2.5 * cheap.price);
        double cash0 = em.getSectorCash(RE), cohortHomes0 = cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key).homes;
        hm.realEstateBuys(g, ls2, hm.infos(g));
        close("with spare cash for two and a half it buys two and a half, no more", hm.flow(HomeMarket.BOUGHT_HOMES) - boughtHomes, 2.5, 1e-9);
        close("...titles to Real Estate, from the estate's", inv.owned(key, RE_OWNER) - owned0, 2.5, 1e-9);
        check("...vacant, and its cash fell by the price paid, less the costs the claims paid back", inv.vacant(key, RE_OWNER) >= 2.5 && cash0 - em.getSectorCash(RE) <= 2.5 * cheap.price + 1e-6);
        close("...the cohort's row is the rest", cohortOf(hm, HomeMarket.Kind.ESTATE, source.key(), key).homes, cohortHomes0 - 2.5, 1e-9);
        HomeMarket.Listing own = new HomeMarket.Listing(null, key, false, 1, price);
        check("Real Estate does not bid on its own listing", hm.close(g, own, 1, null, 0).homes() == 0);

        // ---- a flow whose title is short by a rounding brings its loan whole
        double titles = inv.owned(key, HousingInventory.Owner.HOUSEHOLD), writtenT = bank.getHomeWrittenOff(), loansT = hm.cohortLoans(false);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(titles + 1e-9, price, 2 * price, rate, 0, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        close("a flow of homes whose titles are short by a rounding owes its loan whole", hm.cohortLoans(false) - loansT, (titles + 1e-9) * 2 * price, 1e-13);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), uninsuredKey, totalPosition(1e-9, price, 3e9 * price, rate, 0, 0, 0, 0))), HomeMarket.Kind.DEFAULT);
        close("...and one with no title at all is the bank's loss", bank.getHomeWrittenOff() - writtenT, 3 * price, 1e-12);
    }

    /* ---- 19 ---- */

    /** Sets what a pool's common account holds, by the pool's own save and load (the only way in: its cash is never set from outside). */
    static void seedPool(Game g, int recipe, double cash) {
        Parking par = g.getSectors().realEstate().parking();
        Parking.State st = par.forSave();
        for (Parking.PoolState p : st.pools) if (p.recipe == recipe) p.commonCash = cash;
        par.restore(st);
    }

    static void commonAccount() {
        section("19. the common account: s from the first sale, the parking surplus drawn first, an unpaid fee the call, no owner no bill");
        Game g = homeCity("home-market-common", 40);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        String RE = re.key();
        Parking par = re.parking();
        HousingInventory.Stock s = pickClass(g, true, 10, -1);
        check("fixture: a common recipe stands with homes to sell", s != null && par.pool(s.key().recipe()) != null);
        if (s == null || par.pool(s.key().recipe()) == null) return;
        HousingInventory.Key key = s.key();
        int r = key.recipe();
        double n = s.structures(), w = weightOf(s), price = classCapital(g, key);
        Household cell = workingCell(g, 0, 1_000_000, 50 * price);
        bankRoom(g, price * 1000);
        em.setSectorCash(RE, 1e10);
        check("before any sale there are no owners: no share, no account, none of the facility held in common",
                hm.commonShare(g, r) == 0 && hm.account(r) == null && par.pool(r).commonShare() == 0);
        HomeMarket.Listing l = new HomeMarket.Listing(null, key, false, inv.vacant(key, RE_OWNER), price);
        check("the first sale closes", hm.close(g, l, 3, cell.key(), 0).homes() == 3);
        close("s after it: the three homes' weights over the recipe's structures, Real Estate's unsold in the denominator", hm.commonShare(g, r), 3 * w / n, 1e-12);
        check("...the account was opened at it, and the facility's share is held in common at it", hm.account(r) != null
                && Math.abs(hm.account(r).share - 3 * w / n) < 1e-12 && Math.abs(par.pool(r).commonShare() - 3 * w / n) < 1e-12);
        hm.close(g, l, 2, cell.key(), 0);
        close("a second sale adds its own weights: five homes", hm.commonShare(g, r), 5 * w / n, 1e-12);
        check("...in the account and in the facility", Math.abs(hm.account(r).share - 5 * w / n) < 1e-12 && Math.abs(par.pool(r).commonShare() - 5 * w / n) < 1e-12);
        HomeKey owned = new HomeKey(r, key.dwelling(), true);
        hm.takeIn(g, List.of(new HomeFlow(cell.key(), owned, totalPosition(2, price, .5 * price, hm.rate(g, true), 0, 0, 0, 0))), HomeMarket.Kind.ESTATE);
        close("two homes passing from the households to an estate move no share: both are not Real Estate's", hm.commonShare(g, r), 5 * w / n, 1e-12);
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing est = listingOf(ls, HomeMarket.Kind.ESTATE, key);
        check("Real Estate buys the estate's two homes back", est != null && hm.close(g, est, 2, null, 0).homes() == 2);
        close("...and the share falls, down, to the three the households hold", hm.commonShare(g, r), 3 * w / n, 1e-12);
        check("...in the account and in the facility", Math.abs(hm.account(r).share - 3 * w / n) < 1e-12 && Math.abs(par.pool(r).commonShare() - 3 * w / n) < 1e-12);

        // ---- the settlement
        BuildingsTemplate t = g.getBuildingManager().getTemplate(r);
        double baseFee = w * budgetOf(g, s);
        // the facility takes in what it costs, so the fee is the building's own budget (section 36 has the facility's deficit)
        seedReceipts(g, r, par.pool(r).commonCarry());
        double owners = inv.owned(key, HH_OWNER) + inv.owned(key, HousingInventory.Owner.ESTATE) + inv.owned(key, HousingInventory.Owner.OUTBOUND);
        double due = owners * baseFee;
        check("fixture: the owners' share of the building's common budget is a figure (" + due + " for " + owners + " homes)", due > 0 && Math.abs(owners - 3) < 1e-9);
        seedPool(g, r, 2 * due);
        double paid = hm.settleCommon(g, new java.util.HashMap<>());
        HomeMarket.Account a = hm.account(r);
        close("a parking surplus of twice the due: the account's due is s x the homes' common budget", a.due, due, 1e-9);
        close("...it is paid at cost from the facility's cash first", a.drawn, due, 1e-9);
        close("...Real Estate was paid it", paid, due, 1e-9);
        check("...none of the account's own cash was used, and nothing is owed", a.cash == 0 && a.callDue == 0 && Math.abs(a.paid - due) < 1e-9);
        close("...the facility's cash stays its own, less only what paid the due", par.pool(r).commonCash(), due, 1e-9);
        double fee = hm.unitCharges(g).get(key).fee();
        check("...and what is left in it pays next month's fee too: the owners are billed nothing (" + fee + ")", Math.abs(fee) < 1e-9 * baseFee);

        seedPool(g, r, due / 4);
        paid = hm.settleCommon(g, java.util.Map.of(r, due / 2));
        a = hm.account(r);
        close("a surplus of a quarter and fees of half: the surplus is drawn first", a.drawn, due / 4, 1e-9);
        close("...then the fees received", a.received, due / 2, 1e-9);
        close("...and a quarter of the due is unpaid, owed to Real Estate", a.callDue, due / 4, 1e-9);
        close("...Real Estate was paid the rest, at cost", paid, .75 * due, 1e-9);
        check("...the facility's cash was drawn to nothing, and the account holds none", par.pool(r).commonCash() == 0 && a.cash == 0);
        double fee2 = hm.unitCharges(g).get(key).fee();
        close("the call is billed with the fees: the owners' fee is the due and the call over the owners' homes", owners * fee2, 1.25 * due, 1e-9);
        check("...the unpaid fee is a receivable of the account: the fee rose", fee2 > baseFee);

        // ---- no owner, no bill
        HousingInventory.Stock s2 = pickClass(g, true, 1, r);
        check("fixture: a second common recipe with no owner", s2 != null && hm.commonShare(g, s2.key().recipe()) == 0);
        if (s2 == null) return;
        int r2 = s2.key().recipe();
        double settled = hm.settleCommon(g, new java.util.HashMap<>());
        check("a recipe with no owner has no share and no account, and the facility holds none in common",
                hm.account(r2) == null && par.pool(r2).commonShare() == 0 && hm.commonShare(g, r2) == 0);
        HomeMarket.Charge c2 = hm.unitCharges(g).get(s2.key());
        Parking.Pool pool2 = par.pool(r2);
        double facility2 = pool2 == null ? 0 : (pool2.commonCarry() - pool2.receipts()) / pool2.structures();
        close("...the fee a buyer of its first home would be quoted is its weight of the building's budget and of what the facility costs over its receipts (" + facility2 + " a structure)",
                c2.fee(), Math.max(0, weightOf(s2) * (budgetOf(g, s2) + facility2)), 1e-9);
        check("...and the settlement billed nobody for it (the only account paid is the first recipe's, at its callDue)", settled >= 0 && hm.accounts().size() == 1);
    }

    /* ---- 20 ---- */

    static final com.google.gson.Gson GSON = new com.google.gson.Gson();

    static HomeMarket.Snapshot copyOf(HomeMarket.Snapshot s) { return GSON.fromJson(GSON.toJson(s), HomeMarket.Snapshot.class); }

    static boolean refusedRestore(HomeMarket m, HomeMarket.Snapshot bad) {
        String before = GSON.toJson(m.snapshot());
        try {
            m.restore(bad);
            return false;
        } catch (IllegalArgumentException e) {
            return before.equals(GSON.toJson(m.snapshot()));
        }
    }

    /** A market with a class row for every class, a cohort of each kind, an account, and the month's flows: the save's fixture. */
    static Game richMarket(String label, int structures, double scale) {
        Game g = homeCity(label, structures);
        scenario(g, marketOf(g), scale);
        return g;
    }

    /** ...on a market of the caller's, so that two scales run on one city: the sums are in homes, so every one of them times `scale`. */
    static void scenario(Game g, HomeMarket hm, double scale) {
        EconomyManager em = g.getEconomyManager();
        String RE = g.getSectors().realEstate().key();
        HousingInventory.Stock s = pickClass(g, false, 30 * scale, -1), c = pickClass(g, true, 2 * scale, -1);
        if (s == null || c == null) return;
        HousingInventory.Key key = s.key();
        double price = classCapital(g, key);
        Household buyer = workingCell(g, 0, 100_000 * scale, 50 * price), source = workingCell(g, 1, 1000 * scale, 10 * price);
        bankRoom(g, 1000 * price * scale);
        em.setSectorCash(RE, 1e10 * scale);
        giveTitles(g, key, 30 * scale);
        double rate = hm.rate(g, true);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), new HomeKey(key.recipe(), key.dwelling(), true), totalPosition(5 * scale, price, .9 * price, rate, 2_000 * scale, 0, 500 * scale, 300 * scale))), HomeMarket.Kind.ESTATE);
        hm.takeIn(g, List.of(new HomeFlow(null, new HomeKey(key.recipe(), key.dwelling(), false), totalPosition(3 * scale, price, 40 * price, rate, 1_000 * scale, 0, 0, 0))), HomeMarket.Kind.OUTBOUND);
        hm.takeIn(g, List.of(new HomeFlow(source.key(), new HomeKey(key.recipe(), key.dwelling(), true), totalPosition(2 * scale, price, .5 * price, rate, 500 * scale, 0, 100 * scale, 0))), HomeMarket.Kind.DEFAULT);
        hm.strikeCharges(g);
        hm.accrue();
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing est = listingOf(ls, HomeMarket.Kind.ESTATE, key);
        hm.close(g, est, .6 * est.left, buyer.key(), 0);
        HomeMarket.Listing lstR = new HomeMarket.Listing(null, c.key(), false, invOf(g).vacant(c.key(), RE_OWNER), classCapital(g, c.key()));
        hm.close(g, lstR, 2 * scale, buyer.key(), 0);
        hm.settleCommon(g, new java.util.HashMap<>());
        hm.strikeTrades(g, hm.infos(g));
    }

    static void saveAndScale() {
        section("20. the save, a redenomination, count scaling, and a month with no trade");
        Game g = richMarket("home-market-save", 40, 1);
        HomeMarket hm = marketOf(g);
        HomeMarket.Snapshot sn = hm.snapshot();
        sn.classes.get(0).empty = .125;
        boolean kinds = false;
        java.util.Set<HomeMarket.Kind> seen = new java.util.HashSet<>();
        for (HomeMarket.Cohort c : sn.cohorts) seen.add(c.kind);
        kinds = seen.size() == 3;
        check("fixture: rows for classes, a cohort of each kind, an account and the month's flows (" + sn.classes.size() + ", " + sn.cohorts.size() + ", "
                + sn.accounts.size() + ", " + sn.flows.size() + ")", !sn.classes.isEmpty() && kinds && !sn.accounts.isEmpty() && !sn.flows.isEmpty() && sn.struck);
        String json = GSON.toJson(sn);
        HomeMarket fresh = new HomeMarket();
        fresh.restore(sn);
        check("a snapshot restored is the snapshot, exactly", json.equals(GSON.toJson(fresh.snapshot())));
        HomeMarket viaJson = new HomeMarket();
        viaJson.restore(GSON.fromJson(json, HomeMarket.Snapshot.class));
        check("...and through the save's JSON and back", json.equals(GSON.toJson(viaJson.snapshot())));
        check("a snapshot is a copy: what the market does after leaves it as it was", json.equals(GSON.toJson(sn)) && fresh.cohorts().size() == sn.cohorts.size());
        HomeMarket empty = new HomeMarket();
        empty.restore(sn);
        empty.restore(null);
        check("restoring nothing is an empty market", empty.cohorts().isEmpty() && empty.accounts().isEmpty() && empty.flows().isEmpty()
                && empty.snapshot().classes.isEmpty() && !empty.snapshot().struck);

        HomeMarket.Snapshot hairs = copyOf(sn);
        hairs.classes.get(0).fee = -4e-19;
        hairs.cohorts.get(0).owedFee = -4e-19;
        HomeMarket viaHairs = new HomeMarket();
        viaHairs.restore(hairs);
        check("a saved fee or claim a hair under nothing (what a subtraction of two equal sums leaves) loads, and stays as it was saved",
                GSON.toJson(hairs).equals(GSON.toJson(viaHairs.snapshot())));

        // ---- refusals, each leaving the market as it was
        HomeMarket.Snapshot bad = copyOf(sn);
        bad.classes.get(0).fee = -1e-6;
        check("refused: a fee under nothing", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.get(0).quote = Double.NaN;
        check("refused: a quote that is not a number", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.get(0).stale = -1;
        check("...a negative count of stale months", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.get(0).empty = -1e-6;
        check("...a share of empty homes under nothing", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.get(0).empty = 1.001;
        check("...or past the whole", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.add(bad.classes.get(0));
        check("...a class repeated", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.cohorts.get(0).homes = -1;
        check("...a cohort of negative homes", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.cohorts.add(bad.cohorts.get(0));
        check("...a cohort repeated", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        for (HomeMarket.Cohort c : bad.cohorts) if (c.kind == HomeMarket.Kind.OUTBOUND) c.cell = "somewhere";
        check("...an outbound cohort with a source cell", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        for (HomeMarket.Cohort c : bad.cohorts) if (c.kind == HomeMarket.Kind.ESTATE) c.cell = null;
        check("...an estate with no cell", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.accounts.get(0).share = 1.5;
        check("...a common share past the whole", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.accounts.add(bad.accounts.get(0));
        check("...an account repeated", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.accounts.get(0).cash = Double.POSITIVE_INFINITY;
        check("...cash that is not finite", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.flows.put("closing tax", Double.NaN);
        check("...a flow that is not a number", refusedRestore(fresh, bad));
        bad = copyOf(sn);
        bad.classes.get(0).dwelling = null;
        check("...a class with no dwelling", refusedRestore(fresh, bad));

        // ---- a redenomination moves the money and not the counts
        final double k = 3;
        HomeMarket scaled = new HomeMarket();
        scaled.restore(copyOf(sn));
        scaled.redenominate(k);
        HomeMarket.Snapshot t = scaled.snapshot();
        boolean rows = true, cohortsOk = true, accountsOk = true, flowsOk = t.flows.keySet().equals(sn.flows.keySet());
        for (int i = 0; i < sn.classes.size(); i++) {
            HomeMarket.ClassRow a = sn.classes.get(i), b = t.classes.get(i);
            rows &= near(b.quote, k * a.quote) && near(b.lastTrade, k * a.lastTrade) && near(b.tradeValue, k * a.tradeValue) && near(b.tax, k * a.tax)
                    && near(b.fee, k * a.fee) && near(b.ownerCost, k * a.ownerCost) && near(b.heat, k * a.heat)
                    && b.tradeQuantity == a.tradeQuantity && b.stale == a.stale && b.listedVacant == a.listedVacant && b.listedOccupied == a.listedOccupied
                    && b.empty == a.empty;
        }
        for (int i = 0; i < sn.cohorts.size(); i++) {
            HomeMarket.Cohort a = sn.cohorts.get(i), b = t.cohorts.get(i);
            cohortsOk &= near(b.basis, k * a.basis) && near(b.balance, k * a.balance) && near(b.rateWeight, k * a.rateWeight)
                    && near(b.owedLoan, k * a.owedLoan) && near(b.owedFee, k * a.owedFee) && near(b.owedTax, k * a.owedTax) && near(b.owedCost, k * a.owedCost)
                    && b.homes == a.homes && b.age == a.age;
        }
        for (int i = 0; i < sn.accounts.size(); i++) {
            HomeMarket.Account a = sn.accounts.get(i), b = t.accounts.get(i);
            accountsOk &= near(b.cash, k * a.cash) && near(b.callDue, k * a.callDue) && near(b.due, k * a.due) && near(b.paid, k * a.paid)
                    && near(b.received, k * a.received) && near(b.drawn, k * a.drawn) && b.share == a.share;
        }
        for (var e : sn.flows.entrySet()) flowsOk &= near(t.flows.get(e.getKey()), (e.getKey().startsWith("homes") ? 1 : k) * e.getValue());
        check("redenominate(3): the quotes, prices and charges are three times, the counts and stale months are not", rows);
        check("...a cohort's basis, loan and arrears are three times, its homes and age are not", cohortsOk);
        check("...an account's cash and call are three times, its share is not", accountsOk);
        check("...the flows' money is three times, the counts of homes are not", flowsOk);

        // ---- a month with no trade keeps the last price and is stale
        HousingInventory.Key tradedKey = null;
        double traded = 0;
        for (HomeMarket.ClassRow c : sn.classes) if (c.tradeQuantity > 0) { tradedKey = c.key(); traded = c.lastTrade; }
        check("fixture: a class traded last month (" + traded + ")", tradedKey != null && traded > 0);
        if (tradedKey != null) {
            check("a class that traded has no stale month", hm.classRow(tradedKey).stale == 0);
            g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 0);
            hm.month(g);
            HomeMarket.ClassRow after = hm.classRow(tradedKey);
            check("a month with no household buyer: no trade, one stale month", after.tradeQuantity == 0 && after.tradeValue == 0 && after.stale == 1);
            close("...the last price kept", after.lastTrade, traded, 1e-12);
            check("...and the month's closings are none", hm.closedHomes(0) == 0 && hm.closedHomes(1) == 0 && hm.closedHomes(2) == 0 && hm.closedHomes(3) == 0);
        }

        // ---- a thousand times the homes: a thousand times the flows, the same rows
        Game big = homeCity("home-market-scale", 40_000);
        HomeMarket manyMarket = new HomeMarket(), oneMarket = new HomeMarket();
        scenario(big, manyMarket, 1000);
        scenario(big, oneMarket, 1);
        HomeMarket.Snapshot one = oneMarket.snapshot(), many = manyMarket.snapshot();
        boolean ratio = one.flows.keySet().equals(many.flows.keySet()) && !one.flows.isEmpty();
        for (var e : one.flows.entrySet()) if (many.flows.containsKey(e.getKey()) && e.getValue() != 0 && !e.getKey().equals(HomeMarket.DEBT_PREPAID)) {
            boolean fine = Math.abs(many.flows.get(e.getKey()) / e.getValue() - 1000) <= 1e-6 * 1000;
            if (!fine) System.out.printf("   %s: %.9g against %.9g%n", e.getKey(), e.getValue(), many.flows.get(e.getKey()));
            ratio &= fine;
        }
        check("x1000 counts: every flow is a thousand times but the debt prepaid, which is the city's own and not scaled by the fixture (" + one.flows.size() + " lines)", ratio);
        check("...with the same number of class, cohort and account rows (" + one.classes.size() + ", " + one.cohorts.size() + ", " + one.accounts.size() + ")",
                one.cohorts.size() == many.cohorts.size() && one.classes.size() == many.classes.size() && one.accounts.size() == many.accounts.size() && one.cohorts.size() > 0);
        boolean cohortRatio = one.cohorts.size() == many.cohorts.size();
        for (int i = 0; cohortRatio && i < one.cohorts.size(); i++)
            cohortRatio &= Math.abs(many.cohorts.get(i).homes - 1000 * one.cohorts.get(i).homes) <= 1e-6 * Math.max(1, many.cohorts.get(i).homes)
                    && Math.abs(many.cohorts.get(i).owedLoan - 1000 * one.cohorts.get(i).owedLoan) <= 1e-6 * Math.max(1, many.cohorts.get(i).owedLoan);
        for (int i = 0; i < Math.min(one.cohorts.size(), many.cohorts.size()); i++) if (!(Math.abs(many.cohorts.get(i).homes - 1000 * one.cohorts.get(i).homes) <= 1e-6 * Math.max(1, many.cohorts.get(i).homes)))
            System.out.printf("   cohort %d %s: homes %.9g against %.9g, owed loan %.9g against %.9g%n", i, one.cohorts.get(i).kind, one.cohorts.get(i).homes, many.cohorts.get(i).homes, one.cohorts.get(i).owedLoan, many.cohorts.get(i).owedLoan);
        check("...and each cohort's homes and arrears a thousand times", cohortRatio);
    }

    /* ======= 21 to 25: the households' search for a home (slice 4b2) ======= */

    /** A city whose first working cells are made `counts` households each, placed by the renters' clearing in the homes they like best: their leases are the tenancy the buyers read. */
    static Game buyersCity(String label, int structures, double... counts) {
        return homeCity(label, structures, g -> {
            List<HousingChoice.Demand> ds = new ArrayList<>();
            for (int i = 0; i < counts.length; i++) ds.add(HomeMarket.demandOf(workingCell(g, i, counts[i], 0), counts[i], 1e6));
            return ds;
        });
    }

    static Map<Key, Double> tenancy(Game g, String cell) {
        Map<Key, Double> out = new java.util.LinkedHashMap<>();
        for (HousingChoice.Lease l : g.getSectors().realEstate().housingMarket().leases()) if (l.cell().equals(cell)) out.merge(l.home(), l.households(), Double::sum);
        return out;
    }

    static HomeMarket.Search searchOf(List<HomeMarket.Search> all, String cell) {
        for (HomeMarket.Search s : all) if (s.cell().equals(cell)) return s;
        return null;
    }

    static HomeMarket.Group groupOf(HomeMarket.Search s, Key tenancy) {
        for (HomeMarket.Group gr : s.groups()) if (java.util.Objects.equals(gr.tenancy(), tenancy)) return gr;
        return null;
    }

    static double seekersOf(HomeMarket.Search s) {
        double t = 0;
        for (HomeMarket.Group gr : s.groups()) t += gr.seekers();
        return t;
    }

    static double bought(List<HomeMarket.Purchase> ps) {
        double t = 0;
        for (HomeMarket.Purchase p : ps) t += p.quantity();
        return t;
    }

    /** The mass of the regions of ONE offer that buy it at a tier. */
    static double massAt(List<Region> rs, int tier) {
        double t = 0;
        for (Region r : rs) if (r.tier[0] == tier) t += r.mass;
        return t;
    }

    /** One home's offer to a buyer: its price and its class's struck charges, with the parking the pool would bill `cars` cars a household. */
    static Offer offerFor(Game g, HomeMarket hm, Key k, double price, double cars) {
        HomeMarket.Charge c = hm.charge(k);
        double bays = 0;
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.key().equals(k)) bays = g.getSectors().realEstate().parking().quote(k, s.dwelling(), cars, 1);
        return new Offer(price, new Carry(c.tax(), c.fee(), c.ownerCost(), c.heat(), bays));
    }

    /** A household that fits any home: the demand of a synthetic search, so that only the money decides. */
    static HousingChoice.Demand anyone(String cell) { return new HousingChoice.Demand(cell, 100, 1, 0, false, 0, false, 1000); }

    /** A cell with no spread at all: its savings and its income are what they say, so a line is crossed or it is not. */
    static Buyer fixed(double gross, double takeHome, double essentials, double otherDebt, double savings) {
        return new Buyer(gross, takeHome, essentials, otherDebt, savings, 0, 0);
    }

    static HomeMarket.Search lone(String cell, Buyer b, Key tenancy, double seekers) {
        return new HomeMarket.Search(cell, anyone(cell), b, 0, List.of(new HomeMarket.Group(tenancy, seekers)));
    }

    /** The same search, for a household that fits any home. */
    static HomeMarket.Search anywhere(HomeMarket.Search s) { return new HomeMarket.Search(s.cell(), anyone(s.cell()), s.buyer(), s.cars(), s.groups()); }

    static HomeMarket.Listing vacantListing(Key k, double left, double price) { return new HomeMarket.Listing(null, k, false, left, price); }

    static HomeMarket.Listing tenantsListing(Key k, double left, double price) { return new HomeMarket.Listing(null, k, true, left, price); }

    /** The month's facts of these classes alone, as a market that held no other: a search weighs the shadow of every class Real Estate holds and does not list, so a fixture about the listings it gives must not have the city's thirty others in it. */
    static HomeMarket.MonthContext knowing(Game g, HomeMarket hm, Collection<Key> keys) {
        Map<Key, HomeMarket.Info> all = hm.infos(g), some = new java.util.LinkedHashMap<>();
        for (Key k : keys) if (all.containsKey(k)) some.put(k, all.get(k));
        return new HomeMarket.MonthContext(g, some);
    }

    /** All the homes of a class, whoever owns them: what the pressure on its quote is read against (SELL_PACE of them a month). */
    static double classHomes(Game g, Key k) {
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.key().equals(k)) return s.homes();
        return 0;
    }

    /** The harness's own pressure: the funded matches sought less the homes offered, over the most of the two and a month's turnover of the class, within -1 and 1. */
    static double pressure(double wanted, double offered, double homes) {
        double top = Math.max(Math.max(wanted, offered), Math.max(HomeMarket.SELL_PACE * homes, 1e-9));
        return Math.max(-1, Math.min(1, (wanted - offered) / top));
    }

    /** The game's bank at the middle of its capital band (13's midBank) with a book of about `book`: room to lend, insured and not. */
    static void roomy(Game g, double book) {
        double m = book / (BANK_SECTOR + BANK_CARDS + BANK_INSURED + BANK_UNINSURED);
        Bank b = g.getBank();
        strike(b, BANK_SECTOR * m, BANK_CARDS * m, BANK_INSURED * m, BANK_UNINSURED * m, BANK_SAVINGS * m);
        b.setForeignDeposits(b.getBook());
        double ratio = b.capitalMinimum() + .5 * (b.capitalTarget() - b.capitalMinimum());
        b.setForeignDeposits(b.getBook() - ratio * b.getWeightedBook());
    }

    /** A freehold class of Real Estate's with vacant homes and no tenant. */
    static HousingInventory.Stock pickEmpty(Game g, double vacant) {
        HousingInventory inv = invOf(g);
        for (HousingInventory.Stock s : inv.stock())
            if (!commonStock(s) && s.structures() > 0 && inv.vacant(s.key(), RE_OWNER) >= vacant && inv.occupied(s.key(), RE_OWNER) < 1e-9) return s;
        return null;
    }

    /* ---- 21 ---- */

    static void tenants() {
        section("21. a tenant group buys the home it rents (titles occupied, no vacancy consumed); a group the cash test refuses keeps renting");
        Game g = buyersCity("home-market-tenants", 40, 3000);
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        EconomyManager em = g.getEconomyManager();
        String RE = g.getSectors().realEstate().key();
        Household cell = workingCell(g, 0, 3000, 0);
        Map<Key, Double> rented = tenancy(g, cell.key());
        Key k = null;
        double most = 0, housed = 0;
        for (Map.Entry<Key, Double> e : rented.entrySet()) {
            housed += e.getValue();
            if (e.getValue() > most) { most = e.getValue(); k = e.getKey(); }
        }
        check("fixture: the cell rents homes (" + rented.size() + " classes, " + housed + " of its 3000 households housed)", k != null && housed > 0);
        if (k == null) return;
        double price = classCapital(g, k);
        hm.strikeCharges(g);
        double rate = hm.rate(g, false);
        Offer offer = offerFor(g, hm, k, price, 0);
        // the mean household: take-home twice what the 5% tier needs of a mean income, nothing to pay before housing, savings far over the tiers
        double perUnit = HomeLoan.tier(buyer(1, 1, 0, 0, 1), offer, rate, HomeLoan.DOWN_TIERS[0]).income();
        double rent = g.getSectors().realEstate().housingMarket().rentFor(cell.key(), cell.households());
        cell.disposable = 2 * perUnit; cell.afterFixed = cell.disposable - rent; cell.subsistence = 0; cell.savings = 40 * price; cell.cars = 0;

        // ---- what is read from the books
        HomeMarket.Search s = searchOf(hm.searches(g), cell.key());
        check("the cell looks to buy: it is a search", s != null);
        if (s == null) return;
        double want = cell instanceof WorkingHousehold w && w.stage() == AdultStage.YOUNG ? HomeMarket.WANT_YOUNG : HomeMarket.WANT_ESTABLISHED;
        double seekers = HomeMarket.BUY_PACE / 12 * want * cell.households(), total = Math.max(cell.households(), housed);
        close("seekers: BUY_PACE / 12 of the gap, the wanted share of its stage less no owners", seekersOf(s), seekers, 1e-9);
        close("...the tenants of its largest class are that class's share of the cell's leases", groupOf(s, k).seekers(), seekers * most / total, 1e-9);
        check("...the households without a lease are a group apart (" + (total - housed) + ")",
                total - housed > 1e-9 ? groupOf(s, null) != null && Math.abs(groupOf(s, null).seekers() - seekers * (total - housed) / total) <= 1e-9 * seekers : groupOf(s, null) == null);
        cell.households = 4000;
        HomeMarket.Search grown = searchOf(hm.searches(g), cell.key());
        double seekers4 = HomeMarket.BUY_PACE / 12 * want * 4000;
        close("a cell grown past its leases: its unhoused are their own group, in the cell's share", groupOf(grown, null).seekers(), seekers4 * (4000 - housed) / 4000, 1e-9);
        cell.households = 3000;
        Buyer b = s.buyer();
        close("the mean household's take-home is the cell's", b.takeHome(), cell.disposable, 1e-9);
        close("...its savings mean is the cell's savings per household", b.savingsMean(), cell.savings, 1e-12);
        check("...its spreads are CellSpread.SAVINGS_SIGMA and HomeLoan.INCOME_SIGMA", b.savingsSigma() == CellSpread.SAVINGS_SIGMA && b.incomeSigma() == HomeLoan.INCOME_SIGMA);
        check("...its gross is no less than its take-home, its essentials and other debt nothing", b.gross() >= b.takeHome() && Math.abs(b.essentials()) < 1e-9 && b.otherDebt() == 0);
        cell.subsistence = 40; cell.afterFixed = cell.disposable - rent - 25; cell.minimumDue = 12; cell.studentRepaid = 3; cell.studentInterest = 1;
        Buyer b2 = searchOf(hm.searches(g), cell.key()).buyer();
        close("essentials: the food basket and the fixed bills taken before the rent (40 + 25)", b2.essentials(), 65, 1e-9);
        close("other debt: the card's minimum and the student loan's instalment and interest (12 + 3 + 1)", b2.otherDebt(), 16, 1e-9);
        cell.subsistence = 0; cell.afterFixed = cell.disposable - rent; cell.minimumDue = 0; cell.studentRepaid = 0; cell.studentInterest = 0;

        // ---- the tenants buy the home they rent
        s = searchOf(hm.searches(g), cell.key());
        HousingChoice.Offer ofK = null;
        for (HousingChoice.Offer o : g.getSectors().realEstate().housingMarket().offers()) if (o.key().equals(k)) ofK = o;
        check("fixture: the class they rent is suitable for the cell's own demand", ofK != null && HousingChoice.suitable(s.demand(), ofK, false));
        double groupSeekers = groupOf(s, k).seekers();
        roomy(g, 1e5 * price);
        em.setSectorCash(RE, 1e10);
        double left = inv.occupied(k, RE_OWNER);
        HomeMarket.Listing own = tenantsListing(k, left, price);
        List<HomeMarket.Listing> ls = new ArrayList<>(List.of(own));
        List<HomeMarket.Purchase> ps = hm.householdBuyers(g, ls);
        List<Region> regions = HomeLoan.regions(s.buyer(), List.of(offer), rate);
        double got = bought(ps), expect = 0;
        boolean byTier = true, theirs = true;
        for (int t = 0; t <= TOP; t++) {
            double at = 0;
            for (HomeMarket.Purchase p : ps) if (p.tier() == t) at += p.quantity();
            byTier &= Math.abs(at - groupSeekers * massAt(regions, t)) <= 1e-9 * Math.max(1, at);
            expect += groupSeekers * massAt(regions, t);
        }
        for (HomeMarket.Purchase p : ps) theirs &= p.listing() == 0 && p.cell().equals(cell.key());
        check("fixture: the group qualifies (" + got + " of its " + groupSeekers + " seekers)", got > 0 && got < groupSeekers);
        close("the group asks for the home it rents: its seekers times the regions' mass that can afford it", got, expect, 1e-9);
        check("...at the down payment tier each region reaches, and the cell's other groups ask for none of a tenants' home", byTier && theirs);
        double owned0 = inv.owned(k, HH_OWNER), occ0 = inv.occupied(k, HH_OWNER), reOwned0 = inv.owned(k, RE_OWNER), reOcc0 = inv.occupied(k, RE_OWNER), vac0 = inv.vacant(k, RE_OWNER);
        double savings0 = cell.savings() * cell.households(), owners0 = cell.owners() * cell.households(), closed0 = hm.closedHomes(0);
        double cash = 0;
        for (HomeMarket.Purchase p : ps) cash += p.quantity() * price * (HomeLoan.DOWN_TIERS[p.tier()] + HomeLoan.CLOSING_TAX);
        hm.closePurchases(g, ls, hm.infos(g), ps);
        close("closed: the households hold the homes", inv.owned(k, HH_OWNER) - owned0, got, 1e-9);
        close("...and live in them (the occupancy moves with the title)", inv.occupied(k, HH_OWNER) - occ0, got, 1e-9);
        close("...Real Estate holds that many fewer", reOwned0 - inv.owned(k, RE_OWNER), got, 1e-9);
        close("...and has that many fewer let", reOcc0 - inv.occupied(k, RE_OWNER), got, 1e-9);
        close("...and no vacancy was consumed: its vacant homes of the class are what they were", inv.vacant(k, RE_OWNER), vac0, 1e-9);
        close("the cell's owners are the homes bought", cell.owners() * cell.households() - owners0, got, 1e-9);
        close("...paid for from its savings: the down payments and the closing tax", savings0 - cell.savings() * cell.households(), cash, 1e-9);
        close("the month's closings are those homes", hm.closedHomes(0) - closed0, got, 1e-9);
        close("the listing is left what was not bought", own.left, left - got, 1e-9);

        // ---- a group the cash test refuses keeps renting
        HousingInventory.Stock cs = pickClass(g, true, 1, -1);
        check("fixture: a class with a common fee stands", cs != null);
        if (cs == null) return;
        Key kc = cs.key();
        double pc = classCapital(g, kc);
        hm.strikeCharges(g);
        Offer oc = offerFor(g, hm, kc, pc, 0);
        double fee = oc.carry().fee(), essentials = 500;
        check("fixture: its home pays a fee (" + fee + ")", fee > 0);
        Tier t3 = HomeLoan.tier(buyer(1, 1, 0, 0, 1), oc, rate, HomeLoan.DOWN_TIERS[TOP]);
        double need = essentials + t3.contractPayment() + oc.carry().tax() + fee + oc.carry().ownerCost() + oc.carry().parking();
        double halfFee = need - (1 - HomeLoan.FEE_IN_GDS) * fee;
        double take = halfFee * (1 + 1e-7), rich = 1e3 * pc;
        Tier line = HomeLoan.tier(fixed(1e12, take, essentials, 0, rich), oc, rate, HomeLoan.DOWN_TIERS[TOP]);
        check("fixture: GDS and TDS pass, and the cash test would pass counting half the fee (" + halfFee / take + " of the take-home)", line.gdsIncome() < 1 && line.tdsIncome() < 1 && halfFee / take < 1);
        check("...but the cash test with the whole fee needs " + line.cashIncome() + " of the mean take-home", line.cashIncome() > 1);
        HomeMarket.Listing occ = tenantsListing(kc, 1e6, pc);
        check("so the tenant group keeps renting: it asks for nothing", hm.search(g, List.of(occ), List.of(lone("cell-x", fixed(1e12, take, essentials, 0, rich), kc, 100))).isEmpty());
        List<HomeMarket.Purchase> yes = hm.search(g, List.of(occ), List.of(lone("cell-x", fixed(1e12, need * (1 + 1e-7), essentials, 0, rich), kc, 100)));
        check("...a hair over the full fee's line it buys all its seekers, at the 20% tier", yes.size() == 1 && yes.get(0).tier() == TOP && Math.abs(yes.get(0).quantity() - 100) < 1e-9);
    }

    /* ---- 22 ---- */

    static void outsiders() {
        section("22. an outside buyer consumes a vacant listing and not a tenant's home; no second home; a shut-out share seeks nothing");
        Game g = buyersCity("home-market-outsiders", 40, 3000, 3000);
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        EconomyManager em = g.getEconomyManager();
        HouseholdBalance balance = g.getHouseholdBalance();
        String RE = g.getSectors().realEstate().key();
        Household cell = workingCell(g, 0, 3000, 0), two = workingCell(g, 1, 12, 0);
        HousingInventory.Stock sv = pickClass(g, false, 20, -1);
        check("fixture: a freehold class with twenty vacant homes", sv != null);
        if (sv == null) return;
        Key kv = sv.key();
        double price = classCapital(g, kv);
        hm.strikeCharges(g);
        double rate = hm.rate(g, false);
        Offer offer = offerFor(g, hm, kv, price, 0);
        double perUnit = HomeLoan.tier(buyer(1, 1, 0, 0, 1), offer, rate, HomeLoan.DOWN_TIERS[0]).income();
        for (Household c : new Household[] {cell, two}) {
            double rent = g.getSectors().realEstate().housingMarket().rentFor(c.key(), c.households());
            c.disposable = 2 * perUnit; c.afterFixed = c.disposable - rent; c.subsistence = 0; c.savings = 40 * price; c.cars = 0;
        }
        roomy(g, 1e5 * price);
        em.setSectorCash(RE, 1e10);

        // ---- a shut-out share seeks nothing, and only the working and the retired search
        double base = seekersOf(searchOf(hm.searches(g), cell.key()));
        check("fixture: the cell searches (" + base + " seekers)", base > 0);
        cell.shutOut = .25;
        close("a quarter of the cell shut out of credit: three quarters of the seekers", seekersOf(searchOf(hm.searches(g), cell.key())), .75 * base, 1e-9);
        cell.shutOut = 1;
        check("...all of it shut out: the cell seeks nothing and is no search", searchOf(hm.searches(g), cell.key()) == null);
        cell.shutOut = 0;
        int others = 0;
        Household retired = null;
        for (Household c : balance.cells()) {
            if (c instanceof RetiredHousehold && retired == null) retired = c;
            if (!(c instanceof WorkingHousehold) && !(c instanceof RetiredHousehold)) {
                c.households = 100; c.savings = 1e6; c.disposable = 1e4; c.afterFixed = 0; c.subsistence = 0;
                others++;
            }
        }
        boolean onlyRenters = true;
        for (HomeMarket.Search s : hm.searches(g)) onlyRenters &= balance.cellByKey(s.cell()) instanceof WorkingHousehold || balance.cellByKey(s.cell()) instanceof RetiredHousehold;
        check("students, orphans, prisoners, the unemployed and the owners of firms (" + others + " cells, with money and income) search for nothing", others > 0 && onlyRenters);
        if (retired != null) {
            retired.households = 100; retired.savings = 40 * price; retired.disposable = 2 * perUnit; retired.afterFixed = retired.disposable; retired.subsistence = 0; retired.cars = 0;
            HomeMarket.Search rs = searchOf(hm.searches(g), retired.key());
            check("a retired cell with money is a search", rs != null);
            if (rs != null) close("...and wants HomeMarket.WANT_RETIRED of its households", seekersOf(rs), HomeMarket.BUY_PACE / 12 * HomeMarket.WANT_RETIRED * 100, 1e-9);
            retired.disposable = 0;
        }

        // ---- no second home: a cell at its wanted share seeks none, and its owners never pass it
        double wantB = two instanceof WorkingHousehold w && w.stage() == AdultStage.YOUNG ? HomeMarket.WANT_YOUNG : HomeMarket.WANT_ESTABLISHED;
        boolean never = true;
        double last = 0;
        for (int month = 0; month < 30; month++) {
            HomeMarket.Search sb = searchOf(hm.searches(g), two.key());
            if (sb == null) break;
            HomeMarket.Listing lv = vacantListing(kv, inv.vacant(kv, RE_OWNER), price);
            List<HomeMarket.Listing> one = new ArrayList<>(List.of(lv));
            hm.closePurchases(g, one, hm.infos(g), hm.search(g, one, List.of(anywhere(sb))));
            never &= two.owners() <= wantB + 1e-9 && two.owners() <= 1 && two.owners() >= last - 1e-12;
            last = two.owners();
        }
        check("thirty months of buying: the cell's owners grow, and never pass the wanted share (" + last + " of " + wantB + ") nor its households", never && last > 0 && last < wantB);
        HomeKey held = new HomeKey(kv.recipe(), kv.dwelling(), true);
        balance.addHomes(two.key(), held, heldPosition(g, true, (wantB - two.owners()) * two.households(), price, .9 * price, rate, 0, 0, 0, 0), 0);
        close("fixture: the cell owns exactly its wanted share", two.owners(), wantB, 1e-9);
        check("a cell at its wanted share seeks no second home: it is no search", searchOf(hm.searches(g), two.key()) == null);
        balance.addHomes(two.key(), held, heldPosition(g, true, .1 * two.households(), price, .9 * price, rate, 0, 0, 0, 0), 0);
        check("...nor one over it (" + two.owners() + " of " + wantB + "), and its owners are no more than its households", searchOf(hm.searches(g), two.key()) == null && two.owners() <= 1);

        // ---- an outside buyer: the unhoused and the tenants of another class buy a vacant home, and none of a tenant's
        Key other = null;
        for (HousingInventory.Stock s : inv.stock()) if (!s.key().equals(kv)) { other = s.key(); break; }
        Buyer five = fixed(1e9, 1e9, 0, 0, .08 * price);       // its savings reach the 5% tier and not the 10%
        HomeMarket.Listing occ = tenantsListing(kv, 1e6, price), vac = vacantListing(kv, 1e6, price);
        check("a tenant of another class asks for none of a tenants' home", hm.search(g, List.of(occ), List.of(lone("cell-x", five, other, 50))).isEmpty());
        check("...nor does a household with no home of its own", hm.search(g, List.of(occ), List.of(lone("cell-x", five, null, 50))).isEmpty());
        close("...its own tenants ask for it, all of them", bought(hm.search(g, List.of(occ), List.of(lone("cell-x", five, kv, 50)))), 50, 1e-9);
        close("a vacant home is for anyone: the other class's tenants ask for it", bought(hm.search(g, List.of(vac), List.of(lone("cell-x", five, other, 50)))), 50, 1e-9);
        close("...the households with no home", bought(hm.search(g, List.of(vac), List.of(lone("cell-x", five, null, 50)))), 50, 1e-9);
        close("...and the class's own tenants", bought(hm.search(g, List.of(vac), List.of(lone("cell-x", five, kv, 50)))), 50, 1e-9);
        HomeMarket.Listing vl = vacantListing(kv, inv.vacant(kv, RE_OWNER), price);
        List<HomeMarket.Listing> ls = new ArrayList<>(List.of(vl));
        List<HomeMarket.Purchase> ps = hm.search(g, ls, List.of(new HomeMarket.Search(cell.key(), anyone(cell.key()), five, 0,
                List.of(new HomeMarket.Group(null, 3), new HomeMarket.Group(other, 3)))));
        double q = bought(ps);
        close("fixture: both groups buy the home at the 5% tier (six homes)", q, 6, 1e-9);
        double vac0 = inv.vacant(kv, RE_OWNER), reOcc0 = inv.occupied(kv, RE_OWNER), hhOcc0 = inv.occupied(kv, HH_OWNER), reOwned0 = inv.owned(kv, RE_OWNER);
        hm.closePurchases(g, ls, hm.infos(g), ps);
        close("closed: a vacant home bought is a vacancy consumed", vac0 - inv.vacant(kv, RE_OWNER), q, 1e-9);
        close("...Real Estate holds that many fewer, and has no home more or less let", reOwned0 - inv.owned(kv, RE_OWNER), q, 1e-9);
        close("...(let)", inv.occupied(kv, RE_OWNER), reOcc0, 1e-12);
        close("...and the buyers live in them", inv.occupied(kv, HH_OWNER) - hhOcc0, q, 1e-9);
    }

    /* ---- 23 ---- */

    /** What a cell with no spread buys of one listing: the tier of its one row, or -1 for none, and the quantity of it. */
    static double[] buysOne(Game g, HomeMarket hm, HomeMarket.Listing l, Buyer b, double seekers) {
        List<HomeMarket.Purchase> ps = hm.search(g, List.of(l), List.of(lone("cell-x", b, null, seekers)));
        return ps.size() == 1 ? new double[] {ps.get(0).tier(), ps.get(0).quantity()} : new double[] {-1, bought(ps)};
    }

    static void thresholds() {
        section("23. the qualifying thresholds from both sides: savings by tier, GDS, TDS and the cash test, then a live cell's masses at the line");
        Game g = buyersCity("home-market-thresholds", 40, 3000);
        HomeMarket hm = marketOf(g);
        HousingInventory.Stock sv = pickClass(g, true, 5, -1);
        if (sv == null) sv = pickClass(g, false, 5, -1);
        check("fixture: a class with homes to sell", sv != null);
        if (sv == null) return;
        Key k = sv.key();
        double price = classCapital(g, k);
        hm.strikeCharges(g);
        double rate = hm.rate(g, false);
        Offer offer = offerFor(g, hm, k, price, 0);
        Carry c = offer.carry();
        HomeMarket.Listing l = vacantListing(k, 1e6, price);
        Tier[] ts = HomeLoan.tiers(buyer(1, 1, 0, 0, 1), offer, rate);
        double hair = 1e-7, rich = 1e3 * price, big = 1e12;

        // ---- savings: each tier's need (its down payment and the closing tax) from both sides, the income far over every line
        for (int t = 0; t <= TOP; t++) {
            double[] under = buysOne(g, hm, l, fixed(big, big, 0, 0, ts[t].savings() * (1 - hair)), 10);
            double[] over = buysOne(g, hm, l, fixed(big, big, 0, 0, ts[t].savings() * (1 + hair)), 10);
            String tier = "the " + Math.round(100 * HomeLoan.DOWN_TIERS[t]) + "% tier's need";
            check("savings a hair under " + tier + ": " + (t == 0 ? "none buys" : "it buys at the tier below"), t == 0 ? under[0] == -1 && under[1] == 0 : under[0] == t - 1 && Math.abs(under[1] - 10) < 1e-9);
            check("...and a hair over it buys at the tier", over[0] == t && Math.abs(over[1] - 10) < 1e-9);
        }

        // ---- the income lines, each at the 20% tier (savings far over every need): the other two tests far from binding
        Tier top = ts[TOP];
        double counted = top.stressPayment() + c.tax() + c.heat() + HomeLoan.FEE_IN_GDS * c.fee();
        double gdsLine = counted / HomeLoan.GDS;
        double[] gUnder = buysOne(g, hm, l, fixed(gdsLine * (1 - hair), big, 0, 0, rich), 10), gOver = buysOne(g, hm, l, fixed(gdsLine * (1 + hair), big, 0, 0, rich), 10);
        Tier gt = HomeLoan.tier(fixed(gdsLine * (1 - hair), big, 0, 0, rich), offer, rate, HomeLoan.DOWN_TIERS[TOP]);
        check("fixture: gross a hair under the GDS line fails GDS alone (" + gt.gdsIncome() + ")", gt.gdsIncome() > 1 && gt.tdsIncome() <= 1 && gt.cashIncome() < 1);
        check("GDS: a hair under the line none buys, a hair over it all do, at the 20% tier", gUnder[0] == -1 && gOver[0] == TOP && Math.abs(gOver[1] - 10) < 1e-9);
        double debt = counted, tdsLine = (counted + debt) / HomeLoan.TDS;
        double[] tUnder = buysOne(g, hm, l, fixed(tdsLine * (1 - hair), big, 0, debt, rich), 10), tOver = buysOne(g, hm, l, fixed(tdsLine * (1 + hair), big, 0, debt, rich), 10);
        Tier tt = HomeLoan.tier(fixed(tdsLine * (1 - hair), big, 0, debt, rich), offer, rate, HomeLoan.DOWN_TIERS[TOP]);
        check("fixture: gross a hair under the TDS line, with other debt, fails TDS and passes GDS (" + tt.tdsIncome() + ", " + tt.gdsIncome() + ")", tt.tdsIncome() > 1 && tt.gdsIncome() < 1 && tt.cashIncome() < 1);
        check("TDS: a hair under the line none buys, a hair over it all do", tUnder[0] == -1 && tOver[0] == TOP && Math.abs(tOver[1] - 10) < 1e-9);
        double essentials = 800, need = essentials + top.contractPayment() + c.tax() + c.fee() + c.ownerCost() + c.parking();
        double[] cUnder = buysOne(g, hm, l, fixed(big, need * (1 - hair), essentials, 0, rich), 10), cOver = buysOne(g, hm, l, fixed(big, need * (1 + hair), essentials, 0, rich), 10);
        Tier ct = HomeLoan.tier(fixed(big, need * (1 - hair), essentials, 0, rich), offer, rate, HomeLoan.DOWN_TIERS[TOP]);
        check("fixture: take-home a hair under the cash test's line fails the cash test alone (" + ct.cashIncome() + ")", ct.cashIncome() > 1 && ct.gdsIncome() < 1 && ct.tdsIncome() < 1);
        check("the cash test: a hair under the line none buys, a hair over it all do", cUnder[0] == -1 && cOver[0] == TOP && Math.abs(cOver[1] - 10) < 1e-9);

        // ---- a live cell, spread by CellSpread.SAVINGS_SIGMA and HomeLoan.INCOME_SIGMA: the masses at the line are the kernel's, and move by a hair
        Household cell = workingCell(g, 0, 3000, 0);
        double rent = g.getSectors().realEstate().housingMarket().rentFor(cell.key(), cell.households());
        double unit = ts[0].income();
        bankRoom(g, 1000 * price);
        double[] byHair = new double[4];
        int n = 0;
        for (double savingsFactor : new double[] {1 - hair, 1 + hair}) {
            cell.disposable = 1.2 * unit; cell.afterFixed = cell.disposable - rent; cell.subsistence = 0; cell.cars = 0;
            cell.savings = ts[0].savings() * savingsFactor;
            byHair[n++] = liveMass(g, hm, cell, l, offer, rate);
        }
        for (double incomeFactor : new double[] {1 - hair, 1 + hair}) {
            cell.savings = 40 * price;
            cell.disposable = unit * incomeFactor; cell.afterFixed = cell.disposable - rent;
            byHair[n++] = liveMass(g, hm, cell, l, offer, rate);
        }
        check("a live cell's purchases are the kernel's masses: savings a hair under and over the 5% tier's need (" + byHair[0] + ", " + byHair[1] + ")", byHair[0] >= 0 && byHair[1] > 0);
        check("...it moves by no more than a hair, and the more the savings the more it buys", byHair[1] >= byHair[0] && byHair[1] - byHair[0] <= 1e-4 * byHair[1]);
        check("...income a hair under and over the line (" + byHair[2] + ", " + byHair[3] + "): the more the income the more it buys, by a hair", byHair[3] >= byHair[2] && byHair[3] - byHair[2] <= 1e-4 * byHair[3]);
    }

    /** What the live cell asks for of one listing, checked against the kernel's own masses for the buyer the books read: the quantity. */
    static double liveMass(Game g, HomeMarket hm, Household cell, HomeMarket.Listing l, Offer offer, double rate) {
        HomeMarket.Search s = searchOf(hm.searches(g), cell.key());
        if (s == null) return -1;
        List<HomeMarket.Purchase> ps = hm.search(g, List.of(l), List.of(anywhere(s)));
        double expect = 0;
        for (Region r : HomeLoan.regions(s.buyer(), List.of(offer), rate)) expect += seekersOf(s) * r.mass;
        double got = bought(ps);
        check("   the cell's purchases are its seekers times the kernel's regions' mass (" + got + ")", Math.abs(got - expect) <= 1e-9 * Math.max(1, expect));
        return got;
    }

    /* ---- 24 ---- */

    /** Five households of one cell at the 5% tier (insured) and five of another at the 20% tier (not), each asking for the same vacant listing; the game, the market, the two cells' keys and the asks. */
    record Pair(Game g, HomeMarket hm, HomeMarket.Listing l, List<HomeMarket.Purchase> ps, Key k, double price, String a, String b) { }

    static Pair pair(String label) {
        Game g = buyersCity(label, 40, 3000, 3000);
        HomeMarket hm = marketOf(g);
        Household a = workingCell(g, 0, 3000, 0), b = workingCell(g, 1, 3000, 0);
        HousingInventory.Stock s = pickClass(g, false, 20, -1);
        if (s == null) return null;
        Key k = s.key();
        double price = classCapital(g, k);
        a.savings = b.savings = 40 * price;
        hm.strikeCharges(g);
        HomeMarket.Listing l = vacantListing(k, invOf(g).vacant(k, RE_OWNER), price);
        List<HomeMarket.Search> ss = List.of(lone(a.key(), fixed(1e12, 1e12, 0, 0, .08 * price), null, 5), lone(b.key(), fixed(1e12, 1e12, 0, 0, 1e3 * price), null, 5));
        return new Pair(g, hm, l, hm.search(g, List.of(l), ss), k, price, a.key(), b.key());
    }

    /** What the two cells own after the asks close, the bank's room for each kind beforehand, and the vacant homes the closing consumed. */
    static double[] closeAsks(Pair p, java.util.function.Consumer<Game> squeeze) {
        Game g = p.g();
        g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 1e10);
        squeeze.accept(g);
        double insured = g.getBank().homeLendingRoom(true), uninsured = g.getBank().homeLendingRoom(false), vac0 = invOf(g).vacant(p.k(), RE_OWNER);
        p.hm().closePurchases(g, new ArrayList<>(List.of(p.l())), p.hm().infos(g), p.ps());
        Household a = g.getHouseholdBalance().cellByKey(p.a()), b = g.getHouseholdBalance().cellByKey(p.b());
        return new double[] {a.owners() * a.households(), b.owners() * b.households(), vac0 - invOf(g).vacant(p.k(), RE_OWNER), insured, uninsured};
    }

    static void marketMoves() {
        section("24. the bank's room and Real Estate's funding stop closings and only those; the quote rises on unmet demand, falls with unsold asks, and keeps its price in a month with no trade");
        // ---- the bank's room
        Pair p = pair("home-market-room-ok");
        check("fixture: two cells ask for the same listing, at the 5% tier (insured) and the 20% tier (not)", p != null && p.ps().size() == 2
                && p.ps().stream().anyMatch(x -> x.tier() == 0) && p.ps().stream().anyMatch(x -> x.tier() == TOP));
        if (p == null || p.ps().size() != 2) return;
        double loan = 5 * p.price() * 1.1;
        double[] ok = closeAsks(p, g -> roomy(g, 1e5 * p.price()));
        check("fixture: with room to lend, insured and not (" + ok[3] + ", " + ok[4] + " for loans of " + loan + ")", ok[3] > 10 * loan && ok[4] > 10 * loan);
        close("with room, both cells' asks close: the insured five", ok[0], 5, 1e-9);
        close("...and the uninsured five", ok[1], 5, 1e-9);
        close("...ten vacant homes consumed", ok[2], 10, 1e-9);
        Pair u = pair("home-market-room-uninsured");
        double[] noUninsured = closeAsks(u, g -> { roomy(g, 1e5 * u.price()); g.getBank().setWeightedBook(0, 0, g.getBank().capitalLimit()); });
        check("fixture: no room for an uninsured loan, room for an insured (" + noUninsured[3] + ", " + noUninsured[4] + ")", noUninsured[4] == 0 && noUninsured[3] > 10 * loan);
        close("uninsured room 0: the insured cell's five close", noUninsured[0], 5, 1e-9);
        close("...and the uninsured cell's ask stops: it owns none", noUninsured[1], 0, 1e-9);
        close("...only five vacant homes were consumed", noUninsured[2], 5, 1e-9);
        Pair f = pair("home-market-room-none");
        double[] none = closeAsks(f, g -> { Bank b = g.getBank(); strike(b, BANK_SECTOR, BANK_CARDS, BANK_INSURED, BANK_UNINSURED, 1); b.setCash(0); b.setForeignDeposits(0); });
        check("fixture: the bank has no room at all (" + none[3] + ", " + none[4] + ")", none[3] == 0 && none[4] == 0);
        check("room 0: nothing closes, nothing is consumed and neither cell owns a home", none[0] == 0 && none[1] == 0 && none[2] == 0);

        // ---- Real Estate's funding: a sale must repay the debt it releases, from its proceeds and its spare cash
        Game g = buyersCity("home-market-funding", 40, 3000);
        EconomyManager em = g.getEconomyManager();
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        var re = g.getSectors().realEstate();
        String RE = re.key();
        BusinessDebtManager lender = em.getBusinessDebtManager();
        HousingInventory.Stock fs = pickClass(g, false, 20, -1);
        check("fixture: a freehold class to sell from", fs != null);
        if (fs == null) return;
        Key fk = fs.key();
        double fp = classCapital(g, fk);
        Household fc = workingCell(g, 0, 3000, 40 * fp);
        hm.strikeCharges(g);
        roomy(g, 1e5 * fp);
        lender.issueMortgage(RE, 5e9, g.getMonth());
        em.setSectorCash(RE, 1e10);
        em.updateHousing();
        double out3 = 1e10 - hm.spareCash(g, hm.infos(g));
        double gap = Math.min(lender.getMortgagePrincipal(RE), lender.getPrincipal(RE) * builtFor(g, fs) / collateralOf(g)) - fp;
        check("fixture: a home releases more debt than it fetches (" + gap + " a home)", gap > 0);
        if (!(gap > 0)) return;
        em.setSectorCash(RE, out3 + 2.5 * gap);
        HomeMarket.Listing fl = vacantListing(fk, inv.vacant(fk, RE_OWNER), fp);
        List<HomeMarket.Listing> fls = new ArrayList<>(List.of(fl));
        List<HomeMarket.Purchase> fps = hm.search(g, fls, List.of(lone(fc.key(), fixed(1e12, 1e12, 0, 0, .08 * fp), null, 12)));
        close("fixture: twelve homes are asked for", bought(fps), 12, 1e-9);
        double sold0 = hm.closedHomes(0);
        hm.closePurchases(g, fls, hm.infos(g), fps);
        close("Real Estate can fund two and a half of them: that is what closes", hm.closedHomes(0) - sold0, 2.5, 1e-9);
        check("...and its cash is still at or over its three months' outgoings", em.getSectorCash(RE) >= out3 - 1e-3 * Math.max(1, out3));

        // ---- the quote
        Game q = buyersCity("home-market-quote", 40, 3000);
        HomeMarket qm = marketOf(q);
        HousingInventory qinv = invOf(q);
        HousingMarket market = q.getSectors().realEstate().housingMarket();
        EconomyManager qem = q.getEconomyManager();
        String QRE = q.getSectors().realEstate().key();
        HousingInventory.Stock es = pickEmpty(q, 20);
        check("fixture: a freehold class with vacant homes and no tenant", es != null);
        if (es == null) return;
        Key ek = es.key();
        double ep = classCapital(q, ek);
        Household qc = workingCell(q, 0, 3000, 40 * ep);
        qm.strikeCharges(q);
        roomy(q, 1e5 * ep);
        qem.setSectorCash(QRE, 1e10);
        qm.list(q, qm.infos(q));
        setQuote(qm, ek, ep * (1 + 2 * HomeMarket.SELL_GAP));
        List<HomeMarket.Listing> month1 = qm.list(q, qm.infos(q));
        HomeMarket.Listing lv = realEstateListing(month1, ek, false);
        check("fixture: Real Estate lists the class's vacant homes (" + (lv == null ? 0 : lv.left) + ")", lv != null && lv.left > 0);
        if (lv == null) return;
        double offered = lv.left, q0 = qm.classRow(ek).quote;
        List<HomeMarket.Listing> only = new ArrayList<>(List.of(lv));
        // the market knows this class alone: a search weighs the shadow of every class Real Estate holds and does not list, and demand no home of its first choice can meet is told to that class (the city's thirty others would outrank this one)
        List<HomeMarket.Purchase> asks = qm.search(knowing(q, qm, List.of(ek)), only, List.of(lone(qc.key(), fixed(1e12, 1e12, 0, 0, .08 * ep), null, 1000)));
        close("fixture: a thousand funded households ask for what a few listed homes can give", bought(asks), offered, 1e-9);
        qm.closePurchases(q, only, qm.infos(q), asks);
        qm.strikeTrades(q, qm.infos(q));
        double homesOfClass = classHomes(q, ek);
        double x = pressure(1000, offered, homesOfClass);
        check("fixture: the quote is over V_L, so it leans on the pressure alone", q0 > ep && q0 >= qm.vL(q, ek));
        close("unmet funded demand: the quote steps up by EPS / QUOTE_LAG of the pressure, (wanted - offered) over the most of wanted, offered and SELL_PACE of the class's homes (the demand sought, not the homes it got)", qm.classRow(ek).quote, q0 * (1 + HomeMarket.EPS * x / HomeMarket.QUOTE_LAG), 1e-9);
        check("...and the month traded: the price is the quote it asked and the stale months none", Math.abs(qm.classRow(ek).lastTrade - q0) <= 1e-9 * q0 && qm.classRow(ek).stale == 0
                && Math.abs(qm.classRow(ek).tradeQuantity - offered) <= 1e-9 * offered);
        double traded = qm.classRow(ek).lastTrade, q1 = qm.classRow(ek).quote;
        // a month with no household looking (no cell has an income): asks unsold, no trade
        List<HomeMarket.Listing> month2 = qm.list(q, qm.infos(q));
        double offered2 = realEstateListing(month2, ek, false).left;
        List<HomeMarket.Purchase> nobody = qm.householdBuyers(q, month2);
        qm.closePurchases(q, month2, qm.infos(q), nobody);
        qm.strikeTrades(q, qm.infos(q));
        check("fixture: no household in the city has the income to look (" + nobody.size() + " asks), and homes are offered (" + offered2 + ")", nobody.isEmpty() && offered2 > 0);
        double x2 = pressure(0, offered2, homesOfClass);
        close("unsold asks and nobody looking: the quote steps EPS / QUOTE_LAG of the pressure down, the asks over the most of them and SELL_PACE of the class's homes", qm.classRow(ek).quote, q1 * (1 + HomeMarket.EPS * x2 / HomeMarket.QUOTE_LAG), 1e-9);
        check("...and the asks were under that month's turnover or over it as the fixture meant (the pressure is " + x2 + ")", x2 < 0 && x2 >= -1);
        check("a month with no trade keeps the last price and counts a stale month", qm.classRow(ek).lastTrade == traded && qm.classRow(ek).stale == 1 && qm.classRow(ek).tradeQuantity == 0);
    }

    /* ---- 25 ---- */

    /** The purchases summed by listing and tier, whoever asked. */
    static Map<String, Double> byListingAndTier(List<HomeMarket.Purchase> ps) {
        Map<String, Double> out = new java.util.TreeMap<>();
        for (HomeMarket.Purchase p : ps) out.merge(p.listing() + "/" + p.tier(), p.quantity(), Double::sum);
        return out;
    }

    static boolean sameSums(Map<String, Double> a, Map<String, Double> b, double factor) {
        if (!a.keySet().equals(b.keySet())) return false;
        for (Map.Entry<String, Double> e : a.entrySet()) if (Math.abs(factor * e.getValue() - b.get(e.getKey())) > 1e-9 * Math.max(1, b.get(e.getKey()))) return false;
        return true;
    }

    static void equivalence() {
        section("25. equivalence and scaling: two identical cells buy what one of their sum buys, in any order; a thousand times the households is a thousand times the purchases, in the same rows");
        Game g = homeCity("home-market-equivalence", 40);
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        List<Key> keys = new ArrayList<>();
        for (HousingInventory.Stock s : inv.stock()) if (s.structures() > 0 && classCapital(g, s.key()) > 0 && keys.size() < 3) keys.add(s.key());
        check("fixture: three classes stand", keys.size() == 3);
        if (keys.size() < 3) return;
        hm.strikeCharges(g);
        HomeMarket.MonthContext ctx = knowing(g, hm, keys);   // the three classes alone: the households weigh the listings given, not the shadows of the city's others
        double rate = hm.rate(g, false), top = 0;
        for (Key k : keys) top = Math.max(top, HomeLoan.tier(buyer(1, 1, 0, 0, 1), offerFor(g, hm, k, classCapital(g, k), 0), rate, HomeLoan.DOWN_TIERS[0]).income());
        double dear = 0;
        for (Key k : keys) dear = Math.max(dear, classCapital(g, k));
        // one cell's mean household spread as the books spread it, its income 1.2 times what the dearest 5% tier needs of a mean income
        Buyer b = buyer(1.5 * top, 1.5 * top, 0, 0, 3 * dear);
        double scale = 1;
        List<HomeMarket.Listing> ls = listingsOf(g, keys, scale);
        Key rented = keys.get(2);
        List<HomeMarket.Group> halves = List.of(new HomeMarket.Group(rented, 30), new HomeMarket.Group(null, 40));
        List<HomeMarket.Group> whole = List.of(new HomeMarket.Group(rented, 60), new HomeMarket.Group(null, 80));
        HomeMarket.Search a = new HomeMarket.Search("cell-a", anyone("cell-a"), b, 0, halves), c = new HomeMarket.Search("cell-b", anyone("cell-b"), b, 0, halves);
        HomeMarket.Search sum = new HomeMarket.Search("cell-ab", anyone("cell-ab"), b, 0, whole);
        List<HomeMarket.Purchase> two = hm.search(ctx, ls, List.of(a, c)), one = hm.search(ctx, listingsOf(g, keys, scale), List.of(sum));
        double supply = 0;
        for (HomeMarket.Listing l : ls) supply += l.left;
        check("fixture: the households buy something, short of what is listed, from more than one listing (" + bought(one) + " of " + supply + ")",
                bought(one) > 0 && bought(one) < 140 && one.stream().map(HomeMarket.Purchase::listing).distinct().count() > 1);
        check("two identical cells buy what one cell of their sum does, by listing and by tier", sameSums(byListingAndTier(two), byListingAndTier(one), 1));
        check("...in twice the rows, one set each", two.size() == 2 * one.size());
        List<HomeMarket.Purchase> reversed = hm.search(ctx, listingsOf(g, keys, scale), List.of(c, a));
        check("...and in any order of the cells", sameSums(byListingAndTier(reversed), byListingAndTier(two), 1));
        List<HomeMarket.Listing> back = new ArrayList<>(listingsOf(g, keys, scale));
        Collections.reverse(back);
        List<HomeMarket.Purchase> shuffled = hm.search(ctx, back, List.of(a, c));
        double reversedTotal = bought(shuffled);
        close("...and of the listings (the same homes bought)", reversedTotal, bought(two), 1e-9);

        // ---- a thousand times the households, a thousand times the homes
        scale = 1000;
        List<HomeMarket.Group> bigHalves = List.of(new HomeMarket.Group(rented, 30 * scale), new HomeMarket.Group(null, 40 * scale));
        List<HomeMarket.Purchase> big = hm.search(ctx, listingsOf(g, keys, scale), List.of(
                new HomeMarket.Search("cell-a", anyone("cell-a"), b, 0, bigHalves), new HomeMarket.Search("cell-b", anyone("cell-b"), b, 0, bigHalves)));
        check("x1000: a thousand times the purchases by listing and tier", sameSums(byListingAndTier(two), byListingAndTier(big), 1000));
        boolean rows = big.size() == two.size();
        for (int i = 0; rows && i < two.size(); i++)
            rows &= big.get(i).listing() == two.get(i).listing() && big.get(i).tier() == two.get(i).tier() && big.get(i).cell().equals(two.get(i).cell());
        check("...in the same rows (" + two.size() + "), the same listings, cells and tiers", rows);
        System.out.printf("   the most a search here meets: %d requests, and of one cell %d sets of homes and %d offers (of %d suitable), the cap %d (section 26 prints a live city's month)%n", hm.mostRequests, hm.mostSets, hm.mostOffers, hm.mostSuitable, HomeMarket.MAX_CONSIDERED);
        considered(g, hm, keys, b);
    }

    /**
     * A group weighs at most MAX_CONSIDERED offers and its cheapest REAL one is always among them: nineteen offers, six classes at three
     * prices each (a tenth of the class's capital apart, so MAX_LOTS or fewer a class) and one more at half the cheapest class's capital,
     * that one a different class's each time, so once it is the lowest-scored class's, and the households whose savings reach only it still
     * buy it though twelve better-scored offers outrank it; first in a market that knows these classes alone, then beside the city's shadows.
     */
    static void considered(Game g, HomeMarket hm, List<Key> keys, Buyer rich) {
        // six classes (the cheapest standing), three lots each and one more at half the cheapest's capital: nineteen offers, MAX_LOTS or fewer a class, more than MAX_CONSIDERED in all
        List<HousingInventory.Stock> stand = new ArrayList<>();
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.structures() > 0 && classCapital(g, s.key()) > 0) stand.add(s);
        stand.sort((a, b) -> Double.compare(classCapital(g, a.key()), classCapital(g, b.key())));
        List<Key> classes = new ArrayList<>();
        for (HousingInventory.Stock s : stand) if (classes.size() < 6) classes.add(s.key());
        check("fixture: six classes stand, three lots each and a seventh lot of one: more offers than MAX_CONSIDERED, and not more than MAX_LOTS of a class (" + classes.size() + ")",
                classes.size() == 6 && 3 * classes.size() > HomeMarket.MAX_CONSIDERED && 4 <= HomeMarket.MAX_LOTS);
        if (classes.size() < 6) return;
        double least = Double.MAX_VALUE;
        for (Key k : classes) least = Math.min(least, classCapital(g, k));
        // savings so that a good share of the cell can afford the cheapest offer and nothing else
        Buyer b = new Buyer(rich.gross(), rich.takeHome(), rich.essentials(), rich.otherDebt(), .2 * least, rich.savingsSigma(), rich.incomeSigma());
        HomeMarket.MonthContext alone = knowing(g, hm, classes);
        boolean bought = true, capped = true, shadowed = true;
        double[] cheapestBought = new double[3];
        for (int v = 0; v < 3; v++) {
            List<HomeMarket.Listing> ls = new ArrayList<>();
            for (int k = 0; k < classes.size(); k++) for (int i = 0; i < 3; i++) ls.add(vacantListing(classes.get(k), 20, classCapital(g, classes.get(k)) * (1 + .1 * i)));
            int cheapest = ls.size();
            ls.add(vacantListing(classes.get(v), 20, .5 * least));
            HomeMarket.Search cell = new HomeMarket.Search("cell-cap", anyone("cell-cap"), b, 0, List.of(new HomeMarket.Group(null, 100)));
            hm.mostRequests = hm.mostSets = hm.mostOffers = hm.mostSuitable = 0;
            List<HomeMarket.Purchase> ps = hm.search(alone, ls, List.of(cell));
            for (HomeMarket.Purchase p : ps) if (p.listing() == cheapest) cheapestBought[v] += p.quantity();
            bought &= cheapestBought[v] > 0;
            capped &= hm.mostSuitable == ls.size() && hm.mostOffers == HomeMarket.MAX_CONSIDERED;
            // ...and the same listings in the whole city, where the shadows of the classes Real Estate does not list are offers too: MAX_SHADOWS of them besides the MAX_CONSIDERED homes for sale, the cheapest real one among those
            hm.mostRequests = hm.mostSets = hm.mostOffers = hm.mostSuitable = 0;
            double before = cheapestBought[v];
            for (HomeMarket.Purchase p : hm.search(g, ls, List.of(cell))) if (p.listing() == cheapest) cheapestBought[v] += p.quantity();
            shadowed &= hm.mostOffers == HomeMarket.MAX_CONSIDERED + HomeMarket.MAX_SHADOWS && hm.mostSuitable > ls.size() && cheapestBought[v] > before;
        }
        System.out.printf("   19 offers, the cap %d: the cheapest, of class 0, 1, 2, bought %.4g, %.4g, %.4g of 40 (with the city's shadows and without)%n", HomeMarket.MAX_CONSIDERED, cheapestBought[0], cheapestBought[1], cheapestBought[2]);
        check("with nineteen suitable offers of six classes a group weighs MAX_CONSIDERED of them (the most it weighed: " + hm.mostOffers + " of " + hm.mostSuitable + " in the city with shadows)", capped);
        check("...and its cheapest real offer is always one of them: households that can afford only it buy it, whichever class it is of", bought);
        check("...with the shadows of the city's other classes beside the listings it weighs MAX_CONSIDERED homes for sale and MAX_SHADOWS shadows besides, and still buys the cheapest real offer", shadowed);
    }

    /** Three listings of the classes: two vacant (the second a tenth dearer) and the third class's tenants' homes, scarce enough to be rationed, `scale` times as many. */
    static List<HomeMarket.Listing> listingsOf(Game g, List<Key> keys, double scale) {
        double pa = classCapital(g, keys.get(0)), pb = classCapital(g, keys.get(1)), pc = classCapital(g, keys.get(2));
        return List.of(vacantListing(keys.get(0), 20 * scale, pa), vacantListing(keys.get(1), 15 * scale, 1.1 * pb), tenantsListing(keys.get(2), 25 * scale, pc));
    }

    /* ======= 26: the month, live (slice 4c1) ======= */

    /** The bank's book of home mortgages less what the cells and the sellers' rows owe of them. */
    static double bookGap(Game g) {
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        HouseholdBalance b = g.getHouseholdBalance();
        return g.getBank().getHomeMortgageBook() - (hm.cohortLoans(true) + hm.cohortLoans(false) + b.homeMortgageBalance(true) + b.homeMortgageBalance(false));
    }

    /** The pools' and the households' residuals of the month just played, within the audit's own tolerance (to the cent). */
    static void audited(Game g, String when) {
        var a = g.getLastMoneyAudit();
        var h = g.getLastHouseholdsAudit();
        check(when + ": the pools conserve money (residual " + a.residual + ")",
                Math.abs(a.residual) <= MoneyAudit.tolerance(Math.abs(a.before) + Math.abs(a.after) + a.inflows + a.outflows));
        check(when + ": the households conserve money (residual " + h.residual + ")",
                Math.abs(h.residual) <= MoneyAudit.tolerance(h.moved() + Math.abs(h.before) + Math.abs(h.after)));
    }

    /** What of the owners' money the budget's lines have not, over the months asked; and what they had. */
    static double budgetGap, homeRevenue, homeClaimed, billsTax, forcedTax, closingTax, homePremiums;

    /** The month's budget lines for the homes against what was paid (the bills, the closings, the sales' claims), and the bridges that must foot with them. */
    static void budgeted(Game g, HomeMarket hm) {
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        HouseholdBalance hb = g.getHouseholdBalance();
        double property = hb.homeBillsTax() + hm.flow(HomeMarket.CLAIM_TAX), closing = hm.flow(HomeMarket.CLOSING_TAX_PAID);
        double premiums = hm.flow(HomeMarket.PREMIUMS), claims = hm.flow(HomeMarket.LOSS_INSURED);
        budgetGap = Math.max(budgetGap, Math.abs(na.getHomePropertyTax() - property) + Math.abs(na.getHomeClosingTax() - closing)
                + Math.abs(na.getHomePremiums() - premiums) + Math.abs(na.getHomeClaims() - claims));
        homeRevenue += property + closing + premiums;
        billsTax += hb.homeBillsTax(); forcedTax += hm.flow(HomeMarket.CLAIM_TAX); closingTax += closing; homePremiums += premiums;
        homeClaimed += claims;
        bridgeGap = Math.max(bridgeGap, Math.abs(g.getTreasuryResidual()));
        earnedGap = Math.max(earnedGap, Math.abs(g.getEarnedResidual()));
        for (TreasuryJournal.Entry e : g.getTreasuryJournal()) homeLineOnBridge |= e.label().contains("ome");
    }
    static double bridgeGap, earnedGap;
    static boolean homeLineOnBridge;

    /** The homes the households hold in the cells' positions (a position per household times the cell's households), of a class or of every class (null). */
    static double positionHomes(Game g, Key k) {
        double t = 0;
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<HomeKey, HomePosition> e : c.homePositions().entrySet())
                if (k == null || (e.getKey().recipe() == k.recipe() && e.getKey().dwelling().equals(k.dwelling()))) t += e.getValue().homes * c.households();
        return t;
    }

    /** Spare homes sold for less than is owed on them: their sellers' to pay, then to owe; no insurer's, no write-off. */
    static void soldShort(Game g, HomeMarket hm, Household source, Household buyer, Key key, HomeKey uninsuredKey, HomeKey insuredKey, double price) {
        HouseholdBalance b = g.getHouseholdBalance();
        Bank bank = g.getBank();
        String[] what = {"what they have saved covers it", "half of it", "nothing saved, and an insured loan", "nothing saved, and arrears", "nothing saved, and arrears of tax past the price"};
        double held = source.savings();
        for (int w = 0; w < 5; w++) {
            HomeKey kind = w == 2 ? insuredKey : uninsuredKey;
            double owedTax = w == 4 ? 9 * price : w == 3 ? .02 * price : 0, owedFee = w >= 3 ? .01 * price : 0, owedCost = w >= 3 ? .005 * price : 0;
            spareOf(b, source, kind, totalPosition(2, price, 3 * price, .04, w >= 3 ? .03 * price : 0, owedFee, owedTax, owedCost), 1);
            hm.intakeFlows(g, b);
            HomeMarket.Cohort c = cohortOf(hm, HomeMarket.Kind.SPARE, source.key(), key);
            HomeMarket.Listing l = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.SPARE, key);
            double q = c.homes, gross = l.price * q, owed = c.balance + c.owedLoan + c.owedTax + c.owedFee + c.owedCost, missing = owed - gross, before = c.balance;
            source.savings = w == 0 ? missing / q * 3 : w == 1 ? missing / q / 2 : 0;
            double own = w == 0 ? missing : w == 1 ? missing / 2 : 0, saved = source.savings() * source.households();
            HomeKey lost = kind.destroyed();
            double debt0 = got(source, lost, 2) * source.households(), lost0 = got(source, lost, 12) * source.households(), due0 = got(source, lost, 6) + got(source, lost, 7) + got(source, lost, 8) + got(source, lost, 9);
            double claims = bank.getInsuranceClaims(), written = bank.getHomeWrittenOff(), repaid = bank.getHomeRepaid(), other = hm.flow(HomeMarket.LOSS_OTHER), treasury = g.getCash(),
                    paidOwn = hm.flow(HomeMarket.SPARE_FROM_SAVINGS), still = hm.flow(HomeMarket.OWED_ON_SPARE), net = hm.flow(HomeMarket.NET_SPARE), left = hm.leftTheCity(), taxPaid = hm.flow(HomeMarket.CLAIM_TAX);
            check("fixture: spare homes sold short, " + what[w] + " (" + missing + " short of " + owed + ")", missing > 0 && hm.close(g, l, q, buyer.key(), 0).homes() == q);
            double closing = (HomeLoan.CLOSING_TAX + HomeLoan.premiumRate(HomeLoan.DOWN_TIERS[0], AM) * (1 - HomeLoan.DOWN_TIERS[0])) * gross;
            close("...their own savings pay what they reach, theirs and no other's of the cell", saved - source.savings() * source.households(), own, 1e-9);
            check("...and the rest is owed still, all of it (" + (missing - own) + "), by as many as sold", near(hm.flow(HomeMarket.SPARE_FROM_SAVINGS) - paidOwn, own)
                    && Math.abs(hm.flow(HomeMarket.OWED_ON_SPARE) - still - (missing - own)) <= 1e-9 * missing);
            double debt = got(source, lost, 2) * source.households() - debt0;
            check("...on a home that is gone, the loan's part on the month's contract", w == 0 ? got(source, lost, 12) * source.households() == lost0
                    : near(got(source, lost, 12) * source.households() - lost0, q) && Math.abs(debt + bank.getHomeRepaid() - repaid - before) <= 1e-9 * before
                    && b.homeContracts().of(kind.insured()).get(b.homeContracts().of(kind.insured()).size() - 1).month == g.getMonth());
            check("...nobody's loss: no claim on the treasury, nothing written off, nothing of the rest forgiven", bank.getInsuranceClaims() == claims && bank.getHomeWrittenOff() == written
                    && hm.flow(HomeMarket.LOSS_OTHER) == other && hm.flow(HomeMarket.NET_SPARE) == net && hm.leftTheCity() == left
                    && Math.abs(g.getCash() - treasury - closing - (hm.flow(HomeMarket.CLAIM_TAX) - taxPaid)) <= 1e-9 * Math.max(1, closing));
            if (w >= 3) {
                double due = (got(source, lost, 6) + got(source, lost, 7) + got(source, lost, 8) + got(source, lost, 9) - due0) * source.households();
                close("...the arrears the price did not reach are arrears still, behind", due, owed - before - (gross - (bank.getHomeRepaid() - repaid)), 1e-9 * before);
                check("...as many behind as sold", got(source, lost, 5) * source.households() >= q * (1 - 1e-9));
            }
            check("...the row is gone", cohortOf(hm, HomeMarket.Kind.SPARE, source.key(), key) == null);
            for (HomePosition p : source.homePositions().values()) for (int k = 0; k < HomePosition.FIELDS; k++) if (!(p.field(k) >= 0)) check("...no figure below nothing", false);
        }
        // its cell emptied before the sale: what is left, and what is owed, goes where its people are: its row's other cells
        source.savings = held;
        Household neighbour = null;
        for (Household h : b.cells()) if (neighbour == null && h != source && h != buyer && h.stockGroup() == source.stockGroup() && h.grownUps() > 0 && !(h.households() > 0)) neighbour = h;
        source.households = -source.households;
        java.util.Map<String, Double> city = b.whereTheyAre(source.key());
        source.households = -source.households;
        java.util.Map<String, Double> unknown = b.whereTheyAre("a cell this city has not");
        double inCity = 0, people = 0, read = 0;
        for (double v : city.values()) inCity += v;
        boolean byPeople = true;
        for (Household h : b.cells()) if (h.households() > 0 && h.grownUps() > 0) people += h.households() * h.grownUps();
        for (Household h : b.cells()) if (h.households() > 0 && h.grownUps() > 0) {
            byPeople &= unknown.containsKey(h.key()) && near(unknown.get(h.key()), h.households() * h.grownUps() / people);
            read += unknown.getOrDefault(h.key(), 0.0);
        }
        check("a cell the city has not, as a save could name: its people are the city's, by the grown-ups (" + unknown.size() + " cells), and no month stops", byPeople && unknown.size() > 1 && near(read, 1));
        check("an emptied cell of a row nobody is in: its people are the city's; of a city nobody is in, nowhere", near(inCity, 1) && city.containsKey(buyer.key()) && !city.containsKey(source.key())
                && new HouseholdBalance().whereTheyAre(source.key()).isEmpty() && b.whereTheyAre(source.key()).equals(java.util.Map.of(source.key(), 1.0)));
        neighbour.households = 4;
        neighbour.savings = price;
        for (boolean shortSale : new boolean[] {false, true}) {
            spareOf(b, source, uninsuredKey, totalPosition(2, price, (shortSale ? 3 : .5) * price, .04, 0, 0, 0, 0), 1);
            hm.intakeFlows(g, b);
            HomeMarket.Cohort c = cohortOf(hm, HomeMarket.Kind.SPARE, source.key(), key);
            HomeMarket.Listing l = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.SPARE, key);
            double households = source.households(), gross = l.price * c.homes, out = hm.leftTheCity(), net0 = hm.flow(HomeMarket.NET_SPARE), still = hm.flow(HomeMarket.OWED_ON_SPARE),
                    own0 = hm.flow(HomeMarket.SPARE_FROM_SAVINGS), other = hm.flow(HomeMarket.LOSS_OTHER), written = bank.getHomeWrittenOff(), missing = c.balance - gross;
            java.util.TreeMap<HomeKey, HomePosition> sourceHomes = new java.util.TreeMap<>(source.homes);
            source.homes.clear();
            source.households = 0;
            java.util.Map<String, Double> where = b.whereTheyAre(source.key());
            boolean row = !where.isEmpty();
            double all = 0, rowPeople = 0, rowSaved = 0, rowOwed = 0;
            for (Household h : b.cells()) if (h.households() > 0 && h.grownUps() > 0 && h.stockGroup() == source.stockGroup()) {
                rowPeople += h.households() * h.grownUps(); rowSaved += h.savings() * h.households(); rowOwed += got(h, uninsuredKey.destroyed(), 2) * h.households();
            }
            for (java.util.Map.Entry<String, Double> e : where.entrySet()) {
                all += e.getValue();
                Household h = b.cellByKey(e.getKey());
                row &= h.stockGroup() == source.stockGroup() && near(e.getValue(), h.households() * h.grownUps() / rowPeople);
            }
            check("fixture: the cell is empty and its row is not; its people are the row's, by the grown-ups", row && near(all, 1) && !where.containsKey(source.key()));
            double buyerPaid = buyer.stockGroup() == source.stockGroup() ? (HomeLoan.DOWN_TIERS[0] + HomeLoan.CLOSING_TAX) * gross : 0;
            hm.close(g, l, c.homes, buyer.key(), 0);
            double nowSaved = 0, nowOwed = 0;
            for (Household h : b.cells()) if (h.households() > 0 && h.grownUps() > 0 && h.stockGroup() == source.stockGroup()) {
                nowSaved += h.savings() * h.households(); nowOwed += got(h, uninsuredKey.destroyed(), 2) * h.households();
            }
            double moved = nowSaved - rowSaved + buyerPaid, own = hm.flow(HomeMarket.SPARE_FROM_SAVINGS) - own0;
            if (shortSale) check("what is short of an emptied cell's sale its row pays and owes (" + own + " and " + (nowOwed - rowOwed) + ")", own > 0 && Math.abs(moved + own) <= 1e-6 * gross
                    && Math.abs(nowOwed - rowOwed + own - missing) <= 1e-6 * missing && near(hm.flow(HomeMarket.OWED_ON_SPARE) - still, nowOwed - rowOwed));
            else check("what an emptied cell's sale leaves is its row's (" + moved + "), not out of the city", Math.abs(moved + missing) <= 1e-6 * gross && near(hm.flow(HomeMarket.NET_SPARE) - net0, -missing));
            check("...and nothing is lost of it", hm.leftTheCity() == out && hm.flow(HomeMarket.LOSS_OTHER) == other && bank.getHomeWrittenOff() == written);
            source.households = households;
            source.homes.putAll(sourceHomes);
        }
        neighbour.homes.clear();
        neighbour.households = neighbour.savings = 0;
    }

    /** What `households` of a cell hold is spare, as the month's moves say it (HouseholdBalance's capture, private to them). */
    static void spareOf(HouseholdBalance b, Household cell, HomeKey key, HomePosition p, double households) {
        try {
            java.lang.reflect.Method capture = HouseholdBalance.class.getDeclaredMethod("captureSpareHomes", String.class, HomeKey.class, HomePosition.class, double.class);
            capture.setAccessible(true);
            capture.invoke(b, cell.key(), key, p, households);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    /** The cell whose households own the most homes. */
    static Household biggestOwners(Game g) {
        Household best = null;
        for (Household c : g.getHouseholdBalance().cells()) if (best == null || c.owners() * c.households() > best.owners() * best.households()) best = c;
        return best;
    }

    /**
     * ...of the cells that earn a wage, as the buyer is picked: the starved owner cell. MA2: on the held world prices the biggest owners were the
     * unemployed off-EI cell (0.2107 homes to COUPLE_TEEN:SKILLED's 0.2056; on main the working cell, 0.2644), and a cell with no wages starved of
     * its savings is evicted by Unemployment for its rent (m47: 94.6 to 0), so its households leave the cell the default's people law reads.
     */
    static Household biggestWorkingOwners(Game g) {
        Household best = null;
        for (Household c : g.getHouseholdBalance().cells())
            if (c instanceof WorkingHousehold && (best == null || c.owners() * c.households() > best.owners() * best.households())) best = c;
        return best;
    }

    static void liveMonths() {
        section("26. the month, live: owners pay their bills, the books balance every month, and a starved cell defaults");
        Game g = ParkingCheck.city("ho1-live");
        g.getCohorts().migrate(450);
        HomeMarket hm = marketOf(g);
        hm.mostRequests = hm.mostSets = hm.mostOffers = hm.mostSuitable = 0;
        HouseholdBalance hb = g.getHouseholdBalance();
        HousingInventory inv = invOf(g);
        Bank bank = g.getBank();
        var re = g.getSectors().realEstate();
        double gap0 = 0;
        for (int w = 0; w < 2; w++) {
            ParkingCheck.play(g, 0);
            double off = 0;
            for (HousingInventory.Stock st : inv.stock()) off = Math.max(off, Math.abs(inv.owned(st.key(), HH_OWNER) - positionHomes(g, st.key())));
            gap0 = Math.max(gap0, off);
            double estate = 0, outbound = 0;
            for (HomeMarket.Cohort c : hm.cohorts()) { if (c.kind == HomeMarket.Kind.ESTATE) estate += c.homes; else outbound += c.homes; }
            System.out.printf("   warm-up month %d: titles off by %.3g, %.6g homes owned, cohorts hold %.3g (estate) %.3g (the rest), RE bought %.3g%n", g.getMonth(), off, positionHomes(g, null), estate, outbound, hm.flow(HomeMarket.BOUGHT_HOMES));
        }
        // the fixture CAUSES the condition that lists homes (the quote above the lender's value) and the one that lets a cell buy (its savings)
        HomeMarket.Snapshot s = hm.snapshot();
        double cheapest = Double.MAX_VALUE;
        for (HomeMarket.ClassRow r : s.classes) if (r.quote > 0) { cheapest = Math.min(cheapest, r.quote); r.quote *= 1.3; }
        check("fixture: the market has struck its quotes by the second month (" + s.classes.size() + " classes, cheapest " + cheapest + ")", s.classes.size() > 0 && cheapest < Double.MAX_VALUE);
        hm.restore(s);
        Household buyer = null;
        for (Household c : hb.cells()) if (c instanceof WorkingHousehold && c.households() > (buyer == null ? 0 : buyer.households())) buyer = c;
        check("fixture: a working cell has households to buy", buyer != null && buyer.households() > 0);
        final String buyerKey = buyer.key();
        hb.receiveCash(buyerKey, buyer.households() * 6 * cheapest);
        System.out.printf("   buyer cell %s: %.2f households, take-home %.4g each, savings %.4g each, cheapest home %.4g%n",
                buyerKey, buyer.households(), buyer.disposable(), buyer.savings(), cheapest);

        double everOwned = 0, everBilled = 0, everPaid = 0, everLent = 0, everClosed = 0;
        boolean titles = true, conservedBills = true, recipients = true, cells = true, accounts = true;
        for (int m = 1; m <= 12; m++) {
            ParkingCheck.play(g, 0);
            String when = "month " + g.getMonth();
            audited(g, when);
            budgeted(g, hm);
            double owned = positionHomes(g, null);
            double billed = hb.homeBillsBilled(), paid = hb.homeBillsPaid(), unpaid = hb.homeBillsUnpaid();
            double closed = hm.closedHomes(0) + hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3) + hm.closedHomes(4);
            everOwned = Math.max(everOwned, owned);
            everBilled += billed; everPaid += paid; everLent += hm.flow(HomeMarket.LOANS_ADVANCED); everClosed += closed;
            double worst = 0;
            Key worstKey = null;
            for (HousingInventory.Stock st : inv.stock()) {
                double off = Math.abs(inv.owned(st.key(), HH_OWNER) - positionHomes(g, st.key()));
                if (off > worst) { worst = off; worstKey = st.key(); }
            }
            if (worst > 1e-9 * Math.max(1, owned)) System.out.printf("      class %s: title %.9g, positions %.9g%n", worstKey, inv.owned(worstKey, HH_OWNER), positionHomes(g, worstKey));
            titles &= worst <= gap0 + 1e-9 * Math.max(1, owned);
            conservedBills &= near(billed, paid + unpaid);
            double fees = 0, accountPaid = 0;
            for (HomeMarket.Account a : hm.accounts()) { fees += a.received; accountPaid += a.paid; }
            recipients &= near(bank.getHomeRepaid(), hb.homeBillsPrincipal() + hm.flow(HomeMarket.CLAIM_PRINCIPAL))
                    && near(bank.getHomeInterest(), hb.homeBillsInterest() + hm.flow(HomeMarket.CLAIM_INTEREST))
                    && near(bank.getHomeLent(), hm.flow(HomeMarket.LOANS_ADVANCED));
            double upkeep = re.pending().upkeepSold, expectUpkeep = hb.homeBillsCosts() + accountPaid + hm.flow(HomeMarket.CLAIM_COSTS);
            accounts &= near(fees, hb.homeBillsFeesTotal()) && upkeep + 1e-9 >= expectUpkeep;
            System.out.printf("      titles off by %.3g; fees received %.6g of %.6g paid; upkeep sold %.6g, at least %.6g%n", worst, fees, hb.homeBillsFeesTotal(), upkeep, expectUpkeep);
            for (Household c : hb.cells()) cells &= c.owners() <= 1 + 1e-9 && c.households() >= 0 && Double.isFinite(c.savings());
            System.out.printf("   %s: owned %.4f homes, bought %.4f (%.4f by RE), billed %.4g paid %.4g unpaid %.4g, bank lent %.4g repaid %.4g, tax %.4g%n",
                    when, owned, closed, hm.closedHomes(0), billed, paid, unpaid, hm.flow(HomeMarket.LOANS_ADVANCED), bank.getHomeRepaid(), hb.homeBillsTax());
        }
        check("purchases happened: households came to own homes (" + everOwned + ") with loans advanced (" + everLent + ")", everOwned > 0 && everLent > 0 && everClosed > 0);
        check("...the bills were billed and paid (" + everBilled + " billed, " + everPaid + " paid)", everBilled > 0 && everPaid > 0);
        // FINDING for 4c2: the titles stand a hair above the positions before the fixture begins (the live village's own months, 1.3e-5 homes of a class at month 20, constant since): the live months make no drift of their own
        check("the titles households hold equal the cells' positions' homes times their households, in every class, every month, to the gap the village's own earlier months left (" + gap0 + " homes)", titles && gap0 < 1e-3);
        check("every month the owners' bills were paid or unpaid, nothing else (billed = paid + unpaid)", conservedBills);
        check("...the bank received exactly the principal and interest the households paid and a sale's claims, and lent what was advanced", recipients);
        check("...the common accounts received exactly the fees paid, and Real Estate booked at least the costs (and the accounts' payments) as upkeep sold", accounts);
        check("...no cell has more owners than households, or a saving that is not finite", cells);
        System.out.printf("   after 12 months: %.4f homes owned, %.4g billed, %.4g paid%n", positionHomes(g, null), everBilled, everPaid);
        System.out.printf("   the most a live month of this city met: %d requests, and of one cell %d sets of homes and %d offers (of %d suitable) with the cap at %d%n", hm.mostRequests, hm.mostSets, hm.mostOffers, hm.mostSuitable, HomeMarket.MAX_CONSIDERED);
        check("a group weighs at most MAX_CONSIDERED homes for sale and MAX_SHADOWS shadows in every month of the live city (the most it met: " + hm.mostOffers + " of " + hm.mostSuitable + " suitable)", hm.mostOffers <= HomeMarket.MAX_CONSIDERED + HomeMarket.MAX_SHADOWS && hm.mostOffers > 0);

        /* ---- a spare home, live ---- */
        Household joined = biggestOwners(g);
        double spareHomes = 0, spareSold = 0, spareNet = 0;
        for (java.util.Map.Entry<HomeKey, HomePosition> e : joined.homes.entrySet()) {       // a tenth of the homes of the cell that owns the most, taken out of what it holds
            if (e.getKey().lost()) continue;
            spareOf(hb, joined, e.getKey(), e.getValue(), .1 * joined.households());
            spareHomes += e.getValue().homes * .1 * joined.households();
            e.getValue().blend(.9, null, 0);
        }
        for (int m = 1; m <= 6; m++) {
            ParkingCheck.play(g, 0);
            audited(g, "month " + g.getMonth() + " (a spare home)");
            budgeted(g, hm);
            spareSold += hm.closedHomes(4); spareNet += hm.flow(HomeMarket.NET_SPARE);
        }
        check("a cell's spare homes (" + spareHomes + ") sell in the live months, what is left its own, and every month's money is whole (" + spareSold + " sold, " + spareNet + " left)",
                spareHomes > 0 && spareSold > 0 && spareNet > 0);

        /* ---- ...and one sold for less than is owed on it, live: lent a hundred times what it cost, the money in hand ---- */
        Household deep = biggestOwners(g);
        HomeKey deepKey = deep.homePositions().keySet().iterator().next();
        HomePosition owing = deep.homes.get(deepKey).copy();
        double part = .1 * deep.households(), more = 100 * owing.basis, shortSold = 0, ownPaid = 0, stillOwed = 0, bookGap0 = bookGap(g), worstBook = 0, shortOther = 0;
        HomeContracts on = hb.homeContracts();
        owing.lend(on.get(deepKey.insured(), on.open(g.getMonth(), deepKey.insured(), hm.rate(g, deepKey.insured()), AM)), more);
        spareOf(hb, deep, deepKey, owing, part);
        deep.homes.get(deepKey).blend(.9, null, 0);
        bank.lendHomeMortgage(more * part, deepKey.insured());
        deep.savings = deep.savings() + more * part / deep.households();
        for (int m = 1; m <= 6; m++) {
            ParkingCheck.play(g, 0);
            audited(g, "month " + g.getMonth() + " (a spare home sold short)");
            budgeted(g, hm);
            shortSold += hm.closedHomes(4); ownPaid += hm.flow(HomeMarket.SPARE_FROM_SAVINGS); stillOwed += hm.flow(HomeMarket.OWED_ON_SPARE);
            worstBook = Math.max(worstBook, Math.abs(bookGap(g) - bookGap0));
        }
        check("a spare home sold short in the live months (" + shortSold + " sold): its owners pay " + ownPaid + " and owe " + stillOwed + ", and every month's money is whole", shortSold > 0 && ownPaid > 0 && stillOwed > 0);
        check("...and the bank's book is what the households and the sellers owe, as it was (" + worstBook + ")", worstBook <= 1e-6 * bank.getHomeMortgageBook());

        /* ---- the starved owner cell ---- */
        Household owner = biggestWorkingOwners(g);
        check("fixture: a working cell owns homes to starve (" + owner.key() + " owns " + owner.owners() + " of its households)", owner.owners() > 0);
        final String ownerKey = owner.key();
        double households0 = owner.households();
        // the fixture CAUSES the condition: the owners' charges a hundred thousand times what they were (struck again before each month: the market strikes them anew at its end), and no cash
        // (no money is made: the bills are paid to who is owed them, or not paid at all)
        owner.savings = 0;
        // ...and the cell past EI beside it (MA2, REV-MA2's P2, the check-reality rule: on the held world prices it was the biggest owner cell, and
        // starved it was evicted at m47, 94.6 households to none). Jerus's eviction: a household with no wage, no EI and no savings that cannot fund its
        // bills is struck by the settle and moved by Unemployment at the month's demographics, LEAVE_WHEN_BROKE of it out of the city and the rest unhoused.
        Household broke = null;
        for (Household c : hb.cells()) if (c.canBeEvicted()) broke = c;
        check("fixture: the cell past EI owns homes to starve too (" + (broke == null ? "none" : broke.key() + " owns " + broke.owners() + " of its " + broke.households()
                + " households") + ")", broke != null && broke.owners() > 0 && broke.households() > 0);
        final String brokeKey = broke.key();
        double brokeHouseholds0 = broke.households(), struck = 0, struckMost = 0;
        boolean movedExact = true;
        broke.savings = 0;
        double behind0 = 0, defaultedHomes = 0, unpaidMost = 0, unpaidTotal = 0;
        boolean sawArrears = false, exactBills = true, unfundedOk = true, agree = true;
        double defaultHomes = 0;
        double newlyUnhoused = 0, leftWhenBroke = 0;
        boolean evictionSplit = true;
        for (int m = 1; m <= 12; m++) {
            HomeMarket.Snapshot dear = hm.snapshot();
            for (HomeMarket.ClassRow r : dear.classes) { r.tax *= 100_000; r.fee *= 100_000; r.ownerCost *= 100_000; }
            hm.restore(dear);
            PopulationCohorts people = g.getCohorts();
            double peopleBefore = people.total();
            ParkingCheck.play(g, 0);
            String when = "month " + g.getMonth() + " (starved)";
            // A cell is a rebuilt census category, not a persistent household. Count physical people instead.
            // migrate() replaces lastMigration after leave(); the directed departures keep their own receipt.
            double directedDepartures = 0;
            for (AgeBand band : AgeBand.values()) directedDepartures += people.getLeft(band);
            double expectedPeople = peopleBefore + people.getLastBirths() - people.getLastDeaths()
                    + people.getLastMigration() - directedDepartures;
            check(when + ": every person is accounted for by births, deaths and migration (" + people.total() + " against " + expectedPeople + ")",
                    Math.abs(people.total() - expectedPeople) <= 1e-6); // PopulationCheck's absolute conservation tolerance.
            Unemployment unemployment = g.getUnemployment();
            double stayed = unemployment.getNewlyUnhoused(), left = unemployment.getLeftWhenBroke(), evicted = stayed + left;
            newlyUnhoused += stayed; leftWhenBroke += left;
            evictionSplit &= stayed >= 0 && left >= 0
                    && Math.abs(left - evicted * Unemployment.LEAVE_WHEN_BROKE) <= 1e-6
                    && Math.abs(stayed - evicted * (1 - Unemployment.LEAVE_WHEN_BROKE)) <= 1e-6;
            audited(g, when);
            budgeted(g, hm);
            double unpaid = hb.homeBillsUnpaid();
            unpaidTotal += unpaid; unpaidMost = Math.max(unpaidMost, unpaid);
            exactBills &= near(hb.homeBillsBilled(), hb.homeBillsPaid() + unpaid);
            unfundedOk &= hb.getUnfunded() >= 0;
            double behind = 0, owedLoan = 0;
            Household now = hb.cellByKey(ownerKey);
            for (HomePosition p : now.homePositions().values()) { behind += p.behind * now.households(); owedLoan += p.owedLoan * now.households(); }
            sawArrears |= behind > behind0 && owedLoan > 0;
            double standing = 0;
            for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.DEFAULT) standing += c.homes;
            defaultHomes = Math.max(defaultHomes, standing);
            defaultedHomes += hm.closedHomes(3);
            double worst = 0;
            for (HousingInventory.Stock st : inv.stock()) worst = Math.max(worst, Math.abs(inv.owned(st.key(), HH_OWNER) - positionHomes(g, st.key())));
            agree &= worst <= gap0 + 1e-9 * Math.max(1, positionHomes(g, null));
            System.out.printf("      titles off by %.3g%n", worst);
            for (Household c : hb.cells()) agree &= c.owners() <= 1 + 1e-9;
            System.out.printf("   %s: unpaid %.4g of %.4g billed, behind %.5f homes, owed loan %.4g, unfunded line %.4g, shut out %.3f, default cohorts %d, defaults sold %.5f%n",
                    when, unpaid, hb.homeBillsBilled(), behind, owedLoan, hb.getUnfunded(), now.shutOut(),
                    (int) hm.cohorts().stream().filter(c -> c.kind == HomeMarket.Kind.DEFAULT).count(), hm.closedHomes(3));
            behind0 = behind;
            movedExact &= evicted <= hb.getEvicted() + 1e-9 * Math.max(1, hb.getEvicted());      // struck at the settle, moved at the same month's demographics
            double struckNow = hb.cellByKey(brokeKey).evicted();
            struck += struckNow; struckMost = Math.max(struckMost, struckNow);
            System.out.printf("      past EI: %.4f households, struck %.4f, moved %.4f (%.4f left), unhoused %.4f%n", hb.cellByKey(brokeKey).households(), struckNow, evicted,
                    left, unemployment.getUnhoused());
        }
        Household brokeNow = hb.cellByKey(brokeKey);
        check("the cell past EI with no savings could not fund its bills and was struck evicted (" + struck + " households over the 12 months, " + struckMost
                + " the most in a month)", struck > 0);
        check("...and Unemployment moved each month's evicted at its demographics, never more than the settle struck (" + (newlyUnhoused + leftWhenBroke) + " moved)",
                newlyUnhoused + leftWhenBroke > 0 && movedExact);
        check("...so the cell's households went with them (" + brokeHouseholds0 + " then, " + brokeNow.households() + " now)", brokeNow.households() < brokeHouseholds0);
        MoneyAudit.Result last = g.getLastMoneyAudit();
        check("the starved cell's unpaid bills were real (" + unpaidTotal + " over 12 months, most in a month " + unpaidMost + "): arrears, not payments",
                unpaidTotal > 0 && unpaidMost > 100 * MoneyAudit.CENT);
        check("...so the cell fell behind on its homes and owed on its loan", sawArrears);
        check("...every month paid + unpaid was the whole bill, and the unfunded line never went below nothing", exactBills && unfundedOk);
        check("...and its homes defaulted into a DEFAULT cohort, then sold or held (a cohort of " + defaultHomes + " homes stood, " + defaultedHomes + " homes sold)", defaultHomes + defaultedHomes > 1e-6);
        check("...the titles and the positions still agree (to that gap), and no cell owns more than its households", agree);
        check("...the starved cell's remaining households are shut out of credit (" + households0 + " then, " + hb.cellByKey(ownerKey).households()
                + " now, shut out " + hb.cellByKey(ownerKey).shutOut() + ")",
                hb.cellByKey(ownerKey).households() == 0 || hb.cellByKey(ownerKey).shutOut() > 0);
        check("...housing loss actually leaves people unhoused (" + newlyUnhoused + ") and sends people out of the city (" + leftWhenBroke + ")",
                newlyUnhoused > 0 && leftWhenBroke > 0);
        check("...every month's evicted split at Unemployment.LEAVE_WHEN_BROKE between leaving and staying unhoused", evictionSplit);
        check("...and the last month's audit was exact (residual " + last.residual + ")",
                Math.abs(last.residual) <= MoneyAudit.tolerance(Math.abs(last.before) + Math.abs(last.after) + last.inflows + last.outflows));
        check("the budget has what the owners paid, every month of it: the property tax, the closing tax, the premiums and the claims (" + homeRevenue + " in, " + homeClaimed
                + " out, off by " + budgetGap + " at most)", homeRevenue > 0 && budgetGap <= 1e-9 * Math.max(1, homeRevenue));
        check("...with something on each of them (bills " + billsTax + ", forced sales " + forcedTax + ", closings " + closingTax + ", premiums " + homePremiums + ", claims " + homeClaimed + ")",
                billsTax > 0 && forcedTax > 0 && closingTax > 0 && homePremiums > 0 && homeClaimed > 0);
        double bills = PolicyPreview.taxTake(g, g.getEconomyManager().getTaxPolicy()).owners(), sectors = 0;
        for (Sector each : g.getSectors().all()) sectors += g.getEconomyManager().propertyTaxUnder(each, g.getEconomyManager().getTaxPolicy());
        TaxPolicy doubled = g.getEconomyManager().getTaxPolicy().copy();
        doubled.setPropertyTaxRate(doubled.getPropertyTaxRate() * 2);
        check("the preview of the property tax has the owners' homes (" + bills + "), at the policy's own rate", bills > 0
                && near(PolicyPreview.taxTake(g, g.getEconomyManager().getTaxPolicy()).propertyTotal(), sectors + bills) && near(PolicyPreview.taxTake(g, doubled).owners(), 2 * bills));
        check("...and foots: nothing between the budget and the cash but the journal's other lines (" + bridgeGap + "), and nothing between EARNED and the budget (" + earnedGap
                + ")", bridgeGap <= MoneyAudit.CENT && earnedGap <= MoneyAudit.CENT && !homeLineOnBridge);
        NationalAccounts lines = new NationalAccounts(), older = new NationalAccounts();
        lines.setHomeLines(3, 5, 7, 11);
        double[] saved = lines.governmentToSave();
        older.setHomeLines(3, 5, 7, 11);
        older.restoreGovernment(java.util.Arrays.copyOf(saved, 54)); // the length before HO1's four
        NationalAccounts again = new NationalAccounts();
        again.restoreGovernment(saved);
        check("the lines are saved and read back, and an older save's are nothing", again.getHomePropertyTax() == 3 && again.getHomeClosingTax() == 5 && again.getHomePremiums() == 7
                && again.getHomeClaims() == 11 && again.getPropertyTax() == 8 && again.getMortgagePremiums() == 7 && again.getMortgageClaims() == 11
                && older.getHomePropertyTax() + older.getHomeClosingTax() + older.getHomePremiums() + older.getHomeClaims() == 0);
        again.redenominate(.5);
        check("...and are money", again.getHomePropertyTax() == 1.5 && again.getHomeClosingTax() == 2.5 && again.getHomePremiums() == 3.5 && again.getHomeClaims() == 5.5);
        again.reset();
        check("...that a new city has none of", again.getTotalRevenue() == 0 && again.getHomeClaims() == 0);
    }

    /* ================ 27 and 28: the owners in the renters' clearing, and the city that crosses a save ================ */

    static String richCell;
    static double cheapestQuote;

    /**
     * The blocks of Low-Rise Apartments sections 28 and 29 stand at the village's founding beyond its three, so a class has whole homes
     * vacant to sell (MED2, 2026-12-04: on its path the village let every class to within a fraction of a home, Real Estate's vacancies
     * 0.17 in the one freehold class at month 25 and 0.29, 0.25 and 0.43 in the common ones at month 31; with one more block, 28.6 and 17.1).
     */
    static final int VACANT_BLOCKS = 1;

    /** The live village at the start of sections 27 and 28: the quotes lifted so Real Estate lists, one rich working cell, and nobody buying yet. */
    static Game ownerVillage(String label) { return ownerVillage(label, 0); }

    /** ...with `moreBlocks` more blocks of Low-Rise Apartments standing at its founding. */
    static Game ownerVillage(String label, int moreBlocks) {
        Game g = ParkingCheck.city(label);
        // homes standing at once beyond the households, so a home a tenant leaves stays vacant to be let (a full village re-lets it the same month to the unplaced)
        ParkingCheck.build(g, "C08", 3 + moreBlocks, true);
        ParkingCheck.build(g, "C07", 4, true);
        g.getCohorts().migrate(450);
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(false);
        for (int w = 0; w < 2; w++) ParkingCheck.play(g, 0);
        HomeMarket.Snapshot s = hm.snapshot();
        cheapestQuote = Double.MAX_VALUE;
        for (HomeMarket.ClassRow r : s.classes) if (r.quote > 0) { cheapestQuote = Math.min(cheapestQuote, r.quote); r.quote *= 1.3; }
        hm.restore(s);
        Household buyer = null;
        for (Household c : g.getHouseholdBalance().cells()) if (c instanceof WorkingHousehold && c.households() > (buyer == null ? 0 : buyer.households())) buyer = c;
        richCell = buyer.key();
        g.getHouseholdBalance().receiveCash(richCell, buyer.households() * 6 * cheapestQuote);
        return g;
    }

    /** The city saved into its own scratch files (slot 10, never a player's) and loaded into a new game, quietly: a load rebuilds and trades nothing. */
    static Game reloaded(Game g, String why) {
        java.io.PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        Game back;
        boolean saved;
        try {
            saved = g.saveGame(10, why).ok;
            back = new Game(g.getGameFiles());
            back.loadGameSave(10);
            ParkingCheck.hold(back);   // the fixture's own premise (business investment and the auto-builder held) is not in a save: the twin that loads is held as the city that saved is
        } finally { System.setOut(was); }
        check("the city saves (" + why + ") and loads at the month it was saved in", saved && back.getLoadFailure() == null && back.getMonth() == g.getMonth());
        return back;
    }

    /** One month's figures of a cell's rentals and of the city's homes. */
    record Month(double leased, double rent, double occupied, double owners, double ownersHere, double vacant, double unplaced) { }

    static Month figuresOf(Game g, String cell) {
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        double leased = 0, rent = 0, vacant = 0;
        for (HousingChoice.Lease l : market.leases()) if (l.cell().equals(cell) || l.cell().startsWith(cell + "#")) { leased += l.households(); rent += l.bill(); }
        HousingInventory inv = invOf(g);
        for (HousingInventory.Stock st : inv.stock()) vacant += inv.vacant(st.key(), RE_OWNER);
        Household c = g.getHouseholdBalance().cellByKey(cell);
        return new Month(leased, rent, market.occupied(), g.getHouseholdBalance().ownerHouseholds(), c.owners() * c.households(), vacant, g.getFamilies().getStillUnplaced());
    }

    /** The titles' invariants of a month: Real Estate's occupied never past what it owns, the households' homes lived in (to the gap), and nobody in an estate's or a leaver's. Returns the worst breach. */
    static double titleBreach(Game g, double gap) {
        HousingInventory inv = invOf(g);
        double worst = 0;
        for (HousingInventory.Stock st : inv.stock()) {
            Key k = st.key();
            double own = inv.owned(k, RE_OWNER);
            worst = Math.max(worst, inv.occupied(k, RE_OWNER) - own - 1e-9 * Math.max(1, own));
            worst = Math.max(worst, Math.abs(inv.owned(k, HH_OWNER) - inv.occupied(k, HH_OWNER)) - gap - 1e-9 * Math.max(1, inv.owned(k, HH_OWNER)));
            worst = Math.max(worst, inv.occupied(k, HousingInventory.Owner.ESTATE));
            worst = Math.max(worst, inv.occupied(k, HousingInventory.Owner.OUTBOUND));
        }
        return worst;
    }

    static void ownersAndTheClearing() {
        section("27. owners and the renters' clearing: a buyer's rent ends, the titles hold, owners are housed, owners park");
        Game g = ownerVillage("ho1-owners");
        final String cell = richCell;
        double gap0 = 0;
        for (HousingInventory.Stock st : invOf(g).stock()) gap0 = Math.max(gap0, Math.abs(invOf(g).owned(st.key(), HH_OWNER) - invOf(g).occupied(st.key(), HH_OWNER)));
        // Two twins from one saved state: A keeps renting, B's households buy. What they do differently is the closings.
        Game a = ParkingCheck.ownerFree(reloaded(g, "twin A"));
        Game b = reloaded(g, "twin B");
        Month a0 = figuresOf(a, cell), b0 = figuresOf(b, cell);
        check("fixture: the twins start the same (leased " + a0.leased + ", rent " + a0.rent + ", " + a0.owners + " owners) and the rich cell rents", sameBits(a0.leased, b0.leased) && sameBits(a0.rent, b0.rent)
                && sameBits(a0.owners, b0.owners) && a0.leased > 0);
        ParkingCheck.play(a, 0);
        ParkingCheck.play(b, 0);
        Month a1 = figuresOf(a, cell), b1 = figuresOf(b, cell);
        double bought = b1.owners - a1.owners, boughtHere = b1.ownersHere - a1.ownersHere;
        System.out.printf("   twin month: A leased %.4f rent %.4g occupied %.4f vacant %.4f; B leased %.4f rent %.4g occupied %.4f vacant %.4f; bought %.4f (%.4f here)%n",
                a1.leased, a1.rent, a1.occupied, a1.vacant, b1.leased, b1.rent, b1.occupied, b1.vacant, bought, boughtHere);
        check("fixture: the rich cell's households bought homes (" + boughtHere + " of " + bought + " in the city) that the other twin did not", boughtHere > 0 && bought >= boughtHere);
        HousingMarket marketB = b.getSectors().realEstate().housingMarket();
        boolean capped = true;
        for (HousingChoice.Demand d : marketB.demands()) {
            double leased = 0;
            for (HousingChoice.Lease l : marketB.leases()) if (l.cell().equals(d.key())) leased += l.households();
            capped &= leased <= d.count() + 1e-9 * Math.max(1, d.count());
        }
        check("after the clearing no cell's leases exceed its renting households (the demand count, owners out), in any cell", capped);
        check("a buyer's rent ends with the month it bought: the rich cell's leased households fall by what it bought (A " + a1.leased + ", B " + b1.leased + ", bought " + boughtHere + ")",
                a1.leased - b1.leased >= 0.5 * boughtHere);
        check("...and next month's rent bills fall by the buyers' rent (A " + a1.rent + ", B " + b1.rent + ")",
                a1.rent - b1.rent >= 0.5 * boughtHere * (a1.rent / a1.leased));
        check("...and Real Estate's homes leased fall by what the households bought and left (A " + a1.occupied + ", B " + b1.occupied + ", bought " + bought + ")",
                a1.occupied - b1.occupied >= 0.5 * bought);
        // A tenant who buys a vacant home of another class uses up one vacancy and frees the rental it left: the vacant homes of Real Estate are what they were, to the share of the buyers the clearing re-let. Without the leases shrinking they would fall by what was bought.
        boolean vacantOk = true;
        for (HousingInventory.Stock st : invOf(b).stock()) vacantOk &= invOf(b).vacant(st.key(), RE_OWNER) >= -1e-9 && invOf(b).occupied(st.key(), RE_OWNER) <= invOf(b).owned(st.key(), RE_OWNER) + 1e-9;
        check("the homes the tenants left stand vacant and lettable again: Real Estate's vacant doors after the buyers are what they were without them (A " + a1.vacant + ", B " + b1.vacant + ", bought " + bought + "), in every class a vacancy and no overbooking",
                vacantOk && Math.abs(b1.vacant - a1.vacant) <= 0.05 * bought + 1e-6 && b1.vacant > 0);
        // housed
        check("owners count as housed: nobody is unhoused for owning (still unplaced A " + a1.unplaced + ", B " + b1.unplaced + ")", b1.unplaced <= a1.unplaced + 0.1 * bought + 1e-6);
        FamilyModel.Room wide = new FamilyModel.Room(0, 0, 0, 1e9, 1e9, .5, 2);
        double doorsA = a.getSectors().realEstate().housingMarket().roomLeft(a, wide).withADoor, doorsB = marketB.roomLeft(b, wide).withADoor;
        check("the migration gate counts the owners' own doors: the doors the households have of their own are the same in both twins (A " + doorsA + ", B " + doorsB + ")",
                Math.abs(doorsA - doorsB) <= 0.1 * Math.max(1, bought));

        // the owners park: the fixture CAUSES the condition, owners of a home with no bay of its own beside a pool with bays to let (their cars have nowhere but the pool)
        Parking par = b.getSectors().realEstate().parking();
        HousingInventory.Stock noBay = null;
        for (HousingInventory.Stock s : invOf(b).stock())
            if (noBay == null && s.structures() > 0 && invOf(b).vacant(s.key(), RE_OWNER) >= 1 && s.dwelling().privateParking() + s.dwelling().includedParking() == 0
                    && par.pool(s.key().recipe()) != null && par.pool(s.key().recipe()).lettable() > 0) noBay = s;
        check("fixture: a class with no bay of its own whose pool has bays to let, and a vacant home of it", noBay != null);
        double price = classCapital(b, noBay.key());
        giveTitles(b, noBay.key(), 1);
        b.getHouseholdBalance().addHomes(cell, new HomeKey(noBay.key().recipe(), noBay.key().dwelling(), false), totalPosition(1, price, 0, .05, 0, 0, 0, 0), 0);
        ParkingCheck.motorise(b, 1.5);
        ParkingCheck.play(b, 0);
        par = b.getSectors().realEstate().parking();
        double rowHomes = 0, ownerBays = 0, ownerCars = 0;
        boolean carsOk = true, namedOk = true;
        Map<String, Double> cellHomes = new java.util.TreeMap<>(), cellRows = new java.util.TreeMap<>();
        for (Household c : b.getHouseholdBalance().cells()) if (c.owners() * c.households() > 0) cellHomes.put(c.key(), c.owners() * c.households());
        for (Parking.Need n : par.lastNeeds()) {
            if (!n.cell().endsWith(Parking.OWNED)) continue;
            Household c = b.getHouseholdBalance().cellByKey(Parking.owner(n.cell()));
            namedOk &= c != null;
            cellRows.merge(Parking.owner(n.cell()), n.households(), Double::sum);
            rowHomes += n.households();
            ownerBays += n.bays();
            ownerCars += n.cars();
            carsOk &= c != null && near(n.cars(), n.privateUsed() + n.includedUsed() + n.bays()) && near(n.cars(), n.households() * Math.min(1, c.cars()));
        }
        check("owners are demand rows of the bays, one household to a home: their rows hold every home owned (" + rowHomes + " of " + positionHomes(b, null) + ") with their own cars (" + ownerCars + ")",
                namedOk && rowHomes > 0 && near(rowHomes, positionHomes(b, null)) && ownerCars > 0);
        boolean whose = cellRows.keySet().equals(cellHomes.keySet());
        for (Map.Entry<String, Double> e : cellRows.entrySet()) whose &= near(e.getValue(), cellHomes.getOrDefault(e.getKey(), 0.0));
        check("...each cell's rows its own homes (" + cellRows.size() + " cells that own)", whose && cellRows.size() > 1);
        check("...each row's cars are the home's own private and included bays used and the rest asked of the pool", carsOk);
        double ownerBill = 0, ownerLeased = 0;
        boolean billed = true;
        for (Parking.Lease l : par.leases()) {
            if (!l.cell().endsWith(Parking.OWNED)) continue;
            ownerBill += l.bill();
            ownerLeased += l.bays();
            billed &= l.bill() > 0 && par.billFor(Parking.owner(l.cell()), 1) >= l.bill() - 1e-9;
        }
        System.out.printf("   owners' parking: %.4f homes in rows, %.4f cars, %.4f bays asked, %.4f let, billed %.4g%n", rowHomes, ownerCars, ownerBays, ownerLeased, ownerBill);
        check("an owner cohort's bays are let at the ask and billed like a renter's, in its cell's bill (billFor): " + ownerLeased + " bays let for " + ownerBill + " (" + par.leases().size() + " leases)",
                ownerLeased > 0 && ownerBill > 0 && billed);

        // twelve months of the live owners
        boolean titles = true, bills = true;
        double worst = 0;
        for (int m = 1; m <= 12; m++) {
            ParkingCheck.play(b, 0);
            audited(b, "owners, month " + b.getMonth());
            double breach = titleBreach(b, gap0 + 1e-3);
            worst = Math.max(worst, breach);
            titles &= breach <= 1e-6;
            HouseholdBalance hb = b.getHouseholdBalance();
            bills &= near(hb.homeBillsBilled(), hb.homeBillsPaid() + hb.homeBillsUnpaid());
        }
        check("every month over twelve: Real Estate's occupied homes within what it owns, the households' homes lived in, none in an estate's or a leaver's (worst breach " + worst + ")", titles);
        check("...and the owners' bills were paid or unpaid, nothing else", bills);
        check("...and the city holds owners at the end (" + b.getHouseholdBalance().ownerHouseholds() + " households)", b.getHouseholdBalance().ownerHouseholds() > 0);
    }

    static String jsonOf(Object o) { return GSON.toJson(o); }

    static void saveAndLoadLive() {
        section("28. save and load, live: the same city reloaded plays the next month identically");
        Game g = ownerVillage("ho1-live-save", VACANT_BLOCKS);
        marketOf(g).setHouseholdBuying(true);
        for (int m = 0; m < 10; m++) ParkingCheck.play(g, 0);
        HomeMarket hm = marketOf(g);
        // the fixture CAUSES a seller cohort and a common account to save: an estate's home of a common recipe, made from a vacant
        // home the village stood at its founding (VACANT_BLOCKS)
        HousingInventory.Stock common = pickClass(g, true, 1, -1);
        check("fixture: a common class has a vacant home to make an estate's", common != null);
        if (common == null) return;
        double price = classCapital(g, common.key());
        giveTitles(g, common.key(), 1);
        hm.takeIn(g, List.of(new HomeFlow(richCell, new HomeKey(common.key().recipe(), common.key().dwelling(), false), totalPosition(1, price, .5 * price, .05, .5 * price, 0, .2 * price, .1 * price))), HomeMarket.Kind.ESTATE);
        check("fixture: the city has households owning homes and common accounts to save ("+ g.getHouseholdBalance().ownerHouseholds() + " owners, " + hm.cohorts().size() + " cohorts, "
                + hm.accounts().size() + " accounts)", g.getHouseholdBalance().ownerHouseholds() > 0 && !hm.accounts().isEmpty());
        check("the month's captures are consumed: nothing waits in the estate or the outbound capture at the press, so a save cannot fall between",
                g.getHouseholdBalance().takeHomesToEstate().isEmpty() && g.getHouseholdBalance().takeHomesOutbound().isEmpty());
        Game back = reloaded(g, "live owners");
        HomeMarket bm = marketOf(back);
        check("the market's snapshot reloads exactly: classes (quotes, last trades, staleness, listings, struck charges), cohorts, accounts, the month's flows",
                jsonOf(hm.snapshot()).equals(jsonOf(bm.snapshot())) && !hm.snapshot().classes.isEmpty());
        check("...and the cells' positions per household, exactly", jsonOf(g.getHouseholdBalance().homePositionsForSave()).equals(jsonOf(back.getHouseholdBalance().homePositionsForSave()))
                && !g.getHouseholdBalance().homePositionsForSave().isEmpty());
        check("...and the titles", jsonOf(invOf(g).forSave()).equals(jsonOf(invOf(back).forSave())));
        check("...and the bank's home book", sameBits(g.getBank().getHomeMortgageBook(), back.getBank().getHomeMortgageBook()));
        check("...and the rest of the housing: the leases and the bays", jsonOf(g.getSectors().realEstate().housingMarket().forSave()).equals(jsonOf(back.getSectors().realEstate().housingMarket().forSave()))
                && jsonOf(g.getSectors().realEstate().parking().forSave()).equals(jsonOf(back.getSectors().realEstate().parking().forSave())));
        ParkingCheck.play(g, 0);
        ParkingCheck.play(back, 0);
        audited(g, "the live city, next month");
        audited(back, "the reloaded city, next month");
        HouseholdBalance ha = g.getHouseholdBalance(), hb = back.getHouseholdBalance();
        check("the next month the market stands the same in every figure: its quotes, listings and charges", identical(hm.snapshot().classes, bm.snapshot().classes));
        check("...its seller cohorts, accounts and the month's flows", identical(hm.snapshot().cohorts, bm.snapshot().cohorts) && identical(hm.snapshot().accounts, bm.snapshot().accounts)
                && identical(hm.snapshot().flows, bm.snapshot().flows));
        check("...the positions", identical(ha.homePositionsForSave(), hb.homePositionsForSave()));
        check("...the titles", identical(invOf(g).forSave(), invOf(back).forSave()));
        boolean billsSame = sameBits(ha.homeBillsBilled(), hb.homeBillsBilled()) && sameBits(ha.homeBillsPaid(), hb.homeBillsPaid()) && sameBits(ha.homeBillsUnpaid(), hb.homeBillsUnpaid());
        for (Household c : ha.cells()) billsSame &= sameBits(ha.ownerBillOf(c.key()), hb.ownerBillOf(c.key()));
        check("...the owners' bills of the month, cell by cell, the paid and the unpaid (billed " + ha.homeBillsBilled() + ")", billsSame && ha.homeBillsBilled() > 0);
        check("...the first allocation of the bays", identical(g.getSectors().realEstate().parking().forSave(), back.getSectors().realEstate().parking().forSave()));
        check("...the housing market's leases", identical(g.getSectors().realEstate().housingMarket().forSave(), back.getSectors().realEstate().housingMarket().forSave()));
        check("...and the bank's home flows", sameBits(g.getBank().getHomeLent(), back.getBank().getHomeLent()) && sameBits(g.getBank().getHomeRepaid(), back.getBank().getHomeRepaid())
                && sameBits(g.getBank().getHomeInterest(), back.getBank().getHomeInterest()) && sameBits(g.getBank().getHomeWrittenOff(), back.getBank().getHomeWrittenOff()));
        ParkingCheck.play(g, 0);
        ParkingCheck.play(back, 0);
        check("...and the month after that, the next owner bill included", sameBits(ha.homeBillsBilled(), hb.homeBillsBilled()) && identical(hm.snapshot(), bm.snapshot())
                && identical(ha.homePositionsForSave(), hb.homePositionsForSave()));
    }

    /* ================ 29: the market's cost ================ */

    /**
     * The cohort lots each listed class may list (restated in RES5, which keys a row by its ask: HO1's bound was kinds x steps of the
     * asking age): one for each seller kind and ask its rows hold, read after list(), which strikes the rows put up with no quote.
     */
    static Map<Key, Integer> askLots(HomeMarket hm, java.util.Set<Key> listed) {
        Map<Key, java.util.Set<String>> asks = new java.util.LinkedHashMap<>();
        for (HomeMarket.Cohort c : hm.cohorts())
            if (c.homes > 0 && listed.contains(c.key())) asks.computeIfAbsent(c.key(), k -> new java.util.HashSet<>()).add(c.kind + "/" + Double.doubleToLongBits(c.ask));
        Map<Key, Integer> out = new java.util.LinkedHashMap<>();
        for (Map.Entry<Key, java.util.Set<String>> e : asks.entrySet()) out.put(e.getKey(), e.getValue().size());
        return out;
    }

    /**
     * The live village (buyers on) with a market's worth of cohorts the fixture CAUSES: in two classes, two leavers' rows and three cells' rows of
     * every other kind (estates, defaults, spare homes and, since HO2, trades), aged in turn 1, 2, 2 / 4, 5, 8 / 13, 40 (restated in RES5: put up
     * in one month, a kind's rows of a class ask one ask and share a lot whatever their ages, a lot being a seller kind's rows at one ask); rich
     * cells to buy them, and the bank with room.
     */
    static Game costCity(String label) {
        Game g = ownerVillage(label, VACANT_BLOCKS);
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(true);
        for (int m = 0; m < 4; m++) ParkingCheck.play(g, 0);
        HouseholdBalance balance = g.getHouseholdBalance();
        List<Household> sources = new ArrayList<>();
        for (Household c : balance.cells()) if (c instanceof WorkingHousehold && c.households() > 0 && sources.size() < 3) sources.add(c);
        // a class with three vacant titles of Real Estate's, its rows of every kind the loop below puts up (HO2's TRADE among them) a share of them each
        int rows = 0;
        for (HomeMarket.Kind kind : HomeMarket.Kind.values()) rows += kind == HomeMarket.Kind.OUTBOUND ? 2 : sources.size();
        double each = Math.min(.25, 2.9 / rows);
        HousingInventory.Stock sa = pickClass(g, false, 3, -1);
        HousingInventory.Stock sb = sa == null ? null : pickClass(g, true, 3, sa.key().recipe());
        if (sb == null && sa != null) sb = pickClass(g, false, 3, sa.key().recipe());
        int before = hm.cohorts().size();
        if (sa != null && sb != null) for (HousingInventory.Stock s : List.of(sa, sb)) {
            Key key = s.key();
            double price = classCapital(g, key), homes = each, rate = hm.rate(g, true);
            for (HomeMarket.Kind kind : HomeMarket.Kind.values()) {
                for (int i = 0; i < (kind == HomeMarket.Kind.OUTBOUND ? 2 : sources.size()); i++) {
                    boolean insured = kind == HomeMarket.Kind.ESTATE || (kind == HomeMarket.Kind.OUTBOUND && i == 0);
                    giveTitles(g, key, homes);
                    hm.takeIn(g, List.of(new HomeFlow(kind == HomeMarket.Kind.OUTBOUND ? null : sources.get(i).key(), new HomeKey(key.recipe(), key.dwelling(), insured),
                            totalPosition(homes, price, .5 * price, rate, .05 * price, 0, .01 * price, .005 * price))), kind);
                }
            }
        }
        int[] ages = {1, 2, 2, 4, 5, 8, 13, 40};
        HomeMarket.Snapshot sn = hm.snapshot();
        for (int j = before; j < sn.cohorts.size(); j++) sn.cohorts.get(j).age = ages[(j - before) % ages.length];
        // (RES5: a row is keyed by its ask, which the ages set by hand do not move: the rows stay as many as the month made them)
        hm.restore(sn);
        int rich = 0;
        for (Household c : balance.cells()) if ((c instanceof WorkingHousehold || c instanceof RetiredHousehold) && c.households() > 0 && rich++ < 4)
            balance.receiveCash(c.key(), c.households() * 6 * cheapestQuote);
        bankRoom(g, 1e3 * cheapestQuote);
        return g;
    }

    /** Every figure the closings move, as one saved-form tree: the market, the positions, the titles, the cash and the debts. */
    static com.google.gson.JsonElement ledger(Game g) {
        Map<String, Object> m = new java.util.TreeMap<>();
        var re = g.getSectors().realEstate();
        BusinessDebtManager lender = g.getEconomyManager().getBusinessDebtManager();
        Cash c = cashOf(g);
        Bank bank = g.getBank();
        m.put("market", marketOf(g).snapshot());
        m.put("positions", g.getHouseholdBalance().homePositionsForSave());
        m.put("contracts", g.getHouseholdBalance().homeContracts().forSave());
        m.put("titles", invOf(g).forSave());
        m.put("cash", new double[] {c.savings(), c.realEstate(), c.bank(), c.pending(), c.treasury()});
        m.put("bank", new double[] {bank.getHomeLent(), bank.getHomeRepaid(), bank.getHomeInterest(), bank.getHomeWrittenOff(), bank.getInsuranceClaims(), bank.getHomeMortgageBook()});
        m.put("realEstate", new double[] {lender.getPrincipal(re.key()), lender.getMortgagePrincipal(re.key()), re.getOwnedHousingCapacity()});
        com.google.gson.JsonElement tree = com.google.gson.JsonParser.parseString(GSON.toJson(m));
        for (com.google.gson.JsonElement row : tree.getAsJsonObject().getAsJsonArray("positions"))   // a row's loans are saved as one string: read as the figures they are
            row.getAsJsonObject().add("lent", GSON.toJsonTree(GSON.fromJson(row, HomeRow.class).lent));
        // ...a title row holding only dust is no row (LP1): the aggregate moves a title key's asks in one transfer and the one-by-one way each ask
        // in turn, so one way can end a row at 1.7e-21 homes and the other at exactly 0, which the inventory drops; under differs()' own 1e-12 either is none
        tree.getAsJsonObject().getAsJsonArray("titles").asList().removeIf(HomeMarketCheck::dust);
        return tree;
    }

    /** A saved title row (HousingInventory.Holding) whose every quantity is within differs()' 1e-12 of nothing; its recipe is a key, not a quantity. */
    static boolean dust(com.google.gson.JsonElement row) {
        for (String q : new String[] { "owned", "occupied", "listedVacant", "listedOccupied" }) {
            com.google.gson.JsonElement v = row.getAsJsonObject().get(q);
            if (v != null && Math.abs(v.getAsDouble()) > 1e-12) return false;
        }
        return true;
    }

    /** The first place two figure trees differ by more than a rounding (a billionth of the figure, a cent's worth at ten million), or null. */
    static String differs(com.google.gson.JsonElement a, com.google.gson.JsonElement b, String path) {
        if (a.isJsonObject() && b.isJsonObject()) {
            if (!a.getAsJsonObject().keySet().equals(b.getAsJsonObject().keySet())) return path + " has other keys";
            for (String k : a.getAsJsonObject().keySet()) {
                String d = differs(a.getAsJsonObject().get(k), b.getAsJsonObject().get(k), path + "." + k);
                if (d != null) return d;
            }
            return null;
        }
        if (a.isJsonArray() && b.isJsonArray()) {
            if (a.getAsJsonArray().size() != b.getAsJsonArray().size()) return path + " has " + a.getAsJsonArray().size() + " rows against " + b.getAsJsonArray().size();
            for (int i = 0; i < a.getAsJsonArray().size(); i++) {
                String d = differs(a.getAsJsonArray().get(i), b.getAsJsonArray().get(i), path + "[" + i + "]");
                if (d != null) return d;
            }
            return null;
        }
        if (a.isJsonPrimitive() && b.isJsonPrimitive() && a.getAsJsonPrimitive().isNumber() && b.getAsJsonPrimitive().isNumber()) {
            double x = a.getAsDouble(), y = b.getAsDouble();
            return Math.abs(x - y) <= 1e-9 * Math.max(Math.abs(x), Math.abs(y)) + 1e-12 ? null : path + " " + x + " against " + y;
        }
        return a.equals(b) ? null : path + " " + a + " against " + b;
    }

    /** What a month's asks do to the twin that closes them: made to both twins after the asks are struck and before anything closes. */
    interface Tweak { void apply(Game g, List<HomeMarket.Listing> listings, List<HomeMarket.Purchase> asks); }

    static boolean sameAsks(List<HomeMarket.Purchase> a, List<HomeMarket.Purchase> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            HomeMarket.Purchase x = a.get(i), y = b.get(i);
            if (x.listing() != y.listing() || !x.cell().equals(y.cell()) || x.tier() != y.tier() || !sameBits(x.quantity(), y.quantity())) return false;
        }
        return true;
    }

    /**
     * One month's closings both ways on twins of the same saved city: the asks (the same on both) closed in AGGREGATE by closeMonth on one twin
     * and one by one through close() on the other, after `tweak` has been made to both; then every figure compared. Returns the asks closed
     * in aggregate.
     */
    static int agree(String what, Game g0, Tweak tweak) {
        Game a = reloaded(g0, what + ", aggregate"), b = reloaded(g0, what + ", one by one");
        HomeMarket ha = marketOf(a), hb = marketOf(b);
        HomeMarket.MonthContext ma = new HomeMarket.MonthContext(a, ha.infos(a)), mb = new HomeMarket.MonthContext(b, hb.infos(b));
        List<HomeMarket.Listing> la = ha.list(ma), lb = hb.list(mb);
        List<HomeMarket.Purchase> pa = ha.householdBuyers(ma, la), pb = hb.householdBuyers(mb, lb);
        check(what + ": the twins list the same lots (" + la.size() + ") and ask the same (" + pa.size() + " asks)", la.size() == lb.size() && sameAsks(pa, pb) && !pa.isEmpty());
        tweak.apply(a, la, pa);
        tweak.apply(b, lb, pb);
        ha.closeMonth(new HomeMarket.MonthContext(a, ha.infos(a)), la, pa);
        hb.closePurchases(b, lb, hb.infos(b), pb);
        boolean traded = true;
        double value = 0;
        for (Key k : ha.infos(a).keySet()) {
            HomeMarket.ClassRow x = ha.classRow(k), y = hb.classRow(k);
            if (x == null || y == null) { traded &= x == y; continue; }
            traded &= Math.abs(x.monthHomes - y.monthHomes) <= 1e-9 * Math.max(1e-3, x.monthHomes) && Math.abs(x.monthValue - y.monthValue) <= 1e-9 * Math.max(1e-3, x.monthValue);
            value += x.monthValue;
        }
        check(what + ": what each class sold and for how much is the same the two ways (" + value + ")", traded && value > 0);
        String d = differs(ledger(a), ledger(b), "ledger");
        check(what + ": every figure of the two ways agrees to the cent (the market, the positions, the titles, the cash, the bank, Real Estate's debt)" + (d == null ? "" : ": " + d), d == null);
        check(what + ": the aggregate closed " + ha.lastClosed + " of the asks, with " + ha.lastTitleMoves + " title moves, " + ha.lastPositions + " positions and " + ha.lastSettlements + " cohort settlements",
                ha.lastClosed > 0);
        return ha.lastClosed;
    }

    static void marketCost() {
        section("29. the market's cost: cohorts sell in lots, a month's closings are applied in aggregate and agree with closing them one by one");
        // ---- rows meet at their value-weighted ask (restated in RES5, which keys a row by its ask: rows meet only where their asks agree,
        // to the bit, so the meeting moves neither, REV-RES5 3 and its delta look; the mean is what keeps the value either way)
        check("two rows meet at their value-weighted ask, two at one ask keep it to the bit, and a row not yet struck takes the other's",
                HomeMarket.meanAsk(2, 10, 1, 4) == 8 && HomeMarket.meanAsk(3, 0, 1, 5) == 5 && HomeMarket.meanAsk(1, 5, 2, 0) == 5
                && HomeMarket.meanAsk(.3, .1, .7, .1) == .1 && HomeMarket.meanAsk(1e-9, 98.01, 5e5, 98.01) == 98.01);

        // ---- lots: a class lists at most the bound, however many cohorts it has
        Game g0 = costCity("ho1-cost");
        HomeMarket hm0 = marketOf(g0);
        List<HomeMarket.Cohort> cohortRows = hm0.cohorts();
        List<HomeMarket.Listing> ls = hm0.list(g0, hm0.infos(g0));
        Map<Key, Integer> lotsOf = new java.util.LinkedHashMap<>(), reOf = new java.util.LinkedHashMap<>(), cohortsOfClass = new java.util.LinkedHashMap<>();
        for (HomeMarket.Cohort c : cohortRows) cohortsOfClass.merge(c.key(), 1, Integer::sum);
        java.util.Set<HomeMarket.Cohort> seen = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        boolean once = true, kinds = true, priced = true, homesAdd = true, multi = false;
        double lotHomes = 0, cohortHomes = 0;
        for (HomeMarket.Listing l : ls) {
            if (l.cohort == null) { reOf.merge(l.key, 1, Integer::sum); continue; }
            lotsOf.merge(l.key, 1, Integer::sum);
            multi |= l.cohorts.size() > 1;
            double inLot = 0, inLotValue = 0;
            for (HomeMarket.Cohort c : l.cohorts) {
                once &= seen.add(c);
                kinds &= c.kind == l.kind && c.key().equals(l.key) && l.cohort != null;
                priced &= c.ask == l.price;                                   // RES5: a lot is its rows' one ask
                inLot += c.homes;
                inLotValue += c.homes * c.ask;
            }
            priced &= Math.abs(l.price - inLotValue / inLot) <= 1e-9 * l.price;   // ...and so their value-weighted ask
            homesAdd &= Math.abs(l.left - inLot) <= 1e-12 * Math.max(1, inLot);
            lotHomes += l.left;
        }
        for (HomeMarket.Cohort c : cohortRows) cohortHomes += c.homes;
        int mostLots = 0;
        for (int n : lotsOf.values()) mostLots = Math.max(mostLots, n);
        Map<Key, Integer> bound0 = askLots(hm0, hm0.infos(g0).keySet());
        int mostRe = 0;
        for (int n : reOf.values()) mostRe = Math.max(mostRe, n);
        boolean fewer = true;
        int crowded = 0;
        for (Map.Entry<Key, Integer> e : cohortsOfClass.entrySet()) if (e.getValue() >= 6) { crowded++; fewer &= lotsOf.getOrDefault(e.getKey(), 0) < e.getValue(); }
        check("fixture: the city holds " + cohortRows.size() + " cohorts in " + cohortsOfClass.size() + " classes, and some lot is made of several", cohortRows.size() >= 8 && multi);
        check("a class lists one cohort lot for each seller kind and ask its rows hold, no more (the most is " + mostLots + "), and Real Estate's own two at most (" + mostRe + ")",
                !lotsOf.isEmpty() && lotsOf.equals(bound0) && mostRe <= 2);
        check("...fewer lots than cohorts in every class that has six or more (" + crowded + " classes)", crowded >= 1 && fewer);
        check("every cohort is in exactly one lot, of its own kind and class", once && kinds && seen.size() == cohortRows.size());
        check("...a lot asks its rows' one ask, and holds the sum of their homes", priced && homesAdd);
        close("...and the lots sell what the cohorts hold: every home, once", lotHomes, cohortHomes, 1e-9);

        // ---- the search is the same over the lots and over the cohorts they are made of
        List<HomeMarket.Search> searches = hm0.searches(g0);
        List<HomeMarket.Listing> single = new ArrayList<>();
        for (HomeMarket.Listing l : ls) {
            if (l.cohort == null) single.add(l);
            else for (HomeMarket.Cohort c : l.cohorts) single.add(new HomeMarket.Listing(c, l.key, false, c.homes, l.price));
        }
        hm0.mostRequests = 0; hm0.mostSets = 0;
        List<HomeMarket.Purchase> overLots = hm0.search(g0, ls, searches);
        int requestsLots = hm0.mostRequests, setsLots = hm0.mostSets;
        hm0.mostRequests = 0; hm0.mostSets = 0;
        List<HomeMarket.Purchase> overCohorts = hm0.search(g0, single, searches);
        check("fixture: cells search (" + searches.size() + ") and ask for homes (" + overLots.size() + " rows over the lots, " + overCohorts.size() + " over the cohorts)",
                !searches.isEmpty() && !overLots.isEmpty() && overLots.size() <= overCohorts.size());
        check("the requests and the sets of homes they are by are the same over the lots and over the cohorts (" + requestsLots + " requests, " + setsLots + " sets)",
                requestsLots > 0 && requestsLots == hm0.mostRequests && setsLots == hm0.mostSets);
        Map<String, Double> byLots = new java.util.TreeMap<>(), byCohorts = new java.util.TreeMap<>();
        for (HomeMarket.Purchase p : overLots) { HomeMarket.Listing l = ls.get(p.listing()); byLots.merge(p.cell() + "|" + p.tier() + "|" + l.key + "|" + l.kind + "|" + l.occupied, p.quantity(), Double::sum); }
        for (HomeMarket.Purchase p : overCohorts) { HomeMarket.Listing l = single.get(p.listing()); byCohorts.merge(p.cell() + "|" + p.tier() + "|" + l.key + "|" + l.kind + "|" + l.occupied, p.quantity(), Double::sum); }
        boolean sameBuys = byLots.keySet().equals(byCohorts.keySet());
        for (Map.Entry<String, Double> e : byLots.entrySet()) sameBuys &= byCohorts.containsKey(e.getKey()) && Math.abs(e.getValue() - byCohorts.get(e.getKey())) <= 1e-9 * Math.max(1e-9, e.getValue());
        check("...and each cell buys the same of each class, tier and seller kind (" + byLots.size() + " rows)", sameBuys && !byLots.isEmpty());

        // ---- the aggregate closing agrees with the closings one by one
        int plain = agree("the asks as they stand", g0, (g, listings, asks) -> { });
        boolean[] sellsToo = {false};
        int starved = agree("a cell short of savings, so later asks are refused", g0, (g, listings, asks) -> {
            Map<String, Double> need = new java.util.LinkedHashMap<>();
            for (HomeMarket.Purchase p : asks) {
                double gross = listings.get(p.listing()).price * p.quantity();
                need.merge(p.cell(), HomeLoan.DOWN_TIERS[p.tier()] * gross + HomeLoan.CLOSING_TAX * gross, Double::sum);
            }
            String worst = null;
            for (Map.Entry<String, Double> e : need.entrySet()) if (worst == null || e.getValue() > need.get(worst)) worst = e.getKey();
            Household c = g.getHouseholdBalance().cellByKey(worst);
            c.savings = .4 * need.get(worst) / c.households();
            for (HomeMarket.Cohort r : marketOf(g).cohorts()) if (worst.equals(r.cell) && r.kind == HomeMarket.Kind.SPARE && r.homes > .01) sellsToo[0] = true;
        });
        // RES5: the cell is a seller too, its spare home in the month's lots; one by one, its proceeds were paid as each closing posted and funded its
        // later asks, which the aggregate's decisions never count (HomeMarket.MonthContext.cashLeft)
        check("fixture: the cell short of savings has a spare home for sale in the month's lots, so its own proceeds come in as the closings run", sellsToo[0]);
        int shortOfTitles = agree("Real Estate's vacant homes of a class let after the asks: its listings stand on nothing", g0, (g, listings, asks) -> {
            HousingInventory inv = invOf(g);
            HousingInventory.Key key = null;
            for (HomeMarket.Purchase p : asks) { HomeMarket.Listing l = listings.get(p.listing()); if (l.cohort == null && !l.occupied) { key = l.key; break; } }
            check("fixture: some ask is for a vacant home of Real Estate's", key != null);
            if (key != null) fullOccupancy(inv, key);
        });
        check("fixture: the starved cell's refusals closed fewer asks (" + starved + ") than the plain month (" + plain + ")", starved < plain);
        check("...and so did the vacancy that was gone (" + shortOfTitles + ")", shortOfTitles < plain);

        // ---- a live month with buyers on: count and structure, not time
        ParkingCheck.play(g0, 0);
        audited(g0, "the live month with the buyers on");
        int lots = 0;
        Map<Key, Integer> lotsAfter = new java.util.LinkedHashMap<>();
        for (HomeMarket.Listing l : hm0.list(g0, hm0.infos(g0))) if (l.cohort != null) lotsAfter.merge(l.key, 1, Integer::sum);
        for (int n : lotsAfter.values()) lots = Math.max(lots, n);
        Map<Key, Integer> bound1 = askLots(hm0, hm0.infos(g0).keySet());
        check("the month's closings are counted: " + hm0.lastClosed + " asks closed in " + hm0.lastPositions + " positions and " + hm0.lastTitleMoves + " title moves", hm0.lastClosed > 0
                && hm0.lastPositions <= hm0.lastClosed && hm0.lastTitleMoves <= hm0.lastClosed);
        check("each cohort that sold was settled once in the month (" + hm0.lastSettlements + " settlements of " + hm0.lastCohortsSettled + " cohorts)", hm0.lastCohortsSettled > 0 && hm0.lastSettlements == hm0.lastCohortsSettled);
        check("the title moves are at most one per class, seller kind and occupancy, and the positions at most one per cell, class and insurance",
                hm0.lastTitleMoves <= hm0.infos(g0).size() * (HomeMarket.Kind.values().length + 1) * 2
                && hm0.lastPositions <= g0.getHouseholdBalance().cells().size() * hm0.infos(g0).size() * 2);
        check("the search met " + hm0.mostRequests + " requests in at most " + hm0.mostSets + " sets of homes a cell: the cells' own, whatever the lots", hm0.mostRequests > 0 && hm0.mostSets > 0);
        check("a class still lists one cohort lot for each seller kind and ask after the month (the most is " + lots + ")", !lotsAfter.isEmpty() && lotsAfter.equals(bound1));
    }

    /* ================ 30: the quote waits at the lender's value ================ */

    /** One class's quote put (through the saved row, as a load puts it), the rest of the market as it was. */
    static void setQuote(HomeMarket hm, Key k, double quote) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) if (r.key().equals(k)) r.quote = quote;
        hm.restore(s);
    }

    /** One class's year's mean of empty homes put (through the saved row, as a load puts it), the rest of the market as it was. */
    static void setEmpty(HomeMarket hm, Key k, double empty) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) if (r.key().equals(k)) r.empty = empty;
        hm.restore(s);
    }

    /** Every class's quote put at `times` of its V_L (a class whose V_L is nothing is left). */
    static void setQuotes(Game g, HomeMarket hm, double times) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) {
            double v = hm.vL(g, r.key());
            if (v > 0) r.quote = times * v;
        }
        hm.restore(s);
    }

    /** A freehold class standing, of a recipe but `skip`, that Real Estate owns at least a home of (let or not: the lean city has every home let). */
    static HousingInventory.Stock pickOwned(Game g, int skip) {
        HousingInventory inv = invOf(g);
        for (HousingInventory.Stock s : inv.stock())
            if (!commonStock(s) && s.structures() > 0 && s.key().recipe() != skip && inv.owned(s.key(), RE_OWNER) >= 1) return s;
        return null;
    }

    /** The lean city of section 16: wages and utilities at nothing, the policy rate neutral, every standing class let to its last home. */
    static Game leanCity(String label) {
        Game g = homeCity(label, 40);
        lean(g);
        g.getDebtManager().setPolicyRate(g.getDebtManager().neutralRate());
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.structures() > 0) fullOccupancy(invOf(g), s.key());
        return g;
    }

    static void quoteWaits() {
        section("30. the quote waits at the lender's value: a class nobody can afford does not decay to nothing, a class Real Estate does not list still registers funded demand and comes to market when its quote passes what Real Estate would take");
        double eps = HomeMarket.EPS, lag = HomeMarket.QUOTE_LAG, turnover = HomeMarket.SELL_PACE * 1000;   // a month's turnover of a class of a thousand homes

        // ---- pressure(): the funded matches sought less the homes offered, over the most of the two and a month's turnover of the class, within -1 and 1
        close("pressure: ten turnovers sought and nothing offered is full pressure up", HomeMarket.pressure(10 * turnover, 0, 1000), 1, 0);
        close("...ten turnovers offered and nothing sought is full pressure down", HomeMarket.pressure(0, 10 * turnover, 1000), -1, 0);
        close("...a turnover sought and nothing offered, the edge: still full", HomeMarket.pressure(turnover, 0, 1000), 1, 0);
        close("...a turnover offered and nothing sought, the edge: still full", HomeMarket.pressure(0, turnover, 1000), -1, 0);
        close("...as much sought as offered is none", HomeMarket.pressure(7 * turnover, 7 * turnover, 1000), 0, 0);
        close("...three turnovers sought of one offered: two thirds, over the larger", HomeMarket.pressure(3 * turnover, turnover, 1000), 2. / 3, 1e-12);
        close("...a quarter of a turnover sought: a quarter, over the turnover, not over itself", HomeMarket.pressure(turnover / 4, 0, 1000), .25, 1e-12);
        close("...half a turnover offered: a half down, over the turnover, not over itself", HomeMarket.pressure(0, turnover / 2, 1000), -.5, 1e-12);
        close("...nothing sought, nothing offered: none, even in a class of no homes (a denominator of nothing is not a quotient)", HomeMarket.pressure(0, 0, 0), 0, 0);
        close("...a figure past what the denominator holds is cut at 1 (a negative offer)", HomeMarket.pressure(10 * turnover, -5 * turnover, 1000), 1, 0);
        close("...and at -1 (a negative demand)", HomeMarket.pressure(-5 * turnover, 10 * turnover, 1000), -1, 0);

        // ---- leans(): where the quote is pulled
        double vL0 = 10, q0 = 3;
        close("leans: under V_L with no pressure, to V_L", HomeMarket.leans(q0, vL0, 0), vL0, 1e-12);
        close("...at V_L with no pressure, it holds", HomeMarket.leans(vL0, vL0, 0), vL0, 1e-12);
        close("...over V_L with no pressure, it holds", HomeMarket.leans(12, vL0, 0), 12, 1e-12);
        close("...full pressure up under V_L: EPS up from where it is, none of the way to V_L", HomeMarket.leans(q0, vL0, 1), q0 * (1 + eps), 1e-12);
        close("...full pressure down under V_L: EPS down from where it is", HomeMarket.leans(q0, vL0, -1), q0 * (1 - eps), 1e-12);
        close("...half the pressure up under V_L: half the way to V_L, then half of EPS", HomeMarket.leans(q0, vL0, .5), (q0 + (vL0 - q0) * .5) * (1 + eps * .5), 1e-12);
        close("...half the pressure down under V_L", HomeMarket.leans(q0, vL0, -.5), (q0 + (vL0 - q0) * .5) * (1 - eps * .5), 1e-12);
        close("...over V_L the pressure is all there is: up", HomeMarket.leans(12, vL0, 1), 12 * (1 + eps), 1e-12);
        close("...and down", HomeMarket.leans(12, vL0, -.5), 12 * (1 - eps * .5), 1e-12);
        close("...at V_L exactly the quote is not under it: the pressure alone", HomeMarket.leans(vL0, vL0, 1), vL0 * (1 + eps), 1e-12);
        close("...a V_L of nothing holds the quote (there is nothing to wait for)", HomeMarket.leans(5, 0, 0), 5, 0);
        close("...and moves it by the pressure alone", HomeMarket.leans(5, 0, 1), 5 * (1 + eps), 1e-12);
        close("...a quote of nothing comes up to V_L", HomeMarket.leans(0, vL0, 0), vL0, 1e-12);
        close("...continuous at V_L: a hair under it with no pressure is V_L", HomeMarket.leans(vL0 - 1e-9, vL0, 0), vL0, 1e-8);

        // ---- a class nobody can afford: a hundred months, a thousand households looking who cannot pay for any home
        Game g = leanCity("home-market-waits");
        HomeMarket hm = marketOf(g);
        HousingInventory inv = invOf(g);
        hm.strikeCharges(g);
        HousingInventory.Stock pick = pickOwned(g, -1);
        check("fixture: a freehold class of Real Estate's, standing", pick != null);
        if (pick == null) return;
        Key k = pick.key();
        hm.list(g, hm.infos(g));
        double vL = hm.vL(g, k);
        check("fixture: its V_L is a price (" + vL + ")", vL > 0);
        if (!(vL > 0)) return;
        setQuote(hm, k, .4 * vL);
        double start = hm.classRow(k).quote, floor = Math.min(start, vL) * (1 - 1e-9), prev = start;
        boolean never = true, up = true, under = true, unlisted = true;
        double drift = 0;   // (a household with savings of a millionth of a dollar cannot pay for any home)
        for (int m = 1; m <= 100; m++) {
            List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
            drift = Math.max(drift, Math.abs(hm.vL(g, k) - vL));
            if (unlisted && hm.classRow(k).listedVacant + hm.classRow(k).listedOccupied > 0) System.out.printf("      first listed in month %d: quote %.9g, V_L %.9g, listed %.4g vacant %.4g occupied%n", m, hm.classRow(k).quote, vL, hm.classRow(k).listedVacant, hm.classRow(k).listedOccupied);
            unlisted &= hm.classRow(k).listedVacant + hm.classRow(k).listedOccupied == 0;
            hm.search(g, ls, List.of(lone("poor-cell", fixed(1e-6, 1e-6, 0, 0, 1e-6), null, 1000)));
            hm.strikeTrades(g, hm.infos(g));
            double now = hm.classRow(k).quote;
            never &= now >= floor; up &= now >= prev; under &= now <= vL * (1 + 1e-9);
            prev = now;
        }
        System.out.printf("      V_L moved by at most %.3g over the hundred months%n", drift);
        check("fixture: the quote started under V_L (" + start + " of " + vL + ") and Real Estate listed nothing of the class, month after month", start < vL && unlisted);
        check("a hundred months with nobody able to pay: the quote is never under the least of where it began and V_L, less a billionth", never);
        check("...it only rises, and never overshoots V_L", up && under);
        close("...and it has come to V_L, from below, after 100 months (the gap shrinks by 1/QUOTE_LAG a month)", prev, vL, 1e-3);
        check("...the gap left is (1 - 1/QUOTE_LAG)^100 of what it was", Math.abs((vL - prev) - (vL - start) * Math.pow(1 - 1 / lag, 100)) <= 1e-9 * vL);

        // ---- at V_L, and over it with no home to list and nobody asking, it holds
        setQuote(hm, k, vL);
        boolean holdsAt = true;
        for (int m = 1; m <= 12; m++) {
            hm.list(g, hm.infos(g));
            hm.strikeTrades(g, hm.infos(g));
            holdsAt &= hm.classRow(k).quote == vL && hm.classRow(k).listedVacant + hm.classRow(k).listedOccupied == 0;
        }
        check("a quote AT V_L lists nothing, with nobody asking it holds, to the bit, for a year", holdsAt);
        double owned = inv.owned(k, RE_OWNER);
        inv.transfer(k, RE_OWNER, HH_OWNER, owned, owned);
        setQuote(hm, k, 1.5 * vL);
        setEmpty(hm, k, .05);
        boolean holdsOver = true;
        for (int m = 1; m <= 12; m++) {
            hm.list(g, hm.infos(g));
            hm.strikeTrades(g, hm.infos(g));
            holdsOver &= Math.abs(hm.classRow(k).quote - 1.5 * vL) <= 1e-12 * vL;
        }
        check("fixture: Real Estate holds none of the class (" + inv.owned(k, RE_OWNER) + ")", inv.owned(k, RE_OWNER) < 1e-9);
        check("a quote OVER V_L with no home of Real Estate's to list, nothing sought: it holds for a year", holdsOver);
        check("...and where it holds none the year's mean of its empty homes stands as it was, a number (" + hm.classRow(k).empty + ")", hm.classRow(k).empty == .05);

        // ---- a class Real Estate does not list (its quote under V_L) still registers the funded demand for it, and comes to market when the quote passes what Real Estate would take
        Game s = leanCity("home-market-shadow");
        HomeMarket sm = marketOf(s);
        sm.strikeCharges(s);
        HousingInventory.Stock sp = pickOwned(s, -1);
        check("fixture: a freehold class of Real Estate's, standing", sp != null);
        if (sp == null) return;
        Key sk = sp.key();
        sm.list(s, sm.infos(s));
        double sV = sm.vL(s, sk), homes = classHomes(s, sk);
        check("fixture: its V_L is a price and the pressure of a thousand households is full (" + sV + ", " + pressure(1000, 0, homes) + ")", sV > 0 && pressure(1000, 0, homes) == 1);
        if (!(sV > 0)) return;
        setQuote(sm, sk, .8 * sV);
        Buyer rich = fixed(1e12, 1e12, 0, 0, 1e12);
        double qm = sm.classRow(sk).quote, dull = qm + (sV - qm) / lag;
        int comes = -1;
        boolean noPurchase = true, steps = true, listsWhenOver = true;
        for (int m = 1; m <= 40 && comes < 0; m++) {
            HomeMarket.MonthContext c = knowing(s, sm, List.of(sk));
            double before = sm.classRow(sk).quote;
            List<HomeMarket.Listing> ls = sm.list(c);
            boolean listed = sm.classRow(sk).listedVacant + sm.classRow(sk).listedOccupied > 0, over = before > sV;
            listsWhenOver &= listed == over;
            if (over) { comes = m; break; }
            List<HomeMarket.Purchase> ps = sm.search(c, ls, List.of(lone("cell-shadow", rich, null, 1000)));
            noPurchase &= ls.isEmpty() && ps.isEmpty();
            sm.strikeTrades(c);
            steps &= Math.abs(sm.classRow(sk).quote - before * (1 + eps / lag)) <= 1e-9 * before && (m > 1 || sm.classRow(sk).quote > dull);
        }
        double climbing = .8;
        int expected = 0;
        while (climbing <= 1) { climbing *= 1 + eps / lag; expected++; }
        check("a thousand funded households look for a class Real Estate does not list: nothing is listed, nothing is bought (a shadow offers no home)", noPurchase);
        check("...the demand is read: each month the quote steps up by EPS / QUOTE_LAG of the full pressure, more than the lean to V_L alone (" + dull + ") does", steps);
        check("...the class comes to market in the month after its quote passes what Real Estate would take, V_L here (" + expected + " months of demand, listed in month " + comes + "), and not before", comes == expected + 1 && listsWhenOver);

        // ---- in a slump (the home worth less let than it costs, none empty over the year) the unlisted class is weighed at its cost: demand that could pay only less is not heard, and it comes to market over its cost and not over V_L
        HousingMarket sRents = s.getSectors().realEstate().housingMarket();
        double sAsk = classAsk(s, sk), cost = classCapital(s, sk);
        sRents.setAsk(sk, sAsk * .5);
        check("fixture: rents at half, the home is worth less let (" + sm.vL(s, sk) + ") than nine tenths of its cost (" + cost + ")", sm.vL(s, sk) < .9 * cost);
        close("...and what Real Estate would take is its cost", sm.reserve(s, sk), cost, 1e-12);
        setQuote(sm, sk, .9 * cost);
        double lo = 0, hi = 2 * cost;
        for (int b = 0; b < 60; b++) {
            double mid = (lo + hi) / 2;
            if (bought(sm.search(knowing(s, sm, List.of(sk)), List.of(vacantListing(sk, 20, .97 * cost)), List.of(lone("cell-short", fixed(1e12, 1e12, 0, 0, mid), null, 1000)))) > 0) hi = mid; else lo = mid;
        }
        Buyer tight = fixed(1e12, 1e12, 0, 0, hi);
        check("fixture: households whose savings buy at .97 of the cost and not at the cost (" + hi + ")",
                bought(sm.search(knowing(s, sm, List.of(sk)), List.of(vacantListing(sk, 20, .97 * cost)), List.of(lone("cell-short", tight, null, 1000)))) > 0
                        && bought(sm.search(knowing(s, sm, List.of(sk)), List.of(vacantListing(sk, 20, cost)), List.of(lone("cell-short", tight, null, 1000)))) == 0);
        HomeMarket.MonthContext slump = knowing(s, sm, List.of(sk));
        sm.search(slump, sm.list(slump), List.of(lone("cell-short", tight, null, 1000)));
        sm.strikeTrades(slump);
        check("a thousand households that could pay the quote and not the cost: the quote holds, nothing listed (nobody would sell to them)",
                sm.classRow(sk).quote == .9 * cost && sm.classRow(sk).listedVacant + sm.classRow(sk).listedOccupied == 0);
        boolean onlyOver = true, rises = true;
        int listedIn = -1;
        for (int m = 1; m <= 40 && listedIn < 0; m++) {
            HomeMarket.MonthContext c = knowing(s, sm, List.of(sk));
            double before = sm.classRow(sk).quote;
            List<HomeMarket.Listing> ls = sm.list(c);
            boolean listed = sm.classRow(sk).listedVacant + sm.classRow(sk).listedOccupied > 0;
            onlyOver &= listed == before > cost;
            if (listed) { listedIn = m; break; }
            sm.search(c, ls, List.of(lone("cell-shadow", rich, null, 1000)));
            sm.strikeTrades(c);
            rises &= sm.classRow(sk).quote > before;
        }
        check("...and a thousand that could pay the cost move it up, month by month, and the class comes to market once its quote is over its cost and not before (month " + listedIn + ")",
                listedIn > 1 && onlyOver && rises);
        sRents.setAsk(sk, sAsk);

        // ---- a shadow takes no supply and adds no Purchase: one class listed (20 homes), another held and not listed, a thousand funded households
        HousingInventory.Stock other = pickOwned(s, sp.key().recipe());
        check("fixture: a second class of Real Estate's, to hold and not list", other != null);
        if (other == null) return;
        Key ok = other.key();
        double price = classCapital(s, sk);
        List<HomeMarket.Listing> one = List.of(vacantListing(sk, 20, price));
        List<HomeMarket.Purchase> got1 = sm.search(knowing(s, sm, List.of(sk, ok)), one, List.of(lone("cell-shadow", rich, null, 1000)));
        boolean realOnly = true;
        for (HomeMarket.Purchase p : got1) realOnly &= p.listing() == 0;
        close("a listed class and an unlisted one beside it: the households buy exactly what is listed (20), nothing from the shadow", bought(got1), 20, 1e-9);
        check("...every purchase is of a real listing (" + got1.size() + " rows)", realOnly && !got1.isEmpty());

        // ---- MAX_LOTS: a class weighs at most its cheapest lots, and the cap does not lose the cheapest real one
        Game l = leanCity("home-market-lots");
        HomeMarket lm = marketOf(l);
        lm.strikeCharges(l);
        HousingInventory.Stock lp = pickOwned(l, -1);
        check("fixture: a freehold class", lp != null);
        if (lp == null) return;
        Key lk = lp.key();
        int n = HomeMarket.MAX_LOTS + 3;
        double cap = classCapital(l, lk), rate = lm.rate(l, false);
        List<HomeMarket.Listing> lots = new ArrayList<>();
        for (int j = 0; j < n; j++) lots.add(vacantListing(lk, 20, cap * (1 + .05 * (n - 1 - j))));   // the cheapest is the last of the list
        lm.mostRequests = lm.mostSets = lm.mostOffers = lm.mostSuitable = lm.mostPricesTested = 0;
        List<HomeMarket.Purchase> got = lm.search(knowing(l, lm, List.of(lk)), lots, List.of(lone("cell-lots", rich, null, 1000)));
        Map<Integer, Double> byLot = new java.util.TreeMap<>();
        for (HomeMarket.Purchase p : got) byLot.merge(p.listing(), p.quantity(), Double::sum);
        boolean cheapest = true, dear = true;
        for (int j = 0; j < n; j++) {
            double x = byLot.getOrDefault(j, 0.0);
            if (j >= n - HomeMarket.MAX_LOTS) cheapest &= Math.abs(x - 20) <= 1e-9; else dear &= x == 0;
        }
        check("fixture: " + n + " lots of one class at " + n + " prices are " + lm.mostSuitable + " suitable offers", lm.mostSuitable == n);
        check("a class is weighed at its MAX_LOTS cheapest lots (" + lm.mostOffers + " of " + n + ")", lm.mostOffers == HomeMarket.MAX_LOTS);
        check("once MAX_LOTS pass the buyer tests no dearer price (" + lm.mostPricesTested + " of " + n + ")", lm.mostPricesTested == HomeMarket.MAX_LOTS);
        check("...those are the cheapest ones, wherever they stand in the list: each sold out, the dearer ones not touched", cheapest && dear);
        // the households that can afford the cheapest lot only: they buy it, though it stands last in the list
        Offer cheapOffer = offerFor(l, lm, lk, cap, 0);
        double need = HomeLoan.tier(buyer(1, 1, 0, 0, 1), cheapOffer, rate, HomeLoan.DOWN_TIERS[0]).savings();
        Buyer thin = fixed(1e12, 1e12, 0, 0, need * (1 + 1e-6));
        lm.mostPricesTested = 0;
        List<HomeMarket.Purchase> thinGot = lm.search(knowing(l, lm, List.of(lk)), lots, List.of(lone("cell-thin", thin, null, 100)));
        check("the next down payment is beyond the buyer's savings, so no later price needs testing (" + lm.mostPricesTested + " of " + n + ")", lm.mostPricesTested == 2);
        boolean lastOnly = !thinGot.isEmpty();
        for (HomeMarket.Purchase p : thinGot) lastOnly &= p.listing() == n - 1;
        check("...and households whose savings reach only the cheapest lot buy it, the last of " + n + " in the list (" + bought(thinGot) + " homes)", lastOnly && bought(thinGot) > 0);
        // A point mass exactly at the cheapest down payment fails the strict tail test. It is still inside
        // the rounding band, so the next price must get its own test before the search can stop.
        Buyer edge = fixed(1e12, 1e12, 0, 0, need);
        lm.mostPricesTested = 0;
        List<HomeMarket.Purchase> atCut = lm.search(knowing(l, lm, List.of(lk)), lots, List.of(lone("cell-edge", edge, null, 100)));
        check("a refusal at the savings cutoff still tests the next price", atCut.isEmpty() && lm.mostPricesTested == 2);
    }

    /* ================ 31: the books explain the homes' cash ================ */

    /** The first sector whose cash flow statement does not explain its till this month (to the audit's tolerance), or null. */
    static String unexplained(Game g) {
        for (SectorBooks.SectorMonth m : g.getSectorBooks().thisMonth())
            if (!(Math.abs(m.unexplained()) <= MoneyAudit.tolerance(1e-6, m.unexplainedScale()))) return m.sector() + " " + m.unexplained();
        return null;
    }

    static void homesInTheBooks() {
        section("31. Real Estate's cash flow statement explains the homes: what the households paid it and what it paid the sellers who must, over sixty-six months of a city that trades them");
        Game g = ownerVillage("ho1-books");
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(true);
        HouseholdBalance hb = g.getHouseholdBalance();
        String re = Sectors.REAL_ESTATE;
        int months = 66, soldMonths = 0, boughtMonths = 0, badMonths = 0, outWithout = 0, tied = 0, loans = 0, stray = 0;
        double soldTotal = 0, boughtTotal = 0;
        String firstBad = null;
        for (int m = 1; m <= months; m++) {
            if (m <= months / 2) {
                // the households buy from Real Estate: its quotes over V_L, a cell with the savings
                if (m % 6 == 1) { setQuotes(g, hm, 1.3); hb.receiveCash(richCell, hb.cellByKey(richCell).households() * 6 * cheapestQuote); }
            } else {
                // Real Estate buys from the sellers who must: its quotes under V_L, no household with savings to outbid it, a lot of homes a leaver leaves in a class every third month
                setQuotes(g, hm, .8);
                for (Household c : hb.cells()) c.savings = 0;
                HousingInventory.Stock s = m % 3 == 0 ? pickClass(g, false, 1, -1) : null;
                if (s != null) {
                    Key key = s.key();
                    double price = classCapital(g, key);
                    giveTitles(g, key, .25);
                    hm.takeIn(g, List.of(new HomeFlow(null, new HomeKey(key.recipe(), key.dwelling(), true),
                            totalPosition(.25, price, .5 * price, hm.rate(g, true), .05 * price, 0, .01 * price, .005 * price))), HomeMarket.Kind.OUTBOUND);
                }
            }
            ParkingCheck.play(g, 0);
            SectorBooks.SectorMonth now = g.getSectorBooks().get(re);
            for (Household c : hb.cells()) for (Map.Entry<HomeKey, HomePosition> e : c.homePositions().entrySet()) {
                HomePosition q = e.getValue();
                double owed = q.latePrincipal, bears = q.lateRate, due = 0;
                for (HomeContracts.Contract c1 : hb.homeContracts().of(e.getKey().insured())) { owed += q.lentOn(c1.id) * c1.owes; bears += q.lentOn(c1.id) * c1.owes * c1.rate; due += q.lentOn(c1.id) * c1.pays; }
                loans += q.contracts() > 0 ? 1 : 0;
                if (!near(owed, q.balance) || !near(bears, q.rateWeight) || !near(due, q.payment) || q.contracts() > 0 != q.payment > 0) stray++;
            }
            double sold = hm.homesSoldCash(), bought = hm.homesBoughtCash();
            soldMonths += sold > 0 ? 1 : 0; boughtMonths += bought > 0 ? 1 : 0;
            soldTotal += sold; boughtTotal += bought;
            String bad = unexplained(g);
            if (bad != null) { badMonths++; if (firstBad == null) firstBad = "month " + g.getMonth() + ": " + bad; }
            tied += Math.abs(now.homesSold() - sold) <= 1e-9 * Math.max(1, sold) && Math.abs(now.homesBought() - bought) <= 1e-9 * Math.max(1, bought) ? 1 : 0;
            // without the two lines the same month is out of the books' reach
            double without = now.unexplained() - (now.homesSold() - now.homesBought());
            if ((sold > 0 || bought > 0) && !(Math.abs(without) <= MoneyAudit.tolerance(1e-6, now.unexplainedScale()))) outWithout++;
        }
        System.out.printf("   %d months: homes sold to households in %d of them (%.6g), bought from the sellers who must in %d (%.6g)%n", months, soldMonths, soldTotal, boughtMonths, boughtTotal);
        check("fixture: the households bought from Real Estate in at least three of the months and Real Estate bought from the sellers who must in at least one", soldMonths >= 3 && boughtMonths >= 1);
        check("every loan a closing made is on its month's contract: what each position owes and pays is the sum of its contracts', and a home that owes nothing is on none (" + loans + " positions over the months, " + stray + " astray)", loans > 0 && stray == 0);
        check("every sector's cash flow statement explained its till in every month (the first that did not: " + firstBad + ")", badMonths == 0);
        check("...the books carry the month's homes sold and bought as the market struck them (" + tied + " of " + months + ")", tied == months);
        check("...and without those two lines the months that traded are out of the books' reach (" + outWithout + " of " + (soldMonths + boughtMonths) + " sales and purchases)", outWithout > 0);
        SectorBooks.SectorMonth last = g.getSectorBooks().get(re);
        SectorStatements.Table cash = SectorStatements.cashFlow(last, g.getSectorBooks().previous(re));
        check("the statement's two lines are the books' (homes sold " + cash.now(SectorStatements.HOMES_SOLD) + ", homes bought " + cash.now(SectorStatements.HOMES_BOUGHT) + ")",
                cash.now(SectorStatements.HOMES_SOLD) == last.homesSold() && cash.now(SectorStatements.HOMES_BOUGHT) == -last.homesBought());
        check("...and the sections and the cash at the start are the cash at the end, with nothing not accounted for",
                Math.abs(cash.now(SectorStatements.FROM_OPERATING) + cash.now(SectorStatements.FROM_INVESTING) + cash.now(SectorStatements.FROM_FINANCING)
                        + last.openingCash() - last.cash()) <= MoneyAudit.tolerance(1e-6, last.unexplainedScale()) && !cash.row(SectorStatements.UNEXPLAINED).shown());
    }

    /* ================ 32: a home waiting for a buyer still owes its loan, and a bill paid on for an owner pays no sales tax twice ================ */

    static void loansWaitingForABuyer() {
        section("32. a home waiting for a buyer still owes its loan, and the bank's book carries it: forty-eight months of sellers no one pays, and no month of its equity unexplained; the bills Real Estate paid for the owners pay no sales tax again");
        Game g = ownerVillage("ho1-waiting");
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(true);
        HouseholdBalance hb = g.getHouseholdBalance();
        Bank bank = g.getBank();
        EconomyManager em = g.getEconomyManager();
        String re = Sectors.REAL_ESTATE;
        int months = 48, waiting = 0, unexplained = 0, bookOff = 0, without = 0, recovered = 0, passedOn = 0, taxedOff = 0;
        double most = 0, off = 0;
        for (int m = 1; m <= months; m++) {
            if (m <= 18) {
                // the households buy from Real Estate, at its quotes
                if (m % 6 == 1) { setQuotes(g, hm, 1.3); hb.receiveCash(richCell, hb.cellByKey(richCell).households() * 6 * cheapestQuote); }
            } else {
                // what an estate, a leaver and a default leave is listed at three times what a lender values it at: it waits
                setQuotes(g, hm, 3);
                for (Household c : hb.cells()) for (Household.HomePosition p : c.homePositions().values()) p.behind = p.homes * .9;
            }
            ParkingCheck.play(g, 0);
            double loans = hm.cohortLoans(true) + hm.cohortLoans(false), positions = hb.homeMortgageBalance(true) + hb.homeMortgageBalance(false);
            most = Math.max(most, loans);
            if (loans > MoneyAudit.CENT) waiting++;
            if (!(Math.abs(bank.getHomeMortgageBook() - (positions + loans)) <= 1e-6 * Math.max(1, positions + loans))) { bookOff++; off = Math.max(off, Math.abs(bank.getHomeMortgageBook() - (positions + loans))); }
            if (!bank.equitySplitAddsUp()) unexplained++;
            if (loans > MoneyAudit.CENT && Math.abs(bank.equitySplitResidual() + loans) > MoneyAudit.tolerance(1e-9, bank.equitySplitSize())) without++;
            Sector.Statement st = g.getSectors().realEstate().statement();
            double upkeep = st.otherParts.getOrDefault(Sector.UPKEEP_SOLD, 0.0), other = st.otherRevenue;
            recovered += upkeep > MoneyAudit.CENT ? 1 : 0;
            // ...what it lets and sells besides is taxed as it was, and what its own people did for the owners with it; what it paid on for them is not.
            // HL2 (REV-HL2): the rent no savings paid comes off its other revenue as a credit note (Game.routeUnpaid()), and since the rent was never
            // taxed, the note takes no tax back: the base has it put back (Statement.unpaidExempt), as a real landlord's exempt rent written off.
            if (!(Math.abs(em.getSalesTaxLedger().getTaxableSales(re) - Math.max(0, other + st.unpaidExempt - st.upkeepAsAgent)) <= 1e-9 * Math.max(1, Math.abs(other)))
                    || st.upkeepAsAgent > upkeep * (1 + 1e-12)) taxedOff++;
            passedOn += st.upkeepAsAgent > MoneyAudit.CENT ? 1 : 0;
        }
        check("fixture: the households' homes waited for a buyer with a loan owed on them in at least three months (" + waiting + " of " + months + ", at most " + most + ")", waiting >= 3);
        check("the bank's home book is the owners' loans and the loans on homes waiting, every month (off in " + bookOff + ", at most " + off + ")", bookOff == 0);
        check("...and its equity is its paid-in, retained and preferred parts in every month: no loan left it when a family died or left, and none came back unexplained (" + unexplained + ")", unexplained == 0);
        check("...a book without the homes waiting would leave those months out by the loans on them (" + without + " of " + waiting + ")", without == waiting);
        check("fixture: the owners reimbursed Real Estate's costs in at least a year of months (" + recovered + ")", recovered >= 12);
        check("...bills it had paid for them, in as many (" + passedOn + ")", passedOn >= 12);
        check("...and no sales tax is charged on the bills it paid for them, and it is on its own service and on what it lets and sells besides (off in " + taxedOff + ")", taxedOff == 0);
    }

    /* ================ 33: a home a family owns is not the landlords' to sell to the city, and no demolition takes it ================ */

    static void notTheLandlordsToSell() {
        section("33. a home a family owns is not the landlords' to sell to the city: a buy-out reaches the structures Real Estate still holds whole, is refused with its words past them, and no family's title goes with a building");
        Game g = ownerVillage("ho1-buyout");
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(true);
        HouseholdBalance hb = g.getHouseholdBalance();
        BuildingManager bm = g.getBuildingManager();
        HousingInventory inv = bm.getHousingInventory();
        BuildingsTemplate t = null;
        for (int m = 1; m <= 24 && t == null; m++) {
            if (m % 6 == 1) { setQuotes(g, hm, 1.3); hb.receiveCash(richCell, hb.cellByKey(richCell).households() * 6 * cheapestQuote); }
            ParkingCheck.play(g, 0);
            for (BuildingsTemplate each : bm.getTemplates())
                if (each.getHousingRecipe() != null && bm.removable(each) >= 1 && bm.removable(each) < bm.getQuantity(each.getId())) t = each;
        }
        check("fixture: families own homes in a kind of building whose other structures are the landlords' whole (" + (t == null ? "none" : t.getName()) + ")", t != null);
        if (t == null) return;
        hm.setHouseholdBuying(false);
        long standing = bm.getQuantity(t.getId()), may = bm.removable(t);
        double least = Double.POSITIVE_INFINITY;
        for (HousingRecipe.Dwelling d : t.getHousingRecipe().mix())
            least = Math.min(least, inv.owned(new Key(t.getId(), d.id()), HousingInventory.Owner.REAL_ESTATE) / d.count());
        check("fixture: pulling down every one that stands would take a family's home (" + standing + " " + t.getName() + ", " + may + " the landlords' whole)",
                !inv.mayRemove(bm.getStack(t), standing) && may >= 1 && may < standing);
        check("what may go is what Real Estate's titles still make whole, and one more would not be (" + least + ")",
                may == (long) Math.floor(least) && inv.mayRemove(bm.getStack(t), may) && !inv.mayRemove(bm.getStack(t), may + 1));
        check("...a building with no homes in it may all go: nobody's title stands in the way", bm.getTemplates().stream()
                .filter(b -> b != null && b.getHousingRecipe() == null && bm.getQuantity(b.getId()) > 0).allMatch(b -> bm.removable(b) == bm.getQuantity(b.getId())));
        check("...and it is what the city may buy out", g.demolishable(t) == may);
        g.setCashForTest(1e12);
        double cash = g.getCash(), landlords = g.getSectors().realEstate().getCash();
        boolean more = g.buyOutAndDemolish(t, may + 1);
        check("a buy-out of one more is refused, in its words, and nothing is paid (" + g.getLastHandRefusal() + ")",
                !more && Game.HOMES_FAMILIES_OWN.equals(g.getLastHandRefusal()) && g.getCash() == cash && g.getSectors().realEstate().getCash() == landlords
                        && bm.getControl().closingOf(t.getId()) == 0);
        boolean past = g.buyOutAndDemolish(t, standing + 1);
        check("...and more than stand is refused as it was: not that many standing", !past && "not that many standing".equals(g.getLastHandRefusal()) && g.getCash() == cash);
        check("...and the city buys out every one that is the landlords' (" + may + "), and Real Estate is paid for them", g.buyOutAndDemolish(t, may)
                && g.getSectors().realEstate().getCash() > landlords && g.getCash() < cash);
        boolean again = g.buyOutAndDemolish(t, 1);
        check("...and no second order in the month reaches a family's home: none is left to order", g.demolishable(t) == 0 && !again
                && Game.HOMES_FAMILIES_OWN.equals(g.getLastHandRefusal()));
        double theirs = conveyed(inv, t);
        g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 0);      // nothing spare: Real Estate buys no family's home back in the month
        ParkingCheck.play(g, 0);
        check("the month starts and the buildings close: " + may + " of " + standing + " gone", bm.getQuantity(t.getId()) == standing - may);
        // ...but for the market's own business: what a row had left too little of to sell (DUST), bought by Real Estate in the same month
        double swept = hm.flow(HomeMarket.BOUGHT_HOMES);
        check("...and every home the families and their estates hold still stands, the titles as they were (" + theirs + ") but what the market bought of every class (" + swept + ")",
                theirs > 0 && swept <= 1e-7 && conveyed(inv, t) <= theirs * (1 + 1e-9) && conveyed(inv, t) + swept >= theirs * (1 - 1e-9) && bm.removable(t) == 0 && g.demolishable(t) == 0);
        audited(g, "the month the city's buy-out closed");
    }

    /* ================================================================ 34 == */

    static void aMonthOnce() {
        section("34. a home newly in default was billed its month, and its sale claims it once; an opening cohort accrues a month, an owner gone before the bills in its cohort");
        Game g = homeCity("ho1-month-once", 40);
        lean(g);
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        hm.setHouseholdBuying(false);
        HouseholdBalance hb = g.getHouseholdBalance();
        g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 0);      // nothing spare: no cohort is bought in these months
        HousingInventory.Stock s = pickClass(g, false, 40, -1);
        check("fixture: a freehold class stands", s != null);
        if (s == null) return;
        Key key = s.key();
        double price = classCapital(g, key), rate = .06;
        Household owner = workingCell(g, 0, 1000, price), gone = workingCell(g, 1, 1000, price);
        giveTitles(g, key, 30);
        hm.strikeCharges(g);
        HomeKey k = new HomeKey(key.recipe(), key.dwelling(), false);
        // an opening default of three homes, and nine homes behind in the cell of which a ninth default in the month (its bills are paid or owed already)
        hm.takeIn(g, List.of(new HomeFlow(gone.key(), k, totalPosition(3, price, .8 * price, rate, 1000, 200, 500, 300))), HomeMarket.Kind.DEFAULT);
        HomePosition per = heldPosition(g, false, 10, price, .8 * price, rate, 900, 450, 360, 270).scaled(1.0 / 1000);
        per.behind = 9.0 / 1000;
        owner.homes.put(k, per);
        // ...and an owner who left the city before the settlement: the captures followThePeople makes
        HomePosition left = totalPosition(2, price, .8 * price, rate, 40, 20, 10, 5);
        hb.captureOutboundHomes(k, left, 1);
        HomeMarket.Charge ch = hm.charge(key);
        check("fixture: the class charges a tax and an owner's cost (" + ch.tax() + ", " + ch.ownerCost() + ")", ch.tax() > 0 && ch.ownerCost() > 0);
        HomeMarket.Cohort o0 = cohortOf(hm, HomeMarket.Kind.DEFAULT, gone.key(), key);
        double g0 = HomeMarket.DEFAULT_RATE, behind = 9;
        hm.month(g);
        HomeMarket.Cohort o1 = cohortOf(hm, HomeMarket.Kind.DEFAULT, gone.key(), key), d1 = cohortOf(hm, HomeMarket.Kind.DEFAULT, owner.key(), key),
                l1 = cohortOf(hm, HomeMarket.Kind.OUTBOUND, null, key);
        check("the opening cohort, the new default's and the leaver's are three rows", o1 != null && d1 != null && l1 != null && hm.cohorts().size() == 3);
        if (o1 == null || d1 == null || l1 == null) return;
        close("the new default: a ninth of the homes behind", d1.homes, g0 * behind, 1e-12);
        check("...claims the arrears it brought and not a cent of the month it was billed (interest " + d1.owedLoan + ", fees " + d1.owedFee + ", tax " + d1.owedTax + ", costs " + d1.owedCost + ")",
                near(d1.owedLoan, g0 * 900) && near(d1.owedFee, g0 * 450) && near(d1.owedTax, g0 * 360) && near(d1.owedCost, g0 * 270));
        close("the opening cohort: exactly a month's interest more", o1.owedLoan - o0.owedLoan, o0.rateWeight / 12, 1e-9);
        close("...a month's tax and costs on its homes", o1.owedTax - o0.owedTax + o1.owedCost - o0.owedCost, (ch.tax() + ch.ownerCost()) * o0.homes, 1e-9);
        close("the leaver's homes, whose owner nobody billed this month: a month's interest, in the cohort", l1.owedLoan - 40, left.rateWeight / 12, 1e-9);
        close("...and a month's tax and costs", l1.owedTax - 10 + l1.owedCost - 5, (ch.tax() + ch.ownerCost()) * 2, 1e-9);
        HomeMarket.Charge next = hm.charge(key);
        owner.homes.clear();
        hm.month(g);
        HomeMarket.Cohort o2 = cohortOf(hm, HomeMarket.Kind.DEFAULT, gone.key(), key), d2 = cohortOf(hm, HomeMarket.Kind.DEFAULT, owner.key(), key);
        close("the month after, the default is an opening cohort: one month of its own more", d2.owedLoan - d1.owedLoan, d1.rateWeight / 12, 1e-9);
        close("...its tax and costs too", d2.owedTax - d1.owedTax + d2.owedCost - d1.owedCost, (next.tax() + next.ownerCost()) * d1.homes, 1e-9);
        close("...and the older one's, one month a month", o2.owedLoan - o0.owedLoan, 2 * o0.rateWeight / 12, 1e-9);
    }

    /* ================================================================ 35 == */

    /** A bank whose funding room is `wanted`, its book all insured home loans (which weigh nothing) and nine tenths of it capital: nothing but the funding is near. */
    static void fundedTo(Bank b, double wanted) {
        double book = 1000 * wanted;
        strike(b, 0, 0, book, 0, 0);
        b.setCash(0);
        b.setForeignDeposits(.1 * b.getBook());
        double reserve = b.depositsGathered() > 0 ? b.reserveRequired() / b.depositsGathered() : 0;
        double savings = (b.getBook() + wanted) / (Bank.LEVERAGE * (1 - reserve)) - b.getForeignDeposits();
        strike(b, 0, 0, book, 0, savings);
    }

    static void oneRoom() {
        section("35. the bank's room for home loans is one for both kinds: rationed together, and consumed as they close");
        // ---- the bank's own arithmetic
        Bank f = new Bank();
        fundedTo(f, 1000);
        Bank.HomeRoom r = f.homeRoom();
        check("fixture: the funding is what binds, a thousand for either kind (" + r + ")", near(r.left(true, 0, 0), 1000) && near(r.left(false, 0, 0), 1000));
        close("six hundred insured leaves four hundred uninsured", r.left(false, 600, 0), 400, 1e-6);
        close("...and six hundred uninsured four hundred insured", r.left(true, 0, 600), 400, 1e-6);
        check("...a loan of either past that is refused, one at it is not", r.refuses(false, 401, 600, 0) && !r.refuses(false, r.left(false, 600, 0), 600, 0)
                && r.refuses(true, 401, 0, 600) && !r.refuses(true, r.left(true, 0, 600), 0, 600));
        f.lendHomeMortgage(600, true);
        check("...and the bank that lent it, its book not struck again, reads the same", near(f.homeLendingRoom(false), 400) && near(f.homeLendingRoom(true), 400)
                && f.getHomeLentUnbooked(true) == 600 && f.getHomeLentUnbooked(false) == 0);
        f.setHomeMortgageBook(f.getInsuredHomeMortgageBook(), f.getHomeMortgageBook() - f.getInsuredHomeMortgageBook());
        check("...until the book is struck with it", f.getHomeLentUnbooked(true) == 0);
        Bank band = midBank();
        Bank.HomeRoom br = band.homeRoom();
        check("where the capital binds the uninsured, an insured loan, which ties up none, takes nothing from its room",
                br.left(false, 0, 0) < br.left(true, 0, 0) && br.exposure() > br.growth() && br.left(false, .9 * (br.exposure() - br.growth()), 0) == br.left(false, 0, 0));
        close("...and an uninsured one takes its whole", br.left(false, 0, .25 * br.left(false, 0, 0)), .75 * br.left(false, 0, 0), 1e-12);
        Bank levProbe = homeBank(0, 0, BANK_INSURED + BANK_UNINSURED, 0, 0, BANK_SAVINGS);
        double levRatio = levProbe.leverageMinimum() + .5 * (levProbe.leverageTarget() - levProbe.leverageMinimum());
        Bank lev = homeBank(0, 0, BANK_INSURED + BANK_UNINSURED, 0, levRatio * (BANK_INSURED + BANK_UNINSURED), BANK_SAVINGS);
        Bank.HomeRoom lr = lev.homeRoom();
        check("fixture: a bank whose leverage requirement binds", lev.leverageBinds() && lr.leverage() > 0 && lr.leverage() < lr.funding());
        close("the leverage room is one too: a loan of either kind leaves the other the rest", lr.left(true, 0, .4 * lr.shared()), .6 * lr.shared(), 1e-9);
        check("...uninsured as insured", lr.left(false, .4 * lr.shared(), 0) <= .6 * lr.shared() * (1 + 1e-9));

        // ---- a month's closings
        Pair one = pair("ho1-room-one"), batch = pair("ho1-room-batch"), bare = pair("ho1-room-bare");
        check("fixture: two cells ask for the same listing, at the 5% tier (insured) and the 20% tier (not)", one != null && one.ps().size() == 2);
        if (one == null || one.ps().size() != 2) return;
        double p = one.price();
        double needI = 0, needU = 0;
        for (HomeMarket.Purchase x : one.ps()) {
            double down = HomeLoan.DOWN_TIERS[x.tier()], l = p * x.quantity() * (1 - down) * (1 + HomeLoan.premiumRate(down, AM));
            if (HomeLoan.insured(down)) needI += l; else needU += l;
        }
        double room = .6 * (needI + needU);
        check("fixture: either kind's loans fit the room alone, the two together do not (" + needI + " and " + needU + " against " + room + ")",
                needI < room && needU < room && needI + needU > room * 1.2);
        double[] got = closeAsks(one, g -> fundedTo(g.getBank(), room));
        close("fixture: the bank's room for either kind is it", Math.min(got[3], got[4]), room, 1e-6);
        double lent = one.g().getBank().getHomeLent();
        close("what it lent on the month's homes is its room, and no more", lent, room, 1e-6);
        check("...each cell's asks cut alike (" + got[0] + " and " + got[1] + " of five)", near(got[0] / 5, got[1] / 5) && near(got[0] / 5, .6) && near(got[2], got[0] + got[1]));
        check("...and the bank's room is spent", one.g().getBank().homeLendingRoom(true) <= 1e-6 * room && one.g().getBank().homeLendingRoom(false) <= 1e-6 * room);
        Game b = batch.g();
        b.getEconomyManager().setSectorCash(b.getSectors().realEstate().key(), 1e10);
        fundedTo(b.getBank(), room);
        HomeMarket.MonthContext m = new HomeMarket.MonthContext(b, batch.hm().infos(b));
        batch.hm().closeMonth(m, new ArrayList<>(List.of(batch.l())), batch.ps());
        close("the month's closing in aggregate lends the same to the cent", b.getBank().getHomeLent(), lent, 1e-9);
        // ...asks that were never rationed: the room is consumed as each is accepted, so the second is refused whole
        Game n = bare.g();
        n.getEconomyManager().setSectorCash(n.getSectors().realEstate().key(), 1e10);
        fundedTo(n.getBank(), room);
        HomeMarket.MonthContext bm = new HomeMarket.MonthContext(n, bare.hm().infos(n));
        double[] asked = new double[bare.ps().size()];
        for (int k = 0; k < asked.length; k++) asked[k] = bare.ps().get(k).quantity();
        double[] done = bare.hm().closeBatch(bm, new ArrayList<>(List.of(bare.l())), bare.ps(), asked);
        check("asks past the room, unrationed: the first closes whole and the second, past what it left, not at all (" + done[0] + ", " + done[1] + ")", done[0] == asked[0] && done[1] == 0);
        check("...and the bank lent no more than its room (" + n.getBank().getHomeLent() + " of " + room + ")", n.getBank().getHomeLent() <= room * (1 + 1e-6) && n.getBank().getHomeLent() > 0);
        HomeMarket.Closed later = bare.hm().close(n, bare.l(), asked[1], bare.ps().get(1).cell(), bare.ps().get(1).tier());
        check("...nor does a closing on its own, the book not struck again, find the room a second time", later.homes() == 0);
    }

    /* ================================================================ 36 == */

    /** Sets a pool's saved figures. */
    static void poolState(Game g, int recipe, java.util.function.Consumer<Parking.PoolState> set) {
        Parking par = g.getSectors().realEstate().parking();
        Parking.State st = par.forSave();
        for (Parking.PoolState p : st.pools) if (p.recipe == recipe) set.accept(p);
        par.restore(st);
    }

    /** A common class with homes to sell and a parking facility that costs something to run. */
    static HousingInventory.Stock pickFacility(Game g, double homes) {
        for (HousingInventory.Stock s : invOf(g).stock()) {
            Parking.Pool pool = g.getSectors().realEstate().parking().pool(s.key().recipe());
            if (commonStock(s) && s.structures() > 0 && phiOf(g, s) > 0 && pool != null && pool.structures() > 0 && pool.commonCarry() > 0
                    && invOf(g).vacant(s.key(), RE_OWNER) >= homes) return s;
        }
        return null;
    }

    static void theFacilitysOwners() {
        section("36. the facility's owners pay for it: the fees are the shared budget and the management less the bays' receipts, and no deficit gathers that nobody is billed for");
        Game g = homeCity("ho1-facility", 40);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        Parking par = re.parking();
        HousingInventory.Stock s = pickFacility(g, 10);
        check("fixture: a common recipe with a facility stands with homes to sell", s != null);
        if (s == null) return;
        Key key = s.key();
        int r = key.recipe();
        double n = s.structures(), w = weightOf(s), price = classCapital(g, key), homes = 5, W = homes * w;
        EconomyManager.CarryParts p = em.housingCarryParts(g.getBuildingManager().getTemplate(r));
        // PW8: no power in the facility's carry: the households pay the building's whole draw by their dwellings' weights, the garage's with it
        double budget = budgetOf(g, s), facility = phiOf(g, s) * (p.repairs() + serviceOf(g, p) + p.water());
        Household cell = workingCell(g, 0, 1_000_000, 50 * price);
        bankRoom(g, price * 1000);
        em.setSectorCash(re.key(), 1e10);
        close("the facility's carry its owners are billed on is its share of the repairs, the service and the water, no property tax and no power (PW8: the households pay the garage's power with their homes')", par.pool(r).commonCarry(), n * facility, 1e-9);
        // ---- underwriting: the first buyer of the recipe is quoted the fee the facility makes
        seedReceipts(g, r, 0);
        hm.strikeCharges(g);
        double quoted = hm.classRow(key).fee;
        close("with no bay let, the fee a first buyer is underwritten at is its weight of the budget and the whole facility (" + facility + " a structure)", quoted, w * (budget + facility), 1e-9);
        HomeLoan.Buyer b = new HomeLoan.Buyer(price * .01, price * .008, price * .001, 0, price, 1, HomeLoan.INCOME_SIGMA);
        HomeLoan.Tier with = HomeLoan.tier(b, new HomeLoan.Offer(price, new HomeLoan.Carry(0, quoted, 0, 0, 0)), .05, .05);
        HomeLoan.Tier less = HomeLoan.tier(b, new HomeLoan.Offer(price, new HomeLoan.Carry(0, w * budget, 0, 0, 0)), .05, .05);
        check("...so the income it must have is higher than the building's budget alone would ask, by the credit's half and the cash's whole of it", with.gdsIncome() > less.gdsIncome() && with.cashIncome() > less.cashIncome());

        HomeMarket.Listing l = new HomeMarket.Listing(null, key, false, inv.vacant(key, RE_OWNER), price);
        check("five homes are sold", hm.close(g, l, homes, cell.key(), 0).homes() == homes);
        poolState(g, r, x -> x.billedShare = hm.commonShare(g, r));           // the next clearing's
        hm.strikeCharges(g);
        double fee = hm.classRow(key).fee, bill = homes * fee;
        close("the five owners are billed their weights of both", bill, W * (budget + facility), 1e-9);
        double sold0 = re.pending().upkeepSold;
        Parking.Settlement ps = par.settleCommon();
        check("the facility's account takes nothing and pays nothing: the owners' share of its carry is its call (" + par.pool(r).callDue() + ")",
                ps.received() == 0 && ps.recovered() == 0 && near(par.pool(r).callDue(), W * facility));
        double paid = hm.settleCommon(g, java.util.Map.of(r, bill));
        HomeMarket.Account a = hm.account(r);
        close("the fees pay the budget and the call, to Real Estate, at cost", paid, bill, 1e-9);
        close("...which is booked to it", re.pending().upkeepSold - sold0, bill, 1e-9);
        check("...nothing is left owed or held", near(1 + a.callDue, 1) && near(1 + par.pool(r).callDue(), 1) && near(1 + a.cash, 1) && par.pool(r).commonCash() == 0);

        // ---- two years of it: receipts that swing, every dollar in is a dollar out, and no call gathers
        double[] of = {0, .3, 1.7, 3, .5, 0, 1, 12};
        double fees = 0, receipts = 0, due = 0, worst = 0, owed0 = a.callDue + par.pool(r).callDue() - a.cash - par.pool(r).commonCash(), negative = 0;
        for (int m = 0; m < 24; m++) {
            double take = of[m % of.length] * n * facility;
            seedReceipts(g, r, take);                                          // the clearing after the fee was struck
            Parking.Settlement x = par.settleCommon();
            receipts += x.received();
            double billed = homes * hm.classRow(key).fee;
            fees += billed;
            hm.settleCommon(g, java.util.Map.of(r, billed));
            a = hm.account(r);
            due += a.due + W / n * par.pool(r).commonCarry();
            worst = Math.max(worst, a.callDue + par.pool(r).callDue());
            hm.strikeCharges(g);
            negative += hm.classRow(key).fee < 0 ? 1 : 0;
        }
        double owed = a.callDue + par.pool(r).callDue() - a.cash - par.pool(r).commonCash();
        close("twenty-four months of receipts between nothing and twelve times the carry: the owners' fees and their share of the receipts are what they owed, plus what is held, less what is still owed",
                fees + receipts, due - (owed - owed0), 1e-9);
        check("...a call never came to more than a month's due (" + worst + " of " + W * (budget + facility) + "), and no fee was under nothing", worst <= W * (budget + facility) * (1 + 1e-9) && negative == 0);
        // ---- receipts that stay: the spec's formula, exactly, and nothing owed or held
        double take = .4 * n * facility;
        for (int m = 0; m < 40; m++) {
            seedReceipts(g, r, take);
            par.settleCommon();
            hm.settleCommon(g, java.util.Map.of(r, homes * hm.classRow(key).fee));
            hm.strikeCharges(g);
        }
        close("receipts that stay: the owners' fees are the budget and the management less the parking's receipts", homes * hm.classRow(key).fee, W * Math.max(0, budget + facility - take / n), 1e-9);
        a = hm.account(r);
        check("...with nothing owed and nothing held", Math.abs(a.callDue + par.pool(r).callDue()) < 1e-6 * bill && Math.abs(a.cash + par.pool(r).commonCash()) < 1e-6 * bill);
        // ---- a fee not paid is a call, of the homes and of the facility, and the next fee carries both
        seedReceipts(g, r, 0);
        hm.strikeCharges(g);
        double full = homes * hm.classRow(key).fee;
        par.settleCommon();
        hm.settleCommon(g, java.util.Map.of(r, .5 * full));
        a = hm.account(r);
        check("half the fees unpaid: both the homes' account and the facility's stay owed, in their shares", near(a.callDue, .5 * W * budget) && near(par.pool(r).callDue(), .5 * W * facility));
        hm.strikeCharges(g);
        close("...and the next fees carry both", homes * hm.classRow(key).fee, 1.5 * full, 1e-9);
        par.settleCommon();
        hm.settleCommon(g, java.util.Map.of(r, homes * hm.classRow(key).fee));
        a = hm.account(r);
        check("...paid, nothing is owed", Math.abs(a.callDue) < 1e-9 * full && Math.abs(par.pool(r).callDue()) < 1e-9 * full);
        // ---- every title back with Real Estate: it owes itself, so nothing is owed, and the next first buyer is not billed for it
        par.settleCommon();
        hm.settleCommon(g, new java.util.HashMap<>());
        check("fixture: a month unpaid is owed", hm.account(r).callDue > 0 && par.pool(r).callDue() > 0);
        HomeKey owned = new HomeKey(r, key.dwelling(), true);
        hm.takeIn(g, List.of(new HomeFlow(cell.key(), owned, totalPosition(homes, price, .5 * price, .05, 0, 0, 0, 0))), HomeMarket.Kind.ESTATE);
        HomeMarket.Listing est = listingOf(hm.list(g, hm.infos(g)), HomeMarket.Kind.ESTATE, key);
        check("fixture: Real Estate buys the five back, at its bid", est != null && hm.close(g, est, est.left, null, 0).homes() > homes - 1e-6);
        hm.settleCommon(g, new java.util.HashMap<>());
        check("the call is Real Estate's to itself: nothing is owed", hm.commonShare(g, r) < 1e-9 && hm.account(r).callDue < 1e-6 * bill && par.pool(r).callDue() < 1e-6 * bill);
    }

    /* ================================================================ 37 == */

    static void aTitlesCapital() {
        section("37. a title is its home and its weight of the facility: a project's titles are its whole capital, and one sold out leaves Real Estate nothing of it");
        Game g = homeCity("ho1-titles", 20);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        String RE = re.key();
        BusinessDebtManager lender = em.getBusinessDebtManager();
        // ---- the arithmetic, for every class that stands
        boolean adds = true, books = true, freehold = true, opens = true;
        int forms = 0, withFacility = 0;
        for (HousingInventory.Stock x : inv.stock()) if (x.structures() > 0) inv.occupy(x.key(), RE_OWNER, 0);      // every home vacant: one listing a class sells them all
        hm.list(g, hm.infos(g));
        for (HousingInventory.Stock s0 : recipes(g)) {
            double sum = 0, bookSum = 0;
            for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == s0.key().recipe()) {
                HomeMarket.Info i = hm.infos(g).get(s.key());
                sum += s.dwelling().count() * builtFor(g, s);
                bookSum += s.dwelling().count() * i.book();
                freehold &= commonStock(s) || near(builtFor(g, s), wholeOf(g, s));
                opens &= near(hm.classRow(s.key()).quote, classCapital(g, s.key()) + (commonStock(s) ? weightOf(s) * projectOf(g, s).optional() : 0));
            }
            forms++;
            if (commonStock(s0) && projectOf(g, s0).optional() > 0) withFacility++;
            adds &= near(sum, wholeOf(g, s0));
            books &= near(bookSum, wholeOf(g, s0));
        }
        check("fixture: " + forms + " forms stand, " + withFacility + " of them held in common with a facility", withFacility > 0 && forms > withFacility);
        check("the homes' own capital and their weights of the facility are the whole project's, structure and land", adds);
        check("...and so is what the market counts a project's titles at, to the last cent of it", books);
        check("a house's title is its whole project's", freehold);
        check("a class's quote opens at its title's capital, the facility in it", opens);

        // ---- a project sold out
        HousingInventory.Stock s = pickFacility(g, 10);
        check("fixture: a common recipe with a facility to sell out of", s != null);
        if (s == null) return;
        int r = s.key().recipe();
        BuildingsTemplate t = g.getBuildingManager().getTemplate(r);
        lender.issueMortgage(RE, 4_000_000, g.getMonth());
        em.setSectorCash(RE, 1e12);
        em.updateHousing();
        double M0 = lender.getMortgagePrincipal(RE), K0 = collateralOf(g), n = s.structures(), project = wholeOf(g, s);
        check("fixture: Real Estate's debt is secured on its titles, none under construction", M0 > 0 && lender.getPrincipal(RE) == M0 && K0 > n * project
                && inv.stock().stream().allMatch(x -> x.pipeline() == 0));
        Household cell = workingCell(g, 0, 10_000_000, 1e9);
        bankRoom(g, 1e11);
        em.setHomesHeldElsewhere(b -> hm.heldElsewhere(g, b));
        check("before a sale no home is held elsewhere", hm.heldElsewhere(g, t) == 0 && em.propertyTaxOnHomesHeldElsewhere() == 0);
        double gross = 0, gain0 = hm.flow(HomeMarket.GAIN_REAL_ESTATE), soldBook = 0;
        boolean first = true;
        for (HousingInventory.Stock x : inv.stock()) if (x.key().recipe() == r) {
            double all = inv.vacant(x.key(), RE_OWNER), price = classCapital(g, x.key()) + weightOf(x) * projectOf(g, x).optional();
            HomeMarket.Listing l = new HomeMarket.Listing(null, x.key(), false, all, price);
            for (double q : first ? new double[] {all / 2, all / 2} : new double[] {all}) {
                HomeMarket.Closed c = hm.close(g, l, q, cell.key(), 0);
                if (!near(c.homes(), q)) { check("fixture: " + q + " homes of " + x.key() + " close (" + c.homes() + ")", false); return; }
                gross += price * q;
                soldBook += q * builtFor(g, x);
                if (first) {
                    close("half of a class sold: the titles' share of the projects is held elsewhere", hm.heldElsewhere(g, t), soldBook / (n * project), 1e-9);
                    close("...and the debt on that share of its collateral is repaid", lender.getMortgagePrincipal(RE), M0 * (1 - soldBook / K0), 1e-9);
                    first = false;
                }
            }
        }
        close("every home of the recipe sold: the whole of the projects is its owners', the facility's land and structure in it", hm.heldElsewhere(g, t), 1, 1e-12);
        close("...what they paid over what the projects cost is the gain, the facility's capital sold once", hm.flow(HomeMarket.GAIN_REAL_ESTATE) - gain0, gross - n * project, 1e-6);
        close("...the owners are assessed on all of it", em.propertyTaxOnHomesHeldElsewhere(), n * em.housingCarryParts(t).tax(), 1e-9);
        hm.strikeCharges(g);
        double taxed = 0;
        for (HousingInventory.Stock x : inv.stock()) if (x.key().recipe() == r) taxed += inv.owned(x.key(), HH_OWNER) * hm.classRow(x.key()).tax;
        close("...and billed it, title by title", taxed, n * em.housingCarryParts(t).tax(), 1e-9);
        check("...and the receipts and the costs of the facility are theirs, all of them", near(g.getSectors().realEstate().parking().pool(r).commonShare(), 1));
        close("...and the mortgages are down by the projects' whole share of the collateral, the facility released with its titles", lender.getMortgagePrincipal(RE), M0 * (1 - n * project / K0), 1e-9);
        check("...with nothing of the debt that was paid counted against what is left", Math.abs(re.strandedDebtShare()) < 1e-9);
        // ---- and then everything it has
        int closed = 0, classes = 0;
        for (HousingInventory.Stock x : inv.stock()) if (x.structures() > 0 && inv.vacant(x.key(), RE_OWNER) > 0) {
            classes++;
            double all = inv.vacant(x.key(), RE_OWNER), price = classCapital(g, x.key()) + (commonStock(x) ? weightOf(x) * projectOf(g, x).optional() : 0);
            closed += near(hm.close(g, new HomeMarket.Listing(null, x.key(), false, all, price), all, cell.key(), 0).homes(), all) ? 1 : 0;
        }
        check("fixture: it sold every other home it had (" + closed + " of " + classes + " classes)", closed == classes && classes > 0);
        check("the last title released the last of the mortgages (" + lender.getMortgagePrincipal(RE) + " of " + M0 + ")", lender.getMortgagePrincipal(RE) <= 1e-6 * M0);
        double left = 0;
        for (HousingInventory.Stock x : recipes(g)) left = Math.max(left, Math.abs(1 - hm.heldElsewhere(g, g.getBuildingManager().getTemplate(x.key().recipe()))));
        check("...and nothing of any project is on its roll (at most " + left + " of one)", left < 1e-9);
        em.setHomesHeldElsewhere(null);
    }

    /* ================================================================ 38 == */

    /** What Real Estate's month so far says it sold as upkeep, and what of it as an agent. */
    record Sold(double all, double agent) {
        static Sold of(Game g) { Sector.Ledger l = g.getSectors().realEstate().pending(); return new Sold(l.upkeepSold, l.upkeepAsAgent); }
        Sold since(Sold o) { return new Sold(all - o.all, agent - o.agent); }
        double own() { return all - agent; }
    }

    static void theManagersService() {
        section("38. what a manager does is its sale, what it pays on for an owner is not: the sales tax on the one, none on the other");
        Game g = homeCity("ho1-service", 40);
        EconomyManager em = g.getEconomyManager();
        HousingInventory inv = invOf(g);
        HomeMarket hm = marketOf(g);
        var re = g.getSectors().realEstate();
        Parking par = re.parking();
        HousingInventory.Stock s = pickFacility(g, 10), house = pickClass(g, false, 5, -1);
        check("fixture: a common recipe with a facility and a house stand with homes to sell", s != null && house != null);
        if (s == null || house == null) return;
        Key key = s.key();
        int r = key.recipe();
        double w = weightOf(s), price = classCapital(g, key), homes = 5, W = homes * w, n = s.structures();
        EconomyManager.CarryParts p = em.housingCarryParts(g.getBuildingManager().getTemplate(r));
        double rate = em.getTaxPolicy().effectiveSalesRate(re);
        check("fixture: the city taxes sales (" + rate + ") and the building has people to pay (" + p.payroll() + ")", rate > 0 && p.payroll() > 0);
        close("the manager's bill for its people, less its sales tax, is what it pays them", em.managementBill(p.payroll()) * (1 - rate), p.payroll(), 1e-12);
        Household cell = workingCell(g, 0, 1_000_000, 50 * Math.max(price, classCapital(g, house.key())));
        bankRoom(g, price * 1000);
        em.setSectorCash(re.key(), 1e10);
        HomeMarket.Listing l = new HomeMarket.Listing(null, key, false, inv.vacant(key, RE_OWNER), price);
        check("fixture: five homes are sold", hm.close(g, l, homes, cell.key(), 0).homes() == homes);
        poolState(g, r, x -> x.billedShare = hm.commonShare(g, r));
        seedReceipts(g, r, 0);
        hm.strikeCharges(g);
        double full = homes * hm.classRow(key).fee, pay = p.payroll() * W, service = pay / (1 - rate);      // the homes' share of the staff and the facility's
        Sold s0 = Sold.of(g);
        par.settleCommon();
        hm.settleCommon(g, java.util.Map.of(r, full));
        Sold m = Sold.of(g).since(s0);
        close("the owners' corporation pays its manager for everything", m.all(), full, 1e-9);
        close("...of which its people's work, the homes' and the facility's, is its own sale", m.own(), service, 1e-9);
        close("...that leaves it, after the sales tax, what it paid them", m.own() * (1 - rate), pay, 1e-9);
        close("...and the rest is others' bills it paid for them and is paid back: the repairs and the water, to the dollar (PW8: no power, the owners pay theirs to the utility)", m.agent(),
                W * ((1 - phiOf(g, s)) * (HomeMarket.COMMON_REPAIR * p.repairs() + p.water()) + phiOf(g, s) * (p.repairs() + p.water())), 1e-9);
        // ---- half paid: half of each, and the rest is still of its kind when it is paid
        Sold s1 = Sold.of(g);
        par.settleCommon();
        hm.settleCommon(g, java.util.Map.of(r, .5 * full));
        Sold half = Sold.of(g).since(s1);
        close("half the fees paid: half of its service is paid", half.own(), .5 * service, 1e-9);
        check("...the other half is in the calls", near(hm.account(r).callService + par.pool(r).callService(), .5 * service));
        hm.strikeCharges(g);
        par.settleCommon();
        Sold s2 = Sold.of(g);
        hm.settleCommon(g, java.util.Map.of(r, homes * hm.classRow(key).fee));
        Sold rest = Sold.of(g).since(s2);
        close("...and the next month pays it with its own: a month and a half's service", rest.own(), 1.5 * service, 1e-9);
        check("...nothing of it left in the calls", hm.account(r).callService == 0 && par.pool(r).callService() == 0);
        // ---- the bays' receipts pay the same way
        poolState(g, r, x -> { x.commonCash = 0; x.callDue = 0; x.callService = 0; });
        seedReceipts(g, r, n * phiOf(g, s) * 10 * (p.repairs() + service));
        Sold s3 = Sold.of(g);
        Parking.Settlement ps = par.settleCommon();
        re.parkingRecovered(ps.recovered(), ps.service());
        close("what the bays' receipts pay for the facility is told apart alike", Sold.of(g).since(s3).own(), phiOf(g, s) * p.payroll() / (1 - rate) * W, 1e-9);
        // ---- a house's private work: tradesmen's and the utilities', none of it the landlord's people's
        Key hk = house.key();
        Sold s4 = Sold.of(g);
        double trades = 1000;
        re.homeCostsRecovered(trades, hm.serviceOf(java.util.Map.of(hk.recipe(), trades)));
        check("a house has nobody to manage it: what its owner pays back is its builders' and utilities' bills, not Real Estate's sale",
                em.housingCarryParts(g.getBuildingManager().getTemplate(hk.recipe())).payroll() == 0 && Sold.of(g).since(s4).own() == 0 && near(Sold.of(g).since(s4).agent(), trades));
        // ---- the tax itself: the month's, off the ledger
        double other = re.pending().otherRevenue, agent = re.pending().upkeepAsAgent;
        re.strike();
        em.settleSalesTax();
        close("the month's sales tax is struck on what Real Estate sold, and not on what it paid on", em.getSalesTaxLedger().getTaxableSales(re.key()), Math.max(0, other - agent), 1e-9);
        check("...which is some and not all of what it was paid (" + (other - agent) + " of " + other + ")", agent > 0 && other - agent > 0);
    }

    /** The homes of a kind of building that somebody other than Real Estate holds the title to. */
    static double conveyed(HousingInventory inv, BuildingsTemplate t) {
        double n = 0;
        for (HousingRecipe.Dwelling d : t.getHousingRecipe().mix()) for (HousingInventory.Owner o : HousingInventory.Owner.values())
            if (o != HousingInventory.Owner.REAL_ESTATE) n += inv.owned(new Key(t.getId(), d.id()), o);
        return n;
    }

    /** Two saved forms the same to the bit; where they differ, the first place is printed (what a load did not carry). */
    static boolean identical(Object live, Object loaded) {
        String a = jsonOf(live), b = jsonOf(loaded);
        if (a.equals(b)) return true;
        int i = 0, n = Math.min(a.length(), b.length());
        while (i < n && a.charAt(i) == b.charAt(i)) i++;
        System.out.println("      first difference at " + i + ": saved city ..." + a.substring(Math.max(0, i - 90), Math.min(a.length(), i + 50))
                + "  | loaded city ..." + b.substring(Math.max(0, i - 90), Math.min(b.length(), i + 50)));
        return false;
    }

    /* ======= 42: the cheap search is the search (AP11, in HO1) ======= */

    /** A cell's regions as they are said: every cut of savings by every cut of income, an offer bought at the largest tier whose savings the band reaches if its income is reached too; by tiers, the shares added up. The kernel's, slowly. */
    static Map<List<Integer>, Double> regionsSlowly(Buyer b, List<Offer> offers, double rate) {
        java.util.TreeSet<Double> savings = new java.util.TreeSet<>(), incomes = new java.util.TreeSet<>(List.of(0.0));
        List<Tier[]> t = new ArrayList<>();
        for (Offer o : offers) {
            Tier[] of = HomeLoan.tiers(b, o, rate);
            t.add(of);
            for (Tier x : of) { savings.add(x.savings()); if (x.income() < Double.POSITIVE_INFINITY) incomes.add(x.income()); }
        }
        Map<List<Integer>, Double> out = new java.util.LinkedHashMap<>();
        List<Double> s = new ArrayList<>(savings), u = new ArrayList<>(incomes);
        for (int i = 0; i < s.size(); i++) for (int m = 0; m < u.size(); m++) {
            List<Integer> tier = new ArrayList<>();
            boolean any = false;
            for (Tier[] of : t) {
                int at = -1;
                for (int j = 0; j < of.length; j++) if (of[j].savings() <= s.get(i)) at = j;
                if (at >= 0 && of[at].income() > u.get(m)) at = -1;
                tier.add(at);
                any |= at >= 0;
            }
            if (!any) continue;
            double ofSavings = CellSpread.above(s.get(i), b.savingsMean(), b.savingsSigma()) - (i + 1 < s.size() ? CellSpread.above(s.get(i + 1), b.savingsMean(), b.savingsSigma()) : 0);
            double ofIncome = CellSpread.above(u.get(m), 1, b.incomeSigma()) - (m + 1 < u.size() ? CellSpread.above(u.get(m + 1), 1, b.incomeSigma()) : 0);
            if (ofSavings * ofIncome > 0) out.merge(tier, ofSavings * ofIncome, Double::sum);
        }
        return out;
    }

    /** A position with everything in it, its loans on some of `n` contracts of a kind. */
    static HomePosition full(java.util.Random x, int n) {
        HomePosition p = new HomePosition(), on = new HomePosition();
        for (int k = 0; k < HomePosition.FIELDS; k++) p.field(k, 1 + 9 * x.nextDouble());
        p.behind = .3 * p.homes;
        HomeContracts.Contract c = new HomeContracts.Contract();
        for (int i = 0; i < n; i++) if (x.nextInt(5) > 0) { c.id = 2 + i; on.lend(c, 1000 * x.nextDouble()); }
        return p.addScaled(on, 1);
    }

    /** Whether two positions are the same to the arithmetic's rounding, and their loans. */
    static boolean sameClose(HomePosition a, HomePosition b, boolean loans) {
        for (int k = 0; k < HomePosition.FIELDS; k++) if (Math.abs(a.field(k) - b.field(k)) > 1e-12 * Math.max(1, Math.abs(b.field(k)))) return false;
        if (loans) for (int id = 0; id < 80; id++) if (Math.abs(a.lentOn(id) - b.lentOn(id)) > 1e-12 * Math.max(1, b.lentOn(id))) return false;
        return true;
    }

    /** Whether what a kind's contracts stand at in the arrays is what each of them stands at. */
    static boolean arraysAgree(HomeContracts h) {
        for (boolean insured : new boolean[] {false, true}) {
            List<HomeContracts.Contract> of = h.of(insured);
            if (h.owes(insured).length != of.size() || h.weighs(insured).length != of.size() || h.pays(insured).length != of.size() || h.repays(insured).length != of.size()) return false;
            for (int i = 0; i < of.size(); i++)
                if (of.get(i).id != h.first(insured) + i || h.owes(insured)[i] != of.get(i).owes || h.weighs(insured)[i] != of.get(i).owes * of.get(i).rate || h.pays(insured)[i] != of.get(i).pays
                        || h.repays(insured)[i] != of.get(i).principal() * of.get(i).rate) return false;
        }
        return true;
    }

    static final double SINGLES = 40, COUPLES_ = 10;

    /** Singles who all own, half of whom marry into a couples' cell of half the households they were: the couples then hold five homes for every four of them. */
    static Town weddingTown(double s) {
        Town t = homeTown();
        Household singles = t.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, SINGLES * s), couples = t.cell(FamilyStructure.COUPLE, PayTier.SKILLED, COUPLES_ * s);
        singles.homes.put(HOUSE, holding(.9, 2));
        singles.homes.put(CONDO, holding(.1, 3));
        couples.homes.put(HOUSE, holding(.5, 4));
        couples.homes.put(LOST, owing(.1, 2));
        t.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, SINGLES * s / 2).expect(FamilyStructure.COUPLE, PayTier.SKILLED, (COUPLES_ + SINGLES / 4) * s);
        return t;
    }

    /* ---- 43 ---- */
    static void oneHomeAHousehold() {
        section("43. a household lives in one home: what a cell has over it once its people have moved is sold for it");

        Town town = weddingTown(1);
        Household couples = town.bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        double[][] before = snapshot(town.bal);
        HomePosition owedLost = copyOf(couples, LOST);
        double house = COUPLES_ * .5 + SINGLES / 2 * .9, condo = SINGLES / 2 * .1, homes = house + condo, now = COUPLES_ + SINGLES / 4;
        town.run();
        List<HomeFlow> estate = town.bal.takeHomesToEstate(), outbound = town.bal.takeHomesOutbound(), spare = town.bal.takeHomesSpare();
        check("fixture: the couples' cell is " + now + " households and " + homes + " homes came to it", near(couples.households(), now) && homes > 1.2 * now);
        check("it keeps a home a household, and no more (" + couples.owners() + ")", Math.abs(couples.owners() - 1) <= TOL);
        check("...of each kind its share", near(got(couples, HOUSE, 0), house / homes) && near(got(couples, CONDO, 0), condo / homes));
        HomeFlow h = flowFor(spare, couples.key(), HOUSE), c = flowFor(spare, couples.key(), CONDO);
        check("the rest is spare, the cell's, of each kind its share (" + spare.size() + " flows)", spare.size() == 2 && h != null && c != null
                && near(h.total().homes, (homes - now) * house / homes) && near(c.total().homes, (homes - now) * condo / homes));
        conserved("a wedding", before, town.bal, estate, concat(outbound, spare));
        check("...nothing of it an estate's or out of the city, and what is owed on a home lost is the cell's still", estate.isEmpty() && outbound.isEmpty()
                && near(got(couples, LOST, 12) * now, owedLost.lost * COUPLES_) && near(got(couples, LOST, 2) * now, owedLost.balance * COUPLES_));
        HomePosition struck = copyOf(couples, HOUSE);
        struck.restate(FIX, true);
        check("...its loans are the loans of the homes it keeps", near(struck.balance, got(couples, HOUSE, 2)));
        check("taking the spare homes clears them", town.bal.takeHomesSpare().isEmpty());
        HouseholdBalance back = new HouseholdBalance();
        Household again = back.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        back.restoreHomePositions(town.bal.homePositionsForSave(), town.bal.homeContracts().forSave());
        check("a save of it is read back, home for home", again.owners() == couples.owners() && sameRows(town.bal.homePositionsForSave(), back.homePositionsForSave()));

        Town big = weddingTown(1000);
        big.run();
        big.bal.redenominate(.01);
        HomeFlow many = flowFor(big.bal.takeHomesSpare(), couples.key(), HOUSE);
        check("a thousand times the households, a thousand times the spare homes and no more rows; a hundredth of the money in a unit a hundred times it",
                many != null && near(many.total().homes, 1000 * h.total().homes) && near(many.total().balance, 10 * h.total().balance));

        HouseholdBalance quoted = new HouseholdBalance();
        Household alone = quoted.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED), pair = quoted.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        alone.households = 10;
        alone.homes.put(HOUSE, holding(.9, 2));
        double[] fresh = new double[quoted.cells().size()];
        fresh[quoted.cells().indexOf(pair)] = 5;
        Household[] projected = quoted.housingCensusCells(new FamilyModel(), fresh);
        check("the census a quote reads has no more of them than that (" + projected[quoted.cells().indexOf(pair)].owners() + "), and sells nothing: the live cells hold what they held",
                Math.abs(projected[quoted.cells().indexOf(pair)].owners() - 1) <= TOL && quoted.takeHomesSpare().isEmpty() && near(alone.owners(), .9) && pair.homePositions().isEmpty());

        Town few = homeTown();
        Household own = few.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, SINGLES), wed = few.cell(FamilyStructure.COUPLE, PayTier.SKILLED, COUPLES_);
        own.homes.put(HOUSE, holding(.6, 2));
        few.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, SINGLES / 2).expect(FamilyStructure.COUPLE, PayTier.SKILLED, COUPLES_ + SINGLES / 4);
        few.run();
        check("a cell with a home for " + wed.owners() + " of its households sells none", few.bal.takeHomesSpare().isEmpty() && near(wed.owners(), SINGLES / 2 * .6 / now));
    }

    /** Singles of one stage and tier, two in five of them owners (and some who owe on a home lost), and the flatshares made of them; married couples beside. */
    static Town flatTown(double singles, double flats, double couples) {
        Town t = homeTown();
        Household alone = t.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, singles);
        alone.homes.put(HOUSE, holding(.3, 2));
        alone.homes.put(CONDO, holding(.1, 3));
        alone.homes.put(LOST, owing(.05, 2));
        t.cell(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, flats);
        t.cell(FamilyStructure.COUPLE, PayTier.SKILLED, couples);
        return t;
    }

    /* ---- 43, the flatshares ---- */
    static void flatshares() {
        // twenty of fifty move in together, and out again
        Town t = flatTown(50, 0, 5);
        Household alone = t.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED), flat = t.bal.cell(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED),
                couples = t.bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        double[][] before = snapshot(t.bal);
        HomePosition house = copyOf(alone, HOUSE);
        t.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 30).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 4).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5);
        t.run();
        List<HomeFlow> estate = t.bal.takeHomesToEstate(), outbound = t.bal.takeHomesOutbound(), spare = t.bal.takeHomesSpare();
        check("fixture: four flatshares were made of twenty singles", near(flat.households(), 4) && near(alone.households(), 30));
        conserved("...nobody's home moves with them", before, t.bal, estate, concat(outbound, spare));
        check("the singles who live alone hold every home there was, every figure of it, and what is owed on those lost; the flats none, and nothing is sold (" + alone.owners() + " a single, "
                + flat.owners() + " a flat)", estate.isEmpty() && outbound.isEmpty() && spare.isEmpty() && flat.homePositions().isEmpty() && positionIs(alone.homePositions().get(HOUSE), house, 50.0 / 30));
        HomePosition struck = copyOf(alone, HOUSE);
        struck.restate(FIX, true);
        check("...their loans are those loans on their contracts", near(struck.balance, got(alone, HOUSE, 2)));
        t.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 50).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 0).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5);
        t.run();
        check("...and when the flats are given up each has what each had: no ratchet", near(alone.households(), 50) && positionIs(alone.homePositions().get(HOUSE), house, 1)
                && flat.homePositions().isEmpty() && t.bal.takeHomesSpare().isEmpty());

        // a flat's people marry: a single adult who leaves brings what one has at the average of them all, whoever each lived with
        Town w = flatTown(40, 2, 10);
        Household one = w.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED), shared = w.bal.cell(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED),
                two = w.bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED);
        before = snapshot(w.bal);
        w.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 30).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 3).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 12.5);
        w.run();
        check("five of fifty single adults marry while the flats go from two to three: the wed bring a tenth of the homes, the singles keep the rest (" + two.owners() * two.households() + ", "
                + one.owners() * one.households() + ")", near(two.owners() * two.households(), 16 * .1) && near(one.owners() * one.households(), 16 * .9) && shared.homePositions().isEmpty());
        conserved("...and nothing is lost", before, w.bal, w.bal.takeHomesToEstate(), concat(w.bal.takeHomesOutbound(), w.bal.takeHomesSpare()));

        // more owners than live alone: the flats hold what is over a home a single, and what is over a home a flat is sold
        Town m = flatTown(50, 0, 5);
        Household m1 = m.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED), m5 = m.bal.cell(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED);
        before = snapshot(m.bal);
        m.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 5).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 9).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5);
        m.run();
        spare = m.bal.takeHomesSpare();
        double over = flowOf(spare, HOUSE, 0) + flowOf(spare, CONDO, 0);
        check("twenty owners, five of them alone and nine flats: a home each, and six sold for the flats (" + over + ")", near(m1.owners(), 1) && near(m5.owners(), 1) && near(over, 6)
                && spare.stream().allMatch(f -> f.cell().equals(m5.key())));
        conserved("...nothing of it lost", before, m.bal, m.bal.takeHomesToEstate(), concat(m.bal.takeHomesOutbound(), spare));
        m.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 50).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 0).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5);
        m.run();
        check("...and the flats' homes are the singles' again when they are given up", near(m1.owners() * m1.households(), 14) && m5.homePositions().isEmpty());
        Town all = flatTown(50, 0, 5);
        all.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 0).expect(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED, 10).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5);
        before = snapshot(all.bal);
        all.run();
        spare = all.bal.takeHomesSpare();
        check("nobody alone: the ten flats hold a home each and ten are sold", near(all.bal.cell(FamilyStructure.SHARED_ADULTS, PayTier.SKILLED).owners(), 1)
                && near(flowOf(spare, HOUSE, 0) + flowOf(spare, CONDO, 0), 10) && all.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED).homePositions().isEmpty());
        conserved("...nothing of it lost", before, all.bal, all.bal.takeHomesToEstate(), concat(all.bal.takeHomesOutbound(), spare));

        // another stage's or tier's flats are not theirs
        Town n = flatTown(50, 0, 5);
        Household other = n.cell(FamilyStructure.SHARED_ADULTS, PayTier.UNSKILLED, 4), theirs = n.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 20);
        theirs.homes.put(HOUSE, holding(.5, 5));
        n.expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 50).expect(FamilyStructure.COUPLE, PayTier.SKILLED, 5)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 10).expect(FamilyStructure.SHARED_ADULTS, PayTier.UNSKILLED, 6);
        HomePosition skilled = copyOf(n.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED), HOUSE);
        n.run();
        check("another tier's singles and flats are another's", sameExactly(skilled, n.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED).homePositions().get(HOUSE))
                && near(theirs.owners(), 1) && other.homePositions().isEmpty() && n.bal.takeHomesSpare().isEmpty());
    }

    static List<HomeFlow> concat(List<HomeFlow> a, List<HomeFlow> b) {
        List<HomeFlow> all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }

    static void theCheapSearch() {
        section("42. the cheap search is the search: the regions, the reach, the sharing, the tenancies, a default, a month's move and the contracts' arrays are what they say the slow way");
        java.util.Random x = new java.util.Random(42);
        // ---- the regions
        int regions = 0, wide = 0;
        boolean same = true, mass = true, sure = true, sets = true, downs = true;
        int met2 = 0;
        for (int n = 0; n < 240; n++) {
            Buyer b = buyer(3000 + 20_000 * x.nextDouble(), 2500 + 15_000 * x.nextDouble(), 3000 * x.nextDouble(), 800 * x.nextDouble(), 400_000 * x.nextDouble());
            double rate = .01 + .1 * x.nextDouble();
            List<Offer> offers = new ArrayList<>();
            for (int k = n % 12 == 0 ? 30 : 1 + x.nextInt(12); k > 0; k--) offers.add(x.nextInt(4) == 0 && !offers.isEmpty() ? offers.get(x.nextInt(offers.size()))
                    : new Offer(50_000 + 900_000 * x.nextDouble(), new Carry(400 * x.nextDouble(), 900 * x.nextDouble(), 200 * x.nextDouble(), 150 * x.nextDouble(), 80 * x.nextDouble())));
            Map<List<Integer>, Double> slow = regionsSlowly(b, offers, rate);
            List<Region> quick = HomeLoan.regions(b, offers, rate);
            regions += quick.size();
            if (offers.size() > 21) wide += quick.size();
            java.util.Set<List<Integer>> met = new HashSet<>();
            for (Region r : quick) {
                List<Integer> key = new ArrayList<>();
                for (int t : r.tier) key.add(t);
                met.add(key);
                mass &= Math.abs(r.mass - slow.getOrDefault(key, 0.0)) <= 1e-12;
            }
            for (Map.Entry<List<Integer>, Double> e : slow.entrySet()) same &= met.contains(e.getKey()) || e.getValue() <= 1e-12;
            // the sets of homes alone: the regions that can afford the same ones, whatever each puts down
            Map<List<Boolean>, double[]> bySet = new java.util.LinkedHashMap<>();
            int steps = HomeLoan.DOWN_TIERS.length, wideOf = offers.size();
            for (Region r : quick) {
                List<Boolean> set = new ArrayList<>();
                for (int t : r.tier) set.add(t >= 0);
                double[] v = bySet.computeIfAbsent(set, k -> new double[1 + wideOf * steps]);
                v[0] += r.mass;
                for (int k = 0; k < wideOf; k++) if (r.tier[k] >= 0) v[1 + k * steps + r.tier[k]] += r.mass;
            }
            HomeLoan.Needs[] needs = new HomeLoan.Needs[wideOf];
            for (int k = 0; k < wideOf; k++) needs[k] = new HomeLoan.Needs(b, offers.get(k).carry(), new HomeLoan.Terms(offers.get(k).price(), rate));
            HomeLoan.Reached reached = new HomeLoan.Reached(b, needs);
            met2 += reached.size();
            sets &= reached.size() == bySet.size();
            for (int at = 0; at < reached.size(); at++) {
                List<Boolean> set = new ArrayList<>();
                for (int k = 0; k < wideOf; k++) set.add(reached.holds(at, k));
                double[] v = bySet.get(set);
                sets &= v != null && Math.abs(v[0] - reached.mass(at)) <= 1e-12;
                if (v != null) for (int k = 0; k < wideOf; k++) for (int t = 0; t < steps; t++) downs &= Math.abs(v[1 + k * steps + t] - reached.down(at, k, t)) <= 1e-12;
            }
            for (Offer o : offers) {
                boolean can = false;
                for (Tier t : HomeLoan.tiers(b, o, rate)) can |= t.income() < Double.POSITIVE_INFINITY && CellSpread.above(t.savings(), b.savingsMean(), b.savingsSigma()) >= HomeLoan.TAIL
                        && CellSpread.above(t.income(), 1, b.incomeSigma()) >= HomeLoan.TAIL;
                sure &= can == HomeLoan.reachable(b, o, rate);
            }
        }
        check("the regions of 240 cells are those of every cut of savings by every cut of income (" + regions + " regions, " + wide + " of cells that weigh thirty homes)", same && regions > 1000 && wide > 100);
        check("...each with the mass the slow sum gives it", mass);
        check("the sets of homes a cell can afford are its regions with the down payments put together (" + met2 + " sets), each with their mass", sets && met2 > 400 && met2 * 2 < regions);
        check("...and with the part of it that puts down each tier of each home", downs);
        check("an offer is in reach when the closed forms say so", sure);
        // ---- ...and a set far up the tail of the savings keeps its digits: the difference of what is above, not of what is below
        Buyer few0 = buyer(1e9, 1e9, 0, 0, 100_000);
        java.util.function.ToDoubleFunction<Offer> most = o -> {
            double above = 0;
            for (Tier t : HomeLoan.tiers(few0, o, RATE)) if (t.income() < Double.POSITIVE_INFINITY) above = Math.max(above, CellSpread.above(t.savings(), few0.savingsMean(), few0.savingsSigma()));
            return above;
        };
        boolean digits = true;
        double least = 1;
        for (double price = 400_000; price < 40_000_000; price *= 1.3) {
            Carry none = new Carry(0, 0, 0, 0, 0);
            Offer low = new Offer(price, none), high = new Offer(price * 1.02, none);
            HomeLoan.Reached two = new HomeLoan.Reached(few0, new HomeLoan.Needs[] { new HomeLoan.Needs(few0, none, new HomeLoan.Terms(low.price(), RATE)), new HomeLoan.Needs(few0, none, new HomeLoan.Terms(high.price(), RATE)) });
            double above = most.applyAsDouble(low) - most.applyAsDouble(high);
            for (int at = 0; at < two.size(); at++) if (two.holds(at, 0) && !two.holds(at, 1)) { digits &= HomeLoan.tiers(few0, low, RATE)[0].savings() >= few0.savingsMean() ? two.mass(at) == above : Math.abs(two.mass(at) - above) <= 1e-12; least = Math.min(least, two.mass(at)); }
        }
        check("a set far up the tail keeps its digits (down to " + least + " of a cell)", digits && least < 1e-4 && least > 0);
        // ---- ...and an offer at the line itself, from both sides
        Buyer thrifty = buyer(1e9, 1e9, 0, 0, 100_000);
        java.util.function.DoubleUnaryOperator kept = price -> CellSpread.above(HomeLoan.tiers(thrifty, new Offer(price, new Carry(0, 0, 0, 0, 0)), RATE)[0].savings(), thrifty.savingsMean(), thrifty.savingsSigma());
        double lo = 1, hi = 1e9;
        for (int i = 0; i < 200; i++) { double mid = (lo + hi) / 2; if (kept.applyAsDouble(mid) >= HomeLoan.TAIL) lo = mid; else hi = mid; }
        boolean line = true;
        int near = 0;
        for (int n = 0; n < 200; n++) {
            double price = lo * (1 + (n - 100) * 3e-12);
            boolean can = kept.applyAsDouble(price) >= HomeLoan.TAIL;
            line &= can == HomeLoan.reachable(thrifty, new Offer(price, new Carry(0, 0, 0, 0, 0)), RATE);
            near += can ? 1 : 0;
        }
        check("...and at the line itself, within a billionth of a percent on both sides (" + near + " of 200 in reach)", line && near > 20 && near < 180);

        // ---- the sharing: a choice that is some buyers' alone is one request a tenancy
        boolean each = true, leftSame = true;
        int owned = 0, moved = 0;
        for (int n = 0; n < 300; n++) {
            int homes = 3 + x.nextInt(8);
            double[] supply = new double[homes];
            for (int l = 0; l < homes; l++) supply[l] = x.nextInt(6) == 0 ? 0 : 10 * x.nextDouble();
            List<Request> folded = new ArrayList<>(), apart = new ArrayList<>();
            List<Integer> whose = new ArrayList<>();                                  // of each request apart, the folded one it is of
            for (int r = 0; r < 4; r++) {
                List<Integer> order = new ArrayList<>(), mine = new ArrayList<>();
                for (int l = 0; l < homes; l++) if (x.nextInt(4) > 0) order.add(l);
                Collections.shuffle(order, x);
                int k = order.size();
                int[] choices = new int[k];
                double[] own = new double[k];
                for (int j = 0; j < k; j++) { choices[j] = order.get(j); if (x.nextInt(3) == 0) mine.add(j); }
                double free = mine.isEmpty() ? 1 : x.nextInt(3) == 0 ? 0 : .1 + .5 * x.nextDouble(), weight = 0, quantity = 12 * x.nextDouble();
                double[] w = new double[mine.size()];
                for (int i = 0; i < w.length; i++) weight += w[i] = .1 + x.nextDouble();
                for (int i = 0; i < w.length; i++) own[mine.get(i)] = (1 - free) * w[i] / weight;
                folded.add(new Request(quantity, choices, own));
                owned += mine.size();
                for (int i = -1; i < mine.size(); i++) {
                    int alone = i < 0 ? -1 : mine.get(i);
                    List<Integer> of = new ArrayList<>();
                    for (int j = 0; j < k; j++) if (!(own[j] > 0) || j == alone) of.add(choices[j]);
                    int[] c = new int[of.size()];
                    for (int j = 0; j < c.length; j++) c[j] = of.get(j);
                    apart.add(new Request(quantity * (alone < 0 ? free : own[alone]), c));
                    whose.add(r);
                }
            }
            HomeLoan.Shared f = HomeLoan.share(folded, supply);
            double[][] a = HomeLoan.allocate(apart, supply), sums = new double[4][homes];
            double[] unfilled = new double[4], left = new double[4];
            for (int i = 0; i < apart.size(); i++) {
                unfilled[whose.get(i)] += apart.get(i).quantity();
                for (int j = 0; j < a[i].length; j++) { sums[whose.get(i)][apart.get(i).choices()[j]] += a[i][j]; unfilled[whose.get(i)] -= a[i][j]; }
            }
            for (int r = 0; r < 4; r++) for (int j = 0; j < f.got[r].length; j++) {
                each &= Math.abs(f.got[r][j] - sums[r][folded.get(r).choices()[j]]) <= 1e-9;
                if (folded.get(r).own()[j] > 0 && f.got[r][j] > 0) moved++;
            }
            for (int i = 0; i < f.askers; i++) left[f.of[i]] += f.need[i];
            for (int r = 0; r < 4; r++) leftSame &= Math.abs(left[r] - unfilled[r]) <= 1e-9;
        }
        check("a home that is its tenants' alone goes to them as if each tenancy asked by itself (" + owned + " such choices, " + moved + " of them sold to)", each && moved > 200);
        check("...and as many are left wanting", leftSame);

        // ---- the search: a cell of several tenancies is as many cells of one
        Game g = homeCity("home-market-cheap-search", 40);
        HomeMarket hm = marketOf(g);
        List<Key> keys = new ArrayList<>();
        for (HousingInventory.Stock s : invOf(g).stock()) if (s.structures() > 0 && classCapital(g, s.key()) > 0 && keys.size() < 4) keys.add(s.key());
        check("fixture: four classes stand", keys.size() == 4);
        if (keys.size() == 4) {
            hm.strikeCharges(g);
            HomeMarket.MonthContext ctx = knowing(g, hm, keys);
            double dear = 0, top = 0;
            for (Key k : keys) {
                dear = Math.max(dear, classCapital(g, k));
                top = Math.max(top, HomeLoan.tiers(buyer(1, 1, 0, 0, 1), offerFor(g, hm, k, classCapital(g, k), 0), hm.rate(g, false))[0].income());
            }
            Buyer b = buyer(1.3 * top, 1.3 * top, 0, 0, 1.5 * dear);
            // two classes sell their tenants' homes beside vacant ones at the same price, one its tenants' alone, one nothing but vacant; all of them scarce;
            // then the same with the home everyone would take first its tenants' alone: the others' first choice is the first that is anyone's
            for (int theirs : new int[] { 2, 0 }) {
                List<HomeMarket.Listing> ls = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    double price = classCapital(g, keys.get(i));
                    if (i != theirs) ls.add(vacantListing(keys.get(i), 2 + i, price));
                    if (i != 3) ls.add(tenantsListing(keys.get(i), 3 + i, price));
                }
                List<HomeMarket.Group> groups = List.of(new HomeMarket.Group(keys.get(0), 30), new HomeMarket.Group(keys.get(1), 20), new HomeMarket.Group(keys.get(2), 25),
                        new HomeMarket.Group(keys.get(3), 15), new HomeMarket.Group(null, 10));
                List<HomeMarket.Search> one = List.of(new HomeMarket.Search("cell-all", anyone("cell-all"), b, 0, groups)), alone = new ArrayList<>();
                for (int i = 0; i < groups.size(); i++) alone.add(new HomeMarket.Search("cell-" + i, anyone("cell-" + i), b, 0, List.of(groups.get(i))));
                List<HomeMarket.Purchase> whole = hm.search(ctx, ls, one), apart = hm.search(ctx, ls, alone);
                double tenants = 0, listed = 0;
                for (HomeMarket.Listing l : ls) listed += l.left;
                for (HomeMarket.Purchase p : whole) if (ls.get(p.listing()).occupied) tenants += p.quantity();
                check("fixture: the cell buys some of what is listed, its tenants their own homes among it (" + bought(whole) + " of " + listed + ", " + tenants + " by their tenants)", bought(whole) > 0 && tenants > 0 && bought(whole) < 100);
                check("a cell of five tenancies buys what five cells of one do, by listing and by tier", sameSums(byListingAndTier(whole), byListingAndTier(apart), 1));
                double[] told = new double[4], toldApart = new double[4];
                for (int i = 0; i < 4; i++) told[i] = -hm.classRow(keys.get(i)).wanted;
                hm.mostRequests = 0;
                hm.search(ctx, ls, one);
                int few = hm.mostRequests;
                for (int i = 0; i < 4; i++) { told[i] += hm.classRow(keys.get(i)).wanted; toldApart[i] = -hm.classRow(keys.get(i)).wanted; }
                hm.mostRequests = 0;
                hm.search(ctx, ls, alone);
                boolean tells = true;
                double all = 0;
                for (int i = 0; i < 4; i++) { toldApart[i] += hm.classRow(keys.get(i)).wanted; tells &= Math.abs(told[i] - toldApart[i]) <= 1e-9 * Math.max(1, toldApart[i]); all += toldApart[i]; }
                check("...and those who found none are told to the same classes (" + all + ")", tells && all > 1);
                if (theirs == 0) {
                    List<HomeMarket.Listing> plenty = new ArrayList<>();
                    for (int i = 0; i < 4; i++) plenty.add(vacantListing(keys.get(i), 1000, classCapital(g, keys.get(i))));
                    List<HomeMarket.Purchase> likes = hm.search(ctx, plenty, List.of(new HomeMarket.Search("likes", anyone("likes"), b, 0, List.of(new HomeMarket.Group(null, 10)))));
                    check("fixture: the home that is its tenants' alone is the one all would take first", !likes.isEmpty() && likes.stream().allMatch(p -> plenty.get(p.listing()).key.equals(keys.get(0))));
                }
                check("...in fewer requests (" + few + " against " + hm.mostRequests + ")", few * 3 < hm.mostRequests);
            }
        }

        // ---- the contracts' arrays: struck by whatever changes a contract
        HomeContracts h = new HomeContracts();
        for (int i = 0; i < 3; i++) h.open(i, false, .05 + .001 * i, 400);
        h.open(0, true, .04, 2);
        boolean arrays = arraysAgree(h) && h.owes(false).length == 3;
        h.open(3, false, .06, 400);
        check("what a dollar stands at on each contract is in the arrays when it is made", arrays && arraysAgree(h) && h.owes(false).length == 4);
        h.advance(insured -> .07);
        check("...after a month's payments", arraysAgree(h) && h.owes(false)[0] < 1);
        boolean months = true;
        for (int i = 0; i < HomeLoan.TERM_MONTHS + 2; i++) { h.advance(insured -> .07); months &= arraysAgree(h); }
        check("...in every month of a term, its renewals and the last payment of one", months && h.of(false).get(0).rate == .07 && h.owes(true).length == 0);
        h.free(false, h.first(false) + 2);
        check("...when the repaid are freed", arraysAgree(h) && h.owes(false).length == 2);
        List<HomeContracts.Contract> saved = h.forSave();
        h.restore(null);
        check("...when they are cleared", arraysAgree(h) && h.owes(false).length == 0);
        h.restore(saved);
        check("...and when a save's are put back", arraysAgree(h) && h.owes(false).length == 2);

        // ---- the sums over a position's loans, a default and a move in place
        HomeContracts on = new HomeContracts();
        for (int i = 0; i < 40; i++) on.open(i, false, .03 + .001 * i, 30 + i);
        for (int i = 0; i < 33; i++) on.advance(null);
        boolean struck = true, defaults = true, blends = true;
        for (int n = 0; n < 200; n++) {
            HomePosition p = full(x, 1 + x.nextInt(60)), was = p.copy();
            double owes = was.latePrincipal, weighs = was.lateRate, pays = 0;
            for (int id = 0; id < 80; id++) {
                HomeContracts.Contract c = on.get(false, id);
                if (c != null) { owes += was.lentOn(id) * c.owes; weighs += was.lentOn(id) * c.owes * c.rate; pays += was.lentOn(id) * c.pays; }
            }
            p.restate(on, false);
            struck &= near(p.balance, owes) && near(p.rateWeight, weighs) && near(p.payment, pays);
            for (int id = 0; id < 80; id++) {
                HomeContracts.Contract c = on.get(false, id);
                struck &= p.lentOn(id) == (c != null && c.owes > 0 ? was.lentOn(id) : 0);
            }
            double rate = x.nextInt(9) == 0 ? 1 : x.nextDouble(), behind = rate * p.behind, share = n % 11 == 0 ? 1 : Math.min(1, behind / p.homes);
            was = p.copy();
            HomePosition q = p.copy(), gone = was.scaled(share);
            gone.homes = behind; gone.behind = behind; gone.lost = 0;
            for (int k = 0; k < HomePosition.FIELDS; k++) if (HomePosition.arrears(k)) gone.field(k, was.field(k) * rate);
            was.addScaled(gone, -1).floor();
            gone.restate(on, false);
            was.restate(on, false);
            HomePosition went = p.takeDefault(behind, share, rate, false);
            defaults &= sameClose(went, gone, false) && sameClose(p, was, true) && went.contracts() == 0;
            HomePosition other = full(x, 70);
            double f = x.nextInt(9) == 0 ? 0 : x.nextDouble(), o = x.nextDouble();
            HomePosition fresh = new HomePosition().addScaled(q, f).addScaled(other, o);
            blends &= sameClose(q.blend(f, other, o), fresh, true);
        }
        check("the sums over a position's loans are each loan's on its contract added up, and one repaid is dropped", struck);
        check("a default without a pass over the loans is the share taken out, floored and struck again", defaults);
        check("...and a cell's average of what it had and what came is the same in place", blends);

        // ---- ...the sums as they stood are saved, and what the list is times: a city loaded plays as it would have
        HouseholdBalance town = loansTown(d -> .05);
        for (int m = 0; m < 30; m++) { lend(town, m, true, .4, 1000 + m, .04 + .0007 * m, AM); loansMonth(town, 0); }
        HomePosition held = loansCell(town).homePositions().values().iterator().next();
        held.blend(1 / 3.0, held.copy(), 1 / 7.0);
        held.takeDefault(.01 * held.homes, .01, .02, false);
        HomePosition again = held.copy();
        again.restate(town.homeContracts(), true);
        check("fixture: a position moved and defaulted on since its sums were struck, which a strike would move by a rounding", held.balance != again.balance && near(held.balance, again.balance));
        HomePosition far = held.copy();
        for (int i = 0; i < 4; i++) far.blend(1e-3, null, 0);
        far.restate(town.homeContracts(), true);
        check("a position that has come down to less than a billionth of what its list was is struck in the list itself", held.unit > 1e-9 && far.unit == 1
                && Math.abs(far.balance - again.balance * 1e-12) <= 1e-24 * again.balance && Math.abs(far.payment - again.payment * 1e-12) <= 1e-24 * again.payment);
        HomePosition more = held.copy().blend(1 / 3.0, null, 0);
        HomeContracts.Contract newest = town.homeContracts().of(true).get(town.homeContracts().of(true).size() - 1);
        double lentFirst = more.lentOn(newest.id);
        more.lend(newest, 500);
        HomePosition moreStruck = more.copy();
        moreStruck.restate(town.homeContracts(), true);
        check("a loan made to a position that has moved is what was lent, whatever its list is times (" + more.unit + "), in the list and in the sums", more.unit != 1 && near(more.lentOn(newest.id), lentFirst + 500)
                && near(more.balance, moreStruck.balance) && near(more.payment, moreStruck.payment) && near(more.rateWeight, moreStruck.rateWeight));
        double unpaid = 0;
        double[] repays = town.homeContracts().repays(true);
        for (HomeContracts.Contract c : town.homeContracts().of(true)) unpaid += more.lentOn(c.id) * repays[c.id - town.homeContracts().first(true)];
        check("...and what its month's principal would bear unpaid is its loans' (" + unpaid + ")", unpaid > 0 && near(more.principalRate(town.homeContracts(), true), unpaid));
        List<HomeRow> stood = town.homePositionsForSave();
        List<HomeContracts.Contract> on30 = town.homeContracts().forSave();
        HouseholdBalance loaded = loansTown(d -> .05);
        loaded.restoreHomePositions(stood, on30);
        check("what a save read back holds is what stood, to the bit: the loans, what they are times (" + stood.get(0).unit + ") and the sums over them", stood.get(0).unit != 1 && sameRows(stood, loaded.homePositionsForSave()));
        boolean paid = true;
        for (int m = 30; m < 60; m++) paid &= loansMonth(town, 0) == loansMonth(loaded, 0) && balanceOf(town) == balanceOf(loaded);
        check("...and is billed as what stood is, to the bit", paid);
        java.util.function.Function<java.util.function.Consumer<HomeRow>, HomePosition> edited = change -> {
            HomeRow r = new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(stood.get(0)), HomeRow.class);
            change.accept(r);
            HouseholdBalance into = loansTown(d -> .05);
            into.restoreHomePositions(List.of(r), on30);
            return loansCell(into).homePositions().values().iterator().next();
        };
        HomePosition bare = edited.apply(r -> { r.balance = r.rateWeight = r.payment = 0; });
        check("...a row whose sums are none is struck from its loans", bare.balance > 0 && bare.payment > 0 && bare.rateWeight > 0);
        check("...and one whose sums are not its loans'", near(edited.apply(r -> r.balance *= 1.01).balance, bare.balance) && near(edited.apply(r -> r.rateWeight *= .99).rateWeight, bare.rateWeight)
                && near(edited.apply(r -> r.payment += 1).payment, bare.payment));
        check("...a row of before the figure is times one", near(edited.apply(r -> { r.unit = 0; r.balance = 0; }).balance * stood.get(0).unit, bare.balance));

        // ---- a default of less than a rounding of a home waits
        HouseholdBalance few = loansTown(d -> .05);
        lend(few, 0, true, .4, 1000, .05, AM);
        Household its = loansCell(few);
        HomePosition p = its.homePositions().values().iterator().next();
        p.behind = 1e-9 / its.households();
        HomeRow before = few.homePositionsForSave().get(0);
        check("a cell's homes behind of which less than a billionth of one would default are kept: nothing moves", few.takeDefaults(.9).isEmpty() && sameRows(List.of(before), few.homePositionsForSave()));
        p.behind = 1.2e-9 / its.households();
        List<HomeFlow> went = few.takeDefaults(.9);
        check("...and of more they default", went.size() == 1 && near(went.get(0).total().homes, .9 * 1.2e-9) && p.behind > 0 && p.homes < before.homes);
    }

    /* ======= 44: the city's lending rules (HO4) ======= */

    /** Two arrays the same to the last bit. */
    static boolean sameBits(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (!sameBit(a[i], b[i])) return false;
        return true;
    }

    static boolean sameBit(double a, double b) {
        return Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b);
    }

    /** Two terms the same to the last bit: every step's savings, contract payment and stress payment, and the GDS and TDS shares. */
    static boolean sameTerms(HomeLoan.Terms a, HomeLoan.Terms b) {
        return sameBits(a.savings, b.savings) && sameBits(a.contract, b.contract) && sameBits(a.stress, b.stress) && sameBit(a.gds, b.gds) && sameBit(a.tds, b.tds);
    }

    /** Two lists of regions the same to the last bit: their masses and their tiers, in order (Region.equals reads the tiers alone). */
    static boolean sameRegionLists(List<Region> a, List<Region> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++)
            if (!sameBit(a.get(i).mass, b.get(i).mass) || !java.util.Arrays.equals(a.get(i).tier, b.get(i).tier)) return false;
        return true;
    }

    /** The default rules with one dial set. */
    static CreditRules rules(Dial dial, double value) {
        CreditRules r = new CreditRules();
        r.set(dial, value);
        return r;
    }

    static String percent(double share) {
        return Math.round(100 * share) + "%";
    }

    /** The gross at which a cell's top thousandth just reaches an offer under the rules: found by halving between one that cannot and one that can. */
    static double reachLine(Offer o, CreditRules r, double otherDebt) {
        double lo = 1, hi = 1e9;
        for (int i = 0; i < 200; i++) {
            double mid = Math.sqrt(lo * hi);
            if (HomeLoan.reachable(rich(mid, 1e12, 0, otherDebt), o, RATE, r)) hi = mid; else lo = mid;
        }
        return hi;
    }

    static void theCitysLendingRules() {
        section("44. the city's lending rules (HO4): each moves the underwriting by its own constant, the defaults to the bit, and a played market under them all moved keeps its books");
        Offer house = new Offer(500_000, new Carry(350, 0, 200, 180, 0));
        Offer condo = new Offer(300_000, new Carry(250, 1_100, 120, 0, 0));
        Offer flat = new Offer(180_000, new Carry(120, 400, 90, 0, 0));
        List<Offer> offers = List.of(house, condo, flat);
        Buyer thinCell = buyer(9_000, 6_000, 1_800, 400, 40_000);
        Buyer[] cells = {CELL, thinCell, rich(15_000, 10_000, 2_000, 600)};
        double[] rates = {0, .03, RATE, .09};
        double[] prices = {120_000, 180_000, 350_000, 500_000, 1_250_000};
        CreditRules defaults = new CreditRules();
        double top = HomeLoan.DOWN_TIERS[TOP];
        Carry hc = house.carry();
        Tier ref = HomeLoan.tier(buyer(1, 1, 0, 0, 1), house, RATE, top);
        double counted = ref.stressPayment() + hc.tax() + hc.heat() + HomeLoan.FEE_IN_GDS * hc.fee();

        /* ---- a. the defaults, to the bit ---- */
        System.out.println("   a. the defaults, to the bit");
        check("a city's rules start at the constants the mechanics were built on: the stress test, GDS, TDS, the minimum down payment, the amortization and the card's two",
                defaults.stressAdd() == HomeLoan.STRESS_ADD && defaults.gds() == HomeLoan.GDS && defaults.tds() == HomeLoan.TDS
                && defaults.minDown() == HomeLoan.MIN_DOWN && defaults.amortizationMonths() == AM
                && defaults.cardRateCap() == Bank.CARD_RATE_CAP && defaults.cardMinimum() == Bank.CARD_MINIMUM);
        check("...and every step of the down payment is allowed under the default minimum", defaults.firstTier() == 0);
        boolean sameTermsAll = true, sharesAre = true, termsAreTiers = true;
        for (double p : prices) for (double r : rates) {
            HomeLoan.Terms old = new HomeLoan.Terms(p, r), named = new HomeLoan.Terms(p, r, new CreditRules());
            sameTermsAll &= sameTerms(old, named);
            sharesAre &= sameBit(old.gds, HomeLoan.GDS) && sameBit(old.tds, HomeLoan.TDS);
            Tier[] ts = HomeLoan.tiers(CELL, new Offer(p, hc), r);
            for (int j = 0; j <= TOP; j++)
                termsAreTiers &= sameBit(named.savings[j], ts[j].savings()) && sameBit(named.contract[j], ts[j].contractPayment()) && sameBit(named.stress[j], ts[j].stressPayment());
        }
        check("Terms struck with no rules and with the default rules are the same to the bit, at every price and rate", sameTermsAll);
        check("...and carry the constants' GDS and TDS shares", sharesAre);
        check("...and each step's savings, contract payment and stress payment are its tier's, to the bit", termsAreTiers);
        boolean sameTier = true, sameTiers = true, sameReach = true, byConstants = true, sameRegions = true;
        for (Buyer b : cells) for (Offer o : offers) for (double r : rates) {
            Carry c = o.carry();
            for (double down : HomeLoan.DOWN_TIERS) {
                Tier old = HomeLoan.tier(b, o, r, down);
                sameTier &= old.equals(HomeLoan.tier(b, o, r, down, new CreditRules()));
                double base = o.price() * (1 - down);
                double carried = old.stressPayment() + c.tax() + c.heat() + HomeLoan.FEE_IN_GDS * c.fee();
                byConstants &= sameBit(old.premium(), HomeLoan.premiumRate(down, AM) * base)
                        && sameBit(old.contractPayment(), HomeLoan.payment(old.loan(), r, AM))
                        && sameBit(old.stressPayment(), HomeLoan.payment(old.loan(), r + HomeLoan.STRESS_ADD, AM))
                        && sameBit(old.gdsIncome(), carried / (HomeLoan.GDS * b.gross()))
                        && sameBit(old.tdsIncome(), (carried + b.otherDebt()) / (HomeLoan.TDS * b.gross()));
            }
            sameTiers &= java.util.Arrays.equals(HomeLoan.tiers(b, o, r), HomeLoan.tiers(b, o, r, new CreditRules()));
            sameReach &= HomeLoan.reachable(b, o, r) == HomeLoan.reachable(b, o, r, new CreditRules());
        }
        for (Buyer b : cells) for (double r : rates)
            sameRegions &= sameRegionLists(HomeLoan.regions(b, offers, r), HomeLoan.regions(b, offers, r, new CreditRules()));
        check("tier() with no rules is tier() with the default rules, record for record, for every cell, offer, rate and step", sameTier);
        check("...and each is what the constants' own formulas give (the premium, both payments, the GDS and TDS multiples), to the bit", byConstants);
        check("tiers() with no rules is tiers() with the default rules, and reachable() the same", sameTiers && sameReach);
        check("regions() with no rules is regions() with the default rules: the same regions, masses and tiers, to the bit", sameRegions);

        /* ---- b. the stress test ---- */
        System.out.println("   b. the stress test");
        CreditRules stressMax = rules(Dial.STRESS_ADD, Dial.STRESS_ADD.max), stressMin = rules(Dial.STRESS_ADD, Dial.STRESS_ADD.min);
        Tier atMax = HomeLoan.tier(CELL, house, RATE, top, stressMax), atMin = HomeLoan.tier(CELL, house, RATE, top, stressMin);
        Tier atInitial = HomeLoan.tier(CELL, house, RATE, top, defaults);
        close("under the most stress the dial allows the stress payment is the annuity at the contract rate and that many points",
                atMax.stressPayment(), HomeLoan.payment(atMax.loan(), RATE + Dial.STRESS_ADD.max, AM), 1e-12);
        close("...from a zero contract rate it is the annuity at the points alone", HomeLoan.tier(CELL, house, 0, top, stressMax).stressPayment(),
                HomeLoan.payment(atMax.loan(), Dial.STRESS_ADD.max, AM), 1e-12);
        check("the dial's minimum adds no point, and then the stress payment is the contract payment, to the bit",
                Dial.STRESS_ADD.min == 0 && atMin.stressPayment() == atMin.contractPayment());
        check("...the contract payment, the loan and the cash test are what they are at any setting of it",
                atMin.contractPayment() == atMax.contractPayment() && atMin.contractPayment() == atInitial.contractPayment()
                && atMin.loan() == atMax.loan() && atMin.cashIncome() == atMax.cashIncome() && atMin.savings() == atMax.savings());
        check("the more the points, the more GDS and the more TDS ask, strictly: none, the default, the most",
                atMin.gdsIncome() < atInitial.gdsIncome() && atInitial.gdsIncome() < atMax.gdsIncome()
                && atMin.tdsIncome() < atInitial.tdsIncome() && atInitial.tdsIncome() < atMax.tdsIncome());
        double gdsLine = counted / HomeLoan.GDS;
        Buyer over = buyer(gdsLine * (1 + EPS), 1e12, 0, 0, 1), under = buyer(gdsLine * (1 - EPS), 1e12, 0, 0, 1);
        check("a gross a hair over the default GDS line passes at the default stress and fails at the most stress",
                HomeLoan.tier(over, house, RATE, top, defaults).income() <= 1 && HomeLoan.tier(over, house, RATE, top, stressMax).income() > 1);
        check("...and one a hair under it fails at the default stress and passes with none",
                HomeLoan.tier(under, house, RATE, top, defaults).income() > 1 && HomeLoan.tier(under, house, RATE, top, stressMin).income() <= 1);

        /* ---- c. GDS and TDS ---- */
        System.out.println("   c. GDS and TDS");
        double gross = 7_000;
        Buyer solo = buyer(gross, 1e12, 0, 0, 1);
        double[] gdsAt = {Dial.GDS.min, Dial.GDS.initial, Dial.GDS.initial + Dial.GDS.step, Dial.GDS.max};
        double[] products = new double[gdsAt.length];
        boolean gdsAlone = true;
        for (int i = 0; i < gdsAt.length; i++) {
            CreditRules r = rules(Dial.GDS, gdsAt[i]);
            Tier t = HomeLoan.tier(solo, house, RATE, top, r), same = HomeLoan.tier(solo, house, RATE, top, defaults);
            products[i] = t.gdsIncome() * r.gds();
            close("GDS at " + CreditRules.reading(Dial.GDS, r.gds()) + ": the multiple of income times the share is the counted carry over the gross",
                    products[i], counted / gross, 1e-12);
            gdsAlone &= t.stressPayment() == same.stressPayment() && t.contractPayment() == same.contractPayment() && t.savings() == same.savings()
                    && t.tdsIncome() == same.tdsIncome() && t.cashIncome() == same.cashIncome();
        }
        close("...the same at the lowest and the highest GDS the dial allows", products[0], products[gdsAt.length - 1], 1e-12);
        check("...and GDS moves nothing else of the tier: the payments, the savings, the TDS and the cash multiples", gdsAlone);
        double debt = 3 * counted;
        Buyer indebted = buyer(gross, 1e12, 0, debt, 1);
        double[] tdsAt = {Dial.TDS.min, Dial.TDS.initial, Dial.TDS.initial + Dial.TDS.step, Dial.TDS.max};
        double[] tdsProducts = new double[tdsAt.length];
        boolean tdsAlone = true;
        for (int i = 0; i < tdsAt.length; i++) {
            CreditRules r = rules(Dial.TDS, tdsAt[i]);
            Tier t = HomeLoan.tier(indebted, house, RATE, top, r), same = HomeLoan.tier(indebted, house, RATE, top, defaults);
            tdsProducts[i] = t.tdsIncome() * r.tds();
            close("TDS at " + CreditRules.reading(Dial.TDS, r.tds()) + ": the multiple of income times the share is the counted carry and the other debt over the gross",
                    tdsProducts[i], (counted + debt) / gross, 1e-12);
            tdsAlone &= t.stressPayment() == same.stressPayment() && t.contractPayment() == same.contractPayment() && t.savings() == same.savings()
                    && t.gdsIncome() == same.gdsIncome() && t.cashIncome() == same.cashIncome();
        }
        close("...the same at the lowest and the highest TDS the dial allows", tdsProducts[0], tdsProducts[tdsAt.length - 1], 1e-12);
        check("...and TDS moves nothing else of the tier: the payments, the savings, the GDS and the cash multiples", tdsAlone);
        check("the debt did it: the same gross with no other debt asks less of TDS", HomeLoan.tier(solo, house, RATE, top, defaults).tdsIncome() < HomeLoan.tier(indebted, house, RATE, top, defaults).tdsIncome());
        // the edge of the mean household, from both sides, at the line the default sets and the step either side of it
        double gdsStep = Dial.GDS.step, tdsLine = (counted + debt) / HomeLoan.TDS;
        for (int side = 0; side < 2; side++) {
            boolean justOver = side == 0;
            Buyer b = buyer(gdsLine * (justOver ? 1 + EPS : 1 - EPS), 1e12, 0, 0, 1);
            Tier atDefault = HomeLoan.tier(b, house, RATE, top, defaults);
            Tier oneUp = HomeLoan.tier(b, house, RATE, top, rules(Dial.GDS, Dial.GDS.initial + gdsStep));
            Tier oneDown = HomeLoan.tier(b, house, RATE, top, rules(Dial.GDS, Dial.GDS.initial - gdsStep));
            check("a gross a hair " + (justOver ? "over" : "under") + " the default GDS line " + (justOver ? "meets GDS" : "fails GDS") + " at the default, "
                    + "passes one step above it and fails one step below it",
                    justOver ? atDefault.income() <= 1 && oneUp.income() <= 1 && oneDown.income() > 1
                            : atDefault.income() > 1 && oneUp.income() <= 1 && oneDown.income() > 1);
            Buyer d = buyer(tdsLine * (justOver ? 1 + EPS : 1 - EPS), 1e12, 0, debt, 1);
            Tier tdsDefault = HomeLoan.tier(d, house, RATE, top, defaults);
            Tier tdsUp = HomeLoan.tier(d, house, RATE, top, rules(Dial.TDS, Dial.TDS.initial + Dial.TDS.step));
            Tier tdsDown = HomeLoan.tier(d, house, RATE, top, rules(Dial.TDS, Dial.TDS.initial - Dial.TDS.step));
            check("a gross a hair " + (justOver ? "over" : "under") + " the default TDS line, with other debt, " + (justOver ? "meets TDS" : "fails TDS") + " at the default, "
                    + "passes one step above it and fails one step below it, GDS passing throughout",
                    (justOver ? tdsDefault.income() <= 1 && tdsUp.income() <= 1 && tdsDown.income() > 1
                            : tdsDefault.income() > 1 && tdsUp.income() <= 1 && tdsDown.income() > 1)
                            && tdsDefault.gdsIncome() < 1 && tdsDown.gdsIncome() < 1 && tdsUp.gdsIncome() < 1);
        }
        // the edge of the cell's top thousandth (HomeLoan.reachable), found where it flips: a gross under it fails at the default and passes a step up
        CreditRules gdsUp = rules(Dial.GDS, Dial.GDS.initial + gdsStep);
        double lineDefault = reachLine(house, defaults, 0), lineUp = reachLine(house, gdsUp, 0);
        check("fixture: the reach line is found, a gross of one cannot reach the home and a billion can, under both rules",
                !HomeLoan.reachable(rich(1, 1e12, 0, 0), house, RATE, defaults) && HomeLoan.reachable(rich(1e9, 1e12, 0, 0), house, RATE, defaults)
                && !HomeLoan.reachable(rich(1, 1e12, 0, 0), house, RATE, gdsUp) && HomeLoan.reachable(rich(1e9, 1e12, 0, 0), house, RATE, gdsUp));
        check("a gross a millionth under the reach line fails at the default GDS and a millionth over it passes",
                !HomeLoan.reachable(rich(lineDefault * (1 - EPS), 1e12, 0, 0), house, RATE, defaults)
                && HomeLoan.reachable(rich(lineDefault * (1 + EPS), 1e12, 0, 0), house, RATE, defaults));
        check("...the one under it passes at one step more of GDS, and that line sits at the ratio of the two shares, from both sides",
                HomeLoan.reachable(rich(lineDefault * (1 - EPS), 1e12, 0, 0), house, RATE, gdsUp)
                && Math.abs(lineUp / lineDefault - Dial.GDS.initial / (Dial.GDS.initial + gdsStep)) <= 1e-9
                && !HomeLoan.reachable(rich(lineUp * (1 - EPS), 1e12, 0, 0), house, RATE, gdsUp)
                && HomeLoan.reachable(rich(lineUp * (1 + EPS), 1e12, 0, 0), house, RATE, gdsUp));
        // the share of a cell able to buy, with GDS (TDS at its widest, so GDS binds) and with TDS (the debt large, so TDS binds)
        Buyer atLine = rich(gdsLine, 1e12, 0, 0);
        double[] gdsMass = new double[gdsAt.length];
        boolean gdsBinds = true, gdsClosed = true;
        for (int i = 0; i < gdsAt.length; i++) {
            CreditRules r = rules(Dial.TDS, Dial.TDS.max);
            r.set(Dial.GDS, gdsAt[i]);
            gdsMass[i] = total(HomeLoan.regions(atLine, List.of(house), RATE, r));
            Tier t = HomeLoan.tier(atLine, house, RATE, top, r);
            gdsBinds &= t.gdsIncome() > t.tdsIncome() && t.income() == t.gdsIncome();
            gdsClosed &= Math.abs(gdsMass[i] - single(atLine, HomeLoan.tiers(atLine, house, RATE, r))) <= 1e-9 * gdsMass[i];
        }
        check("fixture: GDS is the test that binds the cell at the line, at every setting tried (TDS at its widest)", gdsBinds);
        check("the share of the cell able to buy rises strictly with GDS (" + gdsMass[0] + ", " + gdsMass[1] + ", " + gdsMass[2] + ", " + gdsMass[3] + ")",
                gdsMass[0] < gdsMass[1] && gdsMass[1] < gdsMass[2] && gdsMass[2] < gdsMass[3] && gdsMass[0] > 0);
        check("...and each is the closed form of its tiers' savings bands and income lines", gdsClosed);
        Buyer indebtedAtLine = rich(tdsLine, 1e12, 0, debt);
        double[] tdsMass = new double[tdsAt.length];
        boolean tdsBinds = true, tdsClosed = true;
        for (int i = 0; i < tdsAt.length; i++) {
            CreditRules r = rules(Dial.TDS, tdsAt[i]);
            tdsMass[i] = total(HomeLoan.regions(indebtedAtLine, List.of(house), RATE, r));
            Tier t = HomeLoan.tier(indebtedAtLine, house, RATE, top, r);
            tdsBinds &= t.tdsIncome() > t.gdsIncome() && t.income() == t.tdsIncome();
            tdsClosed &= Math.abs(tdsMass[i] - single(indebtedAtLine, HomeLoan.tiers(indebtedAtLine, house, RATE, r))) <= 1e-9 * tdsMass[i];
        }
        check("fixture: TDS is the test that binds the indebted cell at its line, at every setting tried", tdsBinds);
        check("the share of the cell able to buy rises strictly with TDS (" + tdsMass[0] + ", " + tdsMass[1] + ", " + tdsMass[2] + ", " + tdsMass[3] + ")",
                tdsMass[0] < tdsMass[1] && tdsMass[1] < tdsMass[2] && tdsMass[2] < tdsMass[3] && tdsMass[0] > 0);
        check("...and each is the closed form of its tiers' savings bands and income lines", tdsClosed);

        /* ---- d. the minimum down payment ---- */
        System.out.println("   d. the minimum down payment");
        boolean steps = true;
        for (int j = 0; j <= TOP; j++) steps &= rules(Dial.MIN_DOWN, HomeLoan.DOWN_TIERS[j]).firstTier() == j;
        check("a minimum down payment at each DOWN_TIERS step starts the steps at that step", steps);
        for (int j = 0; j < TOP; j++) {
            double low = HomeLoan.DOWN_TIERS[j], high = HomeLoan.DOWN_TIERS[j + 1];
            check("a minimum a hair over the " + percent(low) + " step, a hair under the " + percent(high) + " step and midway between them all round up to the "
                    + percent(high) + " step", rules(Dial.MIN_DOWN, low + EPS).firstTier() == j + 1 && rules(Dial.MIN_DOWN, high - EPS).firstTier() == j + 1
                    && rules(Dial.MIN_DOWN, (low + high) / 2).firstTier() == j + 1);
        }
        check("a minimum under the loan's own or over the insured line is held to them: the dial keeps to its bounds",
                rules(Dial.MIN_DOWN, HomeLoan.MIN_DOWN - EPS).minDown() == HomeLoan.MIN_DOWN && rules(Dial.MIN_DOWN, HomeLoan.MIN_DOWN - EPS).firstTier() == 0
                && rules(Dial.MIN_DOWN, HomeLoan.INSURED_BELOW + EPS).minDown() == HomeLoan.INSURED_BELOW && rules(Dial.MIN_DOWN, HomeLoan.INSURED_BELOW + EPS).firstTier() == TOP);
        CreditRules third = rules(Dial.MIN_DOWN, HomeLoan.DOWN_TIERS[2]);
        HomeLoan.Terms dflt = new HomeLoan.Terms(house.price(), RATE), tm = new HomeLoan.Terms(house.price(), RATE, third);
        check("under a minimum at the " + percent(HomeLoan.DOWN_TIERS[2]) + " step, steps 0 and 1 ask what step 2 asks: its savings, contract payment and stress payment, to the bit",
                sameBit(tm.savings[0], tm.savings[2]) && sameBit(tm.savings[1], tm.savings[2]) && sameBit(tm.contract[0], tm.contract[2]) && sameBit(tm.contract[1], tm.contract[2])
                && sameBit(tm.stress[0], tm.stress[2]) && sameBit(tm.stress[1], tm.stress[2]));
        check("...steps 2 and 3 ask what they asked under the defaults, to the bit",
                sameBit(tm.savings[2], dflt.savings[2]) && sameBit(tm.savings[3], dflt.savings[3]) && sameBit(tm.contract[2], dflt.contract[2]) && sameBit(tm.contract[3], dflt.contract[3])
                && sameBit(tm.stress[2], dflt.stress[2]) && sameBit(tm.stress[3], dflt.stress[3]));
        check("...and the minimum bit: the defaults' steps 0 and 1 asked less savings and more of the month", dflt.savings[0] < tm.savings[0] && dflt.savings[1] < tm.savings[1]
                && dflt.contract[0] > tm.contract[0] && dflt.contract[1] > tm.contract[1] && dflt.stress[0] > tm.stress[0] && dflt.stress[1] > tm.stress[1]);
        Tier[] third2 = HomeLoan.tiers(CELL, house, RATE, third);
        boolean asTiers = true;
        for (int j = 0; j <= TOP; j++)
            asTiers &= Math.abs(tm.savings[j] - third2[j].savings()) <= 1e-12 * tm.savings[j] && Math.abs(tm.contract[j] - third2[j].contractPayment()) <= 1e-12 * tm.contract[j]
                    && Math.abs(tm.stress[j] - third2[j].stressPayment()) <= 1e-12 * tm.stress[j];
        check("...and each step's terms are those of tiers() under the same rules, to a trillionth", asTiers);
        check("the gds and tds of the terms are the rules' (the third step's minimum leaves them at the defaults)", tm.gds == third.gds() && tm.tds == third.tds());
        check("tier() keeps the down payment the caller names, under any minimum: only tiers() and the terms are held to it",
                HomeLoan.tier(CELL, house, RATE, HomeLoan.DOWN_TIERS[0], third).down() == HomeLoan.DOWN_TIERS[0]
                && HomeLoan.tier(CELL, house, RATE, HomeLoan.DOWN_TIERS[0], third).equals(HomeLoan.tier(CELL, house, RATE, HomeLoan.DOWN_TIERS[0])));
        for (int j = 0; j <= TOP; j++) {
            CreditRules r = rules(Dial.MIN_DOWN, HomeLoan.DOWN_TIERS[j]);
            int first = r.firstTier();
            boolean held = true, bought = false;
            for (Region region : HomeLoan.regions(thinCell, offers, RATE, r))
                for (int tier : region.tier) {
                    held &= tier == -1 || tier >= first;
                    bought |= tier == first;
                }
            check("under a minimum at the " + percent(HomeLoan.DOWN_TIERS[j]) + " step no region holds a step under it, and some region buys at it", held && bought);
        }
        Tier[] plain = HomeLoan.tiers(buyer(1, 1, 0, 0, 1), house, RATE);
        double thinNeed0 = plain[0].savings(), thinNeed1 = plain[1].savings();
        double needOf0 = plain[0].stressPayment() + hc.tax() + hc.heat() + HomeLoan.FEE_IN_GDS * hc.fee();
        Buyer thin = buyer(2 * needOf0 / HomeLoan.GDS, 1e12, 0, 0, (thinNeed0 + thinNeed1) / 2);
        CreditRules tenth = rules(Dial.MIN_DOWN, HomeLoan.DOWN_TIERS[1]);
        double massDefault = total(HomeLoan.regions(thin, List.of(house), RATE)), massTenth = total(HomeLoan.regions(thin, List.of(house), RATE, tenth));
        Tier[] tiersDefault = HomeLoan.tiers(thin, house, RATE), tiersTenth = HomeLoan.tiers(thin, house, RATE, tenth);
        check("fixture: the thin cell's savings mean sits between the " + percent(HomeLoan.DOWN_TIERS[0]) + " and the " + percent(HomeLoan.DOWN_TIERS[1])
                + " step's need, and the 5% step is within its income", thin.savingsMean() > thinNeed0 && thin.savingsMean() < thinNeed1 && tiersDefault[0].income() < 1);
        check("a cell whose thin tail can afford only the " + percent(HomeLoan.DOWN_TIERS[0]) + " step is a smaller share able to buy under a minimum at the "
                + percent(HomeLoan.DOWN_TIERS[1]) + " step (" + massTenth + " against " + massDefault + ")", massTenth < massDefault && massTenth > 0);
        close("...by exactly the households whose savings lie between the two steps' needs and whose income meets the first's",
                massDefault - massTenth, savingsShare(thin, tiersDefault[0].savings(), tiersDefault[1].savings()) * incomeShareAbove(thin, tiersDefault[0].income()), 1e-9);
        check("...each total is the closed form of its tiers", Math.abs(massDefault - single(thin, tiersDefault)) <= 1e-9 * massDefault
                && Math.abs(massTenth - single(thin, tiersTenth)) <= 1e-9 * massTenth);
        check("tiers() under the minimum has its step 0 bought as the first allowed step, tier() record for record",
                tiersTenth[0].equals(HomeLoan.tier(thin, house, RATE, HomeLoan.DOWN_TIERS[tenth.firstTier()], tenth)));
        boolean everyStep = true;
        for (int j = 0; j <= TOP; j++) {
            CreditRules r = rules(Dial.MIN_DOWN, HomeLoan.DOWN_TIERS[j]);
            Tier[] ts = HomeLoan.tiers(thin, house, RATE, r);
            for (int i = 0; i <= TOP; i++)
                everyStep &= ts[i].equals(HomeLoan.tier(thin, house, RATE, HomeLoan.DOWN_TIERS[Math.max(i, r.firstTier())], r)) && ts[i].down() >= HomeLoan.DOWN_TIERS[r.firstTier()];
        }
        check("...and so is every step under every minimum, none of them a down payment under it", everyStep);

        /* ---- e. the amortization ---- */
        System.out.println("   e. the amortization");
        int months = HomeLoan.SURCHARGE_PAST_MONTHS;
        CreditRules shortLoan = rules(Dial.AMORTIZATION, months), longest = rules(Dial.AMORTIZATION, Dial.AMORTIZATION.max), shortest = rules(Dial.AMORTIZATION, Dial.AMORTIZATION.min);
        check("fixture: the surcharge line is a setting the dial allows, a whole number of its steps from its minimum",
                months >= Dial.AMORTIZATION.min && months <= Dial.AMORTIZATION.max && shortLoan.amortizationMonths() == months
                && (months - Dial.AMORTIZATION.min) % Dial.AMORTIZATION.step == 0 && Dial.AMORTIZATION.initial == AM);
        boolean lowerAtLongest = true, higherAtShortest = true, loanLess = true;
        for (int j = 0; j <= TOP; j++) {
            double down = HomeLoan.DOWN_TIERS[j];
            Tier t = HomeLoan.tier(CELL, house, RATE, down, shortLoan), def = HomeLoan.tier(CELL, house, RATE, down);
            double base = house.price() * (1 - down);
            close("the " + percent(down) + " step over " + months + " months: the contract payment is the annuity of its loan over them",
                    t.contractPayment(), HomeLoan.payment(t.loan(), RATE, months), 1e-12);
            close("...its premium is the share for that amortization times the base loan", t.premium(), HomeLoan.premiumRate(down, months) * base, 1e-12);
            close("...which is the " + AM + " months' share less the surcharge when the loan is insured, and none when it is not",
                    HomeLoan.premiumRate(down, months), HomeLoan.premiumRate(down, AM) - (t.insured() ? HomeLoan.AMORTIZATION_SURCHARGE : 0), 1e-12);
            loanLess &= t.insured() ? t.loan() < def.loan() : t.loan() == def.loan();
            lowerAtLongest &= HomeLoan.tier(CELL, house, RATE, down, longest).contractPayment() < def.contractPayment();
            higherAtShortest &= HomeLoan.tier(CELL, house, RATE, down, shortest).contractPayment() > def.contractPayment();
        }
        check("...the loan is less for an insured step, its surcharge gone, and the same for the uninsured one", loanLess);
        check("at the dial's longest amortization every step's contract payment is lower than at the default", lowerAtLongest);
        check("...and at its shortest every step's is higher", higherAtShortest);
        Tier gShort = HomeLoan.tier(CELL, house, RATE, top, shortest), gLong = HomeLoan.tier(CELL, house, RATE, top, longest);
        check("...so the longer the amortization the less GDS and the less TDS ask, strictly: shortest, the default, longest",
                gShort.gdsIncome() > atInitial.gdsIncome() && atInitial.gdsIncome() > gLong.gdsIncome()
                && gShort.tdsIncome() > atInitial.tdsIncome() && atInitial.tdsIncome() > gLong.tdsIncome());
        HomeLoan.Terms asShort = new HomeLoan.Terms(house.price(), RATE, shortLoan);
        Tier[] shortTiers = HomeLoan.tiers(CELL, house, RATE, shortLoan);
        boolean termsShort = true;
        for (int j = 0; j <= TOP; j++)
            termsShort &= Math.abs(asShort.contract[j] - shortTiers[j].contractPayment()) <= 1e-12 * asShort.contract[j]
                    && Math.abs(asShort.stress[j] - shortTiers[j].stressPayment()) <= 1e-12 * asShort.stress[j] && asShort.savings[j] == shortTiers[j].savings();
        check("the terms under " + months + " months are each step's tier's: the payments over them, the savings the same", termsShort);
        check("...the amortization moves no share: the terms' GDS and TDS are the defaults", asShort.gds == HomeLoan.GDS && asShort.tds == HomeLoan.TDS);

        /* ---- g. each moves its own terms and no other's ---- */
        System.out.println("   g. each rule moves its own terms and no other's");
        for (Dial card : new Dial[] {Dial.CARD_RATE_CAP, Dial.CARD_MINIMUM}) {
            CreditRules r = rules(card, card.max);
            boolean none = sameTerms(new HomeLoan.Terms(house.price(), RATE), new HomeLoan.Terms(house.price(), RATE, r));
            for (Buyer b : cells) none &= java.util.Arrays.equals(HomeLoan.tiers(b, house, RATE), HomeLoan.tiers(b, house, RATE, r))
                    && sameRegionLists(HomeLoan.regions(b, offers, RATE), HomeLoan.regions(b, offers, RATE, r))
                    && HomeLoan.reachable(b, house, RATE) == HomeLoan.reachable(b, house, RATE, r);
            check("the card's " + card.label.toLowerCase() + " at its most moves no home loan term, tier or region, to the bit", none);
        }
        HomeLoan.Terms home = new HomeLoan.Terms(house.price(), RATE);
        HomeLoan.Terms byStress = new HomeLoan.Terms(house.price(), RATE, stressMax), byGds = new HomeLoan.Terms(house.price(), RATE, rules(Dial.GDS, Dial.GDS.max));
        HomeLoan.Terms byTds = new HomeLoan.Terms(house.price(), RATE, rules(Dial.TDS, Dial.TDS.max)), byAmortization = new HomeLoan.Terms(house.price(), RATE, longest);
        boolean stressOnly = sameBits(home.savings, byStress.savings) && sameBits(home.contract, byStress.contract) && sameBit(home.gds, byStress.gds) && sameBit(home.tds, byStress.tds);
        boolean gdsOnlyTerms = sameBits(home.savings, byGds.savings) && sameBits(home.contract, byGds.contract) && sameBits(home.stress, byGds.stress) && home.gds != byGds.gds && sameBit(home.tds, byGds.tds);
        boolean tdsOnlyTerms = sameBits(home.savings, byTds.savings) && sameBits(home.contract, byTds.contract) && sameBits(home.stress, byTds.stress) && sameBit(home.gds, byTds.gds) && home.tds != byTds.tds;
        boolean amortizationOnly = sameBits(home.savings, byAmortization.savings) && sameBit(home.gds, byAmortization.gds) && sameBit(home.tds, byAmortization.tds);
        for (int j = 0; j <= TOP; j++) {
            stressOnly &= byStress.stress[j] > home.stress[j];
            amortizationOnly &= byAmortization.contract[j] < home.contract[j] && byAmortization.stress[j] < home.stress[j];
        }
        check("the stress test at its most moves the stress payments and nothing else of the terms: the savings, the contract payments and the shares stand", stressOnly);
        check("GDS at its widest moves the GDS share and nothing else of the terms", gdsOnlyTerms);
        check("TDS at its widest moves the TDS share and nothing else of the terms", tdsOnlyTerms);
        check("the amortization at its longest moves both payments, lower, and the savings and the shares not at all", amortizationOnly);

        lendingRulesLive();
    }

    /** f: a played market under every rule moved, the books of section 26's live months kept, and what the rules say of the loans it made. */
    static void lendingRulesLive() {
        System.out.println("   f. a played market under every rule moved");
        Game g = ParkingCheck.city("ho4-credit-live");
        CreditRules rules = g.getBank().credit();
        movedRules(rules, HomeLoan.DOWN_TIERS[1]);
        boolean moved = true;
        for (Dial dial : Dial.values()) moved &= rules.get(dial) != dial.initial;
        check("fixture: every rule is off its default before the first month, TDS not under GDS, the minimum at the second step and the amortization at the surcharge line",
                moved && rules.tds() >= rules.gds() && rules.firstTier() == 1 && rules.amortizationMonths() == HomeLoan.SURCHARGE_PAST_MONTHS
                && rules.stressAdd() > HomeLoan.STRESS_ADD && rules.gds() < HomeLoan.GDS && rules.tds() < HomeLoan.TDS);
        g.getCohorts().migrate(450);
        HomeMarket hm = marketOf(g);
        HouseholdBalance hb = g.getHouseholdBalance();
        HousingInventory inv = invOf(g);
        Bank bank = g.getBank();
        var re = g.getSectors().realEstate();
        HomeContracts contracts = hb.homeContracts();
        int[] firstContract = {contracts.next(false), contracts.next(true)};
        double gap0 = 0;
        for (int w = 0; w < 2; w++) {
            ParkingCheck.play(g, 0);
            double off = 0;
            for (HousingInventory.Stock st : inv.stock()) off = Math.max(off, Math.abs(inv.owned(st.key(), HH_OWNER) - positionHomes(g, st.key())));
            gap0 = Math.max(gap0, off);
        }
        // the fixture CAUSES the condition that lists homes (the quote above the lender's value) and the one that lets a cell buy (its savings)
        HomeMarket.Snapshot s = hm.snapshot();
        double cheapest = Double.MAX_VALUE;
        for (HomeMarket.ClassRow r : s.classes) if (r.quote > 0) { cheapest = Math.min(cheapest, r.quote); r.quote *= 1.3; }
        check("fixture: the market has struck its quotes by the second month (" + s.classes.size() + " classes, cheapest " + cheapest + ")", s.classes.size() > 0 && cheapest < Double.MAX_VALUE);
        hm.restore(s);
        Household buyer = null;
        for (Household c : hb.cells()) if (c instanceof WorkingHousehold && c.households() > (buyer == null ? 0 : buyer.households())) buyer = c;
        check("fixture: a working cell has households to buy", buyer != null && buyer.households() > 0);
        hb.receiveCash(buyer.key(), buyer.households() * 6 * cheapest);
        double everOwned = 0, everBilled = 0, everPaid = 0, everLent = 0, everClosed = 0, everDown = 0, everGross = 0, thinnest = Double.MAX_VALUE, bookGap0 = bookGap(g), worstBook = 0;
        int closingMonths = 0;
        boolean titles = true, conservedBills = true, recipients = true, cells = true, accounts = true;
        budgetGap = homeRevenue = homeClaimed = billsTax = forcedTax = closingTax = homePremiums = 0;
        bridgeGap = earnedGap = 0;
        homeLineOnBridge = false;
        for (int m = 1; m <= 12; m++) {
            ParkingCheck.play(g, 0);
            String when = "month " + g.getMonth();
            audited(g, when);
            budgeted(g, hm);
            double owned = positionHomes(g, null);
            double billed = hb.homeBillsBilled(), paid = hb.homeBillsPaid(), unpaid = hb.homeBillsUnpaid();
            double closed = hm.closedHomes(0) + hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3) + hm.closedHomes(4);
            everOwned = Math.max(everOwned, owned);
            everBilled += billed; everPaid += paid; everLent += hm.flow(HomeMarket.LOANS_ADVANCED); everClosed += closed;
            double worst = 0;
            for (HousingInventory.Stock st : inv.stock()) worst = Math.max(worst, Math.abs(inv.owned(st.key(), HH_OWNER) - positionHomes(g, st.key())));
            titles &= worst <= gap0 + 1e-9 * Math.max(1, owned);
            conservedBills &= near(billed, paid + unpaid);
            double fees = 0, accountPaid = 0;
            for (HomeMarket.Account a : hm.accounts()) { fees += a.received; accountPaid += a.paid; }
            recipients &= near(bank.getHomeRepaid(), hb.homeBillsPrincipal() + hm.flow(HomeMarket.CLAIM_PRINCIPAL))
                    && near(bank.getHomeInterest(), hb.homeBillsInterest() + hm.flow(HomeMarket.CLAIM_INTEREST))
                    && near(bank.getHomeLent(), hm.flow(HomeMarket.LOANS_ADVANCED));
            double upkeep = re.pending().upkeepSold, expectUpkeep = hb.homeBillsCosts() + accountPaid + hm.flow(HomeMarket.CLAIM_COSTS);
            accounts &= near(fees, hb.homeBillsFeesTotal()) && upkeep + 1e-9 >= expectUpkeep;
            for (Household c : hb.cells()) cells &= c.owners() <= 1 + 1e-9 && c.households() >= 0 && Double.isFinite(c.savings());
            worstBook = Math.max(worstBook, Math.abs(bookGap(g) - bookGap0));
            // what the households put down this month, over what the homes they bought were worth: a loan, its down payment less its premium, is the home's whole price
            double down = hm.flow(HomeMarket.DOWN_PAYMENTS), gross = hm.flow(HomeMarket.LOANS_ADVANCED) + down - hm.flow(HomeMarket.PREMIUMS);
            if (gross > 0) { closingMonths++; thinnest = Math.min(thinnest, down / gross); everDown += down; everGross += gross; }
            System.out.printf("   %s: owned %.4f homes, bought %.4f, put down %.4g of %.4g, billed %.4g paid %.4g unpaid %.4g, bank lent %.4g repaid %.4g%n",
                    when, owned, closed, down, gross, billed, paid, unpaid, hm.flow(HomeMarket.LOANS_ADVANCED), bank.getHomeRepaid());
        }
        check("homes did close under the moved rules: households came to own homes (" + everOwned + ") with loans advanced (" + everLent + ") in " + closingMonths + " months", everOwned > 0 && everLent > 0 && everClosed > 0 && closingMonths > 0);
        check("...the bills were billed and paid (" + everBilled + " billed, " + everPaid + " paid)", everBilled > 0 && everPaid > 0);
        check("the titles households hold equal the cells' positions' homes times their households, in every class, every month, to the gap the village's own earlier months left (" + gap0 + " homes)", titles && gap0 < 1e-3);
        check("every month the owners' bills were paid or unpaid, nothing else (billed = paid + unpaid)", conservedBills);
        check("...the bank received exactly the principal and interest the households paid and a sale's claims, and lent what was advanced", recipients);
        check("...the common accounts received exactly the fees paid, and Real Estate booked at least the costs (and the accounts' payments) as upkeep sold", accounts);
        check("...no cell has more owners than households, or a saving that is not finite", cells);
        check("...and the bank's book of home mortgages is what the households and the sellers owe, as it was (off by " + worstBook + " at most)", worstBook <= 1e-6 * Math.max(1, bank.getHomeMortgageBook()));
        check("the budget has what the owners paid, every month of it: the property tax, the closing tax, the premiums and the claims (" + homeRevenue + " in, " + homeClaimed
                + " out, off by " + budgetGap + " at most)", homeRevenue > 0 && budgetGap <= 1e-9 * Math.max(1, homeRevenue));
        check("...and foots: nothing between the budget and the cash but the journal's other lines (" + bridgeGap + "), and nothing between EARNED and the budget (" + earnedGap
                + ")", bridgeGap <= MoneyAudit.CENT && earnedGap <= MoneyAudit.CENT && !homeLineOnBridge);
        check("no month's closings put down less than the city's minimum: the month's down payments over its homes' worth (the loans and the down payments, less the premiums) is at least "
                + percent(rules.minDown()) + " in every month that closed (the thinnest " + thinnest + ", " + everDown + " of " + everGross + " in all; these buyers are rich, the thin cities below cause the minimum to bind)",
                closingMonths > 0 && thinnest >= rules.minDown() - 1e-12 && everDown / everGross >= rules.minDown() - 1e-12);
        boolean everyAmortization = true;
        int opened = 0;
        for (int kind = 0; kind < 2; kind++)
            for (HomeContracts.Contract c : contracts.of(kind == 1)) if (c.id >= firstContract[kind]) {
                opened++;
                everyAmortization &= c.amortization == HomeLoan.SURCHARGE_PAST_MONTHS;
            }
        check("every home loan contract the city opened under the moved rules (" + opened + ") was struck over their amortization, " + HomeLoan.SURCHARGE_PAST_MONTHS + " months", opened > 0 && everyAmortization);
        check("...and the rules stand as they were set: no month moved one", rules.amortizationMonths() == HomeLoan.SURCHARGE_PAST_MONTHS && rules.firstTier() == 1
                && rules.stressAdd() == Dial.STRESS_ADD.initial + 2 * Dial.STRESS_ADD.step && rules.gds() == Dial.GDS.initial - 4 * Dial.GDS.step && rules.tds() == Dial.TDS.initial - 4 * Dial.TDS.step);
        lendingMinimumBinds();
    }

    /** Every rule moved off its default by whole steps inside its range, the minimum down payment as given (the premise of f). */
    static void movedRules(CreditRules rules, double minDown) {
        rules.set(Dial.CARD_RATE_CAP, Dial.CARD_RATE_CAP.initial - Dial.CARD_RATE_CAP.step);
        rules.set(Dial.CARD_MINIMUM, Dial.CARD_MINIMUM.initial + Dial.CARD_MINIMUM.step);
        rules.set(Dial.STRESS_ADD, Dial.STRESS_ADD.initial + 2 * Dial.STRESS_ADD.step);
        rules.set(Dial.GDS, Dial.GDS.initial - 4 * Dial.GDS.step);
        rules.set(Dial.TDS, Dial.TDS.initial - 4 * Dial.TDS.step);
        rules.set(Dial.MIN_DOWN, minDown);
        rules.set(Dial.AMORTIZATION, HomeLoan.SURCHARGE_PAST_MONTHS);
        rules.set(Dial.RETENTION, Dial.RETENTION.initial + Dial.RETENTION.step);      // LP1's: a bank that sells keeps a tenth of each loan
    }

    /**
     * Twelve months of section 26's live city under the moved rules and the minimum down payment given, every household with nothing saved at the start of each month
     * (struck again before each month) so that what a household can put down is what the month saves, and the lowest steps are the ones it reaches: what was put down of what
     * the homes were worth (the loans and the down payments, less the premiums), as {the thinnest month's share, the twelve months', the months
     * that closed, the homes bought, the cheapest quote}.
     */
    static double[] thinCityDown(String label, double minDown) {
        Game g = ParkingCheck.city(label);
        movedRules(g.getBank().credit(), minDown);
        g.getCohorts().migrate(450);
        HomeMarket hm = marketOf(g);
        HouseholdBalance hb = g.getHouseholdBalance();
        for (int w = 0; w < 2; w++) ParkingCheck.play(g, 0);
        HomeMarket.Snapshot s = hm.snapshot();
        double cheapest = Double.MAX_VALUE;
        for (HomeMarket.ClassRow r : s.classes) if (r.quote > 0) { cheapest = Math.min(cheapest, r.quote); r.quote *= 1.3; }
        hm.restore(s);
        double thinnest = Double.MAX_VALUE, down = 0, gross = 0, bought = 0;
        int closing = 0;
        for (int m = 1; m <= 12; m++) {
            for (Household c : hb.cells()) c.savings = 0;
            ParkingCheck.play(g, 0);
            double monthDown = hm.flow(HomeMarket.DOWN_PAYMENTS), monthGross = hm.flow(HomeMarket.LOANS_ADVANCED) + monthDown - hm.flow(HomeMarket.PREMIUMS);
            bought += hm.closedHomes(0) + hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3) + hm.closedHomes(4);
            if (monthGross > 0) { closing++; thinnest = Math.min(thinnest, monthDown / monthGross); down += monthDown; gross += monthGross; }
            System.out.printf("   %s, month %d: put down %.4g of %.4g%n", label, g.getMonth(), monthDown, monthGross);
        }
        return new double[] {thinnest, gross > 0 ? down / gross : 0, closing, bought, cheapest};
    }

    /** f, the minimum down payment caused: in a city of households with nothing saved the households put down less than the minimum unless it is held, and held, they put down no less. */
    static void lendingMinimumBinds() {
        System.out.println("   f. ...and the minimum down payment, caused: a city of households with nothing saved under the moved rules, with and without the minimum");
        double held = HomeLoan.DOWN_TIERS[1];
        double[] without = thinCityDown("ho4-credit-thin-free", HomeLoan.MIN_DOWN), with = thinCityDown("ho4-credit-thin-held", held);
        check("fixture: homes close in the city with nothing saved under the moved rules, with the minimum at the dial's lowest (" + without[2] + " months, " + without[3] + " homes) and at the "
                + percent(held) + " step (" + with[2] + " months, " + with[3] + " homes)", without[2] > 0 && with[2] > 0 && without[3] > 0 && with[3] > 0
                && without[4] < Double.MAX_VALUE && with[4] < Double.MAX_VALUE);
        check("fixture: with the minimum at the dial's lowest a month's households put down under the " + percent(held) + " step's share (the thinnest month " + without[0]
                + ", " + without[1] + " of all): the condition the minimum is for", without[0] < held);
        check("no month's closings put down less than a minimum at the " + percent(held) + " step, in the same city (the thinnest month " + with[0] + ", " + with[1] + " of all)",
                with[2] > 0 && with[0] >= held - 1e-12 && with[1] >= held - 1e-12);
    }
}
