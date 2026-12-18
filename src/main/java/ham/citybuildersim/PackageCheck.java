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
 * 7. the crunch, against the study's table (a bank that sells and one that keeps everything, through a price fall);
 * 8. the review's mends: a reform divides the fund's package figures once, and its package interest is part of what it earns; a contract
 *    freed while it owed is a claim on the pool, not a repayment at par; a home destroyed settles for the pool, so the holders are paid what its owners
 *    paid off and share its rows' interest and losses the month after; a loan owed on a destroyed home stays on its contract's side of the bank's
 *    book, the buyers' share of it off that side, and weighs at RISK_HOUSEHOLD in the part the bank holds, which is per contract, from what each package owns, and never the kind's average
 *    share (a vintage destroyed that no package owns is the bank's whole, whatever the kind sold on other vintages); the laxity reads the twelve completed months;
 *    each uninsured contract defaults at the laxity it was made at, whatever is lent after it; a month of interest on loans that leave before the month is billed is paid
 *    the holders once (the contract's, never the pool's too); a home destroyed whose owners pay part of the principal reimburses the bank's advance first, then the pool;
 *    saves are SaveFileCheck's;
 * 9. the player's hand by kind (LP4): an order of a kind is taken by that kind's packages first, then the order of any kind, never past the
 *    fund's cash; an order of a kind buys that kind alone, the whole offer when it is more, and the bank offers and sells as much whether the
 *    fund buys or not; what an order did not take is dropped at the month's end; the rule's room is FUND_SHARE of the fund's worth less what
 *    it holds of every kind, never under nothing; FundView's desk reads those figures (-Dpackage.only=9 runs this section alone);
 * 10. the player's hand played (LP4, REV-LP4), each condition caused by a month that plays: the hand's insured purchase cuts the rule's piece by
 *    that much, one room for both; a cancelled order, nothing placed after it, buys nothing; an insured order buys what it ordered, past the
 *    rule's room, held to the fund's cash alone, and takes the fund past its share (-Dpackage.only=10 runs this section alone).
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

    /** The months section 8's market stands unsold before the fire, each HomeMarket.accrue()'s month of its rows' interest and charges (WRS1: the rows a lot's sale leaves are its newest). */
    static final int UNSOLD = 6;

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
        /** By package id: what a dollar first lent on its contract owed when free() dropped it in the month while it still owed (LP1), NaN where it was not freed. */
        final Map<Integer, Double> freedBy = new HashMap<>();
        final Map<Integer, LoanPackage.Sold> after = new HashMap<>();
        int dropped, droppedMortgages;
        /** What the packages dropped in the month held (their balance and claim on the pool as it opened). */
        double droppedHeld;
        double equity1, opening, income, capital;
        double gains, servicing, passedInterest, passedLosses;
        double fundBought, fundInterest, fundPrincipal, fundLosses, abroadBought, abroadInterest, abroadPrincipal, abroadLosses;
        double lossInsured, claimsPaid, journal;
        /** LP1: what the home market's sales of the month paid the bank (principal, interest: its CLAIM flows), and the bank's own tallies of what it took on home mortgages. */
        double claimPrincipal, claimInterest, homeRepaid, homeInterest;
        /** The month's losses on the household loans (the uninsured mortgages written off and the cards charged off), and the bank's provision line. */
        double homeWritten, cardWritten, provisions;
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
                if (p.kind != LoanPackage.Kind.CARDS) freedBy.put(p.id, contracts.freedOwes(p.kind == LoanPackage.Kind.INSURED, p.contract, p.month));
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
                intake[k] = hm.intake(insured); defaults[k] = hm.defaults(insured); written[k] = hm.writtenOff(insured); poolNow[k] = hm.contractLoans(insured);   // LP1: the pool is the contracts' part (the arrears are the bank's)
                collected[k] = hm.interestCollected(insured);
            }
            lossInsured = hm.flow(HomeMarket.LOSS_INSURED);
            claimPrincipal = hm.flow(HomeMarket.CLAIM_PRINCIPAL); claimInterest = hm.flow(HomeMarket.CLAIM_INTEREST);
            homeRepaid = bank.getHomeRepaid(); homeInterest = bank.getHomeInterest();
            claimsPaid = bank.getInsuranceClaims();
            homeWritten = bank.getHomeWrittenOff(); cardWritten = g.getHouseholdBalance().getWrittenOff(); provisions = bank.thisMonth(Bank.Line.PROVISIONS);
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
            Double freed = freedBy.get(p.id);
            if (freed != null && !freed.isNaN()) return p.inMarket + p.lent * freed;   // freed while it owed: all its loans went to the pool (LP1)
            Double owes = owesAfter.get(p.id);
            LoanPackage.Sold q = after.get(p.id);
            if (q == null || owes == null || owes.isNaN()) return p.inMarket;
            return p.inMarket + Math.max(0, p.lent - q.lent) * owes;
        }

        /** The pool of a kind the step shared: the loans for sale it was left, and what came in (with what a home destroyed since had its owners pay off, LP1); and what the month's sales of them settled. */
        double pool(boolean insured) { return was.marketBefore[insured ? 1 : 0] + intake[insured ? 1 : 0] + was.pending[insured ? 1 : 0][0]; }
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
    static void fallBehind(Game g) { fallBehind(g, 1); }

    /** ...or this share of them. */
    static void fallBehind(Game g, double share) {
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet())
                if (!e.getKey().lost()) e.getValue().behind = share * e.getValue().homes;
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

    /* ==================== 4, 5 (played) and 7: a bank that sells and a bank that keeps ==================== */

    /**
     * A played city whose bank keeps this share of each loan it sells (the dial's own, or 1: it keeps every loan, sells none, and its lambda stays 0):
     * SaveFileCheck.sellingCity's recipe (the owners' village with its households buying homes for three months; then the bank's cash cut to the middle of its
     * capital band, so its rule binds and it sells below par to lend on; then five months with the fund paid into and ordering), with the retention set
     * before the first month, so cities built alike with different retentions differ in nothing else.
     */
    static Game twin(String label, double retention) { return twin(label, retention, false); }

    /**
     * ...and, where `settle`, with the months played on from the village, before the households buy, until the cities differ by the dial alone: the founding's months (the builder
     * plays eighteen before it hands the city over) sold cards at the default retention, those packages live CARD_LIFE months and a kind's lambda is read over a year, so the months
     * go on until no uninsured or card package sold in or before the month the retention was set is live and a year has passed since. What the founding left of the card
     * book's laxity decays only as the book turns over, and stays.
     */
    static Game twin(String label, double retention, boolean settle) {
        Game live = SaveFileCheck.quietlyGet(() -> HomeMarketCheck.ownerVillage(label));
        Bank bank = live.getBank();
        bank.credit().set(CreditRules.Dial.RETENTION, retention);
        int set = live.getMonth();
        for (int guard = 0; settle && guard < 60 && (live.getMonth() < set + LoanPackage.Book.YEAR || soldBefore(live, set)); guard++)
            SaveFileCheck.quietly(() -> ParkingCheck.play(live, 0));
        HomeMarketCheck.marketOf(live).setHouseholdBuying(true);
        SaveFileCheck.quietly(() -> { for (int m = 0; m < 3; m++) ParkingCheck.play(live, 0); });
        double middle = (bank.capitalMinimum() + bank.capitalTarget()) / 2;
        bank.setCash(bank.getCash() - bank.equity() * (1 - middle / bank.capitalRatio()));
        SaveFileCheck.quietly(() -> { for (int m = 0; m < 5; m++) { live.fundPayIn(1e12); live.fundBuyPackages(live.getFund().getCash()); ParkingCheck.play(live, 0); } });
        return live;
    }

    /** Whether a live uninsured or card package was sold in or before this month. */
    static boolean soldBefore(Game g, int month) {
        for (LoanPackage.Sold p : g.getBank().packages().live) if (p.kind != LoanPackage.Kind.INSURED && p.month <= month) return true;
        return false;
    }

    /** How many months of default rates the bank's buyers have seen (the same of every kind). */
    static int seen(Game g) { return g.getBank().packages().cdrCount[LoanPackage.Kind.UNINSURED.ordinal()]; }

    /**
     * What the home market struck the defaults of the homes in arrears at: every home in arrears in full (fallBehind), then one intake of defaults, and the
     * share of its arrears that defaulted, of each position that lost any of them. Returns the mean, the spread (highest less lowest) and the number of positions,
     * of those on an uninsured loan and then of those on an insured one; and last (LP1: each contract defaults at the laxity it was made at) the worst miss, over
     * the uninsured positions, of the rate it defaulted at from DEFAULT_RATE x (1 + LAX_PD x the laxity noted for its own contracts, weighed by what it owes on each).
     */
    static double[] intakeRates(Game g) {
        fallBehind(g);
        HouseholdBalance hb = g.getHouseholdBalance();
        Map<Integer, LoanPackage.Lax> noted = new HashMap<>();
        for (LoanPackage.Lax l : g.getBank().packages().laxity) noted.put(l.id, l);
        Map<String, Double> was = new HashMap<>(), expected = new HashMap<>();
        for (Household c : hb.cells()) for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
            if (e.getKey().lost() || !(e.getValue().behind > 0)) continue;
            was.put(c.key() + "/" + e.getKey(), e.getValue().behind);
            double owed = 0, lax = 0;
            for (HomeContracts.Contract k : hb.homeContracts().of(false)) {
                double v = e.getValue().lentOn(k.id) * k.owes;
                LoanPackage.Lax l = noted.get(k.id);
                owed += v;
                if (l != null && l.month == k.month) lax += v * l.lambda;
            }
            expected.put(c.key() + "/" + e.getKey(), HomeMarket.DEFAULT_RATE * (1 + LoanPackage.LAX_PD * (owed > 0 ? lax / owed : 0)));
        }
        HomeMarketCheck.marketOf(g).intakeDefaults(g, hb);
        double[] sum = new double[2], low = {1, 1}, high = new double[2];
        int[] n = new int[2];
        double miss = 0;
        for (Household c : hb.cells()) for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
            Double before = was.get(c.key() + "/" + e.getKey());
            if (before == null) continue;
            double r = 1 - e.getValue().behind / before;
            if (!(r > 0)) continue;                                                // under a rounding of a home: it stayed behind
            int k = e.getKey().insured() ? 1 : 0;
            sum[k] += r; low[k] = Math.min(low[k], r); high[k] = Math.max(high[k], r); n[k]++;
            if (k == 0) miss = Math.max(miss, Math.abs(r - expected.get(c.key() + "/" + e.getKey())));
        }
        return new double[] {n[0] > 0 ? sum[0] / n[0] : Double.NaN, high[0] - low[0], n[0], n[1] > 0 ? sum[1] / n[1] : Double.NaN, high[1] - low[1], n[1], miss};
    }

    /** Section 4: a bank that sells loans makes worse ones and approves more of them; one that keeps all of its loans does neither. `selling` and `keeping` are twin cities (twin()). */
    static void laxity(Game selling, Game keeping) {
        System.out.println("--- 4. laxity raises defaults by LAX_PD x lambda ---");
        LoanPackage.Kind uninsured = LoanPackage.Kind.UNINSURED, cards = LoanPackage.Kind.CARDS;
        Game[] cities = {selling, keeping};
        String[] name = {"the selling city", "the keeping city"};
        System.out.printf("   fixture: twin cities from one builder, %d months each; the first's bank keeps %.2f of each loan it sells (RETENTION), the second's keeps %.2f, every loan it makes, so it sells no uninsured or card loan (RETENTION governs those; an insured loan has none to keep) and their lambda stays 0%n",
                selling.getMonth(), selling.getBank().credit().retention(), keeping.getBank().credit().retention());
        double[] lambdaU = new double[2], laxityC = new double[2], lambdaC = new double[2];
        for (int i = 0; i < 2; i++) {
            LoanPackage.Book b = cities[i].getBank().packages();
            lambdaU[i] = b.lambda(uninsured); lambdaC[i] = b.lambda(cards); laxityC[i] = b.bookLaxity(cards);
            System.out.printf("   %s: uninsured lambda %.5f (the book's laxity %.5f), cards lambda %.5f (the book's laxity %.5f), sold to the buyers %.5f uninsured and %.5f of cards%n", name[i],
                    lambdaU[i], b.bookLaxity(uninsured), lambdaC[i], laxityC[i], b.soldBalance(uninsured), b.soldBalance(cards));
        }
        LoanPackage.Book s = selling.getBank().packages(), k = keeping.getBank().packages();
        check("fixture: the selling city's bank sold uninsured loans over the year (lambda " + lambdaU[0] + "), and its books carry laxity (uninsured " + s.bookLaxity(uninsured) + ", cards " + s.bookLaxity(cards) + "); it sold no card loan in the year (cards lambda " + lambdaC[0] + "): its card buyers' appetite is " + s.appetite(cards),
                lambdaU[0] > 0 && s.bookLaxity(uninsured) > 0 && s.bookLaxity(cards) > 0);
        boolean packages = false;
        for (LoanPackage.Sold p : k.live) packages |= p.kind != LoanPackage.Kind.INSURED;
        check("fixture: the keeping city's bank sold no uninsured or card loan in the year before: no lambda of either, no uninsured laxity and no package of either (it still sells insured loans, which RETENTION does not govern); the card book's laxity "
                + k.bookLaxity(cards) + " is what the founding months left, as it decays only as the book turns over", lambdaU[1] == 0 && lambdaC[1] == 0 && k.bookLaxity(uninsured) == 0 && !packages);

        // (c) the approvals widen: an uninsured loan's GDS and TDS by LAX_VOLUME x lambda, a card's access by the same, never past everyone; an insured loan's none
        for (int i = 0; i < 2; i++) {
            Game g = cities[i];
            HomeMarket hm = HomeMarketCheck.marketOf(g);
            HomeMarket.MonthContext month = new HomeMarket.MonthContext(g, hm.infos(g));
            double widen = 1 + LoanPackage.LAX_VOLUME * lambdaU[i];
            close(name[i] + ": the market's approvals are widened by 1 + LAX_VOLUME x the uninsured lambda", month.widen, widen, 1e-12);
            HomeLoan.Terms terms = new HomeLoan.Terms(500, 0.05, month.rules, month.widen);
            int insuredTiers = 0, uninsuredTiers = 0;
            double worst = 0;
            for (int j = 0; j < HomeLoan.DOWN_TIERS.length; j++) {
                boolean covered = HomeLoan.insured(HomeLoan.DOWN_TIERS[Math.max(j, month.rules.firstTier())]);
                double by = covered ? 1 : widen;
                worst = Math.max(worst, Math.max(Math.abs(terms.gdsAt[j] - month.rules.gds() * by), Math.abs(terms.tdsAt[j] - month.rules.tds() * by)));
                if (covered) insuredTiers++; else uninsuredTiers++;
            }
            check("fixture: some of the down payment steps are insured and some are not (" + insuredTiers + " and " + uninsuredTiers + ")", insuredTiers > 0 && uninsuredTiers > 0);
            close(name[i] + ": the GDS and TDS limits of the uninsured steps are the rules' x " + widen + ", and the insured steps' the rules' (worst miss)", worst, 0, 1e-12);
            double missed = 0;
            for (double lambda : new double[] {lambdaC[i], 0.25, 0.5})
                for (PayTier tier : new PayTier[] {PayTier.UNSKILLED, PayTier.SKILLED})
                    for (double shutOut : new double[] {0, 0.3})
                        missed = Math.max(missed, Math.abs(Bank.cardAccess(4, tier, shutOut, lambda) - Math.min(1, Bank.cardAccess(4, tier, shutOut) * (1 + LoanPackage.LAX_VOLUME * lambda))));
            close(name[i] + ": card access is the unwidened access x (1 + LAX_VOLUME x lambda), capped at 1, at the city's cards lambda " + lambdaC[i] + " and at 0.25 and 0.5 (worst miss over two tiers and two shut-out shares)", missed, 0, 1e-12);
        }
        close("a card lambda of 1 widens the unskilled's access by LAX_VOLUME", Bank.cardAccess(4, PayTier.UNSKILLED, 0, 1), Bank.cardAccess(4, PayTier.UNSKILLED, 0) * (1 + LoanPackage.LAX_VOLUME), 1e-12);
        close("...and no one's access past everyone: a skilled one's, already " + Bank.CARD_OTHER_ACCESS + ", is 1", Bank.cardAccess(4, PayTier.SKILLED, 0, 1), 1, 0);
        close("...and with nothing sold it is the access unwidened", Bank.cardAccess(4, PayTier.SKILLED, 0.3, 0), Bank.cardAccess(4, PayTier.SKILLED, 0.3), 0);

        // (b) the card arrears hazard: struck in the month by the cell's stamp of the book's laxity, which a month played carries from the book; twin cells alike but for it
        for (int i = 0; i < 2; i++) {
            Game g = cities[i];
            double laxity = g.getBank().packages().bookLaxity(cards), share = g.getBank().packages().lambda(cards);
            ParkingCheck.play(g, 0);
            int cells = 0, stamped = 0;
            for (Household c : g.getHouseholdBalance().cells()) {
                if (!(c.households() > 0)) continue;
                cells++;
                if (c.cardLaxity == laxity && c.cardSoldShare == share) stamped++;
            }
            check(name[i] + ": each of its " + cells + " cells was stamped with the book's laxity " + laxity + " and the cards lambda " + share + " for the month played (" + stamped + " were)", cells > 0 && stamped == cells);
            WorkingHousehold plain = CardCheck.cell(1, 0, 2, .5), laxed = CardCheck.cell(1, 0, 2, .5);
            laxed.cardLaxity = laxity;
            plain.settle(1, 1, 0, .2, .2, .04);
            laxed.settle(1, 1, 0, .2, .2, .04);
            check("fixture: a cell that cannot carry its minimum goes into arrears (late share " + plain.lateShare + ", late balance " + plain.lateDebt + ")", plain.lateShare > 0 && plain.lateDebt > 0);
            close(name[i] + ": a cell with the book's laxity " + laxity + " goes late by (1 + LAX_PD x it) times a cell without, of its holders", laxed.lateShare / plain.lateShare, 1 + LoanPackage.LAX_PD * laxity, 1e-9);
            close("...and of its balance", laxed.lateDebt / plain.lateDebt, 1 + LoanPackage.LAX_PD * laxity, 1e-9);
        }

        // (a) the home market's intake of defaults: every home behind, one intake, the share of each position's arrears that defaulted
        double[] struck = new double[2];
        for (int i = 0; i < 2; i++) {
            Game g = cities[i];
            double laxity = g.getBank().packages().bookLaxity(uninsured);
            double[] r = intakeRates(g);
            struck[i] = r[0];
            System.out.printf("   %s: the book's uninsured laxity %.5f; of the homes behind, %.6f defaulted on %d uninsured positions (spread %.2e), %.6f on %d insured (spread %.2e)%n", name[i], laxity, r[0], (int) r[2], r[1], r[3], (int) r[5], r[4]);
            check("fixture: homes on uninsured and on insured loans were behind and defaulted in the " + name[i], r[2] > 0 && r[5] > 0);
            close(name[i] + ": each uninsured position defaulted at DEFAULT_RATE x (1 + LAX_PD x the laxity its own contracts were made at, weighed by what it owes on each) (worst miss over " + (int) r[2] + ")", r[6], 0, 1e-9);
            if (laxity == 0) {                                                       // no laxity noted: the base for every position
                close("...with no laxity on the uninsured book, the uninsured rate is DEFAULT_RATE", r[0], HomeMarket.DEFAULT_RATE, 1e-9);
                close("...the same for every uninsured position (spread)", r[1], 0, 1e-9);
            } else check("...and the positions' rates differ with the contracts they carry, as the book's laxity does not tell (spread " + r[1] + ", the book's " + laxity + ")", r[1] > 1e-6);
            close("...and the insured rate is DEFAULT_RATE, unlaxed", r[3], HomeMarket.DEFAULT_RATE, 1e-9);
        }
        check("the selling city's uninsured homes defaulted more than the keeping city's (" + struck[0] + " against " + struck[1] + "), the laxity the one difference between the cities", struck[0] > struck[1]);
    }

    /** Every household's card balance late in full, as fallBehind() puts its homes in arrears: the month's charge-offs are the late stock's share of the card book. */
    static void fallBehindCards(Game g) {
        for (Household c : g.getHouseholdBalance().cells()) { c.lateDebt = c.debt; c.lateShare = c.revolving; }
    }

    /** The buyers' expected rate of a kind is past STAY_AWAY x their reference (read as at least REFERENCE_FLOOR). */
    static boolean staysAway(LoanPackage.Book b, LoanPackage.Kind kind) {
        return b.expect(kind) > LoanPackage.STAY_AWAY * Math.max(LoanPackage.REFERENCE_FLOOR, b.reference(kind));
    }

    /** ...and past PAY_LESS x it but not STAY_AWAY x it. */
    static boolean paysLess(LoanPackage.Book b, LoanPackage.Kind kind) {
        return !staysAway(b, kind) && b.expect(kind) > LoanPackage.PAY_LESS * Math.max(LoanPackage.REFERENCE_FLOOR, b.reference(kind));
    }

    /** The most months section 5 plays on after the arrears, a walk through the buyers' bands taking about LEARN x (STAY_AWAY - 1) of them. */
    static final int WALK_MONTHS = 30;

    /** One month of a kind as the buyers saw it: what they expected over their reference, their appetite, the loans made and what was offered of them. */
    static String view(LoanPackage.Book b, LoanPackage.Kind kind) {
        return String.format("%s expects %.5f of a reference %.5f (x%.2f), appetite %.3f, lent %.5f, offered %.5f", kind.name().toLowerCase(), b.expect(kind), b.reference(kind),
                b.expect(kind) / Math.max(LoanPackage.REFERENCE_FLOOR, b.reference(kind)), b.appetite(kind), b.lentMonth(kind), b.offered(kind));
    }

    /** Section 5, played: a city that sells, played past LEARN months of defaults seen, then every household behind on its home and its card, and the months after. */
    static void appetitePlayed() {
        System.out.println("--- 5. buyers stop past half over their reference (played) ---");
        Game g = twin("package-check-appetite", CreditRules.Dial.RETENTION.initial);
        Bank bank = g.getBank();
        double retention = bank.credit().retention();
        int quiet = 0;
        while (seen(g) <= LoanPackage.LEARN) { SaveFileCheck.quietly(() -> { g.fundPayIn(1e12); g.fundBuyPackages(g.getFund().getCash()); ParkingCheck.play(g, 0); }); quiet++; }
        check("fixture: the city has been played past LEARN = " + LoanPackage.LEARN + " months of default rates seen (" + seen(g) + " of them, in month " + g.getMonth() + "; " + quiet + " of them played beyond the builder's)",
                seen(g) > LoanPackage.LEARN);
        List<Month> run = new ArrayList<>();
        LoanPackage.Kind[] kinds = {LoanPackage.Kind.UNINSURED, LoanPackage.Kind.CARDS};
        Month[] away = new Month[2], band = new Month[2];
        for (int i = 0; i < WALK_MONTHS && (away[0] == null || away[1] == null || band[0] == null || band[1] == null); i++) {
            if (i == 0) { crash(g, FALL_TO); fallBehind(g); fallBehindCards(g); }
            Month m = new Month(g, i % 2 == 0);
            run.add(m);
            System.out.printf("   month %d (%d seen): %s | %s | insured lent %.5f, offered %.5f, sold %.5f%n", m.number, seen(g), view(m.now, kinds[0]), view(m.now, kinds[1]),
                    m.now.lentMonth(LoanPackage.Kind.INSURED), m.now.offered(LoanPackage.Kind.INSURED),
                    m.now.soldTo(LoanPackage.Kind.INSURED, LoanPackage.Buyer.FUND) + m.now.soldTo(LoanPackage.Kind.INSURED, LoanPackage.Buyer.ABROAD));
            for (int k = 0; k < 2; k++) {
                if (!(m.now.lentMonth(kinds[k]) > 0)) continue;
                if (away[k] == null && staysAway(m.now, kinds[k]) && m.now.lentMonth(LoanPackage.Kind.INSURED) > 0) away[k] = m;
                if (band[k] == null && paysLess(m.now, kinds[k])) band[k] = m;
            }
        }
        check("fixture: the arrears caused defaults: homes were written off and card balances charged off in the first month (" + run.get(0).homeWritten + " and " + run.get(0).cardWritten + ")",
                run.get(0).homeWritten > 0 && run.get(0).cardWritten > 0);
        for (int k = 0; k < 2; k++) {
            LoanPackage.Kind kind = kinds[k];
            String what = kind.name().toLowerCase();
            check("fixture: in some month the buyers' expected rate of " + what + " loans passed STAY_AWAY x their reference while loans of both kinds were made (" + run.size() + " months played)", away[k] != null);
            if (away[k] != null) {
                LoanPackage.Book b = away[k].now;
                check("in month " + away[k].number + " (expected " + b.expect(kind) + " against a reference " + b.reference(kind) + ") the appetite for " + what + " is 0 and none of its " + b.lentMonth(kind) + " loans is offered (offered " + b.offered(kind) + ")",
                        b.appetite(kind) == 0 && b.offered(kind) == 0);
                LoanPackage.Kind ins = LoanPackage.Kind.INSURED;
                double sold = b.soldTo(ins, LoanPackage.Buyer.FUND) + b.soldTo(ins, LoanPackage.Buyer.ABROAD);
                close("...while the insured loans' offer, " + b.lentMonth(ins) + " lent, is all of OFFER_SHARE of them", b.offered(ins), LoanPackage.OFFER_SHARE * b.lentMonth(ins), tol(b.offered(ins)));
                check("...and insured packages still sold: " + sold + " of them", sold > 0);
            }
            check("fixture: in some month the buyers' expected rate of " + what + " loans was between PAY_LESS and STAY_AWAY x their reference", band[k] != null);
            if (band[k] != null) {
                LoanPackage.Book b = band[k].now;
                check("in month " + band[k].number + " (expected " + b.expect(kind) + " against a reference " + b.reference(kind) + ") the appetite for " + what + " is between 0 and 1 (" + b.appetite(kind) + ")", b.appetite(kind) > 0 && b.appetite(kind) < 1);
                double want = LoanPackage.OFFER_SHARE * (1 - retention) * b.appetite(kind) * b.lentMonth(kind);
                close("...and its offer is OFFER_SHARE x (1 - retention " + retention + ") x the appetite x its " + b.lentMonth(kind) + " loans", b.offered(kind), want, tol(want));
            }
        }
    }

    /** The prices of every class of home fall to this share of what they were, as a tenth is the study's rate shock (spec-credit-housing.md 2.5). */
    static final double FALL_TO = 0.9;

    /** The months after the price fall that homes are in arrears (the market's arrears, whose defaults are the market's). */
    static final int FALL_MONTHS = 1;

    /** The share of every household's homes in arrears in those months: a tenth, a shock the keeping bank rides out (with every home behind for three months its own capital goes, and its lending with it). */
    static final double FALL_SHARE = 0.1;

    /** The months played from a settled city (twin()) before the fall, so the lending before it is the mean of some. */
    static final int BEFORE_MONTHS = 18;

    /** The months played after the fall: a year, in which the buyers' expectation of a burst of defaults, a mean over LEARN months, holds. */
    static final int AFTER_MONTHS = 12;

    /** One bank's months through section 7: the months played, the first after the fall at `fall`, and what they sum to. */
    static final class Run {
        final List<Month> months = new ArrayList<>();
        int fall, seenAtFall;
        double retention;
        /** The new loans of all three kinds, the losses on the household loans (the mortgages written off, the cards charged off) and what the buyers bore of them, the insured losses (the treasury's), the provision line, and what it offered of the uninsured and card loans (the kinds RETENTION governs). */
        double loans, home, cards, passed, claims, provisions, offered;
        /** The months the buyers stayed away: loans made, an offer the bank would make (it keeps less than all: a bank that keeps everything would offer none) and none offered; all of them, and after the fall. */
        int away, awayAfter;
        /** The mean of the months' new lending before the fall, and its least month after it. */
        double before, least;
        int leastMonth;

        static double lending(Month m) {
            return m.now.lentMonth(LoanPackage.Kind.INSURED) + m.now.lentMonth(LoanPackage.Kind.UNINSURED) + m.now.lentMonth(LoanPackage.Kind.CARDS);
        }

        double losses() { return home + cards; }
        double bankShare() { return (losses() - passed) / losses(); }

        void sum() {
            least = Double.MAX_VALUE;
            for (int i = 0; i < months.size(); i++) {
                Month m = months.get(i);
                loans += lending(m); home += m.homeWritten; cards += m.cardWritten; passed += m.passedLosses; claims += m.claimsPaid; provisions += m.provisions;
                offered += m.now.offered(LoanPackage.Kind.UNINSURED) + m.now.offered(LoanPackage.Kind.CARDS);
                boolean stayed = retention < 1 && m.now.lentMonth(LoanPackage.Kind.UNINSURED) > 0 && m.now.offered(LoanPackage.Kind.UNINSURED) == 0;
                if (stayed) { away++; if (i >= fall) awayAfter++; }
                if (i < fall) before += lending(m) / fall;
                else if (lending(m) < least) { least = lending(m); leastMonth = m.number; }
            }
        }
    }

    /**
     * A settled city (twin()) played through the crunch: BEFORE_MONTHS months, then the prices fall to FALL_TO and FALL_SHARE of every household's homes are in arrears for FALL_MONTHS,
     * and AFTER_MONTHS in all after the fall. The buyers price a burst of defaults on the last LEARN months against all they have seen, so it passes STAY_AWAY x their
     * reference once that many months have been seen, which the founding's months and the settling have seen already: the buyers' appetite is the fall's to show.
     */
    static Run run(String label, double retention) {
        Game g = twin(label, retention, true);
        Run r = new Run();
        r.retention = g.getBank().credit().retention();
        for (int i = 0; i < BEFORE_MONTHS; i++) r.months.add(new Month(g, i % 2 == 0));
        r.fall = r.months.size();
        r.seenAtFall = seen(g);
        crash(g, FALL_TO);
        for (int k = 0; k < AFTER_MONTHS; k++) {
            if (k < FALL_MONTHS) fallBehind(g, FALL_SHARE);
            r.months.add(new Month(g, (r.fall + k) % 2 == 0));
        }
        r.sum();
        return r;
    }

    /** Section 7: a bank that keeps everything and one that sells, through the same fall, against the study's table. */
    static void crunch() {
        System.out.println("--- 7. the crunch, against the study's table ---");
        long t0 = System.nanoTime();
        Run keeps = run("package-check-keeps", 1), sells = run("package-check-sells", CreditRules.Dial.RETENTION.initial);
        double seconds = (System.nanoTime() - t0) / 1e9;
        System.out.println("   the study (2.5, measured): keeps everything: losses 1.84, bank's share 100%, lending at its least 100%, 0 months away; sells half keeping 5% of each: 2.80, 57%, 88%, 30 months");
        System.out.printf("   fixture: two cities from one builder, %d months each with %d before the fall (every class of home to %.2f of its quote, and %.0f%% of every household's homes in arrears for %d month(s)); the first keeps RETENTION %.2f, the second %.2f; their buyers had seen %d months at the fall, with LEARN = %d%n",
                keeps.months.size(), keeps.fall, FALL_TO, 100 * FALL_SHARE, FALL_MONTHS, keeps.retention, sells.retention, keeps.seenAtFall, LoanPackage.LEARN);
        for (int i = 0; i < keeps.months.size(); i++) {
            Month a = keeps.months.get(i), b = sells.months.get(i);
            System.out.printf("   month %d%s: keeps lent %.4f, lost %.5f | sells lent %.4f, lost %.5f of which buyers bore %.5f, uninsured appetite %.3f, offered %.5f%n", a.number, i == keeps.fall ? " (the fall)" : "",
                    Run.lending(a), a.homeWritten + a.cardWritten, Run.lending(b), b.homeWritten + b.cardWritten, b.passedLosses, b.now.appetite(LoanPackage.Kind.UNINSURED), b.now.offered(LoanPackage.Kind.UNINSURED));
        }
        String[] names = {"keeps everything", "sells, keeps " + (int) Math.round(100 * sells.retention) + "% of each"};
        Run[] banks = {keeps, sells};
        for (int i = 0; i < 2; i++) {
            Run r = banks[i];
            System.out.printf("   %s: credit losses %.3f%% of the %.4f loans made; the bank bore %.1f%% (wrote off %.5f uninsured mortgages and %.5f cards, the buyers bore %.5f; provision line %.5f); the treasury bore %.5f more on insured loans; the buyers stayed away %d months (%d after the fall); new lending at its least %.1f%% of before the fall (%.5f in month %d against %.5f)%n",
                    names[i], 100 * r.losses() / r.loans, r.loans, 100 * r.bankShare(), r.home, r.cards, r.passed, r.provisions, r.claims, r.away, r.awayAfter, 100 * r.least / r.before, r.least, r.leastMonth, r.before);
        }
        System.out.printf("   the run's seconds: %.1f%n", seconds);
        check("fixture: both banks made loans and lost some in the run (losses " + keeps.losses() + " and " + sells.losses() + " of loans " + keeps.loans + " and " + sells.loans + ")",
                keeps.loans > 0 && sells.loans > 0 && keeps.losses() > 0 && sells.losses() > 0);
        check("the buyers bore no more than was lost (the keeping bank " + keeps.passed + " of " + keeps.losses() + ", the selling " + sells.passed + " of " + sells.losses() + ")",
                keeps.passed <= keeps.losses() && sells.passed <= sells.losses());
        check("the keeping bank bears all its losses: its buyers bore none (" + keeps.passed + "), and it offered them no uninsured or card loan (" + keeps.offered + ")", keeps.passed == 0 && keeps.offered == 0);
        check("...and its buyers never stayed away (" + keeps.away + " months)", keeps.away == 0);
        check("the selling bank bears less than all its losses: its share " + sells.bankShare() + " (the buyers bore " + sells.passed + ")", sells.passed > 0 && sells.bankShare() < 1);
        // Read, not asserted: the study's table has the selling bank's losses half again the keeping bank's (2.80 against 1.84) and its lending at
        // its least lower (88% against 100%), but here the only lift on its losses is the laxity's 1 + LAX_PD x its book's laxity (a few percent at
        // this city's), and both turn with the city's path: a harder fall, or main's city a version on, put the keeping bank's losses or its
        // lending's fall past the selling bank's. The notes carry the readings against the table.
        System.out.printf("   read, not asserted: the selling bank's losses per loan made %.5f against the keeping bank's %.5f (%+.1f%%)%n",
                sells.losses() / sells.loans, keeps.losses() / keeps.loans, 100 * ((sells.losses() / sells.loans) / (keeps.losses() / keeps.loans) - 1));
        System.out.printf("   read, not asserted: its new lending at its least %.3f of before against the keeping bank's %.3f%n",
                sells.least / sells.before, keeps.least / keeps.before);
        check("its buyers stayed away some month after the fall (" + sells.awayAfter + " months)", sells.awayAfter > 0);
    }

    /** The fund's package figures, in the order of MENDS_FIGURES: the life's four sums, the month's four, and the player's order. */
    static double[] packageFigures(TreasuryFund f) {
        return new double[] {f.getPackagesBought(), f.getPackageInterest(), f.getPackagePrincipal(), f.getPackageLosses(),
                f.getMonthPackagesBought(), f.getMonthPackageInterest(), f.getMonthPackagePrincipal(), f.getMonthPackageLosses(), f.getPackageOrder()};
    }
    static final String[] MENDS_FIGURES = {"bought", "interest", "principal", "losses", "this month's bought", "this month's interest", "this month's principal", "this month's losses", "order"};

    /**
     * 8. The review's mends: a currency reform divides each package figure on the fund's books once, and the interest its packages paid it
     * is part of what it earns (P1-6 and P2-8).
     */
    static void mends() {
        System.out.println("--- 8. the review's mends ---");
        Game g = SaveFileCheck.sellingCity("package-check-mends");
        TreasuryFund f = g.getFund();
        double cent = MoneyAudit.CENT / g.getDenomination().getUnit();
        // What it earns: the month's dividends, coupons and the net interest of its packages, paid to the treasury at the next month's top.
        g.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS);
        new Month(g, true);
        double interest = f.getMonthPackageInterest();
        double earned = f.getMonthDividends() + f.getMonthCoupons() + interest;
        check("fixture: its packages paid the fund interest in the month, net of the bank's servicing, over ten cents (" + interest + ")", interest > 10 * cent);
        close("what it earns owes the treasury the month's package interest with the dividends and coupons (earnedOwed)", f.earnedOwed(), earned, cent);
        close("the Fund page's month income counts the month's package interest with the dividends, coupons and lending fees",
                FundView.portfolio(g).incomeLastMonth(), f.getMonthDividends() + f.getMonthCoupons() + f.getMonthLendingFees() + interest, cent);
        new Month(g, true);
        close("...and at the next month's top the closed month's package interest is due to the treasury with the rest (earnedDue, struck as the transfer's due)",
                f.getTransferDue(), earned, cent);

        // A reform, 1000:1: the fund's book in the new money is the old figure over 1000, and the save carries it.
        SaveFileCheck.quietly(() -> { g.fundPayIn(1e12); g.fundBuyPackages(1e12); });
        f.receivePackages(0, 0, 1000 * MoneyAudit.CENT);   // a loss the packages bore: no cash, and a figure to divide
        double[] before = packageFigures(f);
        double unitBefore = g.getDenomination().getUnit();
        boolean[] stands = new boolean[before.length];
        boolean all = true;
        for (int i = 0; i < before.length; i++) { stands[i] = before[i] > 10 * cent; all &= stands[i]; }
        check("fixture: each package figure on the fund's books is over ten cents before the reform, " + java.util.Arrays.toString(before)
                + " (" + java.util.Arrays.toString(stands) + "), the order among them", all);
        double factor = 1000;
        boolean reformed = DenominationCheck.force(g, factor);
        double unit = g.getDenomination().getUnit();
        check("fixture: the city reformed its currency 1000:1 (the unit " + unitBefore + " to " + unit + ")", reformed && Math.abs(unit - unitBefore * factor) <= 1e-9 * unit);
        double[] after = packageFigures(f);
        double newCent = MoneyAudit.CENT / unit;
        for (int i = 0; i < before.length; i++)
            close("a reform divides the fund's package " + MENDS_FIGURES[i] + " by 1000, once", after[i], before[i] / factor, newCent);

        GameFiles files = g.getGameFiles();
        check("fixture: the reformed city saves", SaveFileCheck.quietlyGet(() -> g.saveGame(10, "reformed with packages")).ok);
        Game back = new Game(files);
        SaveFileCheck.quietly(() -> back.loadGameSave(10));
        check("...and loads, in the new money (the unit " + back.getDenomination().getUnit() + ")",
                back.getLoadFailure() == null && Math.abs(back.getDenomination().getUnit() - unit) <= 1e-9 * unit);
        double[] reloaded = packageFigures(back.getFund());
        for (int i = 0; i < before.length; i++)
            close("the reloaded city reads the fund's package " + MENDS_FIGURES[i] + " as the reformed city had it", reloaded[i], after[i], newCent);
    }

    /**
     * 8. P1-2, a contract freed is not a contract repaid (LP1): the loans of the oldest uninsured contract a package is sold on lose every borrower before
     * the month's payments, as a leaving does (the home capture the flows make, and the position gone from its cell: HouseholdBalance.carryTheFlows(),
     * foldEmptyCells()), so free() drops the contract while it still owes. Its loans are the home market's pool's, so the package takes a claim on the
     * pool and bears the pool's share of its losses as any other claim does, and is paid no par for it; the month's audit closes.
     */
    static void freedContract() {
        System.out.println("--- 8. the review's mends: a contract freed is not a contract repaid ---");
        Game g = SaveFileCheck.sellingCity("package-check-freed");
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeContracts contracts = hb.homeContracts();
        double cent = MoneyAudit.CENT / g.getDenomination().getUnit();
        LoanPackage.Sold oldest = null;
        for (LoanPackage.Sold p : g.getBank().packages().packages()) {
            HomeContracts.Contract c = contractOf(contracts, p);
            if (p.kind == LoanPackage.Kind.UNINSURED && c != null && c.owes > 0 && c.left > 1 && (oldest == null || p.contract < oldest.contract)) oldest = p;
        }
        check("fixture: a package is sold on an uninsured contract that still owes and has payments left", oldest != null);
        if (oldest == null) return;
        int id = oldest.contract, month = oldest.month;
        HomeContracts.Contract x = contracts.get(false, id);
        double owesBefore = x.owes;
        int leftBefore = x.left;
        // Every position that carries a loan on it (or on an older contract, which free() would have to drop first) leaves its cell, its homes captured as a leaver's are.
        int holders = 0, gone = 0;
        double households = 0;
        for (Household c : hb.cells()) {
            for (java.util.Iterator<Map.Entry<Household.HomeKey, Household.HomePosition>> it = c.homes.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<Household.HomeKey, Household.HomePosition> h = it.next();
                Household.HomePosition pos = h.getValue();
                if (h.getKey().insured() || pos.lent == null || pos.from > id) continue;
                if (pos.lentOn(id) > 0) { holders++; households += c.households(); }
                hb.captureOutboundHomes(h.getKey(), pos, c.households());
                it.remove();
                gone++;
            }
        }
        check("fixture: households carried loans on contract " + id + " of month " + month + " in " + holders + " positions (" + households + " households), "
                + gone + " positions in all left their cells", holders > 0);
        Month m = new Month(g, true);
        double freed = contracts.freedOwes(false, id, month);
        check("fixture: free() dropped the contract while a dollar first lent on it owed " + freed + " (it owed " + owesBefore + " before the month's payment and had "
                + leftBefore + " payments left)", freed > 0 && leftBefore > 1);
        int on = 0, freedOnes = 0, lived = 0, dust = 0;
        double worstClaim = 0, worstPrincipal = 0, worstLosses = 0, claims = 0, poolPaid = 0;
        boolean claimStands = true;
        double settled = m.settled(false), lost = Math.min(settled, m.written[0]);
        for (LoanPackage.Sold p : m.was.live) {
            Double f = m.freedBy.get(p.id);
            if (p.kind != LoanPackage.Kind.UNINSURED || f == null || f.isNaN()) continue;
            freedOnes++;
            if (p.contract == id && p.month == month) on++;
            LoanPackage.Sold q = m.after.get(p.id);
            double share = m.share(p), schedule = p.lent * (p.owes - f);
            if (q == null) {                                                     // settleUp's rule: under a cent on a loan and in the pool, on a gone contract, it is paid at par and ends
                if (m.claim(p) - share * settled < cent && p.balance < cent) dust++;
                else claimStands = false;
                continue;
            }
            lived++;
            claimStands &= q.inMarket > 0;
            claims += q.inMarket;
            poolPaid += q.principal - p.principal - schedule + q.losses - p.losses;
            worstClaim = Math.max(worstClaim, Math.abs(q.inMarket - (m.claim(p) - share * settled)));            // it kept what the pool did not pay it
            worstPrincipal = Math.max(worstPrincipal, Math.abs(q.principal - p.principal - schedule - share * (settled - lost)));   // principal: the schedule's cut and the pool's share, no par
            worstLosses = Math.max(worstLosses, Math.abs(q.losses - p.losses - share * lost));                    // and the pool's share of its losses
        }
        System.out.printf("   the pool of uninsured loans for sale: %.6f before, %.6f settled, %.6f of it lost; the packages on freed contracts hold %.6f of it and were paid %.6f by it%n",
                m.pool(false), settled, lost, claims, poolPaid);
        check("fixture: a package was sold on the freed contract (" + on + " of them, " + freedOnes + " packages in all on freed contracts)", on > 0 && freedOnes >= on);
        check("each of the " + freedOnes + " packages on a freed contract lives on with a claim on the pool (" + lived + " do; " + dust + " left under a cent, paid at par and ended by settleUp's rule): the dollars it first lent x what a dollar owed, less what the pool settled of its share (worst gap "
                + worstClaim + ", in all " + claims + ")", claimStands && lived + dust == freedOnes && lived > 0 && claims > 10 * cent && worstClaim <= cent);
        check("...and it was paid no par for those loans: its principal is the schedule's cut and the pool's share (worst gap " + worstPrincipal + ")", lived > 0 && worstPrincipal <= cent);
        check("...it bears the pool's share of the losses, as any other claim does (the pool lost " + lost + " of what it settled in the month; worst gap " + worstLosses + ")", lived > 0 && worstLosses <= cent);
        check("the month's money audit closes to the cent with a contract freed (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));
    }

    /** LP1: the share of its contract balance a leaver of the arrears fixture is behind on (principal owed beside the contract). */
    static final double BEHIND = 0.02;
    /** LP1: the months of the contracts' interest a leaver of the arrears fixture owes besides, unpaid. */
    static final double BEHIND_INTEREST_MONTHS = 1;
    /** LP1: the months the arrears fixture plays on: the one the leavers come in, and one more. */
    static final int SALE_MONTHS = 2;
    /** Fraction of the uninsured leavers' homes that Real Estate buys each month of the matched sale fixture. */
    static final double SALE_SHARE = 0.2;
    /** LP1: the share of its class's quote that what is owed on a home of a leaver of the arrears fixture may be at most, so that what the sale fetches pays all of it. */
    static final double ROOM = 0.9;

    /** The oldest uninsured package whose contract still owes and has payments left (freedContract()'s pick), or null. */
    static LoanPackage.Sold oldestUninsured(Game g) {
        HomeContracts contracts = g.getHouseholdBalance().homeContracts();
        LoanPackage.Sold oldest = null;
        for (LoanPackage.Sold p : g.getBank().packages().packages()) {
            HomeContracts.Contract c = contractOf(contracts, p);
            if (p.kind == LoanPackage.Kind.UNINSURED && c != null && c.owes > 0 && c.left > 1 && (oldest == null || p.contract < oldest.contract)) oldest = p;
        }
        return oldest;
    }

    /**
     * The arrears fixture's leavers: the uninsured positions of the cell with the most households owing on contract `id` that carry a loan on it leave their cell, their homes
     * captured as a leaver's are. Where `behind`, each is first behind on BEHIND of its contract balance and owes BEHIND_INTEREST_MONTHS of the contracts' interest unpaid
     * (latePrincipal at the position's rate, owedLoan: what a month it could not pay leaves). Returns, summed over the households that left: their number, the contracts' balance
     * they take, and the late principal, its rate weight and the interest owed that the fixture added; then (LP1, the exit month's interest) the contracts' part of the
     * rate weight they take, and the arrears (late principal and interest owed) they already carried when they were picked.
     */
    static double[] leave(Game g, int id, boolean behind) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        Household most = null;
        double mostOn = 0;
        for (Household c : hb.cells()) {
            double on = 0;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                if (!h.getKey().insured() && sells(hm, h.getKey(), h.getValue())) on += h.getValue().lentOn(id) * c.households();
            if (on > mostOn) { mostOn = on; most = c; }
        }
        double[] sums = new double[7];
        if (most == null) return sums;
        double hh = most.households();
        for (java.util.Iterator<Map.Entry<Household.HomeKey, Household.HomePosition>> it = most.homes.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Household.HomeKey, Household.HomePosition> h = it.next();
            Household.HomePosition pos = h.getValue();
            if (h.getKey().insured() || !(pos.lentOn(id) > 0) || !sells(hm, h.getKey(), pos)) continue;
            sums[6] += hh * (pos.latePrincipal + pos.owedLoan);
            if (behind) {
                double rate = pos.balance > 0 ? pos.rateWeight / pos.balance : 0;
                double late = BEHIND * (pos.balance - pos.latePrincipal), owed = BEHIND_INTEREST_MONTHS * (pos.rateWeight - pos.lateRate) / 12;
                pos.latePrincipal += late; pos.lateRate += late * rate; pos.owedLoan += owed;
                pos.balance += late; pos.rateWeight += late * rate;
                pos.behind = pos.homes;
                sums[2] += hh * late; sums[3] += hh * late * rate; sums[4] += hh * owed;
            }
            sums[0] += hh; sums[1] += hh * (pos.balance - pos.latePrincipal); sums[5] += hh * (pos.rateWeight - pos.lateRate);
            hb.captureOutboundHomes(h.getKey(), pos, hh);
            it.remove();
        }
        return sums;
    }

    /** What the home market's cohorts carry of arrears, all kinds: the late loan, the rate weight it bears and the interest owed on it first (LP1). */
    static double[] standingLate(Game g) {
        double[] s = new double[3];
        for (HomeMarket.Cohort c : HomeMarketCheck.marketOf(g).cohorts()) { s[0] += c.lateLoan; s[1] += c.lateRate; s[2] += c.lateInterest; }
        return s;
    }

    /** Whether a position's homes would sell for what is owed on them with room to spare: its contracts' balance a home is under ROOM of its class's quote. */
    static boolean sells(HomeMarket hm, Household.HomeKey key, Household.HomePosition pos) {
        return pos.homes > 0 && (pos.balance - pos.latePrincipal) / pos.homes <= ROOM * hm.quote(new HousingInventory.Key(key.recipe(), key.dwelling()));
    }

    /** A live package of a saved book by its id, or null. */
    static LoanPackage.Sold byId(LoanPackage.Book book, int id) {
        for (LoanPackage.Sold p : book.live) if (p.id == id) return p;
        return null;
    }

    /**
     * 8. P1-1, the arrears are recovered once (LP1): the bank advanced what a borrower behind did not pay to the holders on the schedule, so when his home goes to the
     * market's pool what the sale recovers of the arrears reimburses the bank first, and the holders share the contract's part alone. Two cities built alike: in one the
     * positions on the oldest uninsured sold contract of the cell with most of it fall behind (late principal, interest owed) and leave, in the other (the control) they leave
     * as they are. Real Estate buys the same fraction of the leavers' homes in both cities for SALE_MONTHS. Holding demand fixed lets the second sale test the
     * settlement of the arrears that carried forward after the first. Each holder is paid what it would have been without the
     * arrears (principal and interest), and the loans it was sold are paid once; the bank is paid the arrears the sales recovered (interest and principal); the audit closes.
     */
    static void arrearsRecovery() {
        System.out.println("--- 8. the review's mends: an arrears recovery ---");
        Game a = SaveFileCheck.sellingCity("package-check-arrears"), b = SaveFileCheck.sellingCity("package-check-control");
        LoanPackage.Sold oldest = oldestUninsured(a), alike = oldestUninsured(b);
        check("fixture: both cities, built alike, sold a package on the same uninsured contract that owes and has payments left", oldest != null && alike != null && oldest.id == alike.id && oldest.contract == alike.contract);
        if (oldest == null || alike == null) return;
        double[] behind = leave(a, oldest.contract, true), kept = leave(b, oldest.contract, false);
        double sizes = behind[1] + behind[2] + behind[4], eps = tol(sizes);
        System.out.printf("   the cell's %.4f households on contract %d leave: %.6f of the contracts' balance, behind %.6f of principal (rate weight %.6f) and owing %.6f of interest%n",
                behind[0], oldest.contract, behind[1], behind[2], behind[3], behind[4]);
        check("fixture: households carried loans on the contract and left behind on principal and interest, and the control's left as they were, with the same contracts' balance",
                behind[0] > 0 && behind[2] > 100 * TIGHT && behind[4] > 100 * TIGHT && kept[0] == behind[0] && kept[2] == 0 && Math.abs(kept[1] - behind[1]) <= eps);
        matchedSales(a);
        matchedSales(b);
        double received = 0, receivedInterest = 0, bankPrincipal = 0, bankInterest = 0, accrual = 0, standing = behind[3], intakeGap = 0, poolGap = 0, writtenGap = 0;
        double worstInterest = 0, worstPrincipal = 0, worstClaim = 0, worstLosses = 0, worstOnce = 0, gotMore = 0;
        int holders = 0, months = 0;
        boolean closed = true;
        double[] late = new double[3], control = new double[3];
        for (int i = 0; i < SALE_MONTHS; i++) {
            Month ma = new Month(a, i % 2 == 0), mb = new Month(b, i % 2 == 0);
            months++;
            HomeMarket marketA = HomeMarketCheck.marketOf(a), marketB = HomeMarketCheck.marketOf(b);
            close("the fixture's matched outbound homes sold in month " + ma.number, marketA.flow("homes outbound"), marketB.flow("homes outbound"), TIGHT);
            close("the fixture's matched outbound sale proceeds in month " + ma.number, marketA.flow("value outbound"), marketB.flow("value outbound"), TIGHT);
            check("the fixture's partial sale in month " + ma.number + " recovered principal and interest from the arrears",
                    marketA.flow("homes outbound") > 0 && ma.claimPrincipal - mb.claimPrincipal > 100 * TIGHT && ma.claimInterest - mb.claimInterest > 100 * TIGHT);
            accrual += standing;                                                    // the arrears that stand at the month's accrual each bear a month of interest (the cohort accrues before it sells)
            closed &= Math.abs(ma.residual) <= MoneyAudit.tolerance(ma.auditSize) && Math.abs(mb.residual) <= MoneyAudit.tolerance(mb.auditSize);
            writtenGap = Math.max(writtenGap, Math.abs(ma.written[0] - mb.written[0]) + Math.abs(ma.lossInsured - mb.lossInsured));
            intakeGap = Math.max(intakeGap, Math.abs(ma.intake[0] - mb.intake[0]));
            poolGap = Math.max(poolGap, Math.abs(ma.pool(false) - mb.pool(false)) + Math.abs(ma.settled(false) - mb.settled(false)));
            received += ma.claimPrincipal - mb.claimPrincipal; receivedInterest += ma.claimInterest - mb.claimInterest;
            bankPrincipal += ma.homeRepaid - mb.homeRepaid; bankInterest += ma.homeInterest - mb.homeInterest;
            for (LoanPackage.Sold p : ma.was.live) {
                LoanPackage.Sold pb = byId(mb.was, p.id), qa = ma.after.get(p.id), qb = mb.after.get(p.id);
                if (p.kind != LoanPackage.Kind.UNINSURED || pb == null || qa == null || qb == null) continue;
                if (ma.claim(p) > p.inMarket) holders++;
                double interest = (qa.interest - p.interest) - (qb.interest - pb.interest);
                worstInterest = Math.max(worstInterest, Math.abs(interest)); gotMore = Math.max(gotMore, interest);
                worstPrincipal = Math.max(worstPrincipal, Math.abs((qa.principal - p.principal) - (qb.principal - pb.principal)));
                worstClaim = Math.max(worstClaim, Math.abs(qa.inMarket - qb.inMarket));
                worstLosses = Math.max(worstLosses, Math.abs((qa.losses - p.losses) - (qb.losses - pb.losses)));
                worstOnce = Math.max(worstOnce, Math.abs((qa.principal + qa.losses + qa.balance + qa.inMarket) - (p.principal + p.losses + p.balance + p.inMarket)));
            }
            late = standingLate(a); control = standingLate(b);
            standing = late[1] - control[1];
            System.out.printf("   month %d: pool %.6f (the control's %.6f), settled %.6f (%.6f), intake %.6f (%.6f); the sales paid the bank %.6f of principal and %.6f of interest (control %.6f, %.6f); arrears standing %.6f of principal, %.6f of interest owed first (control %.6f, %.6f)%n",
                    ma.number, ma.pool(false), mb.pool(false), ma.settled(false), mb.settled(false), ma.intake[0], mb.intake[0], ma.claimPrincipal, ma.claimInterest, mb.claimPrincipal, mb.claimInterest,
                    late[0], late[2], control[0], control[2]);
        }
        double recovered = behind[2] - (late[0] - control[0]), owedFirst = behind[4] + accrual / 12, recoveredInterest = owedFirst - (late[2] - control[2]);
        System.out.printf("   the sales recovered %.6f of the %.6f of principal in arrears and %.6f of the %.6f of interest owed on them; worst gaps against the control: interest %.9f (the holders got up to %.9f more), principal %.9f, claim %.9f, losses %.9f, once %.12f, intake %.9f, pool %.9f, written off %.9f%n",
                recovered, behind[2], recoveredInterest, owedFirst, worstInterest, gotMore, worstPrincipal, worstClaim, worstLosses, worstOnce, intakeGap, poolGap, writtenGap);
        check("fixture: the sales recovered a part of the arrears and not all (principal " + recovered + " of " + behind[2] + ", interest " + recoveredInterest + " of " + owedFirst + "), with " + holders + " package-months of claims on the pool",
                recovered > 100 * TIGHT && recovered < behind[2] - 100 * TIGHT && recoveredInterest > 100 * TIGHT && holders > 0);
        check("fixture: what sold paid everything it owed, as it does in the control (written off, past the control's, " + writtenGap + ")", writtenGap <= TIGHT);
        check("the pool takes in the contracts' part alone: the loans taken in and settled are the control's (worst gap " + (intakeGap + poolGap) + ", the arrears' principal is " + behind[2] + ")", intakeGap + poolGap <= TIGHT);
        check("each holder was paid in interest what it was paid without the arrears: none of the arrears' interest, owed or borne, reached it (worst gap " + worstInterest + ", up to " + gotMore + " more)", worstInterest <= TIGHT);
        check("...and in principal, and kept the claim and bore the losses it would have (worst gaps " + worstPrincipal + ", " + worstClaim + ", " + worstLosses + ")",
                worstPrincipal <= TIGHT && worstClaim <= TIGHT && worstLosses <= TIGHT);
        check("...the loans it was sold are paid once: principal + losses + what is on its contract + its claim on the pool does not move with the sale (worst gap " + worstOnce + ")", worstOnce <= eps);
        close("the bank was paid the arrears' principal that the sales recovered (the sales' claims, over the control's)", received, recovered, TIGHT);
        close("...and the interest owed on them, and what they bore while they stood", receivedInterest, recoveredInterest, TIGHT);
        close("...it took them in as home mortgage principal repaid", bankPrincipal, recovered, TIGHT);
        close("...and as interest", bankInterest, recoveredInterest, TIGHT);
        check("the money audit closes to the cent in each of the " + months + " months, in both cities", closed);
    }

    /** Fixed cash demand for the leavers' homes. Continuing borrowers can service their contracts from savings. */
    static void matchedSales(Game g) {
        for (Household c : g.getHouseholdBalance().cells()) {
            double balance = 0;
            for (Household.HomePosition p : c.homes.values()) balance += p.owed();
            c.savings = Math.max(c.savings, 2 * balance);
        }
        HomeMarket market = HomeMarketCheck.marketOf(g);
        market.holdQuotes(true);
        market.setHouseholdBuying(false);
        market.setPurchasesForHarness((context, listings) -> {
            for (HomeMarket.Listing listing : listings) {
                if (listing.kind != HomeMarket.Kind.OUTBOUND) continue;
                for (HomeMarket.Cohort c : listing.cohorts) {
                    if (c.insured || !(c.balance > 0)) continue;
                    HomeMarket.Listing sale = new HomeMarket.Listing(c, c.key(), false, c.homes, listing.price);
                    market.close(context, sale, SALE_SHARE * sale.left, null, 0);
                }
            }
        });
    }

    /** LP1: the contracts' part of the rate weight (rate x balance) that the home market's uninsured leavers' rows hold: a month of interest on them is a twelfth of it. */
    static double leaversRate(HomeMarket hm) {
        double w = 0;
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.OUTBOUND && !c.insured) w += c.rateWeight - c.lateRate;
        return w;
    }

    /**
     * 8. P1-1, the exit month's interest is paid once (LP1): a position that leaves before the month is billed (a leaver, an estate, a spare home: intakeFlows()) pays nobody
     * this month's interest, the bank advances it to the holders on the contract's schedule (passThrough), and the home market's row accrues the same month on the contracts'
     * part when it takes it in, so the pool's sale of it would pay the holders that month again. Two cities built alike: in one the positions on the oldest uninsured sold
     * contract of the cell with most of it leave owing no arrears (the leavers' capture, as freedContract() has it), in the other (the control) nobody does. Played on for
     * SALE_MONTHS, the households buying part of what the leavers leave in the exit month. What the sales add to the pool's interest over the control's is only what the
     * rows accrued after the exit month (a month of the rate weight that sold, for each month it stood since), the exit month's own having gone to the bank that advanced it;
     * and the holders are paid, over what the contract paid them, the pool's share of that. The audit closes.
     */
    static void exitMonth() {
        System.out.println("--- 8. the review's mends: an exit month's interest, paid once ---");
        Game a = SaveFileCheck.sellingCity("package-check-exit"), b = SaveFileCheck.sellingCity("package-check-exit-control");
        HomeMarket hm = HomeMarketCheck.marketOf(a);
        LoanPackage.Sold oldest = oldestUninsured(a), alike = oldestUninsured(b);
        check("fixture: both cities, built alike, sold a package on the same uninsured contract that owes and has payments left", oldest != null && alike != null && oldest.id == alike.id && oldest.contract == alike.contract);
        if (oldest == null || alike == null) return;
        double cent = MoneyAudit.CENT / a.getDenomination().getUnit(), held = leaversRate(hm);
        double[] out = leave(a, oldest.contract, false);
        double advance = out[5] / 12;
        held += out[5];
        System.out.printf("   %.4f households on contract %d leave: %.6f of the contracts' balance at a rate weight of %.6f (a month's interest %.9f), carrying %.12f of arrears%n",
                out[0], oldest.contract, out[1], out[5], advance, out[6]);
        check("fixture: households carried loans on the contract and left owing no arrears, with a month's interest on them of over ten cents (" + advance + "), and the control's stayed", out[0] > 0 && out[6] <= 100 * TIGHT && advance > 10 * cent);
        double worstPool = 0, worstHolders = 0, soldFirst = 0, accrued = 0;
        boolean closed = true;
        for (int i = 0; i < SALE_MONTHS; i++) {
            Month ma = new Month(a, i % 2 == 0), mb = new Month(b, i % 2 == 0);
            double now = leaversRate(hm);
            if (i == 0) soldFirst = 1 - now / held;
            double expected = mb.collected[0] + i * (held - now) / 12;          // the control's own, and a month of what sold for each month since the exit month's (the exit month's went to the bank)
            accrued += i * (held - now) / 12;
            held = now;
            double paidOut = 0, owedOut = 0;
            for (LoanPackage.Sold p : ma.was.live) {
                LoanPackage.Sold q = ma.after.get(p.id);
                if (p.kind != LoanPackage.Kind.UNINSURED || !ma.plain(p)) continue;
                paidOut += (q.interest - p.interest) - p.lent * p.owes * p.rate / 12;         // what the pool paid it beside the contract's month
                owedOut += ma.share(p) * expected;
            }
            worstPool = Math.max(worstPool, Math.abs(ma.collected[0] - expected));
            worstHolders = Math.max(worstHolders, Math.abs(paidOut - owedOut));
            closed &= Math.abs(ma.residual) <= MoneyAudit.tolerance(ma.auditSize) && Math.abs(mb.residual) <= MoneyAudit.tolerance(mb.auditSize);
            System.out.printf("   month %d: the pool's interest collected %.9f (the control's %.9f, the rows' accrual since the exit month %.9f), the holders were paid %.9f of it beside the contract's (the pool's shares %.9f); the leavers' rows hold %.6f of the rate weight%n",
                    ma.number, ma.collected[0], mb.collected[0], i * (held - now) / 12, paidOut, owedOut, now);
        }
        check("fixture: the leavers' rows sold a part of their homes in the exit month, and the interest they paid then is over four cents (" + soldFirst * advance + ")", soldFirst > 0 && soldFirst < 1 && soldFirst * advance > 4 * cent);
        check("the pool's interest collected in each month is the control's with what the rows accrued after the exit month alone: the exit month's was the contract's, which the holders were paid (to a quarter of a cent; worst gap " + worstPool + ", the later accrual " + accrued + ")", worstPool <= cent / 4);
        check("...so each holder was paid the contract's interest through the exit month and the pool's share of the accrual after it, not the exit month twice (worst gap " + worstHolders + ")", worstHolders <= cent / 4);
        check("the money audit closes to the cent in each of the " + SALE_MONTHS + " months, in both cities", closed);
    }

    /** LP1: the share of its contract principal an owner of the partial-repayment fixture is behind on (the bank's advance): ten in a hundred. */
    static final double ADVANCED = 0.1;

    /** The principal the bank advanced on the households' loans: the positions' late principal, and the home market's rows' (LP1). */
    static double advanced(Game g) {
        double late = 0;
        for (Household c : g.getHouseholdBalance().cells()) for (Household.HomePosition p : c.homes.values()) late += c.households() * p.latePrincipal;
        for (HomeMarket.Cohort c : HomeMarketCheck.marketOf(g).cohorts()) late += c.lateLoan;
        return late;
    }

    /** The contracts' part of what the households owe, struck from the dollars first lent on each contract and what a dollar of it owes (LP1), both kinds. */
    static double contractLoans(Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        double s = 0;
        for (boolean insured : new boolean[] {false, true}) {
            double[] lent = hb.lentByContract(insured), owes = hb.homeContracts().owes(insured);
            for (int i = 0; i < Math.min(lent.length, owes.length); i++) s += lent[i] * owes[i];
        }
        return s;
    }

    /** The housing recipe the households' uninsured loans on a contract are mostly on, or -1 (destroyedHome()'s pick). */
    static int templateOn(Game g, int contract) {
        Map<Integer, Double> onRecipe = new HashMap<>();
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                if (!h.getKey().insured() && !h.getKey().lost()) onRecipe.merge(h.getKey().recipe(), h.getValue().lentOn(contract) * c.households(), Double::sum);
        int recipe = -1;
        double most = 0;
        for (Map.Entry<Integer, Double> e : onRecipe.entrySet()) if (e.getValue() > most) { most = e.getValue(); recipe = e.getKey(); }
        return recipe;
    }

    /**
     * 8. P1-1, a home destroyed whose owners pay part of the principal reimburses the bank's advance first (LP1): the owners of the oldest sold uninsured contract's template are
     * each behind on ADVANCED of their contracts' principal (the bank advanced it to the holders on the schedule), owe nothing else, and have saved a share of a home's loan with the
     * lot's money cut to nothing (the treasury has no cash for the plots), so that each pays part of the principal and no more. Half the structures burn. `pastArrears` false: each
     * pays less than its arrears, so the principal paid is all the bank's and the contracts' loans are untouched, none going to the pool; true: each pays all its arrears and part of the
     * contracts' loans, so the bank is paid its advance and the pool takes in what is past it. The bank's advance falls by what the owners paid of it, the pool's intake waits for the
     * next step at what they paid past it, the contracts' loans left are the whole of them less that, and the audit of the month after closes.
     */
    static void partialDestruction(String label, boolean pastArrears) {
        System.out.println("--- 8. the review's mends: a home destroyed, its owners paying " + (pastArrears ? "past" : "within") + " the bank's advance ---");
        Game g = SaveFileCheck.sellingCity(label);
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        BuildingManager bm = g.getBuildingManager();
        LoanPackage.Book book = g.getBank().packages();
        LoanPackage.Sold oldest = oldestUninsured(g);
        double cent = MoneyAudit.CENT / g.getDenomination().getUnit();              // the sums are held to it, not to TIGHT: the destroyed rows of spare homes draw on a cell's savings before its owners do
        check("fixture: the bank sold a package on an uninsured contract that owes and has payments left", oldest != null);
        if (oldest == null) return;
        int recipe = templateOn(g, oldest.contract);
        BuildingsTemplate t = recipe < 0 ? null : bm.getTemplate(recipe);
        check("fixture: households carry loans on that contract, in a housing template (" + recipe + ")", t != null && t.getHousingRecipe() != null);
        if (t == null || t.getHousingRecipe() == null) return;
        long exposed = bm.getQuantity(t.getId()) - bm.getControl().closingOf(t.getId()), n = Math.max(1, exposed / 2);
        double x = Math.min(1, (double) n / exposed);
        // the owners: each position of the template falls behind on ADVANCED of its contracts' principal and owes nothing else; a cell has saved ADVANCED / 2 of the least a home of it owes
        // (within) or 1.5 x ADVANCED of the most (past), per home, which is all that pays of it (a home's savings are the cell's, per household)
        record Owned(Household cell, Household.HomeKey key, Household.HomePosition pos) { }
        List<Owned> owned = new ArrayList<>();
        for (Household c : hb.cells()) {
            double low = Double.MAX_VALUE, high = 0;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) {
                Household.HomePosition pos = h.getValue();
                if (h.getKey().recipe() != recipe || h.getKey().lost() || !(pos.homes > 0) || !(pos.balance > 0) || !(c.households() > 0)) continue;
                double contract = pos.balance - pos.latePrincipal, rate = pos.rateWeight / pos.balance, late = ADVANCED * contract;
                low = Math.min(low, contract / pos.homes); high = Math.max(high, contract / pos.homes);
                pos.latePrincipal += late; pos.lateRate += late * rate; pos.balance += late; pos.rateWeight += late * rate;
                pos.owedLoan = pos.owedFee = pos.owedTax = pos.owedCost = pos.behind = 0;                       // none counted behind: no default takes loans off the contracts in the month after
                owned.add(new Owned(c, h.getKey(), pos));
            }
            if (high > 0) c.savings = pastArrears ? 1.5 * ADVANCED * high : 0.5 * ADVANCED * low;
        }
        double expectLate = 0, expectPaid = 0, arrears = 0, contracts = 0;
        double[] expectIntake = new double[2];
        boolean placed = !owned.isEmpty();
        for (Owned o : owned) {
            double hh = o.cell.households() * x, late = hh * o.pos.latePrincipal, whole = hh * o.pos.balance;
            double money = Math.min(whole, hh * o.pos.homes * o.cell.savings), latePaid = Math.min(money, late);
            expectLate += latePaid; expectPaid += money; expectIntake[o.key.insured() ? 1 : 0] += money - latePaid;
            arrears += late; contracts += whole - late;
            placed &= pastArrears ? money >= late && money < whole : money <= late;
        }
        System.out.printf("   %d positions of template %d owe %.6f of the contracts' principal and %.6f of the bank's advance; their savings pay %.6f of it: %.6f to the bank, %.6f (uninsured) and %.6f (insured) to the pool%n",
                owned.size(), recipe, contracts, arrears, expectPaid, expectLate, expectIntake[0], expectIntake[1]);
        check("fixture: every owner pays " + (pastArrears ? "all its arrears and part of the rest" : "part of its arrears alone") + ", with " + expectPaid + " paid in all of " + arrears + " in arrears", placed && expectPaid > 100 * TIGHT
                && (pastArrears ? expectIntake[0] + expectIntake[1] > 100 * TIGHT : expectPaid < arrears));
        g.setCashForTest(0);                                                        // no money for the plots: the lot pays nothing, and the owners' own savings are all that is paid
        double rowLoans = 0;                                                        // the destroyed rows of spare and traded homes whose owners are short re-lend what they cannot pay (soldShort()), a little more on the contracts
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.recipe == recipe && (c.kind == HomeMarket.Kind.SPARE || c.kind == HomeMarket.Kind.TRADE)) rowLoans += x * c.balance;
        double lateWas = advanced(g), loansWas = contractLoans(g);
        double savedWas = hm.flow(HomeMarket.PAID_FROM_SAVINGS);
        long gone = g.homesDestroyed(t, n);
        double lateNow = advanced(g), loansNow = contractLoans(g);
        double[][] pending = book.forSave().pending;
        savedWas = hm.flow(HomeMarket.PAID_FROM_SAVINGS) - savedWas;
        check("fixture: half the structures of the template (" + n + " of " + exposed + ") burn", exposed > 0 && gone == n);
        close("fixture: the owners paid what their savings reached, and the lot nothing", savedWas, expectPaid, cent);
        close("the bank's advance fell by what the owners paid of it, which is reimbursed first", lateWas - lateNow, expectLate, cent);
        close("the pool takes in what was paid past the advance: the contracts' loans paid off (uninsured)", pending[0][0], expectIntake[0], cent);
        close("...and the insured's", pending[1][0], expectIntake[1], cent);
        close("the contracts' loans left owing are all of them but what went to the pool (to the cent, and what the destroyed rows' owners re-lend, at most " + rowLoans + ")", loansNow, loansWas - expectIntake[0] - expectIntake[1], cent + rowLoans);
        Month m = new Month(g, true);
        double rose = 0;
        for (LoanPackage.Sold p : m.was.live) if (p.kind != LoanPackage.Kind.CARDS && m.plain(p)) rose += Math.max(0, m.claim(p) - p.inMarket);
        double bound = m.intake[0] + m.intake[1] + expectIntake[0] + expectIntake[1] + cent;       // the loans that left the contracts: the month's own flows' and the destruction's
        System.out.printf("   the month: the holders' claims rose by %.9f (the loans that left the contracts: %.9f taken in by the month, %.9f and %.9f by the destruction)%n", rose, m.intake[0] + m.intake[1], expectIntake[0], expectIntake[1]);
        check("the holders' claims rose by no more than the loans that left the contracts" + (pastArrears ? "" : " (none of what the owners paid, all within the advance, did)") + " (" + rose + " of " + bound + ")", rose <= bound);
        if (pastArrears) check("...and with the loans paid off past the advance they did rise (" + rose + ")", rose > cent);
        check("the money audit closes to the cent in the month (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));
    }

    /** The contracts' loans (balance less late principal) of the households' uninsured or insured positions of a recipe, that a share x of its homes lost would take: what their owners pay off if they pay all. */
    static double contractPart(Game g, int recipe, boolean insured, double x) {
        double s = 0;
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) {
                Household.HomePosition pos = h.getValue();
                if (h.getKey().recipe() == recipe && h.getKey().insured() == insured && !h.getKey().lost() && pos.homes > 0 && c.households() > 0)
                    s += c.households() * x * Math.max(0, pos.balance - pos.latePrincipal);
            }
        return s;
    }

    /**
     * 8. P1-3, what a home destroyed settles is the pool's intake (LP1): a home is destroyed between months (REV-HO1 8: Game.homesDestroyed), and its owners pay what they
     * owe from the lot and their savings, the contracts' loans going back to the bank; the pool's own rows of the template are settled by the lot, which pays their interest
     * and does not reach all they owe. The village's pool of uninsured loans holds only the dust of its trades (rows of the template among them), and the owners of the
     * template carry the oldest sold uninsured contract and have saved what they owe. The market's rows have stood UNSOLD months on the market, owing their charges and
     * interest (WRS1: a lot's sale takes whole rows oldest first, so the rows it leaves are its newest and owe next to none; the rows that had stood months unsold were
     * main's path, and once HL2 took the owners' arrears to dust nothing else paid interest). Half its structures burn. What waits for the pool is the owners' contract loans and
     * the interest and the losses of the pool's rows, as the sales' own flows booked them; a save and a load keep it, and a reform divides it. The month after, each
     * holder is paid its share of the pool with the month's own: the contract dollars that left the city's positions as principal (its claim back to where it was, within
     * the month's own loans in the pool), and the interest and losses of the rows destroyed; what waited is cleared, and the audit closes.
     */
    static void destroyedHome() {
        System.out.println("--- 8. the review's mends: a home destroyed ---");
        Game g = SaveFileCheck.sellingCity("package-check-destroyed");
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        BuildingManager bm = g.getBuildingManager();
        LoanPackage.Book book = g.getBank().packages();
        LoanPackage.Sold oldest = oldestUninsured(g);
        check("fixture: the bank sold a package on an uninsured contract that owes and has payments left", oldest != null);
        if (oldest == null) return;
        Map<Integer, Double> onRecipe = new HashMap<>();                            // the template the households' loans on that contract are mostly on
        for (Household c : hb.cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                if (!h.getKey().insured() && !h.getKey().lost()) onRecipe.merge(h.getKey().recipe(), h.getValue().lentOn(oldest.contract) * c.households(), Double::sum);
        int recipe = -1;
        double most = 0;
        for (Map.Entry<Integer, Double> e : onRecipe.entrySet()) if (e.getValue() > most) { most = e.getValue(); recipe = e.getKey(); }
        BuildingsTemplate t = recipe < 0 ? null : bm.getTemplate(recipe);
        check("fixture: households carry loans on that contract, in a housing template (" + recipe + ", " + most + " dollars first lent)", t != null && t.getHousingRecipe() != null && most > 0);
        if (t == null || t.getHousingRecipe() == null) return;
        long exposed = bm.getQuantity(t.getId()) - bm.getControl().closingOf(t.getId()), n = Math.max(1, exposed / 2);
        double x = Math.min(1, (double) n / exposed);
        double expect = contractPart(g, recipe, false, x), expectInsured = contractPart(g, recipe, true, x);
        double claimsOn = 0, rowLoans = 0;
        int rows = 0;
        for (LoanPackage.Sold p : book.live) if (p.kind == LoanPackage.Kind.UNINSURED) claimsOn += p.inMarket;
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.recipe == recipe && !c.insured && c.homes > 0) { rows++; rowLoans += c.balance - c.lateLoan; }
        double dust = Math.max(book.marketBefore[0], hm.contractLoans(false)) + claimsOn;
        check("fixture: the pool of uninsured loans holds only dust: the market holds " + hm.contractLoans(false) + ", the book's pool " + book.marketBefore[0] + ", the claims on it " + claimsOn
                + ", against the " + expect + " the owners will pay off", dust <= 1e-3 * expect);
        check("fixture (ii): ...and among it " + rows + " seller rows of the template, of " + rowLoans + " in uninsured loans", rows > 0 && rowLoans > 0);
        for (Household c : hb.cells()) {                                            // the owners can pay all they owe: each has saved twice what the dearest home of the template owes, and twice the debt on all its homes of it
            double owes = 0, dearest = 0;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) {
                if (h.getKey().recipe() != recipe || !(h.getValue().homes > 0)) continue;
                owes += h.getValue().owed();
                dearest = Math.max(dearest, h.getValue().owed() / h.getValue().homes);
            }
            if (owes > 0) c.savings = Math.max(c.savings, 2 * Math.max(owes, dearest));
        }
        for (int m = 0; m < UNSOLD; m++) hm.accrue();                               // the market's rows stand UNSOLD months, owing each month's interest and charges (WRS1)
        double owedInterest = 0;                                                    // the interest the households owed on the homes lost: their arrears' own, which is the bank's before it is the packages'
        for (Household c : hb.cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) if (h.getKey().recipe() == recipe && !h.getKey().lost() && h.getValue().homes > 0) owedInterest += c.households() * x * h.getValue().owedLoan;
        double[] tallies = {hm.intake(false), hm.interestCollected(false), hm.writtenOff(false), hm.intake(true), hm.interestCollected(true), hm.writtenOff(true)};
        double owedStill = hm.flow(HomeMarket.OWED_ON_LOST), interestPaid = hm.flow(HomeMarket.CLAIM_INTEREST), lostLoans = hm.flow(HomeMarket.LOSS_UNINSURED);
        check("fixture: half the structures of the template (" + n + " of " + exposed + ") burn, with uninsured loans in them (" + expect + " of the contracts', insured " + expectInsured + ")",
                expect > 100 * TIGHT && g.homesDestroyed(t, n) == n);
        interestPaid = hm.flow(HomeMarket.CLAIM_INTEREST) - interestPaid;
        lostLoans = hm.flow(HomeMarket.LOSS_UNINSURED) - lostLoans;
        double[][] pending = book.forSave().pending;
        System.out.printf("   what waits for the pool: uninsured %s, insured %s; the lot paid %.9f of interest and did not reach %.9f of the pool's rows' loans%n", java.util.Arrays.toString(pending[0]),
                java.util.Arrays.toString(pending[1]), interestPaid, lostLoans);
        check("fixture: the owners paid all they owed (nothing is owed still on the homes lost), and the rows paid interest of their own (" + (interestPaid - owedInterest)
                + " past the owners' arrears) and lost loans", hm.flow(HomeMarket.OWED_ON_LOST) - owedStill <= TIGHT && interestPaid - owedInterest > 100 * TIGHT && lostLoans > 10 * TIGHT);
        close("the contracts' loans the owners paid off wait for the pool's next step (uninsured)", pending[0][0], expect, tol(expect));
        close("...and the insured's", pending[1][0], expectInsured, tol(expectInsured));
        close("(ii) the interest the lot paid on the pool's rows waits for it too (both kinds: of the " + interestPaid + " paid in all, " + owedInterest + " was the households' arrears' own, the bank's first)", pending[0][1] + pending[1][1], interestPaid - owedInterest, tol(interestPaid));
        close("(ii) ...and the loans it did not reach, written off", pending[0][2] + pending[1][2], lostLoans, tol(lostLoans));
        check("the home market's own tallies are as they stood (it counts none of it twice)", tallies[0] == hm.intake(false) && tallies[1] == hm.interestCollected(false) && tallies[2] == hm.writtenOff(false)
                && tallies[3] == hm.intake(true) && tallies[4] == hm.interestCollected(true) && tallies[5] == hm.writtenOff(true));
        // what the claims will rise by, read off the contracts as the destruction left them
        HomeContracts contracts = hb.homeContracts();
        double[] cityLent = hb.lentByContract(false);
        Map<Integer, Double> kept = new HashMap<>();
        for (LoanPackage.Sold p : book.live) {
            HomeContracts.Contract c = contractOf(contracts, p);
            if (p.kind != LoanPackage.Kind.UNINSURED || c == null) continue;
            int at = c.id - contracts.first(false);
            kept.put(p.id, p.cityLent > 0 && at >= 0 && at < cityLent.length ? Math.min(1, cityLent[at] / p.cityLent) : 0);
        }

        // (iii) a save and a reload between the destruction and the month keep what waits; a reform divides it
        GameFiles files = g.getGameFiles();
        check("fixture: the city, its homes destroyed, saves", SaveFileCheck.quietlyGet(() -> g.saveGame(10, "a home destroyed")).ok);
        Game back = new Game(files);
        SaveFileCheck.quietly(() -> back.loadGameSave(10));
        double[][] reloaded = back.getBank().packages().forSave().pending;
        check("(iii) the city loads, and the book reads what waited for the pool as it did (uninsured " + java.util.Arrays.toString(reloaded[0]) + ")", back.getLoadFailure() == null
                && java.util.Arrays.equals(reloaded[0], pending[0]) && java.util.Arrays.equals(reloaded[1], pending[1]) && reloaded[0][0] > 0);
        LoanPackage.Book scaled = book.forSave();
        scaled.redenominate(1.0 / 1000);
        boolean divided = true;
        for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) divided &= Math.abs(scaled.pending[k][i] - pending[k][i] / 1000) <= 1e-9 * pending[k][i] / 1000;
        check("a reform's factor divides what waits, as every sum the book keeps", divided);

        Month m = new Month(g, true);
        double lost = Math.min(m.settled(false), m.written[0] + pending[0][2]);        // the holders' share of the loans written off: the month's own and the destroyed rows'
        double noise = (m.was.marketBefore[0] + m.intake[0] + m.poolNow[0]) / expect;
        double worstBack = 0, worstPrincipal = 0, worstLosses = 0, worstInterest = 0, rose = 0, principal = 0, fromHomes = 0;
        int holders = 0;
        for (LoanPackage.Sold p : m.was.live) {
            if (p.kind != LoanPackage.Kind.UNINSURED || !m.plain(p) || !kept.containsKey(p.id)) continue;
            LoanPackage.Sold q = m.after.get(p.id);
            double rise = m.claim(p) - p.inMarket, share = m.share(p);
            if (!(rise > 0)) continue;
            holders++;
            rose += rise; fromHomes += p.lent * (1 - kept.get(p.id)) * m.owesAfter.get(p.id); principal += m.poolPrincipal(p);
            worstPrincipal = Math.max(worstPrincipal, Math.abs(m.poolPrincipal(p) - share * (m.settled(false) - lost)));
            worstLosses = Math.max(worstLosses, Math.abs((q.losses - p.losses) - share * lost));
            worstInterest = Math.max(worstInterest, Math.abs((q.interest - p.interest) - p.lent * p.owes * p.rate / 12 - share * (m.collected[0] + pending[0][1])));
            worstBack = Math.max(worstBack, Math.abs(q.inMarket - p.inMarket) / rise);
        }
        System.out.printf("   the month: %d holders' claims rose by %.6f (%.6f of it by the destroyed homes), the pool %.6f (the old pool %.6f, the month's intake %.6f, left %.6f), settled %.6f, written off %.9f, they were paid %.6f of principal%n",
                holders, rose, fromHomes, m.pool(false), m.was.marketBefore[0], m.intake[0], m.poolNow[0], m.settled(false), lost, principal);
        check("fixture: holders' claims on the pool rose with the destruction (" + holders + " packages), and the month's own loans in the pool are a small part of what the owners paid off (" + noise + ")",
                holders > 0 && fromHomes > 100 * TIGHT && noise <= 1e-2);
        close("the holders were paid, as principal, the contract dollars their claims rose by, the same month (to the month's own loans in the pool)", principal, rose, noise * rose + tol(rose));
        check("...and each claim is back to where it was (worst gap " + worstBack + " of what it rose by)", worstBack <= noise + tol(rose));
        check("each holder was paid its share of the pool's settled loans, less what was written off (worst miss " + worstPrincipal + ")", worstPrincipal <= tol(principal));
        check("(ii) ...bore its share of the loans written off, the destroyed rows' with the month's (worst miss " + worstLosses + ")", worstLosses <= tol(lost));
        check("(ii) ...and was paid its share of the interest collected, the destroyed rows' with the month's (worst miss " + worstInterest + ")", worstInterest <= tol(m.collected[0] + pending[0][1]));
        double[][] left = book.forSave().pending;
        check("nothing is left waiting for the pool", left[0][0] == 0 && left[0][1] == 0 && left[0][2] == 0 && left[1][0] == 0 && left[1][1] == 0 && left[1][2] == 0);
        check("the money audit closes to the cent in the month (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));
    }

    /** The households' loans by their contract's kind, lost homes' debts with them, read off the positions: insured 0, uninsured 1, and the part of each owed on homes that are gone, insured 2, uninsured 3. */
    static double[] homeLoans(Game g) {
        double[] out = new double[4];
        for (Household c : g.getHouseholdBalance().cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) {
                double owed = c.households() * h.getValue().balance;
                int k = h.getKey().insured() ? 0 : 1;
                out[k] += owed;
                if (h.getKey().lost()) out[2 + k] += owed;
            }
        return out;
    }

    /**
     * What the bank holds of what is owed on lost homes, by their contract's kind (insured 0, uninsured 1), figured from the packages and the positions alone (LP1, REV-LP1 P1): a contract's share
     * sold is the sum, over the live packages on it, of their lent over the city's dollars first lent on it (as the last step left them); a lost position's held balance is its balance less its
     * loans on each contract times what a dollar of them owes times that share (the late principal is the bank's advance, never sold), floored at nothing. It is not the kind's average
     * retained share: a vintage no package owns is the bank's whole, whatever the kind's other vintages sold.
     */
    static double[] heldLost(Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeContracts contracts = hb.homeContracts();
        List<Map<Integer, Double>> share = List.of(new HashMap<>(), new HashMap<>());        // by kind (insured 0, uninsured 1): the share of each live contract the packages own, by id
        for (LoanPackage.Sold p : g.getBank().packages().live)
            if (contractOf(contracts, p) != null && p.cityLent > 0) share.get(p.kind == LoanPackage.Kind.INSURED ? 0 : 1).merge(p.contract, p.lent / p.cityLent, Double::sum);
        double[] out = new double[2];
        for (Household c : hb.cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) {
                if (!h.getKey().lost()) continue;
                int k = h.getKey().insured() ? 0 : 1;
                double sold = 0;
                for (int id = contracts.first(k == 0); id < contracts.next(k == 0); id++) {
                    Double s = share.get(k).get(id);
                    if (s != null) sold += h.getValue().lentOn(id) * contracts.get(k == 0, id).owes * Math.min(1, s);
                }
                out[k] += c.households() * Math.max(0, h.getValue().balance - sold);
            }
        return out;
    }

    /**
     * The bank's home mortgage book as the refresh strikes it, read against the positions and the pool (LP1, P1-4): each kind is its contracts' loans (the households', owed on destroyed homes
     * with them, and the pool's) less what the buyers hold of it, to the cent; and the households' weighted book is the cards at RISK_HOUSEHOLD, with the part the bank holds of what is
     * owed on lost homes (heldLost(): per contract, from what each package owns, and not the kind's average share), and the rest of each kind at the kind's weight. Returns what the bank holds of the lost insured loans.
     */
    static double homeBook(Game g, String when) {
        AshbourneMendsCheck.refreshBank(g);
        Bank bank = g.getBank();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        double[] loans = homeLoans(g);
        double soldInsured = 0, soldUninsured = 0, soldCards = 0;
        for (LoanPackage.Sold p : bank.packages().live) {
            double s = p.balance + p.inMarket;
            switch (p.kind) {
                case INSURED -> soldInsured += s;
                case UNINSURED -> soldUninsured += s;
                case CARDS -> soldCards += s;
            }
        }
        double grossInsured = loans[0] + hm.cohortLoans(true), grossUninsured = loans[1] + hm.cohortLoans(false);
        double insured = Math.max(0, grossInsured - soldInsured), uninsured = Math.max(0, grossUninsured - soldUninsured);
        close(when + ": the bank's insured home mortgages are the insured contracts' loans (the households' " + loans[0] + ", the pool's " + hm.cohortLoans(true) + ") less the " + soldInsured + " sold",
                bank.getInsuredHomeMortgageBook(), insured, tol(grossInsured));
        close("..." + when + ": and its uninsured are the uninsured contracts' (the households' " + loans[1] + ", the pool's " + hm.cohortLoans(false) + ") less the " + soldUninsured + " sold",
                bank.getHomeMortgageBook() - bank.getInsuredHomeMortgageBook(), uninsured, tol(grossUninsured));
        double[] held = heldLost(g);                                                    // never more than the kind's held book: the refresh's floor
        double lostInsured = Math.min(insured, held[0]), lostUninsured = Math.min(uninsured, held[1]);
        double families = Math.max(0, g.getHouseholdBalance().bookOwed() - soldCards);
        double want = (families + lostInsured + lostUninsured) * Bank.RISK_HOUSEHOLD + (uninsured - lostUninsured) * Bank.RISK_UNINSURED_MORTGAGE + (insured - lostInsured) * Bank.RISK_INSURED_MORTGAGE;
        double weighted = 0;
        for (Bank.WeightRow row : bank.weightTable()) if (row.book() == Bank.Book.FAMILIES) weighted = row.weighted();
        close("..." + when + ": the households' weighted book is the cards and what the bank holds of the debts on lost homes (" + lostInsured + " insured, " + lostUninsured + " uninsured) at RISK_HOUSEHOLD, the rest of each kind at its own",
                weighted, want, tol(want, families));
        return lostInsured;
    }

    /**
     * 8. P1-4, a destroyed home's loan stays on its contract's side of the bank's book (LP1): a home destroyed leaves its owners owing on the contract they borrowed on, which the packages
     * sold on it share, so the insured side of the book is the insured contracts' gross less the insured packages' share, whether or not a home is gone. The owners of the template that holds
     * most of an insured sold contract's loans have nothing saved, and half its structures burn: the land pays them only part of what they owe, and what is left is owed on lost homes,
     * on the insured contract. The book is struck as the refresh strikes it: the insured and the uninsured side as the contracts' and the packages say, and the destroyed insured loan weighed as the
     * households' at the bank's held share of it. A month played after, the bank's equity and the money audit close, and the book is again what the loans and the packages say.
     */
    static void destroyedInsured() {
        System.out.println("--- 8. the review's mends: a home destroyed, its insured loan left owing ---");
        Game g = SaveFileCheck.sellingCity("package-check-destroyed-insured");
        HouseholdBalance hb = g.getHouseholdBalance();
        BuildingManager bm = g.getBuildingManager();
        LoanPackage.Book book = g.getBank().packages();
        HomeContracts contracts = hb.homeContracts();
        LoanPackage.Sold sold = null;                                                   // the insured package, and the template, whose contract the households' loans are mostly on
        int recipe = -1;
        double most = 0;
        for (LoanPackage.Sold p : book.live) {
            HomeContracts.Contract c = contractOf(contracts, p);
            if (p.kind != LoanPackage.Kind.INSURED || c == null || !(c.owes > 0) || !(c.left > 1)) continue;
            Map<Integer, Double> onRecipe = new HashMap<>();
            for (Household c2 : hb.cells())
                for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c2.homes.entrySet())
                    if (h.getKey().insured() && !h.getKey().lost() && h.getValue().homes > 0) onRecipe.merge(h.getKey().recipe(), h.getValue().lentOn(p.contract) * c2.households(), Double::sum);
            for (Map.Entry<Integer, Double> e : onRecipe.entrySet()) if (e.getValue() > most) { most = e.getValue(); recipe = e.getKey(); sold = p; }
        }
        check("fixture: the bank sold a package on an insured contract that owes, and households carry loans on it in a template (" + recipe + ", " + most + " dollars first lent)", sold != null && most > 0);
        if (sold == null) return;
        BuildingsTemplate t = bm.getTemplate(recipe);
        check("fixture: ...a housing template", t != null && t.getHousingRecipe() != null);
        if (t == null || t.getHousingRecipe() == null) return;
        for (Household c : hb.cells()) {                                                // the owners of the template have nothing saved: what the land pays is all they can pay
            for (Household.HomeKey k : c.homes.keySet()) if (k.recipe() == recipe) { c.savings = 0; break; }
        }
        double[] before = homeLoans(g);
        long exposed = bm.getQuantity(t.getId()) - bm.getControl().closingOf(t.getId()), n = Math.max(1, exposed / 2);
        check("fixture: half the structures of the template (" + n + " of " + exposed + ") burn", exposed > 0 && g.homesDestroyed(t, n) == n);
        double lostInsured = 0, lostOnSold = 0;                                         // owed on lost homes, insured, and of it on the sold contract's loans
        for (Household c : hb.cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                if (h.getKey().lost() && h.getKey().insured() && h.getValue().balance > 0) {
                    lostInsured += c.households() * h.getValue().balance;
                    lostOnSold += c.households() * h.getValue().lentOn(sold.contract);
                }
        double[] after = homeLoans(g);
        System.out.printf("   owed by contract kind, before the fire: insured %.6f, uninsured %.6f; after: insured %.6f, uninsured %.6f, of them on lost homes %.6f and %.6f%n",
                before[0], before[1], after[0], after[1], after[2], after[3]);
        check("fixture: a lost insured position owes (" + lostInsured + "), on the sold insured contract (" + lostOnSold + " dollars first lent), and the package still lives on it",
                lostInsured > 100 * TIGHT && lostOnSold > 0 && contractOf(contracts, sold) != null && book.live.contains(sold));
        double soldInsured = 0;
        for (LoanPackage.Sold p : book.live) if (p.kind == LoanPackage.Kind.INSURED) soldInsured += p.balance + p.inMarket;
        double netInsured = after[0] + HomeMarketCheck.marketOf(g).cohortLoans(true) - soldInsured;
        check("fixture: the packages' share of the insured loans (" + soldInsured + ") leaves the bank some (" + netInsured + "), so that the floor at nothing hides none of what the lost homes owe (" + lostInsured + ")", netInsured > 100 * TIGHT);

        double held = homeBook(g, "(b) the fire done");
        check("(c) fixture: the bank holds some of the lost insured loans (" + held + "), weighed at RISK_HOUSEHOLD and not the insured's", held > 100 * TIGHT && Bank.RISK_HOUSEHOLD != Bank.RISK_INSURED_MORTGAGE);

        Month m = new Month(g, true);
        double articulated = m.equity1 - m.opening - m.income - m.capital;
        check("(d) the bank's equity moved by its net income and its capital alone in the month (unexplained " + articulated + ")", Math.abs(articulated) <= tol(m.equity1, m.opening, m.income));
        check("(d) the money audit closes to the cent in the month (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));
        homeBook(g, "(b) a month on");
    }

    /**
     * 8. REV-LP1 P1, the bank holds a destroyed vintage whole, whatever the kind's other vintages sold (LP1): a package owns a share of one contract's loans, so what the bank holds of a loan owed on a lost
     * home is the share of its contract no package owns, and not the kind's average held share. A household position carries loans on every contract it was lent on, so the vintages are made by when the
     * fire comes: the city is founded as sellingCity() does, and before the bank has sold a mortgage, half the structures of the template its households owe most on burn, their owners with
     * nothing saved, so some positions of both kinds are lost and carry loans on the old contracts alone. Then the three months of buying (WRS1: after the fire, not before it, since a seller who must sells at
     * the market and the burned template's owners bought on the new contracts in them, insured 19 and 20), and the bank sells as sellingCity() has it sell, five months, on the new contracts: each kind is partly sold,
     * on vintages no lost position carries a loan on. The refresh weighs all that the lost positions owe at RISK_HOUSEHOLD, as the households', and the rest of each kind at its weight, to the cent; where the kind's average
     * held share would have weighed less of it. A month played on, the money audit closes.
     */
    static void destroyedUnsold() {
        System.out.println("--- 8. the review's mends: a home destroyed on vintages no package owns, the kinds sold on others ---");
        String label = "package-check-destroyed-unsold";
        Game g = SaveFileCheck.quietlyGet(() -> HomeMarketCheck.ownerVillage(label));
        Bank bank = g.getBank();
        HouseholdBalance hb = g.getHouseholdBalance();
        BuildingManager bm = g.getBuildingManager();
        LoanPackage.Book book = bank.packages();
        HomeContracts contracts = hb.homeContracts();
        check("fixture: the bank has sold no mortgage by the time of the fire", book.soldBalance(LoanPackage.Kind.INSURED) == 0 && book.soldBalance(LoanPackage.Kind.UNINSURED) == 0);

        Map<Integer, Double> owed = new HashMap<>();                                    // the template its households owe most on
        for (Household c : hb.cells())
            for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                if (!h.getKey().lost() && h.getValue().homes > 0) owed.merge(h.getKey().recipe(), h.getValue().balance * c.households(), Double::sum);
        int recipe = -1;
        double most = 0;
        for (Map.Entry<Integer, Double> e : owed.entrySet()) {
            BuildingsTemplate t = bm.getTemplate(e.getKey());
            if (t != null && t.getHousingRecipe() != null && bm.getQuantity(t.getId()) - bm.getControl().closingOf(t.getId()) > 0 && e.getValue() > most) { most = e.getValue(); recipe = e.getKey(); }
        }
        BuildingsTemplate t = recipe < 0 ? null : bm.getTemplate(recipe);
        check("fixture: households owe on a housing template with structures to burn (" + recipe + ", " + most + " dollars)", t != null && most > 100 * TIGHT);
        if (t == null) return;
        for (Household c : hb.cells())                                                  // its owners have nothing saved: what the land pays is all they can pay
            for (Household.HomeKey k : c.homes.keySet()) if (k.recipe() == recipe) { c.savings = 0; break; }
        long exposed = bm.getQuantity(t.getId()) - bm.getControl().closingOf(t.getId()), n = Math.max(1, exposed / 2);
        check("fixture: half the structures of the template (" + n + " of " + exposed + ") burn", g.homesDestroyed(t, n) == n);
        double[] fired = homeLoans(g);
        System.out.printf("   owed on lost homes after the fire: insured %.6f of %.6f, uninsured %.6f of %.6f%n", fired[2], fired[0], fired[3], fired[1]);
        HomeMarketCheck.marketOf(g).setHouseholdBuying(true);                         // the three months of buying, after the fire (WRS1)
        SaveFileCheck.quietly(() -> { for (int m = 0; m < 3; m++) ParkingCheck.play(g, 0); });

        double middle = (bank.capitalMinimum() + bank.capitalTarget()) / 2;
        bank.setCash(bank.getCash() - bank.equity() * (1 - middle / bank.capitalRatio()));
        SaveFileCheck.quietly(() -> { for (int m = 0; m < 5; m++) { g.fundPayIn(1e12); g.fundBuyPackages(g.getFund().getCash()); ParkingCheck.play(g, 0); } });

        boolean[] insuredKind = {true, false};                                          // the kinds in the order of homeLoans() and heldLost(): insured 0, uninsured 1
        LoanPackage.Kind[] packKind = {LoanPackage.Kind.INSURED, LoanPackage.Kind.UNINSURED};
        double[] risk = {Bank.RISK_INSURED_MORTGAGE, Bank.RISK_UNINSURED_MORTGAGE};
        double[] loans = homeLoans(g), held = heldLost(g);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        double[] lost = {loans[2], loans[3]}, lostAverage = new double[2];
        double shortWeighed = 0;
        for (int k = 0; k < 2; k++) {
            java.util.Set<Integer> onLost = new java.util.TreeSet<>();                  // the contracts of the kind the lost positions carry loans on
            for (Household c : hb.cells())
                for (Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet())
                    if (h.getKey().lost() && h.getKey().insured() == insuredKind[k] && h.getValue().balance > 0)
                        for (int id = contracts.first(insuredKind[k]); id < contracts.next(insuredKind[k]); id++) if (h.getValue().lentOn(id) > 0) onLost.add(id);
            int on = 0, off = 0;
            double sold = 0;
            for (LoanPackage.Sold p : book.live) {
                if (p.kind != packKind[k] || contractOf(contracts, p) == null || !(p.lent > 0)) continue;
                if (onLost.contains(p.contract)) on++; else off++;
                sold += p.balance + p.inMarket;
            }
            check("fixture: the " + packKind[k] + " loans owed on lost homes (" + lost[k] + ") are on " + onLost.size() + " contracts " + onLost + ", none a live package is on (" + on + "), while " + off + " packages (" + sold + " owed) are on others",
                    lost[k] > 100 * TIGHT && !onLost.isEmpty() && on == 0 && off > 0 && sold > 0);
            close("fixture: ...so the bank holds all of what the lost positions owe", held[k], lost[k], tol(lost[k]));
            double gross = loans[k] + hm.cohortLoans(insuredKind[k]);                    // what the kind's average held share would have made of it
            double average = gross > 0 ? Math.max(0, gross - book.soldBalance(packKind[k])) / gross : 0;
            lostAverage[k] = lost[k] * average;
            shortWeighed += (lost[k] - lostAverage[k]) * (Bank.RISK_HOUSEHOLD - risk[k]);
            System.out.printf("   %s: %.6f owed on lost homes; the kind's average held share %.6f of its %.6f gross would hold %.6f of it, short by %.6f%n", packKind[k], lost[k], average, gross, lostAverage[k], lost[k] - lostAverage[k]);
            check("(c) " + packKind[k] + ": the kind's average held share (" + average + ") holds " + lostAverage[k] + " of the " + lost[k] + " owed on lost homes, short of it by over a cent", lost[k] - lostAverage[k] > MoneyAudit.CENT);
        }

        homeBook(g, "(b) the vintages lost, the kinds sold on others");
        double cards = 0;
        for (LoanPackage.Sold p : book.live) if (p.kind == LoanPackage.Kind.CARDS) cards += p.balance + p.inMarket;
        double families = Math.max(0, hb.bookOwed() - cards);
        double bookInsured = bank.getInsuredHomeMortgageBook(), bookUninsured = bank.getHomeMortgageBook() - bookInsured;
        double want = (families + lost[0] + lost[1]) * Bank.RISK_HOUSEHOLD + (bookUninsured - lost[1]) * Bank.RISK_UNINSURED_MORTGAGE + (bookInsured - lost[0]) * Bank.RISK_INSURED_MORTGAGE;
        double weighted = 0;
        for (Bank.WeightRow row : bank.weightTable()) if (row.book() == Bank.Book.FAMILIES) weighted = row.weighted();
        close("(c) the households' weighted book is the cards and all the lost positions owe (" + lost[0] + " insured, " + lost[1] + " uninsured) at RISK_HOUSEHOLD, the rest of each kind at its own",
                weighted, want, tol(want, families));
        System.out.printf("   the households' weighted book %.6f; the kinds' average held share would have weighed it %.6f%n", weighted, want - shortWeighed);
        check("(c) ...which the kinds' average held share would have weighed short by " + shortWeighed + ", over a cent", shortWeighed > MoneyAudit.CENT && Bank.RISK_HOUSEHOLD > Math.max(risk[0], risk[1]));

        Month m = new Month(g, true);
        double articulated = m.equity1 - m.opening - m.income - m.capital;
        check("(d) the bank's equity moved by its net income and its capital alone in the month (unexplained " + articulated + ")", Math.abs(articulated) <= tol(m.equity1, m.opening, m.income));
        check("(d) the money audit closes to the cent in the month (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));
        homeBook(g, "(b) a month on");
    }

    /** The months section 8's ring is played on: twelve to fill the ring's year, and three to read it after. */
    static final int MONTHS = 15;

    /**
     * 8. P2-7, twelve completed months (LP1): the laxity a kind's loans are made at (lambda) is the share of the last twelve months' new loans that were sold.
     * Played on for MONTHS months, the bank retaining all uninsured loans every third month, each month's uninsured loans and sales are read off the book's
     * tallies, and lambda, read between one month and the next (before the next month's sale), is the sum of the last twelve completed months' sales
     * over their loans.
     */
    static void twelveMonths() {
        System.out.println("--- 8. the review's mends: twelve completed months ---");
        Game g = SaveFileCheck.sellingCity("package-check-ring");
        LoanPackage.Kind u = LoanPackage.Kind.UNINSURED;
        List<double[]> played = new ArrayList<>();
        int read = 0, apart = 0;
        double worst = 0, worstApart = 0, got = 0, want = 0;
        boolean closed = true;
        int sellingMonths = 0, retainingMonths = 0;
        Bank bank = g.getBank();
        CreditRules rules = bank.credit();
        double retention = rules.retention();
        for (int i = 0; i < MONTHS; i++) {
            boolean retainAll = i % 3 == 2;
            rules.set(CreditRules.Dial.RETENTION, retainAll ? CreditRules.Dial.RETENTION.max : retention);
            if (!retainAll) {
                double middle = (bank.capitalMinimum() + bank.capitalTarget()) / 2;
                bank.setCash(bank.getCash() - bank.equity() * (1 - middle / bank.capitalRatio()));
            }
            Month m = new Month(g, i % 2 == 0);
            closed &= Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize);
            LoanPackage.Book b = g.getBank().packages();
            played.add(new double[] {b.lentMonth(u), b.soldTo(u, LoanPackage.Buyer.FUND) + b.soldTo(u, LoanPackage.Buyer.ABROAD)});
            if (!retainAll && played.get(i)[1] > 0) sellingMonths++;
            if (retainAll && played.get(i)[0] > 0 && played.get(i)[1] == 0) retainingMonths++;
            int n = played.size(), year = LoanPackage.Book.YEAR;
            if (n < year) continue;
            double lent = 0, sold = 0, lentEleven = 0, soldEleven = 0;
            for (int j = n - year; j < n; j++) {
                lent += played.get(j)[0]; sold += played.get(j)[1];
                if (j > n - year) { lentEleven += played.get(j)[0]; soldEleven += played.get(j)[1]; }
            }
            want = lent > 0 ? sold / lent : 0;
            double eleven = lentEleven > 0 ? soldEleven / lentEleven : 0;
            got = b.lambda(u);
            read++;
            worst = Math.max(worst, Math.abs(got - want));
            if (Math.abs(want - eleven) > 1e-9) { apart++; worstApart = Math.max(worstApart, Math.abs(want - eleven)); }
            System.out.printf("   month %d: uninsured lambda %.12f, the last twelve completed months' %.12f (the last eleven's %.12f)%n", g.getMonth(), got, want, eleven);
        }
        check("fixture: lambda was read after " + read + " months with twelve played, the uninsured loans sold in " + sellingMonths + " of the " + MONTHS + " (" + got + " of the last twelve months' loans)", read >= 3 && sellingMonths > 0 && sellingMonths < MONTHS && want > 0);
        check("fixture: the bank originated uninsured loans and sold none in all " + (MONTHS / 3) + " full-retention months (" + retainingMonths + " observed)", retainingMonths == MONTHS / 3);
        check("fixture: the share of the last twelve months and of the last eleven are apart in " + apart + " of the reads (by up to " + worstApart + "), so a read of eleven is told from one of twelve", apart > 0);
        close("lambda, read between the months, is the last twelve completed months' sales over their loans (worst miss in " + read + " reads)", worst, 0, 1e-12);
        LoanPackage.Book b = g.getBank().packages();
        close("a copy of the book (as the save takes it) reads the same lambda: the ring and where it stands are saved as they are", b.forSave().lambda(u), b.lambda(u), 0);
        HomeMarket.MonthContext context = new HomeMarket.MonthContext(g, HomeMarketCheck.marketOf(g).infos(g));
        close("the home market reads the same twelve months at the top of the month (its approvals widened by 1 + LAX_VOLUME x lambda)", context.widen, 1 + LoanPackage.LAX_VOLUME * want, 1e-12);
        check("the money audit closes to the cent in each of the " + MONTHS + " months", closed);
    }

    /** An uninsured position behind that carries loans on two live contracts: its cell, its key, and the ids of the two, the older first. */
    record Pick(String cell, Household.HomeKey key, int prudent, int lax) { }

    /** A position as it stands, every field and its list of loans exactly (copy() strikes the list in a unit of one). */
    static Household.HomePosition exact(Household.HomePosition p) {
        Household.HomePosition q = new Household.HomePosition();
        for (int k = 0; k < Household.HomePosition.FIELDS; k++) q.field(k, p.field(k));
        q.from = p.from; q.unit = p.unit; q.lent = p.lent == null ? null : p.lent.clone();
        return q;
    }

    /** Whether two positions are the same to the bit: every field and every loan on every contract. */
    static boolean sameBits(Household.HomePosition x, Household.HomePosition y) {
        for (int k = 0; k < Household.HomePosition.FIELDS; k++) if (Double.compare(x.field(k), y.field(k)) != 0) return false;
        return x.from == y.from && Double.compare(x.unit, y.unit) == 0 && java.util.Arrays.equals(x.lent, y.lent);
    }

    static Household cellOf(Game g, String key) {
        for (Household c : g.getHouseholdBalance().cells()) if (c.key().equals(key)) return c;
        return null;
    }

    /** The uninsured position (not on a home lost) with the most homes behind, by households, of those that carry loans on two live contracts; null where none. */
    static Pick twoContracts(Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        Pick best = null;
        double most = 0;
        for (Household c : hb.cells()) {
            if (!(c.households() > 0)) continue;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
                Household.HomePosition p = e.getValue();
                if (e.getKey().insured() || e.getKey().lost() || !(p.behind > 0) || !(p.homes > 0)) continue;
                int[] ids = new int[2];
                int n = 0;
                for (HomeContracts.Contract k : hb.homeContracts().of(false)) if (n < 2 && k.owes > 0 && p.lentOn(k.id) > 0) ids[n++] = k.id;
                double size = p.behind * c.households();
                if (n == 2 && size > most) { most = size; best = new Pick(c.key(), e.getKey(), ids[0], ids[1]); }
            }
        }
        return best;
    }

    /** The book's uninsured laxity struck again, as the month strikes it (Book.sell()), once a fixture has changed the contracts' laxity or loans. */
    static void strikeLax(Game g) {
        LoanPackage.Book book = g.getBank().packages();
        HouseholdBalance hb = g.getHouseholdBalance();
        book.bookLax[LoanPackage.Kind.UNINSURED.ordinal()] = book.weighLax(hb.homeContracts(), hb.lentByContract(false));
    }

    /** Notes the laxity of the uninsured contracts as the fixture has it: the pick's older contract at 0 (prudent), its newer at 1 (lax), no other; struck again. */
    static void noteTwo(Game g, Pick pick) {
        LoanPackage.Book book = g.getBank().packages();
        HomeContracts contracts = g.getHouseholdBalance().homeContracts();
        book.laxity.clear();
        book.laxity.add(new LoanPackage.Lax(pick.prudent(), contracts.get(false, pick.prudent()).month, 0));
        book.laxity.add(new LoanPackage.Lax(pick.lax(), contracts.get(false, pick.lax()).month, 1));
        strikeLax(g);
    }

    /**
     * Prudent loans made after the pick's: a new uninsured contract noted at laxity 0, and loans on it, as large in dollars as the city's uninsured loans, to the first
     * other cell's uninsured position that holds homes; the book's laxity struck again. Returns the new contract's id, -1 where no cell took it.
     */
    static int addPrudent(Game g, Pick pick) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeContracts contracts = hb.homeContracts();
        double total = 0;
        for (double v : hb.lentByContract(false)) total += v;
        int id = contracts.open(g.getMonth(), false, 0.0123, 300);
        HomeContracts.Contract made = contracts.get(false, id);
        g.getBank().packages().laxity.add(new LoanPackage.Lax(id, made.month, 0));
        for (Household c : hb.cells()) {
            if (c.key().equals(pick.cell()) || !(c.households() > 0)) continue;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
                if (e.getKey().insured() || e.getKey().lost() || !(e.getValue().homes > 0)) continue;
                e.getValue().lend(made, total / c.households());
                strikeLax(g);
                return id;
            }
        }
        return -1;
    }

    /** One intake of defaults on a pick, as the month takes them: its position before (exactly) and after, and the share of its loans on each of the two contracts that went. */
    record Taken(Household.HomePosition before, Household.HomePosition after, double prudent, double lax) {
        /** The share of its homes that were behind. */
        double behindShare() { return before.behind / before.homes; }
    }

    static Taken takeOnce(Game g, Pick pick) {
        Household cell = cellOf(g, pick.cell());
        Household.HomePosition before = exact(cell.homes.get(pick.key()));
        HomeMarketCheck.marketOf(g).intakeDefaults(g, g.getHouseholdBalance());
        Household.HomePosition after = cell.homes.get(pick.key());
        double[] went = new double[2];
        int i = 0;
        for (int id : new int[] {pick.prudent(), pick.lax()}) went[i++] = before.lentOn(id) > 0 ? 1 - (after == null ? 0 : after.lentOn(id)) / before.lentOn(id) : Double.NaN;
        return new Taken(before, after, went[0], went[1]);
    }

    /** What the check of the old path reads: the lowest and highest of the tilts. */
    static double[] spread(double[] tilt) {
        double[] s = {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (double t : tilt) { s[0] = Math.min(s[0], t); s[1] = Math.max(s[1], t); }
        return s;
    }

    /**
     * 8. P1-5, each uninsured contract defaults at the laxity it was made at (LP1, "each contract's taken when it was lent"): the book-wide laxity the defaults read
     * made a prudent vintage default at the lax book's rate, and new prudent loans lower the rate the old lax loans default at. In a selling city a position behind that
     * carries two contracts has one noted at laxity 0 and the other at 1; the month's defaults are taken (intakeDefaults) and each contract's loans in the position are read
     * before and after. (a) The prudent one loses DEFAULT_RATE x behind / held of its loans, the lax one (1 + LAX_PD) times that. (b) In a twin city with new prudent loans, a
     * contract at laxity 0 lent to another cell and the book's laxity struck again, the lax one loses the same. (c) The position's sums are what restate() strikes from its
     * loans. (d) A city with no laxity noted takes what takeDefault() takes, to the bit. (e) A month played with the two noted closes the money audit.
     */
    static void laxByContract() {
        System.out.println("--- 8. the review's mends: each contract defaults at the laxity it was made at ---");
        LoanPackage.Kind u = LoanPackage.Kind.UNINSURED;
        double base = HomeMarket.DEFAULT_RATE;
        Game a = SaveFileCheck.sellingCity("package-check-tilt-a"), b = SaveFileCheck.sellingCity("package-check-tilt-b");
        fallBehind(a, 0.5);
        fallBehind(b, 0.5);
        Pick pick = twoContracts(a);
        check("fixture: a selling city has an uninsured position behind that carries loans on two live contracts", pick != null);
        if (pick == null) return;
        HomeContracts contracts = a.getHouseholdBalance().homeContracts();
        Household.HomePosition at = cellOf(a, pick.cell()).homes.get(pick.key());
        check("fixture: its twin built from the same builder has the same uninsured loans on every contract, and the same position behind (" + at.behind + " homes of " + at.homes + ")",
                java.util.Arrays.equals(a.getHouseholdBalance().lentByContract(false), b.getHouseholdBalance().lentByContract(false)) && sameBits(at, cellOf(b, pick.cell()).homes.get(pick.key())));
        check("fixture: the homes behind default enough to move (" + base * at.behind * cellOf(a, pick.cell()).households() + " homes in the cell)", base * at.behind * cellOf(a, pick.cell()).households() > 1e-3);
        noteTwo(a, pick);
        noteTwo(b, pick);
        int added = addPrudent(b, pick);
        check("fixture: the twin's new prudent contract (" + added + ") took loans in another cell", added >= 0);
        LoanPackage.Book ba = a.getBank().packages(), bb = b.getBank().packages();
        double laxA = ba.bookLaxity(u), laxB = bb.bookLaxity(u);
        check("fixture: the first city's book laxity struck is " + laxA + ", and the twin's with the prudent loans added " + laxB + ", the lower", laxA > 0 && laxB > 0 && laxB < 0.75 * laxA);
        double[] tilt = ba.laxTilt(contracts), range = spread(tilt);
        int first = contracts.first(false);
        check("fixture: the tilts are 1 for the prudent contract and 1 + LAX_PD for the lax (of " + tilt.length + " contracts, the lowest " + range[0] + ", the highest " + range[1] + ")",
                tilt[pick.prudent() - first] == 1 && tilt[pick.lax() - first] == 1 + LoanPackage.LAX_PD && range[0] == 1 && range[1] == 1 + LoanPackage.LAX_PD);
        check("fixture: the twin's tilt carries the added contract at 1 and the others as the first city's", bb.laxTilt(b.getHouseholdBalance().homeContracts()).length == tilt.length + 1
                && bb.laxTilt(b.getHouseholdBalance().homeContracts())[added - first] == 1);
        Household.HomePosition drift = exact(at);
        drift.restate(contracts, false);
        close("fixture: the position's balance is what restate() strikes from its loans before the defaults", at.balance, drift.balance, 1e-12 * at.balance);
        Taken ta = takeOnce(a, pick), tb = takeOnce(b, pick);
        check("fixture: the position still holds homes after the intake in each city", ta.after() != null && tb.after() != null);
        if (ta.after() == null || tb.after() == null) return;
        double want = base * ta.behindShare();
        System.out.printf("   the position lost, of its loans on the prudent contract %.9f and on the lax one %.9f (DEFAULT_RATE x behind / held %.9f); in the twin %.9f and %.9f%n", ta.prudent(), ta.lax(), want, tb.prudent(), tb.lax());
        close("(a) the prudent contract (laxity 0) lost DEFAULT_RATE x behind / held of its loans in the position", ta.prudent(), want, 1e-12);
        close("(a) ...and the lax one (laxity 1) lost (1 + LAX_PD) times that", ta.lax(), (1 + LoanPackage.LAX_PD) * want, 1e-12);
        close("(b) with prudent loans added to the book and its laxity struck again, the lax contract loses what it lost", tb.lax(), ta.lax(), 1e-12);
        close("(b) ...and the prudent one too", tb.prudent(), ta.prudent(), 1e-12);
        double weight = 0, tilted = 0;
        for (HomeContracts.Contract k : contracts.of(false)) { double w = ta.before().lentOn(k.id) * k.owes; weight += w; tilted += w * tilt[k.id - first]; }
        double owedBefore = ta.before().balance - ta.before().latePrincipal, owedAfter = ta.after().balance - ta.after().latePrincipal;
        close("(a) ...and of what its contracts owed it lost DEFAULT_RATE x their mean tilt (weighed by what each owes) x behind / held: the shares weighed by balance are the position's",
                1 - owedAfter / owedBefore, base * tilted / weight * ta.behindShare(), 1e-12);
        Household.HomePosition struck = exact(ta.after());
        struck.restate(contracts, false);
        double size = ta.before().balance;
        close("(c) the position's balance after the defaults is what restate() strikes from its loans", ta.after().balance, struck.balance, 1e-12 * size);
        close("(c) ...its rate weight", ta.after().rateWeight, struck.rateWeight, 1e-12 * size);
        close("(c) ...its payment", ta.after().payment, struck.payment, 1e-12 * ta.before().payment);

        // (e) a month played with the two noted: the defaults of the month are taken contract by contract, and the money audit closes
        double[] mixed = spread(ba.laxTilt(contracts));
        Month m = new Month(a, false);
        check("(e) fixture: the month took defaults on uninsured loans (" + m.defaults[0] + ") whose contracts' tilts differ (" + mixed[0] + " to " + mixed[1] + ")", m.defaults[0] > 0 && mixed[1] > mixed[0]);
        check("(e) the money audit closes to the cent in the month (residual " + m.residual + ")", Math.abs(m.residual) <= MoneyAudit.tolerance(m.auditSize));

        // (d) a city with no laxity noted takes what takeDefault() takes of each position, to the bit; (f) so does one whose contracts all have one laxity, at the rate that tilts it to
        Game c = SaveFileCheck.sellingCity("package-check-tilt-c");
        c.getBank().packages().laxity.clear();
        strikeLax(c);
        int[] none = againstTakeDefault(c, base);
        check("(d) fixture: in a city with no laxity noted, " + none[1] + " of " + none[0] + " positions had homes behind that defaulted", none[1] > 0);
        check("(d) a city with no laxity noted takes exactly what takeDefault() takes at DEFAULT_RATE: every position the same to the bit (" + none[2] + " apart)", none[2] == 0);
        for (HomeContracts.Contract k : c.getHouseholdBalance().homeContracts().of(false)) c.getBank().packages().laxity.add(new LoanPackage.Lax(k.id, k.month, 1));
        strikeLax(c);
        int[] all = againstTakeDefault(c, base * (1 + LoanPackage.LAX_PD));
        check("(f) fixture: in a city whose uninsured contracts were all made at laxity 1, " + all[1] + " of " + all[0] + " positions had homes behind that defaulted", all[1] > 0);
        check("(f) ...each takes exactly what takeDefault() takes at DEFAULT_RATE x (1 + LAX_PD), an insured one at DEFAULT_RATE: the same to the bit (" + all[2] + " apart)", all[2] == 0);
    }

    /**
     * Every home in arrears in half, then one intake of defaults, and every position against the same position with takeDefault() taken on it at DEFAULT_RATE (an insured one's)
     * or `uninsuredRate`, as the intake's rates leave it (a position whose defaulted homes are under a rounding stays: HouseholdBalance.HOME_DUST). Returns the positions
     * read, those that had homes defaulting, and those that are not the same to the bit as takeDefault() leaves them.
     */
    static int[] againstTakeDefault(Game c, double uninsuredRate) {
        fallBehind(c, 0.5);
        Map<Household, Map<Household.HomeKey, Household.HomePosition>> was = new HashMap<>();
        for (Household cell : c.getHouseholdBalance().cells()) {
            Map<Household.HomeKey, Household.HomePosition> held = new HashMap<>();
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : cell.homes.entrySet()) held.put(e.getKey(), exact(e.getValue()));
            was.put(cell, held);
        }
        HomeMarketCheck.marketOf(c).intakeDefaults(c, c.getHouseholdBalance());
        int compared = 0, moved = 0, apart = 0;
        for (Map.Entry<Household, Map<Household.HomeKey, Household.HomePosition>> ce : was.entrySet()) {
            Household cell = ce.getKey();
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : ce.getValue().entrySet()) {
                Household.HomePosition expect = e.getValue();                                 // the old path on it: the same fields and loans, takeDefault() as it stands
                boolean lost = e.getKey().lost();
                double rate = e.getKey().insured() ? HomeMarket.DEFAULT_RATE : uninsuredRate, homes = lost ? expect.lost : expect.homes, g = rate * expect.behind;
                if (cell.households() > 0 && expect.behind > 0 && homes > 0 && g * cell.households() > 1e-9) { expect.takeDefault(g, Math.min(1, g / homes), rate, lost); moved++; }   // 1e-9: HouseholdBalance.HOME_DUST
                compared++;
                Household.HomePosition got = cell.homes.get(e.getKey());
                if (expect.isEmpty() ? got != null : got == null || !sameBits(got, expect)) apart++;
            }
        }
        return new int[] {compared, moved, apart};
    }

    /* ===== 9. the player's hand by kind (LP4) ===== */

    /** A fund with this much cash and nothing else, for the hand's take alone. */
    static TreasuryFund fundWith(double cash) {
        TreasuryFund f = new TreasuryFund();
        TreasuryFund.State s = f.toState();
        s.cash = cash;
        f.restore(s);
        return f;
    }

    /** Whether two figures agree to the audit's cent, or to a part in 1e12 of the larger where that is more. */
    static boolean same(double a, double b) {
        return Math.abs(a - b) <= Math.max(MoneyAudit.CENT, 1e-12 * Math.max(Math.abs(a), Math.abs(b)));
    }

    static void handTake() {
        System.out.println("--- 9. the player's hand by kind (LP4): the kind's own order first, then the order of any kind, never past the cash ---");
        LoanPackage.Kind ins = LoanPackage.Kind.INSURED, uni = LoanPackage.Kind.UNINSURED, cards = LoanPackage.Kind.CARDS;
        TreasuryFund f = fundWith(100);
        f.orderPackages(cards, 5);
        f.orderPackages(7);
        check("fixture: a fund of 100 in cash orders 5 of card packages and 7 of any kind, and holds the 12 back from its rule (" + f.handReserve() + ")",
                f.getPackageOrder(cards) == 5 && f.getPackageOrder() == 7 && f.getPackageOrder(ins) == 0 && f.getPackageOrder(uni) == 0 && f.handReserve() == 12);
        double t = f.takePackageOrder(cards, 6);
        check("a card package of 6 takes the cards' order of 5 first, then 1 of the order of any kind (took " + t + "; left " + f.getPackageOrder(cards) + " and " + f.getPackageOrder() + ")",
                t == 6 && f.getPackageOrder(cards) == 0 && f.getPackageOrder() == 6);
        t = f.takePackageOrder(uni, 4);
        check("an uninsured package of 4, with no order of its kind, takes 4 of the order of any kind, as LP1's hand did (took " + t + ")", t == 4 && f.getPackageOrder() == 2 && f.getPackageOrder(uni) == 0);
        t = f.takePackageOrder(ins, 10);
        check("an insured package of 10 takes the 2 left of it, and no more (took " + t + ")", t == 2 && f.getPackageOrder() == 0 && f.handReserve() == 0);
        TreasuryFund poor = fundWith(3);
        poor.orderPackages(uni, 5);
        poor.orderPackages(7);
        t = poor.takePackageOrder(uni, 6);
        check("a fund with 3 in cash, ordering 5 of uninsured and 7 of any kind, takes 3 for an uninsured package of 6: its kind's order first, never past its cash (took " + t + ")",
                t == 3 && poor.getPackageOrder(uni) == 2 && poor.getPackageOrder() == 7);
        TreasuryFund overdrawn = fundWith(-5);
        overdrawn.orderPackages(cards, 5);
        overdrawn.orderPackages(7);
        t = overdrawn.takePackageOrder(cards, 6);
        check("a fund overdrawn takes nothing for a package, and its orders stand (took " + t + ")", t == 0 && overdrawn.getPackageOrder(cards) == 5 && overdrawn.getPackageOrder() == 7);
        poor.orderPackages(ins, 1);
        poor.orderPackages(cards, 2);
        check("the hand's reserve is every order, of each kind and of any (" + poor.handReserve() + ")", poor.handReserve() == 2 + 7 + 1 + 2);
        double was = poor.cancelPackageOrder(uni);
        check("an order of a kind cancelled is gone, and its money is the rule's again (" + was + "; reserve " + poor.handReserve() + ")", was == 2 && poor.getPackageOrder(uni) == 0 && poor.handReserve() == 10);
        poor.redenominate(.5);
        check("a reform scales each kind's order once (" + poor.getPackageOrder(ins) + ", " + poor.getPackageOrder(cards) + ")", poor.getPackageOrder(ins) == .5 && poor.getPackageOrder(cards) == 1 && poor.getPackageOrder() == 3.5);
        poor.dropPackageOrder();
        boolean none = poor.getPackageOrder() == 0 && poor.handReserve() == 0;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) none &= poor.getPackageOrder(k) == 0;
        check("the month's end drops every order, of any kind and of each", none);
    }

    /**
     * One month of a selling twin: the bank short of capital as SaveFileCheck.sellingCity() leaves it (its cash cut to the middle of its band, so it
     * sells every kind, below par too, to lend on), the fund paid into as the selling city's months are, the player's orders placed; and what the
     * sale did, read after it.
     */
    static final class Hand {
        final double[] offered = new double[3], fund = new double[3], abroad = new double[3], proceeds = new double[3], fundPrice = new double[3], orderAfter = new double[3];
        double cashBefore, reserveBefore, cashFreeBefore, spent, reserveAfter, cashFreeAfter, cashAfter, anyAfter, worthBefore, heldBefore, roomBefore;
        int liveBefore;

        Hand(Game g, double[] byKind, double any) {
            this(g, 1e12, () -> {
                for (LoanPackage.Kind k : LoanPackage.Kind.values()) if (byKind[k.ordinal()] > 0) g.fundBuyPackages(k, byKind[k.ordinal()]);
                if (any > 0) g.fundBuyPackages(any);
            });
        }

        /** The same month with this paid into the fund first (nothing for the fund the selling city left), and the player's hand as `orders` places, or withdraws, it. */
        Hand(Game g, double payIn, Runnable orders) {
            TreasuryFund f = g.getFund();
            Bank bank = g.getBank();
            double middle = (bank.capitalMinimum() + bank.capitalTarget()) / 2;
            bank.setCash(bank.getCash() - bank.equity() * (1 - middle / bank.capitalRatio()));
            SaveFileCheck.quietly(() -> {
                if (payIn > 0) g.fundPayIn(payIn);
                orders.run();
            });
            worthBefore = g.fundValue(); heldBefore = g.getBank().packages().heldBy(LoanPackage.Buyer.FUND); roomBefore = g.getBank().packages().fundRoom(worthBefore);
            cashBefore = f.getCash(); reserveBefore = f.handReserve(); cashFreeBefore = g.fundCashFree(); liveBefore = g.getBank().packages().live.size();
            SaveFileCheck.quietly(() -> ParkingCheck.play(g, 0));
            LoanPackage.Book b = g.getBank().packages();
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) {
                int i = k.ordinal();
                offered[i] = b.offered(k); fund[i] = b.soldTo(k, LoanPackage.Buyer.FUND); abroad[i] = b.soldTo(k, LoanPackage.Buyer.ABROAD);
                proceeds[i] = b.proceeds(k); fundPrice[i] = b.lastPrice(k, LoanPackage.Buyer.FUND); orderAfter[i] = f.getPackageOrder(k);
            }
            spent = f.getMonthPackagesBought(); reserveAfter = f.handReserve(); cashFreeAfter = g.fundCashFree(); cashAfter = f.getCash(); anyAfter = f.getPackageOrder();
            System.out.printf("   month %d: offered %s, the fund bought %s at %s, abroad %s, the sales brought %s; the fund spent %.6f, its orders left %s and %.6f%n", g.getMonth(),
                    java.util.Arrays.toString(offered), java.util.Arrays.toString(fund), java.util.Arrays.toString(fundPrice), java.util.Arrays.toString(abroad),
                    java.util.Arrays.toString(proceeds), spent, java.util.Arrays.toString(orderAfter), anyAfter);
        }
    }

    static void handByKind() {
        System.out.println("--- 9. the player's hand by kind (LP4): an order of a kind buys that kind alone, and the bank's sale goes on whether the fund buys or not ---");
        LoanPackage.Kind ins = LoanPackage.Kind.INSURED, uni = LoanPackage.Kind.UNINSURED, cards = LoanPackage.Kind.CARDS;
        Game none = SaveFileCheck.sellingCity("package-check-hand-none"), past = SaveFileCheck.sellingCity("package-check-hand-past"),
                half = SaveFileCheck.sellingCity("package-check-hand-half"), anyKind = SaveFileCheck.sellingCity("package-check-hand-any");
        boolean alike = true;
        for (Game g : List.of(past, half, anyKind)) {
            alike &= g.getFund().getCash() == none.getFund().getCash() && g.getBank().packages().live.size() == none.getBank().packages().live.size()
                    && g.getBank().packages().heldBy(LoanPackage.Buyer.FUND) == none.getBank().packages().heldBy(LoanPackage.Buyer.FUND) && g.getCash() == none.getCash();
        }
        check("fixture: the four selling cities are built alike (the fund's cash " + none.getFund().getCash() + ", " + none.getBank().packages().live.size() + " live packages)", alike);

        // The seam: an order past the free cash holds the free cash alone; a second has none to hold; a cancel frees it; a second cancel finds none.
        TreasuryFund pf = past.getFund();
        double free = past.fundCashFree();
        SaveFileCheck.quietly(() -> past.fundBuyPackages(cards, 2 * free));
        double held = pf.getPackageOrder(cards), freeAfter = past.fundCashFree();
        SaveFileCheck.quietly(() -> past.fundBuyPackages(uni, 1));
        check("Game.fundBuyPackages(kind) holds no more than the fund's free cash (" + free + " ordered twice over: " + held + "), and an order after it has none to hold",
                free > 0 && held == free && freeAfter == 0 && pf.getPackageOrder(uni) == 0);
        boolean[] cancelled = new boolean[2];
        SaveFileCheck.quietly(() -> { cancelled[0] = past.fundCancelPackages(cards); cancelled[1] = past.fundCancelPackages(cards); });
        check("Game.fundCancelPackages(kind) withdraws it and frees its cash (" + past.fundCashFree() + "), and finds none the second time",
                cancelled[0] && !cancelled[1] && pf.getPackageOrder(cards) == 0 && past.fundCashFree() == free);

        Hand b = new Hand(none, new double[3], 0);
        double big = pf.getCash() / 4;
        Hand c = new Hand(past, new double[] {0, big, big}, 0);
        Hand a = new Hand(half, new double[] {0, c.proceeds[uni.ordinal()] / 2, c.proceeds[cards.ordinal()] / 2}, 0);
        boolean sells = true;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) sells &= b.offered[k.ordinal()] > 0;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) sells &= b.fund[k.ordinal()] + b.abroad[k.ordinal()] > 0;
        check("fixture: with no order the bank, short of capital, offers and sells loans of all three kinds (" + java.util.Arrays.toString(b.offered) + "), and the fund's rule buys insured ones (" + b.fund[0] + ")", sells && b.fund[0] > 0);
        check("with no order of a kind the hand buys none of it, and the rule buys no uninsured mortgages or cards (" + b.fund[1] + ", " + b.fund[2] + ")", b.fund[1] == 0 && b.fund[2] == 0);
        check("fixture: the orders past the offer are each more than the kind's whole sale brought (" + big + " against " + c.proceeds[1] + " and " + c.proceeds[2] + ")",
                big > c.proceeds[1] && big > c.proceeds[2] && c.reserveBefore == 2 * big && same(c.cashFreeBefore, c.cashBefore - 2 * big));
        for (LoanPackage.Kind k : new LoanPackage.Kind[] {uni, cards}) {
            int i = k.ordinal();
            check("an order of " + k + " past the offer takes the whole offer of its kind (" + c.fund[i] + " of " + c.offered[i] + "), and abroad none of it", same(c.fund[i], c.offered[i]) && c.abroad[i] == 0);
        }
        for (Hand h : List.of(c, a)) {
            String which = h == c ? "past the offer" : "of half of it";
            boolean offer = true, sold = true;
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) {
                int i = k.ordinal();
                offer &= same(h.offered[i], b.offered[i]);
                sold &= same(h.fund[i] + h.abroad[i], b.fund[i] + b.abroad[i]);
            }
            check("the bank offers as much of each kind with orders " + which + " as with none, and sells as much: the fund's orders move who buys, not the sale", offer && sold);
            check("...and orders of the other kinds leave the insured packages to the rule as it had them with none (" + h.fund[0] + ", " + b.fund[0] + ")", same(h.fund[0], b.fund[0]));
            boolean dropped = h.anyAfter == 0 && h.reserveAfter == 0 && h.cashFreeAfter == Math.max(0, h.cashAfter);
            for (double o : h.orderAfter) dropped &= o == 0;
            check("...and at the month's end what the orders " + which + " did not take is dropped, and the cash they held is the rule's again (free " + h.cashFreeAfter + " of " + h.cashAfter + ")", dropped);
        }
        double orderU = c.proceeds[uni.ordinal()] / 2, orderC = c.proceeds[cards.ordinal()] / 2;
        check("orders of half what each kind's whole sale brought share each kind with abroad (uninsured " + a.fund[1] + " and " + a.abroad[1] + ", cards " + a.fund[2] + " and " + a.abroad[2] + ")",
                a.fund[1] > 0 && a.abroad[1] > 0 && a.fund[2] > 0 && a.abroad[2] > 0);
        // What LP1 left the player (0.9.309, the order of any kind): an order of what the cards cost is taken by the month's first packages, the insured, so it buys no card.
        Hand d = new Hand(anyKind, new double[3], orderC);
        check("an order of any kind of what the cards' half cost (" + orderC + ") buys no card (" + d.fund[2] + "): the insured packages, sold first, take it, and the rule buys that much less of them ("
                        + d.fund[0] + " insured in all, as with no order)", d.fund[2] == 0 && same(d.fund[0], b.fund[0]) && same(d.spent, b.spent));
        double cardSpend = a.fund[2] * a.fundPrice[2] / 100;
        check("the cards' order is spent on cards to the cent: their balance at the fund's price (" + cardSpend + "; ordered " + orderC + ")", same(cardSpend, orderC));
        check("...and the uninsured order on uninsured mortgages: the fund spent its rule's insured and the two orders to the cent (" + (a.spent - b.spent) + " over the rule's; ordered " + (orderU + orderC) + ")",
                same(a.spent - b.spent, orderU + orderC));

        // The rule's room: FUND_SHARE of the fund's worth less what it holds of every kind, never under nothing; the desk reads it and the orders.
        LoanPackage.Book book = none.getBank().packages();
        double heldAll = book.heldBy(LoanPackage.Buyer.FUND), heldKinds = 0;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) heldKinds += book.heldBy(LoanPackage.Buyer.FUND, k);
        check("fixture: the fund holds packages of the kinds its hand bought too (uninsured " + book.heldBy(LoanPackage.Buyer.FUND, uni) + ", cards " + book.heldBy(LoanPackage.Buyer.FUND, cards) + "), and its holdings by kind are its holdings",
                book.heldBy(LoanPackage.Buyer.FUND, uni) + book.heldBy(LoanPackage.Buyer.FUND, cards) > 0 && same(heldKinds, heldAll));
        double worth = none.fundValue(), room = book.fundRoom(worth);
        System.out.printf("   the fund's worth %.6f, its packages %.6f, the rule's room %.6f (%.0f%% of its worth less what it holds)%n", worth, heldAll, room, 100 * LoanPackage.FUND_SHARE);
        check("the rule's room is FUND_SHARE of the fund's worth less what it holds of every kind (" + room + ")", same(room, LoanPackage.FUND_SHARE * worth - heldAll) && room > 0);
        check("...at a worth that puts twice its holdings in the share, the room is its holdings (" + book.fundRoom(2 * heldAll / LoanPackage.FUND_SHARE) + ")", same(book.fundRoom(2 * heldAll / LoanPackage.FUND_SHARE), heldAll));
        check("...and at one that puts half of them in it, the room is nothing, never under it (" + book.fundRoom(heldAll / 2 / LoanPackage.FUND_SHARE) + ")", book.fundRoom(heldAll / 2 / LoanPackage.FUND_SHARE) == 0);
        SaveFileCheck.quietly(() -> { none.fundBuyPackages(ins, 3); none.fundBuyPackages(cards, 5); none.fundBuyPackages(2); });
        FundView.PackageDesk desk = FundView.packageDesk(none);
        boolean reads = same(desk.room(), book.fundRoom(none.fundValue())) && desk.ruleShare() == LoanPackage.FUND_SHARE && desk.worth() == none.fundValue()
                && desk.anyOrder() == none.getFund().getPackageOrder() && desk.cashFree() == none.fundCashFree() && desk.kinds().size() == 3;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) {
            FundView.PackageKind r = desk.of(k);
            reads &= r.kind() == k && r.offered() == book.offered(k) && r.fundBought() == book.soldTo(k, LoanPackage.Buyer.FUND) && r.fundPrice() == book.lastPrice(k, LoanPackage.Buyer.FUND)
                    && r.abroadBought() == book.soldTo(k, LoanPackage.Buyer.ABROAD) && r.held() == book.heldBy(LoanPackage.Buyer.FUND, k) && r.order() == none.getFund().getPackageOrder(k);
        }
        check("FundView's desk reads the book's and the fund's own figures: the room, each kind's sale, holding and order (3 insured, 5 cards), the order of any kind (2) and the free cash", reads
                && desk.of(ins).order() == 3 && desk.of(cards).order() == 5 && desk.of(uni).order() == 0 && desk.anyOrder() == 2);
    }

    /* ===== 10. the player's hand played (LP4, REV-LP4): each condition of the sale caused by a month that plays ===== */

    /** The selling city's fund drawn down to the cash that leaves its rule `room` of room under its share as the month starts; the rest to the treasury. */
    static void roomOf(Game g, double room) {
        LoanPackage.Book book = g.getBank().packages();
        double worth = g.fundValue(), cash = g.getFund().getCash(), want = (book.heldBy(LoanPackage.Buyer.FUND) + room) / LoanPackage.FUND_SHARE - (worth - cash);
        SaveFileCheck.quietly(() -> g.fundDrawOut(cash - want));
    }

    static void handPlayed() {
        System.out.println("--- 10. the player's hand played (LP4): one room for hand and rule, a cancelled order, an insured order, each in a month that plays ---");
        LoanPackage.Kind ins = LoanPackage.Kind.INSURED, uni = LoanPackage.Kind.UNINSURED, cards = LoanPackage.Kind.CARDS;
        int i = ins.ordinal();
        Game none = SaveFileCheck.sellingCity("package-check-played-none"), cancelled = SaveFileCheck.sellingCity("package-check-played-cancelled"),
                byCards = SaveFileCheck.sellingCity("package-check-played-cards"), byIns = SaveFileCheck.sellingCity("package-check-played-insured"),
                past = SaveFileCheck.sellingCity("package-check-played-past");
        boolean alike = true;
        for (Game g : List.of(cancelled, byCards, byIns, past)) {
            alike &= g.getFund().getCash() == none.getFund().getCash() && g.fundValue() == none.fundValue() && g.getCash() == none.getCash()
                    && g.getBank().packages().heldBy(LoanPackage.Buyer.FUND) == none.getBank().packages().heldBy(LoanPackage.Buyer.FUND);
        }
        check("fixture: the five selling cities are built alike (the fund worth " + none.fundValue() + ", its cash " + none.getFund().getCash() + ")", alike);

        // (b) An order of each kind placed and withdrawn, nothing placed after it: the month that plays is the month with no order.
        Hand b = new Hand(none, 0, () -> {});
        double offer = b.offered[i], price = b.fundPrice[i];
        boolean[] withdrawn = new boolean[3];
        Hand c = new Hand(cancelled, 0, () -> {
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) cancelled.fundBuyPackages(k, offer * price / 100);
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) withdrawn[k.ordinal()] = cancelled.fundCancelPackages(k);
        });
        check("fixture: an order of each kind was placed and withdrawn, nothing placed after it, and the month plays with nothing held back (" + c.reserveBefore + ")",
                withdrawn[0] && withdrawn[1] && withdrawn[2] && c.reserveBefore == 0 && c.cashFreeBefore == c.cashBefore);
        check("a cancelled order buys nothing of its kind in the month that plays: the uninsured mortgages and the cards go abroad whole (the fund " + c.fund[uni.ordinal()] + " and " + c.fund[cards.ordinal()] + ")",
                c.fund[uni.ordinal()] == 0 && c.fund[cards.ordinal()] == 0 && c.offered[uni.ordinal()] > 0 && c.offered[cards.ordinal()] > 0
                        && same(c.abroad[uni.ordinal()], c.offered[uni.ordinal()]) && same(c.abroad[cards.ordinal()], c.offered[cards.ordinal()]));
        check("...and the month is the month with no order, to the bit: the insured the rule bought (" + c.fund[i] + "), what the fund spent and the cash it ends with",
                c.fund[i] == b.fund[i] && c.spent == b.spent && c.cashAfter == b.cashAfter && java.util.Arrays.equals(c.abroad, b.abroad));

        // (a) One room. Two twins drawn down alike to a rule's room of half the insured offer, each holding back the same money from the rule's cash
        // until the sale (an order of cards in one, of insured mortgages in the other), so the month runs alike up to it.
        double h = offer / 8 * price / 100;
        roomOf(byCards, offer / 2);
        roomOf(byIns, offer / 2);
        Hand r = new Hand(byCards, 0, () -> byCards.fundBuyPackages(cards, h));
        Hand o = new Hand(byIns, 0, () -> byIns.fundBuyPackages(ins, h));
        double x = h * 100 / o.fundPrice[i], mark = LoanPackage.FUND_SHARE * (o.fundPrice[i] / 100 - 1) * x, ruleO = o.fund[i] - x;
        check("fixture: twins drawn down alike to a rule's room of half the insured offer (" + r.roomBefore + " of " + offer + "), each holding back " + h + " (of cards in one, of insured in the other)",
                r.worthBefore == o.worthBefore && r.roomBefore == o.roomBefore && same(r.roomBefore, offer / 2) && r.reserveBefore == h && o.reserveBefore == h);
        check("fixture: the room binds: with no insured order the rule buys part of the insured offer (" + r.fund[i] + ") and abroad the rest (" + r.abroad[i] + "), and the hand's insured buy is less than that part (" + x + ")",
                r.fund[i] > 0 && r.abroad[i] > 0 && same(r.fund[i] + r.abroad[i], offer) && x < r.fund[i] && o.fundPrice[i] == r.fundPrice[i]);
        System.out.printf("   the rule bought %.15f with no insured order; the hand %.15f and the rule %.15f with one; the hand's buy took %.3e off the room through the worth%n", r.fund[i], x, ruleO, mark);
        check("the hand's insured purchase (" + x + ") cuts the rule's piece by that much (" + ruleO + " against " + r.fund[i] + "): one room, FUND_SHARE of the fund's worth, for hand and rule, "
                        + "and FUND_SHARE of what the buy over par took off the worth (" + mark + ")",
                Math.abs(r.fund[i] - x - mark - ruleO) <= 1e-12 * offer);
        check("...and abroad takes what the fund did not: the bank sells as much either way (" + o.abroad[i] + " against " + r.abroad[i] + ")",
                same(o.abroad[i] - r.abroad[i], r.fund[i] - o.fund[i]) && same(o.fund[i] + o.abroad[i], offer));

        // (c) An insured order past the room: the owner's hand is held to the fund's cash, not to the rule's room (LP1's design); the rule buys none.
        double hp = 3 * offer / 4 * price / 100;
        roomOf(past, offer / 2);
        Hand q = new Hand(past, 0, () -> past.fundBuyPackages(ins, hp));
        double xp = hp * 100 / q.fundPrice[i];
        check("fixture: an insured order for " + xp + " of the month's insured offer of " + offer + ", past the room the rule filled with none (" + r.fund[i] + ")", xp > r.fund[i] && xp < offer && q.reserveBefore == hp);
        check("an insured order plays and buys what it ordered (" + q.fund[i] + "), spent to the cent (" + q.spent + " of " + hp + "), and the rule buys none on top: the hand is held to the fund's cash, not to the rule's room",
                same(q.fund[i], xp) && same(q.spent, hp) && same(q.abroad[i], offer - xp));
        LoanPackage.Book pb = past.getBank().packages();
        double heldAfter = pb.heldBy(LoanPackage.Buyer.FUND), worthAfter = past.fundValue();
        check("...so the order takes the fund past its rule's share of its worth (" + heldAfter + " in loans of " + worthAfter + "), and the desk's room reads none (" + FundView.packageDesk(past).room() + ")",
                heldAfter > LoanPackage.FUND_SHARE * worthAfter && FundView.packageDesk(past).room() == 0);
    }

    public static void main(String[] args) {
        if ("10".equals(System.getProperty("package.only"))) {       // -Dpackage.only=10: the hand played alone (LP4)
            handPlayed();
            System.out.println("PackageCheck: " + fails + " failures");
            System.exit(fails == 0 ? 0 : 1);
        }
        if ("9".equals(System.getProperty("package.only"))) {        // -Dpackage.only=9: the player's hand by kind alone (LP4)
            handTake();
            handByKind();
            System.out.println("PackageCheck: " + fails + " failures");
            System.exit(fails == 0 ? 0 : 1);
        }
        prices();
        Game selling = SaveFileCheck.sellingCity("package-check-selling");
        List<Month> months = new ArrayList<>();
        for (int i = 0; i < 12; i++) months.add(new Month(selling, i % 2 == 0));    // the fund orders every other month: abroad buys what it does not
        Game fallen = SaveFileCheck.sellingCity("package-check-fall");
        List<Month> fall = afterAFall(fallen);
        passThrough(months, fallen);
        shortSales(fall);
        laxity(twin("package-check-lax-sells", CreditRules.Dial.RETENTION.initial, true), twin("package-check-lax-keeps", 1, true));
        appetite();
        appetitePlayed();
        money(months, fall, fallen);
        crunch();
        mends();
        freedContract();
        arrearsRecovery();
        destroyedHome();
        destroyedInsured();
        destroyedUnsold();
        exitMonth();
        partialDestruction("package-check-partial-within", false);
        partialDestruction("package-check-partial-past", true);
        twelveMonths();
        laxByContract();
        handTake();
        handByKind();
        handPlayed();
        // saves are SaveFileCheck's (packagesCrossASave)
        System.out.println("PackageCheck: " + fails + " failures");
        System.exit(fails == 0 ? 0 : 1);
    }
}
