package ham.citybuildersim;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ham.citybuildersim.sectors.Construction;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The sector statements (0.7.74, batch S1): SectorStatements' formal
 * statements held to the model's own figures, every sector and the bank,
 * every month of two played cities, and across a save.
 *
 * WHY. Jerus asked for "both a summarized and a detailed actual statement"
 * of every sector, and for the bank's in a bank's own order. A statement
 * whose subtotals are its own sums has to be shown to land on the model's
 * figures, or it is a second set of books that can drift from the first -
 * the screen would then print a gross profit, an operating profit and a
 * cash flow nobody had checked. The spec (the project's
 * spec-sector-statements.md, section 7) lists what must hold; this is it.
 *
 * What this has to prove:
 *   1. THE INCOME STATEMENT: its profit before tax is preTaxIncome to the
 *      cent and its profit netIncome; each subtotal is the model's own
 *      identity (revenue after sales tax, gross, operating); its total result
 *      is the profit and the named outside lines; the finance costs' note
 *      (R1) adds to the line in every month it is counted.
 *   2. THE CASH FLOW: the three sections and the cash at the start, with
 *      unexplained() as the residual, are the cash at the end - which is the
 *      cash - so every term of unexplained() is in exactly one section.
 *   3. THE CLASSIFIED SHEET: current and long-lived assets are the total
 *      assets; what falls due within a year and later are the liabilities;
 *      R2's kinds are the debt line; equity and claims close; last month's
 *      column is last month's sheet.
 *   4. THE EQUITY STATEMENT closes from last month's equity to this month's,
 *      its owners' lines are equityRaised, dividendsPaid and
 *      sharesBoughtBack, and its outside line is the income statement's.
 *   5. THE BANK: its net interest income, total operating income, profit
 *      before tax, profit and what it kept are its Bank.Lines; its interest
 *      income and its fees are their lines; its sheet's totals are the
 *      bank's, its equity in its parts.
 *   6. A SAVE AND A LOAD keep every comparative: every row of every
 *      statement built from saved figures is the same to the cent; R1, R2
 *      and the shares read not counted after the load and counted a month on.
 *   7. THE FORMATS: each sector reads as the kind of business it declares.
 *
 * Both cities cause what is checked: a month with the outside lines, debt
 * falling due within a year, the interest split counted, bonds repaid.
 *
 * BATCH S2 (0.7.75) adds, in the same sections and three of its own:
 *   1. the outside lines' new four - the bonds written off, the bank's fees,
 *      the mortgages' premiums and the bonds' issuing costs (F2, R5) - the
 *      last three outside only in a month struck before 0.7.102, which
 *      expenses them over each debt's life inside the profit (A16);
 *   4. THE EQUITY STATEMENT IN COLUMNS (R3, R6): its share capital starts
 *      at last month's paid-in and ends at this month's, closing on its own
 *      lines - the founders' shares, issued, bought back - so the register's
 *      money moves exactly as the month's books say; every row's columns
 *      add to its figure; the sheet's land is its square feet at its price;
 *   6. a save keeps the columns and the register's paid-in, R7 counts again
 *      two months on, and a FORMAT-32 SAVE is refused, below the floor, its
 *      file untouched and nothing derived (since 0.7.120; until then it
 *      loaded with its paid-in derived and said so, closed, and saved again
 *      in this build's format loaded back to the cent);
 *   8. THE DEBT SCHEDULE (R7): each kind's start, borrowed, repaid, written
 *      off and end close, and from close to close the running totals are
 *      the month's own loans, bonds, repayments and write-offs - and since
 *      0.7.102 (A16, F-S1-2) the sheet is read at the close, so nothing is
 *      lent after it and section 3 holds its debt, land and buildings to
 *      what the business owes and holds as the month closes;
 *   9. EVERY GATE (R4): each building's first failure is its build card's
 *      gate, a gate it has not is no gate, its cost is paid for in full.
 */
public class SectorStatementCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** A cent, in the model's thousands. */
    static final double CENT = .00001;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-118s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /** One identity's tally over a run: how many times it was checked, how many missed by more than a cent, and the worst miss. */
    static final class Tally {
        int checked, missed;
        double worst;
        String where = "";

        void near(double actual, double expected, String at) {
            checked++;
            double off = Math.abs(actual - expected);
            if (Double.isNaN(actual) != Double.isNaN(expected)) off = Double.POSITIVE_INFINITY;
            else if (Double.isNaN(actual)) off = 0;
            if (off > CENT) {
                missed++;
                if (off > worst || where.isEmpty()) where = at + String.format(" (%.5f against %.5f)", actual, expected);
            }
            if (off > worst) worst = off;
        }

        String words() {
            return String.format("%,d checked, %d off by more than a cent%s", checked, missed,
                    missed > 0 ? ", first worst at " + where : "");
        }
    }

    /** The tallies of one city's run, by identity. */
    static final Map<String, Tally> tallies = new LinkedHashMap<>();

    static Tally t(String name) { return tallies.computeIfAbsent(name, k -> new Tally()); }

    /** What one side of a SalesFoot may be off by (CCB1): a cent, or a part in a million million of the largest of its terms (PartnersCheck.tolerance's rule). */
    static double salesTolerance(SalesFoot.Side s) {
        return Math.max(CENT, 1e-12 * (Math.abs(s.traded()) + Math.abs(s.offTheMarket()) + Math.abs(s.books()) + Math.abs(s.afterTheStrike())));
    }

    /**
     * SalesFoot's law across months (CCB1), kept over months read one at a time, and what it counted: this file keeps one per city and LongPlaytest one per
     * window, and both read the counts the same way (the shape of PartnersCheck.Bridge). A month is read once. The law is asked of a sector in a month when
     * the month before was read too and had the sector: this month's lastMonthsLate against last month's afterTheStrike in this month's money (the unit it
     * was struck in over this month's: a reform scales every figure, Game.reformCurrency()), on each side, to salesTolerance().
     */
    static final class SalesBridge {
        /** Sector-months read; those the law was asked of; of those, ones with money in them (a side's afterTheStrike or lastMonthsLate over its tolerance); and those it failed in on either side. */
        int read, across, busy, failed;
        /** Of the sector-months it failed in: the sold side failed, the bought side failed. */
        int soldFailed, boughtFailed;
        /** ...and by sector, in the order they first failed. */
        final Map<String, Integer> failedBy = new LinkedHashMap<>();
        /** Sector-months whose sold side's trade record and books parted by more than the tolerance, the two as they stand; and those with sold trades over it and no sold books (a first trading month). */
        int apart, firstMonths;
        /** Sector-months whose sold side held goods sold off the market (Retail's resale to the households, SalesFoot.Side.offTheMarket). */
        int offMarket;
        /** The worst miss in any sector-month asked, either side, and its month (-1 none); the figures it was struck from; the month of the first failure (-1 none). */
        double worst;
        int worstMonth = -1, firstFailure = -1;
        String worstText;
        /** The first three failures: city month, sector, side, the two figures and the miss. */
        final List<String> failures = new ArrayList<>();
        /** The first first trading month: its sector, month, sold traded and sold beforeTheStrike; and, once the next month is read, its sold books, sold beforeTheStrike and the money's change across (last month's unit over this month's). */
        String egSector;
        int egMonth = -1;
        double egTraded, egBefore, egAfter;
        int egNextMonth = -1;
        double egNextBooks, egNextBefore, egRate = 1;
        private Map<String, SalesFoot> last = new HashMap<>();
        private int lastMonth = Integer.MIN_VALUE;
        private double lastUnit;

        /** The month's every sector (empty with no markets: the chain of months is broken) and the money's unit it was struck in. */
        void see(List<SalesFoot> now, double unit) {
            if (now.isEmpty()) { last = new HashMap<>(); lastMonth = Integer.MIN_VALUE; return; }
            int month = now.get(0).month();
            if (month == lastMonth) return;
            boolean next = lastMonth == month - 1 && lastUnit > 0 && unit > 0;
            double r = next ? lastUnit / unit : 1;
            Map<String, SalesFoot> here = new HashMap<>();
            for (SalesFoot f : now) {
                here.put(f.sector(), f);
                read++;
                SalesFoot.Side sold = f.sold();
                double soldTol = salesTolerance(sold);
                if (Math.abs(sold.traded() - sold.books()) > soldTol) apart++;
                if (sold.offTheMarket() > soldTol) offMarket++;
                if (sold.traded() > soldTol && sold.books() <= soldTol) {
                    firstMonths++;
                    if (egSector == null) { egSector = f.sector(); egMonth = month; egTraded = sold.traded(); egBefore = sold.beforeTheStrike(); egAfter = sold.afterTheStrike(); }
                }
                if (egSector != null && egNextMonth < 0 && month == egMonth + 1 && f.sector().equals(egSector)) {
                    egNextMonth = month; egNextBooks = sold.books(); egNextBefore = sold.beforeTheStrike(); egRate = r;
                }
                SalesFoot was = next ? last.get(f.sector()) : null;
                boolean money = false, soldOut = false, boughtOut = false;
                for (int side = 0; side < 2; side++) {
                    SalesFoot.Side s = side == 0 ? f.sold() : f.bought();
                    double tol = salesTolerance(s);
                    if (Math.abs(s.afterTheStrike()) > tol || Math.abs(s.lastMonthsLate()) > tol) money = true;
                    if (was == null) continue;
                    String name = side == 0 ? "sold" : "bought";
                    SalesFoot.Side before = side == 0 ? was.sold() : was.bought();
                    double miss = s.lastMonthsLate() - before.afterTheStrike() * r;
                    double off = Double.isNaN(miss) ? Double.POSITIVE_INFINITY : Math.abs(miss);
                    boolean missed = !(off <= tol), worse = off > worst || worstText == null;
                    String text = !(worse || missed && failures.size() < 3) ? null
                            : String.format("m%d %s %s: lastMonthsLate %,.5f against last month's afterTheStrike %,.5f times %.6g = %,.5f, off by %.3e (tolerance %.3e);"
                            + " this month traded %,.5f, afterTheStrike %,.5f, books %,.5f", month, f.sector(), name, s.lastMonthsLate(), before.afterTheStrike(), r,
                            before.afterTheStrike() * r, miss, tol, s.traded(), s.afterTheStrike(), s.books());
                    if (worse) { worst = off; worstMonth = month; worstText = text; }
                    if (missed) {
                        if (side == 0) soldOut = true; else boughtOut = true;
                        if (failures.size() < 3) failures.add(text);
                    }
                }
                if (was != null) {
                    across++;
                    if (money) busy++;
                    if (soldOut || boughtOut) { failed++; failedBy.merge(f.sector(), 1, Integer::sum); if (firstFailure < 0) firstFailure = month; }
                    if (soldOut) soldFailed++;
                    if (boughtOut) boughtFailed++;
                }
            }
            last = here;
            lastMonth = month;
            lastUnit = unit;
        }

        /** The counts as one line. */
        String counts() {
            return String.format("%,d sector-month(s) read, the law asked of %,d (%,d with money in them), failed in %,d (sold %,d, bought %,d%s); the record and the books parted on the sold side in %,d;"
                            + " a first trading month (sold trades, no sold books) in %,d; goods sold off the market in %,d; worst miss %.3e (month %d)",
                    read, across, busy, failed, soldFailed, boughtFailed, failedBy.isEmpty() ? "" : ", by sector " + failedBy, apart, firstMonths, offMarket, worst, worstMonth);
        }

        /** The first first trading month as a sentence, and what the next month's books held of it (none when it is not read). */
        String example() {
            if (egSector == null) return "no sector had a first trading month";
            String first = String.format("%s, month %d: sold %,.5f by the trade record, %,.5f of it booked before the statement's strike, no sold books", egSector, egMonth, egTraded, egBefore);
            if (egNextMonth < 0) return first + "; the next month is not read";
            return first + String.format("; month %d: sold books %,.5f, %,.5f of that booked before its strike", egNextMonth, egNextBooks, egNextBefore);
        }
    }

    /** SalesBridge per city, fed by audit() every month it audits. */
    static final Map<Game, SalesBridge> salesBridges = new IdentityHashMap<>();

    /** The sector-months the law across months has to have been asked of, in a city, with money in them (the plain founding's 120 months reach far more), or the section has proved nothing. */
    static final int SALES_MONTHS_ASKED = 100;

    /** What the cities caused: sector-months with each condition. */
    static int statements, outsideMonths, splitCounted, splitMissing, owedMissing, dueSoonMonths, residualShown, bankMonths,
            bondsRepaidMonths, bondsRepaidOver, equityStatements;

    /** ...and S2's (0.7.75): sector-months with each of the new lines, and with each flow of the debt schedule. */
    static int upfrontMonths, bondCostMonths, foundedMonths, issuedMonths, boughtBackMonths, derivedMonths,
            stockMonths, landMonths, buildingsMonths, abroadMonths, schedules, scheduleBorrowed, scheduleRepaid,
            scheduleWrittenOff, lentAfterSheet;

    /** ...and 0.7.102's (A16): sector-months that expensed some of what their borrowing cost them up front. */
    static int expensedMonths;

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("sectorstatementcheck");

        Game player = playersCity(root);
        Game plain = plainCity(root);
        Game young = youngCity(root);
        everyMonth();
        savedAndLoaded(root, player);
        theWorkSoldAbroadSaved(root);
        anOlderSave(player);
        theFormats(player);
        theSchedule();
        everyGate(player, plain, young);
        theSalesAgainstTheRecord(player, plain, young);

        BooksAudit.run(args);
        fails += BooksAudit.fails;
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ------------------------------------------------------- the two cities */

    /** The test player's city (LongPlaytest.main()'s founding and its rhythm), audited every month: thirty years. */
    static Game playersCity(Path root) {
        out.println("--- the cities: the test player's, 360 months, and a plain founding, 120 ---");
        Path dir = root.resolve("player");
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")), LongPlaytest.founding());
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        try {
            quietly(() -> {
                g.run();
                g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
                g.setRolloverMode(LongPlaytest.ROLLOVER);
                g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
                LongPlaytest.villageBuild(g, "House", 40);
                LongPlaytest.villageBuild(g, "Convenience Store", 3);
                LongPlaytest.villageBuild(g, "Mixed Farm", 2);
                months(g, 3);
                LongPlaytest.villageBuild(g, "House", 20);
                months(g, 4);
                LongPlaytest.villageBuild(g, "Convenience Store", 2);
                LongPlaytest.villageBuild(g, "Construction Depot", 1);
                months(g, 5);
                LongPlaytest.advise(g);
                months(g, 6);
                int stop = 0;
                while (g.getMonth() < 360) {
                    stop++;
                    int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                    months(g, Math.min(skip, 360 - g.getMonth()));
                    if (g.getMonth() >= 360) break;
                    for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                        if (LongPlaytest.advise(g) == null) break;
                        months(g, 1);
                    }
                    months(g, 2);
                }
            });
        } finally {
            LongPlaytest.out = was;
        }
        out.printf("    (the test player's city: %d months, %,d people)%n", g.getMonth(),
                g.getPopulationManager().getPopulation());
        return g;
    }

    /** SectorBooksCheck's city: a plain founding, played on, audited every month. */
    static Game plainCity(Path root) {
        bondsSoonBefore.clear();
        Path dir = root.resolve("plain");
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        quietly(() -> {
            g.newGame();
            for (int i = 0; i < 120; i++) {
                g.toggleNextMonth();
                audit(g);
            }
        });
        out.printf("    (the plain founding: %d months, %,d people)%n", g.getMonth(), g.getPopulationManager().getPopulation());
        return g;
    }

    /**
     * A plain founding three years old, for section 9's F11: its labour is slack (about four in ten of its workers have no job), so a building
     * that would lose money still passes its staffing gate and stops first at the land. WN3: the two cities above, on the world's band, are at
     * full employment by the time they are read (the plain one at 0% unemployed in month 121, with 77 posts in the lowest band against 42 on the
     * literals), so every building with posts failed its staffing first and none that loses money reached the land gate; a young city is slack.
     */
    static Game youngCity(Path root) {
        Path dir = root.resolve("young");
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        quietly(() -> {
            g.newGame();
            for (int i = 0; i < 36; i++) g.toggleNextMonth();
        });
        out.printf("    (the young founding: %d months, %,d people, %.0f%% of its workers without a job)%n", g.getMonth(),
                g.getPopulationManager().getPopulation(), 100 * g.getPopulationManager().getUnemploymentRate());
        return g;
    }

    /** Months played one at a time, each audited. */
    static void months(Game g, int n) {
        for (int i = 0; i < n; i++) {
            LongPlaytest.run(g, 1);
            audit(g);
        }
    }

    /* --------------------------------------------------------- one month */

    /** Last month's bonds falling due within a year, by sector: what this month's bond repayments must be inside. */
    static final Map<String, Double> bondsSoonBefore = new LinkedHashMap<>();

    /** Every sector's four statements and the bank's two, held to the model. */
    static void audit(Game g) {
        // ...and the sectors' goods against the trade record, kept over the months audited (CCB1): see theSalesAgainstTheRecord().
        salesBridges.computeIfAbsent(g, k -> new SalesBridge()).see(SalesFoot.of(g), g.getDenomination().getUnit());
        SectorBooks books = g.getSectorBooks();
        for (Sector s : g.getSectors().all()) {
            SectorBooks.SectorMonth now = books.get(s), then = books.previous(s);
            if (now.isEmpty()) continue;
            statements++;
            String at = s.key() + " m" + now.month();
            SectorBooks.Debt debt = books.debt(s.key()), debtThen = books.debtBefore(s.key());

            /* ----- 1. the income statement ----- */
            SectorStatements.Table inc = SectorStatements.income(s.statementFormat(), now, then, debt);
            t("1 profit before tax is preTaxIncome").near(inc.now(SectorStatements.PRE_TAX), now.preTaxIncome(), at);
            t("1 profit for the month is netIncome").near(inc.now(SectorStatements.PROFIT), now.netIncome(), at);
            t("1 revenue after sales tax").near(inc.now(SectorStatements.NET_REVENUE), now.revenue() - now.salesTaxPaid(), at);
            if (inc.row(SectorStatements.GROSS) != null) {
                t("1 gross").near(inc.now(SectorStatements.GROSS), now.revenue() - now.salesTaxPaid() - now.inputs(), at);
            }
            t("1 operating is the model's operating income less property and sales tax").near(
                    inc.now(SectorStatements.OPERATING), now.operatingIncome() - now.propertyTax() - now.salesTaxPaid(), at);
            t("1 the interest abroad is a line of the profit, below the operating line (HD1)").near(
                    inc.now(SectorStatements.FOREIGN_INCOME), now.foreignInterest(), at);
            if (!then.isEmpty()) {
                t("1 last month's profit before tax is last month's preTaxIncome").near(
                        inc.then(SectorStatements.PRE_TAX), then.preTaxIncome(), at);
                t("1 last month's profit is last month's netIncome").near(inc.then(SectorStatements.PROFIT), then.netIncome(), at);
            }
            /*
             * ...AND WHAT ITS BORROWING COST IT UP FRONT IS A COST SINCE 0.7.102 (Jerus's A16). Before: the
             * outside lines took the loans' fees, the premiums and the bonds' issuing costs off the result
             * every month (F2, R5). Since, a month struck in this build carries them as an asset and expenses
             * them over each debt's life inside the profit, so they are outside nothing; an older save's month as before.
             */
            double upfront = now.loanFees() + now.premiums() + now.bondCosts();
            // ...the interest abroad is not among them since HD1 (2026-10-29): it is inside the profit, a line above it (kept abroad since HD2).
            double outside = now.fromTheCity() + now.arrearsPaid() + now.depositInterest() + now.bondCoupons()
                    + now.forgiven() + now.writtenOff() - now.stolen()
                    // ...and since 0.7.75 the bonds written off, and what its borrowing cost up front (F2, R5) -
                    // until 0.7.102, which expenses it (A16).
                    + now.bondsWrittenOff() - (now.borrowingCostsDeferred() ? 0 : upfront);
            t("1 the total result is the profit and the outside lines").near(SectorStatements.result(inc),
                    now.netIncome() + outside, at);
            t("1 a month struck in this build carries what its borrowing cost it, not outside the result (0.7.102)").near(
                    now.borrowingCostsDeferred() ? 0 : 1, 0, at);
            t("1 the borrowing costs line is the month's charges, before the tax").near(
                    inc.row(SectorStatements.BORROWING_COSTS) == null ? 0 : -inc.now(SectorStatements.BORROWING_COSTS),
                    now.borrowingCosts(), at);
            if (!then.isEmpty() && then.borrowingCostsDeferred()) {
                t("1 what is still to expense is last month's, and the month's fees, premiums and issuing costs, less the"
                        + " month's charges").near(now.borrowingCostsToExpense(),
                        then.borrowingCostsToExpense() + upfront - now.borrowingCosts(), at);
            }
            if (now.borrowingCosts() > CENT) expensedMonths++;
            if (inc.row(SectorStatements.RESULT) != null) outsideMonths++;
            if (now.loanFees() + now.premiums() > CENT) upfrontMonths++;
            // R5: a bond's issuing costs are the face it sold less what it handed it - something, when it sold any.
            t("1 R5: its bonds' issuing costs are never under nothing, and something whenever it sold a bond").near(
                    now.bondCosts() >= -CENT && (now.bondsIssued() <= CENT || now.bondCosts() > 0) ? 0 : 1, 0, at);
            if (now.bondCosts() > CENT) bondCostMonths++;
            if (debt != null && debt.interest() != null) {
                splitCounted++;
                double parts = 0;
                for (SectorStatements.Row r : inc.note(SectorStatements.FINANCE_NOTE)) parts += r.now();
                t("1 the finance costs' note (R1) adds to the line").near(parts, inc.now(SectorStatements.INTEREST), at);
            } else {
                splitMissing++;
            }
            if (debt == null || debt.owed() == null) owedMissing++;

            /* ----- 2. the cash flow ----- */
            SectorStatements.Table cash = SectorStatements.cashFlow(now, then);
            double sections = cash.now(SectorStatements.FROM_OPERATING) + cash.now(SectorStatements.FROM_INVESTING)
                    + cash.now(SectorStatements.FROM_FINANCING);
            t("2 the three sections are the net change").near(sections, cash.now(SectorStatements.NET_CHANGE), at);
            t("2 the interest abroad is in the profit and no cash: the operating section takes it out again (HD2)").near(
                    cash.now(SectorStatements.CASH_KEPT_ABROAD), -now.foreignInterest(), at);
            t("2 ...and with the cash at the start and unexplained() are the cash at the end, the cash").near(
                    sections + now.openingCash() + now.unexplained(), now.cash(), at);
            t("2 the statement's cash at the end is the cash").near(cash.now(SectorStatements.CASH_END), now.cash(), at);
            t("2 NOT ACCOUNTED FOR is unexplained()").near(cash.now(SectorStatements.UNEXPLAINED), now.unexplained(), at);
            if (!then.isEmpty()) {
                t("2 last month's cash at the end is last month's cash").near(cash.then(SectorStatements.CASH_END), then.cash(), at);
            }
            if (cash.row(SectorStatements.UNEXPLAINED).shown()) residualShown++;

            /* ----- 3. the classified sheet ----- */
            SectorStatements.Table sheet = SectorStatements.sheet(now, then, debt, debtThen);
            t("3 current and long-lived are the total assets").near(
                    sheet.now(SectorStatements.CURRENT) + sheet.now(SectorStatements.LONG),
                    sheet.now(SectorStatements.TOTAL_ASSETS), at);
            t("3 total assets are the model's").near(sheet.now(SectorStatements.TOTAL_ASSETS), now.totalAssets(), at);
            t("3 total liabilities are the model's").near(sheet.now(SectorStatements.TOTAL_LIABILITIES),
                    now.totalLiabilities(), at);
            if (debt != null && debt.owed() != null) {
                t("3 due within a year and due later are the liabilities").near(
                        sheet.now(SectorStatements.SOON) + sheet.now(SectorStatements.LATER),
                        sheet.now(SectorStatements.TOTAL_LIABILITIES), at);
                t("3 R2's kinds are the debt line").near(debt.owedTotal(), now.bondsPayable(), at);
                boolean ordered = true;
                for (int k = 0; k < SectorBooks.Debt.KINDS.length; k++) {
                    ordered &= debt.withinYear()[k] <= debt.withinFive()[k] + CENT
                            && debt.withinFive()[k] <= Math.max(0, debt.owed()[k]) + CENT && debt.withinYear()[k] >= -CENT;
                }
                t("3 R2: nothing falls due within a year that does not within five, nor more than is owed").near(
                        ordered ? 0 : 1, 0, at);
                if (debt.withinYearTotal() > CENT) dueSoonMonths++;
                // ...and the bonds this month's settle repaid were inside last month's year.
                Double soonBefore = bondsSoonBefore.get(s.key());
                if (soonBefore != null && now.bondsRepaid() > CENT) {
                    bondsRepaidMonths++;
                    if (now.bondsRepaid() > soonBefore + CENT) bondsRepaidOver++;
                }
                bondsSoonBefore.put(s.key(), debt.withinYear()[1]);
            } else {
                bondsSoonBefore.remove(s.key());
            }
            t("3 equity is the model's").near(sheet.now(SectorStatements.TOTAL_EQUITY), now.equity(), at);
            // ...AT THE MONTH'S CLOSE (0.7.102, Jerus's A16; F-S1-2): the debt as it stands, and the land and
            // buildings the month's loans paid for - read where the audit runs, straight after the close.
            EconomyManager em = g.getEconomyManager();
            t("3 the sheet's debt is what it owes at the month's close").near(now.bondsPayable(),
                    em.getBusinessDebtManager().getPrincipal(s.key()), at);
            t("3 ...its buildings and land what it holds at the close").near(now.buildings() + now.land(),
                    g.getBuildingManager().getBuildingsValueBySector(s.key()) + em.landValueOf(s)
                            - (s == g.getSectors().realEstate() ? em.homesHeldElsewhereValue() : 0), at);   // HO1: less the homes it sold
            t("3 liabilities and equity are the total assets").near(sheet.now(SectorStatements.TOTAL_CLAIMS),
                    sheet.now(SectorStatements.TOTAL_ASSETS), at);
            if (!then.isEmpty()) {
                t("3 last month's column is last month's sheet: its assets").near(
                        sheet.then(SectorStatements.TOTAL_ASSETS), then.totalAssets(), at);
                t("3 ...its liabilities").near(sheet.then(SectorStatements.TOTAL_LIABILITIES), then.totalLiabilities(), at);
                t("3 ...and its claims").near(sheet.then(SectorStatements.TOTAL_CLAIMS), then.totalAssets(), at);
            }

            /* ----- 4. the equity statement ----- */
            SectorStatements.Table eq = SectorStatements.equity(now, then);
            if (eq != null) {
                equityStatements++;
                t("4 the equity statement starts at last month's equity").near(eq.now(SectorStatements.EQ_START), then.equity(), at);
                t("4 ...and ends at this month's").near(eq.now(SectorStatements.EQ_END), now.equity(), at);
                t("4 its owners' lines are equityRaised less dividendsPaid less sharesBoughtBack").near(
                        eq.now(SectorStatements.EQ_ISSUED) + eq.now(SectorStatements.EQ_PAID) + eq.now(SectorStatements.EQ_BOUGHT),
                        now.equityRaised() - now.dividendsPaid() - now.sharesBoughtBack(), at);
                t("4 its profit and outside lines are the income statement's").near(
                        eq.now(SectorStatements.EQ_PROFIT) + eq.now(SectorStatements.EQ_OUTSIDE), SectorStatements.result(inc), at);
                // ...in columns (0.7.75, R3): share capital from last month's paid-in to this month's, on its own lines.
                SectorStatements.Row start = eq.row(SectorStatements.EQ_START), end = eq.row(SectorStatements.EQ_END);
                t("4 R3: share capital starts at last month's paid-in").near(start.part(SectorStatements.CAPITAL), then.paidIn(), at);
                t("4 R3: ...ends at this month's").near(end.part(SectorStatements.CAPITAL), now.paidIn(), at);
                t("4 R3: ...and closes on the founders' shares, the shares issued and those bought back: NOT ACCOUNTED FOR"
                        + " nothing").near(eq.now(SectorStatements.EQ_CAPITAL_REST), 0, at);
                t("4 R3: what it kept ends at its equity less its share capital").near(end.part(SectorStatements.KEPT),
                        now.equity() - now.paidIn(), at);
                double worstRow = 0;
                for (SectorStatements.Row r : eq.rows()) {
                    if (r.parts() == null) continue;
                    worstRow = Math.max(worstRow, Math.abs(r.part(0) + r.part(1) - r.now()));
                }
                t("4 R3: every row's two columns add to its figure").near(worstRow, 0, at);
                if (now.founded() > CENT) foundedMonths++;
                if (now.equityRaised() > CENT) issuedMonths++;
                if (now.sharesBoughtBack() > CENT) boughtBackMonths++;
                if (now.paidInDerived()) derivedMonths++;
                // ...and R6: what the prices did, each part where it was read.
                if (Math.abs(eq.now(SectorStatements.EQ_STOCK)) > CENT) stockMonths++;
                if (Math.abs(eq.now(SectorStatements.EQ_LAND)) > CENT) landMonths++;
                if (Math.abs(eq.now(SectorStatements.EQ_BUILDINGS)) > CENT) buildingsMonths++;
                if (Math.abs(eq.now(SectorStatements.EQ_ABROAD)) > CENT) abroadMonths++;
            }
            // The register's paid-in as the books took it (R3), and the sheet's prices (R6).
            int c = Equity.indexOf(s.key());
            Equity register = g.getEquity();
            t("4 R3: the books' share capital is the register's: its founders' book and what it raised, less what its"
                    + " buybacks paid").near(now.paidIn(), register.getFoundersBook(c) + register.getLifetimeRaisedHome(c)
                    + register.getLifetimeRaisedAbroad(c) - register.getBoughtBackPaid(c), at);
            t("4 R6: the sheet's land is its square feet at its price a square foot").near(now.land(),
                    now.landSqFt() * now.landPrice(), at);
            t("4 R6: its buildings carry at least the materials in them at the sheet's price").near(
                    now.buildings() + CENT >= now.buildingMaterials() * now.materialsPrice() ? 0 : 1, 0, at);
            scheduleOf(s.key(), books, now, at);
        }

        /* ----- 5. the bank ----- */
        Bank bank = g.getBank();
        if (bank != null && bank.isMonthKnown()) {
            bankMonths++;
            String at = "bank m" + g.getMonth();
            SectorStatements.Table bi = SectorStatements.bankIncome(bank);
            t("5 net interest income is NET_INTEREST").near(bi.now(SectorStatements.B_NII), bank.thisMonth(Bank.Line.NET_INTEREST), at);
            t("5 total operating income is REVENUE").near(bi.now(SectorStatements.B_TOI), bank.thisMonth(Bank.Line.REVENUE), at);
            t("5 profit before tax is PRE_TAX").near(bi.now(SectorStatements.B_PRE_TAX), bank.thisMonth(Bank.Line.PRE_TAX), at);
            t("5 profit is NET").near(bi.now(SectorStatements.B_PROFIT), bank.thisMonth(Bank.Line.NET), at);
            t("5 kept in the bank is RETAINED").near(bi.now(SectorStatements.B_KEPT), bank.thisMonth(Bank.Line.RETAINED), at);
            t("5 interest income is INTEREST").near(bi.now(SectorStatements.B_INTEREST), bank.thisMonth(Bank.Line.INTEREST), at);
            t("5 ...every dollar of it by who paid it").near(bi.now(SectorStatements.B_OTHER_INTEREST), 0, at);
            t("5 its fees are FEES").near(bi.now(SectorStatements.B_FEES), bank.thisMonth(Bank.Line.FEES), at);
            if (bank.knowsLastMonth()) {
                t("5 last month's profit is last month's NET").near(bi.then(SectorStatements.B_PROFIT), bank.lastMonth(Bank.Line.NET), at);
                t("5 last month's net interest income is last month's NET_INTEREST").near(
                        bi.then(SectorStatements.B_NII), bank.lastMonth(Bank.Line.NET_INTEREST), at);
            }
            SectorStatements.Table bs = SectorStatements.bankSheet(bank);
            t("5 its sheet's total assets are ASSETS").near(bs.now(SectorStatements.BS_ASSETS), bank.sheet(Bank.Sheet.ASSETS), at);
            t("5 ...every asset on a line").near(bs.now(SectorStatements.BS_ASSETS_REST), 0, at);
            t("5 ...its liabilities LIABILITIES, every one on a line").near(
                    bs.now(SectorStatements.BS_LIABILITIES), bank.sheet(Bank.Sheet.LIABILITIES), at);
            t("5 ...its equity EQUITY").near(bs.now(SectorStatements.BS_EQUITY), bank.sheet(Bank.Sheet.EQUITY), at);
            if (bs.row(SectorStatements.BS_EQUITY_REST) != null) {
                t("5 ...its equity's parts are its equity").near(bs.now(SectorStatements.BS_EQUITY_REST), 0, at);
            }
            t("5 ...and its claims its assets").near(bs.now(SectorStatements.BS_CLAIMS), bs.now(SectorStatements.BS_ASSETS), at);
            if (bank.knowsYearAgo()) {
                t("5 a year ago's column is the sheet a year ago").near(
                        bs.then(SectorStatements.BS_ASSETS), bank.yearAgo(Bank.Sheet.ASSETS), at);
            }
        }
    }

    /* ---------------------------------------------------------------- 8, a month */

    /**
     * The debt schedule (R7), this month: each kind closes from last month's
     * sheet to this month's; and from close to close the running totals are
     * the month's own figures - the loans' principal written (what it was
     * handed and the fees and premiums kept out of it) and the bonds' face,
     * the principal repaid and the bonds redeemed, the loans and the bonds
     * written off.
     */
    static void scheduleOf(String key, SectorBooks books, SectorBooks.SectorMonth now, String at) {
        SectorBooks.Debt d = books.debt(key), b = books.debtBefore(key);
        SectorStatements.Schedule s = SectorStatements.schedule(d, b);
        if (s == null) return;
        schedules++;
        double rest = 0;
        for (double x : s.rest()) rest = Math.max(rest, Math.abs(x));
        t("8 R7: each kind's start, borrowed, repaid, written off and end close: NOT ACCOUNTED FOR nothing").near(rest, 0, at);
        double[] close = new double[3];
        for (int f = 0; f < 3; f++) {
            for (int k = 0; k < SectorBooks.Debt.KINDS.length; k++) close[f] += d.movedAtClose()[f][k] - b.movedAtClose()[f][k];
        }
        t("8 R7: from close to close, what it borrowed is the month's loans' principal and its bonds' face").near(close[0],
                now.borrowed() + now.loanFees() + now.premiums() + now.bondsIssued() + now.bondCosts(), at);
        t("8 R7: ...what it repaid, the principal that fell due and the bonds redeemed").near(close[1],
                now.repaid() + now.bondsRepaid(), at);
        t("8 R7: ...and what was written off, its loans' and its bonds'").near(close[2],
                now.writtenOff() + now.bondsWrittenOff(), at);
        if (SectorStatements.Schedule.total(s.borrowed()) > CENT) scheduleBorrowed++;
        if (SectorStatements.Schedule.total(s.repaid()) > CENT) scheduleRepaid++;
        if (SectorStatements.Schedule.total(s.writtenOff()) > CENT) scheduleWrittenOff++;
        if (SectorStatements.Schedule.total(s.after()) > CENT) lentAfterSheet++;
    }

    /* ---------------------------------------------------------------- 1-5 */

    static void everyMonth() {
        out.printf("    (%,d sector statements and %,d of the bank's; %,d sector-months with outside lines, %,d with debt"
                        + " due within a year, %,d with NOT ACCOUNTED FOR shown)%n", statements, bankMonths, outsideMonths,
                dueSoonMonths, residualShown);
        for (Map.Entry<String, Tally> e : tallies.entrySet()) {
            if (e.getKey().startsWith("8")) continue;   // section 8's own
            assertTrue(e.getKey().substring(2) + ": " + e.getValue().words(), e.getValue().missed == 0);
        }
        assertTrue("fixture: the cities had months with the outside lines, debt falling due within a year, and the bank's",
                outsideMonths > 0 && dueSoonMonths > 0 && bankMonths > 0);
        assertTrue(String.format("R1 and R2 are counted in every sector-month a city plays: R1 in %,d, not in %,d;"
                + " R2 not in %,d", splitCounted, splitMissing, owedMissing), splitCounted > 0 && splitMissing == 0
                && owedMissing == 0);
        assertTrue(String.format("the bonds a settle repaid were inside last month's year (R2): %d sector-months repaid"
                + " bonds, %d more than that", bondsRepaidMonths, bondsRepaidOver), bondsRepaidOver == 0);
        assertTrue("every month with last month's sheet drew an equity statement (" + equityStatements + ")",
                equityStatements > 0);
        out.printf("    (S2: %,d sector-months with fees or premiums kept out of a loan, %,d with bonds' issuing costs; founders'"
                        + " shares in %,d, shares issued in %,d, bought back in %,d; R6's stock in %,d, land in %,d, buildings in"
                        + " %,d, abroad in %,d)%n", upfrontMonths, bondCostMonths, foundedMonths, issuedMonths, boughtBackMonths,
                stockMonths, landMonths, buildingsMonths, abroadMonths);
        assertTrue("fixture: the cities had months with fees kept out of a loan, bonds' issuing costs, founders' shares,"
                + " shares issued and bought back", upfrontMonths > 0 && bondCostMonths > 0 && foundedMonths > 0
                && issuedMonths > 0 && boughtBackMonths > 0);
        assertTrue("fixture: the businesses expensed what their borrowing cost them up front in " + expensedMonths
                + " sector-months (0.7.102)", expensedMonths > 0);
        assertTrue("fixture: ...and R6's parts: the stock, the land, the buildings and what is held abroad each moved in some"
                + " month", stockMonths > 0 && landMonths > 0 && buildingsMonths > 0 && abroadMonths > 0);
        assertTrue("a city founded in this build derives no paid-in: " + derivedMonths + " derived sector-months", derivedMonths == 0);
    }

    /* ---------------------------------------------------------------- 6 */

    /** Every row of a table, this month and last, as text to the cent: what a save must keep. */
    static Map<String, double[]> rows(SectorStatements.Table t) {
        Map<String, double[]> m = new LinkedHashMap<>();
        if (t == null) return m;
        for (SectorStatements.Row r : t.rows()) {
            if (r.kind() == SectorStatements.Kind.HEAD) continue;
            m.put(r.id(), r.parts() == null ? new double[] { r.now(), r.then() }
                    : new double[] { r.now(), r.then(), r.part(0), r.part(1) });
        }
        return m;
    }

    /** The rows two tables share, compared to the cent; @return the worst miss, infinite for a figure one knows and the other does not. */
    static double compare(Map<String, double[]> a, Map<String, double[]> b, Set<String> skip) {
        double worst = 0;
        for (Map.Entry<String, double[]> e : a.entrySet()) {
            if (skip.contains(e.getKey())) continue;
            double[] x = e.getValue(), y = b.get(e.getKey());
            if (y == null) { worst = Double.POSITIVE_INFINITY; worstRow = e.getKey() + " missing"; continue; }
            if (x.length != y.length) { worst = Double.POSITIVE_INFINITY; worstRow = e.getKey() + " columns"; continue; }
            for (int i = 0; i < x.length; i++) {
                if (Double.isNaN(x[i]) && Double.isNaN(y[i])) continue;
                double off = Double.isNaN(x[i]) != Double.isNaN(y[i]) ? Double.POSITIVE_INFINITY : Math.abs(x[i] - y[i]);
                if (off > CENT && off > worst) worstRow = String.format("%s %s: %.5f, %.5f", e.getKey(), i == 0 ? "now" : "then " + i, x[i], y[i]);
                worst = Math.max(worst, off);
            }
        }
        return worst;
    }

    /** The row the last comparison missed worst on, for the message. */
    static String worstRow = "";

    /** Two of R1 and R2's records the same to the cent, field by field: both null, or every array alike. */
    static boolean sameDebt(SectorBooks.Debt x, SectorBooks.Debt y) {
        if (x == null || y == null) return x == y;
        return near(x.interest(), y.interest()) && near(x.owed(), y.owed()) && near(x.withinYear(), y.withinYear())
                && near(x.withinFive(), y.withinFive()) && near(x.rate(), y.rate()) && near(x.runsTo(), y.runsTo())
                && near(x.moved(), y.moved()) && near(x.movedAtClose(), y.movedAtClose());
    }

    static boolean near(double[][] x, double[][] y) {
        if (x == null || y == null) return x == y;
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!near(x[i], y[i])) return false;
        return true;
    }

    static boolean near(double[] x, double[] y) {
        if (x == null || y == null) return x == y;
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!(Math.abs(x[i] - y[i]) <= CENT)) return false;
        return true;
    }

    /** The months the calm town is given to sell its builders' spare points abroad (ForeignCrewsCheck 5 gives it 24 to run its queue down, and 24 more). */
    static final int SOLD_MONTHS = 48;
    /** The scratch slots the builders' sale is saved in: the month it is pending, and the month it is struck. */
    static final int SOLD_SLOT = 10, STRUCK_SLOT = 0;

    /**
     * REV-FC2b: the builders' spare points sold abroad (FC2) are an export with no good behind it, named on the opened
     * revenue line (Sector.Ledger.servicesSold, struck into Statement.servicesSold). The month's ledger holds the sale at
     * every save, and until the review neither the ledger's names nor the statement's were saved, so a load struck the
     * receipts into revenue with no line naming them and "revenue by good" missed by the sale. ConstructionTrapCheck's calm
     * town, its queue let run down under a month of the sites (ForeignCrewsCheck 5's way), sells the points no site took:
     * it is saved in that month and loaded through the game's own load, the twins play the month that strikes it, and the
     * struck statement is saved and loaded again.
     */
    static void theWorkSoldAbroadSaved(Path root) {
        out.println("\n--- 6a. the builders' work sold abroad survives a save: pending in the month, and struck the month after (FC2, REV-FC2b) ---");
        ConstructionTrapCheck.out = out;
        ConstructionTrapCheck.quiet = quiet;
        DeathCareFirstCheck.out = out;
        DeathCareFirstCheck.quiet = quiet;
        Game g = ConstructionTrapCheck.calm(root, "sectorstatement-worksold");
        Construction c = g.getSectors().construction();
        boolean sold = false;
        for (int k = 0; k < SOLD_MONTHS && !sold; k++) {
            quietly(() -> g.simulateMonths(1));
            sold = c.getExportPointsThisMonth() > 0;
        }
        Map<String, Double> pending = new LinkedHashMap<>(c.pending().servicesSold);
        double work = pending.getOrDefault(Construction.WORK_SOLD_ABROAD, 0.0);
        assertTrue(String.format("fixture: a month sold the builders' spare points abroad (%,.1f points for %,.6f), and the month's ledger names the sale, pending (%,.6f)",
                c.getExportPointsThisMonth(), c.getExportReceiptsThisMonth(), work),
                sold && work > 0 && Math.abs(work - c.getExportReceiptsThisMonth()) <= CENT);
        if (!sold) return;
        boolean[] saved = {false};
        quietly(() -> { g.awaitSaves(); saved[0] = g.saveGame(SOLD_SLOT).whole(); });
        assertTrue("fixture: the pending builders' sale saves as a whole native bundle", saved[0]);
        Game back = new Game(g.getGameFiles());
        quietly(() -> back.loadGameSave(SOLD_SLOT));
        Construction cb = back.getSectors().construction();
        assertTrue("fixture: the town loads through the game's own load", back.getLoadFailure() == null);
        assertTrue(String.format("after a load the month's ledger names the same work sold abroad (%,.6f), and holds the same exports, to the cent",
                        cb.pending().servicesSold.getOrDefault(Construction.WORK_SOLD_ABROAD, 0.0)),
                sameParts(pending, cb.pending().servicesSold) && Math.abs(cb.pending().exports - c.pending().exports) <= CENT);
        quietly(() -> g.simulateMonths(1));
        quietly(() -> back.simulateMonths(1));
        Sector.Statement st = cb.statement();
        double goods = 0, services = 0;
        for (Sector.Split x : st.sold.values()) goods += x.total();
        for (double v : cb.servicesSoldParts().values()) services += v;
        out.printf("  struck the month after: the saved town names %,.6f of work sold abroad, the loaded one %,.6f; the loaded one's revenue %,.6f, its goods %,.6f, other %,.6f%n",
                c.servicesSoldParts().getOrDefault(Construction.WORK_SOLD_ABROAD, 0.0),
                cb.servicesSoldParts().getOrDefault(Construction.WORK_SOLD_ABROAD, 0.0), st.revenue, goods, st.otherRevenue);
        assertTrue("the month after, the loaded town's statement names the work sold abroad as the saved one's does, to the cent",
                cb.servicesSoldParts().getOrDefault(Construction.WORK_SOLD_ABROAD, 0.0) > 0
                        && sameParts(c.servicesSoldParts(), cb.servicesSoldParts()));
        assertTrue("...so its revenue is its goods, its other revenue and the work sold abroad, to the cent (\"revenue by good\")",
                Math.abs(goods + st.otherRevenue + services - st.revenue) <= CENT);
        assertTrue(String.format("...and the loaded town's revenue is the saved town's, to the bit (%,.6f, %,.6f; REV-FC2c)", st.revenue, c.statement().revenue),
                Double.compare(st.revenue, c.statement().revenue) == 0);
        // Both twins autosave to 0; finish those jobs before the explicit struck checkpoint owns it.
        quietly(() -> { g.awaitSaves(); back.awaitSaves(); saved[0] = back.saveGame(STRUCK_SLOT).whole(); });
        assertTrue("fixture: the struck builders' sale saves as a whole native bundle", saved[0]);
        Game again = new Game(back.getGameFiles());
        quietly(() -> again.loadGameSave(STRUCK_SLOT));
        assertTrue("...and the struck statement's names are saved too: loaded again, it names the same work sold abroad",
                again.getLoadFailure() == null && sameParts(cb.servicesSoldParts(), again.getSectors().construction().servicesSoldParts()));
    }

    /** Two named maps the same to the cent, name by name. */
    static boolean sameParts(Map<String, Double> x, Map<String, Double> y) {
        if (!x.keySet().equals(y.keySet())) return false;
        for (Map.Entry<String, Double> e : x.entrySet()) if (!(Math.abs(e.getValue() - y.get(e.getKey())) <= CENT)) return false;
        return true;
    }

    static void savedAndLoaded(Path root, Game g) {
        out.println("\n--- 6. a save and a load keep every comparative ---");
        quietly(() -> g.saveGame(10));
        Game back = new Game(g.getGameFiles());
        /*
         * THROUGH THE GAME'S OWN LOAD (FW2, 2026-10-24): loadGameSave(), the
         * world rebuilt and then the save read, as Continue and the load menu
         * do. Until FW2 this read the save alone (loadGame()) into a game that
         * was never built: no building stood in it, its bank had no branch
         * and so gathered only what was parked from abroad, and part of
         * F-S1-1's split was that. A load the player cannot make proves
         * nothing about the one they can.
         */
        quietly(() -> back.loadGameSave(10));
        assertTrue("fixture: the loaded city stands on its buildings, its bank's branches with them ("
                + back.getBankBranchesStanding() + " of " + g.getBankBranchesStanding() + ")",
                back.getLoadFailure() == null && back.getBankBranchesStanding() == g.getBankBranchesStanding()
                        && back.getBuildingManager().getStackCount() == g.getBuildingManager().getStackCount());
        SectorBooks a = g.getSectorBooks(), b = back.getSectorBooks();
        double worstIncome = 0, worstCash = 0, worstSheet = 0, worstEquity = 0;
        boolean debtKept = true, sharesKept = true, split = false;
        int compared = 0, listed = 0;
        for (Sector s : g.getSectors().all()) {
            Sector t = back.getSectors().byKey(s.key());
            SectorBooks.SectorMonth n1 = a.get(s), p1 = a.previous(s), n2 = b.get(t), p2 = b.previous(t);
            if (n1.isEmpty()) continue;
            compared++;
            worstIncome = Math.max(worstIncome, compare(rows(SectorStatements.income(s.statementFormat(), n1, p1, a.debt(s.key()))),
                    rows(SectorStatements.income(t.statementFormat(), n2, p2, b.debt(t.key()))), Set.of()));
            worstCash = Math.max(worstCash, compare(rows(SectorStatements.cashFlow(n1, p1)),
                    rows(SectorStatements.cashFlow(n2, p2)), Set.of()));
            worstEquity = Math.max(worstEquity, compare(rows(SectorStatements.equity(n1, p1)),
                    rows(SectorStatements.equity(n2, p2)), Set.of()));
            SectorStatements.Table loaded = SectorStatements.sheet(n2, p2, b.debt(t.key()), b.debtBefore(t.key()));
            worstSheet = Math.max(worstSheet, compare(rows(SectorStatements.sheet(n1, p1, a.debt(s.key()), a.debtBefore(s.key()))),
                    rows(loaded), Set.of()));
            debtKept &= sameDebt(a.debt(s.key()), b.debt(t.key())) && sameDebt(a.debtBefore(s.key()), b.debtBefore(t.key()));
            split |= a.debt(s.key()) != null && a.debt(s.key()).owedTotal() > 0 && loaded.row(SectorStatements.DEBT_SOON) != null;
            // FW6 (2026-10-25): the shares are saved, both months, as the debt is - until then a load read both as not counted.
            sharesKept &= java.util.Objects.equals(a.shares(s.key()), b.shares(t.key()))
                    && java.util.Objects.equals(a.sharesBefore(s.key()), b.sharesBefore(t.key()));
            if (a.shares(s.key()) != null && a.sharesBefore(s.key()) != null) listed++;
        }
        assertTrue(String.format("every sector's income statement, both months, is the same after a load (%d sectors; worst %.2g)",
                compared, worstIncome), compared > 0 && worstIncome <= CENT);
        assertTrue(String.format("...its cash flow (worst %.2g)", worstCash), worstCash <= CENT);
        // FW2 (2026-10-24): every line, R2's split with them - until FW2 a load kept the debt as one line.
        assertTrue(String.format("...its sheet, every line, R2's split of its debt with them (worst %.2g%s)", worstSheet,
                worstSheet > CENT ? ", " + worstRow : ""), worstSheet <= CENT);
        assertTrue(String.format("...and its equity statement, both its columns (worst %.2g)", worstEquity), worstEquity <= CENT);
        // ...and the register's paid-in (0.7.75, R3: SAVE_FORMAT 33), every company.
        double worstPaidIn = 0;
        boolean flags = true;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            Equity x = g.getEquity(), y = back.getEquity();
            worstPaidIn = Math.max(worstPaidIn, Math.abs(x.getFoundersBook(c) - y.getFoundersBook(c)));
            worstPaidIn = Math.max(worstPaidIn, Math.abs(x.getBoughtBackPaid(c) - y.getBoughtBackPaid(c)));
            flags &= x.isPaidInDerived(c) == y.isPaidInDerived(c);
        }
        assertTrue(String.format("the register's founders' books and what its buybacks paid, every company, the same after a"
                + " load (worst %.2g), and none derived (format %d)", worstPaidIn, GameVersion.SAVE_FORMAT),
                worstPaidIn <= CENT && flags && GameVersion.SAVE_FORMAT >= Equity.PAID_IN_FORMAT);
        assertTrue("a sector owes, and its loaded sheet splits the debt by when it falls due", split);
        assertTrue("R1 and R2 are saved (FW2): after a load every sector's interest and debt by kind, both months, read the"
                + " saved city's to the cent", debtKept);
        assertTrue("the shares are saved (FW6): after a load every sector's share, this month's and last month's, reads the"
                + " saved city's (" + listed + " companies with both months)", sharesKept && listed > 0);
        double worstBank = compare(rows(SectorStatements.bankIncome(g.getBank())), rows(SectorStatements.bankIncome(back.getBank())), Set.of());
        assertTrue(String.format("the bank's income statement, both columns, is the same after a load (worst %.2g%s)",
                worstBank, worstBank > CENT ? ", " + worstRow : ""), worstBank <= CENT);
        /*
         * ...AND ITS SHEET, EVERY LINE (FW2, 2026-10-24; F-S1-1). Until FW2
         * a load re-read the bank's deposits off the city as it stood after
         * the month, and its borrowings' split between what its deposits fund
         * and the window followed them: in the test player's city at 364
         * months $131.9M moved from the one to the other, and this section
         * pinned the four lines as the exception. The deposit book is saved
         * now (Bank.restoreDeposits()), and nothing is excepted.
         */
        Map<String, double[]> sheetBefore = rows(SectorStatements.bankSheet(g.getBank())),
                sheetAfter = rows(SectorStatements.bankSheet(back.getBank()));
        double worstSheetBank = compare(sheetBefore, sheetAfter, Set.of());
        assertTrue(String.format("...and its sheet, both columns, every line: its deposits, and its borrowings' split between"
                        + " them and the window, with the rest (worst %.2g%s)", worstSheetBank,
                worstSheetBank > CENT ? ", " + worstRow : ""), worstSheetBank <= CENT);
        Bank bx = g.getBank(), by = back.getBank();
        assertTrue(String.format("...its deposit book the one the month set, to the cent: the families' %,.2f and %,.2f, the"
                        + " businesses' %,.2f and %,.2f", bx.getHouseholdDeposits(), by.getHouseholdDeposits(),
                bx.getSectorDeposits(), by.getSectorDeposits())
                        + String.format("; gathered %,.2f and %,.2f, owed %,.2f and %,.2f, from abroad %,.2f and %,.2f",
                        bx.depositsGathered(), by.depositsGathered(), bx.borrowings(), by.borrowings(),
                        bx.getForeignDeposits(), by.getForeignDeposits())
                        + String.format(", branches %.0f and %.0f (standing %d and %d)", bx.getBranches(), by.getBranches(),
                        g.getBankBranchesStanding(), back.getBankBranchesStanding()),
                Math.abs(bx.getHouseholdDeposits() - by.getHouseholdDeposits()) <= CENT
                        && Math.abs(bx.getSectorDeposits() - by.getSectorDeposits()) <= CENT
                        && Math.abs(bx.depositFunding() - by.depositFunding()) <= CENT);

        quietly(() -> back.toggleNextMonth());
        boolean counted = true, thenKnown = true, totalsKnown = true;
        for (Sector t : back.getSectors().all()) {
            SectorBooks.SectorMonth n = back.getSectorBooks().get(t), p = back.getSectorBooks().previous(t);
            if (n.isEmpty()) continue;
            SectorBooks.Debt d = back.getSectorBooks().debt(t.key());
            counted &= d != null && d.interest() != null && d.owed() != null;
            SectorStatements.Table sh = SectorStatements.sheet(n, p, d, back.getSectorBooks().debtBefore(t.key()));
            // ...last month's column the saved city's split (FW2): the debt due within a year as the saved books read it.
            SectorBooks.Debt saved = g.getSectorBooks().debt(t.key());
            thenKnown &= saved == null || saved.owed() == null
                    || Math.abs(sh.then(SectorStatements.DEBT_SOON) - saved.withinYearTotal()) <= CENT;
            totalsKnown &= Math.abs(sh.then(SectorStatements.TOTAL_LIABILITIES) - p.totalLiabilities()) <= CENT
                    && Math.abs(sh.then(SectorStatements.TOTAL_CLAIMS) - p.totalAssets()) <= CENT;
        }
        assertTrue("a month on, R1 and R2 are counted, the split's last month is the saved city's (FW2), and the sheet's"
                + " totals still have last month's figures", counted && thenKnown && totalsKnown);
        /*
         * R7 NEEDS BOTH SHEETS, AND A MONTH AFTER THE LOAD HAS THEM (FW2):
         * last month's is the saved one, and the running totals it
         * differences carry on from the saved city's
         * (BusinessDebtManager.restoreMoved()), so the roll-forward foots: a
         * total that restarted from nothing at the load would read the
         * month's borrowing as everything ever repaid. Until FW2 it read not
         * counted for two months.
         */
        boolean schedule = false;
        double worstRest = 0;
        for (Sector t : back.getSectors().all()) {
            SectorStatements.Schedule r = SectorStatements.schedule(back.getSectorBooks().debt(t.key()),
                    back.getSectorBooks().debtBefore(t.key()));
            if (r == null) continue;
            schedule = true;
            for (double v : r.rest()) worstRest = Math.max(worstRest, Math.abs(v));
        }
        assertTrue(String.format("R7's schedule is counted a month after the load, and every kind's roll-forward foots"
                + " (worst not accounted for %.2g)", worstRest), schedule && worstRest <= CENT);
        int missed = 0, after = 0;
        for (Tally x : tallies.values()) missed += x.missed;
        bondsSoonBefore.clear();
        audit(back);
        for (Tally x : tallies.values()) after += x.missed;
        assertTrue("...and the loaded city's month holds every identity of sections 1 to 5 (" + (after - missed) + " off)",
                after == missed);
    }

    /* ---------------------------------------------------------------- 7 */

    static void theFormats(Game g) {
        out.println("\n--- 7. the formats ---");
        Sectors s = g.getSectors();
        Map<String, SectorStatements.Format> declared = new LinkedHashMap<>();
        declared.put(Sectors.RETAIL, SectorStatements.Format.MERCHANTS);
        declared.put(Sectors.LUXURY_RETAIL, SectorStatements.Format.MERCHANTS);
        declared.put(Sectors.RESTAURANTS, SectorStatements.Format.MERCHANTS);
        declared.put(Sectors.REAL_ESTATE, SectorStatements.Format.LANDLORDS);
        declared.put(Sectors.CONSTRUCTION, SectorStatements.Format.BUILDERS);
        declared.put(Sectors.FREIGHT, SectorStatements.Format.CARRIERS);
        declared.put(Sectors.BUSINESS_SERVICES, SectorStatements.Format.CARRIERS);
        boolean right = true;
        Set<SectorStatements.Format> used = EnumSet.noneOf(SectorStatements.Format.class);
        for (Sector x : s.all()) {
            SectorStatements.Format f = x.statementFormat();
            used.add(f);
            right &= f == declared.getOrDefault(x.key(), SectorStatements.Format.MAKERS);
        }
        assertTrue("the shops, the luxury shops and the kitchens are merchants, the landlords landlords, the builders builders,"
                + " the railway and the offices carriers, everyone else a maker", right);
        assertTrue("every format but the bank's is some sector's: " + used,
                used.containsAll(EnumSet.complementOf(EnumSet.of(SectorStatements.Format.BANK))));
        Sector landlords = s.realEstate();
        SectorStatements.Table inc = SectorStatements.income(landlords.statementFormat(), g.getSectorBooks().get(landlords),
                g.getSectorBooks().previous(landlords), null);
        SectorStatements.Table maker = SectorStatements.income(SectorStatements.Format.MAKERS, g.getSectorBooks().get(landlords),
                g.getSectorBooks().previous(landlords), null);
        assertTrue("the landlords' statement has no gross line and its middle line is its net operating income; a maker's"
                        + " has gross profit, and both strike the same profit before tax",
                inc.row(SectorStatements.GROSS) == null
                        && inc.row(SectorStatements.OPERATING).label().equals(SectorStatements.Format.LANDLORDS.operating)
                        && maker.row(SectorStatements.GROSS) != null
                        && Math.abs(inc.now(SectorStatements.PRE_TAX) - maker.now(SectorStatements.PRE_TAX)) <= CENT);
        List<SectorStatements.Row> none = SectorStatements.income(SectorStatements.Format.MAKERS,
                SectorBooks.SectorMonth.none("x"), SectorBooks.SectorMonth.none("x"), null).note(SectorStatements.FINANCE_NOTE);
        assertTrue("an income statement with R1 not counted keeps no finance note", none.isEmpty());
    }

    /* ---------------------------------------------------------------- 6, an older save */

    /** The S2 fields a save from before 0.7.75 does not carry in its books' months. */
    static final String[] NEW_FIELDS = { "paidIn", "founded", "paidInDerived", "loanFees", "premiums", "bondCosts",
            "bondsWrittenOff", "landSqFt", "landPrice", "buildingMaterials", "materialsPrice", "stockRevalued", "stockCounted" };

    /**
     * A FORMAT-32 SAVE (0.7.74's shape), made from the test player's city by
     * taking out what 0.7.75 added - the register's three slots a company and
     * the books' new fields - is refused since 0.7.120 (batch I3: the floor,
     * GameVersion.OLDEST_LOADABLE_FORMAT, raised to 37), its file untouched
     * and nothing derived. Until then it loaded with every listed sector's
     * share capital derived (what it raised since founding) and said so; its
     * equity statement closed; a month on it still closed; and saved again,
     * in this build's format, and loaded, it was the same to the cent.
     */
    static void anOlderSave(Game g) throws Exception {
        out.println("\n--- 6b. a format-32 save is refused since 0.7.120 (to 0.7.119 it loaded, its paid-in derived) ---");
        quietly(() -> g.saveGame(10));
        Path file = g.getGameFiles().saveFile(10);
        JsonObject json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        // (At or past the first with it since 0.7.76, whose fuel split took 34: FuelSplit.)
        assertTrue("the save says format " + GameVersion.SAVE_FORMAT + ", at or past the first with paid-in capital ("
                + Equity.PAID_IN_FORMAT + ")", json.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT
                && GameVersion.SAVE_FORMAT >= Equity.PAID_IN_FORMAT);
        json.addProperty("saveFormat", Equity.PAID_IN_FORMAT - 1);
        JsonArray reg = json.getAsJsonArray("equity");
        int companies = json.getAsJsonArray("equityKeys").size();
        JsonArray cut = new JsonArray();
        for (int c = 0; c < companies; c++) {
            for (int i = 0; i < Equity.SLOTS_BEFORE_PAID_IN; i++) cut.add(reg.get(c * Equity.SLOTS + i));
        }
        json.add("equity", cut);
        for (String books : new String[] { "sectorBooks", "sectorBooksBefore" }) {
            for (JsonElement m : json.getAsJsonArray(books)) for (String f : NEW_FIELDS) m.getAsJsonObject().remove(f);
        }
        Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
        byte[] before = Files.readAllBytes(file);
        Game old = new Game(g.getGameFiles());
        quietly(() -> old.loadGame(10));
        /*
         * REFUSED SINCE 0.7.120 (batch I3). Until then this section loaded the
         * format-32 save with every listed sector's paid-in derived - what it
         * raised since founding, at home and abroad - its equity statement
         * closing, a month on still closing, and saved again and loaded the
         * same to the cent, derived still. Format 32 is below the floor now
         * (GameVersion.OLDEST_LOADABLE_FORMAT, raised to 37 by the rule: old
         * saves need not load until the game is published), so the load
         * turns it away and nothing is derived; SectorBooks.derivePaidIn()
         * and Equity's derived flag stay for the day old saves load again.
         */
        assertTrue("a format-32 save is refused since 0.7.120, below the floor: in P7's words, nothing of it applied, its file as it was",
                SaveFileCheck.refusedAtTheFloor(g.getGameFiles(), 10, old, before));
        boolean derivedNone = true;
        for (int c = 0; c < Equity.COMPANIES.length; c++) derivedNone &= !old.getEquity().isPaidInDerived(c);
        assertTrue("...so no sector's paid-in is derived", derivedNone);
    }

    /* ---------------------------------------------------------------- 8 */

    static void theSchedule() {
        out.println("\n--- 8. the debt schedule (R7) ---");
        out.printf("    (%,d schedules; borrowed in %,d, repaid in %,d, written off in %,d; lent after the sheet was read in %,d)%n",
                schedules, scheduleBorrowed, scheduleRepaid, scheduleWrittenOff, lentAfterSheet);
        for (Map.Entry<String, Tally> e : tallies.entrySet()) {
            if (!e.getKey().startsWith("8")) continue;
            assertTrue(e.getKey().substring(2) + ": " + e.getValue().words(), e.getValue().missed == 0);
        }
        /*
         * BEFORE 0.7.102: "fixture: ...and lent after a sheet was read", lentAfterSheet > 0 - the sheet was read at
         * the insolvency settle, before the month's building loans. Since (Jerus's A16, F-S1-2) it is read at the
         * close, so the schedule's window is the calendar month and nothing is lent after it.
         */
        assertTrue("fixture: the cities' schedules borrowed, repaid and wrote off",
                scheduleBorrowed > 0 && scheduleRepaid > 0 && scheduleWrittenOff > 0);
        assertTrue("the sheet is read at the month's close: nothing is lent after it, in any schedule (0.7.102)",
                lentAfterSheet == 0);
    }

    /* ---------------------------------------------------------------- 9 */

    /**
     * Every building at every gate (R4), on the test player's city as it
     * stands: each one's first failure is the build card's gate (gate());
     * a gate it has not is NONE - no ore without a site, no licence, no
     * posts, no ground; its owners, its own and what it borrows add to its
     * cost; its payback is its cost over its estimate when it pays. And the
     * spec's F11 caused: with the city's ground taken away, a building that
     * would lose money shows the land and the loss both. On both cities.
     */
    static void everyGate(Game... cities) {
        out.println("\n--- 9. every building at every gate (R4) ---");
        int buildings = 0, first = 0, none = 0, paid = 0, payback = 0, failing = 0;
        int landFirst = 0;
        List<String> both = new ArrayList<>();
        for (Game g : cities) for (Sector s : g.getSectors().all()) {
            for (BuildCard.Appraisal a : BuildCard.appraiseAll(g, s)) {
                buildings++;
                BuildingsTemplate t = a.template();
                BuildCard.Gate gate = BuildCard.gate(g, t, a.owner(), a.estimate());
                BuildCard.Gate mine = a.first();
                if (gate == null ? mine == null : mine != null && mine.kind() == gate.kind()
                        && Math.abs(mine.a() - gate.a()) <= CENT && Math.abs(mine.b() - gate.b()) <= CENT) first++;
                double posts = 0;
                for (JobType job : JobType.values()) posts += t.getJobs(job);
                // ...a staffing gate is a building with posts whose owner asks them staffable (HD1: the landlords' homes have posts and no such gate).
                boolean[] has = { Game.siteOf(t) != null, t.getRequiresLicence() != null,
                        posts > 0 && a.owner().ordersOnlyWhatItCanStaff(), t.getLandSqFt() > 0, true };
                boolean right = true;
                for (int i = 0; i < has.length; i++) right &= has[i] == (a.gates().get(i).mark() != BuildCard.Mark.NONE);
                if (right) none++;
                if (a.owners() >= 0 && a.own() >= 0 && a.borrowed() >= 0
                        && Math.abs(a.owners() + a.own() + a.borrowed() - a.cost()) <= CENT) paid++;
                if (a.estimate() > 0 ? Math.abs(a.payback() - a.cost() / a.estimate()) <= 1e-9 * Math.max(1, a.payback())
                        : Double.isNaN(a.payback())) payback++;
                if (!a.failures().isEmpty()) failing++;
            }
        }
        out.printf("    (%,d buildings in %d cities, %,d failing at some gate)%n", buildings, cities.length, failing);
        assertTrue(String.format("every building's first failure is its build card's gate (%d of %d)", first, buildings),
                buildings > 0 && first == buildings);
        assertTrue(String.format("...a gate it has not is no gate: no ore without a site, no licence, no posts, no ground (%d)",
                none), none == buildings);
        assertTrue(String.format("...its owners, its own and what it borrows add to its cost, none under nothing (%d)", paid),
                paid == buildings);
        assertTrue(String.format("...its payback its cost over its estimate when it pays, never when it does not (%d)", payback),
                payback == buildings);

        // F11, caused: no ground at all, and a building that would lose money.
        boolean putBack = true;
        for (Game g : cities) {
            LandManager ground = g.getLandManager();
            double free = ground.getAvailableSqFt(), allocated = ground.getAllocatedSqFt();
            ground.setAllocatedSqFt(ground.getOwnedSqFt());
            try {
                for (Sector s : g.getSectors().all()) {
                    for (BuildCard.Appraisal a : BuildCard.appraiseAll(g, s)) {
                        if (a.first() != null && a.first().kind() == BuildCard.GateKind.LAND) {
                            landFirst++;
                            if (a.at(BuildCard.GateKind.LOSS) == BuildCard.Mark.FAIL) both.add(a.template().getName());
                        }
                    }
                }
            } finally {
                ground.setAllocatedSqFt(allocated);
            }
            putBack &= Math.abs(ground.getAvailableSqFt() - free) <= CENT;
        }
        assertTrue(String.format("with no ground, %d buildings stop first at the land; %d of them would also lose money, and"
                + " say so (%s)", landFirst, both.size(), both.isEmpty() ? "none" : String.join(", ", both)),
                landFirst > 0 && !both.isEmpty());
        assertTrue("...and the ground put back, each city is as it was", putBack);
    }

    /* ---------------------------------------------------------------- CCB1 */

    /**
     * SalesFoot's law across months, on every month audit() saw of each city (CCB1): per sector and side, this month's lastMonthsLate is last month's
     * afterTheStrike in this month's money. And the finding it came from, caused: the trade record and the books on show are two months, so they part (a
     * works' first trading month shows trades and no books), and the next statement books the month, to the cent. A city audit() did not see is not asked:
     * youngCity plays its months with none, so its bridge reads nothing here, and the section says so rather than count it.
     */
    static void theSalesAgainstTheRecord(Game player, Game plain, Game young) {
        out.println("\n--- the sectors' goods against the trade record (CCB1): the month just traded and the books struck before it, bridged to the cent, on every month of the three cities ---");
        Game[] cities = { player, plain, young };
        String[] names = { "the test player's city", "the plain founding", "the young founding" };
        int seen = 0, apart = 0, firstMonths = 0, offMarket = 0;
        SalesBridge example = null;
        for (int i = 0; i < cities.length; i++) {
            SalesBridge b = salesBridges.get(cities[i]);
            if (b == null || b.read == 0) {
                out.println("    " + names[i] + ": audit() did not see one of its months, so the law was not asked of it");
                continue;
            }
            seen++;
            apart += b.apart;
            firstMonths += b.firstMonths;
            offMarket += b.offMarket;
            out.println("    " + names[i] + ": " + b.counts());
            out.println("      the first first trading month: " + b.example());
            if (example == null && b.egNextMonth >= 0) example = b;
            assertTrue(String.format("%s: the law was asked of %,d sector-months (%,d with money in them), at least %d", names[i], b.across, b.busy, SALES_MONTHS_ASKED),
                    b.busy >= SALES_MONTHS_ASKED);
            assertTrue(names[i] + ": this month's lastMonthsLate was last month's afterTheStrike in every sector-month asked, both sides"
                    + (b.failed == 0 ? " (worst miss " + String.format("%.3e", b.worst) + ")" : ": " + b.failed + " failed, the first: " + String.join(" | ", b.failures)),
                    b.across > 0 && b.failed == 0);
        }
        assertTrue("audit() fed the bridge from at least two of the three cities (" + seen + ")", seen >= 2);
        assertTrue(String.format("the trade record and the books on show parted in %,d sector-months (the sold side, the two as they stand): they are two months", apart), apart > 0);
        assertTrue(String.format("a first trading month was found: sold trades and no books on show, in %,d sector-months", firstMonths), firstMonths > 0 && example != null);
        assertTrue(String.format("Retail's resale to the households, booked with no fill in the record, was counted off the market in %,d sector-months (SalesFoot.Side.offTheMarket)", offMarket), offMarket > 0);
        if (example != null) {
            // ...the month's trades booked after the strike are what the next statement takes, so its books are the first month's afterTheStrike, plus what it booked before its own strike, in its money.
            double expected = example.egAfter * example.egRate + example.egNextBefore;
            double tol = Math.max(CENT, 1e-12 * (Math.abs(example.egTraded) + Math.abs(example.egNextBooks)));
            boolean plain0 = Math.abs(example.egBefore) <= CENT && Math.abs(example.egNextBefore) <= CENT && example.egRate == 1;
            assertTrue(String.format("...and its next statement books it: %s, month %d sold %,.5f traded, month %d books %,.5f%s", example.egSector, example.egMonth, example.egTraded,
                            example.egNextMonth, example.egNextBooks, plain0 ? " (beforeTheStrike 0 in both: the books are the trades)"
                                    : String.format(" (month %d booked %,.5f of its own before its strike, and month %d %,.5f, at a unit ratio of %.6g: expected %,.5f)",
                                    example.egMonth, example.egBefore, example.egNextMonth, example.egNextBefore, example.egRate, expected)),
                    Math.abs(example.egNextBooks - expected) <= tol && (!plain0 || Math.abs(example.egNextBooks - example.egTraded) <= tol));
        }
    }

    /**
     * Plays a city and audits every sector's statements, every month. Not part of
     * the game.
     *
     * WHAT THIS IS FOR. BooksCheck already proves the food industry's statement is
     * right against hand arithmetic on one fixture. This proves something different
     * and, for a screen, more important: that the SAME three statements hold for
     * all six sectors, on a city that is actually running, for a hundred months
     * together - because a reporting layer that is correct in isolation and wrong
     * on a live city is a reporting layer that lies to the player.
     *
     * The three things it will not let past:
     *
     *   1. ASSETS = LIABILITIES + EQUITY. It is a plug in this model, so this
     *      catches arithmetic rather than accounting - but a plug that does not
     *      plug means a figure moved between being read and being used.
     *
     *   2. THE INCOME STATEMENT ADDS UP, top to bottom: revenue less the operating
     *      lines is operating income, less property tax, interest, the borrowing
     *      costs (0.7.102) and sales tax, plus the interest its dollars abroad
     *      earned and kept there (HD1, HD2), is pre-tax, less profit tax is what the
     *      sector kept. Every line on the
     *      screen is one of these, so a break here is a screen that does not foot.
     *
     *      The sales tax joined that chain on 2026-09-09. It used to be remitted
     *      out of cash and appear on no statement, so this harness had to carry it
     *      as a cash-flow movement to make the month close - and the screen printed
     *      a red block saying the profit above it was overstated by that much,
     *      because it was.
     *
     *   3. THE CASH FLOW CLOSES. Opening cash plus what it kept plus what it
     *      borrowed less what it repaid plus what the city paid in equals closing
     *      cash. This is the one that would actually catch a bug: if any other part
     *      of the game moves a sector's cash, the residual appears here first.
     *
     * @author Jerus
     */
    static final class BooksAudit {

        static int fails = 0;
        static int months = 0;
        static int statements = 0;
        static int screenLines = 0;

        /* =====================================================================
           4. AND EVERY FIGURE ON THE PAGE IS A FIGURE (2026-09-16)

           Sector.operations() draws a block per good the SECTOR declares, not per
           good the city has a plant for - so a city with a Grain Farm and no
           Livestock Farm drew MEAT, DAIRY_EGGS, VEGETABLES and FRUIT, each saying
           "Cost to make one: $9,223,372,036,854,775,807". That is
           getCostPerUnit()'s sentinel for "there is no line to cost", rendered.

           Nothing caught it: the books balanced, every harness was green, and the
           only place it existed was a screen. It was found by opening the game and
           clicking on Agriculture. So this walks EVERY sector's page EVERY month
           and refuses a value that is not a figure - a sentinel, an infinity, a
           NaN. A page is part of the product; a page that prints 9.2 quintillion
           dollars is a bug whether or not the ledger under it adds up.
           ===================================================================== */
        static boolean isAFigure(String value) {
            if (value.contains("Infinity") || value.contains("NaN") || value.contains("\u221e")) return false;
            int run = 0;
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                if (Character.isDigit(c)) { if (++run > 15) return false; }
                else if (c != ',') run = 0;
            }
            return true;
        }

        static void pageIsReadable(Game game) {
            for (Sector s : game.getSectors().all()) {
                for (Sector.Line line : s.operations(game)) {
                    if (line.kind() != Sector.Line.Kind.LINE) continue;
                    screenLines++;
                    if (isAFigure(line.value())) continue;
                    if (fails < 12) {
                        System.out.printf("  FAIL  %-14s month %3d: \"%s\" reads %s%n",
                                s.key(), game.getMonth(), line.label(), line.value());
                    }
                    fails++;
                }
            }
        }

        /** Everything here is in thousands, so a tenth of a cent is plenty. */
        static final double TOLERANCE = 1e-6;

        /** One labelled assertion, printed either way (0.7.46): the rest of this harness speaks only when it fails. */
        static void check(String label, boolean ok, String detail) {
            if (!ok) fails++;
            System.out.printf("%-86s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
        }

        static void near(String what, String sector, int month,
                         double actual, double expected) {
            if (Math.abs(actual - expected) <= TOLERANCE) return;
            if (fails < 12) {
                System.out.printf("  FAIL  %-14s %-16s month %3d: %,.6f, expected %,.6f%n",
                        sector, what, month, actual, expected);
            }
            fails++;
        }

        static void run(String[] args) {

            Game game = new Game(GameFiles.scratch("sector-books-check"));
            game.newGame();

            SectorBooks books = game.getSectorBooks();

            System.out.println("Playing 120 months and auditing six sets of books a month.");

            for (int i = 0; i < 120; i++) {

                game.toggleNextMonth();
                months++;

                for (String sector : Sectors.KEYS) {

                    SectorBooks.SectorMonth m = books.get(sector);
                    if (m.isEmpty()) continue;
                    statements++;

                    /* ------------------------ the sheet ------------------------ */
                    // ...what it owes is its loans and bonds and, since 0.7.44, its suppliers (SupplierCredit).
                    near("balance sheet", sector, m.month(),
                            m.totalAssets(), m.bondsPayable() + m.tradePayables() + m.equity());

                    /* --------------------- the income statement --------------------- */
                    near("operating", sector, m.month(),
                            m.operatingIncome(),
                            m.revenue() - m.operatingCost());
                    // ...less, since 0.7.102 (Jerus's A16), what its borrowing cost it up front, over each debt's life:
                    // a deductible expense beside the interest. Before: operating - property tax - interest - sales tax.
                    // ...plus, since HD1 (2026-10-29), the interest its dollars abroad earned: finance income inside the profit, kept abroad since HD2 (the cash flow takes it out, unexplained() with it).
                    near("pre-tax", sector, m.month(),
                            m.preTaxIncome(),
                            m.operatingIncome() - m.propertyTax() + m.foreignInterest() - m.interest() - m.borrowingCosts()
                                    - m.salesTaxPaid());
                    near("net", sector, m.month(),
                            m.netIncome(), m.preTaxIncome() - m.tax());

                    /* ------------------------ the cash flow ------------------------ */
                    near("cash flow", sector, m.month(), m.unexplained(), 0);

                    /*
                     * ------------ AND THE BREAKDOWN ADDS UP TO THE LINE ------------
                     *
                     * The income statement's Revenue and cost-of-sales lines open
                     * into what they are made of, by good, split home and abroad
                     * (2026-09-16, Jerus: "when you click on revenue or cogs, it
                     * expands and shows the individual items"). A breakdown that
                     * does not add up to the figure above it is worse than no
                     * breakdown at all - it reads as an accounting error in the
                     * game rather than a bug in the screen - so it is checked
                     * here, on every sector, every month, along with everything
                     * else that has to sum.
                     *
                     * Revenue also carries whatever did not clear on a goods
                     * market: the builders' recognised work, the landlords' rent.
                     * The per-good part is the rest of it, which is why
                     * otherRevenue is added back rather than ignored.
                     */
                    Sector s = game.getSectors().byKey(sector);
                    if (s != null) {
                        Sector.Statement st = s.statement();
                        double sold = 0, bought = 0, servicesSold = 0;
                        for (Sector.Split x : st.sold.values())   sold += x.total();
                        for (Sector.Split x : st.bought.values()) bought += x.total();
                        // ...and the services sold abroad with no good behind them (FC2: the builders' work sold abroad), named on
                        // the opened line as the cost line names its services.
                        for (double v : s.servicesSoldParts().values()) servicesSold += v;
                        near("revenue by good", sector, m.month(), sold + st.otherRevenue + servicesSold, st.revenue);
                        // ...and the named lines beside the goods (FR2): since Freight's trucks bill every buyer of bulk its
                        // city leg (Sector.billForService(), "Haulage"), the opened cost line is the goods and the named
                        // services and stock together, as RailCheck.allInputsAddUp() reads it in a city with a railway.
                        double namedIn = 0;
                        for (double v : st.otherInputs.values()) namedIn += v;
                        near("cost of sales by good and named line", sector, m.month(), bought + namedIn, st.inputs);

                        /*
                         * AND THE HOME/ABROAD SPLIT IS THE SAME SPLIT THE
                         * STATEMENT ALREADY KEEPS, which is what makes the two
                         * indented lines under each good trustworthy: exports on
                         * one side, imports on the other, reached by a different
                         * route (per trade, per good) from the totals the VAT is
                         * struck off.
                         */
                        double abroadSold = 0, abroadBought = 0;
                        for (Sector.Split x : st.sold.values())   abroadSold += x.abroad;
                        for (Sector.Split x : st.bought.values()) abroadBought += x.abroad;
                        near("exports by good", sector, m.month(), abroadSold + servicesSold, st.exports);
                        // ...and the imports are the goods bought abroad AND what a sector buys from the world with no good behind it, which
                        // belongs to no good's split and is named on the input line: a works' consumables (0.7.112) and the shuttle
                        // tankers (0.7.91). WN3: a city on the world's band builds the works that buy them by month 77, which the
                        // literals' city had not by month 120, so this identity met a sector with them for the first time; the model
                        // (MaterialsCheck 5: st.imports == the consumables' bill) has always counted them in `imports`.
                        double abroadServices = st.otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0)
                                + st.otherInputs.getOrDefault(ham.citybuildersim.sectors.Oil.SHUTTLE_TANKERS, 0.0)
                                + st.otherInputs.getOrDefault(Sector.HOUSEHOLD_SERVICES, 0.0)
                                // FC2: the foreign crews the builders pay for the work past the threshold, a service bought abroad.
                                + st.otherInputs.getOrDefault(ham.citybuildersim.sectors.Construction.FOREIGN_CREWS, 0.0);
                        near("imports by good", sector, m.month(), abroadBought + abroadServices, st.imports);

                        /*
                         * AND THE PART OF REVENUE THAT IS NOT A GOOD SPLITS ALL
                         * THE WAY. Only the builders have any, and they book TWO
                         * things into it - work recognised off the order book, and
                         * the repair bill sent to every owner of a standing
                         * building. Those are two lines on the opened Revenue and
                         * they have to be the whole of it: a sector that names
                         * half its other revenue draws a breakdown that silently
                         * does not add up to its own total, which is the one thing
                         * a statement may never do.
                         */
                        double named = 0;
                        for (double part : s.otherRevenueParts().values()) named += part;
                        near("other revenue named", sector, m.month(), named, st.otherRevenue);
                    }

                    /*
                     * AND THE TAX IS NEVER A REFUND. Every handler clamps it at
                     * zero on a loss-making month, and the screen prints it as a
                     * deduction - so a negative here would draw a credit the city
                     * never gave.
                     */
                    if (m.tax() < -TOLERANCE) {
                        System.out.printf("  FAIL  %-14s negative tax in month %d: %,.6f%n",
                                sector, m.month(), m.tax());
                        fails++;
                    }
                }

                pageIsReadable(game);
            }

            /* ===================================================================
               AND IT HAS TO SURVIVE A SAVE.

               The comparative column is the whole reason these are kept, and a
               comparative that is blank after a reload is the trap the schools fell
               into. So: save, reload, and check the reloaded city reports the same
               month the saved one did.
               =================================================================== */
            System.out.println("\nSaving and reloading...");

            SectorBooks.SectorMonth beforeSave = books.get(Sectors.RETAIL);
            game.saveGame(1);

            Game reloaded = new Game(game.getGameFiles());
            reloaded.loadGame(1);
            SectorBooks.SectorMonth afterLoad =
                    reloaded.getSectorBooks().get(Sectors.RETAIL);

            near("survives a save", Sectors.RETAIL, beforeSave.month(),
                    afterLoad.netIncome(), beforeSave.netIncome());
            near("...and its cash", Sectors.RETAIL, beforeSave.month(),
                    afterLoad.cash(), beforeSave.cash());
            if (afterLoad.month() != beforeSave.month()) {
                System.out.printf("  FAIL  reloaded month %d, saved month %d%n",
                        afterLoad.month(), beforeSave.month());
                fails++;
            }
            if (!reloaded.getSectorBooks().hasComparatives()) {
                System.out.println("  FAIL  no comparative column after a reload");
                fails++;
            }

            /* ---------------------- and the month after ---------------------- */
            reloaded.toggleNextMonth();
            SectorBooks.SectorMonth next = reloaded.getSectorBooks().get(Sectors.RETAIL);
            near("cash flow across a reload", Sectors.RETAIL, next.month(),
                    next.unexplained(), 0);

            /* ===================================================================
               5. CONSTRUCTION'S MATERIALS ARE THE STATEMENT'S MONTH (A5, 0.7.46)

               The materials row is cleared at the strike and filled again as the
               crews draw, so between two presses it is the month in progress - not
               the month the statement beside it struck, which is what the page
               printed beside it. The builder keeps the row as it stood at the
               strike. The city above never outruns its public works yard, so this
               is a town of its own with an order book bigger than the yard holds:
               its crews buy the rest as they build. Nothing in it orders at the
               top of a month, so the row the last press left is the row at the
               strike (in a city whose planner does, part of the struck month is
               drawn in the press before the strike - the research city at 2,400
               months struck 539 units of which the row had shown none). Every
               month, what the builder says it struck must be that row, and the
               statement's month: materials imported exactly when the statement
               booked imports of them, bought here exactly when it booked those.
               Played until a struck month has materials in it, and saved there.
               =================================================================== */
            System.out.println();
            Game building = new Game(GameFiles.scratch("sector-books-materials"));
            building.newGame();
            building.setCashForTest(Founding.WEALTHY_CASH);
            building.getLandManager().setOwnedSqFt(building.getLandManager().getOwnedSqFt() + 50_000_000L);
            building.buildStack(LongPlaytest.template(building, "Construction Depot"), 4, true);
            building.buildStack(LongPlaytest.template(building, "House"), 300, false);
            ham.citybuildersim.sectors.Construction builders = building.getSectors().construction();
            int materialMonths = 0, drewMonths = 0, monthsApart = 0;
            double worstStruck = 0;
            for (int m = 0; m < 36 && !(drewMonths > 1 && builders.getDrawnLocal() + builders.getDrawnImported() > 0); m++) {
                Sector.Input row = builders.inputRow(Good.MATERIALS);
                double localWas = row == null ? 0 : row.boughtLocal, importedWas = row == null ? 0 : row.imported;
                building.toggleNextMonth();
                materialMonths++;
                if (localWas + importedWas > 0) drewMonths++;
                worstStruck = Math.max(worstStruck, Math.abs(builders.getDrawnLocal() - localWas)
                        + Math.abs(builders.getDrawnImported() - importedWas));
                Sector.Split booked = builders.statement().bought.get(Good.MATERIALS);
                double bookedAbroad = booked == null ? 0 : booked.abroad, bookedHome = booked == null ? 0 : booked.atHome;
                if ((builders.getDrawnImported() > 0) != (bookedAbroad > 0) || (builders.getDrawnLocal() > 0) != (bookedHome > 0)) {
                    monthsApart++;
                }
            }
            check("fixture: the crews bought materials in more than one month, and in the month last struck",
                    drewMonths > 1 && builders.getDrawnLocal() + builders.getDrawnImported() > 0,
                    drewMonths + " of " + materialMonths + " months");
            building.saveGame(1);
            Game rebuiltCity = new Game(building.getGameFiles());
            rebuiltCity.loadGame(1);
            ham.citybuildersim.sectors.Construction rebuilt = rebuiltCity.getSectors().construction();
            boolean struckKept = rebuilt.isDrawnKnown()
                    && Double.compare(rebuilt.getDrawnLocal(), builders.getDrawnLocal()) == 0
                    && Double.compare(rebuilt.getDrawnImported(), builders.getDrawnImported()) == 0;
            check("Construction's struck materials are the row as it stood at the strike, and cross a save",
                    worstStruck == 0 && monthsApart == 0 && struckKept,
                    String.format("off by at most %s over %d months, %d apart from the statement; %,.1f + %,.1f units struck,"
                            + " %,.1f + %,.1f reloaded", worstStruck, materialMonths, monthsApart, builders.getDrawnLocal(),
                            builders.getDrawnImported(), rebuilt.getDrawnLocal(), rebuilt.getDrawnImported()));
            // ...and a save from before they were kept says it does not know them.
            SectorState older = rebuilt.toState();
            older.extras.remove("drawnLocal");
            older.extras.remove("drawnImported");
            ham.citybuildersim.sectors.Construction fromBefore = new ham.citybuildersim.sectors.Construction();
            fromBefore.restore(older);
            check("...and a save from before them loads them as not counted, not as nothing",
                    !fromBefore.isDrawnKnown() && Double.isNaN(fromBefore.getDrawnLocal())
                            && !fromBefore.toState().extras.containsKey("drawnLocal"),
                    "known " + fromBefore.isDrawnKnown());

            System.out.printf("%n%,d statements and %,d screen lines over %,d months: %s%n",
                    statements, screenLines, months,
                    fails == 0 ? "every one of them balanced and read as a figure."
                            : fails + " FAILED");

        }
    }
}
