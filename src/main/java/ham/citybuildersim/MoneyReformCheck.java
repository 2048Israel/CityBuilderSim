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
 *  15. the gate (REV-CUR1 delta 7 and 8): every money-moving call on the city, Borrow, the funding quote, the bank, the exchange, the
 *      order book and the fund pinned by signature, a door marked Gated or a bare form with why and the classes that call it; the
 *      screens call doors alone; each door refuses a gesture, a draft or a quote a reform has gone from, and counts no gate passed.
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

    /* ----- 15. the gate is the guarantee: every money-moving call a screen makes takes the epoch (REV-CUR1 delta 7, 2026-12-15) -----
       Since delta 8 the calls are pinned here by owner and signature, whatever their annotations say: each a door (Game.Gated, what a
       screen calls) or a call no screen makes, with why and the classes that make it. A door unmarked, a new overload, a screen calling
       a bare form, or a new class calling one, is red. */

    /** One money-moving call by its owner and signature: a door (`why` null), or a call no screen makes, why, and the classes that make it. */
    record Move(String sig, String why, List<String> callers) {
        boolean door() { return why == null; }
    }

    static Move door(String sig) { return new Move(sig, null, List.of()); }

    static Move model(String sig, String why, String... callers) { return new Move(sig, why, List.of(callers)); }

    /** The owners whose calls are pinned: the city, Borrow's and the funding quote's issues, the bank, the exchange, the order book, the fund. */
    static final List<Class<?>> OWNERS = List.of(Game.class, Borrowing.class, GapFunding.class, Bank.class, Exchange.class, OrderBook.class, TreasuryFund.class);

    private static final String IN_GAME = "Game's alone: behind its door, or the month's", CHECKS = "no caller but the checks",
            PLAYTEST = "Game's behind its door, or the month's; the playtest's city";

    /** Every money-moving call on the owners, pinned by signature (REV-CUR1 delta 8, 1 and 2). */
    static final List<Move> MOVES = List.of(
            // The doors: what a screen calls, each refusing a gesture or a sum a reform has gone from.
            door("Game.reformCurrency(double,int)"), door("Game.acceptPreferredOffer(int)"), door("Game.fundPreferredOffer(int,boolean)"),
            door("Game.onTheOverdraft(int,double,Supplier,Object)"), door("Game.callLine(Debt,int)"), door("Game.fundPayIn(MoneyDraft)"),
            door("Game.fundDrawOut(MoneyDraft)"), door("Game.fundBuyPackages(Kind,MoneyDraft)"), door("Game.buyForeignCurrency(MoneyDraft,String)"),
            door("Game.sellForeignCurrency(MoneyDraft,String)"), door("Game.buyBack(Debt,MoneyDraft,double)"), door("Game.buyLandParcels(int,List)"),
            door("Game.handleForeignForCash(int,String,double,int,double,boolean)"),
            door("Game.handleForeignForCash(int,String,String,double,int,double,boolean)"), door("Game.paveRoads(int,long)"),
            door("Game.buildStack(int,BuildingsTemplate,long,boolean)"), door("Game.resolveBank(int)"), door("Game.defaultOnForeignDebt(int,String)"),
            door("Game.fitForCity(int,BuildingsTemplate,String)"), door("Game.handSiteAbroad(int,String)"), door("Game.demolish(int,BuildingsTemplate,long)"),
            door("Game.buyOutAndDemolish(int,BuildingsTemplate,long)"), door("Game.restartShell(int,int)"), door("Game.demolishShell(int,int)"),
            door("Game.fundBuyShares(int,int,MoneyDraft,double)"), door("Game.fundBuyBond(int,int,MoneyDraft,double)"),
            door("Game.fundSellShares(int,int,double,double)"), door("Game.fundSellBond(int,int,double,double)"),
            door("Game.fundCancelOrder(int,int)"), door("Game.fundCancelPackages(int,Kind)"),
            door("Borrowing.issue(Game,MoneyDraft,Ask,DebtQuote)"), door("GapFunding.issue(Game,Quote,Cap)"), door("GapFunding.issueThen(Game,Quote,Cap,Runnable)"),
            // Their bare forms.
            model("Game.reformCurrency(double)", IN_GAME, "Game"),
            model("Game.acceptPreferredOffer()", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.onTheOverdraft(double,Supplier)", IN_GAME, "Game"),
            model("Game.callLine(Debt)", IN_GAME, "Game"),
            model("Game.fundPayIn(double)", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.fundDrawOut(double)", IN_GAME, "Game"),
            model("Game.fundBuyPackages(double)", CHECKS),
            model("Game.fundBuyPackages(Kind,double)", IN_GAME, "Game"),
            model("Game.buyForeignCurrency(double)", "the playtest's city", "LongPlaytest"),
            model("Game.buyForeignCurrency(double,String)", IN_GAME, "Game"),
            model("Game.sellForeignCurrency(double)", CHECKS),
            model("Game.sellForeignCurrency(double,String)", IN_GAME, "Game"),
            model("Game.buyBack(Debt,double,double)", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.buyLandParcels(List)", IN_GAME, "Game"),
            model("Game.handleForeignForCash(String,double,int,double,boolean)", IN_GAME, "Game"),
            model("Game.handleForeignForCash(String,String,double,int,double,boolean)", IN_GAME, "Game"),
            model("Game.paveRoads(long)", "the auto-builder's; " + PLAYTEST, "AutoBuilder", "Game", "LongPlaytest"),
            model("Game.buildStack(BuildingsTemplate,long,boolean)", "the auto-builder's and the price index's reference city; " + PLAYTEST,
                    "AutoBuilder", "CpiReferenceFinding", "Game", "LongPlaytest"),
            model("Game.buildStack(BuildingsTemplate,long,boolean,int)", "the auto-builder's; " + IN_GAME, "AutoBuilder", "Game"),
            model("Game.resolveBank()", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.defaultOnForeignDebt(String)", IN_GAME, "Game"),
            model("Game.fitForCity(BuildingsTemplate,String)", IN_GAME, "Game"),
            model("Game.handSiteAbroad(String)", IN_GAME, "Game"),
            model("Game.demolish(BuildingsTemplate,long)", IN_GAME, "Game"),
            model("Game.buyOutAndDemolish(BuildingsTemplate,long)", IN_GAME, "Game"),
            model("Game.restartShell(int)", IN_GAME, "Game"),
            model("Game.demolishShell(int)", IN_GAME, "Game"),
            model("Game.fundBuyShares(int,double)", CHECKS),
            model("Game.fundBuyShares(int,double,double)", IN_GAME, "Game"),
            model("Game.fundBuyBond(int,double)", CHECKS),
            model("Game.fundBuyBond(int,double,double)", IN_GAME, "Game"),
            model("Game.fundSellShares(int,double)", CHECKS),
            model("Game.fundSellShares(int,double,double)", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.fundSellBond(int,double)", CHECKS),
            model("Game.fundSellBond(int,double,double)", IN_GAME, "Game"),
            // A cancellation frees the cash its order held and transfers none (TreasuryFund.handReserve()); its door counts the orders.
            model("Game.fundCancelOrder(int)", IN_GAME, "Game"),
            model("Game.fundCancelPackages(Kind)", IN_GAME, "Game"),
            // The routes the review named: land, a repurchase, the debt issues.
            model("Game.buyLandParcel(int)", "the auto-builder's; " + PLAYTEST, "AutoBuilder", "Game", "LongPlaytest"),
            model("Game.buyLandBlock()", CHECKS),
            model("Game.repurchaseDebt(Debt)", "the playtest's city", "LongPlaytest"),
            model("Game.handleTBillLogic(double,int,double)", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.handleTBillLogic(double,int,double,Cap)", "Borrow's and the funding quote's issues past their gate; " + IN_GAME,
                    "Borrowing", "Game", "GapFunding"),
            model("Game.handleMediumBondLogic(double,int,double)", "the playtest's city", "LongPlaytest"),
            model("Game.handleMediumBondLogic(double,int,double,Cap)", "Borrow's issue past its gate; " + IN_GAME, "Borrowing", "Game"),
            model("Game.handleLongBondLogic(double,int,double)", "the playtest's city", "LongPlaytest"),
            model("Game.handleLongBondLogic(double,int,double,Cap)", IN_GAME, "Game"),
            model("Game.handleLongBondLogic(double,int,double,Cap,boolean)", "Borrow's issue past its gate; " + IN_GAME, "Borrowing", "Game"),
            model("Game.handleLongBondForCash(double,int,double)", PLAYTEST, "Game", "LongPlaytest"),
            model("Game.handleLongBondForCash(double,int,double,Cap)", "the funding quote's issue past its gate, the auto-builder's; " + IN_GAME,
                    "AutoBuilder", "Game", "GapFunding"),
            model("Game.handleFloatingNoteLogic(double,int,double)", CHECKS),
            model("Game.handleFloatingNoteLogic(double,int,double,Cap)", "Borrow's issue past its gate; " + IN_GAME, "Borrowing", "Game"),
            model("Game.handleLinkedBondLogic(double,int,double)", CHECKS),
            model("Game.handleLinkedBondLogic(double,int,double,Cap)", "Borrow's issue past its gate; " + IN_GAME, "Borrowing", "Game"),
            model("Game.handleForeignLogic(String,double,int,double,boolean)", "the playtest's city", "LongPlaytest"),
            model("Game.handleForeignLogic(String,String,double,int,double,boolean)", "Borrow's issue past its gate; " + IN_GAME, "Borrowing", "Game"),
            // The doors' counter, which the window's watch reads: a screen calling it would count a gate no money passed (delta 8, 3).
            model("Game.gate(MoneyDraft[])", "the doors' own", "Borrowing", "Game", "GapFunding"),
            model("Borrowing.issue(Game,Ask,DebtQuote)", "its door's body", "Borrowing"),
            // The bank, the exchange, the order book and the fund: the month's markets, the load and the reform.
            model("Bank.buyBond(double,double)", "the bond market's clearing", "BondMarket"),
            model("Bank.sellBond(double,double)", "the bond market's clearing and the bank's own month", "Bank", "BondMarket"),
            model("Bank.issuePreferred(double,double,double)", "the offer accepted, behind its door, or the month's", "Game"),
            model("Bank.lend(double)", "the month's lending", "Game"),
            model("Bank.buyBackOwnShares(double)", "the exchange's month", "Exchange"),
            model("Bank.issueOwnShares(double)", "the exchange's month", "Exchange"),
            model("Exchange.takeMonth(Equity,HouseholdBalance,Bank,Companies,double[],double,double,int)", CHECKS),
            model("Exchange.takeMonth(Equity,HouseholdBalance,Bank,Companies,double[],double,double,int,double)", CHECKS),
            model("Exchange.takeMonth(Equity,HouseholdBalance,Bank,Companies,double[],double,double,int,double,double)", "the month's trading", "Exchange", "Game"),
            model("OrderBook.submit(String,Side,double,double,int,Clearing)", "the bond market's and the exchange's clearing", "BondMarket", "Exchange"),
            model("OrderBook.submit(String,Side,double,double,int,Clearing,boolean)", "the exchange's clearing", "Exchange", "OrderBook"),
            model("TreasuryFund.restore(State)", "the load", "Game"),
            model("TreasuryFund.reset()", "the fund's own fresh start", "TreasuryFund"),
            model("TreasuryFund.redenominate(double)", "the reform itself, behind its door", "Game"));

    static void gateGuard() throws Exception {
        out.println("\n--- 15. the gate: every money-moving call is pinned, a door marked Gated or one no screen makes, the screens call none bare,"
                + " and each door refuses an epoch a reform has gone from, on its own (REV-CUR1 delta 7, 8) ---");
        java.util.Map<String, java.lang.reflect.Method> bySig = new java.util.HashMap<>();
        java.util.Map<String, java.lang.reflect.Method> byCall = new java.util.HashMap<>();
        for (Class<?> c : OWNERS) {
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(m.getModifiers()) || m.isSynthetic()) continue;
                bySig.put(sig(m), m);
                byCall.put(c.getName().replace('.', '/') + "." + m.getName() + ":" + descriptor(m), m);
            }
        }
        java.util.Map<String, Move> pinned = new java.util.HashMap<>();
        java.util.Set<String> names = new java.util.HashSet<>();
        List<String> missing = new ArrayList<>(), unmarked = new ArrayList<>(), unlisted = new ArrayList<>();
        List<java.lang.reflect.Method> doors = new ArrayList<>();
        for (Move v : MOVES) {
            pinned.put(v.sig(), v);
            names.add(v.sig().substring(0, v.sig().indexOf('(')));
            java.lang.reflect.Method m = bySig.get(v.sig());
            if (m == null) { missing.add(v.sig()); continue; }
            if (!v.door()) continue;
            doors.add(m);
            boolean takes = false;
            for (Class<?> p : m.getParameterTypes()) takes |= p == int.class || p == MoneyDraft.class || p == GapFunding.Quote.class;
            if (!m.isAnnotationPresent(Game.Gated.class) || !takes) unmarked.add(v.sig());
        }
        assertTrue("every pinned call is a public method of its owner (" + MOVES.size() + " pinned; missing " + missing + ")", missing.isEmpty());
        assertTrue("every door of the " + doors.size() + " is marked Gated and takes the epoch, a draft or a quote: one unmarked is red here (" + unmarked + ")",
                unmarked.isEmpty() && doors.size() > 30);
        for (java.lang.reflect.Method m : bySig.values()) {
            String s = sig(m);
            Move v = pinned.get(s);
            if (m.isAnnotationPresent(Game.Gated.class) && (v == null || !v.door())) unlisted.add(s + " marked Gated, no door here");
            else if (v == null && names.contains(s.substring(0, s.indexOf('(')))) unlisted.add(s);
        }
        java.util.Collections.sort(unlisted);
        assertTrue("every Gated call on the owners is a door here, and every public overload of a pinned name is pinned (" + unlisted + ")", unlisted.isEmpty());

        // Every class in the tree read off its class file, the checks and benches aside (they drive the model from code): a screen calls
        // only doors, and any other class only the bare forms whose line names it.
        List<String> bare = new ArrayList<>(), others = new ArrayList<>();
        java.util.Set<String> reached = new java.util.TreeSet<>();
        int read = 0, screens = 0;
        for (java.util.Map.Entry<String, byte[]> c : classes("ham/citybuildersim/", true).entrySet()) {
            String path = c.getKey(), file = path.substring(path.lastIndexOf('/') + 1);
            String outer = file.replace(".class", "").replaceAll("[$].*", "");
            if (bench(file) || outer.endsWith("Check")) continue;
            boolean screen = path.startsWith("ui/") && path.indexOf('/', 3) < 0;
            read++;
            if (screen) screens++;
            String by = (screen ? "ui/" : "") + outer;
            for (String call : calls(c.getValue())) {
                java.lang.reflect.Method m = byCall.get(call);
                Move v = m == null ? null : pinned.get(sig(m));
                if (m == null || !names.contains(sig(m).substring(0, sig(m).indexOf('(')))) continue;
                if (v != null && v.door()) { if (screen) reached.add(v.sig()); continue; }
                if (screen) bare.add(by + " -> " + sig(m));
                else if (v == null || !v.callers().contains(by)) others.add(by + " -> " + sig(m));
            }
        }
        assertTrue("fixture: the tree's class files are read (" + read + "), the screens' among them (" + screens + "), reaching "
                + reached.size() + " of the doors", read > 1_000 && screens > 100 && reached.size() > doors.size() / 2);
        assertTrue("no screen calls a money-moving call but through its door (" + bare + ")", bare.isEmpty());
        assertTrue("no other class calls a bare form but those its line names (" + others + ")", others.isEmpty());

        // Each door, handed an epoch a reform has gone from, or a draft or a quote drawn before it, is refused by the gate itself: nothing
        // moves, no gate is counted passed, and the inbox says so.
        Game g = new Game(GameFiles.scratch("money-reform-gate"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        List<String> through = new ArrayList<>();
        boolean told, wrappers;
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
        } finally {
            System.setOut(was);
        }
        assertTrue("each of the " + doors.size() + " doors, in an epoch a reform has gone from, is refused by the gate and moves no money (" + through + ")",
                through.isEmpty());
        assertTrue("...and the inbox says the money was reformed, in one notice for them all, a month on too", told);
        assertTrue("the screens' checks and wrappers (current, inToday, inMoneyOf) count no gate, passed or refused: only a door does", wrappers);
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

    /** The methods a class file calls, owner.name:descriptor, read off its constant pool. */
    static List<String> calls(byte[] classFile) throws java.io.IOException {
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
            if (tag[i] != 10 && tag[i] != 11) continue;
            int[] ref = (int[]) pool[i], nameType = (int[]) pool[ref[1]];
            out.add(pool[((int[]) pool[ref[0]])[0]] + "." + pool[nameType[0]] + ":" + pool[nameType[1]]);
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
}
