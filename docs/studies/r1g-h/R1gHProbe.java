package ham.citybuildersim;

import java.io.FileWriter;
import java.io.PrintWriter;

/**
 * R1g-H's measure of the homes households own: the playtest itself (LongPlaytest.main, its 1900 city by default,
 * today's under -Dplaytest.founded=today) read after every month through LongPlaytest.passiveObserver, a row of a
 * CSV every -Dr1gh.every months (12): the stocks as the month ended, the flows summed over the months since the last row.
 * WHY A PROBE AND NOT A HARNESS: the brief asks for a measure against the census before any change; nothing here
 * writes to the city. Compiled against target/classes into target/r1gh, never into the jar:
 *   javac -cp target/classes -d target/r1gh docs/studies/r1g-h/R1gHProbe.java
 *   java -cp "target/r1gh;target/classes;$(cat target/classpath.txt)" -Dr1gh.out=target/r1gh-1900.csv ham.citybuildersim.R1gHProbe
 */
public final class R1gHProbe {

    static final String HEADER = "month,pop,households,owners,ownerShare,youngShare,establishedShare,retiredShare,wantedShare,"
            + "mortgagedHomes,mortgagedShareOfOwners,mortgageBalance,balancePerMortgagedHome,"
            + "ownerBilled,ownerPaid,ownerUnpaid,ownerInterest,ownerPrincipal,ownersTakeHome,ownerBurden,"
            + "rent,rentersTakeHome,renterBurden,rentBurdenReported,takeHomePerHousehold,savingsPerWorkingHousehold,"
            + "listedRE,putUpExits,putUpCohorts,sold,soldRE,soldValue,boughtRE,unsoldExits,unsoldCohorts,"
            + "meanPrice,priceToIncome,quoteMin,quoteMax,rateUninsured,rateInsured,stageHomes,tradedUp,tradedDown,soldTrade,netTrade,tradersSeeking,tradersBought,tradersKept";

    // the flows since the last row
    static double billed, paid, unpaid, interest, principal, ownersTake, rent, rentersTake, listed, exitsIn, cohortsIn,
            sold, soldRE, soldValue, boughtRE, tradeQ, tradeV, stageHomes, tradedUp, tradedDown, soldTrade, netTrade, seeking, tradersBought, tradersKept;

    public static void main(String[] args) throws Exception {
        int every = Integer.getInteger("r1gh.every", 12);
        PrintWriter w = new PrintWriter(new FileWriter(System.getProperty("r1gh.out", "target/r1gh.csv")), true);
        w.println(HEADER);
        java.util.Set<Integer> testAt = new java.util.HashSet<>();
        for (String s : System.getProperty("r1gh.tests", "").split(",")) if (!s.isBlank()) testAt.add(Integer.parseInt(s.trim()));
        PrintWriter t = testAt.isEmpty() ? null
                : new PrintWriter(new FileWriter(System.getProperty("r1gh.testsOut", "target/r1gh-tests.txt")), true);
        // -Dr1gh.rules=minDown,amortizationMonths,stressAdd,gds,tds: the city's credit rules (HO4's levers, the player's) set before
        // its first month, a counterfactual of the terms; the playtest's player never moves them.
        String rules = System.getProperty("r1gh.rules");
        boolean[] set = {rules == null};
        LongPlaytest.passiveObserver = (g, before) -> {
            if (!set[0]) {
                String[] v = rules.split(",");
                CreditRules r = g.getBank().credit();
                r.set(CreditRules.Dial.MIN_DOWN, Double.parseDouble(v[0]));
                r.set(CreditRules.Dial.AMORTIZATION, Double.parseDouble(v[1]));
                r.set(CreditRules.Dial.STRESS_ADD, Double.parseDouble(v[2]));
                r.set(CreditRules.Dial.GDS, Double.parseDouble(v[3]));
                r.set(CreditRules.Dial.TDS, Double.parseDouble(v[4]));
                set[0] = true;
                System.err.printf("r1gh: rules set at m%d: down %.2f, %d months, stress %.4f, GDS %.2f, TDS %.2f%n", g.getMonth(),
                        r.minDown(), r.amortizationMonths(), r.stressAdd(), r.gds(), r.tds());
            }
            if (before) return;
            month(g);
            if (g.getMonth() % every == 0) row(w, g);
            if (t != null && testAt.contains(g.getMonth())) tests(t, g);
        };
        LongPlaytest.main(args);
    }

