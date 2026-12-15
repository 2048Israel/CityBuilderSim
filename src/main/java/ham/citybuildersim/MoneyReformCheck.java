package ham.citybuildersim;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and
 * how often it fires on the real world, without a city. The city's half, that
 * the automatic reform is a change of units and nothing else, is
 * LongPlaytest's twins across the real date (REV-CUR1 2).
 *
 * WHY THIS EXISTS. Jerus, 2026-12-13: "every 150 years or something, if one
 * keeps it enabled in settings, all the currencies including yours adjust".
 * What this has to prove:
 *   1. the shared dates fall every 150 years from the founding's month 1,
 *      January 2050 for the 1900 city, and nowhere else;
 *   2. a money drops the whole powers of ten in its prices against the
 *      founding, at DATE_AT and past it at a date, at EARLY_AT between them;
 *      under them it keeps its unit, and nothing is ever multiplied up;
 *   3. off, nothing happens;
 *   4. a figure shown and a figure typed are the same value: every pair of a
 *      rate and an amount reads the same in the city's money after a reform;
 *   5. on the real world (Historical, and Random's seeds), counted: how many
 *      moneys each date reforms and which reform early, and after a date
 *      every money stands under DATE_AT times its founding;
 *   6. the save carries the switch and the zeros;
 *   7. a page says today's units: the vault's page after the dollar's reform
 *      shows the model's US$ over the unit and the city's money untouched,
 *      while the model's own figures do not move.
 *   8. after the review (REV-CUR1 15, 4 and 11, 3): the year book's foreign
 *      series in today's units, the playtest's floors in founding money, and
 *      a rate in the history kept to its figures at any size, never nought.
 *   9. the reform's own sites after the second review (REV-CUR1 delta 2), each on a line of its
 *      own: the treasury's advances, the smallest issue's floor, a burial's saving, the shed's points
 *      and a loan abroad written in today's dollars.
 *  10. the playtest's own founding-money sites, each through its function on a city reformed by a
 *      thousand: the rate's floor both ways, the borrowing floor, the defaults' floor, the audit cent.
 *  11. the third review (REV-CUR1 delta 3): in section 9's city, a sector's subsidy, the repairs share and the
 *      auctions' faces scale; an action drawn before the reform is refused with one notice (Game.inMoneyOf());
 *      and the twins' window flags a parting in every month the playtest holds, the year's last too.
 *  12. another nation's money dropping alone leaves the money's epoch, so nothing typed is refused; the yen's raises it.
 *  13. every money-moving call a screen makes takes its sum as a draft (REV-CUR1 delta 4): one drawn before a reform moves
 *      nothing - the fund, the vault, Borrow, the funding quote and its pair, a buyback - and the inbox says why.
 *      Borrow's issue refuses a draft that is not its ask's sum, or one cleared to nothing (REV-CUR1 delta 5, 7).
 *  14. the bank's offer (Issue and accept on the bond, on the bill, Accept with the cash), the overdraft and Call it take the
 *      money of their press (REV-CUR1 delta 6, B): each pressed before a reform moves nothing, and says why; each pressed now runs.
 *  15. the gate (REV-CUR1 delta 7 to 9): every call from outside the money classes (the city, Borrow, the funding quote, the bank, the
 *      exchange, the order book, the fund, an investor) into them pinned by its target, read off the class files: a door marked Gated,
 *      a read with why, or a bare form with why and the classes that call it; any other is red. Each door refuses a gesture, a draft
 *      or a quote a reform has gone from, and counts no gate passed; a funding quote for nothing too; no read moves the money's print.
 */
public class MoneyReformCheck {

    static int fails = 0;
    static PrintStream out;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        if (!ok) fails++;
        out.printf("%-72s %s  %.6g against %.6g%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    public static void main(String[] args) throws Exception {
        out = System.out;

        /* ----- 1. the dates ----- */
        out.println("--- the shared dates fall every 150 years from the founding ---");
        int first = 1 + MoneyReform.EVERY_MONTHS;
        assertTrue("the first date is January, 150 years after the founding's",
                MoneyReform.isDate(first) && CityCalendar.monthOfYear(first) == 1
                        && CityCalendar.yearOf(first) == CityCalendar.yearOf(1) + MoneyReform.EVERY_YEARS);
        assertTrue("...for the 1900 city, January 2050", CityCalendar.yearOf(first) == 2050 || CityCalendar.EPOCH_YEAR != 1900);
        assertTrue("the month before it and the month after are not dates",
                !MoneyReform.isDate(first - 1) && !MoneyReform.isDate(first + 1));
        assertTrue("the founding itself is not a date", !MoneyReform.isDate(1) && !MoneyReform.isDate(0));
        assertTrue("the second date is 300 years on", MoneyReform.isDate(first + MoneyReform.EVERY_MONTHS));
        int dates = 0;
        for (int m = 1; m <= 4 * MoneyReform.EVERY_MONTHS + 1; m++) if (MoneyReform.isDate(m)) dates++;
        assertTrue("four dates in 600 years", dates == 4);
        assertTrue("the next date after the founding is the first", MoneyReform.nextDate(1) == first);
        assertTrue("...after the month before it, the first; after it, the second",
                MoneyReform.nextDate(first - 1) == first && MoneyReform.nextDate(first) == first + MoneyReform.EVERY_MONTHS);

        /* ----- 2. the count ----- */
        out.println("\n--- a money drops the whole powers of ten in its rise, and only past the threshold ---");
        double at = MoneyReform.DATE_AT, early = MoneyReform.EARLY_AT;
        assertTrue("just under the date's threshold, nothing", MoneyReform.zerosIn(Math.nextDown(at), at) == 0);
        assertTrue("at it, one zero", MoneyReform.zerosIn(at, at) == 1);
        assertTrue("fifty times (the default city's prices at year 150), one", MoneyReform.zerosIn(50, at) == 1);
        assertTrue("a hundred times, two", MoneyReform.zerosIn(100, at) == 2);
        assertTrue("27,300 times (Random's worst at 150 years), four", MoneyReform.zerosIn(27_300, at) == 4);
        assertTrue("a figure that is not one, nothing",
                MoneyReform.zerosIn(Double.NaN, at) == 0 && MoneyReform.zerosIn(Double.POSITIVE_INFINITY, at) == 0);
        assertTrue("prices that fell, nothing: a unit is never multiplied up", MoneyReform.zerosIn(.05, at) == 0);
        assertTrue("between the dates, just under the early threshold, nothing", MoneyReform.zerosIn(Math.nextDown(early), early) == 0);
        assertTrue("...and at it, all three zeros", MoneyReform.zerosIn(early, early) == 3);

        MoneyReform r = new MoneyReform();
        Map<String, Double> levels = new LinkedHashMap<>();
        levels.put(Nations.DOLLAR, 50.0);
        levels.put("JPY", 9.0);
        levels.put("ZWN", 27_300.0);
        MoneyReform.Reform done = r.step(first, true, 1, levels);
        assertTrue("at a date, the dollar up fifty times drops one zero", r.zerosOf(Nations.DOLLAR) == 1 && r.usdUnit() == 10);
        assertTrue("...a money up nine times keeps its unit", r.zerosOf("JPY") == 0 && r.unit("JPY") == 1);
        assertTrue("...a money up 27,300 times drops four in one step", r.zerosOf("ZWN") == 4 && r.unit("ZWN") == 1e4);
        assertTrue("...and the record names the city's zeros and each money's", done != null && done.date()
                && done.cityZeros() == 1 && done.zeros().equals(Map.of(Nations.DOLLAR, 1, "ZWN", 4)));
        boolean between = true;
        for (Map.Entry<String, Double> e : levels.entrySet()) {
            double shown = e.getValue() / r.unit(e.getKey());
            between &= shown < at && (shown >= 1 || r.zerosOf(e.getKey()) == 0);
        }
        assertTrue("after it every money stands between one and ten times its founding", between);
        Map<String, Double> later = new LinkedHashMap<>();
        later.put(Nations.DOLLAR, 50.0 * 90);
        later.put("ZWN", 27_300.0 * 2_000);
        MoneyReform.Reform mid = r.step(first + 7, false, 0, later);
        assertTrue("between dates, the dollar at 450 in its new unit waits", r.zerosOf(Nations.DOLLAR) == 1);
        assertTrue("...and the money past a thousand in its new unit drops early: 5,460 times, three more",
                r.zerosOf("ZWN") == 7 && mid != null && !mid.date() && mid.zeros().equals(Map.of("ZWN", 3)));
        assertTrue("a month where nothing drops leaves no record", r.step(first + 8, false, 0, Map.of("JPY", 9.0)) == null
                && r.getLast() == mid);

        /* ----- 3. off ----- */
        out.println("\n--- off, nothing happens by itself ---");
        MoneyReform off = new MoneyReform();
        assertTrue("a new city has it on", off.isOn());
        off.setOn(false);
        assertTrue("off, a date drops nothing and records nothing",
                off.step(first, true, 1, levels) == null && off.zeros().isEmpty() && off.getLast() == null);

        /* ----- 4. shown and typed ----- */
        out.println("\n--- a figure shown and a figure typed are the same value ---");
        double usdPerYen = 1 / 150.0, localPerUsd = 2.5, yen = 1e9, usd = 4e6;
        MoneyReform u = new MoneyReform();
        u.step(first, true, 0, Map.of(Nations.DOLLAR, 50.0, "JPY", 700.0));
        close("the dollar's rate to itself stays one", u.shownRate(Nations.DOLLAR, 1), 1, 1e-12);
        close("a yen holding reads the same in US dollars", u.shownIn("JPY", yen) * u.shownUsdPer("JPY", usdPerYen),
                u.shownUsd(yen * usdPerYen), 1e-12);
        close("...and in the city's money", u.shownIn("JPY", yen) * u.shownLocalPer("JPY", usdPerYen * localPerUsd),
                yen * usdPerYen * localPerUsd, 1e-12);
        close("a dollar holding reads the same in the city's money", u.shownUsd(usd) * u.shownLocalPerUsd(localPerUsd),
                usd * localPerUsd, 1e-12);
        close("a rate to the dollar and the dollars a unit are inverses", u.shownRate("JPY", 1 / usdPerYen) * u.shownUsdPer("JPY", usdPerYen), 1, 1e-12);
        close("the yen's rate moves by the dollar's unit over its own", u.shownRate("JPY", 150), 150 * 10 / 100.0, 1e-12);
        close("a typed dollar figure is the shown one undone", u.typedUsd(u.shownUsd(usd)), usd, 1e-12);
        close("...a typed yen figure", u.typedIn("JPY", u.shownIn("JPY", yen)), yen, 1e-12);
        close("...a typed rate in the city's money a dollar", u.typedLocalPerUsd(u.shownLocalPerUsd(localPerUsd)), localPerUsd, 1e-12);
        close("...and a typed rate in the city's money a yen", u.typedLocalPer("JPY", u.shownLocalPer("JPY", .02)), .02, 1e-12);

        /* ----- 5. the real world ----- */
        realWorld();

        /* ----- 6. the save ----- */
        out.println("\n--- the save carries the switch and the zeros ---");
        MoneyReform back = new MoneyReform();
        back.restore(false, r.toSave());
        assertTrue("the zeros come back", back.zeros().equals(r.zeros()) && back.unit("ZWN") == r.unit("ZWN"));
        assertTrue("...and the switch", !back.isOn());
        back.restore(null, null);
        assertTrue("a save from before it: on, every money in founding units", back.isOn() && back.zeros().isEmpty());
        Map<String, Integer> bad = new TreeMap<>();
        bad.put("EUR", 0);
        bad.put("GBP", -2);
        back.restore(true, bad);
        assertTrue("...and a zero or a negative count is no unit", back.zeros().isEmpty());

        /* ----- 7. a page says today's units ----- */
        pageInTodaysUnits();
        yearBookUnits();
        playtestInFoundingMoney();
        ratesNeverNought();
        reformSites();
        playtestSites();
        twinWindow();
        foreignAlone();
        modelGates();
        pressGates();
        gateGuard();

        out.println();
        if (fails == 0) {
            out.println("MoneyReformCheck: all checks passed.");
        } else {
            out.println("MoneyReformCheck: " + fails + " FAIL(s)");
            System.exit(1);
        }
    }

    /**
     * A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the
     * model's over a hundred, the city's money a US$ a hundred times more, the vault in the city's money and its shares untouched, and the page's own
     * D$ = US$ x rate still holds. The model's figures do not move: the reform is the page's unit, not the vault.
     */
    static void pageInTodaysUnits() {
        out.println("\n--- a page says today's units: the vault's page after the dollar drops two zeros ---");
        Game g = new Game(GameFiles.scratch("money-reform-page"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
        } finally {
            System.setOut(was);
        }
        ForeignAccounts fx = g.getForeignAccounts();
        double reservesBefore = fx.getReservesUsd();
        VaultView before = VaultView.of(g);
        assertTrue("fixture: the founded city has a vault in US$ and a rate", before.worthUsd() > 0 && before.dollarsAUsd() > 0);
        MoneyReform.Reform done = g.getMoneyReform().step(g.getMonth() + 1, true, 0, Map.of(Nations.DOLLAR, 100.0));
        assertTrue("fixture: the dollar dropped two zeros", done != null && g.getMoneyReform().zerosOf(Nations.DOLLAR) == 2);
        VaultView after = VaultView.of(g);
        close("the vault in US$ is the model's over a hundred", after.worthUsd(), before.worthUsd() / 100, 1e-12);
        close("...the city's money a US$ a hundred times more", after.dollarsAUsd(), before.dollarsAUsd() * 100, 1e-12);
        close("...the vault in the city's money as it was", after.worthD(), before.worthD(), 1e-12);
        close("...and on the page, the city's money is still US$ times the rate", after.worthUsd() * after.dollarsAUsd(), after.worthD(), 1e-9);
        close("the model's vault did not move", fx.getReservesUsd(), reservesBefore, 0);
        boolean rows = before.rows().size() == after.rows().size();
        for (int i = 0; rows && i < after.rows().size(); i++) {
            VaultView.Row a = after.rows().get(i), b = before.rows().get(i);
            rows = Math.abs(a.worthUsd() - b.worthUsd() / 100) <= 1e-12 * Math.max(1, Math.abs(b.worthUsd())) && a.worthD() == b.worthD();
        }
        assertTrue("...and every row's US$ is the model's over a hundred, its city money as it was", rows);
        String parts = ham.citybuildersim.ui.MoneyBench.landParts(g.getMoneyReform(), 7.53, 1.14, 104, 5684);
        assertTrue("the land office's price in its parts: the founding's dollars in today's, the US index a ratio as it was (REV-CUR1 delta 2, 6)",
                parts.equals(ham.citybuildersim.ui.MoneyBench.landParts(new MoneyReform(), 7.53 / 100, 1.14, 104, 5684)) && parts.contains(" 1.14 US prices"));
    }

    /**
     * The year book's foreign series in today's units (REV-CUR1 15): a nation's money to the dollar moves when the dollar alone drops
     * zeros (it was left as it was unless the nation's own money had), and the US price level, a ratio of two prices in one money, never.
     */
    static void yearBookUnits() {
        out.println("\n--- the year book: a nation's rate moves when the dollar alone drops zeros, and the US price level never ---");
        MoneyReform r = new MoneyReform();
        MoneyReform.Reform done = r.step(2, true, 0, Map.of(Nations.DOLLAR, 100.0));
        assertTrue("fixture: the dollar alone dropped two zeros", done != null && r.zerosOf(Nations.DOLLAR) == 2 && r.zeros().size() == 1);
        double[] founding = { 1.25, 0.8 };
        double[] euro = YearBook.inTodaysUnits(HistorySave.worldRateKey("EUR"), founding, r);
        close("a nation's money to the dollar is a hundred times the founding's figure", euro[1], founding[1] * 100, 1e-12);
        close("the US price level is the same ratio", YearBook.inTodaysUnits("usPrices", founding, r)[1], founding[1], 0);
        close("...and the market's gap to fair and the months of cover are not moneys",
                YearBook.inTodaysUnits("fxMarket", founding, r)[1] + YearBook.inTodaysUnits("fxCover", founding, r)[1], 2 * founding[1], 0);
        close("...while the dollars themselves are a hundredth", YearBook.inTodaysUnits("reservesUsd", founding, r)[1], founding[1] / 100, 1e-12);
    }

    /**
     * A rate in the history never records as nought (REV-CUR1 3; EP1b's century file): four places from a tenth up, as before to the bit,
     * and RATE_DIGITS significant figures under it, so the early euro and yuan in today's money, a few hundred-thousandths, keep their
     * figures; the city's own on the founding money's grid at any unit the same.
     */
    static void ratesNeverNought() {
        out.println("\n--- a rate in the history keeps its figures at any size, and never records as nought ---");
        boolean same = true;
        for (double v : new double[] { 0.1, 0.7335616661, 1.25, 7.123456789, 1234.56789 }) same &= HistorySave.rate4(v) == Math.round(v * 10000.0) / 10000.0;
        assertTrue("from a tenth up a rate is kept to four places, as before, to the bit", same);
        double tiny = 0.0000347;
        close("a rate of a few hundred-thousandths keeps its four figures, not nought", HistorySave.rate4(tiny), tiny, 0);
        close("...and a few hundredths keeps four figures, not two", HistorySave.rate4(0.0123456), 0.01235, 0);
        close("the city's own rate on the founding grid, after a reform by a million, is its founding figure over the unit",
                HistorySave.rateOnGrid(tiny / 1e6, 1e6), tiny / 1e6, 1e-12);
        assertTrue("...and a rate of nought stays nought, a figure that is not a number is kept as nought",
                HistorySave.rate4(0) == 0 && HistorySave.rate4(Double.NaN) == 0);
    }

    /**
     * LongPlaytest's own floors and audit cents in founding money (REV-CUR1 4 and 11): its households' chain flags the same real gap
     * in either unit, where the cent and the floor under the move in today's money let a reformed city's gap a thousand times the
     * founding's pass; and its minimum borrowing is the same real sum.
     */
    static void playtestInFoundingMoney() {
        out.println("\n--- the playtest's floors and audit cents are founding money in every unit ---");
        double[] flagged = new double[2];
        double[] units = { 1, 1000 };
        for (int i = 0; i < units.length; i++) {
            double u = units[i], gap = 10 * MoneyAudit.CENT / u, moved = gap, close = 5_000 / u;
            LongPlaytest.findings.clear();
            LongPlaytest.chainLast = MoneyAudit.Households.NONE;
            LongPlaytest.chainActs = 0;
            LongPlaytest.chainOpen(100, new MoneyAudit.Households(100, close, close, 0, 0, 0, "", null), 1, u);
            LongPlaytest.chainOpen(101, new MoneyAudit.Households(101, close + gap, close + gap, moved, 0, 0, "", null), 1, u);
            flagged[i] = LongPlaytest.findings.containsKey("the households' open is not their last close") ? 1 : 0;
        }
        LongPlaytest.findings.clear();
        LongPlaytest.chainLast = MoneyAudit.Households.NONE;
        assertTrue("the households' chain flags a gap of ten founding cents at the founding unit", flagged[0] == 1);
        assertTrue("...and the same real gap after a reform by a thousand", flagged[1] == 1);
        Game g = new Game(GameFiles.scratch("money-reform-floors"));
        g.getDenomination().restore(new double[] { 1000, 1 });
        close("the playtest's minimum borrowing is the founding's sum in today's unit", LongPlaytest.founding(g, 5000 * PriceLevel.FACTOR) * 1000,
                5000 * PriceLevel.FACTOR, 1e-12);
    }

    /**
     * The reform's own sites, each on a line of its own (REV-CUR1 delta 2: 1, 3, 6, 7 and 12), each red with its site alone taken out: a
     * founded city reformed by a hundred, its treasury's advances, the smallest issue's floor, a burial's saving and the shed's points; then
     * the dollar's two zeros and a loan abroad written in today's dollars.
     */
    static void reformSites() {
        out.println("\n--- the reform's own sites, each on a line of its own ---");
        Game g = new Game(GameFiles.scratch("money-reform-sites"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
        } finally {
            System.setOut(was);
        }
        g.getDebtManager().setAdvances(1000);
        g.restoreConstructionShedding(g.getMonth(), 500);
        double minimum = g.minimumIssueSize(), burial = g.burialThreshold();
        assertTrue("fixture: the floor under the smallest issue binds in the founded city", minimum == Game.MINIMUM_ISSUE_FLOOR);
        // The third review's stored figures (REV-CUR1 delta 3, B and C) and the money's epoch (A).
        String sector = g.getSectors().businessServices().key();
        g.flowsForTest(sector, 300, 700);
        AuctionTally tally = g.getDebtManager().getAuctionTally();
        tally.restore(new double[] {3, 900, 1000, 0, 0, .002, 1, 0, 120, .05, .001, 1.5, 300, 400});
        int epoch = g.moneyEpoch();
        boolean[] ran = new boolean[1];
        assertTrue("fixture: an action drawn in this money runs", g.inMoneyOf(epoch, () -> ran[0] = true) && ran[0]);
        assertTrue("fixture: the reform by a hundred goes through", g.reformCurrencyForTest(100));
        close("the treasury's advances are a hundredth, which the port's freight reads", g.getDebtManager().getAdvances(), 10, 1e-12);
        close("the smallest issue is the founding's floor in today's unit", g.minimumIssueSize(), minimum / 100, 1e-12);
        close("...and a burial's month of saving, so the same households afford it", g.burialThreshold(), burial / 100, 1e-12);
        close("the shed's points of capacity are points, and stay", g.getConstructionShedPoints(), 500, 0);
        close("the month's subsidy to a sector is a hundredth, as the accounts' total beside it", g.getSubsidyPaid(sector), 3, 1e-12);
        close("...and the city's share of the repairs, as the budget's line", g.getCityMaintenancePaid(), 7, 1e-12);
        close("the auctions' faces sold and asked are a hundredth, so a later sale adds one money", tally.faceSold() + tally.faceAsked(), 19, 1e-12);
        close("...and the last sale's, its yields as they were", tally.lastAuction().sold() + tally.lastAuction().asked() + tally.lastAuction().stop(), 7.05, 1e-12);
        ran[0] = false;
        boolean refused = !g.inMoneyOf(epoch, () -> ran[0] = true) && !ran[0];
        refused &= !g.inMoneyOf(epoch, () -> ran[0] = true) && !ran[0];
        long told = g.getInbox().newestFirst().stream().filter(n -> n.getKey().equals(Inbox.MONEY_REFUSED) && !n.isResolved()).count();
        assertTrue("an action drawn before the reform is refused, twice, and nothing is done", refused);
        assertTrue("...the inbox says to enter it again, in one notice", told == 1);
        assertTrue("...and one drawn after it runs", g.inMoneyOf(g.moneyEpoch(), () -> ran[0] = true) && ran[0]);

        MoneyReform.Reform done = g.getMoneyReform().step(g.getMonth() + 1, true, 0, Map.of(Nations.DOLLAR, 100.0));
        assertTrue("fixture: the dollar dropped two zeros", done != null && g.getMoneyReform().zerosOf(Nations.DOLLAR) == 2);
        BorrowCheck.open(g);
        BorrowCheck.rich(g);
        double ask = 5_000 * PriceLevel.FACTOR, lot = BondMarket.fundingLot(g, "Term", "USD");
        DebtQuote q = g.quoteForeign("Term", ask, 20, lot);
        assertTrue("fixture: the loan abroad is quoted", !q.isEmpty() && q.faceValue() > 0);
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.handleForeignLogic("Term", ask, 20, lot, false);
        } finally {
            System.setOut(was);
        }
        DecisionLog.Entry said = g.getDecisions().last();
        String today = g.getCurrency().markedIn(ForeignAccounts.markOf(0, g.getCurrency()), g.getDecisions().amount(q.faceValue() / 100));
        assertTrue("a loan abroad is written in today's dollars, as its receipt is: " + today,
                said != null && said.label().startsWith("Borrowed " + today + " abroad"));
    }

    /**
     * The playtest's own founding-money sites, each through its function (REV-CUR1 delta 2, 12): a founded city reformed by a thousand,
     * where its rate to the dollar stands under the old flat cent, so a cent left in today's unit would floor it, and each floor and audit
     * cent is the founding's over the unit.
     */
    static void playtestSites() {
        out.println("\n--- the playtest's own sites, each on a line of its own ---");
        Game g = new Game(GameFiles.scratch("money-reform-playtest"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
        } finally {
            System.setOut(was);
        }
        assertTrue("fixture: the reform by a thousand goes through", g.reformCurrencyForTest(1000));
        double rate = LongPlaytest.fxRate(g);
        assertTrue("fixture: the rate to the dollar is under a flat cent and over the founding's cent in today's unit",
                rate < .01 && rate > .01 / 1000);
        close("a local sum in dollars is at the rate, never at a cent (the build's loan abroad, its quote, the cheap money's ask)",
                LongPlaytest.usdFor(g, 100), 100 / rate, 1e-12);
        close("...and dollars in local money at the rate (the cheap money at home)", LongPlaytest.localFor(g, 100), 100 * rate, 1e-12);
        close("the least borrowed for a build or the paving is the founding's in today's unit", LongPlaytest.borrowingFloor(g) * 1000,
                5000 * PriceLevel.FACTOR, 1e-12);
        close("...the forgiven debt the defaults' run notes", LongPlaytest.forgivenFloor(g) * 1000, 5000 * PriceLevel.FACTOR, 1e-12);
        close("...and the central bank's audit cent", LongPlaytest.auditCent(g) * 1000, .01, 1e-12);
        // The clamp (REV-CUR1 delta 3, D): the ensemble's loan abroad goes through these two, so a rate under the floor is floored there.
        double cent = .01 / 1000;
        g.getForeignAccounts().pinRate(cent / 10);
        assertTrue("fixture: the rate pinned under the founding's cent in today's unit", LongPlaytest.fxRate(g) < cent);
        close("a rate under the founding's cent in today's unit converts at the cent: the clamp, dollars", LongPlaytest.usdFor(g, 100), 100 / cent, 1e-12);
        close("...and local money", LongPlaytest.localFor(g, 100), 100 * cent, 1e-12);
    }

    /**
     * The twins' window (REV-CUR1 delta 3, D): made-up twin months, the reformed copy's money a hundredth from the date, parted by
     * twice the billionth in one month at a time. Every month LongPlaytest holds (to TWIN_RESIDUE_AT, the month it measured) is
     * flagged when they part; the year's last is the month a shorter window lets through.
     */
    static void foreignAlone() {
        out.println("\n--- another nation's drop moves no sum the city typed; one of the eight's does ---");
        assertTrue("the eight's zeros are what a sum was typed against, no other money's",
                MoneyReform.dealtIn(Map.of("ZWL", 4, "JPY", 2)).equals(Map.of("JPY", 2)));
        assertTrue("...a drop of another nation's money alone touches none the city deals in",
                !new MoneyReform.Reform(2, false, 0, Map.of("ZWL", 4)).touchesTheCity());
        assertTrue("...one of the eight's does, and the city's own",
                new MoneyReform.Reform(2, false, 0, Map.of("JPY", 4)).touchesTheCity() && new MoneyReform.Reform(2, true, 1, Map.of()).touchesTheCity());
        Game g = new Game(GameFiles.scratch("money-reform-foreign"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
            int epoch = g.moneyEpoch();
            g.reformTheMoneysNextMonthForTest(0, Map.of("ZWL", 1e4));
            g.simulateMonths(1);
            boolean dropped = g.getMoneyReform().zerosOf("ZWL") == 4, kept = g.moneyEpoch() == epoch;
            g.reformTheMoneysNextMonthForTest(0, Map.of("JPY", 1e4));
            g.simulateMonths(1);
            boolean yen = g.getMoneyReform().zerosOf("JPY") == 4, raised = g.moneyEpoch() == epoch + 1;
            System.setOut(was);
            assertTrue("fixture: another nation's money dropped four zeros", dropped);
            assertTrue("...and the money's epoch stayed, so a press drawn before it goes through", kept);
            assertTrue("fixture: the yen dropped four zeros", yen);
            assertTrue("...and the epoch rose by one, so a press drawn in the old yen is refused", raised);
        } finally {
            System.setOut(was);
        }
    }

    static void modelGates() {
        out.println("\n--- 13. every money-moving call a screen makes takes its sum as a draft: one drawn before a reform moves nothing (REV-CUR1 delta 4) ---");
        assertTrue("a draft's step keeps the older epoch of the two; a step from nothing takes its own; a step of nothing keeps the draft's",
                new MoneyDraft(5, 1).plus(1, 2).epoch() == 1 && MoneyDraft.NONE.plus(3, 2).epoch() == 2 && new MoneyDraft(5, 1).plus(0, 2).epoch() == 1);
        assertTrue("...and a draft stepped down to nothing is none", new MoneyDraft(5, 1).less(9, 2).equals(MoneyDraft.NONE));
        Game g = new Game(GameFiles.scratch("money-reform-gates"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
            g.setCashForTest(Math.max(g.getCash(), 1e7));
            g.fundPayIn(1e6);
            MoneyDraft old = g.draft(1_000);
            GapFunding.Quote bond = GapFunding.paper(g, GapFunding.Way.BOND, 1_000, GapFunding.defaultTerm(GapFunding.Way.BOND), Auction.Cap.DEFAULT);
            int epoch = g.moneyEpoch();
            g.reformCurrencyForTest(10);
            DebtManager d = g.getDebtManager();
            double cash = g.getCash(), free = g.fundCashFree(), principal = d.getAllPrincipal(), reserves = g.getForeignAccounts().getReservesUsd();
            int orders = g.getFund().getHandOrders().size();
            boolean gate = !g.current(old), now = g.current(g.draft(5)) && g.current(MoneyDraft.NONE) && g.current(new MoneyDraft(0, epoch));
            boolean told = g.getInbox().live(Inbox.MONEY_REFUSED) != null;
            double paidIn = g.fundPayIn(old), drawnOut = g.fundDrawOut(old);
            // The fund's doors as the ticket calls them, its gesture of today's money and its sum drawn in the old (REV-CUR1 delta 8, 1).
            boolean shares = g.fundBuyShares(g.moneyEpoch(), 0, old, Double.NaN), bonds = g.fundBuyBond(g.moneyEpoch(), 0, old, Double.NaN),
                    packages = g.fundBuyPackages(LoanPackage.Kind.values()[0], old);
            double bought = g.buyForeignCurrency(old, null), sold = g.sellForeignCurrency(old, null);
            Borrowing.Booked booked = Borrowing.issue(g, old, new Borrowing.Ask("Term", null, 10, 1_000, Auction.Cap.DEFAULT, false, false), null);
            // ...and one of today's money that is not the sum its ask was quoted for, or one cleared to nothing (REV-CUR1 delta 5, 7).
            Borrowing.Ask asked = new Borrowing.Ask("Term", null, 10, 1_000, Auction.Cap.DEFAULT, false, false);
            // The inbox told of the reform once already: each refusal counts, and the one line stands (REV-CUR1 delta 7, 10).
            long refusals = g.refusals();
            Borrowing.Booked other = Borrowing.issue(g, g.draft(2_000), asked, null);
            boolean otherTold = g.refusals() == refusals + 1 && g.getInbox().live(Inbox.MONEY_REFUSED) != null;
            Borrowing.Booked cleared = Borrowing.issue(g, MoneyDraft.NONE, asked, null);
            boolean clearedTold = g.refusals() == refusals + 2 && g.getInbox().live(Inbox.MONEY_REFUSED) != null;
            String issued = GapFunding.issue(g, bond, Auction.Cap.DEFAULT);
            boolean[] then = {false};
            boolean pair = GapFunding.issueThen(g, bond, Auction.Cap.DEFAULT, () -> then[0] = true);
            boolean moved = g.getCash() != cash || g.fundCashFree() != free || d.getAllPrincipal() != principal
                    || g.getForeignAccounts().getReservesUsd() != reserves || g.getFund().getHandOrders().size() != orders;
            Borrowing.Booked matched = Borrowing.issue(g, g.draft(1_000), asked, Borrowing.quote(g, asked));   // as the page quotes it now
            // A line the treasury can buy back, issued in today's money and let age, and its face asked in the old.
            GapFunding.issue(g, GapFunding.paper(g, GapFunding.Way.BOND, 1_000, GapFunding.defaultTerm(GapFunding.Way.BOND), Auction.Cap.DEFAULT), Auction.Cap.DEFAULT);
            g.simulateMonths(2);
            Debt line = null;
            for (BookDesk.Line l : g.bookDesk().lines()) {
                if (line == null && g.quoteBuybackAtRest(l.debt(), g.buybackOfferable(l.debt()), Double.NaN).takenFace() > 0) line = l.debt();
            }
            double before = d.getAllPrincipal();
            Buyback.Result back = line == null ? null : g.buyBack(line, new MoneyDraft(Math.min(old.amount(), g.buybackOfferable(line)), epoch), Double.NaN);
            double after = d.getAllPrincipal();
            Buyback.Result control = line == null ? null : g.buyBack(line, g.draft(g.buybackOfferable(line)), Double.NaN);
            System.setOut(was);
            assertTrue("fixture: the reform raised the money's epoch", g.moneyEpoch() == epoch + 1);
            assertTrue("current() refuses a sum drawn in the old money", gate);
            assertTrue("...passes one drawn now, and nothing, which is nothing in every money", now);
            assertTrue("...and the inbox says the money was reformed", told);
            assertTrue("the fund's pay in and draw out of an old sum move nothing (" + paidIn + ", " + drawnOut + ")", paidIn == 0 && drawnOut == 0);
            assertTrue("...nor do its share, bond and loan orders go in", !shares && !bonds && !packages);
            assertTrue("the vault buys and sells nothing for an old sum (" + bought + ", " + sold + ")", bought == 0 && sold == 0);
            assertTrue("Borrow's issue of an old sum books nothing, and says why", !booked.issued() && Borrowing.REFORMED.equals(booked.words()));
            assertTrue("...nor of today's money for another sum than its ask was quoted for (REV-CUR1 delta 5, 7)", !other.issued() && Borrowing.REFORMED.equals(other.words()) && otherTold);
            assertTrue("...nor of a draft cleared to nothing under an ask of a thousand", !cleared.issued() && clearedTold);
            assertTrue("fixture: the same ask with its own sum, drawn now, is booked", matched.issued());
            assertTrue("the funding quote struck before the reform issues nothing", issued == null);
            assertTrue("...and the pair (issue, then build or buy) runs neither", !pair && !then[0]);
            assertTrue("...and none of it moved the cash, the fund, the debt, the reserves or the orders", !moved);
            assertTrue("fixture: a line the treasury can buy back", line != null);
            assertTrue("a buyback of an old face takes nothing back", back != null && back.takenFace() == 0 && after == before);
            assertTrue("fixture: the same line, its face asked in today's money, is bought back", control != null && control.takenFace() > 0);
        } finally {
            System.setOut(was);
        }
    }

    /** The bank asking the treasury for capital, under its minimum and on its plan, with the treasury holding `share` of what it asks. */
    static double offer(Game g, double share) {
        Bank bank = g.getBank();
        // A branch and a loan book to ask capital against, where the town has neither (no branch is no bank: it asks nothing), or so small a
        // book that what it asks buys no lot of paper.
        if (bank.getBranches() <= 0 || bank.getWeightedBook() < 50_000) bank.refresh(Math.max(1, bank.getBranches()), 150_000, 0, 100_000, 0, 0);
        // A hair under its minimum by a liability it carries: its assets, and the minimum they set, as they stand.
        bank.setUnearnedDiscount(bank.getUnearnedDiscount() + bank.equity() - bank.minimumEquity() * .99);
        bank.setMonth(g.getMonth());
        bank.strikePayoutStance();
        g.getFund().noteOffered(g.getMonth());
        double size = g.preferredOfferSize();
        g.setCashForTest(size * share);
        return size;
    }

    static void pressGates() {
        out.println("\n--- 14. the bank's offer, the overdraft and the call take the money of their press: one taken before a reform moves nothing (REV-CUR1 delta 6, B) ---");
        Game g = new Game(GameFiles.scratch("money-reform-presses"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
            int old = g.moneyEpoch();
            g.reformCurrencyForTest(10);
            int now = g.moneyEpoch();
            DebtManager d = g.getDebtManager();
            // Each refused on its own, the offer standing and the treasury short of it.
            double size = offer(g, .5);
            boolean pending = g.isPreferredOfferPending() && size > 0 && g.preferredOfferShortBy() > 0;
            double cash = g.getCash(), principal = d.getAllPrincipal(), bank = g.getBank().getCash();
            g.getInbox().reset();
            boolean bond = g.fundPreferredOffer(old, true);
            boolean told = g.getInbox().live(Inbox.MONEY_REFUSED) != null;
            boolean bill = g.fundPreferredOffer(old, false);
            g.setCashForTest(size * 3);
            double cashed = g.getCash();
            boolean accept = g.acceptPreferredOffer(old);
            boolean offerMoved = g.getCash() != cashed || d.getAllPrincipal() != principal || g.getBank().getCash() != bank || !g.isPreferredOfferPending();
            g.setCashForTest(cash);
            boolean[] ordered = {false};
            int placed = g.onTheOverdraft(old, 1_000, () -> { ordered[0] = true; return 1; }, -1);
            g.setCashForTest(Math.max(cash, 1e7));
            DebtManager ledger = g.getDebtManager();
            ledger.strikeExpectations(ledger.getStruckInflation() + .015, ledger.getStruckExpected() + .015);
            Debt line = ledger.addCallableBond(1_000, 60, g.getMonth(), ledger.curve().parYield(60), g.getMonth());
            boolean callable = g.canCall(line);
            double callCash = g.getCash();
            double called = g.callLine(line, old);
            boolean lineStands = ledger.getDebt().contains(line) && g.getCash() == callCash;
            // ...and each, pressed in today's money, does what it says.
            offer(g, .5);
            boolean bondNow = g.fundPreferredOffer(now, true);
            offer(g, .5);
            boolean billNow = g.fundPreferredOffer(now, false);
            offer(g, 3);
            boolean acceptNow = g.acceptPreferredOffer(now);
            boolean[] orderedNow = {false};
            int placedNow = g.onTheOverdraft(now, 1_000, () -> { orderedNow[0] = true; return 1; }, -1);
            g.setCashForTest(Math.max(cash, 1e7));
            double calledNow = g.callLine(line, now);
            System.setOut(was);
            assertTrue("fixture: the bank asks for capital and the treasury is short of it", pending);
            assertTrue("the offer's Issue and accept on the bond, pressed before the reform, does nothing", !bond);
            assertTrue("...nor on the bill", !bill);
            assertTrue("...and the inbox says the money was reformed", told);
            assertTrue("the offer's Accept with the cash, pressed before the reform, buys nothing", !accept);
            assertTrue("...and none of the three moved the cash, the debt or the bank, or took the offer", !offerMoved);
            assertTrue("the overdraft, pressed before the reform, orders nothing (" + placed + ")", placed == -1 && !ordered[0]);
            assertTrue("fixture: a line callable now", callable);
            assertTrue("Call it, pressed before the reform, pays nothing (" + called + ")", called == 0 && lineStands);
            assertTrue("fixture: pressed in today's money, the offer's Issue and accept runs, on the bond", bondNow);
            assertTrue("fixture: ...on the bill", billNow);
            assertTrue("fixture: ...with the cash", acceptNow);
            assertTrue("fixture: ...the overdraft orders", placedNow == 1 && orderedNow[0]);
            assertTrue("fixture: ...and the call pays (" + calledNow + ")", calledNow > 0 && !ledger.getDebt().contains(line));
        } finally {
            System.setOut(was);
        }
    }

    /* ----- 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 9, 2026-12-15) -----
       Since delta 9 the pins are edges, read off the class files: every call a class outside the money classes makes into them (the checks
       aside, which drive the model from code; the benches are read) is on EDGES, at the end of this file, by its target's signature: a door, a read
       with why, or a bare form with why and the classes that make it. A call not there is red, whatever its name or annotation, so a new
       signature from a screen into the model is reviewed before it ships; so is a new class calling a bare form, or a screen calling one. */

    /** The money classes, and their nested ones: the city, Borrow's and the funding quote's issues, the bank, the exchange, the order book, the fund, an investor. */
    static final List<Class<?>> OWNERS = List.of(Game.class, Borrowing.class, GapFunding.class, Bank.class, Exchange.class, OrderBook.class,
            TreasuryFund.class, Investor.class);

    /** One pinned edge: its target's signature, a door, a read or a bare form, why, and for a bare form the classes that call it. */
    record Edge(String sig, String kind, String why, java.util.Set<String> callers) {
        boolean door() { return kind.equals("door"); }
        boolean bare() { return kind.equals("bare"); }
    }

    /** EDGES as edges by signature: a "= kind: why" line heads each group; a door's or a read's lines hold signatures, a bare form's one each, "sig : callers". */
    static Map<String, Edge> edges(List<String> twice) {
        Map<String, Edge> all = new LinkedHashMap<>();
        String kind = null, why = null;
        for (String line : EDGES.strip().split("\n")) {
            line = line.strip();
            if (line.startsWith("= ")) {
                kind = line.substring(2, line.indexOf(':'));
                why = line.substring(line.indexOf(':') + 2);
                continue;
            }
            List<Edge> es = new ArrayList<>();
            if (kind.equals("bare")) {
                int at = line.indexOf(" : ");
                es.add(new Edge(line.substring(0, at), kind, why, new java.util.TreeSet<>(List.of(line.substring(at + 3).split(" ")))));
            } else {
                for (String s : line.split(" ")) es.add(new Edge(s, kind, why, java.util.Set.of()));
            }
            for (Edge e : es) if (all.put(e.sig(), e) != null) twice.add(e.sig());
        }
        return all;
    }

    /** Every method, constructor and field of the owners and their nested classes, inherited public ones too, by its signature as EDGES names it. */
    static Map<String, java.lang.reflect.Member> members() {
        Map<String, java.lang.reflect.Member> all = new java.util.HashMap<>();
        List<Class<?>> classes = new ArrayList<>(OWNERS);
        for (int i = 0; i < classes.size(); i++) classes.addAll(List.of(classes.get(i).getDeclaredClasses()));
        for (Class<?> c : classes) {
            String owner = c.getName().substring(c.getPackageName().length() + 1).replace('$', '.');
            List<java.lang.reflect.Method> ms = new ArrayList<>(List.of(c.getMethods()));
            ms.addAll(List.of(c.getDeclaredMethods()));
            for (java.lang.reflect.Method m : ms) all.putIfAbsent(owner + "." + m.getName() + params(m.getParameterTypes()), m);
            for (java.lang.reflect.Constructor<?> k : c.getDeclaredConstructors()) all.put(owner + ".<init>" + params(k.getParameterTypes()), k);
            for (java.lang.reflect.Field f : c.getDeclaredFields()) all.put(owner + "." + f.getName(), f);
        }
        return all;
    }

    static String params(Class<?>[] ps) {
        StringBuilder s = new StringBuilder("(");
        for (int i = 0; i < ps.length; i++) s.append(i > 0 ? "," : "").append(ps[i].getSimpleName());
        return s.append(')').toString();
    }

    /** A call read off a class file, owner/name:descriptor (a field's owner/name=descriptor), as EDGES names it. */
    static String edgeSig(String ref) {
        boolean field = ref.contains("=") && !ref.contains(":");
        int dot = ref.lastIndexOf('.', field ? ref.indexOf('=') : ref.indexOf(':'));
        String owner = ref.substring(0, dot);
        owner = owner.substring(owner.lastIndexOf('/') + 1).replace('$', '.');
        if (field) return owner + "." + ref.substring(dot + 1, ref.indexOf('='));
        String desc = ref.substring(ref.indexOf(':') + 1);
        StringBuilder s = new StringBuilder(owner).append('.').append(ref, dot + 1, ref.indexOf(':')).append('(');
        int i = 1;
        while (desc.charAt(i) != ')') {
            int dims = 0;
            while (desc.charAt(i) == '[') { dims++; i++; }
            String t;
            if (desc.charAt(i) == 'L') {
                int e = desc.indexOf(';', i);
                t = desc.substring(i + 1, e);
                t = t.substring(Math.max(t.lastIndexOf('/'), t.lastIndexOf('$')) + 1);
                i = e + 1;
            } else {
                t = switch (desc.charAt(i)) {
                    case 'I' -> "int"; case 'J' -> "long"; case 'D' -> "double"; case 'F' -> "float"; case 'Z' -> "boolean";
                    case 'B' -> "byte"; case 'C' -> "char"; default -> "short";
                };
                i++;
            }
            s.append(s.charAt(s.length() - 1) == '(' ? "" : ",").append(t).append("[]".repeat(dims));
        }
        return s.append(')').toString();
    }

    /** Whether a class file's path (below the package) is one of the money classes or nested in one. */
    static boolean owned(String path) {
        if (path.contains("/")) return false;
        String outer = path.replace(".class", "").replaceAll("[$].*", "");
        for (Class<?> c : OWNERS) if (c.getSimpleName().equals(outer)) return true;
        return false;
    }

    static void gateGuard() throws Exception {
        out.println("\n--- 15. the gate: every call from outside the money classes into them is pinned, a door marked Gated, a read with why or a"
                + " bare form with why and its callers; each door refuses an epoch a reform has gone from, and no read moves money"
                + " (REV-CUR1 delta 7, 8, 9) ---");
        List<String> twice = new ArrayList<>();
        Map<String, Edge> pinned = edges(twice);
        Map<String, java.lang.reflect.Member> members = members();
        List<String> missing = new ArrayList<>(), unmarked = new ArrayList<>(), stray = new ArrayList<>();
        List<java.lang.reflect.Method> doors = new ArrayList<>();
        for (Edge e : pinned.values()) {
            java.lang.reflect.Member m = members.get(e.sig());
            if (m == null) { missing.add(e.sig()); continue; }
            boolean gated = m instanceof java.lang.reflect.Method x && x.isAnnotationPresent(Game.Gated.class);
            if (!e.door()) {
                if (gated) stray.add(e.sig() + " marked Gated, pinned a " + e.kind());
                continue;
            }
            boolean takes = false;
            if (m instanceof java.lang.reflect.Method x) {
                doors.add(x);
                for (Class<?> p : x.getParameterTypes()) takes |= p == int.class || p == MoneyDraft.class || p == GapFunding.Quote.class;
            }
            if (!gated || !takes) unmarked.add(e.sig());
        }
        for (Map.Entry<String, java.lang.reflect.Member> m : members.entrySet()) {
            if (m.getValue() instanceof java.lang.reflect.Method x && x.isAnnotationPresent(Game.Gated.class) && pinned.get(m.getKey()) == null) stray.add(m.getKey() + " marked Gated, not pinned");
        }
        java.util.Collections.sort(stray);
        assertTrue("every pinned edge is a member of its money class, each pinned once (" + pinned.size() + " pinned; missing " + missing
                + ", twice " + twice + ")", missing.isEmpty() && twice.isEmpty() && pinned.size() > 1_000);
        assertTrue("every door of the " + doors.size() + " is marked Gated and takes the epoch, a draft or a quote: one unmarked is red here ("
                + unmarked + ")", unmarked.isEmpty() && doors.size() > 30);
        assertTrue("every method marked Gated is a pinned door, and nothing else pinned is marked (" + stray + ")", stray.isEmpty());

        // Every class in the tree read off its class file, the money classes and the checks aside, the benches read too: each call it makes
        // into a money class is pinned, a door or a read for anyone, a bare form for the classes its line names; a field it reads or sets
        // there is final, or pinned the same way. No class in ui/ but a bench calls a check, so a check is no way round.
        List<String> unlisted = new ArrayList<>(), bare = new ArrayList<>(), routed = new ArrayList<>();
        java.util.Set<String> reached = new java.util.HashSet<>();
        int read = 0, screens = 0;
        for (Map.Entry<String, byte[]> c : classes("ham/citybuildersim/", true).entrySet()) {
            String path = c.getKey(), file = path.substring(path.lastIndexOf('/') + 1);
            String outer = file.replace(".class", "").replaceAll("[$].*", "");
            if (owned(path) || outer.endsWith("Check")) continue;
            boolean screen = path.startsWith("ui/");
            read++;
            if (screen) screens++;
            String by = (path.contains("/") ? path.substring(0, path.indexOf('/') + 1) : "") + outer;
            for (String ref : calls(c.getValue(), true)) {
                if (!ref.startsWith("ham/citybuildersim/")) continue;
                String target = ref.substring("ham/citybuildersim/".length(), ref.lastIndexOf('.', ref.contains(":") ? ref.indexOf(':') : ref.indexOf('=')));
                String targetOuter = target.substring(target.lastIndexOf('/') + 1).replaceAll("[$].*", "");
                if (screen && !bench(file) && targetOuter.endsWith("Check")) routed.add(by + " -> " + target);
                if (!owned(target + ".class")) continue;
                String sig = edgeSig(ref);
                Edge e = pinned.get(sig);
                if (e == null && members.get(sig) instanceof java.lang.reflect.Field f && java.lang.reflect.Modifier.isFinal(f.getModifiers())) continue;
                if (e == null) unlisted.add(by + " -> " + sig);
                else if (e.bare() && !e.callers().contains(by)) bare.add(by + " -> " + sig);
                else reached.add(sig);
            }
        }
        java.util.Collections.sort(unlisted);
        assertTrue("fixture: the tree's class files are read (" + read + "), the screens' among them (" + screens + "), making " + reached.size()
                + " of the " + pinned.size() + " pinned edges", read > 1_000 && screens > 100 && reached.size() > pinned.size() * 9 / 10);
        assertTrue("every call from outside the money classes into them is pinned (" + unlisted.size() + " not: " + unlisted + ")", unlisted.isEmpty());
        assertTrue("a bare form is called only by the classes its line names, never a screen unless named (" + bare + ")", bare.isEmpty());
        assertTrue("no class in ui/ but a bench calls a check, so none is a way round the list (" + new java.util.TreeSet<>(routed) + ")", routed.isEmpty());

        // Each door, handed an epoch a reform has gone from, or a draft or a quote drawn before it, is refused by the gate itself: nothing
        // moves, no gate is counted passed, and the inbox says so.
        Game g = new Game(GameFiles.scratch("money-reform-gate"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        List<String> through = new ArrayList<>(), moved = new ArrayList<>();
        boolean told, wrappers, zero, seesBank;
        int driven;
        try {
            g.run();
            GapFunding.Quote quote = GapFunding.paper(g, GapFunding.Way.BOND, 1_000, GapFunding.defaultTerm(GapFunding.Way.BOND), Auction.Cap.DEFAULT);
            g.reformCurrencyForTest(10);
            int now = g.moneyEpoch(), old = now - 1;
            g.getInbox().reset();
            for (java.lang.reflect.Method m : doors) {
                double[] before = g.moneyPrint();
                long refused = g.gatesRefused(), passed = g.gatesPassed();
                try {
                    m.invoke(java.lang.reflect.Modifier.isStatic(m.getModifiers()) ? null : g, staleArgs(m, old, now, g, quote));
                } catch (java.lang.reflect.InvocationTargetException e) {
                    through.add(sig(m) + " threw " + e.getCause());
                    continue;
                }
                if (g.gatesRefused() != refused + 1 || g.gatesPassed() != passed || !java.util.Arrays.equals(before, g.moneyPrint())) through.add(sig(m));
            }
            told = g.getInbox().all().stream().filter(n -> n.getKey().equals(Inbox.MONEY_REFUSED)).count() == 1;
            // ...and a press of the old money let go a month on, its line settled by then, is refused with no second line (REV-CUR1 delta 7, 10).
            g.simulateMonths(1);
            long refusals = g.refusals();
            double late = g.resolveBank(old);
            told &= late == 0 && g.refusals() == refusals + 1
                    && g.getInbox().all().stream().filter(n -> n.getKey().equals(Inbox.MONEY_REFUSED)).count() == 1;
            // ...and the screens' checks and wrappers count no gate, passed or refused: only a door does (REV-CUR1 delta 8, 3).
            long passed = g.gatesPassed(), refused = g.gatesRefused();
            wrappers = g.inMoneyOf(g.moneyEpoch(), () -> { }) && g.inToday(g.moneyEpoch()) && g.current(g.draft(5))
                    && !g.inMoneyOf(old, () -> { }) && !g.inToday(old) && !g.current(new MoneyDraft(5, old))
                    && g.gatesPassed() == passed && g.gatesRefused() == refused;
            // ...and a funding quote for nothing struck before the reform runs no purchase: its epoch is checked apart from its sum (delta 9, P2).
            boolean[] ran = new boolean[2];
            GapFunding.Quote none = new GapFunding.Quote(GapFunding.Way.OVERDRAFT, 0, 0, 0, 0, 0, null, old);
            long r0 = g.gatesRefused();
            zero = !GapFunding.issueThen(g, none, Auction.Cap.DEFAULT, () -> ran[0] = true) && !ran[0] && g.gatesRefused() == r0 + 1
                    && GapFunding.issueThen(g, new GapFunding.Quote(GapFunding.Way.OVERDRAFT, 0, 0, 0, 0, 0, null, now), Auction.Cap.DEFAULT,
                            () -> ran[1] = true) && ran[1];
            // Every read on the city, the bank, the exchange, the fund and the government's investor, the settings last, driven with plain
            // arguments: the window's money print does not move (what a read is pinned as, tried).
            driven = driveReads(g, pinned, members, moved);
            // ...and the print sees the bank's cash: a payment the bank makes moves it (REV-CUR1 delta 9).
            double[] before = g.moneyPrint();
            g.getBank().payWindowInterest(1);
            seesBank = !java.util.Arrays.equals(before, g.moneyPrint());
        } finally {
            System.setOut(was);
        }
        assertTrue("each of the " + doors.size() + " doors, in an epoch a reform has gone from, is refused by the gate and moves no money (" + through + ")",
                through.isEmpty());
        assertTrue("...and the inbox says the money was reformed, in one notice for them all, a month on too", told);
        assertTrue("the screens' checks and wrappers (current, inToday, inMoneyOf) count no gate, passed or refused: only a door does", wrappers);
        assertTrue("a funding quote for nothing, struck before a reform, runs no purchase and is counted refused; struck today, it runs", zero);
        assertTrue("each of the " + driven + " reads, driven with plain arguments, leaves the window's money print as it was (" + moved + ")",
                moved.isEmpty() && driven > 500);
        assertTrue("the window's money print sees the bank's cash: the bank paying its window's interest moves it", seesBank);
    }

    /** The pinned reads on the city, the bank, the exchange, the fund and the government's investor, run with plain arguments, the settings last; those that moved the print go in `moved`. How many ran. */
    static int driveReads(Game g, Map<String, Edge> pinned, Map<String, java.lang.reflect.Member> members, List<String> moved) {
        Map<Class<?>, Object> on = Map.of(Game.class, g, Bank.class, g.getBank(), Exchange.class, g.getExchange(), TreasuryFund.class, g.getFund(),
                Investor.class, g.getGovernmentInvestor());
        List<Edge> reads = new ArrayList<>();
        for (Edge e : pinned.values()) if (e.kind().equals("read") && !e.why().startsWith("the gate's own")) reads.add(e);
        reads.sort(java.util.Comparator.comparing(e -> e.why().startsWith("a setting")));
        int driven = 0;
        for (Edge e : reads) {
            if (!(members.get(e.sig()) instanceof java.lang.reflect.Method m)) continue;
            boolean statics = java.lang.reflect.Modifier.isStatic(m.getModifiers());
            Object at = statics ? null : on.get(m.getDeclaringClass());
            if (!statics && at == null) continue;
            double[] before = g.moneyPrint();
            try {
                m.setAccessible(true);
                m.invoke(at, plainArgs(m, g));
            } catch (ReflectiveOperationException | RuntimeException ex) {
                // a read refusing plain arguments moves nothing by refusing; the print says if it did
            }
            driven++;
            if (!java.util.Arrays.equals(before, g.moneyPrint())) moved.add(e.sig());
        }
        return driven;
    }

    /** Plain arguments for a read: nought, one, false, the US$, an enum's first, nothing empty, the city; null for the rest. */
    static Object[] plainArgs(java.lang.reflect.Method m, Game g) {
        Class<?>[] ps = m.getParameterTypes();
        Object[] a = new Object[ps.length];
        for (int i = 0; i < ps.length; i++) {
            Class<?> p = ps[i];
            if (p == int.class) a[i] = 0;
            else if (p == long.class) a[i] = 1L;
            else if (p == double.class) a[i] = 1.0;
            else if (p == boolean.class) a[i] = false;
            else if (p == String.class) a[i] = "USD";
            else if (p.isEnum()) a[i] = p.getEnumConstants()[0];
            else if (p == List.class) a[i] = List.of();
            else if (p == Map.class) a[i] = Map.of();
            else if (p.isArray()) a[i] = java.lang.reflect.Array.newInstance(p.getComponentType(), 0);
            else if (p == Game.class) a[i] = g;
        }
        return a;
    }

    /** A method as the pinned list names it: its owner's and its parameters' simple names. */
    static String sig(java.lang.reflect.Method m) {
        StringBuilder s = new StringBuilder(m.getDeclaringClass().getSimpleName()).append('.').append(m.getName()).append('(');
        Class<?>[] ps = m.getParameterTypes();
        for (int i = 0; i < ps.length; i++) s.append(i > 0 ? "," : "").append(ps[i].getSimpleName());
        return s.append(')').toString();
    }

    /**
     * Arguments for a door: its first int, the epoch, `stale` (else its draft's, or its quote's, struck before the reform); the rest plain,
     * never read by a gate that refuses. What it would run after the gate moves the cash, so a door that let it through is seen.
     */
    static Object[] staleArgs(java.lang.reflect.Method m, int stale, int now, Game g, GapFunding.Quote quote) {
        Class<?>[] ps = m.getParameterTypes();
        int epochAt = -1;
        for (int i = 0; i < ps.length && epochAt < 0; i++) if (ps[i] == int.class) epochAt = i;
        Object[] a = new Object[ps.length];
        for (int i = 0; i < ps.length; i++) {
            Class<?> p = ps[i];
            if (i == epochAt) a[i] = stale;
            else if (p == int.class) a[i] = 0;
            else if (p == long.class) a[i] = 1L;
            else if (p == double.class) a[i] = 1.0;
            else if (p == boolean.class) a[i] = true;
            else if (p == String.class) a[i] = "USD";
            else if (p == MoneyDraft.class) a[i] = new MoneyDraft(1, epochAt < 0 ? stale : now);
            else if (p == List.class) a[i] = List.of();
            else if (p == Game.class) a[i] = g;
            else if (p == GapFunding.Quote.class) a[i] = quote;
            else if (p == Auction.Cap.class) a[i] = Auction.Cap.DEFAULT;
            else if (p == Borrowing.Ask.class) a[i] = new Borrowing.Ask("Term", null, 10, 1, Auction.Cap.DEFAULT, false, false);
            else if (p == Runnable.class) a[i] = (Runnable) () -> g.setCashForTest(g.getCash() + 1);
            else if (p == java.util.function.Supplier.class) a[i] = (java.util.function.Supplier<Object>) () -> { g.setCashForTest(g.getCash() + 1); return null; };
        }
        return a;
    }

    /** A method's descriptor, as a class file names it. */
    static String descriptor(java.lang.reflect.Method m) {
        StringBuilder s = new StringBuilder("(");
        for (Class<?> p : m.getParameterTypes()) s.append(descriptor(p));
        return s.append(')').append(descriptor(m.getReturnType())).toString();
    }

    static String descriptor(Class<?> c) {
        if (c.isArray()) return "[" + descriptor(c.getComponentType());
        if (!c.isPrimitive()) return "L" + c.getName().replace('.', '/') + ";";
        return switch (c.getName()) {
            case "int" -> "I"; case "long" -> "J"; case "double" -> "D"; case "float" -> "F"; case "boolean" -> "Z";
            case "byte" -> "B"; case "char" -> "C"; case "short" -> "S"; default -> "V";
        };
    }

    /** The class files under `dir` by their path below it, listed in the classes' folder or their jar and read as loaded; `deep`, its packages' too. */
    static java.util.Map<String, byte[]> classes(String dir, boolean deep) throws Exception {
        java.util.Map<String, byte[]> found = new java.util.TreeMap<>();
        Path at = Path.of(MoneyReformCheck.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if (java.nio.file.Files.isDirectory(at)) {
            Path root = at.resolve(dir);
            try (java.util.stream.Stream<Path> files = deep ? java.nio.file.Files.walk(root) : java.nio.file.Files.list(root)) {
                for (Path f : (Iterable<Path>) files::iterator) {
                    String n = root.relativize(f).toString().replace('\\', '/');
                    if (n.endsWith(".class")) found.put(n, loaded(dir + n));
                }
            }
        } else {
            try (java.util.jar.JarFile jar = new java.util.jar.JarFile(at.toFile())) {
                for (java.util.jar.JarEntry e : java.util.Collections.list(jar.entries())) {
                    String n = e.getName();
                    if (n.startsWith(dir) && n.endsWith(".class") && (deep || n.indexOf('/', dir.length()) < 0)) found.put(n.substring(dir.length()), loaded(n));
                }
            }
        }
        return found;
    }

    /** A class file as the class loader finds it, the first on the class path: what runs, not what sits beside this check. */
    private static byte[] loaded(String resource) throws java.io.IOException {
        try (java.io.InputStream in = MoneyReformCheck.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new java.io.IOException("no " + resource);
            return in.readAllBytes();
        }
    }

    private static boolean bench(String classFile) {
        String outer = classFile.replace(".class", "");
        int inner = outer.indexOf('$');
        return (inner < 0 ? outer : outer.substring(0, inner)).endsWith("Bench");
    }

    /** The methods a class file calls, owner.name:descriptor, read off its constant pool; with `fields`, the fields it reads or sets too, owner.name=descriptor. */
    static List<String> calls(byte[] classFile, boolean fields) throws java.io.IOException {
        java.io.DataInputStream in = new java.io.DataInputStream(new java.io.ByteArrayInputStream(classFile));
        in.readInt();
        in.readUnsignedShort();
        in.readUnsignedShort();
        int n = in.readUnsignedShort();
        Object[] pool = new Object[n];
        int[] tag = new int[n];
        for (int i = 1; i < n; i++) {
            int t = in.readUnsignedByte();
            tag[i] = t;
            switch (t) {
                case 1 -> pool[i] = in.readUTF();
                case 3, 4 -> in.readInt();
                case 5, 6 -> { in.readLong(); i++; }
                case 7, 8, 16, 19, 20 -> pool[i] = new int[] { in.readUnsignedShort() };
                case 9, 10, 11, 12, 17, 18 -> pool[i] = new int[] { in.readUnsignedShort(), in.readUnsignedShort() };
                case 15 -> { in.readUnsignedByte(); pool[i] = new int[] { in.readUnsignedShort() }; }
                default -> throw new java.io.IOException("a constant tagged " + t);
            }
        }
        List<String> out = new ArrayList<>();
        for (int i = 1; i < n; i++) {
            if (tag[i] != 10 && tag[i] != 11 && !(fields && tag[i] == 9)) continue;
            int[] ref = (int[]) pool[i], nameType = (int[]) pool[ref[1]];
            out.add(pool[((int[]) pool[ref[0]])[0]] + "." + pool[nameType[0]] + (tag[i] == 9 ? "=" : ":") + pool[nameType[1]]);
        }
        return out;
    }

    static void twinWindow() {
        out.println("\n--- the twins' window: every month the playtest holds is flagged when they part ---");
        int saved = 1799, date = 1801, n = LongPlaytest.TWIN_MONTHS, last = saved + n, money = LongPlaytest.TWIN_MONEY_FROM;
        double[][] off = new double[n][], on = new double[n][];
        for (int k = 0; k < n; k++) {
            double unit = saved + 1 + k >= date ? 100 : 1;
            off[k] = new double[] {1, 1000, 1.5, 0, 500, 600};
            on[k] = new double[] {unit, 1000, 1.5, 0, 500 / unit, 600 / unit};
        }
        assertTrue("fixture: the same city in both units parts in no month", LongPlaytest.twinsPartedWhileHeld(on, off, saved, date).isEmpty());
        double held = on[n - 1][money];
        on[n - 1][money] = held * (1 + 2 * LongPlaytest.TWIN_HELD_TO);
        assertTrue("twins parted by twice the billionth in the year's last month are flagged there, m" + last,
                LongPlaytest.twinsPartedWhileHeld(on, off, saved, date).equals(java.util.List.of(last)));
        on[n - 1][money] = held;
        on[date - saved - 1][1] += 1;
        assertTrue("...and by one person in the date's month, there", LongPlaytest.twinsPartedWhileHeld(on, off, saved, date).equals(java.util.List.of(date)));
    }

    /** Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. */
    static void realWorld() throws Exception {
        out.println("\n--- on the real world: how often, and every money under ten times its founding after a date ---");
        Path file = WorldData.locate();
        if (file == null) {
            out.println("world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>): the real world did not run");
            return;
        }
        int months = 2 * MoneyReform.EVERY_MONTHS + 1;
        for (Nations.Path path : Nations.Path.values()) {
            for (long seed : path == Nations.Path.RANDOM ? new long[] { 48213, 7, 99 } : new long[] { 48213 }) {
                WorldMoneys m;
                try (WorldData d = WorldData.open(file)) { m = new WorldMoneys(d, new Nations(d, path, seed), null); }
                MoneyReform r = new MoneyReform();
                Map<Integer, Integer> atDate = new TreeMap<>();
                Map<String, Integer> earlyBy = new TreeMap<>();
                boolean under = true, neverDown = true;
                String worst = "";
                int worstZeros = 0, firstEarly = 0;
                Map<String, Integer> before = new TreeMap<>();
                for (int t = 1; t < months; t++) {
                    m.step(t, null);
                    int coming = t + 2;      // the game's month t + 1 has ended; the next one starts
                    boolean date = MoneyReform.isDate(coming);
                    double us = m.usPriceLevel(t);
                    Map<String, Double> levels = new LinkedHashMap<>();
                    for (String c : m.codes()) {
                        double rate = m.rate(c), start = m.rateAtStart(c);
                        if (rate > 0 && start > 0 && Double.isFinite(rate / start)) levels.put(c, rate / start * us);
                    }
                    before.clear();
                    before.putAll(r.zeros());
                    MoneyReform.Reform done = r.step(coming, date, 0, levels);
                    for (String c : before.keySet()) neverDown &= r.zerosOf(c) >= before.get(c);
                    if (done == null) continue;
                    if (date) {
                        atDate.put(CityCalendar.yearOf(coming), done.zeros().size());
                        for (Map.Entry<String, Double> e : levels.entrySet()) under &= e.getValue() / r.unit(e.getKey()) < MoneyReform.DATE_AT;
                    } else {
                        if (firstEarly == 0) firstEarly = CityCalendar.yearOf(coming);
                        done.zeros().forEach((c, z) -> earlyBy.merge(c, z, Integer::sum));
                    }
                    for (Map.Entry<String, Integer> e : done.zeros().entrySet())
                        if (e.getValue() > worstZeros) { worstZeros = e.getValue(); worst = e.getKey() + " " + CityCalendar.yearOf(coming); }
                }
                out.printf("   %s seed %d: %d moneys; reformed at the dates %s; early, %d moneys %s (first %s); the most zeros at once %d (%s)%n",
                        path, seed, m.codes().size(), atDate, earlyBy.size(), earlyBy, firstEarly == 0 ? "none" : firstEarly, worstZeros, worst);
                String which = path + (path == Nations.Path.RANDOM ? " seed " + seed : "");
                assertTrue(which + ": both dates came, and each reformed some money", atDate.size() == 2 && atDate.values().stream().allMatch(n -> n > 0));
                assertTrue(which + ": after each date every money stands under ten times its founding", under);
                assertTrue(which + ": no money's unit ever went back", neverDown);
                if (path == Nations.Path.HISTORICAL && m.codes().contains("ZWN"))
                    assertTrue("Historical: the Zimbabwe dollar's hyperinflation reforms it early, as Zimbabwe did (2006, 2008, 2009)",
                            earlyBy.getOrDefault("ZWN", 0) >= 3);
            }
        }
    }

    /* ----- 15's list: every call from outside the money classes into them, by its target (REV-CUR1 delta 9, 2026-12-15) -----
       Read off the class files and classed by hand. A door or a read is anyone's; a bare form's line names the classes that call it.
       A new call into the money classes from outside them is red in section 15 until it is here, with why. */

    /** Every pinned edge, grouped by why: "= kind: why", then a door's or a read's signatures, or a bare form's "signature : its callers". */
    static final String EDGES = """
            = door: a door (Game.Gated): takes the gesture's epoch, a draft or a quote, and the gate refuses one a reform has gone from; every method marked Gated is here, called from outside or not, so the stale drive reaches it
            Game.handleForeignForCash(int,String,String,double,int,double,boolean)
            Borrowing.issue(Game,MoneyDraft,Ask,DebtQuote) Game.acceptPreferredOffer(int)
            Game.buildStack(int,BuildingsTemplate,long,boolean) Game.buyBack(Debt,MoneyDraft,double)
            Game.buyForeignCurrency(MoneyDraft,String) Game.buyLandParcels(int,List) Game.buyOutAndDemolish(int,BuildingsTemplate,long)
            Game.callLine(Debt,int) Game.defaultOnForeignDebt(int,String) Game.demolish(int,BuildingsTemplate,long)
            Game.demolishShell(int,int) Game.fitForCity(int,BuildingsTemplate,String) Game.fundBuyBond(int,int,MoneyDraft,double)
            Game.fundBuyPackages(Kind,MoneyDraft) Game.fundBuyShares(int,int,MoneyDraft,double) Game.fundCancelOrder(int,int)
            Game.fundCancelPackages(int,Kind) Game.fundDrawOut(MoneyDraft) Game.fundPayIn(MoneyDraft) Game.fundPreferredOffer(int,boolean)
            Game.fundSellBond(int,int,double,double) Game.fundSellShares(int,int,double,double) Game.handSiteAbroad(int,String)
            Game.handleForeignForCash(int,String,double,int,double,boolean) Game.onTheOverdraft(int,double,Supplier,Object)
            Game.paveRoads(int,long) Game.reformCurrency(double,int) Game.resolveBank(int) Game.restartShell(int,int)
            Game.sellForeignCurrency(MoneyDraft,String) GapFunding.issue(Game,Quote,Cap) GapFunding.issueThen(Game,Quote,Cap,Runnable)
            = read: the gate's own checks, drafts and counts: they move nothing and count no gate (the wrappers' line below drives them)
            Game.afterReform(double,double) Game.current(MoneyDraft[]) Game.draft(double) Game.gatesPassed() Game.inMoneyOf(int,Runnable)
            Game.inToday(int) Game.moneyEpoch() Game.moneyPrint() Game.moneyRefused()
            = read: a figure, a list or a part of the model, returned: nothing moves
            Bank.stableDeskRoom() Game.operatingSurplusOverLastYear()
            Bank.adequateCapitalMonths() Bank.bindingMinimum() Bank.bindingRatio() Bank.bindingTarget() Bank.bindingTop()
            Bank.branchHoldReason(double) Bank.branchOpenReason(double) Bank.businessLoanToAssets() Bank.buybacksOverYear() Bank.capacity()
            Bank.capitalBound() Bank.capitalCharge(double,int,double) Bank.capitalLimit() Bank.capitalMinimum()
            Bank.capitalPerDollar(double,String) Bank.capitalRatio() Bank.capitalTarget() Bank.capitalTop()
            Bank.cardAccess(double,PayTier,double,double) Bank.cardAllowance(double,double) Bank.cardRate(double)
            Bank.cardRate(double,CreditRules) Bank.carryRate(double) Bank.cashReserves() Bank.concentrationCharge(double,int,String)
            Bank.concentrationPerDollar(String) Bank.costShareOverYear() Bank.credit() Bank.customersForAnother(double)
            Bank.customersPerBranch() Bank.depositFunding() Bank.depositInterest() Bank.depositRate() Bank.depositRateAt(double)
            Bank.depositsGathered() Bank.dividendsOverYear() Bank.equity() Bank.equityMovement() Bank.equitySplitAddsUp()
            Bank.equitySplitResidual() Bank.expectedLossRate() Bank.exposure() Bank.feeIncome() Bank.feesPerBranch()
            Bank.feesPerBranchWithAnother(double) Bank.feesWouldCoverAnother(double) Bank.foreignShare() Bank.fundingLimit()
            Bank.fundsTransferPrice(double,int) Bank.getAccountFees() Bank.getAllowance() Bank.getAllowanceUsed() Bank.getBailoutsLifetime()
            Bank.getBondBook() Bank.getBondFace() Bank.getBondGains() Bank.getBook() Bank.getBooksWatched() Bank.getBranches()
            Bank.getCapitalFromHome() Bank.getCapitalInjected() Bank.getCardBook() Bank.getCarryBook() Bank.getCarryInterest()
            Bank.getCarryLent() Bank.getCarryRepaid() Bank.getCash() Bank.getCityBook() Bank.getConcentrationAddOn()
            Bank.getConcentrationExposure() Bank.getConcentrationHerfindahl() Bank.getConcentrationWeighted() Bank.getCustomers()
            Bank.getDepositInterestToForeign() Bank.getDepositInterestToHouseholds() Bank.getDepositInterestToSectors() Bank.getDeposits()
            Bank.getDividendsPaid() Bank.getExposure(String) Bank.getFailures() Bank.getForeignDeposits() Bank.getForeignFundingCost()
            Bank.getForeignWholesale() Bank.getForeignWholesaleIn() Bank.getForeignWholesaleOut() Bank.getFoundingSettlement()
            Bank.getFundingCost() Bank.getHomeInterest() Bank.getHomeLent() Bank.getHomeMortgageBook() Bank.getHomeRepaid()
            Bank.getHomeWrittenOff() Bank.getHotMoneyIn() Bank.getHotMoneyOut() Bank.getHouseholdAllowance() Bank.getHouseholdBook()
            Bank.getHouseholdDeposits() Bank.getHouseholdStage() Bank.getHouseholdWatchedDebt() Bank.getInsuredHomeMortgageBook()
            Bank.getInterestEarned() Bank.getInterestFromBonds() Bank.getInterestFromHouseholds() Bank.getInterimToSector(int)
            Bank.getInternalInterest() Bank.getLentToHouseholds() Bank.getLoanFeesOwed() Bank.getLoansToSector(int) Bank.getMarkChange()
            Bank.getMortgageBook() Bank.getNetIncome() Bank.getOpeningAllowance() Bank.getOpeningEquity() Bank.getOperatingCost()
            Bank.getPackageGains() Bank.getPaidInPerBranch() Bank.getPaperBoughtFromHouseholds() Bank.getPaperGains()
            Bank.getPassedInterest() Bank.getPassedLosses() Bank.getPayoutExcess() Bank.getPayoutOverTarget() Bank.getPayoutProfit()
            Bank.getPayroll() Bank.getPlacementIncome() Bank.getPreferred() Bank.getPreferredArrears() Bank.getPreferredDividendsLifetime()
            Bank.getPreferredRedeemedLifetime() Bank.getProfitLastMonth() Bank.getProvisionCharge() Bank.getRepaidByHouseholds()
            Bank.getRepaymentRaisedLifetime() Bank.getRepaymentShortLifetime() Bank.getResolutionLoss() Bank.getResolutionLossThisMonth()
            Bank.getSectorAllowance() Bank.getSectorAllowance(String) Bank.getSectorBook() Bank.getSectorDeposits() Bank.getSectorsWatched()
            Bank.getSecurities() Bank.getServicingFees() Bank.getSharesBoughtBack() Bank.getSharesIssued() Bank.getShortfallLifetime()
            Bank.getShortfallThisMonth() Bank.getStage(String) Bank.getStageTwoShare(String) Bank.getTaxPaid() Bank.getTradingIncome()
            Bank.getUncoveredMonths() Bank.getUnderwritingFees() Bank.getUpkeep() Bank.getWarrantsBoughtBackLifetime()
            Bank.getWeightedBook() Bank.getWindowFundingCost() Bank.getWindowOutstanding() Bank.getWorstLossRate() Bank.getWriteOffs()
            Bank.getWriteOffsBeyondAllowance() Bank.getWrittenOff(String) Bank.headroom() Bank.homeMortgageRate(double,boolean)
            Bank.homeRoom() Bank.hotFundingShare() Bank.householdRate(double) Bank.inConsentPeriod() Bank.insuredMortgageRate(double)
            Bank.isDepositPayoutHeld() Bank.isInsolvent() Bank.isMonthKnown() Bank.isUnderMinimum() Bank.knowsEquitySplit()
            Bank.knowsLastMonth() Bank.knowsYearAgo() Bank.ladder(double) Bank.largeExposures() Bank.lastMonth(Line) Bank.laterBranchCost()
            Bank.lendingGrowthLimit() Bank.lendingLimit() Bank.lendingRate(double) Bank.lendingStance() Bank.lendsOnlyToKeepBorrowersGoing()
            Bank.leverageBinds() Bank.leverageHeadroom() Bank.leverageMinimum() Bank.leverageRatio() Bank.leverageTarget()
            Bank.leverageTop() Bank.liabilitiesAndEquity() Bank.loanRate(double,int,double) Bank.localDeposits() Bank.maturityWeight(double)
            Bank.minimumEquity() Bank.minimumShare(double,double) Bank.monthsInYear() Bank.mortgageLoanToCost() Bank.netInterestIncome()
            Bank.netInterestMargin() Bank.netInterestMarginOverYear() Bank.onCapitalPlan() Bank.operatingExpenses() Bank.overYear(Line)
            Bank.packages() Bank.paidInCapital() Bank.payoutDecision() Bank.payoutStance() Bank.preferredOfferCapped()
            Bank.preferredOfferShortOfTarget() Bank.preferredOutstanding() Bank.prime(double) Bank.projectHeadroom()
            Bank.projectLeverageHeadroom() Bank.provisionRateOverYear() Bank.provisions() Bank.recapitalisationNeeded()
            Bank.requiredReturn() Bank.resolutionExitEquity() Bank.retainedEarnings() Bank.returnOnEquity() Bank.returnOnEquityOverYear()
            Bank.rules() Bank.runningCostRate() Bank.settledProjectHeadroom() Bank.sheet(Sheet) Bank.sheetAddsUp() Bank.sheetResidual()
            Bank.spareCapital() Bank.status() Bank.strain() Bank.targetEquity() Bank.targetReason() Bank.thisMonth(Line) Bank.totalAssets()
            Bank.trailingLossRate() Bank.wantsBranch() Bank.wantsBranch(double) Bank.warrantSharesOut() Bank.weightTable()
            Bank.wholesaleFunding() Bank.wholesaleOffer() Bank.windowCollateral() Bank.windowShare() Bank.windowSpread() Bank.yearAgo(Sheet)
            Bank.yearAgoInterimToSector(int) Bank.yearAgoLiabilitiesAndEquity() Bank.yearAgoLoansToSector(int) Bank.yearAgoResidual()
            Bank.yearAgoSheetAddsUp() Exchange.bestAsk(int) Exchange.bestAskOf(int,String) Exchange.bestBid(int)
            Exchange.bestBidOf(int,String) Exchange.bookOf(int) Exchange.cityMark(int) Exchange.deskBookShare(Equity)
            Exchange.deskBoughtFromAbroad() Exchange.deskBoughtFromHouseholds() Exchange.deskExcessOnOffer() Exchange.deskExcessOnOffer(int)
            Exchange.deskPositionShare(Equity,int) Exchange.deskResting(int,Side) Exchange.deskSoldAbroad() Exchange.deskSoldToHouseholds()
            Exchange.expectedReturn(int,double) Exchange.fair(int) Exchange.fairPerFoundingShare(int) Exchange.fairSpare(int)
            Exchange.fundCouldHold(Equity,TreasuryFund,int,double) Exchange.fundRoom(Equity,TreasuryFund,int) Exchange.getBoughtFromAbroad()
            Exchange.getBoughtFromHouseholds() Exchange.getBuybackAbroad() Exchange.getBuybackBudget(int) Exchange.getBuybackToDesk()
            Exchange.getBuybackToHouseholds() Exchange.getEmigrantsPaid() Exchange.getFundBoughtAbroad()
            Exchange.getFundBoughtFromHouseholds() Exchange.getFundSoldAbroad() Exchange.getFundSoldToHouseholds()
            Exchange.getHouseholdsBoughtAbroad() Exchange.getHouseholdsSoldAbroad() Exchange.getLastDeskBound(int)
            Exchange.getLendingFeeToCells() Exchange.getLendingFeeToFund() Exchange.getLifeBetweenHouseholds()
            Exchange.getLifeBetweenHouseholdsTrades() Exchange.getLifeDeskBound(int) Exchange.getLifeEmigrantsOffered()
            Exchange.getLifeEmigrantsPaid() Exchange.getLifeExcessOffered() Exchange.getLifeExcessSold() Exchange.getLifeFilledSellBy(int)
            Exchange.getLifeFilledValue() Exchange.getLifeLendingFees() Exchange.getLifeMarginCalls() Exchange.getLifePostedSellBy(int)
            Exchange.getLifePostedSellValue() Exchange.getLifeRebalanceSold() Exchange.getLifeRecalls() Exchange.getLifeSellsPosted()
            Exchange.getLifeSellsWaited() Exchange.getLifeShortAsks() Exchange.getLifeShortCovered() Exchange.getLifeShortCoveredValue()
            Exchange.getLifeShortMonths() Exchange.getLifeShortSold() Exchange.getLifeShortSoldValue() Exchange.getLifeTrades()
            Exchange.getLifeTurnover() Exchange.getShortClosedForNothing() Exchange.getSoldAbroad() Exchange.getSoldToHouseholds()
            Exchange.getSplit(int) Exchange.getSplitFactor(int) Exchange.getVolume(int) Exchange.getWorldSharesWiped()
            Exchange.hasTraded(int) Exchange.isFund(String) Exchange.isOpen() Exchange.lastTrade(int) Exchange.lendingRateOf(int)
            Exchange.lentByCells(int) Exchange.lentByFund(int) Exchange.mark(int) Exchange.markedAtFair(int) Exchange.marketCap(Equity,int)
            Exchange.marketValueOfHouseholds(Equity,HouseholdBalance) Exchange.price(int) Exchange.pricePerFoundingShare(int)
            Exchange.shortInterest(int) Exchange.shortShares(int) Exchange.yieldAt(Equity,int,double) Game.auctionBidders()
            Game.auctionBidders(int) Game.auctionBidders(int,double) Game.bankRecapitalisationNeeded() Game.bankResolutionAdvance()
            Game.basketYear() Game.boats(List) Game.bookDesk() Game.bookLine(Debt) Game.bridgeChoices(BuildingsTemplate)
            Game.bridgeLandmass(BuildingsTemplate) Game.bridgeSpan(BuildingsTemplate,int) Game.bridgeSurvey(BuildingsTemplate)
            Game.buysOnMortgage(String,BuildingsTemplate) Game.canAffordLandParcels(List) Game.canAffordParcel(LandParcel)
            Game.canCall(Debt) Game.canReformCurrency() Game.canResolveBank()
            Game.carriesItsWholeCost(String,BuildingsTemplate,long,double,double) Game.cashShortfall() Game.cityBalance()
            Game.cityStakeInBank() Game.claimsOn(Resource) Game.committedFor(BuildingsTemplate) Game.committedOn(Resource)
            Game.committedOn(Resource,FieldType) Game.debtExchangeSinceFounding() Game.debtExchangeThisYearSoFar()
            Game.demolishHeldBack(BuildingsTemplate) Game.demolishable(BuildingsTemplate) Game.discretionaryRoom() Game.dollarsPer2015Usd()
            Game.financingOf(String,BuildingsTemplate) Game.foreignWindowOpen() Game.foreignWindowReason() Game.foundedUnfitted()
            Game.foundingFaculty() Game.freeGroundFor(BuildingsTemplate) Game.fundBondsValue() Game.fundCashFree() Game.fundEquityShare()
            Game.fundIdleCash() Game.fundMarketSharesValue() Game.fundPreferredValue() Game.fundRescueSharesValue() Game.fundRescueValue()
            Game.fundReservation() Game.fundSharesValue() Game.fundTransferDue() Game.fundTransferFromIdleDue() Game.fundValue()
            Game.fundWarrantsValue() Game.fundingLot(String) Game.getAlerts() Game.getArrearsByLine() Game.getArrearsPaidLifetime()
            Game.getArrearsPaidTo(String) Game.getArrearsRefusedLifetime() Game.getArrearsTotal() Game.getAutoBuilder() Game.getBank()
            Game.getBankBranchesStanding() Game.getBitumenCost() Game.getBitumenTonnes() Game.getBondMarket() Game.getBranchesClosed()
            Game.getBridgePicture() Game.getBridges() Game.getBuildLog() Game.getBuildQuantity() Game.getBuildingManager()
            Game.getBuildingName() Game.getBuildingOutput() Game.getBuildingOutputAtEveryPost() Game.getBusinessInvestment()
            Game.getBuybackAbroad() Game.getBuybackToHouseholds() Game.getBuybackToHouseholdsUnsettled() Game.getBuybackUnsettled()
            Game.getCapitalFlows() Game.getCash() Game.getCausesOfDeath() Game.getCentralBank() Game.getCityDebt() Game.getCityLand()
            Game.getCityMap() Game.getCityName() Game.getCityPaperSettled() Game.getCityPaperUnsettled()
            Game.getCityPrincipalRepaidThisMonth() Game.getCohorts() Game.getCompanyReserved(int) Game.getConstructionMaterials()
            Game.getConstructionOutput() Game.getConstructionOutputAtEveryPost() Game.getConstructionShedPoints() Game.getConsumption()
            Game.getControlThisMonth() Game.getCouponsToFirms() Game.getCouponsToHouseholds() Game.getCouponsToWorld() Game.getCredibility()
            Game.getCreditRating() Game.getCrime() Game.getCurrency() Game.getDebtManager() Game.getDebtToGdp() Game.getDecisions()
            Game.getDemolitionLog() Game.getDenomination() Game.getEarnedResidual() Game.getEarnedToBudget() Game.getEconomyManager()
            Game.getEducation() Game.getEnergyRatio() Game.getEquipmentForms() Game.getEquity() Game.getEstateCustody() Game.getExchange()
            Game.getExpectations() Game.getExpectedInflation() Game.getFamilies() Game.getFeesUnpaidToCity() Game.getFirmsBoughtPaper()
            Game.getFittings() Game.getForeignAccounts() Game.getForeignDebtRaisedThisMonth() Game.getForeignInterestPaidThisMonth()
            Game.getForeignPrincipalRepaidThisMonth() Game.getFounding() Game.getFoundingCash() Game.getFoundingReserveUsd()
            Game.getFreeGoldUsd() Game.getFreshRights() Game.getFund() Game.getFundWithdrawal() Game.getFundWithdrawalRule()
            Game.getGameFiles() Game.getGoldBase() Game.getGoldCover() Game.getGoldCoverAt(double) Game.getGoldEvent() Game.getGoldMove()
            Game.getGovernmentInvestor() Game.getHandOnPensions() Game.getHandOnPublicPay() Game.getHandOnWageTax() Game.getHealth()
            Game.getHealthcare() Game.getHeldAbroad() Game.getHeldAbroadPrivately() Game.getHeldHereByTheWorld() Game.getHistorySave()
            Game.getHomeFuel() Game.getHomePower() Game.getHouseholdBalance() Game.getHouseholdCapacity() Game.getHouseholdCarCredit()
            Game.getHouseholdCarImports() Game.getHouseholdCarSpend() Game.getHouseholdCarsBought() Game.getHouseholdDeposits()
            Game.getHouseholdFuel() Game.getHouseholdFuelImports() Game.getHouseholds() Game.getHouseholdsBoughtPaper()
            Game.getHouseholdsWantingAHome() Game.getInbox() Game.getIncome() Game.getInfrastructureManager() Game.getInterestRate()
            Game.getInvestedThisMonth(String) Game.getJobs() Game.getLabourMarket() Game.getLandBlockedNeeds() Game.getLandBlockedSectors()
            Game.getLandBoughtKm2(int) Game.getLandBoughtUsd(int) Game.getLandManager() Game.getLandSellers() Game.getLandmassPicture()
            Game.getLastHandRefusal() Game.getLastHouseholdsAudit() Game.getLastInvestment(String) Game.getLastLandReceipt()
            Game.getLastMoneyAudit() Game.getLastOrphanDeaths() Game.getLastParkingCommonReceived() Game.getLastResolution()
            Game.getLastSaveResult() Game.getLastUnhousedDeaths() Game.getLicenceFee(int) Game.getLoadFailure() Game.getM2()
            Game.getMaintenancePoints() Game.getMapCounts() Game.getMapFailures() Game.getMapTypes() Game.getMarkets() Game.getMigration()
            Game.getMoneyReform() Game.getMonth() Game.getMonthsNotRecorded() Game.getMonthsToFloor() Game.getMotoring() Game.getNations()
            Game.getNetPositionAtCarrying() Game.getOldMetal() Game.getOutwardInvestment() Game.getOwnReserves()
            Game.getOwnersWipedAbroadThisMonth() Game.getPaperBoughtFromWorld() Game.getPartnerTrade() Game.getPolicyRates()
            Game.getPopulationManager() Game.getPorts() Game.getPostAuditDrift() Game.getPostAuditDriftPool() Game.getPostAuditDriftWorst()
            Game.getPriceIndex() Game.getPrincipalToHouseholds() Game.getPrincipalToWorld() Game.getPrizePaid() Game.getPrizePaidTo(String)
            Game.getPublicIpPaid() Game.getPublicIpPending() Game.getReceiptSerial() Game.getRecipes() Game.getRecordingId()
            Game.getRefusedOnPrice() Game.getRescueMode() Game.getResearch() Game.getResearchFill() Game.getReserve() Game.getRoadRatio()
            Game.getRollover() Game.getRolloverCap() Game.getRolloverMode() Game.getRolloverShortNotes() Game.getRolloverTailNotes()
            Game.getRowFeesSettled(int) Game.getSalvageThisMonth() Game.getSalvageThisMonth(String) Game.getSalvageUsedThisMonth()
            Game.getSectorBooks() Game.getSectorDeposits() Game.getSectorInvestor(String) Game.getSectors() Game.getServicesManager()
            Game.getSharesHeldAbroad() Game.getSickness() Game.getSkipReport() Game.getStudentLoanInterest() Game.getStudentLoansLent()
            Game.getStudentLoansRepaid() Game.getStudentLoansWrittenOff() Game.getSubsidisedSectors() Game.getSubsidyPaid(Sector)
            Game.getSubsidyPaid(String) Game.getTotalBuildingCost() Game.getTotalSubsidyPaid() Game.getTradeByGood() Game.getTradeFeed()
            Game.getTreasuryCashSurplus() Game.getTreasuryChange() Game.getTreasuryClosing() Game.getTreasuryJournal()
            Game.getTreasuryOpening() Game.getTreasuryRaised() Game.getTreasuryRepaid() Game.getTreasuryResidual() Game.getTreasurySurplus()
            Game.getTreasuryUnexplained() Game.getUnemployment() Game.getUnskilledWage() Game.getUsedCarSpend() Game.getUsedCarsOffered()
            Game.getUsedCarsTraded() Game.getVaultFloor() Game.getWantedPosts() Game.getWaterRatio() Game.getWellsWornOut() Game.getWorld()
            Game.getWorldBoughtPaper() Game.getWorldEconomy() Game.getWorldMarket() Game.getWorldMoneys() Game.getWorldSeed()
            Game.getZoning() Game.grantAmountAs(GrantBasis) Game.groundUse(BuildingsTemplate) Game.hasArrears()
            Game.hasBridgeFor(BuildingsTemplate,long) Game.hasCityMap() Game.hasCoastFor(BuildingsTemplate,long)
            Game.hasCoastFor(BuildingsTemplate,long,int) Game.hasCoolingFor(BuildingsTemplate) Game.hasDepositFor(BuildingsTemplate,long)
            Game.hasLicencesFor(BuildingsTemplate,long) Game.hasMonthRun() Game.hasRiverFor(BuildingsTemplate,long) Game.hasTreasuryMonth()
            Game.holdingsPlan() Game.homesDestroyed(BuildingsTemplate,long) Game.hydroSlots(BuildingsTemplate)
            Game.hydroSlotsFree(BuildingsTemplate) Game.indexFeeSpends() Game.indexFees() Game.indexPrices() Game.indexSpends()
            Game.isAutoSubsidised(Sector) Game.isAutoSubsidised(String) Game.isBuyOutable(BuildingsTemplate)
            Game.isCitysToDemolish(BuildingsTemplate) Game.isConstructionShedding() Game.isGraphsEnabled()
            Game.isIslandPortOrder(BuildingsTemplate) Game.isLandPaidFromVault() Game.isPavingSite(String) Game.isPreferredOfferPending()
            Game.isPrivateInvestmentLandLocked() Game.isRecording() Game.isReplayCopy() Game.isReportsEnabled()
            Game.isRun(BuildingsTemplate) Game.issueLot(String) Game.knows(BuildingsTemplate) Game.labsOnSite(Field)
            Game.labsStanding(Field) Game.landCashFor(List) Game.landCovered(List) Game.landNeededFor(BuildingsTemplate,long)
            Game.landNeedsFunding(List) Game.landPriceLocal(List) Game.landPriceUsd(List) Game.landShelf() Game.landTopUpLocal(List)
            Game.landVaultGapUsd(List) Game.landWellsCommitted() Game.licencesNeededFor(BuildingsTemplate,long)
            Game.licencesNeededFor(NewUnit,long) Game.localPer(String) Game.mapDraft() Game.minesCommitted() Game.minimumIssueSize()
            Game.minimumIssueSizeIn(String) Game.monthOfSpending() Game.nextLandParcels(int) Game.onSitePaceMonths(BuildingsTemplate)
            Game.onSitePaceMonths(BuildingsTemplate,Plan) Game.paveable() Game.pavingNow() Game.portLandmassChoices(BuildingsTemplate)
            Game.preferredOfferSize() Game.preferredOfferStrike() Game.preferredOfferWarrantValue() Game.preparationMoneyBilled()
            Game.preparationOrders() Game.preparationPointsBilled() Game.protectedConstructionCapacity() Game.realDepositRate()
            Game.realEffectivePartners() Game.realEffectiveRate() Game.realGdp2015UsdYear() Game.realPolicyRate()
            Game.realRateDifferential() Game.remainingFor(BuildingsTemplate) Game.repurchaseGain(Debt) Game.researchStaff(double[])
            Game.reserveFillMost() Game.rolloverPlan() Game.runWorksMoneyBilled() Game.runWorksOrders() Game.runWorksPointsBilled()
            Game.siteLeft(String,Plan) Game.siteOf(BuildingsTemplate) Game.sitePaceMonths(String,Plan) Game.sitesFor(BuildingsTemplate)
            Game.sitesPlan() Game.spendFactor() Game.standingToDemolish(BuildingsTemplate) Game.standsAnywhere(BuildingsTemplate)
            Game.struckFromRate() Game.surplusThisYearSoFar() Game.wellsCommitted() Game.zoneTaxRate(String,Tax) Investor.getCash()
            OrderBook.asks() OrderBook.bestAsk() OrderBook.bestBid() OrderBook.bids() OrderBook.depth(Side,double) OrderBook.filledSell()
            OrderBook.instrument() OrderBook.lastPrice() OrderBook.lastTradeMonth() OrderBook.levels(Side) OrderBook.postedBuy()
            OrderBook.postedSell() OrderBook.sellQuantityWaited() OrderBook.sellsPosted() OrderBook.sellsWaited() OrderBook.trades()
            OrderBook.volume() TreasuryFund.dueAt(int,double,double) TreasuryFund.earnedOwed() TreasuryFund.getBondFaceLost()
            TreasuryFund.getBondsBought() TreasuryFund.getBondsSold() TreasuryFund.getCash() TreasuryFund.getCoupons()
            TreasuryFund.getDial() TreasuryFund.getDividendsMarket() TreasuryFund.getDividendsRescue() TreasuryFund.getHandDrawnOut()
            TreasuryFund.getHandOrders() TreasuryFund.getHandPaidIn() TreasuryFund.getLastPayInFromCash()
            TreasuryFund.getLastPayInFromSurplus() TreasuryFund.getLastPayInMonth() TreasuryFund.getLedger() TreasuryFund.getLendingFees()
            TreasuryFund.getMonthBought() TreasuryFund.getMonthCoupons() TreasuryFund.getMonthDividends() TreasuryFund.getMonthLendingFees()
            TreasuryFund.getMonthPackageInterest() TreasuryFund.getMonthPrincipal() TreasuryFund.getMonthSold()
            TreasuryFund.getOffersAccepted() TreasuryFund.getOffersDeclined() TreasuryFund.getOffersMade() TreasuryFund.getPackageInterest()
            TreasuryFund.getPackageLosses() TreasuryFund.getPackageOrder() TreasuryFund.getPackageOrder(Kind)
            TreasuryFund.getPackagePrincipal() TreasuryFund.getPackagesBought() TreasuryFund.getPaidInFromCash()
            TreasuryFund.getPaidInFromSurplus() TreasuryFund.getPosted() TreasuryFund.getPreferredBought()
            TreasuryFund.getPreferredDividends() TreasuryFund.getPreferredRedeemed() TreasuryFund.getPrincipal() TreasuryFund.getPutIn()
            TreasuryFund.getRescueCost() TreasuryFund.getRescueMode() TreasuryFund.getRescueSold() TreasuryFund.getRescuesPaid()
            TreasuryFund.getResolutions() TreasuryFund.getSharesBought() TreasuryFund.getSharesSold() TreasuryFund.getTakenOut()
            TreasuryFund.getToRaise() TreasuryFund.getTransferDue() TreasuryFund.getTransferFromIdle() TreasuryFund.getTransferPaid()
            TreasuryFund.getTransferPaidLate() TreasuryFund.getTransferShort() TreasuryFund.getTransferShortThisYear()
            TreasuryFund.getTransfersPaid() TreasuryFund.getTransfersShort() TreasuryFund.getTransfersThisYear()
            TreasuryFund.getWarrantSharesTaken() TreasuryFund.getWarrantsBoughtBack() TreasuryFund.getWithdrawal()
            TreasuryFund.getWithdrawalSteps() TreasuryFund.handReserve() TreasuryFund.isOfferPending() TreasuryFund.paysWhatItEarns()
            TreasuryFund.stepsFor(double)
            = read: a quote, a preview or a test: what a press would raise, cost or do, worked out; nothing done
            Borrowing.minimum(Game,Ask)
            Bank.feeCover() Borrowing.abroad(Game) Borrowing.asking(Game,Ask,Preset) Borrowing.auctionKind(String) Borrowing.callable(Ask)
            Borrowing.carried(Game,Ask,String) Borrowing.effect(Game,Ask,DebtQuote) Borrowing.fitted(Game,Ask) Borrowing.kinds(Ask)
            Borrowing.lot(Game,Ask) Borrowing.margin(Ask) Borrowing.moneys(Game,Ask) Borrowing.nearestTerm(String,int)
            Borrowing.presets(Game,Ask) Borrowing.quote(Game,Ask) Borrowing.raises(DebtQuote) Borrowing.real(Ask) Borrowing.sells(DebtQuote)
            Borrowing.terms(Game,Ask,DebtQuote) Exchange.quoteIsLastTrade(int) Exchange.quoteSupportsIssue(int) Exchange.quoteWords(int)
            Game.abroadOfOrder(BuildingsTemplate,long) Game.abroadPreview(String) Game.bankBuybackGain(Debt,Result)
            Game.bankGainOnHoldingsMove(HoldingsPlan) Game.bankRatioAfterBuyback(Debt,Result) Game.bankRatioAfterHoldingsMove(HoldingsPlan)
            Game.bankTaxUnder(TaxPolicy) Game.bestOffer(LandNeed) Game.bookCashCovers(Debt) Game.buildFundingGap(BuildingsTemplate,int)
            Game.buildFundingGap(Map) Game.buildRunAhead(Map) Game.buildRunCovered(Map) Game.buildRunInvoice(Map) Game.buildRunStop(Map)
            Game.buybackOfferable(Debt) Game.callCost(Debt) Game.callGain(Debt) Game.callSaving(Debt) Game.callSpread(DebtQuote)
            Game.cancelRefundNow(String) Game.financingWords(Plan) Game.grantPerStudentUnder(GrantBasis,double) Game.honestLine(Debt,Result)
            Game.interestTest(String,BuildingsTemplate,long,double,double) Game.landCashGap(List) Game.landTopUpCovers(List)
            Game.lenderTest(String,BuildingsTemplate,double,Forecast) Game.preferredOfferShortBy() Game.quoteBuild(BuildingsTemplate,long)
            Game.quoteBuildOn(BuildingsTemplate,long,int) Game.quoteBuyOut(BuildingsTemplate,long) Game.quoteBuyback(Debt,double,double)
            Game.quoteBuybackAtRest(Debt,double,double) Game.quoteDemolition(BuildingsTemplate,long)
            Game.quoteForeign(String,double,int,double) Game.quoteForeignForCash(String,double,int,double)
            Game.quoteLongBondForCash(double,int,double) Game.quoteLongBondForCash(double,int,double,Cap) Game.quotePave(long)
            Game.quoteRestart(Shell) Game.quoteShellDemolition(Shell) Game.quoteTBill(double,int,double)
            Game.quoteTBill(double,int,double,Cap) Game.rushPreview(String) Game.studentGrantBillUnder(GrantBasis,double)
            Game.vaultFloorWouldBuy() Game.worthCalling(Debt) GapFunding.defaultTerm(Way) GapFunding.moreAsk(Game,double,int,Cap)
            GapFunding.name(Way,int) GapFunding.overdraft(Game,double) GapFunding.paper(Game,Way,double,int,Cap) GapFunding.terms(Way)
            TreasuryFund.valueAfterToRaise(double)
            = read: a value's own parts: a record's, a quote's or a plan's fields and sums
            Bank.EquityMovement.absorbed() Bank.EquityMovement.addsUp() Bank.EquityMovement.allowanceOpened()
            Bank.EquityMovement.boughtBack() Bank.EquityMovement.closing() Bank.EquityMovement.discountRestruck()
            Bank.EquityMovement.dividends() Bank.EquityMovement.founding() Bank.EquityMovement.fromCity()
            Bank.EquityMovement.fromShareholders() Bank.EquityMovement.issued() Bank.EquityMovement.kept() Bank.EquityMovement.opening()
            Bank.EquityMovement.preferredDividends() Bank.EquityMovement.preferredIn() Bank.EquityMovement.preferredOut()
            Bank.EquityMovement.residual() Bank.EquityMovement.treasuryBuyback() Bank.EquityMovement.warrantsBoughtBack()
            Bank.Exposure.amount() Bank.HomeRoom.shared() Bank.Ladder.capital() Bank.Ladder.carry() Bank.Ladder.fundingPosition()
            Bank.Ladder.household() Bank.Ladder.loss() Bank.Ladder.mortgage() Bank.Ladder.mortgageCapital() Bank.Ladder.mortgageRunning()
            Bank.Ladder.mortgageTransfer() Bank.Ladder.overPrime(double) Bank.Ladder.policy() Bank.Ladder.prime()
            Bank.Ladder.primeOverTransfer() Bank.Ladder.running() Bank.Ladder.savers() Bank.Ladder.saversChose() Bank.Ladder.saversHeld()
            Bank.Ladder.saversOverPolicy() Bank.Ladder.saversShare() Bank.Ladder.transfer() Bank.Ladder.transferOverPolicy()
            Bank.Ladder.window() Bank.Preferred.issued() Bank.Preferred.par() Bank.Preferred.rate(int) Bank.Preferred.strike()
            Bank.Preferred.warrantShares() Bank.Preferred.warrantsExpire() Bank.Preferred.warrantsOut() Bank.WeightRow.book()
            Bank.WeightRow.face() Bank.WeightRow.risk() Bank.WeightRow.term() Bank.WeightRow.weighted()
            Borrowing.Ask.<init>(String,String,int,double,Cap,boolean,boolean) Borrowing.Ask.abroad() Borrowing.Ask.amount()
            Borrowing.Ask.callable() Borrowing.Ask.called() Borrowing.Ask.cap() Borrowing.Ask.equals(Object) Borrowing.Ask.hold()
            Borrowing.Ask.kind() Borrowing.Ask.money() Borrowing.Ask.months() Borrowing.Ask.term() Borrowing.Ask.with(double)
            Borrowing.Booked.issued() Borrowing.Booked.quote() Borrowing.Booked.stale() Borrowing.Booked.words() Borrowing.Choice.key()
            Borrowing.Choice.offered() Borrowing.Choice.why() Borrowing.Effect.debtAfter() Borrowing.Effect.debtBefore()
            Borrowing.Effect.gdp() Borrowing.Effect.measured() Borrowing.Effect.rateAfter() Borrowing.Effect.rateBefore()
            Borrowing.Effect.ratingAfter() Borrowing.Effect.ratingBefore() Borrowing.Effect.ratioAfter() Borrowing.Effect.ratioBefore()
            Borrowing.MoneyChoice.code() Borrowing.MoneyChoice.offered() Borrowing.MoneyChoice.rate() Borrowing.MoneyChoice.why()
            Borrowing.Preset.amount() Borrowing.Preset.key() Borrowing.Preset.name() Borrowing.Preset.none() Borrowing.Preset.offered()
            Borrowing.TermChoice.fair() Borrowing.TermChoice.inflation() Borrowing.TermChoice.months() Borrowing.TermChoice.reopens()
            Borrowing.TermChoice.term() Game.AbroadCard.building() Game.AbroadCard.extra() Game.AbroadCard.interestSaved()
            Game.AbroadCard.monthsAbroad() Game.AbroadCard.monthsHome() Game.AbroadCard.monthsSaved() Game.AbroadCard.open()
            Game.AbroadCard.pace() Game.AbroadCard.pricePerPoint() Game.AbroadCard.why() Game.BridgeSpan.cost() Game.BridgeSpan.points()
            Game.BuildQuote.boughtInCost() Game.BuildQuote.fitout() Game.BuyOutQuote.buildingValue() Game.BuyOutQuote.businessLoss()
            Game.BuyOutQuote.compensation() Game.BuyOutQuote.demolition() Game.BuyOutQuote.ground() Game.BuyOutQuote.profitShare()
            Game.BuyOutQuote.replacementMonths() Game.BuyOutQuote.sector() Game.BuyOutQuote.total() Game.DemolitionQuote.homes()
            Game.DemolitionQuote.households() Game.DemolitionQuote.landSqFt() Game.DemolitionQuote.months() Game.DemolitionQuote.places()
            Game.DemolitionQuote.points() Game.DemolitionQuote.posts() Game.DemolitionQuote.price() Game.DemolitionQuote.runningCost()
            Game.DemolitionQuote.salvageAffordable() Game.DemolitionQuote.salvageProceeds() Game.DemolitionQuote.salvageUnits()
            Game.ForeignOffer.points() Game.ForeignOffer.pricePerPoint() Game.HoldingsPlan.buyWords(String)
            Game.HoldingsPlan.centralBankBuys() Game.HoldingsPlan.face() Game.HoldingsPlan.movesTheBank()
            Game.HoldingsPlan.saleWords(String) Game.InterestTest.banned() Game.InterestTest.carries() Game.InterestTest.interest()
            Game.InterestTest.needs() Game.InterestTest.real() Game.LandNeed.coast() Game.LandNeed.deposit(Resource) Game.LandNeed.room()
            Game.LandNeed.shortfall(double) Game.LenderTest.asks() Game.LenderTest.cash() Game.LenderTest.coverage()
            Game.LenderTest.decision() Game.LenderTest.down() Game.LenderTest.insured() Game.LenderTest.loan()
            Game.LenderTest.maxLoanToCost() Game.LenderTest.noi() Game.LenderTest.passes() Game.LenderTest.payment()
            Game.LenderTest.shortOfDown() Game.LenderTest.tested() Game.MapDraft.drawn() Game.MapDraft.game() Game.Salvage.building()
            Game.Salvage.buildings() Game.Salvage.distress() Game.Salvage.paid() Game.Salvage.seller() Game.Salvage.units()
            Game.Salvage.unitsBought() Game.SiteLeft.months() Game.SiteLeft.progress() GapFunding.Quote.covers() GapFunding.Quote.gap()
            GapFunding.Quote.monthly() GapFunding.Quote.paper() GapFunding.Quote.pressedIn(int) GapFunding.Quote.rate()
            GapFunding.Quote.room() OrderBook.Level.orders() OrderBook.Level.price() OrderBook.Level.quantity() OrderBook.Order.price()
            OrderBook.Order.quantity() OrderBook.Order.who() TreasuryFund.HandOrder.amount() TreasuryFund.HandOrder.bond()
            TreasuryFund.HandOrder.bondId() TreasuryFund.HandOrder.buy() TreasuryFund.HandOrder.company() TreasuryFund.HandOrder.filled()
            TreasuryFund.HandOrder.limit() TreasuryFund.HandOrder.month() TreasuryFund.HandOrder.price() TreasuryFund.HandOrder.spent()
            TreasuryFund.HandOrder.units() TreasuryFund.Resolution.advanced() TreasuryFund.Resolution.exitCapital()
            TreasuryFund.Resolution.fromCash() TreasuryFund.Resolution.fundValue() TreasuryFund.Resolution.householdsValue()
            TreasuryFund.Resolution.month() TreasuryFund.Resolution.ownersLost() TreasuryFund.Resolution.paid()
            TreasuryFund.Resolution.preferredCancelled() TreasuryFund.Resolution.shares() TreasuryFund.Resolution.shortfall()
            TreasuryFund.Resolution.worldValue()
            = read: an enum's constants and order
            GapFunding.Way.valueOf(String)
            Bank.Book.ordinal() Bank.Book.values() Bank.Line.name() Bank.Line.values() Bank.Payout.ordinal() Bank.Payout.values()
            Bank.Sheet.name() Bank.Sheet.ordinal() Bank.Sheet.values() Game.BuildResult.ordinal() Game.BuildResult.values()
            Game.SiteProgress.ordinal() Game.SiteProgress.values() OrderBook.Side.values() TreasuryFund.RescueMode.ordinal()
            TreasuryFund.RescueMode.values()
            = read: a setting or a choice: a dial, a rule, a zone, a regime, a site's order, a notice seen; no money moves when it is made, the month reads it
            Exchange.setShortSelling(boolean) Game.MapDraft.draw() Game.acknowledgeConstructionShedding() Game.acknowledgeLandLock()
            Game.adoptMap(MapDraft) Game.answerGoldEvent(GoldChoice) Game.cancelSite(String,boolean)
            Game.chooseBridgeLandmass(BuildingsTemplate,int) Game.choosePortLandmass(BuildingsTemplate,int) Game.declinePreferredOffer()
            Game.fillReserve(double) Game.moveSite(String,int) Game.releaseReserve(double) Game.removeZone(String) Game.repeg(double)
            Game.resetSiteOrder() Game.rushSite(String,boolean) Game.setAutoSubsidised(Sector,boolean) Game.setBand(double,double,double)
            Game.setCurrencyRegime(Regime) Game.setEdgePayer(EdgePayer) Game.setFarmlandReserve(boolean) Game.setFloorTie(FloorTie,double)
            Game.setForestLaw(double,double) Game.setFundDial(double) Game.setFundWithdrawal(double)
            Game.setFundWithdrawalRule(WithdrawalRule) Game.setLandPaidFromVault(boolean) Game.setMinimumWage(double)
            Game.setMintPrice(double) Game.setPegAnchor(String) Game.setRecording(boolean) Game.setRescueMode(RescueMode)
            Game.setRolloverCap(Cap) Game.setRolloverMode(Mode) Game.setVaultFloor(int,double) Game.setZone(String,Size,double,double)
            Game.setZoneTax(String,Tax,double) Game.takeSkipFailure() Game.toggleGraphs() Game.toggleReports()
            = bare: the city's life: made, founded, loaded, saved, replayed, run a month or paused, closed; no sum the player typed or saw in it
            Bank.Preferred.copy() : DataSave
            Exchange.State.copy() : DataSave
            Game.<init>() : ui/UserInterface
            Game.<init>(GameFiles) : CpiCoverageFinding CpiReferenceFinding KeptPaperFixture LongPlaytest ReplayCity ShadowBasket ui/PagePictures ui/UiProbe
            Game.<init>(GameFiles,Founding) : LongPlaytest
            Game.autosave(String) : ui/UiProbe
            Game.autosaveStatus() : ui/UserInterface
            Game.awaitSaves() : LongPlaytest ui/ReplayMoveProbe ui/UiProbe ui/UserInterface
            Game.keepReplayMap() : ReplayCity
            Game.licenceFeesForSave() : RecipeChanges
            Game.loadGame(int) : LongPlaytest ui/PagePictures
            Game.loadGameSave(int) : CpiCoverageFinding KeptPaperFixture LongPlaytest ReplayCity ui/UiProbe ui/UserInterface
            Game.markReplayCopy() : ReplayCity
            Game.newGame() : CpiCoverageFinding
            Game.newGame(Founding) : CpiReferenceFinding ui/UserInterface
            Game.prepareSaveForChecks(int,String) : KeptPaperFixture
            Game.recordingFolder() : ui/InputRecorder ui/ReplayMode ui/ReplayMoveProbe ui/LaunchNoteBench ui/MapBench
            Game.reformCurrencyForTest(double) : CpiCoverageFinding
            Game.replayHistory(HistorySave) : ReplayCity
            Game.replayMap(ReplayMap) : ReplayCity
            Game.replayMap(byte[],int) : ReplayCity
            Game.restoreLicenceFees(Map) : LicenceFees RecipeChanges
            Game.resumeGame() : ui/UserInterface
            Game.run() : LongPlaytest ShadowBasket
            Game.saveForClose() : ui/UserInterface
            Game.saveGame(int) : LongPlaytest
            Game.saveGame(int,String) : CpiCoverageFinding LongPlaytest ui/KeptBench ui/UiProbe
            Game.saveInBackground(int,String,Consumer) : ui/UserInterface
            Game.simulateMonths(int) : CpiCoverageFinding CpiReferenceFinding LongPlaytest ShadowBasket ui/BorrowBench ui/UserInterface
            Game.toggleNextMonth() : LongPlaytest ui/BooksBench ui/ConstructionBench ui/FirstHourBench ui/FrameBench ui/MapWaitBench ui/MoneyBench ui/OpeningBench ui/PagePictures ui/UiProbe ui/UserInterface ui/PolicyBench ui/SteadyBench
            Game.toggleQuit() : ui/UserInterface
            Game.writeBooks() : ui/HistoryScreen
            TreasuryFund.State.copy() : DataSave
            = bare: the model's own: the month's machinery, the auto-builder and its advice, the checks' fixtures and benches; moves money or works out what the month moves, so only its callers make it
            Bank.setDepositRate(double) : ui/KeptBench
            Borrowing.issue(Game,Ask,DebtQuote) : ui/ConsoleBench ui/KeptBench
            Game.buyLandParcels(List) : ui/KeptBench
            Bank.HomeRoom.left(boolean,double,double) : HomeMarket
            Bank.HomeRoom.refuses(boolean,double,double,double) : HomeMarket
            Bank.bondsWrittenDown(double) : BondMarket
            Bank.bookLoanFees(double) : Motoring
            Bank.buyBond(double,double) : BondMarket
            Bank.lendHomeMortgage(double,boolean) : HomeMarket
            Bank.lendToHouseholds(double) : Motoring
            Bank.passToHolders(double,double,double,double) : LoanPackage
            Bank.receiveHotMoney(double) : KeptPaperFixture
            Bank.receiveInsuranceClaim(double) : HomeMarket KeptPaperFixture
            Bank.redeemBond(double,double) : BondMarket
            Bank.returnHotMoney(double) : KeptPaperFixture
            Bank.sellBond(double,double) : BondMarket
            Bank.sellPackage(Kind,double,double) : LoanPackage
            Bank.setForeignDeposits(double) : KeptPaperFixture
            Bank.setNewBranchExtra(DoubleSupplier) : BusinessInvestment
            Bank.takeHomeMortgage(double,double) : HomeMarket
            Bank.takeUnderwriting(double) : BondMarket
            Bank.writeOffHomeMortgages(double) : HomeMarket
            Bank.writeOffSector(String,double) : KeptPaperFixture
            Exchange.sellForHousehold(Equity,Bank,HouseholdBalance,Household,double) : HouseholdBalance
            Game.acceptPreferredOffer() : LongPlaytest
            Game.advanceDemographics() : SimulationEngine
            Game.allowProceeds(double) : AutoBuilder
            Game.blocker(BuildingsTemplate,long,int) : AutoBuilder
            Game.buildFor(Investor,BuildingsTemplate,long) : sectors/Forestry
            Game.buildStack(BuildingsTemplate,long,boolean) : AutoBuilder CpiReferenceFinding LongPlaytest
            Game.buildStack(BuildingsTemplate,long,boolean,int) : AutoBuilder
            Game.buyBack(Debt,double,double) : LongPlaytest
            Game.buyForeignCurrency(double) : LongPlaytest
            Game.buyLandParcel(int) : AutoBuilder LongPlaytest
            Game.capitaliseBankForTest(double) : KeptBondMarket KeptPaperFixture
            Game.drawSiteMaterials(double) : SimulationEngine
            Game.fitWhatFinished(List) : SimulationEngine
            Game.foreignCrewsOffer() : SimulationEngine
            Game.fundPayIn(double) : LongPlaytest
            Game.fundSellShares(int,double,double) : LongPlaytest
            Game.handleForeignLogic(String,double,int,double,boolean) : LongPlaytest
            Game.handleLongBondForCash(double,int,double) : LongPlaytest
            Game.handleLongBondForCash(double,int,double,Cap) : AutoBuilder
            Game.handleLongBondLogic(double,int,double) : LongPlaytest
            Game.handleMediumBondLogic(double,int,double) : LongPlaytest
            Game.handleTBillLogic(double,int,double) : LongPlaytest
            Game.investorsHandAbroad() : SimulationEngine
            Game.marginalHousingCost() : SimulationEngine
            Game.moneyHearsTheMonth() : SimulationEngine
            Game.noteAutoSale(AutoSale) : AutoBuilder
            Game.orderGate() : EquipmentFit
            Game.paveRoads(long) : AutoBuilder LongPlaytest
            Game.payDomesticCoupon(Debt,double) : Debt
            Game.payDomesticPrincipal(Debt,double) : Debt
            Game.payForeignInterest(double,String) : Debt
            Game.payHomeClaims(double) : HomeMarket
            Game.priceTheDebtMarket() : BuildAdvice
            Game.purchaseBudget(Sector) : Markets
            Game.readPurchaseBudget(Sector) : Markets
            Game.receiveHomeMarketCash(String,double) : HomeMarket
            Game.recogniseSiteWork(double,double,double) : SimulationEngine
            Game.recordCompletions(List) : SimulationEngine
            Game.repayForeignPrincipal(double,String) : Debt
            Game.repriceLabour() : SimulationEngine
            Game.repurchaseDebt(Debt) : LongPlaytest
            Game.resolveBank() : LongPlaytest
            Game.setAutoSubsidised(String,boolean) : LongPlaytest
            Game.setCashForTest(double) : CpiReferenceFinding KeptPaperFixture LongPlaytest
            Game.settleConstructionControl(Events) : SimulationEngine
            Game.settleCrewsOnSites() : SimulationEngine
            Game.settleForeignCrews(ForeignOffer,double) : SimulationEngine
            Game.settleSiteContracts(List) : SimulationEngine
            Game.strikeBuildersCrews() : SimulationEngine
            Game.treasuryPays(TreasuryLine,double) : KeptPaperFixture
            Game.updatePopulation() : SimulationEngine
            Game.workTheFittings() : SimulationEngine
            Investor.spend(double) : LongPlaytest ShadowBasket
            OrderBook.<init>(String) : BondMarket
            OrderBook.clear() : BondMarket
            OrderBook.copy() : BondMarket
            OrderBook.redenominate(double,boolean) : BondMarket
            OrderBook.setDust(double) : BondMarket
            OrderBook.startMonth() : BondMarket
            OrderBook.submit(String,Side,double,double,int,Clearing) : BondMarket
            OrderBook.withdrawAll() : BondMarket
            TreasuryFund.bondsOver(double,double,double) : BondMarket
            TreasuryFund.buyPackages(double) : LoanPackage
            TreasuryFund.cashForTheRule() : BondMarket LoanPackage
            TreasuryFund.closePosted(boolean) : BondMarket
            TreasuryFund.dropPackageOrder() : LoanPackage
            TreasuryFund.handFilled(boolean,int,boolean,double,double) : BondMarket
            TreasuryFund.noteBondLoss(double) : BondMarket
            TreasuryFund.noteBought(double,boolean) : BondMarket
            TreasuryFund.noteDropped(HandOrder,String,double,double,String,int) : BondMarket
            TreasuryFund.notePosted(HandOrder,String,double,double,int) : BondMarket
            TreasuryFund.noteSold(double,boolean) : BondMarket
            TreasuryFund.receiveCoupon(double) : BondMarket
            TreasuryFund.receivePackages(double,double,double) : LoanPackage
            TreasuryFund.receivePrincipal(double) : BondMarket
            TreasuryFund.sellsToPay() : BondMarket
            TreasuryFund.takeHandOrders(boolean) : BondMarket
            TreasuryFund.takePackageOrder(Kind,double) : LoanPackage
            = bare: a field that is not final: a check's probe, set by its fixture or handed on by the bond market
            Game.settleProbeForTest : KeptPaperFixture
            OrderBook.probe : BondMarket
            """;
}
