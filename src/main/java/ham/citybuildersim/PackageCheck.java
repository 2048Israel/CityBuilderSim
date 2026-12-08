package ham.citybuildersim;

/**
 * Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1).
 * WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment; a package sells a month's
 * loans to a buyer for a price (spec-credit-housing.md 2.5), and the price, the appetite and every dollar that
 * moves with a sale must be the study's and must close.
 * What this has to prove:
 * 1. part 1's prices to the cent (packages.py, out/packages.txt);
 * 2. a pass-through's cash sums to its loans';
 * 3. insured losses land on the treasury;
 * 4. laxity raises defaults by LAX_PD x lambda;
 * 5. buyers stop past half over their reference;
 * 6. the money: a sale, the servicing, the buyers' cash and the losses each on one line, the audit closed, the
 *    bank's book and capital the same across a sale but for what it books;
 * 7. saves.
 */
public final class PackageCheck {
    static int fails;
    static void check(String label, boolean pass) {
        System.out.println((pass ? "OK   " : "FAIL ") + label); if (!pass) fails++;
    }
    static void close(String label, double got, double want, double tolerance) {
        check(label + " (" + got + "; expected " + want + ")", Math.abs(got - want) <= tolerance);
    }
    static boolean refused(Runnable call) {
        try { call.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    /** A five-year mortgage package at part 1's terms: coupon 4.55%, 25-year amortization, 60-month term. */
    static LoanPackage.Flows mortgages(double cpr, double cdr, double recovery) {
        return LoanPackage.cashFlows(0.0455, LoanPackage.SERVICING_MORTGAGE, 60, cpr, cdr, recovery, 100, 300);
    }
    /** A card pool at part 1b's terms: 21%, a 6-month amortization, 24 months. */
    static LoanPackage.Flows cards(double cdr) {
        return LoanPackage.cashFlows(0.21, LoanPackage.SERVICING_CARDS, LoanPackage.CARD_LIFE, LoanPackage.CARD_CPR, cdr,
                LoanPackage.CARD_RECOVERY, 100, LoanPackage.CARD_AMORTIZATION);
    }

    /** The study's prices (out/packages.txt, typed): rows by buyer yield, columns CDR 0, 0.3, 1, 3%. */
    static void prices() {
        System.out.println("--- 1. part 1's prices to the cent ---");
        double[] yields = {0.035, 0.0405, 0.045, 0.055};
        double[] cdrs = {0.0, 0.003, 0.01, 0.03};
        double[][] table = {
            {102.87, 102.58, 101.91, 100.10},
            {100.89, 100.61, 99.98, 98.27},
            {99.30, 99.04, 98.44, 96.80},
            {95.88, 95.65, 95.11, 93.65}};
        for (int i = 0; i < yields.length; i++) {
            for (int j = 0; j < cdrs.length; j++) {
                double got = LoanPackage.price(mortgages(LoanPackage.PREPAY_CPR, cdrs[j], LoanPackage.RECOVERY).cash(), yields[i]);
                close("mortgages at a yield of " + yields[i] + " and CDR " + cdrs[j], got, table[i][j], 0.005);
            }
        }
        double[] cprs = {0, LoanPackage.PREPAY_CPR, 0.20};
        double[] byCpr = {100.74, 100.61, 100.46};
        for (int i = 0; i < cprs.length; i++) {
            double got = LoanPackage.price(mortgages(cprs[i], 0.003, LoanPackage.RECOVERY).cash(), 0.0405);
            close("prepayment at CPR " + cprs[i] + ", a 4.05% yield and CDR 0.3%", got, byCpr[i], 0.005);
        }
        double[] cardCdrs = {0.04, 0.08, 0.15};
        double[] at6 = {101.99, 101.09, 99.44};
        double[] at9 = {101.32, 100.43, 98.80};
        for (int i = 0; i < cardCdrs.length; i++) {
            double[] cash = cards(cardCdrs[i]).cash();
            close("cards at CDR " + cardCdrs[i] + ", a 6% yield", LoanPackage.price(cash, 0.06), at6[i], 0.005);
            close("cards at CDR " + cardCdrs[i] + ", a 9% yield", LoanPackage.price(cash, 0.09), at9[i], 0.005);
        }
        double insured = LoanPackage.price(mortgages(LoanPackage.PREPAY_CPR, 0.01, LoanPackage.recovery(LoanPackage.Kind.INSURED)).cash(), 0.0405);
        double uninsured = LoanPackage.price(mortgages(LoanPackage.PREPAY_CPR, 0.01, LoanPackage.recovery(LoanPackage.Kind.UNINSURED)).cash(), 0.0405);
        check("an insured package prices higher than the same uninsured one at CDR 1% (" + insured + " over " + uninsured + ")", insured > uninsured);
        check("the city's guarantee recovers a default at par and a card default almost nothing",
                LoanPackage.recovery(LoanPackage.Kind.INSURED) == 1.0
                && LoanPackage.recovery(LoanPackage.Kind.UNINSURED) == LoanPackage.RECOVERY
                && LoanPackage.recovery(LoanPackage.Kind.CARDS) == LoanPackage.CARD_RECOVERY);
        LoanPackage.Flows study = mortgages(LoanPackage.PREPAY_CPR, 0.003, LoanPackage.RECOVERY);
        double life = LoanPackage.averageLifeMonths(study.principal());
        check("the 4.05% CDR 0.3% package's average life is between 30 and 60 months (" + life + ")", life > 30 && life < 60);
        double repaid = 0;
        for (double p : study.principal()) repaid += p;
        close("a package's principal falls by the whole of its balance", repaid, 100, 1e-9);
        check("a package of no principal has no average life", LoanPackage.averageLifeMonths(new double[0]) == 0);
        check("a non-finite or negative input is refused",
                refused(() -> LoanPackage.cashFlows(Double.NaN, 0.0025, 60, 0.08, 0.003, 0.75, 100, 300))
                && refused(() -> LoanPackage.cashFlows(0.0455, 0.0025, 60, 0.08, 0.003, 0.75, -1, 300))
                && refused(() -> LoanPackage.cashFlows(0.0455, 0.0025, 60, 0.08, -0.003, 0.75, 100, 300))
                && refused(() -> LoanPackage.cashFlows(0.0455, 0.0025, 60, 0.08, 1.5, 0.75, 100, 300))
                && refused(() -> LoanPackage.price(study.cash(), Double.POSITIVE_INFINITY))
                && refused(() -> LoanPackage.price(study.cash(), -0.01))
                && refused(() -> LoanPackage.averageLifeMonths(new double[]{1, Double.NaN})));
    }

    /** The buyers' rule: all of an offer while defaults are within PAY_LESS of the reference, none from STAY_AWAY. */
    static void appetite() {
        System.out.println("--- 5. buyers stop past half over their reference (the rule) ---");
        double ref = 0.01, middle = (LoanPackage.PAY_LESS + LoanPackage.STAY_AWAY) / 2;
        close("appetite is 1 at the reference", LoanPackage.appetite(ref, ref), 1, 1e-12);
        close("appetite is 1 below the reference", LoanPackage.appetite(0, ref), 1, 1e-12);
        close("appetite is 1 at PAY_LESS x the reference", LoanPackage.appetite(LoanPackage.PAY_LESS * ref, ref), 1, 1e-12);
        close("appetite is half halfway from PAY_LESS to STAY_AWAY", LoanPackage.appetite(middle * ref, ref), 0.5, 1e-12);
        close("appetite is 0 at STAY_AWAY x the reference", LoanPackage.appetite(LoanPackage.STAY_AWAY * ref, ref), 0, 1e-12);
        close("appetite is 0 past STAY_AWAY x the reference", LoanPackage.appetite(2 * LoanPackage.STAY_AWAY * ref, ref), 0, 0);
        double floor = LoanPackage.REFERENCE_FLOOR, between = middle * floor;
        close("a reference of 0 reads as REFERENCE_FLOOR", LoanPackage.appetite(between, 0), LoanPackage.appetite(between, floor), 0);
        close("a reference of 0 reads as REFERENCE_FLOOR, half at its middle", LoanPackage.appetite(between, 0), 0.5, 1e-12);
        close("a city that has seen no defaults and expects none is sold to in full", LoanPackage.appetite(0, 0), 1, 0);
        boolean falling = true; double last = 1;
        for (int i = 0; i <= 400; i++) {
            double a = LoanPackage.appetite(ref * i * 0.01, ref);
            if (a > last + 1e-12 || a < 0 || a > 1) falling = false;
            last = a;
        }
        check("appetite never rises as the expected defaults do, and stays within 0 and 1", falling);
        check("a non-finite or negative appetite input is refused",
                refused(() -> LoanPackage.appetite(Double.NaN, 0.01)) && refused(() -> LoanPackage.appetite(0.01, -1)));
    }

    public static void main(String[] args) {
        prices();
        // sections 2-4, 6, 7: the model slices
        appetite();
        System.out.println("PackageCheck: " + fails + " failures");
        System.exit(fails == 0 ? 0 : 1);
    }
}
