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
            + "meanPrice,priceToIncome,quoteMin,quoteMax,rateUninsured,rateInsured";

    // the flows since the last row
    static double billed, paid, unpaid, interest, principal, ownersTake, rent, rentersTake, listed, exitsIn, cohortsIn,
            sold, soldRE, soldValue, boughtRE, tradeQ, tradeV;

    public static void main(String[] args) throws Exception {
        int every = Integer.getInteger("r1gh.every", 12);
        PrintWriter w = new PrintWriter(new FileWriter(System.getProperty("r1gh.out", "target/r1gh.csv")), true);
        w.println(HEADER);
        LongPlaytest.passiveObserver = (g, before) -> {
            if (before) return;
            month(g);
            if (g.getMonth() % every == 0) row(w, g);
        };
        LongPlaytest.main(args);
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
        for (int s = 0; s < 5; s++) { sold += hm.closedHomes(s); soldValue += hm.closedValue(s); }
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
        w.printf("%d,%d,%.1f,%.1f,%.4f,%.4f,%.4f,%.4f,%.4f,%.1f,%.4f,%.0f,%.0f,%.0f,%.0f,%.0f,%.0f,%.0f,%.0f,%.4f,%.0f,%.0f,%.4f,%.4f,%.2f,%.0f,"
                        + "%.1f,%.1f,%.1f,%.1f,%.1f,%.0f,%.1f,%.1f,%.1f,%.0f,%.3f,%.0f,%.0f,%.4f,%.4f%n",
                g.getMonth(), g.getPopulationManager().getPopulation(), H, O, H > 0 ? O / H : 0,
                yH > 0 ? yO / yH : 0, eH > 0 ? eO / eH : 0, rH > 0 ? rO / rH : 0, H > 0 ? want / H : 0,
                mortHomes, O > 0 ? mortHomes / O : 0, bal, mortHomes > 0 ? bal / mortHomes : 0,
                billed, paid, unpaid, interest, principal, ownersTake, ownersTake > 0 ? billed / ownersTake : 0,
                rent, rentersTake, rentersTake > 0 ? rent / rentersTake : 0, g.getHouseholds().getRentBurden(), perHh,
                wH > 0 ? wS / wH : 0,
                listed, exitsIn, cohortsIn, sold, soldRE, soldValue, boughtRE, hm.exitHomes(), unsoldCohorts,
                price, perHh > 0 ? price / (12 * perHh) : 0, qMin == Double.MAX_VALUE ? 0 : qMin, qMax,
                hm.rate(g, false), hm.rate(g, true));
        billed = paid = unpaid = interest = principal = ownersTake = rent = rentersTake = listed = exitsIn = cohortsIn = 0;
        sold = soldRE = soldValue = boughtRE = tradeQ = tradeV = 0;
    }
}
