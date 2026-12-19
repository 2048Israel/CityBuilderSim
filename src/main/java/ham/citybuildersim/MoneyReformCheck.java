package ham.citybuildersim;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
 *  15. the gate (REV-CUR1 delta 7 to 10): every call from outside the money classes (the city, Borrow, the funding quote, the bank, the
 *      exchange, the order book, the fund, an investor) into them pinned by its target's owner, name and full descriptor, read off
 *      the class files: a door marked Gated, a read with why, or a bare form with why and the classes that call it; any other is red.
 *      Each door refuses a gesture, a draft or a quote a reform has gone from, and counts no gate passed; a funding quote for nothing
 *      too. Each read is proved by its code: no path from it writes a field the money's print reads (delta 10).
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
        playtestWindow();
        playtestWindowCents();
        quotesInTheirOwnUnit();
        twinWindow();
        foreignAlone();
        modelGates();
        pressGates();
        gateGuard();
        heldBuildAndRefit();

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
        g.getCentralBank().advanceToTreasury(1000);
        g.publishDebtMarket();
        close("fixture: the treasury owes 1,000 in advances and the market reads it",
                g.getDebtManager().getAdvances(), 1000, 0);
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
        g.drawBitumen(10);
        double bitumenCost = g.getBitumenCost(), bitumenImported = g.getBitumenImported();
        assertTrue("fixture: the builders bought bitumen, some of it abroad", bitumenCost > 0 && bitumenImported > 0);
        double sale = 8_813_900.945420664, saleCents = g.cents(sale);   // the auction of LongPlaytest's seed 1, m1802, in the old money
        assertTrue("fixture: the reform by a hundred goes through", g.reformCurrencyForTest(100));
        close("a sale's proceeds round to the old cent over a hundred (CUR1)", g.cents(sale / 100), saleCents / 100, 1e-13);
        close("the roads' bitumen bought since the founding is a hundredth (CUR1)", g.getBitumenCost(), bitumenCost / 100, 1e-12);
        close("...and the part of it bought abroad", g.getBitumenImported(), bitumenImported / 100, 1e-12);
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
     * The playtest's watch on the window across a reform (CUR1: the 80's seeds 3, 5, 11 and 13 at m1801). The reform restates the
     * principal lent to the bank a hundredth; the watch restates what it read before the same way, so it sees nothing written off;
     * and restates it before a settle or an advance reads the city beside it (the 80 after 851e119c1: five seeds, m1801).
     */
    static void playtestWindow() {
        out.println("\n--- the playtest's watch on the window reads a reform as no principal written off ---");
        Game g = new Game(GameFiles.scratch("money-reform-window"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
        } finally {
            System.setOut(was);
        }
        CentralBank cb = g.getCentralBank();
        cb.setWindowCapacity(() -> 1e9);
        double lent = cb.advanceToBank(5_000_000), held = cb.getAdvancesToBank();
        // The reform is a month's first act, so the month's lines are cleared and the principal stands from the months before.
        cb.startMonth();
        LongPlaytest.WindowWatch watch = LongPlaytest.WindowWatch.on(g);
        assertTrue("fixture: the bank owes the window five million or more, from before this month, and the watch reads it",
                lent == 5_000_000 && held >= lent && cb.getAdvancedToBank() == 0 && cb.getRepaidByBank() == 0);
        assertTrue("fixture: the reform by a hundred goes through", g.reformCurrencyForTest(100));
        close("fixture: the principal is restated a hundredth", cb.getAdvancesToBank() * 100, held, 1e-6);
        // The month's settle is the first the watch hears of the reform, as in the 80's cities after 851e119c1: owed what stands, it
        // lends and repays nothing.
        double owed = cb.getAdvancesToBank();
        cb.settleWindow(owed);
        LongPlaytest.WindowWatch.Settle s = watch.last();
        assertTrue("fixture: the settle in the reform's month lends and repays nothing", s != null && cb.getAdvancesToBank() == owed);
        close("the settle in the reform's month opens on the principal as it stands", s.opened(), owed, MoneyAudit.CENT / 100);
        close("...and sees no principal moved in it or since it was last read",
                Math.abs(s.driftIn()) + Math.abs(s.driftSince()), 0, MoneyAudit.CENT / 100);
        close("the watch sees no principal moved without an advance or a repayment", watch.drift(), 0, MoneyAudit.CENT / 100);

        // ...and a second reform whose first word to the watch is an advance outside a settle, under collateral in the unit as it stands.
        g.getBank().setGovernmentCollateral(() -> 1e9 / g.getDenomination().getUnit());
        assertTrue("fixture: a second reform by a hundred goes through", g.reformCurrencyForTest(100));
        double under = LongPlaytest.WindowWatch.cap(g.getBank());
        assertTrue("fixture: the advance after it is lent", under > 0 && cb.advanceToBank(1_000) == 1_000);
        double window = cb.getAdvancesToBank() - cb.getWindowDeferred();
        close("the window after the advance answers to the collateral it was lent under, not a hundredth of it",
                watch.answersTo(window, under), under, MoneyAudit.CENT / 100);
    }

    /**
     * The playtest's window audit reads every cent in founding money, in the unit its figures were read in (REV-CUR1 delta 12, 2: a
     * write-off of ten cents flagged before a reform by a hundred and passed after it). Ten cents moved with no line, ten cents written
     * off (a loss, which a one-sided check would miss: REV-CUR1 delta 13), each read at the audit and in a settle, and a settle ten cents
     * past its collateral: each flags on both sides of the reform.
     */
    static void playtestWindowCents() {
        out.println("\n--- the playtest's window audit flags ten cents moved, written off or lent past on both sides of a reform ---");
        Game g = new Game(GameFiles.scratch("money-reform-window-cents"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            g.run();
        } finally {
            System.setOut(was);
        }
        CentralBank cb = g.getCentralBank();
        cb.setWindowCapacity(() -> 1e12);
        cb.advanceToBank(5_000_000);
        cb.startMonth();
        LongPlaytest.WindowWatch watch = LongPlaytest.WindowWatch.on(g);
        double[] government = new double[1];
        g.getBank().setGovernmentCollateral(() -> government[0]);
        for (boolean reformed : new boolean[] { false, true }) {
            String side = reformed ? "after the reform: " : "before a reform: ";
            if (reformed) assertTrue("fixture: the reform by a hundred goes through", g.reformCurrencyForTest(100));
            double tenCents = LongPlaytest.founding(g, 10 * MoneyAudit.CENT);
            // Collateral a thousand over the principal, so a step's own ten cents are all the audit reads.
            government[0] = 1;
            double perUnit = LongPlaytest.WindowWatch.cap(g.getBank());
            government[0] = (cb.getAdvancesToBank() + LongPlaytest.founding(g, 1_000)) / perUnit;
            double cap = LongPlaytest.WindowWatch.cap(g.getBank());
            // Each step opens a month of its own, read clean: the probe's months never turn, so the last step's lines would read as drift.
            cleanMonth(cb, watch);
            assertTrue(side + "fixture: a month read clean flags no write-off and nothing lent past", perUnit > 0
                    && !windowSays(g, LongPlaytest.WINDOW_WRITTEN_OFF) && !windowSays(g, LongPlaytest.WINDOW_LENT_PAST));
            // Ten cents lent and the month's lines cleared: the principal moved with no line to show for it.
            cb.advanceToBank(tenCents);
            cb.startMonth();
            assertTrue(side + "ten cents moved with no advance and no repayment flag at the audit", windowSays(g, LongPlaytest.WINDOW_WRITTEN_OFF));
            cleanMonth(cb, watch);
            cb.advanceToBank(tenCents);
            cb.startMonth();
            cb.settleWindow(cb.getAdvancesToBank());
            assertTrue(side + "...and in the settle that reads them", windowSays(g, LongPlaytest.WINDOW_WRITTEN_OFF));
            // A real write-off: ten cents of principal gone with no repayment, a loss, read at the audit and in a settle (REV-CUR1 delta 13).
            cleanMonth(cb, watch);
            writeOff(cb, tenCents);
            assertTrue(side + "ten cents written off with no repayment read as ten cents lost", Math.abs(watch.drift() + tenCents) < tenCents / 1e3);
            assertTrue(side + "...and flag at the audit", windowSays(g, LongPlaytest.WINDOW_WRITTEN_OFF));
            cleanMonth(cb, watch);
            writeOff(cb, tenCents);
            cb.settleWindow(cb.getAdvancesToBank());
            LongPlaytest.WindowWatch.Settle lost = watch.settles.get(watch.settles.size() - 1);
            assertTrue(side + "...and in the settle that reads them, as ten cents lost", Math.abs(lost.driftSince() + tenCents) < tenCents / 1e3);
            assertTrue(side + "...where they flag", windowSays(g, LongPlaytest.WINDOW_WRITTEN_OFF));
            // A settle that lends ten cents past the collateral.
            cleanMonth(cb, watch);
            cb.settleWindow(cap + tenCents);
            assertTrue(side + "fixture: the settle lends to ten cents past the collateral",
                    Math.abs(cb.getAdvancesToBank() - cb.getWindowDeferred() - cap - tenCents) < tenCents / 1e3);
            assertTrue(side + "a settle ten cents past its collateral flags", windowSays(g, LongPlaytest.WINDOW_LENT_PAST));
        }
    }

    /** Principal written down by this much with no repayment, the books cut as a lost loan cuts them (BankRulesCheck's write-off). */
    static void writeOff(CentralBank cb, double x) {
        double[] books = cb.toSaveArray();
        books[0] -= x;
        cb.restore(books);
    }

    /** A month's lines cleared and the watch reading the window afresh, as a turned month leaves them. */
    static void cleanMonth(CentralBank cb, LongPlaytest.WindowWatch watch) {
        cb.startMonth();
        watch.forget();
    }

    /** Whether the playtest's audit of the bank's funding says this of the city now. */
    static boolean windowSays(Game g, String finding) {
        LongPlaytest.findings.clear();
        LongPlaytest.auditBankFunding(g);
        boolean said = LongPlaytest.findings.containsKey(finding);
        LongPlaytest.findings.clear();
        return said;
    }

    /**
     * A sale's proceeds round in its own money's unit, at any unit permitted (REV-CUR1 delta 12, 1): the city's at the city's cent, a
     * foreign sale's at its founding unit's, where the model keeps it whatever the city's reforms. The trading town's quotes, a bill
     * at home and a dollar note and bond abroad, against the same town's before a city-only reform to a unit of a thousand and of
     * Denomination.MAX_UNIT; and a sum past a long's granules, which Math.round saturated. The bill's whole quote is compared at a
     * thousand: at the largest unit its sizing stops a lot short on Game.solveForCash's absolute 1e-9 of money, which MKT1's
     * proceeds dust replaces, so there its own proceeds are rounded at the city's cent instead.
     */
    static void quotesInTheirOwnUnit() {
        out.println("\n--- a sale's proceeds round in its own money's unit, up to the largest unit ---");
        // The town's months print to the debt check's sink, which its own main sets.
        if (DebtMoneysCheck.quiet == null) DebtMoneysCheck.quiet = new PrintStream(java.io.OutputStream.nullOutputStream());
        Game g = DebtMoneysCheck.town("money-reform-quotes", false);
        double lot = g.fundingLot("Note"), ask = 1_000 * lot;
        DebtQuote home = g.quoteTBill(ask, 6, lot), abroad = g.quoteForeign("Note", DebtMoneysCheck.USD_ASK, 6, 100),
                bond = g.quoteForeign("Term", DebtMoneysCheck.USD_ASK, 10, 100);
        assertTrue("fixture: the bill, the dollar note and the dollar bond each raise money",
                home.cashReceived() > 0 && abroad.cashReceived() > 0 && bond.cashReceived() > 0);
        double unit = 1;
        for (double by : new double[] { 1e3, Denomination.MAX_UNIT / 1e3 }) {
            assertTrue("fixture: a city-only reform by " + by + " goes through", g.reformCurrencyForTest(by));
            unit *= by;
            String at = String.format(java.util.Locale.ROOT, "at a unit of %.0e: ", unit);
            DebtQuote abroadNow = g.quoteForeign("Note", DebtMoneysCheck.USD_ASK, 6, 100);
            DebtQuote bondNow = g.quoteForeign("Term", DebtMoneysCheck.USD_ASK, 10, 100);
            if (unit == 1e3) sameCash(at + "the bill raises what it raised before the reforms, in the new money",
                    g.quoteTBill(ask / unit, 6, g.fundingLot("Note")).cashReceived() * unit, home.cashReceived());
            sameCash(at + "the bill's proceeds, in the new money, round to the cash it booked before the reforms",
                    g.cents(home.auction().proceeds() / unit) * unit, home.cashReceived());
            sameCash(at + "...and the dollar note the same dollars, its cent its own money's",
                    abroadNow.cashReceived(), abroad.cashReceived());
            sameCash(at + "...and the dollar bond", bondNow.cashReceived(), bond.cashReceived());
        }
        double past = 1e16;
        sameCash("a sum of more granules than a long holds rounds to itself, not to the long's end", Game.cents(past, 1), past);
    }

    /** Two sums of cash agree to a millionth of a millionth of their size; the line prints what parts them. */
    static void sameCash(String label, double now, double before) {
        double gap = now - before;
        boolean ok = Math.abs(gap) <= 1e-12 * Math.abs(before);
        if (!ok) fails++;
        out.printf("%-72s %s  %.6g, %.3g from %.6g%n", label, ok ? "OK" : "FAIL", now, gap, before);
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

    /* ----- 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 10, 2026-12-15) -----
       Since delta 9 the pins are edges, read off the class files: every call a class outside the money classes makes into them (the checks
       aside, which drive the model from code; the benches are read) is on EDGES, at the end of this file, by its target's signature: a door, a read
       with why, or a bare form with why and the classes that make it. A call not there is red, whatever its name or annotation, so a new
       signature from a screen into the model is reviewed before it ships; so is a new class calling a bare form, or a screen calling one.
       Since delta 10 a pin is the owner, the name and the full descriptor, so a new overload is a new edge; and a read is proved by its
       code (Flow): no path from it writes a field the window's money print reads. */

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

    /**
     * Every method, constructor and field of the owners and their nested classes, inherited public ones too, by its pin: the owner, the
     * name and the full descriptor. Two members on one pin go in `shared` (REV-CUR1 delta 10: a pin of simple names kept one overload of
     * two, so a new Borrowing.quote(Game, Auction.Ask) would have passed as the pinned Borrowing.quote(Game, Borrowing.Ask)).
     */
    static Map<String, java.lang.reflect.Member> members(List<String> shared) {
        Map<String, java.lang.reflect.Member> all = new java.util.HashMap<>();
        Map<String, String> whose = new java.util.HashMap<>();
        List<Class<?>> classes = new ArrayList<>(OWNERS);
        for (int i = 0; i < classes.size(); i++) classes.addAll(List.of(classes.get(i).getDeclaredClasses()));
        for (Class<?> c : classes) {
            String owner = c.getName().replace('.', '/');
            List<java.lang.reflect.Executable> xs = new ArrayList<>(List.of(c.getDeclaredMethods()));
            xs.addAll(List.of(c.getMethods()));
            xs.addAll(List.of(c.getDeclaredConstructors()));
            for (java.lang.reflect.Executable x : xs) {
                String name = x instanceof java.lang.reflect.Constructor ? "<init>" : x.getName(), desc = descriptor(x);
                pinOnce(all, whose, shared, pin(owner, name, desc), x, owner + "." + name + ":" + desc);
            }
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                String desc = descriptor(f.getType());
                pinOnce(all, whose, shared, pin(owner, f.getName(), desc), f, owner + "." + f.getName() + "=" + desc);
            }
        }
        return all;
    }

    /** A member on its pin; a second member, by another owner, name or descriptor, on the same pin is named in `shared`. */
    private static void pinOnce(Map<String, java.lang.reflect.Member> all, Map<String, String> whose, List<String> shared, String pin,
            java.lang.reflect.Member m, String exact) {
        String was = whose.putIfAbsent(pin, exact);
        if (was != null && !was.equals(exact)) shared.add(pin + " (" + was + ", " + exact + ")");
        all.putIfAbsent(pin, m);
    }

    /**
     * A member's pin: its owner, its name and its full descriptor, the tree's types below the package and nested ones with their enclosing
     * type, the JDK's qualified (Game.quote(Borrowing.Ask)DebtQuote, Bank.cash=double).
     */
    static String pin(String owner, String name, String desc) {
        if (!desc.startsWith("(")) return typeName(owner) + "." + name + "=" + type(desc);
        StringBuilder s = new StringBuilder(typeName(owner)).append('.').append(name).append('(');
        int i = 1;
        while (desc.charAt(i) != ')') {
            int from = i;
            while (desc.charAt(i) == '[') i++;
            i = desc.charAt(i) == 'L' ? desc.indexOf(';', i) + 1 : i + 1;
            s.append(s.charAt(s.length() - 1) == '(' ? "" : ",").append(type(desc.substring(from, i)));
        }
        return s.append(')').append(type(desc.substring(i + 1))).toString();
    }

    /** One type of a descriptor, as a pin names it. */
    static String type(String d) {
        int dims = 0;
        while (d.charAt(dims) == '[') dims++;
        String t = switch (d.charAt(dims)) {
            case 'I' -> "int"; case 'J' -> "long"; case 'D' -> "double"; case 'F' -> "float"; case 'Z' -> "boolean";
            case 'B' -> "byte"; case 'C' -> "char"; case 'S' -> "short"; case 'V' -> "void";
            default -> typeName(d.substring(dims + 1, d.length() - 1));
        };
        return t + "[]".repeat(dims);
    }

    /** A class's name in a pin: the tree's below the package, sectors.Mining, Borrowing.Ask; the JDK's whole, java.util.List. */
    static String typeName(String internal) {
        String s = internal.startsWith("ham/citybuildersim/") ? internal.substring("ham/citybuildersim/".length()) : internal;
        return s.replace('/', '.').replace('$', '.');
    }

    /** A call read off a class file, owner/name:descriptor (a field's owner/name=descriptor), by its pin. */
    static String edgeSig(String ref) {
        boolean field = ref.contains("=") && !ref.contains(":");
        int mark = ref.indexOf(field ? '=' : ':'), dot = ref.lastIndexOf('.', mark);
        return pin(ref.substring(0, dot), ref.substring(dot + 1, mark), ref.substring(mark + 1));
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
                + " bare form with why and its callers, each by its owner, name and full descriptor; each door refuses an epoch a reform has"
                + " gone from, and no read writes money on any path (REV-CUR1 delta 7 to 10) ---");
        List<String> twice = new ArrayList<>();
        Map<String, Edge> pinned = edges(twice);
        List<String> shared = new ArrayList<>();
        Map<String, java.lang.reflect.Member> members = members(shared);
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
        assertTrue("every member of the money classes (" + members.size() + ") has its own pin, its owner, name and full descriptor: no two share"
                + " one (" + shared + ")", shared.isEmpty() && members.size() > 4_000);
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
        List<String> through = new ArrayList<>();
        boolean told, wrappers, zero, seesBank;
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
                    through.add(pin(m) + " threw " + e.getCause());
                    continue;
                }
                if (g.gatesRefused() != refused + 1 || g.gatesPassed() != passed || !java.util.Arrays.equals(before, g.moneyPrint())) through.add(pin(m));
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
        assertTrue("the window's money print sees the bank's cash: the bank paying its window's interest moves it", seesBank);
        readsProved(pinned, members, doors);
    }

    private static void heldBuildAndRefit() {
        Game g = new Game(GameFiles.scratch("money-reform-held-build-and-refit"));
        PrintStream was = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        boolean ready, unchanged, heldRun, heldRefit, heldFunding, heldGesture, fresh;
        try {
            g.run();
            BuildingManager buildings = g.getBuildingManager();
            BuildingsTemplate bakery = buildings.getTemplateByName("Bakery");
            if (buildings.getStack(bakery) == null) buildings.addStack(bakery, 1, true);
            String drive = FittingCheck.DRIVE;
            buildings.getStack(bakery).setUnfitted(drive, 1);
            Map<BuildingsTemplate, Long> requests = Map.of(buildings.getTemplateByName("Gravel Road"), 1L);
            Game.BuildRun run = g.quoteBuildRun(requests);
            Game.CityRefit fitting = g.quoteCityRefit(bakery, drive);
            Auction.Cap cap = Auction.Cap.FILL;
            g.setCashForTest(run.readyInvoice() - 1);
            GapFunding.Quote bill = GapFunding.bill(g, 1, Game.BUILD_NOTE_MONTHS, cap);
            int before = g.moneyEpoch();
            ready = run.ready() == 1 && run.readyInvoice() > 1 && fitting.cost() > 0 && bill.covers();
            g.reformCurrencyForTest(10);
            int now = g.moneyEpoch();
            Game.BuildRun currentRun = g.quoteBuildRun(requests);
            Game.CityRefit currentFitting = g.quoteCityRefit(bakery, drive);
            double[] print = g.moneyPrint();
            int receipts = g.getReceiptSerial();
            long refused = g.gatesRefused();
            heldRun = g.placeBuildRun(now, run, null, null) == null;
            heldRefit = g.placeCityRefit(now, fitting).refusal() != null;
            heldFunding = g.placeBuildRun(now, currentRun, bill, cap) == null;
            heldGesture = g.placeBuildRun(before, currentRun, null, null) == null
                    && g.placeCityRefit(before, currentFitting).refusal() != null;
            unchanged = g.gatesRefused() == refused + 5 && java.util.Arrays.equals(print, g.moneyPrint())
                    && g.getReceiptSerial() == receipts && g.getFittings().onSite(bakery.getId(), drive) == 0;
            g.setCashForTest(Founding.WEALTHY_CASH / 10);
            Game.BuildRunResult built = g.placeBuildRun(now, g.quoteBuildRun(requests), null, null);
            Game.CityRefitResult fitted = g.placeCityRefit(now, g.quoteCityRefit(bakery, drive));
            fresh = built.placed() == 1 && fitted.refusal() == null && fitted.replacement() == null
                    && g.getFittings().onSite(bakery.getId(), drive) == 1;
        } finally {
            System.setOut(was);
        }
        assertTrue("fixture: the held build, fitting and capped bill were valid before the reform", ready);
        assertTrue("an old build offer, refit offer, funding quote and gesture are each refused", heldRun && heldRefit && heldFunding && heldGesture);
        assertTrue("the five refusals kept cash, debt, and construction unchanged", unchanged);
        assertTrue("a fresh offer and gesture can build and fit once in the new unit", fresh);
    }

    /**
     * Every pinned read proved by its code, not tried (REV-CUR1 delta 10): no path from it, through any override, callee or callback it may
     * run, writes a field the window's money print reads (Flow). Delta 9 ran each read once with plain arguments and counted a throw as a
     * try, so one that returned at a null on its first line passed whatever it did after: Game.homesDestroyed, pinned a read, spends the
     * city's cash, and is a bare form now. The doors are the other side: the proof sees each move money, or run the order it is handed.
     */
    static void readsProved(Map<String, Edge> pinned, Map<String, java.lang.reflect.Member> members, List<java.lang.reflect.Method> doors) throws Exception {
        Flow flow = new Flow(classes("ham/citybuildersim/", true));
        flow.moneyFrom(Flow.PRINT, Flow.PRICES);
        flow.solve();
        flow.settle();
        String h = "ham/citybuildersim/";
        boolean holdings = flow.money.containsAll(List.of(h + "Game.cash=D", h + "Bank.cash=D", h + "TreasuryFund.cash=D", h + "ForeignAccounts.vault=[D",
                h + "Debt.outstandingPrincipal=D", h + "Equity$Listing.cityShares=D", h + "LoanPackage$Sold.balance=D", h + "TreasuryFund$HandOrder.amount=D"));
        Flow.Meth pays = flow.method(h + "Game.subtractCash:(D)V"), payIn = flow.method(h + "Game.fundPayIn:(D)D");
        List<String> writes = new ArrayList<>(), blind = new ArrayList<>();
        int proved = 0, jdk = 0;
        for (Edge e : pinned.values()) {
            if (!e.kind().equals("read") || !(members.get(e.sig()) instanceof java.lang.reflect.Executable x)) continue;
            java.util.Set<Flow.Meth> runs = flow.implementations(x.getDeclaringClass().getName().replace('.', '/'),
                    x instanceof java.lang.reflect.Constructor ? "<init>" : x.getName(), descriptor(x));
            if (runs.isEmpty()) jdk++;
            else proved++;
            for (Flow.Meth m : runs) if (m.why != null) writes.add(e.sig() + ": " + flow.path(m));
        }
        for (java.lang.reflect.Method d : doors) {
            boolean moves = false;
            for (Flow.Meth m : flow.implementations(d.getDeclaringClass().getName().replace('.', '/'), d.getName(), descriptor(d))) moves |= m.why != null || m.runs != 0;
            if (!moves) blind.add(pin(d));
        }
        assertTrue("fixture: the money is what the window's print reads, the market's prices aside (" + flow.money.size() + " fields): the city's,"
                + " the bank's and the fund's cash, the vault, the debts' principal, the city's shares, its loans' and its orders among them",
                holdings && flow.money.size() > 30);
        assertTrue("fixture: the proof sees the city's cash written, by subtractCash through treasuryPays and by fundPayIn itself",
                pays != null && payIn != null && flow.path(pays).endsWith("writes Game.cash=D") && flow.path(payIn).endsWith("writes Game.cash=D"));
        assertTrue("every read of the " + (proved + jdk) + " (" + jdk + " the JDK's own, an enum's name or order) is proved by its code: no path from it, any"
                + " override, callee or callback it may run, writes the money (" + writes + ")", writes.isEmpty() && proved > 1_000);
        assertTrue("every door of the " + doors.size() + " is seen moving money, or running the order it is handed: the proof reaches the money"
                + " through them (" + blind + ")", blind.isEmpty() && doors.size() > 30);
    }

    /** A method or a constructor by its pin, as EDGES names it. */
    static String pin(java.lang.reflect.Executable x) {
        return pin(x.getDeclaringClass().getName().replace('.', '/'), x instanceof java.lang.reflect.Constructor ? "<init>" : x.getName(), descriptor(x));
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
            else if (p == Game.BuildRun.class) a[i] = g.quoteBuildRun(Map.of());
            else if (p == Game.CityRefit.class) a[i] = g.quoteCityRefit(null, null);
            else if (p == GapFunding.Quote.class) a[i] = quote;
            else if (p == Auction.Cap.class) a[i] = Auction.Cap.DEFAULT;
            else if (p == Borrowing.Ask.class) a[i] = new Borrowing.Ask("Term", null, 10, 1, Auction.Cap.DEFAULT, false, false);
            else if (p == Runnable.class) a[i] = (Runnable) () -> g.setCashForTest(g.getCash() + 1);
            else if (p == java.util.function.Supplier.class) a[i] = (java.util.function.Supplier<Object>) () -> { g.setCashForTest(g.getCash() + 1); return null; };
        }
        return a;
    }

    /** A method's or a constructor's descriptor, as a class file names it. */
    static String descriptor(java.lang.reflect.Executable x) {
        StringBuilder s = new StringBuilder("(");
        for (Class<?> p : x.getParameterTypes()) s.append(descriptor(p));
        return s.append(')').append(x instanceof java.lang.reflect.Method m ? descriptor(m.getReturnType()) : "V").toString();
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

    /* ----- 15's proof: what a method can write, read off the class files (REV-CUR1 delta 10, 2026-12-15) ----- */

    /**
     * What a method can write, read off the tree's class files: whether any path from it writes a field the window's money print reads.
     * WHY: delta 9 tried each pinned read once with plain arguments and counted a throw as a try, so a read that returned at a null on its
     * first line passed whatever it did after. Here every method's code is run over values marked by where they came from (a money
     * field's collection or array, made here, read off a field and which, a callback made here, a parameter): a call takes its callee's
     * summary, a virtual call in the tree reaches every override below its owner, a callback made on the path counts as run, one handed in
     * is its caller's, and one read off a field may be any callback stored in the fields it came from. The harness's own code (the
     * checks, benches, probes and fixtures, the long playtest, the tools) is left out: the game never runs it.
     */
    static final class Flow {
        /** The window's money print: the fields it reads, on any path, are the money. */
        static final String PRINT = "ham/citybuildersim/Game.moneyPrint:()[D";
        /**
         * The market's prices the print values the holdings at, and their inputs, not followed: a bond's model price, the bank's share
         * mark and volatility, the policy rate, a debt's sum in the local money, the exchange rates. Writing one moves no holding, and
         * the curve's cache and the debt market's inputs are written by many reads as they price.
         */
        static final java.util.Set<String> PRICES = java.util.Set.of("ham/citybuildersim/Game.bankVolatility:()D", "ham/citybuildersim/Exchange.cityMark:(I)D",
                "ham/citybuildersim/BondMarket.modelPrice:(Lham/citybuildersim/CorporateBond;I)D", "ham/citybuildersim/DebtManager.getPolicyRate:()D",
                "ham/citybuildersim/Debt.inLocal:(D)D", "ham/citybuildersim/ForeignAccounts.rate=D", "ham/citybuildersim/ForeignAccounts.usdPer=[D");

        /** A value's marks: a money field's collection or array, made here, read off a field, a callback made here; its parameters' from bit P. */
        static final int MONEY = 1, FRESH = 2, FIELD = 4, MADE = 8, P = 4;
        /** The marks' own half of a value; the half above is where it came from (Flow.originOf). */
        static final long LOW = 0xffffffffL;
        /** The JDK's methods that write the collection, map, array or box they are called on (or, static, the one handed first; arraycopy's third). */
        static final java.util.regex.Pattern MUTATE = java.util.regex.Pattern.compile("add|addAll|addFirst|addLast|offer|offerFirst|offerLast|push|put|putAll"
                + "|putIfAbsent|putFirst|putLast|compute|computeIfAbsent|computeIfPresent|merge|remove|removeAll|removeIf|removeFirst|removeLast"
                + "|removeFirstOccurrence|removeLastOccurrence|retainAll|clear|set|setAll|setValue|replace|replaceAll|sort|poll|pollFirst|pollLast"
                + "|pollFirstEntry|pollLastEntry|pop|drainTo|getAndSet|getAndAdd|addAndGet|incrementAndGet|decrementAndGet|getAndIncrement"
                + "|getAndDecrement|accumulateAndGet|getAndAccumulate|updateAndGet|getAndUpdate|lazySet|compareAndSet|weakCompareAndSet.*|setPlain"
                + "|setOpaque|setRelease|flip|fill|shuffle|reverse|swap|rotate|copy|arraycopy|parallelSort|parallelSetAll|parallelPrefix");

        static final class Cls {
            String name, sup;
            final List<String> ifaces = new ArrayList<>();
            final Map<String, Integer> fields = new HashMap<>();
            final Map<String, Meth> methods = new HashMap<>();
            Object[] pool;
            int[] tag;
            final List<int[]> bsm = new ArrayList<>();
        }

        static final class Meth {
            Cls cls;
            String name, desc;
            int flags, maxStack, maxLocals;
            byte[] code;
            int[] handlers = new int[0];
            /** The summary: what it returns (marks), the parameters it writes or runs, the fields it may keep a parameter in or return. */
            int ret, mutates, runs;
            final Map<String, Integer> keeps = new HashMap<>();
            final Set<String> retFields = new HashSet<>();
            String why;
            /** Read off its code once: the fields it reads, the methods it calls, the callbacks it makes. */
            Set<String> reads;
            Set<Meth> calls, made;
            String id() { return cls.name + "." + name + ":" + desc; }
        }

        final Map<String, Cls> classes = new HashMap<>();
        final Map<String, Set<String>> below = new HashMap<>();
        final Map<String, Boolean> functional = new HashMap<>();
        final Set<String> money = new HashSet<>();
        /** The callbacks stored in a field, by the field, and each callback's types. */
        final Map<String, Set<Meth>> held = new HashMap<>();
        final Map<Meth, Set<String>> ifaceOf = new HashMap<>();
        final Map<Meth, Set<Meth>> callers = new HashMap<>();
        final Map<String, Set<Meth>> users = new HashMap<>(), sourcedBy = new HashMap<>();
        final List<String> grown = new ArrayList<>(), grownHeld = new ArrayList<>();

        Flow(Map<String, byte[]> files) throws java.io.IOException {
            for (Map.Entry<String, byte[]> e : files.entrySet()) {
                if (harness(e.getKey())) continue;
                Cls c = parse(e.getValue());
                classes.put(c.name, c);
            }
            for (Cls c : classes.values()) {
                if (c.sup != null) below.computeIfAbsent(c.sup, k -> new HashSet<>()).add(c.name);
                for (String i : c.ifaces) below.computeIfAbsent(i, k -> new HashSet<>()).add(c.name);
            }
            for (Cls c : classes.values()) for (Meth m : c.methods.values()) {
                if (m.code == null) continue;
                for (int pc = 0; pc < m.code.length; pc += length(m.code, pc)) {
                    int op = m.code[pc] & 0xff;
                    if (op >= 0xb2 && op <= 0xb5) {
                        String f = field(c, u2(m.code, pc + 1));
                        if (f != null) users.computeIfAbsent(f, k -> new HashSet<>()).add(m);
                    }
                }
            }
        }

        void addMoney(String f) { if (!cursor(f) && holds(f.substring(f.indexOf('=') + 1)) && money.add(f)) grown.add(f); }

        void hold(String f, Collection<Meth> ts) {
            Set<Meth> h = held.computeIfAbsent(f, k -> new HashSet<>());
            if (h.addAll(ts)) grownHeld.add(f);
        }

        /** An iterator's own fields are its place in a walk, not money. */
        boolean cursor(String f) {
            return below(f.substring(0, f.lastIndexOf('.', f.indexOf('='))), "java/util/Iterator");
        }

        /** Whether class `c` is `t` or below it in the tree. */
        boolean below(String c, String t) {
            Deque<String> up = new ArrayDeque<>(List.of(c));
            Set<String> seen = new HashSet<>();
            while (!up.isEmpty()) {
                String x = up.poll();
                if (x.equals(t)) return true;
                Cls k = classes.get(x);
                if (k == null || !seen.add(x)) continue;
                if (k.sup != null) up.add(k.sup);
                up.addAll(k.ifaces);
            }
            return false;
        }

        /** Whether a value of this type can be or hold a callback: a functional interface, or a collection, array or Object. */
        boolean carries(String desc) {
            return holds(desc) || desc.startsWith("L") && functional(desc.substring(1, desc.length() - 1));
        }

        /** Whether a field of this type holds values of its own: an array, the JDK's collections, maps and boxes, the tree's own collections. */
        boolean holds(String desc) {
            if (desc.startsWith("[")) return true;
            if (!desc.startsWith("L")) return false;
            String t = desc.substring(1, desc.length() - 1);
            if (t.startsWith("java/")) return !t.startsWith("java/lang/") || t.equals("java/lang/Object");
            for (String s : supertypes(t)) if (s.startsWith("java/util/")) return true;
            return false;
        }

        Set<String> supertypes(String c) {
            Set<String> out = new LinkedHashSet<>();
            Deque<String> up = new ArrayDeque<>(List.of(c));
            while (!up.isEmpty()) {
                String x = up.poll();
                if (!out.add(x)) continue;
                Cls k = classes.get(x);
                if (k == null) {
                    try {
                        Class<?> j = Class.forName(x.replace('/', '.'), false, Flow.class.getClassLoader());
                        if (j.getSuperclass() != null) up.add(j.getSuperclass().getName().replace('.', '/'));
                        for (Class<?> i : j.getInterfaces()) up.add(i.getName().replace('.', '/'));
                    } catch (ClassNotFoundException | LinkageError e) {
                        // not on the class path: nothing above it is followed
                    }
                    continue;
                }
                if (k.sup != null) up.add(k.sup);
                up.addAll(k.ifaces);
            }
            return out;
        }

        /** An interface with one abstract method: a call on it runs a callback. */
        boolean functional(String t) {
            return functional.computeIfAbsent(t, k -> abstractMethod(k) != null);
        }

        /** A functional interface's one abstract method, name:descriptor, or null. */
        static String abstractMethod(String t) {
            try {
                Class<?> c = Class.forName(t.replace('/', '.'), false, Flow.class.getClassLoader());
                if (!c.isInterface()) return null;
                String one = null;
                for (java.lang.reflect.Method x : c.getMethods()) {
                    if (!java.lang.reflect.Modifier.isAbstract(x.getModifiers())) continue;
                    try {
                        Object.class.getMethod(x.getName(), x.getParameterTypes());
                        continue;
                    } catch (NoSuchMethodException e) {
                        // not one of Object's
                    }
                    if (one != null) return null;
                    one = x.getName() + ":" + MoneyReformCheck.descriptor(x);
                }
                return one;
            } catch (ClassNotFoundException | LinkageError e) {
                return null;
            }
        }

        /** The fields `root` reads on any path, its callbacks' too: the money. */
        void moneyFrom(String root, Set<String> prices) {
            Deque<Meth> work = new ArrayDeque<>(List.of(method(root)));
            Set<Meth> seen = new HashSet<>(work);
            for (String p : prices) { Meth x = p.contains(":") ? method(p) : null; if (x != null) seen.add(x); else if (p.contains(":")) throw new IllegalStateException("no " + p); }
            while (!work.isEmpty()) {
                Meth m = work.pop();
                if (m.code == null) continue;
                scan(m);
                for (String f : m.reads) if (!cursor(f) && !prices.contains(f)) money.add(f);
                List<Meth> next = new ArrayList<>(m.calls);
                next.addAll(m.made);
                for (Meth t : next) if (seen.add(t)) work.add(t);
            }
        }

        /** The harness's own code, which the game never runs: the checks, benches, probes and fixtures, the long playtest, the tools. */
        static boolean harness(String path) {
            String base = path.replaceAll(".*/", "").replaceAll("[$.].*", "");
            return path.startsWith("tools/") || base.equals("LongPlaytest") || base.endsWith("Check") || base.endsWith("Bench") || base.endsWith("Probe") || base.endsWith("Fixture");
        }

        /** The declared type of a method's i-th argument, `this` first for an instance method; null for a primitive. */
        static String paramType(Meth t, int i) {
            boolean stat = (t.flags & 0x0008) != 0;
            if (!stat && i == 0) return t.cls.name;
            List<String> ps = params(t.desc);
            int k = i - (stat ? 0 : 1);
            if (k < 0 || k >= ps.size() || !ps.get(k).startsWith("L")) return null;
            return ps.get(k).substring(1, ps.get(k).length() - 1);
        }

        /** Set while settling: a call passes on no cause, so each method's cause is its own. */
        boolean settling;

        /** After the solve: each method's own writes in the settled state, then every caller of a writer, so no cycle of calls keeps a cause alive that has gone. */
        void settle() {
            settling = true;
            for (Cls c : classes.values()) for (Meth m : c.methods.values()) run(m);
            settling = false;
            Deque<Meth> work = new ArrayDeque<>();
            for (Cls c : classes.values()) for (Meth m : c.methods.values()) if (m.why != null) work.add(m);
            while (!work.isEmpty()) {
                Meth t = work.poll();
                for (Meth c : callers.getOrDefault(t, Set.of())) if (c.why == null) { c.why = "via " + t.id(); work.add(c); }
            }
        }

        /** Every method's summary, to a fixed point: a method runs again when a callee's summary, the money or a field's callbacks it reads grow. */
        void solve() {
            Deque<Meth> work = new ArrayDeque<>();
            for (Cls c : classes.values()) work.addAll(c.methods.values());
            Set<Meth> queued = new HashSet<>(work);
            while (!work.isEmpty()) {
                Meth m = work.pop();
                queued.remove(m);
                int ret = m.ret, mut = m.mutates, runs = m.runs, keeps = m.keeps.hashCode(), fields = m.retFields.size();
                boolean was = m.why != null;
                run(m);
                for (String f : grown) for (Meth x : users.getOrDefault(f, Set.of())) if (queued.add(x)) work.add(x);
                for (String f : grownHeld) for (Meth x : sourcedBy.getOrDefault(f, Set.of())) if (queued.add(x)) work.add(x);
                grown.clear();
                grownHeld.clear();
                if (ret != m.ret || mut != m.mutates || runs != m.runs || keeps != m.keeps.hashCode() || fields != m.retFields.size() || was != (m.why != null)) {
                    for (Meth c : callers.getOrDefault(m, Set.of())) if (queued.add(c)) work.add(c);
                }
            }
        }

        Meth method(String id) {
            int dot = id.lastIndexOf('.', id.indexOf(':'));
            Cls c = classes.get(id.substring(0, dot));
            return c == null ? null : c.methods.get(id.substring(dot + 1, id.indexOf(':')) + ":" + id.substring(id.indexOf(':') + 1));
        }

        /** The chain from `m` to its first money write. */
        String path(Meth m) {
            StringBuilder s = new StringBuilder();
            Set<Meth> seen = new HashSet<>();
            while (m != null && m.why != null && seen.add(m)) {
                s.append(s.length() > 0 ? " > " : "").append(m.cls.name.replace("ham/citybuildersim/", "")).append('.').append(m.name);
                if (!m.why.startsWith("via ")) { s.append(": ").append(m.why); break; }
                m = method(m.why.substring(4));
            }
            return s.toString();
        }

        // ----- the run of one method's code over marked values -----

        /** Read off a method's code once: the fields it reads, the methods it calls, the callbacks it makes (lambdas, references, functional objects). */
        void scan(Meth m) {
            if (m.reads != null) return;
            m.reads = new HashSet<>();
            m.calls = new HashSet<>();
            m.made = new HashSet<>();
            if (m.code == null) return;
            for (int pc = 0; pc < m.code.length; pc += length(m.code, pc)) {
                int op = m.code[pc] & 0xff;
                if (op == 0xb2 || op == 0xb4) { String f = field(m.cls, u2(m.code, pc + 1)); if (f != null) m.reads.add(f); }
                if (op >= 0xb6 && op <= 0xb9) m.calls.addAll(targets(op, m.cls, u2(m.code, pc + 1)));
                if (op == 0xba) {
                    int[] indy = (int[]) m.cls.pool[u2(m.code, pc + 1)];
                    String d = (String) m.cls.pool[((int[]) m.cls.pool[indy[1]])[1]];
                    String rt = d.substring(d.indexOf(')') + 1);
                    int[] b = m.cls.bsm.get(indy[0]);
                    for (int i = 1; i < b.length; i++) {
                        if (m.cls.tag[b[i]] != 15) continue;
                        for (Meth t : handle(m.cls, b[i])) {
                            m.made.add(t);
                            if (rt.startsWith("L")) ifaceOf.computeIfAbsent(t, k -> new HashSet<>()).add(rt.substring(1, rt.length() - 1));
                        }
                    }
                }
                if (op == 0xbb) {
                    String c = (String) m.cls.pool[((int[]) m.cls.pool[u2(m.code, pc + 1)])[0]];
                    if (!classes.containsKey(c)) continue;
                    for (String s : supertypes(c)) {
                        if (s.equals(c) || !functional(s)) continue;
                        String one = abstractMethod(s);
                        Meth t = resolve(c, one.substring(0, one.indexOf(':')), one.substring(one.indexOf(':') + 1));
                        if (t == null || t.code == null) continue;
                        m.made.add(t);
                        ifaceOf.computeIfAbsent(t, k -> new HashSet<>()).add(s);
                    }
                }
            }
        }

        void bad(Meth m, String why) { if (m.why == null) m.why = why; }

        void call(Meth m, Meth t) {
            callers.computeIfAbsent(t, k -> new HashSet<>()).add(m);
            if (!settling && t.why != null) bad(m, "via " + t.id());
        }

        /** The fields a callback `m` runs off a field may have come from: those it reads, and those its callees return. */
        Set<String> sources(Meth m) {
            Set<String> s = new HashSet<>();
            for (String f : m.reads) if (carries(f.substring(f.indexOf('=') + 1))) s.add(f);
            for (Meth t : m.calls) s.addAll(t.retFields);
            return s;
        }

        /** A value stored in field `f` (or in a collection read off it): the callbacks it may be are held there. */
        void storeInto(Meth m, String f, long v, Set<String> src) {
            if (!carries(f.substring(f.indexOf('=') + 1))) return;
            if ((v & ~(MONEY | FRESH)) != 0) pending.merge(f, v & ~(MONEY | FRESH), (x, y) -> x | y);
        }

        /** A parameter's bit in a mark, none past the 27th. */
        static long param(int i) { return P + i < 32 ? 1L << (P + i) : 0; }

        /** The parameters' bits of a mark, as a summary keeps them. */
        static int params(long v) { return (int) ((v & LOW) >>> P << P); }

        /** One call's effect on `m`: the callee's writes, the parameters it writes, keeps or runs, what it returns. */
        long apply(Meth m, Meth t, long[] args, String[] types, Set<String> src) {
            call(m, t);
            long ret = 0;
            for (int i = 0; i < args.length; i++) {
                long b = param(i);
                if (b == 0) break;
                if ((t.mutates & b) != 0) {
                    if ((args[i] & MONEY) != 0) bad(m, "hands a money collection to " + t.id().replace("ham/citybuildersim/", "") + ", which writes it");
                    m.mutates |= params(args[i]);
                }
                if ((t.runs & b) != 0) runs(m, args[i], types.length > i && types[i] != null ? types[i] : paramType(t, i), src);
                if ((t.ret & b) != 0) ret |= args[i];
            }
            for (Map.Entry<String, Integer> k : t.keeps.entrySet()) for (int i = 0; i < args.length; i++) {
                if ((k.getValue() & param(i)) == 0) continue;
                if ((args[i] & MONEY) != 0) addMoney(k.getKey());
                storeInto(m, k.getKey(), args[i], src);
            }
            String rt = t.desc.substring(t.desc.indexOf(')') + 1);
            // a view of one of the tree's own collections (its iterator, a sublist) holds what the collection holds
            if ((t.flags & 0x0008) == 0 && args.length > 0 && (args[0] & MONEY) != 0 && holds("L" + t.cls.name + ";") && holds(rt)) ret |= MONEY;
            long from = 0;
            if ((t.ret & FIELD) != 0) for (String g : t.retFields) from |= originOf(g);
            return ret | (t.ret & (MONEY | FRESH | FIELD | MADE)) | from;
        }

        /** `m` runs callback `v` of type `type`: one handed in is its caller's, one made here counts already, one read off a field may be any held in the fields it came from. */
        void runs(Meth m, long v, String type, Set<String> src) {
            m.runs |= params(v);
            if ((v & FIELD) != 0) runOff.merge(type == null ? "java/lang/Object" : type, v & ~LOW, (x, y) -> x | y);
        }

        /** One run's stores of callbacks into fields, and the callbacks it runs off fields (by type, with the fields they came from): settled when the run ends. */
        final Map<String, Long> pending = new HashMap<>();
        final Map<String, Long> runOff = new HashMap<>();

        /** The fields of the method being run that a value may have come from, each its bit above the marks (exact to 32 fields, shared past). */
        final List<String> srcList = new ArrayList<>();
        final Map<String, Integer> srcAt = new HashMap<>();

        long originOf(String f) {
            Integer i = f == null ? null : srcAt.get(f);
            return i == null ? 0 : 1L << (32 + i % 32);
        }

        /** The fields a value may have come from. */
        List<String> fieldsOf(long v) {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < srcList.size(); i++) if ((v & (1L << (32 + i % 32))) != 0) out.add(srcList.get(i));
            return out;
        }

        /** The callbacks held in the fields a value may have come from. */
        Set<Meth> heldFrom(long v) {
            Set<Meth> out = new HashSet<>();
            for (String g : fieldsOf(v)) out.addAll(held.getOrDefault(g, Set.of()));
            return out;
        }

        void run(Meth m) {
            if (m.code == null) return;
            scan(m);
            Set<String> src = sources(m);
            pending.clear();
            runOff.clear();
            srcList.clear();
            srcAt.clear();
            for (String f : src) { srcAt.put(f, srcList.size()); srcList.add(f); }
            for (String f : src) sourcedBy.computeIfAbsent(f, k -> new HashSet<>()).add(m);
            byte[] code = m.code;
            int n = code.length, ns = m.maxStack + 2;
            long[][] inL = new long[n][], inS = new long[n][];
            int[] inSp = new int[n];
            long[] l0 = new long[Math.max(m.maxLocals, 1)];
            int slot = 0, p = 0;
            if ((m.flags & 0x0008) == 0) { l0[0] = m.name.equals("<init>") ? FRESH : param(0); slot = 1; p = 1; }
            for (String t : params(m.desc)) {
                if (t.startsWith("L") || t.startsWith("[")) l0[slot] = param(p);
                slot += t.equals("J") || t.equals("D") ? 2 : 1;
                p++;
            }
            Deque<Integer> work = new ArrayDeque<>();
            merge(inL, inS, inSp, 0, l0, new long[ns], 0, work);
            m.ret = 0;
            m.mutates = 0;
            m.runs = 0;
            m.why = null;
            m.keeps.clear();
            for (Meth t : m.made) call(m, t);
            String rtype = m.desc.substring(m.desc.indexOf(')') + 1);
            if (carries(rtype)) m.retFields.addAll(src);
            while (!work.isEmpty()) {
                int pc = work.pop();
                long[] L = inL[pc].clone(), S = Arrays.copyOf(inS[pc], ns);
                int sp = inSp[pc];
                for (int h = 0; h < m.handlers.length; h += 3) if (pc >= m.handlers[h] && pc < m.handlers[h + 1]) merge(inL, inS, inSp, m.handlers[h + 2], L, new long[ns], 1, work);
                int op = code[pc] & 0xff, len = length(code, pc);
                List<Integer> next = new ArrayList<>(2);
                next.add(pc + len);
                switch (op) {
                    case 0x01 -> S[sp++] = 0;
                    case 0x12, 0x13 -> S[sp++] = FRESH;
                    case 0x19 -> S[sp++] = L[code[pc + 1] & 0xff];
                    case 0x2a, 0x2b, 0x2c, 0x2d -> S[sp++] = L[op - 0x2a];
                    case 0x3a -> L[code[pc + 1] & 0xff] = S[--sp];
                    case 0x4b, 0x4c, 0x4d, 0x4e -> L[op - 0x4b] = S[--sp];
                    case 0x32 -> { long a = S[sp - 2]; sp -= 2; S[sp++] = a & ~FRESH; }
                    case 0x4f, 0x51, 0x53, 0x54, 0x55, 0x56, 0x50, 0x52 -> {
                        long a = S[sp - (op == 0x50 || op == 0x52 ? 4 : 3)];
                        sp -= op == 0x50 || op == 0x52 ? 4 : 3;
                        if ((a & MONEY) != 0) bad(m, "stores into a money array");
                        m.mutates |= params(a);
                    }
                    case 0x59 -> { S[sp] = S[sp - 1]; sp++; }
                    case 0x5a -> { long a = S[sp - 1], b = S[sp - 2]; S[sp - 2] = a; S[sp - 1] = b; S[sp++] = a; }
                    case 0x5b -> { long a = S[sp - 1], b = S[sp - 2], c = S[sp - 3]; S[sp - 3] = a; S[sp - 2] = c; S[sp - 1] = b; S[sp++] = a; }
                    case 0x5c -> { S[sp] = S[sp - 2]; S[sp + 1] = S[sp - 1]; sp += 2; }
                    case 0x5d -> { long a = S[sp - 1], b = S[sp - 2], c = S[sp - 3]; S[sp - 3] = b; S[sp - 2] = a; S[sp - 1] = c; S[sp] = b; S[sp + 1] = a; sp += 2; }
                    case 0x5e -> { long a = S[sp - 1], b = S[sp - 2], c = S[sp - 3], d = S[sp - 4]; S[sp - 4] = b; S[sp - 3] = a; S[sp - 2] = d; S[sp - 1] = c; S[sp] = b; S[sp + 1] = a; sp += 2; }
                    case 0x5f -> { long a = S[sp - 1]; S[sp - 1] = S[sp - 2]; S[sp - 2] = a; }
                    case 0xb0 -> { m.ret |= (int) (S[--sp] & LOW); next.clear(); }
                    case 0xac, 0xad, 0xae, 0xaf, 0xb1, 0xbf, 0xa9 -> next.clear();
                    case 0xa7 -> { next.clear(); next.add(pc + (short) u2(code, pc + 1)); }
                    case 0xc8 -> { next.clear(); next.add(pc + s4(code, pc + 1)); }
                    case 0x99, 0x9a, 0x9b, 0x9c, 0x9d, 0x9e, 0xc6, 0xc7 -> { sp--; next.add(pc + (short) u2(code, pc + 1)); }
                    case 0x9f, 0xa0, 0xa1, 0xa2, 0xa3, 0xa4, 0xa5, 0xa6 -> { sp -= 2; next.add(pc + (short) u2(code, pc + 1)); }
                    case 0xaa, 0xab -> {
                        sp--;
                        next.clear();
                        int at = (pc + 4) & ~3;
                        next.add(pc + s4(code, at));
                        if (op == 0xaa) {
                            int lo = s4(code, at + 4), hi = s4(code, at + 8);
                            for (int i = 0; i <= hi - lo; i++) next.add(pc + s4(code, at + 12 + 4 * i));
                        } else {
                            int pairs = s4(code, at + 4);
                            for (int i = 0; i < pairs; i++) next.add(pc + s4(code, at + 12 + 8 * i));
                        }
                    }
                    case 0xb2, 0xb4 -> {
                        String[] r = ref(m.cls, u2(code, pc + 1));
                        if (op == 0xb4) sp--;
                        String f = field(m.cls, u2(code, pc + 1));
                        S[sp++] = FIELD | (f != null && money.contains(f) && holds(r[2]) ? MONEY : 0) | (carries(r[2]) ? originOf(f) : 0);
                        if (size(r[2]) == 2) S[sp++] = 0;
                    }
                    case 0xb3, 0xb5 -> {
                        String[] r = ref(m.cls, u2(code, pc + 1));
                        long v = S[sp - size(r[2])];
                        sp -= size(r[2]);
                        long on = op == 0xb5 ? S[--sp] : 0;
                        String f = field(m.cls, u2(code, pc + 1));
                        if (f == null) break;
                        boolean init = op == 0xb5 ? on != 0 && (on & ~(FRESH | MADE)) == 0 : m.name.equals("<clinit>") && f.startsWith(m.cls.name + ".");
                        if (money.contains(f) && !init) bad(m, "writes " + f.replace("ham/citybuildersim/", ""));
                        if ((v & MONEY) != 0) addMoney(f);
                        storeInto(m, f, v, src);
                    }
                    case 0xb6, 0xb7, 0xb8, 0xb9 -> {
                        String[] r = ref(m.cls, u2(code, pc + 1));
                        List<String> ps = params(r[2]);
                        boolean stat = op == 0xb8;
                        int k = ps.size() + (stat ? 0 : 1);
                        long[] args = new long[k];
                        String[] types = new String[k];
                        for (int i = ps.size() - 1; i >= 0; i--) {
                            sp -= size(ps.get(i));
                            args[i + (stat ? 0 : 1)] = S[sp];
                            types[i + (stat ? 0 : 1)] = ps.get(i).startsWith("L") ? ps.get(i).substring(1, ps.get(i).length() - 1) : null;
                        }
                        if (!stat) { args[0] = S[--sp]; types[0] = r[0]; }
                        long ret = 0;
                        Set<Meth> ts = targets(op, m.cls, u2(code, pc + 1));
                        for (Meth t : ts) ret |= apply(m, t, args, types, src);
                        if (!stat && functional(r[0])) runs(m, args[0], r[0], src);
                        if (ts.isEmpty() || !classes.containsKey(r[0])) {
                            // the JDK's: a collection or array of money written, a callback stored or run, what it returns marked as what went in
                            if (MUTATE.matcher(r[1]).matches()) {
                                long target = stat ? (r[1].equals("arraycopy") ? args[2] : args.length > 0 ? args[0] : 0) : args[0];
                                if ((target & MONEY) != 0) bad(m, "writes a money collection (" + r[0].replace("java/util/", "") + "." + r[1] + ")");
                                m.mutates |= params(target);
                                if ((target & FIELD) != 0) for (int i = 1; i < args.length; i++) for (String g : fieldsOf(target)) if (holds(g.substring(g.indexOf('=') + 1))) storeInto(m, g, args[i], src);
                            }
                            for (int i = stat ? 0 : 1; i < args.length; i++) if (types[i] != null && functional(types[i])) runs(m, args[i], types[i], src);
                            if (!r[1].equals("<init>")) for (long a : args) ret |= a;
                        }
                        String rt = r[2].substring(r[2].indexOf(')') + 1);
                        if (!rt.equals("V")) { S[sp++] = rt.startsWith("L") || rt.startsWith("[") ? (holds(rt) ? ret : ret & ~MONEY) : 0; if (size(rt) == 2) S[sp++] = 0; }
                    }
                    case 0xba -> {
                        int[] indy = (int[]) m.cls.pool[u2(code, pc + 1)];
                        String d = (String) m.cls.pool[((int[]) m.cls.pool[indy[1]])[1]];
                        List<String> ps = params(d);
                        long[] caught = new long[ps.size()];
                        long got = FRESH | MADE;
                        for (int i = ps.size() - 1; i >= 0; i--) { sp -= size(ps.get(i)); caught[i] = S[sp]; }
                        int[] b = m.cls.bsm.get(indy[0]);
                        for (int i = 1; i < b.length; i++) {
                            if (m.cls.tag[b[i]] != 15) continue;
                            for (Meth t : handle(m.cls, b[i])) apply(m, t, caught, new String[0], src);
                            int[] h = (int[]) m.cls.pool[b[i]];
                            String[] hr = h[0] == 5 || h[0] == 7 || h[0] == 9 ? ref(m.cls, h[1]) : null;
                            // a method reference to the JDK's own writer bound to a money collection (moneyList::add)
                            if (hr != null && !classes.containsKey(hr[0]) && MUTATE.matcher(hr[1]).matches() && caught.length > 0 && (caught[0] & MONEY) != 0)
                                bad(m, "writes a money collection (" + hr[0].replace("java/util/", "") + "::" + hr[1] + ")");
                        }
                        S[sp++] = got;
                    }
                    case 0xbb -> {
                        String c = (String) m.cls.pool[((int[]) m.cls.pool[u2(code, pc + 1)])[0]];
                        boolean fn = false;
                        if (classes.containsKey(c)) for (String s : supertypes(c)) fn |= !s.equals(c) && functional(s);
                        S[sp++] = FRESH | (fn ? MADE : 0);
                    }
                    case 0xbc, 0xbd -> { sp--; S[sp++] = FRESH; }
                    case 0xc5 -> { sp -= code[pc + 3] & 0xff; S[sp++] = FRESH; }
                    case 0xc0, 0x84, 0x00 -> { }
                    case 0xc4 -> {
                        int w = code[pc + 1] & 0xff, idx = u2(code, pc + 2);
                        if (w == 0x19) S[sp++] = L[idx];
                        else if (w == 0x3a) L[idx] = S[--sp];
                        else if (w >= 0x15 && w <= 0x18) { S[sp++] = 0; if (w == 0x16 || w == 0x18) S[sp++] = 0; }
                        else if (w >= 0x36 && w <= 0x39) { sp -= w == 0x37 || w == 0x39 ? 2 : 1; L[idx] = 0; if (w == 0x37 || w == 0x39) L[idx + 1] = 0; }
                    }
                    default -> {
                        int[] e = effect(op);
                        sp -= e[0];
                        for (int i = 0; i < e[1]; i++) S[sp++] = 0;
                        if (op >= 0x36 && op <= 0x39) { int i = code[pc + 1] & 0xff; L[i] = 0; if (op == 0x37 || op == 0x39) L[i + 1] = 0; }
                        if (op >= 0x3b && op <= 0x4a) { int base = op < 0x3f ? 0x3b : op < 0x43 ? 0x3f : op < 0x47 ? 0x43 : 0x47; int i = op - base; L[i] = 0; if (base == 0x3f || base == 0x47) L[i + 1] = 0; }
                    }
                }
                for (int h = 0; h < m.handlers.length; h += 3) if (pc >= m.handlers[h] && pc < m.handlers[h + 1]) merge(inL, inS, inSp, m.handlers[h + 2], L, new long[ns], 1, work);
                for (int t : next) if (t < n) merge(inL, inS, inSp, t, L, S, sp, work);
            }
            // the run's stores and runs of callbacks: one made here, one read off a field (any held in the fields it came from), a parameter
            for (Map.Entry<String, Long> s : pending.entrySet()) {
                long v = s.getValue();
                if ((v & MADE) != 0) hold(s.getKey(), m.made);
                if ((v & FIELD) != 0) hold(s.getKey(), heldFrom(v));
                if (params(v) != 0) m.keeps.merge(s.getKey(), params(v), (x, y) -> x | y);
            }
            for (Map.Entry<String, Long> r : runOff.entrySet()) for (Meth t : heldFrom(r.getValue())) {
                if (r.getKey().equals("java/lang/Object") || ifaceOf.getOrDefault(t, Set.of()).contains(r.getKey())) call(m, t);
            }
        }


        /** Pops and pushes, in slots, of the instructions with no marks to carry. */
        static int[] effect(int op) {
            if (op <= 0x08) return new int[] {0, 1};
            if (op <= 0x0a) return new int[] {0, 2};
            if (op <= 0x0d) return new int[] {0, 1};
            if (op <= 0x0f) return new int[] {0, 2};
            if (op <= 0x11) return new int[] {0, 1};
            if (op == 0x14) return new int[] {0, 2};
            if (op == 0x15 || op == 0x17) return new int[] {0, 1};
            if (op == 0x16 || op == 0x18) return new int[] {0, 2};
            if (op >= 0x1a && op <= 0x29) return new int[] {0, (op >= 0x1e && op <= 0x21) || op >= 0x26 ? 2 : 1};
            if (op >= 0x2e && op <= 0x35) return new int[] {2, op == 0x2f || op == 0x31 ? 2 : 1};
            if (op >= 0x36 && op <= 0x39) return new int[] {op == 0x37 || op == 0x39 ? 2 : 1, 0};
            if (op >= 0x3b && op <= 0x4a) return new int[] {(op >= 0x3f && op <= 0x42) || op >= 0x47 ? 2 : 1, 0};
            if (op == 0x57) return new int[] {1, 0};
            if (op == 0x58) return new int[] {2, 0};
            if (op >= 0x60 && op <= 0x73) { int k = (op - 0x60) % 4; return k == 1 || k == 3 ? new int[] {4, 2} : new int[] {2, 1}; }
            if (op >= 0x74 && op <= 0x77) { int k = op - 0x74; return k == 1 || k == 3 ? new int[] {2, 2} : new int[] {1, 1}; }
            if (op >= 0x78 && op <= 0x7d) { int k = op - 0x78; return k % 2 == 1 ? new int[] {3, 2} : new int[] {2, 1}; }
            if (op >= 0x7e && op <= 0x83) { int k = op - 0x7e; return k % 2 == 1 ? new int[] {4, 2} : new int[] {2, 1}; }
            switch (op) {
                case 0x85: return new int[] {1, 2};
                case 0x86: return new int[] {1, 1};
                case 0x87: return new int[] {1, 2};
                case 0x88: return new int[] {2, 1};
                case 0x89: return new int[] {2, 1};
                case 0x8a: return new int[] {2, 2};
                case 0x8b: return new int[] {1, 1};
                case 0x8c: return new int[] {1, 2};
                case 0x8d: return new int[] {1, 2};
                case 0x8e: return new int[] {2, 1};
                case 0x8f: return new int[] {2, 2};
                case 0x90: return new int[] {2, 1};
                case 0x91: case 0x92: case 0x93: return new int[] {1, 1};
                case 0x94: return new int[] {4, 1};
                case 0x95: case 0x96: return new int[] {2, 1};
                case 0x97: case 0x98: return new int[] {4, 1};
                case 0xbe: return new int[] {1, 1};
                case 0xc1: return new int[] {1, 1};
                case 0xc2: case 0xc3: return new int[] {1, 0};
                default: throw new IllegalStateException("opcode " + op);
            }
        }

        static void merge(long[][] inL, long[][] inS, int[] inSp, int at, long[] L, long[] S, int sp, Deque<Integer> work) {
            if (inL[at] == null) {
                inL[at] = L.clone();
                inS[at] = S.clone();
                inSp[at] = sp;
                work.push(at);
                return;
            }
            boolean changed = false;
            for (int i = 0; i < L.length; i++) if ((inL[at][i] | L[i]) != inL[at][i]) { inL[at][i] |= L[i]; changed = true; }
            for (int i = 0; i < sp; i++) if ((inS[at][i] | S[i]) != inS[at][i]) { inS[at][i] |= S[i]; changed = true; }
            if (changed) work.push(at);
        }

        // ----- calls: what a call, a reference or a field names in the tree -----

        /** A call's targets in the tree: the method it names, found up from its owner, and for a virtual call every override below it (a functional interface's call runs a callback: Flow.runs) */
        Set<Meth> targets(int op, Cls in, int index) {
            String[] r = ref(in, index);
            Set<Meth> out = new HashSet<>();
            Meth found = resolve(r[0], r[1], r[2]);
            if (found != null) out.add(found);
            if ((op == 0xb6 || op == 0xb9) && classes.containsKey(r[0]) && !functional(r[0])) for (String d : descendants(r[0])) {
                Cls c = classes.get(d);
                Meth x = c == null ? null : c.methods.get(r[1] + ":" + r[2]);
                if (x != null && (x.flags & 0x0008) == 0) out.add(x);
            }
            return out;
        }

        /** What a call to owner.name:desc may run in the tree: the method found up from the owner, and every override below it. */
        Set<Meth> implementations(String owner, String name, String desc) {
            Set<Meth> out = new HashSet<>();
            Meth found = resolve(owner, name, desc);
            if (found != null) out.add(found);
            if (!name.equals("<init>")) for (String d : descendants(owner)) {
                Cls c = classes.get(d);
                Meth x = c == null ? null : c.methods.get(name + ":" + desc);
                if (x != null && (x.flags & 0x0008) == 0) out.add(x);
            }
            return out;
        }

        /** What a method handle runs: its method, and for a virtual one every override. */
        Set<Meth> handle(Cls in, int index) {
            int[] h = (int[]) in.pool[index];
            if (h[0] < 5) return Set.of();
            return targets(h[0] == 5 || h[0] == 9 ? 0xb6 : 0xb8, in, h[1]);
        }

        Meth resolve(String owner, String name, String desc) {
            Deque<String> up = new ArrayDeque<>(List.of(owner));
            Set<String> seen = new HashSet<>();
            while (!up.isEmpty()) {
                Cls c = classes.get(up.poll());
                if (c == null || !seen.add(c.name)) continue;
                Meth m = c.methods.get(name + ":" + desc);
                if (m != null) return m;
                if (c.sup != null) up.add(c.sup);
                up.addAll(c.ifaces);
            }
            return null;
        }

        final Map<String, Set<String>> descendantsOf = new HashMap<>();

        Set<String> descendants(String c) {
            Set<String> d = descendantsOf.get(c);
            if (d != null) return d;
            d = new HashSet<>();
            Deque<String> work = new ArrayDeque<>(below.getOrDefault(c, Set.of()));
            while (!work.isEmpty()) {
                String x = work.pop();
                if (d.add(x)) work.addAll(below.getOrDefault(x, Set.of()));
            }
            descendantsOf.put(c, d);
            return d;
        }

        /** A field reference as its declaring class names it, owner.name=desc, or null for the JDK's. */
        String field(Cls in, int index) {
            String[] r = ref(in, index);
            Deque<String> up = new ArrayDeque<>(List.of(r[0]));
            while (!up.isEmpty()) {
                Cls c = classes.get(up.poll());
                if (c == null) continue;
                if (c.fields.containsKey(r[1] + "=" + r[2])) return c.name + "." + r[1] + "=" + r[2];
                if (c.sup != null) up.add(c.sup);
                up.addAll(c.ifaces);
            }
            return null;
        }

        /** A member reference's owner, name and descriptor. */
        static String[] ref(Cls in, int index) {
            int[] r = (int[]) in.pool[index];
            int[] nt = (int[]) in.pool[r[1]];
            return new String[] {(String) in.pool[((int[]) in.pool[r[0]])[0]], (String) in.pool[nt[0]], (String) in.pool[nt[1]]};
        }

        // ----- the class file -----

        static Cls parse(byte[] b) throws java.io.IOException {
            java.io.DataInputStream in = new java.io.DataInputStream(new java.io.ByteArrayInputStream(b));
            in.readInt();
            in.readUnsignedShort();
            in.readUnsignedShort();
            int n = in.readUnsignedShort();
            Cls c = new Cls();
            c.pool = new Object[n];
            c.tag = new int[n];
            for (int i = 1; i < n; i++) {
                int t = in.readUnsignedByte();
                c.tag[i] = t;
                switch (t) {
                    case 1 -> c.pool[i] = in.readUTF();
                    case 3, 4 -> in.readInt();
                    case 5, 6 -> { in.readLong(); i++; }
                    case 7, 8, 16, 19, 20 -> c.pool[i] = new int[] { in.readUnsignedShort() };
                    case 9, 10, 11, 12, 17, 18 -> c.pool[i] = new int[] { in.readUnsignedShort(), in.readUnsignedShort() };
                    case 15 -> c.pool[i] = new int[] { in.readUnsignedByte(), in.readUnsignedShort() };
                    default -> throw new java.io.IOException("a constant tagged " + t);
                }
            }
            in.readUnsignedShort();
            c.name = (String) c.pool[((int[]) c.pool[in.readUnsignedShort()])[0]];
            int s = in.readUnsignedShort();
            c.sup = s == 0 ? null : (String) c.pool[((int[]) c.pool[s])[0]];
            for (int i = in.readUnsignedShort(); i > 0; i--) c.ifaces.add((String) c.pool[((int[]) c.pool[in.readUnsignedShort()])[0]]);
            for (int i = in.readUnsignedShort(); i > 0; i--) {
                int acc = in.readUnsignedShort();
                c.fields.put(c.pool[in.readUnsignedShort()] + "=" + c.pool[in.readUnsignedShort()], acc);
                for (int a = in.readUnsignedShort(); a > 0; a--) { in.readUnsignedShort(); in.skipNBytes(in.readInt()); }
            }
            for (int i = in.readUnsignedShort(); i > 0; i--) {
                Meth m = new Meth();
                m.cls = c;
                m.flags = in.readUnsignedShort();
                m.name = (String) c.pool[in.readUnsignedShort()];
                m.desc = (String) c.pool[in.readUnsignedShort()];
                for (int a = in.readUnsignedShort(); a > 0; a--) {
                    String an = (String) c.pool[in.readUnsignedShort()];
                    byte[] body = in.readNBytes(in.readInt());
                    if (!an.equals("Code")) continue;
                    java.io.DataInputStream code = new java.io.DataInputStream(new java.io.ByteArrayInputStream(body));
                    m.maxStack = code.readUnsignedShort();
                    m.maxLocals = code.readUnsignedShort();
                    m.code = code.readNBytes(code.readInt());
                    int h = code.readUnsignedShort();
                    m.handlers = new int[3 * h];
                    for (int k = 0; k < h; k++) {
                        m.handlers[3 * k] = code.readUnsignedShort();
                        m.handlers[3 * k + 1] = code.readUnsignedShort();
                        m.handlers[3 * k + 2] = code.readUnsignedShort();
                        code.readUnsignedShort();
                    }
                }
                c.methods.put(m.name + ":" + m.desc, m);
            }
            for (int a = in.readUnsignedShort(); a > 0; a--) {
                String an = (String) c.pool[in.readUnsignedShort()];
                byte[] body = in.readNBytes(in.readInt());
                if (!an.equals("BootstrapMethods")) continue;
                java.io.DataInputStream bs = new java.io.DataInputStream(new java.io.ByteArrayInputStream(body));
                for (int k = bs.readUnsignedShort(); k > 0; k--) {
                    int ref = bs.readUnsignedShort(), na = bs.readUnsignedShort();
                    int[] e = new int[na + 1];
                    e[0] = ref;
                    for (int j = 1; j <= na; j++) e[j] = bs.readUnsignedShort();
                    c.bsm.add(e);
                }
            }
            return c;
        }

        static List<String> params(String desc) {
            List<String> out = new ArrayList<>();
            int i = 1;
            while (desc.charAt(i) != ')') {
                int s = i;
                while (desc.charAt(i) == '[') i++;
                if (desc.charAt(i) == 'L') i = desc.indexOf(';', i);
                i++;
                out.add(desc.substring(s, i));
            }
            return out;
        }

        static int size(String t) { return t.equals("J") || t.equals("D") ? 2 : t.equals("V") ? 0 : 1; }

        static int u2(byte[] b, int at) { return ((b[at] & 0xff) << 8) | (b[at + 1] & 0xff); }

        static int s4(byte[] b, int at) { return ((b[at] & 0xff) << 24) | ((b[at + 1] & 0xff) << 16) | ((b[at + 2] & 0xff) << 8) | (b[at + 3] & 0xff); }

        /** An instruction's length in bytes. */
        static int length(byte[] code, int pc) {
            int op = code[pc] & 0xff;
            if (op == 0xaa) { int at = (pc + 4) & ~3; return at + 12 + 4 * (s4(code, at + 8) - s4(code, at + 4) + 1) - pc; }
            if (op == 0xab) { int at = (pc + 4) & ~3; return at + 8 + 8 * s4(code, at + 4) - pc; }
            if (op == 0xc4) return (code[pc + 1] & 0xff) == 0x84 ? 6 : 4;
            if (op == 0x10 || op == 0x12 || (op >= 0x15 && op <= 0x19) || (op >= 0x36 && op <= 0x3a) || op == 0xa9 || op == 0xbc) return 2;
            if (op == 0x11 || op == 0x13 || op == 0x14 || op == 0x84 || (op >= 0x99 && op <= 0xa8) || (op >= 0xb2 && op <= 0xb8)
                    || op == 0xbb || op == 0xbd || op == 0xc0 || op == 0xc1 || op == 0xc6 || op == 0xc7) return 3;
            if (op == 0xc5) return 4;
            if (op == 0xb9 || op == 0xba || op == 0xc8 || op == 0xc9) return 5;
            return 1;
        }


    }

    /* ----- 15's list: every call from outside the money classes into them, by its target (REV-CUR1 delta 9, 10, 2026-12-15) -----
       Read off the class files and classed by hand, each by its pin: the owner, the name and the full descriptor, so an overload is its own line. A door or a read is anyone's; a bare form's line names the classes that call it.
       A new call into the money classes from outside them is red in section 15 until it is here, with why. */

    /** Every pinned edge, grouped by why: "= kind: why", then a door's or a read's signatures, or a bare form's "signature : its callers". */
    static final String EDGES = """
            = door: a door (Game.Gated): takes the gesture's epoch, a draft or a quote, and the gate refuses one a reform has gone from; every method marked Gated is here, called from outside or not, so the stale drive reaches it
            Borrowing.issue(Game,MoneyDraft,Borrowing.Ask,DebtQuote)Borrowing.Booked Game.acceptPreferredOffer(int)boolean
            Game.buildStack(int,BuildingsTemplate,long,boolean)Game.BuildResult Game.buyBack(Debt,MoneyDraft,double)Buyback.Result
            Game.buyForeignCurrency(MoneyDraft,java.lang.String)double Game.buyLandParcels(int,java.util.List)int
            Game.buyOutAndDemolish(int,BuildingsTemplate,long)boolean Game.callLine(Debt,int)double
            Game.defaultOnForeignDebt(int,java.lang.String)double Game.demolish(int,BuildingsTemplate,long)boolean
            Game.demolishShell(int,int)boolean Game.fitForCity(int,BuildingsTemplate,java.lang.String)java.lang.String
            Game.fitForCityWords(int,BuildingsTemplate,java.lang.String)MoneyText
            Game.fundBuyBond(int,int,MoneyDraft,double)boolean Game.fundBuyPackages(LoanPackage.Kind,MoneyDraft)boolean
            Game.fundBuyShares(int,int,MoneyDraft,double)boolean Game.fundCancelOrder(int,int)boolean
            Game.fundCancelPackages(int,LoanPackage.Kind)boolean Game.fundDrawOut(MoneyDraft)double Game.fundPayIn(MoneyDraft)double
            Game.fundPreferredOffer(int,boolean)boolean Game.fundSellBond(int,int,double,double)boolean
            Game.fundSellShares(int,int,double,double)boolean Game.handSiteAbroad(int,java.lang.String)java.lang.String
            Game.handleForeignForCash(int,java.lang.String,double,int,double,boolean)java.lang.String
            Game.handleForeignForCash(int,java.lang.String,java.lang.String,double,int,double,boolean)java.lang.String
            Game.onTheOverdraft(int,double,java.util.function.Supplier,java.lang.Object)java.lang.Object Game.paveRoads(int,long)boolean
            Game.placeBuildRun(int,Game.BuildRun,GapFunding.Quote,Auction.Cap)Game.BuildRunResult
            Game.placeCityRefit(int,Game.CityRefit)Game.CityRefitResult
            Game.reformCurrency(double,int)boolean Game.resolveBank(int)double Game.restartShell(int,int)boolean
            Game.sellForeignCurrency(MoneyDraft,java.lang.String)double GapFunding.issue(Game,GapFunding.Quote,Auction.Cap)java.lang.String
            GapFunding.issueThen(Game,GapFunding.Quote,Auction.Cap,java.lang.Runnable)boolean
            = read: the gate's own checks, drafts and counts: they move nothing and count no gate (the wrappers' line below drives them)
            Game.afterReform(double,double)double Game.current(MoneyDraft[])boolean Game.draft(double)MoneyDraft Game.gatesPassed()long
            Game.inMoneyOf(int,java.lang.Runnable)boolean Game.inToday(int)boolean Game.moneyEpoch()int Game.moneyPrint()double[]
            Game.moneyRefused()void
            = read: a figure, a list or a part of the model, returned: nothing moves
            Bank.adequateCapitalMonths()int Bank.bindingMinimum()double Bank.bindingRatio()double Bank.bindingTarget()double
            Bank.bindingTop()double Bank.branchHoldReason(double)java.lang.String Bank.branchHoldText(double)MoneyText
            Bank.branchOpenReason(double)java.lang.String Bank.branchOpenText(double)MoneyText
            Bank.businessLoanToAssets()double Bank.buybacksOverYear()double Bank.capacity()double Bank.capitalBound()boolean
            Bank.capitalCharge(double,int,double)double Bank.capitalLimit()double Bank.capitalMinimum()double
            Bank.capitalPerDollar(double,java.lang.String)double Bank.capitalRatio()double Bank.capitalTarget()double
            Bank.capitalTop()double Bank.cardAccess(double,PayTier,double,double)double Bank.cardAllowance(double,double)double
            Bank.cardRate(double)double Bank.cardRate(double,CreditRules)double Bank.carryRate(double)double Bank.cashReserves()double
            Bank.concentrationCharge(double,int,java.lang.String)double Bank.concentrationPerDollar(java.lang.String)double
            Bank.costShareOverYear()double Bank.credit()CreditRules Bank.customersForAnother(double)boolean Bank.customersPerBranch()double
            Bank.depositFunding()double Bank.depositInterest()double Bank.depositRate()double Bank.depositRateAt(double)double
            Bank.depositsGathered()double Bank.dividendsOverYear()double Bank.equity()double Bank.equityMovement()Bank.EquityMovement
            Bank.equitySplitAddsUp()boolean Bank.equitySplitResidual()double Bank.expectedLossRate()double Bank.exposure()double
            Bank.feeIncome()double Bank.feesPerBranch()double Bank.feesPerBranchWithAnother(double)double
            Bank.feesWouldCoverAnother(double)boolean Bank.foreignShare()double Bank.fundingLimit()double
            Bank.fundsTransferPrice(double,int)double Bank.getAccountFees()double Bank.getAllowance()double Bank.getAllowanceUsed()double
            Bank.getBailoutsLifetime()double Bank.getBondBook()double Bank.getBondFace()double Bank.getBondGains()double
            Bank.getBook()double Bank.getBooksWatched()int Bank.getBranches()double Bank.getCapitalFromHome()double
            Bank.getCapitalInjected()double Bank.getCardBook()double Bank.getCarryBook()double Bank.getCarryInterest()double
            Bank.getCarryLent()double Bank.getCarryRepaid()double Bank.getCash()double Bank.getCityBook()double
            Bank.getConcentrationAddOn()double Bank.getConcentrationExposure()double Bank.getConcentrationHerfindahl()double
            Bank.getConcentrationWeighted()double Bank.getCustomers()double Bank.getDepositInterestToForeign()double
            Bank.getDepositInterestToHouseholds()double Bank.getDepositInterestToSectors()double Bank.getDeposits()double
            Bank.getDividendsPaid()double Bank.getExposure(java.lang.String)Bank.Exposure Bank.getFailures()int
            Bank.getForeignDeposits()double Bank.getForeignFundingCost()double Bank.getForeignWholesale()double
            Bank.getForeignWholesaleIn()double Bank.getForeignWholesaleOut()double Bank.getFoundingSettlement()double
            Bank.getFundingCost()double Bank.getHomeInterest()double Bank.getHomeLent()double Bank.getHomeMortgageBook()double
            Bank.getHomeRepaid()double Bank.getHomeWrittenOff()double Bank.getHotMoneyIn()double Bank.getHotMoneyOut()double
            Bank.getHouseholdAllowance()double Bank.getHouseholdBook()double Bank.getHouseholdDeposits()double Bank.getHouseholdStage()int
            Bank.getHouseholdWatchedDebt()double Bank.getInsuredHomeMortgageBook()double Bank.getInterestEarned()double
            Bank.getInterestFromBonds()double Bank.getInterestFromHouseholds()double Bank.getInterimToSector(int)double
            Bank.getInternalInterest()double Bank.getLentToHouseholds()double Bank.getLoanFeesOwed()double Bank.getLoansToSector(int)double
            Bank.getMarkChange()double Bank.getMortgageBook()double Bank.getNetIncome()double Bank.getOpeningAllowance()double
            Bank.getOpeningEquity()double Bank.getOperatingCost()double Bank.getPackageGains()double Bank.getPaidInPerBranch()double
            Bank.getPaperBoughtFromHouseholds()double Bank.getPaperGains()double Bank.getPassedInterest()double Bank.getPassedLosses()double
            Bank.getPayoutExcess()double Bank.getPayoutOverTarget()double Bank.getPayoutProfit()double Bank.getPayroll()double
            Bank.getPlacementIncome()double Bank.getPreferred()java.util.List Bank.getPreferredArrears()double
            Bank.getPreferredDividendsLifetime()double Bank.getPreferredRedeemedLifetime()double Bank.getProfitLastMonth()double
            Bank.getProvisionCharge()double Bank.getRepaidByHouseholds()double Bank.getRepaymentRaisedLifetime()double
            Bank.getRepaymentShortLifetime()int Bank.getResolutionLoss()double Bank.getResolutionLossThisMonth()double
            Bank.getSectorAllowance()double Bank.getSectorAllowance(java.lang.String)double Bank.getSectorBook()double
            Bank.getSectorDeposits()double Bank.getSectorsWatched()java.util.Set Bank.getSecurities()double Bank.getServicingFees()double
            Bank.getSharesBoughtBack()double Bank.getSharesIssued()double Bank.getShortfallLifetime()double
            Bank.getShortfallThisMonth()double Bank.getStage(java.lang.String)int Bank.getStageTwoShare(java.lang.String)double
            Bank.getTaxPaid()double Bank.getTradingIncome()double Bank.getUncoveredMonths()int Bank.getUnderwritingFees()double
            Bank.getUpkeep()double Bank.getWarrantsBoughtBackLifetime()double Bank.getWeightedBook()double Bank.getWindowFundingCost()double
            Bank.getWindowOutstanding()double Bank.getWorstLossRate()double Bank.getWriteOffs()double
            Bank.getWriteOffsBeyondAllowance()double Bank.getWrittenOff(java.lang.String)double Bank.headroom()double
            Bank.homeMortgageRate(double,boolean)double Bank.homeRoom()Bank.HomeRoom Bank.hotFundingShare()double
            Bank.householdRate(double)double Bank.inConsentPeriod()boolean Bank.insuredMortgageRate(double)double
            Bank.isDepositPayoutHeld()boolean Bank.isInsolvent()boolean Bank.isMonthKnown()boolean Bank.isUnderMinimum()boolean
            Bank.knowsEquitySplit()boolean Bank.knowsLastMonth()boolean Bank.knowsYearAgo()boolean Bank.ladder(double)Bank.Ladder
            Bank.largeExposures()LargeExposures Bank.lastMonth(Bank.Line)double Bank.laterBranchCost()double Bank.lendingGrowthLimit()double
            Bank.lendingLimit()double Bank.lendingRate(double)double Bank.lendingStance()java.lang.String
            Bank.lendsOnlyToKeepBorrowersGoing()boolean Bank.leverageBinds()boolean Bank.leverageHeadroom()double
            Bank.leverageMinimum()double Bank.leverageRatio()double Bank.leverageTarget()double Bank.leverageTop()double
            Bank.liabilitiesAndEquity()double Bank.loanRate(double,int,double)double Bank.localDeposits()double
            Bank.maturityWeight(double)double Bank.minimumEquity()double Bank.minimumShare(double,double)double Bank.monthsInYear()int
            Bank.mortgageLoanToCost()double Bank.netInterestIncome()double Bank.netInterestMargin()double
            Bank.netInterestMarginOverYear()double Bank.onCapitalPlan()boolean Bank.operatingExpenses()double Bank.overYear(Bank.Line)double
            Bank.packages()LoanPackage.Book Bank.paidInCapital()double Bank.payoutDecision()java.lang.String Bank.payoutStance()Bank.Payout
            Bank.preferredOfferCapped()boolean Bank.preferredOfferShortOfTarget()double Bank.preferredOutstanding()double
            Bank.prime(double)double Bank.projectHeadroom()double Bank.projectLeverageHeadroom()double Bank.provisionRateOverYear()double
            Bank.provisions()double Bank.recapitalisationNeeded()double Bank.requiredReturn()double Bank.resolutionExitEquity()double
            Bank.retainedEarnings()double Bank.returnOnEquity()double Bank.returnOnEquityOverYear()double Bank.rules()BankRules
            Bank.runningCostRate()double Bank.settledProjectHeadroom()double Bank.sheet(Bank.Sheet)double Bank.sheetAddsUp()boolean
            Bank.sheetResidual()double Bank.spareCapital()double Bank.stableDeskRoom()double Bank.status()java.lang.String
            Bank.strain()double Bank.targetEquity()double Bank.targetReason()java.lang.String Bank.thisMonth(Bank.Line)double
            Bank.totalAssets()double Bank.trailingLossRate()double Bank.wantsBranch()boolean Bank.wantsBranch(double)boolean
            Bank.warrantSharesOut()double Bank.weightTable()java.util.List Bank.wholesaleFunding()double Bank.wholesaleOffer()double
            Bank.windowCollateral()double Bank.windowShare()double Bank.windowSpread()double Bank.yearAgo(Bank.Sheet)double
            Bank.yearAgoInterimToSector(int)double Bank.yearAgoLiabilitiesAndEquity()double Bank.yearAgoLoansToSector(int)double
            Bank.yearAgoResidual()double Bank.yearAgoSheetAddsUp()boolean Exchange.bestAsk(int)double
            Exchange.bestAskOf(int,java.lang.String)double Exchange.bestBid(int)double Exchange.bestBidOf(int,java.lang.String)double
            Exchange.bookOf(int)OrderBook Exchange.cityMark(int)double Exchange.deskBookShare(Equity)double
            Exchange.deskBoughtFromAbroad()double Exchange.deskBoughtFromHouseholds()double Exchange.deskExcessOnOffer()double
            Exchange.deskExcessOnOffer(int)double Exchange.deskPositionShare(Equity,int)double
            Exchange.deskResting(int,OrderBook.Side)double Exchange.deskSoldAbroad()double Exchange.deskSoldToHouseholds()double
            Exchange.expectedReturn(int,double)double Exchange.fair(int)double Exchange.fairPerFoundingShare(int)double
            Exchange.fairSpare(int)double Exchange.fundCouldHold(Equity,TreasuryFund,int,double)double
            Exchange.fundRoom(Equity,TreasuryFund,int)double Exchange.getBoughtFromAbroad()double Exchange.getBoughtFromHouseholds()double
            Exchange.getBuybackAbroad()double Exchange.getBuybackBudget(int)double Exchange.getBuybackToDesk()double
            Exchange.getBuybackToHouseholds()double Exchange.getEmigrantsPaid()double Exchange.getFundBoughtAbroad()double
            Exchange.getFundBoughtFromHouseholds()double Exchange.getFundSoldAbroad()double Exchange.getFundSoldToHouseholds()double
            Exchange.getHouseholdsBoughtAbroad()double Exchange.getHouseholdsSoldAbroad()double Exchange.getLastDeskBound(int)int
            Exchange.getLendingFeeToCells()double Exchange.getLendingFeeToFund()double Exchange.getLifeBetweenHouseholds()double
            Exchange.getLifeBetweenHouseholdsTrades()int Exchange.getLifeDeskBound(int)int Exchange.getLifeEmigrantsOffered()double
            Exchange.getLifeEmigrantsPaid()double Exchange.getLifeExcessOffered()double Exchange.getLifeExcessSold()double
            Exchange.getLifeFilledSellBy(int)double Exchange.getLifeFilledValue()double Exchange.getLifeLendingFees()double
            Exchange.getLifeMarginCalls()int Exchange.getLifePostedSellBy(int)double Exchange.getLifePostedSellValue()double
            Exchange.getLifeRebalanceSold()double Exchange.getLifeRecalls()int Exchange.getLifeSellsPosted()int
            Exchange.getLifeSellsWaited()int Exchange.getLifeShortAsks()int Exchange.getLifeShortCovered()double
            Exchange.getLifeShortCoveredValue()double Exchange.getLifeShortMonths()int Exchange.getLifeShortSold()double
            Exchange.getLifeShortSoldValue()double Exchange.getLifeTrades()int Exchange.getLifeTurnover()double
            Exchange.getShortClosedForNothing()double Exchange.getSoldAbroad()double Exchange.getSoldToHouseholds()double
            Exchange.getSplit(int)double Exchange.getSplitFactor(int)double Exchange.getVolume(int)double
            Exchange.getWorldSharesWiped()double Exchange.hasTraded(int)boolean Exchange.isFund(java.lang.String)boolean
            Exchange.isOpen()boolean Exchange.lastTrade(int)double Exchange.lendingRateOf(int)double Exchange.lentByCells(int)double
            Exchange.lentByFund(int)double Exchange.mark(int)double Exchange.markedAtFair(int)boolean Exchange.marketCap(Equity,int)double
            Exchange.marketValueOfHouseholds(Equity,HouseholdBalance)double Exchange.price(int)double
            Exchange.pricePerFoundingShare(int)double Exchange.shortInterest(int)double Exchange.shortShares(int)double
            Exchange.yieldAt(Equity,int,double)double Game.auctionBidders()Auction.Bidders Game.auctionBidders(int)Auction.Bidders
            Game.auctionBidders(int,double)Auction.Bidders Game.bankRecapitalisationNeeded()double Game.bankResolutionAdvance()double
            Game.basketYear()Consumption.YearPoint Game.boats(java.util.List)BoatSchedule Game.bookDesk()BookDesk
            Game.bookLine(Debt)BookDesk.Line Game.bridgeChoices(BuildingsTemplate)java.util.List Game.bridgeLandmass(BuildingsTemplate)int
            Game.bridgeSpan(BuildingsTemplate,int)Game.BridgeSpan Game.bridgeSurvey(BuildingsTemplate)BridgeSurvey.Result
            Game.buysOnMortgage(java.lang.String,BuildingsTemplate)boolean Game.canAffordLandParcels(java.util.List)boolean
            Game.canAffordParcel(LandParcel)boolean Game.canCall(Debt)boolean Game.canReformCurrency()boolean Game.canResolveBank()boolean
            Game.carriesItsWholeCost(java.lang.String,BuildingsTemplate,long,double,double)boolean Game.cashShortfall()double
            Game.cityBalance()CityBalance Game.cityStakeInBank()double Game.claimsOn(Resource)java.util.List
            Game.committedFor(BuildingsTemplate)long Game.committedOn(Resource)long Game.committedOn(Resource,Deposit.FieldType)long
            Game.costOfLivingNext()double
            Game.debtExchangeSinceFounding()double Game.debtExchangeThisYearSoFar()double
            Game.demolishHeldBack(BuildingsTemplate)java.lang.String Game.demolishable(BuildingsTemplate)long Game.discretionaryRoom()double
            Game.dollarsPer2015Usd()double Game.financedShareOfGdp()double Game.financingOf(java.lang.String,BuildingsTemplate)double[] Game.foreignWindowOpen()boolean
            Game.foreignWindowReason()java.lang.String Game.foundedUnfitted()boolean Game.foundingFaculty()java.util.EnumMap
            Game.freeGroundFor(BuildingsTemplate)double Game.fundBondsValue()double Game.fundCashFree()double Game.fundEquityShare()double
            Game.fundIdleCash()double Game.fundMarketSharesValue()double Game.fundPreferredValue()double Game.fundRescueSharesValue()double
            Game.fundRescueValue()double Game.fundReservation()double Game.fundSharesValue()double Game.fundTransferDue()double
            Game.fundTransferFromIdleDue()double Game.fundValue()double Game.fundWarrantsValue()double
            Game.fundingLot(java.lang.String)double Game.getAlerts()Alerts Game.getArrearsByLine()java.util.Map
            Game.getArrearsPaidLifetime()double Game.getArrearsPaidTo(java.lang.String)double Game.getArrearsRefusedLifetime()double
            Game.getArrearsTotal()double Game.getAutoBuilder()AutoBuilder Game.getAutoSalesThisMonth()java.util.List
            Game.getBank()Bank Game.getBankBranchesStanding()long
            Game.getBitumenCost()double Game.getBitumenTonnes()double Game.getBondMarket()BondMarket Game.getBranchesClosed()long
            Game.getBridgePicture()java.util.List Game.getBridges()Bridges Game.getBuildLog()BuildLog Game.getBuildQuantity()long
            Game.getBuildingManager()BuildingManager Game.getBuildingName()java.lang.String Game.getBuildingOutput()int
            Game.getBuildingOutputAtEveryPost()int Game.getBusinessInvestment()BusinessInvestment Game.getBuybackAbroad()double
            Game.getBuybackToHouseholds()double Game.getBuybackToHouseholdsUnsettled()double Game.getBuybackUnsettled()double
            Game.getCapitalFlows()CapitalFlows Game.getCash()double Game.getCausesOfDeath()CausesOfDeath Game.getCentralBank()CentralBank
            Game.getCityDebt()double Game.getCityLand()CityLand Game.getCityMap()CityMap Game.getCityName()java.lang.String
            Game.getCityPaperSettled()double Game.getCityPaperUnsettled()double Game.getCityPrincipalRepaidThisMonth()double
            Game.getCohorts()PopulationCohorts Game.getCompanyReserved(int)double Game.getConstructionMaterials()long
            Game.getConstructionOutput()int Game.getConstructionOutputAtEveryPost()int Game.getConstructionShedPoints()double
            Game.getConsumption()Consumption Game.getControlThisMonth()ConstructionControl.Events Game.getCouponsToFirms()double
            Game.getCouponsToHouseholds()double Game.getCouponsToWorld()double Game.getCredibility()double
            Game.getCreditRating()java.lang.String Game.getCrime()Crime Game.getCurrency()Currency Game.getDebtManager()DebtManager
            Game.getDebtToGdp()double Game.getDecisions()DecisionLog Game.getDemolitionLog()DemolitionLog Game.getDenomination()Denomination
            Game.getEarnedResidual()double Game.getEarnedToBudget()java.util.List Game.getEconomyManager()EconomyManager
            Game.getEducation()Education Game.getEnergyRatio()double Game.getEquipmentForms()EquipmentForms Game.getEquity()Equity
            Game.getEstateCustody()EstateCustody Game.getExchange()Exchange Game.getExpectations()Expectations
            Game.getExpectedInflation()double Game.getFamilies()FamilyModel Game.getFeesUnpaidToCity()double
            Game.getFirmsBoughtPaper()double Game.getFittings()Fittings Game.getForeignAccounts()ForeignAccounts
            Game.getForeignDebtRaisedThisMonth()double Game.getForeignInterestPaidThisMonth()double
            Game.getForeignPrincipalRepaidThisMonth()double Game.getFounding()Founding Game.getFoundingCash()double
            Game.getFoundingReserveUsd()double Game.getFreeGoldUsd()double Game.getFreshRights()double Game.getFund()TreasuryFund
            Game.getFundWithdrawal()double Game.getFundWithdrawalRule()TreasuryFund.WithdrawalRule Game.getGameFiles()GameFiles
            Game.getGdpPerPerson()double Game.getGoldBase()double Game.getGoldCover()double Game.getGoldCoverAt(double)double
            Game.getGoldEvent()ForeignAccounts.GoldEvent Game.getGoldMove()double Game.getGovernmentInvestor()Investor
            Game.getHandOnPensions()double Game.getHandOnPublicPay()double Game.getHandOnWageTax()double Game.getHealth()Health
            Game.getHealthcare()Healthcare Game.getHeldAbroad()double Game.getHeldAbroadPrivately()double Game.getHeldHereByTheWorld()double
            Game.getHistorySave()HistorySave Game.getHomeFuel()HomeFuel Game.getHomePower()HomePower
            Game.getHouseholdBalance()HouseholdBalance Game.getHouseholdCapacity()long Game.getHouseholdCarCredit()double
            Game.getHouseholdCarImports()double Game.getHouseholdCarSpend()double Game.getHouseholdCarsBought()double
            Game.getHouseholdDeposits()double Game.getHouseholdFuel()double Game.getHouseholdFuelImports()double
            Game.getHouseholds()HouseholdAccounts Game.getHouseholdsBoughtPaper()double Game.getHouseholdsWantingAHome()double
            Game.getInbox()Inbox Game.getIncome()double Game.getInfrastructureManager()InfrastructureManager Game.getInterestRate()double
            Game.getInvestedThisMonth(java.lang.String)double Game.getJobs()long[] Game.getLabourMarket()LabourMarket
            Game.getLandBlockedNeeds()java.util.Map Game.getLandBlockedSectors()java.util.Set Game.getLandBoughtKm2(int)double
            Game.getLandBoughtUsd(int)double Game.getLandManager()LandManager Game.getLandSellers()LandSellers
            Game.getLandmassPicture()Landmasses.Picture Game.getLastHandRefusal()java.lang.String
            Game.getLastHouseholdsAudit()MoneyAudit.Households Game.getLastInvestment(java.lang.String)java.lang.String
            Game.getLastInvestmentForTrace(java.lang.String)java.lang.String
            Game.getLastLandReceipt()java.lang.String Game.getLastMoneyAudit()MoneyAudit.Result Game.getLastOrphanDeaths()double
            Game.getLastParkingCommonReceived()double Game.getLastResolution()TreasuryFund.Resolution
            Game.getLastSaveResult()GameFiles.Result Game.getLastUnhousedDeaths()double Game.getLicenceFee(int)double
            Game.getLoadFailure()java.lang.String Game.getM2()double Game.getMaintenancePoints()double Game.getMapCounts()long[]
            Game.getMapFailures()int Game.getMapTypes()BuildingVisual.Type[] Game.getMarkets()Markets Game.getMigration()Migration
            Game.getMoneyReform()MoneyReform Game.getMonth()int Game.getMonthsNotRecorded()int Game.getMonthsToFloor()double
            Game.getMotoring()Motoring Game.getNations()Nations Game.getNetPositionAtCarrying()double Game.getOldMetal()OldMetal
            Game.getOutwardInvestment()OutwardInvestment Game.getOwnReserves()double Game.getOwnersWipedAbroadThisMonth()double
            Game.getPaperBoughtFromWorld()double Game.getPartnerTrade()PartnerTrade.Snapshot Game.getPolicyRates()PolicyRates
            Game.getPopulationManager()PopulationManager Game.getPorts()Ports Game.getPostAuditDrift()double
            Game.getPostAuditDriftPool()java.lang.String Game.getPostAuditDriftWorst()double Game.getPriceIndex()PriceIndex
            Game.getPrincipalToHouseholds()double Game.getPrincipalToWorld()double Game.getPrizePaid()double
            Game.getPrizePaidTo(java.lang.String)double Game.getPublicIpPaid()double Game.getPublicIpPending()double
            Game.getReceiptSerial()int Game.getRecipes()Recipes Game.getRecordingId()java.lang.String Game.getRefusedOnPrice()java.util.Set
            Game.getRescueMode()TreasuryFund.RescueMode Game.getResearch()Research Game.getResearchFill()double[]
            Game.getReserve()StrategicReserve Game.getRoadRatio()double Game.getRollover()Rollover Game.getRolloverCap()Auction.Cap
            Game.getRolloverMode()Rollover.Mode Game.getRolloverShortNotes()java.util.List Game.getRolloverTailNotes()java.util.List
            Game.rolloverShortWords()java.util.List Game.rolloverTailWords()java.util.List
            Game.getRowFeesSettled(int)double Game.getSalvageThisMonth()java.util.List Game.getSalvageThisMonth(java.lang.String)double
            Game.getSalvageUsedThisMonth()double Game.getSectorBooks()SectorBooks Game.getSectorDeposits()double
            Game.getSectorInvestor(java.lang.String)Investor Game.getSectors()Sectors Game.getServicesManager()ServicesManager
            Game.getSharesHeldAbroad()double Game.getSickness()Sickness Game.getSkipReport()TimeSkipReport
            Game.getStudentLoanInterest()double Game.getStudentLoansLent()double Game.getStudentLoansRepaid()double
            Game.getStudentLoansWrittenOff()double Game.getSubsidisedSectors()java.util.List Game.getSubsidyPaid(Sector)double
            Game.getSubsidyPaid(java.lang.String)double Game.getTotalBuildingCost()double Game.getTotalSubsidyPaid()double
            Game.getTradeByGood()Sectors.TradeByGood Game.getTradeFeed()TradeLanes.Feed Game.getTreasuryCashSurplus()double
            Game.getTreasuryChange()double Game.getTreasuryClosing()double Game.getTreasuryJournal()java.util.List
            Game.getTreasuryNotCash()double
            Game.getTreasuryOpening()double Game.getTreasuryRaised()double Game.getTreasuryRepaid()double Game.getTreasuryResidual()double
            Game.getTreasurySurplus()double Game.getTreasuryUnexplained()double Game.getUnemployment()Unemployment
            Game.getUnskilledWage()double Game.getUsedCarSpend()double Game.getUsedCarsOffered()double Game.getUsedCarsTraded()double
            Game.getVaultFloor()VaultFloor Game.getWantedPosts()WantedPosts Game.getWaterRatio()double Game.getWellsWornOut()long
            Game.getWorld()World Game.getWorldBoughtPaper()double Game.getWorldEconomy()WorldEconomy Game.getWorldMarket()WorldMarket
            Game.getWorldMoneys()WorldMoneys Game.getWorldSeed()long Game.getZoning()Zoning Game.grantAmountAs(TaxPolicy.GrantBasis)double
            Game.groundUse(BuildingsTemplate)LandManager.Use Game.hasArrears()boolean Game.hasBridgeFor(BuildingsTemplate,long)boolean
            Game.hasCityMap()boolean Game.hasCoastFor(BuildingsTemplate,long)boolean Game.hasCoastFor(BuildingsTemplate,long,int)boolean
            Game.hasCoolingFor(BuildingsTemplate)boolean Game.hasDepositFor(BuildingsTemplate,long)boolean
            Game.hasLicencesFor(BuildingsTemplate,long)boolean Game.hasMonthRun()boolean Game.hasRiverFor(BuildingsTemplate,long)boolean
            Game.hasTreasuryMonth()boolean Game.holdingsPlan()Game.HoldingsPlan
            Game.hydroSlots(BuildingsTemplate)long Game.hydroSlotsFree(BuildingsTemplate)long Game.indexFeeSpends()double[]
            Game.indexFees()double[] Game.indexPrices()double[] Game.indexSpends()double[] Game.isAutoSubsidised(Sector)boolean
            Game.isAutoSubsidised(java.lang.String)boolean Game.isBuyOutable(BuildingsTemplate)boolean
            Game.isCitysToDemolish(BuildingsTemplate)boolean Game.isConstructionShedding()boolean Game.isGraphsEnabled()boolean
            Game.isIslandPortOrder(BuildingsTemplate)boolean Game.isLandPaidFromVault()boolean Game.isPavingSite(java.lang.String)boolean
            Game.isPreferredOfferPending()boolean Game.isPrivateInvestmentLandLocked()boolean Game.isRecording()boolean
            Game.isReplayCopy()boolean Game.isReportsEnabled()boolean Game.isRun(BuildingsTemplate)boolean
            Game.issueLot(java.lang.String)double Game.knows(BuildingsTemplate)boolean Game.labsOnSite(ResearchCatalog.Field)long
            Game.labsStanding(ResearchCatalog.Field)long Game.landCashFor(java.util.List)double
            Game.landCovered(java.util.List)java.util.List Game.landNeededFor(BuildingsTemplate,long)double
            Game.landNeedsFunding(java.util.List)boolean Game.landPriceLocal(java.util.List)double Game.landPriceUsd(java.util.List)double
            Game.landShelf()java.util.List Game.landTopUpLocal(java.util.List)double Game.landVaultGapUsd(java.util.List)double
            Game.landWellsCommitted()long Game.licencesNeededFor(BuildingsTemplate,long)double Game.licencesNeededFor(NewUnit,long)double
            Game.localPer(java.lang.String)double Game.mapDraft()Game.MapDraft Game.minesCommitted()long Game.minimumIssueSize()double
            Game.minimumIssueSizeIn(java.lang.String)double Game.monthOfSpending()double Game.nextLandParcels(int)java.util.List
            Game.onSitePaceMonths(BuildingsTemplate)double Game.onSitePaceMonths(BuildingsTemplate,BuildingManager.Plan)double
            Game.operatingSurplusOverLastYear()double Game.paveable()long Game.pavingNow()long
            Game.portLandmassChoices(BuildingsTemplate)java.util.List Game.preferredOfferSize()double Game.preferredOfferStrike()double
            Game.preferredOfferWarrantValue()double Game.preparationMoneyBilled()double Game.preparationOrders()int
            Game.preparationPointsBilled()double Game.protectedConstructionCapacity()double Game.realDepositRate()double
            Game.realEffectivePartners()java.util.List Game.realEffectiveRate()double Game.realGdp2015UsdYear()double
            Game.realPolicyRate()double Game.realRateDifferential()double Game.remainingFor(BuildingsTemplate)double
            Game.repurchaseGain(Debt)double Game.researchStaff(double[])java.util.EnumMap Game.reserveFillMost()double
            Game.rolloverPlan()Rollover.Plan Game.runWorksMoneyBilled()double Game.runWorksOrders()int Game.runWorksPointsBilled()double
            Game.siteLeft(java.lang.String,BuildingManager.Plan)Game.SiteLeft Game.siteOf(BuildingsTemplate)Resource
            Game.sitePaceMonths(java.lang.String,BuildingManager.Plan)double Game.sitesFor(BuildingsTemplate)long
            Game.sitesPlan()BuildingManager.Plan Game.spendFactor()double Game.standingToDemolish(BuildingsTemplate)long
            Game.standsAnywhere(BuildingsTemplate)boolean Game.struckFromRate()double Game.surplusThisYearSoFar()double
            Game.wellsCommitted()long Game.zoneTaxRate(java.lang.String,Zoning.Tax)double Investor.getCash()double
            OrderBook.asks()java.util.List OrderBook.bestAsk()double OrderBook.bestBid()double OrderBook.bids()java.util.List
            OrderBook.depth(OrderBook.Side,double)double OrderBook.filledSell()double OrderBook.instrument()java.lang.String
            OrderBook.lastPrice()double OrderBook.lastTradeMonth()int OrderBook.levels(OrderBook.Side)java.util.List
            OrderBook.postedBuy()double OrderBook.postedSell()double OrderBook.sellQuantityWaited()double OrderBook.sellsPosted()int
            OrderBook.sellsWaited()int OrderBook.trades()int OrderBook.volume()double TreasuryFund.dueAt(int,double,double)double
            TreasuryFund.earnedOwed()double TreasuryFund.getBondFaceLost()double TreasuryFund.getBondsBought()double
            TreasuryFund.getBondsSold()double TreasuryFund.getCash()double TreasuryFund.getCoupons()double TreasuryFund.getDial()double
            TreasuryFund.getDividendsMarket()double TreasuryFund.getDividendsRescue()double TreasuryFund.getHandDrawnOut()double
            TreasuryFund.getHandOrders()java.util.List TreasuryFund.getHandPaidIn()double TreasuryFund.getLastPayInFromCash()double
            TreasuryFund.getLastPayInFromSurplus()double TreasuryFund.getLastPayInMonth()int TreasuryFund.getLedger()FundLedger
            TreasuryFund.getLendingFees()double TreasuryFund.getMonthBought()double TreasuryFund.getMonthCoupons()double
            TreasuryFund.getMonthDividends()double TreasuryFund.getMonthLendingFees()double TreasuryFund.getMonthPackageInterest()double
            TreasuryFund.getMonthPrincipal()double TreasuryFund.getMonthSold()double TreasuryFund.getOffersAccepted()int
            TreasuryFund.getOffersDeclined()int TreasuryFund.getOffersMade()int TreasuryFund.getPackageInterest()double
            TreasuryFund.getPackageLosses()double TreasuryFund.getPackageOrder()double TreasuryFund.getPackageOrder(LoanPackage.Kind)double
            TreasuryFund.getPackagePrincipal()double TreasuryFund.getPackagesBought()double TreasuryFund.getPaidInFromCash()double
            TreasuryFund.getPaidInFromSurplus()double TreasuryFund.getPosted()java.util.List TreasuryFund.getPreferredBought()double
            TreasuryFund.getPreferredDividends()double TreasuryFund.getPreferredRedeemed()double TreasuryFund.getPrincipal()double
            TreasuryFund.getPutIn()double TreasuryFund.getRescueCost()double TreasuryFund.getRescueMode()TreasuryFund.RescueMode
            TreasuryFund.getRescueSold()double TreasuryFund.getRescuesPaid()double TreasuryFund.getResolutions()java.util.List
            TreasuryFund.getSharesBought()double TreasuryFund.getSharesSold()double TreasuryFund.getTakenOut()double
            TreasuryFund.getToRaise()double TreasuryFund.getTransferDue()double TreasuryFund.getTransferFromIdle()double
            TreasuryFund.getTransferPaid()double TreasuryFund.getTransferPaidLate()double TreasuryFund.getTransferShort()double
            TreasuryFund.getTransferShortThisYear()double TreasuryFund.getTransfersPaid()double TreasuryFund.getTransfersShort()double
            TreasuryFund.getTransfersThisYear()double TreasuryFund.getWarrantSharesTaken()double TreasuryFund.getWarrantsBoughtBack()double
            TreasuryFund.getWithdrawal()double TreasuryFund.getWithdrawalSteps()int TreasuryFund.handReserve()double
            TreasuryFund.isOfferPending()boolean TreasuryFund.paysWhatItEarns()boolean TreasuryFund.stepsFor(double)int
            = read: saved graph identity metadata or separate immutable earlier observations; accepted model money does not move
            Game.savedTimeline()SavedTimeline.Context Game.earlierHistoryCount()int Game.earlierHistoryLabel(int)java.lang.String
            Game.hasEarlierHistory()boolean Game.loadEarlierHistory(int)HistorySave
            = read: a quote, a preview or a test: what a press would raise, cost or do, worked out; nothing done
            Bank.feeCover()double Borrowing.abroad(Game)Borrowing.Choice Borrowing.asking(Game,Borrowing.Ask,Borrowing.Preset)double
            Borrowing.auctionKind(java.lang.String)Auction.Kind Borrowing.callable(Borrowing.Ask)Borrowing.Choice
            Borrowing.carried(Game,Borrowing.Ask,java.lang.String)double Borrowing.effect(Game,Borrowing.Ask,DebtQuote)Borrowing.Effect
            Borrowing.fitted(Game,Borrowing.Ask)Borrowing.Ask Borrowing.kinds(Borrowing.Ask)java.util.List
            Borrowing.lot(Game,Borrowing.Ask)double Borrowing.margin(Borrowing.Ask)boolean Borrowing.minimum(Game,Borrowing.Ask)double
            Borrowing.moneys(Game,Borrowing.Ask)java.util.List Borrowing.nearestTerm(java.lang.String,int)int
            Borrowing.presets(Game,Borrowing.Ask)java.util.List Borrowing.quote(Game,Borrowing.Ask)DebtQuote
            Borrowing.raises(DebtQuote)boolean Borrowing.real(Borrowing.Ask)boolean Borrowing.sells(DebtQuote)boolean
            Borrowing.terms(Game,Borrowing.Ask,DebtQuote)java.util.List Exchange.quoteIsLastTrade(int)boolean
            Exchange.quoteSupportsIssue(int)boolean Exchange.quoteWords(int)java.lang.String
            Game.abroadOfOrder(BuildingsTemplate,long)BuildingManager.OrderAbroad Game.abroadPreview(java.lang.String)Game.AbroadCard
            Game.askBaseline(DebtQuote,int[])DebtQuote.Baseline
            Game.bankBuybackGain(Debt,Buyback.Result)double Game.bankGainOnHoldingsMove(Game.HoldingsPlan)double
            Game.bankRatioAfterBuyback(Debt,Buyback.Result)double Game.bankRatioAfterHoldingsMove(Game.HoldingsPlan)double
            Game.bankTaxUnder(TaxPolicy)double Game.bestOffer(Game.LandNeed)LandParcel Game.bookCashCovers(Debt)double
            Game.buildFundingGap(BuildingsTemplate,int)double Game.buildFundingGap(java.util.Map)double Game.buildRunAhead(java.util.Map)int
            Game.buildRunCovered(java.util.Map)java.util.LinkedHashMap Game.buildRunInvoice(java.util.Map)double
            Game.buildRunStop(java.util.Map)Game.BuildResult Game.buybackOfferable(Debt)double Game.callCost(Debt)double
            Game.callGain(Debt)double Game.callSaving(Debt)double Game.callSpread(DebtQuote)double
            Game.cancelRefundNow(java.lang.String)double[] Game.financingWords(BusinessDebtManager.Plan)java.lang.String
            Game.doorPriceOf(BuildingsTemplate,long)double
            Game.grantPerStudentUnder(TaxPolicy.GrantBasis,double)double Game.honestLine(Debt,Buyback.Result)Buyback.HonestLine
            Game.interestTest(java.lang.String,BuildingsTemplate,long,double,double)Game.InterestTest Game.landCashGap(java.util.List)double
            Game.financingOf(java.lang.String,BusinessInvestment.OpeningOrder)double[]
            Game.landTopUpCovers(java.util.List)boolean
            Game.lenderTest(java.lang.String,BuildingsTemplate,double,HousingMarket.Forecast)Game.LenderTest
            Game.preferredOfferNoWarrants()java.lang.String Game.preferredOfferShortBy()double Game.quoteBuild(BuildingsTemplate,long)Game.BuildQuote
            Game.quoteBuildOn(BuildingsTemplate,long,int)Game.BuildQuote Game.quoteBuyOut(BuildingsTemplate,long)Game.BuyOutQuote
            Game.quoteBuildRun(java.util.Map)Game.BuildRun Game.quoteBuildWithFitout(Fitout,long)Game.BuildQuote
            Game.quoteBuildWithPlan(FleetPlan)Game.BuildQuote Game.planOpening(Fitout,long,int)FleetPlan
            Game.quoteCityRefit(BuildingsTemplate,java.lang.String)Game.CityRefit
            Game.quoteBuyback(Debt,double,double)Buyback.Result Game.quoteBuybackAtRest(Debt,double,double)Buyback.Result
            Game.quoteDemolition(BuildingsTemplate,long)Game.DemolitionQuote Game.quoteForeign(java.lang.String,double,int,double)DebtQuote
            Game.quoteFitting(Equipment)double Game.quoteFloatingNote(double,int,double,Auction.Cap)DebtQuote
            Game.quoteForeignForCash(java.lang.String,double,int,double)DebtQuote Game.quoteLongBondForCash(double,int,double)DebtQuote
            Game.quoteLinkedBond(double,int,double,Auction.Cap)DebtQuote Game.quoteLongBond(double,int,double,Auction.Cap)DebtQuote
            Game.quoteLongBondForCash(double,int,double,Auction.Cap)DebtQuote Game.quotePave(long)Game.BuildQuote
            Game.quoteMediumBond(double,int,double,Auction.Cap)DebtQuote
            Game.quoteRestart(ConstructionControl.Shell)Game.BuildQuote
            Game.quoteShellDemolition(ConstructionControl.Shell)Game.DemolitionQuote Game.quoteTBill(double,int,double)DebtQuote
            Game.quoteTBill(double,int,double,Auction.Cap)DebtQuote Game.rushPreview(java.lang.String)double[]
            Game.studentGrantBill()double Game.studentGrantBillUnder(TaxPolicy.GrantBasis,double)double
            Game.vaultFloorWouldBuy()double Game.worthCalling(Debt)boolean
            GapFunding.defaultTerm(GapFunding.Way)int GapFunding.moreAsk(Game,double,int,Auction.Cap)Borrowing.Ask
            GapFunding.name(GapFunding.Way,int)java.lang.String GapFunding.overdraft(Game,double)GapFunding.Quote
            GapFunding.paper(Game,GapFunding.Way,double,int,Auction.Cap)GapFunding.Quote GapFunding.terms(GapFunding.Way)int[] GapFunding.termsInMonths(GapFunding.Way)int[]
            TreasuryFund.valueAfterToRaise(double)double
            = read: fit alternatives are priced in the current unit, with foreign terms held for one decision. The next decision after a reform quotes in the new unit. The settlement gate checks the epochs and reprices before payment.
            Game.openingFitInvoices(long)java.util.function.ToDoubleFunction
            = read: the construction and fitting quotes and their result records expose the terms and what was placed; their settlement has its own gate
            Bank.feesForNewBranches(long,long)double Game.buildersSalesRate()double Game.fittingSupplierRate(Good)double
            Game.BuildQuote.plan()FleetPlan Game.BuildQuote.unitsBeyondYard()double
            Game.BuildRun.needs()double[] Game.BuildRun.ready()int Game.BuildRun.readyInvoice()double
            Game.BuildRun.requested()java.util.Map Game.BuildRun.rows()java.util.Map Game.BuildRun.stop()Game.BuildResult Game.BuildRun.total()double
            Game.BuildRunResult.issued()boolean Game.BuildRunResult.placed()int Game.BuildRunResult.replacement()Game.BuildRun
            Game.BuildRunResult.stop()Game.BuildResult Game.CityRefit.cost()double Game.CityRefit.epoch()int Game.CityRefit.gain()double
            Game.CityRefit.jobs()java.util.List Game.CityRefit.plan()FleetPlan Game.CityRefit.purchases()java.util.Map
            Game.CityRefitResult.refusal()MoneyText Game.CityRefitResult.replacement()Game.CityRefit
            GapFunding.Quote.term()int GapFunding.Quote.way()GapFunding.Way Investor.getName()java.lang.String
            = read: a value's own parts: a record's, a quote's or a plan's fields and sums
            Bank.EquityMovement.absorbed()double Bank.EquityMovement.addsUp()boolean Bank.EquityMovement.allowanceOpened()double
            Bank.EquityMovement.boughtBack()double Bank.EquityMovement.closing()double Bank.EquityMovement.discountRestruck()double
            Bank.EquityMovement.dividends()double Bank.EquityMovement.founding()double Bank.EquityMovement.fromCity()double
            Bank.EquityMovement.fromShareholders()double Bank.EquityMovement.issued()double Bank.EquityMovement.kept()double
            Bank.EquityMovement.opening()double Bank.EquityMovement.preferredDividends()double Bank.EquityMovement.preferredIn()double
            Bank.EquityMovement.preferredOut()double Bank.EquityMovement.residual()double Bank.EquityMovement.treasuryBuyback()double
            Bank.EquityMovement.warrantsBoughtBack()double Bank.Exposure.amount()double Bank.HomeRoom.shared()double
            Bank.Ladder.capital()double Bank.Ladder.carry()double Bank.Ladder.fundingPosition()double Bank.Ladder.household()double
            Bank.Ladder.loss()double Bank.Ladder.mortgage()double Bank.Ladder.mortgageCapital()double Bank.Ladder.mortgageRunning()double
            Bank.Ladder.mortgageTransfer()double Bank.Ladder.overPrime(double)double Bank.Ladder.policy()double Bank.Ladder.prime()double
            Bank.Ladder.primeOverTransfer()double Bank.Ladder.running()double Bank.Ladder.savers()double Bank.Ladder.saversChose()double
            Bank.Ladder.saversHeld()boolean Bank.Ladder.saversOverPolicy()double Bank.Ladder.saversShare()double
            Bank.Ladder.transfer()double Bank.Ladder.transferOverPolicy()double Bank.Ladder.window()double Bank.Preferred.issued()int
            Bank.Preferred.par()double Bank.Preferred.rate(int)double Bank.Preferred.strike()double Bank.Preferred.warrantShares()double
            Bank.Preferred.warrantsExpire()int Bank.Preferred.warrantsOut()boolean Bank.WeightRow.book()Bank.Book
            Bank.WeightRow.face()double Bank.WeightRow.risk()double Bank.WeightRow.term()double Bank.WeightRow.weighted()double
            Borrowing.Ask.<init>(java.lang.String,java.lang.String,int,double,Auction.Cap,boolean,boolean)void Borrowing.Ask.abroad()boolean
            Borrowing.Ask.amount()double Borrowing.Ask.callable()boolean Borrowing.Ask.called()boolean Borrowing.Ask.cap()Auction.Cap
            Borrowing.Ask.equals(java.lang.Object)boolean Borrowing.Ask.hold()boolean Borrowing.Ask.kind()java.lang.String
            Borrowing.Ask.money()java.lang.String Borrowing.Ask.months()int Borrowing.Ask.term()int Borrowing.Ask.with(double)Borrowing.Ask
            Borrowing.Booked.issued()boolean Borrowing.Booked.quote()DebtQuote Borrowing.Booked.stale()boolean
            Borrowing.Booked.words()java.lang.String Borrowing.Choice.key()java.lang.String Borrowing.Choice.offered()boolean
            Borrowing.Choice.why()java.lang.String Borrowing.Effect.debtAfter()double Borrowing.Effect.debtBefore()double
            Borrowing.Effect.gdp()double Borrowing.Effect.measured()boolean Borrowing.Effect.rateAfter()double
            Borrowing.Effect.rateBefore()double Borrowing.Effect.ratingAfter()java.lang.String
            Borrowing.Effect.ratingBefore()java.lang.String Borrowing.Effect.ratioAfter()double Borrowing.Effect.ratioBefore()double
            Borrowing.MoneyChoice.code()java.lang.String Borrowing.MoneyChoice.offered()boolean Borrowing.MoneyChoice.rate()double
            Borrowing.MoneyChoice.why()java.lang.String Borrowing.Preset.amount()double Borrowing.Preset.key()java.lang.String
            Borrowing.Preset.name()java.lang.String Borrowing.Preset.none()java.lang.String Borrowing.Preset.offered()boolean
            Borrowing.TermChoice.fair()double Borrowing.TermChoice.inflation()double Borrowing.TermChoice.months()int
            Borrowing.TermChoice.reopens()Debt Borrowing.TermChoice.term()int Game.AbroadCard.building()java.lang.String
            Game.AbroadCard.extra()double Game.AbroadCard.interestSaved()double Game.AbroadCard.monthsAbroad()double
            Game.AbroadCard.monthsHome()double Game.AbroadCard.monthsSaved()double Game.AbroadCard.open()boolean
            Game.AbroadCard.pace()double Game.AbroadCard.pricePerPoint()double Game.AbroadCard.why()java.lang.String
            Game.BridgeSpan.cost()double Game.BridgeSpan.points()double Game.BuildQuote.boughtInCost()double Game.BuildQuote.fitout()Fitout
            Game.BuyOutQuote.buildingValue()double Game.BuyOutQuote.businessLoss()double Game.BuyOutQuote.compensation()double
            Game.BuyOutQuote.demolition()Game.DemolitionQuote Game.BuyOutQuote.ground()double Game.BuyOutQuote.profitShare()double
            Game.BuyOutQuote.replacementMonths()double Game.BuyOutQuote.sector()java.lang.String Game.BuyOutQuote.total()double
            Game.DemolitionQuote.homes()long Game.DemolitionQuote.households()double Game.DemolitionQuote.landSqFt()double
            Game.DemolitionQuote.months()double Game.DemolitionQuote.places()double Game.DemolitionQuote.points()double
            Game.DemolitionQuote.posts()long Game.DemolitionQuote.price()Game.BuildQuote Game.DemolitionQuote.runningCost()double
            Game.DemolitionQuote.salvageAffordable()double Game.DemolitionQuote.salvageProceeds()double
            Game.DemolitionQuote.salvageUnits()double Game.ForeignOffer.points()int Game.ForeignOffer.pricePerPoint()double
            Game.HoldingsPlan.buyWords(java.lang.String)java.lang.String Game.HoldingsPlan.centralBankBuys()boolean
            Game.HoldingsPlan.face()double Game.HoldingsPlan.movesTheBank()boolean
            Game.HoldingsPlan.saleWords(java.lang.String)java.lang.String Game.InterestTest.banned()boolean
            Game.InterestTest.carries()boolean Game.InterestTest.interest()double Game.InterestTest.needs()double
            Game.InterestTest.real()double Game.LandNeed.coast()Game.LandNeed Game.LandNeed.deposit(Resource)Game.LandNeed
            Game.LandNeed.room()Game.LandNeed Game.LandNeed.shortfall(double)Game.LandNeed Game.LenderTest.asks()double
            Game.LenderTest.cash()double Game.LenderTest.coverage()double Game.LenderTest.decision()Mortgage.Decision
            Game.LenderTest.down()double Game.LenderTest.insured()double Game.LenderTest.loan()double Game.LenderTest.maxLoanToCost()double
            Game.LenderTest.noi()double Game.LenderTest.passes()boolean Game.LenderTest.payment()double Game.LenderTest.shortOfDown()boolean
            Game.Salvage.<init>(java.lang.String,java.lang.String,long,double,double,double,double,boolean)void
            Game.LenderTest.tested()double Game.MapDraft.drawn()boolean Game.MapDraft.game()Game Game.Salvage.building()java.lang.String
            Game.Salvage.buildings()long Game.Salvage.distress()boolean Game.Salvage.paid()double Game.Salvage.price()double
            Game.Salvage.seller()java.lang.String
            Game.Salvage.units()double Game.Salvage.unitsBought()double Game.SiteLeft.months()double
            Game.SiteLeft.progress()Game.SiteProgress GapFunding.Quote.covers()boolean GapFunding.Quote.gap()double
            GapFunding.Quote.monthly()double GapFunding.Quote.paper()DebtQuote GapFunding.Quote.pressedIn(int)GapFunding.Quote
            GapFunding.Quote.rate()double GapFunding.Quote.room()double OrderBook.Level.orders()int OrderBook.Level.price()double
            OrderBook.Level.quantity()double OrderBook.Order.price()double OrderBook.Order.quantity()double
            OrderBook.Order.who()java.lang.String TreasuryFund.HandOrder.amount()double TreasuryFund.HandOrder.bond()boolean
            TreasuryFund.HandOrder.bondId()int TreasuryFund.HandOrder.buy()boolean TreasuryFund.HandOrder.company()int
            TreasuryFund.HandOrder.filled()double TreasuryFund.HandOrder.limit()double TreasuryFund.HandOrder.month()int
            TreasuryFund.HandOrder.price()double TreasuryFund.HandOrder.spent()double TreasuryFund.HandOrder.units()double
            TreasuryFund.Resolution.advanced()double TreasuryFund.Resolution.exitCapital()double TreasuryFund.Resolution.fromCash()double
            TreasuryFund.Resolution.fundValue()double TreasuryFund.Resolution.householdsValue()double TreasuryFund.Resolution.month()int
            TreasuryFund.Resolution.ownersLost()double TreasuryFund.Resolution.paid()double
            TreasuryFund.Resolution.preferredCancelled()double TreasuryFund.Resolution.shares()double
            TreasuryFund.Resolution.shortfall()double TreasuryFund.Resolution.worldValue()double
            = read: an enum's constants and order
            Bank.Book.ordinal()int Bank.Book.values()Bank.Book[] Bank.Line.name()java.lang.String Bank.Line.values()Bank.Line[]
            Bank.Payout.ordinal()int Bank.Payout.values()Bank.Payout[] Bank.Sheet.name()java.lang.String Bank.Sheet.ordinal()int
            Bank.Sheet.values()Bank.Sheet[] Game.BuildResult.ordinal()int Game.BuildResult.values()Game.BuildResult[]
            Game.SiteProgress.ordinal()int Game.SiteProgress.values()Game.SiteProgress[]
            GapFunding.Way.valueOf(java.lang.String)GapFunding.Way OrderBook.Side.values()OrderBook.Side[]
            TreasuryFund.RescueMode.ordinal()int TreasuryFund.RescueMode.values()TreasuryFund.RescueMode[]
            = read: a setting or a choice: a dial, a rule, a zone, a regime, a site's order, a notice seen; no money moves when it is made, the month reads it
            Exchange.setShortSelling(boolean)void Game.MapDraft.draw()void Game.acknowledgeConstructionShedding()void
            Game.acknowledgeLandLock()void Game.adoptMap(Game.MapDraft)boolean Game.answerGoldEvent(ForeignAccounts.GoldChoice)void
            Game.cancelSite(java.lang.String,boolean)boolean Game.chooseBridgeLandmass(BuildingsTemplate,int)void
            Game.choosePortLandmass(BuildingsTemplate,int)void Game.declinePreferredOffer()void Game.fillReserve(double)double
            Game.moveSite(java.lang.String,int)boolean Game.releaseReserve(double)double Game.removeZone(java.lang.String)void
            Game.repeg(double)void Game.resetSiteOrder()void Game.rushSite(java.lang.String,boolean)boolean
            Game.setAutoSubsidised(Sector,boolean)void Game.setBand(double,double,double)void
            Game.setCurrencyRegime(ForeignAccounts.Regime)void Game.setEdgePayer(ForeignAccounts.EdgePayer)void
            Game.setFarmlandReserve(boolean)void Game.setFloorTie(LabourMarket.FloorTie,double)boolean Game.setForestLaw(double,double)void
            Game.setFundDial(double)void Game.setFundWithdrawal(double)void Game.setFundWithdrawalRule(TreasuryFund.WithdrawalRule)void
            Game.setLandPaidFromVault(boolean)void Game.setMinimumWage(double)boolean Game.setMintPrice(double)void
            Game.setPegAnchor(java.lang.String)void Game.setRecording(boolean)void Game.setRescueMode(TreasuryFund.RescueMode)void
            Game.setRolloverCap(Auction.Cap)void Game.setRolloverMode(Rollover.Mode)void Game.setVaultFloor(int,double)void
            Game.setZone(java.lang.String,Zoning.Size,double,double)void Game.setZoneTax(java.lang.String,Zoning.Tax,double)void
            Game.takeSkipFailure()java.lang.String Game.toggleGraphs()void Game.toggleReports()void
            = bare: the city's life: made, founded, loaded, saved, replayed, run a month or paused, closed; no sum the player typed or saw in it
            Bank.Preferred.copy()Bank.Preferred : DataSave
            Exchange.State.copy()Exchange.State : DataSave
            Game.<init>()void : ui/UserInterface
            Game.<init>(GameFiles)void : CpiCoverageFinding CpiReferenceFinding KeptPaperFixture LongPlaytest OrderSettlementCases ReformFields ReformFlowTwin ReformPanelTwin ReformPayments ReformTwin ReplayCity ShadowBasket ui/PagePictures ui/UiProbe ui/UserInterface
            Game.<init>(GameFiles,Founding)void : LongPlaytest ReformDials
            Game.autosave(java.lang.String)void : ui/UiProbe
            Game.autosaveStatus()java.lang.String : ui/UserInterface
            Game.autosaveToKeep()GameFiles.AutosaveToKeep : ui/UserInterface
            Game.awaitSaves()void : CpiCoverageFinding HistoryInstallFailure LongPlaytest ui/ReplayMoveProbe ui/UiProbe ui/UserInterface
            Game.exitAllowed(GameFiles.Result)boolean : ui/UserInterface
            Game.keepAutosaveIn(int,SaveHeader,java.util.function.Consumer)void : ui/UserInterface
            Game.keepReplayMap()Game.ReplayMap : ReplayCity
            Game.licenceFeesForSave()java.util.Map : LicenceFees RecipeChanges
            Game.loadGame(int)void : LongPlaytest ui/PagePictures
            Game.loadGameSave(int)void : CpiCoverageFinding KeptPaperFixture LongPlaytest ReformFields ReformPayments ReplayCity ui/UiProbe ui/UserInterface
            Game.markReplayCopy()void : ReplayCity
            Game.newGame()void : CpiCoverageFinding ReformFlowTwin ReformPanelTwin ReformPayments ReformTwin
            Game.newGame(Founding)void : CpiReferenceFinding OrderSettlementCases ui/UserInterface
            Game.prepareSaveForChecks(int,java.lang.String)SaveWriter.Job : KeptPaperFixture
            Game.recordingFolder()java.nio.file.Path : ui/InputRecorder ui/LaunchNoteBench ui/MapBench ui/ReplayMode ui/ReplayMoveProbe
            Game.reformCurrency(double)boolean : ReformDials
            Game.reformCurrencyForTest(double)boolean : CpiCoverageFinding ReformDials
            Game.replayHistory(HistorySave,int)void : ReplayCity
            Game.replayHistory(HistorySave,int,java.lang.String)void : ReplayCity
            Game.replayMap(Game.ReplayMap)boolean : ReplayCity
            Game.replayMap(byte[],int)boolean : ReplayCity
            Game.replayWriteAuthority(java.nio.file.Path)void : ReplayCity
            Game.restoreLicenceFees(java.util.Map)void : LicenceFees RecipeChanges
            Game.resumeGame()void : ui/UserInterface
            Game.run()void : LongPlaytest ReformDials ShadowBasket
            Game.saveBeforeAnotherCity(java.util.function.Consumer)void : ui/UserInterface
            Game.saveForClose()GameFiles.Result : ui/UserInterface
            Game.saveForClose(java.util.function.Consumer)void : ui/UserInterface
            Game.saveForQuit()GameFiles.Result : HistoryInstallFailure ui/UserInterface
            Game.saveForQuit(java.util.function.Consumer)void : ui/UserInterface
            Game.saveGame(int)GameFiles.Result : LongPlaytest ReformFields ReformPayments
            Game.saveGame(int,java.lang.String)GameFiles.Result : CpiCoverageFinding HistoryInstallFailure LongPlaytest ui/KeptBench ui/UiProbe
            Game.saveInBackground(int,java.lang.String,SaveWriter.Precondition,java.util.function.Consumer)void : ui/UserInterface
            Game.saveInBackground(int,java.lang.String,java.util.function.Consumer)void : ui/UserInterface
            Game.setSavePicture(Game.SavePicture)void : ui/UserInterface
            Game.simulateMonths(int)int : CpiCoverageFinding CpiReferenceFinding LongPlaytest ReformDials ReformFields ShadowBasket ui/BorrowBench ui/UserInterface
            Game.toggleNextMonth()void : LongPlaytest ReformPayments ReformTwin ui/BooksBench ui/ConstructionBench ui/FirstHourBench ui/FrameBench ui/MapWaitBench ui/MoneyBench ui/OpeningBench ui/PagePictures ui/PolicyBench ui/SteadyBench ui/UiProbe ui/UserInterface
            Game.writeBooks()GameFiles.Result[][] : ui/HistoryScreen
            TreasuryFund.State.copy()TreasuryFund.State : DataSave
            = bare: the model's own: the month's machinery, the auto-builder and its advice, the checks' fixtures and benches; moves money or works out what the month moves, so only its callers make it
            Bank.HomeRoom.left(boolean,double,double)double : HomeMarket
            Bank.HomeRoom.refuses(boolean,double,double,double)boolean : HomeMarket
            Bank.bondsWrittenDown(double)void : BondMarket
            Bank.bookLoanFees(double)void : Motoring
            Bank.buyBond(double,double)void : BondMarket
            Bank.closeMonth()void : ReformPanelTwin
            Bank.lendHomeMortgage(double,boolean)void : HomeMarket
            Bank.lendToHouseholds(double)void : Motoring
            Bank.passToHolders(double,double,double,double)void : LoanPackage
            Bank.payDividend(double)void : ReformPanelTwin
            Bank.payOwners(double)double : ReformPanelTwin
            Bank.payRunning(double,double)void : ReformPanelTwin
            Bank.receiveHotMoney(double)void : KeptPaperFixture
            Bank.receiveInsuranceClaim(double)void : HomeMarket KeptPaperFixture
            Bank.redeemBond(double,double)void : BondMarket
            Bank.refresh(double,double,double,double,double,double)void : ReformPanelTwin
            Bank.returnHotMoney(double)void : KeptPaperFixture
            Bank.sellBond(double,double)void : BondMarket ReformPanelTwin
            Bank.sellPackage(LoanPackage.Kind,double,double)void : LoanPackage
            Bank.sellPaperToCentralBank(double,double,double)double : ReformPanelTwin
            Bank.setBondBook(double,double,double)void : ReformPanelTwin
            Bank.setDepositRate(double)void : ui/KeptBench
            Bank.setForeignDeposits(double)void : KeptPaperFixture
            Bank.setNewBranchExtra(java.util.function.DoubleSupplier)void : BusinessInvestment
            Bank.setSectorLoans(double[],double[])void : ReformPanelTwin
            Bank.takeAccountFees(double)void : ReformPanelTwin
            Bank.takeHomeMortgage(double,double)void : HomeMarket
            Bank.takeUnderwriting(double)void : BondMarket
            Bank.writeOffHomeMortgages(double)void : HomeMarket
            Bank.writeOffSector(java.lang.String,double)void : KeptPaperFixture
            Borrowing.issue(Game,Borrowing.Ask,DebtQuote)Borrowing.Booked : ui/ConsoleBench ui/KeptBench
            Exchange.sellForHousehold(Equity,Bank,HouseholdBalance,Household,double)double : HouseholdBalance
            Game.acceptPreferredOffer()boolean : LongPlaytest
            Game.advanceDemographics()void : SimulationEngine
            Game.allowProceeds(double)void : AutoBuilder
            Game.blocker(BuildingsTemplate,long,int)Game.BuildResult : AutoBuilder
            Game.buildFor(Investor,BuildingsTemplate,long)boolean : ReformPayments sectors/Forestry
            Game.buildStack(BuildingsTemplate,long,boolean)Game.BuildResult : AutoBuilder CpiReferenceFinding LongPlaytest ReformDials ReformFields ReformPayments
            Game.buildStack(BuildingsTemplate,long,boolean,int)Game.BuildResult : AutoBuilder
            Game.buyBack(Debt,double,double)Buyback.Result : LongPlaytest ReformPayments
            Game.buyForeignCurrency(double)double : LongPlaytest
            Game.buyLandParcel(int)boolean : AutoBuilder LongPlaytest
            Game.buyLandParcels(java.util.List)int : ui/KeptBench
            Game.capitaliseBankForTest(double)double : KeptBondMarket KeptPaperFixture
            Game.drawSiteMaterials(double)void : SimulationEngine
            Game.fitForCityWords(BuildingsTemplate,java.lang.String)MoneyText : ReformPayments
            Game.fitWhatFinished(java.util.List)void : SimulationEngine
            Game.foreignCrewsOffer()Game.ForeignOffer : SimulationEngine
            Game.fundPayIn(double)double : LongPlaytest
            Game.fundSellShares(int,double,double)void : LongPlaytest
            Game.handleFloatingNoteLogic(double,int,double,Auction.Cap)java.lang.String : ReformTwin
            Game.handleForeignLogic(java.lang.String,double,int,double,boolean)java.lang.String : LongPlaytest
            Game.handleLinkedBondLogic(double,int,double,Auction.Cap)java.lang.String : ReformTwin
            Game.handleLongBondForCash(double,int,double)java.lang.String : LongPlaytest
            Game.handleLongBondForCash(double,int,double,Auction.Cap)java.lang.String : AutoBuilder
            Game.handleLongBondLogic(double,int,double)java.lang.String : LongPlaytest
            Game.handleLongBondLogic(double,int,double,Auction.Cap)java.lang.String : ReformPayments ReformTwin
            Game.largestMonotoneSlice(long,long,java.util.function.LongPredicate)long : AutoBuilder
            Game.handleMediumBondLogic(double,int,double)java.lang.String : LongPlaytest
            Game.handleMediumBondLogic(double,int,double,Auction.Cap)java.lang.String : ReformTwin
            Game.handleTBillLogic(double,int,double)java.lang.String : LongPlaytest
            Game.handleTBillLogic(double,int,double,Auction.Cap)java.lang.String : ReformTwin
            Game.homesDestroyed(BuildingsTemplate,long)long : LongPlaytest
            Game.investorsHandAbroad()void : SimulationEngine
            Game.marginalHousingCost()double : SimulationEngine
            Game.moneyHearsTheMonth()void : SimulationEngine
            Game.noteAutoSale(TimeSkipReport.AutoSale)void : AutoBuilder
            Game.orderGate()sectors.SpreadPlanner.MoneyGate : EquipmentFit
            Game.paveRoads(long)boolean : AutoBuilder LongPlaytest
            Game.payDomesticCoupon(Debt,double)void : Debt
            Game.payDomesticPrincipal(Debt,double)void : Debt
            Game.payForeignInterest(double,java.lang.String)void : Debt
            Game.payHomeClaims(double)double : HomeMarket
            Game.priceTheDebtMarket()void : BuildAdvice
            Game.publishDebtMarket()void : MoneyReformCheck ReformFields
            Game.publishDebtMarketBetweenPresses()void : SimulationEngine
            Game.purchaseBudget(Sector)double : Markets
            Game.readPurchaseBudget(Sector)double : Markets
            Game.receiveHomeMarketCash(java.lang.String,double)void : HomeMarket
            Game.recogniseSiteWork(double,double,double)void : SimulationEngine
            Game.recordCompletions(java.util.List)void : SimulationEngine
            Game.repayForeignPrincipal(double,java.lang.String)void : Debt
            Game.repriceLabour()void : SimulationEngine
            Game.repurchaseDebt(Debt)double : LongPlaytest
            Game.resolveBank()double : LongPlaytest
            Game.restoreTreasuryMonth(double[])void : ReformFields
            Game.setAutoSubsidised(java.lang.String,boolean)void : LongPlaytest
            Game.setCashForTest(double)void : CpiReferenceFinding KeptPaperFixture LongPlaytest OrderSettlementCases ReformDials ReformFields ReformFlowTwin ReformPayments ReformTwin
            Game.settleConstructionControl(ConstructionControl.Events)void : SimulationEngine
            Game.settleCrewsOnSites()void : SimulationEngine
            Game.settleForeignCrews(Game.ForeignOffer,double)void : SimulationEngine
            Game.settleSiteContracts(java.util.List)void : SimulationEngine
            Game.strikeBuildersCrews()void : SimulationEngine
            Game.treasuryPays(TreasuryLine,double)double : KeptPaperFixture
            Game.updatePopulation()void : SimulationEngine
            Game.workTheFittings()int : SimulationEngine
            Investor.spend(double)void : LongPlaytest ShadowBasket
            OrderBook.<init>(java.lang.String)void : BondMarket
            OrderBook.clear()void : BondMarket
            OrderBook.copy()OrderBook : BondMarket
            OrderBook.redenominate(double,boolean)void : BondMarket
            OrderBook.setDust(double)void : BondMarket
            OrderBook.startMonth()void : BondMarket
            OrderBook.submit(java.lang.String,OrderBook.Side,double,double,int,OrderBook.Clearing)java.util.List : BondMarket
            OrderBook.withdrawAll()void : BondMarket
            TreasuryFund.bondsOver(double,double,double)double : BondMarket
            TreasuryFund.buyPackages(double)void : LoanPackage
            TreasuryFund.cashForTheRule()double : BondMarket LoanPackage
            TreasuryFund.closePosted(boolean)void : BondMarket
            TreasuryFund.dropPackageOrder()void : LoanPackage
            TreasuryFund.handFilled(boolean,int,boolean,double,double)void : BondMarket
            TreasuryFund.noteBondLoss(double)void : BondMarket
            TreasuryFund.noteBought(double,boolean)void : BondMarket
            TreasuryFund.noteDropped(TreasuryFund.HandOrder,java.lang.String,double,double,java.lang.String,int)void : BondMarket
            TreasuryFund.notePosted(TreasuryFund.HandOrder,java.lang.String,double,double,int)void : BondMarket
            TreasuryFund.noteSold(double,boolean)void : BondMarket
            TreasuryFund.receiveCoupon(double)void : BondMarket
            TreasuryFund.receivePackages(double,double,double)void : LoanPackage
            TreasuryFund.receivePrincipal(double)void : BondMarket
            TreasuryFund.sellsToPay()boolean : BondMarket
            TreasuryFund.takeHandOrders(boolean)java.util.List : BondMarket
            TreasuryFund.takePackageOrder(LoanPackage.Kind,double)double : LoanPackage
            = bare: a field that is not final: a check's probe, set by its fixture or handed on by the bond market
            Game.historyRecordProbeForTest=java.util.function.IntConsumer : HistorySave
            Game.settleProbeForTest=java.util.function.Consumer : KeptPaperFixture
            OrderBook.probe=OrderBook.Probe : BondMarket
            """;
}