    /**
     * The tests a would-be buyer faces, as HomeMarket.searches() strikes its Buyer: per cell that seeks (want over owning),
     * weighted by its seekers, the share whose savings meet the cheapest class's 5%-down need (the down payment and the closing
     * tax), the share whose income meets it (the largest of GDS, TDS and the cash test, and each apart), the same at 20% down,
     * and the share that can buy any class at any tier (HomeLoan.regions). The rent here is the accounts' mean per household.
     */
    static void tests(PrintWriter t, Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        HouseholdAccounts acc = g.getHouseholds();
        CreditRules rules = g.getBank().credit();
        java.util.List<HomeLoan.Offer> offers = new java.util.ArrayList<>();
        HomeLoan.Offer cheapest = null;
        for (HomeMarket.ClassRow r : hm.snapshot().classes) {
            if (!(r.quote > 0)) continue;
            HomeLoan.Offer o = new HomeLoan.Offer(r.quote, new HomeLoan.Carry(r.tax, r.fee, r.ownerCost, r.heat, 0));
            offers.add(o);
            if (cheapest == null || o.price() < cheapest.price()) cheapest = o;
        }
        if (cheapest == null) { t.printf("m%d no class with a quote%n", g.getMonth()); return; }
        double rate = hm.rate(g, true);
        double seek = 0, sav5 = 0, inc5 = 0, gds5 = 0, tds5 = 0, cash5 = 0, both5 = 0, sav20 = 0, inc20 = 0, any = 0, savMean = 0, need5 = 0, gross = 0, take = 0;
        double eT = 0, subT = 0, rentT = 0, carryT = 0, contractT = 0, leaseRentT = 0;
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        for (Household c : hb.cells()) {
            double want = c instanceof RetiredHousehold ? HomeMarket.WANT_RETIRED
                    : c instanceof WorkingHousehold wk ? (wk.stage() == AdultStage.YOUNG ? HomeMarket.WANT_YOUNG : HomeMarket.WANT_ESTABLISHED) : -1;
            if (want < 0 || c.isEmpty()) continue;
            double h = c.households(), gap = Math.max(0, want * h - c.owners() * h);
            double s = HomeMarket.BUY_PACE / 12 * gap * (1 - Math.min(1, Math.max(0, c.shutOut())));
            double takeHome = c.disposable();
            if (!(s > 0) || !(takeHome > 0)) continue;
            double net = acc.getRowDisposable(c.row()), pay = acc.getRowWages(c.row()) + acc.getRowPensions(c.row());
            double gr = net > 0 && pay > net ? takeHome * pay / net : takeHome;
            double leaseRent = 0;
            if (market.active()) for (HousingChoice.Lease l : market.leases()) if (l.cell().equals(c.key()) || l.cell().startsWith(c.key() + "#")) leaseRent += l.bill();
            double rent = market.active() ? leaseRent / h : acc.rentPerHousehold() * c.rentShare();
            double essentials = c.subsistence() + Math.max(0, takeHome - c.afterFixed() - rent);
            double otherDebt = c.minimumDue() + c.studentInterest() + c.studentRepaid() + c.lostHomePayment();
            HomeLoan.Buyer b = new HomeLoan.Buyer(gr, takeHome, essentials, otherDebt, c.savings(), CellSpread.SAVINGS_SIGMA, HomeLoan.INCOME_SIGMA);
            HomeLoan.Tier[] tiers = HomeLoan.tiers(b, cheapest, rate, rules);
            HomeLoan.Tier t5 = tiers[0], t20 = tiers[tiers.length - 1];
            seek += s;
            savMean += s * c.savings(); need5 += s * t5.savings(); gross += s * gr; take += s * takeHome;
            sav5 += s * CellSpread.above(t5.savings(), c.savings(), CellSpread.SAVINGS_SIGMA);
            inc5 += s * CellSpread.above(t5.income(), 1, HomeLoan.INCOME_SIGMA);
            gds5 += s * CellSpread.above(t5.gdsIncome(), 1, HomeLoan.INCOME_SIGMA);
            tds5 += s * CellSpread.above(t5.tdsIncome(), 1, HomeLoan.INCOME_SIGMA);
            cash5 += s * CellSpread.above(t5.cashIncome(), 1, HomeLoan.INCOME_SIGMA);
            both5 += s * CellSpread.above(t5.savings(), c.savings(), CellSpread.SAVINGS_SIGMA) * CellSpread.above(t5.income(), 1, HomeLoan.INCOME_SIGMA);
            sav20 += s * CellSpread.above(t20.savings(), c.savings(), CellSpread.SAVINGS_SIGMA);
            inc20 += s * CellSpread.above(t20.income(), 1, HomeLoan.INCOME_SIGMA);
            double m = 0;
            for (HomeLoan.Region r : HomeLoan.regions(b, offers, rate, rules)) if (r.mask() != 0) m += r.mass;
            any += s * m;
            HomeLoan.Carry cy = cheapest.carry();
            eT += s * essentials / takeHome; subT += s * c.subsistence() / takeHome; rentT += s * rent / takeHome;
            carryT += s * (cy.tax() + cy.fee() + cy.ownerCost() + cy.parking()) / takeHome; contractT += s * t5.contractPayment() / takeHome;
        }
        if (!(seek > 0)) { t.printf("m%d no seekers%n", g.getMonth()); return; }
        t.printf("m%d over take-home, seeker-weighted: essentials %.3f (food %.3f) rent paid %.3f | the cheapest class: owner carry %.3f contract payment at 5%% %.3f%n",
                g.getMonth(), eT / seek, subT / seek, rentT / seek, carryT / seek, contractT / seek);
        // By stage, every cell, household-weighted sums (a ratio of sums): what the stage's households take home and what its food,
        // its essentials and its rent take of it, its savings, the share of its households in cells whose food is over their take-home,
        // and the share that passes the cash test at the cheapest class at 5% down.
        String[] stage = {"young", "established", "retired", "other"};
        double[] H = new double[4], T = new double[4], F = new double[4], E = new double[4], R = new double[4], S = new double[4], under = new double[4], cash = new double[4];
        for (Household c : hb.cells()) {
            if (c.isEmpty()) continue;
            int k = c instanceof RetiredHousehold ? 2 : c instanceof WorkingHousehold wk ? (wk.stage() == AdultStage.YOUNG ? 0 : 1) : 3;
            double h = c.households(), takeHome = c.disposable();
            double leaseRent = 0;
            if (market.active()) for (HousingChoice.Lease l : market.leases()) if (l.cell().equals(c.key()) || l.cell().startsWith(c.key() + "#")) leaseRent += l.bill();
            double rent = market.active() ? leaseRent / h : acc.rentPerHousehold() * c.rentShare();
            double essentials = c.subsistence() + Math.max(0, takeHome - c.afterFixed() - rent);
            H[k] += h; T[k] += h * takeHome; F[k] += h * c.subsistence(); E[k] += h * essentials; R[k] += h * rent; S[k] += h * c.savings();
            if (c.subsistence() > takeHome) under[k] += h;
            if (takeHome > 0) {
                double net = acc.getRowDisposable(c.row()), pay = acc.getRowWages(c.row()) + acc.getRowPensions(c.row());
                double gr = net > 0 && pay > net ? takeHome * pay / net : takeHome;
                double otherDebt = c.minimumDue() + c.studentInterest() + c.studentRepaid() + c.lostHomePayment();
                HomeLoan.Buyer b = new HomeLoan.Buyer(gr, takeHome, essentials, otherDebt, c.savings(), CellSpread.SAVINGS_SIGMA, HomeLoan.INCOME_SIGMA);
                cash[k] += h * CellSpread.above(HomeLoan.tiers(b, cheapest, rate, rules)[0].cashIncome(), 1, HomeLoan.INCOME_SIGMA);
            }
        }
        // By class, as the working households' mean take-home sees it: the homes standing, the rent asked, the quote (a price over a
        // year's take-home), the owner's carry (tax, fee, upkeep, heat) and the 5%-down contract payment at the city's rules and rate.
        double workT = (T[0] + T[1]) / Math.max(1e-12, H[0] + H[1]);
        HousingInventory inv = g.getBuildingManager().getHousingInventory();
        for (HousingInventory.Stock st : inv.stock()) {
            HousingInventory.Key key = st.key();
            HomeMarket.Charge ch = hm.charge(key);
            double quote = 0;
            for (HomeMarket.ClassRow r : hm.snapshot().classes) if (r.recipe == key.recipe() && key.dwelling().equals(r.dwelling)) quote = r.quote;
            double loanBase = quote * (1 - rules.minDown());
            double contract = HomeLoan.payment(loanBase * (1 + HomeLoan.premiumRate(rules.minDown(), rules.amortizationMonths())), rate, rules.amortizationMonths());
            t.printf("m%d class %s %s: homes %.0f (households own %.0f) | over the workers' take-home %.6g: rent asked %.3f, owner carry %.3f (tax %.3f fee %.3f upkeep %.3f heat %.3f), contract %.3f | quote %.2f years' take-home%n",
                    g.getMonth(), st.recipe().form(), key.dwelling(), st.homes(), inv.owned(key, HousingInventory.Owner.HOUSEHOLD), workT,
                    market.price(key) / workT, (ch.tax() + ch.fee() + ch.ownerCost() + ch.heat()) / workT, ch.tax() / workT, ch.fee() / workT,
                    ch.ownerCost() / workT, ch.heat() / workT, contract / workT, quote / (12 * workT));
        }
        for (int k = 0; k < 4; k++) if (H[k] > 0)
            t.printf("m%d %-11s households %.0f take-home/hh %.6g | of take-home: food %.3f essentials %.3f rent %.3f | savings/hh %.6g | food over take-home %.3f of households | cash test passes %.3f%n",
                    g.getMonth(), stage[k], H[k], T[k] / H[k], F[k] / T[k], E[k] / T[k], R[k] / T[k], S[k] / H[k], under[k] / H[k], cash[k] / H[k]);
        t.printf("m%d seekers/mo %.2f | cheapest %.6g (x%.2f a year's gross, x%.2f take-home) rate %.4f | savings mean %.6g need5 %.6g |"
                        + " pass at 5%%: savings %.3f income %.3f (gds %.3f tds %.3f cash %.3f) both %.3f | at 20%%: savings %.3f income %.3f |"
                        + " any class any tier %.3f | bought this month %.2f%n",
                g.getMonth(), seek, cheapest.price(), cheapest.price() / (12 * gross / seek), cheapest.price() / (12 * take / seek), rate,
                savMean / seek, need5 / seek, sav5 / seek, inc5 / seek, gds5 / seek, tds5 / seek, cash5 / seek, both5 / seek,
                sav20 / seek, inc20 / seek, any / seek, hm.closedHomes(0) + hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3) + hm.closedHomes(4) + hm.closedHomes(5));
    }

    /** The month's flows added to the sums. */
    static void month(Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        billed += hb.homeBillsBilled();
        paid += hb.homeBillsPaid();
        unpaid += hb.homeBillsUnpaid();
        interest += hb.homeBillsInterest();
        principal += hb.homeBillsPrincipal();
        for (Household c : hb.cells()) {
            double h = c.households(), o = c.owners();
            ownersTake += c.disposable() * h * o;
            rentersTake += c.disposable() * h * (1 - o);
        }
        rent += g.getHouseholds().getRent();
        for (HomeMarket.ClassRow r : hm.snapshot().classes) {
            listed += r.listedVacant + r.listedOccupied;
            tradeQ += r.tradeQuantity;
            tradeV += r.tradeValue;
        }
        exitsIn += hm.flow(HomeMarket.EXIT_HOMES_IN);
        cohortsIn += hm.flow(HomeMarket.COHORT_HOMES_IN);
        for (int s = 0; s < 6; s++) { sold += hm.closedHomes(s); soldValue += hm.closedValue(s); }   // HO2: the sixth seller, a stage's trader
        stageHomes += hm.flow(HomeMarket.STAGE_HOMES);
        tradedUp += hm.flow(HomeMarket.TRADED_UP);
        tradedDown += hm.flow(HomeMarket.TRADED_DOWN);
        soldTrade += hm.closedHomes(5);
        netTrade += hm.flow(HomeMarket.NET_TRADE);
        seeking += hm.flow(HomeMarket.TRADERS_SEEKING);                 // REV-HO2 2: the traders who bought a door, and those who found none and kept their homes
        tradersBought += hm.flow(HomeMarket.TRADERS_BOUGHT);
        tradersKept += hm.flow(HomeMarket.TRADERS_KEPT);
        soldRE += hm.closedHomes(0);
        boughtRE += hm.flow(HomeMarket.BOUGHT_HOMES);
    }

    static void row(PrintWriter w, Game g) {
        HouseholdBalance hb = g.getHouseholdBalance();
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        double H = 0, O = 0, yH = 0, yO = 0, eH = 0, eO = 0, rH = 0, rO = 0, want = 0, mortHomes = 0, wH = 0, wS = 0, take = 0;
        for (Household c : hb.cells()) {
            double h = c.households(), o = c.owners() * h;
            H += h; O += o; take += c.disposable() * h;
            if (c instanceof RetiredHousehold) { rH += h; rO += o; want += HomeMarket.WANT_RETIRED * h; }
            else if (c instanceof WorkingHousehold wk) {
                wH += h; wS += c.savings() * h;
                if (wk.stage() == AdultStage.YOUNG) { yH += h; yO += o; want += HomeMarket.WANT_YOUNG * h; }
                else { eH += h; eO += o; want += HomeMarket.WANT_ESTABLISHED * h; }
            }
            for (Household.HomePosition p : c.homePositions().values()) if (p.balance > 0) mortHomes += p.homes * h;
        }
        double bal = hb.homeMortgageBalance(true) + hb.homeMortgageBalance(false);
        double qMin = Double.MAX_VALUE, qMax = 0;
        for (HomeMarket.ClassRow r : hm.snapshot().classes) if (r.quote > 0) { qMin = Math.min(qMin, r.quote); qMax = Math.max(qMax, r.quote); }
        double unsoldCohorts = 0;
        for (HomeMarket.Cohort c : hm.cohorts()) unsoldCohorts += c.homes;
        double price = tradeQ > 0 ? tradeV / tradeQ : 0, perHh = H > 0 ? take / H : 0;
        w.printf("%d,%d,%.1f,%.1f,%.4f,%.4f,%.4f,%.4f,%.4f,%.1f,%.4f,%.6g,%.6g,%.6g,%.6g,%.6g,%.6g,%.6g,%.6g,%.4f,%.6g,%.6g,%.4f,%.4f,%.6g,%.6g,"
                        + "%.1f,%.1f,%.1f,%.1f,%.1f,%.6g,%.1f,%.1f,%.1f,%.6g,%.3f,%.6g,%.6g,%.4f,%.4f,%.2f,%.2f,%.2f,%.2f,%.6g,%.4f,%.4f,%.4f%n",
                g.getMonth(), g.getPopulationManager().getPopulation(), H, O, H > 0 ? O / H : 0,
                yH > 0 ? yO / yH : 0, eH > 0 ? eO / eH : 0, rH > 0 ? rO / rH : 0, H > 0 ? want / H : 0,
                mortHomes, O > 0 ? mortHomes / O : 0, bal, mortHomes > 0 ? bal / mortHomes : 0,
                billed, paid, unpaid, interest, principal, ownersTake, ownersTake > 0 ? billed / ownersTake : 0,
                rent, rentersTake, rentersTake > 0 ? rent / rentersTake : 0, g.getHouseholds().getRentBurden(), perHh,
                wH > 0 ? wS / wH : 0,
                listed, exitsIn, cohortsIn, sold, soldRE, soldValue, boughtRE, hm.exitHomes(), unsoldCohorts,
                price, perHh > 0 ? price / (12 * perHh) : 0, qMin == Double.MAX_VALUE ? 0 : qMin, qMax,
                hm.rate(g, false), hm.rate(g, true), stageHomes, tradedUp, tradedDown, soldTrade, netTrade, seeking, tradersBought, tradersKept);
        billed = paid = unpaid = interest = principal = ownersTake = rent = rentersTake = listed = exitsIn = cohortsIn = 0;
        sold = soldRE = soldValue = boughtRE = tradeQ = tradeV = stageHomes = tradedUp = tradedDown = soldTrade = netTrade = seeking = tradersBought = tradersKept = 0;
    }
}
