package ham.citybuildersim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /** Held a good deal under the audit's cent: a cent of this village's thousands (MoneyAudit.CENT) is more than one of its packages' whole payment, and these sums are exact to rounding. */
    static final double TIGHT = 1e-9;

    /** How far two sums of money of about these sizes may miss: TIGHT, or a part in a trillion of their size, where that is more; always inside the audit's cent. */
    static double tol(double... sizes) {
        double s = 0;
        for (double x : sizes) s += Math.abs(x);
        return Math.min(MoneyAudit.CENT, MoneyAudit.tolerance(TIGHT, s));
    }

    /** A mortgage package's contract as the month finds it, or null (a card package has none; a contract repaid, or another month's under a used-again id, is gone). */
    static HomeContracts.Contract contractOf(HomeContracts contracts, LoanPackage.Sold p) {
        if (p.kind == LoanPackage.Kind.CARDS) return null;
        HomeContracts.Contract c = contracts.get(p.kind == LoanPackage.Kind.INSURED, p.contract);
        return c == null || c.month != p.month ? null : c;
    }

    /** One played month, read before and after: the bank's book of packages, its lines, the buyers' and the home market's tallies, the treasury's claims and the audit's residual. */
    static final class Month {
        int number;
        LoanPackage.Book was, now;
        /** By package id: its contract's level payment per dollar first lent as the month opened, and what a dollar first lent owed when it closed (NaN: no contract). */
        final Map<Integer, Double> pays = new HashMap<>(), owesAfter = new HashMap<>();
        final Map<Integer, LoanPackage.Sold> after = new HashMap<>();
        int dropped, droppedMortgages;
        /** What the packages dropped in the month held (their balance and claim on the pool as it opened). */
        double droppedHeld;
        double equity1, opening, income, capital;
        double gains, servicing, passedInterest, passedLosses;
        double fundBought, fundInterest, fundPrincipal, fundLosses, abroadBought, abroadInterest, abroadPrincipal, abroadLosses;
        double lossInsured, claimsPaid, journal;
        /** The home market's, by home kind (uninsured 0, insured 1): the loans taken in, the defaults among them, the loans written off, and the pool as the month left it. */
        final double[] intake = new double[2], defaults = new double[2], written = new double[2], poolNow = new double[2], collected = new double[2];
        /** The packages paid off and dropped in the month, as they stood when it opened. */
        final List<LoanPackage.Sold> ended = new ArrayList<>();
        double residual, auditSize;

        /** Plays one month, the fund paid into and ordering packages first when `order` (as the selling city's months do), and reads what it did. */
        Month(Game g, boolean order) {
            Bank bank = g.getBank();
            if (order) SaveFileCheck.quietly(() -> { g.fundPayIn(1e12); g.fundBuyPackages(g.getFund().getCash()); });
            was = bank.packages().forSave();
            HomeContracts contracts = g.getHouseholdBalance().homeContracts();
            for (LoanPackage.Sold p : was.live) {
                HomeContracts.Contract c = contractOf(contracts, p);
                pays.put(p.id, c == null ? Double.NaN : c.pays);
            }
            ParkingCheck.play(g, 0);
            number = g.getMonth();
            now = bank.packages().forSave();
            for (LoanPackage.Sold q : now.live) after.put(q.id, q);
            for (LoanPackage.Sold p : was.live) {
                if (!after.containsKey(p.id)) {
                    dropped++; droppedHeld += p.balance + p.inMarket; ended.add(p);
                    if (p.kind != LoanPackage.Kind.CARDS) droppedMortgages++;
                    System.out.printf("   ended in month %d: %s package %d of %s, balance %.6f, in the pool %.6f, term left %d%n", number, p.kind, p.id, p.buyer, p.balance, p.inMarket, p.termLeft);
                }
                HomeContracts.Contract c = contractOf(contracts, p);
                owesAfter.put(p.id, c == null ? Double.NaN : c.owes);
            }
            equity1 = bank.equity(); opening = bank.getOpeningEquity(); income = bank.getNetIncome(); capital = BankCheck.capitalMoved(bank);
            gains = bank.thisMonth(Bank.Line.PACKAGE_GAINS); servicing = bank.thisMonth(Bank.Line.SERVICING);
            passedInterest = bank.thisMonth(Bank.Line.PASSED_INTEREST); passedLosses = bank.thisMonth(Bank.Line.PASSED_LOSSES);
            TreasuryFund fund = g.getFund();
            ForeignAccounts abroad = g.getForeignAccounts();
            fundBought = fund.getMonthPackagesBought(); fundInterest = fund.getMonthPackageInterest();
            fundPrincipal = fund.getMonthPackagePrincipal(); fundLosses = fund.getMonthPackageLosses();
            abroadBought = abroad.getPackagesBought(); abroadInterest = abroad.getPackageInterest();
            abroadPrincipal = abroad.getPackagePrincipal(); abroadLosses = abroad.getPackageLosses();
            HomeMarket hm = HomeMarketCheck.marketOf(g);
            for (int k = 0; k < 2; k++) {
                boolean insured = k == 1;
                intake[k] = hm.intake(insured); defaults[k] = hm.defaults(insured); written[k] = hm.writtenOff(insured); poolNow[k] = hm.cohortLoans(insured);
                collected[k] = hm.interestCollected(insured);
            }
            lossInsured = hm.flow(HomeMarket.LOSS_INSURED);
            claimsPaid = bank.getInsuranceClaims();
            for (TreasuryJournal.Entry e : g.getTreasuryJournalBook().lastMonth()) if (TreasuryJournal.HOME_CLAIMS.equals(e.label())) journal -= e.amount();
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            residual = audit.residual;
            auditSize = Math.abs(audit.before) + Math.abs(audit.after) + audit.inflows + audit.outflows;
        }

        /** Whether no package was paid off and dropped in the month (a dropped package's last cash is in the month's tallies and in no record left to read). */
        boolean noneDropped() { return dropped == 0; }

        /**
         * What the card packages that ended in the month were paid (interest - servicing + principal) and bore, as a buyer's: no record of their last
         * month is left. A card package is paid its share of the card book's interest and bears its share of its charge-offs, in proportion to its
         * balance (the rates are read off the card package that lived on with the most), is charged the servicing on it (a year's SERVICING_CARDS over 12),
         * and what it held that was not borne is paid (the term's end, or under a cent left, buys the rest back at par). NaN where no card package lived on.
         */
        double[] ended(LoanPackage.Buyer buyer) {
            LoanPackage.Sold best = null;
            for (LoanPackage.Sold p : was.live) if (p.kind == LoanPackage.Kind.CARDS && after.containsKey(p.id) && (best == null || p.balance > best.balance)) best = p;
            double cash = 0, losses = 0;
            if (best == null) return new double[] {ended.isEmpty() ? 0 : Double.NaN, ended.isEmpty() ? 0 : Double.NaN};
            LoanPackage.Sold q = after.get(best.id);
            double interest = (q.interest - best.interest) / best.balance, borne = (q.losses - best.losses) / best.balance;
            for (LoanPackage.Sold p : ended) {
                if (p.buyer != buyer || p.kind != LoanPackage.Kind.CARDS) continue;
                cash += p.balance * (interest - LoanPackage.servicing(LoanPackage.Kind.CARDS) / 12 + 1 - borne);
                losses += p.balance * borne;
            }
            return new double[] {cash, losses};
        }

        /** A mortgage package that went through the month on its contract alone: still live, its contract still owing, its term not ending in it. */
        boolean plain(LoanPackage.Sold p) {
            Double owes = owesAfter.get(p.id);
            return p.kind != LoanPackage.Kind.CARDS && after.containsKey(p.id) && owes != null && !owes.isNaN() && p.termLeft > 1;
        }

        /** The package's claim on the home market's pool as the month's pool step found it: what it had there, and what of its loans left their contract in the month, at what a dollar then owed. */
        double claim(LoanPackage.Sold p) {
            Double owes = owesAfter.get(p.id);
            LoanPackage.Sold q = after.get(p.id);
            if (q == null || owes == null || owes.isNaN()) return p.inMarket;
            return p.inMarket + Math.max(0, p.lent - q.lent) * owes;
        }

        /** The pool of a kind the step shared: the loans for sale it was left, and what came in; and what the month's sales of them settled. */
        double pool(boolean insured) { return was.marketBefore[insured ? 1 : 0] + intake[insured ? 1 : 0]; }
        double settled(boolean insured) { return Math.max(0, pool(insured) - poolNow[insured ? 1 : 0]); }

        /** The share of the pool of its kind a package's claim is. */
        double share(LoanPackage.Sold p) {
            boolean insured = p.kind == LoanPackage.Kind.INSURED;
            double claims = 0;
            for (LoanPackage.Sold r : was.live) if (r.kind == p.kind) claims += claim(r);
            double before = pool(insured);
            return before > 0 && claims > 0 ? claim(p) / Math.max(before, claims) : 0;
        }

        /** What a plain package was paid in the month out of the pool: its principal, less the scheduled part (its dollars first lent times what a dollar first lent stopped owing). */
        double poolPrincipal(LoanPackage.Sold p) {
            LoanPackage.Sold q = after.get(p.id);
            return q.principal - p.principal - p.lent * (p.owes - owesAfter.get(p.id));
        }

        /** The losses all the live packages bore in the month, of a kind or (null) all. */
        double lossesBorne(LoanPackage.Kind kind) {
            double s = 0;
            for (LoanPackage.Sold p : was.live) {
                LoanPackage.Sold q = after.get(p.id);
                if (q != null && (kind == null || p.kind == kind)) s += q.losses - p.losses;
            }
            return s;
        }
    }

    /** Every household's homes in arrears, in full: what defaults is the share of them that the market takes (HomeMarket.DEFAULT_RATE). */
    static void fallBehind(Game g) {
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet())
                if (!e.getKey().lost()) e.getValue().behind = e.getValue().homes;
    }

    /** The prices of every class of home fall to this share of what they were. */
    static void crash(Game g, double to) {
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) r.quote *= to;
        hm.restore(s);
    }

    /** Section 2: what the buyers are paid is what the loans pay. `g` is a city whose bank is not played on after. */
    static void passThrough(List<Month> months, Game g) {
        System.out.println("--- 2. a pass-through's cash sums to its loans' ---");
        double cent = MoneyAudit.CENT;
        // (a) a package's month: the interest and principal its contract schedules on its dollars first lent are what a dollar first lent pays, so the gross
        // interest plus principal it was paid, less what the pool paid it for loans that left the contract, is its dollars first lent times the level payment
        int[] n = new int[2], unclaimed = new int[2];
        double[] worst = new double[2];
        boolean[] ok = {true, true};
        for (Month m : months) for (LoanPackage.Sold p : m.was.live) {
            if (!m.plain(p)) continue;
            LoanPackage.Sold q = m.after.get(p.id);
            int k = p.kind == LoanPackage.Kind.INSURED ? 1 : 0;
            double fromPool = m.claim(p) - q.inMarket - (q.losses - p.losses) + m.share(p) * m.collected[k];     // its pool principal (what its claim fell by, less the losses) and its share of the interest the sales collected
            double want = p.lent * m.pays.get(p.id), got = q.interest - p.interest + q.principal - p.principal - fromPool;
            n[k]++;
            if (m.claim(p) == 0 && q.inMarket == 0) unclaimed[k]++;
            worst[k] = Math.max(worst[k], Math.abs(got - want));
            ok[k] &= Math.abs(got - want) <= tol(want, got);
        }
        check("fixture: " + n[0] + " uninsured and " + n[1] + " insured package-months over " + months.size() + " months, of which " + unclaimed[0] + " and " + unclaimed[1] + " had no loan leave their contract", n[0] > 0 && n[1] > 0);
        check("an uninsured package's gross interest plus principal in a month, past what the pool paid it, is its dollars first lent times its contract's level payment per dollar, to the cent (worst gap " + worst[0] + ", the cent " + cent + ")", ok[0]);
        check("...an insured package's the same (worst gap " + worst[1] + ")", ok[1]);
        // (b) over a package's life every dollar sold is accounted for
        Month last = months.get(months.size() - 1);
        int[] live = new int[3];
        double[] gap = new double[3];
        boolean[] whole = {true, true, true};
        for (LoanPackage.Sold p : last.now.live) {
            int k = p.kind.ordinal();
            double sold = p.paid * 100 / p.price;
            double got = p.principal + p.losses + p.balance + p.inMarket;
            live[k]++;
            gap[k] = Math.max(gap[k], Math.abs(got - sold));
            whole[k] &= Math.abs(got - sold) <= tol(sold);
        }
        check("fixture: live packages of every kind at month " + last.number + " (insured " + live[0] + ", uninsured " + live[1] + ", cards " + live[2] + ")", live[0] > 0 && live[1] > 0 && live[2] > 0);
        check("over its life an insured package's principal + losses + balance + claim on the pool is the balance it was sold at, to the cent (worst gap " + gap[0] + ")", whole[0]);
        check("...an uninsured package's the same (worst gap " + gap[1] + ")", whole[1]);
        check("...a card package's the same (worst gap " + gap[2] + ")", whole[2]);

        // (c) what the holders were paid is what the bank paid out for them, and what the fund and abroad received
        int clean = 0;
        double holdersGap = 0, bankGap = 0, fundGap = 0, abroadGap = 0;
        boolean holdersOk = true, bankOk = true, fundOk = true, abroadOk = true;
        for (Month m : months) {
            boolean exact = m.droppedMortgages == 0;
            if (exact) clean++;
            double[] cash = new double[2], tally = new double[2];
            for (LoanPackage.Sold p : m.was.live) {
                LoanPackage.Sold q = m.after.get(p.id);
                if (q == null) continue;
                cash[p.buyer.ordinal()] += q.interest - p.interest - (q.servicing - p.servicing) + q.principal - p.principal;
            }
            double passedOut = 0;
            for (LoanPackage.Buyer b : LoanPackage.Buyer.values()) {
                int i = b.ordinal();
                tally[i] = m.now.monthInterest[i] - m.now.monthServicing[i] + m.now.monthPrincipal[i];
                passedOut += tally[i];
                double[] gone = m.ended(b);
                cash[i] += gone[0];
                if (exact) { holdersGap = Math.max(holdersGap, Math.abs(cash[i] - tally[i])); holdersOk &= Math.abs(cash[i] - tally[i]) <= tol(tally[i], cash[i]); }
            }
            double bankPaid = m.passedInterest - m.servicing + m.now.monthPrincipal[0] + m.now.monthPrincipal[1];
            bankGap = Math.max(bankGap, Math.abs(bankPaid - passedOut));
            bankOk &= Math.abs(bankPaid - passedOut) <= tol(passedOut);
            double fundGot = m.fundInterest + m.fundPrincipal, abroadGot = m.abroadInterest + m.abroadPrincipal;
            fundGap = Math.max(fundGap, Math.abs(fundGot - tally[LoanPackage.Buyer.FUND.ordinal()]));
            fundOk &= Math.abs(fundGot - tally[LoanPackage.Buyer.FUND.ordinal()]) <= tol(fundGot);
            abroadGap = Math.max(abroadGap, Math.abs(abroadGot - tally[LoanPackage.Buyer.ABROAD.ordinal()]));
            abroadOk &= Math.abs(abroadGot - tally[LoanPackage.Buyer.ABROAD.ordinal()]) <= tol(abroadGot);
            System.out.printf("   month %d: the fund's packages paid %.5f and abroad's %.5f of cash, the bank paid out %.5f, the tallies %.5f and %.5f, %d dropped%n", m.number, cash[0], cash[1], bankPaid, tally[0], tally[1], m.dropped);
        }
        check("fixture: " + clean + " of the " + months.size() + " months ended no mortgage package (the card packages that ended are read by the rates of one that lived on)", clean >= 3);
        check("each buyer's cash that month (interest - servicing + principal, summed over its packages, those that ended included) is what the book passed to it, to the cent (worst gap " + holdersGap + ")", holdersOk);
        check("the bank's passed interest - servicing + principal is what the two buyers' cash sums to (worst gap " + bankGap + ")", bankOk);
        check("the fund's receipts are its packages' cash (worst gap " + fundGap + ")", fundOk);
        check("abroad's receipts are its packages' cash (worst gap " + abroadGap + ")", abroadOk);
        Bank bank = g.getBank();
        double cash0 = bank.getCash(), interest0 = bank.getPassedInterest(), servicing0 = bank.getServicingFees(), losses0 = bank.getPassedLosses();
        bank.passToHolders(40, 1.5, 120, 7);
        close("passing 40 of interest less 1.5 of servicing, and 120 of principal, takes that out of the bank's cash", cash0 - bank.getCash(), 40 - 1.5 + 120, tol(160));
        close("...the interest passed line rose by 40", bank.getPassedInterest() - interest0, 40, tol(40));
        close("...the servicing line by 1.5", bank.getServicingFees() - servicing0, 1.5, tol(1.5));
        close("...and the losses line by the 7 the holders bore, which moved no cash", bank.getPassedLosses() - losses0, 7, tol(7));
    }

    /** Section 3: a fall in the homes' prices with every household behind, until an insured loan has been sold short with packages holding a claim, and an uninsured one has. */
    static List<Month> afterAFall(Game g) {
        List<Month> months = new ArrayList<>();
        boolean insured = false, uninsured = false;
        for (int k = 0; k < 8 && !(insured && uninsured); k++) {
            fallBehind(g);
            if (k == 0) crash(g, 0.3);
            Month m = new Month(g, k % 2 == 0);
            months.add(m);
            insured |= insuredShort(m);
            uninsured |= uninsuredShort(m);
            System.out.printf("   month %d after the fall: insured claim %.5f (journal %.5f), taken in %.5f insured and %.5f uninsured, written off %.5f, pools %.5f and %.5f, %d dropped%n",
                    m.number, m.lossInsured, m.journal, m.intake[1], m.intake[0], m.written[0], m.poolNow[1], m.poolNow[0], m.dropped);
        }
        return months;
    }

    /** An insured loan was sold short in the month, the packages' loans among the pool's, and no mortgage package was paid off and dropped (a pool claim of one would be out of the records). */
    static boolean insuredShort(Month m) {
        if (!(m.lossInsured > 0) || m.droppedMortgages > 0) return false;
        double paid = 0;
        for (LoanPackage.Sold p : m.was.live) if (p.kind == LoanPackage.Kind.INSURED && m.plain(p)) paid += m.poolPrincipal(p);
        return paid > MoneyAudit.CENT;
    }

    /** An uninsured loan was written off in the month, and its packages bore a share. */
    static boolean uninsuredShort(Month m) {
        return m.written[0] > 0 && m.droppedMortgages == 0 && m.lossesBorne(LoanPackage.Kind.UNINSURED) > MoneyAudit.CENT;
    }

    static void shortSales(List<Month> months) {
        System.out.println("--- 3. insured losses land on the treasury ---");
        Month ins = null, unins = null;
        for (Month m : months) {
            if (ins == null && insuredShort(m)) ins = m;
            if (unins == null && uninsuredShort(m)) unins = m;
        }
        check("fixture: an insured loan was sold short with insured packages holding a claim on the pool, in month " + (ins == null ? "none" : String.valueOf(ins.number)), ins != null);
        if (ins != null) {
            Month m = ins;
            check("fixture: the claim was the market's (" + m.lossInsured + ") and the insured loans left the packages' contracts (" + m.intake[1] + " taken in)", m.lossInsured > 0 && m.intake[1] > 0);
            close("the treasury paid the insured shortfall, on its Home mortgage insurance claims line", m.journal, m.lossInsured, tol(m.lossInsured));
            close("...and it reached the bank as the insurance claim", m.claimsPaid, m.lossInsured, tol(m.lossInsured));
            boolean noLoss = true, principalOk = true, includesClaim = true;
            int holders = 0;
            double worst = 0, claimShare = 0;
            for (LoanPackage.Sold p : m.was.live) {
                if (p.kind != LoanPackage.Kind.INSURED || !m.plain(p)) continue;
                LoanPackage.Sold q = m.after.get(p.id);
                noLoss &= q.losses == 0 && p.losses == 0;
                double share = m.share(p);
                if (!(share > 0)) continue;
                holders++;
                double got = m.poolPrincipal(p), want = share * m.settled(true);
                worst = Math.max(worst, Math.abs(got - want));
                principalOk &= Math.abs(got - want) <= tol(want);
                includesClaim &= got >= share * m.lossInsured - tol(want);
                claimShare += share * m.lossInsured;
            }
            check("fixture: " + holders + " insured packages held a claim on the pool of " + m.pool(true) + ", which settled " + m.settled(true), holders > 0 && m.settled(true) >= m.lossInsured);
            check("every insured package's losses are zero, in the month and over its life", noLoss && m.lossesBorne(LoanPackage.Kind.INSURED) == 0);
            check("an insured package's principal that month, past its scheduled part, is its share of the pool of what the pool settled, to the cent (worst gap " + worst + ")", principalOk);
            check("...which includes its share of the treasury's claim (" + claimShare + " of the " + m.lossInsured + " between them)", includesClaim && claimShare > 0);
        }
        check("fixture: an uninsured loan was written off with uninsured packages holding a claim on the pool, in month " + (unins == null ? "none" : String.valueOf(unins.number)), unins != null);
        if (unins != null) {
            Month m = unins;
            double lost = Math.min(m.settled(false), m.written[0]);
            check("fixture: what was written off (" + m.written[0] + ") was within what the pool settled (" + m.settled(false) + ") of a pool of " + m.pool(false), m.written[0] > 0 && m.settled(false) >= m.written[0]);
            boolean inProportion = true;
            int holders = 0;
            double worstRatio = 0, shares = 0, borne = 0;
            for (LoanPackage.Sold p : m.was.live) {
                if (p.kind != LoanPackage.Kind.UNINSURED || !m.plain(p)) continue;
                LoanPackage.Sold q = m.after.get(p.id);
                double share = m.share(p), got = q.losses - p.losses;
                if (!(share > 0)) { inProportion &= got == 0; continue; }
                holders++;
                shares += share; borne += got;
                worstRatio = Math.max(worstRatio, Math.abs(got / lost - share));
                inProportion &= Math.abs(got - share * lost) <= tol(lost);
            }
            check("fixture: " + holders + " uninsured packages held claims of " + shares + " of the pool", holders > 0 && shares > 0);
            check("an uninsured package's losses over the loans written off are its claim over the pool (worst ratio gap " + worstRatio + ")", inProportion);
            close("the holders' losses together are their share of the pool of what was written off", borne, shares * lost, tol(lost));
            double all = m.lossesBorne(null) + m.ended(LoanPackage.Buyer.FUND)[1] + m.ended(LoanPackage.Buyer.ABROAD)[1];
            close("the bank's passed-losses line is what the holders bore (all kinds, the card packages that ended included)", m.passedLosses, all, tol(all));
            close("...the fund's and abroad's reported losses sum to it", m.fundLosses + m.abroadLosses, m.passedLosses, tol(m.passedLosses));
            check("...none of it an insured package's (insured losses " + m.lossesBorne(LoanPackage.Kind.INSURED) + ")", m.lossesBorne(LoanPackage.Kind.INSURED) == 0);
        }
    }

    /** Section 6: a sale, the month's four lines, the buyers' purchases and the audit. `unit` is a city to sell on directly, not played on after. */
    static void money(List<Month> months, List<Month> fall, Game unit) {
        System.out.println("--- 6. the money ---");
        // (a) a sale on a bank
        Bank bank = unit.getBank();
        double families = 0;
        for (Bank.WeightRow row : bank.weightTable()) if (row.book() == Bank.Book.FAMILIES) families = row.weighted();
        double balance = 1e-3 * Math.min(bank.getHouseholdBook(), families);
        check("fixture: the bank's household book (" + bank.getHouseholdBook() + ") and weight (" + families + ") are big enough that a sale of " + balance + " takes no more than they hold", balance > 0);
        LoanPackage.Kind[] kinds = LoanPackage.Kind.values();
        double[] weights = {Bank.RISK_INSURED_MORTGAGE, Bank.RISK_UNINSURED_MORTGAGE, Bank.RISK_HOUSEHOLD};
        double[] prices = {103.5, 96.0, 101.2};
        for (int i = 0; i < kinds.length; i++) {
            double paid = balance * prices[i] / 100, gain = paid - balance;
            double equity = bank.equity(), book = bank.getHouseholdBook(), other = bank.getBook() - book, weighted = bank.getWeightedBook(), cash = bank.getCash();
            double allowance = bank.getAllowance(), gains = bank.getPackageGains();
            bank.sellPackage(kinds[i], balance, paid);
            String sale = "a sale of " + balance + " of " + kinds[i] + " loans at " + prices[i];
            close(sale + ": the bank's equity moved by its gain (paid - balance)", bank.equity() - equity, gain, tol(equity, gain));
            close("...the gain is on the month's package-gains line", bank.getPackageGains() - gains, gain, tol(gain));
            close("...the household book fell by the balance", book - bank.getHouseholdBook(), balance, tol(book));
            close("...the weighted book fell by the balance times the kind's weight (" + weights[i] + ")", weighted - bank.getWeightedBook(), balance * weights[i], tol(weighted));
            close("...cash rose by what was paid", bank.getCash() - cash, paid, tol(cash, paid));
            close("...the capital ratio is the new equity over the new weighted book", bank.capitalRatio(), bank.equity() / bank.getWeightedBook(), 1e-12);
            close("...and nothing else moved (the other books)", bank.getBook() - bank.getHouseholdBook(), other, tol(other));
            close("...nor the allowance", bank.getAllowance(), allowance, tol(allowance));
        }

        // (b) the month's four lines, each on one line, and the equity articulated by income and capital alone
        boolean gainsOk = true, servicingOk = true, interestOk = true, lossesOk = true, equityOk = true;
        double gainsGap = 0, servicingGap = 0, interestGap = 0, lossesGap = 0, equityGap = 0, sold = 0, serviced = 0, passed = 0;
        List<Month> played = new ArrayList<>(months);
        played.addAll(fall);
        for (Month m : played) {
            double g = 0, s = 0, i = 0, l = 0;
            for (int k = 0; k < 3; k++) g += m.now.monthGains[k];
            for (int b = 0; b < 2; b++) { s += m.now.monthServicing[b]; i += m.now.monthInterest[b]; l += m.now.monthLosses[b]; }
            gainsGap = Math.max(gainsGap, Math.abs(m.gains - g)); gainsOk &= Math.abs(m.gains - g) <= tol(g);
            servicingGap = Math.max(servicingGap, Math.abs(m.servicing - s)); servicingOk &= Math.abs(m.servicing - s) <= tol(s);
            interestGap = Math.max(interestGap, Math.abs(m.passedInterest - i)); interestOk &= Math.abs(m.passedInterest - i) <= tol(i);
            lossesGap = Math.max(lossesGap, Math.abs(m.passedLosses - l)); lossesOk &= Math.abs(m.passedLosses - l) <= tol(l);
            double articulated = m.equity1 - m.opening - m.income - m.capital;
            equityGap = Math.max(equityGap, Math.abs(articulated)); equityOk &= Math.abs(articulated) <= tol(m.equity1, m.opening, m.income);
            sold += Math.abs(g); serviced += s; passed += i;
        }
        check("fixture: over " + played.size() + " months the bank booked gains or losses on sales (" + sold + "), kept servicing (" + serviced + ") and passed interest (" + passed + ")", sold > 0 && serviced > 0 && passed > 0);
        check("the month's package-gains line is the book's gains on its sales (worst gap " + gainsGap + ")", gainsOk);
        check("...the servicing line is the servicing the book kept (worst gap " + servicingGap + ")", servicingOk);
        check("...the passed-interest line is the gross interest the book passed (worst gap " + interestGap + ")", interestOk);
        check("...the passed-losses line is the losses the buyers bore (worst gap " + lossesGap + ")", lossesOk);
        check("the bank's equity moved by its net income and its capital alone across every selling month (worst unexplained " + equityGap + ")", equityOk);

        // (c) the buyers' purchases go through the fund and the foreign account
        boolean fundOk = true, abroadOk = true;
        double fundGap = 0, abroadGap = 0, fundSpent = 0, abroadSpent = 0;
        for (Month m : played) {
            double fundBook = m.now.monthBought[LoanPackage.Buyer.FUND.ordinal()], abroadBook = m.now.monthBought[LoanPackage.Buyer.ABROAD.ordinal()];
            fundGap = Math.max(fundGap, Math.abs(m.fundBought - fundBook)); fundOk &= Math.abs(m.fundBought - fundBook) <= tol(fundBook);
            abroadGap = Math.max(abroadGap, Math.abs(m.abroadBought - abroadBook)); abroadOk &= Math.abs(m.abroadBought - abroadBook) <= tol(abroadBook);
            fundSpent += fundBook; abroadSpent += abroadBook;
        }
        check("fixture: the fund bought " + fundSpent + " of packages and abroad " + abroadSpent + " over the months", fundSpent > 0 && abroadSpent > 0);
        check("the month's fund purchases are the treasury fund's month bought (worst gap " + fundGap + ")", fundOk);
        check("...and abroad's the foreign account's packages bought (worst gap " + abroadGap + ")", abroadOk);
        TreasuryFund fund = unit.getFund();
        double fundCash = fund.getCash(), monthBought = fund.getMonthPackagesBought(), bought = fund.getPackagesBought();
        fund.buyPackages(7.5);
        close("a package the fund buys for 7.5 takes it out of its cash", fundCash - fund.getCash(), 7.5, tol(fundCash));
        close("...into the month's purchases", fund.getMonthPackagesBought() - monthBought, 7.5, tol(7.5));
        close("...and into the sum bought", fund.getPackagesBought() - bought, 7.5, tol(7.5));
        ForeignAccounts abroad = unit.getForeignAccounts();
        double abroadBought = abroad.getPackagesBought(), held = abroad.getPackagesHeld();
        abroad.buyPackages(7.5);
        close("a package a buyer abroad pays 7.5 for is in the account's month bought", abroad.getPackagesBought() - abroadBought, 7.5, tol(7.5));
        close("...and in what is held abroad", abroad.getPackagesHeld() - held, 7.5, tol(held, 7.5));

        // (d) the audit closes
        boolean closed = true, carried = false, interestAbroad = false;
        double worstResidual = 0;
        for (Month m : played) {
            closed &= Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize);
            worstResidual = Math.max(worstResidual, Math.abs(m.residual));
            carried |= m.abroadBought > 0;
            interestAbroad |= m.abroadInterest > 0;
        }
        check("fixture: money went abroad in some month (sold abroad " + carried + ") and its interest came back to it (interest abroad " + interestAbroad + ")", carried && interestAbroad);
        check("the money audit closes to the cent in each of " + played.size() + " months of the selling city played on (worst residual " + worstResidual + ")", closed);
    }

    public static void main(String[] args) {
        prices();
        Game selling = SaveFileCheck.sellingCity("package-check-selling");
        List<Month> months = new ArrayList<>();
        for (int i = 0; i < 12; i++) months.add(new Month(selling, i % 2 == 0));    // the fund orders every other month: abroad buys what it does not
        Game fallen = SaveFileCheck.sellingCity("package-check-fall");
        List<Month> fall = afterAFall(fallen);
        passThrough(months, fallen);
        shortSales(fall);
        // section 4: the laxity (a later slice)
        appetite();
        money(months, fall, fallen);
        // section 7: saves (SaveFileCheck's packagesCrossASave)
        System.out.println("PackageCheck: " + fails + " failures");
        System.exit(fails == 0 ? 0 : 1);
    }
}
